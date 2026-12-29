package com.reiko.cars.electric;

import com.reiko.cars.car.FuelType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import org.jetbrains.annotations.Nullable;

/**
 * What an electric motor does for a car with an engine, or what an engine does for an electric car. The first is a hybrid: a motor on
 * the engine's belt, or behind it, or at whichever end of the car it doesn't drive; and a little pack to run that from, which the
 * engine and the brakes fill up again. The other's a range extender: an engine that never turns a wheel, and only makes electricity.
 *
 * <p>What a car's said to do is what it does with both of them pushing. {@link Going} is what's left of that with only one.
 */
public final class HybridStats {
    /** MJ a tick, or an engine's MJ, that comes out of a range extender as electricity. */
    public static final double EXTENDS = 0.35;

    /** How fast it goes, and how hard it pulls, as shares of what it does with everything pushing. */
    public record Going(double speed, double pull) {
        public static final Going ALL = new Going(1.0, 1.0);
    }

    /** What its electric motors make between them, in horsepower, as far as its little pack can give it to them. */
    public final double assist;
    /** The share of that that's on the belt, and can only help the engine along. */
    public final double belted;
    /** Whether they turn the wheels the engine doesn't. */
    public final boolean across;
    /** The MJ of electricity its little pack holds; and the most a tick it can be charged with. */
    public final double holds;
    public final double fill;
    /** Whether that can be plugged in. */
    public final boolean plugs;

    /** What a range extender makes, in MJ a tick; how much gasoline there is for it, in MJ; and how much it burns making a tick's worth. */
    public final double makes;
    public final double tank;
    public final double burns;

    /** The engine on its own, and the electric motors on theirs: nothing, if they can't move it. Filled in once it's known what everything weighs. */
    public Going engine = Going.ALL;
    public Going motors = new Going(0.0, 0.0);
    /** MJ of electricity it takes to go a block. */
    public double perBlock;

    private HybridStats(Build build, boolean electric) {
        double most = good(build, PartSlot.HYBRID_PACK, "push");
        double belt = good(build, PartSlot.ALTERNATOR, "assist");
        double motor = good(build, PartSlot.ASSIST_MOTOR, "assist");
        double all = electric ? 0.0 : Math.min(most, belt + motor);
        this.assist = all;
        this.belted = belt + motor <= 0.0 ? 0.0 : belt / (belt + motor);
        this.across = all > 0.0 && stat(build, PartSlot.ASSIST_MOTOR, "across") > 0.0;
        this.holds = electric ? 0.0 : good(build, PartSlot.HYBRID_PACK, "store") * FuelType.ELECTRIC.bucketEnergy;
        this.fill = most * 0.12;
        this.plugs = holds > 0.0 && stat(build, PartSlot.HYBRID_PACK, "plug") > 0.0;
        this.makes = electric ? good(build, PartSlot.GENERATOR, "makes") : 0.0;
        this.tank = makes > 0.0 ? stat(build, PartSlot.GENERATOR, "tank") * FuelType.GASOLINE.bucketEnergy : 0.0;
        this.burns = makes <= 0.0 ? 0.0 : stat(build, PartSlot.GENERATOR, "makes") / EXTENDS * build.part(PartSlot.GENERATOR).stat("thirst", 1.0F);
    }

    /** What there is of that in {@code build}, or null if it's a plain car. */
    @Nullable
    public static HybridStats of(Build build, boolean electric) {
        HybridStats stats = new HybridStats(build, electric);
        return stats.isHybrid() || stats.isExtended() ? stats : null;
    }

    private static double good(Build build, PartSlot slot, String name) {
        Fitted fitted = build.get(slot);
        return fitted == null ? 0.0 : fitted.good(name);
    }

    private static double stat(Build build, PartSlot slot, String name) {
        CustomPart part = build.part(slot);
        return part == null ? 0.0 : part.stat(name);
    }

    /** An engine with an electric motor to help it. */
    public boolean isHybrid() {
        return assist > 0.0 && holds > 0.0;
    }

    /** An electric car with an engine to keep it going. */
    public boolean isExtended() {
        return makes > 0.0;
    }

    /** Whether its motors can move it with the engine off. */
    public boolean goesAlone() {
        return isHybrid() && motors.speed > 0.0;
    }

    /** What its other tank or pack holds, in MJ of whatever it is: electricity for a hybrid, gasoline for a range extender. */
    public double reserve() {
        return isExtended() ? tank : holds;
    }

    /** About how many blocks it goes with the engine off. */
    public double blocksAlone() {
        return goesAlone() && perBlock > 0.0 ? holds / perBlock : 0.0;
    }
}
