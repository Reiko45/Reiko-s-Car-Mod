package com.reiko.cars.axles;

import net.minecraft.network.chat.Component;

/** What the wheels of a car that can turn all of them do when its driver turns the steering wheel. */
public enum SteerMode {
    /** The back ones a little, as they see fit: against the front ones at a crawl, and with them at speed. */
    ROAD,
    /** The back ones against the front ones, as far as they go: it comes round in half the room. */
    CIRCLE,
    /** All the same way: it goes off at an angle, still facing where it was. */
    CRAB,
    /** All of them straight out to the side, to go into a space that's no longer than it is. Only standing still. */
    SIDEWAYS,
    /** All of them round in a ring, to turn where it stands. Only standing still. */
    SPIN;

    private static final SteerMode[] ALL = values();
    /** The fastest it crabs, in blocks a tick (32 km/h); goes sideways (9); and turns where it stands, in degrees a tick. */
    public static final double CRABS = 0.45;
    public static final double SIDLES = 0.125;
    public static final double SPINS = 3.6;
    /** Above this, in blocks a tick, turning in a circle's no different from turning on the road. */
    public static final double CIRCLES = 0.5;
    /** Slower than this it's as good as standing still. */
    public static final double STILL = 0.06;

    public static SteerMode of(int n) {
        return ALL[n < 0 || n >= ALL.length ? 0 : n];
    }

    /** Whether it goes nowhere the ordinary way in it: neither pedal does anything, only the steering. */
    public boolean isOnTheSpot() {
        return this == SIDEWAYS || this == SPIN;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("axles.reikocars.mode." + id());
    }
}
