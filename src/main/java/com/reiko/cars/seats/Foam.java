package com.reiko.cars.seats;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What's between a seat's frame and its cover. */
public enum Foam {
    /** Like sitting on a plank, but you feel everything the car does. */
    FIRM(0.0F, 1.0F, 1.15F, 1.0F, 0.05F, 0.0F, "minecraft:wool", 0x8E98A6),
    MEDIUM(0.4F, 0.9F, 1.0F, 1.0F, 0.06F, 0.004F, "minecraft:wool", 0xE9DDB4),
    SOFT(0.8F, 0.7F, 0.8F, 1.0F, 0.075F, 0.012F, "c:feathers", 0xF3E7A2),
    /** It takes your shape, and remembers it. */
    GEL(1.0F, 0.95F, 1.7F, 6.0F, 0.045F, 0.006F, "c:slime_balls", 0x86D9C6),
    /** What they used before there was foam. */
    HORSEHAIR(0.5F, 0.8F, 1.1F, 2.0F, 0.05F, 0.008F, "c:crops/wheat", 0x8A6238),
    /** Coils, with a bit of wadding over them. */
    SPRUNG(0.9F, 0.65F, 1.5F, 2.0F, 0.055F, 0.01F, "c:nuggets/iron", 0xE3D6B8);

    /** How much of the road it soaks up, 0 to 1; how well its bolsters stand up to being leaned on; what it weighs next to most; and what it's worth. */
    public final float soft;
    public final float holds;
    public final float weighs;
    public final float worth;
    /** How far a knife goes in it in a step, and how much that wanders, both out of how high what's being carved is. */
    public final float cuts;
    public final float wanders;
    public final String tag;
    public final int rgb;

    Foam(float soft, float holds, float weighs, float worth, float cuts, float wanders, String tag, int rgb) {
        this.soft = soft;
        this.holds = holds;
        this.weighs = weighs;
        this.worth = worth;
        this.cuts = cuts;
        this.wanders = wanders;
        this.tag = tag;
        this.rgb = rgb;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("seats.reikocars.foam." + id());
    }
}
