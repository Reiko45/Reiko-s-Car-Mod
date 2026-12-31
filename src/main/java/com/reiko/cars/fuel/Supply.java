package com.reiko.cars.fuel;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * How fuel gets on in one car as it's driven. On its driver's client, whether there's any where it's wanted: carburetors stumble when the pedal's stamped on, their
 * bowls slop over in a long hard corner, and a tank that's nearly empty lets the pump suck air there. On the server, what runs out on the road. (None of that ever
 * happens to what comes in one piece.)
 */
public final class Supply {
    /** The weight, in times its own, that a car has to be thrown about with before its fuel goes anywhere; and with how much more it's all gone to one side. */
    private static final double THROWN = 0.8;
    private static final double AT_WORST = 1.3;
    /** How full a tank has to be for none of that to matter, if there's nothing in it to stop it. */
    private static final double LOW = 0.35;
    /** How long an engine stumbles for, in ticks. */
    private static final int STUMBLES = 14;
    /** How much of a tank runs out of the holes in it in a second, when it's being driven; and how full it is when that's down to where the lowest hole is. */
    private static final double DRIPS = 1.0 / 900.0;
    private static final double LOWEST = 0.1;

    private final CustomCar car;
    /** What's still in the bowls, and in the pump: 1 as much as there should be, 0 none. */
    private double bowl = 1.0;
    private double pump = 1.0;
    private double stumble;
    private double before;
    private double pace;
    private float faced = Float.NaN;
    private double pushed;
    private int quiet;
    private boolean told;

    public Supply(CustomCar car) {
        this.car = car;
    }

    // ---- on clients ----

    /** One tick on a client, with the pedal {@code down} so far, 0 to 1. */
    public void turn(double down, boolean running) {
        Build build = car.build();
        FuelCurve curve = car.stats().engine.fuel;
        Fitted tank = build.get(PartSlot.FUEL_TANK);
        boolean own = tank != null && tank.part().isOwnTank();
        double was = pace;
        float faces = car.getYRot();
        double turned = Float.isNaN(faced) ? 0.0 : Mth.wrapDegrees(faces - faced);
        pace = car.displaySpeed();
        faced = faces;
        quiet = Math.max(0, quiet - 1);
        if (curve == null && !own || !running || !CarsConfig.get(CarsConfig.FUEL_STARVATION)) {
            bowl = pump = 1.0;
            stumble = 0.0;
            before = down;
            return;
        }
        // How hard it's thrown about: by turning, and by speeding up and slowing down.
        double thrown = Math.hypot(pace * turned * Mth.DEG_TO_RAD, pace - was) * 400.0 / 9.81;
        pushed += (thrown - pushed) * 0.25;
        slosh(pushed, curve != null && curve.carbureted ? build.get(PartSlot.INTAKE).inside().part(PartSlot.FLOAT_BOWL).stat("spills") : 0.0,
                own ? TankShape.of(tank).sloshes(tank.part()) * Mth.clamp(1.0 - car.fuelFraction() / LOW, 0.0, 1.0) * 2.0 : 0.0);
        if (curve != null && down > 0.6 && before <= 0.25 && curve.stumbles > 0.05) {
            stumble = curve.stumbles;
            if (stumble > 0.3) {
                hear(ModSounds.FUEL_COUGH.get(), (float) (0.25 + 0.5 * stumble));
            }
        }
        stumble = Math.max(0.0, stumble - (curve == null ? 1.0 : Math.max(0.05, curve.stumbles)) / STUMBLES);
        // (Slowly, so that a foot that goes down in two ticks is still stamped on it.)
        before = down < before ? down : before + (down - before) * 0.35;
        if (down > 0.6 && Math.min(bowl, pump) < 0.35 && quiet == 0) {
            quiet = 16;
            hear(ModSounds.FUEL_STARVES.get(), 0.6F);
        }
    }

    /** One tick of being thrown about that hard, with bowls that spill so much, and so much that a tank lets its pump suck air. */
    public void slosh(double thrown, double spills, double sucks) {
        double side = Mth.clamp((thrown - THROWN) / AT_WORST, 0.0, 1.0);
        bowl = Mth.clamp(bowl + (side * spills > 0.02 ? -0.055 * side * spills : 0.07), 0.0, 1.0);
        pump = Mth.clamp(pump + (side * sucks > 0.02 ? -0.06 * side * Math.min(1.5, sucks) : 0.05), 0.0, 1.0);
    }

    /** What the engine has of its power for all that, 0 to 1. */
    public double gives() {
        double least = Math.min(bowl, pump);
        return (1.0 - 0.75 * stumble) * (least >= 0.6 ? 1.0 : 0.2 + 0.8 * least / 0.6);
    }

    private void hear(SoundEvent sound, float volume) {
        Vec3 at = car.partPosition(PartSlot.ENGINE);
        car.level().playLocalSound(at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, 0.92F + car.getRandom().nextFloat() * 0.16F, false);
    }

    // ---- on the server ----

    /** Once a tick, having gone {@code blocks}. */
    public void tick(double blocks, boolean running) {
        if (car.tickCount % 20 != 0 || !running) {
            return;
        }
        Build build = car.build();
        if (blocks > 0.08 && isOwn(build) && car.getControllingPassenger() instanceof ServerPlayer driver) {
            CarAdvancements.award(driver, "own_fuel");
        }
        double out = leaks(build);
        if (out <= 0.0 || car.fuelFraction() <= 0.0F || !CarsConfig.get(CarsConfig.FUEL_LEAKS)) {
            told &= out > 0.0;
            return;
        }
        car.setFuel(Math.max(0.0, car.fuel() - car.tankCapacity() * out * DRIPS));
        Vec3 at = car.partPosition(holed(build) ? PartSlot.FUEL_TANK : PartSlot.FUEL_PUMP);
        ((ServerLevel) car.level()).sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y, at.z, 3, 0.15, 0.02, 0.15, 0.0);
        if (!told && car.getControllingPassenger() instanceof ServerPlayer driver) {
            told = true;
            driver.displayClientMessage(Component.translatable("custom.reikocars.smells_of_fuel"), true);
        }
    }

    /** Whether everything between {@code build}'s tank and its engine was built by hand. */
    public static boolean isOwn(Build build) {
        Fitted pump = build.get(PartSlot.FUEL_PUMP);
        Fitted tank = build.get(PartSlot.FUEL_TANK);
        return FuelSystems.isWhole(build.get(PartSlot.INTAKE)) && FuelSystems.isWhole(pump) && build.has(PartSlot.FUEL_LINES) && tank != null && tank.part().isOwnTank();
    }

    private static boolean holed(Build build) {
        Fitted tank = build.get(PartSlot.FUEL_TANK);
        return tank != null && tank.part().isOwnTank() && TankShape.of(tank).welded().leaks > 0.0;
    }

    /** How much runs out of it somewhere: 1 for a tank with holes in it, till it's down to the lowest of them. */
    private double leaks(Build build) {
        Fitted lines = build.get(PartSlot.FUEL_LINES);
        double weeps = lines == null ? 0.0 : !lines.isTight() ? 1.0 : FuelText.weeps(build, car.stats().engine) ? 0.5 : 0.0;
        return weeps + (holed(build) && car.fuelFraction() > LOWEST ? 1.0 : 0.0);
    }
}
