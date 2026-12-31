package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * A livery painted on one look of custom car: a texture of its own, and the bodywork's faces that have any of it on them, to draw
 * over the car's paint.
 *
 * <p>The parts' own pictures won't do for this: panels that are the same share their texels there, and a stripe crosses each of them
 * somewhere else. So every face gets a patch to itself, as fine as its picture is, and each texel is asked of {@link LiveryPaint} for
 * the place on the car it lands on. What the picture has there shades it, so seams and creases still show.
 */
final class LiverySkin {
    private static final int WIDTH = 512;
    private static final int MOST_ROWS = 4096;
    /** How finely the search for somewhere to put the race number looks at the sides, in squares to a pixel. */
    private static final int FINE = 2;
    private static int made;

    final ResourceLocation texture;
    /** The faces with some on them: those always drawn, and those only drawn close to. */
    final CustomCarModel.Faces[] faces = {new CustomCarModel.Faces(), new CustomCarModel.Faces()};
    /** The same, for what's on something that opens. */
    final Map<Leaf, CustomCarModel.Faces[]> leaves = new LinkedHashMap<>();
    /** The ones that turn with a motorcycle's bars. */
    final CustomCarModel.Faces turning = new CustomCarModel.Faces();
    /** And of those, the ones that go up and down with its front wheel. */
    final CustomCarModel.Faces low = new CustomCarModel.Faces();

    /** One face, and what turns a texel of its picture into a place on the car: {@code at = origin + u * alongU + v * alongV}. */
    private static final class Patch {
        Piece piece;
        int face;
        /** Its corners in the car's texture, and the smallest texels it covers there. */
        final float[] uv = new float[8];
        int left;
        int top;
        int width;
        int height;
        final float[] origin = new float[3];
        final float[] alongU = new float[3];
        final float[] alongV = new float[3];

        void at(float u, float v, float[] out) {
            for (int i = 0; i < 3; i++) {
                out[i] = origin[i] + u * alongU[i] + v * alongV[i];
            }
        }
    }

    LiverySkin(Layout layout, CustomLook.Sheets sheets, NativeImage picture, Livery livery) {
        List<Patch> patches = new ArrayList<>();
        // What's in front of the paint on its sides (wood, chrome, glass) matters only to where there's room for a number.
        List<Patch> trim = new ArrayList<>();
        boolean looks = livery.number() > 0 || Lettering.of(layout) != null;
        for (Piece piece : layout.pieces) {
            // (A motorcycle's tank is most of its bodywork.)
            if (piece.slot != null && piece.wheel < 0 && (piece.slot.kind.group == PartKind.Group.EXTERIOR || layout.frame.bike && piece.slot == PartSlot.FUEL_TANK)) {
                boolean rusty = layout.build.get(piece.slot).rust() > Rust.CLEAN || piece.fitted != null && piece.fitted.isBare(); // paint won't stick to it
                for (int face = 0; face < piece.mesh.faces; face++) {
                    boolean painted = piece.mesh.bone(face) == PartMesh.BODY && !rusty;
                    if ((painted || looks && Math.abs(piece.normalX(face)) > 0.6F) && !layout.hides(piece, face)) {
                        Patch patch = patch(layout, piece, face, sheets.of(piece, CustomLook.coats(Rust.CLEAN, piece, face).getFirst()));
                        if (patch != null) {
                            (painted ? patches : trim).add(patch);
                        }
                    }
                }
            }
        }
        LiveryPaint paint = new LiveryPaint(layout, livery);
        if (looks) {
            findNumber(layout, picture, patches, trim, paint);
        }

        // Paint each face, keep the ones that got any, and pack those into rows as they come.
        int[][] painted = new int[patches.size()][];
        int[] places = new int[patches.size() * 2];
        int x = 0;
        int y = 0;
        int row = 0;
        for (int i = 0; i < painted.length; i++) {
            Patch patch = patches.get(i);
            int[] texels = paint(layout, picture, patch, paint);
            if (texels == null) {
                continue;
            }
            if (x + patch.width + 2 > WIDTH) {
                x = 0;
                y += row;
                row = 0;
            }
            if (y + patch.height + 2 > MOST_ROWS) {
                break;
            }
            painted[i] = texels;
            places[i * 2] = x + 1;
            places[i * 2 + 1] = y + 1;
            x += patch.width + 2;
            row = Math.max(row, patch.height + 2);
        }
        int height = Math.max(1, y + row);
        NativeImage image = new NativeImage(WIDTH, height, true);
        float[] corner = new float[3];
        float[] face = new float[32];
        for (int i = 0; i < painted.length; i++) {
            if (painted[i] == null) {
                continue;
            }
            Patch patch = patches.get(i);
            int left = places[i * 2];
            int top = places[i * 2 + 1];
            // Its edges run out a texel all round, as on the car's own texture.
            for (int v = -1; v <= patch.height; v++) {
                for (int u = -1; u <= patch.width; u++) {
                    image.setPixelRGBA(left + u, top + v, painted[i][Math.clamp(v, 0, patch.height - 1) * patch.width + Math.clamp(u, 0, patch.width - 1)]);
                }
            }
            Piece piece = patch.piece;
            for (int c = 0; c < 4; c++) {
                layout.corner(piece, patch.face, c, corner);
                CustomCarModel.vertex(face, c, corner[0], corner[1], corner[2], (left + patch.uv[c * 2] - patch.left) / WIDTH,
                        (top + patch.uv[c * 2 + 1] - patch.top) / height, piece.normalX(patch.face), piece.normalY(patch.face), piece.normalZ(patch.face), false);
            }
            Leaf leaf = layout.leaf(piece, patch.face);
            CustomCarModel.Faces[] on = leaf == null ? faces : leaves.computeIfAbsent(leaf, it -> new CustomCarModel.Faces[] {new CustomCarModel.Faces(), new CustomCarModel.Faces()});
            (piece.isTurning() ? com.reiko.cars.custom.BikeSprings.isLow(layout, piece) ? low : turning : on[piece.mesh.isDetail(patch.face) ? 1 : 0]).add(face, 0);
        }
        for (CustomCarModel.Faces[] on : leaves.values()) {
            for (CustomCarModel.Faces each : on) {
                each.trim();
            }
        }
        for (CustomCarModel.Faces each : faces) {
            each.trim();
        }
        turning.trim();
        low.trim();
        this.texture = ReikoCars.id("dynamic/livery/" + made++ + ".png");
        Minecraft.getInstance().getTextureManager().register(texture, new DynamicTexture(image));
    }

    void close() {
        Minecraft.getInstance().getTextureManager().release(texture);
    }

    /** Works out where a face's texels are on the car, or null if it's edge on to its picture and has none. */
    @Nullable
    private static Patch patch(Layout layout, Piece piece, int face, CustomLook.Sheet sheet) {
        Patch patch = new Patch();
        patch.piece = piece;
        patch.face = face;
        float[][] at = new float[4][3];
        float left = Float.MAX_VALUE;
        float top = Float.MAX_VALUE;
        float right = -Float.MAX_VALUE;
        float bottom = -Float.MAX_VALUE;
        for (int c = 0; c < 4; c++) {
            layout.corner(piece, face, c, at[c]);
            at[c][1] -= layout.rise(at[c][2]); // where it'd be on an ordinary suspension
            float u = sheet.x() + piece.mesh.uvs[face * 8 + c * 2];
            float v = sheet.y() + piece.mesh.uvs[face * 8 + c * 2 + 1];
            patch.uv[c * 2] = u;
            patch.uv[c * 2 + 1] = v;
            left = Math.min(left, u);
            right = Math.max(right, u);
            top = Math.min(top, v);
            bottom = Math.max(bottom, v);
        }
        patch.left = Mth.floor(left + 0.01F);
        patch.top = Mth.floor(top + 0.01F);
        patch.width = Math.max(1, Mth.ceil(right - 0.01F) - patch.left);
        patch.height = Math.max(1, Mth.ceil(bottom - 0.01F) - patch.top);
        // Any three corners that aren't in line will do: its picture's flat on it.
        for (int c = 0; c < 4; c++) {
            int a = (c + 1) % 4;
            int b = (c + 3) % 4;
            float u1 = patch.uv[a * 2] - patch.uv[c * 2];
            float v1 = patch.uv[a * 2 + 1] - patch.uv[c * 2 + 1];
            float u2 = patch.uv[b * 2] - patch.uv[c * 2];
            float v2 = patch.uv[b * 2 + 1] - patch.uv[c * 2 + 1];
            float area = u1 * v2 - u2 * v1;
            if (Math.abs(area) < 0.02F) {
                continue;
            }
            for (int i = 0; i < 3; i++) {
                float p1 = at[a][i] - at[c][i];
                float p2 = at[b][i] - at[c][i];
                patch.alongU[i] = (p1 * v2 - p2 * v1) / area;
                patch.alongV[i] = (p2 * u1 - p1 * u2) / area;
                patch.origin[i] = at[c][i] - patch.uv[c * 2] * patch.alongU[i] - patch.uv[c * 2 + 1] * patch.alongV[i];
            }
            return patch;
        }
        return null;
    }

    /** A face's texels with the livery on them, or null if there's none on it. */
    @Nullable
    private static int[] paint(Layout layout, NativeImage picture, Patch patch, LiveryPaint paint) {
        int[] texels = null;
        float[] at = new float[3];
        Piece piece = patch.piece;
        for (int v = 0; v < patch.height; v++) {
            for (int u = 0; u < patch.width; u++) {
                int under = texel(picture, patch.left + u, patch.top + v);
                if (under >>> 24 < 26) {
                    continue; // cut out of the panel
                }
                patch.at(patch.left + u + 0.5F, patch.top + v + 0.5F, at);
                int color = paint.at(piece.slot, at[0], at[1], at[2], piece.normalX(patch.face), piece.normalY(patch.face), piece.normalZ(patch.face));
                if (color == LiveryPaint.NONE) {
                    continue;
                }
                if (texels == null) {
                    texels = new int[patch.width * patch.height];
                }
                texels[v * patch.width + u] = 0xFF000000 | (under >> 16 & 255) * (color & 255) / 255 << 16 | (under >> 8 & 255) * (color >> 8 & 255) / 255 << 8
                        | (under & 255) * (color >> 16 & 255) / 255;
            }
        }
        return texels;
    }

    private static int texel(NativeImage picture, int x, int y) {
        return picture.getPixelRGBA(Math.min(x, picture.getWidth() - 1), Math.min(y, picture.getHeight() - 1));
    }

    /** Marks where there's bodywork on each side of the car, and has {@code paint} find room for the race number and any lettering on it. */
    private static void findNumber(Layout layout, NativeImage picture, List<Patch> patches, List<Patch> trim, LiveryPaint paint) {
        int start = Mth.floor(layout.frame.nose) - 4;
        int across = (Mth.ceil(layout.frame.tail) + 4 - start) * FINE;
        int up = (Mth.ceil(layout.frame.highest) + 6) * FINE;
        // How far out the paint is there, and the trim.
        float[][] painted = new float[2][across * up];
        float[][] covered = new float[2][across * up];
        reach(picture, patches, painted, start, across, up);
        reach(picture, trim, covered, start, across, up);
        paint.findNumber(layout, (side, y, z) -> {
            int column = Mth.floor((z - start) * FINE);
            int line = Mth.floor(y * FINE);
            int i = line * across + column;
            return column >= 0 && column < across && line >= 0 && line < up && painted[side > 0 ? 1 : 0][i] > covered[side > 0 ? 1 : 0][i];
        });
    }

    private static void reach(NativeImage picture, List<Patch> patches, float[][] reach, int start, int across, int up) {
        float[] at = new float[3];
        for (Patch patch : patches) {
            float nx = patch.piece.normalX(patch.face);
            if (Math.abs(nx) < 0.6F) {
                continue;
            }
            for (int v = 0; v < patch.height; v++) {
                for (int u = 0; u < patch.width; u++) {
                    if (texel(picture, patch.left + u, patch.top + v) >>> 24 >= 26) {
                        patch.at(patch.left + u + 0.5F, patch.top + v + 0.5F, at);
                        int z = Mth.floor((at[2] - start) * FINE);
                        int y = Mth.floor(at[1] * FINE);
                        if (at[0] * nx > 0.0F && z >= 0 && z < across && y >= 0 && y < up) {
                            float[] side = reach[nx > 0.0F ? 1 : 0];
                            side[y * across + z] = Math.max(side[y * across + z], Math.abs(at[0]));
                        }
                    }
                }
            }
        }
    }
}
