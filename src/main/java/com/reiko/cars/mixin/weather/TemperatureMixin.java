package com.reiko.cars.mixin.weather;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.compat.weather.TerrainAndWeather;
import com.reiko.cars.weather.Outside;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Reiko's Terrain and Weather: whoever's in a car that's shut is as warm as it is in there, by its heater and its air conditioning. */
@Pseudo
@Mixin(targets = "com.reiko.weather.temperature.Temperature")
abstract class TemperatureMixin {
    @ModifyReturnValue(method = "felt", require = 0, at = @At("RETURN"))
    private static float reikocars$inACar(float felt, @Local(argsOnly = true) LivingEntity entity) {
        return entity.getVehicle() instanceof CarEntity car && !car.level().isClientSide && car.shelters(entity) && Outside.isShared()
                ? TerrainAndWeather.dressed(entity, car.climate().cabin()) : felt;
    }
}
