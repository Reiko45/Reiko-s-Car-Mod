package com.reiko.cars.client.dash;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/**
 * What a dash screen's drawn on: so many points across and down, whatever size it's being looked at. Whatever can be tapped says so as it's
 * drawn, and a tap goes to the last thing that was drawn there.
 */
public final class Canvas {
    public static final int WHITE = 0xFFF2F5F8;
    public static final int GRAY = 0xFF9AA6B4;
    public static final int DIM = 0xFF5F6B7A;
    public static final int BACK = 0xFF0C1117;
    public static final int CARD = 0xFF1A222D;
    public static final int RAISED = 0xFF263140;
    public static final int BLUE = 0xFF3F8CFF;
    public static final int GREEN = 0xFF35C46A;
    public static final int RED = 0xFFEF4B45;
    public static final int AMBER = 0xFFF2B134;

    /** What's done about a tap at a point, counted from the top left of what was tapped. */
    public interface Tap {
        void at(float x, float y);
    }

    private record Hit(float x, float y, float w, float h, Tap tap) {
        boolean has(float px, float py) {
            return px >= x && py >= y && px < x + w && py < y + h;
        }
    }

    public final GuiGraphics graphics;
    public final Font font = Minecraft.getInstance().font;
    public final int wide;
    public final int high;
    public final float partialTick;
    /** How many of the picture's own pixels there are to a point. */
    public final int fine;
    /** Where it's being pointed at, or below 0. */
    public final float pointX;
    public final float pointY;
    private final List<Hit> hits = new ArrayList<>();

    public Canvas(GuiGraphics graphics, int wide, int high, int fine, float pointX, float pointY, float partialTick) {
        this.graphics = graphics;
        this.wide = wide;
        this.high = high;
        this.fine = fine;
        this.pointX = pointX;
        this.pointY = pointY;
        this.partialTick = partialTick;
    }

    /** Whether it's one of the tall ones. */
    public boolean isTall() {
        return high > wide;
    }

    // ---- being tapped ----

    public void tappable(float x, float y, float w, float h, Runnable does) {
        hits.add(new Hit(x, y, w, h, (tx, ty) -> does.run()));
    }

    public void tappable(float x, float y, float w, float h, Tap does) {
        hits.add(new Hit(x, y, w, h, does));
    }

    /** Nothing behind there gets a tap. */
    public void cover(float x, float y, float w, float h) {
        hits.add(new Hit(x, y, w, h, (tx, ty) -> {
        }));
    }

    public boolean tap(float x, float y) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit hit = hits.get(i);
            if (hit.has(x, y)) {
                hit.tap.at(x - hit.x, y - hit.y);
                return true;
            }
        }
        return false;
    }

    public boolean isPointedAt(float x, float y, float w, float h) {
        return pointX >= x && pointY >= y && pointX < x + w && pointY < y + h;
    }

    // ---- drawing ----

    public void fill(float x, float y, float w, float h, int color) {
        Strokes.quad(graphics, x, y, x, y + h, x + w, y + h, x + w, y, color);
    }

    public void box(float x, float y, float w, float h, float round, int color) {
        Strokes.box(graphics, x, y, w, h, round, color);
    }

    public void text(Component text, float x, float y, float size, int color) {
        text(text.getVisualOrderText(), x, y, size, color);
    }

    public void text(FormattedCharSequence text, float x, float y, float size, int color) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.scale(size, size, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        pose.popPose();
    }

    public float width(Component text, float size) {
        return font.width(text) * size;
    }

    /** As much of it as there's room for. */
    public void fit(Component text, float x, float y, float room, float size, int color) {
        if (width(text, size) <= room) {
            text(text, x, y, size, color);
            return;
        }
        FormattedText cut = FormattedText.composite(font.substrByWidth(text, Math.max(0, Math.round(room / size) - font.width("..."))), FormattedText.of("..."));
        text(net.minecraft.locale.Language.getInstance().getVisualOrder(cut), x, y, size, color);
    }

    public void middle(Component text, float x, float y, float room, float size, int color) {
        float w = Math.min(room, width(text, size));
        fit(text, x - w / 2.0F, y, room + 0.5F, size, color);
    }

    public void right(Component text, float x, float y, float size, int color) {
        text(text, x - width(text, size), y, size, color);
    }

    /** Over as many lines as it takes, up to {@code most}. Says how far down it got. */
    public float lines(Component text, float x, float y, float room, float size, int color, int most, boolean centered) {
        List<FormattedCharSequence> lines = font.split(text, Math.round(room / size));
        for (int i = 0; i < Math.min(most, lines.size()); i++) {
            float w = centered ? (room - font.width(lines.get(i)) * size) / 2.0F : 0.0F;
            text(lines.get(i), x + w, y, size, color);
            y += 10.0F * size;
        }
        return y;
    }

    public void icon(Icon icon, float x, float y, float size, int color) {
        icon.drawAt(graphics, x, y, size, color);
    }

    /** A round button with a picture on it, its middle there; it's a bit lighter if it's pointed at. */
    public void round(Icon icon, float x, float y, float radius, int back, int front, Runnable does) {
        boolean pointed = isPointedAt(x - radius, y - radius, radius * 2.0F, radius * 2.0F);
        Strokes.circle(graphics, x, y, radius, pointed ? Strokes.mix(back, 0xFFFFFFFF, 0.16F) : back);
        icon(icon, x, y, radius * 1.2F, front);
        if (does != null) {
            tappable(x - radius - 1.0F, y - radius - 1.0F, radius * 2.0F + 2.0F, radius * 2.0F + 2.0F, does);
        }
    }

    /** A wide button with something written on it. */
    public void button(Component text, float x, float y, float w, float h, int back, int front, Runnable does) {
        boolean pointed = isPointedAt(x, y, w, h);
        box(x, y, w, h, Math.min(4.0F, h / 2.0F), pointed ? Strokes.mix(back, 0xFFFFFFFF, 0.14F) : back);
        float size = Math.min(0.9F, (w - 4.0F) / Math.max(1.0F, font.width(text)));
        middle(text, x + w / 2.0F, y + (h - 7.0F * size) / 2.0F, w - 2.0F, size, front);
        if (does != null) {
            tappable(x, y, w, h, does);
        }
    }

    /** The background of a row in a list. */
    public void row(float x, float y, float w, float h, boolean chosen, Runnable does) {
        box(x, y, w, h, 3.0F, chosen ? 0xFF24436F : isPointedAt(x, y, w, h) ? RAISED : CARD);
        if (does != null) {
            tappable(x, y, w, h, does);
        }
    }

    /** How far along something is, 0 to 1. */
    public void bar(float x, float y, float w, float h, float share, int color) {
        box(x, y, w, h, h / 2.0F, 0xFF2B3544);
        float at = w * Mth.clamp(share, 0.0F, 1.0F);
        if (at > h) {
            box(x, y, at, h, h / 2.0F, color);
        }
    }

    public void flush() {
        graphics.flush();
    }
}
