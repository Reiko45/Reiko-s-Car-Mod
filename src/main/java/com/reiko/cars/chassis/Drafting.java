package com.reiko.cars.chassis;

import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.custom.BikeShell;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.FrameKind;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What's done to a frame's design with a pencil: putting joints in and moving them, running tubes between those, and rubbing them out.
 * Each makes another design, and leaves the one it was given as it is.
 */
public final class Drafting {
    /** A design something's been put in, and which joint that is; -1 if there's no room for any more. */
    public record Placed(FrameDesign design, int joint) {
    }

    private Drafting() {
    }

    /** With a joint at {@code at}: the one that's there already, if there is one. */
    public static Placed place(FrameDesign design, Joint at) {
        int there = design.joints.indexOf(at);
        if (there >= 0 || design.joints.size() >= FrameDesign.JOINTS) {
            return new Placed(design, there);
        }
        List<Joint> joints = new ArrayList<>(design.joints);
        joints.add(at);
        FrameDesign out = design.with(joints, design.tubes);
        return new Placed(out, out.joints.size() - 1);
    }

    /** With {@code tube} in two, and a joint between them at {@code at}: right of the middle, or its mirror image if {@code left}. */
    public static Placed split(FrameDesign design, int tube, Joint at, boolean left) {
        Tube old = design.tubes.get(tube);
        Placed placed = place(design, at);
        int joint = placed.joint;
        if (joint < 0 || joint == old.a() || joint == old.b()) {
            return placed;
        }
        List<Tube> tubes = new ArrayList<>(design.tubes);
        // (From where it starts, on the right, to the joint, which might be on the left; and from there on.)
        Tube first = new Tube(old.a(), joint, left, old.gauge());
        Tube second = new Tube(joint, old.b(), old.across() != left, old.gauge());
        tubes.set(tube, first);
        if (old.across() && old.a() == old.b()) {
            // One that goes straight across is its own other side: from the outside in on both, and what's left between.
            tubes.set(tube, new Tube(old.a(), joint, false, old.gauge()));
            second = new Tube(joint, joint, true, old.gauge());
        }
        if (!at.isMiddle() || second.a() != second.b()) {
            tubes.add(second);
        }
        return new Placed(placed.design.with(placed.design.joints, tubes), joint);
    }

    /** With a tube from {@code a} to {@code b}, or to {@code b} on the other side. If there's one there already, it's only made as thick. */
    public static FrameDesign join(FrameDesign design, int a, int b, boolean across, Gauge gauge) {
        boolean over = across && !design.joints.get(a).isMiddle() && !design.joints.get(b).isMiddle();
        for (int i = 0; i < design.tubes.size(); i++) {
            if (design.tubes.get(i).isSame(new Tube(Math.min(a, b), Math.max(a, b), over, gauge))) {
                return thicken(design, i, gauge);
            }
        }
        List<Tube> tubes = new ArrayList<>(design.tubes);
        tubes.add(new Tube(a, b, across, gauge));
        return design.with(design.joints, tubes);
    }

    public static FrameDesign thicken(FrameDesign design, int tube, Gauge gauge) {
        Tube old = design.tubes.get(tube);
        List<Tube> tubes = new ArrayList<>(design.tubes);
        tubes.set(tube, new Tube(old.a(), old.b(), old.across(), gauge));
        return design.with(design.joints, tubes);
    }

    /** With {@code joint} at {@code to}. Put on top of another, it's that one from then on. */
    public static Placed move(FrameDesign design, int joint, Joint to) {
        List<Joint> joints = new ArrayList<>(design.joints);
        joints.set(joint, to);
        FrameDesign moved = design.with(joints, design.tubes);
        int other = -1;
        for (int i = 0; i < moved.joints.size(); i++) {
            other = i != joint && moved.joints.get(i).equals(moved.joints.get(joint)) ? i : other;
        }
        if (other < 0) {
            return new Placed(moved, joint);
        }
        List<Tube> tubes = new ArrayList<>();
        for (Tube tube : design.tubes) {
            tubes.add(new Tube(tube.a() == joint ? other : tube.a(), tube.b() == joint ? other : tube.b(), tube.across(), tube.gauge()));
        }
        joints = new ArrayList<>(moved.joints);
        joints.remove(joint);
        return new Placed(design.with(joints, renumbered(tubes, joint)), other > joint ? other - 1 : other);
    }

    private static List<Tube> renumbered(List<Tube> tubes, int gone) {
        return tubes.stream().filter(tube -> tube.a() != gone && tube.b() != gone)
                .map(tube -> new Tube(tube.a() > gone ? tube.a() - 1 : tube.a(), tube.b() > gone ? tube.b() - 1 : tube.b(), tube.across(), tube.gauge())).toList();
    }

    /** Without {@code joint}, and without anything that goes to it. */
    public static FrameDesign rubOut(FrameDesign design, int joint) {
        List<Joint> joints = new ArrayList<>(design.joints);
        joints.remove(joint);
        return tidy(design.with(joints, renumbered(design.tubes, joint)));
    }

    public static FrameDesign cut(FrameDesign design, int tube) {
        List<Tube> tubes = new ArrayList<>(design.tubes);
        tubes.remove(tube);
        return tidy(design.with(design.joints, tubes));
    }

    /** Without the joints nothing goes to. */
    public static FrameDesign tidy(FrameDesign design) {
        Set<Integer> used = new HashSet<>();
        design.tubes.forEach(tube -> {
            used.add(tube.a());
            used.add(tube.b());
        });
        List<Joint> joints = new ArrayList<>(design.joints);
        List<Tube> tubes = design.tubes;
        for (int i = joints.size() - 1; i >= 0; i--) {
            if (!used.contains(i)) {
                joints.remove(i);
                tubes = renumbered(tubes, i);
            }
        }
        return joints.size() == design.joints.size() ? design : design.with(joints, tubes);
    }

    /**
     * {@code to}, which is {@code from} with another body, with its tubes where that's gone: what was under the front wheels still is, and so
     * on. If they were as one of the templates lays them out, they're laid out again, which does it better.
     */
    public static FrameDesign carry(FrameDesign from, FrameDesign to) {
        if (from.isShapedLike(to)) {
            return to;
        }
        FrameTemplate laid = template(from);
        if (laid != null) {
            return laid.on(to);
        }
        if (from.isBike() != to.isBike() || from.isHeavy() != to.isHeavy()) {
            return FrameTemplate.usual(to).on(to);
        }
        if (from.isBike()) {
            return carried(from, to);
        }
        FrameKind was = FrameKind.of(bare(from));
        FrameKind is = FrameKind.of(bare(to));
        boolean under = was.frontAxle > was.cowl; // (with no nose, the front wheels are under the cabin)
        float[] fromZ = under ? new float[] {was.nose, was.cowl, was.frontAxle, was.bulkhead, was.rearAxle, was.tail} : new float[] {was.nose, was.frontAxle, was.cowl, was.bulkhead, was.rearAxle, was.tail};
        float[] toZ = under ? new float[] {is.nose, is.cowl, is.frontAxle, is.bulkhead, is.rearAxle, is.tail} : new float[] {is.nose, is.frontAxle, is.cowl, is.bulkhead, is.rearAxle, is.tail};
        java.util.Arrays.sort(toZ); // (one that has a nose now may not have had, and the other way round)
        List<Joint> joints = new ArrayList<>();
        for (Joint joint : from.joints) {
            float z = joint.pz() + was.cowl;
            float to_ = along(fromZ, toZ, z);
            float[] fromY = {0.0F, was.radius, was.belt, was.eave(), was.roofAt(z)};
            float[] toY = {0.0F, is.radius, is.belt, is.eave(), is.roofAt(to_)};
            joints.add(new Joint(Math.round(joint.x() * is.widthAt(to_) / was.widthAt(z)), Math.round(along(fromY, toY, joint.py()) * FrameDesign.HALF),
                    Math.round((to_ - is.cowl) * FrameDesign.HALF)));
        }
        return to.with(joints, from.tubes);
    }

    /** The same for a motorcycle's: what was on the steering head still is, and the rest goes along with the engine, the axles and the seat. */
    private static FrameDesign carried(FrameDesign from, FrameDesign to) {
        BikeStance was = from.stance;
        BikeStance is = to.stance;
        List<Joint> joints = new ArrayList<>();
        for (int i = 0; i < from.joints.size(); i++) {
            Joint joint = from.joints.get(i);
            float[] at = {joint.px(), joint.py(), joint.pz() + was.gz};
            if (from.isAtHead(i)) {
                float[] on = was.offFork(at[1], at[2]);
                float[] now = is.onFork(on[0] - was.neck + is.neck, on[1]);
                at = new float[] {0.0F, now[0], now[1]};
            } else {
                BikeShell.carry(was, is, at);
            }
            joints.add(new Joint(Math.round(at[0] * FrameDesign.HALF), Math.round(at[1] * FrameDesign.HALF), Math.round((at[2] - is.gz) * FrameDesign.HALF)));
        }
        return to.with(joints, from.tubes);
    }

    /** The body on its own, for looking at and measuring: whatever its tubes are, that's the same one. */
    public static FrameDesign bare(FrameDesign design) {
        return design.named("").of(FrameDesign.Metal.STEEL).finished(FrameDesign.BARE).with(List.of(), List.of());
    }

    /** The same of {@code metal}. (One that's just as it was laid out is laid out again: softer metal needs thicker tube.) */
    public static FrameDesign of(FrameDesign design, FrameDesign.Metal metal) {
        FrameTemplate laid = template(design);
        return laid == null ? design.of(metal) : laid.on(design.of(metal));
    }

    /** Which template it's just as laid out by, or null. */
    @org.jetbrains.annotations.Nullable
    public static FrameTemplate template(FrameDesign design) {
        for (FrameTemplate template : FrameTemplate.of(design)) {
            if (template.isOf(design)) {
                return template;
            }
        }
        return null;
    }

    private static float along(float[] from, float[] to, float at) {
        int last = from.length - 1;
        if (at <= from[0]) {
            return to[0] + at - from[0];
        }
        for (int i = 1; i <= last; i++) {
            if (at <= from[i]) {
                return to[i - 1] + (to[i] - to[i - 1]) * (at - from[i - 1]) / Math.max(1.0E-3F, from[i] - from[i - 1]);
            }
        }
        return to[last] + at - from[last];
    }
}
