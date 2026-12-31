package com.reiko.cars.speaker;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a speaker box is built out of. */
public enum BoxWood {
    /** Sawdust and glue. Heavy, dull, and as good for this as anything. */
    PRESSED(Sort.PRESSED, 0xB99C6E, 0.74F, 1.0F, 1.0F, "minecraft:planks"),
    BIRCH(Sort.PLY, 0xDDC593, 0.66F, 1.35F, 2.0F, "minecraft:birch_logs"),
    OAK(Sort.WOOD, 0xB58D57, 0.75F, 1.25F, 2.0F, "minecraft:oak_logs"),
    WALNUT(Sort.WOOD, 0x5F3D22, 0.64F, 1.2F, 4.0F, "minecraft:dark_oak_logs"),
    MAHOGANY(Sort.WOOD, 0x7F3526, 0.60F, 1.15F, 4.0F, "minecraft:mangrove_logs"),
    CHERRY(Sort.WOOD, 0xD99E90, 0.58F, 1.15F, 4.0F, "minecraft:cherry_logs"),
    BAMBOO(Sort.PLY, 0xD8C06A, 0.69F, 1.5F, 3.0F, "minecraft:bamboo_blocks"),
    CRIMSON(Sort.WOOD, 0x7C2F4C, 0.82F, 1.3F, 6.0F, "minecraft:crimson_stems"),
    WARPED(Sort.WOOD, 0x2E8078, 0.82F, 1.3F, 6.0F, "minecraft:warped_stems"),
    ALUMINUM(Sort.METAL, 0xC3C8CF, 2.7F, 2.4F, 9.0F, "c:ingots/iron"),
    /** Clear, so there's no hiding what's in it. */
    ACRYLIC(Sort.CLEAR, 0xCFE6EE, 1.19F, 0.8F, 5.0F, "c:glass_blocks");

    public enum Sort {
        PRESSED, PLY, WOOD, METAL, CLEAR
    }

    public final Sort sort;
    public final int rgb;
    /** What a liter of it weighs, in kilograms; how little it gives, against pressed board as thick; and what a sheet of it's worth, in dollars. */
    final float dense;
    final float stiff;
    final float worth;
    /** The items it's made of. */
    final String tag;

    BoxWood(Sort sort, int rgb, float dense, float stiff, float worth, String tag) {
        this.sort = sort;
        this.rgb = rgb;
        this.dense = dense;
        this.stiff = stiff;
        this.worth = worth;
        this.tag = tag;
    }

    public boolean isClear() {
        return sort == Sort.CLEAR;
    }

    public Component displayName() {
        return Component.translatable("speaker.reikocars.wood." + name().toLowerCase(Locale.ROOT));
    }
}
