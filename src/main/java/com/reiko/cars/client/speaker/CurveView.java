package com.reiko.cars.client.speaker;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxTuning;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** How loud a speaker box plays every note there is down there, drawn as a line: low ones to the left. Its port's note is a mark on that, to be dragged to where it should be. */
final class CurveView {
    /** What the drawing goes from and to: in hertz, each twice the last as far on as the one before; and in decibels. */
    private static final float LOW = 16.0F;
    private static final float HIGH = 160.0F;
    private static final float QUIET = 95.0F;
    private static final float LOUD = 145.0F;
    /** Where most of the bass there is in music is. */
    private static final float MUSIC_LOW = 32.0F;
    private static final float MUSIC_HIGH = 80.0F;
    private static final int[] MARKS = {20, 30, 40, 60, 80, 120};

    private static final int LINE = 0xFFFFC83D;
    private static final int WAS = 0x80B9C0C9;
    private static final int PALE = 0xFFB9C0C9;
    private static final int TUNED = 0xFF6FD3FF;

    private float x0;
    private float y0;
    private float x1;
    private float y1;

    void frame(float x0, float y0, float x1, float y1) {
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
    }

    float x(float hertz) {
        return x0 + (x1 - x0) * (float) (Math.log(Mth.clamp(hertz, LOW, HIGH) / LOW) / Math.log(HIGH / LOW));
    }

    /** Which note's at {@code x} on the screen, in hertz. */
    float hertz(double x) {
        return LOW * (float) Math.pow(HIGH / LOW, Mth.clamp((x - x0) / (x1 - x0), 0.0, 1.0));
    }

    private float y(float loud) {
        return y1 - (y1 - y0) * Mth.clamp((loud - QUIET) / (LOUD - QUIET), 0.0F, 1.0F);
    }

    /** Whether the mark's near enough to {@code x} to take hold of. */
    boolean isMark(BoxDesign design, double x, double y) {
        return design.kind() != BoxTuning.SEALED && Math.abs(x(design.tuning().tuned) - x) < 7.0 && y > y0 && y < y1;
    }

    /** Draws it; {@code was}, if there is one, is what it was like before the last change, and {@code playing} the note that's being heard, or 0. */
    void draw(GuiGraphics graphics, Font font, BoxDesign design, @Nullable BoxDesign was, float playing, boolean held) {
        BoxTuning tuning = design.tuning();
        graphics.fill((int) x(MUSIC_LOW), (int) y0, (int) x(MUSIC_HIGH), (int) y1, 0x16FFFFFF);
        for (int hertz : MARKS) {
            int x = Math.round(x(hertz));
            graphics.fill(x, (int) y0, x + 1, (int) y1, 0x28FFFFFF);
            String says = Integer.toString(hertz);
            graphics.drawString(font, says, x - font.width(says) / 2, (int) y1 + 2, PALE, false);
        }
        for (int loud = 100; loud <= 140; loud += 10) {
            int y = Math.round(y(loud));
            graphics.fill((int) x0, y, (int) x1, y + 1, 0x18FFFFFF);
            if (loud % 20 == 0) {
                graphics.drawString(font, Integer.toString(loud), (int) x0 - 20, y - 3, PALE, false);
            }
        }
        Component music = BoxScreen.say("curve.music");
        graphics.drawString(font, music, Math.round((x(MUSIC_LOW) + x(MUSIC_HIGH)) / 2.0F) - font.width(music) / 2, (int) y1 - 10, 0x70FFFFFF, false);
        graphics.drawManaged(() -> {
            if (was != null && !was.tuning().equals(tuning)) {
                line(graphics, was.tuning(), 1.2F, WAS);
            }
            // (Filled in under it, so what's loud looks it.)
            float before = x0;
            for (int hertz = (int) LOW; hertz < HIGH; hertz++) {
                float next = x(hertz + 1);
                Ink.patch(graphics, before, y(tuning.loud(hertz)), next, y(tuning.loud(hertz + 1)), next, y1, before, y1, 0x30FFC83D);
                before = next;
            }
            line(graphics, tuning, 2.0F, LINE);
            if (design.kind() != BoxTuning.SEALED) {
                float x = x(tuning.tuned);
                Ink.line(graphics, x, y0 + 8.0F, x, y1, held ? 2.0F : 1.2F, TUNED);
                Ink.disc(graphics, x, y(tuning.loud(Math.round(tuning.tuned))), held ? 4.6F : 3.6F, 0xFF15181C);
                Ink.disc(graphics, x, y(tuning.loud(Math.round(tuning.tuned))), held ? 3.6F : 2.6F, held ? 0xFFFFFFFF : TUNED);
            }
            if (playing > 0.0F) {
                float x = x(playing);
                float y = y(tuning.loud(Math.round(playing)));
                Ink.line(graphics, x, y, x, y1, 1.0F, 0xA0FFFFFF);
                Ink.disc(graphics, x, y, 4.0F, 0xFFFFFFFF);
                Ink.disc(graphics, x, y, 2.6F, 0xFFE0443A);
            }
        });
        if (design.kind() != BoxTuning.SEALED) {
            Component says = BoxScreen.say("hertz", Math.round(tuning.tuned));
            int x = Mth.clamp(Math.round(x(tuning.tuned)) - font.width(says) / 2, (int) x0, (int) x1 - font.width(says));
            graphics.drawString(font, says, x, (int) y0 - 2, TUNED, true);
        }
    }

    private void line(GuiGraphics graphics, BoxTuning tuning, float wide, int color) {
        for (int hertz = (int) LOW; hertz < HIGH; hertz++) {
            Ink.line(graphics, x(hertz), y(tuning.loud(hertz)), x(hertz + 1), y(tuning.loud(hertz + 1)), wide, color);
        }
    }
}
