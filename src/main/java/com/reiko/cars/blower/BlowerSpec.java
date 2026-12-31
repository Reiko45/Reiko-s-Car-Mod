package com.reiko.cars.blower;

import com.reiko.cars.turbo.TurboSpec;

/**
 * A supercharger that's been built by hand, in numbers, with the pulleys and the belt that turn it. What it does on one engine is a {@link BlowerCurve}.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 *
 * @param sort    how it blows
 * @param litres  how much air goes through it for each time round; for a wheel, how wide that is in millimeters
 * @param length  how long its rotors are, in inches
 * @param gap     how much room there is between them, in thousandths of an inch: the most there is anywhere, which is what leaks
 * @param tight   the same where it's least, which is what touches
 * @param leaks   how badly what gets back through that matters, for how they're cut (1)
 * @param well    how well it does its work at its very best, 0 to 1
 * @param home    the psi it does that at
 * @param ratio   how many times it goes round for each time the engine does; for a wheel, that's the pulley, and {@code steps} is what the gears in it make of that
 * @param steps   see there
 * @param turns   the revs it's good for: past that, something in it isn't
 * @param edge    for a wheel, how fast its edge can go, in meters a second
 * @param flows   for a wheel, how much air it moves, against an ordinary one of the size
 * @param rubs    the horsepower it takes to turn it at all that, without it doing any work
 * @param grows   how many thousandths its rotors grow for each hundred degrees the air's heated by
 * @param slack   and how many its bearings let them move about, flat out
 * @param grip    the horsepower the belt carries at 6,000 revs, on pulleys of the usual sizes
 * @param toothed whether that has teeth: it can't slip, then, so it snaps
 * @param snout   the horsepower the shaft it's driven by takes
 * @param sips    how much more an engine drinks for having to turn it, just going along
 */
public record BlowerSpec(Sort sort, double litres, double length, double gap, double tight, double leaks, double well, double home, double ratio, double steps, double turns, double edge,
        double flows, double rubs, double grows, double slack, double grip, boolean toothed, double snout, double sips) {
    /** The ways there are to blow. */
    public enum Sort {
        /** Two rotors carry the air round the outside, and it's squeezed when it gets there: a good deal of heat for the money. */
        ROOTS,
        /** Two that screw into each other squeeze it on the way. */
        SCREW,
        /** A turbo's wheel, on gears instead of the exhaust: the faster it's turned, the more there is, and twice as fast is four times as much. */
        WHEEL
    }

    /** The horsepower's worth of air a wheel has in it. */
    public double feeds() {
        return TurboSpec.airFor(litres) * flows;
    }
}
