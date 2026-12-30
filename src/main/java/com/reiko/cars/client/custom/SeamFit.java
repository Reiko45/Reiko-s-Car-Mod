package com.reiko.cars.client.custom;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.welding.Seams;
import com.reiko.cars.welding.Seams.Bit;
import com.reiko.cars.welding.Seams.Cell;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/** Lays a car's seams on its metal as it really is: a seam's own outline only runs near it. */
final class SeamFit {
    /** About how long one step along a seam is, how far out it looks for the metal from and how far in, and how far to either side of a pillar's middle, in pixels. */
    private static final float STEP = 0.55F;
    private static final float FROM = 3.5F;
    private static final float DEEP = 3.0F;
    private static final float PILLAR = 3.4F;

    /** A step along a seam, on the metal: from a to b (x, y, z), which looks along (nx, ny). */
    record Step(float[] a, float[] b, float nx, float ny) {
    }

    /** A bit of a seam, in steps. */
    record Laid(Cell cell, List<Step> steps) {
    }

    /** One face of a part, with its place in that part's picture. */
    private record Face(float[] corners, float[] uvs, Picture picture) {
    }

    /** Where a part's picture is solid: a window's cut out of it, or see-through. */
    private record Picture(int width, int height, java.util.BitSet solid) {
        private static final Map<String, Picture> READ = new java.util.concurrent.ConcurrentHashMap<>();

        static Picture of(PartMesh mesh) {
            return READ.computeIfAbsent(mesh.picture(), key -> {
                java.util.BitSet solid = new java.util.BitSet();
                try (java.io.InputStream in = Minecraft.getInstance().getResourceManager().open(ReikoCars.id(key)); NativeImage image = NativeImage.read(in)) {
                    for (int y = 0; y < image.getHeight(); y++) {
                        for (int x = 0; x < image.getWidth(); x++) {
                            solid.set(y * image.getWidth() + x, (image.getPixelRGBA(x, y) >>> 24) > 200);
                        }
                    }
                    return new Picture(image.getWidth(), image.getHeight(), solid);
                } catch (java.io.IOException e) {
                    solid.set(0);
                    return new Picture(1, 1, solid);
                }
            });
        }

        boolean isSolid(float u, float v) {
            return solid.get(Math.clamp((int) v, 0, height - 1) * width + Math.clamp((int) u, 0, width - 1));
        }
    }

    private static final Map<Layout, List<Laid>> LAID = Collections.synchronizedMap(new WeakHashMap<>());

    private SeamFit() {
    }

    static List<Laid> of(Layout layout) {
        return LAID.computeIfAbsent(layout, SeamFit::lay);
    }

    private static boolean isMetal(@Nullable PartSlot slot) {
        return slot == null || slot.kind == PartKind.DOOR || slot == PartSlot.ROOF || slot == PartSlot.WINDSHIELD || slot.kind == PartKind.REAR || slot == PartSlot.REAR_BODY
                || slot == PartSlot.FENDERS;
    }

    private static List<Laid> lay(Layout layout) {
        List<Laid> out = new ArrayList<>();
        for (Cell cell : Seams.of(layout)) {
            if (cell.seam() == Seam.JOINTS) {
                continue; // (those are on its frame's own shape: see SeamLines)
            }
            List<Step> steps = new ArrayList<>();
            for (Bit bit : cell.bits()) {
                boolean pillar = cell.seam() == Seam.ROOF;
                float[] ends = pillar ? pillar(layout, bit) : new float[] {bit.ax(), bit.ay(), bit.az(), bit.bx(), bit.by(), bit.bz()};
                steps(steps, layout, ends, bit, pillar);
            }
            out.add(new Laid(cell, steps));
        }
        return out;
    }

    /** Where a pillar's paint starts and stops, along the bit across it: what's nearest to its middle. */
    private static float[] pillar(Layout layout, Bit bit) {
        float middle = (bit.az() + bit.bz()) / 2.0F;
        List<Face> faces = near(layout, middle - PILLAR, middle + PILLAR, bit.ay(), true);
        int count = Math.round(PILLAR * 2.0F / 0.2F);
        float[] best = null;
        float from = Float.NaN;
        float last = 0.0F;
        for (int i = 0; i <= count + 1; i++) {
            float z = middle - PILLAR + i * 0.2F;
            boolean hit = i <= count && !Float.isNaN(surface(faces, bit.ax(), bit.ay(), z, bit.nx(), bit.ny(), 1.1F, 0.9F));
            if (hit) {
                from = Float.isNaN(from) ? z : from;
                last = z;
            } else if (!Float.isNaN(from)) {
                if (last - from > 0.5F && (best == null || Math.abs((from + last) / 2.0F - middle) < Math.abs((best[0] + best[1]) / 2.0F - middle))) {
                    best = new float[] {from, last};
                }
                from = Float.NaN;
            }
        }
        best = best == null ? new float[] {bit.az(), bit.bz()} : best;
        return new float[] {bit.ax(), bit.ay(), best[0], bit.ax(), bit.ay(), best[1]};
    }

    private static void steps(List<Step> out, Layout layout, float[] ends, Bit bit, boolean painted) {
        float dx = ends[3] - ends[0];
        float dy = ends[4] - ends[1];
        float dz = ends[5] - ends[2];
        int count = Math.max(1, Math.round((float) Math.sqrt(dx * dx + dy * dy + dz * dz) / STEP));
        List<Face> faces = near(layout, Math.min(ends[2], ends[5]) - 0.05F, Math.max(ends[2], ends[5]) + 0.05F, Float.NaN, false);
        float[] last = null;
        for (int i = 0; i <= count; i++) {
            float t = i / (float) count;
            float x = ends[0] + dx * t;
            float y = ends[1] + dy * t;
            float z = ends[2] + dz * t;
            float off = surface(faces, x, y, z, bit.nx(), bit.ny(), FROM, DEEP);
            float[] at = Float.isNaN(off) ? null : new float[] {x + bit.nx() * off, y + bit.ny() * off, z};
            if (last != null && at != null) {
                out.add(new Step(last, at, bit.nx(), bit.ny()));
            }
            last = at;
        }
    }

    /** The faces of the car's metal between two places along it, at the height {@code y} if that's a number, as four corners each. */
    private static List<Face> near(Layout layout, float from, float to, float y, boolean painted) {
        List<Face> out = new ArrayList<>();
        float[] at = new float[3];
        for (Piece piece : layout.pieces) {
            if (!isMetal(piece.slot)) {
                continue;
            }
            for (int face = 0; face < piece.mesh.faces; face++) {
                if (!layout.covered && piece.mesh.isUpper(face) || painted && piece.mesh.bone(face) != PartMesh.BODY) {
                    continue;
                }
                float[] corners = new float[12];
                float minY = Float.MAX_VALUE;
                float maxY = -Float.MAX_VALUE;
                float minZ = Float.MAX_VALUE;
                float maxZ = -Float.MAX_VALUE;
                for (int i = 0; i < 4; i++) {
                    layout.corner(piece, face, i, at);
                    System.arraycopy(at, 0, corners, i * 3, 3);
                    minY = Math.min(minY, at[1]);
                    maxY = Math.max(maxY, at[1]);
                    minZ = Math.min(minZ, at[2]);
                    maxZ = Math.max(maxZ, at[2]);
                }
                if (maxZ >= from && minZ <= to && (Float.isNaN(y) || maxY >= y - 5.0F && minY <= y + 5.0F)) {
                    out.add(new Face(corners, java.util.Arrays.copyOfRange(piece.mesh.uvs, face * 8, face * 8 + 8), Picture.of(piece.mesh)));
                }
            }
        }
        return out;
    }

    /** How far out from (x, y, z), along (nx, ny), the outermost of {@code faces} is, no further than {@code out} from it or {@code in} behind it; or not a number. */
    private static float surface(List<Face> faces, float x, float y, float z, float nx, float ny, float out, float in) {
        float best = Float.NaN;
        for (Face face : faces) {
            for (int half = 0; half < 2; half++) {
                float at = cross(face, half, x + nx * out, y + ny * out, z, -nx, -ny);
                if (at >= 0.0F && at <= in + out && (Float.isNaN(best) || out - at > best)) {
                    best = out - at;
                }
            }
        }
        return best;
    }

    /** How far along (wx, wy) from (x, y, z) one of a face's two triangles is; less than nothing if it isn't. */
    private static float cross(Face on, int half, float x, float y, float z, float wx, float wy) {
        float[] face = on.corners;
        int b = half == 0 ? 3 : 6;
        int c = half == 0 ? 6 : 9;
        float e1x = face[b] - face[0];
        float e1y = face[b + 1] - face[1];
        float e1z = face[b + 2] - face[2];
        float e2x = face[c] - face[0];
        float e2y = face[c + 1] - face[1];
        float e2z = face[c + 2] - face[2];
        float px = wy * e2z;
        float py = -wx * e2z;
        float pz = wx * e2y - wy * e2x;
        float det = e1x * px + e1y * py + e1z * pz;
        if (Math.abs(det) < 1.0E-7F) {
            return -1.0F;
        }
        float tx = x - face[0];
        float ty = y - face[1];
        float tz = z - face[2];
        float u = (tx * px + ty * py + tz * pz) / det;
        float qx = ty * e1z - tz * e1y;
        float qy = tz * e1x - tx * e1z;
        float qz = tx * e1y - ty * e1x;
        float v = (wx * qx + wy * qy) / det;
        if (u < -1.0E-4F || v < -1.0E-4F || u + v > 1.0001F) {
            return -1.0F;
        }
        float[] uv = on.uvs;
        int p = half + 1;
        int q = half + 2;
        return !on.picture.isSolid(uv[0] + (uv[p * 2] - uv[0]) * u + (uv[q * 2] - uv[0]) * v, uv[1] + (uv[p * 2 + 1] - uv[1]) * u + (uv[q * 2 + 1] - uv[1]) * v) ? -1.0F
                : (e2x * qx + e2y * qy + e2z * qz) / det;
    }
}
