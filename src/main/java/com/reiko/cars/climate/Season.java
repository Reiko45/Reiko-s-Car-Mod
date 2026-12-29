package com.reiko.cars.climate;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** A quarter of the year: what it does to the temperature (in degrees C, where the year makes the most difference), and its color. */
public enum Season {
    SPRING(0.0F, 0xFF9CCC65),
    SUMMER(7.0F, 0xFFFFCA28),
    AUTUMN(-4.0F, 0xFFFF8A50),
    WINTER(-20.0F, 0xFF90CAF9);

    public final float warmer;
    public final int color;

    Season(float warmer, int color) {
        this.warmer = warmer;
        this.color = color;
    }

    public Season before() {
        return values()[(ordinal() + 3) % 4];
    }

    public Component displayName() {
        return Component.translatable("season.reikocars." + name().toLowerCase(Locale.ROOT));
    }

    /** What a server's settings can say about them: that they come and go, that it's always one of them, or that there aren't any. */
    public enum Rule {
        CHANGING, SPRING, SUMMER, AUTUMN, WINTER, OFF
    }
}
