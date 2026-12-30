package com.reiko.cars.glass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Cuts flat faces along an outline. The outline's first taken to pieces: level bands, each from one of its corners to the next one down,
 * with a run of what's inside between two of its edges. Whatever's cut comes out in pieces without a hollow in them.
 *
 * <p>A corner of a face is however many numbers it needs: the first two are where it is on the sheet that's being cut, and the rest (where
 * that is on the car, its place in a picture) go along with those.
 */
public final class Shears {
    private static final float NEAR = 1.0E-4F;

    /** A run of what's inside, in the band from {@code y0} down to {@code y1}: its left edge's x at the top and the bottom, and its right one's. */
    public record Run(float y0, float y1, float left0, float left1, float right0, float right1) {
    }

    private final float[][] line;
    /** The bands, each with its runs from left to right. */
    private final List<List<Run>> bands = new ArrayList<>();
    public final float left;
    public final float right;
    public final float top;
    public final float bottom;

    /** {@code line}: all the way round what's to be cut out, which doesn't cross itself. */
    public Shears(float[][] line) {
        this.line = line;
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        float[] ys = new float[line.length];
        for (int i = 0; i < line.length; i++) {
            box[0] = Math.min(box[0], line[i][0]);
            box[1] = Math.min(box[1], line[i][1]);
            box[2] = Math.max(box[2], line[i][0]);
            box[3] = Math.max(box[3], line[i][1]);
            ys[i] = line[i][1];
        }
        left = box[0];
        top = box[1];
        right = box[2];
        bottom = box[3];
        Arrays.sort(ys);
        float from = ys[0];
        for (float y : ys) {
            if (y - from > NEAR * 20.0F) {
                bands.add(band(from, y));
                from = y;
            }
        }
    }

    private List<Run> band(float y0, float y1) {
        List<float[]> edges = new ArrayList<>(); // x at the top, and at the bottom
        float middle = (y0 + y1) / 2.0F;
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            if (a[1] > middle != b[1] > middle) {
                float slope = (b[0] - a[0]) / (b[1] - a[1]);
                edges.add(new float[] {a[0] + (y0 - a[1]) * slope, a[0] + (y1 - a[1]) * slope});
            }
        }
        edges.sort(java.util.Comparator.comparingDouble(edge -> edge[0] + edge[1]));
        List<Run> out = new ArrayList<>();
        for (int i = 0; i + 1 < edges.size(); i += 2) {
            out.add(new Run(y0, y1, edges.get(i)[0], edges.get(i)[1], edges.get(i + 1)[0], edges.get(i + 1)[1]));
        }
        return out;
    }

    public List<List<Run>> bands() {
        return bands;
    }

    /** What of {@code face} is inside goes to {@code in}, and what isn't to {@code out}; either can be null, for what's no use. */
    public void cut(List<float[]> face, List<List<float[]>> in, List<List<float[]>> out) {
        float[] box = box(face);
        if (box[2] <= left || box[0] >= right || box[3] <= top || box[1] >= bottom) {
            add(out, face);
            return;
        }
        add(out, side(face, 0.0F, -1.0F, top));
        add(out, side(face, 0.0F, 1.0F, -bottom));
        List<float[]> rest = side(side(face, 0.0F, 1.0F, -top), 0.0F, -1.0F, bottom);
        add(out, side(rest, -1.0F, 0.0F, left));
        add(out, side(rest, 1.0F, 0.0F, -right));
        rest = side(side(rest, 1.0F, 0.0F, -left), -1.0F, 0.0F, right);
        if (rest.size() < 3) {
            return;
        }
        for (List<Run> band : bands) {
            float y0 = band.isEmpty() ? 0.0F : band.getFirst().y0;
            float y1 = band.isEmpty() ? 0.0F : band.getFirst().y1;
            List<float[]> strip = side(side(rest, 0.0F, 1.0F, -y0), 0.0F, -1.0F, y1);
            for (Run run : band) {
                if (strip.size() < 3) {
                    break;
                }
                add(out, beside(strip, run.left0, run.left1, y0, y1, true));
                strip = beside(strip, run.left0, run.left1, y0, y1, false);
                add(in, beside(strip, run.right0, run.right1, y0, y1, true));
                strip = beside(strip, run.right0, run.right1, y0, y1, false);
            }
            add(out, strip);
        }
    }

    private static void add(List<List<float[]>> to, List<float[]> piece) {
        if (to != null && piece.size() >= 3 && size(piece) > 1.0E-5F) {
            to.add(piece);
        }
    }

    /** Twice how big a piece is. */
    private static float size(List<float[]> piece) {
        float sum = 0.0F;
        for (int i = 0; i < piece.size(); i++) {
            float[] a = piece.get(i);
            float[] b = piece.get((i + 1) % piece.size());
            sum += a[0] * b[1] - b[0] * a[1];
        }
        return Math.abs(sum);
    }

    /** From left to right and top to bottom, what a face reaches. */
    public static float[] box(List<float[]> face) {
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (float[] corner : face) {
            box[0] = Math.min(box[0], corner[0]);
            box[1] = Math.min(box[1], corner[1]);
            box[2] = Math.max(box[2], corner[0]);
            box[3] = Math.max(box[3], corner[1]);
        }
        return box;
    }

    /** What of {@code face} is to the left of a line from ({@code x0}, {@code y0}) down to ({@code x1}, {@code y1}), or to the right of it. */
    private static List<float[]> beside(List<float[]> face, float x0, float x1, float y0, float y1, boolean leftward) {
        float a = y0 - y1;
        float b = x1 - x0;
        float length = (float) Math.sqrt(a * a + b * b) * (leftward ? 1.0F : -1.0F);
        a /= length;
        b /= length;
        return side(face, a, b, -(a * x0 + b * y0));
    }

    /** What of {@code face} is where {@code a} times x and {@code b} times y and {@code c} come to more than nothing. */
    public static List<float[]> side(List<float[]> face, float a, float b, float c) {
        int n = face.size();
        List<float[]> out = new ArrayList<>(n + 1);
        for (int i = 0; i < n; i++) {
            float[] from = face.get(i);
            float[] to = face.get((i + 1) % n);
            float p = a * from[0] + b * from[1] + c;
            float q = a * to[0] + b * to[1] + c;
            if (p >= -NEAR) {
                out.add(from);
            }
            if (p > NEAR && q < -NEAR || p < -NEAR && q > NEAR) {
                float t = p / (p - q);
                float[] at = new float[from.length];
                for (int k = 0; k < at.length; k++) {
                    at[k] = from[k] + (to[k] - from[k]) * t;
                }
                out.add(at);
            }
        }
        return out.size() < 3 ? List.of() : out;
    }
}
