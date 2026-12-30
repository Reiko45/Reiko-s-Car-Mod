package com.reiko.cars.glass;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What colors lamps come in, and the glass in front of them. */
public enum LampColor {
    WARM(0xFFDFA0), WHITE(0xFFF8EC), ICE(0xD6E8FF), YELLOW(0xFFE23A), AMBER(0xFFA016), ORANGE(0xFF6A12), RED(0xFF2418), CRIMSON(0xD80A32),
    PINK(0xFF6FB4), MAGENTA(0xFF2FD8), PURPLE(0x9A3CFF), BLUE(0x2A50FF), SKY(0x3FB4FF), CYAN(0x26F0EA), GREEN(0x2BEA5A), LIME(0xA8F52A);

    public final int rgb;

    LampColor(int rgb) {
        this.rgb = rgb;
    }

    public Component displayName() {
        return Component.translatable("lamps.reikocars.color." + name().toLowerCase(Locale.ROOT));
    }
}
