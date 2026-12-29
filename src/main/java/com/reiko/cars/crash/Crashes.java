package com.reiko.cars.crash;

import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What comes of a crash besides the bent metal (which is {@link CarDamage}'s): what it does to the car that was hit, the glass coming
 * down, and cracks running on afterwards. What it does to the people in it is {@link Occupants}'.
 */
public final class Crashes {
    /** How much of what the car that hit it feels, the one that was hit does: it's shoved, not stopped. */
    private static final double SHOVED = 0.75;
    /** How many blocks a car's driven for a crack in its glass to run on a little: off the road, three times as fast. */
    static final double CRACK_RUNS = 400.0;
    private static final double ROUGH = 3.0;

    private Crashes() {
    }

    /** {@code by} has just run into {@code other} at {@code impact}, where {@code contact} says; {@code angle} is which side of {@code by} that was. */
    public static void struck(CarEntity by, CarEntity other, double impact, double angle, Contact contact) {
        if (by.level().isClientSide || !CarsConfig.get(CarsConfig.CRASH_BOTH) || other.isPassengerOfSameVehicle(by)) {
            return;
        }
        // It came at the other from the way it was stopped from going, so that's the side of the other it's on.
        Vec3 way = by.forward().scale(Math.cos(angle)).add(by.left().scale(Math.sin(angle)));
        double from = Math.atan2(-way.dot(other.left()), -way.dot(other.forward()));
        Hit at = Contact.on(other, contact.at(), Math.min(1.0F, by.carType().width / (Math.abs(Math.cos(from)) > 0.7 ? other.carType().width : other.length())),
                contact.hit().low(), contact.hit().high());
        // (On the side it was hit on, all the way out.)
        CarDamage.Zone side = Math.abs(Math.cos(from)) >= Math.abs(Math.sin(from)) ? Math.cos(from) > 0.0 ? CarDamage.Zone.FRONT : CarDamage.Zone.REAR
                : Math.sin(from) > 0.0 ? CarDamage.Zone.LEFT : CarDamage.Zone.RIGHT;
        other.crash(impact * SHOVED, from, Hit.at(side, at.place(side), at.width(), at.low(), at.high()));
    }

    /** After {@code car} has crashed at {@code impact}: {@code before} is what it was like until then. */
    public static void shaken(CarEntity car, double impact, double angle, @Nullable Hit hit, CarDamage before) {
        if (!(car.level() instanceof ServerLevel level)) {
            return;
        }
        Occupants.shaken(car, level, impact, angle);
        glass(car, level, before);
    }

    /** The sound of whatever glass has gone since {@code before}, and the bits of it. */
    static void glass(CarEntity car, ServerLevel level, CarDamage before) {
        CarDamage now = car.condition().damage();
        boolean cracked = false;
        boolean burst = false;
        for (int i = 0; i < CarDamage.WINDOWS; i++) {
            if (now.window(i) == CarDamage.SHATTERED && before.window(i) != CarDamage.SHATTERED) {
                burst = true;
                Vec3 at = window(car, i);
                Vec3 along = i < 2 ? car.left() : car.forward();
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GLASS.defaultBlockState()), at.x, at.y, at.z, 40, Math.abs(along.x) * 0.4 + 0.08,
                        0.18, Math.abs(along.z) * 0.4 + 0.08, 0.15);
            } else if (now.cracks() != before.cracks() && now.window(i) == CarDamage.CRACKED && (now.cracks() >>> i * 16 & 0xFFFFL) != (before.cracks() >>> i * 16 & 0xFFFFL)) {
                cracked = true;
            }
        }
        if (burst) {
            level.playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), ModSounds.GLASS_BURST.get(), SoundSource.NEUTRAL, 1.0F, 0.92F + car.getRandom().nextFloat() * 0.16F);
        }
        if (cracked) {
            level.playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), ModSounds.GLASS_CRACK.get(), SoundSource.NEUTRAL, 0.8F, 0.9F + car.getRandom().nextFloat() * 0.2F);
        }
    }

    /** About where window {@code index} of {@code car} is. */
    static Vec3 window(CarEntity car, int index) {
        double up = car.carType().height * 0.75;
        Vec3 middle = car.position().add(0.0, up, 0.0);
        return switch (index) {
            case CarDamage.WINDSHIELD -> middle.add(car.forward().scale(car.length() * 0.15));
            case CarDamage.BACK_WINDOW -> middle.add(car.forward().scale(-car.length() * 0.3));
            case CarDamage.LEFT_WINDOW -> middle.add(car.left().scale(car.carType().width * 0.45));
            default -> middle.add(car.left().scale(-car.carType().width * 0.45));
        };
    }

    /** Every tick {@code car}'s been driven {@code moved} blocks: any crack in its glass runs on, sooner or later. */
    public static void drove(CarEntity car, double moved) {
        CarDamage damage = car.condition().damage();
        if (moved <= 0.0 || damage.windows() == 0 || damage.cracks() == 0L) {
            return;
        }
        if (car.getRandom().nextDouble() < moved * (car.isOffRoad() ? ROUGH : 1.0) / CRACK_RUNS) {
            int index = car.getRandom().nextInt(CarDamage.WINDOWS);
            // (Driving it only ever runs it as far as it'll go: it takes a knock to bring it down.)
            if (damage.window(index) == CarDamage.CRACKED && damage.crack(index, BodyShop.seed(car)).grown() < Crack.MOST) {
                car.setCondition(car.condition().withDamage(damage.withCrackRun(index, 1, BodyShop.seed(car))));
                if (car.level() instanceof ServerLevel level) {
                    level.playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), ModSounds.GLASS_CRACK.get(), SoundSource.NEUTRAL, 0.25F, 1.3F);
                }
            }
        }
    }

    /** It's come down off something, falling at {@code pace} blocks a tick: cracked glass doesn't like that. */
    public static void landed(CarEntity car, double pace) {
        CarDamage before = car.condition().damage();
        if (pace < 0.4 || before.windows() == 0 || !(car.level() instanceof ServerLevel level)) {
            return;
        }
        CarDamage after = before;
        for (int i = 0; i < CarDamage.WINDOWS; i++) {
            after = after.withCrackRun(i, Mth.ceil((pace - 0.3) * 4.0) - car.getRandom().nextInt(2), BodyShop.seed(car));
        }
        if (!after.equals(before)) {
            CarCondition is = car.condition();
            car.setCondition(is.withDamage(after));
            glass(car, level, before);
        }
    }
}
