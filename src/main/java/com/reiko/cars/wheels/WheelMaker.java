package com.reiko.cars.wheels;

import com.reiko.cars.custom.PartMesh;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Puts a part's shape together a face at a time, and the picture that goes on it: what {@code tools/models/kit.py} does for the parts
 * the mod comes with, for ones that somebody's only just thought of. A wheel's made about its axle, for the left side of a car: its
 * outside looks along -x.
 */
public final class WheelMaker {
    public static final int BODY = 0;
    public static final int TRIM = 1;
    /** Small enough to leave out from far away. */
    public static final int DETAIL = 1;

    /** What color each texel is, as ARGB. */
    public interface Painter {
        int at(int x, int y);
    }

    /** One of the little pictures that make up the whole. Faces alike share one. */
    public static final class Patch {
        public final int width;
        public final int height;
        private final Painter painter;
        private int left;
        private int top;

        private Patch(int width, int height, Painter painter) {
            this.width = width;
            this.height = height;
            this.painter = painter;
        }
    }

    private record Face(int bone, int flags, int tag, Patch patch, float[] corners, float[] uvs) {
    }

    private final Map<String, Patch> patches = new LinkedHashMap<>();
    private final List<Face> faces = new ArrayList<>();
    /** What there is to know about whatever's made next: see {@link PartMesh#tag}. */
    private int tag;

    /** From here on, everything that's made is {@code tag}. */
    public void tag(int tag) {
        this.tag = tag;
    }

    /** The picture called {@code name}, painted the first time it's asked for. */
    public Patch patch(String name, float width, float height, Painter painter) {
        return patches.computeIfAbsent(name, key -> new Patch(Math.max(1, Math.round(width)), Math.max(1, Math.round(height)), painter));
    }

    /** A point {@code out} from the axle, {@code turn} round it (0 is the top, and more is clockwise from outside), {@code aside} from there, at {@code x}. */
    public static float[] at(float x, float out, double turn, float aside) {
        float cos = (float) Math.cos(turn);
        float sin = (float) Math.sin(turn);
        return new float[] {x, out * cos - aside * sin, out * sin + aside * cos};
    }

    public static float[] at(float x, float out, double turn) {
        return at(x, out, turn, 0.0F);
    }

    /** A face with all of {@code patch} on it: its corners from the picture's top left, clockwise. */
    public void face(int bone, int flags, Patch patch, float[] a, float[] b, float[] c, float[] d) {
        face(bone, flags, patch, a, b, c, d, 0.0F, 0.0F, patch.width, patch.height);
    }

    /** The same with only some of the picture on it, from {@code u0}, {@code v0} to {@code u1}, {@code v1}. */
    public void face(int bone, int flags, Patch patch, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1) {
        float[] corners = new float[12];
        System.arraycopy(a, 0, corners, 0, 3);
        System.arraycopy(b, 0, corners, 3, 3);
        System.arraycopy(c, 0, corners, 6, 3);
        System.arraycopy(d, 0, corners, 9, 3);
        faces.add(new Face(bone, flags, tag, patch, corners, new float[] {u0, v0, u1, v0, u1, v1, u0, v1}));
    }

    /** A band round the axle in {@code n} flats, from {@code out0} at {@code x0} to {@code out1} at {@code x1}: the picture's top is at the first of them. */
    public void band(int bone, int flags, Patch patch, int n, float x0, float out0, float x1, float out1) {
        for (int i = 0; i < n; i++) {
            double from = 2.0 * Math.PI * i / n;
            double to = 2.0 * Math.PI * (i + 1) / n;
            face(bone, flags, patch, at(x0, out0, from), at(x0, out0, to), at(x1, out1, to), at(x1, out1, from));
        }
    }

    /** A box lying along the axle from {@code x0} (the outside) to {@code x1}, {@code half} by {@code tall}, {@code out} from it and {@code turn} round: its end and its sides. */
    public void peg(int bone, int flags, Patch end, Patch side, float x0, float x1, float out, double turn, float half, float tall) {
        float[][] front = {at(x0, out + tall, turn, -half), at(x0, out + tall, turn, half), at(x0, out - tall, turn, half), at(x0, out - tall, turn, -half)};
        float[][] back = {at(x1, out + tall, turn, -half), at(x1, out + tall, turn, half), at(x1, out - tall, turn, half), at(x1, out - tall, turn, -half)};
        face(bone, flags, end, front[0], front[1], front[2], front[3]);
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            face(bone, flags, side, front[i], front[j], back[j], back[i]);
        }
    }

    /** The whole thing. */
    public PartMesh make(String part, String model) {
        // Every picture in rows, tallest first, with room for each one's edge to be run out by a texel.
        List<Patch> order = new ArrayList<>(patches.values());
        order.sort(Comparator.comparingInt((Patch patch) -> -patch.height).thenComparingInt(patch -> -patch.width));
        int width = Math.max(64, order.stream().mapToInt(patch -> patch.width + 2).max().orElse(1));
        int x = 0;
        int y = 0;
        int row = 0;
        for (Patch patch : order) {
            if (x + patch.width + 2 > width) {
                x = 0;
                y += row;
                row = 0;
            }
            patch.left = x + 1;
            patch.top = y + 1;
            x += patch.width + 2;
            row = Math.max(row, patch.height + 2);
        }
        int height = Math.max(1, y + row);
        int n = faces.size();
        float[] corners = new float[n * 12];
        float[] normals = new float[n * 3];
        float[] uvs = new float[n * 8];
        byte[] bones = new byte[n];
        byte[] flags = new byte[n];
        int[] tags = new int[n];
        boolean tagged = false;
        for (int i = 0; i < n; i++) {
            Face face = faces.get(i);
            System.arraycopy(face.corners, 0, corners, i * 12, 12);
            for (int c = 0; c < 4; c++) {
                uvs[i * 8 + c * 2] = face.patch.left + face.uvs[c * 2];
                uvs[i * 8 + c * 2 + 1] = face.patch.top + face.uvs[c * 2 + 1];
            }
            float[] way = normal(face.corners);
            System.arraycopy(way, 0, normals, i * 3, 3);
            bones[i] = (byte) face.bone;
            flags[i] = (byte) face.flags;
            tags[i] = face.tag;
            tagged |= face.tag != 0;
        }
        int sheet = width;
        return PartMesh.made(part, model, sheet, height, corners, normals, uvs, bones, flags, tagged ? tags : null, () -> paint(order, sheet, height));
    }

    private static float[] normal(float[] c) {
        float ax = c[6] - c[0];
        float ay = c[7] - c[1];
        float az = c[8] - c[2];
        float bx = c[9] - c[3];
        float by = c[10] - c[4];
        float bz = c[11] - c[5];
        float nx = by * az - bz * ay;
        float ny = bz * ax - bx * az;
        float nz = bx * ay - by * ax;
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        return length < 1.0E-5F ? new float[] {-1.0F, 0.0F, 0.0F} : new float[] {nx / length, ny / length, nz / length};
    }

    /** As the game's own pictures have it: ABGR. */
    private static int[] paint(List<Patch> patches, int width, int height) {
        int[] out = new int[width * height];
        Arrays.fill(out, 0);
        for (Patch patch : patches) {
            int[] own = new int[patch.width * patch.height];
            for (int i = 0; i < own.length; i++) {
                int argb = patch.painter.at(i % patch.width, i / patch.width);
                own[i] = argb & 0xFF00FF00 | (argb & 255) << 16 | argb >> 16 & 255;
            }
            for (int y = -1; y <= patch.height; y++) {
                for (int x = -1; x <= patch.width; x++) {
                    out[(patch.top + y) * width + patch.left + x] = own[Math.clamp(y, 0, patch.height - 1) * patch.width + Math.clamp(x, 0, patch.width - 1)];
                }
            }
        }
        return out;
    }

    // ---- paint ----

    /** The same number for the same place, 0 to 1. */
    public static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535.0F;
    }

    /** {@code rgb}, {@code light} times as light, and opaque. */
    public static int shade(int rgb, float light) {
        int r = Math.clamp(Math.round((rgb >> 16 & 255) * light), 0, 255);
        int g = Math.clamp(Math.round((rgb >> 8 & 255) * light), 0, 255);
        int b = Math.clamp(Math.round((rgb & 255) * light), 0, 255);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static int mix(int a, int b, float much) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int from = a >> shift & 255;
            out |= Math.round(from + ((b >> shift & 255) - from) * much) << shift;
        }
        return 0xFF000000 | out;
    }

    public static float smooth(float from, float to, float value) {
        float t = Math.clamp((value - from) / (to - from), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }
}
