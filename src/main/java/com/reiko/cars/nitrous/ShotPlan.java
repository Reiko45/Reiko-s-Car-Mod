package com.reiko.cars.nitrous;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a controller's set to do when the driver asks for nitrous: spray only between {@code from} and {@code to}, which are twentieths of the engine's redline; hold
 * the second and the third stage back for so many quarters of a second after the first; and with one that can, open each of them up from {@code start} (a number on
 * its list) to all it has over {@code ramp} half seconds. It's all kept in one number, in {@link Fitted#setting}.
 */
public record ShotPlan(int from, int to, int second, int third, int ramp, int start) {
    /** How much of a stage it can start with: a tenth, up to all of it. */
    public static final double[] STARTS = {0.1, 0.2, 0.3, 0.4, 0.5, 0.65, 0.8, 1.0};
    public static final int LATEST = 15;
    public static final int SLOWEST = 7;
    public static final int REDLINE = 20;
    /** What a button does: all of it, at once, whatever the engine's up to. */
    public static final ShotPlan BUTTON = new ShotPlan(0, REDLINE + 1, 0, 0, 0, STARTS.length - 1);
    /** What a controller comes set to, and one that can do it gently. */
    private static final ShotPlan STAGED = new ShotPlan(10, REDLINE, 4, 8, 0, STARTS.length - 1);
    private static final ShotPlan GENTLE = new ShotPlan(9, REDLINE, 4, 8, 2, 2);
    /** Ticks to a quarter of a second, and to half of one. */
    public static final int QUARTER = 5;
    public static final int HALF = 10;
    private static final int SET = 1 << 24;

    public ShotPlan {
        from = Mth.clamp(from, 0, REDLINE - 2);
        to = Mth.clamp(to, from + 1, REDLINE + 1);
        second = Mth.clamp(second, 0, LATEST);
        third = Mth.clamp(third, 0, LATEST);
        ramp = Mth.clamp(ramp, 0, SLOWEST);
        start = Mth.clamp(start, 0, STARTS.length - 1);
    }

    public static ShotPlan of(@Nullable Fitted controller) {
        return controller == null ? BUTTON : of(controller.part(), controller.setting());
    }

    public static ShotPlan of(Build build) {
        return of(build.get(PartSlot.NITROUS_CONTROLLER));
    }

    public static ShotPlan of(CustomPart controller, int setting) {
        if (controller.stat("window") <= 0.0F) {
            return BUTTON;
        }
        boolean ramps = controller.stat("ramps") > 0.0F;
        if (!isSet(setting)) {
            return ramps ? GENTLE : STAGED;
        }
        return new ShotPlan(setting & 31, setting >> 5 & 31, setting >> 10 & 15, setting >> 14 & 15, ramps ? setting >> 18 & 7 : 0, ramps ? setting >> 21 & 7 : STARTS.length - 1);
    }

    public static boolean isSet(int setting) {
        return (setting & SET) != 0;
    }

    public int setting() {
        return SET | from | to << 5 | second << 10 | third << 14 | ramp << 18 | start << 21;
    }

    /** With one of its numbers changed, as the record has them in order. */
    public ShotPlan with(int which, int to) {
        return new ShotPlan(which == 0 ? to : from, which == 1 ? to : this.to, which == 2 ? to : second, which == 3 ? to : third, which == 4 ? to : ramp, which == 5 ? to : start);
    }

    public int get(int which) {
        return switch (which) {
            case 0 -> from;
            case 1 -> to;
            case 2 -> second;
            case 3 -> third;
            case 4 -> ramp;
            default -> start;
        };
    }

    /** Whether it sprays with the engine turning at {@code share} of its redline. */
    public boolean allows(double share) {
        return share >= from / (double) REDLINE - 1.0E-6 && (to > REDLINE || share <= to / (double) REDLINE + 0.02);
    }

    /** How many ticks after the first stage number {@code stage} goes off. */
    public int waits(int stage) {
        return stage == 0 ? 0 : (stage == 1 ? second : Math.max(second, third)) * QUARTER;
    }

    /** How much of stage {@code stage} there is, {@code ticks} after the first one went off. */
    public double opens(int stage, double ticks) {
        double since = ticks - waits(stage);
        if (since < 0.0) {
            return 0.0;
        }
        return ramp == 0 ? 1.0 : Math.min(1.0, STARTS[start] + (1.0 - STARTS[start]) * since / (ramp * HALF));
    }
}
