package com.reiko.cars.climate;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.weather.Outside;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * What's in a custom car's radiator: how full it is ({@link CustomCar#coolant}, 0 to 1), and how much of that is antifreeze. A radiator comes
 * filled, half and half. An engine that overheats boils it away, and with less of it the radiator cools worse, until it's topped up:
 * with water, if that's all there is, though water by itself freezes in the cold and splits a hose. Engines cooled by air, and electric
 * ones, haven't any.
 */
public final class Coolant {
    /** As much antifreeze as a radiator comes with. */
    public static final float MIXED = 0.5F;
    /** What a jug of it fills, and a bucket of water. */
    static final float JUG = 0.5F;
    static final float BUCKET = 0.5F;
    /** Below this it's low, and the dashboard says so. */
    public static final float LOW = 0.4F;
    /** How much boils away in a second, just overheating, and for each degree over that. */
    private static final float BOILS = 0.004F;
    private static final float BOILS_MORE = 0.0003F;

    private Coolant() {
    }

    public static boolean isUsedBy(CustomCar car) {
        return car.build().has(PartSlot.RADIATOR) && car.build().has(PartSlot.ENGINE) && !car.isElectric() && car.build().part(PartSlot.ENGINE).stat("air") <= 0.0F
                && CarsConfig.get(CarsConfig.OVERHEATING) && CarsConfig.get(CarsConfig.COOLANT);
    }

    /** How much hotter an engine runs with so much in its radiator: getting on for twice as hot with none. */
    public static double heating(CustomCar car) {
        return isUsedBy(car) ? 1.0 / (0.55 + 0.45 * Math.min(1.0, car.coolant() * 1.25)) : 1.0;
    }

    /** What it freezes at, in degrees C, with so much antifreeze in it: -37 half and half. */
    public static float freezesAt(float antifreeze) {
        return -37.0F * Math.min(1.0F, antifreeze / MIXED);
    }

    /** Once a second, on the server. */
    static void second(CustomCar car, boolean running) {
        float level = car.coolant();
        if (!isUsedBy(car) || level <= 0.0F) {
            return;
        }
        float heat = car.heat();
        if (running && heat > car.boilsAt()) {
            // (What runs over into a bottle is drawn back again as it cools.)
            car.setCoolant(level - (BOILS + BOILS_MORE * (heat - car.boilsAt())) * (float) (1.0 - com.reiko.cars.cooling.CoolingSystem.returns(car.build())), car.antifreeze());
            if (car.coolant() <= 0.0F && car.getControllingPassenger() instanceof ServerPlayer driver) {
                driver.displayClientMessage(Component.translatable("climate.reikocars.boiled_dry"), true);
            }
        } else if (!running && heat < freezesAt(car.antifreeze()) - 1.0F && level > 0.2F) {
            car.setCoolant(0.15F, car.antifreeze()); // the hose it split lets the rest out as it thaws
            car.level().playSound(null, car.getX(), car.getY() + 0.5, car.getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.7F, 0.6F);
        }
    }

    /** What {@code held} would put in a radiator: antifreeze and water, or water; or null. */
    public static boolean isFor(ItemStack held) {
        return held.is(ModItems.COOLANT.get());
    }

    /** {@code player} tops up {@code car} with a jug of coolant, or a bucket of {@code water}. */
    static InteractionResult pour(CustomCar car, Player player, InteractionHand hand, boolean water) {
        ItemStack held = player.getItemInHand(hand);
        if (!isUsedBy(car) || water && car.coolant() > 0.95F) {
            if (water) {
                return InteractionResult.PASS;
            }
            if (!car.level().isClientSide) {
                player.displayClientMessage(Component.translatable("climate.reikocars.no_radiator"), true);
            }
            return InteractionResult.sidedSuccess(car.level().isClientSide);
        }
        if (car.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Vec3 at = car.partPosition(PartSlot.RADIATOR);
        if (car.heat() > Math.min(CustomCar.HOT, car.hotAt()) - 2.0F) {
            // The cap comes off, and so does what's boiling under it.
            if (car.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.5, at.z, 30, 0.25, 0.3, 0.25, 0.12);
            }
            car.level().playSound(null, at.x, at.y, at.z, SoundEvents.LAVA_EXTINGUISH, SoundSource.NEUTRAL, 1.0F, 1.1F);
            player.hurt(car.damageSources().hotFloor(), 2.0F);
            player.displayClientMessage(Component.translatable("climate.reikocars.cap_hot"), true);
            return InteractionResult.CONSUME;
        }
        float before = car.coolant();
        if (before > 0.98F && (water || car.antifreeze() >= MIXED - 0.01F)) {
            player.displayClientMessage(Component.translatable("climate.reikocars.radiator_full"), true);
            return InteractionResult.CONSUME;
        }
        // (With no room for it, what's in there is let out for what's going in.)
        float in = water ? BUCKET : JUG;
        float kept = Math.min(before, 1.0F - in);
        float antifreeze = (kept * car.antifreeze() + (water ? 0.0F : in * (MIXED + 0.2F))) / (kept + in);
        car.setCoolant(Math.min(1.0F, before + in), Math.min(water ? 1.0F : 0.6F, antifreeze));
        if (water) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.BUCKET)));
        } else {
            held.consume(1, player);
        }
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, 1.0F, 0.8F);
        player.displayClientMessage(reading(car), true);
        return InteractionResult.CONSUME;
    }

    /** "Coolant: 80%, good down to -35°F (-37°C)". */
    public static Component reading(CustomCar car) {
        return Component.translatable("climate.reikocars.coolant", Math.round(car.coolant() * 100.0F), Air.describeBoth(Mth.floor(freezesAt(car.antifreeze()))));
    }

    /** Whether {@code air} is what a desert's like. */
    public static boolean isHot(float air) {
        return air > (Outside.isShared() ? 26.0F : 28.0F);
    }

    /** An engine's just overheated: {@code driver} finds out what the desert's like. */
    public static void boiledOver(CustomCar car, ServerPlayer driver) {
        if (driver != null && isHot(car.climate().air())) {
            CarAdvancements.award(driver, "boiled_over");
        }
    }
}
