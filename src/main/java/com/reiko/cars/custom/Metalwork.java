package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.car.CarType;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

/**
 * What a grinder and a welder have done to a custom car: its roof cut lower, its frame cut in two behind the front doors, made
 * longer or joined to half of another, and how good the welds are. A build carries it with its parts.
 *
 * @param form what it's done to the car's shape
 * @param roof the cuts through the roof's pillars, and the welds that closed them, {@link Seam#CELLS} to a number (see {@link #cell})
 * @param middle the same for the cut around the car's middle
 */
public record Metalwork(Form form, long roof, long middle) {
    /** The most a frame can be stretched, in pixels, and how long one body section is. */
    public static final int LONGEST = 36;
    public static final int SECTION = 4;

    // What a bit of a seam is: never cut (or as good as), cut through, or welded, from poor to perfect.
    public static final int SOUND = 0;
    public static final int CUT = 1;
    public static final int POOR = 2;
    public static final int FAIR = 3;
    public static final int GOOD = 4;
    public static final int PERFECT = 5;
    /** Added to a weld that's been ground flat: nobody can see it any more. */
    private static final int SMOOTH = 8;

    /** Which half of a car it is. */
    public enum Half implements StringRepresentable {
        WHOLE, FRONT, REAR;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Where a car can be cut. */
    public enum Seam {
        /** Through the pillars that hold the roof up: each on the left, then on the right, from the windshield back. */
        ROOF,
        /** Right around the car, just ahead of the front doors' back edges: up its left side from the sill to the roof, and then its right. */
        MIDDLE;

        /** The most bits there are to a seam. */
        public static final int CELLS = 10;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * A car's shape: how many pixels its roof's been lowered (its own, and that of the half behind the cut), how much longer it's
     * been made, which half it is, and what sort of frame the back half came off, or null if it's always been one car.
     */
    public record Form(int chop, int rearChop, int stretch, Half half, @Nullable CarType rear) {
        public static final Form PLAIN = new Form(0, 0, 0, Half.WHOLE, null);

        /** Whether there's any of the {@code wanted} half of a car. */
        public boolean halves(Half wanted) {
            return half == Half.WHOLE || half == wanted;
        }

        public boolean isPlain() {
            return equals(PLAIN);
        }

        public Form chopped(int by) {
            return new Form(by, by, stretch, half, rear);
        }

        public Form stretched(int by) {
            return new Form(chop, rearChop, by, half, rear);
        }

        /** How far the front of its roof is down, or on the back half of a car, the back of it. */
        public int lowest() {
            return Math.max(chop, rearChop);
        }
    }

    public static final Metalwork NONE = new Metalwork(Form.PLAIN, 0L, 0L);

    private static final Codec<CarType> FRAME = Codec.STRING.comapFlatMap(id -> Arrays.stream(CarType.values()).filter(type -> type.isCustom() && !type.isLittle() && type.id().equals(id))
            .findFirst().map(DataResult::success).orElseGet(() -> DataResult.error(() -> "No frame called " + id)), CarType::id);

    public static final Codec<Metalwork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 12).optionalFieldOf("chop", 0).forGetter(work -> work.form.chop),
            Codec.intRange(0, 12).optionalFieldOf("rear_chop", 0).forGetter(work -> work.form.rearChop),
            Codec.intRange(0, LONGEST).optionalFieldOf("stretch", 0).forGetter(work -> work.form.stretch),
            StringRepresentable.fromEnum(Half::values).optionalFieldOf("half", Half.WHOLE).forGetter(work -> work.form.half),
            FRAME.optionalFieldOf("rear").forGetter(work -> Optional.ofNullable(work.form.rear)),
            Codec.LONG.optionalFieldOf("roof", 0L).forGetter(Metalwork::roof),
            Codec.LONG.optionalFieldOf("middle", 0L).forGetter(Metalwork::middle)
    ).apply(instance, (chop, rearChop, stretch, half, rear, roof, middle) -> new Metalwork(new Form(chop, rearChop, stretch, half, rear.orElse(null)), roof, middle)));

    public static final StreamCodec<ByteBuf, Metalwork> STREAM_CODEC = StreamCodec.of((buffer, work) -> {
        ByteBufCodecs.BOOL.encode(buffer, work.isNone());
        if (!work.isNone()) {
            Form form = work.form;
            buffer.writeByte(form.chop).writeByte(form.rearChop).writeByte(form.stretch).writeByte(form.half.ordinal());
            buffer.writeByte(form.rear == null ? -1 : form.rear.ordinal());
            buffer.writeLong(work.roof).writeLong(work.middle);
        }
    }, buffer -> {
        if (ByteBufCodecs.BOOL.decode(buffer)) {
            return NONE;
        }
        int chop = buffer.readByte();
        int rearChop = buffer.readByte();
        int stretch = buffer.readByte();
        Half half = Half.values()[Math.floorMod(buffer.readByte(), Half.values().length)];
        int rear = buffer.readByte();
        return new Metalwork(new Form(chop, rearChop, stretch, half, rear < 0 || rear >= CarType.values().length ? null : CarType.values()[rear]), buffer.readLong(), buffer.readLong());
    });

    public boolean isNone() {
        return this == NONE || form.isPlain() && roof == 0L && middle == 0L;
    }

    public Metalwork withForm(Form form) {
        return new Metalwork(form, roof, middle);
    }

    private long seam(Seam seam) {
        return seam == Seam.ROOF ? roof : middle;
    }

    /** What bit {@code cell} of {@code seam} is: {@link #SOUND}, {@link #CUT}, or how good a weld. */
    public int cell(Seam seam, int cell) {
        return (int) (seam(seam) >>> cell * 4) & 7;
    }

    /** Whether the weld there's been ground flat. */
    public boolean isSmooth(Seam seam, int cell) {
        return (seam(seam) >>> cell * 4 & SMOOTH) != 0L;
    }

    /** With bit {@code cell} of {@code seam} made {@code value}. */
    public Metalwork with(Seam seam, int cell, int value) {
        return with(seam, seam(seam) & ~(15L << cell * 4) | (long) value << cell * 4);
    }

    public Metalwork smoothed(Seam seam, int cell) {
        return with(seam, cell, cell(seam, cell) | SMOOTH);
    }

    private Metalwork with(Seam seam, long cells) {
        return seam == Seam.ROOF ? new Metalwork(form, cells, middle) : new Metalwork(form, roof, cells);
    }

    /** With every bit of {@code seam} that's in {@code cells} made {@code value}, and the rest sound. */
    public Metalwork with(Seam seam, Iterable<Integer> cells, int value) {
        long out = 0L;
        for (int cell : cells) {
            out |= (long) value << cell * 4;
        }
        return with(seam, out);
    }

    /** Whether any of {@code seam} is cut and not welded. */
    public boolean isOpen(Seam seam) {
        for (int cell = 0; cell < Seam.CELLS; cell++) {
            if (cell(seam, cell) == CUT) {
                return true;
            }
        }
        return false;
    }

    public boolean isOpen() {
        return isOpen(Seam.ROOF) || isOpen(Seam.MIDDLE);
    }

    /** Whether any of {@code seam} has been welded. */
    public boolean isWelded(Seam seam) {
        for (int cell = 0; cell < Seam.CELLS; cell++) {
            if (cell(seam, cell) >= POOR) {
                return true;
            }
        }
        return false;
    }

    /** How good {@code seam}'s welds are all in all: 0 if they're all poor, to 1, all perfect; or if it's never been cut, 1. */
    public double strength(Seam seam) {
        int welds = 0;
        int sum = 0;
        for (int cell = 0; cell < Seam.CELLS; cell++) {
            int is = cell(seam, cell);
            if (is >= POOR) {
                welds++;
                sum += is - POOR;
            }
        }
        return welds == 0 ? 1.0 : sum / 3.0 / welds;
    }

    /** How many of all its welds are ground flat, and how many there are. */
    public int[] ground() {
        int[] out = new int[2];
        for (Seam seam : Seam.values()) {
            for (int cell = 0; cell < Seam.CELLS; cell++) {
                if (cell(seam, cell) >= POOR) {
                    out[0] += isSmooth(seam, cell) ? 1 : 0;
                    out[1]++;
                }
            }
        }
        return out;
    }

    /** The same shape with every weld a perfect one, ground flat: how a blueprint draws it. */
    public Metalwork finished() {
        Metalwork out = this;
        for (Seam seam : Seam.values()) {
            for (int cell = 0; cell < Seam.CELLS; cell++) {
                if (cell(seam, cell) != SOUND) {
                    out = out.with(seam, cell, PERFECT | SMOOTH);
                }
            }
        }
        return out;
    }
}
