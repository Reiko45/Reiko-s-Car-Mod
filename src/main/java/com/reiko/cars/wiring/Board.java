package com.reiko.cars.wiring;

import com.reiko.cars.custom.CustomPart;
import net.minecraft.util.Mth;

/**
 * Where the switches are on a panel, and the fuses in a box, in the part's own pixels: the same numbers as BOARD and TILT in
 * tools/models/custom_wiring.py, which its shape was made with. A panel's plate is tipped back to face whoever's looking down at it; a fuse
 * box's stands straight up.
 *
 * @param across how far apart they are, and {@code down} how far apart the rows are; {@code top} is how far down the first is
 */
public record Board(int count, int columns, float across, float down, float top, float tilt, float face) {
    private static final float TILTED = 50.0F;

    /** The board of {@code part}, a switch panel or a fuse box. */
    public static Board of(CustomPart part) {
        return switch (part.id()) {
            case "switches_toggle" -> panel(3, 3, 2.1F, 0.0F, 1.75F);
            case "switches_rocker" -> panel(5, 5, 1.42F, 0.0F, 1.2F);
            case "switches_arcade" -> panel(6, 3, 1.95F, 1.65F, 1.15F);
            case "switches_cockpit" -> panel(8, 4, 1.8F, 1.95F, 1.3F);
            case "switches_touch" -> panel(10, 5, 1.54F, 1.9F, 1.15F);
            case "fuse_homemade" -> box(3, 3, 1.5F, 0.0F, 1.25F);
            case "fuse_glass" -> box(5, 5, 0.92F, 0.0F, 1.35F);
            case "fuse_blade" -> box(8, 4, 1.28F, 1.15F, 0.85F);
            case "fuse_relay" -> box(12, 6, 1.05F, 0.85F, 0.68F);
            default -> throw new IllegalArgumentException(part.id());
        };
    }

    private static Board panel(int count, int columns, float across, float down, float top) {
        return new Board(count, columns, across, down, top, TILTED, 0.2F);
    }

    private static Board box(int count, int columns, float across, float down, float top) {
        return new Board(count, columns, across, down, top, 0.0F, 0.1F);
    }

    /** How far to the right of the middle the {@code index}th is. */
    public float u(int index) {
        return (index % columns - (columns - 1) / 2.0F) * across;
    }

    /** And how far up from the top edge (so, below 0). */
    public float v(int index) {
        return -top - index / columns * down;
    }

    /** Where a point {@code u} across, {@code v} up and {@code w} out from the plate is, in the part's own pixels. */
    public float[] point(float u, float v, float w) {
        if (tilt == 0.0F) {
            return new float[] {u, v, face + w};
        }
        float cos = Mth.cos(tilt * Mth.DEG_TO_RAD);
        float sin = Mth.sin(tilt * Mth.DEG_TO_RAD);
        return new float[] {u, 0.6F + v * cos + w * sin, face - v * sin + w * cos};
    }
}
