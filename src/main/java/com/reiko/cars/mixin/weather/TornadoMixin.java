package com.reiko.cars.mixin.weather;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.compat.weather.TerrainAndWeather;
import com.reiko.cars.trailer.TrailerEntity;
import com.reiko.cars.weather.Outside;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Reiko's Terrain and Weather: its tornadoes would pick up a truck as they do a chicken. What they do to a car is for {@link com.reiko.cars.weather.Blown} to say. */
@Pseudo
@Mixin(targets = "com.reiko.weather.entity.TornadoEntity")
abstract class TornadoMixin {
    @ModifyReturnValue(method = "suction", require = 0, at = @At("RETURN"))
    private static Vec3 reikocars$byWeight(Vec3 way, @Local(argsOnly = true) Entity entity) {
        return (entity instanceof CarEntity || entity instanceof TrailerEntity) && !TerrainAndWeather.isAsking() && Outside.isShared() ? null : way;
    }
}
