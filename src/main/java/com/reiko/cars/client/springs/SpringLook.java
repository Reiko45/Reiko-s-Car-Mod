package com.reiko.cars.client.springs;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.wheels.WheelItemRenderer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringShapes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/** Draws a spring, a shock or a fork of somebody's own by itself, on a screen. (On a car, it's drawn with the rest of that.) */
final class SpringLook {
    private SpringLook() {
    }

    static CustomPart part(SpringDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    static PartMesh mesh(SpringDesign design, String model) {
        return PartMesh.of(part(design).shape(), model);
    }

    /**
     * Draws one with the middle of its foot at (x, y) on the screen, {@code scale} to each of the model's pixels: standing up, or tipped {@code tip} degrees over to the right, and turned
     * {@code yaw} about itself. It's painted {@code paint}, or if that's -1 as it's drawn up.
     */
    static void draw(GuiGraphics graphics, SpringDesign design, String model, float x, float y, float scale, float tip, float yaw, float pitch, int paint) {
        CustomPart part = part(design);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 120.0F);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));
        pose.mulPose(Axis.ZP.rotationDegrees(tip));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F + yaw));
        graphics.flush();
        Lighting.setupForEntityInInventory();
        WheelItemRenderer.draw(part, model, paint == -1 ? part.factoryColor() : paint, -1, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** The whole of it, as big as there's room for between those two corners. */
    static void fit(GuiGraphics graphics, SpringDesign design, float x0, float y0, float x1, float y1, float yaw, float pitch) {
        PartMesh mesh = mesh(design, SpringShapes.SHOWN);
        float tall = mesh.max[1] - mesh.min[1];
        float wide = Math.max(mesh.max[0] - mesh.min[0], mesh.max[2] - mesh.min[2]);
        float scale = Math.min((y1 - y0) / (tall + 0.3F * wide), (x1 - x0) / (wide * 1.05F));
        float middle = (mesh.min[1] + mesh.max[1]) / 2.0F * Mth.cos(pitch * Mth.DEG_TO_RAD);
        draw(graphics, design, SpringShapes.SHOWN, (x0 + x1) / 2.0F, (y0 + y1) / 2.0F + middle * scale, scale, 0.0F, yaw, pitch, -1);
    }

    /** What color steel is, {@code heat} of the way from cold to as hot as it gets out of the forge. */
    static int glow(float heat) {
        if (heat < 0.2F) {
            return 0xFF000000 | 0x6B6F78;
        }
        return heat < 0.5F ? FastColor.ARGB32.lerp((heat - 0.2F) / 0.3F, 0xFF6B6F78, 0xFFB3260F) : heat < 0.8F ? FastColor.ARGB32.lerp((heat - 0.5F) / 0.3F, 0xFFB3260F, 0xFFFF7A1E)
                : FastColor.ARGB32.lerp(Math.min(1.0F, (heat - 0.8F) / 0.2F), 0xFFFF7A1E, 0xFFFFE08A);
    }

    private static final int[] TEMPERS = {0xFFB9BDC4, 0xFFE6D28A, 0xFFC98B3C, 0xFF8A4A9A, 0xFF2F62C8, 0xFF6FA6D8, 0xFF7D858E};

    /** And what color it goes as it's warmed through again: straw, brown, purple, blue, and then only gray. */
    static int temper(float warm) {
        float at = Mth.clamp(warm, 0.0F, 1.0F) * (TEMPERS.length - 1);
        int from = Math.min(TEMPERS.length - 2, (int) at);
        return FastColor.ARGB32.lerp(at - from, TEMPERS[from], TEMPERS[from + 1]);
    }
}
