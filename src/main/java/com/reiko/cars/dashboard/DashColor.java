package com.reiko.cars.dashboard;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What there is to pick from for everything on a dashboard of somebody's own: plastics, leathers, timber and metal first and last, and lights in between. */
public enum DashColor {
    BLACK(0x1A1B1E), CHARCOAL(0x35383E), GRAY(0x71777F), SILVER(0xBCC1C9), WHITE(0xF2F3F1), CREAM(0xEDE2C6), TAN(0xC79A62), SADDLE(0x9A5B30),
    BROWN(0x5B3822), WALNUT(0x74472A), CHERRY(0x7E3022), OXBLOOD(0x641A20), RED(0xDC2C26), ORANGE(0xF07C1E), AMBER(0xFFAA28), YELLOW(0xF8D83C),
    LIME(0x9EE43C), GREEN(0x32BE5A), FOREST(0x1F5A38), OLIVE(0x6C6C34), MINT(0x92EAC8), TEAL(0x1E9C9A), CYAN(0x40DAF4), ICE(0xC2EBFF),
    BLUE(0x2F72EA), NAVY(0x1E2F5C), PURPLE(0x7E42D6), MAGENTA(0xD63CBE), PINK(0xF793C4), GOLD(0xD8AA42), BRASS(0xB08C46), COPPER(0xC8743F);

    public final int rgb;

    DashColor(int rgb) {
        this.rgb = rgb;
    }

    public Component displayName() {
        return Component.translatable("dashboard.reikocars.color." + name().toLowerCase(Locale.ROOT));
    }
}
