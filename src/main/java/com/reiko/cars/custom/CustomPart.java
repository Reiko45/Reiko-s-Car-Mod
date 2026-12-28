package com.reiko.cars.custom;

import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;

/**
 * One part of a custom car: which kind it is, what it weighs in kilograms, what it's worth new in dollars (to each grade), and its
 * numbers, each by name. What the names mean is in {@code tools/custom/partslist.py}, which the game's list of parts is made from.
 */
public record CustomPart(int index, String id, PartKind kind, float mass, List<Float> values, Map<String, Float> stats) {
    /** What one made to {@code grade} is worth new, in dollars. */
    public float value(Grade grade) {
        return values.get(grade.ordinal());
    }

    /** Its number called {@code name}, or 0 if it hasn't one. */
    public float stat(String name) {
        return stat(name, 0.0F);
    }

    public float stat(String name, float otherwise) {
        return stats.getOrDefault(name, otherwise);
    }

    /** "V8 Engine". */
    public Component displayName() {
        return Component.translatable("item.reikocars." + id);
    }

    /** "The one with the rumble." */
    public Component about() {
        return Component.translatable("item.reikocars." + id + ".about");
    }

    public boolean is(String other) {
        return id.equals(other);
    }

    /** A battery pack, which goes where the fuel tank would. */
    public boolean isPack() {
        return id.startsWith("pack_");
    }

    /** A roof that leaves the car open over the seats: what's drawn only under a roof goes. */
    public boolean isOpenRoof() {
        return is("roof_open") || is("roof_targa");
    }

    /** A windshield that's too low to hold a closed roof up. */
    public boolean isLowWindshield() {
        return is("windshield_low") || is("windshield_aero");
    }

    @Override
    public boolean equals(Object other) {
        return this == other;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id;
    }
}
