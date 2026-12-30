package com.reiko.cars.assist;

import java.util.ArrayList;
import java.util.List;

/**
 * The shortest ways from one place to another for something that steers like a car, forwards and backwards: bends as tight as it can turn and
 * straight lines, no more than five of them. (Reeds and Shepp worked out in 1990 which ones there are to try.) Lengths are in radii of its
 * tightest turn, x is ahead and y to the left, and angles are in radians, to the left.
 */
final class Curves {
    static final int LEFT = 1;
    static final int STRAIGHT = 0;
    static final int RIGHT = -1;

    /** One bend or straight, {@code length} long: below 0, backwards. */
    record Piece(double length, int steer) {
    }

    private Curves() {
    }

    /** The ways to {@code (x, y)}, facing {@code angle} there: the best first, counting {@code change} for each change of direction. */
    static List<List<Piece>> to(double x, double y, double angle, double change) {
        List<List<Piece>> all = new ArrayList<>();
        for (int which = 0; which < 12; which++) {
            // Each of them forwards and backwards, and turned over left to right.
            add(all, one(which, x, y, angle), 1, 1, x, y, angle);
            add(all, one(which, -x, y, -angle), -1, 1, x, y, angle);
            add(all, one(which, x, -y, -angle), 1, -1, x, y, angle);
            add(all, one(which, -x, -y, angle), -1, -1, x, y, angle);
        }
        all.sort(java.util.Comparator.comparingDouble(way -> cost(way, change)));
        return all;
    }

    static double cost(List<Piece> way, double change) {
        double sum = 0.0;
        double last = 0.0;
        for (Piece piece : way) {
            sum += Math.abs(piece.length) * (piece.length < 0.0 ? 1.15 : 1.0);
            if (last * piece.length < 0.0) {
                sum += change;
            }
            last = piece.length;
        }
        return sum;
    }

    /** Puts it with the rest, the right way round again: if it does end up where it ought to. */
    private static void add(List<List<Piece>> all, double[] way, int time, int side, double x, double y, double angle) {
        if (way == null) {
            return;
        }
        List<Piece> pieces = new ArrayList<>(way.length / 2);
        double px = 0.0;
        double py = 0.0;
        double pa = 0.0;
        for (int i = 0; i < way.length; i += 2) {
            double length = way[i] * time;
            int steer = (int) way[i + 1] * side;
            if (Double.isNaN(length)) {
                return;
            }
            if (Math.abs(length) < 1.0E-6) {
                continue;
            }
            pieces.add(new Piece(length, steer));
            double[] to = along(px, py, pa, length, steer);
            px = to[0];
            py = to[1];
            pa = to[2];
        }
        if (Math.hypot(px - x, py - y) < 1.0E-3 && Math.abs(turn(pa - angle)) < 1.0E-3) {
            all.add(pieces);
        }
    }

    /** Where {@code length} of a bend or a straight gets to. */
    static double[] along(double x, double y, double angle, double length, int steer) {
        if (steer == STRAIGHT) {
            return new double[] {x + length * Math.cos(angle), y + length * Math.sin(angle), angle};
        }
        double to = angle + length * steer;
        return new double[] {x + (Math.sin(to) - Math.sin(angle)) * steer, y - (Math.cos(to) - Math.cos(angle)) * steer, to};
    }

    /** An angle between half a turn one way and half a turn the other. */
    static double turn(double angle) {
        double a = angle % (2.0 * Math.PI);
        return a < -Math.PI ? a + 2.0 * Math.PI : a >= Math.PI ? a - 2.0 * Math.PI : a;
    }

    private static final double QUARTER = Math.PI / 2.0;

    private static double[] one(int which, double x, double y, double phi) {
        double xi = which == 0 || which == 2 || which == 3 || which == 4 || which == 7 || which == 8 ? x - Math.sin(phi) : x + Math.sin(phi);
        double eta = which == 0 || which == 2 || which == 3 || which == 4 || which == 7 || which == 8 ? y - 1.0 + Math.cos(phi) : y - 1.0 - Math.cos(phi);
        double rho = Math.hypot(xi, eta);
        double theta = Math.atan2(eta, xi);
        switch (which) {
            case 0 -> {
                return new double[] {theta, LEFT, rho, STRAIGHT, turn(phi - theta), LEFT};
            }
            case 1 -> {
                if (rho < 2.0) {
                    return null;
                }
                double u = Math.sqrt(rho * rho - 4.0);
                double t = turn(theta + Math.atan2(2.0, u));
                return new double[] {t, LEFT, u, STRAIGHT, turn(t - phi), RIGHT};
            }
            case 2, 3 -> {
                if (rho > 4.0) {
                    return null;
                }
                double a = Math.acos(rho / 4.0);
                double t = turn(theta + QUARTER + a);
                double u = turn(Math.PI - 2.0 * a);
                return which == 2 ? new double[] {t, LEFT, -u, RIGHT, turn(phi - t - u), LEFT} : new double[] {t, LEFT, -u, RIGHT, -turn(t + u - phi), LEFT};
            }
            case 4 -> {
                if (rho > 4.0 || rho < 1.0E-6) {
                    return null;
                }
                double u = Math.acos(1.0 - rho * rho / 8.0);
                double a = Math.asin(Math.min(1.0, 2.0 * Math.sin(u) / rho));
                double t = turn(theta + QUARTER - a);
                return new double[] {t, LEFT, u, RIGHT, -turn(t - u - phi), LEFT};
            }
            case 5 -> {
                if (rho > 4.0) {
                    return null;
                }
                double a = Math.acos(rho <= 2.0 ? (rho + 2.0) / 4.0 : (rho - 2.0) / 4.0);
                double t = turn(theta + QUARTER + (rho <= 2.0 ? a : -a));
                double u = turn(rho <= 2.0 ? a : Math.PI - a);
                return new double[] {t, LEFT, u, RIGHT, -u, LEFT, -turn(phi - t + 2.0 * u), RIGHT};
            }
            case 6 -> {
                double cos = (20.0 - rho * rho) / 16.0;
                if (rho > 6.0 || cos < 0.0 || cos > 1.0 || rho < 1.0E-6) {
                    return null;
                }
                double u = Math.acos(cos);
                double a = Math.asin(Math.min(1.0, 2.0 * Math.sin(u) / rho));
                double t = turn(theta + QUARTER + a);
                return new double[] {t, LEFT, -u, RIGHT, -u, LEFT, turn(t - phi), RIGHT};
            }
            case 7 -> {
                if (rho < 2.0) {
                    return null;
                }
                double u = Math.sqrt(rho * rho - 4.0) - 2.0;
                double t = turn(theta + QUARTER + Math.atan2(2.0, u + 2.0));
                return new double[] {t, LEFT, -QUARTER, RIGHT, -u, STRAIGHT, -turn(t - phi + QUARTER), LEFT};
            }
            case 8 -> {
                if (rho < 2.0) {
                    return null;
                }
                double u = Math.sqrt(rho * rho - 4.0) - 2.0;
                double t = turn(theta + QUARTER - Math.atan2(u + 2.0, 2.0));
                return new double[] {t, LEFT, u, STRAIGHT, QUARTER, RIGHT, -turn(t - phi - QUARTER), LEFT};
            }
            case 9 -> {
                if (rho < 2.0) {
                    return null;
                }
                double t = turn(theta + QUARTER);
                return new double[] {t, LEFT, -QUARTER, RIGHT, -(rho - 2.0), STRAIGHT, -turn(phi - t - QUARTER), RIGHT};
            }
            case 10 -> {
                if (rho < 2.0) {
                    return null;
                }
                double t = turn(theta);
                return new double[] {t, LEFT, rho - 2.0, STRAIGHT, QUARTER, LEFT, -turn(phi - t - QUARTER), RIGHT};
            }
            default -> {
                if (rho < 4.0) {
                    return null;
                }
                double u = Math.sqrt(rho * rho - 4.0) - 4.0;
                double t = turn(theta + QUARTER + Math.atan2(2.0, u + 4.0));
                return new double[] {t, LEFT, -QUARTER, RIGHT, -u, STRAIGHT, -QUARTER, LEFT, turn(t - phi), RIGHT};
            }
        }
    }
}
