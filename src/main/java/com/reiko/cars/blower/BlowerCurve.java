package com.reiko.cars.blower;

import com.reiko.cars.turbo.BoostCurve;
import com.reiko.cars.turbo.Plumbing;
import java.util.function.DoubleUnaryOperator;

/**
 * What a supercharger that's been built by hand does on one engine, all the way up its revs with the pedal down. Rotors shove the same air through every time
 * they go round, whatever's in the way: more than the engine can swallow, and it piles up, and that's the boost. So it's all in how big they are, and how fast
 * the pulleys have them going; and it's there as soon as the pedal is. What it takes to turn them comes off the front of the crankshaft, though, by way of a belt
 * that only carries so much.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class BlowerCurve implements BoostCurve {
    private static final int STEPS = 60;
    /** How much of an engine's size it fills with air by itself. */
    private static final double FILLS = 0.85;
    /** How many litres a minute get back through a thousandth of an inch, for each inch of rotor, against one psi. */
    private static final double LEAK = 6.5;
    /** The horsepower it takes to squeeze the air for one horsepower's worth of engine, for each whole time the heat in it. */
    private static final double WORK = 0.3056;
    /** How fast air comes off a wheel's edge, against how fast the edge goes. */
    private static final double SLIPS = 0.85;
    private static final double GAS = 1005.0;

    public final BlowerSpec blower;
    public final Plumbing plumbing;
    private final double redline;
    private final double[] psi = new double[STEPS + 1];
    private final double[] worth = new double[STEPS + 1];
    private final double[] leaves = new double[STEPS + 1];
    private final double[] drive = new double[STEPS + 1];
    private final double[] slip = new double[STEPS + 1];

    /** An ordinary turbo's {@code doubles}: what the parts inside an engine make of boost, wherever it's from, goes by that. */
    private static final double FELT = 22.0;

    /** The most boost there is, in psi, and how much more that presses on everything in the engine, as a share of what there was without it. */
    public final double most;
    public final double boost;
    /** The most horsepower it takes to turn it. */
    public final double takes;
    /** How hot the air it sends is, against an ordinary turbo's with no intercooler. */
    public final double warm;
    /** How much more than it carries the belt's asked for, at the worst: over 1, it slips, or it snaps if it can't. The same of the shaft it turns; and the revs that's at. */
    public final double pulls;
    public final double twists;
    public final double worst;
    /** How near it is to turning faster than it's good for: over 1, it is. */
    public final double spin;
    /** How much of the room between its rotors is gone when it's hot: over 1, they touch. */
    public final double touches;
    /** How well it does its work, where it's working hardest. */
    public final double well;

    /**
     * {@code makes} is the horsepower the engine makes by itself at some number of revs; {@code swallows}, how many litres it's got room for in one turn;
     * {@code doubles}, the psi that'd make as much again.
     */
    public BlowerCurve(BlowerSpec blower, Plumbing plumbing, DoubleUnaryOperator makes, double swallows, double redline, double doubles) {
        this.blower = blower;
        this.plumbing = plumbing;
        this.redline = Math.max(1.0, redline);
        double pulled = 0.0;
        for (int i = 1; i <= STEPS; i++) { // (it breathes best where it pulls best)
            pulled = Math.max(pulled, makes.applyAsDouble(this.redline * i / STEPS) / i);
        }
        double top = 0.0;
        double best = 0.0;
        double hot = 0.0;
        double hardest = 0.0;
        double tugs = 0.0;
        double tugsAt = this.redline;
        double wrings = 0.0;
        double close = 0.0;
        double good = 0.0;
        leaves[0] = 1.0;
        slip[0] = 1.0;
        for (int i = 1; i <= STEPS; i++) {
            double rpm = this.redline * i / STEPS;
            double plain = Math.max(0.01, makes.applyAsDouble(rpm));
            double breathes = pulled <= 0.0 ? 1.0 : plain / i / pulled;
            double room = Math.max(0.05, swallows * FILLS * (0.62 + 0.38 * breathes));
            // What it blows depends on how fast it's turning; that, on whether the belt slips; and that, on what it blows. Going round a few times settles it.
            double held = 0.0;
            double holds = 1.0;
            double well = 0.5;
            double power = 0.0;
            double carries = blower.grip() * Math.max(0.15, rpm / 6000.0);
            for (int k = 0; k < 24; k++) {
                double turning = rpm * blower.ratio() * holds;
                double can;
                double through;
                if (blower.sort() == BlowerSpec.Sort.WHEEL) {
                    double edge = Math.PI * blower.litres() * 1.3 / 1000.0 * turning * blower.steps() / 60.0;
                    double asks = plain * (1.0 + held / doubles) / blower.feeds();
                    well = wheel(asks) * blower.well() / 0.77;
                    can = Plumbing.SEA * (Math.pow(1.0 + SLIPS * well * edge * edge / (GAS * Plumbing.AIR), 1.0 / 0.286) - 1.0);
                    can /= Math.pow(1.0 + Math.pow(asks, 8.0), 0.35);
                    through = 1.0;
                } else {
                    double back = LEAK * blower.gap() * blower.leaks() * blower.length() * Math.sqrt(held) / Math.max(100.0, turning);
                    double fast = turning / blower.turns();
                    through = Math.max(0.15, 0.98 - back / blower.litres() - 0.10 * Math.pow(Math.min(1.4, fast), 4.0));
                    can = Plumbing.SEA * Math.max(0.0, blower.litres() * blower.ratio() * holds * through / room - 1.0);
                    well = squeezes(held) * (0.55 + 0.45 * through);
                }
                held += (can - held) * 0.35;
                double worked = plain * (1.0 + held / doubles) / (blower.sort() == BlowerSpec.Sort.WHEEL ? 1.0 : through) * WORK * Plumbing.squeezed(held) / well;
                power = worked + blower.rubs() * Math.pow(turning / blower.turns(), 1.5);
                double let = blower.toothed() || power <= carries ? 1.0 : Math.pow(carries / power, 0.75);
                holds += (let - holds) * 0.35;
            }
            double all = plain * (1.0 + held / doubles);
            double pushed = Math.max(0.0, held - plumbing.drops(all));
            psi[i] = pushed;
            worth[i] = Math.max(0.0, plumbing.worth(pushed, well, all, doubles));
            drive[i] = power;
            slip[i] = holds;
            leaves[i] = Math.max(0.25, 1.0 - power / (plain * (1.0 + worth[i])));
            top = Math.max(top, pushed);
            hardest = Math.max(hardest, power);
            // (What the belt would be asked for, if it held.)
            double wants = power / Math.pow(holds, 1.0 / 0.75);
            if (wants / carries > tugs) {
                tugs = wants / carries;
                tugsAt = rpm;
            }
            wrings = Math.max(wrings, power / (blower.snout() * Math.max(0.15, rpm / 6000.0)));
            if (worth[i] > best) {
                best = worth[i];
                hot = plumbing.warm(pushed, well, all);
                good = well;
            }
            double grown = blower.grows() * Plumbing.heats(held, well) / 100.0 + blower.slack() * Math.pow(rpm * blower.ratio() * holds / blower.turns(), 2.0);
            close = Math.max(close, blower.sort() == BlowerSpec.Sort.WHEEL ? 0.0 : grown / Math.max(0.2, blower.tight()));
        }
        this.most = top;
        this.boost = best * doubles / FELT;
        this.takes = hardest;
        this.warm = hot;
        this.pulls = tugs;
        this.twists = wrings;
        this.worst = tugsAt;
        this.touches = close;
        this.well = good;
        double turned = this.redline * blower.ratio();
        double edge = Math.PI * blower.litres() * 1.3 / 1000.0 * turned * blower.steps() / 60.0;
        this.spin = Math.max(turned / blower.turns(), blower.sort() == BlowerSpec.Sort.WHEEL ? edge / blower.edge() : 0.0);
    }

    /** How well rotors do their work, holding {@code held} psi. */
    private double squeezes(double held) {
        double off = held - blower.home();
        return Math.max(0.35, blower.sort() == BlowerSpec.Sort.SCREW ? blower.well() - 0.0011 * off * off * (off < 0.0 ? 1.0 : 0.7) : blower.well() - 0.0065 * Math.max(0.0, off));
    }

    /** And a wheel, with {@code through} of all the air it has going through it. */
    private static double wheel(double through) {
        double off = Math.min(1.1, through) - 0.62;
        return Math.max(0.45, 0.77 - 0.75 * off * off);
    }

    private double at(double[] of, double rpm) {
        double at = Math.max(0.0, Math.min(STEPS, rpm / redline * STEPS));
        int i = Math.min(STEPS - 1, (int) at);
        return of[i] + (of[i + 1] - of[i]) * (at - i);
    }

    @Override
    public double psiAt(double rpm) {
        return at(psi, rpm);
    }

    @Override
    public double worthAt(double rpm) {
        return at(worth, rpm);
    }

    @Override
    public double leavesAt(double rpm) {
        return at(leaves, rpm);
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

    /** The horsepower it takes to turn it at {@code rpm}, boost and all. */
    public double takesAt(double rpm) {
        return at(drive, rpm);
    }

    /** How much of its speed the belt keeps at {@code rpm}: 1 for all of it. */
    public double holdsAt(double rpm) {
        return at(slip, rpm);
    }

    /** How fast it's turning at {@code rpm}, in revs a minute. */
    public double turnsAt(double rpm) {
        return rpm * blower.ratio() * holdsAt(rpm);
    }

    /** Whether the belt can't hold on. */
    public boolean isSlipping() {
        return !blower.toothed() && pulls > 1.02;
    }
}
