package com.reiko.cars.mixin.client;

import com.reiko.cars.client.custom.RiderPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever's on an off-road toy sits on it (or in it) the way they would: see {@link RiderPose}. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", require = 0, at = @At("TAIL"))
    private void reikocars$sit(LivingEntity rider, float swing, float swung, float age, float yaw, float pitch, CallbackInfo info) {
        if (rider.isPassenger()) {
            RiderPose.settle((HumanoidModel<?>) (Object) this, rider, age);
        }
    }
}
