package com.reiko.cars.client.offroad;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.offroad.Lean;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Quaternionf;

/** Draws cars, and who's in them, as the ground has them: tipped, or down in it (see {@link Lean}). */
public final class OffRoadView {
    private OffRoadView() {
    }

    /** Moves {@code pose}, which has the car standing on its zero, to where it's really got to. */
    public static void settle(CarEntity car, float yaw, float partialTick, PoseStack pose) {
        Lean lean = car.groundLean();
        if (!lean.isLeaning()) {
            return;
        }
        pose.translate(0.0, lean.up(partialTick), 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.mulPose(lean.turned(partialTick));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
    }

    /** Tips whoever's in a ready-made car with it, about their eyes, which are where they ought to be already; {@code tipped} has their id, for it to be put back. */
    public static void tipRider(RenderLivingEvent.Pre<?, ?> event, LivingEntity rider, Set<Integer> tipped) {
        if (!(rider.getVehicle() instanceof CarEntity car) || !car.groundLean().isLeaning()) {
            return;
        }
        float partialTick = event.getPartialTick();
        float yaw = car.getViewYRot(partialTick) * Mth.DEG_TO_RAD;
        float eyes = rider.getEyeHeight();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0.0F, eyes, 0.0F);
        pose.mulPose(new Quaternionf().rotateY(-yaw).mul(car.groundLean().turned(partialTick)).rotateY(yaw));
        pose.translate(0.0F, -eyes, 0.0F);
        tipped.add(rider.getId());
    }
}
