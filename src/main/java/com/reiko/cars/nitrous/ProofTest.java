package com.reiko.cars.nitrous;

import java.util.List;

/**
 * Finding out whether a bottle that's just been rolled is any good. It's filled with water and pumped up to nearly twice what it'll ever have in it; if it holds that,
 * it holds anything. The needle climbs quicker the longer the pump's kept at, and goes on a little after it's let go. Too little says nothing, and too much blows the
 * test disc: then it's all to do again.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class ProofTest {
    /** The pounds to the square inch it wants, how far off that's still good, and how far off nobody could tell; and where the disc goes. */
    public static final double MARK = 1800.0;
    public static final double GOOD = 60.0;
    public static final double FINE = 18.0;
    public static final double POPS = 1900.0;
    /** What the gauge goes to. */
    public static final double TOP = 2200.0;
    /** How many goes on the pump there are before the water's to be let out again, and the longest one, in ticks. */
    public static final int MOST = 6;
    public static final int LONGEST = 200;
    /** What a tick on the pump adds to begin with, how many ticks it takes for that to double, and for how many more it carries on. */
    private static final double PUMPS = 15.0;
    private static final double QUICKENS = 28.0;
    private static final double CARRIES = 2.5;

    private ProofTest() {
    }

    /** What a tick on the pump adds for a bottle that holds so many pounds: no two of them are quite the same. */
    private static double pumps(long seed, double pounds) {
        long mixed = (seed ^ seed >>> 31) * 0x9E3779B97F4A7C15L + 0x632BE59BD9B4E019L;
        double off = (mixed >>> 24 & 0xFFFF) / 65536.0;
        return PUMPS * (0.84 + 0.32 * off) / Math.pow(Math.max(1.0, pounds) / 10.0, 0.35);
    }

    /** How far {@code ticks} at the pump get it, with the handle still going down. */
    public static double pumped(long seed, double pounds, double ticks) {
        return pumps(seed, pounds) * (ticks + ticks * ticks / (2.0 * QUICKENS));
    }

    /** And how much further once it's let go. */
    public static double carries(long seed, double pounds, double ticks) {
        return pumps(seed, pounds) * (1.0 + ticks / QUICKENS) * CARRIES;
    }

    /** What the gauge says after all these {@code goes}, each so many ticks long. */
    public static double after(long seed, double pounds, List<Integer> goes) {
        double psi = 0.0;
        for (int go : goes) {
            psi += pumped(seed, pounds, go) + carries(seed, pounds, go);
        }
        return psi;
    }

    /** What that says of the bottle. */
    public static BottleShape.Tested judge(double psi) {
        double off = Math.abs(psi - MARK);
        return off <= FINE ? BottleShape.Tested.FINE : off <= GOOD ? BottleShape.Tested.GOOD : BottleShape.Tested.NEVER;
    }
}
