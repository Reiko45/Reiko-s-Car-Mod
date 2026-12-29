package com.reiko.cars.interior;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** The pattern the middles of seats and door panels are sewn in. (In the same order as STITCHES in tools/models/covers.py.) */
public enum Stitch {
    PLAIN, PLEATS, RIBS, DIAMONDS, BUTTONS, BISCUITS, HEXES,
    /** Two stripes of the main color down the middle. */
    STRIPES;

    public static final List<Stitch> ALL = List.of(values());

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** "Diamonds". */
    public Component displayName() {
        return Component.translatable("stitch.reikocars." + id());
    }

    /** "Diamond-Stitched Suede". */
    public Component of(Fabric fabric) {
        return this == PLAIN ? fabric.displayName() : Component.translatable("stitch.reikocars." + id() + ".of", fabric.displayName());
    }

    public static Stitch byId(String id) {
        for (Stitch stitch : ALL) {
            if (stitch.id().equals(id)) {
                return stitch;
            }
        }
        throw new IllegalArgumentException("No stitch called " + id);
    }
}
