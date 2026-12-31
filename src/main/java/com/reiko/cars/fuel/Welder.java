package com.reiko.cars.fuel;

import java.util.ArrayList;
import java.util.List;

/**
 * Finding the holes in a tank that's just been welded up. It's held under water in a trough, and wherever a weld's missed there are bubbles coming out; a dab of the
 * torch on the very spot closes it. A dab anywhere else does no harm but to look at.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class Welder {
    /** A hole {@code across} from the left and {@code down} from the top, both 0 to 1, and how often it bubbles. */
    public record Hole(double across, double down, int beat) {
    }

    /** How many dabs there's rod for. */
    public static final int MOST = 24;
    /** How near a dab has to be, as a share of how wide the tank is. */
    public static final double NEAR = 0.05;
    private static final int STEPS = 1000;

    private Welder() {
    }

    /** Where there are holes in a tank with that many baffles, {@code tall} as a share of how wide it is: they're all along its seams, and never two on top of each other. */
    public static List<Hole> holes(long seed, int baffles, double tall) {
        List<Hole> out = new ArrayList<>();
        long mixed = seed;
        mixed = next(mixed);
        int count = 3 + (int) (mixed >>> 40 & 1) + (baffles > 1 ? 1 : 0);
        for (int go = 0; go < 200 && out.size() < count; go++) {
            mixed = next(mixed);
            double along = (mixed >>> 20 & 0xFFFF) / 65536.0;
            int side = (int) ((mixed >>> 40 & 0xFFFF) % (4 + 2 * baffles)); // (the long ones are twice as likely)
            double x;
            double y;
            if (side < 2) {
                x = 0.04 + 0.92 * along;
                y = side == 0 ? 0.0 : 1.0;
            } else if (side < 4) {
                x = side == 2 ? 0.0 : 1.0;
                y = 0.08 + 0.84 * along;
            } else {
                x = (1.0 + (side - 4) / 2) / (baffles + 1.0);
                y = 0.08 + 0.84 * along;
            }
            Hole hole = new Hole(x, y, 26 + (int) (mixed >>> 8 & 31));
            if (out.stream().allMatch(other -> away(other, hole.across, hole.down, tall) > NEAR * 3.2)) {
                out.add(hole);
            }
        }
        return out;
    }

    private static long next(long seed) {
        long mixed = (seed ^ seed >>> 31) * 0x9E3779B97F4A7C15L + 0x632BE59BD9B4E019L;
        mixed = (mixed ^ mixed >>> 29) * 0xBF58476D1CE4E5B9L;
        return mixed ^ mixed >>> 32;
    }

    private static double away(Hole hole, double across, double down, double tall) {
        return Math.hypot(hole.across - across, (hole.down - down) * tall);
    }

    /** A dab of the torch, as one number. */
    public static int dab(double across, double down) {
        return (int) Math.round(Math.clamp(across, 0.0, 1.0) * STEPS) * 1024 + (int) Math.round(Math.clamp(down, 0.0, 1.0) * STEPS);
    }

    public static double across(int dab) {
        return (dab >> 10) / (double) STEPS;
    }

    public static double down(int dab) {
        return (dab & 1023) / (double) STEPS;
    }

    /** What's left of the {@code holes} after all these {@code dabs}: each closes the nearest one, if it's near enough. */
    public static List<Hole> after(List<Hole> holes, List<Integer> dabs, double tall) {
        List<Hole> left = new ArrayList<>(holes);
        for (int i = 0; i < Math.min(MOST, dabs.size()); i++) {
            Hole nearest = null;
            for (Hole hole : left) {
                double away = away(hole, across(dabs.get(i)), down(dabs.get(i)), tall);
                if (away <= NEAR && (nearest == null || away < away(nearest, across(dabs.get(i)), down(dabs.get(i)), tall))) {
                    nearest = hole;
                }
            }
            left.remove(nearest);
        }
        return left;
    }

    /** How well that's been welded: with nothing left to bubble it's tight, and with not a dab gone to waste either it's as good as anybody could make it. */
    public static TankShape.Weld judge(List<Hole> holes, List<Integer> dabs, double tall) {
        return !after(holes, dabs, tall).isEmpty() ? TankShape.Weld.LEAKS : dabs.size() <= holes.size() ? TankShape.Weld.FINE : TankShape.Weld.GOOD;
    }
}
