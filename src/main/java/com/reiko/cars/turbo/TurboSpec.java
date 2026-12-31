package com.reiko.cars.turbo;

/**
 * A turbo that's been built by hand, in numbers: how big its wheels are and what they're made of, what holds them, and what's round them. What it does on
 * one engine is a {@link TurboCurve}.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 *
 * @param count    how many of them there are, all alike: they share the exhaust between them
 * @param intake   the size of the wheel that squeezes the air, in millimeters
 * @param exhaust  the size of the one that the exhaust turns
 * @param housing  how wide the passage round that one is: 0.63 for an ordinary one. Narrow, it's quick; wide, it lets more by
 * @param wakes    how much exhaust it takes to turn it, against an ordinary one of the size
 * @param flows    how much air goes through the intake wheel, against an ordinary one of the size
 * @param passes   how much exhaust gets by the other
 * @param weight   how heavy the exhaust wheel is, against an ordinary one of the size; and the intake one
 * @param light    the same for the intake one
 * @param drag     how hard the bearings hold it back when it's trying to speed up (1)
 * @param limit    how fast the edge of a wheel can go before it comes apart, in meters a second
 * @param surges   how soon the air goes back through it, with too big a wheel for the engine (1)
 * @param asks     the psi the wastegate's set to hold it at
 * @param gate     the horsepower's worth of exhaust that gets out past the wastegate: more, and the boost creeps up
 */
public record TurboSpec(int count, double intake, double exhaust, double housing, double wakes, double flows, double passes, double weight, double light, double drag,
        double limit, double surges, double asks, double gate) {
    /** An ordinary housing. */
    public static final double MIDDLING = 0.63;

    /** The same, with something ahead of it that makes it take {@code times} as much exhaust to turn. */
    TurboSpec waking(double times) {
        return new TurboSpec(count, intake, exhaust, housing, wakes * times, flows, passes, weight, light, drag, limit, surges, asks, gate);
    }

    /** The horsepower there's air for, at the most. */
    public double feeds() {
        return count * airFor(intake) * flows;
    }

    /** The horsepower's worth of air an ordinary wheel of {@code mm} has in it. */
    public static double airFor(double mm) {
        return 0.185 * mm * mm;
    }

    /** The horsepower the engine has to be making by itself before there's exhaust enough to turn it properly. */
    public double needs() {
        double overhung = Math.max(0.0, intake / exhaust - 1.05); // (a little wheel turning a big one has its work cut out)
        return count * exhaustFor(exhaust) * Math.sqrt(housing / MIDDLING) * wakes * (1.0 + 0.8 * overhung);
    }

    /** The same for an ordinary wheel of {@code mm} in an ordinary housing. */
    public static double exhaustFor(double mm) {
        return 0.036 * mm * mm;
    }

    /** The horsepower's worth of exhaust that gets out past the wheel before it backs up into the engine. */
    public double chokes() {
        return count * outFor(exhaust) * housing / MIDDLING * passes;
    }

    /** The same for an ordinary wheel of {@code mm} in an ordinary housing. */
    public static double outFor(double mm) {
        return 0.2 * mm * mm;
    }

    /** How many seconds it takes to spin up on an engine that makes {@code horsepower} by itself just then. */
    public double takes(double horsepower) {
        return lags(count * (0.7 * weight * cube(exhaust) + 0.3 * light * cube(intake)), horsepower) * drag * Math.sqrt(housing / MIDDLING);
    }

    /** The same for wheels that come to {@code heavy}, against one of 50 mm at each end. */
    static double lags(double heavy, double horsepower) {
        return 0.75 * heavy * Math.pow(90.0 / Math.max(25.0, horsepower), 0.7);
    }

    static double cube(double mm) {
        double x = mm / 50.0;
        return x * x * x;
    }
}
