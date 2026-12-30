package com.reiko.cars.client.assist;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.assist.CarAssists;
import com.reiko.cars.client.wiring.GadgetGlare;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** The light off what a car looks round with while it's driving itself: thin beams, going round and round from the drum on its roof, and a lamp that says it's on. */
public final class AssistGlare {
    private static final double FAR = 64.0;
    private static final int CYAN = 0x5FE3FF;
    private static final int AMBER = 0xFFB74D;

    private AssistGlare() {
    }

    /** Draws it, in the pose the model's in: the car's nose toward -z, its foot at zero. */
    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        int flags = car.assistFlags();
        if (flags == 0 || distance > FAR || !car.build().has(PartSlot.SUMMON) && !car.build().has(PartSlot.PARK_ASSIST)) {
            return;
        }
        PartSlot slot = car.build().has(PartSlot.SUMMON) ? PartSlot.SUMMON : PartSlot.PARK_ASSIST;
        boolean drum = car.build().has(PartSlot.SUMMON, "summon_smart");
        float dark = 1.0F - 0.7F * car.daylight();
        float time = car.level().getGameTime() % 24000L + partialTick;
        boolean waits = (flags & CarAssists.WAITING) != 0;
        int color = waits ? AMBER : CYAN;
        Layout layout = car.layout();
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        VertexConsumer consumer = buffers.getBuffer(GadgetGlare.GLOW);
        for (Layout.Piece piece : layout.pieces) {
            if (piece.slot != slot) {
                continue;
            }
            if (drum) {
                Vector3f lamp = new Vector3f(layout.point(piece, 0.0F, 1.5F, 0.0F));
                for (int i = 0; i < 4; i++) {
                    float turned = time * 0.5F + i * Mth.HALF_PI;
                    Vector3f way = new Vector3f(Mth.cos(turned), i % 2 == 0 ? -0.14F : -0.24F, Mth.sin(turned)).normalize();
                    GadgetGlare.beam(pose.last(), consumer, lamp, way, 0.35F, 46.0F, 1.4F, color, 0.25F + 0.35F * dark);
                }
                GadgetGlare.flare(pose.last(), consumer, lamp, 3.4F, color, 0.1F + 0.2F * dark);
            } else if (slot == PartSlot.SUMMON) {
                float blinks = 0.5F + 0.5F * Mth.sin(time * 0.35F);
                GadgetGlare.flare(pose.last(), consumer, new Vector3f(layout.point(piece, 0.0F, 1.2F, 0.0F)), 2.6F, color, (0.12F + 0.25F * dark) * blinks);
            }
        }
        pose.popPose();
    }
}
