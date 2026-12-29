package com.reiko.cars.mixin.weather;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.compat.weather.TerrainAndWeather;
import com.reiko.cars.trailer.CamperLife;
import com.reiko.cars.weather.Outside;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Reiko's Terrain and Weather: whoever's in a car that's shut is as warm as it is in there, by its heater and its air conditioning; and whoever's
 * in bed in a camper, a van or a semi's sleeper is as warm as anybody is in bed.
 */
@Pseudo
@Mixin(targets = "com.reiko.weather.temperature.Temperature")
abstract class TemperatureMixin {
    @Unique
    private static final float REIKOCARS$SNUG = 16.0F;
    @Unique
    private static final float REIKOCARS$STUFFY = 28.0F;

    @ModifyReturnValue(method = "felt", require = 0, at = @At("RETURN"))
    private static float reikocars$inACar(float felt, @Local(argsOnly = true) LivingEntity entity) {
        if (entity.level().isClientSide || !Outside.isShared()) {
            return felt;
        }
        if (entity.getVehicle() instanceof CarEntity car && car.shelters(entity)) {
            return TerrainAndWeather.dressed(entity, car.climate().cabin());
        }
        return CamperLife.isAbed(entity) ? Mth.clamp(felt, REIKOCARS$SNUG, REIKOCARS$STUFFY) : felt;
    }
}
