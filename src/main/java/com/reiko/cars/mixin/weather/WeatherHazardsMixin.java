package com.reiko.cars.mixin.weather;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.trailer.CamperLife;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reiko's Terrain and Weather: hail, ash, stinging rain and the wind's chill don't get at anybody in a car that's shut, or in bed in a camper. */
@Pseudo
@Mixin(targets = "com.reiko.weather.weather.WeatherHazards")
abstract class WeatherHazardsMixin {
    @Inject(method = "onEntityTick", require = 0, at = @At("HEAD"), cancellable = true)
    private static void reikocars$inACar(EntityTickEvent.Post event, CallbackInfo info) {
        if (event.getEntity().getVehicle() instanceof CarEntity car && car.shelters(event.getEntity()) || CamperLife.isAbed(event.getEntity())) {
            info.cancel();
        }
    }
}
