package com.reiko.cars.client.dashboard;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.client.wheels.WheelItemRenderer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashMount;
import com.reiko.cars.dashboard.DashShapes;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Draws a dashboard of somebody's own by itself, with everything on it that moves. (In a car, it's drawn with the rest of that, and {@link InCar} does what moves.) */
final class DashModel {
    private static final Map<String, DashMount> MOUNTS = new LinkedHashMap<>(32, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, DashMount> oldest) {
            return size() > 40;
        }
    };

    private DashModel() {
    }

    static CustomPart part(DashDesign design) {
        return CustomParts.get(DashDesign.PART).with(design);
    }

    static DashMount mount(DashDesign design) {
        return MOUNTS.computeIfAbsent(design.code(), code -> DashMount.alone(design, DashShapes.MODEL));
    }

    /** All of it, in the pixels of its own model: its face looks along +z. */
    static void draw(DashDesign design, DashState state, int paint, int tint, PoseStack pose, MultiBufferSource buffers, DashPen.Lit lit, int light, int overlay) {
        WheelItemRenderer.draw(part(design), DashShapes.MODEL, paint, tint, pose, buffers, light, overlay);
        DashLook.draw(mount(design), state, pose, buffers, lit, light, true);
    }

    /**
     * Puts {@code pose}, that of a screen, where one can be drawn {@code scale} times as big as its own pixels: with the point ({@code x}, {@code y}) of the board it was
     * drawn on at ({@code cx}, {@code cy}), and turned about that.
     */
    static void place(PoseStack pose, float cx, float cy, float far, float scale, float x, float y, float yaw, float pitch, DashDesign design) {
        com.reiko.cars.dashboard.DashFace face = new com.reiko.cars.dashboard.DashFace(design, DashShapes.MODEL);
        pose.translate(cx, cy, far);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.translate(-face.modelX(x), -face.modelY(y), -4.0F);
    }

    /** How many pixels of its own model there are to a point of the board. */
    static float point(DashDesign design) {
        return new com.reiko.cars.dashboard.DashFace(design, DashShapes.MODEL).down;
    }

    /** Draws one on a screen, once {@code graphics} has been put where it goes. */
    static void onScreen(GuiGraphics graphics, DashDesign design, DashState state, int paint) {
        graphics.flush();
        Lighting.setupForEntityInInventory();
        draw(design, state, paint, -1, graphics.pose(), graphics.bufferSource(), DashPen.Lit.SCREEN, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
    }
}
