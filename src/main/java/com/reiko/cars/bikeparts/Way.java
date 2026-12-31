package com.reiko.cars.bikeparts;

/** Sums with points and directions, each three numbers: x, y and z. */
public final class Way {
    private Way() {
    }

    /** {@code far} from {@code at}, the way {@code way} goes. */
    public static float[] along(float[] at, float[] way, float far) {
        return new float[] {at[0] + way[0] * far, at[1] + way[1] * far, at[2] + way[2] * far};
    }

    public static float[] minus(float[] a, float[] b) {
        return new float[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    public static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    public static float size(float[] a) {
        return (float) Math.sqrt(dot(a, a));
    }

    /** {@code a}, a pixel long. */
    public static float[] unit(float[] a) {
        float size = Math.max(1.0E-5F, size(a));
        return new float[] {a[0] / size, a[1] / size, a[2] / size};
    }

    public static float[] cross(float[] a, float[] b) {
        return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    public static float[] mix(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    /** How sharply it turns at {@code b} on the way from {@code a} to {@code c}, in degrees. */
    public static float turn(float[] a, float[] b, float[] c) {
        return (float) Math.toDegrees(Math.acos(Math.clamp(dot(unit(minus(b, a)), unit(minus(c, b))), -1.0F, 1.0F)));
    }
}
