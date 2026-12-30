package com.reiko.cars.client.glass;

import com.reiko.cars.glass.LampCells;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.glass.LampState;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.Shears;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/** A lens laid flat, for the Lamp Bench's screen: what of each lamp's square is inside its edge. */
final class LensLook {
    /** {@code whole}: whether there's a lamp in it, which there is if its middle's inside; {@code cut}: whether some of it isn't. */
    private record Cell(int x, int y, List<float[][]> pieces, boolean whole, boolean cut) {
    }

    /** What each kind of lamp's shown as on a plan, in front and behind: its color, and what's in the middle of it. */
    private static final int[][] FRONT = {{0x23262C, 0x23262C}, {0xFFE49A, 0xFFFFFF}, {0x3F78B8, 0x8CC4FF}, {0xC87408, 0xFFB030}, {0x3F78B8, 0xFFB030}, {0, 0}, {0, 0}, {0, 0}, {0x5A3A10, 0x23262C}};
    private static final int[][] REAR = {{0x23262C, 0x23262C}, {0, 0}, {0x7A1414, 0xA82020}, {0xC87408, 0xFFB030}, {0x7A1414, 0xFFB030}, {0xD81414, 0xFF6A58}, {0x7A1414, 0xFF6A58}, {0xB8C4D0, 0xFFFFFF}, {0x7A1414, 0x23262C}};

    private Outline outline;
    private int cols;
    private int rows;
    private List<Cell> cells = List.of();

    private List<Cell> cells(LampDesign design) {
        if (design.outline != outline || design.fit.cols != cols || design.fit.rows != rows) {
            outline = design.outline;
            cols = design.fit.cols;
            rows = design.fit.rows;
            cells = new ArrayList<>();
            Shears shears = new Shears(outline.line());
            for (int i = 0; i < cols * rows; i++) {
                float x0 = (float) (i % cols) / cols;
                float y0 = (float) (i / cols) / rows;
                float x1 = x0 + 1.0F / cols;
                float y1 = y0 + 1.0F / rows;
                List<List<float[]>> in = new ArrayList<>();
                shears.cut(List.of(new float[] {x0, y0}, new float[] {x1, y0}, new float[] {x1, y1}, new float[] {x0, y1}), in, null);
                if (!in.isEmpty()) {
                    cells.add(new Cell(i % cols, i / cols, in.stream().map(piece -> piece.toArray(float[][]::new)).toList(), outline.holds(x0 + 0.5F / cols, y0 + 0.5F / rows),
                            !(outline.holds(x0, y0) && outline.holds(x1, y0) && outline.holds(x1, y1) && outline.holds(x0, y1))));
                }
            }
        }
        return cells;
    }

    static int[] plan(LampCells.Kind kind, boolean rear) {
        return (rear ? REAR : FRONT)[kind.ordinal()];
    }

    /** A color to go with each of the steps lamps can come on at. */
    static int step(int step) {
        return net.minecraft.util.Mth.hsvToRgb(step / (LampCells.STEPS * 1.2F), 0.8F, 1.0F);
    }

    private static int housing(LampDesign design, int x, int y, int paint) {
        return switch (design.housing) {
            case CHROME -> (x + y) % 2 == 0 ? 0xB9C0C9 : 0xA9B1BB;
            case BLACK -> 0x1B1D21;
            case WHITE -> 0xDDE0E3;
            case PAINTED -> paint;
            case CARBON -> (x + y) % 2 == 0 ? 0x2A2D33 : 0x202227;
            case COPPER -> (x + y) % 2 == 0 ? 0xB86E3C : 0xA96234;
        };
    }

    private static int bezel(LampDesign design, int paint) {
        return switch (design.bezel) {
            case NONE -> 0x3A3E45;
            case CHROME -> 0xD9DEE6;
            case BLACK -> 0x0E0F11;
            case PAINTED -> paint;
            case BRASS -> 0xE2B65A;
        };
    }

    /** Draws one over the rectangle {@code room}, as it looks with its lamps as {@code now} has them. */
    void draw(GuiGraphics graphics, LampDesign design, LampState now, int paint, float[] room) {
        for (Cell cell : cells(design)) {
            int back = 0xFF000000 | housing(design, cell.x, cell.y, paint);
            back = design.smoke == 0 ? back : com.reiko.cars.client.machining.Ink.shade(back, 1.0F - 0.16F * design.smoke);
            int color = 0xFF000000 | glass(design, com.reiko.cars.client.machining.Ink.shade(back, 0.72F));
            cell.pieces.forEach(piece -> GlassScreen.piece(graphics, piece, room, color));
        }
        for (Cell cell : cells(design)) {
            if (cell.whole && design.cells.kind(cell.x, cell.y) != LampCells.Kind.NONE) {
                int color = LampClock.color(design, design.tag(cell.x, cell.y, 0, design.rear), now);
                if (cell.cut) {
                    cell.pieces.forEach(piece -> GlassScreen.piece(graphics, piece, room, color));
                } else {
                    square(graphics, room, cell, color, 0.04F);
                }
            }
        }
        GlassScreen.line(graphics, design.outline.line(), room, 0xFF000000 | bezel(design, paint), design.bezel == LampDesign.Bezel.NONE ? 1.0F : Math.max(2.0F, room[3] / 30.0F));
    }

    private static int glass(LampDesign design, int rgb) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            float through = 1.0F - (1.0F - (design.tint.rgb >> shift & 255) / 255.0F) * design.strength / LampDesign.STRONGEST;
            out |= Math.round((rgb >> shift & 255) * through) << shift;
        }
        return out;
    }

    private void square(GuiGraphics graphics, float[] room, Cell cell, int color, float gap) {
        float w = room[2] / cols;
        float h = room[3] / rows;
        float x0 = room[0] + (cell.x + gap) * w;
        float y0 = room[1] + (cell.y + gap) * h;
        float x1 = room[0] + (cell.x + 1 - gap) * w;
        float y1 = room[1] + (cell.y + 1 - gap) * h;
        com.reiko.cars.client.machining.Ink.patch(graphics, x0, y0, x1, y0, x1, y1, x0, y1, color);
    }

    /** Draws what each lamp's for, instead; or if {@code steps}, when it comes on. {@code on}: the one to show the mouse is on, across and down. */
    void plan(GuiGraphics graphics, LampDesign design, boolean steps, @Nullable int[] on, float[] room) {
        for (Cell cell : cells(design)) {
            cell.pieces.forEach(piece -> GlassScreen.piece(graphics, piece, room, 0xFF0C0D0F));
        }
        for (Cell cell : cells(design)) {
            if (!cell.whole) {
                continue;
            }
            LampCells.Kind kind = design.cells.kind(cell.x, cell.y);
            boolean here = on != null && on[0] == cell.x && on[1] == cell.y;
            if (here) {
                square(graphics, room, cell, 0xFFFFFFFF, 0.0F);
            }
            if (steps) {
                square(graphics, room, cell, 0xFF000000 | (kind == LampCells.Kind.NONE ? 0x23262C : step(design.cells.step(cell.x, cell.y))), 0.1F);
                continue;
            }
            int[] colors = plan(kind, design.rear);
            square(graphics, room, cell, 0xFF000000 | colors[0], 0.1F);
            if (colors[0] != colors[1]) {
                square(graphics, room, cell, 0xFF000000 | colors[1], 0.3F);
            }
        }
        GlassScreen.line(graphics, design.outline.line(), room, 0xFFB8BEC6, 1.0F);
    }
}
