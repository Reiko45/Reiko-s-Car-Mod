package com.reiko.cars.speaker;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;
import static com.reiko.cars.grips.GripPaint.smooth;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.grips.Covering;
import com.reiko.cars.grips.GripPaint;
import com.reiko.cars.wheels.WheelLetters;

/** What speaker boxes of people's own are painted with, a texel at a time: boards, carpet, cones, and what's stamped on them. */
public final class BoxPaint {
    private static final int BLACK = 0x101113;

    private BoxPaint() {
    }

    private static int light(int rgb, float light) {
        return shade(rgb, light) & 0xFFFFFF;
    }

    /** Bare {@code wood}, {@code x} texels along the grain and {@code y} across it. */
    public static int wood(BoxWood wood, float x, float y, float light) {
        int i = (int) Math.floor(x);
        int j = (int) Math.floor(y);
        return switch (wood.sort) {
            // Sawdust: specks of everything.
            case PRESSED -> shade(mix(wood.rgb, 0x6E5836, hash(i, j, 3) > 0.86F ? 0.45F : 0.0F), light * (0.9F + 0.14F * hash(i, j, 4) + 0.06F * smooth(x / 6.0F, y / 6.0F, 5)));
            case PLY -> {
                float bend = 3.0F * smooth(x / 34.0F, y / 12.0F, 21);
                float ring = y * 0.16F + bend;
                float line = Math.abs(ring - (float) Math.floor(ring) - 0.5F) * 2.0F;
                yield shade(wood == BoxWood.BAMBOO ? mix(wood.rgb, 0x9A8236, j % 5 == 0 ? 0.55F : i % 23 == j / 5 * 7 % 23 ? 0.6F : 0.0F) : wood.rgb, light * (0.9F + 0.09F * line + 0.05F * smooth(x / 5.0F, y * 1.2F, 23)));
            }
            case WOOD -> {
                // Long rings, a bit bent, and little flecks along them.
                float bend = 3.4F * smooth(x / 30.0F, y / 9.0F, 21) + 0.6F * smooth(x / 10.0F, y / 4.0F, 22);
                float ring = y * 0.34F + bend * 1.6F;
                float line = ring - (float) Math.floor(ring);
                float grain = line < 0.75F ? line / 0.75F : (1.0F - line) / 0.25F;
                float fleck = smooth(x / 6.0F, y * 1.3F, 23);
                yield shade(mix(light(wood.rgb, 0.7F), light(wood.rgb, 1.16F), Math.clamp(grain * 0.62F + fleck * 0.44F, 0.0F, 1.0F)), light);
            }
            case METAL -> shade(wood.rgb, light * (0.9F + 0.1F * hash((int) Math.floor(x / 8.0F + hash(j, 2, 31) * 5.0F), j, 32) + 0.05F * hash(i, j, 33)));
            case CLEAR -> shade(wood.rgb, light, 46);
        };
    }

    /** The end of a board, where you see how it's put together: {@code x} along it and {@code y} through it. */
    static int end(BoxWood wood, int x, int y, float light) {
        return switch (wood.sort) {
            case PLY -> shade(wood.rgb, light * (y % 2 == 0 ? 0.62F : 1.0F) * (0.94F + 0.1F * hash(x, y, 41)));
            case WOOD -> shade(wood.rgb, light * (0.72F + 0.16F * hash(x / 2, y, 42)));
            case CLEAR -> shade(0xE9FAFF, light, 150);
            default -> wood(wood, x, y, light * 0.92F);
        };
    }

    /**
     * The outside of it, on a side that's {@code wide} by {@code high} texels: whatever it's covered in, or bare. {@code front}'s the side with everything on it.
     */
    static int skin(BoxDesign design, boolean front, int x, int y, int wide, int high) {
        int rgb = design.color(BoxChoice.COLOR).rgb;
        int edge = Math.min(Math.min(x, wide - 1 - x), Math.min(y, high - 1 - y));
        float low = 1.0F - 0.1F * y / Math.max(1, high); // (a bit darker lower down)
        if (design.get(BoxChoice.CORNERS) == BoxChoice.STUDDED && !design.wood().isClear()) {
            int stud = stud(design, x, y, wide, high);
            if (stud != 0) {
                return stud;
            }
        }
        if (design.wood().isClear()) {
            return edge < 1 ? shade(0xF2FDFF, 1.0F, 170) : edge < 2 ? shade(0xCFEFF8, 1.0F, 104)
                    : shade(design.wood().rgb, 1.0F, Math.floorMod(x + y, 61) < 5 || Math.floorMod(x + y, 61) == 9 ? 74 : 40);
        }
        switch (design.get(BoxChoice.COVER)) {
            case BoxChoice.CARPET -> {
                float fuzz = 0.62F + 0.36F * hash(x, y, 51) + 0.2F * smooth(x / 3.0F, y / 3.0F, 52) + 0.06F * smooth(x / 22.0F, y / 17.0F, 53);
                boolean seam = !front && y == high * 3 / 4;
                return shade(hash(x, y, 54) > 0.93F ? mix(rgb, 0xFFFFFF, 0.13F) : rgb, low * fuzz * (seam ? 0.7F : 1.0F));
            }
            case BoxChoice.VINYL -> {
                return GripPaint.covering(Covering.LEATHER, design.color(BoxChoice.COLOR), x * 1.2F, y * 1.2F, low * (edge < 2 ? 1.1F : 1.0F));
            }
            case BoxChoice.QUILTED -> {
                // Diamonds, puffed up in the middle of each, with a button where they meet.
                float a = (x + y) / 20.0F;
                float b = (x - y) / 20.0F;
                float u = Math.abs(a - Math.round(a)) * 2.0F;
                float v = Math.abs(b - Math.round(b)) * 2.0F;
                if (u < 0.17F && v < 0.17F) {
                    return shade(rgb, u + v < 0.12F ? 1.3F : 0.85F);
                }
                return u < 0.07F || v < 0.07F ? shade(rgb, (x + y * 3) % 4 < 2 ? 0.5F : 0.86F) : GripPaint.covering(Covering.LEATHER, design.color(BoxChoice.COLOR), x, y,
                        low * (0.74F + 0.5F * Math.min(u, v) - (y % 20 > 10 ? 0.05F : 0.0F)));
            }
            case BoxChoice.GLOSS -> {
                // Enough coats to see the sky in.
                float shine = Math.max(0.0F, 1.0F - Math.abs((x * 0.55F + y) / Math.max(1, high) - 0.42F) / 0.13F);
                float thin = Math.max(0.0F, 1.0F - Math.abs((x * 0.55F + y) / Math.max(1, high) - 0.68F) / 0.03F);
                return shade(mix(rgb, 0xFFFFFF, 0.2F * shine + 0.12F * thin + (edge < 1 ? 0.24F : 0.0F)), low * (0.98F + 0.03F * smooth(x / 3.0F, y / 3.0F, 57)));
            }
            case BoxChoice.TREAD -> {
                // Diamond plate: every other bump goes the other way.
                int cx = Math.floorDiv(x, 8);
                int cy = Math.floorDiv(y, 8);
                boolean turned = Math.floorMod(cx + cy, 2) == 0;
                float u = Math.floorMod(x, 8) - 3.5F;
                float v = Math.floorMod(y, 8) - 3.5F;
                float along = turned ? u + v : u - v;
                float across = turned ? u - v : u + v;
                float bump = 1.0F - along * along / 22.0F - across * across / 3.4F;
                return shade(rgb, bump > 0.0F ? 1.0F + 0.24F * bump - 0.05F * across : 0.7F + 0.09F * hash(x / 3, y, 58));
            }
            default -> {
                BoxWood wood = design.wood();
                int board = Math.max(1, Math.round(design.wall() * BoxDesign.PIXELS * BoxShapes.FINE));
                if (front && edge < board && wood.sort != BoxWood.Sort.METAL) { // (the front's let in between the other boards, so their ends show)
                    return y < board || high - 1 - y < board ? end(wood, x, Math.min(y, high - 1 - y), low) : end(wood, y, Math.min(x, wide - 1 - x), low);
                }
                boolean gap = front && edge == board;
                return wood(wood, x + (front ? 0 : 60), y, low * (gap ? 0.55F : 1.0F));
            }
        }
    }

    /** Round-headed nails, all the way along the edges; or 0 where there's none. */
    private static int stud(BoxDesign design, int x, int y, int wide, int high) {
        int in = 4;
        int near = 0;
        float u = 0.0F;
        float v = 0.0F;
        for (int way = 0; way < 2; way++) {
            int along = way == 0 ? x : y;
            int across = way == 0 ? y : x;
            int length = way == 0 ? wide : high;
            int other = way == 0 ? high : wide;
            int count = Math.max(1, Math.round((length - 2 * in) / 7.0F));
            float step = (length - 2.0F * in) / count;
            float nearest = in + Math.round((along + 0.5F - in) / step) * step;
            float off = Math.min(Math.abs(across + 0.5F - in), Math.abs(across + 0.5F - (other - in)));
            float past = along + 0.5F - nearest;
            if (Math.hypot(off, past) < 2.1F) {
                near = 1;
                u = past;
                v = across + 0.5F < other / 2.0F ? across + 0.5F - in : across + 0.5F - (other - in);
            }
        }
        return near == 0 ? 0 : shade(design.color(BoxChoice.CORNER_COLOR).rgb, Math.hypot(u, v) > 1.6F ? 0.55F : 1.02F - 0.16F * (u + v));
    }

    /**
     * A speaker, looked at from right in front of it: {@code r} is how far from its middle this is, as a share of how big its hole's called, and {@code u} and {@code v}
     * how far right and down, in texels.
     */
    static int speaker(BoxDesign design, float r, float u, float v) {
        int i = (int) Math.floor(u);
        int j = (int) Math.floor(v);
        float turn = (float) Math.atan2(v, u);
        if (r > BoxShapes.ROLL_OUT) { // its frame, with a screw every so often
            float screws = turn / (2.0F * (float) Math.PI) * 8.0F;
            float off = Math.abs(screws - Math.round(screws)) / 8.0F * 2.0F * (float) Math.PI * r;
            if (Math.hypot(off, r - 0.995F) < 0.034F) {
                return Math.hypot(off, r - 0.995F) < 0.018F ? 0xFF0B0B0C : shade(0x55585E, 1.1F);
            }
            return shade(design.color(BoxChoice.RING).rgb, 1.0F + 0.12F * (float) Math.cos(turn * 2.0F + 0.8F) + 0.05F * hash(i, j, 61));
        }
        float cone = BoxShapes.rollIn(design);
        if (r > cone) { // the soft edge
            float on = (r - cone) / (BoxShapes.ROLL_OUT - cone);
            return shade(design.color(BoxChoice.SURROUND).rgb, 0.8F + 0.36F * (float) Math.sin(on * Math.PI) + (design.color(BoxChoice.SURROUND) == DashColor.BLACK ? 0.25F * (float) Math.sin(on * Math.PI) : 0.0F));
        }
        float cap = BoxShapes.cap(design);
        if (r < cap) {
            return cap(design, r / cap, u, v);
        }
        int rgb = design.color(BoxChoice.CONE_COLOR).rgb;
        float deep = 0.82F + 0.24F * (r - cap) / Math.max(0.01F, cone - cap); // (darker further in)
        return switch (design.get(BoxChoice.CONE)) {
            case BoxChoice.POLY -> shade(rgb, deep * (1.02F + 0.16F * Math.max(0.0F, (float) Math.cos(turn * 2.0F - 1.1F))));
            case BoxChoice.WOVEN -> {
                boolean over = Math.floorMod(i / 2 + j / 2, 2) == 0;
                yield shade(mix(rgb, 0xFFFFFF, over ? 0.12F : 0.0F), deep * (over ? 1.05F : 0.8F));
            }
            case BoxChoice.CARBON -> {
                boolean over = Math.floorMod(i / 2 + j / 2, 4) < 2;
                yield shade(rgb, deep * ((over ? i : j) % 2 == 0 ? 1.0F : 0.88F) * (over ? 1.5F : 0.8F));
            }
            case BoxChoice.METAL -> shade(mix(rgb, 0xD5DAE0, 0.35F), deep * (1.0F + 0.1F * hash((int) (r * 60.0F), 3, 63) + 0.14F * Math.max(0.0F, (float) Math.cos(turn * 2.0F - 1.1F))));
            default -> {
                // Pressed pulp, with a few rings in it to hold it stiff.
                float ring = r * 9.0F - (float) Math.floor(r * 9.0F);
                yield shade(rgb, deep * (0.9F + 0.14F * hash(i, j, 62) + (ring < 0.14F ? -0.14F : ring < 0.26F ? 0.08F : 0.0F)));
            }
        };
    }

    /** What's in the middle of one: {@code r} is 1 at its edge. */
    private static int cap(BoxDesign design, float r, float u, float v) {
        int rgb = design.color(BoxChoice.CAP_COLOR).rgb;
        float light = r > 0.94F ? 0.62F : 0.96F + 0.22F * Math.max(0.0F, 1.0F - (float) Math.hypot(u / Math.max(1.0F, Math.hypot(u, v)) * r + 0.34F, v / Math.max(1.0F, Math.hypot(u, v)) * r + 0.38F) / 0.5F);
        int emblem = design.get(BoxChoice.EMBLEM);
        if (emblem > 0 && r < 0.9F) {
            Stamp stamp = GripPaint.emblems.apply(emblem - 1);
            if (stamp != null) {
                float half = BoxShapes.cap(design) * BoxShapes.called(design) * BoxShapes.SHARP; // (its edge, in texels)
                float by = half * 1.3F / Math.max(stamp.width(), stamp.height());
                int i = (int) Math.floor(u / by + stamp.width() / 2.0F);
                int j = (int) Math.floor(v / by + stamp.height() / 2.0F);
                if (i >= 0 && j >= 0 && i < stamp.width() && j < stamp.height() && stamp.at(i, j) == Stamp.FILL) {
                    return shade(design.color(BoxChoice.INK).rgb, 1.0F);
                }
            }
        }
        return shade(rgb, light);
    }

    /** What's in front of one: holes, with metal round them. */
    static int grille(BoxDesign design, float r, float u, float v) {
        int rgb = design.color(BoxChoice.CORNER_COLOR).rgb;
        int i = (int) Math.floor(u);
        int j = (int) Math.floor(v);
        if (r > 0.94F) {
            return shade(rgb, 0.9F);
        }
        boolean metal = switch (design.get(BoxChoice.GRILLE)) {
            case BoxChoice.MESH -> Math.floorMod(j, 2) == 0 || Math.floorMod(i + Math.floorDiv(j, 2), 2) == 0 && Math.floorMod(j, 4) != 1;
            case BoxChoice.BARS -> {
                float ring = r * 5.0F - (float) Math.floor(r * 5.0F);
                yield ring < 0.24F || r < 0.12F || Math.min(Math.abs(u), Math.abs(v)) < 1.1F && r < 0.96F;
            }
            default -> Math.floorMod(i + 1, 7) < 2 || Math.floorMod(j + 1, 7) < 2 || r < 0.16F;
        };
        return metal ? shade(rgb, 0.92F + 0.14F * Math.max(0.0F, -(u + v) / (Math.abs(u) + Math.abs(v) + 1.0F))) : 0;
    }

    /** What letters are on: a little plate, {@code wide} by {@code high} texels. */
    static int plate(BoxDesign design, int x, int y, int wide, int high) {
        int edge = Math.min(Math.min(x, wide - 1 - x), Math.min(y, high - 1 - y));
        int ink = design.color(BoxChoice.INK).rgb;
        if (Math.min(x, wide - 1 - x) + Math.min(y, high - 1 - y) < 2) {
            return 0;
        }
        String text = design.letters();
        int i = Math.floorDiv(x * 2 + 1 - wide + WheelLetters.width(text), 2);
        int j = Math.floorDiv(y * 2 + 1 - high + WheelLetters.HEIGHT, 2);
        boolean on = WheelLetters.is(text, i, j);
        return edge == 0 || on ? shade(ink, edge == 0 ? 0.8F : 1.0F) : shade(BLACK, 1.0F + 0.8F * (1.0F - (float) y / high));
    }

    /** Metal, or whatever color it is, for corners and rims: brushed along it. */
    static int metal(int rgb, int x, int y) {
        return shade(rgb, 0.92F + 0.09F * hash(x / 6, y, 71) + 0.05F * hash(x, y, 72));
    }
}
