package com.reiko.cars.client.speaker;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxShapes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** Draws a speaker box of somebody's own by itself. (In a car, it's drawn with the rest of that.) */
public final class BoxLook {
    /** What comes out with the bass, by which leaf of a part it's on. */
    private static final int CONES = 2;

    private BoxLook() {
    }

    public static CustomPart part(BoxDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    public static PartMesh mesh(CustomPart part) {
        return PartMesh.of(part.shape(), BoxShapes.MODEL);
    }

    /** All of it, {@code tint}ed, with its cones {@code out} that many pixels: first what's solid, and over that what's to be seen through. */
    static void draw(PartMesh mesh, BoxDesign design, float out, int tint, PoseStack.Pose pose, MultiBufferSource buffers, int light, int overlay) {
        float[] way = out == 0.0F ? new float[3] : BoxShapes.face(design).out().clone();
        for (int i = 0; i < 3; i++) {
            way[i] *= out;
        }
        VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(Dressed.texture(mesh, null)));
        for (int face = 0; face < mesh.faces; face++) {
            if (mesh.tag(face) != BoxShapes.GLASS) {
                face(mesh, face, mesh.leaf(face) == CONES ? way : null, tint, solid, pose, mesh.bone(face) == PartMesh.GLOW ? LightTexture.FULL_BRIGHT : light, overlay);
            }
        }
        if (!design.wood().isClear() && !hasGlass(mesh)) {
            return;
        }
        VertexConsumer clear = buffers.getBuffer(RenderType.entityTranslucent(Dressed.texture(mesh, null)));
        for (int face = 0; face < mesh.faces; face++) {
            if (mesh.tag(face) == BoxShapes.GLASS) {
                face(mesh, face, null, tint, clear, pose, light, overlay);
            }
        }
    }

    private static boolean hasGlass(PartMesh mesh) {
        for (int face = 0; face < mesh.faces; face++) {
            if (mesh.tag(face) == BoxShapes.GLASS) {
                return true;
            }
        }
        return false;
    }

    private static void face(PartMesh mesh, int face, float[] by, int tint, VertexConsumer to, PoseStack.Pose pose, int light, int overlay) {
        for (int i = 0; i < 4; i++) {
            int at = face * 12 + i * 3;
            float x = mesh.corners[at] + (by == null ? 0.0F : by[0]);
            float y = mesh.corners[at + 1] + (by == null ? 0.0F : by[1]);
            float z = mesh.corners[at + 2] + (by == null ? 0.0F : by[2]);
            to.addVertex(pose, x, y, z).setColor(tint).setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                    .setOverlay(overlay).setLight(light).setNormal(pose, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
        }
    }
}
