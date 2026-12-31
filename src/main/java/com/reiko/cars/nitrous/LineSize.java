package com.reiko.cars.nitrous;

import net.minecraft.util.Mth;

/** The sizes nitrous line comes in, or can be made to on a Nitrous Bench. They go by a dash and a number, which is how many sixteenths of an inch wide they are. */
public final class LineSize {
    private static final int[] DASH = {4, 3, 4, 6, 8, 10};
    /** Horsepower's worth of nitrous that gets down one, for every square sixteenth. */
    private static final double LETS = 21.0;
    /** How long an ordinary one takes to fill with liquid, in ticks, for every square sixteenth: from one end of an ordinary car to the other. */
    private static final double FILLS = 0.55;

    private LineSize() {
    }

    /** How many there are to pick from. (What it came as is one of them.) */
    public static int count() {
        return DASH.length - 1;
    }

    public static int dash(int setting) {
        return DASH[Mth.clamp(setting, 0, DASH.length - 1)];
    }

    public static double lets(int setting) {
        return LETS * dash(setting) * dash(setting);
    }

    /** The ticks it takes one to fill, for what it's made of, along {@code pixels} of car. */
    public static double fills(int setting, double slow, double pixels) {
        return 4.0 + FILLS * dash(setting) * dash(setting) * slow * pixels / 45.0;
    }

    public static String text(int setting) {
        return "-" + dash(setting);
    }

    /** The smallest there is that lets {@code horsepower} by, or the biggest if none does. */
    public static int forPower(double horsepower) {
        for (int i = 1; i < DASH.length; i++) {
            if (lets(i) >= horsepower) {
                return i;
            }
        }
        return DASH.length - 1;
    }
}
