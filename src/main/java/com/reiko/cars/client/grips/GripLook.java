package com.reiko.cars.client.grips;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.badge.Stamps;
import com.reiko.cars.client.interior.Dressed;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripPaint;
import com.reiko.cars.grips.GripShapes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** Draws a steering wheel or a gear lever of somebody's own by itself. (In a car, it's drawn with the rest of that.) */
public final class GripLook {
    private static Stamps stamps;

    private GripLook() {
    }

    /** Lets what they look like go by the Badge Designer's emblems, whose pictures only the client has. */
    public static void setup() {
        GripPaint.emblems = which -> {
            if (stamps == null) {
                stamps = Stamps.read();
            }
            return which < stamps.emblems.size() ? stamps.emblems.get(which) : null;
        };
    }

    public static CustomPart part(GripDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    /** What it looks like by itself: a wheel facing you, without its column. */
    public static PartMesh mesh(CustomPart part) {
        return PartMesh.of(part.shape(), part.design() instanceof GripDesign design && design.isWheel() ? GripShapes.BARE : GripShapes.CAR);
    }

    /** All of it, {@code tint}ed. */
    static void draw(PartMesh mesh, int tint, PoseStack.Pose pose, MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer to = buffers.getBuffer(RenderType.entityCutoutNoCull(Dressed.texture(mesh, null)));
        for (int face = 0; face < mesh.faces; face++) {
            for (int i = 0; i < 4; i++) {
                int at = face * 12 + i * 3;
                to.addVertex(pose, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]).setColor(tint).setUv(mesh.uvs[face * 8 + i * 2] / mesh.sheetWidth, mesh.uvs[face * 8 + i * 2 + 1] / mesh.sheetHeight)
                        .setOverlay(overlay).setLight(light).setNormal(pose, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
        }
    }
}
