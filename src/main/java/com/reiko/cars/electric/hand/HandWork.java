package com.reiko.cars.electric.hand;

import net.minecraft.util.Mth;

/**
 * Something being made by hand at a {@link HandBench}, twenty steps to a second. What's done is sent on, a byte for every step, and the server does the same over again, so
 * both have it come out the same.
 */
public abstract class HandWork {
    /** More steps than anybody needs: two minutes. */
    public static final int LONGEST = 2400;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is: whether the button's down, and in the rest of it how high the hand is, 0 to {@link #HIGH}; or this, for whatever there is to do besides. */
    public static final int DOWN = 128;
    public static final int HIGH = 100;
    public static final int NEXT = 127;

    protected final int seed;
    private int steps;
    protected boolean over;
    protected boolean used;

    protected HandWork(HandDesign design) {
        seed = design.code().hashCode() * 31 + 17;
    }

    /** One that's been done as {@code trace} says. */
    public static HandWork of(HandDesign design, byte[] trace) {
        HandWork out = design.work();
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    public static int input(boolean down, float high) {
        return (down ? DOWN : 0) | Mth.clamp(Math.round(high * HIGH), 0, HIGH);
    }

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}. */
    public final void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean next = (input & 255) == NEXT;
        go((input & DOWN) != 0, next, next ? -1.0F : Math.min(1.0F, (input & 127) / (float) HIGH));
    }

    /** One step of it. {@code hand} is how high the hand is, 0 to 1, or less than nothing if that isn't to be said. */
    protected abstract void go(boolean down, boolean next, float hand);

    public final boolean isOver() {
        return over || steps >= LONGEST;
    }

    /** Whether any of what it's made of is used by now, and there's no getting it back. */
    public final boolean isUsed() {
        return used;
    }

    public final int steps() {
        return steps;
    }

    /** What it's at, as the end of a language key; and how many times that's to be done, and which it's on, from 1. */
    public abstract String stage();

    public abstract int rounds();

    public abstract int round();

    /** What's taken off for each of {@link #names}. */
    protected abstract float[] faults();

    /** What there is to do wrong, as ends of language keys. */
    protected abstract String[] names();

    /** How it's come out, {@link #WORST} to 100. */
    public final int score() {
        float score = 100.0F;
        for (float fault : faults()) {
            score -= fault;
        }
        return Mth.clamp(Math.round(score), WORST, 100);
    }

    /** What was the most wrong with it, as the end of a language key; "good" for nothing much. */
    public final String verdict() {
        float[] much = faults();
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 5.0F ? "good" : names()[most];
    }

    /** What somebody who's done it a hundred times would do now. (For pictures of it, and for tests.) */
    public abstract int practiced();

    protected static float smooth(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** Some number for {@code which} thing of its sort in this one, 0 to 1: always the same. */
    protected final float some(int which) {
        int h = (seed ^ which * 0x9E3779B1) * 1274126177;
        return ((h ^ h >>> 15) & 0xFFFF) / 65535.0F;
    }

    /** Something that's to be kept hot for a while, and no hotter: varnish, glue, or a sleeve that has to grow before it goes on. */
    public static final class Oven {
        /** How hot it should be, from and to. */
        public static final float LOW = 1.0F;
        public static final float HIGH = 1.16F;
        /** How long it's to be like that, in steps. */
        private static final float LONG = 46.0F;

        private float heat;
        private float set;
        private float scorched;
        private float cold;

        void step(boolean down) {
            heat += down ? (1.62F - heat) * 0.021F : -heat * 0.0065F;
            if (heat >= LOW) {
                set = Math.min(1.0F, set + 1.0F / LONG);
            } else if (set > 0.0F) {
                cold += 1.0F / LONG;
            }
            scorched += Math.max(0.0F, heat - HIGH);
        }

        public float heat() {
            return heat;
        }

        /** How much of the time it needs it's had, 0 to 1. */
        public float set() {
            return set;
        }

        boolean isDone() {
            return set >= 1.0F;
        }

        float scorched() {
            return Math.min(24.0F, scorched * 9.0F);
        }

        float cooled() {
            return Math.min(12.0F, cold * 14.0F);
        }

        boolean practiced() {
            return heat < 1.075F;
        }
    }
}
