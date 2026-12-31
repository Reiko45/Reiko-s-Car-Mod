package com.reiko.cars.client.springs;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.springs.DamperSums;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringSums;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * What a spring pushes back with the further it's pushed down, with a dot where a car's weight puts it and a line where its turns touch; or what oil does the faster it's moved, coming
 * out over the line and going in under it. An ordinary one's is there in gray to go by.
 */
final class SpringGraph {
    private static final int GRID = 0xFF2D343D;
    private static final int AXIS = 0xFF5B6674;
    private static final int PLAIN = 0xFF7B8592;
    private static final int LINE = 0xFFFFC83D;
    private static final int OTHER = 0xFF6FC3FF;
    private static final int RED = 0xFFFF7A6B;
    private static final int GREEN = 0xFF7BD88F;
    private static final int SAYS = 0xFFAEB7C2;
    /** As far as a spring's drawn, in millimeters, and as hard as it pushes, in newtons; and the same for a shock's, in meters a second. */
    private static final float DEEP = 320.0F;
    private static final float HARD = 9000.0F;
    private static final float FAST = 1.0F;
    private static final float STIFF = 6000.0F;

    private SpringGraph() {
    }

    /** Draws it between those two corners, for a car that rests {@code load} newtons on each of its springs. */
    static void draw(GuiGraphics graphics, Font font, SpringDesign design, float load, int x0, int y0, int x1, int y1) {
        for (int i = 1; i < 4; i++) {
            graphics.fill(x0 + (x1 - x0) * i / 4, y0, x0 + (x1 - x0) * i / 4 + 1, y1, GRID);
            graphics.fill(x0, y0 + (y1 - y0) * i / 4, x1, y0 + (y1 - y0) * i / 4 + 1, GRID);
        }
        if (design.what.isDry()) {
            spring(graphics, font, design, load, x0, y0, x1, y1);
        } else {
            shock(graphics, font, design, x0, y0, x1, y1);
        }
    }

    private static void spring(GuiGraphics graphics, Font font, SpringDesign design, float load, int x0, int y0, int x1, int y1) {
        float wide = x1 - x0;
        float tall = y1 - y0;
        SpringSums plain = SpringDesign.plain(design.what).coil();
        SpringSums coil = design.coil();
        graphics.drawManaged(() -> {
            curve(graphics, plain, x0, y1, wide, tall, PLAIN);
            curve(graphics, coil, x0, y1, wide, tall, LINE);
            float room = x0 + Math.min(1.0F, coil.room() / DEEP) * wide;
            Ink.line(graphics, room, y0, room, y1, 1.0F, RED);
            float down = coil.down(load);
            float x = x0 + Math.min(1.0F, down / DEEP) * wide;
            float y = y1 - Math.min(1.0F, load / HARD) * tall;
            float bump = x0 + Math.min(1.0F, coil.bump(load) / DEEP) * wide;
            Ink.line(graphics, x, y, bump, y, 1.0F, 0x807BD88F);
            Ink.disc(graphics, x, y, 2.8F, 0xFF15181C);
            Ink.disc(graphics, x, y, 2.0F, coil.safe(load) >= 1.0F ? GREEN : RED);
        });
        said(graphics, font, "graph.down", x1 - 2, y1 - 9);
        graphics.drawString(font, says("graph.force"), x0 + 2, y0 + 2, SAYS, false);
    }

    private static void curve(GuiGraphics graphics, SpringSums coil, int x0, int y1, float wide, float tall, int color) {
        float before = 0.0F;
        int steps = 44;
        for (int i = 1; i <= steps; i++) {
            float far = Math.min(DEEP * i / steps, coil.room());
            float force = Math.min(HARD, coil.force(far));
            Ink.line(graphics, x0 + DEEP * (i - 1) / steps / DEEP * wide, y1 - before / HARD * tall, x0 + far / DEEP * wide, y1 - force / HARD * tall, 1.4F, color);
            before = force;
            if (far >= coil.room() || force >= HARD) {
                return;
            }
        }
    }

    private static void shock(GuiGraphics graphics, Font font, SpringDesign design, int x0, int y0, int x1, int y1) {
        float wide = x1 - x0;
        float zero = Mth.lerp(0.64F, y0, y1);
        DamperSums plain = SpringDesign.plain(design.what).damper();
        DamperSums damper = design.damper();
        graphics.fill(x0, (int) zero, x1, (int) zero + 1, AXIS);
        graphics.drawManaged(() -> {
            for (boolean in : new boolean[] {false, true}) {
                pushes(graphics, plain, in, x0, wide, zero, y0, y1, PLAIN);
                pushes(graphics, damper, in, x0, wide, zero, y0, y1, in ? OTHER : LINE);
            }
        });
        graphics.drawString(font, says("graph.out"), x0 + 2, y0 + 2, LINE, false);
        graphics.drawString(font, says("graph.in"), x0 + 2, y1 - 9, OTHER, false);
        said(graphics, font, "graph.speed", x1 - 2, (int) zero - 9);
    }

    private static void pushes(GuiGraphics graphics, DamperSums damper, boolean in, int x0, float wide, float zero, int y0, int y1, int color) {
        float each = (zero - y0) / STIFF * (in ? 1.0F : -1.0F);
        float before = zero;
        int steps = 24;
        for (int i = 1; i <= steps; i++) {
            float y = Mth.clamp(zero + damper.force(FAST * i / steps, in) * each, y0, y1);
            Ink.line(graphics, x0 + wide * (i - 1) / steps, before, x0 + wide * i / steps, y, 1.4F, color);
            before = y;
        }
    }

    private static Component says(String key) {
        return SpringScreen.say(key);
    }

    private static void said(GuiGraphics graphics, Font font, String key, int right, int y) {
        Component text = says(key);
        graphics.drawString(font, text, right - font.width(text), y, SAYS, false);
    }
}
