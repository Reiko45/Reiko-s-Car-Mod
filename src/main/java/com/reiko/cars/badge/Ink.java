package com.reiko.cars.badge;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

/** What a badge is made in: enamel in any dye's color, or a bright metal. Each has a letter, in the order they're in on the palette. */
public final class Ink {
    /** Chrome, gold, copper and black chrome: after the sixteen dyes. */
    private static final String[] METALS = {"chrome", "gold", "copper", "black_chrome"};
    private static final int[] SHINES = {0xDDE4EA, 0xF2C14A, 0xD98352, 0x59616B};
    public static final int COUNT = 16 + METALS.length;
    public static final char CHROME = 'q';
    public static final char GOLD = 'r';
    public static final char COPPER = 's';
    public static final char BLACK_CHROME = 't';

    private Ink() {
    }

    public static boolean isOne(char ink) {
        return ink >= 'a' && ink < 'a' + COUNT;
    }

    public static char of(int index) {
        return (char) ('a' + index);
    }

    public static char of(DyeColor dye) {
        return of(dye.getId());
    }

    public static boolean isMetal(char ink) {
        return isOne(ink) && ink - 'a' >= 16;
    }

    /** Its color, without its shine: red, green and blue. */
    public static int rgb(char ink) {
        int index = ink - 'a';
        return index >= 16 ? SHINES[index - 16] : DyeColor.byId(index).getTextureDiffuseColor() & 0xFFFFFF;
    }

    public static Component name(char ink) {
        int index = ink - 'a';
        return index >= 16 ? Component.translatable("badge.reikocars.ink." + METALS[index - 16])
                : Component.translatable("color.minecraft." + DyeColor.byId(index).getName());
    }
}
