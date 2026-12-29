package com.reiko.cars.client.dash;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.wiring.GadgetGlare;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** The red light on the dash of a car with an alarm: a blink every second and a half while it's locked, for anybody looking in to think twice; and as fast as it goes while it's sounding. */
final class AlarmLamp {
    static final RenderType SOLID = RenderType.entityCutoutNoCull(ReikoCars.id("textures/misc/white.png"));
    private static final int EVERY = 30;

    private AlarmLamp() {
    }

    static boolean isLit(CustomCar car, float partialTick) {
        if (!car.build().has(PartSlot.ALARM) || !car.hasCurrent()) {
            return false;
        }
        float time = car.level().getGameTime() % 24000L + partialTick;
        return car.alarmOn() ? time % 6.0F < 3.0F : car.isLocked() && (time + (car.getId() & 31)) % EVERY < 3.0F;
    }

    /** The light, and not the box with the works in it, which is under the dash. */
    @Nullable
    static Layout.Piece piece(CustomCar car) {
        Layout.Piece highest = null;
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot == PartSlot.ALARM && (highest == null || car.layout().point(piece, 0.0F, 0.0F, 0.0F)[1] > car.layout().point(highest, 0.0F, 0.0F, 0.0F)[1])) {
                highest = piece;
            }
        }
        return highest;
    }

    static void draw(CustomCar car, Layout.Piece alarm, PoseStack.Pose pose, MultiBufferSource buffers, double distance) {
        VertexConsumer consumer = buffers.getBuffer(SOLID);
        float r = 0.23F;
        float y0 = 0.32F;
        float y1 = 0.60F;
        float[][][] sides = {
                {{-r, y1, -r}, {-r, y1, r}, {r, y1, r}, {r, y1, -r}}, {{-r, y0, r}, {r, y0, r}, {r, y1, r}, {-r, y1, r}}, {{-r, y0, -r}, {r, y0, -r}, {r, y1, -r}, {-r, y1, -r}},
                {{-r, y0, -r}, {-r, y0, r}, {-r, y1, r}, {-r, y1, -r}}, {{r, y0, -r}, {r, y0, r}, {r, y1, r}, {r, y1, -r}}};
        for (float[][] side : sides) {
            for (float[] corner : side) {
                float[] at = car.layout().point(alarm, corner[0], corner[1], corner[2]);
                consumer.addVertex(pose, at[0], at[1], at[2]).setColor(0xFFFF3A2E).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose, 0.0F, 1.0F, 0.0F);
            }
        }
        // (So small a thing wouldn't be seen from across the street without a little glare round it.)
        GadgetGlare.flare(pose, buffers.getBuffer(GadgetGlare.GLOW), new Vector3f(car.layout().point(alarm, 0.0F, 0.5F, 0.0F)), 1.2F + (float) distance * 0.12F, 0xFF2A1A, 0.75F - 0.4F * car.daylight());
    }
}
