package com.reiko.cars.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.reiko.cars.climate.Seasons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Winter's snow, coming down: drawn as snow, and without the splashes and the sound of rain. */
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @WrapOperation(method = {"renderSnowAndRain", "tickRain"}, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
    private Biome.Precipitation reikocars$winter(Biome biome, BlockPos pos, Operation<Biome.Precipitation> usual) {
        Biome.Precipitation is = usual.call(biome, pos);
        return Minecraft.getInstance().level == null ? is : Seasons.precipitation(Minecraft.getInstance().level, biome, is);
    }
}
