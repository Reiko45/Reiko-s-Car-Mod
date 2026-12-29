package com.reiko.cars.tune;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * One of the wires between an engine and the computer that runs it. Some it can't do without: the engine won't turn over with those off, or on
 * the wrong pin. With one of the rest wrong it runs, but not as it should ({@link Managed}).
 */
public enum Lead {
    POWER(true), GROUND(true),
    /** How fast the crank's turning, and where it is: without that there's no saying when to do anything. */
    CRANK(true),
    /** Which half of its cycle it's in. */
    CAM(false),
    INJECTORS(true), COILS(true),
    /** How much air there is in the intake, which is how it knows about boost. */
    AIR(false),
    OXYGEN(false), COOLANT(false), THROTTLE(false);

    public static final List<Lead> ALL = List.of(values());

    /** Whether it won't start without it. */
    public final boolean needed;

    Lead(boolean needed) {
        this.needed = needed;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("lead.reikocars." + id());
    }

    /** What happens with it off. */
    public Component without() {
        return Component.translatable("lead.reikocars." + id() + ".without");
    }
}
