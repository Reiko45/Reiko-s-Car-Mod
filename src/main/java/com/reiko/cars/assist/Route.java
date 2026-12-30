package com.reiko.cars.assist;

import java.util.List;
import net.minecraft.util.Mth;

/**
 * A way worked out for a car to go, a point every quarter of a block. The points are where the point it turns about goes, which for most is
 * its middle. Angles are in radians, turning to the left, from south: see {@link #angle}.
 */
public final class Route {
    static final double STEP = 0.25;

    /** One point of it: which way the car's pointed there, whether it's going forwards (1) or backwards (-1), how hard it's turning (radians a block, to the left), and how high the ground is. */
    public record Point(double x, double z, double angle, int gear, double bend, float y) {
        /** The way the game has it, in degrees. */
        public float yaw() {
            return Mth.wrapDegrees((float) Math.toDegrees(-angle));
        }
    }

    public final List<Point> points;

    Route(List<Point> points) {
        this.points = points;
    }

    /** A yaw, the way it's reckoned here. */
    static double angle(float yaw) {
        return -Math.toRadians(yaw);
    }

    /** How long it is, in blocks. */
    public double length() {
        return points.size() * STEP;
    }

    /** How many times it stops to go the other way. */
    public int changes() {
        int changes = 0;
        for (int i = 1; i < points.size(); i++) {
            if (points.get(i).gear != points.get(i - 1).gear) {
                changes++;
            }
        }
        return changes;
    }

    public Point end() {
        return points.getLast();
    }
}
