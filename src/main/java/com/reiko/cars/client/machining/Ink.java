package com.reiko.cars.client.machining;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Draws what a screen's rectangles can't: slanting lines, needles, discs and arcs. */
public final class Ink {
    private Ink() {
    }

    /** A patch with these four corners, whichever way round they go. */
    public static void patch(GuiGraphics graphics, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        VertexConsumer to = graphics.bufferSource().getBuffer(RenderType.gui());
        Matrix4f pose = graphics.pose().last().pose();
        // (Only the ones that go round the way a rectangle's do are drawn.)
        boolean turn = (x2 - x0) * (y3 - y1) - (x3 - x1) * (y2 - y0) > 0.0F;
        to.addVertex(pose, x0, y0, 0.0F).setColor(color);
        to.addVertex(pose, turn ? x3 : x1, turn ? y3 : y1, 0.0F).setColor(color);
        to.addVertex(pose, x2, y2, 0.0F).setColor(color);
        to.addVertex(pose, turn ? x1 : x3, turn ? y1 : y3, 0.0F).setColor(color);
    }

    public static void line(GuiGraphics graphics, float x0, float y0, float x1, float y1, float wide, int color) {
        float length = Mth.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0));
        if (length < 0.001F) {
            return;
        }
        float dx = -(y1 - y0) / length * wide / 2.0F;
        float dy = (x1 - x0) / length * wide / 2.0F;
        patch(graphics, x0 + dx, y0 + dy, x0 - dx, y0 - dy, x1 - dx, y1 - dy, x1 + dx, y1 + dy, color);
    }

    /** From {@code inner} to {@code outer} out from the middle, between two angles: in turns, clockwise from the top. */
    public static void arc(GuiGraphics graphics, float cx, float cy, float inner, float outer, float from, float to, int color) {
        int steps = Math.max(1, Mth.ceil(Math.abs(to - from) * Math.max(16.0F, outer * 1.6F)));
        for (int i = 0; i < steps; i++) {
            float a = Mth.lerp((float) i / steps, from, to) * Mth.TWO_PI;
            float b = Mth.lerp((float) (i + 1) / steps, from, to) * Mth.TWO_PI;
            patch(graphics, cx + Mth.sin(a) * inner, cy - Mth.cos(a) * inner, cx + Mth.sin(a) * outer, cy - Mth.cos(a) * outer, cx + Mth.sin(b) * outer,
                    cy - Mth.cos(b) * outer, cx + Mth.sin(b) * inner, cy - Mth.cos(b) * inner, color);
        }
    }

    public static void disc(GuiGraphics graphics, float cx, float cy, float radius, int color) {
        arc(graphics, cx, cy, 0.0F, radius, 0.0F, 1.0F, color);
    }

    /** A color made lighter or darker: 1 is as it is. */
    public static int shade(int color, float by) {
        int r = Mth.clamp(Math.round((color >> 16 & 255) * by), 0, 255);
        int g = Mth.clamp(Math.round((color >> 8 & 255) * by), 0, 255);
        int b = Mth.clamp(Math.round((color & 255) * by), 0, 255);
        return color & 0xFF000000 | r << 16 | g << 8 | b;
    }
}
