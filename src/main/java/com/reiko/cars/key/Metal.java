package com.reiko.cars.key;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** What a key's blade can be plated with, and its ring made of. */
public enum Metal {
    STEEL(0xC6CBD2, null), BRASS(0xD2A84C, "c:ingots/copper"), COPPER(0xD07E4E, "c:ingots/copper"), GOLD(0xF4C844, "c:ingots/gold"), BLACK(0x3C4048, "minecraft:coals"),
    /** Held in a flame till it's gone all colors. */
    BURNT(0x7C8FE0, "c:gems/amethyst");

    public final int rgb;
    /** What it takes for a blade of it, besides the blank; null for nothing. */
    @Nullable
    final String takes;

    Metal(int rgb, @Nullable String takes) {
        this.rgb = rgb;
        this.takes = takes;
    }

    /** What color it is so far along it, 0 to 1: all the same, but for one that's been burnt. */
    public int at(float along) {
        if (this != BURNT) {
            return rgb;
        }
        int[] colors = {0xE8C55A, 0xE0885A, 0xB45CC0, 0x5A6CE4, 0x46BCE0, 0x8AE0C8};
        float at = Math.clamp(along, 0.0F, 1.0F) * (colors.length - 1);
        int i = Math.min(colors.length - 2, (int) at);
        return com.reiko.cars.glass.ShapeMaker.mix(colors[i], colors[i + 1], at - i);
    }

    public Component displayName() {
        return Component.translatable("key.reikocars.metal." + name().toLowerCase(Locale.ROOT));
    }
}
