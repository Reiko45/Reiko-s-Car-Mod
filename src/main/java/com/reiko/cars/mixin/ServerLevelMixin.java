package com.reiko.cars.mixin;

import com.reiko.cars.climate.Seasons;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whenever the game sees to the snow and ice on a column of blocks, winter's snow is seen to too. */
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {
    @Inject(method = "tickPrecipitation", require = 0, at = @At("TAIL"))
    private void reikocars$winter(BlockPos pos, CallbackInfo info) {
        Seasons.weather((ServerLevel) (Object) this, pos);
    }
}
