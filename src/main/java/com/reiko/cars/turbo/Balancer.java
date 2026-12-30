package com.reiko.cars.turbo;

import java.util.List;

/**
 * Balancing a wheel by hand. One that's just been cut is heavier on one side than on the others; left to roll on its shaft, it stops with that side down, and
 * a touch of a grinder there takes a little off. What's left after some of that is what it shakes with at a hundred thousand revs.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class Balancer {
    /** Grams off for each go with the grinder: a proper one, or only a touch. */
    public static final double BITE = 0.20;
    public static final double TOUCH = 0.05;
    /** Added to a go's angle, in degrees, for one that was only a touch. */
    public static final int LIGHT = 1000;
    /** How many goes there's metal for. */
    public static final int MOST = 40;
    /** Grams out that it can be, and still be well balanced; and as good as anybody could get it. */
    public static final double GOOD = 0.30;
    public static final double DEAD = 0.09;

    private Balancer() {
    }

    /** How a wheel comes off the lathe: which way its heavy side is and how heavy that is, as grams to the right and grams up. The same for the same {@code seed}. */
    public static double[] start(long seed) {
        long mixed = (seed ^ seed >>> 31) * 0x9E3779B97F4A7C15L;
        mixed = (mixed ^ mixed >>> 29) * 0xBF58476D1CE4E5B9L;
        mixed ^= mixed >>> 32;
        double angle = (mixed & 0xFFFF) / 65536.0 * Math.PI * 2.0;
        double grams = 1.1 + (mixed >>> 16 & 0xFFFF) / 65536.0 * 1.0;
        return new double[] {Math.cos(angle) * grams, Math.sin(angle) * grams};
    }

    /** What's left of that after {@code goes} with the grinder. */
    public static double[] after(long seed, List<Integer> goes) {
        double[] out = start(seed);
        for (int i = 0; i < Math.min(MOST, goes.size()); i++) {
            grind(out, goes.get(i));
        }
        return out;
    }

    /** One more go. */
    public static void grind(double[] left, int go) {
        double angle = Math.toRadians(go % LIGHT);
        double off = go >= LIGHT ? TOUCH : BITE;
        left[0] -= Math.cos(angle) * off;
        left[1] -= Math.sin(angle) * off;
    }

    /** How far out it is, in grams. */
    public static double out(double[] left) {
        return Math.hypot(left[0], left[1]);
    }

    public static Sizes.Balanced judge(double grams) {
        return grams <= DEAD ? Sizes.Balanced.DEAD : grams <= GOOD ? Sizes.Balanced.GOOD : Sizes.Balanced.ROUGH;
    }
}
