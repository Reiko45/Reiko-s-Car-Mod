package com.reiko.cars.climate;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** What somebody standing by a car does for it in the weather: chains on its tires, ice off its windshield, and what its radiator and its washers are filled with. */
public final class WeatherWork {
    private WeatherWork() {
    }

    /** {@code player} using what's in their {@code hand} on {@code car}: PASS if that's nothing to do with any of this. */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = car.level().isClientSide;
        if (car.hasPassenger(player) || car.isPassenger()) {
            return InteractionResult.PASS;
        }
        boolean coolant = Coolant.isFor(held);
        // (A bucket of water goes over the car, unless it's the radiator that wants it.)
        boolean water = held.is(Items.WATER_BUCKET) && !player.isSecondaryUseActive() && car instanceof CustomCar custom && Coolant.isUsedBy(custom)
                && custom.coolant() < 0.9F;
        boolean ours = held.is(ModItems.TIRE_CHAINS.get()) || held.is(ModItems.ICE_SCRAPER.get()) || held.is(ModItems.WASHER_FLUID.get()) || coolant || water;
        boolean off = held.isEmpty() && hand == InteractionHand.MAIN_HAND && player.isSecondaryUseActive() && car.chains() != 0;
        if (!ours && !off) {
            return InteractionResult.PASS;
        }
        if (!held.is(ModItems.ICE_SCRAPER.get()) && !car.canBeUsedBy(player)) {
            if (!client) {
                player.displayClientMessage(Component.translatable("car.reikocars.not_yours", car.ownerName()), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (off) {
            Chains.takeOff(car, player);
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(ModItems.TIRE_CHAINS.get())) {
            return Chains.fit(car, player, hand);
        }
        if (coolant || water) {
            if (car instanceof CustomCar custom) {
                return Coolant.pour(custom, player, hand, water);
            }
            if (!client) {
                player.displayClientMessage(Component.translatable("climate.reikocars.sealed"), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(ModItems.WASHER_FLUID.get())) {
            if (!client) {
                boolean wants = car.hasWipers();
                if (wants && car.climate().fillWashers()) {
                    held.consume(1, player);
                    car.level().playSound(null, car.getX(), car.getY() + 0.5, car.getZ(), SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, 1.0F, 1.1F);
                    player.displayClientMessage(Component.translatable("climate.reikocars.fluid_in"), true);
                } else {
                    player.displayClientMessage(Component.translatable(wants ? "climate.reikocars.fluid_full" : "climate.reikocars.no_washers"), true);
                }
            }
            return InteractionResult.sidedSuccess(client);
        }
        return scrape(car, player, hand, held);
    }

    private static InteractionResult scrape(CarEntity car, Player player, InteractionHand hand, ItemStack held) {
        if (player.getCooldowns().isOnCooldown(held.getItem())) {
            return InteractionResult.CONSUME;
        }
        if (car.level() instanceof ServerLevel level) {
            boolean icy = car.climate().frost() > 0.0F;
            if (!car.climate().scrape()) {
                player.displayClientMessage(Component.translatable("climate.reikocars.no_frost"), true);
                return InteractionResult.CONSUME;
            }
            held.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            Vec3 at = car.position().add(car.forward().scale(car.length() * 0.15)).add(0.0, car.carType().height * 0.75, 0.0);
            level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 16, car.carType().width * 0.3, 0.15, 0.2, 0.03);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.SNOW_BREAK, SoundSource.NEUTRAL, 1.0F, 1.5F);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.NEUTRAL, 0.5F, 1.7F);
            if (icy && car.climate().frost() <= 0.0F && player instanceof ServerPlayer server) {
                CarAdvancements.award(server, "scraped");
            }
        }
        player.getCooldowns().addCooldown(held.getItem(), 10);
        player.swing(hand);
        return InteractionResult.sidedSuccess(car.level().isClientSide);
    }
}
