package com.reiko.cars.turbo;

/**
 * What a blower that's been built by hand does on one engine, all the way up its revs with the pedal down: a turbo ({@link TurboCurve}) or a supercharger
 * ({@link com.reiko.cars.blower.BlowerCurve}). It's all that {@link com.reiko.cars.custom.EnginePower} needs to know of either.
 */
public interface BoostCurve {
    /** The boost there is at {@code rpm}, in psi; and what that's worth, as a share of what the engine makes without it. */
    double psiAt(double rpm);

    double worthAt(double rpm);

    /** What's left of the engine's power at {@code rpm} once it's done the work of blowing. */
    double leavesAt(double rpm);

    /** The most boost there is, in psi, and the most that's worth. */
    double mostPsi();

    double mostWorth();

    /** How hot the air it sends is, against an ordinary turbo's with no intercooler; and how much of the exhaust's heat backs up. */
    double warmth();

    default double backsUp() {
        return 0.0;
    }
}
