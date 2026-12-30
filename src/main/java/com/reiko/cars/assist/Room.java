package com.reiko.cars.assist;

import java.util.List;

/** The room there is for a car: the ground, and what's standing about on it. */
public final class Room {
    /** A car standing in the way: its middle, which way it's pointed, half of how long and wide it is, and half of how wide the game has it. */
    public record Box(double x, double z, double angle, double halfLength, double halfWidth, double square) {
    }

    /** The car itself: how far it reaches ahead of and behind the point it turns about, how far its middle is ahead of that, half its width, and the tightest it turns. */
    public record Body(double front, double back, double middle, double half, double radius) {
    }

    /** The corners round a block. */
    private static final int[][] CORNERS = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    /** How far it keeps from other cars, in blocks. */
    private static final double GAP = 0.18;
    /** How far it keeps from walls; and how little of a wall's own block it can do with, where there's no other way. */
    private static final double BERTH = 0.12;
    private static final double SCRAPES = -0.08;

    final Ground ground;
    final Body body;
    final List<Box> boxes;
    /** Whether it'll do with next to no room to spare. */
    final boolean tight;

    public Room(Ground ground, Body body, List<Box> boxes) {
        this(ground, body, boxes, false);
    }

    private Room(Ground ground, Body body, List<Box> boxes, boolean tight) {
        this.ground = ground;
        this.body = body;
        this.boxes = boxes;
        this.tight = tight;
    }

    /** The same, for squeezing through. */
    Room tight() {
        return tight ? this : new Room(ground, body, boxes, true);
    }

    /** How high its middle would be, standing at {@code x}, {@code z} pointed {@code angle}, coming from height {@code y}; NaN if it wouldn't fit. */
    float fits(double x, double z, double angle, float y) {
        double fx = Math.sin(angle);
        double fz = Math.cos(angle);
        double mx = x + fx * body.middle;
        double mz = z + fz * body.middle;
        float floor = ground.floor(mx, mz, y);
        if (Float.isNaN(floor)) {
            return Float.NaN;
        }
        double side = body.half + (tight ? SCRAPES : BERTH);
        double gap = tight ? 0.05 : GAP;
        // The square that the game bumps it into things with; and then all along both its sides and its middle.
        for (int[] corner : CORNERS) {
            if (Float.isNaN(ground.floor(mx + corner[0] * side, mz + corner[1] * side, floor))) {
                return Float.NaN;
            }
        }
        for (int row = -1; row <= 1; row++) {
            double rx = fz * side * row;
            double rz = -fx * side * row;
            for (int way = 1; way >= -1; way -= 2) {
                double end = way > 0 ? body.front - body.middle : body.back + body.middle;
                float on = floor;
                for (double s = 0.6; s < end + 0.6; s += 0.6) {
                    double at = Math.min(s, end) * way;
                    on = ground.floor(mx + fx * at + rx, mz + fz * at + rz, on);
                    if (Float.isNaN(on)) {
                        return Float.NaN;
                    }
                }
            }
        }
        double cx = x + fx * (body.front - body.back) / 2.0;
        double cz = z + fz * (body.front - body.back) / 2.0;
        double half = (body.front + body.back) / 2.0;
        for (Box box : boxes) {
            if (Math.abs(mx - box.x) < body.half + box.square + 0.04 && Math.abs(mz - box.z) < body.half + box.square + 0.04
                    || touches(cx, cz, angle, half + gap, body.half + gap, box)) {
                return Float.NaN;
            }
        }
        return floor;
    }

    /** Whether two boxes, each at its own angle, are into each other: they aren't if there's a way to look at them that shows daylight. */
    static boolean touches(double x, double z, double angle, double halfLength, double halfWidth, Box box) {
        double dx = box.x - x;
        double dz = box.z - z;
        if (Math.hypot(dx, dz) > Math.hypot(halfLength, halfWidth) + Math.hypot(box.halfLength, box.halfWidth)) {
            return false;
        }
        double turn = Math.abs(Math.cos(box.angle - angle));
        double cross = Math.abs(Math.sin(box.angle - angle));
        double along = Math.abs(dz * Math.cos(angle) + dx * Math.sin(angle));
        double across = Math.abs(dx * Math.cos(angle) - dz * Math.sin(angle));
        if (along > halfLength + box.halfLength * turn + box.halfWidth * cross || across > halfWidth + box.halfLength * cross + box.halfWidth * turn) {
            return false;
        }
        along = Math.abs(dz * Math.cos(box.angle) + dx * Math.sin(box.angle));
        across = Math.abs(dx * Math.cos(box.angle) - dz * Math.sin(box.angle));
        return along <= box.halfLength + halfLength * turn + halfWidth * cross && across <= box.halfWidth + halfLength * cross + halfWidth * turn;
    }
}
