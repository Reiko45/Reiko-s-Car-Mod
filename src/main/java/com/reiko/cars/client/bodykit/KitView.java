package com.reiko.cars.client.bodykit;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.KitShapes;
import com.reiko.cars.client.wheels.WheelItemRenderer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Draws a grille, a bumper or a spoiler on a screen: laid out flat, the way it's drawn on its board, or bent round a car. */
final class KitView {
    /** Where it's looked at from: whichever end of the car it's on, above that, or the left side of the car. */
    enum From {
        END, ABOVE, SIDE
    }

    private KitView() {
    }

    static CustomPart part(KitDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    static PartMesh mesh(KitDesign design, String model) {
        return PartMesh.of(part(design).shape(), model);
    }

    /** Whether it goes on the front of a car, and so looks the other way. */
    static boolean isAhead(KitDesign.What what) {
        return what == KitDesign.What.GRILLE || what == KitDesign.What.FRONT_BUMPER;
    }

    /**
     * Puts {@code pose}, that of a screen, where one can be drawn: with ({@code x}, {@code y}, {@code z}) of its own pixels at ({@code cx}, {@code cy}), {@code wide} of
     * the screen's pixels to each of its own across, and {@code high} up and down.
     */
    static void place(PoseStack pose, KitDesign.What what, From from, float cx, float cy, float far, float wide, float high, float x, float y, float z) {
        pose.translate(cx, cy, far);
        pose.scale(wide, -high, wide);
        if (from == From.ABOVE) {
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        } else if (from == From.SIDE) {
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        }
        if (isAhead(what) && from != From.SIDE) {
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        }
        pose.translate(-x, -y, -z);
    }

    /** Draws it, once {@code graphics} has been put where it goes. */
    static void draw(GuiGraphics graphics, KitDesign design, String model, int paint) {
        graphics.flush();
        Lighting.setupForEntityInInventory();
        WheelItemRenderer.draw(part(design), model, paint, -1, graphics.pose(), graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
    }

    /** Draws it about ({@code cx}, {@code cy}) as it is on a car, in a room {@code width} by {@code height}, turned about. */
    static void whole(GuiGraphics graphics, KitDesign design, int paint, float cx, float cy, float far, float width, float height, float yaw, float pitch) {
        String model = KitShapes.model(design.what);
        PartMesh mesh = mesh(design, model);
        float scale = Math.min(width / (mesh.max[0] - mesh.min[0]), height / (mesh.max[1] - mesh.min[1]));
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, far);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw + (isAhead(design.what) ? 180.0F : 0.0F)));
        pose.translate(-(mesh.min[0] + mesh.max[0]) / 2.0F, -(mesh.min[1] + mesh.max[1]) / 2.0F, -(mesh.min[2] + mesh.max[2]) / 2.0F);
        draw(graphics, design, model, paint);
        pose.popPose();
    }
}
