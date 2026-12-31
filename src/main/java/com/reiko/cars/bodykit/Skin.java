package com.reiko.cars.bodykit;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a piece of a body kit is made of, and what that looks like. */
public enum Skin {
    /** Sheet steel, in whatever color the part's painted. */
    PAINTED(1.0F, 1.0F, 1.0F),
    /** In the color that's been picked for this kit. */
    ENAMEL(1.0F, 1.0F, 1.5F),
    CHROME(1.15F, 1.05F, 3.0F),
    BRUSHED(0.62F, 0.8F, 3.0F),
    BLACK(1.0F, 1.0F, 0.5F),
    GLOSS(1.0F, 1.0F, 1.0F),
    /** Plate that nobody's painted. */
    STEEL(1.5F, 1.55F, 0.0F),
    CARBON(0.4F, 0.6F, 7.0F),
    PLASTIC(0.55F, 0.7F, 0.0F),
    RUBBER(0.9F, 1.1F, 0.5F),
    GOLD(1.7F, 0.85F, 12.0F),
    COPPER(1.25F, 0.85F, 4.0F),
    WOOD(0.6F, 0.6F, 1.0F);

    /** What it weighs, how much of a knock it takes, both against sheet steel, and what it adds to the price. */
    public final float heavy;
    public final float tough;
    public final float worth;

    Skin(float heavy, float tough, float worth) {
        this.heavy = heavy;
        this.tough = tough;
        this.worth = worth;
    }

    /** Whether it takes the part's own paint. */
    public boolean isPainted() {
        return this == PAINTED;
    }

    public Component displayName() {
        return Component.translatable("bodykit.reikocars.skin." + name().toLowerCase(Locale.ROOT));
    }

    /** What it's like about the middle, for a chip on a screen. */
    public int chip(int paint, int accent) {
        return 0xFF000000 | switch (this) {
            case PAINTED -> paint;
            case ENAMEL -> accent;
            case CHROME -> 0xDDE3EA;
            case BRUSHED -> 0xB4B8C0;
            case BLACK -> 0x2B2C31;
            case GLOSS -> 0x0E0F12;
            case STEEL -> 0x74787F;
            case CARBON -> 0x34363B;
            case PLASTIC -> 0x3C3D41;
            case RUBBER -> 0x1D1D1F;
            case GOLD -> 0xEDC252;
            case COPPER -> 0xD0825A;
            case WOOD -> 0x9C6A3C;
        };
    }

    /** The color of texel ({@code x}, {@code y}) of a piece that's {@code w} by {@code h} of them, as ARGB; {@code accent} is what {@link #ENAMEL} is. */
    int at(int x, int y, int w, int h, int accent) {
        float down = h <= 1 ? 0.5F : (y + 0.5F) / h;
        return switch (this) {
            case PAINTED -> shade(0xECECEE, 0.985F + 0.03F * hash(x, y, 3));
            case ENAMEL -> shade(accent, (0.97F + 0.05F * hash(x, y, 4)) * (1.05F - 0.08F * down));
            case CHROME -> polished(0xE4EAF2, 0x737C8A, down, 0.97F + 0.05F * hash(x / 3, y, 5));
            case GOLD -> polished(0xFBD96C, 0x9A6B1E, down, 0.96F + 0.06F * hash(x / 3, y, 6));
            case COPPER -> polished(0xEFA57C, 0x8A4727, down, 0.95F + 0.07F * hash(x / 3, y, 7));
            case BRUSHED -> shade(0xBCC0C8, 0.88F + 0.16F * hash(x / 9, y, 8) + 0.05F * hash(x, y, 9));
            case BLACK -> shade(0x2B2C31, 0.93F + 0.12F * hash(x, y, 10));
            case GLOSS -> shade(0x121317, down < 0.22F ? 2.5F : down < 0.3F ? 1.6F : 0.95F + 0.1F * hash(x, y, 11));
            case STEEL -> {
                float blot = hash(x / 5, y / 4, 12) * 0.5F + hash(x / 2, y / 2, 13) * 0.3F + hash(x, y, 14) * 0.2F;
                yield shade(mix(0x7B7F87, 0x5E5A57, blot * 0.8F), 0.9F + 0.18F * hash(x, y, 15));
            }
            case CARBON -> shade(0x2C2E33, ((x >> 1) + (y >> 1) & 1) == 0 ? 0.74F : (x + y & 1) == 0 ? 1.32F : 1.16F);
            case PLASTIC -> shade(0x3A3B3F, 0.8F + 0.34F * hash(x, y, 16));
            case RUBBER -> shade(0x1F1F21, 0.88F + 0.2F * hash(x, y, 17));
            case WOOD -> {
                float ring = (float) Math.sin((y + 1.6F * hash(x / 7, y / 5, 18) + 0.6F * Math.sin(x * 0.17F)) * 1.7F);
                yield shade(mix(0xA8743F, 0x7A4C25, 0.5F + 0.38F * ring), 0.94F + 0.1F * hash(x / 3, y, 19));
            }
        };
    }

    /** Bright metal, as it always is in pictures: sky above, a dark line where the ground starts, and that getting lighter toward the bottom. */
    private static int polished(int light, int dark, float down, float grain) {
        float much = down < 0.42F ? 0.02F + 0.25F * down : down < 0.56F ? 0.95F : 0.62F - 0.75F * (down - 0.56F);
        return shade(mix(light, dark, much), grain * (down < 0.12F ? 1.08F : 1.0F));
    }
}
