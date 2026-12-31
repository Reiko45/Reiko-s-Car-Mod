package com.reiko.cars.turbo;

import java.util.function.DoubleUnaryOperator;

/**
 * What a turbo that's been built by hand does on one engine, all the way up its revs with the pedal down: what boost it makes, what that's worth, what it
 * costs to push the exhaust through it, and how long it takes to get there. Big wheels need a big engine turning fast before they wake up, and small ones
 * run out of breath at the top.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class TurboCurve implements BoostCurve {
    private static final int STEPS = 60;
    /** How fast air comes off a wheel's edge, against how fast the edge goes. */
    private static final double SLIPS = 0.85;
    private static final double GAS = 1005.0;

    public final TurboSpec turbo;
    public final Plumbing plumbing;
    /** The revs it goes up to. */
    private final double redline;
    private final double[] psi = new double[STEPS + 1];
    private final double[] worth = new double[STEPS + 1];
    private final double[] backs = new double[STEPS + 1];
    private final double[] takes = new double[STEPS + 1];
    private final double[] speed = new double[STEPS + 1];
    private final double[] full = new double[STEPS + 1];

    /** The most boost there is, in psi, and the most that's worth as a share of what the engine makes without it. */
    public final double most;
    public final double boost;
    /** The revs most of it's there from; 0 if it never is. */
    public final double from;
    /** How many seconds it takes to get there from nothing, turning a bit over half its revs. */
    public final double lag;
    /** How hot the air it sends is, against an ordinary turbo's with no intercooler; and how much of the exhaust's heat backs up. */
    public final double warm;
    public final double chokes;
    /** How near the edge of its wheels is to coming apart, at the worst: over 1, it's too fast for them. */
    public final double spin;
    /** The revs that's at; and whether the air goes back through it, and from what revs to what. */
    public final double worst;
    public final double surgesFrom;
    public final double surgesTo;
    /** The most horsepower the engine's asked it for, as a share of what it has air for. */
    public final double used;

    /**
     * {@code makes} is the horsepower the engine makes by itself at some number of revs; {@code doubles}, the psi that'd make as much again, from an ordinary
     * turbo.
     */
    public TurboCurve(TurboSpec turbo, Plumbing plumbing, DoubleUnaryOperator makes, double redline, double doubles) {
        this.turbo = turbo;
        this.plumbing = plumbing;
        this.redline = Math.max(1.0, redline);
        double feeds = turbo.feeds();
        double needs = turbo.needs();
        double top = 0.0;
        double best = 0.0;
        double hot = 0.0;
        double backed = 0.0;
        double fastest = 0.0;
        double fastestAt = 0.0;
        double surgeLow = 0.0;
        double surgeHigh = 0.0;
        double busiest = 0.0;
        for (int i = 1; i <= STEPS; i++) {
            double rpm = this.redline * i / STEPS;
            double plain = Math.max(0.01, makes.applyAsDouble(rpm));
            // What there's exhaust enough for, and what the wastegate lets it have of that. (Half of what makes the difference is the boost itself.)
            double can = Plumbing.SEA * Math.pow(plain / needs, 1.8);
            double makesWith = plain * (1.0 + turbo.asks() / doubles);
            double asks = turbo.asks() + 6.0 * Math.max(0.0, Math.min(can / Math.max(0.1, turbo.asks()), 1.0) * makesWith / turbo.gate() - 1.0);
            double held = can / Math.pow(1.0 + Math.pow(can / asks, 5.0), 0.2);
            // With far too big a wheel for it, the air goes back the way it came.
            double line = (0.042 + 0.0132 * held) * turbo.surges();
            double through = plain * (1.0 + held / doubles) / feeds;
            if (held > 3.0 && through < line) {
                surgeLow = surgeLow == 0.0 ? rpm : surgeLow;
                surgeHigh = rpm;
                held *= Math.pow(through / line, 0.7);
            }
            double well = well(through, turbo.exhaust());
            double pushed = Math.max(0.0, held - plumbing.drops(plain * (1.0 + held / doubles)));
            double share = Math.max(0.0, plumbing.worth(pushed, well, plain * (1.0 + pushed / doubles), doubles));
            // And past what a wheel has air for, there isn't any more.
            double all = plain * (1.0 + share);
            double gets = all / Math.pow(1.0 + Math.pow(all / feeds, 7.0), 1.0 / 7.0);
            double left = Math.max(0.0, gets / plain - 1.0);
            double fits = share <= 0.0 ? 1.0 : left / share;
            double choked = 0.22 * Math.pow(gets / turbo.chokes(), 3.0);
            psi[i] = pushed * fits;
            worth[i] = left;
            backs[i] = 1.0 / (1.0 + choked);
            double fills = plumbing.room() * psi[i] / Plumbing.SEA / (0.65 * Math.max(20.0, plain));
            takes[i] = turbo.takes(plain) + fills;
            // How fast that has its wheels going: faster still when it's trying to move more air than fits.
            speed[i] = Math.sqrt(GAS * Plumbing.AIR * Plumbing.squeezed(held) / (well * SLIPS)) * (1.0 + 0.3 * Math.max(0.0, all / feeds - 0.92));
            if (speed[i] > fastest) {
                fastest = speed[i];
                fastestAt = rpm;
            }
            if (left > best) {
                best = left;
                hot = plumbing.warm(pushed, well, gets);
                backed = choked;
            }
            top = Math.max(top, psi[i]);
            busiest = Math.max(busiest, all / feeds);
        }
        for (int i = 0; i <= STEPS; i++) {
            full[i] = top <= 0.0 ? 0.0 : psi[i] / top;
        }
        double reached = 0.0;
        for (int i = 1; i <= STEPS && reached == 0.0; i++) {
            reached = full[i] >= 0.85 ? this.redline * i / STEPS : 0.0;
        }
        takes[0] = takes[1];
        backs[0] = 1.0;
        this.most = top;
        this.boost = best;
        this.from = reached;
        this.lag = at(takes, this.redline * 0.6);
        this.warm = hot;
        this.chokes = backed;
        this.spin = fastest / turbo.limit();
        this.worst = fastestAt;
        this.surgesFrom = surgeLow;
        this.surgesTo = surgeHigh;
        this.used = busiest;
    }

    /** How well a wheel does its work, with {@code through} of all the air it has going through it: best at two thirds. Little ones never do it as well. */
    private static double well(double through, double mm) {
        double off = Math.min(1.1, through) - 0.62;
        return Math.max(0.48, 0.77 - 0.75 * off * off - Math.max(0.0, 46.0 - mm) * 0.002);
    }

    private double at(double[] of, double rpm) {
        double at = Math.max(0.0, Math.min(STEPS, rpm / redline * STEPS));
        int i = Math.min(STEPS - 1, (int) at);
        return of[i] + (of[i + 1] - of[i]) * (at - i);
    }

    @Override
    public double mostPsi() {
        return most;
    }

    @Override
    public double mostWorth() {
        return boost;
    }

    @Override
    public double warmth() {
        return warm;
    }

    @Override
    public double backsUp() {
        return chokes;
    }

    /** The boost there is at {@code rpm} once it's had time to get there, in psi. */
    @Override
    public double psiAt(double rpm) {
        return at(psi, rpm);
    }

    /** What that's worth, as a share of what the engine makes without it. */
    @Override
    public double worthAt(double rpm) {
        return at(worth, rpm);
    }

    /** What's left of the engine's power at {@code rpm}, after pushing the exhaust out past the wheel. */
    @Override
    public double leavesAt(double rpm) {
        return at(backs, rpm);
    }

    /** How many seconds it takes to spin up, turning at {@code rpm}. */
    public double takesAt(double rpm) {
        return at(takes, rpm);
    }

    /** How fast the edge of its wheels goes at {@code rpm}, in meters a second. */
    public double speedAt(double rpm) {
        return at(speed, rpm);
    }

    /** How fast that turns the shaft, in revs a minute: there's a lot of them. */
    public double shaftAt(double rpm) {
        return speedAt(rpm) * 60.0 / (Math.PI * turbo.intake() * 1.3 / 1000.0);
    }

    public boolean isSurging(double rpm) {
        return surgesFrom > 0.0 && rpm >= surgesFrom && rpm <= surgesTo;
    }
}
