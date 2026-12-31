package com.reiko.cars.cooling;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.climate.Coolant;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What goes round in one car's radiator, its hoses and its engine as it's driven. On clients, how far round its fan and its water pump have gone. On the server, what
 * the pressure does when it's hot: seams that weren't soldered well weep, or go altogether, and hoses that hold less than the cap does burst. (None of that ever
 * happens to what comes in one piece.)
 */
public final class Circuit {
    /** The degrees at which a fan with a motor comes on, and goes off again. */
    private static final float ON = 90.0F;
    private static final float OFF = 85.0F;
    /** The heat at which there starts to be any pressure in it. */
    private static final double SEALED = 70.0;
    /** How likely it is to go in a second, for each whole time more than it takes. */
    private static final double HOSES = 0.15;
    private static final double SEAMS = 0.10;
    /** What runs out in a second: through seams that were only tacked, and through hoses that aren't done up. */
    private static final double WEEPS = 1.0 / 420.0;
    private static final double LOOSE = 1.0 / 180.0;
    /** What's left in it once a hose has gone. */
    private static final float LEFT = 0.08F;
    /** How many seconds flat out it takes to say that it's kept cool. */
    private static final int LONG = 40;

    private final CustomCar car;
    // How far round they've gone, in turns, and before the last tick.
    private double crank;
    private double crankBefore;
    private double fan;
    private double fanBefore;
    private double pace;
    private boolean motor;
    private int flatOut;
    private boolean told;

    public Circuit(CustomCar car) {
        this.car = car;
    }

    // ---- on clients ----

    /** One tick on a client, with its engine turning at {@code rpm}. */
    public void turn(double rpm, boolean running) {
        crankBefore = crank;
        fanBefore = fan;
        Build build = car.build();
        Fitted core = CoolingSystem.core(build);
        if (core == null && !build.has(PartSlot.WATER_PUMP)) {
            return;
        }
        // (As fast as anybody can see it go round: past that, it only looks as if it's going backwards.)
        double seen = running ? Math.min(rpm / 1200.0, 0.23 + 0.05 * rpm / 6000.0) : 0.0;
        crank += seen;
        CustomPart blades = core == null ? null : core.inside().part(PartSlot.FAN);
        int spun = blades == null ? 0 : CoolingSystem.spun(blades);
        motor = spun == CoolingSystem.MOTOR && isFanWanted(motor, running);
        double to = spun == CoolingSystem.MOTOR ? motor ? 0.21 : 0.0 : spun == CoolingSystem.CLUTCH && car.heat() < OFF ? seen * 0.45 : seen;
        pace += (to - pace) * (to > pace ? 0.12 : spun == CoolingSystem.BELT ? 0.5 : 0.04); // (one with a motor takes a while to stop)
        fan += pace < 1.0E-3 ? 0.0 : pace;
    }

    /** Whether a fan with a motor has something to do, and what it takes to do it: it goes on for a while when the engine's off. */
    private boolean isFanWanted(boolean on, boolean running) {
        return car.heat() > (on ? OFF : ON) && hasPower();
    }

    /** Whether there's anything to turn a motor with, and what turns it on works. */
    private boolean hasPower() {
        return !car.isBatteryFlat() && car.symptoms().crawlHeat <= 0.0;
    }

    /** How fast its fan's going round, 0 to 1, if it's one that somebody's put on. */
    public float fans() {
        return (float) Mth.clamp(pace / 0.21, 0.0, 1.2);
    }

    /** How far round the crankshaft and the fan have gone, in turns. */
    public double crank(float partialTick) {
        return Mth.lerp(partialTick, crankBefore, crank);
    }

    public double fan(float partialTick) {
        return Mth.lerp(partialTick, fanBefore, fan);
    }

    // ---- how warm it gets ----

    /** What {@code share} of its top speed makes of its heat, on the road: 1 is as hot as it should ever get. */
    public double runs(double share) {
        CoolingCurve curve = car.stats().cooling;
        boolean stopped = CoolingSystem.core(car.build()) != null && CoolingSystem.on(car.build(), PartSlot.FAN) instanceof Fitted on && CoolingSystem.spun(on.part()) == CoolingSystem.MOTOR && !hasPower();
        return curve.runs(share, stopped ? 0.0 : 1.0);
    }

    // ---- on the server ----

    /** The pressure in it just now, in bar. */
    public double pressure() {
        return CoolingSystem.cap(car.build()) * Mth.clamp((car.heat() - SEALED) / (car.boilsAt() - SEALED), 0.0, 1.05);
    }

    /** Once a tick, having gone {@code blocks}. */
    public void tick(double blocks, boolean running) {
        if (car.tickCount % 20 != 0) {
            return;
        }
        Build build = car.build();
        if (!CoolingSystem.isAny(build)) {
            flatOut = 0;
            return;
        }
        ServerPlayer driver = car.driver();
        if (running && driver != null) {
            praise(build, driver, blocks);
        }
        if (Coolant.isUsedBy(car) && CarsConfig.get(CarsConfig.COOLING_FAILURES) && car.coolant() > LEFT) {
            strain(build, driver, running);
        }
    }

    /** It's just boiled, going {@code share} of as fast as it does. */
    public void boiled(double share) {
        Fitted core = CoolingSystem.core(car.build());
        if (car.driver() != null && share < 0.1 && core != null && !core.inside().has(PartSlot.FAN)) {
            CarAdvancements.award(car.driver(), "fanless_boil");
        }
    }

    /** What its driver has to be told they did well. */
    private void praise(Build build, ServerPlayer driver, double blocks) {
        double share = blocks / Math.max(0.1, car.topSpeed());
        if (blocks > 0.08) {
            if (CoolingSystem.isAll(build)) {
                CarAdvancements.award(driver, "own_cooling");
            }
            CustomPart engine = build.part(PartSlot.ENGINE);
            if (build.has(PartSlot.OIL_COOLER) && engine != null && engine.stat("air") > 0.0F) {
                CarAdvancements.award(driver, "oil_cooled");
            }
        }
        flatOut = share > 0.85 && car.heat() < car.hotAt() ? flatOut + 1 : 0;
        if (flatOut >= LONG && CoolingSystem.core(build) != null) {
            if (Coolant.isHot(car.climate().air())) {
                CarAdvancements.award(driver, "cool_desert");
            }
            if (car.stats().horsepower >= 1000.0) {
                CarAdvancements.award(driver, "cool_thousand");
            }
        }
    }

    /** What gives, if anything does, for a second of it. */
    private void strain(Build build, @Nullable ServerPlayer driver, boolean running) {
        double bar = pressure();
        Fitted core = CoolingSystem.core(build);
        double out = 0.0;
        PartSlot drips = PartSlot.RADIATOR;
        if (core != null) {
            double holds = CoolingSystem.seams(core);
            if (CoolingSystem.solder(core) == Solder.LEAKS) {
                out += WEEPS * (0.3 + bar);
            } else if (bar > holds && car.getRandom().nextDouble() < (bar / holds - 1.0) * SEAMS) {
                split(core);
                return;
            }
        }
        Fitted hoses = build.get(PartSlot.COOLANT_HOSES);
        if (hoses != null && !hoses.isTight()) {
            out += LOOSE * (0.2 + bar) * (1.0 + 6.0 * hoses.looseness());
            drips = PartSlot.COOLANT_HOSES;
        }
        if (out > 0.0 && (running || bar > 0.1)) {
            car.setCoolant((float) Math.max(LEFT, car.coolant() - out), car.antifreeze());
            Vec3 at = car.partPosition(drips);
            ((ServerLevel) car.level()).sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 4, 0.2, 0.05, 0.2, 0.0);
            if (!told && driver != null) {
                told = true;
                driver.displayClientMessage(Component.translatable("custom.reikocars.drips"), true);
            }
        } else if (out <= 0.0) {
            told = false;
        }
        double holds = CoolingSystem.hoses(build);
        if (bar > holds && car.getRandom().nextDouble() < (bar / holds - 1.0) * HOSES) {
            burst();
        }
    }

    /** A hose goes. If it's one somebody put on, they're all off now till they're done up again; and what was in it is all over the road. */
    public void burst() {
        Build build = car.build();
        Fitted hoses = build.get(PartSlot.COOLANT_HOSES);
        if (hoses != null) {
            car.setBuild(build.with(PartSlot.COOLANT_HOSES, hoses.withBolts(0)));
        }
        spill(hoses == null ? PartSlot.RADIATOR : PartSlot.COOLANT_HOSES);
        if (car.driver() != null) {
            car.driver().displayClientMessage(Component.translatable(hoses == null ? "custom.reikocars.hose_split" : "custom.reikocars.hose_burst"), true);
            CarAdvancements.award(car.driver(), "burst_hose");
        }
        if (hoses != null) {
            car.log().write(Logbook.Kind.BROKE, hoses.part().displayName(), CarLog.name(car.driver()), -1.0);
        }
    }

    /** A seam goes: it'll want soldering again. */
    private void split(Fitted core) {
        car.setBuild(car.build().with(PartSlot.RADIATOR, core.withSetting(CoolSizes.CORE.soldered(core.setting(), Solder.LEAKS))));
        spill(PartSlot.RADIATOR);
        if (car.driver() != null) {
            car.driver().displayClientMessage(Component.translatable("custom.reikocars.seam_split"), true);
        }
    }

    private void spill(PartSlot from) {
        car.setCoolant(LEFT, car.antifreeze());
        Vec3 at = car.partPosition(from);
        ServerLevel level = (ServerLevel) car.level();
        level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 40, 0.35, 0.25, 0.35, 0.08);
        level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 0.1, at.z, 30, 0.3, 0.1, 0.3, 0.0);
        level.playSound(null, at.x, at.y, at.z, ModSounds.COOLING_BURST.get(), SoundSource.NEUTRAL, 1.0F, 0.95F + car.getRandom().nextFloat() * 0.1F);
    }
}
