package com.reiko.cars.client.seats;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.seats.SeatDesign;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.jetbrains.annotations.Nullable;

/** Draws a seat of somebody's own by itself. (In a car, it's drawn with the rest of that.) */
public final class SeatLook {
    private SeatLook() {
    }

    public static CustomPart part(SeatDesign design) {
        return CustomParts.get(SeatDesign.PART).with(design);
    }

    /** All of {@code mesh}, {@code tint}ed, in {@code cover} if it's been covered in something else since it was made. */
    static void draw(PartMesh mesh, @Nullable Upholstery cover, int tint, PoseStack.Pose pose, MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer to = buffers.getBuffer(RenderType.entityCutoutNoCull(Dressed.texture(mesh, cover)));
        for (int face = 0; face < mesh.faces; face++) {
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(pose, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(tint).setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(overlay).setLight(light).setNormal(pose, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
    }
}
