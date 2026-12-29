package com.reiko.cars.sound;

import java.util.Arrays;

/**
 * How hard the music's hitting, all the way through a song: worked out as it's played (a few seconds ahead of being heard, on the
 * thread that plays it), for whatever moves or lights up in time with it.
 */
public final class Beat {
    /** How many readings there are to a second. */
    public static final int RATE = 40;

    private float[] bass = new float[RATE * 60];
    private float[] all = new float[RATE * 60];
    private int count;

    synchronized void add(float bass, float all) {
        if (count == this.bass.length) {
            this.bass = Arrays.copyOf(this.bass, count * 2);
            this.all = Arrays.copyOf(this.all, count * 2);
        }
        this.bass[count] = bass;
        this.all[count++] = all;
    }

    /** Whether any of it's been played yet. */
    public synchronized boolean isGoing() {
        return count > 0;
    }

    /** The kick of the bass, 0 to 1, {@code seconds} after it started. */
    public synchronized float bass(double seconds) {
        return at(bass, seconds);
    }

    /** How loud all of it is, 0 to 1. */
    public synchronized float loudness(double seconds) {
        return at(all, seconds);
    }

    private float at(float[] readings, double seconds) {
        double at = seconds * RATE;
        int i = (int) Math.floor(at);
        if (i < 0 || i + 1 >= count) {
            return 0.0F;
        }
        float part = (float) (at - i);
        return readings[i] * (1.0F - part) + readings[i + 1] * part;
    }
}
