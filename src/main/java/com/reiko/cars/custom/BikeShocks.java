package com.reiko.cars.custom;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Where a motorcycle's shocks go, on a swingarm that takes ones of their own: one on each side, up to under the seat, or a single one in the middle, from in front of the pivot.
 * They're made standing up, with the eye at the foot of them at 0 and the top one at {@link #TALL}, and turned and stretched to fit between the two bolts there are on any frame.
 */
public final class BikeShocks {
    /** How far it is from one eye to the other, as they're made. */
    public static final float TALL = 6.0F;
    private static final Map<String, PartMesh> FITTED = Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, PartMesh> eldest) {
            return size() > 160;
        }
    });

    private BikeShocks() {
    }

    /** Whether {@code arm} has one on each side of the wheel. */
    public static boolean isTwin(@Nullable CustomPart arm) {
        return arm == null || arm.stat("twin") > 0.0F;
    }

    /** Where the foot of one's bolted on, and its top: how far out, how high and how far back, on the right. */
    public static float[][] ends(FrameKind frame, @Nullable CustomPart arm) {
        BikeStance is = BikeStance.of(frame);
        boolean twin = isTwin(arm);
        float[] top = BikeShell.top(is, twin);
        return twin ? new float[][] {{is.rear.width() / 2.0F + 1.45F, is.rear.radius() + 0.9F, is.rearAxle - 1.0F}, {2.4F, top[1], top[2]}}
                : new float[][] {{0.0F, is.pivotY - 0.4F, is.pivotZ + 1.0F}, {0.0F, top[1], top[2]}};
    }

    /** {@code mesh}, which stands up, between those two places on {@code frame}; on the left, if it's {@code mirrored}. */
    static PartMesh between(PartMesh mesh, float[][] ends, boolean mirrored) {
        float side = mirrored ? -1.0F : 1.0F;
        float[] foot = {ends[0][0] * side, ends[0][1], ends[0][2]};
        float[] way = {(ends[1][0] - ends[0][0]) * side, ends[1][1] - ends[0][1], ends[1][2] - ends[0][2]};
        String key = mesh.key() + "|" + java.util.Arrays.toString(foot) + java.util.Arrays.toString(way);
        PartMesh there = FITTED.get(key);
        if (there != null) {
            return there;
        }
        float long_ = (float) Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]);
        float[] up = {way[0] / long_, way[1] / long_, way[2] / long_};
        // (Its own right stays as near to the right as it can, so that whatever's written or sticks out on it is still on the outside.)
        float[] right = {1.0F - up[0] * up[0], -up[0] * up[1], -up[0] * up[2]};
        float size = (float) Math.sqrt(right[0] * right[0] + right[1] * right[1] + right[2] * right[2]);
        for (int k = 0; k < 3; k++) {
            right[k] /= size;
        }
        float[] back = {right[1] * up[2] - right[2] * up[1], right[2] * up[0] - right[0] * up[2], right[0] * up[1] - right[1] * up[0]};
        PartMesh.Maker out = new PartMesh.Maker(mesh);
        for (int face = 0; face < mesh.faces; face++) {
            for (int c = 0; c < 4; c++) {
                // (Mirrored, its corners have to go the other way round to face the same way.)
                int from = mirrored ? 3 - c : c;
                int i = face * 12 + from * 3;
                float x = mesh.corners[i] * side;
                float y = mesh.corners[i + 1] * long_ / TALL;
                float z = mesh.corners[i + 2];
                float[] at = new float[3];
                for (int k = 0; k < 3; k++) {
                    at[k] = foot[k] + right[k] * x + up[k] * y + back[k] * z;
                }
                out.corner(at, mesh.uvs[face * 8 + from * 2], mesh.uvs[face * 8 + from * 2 + 1]);
            }
            float nx = mesh.normals[face * 3] * side;
            float ny = mesh.normals[face * 3 + 1];
            float nz = mesh.normals[face * 3 + 2];
            out.face(mesh, face, right[0] * nx + up[0] * ny + back[0] * nz, right[1] * nx + up[1] * ny + back[1] * nz, right[2] * nx + up[2] * ny + back[2] * nz);
        }
        PartMesh made = out.make(mesh.plate, mesh.toString()).like(mesh);
        FITTED.put(key, made);
        return made;
    }
}
