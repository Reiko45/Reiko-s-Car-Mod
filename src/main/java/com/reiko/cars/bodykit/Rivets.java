package com.reiko.cars.bodykit;

import java.util.ArrayList;
import java.util.List;

/**
 * The second half of the hand work at a Body Kit Bench: it's riveted together. For each rivet the gun's held down till it's drawn up tight and no longer, and every one
 * takes its own time. Both sides know how long that is, so all that's sent is how long each was held for.
 */
public final class Rivets {
    public static final int FEWEST = 5;
    public static final int MOST = 10;
    /** How long one takes at least, and at most, in milliseconds. */
    private static final int QUICKEST = 520;
    private static final int SLOWEST = 1500;
    /** What's sent is in steps of so many. */
    public static final int STEP = 10;
    /** How much too long or too short is as good as right, and how much is no use at all. */
    private static final float FREE = 45.0F;
    private static final float FAR = 260.0F;

    private final List<float[]> spots = new ArrayList<>();
    private final int[] times;
    private final float[] marks;
    private int done;
    private long held;
    private int early;
    private int late;

    /** Those for {@code design}, none of them in yet: they go all the way round it, a little inside its edge. */
    public Rivets(KitDesign design) {
        float[][] line = KitWork.line(design);
        int count = Math.clamp(FEWEST + design.things.size() / 3, FEWEST, MOST);
        float all = 0.0F;
        for (int i = 0; i < line.length; i++) {
            all += far(line[i], line[(i + 1) % line.length]);
        }
        times = new int[count];
        marks = new float[count];
        int seed = design.code().hashCode();
        for (int i = 0; i < count; i++) {
            // About as far from each other, all the way round.
            float at = all * (i + 0.5F) / count;
            float[] spot = line[0];
            for (int k = 0; k < line.length; k++) {
                float[] a = line[k];
                float[] b = line[(k + 1) % line.length];
                float length = far(a, b);
                if (at <= length || k == line.length - 1) {
                    float t = length < 1.0E-5F ? 0.0F : Math.min(1.0F, at / length);
                    spot = new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t};
                    break;
                }
                at -= length;
            }
            spots.add(new float[] {spot[0] * 0.92F, spot[1] * 0.72F});
            seed = seed * 1103515245 + 12345;
            times[i] = QUICKEST + (seed >>> 16) % 1000 * (SLOWEST - QUICKEST) / 1000;
        }
    }

    private static float far(float[] a, float[] b) {
        return (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
    }

    public int count() {
        return times.length;
    }

    /** Where rivet {@code i} goes, in shares of the longer side about the middle. */
    public float[] spot(int i) {
        return spots.get(i);
    }

    /** How long it takes, in milliseconds. */
    public int time(int i) {
        return times[i];
    }

    /** The one that's next. */
    public int done() {
        return done;
    }

    public boolean isOver() {
        return done >= times.length;
    }

    /** How good one was, 0 to 1. */
    public float mark(int i) {
        return marks[i];
    }

    /** What's to be sent for one that was held for {@code millis}. */
    public static byte pack(long millis) {
        return (byte) Math.clamp(Math.round(millis / (double) STEP), 0, 255);
    }

    /** Puts the next one in, held for as long as {@code sent} says: how good it is. */
    public float put(byte sent) {
        if (isOver()) {
            return 0.0F;
        }
        int millis = (sent & 255) * STEP;
        float off = millis - times[done];
        held += millis;
        float mark = Math.clamp(1.0F - (Math.abs(off) - FREE) / (FAR - FREE), 0.0F, 1.0F);
        if (mark < 0.75F) {
            early += off < 0.0F ? 1 : 0;
            late += off > 0.0F ? 1 : 0;
        }
        marks[done++] = mark;
        return mark;
    }

    /** How long the gun's been held for in all, in milliseconds. */
    public long held() {
        return held;
    }

    /** How it went, 0 to 100. */
    public int score() {
        float good = 0.0F;
        for (float mark : marks) {
            good += mark;
        }
        return Math.clamp(Math.round(good / times.length * 104.0F), 0, 100);
    }

    /** Whether every one of them's as good as it gets. */
    public boolean isPerfect() {
        for (float mark : marks) {
            if (mark < 1.0F) {
                return false;
            }
        }
        return isOver();
    }

    /** What to say about it: the last bit of a translation key, or null if there's nothing wrong with it. */
    @org.jetbrains.annotations.Nullable
    public String verdict() {
        boolean bad = false;
        for (int i = 0; i < done; i++) {
            bad |= marks[i] < 0.3F;
        }
        return score() >= 80 && !bad ? null : early > late ? "loose" : late > early ? "crushed" : "uneven";
    }

    /** The same, once all of {@code sent} have been put in: as many as there was {@code most} milliseconds for. */
    public Rivets after(byte[] sent, long most) {
        for (byte each : sent) {
            if (held + (each & 255) * STEP > most) {
                break;
            }
            put(each);
        }
        return this;
    }
}
