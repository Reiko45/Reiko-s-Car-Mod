package com.reiko.cars.turbo;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.registry.ModSounds;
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
 * The turbo on one car as it's driven. On clients, how far one that's been built by hand has spun up ({@link Spool}), which its driver feels and everybody
 * hears. On the server, what gives when it's asked for too much: hoses come off the pipes, and wheels that are spun too fast come apart. (What comes in one
 * piece only ever loses its hoses, and only if somebody's given it some.)
 */
public final class Blown {
    /** How likely it is to go, for each whole time too much, against what {@link #strain} is told. */
    private static final double HOSES = 4.0;
    private static final double WHEELS = 3.0;
    /** How much of an engine a compressor wheel takes with it, if there's nothing on the way in to stop the bits. */
    private static final float SHRAPNEL = 0.3F;

    private final CustomCar car;
    private final Spool spool = new Spool();
    private double before;
    private double gaining;
    private int chatters;

    public Blown(CustomCar car) {
        this.car = car;
    }

    // ---- on clients ----

    /** One tick on a client: its engine's turning at {@code rpm} with the pedal {@code down} so far, 0 to 1. True if there's a bang to go with it. */
    public boolean turn(double rpm, double down, boolean running) {
        TurboCurve curve = car.stats().engine.turbo;
        spool.tick(curve, rpm, down, running);
        if (curve == null) {
            return false;
        }
        float hard = (float) Mth.clamp(spool.let() / 20.0, 0.2, 1.0);
        switch (spool.sound()) {
            case FLUTTERS -> hear(ModSounds.TURBO_FLUTTER.get(), 0.35F + 0.5F * hard, 1.08F - 0.2F * hard);
            case RECIRCULATES -> hear(ModSounds.TURBO_RECIRCULATE.get(), 0.2F + 0.35F * hard, 1.05F - 0.15F * hard);
            case VENTS -> hear(ModSounds.TURBO_BLOW_OFF.get(), 0.4F + 0.6F * hard, 1.12F - 0.25F * hard);
            default -> {
            }
        }
        // Air going back the way it came sounds much the same, with your foot down.
        if (chatters > 0) {
            chatters--;
        } else if (running && down > 0.6 && spool.psi() > 2.5 && curve.isSurging(rpm)) {
            chatters = 9;
            hear(ModSounds.TURBO_FLUTTER.get(), 0.25F, 0.8F + car.getRandom().nextFloat() * 0.08F);
        }
        boolean lit = running && down < 0.3 && curve.plumbing.valve() == Plumbing.Valve.ANTI_LAG && spool.wheel() > 0.35 * curve.most;
        if (lit && (spool.sound() == Spool.Sound.BANGS || car.getRandom().nextInt(4) == 0)) {
            hear(ModSounds.TURBO_BANG.get(), 0.5F + 0.4F * car.getRandom().nextFloat(), 0.85F + 0.3F * car.getRandom().nextFloat());
            return true;
        }
        return false;
    }

    private void hear(SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(PartSlot.BOOST);
        car.level().playLocalSound(at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch, false);
    }

    public Spool spool() {
        return spool;
    }

    /** The boost there is just now, in psi: with a turbo that's been built by hand, on a client. */
    public double psi() {
        return spool.psi();
    }

    /** That as a share of the most it makes. */
    public double share() {
        TurboCurve curve = car.stats().engine.turbo;
        return curve == null || curve.most <= 0.0 ? 0.0 : Mth.clamp(spool.psi() / curve.most, 0.0, 1.0);
    }

    // ---- on the server ----

    /** Once a tick, having gone {@code blocks}. */
    public void tick(double blocks, boolean running) {
        gaining += (blocks - before - gaining) * 0.2;
        before = blocks;
        if (!running || car.tickCount % 20 != 0 || blocks < 0.08 || !car.build().has(PartSlot.CHARGE_PIPES)) {
            return;
        }
        double work = car.gearbox().byHand() ? car.gearbox().isGasDown() ? 1.0 : 0.0 : gaining > 0.0012 ? 1.0 : Math.pow(Math.min(1.0, blocks / Math.max(0.1, car.topSpeed())), 2.0);
        if (work > 0.7) {
            boosted();
        }
        strain(0.05 * work * work);
    }

    /** What there is to say for having got it to blow on the road at all. */
    private void boosted() {
        EnginePower engine = car.stats().engine;
        if (engine.turbo != null && driver() != null) {
            CarAdvancements.award(driver(), "own_boost");
            if (engine.turbo.most >= 30.0) {
                CarAdvancements.award(driver(), "thirty_pounds");
            }
        }
    }

    /**
     * Its turbo's working as hard as it can: {@code chance} is how likely it is that something goes this time, for each whole time more than it takes. True if
     * something did.
     */
    public boolean strain(double chance) {
        if (chance <= 0.0 || !CarsConfig.get(CarsConfig.TURBO_FAILURES)) {
            return false;
        }
        EnginePower engine = car.stats().engine;
        Fitted pipes = car.build().get(PartSlot.CHARGE_PIPES);
        if (pipes != null && pipes.isTight()) {
            double over = engine.mostPsi() / Math.max(1.0, pipes.part().stat("bursts")) - 1.0;
            if (over > 0.0 && car.getRandom().nextDouble() < (0.05 + over) * chance * HOSES) {
                popOff();
                return true;
            }
        }
        if (engine.turbo != null && engine.turbo.spin > 1.0 && car.getRandom().nextDouble() < (engine.turbo.spin - 0.95) * chance * WHEELS) {
            burst(Turbos.gives(car.build().get(PartSlot.BOOST)));
            return true;
        }
        return false;
    }

    /** A hose comes off its pipe. There's no boost till somebody's done all of them up again; there's nothing broken. */
    public void popOff() {
        Build build = car.build();
        Fitted pipes = build.get(PartSlot.CHARGE_PIPES);
        if (pipes == null) {
            return;
        }
        car.setBuild(build.with(PartSlot.CHARGE_PIPES, pipes.withBolts(0)));
        noise(PartSlot.CHARGE_PIPES, ModSounds.TURBO_PIPE_OFF.get(), false);
        tell(Component.translatable("custom.reikocars.pipe_off", pipes.part().displayName()));
        award("popped_off");
    }

    /** The wheel in {@code slot} of its turbo comes apart. If it's the one the air goes in by, so do the bits, unless they've an intercooler to get through first. */
    public void burst(PartSlot slot) {
        Build build = car.build();
        Fitted turbo = build.get(PartSlot.BOOST);
        Fitted wheel = turbo == null ? null : turbo.inside().get(slot);
        if (wheel == null) {
            return;
        }
        car.setBuild(build.with(PartSlot.BOOST, turbo.withInside(turbo.inside().without(slot))));
        boolean eaten = slot == PartSlot.COMPRESSOR_WHEEL && !build.has(PartSlot.INTERCOOLER);
        if (eaten) {
            CarCondition worn = car.condition();
            car.setCondition(worn.with(Part.ENGINE, Math.max(0.05F, worn.engine() - SHRAPNEL)));
        }
        car.log().write(Logbook.Kind.BROKE, wheel.part().displayName(), CarLog.name(driver()), -1.0);
        noise(PartSlot.BOOST, ModSounds.TURBO_BURST.get(), true);
        tell(Component.translatable(eaten ? "custom.reikocars.wheel_burst.eaten" : "custom.reikocars.wheel_burst", wheel.part().displayName()));
        award("shrapnel");
    }

    private void noise(PartSlot from, SoundEvent sound, boolean broke) {
        Vec3 at = car.partPosition(from);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, 1.0F, 0.95F + car.getRandom().nextFloat() * 0.1F);
        if (car.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 10, 0.15, 0.1, 0.15, 0.06);
            if (broke) {
                server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 24, 0.2, 0.1, 0.2, 0.4);
                server.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 10, 0.2, 0.1, 0.2, 0.02);
            }
        }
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

    private void award(String what) {
        if (driver() != null) {
            CarAdvancements.award(driver(), what);
        }
    }
}
