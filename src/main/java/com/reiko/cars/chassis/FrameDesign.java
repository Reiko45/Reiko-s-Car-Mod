package com.reiko.cars.chassis;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.car.CarType;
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

    /** A size of the body that can be changed: by how much more or less than its nose, cabin and tail come with, but for the wheels', which are their radius. */
    public enum Size {
        /** From the front wheels back to the doors, and from the nose to the front wheels. */
        DASH, OVERHANG,
        CABIN,
        /** From the cabin to the back wheels, and from those to the tail. */
        BACK, TAIL,
        WIDTH, BELT, GLASS, FRONT_TRACK, REAR_TRACK, RIDE, FRONT_WHEEL, REAR_WHEEL;

        public boolean isWheel() {
            return this == FRONT_WHEEL || this == REAR_WHEEL;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("chassis.reikocars.size." + id());
        }
    }

    /** Whose nose, cabin and tail there are to choose from: one ordinary frame for each different one. */
    public static final List<CarType> NOSES = List.of(CarType.COMPACT_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.SPORT_FRAME, CarType.LOWRIDER_FRAME, CarType.HOT_ROD_FRAME,
            CarType.ROADSTER_FRAME, CarType.HIGHBOY_FRAME, CarType.VAN_FRAME, CarType.PICKUP_FRAME);
    public static final List<CarType> CABINS = List.of(CarType.MICRO_FRAME, CarType.COMPACT_FRAME, CarType.MIDSIZE_FRAME, CarType.LIMO_FRAME, CarType.SPORT_FRAME, CarType.LOWRIDER_FRAME,
            CarType.ROADSTER_FRAME, CarType.HIGHBOY_FRAME, CarType.PICKUP_FRAME, CarType.OFF_ROAD_FRAME);
    public static final List<CarType> TAILS = List.of(CarType.MICRO_FRAME, CarType.HOT_ROD_FRAME, CarType.MIDSIZE_FRAME, CarType.CRUISER_FRAME, CarType.SPORT_FRAME, CarType.LOWRIDER_FRAME,
            CarType.ROADSTER_FRAME, CarType.HIGHBOY_FRAME, CarType.OFF_ROAD_FRAME, CarType.PICKUP_FRAME, CarType.HAULER_FRAME, CarType.VAN_FRAME);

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
        this.bytes = write();
        this.hash = Arrays.hashCode(bytes);
    }

    /** One with all of that, or as near to it as can be made: a size that's too much for its body is as much as there can be, and tubes to nowhere are left out. */
    public static FrameDesign of(String name, Metal metal, int finish, CarType nose, CarType cabin, CarType tail, boolean rearEngine, int[] sizes, List<Joint> joints, List<Tube> tubes) {
        nose = NOSES.contains(nose) ? nose : CarType.MIDSIZE_FRAME;
        cabin = CABINS.contains(cabin) ? cabin : CarType.MIDSIZE_FRAME;
        tail = TAILS.contains(tail) ? tail : CarType.MIDSIZE_FRAME;
        int[] fits = Shell.fitting(nose, cabin, tail, sizes);
        List<Joint> places = new ArrayList<>();
        for (Joint joint : joints.subList(0, Math.min(JOINTS, joints.size()))) {
            places.add(new Joint(Math.clamp(joint.x, 0, WIDEST), Math.clamp(joint.y, 1, HIGHEST), Math.clamp(joint.z, -FURTHEST, FURTHEST)));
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
        return out;
    }

    public int size(Size size) {
        return sizes[size.ordinal()];
    }

    public int[] sizes() {
        return sizes.clone();
    }

    /** What it's called: by its maker, or just what it is. */
    public Component displayName() {
        return name.isEmpty() ? Component.translatable("chassis.reikocars.frame") : Component.literal(name);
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

    public FrameDesign with(Size size, int value) {
        int[] all = sizes.clone();
        all[size.ordinal()] = value;
        return of(name, metal, finish, nose, cabin, tail, rearEngine, all, joints, tubes);
    }

    public FrameDesign with(int[] sizes) {
        return of(name, metal, finish, nose, cabin, tail, rearEngine, sizes, joints, tubes);
    }

    public FrameDesign lines(CarType nose, CarType cabin, CarType tail) {
        return of(name, metal, finish, nose, cabin, tail, rearEngine, sizes, joints, tubes);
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
        out.writeByte(1);
        out.writeByte(metal.ordinal() | finish << 2);
        out.writeByte(NOSES.indexOf(nose) | (rearEngine ? 0x40 : 0));
        out.writeByte(CABINS.indexOf(cabin));
        out.writeByte(TAILS.indexOf(tail));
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
            if (in.readByte() != 1) {
                return null;
            }
            int first = in.readUnsignedByte();
            int nose = in.readUnsignedByte();
            CarType cabin = CABINS.get(in.readUnsignedByte());
            CarType tail = TAILS.get(in.readUnsignedByte());
            int[] sizes = new int[Size.values().length];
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
            return in.isReadable() ? null : of(new String(letters, StandardCharsets.UTF_8), Metal.values()[first & 3], first >> 2, NOSES.get(nose & 0x3F), cabin, tail, (nose & 0x40) != 0, sizes, joints, tubes);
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
