package com.reiko.cars.mixin.client;

import com.reiko.cars.client.custom.RiderPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whoever's on a motorcycle or an off-road toy sits on it (or in it) the way they would: see {@link RiderPose}. */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    /** Whether the last to be drawn with this was leaning over: the game puts most of that right by itself, but not all of it. */
    @Unique
    private boolean reikocars$leans;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", require = 0, at = @At("TAIL"))
    private void reikocars$sit(LivingEntity rider, float swing, float swung, float age, float yaw, float pitch, CallbackInfo info) {
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        if (reikocars$leans) {
            RiderPose.straighten(model);
        }
        reikocars$leans = rider.isPassenger() && RiderPose.settle(model, rider, age);
    }
}
