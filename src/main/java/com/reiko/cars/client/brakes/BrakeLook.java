package com.reiko.cars.client.brakes;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.brakes.BrakeShapes;
import com.reiko.cars.brakes.Disc;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.client.wheels.WheelItemRenderer;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;

/** Draws a brake of somebody's own by itself, as cold or as hot as it's wanted. (On a car, it's drawn with the rest of that.) */
final class BrakeLook {
    private BrakeLook() {
    }

    static CustomPart part(BrakeDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    /** Draws one on a screen about (cx, cy), about {@code radius} big, turned {@code yaw} from looking straight at its outside and tipped by {@code pitch}, with its disc at {@code heat} degrees. */
    static void draw(GuiGraphics graphics, BrakeDesign design, float cx, float cy, float radius, float yaw, float pitch, float heat) {
        CustomPart part = part(design);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 120.0F);
        float scale = radius * 1.72F / (WheelItemRenderer.ACROSS / 2.0F);
        pose.scale(scale, scale, -scale);
        pose.mulPose(Axis.ZP.rotation((float) Math.PI));
        pose.mulPose(Axis.XP.rotationDegrees(-pitch));
        pose.mulPose(Axis.YP.rotationDegrees(-90.0F - yaw));
        Lighting.setupForEntityInInventory();
        WheelItemRenderer.draw(part, part.factoryColor(), -1, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        if (heat > Disc.GLOWS) {
            glow(PartMesh.of(part.shape(), WheelItemRenderer.MODEL), heat, pose, graphics.bufferSource());
        }
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    private static void glow(PartMesh mesh, float heat, PoseStack pose, MultiBufferSource buffers) {
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucentEmissive(Dressed.texture(mesh, null)));
        PoseStack.Pose last = pose.last();
        float bright = Math.min(1.0F, 0.25F + Disc.glow(heat));
        int color = Disc.color(heat);
        for (int face = 0; face < mesh.faces; face++) {
            int tag = mesh.tag(face);
            if (tag == 0) {
                continue;
            }
            int shines = FastColor.ARGB32.color(Math.round(240.0F * bright * BrakeShapes.shines(tag)), color);
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                consumer.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(shines)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, (mesh.uvs[face * 8 + i * 2 + 1] + BrakeShapes.hotter(tag)) / mesh.sheetHeight)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
    }
}
