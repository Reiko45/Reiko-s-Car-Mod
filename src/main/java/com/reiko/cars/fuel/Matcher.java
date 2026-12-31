package com.reiko.cars.fuel;

import java.util.List;

/**
 * Matching a set of injectors by hand. They all spray into a row of glass tubes for the same time, and no two tubes come up alike; a turn on an injector's
 * adjuster lets a little more or a little less by, and then there's nothing for it but to run them again. No two adjusters are quite as coarse, either.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class Matcher {
    /** How many tubes there are on the bench. */
    public static final int TUBES = 6;
    /** How many turns there's thread for, on all of them together. */
    public static final int MOST = 150;
    /** How far apart the fullest and the emptiest can be, in hundredths of what they should hold, to be well matched; and as good as anybody could get them. */
    public static final double GOOD = 4.0;
    public static final double DEAD = 1.5;

    private Matcher() {
    }

    /** What comes up in {@code tube} the first time, in hundredths of what it should: the same for the same {@code seed}. */
    static double start(long seed, int tube) {
        int bits = (int) (mix(seed + tube * 0x9E3779B97F4A7C15L) >>> 40 & 0xFFFF);
        double way = bits / 65535.0 * 2.0 - 1.0;
        return 100.0 + Math.copySign(2.0 + 8.0 * Math.abs(way), way);
    }

    /** What one turn on the adjuster of {@code tube}'s makes. */
    static double coarse(long seed, int tube) {
        return 0.8 + (mix(seed * 31L + tube) >>> 44 & 0xFFF) / 4095.0 * 0.5;
    }

    private static long mix(long seed) {
        long mixed = (seed ^ seed >>> 31) * 0x9E3779B97F4A7C15L;
        mixed = (mixed ^ mixed >>> 29) * 0xBF58476D1CE4E5B9L;
        return mixed ^ mixed >>> 32;
    }

    /** A turn on the adjuster of {@code tube}'s: up for more. */
    public static int turn(int tube, boolean up) {
        return tube * 2 + (up ? 1 : 0);
    }

    /** What comes up in each tube after all these {@code turns}. */
    public static double[] after(long seed, List<Integer> turns) {
        double[] out = new double[TUBES];
        for (int i = 0; i < TUBES; i++) {
            out[i] = start(seed, i);
        }
        for (int i = 0; i < Math.min(MOST, turns.size()); i++) {
            int tube = Math.floorMod(turns.get(i) >> 1, TUBES);
            out[tube] += coarse(seed, tube) * ((turns.get(i) & 1) == 1 ? 1.0 : -1.0);
        }
        return out;
    }

    /** How far apart the fullest and the emptiest are. */
    public static double apart(double[] tubes) {
        double most = tubes[0];
        double least = tubes[0];
        for (double tube : tubes) {
            most = Math.max(most, tube);
            least = Math.min(least, tube);
        }
        return most - least;
    }

    public static FuelSizes.Matched judge(double apart) {
        return apart <= DEAD ? FuelSizes.Matched.DEAD : apart <= GOOD ? FuelSizes.Matched.GOOD : FuelSizes.Matched.ROUGH;
    }
}
