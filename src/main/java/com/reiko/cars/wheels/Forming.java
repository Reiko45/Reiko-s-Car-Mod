package com.reiko.cars.wheels;

/**
 * Making a rim or a tire out of what it's drawn up as, twenty steps to a second: pouring metal in a mold, or curing rubber in a press.
 * Whoever's at it does it on their own side and sends what they did, a byte for every step; and the server does the same over again,
 * so both have it come out the same.
 */
public abstract class Forming {
    /** More steps than anybody needs: a minute and a half. */
    public static final int LONGEST = 1800;
    /** How long a step is, in seconds. */
    protected static final float STEP = 0.05F;
    /** What there's no doing worse than. */
    public static final int WORST = 5;

    protected int steps;

    public static Forming of(WheelDesign design) {
        return design instanceof TireDesign tire ? new Curing(tire) : new Pouring((RimDesign) design);
    }

    /** One of {@code design} that's been done as {@code trace} says. */
    public static Forming of(WheelDesign design, byte[] trace) {
        Forming out = of(design);
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}. */
    public final void step(int input) {
        if (!isOver()) {
            steps++;
            advance(input);
        }
    }

    protected abstract void advance(int input);

    /** Whether it's done with, one way or another. */
    public final boolean isOver() {
        return steps >= LONGEST || ended();
    }

    protected abstract boolean ended();

    /** Whether what it's made of is used up by now, and there's no getting it back. */
    public abstract boolean isUsed();

    /** How hot it is: 1 is about right for getting on with it. */
    public abstract float heat();

    /** From where to where that's just right. */
    public abstract float low();

    public abstract float high();

    /** How far along it is, 0 to 1 and a bit more. */
    public abstract float done();

    /** How it's come out, {@link #WORST} to 100. */
    public abstract int score();

    /** What was the most wrong with it, as the end of a language key; "good" for nothing much. */
    public abstract String verdict();

    public final int steps() {
        return steps;
    }

    /** What the biggest of {@code much} is called, if it's anything to speak of. */
    protected static String worst(float[] much, String... names) {
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 6.0F ? "good" : names[most];
    }
}
