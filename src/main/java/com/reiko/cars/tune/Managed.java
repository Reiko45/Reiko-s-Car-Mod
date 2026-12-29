package com.reiko.cars.tune;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * An engine with a computer running it: what the maps in that come to, wherever the engine is on them. Every sort of engine wants its spark and its
 * fuel a little different from the next, and different again at other revs and with more or less boost. Nobody's told what it
 * wants: that's what the dyno's for. {@link com.reiko.cars.custom.EnginePower} asks this what to make of it.
 */
public final class Managed {
    /** How much a step of fuel is, in parts of air to one of fuel. */
    public static final double MIXTURE_STEP = 0.3;
    public static final double DIESEL_STEP = 0.8;
    /** The most a computer that listens for knock takes the spark back, in degrees, and what it takes it back to. */
    private static final double SAVES = 8.0;
    private static final double SAFE = 0.97;
    /** What a computer that's set up for another engine makes of this one. */
    private static final double LOST = 0.6;

    public final EngineTune tune;
    public final CustomPart computer;
    private final CustomPart engine;
    private final boolean diesel;
    /** Whether it's got this engine's maps in it, and not another's or none. */
    public final boolean knowsEngine;
    private final boolean seesBoost;
    /** Where this engine differs from the rest, for all its cells. */
    private final double a;
    private final double b;
    private final double c;

    private Managed(EngineTune tune, CustomPart computer, CustomPart engine) {
        this.tune = tune;
        this.computer = computer;
        this.engine = engine;
        this.diesel = Engines.isDiesel(engine);
        this.knowsEngine = tune.engine().equals(Engines.family(engine));
        this.seesBoost = isRight(Lead.AIR);
        int own = Engines.family(engine).hashCode() * 0x9E3779B9;
        this.a = (own & 1023) / 1024.0 * Math.PI * 2.0;
        this.b = (own >> 10 & 1023) / 1024.0 * Math.PI * 2.0;
        this.c = (own >> 20 & 1023) / 1024.0 * Math.PI * 2.0;
    }

    /** What's running {@code engine} in the car {@code build}, or null if it's only what it came with. */
    @Nullable
    public static Managed of(@Nullable Fitted engine, Build build) {
        Fitted computer = build.get(PartSlot.ENGINE_COMPUTER);
        return engine == null || computer == null || Engines.isMotor(engine.part()) ? null : new Managed(computer.tune(), computer.part(), engine.part());
    }

    public boolean isRight(Lead lead) {
        return Harness.isRight(tune, computer, engine, lead);
    }

    /** Whether it's the computer that says how much boost there is, and not the dial on the blower. */
    public boolean setsBoost() {
        return computer.stat("boosts") > 0.0F;
    }

    /** How hard the engine works with the pedal down and {@code blown} of its boost up, as a row of the maps. */
    public static double load(double blown) {
        return Table.FULL + 2.0 * Mth.clamp(blown, 0.0, 1.0);
    }

    // ---- what the factory set it to ----

    /** Degrees before the top of the stroke, as it came: more with more revs, less with boost. */
    public static double factorySpark(CustomPart engine, double revs, double load) {
        double light = Math.max(0.0, Table.FULL - load);
        double boosted = Math.max(0.0, load - Table.FULL);
        return Engines.isDiesel(engine) ? 4.0 + 10.0 * revs + light - boosted : 8.0 + 22.0 * Math.min(1.0, revs * 1.25) + 4.0 * light - 3.5 * boosted;
    }

    /** Parts of air to one of fuel, as it came: 14.7 rolling along, and richer the harder it works. */
    public static double factoryMixture(CustomPart engine, double load) {
        double[] rows = Engines.isDiesel(engine) ? new double[] {42.0, 30.0, 22.0, 20.0, 18.0} : new double[] {14.7, 14.1, 12.9, 12.2, 11.5};
        double at = Mth.clamp(load, 0.0, rows.length - 1.0);
        int row = Math.min(rows.length - 2, (int) at);
        return rows[row] + (rows[row + 1] - rows[row]) * (at - row);
    }

    public static double step(CustomPart engine) {
        return Engines.isDiesel(engine) ? DIESEL_STEP : MIXTURE_STEP;
    }

    /** What it's really getting: degrees, and parts of air to one of fuel. */
    public double degrees(double revs, double load, double early) {
        return factorySpark(engine, revs, load) + early;
    }

    public double mixture(double load, double rich) {
        return factoryMixture(engine, load) - step(engine) * rich;
    }

    // ---- what the engine gets ----

    /**
     * How many degrees earlier than the factory's its spark comes. A computer that can't tell there's any boost goes on using the row for none: that's a good
     * deal too early, and too lean.
     */
    public double spark(double revs, double load) {
        return seesBoost || load <= Table.FULL ? tune.spark().at(revs, load)
                : tune.spark().at(revs, Table.FULL) + factorySpark(engine, revs, Table.FULL) - factorySpark(engine, revs, load);
    }

    /** And how many steps richer its fuel is. */
    public double fuel(double revs, double load) {
        return seesBoost || load <= Table.FULL ? tune.fuel().at(revs, load)
                : tune.fuel().at(revs, Table.FULL) + (factoryMixture(engine, load) - factoryMixture(engine, Table.FULL)) / step(engine);
    }

    // ---- what the engine wants ----

    /** The spark that makes the most of it there, in degrees earlier than the factory's. */
    double bestSpark(double revs, double load) {
        return 6.4 + 1.2 * Math.sin(a + 4.3 * revs) + 0.6 * Math.cos(b + 1.9 * load);
    }

    double bestFuel(double revs, double load) {
        return 1.5 + 0.6 * Math.sin(c + 3.7 * revs + 0.8 * load);
    }

    /** What it makes there with those, against what the factory's maps make of it. */
    public double makes(double revs, double load, double early, double rich) {
        double spark = bestSpark(revs, load);
        double fuel = bestFuel(revs, load);
        double most = (1.0 + 0.0016 * (spark * spark - (early - spark) * (early - spark))) * (1.0 + 0.009 * (fuel * fuel - (rich - fuel) * (rich - fuel)));
        return Math.max(0.1, most) * (knowsEngine ? 1.0 : LOST) * (isRight(Lead.CAM) ? 1.0 : 0.85);
    }

    /** How much nearer to knocking it is there than the engine as a whole: hard work at low revs is what does it. */
    public double knocks(double revs, double load) {
        return 0.10 * (0.6 - revs) + 0.03 * Math.sin(b + 5.1 * revs + load) + (knowsEngine ? 0.0 : 0.1);
    }

    /** The spark it settles on, for one that knocks this much: a computer with a knock sensor takes it back until it doesn't, if it can. */
    public double saved(double early, double knock) {
        return diesel || computer.stat("saves") <= 0.0F || knock <= SAFE ? early : early - Math.min(SAVES, (knock - SAFE) / 0.035);
    }

    /**
     * What somebody who'd spent a week at the dyno with {@code engine} would have in {@code computer}: all wired up, near the best it can be in every cell, but richer and
     * later with boost than makes the most of it, by {@code careful} degrees with all of that.
     */
    public static EngineTune dialedIn(CustomPart computer, CustomPart engine, int boost, int limit, int launch, int careful) {
        EngineTune start = EngineTune.base(EngineTune.NEW, engine).withWires(Harness.diagram(computer, engine));
        Managed wants = new Managed(start, computer, engine);
        Table fuel = Table.FACTORY;
        Table spark = Table.FACTORY;
        for (int row = 0; row < Table.ROWS; row++) {
            for (int column = 0; column < Table.COLUMNS; column++) {
                double revs = (column + 1.0) / Table.COLUMNS;
                int boosted = Math.max(0, row - Table.FULL);
                fuel = fuel.with(column, row, row == Table.CRUISE ? -2 : (int) Math.round(wants.bestFuel(revs, row)) + boosted / 2);
                spark = spark.with(column, row, (int) Math.round(wants.bestSpark(revs, row) - careful * boosted / 2.0 - (row >= Table.FULL ? 4.0 * Math.max(0.0, 0.6 - revs) : 0.0)));
            }
        }
        return start.written(start.withFuel(fuel).withSpark(spark).withLimits(boost, limit, launch), computer);
    }

    /** How much more {@code car}'s engine makes with what's in its computer than it would with the factory's maps, or 0 if it hasn't a computer: 0.05 for a twentieth. */
    public static double gained(CustomCar car) {
        com.reiko.cars.custom.EnginePower now = car.stats().engine;
        Fitted computer = car.build().get(PartSlot.ENGINE_COMPUTER);
        if (now.managed == null || computer == null) {
            return 0.0;
        }
        Fitted engine = car.build().get(PartSlot.ENGINE);
        double was = new com.reiko.cars.custom.EnginePower(engine, car.build().with(PartSlot.ENGINE_COMPUTER, computer.withTune(EngineTune.base(computer.tune(), engine.part())))).horsepower;
        return was <= 0.0 ? 0.0 : now.horsepower / was - 1.0;
    }

    // ---- and the rest ----

    /** What it burns rolling along, against the factory's maps: a lean map goes further, until it's so lean that it misses. */
    public double burns() {
        double rich = 0.0;
        double early = 0.0;
        for (int column = 1; column < Table.COLUMNS - 1; column++) {
            rich += tune.fuel().get(column, Table.CRUISE) / (Table.COLUMNS - 2.0);
            early += tune.spark().get(column, Table.CRUISE) / (Table.COLUMNS - 2.0);
        }
        double misses = Math.max(0.0, -rich - 6.0) * 0.06;
        return (1.0 + 0.025 * rich + misses) * (1.0 - 0.004 * Mth.clamp(early, -20.0, 9.0) + 0.01 * Math.max(0.0, early - 12.0)) * (knowsEngine ? 1.0 : 1.35)
                * (isRight(Lead.OXYGEN) ? 1.0 : 1.12) * (isRight(Lead.COOLANT) ? 1.0 : 1.08);
    }

    /** How hot it runs for what isn't wired up. */
    public double runsHot() {
        return isRight(Lead.COOLANT) ? 1.0 : 1.15;
    }

    /** How lumpy it is, for the same reason. */
    public double lope() {
        return isRight(Lead.CAM) && knowsEngine ? 0.0 : 0.6;
    }

    /** How well it answers the pedal. */
    public double answers() {
        return isRight(Lead.THROTTLE) ? 1.0 : 0.88;
    }

    /** Where it cuts the revs, against where the engine's own redline is. */
    public double limit() {
        return 1.0 + tune.limit() / 100.0;
    }
}
