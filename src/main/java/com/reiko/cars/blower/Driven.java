package com.reiko.cars.blower;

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
import com.reiko.cars.turbo.Plumbing;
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
 * The supercharger on one car as it's driven, if it's one that's been built by hand. On clients, what boost there is just now, how far round its pulleys have gone, and
 * what's to be heard of it. On the server, what gives when it's asked for too much: a belt snaps, a shaft shears, rotors that are too close to each other rub or seize,
 * and an engine that knocks spits its fire back up through whatever's on top of it.
 */
public final class Driven {
    /** How likely things are to go, for each whole time too much, against what {@link #strain} is told. */
    private static final double BELTS = 4.0;
    private static final double SHAFTS = 3.0;
    private static final double BEARINGS = 3.0;
    private static final double ROTORS = 5.0;
    private static final double BACKFIRES = 2.5;
    /** How much of the room there was it takes for rotors to seize, when they've none left, instead of only rubbing. */
    private static final double SEIZES = 1.5;
    /** How much of an engine goes with them; and with a backfire that has no way out. */
    private static final float SCORED = 0.12F;
    private static final float COUGHED = 0.2F;

    private final CustomCar car;
    private double before;
    private double gaining;
    private double psi;
    private double wasDown;
    private boolean pulling;
    private int squeals;
    /** How far round the crankshaft's gone, in turns, and before the last tick. */
    private double turned;
    private double turnedBefore;

    public Driven(CustomCar car) {
        this.car = car;
    }

    // ---- on clients ----

    /** One tick on a client: its engine's turning at {@code rpm} with the pedal {@code down} so far, 0 to 1. */
    public void turn(double rpm, double down, boolean running) {
        turnedBefore = turned;
        BlowerCurve curve = car.stats().engine.supercharger;
        if (running && Blowers.isDriven(car.build())) {
            // (As fast as anybody can see it go round: past that, it only looks as if it's going backwards.)
            turned += Math.min(rpm / 1200.0, 0.23 + 0.05 * rpm / 6000.0);
        }
        if (curve == null) {
            psi = 0.0;
            pulling = false;
            return;
        }
        double to = running ? curve.psiAt(rpm) * Mth.clamp((down - 0.15) / 0.7, 0.0, 1.0) : 0.0;
        double had = psi;
        psi += (to - psi) * 0.55; // (it's only a matter of the throttle opening)
        // A blow-off valve on the pipes from one that has some.
        if (running && down < 0.3 && wasDown >= 0.3 && had > 3.0 && curve.plumbing.valve() != Plumbing.Valve.NONE) {
            float hard = (float) Mth.clamp(had / 20.0, 0.2, 1.0);
            boolean vents = curve.plumbing.valve() == Plumbing.Valve.VENTS;
            hear((vents ? ModSounds.TURBO_BLOW_OFF : ModSounds.TURBO_RECIRCULATE).get(), vents ? 0.4F + 0.6F * hard : 0.2F + 0.35F * hard, 1.1F - 0.2F * hard);
        }
        wasDown = down;
        // A clutch that lets it rest lets go when there's no call for it, and says so when there is.
        if (rests()) {
            boolean pulls = running && down > 0.25;
            if (pulls != pulling) {
                hear(ModSounds.BLOWER_CLUTCH.get(), pulls ? 0.5F : 0.25F, pulls ? 1.0F : 1.2F);
                pulling = pulls;
            }
        } else {
            pulling = running;
        }
        if (squeals > 0) {
            squeals--;
        } else if (running && down > 0.6 && curve.holdsAt(rpm) < 0.97) {
            squeals = 14;
            float slides = (float) Mth.clamp((1.0 - curve.holdsAt(rpm)) * 3.0, 0.25, 1.0);
            hear(ModSounds.BLOWER_SQUEAL.get(), 0.25F + 0.45F * slides, 0.9F + 0.2F * (float) (rpm / 6000.0));
        }
    }

    private boolean rests() {
        Fitted blower = car.build().get(PartSlot.BOOST);
        return Blowers.isBuilt(blower) && blower.inside().has(PartSlot.BLOWER_NOSE) && blower.inside().part(PartSlot.BLOWER_NOSE).stat("rests") > 0.0F;
    }

    private void hear(SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(PartSlot.BOOST);
        car.level().playLocalSound(at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch, false);
    }

    /** The boost there is just now, in psi: with a supercharger that's been built by hand, on a client. */
    public double psi() {
        return psi;
    }

    /** That as a share of the most it makes. */
    public double share() {
        BlowerCurve curve = car.stats().engine.supercharger;
        return curve == null || curve.most <= 0.0 ? 0.0 : Mth.clamp(psi / curve.most, 0.0, 1.0);
    }

    /** Whether it's being asked for more than it's good for, or its belt slips. */
    public boolean isStraining() {
        BlowerCurve curve = car.stats().engine.supercharger;
        return curve != null && (curve.spin > 1.0 || curve.touches > 1.0 || curve.twists > 1.0 || curve.isSlipping());
    }

    /** Whether the blower's being turned, rather than its pulley going round without it. */
    public boolean isPulling() {
        return pulling;
    }

    /** How far round the engine's crankshaft has gone, in turns, for drawing the pulleys and the belt. */
    public double turned(float partialTick) {
        return Mth.lerp(partialTick, turnedBefore, turned);
    }

    // ---- on the server ----

    /** Once a tick, having gone {@code blocks}. */
    public void tick(double blocks, boolean running) {
        gaining += (blocks - before - gaining) * 0.2;
        before = blocks;
        if (!running || car.tickCount % 20 != 0 || blocks < 0.08 || !Blowers.isBuilt(car.build().get(PartSlot.BOOST))) {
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
        BlowerCurve curve = car.stats().engine.supercharger;
        if (curve != null && curve.most >= 2.0) {
            award("belted_up");
            if (curve.most >= 20.0) {
                award("twenty_pounds");
            }
        }
    }

    /**
     * Its supercharger's working as hard as it can: {@code chance} is how likely it is that something goes this time, for each whole time more than it takes. True if
     * something's gone that stops it blowing.
     */
    public boolean strain(double chance) {
        EnginePower engine = car.stats().engine;
        BlowerCurve curve = engine.supercharger;
        if (curve == null || chance <= 0.0 || !CarsConfig.get(CarsConfig.SUPERCHARGER_FAILURES)) {
            return false;
        }
        // An engine that knocks goes off before its valves are shut, and there's only one way for that to go.
        if (Blowers.isOnTop(car.build().part(PartSlot.BOOST)) && curve.most > 4.0 && engine.knock > 1.1 && goes((engine.knock - 1.05) * chance * BACKFIRES)) {
            backfire();
            return true;
        }
        if (curve.touches > 1.0 && goes((curve.touches - 0.9) * chance * ROTORS)) {
            return touch(curve.touches);
        }
        if (curve.spin > 1.0 && goes((curve.spin - 0.95) * chance * BEARINGS)) {
            flyApart(curve);
            return true;
        }
        if (curve.twists > 1.0 && goes((curve.twists - 0.95) * chance * SHAFTS)) {
            shear();
            return true;
        }
        // (A belt that can slip does that first, and only burns through if it's kept at it.)
        double over = curve.blower.toothed() ? curve.pulls - 0.95 : (curve.pulls - 1.35) * 0.4;
        if (over > (curve.blower.toothed() ? 0.05 : 0.0) && goes(over * chance * BELTS)) {
            snap();
            return true;
        }
        return false;
    }

    private boolean goes(double chance) {
        return car.getRandom().nextDouble() < chance;
    }

    /** Its belt lets go, and that's the end of that belt. */
    public void snap() {
        Fitted belt = car.build().get(PartSlot.BLOWER_BELT);
        if (belt == null) {
            return;
        }
        car.setBuild(car.build().without(PartSlot.BLOWER_BELT));
        broke(belt, PartSlot.BLOWER_BELT, ModSounds.BLOWER_BELT_SNAP.get(), true);
        tell(Component.translatable("custom.reikocars.belt_snapped", belt.part().displayName()));
        award("blower_belt");
    }

    /** The shaft its pulley's on shears off. The belt's only thrown. */
    public void shear() {
        Build build = car.build();
        Fitted nose = lose(PartSlot.BLOWER_NOSE);
        if (nose == null) {
            return;
        }
        Fitted belt = build.get(PartSlot.BLOWER_BELT);
        if (belt != null) {
            car.setBuild(car.build().with(PartSlot.BLOWER_BELT, belt.withBolts(0)));
        }
        broke(nose, PartSlot.BLOWER_PULLEY, ModSounds.BLOWER_BELT_SNAP.get(), true);
        tell(Component.translatable("custom.reikocars.snout_sheared", nose.part().displayName()));
    }

    /** Turned faster than it's good for, its bearings go; or its wheel, if that goes first. */
    public void flyApart(BlowerCurve curve) {
        boolean wheel = curve.blower.sort() == BlowerSpec.Sort.WHEEL && curve.spin > curve.turnsAt(car.stats().engine.redline) / curve.blower.turns() + 1.0E-6;
        Fitted gone = lose(wheel ? PartSlot.COMPRESSOR_WHEEL : PartSlot.BLOWER_BEARINGS);
        if (gone == null) {
            return;
        }
        broke(gone, PartSlot.BOOST, (wheel ? ModSounds.TURBO_BURST : ModSounds.BLOWER_SEIZE).get(), true);
        tell(Component.translatable(wheel ? "custom.reikocars.wheel_burst" : "custom.reikocars.blower_bearings", gone.part().displayName()));
        if (wheel) {
            award("shrapnel");
        }
    }

    /**
     * Its rotors have grown till there's no room left between them. Mostly they rub a little more, and are that much looser from then on; but if they were never going to
     * fit, they seize, and take the belt with them. True if they did.
     */
    public boolean touch(double much) {
        Build build = car.build();
        Fitted blower = build.get(PartSlot.BOOST);
        Fitted rotors = blower == null ? null : blower.inside().get(PartSlot.BLOWER_ROTORS);
        if (rotors == null) {
            return false;
        }
        boolean soft = rotors.part().stat("soft") > 0.0F;
        if (!soft && much > SEIZES && car.getRandom().nextInt(3) == 0) {
            lose(PartSlot.BLOWER_ROTORS);
            car.setBuild(car.build().without(PartSlot.BLOWER_BELT));
            CarCondition worn = car.condition();
            car.setCondition(worn.with(Part.ENGINE, Math.max(0.05F, worn.engine() - SCORED)));
            broke(rotors, PartSlot.BOOST, ModSounds.BLOWER_SEIZE.get(), true);
            tell(Component.translatable("custom.reikocars.rotors_seized", rotors.part().displayName()));
            award("seized_rotors");
            return true;
        }
        RotorCut cut = RotorCut.of(blower.part(), rotors);
        if (cut.gap() >= RotorCut.WIDEST) {
            return false;
        }
        // (What's coated wears itself to fit; what isn't, wears wherever it happens to.)
        RotorCut worn = cut.fitted(cut.gap() + 1, soft ? RotorCut.Even.DEAD : cut.even() == RotorCut.Even.DEAD ? RotorCut.Even.GOOD : cut.even());
        car.setBuild(build.with(PartSlot.BOOST, Blowers.cut(blower, worn)));
        noise(PartSlot.BOOST, ModSounds.BLOWER_SCRAPE.get(), soft ? 0.35F : 0.9F, false);
        if (!soft) {
            tell(Component.translatable("custom.reikocars.rotors_rubbed", worn.gap()));
        }
        return false;
    }

    /** The engine coughs back up through its blower. A panel that's meant to go does; without one, it's the blower. */
    public void backfire() {
        Fitted blower = car.build().get(PartSlot.BOOST);
        if (blower == null) {
            return;
        }
        if (Blowers.hasPanel(blower)) {
            Fitted panel = lose(PartSlot.BLOWER_BYPASS);
            tell(Component.translatable("custom.reikocars.backfire_panel", panel.part().displayName()));
            award("cheap_insurance");
        } else {
            Fitted rotors = lose(PartSlot.BLOWER_ROTORS);
            car.setBuild(car.build().with(PartSlot.BOOST, car.build().get(PartSlot.BOOST).withBolts(0)).without(PartSlot.BLOWER_BELT));
            CarCondition worn = car.condition();
            car.setCondition(worn.with(Part.ENGINE, Math.max(0.05F, worn.engine() - COUGHED)));
            car.log().write(Logbook.Kind.BROKE, blower.part().displayName(), CarLog.name(driver()), -1.0);
            tell(Component.translatable("custom.reikocars.backfire", rotors == null ? blower.part().displayName() : rotors.part().displayName()));
        }
        noise(PartSlot.BOOST, ModSounds.BLOWER_BACKFIRE.get(), 1.0F, true);
        Vec3 at = car.partPosition(PartSlot.BOOST);
        if (car.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 40, 0.15, 0.25, 0.15, 0.09);
        }
    }

    /** Takes what's in {@code slot} of its supercharger out for good. */
    @Nullable
    private Fitted lose(PartSlot slot) {
        Fitted blower = car.build().get(PartSlot.BOOST);
        Fitted gone = blower == null ? null : blower.inside().get(slot);
        if (gone != null) {
            car.setBuild(car.build().with(PartSlot.BOOST, blower.withInside(blower.inside().without(slot))));
        }
        return gone;
    }

    private void broke(Fitted part, PartSlot from, SoundEvent sound, boolean bits) {
        car.log().write(Logbook.Kind.BROKE, part.part().displayName(), CarLog.name(driver()), -1.0);
        noise(from, sound, 1.0F, bits);
    }

    private void noise(PartSlot from, SoundEvent sound, float volume, boolean broke) {
        Vec3 at = car.partPosition(from);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, 0.95F + car.getRandom().nextFloat() * 0.1F);
        if (broke && car.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 24, 0.2, 0.1, 0.2, 0.4);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 10, 0.2, 0.1, 0.2, 0.02);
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
