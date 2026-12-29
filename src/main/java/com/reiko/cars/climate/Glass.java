package com.reiko.cars.climate;

import net.minecraft.util.Mth;

/**
 * What's on a car's windows, and what its driver's doing about it, packed in one number for the clients.
 *
 * @param fog how fogged up they are on the inside, 0 to 1
 * @param frost how frosted over, on the outside
 * @param mess how muddy the part of the windshield the wipers reach is, and {@code rest} the rest of it
 * @param fluid what's left for the washers, 0 to 1
 * @param washing whether they're squirting
 */
public record Glass(float fog, float frost, float mess, float rest, float fluid, boolean washing, WiperSetting wipers, Climate climate) {
    public static final Glass CLEAR = new Glass(0.0F, 0.0F, 0.0F, 0.0F, 1.0F, false, WiperSetting.AUTO, Climate.OFF);
    private static final int STEPS = 31;

    /** What the wipers are set to. */
    public enum WiperSetting {
        AUTO, OFF, SLOW, FAST;

        public WiperSetting next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    /** What the heater and the air conditioning are set to. */
    public enum Climate {
        OFF, WARM, COOL, AUTO
    }

    private static int steps(float share) {
        // (A little of anything is some of it.)
        return share <= 0.0F ? 0 : Mth.clamp(Math.round(share * STEPS), 1, STEPS);
    }

    private static float share(int packed, int shift) {
        return (packed >> shift & STEPS) / (float) STEPS;
    }

    public int pack() {
        return steps(fog) | steps(frost) << 5 | steps(mess) << 10 | steps(rest) << 15 | Mth.ceil(Mth.clamp(fluid, 0.0F, 1.0F) * 15.0F) << 20 | (washing ? 1 : 0) << 24
                | wipers.ordinal() << 25 | climate.ordinal() << 27;
    }

    public static Glass unpack(int packed) {
        return new Glass(share(packed, 0), share(packed, 5), share(packed, 10), share(packed, 15), (packed >> 20 & 15) / 15.0F, (packed >> 24 & 1) != 0,
                WiperSetting.values()[packed >> 25 & 3], Climate.values()[packed >> 27 & 3]);
    }

    /** How little can be seen through it, 0 to 1. */
    public float hides() {
        return Math.max(Math.max(fog, frost), mess * 0.8F);
    }
}
