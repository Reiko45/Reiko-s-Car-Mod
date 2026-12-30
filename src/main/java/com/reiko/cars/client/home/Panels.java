package com.reiko.cars.client.home;

import net.minecraft.client.gui.GuiGraphics;

/** The bits these screens are drawn out of, in the economy mod's look. */
public final class Panels {
    private Panels() {
    }

    public static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFC6C6C6);
        graphics.fill(x + 1, y + 1, x + width - 2, y + 3, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 3, y + height - 2, 0xFFFFFFFF);
        graphics.fill(x + 2, y + height - 3, x + width - 1, y + height - 1, 0xFF555555);
        graphics.fill(x + width - 3, y + 2, x + width - 1, y + height - 1, 0xFF555555);
    }

    public static void slot(GuiGraphics graphics, int x, int y) {
        sunk(graphics, x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
    }

    /** Something let into the panel. */
    public static void sunk(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color) {
        graphics.fill(x0, y0, x1, y1, color);
        graphics.fill(x0, y0, x1, y0 + 1, 0xFF373737);
        graphics.fill(x0, y0, x0 + 1, y1, 0xFF373737);
        graphics.fill(x0 + 1, y1 - 1, x1, y1, 0xFFFFFFFF);
        graphics.fill(x1 - 1, y0 + 1, x1, y1, 0xFFFFFFFF);
    }

    /** A gas flame 14 pixels high, lit up to {@code amount} of it from the bottom. */
    static void flame(GuiGraphics graphics, int x, int y, float amount) {
        int[][] rows = {{6, 8}, {5, 9}, {5, 9}, {4, 10}, {4, 10}, {3, 11}, {3, 11}, {2, 12}, {2, 12}, {2, 12}, {3, 11}, {3, 11}, {4, 10}, {5, 9}};
        int lit = amount <= 0.0F ? 0 : Math.max(1, Math.round(amount * rows.length));
        for (int i = 0; i < rows.length; i++) {
            boolean on = i >= rows.length - lit;
            int color = on ? i > 9 ? 0xFF3D7BFF : i > 5 ? 0xFFFFB21E : 0xFFFF6A1E : 0xFF5E5E62;
            graphics.fill(x + rows[i][0], y + i, x + rows[i][1], y + i + 1, color);
        }
    }

    /** A little arrow, 12 by 9, filled to {@code amount}. */
    static void arrow(GuiGraphics graphics, int x, int y, float amount) {
        int filled = Math.round(amount * 12);
        for (int i = 0; i < 12; i++) {
            int color = i < filled ? 0xFFFFFFFF : 0xFF5E5E62;
            if (i < 7) {
                graphics.fill(x + i, y + 3, x + i + 1, y + 6, color);
            } else {
                int k = i - 7;
                graphics.fill(x + i, y + k, x + i + 1, y + 9 - k, color);
            }
        }
    }
}
