package com.reiko.cars.glass;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.interior.Upholstery;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** Puts a part's shape together a face at a time, and the picture that goes on it, while the game's running: for whatever somebody's only just thought of. */
public final class ShapeMaker {
    // The bones, by their numbers in the mod's own files: see PartMesh.
    public static final int BODY = 0;
    public static final int TRIM = 1;
    public static final int LAMP = 19;
    public static final int LENS = 20;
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
        /** Where it is on whatever covers it, as {@link com.reiko.cars.interior.Sewn#at} has it, for one that's upholstered. */
        @Nullable
        private final Painter hide;
        private int left;
        private int top;

        private Patch(int width, int height, Painter painter, @Nullable Painter hide) {
            this.width = width;
            this.height = height;
            this.painter = painter;
            this.hide = hide;
        }
    }

    /** {@code corners}: x, y, z, and then its place in the picture, in texels: twenty numbers. */
    private record Face(int bone, int flags, int tag, Patch patch, float[] corners, float[] normal) {
    }

    private final Map<String, Patch> patches = new LinkedHashMap<>();
    private final List<Face> faces = new ArrayList<>();
    @Nullable
    private Upholstery cover;

    /** The picture called {@code name}, painted the first time it's asked for. */
    public Patch patch(String name, float width, float height, Painter painter) {
        return patch(name, width, height, painter, null);
    }

    /** The same, for one that's upholstered: it's painted in greys, and {@code hide} says where on the cover each texel is. */
    public Patch patch(String name, float width, float height, Painter painter, @Nullable Painter hide) {
        return patches.computeIfAbsent(name, key -> new Patch(Math.max(1, Math.round(width)), Math.max(1, Math.round(height)), painter, hide));
    }

    /** What it comes upholstered in. */
    public void coveredIn(Upholstery cover) {
        this.cover = cover;
    }

    /**
     * A flat piece with no hollow in it, which looks more or less along {@code way}. Each of its corners is x, y and z, and then how far across
     * and down {@code patch} that is, in texels.
     */
    public void face(int bone, int flags, int tag, Patch patch, List<float[]> corners, float... way) {
        int n = corners.size();
        float[] normal = normal(corners);
        if (normal == null) {
            return;
        }
        boolean back = normal[0] * way[0] + normal[1] * way[1] + normal[2] * way[2] < 0.0F;
        if (back) {
            normal = new float[] {-normal[0], -normal[1], -normal[2]};
        }
        for (int i = 1; i + 1 < n; i += 2) {
            float[] out = new float[20];
            int[] at = {0, i, i + 1, Math.min(i + 2, n - 1)};
            for (int c = 0; c < 4; c++) {
                System.arraycopy(corners.get(at[back ? 3 - c : c]), 0, out, c * 5, 5);
            }
            faces.add(new Face(bone, flags, tag, patch, out, normal));
        }
    }

    /** Which way a flat piece looks, by its corners, or null if there's nothing to it. */
    private static float[] normal(List<float[]> corners) {
        float nx = 0.0F;
        float ny = 0.0F;
        float nz = 0.0F;
        for (int i = 0; i < corners.size(); i++) {
            float[] a = corners.get(i);
            float[] b = corners.get((i + 1) % corners.size());
            nx += a[1] * b[2] - a[2] * b[1];
            ny += a[2] * b[0] - a[0] * b[2];
            nz += a[0] * b[1] - a[1] * b[0];
        }
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        return length < 1.0E-6F ? null : new float[] {nx / length, ny / length, nz / length};
    }

    /** The whole thing. */
    public PartMesh make(String part, String model) {
        return make(part, model, null);
    }

    /** The same, for a bumper: {@code plate} is where its license plate goes, as {@link PartMesh#plate} has it, or null. */
    public PartMesh make(String part, String model, @Nullable float[] plate) {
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
        for (int i = 0; i < n; i++) {
            Face face = faces.get(i);
            for (int c = 0; c < 4; c++) {
                System.arraycopy(face.corners, c * 5, corners, i * 12 + c * 3, 3);
                uvs[i * 8 + c * 2] = face.patch.left + face.corners[c * 5 + 3];
                uvs[i * 8 + c * 2 + 1] = face.patch.top + face.corners[c * 5 + 4];
            }
            System.arraycopy(face.normal, 0, normals, i * 3, 3);
            bones[i] = (byte) face.bone;
            flags[i] = (byte) face.flags;
            tags[i] = face.tag;
        }
        int sheet = width;
        PartMesh out = PartMesh.made(part, model, sheet, height, corners, normals, uvs, bones, flags, tags, plate, () -> paint(order, sheet, height, patch -> i -> abgr(patch.painter.at(i % patch.width, i / patch.width))));
        return cover == null ? out : out.upholstered(() -> paint(order, sheet, height, patch -> i -> patch.hide == null ? 0 : patch.hide.at(i % patch.width, i / patch.width)), cover);
    }

    /** Every patch where it goes, with {@code what} there is at each of its texels. */
    private static int[] paint(List<Patch> patches, int width, int height, java.util.function.Function<Patch, java.util.function.IntUnaryOperator> what) {
        int[] out = new int[width * height];
        for (Patch patch : patches) {
            int[] own = new int[patch.width * patch.height];
            Arrays.setAll(own, what.apply(patch));
            for (int y = -1; y <= patch.height; y++) {
                for (int x = -1; x <= patch.width; x++) {
                    out[(patch.top + y) * width + patch.left + x] = own[Math.clamp(y, 0, patch.height - 1) * patch.width + Math.clamp(x, 0, patch.width - 1)];
                }
            }
        }
        return out;
    }

    /** As the game's own pictures have it. */
    static int abgr(int argb) {
        return argb & 0xFF00FF00 | (argb & 255) << 16 | argb >> 16 & 255;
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
        return shade(rgb, light, 255);
    }

    public static int shade(int rgb, float light, int alpha) {
        int r = Math.clamp(Math.round((rgb >> 16 & 255) * light), 0, 255);
        int g = Math.clamp(Math.round((rgb >> 8 & 255) * light), 0, 255);
        int b = Math.clamp(Math.round((rgb & 255) * light), 0, 255);
        return alpha << 24 | r << 16 | g << 8 | b;
    }

    public static int mix(int a, int b, float much) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int from = a >> shift & 255;
            out |= Math.round(from + ((b >> shift & 255) - from) * much) << shift;
        }
        return out;
    }
}
