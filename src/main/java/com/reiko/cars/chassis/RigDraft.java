package com.reiko.cars.chassis;

import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.custom.FrameKind;
import java.util.ArrayList;
import java.util.List;

/**
 * Lays out the tubes under a big rig or a bus the ways people build those: on two straight rails, on rails that spread out between the axles, on
 * one spine, or with the body itself built as a truss, up to its windows or right over everybody's heads.
 */
final class RigDraft {
    private final FrameKind kind;
    /** Knows what's in the way. */
    private final FrameTest room;
    final List<Joint> joints = new ArrayList<>();
    final List<Tube> tubes = new ArrayList<>();
    /** How far out its rails are, by the engine if that's in front; how far they are past it, to go between its back wheels; and how far out its sides are. */
    private static final float RAIL = 6.0F;
    private final float between;
    private final float pastEngine;
    private final float side;
    /** How far under the floor its sides' lowest tubes are. */
    private static final float UNDER = 1.2F;
    private final float ahead;
    private final float behind;
    private final boolean longBody;

    RigDraft(FrameKind kind) {
        this.kind = kind;
        this.room = FrameTest.of(kind);
        this.side = kind.width - 2.6F;
        this.ahead = kind.nose + 2.0F;
        this.behind = kind.tail - 2.0F;
        this.longBody = kind.rearType.isBusFrame();
        float tires = Float.MAX_VALUE;
        for (FrameKind.Place tire : kind.places("tire_rl")) {
            tires = Math.min(tires, Math.abs(tire.x()));
        }
        this.between = (float) Math.floor(Math.min(RAIL, tires - 1.9F - room.design.half(Gauge.BOX) * 0.5F - 0.1F) * 2.0F) / 2.0F;
        float engine = kind.places("engine").getFirst().z();
        this.pastEngine = engine > kind.bulkhead ? kind.nose : engine + 9.0F;
    }

    /** How far out its rails are, {@code z} back. */
    private float out(float z) {
        return z < pastEngine ? RAIL : between;
    }

    /** All of it that holds together, on {@code shape}, and whatever's still loose on it held up with a strut of its own. */
    FrameDesign on(FrameDesign shape) {
        dropLoose();
        FrameDesign out = Drafting.tidy(shape.with(joints, tubes));
        for (int tries = 0; tries < 4; tries++) {
            FrameTest test = FrameTest.of(FrameKind.of(out));
            List<Mount> loose = test.faults.stream().filter(fault -> fault.what() == FrameTest.Fault.What.MOUNT).map(fault -> test.mounts.get(fault.where())).toList();
            if (loose.isEmpty()) {
                break;
            }
            for (Mount mount : loose) {
                strut(mount, tries);
            }
            out = Drafting.tidy(shape.with(joints, tubes));
        }
        return out;
    }

    private static final float[][] STRUTS = {{-1.5F, 0.0F}, {-1.5F, 2.0F}, {-1.5F, -2.0F}, {-3.0F, 0.0F}, {-3.0F, 3.0F}, {-3.0F, -3.0F}, {-4.5F, 0.0F}, {-4.5F, 4.0F}, {-4.5F, -4.0F}, {-6.0F, 0.0F}};

    /** One from the nearest rail to near what {@code mount} is for. */
    private void strut(Mount mount, int from) {
        for (int i = from; i < STRUTS.length; i++) {
            float z = mount.z() + STRUTS[i][1];
            int rail = onRail(z);
            Joint is = joints.get(rail);
            int end = at(Math.max(is.px() + 1.0F, mount.x() + STRUTS[i][0]), mount.y() - (mount.what() == Mount.What.SEAT ? 0.9F : 0.0F), z);
            if (rail != end && isClear(Gauge.STANDARD, rail, end)) {
                run(Gauge.STANDARD, rail, end);
                return;
            }
        }
    }

    /** Takes out whatever isn't joined to most of the rest. */
    private void dropLoose() {
        int[] part = new int[joints.size()];
        for (int i = 0; i < part.length; i++) {
            part[i] = i;
        }
        for (boolean more = true; more;) {
            more = false;
            for (Tube tube : tubes) {
                int low = Math.min(part[tube.a()], part[tube.b()]);
                more |= part[tube.a()] != low || part[tube.b()] != low;
                part[tube.a()] = low;
                part[tube.b()] = low;
            }
        }
        int[] sizes = new int[part.length];
        tubes.forEach(tube -> sizes[part[tube.a()]]++);
        int most = 0;
        for (int i = 0; i < sizes.length; i++) {
            most = sizes[i] > sizes[most] ? i : most;
        }
        int keep = most;
        tubes.removeIf(tube -> part[tube.a()] != keep);
    }

    // ---------------------------------------------------------------- with a pencil

    private int at(float x, float y, float z) {
        Joint joint = new Joint(Math.max(0, Math.round(x * 2.0F)), Math.round(y * 2.0F), Math.round((z - kind.origin) * 2.0F));
        int i = joints.indexOf(joint);
        if (i < 0) {
            joints.add(joint);
            i = joints.size() - 1;
        }
        return i;
    }

    private boolean isClear(Gauge gauge, int a, int b) {
        Joint from = joints.get(a);
        Joint to = joints.get(b);
        return room.isClear(new float[] {from.px(), from.py(), from.pz() + kind.origin}, new float[] {to.px(), to.py(), to.pz() + kind.origin}, room.design.half(gauge));
    }

    private boolean isClearAcross(Gauge gauge, int a, int b) {
        Joint from = joints.get(a);
        Joint to = joints.get(b);
        return room.isClear(new float[] {from.px(), from.py(), from.pz() + kind.origin}, new float[] {-to.px(), to.py(), to.pz() + kind.origin}, room.design.half(gauge));
    }

    /** From each to the next, but for what there's something in the way of. */
    private void run(Gauge gauge, int... along) {
        for (int i = 1; i < along.length; i++) {
            int a = along[i - 1];
            int b = along[i];
            if (a >= 0 && b >= 0 && a != b && isClear(gauge, a, b)) {
                add(new Tube(Math.min(a, b), Math.max(a, b), false, gauge));
            }
        }
    }

    private void run(Gauge gauge, List<Integer> along) {
        run(gauge, along.stream().mapToInt(i -> i).toArray());
    }

    /** Right across. */
    private void rung(Gauge gauge, int joint) {
        if (joint >= 0 && isClearAcross(gauge, joint, joint)) {
            add(new Tube(joint, joint, true, gauge));
        }
    }

    /** Corner to corner, both ways. */
    private void cross(Gauge gauge, int a, int b) {
        if (a >= 0 && b >= 0 && isClearAcross(gauge, a, b)) {
            add(new Tube(Math.min(a, b), Math.max(a, b), true, gauge));
        }
    }

    private void add(Tube tube) {
        if ((tube.a() != tube.b() || tube.across()) && tubes.size() < FrameDesign.TUBES && tubes.stream().noneMatch(tube::isSame)) {
            tubes.add(tube);
        }
    }

    // ---------------------------------------------------------------- where things are

    /** How high its rails are, {@code z} back: under a cab that's up over them, or down under a bus's floor. */
    private float rail(float z) {
        boolean cab = kind.type.isRigFrame();
        boolean back = kind.rearType.isRigFrame();
        float front = cab ? kind.floor - 6.4F : kind.floor - 3.0F;
        float rear = cab == back ? front : back ? kind.radius + 3.6F : kind.radius - 0.6F;
        float t = Math.clamp((z - kind.bulkhead - 0.5F) / 6.0F, 0.0F, 1.0F);
        return front + (rear - front) * t;
    }

    /** Whether something that low and that far out would be in a wheel's way. */
    private boolean isByWheel(float z, float spare) {
        for (String name : new String[] {"rim_fl", "rim_rl"}) {
            float r = name.equals("rim_fl") ? kind.frontWheel : kind.rearWheel;
            for (FrameKind.Place rim : kind.places(name)) {
                if (Math.abs(rim.z() - z) < r + spare) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Where there are rungs between the rails: at both ends, before and behind an engine, over the axles and as often as it takes in between. */
    private List<Float> rungs() {
        List<Float> out = new ArrayList<>();
        float engine = kind.places("engine").getFirst().z();
        out.add(ahead);
        for (float z : new float[] {engine - 8.0F, engine + 8.6F}) {
            if (z > ahead + 4.0F && z < behind - 4.0F) {
                out.add(z);
            }
        }
        for (FrameKind.Place axle : kind.places("rear_suspension")) {
            out.add(axle.z());
        }
        out.add(behind);
        out.sort(Float::compare);
        for (int i = 1; i < out.size(); i++) {
            float gap = out.get(i) - out.get(i - 1);
            boolean by = out.get(i - 1) < engine && out.get(i) > engine;
            if (gap > 17.0F && !by) {
                out.add(i, out.get(i - 1) + gap / (float) Math.ceil(gap / 17.0F));
            } else if (gap < 4.0F) {
                out.remove(i == out.size() - 1 ? i - 1 : i);
                i--;
            }
        }
        return out;
    }

    /** Where there's a frame round its body: at the windshield, at each post between its windows, and at the back. */
    private List<Float> ribs() {
        List<Float> out = new ArrayList<>();
        out.add(kind.cowl + 1.2F);
        float end = longBody ? kind.tail - 1.8F : kind.bulkhead - 0.6F;
        for (float[] post : kind.posts()) {
            if (post[2] > kind.cowl + 9.0F && post[2] < end - 5.0F) {
                out.add(post[2]);
            }
        }
        // (A bus's last window is a wide one.)
        if (longBody && end - out.getLast() > 20.0F) {
            out.add((out.getLast() + end) / 2.0F);
        }
        out.add(end);
        while (out.size() > 12) { // (only so much can be drawn)
            for (int i = out.size() - 3; i > 1; i -= 2) {
                out.remove(i);
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- the ways there are to lay it out

    /** Two straight rails, with the body stood on arms out from them; or if they're {@code spread}, out by its sides between the wheels. */
    void rails(boolean spread) {
        List<Integer> rails = new ArrayList<>();
        List<Float> rungs = rungs();
        float from = Math.max(kind.frontAxle + kind.frontWheel + 3.0F, kind.cowl + 2.0F);
        float to = kind.places("rim_rl").getFirst().z() - kind.rearWheel - 3.0F;
        float out = Math.min(kind.track - 3.4F, side - 3.0F);
        boolean room = spread && to - from > 14.0F;
        boolean in = false;
        for (float z : rungs) {
            boolean wide = room && z > from + 5.0F && z < to - 5.0F;
            if (wide != in && room) { // (straight across to there, and on)
                float bend = wide ? from : to;
                rails.add(at(out(bend), rail(bend), bend));
                float next = wide ? from + 5.0F : to - 5.0F;
                rails.add(wide ? rails.size() : rails.size() - 1, at(out, rail(next) - 0.4F, next));
                in = wide;
            }
            int joint = at(wide ? out : out(z), rail(z) - (wide ? 0.4F : 0.0F), z);
            rails.add(joint);
            rung(Gauge.HEAVY, joint);
        }
        run(Gauge.BOX, rails);
        if (spread && !room) { // (too short to: they're crossed instead)
            for (int i = 1; i < rails.size(); i++) {
                cross(Gauge.STANDARD, rails.get(i - 1), rails.get(i));
            }
        }
        body(Gauge.STANDARD, Gauge.STANDARD, false, false);
    }

    /** One spine down the middle, forked round the engine and over its back axles, with arms out to the body. */
    void spine() {
        float engine = kind.places("engine").getFirst().z();
        float back = Math.min(kind.places("rear_suspension").getFirst().z(), engine > kind.bulkhead ? engine - 8.0F : behind) - 3.0F;
        float front = engine > kind.bulkhead ? kind.frontAxle + 3.0F : Math.max(engine + 8.6F, kind.frontAxle + 3.0F);
        List<Integer> first = new ArrayList<>();
        List<Integer> spine = new ArrayList<>();
        List<Integer> last = new ArrayList<>();
        for (float z : rungs()) {
            if (z > front + 1.0F && z < back - 1.0F) {
                spine.add(at(0.0F, rail(z), z));
            } else {
                int joint = at(out(z), rail(z), z);
                rung(Gauge.HEAVY, joint);
                (z <= front + 1.0F ? first : last).add(joint);
            }
        }
        for (float z : spine.size() < 2 ? new float[] {front + 5.0F, back - 5.0F} : new float[0]) {
            spine.add(at(0.0F, rail(z), z));
        }
        spine.sort((a, b) -> Float.compare(joints.get(a).z(), joints.get(b).z()));
        first.add(spine.getFirst());
        last.add(0, spine.getLast());
        run(Gauge.BOX, first);
        run(Gauge.BOX, spine);
        run(Gauge.BOX, last);
        if (first.size() > 1 && last.size() > 1) { // (something for the ends of the fork to push against)
            rung(Gauge.BOX, first.get(first.size() - 2));
            rung(Gauge.BOX, last.get(1));
        }
        body(Gauge.STANDARD, Gauge.STANDARD, false, true);
    }

    /** The body as a truss, on lighter rails; and with a hoop at every post, if it's {@code over} everybody's heads as well. */
    void truss(boolean over) {
        List<Integer> rails = new ArrayList<>();
        for (float z : rungs()) {
            int joint = at(out(z), rail(z), z);
            rails.add(joint);
            rung(Gauge.STANDARD, joint);
        }
        run(Gauge.HEAVY, rails);
        for (int i = 1; i < rails.size(); i++) {
            cross(Gauge.THIN, rails.get(i - 1), rails.get(i));
        }
        if (!longBody) { // (under a big rig's back, where all of a trailer's weight comes down)
            List<Integer> lower = new ArrayList<>();
            for (int each : rails) {
                float z = joints.get(each).pz() + kind.origin;
                if (z > kind.bulkhead - 14.0F && !isByAxle(z)) {
                    int foot = at(out(z), rail(z) - 3.4F, z);
                    run(Gauge.STANDARD, each, foot);
                    if (!lower.isEmpty()) {
                        run(Gauge.STANDARD, lower.getLast(), foot);
                        run(Gauge.THIN, lower.getLast(), each);
                    }
                    lower.add(foot);
                }
            }
            if (!lower.isEmpty()) {
                int first = rails.indexOf(rails.stream().filter(each -> joints.get(each).z() == joints.get(lower.getFirst()).z()).findFirst().orElse(rails.getFirst()));
                run(Gauge.STANDARD, rails.get(Math.max(0, first - 1)), lower.getFirst());
            }
        }
        body(Gauge.STANDARD, Gauge.THIN, true, false);
        if (over) {
            hoops();
        }
    }

    private boolean isByAxle(float z) {
        return kind.places("rear_suspension").stream().anyMatch(axle -> Math.abs(axle.z() - z) < 3.4F) || Math.abs(kind.frontAxle - z) < 3.4F;
    }

    /** Which joints the body's sides have at each rib: the sill's and the belt's, or -1. */
    private int[][] sides;

    /** What the body stands on: arms from the rails, or a {@code spine}, out to its sills; and if it's a {@code truss}, up to its windows. */
    private void body(Gauge main, Gauge brace, boolean truss, boolean spine) {
        List<Float> ribs = ribs();
        sides = new int[ribs.size()][];
        float low = kind.floor - UNDER;
        float high = kind.belt - 1.8F;
        int lastSill = -1;
        int lastBelt = -1;
        for (int i = 0; i < ribs.size(); i++) {
            float z = ribs.get(i);
            float x = side + around(z);
            boolean blocked = low < kind.radius + Math.max(kind.frontWheel, kind.rearWheel) && isByWheel(z, 1.2F);
            int sill = blocked ? -1 : at(x, low, z);
            // (There's a door between the first two.)
            boolean open = i == 0 || i == 1;
            int belt = truss ? at(x, high, z) : -1;
            sides[i] = new int[] {sill, belt};
            if (sill >= 0) {
                int rail = spine && !isByWheel(z, 0.0F) ? onSpine(z) : onRail(z);
                run(main, rail, sill);
                if (spine) {
                    rung(brace, sill);
                }
            } else {
                rung(main, onRail(z));
            }
            run(main, lastSill, sill);
            if (truss) {
                run(main, sill, belt);
                rung(i == 0 || i == ribs.size() - 1 ? main : brace, i == 0 || i == ribs.size() - 1 ? belt : -1);
                if (!open) {
                    run(main, lastBelt, belt);
                    if (i % 2 == 0) {
                        run(brace, lastSill, belt);
                    } else {
                        run(brace, lastBelt, sill);
                    }
                }
                cross(brace, lastSill, sill);
                if (sill < 0 || lastSill < 0) { // (over a wheel, it's the belt that carries it)
                    run(main, belt, onRail(z));
                }
            }
            lastSill = sill;
            lastBelt = belt;
        }
        if (truss && kind.hoodAt(ahead) < kind.belt + 6.0F && kind.cowl - kind.nose > 12.0F) { // (and on down to its nose, over the engine)
            int nose = at(RAIL, rail(ahead), ahead);
            int top = at(RAIL, Math.min(kind.hoodAt(ahead), kind.belt) - 3.0F, ahead + 0.5F);
            int cowl = at(RAIL + 3.0F, high, ribs.getFirst());
            run(main, nose, top, cowl);
            rung(main, top);
            rung(main, cowl);
            run(main, cowl, sides[0][1]);
            run(brace, nose, cowl);
        }
    }

    /** How much further out its side is there, by its lines. */
    private float around(float z) {
        return kind.shell == null || kind.shell.lines == null ? 0.0F : kind.shell.lines.side(z);
    }

    /** The joint on a rail there, or a new one in it. */
    private int onRail(float z) {
        return on(out(z), z);
    }

    private int onSpine(float z) {
        return on(0.0F, z);
    }

    private int on(float x, float z) {
        // (The tube that runs past there gets a joint in it.)
        int best = -1;
        float least = Float.MAX_VALUE;
        for (int i = 0; i < tubes.size(); i++) {
            Tube tube = tubes.get(i);
            Joint a = joints.get(tube.a());
            Joint b = joints.get(tube.b());
            float z0 = Math.min(a.pz(), b.pz()) + kind.origin;
            float z1 = Math.max(a.pz(), b.pz()) + kind.origin;
            float off = Math.abs((a.px() + b.px()) / 2.0F - x) + (tube.gauge() == Gauge.THIN || tube.gauge() == Gauge.STANDARD ? 50.0F : 0.0F);
            if (!tube.across() && z1 - z0 > 0.5F && z >= z0 - 0.3F && z <= z1 + 0.3F && off < least) {
                least = off;
                best = i;
            }
        }
        if (best < 0) {
            return at(x, rail(z), z);
        }
        Tube tube = tubes.get(best);
        Joint a = joints.get(tube.a());
        Joint b = joints.get(tube.b());
        float t = Math.clamp((z - kind.origin - a.pz()) / (b.pz() - a.pz()), 0.0F, 1.0F);
        float long_ = Math.abs(b.pz() - a.pz());
        if (t * long_ < 1.2F) {
            return tube.a();
        }
        if ((1.0F - t) * long_ < 1.2F) {
            return tube.b();
        }
        int middle = at(a.px() + (b.px() - a.px()) * t, a.py() + (b.py() - a.py()) * t, z);
        tubes.remove(best);
        add(new Tube(Math.min(tube.a(), middle), Math.max(tube.a(), middle), false, tube.gauge()));
        add(new Tube(Math.min(tube.b(), middle), Math.max(tube.b(), middle), false, tube.gauge()));
        return middle;
    }

    /** A hoop up each pair of posts and over, with rails along the roof between them. */
    private void hoops() {
        List<Float> ribs = ribs();
        float[][] section = kind.section();
        float in = kind.width - section[section.length - 1][1];
        int last = -1;
        for (int i = 0; i < ribs.size(); i++) {
            // (The first leans back with the windshield.)
            float z = i == 0 ? ribs.get(i) + 6.4F : ribs.get(i) - (i == ribs.size() - 1 ? 0.8F : 0.0F);
            float top = kind.roofAt(z) - 1.7F;
            int hoop = at(side + around(z) - in + 0.7F, top, z);
            run(Gauge.STANDARD, sides[i][1] >= 0 ? sides[i][1] : sides[i][0], hoop);
            rung(Gauge.STANDARD, hoop);
            run(Gauge.STANDARD, last, hoop);
            if (i % 2 == 1) {
                cross(Gauge.THIN, last, hoop);
            }
            last = hoop;
        }
    }
}
