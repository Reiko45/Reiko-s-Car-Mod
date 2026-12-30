package com.reiko.cars.glass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * The shape of a lens, or of a window: a few points somebody's put on a sheet of {@link #SIDE} by {@link #SIDE} (across from its left edge
 * and down from its top one), joined up, with its corners as round as they like. It's stretched over whatever it's for, however wide or tall.
 */
public final class Outline {
    /** How fine the sheet is: points go from 0 to one less than this, either way. */
    public static final int SIDE = 64;
    public static final int FEWEST = 3;
    public static final int MOST = 16;
    /** As round as corners get: then there's nothing straight left between them. */
    public static final int ROUNDEST = 7;
    /** How little of the sheet it can cover, 0 to 1: less, and there'd be no glass to speak of. */
    private static final float LEAST = 0.05F;
    /** How many bytes it's written in, at the most. */
    static final int LONGEST = 1 + MOST * 2;

    /** Its points: x and y, two by two. */
    private final int[] at;
    public final int round;
    /** Joined up, and with its corners rounded, each point 0 to 1 across and down: always the same way about, clockwise as it's seen. */
    private final float[][] line;
    private final boolean valid;

    public Outline(int[] at, int round) {
        this.at = at.clone();
        this.round = Math.clamp(round, 0, ROUNDEST);
        this.line = line(this.at, this.round);
        this.valid = isRight();
    }

    public int points() {
        return at.length / 2;
    }

    public int x(int point) {
        return at[point * 2];
    }

    public int y(int point) {
        return at[point * 2 + 1];
    }

    /** All the way round it, each point 0 to 1 across and down, clockwise. */
    public float[][] line() {
        return line;
    }

    /** Whether anything can be cut to it: enough of it, and it doesn't cross over itself. */
    public boolean isValid() {
        return valid;
    }

    // ---- changing it ----

    public Outline withRound(int round) {
        return new Outline(at, round);
    }

    /** With point {@code point} somewhere else. */
    public Outline moved(int point, int x, int y) {
        int[] out = at.clone();
        out[point * 2] = Math.clamp(x, 0, SIDE - 1);
        out[point * 2 + 1] = Math.clamp(y, 0, SIDE - 1);
        return new Outline(out, round);
    }

    /** With one more, after {@code point}; or as it is, if it has as many as it can. */
    public Outline with(int point, int x, int y) {
        if (points() >= MOST) {
            return this;
        }
        int[] out = new int[at.length + 2];
        int put = (point + 1) * 2;
        System.arraycopy(at, 0, out, 0, put);
        out[put] = Math.clamp(x, 0, SIDE - 1);
        out[put + 1] = Math.clamp(y, 0, SIDE - 1);
        System.arraycopy(at, put, out, put + 2, at.length - put);
        return new Outline(out, round);
    }

    /** Without {@code point}; or as it is, if there'd be too few left. */
    public Outline without(int point) {
        if (points() <= FEWEST) {
            return this;
        }
        int[] out = new int[at.length - 2];
        System.arraycopy(at, 0, out, 0, point * 2);
        System.arraycopy(at, point * 2 + 2, out, point * 2, out.length - point * 2);
        return new Outline(out, round);
    }

    /** The other way about, left for right. */
    public Outline mirrored() {
        int[] out = at.clone();
        for (int i = 0; i < out.length; i += 2) {
            out[i] = SIDE - 1 - out[i];
        }
        return new Outline(out, round);
    }

    /** The other way up. */
    public Outline flipped() {
        int[] out = at.clone();
        for (int i = 1; i < out.length; i += 2) {
            out[i] = SIDE - 1 - out[i];
        }
        return new Outline(out, round);
    }

    /** Moved and stretched to reach every edge of the sheet. */
    public Outline filling() {
        int[] low = {SIDE, SIDE};
        int[] high = {0, 0};
        for (int i = 0; i < at.length; i++) {
            low[i & 1] = Math.min(low[i & 1], at[i]);
            high[i & 1] = Math.max(high[i & 1], at[i]);
        }
        int[] out = at.clone();
        for (int i = 0; i < out.length; i++) {
            int wide = high[i & 1] - low[i & 1];
            out[i] = wide == 0 ? at[i] : Math.round((at[i] - low[i & 1]) * (SIDE - 1.0F) / wide);
        }
        return new Outline(out, round);
    }

    // ---- what it comes to ----

    private static float[][] line(int[] at, int round) {
        int n = at.length / 2;
        float[][] corners = new float[n][];
        for (int i = 0; i < n; i++) {
            corners[i] = new float[] {at[i * 2] / (SIDE - 1.0F), at[i * 2 + 1] / (SIDE - 1.0F)};
        }
        List<float[]> out = new ArrayList<>();
        float share = round / (2.0F * ROUNDEST);
        for (int i = 0; i < n; i++) {
            float[] before = corners[(i + n - 1) % n];
            float[] here = corners[i];
            float[] after = corners[(i + 1) % n];
            float ax = before[0] - here[0];
            float ay = before[1] - here[1];
            float bx = after[0] - here[0];
            float by = after[1] - here[1];
            double turn = Math.abs(Math.atan2(ax * by - ay * bx, -(ax * bx + ay * by))); // (0 for one that goes straight on)
            int steps = round == 0 || turn < 0.08 ? 0 : Math.clamp((int) Math.ceil(turn / 0.4), 1, 6);
            if (steps == 0) {
                add(out, here[0], here[1]);
                continue;
            }
            for (int step = 0; step <= steps; step++) {
                float t = (float) step / steps;
                float a = share * (1.0F - t) * (1.0F - t);
                float b = share * t * t;
                add(out, here[0] + ax * a + bx * b, here[1] + ay * a + by * b);
            }
        }
        while (out.size() > 1 && near(out.getFirst(), out.getLast())) {
            out.removeLast();
        }
        if (area(out) < 0.0F) {
            java.util.Collections.reverse(out);
        }
        return out.toArray(float[][]::new);
    }

    private static boolean near(float[] a, float[] b) {
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) < 0.004F;
    }

    private static void add(List<float[]> out, float x, float y) {
        float[] at = {x, y};
        if (out.isEmpty() || !near(out.getLast(), at)) {
            out.add(at);
        }
    }

    /** Twice what a line goes round; less than nothing if it goes the other way about. */
    private static float area(List<float[]> line) {
        float sum = 0.0F;
        for (int i = 0; i < line.size(); i++) {
            float[] a = line.get(i);
            float[] b = line.get((i + 1) % line.size());
            sum += a[0] * b[1] - b[0] * a[1];
        }
        return sum;
    }

    /** How much of the sheet it covers, 0 to 1. */
    public float area() {
        return area(Arrays.asList(line)) / 2.0F;
    }

    private boolean isRight() {
        int n = line.length;
        if (points() < FEWEST || points() > MOST || n < 3 || area() < LEAST) {
            return false;
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 2; j < n; j++) {
                if (i == 0 && j == n - 1) {
                    continue;
                }
                if (cross(line[i], line[i + 1], line[j], line[(j + 1) % n])) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether the line from {@code a} to {@code b} crosses the one from {@code c} to {@code d}, or either ends on the other. */
    private static boolean cross(float[] a, float[] b, float[] c, float[] d) {
        return side(a, b, c) * side(a, b, d) < 0.0F && side(c, d, a) * side(c, d, b) < 0.0F || on(a, b, c) || on(a, b, d) || on(c, d, a) || on(c, d, b);
    }

    private static boolean on(float[] a, float[] b, float[] at) {
        return side(a, b, at) == 0.0F && at[0] >= Math.min(a[0], b[0]) && at[0] <= Math.max(a[0], b[0]) && at[1] >= Math.min(a[1], b[1]) && at[1] <= Math.max(a[1], b[1]);
    }

    private static float side(float[] a, float[] b, float[] at) {
        float side = (b[0] - a[0]) * (at[1] - a[1]) - (b[1] - a[1]) * (at[0] - a[0]);
        return Math.abs(side) < 1.0E-6F ? 0.0F : side;
    }

    /** Whether ({@code x}, {@code y}), 0 to 1 across and down, is inside it. */
    public boolean holds(float x, float y) {
        boolean in = false;
        for (int i = 0, j = line.length - 1; i < line.length; j = i++) {
            float[] a = line[i];
            float[] b = line[j];
            if (a[1] > y != b[1] > y && x < (b[0] - a[0]) * (y - a[1]) / (b[1] - a[1]) + a[0]) {
                in = !in;
            }
        }
        return in;
    }

    /** How far ({@code x}, {@code y}) is from its edge, when it's {@code wide} by {@code tall}, in the same measure as those. */
    public float toEdge(float x, float y, float wide, float tall) {
        float least = Float.MAX_VALUE;
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            float ex = (b[0] - a[0]) * wide;
            float ey = (b[1] - a[1]) * tall;
            float px = (x - a[0]) * wide;
            float py = (y - a[1]) * tall;
            float t = Math.clamp((px * ex + py * ey) / Math.max(1.0E-6F, ex * ex + ey * ey), 0.0F, 1.0F);
            least = Math.min(least, (px - ex * t) * (px - ex * t) + (py - ey * t) * (py - ey * t));
        }
        return (float) Math.sqrt(least);
    }

    // ---- as bytes ----

    void write(java.io.ByteArrayOutputStream out) {
        out.write(points() - 1 | round << 4);
        for (int i = 0; i < at.length; i++) {
            out.write(at[i]);
        }
    }

    /** One that's written at {@code from[start]}, or null if that isn't one. How long it is is in its first byte: see {@link #length}. */
    @Nullable
    static Outline read(byte[] from, int start) {
        int points = start < from.length ? (from[start] & 15) + 1 : 0;
        if (points < FEWEST || start + 1 + points * 2 > from.length) {
            return null;
        }
        int[] at = new int[points * 2];
        for (int i = 0; i < at.length; i++) {
            at[i] = from[start + 1 + i];
            if (at[i] < 0 || at[i] >= SIDE) {
                return null;
            }
        }
        Outline out = new Outline(at, from[start] >> 4 & 7);
        return out.isValid() ? out : null;
    }

    /** How many bytes it takes. */
    int length() {
        return 1 + at.length;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Outline outline && round == outline.round && Arrays.equals(at, outline.at);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(at) * 31 + round;
    }

    /** Some to start from. */
    public enum Preset {
        RECTANGLE(1, 0, 0, 63, 0, 63, 63, 0, 63),
        ROUNDED(4, 0, 0, 32, 0, 63, 0, 63, 32, 63, 63, 32, 63, 0, 63, 0, 32),
        CIRCLE(7, 19, 0, 44, 0, 63, 19, 63, 44, 44, 63, 19, 63, 0, 44, 0, 19),
        SLANT(1, 0, 14, 63, 0, 63, 49, 0, 63),
        TEARDROP(6, 0, 40, 30, 8, 63, 0, 63, 34, 56, 63, 18, 63),
        ARCH(7, 0, 63, 0, 63, 0, 20, 0, 0, 63, 0, 63, 20, 63, 63, 63, 63),
        TRIANGLE(1, 32, 0, 63, 63, 0, 63),
        DIAMOND(1, 32, 0, 63, 32, 32, 63, 0, 32),
        HEXAGON(1, 16, 0, 47, 0, 63, 32, 47, 63, 16, 63, 0, 32),
        STAR(1, 32, 0, 40, 23, 63, 24, 45, 38, 52, 63, 32, 48, 11, 63, 18, 38, 0, 24, 24, 23),
        HEART(6, 32, 12, 44, 0, 63, 2, 63, 28, 50, 46, 32, 63, 13, 46, 0, 28, 0, 2, 19, 0),
        MOON(5, 44, 0, 22, 2, 0, 18, 0, 45, 22, 61, 44, 63, 63, 54, 42, 50, 28, 40, 28, 24, 42, 13, 63, 9),
        BOLT(0, 40, 0, 8, 36, 28, 36, 20, 63, 56, 24, 36, 24, 52, 0),
        BAT(1, 0, 14, 18, 10, 26, 18, 28, 4, 32, 10, 35, 4, 37, 18, 45, 10, 63, 14, 54, 30, 50, 44, 40, 40, 32, 56, 23, 40, 13, 44, 9, 30),
        FIN(4, 0, 63, 10, 34, 34, 8, 63, 0, 50, 24, 48, 44, 56, 63),
        EYE(6, 0, 34, 16, 10, 40, 0, 63, 6, 56, 38, 34, 60, 12, 54),
        SLIM(3, 0, 30, 63, 0, 63, 26, 30, 44, 4, 63);

        public final Outline outline;

        Preset(int round, int... at) {
            this.outline = new Outline(at, round);
        }

        public Component displayName() {
            return Component.translatable("glass.reikocars.outline." + name().toLowerCase(Locale.ROOT));
        }

        /** Which of them {@code outline} is, or null if it's somebody's own. */
        @Nullable
        public static Preset of(Outline outline) {
            for (Preset preset : values()) {
                if (preset.outline.equals(outline)) {
                    return preset;
                }
            }
            return null;
        }
    }
}
