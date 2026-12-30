package com.reiko.cars.client.plating;

import com.reiko.cars.client.composite.WeaveArt;
import com.reiko.cars.client.paint.PaintShine;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.EngravingPattern;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.wheels.WheelLetters;
import java.util.Arrays;
import java.util.BitSet;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Works a part's picture over into what it's like plated: gray, for the metal's color to go on, and any other color on its edges or in its
 * engraving by itself, to go over that. Its texture's cut up every which way, so each texel's asked where on the part it is. What's cut
 * runs straight on from one panel to the next, seen square on from whichever of six sides it looks most to.
 */
public final class PlateArt {
    /** How much of the light there is on a part that's bare metal by the time it's gray: about as much as on the paint of one that takes some. */
    private static final float BRIGHT = 0.9F;
    /** The most squares across, looked at from one side. */
    private static final int MOST_CELLS = 340;

    /**
     * @param metal the part's picture in gray, as ABGR texels
     * @param inlay what else is on it, clear where there's nothing; null for nothing at all
     * @param faces which of its faces are plated: the rest are as they were
     */
    public record Art(int width, int height, int[] metal, @Nullable int[] inlay, BitSet faces) {
        /** (There's only ever one of each, and it'd take a while to go over every texel.) */
        @Override
        public boolean equals(Object other) {
            return this == other;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    private final PartMesh mesh;
    private final boolean mirrored;
    private final int width;
    private final int height;
    private final int[] texels;
    private final Plating look;
    private final BitSet faces;

    // For each texel: where it is on the part, in the model's pixels, and which side it looks to (-1 for none).
    private final float[] at;
    private final byte[] side;
    private final Side[] sides = new Side[6];

    private PlateArt(PartMesh mesh, boolean mirrored, int width, int height, int[] texels, Plating look, BitSet faces) {
        this.mesh = mesh;
        this.mirrored = mirrored;
        this.width = width;
        this.height = height;
        this.texels = texels;
        this.look = look;
        this.faces = faces;
        this.at = new float[width * height * 3];
        this.side = new byte[width * height];
    }

    /** {@code mesh}, whose picture is {@code texels}, in {@code plating}; {@code mirrored} if it's going to be seen that way, so it doesn't read backwards. */
    public static Art of(PartMesh mesh, @Nullable CustomPart part, boolean mirrored, int width, int height, int[] texels, Plating plating) {
        BitSet faces = plated(mesh, width, height, texels);
        PlateArt art = new PlateArt(mesh, mirrored, width, height, texels, plating.look(), faces);
        art.place();
        art.sides(part);
        return art.draw();
    }

    /** The same picture as the cloth it's made of: the threads that go along it for {@link Art#metal}, and those across them for {@link Art#inlay}. */
    public static Art of(PartMesh mesh, @Nullable CustomPart part, boolean mirrored, int width, int height, int[] texels, Composite cloth) {
        PlateArt art = new PlateArt(mesh, mirrored, width, height, texels, Plating.POLISHED, plated(mesh, width, height, texels));
        art.place();
        art.sides(part);
        return art.weave(cloth);
    }

    private Art weave(Composite cloth) {
        int[] along = texels.clone();
        int[] across = new int[texels.length];
        float dark = WeaveArt.dark(cloth);
        int thread = WeaveArt.across(cloth);
        for (int i = 0; i < texels.length; i++) {
            int texel = texels[i];
            if (side[i] < 0 || texel >>> 24 == 0) {
                continue;
            }
            float light = (0.3F * (texel & 255) + 0.59F * (texel >> 8 & 255) + 0.11F * (texel >> 16 & 255)) / 255.0F;
            Side one = sides[side[i]];
            if (one == null) {
                along[i] = gray(texel, light * dark * 0.9F);
                continue;
            }
            // (From the middle of it, so that it's the same on both sides of a car.)
            float u = one.u(at, i * 3) - (one.left + one.right) / 2.0F;
            float v = one.v(at, i * 3) - (one.top + one.bottom) / 2.0F;
            float woven = WeaveArt.at(cloth, u, v);
            float dry = WeaveArt.dry(cloth, u, v);
            if (dry >= 1.5F) {
                along[i] = gray(texel, light * (dark > 0.6F ? 0.35F : 0.85F));
            } else if (dry > WeaveArt.grain(i)) {
                along[i] = gray(texel, light * (dark > 0.6F ? 0.72F : 0.62F) * (0.7F + 0.3F * Math.abs(woven)));
            } else if (woven < 0.0F) {
                along[i] = gray(texel, light * dark);
                across[i] = tint(thread, light * -woven);
            } else {
                along[i] = gray(texel, light * dark * woven);
            }
        }
        return new Art(width, height, along, across, faces);
    }

    // ---- what of it's metal ----

    /** Which faces are: its painted ones; or if it hasn't any, those whose picture's of something like steel. */
    public static BitSet plated(PartMesh mesh, int width, int height, int[] texels) {
        BitSet out = new BitSet(mesh.faces);
        for (int face = 0; face < mesh.faces; face++) {
            out.set(face, mesh.bone(face) == PartMesh.BODY || mesh.bone(face) == PartMesh.MOVE_PAINT);
        }
        if (!out.isEmpty()) {
            return out;
        }
        float all = 0.0F;
        float[] size = new float[mesh.faces];
        float[] color = new float[mesh.faces];
        float[] light = new float[mesh.faces];
        for (int face = 0; face < mesh.faces; face++) {
            if (mesh.bone(face) != PartMesh.TRIM && mesh.bone(face) != PartMesh.MOVE) {
                continue;
            }
            int[] box = box(mesh, face, width, height);
            int count = 0;
            for (int y = box[1]; y < box[3]; y++) {
                for (int x = box[0]; x < box[2]; x++) {
                    int texel = texels[y * width + x];
                    if (texel >>> 24 < 250) {
                        continue;
                    }
                    int most = Math.max(texel & 255, Math.max(texel >> 8 & 255, texel >> 16 & 255));
                    int least = Math.min(texel & 255, Math.min(texel >> 8 & 255, texel >> 16 & 255));
                    color[face] += most == 0 ? 0.0F : (float) (most - least) / most;
                    light[face] += most;
                    count++;
                }
            }
            if (count > 0) {
                size[face] = area(mesh, face);
                color[face] /= count;
                light[face] /= count;
                all += size[face];
            }
        }
        // Bright steel, if there's enough of it; or dark iron; or whatever there is.
        float[][] tries = {{0.17F, 100.0F, 0.22F}, {0.22F, 52.0F, 0.12F}, {2.0F, 0.0F, 0.0F}};
        for (float[] each : tries) {
            float found = 0.0F;
            out.clear();
            for (int face = 0; face < mesh.faces; face++) {
                if (size[face] > 0.0F && color[face] <= each[0] && light[face] >= each[1]) {
                    out.set(face);
                    found += size[face];
                }
            }
            if (found > all * each[2]) {
                return out;
            }
        }
        return out;
    }

    private static float area(PartMesh mesh, int face) {
        float[] c = mesh.corners;
        int f = face * 12;
        float ax = c[f + 6] - c[f];
        float ay = c[f + 7] - c[f + 1];
        float az = c[f + 8] - c[f + 2];
        float bx = c[f + 9] - c[f + 3];
        float by = c[f + 10] - c[f + 4];
        float bz = c[f + 11] - c[f + 5];
        return Mth.sqrt(Mth.square(ay * bz - az * by) + Mth.square(az * bx - ax * bz) + Mth.square(ax * by - ay * bx)) / 2.0F + 1.0E-3F;
    }

    /** The texels a face covers: from the left and the top, to the right and the bottom, and at least one. */
    private static int[] box(PartMesh mesh, int face, int width, int height) {
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, 0.0F, 0.0F};
        for (int i = 0; i < 4; i++) {
            float u = mesh.uvs[face * 8 + i * 2];
            float v = mesh.uvs[face * 8 + i * 2 + 1];
            box[0] = Math.min(box[0], u);
            box[1] = Math.min(box[1], v);
            box[2] = Math.max(box[2], u);
            box[3] = Math.max(box[3], v);
        }
        int left = Mth.clamp(Mth.floor(box[0]), 0, width - 1);
        int top = Mth.clamp(Mth.floor(box[1]), 0, height - 1);
        return new int[] {left, top, Mth.clamp(Mth.ceil(box[2]), left + 1, width), Mth.clamp(Mth.ceil(box[3]), top + 1, height)};
    }

    // ---- where each texel is ----

    /** Something done at a place inside a triangle: how much of each of its corners there is there. */
    private interface Inside {
        void at(int x, int y, float a, float b, float c);
    }

    /** Goes over the whole squares whose middles are in a triangle, or no more than {@code slack} outside it. */
    private static void fill(float ax, float ay, float bx, float by, float cx, float cy, int width, int height, float slack, Inside each) {
        float twice = (bx - ax) * (cy - ay) - (cx - ax) * (by - ay);
        if (Math.abs(twice) < 1.0E-5F) {
            return;
        }
        int x0 = Math.max(0, Mth.floor(Math.min(ax, Math.min(bx, cx)) - slack));
        int y0 = Math.max(0, Mth.floor(Math.min(ay, Math.min(by, cy)) - slack));
        int x1 = Math.min(width - 1, Mth.ceil(Math.max(ax, Math.max(bx, cx)) + slack));
        int y1 = Math.min(height - 1, Mth.ceil(Math.max(ay, Math.max(by, cy)) + slack));
        float ab = slack * Mth.sqrt(Mth.square(bx - ax) + Mth.square(by - ay)) / Math.abs(twice);
        float bc = slack * Mth.sqrt(Mth.square(cx - bx) + Mth.square(cy - by)) / Math.abs(twice);
        float ca = slack * Mth.sqrt(Mth.square(ax - cx) + Mth.square(ay - cy)) / Math.abs(twice);
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                float px = x + 0.5F;
                float py = y + 0.5F;
                float c = ((bx - ax) * (py - ay) - (px - ax) * (by - ay)) / twice;
                float b = ((px - ax) * (cy - ay) - (cx - ax) * (py - ay)) / twice;
                float a = 1.0F - b - c;
                if (a >= -bc - 1.0E-4F && b >= -ca - 1.0E-4F && c >= -ab - 1.0E-4F) {
                    each.at(x, y, a, b, c);
                }
            }
        }
    }

    private int sideOf(int face) {
        float x = mesh.normals[face * 3];
        float y = mesh.normals[face * 3 + 1];
        float z = mesh.normals[face * 3 + 2];
        float ax = Math.abs(x);
        float ay = Math.abs(y);
        float az = Math.abs(z);
        return ay >= ax && ay >= az ? y > 0.0F ? 2 : 3 : ax >= az ? x > 0.0F ? 0 : 1 : z > 0.0F ? 4 : 5;
    }

    private void place() {
        Arrays.fill(side, (byte) -1);
        float[] c = mesh.corners;
        float[] uv = mesh.uvs;
        // First what's well inside a face, and then round the edges of it.
        for (float slack = 0.0F; slack < 1.5F; slack += 0.72F) {
            for (int face = faces.nextSetBit(0); face >= 0; face = faces.nextSetBit(face + 1)) {
                byte looks = (byte) sideOf(face);
                for (int half = 0; half < 2; half++) {
                    int p = 0;
                    int q = half + 1;
                    int r = half + 2;
                    int f = face * 12;
                    int g = face * 8;
                    fill(uv[g + p * 2], uv[g + p * 2 + 1], uv[g + q * 2], uv[g + q * 2 + 1], uv[g + r * 2], uv[g + r * 2 + 1], width, height, slack, (x, y, i, j, k) -> {
                        int texel = y * width + x;
                        if (side[texel] < 0) {
                            side[texel] = looks;
                            for (int axis = 0; axis < 3; axis++) {
                                at[texel * 3 + axis] = i * c[f + p * 3 + axis] + j * c[f + q * 3 + axis] + k * c[f + r * 3 + axis];
                            }
                        }
                    });
                }
            }
        }
    }

    // ---- as it looks from each side ----

    /** What can be seen of it from one side: how it lies there, across and down, in squares. */
    private static final class Side {
        /** Which way's across, and which way's down: the axis, and 1 or -1. */
        int acrossAxis;
        float acrossWay;
        int downAxis;
        float downWay;
        float left = Float.MAX_VALUE;
        float top = Float.MAX_VALUE;
        float right = -Float.MAX_VALUE;
        float bottom = -Float.MAX_VALUE;
        float cell;
        int columns;
        int rows;
        /** How far each square is from the nearest place there's none of it, in the model's pixels; and the most of that round about. */
        float[] deep;
        float[] room;
        int covered;

        // Where the engraving goes.
        float middleU;
        float middleV;
        boolean upright;
        float once;
        boolean words;
        float wordsU;
        float wordsV;
        float letter;

        float u(float[] at, int i) {
            return at[i + acrossAxis] * acrossWay;
        }

        float v(float[] at, int i) {
            return at[i + downAxis] * downWay;
        }

        int index(float u, float v) {
            int x = Mth.clamp((int) ((u - left) / cell), 0, columns - 1);
            int y = Mth.clamp((int) ((v - top) / cell), 0, rows - 1);
            return y * columns + x;
        }
    }

    private void sides(@Nullable CustomPart part) {
        boolean behind = part != null && (part.kind() == PartKind.REAR || part.kind() == PartKind.REAR_BUMPER || part.kind() == PartKind.SPOILER || part.kind() == PartKind.TAILLIGHTS);
        for (int which = 0; which < 6; which++) {
            Side one = new Side();
            boolean plus = which % 2 == 0;
            // From outside, with up at the top; and from over a hood, as whoever's standing before the car sees it.
            if (which < 2) {
                one.acrossAxis = 2;
                one.acrossWay = plus ? -1.0F : 1.0F;
                one.downAxis = 1;
                one.downWay = -1.0F;
            } else if (which < 4) {
                one.acrossAxis = 0;
                one.acrossWay = behind == plus ? 1.0F : -1.0F;
                one.downAxis = 2;
                one.downWay = behind ? 1.0F : -1.0F;
            } else {
                one.acrossAxis = 0;
                one.acrossWay = plus ? 1.0F : -1.0F;
                one.downAxis = 1;
                one.downWay = -1.0F;
            }
            if (mirrored) {
                one.acrossWay = -one.acrossWay;
            }
            for (int face = faces.nextSetBit(0); face >= 0; face = faces.nextSetBit(face + 1)) {
                for (int i = 0; sideOf(face) == which && i < 4; i++) {
                    float u = one.u(mesh.corners, face * 12 + i * 3);
                    float v = one.v(mesh.corners, face * 12 + i * 3);
                    one.left = Math.min(one.left, u);
                    one.right = Math.max(one.right, u);
                    one.top = Math.min(one.top, v);
                    one.bottom = Math.max(one.bottom, v);
                }
            }
            if (one.right - one.left < 0.2F || one.bottom - one.top < 0.2F) {
                continue;
            }
            one.cell = Math.max(0.25F, Math.max(one.right - one.left, one.bottom - one.top) / MOST_CELLS);
            one.columns = Mth.ceil((one.right - one.left) / one.cell);
            one.rows = Mth.ceil((one.bottom - one.top) / one.cell);
            boolean[] there = new boolean[one.columns * one.rows];
            for (int face = faces.nextSetBit(0); face >= 0; face = faces.nextSetBit(face + 1)) {
                if (sideOf(face) == which) {
                    float[] u = new float[4];
                    float[] v = new float[4];
                    for (int i = 0; i < 4; i++) {
                        u[i] = (one.u(mesh.corners, face * 12 + i * 3) - one.left) / one.cell;
                        v[i] = (one.v(mesh.corners, face * 12 + i * 3) - one.top) / one.cell;
                    }
                    for (int half = 0; half < 2; half++) {
                        fill(u[0], v[0], u[half + 1], v[half + 1], u[half + 2], v[half + 2], one.columns, one.rows, 0.8F, (x, y, a, b, c) -> there[y * one.columns + x] = true);
                    }
                }
            }
            for (boolean each : there) {
                one.covered += each ? 1 : 0;
            }
            one.deep = depths(there, one.columns, one.rows, one.cell);
            if (look.edges() != null) {
                one.room = around(one.deep, one.columns, one.rows, Math.round(edge() * 2.6F / one.cell));
            }
            if (look.engraving() != null) {
                engrave(one, there);
            }
            sides[which] = one;
        }
    }

    /** How far each square that's {@code there} is from the nearest that isn't, or from the outside. */
    private static float[] depths(boolean[] there, int columns, int rows, float cell) {
        float[] out = new float[there.length];
        float slant = 1.4142F;
        for (int pass = 0; pass < 2; pass++) {
            for (int n = 0; n < there.length; n++) {
                int i = pass == 0 ? n : there.length - 1 - n;
                if (!there[i]) {
                    continue;
                }
                int x = i % columns;
                int y = i / columns;
                int back = pass == 0 ? -1 : 1;
                float least = pass == 0 ? Float.MAX_VALUE : out[i];
                least = Math.min(least, depth(out, columns, rows, x + back, y) + 1.0F);
                least = Math.min(least, depth(out, columns, rows, x, y + back) + 1.0F);
                least = Math.min(least, depth(out, columns, rows, x - 1, y + back) + slant);
                least = Math.min(least, depth(out, columns, rows, x + 1, y + back) + slant);
                out[i] = least;
            }
        }
        for (int i = 0; i < out.length; i++) {
            out[i] *= cell;
        }
        return out;
    }

    private static float depth(float[] depths, int columns, int rows, int x, int y) {
        return x < 0 || y < 0 || x >= columns || y >= rows ? 0.0F : depths[y * columns + x];
    }

    /** The most there is within {@code reach} squares of each. */
    private static float[] around(float[] in, int columns, int rows, int reach) {
        float[] across = new float[in.length];
        float[] out = new float[in.length];
        for (int i = 0; i < in.length; i++) {
            int x = i % columns;
            for (int j = Math.max(-reach, -x); j <= reach && x + j < columns; j++) {
                across[i] = Math.max(across[i], in[i + j]);
            }
        }
        for (int i = 0; i < in.length; i++) {
            int y = i / columns;
            for (int j = Math.max(-reach, -y); j <= reach && y + j < rows; j++) {
                out[i] = Math.max(out[i], across[i + j * columns]);
            }
        }
        return out;
    }

    /** How wide the metal along its edges is: a bit wider on something big. */
    private float edge() {
        float big = 0.0F;
        for (int i = 0; i < 3; i++) {
            big = Math.max(big, mesh.max[i] - mesh.min[i]);
        }
        return Mth.clamp(big * 0.03F, 0.42F, 0.95F);
    }

    // ---- the engraving ----

    /** Works out where on {@code one} side the engraving goes. */
    private void engrave(Side one, boolean[] there) {
        Engraving engraving = look.engraving();
        int deepest = deepest(one, one.deep);
        one.middleU = (one.left + one.right) / 2.0F;
        one.middleV = (one.top + one.bottom) / 2.0F;
        if (!engraving.words().isEmpty()) {
            lay(one, there, engraving.words());
        }
        float[] free = one.deep;
        if (one.words && engraving.place() == Engraving.Place.ONCE) {
            // It goes in what room the words have left.
            boolean[] left = there.clone();
            for (int i = 0; i < left.length; i++) {
                left[i] &= !isByWords(one, one.left + (i % one.columns + 0.5F) * one.cell, one.top + (i / one.columns + 0.5F) * one.cell, engraving.words());
            }
            free = depths(left, one.columns, one.rows, one.cell);
            deepest = deepest(one, free);
        }
        float room = free[deepest];
        if (engraving.place() == Engraving.Place.ONCE) {
            one.middleU = one.left + (deepest % one.columns + 0.5F) * one.cell;
            one.middleV = one.top + (deepest / one.columns + 0.5F) * one.cell;
            one.once = room < 1.0F ? 0.0F : room * 1.75F * (0.46F + 0.18F * engraving.size());
        } else if (engraving.place() == Engraving.Place.BAND) {
            one.upright = one.bottom - one.top > one.right - one.left;
            if (one.upright) {
                one.middleU = one.left + (deepest % one.columns + 0.5F) * one.cell;
            } else {
                one.middleV = one.top + (deepest / one.columns + 0.5F) * one.cell;
            }
        }
    }

    /** The square with the most room round it: of those that have about as much, the one nearest the middle. */
    private static int deepest(Side one, float[] deep) {
        int best = 0;
        float most = -1.0F;
        for (int i = 0; i < deep.length; i++) {
            float off = Math.abs((i % one.columns + 0.5F) / one.columns - 0.5F) + Math.abs((i / one.columns + 0.5F) / one.rows - 0.5F);
            float much = deep[i] * (1.0F - 0.25F * off);
            if (much > most) {
                most = much;
                best = i;
            }
        }
        return best;
    }

    /** Finds where {@code words} go in the biggest letters there's room for. */
    private void lay(Side one, boolean[] there, String words) {
        int[] sums = new int[(one.columns + 1) * (one.rows + 1)];
        for (int y = 0; y < one.rows; y++) {
            for (int x = 0; x < one.columns; x++) {
                sums[(y + 1) * (one.columns + 1) + x + 1] = sums[y * (one.columns + 1) + x + 1] + sums[(y + 1) * (one.columns + 1) + x] - sums[y * (one.columns + 1) + x]
                        + (there[y * one.columns + x] ? 1 : 0);
            }
        }
        float shape = (float) (WheelLetters.width(words) + 2) / (WheelLetters.HEIGHT + 2);
        float most = Math.min(Math.min(one.bottom - one.top, (one.right - one.left) / shape), 13.0F * (0.5F + 0.17F * look.engraving().size()));
        int step = Math.max(1, Math.max(one.columns, one.rows) / 70);
        for (float high = most; high > 1.1F; high *= 0.88F) {
            int tall = Math.round(high / one.cell);
            int wide = Math.round(high * shape / one.cell);
            float best = Float.MAX_VALUE;
            for (int y = 0; y + tall <= one.rows; y += step) {
                for (int x = 0; x + wide <= one.columns; x += step) {
                    int[] row = {y * (one.columns + 1), (y + tall) * (one.columns + 1)};
                    int inside = sums[row[1] + x + wide] - sums[row[0] + x + wide] - sums[row[1] + x] + sums[row[0] + x];
                    float off = Math.abs(x + wide / 2.0F - one.columns / 2.0F) + Math.abs(y + tall / 2.0F - one.rows / 2.0F);
                    if (inside >= tall * wide * 0.985F && off < best) {
                        best = off;
                        one.words = true;
                        one.letter = high / (WheelLetters.HEIGHT + 2);
                        one.wordsU = one.left + (x + wide / 2.0F) * one.cell;
                        one.wordsV = one.top + (y + tall / 2.0F) * one.cell;
                    }
                }
            }
            if (one.words) {
                return;
            }
        }
    }

    /** Whether there's a word at (u, v), or within a letter's line of one. */
    private static boolean isByWords(Side one, float u, float v, String words) {
        return one.words && Math.abs(u - one.wordsU) < (WheelLetters.width(words) / 2.0F + 1.6F) * one.letter && Math.abs(v - one.wordsV) < (WheelLetters.HEIGHT / 2.0F + 1.6F) * one.letter;
    }

    /** Whether it's cut at (u, v) on {@code one} side. */
    private boolean isCut(Side one, float u, float v) {
        Engraving engraving = look.engraving();
        String words = engraving.words();
        if (isByWords(one, u, v, words)) {
            return WheelLetters.is(words, Mth.floor((u - one.wordsU) / one.letter + WheelLetters.width(words) / 2.0F), Mth.floor((v - one.wordsV) / one.letter + WheelLetters.HEIGHT / 2.0F));
        }
        float half = EngravingPattern.SIZE / 2.0F;
        float across = engraving.place() == Engraving.Place.ONCE ? one.once : engraving.across();
        if (across <= 0.0F) {
            return false;
        }
        float x = (u - one.middleU) / across * EngravingPattern.SIZE;
        float y = (v - one.middleV) / across * EngravingPattern.SIZE;
        if (engraving.place() == Engraving.Place.ONCE && (Math.abs(x) >= half || Math.abs(y) >= half)) {
            return false;
        }
        if (engraving.place() == Engraving.Place.BAND) {
            float off = Math.abs(one.upright ? x : y);
            if (off >= half) {
                return off >= half + 1.5F && off < half + 3.0F; // (a line along each side of it)
            }
        }
        return engraving.pattern().is(Mth.floor(x + half), Mth.floor(y + half));
    }

    /** How wide one square of what's cut there is. */
    private float square(Side one) {
        return (look.engraving().place() == Engraving.Place.ONCE ? one.once : look.engraving().across()) / EngravingPattern.SIZE;
    }

    // ---- drawing it ----

    private Art draw() {
        int[] metal = texels.clone();
        boolean filled = look.edges() != null || look.engraving() != null && look.engraving().fill() != Engraving.Fill.BARE;
        int[] inlay = filled ? new int[texels.length] : null;
        boolean bare = mesh.bone(Math.max(0, faces.nextSetBit(0))) != PartMesh.BODY && mesh.bone(Math.max(0, faces.nextSetBit(0))) != PartMesh.MOVE_PAINT;
        float usual = bare ? usual() : BRIGHT;
        int haze = look.haze();
        Plating.Metal trim = look.edges();
        int trimmed = trim == null ? 0 : PaintShine.metal(trim.rgb, 1.0F);
        Engraving engraving = look.engraving();
        int fill = engraving == null ? 0 : fill(engraving);
        float wobble = engraving == null || engraving.cut() >= 75 ? 0.0F : engraving.cut() >= 45 ? 0.45F : 1.15F;
        float edge = edge();
        for (int i = 0; i < texels.length; i++) {
            Side one = side[i] < 0 ? null : sides[side[i]];
            int texel = texels[i];
            if (side[i] < 0 || texel >>> 24 == 0) {
                continue;
            }
            float light = (0.3F * (texel & 255) + 0.59F * (texel >> 8 & 255) + 0.11F * (texel >> 16 & 255)) / 255.0F;
            light = Mth.clamp(light / usual * BRIGHT, 0.0F, 1.0F);
            if (one == null) { // (a sliver too thin to do anything with)
                metal[i] = gray(texel, light);
                continue;
            }
            float u = one.u(at, i * 3);
            float v = one.v(at, i * 3);
            if (look.sheen() == Plating.Sheen.BRUSHED) {
                boolean along = one.right - one.left >= one.bottom - one.top;
                float line = along ? v : u;
                float run = along ? u : v;
                light *= 0.8F + 0.26F * noise(line * 6.0F, run * 0.35F, 5) + 0.1F * hash(Mth.floor(line * 9.0F), Mth.floor(run * 0.6F), 9);
            }
            if (haze > 0) {
                float cloud = 0.6F * noise(u * 0.55F, v * 0.55F, 3) + 0.4F * noise(u * 1.9F, v * 1.9F, 4);
                light *= 1.0F - (haze == 1 ? 0.3F : 0.62F) * Mth.clamp((cloud - 0.32F) * 2.2F, 0.0F, 1.0F);
                float scratch = noise((u + v * 0.35F) * 0.5F, (v - u * 0.35F) * 9.0F, 7);
                light *= scratch > (haze == 1 ? 0.88F : 0.8F) ? 0.78F : 1.0F;
            }
            metal[i] = gray(texel, light);
            boolean onEdge = false;
            if (trim != null) {
                int here = one.index(u, v);
                onEdge = one.deep[here] <= edge && one.room[here] > edge * 1.7F;
                if (onEdge) {
                    float line = one.deep[here] > edge - one.cell * 1.2F ? 0.62F : 1.0F; // (a fine line where one metal stops and the other starts)
                    inlay[i] = tint(trimmed, light * line);
                }
            }
            if (engraving != null && !onEdge) {
                float square = square(one);
                if (wobble > 0.0F) {
                    u += (noise(v * 0.9F, u * 0.9F, 11) - 0.5F) * 2.4F * wobble * square;
                    v += (noise(u * 0.9F, v * 0.9F, 13) - 0.5F) * 2.4F * wobble * square;
                }
                float step = Math.max(0.24F, square * 0.75F);
                boolean cut = isCut(one, u, v);
                boolean before = isCut(one, u - step, v - step);
                if (cut) {
                    float deep = before ? 0.5F : 0.3F; // (its near wall is in its own shadow)
                    if (inlay != null && engraving.fill() != Engraving.Fill.BARE) {
                        inlay[i] = tint(fill, light * (before ? 1.0F : 0.72F));
                    }
                    metal[i] = gray(texel, light * (isCut(one, u + step, v + step) ? deep : 0.85F));
                } else if (before) {
                    metal[i] = gray(texel, Math.min(1.0F, light * 1.16F));
                }
            }
        }
        return new Art(width, height, metal, inlay, faces);
    }

    /** How light its bare metal is, most of the time. */
    private float usual() {
        double sum = 0.0;
        int count = 0;
        for (int i = 0; i < texels.length; i++) {
            if (side[i] >= 0 && texels[i] >>> 24 > 250) {
                float light = (0.3F * (texels[i] & 255) + 0.59F * (texels[i] >> 8 & 255) + 0.11F * (texels[i] >> 16 & 255)) / 255.0F;
                if (light > 0.12F) {
                    sum += light;
                    count++;
                }
            }
        }
        return count == 0 ? BRIGHT : (float) Math.max(0.16, sum / count * 1.12);
    }

    private static int fill(Engraving engraving) {
        int rgb = Plating.fillColor(engraving);
        return switch (engraving.fill()) {
            case GOLD, SILVER -> PaintShine.metal(rgb, 1.0F);
            default -> rgb;
        };
    }

    private static int gray(int texel, float light) {
        int much = Mth.clamp((int) (light * 255.0F), 0, 255);
        return texel & 0xFF000000 | much << 16 | much << 8 | much;
    }

    /** {@code rgb} lit, as an ABGR texel. */
    private static int tint(int rgb, float light) {
        light = Math.min(1.0F, light / BRIGHT);
        return 0xFF000000 | (int) ((rgb & 255) * light) << 16 | (int) ((rgb >> 8 & 255) * light) << 8 | (int) ((rgb >> 16 & 255) * light);
    }

    private static float noise(float x, float y, int seed) {
        int x0 = Mth.floor(x);
        int y0 = Mth.floor(y);
        float tx = x - x0;
        float ty = y - y0;
        tx = tx * tx * (3.0F - 2.0F * tx);
        ty = ty * ty * (3.0F - 2.0F * ty);
        return Mth.lerp(ty, Mth.lerp(tx, hash(x0, y0, seed), hash(x0 + 1, y0, seed)), Mth.lerp(tx, hash(x0, y0 + 1, seed), hash(x0 + 1, y0 + 1, seed)));
    }

    private static float hash(int x, int y, int seed) {
        long h = x * 0xC2B2AE3D27D4EB4FL + y * 0x165667B19E3779F9L + seed * 0x27D4EB2F165667C5L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }
}
