package com.reiko.cars.client.interior;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/**
 * Sews upholstery onto a part's picture. What of it can be covered is painted plain grey, with only its shading on it, and beside it
 * is a map ({@code .cover.png}) of which part of the cover each texel is, and where it is on its panel; the fabric and the pattern are worked out from
 * that. The same sums as {@code dress} in {@code tools/models/covers.py}, which draws the inventory's pictures.
 */
public final class Tailor {
    private static final int MAIN = 1;
    private static final int INSERT = 2;
    private static final int THREAD = 3;
    /** How bright the plain grey is. */
    private static final double GREY = 200.0;

    private Tailor() {
    }

    /** The map that goes with the picture at {@code picture}, as ABGR texels; or null if there's nothing to cover on it. */
    public static int[] map(String picture) {
        ResourceLocation id = ReikoCars.id(picture.substring(0, picture.length() - 4) + ".cover.png");
        var resource = Minecraft.getInstance().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            return null;
        }
        try (InputStream in = resource.get().open(); NativeImage image = NativeImage.read(in)) {
            return image.getPixelsRGBA();
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't read the upholstery map {}", id, e);
            return null;
        }
    }

    /** {@code texels} (ABGR) with {@code cover} sewn on wherever {@code map} says. */
    public static int[] dress(int[] texels, int[] map, Upholstery cover) {
        int[] out = texels.clone();
        Sewn sewn = new Sewn();
        for (int i = 0; i < Math.min(out.length, map.length); i++) {
            int zone = map[i] & 255;
            if (zone != 0) {
                int was = out[i];
                double shade = ((was & 255) + (was >> 8 & 255) + (was >> 16 & 255)) / 3.0 / GREY;
                out[i] = was & 0xFF000000 | sewn.texel(zone, (map[i] >> 8 & 255) - 128, map[i] >> 16 & 255, cover, shade);
            }
        }
        return out;
    }

    /** A flat piece of {@code cover}'s middle, {@code size} texels square with an edge of the main color sewn round it, as ABGR: what a roll looks like. */
    public static int[] swatch(Upholstery cover, int size, int edge) {
        int[] out = new int[size * size];
        Sewn sewn = new Sewn();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int in = Math.min(Math.min(x, y), Math.min(size - 1 - x, size - 1 - y));
                int along = Math.min(x, size - 1 - x) < Math.min(y, size - 1 - y) ? y : x;
                int zone = in >= edge ? INSERT : in == edge / 2 && along % 4 != 3 ? THREAD : MAIN;
                double shade = in == edge ? 0.86 : in == edge - 1 ? 0.92 : 1.0;
                out[y * size + x] = 0xFF000000 | sewn.texel(zone, x - size / 2, y, cover, shade);
            }
        }
        return out;
    }

    /** One texel at a time: what it's like there, left in here to save making anything. */
    private static final class Sewn {
        /** The fabric: how light it is there, how much white glints on it, and how much of the other color's woven in. */
        private double weave;
        private double white;
        private double other;
        /** The pattern: how light it is, how much of its thread shows, and how much of the main color does. */
        private double fold;
        private double thread;
        private double stripe;

        /** @return its color, as BGR */
        int texel(int zone, int a, int b, Upholstery cover, double shade) {
            weave(cover.fabric(), a, b);
            boolean insert = zone == INSERT;
            double line = zone == THREAD ? 1.0 : 0.0;
            if (insert) {
                stitch(cover.stitch(), a, b);
                line = thread;
            }
            double bright = line > 0.0 ? 0.94 + 0.12 * hash(a, b, 12) : 0.0;
            int out = 0;
            for (int shift = 16; shift >= 0; shift -= 8) {
                double main = cover.main() >> shift & 255;
                double middle = cover.insert() >> shift & 255;
                double own = insert ? middle * (1.0 - stripe) + main * stripe : main;
                double c = (own * (1.0 - other) + (insert ? main : middle) * other) * weave;
                c += (255.0 - c) * white;
                if (insert) {
                    c *= fold;
                }
                c = c * (1.0 - line) + (cover.thread() >> shift & 255) * bright * line;
                out |= Math.clamp(Math.round(c * shade), 0, 255) << 16 - shift;
            }
            return out;
        }

        private void stitch(Stitch kind, int a, int b) {
            fold = 1.0;
            thread = 0.0;
            stripe = 0.0;
            switch (kind) {
                case PLAIN -> {
                }
                case PLEATS, RIBS -> {
                    int g = Math.floorMod(kind == Stitch.PLEATS ? a + 3 : b, 6);
                    fold = PLEAT[g];
                    thread = g == 0 && Math.floorMod(kind == Stitch.PLEATS ? b : a, 4) != 3 ? 0.8 : 0.0;
                }
                case DIAMONDS, BUTTONS -> {
                    int n = kind == Stitch.DIAMONDS ? 10 : 14;
                    int u = Math.floorMod(a + b, n);
                    int v = Math.floorMod(a - b, n);
                    int near = Math.min(Math.min(u, n - u), Math.min(v, n - v));
                    fold = 1.0 + (Math.min(u, n - v) < 3 ? 0.10 : 0.0) - (Math.min(n - u, v) < 3 ? 0.12 : 0.0);
                    if (kind == Stitch.DIAMONDS) {
                        if (near == 0) {
                            fold = 0.7;
                            thread = Math.floorMod(b, 3) != 2 ? 0.85 : 0.0;
                        }
                    } else if (on(a, b, n) || on(a + 1, b, n) || on(a, b + 1, n) || on(a + 1, b + 1, n) || on(a - 1, b, n) || on(a, b - 1, n)) {
                        fold = 1.0;
                        thread = 1.0;
                    } else {
                        fold = near == 0 ? 0.55 : near == 1 ? 0.78 : fold * 1.04;
                    }
                }
                case BISCUITS -> {
                    int u = Math.floorMod(a + 4, 8);
                    int v = Math.floorMod(b, 8);
                    boolean line = u == 0 || v == 0;
                    fold = line ? 0.66 : u == 1 || v == 1 ? 1.1 : u == 7 || v == 7 ? 0.86 : 1.0;
                    thread = line && Math.floorMod(a + b, 4) != 3 ? 0.75 : 0.0;
                }
                case HEXES -> {
                    int row = Math.floorDiv(b, 6);
                    int x = Math.floorMod(a + 4 + (Math.floorMod(row, 2) == 1 ? 4 : 0), 8);
                    int y = Math.floorMod(b, 6);
                    int roof = Math.floorDiv(x < 4 ? 3 - x : x - 4, 2);
                    boolean line = y == roof && y < 2 || x == 0 && y >= 2;
                    fold = line ? 0.64 : y == roof + 1 || x == 1 ? 1.1 : y == 5 || x == 7 ? 0.88 : 1.0;
                    thread = line ? 0.6 : 0.0;
                }
                case STRIPES -> {
                    int d = Math.abs(a * 2 + 1) / 2;
                    boolean line = d == 1 || d == 6;
                    stripe = d >= 2 && d < 6 ? 1.0 : 0.0;
                    thread = line && Math.floorMod(b, 4) != 3 ? 0.8 : 0.0;
                    fold = line ? 0.84 : 1.0;
                }
            }
        }

        private static final double[] PLEAT = {0.62, 0.92, 1.06, 1.1, 1.02, 0.84};

        /** Whether there's the middle of a button here. */
        private static boolean on(int a, int b, int n) {
            return Math.floorMod(a + b, n) == 0 && Math.floorMod(a - b, n) == 0;
        }

        private void weave(Fabric kind, int a, int b) {
            weave = 1.0;
            white = 0.0;
            other = 0.0;
            double h = hash(a, b, 3);
            switch (kind) {
                case CLOTH -> weave = 0.96 + 0.08 * Math.floorMod(a + b, 2) + 0.08 * (h - 0.5);
                case LEATHER -> {
                    weave = 1.0 + 0.16 * (soft(a, b, 5, 1) - 0.5) + 0.07 * (h - 0.5);
                    white = soft(a + 31, b + 7, 7, 2) > 0.72 ? 0.05 : 0.0;
                }
                case SUEDE -> weave = 0.93 + 0.13 * (soft(a, b, 3, 4) - 0.5) + 0.10 * (soft(a + 9, b, 9, 5) - 0.5) + 0.03 * (h - 0.5);
                case VELVET -> weave = 0.94 + 0.34 * (soft(a, Math.floorDiv(b, 3), 4, 6) - 0.5) + 0.05 * (h - 0.5);
                case FLAKE -> {
                    weave = (1.0 + 0.10 * (soft(a, b, 6, 7) - 0.5)) * (h < 0.12 ? 0.8 : 1.0);
                    white = h > 0.93 ? 0.62 : h > 0.84 ? 0.24 : 0.0;
                }
                case PLAID -> {
                    int x = Math.floorMod(a + 8, 16);
                    int y = Math.floorMod(b, 16);
                    other = 0.5 * ((x < 6 ? 1 : 0) + (y < 6 ? 1 : 0));
                    weave = 0.95 + 0.1 * Math.floorMod(a + b, 2);
                    white = x == 10 || y == 10 ? 0.34 : 0.0;
                }
                case FUR -> {
                    weave = 0.9 + 0.5 * (soft(a * 2, b, 3, 8) - 0.5) + 0.24 * (hash(a, Math.floorDiv(b, 2), 9) - 0.5);
                    white = hash(a, Math.floorDiv(b, 3), 10) > 0.86 ? 0.16 : 0.0;
                }
                case SCALES -> {
                    int row = Math.floorDiv(b, 3);
                    int along = a + (Math.floorMod(row, 2) == 1 ? 2 : 0);
                    int x = Math.floorMod(along, 4);
                    int y = Math.floorMod(b, 3);
                    boolean rim = y == 2 && x != 0 && x != 3 || y == 1 && (x == 0 || x == 3);
                    weave = (rim ? 0.66 : y == 0 ? 1.12 : 1.0) * (0.92 + 0.2 * hash(Math.floorDiv(along, 4), row, 11));
                    other = Math.floorMod(Math.floorDiv(a + 64, 9) + Math.floorDiv(b, 10), 2) == 0 ? 0.22 : 0.0;
                }
            }
        }
    }

    private static double hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ h >>> 13) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFF) / 65536.0;
    }

    private static double soft(int x, int y, int size, int seed) {
        int i = Math.floorDiv(x, size);
        int j = Math.floorDiv(y, size);
        double u = (double) (x - i * size) / size;
        double v = (double) (y - j * size) / size;
        u = u * u * (3.0 - 2.0 * u);
        v = v * v * (3.0 - 2.0 * v);
        double top = hash(i, j, seed) * (1.0 - u) + hash(i + 1, j, seed) * u;
        double low = hash(i, j + 1, seed) * (1.0 - u) + hash(i + 1, j + 1, seed) * u;
        return top * (1.0 - v) + low * v;
    }
}
