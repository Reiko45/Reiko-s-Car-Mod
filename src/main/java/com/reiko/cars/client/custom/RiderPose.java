package com.reiko.cars.client.custom;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.FrameKind;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** How people sit on a motorcycle, a quad or a sled, and in a kart or a buggy: hands on the bars or the wheel, wherever those are, and in something narrow, elbows in and feet together. */
public final class RiderPose {
    /** How far above their hips a rider's shoulders are and how far out, in the layout's pixels; and how far in they can tuck the one by the door. */
    private static final float SHOULDERS = 11.0F;
    private static final float OUT = 4.7F;
    private static final float TUCK = 1.6F;
    /** How far it is from their hips to their shoulders and from there to the palms of their hands, and how far a motorcycle's bars can have them lean over for that. */
    private static final float BACK = 9.4F;
    private static final float ARM = 8.8F;
    private static final float FURTHEST = 0.8F;

    private RiderPose() {
    }

    /** Changes the pose the game's just given {@code rider}, if they're on one of those. Whether they're leaning over after that. */
    public static boolean settle(HumanoidModel<?> model, LivingEntity rider, float age) {
        if (!(rider.getVehicle() instanceof CustomCar car)) {
            return false;
        }
        FrameKind frame = car.frame();
        int seat = car.seatOf(rider);
        float[] hips = frame.toy == null && !frame.isMotorcycle() ? null : car.hips(seat);
        if (hips == null) {
            return false;
        }
        if (frame.isMotorcycle()) {
            return astride(model, car, seat, hips, -car.steerAngle(age - rider.tickCount));
        }
        boolean inside = frame.toy != null && !frame.toy.isAstride();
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
        return false;
    }

    /**
     * On a motorcycle, bars that are far away or low down have whoever's holding them lean over as far as it takes to get to them, and everybody's feet go where the
     * pegs are.
     */
    private static boolean astride(HumanoidModel<?> model, CustomCar car, int seat, float[] hips, float turn) {
        float[] pegs = seat == 0 ? car.layout().pegs() : null;
        if (pegs != null) {
            float rise = car.layout().rise(hips[2]);
            for (int side = -1; side <= 1; side += 2) {
                ModelPart leg = side > 0 ? model.rightLeg : model.leftLeg;
                float across = pegs[0] - 1.8F;
                float down = Math.max(2.0F, hips[1] + rise + SHOULDERS - BACK - pegs[1]);
                float back = Math.min(3.0F, pegs[2] - hips[2]);
                leg.xRot = (float) Mth.atan2(back, down);
                leg.yRot = 0.0F;
                leg.zRot = side * (float) Mth.atan2(Math.max(0.0F, across), Math.hypot(down, back));
            }
        }
        float[] grips = seat == 0 ? car.layout().grips() : null;
        if (grips == null) {
            return false;
        }
        float lean = 0.0F;
        while (lean < FURTHEST && Math.max(far(grips, turn, hips, lean, 1.0F), far(grips, turn, hips, lean, -1.0F)) > ARM) {
            lean += 0.02F;
        }
        float y = 12.0F * (1.0F - Mth.cos(lean));
        float z = -12.0F * Mth.sin(lean);
        model.body.xRot = lean;
        model.body.y = model.head.y = y;
        model.body.z = model.head.z = z;
        model.hat.copyFrom(model.head);
        for (int side = -1; side <= 1; side += 2) {
            ModelPart arm = side > 0 ? model.rightArm : model.leftArm;
            arm.y = y + 2.0F * Mth.cos(lean);
            arm.z = z + 2.0F * Mth.sin(lean);
            float[] way = way(grips, turn, hips, lean, side);
            point(arm, way[0], way[1], way[2]);
        }
        return true;
    }

    /** Puts back what the game doesn't, after {@link #astride}. */
    public static void straighten(HumanoidModel<?> model) {
        model.head.z = 0.0F;
        model.body.z = 0.0F;
        model.hat.copyFrom(model.head);
    }

    /** From the shoulder on that side to the grip on that side, with whoever it is leaning over by {@code lean}: right, up and back. */
    private static float[] way(float[] grips, float turn, float[] hips, float lean, float side) {
        return new float[] {grips[0] + side * grips[1] * Mth.cos(turn) - hips[0] - side * OUT, grips[2] - hips[1] - (SHOULDERS - BACK) - BACK * Mth.cos(lean),
            grips[3] + side * grips[1] * Mth.sin(turn) - hips[2] + BACK * Mth.sin(lean)};
    }

    private static float far(float[] grips, float turn, float[] hips, float lean, float side) {
        float[] way = way(grips, turn, hips, lean, side);
        return Mth.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]);
    }

    /** Points {@code arm} at the grip on its side: 1 is the right. */
    private static void reach(ModelPart arm, float[] grips, float turn, float[] hips, float side, float out) {
        float across = grips[0] + side * grips[1] * Mth.cos(turn) - hips[0] - side * out;
        float up = grips[2] - hips[1] - SHOULDERS;
        float back = grips[3] + side * grips[1] * Mth.sin(turn) - hips[2];
        point(arm, across, up, back);
    }

    /** Points {@code arm} that way: right, up and back. */
    private static void point(ModelPart arm, float across, float up, float back) {
        // (A model's x goes the other way from the layout's, and its y down.)
        float far = Mth.sqrt(across * across + up * up + back * back);
        arm.xRot = (float) -Math.acos(Mth.clamp(-up / far, -1.0F, 1.0F));
        arm.yRot = (float) Mth.atan2(across, -back);
        arm.zRot = 0.0F;
    }
}
