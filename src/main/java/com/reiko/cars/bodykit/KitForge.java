package com.reiko.cars.bodykit;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.glass.Shears;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** What bends, turns and welds the pieces of a body kit together: tubes, rings, plates and boxes, each in some {@link Skin}. */
final class KitForge {
    /** What lights up, by its number in the mod's own files: see PartMesh. */
    static final int LIGHTS = 2;
    static final int DETAIL = ShapeMaker.DETAIL;
    /** Four texels to each of the model's pixels. */
    static final float FINE = 4.0F;

    /** Where a point that's been made ends up: some cars' noses and tails are bent once they're done. */
    interface Bend {
        float[] at(float x, float y, float z);
    }

    /** A place on a car, with ways of its own: {@code a} to its right as somebody in the car has it, {@code b} up and {@code c} out. */
    record Spot(float[] o, float[] a, float[] b, float[] c) {
        float[] at(float x, float y, float z) {
            return new float[] {o[0] + a[0] * x + b[0] * y + c[0] * z, o[1] + a[1] * x + b[1] * y + c[1] * z, o[2] + a[2] * x + b[2] * y + c[2] * z};
        }

        float[] way(float x, float y, float z) {
            return new float[] {a[0] * x + b[0] * y + c[0] * z, a[1] * x + b[1] * y + c[1] * z, a[2] * x + b[2] * y + c[2] * z};
        }

        /** The same ways, from somewhere else. */
        Spot moved(float x, float y, float z) {
            return new Spot(at(x, y, z), a, b, c);
        }

        /** One that looks along {@code c}, more or less upright. */
        static Spot of(float[] o, float[] c) {
            float[] out = unit(c);
            float[] a = unit(new float[] {out[2] < 0.0F ? -out[2] : out[2], 0.0F, out[2] < 0.0F ? out[0] : -out[0]});
            if (Math.abs(out[0]) > 0.999F) {
                a = new float[] {0.0F, 0.0F, 1.0F};
            }
            float[] b = cross(out, a);
            return new Spot(o, a, b[1] < 0.0F ? new float[] {-b[0], -b[1], -b[2]} : b, out);
        }
    }

    final ShapeMaker maker = new ShapeMaker();
    final int accent;
    @Nullable
    private final Bend bend;
    /** Where the license plate's to go, once it's known: how high, how far back, how wide and how tall. */
    @Nullable
    float[] plate;

    KitForge(int accent, @Nullable Bend bend) {
        this.accent = accent;
        this.bend = bend;
    }

    PartMesh make(String part, String model) {
        return maker.make(part, model, plate);
    }

    float[] bent(float x, float y, float z) {
        return bend == null ? new float[] {x, y, z} : bend.at(x, y, z);
    }

    // ---- faces ----

    /** A picture of {@code skin} that's {@code wide} by {@code tall} of the model's pixels. */
    Patch sheet(Skin skin, float wide, float tall) {
        int w = size(wide);
        int h = size(tall);
        return maker.patch(skin + " " + w + " " + h, w, h, (x, y) -> skin.at(x, y, w, h, accent));
    }

    private static int size(float pixels) {
        int texels = Math.max(2, Math.round(pixels * FINE));
        return texels <= 8 ? texels : Math.min(160, (texels + 3) / 4 * 4);
    }

    /** A flat piece: each corner's x, y and z, and its place in {@code patch} in texels. */
    void face(int bone, int flags, Patch patch, List<float[]> corners, float... way) {
        List<float[]> out = corners;
        if (bend != null) {
            out = new ArrayList<>();
            for (float[] at : corners) {
                float[] to = bend.at(at[0], at[1], at[2]);
                out.add(new float[] {to[0], to[1], to[2], at[3], at[4]});
            }
        }
        maker.face(bone, flags, 0, patch, out, way);
    }

    void face(Skin skin, int flags, Patch patch, List<float[]> corners, float... way) {
        face(skin.isPainted() ? ShapeMaker.BODY : ShapeMaker.TRIM, flags, patch, corners, way);
    }

    static float[] corner(float[] at, float u, float v) {
        return new float[] {at[0], at[1], at[2], u, v};
    }

    /** Four corners in a row round a piece, with the whole of a picture its size on it: a, b along the top, and then c, d back along the bottom. */
    void quad(Skin skin, int flags, float[] a, float[] b, float[] c, float[] d, float... way) {
        Patch patch = sheet(skin, Math.max(far(a, b), far(c, d)), Math.max(far(a, d), far(b, c)));
        face(skin, flags, patch, List.of(corner(a, 0, 0), corner(b, patch.width, 0), corner(c, patch.width, patch.height), corner(d, 0, patch.height)), way);
    }

    // ---- solid things ----

    /** A box about {@code s}, with no back to it. */
    void box(Spot s, Skin skin, int flags, float x0, float x1, float y0, float y1, float z0, float z1) {
        quad(skin, flags, s.at(x0, y1, z1), s.at(x1, y1, z1), s.at(x1, y0, z1), s.at(x0, y0, z1), s.way(0, 0, 1));
        quad(skin, flags, s.at(x0, y1, z0), s.at(x1, y1, z0), s.at(x1, y1, z1), s.at(x0, y1, z1), s.way(0, 1, 0));
        quad(skin, flags, s.at(x0, y0, z1), s.at(x1, y0, z1), s.at(x1, y0, z0), s.at(x0, y0, z0), s.way(0, -1, 0));
        quad(skin, flags, s.at(x0, y1, z0), s.at(x0, y1, z1), s.at(x0, y0, z1), s.at(x0, y0, z0), s.way(-1, 0, 0));
        quad(skin, flags, s.at(x1, y1, z1), s.at(x1, y1, z0), s.at(x1, y0, z0), s.at(x1, y0, z1), s.way(1, 0, 0));
    }

    /** Something turned, about the way {@code s} looks: {@code line} is how far from the middle and how far out it is, from the inside of it to the tip. */
    void turned(Spot s, Skin skin, int flags, int sides, float[]... line) {
        float most = 0.0F;
        float along = 0.0F;
        for (int i = 0; i < line.length; i++) {
            most = Math.max(most, line[i][0]);
            along += i == 0 ? 0.0F : (float) Math.hypot(line[i][0] - line[i - 1][0], line[i][1] - line[i - 1][1]);
        }
        Patch patch = sheet(skin, along, most * 2.0F);
        float at = 0.0F;
        for (int i = 0; i + 1 < line.length; i++) {
            float[] p = line[i];
            float[] q = line[i + 1];
            float length = (float) Math.hypot(q[0] - p[0], q[1] - p[1]);
            float u0 = at / along * patch.width;
            float u1 = (at + length) / along * patch.width;
            at += length;
            for (int k = 0; k < sides; k++) {
                double from = 2.0 * Math.PI * (k + 0.5) / sides;
                double to = 2.0 * Math.PI * (k + 1.5) / sides;
                float c0 = (float) Math.cos(from);
                float s0 = (float) Math.sin(from);
                float c1 = (float) Math.cos(to);
                float s1 = (float) Math.sin(to);
                float mx = c0 + c1;
                float my = s0 + s1;
                float out = q[0] - p[0];
                float up = q[1] - p[1];
                // (Bright metal's light at the top and dark at the bottom, whichever way it's turned.)
                float v0 = (0.5F - 0.5F * s0) * patch.height;
                float v1 = (0.5F - 0.5F * s1) * patch.height;
                face(skin, flags, patch, List.of(corner(s.at(c0 * p[0], s0 * p[0], p[1]), u0, v0), corner(s.at(c1 * p[0], s1 * p[0], p[1]), u0, v1),
                        corner(s.at(c1 * q[0], s1 * q[0], q[1]), u1, v1), corner(s.at(c0 * q[0], s0 * q[0], q[1]), u1, v0)), s.way(mx * up, my * up, -out * 2.0F));
            }
        }
    }

    /** A flat round piece {@code out} from {@code s}, with {@code patch} on it from edge to edge. */
    void disc(Spot s, int bone, int flags, Patch patch, int sides, float radius, float out) {
        List<float[]> corners = new ArrayList<>();
        for (int k = 0; k < sides; k++) {
            double way = 2.0 * Math.PI * (k + 0.5) / sides;
            float x = (float) Math.cos(way);
            float y = (float) Math.sin(way);
            corners.add(corner(s.at(x * radius, y * radius, out), (0.5F + 0.5F * x) * patch.width, (0.5F - 0.5F * y) * patch.height));
        }
        face(bone, flags, patch, corners, s.way(0, 0, 1));
    }

    /** A bent tube through {@code path}, closed off at both ends. */
    void tube(Skin skin, int flags, int sides, float radius, List<float[]> path) {
        int n = path.size();
        float[][][] rings = new float[n][sides][];
        float length = 0.0F;
        for (int i = 1; i < n; i++) {
            length += far(path.get(i - 1), path.get(i));
        }
        Patch patch = sheet(skin, Math.min(16.0F, length), radius * Math.PI > 1.0F ? radius * 3.0F : 0.8F);
        float[] across = null;
        for (int i = 0; i < n; i++) {
            float[] before = i == 0 ? path.get(0) : path.get(i - 1);
            float[] after = i == n - 1 ? path.get(n - 1) : path.get(i + 1);
            float[] along = unit(minus(after, before));
            if (across == null) {
                across = unit(Math.abs(along[1]) > 0.9F ? cross(along, new float[] {0, 0, 1}) : cross(along, new float[] {0, 1, 0}));
            } else { // (carried on from the last one, so it doesn't twist)
                float lean = dot(across, along);
                across = unit(new float[] {across[0] - along[0] * lean, across[1] - along[1] * lean, across[2] - along[2] * lean});
            }
            float[] up = cross(across, along);
            // Round a bend, a tube's as wide as it is anywhere else.
            float wide = 1.0F;
            if (i > 0 && i < n - 1) {
                float turn = dot(unit(minus(path.get(i), before)), unit(minus(after, path.get(i))));
                wide = 1.0F / (float) Math.sqrt(Math.max(0.3F, (1.0F + turn) / 2.0F));
            }
            for (int k = 0; k < sides; k++) {
                double way = 2.0 * Math.PI * (k + 0.5) / sides;
                float c = (float) Math.cos(way) * radius * wide;
                float s = (float) Math.sin(way) * radius;
                float[] at = path.get(i);
                rings[i][k] = new float[] {at[0] + across[0] * c + up[0] * s, at[1] + across[1] * c + up[1] * s, at[2] + across[2] * c + up[2] * s};
            }
        }
        float at = 0.0F;
        for (int i = 0; i + 1 < n; i++) {
            float next = at + far(path.get(i), path.get(i + 1));
            float u0 = at / length * patch.width;
            float u1 = next / length * patch.width;
            at = next;
            for (int k = 0; k < sides; k++) {
                int j = (k + 1) % sides;
                float[] mid = {rings[i][k][0] + rings[i][j][0] - 2 * path.get(i)[0] + rings[i + 1][k][0] + rings[i + 1][j][0] - 2 * path.get(i + 1)[0],
                        rings[i][k][1] + rings[i][j][1] - 2 * path.get(i)[1] + rings[i + 1][k][1] + rings[i + 1][j][1] - 2 * path.get(i + 1)[1],
                        rings[i][k][2] + rings[i][j][2] - 2 * path.get(i)[2] + rings[i + 1][k][2] + rings[i + 1][j][2] - 2 * path.get(i + 1)[2]};
                face(skin, flags, patch, List.of(corner(rings[i][k], u0, down(rings[i][k], path.get(i), radius, patch)), corner(rings[i][j], u0, down(rings[i][j], path.get(i), radius, patch)),
                        corner(rings[i + 1][j], u1, down(rings[i + 1][j], path.get(i + 1), radius, patch)), corner(rings[i + 1][k], u1, down(rings[i + 1][k], path.get(i + 1), radius, patch))), mid);
            }
        }
        for (int end = 0; end < 2; end++) {
            int i = end == 0 ? 0 : n - 1;
            List<float[]> cap = new ArrayList<>();
            for (int k = 0; k < sides; k++) {
                cap.add(corner(rings[i][k], (0.5F + 0.4F * (float) Math.cos(k)) * Math.min(4, patch.width), 0.7F * patch.height));
            }
            face(skin, flags, patch, cap, minus(path.get(i), path.get(end == 0 ? 1 : n - 2)));
        }
    }

    /** How far down the picture a corner of a tube is: by how high up on it that is, if it lies, and by how far to the front, if it stands. */
    private static float down(float[] corner, float[] middle, float radius, Patch patch) {
        float up = Math.clamp((corner[1] - middle[1]) / radius, -1.0F, 1.0F);
        if (Math.abs(up) < 0.05F) {
            up = Math.clamp((corner[0] - middle[0]) / radius, -1.0F, 1.0F);
        }
        return (0.5F - 0.48F * up) * patch.height;
    }

    /** A plate cut to {@code line} (x and y about {@code s}, y up) from {@code z0} out to {@code z1}; {@code back}: with that to be seen as well. */
    void plate(Spot s, Skin skin, int flags, float[][] line, float z0, float z1, boolean back) {
        float[] box = Shears.box(List.of(line));
        float w = box[2] - box[0];
        float h = box[3] - box[1];
        Patch patch = sheet(skin, w, h);
        List<List<float[]>> pieces = new ArrayList<>();
        new Shears(line).cut(List.of(new float[] {box[0], box[1]}, new float[] {box[2], box[1]}, new float[] {box[2], box[3]}, new float[] {box[0], box[3]}), pieces, null);
        for (List<float[]> piece : pieces) {
            for (int side = 0; side < (back ? 2 : 1); side++) {
                float z = side == 0 ? z1 : z0;
                face(skin, flags, patch, piece.stream().map(at -> corner(s.at(at[0], at[1], z), (at[0] - box[0]) / w * patch.width, (box[3] - at[1]) / h * patch.height)).toList(),
                        s.way(0, 0, side == 0 ? 1 : -1));
            }
        }
        edge(s, skin, flags, line, z0, z1);
    }

    /** The edge of one, all the way round. */
    void edge(Spot s, Skin skin, int flags, float[][] line, float z0, float z1) {
        float area = 0.0F;
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            area += a[0] * b[1] - b[0] * a[1];
        }
        float turn = area > 0.0F ? 1.0F : -1.0F;
        Patch patch = sheet(skin, 3.0F, Math.max(0.5F, z1 - z0));
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            float u = Math.min(patch.width, (float) Math.hypot(b[0] - a[0], b[1] - a[1]) * FINE);
            face(skin, flags, patch, List.of(corner(s.at(a[0], a[1], z1), 0, 0), corner(s.at(b[0], b[1], z1), u, 0), corner(s.at(b[0], b[1], z0), u, patch.height), corner(s.at(a[0], a[1], z0), 0, patch.height)),
                    s.way((b[1] - a[1]) * turn, (a[0] - b[0]) * turn, 0));
        }
    }

    // ---- sums ----

    static float[] minus(float[] a, float[] b) {
        return new float[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static float[] cross(float[] a, float[] b) {
        return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static float[] unit(float[] a) {
        float length = Math.max(1.0E-6F, (float) Math.sqrt(dot(a, a)));
        return new float[] {a[0] / length, a[1] / length, a[2] / length};
    }

    static float far(float[] a, float[] b) {
        return (float) Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
