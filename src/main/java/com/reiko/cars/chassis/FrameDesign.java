package com.reiko.cars.chassis;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.Shell;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.CRC32;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

/**
 * A frame somebody's drawn up at a Frame Table: where its tubes meet, what runs between those joints, and the size and the lines of the
 * body it's for. It never changes: every change makes another.
 *
 * <p>Half of it's drawn: each joint is on the car's right, or in its middle, and what's on the right is on the left as well. Measured in
 * half pixels (32 to a block): x out from the middle, y up from the ground, z back from the cowl, the wall in front of the driver.
 *
 * <p>The body over it is three ordinary frames' panels, one's nose, one's cabin and one's tail, made to these sizes by {@link Shell}.
 *
 * <p>Or it's a motorcycle's: those have one ordinary frame they start from, and sizes of their own ({@link Stance}), and z is measured back
 * from the front of the gearbox.
 *
 * <p>Or it's a big rig's or a bus's. Those are made up of three as a car's is, but of big ones; and the lines of the body itself are drawn as
 * well ({@link Line}).
 */
public final class FrameDesign {
    /** The most joints and tubes one can have. */
    public static final int JOINTS = 63;
    public static final int TUBES = 180;
    /** The longest name one can have. */
    public static final int NAME = 24;
    /** What a code to share starts with. (A rim's starts with RKR1, a wrap's with RKW1.) */
    public static final String MARK = "RKF1-";
    /** How far a joint can be out to the side, up and forward or back, in half pixels. */
    public static final int WIDEST = 44;
    public static final int HIGHEST = 100;
    public static final int FURTHEST = 250;
    /** The same up and back on a big rig or a bus. */
    public static final int HEAVY_HIGHEST = 130;
    public static final int HEAVY_FURTHEST = 420;
    /** Half pixels to a pixel. */
    public static final float HALF = 2.0F;

    /** Where tubes meet. */
    public record Joint(int x, int y, int z) {
        public float px() {
            return x / HALF;
        }

        public float py() {
            return y / HALF;
        }

        public float pz() {
            return z / HALF;
        }

        /** Whether it's in the car's middle, and so there once and not twice. */
        public boolean isMiddle() {
            return x == 0;
        }
    }

    /**
     * What's between two joints: from {@code a} to {@code b} on the same side of the car; or, if it goes {@code across}, to {@code b} on the
     * other side. ({@code b} can be {@code a}, then.)
     */
    public record Tube(int a, int b, boolean across, Gauge gauge) {
        public boolean isSame(Tube other) {
            return a == other.a && b == other.b && across == other.across;
        }
    }

    /** How thick a tube is: across and its wall, in millimeters, and how thick it's drawn, in pixels. The last is square. */
    public enum Gauge {
        THIN(32.0, 2.0, 0.34F), STANDARD(45.0, 2.6, 0.46F), HEAVY(60.0, 3.4, 0.62F), BOX(80.0, 4.0, 0.8F);

        public final double across;
        public final double wall;
        /** Half how thick it's drawn. */
        public final float half;

        Gauge(double across, double wall, float half) {
            this.across = across;
            this.wall = wall;
            this.half = half;
        }

        public boolean isSquare() {
            return this == BOX;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("chassis.reikocars.gauge." + id());
        }
    }

    /** What its tubes are made of: how stiff that is (GPa), how heavy (kg to a cubic meter), and how much it takes to bend it for good once it's been welded (MPa). */
    public enum Metal {
        STEEL(205.0, 7850.0, 235.0, 0xBCC0C8, 0x868B95), CHROMOLY(205.0, 7850.0, 470.0, 0x8C919B, 0x5E636D), ALLOY(69.0, 2700.0, 150.0, 0xD6DAE0, 0xA9AEB6);

        public final double stiff;
        public final double heavy;
        public final double yield;
        /** What it looks like, and in its shadows. */
        public final int light;
        public final int dark;

        Metal(double stiff, double heavy, double yield, int light, int dark) {
            this.stiff = stiff;
            this.heavy = heavy;
            this.yield = yield;
            this.light = light;
            this.dark = dark;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("chassis.reikocars.metal." + id());
        }
    }

    /** Something about how big it is that can be changed: a car's {@link Size}, a motorcycle's {@link Stance}, or a big rig's or a bus's {@link Line}. */
    public interface Measure {
        int ordinal();

        /** Which of a design's sizes it is. */
        default int at() {
            return ordinal();
        }

        String name();

        /** Whether it's which wheel, and so not more or less of something. */
        boolean isWheel();

        default String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        default Component displayName() {
            return Component.translatable("chassis.reikocars.size." + id());
        }
    }

    /** A size of the body that can be changed: by how much more or less than its nose, cabin and tail come with, but for the wheels', which are their radius. */
    public enum Size implements Measure {
        /** From the front wheels back to the doors, and from the nose to the front wheels. */
        DASH, OVERHANG,
        CABIN,
        /** From the cabin to the back wheels, and from those to the tail. */
        BACK, TAIL,
        WIDTH, BELT, GLASS, FRONT_TRACK, REAR_TRACK, RIDE, FRONT_WHEEL, REAR_WHEEL;

        private static final List<Measure> ALL = List.of(values());

        @Override
        public boolean isWheel() {
            return this == FRONT_WHEEL || this == REAR_WHEEL;
        }
    }

    /**
     * How a motorcycle stands, by how much more or less that is than on the ordinary frame it started from: its fork's lean in degrees, and
     * everything else in half pixels. The last few are which one of a few it has, counted on from the one it came with.
     */
    public enum Stance implements Measure {
        /** How far its fork leans back. */
        RAKE,
        /** How high its steering head is, and how far out in front. */
        HEAD, REACH,
        /** How high its engine is, and its seat; how far back the seat starts, and how long that is. */
        ENGINE, SEAT, PERCH, BENCH,
        /** How far back its back wheel is. */
        SWING,
        /** How big an engine it has room for, which wheels it has, and whether its back end is the other way: rigid if it had springs, or sprung if it had none. */
        ROOM, FRONT_WHEEL, REAR_WHEEL, RIGID;

        private static final List<Measure> ALL = List.of(values());

        @Override
        public boolean isWheel() {
            return ordinal() >= ROOM.ordinal();
        }

        @Override
        public Component displayName() {
            return Component.translatable("chassis.reikocars.stance." + id());
        }
    }

    /**
     * What's drawn of a big rig's or a bus's body: how far each dot along one of its lines is moved from where it'd be, in half pixels. The first
     * lines are what it looks like from the side, and are moved up and down; the next what it looks like from above, moved out and in; and then
     * there's how far the top of its windshield and the top of its back lean back.
     */
    public enum Line implements Measure {
        /** The hood, at the grille and halfway along; it always meets the windshield. */
        HOOD_TIP, HOOD_MIDDLE,
        /** The roof: over the windshield, halfway along the cabin, at the back of that, and behind there halfway and at the very back. */
        ROOF_FRONT, ROOF_MIDDLE, ROOF_CABIN, ROOF_BEHIND, ROOF_TAIL,
        /** Its sides: at the grille, at the windshield, halfway along the cabin, at the back of that, and at the very back. */
        SIDE_TIP, SIDE_FRONT, SIDE_MIDDLE, SIDE_CABIN, SIDE_TAIL,
        LEAN_FRONT, LEAN_BACK,
        /** Whether its lines have corners in them where they're drawn: round otherwise. */
        SHARP;

        private static final List<Measure> ALL = java.util.stream.Stream.concat(Size.ALL.stream(), java.util.Arrays.stream(values())).toList();

        @Override
        public int at() {
            return Size.ALL.size() + ordinal();
        }

        @Override
        public boolean isWheel() {
            return false;
        }

        /** Whether it's a dot on what's seen from the side. */
        public boolean isTop() {
            return ordinal() <= ROOF_TAIL.ordinal();
        }

        public boolean isHood() {
            return this == HOOD_TIP || this == HOOD_MIDDLE;
        }

        /** Whether it's a dot on what's seen from above. */
        public boolean isSide() {
            return ordinal() >= SIDE_TIP.ordinal() && ordinal() <= SIDE_TAIL.ordinal();
        }

        @Override
        public Component displayName() {
            return Component.translatable("chassis.reikocars.line_dot." + id());
        }
    }

    /** Whose nose, cabin and tail there are to choose from: one ordinary frame for each different one. */
    public static final List<CarType> NOSES = List.of(CarType.COMPACT_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.SPORT_FRAME, CarType.LOWRIDER_FRAME, CarType.HOT_ROD_FRAME,
            CarType.ROADSTER_FRAME, CarType.HIGHBOY_FRAME, CarType.VAN_FRAME, CarType.PICKUP_FRAME);
    public static final List<CarType> CABINS = List.of(CarType.MICRO_FRAME, CarType.COMPACT_FRAME, CarType.MIDSIZE_FRAME, CarType.LIMO_FRAME, CarType.SPORT_FRAME, CarType.LOWRIDER_FRAME,
            CarType.ROADSTER_FRAME, CarType.HIGHBOY_FRAME, CarType.PICKUP_FRAME, CarType.OFF_ROAD_FRAME);
    public static final List<CarType> TAILS = List.of(CarType.MICRO_FRAME, CarType.HOT_ROD_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.SPORT_FRAME, CarType.LOWRIDER_FRAME,
            CarType.ROADSTER_FRAME, CarType.HIGHBOY_FRAME, CarType.OFF_ROAD_FRAME, CarType.PICKUP_FRAME, CarType.HAULER_FRAME, CarType.VAN_FRAME);

    /** The same for big rigs and buses. */
    public static final List<CarType> HEAVY_NOSES = List.of(CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME, CarType.CABOVER_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME);
    public static final List<CarType> HEAVY_CABINS = List.of(CarType.DAY_CAB_FRAME, CarType.CABOVER_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME);
    public static final List<CarType> HEAVY_TAILS = HEAVY_NOSES;

    /** The motorcycles there are to start from. */
    public static final List<CarType> BIKES = List.of(CarType.CHOPPER_FRAME, CarType.BOBBER_FRAME, CarType.TOURER_FRAME, CarType.SUPERBIKE_FRAME, CarType.CAFE_FRAME, CarType.MOTOCROSS_FRAME,
            CarType.ADVENTURE_FRAME, CarType.MINI_BIKE_FRAME);

    /** What its tubes are covered in: nothing, the car's own paint, or powder in one of the sixteen dyes' colors after that. */
    public static final int BARE = 0;
    public static final int CAR_COLOR = 1;
    public static final int COLORS = 18;

    public final String name;
    public final Metal metal;
    public final int finish;
    public final CarType nose;
    public final CarType cabin;
    public final CarType tail;
    public final boolean rearEngine;
    private final int[] sizes;
    public final List<Joint> joints;
    public final List<Tube> tubes;
    /** Where everything is on it, if it's a motorcycle's; or null. */
    @Nullable
    public final BikeStance stance;
    private final byte[] bytes;
    private final int hash;

    private FrameDesign(String name, Metal metal, int finish, CarType nose, CarType cabin, CarType tail, boolean rearEngine, int[] sizes, List<Joint> joints, List<Tube> tubes) {
        this.name = name;
        this.metal = metal;
        this.finish = finish;
        this.nose = nose;
        this.cabin = cabin;
        this.tail = tail;
        this.rearEngine = rearEngine;
        this.sizes = sizes;
        this.joints = joints;
        this.tubes = tubes;
        this.stance = BIKES.contains(cabin) ? new BikeStance(cabin, sizes) : null;
        this.bytes = write();
        this.hash = Arrays.hashCode(bytes);
    }

    /** One with all of that, or as near to it as can be made: a size that's too much for its body is as much as there can be, and tubes to nowhere are left out. */
    public static FrameDesign of(String name, Metal metal, int finish, CarType nose, CarType cabin, CarType tail, boolean rearEngine, int[] sizes, List<Joint> joints, List<Tube> tubes) {
        boolean bike = BIKES.contains(cabin);
        boolean heavy = cabin.isHeavyFrame();
        if (heavy) {
            // (A long nose has a day cab behind it. What's flat in front is flat all the way down; and under a coach's floor there's only room for an engine at the back.)
            cabin = cabin == CarType.LONG_NOSE_FRAME ? CarType.DAY_CAB_FRAME : cabin;
            nose = HEAVY_NOSES.contains(nose) && isFlat(nose) == isFlat(cabin) ? nose : cabin;
            tail = cabin == CarType.COACH_FRAME ? cabin : HEAVY_TAILS.contains(tail) ? tail : cabin;
            rearEngine = tail == CarType.COACH_FRAME && (rearEngine || cabin == tail);
        } else {
            nose = bike ? cabin : NOSES.contains(nose) ? nose : CarType.MIDSIZE_FRAME;
            cabin = bike || CABINS.contains(cabin) ? cabin : CarType.MIDSIZE_FRAME;
            tail = bike ? cabin : TAILS.contains(tail) ? tail : CarType.MIDSIZE_FRAME;
            rearEngine &= !bike;
        }
        int[] fits = bike ? BikeStance.fitting(cabin, sizes) : Shell.fitting(nose, cabin, tail, sizes);
        List<Joint> places = new ArrayList<>();
        int far = heavy ? HEAVY_FURTHEST : FURTHEST;
        for (Joint joint : joints.subList(0, Math.min(JOINTS, joints.size()))) {
            places.add(new Joint(Math.clamp(joint.x, 0, WIDEST), Math.clamp(joint.y, 1, heavy ? HEAVY_HIGHEST : HIGHEST), Math.clamp(joint.z, -far, far)));
        }
        Set<Tube> kept = new LinkedHashSet<>();
        for (Tube tube : tubes) {
            Tube right = tidy(tube, places);
            if (right != null && kept.size() < TUBES && kept.stream().noneMatch(right::isSame)) {
                kept.add(right);
            }
        }
        return new FrameDesign(clean(name), metal, Math.clamp(finish, 0, COLORS - 1), nose, cabin, tail, rearEngine, fits, List.copyOf(places), List.copyOf(kept));
    }

    /** {@code tube} the way round it's always written down; null if it goes nowhere. */
    @Nullable
    private static Tube tidy(Tube tube, List<Joint> joints) {
        int a = Math.min(tube.a, tube.b);
        int b = Math.max(tube.a, tube.b);
        if (a < 0 || b >= joints.size()) {
            return null;
        }
        // (To something in the middle, there's no other side.)
        boolean across = tube.across && !joints.get(a).isMiddle() && !joints.get(b).isMiddle();
        return a == b && !across || !across && joints.get(a).equals(joints.get(b)) ? null : new Tube(a, b, across, tube.gauge);
    }

    /** A name anybody could read: no control characters, and not too long. */
    public static String clean(String name) {
        String out = net.minecraft.util.StringUtil.filterText(name).strip();
        return out.length() > NAME ? out.substring(0, NAME).strip() : out;
    }

    /** How many ends of tubes meet at {@code joint}: with only one, there's nothing to weld there. */
    public int ends(int joint) {
        int out = 0;
        for (Tube tube : tubes) {
            boolean here = tube.a == joint || tube.b == joint;
            int other = tube.a == joint ? tube.b : tube.a;
            // (In the middle, what comes from one side comes from the other as well.)
            out += !here ? 0 : joints.get(joint).isMiddle() && !joints.get(other).isMiddle() ? 2 : 1;
        }
        return out + (out > 0 && isAtHead(joint) ? 1 : 0);
    }

    /** Whether {@code joint} is on a motorcycle's steering head, and what goes to it is welded to that. */
    public boolean isAtHead(int joint) {
        Joint at = joints.get(joint);
        return stance != null && at.isMiddle() && stance.toHead(at.py(), at.pz() + stance.gz) < 0.75F;
    }

    /** Whether it's a motorcycle's. */
    public boolean isBike() {
        return stance != null;
    }

    /** Whether it's a big rig's or a bus's. */
    public boolean isHeavy() {
        return cabin.isHeavyFrame();
    }

    /** Whether it's a bus's, or has a bus's cabin at least. */
    public boolean isBus() {
        return cabin.isBusFrame();
    }

    /** How much thicker its tubes are than a car's, wall and all: a big rig's and a bus's are. */
    public float stout() {
        return isHeavy() ? 1.55F : 1.0F;
    }

    /** Half how thick one of its tubes is drawn. */
    public float half(Gauge gauge) {
        return gauge.half * stout();
    }

    /** Whether a big rig or a bus has no hood: its engine's under its cab, or behind. */
    public static boolean isFlat(CarType type) {
        return type == CarType.CABOVER_FRAME || type == CarType.COACH_FRAME;
    }

    /** Everything about how big it is that can be changed. */
    public List<Measure> measures() {
        return measures(cabin);
    }

    private static List<Measure> measures(CarType cabin) {
        return BIKES.contains(cabin) ? Stance.ALL : cabin.isHeavyFrame() ? Line.ALL : Size.ALL;
    }

    /** What one of those is called on this: a bus is made longer by the row. */
    public Component nameOf(Measure measure) {
        return measure == Size.CABIN && isBus() ? Component.translatable("chassis.reikocars.size.rows") : measure.displayName();
    }

    /** The least and the most {@code of} can be, with the rest of it as it is. */
    public int[] range(Measure of) {
        return of instanceof Stance stance ? BikeStance.range(cabin, sizes, stance) : Shell.range(nose, cabin, tail, sizes, of);
    }

    /** The noses, cabins and tails there are for one like this. */
    public List<CarType> noses() {
        return isHeavy() ? HEAVY_NOSES : NOSES;
    }

    public List<CarType> cabins() {
        return isHeavy() ? HEAVY_CABINS : CABINS;
    }

    public List<CarType> tails() {
        return isHeavy() ? cabin == CarType.COACH_FRAME ? List.of(cabin) : HEAVY_TAILS : TAILS;
    }

    /** Whether there's a choice of where its engine goes. */
    public boolean canMoveEngine() {
        return !isBike() && (!isHeavy() || tail == CarType.COACH_FRAME && cabin != tail);
    }

    /** The same with nothing longer or shorter than it came. */
    public FrameDesign ordinary() {
        return with(new int[measures().size()]);
    }

    /** One of an ordinary {@code type}'s sizes, with no tubes: a motorcycle's, or a car's with that nose, cabin and tail. */
    public static FrameDesign blank(CarType type) {
        return of("", Metal.STEEL, BARE, type, type, type, false, new int[measures(type).size()], List.of(), List.of());
    }

    public int size(Measure size) {
        return size.at() < sizes.length ? sizes[size.at()] : 0;
    }

    public int[] sizes() {
        return sizes.clone();
    }

    /** What it's called: by its maker, or just what it is. */
    public Component displayName() {
        return name.isEmpty() ? Component.translatable(isBike() ? "chassis.reikocars.bike_frame" : isBus() ? "chassis.reikocars.bus_frame" : isHeavy() ? "chassis.reikocars.rig_frame" : "chassis.reikocars.frame") : Component.literal(name);
    }

    /** The color of its tubes, or -1 if they're bare or the car's. */
    public int color() {
        return finish < 2 ? -1 : DyeColor.byId(finish - 2).getTextureDiffuseColor() & 0xFFFFFF;
    }

    /** What ordinary frame a car on this counts as: its cabin's. */
    public CarType type() {
        return cabin;
    }

    // ---- the same with something else about it ----

    public FrameDesign named(String name) {
        return of(name, metal, finish, nose, cabin, tail, rearEngine, sizes, joints, tubes);
    }

    public FrameDesign of(Metal metal) {
        return of(name, metal, finish, nose, cabin, tail, rearEngine, sizes, joints, tubes);
    }

    public FrameDesign finished(int finish) {
        return of(name, metal, finish, nose, cabin, tail, rearEngine, sizes, joints, tubes);
    }

    public FrameDesign with(List<Joint> joints, List<Tube> tubes) {
        return of(name, metal, finish, nose, cabin, tail, rearEngine, sizes, joints, tubes);
    }

    public FrameDesign with(Measure size, int value) {
        int[] all = sizes.clone();
        all[size.at()] = value;
        return of(name, metal, finish, nose, cabin, tail, rearEngine, all, joints, tubes);
    }

    public FrameDesign with(int[] sizes) {
        return of(name, metal, finish, nose, cabin, tail, rearEngine, sizes, joints, tubes);
    }

    public FrameDesign lines(CarType nose, CarType cabin, CarType tail) {
        if (cabin.isHeavyFrame() && isFlat(nose) != isFlat(cabin)) {
            if (nose != this.nose) { // (a flat nose wants a flat cabin behind it, and the other way round)
                cabin = switch (cabin) {
                    case CABOVER_FRAME -> CarType.DAY_CAB_FRAME;
                    case COACH_FRAME -> CarType.SCHOOL_BUS_FRAME;
                    case SCHOOL_BUS_FRAME -> CarType.COACH_FRAME;
                    default -> CarType.CABOVER_FRAME;
                };
            } else {
                nose = cabin;
            }
        }
        // (What came with the last one's engine at the back doesn't stay there for nothing.)
        boolean behind = rearEngine && !(this.cabin == CarType.COACH_FRAME && cabin != this.cabin);
        return of(name, metal, finish, nose, cabin, tail, behind, sizes, joints, tubes);
    }

    public FrameDesign engineBehind(boolean behind) {
        return of(name, metal, finish, nose, cabin, tail, behind, sizes, joints, tubes);
    }

    /** Whether the body on it's the same as on {@code other}, whatever its tubes are. */
    public boolean isShapedLike(FrameDesign other) {
        return nose == other.nose && cabin == other.cabin && tail == other.tail && rearEngine == other.rearEngine && Arrays.equals(sizes, other.sizes);
    }

    // ---- written down ----

    private byte[] write() {
        ByteBuf out = Unpooled.buffer();
        out.writeByte(isBike() ? 2 : isHeavy() ? 3 : 1);
        out.writeByte(metal.ordinal() | finish << 2);
        if (isBike()) {
            out.writeByte(BIKES.indexOf(cabin));
        } else {
            out.writeByte((isHeavy() ? HEAVY_NOSES : NOSES).indexOf(nose) | (rearEngine ? 0x40 : 0));
            out.writeByte((isHeavy() ? HEAVY_CABINS : CABINS).indexOf(cabin));
            out.writeByte((isHeavy() ? HEAVY_TAILS : TAILS).indexOf(tail));
        }
        for (int size : sizes) {
            out.writeByte(size);
        }
        byte[] letters = name.getBytes(StandardCharsets.UTF_8);
        out.writeByte(letters.length).writeBytes(letters);
        out.writeByte(joints.size());
        for (Joint joint : joints) {
            out.writeByte(joint.x).writeByte(joint.y).writeShort(joint.z);
        }
        out.writeByte(tubes.size());
        for (Tube tube : tubes) {
            out.writeShort(tube.a | tube.b << 6 | tube.gauge.ordinal() << 12 | (tube.across ? 0x4000 : 0));
        }
        byte[] all = new byte[out.readableBytes()];
        out.readBytes(all);
        return all;
    }

    /** The one that was written down as {@code bytes}, or null if that isn't one. */
    @Nullable
    public static FrameDesign read(byte[] bytes) {
        ByteBuf in = Unpooled.wrappedBuffer(bytes);
        try {
            int kind = in.readByte();
            if (kind < 1 || kind > 3) {
                return null;
            }
            boolean bike = kind == 2;
            boolean heavy = kind == 3;
            int first = in.readUnsignedByte();
            int front = in.readUnsignedByte();
            CarType nose = bike ? BIKES.get(front) : (heavy ? HEAVY_NOSES : NOSES).get(front & 0x3F);
            CarType cabin = bike ? nose : (heavy ? HEAVY_CABINS : CABINS).get(in.readUnsignedByte());
            CarType tail = bike ? nose : (heavy ? HEAVY_TAILS : TAILS).get(in.readUnsignedByte());
            int[] sizes = new int[measures(cabin).size()];
            for (int i = 0; i < sizes.length; i++) {
                sizes[i] = in.readByte();
            }
            byte[] letters = new byte[in.readUnsignedByte()];
            in.readBytes(letters);
            List<Joint> joints = new ArrayList<>();
            for (int i = in.readUnsignedByte(); i > 0; i--) {
                joints.add(new Joint(in.readUnsignedByte(), in.readUnsignedByte(), in.readShort()));
            }
            List<Tube> tubes = new ArrayList<>();
            for (int i = in.readUnsignedByte(); i > 0; i--) {
                int tube = in.readUnsignedShort();
                tubes.add(new Tube(tube & 63, tube >> 6 & 63, (tube & 0x4000) != 0, Gauge.values()[tube >> 12 & 3]));
            }
            return in.isReadable() ? null : of(new String(letters, StandardCharsets.UTF_8), Metal.values()[first & 3], first >> 2, nose, cabin, tail, !bike && (front & 0x40) != 0, sizes, joints, tubes);
        } catch (IndexOutOfBoundsException e) {
            return null;
        }
    }

    /** All there is to it, in letters. */
    public String code() {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Nullable
    public static FrameDesign of(String code) {
        try {
            return code.length() > 2000 ? null : read(Base64.getUrlDecoder().decode(code));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** A code to give somebody else, which says if a letter of it's gone missing on the way. */
    public String share() {
        String code = code();
        return MARK + code + "-" + check(code);
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static FrameDesign shared(String text) {
        String code = text.strip();
        if (!code.startsWith(MARK) || code.length() < MARK.length() + 6) {
            return null;
        }
        String middle = code.substring(MARK.length(), code.length() - 5);
        return code.endsWith("-" + check(middle)) ? of(middle) : null;
    }

    private static String check(String code) {
        CRC32 sum = new CRC32();
        sum.update(code.getBytes(StandardCharsets.UTF_8));
        return String.format(Locale.ROOT, "%04X", sum.getValue() & 0xFFFF);
    }

    public static final Codec<FrameDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        FrameDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a frame's design: " + code) : DataResult.success(design);
    }, FrameDesign::code);

    public static final StreamCodec<ByteBuf, FrameDesign> STREAM_CODEC = StreamCodec.of((buffer, design) -> {
        buffer.writeShort(design.bytes.length);
        buffer.writeBytes(design.bytes);
    }, buffer -> {
        byte[] bytes = new byte[Math.min(buffer.readUnsignedShort(), 2000)];
        buffer.readBytes(bytes);
        FrameDesign design = read(bytes);
        if (design == null) {
            throw new io.netty.handler.codec.DecoderException("Not a frame's design");
        }
        return design;
    });

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof FrameDesign design && design.hash == hash && Arrays.equals(design.bytes, bytes);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return "FrameDesign[" + name + ", " + joints.size() + " joints, " + tubes.size() + " tubes]";
    }
}
