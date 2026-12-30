package com.reiko.cars.chassis;

import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.chassis.FrameTest.Fault;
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
    /** Nothing at all. */
    BLANK;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("chassis.reikocars.template." + id());
    }

    /** {@code shape} with tubes laid out like this instead of whatever it has. */
    public FrameDesign on(FrameDesign shape) {
        FrameDesign drawn = drawn(shape);
        return this == BLANK ? drawn : settled(drawn);
    }

    /** Whether it's {@code design}'s tubes, and nobody's changed any. */
    public boolean isOf(FrameDesign design) {
        if (this == BLANK) {
            return design.tubes.isEmpty();
        }
        // (Working out how it settles takes a moment, so not if it can't be this.)
        FrameDesign drawn = drawn(design);
        if (design.tubes.size() > drawn.tubes.size() || !drawn.joints.containsAll(design.joints)) {
            return false;
        }
        FrameDesign laid = settled(drawn);
        return laid.joints.equals(design.joints) && laid.tubes.equals(design.tubes);
    }

    private FrameDesign drawn(FrameDesign shape) {
        FrameDesign empty = shape.with(List.of(), List.of());
        if (this == BLANK) {
            return empty;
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
                    case SOMEBODY, ENGINE, WHEEL -> through.add(fault.where());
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
            Joint joint = new Joint(Math.max(0, Math.round(x * 2.0F)), Math.round(y * 2.0F), Math.round((z - kind.cowl) * 2.0F));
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
            return room.isClear(new float[] {from.px(), from.py(), from.pz() + kind.cowl}, new float[] {to.px(), to.py(), to.pz() + kind.cowl}, gauge.half);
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
                float z = joints.get(on).pz() + kind.cowl;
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
                    int over = at(x + 0.4F, kind.floor + 3.4F, joints.get(under.get(i)).pz() + kind.cowl);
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
                float z = joints.get(under.get(i)).pz() + kind.cowl;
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
