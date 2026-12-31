package com.reiko.cars.headers;

/**
 * What a set of headers does for an engine, at every speed it turns at. Each time a cylinder lets go, a wave runs down its pipe, and where the pipes meet, part
 * of it comes back as a pull. If it's back just as the valve's shutting, it pulls the last of the burnt gas out: that's only so at some revs, and how long the
 * pipes are says which. If they aren't all as long as each other, it's at different revs for each, and there's less to it. And they've to be wide enough to let
 * it all out, but no wider, or it dawdles.
 */
public final class HeaderFlow {
    /** How many revs a minute a pipe an inch long would be right for; and how much longer than it is each seems, for what there is of it in the engine. */
    private static final double TUNED = 170000.0;
    private static final double INSIDE = 3.0;
    /** The most the wave's worth, joined all at once, and joined two at a time: less, but over more of the revs. */
    private static final double ALL = 0.09;
    private static final double PAIRS = 0.072;
    /** What it's worth only to have a way out that's round, and nothing in it. */
    private static final double FREE = 0.025;
    /** How much of the wave gets by a turbo. */
    private static final double BEHIND_TURBO = 0.5;
    private static final double CUBIC_INCHES = 61.02;

    /** Revs a minute the wave's right for, and those the pipes are as wide as they should be for. */
    public final double tuned;
    public final double breathes;
    /** How much there is of the wave, 0 to 1, for how even the pipes are; how well they suit it in width; and how little they turn. */
    public final double even;
    public final double fits;
    public final double straight;
    /** How much exhaust a turbo on the end of it needs before it wakes up, against one that's on ready-made pipes. */
    public final double wakes;
    private final double most;
    private final double width;
    private final double dip;
    private final double peak;

    /**
     * @param length how long the pipes are and {@code spread} how much longer the longest is than the shortest, in inches
     * @param bend how far each turns, in degrees
     * @param litres how big the engine is, {@code pipes} how many pipes there are to it, and {@code peak} the revs it's at its best
     * @param rotary whether it's one: each of its rotors lets go every turn, and not every other
     * @param warm how much of the heat the pipes let out: 1 for bare steel, less for what's wrapped up
     */
    public HeaderFlow(HeaderPlan plan, double length, double spread, double bend, double litres, int pipes, double peak, boolean rotary, double warm) {
        this.peak = Math.max(1.0, peak);
        this.tuned = TUNED / (length + INSIDE) * (plan.turbo() ? 1.0 : 1.07 - 0.07 * plan.collector());
        double inside = plan.inches() - 0.13;
        double each = Math.max(1.0, litres * CUBIC_INCHES / Math.max(1, pipes) * (rotary ? 1.2 : 1.0));
        this.breathes = 88200.0 * Math.PI / 4.0 * inside * inside / each;
        this.even = Math.max(0.3, 1.0 - 2.2 * spread / Math.max(1.0, length));
        double off = Math.log(breathes / tuned);
        this.fits = 1.0 / (1.0 + 1.1 * off * off);
        this.straight = Math.max(0.75, 1.0 - 0.0008 * Math.max(0.0, bend - 200.0));
        this.width = (plan.pairs() ? 0.40 : 0.26) * (1.0 + 0.3 * (1.0 - even));
        this.most = (plan.pairs() ? PAIRS : ALL) * even * fits * straight * (1.0 + 0.04 * (plan.collector() - 1)) * (plan.turbo() ? BEHIND_TURBO : 1.0);
        this.dip = (plan.pairs() ? 0.01 : 0.028) * even * (plan.turbo() ? BEHIND_TURBO : 1.0);
        double room = Math.pow((length + 4.0) / 20.0, 0.32) * Math.pow(plan.inches() / 1.75, 0.4);
        this.wakes = plan.turbo() ? Math.clamp(0.93 * room * (1.0 - 0.10 * (1.0 - warm)) * (1.05 - 0.05 * even), 0.78, 1.2) : 1.0;
    }

    /** What it adds at {@code rpm}, as a share of what the engine makes without it; less than nothing where it's in the way. */
    public double gain(double rpm) {
        double x = rpm / tuned;
        double wave = most * (bell((x - 1.0) / width) + 0.32 * bell((x - 0.5) / (width * 0.42)));
        double lull = dip * bell((x - 0.70) / 0.09);
        double choked = 0.17 * Math.pow(Math.max(0.0, rpm / breathes - 0.95), 1.5);
        double dawdles = 0.03 * Math.clamp(1.0 - rpm / (0.42 * breathes), 0.0, 1.0);
        return Math.max(-0.3, FREE * straight * Math.min(1.2, rpm / peak) + wave - lull - choked - dawdles);
    }

    private static double bell(double x) {
        return Math.exp(-x * x);
    }

    /** The most it adds anywhere up to {@code redline}, and the revs that's at. */
    public double[] best(double redline) {
        double[] out = {-1.0, 0.0};
        for (int i = 10; i <= 100; i++) {
            double rpm = redline * i / 100.0;
            if (gain(rpm) > out[0]) {
                out = new double[] {gain(rpm), rpm};
            }
        }
        return out;
    }

    /** What it adds on the whole over the top half of the revs, where it's driven. */
    public double whole(double redline) {
        double sum = 0.0;
        for (int i = 0; i <= 10; i++) {
            sum += gain(redline * (0.5 + 0.05 * i)) / 11.0;
        }
        return sum;
    }
}
