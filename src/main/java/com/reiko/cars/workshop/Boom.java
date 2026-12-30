package com.reiko.cars.workshop;

import com.reiko.cars.custom.CustomPart;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How a truck's crane bends to put its hook somewhere. All in the model's pixels: {@code base} is how far the end of its boom is from
 * what it's hinged on with nothing let out, and {@code out} how much further that goes, in {@code stages} pieces one inside another.
 * One with an elbow has an {@code arm} up to that, and a {@code jib} from there on, which is what lets out. (The shapes are in
 * tools/models/custom_workshop.py, which has the same numbers.)
 */
public record Boom(float base, float out, int stages, float arm, float jib) {
    /** How high over the box what a crane's hinged on is; and how far over the arm its jib lies when it's folded. */
    public static final float PIVOT = 7.6F;
    public static final float JIB = 2.7F;

    private static final Boom DAVIT = new Boom(16.6F, 24.0F, 2, 0.0F, 0.0F);
    private static final Boom ELECTRIC = new Boom(18.0F, 30.0F, 2, 0.0F, 0.0F);
    private static final Boom TELESCOPIC = new Boom(19.6F, 47.0F, 3, 0.0F, 0.0F);
    private static final Boom KNUCKLE = new Boom(17.8F, 33.0F, 2, 16.0F, 17.8F);

    /** How steep it goes and how flat it likes to be, in degrees; and how far it bends at its elbow, at least and at most, between its two halves. */
    private static final float STEEPEST = 78.0F;
    private static final float LIKES = 24.0F;
    private static final float SHARPEST = 34.0F;
    private static final float STRAIGHTEST = 165.0F;
    private static final float EASY = 118.0F;

    /** How it's bent: which way it's turned, and how far up it is, in degrees; how far its jib's come round from lying along its arm; and how much is let out. */
    public record Pose(float turn, float lift, float elbow, float reach) {
        public static final Pose STOWED = new Pose(0.0F, 0.0F, 0.0F, 0.0F);
    }

    public static Boom of(CustomPart crane) {
        return crane.stat("davit") > 0.0F ? DAVIT : crane.is("crane_knuckle") ? KNUCKLE : crane.is("crane_telescopic") ? TELESCOPIC : ELECTRIC;
    }

    /** Where the rope comes off it, with it folded away: how high over its foot, and how far back of it (it's ahead, so that's less than 0, but on one with an elbow). */
    public float[] end() {
        return jib > 0.0F ? new float[] {PIVOT + JIB, jib - arm} : new float[] {PIVOT, -base};
    }

    /** From the pin to the elbow, and how far over a level arm that is, in degrees. */
    private double upper() {
        return Math.sqrt(arm * arm + JIB * JIB);
    }

    private double cocked() {
        return Math.toDegrees(Math.atan2(JIB, arm));
    }

    /** The furthest off, in pixels, its end can be from what it's hinged on. */
    public double furthest() {
        return jib > 0.0F ? span(jib + out, STRAIGHTEST) : base + out;
    }

    private double nearest() {
        return jib > 0.0F ? span(jib, SHARPEST) : base;
    }

    /** How far apart its two ends are with that much jib, bent that much. */
    private double span(double length, double degrees) {
        double a = upper();
        return Math.sqrt(a * a + length * length - 2.0 * a * length * Math.cos(Math.toRadians(degrees)));
    }

    /** Whether its end can be {@code away} pixels off sideways, and {@code up} or more over what it's hinged on. */
    public boolean reaches(double away, double up) {
        return pose(0.0F, away, up) != null;
    }

    /**
     * How it bends to have its end {@code away} pixels off, and at least {@code up} over its pin: higher where that's too near for it, or
     * so that it isn't laid out flat for no reason. Null if it doesn't reach.
     */
    @Nullable
    public Pose pose(float turn, double away, double up) {
        double most = furthest();
        if (Math.hypot(away, up) > most) {
            return null;
        }
        double high = Math.max(up, Math.min(away * Math.tan(Math.toRadians(LIKES)), Math.sqrt(Math.max(0.0, most * most * 0.96 - away * away))));
        double least = nearest();
        if (Math.hypot(away, high) < least) {
            high = Math.sqrt(least * least - away * away);
        }
        double steepest = Math.tan(Math.toRadians(STEEPEST));
        if (high > away * steepest && jib <= 0.0F) {
            return null; // (it's right on top of it)
        }
        double d = Math.hypot(away, high);
        double angle = Math.toDegrees(Math.atan2(high, away));
        if (jib <= 0.0F) {
            return new Pose(turn, (float) angle, 0.0F, (float) (d - base));
        }
        // As much jib as leaves it comfortably bent, and then bent as much as that takes.
        double a = upper();
        double cos = Math.cos(Math.toRadians(EASY));
        double wants = a * cos + Math.sqrt(Math.max(0.0, a * a * cos * cos - a * a + d * d));
        double length = Mth.clamp(wants, jib, jib + out);
        double between = Math.toDegrees(Math.acos(Mth.clamp((a * a + length * length - d * d) / (2.0 * a * length), -1.0, 1.0)));
        double over = Math.toDegrees(Math.acos(Mth.clamp((a * a + d * d - length * length) / (2.0 * a * d), -1.0, 1.0)));
        double lift = angle + over - cocked();
        // The jib points down from the elbow by as much as it's bent there.
        double jibbed = angle + over - (180.0 - between);
        return new Pose(turn, (float) lift, (float) (180.0 - jibbed + lift), (float) (length - jib));
    }

    /** The same, as near as it can get if it doesn't reach that far. */
    public Pose towards(float turn, double away, double up) {
        double most = furthest() * 0.985;
        double high = Math.min(Math.max(up, 4.0), most * 0.9);
        double off = Mth.clamp(away, high / Math.tan(Math.toRadians(STEEPEST - 2.0)), Math.sqrt(most * most - high * high));
        off = Math.max(off, nearest() * 0.35);
        Pose pose = pose(turn, off, high);
        return pose == null ? new Pose(turn, 45.0F, jib > 0.0F ? 100.0F : 0.0F, 0.0F) : pose;
    }
}
