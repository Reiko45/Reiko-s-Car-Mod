package com.reiko.cars.key;

import java.util.concurrent.ThreadLocalRandom;

/**
 * What's cut into a key: {@link #CUTS} notches from its shoulder to its tip, each of {@link #DEEP} depths, 0 for none. They're the low bits of its lock, three for each,
 * so every lock there's ever been has a pattern of its own, and all of its keys the same one.
 */
public final class Teeth {
    public static final int CUTS = 7;
    public static final int DEEP = 8;
    private static final long MASK = (1L << CUTS * 3) - 1;

    private Teeth() {
    }

    /** What goes with {@code lock}: a number with all of them in it. */
    public static int of(long lock) {
        return (int) (lock & MASK);
    }

    /** How deep notch {@code i} is, from the shoulder. */
    public static int at(int teeth, int i) {
        return teeth >> i * 3 & 7;
    }

    public static int with(int teeth, int i, int deep) {
        return teeth & ~(7 << i * 3) | Math.clamp(deep, 0, DEEP - 1) << i * 3;
    }

    public static int of(int... deep) {
        int teeth = 0;
        for (int i = 0; i < CUTS; i++) {
            teeth = with(teeth, i, deep[i]);
        }
        return teeth;
    }

    /** A new lock that {@code teeth} go with: nothing else about it's like any there's been. */
    public static long lock(int teeth) {
        long lock;
        do {
            lock = ThreadLocalRandom.current().nextLong() & ~MASK | teeth & MASK;
        } while (lock == 0L);
        return lock;
    }

    public static int random() {
        int teeth = 0;
        for (int i = 0; i < CUTS; i++) {
            teeth = with(teeth, i, 1 + ThreadLocalRandom.current().nextInt(DEEP - 1));
        }
        return teeth;
    }
}
