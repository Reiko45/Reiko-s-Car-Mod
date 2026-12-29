package com.reiko.cars.client.wiring;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.wiring.Board;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

/**
 * Draws small plain shapes on a switch panel or in a fuse box: the bits of them that move, light up or change color, which a baked shape
 * can't. Places are {@code u} across the board, {@code v} up from its top edge and {@code w} out from it, in pixels.
 */
final class Sketch {
    static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    static final RenderType SOLID = RenderType.entityCutoutNoCull(WHITE);

    private final Layout layout;
    private final Layout.Piece piece;
    private final Board board;
    private final PoseStack.Pose pose;
    private final VertexConsumer consumer;
    private final int light;

    Sketch(Layout layout, Layout.Piece piece, Board board, PoseStack.Pose pose, VertexConsumer consumer, int light) {
        this.layout = layout;
        this.piece = piece;
        this.board = board;
        this.pose = pose;
        this.consumer = consumer;
        this.light = light;
    }

    /** Where a point of the board is on the car, in the layout's pixels. */
    Vector3f at(float u, float v, float w) {
        float[] on = board.point(u, v, w);
        return new Vector3f(layout.point(piece, on[0], on[1], on[2]));
    }

    /** A box between two corners, square to the board. */
    void box(float u0, float v0, float w0, float u1, float v1, float w1, int color, boolean lit) {
        slab(new float[][] {{u0, v0, w0}, {u1, v0, w0}, {u1, v1, w0}, {u0, v1, w0}, {u0, v0, w1}, {u1, v0, w1}, {u1, v1, w1}, {u0, v1, w1}}, color, lit);
    }

    /** Anything with six sides: its four corners at the board, going round, and the four over them. */
    void slab(float[][] corners, int color, boolean lit) {
        Vector3f[] at = new Vector3f[8];
        for (int i = 0; i < 8; i++) {
            at[i] = at(corners[i][0], corners[i][1], corners[i][2]);
        }
        quad(at[4], at[5], at[6], at[7], color, lit);
        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4;
            quad(at[i], at[next], at[next + 4], at[i + 4], color, lit);
        }
    }

    /** A round button or cap, {@code r} across, from {@code w0} up to {@code w1}. */
    void round(float u, float v, float r, float w0, float w1, int color, boolean lit) {
        int sides = 10;
        Vector3f middle = at(u, v, w1);
        for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2 * i / sides;
            double b = Math.PI * 2 * (i + 1) / sides;
            float ua = u + r * (float) Math.cos(a);
            float va = v + r * (float) Math.sin(a);
            float ub = u + r * (float) Math.cos(b);
            float vb = v + r * (float) Math.sin(b);
            Vector3f topA = at(ua, va, w1);
            Vector3f topB = at(ub, vb, w1);
            quad(middle, topA, topB, topB, color, lit);
            quad(at(ua, va, w0), at(ub, vb, w0), topB, topA, shade(color, 0.78F), lit);
        }
    }

    /** A straight bit of wire or a lever, in the layout's pixels. */
    void rod(Vector3f from, Vector3f to, float r, int color, boolean lit) {
        Vector3f way = to.sub(from, new Vector3f());
        if (way.lengthSquared() < 1.0E-6F) {
            return;
        }
        way.normalize();
        Vector3f side = (Math.abs(way.y) < 0.9F ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).cross(way).normalize(r);
        Vector3f up = new Vector3f(way).cross(side).normalize(r);
        Vector3f[] round = {new Vector3f(side), new Vector3f(up), new Vector3f(side).negate(), new Vector3f(up).negate()};
        for (int i = 0; i < 4; i++) {
            Vector3f a = round[i];
            Vector3f b = round[(i + 1) % 4];
            quad(new Vector3f(from).add(a), new Vector3f(from).add(b), new Vector3f(to).add(b), new Vector3f(to).add(a), color, lit);
        }
    }

    void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, int color, boolean lit) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
        if (normal.lengthSquared() < 1.0E-9F) {
            return;
        }
        normal.normalize();
        if (lit) {
            normal.set(0.0F, 1.0F, 0.0F); // (what shines is as bright from every side)
        }
        for (Vector3f at : new Vector3f[] {a, b, c, d}) {
            consumer.addVertex(pose, at.x, at.y, at.z).setColor(0xFF000000 | color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lit ? LightTexture.FULL_BRIGHT : light).setNormal(pose, normal.x, normal.y, normal.z);
        }
    }

    static int shade(int color, float k) {
        return Math.min(255, (int) ((color >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((color >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((color & 255) * k));
    }

    static int mix(int from, int to, float t) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out |= Math.round((from >> shift & 255) + ((to >> shift & 255) - (from >> shift & 255)) * t) << shift;
        }
        return out;
    }
}
