package com.reiko.cars.nitrous;

import net.minecraft.util.Mth;

/**
 * The two jets in one stage, in thousandths of an inch: how big the hole is that nitrous comes through, and the one that fuel does. Both are kept in one number,
 * in {@link com.reiko.cars.custom.Fitted#setting}; with that 0 they're as they came, which is a mild pair that's about right on anything.
 */
public record StageJets(int nitrous, int fuel) {
    public static final int LEAST = 14;
    public static final int MOST = 140;
    /** The horsepower that comes through one a thousandth wide, with a bottle that's just as warm as it ought to be; and the fuel for it, at three bar. */
    private static final double NITROUS = 0.037;
    private static final double FUEL = 0.1276;
    /** The pressure those are at, in pounds to the square inch, and in bar. */
    public static final double PSI = 950.0;
    private static final double BAR = 3.0;
    /** What a pair that nobody's changed sprays, in horsepower; and how much richer than it need be. */
    public static final double MILD = 75.0;
    private static final double SAFE = 1.08;
    /** How many of them out of a box somebody'd have to go through to be a step richer or leaner, as an engine's maps have steps. */
    public static final double STEP = 0.05;

    public StageJets {
        nitrous = Mth.clamp(nitrous, LEAST, MOST);
        fuel = Mth.clamp(fuel, LEAST, MOST);
    }

    public static boolean isSet(int setting) {
        return setting > 0;
    }

    public static StageJets of(int setting) {
        return new StageJets((setting & 127) + LEAST, (setting >> 7 & 127) + LEAST);
    }

    /** (Never 0: the smallest pair there is counts as a pair somebody's picked by being a size up on the fuel.) */
    public int setting() {
        return Math.max(1 << 7, nitrous - LEAST | fuel - LEAST << 7);
    }

    public StageJets turned(boolean gas, int by) {
        return gas ? new StageJets(nitrous, fuel + by) : new StageJets(nitrous + by, fuel);
    }

    /** What nitrous comes through a jet that size, in horsepower, with {@code psi} behind it. */
    public static double sprays(double jet, double psi) {
        return NITROUS * jet * jet * Math.sqrt(Math.max(0.0, psi) / PSI);
    }

    /** What horsepower there's fuel for through a jet that size, with {@code bar} behind it. */
    public static double feeds(double jet, double bar) {
        return FUEL * jet * jet * Math.sqrt(Math.max(0.0, bar) / BAR);
    }

    /** The jet that sprays so many horsepower through each of {@code nozzles}, with the bottle as it ought to be. */
    public static double spraying(double horsepower, int nozzles) {
        return Math.sqrt(Math.max(0.0, horsepower) / nozzles / NITROUS);
    }

    /** The jet that lets by the fuel for so many, with {@code bar} behind it. */
    public static double feeding(double horsepower, int nozzles, double bar) {
        return Math.sqrt(Math.max(0.0, horsepower) / nozzles / FUEL / Math.sqrt(Math.max(0.05, bar) / BAR));
    }

    /** The best pair there is for {@code horsepower} through so many nozzles, with fuel at {@code bar}. */
    public static StageJets best(double horsepower, int nozzles, double bar) {
        int nitrous = Mth.clamp((int) Math.round(spraying(horsepower, nozzles)), LEAST, MOST);
        return new StageJets(nitrous, (int) Math.ceil(feeding(sprays(nitrous, PSI), 1, bar) - 0.2));
    }

    /** Whether what's fed at {@code intake} is fed at next to no pressure, as a carburetor is. */
    static boolean isLow(@org.jetbrains.annotations.Nullable com.reiko.cars.custom.CustomPart intake) {
        return NitrousSystems.isCarbureted(intake);
    }

    /** What's in a pair that's as it came, on a stage with so many nozzles, with fuel at {@code bar}: no size there is, but just what does it. */
    static double[] factory(double most, int nozzles, double bar) {
        double makes = Math.min(MILD, most);
        return new double[] {spraying(makes, nozzles), feeding(makes * SAFE, nozzles, bar)};
    }
}
