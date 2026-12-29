package com.reiko.cars.stripe;

import com.reiko.cars.wrap.View;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Mth;

/**
 * One line painted on a car with one pull of the brush, as seen from one side of it: its color, how wide it is, and where the brush went.
 *
 * <p>Places are on the car itself, in {@link #FINE}ths of the pixels the models are made in: x to its right, y up from the ground, z to
 * its back. They don't say which part they're on, so a line goes on over whatever's there now, and a door that opens takes its bit with it.
 */
public final class Line {
    /** How finely places are kept. */
    public static final int FINE = 32;
    public static final int THINNEST = 4;
    public static final int WIDEST = 48;
    /** The most places in one: a longer pull goes on in another. */
    public static final int MOST_POINTS = 480;
    /** Nothing's further from the middle of a car than this. */
    private static final int FURTHEST = 160 * FINE;

    /** What it's painted with. */
    public enum Sort {
        /** Lettering enamel: thick and shiny. */
        ENAMEL,
        /** Gold or silver leaf, or any other metal. */
        LEAF,
        /** Shines in the dark. */
        GLOW;

        public static final List<Sort> ALL = List.of(values());

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public final View view;
    public final int color;
    public final Sort sort;
    /** How wide it is in its middle, in {@link #FINE}ths of a pixel. */
    public final int width;
    /** Whether it's on the car's other side as well. */
    public final boolean mirrored;
    /** Whether it's only more of the one before it: the same pull of the brush, seen from another side. */
    public final boolean joined;
    private final int[] points;
    private final int hash;

    /** {@code points}: x, y and z of each place, one after another. Whatever it's given, what comes out is a line that can be drawn. */
    public Line(View view, int color, Sort sort, int width, boolean mirrored, boolean joined, int[] points) {
        this.view = view;
        this.color = color & 0xFFFFFF;
        this.sort = sort;
        this.width = Mth.clamp(width, THINNEST, WIDEST);
        this.mirrored = mirrored;
        this.joined = joined;
        this.points = Arrays.copyOf(points, Math.min(points.length / 3, MOST_POINTS) * 3);
        for (int i = 0; i < this.points.length; i++) {
            this.points[i] = Mth.clamp(this.points[i], -FURTHEST, FURTHEST);
        }
        this.hash = 31 * (31 * (31 * (31 * view.ordinal() + this.color) + sort.ordinal()) + this.width) * (mirrored ? 3 : 5) + (joined ? 1 : 0) + 31 * Arrays.hashCode(this.points);
    }

    public int count() {
        return points.length / 3;
    }

    /** One place's x (0), y (1) or z (2), in {@link #FINE}ths. */
    public int raw(int i, int axis) {
        return points[i * 3 + axis];
    }

    /** The same in pixels. */
    public float at(int i, int axis) {
        return points[i * 3 + axis] / (float) FINE;
    }

    int[] points() {
        return points;
    }

    /** How long it is, in pixels. */
    public float length() {
        float length = 0.0F;
        for (int i = 1; i < count(); i++) {
            length += apart(i - 1, i);
        }
        return length;
    }

    /** How far place {@code b} is from place {@code a}, in pixels. */
    public float apart(int a, int b) {
        float x = at(a, 0) - at(b, 0);
        float y = at(a, 1) - at(b, 1);
        float z = at(a, 2) - at(b, 2);
        return Mth.sqrt(x * x + y * y + z * z);
    }

    public Line with(int[] points, boolean joined) {
        return new Line(view, color, sort, width, mirrored, joined, points);
    }

    /** It with only as many places as it takes to go the same way, none of them more than {@code off} pixels from where it went. */
    public Line simpler(float off) {
        int count = count();
        if (count < 3) {
            return this;
        }
        boolean[] keep = new boolean[count];
        keep[0] = keep[count - 1] = true;
        List<int[]> todo = new ArrayList<>();
        todo.add(new int[] {0, count - 1});
        while (!todo.isEmpty()) {
            int[] run = todo.removeLast();
            float most = 0.0F;
            int at = -1;
            for (int i = run[0] + 1; i < run[1]; i++) {
                float away = away(i, run[0], run[1]);
                if (away > most) {
                    most = away;
                    at = i;
                }
            }
            if (most > off) {
                keep[at] = true;
                todo.add(new int[] {run[0], at});
                todo.add(new int[] {at, run[1]});
            }
        }
        int[] out = new int[count * 3];
        int n = 0;
        for (int i = 0; i < count; i++) {
            if (keep[i]) {
                System.arraycopy(points, i * 3, out, n * 3, 3);
                n++;
            }
        }
        return with(Arrays.copyOf(out, n * 3), joined);
    }

    /** How far place {@code i} is from the straight line between two others. */
    private float away(int i, int a, int b) {
        float t = 0.0F;
        float length = 0.0F;
        for (int k = 0; k < 3; k++) {
            float way = at(b, k) - at(a, k);
            t += (at(i, k) - at(a, k)) * way;
            length += way * way;
        }
        t = length < 1.0E-6F ? 0.0F : Mth.clamp(t / length, 0.0F, 1.0F);
        float away = 0.0F;
        for (int k = 0; k < 3; k++) {
            float d = at(i, k) - Mth.lerp(t, at(a, k), at(b, k));
            away += d * d;
        }
        return Mth.sqrt(away);
    }

    /** What's left of it when everything within {@code reach} pixels of one of {@code spots} (x, y, z of each, in pixels) is wiped off. */
    List<Line> wiped(float[] spots, float reach) {
        int count = count();
        if (count == 1) {
            for (int s = 0; s < spots.length; s += 3) {
                if (Mth.lengthSquared(at(0, 0) - spots[s], at(0, 1) - spots[s + 1], at(0, 2) - spots[s + 2]) < reach * reach) {
                    return List.of();
                }
            }
            return List.of(this);
        }
        List<Line> out = new ArrayList<>();
        List<Integer> run = new ArrayList<>();
        boolean any = false;
        for (int i = 0; i + 1 < count; i++) {
            // Which bits of this stretch are left: what's inside any of the spots goes.
            List<float[]> left = new ArrayList<>(List.of(new float[] {0.0F, 1.0F}));
            for (int s = 0; s < spots.length && !left.isEmpty(); s += 3) {
                float[] gone = inside(i, spots, s, reach);
                if (gone == null) {
                    continue;
                }
                any = true;
                List<float[]> next = new ArrayList<>();
                for (float[] bit : left) {
                    if (gone[0] > bit[0]) {
                        next.add(new float[] {bit[0], Math.min(bit[1], gone[0])});
                    }
                    if (gone[1] < bit[1]) {
                        next.add(new float[] {Math.max(bit[0], gone[1]), bit[1]});
                    }
                }
                left = next;
            }
            for (float[] bit : left) {
                if (bit[0] > 0.0F || run.isEmpty()) {
                    end(run, out);
                    add(run, i, bit[0]);
                }
                add(run, i, bit[1]);
                if (bit[1] < 1.0F) {
                    end(run, out);
                }
            }
            if (left.isEmpty()) {
                end(run, out);
            }
        }
        end(run, out);
        return any ? out : List.of(this);
    }

    private void add(List<Integer> run, int i, float t) {
        for (int k = 0; k < 3; k++) {
            run.add(Math.round(Mth.lerp(t, raw(i, k), raw(i + 1, k))));
        }
    }

    private void end(List<Integer> run, List<Line> out) {
        if (run.size() >= 6) {
            Line bit = with(run.stream().mapToInt(Integer::intValue).toArray(), joined);
            if (bit.length() > 0.3F) { // (a crumb isn't worth keeping)
                out.add(bit);
            }
        }
        run.clear();
    }

    /** From where to where along the stretch after place {@code i}, each 0 to 1, it's inside a ball; or null if it isn't. */
    private float @org.jetbrains.annotations.Nullable [] inside(int i, float[] spots, int s, float reach) {
        float a = 0.0F;
        float b = 0.0F;
        float c = -reach * reach;
        for (int k = 0; k < 3; k++) {
            float way = at(i + 1, k) - at(i, k);
            float off = at(i, k) - spots[s + k];
            a += way * way;
            b += way * off;
            c += off * off;
        }
        if (a < 1.0E-7F) {
            return c < 0.0F ? new float[] {0.0F, 1.0F} : null;
        }
        float root = b * b - a * c;
        if (root <= 0.0F) {
            return null;
        }
        root = Mth.sqrt(root);
        float from = Math.max(0.0F, (-b - root) / a);
        float to = Math.min(1.0F, (-b + root) / a);
        return from < to ? new float[] {from, to} : null;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Line line && hash == line.hash && view == line.view && color == line.color && sort == line.sort && width == line.width
                && mirrored == line.mirrored && joined == line.joined && Arrays.equals(points, line.points);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return "Line[" + view + ", " + Integer.toHexString(color) + " " + sort.id() + ", " + count() + " places]";
    }
}
