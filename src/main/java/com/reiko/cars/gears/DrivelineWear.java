package com.reiko.cars.gears;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.registry.ModSounds;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What driving does to a gearbox, a driveline and an axle that were built up by hand, on the server: the clutch wears as it slips, and synchros as they grind; and
 * what's worked harder than it's made for lets go, a gear at a time or all at once. Those that come in one piece never do.
 */
public final class DrivelineWear {
    /** A part takes this much more than it's rated for before there's any chance of it breaking. */
    public static final double BREAKS = 1.12;
    /** How likely it is to, for each whole time over that: each second of working it flat out; and all at once, for the clutch being dropped on it. */
    private static final double EACH_SECOND = 0.05;
    private static final double AT_ONCE = 0.3;
    /** What nitrous adds to what goes through it. */
    private static final double NITROUS = 1.4;
    /** Hundredths of an ordinary clutch gone: each second it slips altogether; each time it takes a car from a standstill; and each time it's dropped with the revs up. */
    private static final double SLIPPING = 3.0;
    private static final double SETTING_OFF = 0.12;
    private static final double DROPPED = 1.2;
    /** And of a synchro, each time it's made to grind. */
    private static final double GRINDING = 2.5;
    /** Worn this far, there's something to be said about it. */
    private static final int TIRED = 75;

    private final CustomCar car;
    private double before;
    private double gaining;
    private boolean stood = true;
    private int told;

    public DrivelineWear(CustomCar car) {
        this.car = car;
    }

    /** Once a tick, having gone {@code blocks}. */
    public void tick(double blocks, boolean running) {
        gaining += (blocks - before - gaining) * 0.2;
        before = blocks;
        BuildStats stats = car.stats();
        if (told > 0) {
            told--;
        }
        if (!stats.train.isBuilt() || !running) {
            stood = blocks < 0.01;
            return;
        }
        if (blocks < 0.01) {
            stood = true;
        } else if (stood && blocks > 0.05) {
            stood = false;
            wear(PartSlot.CLUTCH, SETTING_OFF * Mth.clamp(stats.mass / 1300.0, 0.6, 4.0) * (car.gearbox().byHand() ? 1.5 : 1.0));
        }
        if (car.tickCount % 20 != 0 || blocks < 0.03) {
            return;
        }
        double work = work(blocks);
        double slips = Math.max(0.0, 1.0 - stats.train.clutch / Math.max(1.0, power()));
        if (stats.train.hasBox() && slips > 0.02 && work > 0.5) {
            wear(PartSlot.CLUTCH, SLIPPING * slips * work);
            if (told == 0) {
                told = 200;
                tell(Component.translatable("custom.reikocars.clutch_slips"));
            }
            smoke(PartSlot.TRANSMISSION, 6);
        }
        strain(1.0, EACH_SECOND * work * work);
    }

    /** How hard its driver's working it, 0 to 1: as near as can be told from here. */
    private double work(double blocks) {
        Gearbox box = car.gearbox();
        double top = Math.max(0.1, car.topSpeed());
        return box.byHand() ? box.isGasDown() && box.isJoined() ? 1.0 : 0.0 : gaining > 0.0012 ? 1.0 : Math.min(1.0, Math.pow(blocks / top, 2.0));
    }

    /** The horsepower its engine's putting into it, flat out. */
    private double power() {
        return car.stats().horsepower * car.condition().power() * car.symptoms().power * (!car.isBoosting() ? 1.0 : car.spraying().isOwn() ? car.spraying().gives() : NITROUS);
    }

    /** The gear it's in, from 1, as near as can be told: a box that shifts itself is in whichever pulls best. */
    private int gear() {
        BuildStats stats = car.stats();
        Gearbox box = car.gearbox();
        double speed = before / CarsConfig.get(CarsConfig.SPEED) * (car.footing().isLow() ? car.drivetrain().low() : 1.0);
        return box.byHand() ? Math.max(0, box.gear()) : stats.train.hasBox() ? GearTrain.gearFor(speed, stats.tops, revs -> stats.engine.power(revs * stats.engine.redline)) : 0;
    }

    /** What its gears turn the engine down by just now, not counting the axle's. */
    private double ratio(int gear) {
        double[] ratios = car.stats().train.ratios();
        double low = car.footing().isLow() ? car.drivetrain().low() : 1.0;
        if (gear > 0 && gear <= ratios.length) {
            return Math.max(0.5, ratios[gear - 1]) * low;
        }
        // (For a box in one piece, near enough what one with as many gears would have.)
        double step = car.gearbox().byHand() && gear > 0 ? car.gearbox().speedIn(gear, 1.0) : Mth.clamp(before / Math.max(0.1, car.topGear()), 0.25, 1.0);
        return 0.75 / Math.max(0.2, step) * low;
    }

    /**
     * Works it all {@code harder} times as hard as its engine does by itself, for a moment: {@code chance} is how likely what can't take that is to go, for each
     * whole time too much. True if something did.
     */
    public boolean strain(double harder, double chance) {
        if (chance <= 0.0 || !CarsConfig.get(CarsConfig.DRIVELINE_FAILURES)) {
            return false;
        }
        int gear = gear();
        List<GearTrain.Load> loads = car.stats().train.loads(power(), ratio(gear), gear);
        for (GearTrain.Load load : loads.stream().sorted(Comparator.comparingDouble(GearTrain.Load::load).reversed()).toList()) {
            double over = load.load() * harder - BREAKS;
            if (over > 0.0 && car.getRandom().nextDouble() < over * chance) {
                snap(load.in(), load.slot());
                return true;
            }
        }
        return false;
    }

    /** What's just happened to the gearbox, in a car whose driver's shifting for themselves. */
    public void on(Gearbox.Event event) {
        BuildStats stats = car.stats();
        if (!stats.train.isBuilt()) {
            return;
        }
        double jolts = jolts();
        switch (event) {
            // (Tires that let go take the worst of it. Ones that don't leave it to everything between them and the engine.)
            case SPUN -> {
                wear(PartSlot.CLUTCH, DROPPED);
                strain(1.0 + 0.2 * stats.train.grabs + jolts, AT_ONCE);
            }
            case DROPPED -> {
                wear(PartSlot.CLUTCH, DROPPED * 1.5);
                strain(1.4 + 0.35 * stats.train.grabs + jolts, AT_ONCE);
            }
            case GROUND -> wear(PartSlot.SYNCHROS, GRINDING);
            case SHIFTED -> {
                if (stats.train.dogs && car.gearbox().isGasDown() && !car.gearbox().isClutchIn()) {
                    strain(1.0 + jolts, AT_ONCE * 0.15);
                }
            }
            default -> {
            }
        }
    }

    /** How hard its gears knock together going in. */
    private double jolts() {
        Fitted box = car.build().get(PartSlot.TRANSMISSION);
        return box == null || box.inside().get(PartSlot.SYNCHROS) == null ? 0.0 : box.inside().get(PartSlot.SYNCHROS).part().stat("jolts");
    }

    /** Wears {@code amount} hundredths off what's in {@code slot} of its gearbox: less off one that's made to last. */
    public void wear(PartSlot slot, double amount) {
        Build build = car.build();
        Fitted box = build.get(PartSlot.TRANSMISSION);
        Fitted part = box == null || !box.part().isCase() ? null : box.inside().get(slot);
        if (part == null) {
            return;
        }
        double off = amount * CarsConfig.get(CarsConfig.WEAR) / Math.max(1.0, part.part().stat("lasts")) / Math.max(0.6, part.made());
        int by = Mth.floor(off + car.getRandom().nextDouble()); // (a little wear is a little chance of a whole hundredth)
        int to = Math.min(100, part.setting() + by);
        if (to == part.setting()) {
            return;
        }
        car.setBuild(build.with(PartSlot.TRANSMISSION, box.withInside(box.inside().with(slot, part.withSetting(to)))));
        if (part.setting() < TIRED && to >= TIRED) {
            tell(Component.translatable("custom.reikocars.part_tired", part.part().displayName()));
        } else if (to == 100) {
            tell(Component.translatable("custom.reikocars.part_worn_out", part.part().displayName()));
        }
    }

    /** What's in {@code slot} of its gearbox, its driveline or its axle ({@code in}) is scrap. A gear's just one it hasn't got any more; without any of the rest, it goes nowhere. */
    public void snap(PartSlot in, PartSlot slot) {
        Build build = car.build();
        Fitted whole = build.get(in);
        Fitted part = whole == null ? null : whole.inside().get(slot);
        if (part == null) {
            return;
        }
        boolean gear = slot.kind == PartKind.GEAR_PAIR;
        Component what = gear ? Component.translatable("custom.reikocars.gear_stripped", slot.displayName())
                : Component.translatable("custom.reikocars.part_snapped", part.part().displayName());
        car.setBuild(build.with(in, whole.withInside(whole.inside().without(slot))));
        ServerPlayer driver = driver();
        car.log().write(Logbook.Kind.BROKE, gear ? slot.displayName() : part.part().displayName(), CarLog.name(driver), -1.0);
        Vec3 at = car.partPosition(in);
        car.level().playSound(null, at.x, at.y, at.z, ModSounds.GEAR_STRIP.get(), SoundSource.NEUTRAL, 1.0F, gear ? 1.1F : 0.85F);
        if (car.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.CRIT, at.x, at.y - 0.1, at.z, 24, 0.2, 0.1, 0.2, 0.35);
            server.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 12, 0.2, 0.1, 0.2, 0.02);
        }
        tell(what);
        if (driver != null) {
            CarAdvancements.award(driver, gear ? "stripped_gear" : "snapped_driveline");
        }
    }

    private void smoke(PartSlot in, int puffs) {
        if (car.level() instanceof ServerLevel server) {
            Vec3 at = car.partPosition(in);
            server.sendParticles(ParticleTypes.SMOKE, at.x, at.y - 0.1, at.z, puffs, 0.25, 0.1, 0.25, 0.01);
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
}
