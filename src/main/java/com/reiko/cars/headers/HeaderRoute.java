package com.reiko.cars.headers;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Which way the pipes of a {@link HeaderPlan} go on one side of an engine: out of the ports, by way of where they've been drawn, and side by side into what
 * joins them up; how long that makes each, and what's wrong with it, if anything is.
 */
public final class HeaderRoute {
    /** How far a pipe goes straight out of its port, and straight in at the other end, in pixels. */
    private static final float STUB = 0.75F;
    /** How gently pipe's bent if there's room, and how tightly it can be before it kinks: from the bend's middle to the pipe's, in widths of the pipe. */
    private static final float EASY = 1.7F;
    private static final float KINKS = 0.85F;
    /** How far apart places on a pipe are that are looked at, to see if it's run into anything. */
    private static final float STEP = 0.34F;

    /** What's the matter with a pipe. */
    public enum Trouble {
        /** Bent so tightly that it'd kink; run through the engine or what's on it; through another pipe; or too near the road, the hood, the fan or a wheel. */
        KINK, ENGINE, PIPE, ROOM
    }

    /**
     * One pipe.
     *
     * @param way the middle of it, all the way along: close together where it bends
     * @param corners where it'd turn if it turned at once: its port first, and where it ends last
     * @param length how long that is, in inches
     * @param bend how far it turns in all, in degrees, and {@code tightest} how tightly at the worst, in widths of the pipe
     */
    public record Pipe(float[][] way, float[][] corners, float length, float bend, float tightest) {
    }

    public final Flank flank;
    public final HeaderPlan plan;
    public final List<Pipe> pipes;
    /** Where what joins them up starts, where it ends, and which way it goes. */
    public final float[] inlet;
    public final float[] outlet;
    public final float[] axis;
    /** Which way's across that, and which is up it: what {@link #slot} counts in. */
    public final float[] across;
    public final float[] up;
    /** Which of the places in the end of that each pipe has. */
    private final int[] seats;
    @Nullable
    private Trouble[] troubles;

    public HeaderRoute(HeaderPlan plan, Flank flank, float[] outlet) {
        this.plan = plan;
        this.flank = flank;
        this.outlet = outlet;
        this.axis = plan.turbo() ? new float[] {0, 1, 0} : new float[] {0, 0, 1};
        this.across = plan.turbo() ? new float[] {0, 0, 1} : new float[] {1, 0, 0};
        this.up = plan.turbo() ? new float[] {1, 0, 0} : new float[] {0, 1, 0};
        this.inlet = along(outlet, axis, -plan.joint());
        this.seats = seats(this);
        List<Pipe> pipes = new ArrayList<>();
        for (int i = 0; i < plan.layout().pipes; i++) {
            pipes.add(pipe(i, point(i, 0), point(i, 1)));
        }
        this.pipes = List.copyOf(pipes);
    }

    /** On the engine it was drawn up on. */
    public static HeaderRoute of(HeaderPlan plan) {
        Flank flank = Flank.of(plan.layout());
        return new HeaderRoute(plan, flank, flank.outlet(plan.turbo()));
    }

    /** Where pipe {@code pipe} goes by, for the {@code which}th time, on this engine: moved as its ends are, from where they were on the one it was drawn on. */
    public float[] point(int pipe, int which) {
        float[] at = plan.point(pipe, which).place();
        Flank own = Flank.of(plan.layout());
        if (own != flank || plan.turbo()) {
            float[] end = own.outlet(plan.turbo());
            float t = (which + 1.0F) / (HeaderPlan.EACH + 1.0F);
            at[0] += (flank.portX - own.portX) * (1.0F - t) + (outlet[0] - end[0]) * t;
            at[1] += (flank.portY - own.portY) * (1.0F - t) + (outlet[1] - end[1]) * t;
            at[2] += (flank.ports[pipe] - own.ports[pipe]) * (1.0F - t) + (outlet[2] - end[2]) * t;
        }
        return at;
    }

    // ---- where they meet ----

    /** Where place {@code seat} of {@code n} is in the end of what joins them up, across it and up it, in pixels from the middle; those that are joined first are side by side. */
    public static float[] slot(int n, int seat, float r) {
        float g = 2.06F * r;
        return switch (n) {
            case 2 -> new float[] {(seat - 0.5F) * g, 0.0F};
            case 3 -> seat == 2 ? new float[] {0.0F, 0.577F * g} : new float[] {(seat - 0.5F) * g, -0.289F * g};
            case 4 -> new float[] {(seat % 2 - 0.5F) * g, (seat / 2 - 0.5F) * g};
            default -> new float[] {(seat % 3 - 1) * g, (seat / 3 - 0.5F) * g};
        };
    }

    /** Which of two (0 or 1) pipe {@code i} of {@code n} is joined into first, so that those that fire one after the other aren't. */
    public static int pair(int n, int i) {
        return n == 6 ? i / 3 : i == 0 || i == n - 1 ? 0 : 1;
    }

    /** Which place each pipe has: whichever way round has them all going the least out of their way. */
    private static int[] seats(HeaderRoute route) {
        int n = route.plan.layout().pipes;
        float[][] from = new float[n][];
        for (int i = 0; i < n; i++) {
            float[] at = route.point(i, HeaderPlan.EACH - 1);
            float[] off = minus(at, route.inlet);
            from[i] = new float[] {dot(off, route.across), dot(off, route.up)};
        }
        int[] best = new int[n];
        float[] least = {Float.MAX_VALUE};
        seat(route, from, new int[n], 0, 0, 0.0F, best, least);
        return best;
    }

    private static void seat(HeaderRoute route, float[][] from, int[] seats, int i, int taken, float so, int[] best, float[] least) {
        int n = seats.length;
        if (so >= least[0]) {
            return;
        }
        if (i == n) {
            least[0] = so;
            System.arraycopy(seats, 0, best, 0, n);
            return;
        }
        for (int seat = 0; seat < n; seat++) {
            if ((taken & 1 << seat) != 0) {
                continue;
            }
            int half = n / 2;
            if (route.plan.pairs() && i > 0 && (seat / half == seats[0] / half) != (pair(n, i) == pair(n, 0))) {
                continue;
            }
            float[] slot = slot(n, seat, route.plan.radius());
            // (Weighed so that a pipe from further off has more say in which side it comes in on.)
            float x = from[i][0] - slot[0] * 3.0F;
            float y = from[i][1] - slot[1] * 3.0F;
            seats[i] = seat;
            seat(route, from, seats, i + 1, taken | 1 << seat, so + x * x + y * y, best, least);
        }
    }

    public int seat(int pipe) {
        return seats[pipe];
    }

    /** Where pipe {@code pipe} ends. */
    public float[] end(int pipe) {
        float[] slot = slot(plan.layout().pipes, seats[pipe], plan.radius());
        return along(along(inlet, across, slot[0]), up, slot[1]);
    }

    // ---- one pipe ----

    /** Pipe {@code i}, if it went by {@code a} and {@code b}. */
    Pipe pipe(int i, float[] a, float[] b) {
        float[] port = {flank.portX, flank.portY, flank.ports[i]};
        float[] out = {port[0] + flank.outX * STUB, port[1] + flank.outY * STUB, port[2]};
        float[] end = end(i);
        return bent(new float[][] {port, out, a, b, along(end, axis, -STUB), end}, plan.radius() * 2.0F);
    }

    /** A pipe {@code wide} across that goes by {@code corners}, with each of them rounded off as gently as there's room for. */
    public static Pipe bent(float[][] corners, float wide) {
        List<float[]> way = new ArrayList<>();
        way.add(corners[0]);
        float length = 0.0F;
        float bend = 0.0F;
        float tightest = 99.0F;
        float[] last = corners[0];
        int n = corners.length;
        for (int k = 1; k < n - 1; k++) {
            float[] in = minus(corners[k], corners[k - 1]);
            float[] on = minus(corners[k + 1], corners[k]);
            float before = size(in);
            float after = size(on);
            if (before < 1.0E-3F || after < 1.0E-3F) {
                continue;
            }
            in = times(in, 1.0F / before);
            on = times(on, 1.0F / after);
            double turn = Math.acos(Math.clamp(dot(in, on), -1.0F, 1.0F));
            if (turn < 0.02) {
                continue;
            }
            bend += (float) Math.toDegrees(turn);
            float tan = (float) Math.tan(Math.min(turn, 3.1) / 2.0);
            float room = Math.min(k == 1 ? before * 0.98F : before * 0.5F, k == n - 2 ? after * 0.98F : after * 0.5F);
            float tangent = Math.min(EASY * wide * tan, room);
            float r = tangent / tan;
            if (turn > 0.2) {
                tightest = Math.min(tightest, r / wide);
            }
            float[] from = along(corners[k], in, -tangent);
            length += size(minus(from, last));
            way.add(from);
            // Round an arc: `middle` is what it goes round.
            float[] inward = unit(minus(on, times(in, dot(in, on))));
            float[] middle = along(from, inward, r);
            int steps = Math.max(1, (int) Math.ceil(turn / 0.3));
            for (int step = 1; step <= steps; step++) {
                double at = turn * step / steps;
                way.add(along(along(middle, inward, -r * (float) Math.cos(at)), in, r * (float) Math.sin(at)));
            }
            length += r * (float) turn;
            last = way.getLast();
        }
        length += size(minus(corners[n - 1], last));
        way.add(corners[n - 1]);
        return new Pipe(way.toArray(float[][]::new), corners, length * HeaderPlan.INCHES, bend, tightest);
    }

    /** Places along {@code pipe}, {@link #STEP} apart. */
    static float[][] spots(Pipe pipe) {
        List<float[]> out = new ArrayList<>();
        float left = 0.0F;
        float[][] way = pipe.way;
        for (int i = 1; i < way.length; i++) {
            float[] on = minus(way[i], way[i - 1]);
            float long_ = size(on);
            while (left < long_) {
                out.add(along(way[i - 1], on, left / long_));
                left += STEP;
            }
            left -= long_;
        }
        out.add(way[way.length - 1]);
        return out.toArray(float[][]::new);
    }

    // ---- what's wrong ----

    /** What's the matter with each pipe, or null for one that's all right. */
    public Trouble[] troubles() {
        if (troubles == null) {
            int n = pipes.size();
            Trouble[] out = new Trouble[n];
            float[][][] spots = new float[n][][];
            for (int i = 0; i < n; i++) {
                spots[i] = spots(pipes.get(i));
            }
            float r = plan.radius();
            for (int i = 0; i < n; i++) {
                if (pipes.get(i).tightest < KINKS) {
                    out[i] = Trouble.KINK;
                    continue;
                }
                for (int k = 3; k < spots[i].length && out[i] != Trouble.ENGINE; k++) {
                    float[] at = spots[i][k];
                    if (flank.away(at[0], at[1], at[2]) < r * 0.8F) {
                        out[i] = Trouble.ENGINE;
                    } else if (isOut(at)) {
                        out[i] = Trouble.ROOM;
                    }
                }
                if (out[i] == null && meets(spots[i], spots[i], r, true)) {
                    out[i] = Trouble.PIPE;
                }
            }
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    if (meets(spots[i], spots[j], r, false)) {
                        out[i] = out[i] == null ? Trouble.PIPE : out[i];
                        out[j] = out[j] == null ? Trouble.PIPE : out[j];
                    }
                }
            }
            troubles = out;
        }
        return troubles;
    }

    private boolean isOut(float[] at) {
        return at[1] < Flank.LOWEST - 0.05F || at[1] > flank.highest() || at[0] > Flank.WIDEST || at[2] < flank.foremost() - 0.05F;
    }

    private static boolean meets(float[][] a, float[][] b, float r, boolean same) {
        float near = 2.0F * r * 0.9F;
        int skip = (int) Math.ceil(2.0F * r * 2.4F / STEP) + 1;
        for (int i = 0; i < a.length; i++) {
            for (int j = same ? i + skip : 0; j < b.length; j++) {
                float x = a[i][0] - b[j][0];
                float y = a[i][1] - b[j][1];
                float z = a[i][2] - b[j][2];
                if (x * x + y * y + z * z < near * near) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether it can be made. */
    public boolean isSound() {
        for (Trouble trouble : troubles()) {
            if (trouble != null) {
                return false;
            }
        }
        return true;
    }

    // ---- in short ----

    /** How long the pipes are, taken together, in inches. */
    public float length() {
        float all = 0.0F;
        for (Pipe pipe : pipes) {
            all += pipe.length;
        }
        return all / pipes.size();
    }

    /** How much longer the longest is than the shortest, in inches. */
    public float spread() {
        float least = Float.MAX_VALUE;
        float most = 0.0F;
        for (Pipe pipe : pipes) {
            least = Math.min(least, pipe.length);
            most = Math.max(most, pipe.length);
        }
        return most - least;
    }

    /** How far each pipe turns, taken together, in degrees. */
    public float bend() {
        float all = 0.0F;
        for (Pipe pipe : pipes) {
            all += pipe.bend;
        }
        return all / pipes.size();
    }

    /** Every inch of pipe in it, on both sides. */
    public float pipe() {
        return length() * pipes.size() * plan.layout().banks;
    }

    // ---- sums ----

    static float[] along(float[] at, float[] way, float far) {
        return new float[] {at[0] + way[0] * far, at[1] + way[1] * far, at[2] + way[2] * far};
    }

    static float[] minus(float[] a, float[] b) {
        return new float[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static float[] times(float[] a, float by) {
        return new float[] {a[0] * by, a[1] * by, a[2] * by};
    }

    static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static float size(float[] a) {
        return (float) Math.sqrt(dot(a, a));
    }

    static float[] unit(float[] a) {
        float size = size(a);
        return size < 1.0E-5F ? new float[] {0, 1, 0} : times(a, 1.0F / size);
    }
}
