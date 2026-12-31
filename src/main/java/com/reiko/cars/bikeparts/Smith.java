package com.reiko.cars.bikeparts;

import static com.reiko.cars.glass.ShapeMaker.BODY;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import java.util.List;

/** Puts bodywork for motorcycles together out of flat pieces, bars and plates. */
class Smith {
    static final int CHROME = 0xD9DEE5;
    static final int BLACK = 0x26272B;
    static final int INSIDE = 0x1B1C1F;
    static final int PRIMED = 0xF1F1F3;
    /** Texels to each of the model's pixels. */
    static final float FINE = 5.0F;

    final ShapeMaker m = new ShapeMaker();

    /** What bare metal looks like, {@code down} of the way from facing up to facing down: polished, it's a mirror for the sky and the ground. */
    static int metal(int color, boolean shiny, float down, int x, int y) {
        if (!shiny) {
            return shade(color, 1.03F - 0.2F * down + 0.1F * (hash(0, y, 5) - 0.5F) + 0.05F * (hash(x / 3, y, 6) - 0.5F));
        }
        float light = down < 0.42F ? 1.12F - 0.3F * Curve.smooth(0.12F, 0.42F, down) : down < 0.52F ? 0.5F : 0.6F + 0.42F * Curve.smooth(0.52F, 0.92F, down);
        int sky = mix(color, 0xFFFFFF, down < 0.2F ? 0.4F : 0.0F);
        return shade(sky, light + 0.03F * (hash(x, y, 8) - 0.5F));
    }

    static float[] flip(float[] at, int side) {
        return new float[] {at[0] * side, at[1], at[2]};
    }

    /** {@code a}, {@code b}, {@code c} and {@code d} go round it, and it looks more or less along {@code way}. */
    void quad(int bone, int flags, Patch patch, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1, float[] way) {
        m.face(bone, flags, 0, patch, List.of(corner(a, u0, v0), corner(b, u1, v0), corner(c, u1, v1), corner(d, u0, v1)), way);
    }

    static float[] corner(float[] at, float u, float v) {
        return new float[] {at[0], at[1], at[2], u, v};
    }

    /** A flat piece of one color, or near enough. */
    void plate(int bone, int flags, String name, int color, float[] way, float[]... corners) {
        Patch patch = m.patch(name, 8, 8, (x, y) -> shade(color, 0.96F + 0.08F * hash(x, y, 31)));
        java.util.ArrayList<float[]> out = new java.util.ArrayList<>();
        for (int i = 0; i < corners.length; i++) {
            double turn = 2.0 * Math.PI * i / corners.length;
            out.add(corner(corners[i], 4.0F + 3.4F * (float) Math.cos(turn), 4.0F + 3.4F * (float) Math.sin(turn)));
        }
        m.face(bone, flags, 0, patch, out, way);
    }

    /** A round bar along {@code way}, half as thick as {@code r}. */
    void rod(int bone, int flags, String name, int color, boolean shiny, float r, float[]... way) {
        int sides = 6;
        float whole = 0.0F;
        for (int i = 1; i < way.length; i++) {
            whole += Way.size(Way.minus(way[i], way[i - 1]));
        }
        int tall = Math.max(3, Math.round(whole * 3.0F));
        Patch skin = m.patch(name, sides * 2, tall, (x, y) -> bone == BODY ? shade(PRIMED, 0.96F) : metal(color, shiny, around(x, sides), y, x));
        float[][][] rings = new float[way.length][sides + 1][];
        float[][][] looks = new float[way.length][sides + 1][];
        float[] up = {0.0F, 1.0F, 0.0F};
        for (int i = 0; i < way.length; i++) {
            float[] on = Way.unit(Way.minus(way[Math.min(way.length - 1, i + 1)], way[Math.max(0, i - 1)]));
            if (i == 0 && Math.abs(on[1]) > 0.9F) {
                up = new float[] {0.0F, 0.0F, 1.0F};
            }
            up = Way.unit(Way.along(up, on, -Way.dot(up, on)));
            float[] side = Way.cross(up, on);
            for (int k = 0; k <= sides; k++) {
                double turn = 2.0 * Math.PI * k / sides;
                float[] out = Way.along(Way.along(new float[3], side, (float) Math.sin(turn)), up, (float) Math.cos(turn));
                looks[i][k] = out;
                rings[i][k] = Way.along(way[i], out, r);
            }
        }
        for (int i = 1; i < way.length; i++) {
            for (int k = 0; k < sides; k++) {
                float[] look = Way.along(looks[i][k], looks[i][k + 1], 1.0F);
                quad(bone, flags, skin, rings[i - 1][k], rings[i - 1][k + 1], rings[i][k + 1], rings[i][k], k * 2, tall * (i - 1.0F) / (way.length - 1), k * 2 + 2, tall * (float) i / (way.length - 1), look);
            }
        }
        for (int end = 0; end < 2; end++) {
            int i = end == 0 ? 0 : way.length - 1;
            float[] look = Way.unit(Way.minus(way[i], way[end == 0 ? 1 : i - 1]));
            java.util.List<float[]> all = new java.util.ArrayList<>();
            for (int k = 0; k < sides; k++) {
                all.add(corner(rings[i][k], k * 2, end == 0 ? 0 : tall));
            }
            m.face(bone, flags, 0, skin, all, look);
        }
    }

    /** How far down the outside of a bar texel {@code x} round it is, 0 (the top) to 1. */
    private static float around(int x, int sides) {
        float turn = (x + 0.5F) / (sides * 2) * 2.0F;
        return turn > 1.0F ? 2.0F - turn : turn;
    }

    /** A box between two corners. */
    void box(int bone, int flags, String name, int color, float x0, float y0, float z0, float x1, float y1, float z1) {
        float[][] c = new float[8][];
        for (int i = 0; i < 8; i++) {
            c[i] = new float[] {(i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1};
        }
        plate(bone, flags, name, color, new float[] {0, 0, -1}, c[0], c[1], c[3], c[2]);
        plate(bone, flags, name, color, new float[] {0, 0, 1}, c[4], c[5], c[7], c[6]);
        plate(bone, flags, name, color, new float[] {-1, 0, 0}, c[0], c[2], c[6], c[4]);
        plate(bone, flags, name, color, new float[] {1, 0, 0}, c[1], c[3], c[7], c[5]);
        plate(bone, flags, name, color, new float[] {0, -1, 0}, c[0], c[1], c[5], c[4]);
        plate(bone, flags, name, color, new float[] {0, 1, 0}, c[2], c[3], c[7], c[6]);
    }

    static int bone(boolean painted) {
        return painted ? BODY : TRIM;
    }
}
