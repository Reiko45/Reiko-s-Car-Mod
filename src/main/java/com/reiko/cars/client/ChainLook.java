package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.climate.Chains;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Chains on a car's tires: one round each side of the tire, and between them lengths across the tread, a link flat and a link on edge by
 * turns. They're made to whatever size the tire is, and go round with it.
 */
final class ChainLook {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    private static final int NEW = 0xFFC2C7CF;
    private static final int WORN = 0xFF8E7A68;

    private ChainLook() {
    }

    static void draw(CarEntity car, CarModel model, PoseStack poseStack, MultiBufferSource buffers, int light) {
        int packed = car.chains();
        if (packed == 0) {
            return;
        }
        model.atHubs(poseStack, false, (wheel, side) -> {
            int left = Chains.left(packed, wheel < 2);
            float[] tire = left == 0 ? null : model.tire(wheel);
            if (tire != null && tire[0] > 0.05F) {
                float worn = 1.0F - left / (float) Chains.NEW;
                wrap(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE)), tire, mix(NEW, WORN, worn * worn), light);
            }
        });
    }

    private static void wrap(PoseStack.Pose pose, VertexConsumer buffer, float[] tire, int color, int light) {
        float radius = tire[0] + 0.006F;
        float in = tire[1] - 0.008F;
        float out = tire[2] + 0.008F;
        float thick = Mth.clamp(radius * 0.035F, 0.010F, 0.022F);
        int dark = mix(color, 0xFF000000, 0.32F);
        // The ones round the sides, part of the way down the wall.
        int links = radius > 0.55F ? 40 : 28;
        float at = radius * 0.80F;
        for (int i = 0; i < links; i++) {
            float a = Mth.TWO_PI * i / links;
            float half = Mth.PI / links * at * 1.15F;
            boolean flat = i % 2 == 0;
            for (float x : new float[] {in, out}) {
                box(pose, buffer, a, at, x, 0.0F, half, flat ? thick * 1.1F : thick * 0.5F, flat ? thick * 0.4F : thick, flat ? color : dark, light);
            }
        }
        // And across, a little zigzag of them.
        int across = radius > 0.55F ? 12 : 8;
        float wide = out - in;
        int each = Math.max(4, Math.round(wide / (thick * 3.6F)));
        for (int i = 0; i < across; i++) {
            float a = Mth.TWO_PI * (i + 0.5F) / across;
            float lean = Mth.TWO_PI / across * 0.16F * (i % 2 == 0 ? 1.0F : -1.0F);
            for (int k = 0; k < each; k++) {
                float t = (k + 0.5F) / each;
                boolean flat = k % 2 == 0;
                along(pose, buffer, a + lean * (t - 0.5F) * 2.0F, radius, in + wide * t, wide / each * 0.62F, flat ? thick * 1.1F : thick * 0.5F, flat ? thick * 0.4F : thick,
                        flat ? color : dark, light);
            }
            // Down each wall to the ones round the side.
            for (float x : new float[] {in, out}) {
                box(pose, buffer, a, (radius + at) / 2.0F, x, (radius - at) / 2.0F, thick * 0.7F, 0.0F, thick * 0.5F, dark, light);
            }
        }
    }

    /** A link lying along the tread, across the car: {@code half} its length, {@code round} half its width the way the wheel goes, {@code high} out from the tread. */
    private static void along(PoseStack.Pose pose, VertexConsumer buffer, float angle, float radius, float x, float half, float round, float high, int color, int light) {
        put(pose, buffer, angle, radius, x - half, x + half, -round, round, -high * 0.3F, high * 1.7F, color, light);
    }

    /** One on the wall of a tire: {@code tall} half its height out from the axle (or its own {@code wide}, if that's more), {@code half} its length round it. */
    private static void box(PoseStack.Pose pose, VertexConsumer buffer, float angle, float radius, float x, float tall, float half, float wide, float deep, int color, int light) {
        float up = Math.max(tall, wide);
        put(pose, buffer, angle, radius, x - deep, x + deep, -half, half, -up, up, color, light);
    }

    /** A box {@code radius} out from the axle at {@code angle}: along the axle, round the wheel, and outward. */
    private static void put(PoseStack.Pose pose, VertexConsumer buffer, float angle, float radius, float x0, float x1, float r0, float r1, float o0, float o1, int color, int light) {
        float sin = Mth.sin(angle);
        float cos = Mth.cos(angle);
        float[][] c = new float[8][];
        for (int i = 0; i < 8; i++) {
            float x = (i & 1) == 0 ? x0 : x1;
            float r = (i & 2) == 0 ? r0 : r1;
            float o = radius + ((i & 4) == 0 ? o0 : o1);
            c[i] = new float[] {x, cos * o - sin * r, sin * o + cos * r};
        }
        face(pose, buffer, c, 4, 5, 7, 6, 0.0F, cos, sin, color, light);
        face(pose, buffer, c, 0, 4, 6, 2, -1.0F, 0.0F, 0.0F, color, light);
        face(pose, buffer, c, 1, 3, 7, 5, 1.0F, 0.0F, 0.0F, color, light);
        face(pose, buffer, c, 0, 1, 5, 4, 0.0F, sin, -cos, color, light);
        face(pose, buffer, c, 2, 6, 7, 3, 0.0F, -sin, cos, color, light);
    }

    private static void face(PoseStack.Pose pose, VertexConsumer buffer, float[][] c, int a, int b, int d, int e, float nx, float ny, float nz, int color, int light) {
        for (int i : new int[] {a, b, d, e}) {
            buffer.addVertex(pose, c[i][0], c[i][1], c[i][2]).setColor(color).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    private static int mix(int from, int to, float share) {
        return net.minecraft.util.FastColor.ARGB32.lerp(share, from, to);
    }
}
