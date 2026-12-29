package com.reiko.cars.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.reiko.cars.climate.Seasons;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Where winter makes snow of the rain, it isn't raining: see {@link Seasons}. */
@Mixin(Level.class)
abstract class LevelMixin {
    @WrapOperation(method = "isRainingAt", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
    private Biome.Precipitation reikocars$winter(Biome biome, BlockPos pos, Operation<Biome.Precipitation> usual) {
        return Seasons.precipitation((Level) (Object) this, biome, usual.call(biome, pos));
    }
}
