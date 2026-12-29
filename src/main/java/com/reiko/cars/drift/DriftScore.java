package com.reiko.cars.drift;

/**
 * What a run of drifts is worth. It counts up while the car's going sideways: by the block, more the further round it is and the faster it's
 * going. Every so many blocks of it, and every swing straight from one side to the other, multiplies the lot. Leave more than a moment
 * between two drifts and it's over, and banked; hit something, or spin right round, and it's lost. Once round in a circle is worth it; on and
 * on round the same way, less and less, until it's swung the other way.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class DriftScore {
    /** How far round (in degrees) is a drift, and how far is as far as it pays. */
    public static final double LEAST = 14.0;
    private static final double BEST = 50.0;
    /** The slowest that counts, in blocks a tick. */
    public static final double SLOWEST = 0.18;
    private static final double A_BLOCK = 10.0;
    /** Blocks of going sideways that put the multiplier up one, and the highest it goes. */
    private static final double FURTHER = 60.0;
    public static final int MOST = 8;
    /** Ticks after one drift for the next to count with it. */
    public static final int MOMENT = 30;
    /** Degrees of going round the same way that pay in full, and how many more until they don't pay at all. */
    private static final double ROUND = 400.0;
    private static final double AND_ROUND = 360.0;
    /** What's not worth mentioning. */
    public static final int LITTLE = 100;

    /** How it stands, or how it ended. */
    public enum State {
        NONE, DRIFTING, BETWEEN, BANKED, CRASHED, SPUN
    }

    private State state = State.NONE;
    private double points;
    private double blocks;
    private int links;
    /** Which way the last drift went: 1 with its nose to the left, -1 to the right. */
    private int side;
    private int moment;
    private int still;
    /** How far it's gone round since it last swung over, in degrees, and which way it was going last. */
    private double turned;
    private double heading;
    /** How the one before it came out, for the screen; and which one that was. */
    private State last = State.NONE;
    private int lastTotal;
    private boolean lastBest;
    private int runs;

    /**
     * A tick of driving: {@code moved} blocks toward {@code heading} (in degrees), pointed {@code angle} degrees round from that. True if a
     * run's just ended (see {@link #last}).
     */
    public boolean tick(double moved, double angle, double heading, boolean onGround) {
        if (moved < 0.01) {
            // Nothing heard from its driver this tick, or it's stopped.
            return running() && ++still > 4 && wait(1);
        }
        still = 0;
        double bend = (heading - this.heading) % 360.0;
        this.heading = heading;
        double round = Math.abs(angle);
        if (running() && round > Slide.SPUN + 5.0 && moved > SLOWEST) {
            return end(State.SPUN);
        }
        if (round < LEAST || round > Slide.SPUN + 5.0 || moved < SLOWEST || !onGround) {
            return running() && wait(1);
        }
        int way = angle > 0.0 ? 1 : -1;
        if (!running()) {
            points = blocks = 0.0;
            links = 0;
            turned = 0.0;
        } else if (way != side) {
            links++;
            turned = 0.0;
        } else {
            turned += bend > 180.0 ? bend - 360.0 : bend < -180.0 ? bend + 360.0 : bend;
        }
        side = way;
        state = State.DRIFTING;
        moment = 0;
        double fresh = Math.max(0.0, 1.0 - Math.max(0.0, Math.abs(turned) - ROUND) / AND_ROUND);
        blocks += moved * fresh;
        double far = Math.min(1.0, (round - LEAST) / (BEST - LEAST));
        double fast = Math.max(0.5, Math.min(1.6, moved / 0.7));
        points += moved * A_BLOCK * (0.3 + far) * fast * fresh;
        return false;
    }

    private boolean wait(int ticks) {
        state = State.BETWEEN;
        moment += ticks;
        return moment > MOMENT && end(State.BANKED);
    }

    /** It's over, and {@code how}: true if there was anything to it. */
    public boolean end(State how) {
        if (!running()) {
            return false;
        }
        int total = total();
        state = State.NONE;
        moment = still = 0;
        if (total < LITTLE) {
            points = 0.0;
            return false;
        }
        last = how;
        lastTotal = total;
        lastBest = false;
        runs++;
        return true;
    }

    /** It was their best yet. */
    void best() {
        lastBest = true;
    }

    /** Whether one's going on. */
    public boolean running() {
        return state != State.NONE;
    }

    public State state() {
        return state;
    }

    public int multiplier() {
        return Math.min(MOST, 1 + links + (int) (blocks / FURTHER));
    }

    /** How many times it's swung from one side to the other. */
    public int links() {
        return links;
    }

    public double blocks() {
        return blocks;
    }

    /** All of it, multiplied. */
    public int total() {
        return (int) Math.min(1.0E9, points * multiplier());
    }

    public State last() {
        return last;
    }

    public int lastTotal() {
        return lastTotal;
    }

    // ---- as it's sent to everyone in the car ----

    /** What's on the screen: how it's going, or how the last one went; {@code run} tells one from the next. */
    public record Shown(State state, int points, int multiplier, boolean best, int run) {
        public int total() {
            return (int) Math.min(1.0E9, (double) points * multiplier);
        }
    }

    /** All that in one number; 0 for nothing at all. */
    public long pack() {
        if (!running() && last == State.NONE) {
            return 0L;
        }
        boolean on = running();
        long shown = on ? (long) Math.min(1.0E9, points) : lastTotal;
        return shown | (long) (on ? multiplier() : 1) << 32 | (long) (on ? state : last).ordinal() << 40 | (!on && lastBest ? 1L << 44 : 0L) | (long) (runs & 0xFFFF) << 45;
    }

    public static Shown unpack(long packed) {
        State[] states = State.values();
        return new Shown(states[Math.min((int) (packed >> 40 & 15), states.length - 1)], (int) (packed & 0x7FFFFFFFL), Math.max(1, (int) (packed >> 32 & 255)),
                (packed & 1L << 44) != 0L, (int) (packed >> 45 & 0xFFFF));
    }

    /** What to call one worth {@code total}: 0 for nothing much, up to 5. */
    public static int rank(int total) {
        return total >= 50_000 ? 5 : total >= 20_000 ? 4 : total >= 8_000 ? 3 : total >= 3_000 ? 2 : total >= 1_000 ? 1 : 0;
    }
}
