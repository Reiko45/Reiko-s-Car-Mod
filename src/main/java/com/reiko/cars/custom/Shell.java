package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Line;
import com.reiko.cars.chassis.FrameDesign.Measure;
import com.reiko.cars.chassis.FrameDesign.Size;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.wild.Tracks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The body that goes over a frame of somebody's own design (see {@link FrameDesign}): the nose of one ordinary frame, the cabin of
 * another and the tail of a third, each made longer or shorter, wider and higher as the design says, and to meet the next. What's a
 * panel is bent to fit; the wheels' arches stay round, and grow with the wheels; and what isn't bodywork only goes where its place is now.
 *
 * <p>A big rig's or a bus's is made the same way, out of big ones. Those may have two axles at the back, which stay as far apart as they were; and
 * no hood, with their front axle under the cabin. Buses get longer by the row ({@link BusRows}), and all of it's bent to the lines somebody's
 * drawn at the end ({@link RigLines}).
 *
 * <p>It makes a {@link FrameKind} like any other, whose places know how to bend what goes on them. In model pixels, as everything on a
 * car is: x to its right, y up, z to its back.
 */
public final class Shell {
    /** How much clear room a wheel has in its arch, and an arch under the top of a fender. */
    private static final float CLEAR = 0.6F;
    private static final float OVER = 0.7F;
    /** How near where two of them meet a panel starts to take the next one's shape. */
    private static final float MEET = 3.6F;
    private static final float STEP = 2.4F;
    /** No hood ends further from the cabin than this. */
    private static final float SEAM = 0.6F;
    private static final float NEAR = 1.0E-3F;

    public final FrameDesign design;
    final FrameKind nose;
    final FrameKind cabin;
    final FrameKind tail;
    /** What goes from one end to the other is made as it is on this one; and what does but has nothing to do with where the engine is, as on this. */
    private final FrameKind whole;
    private final FrameKind base;
    /** Whether it's a big rig's or a bus's; and whether that has no hood. */
    final boolean heavy;
    private final boolean flat;
    /** How far each way from the middle of them its back axles are, if it has two. */
    final float spread;

    // Where everything is on this car.
    final float radius;
    final float front;
    final float frontAxle;
    final float cowl;
    final float bulkhead;
    final float rearAxle;
    final float back;
    final float width;
    final float belt;
    final float eave;
    final float roof;
    final float frontTrack;
    final float rearTrack;
    final float lift;
    final float frontWheel;
    final float rearWheel;
    /** The radius of its arches, and how much bigger than their own that is. */
    private final float frontArch;
    final float rearArch;
    private final float frontGrown;
    private final float rearGrown;
    /** The body's outline at the cowl and at the bulkhead: {height, half the width} from the bottom up, as {@link FrameKind#section}. */
    private final float[][][] meets = new float[2][][];
    private final Warp ofNose;
    private final Warp ofCabin;
    private final Warp ofTail;
    private final Warp ofWhole;
    private final Warp ofBase;
    /** For what's bolted to the back of a cab, and is as long as ever. */
    private final Warp ofSleeper;
    /** A big rig's or a bus's lines, or null for a car's. */
    @org.jetbrains.annotations.Nullable
    public final RigLines lines;
    /** What's been bent already. */
    private final Map<Bent, PartMesh> bent = new ConcurrentHashMap<>();

    private record Bent(PartMesh mesh, Warp warp, Place was, Way way) {
    }

    /**
     * How something's made to fit: bent all over with the body; drawn out or in to where the wheels are now, and up to where the frame is, for what holds
     * those (AXLE) and what's bolted under the frame between them (RACK); or only made as much wider as the car is.
     */
    enum Way {
        BODY, AXLE, RACK, WIDE, FRAME
    }

    /** What a place does to what goes there. */
    record Bend(Shell shell, Warp warp, Place was, Way way) implements FrameKind.Bend {
        @Override
        public PartMesh of(PartMesh mesh) {
            return way == Way.FRAME ? shell.frame() : shell.bent.computeIfAbsent(new Bent(mesh, warp, was, way), key -> warp.make(was.fitting(mesh), was, way));
        }

        @Override
        public float[] point(float x, float y, float z) {
            if (way != Way.BODY) {
                return new float[] {x, y, z};
            }
            float[] on = was.fitting(x, y, z);
            float[] at = Layout.piece(PartMesh.of("jack_stand", "one"), was).raw(on[0], on[1], on[2]);
            warp.bend(at);
            return at;
        }
    }

    // ---------------------------------------------------------------- how big it can be

    /** {@code sizes}, each as near as it can be on that nose, cabin and tail. A wheel that's 0 is as big as they usually have. */
    public static int[] fitting(CarType nose, CarType cabin, CarType tail, int[] sizes) {
        if (cabin.isHeavyFrame()) {
            return heavyFitting(nose, cabin, tail, sizes);
        }
        int[] out = java.util.Arrays.copyOf(sizes, Size.values().length);
        for (Size size : new Size[] {Size.FRONT_WHEEL, Size.REAR_WHEEL}) {
            int now = out[size.ordinal()];
            int usual = Math.clamp(Math.round(size == Size.FRONT_WHEEL ? FrameKind.of(nose).frontWheel : FrameKind.of(tail).rearWheel), 5, 8);
            out[size.ordinal()] = now <= 0 ? usual : Math.clamp(now, 5, 8);
        }
        for (Size size : Size.values()) {
            if (!size.isWheel()) {
                int[] range = range(nose, cabin, tail, out, size);
                out[size.ordinal()] = Math.clamp(out[size.ordinal()], range[0], range[1]);
            }
        }
        return out;
    }

    /** The same for a big rig or a bus: its sizes, and then what's drawn of its lines, which goes by those. */
    private static int[] heavyFitting(CarType nose, CarType cabin, CarType tail, int[] sizes) {
        int[] out = java.util.Arrays.copyOf(sizes, Size.values().length + Line.values().length);
        for (Size size : new Size[] {Size.FRONT_WHEEL, Size.REAR_WHEEL}) {
            out[size.at()] = out[size.at()] <= 0 ? 8 : Math.clamp(out[size.at()], 6, 8);
        }
        for (Size size : Size.values()) {
            int[] range = range(nose, cabin, tail, out, size);
            out[size.at()] = Math.clamp(out[size.at()], range[0], range[1]);
        }
        for (Line line : Line.values()) {
            int[] range = RigLines.range(nose, cabin, tail, out, line);
            out[line.at()] = Math.clamp(out[line.at()], range[0], range[1]);
        }
        return out;
    }

    /** How far each way from the middle of its back axles those are. */
    private static float spread(FrameKind kind) {
        List<Place> rims = kind.places("rim_rl");
        return rims.size() < 2 ? 0.0F : Math.abs(rims.getLast().z() - rims.getFirst().z()) / 2.0F;
    }

    private static int[] heavyRange(FrameKind nose, FrameKind cabin, FrameKind tail, int[] sizes, Size size) {
        boolean flat = FrameDesign.isFlat(cabin.type);
        boolean bus = cabin.type.isBusFrame();
        float reach = tail.arches[2] + spread(tail);
        return switch (size) {
            case DASH -> flat ? new int[2] : gap(nose.cowl - nose.frontAxle - nose.arches[0]);
            case OVERHANG -> flat ? new int[] {0, 14} : new int[] {-(int) ((nose.frontAxle - nose.nose - nose.arches[0]) * 0.5F), 16};
            case CABIN -> bus ? new int[] {BusRows.LEAST, BusRows.MOST} : new int[] {flat ? 0 : -4, 16};
            case BACK -> new int[] {-(int) (Math.max(0.0F, tail.rearAxle - tail.bulkhead - reach - (tail.type.isRigFrame() ? 2.0F : 0.8F)) * 2.0F), tail.type.isRigFrame() ? 64 : 28};
            case TAIL -> new int[] {-(int) ((tail.tail - tail.rearAxle - reach) * 0.6F), 40};
            case WIDTH -> new int[] {-4, 6};
            case BELT -> new int[] {-6, 8};
            case GLASS -> new int[] {bus ? -12 : -8, 16};
            case FRONT_TRACK, REAR_TRACK -> new int[] {-4, 6};
            case RIDE -> {
                float least = -1.0F;
                for (int end = 0; end < 2; end++) {
                    FrameKind on = end == 0 ? nose : tail;
                    least = Math.max(least, sizes[(end == 0 ? Size.FRONT_WHEEL : Size.REAR_WHEEL).ordinal()] + 0.2F - on.arches[end * 2] * grown(on, end, sizes));
                }
                yield new int[] {(int) Math.ceil(least * 2.0F - NEAR), 14};
            }
            case FRONT_WHEEL, REAR_WHEEL -> new int[] {6, 8};
        };
    }

    /** The least and the most {@code of} can be, in half pixels, with wheels as {@code sizes} says. */
    public static int[] range(CarType noses, CarType cabins, CarType tails, int[] sizes, Measure of) {
        if (of instanceof Line line) {
            return RigLines.range(noses, cabins, tails, sizes, line);
        }
        Size size = (Size) of;
        if (cabins.isHeavyFrame()) {
            return heavyRange(FrameKind.of(noses), FrameKind.of(cabins), FrameKind.of(tails), sizes, size);
        }
        FrameKind nose = FrameKind.of(noses);
        FrameKind cabin = FrameKind.of(cabins);
        FrameKind tail = FrameKind.of(tails);
        return switch (size) {
            // (Where an arch reaches the door, there's nothing between them to make longer.)
            case DASH -> gap(nose.cowl - nose.frontAxle - nose.arches[0]);
            case BACK -> gap(tail.rearAxle - tail.bulkhead - tail.arches[2]);
            case OVERHANG -> nose.arches[1] != 0.0F ? new int[2] : new int[] {-(int) ((nose.frontAxle - nose.nose - nose.arches[0]) * 0.5F), 16};
            case TAIL -> tail.arches[3] != 0.0F ? new int[2] : new int[] {-(int) ((tail.tail - tail.rearAxle - tail.arches[2]) * 0.6F), 24};
            case CABIN -> new int[] {-Math.round((cabin.bulkhead - cabin.cowl) * 0.28F), Math.round((cabin.bulkhead - cabin.cowl) * 0.7F)};
            // (Two people side by side, and the engine between the front wheels, need so much.)
            case WIDTH -> new int[] {-(int) (Math.min(cabin.width * 0.14F, Math.max(0.0F, cabin.width - 10.2F)) * 2.0F), Math.round(cabin.width * 0.4F)};
            case BELT -> {
                float least = -1.0F;
                for (int end = 0; end < 2; end++) {
                    FrameKind on = end == 0 ? nose : tail;
                    float usual = end == 0 ? on.radius : on.rearRadius;
                    float over = Math.min(OVER, on.belt - usual - on.arches[end * 2]);
                    least = Math.max(least, cabin.radius + on.arches[end * 2] * grown(on, end, sizes) + over - cabin.belt);
                }
                int from = (int) Math.ceil(least * 2.0F - NEAR);
                yield new int[] {from, Math.max(from, 8)};
            }
            case GLASS -> new int[] {-Math.round((cabin.eave() - cabin.belt) * 0.7F), Math.round((cabin.eave() - cabin.belt) * 0.9F)};
            case FRONT_TRACK, REAR_TRACK -> {
                FrameKind on = size == Size.FRONT_TRACK ? nose : tail;
                float usual = track(on, size == Size.FRONT_TRACK ? on.track : on.rearTrack, cabin.width + sizes[Size.WIDTH.ordinal()] / FrameDesign.HALF);
                yield new int[] {-(int) (Math.clamp(usual - 8.6F, 0.0F, 2.0F) * 2.0F), 6};
            }
            case RIDE -> {
                float least = -1.0F;
                for (int end = 0; end < 2; end++) {
                    FrameKind on = end == 0 ? nose : tail;
                    least = Math.max(least, sizes[(end == 0 ? Size.FRONT_WHEEL : Size.REAR_WHEEL).ordinal()] + 0.2F - on.arches[end * 2] * grown(on, end, sizes));
                }
                yield new int[] {(int) Math.ceil(least * 2.0F - NEAR), 14};
            }
            case FRONT_WHEEL, REAR_WHEEL -> new int[] {5, 8};
        };
    }

    private static int[] gap(float room) {
        return room > 0.6F ? new int[] {-(int) (room * 1.2F), 28} : new int[2];
    }

    /** How much bigger than its own the arches at one {@code end} (0 the front) of {@code on} have to be for those wheels. */
    private static float grown(FrameKind on, int end, int[] sizes) {
        float arch = on.arches[end * 2];
        float usual = Math.clamp(end == 0 ? on.frontWheel : on.rearWheel, 5.0F, 8.0F);
        return on.arches[end * 2 + 1] != 0.0F ? 1.0F : Math.max(1.0F, (sizes[(end == 0 ? Size.FRONT_WHEEL : Size.REAR_WHEEL).ordinal()] + Math.min(CLEAR, arch - usual)) / arch);
    }

    // ---------------------------------------------------------------- how big it is

    Shell(FrameDesign design) {
        this.design = design;
        this.heavy = design.isHeavy();
        this.flat = heavy && FrameDesign.isFlat(design.cabin);
        this.nose = FrameKind.of(design.nose);
        this.cabin = design.isBus() ? FrameKind.rowed(design.cabin, design.size(Size.CABIN)) : FrameKind.of(design.cabin);
        this.tail = FrameKind.of(design.tail);
        this.base = !heavy ? cabin : FrameKind.of(design.isBus() || flat ? design.cabin : spread(tail) > 0.0F ? CarType.LONG_NOSE_FRAME : CarType.DAY_CAB_FRAME);
        this.whole = !design.rearEngine ? base : FrameKind.of(heavy ? CarType.COACH_FRAME : CarType.BUGGY_FRAME);
        this.spread = heavy ? spread(tail) : 0.0F;
        int[] sizes = design.sizes();
        this.frontGrown = grown(nose, 0, sizes);
        this.rearGrown = grown(tail, 1, sizes);
        this.frontArch = nose.arches[0] * frontGrown;
        this.rearArch = tail.arches[2] * rearGrown;
        float more = frontArch - nose.arches[0];
        float moreBehind = rearArch - tail.arches[2];
        float overhang = nose.frontAxle - nose.nose + more + half(Size.OVERHANG);
        float dash = nose.cowl - nose.frontAxle + more + half(Size.DASH);
        if (flat) { // (its front axle's under the cabin)
            overhang = nose.cowl - nose.nose + half(Size.OVERHANG) + cabin.frontAxle - cabin.cowl;
            dash = cabin.cowl - cabin.frontAxle;
        }
        float length = cabin.bulkhead - cabin.cowl + (design.isBus() ? 0.0F : half(Size.CABIN));
        float behind = tail.rearAxle - tail.bulkhead + moreBehind + half(Size.BACK);
        float past = tail.tail - tail.rearAxle + moreBehind + half(Size.TAIL);
        this.front = -(overhang + dash + length + behind + past) / 2.0F;
        this.frontAxle = front + overhang;
        this.cowl = frontAxle + dash;
        this.bulkhead = cowl + length;
        this.rearAxle = bulkhead + behind;
        this.back = rearAxle + past;
        this.radius = cabin.radius;
        this.width = cabin.width + half(Size.WIDTH);
        this.belt = cabin.belt + half(Size.BELT);
        this.eave = belt + cabin.eave() - cabin.belt + half(Size.GLASS);
        this.roof = eave + cabin.roof - cabin.eave();
        this.lines = heavy ? new RigLines(this) : null;
        this.frontTrack = track(nose, nose.track, width) + half(Size.FRONT_TRACK) + (heavy ? lines.side(frontAxle) : 0.0F);
        this.rearTrack = track(tail, tail.rearTrack, width) + half(Size.REAR_TRACK) + (heavy ? lines.side(rearAxle) : 0.0F);
        this.lift = half(Size.RIDE);
        this.frontWheel = design.size(Size.FRONT_WHEEL);
        this.rearWheel = design.size(Size.REAR_WHEEL);
        this.ofCabin = new Warp(cabin, false, false);
        for (int i = 0; i < 2; i++) {
            float[][] own = cabin.joins[i];
            meets[i] = new float[own.length][];
            for (int k = 0; k < own.length; k++) {
                meets[i][k] = new float[] {ofCabin.height(own[k][0]), own[k][1] * width / cabin.width};
            }
        }
        this.ofNose = new Warp(nose, true, false);
        this.ofTail = new Warp(tail, false, true);
        this.ofWhole = new Warp(whole, false, false);
        this.ofBase = base == whole ? ofWhole : new Warp(base, false, false);
        this.ofSleeper = heavy ? new Warp(tail) : null;
    }

    float frontArch() {
        return flat ? cabin.arches[0] : frontArch;
    }

    /** How high the hood is at the grille by its sizes, before anybody's drawn it any other way. */
    float hoodTip() {
        return nose.hoodAt(nose.nose) + (belt - nose.belt) * 0.7F;
    }

    /** How much room there is for a sleeper between the cab and the first wheels behind it: nothing, if that's not enough for the shortest there is. */
    float sleeper() {
        float room = rearAxle - spread - rearArch - bulkhead - 6.8F;
        return !heavy || !tail.type.isRigFrame() || room < 16.9F ? 0.0F : room;
    }

    private float half(Size size) {
        return design.size(size) / FrameDesign.HALF;
    }

    /** How far out wheels usually are on a body this wide: an open one's are as far past its sides as they were. */
    private static float track(FrameKind on, float track, float width) {
        return track > on.width ? track + width - on.width : track * width / on.width;
    }

    // ---------------------------------------------------------------- where each point of a body goes

    private static float smooth(float t) {
        t = Math.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** {@code at} on a line that goes through each {@code from} at its {@code to}, and straight on past the ends as far as it was. */
    private static float along(float[] from, float[] to, float at) {
        int last = from.length - 1;
        if (at <= from[0]) {
            return to[0] + at - from[0];
        }
        if (at >= from[last]) {
            return to[last] + at - from[last];
        }
        int i = 1;
        while (at > from[i]) {
            i++;
        }
        return to[i - 1] + (to[i] - to[i - 1]) * (at - from[i - 1]) / Math.max(NEAR, from[i] - from[i - 1]);
    }

    /** Where some places along {@code kind} are now, {from, to}: on a car. */
    private List<float[]> stations(FrameKind kind, boolean ahead, boolean behind) {
        List<float[]> z = new ArrayList<>();
        float arch = kind.arches[0];
        if (ahead) {
            if (kind.arches[1] == 0.0F) {
                z.add(new float[] {kind.nose, front});
                z.add(new float[] {kind.frontAxle - arch, frontAxle - frontArch});
            }
            z.add(new float[] {kind.frontAxle, frontAxle});
            z.add(new float[] {kind.frontAxle + arch, frontAxle + frontArch});
        } else {
            z.add(new float[] {kind.nose, front});
            z.add(new float[] {kind.frontAxle, frontAxle});
        }
        if (ahead && kind.frontAxle + arch < kind.cowl - SEAM - 0.1F) {
            // (A hood ends a little before the cabin does, and it's to be as little when there's more hood.)
            z.add(new float[] {kind.cowl - SEAM, Math.max(frontAxle + frontArch + 0.05F, cowl - SEAM)});
        }
        if (!ahead || kind.frontAxle + arch < kind.cowl - 0.5F) {
            z.add(new float[] {kind.cowl, cowl});
        }
        if (!ahead) {
            z.add(new float[] {kind.cowl + kind.doorway[0], cowl + kind.doorway[0]});
            float ends = kind.bulkhead - kind.cowl - kind.doorway[1];
            z.add(new float[] {kind.cowl + kind.doorway[1], bulkhead - ends});
        }
        arch = kind.arches[2];
        if (!ahead && (!behind || kind.rearAxle - arch > kind.bulkhead + 0.5F)) {
            z.add(new float[] {kind.bulkhead, bulkhead});
        }
        if (behind) {
            z.clear(); // (there's no more of it than its tail)
            if (kind.rearAxle - arch > kind.bulkhead + 0.5F) {
                z.add(new float[] {kind.bulkhead, bulkhead});
            }
            z.add(new float[] {kind.rearAxle - arch, rearAxle - rearArch});
            z.add(new float[] {kind.rearAxle, rearAxle});
            if (kind.arches[3] == 0.0F) {
                z.add(new float[] {kind.rearAxle + arch, rearAxle + rearArch});
                z.add(new float[] {kind.tail, back});
            }
        } else if (!ahead) {
            z.add(new float[] {kind.rearAxle, rearAxle});
            z.add(new float[] {kind.tail, back});
        }
        return z;
    }

    /** The same on a big rig or a bus, where there may be two axles at the back, and its front one may be behind the cowl. */
    private List<float[]> rigStations(FrameKind kind, boolean ahead, boolean behind) {
        List<float[]> z = new ArrayList<>();
        boolean level = FrameDesign.isFlat(kind.type);
        float apart = spread(kind);
        if (behind) {
            float reach = kind.arches[2] + apart;
            z.add(new float[] {kind.bulkhead, bulkhead});
            z.add(new float[] {kind.rearAxle - reach, rearAxle - rearArch - apart});
            z.add(new float[] {kind.rearAxle + reach, rearAxle + rearArch + apart});
            z.add(new float[] {kind.tail, back});
            return z;
        }
        z.add(new float[] {kind.nose, front});
        if (!level && (ahead || !flat)) {
            float arch = kind.arches[0];
            if (ahead) {
                z.add(new float[] {kind.frontAxle - arch, frontAxle - frontArch});
                z.add(new float[] {kind.frontAxle, frontAxle});
                // (Where the wheel's right up to the cowl, it's what's just past the wheel that gets longer.)
                float over = Math.max(0.0F, kind.frontAxle + arch - (kind.cowl - SEAM - 0.35F));
                z.add(new float[] {kind.frontAxle + arch - over, frontAxle + frontArch - over});
                z.add(new float[] {kind.cowl - SEAM, Math.max(frontAxle + frontArch - over + 0.05F, cowl - SEAM)});
            } else {
                z.add(new float[] {kind.frontAxle, frontAxle});
            }
        }
        z.add(new float[] {kind.cowl, cowl});
        if (ahead) {
            return z;
        }
        z.add(new float[] {kind.cowl + kind.doorway[0], cowl + kind.doorway[0]});
        if (level && flat) { // (round its front wheels, a cab that's over them stays as it was)
            z.add(new float[] {kind.frontAxle - kind.arches[0], frontAxle - kind.arches[0]});
            z.add(new float[] {kind.frontAxle + kind.arches[0], frontAxle + kind.arches[0]});
        }
        z.add(new float[] {kind.cowl + kind.doorway[1], bulkhead - (kind.bulkhead - kind.cowl - kind.doorway[1]) - (flat && !design.isBus() ? half(Size.CABIN) : 0.0F)});
        z.add(new float[] {kind.bulkhead, bulkhead});
        // (What drives two axles goes no further than the first, if there's only one now; and what drives one goes to the first of two.)
        if (apart > 0.0F) {
            z.add(new float[] {kind.rearAxle - apart, rearAxle - spread});
            z.add(new float[] {kind.rearAxle + apart, rearAxle + Math.max(0.05F, spread)});
        } else {
            z.add(new float[] {kind.rearAxle, rearAxle - spread});
        }
        z.add(new float[] {kind.tail, back});
        return z;
    }

    /** What makes one frame's body into this one's. */
    final class Warp {
        final FrameKind kind;
        /** Whether it's this car's nose, or its tail, and so has its arches to keep round. */
        private final boolean ahead;
        private final boolean behind;
        private final float[] fromZ;
        private final float[] toZ;
        /** The heights where what's above and below go up by different amounts, in the cabin. */
        private final float[] fromY;
        private final float[] toY;
        private final float across;
        /** Whether it's no longer or shorter than it was, and only meets the back of the cabin all the way along. */
        private final boolean stiff;
        /** How far each way from the middle of them its own two back axles are. */
        private final float apart;

        /** For what's bolted to the back of the cabin. */
        Warp(FrameKind kind) {
            this(kind, false, false, true, List.of(new float[] {kind.bulkhead, bulkhead}));
        }

        Warp(FrameKind kind, boolean ahead, boolean behind) {
            this(kind, ahead, behind, false, heavy ? rigStations(kind, ahead, behind) : stations(kind, ahead, behind));
        }

        private Warp(FrameKind kind, boolean ahead, boolean behind, boolean stiff, List<float[]> z) {
            this.kind = kind;
            this.ahead = ahead;
            this.behind = behind;
            this.stiff = stiff;
            this.apart = heavy ? spread(kind) : 0.0F;
            this.across = width / kind.width;
            this.fromZ = new float[z.size()];
            this.toZ = new float[z.size()];
            for (int i = 0; i < fromZ.length; i++) {
                fromZ[i] = z.get(i)[0];
                toZ[i] = z.get(i)[1];
            }
            float up = radius - kind.radius;
            float mid = kind.joins[0][3][0];
            this.fromY = new float[] {mid, kind.belt, kind.belt + 0.9F, kind.eave(), kind.roof};
            this.toY = new float[] {Math.min(mid + up, belt - 1.0F), belt, belt + 0.9F, eave, roof};
        }

        /** Where a height is on the cabin's sides. */
        float height(float y) {
            return along(fromY, toY, y);
        }

        /** How high a wheel's arch is, {@code z} back on this one; its hub's height if it isn't there. */
        private float arch(float z) {
            float hub = kind.radius;
            float R = kind.arches[ahead ? 0 : 2];
            float off = z - (ahead ? kind.frontAxle : z < kind.rearAxle ? kind.rearAxle - apart : kind.rearAxle + apart);
            return hub + (float) Math.sqrt(Math.max(0.0F, R * R - off * off));
        }

        /** Where the top of its side is there. */
        private float shoulder(float z) {
            return ahead ? kind.hoodAt(Math.min(z, kind.cowl)) : kind.belt;
        }

        /** And where that is now: the nose comes up with the rest, but not as far. */
        private float shouldered(float z) {
            float up = radius - kind.radius;
            float more = belt - kind.belt - up;
            float t = ahead ? Math.clamp((kind.cowl - z) / Math.max(1.0F, kind.cowl - kind.nose), 0.0F, 1.0F) : 0.0F;
            float over = (arch(z) - kind.radius) * (ahead ? frontGrown : rearGrown) + radius + 0.45F;
            return Math.max(shoulder(z) + up + more * (1.0F - 0.3F * t), Math.min(over, belt));
        }

        /** Where a point of one of its fenders goes up to: round its arch it's as it was, and what's above that is stretched. */
        private float overWheel(float z, float y) {
            float up = radius - kind.radius;
            float hub = kind.radius;
            if (y <= hub) {
                return y + up;
            }
            float grown = ahead ? frontGrown : rearGrown;
            float top = arch(z);
            if (y <= top) {
                return radius + (y - hub) * grown;
            }
            float edge = shoulder(z);
            float to = shouldered(z);
            float from = radius + (top - hub) * grown;
            if (y <= edge) {
                return from + (to - from) * (y - top) / Math.max(NEAR, edge - top);
            }
            return ahead ? to + y - edge : height(y);
        }

        /** How much of the next one's shape it has, {@code z} back: all of it where they meet. */
        private float meeting(float z) {
            return stiff ? 1.0F : ahead ? smooth((z - kind.cowl + MEET) / MEET) : behind ? smooth((kind.bulkhead + MEET - z) / MEET) : z < (kind.cowl + kind.bulkhead) / 2.0F
                    ? smooth((z - kind.cowl + MEET * 2.0F) / MEET) : smooth((kind.bulkhead + MEET * 2.0F - z) / MEET);
        }

        void bend(float[] at) {
            float x = at[0];
            float y = at[1];
            float z = at[2];
            float t = kind == cabin && !ahead && !behind && !stiff ? 0.0F : meeting(z);
            boolean first = ahead || !behind && !stiff && z < (kind.cowl + kind.bulkhead) / 2.0F;
            float[][] is = kind.joins[first ? 0 : 1];
            float[][] was = meets[first ? 0 : 1];
            float high = ahead || behind ? overWheel(z, y) : height(y);
            float wide = across;
            if (t > 0.0F) {
                high += (Bodywork.along(is, was, 0, y) - high) * t;
                // (Above its shoulder, a hood's as much wider as that is.)
                float side = Math.clamp(y, is[1][0], is[ahead ? 4 : 8][0]);
                float ratio = Bodywork.along(is, was, 1, side) / Math.max(1.0F, Bodywork.along(is, is, 1, side));
                wide += (ratio - wide) * t;
            }
            at[0] = x * wide;
            at[1] = high;
            at[2] = along(fromZ, toZ, z);
            if (heavy) {
                lines.bend(at);
            }
        }

        /** Whether all it does is move things, and how far back: then there's nothing to bend. */
        Float moves() {
            if (heavy) {
                if (!asked) {
                    by = moved();
                    asked = true;
                }
                return by;
            }
            return moved();
        }

        private volatile boolean asked;
        private volatile Float by;

        private Float moved() {
            float by = Float.NaN;
            List<Float> spots = cuts(ahead ? kind.nose - 2.0F : behind || stiff ? kind.bulkhead - 1.4F : heavy ? kind.nose - 2.0F : kind.cowl, ahead ? kind.cowl + 1.4F : behind || stiff || heavy ? kind.tail + 2.0F : kind.bulkhead);
            for (float z : spots) {
                for (float y = 0.0F; y < kind.roof + 1.0F; y += 0.7F) {
                    float[] at = {kind.width, y, z};
                    bend(at);
                    by = Float.isNaN(by) ? at[2] - z : by;
                    if (Math.abs(at[0] - kind.width) > 0.012F || Math.abs(at[1] - y) > 0.012F || Math.abs(at[2] - z - by) > 0.012F) {
                        return null;
                    }
                }
            }
            return by;
        }

        /** Everywhere between {@code from} and {@code to} that a face has to be cut across to follow the bends, with both of those. */
        private List<Float> cuts(float from, float to) {
            java.util.TreeSet<Float> out = new java.util.TreeSet<>();
            for (float z : fromZ) {
                if (z > from && z < to) {
                    out.add(z);
                }
            }
            if (heavy) {
                for (float to_ : lines.cuts) {
                    float z = along(toZ, fromZ, to_);
                    if (z > from && z < to) {
                        out.add(z);
                    }
                }
            }
            if (ahead || behind) {
                float a = ahead ? flat ? kind.cowl - MEET : kind.frontAxle - kind.arches[0] : Math.min(kind.bulkhead, kind.rearAxle - kind.arches[2] - apart);
                float b = ahead ? kind.cowl : Math.max(kind.bulkhead + MEET, kind.rearAxle + kind.arches[2] + apart);
                for (float z = a; z < b + NEAR; z += (b - a) / Math.max(1, Math.round((b - a) / STEP))) {
                    if (z > from && z < to) {
                        out.add(z);
                    }
                }
            }
            out.add(from);
            out.add(to);
            return List.copyOf(out);
        }

        PartMesh make(PartMesh mesh, Place was, Way way) {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            if (way != Way.BODY) {
                boolean beam = way == Way.AXLE && isBeam(mesh);
                for (int face = 0; face < mesh.faces; face++) {
                    for (int i = 0; i < 4; i++) {
                        int c = face * 12 + i * 3;
                        float x = way == Way.WIDE ? mesh.corners[c] * across : reach(mesh.corners[c], was.z());
                        float up = way == Way.WIDE || lift == 0.0F ? 0.0F : lift * hung(mesh, way, beam, x, mesh.corners[c + 1], mesh.corners[c + 2], was.z());
                        out.corner(new float[] {x, mesh.corners[c + 1] + up, mesh.corners[c + 2]}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                    }
                    out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
                }
                return out.make(mesh.plate, mesh.toString()).like(mesh);
            }
            Layout.Piece piece = Layout.piece(mesh, was);
            float[] ends = {Float.MAX_VALUE, -Float.MAX_VALUE};
            for (float z : new float[] {mesh.min[2], mesh.max[2]}) {
                float at = piece.raw(0.0F, 0.0F, z)[2];
                ends[0] = Math.min(ends[0], at);
                ends[1] = Math.max(ends[1], at);
            }
            List<float[]> cuts = new ArrayList<>();
            List<Float> across = cuts(ends[0], ends[1]);
            for (int i = 1; i + 1 < across.size(); i++) {
                cuts.add(new float[] {2, across.get(i)});
            }
            for (float y : new float[] {kind.radius, fromY[0], fromY[1], fromY[2], fromY[3]}) {
                cuts.add(new float[] {1, y});
            }
            if (heavy && ahead && !lines.isPlain) {
                cuts.add(new float[] {1, kind.radius + kind.arches[0] + 0.3F});
            }
            for (int face = 0; face < mesh.faces; face++) {
                List<Bodywork.Corner> start = Bodywork.corners(piece, face);
                List<List<Bodywork.Corner>> parts = List.of(start);
                for (float[] cut : isStraight(start) ? List.<float[]>of() : cuts) {
                    List<List<Bodywork.Corner>> next = new ArrayList<>(parts.size());
                    for (List<Bodywork.Corner> part : parts) {
                        List<Bodywork.Corner> under = Bodywork.side(part, (int) cut[0], cut[1], true);
                        if (under == part) {
                            next.add(part);
                            continue;
                        }
                        if (under.size() >= 3) {
                            next.add(under);
                        }
                        List<Bodywork.Corner> over = Bodywork.side(part, (int) cut[0], cut[1], false);
                        if (over.size() >= 3) {
                            next.add(over);
                        } else if (under.size() < 3) { // (it lies right in the cut)
                            next.add(part);
                        }
                    }
                    parts = next;
                }
                for (List<Bodywork.Corner> part : parts) {
                    float[][] at = new float[part.size()][];
                    for (int i = 0; i < at.length; i++) {
                        at[i] = new float[] {part.get(i).x(), part.get(i).y(), part.get(i).z()};
                        bend(at[i]);
                    }
                    Bodywork.put(out, piece, face, part, at);
                }
            }
            float[] plate = mesh.plate;
            if (plate != null) {
                float[] at = piece.raw(0.0F, plate[0], plate[1]);
                bend(at);
                plate = new float[] {at[1], at[2], plate[2], plate[3]};
            }
            return out.make(plate, mesh.toString()).like(mesh);
        }

        /** Whether a face can go where its corners do in one piece: nothing in the middle of it would end up anywhere else. */
        private boolean isStraight(List<Bodywork.Corner> face) {
            float[][] to = new float[4][];
            float[][] from = new float[4][];
            float size = 0.0F;
            for (int i = 0; i < 4; i++) {
                from[i] = new float[] {face.get(i).x(), face.get(i).y(), face.get(i).z()};
                to[i] = from[i].clone();
                bend(to[i]);
                for (int k = 0; k < 3; k++) {
                    size = Math.max(size, Math.abs(from[i][k] - from[0][k]));
                }
            }
            int n = Math.clamp((int) Math.ceil(size / 1.2F), 2, 24);
            float[] at = new float[3];
            for (int i = 0; i <= n; i++) {
                for (int j = 0; j <= n; j++) {
                    float u = i / (float) n;
                    float v = j / (float) n;
                    for (int k = 0; k < 3; k++) {
                        at[k] = (from[0][k] * (1.0F - u) + from[1][k] * u) * (1.0F - v) + (from[3][k] * (1.0F - u) + from[2][k] * u) * v;
                    }
                    bend(at);
                    for (int k = 0; k < 3; k++) {
                        if (Math.abs(at[k] - (to[0][k] * (1.0F - u) + to[1][k] * u) * (1.0F - v) - (to[3][k] * (1.0F - u) + to[2][k] * u) * v) > 0.035F) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }

        /** Whether one beam goes from wheel to wheel, and the frame stands on that. */
        private static boolean isBeam(PartMesh mesh) {
            for (int face = 0; face < mesh.faces; face++) {
                float least = Float.MAX_VALUE;
                float most = -Float.MAX_VALUE;
                float high = 0.0F;
                for (int i = 0; i < 4; i++) {
                    least = Math.min(least, mesh.corners[face * 12 + i * 3]);
                    most = Math.max(most, mesh.corners[face * 12 + i * 3]);
                    high = Math.max(high, Math.abs(mesh.corners[face * 12 + i * 3 + 1]));
                }
                if (least < -3.0F && most > 3.0F && high < 2.4F) {
                    return true;
                }
            }
            return false;
        }

        /** How much a point of what's round an axle goes up and down with the frame: all of it at the top of a spring and where an arm's bolted on, and none at the wheel. */
        private float hung(PartMesh mesh, Way way, boolean beam, float x, float y, float z, float at) {
            boolean first = isFirst(at);
            float wheel = (first ? frontTrack : rearTrack) - 2.6F;
            float out = Math.abs(x);
            float arm = beam ? 0.0F : Math.clamp((wheel - out) / Math.max(1.0F, wheel - 4.6F), 0.0F, 1.0F);
            if (way == Way.RACK) {
                return arm;
            }
            // (As Layout.place has a spring go up when it's longer: from its foot, and from halfway up what it stands in.)
            boolean spring = mesh.toString().startsWith("springs_") || mesh.toString().startsWith("shocks_");
            float foot = spring ? 0.0F : 0.5F * mesh.max[1];
            float high = Math.clamp((y - foot) / Math.max(1.0F, mesh.max[1] - foot), 0.0F, 1.0F) * Math.clamp((wheel + 0.8F - out) / 0.8F, 0.0F, 1.0F);
            float link = !beam ? 0.0F : Math.clamp((Math.abs(z) - 1.6F) / Math.max(2.0F, Math.max(mesh.max[2], -mesh.min[2]) - 1.6F), 0.0F, 1.0F);
            return 1.0F - (1.0F - arm) * (1.0F - high) * (1.0F - link);
        }

        /** Whether what's {@code z} back is on its front axle, and not on one behind. */
        private boolean isFirst(float z) {
            return ahead || !behind && z < (heavy ? (kind.frontAxle + kind.rearAxle) / 2.0F : (kind.cowl + kind.bulkhead) / 2.0F);
        }

        /** What's between the wheels, {@code x} out from the middle: near those, it goes with them, and near the middle it stays. */
        private float reach(float x, float z) {
            boolean first = isFirst(z);
            float was = first ? kind.track : kind.rearTrack;
            float more = (first ? frontTrack : rearTrack) - was;
            float t = Math.clamp((Math.abs(x) - 3.2F) / Math.max(1.0F, was - 3.0F - 3.2F), 0.0F, 1.0F);
            return x + Math.signum(x) * more * t;
        }
    }

    // ---------------------------------------------------------------- where its parts go

    private static final Set<String> FRONT = Set.of("grille", "headlights", "hood", "fenders", "battery", "radiator", "horn", "horn_inside", "gun_bumper", "winch", "plow", "steering", "charge_port",
            "graphics", "assist_axle_front", "assist_hubs_front", "brakes_fl", "brakes_fr", "rim_fl", "rim_fr", "tire_fl", "tire_fr", "engine");
    private static final Set<String> REAR = Set.of("taillights", "fenders_rear", "tent_posts", "fire_pump", "gun_midship", "gun_skid", "spoiler", "jet", "water_drive", "twin_drive", "paddle_drive",
            "smoke_maker", "tow_gear", "fifth_wheel", "fuel_pump", "fuel_tank", "nitrous", "generator", "rollback", "differential", "customer_box", "vent_box", "food_sign_box", "camp_chairs_box",
            "water_tank_in", "water_tank_flat", "assist_axle_rear", "assist_hubs_rear", "brakes_rl", "brakes_rr", "rim_rl", "rim_rr", "tire_rl", "tire_rr");
    private static final List<String> FRONTS = List.of("front_", "ornament", "siren", "sensors_bumper_front", "purge");
    private static final List<String> REARS = List.of("rear_", "sensors_bumper_rear", "can_", "drawers", "crane", "parts_drawers", "workbench", "shop_power", "fluids", "work_light", "rescue", "pumps_rear", "subwoofer_", "amplifier_", "speaker_wall", "bed", "kitchen", "cupboards", "nook", "counter",
            "menu_", "awning", "home_", "customer", "vent", "food_sign", "camp_chairs");
    /** What goes from one end to the other. */
    private static final Set<String> LONG = Set.of("exhaust", "drivetrain", "underglow", "hull");
    /** What some of is at each end. */
    private static final Set<String> BOTH = Set.of("strobes", "sway_bars", "backup_camera", "cruise_control", "park_assist");
    /** What's on the axles, from one wheel to the other. */
    private static final Set<String> AXLES = Set.of("front_suspension", "rear_suspension", "steering", "sway_bars");
    /** What's as wide as the car, but stands on it and isn't part of it. */
    private static final List<String> WIDE = List.of("spoiler", "roof_extra", "tent", "beacon_bar", "visor_bar", "light_bar", "subwoofer_", "speaker_wall");

    private static boolean starts(String name, List<String> with) {
        return with.stream().anyMatch(name::startsWith);
    }

    /** Every place there is on it. */
    Map<String, List<Place>> places() {
        Map<String, List<Place>> out = new LinkedHashMap<>();
        Set<String> names = new LinkedHashSet<>(nose.placeNames());
        names.addAll(cabin.placeNames());
        names.addAll(tail.placeNames());
        for (String name : names) {
            List<Place> all = new ArrayList<>();
            if (name.startsWith("rollers_")) {
                all.addAll(base.places(name));
            } else if (heavy && isOnItsOwn(name)) {
                heavyPlaces(name, all);
            } else if (LONG.contains(name)) {
                whole.places(name).forEach(place -> all.add(placed(ofWhole, name, place)));
            } else if (BOTH.contains(name)) {
                for (Warp warp : new Warp[] {ofNose, ofCabin, ofTail}) {
                    for (Place place : warp.kind.places(name)) {
                        if ((place.z() < warp.kind.cowl ? ofNose : place.z() < warp.kind.bulkhead ? ofCabin : ofTail) == warp) {
                            all.add(placed(warp, name, place));
                        }
                    }
                }
            } else {
                Warp warp = FRONT.contains(name) || starts(name, FRONTS) ? ofNose : REAR.contains(name) || starts(name, REARS) ? ofTail : ofCabin;
                warp.kind.places(name).forEach(place -> all.add(placed(warp, name, place)));
            }
            if (!all.isEmpty()) {
                out.put(name, List.copyOf(all));
            }
        }
        out.put("frame", List.of(new Place(cabin.type.id(), 0.0F, 0.0F, 0.0F, false, false, 0.0F, new Bend(this, ofCabin, null, Way.FRAME))));
        if (heavy) {
            // (Under a coach's floor, all of that's where it always is.)
            for (String name : design.rearEngine ? new String[] {"engine", "radiator"} : new String[0]) {
                out.put(name, tail.places(name).stream().map(place -> new Place(place.model(), place.x(), place.y(), back + place.z() - tail.tail, place.mirrored(), place.turned())).toList());
            }
        } else if (design.rearEngine) {
            // The engine behind the back axle, facing it, and the fuel in the nose instead.
            float up = radius - tail.radius;
            out.put("engine", List.of(new Place("one", 0.0F, tail.places("engine").getFirst().y() + up, rearAxle + Math.min(3.6F, back - rearAxle - 5.8F), false, true)));
            for (String name : new String[] {"fuel_tank", "generator"}) {
                Place tank = nose.places(name).getFirst();
                out.put(name, List.of(new Place(tank.model(), 0.0F, tank.y() + radius - nose.radius, front + 6.2F, false, false)));
            }
        }
        return out;
    }

    /** What there's another way to find a place for on a big rig or a bus. */
    private boolean isOnItsOwn(String name) {
        return BusRows.LIVING.contains(name) || name.equals("sleeper") || name.equals("saddle_tank") || name.startsWith("seat") || name.equals("hull") || name.equals("underglow")
                || flat && (FRONT.contains(name) || starts(name, FRONTS));
    }

    private void heavyPlaces(String name, List<Place> all) {
        boolean lounge = design.cabin.isBusFrame() && design.tail.isBusFrame();
        if (BusRows.LIVING.contains(name)) { // (from one end of a bus's body to the other: there's only room if there's all of one)
            if (lounge) {
                cabin.places(name).forEach(place -> all.add(placed(ofCabin, name, place)));
            }
        } else if (name.startsWith("seat")) {
            cabin.places(name).stream().filter(place -> lounge || place.z() < cabin.bulkhead - BEHIND).forEach(place -> all.add(placed(ofCabin, name, place)));
        } else if (name.equals("hull") || name.equals("underglow")) {
            base.places(name).forEach(place -> all.add(placed(ofBase, name, place)));
        } else if (name.equals("sleeper") || name.equals("saddle_tank")) {
            // (As long as there's room for: they come in three sizes.)
            float room = rearAxle - spread - rearArch - bulkhead - 6.8F;
            String size = room > 22.9F ? "h68" : room > 16.9F ? "h62" : "h38";
            tail.places(name).forEach(place -> all.add(placed(ofSleeper, name, new Place(size, 0.0F, 0.0F, tail.bulkhead, place.mirrored(), place.turned()))));
        } else if (name.equals("radiator")) {
            all.add(new Place("one", 0.0F, base.places(name).getFirst().y(), front + 3.0F, false, false));
        } else { // (with no hood, some of what's in front is on the nose, and the rest's under the cabin or up on its roof)
            nose.places(name).stream().filter(place -> place.z() < nose.cowl + 0.01F).forEach(place -> all.add(placed(ofNose, name, place)));
            cabin.places(name).stream().filter(place -> place.z() > cabin.cowl + 0.01F).forEach(place -> all.add(placed(ofCabin, name, place)));
        }
    }

    /** How far ahead of the back of the cabin the last row of seats has to be, if that's where the body ends. */
    private static final float BEHIND = 4.75F;

    /** How far back something on an axle is now, and how far out. */
    private Place onAxle(Warp warp, Place was, String model, float x) {
        FrameKind kind = warp.kind;
        boolean first = warp.isFirst(was.z());
        return new Place(model, x, radius, first ? frontAxle + was.z() - kind.frontAxle : rearAxle + was.z() - kind.rearAxle, was.mirrored(), was.turned(), was.tilt());
    }

    /** The same for a wheel, or what's in one: as far in from the outside one as it was. */
    private float wheelAt(Warp warp, Place was) {
        boolean first = warp.isFirst(was.z());
        return Math.signum(was.x()) * ((first ? frontTrack : rearTrack) - (first ? warp.kind.track : warp.kind.rearTrack) + Math.abs(was.x()));
    }

    private Place placed(Warp warp, String name, Place was) {
        int corner = corner(name);
        if (heavy) {
            boolean first = warp.isFirst(was.z());
            if (corner >= 0) {
                return onAxle(warp, was, name.startsWith("brakes_") ? was.model() : Integer.toString((int) (first ? frontWheel : rearWheel)), wheelAt(warp, was));
            }
            if (AXLES.contains(name)) {
                Place at = onAxle(warp, was, was.model(), was.x());
                boolean same = lift == 0.0F && Math.abs((first ? frontTrack : rearTrack) - (first ? warp.kind.track : warp.kind.rearTrack)) < 0.02F;
                return same ? at : at.bent(new Bend(this, warp, was, name.endsWith("suspension") ? Way.AXLE : Way.RACK));
            }
            if (name.startsWith("assist_") && Math.abs(was.x()) > 1.0F) {
                return onAxle(warp, was, was.model(), wheelAt(warp, was));
            }
            if (name.equals("differential") || name.equals("front_differential") || name.startsWith("assist_axle")) {
                return onAxle(warp, was, was.model(), was.x());
            }
        }
        if (corner >= 0) {
            float side = Math.signum(was.x());
            boolean wheel = !name.startsWith("brakes_");
            return new Place(wheel ? Integer.toString((int) (corner < 2 ? frontWheel : rearWheel)) : was.model(), side * (corner < 2 ? frontTrack : rearTrack), radius, corner < 2 ? frontAxle : rearAxle,
                    was.mirrored(), was.turned(), was.tilt());
        }
        if (AXLES.contains(name)) {
            boolean ahead = warp == ofNose;
            Place at = new Place(was.model(), was.x(), radius, ahead ? frontAxle : rearAxle, was.mirrored(), was.turned(), was.tilt());
            boolean same = lift == 0.0F && Math.abs((ahead ? frontTrack : rearTrack) - (ahead ? warp.kind.track : warp.kind.rearTrack)) < 0.02F;
            return same ? at : at.bent(new Bend(this, warp, was, name.endsWith("suspension") ? Way.AXLE : Way.RACK));
        }
        if (name.startsWith("assist_") && Math.abs(was.x()) > 1.0F) {
            return new Place(was.model(), Math.signum(was.x()) * (warp == ofNose ? frontTrack : rearTrack), radius, warp == ofNose ? frontAxle : rearAxle, was.mirrored(), was.turned(), was.tilt());
        }
        if (name.equals("differential") || name.equals("front_differential") || name.startsWith("assist_axle")) {
            return new Place(was.model(), was.x(), radius, warp == ofNose ? frontAxle : rearAxle, was.mirrored(), was.turned(), was.tilt());
        }
        if (name.equals("tent_size")) { // (not a place at all: how wide one can be)
            return new Place(was.model(), was.x() * warp.across, was.y(), was.z(), was.mirrored(), was.turned(), was.tilt());
        }
        boolean panel = !was.model().equals("one") && (was.x() == 0.0F && was.y() == 0.0F || name.startsWith("rescue"));
        Float by = panel ? warp.moves() : null;
        if (panel && by == null) {
            return new Place(was.model(), 0.0F, 0.0F, 0.0F, false, false, 0.0F, new Bend(this, warp, was, Way.BODY));
        }
        if (heavy && panel) {
            return new Place(was.model(), was.x(), was.y(), was.z() + by, was.mirrored(), was.turned(), was.tilt(), was.bend());
        }
        float[] at = {was.x(), was.y(), was.z()};
        if (by != null) {
            at[2] += by;
        } else {
            warp.bend(at);
        }
        if (name.startsWith("engine")) { // (as far behind the radiator as its nose has it)
            at[2] = !name.equals("engine") ? at[2] : flat ? frontAxle + was.z() - warp.kind.frontAxle : Math.min(frontAxle + was.z() - nose.frontAxle + half(Size.DASH) * 0.5F, cowl - 5.6F);
            at[1] = was.y() + (name.equals("engine") ? radius - warp.kind.radius : at[1] - was.y());
        }
        Place out = new Place(was.model(), at[0], at[1], at[2], was.mirrored(), was.turned(), was.tilt());
        return !panel && starts(name, WIDE) && Math.abs(warp.across - 1.0F) > 0.004F ? out.bent(new Bend(this, warp, was, Way.WIDE)) : out;
    }

    private static int corner(String name) {
        return !name.startsWith("rim_") && !name.startsWith("tire_") && !name.startsWith("brakes_") ? -1 : List.of("fl", "fr", "rl", "rr").indexOf(name.substring(name.length() - 2));
    }

    /** Where the ends of an exhaust's pipes are, or its mufflers. */
    Map<String, List<Place>> pipes(Map<String, List<Place>> own) {
        Map<String, List<Place>> out = new HashMap<>();
        own.forEach((name, places) -> out.put(name, places.stream().map(place -> {
            float[] at = {place.x(), place.y(), place.z()};
            ofWhole.bend(at);
            return new Place(place.model(), at[0], at[1], at[2], place.mirrored(), place.turned(), place.tilt());
        }).toList()));
        return out;
    }

    /** How wide a car on it is, and how tall, in blocks: as much more than its cabin's own sort as the body is. */
    public float across() {
        return (heavy ? Math.max(0.0F, lines.widest()) / 8.0F : 0.0F) + cabin.type.width * width / cabin.width + Math.max(0.0F, Math.max(frontTrack - width, rearTrack - width) - Math.max(cabin.track - cabin.width, 0.0F)) / 8.0F;
    }

    public float tall() {
        return cabin.type.height + (roof - cabin.roof + Math.max(0.0F, lift - cabin.lift) + (heavy ? Math.max(0.0F, lines.highest()) : 0.0F)) / 16.0F;
    }

    FrameKind whole() {
        return whole;
    }

    List<float[]> seats() {
        boolean all = !heavy || design.tail.isBusFrame();
        return cabin.upright.stream().filter(hips -> all || hips[2] < cabin.bulkhead - BEHIND).map(hips -> {
            float[] at = {hips[0], hips[1], hips[2]};
            ofCabin.bend(at);
            return at;
        }).toList();
    }

    float cut() {
        return along(ofCabin.fromZ, ofCabin.toZ, cabin.cut);
    }

    float[][] section() {
        float[][] out = new float[cabin.section.length][];
        for (int i = 0; i < out.length; i++) {
            out[i] = new float[] {ofCabin.height(cabin.section[i][0]), cabin.section[i][1] * ofCabin.across};
            if (heavy) {
                float[] at = {out[i][1], out[i][0], cut()};
                lines.bend(at);
                out[i] = new float[] {at[1], at[0]};
            }
        }
        return out;
    }

    float[][] posts() {
        List<float[]> out = new ArrayList<>();
        for (float[] post : cabin.posts) {
            if (post[2] < cabin.bulkhead + 1.0F) {
                float[] at = post.clone();
                ofCabin.bend(at);
                out.add(at);
            }
        }
        for (float[] post : tail.posts) {
            if (post[2] > tail.bulkhead + 2.0F) {
                float[] at = post.clone();
                ofTail.bend(at);
                out.add(at);
            }
        }
        return out.toArray(float[][]::new);
    }

    /** How high its deck is at the back, as a rear body's is. */
    float deck() {
        float[] at = {0.0F, tail.deck, tail.tail};
        ofTail.bend(at);
        return at[1];
    }

    float hoodAtNose() {
        return heavy ? hoodTip() + (flat ? 0.0F : lines.hood(front)) : ofNose.shouldered(nose.nose);
    }

    /** How big an engine there's room for: as its nose has, or one size more or less for a lot more or less of it. */
    int bay() {
        if (heavy) {
            return cabin.bay;
        }
        if (design.rearEngine) {
            return back - rearAxle > 12.0F ? 4 : 3;
        }
        float more = cowl - front - (nose.cowl - nose.nose);
        return Math.clamp(nose.bay + (more >= 5.0F ? 1 : more <= -3.0F ? -1 : 0), 1, 4);
    }

    Map<String, Tracks.Loop> tracks() {
        Map<String, Tracks.Loop> out = new HashMap<>();
        base.tracks.forEach((kind, loop) -> out.put(kind, loop.reach(frontAxle - base.frontAxle, rearAxle - base.rearAxle, loop.x + Math.max(frontTrack, rearTrack) - base.track, loop.lift)));
        return Map.copyOf(out);
    }

    /** A track's frame, {@code beams}, made for the cabin's own frame, spread out along this car's {@code loop}. */
    Layout.Piece reach(Layout.Piece beams, Tracks.Loop loop) {
        return Bodywork.reach(beams, loop, base.tracks.get(loop.kind), frontAxle - base.frontAxle, rearAxle - base.rearAxle, tracked);
    }

    private final Map<String, PartMesh> tracked = new ConcurrentHashMap<>();

    private final Map<String, PartMesh> frames = java.util.Collections.synchronizedMap(new LinkedHashMap<>(4, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, PartMesh> eldest) {
            return size() > 4;
        }
    });

    /** The frame itself, every tube of it, its joints welded as {@code joints} says (see {@link Metalwork#joints}). */
    PartMesh frame(String joints) {
        PartMesh made = frames.get(joints);
        if (made == null) {
            PartMesh shape = com.reiko.cars.chassis.FrameShape.of(kind, joints);
            made = shape.like(shape);
            frames.put(joints, made);
        }
        return made;
    }

    PartMesh frame() {
        return frame("");
    }

    // ---------------------------------------------------------------- for whoever's drawing it up

    /** Where things are on a frame to {@code design}: what its tubes have to reach, and to keep out of. */
    public FrameKind kind() {
        return kind;
    }

    FrameKind kind;
    com.reiko.cars.chassis.FrameTest test;
}
