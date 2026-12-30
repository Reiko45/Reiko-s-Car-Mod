package com.reiko.cars.glass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartKind;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * The glass somebody's put in a part of a car: what's in the windows it came with, if that's been changed, and the windows they've cut in it
 * besides. (What that looks like is for {@link com.reiko.cars.custom.GlassMesh} to say.)
 */
public final class Glazing {
    /** As many windows as can be cut in one part. */
    public static final int MOST = 6;

    /** A pane, and who made it, and how well. {@code flip}: whether it's on the side of a car that's the other's mirror image, so what's on it has to be put on backwards to look right. */
    public record Pane(PaneDesign design, Craft craft, boolean flip) {
        static final Codec<Pane> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                PaneDesign.CODEC.fieldOf("pane").forGetter(Pane::design),
                Craft.CODEC.optionalFieldOf("craft", Craft.NONE).forGetter(Pane::craft),
                Codec.BOOL.optionalFieldOf("flip", false).forGetter(Pane::flip)
        ).apply(instance, Pane::new));
        static final StreamCodec<ByteBuf, Pane> STREAM_CODEC = StreamCodec.composite(PaneDesign.STREAM_CODEC, Pane::design, Craft.STREAM_CODEC, Pane::craft,
                ByteBufCodecs.BOOL, Pane::flip, Pane::new);
    }

    /** Which way a window looks out of the part it's in. */
    public enum Side {
        RIGHT(0, 1), LEFT(0, -1), TOP(1, 1), BACK(2, 1), FRONT(2, -1);

        public static final Side[] ALL = values();
        /** The axis it looks along (0 for x, 1 for y, 2 for z), and which way along that. */
        public final int axis;
        public final int way;

        Side(int axis, int way) {
            this.axis = axis;
            this.way = way;
        }

        /** The one that something looking along {@code x}, {@code y}, {@code z} is nearest to; null for straight down. */
        @Nullable
        public static Side of(float x, float y, float z) {
            float ax = Math.abs(x);
            float ay = Math.abs(y);
            float az = Math.abs(z);
            // (A windshield's as much on top as it's in front; what matters is which way is up on it.)
            if (ay > ax * 1.15F && ay > az * 1.15F) {
                return y < 0.0F ? null : TOP;
            }
            return ax >= az ? x > 0.0F ? RIGHT : LEFT : z > 0.0F ? BACK : FRONT;
        }

        /** To its right, for whoever's looking at it from outside: along which axis, and which way. */
        public int rightAxis() {
            return axis == 0 ? 2 : 0;
        }

        public int rightWay() {
            return axis == 0 ? -way : axis == 1 ? 1 : way;
        }

        /** And down. */
        public int downAxis() {
            return axis == 1 ? 2 : 1;
        }

        public int downWay() {
            return axis == 1 ? 1 : -1;
        }
    }

    /**
     * A window that's been cut: the pane, which way it looks, where its middle is in the part (across and up, or back, in thousandths of how far that goes),
     * and how far round it's been turned, in eighths of a turn.
     */
    public record Cut(Pane pane, Side side, int across, int along, int turn) {
        public static final int FULL = 1000;
        static final Codec<Cut> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Pane.CODEC.fieldOf("pane").forGetter(Cut::pane),
                Codec.INT.fieldOf("side").forGetter(cut -> cut.side.ordinal()),
                Codec.INT.fieldOf("across").forGetter(Cut::across),
                Codec.INT.fieldOf("along").forGetter(Cut::along),
                Codec.INT.optionalFieldOf("turn", 0).forGetter(Cut::turn)
        ).apply(instance, (pane, side, across, along, turn) -> new Cut(pane, Side.ALL[Math.floorMod(side, Side.ALL.length)], across, along, turn)));
        public static final StreamCodec<ByteBuf, Cut> STREAM_CODEC = StreamCodec.of((buffer, cut) -> {
            Pane.STREAM_CODEC.encode(buffer, cut.pane);
            buffer.writeByte(cut.side.ordinal() | cut.turn << 4);
            VarInt.write(buffer, cut.across);
            VarInt.write(buffer, cut.along);
        }, buffer -> {
            Pane pane = Pane.STREAM_CODEC.decode(buffer);
            int how = buffer.readByte();
            return new Cut(pane, Side.ALL[Math.floorMod(how & 15, Side.ALL.length)], VarInt.read(buffer), VarInt.read(buffer), how >> 4);
        });

        public Cut {
            across = Math.clamp(across, 0, FULL);
            along = Math.clamp(along, 0, FULL);
            turn &= 7;
        }

        public Cut withPane(Pane pane) {
            return new Cut(pane, side, across, along, turn);
        }
    }

    public static final Codec<Glazing> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Pane.CODEC.optionalFieldOf("glass").forGetter(glazing -> Optional.ofNullable(glazing.glass)),
            Cut.CODEC.listOf().optionalFieldOf("cuts", List.of()).forGetter(glazing -> glazing.cuts)
    ).apply(instance, (glass, cuts) -> of(glass.orElse(null), cuts)));

    public static final StreamCodec<ByteBuf, Glazing> STREAM_CODEC = StreamCodec.of((buffer, glazing) -> {
        buffer.writeBoolean(glazing.glass != null);
        if (glazing.glass != null) {
            Pane.STREAM_CODEC.encode(buffer, glazing.glass);
        }
        buffer.writeByte(glazing.cuts.size());
        glazing.cuts.forEach(cut -> Cut.STREAM_CODEC.encode(buffer, cut));
    }, buffer -> {
        Pane glass = buffer.readBoolean() ? Pane.STREAM_CODEC.decode(buffer) : null;
        int count = Math.clamp(buffer.readByte(), 0, MOST);
        List<Cut> cuts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            cuts.add(Cut.STREAM_CODEC.decode(buffer));
        }
        return of(glass, cuts);
    });

    private static final AtomicInteger COUNT = new AtomicInteger();
    private static final Map<Glazing, Glazing> ALL = new ConcurrentHashMap<>();
    /** Just the glass it came with. */
    public static final Glazing NONE = of(null, List.of());

    /** What's in the windows it came with, or null for what was. */
    @Nullable
    public final Pane glass;
    public final List<Cut> cuts;
    private final int hash;
    /** Its number, while the game's running: no two that differ have the same. */
    public final int number;

    private Glazing(@Nullable Pane glass, List<Cut> cuts, int number) {
        this.glass = glass;
        this.cuts = cuts;
        this.hash = (glass == null ? 0 : glass.hashCode()) * 31 + cuts.hashCode();
        this.number = number;
    }

    public static Glazing of(@Nullable Pane glass, List<Cut> cuts) {
        Glazing asked = new Glazing(glass, List.copyOf(cuts.size() > MOST ? cuts.subList(0, MOST) : cuts), COUNT.incrementAndGet());
        if (ALL.size() > 4000) {
            ALL.clear(); // (whatever has one keeps it)
        }
        Glazing was = ALL.putIfAbsent(asked, asked);
        return was == null ? asked : was;
    }

    /** Whether a part can have any but the glass it came with: the ones that are all of a piece, round the people in it. */
    public static boolean takes(CustomPart part) {
        return !part.isBike() && !part.isToyOnly() && switch (part.kind()) {
            case DOOR, ROOF, HOOD, REAR, WINDSHIELD, SLEEPER -> true;
            default -> false;
        };
    }

    /** Whether a window can be cut in it, as well as other glass put in what it has. */
    public static boolean cuts(CustomPart part) {
        return takes(part) && part.kind() != PartKind.WINDSHIELD && !part.isConvertible() && !part.is("roof_open") && !part.is("roof_soft") && !part.is("roof_carson") && !part.is("roof_targa");
    }

    public boolean isPlain() {
        return glass == null && cuts.isEmpty();
    }

    public Glazing withGlass(@Nullable Pane pane) {
        return of(pane, cuts);
    }

    public Glazing with(Cut cut) {
        List<Cut> out = new ArrayList<>(cuts);
        out.add(cut);
        return of(glass, out);
    }

    /** With {@code pane} in the window that's {@code which}, of the ones that were cut. */
    public Glazing with(int which, Pane pane) {
        List<Cut> out = new ArrayList<>(cuts);
        out.set(which, out.get(which).withPane(pane));
        return of(glass, out);
    }

    public Glazing without(int which) {
        List<Cut> out = new ArrayList<>(cuts);
        out.remove(which);
        return of(glass, out);
    }

    /** Whether one of its windows tips up. */
    public boolean opens() {
        for (Cut cut : cuts) {
            if (cut.side == Side.TOP && cut.pane.design.opens) {
                return true;
            }
        }
        return false;
    }

    /** What all the glass that's been put in it is worth, in dollars. */
    public double worth() {
        double sum = glass == null ? 0.0 : glass.design.worth() * glass.craft.level().worth;
        for (Cut cut : cuts) {
            sum += cut.pane.design.worth() * cut.pane.craft.level().worth;
        }
        return sum;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Glazing glazing && hash == glazing.hash && java.util.Objects.equals(glass, glazing.glass) && cuts.equals(glazing.cuts);
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
