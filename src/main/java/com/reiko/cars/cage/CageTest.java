package com.reiko.cars.cage;

import com.reiko.cars.cage.CageDesign.Bar;
import com.reiko.cars.cage.CageDesign.Joint;
import com.reiko.cars.cage.CageDesign.Spot;
import com.reiko.cars.chassis.FrameDesign.Metal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * What becomes of a roll cage in a cabin that's hit: from the front, from the side, from behind, and on its roof. Its bars are beams, welded together where their joints are and
 * bolted to the car where their feet are; each hit pushes on whatever bars there are near where a car gives way; and what comes out is how much each bar has to take, how far the
 * cage gives, and so how much of the hit it keeps off whoever's inside.
 */
public final class CageTest {
    /** Where a car's hit. */
    public enum Hit {
        FRONT(0.3F, 40_000.0, 0, 0, 1), SIDE(0.3F, 26_000.0, -1, 0, 0), REAR(0.15F, 28_000.0, 0, 0, -1), ROOF(0.25F, 48_000.0, 0, -1, 0);

        /** How much of the whole it counts for. */
        public final float counts;
        /** How hard it is, in newtons, and which way it pushes. */
        final double force;
        final float[] way;

        Hit(float counts, double force, float x, float y, float z) {
            this.counts = counts;
            this.force = force;
            this.way = new float[] {x, y, z};
        }

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("cage.reikocars.hit." + id());
        }

        /** Where a crash at {@code angle} is: 0 from in front, a quarter turn from the left, and so on round. */
        public static Hit at(double angle) {
            double ahead = Math.cos(angle);
            return ahead > 0.6 ? FRONT : ahead < -0.6 ? REAR : SIDE;
        }
    }

    /** Something that's wrong with one. */
    public record Fault(What what, int bar, int joint) {
        public enum What {
            EMPTY(true), LOOSE(true), NO_FEET(true), SOMEBODY(true), WHEEL(true), WEAK(false), HANGING(false), HEAD(false);

            /** Whether it can't be made till that's put right. */
            public final boolean isBad;

            What(boolean isBad) {
                this.isBad = isBad;
            }
        }

        public Component displayName() {
            return Component.translatable("cage.reikocars.fault." + what.name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    /** One straight piece of a bar, between two places it's joined to something or bent: {@code bar}'s which bar it's of. */
    private record Beam(int a, int b, int bar, boolean brace) {
    }

    /** A bar from one bend to the next, or to its end: which joints those are; and where along it something else is welded to it, with which node that is. */
    private record Run(int a, int b, int bar, boolean left, boolean brace, boolean starts, boolean ends, List<double[]> on) {
    }

    /** Where the end of one bar's welded to another, or two cross: where that is, which bar's end it is (or -1), and whether that's the one on the left. */
    public record Weld(float[] at, int bar, boolean left, int joint) {
    }

    /** Where a hit pushes on a beam, how far along it that is, and with how much, in newtons each way. */
    private record Push(int beam, double at, double cover, double[] force) {
    }

    /** Somewhere a hit's felt: {x, y, z}, and how much of the hit that is. */
    private record Felt(float[] at, float share) {
    }

    private static final double METER = 1.0 / 16.0;
    /** How much steel there is in one length of tubing, in kilograms. (As a frame's are counted.) */
    private static final double LENGTH = 8.0;
    /** A foot's plate and bolts. */
    private static final double FOOT = 0.7;
    /** How much of a crash the best there could be keeps off, of 1. */
    private static final float MOST = 0.36F;
    private static final int KEPT = 200;
    private static final Map<String, CageTest> DONE = new LinkedHashMap<>(64, 0.75F, true);

    public final CageDesign design;
    public final CageRoom room;
    public final List<Fault> faults = new ArrayList<>();
    /** How much of each hit it keeps off, 0 to 1, by {@link Hit}. */
    public final float[] guards = new float[Hit.values().length];
    /** For each bar, how near it comes to bending for good, in whichever hit's worst for it: 1 and it does. */
    public final float[] loads;
    /** The same, for each hit. */
    public final float[][] each;
    /** What the tubes and their feet weigh, in kilograms; how much tube there is, in meters; and how many lengths of tubing it takes. */
    public final float mass;
    public final float length;
    public final int tubing;
    /** How much stiffer it makes the car, 0 to 1. */
    public final float stiff;
    /** Everywhere two bars meet, on both sides. */
    public final List<Weld> welds = new ArrayList<>();
    /** Which joints are feet, on the right and then on the left. */
    private final boolean[] feet;

    private final int n;
    /** Which node each of the joints is, on the right and then on the left. */
    private final int[] as;
    /** Every joint, on the right and then on the left; and then wherever two bars cross. */
    private final List<double[]> nodes = new ArrayList<>();
    private final List<Run> runs = new ArrayList<>();
    private final List<Beam> beams = new ArrayList<>();

    public static CageTest of(CageDesign design, CageRoom room) {
        String key = room.id + "/" + design.code();
        synchronized (DONE) {
            CageTest out = DONE.get(key);
            if (out == null) {
                out = new CageTest(design, room);
                DONE.put(key, out);
                if (DONE.size() > KEPT) {
                    DONE.remove(DONE.keySet().iterator().next());
                }
            }
            return out;
        }
    }

    private CageTest(CageDesign design, CageRoom room) {
        this.design = design;
        this.room = room;
        this.n = design.joints.size();
        this.loads = new float[design.bars.size()];
        this.each = new float[Hit.values().length][design.bars.size()];
        for (int i = 0; i < n * 2; i++) {
            float[] at = room.at(design.joints.get(i % n), i >= n);
            nodes.add(new double[] {at[0], at[1], at[2]});
        }
        // (Two that are as good as in the same place are one.)
        this.as = new int[n * 2];
        for (int i = 0; i < n * 2; i++) {
            as[i] = i;
            for (int j = 0; j < i && as[i] == i; j++) {
                as[i] = as[j] == j && distance(nodes.get(i), nodes.get(j)) < 0.5 ? j : i;
            }
        }
        double metal = 0.0;
        double all = 0.0;
        for (int i = 0; i < design.bars.size(); i++) {
            Bar bar = design.bars.get(i);
            for (Bar one : design.isPair(bar) ? List.of(bar, bar.other()) : List.of(bar)) {
                for (int k = 1; k < one.spots().size(); k++) {
                    int a = node(one.spots().get(k - 1));
                    int b = node(one.spots().get(k));
                    double long_ = distance(nodes.get(a), nodes.get(b)) * METER;
                    if (long_ > 1.0E-3) {
                        runs.add(new Run(a, b, i, one != bar, bar.brace(), k == 1, k == one.spots().size() - 1, new ArrayList<>()));
                        all += long_;
                        metal += long_ * area(bar.brace());
                    }
                }
            }
        }
        join();
        this.feet = findFeet();
        int standing = 0;
        for (boolean foot : feet) {
            standing += foot ? 1 : 0;
        }
        this.length = (float) all;
        this.mass = (float) (metal * design.metal().heavy + standing * FOOT * (design.metal() == Metal.ALLOY ? 0.4 : 1.0));
        this.tubing = (int) Math.ceil(metal * Metal.STEEL.heavy / LENGTH - 1.0E-6);
        double firm = 0.0;
        if (check()) {
            firm = solve();
        }
        this.stiff = (float) firm;
        look();
    }

    private int node(Spot spot) {
        return as[spot.joint() + (spot.left() && !design.joints.get(spot.joint()).isMiddle() ? n : 0)];
    }

    private double length(Beam beam) {
        return distance(nodes.get(beam.a), nodes.get(beam.b));
    }

    private static double distance(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    // ---- what there is to say about it ----

    /** Whether it could be made and put in a car. */
    public boolean isSound() {
        return faults.stream().noneMatch(fault -> fault.what.isBad);
    }

    public float guard(Hit hit) {
        return guards[hit.ordinal()];
    }

    /** How much it's worth all round, 0 to 1. */
    public float guard() {
        float out = 0.0F;
        for (Hit hit : Hit.values()) {
            out += hit.counts * guard(hit);
        }
        return out;
    }

    /** How much of a crash it keeps off, taking it all round: what other cages have for their "armor". */
    public float armor() {
        return Math.round(MOST * guard() * 1000.0F) / 1000.0F;
    }

    /** How much more, or less, than that it keeps off one from {@code hit}. */
    public float armor(Hit hit) {
        return MOST * guard(hit);
    }

    /** How much sooner a car with it goes where it's pointed, as a share. */
    public float turn() {
        return Math.round(0.042F * stiff * 1000.0F) / 1000.0F;
    }

    private boolean isBolted(int node) {
        return node < feet.length && feet[node];
    }

    /** Whether joint {@code joint} is bolted to the car, on that side. */
    public boolean isFoot(int joint, boolean left) {
        return feet[joint + (left && !design.joints.get(joint).isMiddle() ? n : 0)]; // (one of those that are as good as in one place is enough)
    }

    // ---- how it's put together ----

    private double area(boolean brace) {
        double out = design.wide(brace) / 1000.0;
        double in = out - 2.0 * design.wall(brace) / 1000.0;
        return Math.PI / 4.0 * (out * out - in * in);
    }

    private double bends(boolean brace) {
        double out = design.wide(brace) / 1000.0;
        double in = out - 2.0 * design.wall(brace) / 1000.0;
        return Math.PI / 64.0 * (Math.pow(out, 4) - Math.pow(in, 4));
    }

    /**
     * Welds together whatever touches: a joint that's on another bar's part of the way along, and two bars that cross. Then every bar's as many beams as it has places like that.
     */
    private void join() {
        double near = near(room);
        boolean[] used = new boolean[n * 2];
        for (Run run : runs) {
            used[run.a] = used[run.b] = true;
        }
        for (Run run : runs) {
            float[] a = floats(nodes.get(run.a));
            float[] b = floats(nodes.get(run.b));
            double long_ = distance(nodes.get(run.a), nodes.get(run.b));
            for (int i = 0; i < n * 2; i++) {
                if (used[i] && i != run.a && i != run.b) {
                    float[] p = floats(nodes.get(i));
                    float t = nearest(a, b, p);
                    if (t * long_ > 0.3 && (1.0F - t) * long_ > 0.3 && far(a, b, p) < near) {
                        run.on.add(new double[] {t, i});
                    }
                }
            }
        }
        for (int i = 0; i < runs.size(); i++) {
            for (int j = i + 1; j < runs.size(); j++) {
                cross(runs.get(i), runs.get(j));
            }
        }
        for (Run run : runs) {
            run.on.sort(java.util.Comparator.comparingDouble(on -> on[0]));
            int from = run.a;
            for (double[] on : run.on) {
                if ((int) on[1] != from) {
                    beams.add(new Beam(from, (int) on[1], run.bar, run.brace));
                    from = (int) on[1];
                }
            }
            beams.add(new Beam(from, run.b, run.bar, run.brace));
        }
        // Where a bar ends on something else, that's a weld; and so's wherever two cross.
        for (Run run : runs) {
            if (run.starts && isMet(run, run.a)) {
                welds.add(new Weld(floats(nodes.get(run.a)), run.bar, run.left, run.a % n));
            }
            if (run.ends && isMet(run, run.b)) {
                welds.add(new Weld(floats(nodes.get(run.b)), run.bar, run.left, run.b % n));
            }
        }
        for (int i = n * 2; i < nodes.size(); i++) {
            welds.add(new Weld(floats(nodes.get(i)), -1, false, -1));
        }
    }

    /** Whether some other bar's at {@code node} too. */
    private boolean isMet(Run run, int node) {
        return runs.stream().anyMatch(other -> (other.bar != run.bar || other.left != run.left) && (other.a == node || other.b == node || other.on.stream().anyMatch(on -> (int) on[1] == node)));
    }

    /** If those two cross, with nothing to hold them together there yet, they're joined where they do. */
    private void cross(Run one, Run two) {
        if (one.a == two.a || one.a == two.b || one.b == two.a || one.b == two.b) {
            return;
        }
        double[] p = nodes.get(one.a);
        double[] q = nodes.get(two.a);
        double[] u = less(nodes.get(one.b), p);
        double[] v = less(nodes.get(two.b), q);
        double[] w = less(p, q);
        double uu = dot(u, u);
        double uv = dot(u, v);
        double vv = dot(v, v);
        double flat = uu * vv - uv * uv;
        if (flat < 1.0E-3 * uu * vv) {
            return; // (side by side)
        }
        double s = (uv * dot(v, w) - vv * dot(u, w)) / flat;
        double t = (uu * dot(v, w) - uv * dot(u, w)) / flat;
        if (s <= 0.0 || s >= 1.0 || t <= 0.0 || t >= 1.0) {
            return;
        }
        double[] at = new double[3];
        double apart = 0.0;
        for (int i = 0; i < 3; i++) {
            double x = p[i] + u[i] * s;
            double y = q[i] + v[i] * t;
            at[i] = (x + y) / 2.0;
            apart += (x - y) * (x - y);
        }
        if (Math.sqrt(apart) > 0.9 * (design.half(one.brace) + design.half(two.brace))) {
            return;
        }
        int node = -1;
        for (Run run : List.of(one, two)) {
            for (double[] on : run.on) {
                node = distance(nodes.get((int) on[1]), at) < 1.0 ? (int) on[1] : node;
            }
            node = distance(nodes.get(run.a), at) < 1.0 ? run.a : distance(nodes.get(run.b), at) < 1.0 ? run.b : node;
        }
        if (node < 0) {
            node = nodes.size();
            nodes.add(at);
        }
        put(one, s, node);
        put(two, t, node);
    }

    private static void put(Run run, double t, int node) {
        if (run.a != node && run.b != node && run.on.stream().noneMatch(on -> (int) on[1] == node)) {
            run.on.add(new double[] {t, node});
        }
    }

    private static double[] less(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    /** A bar's bolted down where it's on the floor; and where one ends on the back wall or the firewall, with nothing else going by there for it to be welded to. */
    private boolean[] findFeet() {
        boolean[] out = new boolean[n * 2];
        for (Run run : runs) {
            for (int end = 0; end < 2; end++) {
                int node = end == 0 ? run.a : run.b;
                Joint joint = design.joints.get(node % n);
                boolean wall = joint.up() < CageRoom.HALF && (joint.along() == 0 || joint.along() == CageRoom.ALONG && room.walled);
                out[node] |= nodes.get(node)[1] < room.floor + 0.01 || wall && (end == 0 ? run.starts : run.ends) && isAlone(node);
            }
        }
        return out;
    }

    /** Whether nothing goes through {@code node}: everything there ends there. */
    private boolean isAlone(int node) {
        return runs.stream().noneMatch(run -> run.a == node && !run.starts || run.b == node && !run.ends || run.on.stream().anyMatch(on -> (int) on[1] == node));
    }

    /** What's wrong with it that has nothing to do with how strong it is. False if there's no working that out. */
    private boolean check() {
        if (beams.isEmpty()) {
            faults.add(new Fault(Fault.What.EMPTY, -1, -1));
            return false;
        }
        int[] part = new int[nodes.size()];
        int[] ends = new int[nodes.size()];
        for (int i = 0; i < part.length; i++) {
            part[i] = i;
        }
        for (Beam beam : beams) {
            part[root(part, beam.a)] = root(part, beam.b);
            ends[beam.a]++;
            ends[beam.b]++;
        }
        boolean[] held = new boolean[nodes.size()];
        boolean any = false;
        for (int i = 0; i < feet.length; i++) {
            if (feet[i]) {
                held[root(part, i)] = true;
                any = true;
            }
        }
        if (!any) {
            faults.add(new Fault(Fault.What.NO_FEET, -1, -1));
            return false;
        }
        for (Beam beam : beams) {
            if (!held[root(part, beam.a)]) {
                faults.add(new Fault(Fault.What.LOOSE, beam.bar, beam.a < n * 2 ? beam.a % n : -1));
                return false;
            }
        }
        for (Beam beam : beams) {
            for (int node : new int[] {beam.a, beam.b}) {
                if (ends[node] == 1 && !isBolted(node) && node < n && faults.isEmpty()) {
                    faults.add(new Fault(Fault.What.HANGING, beam.bar, node % n));
                }
            }
        }
        return true;
    }

    private static int root(int[] part, int i) {
        while (part[i] != i) {
            i = part[i];
        }
        return i;
    }

    /** Whether it goes through anybody, or is where they'd hit their head. */
    private void look() {
        List<CageRoom.Box> people = room.people();
        List<float[]> heads = room.heads();
        Fault head = null;
        for (Beam beam : beams) {
            float[] a = floats(nodes.get(beam.a));
            float[] b = floats(nodes.get(beam.b));
            float half = design.half(beam.brace) * 0.8F;
            for (CageRoom.Box box : people) {
                Fault.What what = box.wheel() ? Fault.What.WHEEL : Fault.What.SOMEBODY;
                if (box.isCrossed(a, b, half) && faults.stream().noneMatch(fault -> fault.what == what && fault.bar == beam.bar)) {
                    faults.add(new Fault(what, beam.bar, -1));
                }
            }
            for (float[] at : heads) {
                if (head == null && !design.is(Pick.PADS) && far(a, b, at) < HEAD) {
                    head = new Fault(Fault.What.HEAD, beam.bar, -1);
                }
            }
        }
        if (head != null) {
            faults.add(head);
        }
        if (loads.length > 0 && isSound()) {
            int worst = 0;
            for (int i = 0; i < loads.length; i++) {
                worst = loads[i] > loads[worst] ? i : worst;
            }
            if (loads[worst] > 2.4F) {
                faults.add(new Fault(Fault.What.WEAK, worst, -1));
            }
        }
    }

    /** How near a bare bar can be to the middle of somebody's head before it's one they'd hit it on. */
    private static final float HEAD = 4.4F;

    private static float[] floats(double[] at) {
        return new float[] {(float) at[0], (float) at[1], (float) at[2]};
    }

    /** How near a bar the end of another has to be to be welded to it. */
    static float near(CageRoom room) {
        return 0.75F * (room.top - room.floor) / 20.0F;
    }

    static float far(float[] a, float[] b, float[] p) {
        float t = nearest(a, b, p);
        return (float) Math.sqrt(Mth.square(Mth.lerp(t, a[0], b[0]) - p[0]) + Mth.square(Mth.lerp(t, a[1], b[1]) - p[1]) + Mth.square(Mth.lerp(t, a[2], b[2]) - p[2]));
    }

    /** How far along from {@code a} to {@code b} is nearest to {@code p}, 0 to 1. */
    static float nearest(float[] a, float[] b, float[] p) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float dz = b[2] - a[2];
        float all = dx * dx + dy * dy + dz * dz;
        return all < 1.0E-6F ? 0.0F : Mth.clamp(((p[0] - a[0]) * dx + (p[1] - a[1]) * dy + (p[2] - a[2]) * dz) / all, 0.0F, 1.0F);
    }

    // ---- hitting it ----

    /** Where each hit's felt: the parts of a car that give way in it. For one from the side, it's the right that's hit, or the left. */
    private List<Felt> felt(Hit hit, boolean left) {
        float side = left ? -1.0F : 1.0F;
        float doors = room.outer(room.belt);
        float up = room.outer(room.top);
        float sill = Mth.lerp(0.45F, room.floor, room.belt);
        float mid = (room.belt + room.top) / 2.0F;
        float ahead = room.front(room.top);
        return switch (hit) {
            case FRONT -> List.of(new Felt(new float[] {doors, sill, room.front(sill)}, 0.18F), new Felt(new float[] {-doors, sill, room.front(sill)}, 0.18F),
                    new Felt(new float[] {doors * 0.8F, room.belt, room.front(room.belt)}, 0.17F), new Felt(new float[] {-doors * 0.8F, room.belt, room.front(room.belt)}, 0.17F),
                    new Felt(new float[] {up, room.top, ahead}, 0.15F), new Felt(new float[] {-up, room.top, ahead}, 0.15F));
            case SIDE -> List.of(new Felt(new float[] {doors * side, sill, room.middle * 0.35F}, 0.26F), new Felt(new float[] {doors * side, sill, room.middle * 0.75F}, 0.28F),
                    new Felt(new float[] {doors * side, room.belt, room.middle}, 0.2F), new Felt(new float[] {up * side, room.top, (ahead + room.middle) / 2.0F}, 0.13F),
                    new Felt(new float[] {(doors + up) / 2.0F * side, mid, room.middle}, 0.13F));
            case REAR -> List.of(new Felt(new float[] {doors * 0.8F, room.belt, room.middle}, 0.24F), new Felt(new float[] {-doors * 0.8F, room.belt, room.middle}, 0.24F),
                    new Felt(new float[] {0.0F, mid, room.middle}, 0.2F), new Felt(new float[] {up, room.top, room.middle}, 0.16F), new Felt(new float[] {-up, room.top, room.middle}, 0.16F));
            case ROOF -> List.of(new Felt(new float[] {up, room.top, ahead}, 0.18F), new Felt(new float[] {-up, room.top, ahead}, 0.18F), new Felt(new float[] {up, room.top, room.middle}, 0.22F),
                    new Felt(new float[] {-up, room.top, room.middle}, 0.22F), new Felt(new float[] {0.0F, room.top, (ahead + room.middle) / 2.0F}, 0.2F));
        };
    }

    /** Hits it every way there is. @return how stiff that makes the car, 0 to 1 */
    private double solve() {
        int[] number = new int[nodes.size()];
        Arrays.fill(number, -1);
        int size = 0;
        for (Beam beam : beams) {
            for (int node : new int[] {beam.a, beam.b}) {
                if (number[node] < 0 && !isBolted(node)) {
                    number[node] = size;
                    size += 6;
                }
            }
        }
        double[][] stiff = new double[size][size];
        double e = design.metal().stiff * 1.0E9;
        double[][][] own = new double[beams.size()][][];
        for (int i = 0; i < beams.size(); i++) {
            Beam beam = beams.get(i);
            own[i] = stiffness(beam, e);
            int[] to = {number[beam.a], number[beam.b]};
            for (int r = 0; r < 12; r++) {
                for (int c = 0; c < 12; c++) {
                    if (to[r / 6] >= 0 && to[c / 6] >= 0) {
                        stiff[to[r / 6] + r % 6][to[c / 6] + c % 6] += own[i][r][c];
                    }
                }
            }
        }
        if (!factor(stiff)) {
            return 0.0;
        }
        double gives = 0.0;
        for (Hit hit : Hit.values()) {
            float kept = 0.0F;
            int sides = hit == Hit.SIDE ? 2 : 1;
            for (int side = 0; side < sides; side++) {
                double[] out = hit(hit, side == 1, stiff, number, own, e);
                kept += (float) out[0] / sides;
                gives += (hit == Hit.SIDE ? 0.3 : hit == Hit.FRONT ? 0.4 : 0.0) * out[1];
            }
            guards[hit.ordinal()] = Mth.clamp(kept, 0.0F, 1.0F);
        }
        return Mth.clamp(gives, 0.0, 1.0);
    }

    /** How much more than it takes to bend a bar it takes for half of what it was keeping off to get by; and how much that of one somewhere else counts. */
    private static final double HOLDS = 1.6;
    private static final double REST = 0.8;

    /** @return how much of it's kept off, and how stiff it was about it, each 0 to 1 */
    private double[] hit(Hit hit, boolean left, double[][] stiff, int[] number, double[][][] own, double e) {
        // How near a bar has to be to where it's felt to take all of it, and any: further, in a big cabin.
        double big = Math.max(1.0, (room.top - room.floor) / 20.0);
        double near = 2.6 * big;
        double far = 7.6 * big;
        List<Push> pushes = new ArrayList<>();
        double covered = 0.0;
        for (Felt felt : felt(hit, left)) {
            int best = -1;
            double at = 0.0;
            double away = far;
            for (int i = 0; i < beams.size(); i++) {
                float[] a = floats(nodes.get(beams.get(i).a));
                float[] b = floats(nodes.get(beams.get(i).b));
                float distance = far(a, b, felt.at);
                if (distance < away) {
                    away = distance;
                    best = i;
                    at = nearest(a, b, felt.at);
                }
            }
            double cover = Mth.clamp((far - away) / (far - near), 0.0, 1.0) * felt.share;
            if (best >= 0 && cover > 0.0) {
                covered += cover;
                double force = hit.force * cover / Math.pow(big, 1.5); // (there's more of a big one to give, before it's the cage's turn)
                // (Nobody's ever hit quite straight.)
                pushes.add(new Push(best, at, cover, new double[] {(hit.way[0] + (hit.way[0] == 0.0F ? 0.08F : 0.0F)) * force, hit.way[1] * force, hit.way[2] * force}));
            }
        }
        if (pushes.isEmpty()) {
            return new double[] {0.0, 0.0};
        }
        double[] load = new double[stiff.length];
        double[][] fixed = new double[beams.size()][12];
        for (Push push : pushes) {
            Beam beam = beams.get(push.beam);
            double[] end = shared(beam, push);
            int[] to = {number[beam.a], number[beam.b]};
            for (int k = 0; k < 12; k++) {
                fixed[push.beam][k] += end[k];
                if (to[k / 6] >= 0) {
                    load[to[k / 6] + k % 6] += end[k];
                }
            }
        }
        back(stiff, load);
        double[] takes = new double[beams.size()];
        double worst = 0.0;
        for (int i = 0; i < beams.size(); i++) {
            Beam beam = beams.get(i);
            double[] moved = moved(beam, load, number);
            double[] ends = new double[12];
            for (int r = 0; r < 12; r++) {
                ends[r] = -fixed[i][r];
                for (int c = 0; c < 12; c++) {
                    ends[r] += own[i][r][c] * moved[c];
                }
            }
            int which = i;
            double taken = stress(beam, ends, pushes.stream().filter(push -> push.beam == which).toList(), e);
            each[hit.ordinal()][beam.bar] = Math.max(each[hit.ordinal()][beam.bar], (float) taken);
            loads[beam.bar] = Math.max(loads[beam.bar], (float) taken);
            takes[i] = taken;
            worst = pushes.stream().anyMatch(push -> beams.get(push.beam).bar == beam.bar) ? worst : Math.max(worst, taken);
        }
        // (What bends because it's hit itself only lets that by. What bends somewhere else was holding the rest up.)
        double kept = 0.0;
        double give = 0.0;
        for (Push push : pushes) {
            double most = worst * REST;
            for (int i = 0; i < takes.length; i++) {
                most = beams.get(i).bar == beams.get(push.beam).bar ? Math.max(most, takes[i]) : most;
            }
            kept += push.cover / (1.0 + Math.pow(most / HOLDS, 2.6));
            give += gives(push, moved(beams.get(push.beam), load, number), e) / pushes.size();
        }
        double firm = 1.0 / (1.0 + Math.pow(give / 0.05, 1.4));
        return new double[] {kept * (0.55 + 0.45 * firm) * 1.06, covered * firm};
    }

    private static double[] moved(Beam beam, double[] all, int[] number) {
        double[] out = new double[12];
        for (int k = 0; k < 12; k++) {
            int at = number[k < 6 ? beam.a : beam.b];
            out[k] = at < 0 ? 0.0 : all[at + k % 6];
        }
        return out;
    }

    /** Which way a beam goes, and two ways across it. */
    private double[][] ways(Beam beam) {
        double[] a = nodes.get(beam.a);
        double[] b = nodes.get(beam.b);
        double long_ = distance(a, b);
        double[] on = {(b[0] - a[0]) / long_, (b[1] - a[1]) / long_, (b[2] - a[2]) / long_};
        double[] up = Math.abs(on[1]) < 0.9 ? new double[] {0, 1, 0} : new double[] {1, 0, 0};
        double[] side = cross(on, up);
        double size = Math.sqrt(dot(side, side));
        side = new double[] {side[0] / size, side[1] / size, side[2] / size};
        return new double[][] {on, side, cross(on, side)};
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    /** How hard it is to move a beam's two ends (three ways along and three round, each), as twelve by twelve. */
    private double[][] stiffness(Beam beam, double e) {
        double l = length(beam) * METER;
        double ea = e * area(beam.brace) / l;
        double ei = e * bends(beam.brace);
        double gj = e / 2.6 * 2.0 * bends(beam.brace) / l;
        double[][] k = new double[12][12];
        double a = 12 * ei / (l * l * l);
        double b = 6 * ei / (l * l);
        double c = 4 * ei / l;
        double d = 2 * ei / l;
        pair(k, 0, 6, ea);
        pair(k, 3, 9, gj);
        for (int axis = 1; axis <= 2; axis++) {
            // (Bent across one way it turns about the other: one's the other way round.)
            int round = axis == 1 ? 5 : 4;
            double sign = axis == 1 ? 1.0 : -1.0;
            pair(k, axis, axis + 6, a);
            k[axis][round] = k[round][axis] = k[axis][round + 6] = k[round + 6][axis] = sign * b;
            k[axis + 6][round] = k[round][axis + 6] = k[axis + 6][round + 6] = k[round + 6][axis + 6] = -sign * b;
            k[round][round] = k[round + 6][round + 6] = c;
            k[round][round + 6] = k[round + 6][round] = d;
        }
        double[][] ways = ways(beam);
        double[][] half = new double[12][12];
        double[][] out = new double[12][12];
        for (int r = 0; r < 12; r++) {
            for (int s = 0; s < 12; s++) {
                for (int i = 0; i < 3; i++) {
                    half[r][s] += k[r][s / 3 * 3 + i] * ways[i][s % 3];
                }
            }
        }
        for (int r = 0; r < 12; r++) {
            for (int s = 0; s < 12; s++) {
                for (int i = 0; i < 3; i++) {
                    out[r][s] += ways[i][r % 3] * half[r / 3 * 3 + i][s];
                }
            }
        }
        return out;
    }

    private static void pair(double[][] k, int a, int b, double much) {
        k[a][a] = k[b][b] = much;
        k[a][b] = k[b][a] = -much;
    }

    /** What a push part of the way along a beam comes to at its two ends. */
    private double[] shared(Beam beam, Push push) {
        double[] on = ways(beam)[0];
        double l = length(beam) * METER;
        double t = push.at;
        double along = dot(push.force, on);
        double[] turns = cross(on, push.force);
        double[] out = new double[12];
        for (int i = 0; i < 3; i++) {
            double ahead = along * on[i];
            double across = push.force[i] - ahead;
            out[i] = ahead * (1.0 - t) + across * (1.0 - 3.0 * t * t + 2.0 * t * t * t);
            out[i + 6] = ahead * t + across * (3.0 * t * t - 2.0 * t * t * t);
            out[i + 3] = turns[i] * l * t * (1.0 - t) * (1.0 - t);
            out[i + 9] = -turns[i] * l * t * t * (1.0 - t);
        }
        return out;
    }

    /** How near a beam comes to bending for good (or to bowing out, if it's squeezed), with {@code ends} on it. */
    private double stress(Beam beam, double[] ends, List<Push> pushes, double e) {
        double[] on = ways(beam)[0];
        double l = length(beam) * METER;
        double[] force = {ends[0], ends[1], ends[2]};
        double[] turn = {ends[3], ends[4], ends[5]};
        double squeezed = Math.max(dot(force, on), -(ends[6] * on[0] + ends[7] * on[1] + ends[8] * on[2]));
        double pulled = Math.max(Math.abs(dot(force, on)), Math.abs(ends[6] * on[0] + ends[7] * on[1] + ends[8] * on[2]));
        double twist = Math.abs(dot(turn, on));
        double most = Math.max(across(turn, on), across(new double[] {ends[9], ends[10], ends[11]}, on));
        for (Push push : pushes) {
            double x = push.at * l;
            double[] lever = cross(on, force);
            double[] there = new double[3];
            for (int i = 0; i < 3; i++) {
                there[i] = -turn[i] + x * lever[i];
            }
            for (Push other : pushes) {
                double[] more = cross(on, other.force);
                for (int i = 0; i < 3 && other.at * l < x; i++) {
                    there[i] += (x - other.at * l) * more[i];
                }
            }
            most = Math.max(most, across(there, on));
        }
        double r = design.wide(beam.brace) / 2000.0;
        double i = bends(beam.brace);
        double pull = pulled / area(beam.brace) + most * r / i;
        double shear = twist * r / (2.0 * i);
        double yields = Math.sqrt(pull * pull + 3.0 * shear * shear) / (holds() * 1.0E6);
        double bows = Math.max(0.0, squeezed) * Math.pow(0.7 * l, 2) / (Math.PI * Math.PI * e * i);
        return Math.max(yields, bows) * (1.0 - (design.is(Pick.GUSSETS) ? 0.1 : 0.0));
    }

    /** What the metal takes, in megapascals: it's drawn, and so harder than it'd be in a frame. */
    private double holds() {
        return switch (design.metal()) {
            case STEEL -> 330.0;
            case CHROMOLY -> 560.0;
            case ALLOY -> 215.0;
        };
    }

    private static double across(double[] turn, double[] on) {
        double along = dot(turn, on);
        return Math.sqrt(Math.max(0.0, dot(turn, turn) - along * along));
    }

    /** How far it gives where it's pushed, in meters. */
    private double gives(Push push, double[] moved, double e) {
        Beam beam = beams.get(push.beam);
        double[] on = ways(beam)[0];
        double l = length(beam) * METER;
        double t = push.at;
        double size = Math.sqrt(dot(push.force, push.force));
        double[] round = cross(new double[] {moved[3], moved[4], moved[5]}, on);
        double[] after = cross(new double[] {moved[9], moved[10], moved[11]}, on);
        double out = 0.0;
        for (int i = 0; i < 3; i++) {
            double at = moved[i] * (1.0 - 3.0 * t * t + 2.0 * t * t * t) + moved[i + 6] * (3.0 * t * t - 2.0 * t * t * t) + round[i] * l * t * (1.0 - t) * (1.0 - t) - after[i] * l * t * t * (1.0 - t);
            out += at * push.force[i] / size;
        }
        double along = dot(push.force, on);
        double across = Math.sqrt(Math.max(0.0, size * size - along * along));
        return Math.abs(out) + across * Math.pow(l * t * (1.0 - t), 3) / (3.0 * e * bends(beam.brace));
    }

    /** {@code k} as a triangle times itself the other way round, in place. False if it can't be: something's loose. */
    private static boolean factor(double[][] k) {
        for (int j = 0; j < k.length; j++) {
            double[] row = k[j];
            for (int i = 0; i <= j; i++) {
                double sum = row[i];
                double[] other = k[i];
                for (int m = 0; m < i; m++) {
                    sum -= row[m] * other[m];
                }
                if (i == j) {
                    if (sum <= 1.0E-6) {
                        return false;
                    }
                    row[j] = Math.sqrt(sum);
                } else {
                    row[i] = sum / other[i];
                }
            }
        }
        return true;
    }

    private static void back(double[][] k, double[] load) {
        for (int i = 0; i < load.length; i++) {
            for (int j = 0; j < i; j++) {
                load[i] -= k[i][j] * load[j];
            }
            load[i] /= k[i][i];
        }
        for (int i = load.length - 1; i >= 0; i--) {
            for (int j = i + 1; j < load.length; j++) {
                load[i] -= k[j][i] * load[j];
            }
            load[i] /= k[i][i];
        }
    }

    /** What color a bar that takes that much of what it could is drawn in: blue for next to nothing, to red for one that bends. */
    public static int color(float load) {
        float t = Mth.clamp(load / 1.6F, 0.0F, 1.0F);
        return Mth.hsvToRgb(0.62F * (1.0F - (float) Math.sqrt(t)), 0.85F, 0.95F);
    }
}
