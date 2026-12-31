package com.reiko.cars.cooling;

import java.util.List;

/**
 * Soldering the tubes of a radiator's core into the plate at the end of it. There's a row of them, each a bit thicker or thinner than the next. A torch held on one
 * warms it, and the two next to it; take it away, and solder goes in if it's hot enough to melt some. Too cold and it only sits there in a lump, too hot and it runs
 * straight out again. It cools whenever the torch is somewhere else. All of it's worked out from how long the torch was held where, so whoever's at the bench and
 * the server see the same.
 */
public final class Soldering {
    /** How many tubes there are on the bench. */
    public static final int TUBES = 8;
    /** How many times there's gas in the torch for. */
    public static final int MOST = 24;
    /** The heat that solder's right at, in degrees C over the room's; how far off it can be and still go in; and to be as good as anybody could do it. */
    public static final double RIGHT = 250.0;
    public static final double GOOD = 38.0;
    public static final double FINE = 17.0;
    /** Past this, what was in there already runs out again. */
    public static final double RUNS = 330.0;
    private static final int LONG = 1023;
    /** How fast the torch warms one in a tick, and how much of that the ones beside it get; and the share of what it has that each loses. */
    private static final double TORCH = 7.6;
    private static final double BESIDE = 0.30;
    private static final double COOLS = 0.010;

    private Soldering() {
    }

    /** Held on {@code tube} for so many {@code ticks}, after so many with it nowhere near any of them. */
    public static int hold(int tube, int waited, int ticks) {
        return tube | Math.clamp(waited, 0, LONG) << 3 | Math.clamp(ticks, 1, LONG) << 13;
    }

    /** How quickly {@code tube} warms up, against an ordinary one: the same for the same {@code seed}. */
    static double thin(long seed, int tube) {
        long mixed = (seed ^ seed >>> 31) + tube * 0x9E3779B97F4A7C15L;
        mixed = (mixed ^ mixed >>> 29) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ mixed >>> 32) * 0x94D049BB133111EBL;
        return 0.78 + ((mixed ^ mixed >>> 31) >>> 40 & 0xFFFF) / 65535.0 * 0.44;
    }

    /** How a tube's joint is: bare, not hot enough when the solder went on, just right, near enough, or so hot that it all ran out. */
    public enum Joint {
        BARE, COLD, FINE, GOOD, BURNED;

        public boolean isTight() {
            return this == FINE || this == GOOD;
        }
    }

    /** All of them, as they are after what's been done so far. */
    public static final class Row {
        public final double[] heat = new double[TUBES];
        public final Joint[] joints = new Joint[TUBES];
        private final long seed;

        public Row(long seed) {
            this.seed = seed;
            java.util.Arrays.fill(joints, Joint.BARE);
        }

        /** One tick, with the torch on {@code tube}, or on none of them if that's -1. */
        public void tick(int tube) {
            for (int i = 0; i < TUBES; i++) {
                heat[i] -= heat[i] * COOLS;
                double gets = i == tube ? 1.0 : Math.abs(i - tube) == 1 && tube >= 0 ? BESIDE : 0.0;
                heat[i] += TORCH * gets * thin(seed, i) * (1.0 - heat[i] / 700.0);
                if (heat[i] > RUNS && joints[i] != Joint.BARE) {
                    joints[i] = Joint.BURNED;
                }
            }
        }

        /** The torch comes off {@code tube}, and the solder goes on. */
        public void feed(int tube) {
            joints[tube] = judge(heat[tube]);
        }

        public boolean isDone() {
            return java.util.Arrays.stream(joints).noneMatch(joint -> joint == Joint.BARE);
        }

        public CoolSizes.Solder solder() {
            boolean fine = true;
            for (Joint joint : joints) {
                if (!joint.isTight()) {
                    return CoolSizes.Solder.LEAKS;
                }
                fine &= joint == Joint.FINE;
            }
            return fine ? CoolSizes.Solder.FINE : CoolSizes.Solder.GOOD;
        }
    }

    public static Joint judge(double heat) {
        double off = Math.abs(heat - RIGHT);
        return off <= FINE ? Joint.FINE : off <= GOOD ? Joint.GOOD : heat < RIGHT ? Joint.COLD : Joint.BURNED;
    }

    /** What's come of all these {@code holds}. */
    public static Row after(long seed, List<Integer> holds) {
        Row row = new Row(seed);
        for (int i = 0; i < Math.min(MOST, holds.size()); i++) {
            int hold = holds.get(i);
            int tube = hold & 7;
            for (int tick = hold >> 3 & LONG; tick > 0; tick--) {
                row.tick(-1);
            }
            for (int tick = hold >> 13 & LONG; tick > 0; tick--) {
                row.tick(tube);
            }
            row.feed(tube);
        }
        return row;
    }
}
