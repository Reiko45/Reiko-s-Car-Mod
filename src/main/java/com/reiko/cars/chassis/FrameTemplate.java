package com.reiko.cars.chassis;

import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.chassis.FrameTest.Fault;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.FrameKind;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.network.chat.Component;

/** Somewhere to start from: the ways people have always built frames, laid out to suit whatever body it's for. */
public enum FrameTemplate {
    /** Two rails with rungs between them, as under a truck. */
    LADDER,
    /** Rails that go round the outside of the cabin, so that it can sit low between them. */
    PERIMETER,
    /** One thick spine down the middle, forked round the engine, with arms out to the floor. */
    BACKBONE,
    /** Thin tubes in triangles, each of them only ever pulled or pushed. */
    SPACE,
    /** The same with a cage over everyone's heads. */
    CAGED,
    /** For a motorcycle: a backbone, and one tube down in front of the engine that splits to go under it. */
    SINGLE,
    /** The same with two all the way down. */
    DOUBLE,
    /** One great thick tube that everything hangs from. */
    SPINE,
    /** Short thin tubes in triangles down both sides. */
    TRELLIS,
    /** Two beams round the engine, straight from the steering head to the swingarm. */
    SPARS,
    /** Nothing at all. */
    BLANK;

    private static final List<FrameTemplate> CARS = List.of(LADDER, PERIMETER, BACKBONE, SPACE, CAGED, BLANK);
    private static final List<FrameTemplate> BIKES = List.of(SINGLE, DOUBLE, SPINE, TRELLIS, SPARS, BLANK);

    /** The ones there are for {@code design}: a motorcycle's are its own. */
    public static List<FrameTemplate> of(FrameDesign design) {
        return design.isBike() ? BIKES : CARS;
    }

    /** The one most people would start from. */
    public static FrameTemplate usual(FrameDesign design) {
        return design.isBike() ? DOUBLE : design.isHeavy() ? LADDER : SPACE;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("chassis.reikocars.template." + id());
    }

    /** {@code shape} with tubes laid out like this instead of whatever it has. */
    public FrameDesign on(FrameDesign shape) {
        if (!of(shape).contains(this)) {
            return usual(shape).on(shape);
        }
        if (this == BLANK) {
            return shape.with(List.of(), List.of());
        }
        return shape.isBike() ? bike(shape) : shape.isHeavy() ? heavy(shape) : settled(drawn(shape));
    }

    /** Whether it's {@code design}'s tubes, and nobody's changed any. */
    public boolean isOf(FrameDesign design) {
        if (this == BLANK) {
            return design.tubes.isEmpty();
        }
        if (!of(design).contains(this)) {
            return false;
        }
        if (design.isBike()) {
            FrameDesign laid = bike(design);
            return laid.joints.equals(design.joints) && laid.tubes.equals(design.tubes);
        }
        if (design.isHeavy()) {
            FrameDesign laid = heavy(design);
            return laid.joints.equals(design.joints) && laid.tubes.equals(design.tubes);
        }
        // (Working out how it settles takes a moment, so not if it can't be this.)
        FrameDesign drawn = drawn(design);
        if (design.tubes.size() > drawn.tubes.size() || !drawn.joints.containsAll(design.joints)) {
            return false;
        }
        FrameDesign laid = settled(drawn);
        return laid.joints.equals(design.joints) && laid.tubes.equals(design.tubes);
    }

    /** What a motorcycle's tubes come to, however it stands and whatever they're made of. */
    private record Laid(FrameTemplate how, CarType type, List<Integer> sizes, FrameDesign.Metal metal) {
    }

    /** The same for a big rig's or a bus's: by its body with no tubes, and which way they're laid. */
    private static final java.util.Map<java.util.Map.Entry<FrameTemplate, FrameDesign>, FrameDesign> HEAVY_LAID = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<java.util.Map.Entry<FrameTemplate, FrameDesign>, FrameDesign> eldest) {
            return size() > 64;
        }
    });

    private FrameDesign heavy(FrameDesign shape) {
        FrameDesign plain = Drafting.bare(shape).of(shape.metal);
        java.util.Map.Entry<FrameTemplate, FrameDesign> key = java.util.Map.entry(this, plain);
        FrameDesign laid = HEAVY_LAID.get(key);
        if (laid == null) {
            laid = settled(drawn(plain));
            HEAVY_LAID.put(key, laid);
        }
        return shape.with(laid.joints, laid.tubes);
    }

    /** The last few, as working one out takes a moment. */
    private static final java.util.Map<Laid, FrameDesign> BIKES_LAID = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(java.util.Map.Entry<Laid, FrameDesign> eldest) {
            return size() > 64;
        }
    });

    /**
     * A motorcycle's: round every engine it's big enough for if there's a way to, or else round all but the widest of them, or if it comes to that only
     * the smallest.
     */
    private FrameDesign bike(FrameDesign shape) {
        Laid key = new Laid(this, shape.type(), java.util.Arrays.stream(shape.sizes()).boxed().toList(), shape.metal);
        FrameDesign laid = BIKES_LAID.get(key);
        if (laid == null) {
            FrameDesign empty = shape.with(List.of(), List.of());
            FrameTest room = FrameTest.of(FrameKind.of(empty));
            List<FrameKind.EngineSize> all = FrameKind.engines(room.kind.bay);
            List<List<FrameKind.EngineSize>> tries = java.util.stream.Stream.of(all, slimmer(all, 3.6F), slimmer(all, 3.0F), slimmer(all, 2.5F), FrameKind.engines(1), List.<FrameKind.EngineSize>of()).distinct().toList();
            long most = -1;
            for (List<FrameKind.EngineSize> engines : tries) {
                FrameDesign now = bike(shape, room, engines);
                FrameTest test = FrameTest.of(FrameKind.of(now));
                long fits = test.isSound() ? all.stream().filter(engine -> !test.blocks(engine)).count() : -1;
                if (laid == null || fits > most) {
                    laid = now;
                    most = fits;
                }
                if (fits == all.size() || !engines.isEmpty() && fits >= engines.size()) {
                    break;
                }
            }
            BIKES_LAID.put(key, laid);
        }
        return shape.with(laid.joints, laid.tubes);
    }

    private static List<FrameKind.EngineSize> slimmer(List<FrameKind.EngineSize> engines, float side) {
        return engines.stream().filter(engine -> engine.side() < side).toList();
    }

    private FrameDesign bike(FrameDesign shape, FrameTest room, List<FrameKind.EngineSize> engines) {
        BikeDraft draft = new BikeDraft(shape.stance, room, engines);
        draft.lay(this);
        FrameTest test = FrameTest.of(FrameKind.of(shape.with(draft.joints, draft.tubes)));
        for (Fault fault : test.faults) {
            if (fault.what() == Fault.What.MOUNT) {
                draft.reach(test.mounts.get(fault.where()));
            }
        }
        return settled(shape.with(draft.joints, draft.tubes));
    }

    private FrameDesign drawn(FrameDesign shape) {
        FrameDesign empty = shape.with(List.of(), List.of());
        if (shape.isHeavy()) {
            RigDraft rig = new RigDraft(FrameKind.of(empty));
            switch (this) {
                case LADDER -> rig.rails(false);
                case PERIMETER -> rig.rails(true);
                case BACKBONE -> rig.spine();
                case SPACE -> rig.truss(false);
                default -> rig.truss(true);
            }
            return Drafting.tidy(shape.with(rig.joints, rig.tubes));
        }
        Draft draft = new Draft(FrameKind.of(empty));
        switch (this) {
            case LADDER -> draft.rails(5.8F, Gauge.BOX, Gauge.HEAVY);
            case PERIMETER -> draft.rails(draft.side(), Gauge.BOX, Gauge.HEAVY);
            case BACKBONE -> draft.backbone();
            case SPACE -> draft.space(false);
            default -> draft.space(true);
        }
        return shape.with(draft.joints, draft.tubes);
    }

    /** {@code laid} without whatever would go through somebody or something, and with thicker tube wherever a bad bump would bend it. */
    private static FrameDesign settled(FrameDesign laid) {
        FrameDesign now = laid;
        for (int tries = 0; tries < 12; tries++) {
            FrameTest test = FrameTest.of(FrameKind.of(now));
            Set<Integer> through = new HashSet<>();
            Set<Integer> bending = new HashSet<>();
            for (Fault fault : test.faults) {
                switch (fault.what()) {
                    case SOMEBODY, ENGINE, WHEEL, TANK, FORK -> through.add(fault.where());
                    case WEAK -> {
                        for (int i = 0; i < test.loads.length; i++) {
                            Gauge is = now.tubes.get(i).gauge();
                            if (test.loads[i] > (is == Gauge.HEAVY ? 0.97F : 0.88F) && is != Gauge.BOX) {
                                bending.add(i);
                            }
                        }
                    }
                    case FLOPPY -> {
                        for (int i = 0; i < test.loads.length; i++) {
                            if (now.tubes.get(i).gauge().ordinal() < Gauge.HEAVY.ordinal()) {
                                bending.add(i);
                            }
                        }
                    }
                    default -> {
                    }
                }
            }
            if (through.isEmpty() && bending.isEmpty()) {
                return now;
            }
            List<Tube> tubes = new ArrayList<>();
            for (int i = 0; i < now.tubes.size(); i++) {
                Tube tube = now.tubes.get(i);
                if (!through.contains(i)) {
                    tubes.add(bending.contains(i) ? new Tube(tube.a(), tube.b(), tube.across(), Gauge.values()[tube.gauge().ordinal() + 1]) : tube);
                }
            }
            FrameDesign next = Drafting.tidy(now.with(now.joints, tubes));
            if (!through.isEmpty() && FrameTest.of(FrameKind.of(next)).faults.stream().anyMatch(fault -> fault.what() == Fault.What.LOOSE || fault.what() == Fault.What.MOUNT)) {
                return now;
            }
            now = next;
        }
        return now;
    }

    /** A motorcycle's that's being laid out, by where everything on it is. */
    private static final class BikeDraft {
        private final BikeStance is;
        private final List<Joint> joints = new ArrayList<>();
        private final List<Tube> tubes = new ArrayList<>();
        /** Knows what's in the way; and which engines ought to go in, too. */
        private final FrameTest room;
        private final List<FrameKind.EngineSize> engines;
        /** How far out something beside the back wheel is. */
        private final float beside;

        BikeDraft(BikeStance is, FrameTest room, List<FrameKind.EngineSize> engines) {
            this.is = is;
            this.room = room;
            this.engines = engines;
            this.beside = Math.round(is.rear.width() + 1.3F) / 2.0F;
        }

        int at(float x, float y, float z) {
            Joint joint = new Joint(Math.max(0, Math.round(x * 2.0F)), Math.max(1, Math.round(y * 2.0F)), Math.round((z - is.gz) * 2.0F));
            int i = joints.indexOf(joint);
            if (i < 0) {
                joints.add(joint);
                i = joints.size() - 1;
            }
            return i;
        }

        /** A joint there, or as near as there's nothing in the way. */
        private int free(float x, float y, float z) {
            Joint wanted = new Joint(Math.max(0, Math.round(x * 2.0F)), Math.max(1, Math.round(y * 2.0F)), Math.round((z - is.gz) * 2.0F));
            Joint best = wanted;
            float least = Float.MAX_VALUE;
            for (int dx = 0; dx <= 6; dx++) {
                for (int dy = -6; dy <= 6; dy++) {
                    for (int dz = -6; dz <= 6; dz++) {
                        float cost = dx * dx * 1.2F + dy * dy + dz * dz;
                        if (cost < least && wanted.y() + dy > 0) {
                            Joint there = new Joint(wanted.x() + dx, wanted.y() + dy, wanted.z() + dz);
                            if (isClear(Gauge.HEAVY, there, there)) {
                                least = cost;
                                best = there;
                            }
                        }
                    }
                }
            }
            return at(best.px(), best.py(), best.pz() + is.gz);
        }

        /** From each to the next, round whatever's in the way. */
        void run(Gauge gauge, int... along) {
            for (int i = 1; i < along.length; i++) {
                int a = along[i - 1];
                int b = along[i];
                int via = a == b || isClear(gauge, joints.get(a), joints.get(b)) ? -1 : round(gauge, joints.get(a), joints.get(b));
                if (via >= 0) {
                    add(new Tube(Math.min(a, via), Math.max(a, via), false, gauge));
                    add(new Tube(Math.min(via, b), Math.max(via, b), false, gauge));
                } else {
                    add(new Tube(Math.min(a, b), Math.max(a, b), false, gauge));
                }
            }
        }

        private boolean isClear(Gauge gauge, Joint a, Joint b) {
            float[] from = {a.px(), a.py(), a.pz() + is.gz};
            float[] to = {b.px(), b.py(), b.pz() + is.gz};
            return room.isClear(from, to, gauge.half) && engines.stream().noneMatch(engine -> room.blocks(from, to, gauge.half, engine));
        }

        /** A joint to go by between {@code a} and {@code b}, as little out of the way as there is, or -1. */
        private int round(Gauge gauge, Joint a, Joint b) {
            Joint best = null;
            float least = Float.MAX_VALUE;
            for (int part = 1; part < 4; part++) {
                int x = Math.round(a.x() + (b.x() - a.x()) * part / 4.0F);
                int y = Math.round(a.y() + (b.y() - a.y()) * part / 4.0F);
                int z = Math.round(a.z() + (b.z() - a.z()) * part / 4.0F);
                for (int dx = 0; dx <= 6; dx++) {
                    for (int dy = -7; dy <= 7; dy++) {
                        for (int dz = -7; dz <= 7; dz++) {
                            float cost = dx * dx * 1.4F + dy * dy + dz * dz + Math.abs(part - 2) * 0.5F;
                            if (cost < least && y + dy > 1) {
                                Joint via = new Joint(x + dx, y + dy, z + dz);
                                if (isClear(gauge, a, via) && isClear(gauge, via, b)) {
                                    least = cost;
                                    best = via;
                                }
                            }
                        }
                    }
                }
            }
            return best == null ? -1 : at(best.px(), best.py(), best.pz() + is.gz);
        }

        /** Out to something that's too far from all of it: from the two nearest joints, so that it's held. */
        void reach(Mount mount) {
            List<Integer> near = new ArrayList<>();
            for (int i = 0; i < joints.size(); i++) {
                near.add(i);
            }
            near.sort(java.util.Comparator.comparingDouble(i -> Math.hypot(Math.hypot(joints.get(i).px() - mount.x(), joints.get(i).py() - mount.y()), joints.get(i).pz() + is.gz - mount.z())));
            int end = free(Math.max(mount.x(), beside), mount.y() + 0.5F, mount.z());
            for (int i = 0; i < Math.min(2, near.size()); i++) {
                run(Gauge.STANDARD, near.get(i), end);
            }
            rung(Gauge.STANDARD, end);
        }

        void rung(Gauge gauge, int joint) {
            add(new Tube(joint, joint, true, gauge));
        }

        private void add(Tube tube) {
            if ((tube.a() != tube.b() || tube.across()) && tubes.stream().noneMatch(tube::isSame)) {
                tubes.add(tube);
            }
        }

        void lay(FrameTemplate how) {
            float[] low = is.head()[0];
            float[] mid = is.onFork(is.neck + 1.7F, BikeStance.OFF);
            int under = at(0.0F, low[0], low[1]);
            int head = at(0.0F, mid[0], mid[1]);
            int end = free(0.0F, is.spineY, is.spineZ);
            int pivot = free(is.hard ? Math.max(2.0F, beside) : 2.6F, is.pivotY, is.pivotZ);
            float back = is.seatTo - Math.min(1.6F, (is.seatTo - is.seatFrom) * 0.2F);
            int seat = free(Math.max(1.8F, beside), is.pan(is.seatFrom + 0.8F) - 1.0F, is.seatFrom + 0.8F);
            int tail = free(Math.max(1.8F, beside), is.pan(back) - 1.0F, back);
            // The engine's cradle, or what it hangs from.
            int foot = free(2.0F, is.gy - 0.3F, is.down + (how == SINGLE ? 0.9F : 0.3F));
            int heel = free(is.hard ? Math.max(2.0F, beside) : 2.0F, is.gy - 0.3F, is.pivotZ - 1.1F);
            switch (how) {
                case SINGLE -> {
                    int fork = free(0.0F, is.gy + 2.5F, is.down);
                    run(Gauge.HEAVY, head, end);
                    run(Gauge.HEAVY, under, fork);
                    run(Gauge.STANDARD, fork, foot, heel, pivot);
                    run(Gauge.STANDARD, pivot, end);
                    rung(Gauge.STANDARD, heel);
                }
                case DOUBLE -> {
                    run(Gauge.HEAVY, head, end);
                    run(Gauge.STANDARD, under, foot, heel, pivot, end);
                    rung(Gauge.STANDARD, foot);
                    rung(Gauge.STANDARD, heel);
                }
                case SPINE -> {
                    float z = Math.max(is.backZ + Math.min(1.6F, (is.spineZ - is.backZ) * 0.4F), Math.min(is.down, is.spineZ - 3.0F));
                    int hook = free(0.0F, is.spineAt(z), z);
                    int hanger = free(1.6F, is.gy + 2.4F, is.down - 0.2F);
                    run(Gauge.BOX, head, hook, end);
                    run(Gauge.HEAVY, end, pivot);
                    run(Gauge.STANDARD, hook, hanger, under);
                    rung(Gauge.STANDARD, hanger);
                }
                case TRELLIS -> {
                    float a = Math.max(is.gz - 4.2F, is.backZ + 1.8F);
                    int top = free(2.5F, is.spineAt(a) - 0.9F, a);
                    int over = free(2.8F, Math.max(is.pivotY + 2.5F, is.spineAt(is.gz + 0.6F) - 1.4F), is.gz + 0.6F);
                    int side = free(3.3F, is.gy + 5.4F, Math.max(is.down + 0.6F, low[1] + 1.0F));
                    int waist = free(3.3F, is.gy + 5.0F, is.gz - 0.6F);
                    int hanger = free(2.2F, is.gy + 1.6F, is.down + 0.2F);
                    run(Gauge.STANDARD, head, top, over);
                    run(Gauge.STANDARD, under, side, waist, pivot);
                    run(Gauge.THIN, under, top, side, hanger);
                    run(Gauge.THIN, top, waist, over, pivot);
                    run(Gauge.THIN, under, hanger);
                    rung(Gauge.THIN, over);
                    rung(Gauge.THIN, hanger);
                    end = over;
                }
                default -> {
                    float a = Math.max(is.gz - 4.0F, is.backZ + 1.6F);
                    int beam = free(4.3F, is.spineAt(a) - 1.4F, a);
                    int bend = free(4.0F, Math.max(is.pivotY + 2.5F, is.spineAt(is.gz + 0.7F) - 2.0F), is.gz + 0.7F);
                    int hanger = free(2.4F, is.gy + 2.2F, is.down - 0.1F);
                    run(Gauge.BOX, head, beam, bend, pivot);
                    run(Gauge.HEAVY, under, beam);
                    run(Gauge.STANDARD, beam, hanger);
                    rung(Gauge.STANDARD, bend);
                    rung(Gauge.STANDARD, hanger);
                    end = bend;
                }
            }
            if (!is.hard) { // (without springs, the wheel's right up behind there)
                rung(Gauge.STANDARD, pivot);
            }
            run(Gauge.STANDARD, end, seat, tail);
            rung(Gauge.THIN, tail);
            if (is.hard) {
                int axle = at(is.rear.width() / 2.0F + 0.85F, is.rear.radius(), is.rearAxle);
                run(Gauge.STANDARD, pivot, axle, seat);
                run(Gauge.THIN, tail, axle);
            } else {
                run(Gauge.STANDARD, pivot, tail);
            }
            tidy();
        }

        /** Without what nothing goes to. */
        private void tidy() {
            for (int i = joints.size() - 1; i >= 0; i--) {
                int gone = i;
                if (tubes.stream().noneMatch(tube -> tube.a() == gone || tube.b() == gone)) {
                    joints.remove(i);
                    tubes.replaceAll(tube -> new Tube(tube.a() > gone ? tube.a() - 1 : tube.a(), tube.b() > gone ? tube.b() - 1 : tube.b(), tube.across(), tube.gauge()));
                }
            }
        }
    }

    /** One that's being laid out. */
    private static final class Draft {
        private final FrameKind kind;
        private final List<Joint> joints = new ArrayList<>();
        private final List<Tube> tubes = new ArrayList<>();
        /** The spring tops, front and rear. */
        private final Mount front;
        private final Mount rear;
        private final float low;
        private final float up;
        private final float ahead;
        private final float behind;
        /** Just behind the front wheels and just ahead of the back ones, or where the cabin starts and ends if that's clear of them; and how far out there's room between them. */
        private final float start;
        private final float end;
        private final float inside;
        /** How far out its rails run at the front axle and at the back one: wide of an engine, if that's where that goes. */
        private final float forward;
        private final float aft;
        private final boolean stretched;
        /** Knows what's in the way. */
        private final FrameTest room;
        /** Where there are hoops and rungs along the cabin: behind each row of seats but the last. */
        private final List<Float> rows = new ArrayList<>();

        Draft(FrameKind kind) {
            this.kind = kind;
            List<Mount> mounts = Mount.of(kind);
            this.front = mounts.get(0);
            this.rear = mounts.get(1);
            this.low = kind.floor - 2.0F;
            this.up = kind.radius + 1.0F;
            this.ahead = kind.nose + 2.4F;
            this.behind = kind.tail - 2.4F;
            this.start = Math.max(kind.cowl, kind.frontAxle + kind.frontWheel * 0.94F + 1.4F);
            this.end = Math.min(kind.bulkhead, kind.rearAxle - kind.rearWheel * 0.94F - 1.4F);
            this.room = FrameTest.of(kind);
            this.stretched = kind.rearAxle - kind.frontAxle > 44.0F;
            this.inside = Math.min(Math.min(kind.track, kind.rearTrack) - 2.5F, kind.width - 4.0F);
            this.forward = kind.rearEngine ? 4.6F : Math.min(6.1F, kind.track - 2.7F);
            this.aft = kind.rearEngine ? Math.min(6.1F, kind.rearTrack - 2.7F) : 4.6F;
            kind.seats.stream().map(hips -> hips[2] + 3.0F).distinct().filter(z -> z < kind.bulkhead - 4.0F).sorted().forEach(rows::add);
        }

        float side() {
            return kind.width - 2.4F;
        }

        int at(float x, float y, float z) {
            Joint joint = new Joint(Math.max(0, Math.round(x * 2.0F)), Math.round(y * 2.0F), Math.round((z - kind.origin) * 2.0F));
            int i = joints.indexOf(joint);
            if (i < 0) {
                joints.add(joint);
                i = joints.size() - 1;
            }
            return i;
        }

        void run(Gauge gauge, int... along) {
            for (int i = 1; i < along.length; i++) {
                add(new Tube(Math.min(along[i - 1], along[i]), Math.max(along[i - 1], along[i]), false, gauge));
            }
        }

        private boolean isClear(Gauge gauge, int a, int b) {
            Joint from = joints.get(a);
            Joint to = joints.get(b);
            return room.isClear(new float[] {from.px(), from.py(), from.pz() + kind.origin}, new float[] {to.px(), to.py(), to.pz() + kind.origin}, gauge.half);
        }

        /** The same, if there's nothing in the way: it'd do without. */
        void brace(Gauge gauge, int a, int b) {
            if (isClear(gauge, a, b)) {
                run(gauge, a, b);
            }
        }

        /** From {@code a}, out by the doors, to the top of a spring at {@code b}; if there's a wheel in the way, in beside that first, at {@code z}. */
        void round(Gauge gauge, int a, int b, float z) {
            if (isClear(gauge, a, b)) {
                run(gauge, a, b);
            } else {
                run(gauge, a, at(Math.min(inside, 7.4F), joints.get(a).py(), z), b);
            }
        }

        /** Right across the car. */
        void rung(Gauge gauge, int joint) {
            add(new Tube(joint, joint, true, gauge));
        }

        /** Corner to corner, both ways. */
        void cross(Gauge gauge, int a, int b) {
            add(new Tube(Math.min(a, b), Math.max(a, b), true, gauge));
        }

        private void add(Tube tube) {
            if ((tube.a() != tube.b() || tube.across()) && tubes.stream().noneMatch(tube::isSame)) {
                tubes.add(tube);
            }
        }

        /** Where a rung just ahead of the longest engine goes, or -1000 if there's no room for one there. */
        private float under() {
            float z = kind.places("engine").getFirst().z() - 7.6F;
            return z > ahead + 3.0F && z < kind.cowl ? z : -1000.0F;
        }

        void rails(float x, Gauge rail, Gauge rung) {
            int a = at(Math.max(4.8F, forward - 0.6F), up, ahead);
            int f = at(forward, up + 0.4F, kind.frontAxle);
            int c = at(Math.min(inside, Math.min(x, 6.0F)), low, Math.max(kind.cowl - 1.0F, start - 1.5F));
            int c2 = x > 6.0F ? at(x, low, start + 3.4F) : c;
            int b = at(Math.min(inside, Math.min(x, 6.0F)), low, Math.min(kind.bulkhead + 0.5F, end + 1.5F));
            int b2 = x > 6.0F ? at(x, low, end - 3.4F) : b;
            int r = at(aft, up + 0.6F, kind.rearAxle);
            int t = at(Math.max(4.8F, aft - 0.6F), up + 0.4F, behind);
            List<Integer> all = new ArrayList<>(List.of(a, f, c, c2));
            for (float z : rows) {
                int m = at(x, low, z);
                all.add(m);
                rung(rung, m);
            }
            all.addAll(List.of(b2, b, r, t));
            run(rail, all.stream().distinct().mapToInt(i -> i).toArray());
            rung(rung, a);
            rung(rung, c);
            if (c2 != c) {
                rung(rung, c2);
                rung(rung, b2);
            }
            rung(rung, b);
            rung(rung, t);
            if (under() > -999.0F) {
                float k = (under() - ahead) / Math.max(1.0F, kind.frontAxle - ahead);
                if (k < 0.85F) { // (on the rail itself: it's cut there)
                    int u = at((Math.max(4.8F, forward - 0.6F) + forward) / 2.0F, up + 0.2F, under());
                    tubes.removeIf(tube -> tube.a() == Math.min(a, f) && tube.b() == Math.max(a, f) && !tube.across());
                    run(rail, a, u, f);
                    rung(rung, u);
                }
            }
            // Towers for the springs.
            int s = at(front.x(), front.y(), kind.frontAxle);
            int q = at(rear.x(), rear.y(), kind.rearAxle);
            run(Gauge.STANDARD, a, s);
            brace(Gauge.STANDARD, s, c);
            run(Gauge.STANDARD, f, s);
            brace(Gauge.STANDARD, b, q);
            run(Gauge.STANDARD, q, t);
            run(Gauge.STANDARD, r, q);
            if (!kind.rearEngine) {
                rung(Gauge.STANDARD, q);
            }
        }

        void backbone() {
            int a = at(Math.max(4.8F, forward - 0.6F), up, ahead);
            int f = at(forward, up + 0.4F, kind.frontAxle);
            int c = at(0.0F, low, start + 1.0F);
            int b = at(0.0F, low, end - 0.6F);
            int r = at(aft, up + 0.6F, kind.rearAxle);
            int t = at(Math.max(4.8F, aft - 0.6F), up + 0.4F, behind);
            int g = at(forward - 0.2F, low + 0.6F, kind.cowl - 1.5F);
            run(Gauge.BOX, a, f, g, c);
            List<Integer> spine = new ArrayList<>(List.of(c));
            float x = kind.width - 3.0F;
            for (float z : rows) {
                spine.add(at(0.0F, low, z));
            }
            float middle = (kind.cowl + kind.bulkhead) / 2.0F;
            if (rows.isEmpty()) {
                spine.add(at(0.0F, low, middle));
            }
            spine.add(b);
            run(Gauge.BOX, spine.stream().mapToInt(i -> i).toArray());
            if (kind.rearEngine) { // (forked round it, as at the front)
                run(Gauge.BOX, b, at(aft - 0.2F, low + 0.6F, kind.bulkhead + 1.5F), r);
            } else {
                run(Gauge.BOX, b, r);
            }
            run(Gauge.HEAVY, r, t);
            int last = -1;
            for (int on : spine) {
                float z = joints.get(on).pz() + kind.origin;
                int out = at(on == c || on == b ? inside : x, low + 0.5F, z);
                run(Gauge.HEAVY, on, out);
                run(Gauge.STANDARD, last < 0 ? out : last, out);
                last = out;
            }
            run(Gauge.STANDARD, g, at(inside, low + 0.5F, start + 1.0F));
            run(Gauge.STANDARD, r, last);
            rung(Gauge.HEAVY, a);
            rung(Gauge.HEAVY, g);
            rung(Gauge.HEAVY, t);
            int s = at(front.x(), front.y(), kind.frontAxle);
            int q = at(rear.x(), rear.y(), kind.rearAxle);
            run(Gauge.HEAVY, a, s);
            brace(Gauge.HEAVY, s, g);
            run(Gauge.HEAVY, f, s);
            brace(Gauge.HEAVY, b, q);
            run(Gauge.HEAVY, q, t);
            run(Gauge.HEAVY, r, q);
            if (!kind.rearEngine) {
                rung(Gauge.HEAVY, q);
                rung(Gauge.HEAVY, r);
            }
        }

        void space(boolean cage) {
            Gauge main = cage || stretched ? Gauge.HEAVY : Gauge.STANDARD;
            Gauge brace = stretched ? Gauge.STANDARD : Gauge.THIN;
            float x = side();
            float shoulder = Math.max(kind.belt - 2.0F, kind.radius + Math.max(kind.frontWheel, kind.rearWheel) * 0.9F + 0.7F);
            // Low, from end to end.
            int a = at(Math.max(4.8F, forward - 0.6F), up, ahead);
            int f = at(forward, up + 0.4F, kind.frontAxle);
            int n = at(Math.min(inside, 6.0F), low, Math.max(kind.cowl - 1.0F, start - 1.5F));
            int o = at(Math.min(inside, 6.0F), low, Math.min(kind.bulkhead + 0.5F, end + 1.5F));
            // (Clear of the first row's backs and of the last's, and in beside a wheel if that's where that is.)
            float firstRow = kind.seats.stream().map(hips -> hips[2]).min(Float::compare).orElse(kind.cowl + 14.0F);
            float lastRow = kind.seats.stream().map(hips -> hips[2]).max(Float::compare).orElse(kind.bulkhead - 6.0F);
            float cz = Math.min(start + 2.0F, firstRow - 3.4F);
            float bz = Math.max(end - 2.0F, lastRow + 3.4F);
            float cx = cz < start - 0.9F ? inside : x;
            float bx = bz > end + 0.9F ? inside : x;
            int c = at(cx, low, cz);
            int b = at(bx, low, bz);
            int r = at(aft, up + 0.6F, kind.rearAxle);
            int t = at(Math.max(4.8F, aft - 0.6F), up + 0.4F, behind);
            // High: over the springs, and along the doors' tops.
            int a2 = at(5.0F, Math.max(up + 2.0F, kind.hoodAt(ahead) - 1.6F), ahead);
            int s = at(front.x(), front.y(), kind.frontAxle);
            int c2 = at(cx, shoulder, Math.min(cz, start));
            int b2 = at(bx, shoulder, Math.max(bz, end));
            int q = at(rear.x(), rear.y(), kind.rearAxle);
            int t2 = at(5.0F, Math.max(up + 2.4F, kind.deck - 2.0F), behind);
            run(main, a, f, n, c);
            run(main, b, o, r, t);
            run(main, a2, s);
            round(main, c2, s, start - 0.9F);
            round(main, b2, q, end + 0.9F);
            run(main, q, t2);
            run(main, a, a2);
            run(main, c, c2);
            run(main, b, b2);
            run(main, t, t2);
            run(brace, a, s);
            run(brace, f, a2);
            run(main, f, s);
            brace(main, s, n);
            brace(brace, n, c2);
            run(main, r, q);
            brace(main, q, o);
            brace(brace, o, b2);
            run(brace, r, t2);
            run(brace, q, t);
            for (int each : new int[] {a, a2, n, c, c2, b, b2, o, t, t2}) {
                rung(main, each);
            }
            cross(brace, a, a2);
            cross(brace, t, t2);
            if (!kind.rearEngine) {
                rung(main, q);
                cross(brace, r, t);
                cross(brace, o, r);
            }
            // The floor, in bays from row to row, with the sills' trusses beside it.
            List<Integer> under = new ArrayList<>(List.of(c));
            for (float z : rows) {
                under.add(at(x, low, z));
            }
            if (rows.isEmpty()) {
                under.add(at(x, low, (kind.cowl + kind.bulkhead) / 2.0F));
            }
            under.add(b);
            run(main, under.stream().mapToInt(i -> i).toArray());
            for (int i = 1; i < under.size(); i++) {
                cross(brace, under.get(i - 1), under.get(i));
                if (i + 1 < under.size()) {
                    rung(main, under.get(i));
                }
            }
            if (!cage) {
                // (Over the doors' sills, low enough to step across.)
                int c3 = at(x + 0.4F, kind.floor + 3.4F, Math.max(cz, start));
                int b3 = at(x + 0.4F, kind.floor + 3.4F, Math.min(bz, end));
                run(main, c2, c3);
                run(main, b3, b2);
                run(main, c, c3);
                run(main, b, b3);
                int last = c3;
                for (int i = 1; i + 1 < under.size(); i++) {
                    int over = at(x + 0.4F, kind.floor + 3.4F, joints.get(under.get(i)).pz() + kind.origin);
                    run(main, last, over);
                    run(brace, under.get(i), over);
                    run(brace, under.get(i), last);
                    last = over;
                }
                run(main, last, b3);
                run(brace, under.get(under.size() - 2), b3);
                return;
            }
            // The cage: a hoop behind each row, one ahead of the first, and stays down to the back.
            float[][] section = kind.section();
            float top = kind.roof - 1.3F;
            float out = section[7][1] - 1.7F;
            float lean = kind.posts().length > 0 ? kind.posts()[0][2] : kind.cowl + 6.0F;
            float first = kind.seats.stream().map(hips -> hips[2]).min(Float::compare).orElse(kind.cowl + 14.0F);
            int w = at(out - 0.3F, top - 0.8F, Math.max(kind.cowl + 1.0F, Math.min(lean + 5.0F, first - 3.5F)));
            run(main, c2, w);
            rung(main, w);
            int last = w;
            int lastLow = c2;
            for (int i = 1; i + 1 < under.size() && !rows.isEmpty(); i++) {
                float z = joints.get(under.get(i)).pz() + kind.origin;
                int hoop = at(out, top, z);
                int belt = at(x, shoulder, z);
                run(main, under.get(i), belt, hoop);
                run(main, last, hoop);
                rung(main, hoop);
                brace(main, lastLow, under.get(i));
                cross(brace, last, hoop);
                last = hoop;
                lastLow = belt;
            }
            int hoop = at(out, top, Math.max(kind.bulkhead - 1.0F, first + 3.0F));
            run(main, b2, hoop);
            run(main, last, hoop);
            rung(main, hoop);
            cross(brace, last, hoop);
            cross(brace, b2, hoop);
            brace(main, lastLow, b);
            if (kind.deck < kind.belt + 3.0F) {
                brace(main, hoop, q);
            }
        }
    }
}
