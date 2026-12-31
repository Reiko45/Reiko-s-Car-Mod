package com.reiko.cars.seats;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a seat's frame is put together out of. Whoever makes one picks how it's painted, if it's the sort that is. */
public enum Tube {
    /** Mild steel, painted any color there is. */
    STEEL(1.0F, 2.0F, "c:ingots/iron", 0x3B3E45),
    CHROME(1.02F, 5.0F, "c:ingots/iron", 0xD6DCE4),
    ALUMINUM(0.5F, 5.0F, "c:ingots/iron", 0xB9BFC7),
    COPPER(1.1F, 5.0F, "c:ingots/copper", 0xC9774A),
    BRASS(1.1F, 12.0F, "c:ingots/gold", 0xD2A548),
    CARBON(0.3F, 14.0F, "minecraft:coals", 0x2A2C31),
    OAK(0.62F, 1.0F, "minecraft:oak_logs", 0xB58D57),
    WALNUT(0.62F, 3.0F, "minecraft:dark_oak_logs", 0x6B4427),
    /** Bent, and tied. */
    BAMBOO(0.4F, 1.5F, "minecraft:bamboo_blocks", 0xCDB064);

    /** What it weighs next to steel; what enough for a seat's worth, in dollars; the items it's made of; and its own color. */
    final float weighs;
    final float worth;
    final String tag;
    public final int rgb;

    Tube(float weighs, float worth, String tag, int rgb) {
        this.weighs = weighs;
        this.worth = worth;
        this.tag = tag;
        this.rgb = rgb;
    }

    /** Whether it's painted. */
    public boolean isPainted() {
        return this == STEEL;
    }

    /** Whether it's joined with a torch: the rest is glued, or tied. */
    public boolean isMetal() {
        return ordinal() <= BRASS.ordinal();
    }

    public boolean isWood() {
        return this == OAK || this == WALNUT;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("seats.reikocars.tube." + id());
    }
}
