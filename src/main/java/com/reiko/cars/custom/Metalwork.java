package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.chassis.TrailerTest;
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
 * @param joints the same for each joint of a frame that's to somebody's own design, a letter to a number: 'a' is 0
 */
public record Metalwork(Form form, long roof, long middle, String joints) {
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
        MIDDLE,
        /** Not a cut at all: every place where tubes meet, on a frame of somebody's own design. They're tacked together when it's new, and that's cut as far as this goes. */
        JOINTS;

        /** The ones that are cut, and can be ground flat again. */
        public static final java.util.List<Seam> CUTS = java.util.List.of(ROOF, MIDDLE);
        /** The most bits there are to a seam that's cut; and of any sort. */
        public static final int CELLS = 10;
        public static final int MOST = 64;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * A car's shape: how many pixels its roof's been lowered (its own, and that of the half behind the cut), how much longer it's
     * been made, which half it is, and what sort of frame the back half came off, or null if it's always been one car. If its frame's to
     * somebody's own design, that's {@code design}, and {@code rearDesign} is the one its back half came off, if that had one. A trailer has
     * none of that, but it can be to somebody's own design too: {@code trailer}.
     */
    public record Form(int chop, int rearChop, int stretch, Half half, @Nullable CarType rear, @Nullable FrameDesign design, @Nullable FrameDesign rearDesign, @Nullable TrailerDesign trailer) {
        public static final Form PLAIN = new Form(0, 0, 0, Half.WHOLE, null);

        public Form(int chop, int rearChop, int stretch, Half half, @Nullable CarType rear, @Nullable FrameDesign design, @Nullable FrameDesign rearDesign) {
            this(chop, rearChop, stretch, half, rear, design, rearDesign, null);
        }

        public Form(int chop, int rearChop, int stretch, Half half, @Nullable CarType rear) {
            this(chop, rearChop, stretch, half, rear, null, null);
        }

        /** A whole car on a frame to {@code design}, or on an ordinary one if that's null. */
        public static Form of(@Nullable FrameDesign design) {
            return design == null ? PLAIN : new Form(0, 0, 0, Half.WHOLE, null, design, null);
        }

        /** The same for a trailer. */
        public static Form of(@Nullable TrailerDesign trailer) {
            return trailer == null ? PLAIN : new Form(0, 0, 0, Half.WHOLE, null, null, null, trailer);
        }

        /** Whether a grinder's never been at it: it's as its frame was made. */
        public boolean isUncut() {
            return chop == 0 && rearChop == 0 && stretch == 0 && half == Half.WHOLE && rear == null && rearDesign == null;
        }

        /** Whether its back half came off another sort of car. (Then {@link #rear} says which, even if that one was somebody's own design.) */
        public boolean hasOtherHalf() {
            return rear != null;
        }

        /** Whether there's any of the {@code wanted} half of a car. */
        public boolean halves(Half wanted) {
            return half == Half.WHOLE || half == wanted;
        }

        public boolean isPlain() {
            return equals(PLAIN);
        }

        public Form chopped(int by) {
            return new Form(by, by, stretch, half, rear, design, rearDesign, trailer);
        }

        public Form stretched(int by) {
            return new Form(chop, rearChop, by, half, rear, design, rearDesign, trailer);
        }

        /** How far the front of its roof is down, or on the back half of a car, the back of it. */
        public int lowest() {
            return Math.max(chop, rearChop);
        }
    }

    public static final Metalwork NONE = new Metalwork(Form.PLAIN, 0L, 0L);

    public Metalwork(Form form, long roof, long middle) {
        this(form, roof, middle, "");
    }

    /** A frame to {@code design} that's only been tacked together, or if it's {@code done}, welded as well as can be. */
    public static Metalwork of(FrameDesign design, boolean done) {
        StringBuilder joints = new StringBuilder();
        for (int i = 0; i < design.joints.size(); i++) {
            joints.append((char) ('a' + (design.ends(i) < 2 ? SOUND : done ? PERFECT : CUT)));
        }
        return new Metalwork(Form.of(design), 0L, 0L, joints.toString());
    }

    /** The same for a trailer's frame. */
    public static Metalwork of(TrailerDesign design, boolean done) {
        return new Metalwork(Form.of(design), 0L, 0L, String.valueOf((char) ('a' + (done ? PERFECT : CUT))).repeat(TrailerTest.of(design).welds.size()));
    }

    private static final Codec<CarType> FRAME = Codec.STRING.comapFlatMap(id -> Arrays.stream(CarType.values()).filter(type -> type.isCustom() && !type.isLittle() && type.id().equals(id))
            .findFirst().map(DataResult::success).orElseGet(() -> DataResult.error(() -> "No frame called " + id)), CarType::id);

    public static final Codec<Metalwork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(0, 12).optionalFieldOf("chop", 0).forGetter(work -> work.form.chop),
            Codec.intRange(0, 12).optionalFieldOf("rear_chop", 0).forGetter(work -> work.form.rearChop),
            Codec.intRange(0, LONGEST).optionalFieldOf("stretch", 0).forGetter(work -> work.form.stretch),
            StringRepresentable.fromEnum(Half::values).optionalFieldOf("half", Half.WHOLE).forGetter(work -> work.form.half),
            FRAME.optionalFieldOf("rear").forGetter(work -> Optional.ofNullable(work.form.rear)),
            Codec.LONG.optionalFieldOf("roof", 0L).forGetter(Metalwork::roof),
            Codec.LONG.optionalFieldOf("middle", 0L).forGetter(Metalwork::middle),
            FrameDesign.CODEC.optionalFieldOf("design").forGetter(work -> Optional.ofNullable(work.form.design)),
            FrameDesign.CODEC.optionalFieldOf("rear_design").forGetter(work -> Optional.ofNullable(work.form.rearDesign)),
            Codec.STRING.optionalFieldOf("joints", "").forGetter(Metalwork::joints),
            TrailerDesign.CODEC.optionalFieldOf("trailer").forGetter(work -> Optional.ofNullable(work.form.trailer))
    ).apply(instance, (chop, rearChop, stretch, half, rear, roof, middle, design, rearDesign, joints, trailer) ->
            new Metalwork(new Form(chop, rearChop, stretch, half, rear.orElse(null), design.orElse(null), rearDesign.orElse(null), trailer.orElse(null)), roof, middle, joints)));

    public static final StreamCodec<ByteBuf, Metalwork> STREAM_CODEC = StreamCodec.of((buffer, work) -> {
        ByteBufCodecs.BOOL.encode(buffer, work.isNone());
        if (!work.isNone()) {
            Form form = work.form;
            buffer.writeByte(form.chop).writeByte(form.rearChop).writeByte(form.stretch).writeByte(form.half.ordinal());
            buffer.writeByte(form.rear == null ? -1 : form.rear.ordinal());
            buffer.writeLong(work.roof).writeLong(work.middle);
            buffer.writeByte((form.design == null ? 0 : 1) | (form.rearDesign == null ? 0 : 2) | (form.trailer == null ? 0 : 4));
            if (form.design != null) {
                FrameDesign.STREAM_CODEC.encode(buffer, form.design);
            }
            if (form.rearDesign != null) {
                FrameDesign.STREAM_CODEC.encode(buffer, form.rearDesign);
            }
            if (form.trailer != null) {
                TrailerDesign.STREAM_CODEC.encode(buffer, form.trailer);
            }
            ByteBufCodecs.STRING_UTF8.encode(buffer, work.joints);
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
        long roof = buffer.readLong();
        long middle = buffer.readLong();
        int designs = buffer.readByte();
        FrameDesign design = (designs & 1) == 0 ? null : FrameDesign.STREAM_CODEC.decode(buffer);
        FrameDesign rearDesign = (designs & 2) == 0 ? null : FrameDesign.STREAM_CODEC.decode(buffer);
        TrailerDesign trailer = (designs & 4) == 0 ? null : TrailerDesign.STREAM_CODEC.decode(buffer);
        return new Metalwork(new Form(chop, rearChop, stretch, half, rear < 0 || rear >= CarType.values().length ? null : CarType.values()[rear], design, rearDesign, trailer), roof, middle,
                ByteBufCodecs.STRING_UTF8.decode(buffer));
    });

    public boolean isNone() {
        return this == NONE || form.isPlain() && roof == 0L && middle == 0L && joints.isEmpty();
    }

    public Metalwork withForm(Form form) {
        return new Metalwork(form, roof, middle, joints);
    }

    /** How many bits {@code seam} could have: as many as a joint's been said anything about, or as any car has. */
    private int cells(Seam seam) {
        return seam == Seam.JOINTS ? joints.length() : Seam.CELLS;
    }

    private long seam(Seam seam) {
        return seam == Seam.ROOF ? roof : middle;
    }

    /** What bit {@code cell} of {@code seam} is: {@link #SOUND}, {@link #CUT}, or how good a weld. */
    public int cell(Seam seam, int cell) { // (a joint nobody's said anything about is as good as new)
        return bits(seam, cell) & 7;
    }

    /** Whether the weld there's been ground flat. */
    public boolean isSmooth(Seam seam, int cell) {
        return (bits(seam, cell) & SMOOTH) != 0;
    }

    private int bits(Seam seam, int cell) {
        return seam == Seam.JOINTS ? cell < joints.length() ? joints.charAt(cell) - 'a' & 15 : 0 : (int) (seam(seam) >>> cell * 4) & 15;
    }

    /** With bit {@code cell} of {@code seam} made {@code value}. */
    public Metalwork with(Seam seam, int cell, int value) {
        if (seam == Seam.JOINTS) {
            if (cell >= joints.length()) {
                return this;
            }
            StringBuilder out = new StringBuilder(joints);
            out.setCharAt(cell, (char) ('a' + value));
            return new Metalwork(form, roof, middle, out.toString());
        }
        return with(seam, seam(seam) & ~(15L << cell * 4) | (long) value << cell * 4);
    }

    public Metalwork smoothed(Seam seam, int cell) {
        return with(seam, cell, cell(seam, cell) | SMOOTH);
    }

    private Metalwork with(Seam seam, long cells) {
        return seam == Seam.ROOF ? new Metalwork(form, cells, middle, joints) : new Metalwork(form, roof, cells, joints);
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
        for (int cell = 0; cell < cells(seam); cell++) {
            if (cell(seam, cell) == CUT) {
                return true;
            }
        }
        return false;
    }

    public boolean isOpen() {
        return isOpen(Seam.ROOF) || isOpen(Seam.MIDDLE);
    }

    /** How many of a frame's joints are only tacked. */
    public int tacked() {
        return (int) joints.chars().filter(joint -> (joint - 'a' & 7) == CUT).count();
    }

    /** Whether any of {@code seam} has been welded. */
    public boolean isWelded(Seam seam) {
        for (int cell = 0; cell < cells(seam); cell++) {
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
        for (int cell = 0; cell < cells(seam); cell++) {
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
        for (Seam seam : Seam.CUTS) {
            for (int cell = 0; cell < cells(seam); cell++) {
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
            for (int cell = 0; cell < cells(seam); cell++) {
                if (cell(seam, cell) != SOUND) {
                    out = out.with(seam, cell, PERFECT | SMOOTH);
                }
            }
        }
        return out;
    }
}
