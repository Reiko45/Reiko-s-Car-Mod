package com.reiko.cars.service;

import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.util.Mth;

/**
 * What a car that wants servicing is like to drive: worked out from its {@link Service} and what's on it, the same on the server and for
 * whoever's driving. None of it says outright what's wrong, which is for its driver to work out.
 */
public final class Symptoms {
    /** A car there's nothing wrong with. */
    public static final Symptoms NONE = new Symptoms();
    /** A diesel's glow plugs don't matter once it's as warm as this. */
    public static final float WARM = 45.0F;
    /** Filters, belts and pads this worn start to show it. */
    public static final float WORN = 0.25F;
    /** With more of its cylinders dead than this, it won't run. */
    private static final double TOO_MANY = 0.6;

    public final int cylinders;
    /** The cylinders that never fire, a bit for each, and the ones that miss now and then. */
    public final int dead;
    public final int weak;
    /** How much of its power it has, what it burns against the usual, how hot it runs, and how many degrees hotter still when it's going slowly. */
    public final double power;
    public final double fuel;
    public final double heat;
    public final double crawlHeat;
    /** How much of what the alternator makes gets into the battery. */
    public final double charging;
    /** How fast its oil goes off, against the usual. */
    public final double oil;
    public final boolean lean;
    public final boolean rich;
    /** Its belt's there but worn enough to squeal, or it slips; or it isn't there. */
    public final boolean squeals;
    public final boolean slips;
    public final boolean beltGone;
    /** How many of a diesel's glow plugs don't glow, as a share. */
    public final double unlit;

    private Symptoms() {
        cylinders = dead = weak = 0;
        power = fuel = heat = charging = oil = 1.0;
        crawlHeat = 0.0;
        lean = rich = squeals = slips = beltGone = false;
        unlit = 0.0;
    }

    private Symptoms(CustomCar car, Service is, EngineSpots spots) {
        Build build = car.build();
        cylinders = spots.cylinders();
        boolean diesel = build.part(PartSlot.ENGINE).stat("fuel") == 1.0F;
        int out = 0;
        int misses = 0;
        for (int i = 0; i < cylinders; i++) {
            Plug plug = is.plug(i);
            if (!plug.isIn() || !diesel && (plug.isDead() || is.isCoilDead(i))) { // (a hole where one was lets everything out, in a diesel too)
                out |= 1 << i;
            } else if (!diesel && plug.isWeak()) {
                misses |= 1 << i;
            }
        }
        int cold = 0;
        for (int i = 0; diesel && i < cylinders; i++) {
            cold += is.plug(i).isDead() ? 1 : 0;
        }
        dead = out;
        weak = misses;
        unlit = cold / (double) cylinders;
        double missing = missing();
        float air = build.has(PartSlot.INTAKE) ? is.airFilter() : 1.0F;
        double choked = Mth.clamp(1.0 - air / WORN, 0.0, 1.0);
        lean = is.has(Fault.HOSE) && Fault.HOSE.canBe(car) || is.has(Fault.FUEL_FILTER) && Fault.FUEL_FILTER.canBe(car);
        rich = is.has(Fault.SENSOR) || choked > 0.0;
        boolean belted = spots.belt() != null;
        beltGone = belted && is.belt() <= 0.0F;
        slips = belted && !beltGone && is.belt() < 0.1F;
        squeals = belted && !beltGone && is.belt() < WORN;
        double blower = beltGone && build.has(PartSlot.BOOST) && build.part(PartSlot.BOOST).id().startsWith("supercharger") ? 0.7 : 1.0;
        power = (1.0 - missing) * (lean ? 0.86 : 1.0) * (is.has(Fault.SENSOR) ? 0.92 : 1.0) * (1.0 - 0.14 * choked) * blower;
        fuel = (1.0 + 0.5 * missing) * (is.has(Fault.SENSOR) ? 1.35 : 1.0) * (1.0 + 0.2 * choked);
        boolean pumps = belted && build.has(PartSlot.RADIATOR) && !(build.has(PartSlot.WATER_PUMP) && com.reiko.cars.cooling.CoolingSystem.spun(build.part(PartSlot.WATER_PUMP)) == com.reiko.cars.cooling.CoolingSystem.MOTOR); // (the belt turns the water pump)
        boolean stuck = is.has(Fault.THERMOSTAT) && Fault.THERMOSTAT.canBe(car);
        heat = (lean ? 1.12 : 1.0) * (stuck ? 1.55 : 1.0) * (beltGone && pumps ? 1.6 : slips && pumps ? 1.2 : 1.0);
        crawlHeat = is.has(Fault.FAN_RELAY) && Fault.FAN_RELAY.canBe(car) ? 56.0 : 0.0;
        charging = beltGone || is.has(Fault.REGULATOR) ? 0.0 : (slips ? 0.4 : 1.0) * (is.has(Fault.TERMINALS) ? 0.15 : 1.0);
        oil = 1.0 + 1.5 * Mth.clamp(1.0 - is.oilFilter() / 0.5, 0.0, 1.0);
    }

    /** What {@code car}, which is serviced as {@code is}, is like. */
    public static Symptoms of(CustomCar car, Service is) {
        EngineSpots spots = car.isElectric() ? null : EngineSpots.of(car.build().part(PartSlot.ENGINE));
        return spots == null || !CarsConfig.get(CarsConfig.SERVICING) ? NONE : new Symptoms(car, is, spots);
    }

    public static boolean isDiesel(CustomCar car) {
        return car.fuelType() == FuelType.DIESEL;
    }

    /** Whether there's nothing the matter with it that would put its check engine light on. */
    public boolean isWell() {
        return dead == 0 && weak == 0 && !lean && !rich && unlit == 0.0 && heat == 1.0 && crawlHeat == 0.0 && charging >= 0.5;
    }

    /** How much of its engine isn't doing anything, as a share. */
    public double missing() {
        return cylinders == 0 ? 0.0 : (Integer.bitCount(dead) + 0.35 * Integer.bitCount(weak)) / cylinders;
    }

    /** Whether there's enough of it left to run, with the engine at {@code heat}. */
    public boolean runs(float heat) {
        return cylinders == 0 || Integer.bitCount(dead) <= TOO_MANY * cylinders && !isTooCold(heat);
    }

    /** Whether it's a diesel that's too cold to start with none of its glow plugs working. */
    public boolean isTooCold(float heat) {
        return unlit > 0.7 && heat < CustomCar.COLD + 6.0F;
    }

    /** How much of its power it has with the engine at {@code heat}: a cold diesel with dead glow plugs is slow to come round. */
    public double power(float heat) {
        return unlit <= 0.0 || heat >= WARM ? power : power * (1.0 - 0.45 * unlit * Mth.clamp((WARM - heat) / 15.0, 0.0, 1.0));
    }

    /** How hard it shakes, 0 to 1, and how rough it sounds. */
    public double shake(float heat) {
        return Math.min(1.0, missing() * 2.2 + (heat < WARM ? unlit * 0.6 : 0.0));
    }

    /** What goes for how fast it'll go: that takes a good deal more power for a little more speed. */
    public double speed(float heat) {
        return Math.pow(Math.max(0.05, power(heat)), 0.4);
    }
}
