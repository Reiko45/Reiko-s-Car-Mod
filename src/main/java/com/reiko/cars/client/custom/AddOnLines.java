package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.addon.Winch;
import com.reiko.cars.addon.WinchHook;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.FireHoseLines;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tow.Towing;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A truck's winch rope, from the winch to wherever its hook is, and the strap to a car it's pulling home. */
final class AddOnLines {
    private static final float[] STEEL = {0.42F, 0.43F, 0.45F};
    private static final float[] SYNTHETIC = {0.94F, 0.45F, 0.10F};
    private static final float[] HOOK = {0.16F, 0.16F, 0.18F};
    private static final float[] STRAP = {0.93F, 0.72F, 0.10F};
    private static final float THIN = 0.022F;
    private static final double HOOK_LONG = 0.28;

    private AddOnLines() {
    }

    /** In the pose the truck's renderer was given: its position, not yet turned. */
    static void draw(CustomCar truck, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        rope(truck, partialTick, pose, buffers);
        strap(truck, partialTick, pose, buffers);
    }

    private static void rope(CustomCar truck, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        WinchHook hook = truck.winchHook();
        if (hook.isStowed()) {
            return;
        }
        Winch winch = truck.winch();
        Vec3 to = winch.target() instanceof Player player ? FireHoseLines.hand(player, player.getMainArm(), partialTick) : winch.hookPoint(partialTick);
        if (to == null) {
            return;
        }
        Vec3 from = winch.mouth(partialTick);
        Vec3 way = to.subtract(from);
        double length = way.length();
        if (length < 0.05) {
            return;
        }
        boolean taut = truck.isReeling();
        float sag = taut ? 0.0F : (float) Math.min(0.9, 0.05 * length);
        Vec3 shank = to.subtract(way.scale(Math.min(HOOK_LONG, length) / length));
        line(truck.level(), pose, buffers, truck.getPosition(partialTick), from, shank, sag, THIN, truck.build().has(PartSlot.WINCH, "winch_rope") ? SYNTHETIC : STEEL);
        line(truck.level(), pose, buffers, truck.getPosition(partialTick), shank, to, 0.0F, 0.06F, HOOK);
    }

    private static void strap(CustomCar truck, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        CarEntity towed = truck.towed();
        Towing.Rig rig = towed == null ? null : truck.towRig();
        if (rig == null || !rig.strap()) {
            return;
        }
        Vec3 from = at(truck, partialTick, truck.frame().tail + 3.0F, 7.0F);
        float nose = towed instanceof CustomCar car ? car.frame().nose : -towed.carType().length * 8.0F;
        line(truck.level(), pose, buffers, truck.getPosition(partialTick), from, at(towed, partialTick, nose, 7.0F), 0.02F, 0.045F, STRAP);
    }

    private static Vec3 at(CarEntity car, float partialTick, float back, float up) {
        return new PartPicker.Spot(car.getPosition(partialTick), Mth.rotLerp(partialTick, car.yRotO, car.getYRot()), 1.0 / 16.0, 0.0F, 0.0F).toWorld(new float[] {0.0F, up, back});
    }

    private static void line(Level level, PoseStack pose, MultiBufferSource buffers, Vec3 origin, Vec3 from, Vec3 to, float sag, float thick, float[] rgb) {
        FireHoseLines.hose(pose, buffers, origin, from, to, FireHoseLines.light(level, from), FireHoseLines.light(level, to), rgb, sag, thick);
    }
}
