package com.reiko.cars.client.dashboard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.dashboard.DashFace.Plate;
import com.reiko.cars.dashboard.DashIcons;
import com.reiko.cars.dashboard.Room;
import java.util.List;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

/**
 * Draws the bits of a dashboard that move and light up: small plain shapes, on the {@link Plate} each thing on it has. Places are points right of its middle and up,
 * and pixels out from it. Colors have how solid they are in them, for what's drawn over the rest with light.
 */
final class DashPen {
    /** What it's drawn in: solid, and as light over what's there. */
    static final class Ink {
        private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
        static final RenderType SOLID = RenderType.entityCutoutNoCull(WHITE);
        static final RenderType GLOW = RenderType.entityTranslucentEmissive(WHITE);

        private Ink() {
        }
    }

    /** Which way what's lit has to face to be as bright as it gets: in the world, on a screen that's lit for showing entities, and in a slot. */
    enum Lit {
        WORLD(0.0F, 1.0F, 0.0F), SCREEN(0.0F, -0.93F, 0.37F), SLOT(-0.27F, -0.707F, 0.653F);

        private final float x;
        private final float y;
        private final float z;

        Lit(float x, float y, float z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private final PoseStack.Pose pose;
    private final VertexConsumer to;
    private final Lit lit;
    private final int light;
    private Plate plate;

    DashPen(PoseStack.Pose pose, VertexConsumer to, Lit lit, int light) {
        this.pose = pose;
        this.to = to;
        this.lit = lit;
        this.light = light;
    }

    DashPen on(Plate plate) {
        this.plate = plate;
        return this;
    }

    // ---- colors ----

    static int shade(int color, float k) {
        return color & 0xFF000000 | Math.min(255, (int) ((color >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((color >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((color & 255) * k));
    }

    static int mix(int from, int to, float t) {
        int out = 0;
        for (int shift = 24; shift >= 0; shift -= 8) {
            out |= Math.round((from >>> shift & 255) + ((to >>> shift & 255) - (from >>> shift & 255)) * t) << shift;
        }
        return out;
    }

    static int solid(int rgb) {
        return 0xFF000000 | rgb;
    }

    /** {@code rgb}, so much of it. */
    static int faint(int rgb, float much) {
        return Math.clamp(Math.round(much * 255.0F), 0, 255) << 24 | rgb & 0xFFFFFF;
    }

    // ---- corners ----

    private void corner(float u, float v, float w, int color, float nx, float ny, float nz, boolean shines) {
        Vector3f o = plate.middle();
        Vector3f x = plate.x();
        Vector3f y = plate.y();
        Vector3f z = plate.out();
        put(o.x + x.x * u + y.x * v + z.x * w, o.y + x.y * u + y.y * v + z.y * w, o.z + x.z * u + y.z * v + z.z * w, color, nx, ny, nz, shines);
    }

    /** A corner that's in the car's own pixels; {@code shines} if it gives off light of its own. */
    private void put(float px, float py, float pz, int color, float nx, float ny, float nz, boolean shines) {
        to.addVertex(pose, px, py, pz).setColor(color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(shines ? LightTexture.FULL_BRIGHT : light);
        if (shines) {
            to.setNormal(lit.x, lit.y, lit.z);
        } else {
            to.setNormal(pose, nx, ny, nz);
        }
    }

    /** Four corners on the plate, each {@code u, v, w}, going round; facing the way it does. */
    void quad(float[] at, int color, boolean shines) {
        Vector3f out = plate.out();
        for (int i = 0; i < 12; i += 3) {
            corner(at[i], at[i + 1], at[i + 2], color, out.x, out.y, out.z, shines);
        }
    }

    /** The same with a color for each corner. */
    void quad(float[] at, int[] colors) {
        Vector3f out = plate.out();
        for (int i = 0; i < 4; i++) {
            corner(at[i * 3], at[i * 3 + 1], at[i * 3 + 2], colors[i], out.x, out.y, out.z, true);
        }
    }

    /** And facing whichever way it does itself, away from the plate's middle axis {@code (u, v)}. */
    private void side(float[] at, float u, float v, int color, boolean shines) {
        Vector3f a = plate.at(at[0], at[1], at[2]);
        Vector3f b = plate.at(at[3], at[4], at[5]);
        Vector3f c = plate.at(at[6], at[7], at[8]);
        Vector3f d = plate.at(at[9], at[10], at[11]);
        Vector3f way = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
        if (way.lengthSquared() < 1.0E-10F) {
            return;
        }
        way.normalize();
        if (way.dot(new Vector3f(a).add(c).mul(0.5F).sub(plate.at(u, v, 0.0F))) < 0.0F) {
            way.negate();
        }
        for (Vector3f each : new Vector3f[] {a, b, c, d}) {
            put(each.x, each.y, each.z, color, way.x, way.y, way.z, shines);
        }
    }

    /** Four places that aren't on any plate, the first two of one color and the others of another. */
    void free(Vector3f a, Vector3f b, Vector3f c, Vector3f d, int from, int to, boolean shines) {
        Vector3f way = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
        if (way.lengthSquared() < 1.0E-12F) {
            return;
        }
        way.normalize();
        put(a.x, a.y, a.z, from, way.x, way.y, way.z, shines);
        put(b.x, b.y, b.z, from, way.x, way.y, way.z, shines);
        put(c.x, c.y, c.z, to, way.x, way.y, way.z, shines);
        put(d.x, d.y, d.z, to, way.x, way.y, way.z, shines);
    }

    // ---- shapes ----

    void rect(float u0, float v0, float u1, float v1, float w, int color, boolean shines) {
        quad(new float[] {u0, v0, w, u1, v0, w, u1, v1, w, u0, v1, w}, color, shines);
    }

    void rect(Room room, float w, int color, boolean shines) {
        rect(room.u0(), room.v0(), room.u1(), room.v1(), w, color, shines);
    }

    /** Six-sided: its foot's corners going round, and those of its top. */
    void slab(float[] foot, float[] top, int color, boolean shines) {
        float u = 0.0F;
        float v = 0.0F;
        for (int i = 0; i < 12; i += 3) {
            u += foot[i] / 4.0F;
            v += foot[i + 1] / 4.0F;
        }
        side(top, u, v, color, shines);
        int dark = shade(color, 0.8F);
        for (int i = 0; i < 4; i++) {
            int a = i * 3;
            int b = (i + 1) % 4 * 3;
            side(new float[] {foot[a], foot[a + 1], foot[a + 2], foot[b], foot[b + 1], foot[b + 2], top[b], top[b + 1], top[b + 2], top[a], top[a + 1], top[a + 2]}, u, v, dark, shines);
        }
    }

    /** Square to the plate, from {@code w0} off it to {@code w1}; as far as {@code low} at its foot and {@code high} at its head, for one that tips. */
    void box(float u0, float v0, float u1, float v1, float w0, float low, float high, int color, boolean shines) {
        slab(new float[] {u0, v0, w0, u1, v0, w0, u1, v1, w0, u0, v1, w0}, new float[] {u0, v0, low, u1, v0, low, u1, v1, high, u0, v1, high}, color, shines);
    }

    void box(Room room, float w0, float w1, int color, boolean shines) {
        box(room.u0(), room.v0(), room.u1(), room.v1(), w0, w1, w1, color, shines);
    }

    /** Round, and flat. */
    void disc(float u, float v, float r, float w, int color, boolean shines) {
        int sides = r > 4.0F ? 20 : 12;
        for (int i = 0; i < sides; i += 2) {
            float[] at = new float[12];
            at[0] = u;
            at[1] = v;
            at[2] = w;
            for (int j = 0; j < 3; j++) {
                double way = Math.PI * 2.0 * (i + j) / sides;
                at[3 + j * 3] = u + r * (float) Math.cos(way);
                at[4 + j * 3] = v + r * (float) Math.sin(way);
                at[5 + j * 3] = w;
            }
            quad(at, color, shines);
        }
    }

    /** Round, and standing up from {@code w0} to {@code w1}, where it's {@code top} across. */
    void puck(float u, float v, float r, float top, float w0, float w1, int color, boolean shines) {
        int sides = r > 4.0F ? 20 : 12;
        int dark = shade(color, 0.75F);
        for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2.0 * i / sides;
            double b = Math.PI * 2.0 * (i + 1) / sides;
            float ca = (float) Math.cos(a);
            float sa = (float) Math.sin(a);
            float cb = (float) Math.cos(b);
            float sb = (float) Math.sin(b);
            side(new float[] {u + r * ca, v + r * sa, w0, u + r * cb, v + r * sb, w0, u + top * cb, v + top * sb, w1, u + top * ca, v + top * sa, w1}, u, v, dark, shines);
        }
        disc(u, v, top, w1, color, shines);
    }

    /** Part of a ring, from {@code from} degrees round from the right to {@code to}, that may be another color at its outside. */
    void arc(float u, float v, float r0, float r1, float from, float to, float w, int inside, int outside, boolean shines) {
        int steps = Math.max(1, (int) Math.ceil(Math.abs(to - from) / 9.0F));
        for (int i = 0; i < steps; i++) {
            double a = Math.toRadians(from + (to - from) * i / steps);
            double b = Math.toRadians(from + (to - from) * (i + 1) / steps);
            float ca = (float) Math.cos(a);
            float sa = (float) Math.sin(a);
            float cb = (float) Math.cos(b);
            float sb = (float) Math.sin(b);
            float[] at = {u + r0 * ca, v + r0 * sa, w, u + r0 * cb, v + r0 * sb, w, u + r1 * cb, v + r1 * sb, w, u + r1 * ca, v + r1 * sa, w};
            if (inside == outside) {
                quad(at, inside, shines);
            } else {
                quad(at, new int[] {inside, inside, outside, outside});
            }
        }
    }

    /** A hand that points {@code degrees} round from the right: from {@code back} behind the point it turns about to {@code out} from it, and so wide there and there. */
    void hand(float u, float v, double degrees, float back, float out, float wide, float tip, float w, int color, boolean shines) {
        float c = (float) Math.cos(Math.toRadians(degrees));
        float s = (float) Math.sin(Math.toRadians(degrees));
        quad(new float[] {u + c * back - s * -wide, v + s * back + c * -wide, w, u + c * out - s * -tip, v + s * out + c * -tip, w, u + c * out - s * tip, v + s * out + c * tip, w,
                u + c * back - s * wide, v + s * back + c * wide, w}, color, shines);
    }

    /** What's drawn with boxes, with its top left corner at ({@code u}, {@code v}) and squares {@code size} big. */
    void drawn(List<DashIcons.Box> boxes, float u, float v, float size, float w, int color, boolean shines) {
        for (DashIcons.Box each : boxes) {
            rect(u + each.x0() * size, v - each.y1() * size, u + each.x1() * size, v - each.y0() * size, w, color, shines);
        }
    }

    /** The picture called {@code name}, filling {@code room}. */
    void icon(String name, Room room, float w, int color, boolean shines) {
        drawn(DashIcons.boxes(name), room.u0(), room.v1(), room.wide() / DashIcons.SIZE, w, color, shines);
    }

    /** A straight bar between two places, {@code r} pixels to each side. */
    void rod(float[] from, float[] to, float r, int color, boolean shines) {
        Vector3f a = plate.at(from[0], from[1], from[2]);
        Vector3f b = plate.at(to[0], to[1], to[2]);
        Vector3f way = new Vector3f(b).sub(a);
        if (way.lengthSquared() < 1.0E-8F) {
            return;
        }
        way.normalize();
        Vector3f x = new Vector3f(plate.x()).cross(way);
        if (x.lengthSquared() < 1.0E-8F) {
            x.set(plate.y());
        }
        x.normalize(r);
        Vector3f y = new Vector3f(way).cross(x).normalize(r);
        for (int i = 0; i < 6; i++) {
            double p = Math.PI * 2.0 * i / 6.0;
            double q = Math.PI * 2.0 * (i + 1) / 6.0;
            Vector3f one = new Vector3f(x).mul((float) Math.cos(p)).add(new Vector3f(y).mul((float) Math.sin(p)));
            Vector3f two = new Vector3f(x).mul((float) Math.cos(q)).add(new Vector3f(y).mul((float) Math.sin(q)));
            Vector3f out = new Vector3f(one).add(two).normalize();
            put(a.x + one.x, a.y + one.y, a.z + one.z, color, out.x, out.y, out.z, shines);
            put(a.x + two.x, a.y + two.y, a.z + two.z, color, out.x, out.y, out.z, shines);
            put(b.x + two.x, b.y + two.y, b.z + two.z, color, out.x, out.y, out.z, shines);
            put(b.x + one.x, b.y + one.y, b.z + one.z, color, out.x, out.y, out.z, shines);
        }
    }

    /** Light spilling out from round {@code room}, as far as {@code far}, on whatever's behind it. */
    void halo(Room room, float far, float w, int rgb, float much) {
        int in = faint(rgb, much);
        int out = faint(rgb, 0.0F);
        float u0 = room.u0();
        float v0 = room.v0();
        float u1 = room.u1();
        float v1 = room.v1();
        quad(new float[] {u0, v1, w, u1, v1, w, u1 + far, v1 + far, w, u0 - far, v1 + far, w}, new int[] {in, in, out, out});
        quad(new float[] {u0, v0, w, u1, v0, w, u1 + far, v0 - far, w, u0 - far, v0 - far, w}, new int[] {in, in, out, out});
        quad(new float[] {u0, v0, w, u0, v1, w, u0 - far, v1 + far, w, u0 - far, v0 - far, w}, new int[] {in, in, out, out});
        quad(new float[] {u1, v0, w, u1, v1, w, u1 + far, v1 + far, w, u1 + far, v0 - far, w}, new int[] {in, in, out, out});
    }
}
