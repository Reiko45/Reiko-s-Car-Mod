package com.reiko.cars.client.wiring;

import com.reiko.cars.custom.CustomCar;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The four ears in a car's back bumper: how far it is to whatever's behind it, from left to right. */
final class ParkingSensors {
    /** How far they hear, in blocks, and how close is as good as touching. */
    static final float REACH = 3.2F;
    static final float TOUCHING = 0.45F;
    static final int EARS = 4;

    /** How far it is to something from each ear: {@link #REACH} for nothing. */
    final float[] clear = {REACH, REACH, REACH, REACH};
    private int next;
    private int still;

    /** Listens. {@code tail} is how far back the car goes, in its layout's pixels. */
    void tick(CustomCar car, float tail) {
        float half = car.frame().width / 2.0F - 2.5F;
        for (int ear = 0; ear < EARS; ear++) {
            float x = -half + 2.0F * half * ear / (EARS - 1);
            float near = REACH;
            for (float y : new float[] {10.0F, 21.0F}) { // (over a step it could go up anyway, and about head height for a cow)
                Vec3 from = car.spot().toWorld(new float[] {x, y, tail - 1.0F});
                Vec3 to = car.spot().toWorld(new float[] {x * 1.12F, y, tail + REACH * 16.0F});
                HitResult wall = car.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, car));
                if (wall.getType() != HitResult.Type.MISS) {
                    near = Math.min(near, (float) wall.getLocation().distanceTo(from));
                }
                for (Entity other : car.level().getEntities(car, new AABB(from, to).inflate(0.3), other -> other.isPickable() && !other.isSpectator() && other.getRootVehicle() != car)) {
                    Optional<Vec3> at = other.getBoundingBox().inflate(0.15).clip(from, to);
                    if (at.isPresent()) {
                        near = Math.min(near, (float) at.get().distanceTo(from));
                    }
                }
            }
            clear[ear] = Math.max(0.0F, near - 1.0F / 16.0F);
        }
        still = Math.abs(car.displaySpeed()) < 0.005 ? still + 1 : 0;
    }

    void deaf() {
        java.util.Arrays.fill(clear, REACH);
    }

    float nearest() {
        float near = REACH;
        for (float ear : clear) {
            near = Math.min(near, ear);
        }
        return near;
    }

    /** Whether it's time for a beep: they come faster the closer it is. Standing still, it gives up after a while. */
    boolean beeps() {
        float near = nearest();
        if (near >= REACH || still > 60) {
            next = 0;
            return false;
        }
        if (--next > 0) {
            return false;
        }
        next = near < TOUCHING ? 3 : 4 + (int) ((near - TOUCHING) / (REACH - TOUCHING) * 14.0F);
        return true;
    }

    /** Green, yellow or red. */
    static int color(float clear) {
        return clear < 0.8F ? 0xF0403A : clear < 1.7F ? 0xF6C83C : 0x4CD964;
    }
}
