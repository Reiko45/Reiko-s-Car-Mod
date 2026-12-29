package com.reiko.cars.client.sheet;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.SheetTool;
import com.reiko.cars.sheet.Stroke;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** A panel's pattern, laid out flat and seen from straight above, with the light coming from its top left corner so that whatever stands up shows. */
final class PatternView {
    /** How many texels there are to a pixel of the pattern. */
    private static final int FINE = 6;
    private static final int INK = 0x14171B;

    private final ResourceLocation id;
    private final int end;
    @Nullable
    private DynamicTexture texture;
    @Nullable
    private PanelShape shows;

    PatternView(int end) {
        this.end = end;
        this.id = ReikoCars.id("dynamic/sheet_pattern_" + end);
    }

    /** Draws {@code shape} with its corners at those places. */
    void draw(GuiGraphics graphics, PanelShape shape, int x, int y, int width, int height) {
        int across = shape.panel.width * FINE;
        int down = shape.panel.height * FINE;
        NativeImage image = texture == null ? null : texture.getPixels();
        if (image == null || image.getWidth() != across || image.getHeight() != down) {
            close();
            texture = new DynamicTexture(across, down, false);
            texture.setFilter(true, false);
            Minecraft.getInstance().getTextureManager().register(id, texture);
            image = texture.getPixels();
        }
        if (shows != shape && image != null) {
            paint(shape, end, image);
            texture.upload();
            shows = shape;
        }
        graphics.blit(id, x, y, width, height, 0.0F, 0.0F, across, down, across, down);
    }

    void close() {
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(id);
            texture = null;
            shows = null;
        }
    }

    private static void paint(PanelShape shape, int end, NativeImage image) {
        int across = image.getWidth();
        int down = image.getHeight();
        float[] high = new float[across * down];
        for (int y = 0; y < down; y++) {
            for (int x = 0; x < across; x++) {
                high[y * across + x] = shape.height((x + 0.5F) / FINE, (y + 0.5F) / FINE, end);
            }
        }
        boolean beads = shape.strokes.stream().anyMatch(stroke -> stroke.tool() == SheetTool.BEAD);
        int metal = Paint.rgb(shape.metal.bare);
        for (int y = 0; y < down; y++) {
            for (int x = 0; x < across; x++) {
                float px = (x + 0.5F) / FINE;
                float py = (y + 0.5F) / FINE;
                float here = high[y * across + x];
                float dx = (high[y * across + Math.min(across - 1, x + 1)] - high[y * across + Math.max(0, x - 1)]) * FINE / 2.0F;
                float dy = (high[Math.min(down - 1, y + 1) * across + x] - high[Math.max(0, y - 1) * across + x]) * FINE / 2.0F;
                if (beads) {
                    dx += 1.3F * (shape.beaded(px + 0.17F, py, end) - shape.beaded(px - 0.17F, py, end)) / 0.34F * 0.5F;
                    dy += 1.3F * (shape.beaded(px, py + 0.17F, end) - shape.beaded(px, py - 0.17F, end)) / 0.34F * 0.5F;
                }
                float light = 0.8F - 0.24F * Mth.clamp((dx * 0.7F + dy) / Mth.sqrt(1.0F + dx * dx + dy * dy), -1.0F, 1.0F) * 1.2F + here * 0.035F;
                // A fine line for every pixel it stands up, as on a map, and a little grain along the sheet.
                float slope = Math.max(0.15F, Mth.sqrt(dx * dx + dy * dy));
                float line = Math.abs(here - Math.round(here)) / slope;
                if (here > 0.4F && line < 0.09F) {
                    light *= 0.88F;
                }
                light *= 1.0F + 0.018F * (((y * 7919 + (y >> 2) * 104729 & 15) - 7.5F) / 7.5F);
                light -= 0.2F * shape.rough(px, py, end) * ((x * 31 + y * 17) % 7 < 2 ? 1.0F : 0.0F);
                put(image, x, y, shaded(metal, light));
            }
        }
        for (int i = 0; i < shape.strokes.size(); i++) {
            Stroke stroke = shape.strokes.get(i);
            if (!stroke.isOn(end)) {
                continue;
            }
            for (boolean over : PanelShape.sides(stroke)) {
                switch (stroke.tool()) {
                    case SNIPS -> hole(image, shape.corners(i, over));
                    case SCOOP -> scoop(image, shape.corners(i, over), stroke, metal);
                    case LOUVERS -> louvers(image, shape.corners(i, over), stroke, metal);
                    case FIN -> along(image, shape.curve(i, over), shape, metal, true);
                    case RIVETS -> along(image, shape.curve(i, over), shape, metal, false);
                    default -> {
                    }
                }
            }
        }
    }

    private static int shaded(int rgb, float light) {
        int r = Mth.clamp(Math.round((rgb >> 16 & 255) * light), 0, 255);
        int g = Mth.clamp(Math.round((rgb >> 8 & 255) * light), 0, 255);
        int b = Mth.clamp(Math.round((rgb & 255) * light), 0, 255);
        return r << 16 | g << 8 | b;
    }

    private static void put(NativeImage image, int x, int y, int rgb) {
        if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()) {
            image.setPixelRGBA(x, y, 0xFF000000 | (rgb & 255) << 16 | rgb & 0xFF00 | rgb >> 16 & 255);
        }
    }

    private static void box(NativeImage image, float x0, float y0, float x1, float y1, int rgb) {
        for (int y = Math.round(y0 * FINE); y < Math.round(y1 * FINE); y++) {
            for (int x = Math.round(x0 * FINE); x < Math.round(x1 * FINE); x++) {
                put(image, x, y, rgb);
            }
        }
    }

    private static void hole(NativeImage image, float[] at) {
        box(image, at[0], at[1], at[2], at[3], INK);
        box(image, at[0], at[1], at[2], at[1] + 0.34F, 0x050607);
        box(image, at[0], at[1], at[0] + 0.34F, at[3], 0x050607);
    }

    private static void scoop(NativeImage image, float[] at, Stroke stroke, int metal) {
        box(image, at[0] - 0.17F, at[1] - 0.17F, at[2] + 0.17F, at[3] + 0.17F, shaded(metal, 0.45F));
        float deep = at[3] - at[1];
        for (float y = at[1]; y < at[3]; y += 1.0F / FINE) {
            float along = (y - at[1]) / deep;
            float up = stroke.backward() ? along : 1.0F - along;
            box(image, at[0], y, at[2], y + 1.0F / FINE + 0.01F, shaded(metal, 0.86F + 0.22F * up));
        }
        // Its mouth, at whichever end that is, and the shine down one side.
        float mouth = Math.min(1.0F, deep * 0.3F);
        float from = stroke.backward() ? at[3] - mouth : at[1];
        box(image, at[0] + 0.34F, from + 0.17F, at[2] - 0.34F, from + mouth, INK);
        box(image, at[0], at[1], at[0] + 0.17F, at[3], shaded(metal, 1.25F));
        box(image, at[2] - 0.17F, at[1], at[2], at[3], shaded(metal, 0.62F));
    }

    private static void louvers(NativeImage image, float[] at, Stroke stroke, int metal) {
        int rows = Math.max(1, Math.round((at[3] - at[1]) / 1.4F));
        float step = (at[3] - at[1]) / rows;
        for (int i = 0; i < rows; i++) {
            float y = at[1] + i * step;
            box(image, at[0], y + step * 0.16F, at[2], y + step * 0.84F, shaded(metal, 1.12F));
            float slot = stroke.backward() ? y + step * 0.16F : y + step * 0.62F;
            box(image, at[0] + 0.17F, slot, at[2] - 0.17F, slot + step * 0.24F, INK);
        }
    }

    private static void along(NativeImage image, float[] curve, PanelShape shape, int metal, boolean solid) {
        float left = 0.0F;
        for (int i = 0; i + 3 < curve.length; i += 2) {
            float dx = curve[i + 2] - curve[i];
            float dy = curve[i + 3] - curve[i + 1];
            float length = Mth.sqrt(dx * dx + dy * dy);
            for (float at = left; at < length; at += solid ? 0.12F : 1.2F) {
                float x = curve[i] + dx * at / length;
                float y = curve[i + 1] + dy * at / length;
                box(image, x - 0.25F, y - 0.25F, x + 0.34F, y + 0.34F, shaded(metal, 0.5F));
                box(image, x - 0.25F, y - 0.25F, x + 0.17F, y + 0.17F, shaded(metal, 1.25F));
            }
            left = solid ? 0.0F : (float) (Math.ceil((length - left) / 1.2F) * 1.2F + left - length);
        }
    }
}
