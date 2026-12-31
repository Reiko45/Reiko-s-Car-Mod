package com.reiko.cars.client.wrap;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.wrap.View;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Where a wrap's pixels go on one shape of car: a patch of a texture for each face of its bodywork, as fine as the paint under it, and for
 * each texel of that which of the wrap's pixels lands there and what the paint's own picture has under it, so seams and creases still show. It's
 * worked out once for each shape; putting any wrap on that is only looking up colors (see {@link WrapSkin}).
 *
 * <p>Places are in the pixels the models are made in: x to the car's right, y up from the ground, z to its back.
 */
public final class WrapMap {
    /** What a face that's fixed to the body is on, and one that turns with a motorcycle's bars, and one that goes up and down with its front wheel as well, and one on a ready-made car's hood. */
    public static final Object BODY = "body";
    public static final Object BARS = "bars";
    public static final Object LOW = "low";
    public static final Object HOOD = "hood";
    private static final int MOST_ROWS = 4096;
    /** How many texels there should be to a pixel of the model, at least. */
    private static final float FINE = 3.0F;

    /** Faces that are drawn together: what they're on, and whether they're only drawn close to. */
    public record Group(Object on, boolean detail) {
    }

    /** What a wrap's stretched over: half the car's width, its lowest and highest, and its nose and its tail. */
    public record Bounds(float half, float low, float high, float nose, float tail) {
        /** Which pixel of {@code view} a place is on, or past its edge the nearest. */
        public int pixel(View view, float x, float y, float z) {
            float along = (z - nose) / (tail - nose);
            float down = (high - y) / (high - low);
            float across = (x + half) / (2.0F * half);
            float u = switch (view) {
                case LEFT, TOP -> along;
                case RIGHT -> 1.0F - along;
                case FRONT -> 1.0F - across;
                case BACK -> across;
            };
            float v = view == View.TOP ? 1.0F - across : down;
            return view.index(Math.clamp(Mth.floor(u * view.width), 0, view.width - 1), Math.clamp(Mth.floor(v * view.height), 0, view.height - 1));
        }

        /** Where (u, v) of {@code view} is, each from 0 to 1: a place on the flat side of a box round the car. */
        public Vector3f place(View view, float u, float v) {
            float y = Mth.lerp(v, high, low);
            return switch (view) {
                case LEFT -> new Vector3f(-half, y, Mth.lerp(u, nose, tail));
                case RIGHT -> new Vector3f(half, y, Mth.lerp(u, tail, nose));
                case TOP -> new Vector3f(Mth.lerp(v, half, -half), high, Mth.lerp(u, nose, tail));
                case FRONT -> new Vector3f(Mth.lerp(u, half, -half), y, nose);
                case BACK -> new Vector3f(Mth.lerp(u, -half, half), y, tail);
            };
        }
    }

    /** One face on its way in: where its corners are, their places on the paint's picture (in texels), the way it looks, and how it's drawn. */
    private record Face(Group group, View view, float[] corners, float[] uv, float[] vertices, int left, int top, int width, int height, int scale) {
    }

    /** Where a line first meets the bodywork: how far along it, and the wrap's pixel there. */
    public record Hit(float away, View view, int index) {
    }

    final int width;
    final int height;
    final int faces;
    final Bounds bounds;
    /** Each face's corners as the paint's are drawn, eight numbers each: x, y, z in blocks (y down), u, v on the paint's picture, and the normal. */
    final float[] vertices;
    /** What takes a u and a v on the paint's picture to where they are on the wrap's, for each face: how many times, and then how much further. */
    final float[] shifts;
    private final float[] corners;
    private final View[] views;
    /** Where each face's patch is, with a texel's border all round: left, top, width and height; and which of its view's pixels it covers. */
    final int[] patches;
    final int[] covers;
    /** For each texel: the wrap's pixel, or -1 for none; and the color under it, as the picture has it (blue, green, red). */
    final short[] pixels;
    final int[] under;
    private final Map<Group, int[]> groups = new LinkedHashMap<>();
    /** Which of the wrap's pixels are on the car at all. */
    private final BitSet seen = new BitSet(View.PIXELS);

    /** Takes faces with bodywork on them, as {@link Builder#add} was given them, with the side they're seen from; and how big the paint's picture is. */
    public interface FaceTaker {
        void face(Group group, View view, float[] corners, float[] uv, float[] vertices, int width, int height);
    }

    /** Takes a car's faces, one at a time. */
    public static final class Builder {
        private final NativeImage picture;
        private final List<Face> faces = new ArrayList<>();
        private Bounds bounds;

        /** {@code picture} is what the paint's drawn with. */
        public Builder(NativeImage picture, Bounds bounds) {
            this.picture = picture;
            this.bounds = bounds;
        }

        /**
         * A face with bodywork on it. {@code corners}: x, y, z of each corner, with the body where it'd be on an ordinary suspension;
         * {@code uv}: where each is on the picture, in texels; {@code vertices}: how it's drawn, as in {@link WrapMap#vertices} (whatever u and v they have).
         */
        public void add(Group group, float[] corners, float[] uv, float nx, float ny, float nz, float[] vertices) {
            View view = view(corners, nx, ny, nz, bounds);
            if (view == null) {
                return;
            }
            float left = Math.min(Math.min(uv[0], uv[2]), Math.min(uv[4], uv[6]));
            float right = Math.max(Math.max(uv[0], uv[2]), Math.max(uv[4], uv[6]));
            float top = Math.min(Math.min(uv[1], uv[3]), Math.min(uv[5], uv[7]));
            float bottom = Math.max(Math.max(uv[1], uv[3]), Math.max(uv[5], uv[7]));
            int x = Mth.floor(left + 0.01F);
            int y = Mth.floor(top + 0.01F);
            int wide = Math.max(1, Mth.ceil(right - 0.01F) - x);
            int high = Math.max(1, Mth.ceil(bottom - 0.01F) - y);
            // (A plain panel's picture may be only a few texels: then it's made finer.)
            float side = Math.max(length(corners, 0, 1), length(corners, 2, 3));
            float end = Math.max(length(corners, 1, 2), length(corners, 3, 0));
            float texels = Math.max(right - left, bottom - top);
            int scale = Math.clamp(Mth.ceil(Math.max(side, end) * FINE / Math.max(texels, 0.5F) - 0.3F), 1, 16);
            faces.add(new Face(group, view, corners.clone(), uv.clone(), vertices.clone(), x, y, wide * scale, high * scale, scale));
        }

        public WrapMap build() {
            return new WrapMap(this);
        }

        /** Hands on every face that can be seen from some side, for whatever else is to go on them. */
        public void each(FaceTaker taker) {
            faces.forEach(face -> taker.face(face.group, face.view, face.corners, face.uv, face.vertices, picture.getWidth(), picture.getHeight()));
        }
    }

    private static float length(float[] corners, int a, int b) {
        float x = corners[a * 3] - corners[b * 3];
        float y = corners[a * 3 + 1] - corners[b * 3 + 1];
        float z = corners[a * 3 + 2] - corners[b * 3 + 2];
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    /** Which way a face is seen from, or null if it's out of sight from every side: the underneath, or the inside of a truck's bed. */
    @Nullable
    private static View view(float[] corners, float nx, float ny, float nz, Bounds bounds) {
        float x = (corners[0] + corners[3] + corners[6] + corners[9]) / 4.0F;
        float z = (corners[2] + corners[5] + corners[8] + corners[11]) / 4.0F;
        float[] size = new float[3];
        for (int i = 0; i < 3; i++) {
            size[i] = Math.max(Math.max(corners[i], corners[i + 3]), Math.max(corners[i + 6], corners[i + 9]))
                    - Math.min(Math.min(corners[i], corners[i + 3]), Math.min(corners[i + 6], corners[i + 9]));
        }
        float side = Math.abs(nx);
        float end = Math.abs(nz);
        if (ny > side && ny > end) {
            return View.TOP;
        }
        if (ny < -0.86F) {
            return null;
        }
        View outside = x < 0.0F ? View.LEFT : View.RIGHT;
        if (side >= end) {
            // The inside of a side is only wrapped if it's an edge, and goes on from what's on top of it.
            return nx * x >= 0.0F || Math.abs(x) < 1.0F ? nx < 0.0F ? View.LEFT : View.RIGHT : size[1] < 1.6F ? View.TOP : null;
        }
        float along = (z - bounds.nose) / (bounds.tail - bounds.nose);
        if (nz < 0.0F ? along < 0.56F : along > 0.44F) {
            return nz < 0.0F ? View.FRONT : View.BACK;
        }
        return size[0] < 2.6F && Math.abs(x) > bounds.half * 0.55F ? outside : size[1] < 1.6F ? View.TOP : null;
    }

    private WrapMap(Builder builder) {
        this.bounds = builder.bounds;
        List<Face> in = builder.faces;
        long area = in.stream().mapToLong(face -> (face.width + 2L) * (face.height + 2L)).sum();
        this.width = Math.max(area > 500_000 ? 1024 : area > 60_000 ? 512 : 256, in.stream().mapToInt(face -> face.width + 2).max().orElse(0));
        // Tallest first, in rows.
        List<Face> order = new ArrayList<>(in);
        order.sort((a, b) -> b.height - a.height);
        int x = 0;
        int y = 0;
        int row = 0;
        int count = 0;
        int[] places = new int[order.size() * 4];
        for (Face face : order) {
            if (x + face.width + 2 > width) {
                x = 0;
                y += row;
                row = 0;
            }
            if (y + face.height + 2 > MOST_ROWS) {
                break;
            }
            places[count * 4] = x;
            places[count * 4 + 1] = y;
            places[count * 4 + 2] = face.width + 2;
            places[count * 4 + 3] = face.height + 2;
            count++;
            x += face.width + 2;
            row = Math.max(row, face.height + 2);
        }
        this.faces = count;
        this.height = Math.max(1, y + row);
        this.patches = Arrays.copyOf(places, count * 4);
        this.covers = new int[count * 4];
        this.vertices = new float[count * 32];
        this.shifts = new float[count * 4];
        this.corners = new float[count * 12];
        this.views = new View[count];
        this.pixels = new short[width * height];
        this.under = new int[width * height];
        Arrays.fill(pixels, (short) -1);
        Map<Group, List<Integer>> grouped = new LinkedHashMap<>();
        for (int i = 0; i < count; i++) {
            Face face = order.get(i);
            views[i] = face.view;
            System.arraycopy(face.corners, 0, corners, i * 12, 12);
            System.arraycopy(face.vertices, 0, vertices, i * 32, 32);
            for (int c = 0; c < 4; c++) {
                vertices[i * 32 + c * 8 + 3] = face.uv[c * 2] / builder.picture.getWidth();
                vertices[i * 32 + c * 8 + 4] = face.uv[c * 2 + 1] / builder.picture.getHeight();
            }
            shifts[i * 4] = (float) builder.picture.getWidth() * face.scale / width;
            shifts[i * 4 + 1] = (float) builder.picture.getHeight() * face.scale / height;
            shifts[i * 4 + 2] = (patches[i * 4] + 1.0F - face.left * face.scale) / width;
            shifts[i * 4 + 3] = (patches[i * 4 + 1] + 1.0F - face.top * face.scale) / height;
            fill(i, face, builder.picture);
            grouped.computeIfAbsent(face.group, group -> new ArrayList<>()).add(i);
        }
        grouped.forEach((group, list) -> groups.put(group, list.stream().mapToInt(Integer::intValue).toArray()));
    }

    /** Works out which pixel each texel of face {@code i}'s patch is. */
    private void fill(int i, Face face, NativeImage picture) {
        float[] origin = new float[3];
        float[] alongU = new float[3];
        float[] alongV = new float[3];
        int left = patches[i * 4];
        int top = patches[i * 4 + 1];
        covers[i * 4] = covers[i * 4 + 1] = Integer.MAX_VALUE;
        covers[i * 4 + 2] = covers[i * 4 + 3] = -1;
        if (!spread(face, origin, alongU, alongV)) {
            // Edge on to its picture: all of it's whatever's in its middle.
            for (int k = 0; k < 3; k++) {
                origin[k] = (face.corners[k] + face.corners[3 + k] + face.corners[6 + k] + face.corners[9 + k]) / 4.0F;
            }
        }
        for (int v = 0; v < face.height; v++) {
            for (int u = 0; u < face.width; u++) {
                int color = picture.getPixelRGBA(Math.clamp(face.left + u / face.scale, 0, picture.getWidth() - 1), Math.clamp(face.top + v / face.scale, 0, picture.getHeight() - 1));
                if (color >>> 24 < 26) {
                    continue; // cut out of the panel
                }
                float tu = face.left + (u + 0.5F) / face.scale;
                float tv = face.top + (v + 0.5F) / face.scale;
                int pixel = bounds.pixel(face.view, origin[0] + tu * alongU[0] + tv * alongV[0], origin[1] + tu * alongU[1] + tv * alongV[1],
                        origin[2] + tu * alongU[2] + tv * alongV[2]);
                int at = (top + 1 + v) * width + left + 1 + u;
                pixels[at] = (short) pixel;
                under[at] = color & 0xFFFFFF;
                seen.set(pixel);
                int px = (pixel - face.view.start()) % face.view.width;
                int py = (pixel - face.view.start()) / face.view.width;
                covers[i * 4] = Math.min(covers[i * 4], px);
                covers[i * 4 + 1] = Math.min(covers[i * 4 + 1], py);
                covers[i * 4 + 2] = Math.max(covers[i * 4 + 2], px);
                covers[i * 4 + 3] = Math.max(covers[i * 4 + 3], py);
            }
        }
        // Its edges run out a texel all round, so that what's beside it doesn't show at them.
        for (int v = 0; v < face.height + 2; v++) {
            for (int u = 0; u < face.width + 2; u++) {
                if (u == 0 || v == 0 || u == face.width + 1 || v == face.height + 1) {
                    int from = (top + Math.clamp(v, 1, face.height)) * width + left + Math.clamp(u, 1, face.width);
                    int to = (top + v) * width + left + u;
                    pixels[to] = pixels[from];
                    under[to] = under[from];
                }
            }
        }
    }

    /** What turns a place on the picture into one on the car: {@code origin + u * alongU + v * alongV}. False if the face has no width there. */
    private static boolean spread(Face face, float[] origin, float[] alongU, float[] alongV) {
        // Any three corners that aren't in line will do: its picture's flat on it.
        for (int c = 0; c < 4; c++) {
            int a = (c + 1) % 4;
            int b = (c + 3) % 4;
            float u1 = face.uv[a * 2] - face.uv[c * 2];
            float v1 = face.uv[a * 2 + 1] - face.uv[c * 2 + 1];
            float u2 = face.uv[b * 2] - face.uv[c * 2];
            float v2 = face.uv[b * 2 + 1] - face.uv[c * 2 + 1];
            float area = u1 * v2 - u2 * v1;
            if (Math.abs(area) < 0.002F) {
                continue;
            }
            for (int i = 0; i < 3; i++) {
                float p1 = face.corners[a * 3 + i] - face.corners[c * 3 + i];
                float p2 = face.corners[b * 3 + i] - face.corners[c * 3 + i];
                alongU[i] = (p1 * v2 - p2 * v1) / area;
                alongV[i] = (p2 * u1 - p1 * u2) / area;
                origin[i] = face.corners[c * 3 + i] - face.uv[c * 2] * alongU[i] - face.uv[c * 2 + 1] * alongV[i];
            }
            return true;
        }
        return false;
    }

    public Bounds bounds() {
        return bounds;
    }

    /** Whether any of the car's bodywork is under pixel {@code index}. */
    public boolean has(int index) {
        return seen.get(index);
    }

    public Iterable<Group> groups() {
        return groups.keySet();
    }

    int[] faces(Group group) {
        return groups.get(group);
    }

    View view(int face) {
        return views[face];
    }

    /** Where the line from {@code from} along {@code way} first meets the outside of the car, both as it's drawn; or null if it doesn't. */
    @Nullable
    public Hit hit(Vector3f from, Vector3f way) {
        float best = Float.MAX_VALUE;
        int face = -1;
        float[] at = new float[3];
        float[] weights = new float[3];
        for (int i = 0; i < faces; i++) {
            int f = i * 32;
            if (vertices[f + 5] * way.x + vertices[f + 6] * way.y + vertices[f + 7] * way.z >= 0.0F) {
                continue; // it looks the other way
            }
            for (int half = 0; half < 2; half++) {
                int b = half + 1;
                int c = half + 2;
                float away = meet(f, f + b * 8, f + c * 8, from, way, weights);
                if (away >= 0.0F && away < best) {
                    best = away;
                    face = i;
                    for (int k = 0; k < 3; k++) {
                        at[k] = corners[i * 12 + k] * weights[0] + corners[i * 12 + b * 3 + k] * weights[1] + corners[i * 12 + c * 3 + k] * weights[2];
                    }
                }
            }
        }
        return face < 0 ? null : new Hit(best, views[face], bounds.pixel(views[face], at[0], at[1], at[2]));
    }

    /** How far along the line it meets a triangle, or -1; and how much of each corner there is in that place. */
    private float meet(int a, int b, int c, Vector3f from, Vector3f way, float[] weights) {
        float e1x = vertices[b] - vertices[a];
        float e1y = vertices[b + 1] - vertices[a + 1];
        float e1z = vertices[b + 2] - vertices[a + 2];
        float e2x = vertices[c] - vertices[a];
        float e2y = vertices[c + 1] - vertices[a + 1];
        float e2z = vertices[c + 2] - vertices[a + 2];
        float px = way.y * e2z - way.z * e2y;
        float py = way.z * e2x - way.x * e2z;
        float pz = way.x * e2y - way.y * e2x;
        float det = e1x * px + e1y * py + e1z * pz;
        if (Math.abs(det) < 1.0E-9F) {
            return -1.0F;
        }
        float tx = from.x - vertices[a];
        float ty = from.y - vertices[a + 1];
        float tz = from.z - vertices[a + 2];
        float u = (tx * px + ty * py + tz * pz) / det;
        float qx = ty * e1z - tz * e1y;
        float qy = tz * e1x - tx * e1z;
        float qz = tx * e1y - ty * e1x;
        float v = (way.x * qx + way.y * qy + way.z * qz) / det;
        if (u < 0.0F || v < 0.0F || u + v > 1.0F) {
            return -1.0F;
        }
        weights[0] = 1.0F - u - v;
        weights[1] = u;
        weights[2] = v;
        return (e2x * qx + e2y * qy + e2z * qz) / det;
    }
}
