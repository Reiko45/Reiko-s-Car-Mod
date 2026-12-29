package com.reiko.cars.client.stripe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.client.stripe.StripeMap.Tri;
import com.reiko.cars.client.wrap.WrapMap.Group;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.stripe.Line;
import com.reiko.cars.wrap.View;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Lines painted on one shape of car, as ribbons that lie on its bodywork: each stretch of a line is laid over every triangle under it, and cut
 * off at that one's edges. They come to a point at both ends, as a long soft brush leaves them.
 */
final class StripeMesh {
    /** How far under or over where it was painted a line can still go on something, in pixels: other parts, or the same on another car. */
    private static final float DEEP = 3.2F;
    /** How long its pointed ends are, for how wide it is, and at most how much of it all. */
    private static final float POINTED = 7.0F;
    private static final float MOST_POINTED = 0.4F;

    /** Everything on one group: four corners a face, eight numbers a corner, as they're drawn; and which line each face is of. */
    private static final class Part {
        float[] vertices = new float[256];
        int[] lines = new int[8];
        int faces;

        void add(float[] from, int a, int b, int c, int d, int line) {
            if (faces * 32 + 32 > vertices.length) {
                vertices = Arrays.copyOf(vertices, vertices.length * 2);
                lines = Arrays.copyOf(lines, lines.length * 2);
            }
            int to = faces * 32;
            for (int corner : new int[] {a, b, c, d}) {
                System.arraycopy(from, corner * 8, vertices, to, 8);
                to += 8;
            }
            lines[faces++] = line;
        }
    }

    private final List<Line> lines;
    /** No line's laid narrower than this, in pixels: from further off it would break up into dashes. It's drawn paler instead. */
    private final float narrowest;
    private final Map<Group, Part> parts = new HashMap<>();
    // For cutting one stretch to one triangle: corners in turn, each along and up as seen from its side; and then as they're drawn.
    private float[] cut = new float[32];
    private float[] spare = new float[32];
    private final float[] corners = new float[16 * 8];

    StripeMesh(StripeMap map, List<Line> lines) {
        this(map, lines, 0.0F);
    }

    StripeMesh(StripeMap map, List<Line> lines, float narrowest) {
        this.lines = lines;
        this.narrowest = narrowest;
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            lay(map, line, i, false);
            if (line.mirrored) {
                lay(map, line, i, true);
            }
        }
    }

    Iterable<Group> groups() {
        return parts.keySet();
    }

    int faces() {
        return parts.values().stream().mapToInt(part -> part.faces).sum();
    }

    private void lay(StripeMap map, Line line, int number, boolean mirror) {
        View view = mirror ? line.view.other() : line.view;
        int count = line.count();
        float[] at = new float[count * 3];
        for (int i = 0; i < count; i++) {
            at[i * 3] = mirror ? -line.at(i, 0) : line.at(i, 0);
            at[i * 3 + 1] = line.at(i, 1);
            at[i * 3 + 2] = line.at(i, 2);
        }
        float half = Math.max(narrowest, line.width / (float) Line.FINE) / 2.0F;
        float length = line.length();
        if (count == 1 || length < half) {
            dot(map, view, at, half * 1.7F, number);
            return;
        }
        // How wide it is at each place, and which way it's going there (as seen from its side).
        float[] wide = new float[count];
        float[] ways = new float[count * 2];
        float pointed = Math.min(half * 2.0F * POINTED, length * MOST_POINTED);
        float gone = 0.0F;
        for (int i = 0; i < count; i++) {
            gone += i == 0 ? 0.0F : line.apart(i - 1, i);
            wide[i] = half * taper(Math.min(gone, length - gone) / pointed, half);
            int a = Math.max(0, i - 1) * 3;
            int b = Math.min(count - 1, i + 1) * 3;
            float du = StripeMap.u(view, at, b) - StripeMap.u(view, at, a);
            float dv = StripeMap.v(view, at, b) - StripeMap.v(view, at, a);
            float way = Mth.sqrt(du * du + dv * dv);
            ways[i * 2] = way < 1.0E-5F ? 0.0F : du / way;
            ways[i * 2 + 1] = way < 1.0E-5F ? 0.0F : dv / way;
        }
        gone = 0.0F;
        for (int i = 0; i + 1 < count; i++) {
            float stretch = line.apart(i, i + 1);
            // (Long ones in bits, near its ends, for them to come to a point.)
            boolean end = gone < pointed || gone + stretch > length - pointed;
            int bits = end ? Math.clamp(Mth.ceil(stretch / 0.5F), 1, 16) : 1;
            float[] p = new float[6];
            for (int bit = 0; bit < bits; bit++) {
                float t0 = bit / (float) bits;
                float t1 = (bit + 1) / (float) bits;
                for (int k = 0; k < 3; k++) {
                    p[k] = Mth.lerp(t0, at[i * 3 + k], at[i * 3 + 3 + k]);
                    p[3 + k] = Mth.lerp(t1, at[i * 3 + k], at[i * 3 + 3 + k]);
                }
                float du = StripeMap.u(view, p, 3) - StripeMap.u(view, p, 0);
                float dv = StripeMap.v(view, p, 3) - StripeMap.v(view, p, 0);
                float way = Mth.sqrt(du * du + dv * dv);
                if (way < 1.0E-5F) {
                    continue;
                }
                du /= way;
                dv /= way;
                float w0 = bits == 1 ? wide[i] : half * taper(Math.min(gone + stretch * t0, length - gone - stretch * t0) / pointed, half);
                float w1 = bits == 1 ? wide[i + 1] : half * taper(Math.min(gone + stretch * t1, length - gone - stretch * t1) / pointed, half);
                // It turns a corner evenly, unless that's a sharp one.
                float[] d = {du, dv, du, dv};
                if (bit == 0 && ways[i * 2] * du + ways[i * 2 + 1] * dv > 0.5F) {
                    d[0] = ways[i * 2];
                    d[1] = ways[i * 2 + 1];
                }
                if (bit == bits - 1 && ways[i * 2 + 2] * du + ways[i * 2 + 3] * dv > 0.5F) {
                    d[2] = ways[i * 2 + 2];
                    d[3] = ways[i * 2 + 3];
                }
                ribbon(map, view, p, d, w0, w1, number);
            }
            gone += stretch;
        }
    }

    /** How wide it is, {@code t} of the way from its end to where it's as wide as it gets. */
    private float taper(float t, float half) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        float point = Math.max(0.06F, narrowest / 2.0F / half);
        return point + (1.0F - point) * (1.0F - (1.0F - t) * (1.0F - t));
    }

    /** One stretch of a line, from {@code p}'s first place to its second, on everything under it. */
    private void ribbon(StripeMap map, View view, float[] p, float[] d, float w0, float w1, int number) {
        float u0 = StripeMap.u(view, p, 0);
        float v0 = StripeMap.v(view, p, 0);
        float u1 = StripeMap.u(view, p, 3);
        float v1 = StripeMap.v(view, p, 3);
        float deep = (StripeMap.deep(view, p, 0) + StripeMap.deep(view, p, 3)) / 2.0F;
        float edge = Math.max(w0, w1) * 1.8F;
        for (Tri tri : map.under(view, Math.min(u0, u1) - edge, Math.min(v0, v1) - edge, Math.max(u0, u1) + edge, Math.max(v0, v1) + edge)) {
            if (Math.abs(deepOn(tri, (u0 + u1) / 2.0F, (v0 + v1) / 2.0F) - deep) > DEEP) {
                continue;
            }
            side(tri, d[0], d[1], w0, 0);
            side(tri, d[2], d[3], w1, 2);
            cut[0] = u0 + sides[0];
            cut[1] = v0 + sides[1];
            cut[2] = u1 + sides[2];
            cut[3] = v1 + sides[3];
            cut[4] = u1 - sides[2];
            cut[5] = v1 - sides[3];
            cut[6] = u0 - sides[0];
            cut[7] = v0 - sides[1];
            put(tri, 4, number);
        }
    }

    private final float[] sides = new float[4];

    /** Half of {@code wide}ness square across the way (du, dv) goes on {@code tri}, as seen from its side: that's further than it looks on one that leans. */
    private void side(Tri tri, float du, float dv, float wide, int to) {
        // The way it goes on the triangle: as it looks, and as much in or out as the triangle leans.
        float x;
        float y;
        float z;
        switch (tri.view) {
            case TOP -> {
                x = dv;
                z = du;
                y = -(tri.nx * x + tri.nz * z) / nonzero(tri.ny);
            }
            case LEFT, RIGHT -> {
                z = du;
                y = dv;
                x = -(tri.ny * y + tri.nz * z) / nonzero(tri.nx);
            }
            default -> {
                x = du;
                y = dv;
                z = -(tri.nx * x + tri.ny * y) / nonzero(tri.nz);
            }
        }
        float cx = tri.ny * z - tri.nz * y;
        float cy = tri.nz * x - tri.nx * z;
        float cz = tri.nx * y - tri.ny * x;
        float scale = wide / Math.max(1.0E-5F, Mth.sqrt(cx * cx + cy * cy + cz * cz));
        boolean ends = tri.view == View.FRONT || tri.view == View.BACK;
        sides[to] = (ends ? cx : cz) * scale;
        sides[to + 1] = (tri.view == View.TOP ? cx : cy) * scale;
    }

    private static float nonzero(float n) {
        return Math.abs(n) < 0.05F ? n < 0.0F ? -0.05F : 0.05F : n;
    }

    /** Where {@code tri} is, in and out, at a place on its side (or past its edges, if it went on). */
    private static float deepOn(Tri tri, float u, float v) {
        float[] at = tri.at;
        float au = StripeMap.u(tri.view, at, 0);
        float av = StripeMap.v(tri.view, at, 0);
        float b = ((u - au) * (StripeMap.v(tri.view, at, 6) - av) - (v - av) * (StripeMap.u(tri.view, at, 6) - au)) / tri.area;
        float c = ((StripeMap.u(tri.view, at, 3) - au) * (v - av) - (StripeMap.v(tri.view, at, 3) - av) * (u - au)) / tri.area;
        // (Not far past: a small one that leans says little about what's beside it.)
        b = Mth.clamp(b, -0.5F, 1.5F);
        c = Mth.clamp(c, -0.5F, 1.5F);
        return StripeMap.deep(tri.view, at, 0) * (1.0F - b - c) + StripeMap.deep(tri.view, at, 3) * b + StripeMap.deep(tri.view, at, 6) * c;
    }

    /** A round dot, for a touch of the brush. */
    private void dot(StripeMap map, View view, float[] at, float radius, int number) {
        float u = StripeMap.u(view, at, 0);
        float v = StripeMap.v(view, at, 0);
        for (Tri tri : map.under(view, u - radius * 1.8F, v - radius * 1.8F, u + radius * 1.8F, v + radius * 1.8F)) {
            if (Math.abs(deepOn(tri, u, v) - StripeMap.deep(view, at, 0)) > DEEP) {
                continue;
            }
            for (int i = 0; i < 12; i++) {
                float turn = Mth.TWO_PI * i / 12.0F;
                side(tri, Mth.cos(turn), Mth.sin(turn), radius, 0);
                cut[i * 2] = u + sides[0];
                cut[i * 2 + 1] = v + sides[1];
            }
            put(tri, 12, number);
        }
    }

    /** Cuts the first {@code count} corners of {@link #cut} off at {@code tri}'s edges, and puts what's left on it. */
    private void put(Tri tri, int count, int number) {
        float[] at = tri.at;
        float round = Math.signum(tri.area);
        for (int e = 0; e < 3 && count > 2; e++) {
            float au = StripeMap.u(tri.view, at, e * 3);
            float av = StripeMap.v(tri.view, at, e * 3);
            float eu = StripeMap.u(tri.view, at, (e + 1) % 3 * 3) - au;
            float ev = StripeMap.v(tri.view, at, (e + 1) % 3 * 3) - av;
            int out = 0;
            for (int i = 0; i < count; i++) {
                int j = (i + 1) % count;
                float u0 = cut[i * 2];
                float v0 = cut[i * 2 + 1];
                float u1 = cut[j * 2];
                float v1 = cut[j * 2 + 1];
                float in0 = round * (eu * (v0 - av) - ev * (u0 - au));
                float in1 = round * (eu * (v1 - av) - ev * (u1 - au));
                if (in0 >= 0.0F) {
                    spare[out * 2] = u0;
                    spare[out * 2 + 1] = v0;
                    out++;
                }
                if (in0 >= 0.0F != in1 >= 0.0F) {
                    float t = in0 / (in0 - in1);
                    spare[out * 2] = Mth.lerp(t, u0, u1);
                    spare[out * 2 + 1] = Mth.lerp(t, v0, v1);
                    out++;
                }
            }
            float[] swap = cut;
            cut = spare;
            spare = swap;
            count = out;
        }
        if (count < 3) {
            return;
        }
        float au = StripeMap.u(tri.view, at, 0);
        float av = StripeMap.v(tri.view, at, 0);
        for (int i = 0; i < count; i++) {
            float u = cut[i * 2] - au;
            float v = cut[i * 2 + 1] - av;
            float b = (u * (StripeMap.v(tri.view, at, 6) - av) - v * (StripeMap.u(tri.view, at, 6) - au)) / tri.area;
            float c = ((StripeMap.u(tri.view, at, 3) - au) * v - (StripeMap.v(tri.view, at, 3) - av) * u) / tri.area;
            for (int k = 0; k < 8; k++) {
                corners[i * 8 + k] = tri.drawn[k] * (1.0F - b - c) + tri.drawn[8 + k] * b + tri.drawn[16 + k] * c;
            }
        }
        Part part = parts.computeIfAbsent(tri.group, group -> new Part());
        for (int i = 1; i + 1 < count; i += 2) {
            part.add(corners, 0, i, i + 1, Math.min(i + 2, count - 1), number);
        }
    }

    /** Draws what there is on {@code group}, each line in its own paint, into {@code target}. */
    void draw(Group group, PoseStack.Pose pose, PaintShine shine, VertexConsumer target, int light, int overlay) {
        Part part = parts.get(group);
        if (part == null) {
            return;
        }
        Vector3f point = new Vector3f();
        Vector3f normal = new Vector3f();
        float[] v = part.vertices;
        int last = -1;
        int lit = light;
        int color = -1;
        for (int face = 0; face < part.faces; face++) {
            if (part.lines[face] != last) {
                last = part.lines[face];
                Line line = lines.get(last);
                shine.use(paint(line));
                lit = line.sort == Line.Sort.GLOW ? LightTexture.FULL_BRIGHT : light;
                // (As much of it as there'd be, spread over how wide it's been laid. Not quite: what's bright on dark is seen for more than that.)
                float share = narrowest <= 0.0F ? 1.0F : Math.min(1.0F, line.width / (float) Line.FINE / narrowest);
                color = Math.round(255.0F * (float) Math.pow(share, 0.8)) << 24 | 0xFFFFFF;
            }
            for (int f = face * 32; f < face * 32 + 32; f += 8) {
                pose.pose().transformPosition(v[f], v[f + 1], v[f + 2], point);
                pose.normal().transform(v[f + 5], v[f + 6], v[f + 7], normal);
                target.addVertex(point.x, point.y, point.z, color, v[f + 3], v[f + 4], overlay, lit, normal.x, normal.y, normal.z);
            }
        }
    }

    static int paint(Line line) {
        return Paint.of(line.color, line.sort == Line.Sort.LEAF ? PaintFinish.METALLIC : line.sort == Line.Sort.GLOW ? PaintFinish.STANDARD : PaintFinish.GLOSS, null);
    }
}
