package com.reiko.cars.client.paint;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** A ball in some paint, drawn on a screen, to see what the paint's like: the half of it that faces the screen. */
public final class PaintSwatch {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    private static final PaintShine SHINE = new PaintShine().shape(0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F);

    private PaintSwatch() {
    }

    /** Draws it about (x, y), {@code radius} across from its middle. */
    public static void draw(GuiGraphics graphics, int paint, float x, float y, float radius) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 60.0F);
        pose.scale(radius, radius, radius);
        Lighting.setupForEntityInInventory();
        MultiBufferSource.BufferSource buffers = graphics.bufferSource();
        int around = radius > 16.0F ? 48 : 24;
        int rings = radius > 16.0F ? 14 : 7;
        // (Its texture's just white, but a flake's as big as one of these texels.)
        SHINE.sheet(radius * 2.5F, radius * 2.5F);
        SHINE.begin(pose.last(), LightTexture.FULL_BRIGHT);
        SHINE.use(paint);
        ball(pose.last(), SHINE.paint(buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE))), rings, around);
        if (PaintShine.isOn()) {
            for (PaintShine.Coat coat : PaintShine.Coat.ALL) {
                if (PaintShine.wears(paint, coat)) {
                    ball(pose.last(), SHINE.coat(coat, buffers.getBuffer(coat.type)), rings, around);
                }
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    private static void ball(PoseStack.Pose pose, VertexConsumer consumer, int rings, int around) {
        for (int ring = 0; ring < rings; ring++) {
            float in = Mth.HALF_PI * ring / rings;
            float out = Mth.HALF_PI * (ring + 1) / rings;
            for (int i = 0; i < around; i++) {
                float a = Mth.TWO_PI * i / around;
                float b = Mth.TWO_PI * (i + 1) / around;
                corner(pose, consumer, in, a);
                corner(pose, consumer, out, a);
                corner(pose, consumer, out, b);
                corner(pose, consumer, in, b);
            }
        }
    }

    private static void corner(PoseStack.Pose pose, VertexConsumer consumer, float away, float turn) {
        float x = Mth.sin(away) * Mth.cos(turn);
        float y = Mth.sin(away) * Mth.sin(turn);
        float z = Mth.cos(away);
        Vector3f at = pose.pose().transformPosition(x, y, z, new Vector3f());
        Vector3f normal = pose.transformNormal(x, y, z, new Vector3f());
        consumer.addVertex(at.x, at.y, at.z, -1, x * 0.5F + 0.5F, y * 0.5F + 0.5F, OverlayTexture.NO_OVERLAY, LightTexture.FULL_BRIGHT, normal.x, normal.y, normal.z);
    }
}
