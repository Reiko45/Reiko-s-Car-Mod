package com.reiko.cars.turbo;

/**
 * What there is between a blower and the engine: the pipes, an intercooler for the air to go through on the way, and a valve to let it out when the
 * throttle shuts.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 *
 * @param inches  how wide the pipes are, or 0 for none of somebody's own
 * @param bursts  the psi their hoses hold on to
 * @param best    how much of the heat its intercooler takes out of the air at the very best, 0 to 1; 0 for none
 * @param core    the horsepower's worth of air that goes through that without hurrying
 * @param litres  how much air there's room for in it
 * @param valve   what lets the air out
 */
public record Plumbing(double inches, double bursts, double best, double core, double litres, Valve valve) {
    public static final Plumbing NONE = new Plumbing(0.0, 0.0, 0.0, 0.0, 0.0, Valve.NONE);
    /** How far it is from the blower to the engine by way of the front of the car, in meters. */
    private static final double LONG = 2.2;

    /** What happens to the air that's on its way when the driver lets go of the pedal. */
    public enum Valve {
        /** It's nowhere to go but back through the wheel: it chops it up, and stops it. */
        NONE(0.35),
        /** It goes round again. */
        RECIRCULATES(0.80),
        /** It goes out into the open, and everyone hears. */
        VENTS(0.72),
        /** The spark comes so late that the fuel burns in the exhaust, and that keeps it turning. */
        ANTI_LAG(0.96);

        /** How much of its speed the wheel keeps. */
        public final double keeps;

        Valve(double keeps) {
            this.keeps = keeps;
        }
    }

    public boolean hasPipes() {
        return inches > 0.0;
    }

    public boolean isCooled() {
        return best > 0.0;
    }

    /** The horsepower's worth of air the pipes let by before they're in its way. */
    public double flows() {
        return 100.0 * inches * inches;
    }

    /** How much of the heat comes out of the air on the way, making {@code horsepower}. */
    public double cooled(double horsepower) {
        return best <= 0.0 ? 0.0 : best * core / (core + 0.35 * Math.max(0.0, horsepower));
    }

    /** The psi that's lost on the way, making {@code horsepower}. */
    public double drops(double horsepower) {
        double piped = hasPipes() ? 1.1 * square(horsepower / flows()) : 0.0;
        return piped + (isCooled() ? 0.7 * square(horsepower / (1.3 * core)) : 0.0);
    }

    /** All the air it takes to fill it, in litres. */
    public double room() {
        double across = inches * 0.254;
        return Math.PI / 4.0 * across * across * LONG * 10.0 + litres;
    }

    private static double square(double x) {
        return x * x;
    }

    // ---- the air itself ----

    /** How warm it is outside, in kelvin. */
    public static final double AIR = 300.0;
    /** The air outside presses this hard, in psi. */
    public static final double SEA = 14.7;
    /** How well an ordinary blower does its work: the rest of what it takes goes to heating the air. */
    public static final double ORDINARY = 0.74;

    /** How much squeezing it to {@code psi} heats the air by, in degrees, for a wheel that does it as well as {@code well}. */
    public static double heats(double psi, double well) {
        return AIR * squeezed(psi) / well;
    }

    /** The work there is in squeezing it to {@code psi}, as a share of the heat that was in it. */
    public static double squeezed(double psi) {
        return Math.pow(1.0 + Math.max(0.0, psi) / SEA, 0.286) - 1.0;
    }

    /**
     * What {@code psi} is worth, as a share of what the engine makes without it, with the air as cold as this leaves it: {@code well} is how well the blower
     * does its work, and {@code horsepower} what the engine's making. An ordinary one with no intercooler makes one more engine's worth at {@code doubles} psi.
     */
    public double worth(double psi, double well, double horsepower, double doubles) {
        double before = heats(psi, ORDINARY);
        double after = heats(psi, well) * (1.0 - cooled(horsepower));
        return (1.0 + psi / doubles) * Math.sqrt((AIR + before) / (AIR + after)) - 1.0;
    }

    /** How hot the air is that gets to the engine, against how hot it'd be from an ordinary blower with no intercooler. */
    public double warm(double psi, double well, double horsepower) {
        return ORDINARY / well * (1.0 - cooled(horsepower));
    }
}
