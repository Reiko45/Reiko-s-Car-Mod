package com.reiko.cars.seats;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.grips.GripPaint;
import com.reiko.cars.wheels.WheelLetters;
import org.jetbrains.annotations.Nullable;

/** What seats of people's own are painted with, a texel at a time: tubes, foam, and what's sewn on them. (What they're covered in is up to {@link com.reiko.cars.interior.Sewn}.) */
final class SeatPaint {
    private SeatPaint() {
    }

    private static float ease(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static float smooth(float x, float y, int seed) {
        int i = (int) Math.floor(x);
        int j = (int) Math.floor(y);
        float u = ease(x - i);
        float v = ease(y - j);
        float a = hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u;
        float b = hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u;
        return a * (1 - v) + b * v;
    }

    /** {@code tube} in {@code rgb}, {@code x} texels along it and {@code round} it, 0 to 1. */
    static int tube(Tube tube, int rgb, int x, int y, float round) {
        // (0's on top. It's lit there, and there's a bit that comes back up off the floor.)
        float up = 0.5F + 0.5F * (float) Math.cos(round * 2.0 * Math.PI);
        return switch (tube) {
            case STEEL -> shade(rgb, 0.82F + 0.24F * up + 0.04F * hash(x, y, 3));
            case CHROME -> shade(up > 0.62F ? mix(0xAEBBCB, 0xFFFFFF, (up - 0.62F) * 2.4F) : up > 0.45F ? 0x3C434D : mix(0x59616C, 0xA9B2BE, up * 1.6F), 1.0F);
            case ALUMINUM -> shade(rgb, 0.84F + 0.2F * up + 0.07F * hash(x / 5, y, 4));
            case COPPER, BRASS -> shade(mix(rgb, 0xFFF1D0, Math.max(0.0F, up - 0.7F)), 0.74F + 0.34F * up + 0.03F * hash(x, y, 5));
            case CARBON -> carbon(rgb, x, y);
            case OAK, WALNUT -> wood(rgb, x, y, 0.84F + 0.2F * up);
            case BAMBOO -> {
                int knot = Math.floorMod(x, 14);
                yield shade(mix(rgb, 0x8FA04A, 0.35F * smooth(x / 9.0F, y / 3.0F, 6)), (knot == 0 ? 0.6F : knot == 1 ? 1.16F : 0.82F + 0.24F * up) * (0.97F + 0.06F * hash(x / 3, y, 7)));
            }
        };
    }

    /** The same, flat: a shell, a pan or a plate of it. */
    static int plate(Tube tube, int rgb, int x, int y, float light) {
        return switch (tube) {
            case STEEL -> shade(rgb, light * (0.97F + 0.05F * hash(x, y, 13)));
            case CHROME -> shade(mix(0x8D99A8, 0xF4F7FA, ease(Math.clamp(0.5F + 0.6F * (float) Math.sin(x * 0.09F + y * 0.16F), 0.0F, 1.0F))), light);
            case ALUMINUM, COPPER, BRASS -> shade(rgb, light * (0.94F + 0.09F * hash(x / 7, y, 14) + 0.03F * hash(x, y, 15)));
            case CARBON -> shade(carbon(rgb, x, y) & 0xFFFFFF, light);
            case OAK, WALNUT -> wood(rgb, y, x, light);
            // (Split, and woven.)
            case BAMBOO -> {
                boolean over = Math.floorMod(Math.floorDiv(x, 4) + Math.floorDiv(y, 4), 2) == 0;
                int across = Math.floorMod(over ? y : x, 4);
                yield shade(rgb, light * (across == 0 ? 0.68F : over ? 1.05F : 0.9F) * (0.95F + 0.08F * hash(Math.floorDiv(x, 4), Math.floorDiv(y, 4), 16)));
            }
        };
    }

    private static int carbon(int rgb, int x, int y) {
        boolean over = Math.floorMod(x + y, 4) < 2;
        return shade(rgb, (over ? 1.5F : 0.86F) * (0.96F + 0.08F * hash(x, y, 17)));
    }

    private static int wood(int rgb, int x, int y, float light) {
        float ring = y * 0.42F + 2.2F * smooth(x / 22.0F, y / 7.0F, 18);
        float line = ring - (float) Math.floor(ring);
        return shade(mix(rgb, 0x2A1608, 0.3F * ease(line)), light * (1.02F + 0.08F * smooth(x / 4.0F, y * 1.2F, 19)));
    }

    /** What's under the cover. */
    static int foam(Foam foam, int x, int y, float light) {
        float pore = hash(x, y, 21);
        return switch (foam) {
            case HORSEHAIR -> shade(mix(foam.rgb, 0x3A2412, 0.7F * smooth(x * 0.9F + 3.0F * smooth(x / 5.0F, y / 5.0F, 23), y / 5.0F, 22)), light * (0.88F + 0.26F * pore));
            case GEL -> shade(mix(foam.rgb, 0xFFFFFF, smooth(x / 5.0F, y / 5.0F, 24) > 0.66F ? 0.4F : 0.0F), light * (0.94F + 0.1F * smooth(x / 9.0F, y / 9.0F, 25)));
            case SPRUNG -> {
                // Where the coils are under it.
                int u = Math.floorMod(x, 9) - 4;
                int v = Math.floorMod(y, 9) - 4;
                int far = u * u + v * v;
                yield shade(foam.rgb, light * (far >= 6 && far <= 11 ? 0.78F : 0.96F + 0.06F * pore));
            }
            default -> shade(foam.rgb, light * (pore > 0.93F ? 0.76F : 0.94F + 0.08F * smooth(x / 6.0F, y / 6.0F, 26) + 0.03F * pore));
        };
    }

    /** What's sewn on, {@code size} texels to a side: its thread's color, or clear. */
    static int badge(SeatDesign design, int x, int y, int size) {
        int rgb = design.get(Pick.BADGE_COLOR);
        boolean on = design.get(Pick.BADGE) == Pick.STAMPED ? stamped(GripPaint.emblems.apply(design.get(Pick.EMBLEM)), x, y, size) : lettered(design.letters(), x, y, size);
        // (It's satin stitch: little lines across.)
        return on ? shade(rgb, Math.floorMod(x + y, 3) == 0 ? 0.86F : 1.02F) : 0;
    }

    private static boolean stamped(@Nullable Stamp stamp, int x, int y, int size) {
        if (stamp == null) {
            return false;
        }
        float by = size * 0.94F / Math.max(stamp.width(), stamp.height());
        int i = (int) Math.floor((x + 0.5F - size / 2.0F) / by + stamp.width() / 2.0F);
        int j = (int) Math.floor((y + 0.5F - size / 2.0F) / by + stamp.height() / 2.0F);
        return i >= 0 && j >= 0 && i < stamp.width() && j < stamp.height() && stamp.at(i, j) == Stamp.FILL;
    }

    private static boolean lettered(String letters, int x, int y, int size) {
        int wide = WheelLetters.width(letters);
        if (wide == 0) {
            return false;
        }
        float by = Math.min(size * 0.62F / WheelLetters.HEIGHT, size * 0.98F / wide);
        return WheelLetters.is(letters, (int) Math.floor((x + 0.5F - size / 2.0F) / by + wide / 2.0F), (int) Math.floor((y + 0.5F - size / 2.0F) / by + WheelLetters.HEIGHT / 2.0F));
    }
}
