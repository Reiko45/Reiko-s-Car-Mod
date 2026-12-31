package com.reiko.cars.dashboard;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a warning lamp comes on for. */
public enum Warning {
    ENGINE, OIL, BATTERY, HEAT, FUEL, BRAKES, BELTS, DOOR, TIRES, LIGHTS, LEFT, RIGHT, SHIFT, COLD;

    /** The name of its picture: see {@link DashIcons}. */
    public String icon() {
        return "warn_" + name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("dashboard.reikocars.warning." + name().toLowerCase(Locale.ROOT));
    }

    static Warning of(int what) {
        return values()[Math.floorMod(what, values().length)];
    }
}
