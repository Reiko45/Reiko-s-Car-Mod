package com.reiko.cars.grips;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a rim or a knob can be wrapped in, in any color. */
public enum Covering {
    LEATHER(0.8F, 0.035F, 3.0F, "c:leathers"),
    /** With little holes all over it. */
    PERFORATED(0.88F, 0.035F, 4.0F, "c:leathers"),
    SUEDE(1.0F, 0.04F, 5.0F, "c:leathers"),
    /** Strips of it, over and under. */
    WOVEN(0.9F, 0.055F, 6.0F, "c:leathers"),
    SNAKESKIN(0.78F, 0.035F, 9.0F, "c:leathers"),
    CORD(0.92F, 0.05F, 2.0F, "c:strings"),
    RUBBER(0.95F, 0.045F, 2.0F, "c:slime_balls"),
    /** For people who don't care who's looking. */
    FUR(0.6F, 0.13F, 3.0F, "minecraft:wool");

    /** How well it's held on to, 0 to 1; how thick it is, in the model's pixels; and what it's worth. */
    final float holds;
    public final float thick;
    final float worth;
    final String tag;

    Covering(float holds, float thick, float worth, String tag) {
        this.holds = holds;
        this.thick = thick;
        this.worth = worth;
        this.tag = tag;
    }

    /** Whether it's sewn up along the inside, rather than only wound on. */
    public boolean isSewn() {
        return this != CORD && this != RUBBER;
    }

    public Component displayName() {
        return Component.translatable("grips.reikocars.covering." + name().toLowerCase(Locale.ROOT));
    }
}
