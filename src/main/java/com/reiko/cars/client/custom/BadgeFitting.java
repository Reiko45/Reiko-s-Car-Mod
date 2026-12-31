package com.reiko.cars.client.custom;

import com.reiko.cars.client.PlateMounts;
import com.reiko.cars.client.badge.BadgeSpots;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Layout.Piece;
import com.reiko.cars.custom.PartSlot;
import java.util.EnumSet;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/** Finds where its owner's badges go on a custom car, by feeling over its parts: the middle of the grille, and of each rim. */
final class BadgeFitting {
    private static final Set<PartSlot> NOSE = EnumSet.of(PartSlot.GRILLE, PartSlot.FRONT_END, PartSlot.HOOD, PartSlot.FRONT_BUMPER);
    private final Layout layout;
    private final float[][] at = new float[4][3];
    private final float[] low = new float[3];
    private final float[] high = new float[3];

    private BadgeFitting(Layout layout) {
        this.layout = layout;
    }

    static BadgeSpots of(Layout layout, PlateMounts.Mount[] plates) {
        BadgeFitting fitting = new BadgeFitting(layout);
        float[][] caps = new float[8][];
        if (layout.frame == null) {
            return new BadgeSpots(null, caps, plates);
        }
        for (int wheel = 0; wheel < 8 && !layout.frame.isMotorcycle() && !layout.frame.type.isSled(); wheel++) {
            caps[wheel] = fitting.cap(wheel);
        }
        return new BadgeSpots(layout.frame.isMotorcycle() ? fitting.tank() : fitting.nose(), caps, plates);
    }

    @Nullable
    private float[] nose() {
        float[] box = box(PartSlot.GRILLE, true);
        if (box == null) {
            box = box(PartSlot.FRONT_END, true);
        }
        if (box == null) {
            return null;
        }
        float size = Math.clamp((box[4] - box[1]) * 0.66F, 2.2F, 5.5F);
        float y = (box[1] + box[4]) / 2.0F;
        float z = furthest(NOSE, -1, 2, -1.0F, 0.0F, y, size * 0.42F);
        return Float.isNaN(z) ? null : new float[] {0.0F, y, z, size};
    }

    @Nullable
    private float[] tank() {
        float[] box = box(PartSlot.FUEL_TANK, false);
        if (box == null) {
            return null;
        }
        float size = Math.clamp(Math.min((box[4] - box[1]) * 0.55F, (box[5] - box[2]) * 0.4F), 1.5F, 3.0F);
        // In the middle of what faces sideways.
        float y = 0.0F;
        float z = 0.0F;
        float all = 0.0F;
        for (Piece piece : layout.pieces) {
            for (int face = 0; piece.slot == PartSlot.FUEL_TANK && face < piece.mesh.faces; face++) {
                float side = piece.normalX(face);
                if (side > 0.6F) {
                    measure(piece, face);
                    float area = (high[1] - low[1]) * (high[2] - low[2]) * side;
                    y += (low[1] + high[1]) / 2.0F * area;
                    z += (low[2] + high[2]) / 2.0F * area;
                    all += area;
                }
            }
        }
        if (all == 0.0F) {
            return null;
        }
        y /= all;
        z /= all;
        // (On a dirt bike's shrouds, if they're over it there.)
        float x = furthest(EnumSet.of(PartSlot.FUEL_TANK, PartSlot.SKIRTS), -1, 0, 1.0F, y, z, size * 0.4F);
        return Float.isNaN(x) || x <= 0.0F ? null : new float[] {x, y, z, size};
    }

    @Nullable
    private float[] cap(int wheel) {
        float[] hub = layout.hub(wheel);
        PartSlot rim = PartSlot.ALL_RIMS.get(wheel);
        float[] box = hub[0] == 0.0F ? null : box(rim, false);
        if (box == null) {
            return null;
        }
        float radius = Math.clamp((box[4] - box[1]) * 0.15F, 0.9F, 2.2F);
        float side = Math.signum(hub[0]);
        float out = furthest(EnumSet.of(rim), wheel, 0, side, hub[1], hub[2], radius * 0.8F);
        return Float.isNaN(out) ? null : new float[] {hub[0], hub[1], hub[2], (out - hub[0]) * side, radius};
    }

    /** What's in {@code slot}, from corner to corner: x, y, z, x, y, z. {@code front}: only the front of it, in the middle. Null if there's nothing. */
    @Nullable
    private float[] box(PartSlot slot, boolean front) {
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int pass = front ? 0 : 1; pass < 2; pass++) {
            float reach = pass == 1 && front ? box[2] + 3.0F : Float.MAX_VALUE;
            if (pass == 1 && front) {
                box = new float[] {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            }
            for (Piece piece : layout.pieces) {
                for (int face = 0; piece.slot == slot && face < piece.mesh.faces; face++) {
                    measure(piece, face);
                    if (layout.hides(piece, face) || front && (low[0] > 2.0F || high[0] < -2.0F || low[2] > reach)) {
                        continue;
                    }
                    for (int i = 0; i < 3; i++) {
                        box[i] = Math.min(box[i], low[i]);
                        box[i + 3] = Math.max(box[i + 3], high[i]);
                    }
                }
            }
        }
        return box[0] > box[3] ? null : box;
    }

    private void measure(Piece piece, int face) {
        for (int i = 0; i < 4; i++) {
            layout.corner(piece, face, i, at[i]);
            for (int k = 0; k < 3; k++) {
                low[k] = i == 0 ? at[i][k] : Math.min(low[k], at[i][k]);
                high[k] = i == 0 ? at[i][k] : Math.max(high[k], at[i][k]);
            }
        }
    }

    /**
     * How far out along {@code axis}, toward {@code sign}, what's in {@code slots} goes, within {@code near} of (a, b) on the other two
     * axes; NaN if there's nothing there. {@code wheel}: only what's on that one, or -1.
     */
    private float furthest(Set<PartSlot> slots, int wheel, int axis, float sign, float a, float b, float near) {
        int first = axis == 0 ? 1 : 0;
        int second = axis == 2 ? 1 : 2;
        float best = Float.NaN;
        for (Piece piece : layout.pieces) {
            if (piece.slot == null || !slots.contains(piece.slot) || wheel >= 0 && piece.wheel != wheel) {
                continue;
            }
            for (int face = 0; face < piece.mesh.faces; face++) {
                float[] normal = {piece.normalX(face), piece.normalY(face), piece.normalZ(face)};
                if (normal[axis] * sign < 0.2F || layout.hides(piece, face)) {
                    continue;
                }
                measure(piece, face);
                if (low[first] > a + near || high[first] < a - near || low[second] > b + near || high[second] < b - near) {
                    continue;
                }
                // Its height over the point of it that's nearest to the middle.
                float da = Math.clamp(a, low[first], high[first]) - at[0][first];
                float db = Math.clamp(b, low[second], high[second]) - at[0][second];
                float reach = Math.clamp(at[0][axis] - (normal[first] * da + normal[second] * db) / normal[axis], low[axis], high[axis]);
                if (Float.isNaN(best) || reach * sign > best * sign) {
                    best = reach;
                }
            }
        }
        return best;
    }
}
