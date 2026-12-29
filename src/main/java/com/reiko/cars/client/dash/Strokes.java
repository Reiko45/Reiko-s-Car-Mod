package com.reiko.cars.client.dash;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** What the game's own drawing on screens hasn't got: slanted lines, curves, circles and boxes with round corners. */
public final class Strokes {
    private Strokes() {
    }

    /** Four corners, whichever way round they come: both sides of it show. */
    public static void quad(GuiGraphics graphics, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        Matrix4f pose = graphics.pose().last().pose();
        VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());
        // (Only what goes round the one way is drawn, so it's turned over if it doesn't.)
        boolean over = (x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0) + (x2 - x0) * (y3 - y0) - (y2 - y0) * (x3 - x0) > 0.0F;
        consumer.addVertex(pose, x0, y0, 0.0F).setColor(color);
        if (over) {
            consumer.addVertex(pose, x3, y3, 0.0F).setColor(color);
            consumer.addVertex(pose, x2, y2, 0.0F).setColor(color);
            consumer.addVertex(pose, x1, y1, 0.0F).setColor(color);
        } else {
            consumer.addVertex(pose, x1, y1, 0.0F).setColor(color);
            consumer.addVertex(pose, x2, y2, 0.0F).setColor(color);
            consumer.addVertex(pose, x3, y3, 0.0F).setColor(color);
        }
    }

    public static void line(GuiGraphics graphics, float x0, float y0, float x1, float y1, float wide, int color) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float length = Mth.sqrt(dx * dx + dy * dy);
        if (length < 1.0E-4F) {
            return;
        }
        float ox = -dy / length * wide / 2.0F;
        float oy = dx / length * wide / 2.0F;
        quad(graphics, x0 + ox, y0 + oy, x1 + ox, y1 + oy, x1 - ox, y1 - oy, x0 - ox, y0 - oy, color);
    }

    /** A wire from one place to another by way of two more that it's drawn towards. */
    public static void curve(GuiGraphics graphics, float x0, float y0, float ax, float ay, float bx, float by, float x1, float y1, float wide, int color) {
        int steps = 18;
        float px = x0;
        float py = y0;
        for (int i = 1; i <= steps; i++) {
            float t = i / (float) steps;
            float u = 1.0F - t;
            float x = u * u * u * x0 + 3.0F * u * u * t * ax + 3.0F * u * t * t * bx + t * t * t * x1;
            float y = u * u * u * y0 + 3.0F * u * u * t * ay + 3.0F * u * t * t * by + t * t * t * y1;
            line(graphics, px, py, x, y, wide, color);
            px = x;
            py = y;
        }
    }

    public static void circle(GuiGraphics graphics, float x, float y, float radius, int color) {
        ellipse(graphics, x, y, radius, radius, color);
    }

    public static void ellipse(GuiGraphics graphics, float x, float y, float across, float up, int color) {
        int sides = Mth.clamp((int) (Math.max(across, up) * 2.0F), 10, 48) / 2 * 2;
        for (int i = 0; i < sides / 2; i++) { // in strips from left to right
            double a = Math.PI * i / (sides / 2.0);
            double b = Math.PI * (i + 1) / (sides / 2.0);
            float xa = x - across * (float) Math.cos(a);
            float xb = x - across * (float) Math.cos(b);
            float ya = up * (float) Math.sin(a);
            float yb = up * (float) Math.sin(b);
            quad(graphics, xa, y - ya, xa, y + ya, xb, y + yb, xb, y - yb, color);
        }
    }

    public static void ring(GuiGraphics graphics, float x, float y, float radius, float wide, int color) {
        arc(graphics, x, y, radius, wide, 0.0F, 360.0F, color);
    }

    /** Part of a ring, from {@code from} degrees (straight up) round clockwise to {@code to}. */
    public static void arc(GuiGraphics graphics, float x, float y, float radius, float wide, float from, float to, int color) {
        int steps = Math.max(4, Math.round(Math.abs(to - from) / 12.0F));
        for (int i = 0; i < steps; i++) {
            double a = Math.toRadians(from + (to - from) * i / steps);
            double b = Math.toRadians(from + (to - from) * (i + 1) / steps);
            float in = radius - wide;
            quad(graphics, x + radius * (float) Math.sin(a), y - radius * (float) Math.cos(a), x + radius * (float) Math.sin(b), y - radius * (float) Math.cos(b),
                    x + in * (float) Math.sin(b), y - in * (float) Math.cos(b), x + in * (float) Math.sin(a), y - in * (float) Math.cos(a), color);
        }
    }

    /** A box with round corners. */
    public static void box(GuiGraphics graphics, float x, float y, float wide, float high, float round, int color) {
        round = Math.min(round, Math.min(wide, high) / 2.0F);
        quad(graphics, x + round, y, x + round, y + high, x + wide - round, y + high, x + wide - round, y, color);
        int steps = Mth.clamp((int) (round * 1.5F), 2, 10);
        for (int i = 0; i < steps; i++) {
            float a = (float) Math.sin(Math.PI / 2.0 * i / steps);
            float b = (float) Math.sin(Math.PI / 2.0 * (i + 1) / steps);
            float da = round - round * Mth.sqrt(1.0F - a * a);
            float db = round - round * Mth.sqrt(Math.max(0.0F, 1.0F - b * b));
            float l0 = x + round - round * a;
            float l1 = x + round - round * b;
            quad(graphics, l0, y + da, l0, y + high - da, l1, y + high - db, l1, y + db, color);
            float r0 = x + wide - round + round * a;
            float r1 = x + wide - round + round * b;
            quad(graphics, r0, y + da, r0, y + high - da, r1, y + high - db, r1, y + db, color);
        }
    }

    /** A color part of the way from one to another. */
    public static int mix(int from, int to, float share) {
        return net.minecraft.util.FastColor.ARGB32.lerp(Mth.clamp(share, 0.0F, 1.0F), from, to);
    }
}
