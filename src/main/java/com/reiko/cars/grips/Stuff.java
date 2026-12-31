package com.reiko.cars.grips;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a steering wheel's rim, a knob, or anything that holds either of them is made out of. */
public enum Stuff {
    OAK(Sort.WOOD, 0xB58D57, 0.75F, 1.0F, "minecraft:oak_logs"),
    MAPLE(Sort.WOOD, 0xDDC593, 0.70F, 1.5F, "minecraft:birch_logs"),
    WALNUT(Sort.WOOD, 0x5F3D22, 0.64F, 3.0F, "minecraft:dark_oak_logs"),
    MAHOGANY(Sort.WOOD, 0x7F3526, 0.60F, 3.0F, "minecraft:mangrove_logs"),
    CHERRY(Sort.WOOD, 0xD99E90, 0.58F, 3.0F, "minecraft:cherry_logs"),
    ACACIA(Sort.WOOD, 0xB4602F, 0.80F, 2.0F, "minecraft:acacia_logs"),
    CRIMSON(Sort.WOOD, 0x7C2F4C, 0.82F, 5.0F, "minecraft:crimson_stems"),
    WARPED(Sort.WOOD, 0x2E8078, 0.82F, 5.0F, "minecraft:warped_stems"),
    ALUMINUM(Sort.METAL, 0xC3C8CF, 2.7F, 4.0F, "c:ingots/iron"),
    BLACK_STEEL(Sort.METAL, 0x3B3E45, 7.8F, 4.0F, "c:ingots/iron"),
    BRASS(Sort.METAL, 0xD2A548, 8.5F, 12.0F, "c:ingots/gold"),
    COPPER(Sort.METAL, 0xC9774A, 8.9F, 5.0F, "c:ingots/copper"),
    CARBON(Sort.CARBON, 0x2A2C31, 1.6F, 14.0F, "minecraft:coals"),
    /** Poured, and colored to order. */
    RESIN(Sort.RESIN, 0xF2F3F1, 1.2F, 2.0F, "c:slime_balls"),
    BONE(Sort.BONE, 0xE9E0C6, 1.9F, 4.0F, "c:bones"),
    MARBLE(Sort.STONE, 0xE7E5E2, 2.7F, 8.0F, "c:gems/quartz"),
    ONYX(Sort.STONE, 0x1B1822, 2.65F, 9.0F, "c:obsidians"),
    JADE(Sort.STONE, 0x3FA76B, 3.3F, 26.0F, "c:gems/emerald"),
    AMETHYST(Sort.STONE, 0x9A6BD8, 2.65F, 12.0F, "c:gems/amethyst");

    /** What it's like to work, and to hold. */
    public enum Sort {
        /** Cuts easily, and splits if it's rushed. */
        WOOD(0.085F, 0.55F, 0.55F),
        /** Slow, and it rings when the tool digs in. */
        METAL(0.05F, 0.38F, 0.22F),
        /** All dust: it comes off fast, and frays. */
        CARBON(0.07F, 0.45F, 0.45F),
        /** The easiest there is. */
        RESIN(0.1F, 0.7F, 0.35F),
        BONE(0.07F, 0.48F, 0.45F),
        /** The slowest, and it cracks. */
        STONE(0.042F, 0.3F, 0.15F);

        /** How much of what's to come off goes in a step, with the tool full on it; how deep that can be all at once before it's a mess; and how well bare hands hold on to it, 0 to 1. */
        public final float cuts;
        public final float bites;
        final float holds;

        Sort(float cuts, float bites, float holds) {
            this.cuts = cuts;
            this.bites = bites;
            this.holds = holds;
        }
    }

    public final Sort sort;
    public final int rgb;
    /** What a cubic centimeter of it weighs, in grams; and what enough for a steering wheel's worth, in dollars. */
    final float dense;
    final float worth;
    /** The items it's made of. */
    final String tag;

    Stuff(Sort sort, int rgb, float dense, float worth, String tag) {
        this.sort = sort;
        this.rgb = rgb;
        this.dense = dense;
        this.worth = worth;
        this.tag = tag;
    }

    /** Whether it comes in any color there is. */
    public boolean isColored() {
        return this == RESIN;
    }

    public Component displayName() {
        return Component.translatable("grips.reikocars.stuff." + name().toLowerCase(Locale.ROOT));
    }
}
