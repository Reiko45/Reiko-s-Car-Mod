package com.reiko.cars.client.cage;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.client.plating.PlateSkins;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.interior.Upholstery;
import java.util.BitSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;

/** Draws a roll cage of somebody's own by itself. (In a car, it's drawn with the rest of that.) */
public final class CageLook {
    private CageLook() {
    }

    public static CustomPart part(CageDesign design) {
        return CustomParts.get(CageDesign.PART).with(design);
    }

    /** All of {@code mesh}, {@code tint}ed, with its bars painted {@code paint}; its pads in {@code cover} if they've been covered again since; and plated if {@code fitted}, unless it's null, has been. */
    static void draw(PartMesh mesh, int paint, int tint, @Nullable Upholstery cover, @Nullable Fitted fitted, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BitSet done = fitted == null ? new BitSet() : PlateSkins.draw(mesh, fitted, pose, buffers, light, overlay);
        VertexConsumer to = buffers.getBuffer(RenderType.entityCutoutNoCull(Dressed.texture(mesh, cover)));
        PoseStack.Pose last = pose.last();
        int painted = FastColor.ARGB32.multiply(0xFF000000 | paint, tint);
        for (int face = done.nextClearBit(0); face < mesh.faces; face = done.nextClearBit(face + 1)) {
            int color = mesh.bone(face) == PartMesh.BODY ? painted : tint;
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(last, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(color).setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(overlay).setLight(light).setNormal(last, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
    }
}
