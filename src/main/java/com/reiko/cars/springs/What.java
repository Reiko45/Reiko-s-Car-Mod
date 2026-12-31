package com.reiko.cars.springs;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** What there is to make at a Spring Bench. */
public enum What {
    /** A pair of coil springs, for one end of a car; and the pair of shocks that goes in them. */
    SPRINGS("springs_handmade", 's'), SHOCKS("shocks_handmade", 'd'),
    /** A motorcycle's fork, and what goes between its swingarm and its frame: a spring with a shock in the middle of it, or two of them. */
    FORK("fork_handmade", 'f'), COILOVER("bikeshocks_handmade", 'c');

    /** The part it's for. */
    public final String part;
    /** Which it is, in a {@link Pick}'s list and in a {@link SpringDesign#code}. */
    final char letter;

    What(String part, char letter) {
        this.part = part;
        this.letter = letter;
    }

    @Nullable
    public static What of(String part) {
        for (What what : values()) {
            if (what.part.equals(part)) {
                return what;
            }
        }
        return null;
    }

    @Nullable
    static What of(char letter) {
        for (What what : values()) {
            if (what.letter == letter) {
                return what;
            }
        }
        return null;
    }

    /** Whether it's only a spring, with no oil in it. */
    public boolean isDry() {
        return this == SPRINGS;
    }

    public boolean isForBikes() {
        return this == FORK || this == COILOVER;
    }

    /** What its {@link SpringDesign#code} starts with, and what one to share does. */
    public String code() {
        return isDry() ? SpringDesign.COIL : SpringDesign.OIL;
    }

    public String mark() {
        return isDry() ? SpringDesign.COIL_MARK : SpringDesign.OIL_MARK;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("springs.reikocars.what." + key());
    }
}
