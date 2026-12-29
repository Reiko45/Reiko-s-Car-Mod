package com.reiko.cars.service;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a car's computer writes down when something isn't as it should be, for a scan tool to read. It says what it notices, not what to change: most have more than one cause. */
public enum Code {
    /** (One for each cylinder: P0301, P0302 and so on.) */
    MISFIRE("P0300"),
    LEAN("P0171"),
    RICH("P0172"),
    HOT("P0217"),
    CHARGING("P0562"),
    OIL_PRESSURE("P0524"),
    GLOW_PLUGS("P0380"),
    BRAKES("C1201");

    public static final Code[] ALL = values();
    public final String number;

    Code(String number) {
        this.number = number;
    }

    public int bit() {
        return 1 << ordinal();
    }

    /** What it's called for cylinder {@code cylinder}, from 0. */
    public static String misfire(int cylinder) {
        return cylinder < 9 ? "P030" + (cylinder + 1) : "P03" + (cylinder + 1);
    }

    private String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What it says, and what it could be. */
    public Component says(Object... with) {
        return Component.translatable("service.reikocars.code." + id(), with);
    }

    public Component couldBe() {
        return Component.translatable("service.reikocars.code." + id() + ".could_be");
    }
}
