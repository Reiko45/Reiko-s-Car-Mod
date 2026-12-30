package com.reiko.cars.composite;

/**
 * Something done by hand at the Layup Table or an Autoclave, twenty steps to a second. Whoever's at it does it on their own side and sends what they
 * did, two bytes for every step; and the server does the same over again, so both have it come out the same.
 */
public interface HandJob {
    /** More steps than anybody needs: two and a half minutes. */
    int LONGEST = 3000;
    int WORST = 5;

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}: the lower 16 bits of it. */
    void step(int input);

    /** Whether what it's made of is used up by now, and there's no getting it back. */
    boolean isUsed();

    boolean isOver();

    /** How it's come out, {@link #WORST} to 100. */
    int score();

    /** What was the most wrong with it, as the end of a language key; "good" for nothing much. */
    String verdict();

    /** Goes on as {@code trace} says, but for no more than {@code most} steps. */
    default void replay(byte[] trace, int most) {
        for (int i = 0; i + 1 < trace.length && i / 2 < most; i += 2) {
            step((trace[i] & 255) << 8 | trace[i + 1] & 255);
        }
    }
}
