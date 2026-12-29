package com.reiko.cars.crash;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * The crack in one of a car's windows (see {@link com.reiko.cars.car.CarDamage}): where it started, and how far it's run.
 *
 * @param x how far across the window: from the car's left to its right on the windshield and the back window, from its front to its back on a side
 * @param y how far up it
 * @param grown how far it's run, 0 (a star no bigger than a hand) to {@link #MOST} (all over, and ready to fall in)
 * @param head whether it was somebody's head
 * @param pattern which of the crack patterns it is
 */
public record Crack(float x, float y, int grown, boolean head, int pattern) {
    public static final int MOST = 15;
    public static final int PATTERNS = 4;
    /** How it's drawn: a new one, one that's started to run, one right across, and one all over. */
    public static final int STAGES = 4;

    public Crack {
        x = Mth.clamp(x, 0.0F, 1.0F);
        y = Mth.clamp(y, 0.0F, 1.0F);
        grown = Mth.clamp(grown, 0, MOST);
        pattern &= PATTERNS - 1;
    }

    /** One that nobody saw start, for a window that's just known to be cracked. */
    static Crack somewhere(long seed) {
        long mixed = seed * 0x9E3779B97F4A7C15L;
        mixed ^= mixed >>> 29;
        return new Crack(0.2F + (mixed & 0xFF) / 255.0F * 0.6F, 0.15F + (mixed >>> 8 & 0xFF) / 255.0F * 0.6F, 6 + (int) (mixed >>> 16 & 3), false, (int) (mixed >>> 20 & 3));
    }

    /** One from the body bending, at {@code x} across: it starts at an edge, or near one. */
    public static Crack flexed(float x, int grown, RandomSource random) {
        return new Crack(x + (random.nextFloat() - 0.5F) * 0.24F, random.nextInt(3) == 0 ? 0.88F : 0.08F + random.nextFloat() * 0.16F, grown, false, random.nextInt(PATTERNS));
    }

    public Crack grown(int more) {
        return new Crack(x, y, grown + more, head, pattern);
    }

    /** Which of {@link #STAGES} it's drawn as. */
    public int stage() {
        return grown * STAGES / (MOST + 1);
    }

    /** In 16 bits, and never 0. */
    public int pack() {
        return 1 << 15 | Math.round(x * 31.0F) | Math.round(y * 15.0F) << 5 | grown << 9 | (head ? 1 << 13 : 0) | (pattern & 1) << 14;
    }

    /** What {@link #pack} made, or one from {@code seed} if it's 0. */
    public static Crack unpack(int from, long seed) {
        if (from == 0) {
            return somewhere(seed);
        }
        int x = from & 31;
        int y = from >> 5 & 15;
        return new Crack(x / 31.0F, y / 15.0F, from >> 9 & 15, (from >> 13 & 1) != 0, (from >> 14 & 1) | (x + y & 1) << 1);
    }
}
