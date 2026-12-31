package com.reiko.cars.client.key;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Draws small plain shapes in space, for keys and what hangs on them: x to the right, y up and z toward whoever's looking, in points. */
final class KeyPen {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    static final RenderType SOLID = RenderType.entityCutoutNoCull(WHITE);

    private final PoseStack.Pose pose;
    private final VertexConsumer to;
    private final int light;
    private final int overlay;

    KeyPen(PoseStack pose, MultiBufferSource buffers, RenderType type, int light, int overlay) {
        this.pose = pose.last();
        this.to = buffers.getBuffer(type);
        this.light = light;
        this.overlay = overlay;
    }

    static int solid(int rgb) {
        return 0xFF000000 | rgb;
    }

    static int shade(int color, float k) {
        return com.reiko.cars.glass.ShapeMaker.shade(color, k);
    }

    void corner(float x, float y, float z, float u, float v, int color, float nx, float ny, float nz) {
        to.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
    }

    /** Four corners, x, y and z each, that go round it to the left as you look at it. */
    void quad(int color, float... at) {
        float ax = at[3] - at[0];
        float ay = at[4] - at[1];
        float az = at[5] - at[2];
        float bx = at[9] - at[0];
        float by = at[10] - at[1];
        float bz = at[11] - at[2];
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        float long_ = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (long_ < 1.0E-6F) {
            // (Two of them in the one place: by the other two, then.)
            bx = at[6] - at[0];
            by = at[7] - at[1];
            bz = at[8] - at[2];
            nx = ay * bz - az * by;
            ny = az * bx - ax * bz;
            nz = ax * by - ay * bx;
            long_ = Math.max(1.0E-6F, (float) Math.sqrt(nx * nx + ny * ny + nz * nz));
        }
        for (int i = 0; i < 12; i += 3) {
            corner(at[i], at[i + 1], at[i + 2], 0.5F, 0.5F, color, nx / long_, ny / long_, nz / long_);
        }
    }

    void box(float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        quad(color, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(color, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        quad(color, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
        quad(color, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(color, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        quad(color, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
    }

    /** A shape that's all in sight of ({@code cx}, {@code cy}), {@code line} (x and y each, going round to the left) all round it, from {@code z0} to {@code z1}. */
    void slab(float cx, float cy, float[] line, float z0, float z1, int face, int side) {
        int n = line.length / 2;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float ax = line[i * 2];
            float ay = line[i * 2 + 1];
            float bx = line[j * 2];
            float by = line[j * 2 + 1];
            quad(face, cx, cy, z1, ax, ay, z1, bx, by, z1, cx, cy, z1);
            quad(face, cx, cy, z0, bx, by, z0, ax, ay, z0, cx, cy, z0);
            quad(side, ax, ay, z0, bx, by, z0, bx, by, z1, ax, ay, z1);
        }
    }

    /** One with this many sides, {@code r} round, standing on its edge. */
    void disc(float cx, float cy, float r, float z0, float z1, int sides, int face, int side) {
        float[] line = new float[sides * 2];
        for (int i = 0; i < sides; i++) {
            double way = Math.PI * 2.0 * i / sides;
            line[i * 2] = cx + r * (float) Math.cos(way);
            line[i * 2 + 1] = cy + r * (float) Math.sin(way);
        }
        slab(cx, cy, line, z0, z1, face, side);
    }

    /** Wire bent round: {@code r} to the middle of it. */
    void ring(float cx, float cy, float r, float wire, int color) {
        int sides = 20;
        float in = r - wire;
        float out = r + wire;
        for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2.0 * i / sides;
            double b = Math.PI * 2.0 * (i + 1) / sides;
            float ac = (float) Math.cos(a);
            float as = (float) Math.sin(a);
            float bc = (float) Math.cos(b);
            float bs = (float) Math.sin(b);
            // Four-sided, on its corner: so it catches the light like something round.
            float[][] round = {{r, wire}, {out, 0.0F}, {r, -wire}, {in, 0.0F}};
            for (int k = 0; k < 4; k++) {
                float[] p = round[k];
                float[] q = round[(k + 1) % 4];
                quad(color, cx + p[0] * ac, cy + p[0] * as, p[1], cx + q[0] * ac, cy + q[0] * as, q[1], cx + q[0] * bc, cy + q[0] * bs, q[1], cx + p[0] * bc, cy + p[0] * bs, p[1]);
            }
        }
    }

    /** Something round, or nearly; {@code rough} is how uneven its color is. */
    void ball(float cx, float cy, float cz, float rx, float ry, float rz, int color, float rough) {
        int up = 7;
        int round = 10;
        for (int i = 0; i < up; i++) {
            double a = Math.PI * i / up - Math.PI / 2.0;
            double b = Math.PI * (i + 1) / up - Math.PI / 2.0;
            for (int j = 0; j < round; j++) {
                double c = Math.PI * 2.0 * j / round;
                double d = Math.PI * 2.0 * (j + 1) / round;
                int each = rough == 0.0F ? color : shade(color, 1.0F - rough + 2.0F * rough * com.reiko.cars.glass.ShapeMaker.hash(i, j, 7));
                lump(cx, cy, cz, rx, ry, rz, each, a, c);
                lump(cx, cy, cz, rx, ry, rz, each, a, d);
                lump(cx, cy, cz, rx, ry, rz, each, b, d);
                lump(cx, cy, cz, rx, ry, rz, each, b, c);
            }
        }
    }

    private void lump(float cx, float cy, float cz, float rx, float ry, float rz, int color, double up, double round) {
        float x = (float) (Math.cos(up) * Math.sin(round));
        float y = (float) Math.sin(up);
        float z = (float) (Math.cos(up) * Math.cos(round));
        corner(cx + x * rx, cy + y * ry, cz + z * rz, 0.5F, 0.5F, color, x, y, z);
    }

    /** Turned on a lathe about a line straight up through ({@code cx}, 0, 0): how far out, and how high, each step of it is, from the top. */
    void turned(float cx, int color, float... steps) {
        int round = 12;
        for (int i = 0; i + 3 < steps.length; i += 2) {
            for (int j = 0; j < round; j++) {
                float c = (float) Math.cos(Math.PI * 2.0 * j / round);
                float s = (float) Math.sin(Math.PI * 2.0 * j / round);
                float c2 = (float) Math.cos(Math.PI * 2.0 * (j + 1) / round);
                float s2 = (float) Math.sin(Math.PI * 2.0 * (j + 1) / round);
                quad(color, cx + steps[i + 2] * s, steps[i + 3], steps[i + 2] * c, cx + steps[i + 2] * s2, steps[i + 3], steps[i + 2] * c2, cx + steps[i] * s2, steps[i + 1], steps[i] * c2,
                        cx + steps[i] * s, steps[i + 1], steps[i] * c);
            }
        }
    }
}
