package com.reiko.cars.client.sheet;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.SheetMesh;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.SheetTool;
import com.reiko.cars.sheet.Stroke;
import net.minecraft.util.Mth;

/**
 * What there is to a hand-made panel's metal that's too fine to be its shape: light along the top of a crease and dark along the bottom, beads
 * rolled into it, the welds round what's been put on, and the dings where it wasn't worked evenly.
 */
public final class PanelPaint {
    private PanelPaint() {
    }

    /** {@code texels}, a picture that's {@code width} by {@code height}, with the pattern in it marked as the shape of {@code mesh} says. */
    public static int[] on(PartMesh mesh, int width, int height, int[] texels) {
        PanelShape shape = mesh.shape();
        SheetMesh.Dab at = SheetMesh.pattern(mesh);
        if (shape == null || at == null || shape.strokes.isEmpty()) {
            return texels;
        }
        int[] out = texels.clone();
        int end = SheetMesh.end(mesh);
        Panel panel = shape.panel;
        // How high it is, twice to a pixel.
        int across = panel.width * 2 + 1;
        int down = panel.height * 2 + 1;
        float[] high = new float[across * down];
        for (int y = 0; y < down; y++) {
            for (int x = 0; x < across; x++) {
                high[y * across + x] = shape.height(x / 2.0F, y / 2.0F, end);
            }
        }
        for (int v = Mth.floor(at.v0()); v < Mth.ceil(at.v1()); v++) {
            for (int u = Mth.floor(at.u0()); u < Mth.ceil(at.u1()); u++) {
                if (u < 0 || v < 0 || u >= width || v >= height) {
                    continue;
                }
                float x = Mth.clamp((u + 0.5F - at.u0()) / (at.u1() - at.u0()), 0.0F, 1.0F) * panel.width;
                float y = Mth.clamp((v + 0.5F - at.v0()) / (at.v1() - at.v0()), 0.0F, 1.0F) * panel.height;
                float light = light(shape, high, across, down, x, y, end);
                int was = out[v * width + u];
                out[v * width + u] = was & 0xFF000000 | shade(was >> 16 & 255, light) << 16 | shade(was >> 8 & 255, light) << 8 | shade(was & 255, light);
            }
        }
        return out;
    }

    private static int shade(int value, float light) {
        return Mth.clamp(Math.round(value * light), 0, 255);
    }

    private static float sample(float[] high, int across, int down, float x, float y) {
        float u = Mth.clamp(x * 2.0F, 0.0F, across - 1.001F);
        float v = Mth.clamp(y * 2.0F, 0.0F, down - 1.001F);
        int i = (int) u;
        int j = (int) v;
        return Mth.lerp(v - j, Mth.lerp(u - i, high[j * across + i], high[j * across + i + 1]), Mth.lerp(u - i, high[(j + 1) * across + i], high[(j + 1) * across + i + 1]));
    }

    private static float light(PanelShape shape, float[] high, int across, int down, float x, float y, int end) {
        float middle = sample(high, across, down, x, y);
        float bend = sample(high, across, down, x + 0.75F, y) + sample(high, across, down, x - 0.75F, y) + sample(high, across, down, x, y + 0.75F) + sample(high, across, down, x, y - 0.75F)
                - 4.0F * middle;
        float light = 1.0F - 0.075F * Mth.clamp(bend, -1.6F, 1.9F);
        // A bead's lit from the front, whichever way it's been rolled.
        float bead = 0.3F * (shape.beaded(x, y + 0.2F, end) - shape.beaded(x, y - 0.2F, end)) + 0.2F * (shape.beaded(x + 0.2F, y, end) - shape.beaded(x - 0.2F, y, end));
        light += Mth.clamp(-bead * 1.6F, -0.3F, 0.18F);
        float rough = shape.rough(x, y, end);
        if (rough > 0.02F) {
            light += 0.16F * rough * (ding(x * 1.7F, y * 1.7F) - 0.5F);
        }
        for (int i = 0; i < shape.strokes.size(); i++) {
            Stroke stroke = shape.strokes.get(i);
            if (stroke.tool() == SheetTool.SCOOP && stroke.isOn(end)) {
                for (boolean over : PanelShape.sides(stroke)) {
                    float[] box = shape.corners(i, over);
                    float dx = Math.max(0.0F, Math.max(box[0] - x, x - box[2]));
                    float dy = Math.max(0.0F, Math.max(box[1] - y, y - box[3]));
                    float away = Mth.sqrt(dx * dx + dy * dy);
                    if (away < 0.45F) { // its weld: a row of little dimes, more or less alike
                        light *= 0.86F + 0.14F * Mth.sin((dx > dy ? y : x) * (7.0F + (100 - stroke.even()) * 0.04F));
                    } else if (away < 1.1F) {
                        light *= 0.93F;
                    }
                }
            }
        }
        return Mth.clamp(light, 0.45F, 1.12F);
    }

    /** From 0 to 1: where a hammer's landed. */
    private static float ding(float x, float y) {
        int ix = Mth.floor(x);
        int iy = Mth.floor(y);
        float best = 1.0F;
        for (int j = -1; j <= 1; j++) {
            for (int i = -1; i <= 1; i++) {
                int h = (ix + i) * 374761393 + (iy + j) * 668265263;
                h = (h ^ h >>> 13) * 1274126177;
                float dx = ix + i + (h & 255) / 255.0F - x;
                float dy = iy + j + (h >> 8 & 255) / 255.0F - y;
                best = Math.min(best, dx * dx + dy * dy);
            }
        }
        return Mth.sqrt(best);
    }
}
