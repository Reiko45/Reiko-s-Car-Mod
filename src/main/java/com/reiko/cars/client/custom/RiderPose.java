package com.reiko.cars.client.custom;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.FrameKind;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** How people sit on a quad or a sled, and in a kart or a buggy: hands on the bars or the wheel, and in something narrow, elbows in and feet together. */
public final class RiderPose {
    /** How far above their hips a rider's shoulders are and how far out, in the layout's pixels; and how far in they can tuck the one by the door. */
    private static final float SHOULDERS = 11.0F;
    private static final float OUT = 4.7F;
    private static final float TUCK = 1.6F;

    private RiderPose() {
    }

    /** Changes the pose the game's just given {@code rider}, if they're on one of those. */
    public static void settle(HumanoidModel<?> model, LivingEntity rider, float age) {
        if (!(rider.getVehicle() instanceof CustomCar car)) {
            return;
        }
        FrameKind frame = car.frame();
        int seat = car.seatOf(rider);
        float[] hips = frame.toy == null ? null : car.hips(seat);
        if (hips == null) {
            return;
        }
        boolean inside = !frame.toy.isAstride();
        if (inside) {
            model.rightLeg.xRot = model.leftLeg.xRot = -1.45F;
            model.rightLeg.yRot = 0.06F;
            model.leftLeg.yRot = -0.06F;
            model.rightLeg.zRot = model.leftLeg.zRot = 0.0F;
        }
        float right = inside && hips[0] > 2.0F ? TUCK : 0.0F;
        float left = inside && hips[0] < -2.0F ? TUCK : 0.0F;
        model.rightArm.x += right;
        model.leftArm.x -= left;
        float[] grips = seat == 0 ? car.layout().grips() : null;
        if (grips != null) {
            // Bars turn with the wheels, and take the hands on them along; on a wheel, they stay where they are.
            float turn = inside ? 0.0F : -car.steerAngle(age - rider.tickCount);
            reach(model.rightArm, grips, turn, hips, 1.0F, OUT - right);
            reach(model.leftArm, grips, turn, hips, -1.0F, OUT - left);
        }
    }

    /** Points {@code arm} at the grip on its side: 1 is the right. */
    private static void reach(ModelPart arm, float[] grips, float turn, float[] hips, float side, float out) {
        float across = grips[0] + side * grips[1] * Mth.cos(turn) - hips[0] - side * out;
        float up = grips[2] - hips[1] - SHOULDERS;
        float back = grips[3] + side * grips[1] * Mth.sin(turn) - hips[2];
        // (A model's x goes the other way from the layout's, and its y down.)
        float far = Mth.sqrt(across * across + up * up + back * back);
        arm.xRot = (float) -Math.acos(Mth.clamp(-up / far, -1.0F, 1.0F));
        arm.yRot = (float) Mth.atan2(across, -back);
        arm.zRot = 0.0F;
    }
}
