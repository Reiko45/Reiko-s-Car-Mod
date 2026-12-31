package com.reiko.cars.fuel;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * The color the end of a spark plug comes out, which is how anybody's ever told how a carburetor's jetted: bone white for far too little fuel, black with soot for
 * far too much, and the tan of a biscuit for about right.
 */
public enum Plug {
    WHITE(0xF4F2EA, 0xFF7070), PALE(0xDDD2BC, 0xFFC266), TAN(0xB08A5C, 0x7FD67F), DARK(0x5E4732, 0xFFC266), SOOTY(0x1C1A19, 0xFF7070);

    /** What it looks like; and what to write it in. */
    public final int color;
    public final int ink;

    Plug(int color, int ink) {
        this.color = color;
        this.ink = ink;
    }

    /** What {@code rich} steps too rich does to one: up to a step and a half either way, there's no telling it from just right. */
    public static Plug of(double rich) {
        return rich < -4.0 ? WHITE : rich < -1.5 ? PALE : rich <= 1.8 ? TAN : rich <= 4.5 ? DARK : SOOTY;
    }

    public Component displayName() {
        return Component.translatable("fuel.reikocars.plug." + name().toLowerCase(Locale.ROOT));
    }

    /** What to do about it, for the jet that has most to say there: "Go a size or two up". */
    public Component advice() {
        return Component.translatable("fuel.reikocars.plug." + name().toLowerCase(Locale.ROOT) + ".advice");
    }
}
