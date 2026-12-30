package com.reiko.cars.glass;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.custom.Workmanship;
import java.util.Arrays;

/** Paints glass, and what goes round it: every color is ARGB, and the pictures come out as ABGR, as the game has them. */
public final class PanePaint {
    /** Four texels to each of a car's pixels. */
    public static final float FINE = 4.0F;
    private static final int GLASS = 0xBFD3DE;

    private PanePaint() {
    }

    /** ARGB the other way about; and the other way about again. */
    public static int abgr(int color) {
        return ShapeMaker.abgr(color);
    }

    /**
     * A sheet of {@code design}'s glass, {@code width} by {@code height} texels, for something {@code wide} by {@code tall} of a car's pixels.
     * {@code own}: whether it's cut to the design's own shape and size; for any other window what's drawn on it goes in the middle, as big as it can.
     */
    public static int[] sheet(PaneDesign design, int width, int height, float wide, float tall, boolean own, Workmanship level) {
        Sheet sheet = new Sheet(design, wide, tall, own, level);
        int[] out = new int[width * height];
        Arrays.setAll(out, i -> ShapeMaker.abgr(sheet.at(i % width, i / width, (i % width + 0.5F) / width, (i / width + 0.5F) / height)));
        return out;
    }

    /** The same, a texel at a time. */
    public static final class Sheet {
        private final PaneDesign design;
        private final float wide;
        private final float tall;
        private final boolean own;
        private final Workmanship level;
        private final float across;
        private final float down;

        public Sheet(PaneDesign design, float wide, float tall, boolean own, Workmanship level) {
            this.design = design;
            this.wide = wide;
            this.tall = tall;
            this.own = own;
            this.level = level;
            float scale = Math.min(wide / design.wide, tall / design.tall);
            this.across = own ? 1.0F : design.wide * scale / wide;
            this.down = own ? 1.0F : design.tall * scale / tall;
        }

        /** What's at ({@code u}, {@code v}) of it, 0 to 1 each way, which is its texel {@code x}, {@code y}: ARGB. */
        public int at(int x, int y, float u, float v) {
            float au = (u - 0.5F) / across + 0.5F;
            float av = (v - 0.5F) / down + 0.5F;
            PaneArt.Ink ink = au < 0.0F || av < 0.0F || au >= 1.0F || av >= 1.0F ? PaneArt.Ink.CLEAR : design.art.ink(au, av);
            return PanePaint.at(design, x, y, u, v, wide, tall, ink, own && level == Workmanship.ROUGH ? chipped(design, u, v, x, y) : 0.0F);
        }
    }

    /** How badly it's chipped there: it is, along its edge, if it wasn't cut with care. */
    private static float chipped(PaneDesign design, float u, float v, int x, int y) {
        float edge = design.outline.toEdge(u, v, design.wide, design.tall);
        return edge < 0.9F * hash(x / 2, y / 2, 33) && hash(x, y, 34) > 0.35F ? 0.55F : 0.0F;
    }

    private static int at(PaneDesign design, int x, int y, float u, float v, float wide, float tall, PaneArt.Ink ink, float chip) {
        int color = mix(GLASS, design.tint.rgb, Math.min(1.0F, design.strength * 0.27F));
        float thick = 0.15F + 0.085F * design.strength;
        // (A sheen across it, where the sky would be in it.)
        float slant = (u * wide * 0.6F + v * tall) / (tall + wide * 0.6F);
        float sheen = Math.abs(slant - 0.32F) < 0.045F || Math.abs(slant - 0.42F) < 0.016F ? 1.0F : 0.0F;
        switch (design.finish) {
            case FROSTED -> {
                color = mix(color, 0xF0F6F8, 0.7F);
                thick = 0.6F + 0.14F * hash(x, y, 41);
                sheen *= 0.3F;
            }
            case MIRROR -> {
                float sky = Math.clamp(1.0F - Math.abs(v - 0.52F) * 1.7F, 0.0F, 1.0F);
                color = mix(mix(0x8FA2B4, 0xE8F0F6, sky), design.tint.rgb, design.strength * 0.16F);
                color = v > 0.52F ? mix(color, 0x59636C, 0.35F) : color;
                thick = 0.93F;
            }
            case RAINBOW -> {
                float hue = u * 1.1F * Math.max(1.0F, wide / tall) + v * 0.9F + 0.06F * (float) Math.sin(v * 21.0F + u * 9.0F);
                color = mix(rainbow(hue), color, 0.12F + design.strength * 0.1F);
                thick = 0.42F + 0.08F * (float) Math.sin(hue * 19.0F);
            }
            default -> {
            }
        }
        float dark = design.smoke / (float) PaneDesign.DARKEST;
        color = mix(color, 0x0C0E12, dark * (design.finish == PaneDesign.Finish.MIRROR ? 0.6F : 0.92F));
        thick = 1.0F - (1.0F - thick) * (1.0F - 0.78F * dark);
        if (design.strip > 0) {
            float strip = Math.clamp((design.strip * 0.12F - v) * 14.0F + 0.5F, 0.0F, 1.0F);
            color = mix(color, 0x10151C, strip * 0.85F);
            thick = 1.0F - (1.0F - thick) * (1.0F - 0.72F * strip);
        }
        if (ink != PaneArt.Ink.CLEAR) {
            // (Through dark glass, what's etched shows up pale; what's stained is as it's painted.)
            float grain = ink.isStain() ? 0.94F + 0.1F * hash(x, y, 43) : 0.9F + 0.16F * hash(x, y, 44);
            color = shade(mix(color, ink.rgb, 0.94F), grain) & 0xFFFFFF;
            thick = Math.max(thick, ink.thick);
            sheen *= 0.45F;
        }
        if (chip > 0.0F) {
            color = mix(color, 0xF4F8FA, 0.8F);
            thick = Math.max(thick, chip);
        }
        color = mix(color, 0xFFFFFF, sheen * 0.5F);
        // (Never quite solid: it's drawn with the glass because it isn't.)
        return shade(color, 1.0F, Math.clamp(Math.round((thick + sheen * 0.12F) * 255.0F), 1, 250));
    }

    private static int rainbow(float hue) {
        int out = 0;
        for (int i = 0; i < 3; i++) {
            out = out << 8 | Math.round(150.0F + 100.0F * (float) Math.sin((hue + i / 3.0F) * 2.0F * Math.PI));
        }
        return out;
    }

    /** How big a picture of what goes round a pane is, in texels: along it and across it. */
    public static final int TRIM_LONG = 24;
    public static final int TRIM_WIDE = 8;

    /** What goes round one: its outer half's the first four rows, and its top the rest. */
    public static int[] trim(PaneDesign.Trim trim) {
        int[] out = new int[TRIM_LONG * TRIM_WIDE];
        Arrays.setAll(out, i -> {
            int x = i % TRIM_LONG;
            int y = i / TRIM_LONG;
            return ShapeMaker.abgr(switch (trim) {
                case FLUSH -> shade(0x17181B, 0.9F + 0.2F * hash(x, y, 51));
                case RUBBER -> shade(0x222327, (y < 3 ? 1.3F : y == 3 ? 1.5F : 0.95F) * (0.92F + 0.16F * hash(x, y, 52)));
                case CHROME -> shade(0xD9DEE6, (y < 2 ? 0.8F : y == 2 ? 1.1F : y == 3 ? 1.12F : y == 5 ? 0.62F : 0.95F) * (0.96F + 0.08F * hash(x / 3, y, 53)));
                case BODY -> shade(0xECECEE, y < 3 ? 0.93F : y == 3 ? 1.05F : y == 7 ? 0.86F : 1.0F);
                case BRASS -> shade(0xE2B65A, (y < 2 ? 0.8F : y == 3 ? 1.14F : y == 5 ? 0.66F : 0.94F) * (0.94F + 0.1F * hash(x / 2, y, 54)));
                case RIVETS -> {
                    int bx = Math.floorMod(x, 6) - 3;
                    int by = y - 5;
                    boolean on = bx >= -1 && bx <= 0 && by >= -1 && by <= 0;
                    yield on ? shade(0xD0D4D8, by < 0 ? 1.1F : 0.78F) : shade(0x8D949B, (y < 3 ? 0.78F : (bx == 1 || by == 1) && bx >= -1 && bx <= 1 && by >= -1 && by <= 1 ? 0.6F : 1.0F)
                            * (0.93F + 0.12F * hash(x, y, 55)));
                }
            });
        });
        return out;
    }

    /** The cut edge of whatever it's in. */
    public static final int EDGE = 0xFF25262A;
}
