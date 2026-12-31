package com.reiko.cars.headers;

import java.util.ArrayList;
import java.util.List;

/**
 * How a set of headers is laid out: which engines it's for, how wide its pipes are, how they're joined up, and where each one bends. Only one side's drawn;
 * on an engine with cylinders on both, the other's the same in a mirror.
 *
 * @param turbo whether it leads up into a turbo, and not into the exhaust
 * @param tube how wide the pipes are: {@link #inches}
 * @param pairs whether they're joined two at a time first (or three), and those then into one
 * @param collector how long what they're joined up in is, 0 to {@link #LONGEST}
 * @param points where each pipe's going by, {@link #EACH} for each of them, front one first
 */
public record HeaderPlan(HeaderLayout layout, boolean turbo, int tube, boolean pairs, int collector, List<Point> points) {
    /** How many places there are for a pipe to go by, between its port and where they all meet. */
    public static final int EACH = 2;
    /** The widest pipe there is, and the longest collector. */
    public static final int WIDEST = 10;
    public static final int LONGEST = 2;
    /** How much wider each width of pipe is than the one before, in inches. */
    public static final float WIDER = 0.125F;
    /** How long a pixel of a model is, in inches; and how many steps of drawing there are to one. */
    public static final float INCHES = 2.46F;
    public static final float FINE = 8.0F;

    /** Somewhere a pipe goes by, in eighths of a pixel from the foot of the engine the plan's {@link HeaderLayout#family} says. */
    public record Point(int x, int y, int z) {
        public static final int MOST = 72;

        public Point {
            x = Math.clamp(x, 0, MOST);
            y = Math.clamp(y, -MOST, MOST);
            z = Math.clamp(z, -MOST, MOST);
        }

        public static Point at(float x, float y, float z) {
            return new Point(Math.round(x * FINE), Math.round(y * FINE), Math.round(z * FINE));
        }

        public float[] place() {
            return new float[] {x / FINE, y / FINE, z / FINE};
        }
    }

    public HeaderPlan {
        tube = Math.clamp(tube, 0, WIDEST);
        collector = Math.clamp(collector, 0, LONGEST);
        pairs &= layout.canPair();
        points = List.copyOf(points);
        if (points.size() != layout.pipes * EACH) {
            throw new IllegalArgumentException("Not enough bends: " + points.size());
        }
    }

    /** How wide a pipe is across the outside, in inches. */
    public float inches() {
        return 1.25F + tube * WIDER;
    }

    /** Half that, in pixels. */
    public float radius() {
        return inches() / INCHES / 2.0F;
    }

    /** How long what they're joined up in is, in pixels, all told: joining them twice takes more of it. */
    public float joint() {
        return (turbo ? 0.7F + 0.45F * collector : 1.5F + 0.75F * collector) + (pairs ? turbo ? 0.5F : 1.1F : 0.0F);
    }

    public Point point(int pipe, int which) {
        return points.get(pipe * EACH + which);
    }

    public HeaderPlan with(int pipe, int which, Point point) {
        List<Point> all = new ArrayList<>(points);
        all.set(pipe * EACH + which, point);
        return withPoints(all);
    }

    public HeaderPlan withPoints(List<Point> points) {
        return new HeaderPlan(layout, turbo, tube, pairs, collector, points);
    }

    public HeaderPlan withTube(int tube) {
        return new HeaderPlan(layout, turbo, tube, pairs, collector, points);
    }

    public HeaderPlan withPairs(boolean pairs) {
        return new HeaderPlan(layout, turbo, tube, pairs, collector, points);
    }

    public HeaderPlan withCollector(int collector) {
        return new HeaderPlan(layout, turbo, tube, pairs, collector, points);
    }
}
