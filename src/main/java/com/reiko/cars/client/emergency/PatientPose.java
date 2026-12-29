package com.reiko.cars.client.emergency;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.custom.CustomCar;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Whoever's in the back of a custom ambulance or police car, as they're drawn: small enough to fit, and lying down if they are. */
public final class PatientPose {
    /** How far a lying body's middle is above what it lies on, in blocks. */
    private static final float DEEP = 2.0F / 16.0F;

    private PatientPose() {
    }

    /** The pose is put back after ({@code tipped} has their id). */
    public static void lay(RenderLivingEvent.Pre<?, ?> event, LivingEntity patient, CustomCar car, Set<Integer> tipped) {
        float scale = car.duty().patients.scale(patient);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        if (car.duty().patients.isLying(patient)) {
            // They're where their pillow is, and drawn from their feet up: back by as long as they are. (And with no bed under them, a
            // sleeper's drawn with their head to the west, whichever way they face.)
            Vec3 back = car.forward().scale(-patient.getType().getHeight() * scale);
            pose.translate(back.x, DEEP * scale, back.z);
            pose.mulPose(Axis.YP.rotationDegrees(90.0F - car.getViewYRot(event.getPartialTick())));
            car.setDrawnLying(true);
        }
        pose.scale(scale, scale, scale);
        tipped.add(patient.getId());
    }

    public static void done(LivingEntity patient) {
        if (patient.getVehicle() instanceof CustomCar car) {
            car.setDrawnLying(false);
        }
    }
}
