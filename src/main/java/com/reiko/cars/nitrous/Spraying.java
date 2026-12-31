package com.reiko.cars.nitrous;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.sound.Revs;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What nitrous that's been built by hand does in one car as it's driven. The server has all the say in it: how warm the bottles are, how far down the lines the liquid's
 * got, which stages are open and what that adds; and what breaks. Clients are told in one number, and work out from that how much faster it goes.
 *
 * <p>With the key held and a foot on the gas, it sprays. With no foot on it, a purge kit blows the lines clear instead, and what comes out next is liquid from the
 * very first moment. Without that there's only gas in them to begin with, and the engine bogs till it's through.
 */
public final class Spraying {
    /** The pounds a pinch of blaze powder makes. */
    public static final double POWDER = 2.5;
    /** The horsepower it takes to impress anybody. */
    public static final double BIG = 500.0;
    /** The pounds that go in a second of purging, and how much sooner the lines are full that way. */
    private static final double PURGES = 0.25;
    private static final double SOONER = 1.3;
    /** How many ticks what's in ordinary lines stays liquid. */
    private static final double STAYS = 900.0;
    /** How much of what the engine makes it loses, with nothing but gas coming down the lines. */
    private static final double BOGS = 0.25;
    /** How much of a shot's left when the siphon's sucking on nothing. */
    private static final double DREGS = 0.3;
    /** How fast bottles get to be as warm as the air is, how much the exhaust under them adds and a blanket saves of that, and what a heater does, in a tick. */
    private static final double SETTLES = 1.0 / 4800.0;
    private static final double EXHAUST = 3.0;
    private static final double BLANKET = 8.0;
    private static final double HEATS = 0.035;
    /** The share of its redline an engine has to be turning at not to choke on a big shot. */
    private static final double PUDDLES = 0.38;
    /** How likely it is that something goes, each half a second, for each whole time more than it takes. */
    private static final double GOES = 0.2;
    private static final double COUGHED = 0.03;

    private final CustomCar car;
    private final Revs revs = new Revs();
    private double prime;
    private double degrees = Double.NaN;
    private int since;
    /** How much longer it counts as rolling: the driver's own computer moves it, and what that says comes in fits and starts. */
    private int rolling;
    /** Whether the key's down, and a foot on the gas. */
    private boolean held;
    private boolean foot;
    /** The ticks before it'll spray again, after a cough. */
    private int quiet;
    private boolean dry;
    private int stages;

    public Spraying(CustomCar car) {
        this.car = car;
    }

    // ---- what everybody's told ----

    private static final int STAGES = 7;
    private static final int PURGING = 1 << 3;
    private static final int WAITING = 1 << 4;
    private static final int COLDEST = 60;

    private int packed(double makes, boolean purging, boolean waiting) {
        return stages | (purging ? PURGING : 0) | (waiting ? WAITING : 0) | (int) Math.round(prime * 31.0) << 5 | Mth.clamp((int) Math.round(makes / 2.0), 0, 1023) << 10
                | Mth.clamp((int) Math.round(degrees) + COLDEST, 0, 255) << 20;
    }

    /** Whether its nitrous is somebody's own work, with all it needs to spray. */
    public boolean isOwn() {
        return car.stats().spray != null;
    }

    /** Which stages are open, a bit for each. */
    public int stages() {
        return car.spray() & STAGES;
    }

    public boolean isFiring() {
        return stages() != 0;
    }

    public boolean isPurging() {
        return (car.spray() & PURGING) != 0;
    }

    /** Whether the controller's holding it back till the engine's up to speed. */
    public boolean isWaiting() {
        return (car.spray() & WAITING) != 0;
    }

    /** How full of liquid the lines are, 0 to 1. */
    public double prime() {
        return (car.spray() >> 5 & 31) / 31.0;
    }

    /** What it's adding, in horsepower. */
    public double horsepower() {
        return (car.spray() >> 10 & 1023) * 2.0;
    }

    /** How warm the bottles are, in degrees Celsius; and the pressure in them. */
    public double degrees() {
        return car.level().isClientSide ? (car.spray() >> 20 & 255) - COLDEST : Double.isNaN(degrees) ? rests(false) : degrees;
    }

    public double psi() {
        return NitrousSpec.psi(degrees());
    }

    /** What the engine makes with that going in, against what it does by itself: a little less, while there's nothing but gas in the lines. */
    public double gives() {
        BuildStats stats = car.stats();
        double alone = Math.max(20.0, Math.min(stats.horsepower, stats.passes));
        double bogged = alone * (1.0 - BOGS * (1.0 - prime()));
        // (What the clutch won't hold, only makes smoke.)
        return Math.min(bogged + horsepower(), Math.max(bogged, stats.carries)) / alone;
    }

    /** How much faster than without it goes for that: no faster than its gears let it, give or take. */
    public double faster() {
        return Mth.clamp(Math.pow(gives(), 0.36), 0.9, Math.max(1.05, car.stats().gearRoom));
    }

    /** How much harder it pulls: as hard as its tires hold, which is more the faster it's going already. Ask more of them than that, and they spin. */
    public double harder() {
        double pulls = Math.pow(gives(), 0.8);
        double holds = holds();
        return pulls <= holds ? pulls : holds * (1.0 - Math.min(0.1, (pulls / holds - 1.0) * 0.25));
    }

    private double holds() {
        BuildStats stats = car.stats();
        double pace = Math.min(1.0, car.pace() / Math.max(0.1, stats.topSpeed * CarsConfig.get(CarsConfig.SPEED)));
        return Math.max(1.0, stats.spare) * (1.0 + 1.5 * pace);
    }

    /** Whether it's more than the tires hold. */
    public boolean isSpinning() {
        return isFiring() && Math.pow(gives(), 0.8) > holds() * 1.04;
    }

    // ---- on the server ----

    /** The key's down, or up; and there's a foot on the gas, or there isn't. */
    public void hold(boolean held, boolean foot) {
        this.held = held;
        this.foot = foot;
    }

    public void setDegrees(double degrees) {
        this.degrees = degrees;
    }

    /** For trying things out: with the lines so full. */
    public void setPrime(double prime) {
        this.prime = prime;
    }

    /** What the bottles come to be as warm as, left alone. */
    private double rests(boolean running) {
        if (CarsConfig.get(CarsConfig.TEMPERATURE) <= 0.0) {
            return NitrousSpec.RIGHT;
        }
        double air = car.climate().air();
        NitrousSpec spec = car.stats().spray;
        double kept = running ? EXHAUST + (spec != null && spec.blanket ? BLANKET : 0.0) : 0.0;
        return air >= NitrousSpec.RIGHT ? air : Math.min(NitrousSpec.RIGHT, air + kept);
    }

    /** Once a tick, having gone {@code blocks}. Whether it's spraying. */
    public boolean tick(double blocks, boolean running) {
        BuildStats stats = car.stats();
        NitrousSpec spec = stats.spray;
        if (spec == null) {
            prime = 0.0;
            since = stages = 0;
            car.setSpray(0);
            return false;
        }
        warm(spec, running);
        double psi = NitrousSpec.psi(degrees);
        double rpm = turns(stats, blocks, running);
        quiet = Math.max(0, quiet - 1);
        boolean live = held && running && quiet == 0 && car.nitrous() > 0.0F && car.hasCurrent();
        rolling = blocks > 0.02 ? 6 : Math.max(0, rolling - 1);
        boolean wants = live && foot && rolling > 0;
        boolean waits = wants && !spec.plan.allows(rpm / Math.max(1.0, stats.engine.redline));
        boolean purging = live && !foot && spec.purges;
        int before = stages;
        stages = 0;
        double makes = 0.0;
        if (wants && !waits) {
            since++;
            makes = spray(spec, stats.engine, psi, rpm);
        } else if (purging) {
            since = 0;
            prime = Math.min(1.0, prime + SOONER / spec.fills);
            use(spec, PURGES / 20.0);
            purge(spec);
        } else {
            since = wants ? since : 0;
            prime = Math.max(0.0, prime - 1.0 / (STAYS * spec.keeps));
        }
        if ((stages & ~before) != 0) {
            hear(PartSlot.INTAKE, ModSounds.NITROUS_SOLENOID.get(), 0.7F, 0.95F + 0.08F * Integer.bitCount(stages));
        }
        if (stages != 0) {
            hiss(makes, before == 0);
        }
        if (car.tickCount % 20 == 0) {
            holdsOut(spec, psi, running);
        }
        // (Something may have gone, just now; then there's nothing to say of it.)
        car.setSpray(packed(makes, purging, waits));
        return stages != 0;
    }

    /** Warmed by the air, the exhaust and whatever's wrapped round them. */
    private void warm(NitrousSpec spec, boolean running) {
        double rests = rests(running);
        if (Double.isNaN(degrees)) {
            degrees = rests;
        }
        degrees += (rests - degrees) * SETTLES * (spec.blanket ? 0.4 : 1.0) * (running ? 3.0 : 1.0);
        if (spec.heater && running && degrees < NitrousSpec.RIGHT && car.hasCurrent()) {
            degrees = Math.min(NitrousSpec.RIGHT, degrees + HEATS);
        }
    }

    /** How fast the engine's turning, as near as can be told from here. */
    private double turns(BuildStats stats, double blocks, boolean running) {
        EnginePower engine = stats.engine;
        if (car.gearbox().byHand()) {
            revs.set(Math.max(engine.idle * 0.7, car.gearbox().revs() * engine.redline), car.gearbox().isGasDown());
        } else if (!running) {
            revs.set(engine.idle, false);
        } else {
            revs.tick(new Revs.Car(engine.idle, engine.redline, stats.ratios, Math.max(0.1, car.topGear()), Mth.clamp(engine.peakRpm / 6000.0, 0.6, 1.6), stats.box.steps()), blocks, false);
        }
        return revs.rpm();
    }

    /** One tick of spraying: what that adds, in horsepower. */
    private double spray(NitrousSpec spec, EnginePower engine, double psi, double rpm) {
        double[] opens = new double[PartSlot.STAGES.size()];
        for (int i = 0; i < spec.stages.size(); i++) {
            int stage = spec.stages.get(i).index();
            opens[stage] = spec.plan.opens(i, since - 1);
            stages |= opens[stage] > 0.0 ? 1 << stage : 0;
        }
        prime = Math.min(1.0, prime + 1.0 / spec.fills);
        NitrousSpec.Shot shot = spec.at(psi, opens);
        // Pulling this hard, what's left in the bottle is all up at the back of it.
        boolean sucks = car.nitrous() < spec.leaves;
        double lands = prime * prime * (sucks ? DREGS : 1.0);
        NitrousSpec.Shot gets = new NitrousSpec.Shot(shot.horsepower() * lands, shot.rich(), shot.uses() * lands, shot.limit());
        use(spec, shot.uses() / NitrousSpec.LASTS / 20.0 * (0.4 + 0.6 * lands));
        if (sucks && !dry) {
            tell(Component.translatable("custom.reikocars.nitrous.sucks", Math.max(1, Math.round(car.nitrous() * 100.0F))));
        }
        dry = sucks;
        car.draw(spec.clicks);
        ServerPlayer driver = driver();
        if (driver != null && since > 10) {
            CarAdvancements.award(driver, "own_nitrous");
            if (Integer.bitCount(stages) == 3) {
                CarAdvancements.award(driver, "three_stages");
            }
            if (gets.horsepower() >= BIG) {
                CarAdvancements.award(driver, "big_shot");
            }
        }
        if (car.tickCount % 10 == 0) {
            strain(engine, gets, rpm, GOES);
        }
        return gets.horsepower();
    }

    private void use(NitrousSpec spec, double pounds) {
        car.setNitrous((float) (car.nitrous() - pounds / spec.pounds));
        degrees -= pounds * spec.chills();
    }

    private void purge(NitrousSpec spec) {
        if (car.tickCount % 14 == 0 || (car.spray() & PURGING) == 0) {
            hear(PartSlot.PURGE, ModSounds.NITROUS_PURGE.get(), 0.9F, (float) (0.9 + 0.12 * Math.min(1.3, NitrousSpec.strong(NitrousSpec.psi(degrees)))));
        }
        if (driver() != null) {
            CarAdvancements.award(driver(), "purged");
        }
    }

    private void hiss(double makes, boolean first) {
        if (first || since % 22 == 0) {
            hear(PartSlot.INTAKE, ModSounds.NITROUS_SPRAY.get(), (float) Mth.clamp(0.3 + makes / 600.0, 0.3, 1.0), (float) Mth.clamp(1.12 - makes / 1600.0, 0.8, 1.12));
        }
    }

    // ---- what breaks ----

    /**
     * What {@code shot} does to {@code engine}, turning at {@code rpm}: {@code chance} is how likely it is that something goes this time, for each whole time more than it
     * takes. True if something has.
     */
    public boolean strain(EnginePower engine, NitrousSpec.Shot shot, double rpm, double chance) {
        if (!CarsConfig.get(CarsConfig.NITROUS_FAILURES)) {
            return false;
        }
        double knocks = NitrousSpec.knocks(engine, shot, rpm);
        if (knocks > 1.0) {
            hear(PartSlot.ENGINE, ModSounds.KNOCK.get(), (float) Math.min(1.0, 0.35 + knocks - 1.0), 0.94F + car.getRandom().nextFloat() * 0.12F);
        }
        // Turning slowly, it can't swallow a lot of it. What it doesn't lies about in the intake, until something lights it.
        if (rpm < engine.redline * PUDDLES && shot.horsepower() > engine.power(rpm) * 0.7 && car.getRandom().nextDouble() < chance * 0.6) {
            cough();
            return true;
        }
        EnginePower.Risk risk = NitrousSpec.risk(engine, shot, rpm);
        if (risk == null || !CarsConfig.get(CarsConfig.ENGINE_FAILURES) || car.getRandom().nextDouble() >= risk.over() * chance) {
            return false;
        }
        ServerPlayer driver = driver();
        Engines.blow(car, car, engine, risk);
        if (driver != null) {
            CarAdvancements.award(driver, "nitrous_melt");
        }
        return true;
    }

    /** It all goes off in the intake: a bang, a flame, and a moment's quiet. */
    public void cough() {
        quiet = 30;
        since = 0;
        CarCondition worn = car.condition();
        car.setCondition(worn.with(Part.ENGINE, Math.max(0.05F, worn.engine() - (float) COUGHED)));
        hear(PartSlot.INTAKE, ModSounds.NITROUS_BACKFIRE.get(), 1.0F, 0.95F + car.getRandom().nextFloat() * 0.1F);
        Vec3 at = car.partPosition(PartSlot.INTAKE);
        ServerLevel level = (ServerLevel) car.level();
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 24, 0.2, 0.25, 0.2, 0.06);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.4, at.z, 10, 0.2, 0.2, 0.2, 0.02);
        tell(Component.translatable("custom.reikocars.nitrous.coughed"));
        if (driver() != null) {
            CarAdvancements.award(driver(), "nitrous_cough");
        }
    }

    /** Once a second: whether the disc in the valve holds, and the lines do. */
    private void holdsOut(NitrousSpec spec, double psi, boolean running) {
        if (car.nitrous() <= 0.0F || !CarsConfig.get(CarsConfig.NITROUS_FAILURES)) {
            return;
        }
        if (psi > spec.bursts && car.getRandom().nextDouble() < 0.05 + 3.0 * (psi / spec.bursts - 1.0)) {
            pop();
        } else if (running && psi > spec.holds && car.getRandom().nextDouble() < 0.04 + 2.0 * (psi / spec.holds - 1.0)) {
            burst(spec);
        }
    }

    /** The disc that's there so that the bottle doesn't go: it lets everything out at once. */
    public void pop() {
        car.setNitrous(0.0F);
        cloud(PartSlot.NITROUS, 50);
        hear(PartSlot.NITROUS, ModSounds.NITROUS_BURST.get(), 1.0F, 0.9F);
        tell(Component.translatable("custom.reikocars.nitrous.popped"));
        if (driver() != null) {
            CarAdvancements.award(driver(), "bottle_pops");
        }
    }

    /** A line lets go: that's the end of it, and of all that's in the bottles, unless there's something to shut them. */
    public void burst(NitrousSpec spec) {
        Fitted lines = car.build().get(PartSlot.NITROUS_LINES);
        if (lines == null) {
            return;
        }
        Vec3 at = car.partPosition(PartSlot.NITROUS_LINES);
        car.setBuild(car.build().without(PartSlot.NITROUS_LINES));
        if (!spec.shuts) {
            car.setNitrous(0.0F);
        }
        ((ServerLevel) car.level()).sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 40, 0.4, 0.15, 0.4, 0.12);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.NITROUS_BURST.get(), SoundSource.NEUTRAL, 1.0F, 1.1F);
        car.log().write(Logbook.Kind.BROKE, lines.part().displayName(), CarLog.name(driver()), -1.0);
        tell(Component.translatable(spec.shuts ? "custom.reikocars.nitrous.line_burst_shut" : "custom.reikocars.nitrous.line_burst", lines.part().displayName()));
        prime = 0.0;
    }

    private void cloud(PartSlot slot, int puffs) {
        Vec3 at = car.partPosition(slot);
        ((ServerLevel) car.level()).sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, puffs, 0.4, 0.3, 0.4, 0.12);
    }

    private void hear(PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    @Nullable
    private ServerPlayer driver() {
        return car.getControllingPassenger() instanceof ServerPlayer player ? player : null;
    }

    private void tell(Component message) {
        if (driver() != null) {
            driver().displayClientMessage(message, true);
        }
    }
}
