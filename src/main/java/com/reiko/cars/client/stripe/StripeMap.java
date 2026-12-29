package com.reiko.cars.client.stripe;

import com.reiko.cars.client.wrap.WrapMap;
import com.reiko.cars.client.wrap.WrapMap.Group;
import com.reiko.cars.wrap.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The outside of one shape of car as triangles, for lines to be painted on: what each is on, which side it's seen from, and where it is, both as
 * the car's drawn and with everything shut and level. Sorted into squares, so a brush only has to look at the few that are under it.
 *
 * <p>From the left and the right a place is z along and y up; from above, z and x; from the front and the back, x and y.
 */
final class StripeMap {
    /** How big those squares are, in pixels, and how many there are each way, from -{@link #HALF}. */
    private static final float SQUARE = 4.0F;
    private static final int ACROSS = 64;
    private static final float HALF = SQUARE * ACROSS / 2.0F;

    /** One triangle. */
    static final class Tri {
        final Group group;
        final View view;
        /** Its corners on the car, x, y and z of each, in pixels; and the way it faces. */
        final float[] at;
        final float nx;
        final float ny;
        final float nz;
        /** The same corners as they're drawn, eight numbers each, as {@link WrapMap} has them. */
        final float[] drawn;
        /** Twice its area as seen from its side, and which way round it goes. */
        final float area;

        private Tri(Group group, View view, float[] at, float[] drawn) {
            this.group = group;
            this.view = view;
            this.at = at;
            this.drawn = drawn;
            Vector3f normal = new Vector3f(at[3] - at[0], at[4] - at[1], at[5] - at[2]).cross(at[6] - at[0], at[7] - at[1], at[8] - at[2]);
            float length = normal.length();
            if (length > 1.0E-6F) {
                normal.div(length);
            }
            // (Whichever way round its corners go, it faces the side it's seen from.)
            float out = switch (view) {
                case LEFT -> -normal.x;
                case RIGHT -> normal.x;
                case TOP -> normal.y;
                case FRONT -> -normal.z;
                case BACK -> normal.z;
            };
            if (out < 0.0F) {
                normal.negate();
            }
            this.nx = normal.x;
            this.ny = normal.y;
            this.nz = normal.z;
            float au = u(view, at, 0);
            float av = v(view, at, 0);
            this.area = (u(view, at, 3) - au) * (v(view, at, 6) - av) - (v(view, at, 3) - av) * (u(view, at, 6) - au);
        }
    }

    /** Where {@code view} has a place that's at {@code at}, from number {@code i}: along, and up; and how far off it is. */
    static float u(View view, float[] at, int i) {
        return view == View.FRONT || view == View.BACK ? at[i] : at[i + 2];
    }

    static float v(View view, float[] at, int i) {
        return view == View.TOP ? at[i] : at[i + 1];
    }

    static float deep(View view, float[] at, int i) {
        return view == View.TOP ? at[i + 1] : view == View.FRONT || view == View.BACK ? at[i + 2] : at[i];
    }

    final List<Tri> tris = new ArrayList<>();
    final List<Group> groups;
    private final Map<Integer, List<Tri>> squares = new java.util.HashMap<>();

    StripeMap(WrapMap.Builder builder) {
        java.util.LinkedHashSet<Group> groups = new java.util.LinkedHashSet<>();
        builder.each((group, view, corners, uv, vertices, width, height) -> {
            groups.add(group);
            for (int half = 0; half < 2; half++) {
                int[] c = {0, half + 1, half + 2};
                float[] at = new float[9];
                float[] drawn = new float[24];
                for (int i = 0; i < 3; i++) {
                    System.arraycopy(corners, c[i] * 3, at, i * 3, 3);
                    System.arraycopy(vertices, c[i] * 8, drawn, i * 8, 8);
                    drawn[i * 8 + 3] = uv[c[i] * 2] / width;
                    drawn[i * 8 + 4] = uv[c[i] * 2 + 1] / height;
                }
                Tri tri = new Tri(group, view, at, drawn);
                if (Math.abs(tri.area) > 1.0E-4F) {
                    add(tri);
                }
            }
        });
        this.groups = List.copyOf(groups);
    }

    private void add(Tri tri) {
        tris.add(tri);
        float[] at = tri.at;
        float u0 = Math.min(u(tri.view, at, 0), Math.min(u(tri.view, at, 3), u(tri.view, at, 6)));
        float u1 = Math.max(u(tri.view, at, 0), Math.max(u(tri.view, at, 3), u(tri.view, at, 6)));
        float v0 = Math.min(v(tri.view, at, 0), Math.min(v(tri.view, at, 3), v(tri.view, at, 6)));
        float v1 = Math.max(v(tri.view, at, 0), Math.max(v(tri.view, at, 3), v(tri.view, at, 6)));
        for (int y = square(v0); y <= square(v1); y++) {
            for (int x = square(u0); x <= square(u1); x++) {
                squares.computeIfAbsent(key(tri.view, x, y), key -> new ArrayList<>()).add(tri);
            }
        }
    }

    private static int square(float at) {
        return Math.clamp(Mth.floor((at + HALF) / SQUARE), 0, ACROSS - 1);
    }

    private static int key(View view, int x, int y) {
        return (view.ordinal() * ACROSS + y) * ACROSS + x;
    }

    /** Every triangle seen from {@code view} that may have some of a box on it. */
    java.util.Collection<Tri> under(View view, float u0, float v0, float u1, float v1) {
        int x0 = square(u0);
        int y0 = square(v0);
        int x1 = square(u1);
        int y1 = square(v1);
        if (x0 == x1 && y0 == y1) {
            return squares.getOrDefault(key(view, x0, y0), List.of());
        }
        java.util.Set<Tri> out = java.util.Collections.newSetFromMap(new java.util.LinkedHashMap<>());
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                out.addAll(squares.getOrDefault(key(view, x, y), List.of()));
            }
        }
        return out;
    }

    // ---- pointing at it ----

    /** Where a line first meets it: which side that's seen from, the place on the car (in pixels, with everything shut), and how far along. */
    record Hit(View view, float x, float y, float z, float away) {
    }

    /** Where the line from {@code from} along {@code way} first meets it, with each group where {@code poses} has it; or null. */
    @Nullable
    Hit hit(Map<Group, Matrix4f> poses, Vector3f from, Vector3f way) {
        Map<Group, Vector3f[]> there = new java.util.HashMap<>();
        poses.forEach((group, pose) -> {
            Matrix4f back = new Matrix4f(pose).invert();
            there.put(group, new Vector3f[] {back.transformPosition(from, new Vector3f()), back.transformDirection(way, new Vector3f())});
        });
        Tri on = null;
        float best = Float.MAX_VALUE;
        float bestU = 0.0F;
        float bestV = 0.0F;
        for (Tri tri : tris) {
            Vector3f[] line = there.get(tri.group);
            float[] d = tri.drawn;
            if (line == null || d[5] * line[1].x + d[6] * line[1].y + d[7] * line[1].z >= 0.0F) {
                continue; // (not drawn just now, or it looks the other way)
            }
            float e1x = d[8] - d[0];
            float e1y = d[9] - d[1];
            float e1z = d[10] - d[2];
            float e2x = d[16] - d[0];
            float e2y = d[17] - d[1];
            float e2z = d[18] - d[2];
            Vector3f w = line[1];
            float px = w.y * e2z - w.z * e2y;
            float py = w.z * e2x - w.x * e2z;
            float pz = w.x * e2y - w.y * e2x;
            float det = e1x * px + e1y * py + e1z * pz;
            if (Math.abs(det) < 1.0E-9F) {
                continue;
            }
            float tx = line[0].x - d[0];
            float ty = line[0].y - d[1];
            float tz = line[0].z - d[2];
            float u = (tx * px + ty * py + tz * pz) / det;
            if (u < -1.0E-4F || u > 1.0001F) {
                continue;
            }
            float qx = ty * e1z - tz * e1y;
            float qy = tz * e1x - tx * e1z;
            float qz = tx * e1y - ty * e1x;
            float v = (w.x * qx + w.y * qy + w.z * qz) / det;
            float away = (e2x * qx + e2y * qy + e2z * qz) / det;
            if (v < -1.0E-4F || u + v > 1.0001F || away < 0.0F || away >= best) {
                continue;
            }
            best = away;
            on = tri;
            bestU = u;
            bestV = v;
        }
        if (on == null) {
            return null;
        }
        float[] at = on.at;
        float a = 1.0F - bestU - bestV;
        return new Hit(on.view, at[0] * a + at[3] * bestU + at[6] * bestV, at[1] * a + at[4] * bestU + at[7] * bestV, at[2] * a + at[5] * bestU + at[8] * bestV, best);
    }
}
