package com.reiko.cars.headers;

import org.jetbrains.annotations.Nullable;

/**
 * How many pipes a set of headers has, and where they bolt on: that goes by how an engine's cylinders are laid out. Headers for one straight six go on
 * another, but not on a V8.
 *
 * <p>(Nothing of the game's in here, nor in {@link Flank}, {@link HeaderPlan}, {@link HeaderRoute}, {@link HeaderFit} and {@link HeaderFlow}, so it can all be tried out by itself.)
 */
public enum HeaderLayout {
    I3("i3", 3, 1), I4("i4", 4, 1), I6("i6", 6, 1), FLAT4("flat4", 2, 2), V6("v6", 3, 2), V8("v8", 4, 2), V12("v12", 6, 2), ROTARY("rotary", 2, 1);

    /** The engine they're drawn up on. */
    public final String family;
    /** How many pipes there are on each side of it, and how many sides have any. */
    public final int pipes;
    public final int banks;

    HeaderLayout(String family, int pipes, int banks) {
        this.family = family;
        this.pipes = pipes;
        this.banks = banks;
    }

    /** What headers for engines like {@code family} are like, or null if there aren't any for those. */
    @Nullable
    public static HeaderLayout of(String family) {
        return switch (family) {
            case "i3", "diesel_i3" -> I3;
            case "i4", "diesel_i4" -> I4;
            case "i6", "diesel_i6", "big_six" -> I6;
            case "flat4" -> FLAT4;
            case "v6", "diesel_v6", "flathead" -> V6; // (the middle two cylinders of a flathead's side have one port between them)
            case "v8", "diesel_v8", "big_v8", "long_v8", "screamer" -> V8;
            case "v12", "diesel_v12" -> V12;
            case "rotary" -> ROTARY;
            default -> null;
        };
    }

    /** Whether there are pipes enough to join them up two (or three) at a time before they all become one. */
    public boolean canPair() {
        return pipes >= 4;
    }

    /** How many bends there are to make by hand in a set: there's a good deal more than that in the pipes, but nobody'd sit through it all. */
    public int bends() {
        return Math.max(3, pipes);
    }
}
