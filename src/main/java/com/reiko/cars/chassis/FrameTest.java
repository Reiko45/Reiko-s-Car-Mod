package com.reiko.cars.chassis;

import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.FrameKind;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a frame of somebody's own is like, worked out from its tubes the way an engineer would: each is a beam, welded at its ends to the
 * ones it meets, and the whole lot's pushed and twisted to see how far it gives. Everything's in meters, newtons and kilograms.
 *
 * <p>A frame's the same on both sides, so only half of it has to be worked out: once for what pushes both sides the same way (what it
 * carries), and once for what pushes them opposite ways (one front wheel up on a curb, twisting it).
 */
public final class FrameTest {
    /** Meters to a pixel. */
    private static final double METER = 1.0 / 16.0;
    private static final double GRAVITY = 9.81;
    /** What it's tested with: how hard it's twisted, in newton meters, and how many times its own weight a bump throws at it. */
    private static final double TWIST = 3000.0;
    private static final double BUMP = 2.5;
    /** What's on it, in kilograms: an engine and gearbox, somebody in each seat, and the body all over it. */
    private static final double ENGINE = 320.0;
    private static final double SOMEBODY = 95.0;
    private static final double BODY = 420.0;
    /** And what isn't tube: its floor, its bulkheads and its brackets. */
    private static final double PANELS = 70.0;
    /** How much steel there is in one length of tubing, in kilograms. (Of anything else, there's as much to look at.) */
    private static final double LENGTH = 8.0;
    /** The same for a motorcycle: how hard its steering head's twisted against its back wheel, an engine, whoever's on it, the tank and the rest, and its steering head and plates. */
    private static final double BIKE_TWIST = 900.0;
    private static final double BIKE_ENGINE = 95.0;
    private static final double RIDER = 90.0;
    private static final double BIKE_BODY = 35.0;
    private static final double BIKE_PLATES = 3.0;
    /** How stiff one has to be to be as good as those anybody can buy, in newton meters to a degree: against a car's. */
    private static final double BIKE_STIFF = 0.4;
    /** And for a big rig or a bus: how hard it's twisted, its engine and gearbox, its body, what a trailer puts on its back, its floors, and how much steel there is in a length of its tubing. */
    private static final double HEAVY_TWIST = 9000.0;
    private static final double HEAVY_ENGINE = 1350.0;
    private static final double HEAVY_BODY = 2300.0;
    private static final double HEAVY_PIN = 4600.0;
    private static final double HEAVY_PANELS = 260.0;
    private static final double HEAVY_LENGTH = 26.0;
    private static final double HEAVY_STIFF = 3.0;
    /** Two of a mount's legs have to be this far apart on the frame to be any use, in pixels. */
    private static final float SPREAD = 2.6F;

    /** What's wrong with it. It can't be made if it's {@code bad}. {@code where} is the mount, joint or tube that's wrong, or -1. */
    public record Fault(What what, Component text, int where) {
        public enum What {
            EMPTY, LOOSE, MOUNT, SOMEBODY, ENGINE, WHEEL, TANK, FORK, WEAK, FLOPPY;

            public boolean isBad() {
                return ordinal() < WEAK.ordinal();
            }
        }

        public boolean isBad() {
            return what.isBad();
        }
    }

    /** A leg from a mount to a tube: from there, to there. On the car's right. */
    public record Leg(int mount, float[] from, float[] to) {
    }

    /** One end of a bit of tube: which node, and whether it's on the car's left ({@code side} -1). */
    private record End(int node, int side) {
    }

    /** A bit of tube to work out; {@code share} is a half for one that's its own other side. {@code tube} is which it's a bit of, or -1 for a leg. */
    private record Beam(End a, End b, Gauge gauge, Metal metal, double share, int tube) {
    }

    public final FrameDesign design;
    public final FrameKind kind;
    public final List<Mount> mounts;
    public final List<Leg> legs = new ArrayList<>();
    public final List<Fault> faults = new ArrayList<>();
    /** What it weighs, in kilograms, and how much tube's in it, in meters. */
    public final double mass;
    public final double length;
    /** How many lengths of tubing it takes. */
    public final int tubing;
    /** How hard it is to twist, in newton meters to a degree. */
    public final double stiffness;
    /** How far it sags with everything on it, in millimeters. */
    public final double sag;
    /** How much harder than a bad bump it'd take to bend it for good: under 1, that'll do it. */
    public final double strength;
    /** How well there's something round whoever's in front: 0 not at all, to 1. */
    public final double guard;
    /** For each tube, how near it comes to bending for good on that bump: 1 and it does. */
    public final float[] loads;
    /** How far each joint goes, in pixels, when it's twisted and when it's loaded: x, y, z of each, on the right. (On the left, twisted, it goes the other way.) */
    public final float[] twisted;
    public final float[] loaded;

    // ---- working it out ----
    private final List<double[]> nodes = new ArrayList<>();
    private final List<Beam> beams = new ArrayList<>();
    /** Where along each tube there's a node: {how far, node, side}. */
    private final List<List<double[]>> along = new ArrayList<>();
    private final int[] mountNodes;

    /** How a motorcycle stands, or null for a car's. */
    @Nullable
    private final BikeStance stance;
    /** Whether it's a big rig's or a bus's. */
    private final boolean heavy;
    /** On a motorcycle: the node that's its front axle, and its back one. */
    private int frontNode = -1;
    private int rearNode = -1;

    public static FrameTest of(FrameKind kind) {
        return new FrameTest(kind);
    }

    private FrameTest(FrameKind kind) {
        this.kind = kind;
        this.design = kind.form.design();
        this.stance = kind.bikeShell == null ? null : kind.bikeShell.stance;
        this.heavy = design.isHeavy();
        this.mounts = Mount.of(kind);
        this.mountNodes = new int[mounts.size()];
        this.loads = new float[design.tubes.size()];
        this.twisted = new float[design.joints.size() * 3];
        this.loaded = new float[design.joints.size() * 3];
        double tube = 0.0;
        double metal = 0.0;
        for (Tube each : design.tubes) {
            double long_ = distance(at(each.a(), 1), at(each.b(), each.across() ? -1 : 1)) * METER * (isOneOff(each) ? 1.0 : 2.0);
            tube += long_;
            metal += long_ * area(each.gauge());
        }
        this.length = tube;
        this.tubing = (int) Math.ceil(metal * Metal.STEEL.heavy / (heavy ? HEAVY_LENGTH : LENGTH) - 1.0E-6);
        double weight = (heavy ? HEAVY_PANELS : stance == null ? PANELS : BIKE_PLATES) + metal * design.metal.heavy;
        for (Joint joint : design.joints) {
            nodes.add(new double[] {joint.px(), joint.py(), joint.pz() + kind.origin});
        }
        attach();
        boolean whole = check();
        double[] results = {0.0, 0.0, 0.0};
        if (whole) {
            split();
            if (stance != null) {
                wheels();
            }
            results = solve();
        }
        for (Leg leg : legs) {
            weight += 2.0 * distance(leg.from, leg.to) * METER * area(Gauge.STANDARD) * design.metal.heavy;
        }
        this.mass = weight;
        this.stiffness = results[0];
        this.sag = results[1];
        this.strength = results[2];
        this.guard = guards();
        if (whole && strength < 1.0) {
            faults.add(new Fault(Fault.What.WEAK, Component.translatable("chassis.reikocars.fault.weak"), worst()));
        }
        if (whole && stiffness < 1500.0 * scale()) {
            faults.add(new Fault(Fault.What.FLOPPY, Component.translatable("chassis.reikocars.fault.floppy"), -1));
        }
    }

    /** Whether it could be made and driven. */
    public boolean isSound() {
        return faults.stream().noneMatch(Fault::isBad);
    }

    /** What it'd fetch, in dollars, welded up. */
    public double value() {
        return (heavy ? 90.0 : stance == null ? 26.0 : 14.0) + tubing * switch (design.metal) {
            case STEEL -> 3.4;
            case CHROMOLY -> 6.0;
            case ALLOY -> 5.0;
        };
    }

    /** What there is to say about it: what it weighs and is made of, how stiff it is with joints {@code welded} that well, and how safe. */
    public List<Component> lines(double welded) {
        List<Component> out = new ArrayList<>();
        out.add(Component.translatable("chassis.reikocars.line.tube", String.format(java.util.Locale.ROOT, "%.0f", length), design.metal.displayName(), String.format(java.util.Locale.ROOT, "%.0f", mass)));
        out.add(Component.translatable("chassis.reikocars.line.stiff", String.format(java.util.Locale.ROOT, "%,d", Math.round(stiffness * (0.6 + 0.4 * welded) / 50.0) * 50), stiffWord(stiffness / scale())));
        out.add(stance == null ? Component.translatable("chassis.reikocars.line.guard", guardWord(guard)) : trailLine());
        return out;
    }

    /** How stiff one like this has to be, against a car's. */
    public double scale() {
        return heavy ? HEAVY_STIFF : stance == null ? 1.0 : BIKE_STIFF;
    }

    /** How a motorcycle steers: quick, or steady. */
    public Component trailLine() {
        return stance == null ? Component.empty() : Component.translatable("chassis.reikocars.line.trail", Math.round(stance.trail() * 100.0F / 16.0F), Math.round(stance.rake),
                Component.translatable("chassis.reikocars.steers." + steers(stance)));
    }

    /** In a word: "twitchy", "quick", "even", "steady" or "lazy". */
    public static String steers(BikeStance stance) {
        float trail = stance.trail();
        return trail < 0.7F ? "twitchy" : trail < 1.4F ? "quick" : trail < 2.2F ? "even" : trail < 3.6F ? "steady" : "lazy";
    }

    /** "Stiff", for so many newton meters to a degree. */
    public static Component stiffWord(double stiffness) {
        return Component.translatable("chassis.reikocars.stiff." + (stiffness < 1500.0 ? "floppy" : stiffness < 3000.0 ? "soft" : stiffness < 6000.0 ? "fair" : stiffness < 12000.0 ? "stiff" : "very_stiff"));
    }

    public static Component guardWord(double guard) {
        return Component.translatable("chassis.reikocars.guard." + (guard < 0.12 ? "none" : guard < 0.4 ? "some" : guard < 0.75 ? "good" : "full"));
    }

    /** What it does for how a car turns, its joints {@code welded} that well (0 to 1): 1 for as stiff as the frames anybody can buy. */
    public double handling(double welded) {
        return Mth.clamp(1.0 + 0.045 * Math.log(Math.max(200.0, stiffness / scale()) * (0.6 + 0.4 * welded) / 4500.0) / Math.log(2.0), 0.84, 1.1);
    }

    /** The share of a crash it keeps off whoever's inside; less than nothing if it isn't strong enough to. */
    public double saves(double welded) {
        double holds = Math.min(1.0, strength * (0.5 + 0.5 * welded));
        return 0.3 * guard * holds - 0.2 * (1.0 - holds);
    }

    private int worst() {
        int out = -1;
        for (int i = 0; i < loads.length; i++) {
            out = out < 0 || loads[i] > loads[out] ? i : out;
        }
        return out;
    }

    /** Joint {@code joint} on the car, on its right or its left ({@code side} -1), in its pixels. */
    public float[] at(int joint, int side) {
        Joint is = design.joints.get(joint);
        return new float[] {is.px() * side, is.py(), is.pz() + kind.origin};
    }

    /** Whether there's only one of it: it's across the car from a joint to the same one on the other side, or all in the middle. */
    public boolean isOneOff(Tube tube) {
        return tube.across() ? tube.a() == tube.b() : design.joints.get(tube.a()).isMiddle() && design.joints.get(tube.b()).isMiddle();
    }

    private static double distance(float[] a, float[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    // ---------------------------------------------------------------- what holds up what

    /** How far along the line from {@code a} to {@code b} is nearest to {@code p}, 0 to 1. */
    static float nearest(float[] a, float[] b, float[] p) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float dz = b[2] - a[2];
        float all = dx * dx + dy * dy + dz * dz;
        return all < 1.0E-6F ? 0.0F : Math.clamp(((p[0] - a[0]) * dx + (p[1] - a[1]) * dy + (p[2] - a[2]) * dz) / all, 0.0F, 1.0F);
    }

    static float[] between(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    /** Runs legs from each mount to the tubes near it. */
    private void attach() {
        for (int i = 0; i < design.tubes.size(); i++) {
            along.add(new ArrayList<>());
        }
        for (int m = 0; m < mounts.size(); m++) {
            Mount mount = mounts.get(m);
            float[] from = {mount.x(), mount.y(), mount.z()};
            record Spot(int tube, float t, boolean other, float[] at, double far) {
            }
            List<Spot> spots = new ArrayList<>();
            for (int i = 0; i < design.tubes.size(); i++) {
                Tube tube = design.tubes.get(i);
                for (int side = 1; side >= (tube.across() ? -1 : 1); side -= 2) { // (what crosses over is near the right side on its way both there and back)
                    float[] a = at(tube.a(), side);
                    float[] b = at(tube.b(), tube.across() ? -side : side);
                    float t = nearest(a, b, from);
                    // (Near enough to a joint, it's on that.)
                    double all = distance(a, b);
                    t = t * all < 1.0 ? 0.0F : (1.0F - t) * all < 1.0 ? 1.0F : t;
                    float[] at = between(a, b, t);
                    double far = distance(at, from);
                    if (far <= mount.what().reach && at[0] > -0.01F) {
                        spots.add(new Spot(i, t, side < 0, at, far));
                    }
                }
            }
            spots.sort(Comparator.comparingDouble(Spot::far));
            List<Spot> used = new ArrayList<>();
            for (Spot spot : spots) {
                if (used.size() < 3 && used.stream().allMatch(other -> distance(other.at, spot.at) > SPREAD)) {
                    used.add(spot);
                }
            }
            if (used.isEmpty()) {
                mountNodes[m] = -1;
                if (mount.what().needed) {
                    faults.add(new Fault(Fault.What.MOUNT, Component.translatable("chassis.reikocars.fault.mount", mount.what().displayName()), m));
                }
                continue;
            }
            mountNodes[m] = nodes.size();
            nodes.add(new double[] {from[0], from[1] + (used.getFirst().far < 0.1 ? 0.12 : 0.0), from[2]}); // (right on a tube, it's on top of that)
            for (Spot spot : used) {
                Tube tube = design.tubes.get(spot.tube);
                int node = spot.t <= 0.0F ? tube.a() : spot.t >= 1.0F ? tube.b() : -1;
                if (node < 0) { // (or where something else is held up already)
                    for (double[] stop : along.get(spot.tube)) {
                        double[] there = nodes.get((int) stop[1]);
                        if (Math.hypot(Math.hypot(there[0] - spot.at[0], there[1] - spot.at[1]), there[2] - spot.at[2]) < 0.8 && stop[2] > 0.0 == !spot.other) {
                            node = (int) stop[1];
                        }
                    }
                }
                if (node < 0) {
                    node = nodes.size();
                    nodes.add(new double[] {spot.at[0], spot.at[1], spot.at[2]});
                    along.get(spot.tube).add(new double[] {spot.t, node, spot.other ? -1 : 1});
                    if (tube.across() && tube.a() == tube.b()) { // (and at the same place at its other end)
                        along.get(spot.tube).add(new double[] {1.0 - spot.t, node, spot.other ? 1 : -1});
                    }
                }
                if (spot.far > 0.05) {
                    legs.add(new Leg(m, from, spot.at));
                }
                if (mount.what().needed) {
                    // (In the middle, there's one leg and not two.)
                    boolean middle = Math.abs(from[0]) < 1.0E-4F && Math.abs(nodes.get(node)[0]) < 1.0E-4;
                    beams.add(new Beam(new End(mountNodes[m], 1), new End(node, 1), Gauge.HEAVY, Metal.STEEL, middle ? 0.5 : 1.0, -1));
                }
            }
        }
    }

    /** What's wrong with it that has nothing to do with how strong it is. False if there's no working that out. */
    private boolean check() {
        if (design.tubes.isEmpty()) {
            faults.clear();
            faults.add(new Fault(Fault.What.EMPTY, Component.translatable("chassis.reikocars.fault.empty"), -1));
            return false;
        }
        // All of it in one piece, left side and right: joint j's on the right, and j + n on the left.
        int n = design.joints.size();
        int[] part = new int[n * 2];
        for (int i = 0; i < part.length; i++) {
            part[i] = i < n || !design.joints.get(i - n).isMiddle() ? i : i - n;
        }
        boolean[] used = new boolean[n];
        boolean more = true;
        while (more) {
            more = false;
            for (Tube tube : design.tubes) {
                used[tube.a()] = used[tube.b()] = true;
                for (int side = 0; side < 2; side++) {
                    int a = tube.a() + side * n;
                    int b = tube.b() + (tube.across() ? 1 - side : side) * n;
                    int least = Math.min(root(part, a), root(part, b));
                    if (root(part, a) != least || root(part, b) != least) {
                        part[root(part, a)] = least;
                        part[root(part, b)] = least;
                        more = true;
                    }
                }
            }
        }
        int first = root(part, design.tubes.getFirst().a());
        boolean whole = true;
        for (int i = 0; i < n * 2 && whole; i++) {
            if (used[i % n] && root(part, i) != first) {
                faults.add(new Fault(Fault.What.LOOSE, Component.translatable(i >= n && root(part, i - n) == first ? "chassis.reikocars.fault.halves" : "chassis.reikocars.fault.loose"), i % n));
                whole = false;
            }
        }
        for (int i = 0; i < design.tubes.size(); i++) {
            Tube tube = design.tubes.get(i);
            for (int side = 1; side >= -1; side -= 2) {
                float[] a = at(tube.a(), side);
                float[] b = at(tube.b(), tube.across() ? -side : side);
                Fault fault = inTheWay(a, b, design.half(tube.gauge()), i);
                if (fault != null && faults.stream().noneMatch(other -> other.what == fault.what && other.where == fault.where)) {
                    faults.add(fault);
                }
            }
        }
        return whole && faults.stream().noneMatch(fault -> fault.what == Fault.What.MOUNT);
    }

    private static int root(int[] part, int i) {
        while (part[i] != i) {
            i = part[i];
        }
        return i;
    }

    /** Whether there's nothing in the way of a tube {@code half} thick each way from {@code a} to {@code b}. */
    public boolean isClear(float[] a, float[] b, float half) {
        return inTheWay(a, b, half, 0) == null;
    }

    /** What a tube from {@code a} to {@code b} would go through, or null. */
    @Nullable
    private Fault inTheWay(float[] a, float[] b, float half, int tube) {
        if (stance != null) {
            return inTheWayOfBike(a, b, half, tube);
        }
        for (float[] hips : kind.seats) {
            // (Whoever's sat there, from their hips to the top of their head; and their legs, as far as the pedals or the seat in front.)
            if (crosses(a, b, hips[0] - 2.6F, hips[1] + 0.6F, hips[2] - 2.0F, hips[0] + 2.6F, Math.min(kind.roof - 2.2F, hips[1] + 18.0F), hips[2] + 2.0F, half)
                    || crosses(a, b, hips[0] - 2.4F, hips[1] - 0.6F, Math.min(hips[2] - 1.0F, Math.max(kind.cowl, hips[2] - 7.0F)), hips[0] + 2.4F, hips[1] + 2.4F, hips[2], half)) {
                return new Fault(Fault.What.SOMEBODY, Component.translatable("chassis.reikocars.fault.somebody"), tube);
            }
        }
        if (blocks(a, b, half, 2.9F, 5.6F, 2.8F)) {
            return new Fault(Fault.What.ENGINE, Component.translatable("chassis.reikocars.fault.engine"), tube);
        }
        if (heavy) {
            return byWheel(a, b, half) ? new Fault(Fault.What.WHEEL, Component.translatable("chassis.reikocars.fault.wheel"), tube) : null;
        }
        for (int end = 0; end < 2; end++) {
            float r = end == 0 ? kind.frontWheel : kind.rearWheel;
            float z = end == 0 ? kind.frontAxle : kind.rearAxle;
            float x = end == 0 ? kind.track : kind.rearTrack;
            for (int side = -1; side <= 1; side += 2) {
                float in = side * (x - 1.9F);
                float out = side * (x + 2.2F);
                if (crosses(a, b, Math.min(in, out), kind.radius - r, z - r * 0.94F, Math.max(in, out), kind.radius + r * 0.9F, z + r * 0.94F, half * 0.5F)) {
                    return new Fault(Fault.What.WHEEL, Component.translatable("chassis.reikocars.fault.wheel"), tube);
                }
            }
        }
        return null;
    }

    /** Whether a tube goes through one of a big rig's or a bus's wheels: it may have two each side at the back, and more axles than one. */
    private boolean byWheel(float[] a, float[] b, float half) {
        for (String name : new String[] {"tire_fl", "tire_rl"}) {
            List<FrameKind.Place> tires = kind.places(name);
            float r = name.equals("tire_fl") ? kind.frontWheel : kind.rearWheel;
            for (FrameKind.Place tire : tires) {
                float x = Math.abs(tire.x());
                for (int side = -1; side <= 1; side += 2) {
                    float in = side * (x - 1.9F);
                    float out = side * (x + 2.2F);
                    if (crosses(a, b, Math.min(in, out), kind.radius - r, tire.z() - r * 0.94F, Math.max(in, out), kind.radius + r * 0.9F, tire.z() + r * 0.94F, half * 0.5F)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** The same on a motorcycle: whoever's on it, its engine and gearbox, its wheels wherever they go, its tank, and its fork when that's turned. */
    @Nullable
    private Fault inTheWayOfBike(float[] a, float[] b, float half, int tube) {
        for (float[] hips : kind.seats) {
            if (crosses(a, b, -2.2F, hips[1] - 0.7F, hips[2] - 2.0F, 2.2F, hips[1] + 15.0F, hips[2] + 2.0F, half * 0.6F)) {
                return new Fault(Fault.What.SOMEBODY, Component.translatable("chassis.reikocars.fault.rider"), tube);
            }
        }
        if (blocks(a, b, half, 2.12F, 6.4F, 1.9F) || crosses(a, b, -1.6F, stance.gy + 0.9F, stance.gz, 1.6F, stance.gy + 4.0F, stance.gz + 3.0F, half * 0.6F)) {
            return new Fault(Fault.What.ENGINE, Component.translatable("chassis.reikocars.fault.engine"), tube);
        }
        // The rest are round, or lean: those go by points along it.
        float r = stance.rear.radius() + half * 0.7F;
        float wide = stance.rear.width() / 2.0F + half * 0.7F;
        float ahead = stance.front.radius() + 0.3F + half * 0.7F;
        double lean = Math.atan2(stance.spineY - stance.backY, stance.spineZ - stance.backZ);
        int n = Math.max(8, (int) (distance(a, b) * 2.0));
        for (int i = 0; i <= n; i++) {
            float[] at = between(a, b, i / (float) n);
            float x = Math.abs(at[0]);
            // (On springs, the back wheel comes up.)
            float up = stance.hard ? 0.0F : Math.clamp(at[1] - stance.rear.radius(), 0.0F, 1.2F);
            if (x < wide && Math.hypot(at[1] - stance.rear.radius() - up, at[2] - stance.rearAxle) < r) {
                return new Fault(Fault.What.WHEEL, Component.translatable("chassis.reikocars.fault.wheel"), tube);
            }
            if (x < 2.6F && at[2] > stance.frontAxle && Math.hypot(at[1] - stance.front.radius(), at[2] - stance.frontAxle) < ahead) {
                return new Fault(Fault.What.WHEEL, Component.translatable("chassis.reikocars.fault.wheel"), tube);
            }
            float[] fork = stance.offFork(at[1], at[2]);
            if (fork[1] < BikeStance.OFF - 0.6F - half * 0.5F && x < 4.8F && fork[0] > -1.0F) {
                return new Fault(Fault.What.FORK, Component.translatable("chassis.reikocars.fault.fork"), tube);
            }
            double y = at[1] - stance.backY;
            double z = at[2] - stance.backZ;
            double along = z * Math.cos(lean) + y * Math.sin(lean);
            double over = y * Math.cos(lean) - z * Math.sin(lean);
            if (x < 2.2F && along > 1.4 && along < stance.tank() && over - half * 0.6 > 0.9 && over < 5.0) {
                return new Fault(Fault.What.TANK, Component.translatable("chassis.reikocars.fault.tank"), tube);
            }
        }
        return null;
    }

    /** Whether a tube goes through the space of an engine that's {@code side} wide each way, {@code top} high and {@code long_} each way. */
    private boolean blocks(float[] a, float[] b, float half, float side, float top, float long_) {
        FrameKind.Place at = kind.places("engine").getFirst();
        // (A motorcycle's is all ahead of where it's bolted on, up against the gearbox.)
        float middle = stance == null ? at.z() : at.z() - long_;
        return crosses(a, b, -side, at.y() + 0.9F, middle - long_, side, at.y() + top, middle + long_, half * 0.6F);
    }

    /** Whether any tube would go through that engine. */
    public boolean blocks(FrameKind.EngineSize engine) {
        for (Tube tube : design.tubes) {
            if (blocks(at(tube.a(), 1), at(tube.b(), tube.across() ? -1 : 1), design.half(tube.gauge()), engine)) {
                return true;
            }
        }
        return false;
    }

    boolean blocks(float[] a, float[] b, float half, FrameKind.EngineSize engine) {
        return blocks(a, b, half, engine.side() * 0.88F, engine.top() * 0.94F, engine.half() * 0.94F);
    }

    /** Whether the line from {@code a} to {@code b}, {@code round} thick each way, goes through a box. */
    static boolean crosses(float[] a, float[] b, float x0, float y0, float z0, float x1, float y1, float z1, float round) {
        float from = 0.0F;
        float to = 1.0F;
        float[] low = {x0, y0, z0};
        float[] high = {x1, y1, z1};
        for (int axis = 0; axis < 3; axis++) {
            float d = b[axis] - a[axis];
            float l = low[axis] - round - a[axis];
            float h = high[axis] + round - a[axis];
            if (Math.abs(d) < 1.0E-5F) {
                if (l > 0.0F || h < 0.0F) {
                    return false;
                }
                continue;
            }
            from = Math.max(from, Math.min(l / d, h / d));
            to = Math.min(to, Math.max(l / d, h / d));
        }
        return from < to;
    }

    /** How much of what's round whoever's in front has a tube near it: over their heads, beside them, ahead and behind. */
    private double guards() {
        float[] hips = kind.seats.stream().filter(seat -> seat[0] > 0.0F).min(Comparator.comparingDouble(seat -> seat[2])).orElse(null);
        if (hips == null) {
            return 0.0;
        }
        float top = kind.roof - 1.6F;
        float out = kind.width - 2.2F;
        float in = kind.width * 0.66F;
        // {x, y, z, how much it counts for}
        float[][] spots = {{in, top, hips[2] - 6.0F, 1.4F}, {in, top, hips[2] + 1.0F, 1.6F}, {in, top, hips[2] + 5.0F, 1.6F}, {0.0F, top, hips[2] + 4.0F, 1.0F}, {0.0F, top, hips[2] - 6.0F, 0.8F},
            {out, (kind.floor + kind.belt) / 2.0F, hips[2] - 6.0F, 1.0F}, {out, (kind.floor + kind.belt) / 2.0F, hips[2], 1.2F}, {out, kind.belt, hips[2] + 5.0F, 1.0F},
            {in, (kind.belt + kind.roof) / 2.0F, hips[2] + 6.0F, 1.0F}, {out * 0.8F, kind.belt - 1.0F, kind.cowl + 1.0F, 0.8F}, {(in + out) / 2.0F, (kind.belt + kind.roof) / 2.0F, hips[2] - 10.0F, 0.8F}};
        double sum = 0.0;
        double all = 0.0;
        for (float[] spot : spots) {
            double best = 0.0;
            for (Tube tube : design.tubes) {
                for (int side = 1; side >= -1; side -= 2) {
                    float[] a = at(tube.a(), side);
                    float[] b = at(tube.b(), tube.across() ? -side : side);
                    double far = distance(between(a, b, nearest(a, b, spot)), spot);
                    double tough = switch (tube.gauge()) {
                        case THIN -> 0.5;
                        case STANDARD -> 0.85;
                        default -> 1.0;
                    } * (design.metal == Metal.ALLOY ? 0.8 : design.metal == Metal.CHROMOLY ? 1.1 : 1.0);
                    best = Math.max(best, tough * Mth.clamp((5.4 - far) / 2.4, 0.0, 1.0));
                }
            }
            sum += Math.min(1.0, best) * spot[3];
            all += spot[3];
        }
        return sum / all;
    }

    // ---------------------------------------------------------------- how much it gives

    /** Cuts every tube up where something's bolted to it. */
    private void split() {
        for (int i = 0; i < design.tubes.size(); i++) {
            Tube tube = design.tubes.get(i);
            List<double[]> stops = new ArrayList<>(along.get(i));
            stops.sort(Comparator.comparingDouble(stop -> stop[0]));
            End last = new End(tube.a(), 1);
            double share = isOneOff(tube) ? 0.5 : 1.0;
            for (double[] stop : stops) {
                End next = new End((int) stop[1], (int) stop[2]);
                beams.add(new Beam(last, next, tube.gauge(), design.metal, share, i));
                last = next;
            }
            beams.add(new Beam(last, new End(tube.b(), tube.across() ? -1 : 1), tube.gauge(), design.metal, share, i));
        }
    }

    /** What a motorcycle stands on: its front wheel at the end of a fork, and its back one bolted to the frame, or at the end of a swingarm. */
    private void wheels() {
        int low = node(Mount.What.HEAD_LOW);
        frontNode = nodes.size();
        nodes.add(new double[] {0.0, stance.front.radius(), stance.frontAxle});
        beams.add(new Beam(new End(low, 1), new End(node(Mount.What.HEAD_TOP), 1), Gauge.BOX, Metal.STEEL, 4.0, -1));
        beams.add(new Beam(new End(frontNode, 1), new End(low, 1), Gauge.BOX, Metal.STEEL, 4.0, -1));
        if (stance.hard) {
            rearNode = node(Mount.What.AXLE);
            return;
        }
        float x = stance.rear.width() / 2.0F + 0.95F;
        rearNode = nodes.size();
        nodes.add(new double[] {x, stance.rear.radius(), stance.rearAxle});
        int foot = nodes.size();
        nodes.add(new double[] {x, stance.rear.radius() + 0.6, stance.rearAxle - 1.4});
        beams.add(new Beam(new End(node(Mount.What.PIVOT), 1), new End(foot, 1), Gauge.BOX, Metal.STEEL, 2.0, -1));
        beams.add(new Beam(new End(foot, 1), new End(rearNode, 1), Gauge.BOX, Metal.STEEL, 2.0, -1));
        beams.add(new Beam(new End(rearNode, 1), new End(rearNode, -1), Gauge.BOX, Metal.STEEL, 0.5, -1));
        beams.add(new Beam(new End(foot, 1), new End(node(Mount.What.SHOCK), 1), Gauge.STANDARD, Metal.STEEL, 1.0, -1));
    }

    private int node(Mount.What what) {
        for (int m = 0; m < mounts.size(); m++) {
            if (mounts.get(m).what() == what) {
                return mountNodes[m];
            }
        }
        throw new IllegalStateException("No " + what);
    }

    /** How thick a tube's wall is, against a car's: a motorcycle's is lighter stuff. */
    private double walls() {
        return stance == null ? design.stout() : 0.7;
    }

    /** How thick one is, in meters. */
    private double across(Gauge gauge) {
        return gauge.across * design.stout() / 1000.0;
    }

    double area(Gauge gauge) {
        double D = across(gauge);
        double d = D - 2.0 * gauge.wall * walls() / 1000.0;
        return gauge.isSquare() ? D * D - d * d : Math.PI / 4.0 * (D * D - d * d);
    }

    private double bends(Gauge gauge) {
        double D = across(gauge);
        double d = D - 2.0 * gauge.wall * walls() / 1000.0;
        return gauge.isSquare() ? (D * D * D * D - d * d * d * d) / 12.0 : Math.PI / 64.0 * (D * D * D * D - d * d * d * d);
    }

    private double twists(Gauge gauge) {
        double D = across(gauge);
        double t = gauge.wall * walls() / 1000.0;
        return gauge.isSquare() ? t * (D - t) * (D - t) * (D - t) : 2.0 * bends(gauge);
    }

    private double[] place(End end) {
        double[] at = nodes.get(end.node);
        return new double[] {at[0] * end.side * METER, at[1] * METER, at[2] * METER};
    }

    /** A beam's own stiffness, turned to face the way it does: 12 by 12. */
    private double[][] stiffness(Beam beam) {
        double[][] turn = turn(beam);
        double[][] own = own(beam, length(beam));
        double[][] out = new double[12][12];
        double[][] half = new double[12][12];
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 12; j++) {
                double sum = 0.0;
                for (int k = 0; k < 3; k++) {
                    sum += own[i][j / 3 * 3 + k] * turn[k][j % 3];
                }
                half[i][j] = sum;
            }
        }
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 12; j++) {
                double sum = 0.0;
                for (int k = 0; k < 3; k++) {
                    sum += turn[k][i % 3] * half[i / 3 * 3 + k][j];
                }
                out[i][j] = sum;
            }
        }
        return out;
    }

    private double length(Beam beam) {
        double[] a = place(beam.a);
        double[] b = place(beam.b);
        return Math.max(0.004, Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])));
    }

    /** The beam's own axes, along it first: three rows. */
    private double[][] turn(Beam beam) {
        double[] a = place(beam.a);
        double[] b = place(beam.b);
        double l = length(beam);
        double[] x = {(b[0] - a[0]) / l, (b[1] - a[1]) / l, (b[2] - a[2]) / l};
        double[] up = Math.abs(x[1]) > 0.9 ? new double[] {1.0, 0.0, 0.0} : new double[] {0.0, 1.0, 0.0};
        double[] y = cross(up, x);
        double long_ = Math.sqrt(y[0] * y[0] + y[1] * y[1] + y[2] * y[2]);
        y = new double[] {y[0] / long_, y[1] / long_, y[2] / long_};
        return new double[][] {x, y, cross(x, y)};
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private double[][] own(Beam beam, double l) {
        double e = beam.metal.stiff * 1.0E9;
        double g = e / 2.6;
        double axial = e * area(beam.gauge) / l;
        double torsion = g * twists(beam.gauge) / l;
        double i = e * bends(beam.gauge);
        double k3 = 12.0 * i / (l * l * l);
        double k2 = 6.0 * i / (l * l);
        double k1 = 4.0 * i / l;
        double[][] k = new double[12][12];
        put(k, 0, 6, axial);
        put(k, 3, 9, torsion);
        // Bent sideways one way (y, and turning about z), and the other (z, about y).
        int[][] ways = {{1, 5, 1}, {2, 4, -1}};
        for (int[] way : ways) {
            int u = way[0];
            int r = way[1];
            double s = way[2];
            k[u][u] = k[u + 6][u + 6] = k3;
            k[u][u + 6] = k[u + 6][u] = -k3;
            k[u][r] = k[r][u] = k[u][r + 6] = k[r + 6][u] = s * k2;
            k[u + 6][r] = k[r][u + 6] = k[u + 6][r + 6] = k[r + 6][u + 6] = -s * k2;
            k[r][r] = k[r + 6][r + 6] = k1;
            k[r][r + 6] = k[r + 6][r] = k1 / 2.0;
        }
        return k;
    }

    private static void put(double[][] k, int a, int b, double value) {
        k[a][a] = k[b][b] = value;
        k[a][b] = k[b][a] = -value;
    }

    /** What the same movement on the car's other side is of each of a node's six: seen in a mirror. */
    private static final double[] MIRROR = {-1.0, 1.0, 1.0, 1.0, -1.0, -1.0};

    /** How each of an end's six goes with its node's, when both sides do the same ({@code same} 1) or the opposite (-1). */
    private static double sign(End end, int of, int same) {
        return end.side > 0 ? 1.0 : MIRROR[of] * same;
    }

    /** {how hard to twist, how far it sags, how strong it is}. */
    private double[] solve() {
        int n = nodes.size() * 6;
        // What it carries: half of each, the other half's on the other side.
        double[] weight = new double[n];
        double share = (heavy ? HEAVY_BODY : stance == null ? BODY : BIKE_BODY) / 2.0 / design.joints.size();
        for (int i = 0; i < design.joints.size(); i++) {
            weight[i * 6 + 1] -= share * GRAVITY;
        }
        for (Beam beam : beams) {
            double own = length(beam) * area(beam.gauge) * beam.metal.heavy * beam.share * GRAVITY / 2.0;
            weight[beam.a.node * 6 + 1] -= own;
            weight[beam.b.node * 6 + 1] -= own;
        }
        double[] twist = new double[n];
        double arm = 0.0;
        List<Integer> held = new ArrayList<>();
        List<Integer> heldTwisted = new ArrayList<>();
        for (int m = 0; m < mounts.size(); m++) {
            Mount mount = mounts.get(m);
            int at = mountNodes[m] * 6 + 1;
            switch (mount.what()) {
                case FRONT_SPRING -> {
                    arm = mount.x() * METER;
                    twist[at] = (heavy ? HEAVY_TWIST : TWIST) / (2.0 * arm);
                    held.add(at);
                }
                case REAR_SPRING -> {
                    held.add(at);
                    heldTwisted.add(at);
                }
                case ENGINE -> weight[at] -= (heavy ? HEAVY_ENGINE : ENGINE) / 2.0 * GRAVITY;
                case FIFTH_WHEEL -> weight[at] -= HEAVY_PIN / 2.0 * GRAVITY;
                case SEAT -> weight[at] -= SOMEBODY * GRAVITY;
                case ENGINE_FRONT, ENGINE_BACK -> weight[at] -= BIKE_ENGINE / 4.0 * GRAVITY;
                case SADDLE_FRONT, SADDLE_BACK -> weight[at] -= RIDER * kind.seats.size() / 4.0 * GRAVITY;
                default -> {
                }
            }
        }
        if (stance != null) {
            held.add(frontNode * 6 + 1);
            held.add(rearNode * 6 + 1);
            heldTwisted.addAll(List.of(rearNode * 6, rearNode * 6 + 1, rearNode * 6 + 2));
            twist[frontNode * 6 + 5] = BIKE_TWIST / 2.0;
        }
        double[] same = solve(1, weight, held);
        double[] opposite = solve(-1, twist, heldTwisted);
        double most = 0.0;
        int front = -1;
        for (int m = 0; m < mounts.size(); m++) {
            front = mounts.get(m).what() == Mount.What.FRONT_SPRING ? mountNodes[m] : front;
        }
        for (int i = 0; i < design.joints.size(); i++) {
            for (int k = 0; k < 3; k++) {
                loaded[i * 3 + k] = (float) (same[i * 6 + k] / METER);
                twisted[i * 3 + k] = (float) (opposite[i * 6 + k] / METER);
            }
            double z = nodes.get(i)[2];
            if (z > kind.frontAxle && z < kind.rearAxle) {
                most = Math.max(most, -same[i * 6 + 1]);
            }
        }
        double angle = Math.toDegrees(stance != null ? Math.abs(opposite[frontNode * 6 + 5]) : Math.atan(opposite[front * 6 + 1] / arm));
        // How hard each tube has it, with a bump under all of it, and with one under one wheel.
        double worst = 1.0E-9;
        for (Beam beam : beams) {
            double stress = Math.max(stress(beam, same, 1, BUMP, opposite, 0.5), stress(beam, same, 1, 1.4, opposite, 1.0));
            double load = stress / (beam.metal.yield * 1.0E6);
            if (beam.tube >= 0) {
                loads[beam.tube] = Math.max(loads[beam.tube], (float) load);
                worst = Math.max(worst, load);
            }
        }
        return new double[] {(heavy ? HEAVY_TWIST : stance == null ? TWIST : BIKE_TWIST) / Math.max(1.0E-6, angle), most * 1000.0, 1.0 / worst};
    }

    /** How hard {@code beam} is worked by {@code much} of one load and {@code more} of the other, at whichever of its ends is worse, in pascals. */
    private double stress(Beam beam, double[] same, int way, double much, double[] opposite, double more) {
        double[][] turn = turn(beam);
        double[] moved = new double[12];
        for (int e = 0; e < 2; e++) {
            End end = e == 0 ? beam.a : beam.b;
            for (int part = 0; part < 2; part++) {
                double[] is = new double[3];
                for (int k = 0; k < 3; k++) {
                    int of = part * 3 + k;
                    is[k] = same[end.node * 6 + of] * sign(end, of, 1) * much + opposite[end.node * 6 + of] * sign(end, of, -1) * more;
                }
                for (int k = 0; k < 3; k++) {
                    moved[e * 6 + part * 3 + k] = turn[k][0] * is[0] + turn[k][1] * is[1] + turn[k][2] * is[2];
                }
            }
        }
        double[][] own = own(beam, length(beam));
        double[] force = new double[12];
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 12; j++) {
                force[i] += own[i][j] * moved[j];
            }
        }
        double out = across(beam.gauge) / 2.0;
        double worst = 0.0;
        for (int e = 0; e < 2; e++) {
            double pull = Math.abs(force[e * 6]) / area(beam.gauge) + Math.hypot(force[e * 6 + 4], force[e * 6 + 5]) * out / bends(beam.gauge);
            double shear = Math.abs(force[e * 6 + 3]) * out / twists(beam.gauge);
            worst = Math.max(worst, Math.sqrt(pull * pull + 3.0 * shear * shear));
        }
        return worst;
    }

    /** How far every node goes with {@code force} on it, both sides the {@code same} way or not, {@code held} still there. */
    private double[] solve(int same, double[] force, List<Integer> held) {
        int n = force.length;
        double[][] k = new double[n][];
        for (int i = 0; i < n; i++) {
            k[i] = new double[i + 1];
        }
        for (Beam beam : beams) {
            double[][] own = stiffness(beam);
            for (int i = 0; i < 12; i++) {
                End a = i < 6 ? beam.a : beam.b;
                int row = a.node * 6 + i % 6;
                double first = sign(a, i % 6, same) * beam.share;
                for (int j = 0; j < 12; j++) {
                    End b = j < 6 ? beam.a : beam.b;
                    int column = b.node * 6 + j % 6;
                    if (column <= row) {
                        k[row][column] += own[i][j] * first * sign(b, j % 6, same);
                    }
                }
            }
        }
        double most = 0.0;
        for (int i = 0; i < n; i++) {
            most = Math.max(most, k[i][i]);
        }
        boolean[] still = new boolean[n];
        held.forEach(i -> still[i] = true);
        for (int i = 0; i < nodes.size(); i++) {
            if (Math.abs(nodes.get(i)[0]) < 1.0E-6) { // (in the middle, it can't go one way here and the other there)
                for (int of = 0; of < 6; of++) {
                    still[i * 6 + of] |= MIRROR[of] * same < 0.0;
                }
            }
        }
        double[] out = force.clone();
        for (int i = 0; i < n; i++) {
            // (Hardly held at all, but enough that it can't float away.)
            k[i][i] += still[i] ? most * 1.0E6 : most * 1.0E-9 + 1.0E-3;
            out[i] = still[i] ? 0.0 : out[i];
        }
        // Down to a triangle, and back up it.
        int[] first = new int[n];
        for (int i = 0; i < n; i++) {
            while (first[i] < i && k[i][first[i]] == 0.0) {
                first[i]++;
            }
        }
        for (int i = 0; i < n; i++) {
            double[] row = k[i];
            for (int j = first[i]; j <= i; j++) {
                double[] other = k[j];
                double sum = row[j];
                for (int m = Math.max(first[i], first[j]); m < j; m++) {
                    sum -= row[m] * other[m];
                }
                row[j] = i == j ? Math.sqrt(Math.max(1.0E-12, sum)) : sum / other[j];
            }
        }
        for (int i = 0; i < n; i++) {
            double sum = out[i];
            for (int j = first[i]; j < i; j++) {
                sum -= k[i][j] * out[j];
            }
            out[i] = sum / k[i][i];
        }
        for (int i = n - 1; i >= 0; i--) {
            out[i] /= k[i][i];
            for (int j = first[i]; j < i; j++) {
                out[j] -= k[i][j] * out[i];
            }
        }
        return out;
    }

    /** {@code much} of a load, by how hard it has it, as a color from blue through green and yellow to red. */
    public static int color(float load) {
        float t = Math.clamp(load, 0.0F, 1.2F) / 1.2F;
        return Mth.hsvToRgb(0.62F * (1.0F - (float) Math.sqrt(t)), 0.85F, 0.95F);
    }
}
