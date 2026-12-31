package com.reiko.cars.bikeparts;

import net.minecraft.util.Mth;

/**
 * Making something at a Motorcycle Bench out of what it's drawn up as, twenty steps to a second. What whoever's at it does is sent on, a byte for every step, and
 * the server does the same over again, so both have it come out the same.
 */
public abstract sealed class BikeWork permits TankWork, BarsWork, SkinWork, SaddleWork {
    /** More steps than anybody needs: two minutes. */
    public static final int LONGEST = 2400;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is: whether the button's down, and in the rest of it where the hand is, 0 to {@link #HIGH}. */
    public static final int DOWN = 128;
    public static final int HIGH = 100;
    /** There's a moment between one thing and the next, to look at what's coming. */
    protected static final int PAUSE = 16;

    private int steps;
    protected int pause;

    public static int input(boolean down, float hand) {
        return (down ? DOWN : 0) | Mth.clamp(Math.round(hand * HIGH), 0, HIGH);
    }

    /** {@code design}'s, done as {@code trace} says. */
    public static BikeWork of(BikePartDesign design, byte[] trace) {
        BikeWork out = design.work();
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}. */
    public final void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean down = (input & DOWN) != 0;
        float hand = Math.min(1.0F, (input & 127) / (float) HIGH);
        if (pause > 0) {
            pause--;
            rest(down, hand);
            return;
        }
        work(down, hand);
    }

    /** What goes on while there's nothing to do yet. */
    protected abstract void rest(boolean down, float hand);

    protected abstract void work(boolean down, float hand);

    /** Which of the things there are to do is being done, from 0; and as many as there are once they're all done. */
    public abstract int stage();

    protected abstract boolean isDone();

    /** Whether what it's made of can't be got back by now. */
    public abstract boolean isUsed();

    /** What's taken off for each thing that went wrong, and what each of those is called, as the end of a language key. */
    protected abstract float[] faults();

    protected abstract String[] names();

    public final boolean isPaused() {
        return pause > 0;
    }

    public final boolean isOver() {
        return isDone() || steps >= LONGEST;
    }

    public final int steps() {
        return steps;
    }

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
}
