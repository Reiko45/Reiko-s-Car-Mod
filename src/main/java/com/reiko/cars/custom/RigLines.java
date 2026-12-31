package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Line;
import com.reiko.cars.chassis.FrameDesign.Size;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The lines somebody's drawn of a big rig's or a bus's body (see {@link Line}): how high its hood and its roof are all the way along, how wide it
 * is, and how far its windshield and its back lean. A {@link Shell} makes the body to its sizes first, and then this bends all of it to those:
 * it only goes by where a point is by then, so whatever meets there still does.
 */
public final class RigLines {
    /** How far behind the cowl the top of a windshield is; and how far behind the cabin a big rig's sleeper has a line of its own over it. */
    private static final float SCREEN = 6.6F;
    private static final float SLEEPER = 23.0F;
    /** How near together it's cut to follow a round line. */
    private static final float STEP = 3.4F;
    /** How much room there has to be over someone's hips, to the top of the roof. */
    private static final float SITS = 21.6F;
    private static final float NEAR = 1.0E-3F;

    /** Some way along it, how far out of its ordinary place each dot of a line is: {@code at} back from the car's middle, {@code by} each. */
    private record Curve(float[] at, float[] by, float[] slope, boolean sharp) {
        static Curve of(List<float[]> dots, boolean sharp) {
            int n = dots.size();
            float[] at = new float[n];
            float[] by = new float[n];
            for (int i = 0; i < n; i++) {
                at[i] = dots.get(i)[0];
                by[i] = dots.get(i)[1];
            }
            // (Never further than the dots on either side of it, or a flat roof would have a dip in it.)
            float[] slope = new float[n];
            for (int i = 1; i + 1 < n; i++) {
                float before = (by[i] - by[i - 1]) / (at[i] - at[i - 1]);
                float after = (by[i + 1] - by[i]) / (at[i + 1] - at[i]);
                slope[i] = before * after <= 0.0F ? 0.0F : 2.0F * before * after / (before + after);
            }
            if (n > 1) { // (it runs out the way it was going)
                slope[0] = (by[1] - by[0]) / (at[1] - at[0]) * 1.5F - slope[1] * 0.5F;
                slope[n - 1] = (by[n - 1] - by[n - 2]) / (at[n - 1] - at[n - 2]) * 1.5F - slope[n - 2] * 0.5F;
            }
            return new Curve(at, by, slope, sharp);
        }

        float at(float z) {
            int n = at.length;
            if (n == 0) {
                return 0.0F;
            }
            if (z <= at[0]) {
                return by[0];
            }
            if (z >= at[n - 1]) {
                return by[n - 1];
            }
            int i = 1;
            while (z > at[i]) {
                i++;
            }
            float all = at[i] - at[i - 1];
            float t = (z - at[i - 1]) / all;
            if (sharp) {
                return by[i - 1] + (by[i] - by[i - 1]) * t;
            }
            float s = 1.0F - t;
            return s * s * (1.0F + 2.0F * t) * by[i - 1] + t * t * (3.0F - 2.0F * t) * by[i] + all * s * t * (s * slope[i - 1] - t * slope[i]);
        }

        boolean isFlat() {
            for (float each : by) {
                if (each != 0.0F) {
                    return false;
                }
            }
            return true;
        }

        /** Where something bent along it has to be cut across. */
        void cuts(List<Float> out) {
            if (isFlat()) {
                return;
            }
            for (int i = 0; i < at.length; i++) {
                out.add(at[i]);
                int parts = sharp || i + 1 == at.length || by[i] == by[i + 1] && slope[i] == 0.0F && slope[i + 1] == 0.0F ? 1 : Math.max(1, Math.round((at[i + 1] - at[i]) / STEP));
                for (int k = 1; k < parts; k++) {
                    out.add(at[i] + (at[i + 1] - at[i]) * k / parts);
                }
            }
        }

        float most() {
            float most = 0.0F;
            for (float each : by) {
                most = Math.max(most, each);
            }
            return by.length == 0 ? 0.0F : Math.max(most, by[0]);
        }
    }

    private final Shell shell;
    private final Curve hood;
    private final Curve roof;
    private final Curve side;
    /** How far the windshield's top leans back, from where to where that runs out; and the same for its back. */
    private final float lean;
    private final float leanFrom;
    private final float leanTo;
    private final float back;
    private final float backFrom;
    private final float backTo;
    /** How high a hood's side has to be before the hood's line does anything to it. */
    private final float shoulder;
    /** Whether none of it does anything. */
    public final boolean isPlain;
    /** Every place it has to be cut across to be bent. */
    final List<Float> cuts;

    RigLines(Shell shell) {
        this.shell = shell;
        FrameDesign design = shell.design;
        boolean sharp = design.size(Line.SHARP) != 0;
        List<float[]> hood = new ArrayList<>();
        List<float[]> roof = new ArrayList<>();
        List<float[]> side = new ArrayList<>();
        for (Line line : Line.values()) {
            if ((line.isTop() || line.isSide()) && has(design.nose, design.cabin, design.tail, line)) {
                (line.isHood() ? hood : line.isTop() ? roof : side).add(new float[] {where(line), design.size(line) / FrameDesign.HALF});
            }
        }
        if (!hood.isEmpty()) {
            hood.add(new float[] {shell.cowl, 0.0F});
        }
        if (design.tail.isRigFrame()) { // (its frame rails stay as far apart as ever, whatever's in front of them)
            float from = shell.bulkhead + Math.max(1.0F, shell.sleeper());
            side.add(new float[] {from, design.size(Line.SIDE_CABIN) / FrameDesign.HALF});
            side.add(new float[] {from + 2.0F, 0.0F});
        }
        this.hood = Curve.of(hood, sharp);
        this.roof = Curve.of(roof, sharp);
        this.side = Curve.of(side, sharp);
        this.lean = design.size(Line.LEAN_FRONT) / FrameDesign.HALF;
        this.leanFrom = shell.cowl + SCREEN;
        this.leanTo = shell.cowl + leanRoom(FrameKind.of(design.cabin));
        this.back = design.size(Line.LEAN_BACK) / FrameDesign.HALF;
        this.backTo = shell.back - 1.6F;
        this.backFrom = shell.rearAxle - 2.0F;
        this.shoulder = shell.radius + shell.frontArch() + 0.3F;
        List<Float> cuts = new ArrayList<>();
        this.hood.cuts(cuts);
        this.roof.cuts(cuts);
        this.side.cuts(cuts);
        if (lean != 0.0F) {
            cuts.addAll(List.of(leanFrom, leanTo));
        }
        if (back != 0.0F) {
            cuts.addAll(List.of(backFrom, backTo));
        }
        this.cuts = List.copyOf(cuts);
        this.isPlain = this.hood.isFlat() && this.roof.isFlat() && this.side.isFlat() && lean == 0.0F && back == 0.0F;
    }

    /** How far behind the cowl a windshield that leans further back leaves what's there as it was: at the back of the driver's door. */
    private static float leanRoom(FrameKind cabin) {
        return cabin.type.isBusFrame() ? cabin.posts[1][2] - cabin.cowl - 0.6F : cabin.doorway[1] - 1.4F;
    }

    // ---------------------------------------------------------------- the dots there are

    /** Whether there's such a dot at all on one with that nose, cabin and tail. */
    public static boolean has(CarType nose, CarType cabin, CarType tail, Line line) {
        return switch (line) {
            case HOOD_TIP, HOOD_MIDDLE -> !FrameDesign.isFlat(nose);
            // (There's nothing halfway along a cab.)
            case ROOF_MIDDLE, SIDE_MIDDLE -> cabin.isBusFrame();
            case SIDE_TAIL, LEAN_BACK -> tail.isBusFrame();
            default -> true;
        };
    }

    /** Whether there's anything there for a dot to bend: behind the cab of a big rig, only if there's room for a sleeper. */
    public boolean bends(Line line) {
        return line != Line.ROOF_BEHIND && line != Line.ROOF_TAIL || !shell.design.tail.isRigFrame() || shell.sleeper() > 0.0F;
    }

    /** How far back from the car's middle a dot is. */
    public float where(Line line) {
        FrameDesign design = shell.design;
        boolean rig = design.tail.isRigFrame();
        return switch (line) {
            case HOOD_TIP, SIDE_TIP -> shell.front;
            case HOOD_MIDDLE -> shell.front + (shell.cowl - shell.front) * 0.52F;
            case ROOF_FRONT, LEAN_FRONT -> shell.cowl + SCREEN;
            case SIDE_FRONT -> shell.cowl;
            case ROOF_MIDDLE, SIDE_MIDDLE -> (shell.cowl + SCREEN + shell.bulkhead) / 2.0F;
            case ROOF_CABIN, SIDE_CABIN -> shell.bulkhead;
            case ROOF_BEHIND -> rig ? shell.bulkhead + SLEEPER * 0.45F : (shell.bulkhead + shell.back) / 2.0F;
            case ROOF_TAIL -> rig ? shell.bulkhead + SLEEPER : shell.back;
            default -> shell.back;
        };
    }

    /** Where that dot is on the body: how far out for one that's seen from above, or how high; and how far back. */
    public float[] dot(Line line) {
        float z = where(line);
        if (line.isSide()) {
            return new float[] {shell.width + side.at(z), z};
        }
        if (line.isHood()) {
            return new float[] {top(z) + hood.at(z), z};
        }
        return switch (line) {
            case LEAN_FRONT -> new float[] {shell.roof + roof.at(z), z + lean};
            case LEAN_BACK -> new float[] {shell.roof + roof.at(z), z + back};
            default -> new float[] {shell.roof + roof.at(z), z};
        };
    }

    /** The least and the most a dot can be moved by, in half pixels, on one of {@code sizes}. */
    static int[] range(CarType noses, CarType cabins, CarType tails, int[] sizes, Line line) {
        if (!has(noses, cabins, tails, line)) {
            return new int[2];
        }
        FrameKind cabin = FrameKind.of(cabins);
        float glass = sizes[Size.GLASS.at()] / FrameDesign.HALF;
        float belt = sizes[Size.BELT.at()] / FrameDesign.HALF;
        return switch (line) {
            case HOOD_TIP -> new int[] {-(int) (Math.max(0.0F, 4.6F + belt) * 2.0F), 14};
            case HOOD_MIDDLE -> new int[] {-(int) (Math.max(0.0F, 2.4F + belt) * 2.0F), 12};
            case ROOF_FRONT, ROOF_MIDDLE, ROOF_CABIN, ROOF_BEHIND, ROOF_TAIL -> {
                float hips = cabin.upright.getFirst()[1];
                float over = cabin.roof + belt + glass - hips - SITS;
                yield new int[] {-(int) (Math.clamp(over, 0.0F, 9.0F) * 2.0F), line == Line.ROOF_FRONT || cabin.type.isBusFrame() ? 16 : 28};
            }
            case SIDE_TIP -> new int[] {-10, 4};
            case SIDE_FRONT, SIDE_MIDDLE -> new int[] {-5, 5};
            case SIDE_CABIN -> new int[] {-5, tails.isRigFrame() ? 3 : 5};
            case SIDE_TAIL -> new int[] {-10, 4};
            case LEAN_FRONT -> new int[] {-7, (int) ((leanRoom(cabin) - SCREEN) * 0.55F * 2.0F)};
            case LEAN_BACK -> new int[] {-16, 8};
            case SHARP -> new int[] {0, 1};
        };
    }

    // ---------------------------------------------------------------- what they do

    /** How high the hood would be there. */
    private float top(float z) {
        float t = Math.clamp((z - shell.front) / Math.max(1.0F, shell.cowl - shell.front), 0.0F, 1.0F);
        float tip = shell.hoodTip();
        return tip + (shell.belt - tip) * t;
    }

    /** How much higher its hood is at the grille than it'd be. */
    float hood(float z) {
        return hood.at(z);
    }

    /** How much higher than it'd be its roof is, {@code z} back from its middle. */
    public float roof(float z) {
        return roof.at(z);
    }

    /** And how much wider it is, each way. */
    public float side(float z) {
        return side.at(z);
    }

    /** How much higher and wider the most of it is. */
    float highest() {
        return roof.most();
    }

    /** How much lower than it'd be the lowest of it is over anybody's head. */
    float lowest() {
        float low = Float.MAX_VALUE;
        for (float z = shell.cowl + SCREEN; z < (shell.design.tail.isBusFrame() ? shell.back : shell.bulkhead) + 0.5F; z += 1.0F) {
            low = Math.min(low, roof.at(z));
        }
        return low;
    }

    float widest() {
        return side.most();
    }

    /** How far round it all is, 0 to 1: a low nose, a windshield that's laid back and a back that's drawn in all let the wind by. */
    public double slips() {
        FrameDesign design = shell.design;
        double front = Math.clamp(-side.at(shell.front) / 5.0, -0.4, 1.0) * 0.3 + Math.clamp(lean / 5.0, -0.6, 1.0) * 0.35
                + (FrameDesign.isFlat(design.nose) ? 0.0 : Math.clamp(-hood.at(shell.front) / 4.6, -0.6, 1.0) * 0.15);
        double rear = design.tail.isRigFrame() ? 0.0 : Math.clamp(-side.at(shell.back) / 5.0, -0.4, 1.0) * 0.15 + Math.clamp((-roof.at(shell.back) - back * 0.4) / 8.0, -0.4, 1.0) * 0.2;
        // (A roof that climbs to the top of a trailer behind it does as much as a deflector.)
        double climbs = !design.tail.isRigFrame() ? 0.0 : Math.clamp((roof.at(shell.bulkhead + SLEEPER) - roof.at(shell.cowl + SCREEN)) / 12.0, 0.0, 1.0) * 0.2;
        return Math.clamp(front + rear + climbs, -0.4, 1.0);
    }

    /** Puts a point of the body, where it is by its sizes, where it is by its lines. */
    void bend(float[] at) {
        if (isPlain) {
            return;
        }
        float y = at[1];
        float z = at[2];
        boolean ahead = z < shell.cowl && !FrameDesign.isFlat(shell.design.nose);
        at[0] = at[0] * (1.0F + side.at(z) / shell.width);
        if (ahead) {
            float over = hood.at(z);
            at[1] = y + over * Math.clamp((y - shoulder) / Math.max(1.0F, top(z) - shoulder), 0.0F, 1.0F);
        } else {
            float low = shell.belt + 0.9F;
            at[1] = y + roof.at(z) * Math.clamp((y - low) / Math.max(1.0F, shell.eave - low), 0.0F, 1.0F);
        }
        if (lean != 0.0F && z < leanTo && !(ahead && z < shell.cowl - 2.0F)) {
            at[2] += lean * up(y) * Math.clamp((leanTo - z) / (leanTo - leanFrom), 0.0F, 1.0F);
        }
        if (back != 0.0F && z > backFrom) {
            at[2] += back * up(y) * Math.clamp((z - backFrom) / (backTo - backFrom), 0.0F, 1.0F);
        }
    }

    private float up(float y) {
        return Math.clamp((y - shell.belt) / Math.max(1.0F, shell.roof - shell.belt), 0.0F, 1.0F);
    }

    /** Where a line of it is, for drawing it: every pixel or so from one end to the other, {how high or how far out, how far back}. */
    public List<float[]> trace(boolean above, @Nullable Boolean ofHood) {
        List<float[]> out = new ArrayList<>();
        float from = above ? shell.front : Boolean.TRUE.equals(ofHood) ? shell.front : shell.cowl + SCREEN;
        float to = above ? shell.design.tail.isRigFrame() ? shell.bulkhead : shell.back : Boolean.TRUE.equals(ofHood) ? shell.cowl : shell.design.tail.isRigFrame() ? shell.bulkhead + (shell.sleeper() > 0.0F ? SLEEPER : 0.0F) : shell.back;
        int n = Math.max(2, Math.round(to - from));
        for (int i = 0; i <= n; i++) {
            float z = from + (to - from) * i / n;
            out.add(new float[] {above ? shell.width + side.at(z) : Boolean.TRUE.equals(ofHood) ? top(z) + hood.at(z) : shell.roof + roof.at(z), z});
        }
        return out;
    }
}
