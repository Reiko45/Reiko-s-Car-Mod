package com.reiko.cars.chassis;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.trailer.TrailerType;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

/**
 * A trailer somebody's drawn up at a Frame Table: three lines, which are how wide its bed is, how high that is, and how high a roof over it
 * would be, all from its front to its back; its axles and what sort of wheels are on those; and how it's hitched. It never changes: every
 * change makes another.
 *
 * <p>Each line goes through a few dots, straight from corner to corner and bending through the ones that are smooth. Those are measured in
 * half pixels (32 to a block), back from the bed's front edge and up from the ground, or out from the middle. Everywhere else it's in
 * pixels, about the middle of the bed, as {@link com.reiko.cars.custom.TrailerFrame} has it.
 */
public final class TrailerDesign {
    public static final int NAME = FrameDesign.NAME;
    /** What a code to share starts with. */
    public static final String MARK = "RCT1-";
    /** Half pixels to a pixel. */
    public static final float HALF = 2.0F;
    public static final int AXLES = 4;
    /** The least and the most dots there are to a line, and how near each other two can be, in half pixels. */
    public static final int FEWEST = 2;
    public static final int DOTS = 8;
    private static final int APART = 2;
    /** The smallest and the largest wheels, by how far it is from the hub to the ground. */
    public static final int LEAST_WHEEL = 5;
    public static final int MOST_WHEEL = 8;
    /** How wide a tire is, from the smallest. */
    private static final float[] TREADS = {3.6F, 4.4F, 5.0F, 5.6F};
    /** How much further up what's on the deck stands than the frame's top. */
    public static final float DECK = 1.4F;
    /** How high what goes on a tow ball is, and on a fifth wheel; and how low a frame can be right over that. */
    public static final float BALL_HIGH = 10.0F;
    public static final float PIN_HIGH = 18.0F;
    public static final float OVER_PIN = 19.4F;
    /** How low a roof can be over the deck. */
    public static final float LEAST_TALL = 8.0F;
    /** What of a frame with its wheels underneath is the joists that lie across its beams. */
    public static final float JOIST = 1.2F;

    /** What it's hitched to. */
    public enum Hitch {
        BALL(36, 120, 24, 48), FIFTH(60, 160, -40, 44);

        /** How short and how long a bed can be, in pixels, and how far ahead of that its coupler. */
        public final int shortest;
        public final int longest;
        public final int least;
        public final int most;

        Hitch(int shortest, int longest, int least, int most) {
            this.shortest = shortest;
            this.longest = longest;
            this.least = least;
            this.most = most;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("chassis.reikocars.hitch." + id());
        }
    }

    /** One of the three lines it's drawn with; how low and how high each can go, in half pixels. */
    public enum Line {
        /** How far out its edge is. */
        PLAN(3, 40),
        /** How high its frame's top is. */
        FLOOR(10, 56),
        /** And its roof, if it has one. */
        ROOF(36, 144);

        public final int least;
        public final int most;

        Line(int least, int most) {
            this.least = least;
            this.most = most;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Somewhere a line goes through: how far back that is, how far out or up, and whether it bends there or has a corner. */
    public record Dot(int z, int at, boolean smooth) {
        public float pz() {
            return z / HALF;
        }

        public float pat() {
            return at / HALF;
        }
    }

    public final String name;
    public final Metal metal;
    /** What it's covered in, as a {@link FrameDesign#finish} is. */
    public final int finish;
    public final Hitch hitch;
    /** What its rails are made of. */
    public final Gauge gauge;
    /** How big its wheels are: 5 to 8. */
    public final int wheel;
    /** Whether those are beside the bed, not under it; and whether there are two of them on each end of an axle. */
    public final boolean outside;
    public final boolean dual;
    /** How long its bed is, and how far ahead of it its coupler; or if that's under the bed, less than 0. */
    public final int length;
    public final int reach;
    private final int[] axles;
    private final List<List<Dot>> lines;
    private final float[][][] curves = new float[Line.values().length][][];
    private final byte[] bytes;
    private final int hash;

    private TrailerDesign(String name, Metal metal, int finish, Hitch hitch, Gauge gauge, int wheel, boolean outside, boolean dual, int length, int reach, int[] axles, List<List<Dot>> lines) {
        this.name = name;
        this.metal = metal;
        this.finish = finish;
        this.hitch = hitch;
        this.gauge = gauge;
        this.wheel = wheel;
        this.outside = outside;
        this.dual = dual;
        this.length = length;
        this.reach = reach;
        this.axles = axles;
        this.lines = lines;
        for (Line line : Line.values()) {
            curves[line.ordinal()] = curve(lines.get(line.ordinal()));
        }
        this.bytes = write();
        this.hash = Arrays.hashCode(bytes);
    }

    /** One with all of that, or as near to it as can be made: what's too much is as much as there can be, and no two axles are in the same place. */
    public static TrailerDesign of(String name, Metal metal, int finish, Hitch hitch, Gauge gauge, int wheel, boolean outside, boolean dual, int length, int reach, int[] axles, List<List<Dot>> lines) {
        int size = Math.clamp(wheel, LEAST_WHEEL, MOST_WHEEL);
        int all = Math.clamp(length, hitch.shortest, hitch.longest);
        int ahead = Math.clamp(reach, hitch.least, hitch.most);
        if (hitch == Hitch.FIFTH) { // (it's either well ahead, on a neck, or under the bed)
            ahead = ahead >= 8 ? Math.max(20, ahead) : Math.min(-6, ahead);
        }
        List<List<Dot>> fits = new ArrayList<>();
        for (Line line : Line.values()) {
            fits.add(fitting(line, line.ordinal() < lines.size() ? lines.get(line.ordinal()) : List.of(), all * 2));
        }
        return new TrailerDesign(FrameDesign.clean(name), metal, Math.clamp(finish, 0, FrameDesign.COLORS - 1), hitch, gauge, size, outside, dual && !outside, all, ahead, fitting(axles, size, all * 2), List.copyOf(fits));
    }

    /** Dots in order from the front to the back, no two in the same place, with one at each end. */
    private static List<Dot> fitting(Line line, List<Dot> dots, int length) {
        List<Dot> in = new ArrayList<>(dots.subList(0, Math.min(DOTS, dots.size())));
        in.sort(Comparator.comparingInt(Dot::z));
        while (in.size() < FEWEST) {
            in.add(new Dot(in.isEmpty() ? 0 : length, in.isEmpty() ? (line.least + line.most) / 2 : in.getFirst().at, false));
        }
        List<Dot> out = new ArrayList<>();
        int last = in.size() - 1;
        int before = -APART;
        for (int i = 0; i <= last; i++) {
            Dot dot = in.get(i);
            int z = i == 0 ? 0 : i == last ? length : Math.clamp(dot.z, before + APART, length - (last - i) * APART);
            before = z;
            // (Its back's to be wide enough for something to go in there.)
            int least = line == Line.PLAN && i == last ? 8 : line.least;
            out.add(new Dot(z, Math.clamp(dot.at, least, line.most), dot.smooth));
        }
        return List.copyOf(out);
    }

    /** Axles in order from the front, with room for their wheels between them and all of them under the bed. */
    private static int[] fitting(int[] axles, int wheel, int length) {
        int apart = apart(wheel);
        int edge = wheel * 2;
        int most = Math.clamp((length - 2 * edge) / apart + 1, 1, AXLES);
        int[] out = Arrays.copyOf(axles.length == 0 ? new int[] {length * 6 / 10} : axles, Math.clamp(axles.length, 1, most));
        Arrays.sort(out);
        for (int i = 0; i < out.length; i++) {
            out[i] = Math.clamp(out[i], i == 0 ? edge : out[i - 1] + apart, Math.max(edge + i * apart, length - edge));
        }
        for (int i = out.length - 1; i >= 0; i--) {
            out[i] = Math.min(out[i], length - edge - (out.length - 1 - i) * apart);
        }
        return out;
    }

    /** How near each other two axles with wheels that big can be, in half pixels. */
    public static int apart(int wheel) {
        return wheel * 4 + 3;
    }

    // ---------------------------------------------------------------- what it comes to

    public float front() {
        return -length / 2.0F;
    }

    public float back() {
        return length / 2.0F;
    }

    /** Where its coupler or its kingpin is. */
    public float coupler() {
        return front() - reach;
    }

    /** Whether that's under the bed, as a semi trailer's is. */
    public boolean isPinUnder() {
        return reach < 0;
    }

    /** Whether there's a neck that goes up and over the back of a truck. */
    public boolean hasNeck() {
        return hitch == Hitch.FIFTH && reach > 0;
    }

    public List<Dot> dots(Line line) {
        return lines.get(line.ordinal());
    }

    public int axleCount() {
        return axles.length;
    }

    /** Where they are, from the bed's front in half pixels. */
    public int[] axlesAt() {
        return axles.clone();
    }

    /** Where axle {@code i} is. */
    public float axle(int i) {
        return front() + axles[i] / HALF;
    }

    /** How high or how far out {@code line} is, {@code z} back from the middle of the bed. */
    public float at(Line line, float z) {
        return along(curves[line.ordinal()], z - front());
    }

    /** Half how wide it is there. */
    public float widthAt(float z) {
        return at(Line.PLAN, z);
    }

    /** How high the top of its frame is there: what's on the deck stands {@link #DECK} above that. */
    public float floorAt(float z) {
        return at(Line.FLOOR, z);
    }

    /** How high a roof is over the deck there. */
    public float tallAt(float z) {
        return Math.max(LEAST_TALL, at(Line.ROOF, z) - floorAt(z) - DECK);
    }

    public float width() {
        float out = 0.0F;
        for (float[] point : curves[Line.PLAN.ordinal()]) {
            out = Math.max(out, point[1]);
        }
        return out;
    }

    /** The widest it is from {@code from} to {@code to}, or the narrowest. */
    public float width(float from, float to, boolean widest) {
        float out = widest ? 0.0F : Float.MAX_VALUE;
        for (int i = 0; i <= 12; i++) {
            float is = widthAt(from + (to - from) * i / 12.0F);
            out = widest ? Math.max(out, is) : Math.min(out, is);
        }
        return out;
    }

    /** The highest its floor is from {@code from} to {@code to}, or the lowest. */
    public float floor(float from, float to, boolean highest) {
        float out = highest ? 0.0F : Float.MAX_VALUE;
        for (int i = 0; i <= 12; i++) {
            float is = floorAt(from + (to - from) * i / 12.0F);
            out = highest ? Math.max(out, is) : Math.min(out, is);
        }
        return out;
    }

    /** Everywhere one of its lines turns, from the front to the back: what follows them has to have a corner there. */
    public float[] cuts() {
        List<Float> out = new ArrayList<>();
        for (float[][] curve : curves) {
            for (float[] point : curve) {
                float z = front() + point[0];
                if (out.stream().noneMatch(there -> Math.abs(there - z) < 0.4F)) {
                    out.add(z);
                }
            }
        }
        float[] all = new float[out.size()];
        out.sort(null);
        for (int i = 0; i < all.length; i++) {
            all[i] = out.get(i);
        }
        return all;
    }

    /** Points along one of its lines, as straight bits between them are drawn. */
    public float[][] points(Line line) {
        return curves[line.ordinal()];
    }

    public float tread() {
        return TREADS[wheel - LEAST_WHEEL];
    }

    /** How deep its rails are, or the beams under it with what lies across them. */
    public float deep() {
        float rail = switch (gauge) {
            case THIN -> 1.8F;
            case STANDARD -> 2.4F;
            case HEAVY -> 3.4F;
            case BOX -> 4.4F;
        };
        return outside ? rail : rail + JOIST;
    }

    /** How far out from the middle its wheels stand: the outer ones, if they're in pairs. */
    public float track() {
        float from = axle(0) - wheel;
        float to = axle(axles.length - 1) + wheel;
        return outside ? width(from, to, true) + 1.35F + tread() / 2.0F : width(from, to, false) - 0.4F - tread() / 2.0F;
    }

    /** And the inner ones of those. */
    public float innerTrack() {
        return track() - tread() - 0.3F;
    }

    /** How far out there's room to under it for what's between its wheels. */
    public float inner() {
        return (dual ? innerTrack() : track()) - tread() / 2.0F;
    }

    /** Where its springs are bolted on at axle {@code i}: how far out from the middle that is. */
    public float seat(int i) {
        return outside ? widthAt(axle(i)) - 0.7F : Math.max(1.5F, Math.min(dual ? 7.4F : 8.0F, inner() - 1.0F));
    }

    /** How far below the frame axle {@code i}'s hubs are. */
    public float drop(int i) {
        return floorAt(axle(i)) - deep() - wheel;
    }

    /** How long a ramp has to be for something to get up on it, as those on ready-made ones are. */
    public float ramp() {
        return Math.min(34.0F, Math.max(22.0F, (floorAt(back()) + 1.9F) * 1.75F));
    }

    /** What ordinary trailer it counts as: the smallest it'd fit on. */
    public TrailerType type() {
        if (hitch == Hitch.FIFTH) {
            return hasNeck() && length <= 112 ? TrailerType.GOOSENECK_TRAILER_FRAME : TrailerType.SEMI_TRAILER_FRAME;
        }
        return length <= 44 ? TrailerType.SMALL_TRAILER_FRAME : length <= 76 ? TrailerType.TANDEM_TRAILER_FRAME : TrailerType.LONG_TRAILER_FRAME;
    }

    /** What it's called: by its maker, or just what it is. */
    public Component displayName() {
        return name.isEmpty() ? Component.translatable("chassis.reikocars.trailer") : Component.literal(name);
    }

    /** The color of its frame, or -1 if that's bare or the trailer's own. */
    public int color() {
        return finish < 2 ? -1 : DyeColor.byId(finish - 2).getTextureDiffuseColor() & 0xFFFFFF;
    }

    // ---------------------------------------------------------------- its lines

    private static float along(float[][] curve, float z) {
        if (z <= curve[0][0]) {
            return curve[0][1];
        }
        for (int i = 1; i < curve.length; i++) {
            if (z <= curve[i][0]) {
                float t = (z - curve[i - 1][0]) / Math.max(1.0E-3F, curve[i][0] - curve[i - 1][0]);
                return curve[i - 1][1] + (curve[i][1] - curve[i - 1][1]) * t;
            }
        }
        return curve[curve.length - 1][1];
    }

    /** Points along a line through {@code dots}, in pixels: as many as it takes to bend. */
    private static float[][] curve(List<Dot> dots) {
        int n = dots.size();
        float[] chord = new float[n];
        for (int i = 0; i + 1 < n; i++) {
            chord[i] = (dots.get(i + 1).pat() - dots.get(i).pat()) / (dots.get(i + 1).pz() - dots.get(i).pz());
        }
        // How steep it is through each that's smooth: between what's on either side of it, and flat at the top of a hump, so it never goes past a dot.
        float[] steep = new float[n];
        for (int i = 0; i < n; i++) {
            if (i > 0 && i + 1 < n && chord[i - 1] * chord[i] > 0.0F) {
                float before = dots.get(i).pz() - dots.get(i - 1).pz();
                float after = dots.get(i + 1).pz() - dots.get(i).pz();
                float a = (2.0F * after + before) / (3.0F * (before + after));
                steep[i] = chord[i - 1] * chord[i] / (a * chord[i] + (1.0F - a) * chord[i - 1]);
            }
        }
        List<float[]> out = new ArrayList<>();
        out.add(new float[] {dots.getFirst().pz(), dots.getFirst().pat()});
        for (int i = 0; i + 1 < n; i++) {
            Dot from = dots.get(i);
            Dot to = dots.get(i + 1);
            float dz = to.pz() - from.pz();
            float a = from.smooth && i > 0 ? steep[i] : chord[i];
            float b = to.smooth && i + 2 < n ? steep[i + 1] : chord[i];
            if (from.smooth && i == 0) { // (an end that's smooth is round)
                a = Math.clamp(chord[i] * 3.0F, -9.0F, 9.0F);
            }
            if (to.smooth && i + 2 == n) {
                b = Math.clamp(chord[i] * 3.0F, -9.0F, 9.0F);
            }
            boolean straight = Math.abs(a - chord[i]) + Math.abs(b - chord[i]) < 0.02F;
            float all = Math.abs(to.pat() - from.pat()) + dz;
            int parts = straight ? 1 : Math.clamp((int) Math.ceil(all / 5.0F), 3, 8);
            for (int part = 1; part <= parts; part++) {
                float t = (float) part / parts;
                float s = t * t * (3.0F - 2.0F * t);
                out.add(new float[] {from.pz() + dz * t, from.pat() + (to.pat() - from.pat()) * s + dz * (a * t * (1.0F - t) * (1.0F - t) - b * t * t * (1.0F - t))});
            }
        }
        return out.toArray(float[][]::new);
    }

    // ---------------------------------------------------------------- the same with something else about it

    public TrailerDesign named(String name) {
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, lines);
    }

    public TrailerDesign of(Metal metal) {
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, lines);
    }

    public TrailerDesign finished(int finish) {
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, lines);
    }

    public TrailerDesign of(Gauge gauge) {
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, lines);
    }

    public TrailerDesign wheels(int wheel, boolean outside, boolean dual) {
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, lines);
    }

    public TrailerDesign reaching(int reach) {
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, lines);
    }

    public TrailerDesign axles(int... axles) {
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, lines);
    }

    public TrailerDesign with(Line line, List<Dot> dots) {
        List<List<Dot>> all = new ArrayList<>(lines);
        all.set(line.ordinal(), dots);
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, length, reach, axles, all);
    }

    /** On another sort of hitch, as long as that takes, with its coupler {@code reach} ahead of it. */
    public TrailerDesign on(Hitch hitch, int reach) {
        return sized(hitch, reach, length);
    }

    /** With a bed of another length: everything along it stays as far along as it was, but its axles stay as near each other. */
    public TrailerDesign longer(int length) {
        return sized(hitch, reach, length);
    }

    private TrailerDesign sized(Hitch hitch, int reach, int length) {
        int to = Math.clamp(length, hitch.shortest, hitch.longest);
        float by = (float) to / this.length;
        List<List<Dot>> all = new ArrayList<>();
        for (List<Dot> dots : lines) {
            all.add(dots.stream().map(dot -> new Dot(Math.round(dot.z * by), dot.at, dot.smooth)).toList());
        }
        float middle = (float) Arrays.stream(axles).average().orElse(0.0);
        int[] moved = Arrays.stream(axles).map(axle -> Math.round(middle * by + axle - middle)).toArray();
        return of(name, metal, finish, hitch, gauge, wheel, outside, dual, to, reach, moved, all);
    }

    // ---------------------------------------------------------------- its dots

    /** With dot {@code i} of {@code line} somewhere else: the ones at the ends only go up and down, and none goes past the next. */
    public TrailerDesign move(Line line, int i, int z, int at) {
        List<Dot> dots = new ArrayList<>(dots(line));
        int last = dots.size() - 1;
        int to = i == 0 ? 0 : i == last ? length * 2 : Math.clamp(z, dots.get(i - 1).z + APART, Math.max(dots.get(i - 1).z + APART, dots.get(i + 1).z - APART));
        dots.set(i, new Dot(to, at, dots.get(i).smooth));
        return with(line, dots);
    }

    /** With one more dot on {@code line}, or as it is if there's no room for any more there. */
    public TrailerDesign add(Line line, int z, int at, boolean smooth) {
        List<Dot> dots = new ArrayList<>(dots(line));
        if (dots.size() >= DOTS || dots.stream().anyMatch(dot -> Math.abs(dot.z - z) < APART) || z <= 0 || z >= length * 2) {
            return this;
        }
        dots.add(new Dot(z, at, smooth));
        return with(line, dots);
    }

    /** Without dot {@code i} of {@code line}: there's always one at each end. */
    public TrailerDesign remove(Line line, int i) {
        List<Dot> dots = new ArrayList<>(dots(line));
        if (i <= 0 || i >= dots.size() - 1) {
            return this;
        }
        dots.remove(i);
        return with(line, dots);
    }

    /** With a corner at dot {@code i} of {@code line} where it bent, or the other way round. */
    public TrailerDesign bend(Line line, int i) {
        List<Dot> dots = new ArrayList<>(dots(line));
        Dot dot = dots.get(i);
        dots.set(i, new Dot(dot.z, dot.at, !dot.smooth));
        return with(line, dots);
    }

    // ---------------------------------------------------------------- writing it down

    private byte[] write() {
        ByteBuf out = Unpooled.buffer();
        out.writeByte(metal.ordinal() | finish << 2);
        out.writeByte(hitch.ordinal() | gauge.ordinal() << 1 | (wheel - LEAST_WHEEL) << 3 | (outside ? 0x20 : 0) | (dual ? 0x40 : 0));
        out.writeByte(length);
        out.writeByte(reach);
        out.writeByte(axles.length);
        for (int axle : axles) {
            out.writeShort(axle);
        }
        for (List<Dot> dots : lines) {
            out.writeByte(dots.size());
            for (Dot dot : dots) {
                out.writeShort(dot.z | (dot.smooth ? 0x8000 : 0));
                out.writeByte(dot.at);
            }
        }
        byte[] letters = name.getBytes(StandardCharsets.UTF_8);
        out.writeByte(letters.length);
        out.writeBytes(letters);
        byte[] all = new byte[out.readableBytes()];
        out.readBytes(all);
        return all;
    }

    @Nullable
    private static TrailerDesign read(byte[] bytes) {
        ByteBuf in = Unpooled.wrappedBuffer(bytes);
        try {
            int first = in.readUnsignedByte();
            int second = in.readUnsignedByte();
            int length = in.readUnsignedByte();
            int reach = in.readByte();
            int[] axles = new int[in.readUnsignedByte()];
            if ((first & 3) >= Metal.values().length || axles.length > AXLES) {
                return null;
            }
            for (int i = 0; i < axles.length; i++) {
                axles[i] = in.readUnsignedShort();
            }
            List<List<Dot>> lines = new ArrayList<>();
            for (int i = 0; i < Line.values().length; i++) {
                List<Dot> dots = new ArrayList<>();
                for (int left = in.readUnsignedByte(); left > 0; left--) {
                    int z = in.readUnsignedShort();
                    dots.add(new Dot(z & 0x7FFF, in.readUnsignedByte(), (z & 0x8000) != 0));
                }
                lines.add(dots);
            }
            byte[] letters = new byte[in.readUnsignedByte()];
            in.readBytes(letters);
            return in.isReadable() ? null : of(new String(letters, StandardCharsets.UTF_8), Metal.values()[first & 3], first >> 2, Hitch.values()[second & 1], Gauge.values()[second >> 1 & 3],
                    LEAST_WHEEL + (second >> 3 & 3), (second & 0x20) != 0, (second & 0x40) != 0, length, reach, axles, lines);
        } catch (IndexOutOfBoundsException e) {
            return null;
        }
    }

    /** All there is to it, in letters. */
    public String code() {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Nullable
    public static TrailerDesign of(String code) {
        try {
            return code.length() > 600 ? null : read(Base64.getUrlDecoder().decode(code));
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
    public static TrailerDesign shared(String text) {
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

    public static final Codec<TrailerDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        TrailerDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a trailer's design: " + code) : DataResult.success(design);
    }, TrailerDesign::code);

    public static final StreamCodec<ByteBuf, TrailerDesign> STREAM_CODEC = StreamCodec.of((buffer, design) -> {
        buffer.writeShort(design.bytes.length);
        buffer.writeBytes(design.bytes);
    }, buffer -> {
        byte[] bytes = new byte[Math.min(buffer.readUnsignedShort(), 600)];
        buffer.readBytes(bytes);
        TrailerDesign design = read(bytes);
        if (design == null) {
            throw new io.netty.handler.codec.DecoderException("Not a trailer's design");
        }
        return design;
    });

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof TrailerDesign design && design.hash == hash && Arrays.equals(design.bytes, bytes);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return "TrailerDesign[" + name + ", " + length + " long, " + axles.length + " axles]";
    }
}
