package com.reiko.cars.wiring;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What can turn a circuit on: one of the switches on the panel, or something the car does anyway. */
public enum Source {
    SWITCH_1, SWITCH_2, SWITCH_3, SWITCH_4, SWITCH_5, SWITCH_6, SWITCH_7, SWITCH_8, SWITCH_9, SWITCH_10,
    /** The engine's running. */
    IGNITION,
    /** Its headlights are on: it's running, and it's dark. */
    HEADLIGHTS,
    BRAKE, REVERSE,
    /** The button in the middle of the steering wheel. */
    HORN_BUTTON,
    /** A door's open. */
    DOOR,
    /** For a little while after it's unlocked with its key. */
    KEY_FOB,
    /** Its alarm's going off. */
    ALARM;

    public static final Source[] ALL = values();
    /** The most switches there are on any panel. */
    public static final int SWITCHES = 10;

    public boolean isSwitch() {
        return ordinal() < SWITCHES;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** "Switch 3", "Brake Pedal". */
    public Component displayName() {
        return isSwitch() ? Component.translatable("wiring.reikocars.source.switch", ordinal() + 1) : Component.translatable("wiring.reikocars.source." + id());
    }
}
