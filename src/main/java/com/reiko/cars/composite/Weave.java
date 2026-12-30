package com.reiko.cars.composite;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** How a cloth's woven, or that it isn't. */
public enum Weave {
    /** Over one and under one: a little checkerboard. */
    PLAIN(1.0F, 1.0F, 1.0F),
    /** Over two and under two, a step along each time: the slanting lines everybody knows. */
    TWILL(1.0F, 1.0F, 1.1F),
    /** Threads spread out flat, as wide as a finger: big squares, and hardly any weight. It shuts the air in, though. */
    SPREAD(0.88F, 1.12F, 1.6F),
    /** Three ways at once, so it looks like stacked cubes. */
    HONEYCOMB(1.04F, 1.06F, 1.35F),
    /** Chopped up and pressed every which way: like marble, or for glass, plain matting. Easy to soak, but it drinks resin. */
    CHOPPED(1.18F, 0.8F, 0.6F);

    final float mass;
    final float strength;
    /** How much air is caught under it when it's laid. */
    public final float air;

    Weave(float mass, float strength, float air) {
        this.mass = mass;
        this.strength = strength;
        this.air = air;
    }

    public Component displayName() {
        return Component.translatable("composite.reikocars.weave." + name().toLowerCase(Locale.ROOT));
    }
}
