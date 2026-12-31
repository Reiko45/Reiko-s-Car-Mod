package com.reiko.cars.client.mufflers;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.mufflers.MufflerShapes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/** A muffler on a Muffler Bench's screen from the outside, turned any way round. */
final class MufflerView {
    private static final float DEEP = 150.0F;
    /** How much of the depth there is that's kept: enough to say what's in front of what. */
    private static final float FLAT = 0.2F;

    private float yaw = 62.0F;
    private float pitch = 16.0F;
    private float zoom = 1.0F;

    void look(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
        zoom = 1.0F;
    }

    void turn(float byYaw, float byPitch) {
        yaw += byYaw;
        pitch = Mth.clamp(pitch + byPitch, -90.0F, 90.0F);
    }

    void zoom(float by) {
        zoom = Mth.clamp(zoom * by, 0.6F, 3.0F);
    }

    /** Draws {@code muffler} in that much of the screen, as it'd come off the bench. */
    void draw(GuiGraphics graphics, CustomPart muffler, float x0, float y0, float x1, float y1) {
        PartMesh mesh = PartMesh.of(muffler.shape(), MufflerShapes.BACK);
        // (The same scale for all of them, so that a big one looks big.)
        float scale = Math.min((x1 - x0) / 8.6F, (y1 - y0) / 5.4F) * zoom;
        PoseStack turned = new PoseStack();
        turned.last().pose().set(graphics.pose().last().pose()).translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, DEEP).scale(1.0F, 1.0F, FLAT);
        PoseStack way = new PoseStack();
        way.scale(scale, scale, -scale);
        way.mulPose(Axis.ZP.rotation((float) Math.PI));
        way.mulPose(Axis.XP.rotationDegrees(-pitch));
        way.mulPose(Axis.YP.rotationDegrees(-yaw));
        turned.last().pose().mul(way.last().pose());
        turned.last().normal().set(way.last().normal());
        PoseStack.Pose last = turned.last();
        graphics.flush();
        Lighting.setupForEntityInInventory();
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(Dressed.texture(mesh, null)));
        int painted = FastColor.ARGB32.opaque(muffler.factoryColor());
        for (int face = 0; face < mesh.faces; face++) {
            int color = mesh.bone(face) == PartMesh.BODY ? painted : -1;
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(color)
                        .setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
        graphics.flush();
        Lighting.setupFor3DItems();
    }
}
