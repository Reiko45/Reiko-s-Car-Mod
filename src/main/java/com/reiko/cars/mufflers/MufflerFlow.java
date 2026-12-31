package com.reiko.cars.mufflers;

import com.reiko.cars.mufflers.MufflerDesign.Extra;
import com.reiko.cars.mufflers.MufflerDesign.Room;
import com.reiko.cars.sound.Muffling.Kind;
import net.minecraft.util.Mth;

/**
 * How much a muffler's in the way of an engine: what's burnt has to be pushed out through it, and what that takes doesn't go to the wheels. It goes by how fast the gas
 * has to go through a pipe that wide, and by how often it has to find a hole, or turn round.
 *
 * @param design what it goes through
 * @param litres how big the engine is, for each pipe that it has out of the back
 * @param blown  how much more goes through it than the engine would breathe by itself: 1 for one that nothing blows into
 */
public record MufflerFlow(MufflerDesign design, double litres, double blown) {
    /** The most one adds: as much as there is to be had for not having an ordinary one on. */
    public static final double MOST = 0.035;
    /** And the most one takes away, however bad it is. */
    public static final double LEAST = -0.09;
    /** How much more room gas takes up when it's that hot, and what a cubic meter of it weighs then. */
    private static final double SWELLS = 2.4;
    private static final double HEAVY = 0.46;
    /** What a kilopascal costs, as a share of what the engine makes. */
    private static final double COSTS = 0.0030;
    /** Slower than this, in meters a second, gas dawdles; and what that costs at worst. */
    private static final double DAWDLES = 24.0;
    private static final double SLACK = 0.016;

    /** What the gas goes through in {@code design} one after another, in times what it takes to get it moving in the first place. */
    static double squeezes(MufflerDesign design) {
        double out = 0.12 + (design.extra() == Extra.WHISTLE ? 0.7 : 0.0);
        for (Room room : design.rooms()) {
            double tune = room.tune() / (double) MufflerDesign.TUNES;
            out += switch (room.kind()) {
                case OPEN -> 0.35 + 0.9 * tune;
                case PACKED -> 0.012 * room.length() * 0.5 + 0.03;
                case RESONATOR -> 0.05 + 0.03 * tune;
                case TURN -> 2.3 - 0.5 * tune;
            };
        }
        return out;
    }

    /** How fast the gas goes through it with the engine turning at {@code rpm}, in meters a second. */
    public double speed(double rpm) {
        double wide = design.inches() * 0.0254;
        return litres / 1000.0 / 2.0 * rpm / 60.0 * blown * SWELLS / (Math.PI / 4.0 * wide * wide);
    }

    /** How hard the engine has to push to get rid of it, in kilopascals. */
    public double pressure(double rpm) {
        double fast = speed(rpm);
        return squeezes(design) * HEAVY / 2.0 * fast * fast / 1000.0;
    }

    /** What it does for an engine that's at its best at {@code peak} revs a minute, as a share of all that makes: against having an ordinary muffler on it. */
    public double gain(double peak) {
        double slack = SLACK * Mth.clamp(1.0 - speed(peak * 0.45) / DAWDLES, 0.0, 1.0);
        return Math.max(LEAST, MOST - COSTS * pressure(peak) - slack);
    }
}
