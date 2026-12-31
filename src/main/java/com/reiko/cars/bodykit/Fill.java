package com.reiko.cars.bodykit;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What's across an opening in a body kit: bars laid some way or other, or a sheet of something with holes in it. */
public enum Fill {
    /** Nothing at all, for bars of somebody's own, or just a hole. */
    NONE, BARS, UPRIGHTS, GRID, SLANTED, CROSSED, CHEVRONS, RAYS, RINGS, WAVES, TEETH, SLATS,
    MESH(true), HONEYCOMB(true), PUNCHED(true), SOLID(true);

    /** Whether it's one flat sheet, with a picture on it, and not bars. */
    public final boolean isSheet;

    Fill() {
        this(false);
    }

    Fill(boolean sheet) {
        this.isSheet = sheet;
    }

    public Component displayName() {
        return Component.translatable("bodykit.reikocars.fill." + name().toLowerCase(Locale.ROOT));
    }

    /** One bar, from ({@code x0}, {@code y0}) to ({@code x1}, {@code y1}), and how wide it is; {@code tip}: how far its lower edge leans in, 0 to 1. */
    record Bar(float x0, float y0, float x1, float y1, float wide, float tip) {
    }

    /** As many bars as anybody needs. */
    private static final int MOST = 72;

    /** The bars across a room from ({@code x0}, {@code y0}) to ({@code x1}, {@code y1}), y down, {@code pitch} from one to the next, each {@code wide}. */
    List<Bar> bars(float x0, float y0, float x1, float y1, float pitch, float wide) {
        List<Bar> out = new ArrayList<>();
        float w = x1 - x0;
        float h = y1 - y0;
        float mx = (x0 + x1) / 2.0F;
        float my = (y0 + y1) / 2.0F;
        switch (this) {
            case BARS -> across(out, x0, x1, y0, h, pitch, wide, 0.0F);
            case SLATS -> across(out, x0, x1, y0, h, pitch, Math.min(pitch * 0.86F, wide * 2.4F), 1.0F);
            case UPRIGHTS -> upright(out, x0, w, y0, y1, pitch, wide);
            case GRID -> {
                across(out, x0, x1, y0, h, pitch, wide, 0.0F);
                upright(out, x0, w, y0, y1, pitch * 1.15F, wide);
            }
            case TEETH -> upright(out, x0, w, y0, y1, Math.max(pitch * 1.5F, 0.7F), Math.max(pitch * 1.5F, 0.7F) * 0.74F);
            case SLANTED -> slanted(out, x0, y0, x1, y1, pitch, wide, 1.0F);
            case CROSSED -> {
                slanted(out, x0, y0, x1, y1, pitch * 1.25F, wide, 1.0F);
                slanted(out, x0, y0, x1, y1, pitch * 1.25F, wide, -1.0F);
            }
            case CHEVRONS -> {
                float drop = Math.min(h * 0.9F, w * 0.28F);
                for (float y = my - pitch * (float) Math.floor((h / 2.0F + drop) / pitch); y < y1 + drop; y += pitch) {
                    out.add(new Bar(x0, y - drop / 2.0F, mx, y + drop / 2.0F, wide, 0.0F));
                    out.add(new Bar(mx, y + drop / 2.0F, x1, y - drop / 2.0F, wide, 0.0F));
                }
            }
            case RAYS -> {
                int count = Math.clamp(Math.round(w / pitch * 1.3F), 5, 40);
                float far = w + h;
                for (int i = 0; i <= count; i++) {
                    double way = Math.PI * i / count;
                    out.add(new Bar(mx, y1 + h * 0.15F, mx + (float) Math.cos(way) * far, y1 + h * 0.15F - (float) Math.sin(way) * far, wide, 0.0F));
                }
            }
            case RINGS -> {
                float stretch = Math.max(1.0F, w / h * 0.72F);
                for (float r = pitch * 0.8F; r * stretch < w * 0.75F && out.size() < MOST; r += pitch) {
                    int n = Math.clamp(Math.round(r * 5.0F), 10, 18);
                    for (int i = 0; i < n; i++) {
                        double a = 2.0 * Math.PI * i / n;
                        double b = 2.0 * Math.PI * (i + 1) / n;
                        float ay = my + r * (float) Math.sin(a);
                        float by = my + r * (float) Math.sin(b);
                        if (Math.max(ay, by) > y0 && Math.min(ay, by) < y1) {
                            out.add(new Bar(mx + r * stretch * (float) Math.cos(a), ay, mx + r * stretch * (float) Math.cos(b), by, wide, 0.0F));
                        }
                    }
                }
            }
            case WAVES -> {
                int steps = Math.clamp(Math.round(w / 0.9F), 6, 18);
                float high = Math.min(pitch * 0.55F, h * 0.2F);
                int count = Math.max(1, Math.round(h / pitch) - 1);
                for (int row = 1; row <= count && out.size() + steps <= MOST * 2; row++) {
                    float y = y0 + h * row / (count + 1);
                    for (int i = 0; i < steps; i++) {
                        float a = (float) i / steps;
                        float b = (float) (i + 1) / steps;
                        out.add(new Bar(x0 + w * a, y + wave(a - 0.5F, w) * high, x0 + w * b, y + wave(b - 0.5F, w) * high, wide, 0.0F));
                    }
                }
            }
            default -> {
            }
        }
        return out;
    }

    /** (The same on both sides of the middle.) */
    private static float wave(float along, float w) {
        return (float) Math.cos(along * Math.max(2.0F, Math.round(w / 3.2F)) * Math.PI * 2.0F);
    }

    private static void across(List<Bar> out, float x0, float x1, float y0, float h, float pitch, float wide, float tip) {
        int rows = Math.clamp(Math.round(h / pitch), 1, 40);
        for (int i = tip > 0.0F ? 0 : 1; i < rows + (rows == 1 ? 1 : 0); i++) {
            float y = rows == 1 ? y0 + h / 2.0F : y0 + h * (tip > 0.0F ? i + 0.5F : i) / rows;
            out.add(new Bar(x0, y, x1, y, Math.min(wide, h / rows), tip));
        }
    }

    private static void upright(List<Bar> out, float x0, float w, float y0, float y1, float pitch, float wide) {
        int cols = Math.clamp(Math.round(w / pitch), 2, 48);
        cols += cols & 1; // (so there's one down the middle)
        for (int i = 1; i < cols; i++) {
            out.add(new Bar(x0 + w * i / cols, y0, x0 + w * i / cols, y1, Math.min(wide, w / cols), 0.0F));
        }
    }

    private static void slanted(List<Bar> out, float x0, float y0, float x1, float y1, float pitch, float wide, float way) {
        float h = y1 - y0;
        float run = h * 0.8F;
        float step = Math.max(pitch * 1.28F, (x1 - x0 + run) / 40.0F);
        float mx = (x0 + x1) / 2.0F;
        for (float x = mx - run / 2.0F - step * (float) Math.floor((x1 - x0) / 2.0F / step + 1.0F); x < x1 + step; x += step) {
            out.add(new Bar(way > 0.0F ? x + run : x, y0, way > 0.0F ? x : x + run, y1, wide, 0.0F));
        }
    }

    /** How much of an opening it leaves open, 0 to 1. */
    float open(float pitch, float wide) {
        float bar = Math.min(0.92F, wide / pitch);
        return switch (this) {
            case NONE -> 1.0F;
            case BARS, UPRIGHTS -> 1.0F - bar;
            case SLATS -> 0.55F;
            case GRID -> (1.0F - bar) * (1.0F - bar / 1.15F);
            case TEETH -> 0.26F;
            case SLANTED -> 1.0F - bar / 1.0F;
            case CROSSED -> (1.0F - bar / 1.25F) * (1.0F - bar / 1.25F);
            case CHEVRONS -> 1.0F - Math.min(0.92F, bar * 1.15F);
            case RAYS, RINGS -> 1.0F - Math.min(0.92F, bar * 1.1F);
            case WAVES -> 1.0F - Math.min(0.92F, bar * 1.2F);
            case MESH -> 0.8F - 0.35F * bar;
            case HONEYCOMB -> 0.84F - 0.35F * bar;
            case PUNCHED -> 0.45F - 0.2F * bar;
            case SOLID -> 0.0F;
        };
    }

    /** What texel ({@code x}, {@code y}) of a sheet of it is, {@code fine} texels to the pixel. */
    int at(Skin skin, int x, int y, int w, int h, int accent, float pitch, float wide, float fine) {
        if (this == SOLID) {
            return skin.at(x, y, w, h, accent);
        }
        float px = (x + 0.5F - w / 2.0F) / fine;
        float py = (y + 0.5F - h / 2.0F) / fine;
        float wire = Math.max(1.1F / fine, wide * 0.55F);
        float away; // from the middle of the nearest wire, or the edge of the nearest hole, against how wide a wire is: less than 1 is on it
        float lit;
        switch (this) {
            case MESH -> {
                float side = Math.max(pitch * 0.8F, 3.2F / fine);
                float a = cell((px + py) * 0.7071F, side * 0.7071F);
                float b = cell((px - py) * 0.7071F, side * 0.7071F);
                away = Math.min(a, b) / (wire * 0.5F);
                lit = a < b ? 1.08F : 0.9F;
            }
            case HONEYCOMB -> {
                float side = Math.max(pitch * 0.92F, 4.2F / fine);
                float q = hex(px, py, side);
                away = (side * 0.5F - q) / (wire * 0.6F);
                lit = 1.0F;
            }
            default -> {
                float side = Math.max(pitch, 4.0F / fine);
                float row = (float) Math.floor(py / (side * 0.86F) + 0.5F);
                float cx = px - side * ((int) row & 1) * 0.5F;
                float dx = cx - side * (float) Math.floor(cx / side + 0.5F);
                float dy = py - row * side * 0.86F;
                float hole = side * 0.34F;
                away = hole > Math.hypot(dx, dy) ? 2.0F : 0.0F;
                lit = away < 1.0F && Math.hypot(dx, dy) < hole + 1.0F / fine ? dy > 0.0F ? 1.18F : 0.72F : 1.0F;
            }
        }
        if (away >= 1.0F) {
            return shade(0x0D0E10, 0.7F + 0.6F * hash(x, y, 31));
        }
        int color = skin.at(x, y, w, h, accent);
        return shade(mix(color, 0x101114, 0.32F * away * away), lit * 0.94F);
    }

    /** How far {@code at} is from the middle of the nearest of lines {@code side} apart. */
    private static float cell(float at, float side) {
        return Math.abs(at - side * (float) Math.floor(at / side + 0.5F));
    }

    /** How far out toward an edge of the six-sided cell it's in ({@code x}, {@code y}) is; {@code side} is how wide those are. */
    private static float hex(float x, float y, float side) {
        float tall = side * 1.7320508F;
        float ax = x - side * (float) Math.floor(x / side + 0.5F);
        float ay = y - tall * (float) Math.floor(y / tall + 0.5F);
        float bx = x - side * ((float) Math.floor(x / side) + 0.5F);
        float by = y - tall * ((float) Math.floor(y / tall) + 0.5F);
        boolean first = ax * ax + ay * ay < bx * bx + by * by;
        float dx = Math.abs(first ? ax : bx);
        float dy = Math.abs(first ? ay : by);
        return Math.max(dx, dx * 0.5F + dy * 0.8660254F);
    }
}
