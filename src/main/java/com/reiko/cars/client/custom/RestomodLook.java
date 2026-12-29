package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Restomod;
import com.reiko.cars.custom.Rust;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * How a ready-made car looks with its hood up, or with other parts in it: its own model with what's gone left out, and the parts
 * themselves (and what's under the hood) by their {@link CustomLook}. One that's as it came, with its hood shut, is only its model.
 */
public final class RestomodLook {
    private RestomodLook() {
    }

    /**
     * Draws what {@code car}'s own model hasn't got, painted {@code paint}, and sets up the rest: {@code model}, and {@code pose}, which has
     * the car standing on its zero with its front toward -z, for its body to be drawn as high as its springs hold it. Gives how far up its
     * hood is, in radians.
     */
    public static float setUp(CarEntity car, CarModel model, int paint, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance, int light) {
        Restomod mods = car.restomod();
        if (mods == null) {
            return 0.0F;
        }
        float hood = mods.hood(partialTick) * Restomod.OPEN * Mth.DEG_TO_RAD;
        if (hood <= 0.0F && !mods.isChanged()) {
            model.fit(0.0F, wheel -> true, true, true, 0.0F, 0.0F);
            return 0.0F;
        }
        Build build = mods.build();
        FrameKind frame = mods.frame();
        CustomLook look = CustomLook.of(FrameKind.restomod(car.carType(), hood > 0.0F || mods.sticksOut()), build, Rust.CLEAN);
        boolean onStands = !car.isVehicle() && !car.isPassenger() && !car.isOnLift();
        pose.pushPose();
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        look.drawParts(pose, buffers, build, paint, distance, onStands, car.wheelAngle(partialTick), car.steerAngle(partialTick), light);
        pose.popPose();
        Layout layout = look.layout;
        float front = layout.rise(frame.frontAxle);
        float rear = layout.rise(frame.rearAxle);
        model.fit(hood, wheel -> frame.isFactory(build, PartSlot.TIRES.get(wheel)), frame.isFactory(build, PartSlot.FRONT_SUSPENSION),
                frame.isFactory(build, PartSlot.REAR_SUSPENSION), front, rear);
        if (front != 0.0F || rear != 0.0F) {
            // As much higher at each axle as the springs there hold it, and in between and beyond by the same slope.
            pose.last().pose().mul(new Matrix4f().m21((rear - front) / (frame.rearAxle - frame.frontAxle)).m31(layout.rise(0.0F) / 16.0F));
        }
        return hood;
    }
}
