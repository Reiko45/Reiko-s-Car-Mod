package com.reiko.cars.client.machining;

import com.reiko.cars.machining.Cutting;
import com.reiko.cars.machining.Machine;
import com.reiko.cars.machining.Operation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** The work on a machine, close up, on its screen: metal coming down to a line, or a plate with a line to follow, and chips flying off. */
final class WorkView {
    static final int DARK = 0xFF14181D;
    private static final int STEEL = 0xFFAEB6BF;
    private static final int CUT = 0xFFCDD5DD;
    private static final int TOOL = 0xFF8A7440;
    private static final int TIP = 0xFFE8C34A;
    private static final int IRON = 0xFF4A525C;
    /** What the size to get to is drawn in. */
    static final int MARK = 0xFFFFC83D;
    /** Layout blue, that lines are scribed in to follow. */
    private static final int BLUE = 0xFF27488A;
    /** How many of a picture's dots a thou is, on metal being cut to size. */
    private static final float THOU = 0.3F;

    /** A chip in the air. */
    private static final class Chip {
        private float x;
        private float y;
        private float dx;
        private float dy;
        private float life = 1.0F;
    }

    private final RandomSource random = RandomSource.create();
    private final List<Chip> chips = new ArrayList<>();
    private float turned;

    /** Lets {@code seconds} go by, with the spindle turning if it's {@code on}. */
    void pass(float seconds, boolean on) {
        turned += on ? seconds * 2.4F : 0.0F;
        chips.removeIf(chip -> {
            chip.x += chip.dx * seconds;
            chip.y += chip.dy * seconds;
            chip.dy += 260.0F * seconds;
            chip.life -= seconds * 1.6F;
            return chip.life <= 0.0F;
        });
    }

    /** Throws chips off (x, y), on the whole towards {@code dx}. */
    void spray(float x, float y, float dx, int count) {
        for (int i = 0; i < count && chips.size() < 120; i++) {
            Chip chip = new Chip();
            chip.x = x;
            chip.y = y;
            chip.dx = dx + (random.nextFloat() - 0.5F) * 90.0F;
            chip.dy = -30.0F - random.nextFloat() * 90.0F;
            chips.add(chip);
        }
    }

    void drawChips(GuiGraphics graphics) {
        for (Chip chip : chips) {
            int color = chip.life > 0.75F ? 0xFFFFF0B0 : chip.life > 0.4F ? 0xFFE8EDF2 : 0xFF9AA3AD;
            int x = Math.round(chip.x);
            int y = Math.round(chip.y);
            graphics.fill(x, y, x + (chip.life > 0.5F ? 2 : 1), y + 1, color);
        }
    }

    // ---- cut to size ----

    /** The work with {@code left} thou still to come off it, in the box between these corners. */
    void drawSize(GuiGraphics graphics, Operation.Look look, Machine machine, long seed, float left, boolean cutting, int x0, int y0, int x1, int y1) {
        float over = left * THOU;
        switch (look) {
            case BORE -> bore(graphics, seed, over, cutting, x0, y0, x1, y1);
            case FACE -> {
                if (machine == Machine.LATHE) {
                    faceOnLathe(graphics, seed, over, cutting, x0, y0, x1, y1);
                } else {
                    faceOnMill(graphics, seed, over, cutting, x0, y0, x1, y1);
                }
            }
            default -> turn(graphics, seed, over, cutting, x0, y0, x1, y1);
        }
        drawChips(graphics);
    }

    /** A round bar from the side, lit from above, with the light running over it as it turns. */
    private void bar(GuiGraphics graphics, float x0, float x1, float cy, float radius, int color, boolean rough) {
        int from = Math.round(cy - radius);
        int to = Math.round(cy + radius);
        int left = Math.round(x0);
        int right = Math.round(x1);
        for (int y = from; y < to; y++) {
            float across = Mth.clamp((y + 0.5F - cy) / radius, -1.0F, 1.0F);
            float off = across + 0.35F;
            float lit = 0.36F + 0.5F * Mth.sqrt(Math.max(0.0F, 1.0F - off * off / 1.83F)) + 0.28F * (float) Math.exp(-off * off * 30.0F);
            float round = (float) Math.asin(across) / Mth.TWO_PI + turned;
            float grain = (rough ? 0.09F : 0.035F) * Mth.sin(round * Mth.TWO_PI * 5.0F) + (rough ? 0.05F : 0.03F) * Mth.sin(round * Mth.TWO_PI * 11.0F);
            graphics.fill(left, y, right, y + 1, Ink.shade(color, lit + grain));
        }
    }

    private void chuck(GuiGraphics graphics, int x0, float cy, int width, float reach) {
        bar(graphics, x0, x0 + width, cy, 42.0F, 0xFF6C757F, false);
        graphics.fill(x0 + width - 2, Math.round(cy - 42), x0 + width - 1, Math.round(cy + 42), 0xFF3A4048);
        // Its jaws go round with it.
        for (int jaw = 0; jaw < 3; jaw++) {
            float angle = (turned + jaw / 3.0F) * Mth.TWO_PI;
            if (Mth.cos(angle) > -0.1F) {
                float at = cy + Mth.sin(angle) * reach;
                int half = Math.max(2, Math.round(5.0F * Mth.cos(angle)));
                graphics.fill(x0 + width - 9, Math.round(at) - half, x0 + width + 9, Math.round(at) + half, Ink.shade(0xFF7E8893, 0.7F + 0.4F * Mth.cos(angle)));
            }
        }
    }

    /** Where the size to get to is, right across, so there's something to see it come down to. */
    private static void mark(GuiGraphics graphics, int x0, int x1, float y) {
        int at = Math.round(y);
        for (int x = x0; x < x1; x += 7) {
            graphics.fill(x, at, Math.min(x1, x + 4), at + 1, MARK);
        }
    }

    private static void markDown(GuiGraphics graphics, float x, int y0, int y1) {
        int at = Math.round(x);
        for (int y = y0; y < y1; y += 7) {
            graphics.fill(at, y, at + 1, Math.min(y1, y + 4), MARK);
        }
    }

    private void turn(GuiGraphics graphics, long seed, float over, boolean cutting, int x0, int y0, int x1, int y1) {
        float cy = y0 + (y1 - y0) * 0.44F;
        float size = 14.0F + (seed & 7);
        float raw = size + 26.0F;
        chuck(graphics, x0, cy, 26, raw * 0.8F);
        int from = x0 + 74;
        int to = x1 - 60;
        bar(graphics, x0 + 32, from, cy, raw, STEEL, true);
        bar(graphics, to, x1 - 34, cy, raw, STEEL, true);
        bar(graphics, from, to, cy, size + over, CUT, false);
        // The tailstock's center, that holds the other end.
        Ink.patch(graphics, x1 - 34, cy, x1 - 22, cy - 7, x1 - 22, cy + 7, x1 - 34, cy, 0xFF8C96A1);
        bar(graphics, x1 - 22, x1, cy, 12.0F, 0xFF59626C, false);
        mark(graphics, from, to, cy - size);
        mark(graphics, from, to, cy + size - 1);
        // A wide tool, coming in from underneath.
        float edge = cy + size + over;
        int middle = (from + to) / 2;
        graphics.fill(from + 1, Math.round(edge), to - 1, Math.round(edge) + 3, TIP);
        Ink.patch(graphics, from + 1, edge + 3, to - 1, edge + 3, middle + 14, edge + 15, middle - 14, edge + 15, TOOL);
        graphics.fill(middle - 14, Math.round(edge) + 14, middle + 14, y1, IRON);
        graphics.fill(middle - 14, Math.round(edge) + 14, middle - 12, y1, 0xFF6A747F);
        if (cutting) {
            spray(from + random.nextFloat() * (to - from), edge, 0.0F, 1);
        }
    }

    private void faceOnLathe(GuiGraphics graphics, long seed, float over, boolean cutting, int x0, int y0, int x1, int y1) {
        float cy = y0 + (y1 - y0) * 0.5F;
        float size = x0 + 84 + (seed & 15);
        float face = size + over;
        chuck(graphics, x0, cy, 26, 22.0F);
        bar(graphics, x0 + 32, x0 + 52, cy, 26.0F, STEEL, true);
        bar(graphics, x0 + 52, face - 2, cy, 46.0F, STEEL, true);
        bar(graphics, face - 2, face, cy, 46.0F, CUT, false);
        markDown(graphics, size, Math.round(cy - 50), Math.round(cy + 50));
        // The tool goes from the rim to the middle and back.
        float at = cy + 4.0F + 40.0F * (0.5F + 0.5F * Mth.cos(turned * 2.0F));
        Ink.patch(graphics, face, at, face + 9, at - 6, face + 9, at + 6, face, at + 3, TIP);
        graphics.fill(Math.round(face) + 9, Math.round(at) - 6, Math.round(face) + 46, Math.round(at) + 8, TOOL);
        graphics.fill(Math.round(face) + 34, Math.round(at) - 12, x1, Math.round(at) + 14, IRON);
        graphics.fill(Math.round(face) + 34, Math.round(at) - 12, x1, Math.round(at) - 10, 0xFF6A747F);
        if (cutting) {
            spray(face, at, 30.0F, 1);
        }
    }

    /** A block of metal from the side, cut through: with the hatching that's drawn on what's been cut. */
    private static void block(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
        if (x1 <= x0 || y1 <= y0) {
            return;
        }
        graphics.fillGradient(x0, y0, x1, y1, 0xFFA3ACB5, 0xFF7B858F);
        graphics.enableScissor(x0, y0, x1, y1);
        for (int x = x0 - (y1 - y0) - x0 % 9; x < x1; x += 9) {
            Ink.line(graphics, x, y1, x + (y1 - y0), y0, 1.0F, 0x38303840);
        }
        graphics.flush();
        graphics.disableScissor();
        graphics.fill(x0, y0, x1, y0 + 1, 0xFFD0D7DD);
        graphics.fill(x0, y1 - 1, x1, y1, 0xFF505860);
    }

    private void bore(GuiGraphics graphics, long seed, float over, boolean cutting, int x0, int y0, int x1, int y1) {
        int cx = (x0 + x1) / 2;
        float size = 38.0F + (seed & 7);
        float half = size - over;
        int top = y0 + 26;
        block(graphics, x0 + 12, top, Math.round(cx - half), y1 - 6);
        block(graphics, Math.round(cx + half), top, x1 - 12, y1 - 6);
        graphics.fillGradient(Math.round(cx - half), top, Math.round(cx + half), y1 - 6, 0xFF39424C, 0xFF1F252C);
        graphics.fill(Math.round(cx - half), top, Math.round(cx - half) + 2, y1 - 6, CUT);
        graphics.fill(Math.round(cx + half) - 2, top, Math.round(cx + half), y1 - 6, CUT);
        markDown(graphics, cx - size, y0 + 16, y1 - 2);
        markDown(graphics, cx + size, y0 + 16, y1 - 2);
        // The bar goes up and down in it, with a cutter that sticks out as far as the wall.
        float swing = Mth.cos(turned * Mth.TWO_PI);
        int depth = Math.round(top + 34 + 22.0F * Mth.sin(turned * 1.3F));
        graphics.fillGradient(cx - 7, y0, cx + 7, depth, 0xFF9AA4AE, 0xFF5B646E);
        graphics.fill(cx - 3 + Math.round(3 * swing), y0, cx - 1 + Math.round(3 * swing), depth, 0xFFD5DBE0);
        float tip = cx + half * swing;
        graphics.fill(Math.round(Math.min(cx, tip)), depth - 7, Math.round(Math.max(cx, tip)), depth - 3, TOOL);
        graphics.fill(Math.round(tip) - 2, depth - 8, Math.round(tip) + 2, depth - 2, TIP);
        graphics.fill(cx - 13, y0, cx + 13, y0 + 9, IRON);
        if (cutting) {
            spray(cx + (random.nextBoolean() ? half : -half), depth - 5, 0.0F, 1);
        }
    }

    private void faceOnMill(GuiGraphics graphics, long seed, float over, boolean cutting, int x0, int y0, int x1, int y1) {
        float size = y1 - 40.0F - (seed & 7);
        float top = size - over;
        block(graphics, x0 + 22, Math.round(top), x1 - 22, y1 - 12);
        graphics.fill(x0 + 22, Math.round(top), x1 - 22, Math.round(top) + 2, CUT);
        graphics.fill(x0 + 6, y1 - 26, x0 + 22, y1, IRON); // (a vise)
        graphics.fill(x1 - 22, y1 - 26, x1 - 6, y1, IRON);
        graphics.fill(x0 + 6, y1 - 12, x1 - 6, y1, 0xFF3B434C);
        mark(graphics, x0 + 14, x1 - 14, size);
        // A wide cutter, going from side to side over it.
        float cx = (x0 + x1) / 2.0F + (x1 - x0) * 0.24F * Mth.sin(turned * 1.1F);
        bar3(graphics, cx, y0, top - 16, 11.0F);
        bar3(graphics, cx, top - 16, top - 4, 34.0F);
        for (int i = 0; i < 6; i++) {
            float angle = (turned * 2.0F + i / 6.0F) * Mth.TWO_PI;
            if (Mth.cos(angle) > 0.0F) {
                int at = Math.round(cx + 32.0F * Mth.sin(angle));
                graphics.fill(at - 2, Math.round(top) - 8, at + 3, Math.round(top), TIP);
            }
        }
        if (cutting) {
            spray(cx + (random.nextFloat() - 0.5F) * 60.0F, top, 60.0F, 1);
        }
    }

    /** Something round standing up, lit from the left. */
    private void bar3(GuiGraphics graphics, float cx, float y0, float y1, float radius) {
        for (int x = Math.round(cx - radius); x < Math.round(cx + radius); x++) {
            float across = Mth.clamp((x + 0.5F - cx) / radius, -1.0F, 1.0F);
            float lit = 0.4F + 0.6F * Mth.sqrt(Math.max(0.0F, 1.0F - (across + 0.4F) * (across + 0.4F) / 2.0F));
            graphics.fill(x, Math.round(y0), x + 1, Math.round(y1), Ink.shade(0xFF8D97A2, lit));
        }
    }

    // ---- a line to follow ----

    /** How high a line's units are on a plate between {@code y0} and {@code y1}, in dots. */
    static float unit(int y0, int y1) {
        return (y1 - y0) / 2.0F / 1.2F;
    }

    /**
     * A plate with a line on it, how it's been cut so far, and the cutter.
     *
     * @param cut   where the cutter's been, one for each of the line's points it's passed
     * @param along how far along the cutter is, from 0 to 1
     * @param at    where the cutter is, in the line's units
     */
    void drawLine(GuiGraphics graphics, float[] line, float[] cut, int points, float along, float at, boolean cutting, int x0, int y0, int x1, int y1) {
        graphics.fillGradient(x0 + 6, y0 + 4, x1 - 6, y1 - 4, BLUE, 0xFF1C3568);
        graphics.fill(x0 + 6, y0 + 4, x1 - 6, y0 + 5, 0xFF6F86B8);
        graphics.fill(x0 + 6, y1 - 5, x1 - 6, y1 - 4, 0xFF101F3E);
        for (int[] hole : new int[][] {{x0 + 13, y0 + 11}, {x1 - 13, y0 + 11}, {x0 + 13, y1 - 11}, {x1 - 13, y1 - 11}}) {
            Ink.disc(graphics, hole[0], hole[1], 3.0F, 0xFF0C1830);
        }
        float left = x0 + 24;
        float step = (x1 - x0 - 48.0F) / (Cutting.POINTS - 1);
        float middle = (y0 + y1) / 2.0F;
        float unit = unit(y0, y1);
        // What's cut: a groove as wide as the cutter, with a bright edge.
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < points; i++) {
                float xa = left + i * step;
                float ya = middle - cut[i] * unit;
                boolean last = i == points - 1;
                float xb = last ? left + along * (Cutting.POINTS - 1) * step : xa + step;
                float yb = middle - (last ? at : cut[i + 1]) * unit;
                Ink.line(graphics, xa, ya, xb, yb, pass == 0 ? 11.0F : 8.0F, pass == 0 ? 0xFFC9D2DB : 0xFF0E1115);
                Ink.disc(graphics, xa, ya, pass == 0 ? 5.5F : 4.0F, pass == 0 ? 0xFFC9D2DB : 0xFF0E1115);
            }
        }
        for (int i = 0; i < Cutting.POINTS - 1; i++) {
            boolean passed = i < points - 1;
            Ink.line(graphics, left + i * step, middle - line[i] * unit, left + (i + 1) * step, middle - line[i + 1] * unit, 1.6F, passed ? 0xB0FFC83D : 0xFFFFF4D0);
        }
        float x = left + along * (Cutting.POINTS - 1) * step;
        float y = middle - at * unit;
        Ink.disc(graphics, x, y, 6.0F, 0xFF59626C);
        for (int i = 0; i < 4; i++) {
            float from = turned * 1.7F + i / 4.0F;
            Ink.arc(graphics, x, y, 1.0F, 5.0F, from, from + 0.13F, 0xFFD7DEE4);
        }
        Ink.disc(graphics, x, y, 1.2F, 0xFFE8C34A);
        graphics.flush();
        if (cutting) {
            spray(x, y, -40.0F, 1);
        }
        drawChips(graphics);
    }
}
