package com.reiko.cars.dashboard;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a gauge can say about the car: how it's written on one, and what's at each end of it. */
public enum Reading {
    SPEED("", "", ""), RPM("RPM", "", ""), FUEL("FUEL", "E", "F"), TEMP("TEMP", "C", "H"), OIL("OIL", "L", "H"), VOLTS("VOLTS", "10", "16"), BOOST("BOOST", "0", "MAX"), NITROUS("NITRO", "E", "F"),
    BRAKES("BRAKES", "C", "H"), OUTSIDE("OUTSIDE", "-20", "50"), CLOCK("", "", ""), COMPASS("", "", ""),
    /** Only in figures. */
    GEAR("GEAR", "", ""), ODOMETER("MILES", "", "");

    /** What's written on it, and at its low end and its high end. */
    public final String label;
    public final String low;
    public final String high;

    Reading(String label, String low, String high) {
        this.label = label;
        this.low = low;
        this.high = high;
    }

    public Component displayName() {
        return Component.translatable("dashboard.reikocars.reading." + name().toLowerCase(Locale.ROOT));
    }

    /** Whether something of {@code kind} can show it: a bar can't tell the time, and a needle can't say which gear it's in. */
    public boolean goesOn(Thing.Kind kind) {
        return switch (kind) {
            case DIAL -> this != GEAR && this != ODOMETER;
            case HALF, BAR -> ordinal() < CLOCK.ordinal();
            default -> true;
        };
    }

    /** Whether there's a needle that goes round and round, instead of from one end to the other. */
    public boolean isRound() {
        return this == CLOCK || this == COMPASS;
    }

    /** Whether it has numbers round it that go by the car it's in. */
    public boolean isNumbered() {
        return this == SPEED || this == RPM;
    }

    static Reading of(int what) {
        return values()[Math.floorMod(what, values().length)];
    }
}
