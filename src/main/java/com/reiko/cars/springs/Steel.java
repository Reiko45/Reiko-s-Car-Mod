package com.reiko.cars.springs;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a spring's wound out of. */
public enum Steel {
    /** Drawn hard, and cheap. It'll do for most things. */
    CARBON(79.3F, 7.85F, 940.0F, 0x6E727A, 1.0F),
    /** Shrugs off knocks. */
    VANADIUM(77.2F, 7.83F, 1080.0F, 0x7C8088, 4.0F),
    /** What race cars are on: it takes more than any other steel does, and never sags. */
    SILICON(77.2F, 7.83F, 1260.0F, 0x8B8F98, 8.0F),
    /** Shines, and doesn't rust. */
    STAINLESS(71.0F, 7.9F, 900.0F, 0xC8CCD3, 6.0F),
    /** Half the weight, and half as stiff: it wants thicker wire. */
    TITANIUM(41.0F, 4.6F, 860.0F, 0xA9A296, 30.0F);

    /** How hard it is to twist, in gigapascals; what a cubic centimeter weighs, in grams; and how much it stands before it's bent for good, in megapascals. */
    final float twists;
    final float dense;
    public final float stands;
    /** What it looks like, bare; and what enough of it's worth, in dollars. */
    public final int rgb;
    final float worth;

    Steel(float twists, float dense, float stands, int rgb, float worth) {
        this.twists = twists;
        this.dense = dense;
        this.stands = stands;
        this.rgb = rgb;
        this.worth = worth;
    }

    public Component displayName() {
        return Component.translatable("springs.reikocars.steel." + name().toLowerCase(Locale.ROOT));
    }
}
