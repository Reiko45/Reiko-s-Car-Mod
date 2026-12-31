package com.reiko.cars.grips;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.wheels.WheelLetters;
import java.util.function.IntFunction;
import org.jetbrains.annotations.Nullable;

/** What steering wheels and knobs of people's own are painted with, a texel at a time: grain, stitches, and what's in the middle of them. */
public final class GripPaint {
    /** The emblems there are to stamp on things, by number, from the badges' own sheet. Only the players' own games ever paint anything, so only they fill this in. */
    @SuppressWarnings("StaticNonFinalField")
    public static IntFunction<Stamp> emblems = which -> null;

    /** How many texels there are across what's in the middle of a wheel, or on top of a knob. */
    static final int FACE = 48;

    private GripPaint() {
    }

    private static float ease(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    /** The same number for the same place, 0 to 1, going smoothly from one to the next. */
    public static float smooth(float x, float y, int seed) {
        int i = (int) Math.floor(x);
        int j = (int) Math.floor(y);
        float u = ease(x - i);
        float v = ease(y - j);
        float a = hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u;
        float b = hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u;
        return a * (1 - v) + b * v;
    }

    private static int shadeOf(int rgb, float light) {
        return shade(rgb, light) & 0xFFFFFF;
    }

    /** {@code stuff}, {@code x} texels along the grain and {@code y} across it, {@code light} times as light as it is; in {@code color}, if it comes in any. */
    static int stuff(Stuff stuff, DashColor color, float x, float y, float light) {
        int rgb = stuff.isColored() ? color.rgb : stuff.rgb;
        int i = (int) Math.floor(x);
        int j = (int) Math.floor(y);
        return switch (stuff.sort) {
            case WOOD -> {
                // Long rings, a bit bent, little flecks along them, and a shine down one side.
                float bend = 2.6F * smooth(x / 40.0F, y / 11.0F, 21) + 0.5F * smooth(x / 13.0F, y / 5.0F, 22);
                float ring = y * 0.3F + bend * 1.8F;
                float line = ring - (float) Math.floor(ring);
                float grain = ease(line < 0.75F ? line / 0.75F : (1.0F - line) / 0.25F);
                float fleck = smooth(x / 7.0F, y * 1.4F, 23);
                yield shade(mix(shadeOf(rgb, 0.66F), shadeOf(rgb, 1.18F), Math.clamp(grain * 0.68F + fleck * 0.42F, 0.0F, 1.0F)), light);
            }
            case METAL -> shade(rgb, light * (0.93F + 0.1F * hash((int) Math.floor(x / 9.0F + hash(j, 2, 31) * 5.0F), j, 32) + 0.04F * hash(i, j, 33)));
            case CARBON -> {
                boolean over = Math.floorMod(i / 2 + j / 2, 4) < 2;
                float thread = (over ? i : j) % 2 == 0 ? 1.0F : 0.86F;
                yield shade(rgb, light * thread * (over ? 1.4F : 0.78F));
            }
            // (There's something swirled in it, if you look.)
            case RESIN -> shade(rgb, light * (0.95F + 0.09F * smooth(x / 9.0F + 2.0F * smooth(x / 14.0F, y / 9.0F, 42), y / 7.0F, 41)));
            case BONE -> {
                float crack = Math.abs(smooth(x / 16.0F, y / 4.0F, 52) - 0.5F);
                yield shade(rgb, light * (crack < 0.018F ? 0.72F : 0.93F + 0.07F * smooth(x / 5.0F, y / 3.0F, 51) + 0.03F * hash(i, j, 53)));
            }
            case STONE -> stone(stuff, rgb, x, y, i, j, light);
        };
    }

    private static int stone(Stuff stuff, int rgb, float x, float y, int i, int j, float light) {
        float vein = Math.abs(smooth(x / 13.0F + 1.6F * smooth(x / 7.0F, y / 7.0F, 61), y / 9.0F, 62) - 0.5F);
        float cloud = smooth(x / 8.0F, y / 8.0F, 63);
        return switch (stuff) {
            case MARBLE -> shade(mix(rgb, 0x8C8E96, vein < 0.03F ? 0.75F : vein < 0.06F ? 0.3F : 0.0F), light * (0.94F + 0.08F * cloud));
            case ONYX -> shade(mix(rgb, 0xC9BFD6, vein < 0.016F ? 0.55F : 0.0F), light * (0.85F + 0.5F * cloud));
            case JADE -> shade(mix(rgb, 0xBFE8C6, Math.clamp(cloud * 1.3F - 0.45F, 0.0F, 0.6F)), light * (0.92F + 0.12F * smooth(x / 3.0F, y / 3.0F, 64)));
            // Crystal: it's in facets, and every so often there's a spark.
            default -> {
                float facet = hash((int) Math.floor(x / 5.0F + y / 9.0F), (int) Math.floor(y / 6.0F - x / 11.0F), 65);
                yield shade(mix(rgb, 0xF2E3FF, hash(i, j, 66) > 0.985F ? 0.9F : facet * 0.35F), light * (0.8F + 0.35F * facet));
            }
        };
    }

    /** {@code covering} in {@code color}, {@code x} texels along what it's round and {@code y} round that. */
    public static int covering(Covering covering, DashColor color, float x, float y, float light) {
        int rgb = color.rgb;
        int i = (int) Math.floor(x);
        int j = (int) Math.floor(y);
        return switch (covering) {
            case LEATHER -> shade(rgb, light * leather(x, y, i, j));
            case PERFORATED -> {
                int row = Math.floorMod(j, 4);
                boolean hole = Math.floorMod(j, 2) == 0 && Math.floorMod(i + row, 4) == 0;
                yield shade(rgb, light * (hole ? 0.42F : leather(x, y, i, j)));
            }
            case SUEDE -> shade(rgb, light * (0.8F + 0.24F * smooth(x / 4.0F + y / 9.0F, y / 3.0F, 11) + 0.1F * hash(i, j, 12)));
            case WOVEN -> {
                int a = Math.floorDiv(i + j, 5);
                int b = Math.floorDiv(i - j, 5);
                boolean over = Math.floorMod(a + b, 2) == 0;
                float across = over ? Math.floorMod(i + j, 5) : Math.floorMod(i - j, 5);
                yield shade(rgb, light * (across < 1.0F ? 0.55F : (over ? 1.04F : 0.88F) * (0.96F + 0.06F * hash(i, j, 14))));
            }
            case SNAKESKIN -> {
                int a = Math.floorMod(i + j, 6);
                int b = Math.floorMod(i - j, 6);
                float edge = a == 0 || b == 0 ? 0.6F : 1.0F;
                boolean dark = smooth(x / 11.0F, y / 9.0F, 71) > 0.56F;
                yield shade(mix(rgb, 0x1B1712, dark ? 0.45F : 0.0F), light * edge * (0.94F + 0.1F * hash(Math.floorDiv(i + j, 6), Math.floorDiv(i - j, 6), 72)));
            }
            case CORD -> {
                float turn = Math.floorMod(i, 4);
                boolean twist = Math.floorMod(i + j, 3) == 0;
                yield shade(rgb, light * (turn == 0 ? 0.55F : turn == 1 || turn == 3 ? 0.88F : 1.05F) * (twist ? 0.86F : 1.0F));
            }
            case RUBBER -> shade(rgb, light * (Math.floorMod(i, 5) < 2 ? 0.72F : 0.95F) * (0.97F + 0.05F * hash(i, j, 15)));
            case FUR -> shade(rgb, light * (0.7F + 0.34F * smooth(x / 2.2F, y / 4.0F + 1.4F * smooth(x / 6.0F, y / 6.0F, 82), 81) + 0.16F * hash(i, j, 83)));
        };
    }

    /** Creases round little cells. */
    private static float leather(float x, float y, int i, int j) {
        float cell = smooth(x * 0.7F, y * 0.7F, 7);
        float crease = 1.0F - 0.13F * Math.max(0.0F, 1.0F - Math.abs(cell - 0.5F) / 0.09F);
        return crease * (0.94F + 0.09F * smooth(x / 7.0F, y / 7.0F, 8) + 0.03F * hash(i, j, 9));
    }

    /**
     * What there is of the stitching where the covering's sewn up, {@code along} texels along that and {@code off} it: the thread's color, a darker one for a hole or for the seam,
     * or 0 for none.
     */
    static int stitch(int style, int thread, int along, int off) {
        int far = Math.abs(off);
        switch (style) {
            case Choice.CROSS -> {
                int at = Math.floorMod(along, 6);
                if (far <= 3 && (at == off + 3 || at == 3 - off)) {
                    return shade(thread, far == 0 ? 1.12F : 0.95F);
                }
            }
            case Choice.STRAIGHT -> {
                if (far == 2) {
                    return Math.floorMod(along, 5) < 3 ? shade(thread, 1.0F) : 0xFF101012;
                }
            }
            case Choice.HERRINGBONE -> {
                if (far <= 3 && Math.floorMod(along + (off < 0 ? off : -off), 4) == 0) {
                    return shade(thread, off < 0 ? 1.05F : 0.86F);
                }
            }
            case Choice.LACE -> {
                int at = Math.floorMod(along, 10);
                if (far <= 5 && (Math.abs(at - 5 - off) <= 1 || Math.abs(at - 5 + off) <= 1)) {
                    return shade(thread, Math.abs(at - 5 - off) == 0 || Math.abs(at - 5 + off) == 0 ? 1.1F : 0.78F);
                }
            }
            case Choice.WHIP -> {
                if (far <= 3 && Math.floorMod(along * 2 + off, 7) < 2) {
                    return shade(thread, 1.0F - 0.05F * far);
                }
            }
            default -> {
                return 0;
            }
        }
        return off == 0 ? 0xFF0C0C0E : 0;
    }

    // ---- in the middle, or on top ----

    /** What's in the middle of a wheel. */
    static int hubFace(GripDesign design, int x, int y) {
        int what = switch (design.get(Choice.FACE)) {
            case Choice.STAMPED -> Choice.KNOB_STAMPED;
            case Choice.LETTERED -> Choice.KNOB_LETTERED;
            default -> Choice.PLAIN;
        };
        return face(what, design.get(Choice.EMBLEM), design.letters(), design.color(Choice.HUB_COLOR).rgb, design.color(Choice.INK).rgb, design.get(Choice.FACE) == Choice.RINGED, x, y);
    }

    /** And what's on top of a knob: whatever it's made of, unless there's something on it. */
    static int knobFace(GripDesign design, int x, int y) {
        int what = design.get(Choice.KNOB_FACE);
        if (what == Choice.PLAIN) {
            return stuff(design.stuff(), design.stuffColor(), x * 0.5F, y * 0.5F, 1.04F);
        }
        return face(what, design.get(Choice.KNOB_EMBLEM), design.letters(), design.color(Choice.KNOB_GROUND).rgb, design.color(Choice.KNOB_INK).rgb, false, x, y);
    }

    /** One of those, {@link #FACE} texels each way. */
    private static int face(int what, int emblem, String letters, int ground, int ink, boolean ringed, int x, int y) {
        float u = x + 0.5F - FACE / 2.0F;
        float v = y + 0.5F - FACE / 2.0F;
        float out = (float) Math.hypot(u, v);
        // Enamel, with a bit of a shine across it.
        float light = 1.0F + 0.12F * Math.max(0.0F, 1.0F - Math.abs(u + v + 10.0F) / 9.0F);
        if (out > FACE * 0.46F) {
            return shade(mix(ground, 0x000000, 0.45F), 1.0F);
        }
        boolean on = switch (what) {
            case Choice.GEARS_4, Choice.GEARS_5, Choice.GEARS_6 -> gears(what + 3, x, y);
            case Choice.KNOB_STAMPED -> stamped(emblems.apply(emblem), x, y);
            case Choice.KNOB_LETTERED -> lettered(letters, x, y);
            default -> false;
        };
        if (ringed && (Math.abs(out - FACE * 0.36F) < 1.2F || Math.abs(out - FACE * 0.24F) < 0.9F)) {
            on = true;
        }
        return shade(on ? ink : ground, on ? 1.0F : light);
    }

    private static boolean stamped(@Nullable Stamp stamp, int x, int y) {
        if (stamp == null) {
            return false;
        }
        float by = FACE * 0.62F / Math.max(stamp.width(), stamp.height());
        int i = (int) Math.floor((x + 0.5F - FACE / 2.0F) / by + stamp.width() / 2.0F);
        int j = (int) Math.floor((y + 0.5F - FACE / 2.0F) / by + stamp.height() / 2.0F);
        return i >= 0 && j >= 0 && i < stamp.width() && j < stamp.height() && stamp.at(i, j) == Stamp.FILL;
    }

    private static boolean lettered(String letters, int x, int y) {
        int wide = WheelLetters.width(letters);
        if (wide == 0) {
            return false;
        }
        float by = Math.min(FACE * 0.6F / WheelLetters.HEIGHT, FACE * 0.72F / wide);
        return WheelLetters.is(letters, (int) Math.floor((x + 0.5F - FACE / 2.0F) / by + wide / 2.0F), (int) Math.floor((y + 0.5F - FACE / 2.0F) / by + WheelLetters.HEIGHT / 2.0F));
    }

    /** The small figures there are beside each gate: 1 to 6, and R. Three squares wide and five high. */
    private static final String[] FIGURES = {"010110010010111", "110001010100111", "110001010001110", "101101111001001", "111100110001110", "011100110101010", "110101110101101"};

    /** Which way the lever goes for each of {@code count} gears: a line down through every pair of them, one across, and what each is. */
    static boolean gears(int count, int x, int y) {
        int gates = (count + 2) / 2;
        int pitch = gates == 3 ? 11 : 9;
        int mid = FACE / 2;
        int left = mid - (gates - 1) * pitch / 2;
        if ((y == mid || y == mid - 1) && x >= left && x <= left + (gates - 1) * pitch) {
            return true;
        }
        for (int i = 0; i < gates; i++) {
            int gate = left + i * pitch;
            // (Reverse is down past the last, or beside it if that's taken: with an even number of gears, there's nothing opposite it.)
            int up = i * 2 < count ? i * 2 : -1;
            int down = i * 2 + 1 < count ? i * 2 + 1 : 6;
            if ((x == gate || x == gate - 1) && y >= (up < 0 ? mid : mid - 8) && y <= mid + 8) {
                return true;
            }
            if (up >= 0 && figure(up, x - gate, y - (mid - 16)) || figure(down, x - gate, y - (mid + 11))) {
                return true;
            }
        }
        return false;
    }

    /** Whether figure {@code which} is on, that far right of its middle and down from its top. */
    private static boolean figure(int which, int x, int y) {
        return x >= -1 && x <= 1 && y >= 0 && y < 5 && FIGURES[which].charAt(y * 3 + x + 1) == '1';
    }
}
