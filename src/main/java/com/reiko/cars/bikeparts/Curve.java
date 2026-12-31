package com.reiko.cars.bikeparts;

/** A line through some dots, that never goes past any of them; and what something's like if it's sliced across, with that for its top, its side or its foot. */
public final class Curve {
    private Curve() {
    }

    /** How high the curve through ({@code xs}, {@code ys}) is at {@code x}. Before the first and after the last, it's as high as those are. */
    public static float at(float[] xs, float[] ys, float x) {
        int last = xs.length - 1;
        if (x <= xs[0]) {
            return ys[0];
        }
        if (x >= xs[last]) {
            return ys[last];
        }
        int i = 0;
        while (i < last - 1 && x > xs[i + 1]) {
            i++;
        }
        float h = xs[i + 1] - xs[i];
        float u = (x - xs[i]) / h;
        float u2 = u * u;
        float u3 = u2 * u;
        return ys[i] * (2.0F * u3 - 3.0F * u2 + 1.0F) + ys[i + 1] * (3.0F * u2 - 2.0F * u3) + h * (slope(xs, ys, i) * (u3 - 2.0F * u2 + u) + slope(xs, ys, i + 1) * (u3 - u2));
    }

    private static float slope(float[] xs, float[] ys, int i) {
        float before = i == 0 ? 0.0F : (ys[i] - ys[i - 1]) / (xs[i] - xs[i - 1]);
        float after = i == xs.length - 1 ? 0.0F : (ys[i + 1] - ys[i]) / (xs[i + 1] - xs[i]);
        if (i == 0 || i == xs.length - 1) {
            return before + after;
        }
        return before * after <= 0.0F ? 0.0F : 2.0F * before * after / (before + after);
    }

    public static float smooth(float from, float to, float x) {
        float t = Math.clamp((x - from) / (to - from), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /**
     * {x, y} on the right side of a slice, {@code s} of the way down it from its top edge to its low one.
     *
     * @param from how far round its top edge is, in degrees: 90 is right on top of it, in the middle
     * @param to the same for its low edge: -90 is right under it
     * @param corners how square its corners are: 2 is as round as a pipe
     */
    static float[] slice(float top, float wide, float low, float from, float to, float corners, float s) {
        float turn = mix(from, to, s);
        float power = 2.0F / corners;
        float middle = to >= 0.0F ? low : from <= 0.0F ? top : low + (top - low) * 0.45F;
        double a = Math.toRadians(turn);
        float x = wide * (float) Math.pow(Math.max(0.0, Math.cos(a)), power);
        float y;
        if (turn >= 0.0F) {
            y = middle + (top - middle) * (from <= 0.0F ? 1.0F : (float) Math.pow(Math.sin(a) / Math.sin(Math.toRadians(from)), power));
        } else {
            y = middle - (middle - low) * (float) Math.pow(Math.sin(-a) / Math.sin(Math.toRadians(-to)), power);
        }
        return new float[] {x, y};
    }
}
