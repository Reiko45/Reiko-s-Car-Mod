package com.reiko.cars.fuel;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import net.minecraft.util.Mth;

/**
 * The three little brass screws with a hole in them that say how much fuel a carburetor lets by: the {@code idle} jet at low revs, the {@code main} jet from there
 * on up, and the {@code air} jet, which lets air in with it at the top end, so that a bigger one's leaner. They're measured in hundredths of a millimeter,
 * and all three are kept in one number, in {@link com.reiko.cars.custom.Fitted#setting}.
 */
public record Jets(int idle, double main, int air) {
    public static final int LEAST_IDLE = 25;
    public static final int MOST_IDLE = 88;
    public static final double LEAST_MAIN = 70.0;
    public static final double MAIN_STEP = 2.5;
    public static final double MOST_MAIN = 227.5;
    public static final int LEAST_AIR = 120;
    public static final int AIR_STEP = 5;
    public static final int MOST_AIR = 275;
    private static final int SET = 1 << 17;
    /** How much more or less fuel it takes to be a step richer or leaner, as a computer's maps have steps. */
    public static final double STEP = 0.05;

    public Jets {
        idle = Mth.clamp(idle, LEAST_IDLE, MOST_IDLE);
        main = Mth.clamp(Math.round(main / MAIN_STEP) * MAIN_STEP, LEAST_MAIN, MOST_MAIN);
        air = Mth.clamp(Math.round(air / (float) AIR_STEP) * AIR_STEP, LEAST_AIR, MOST_AIR);
    }

    /** What throats {@code bore} millimeters wide come with: about right for any engine, and just right for none. */
    public static Jets factory(double bore) {
        return new Jets((int) Math.round(1.5 * bore), 4.0 * bore, 180);
    }

    /** What's in a set of jets with {@code setting}, behind throats that wide. */
    public static Jets of(int setting, double bore) {
        return !isSet(setting) ? factory(bore) : new Jets(LEAST_IDLE + (setting & 63), LEAST_MAIN + (setting >> 6 & 63) * MAIN_STEP, LEAST_AIR + (setting >> 12 & 31) * AIR_STEP);
    }

    /** Whether somebody's picked them out, rather than them being as they came. */
    public static boolean isSet(int setting) {
        return (setting & SET) != 0;
    }

    public int setting() {
        return SET | idle - LEAST_IDLE | (int) Math.round((main - LEAST_MAIN) / MAIN_STEP) << 6 | (air - LEAST_AIR) / AIR_STEP << 12;
    }

    /** One size up or down, or a few, for whichever that is: 0 the idle jet, 1 the main one, 2 the air one. */
    public Jets turned(int which, int by) {
        return new Jets(idle + (which == 0 ? by : 0), main + (which == 1 ? by * MAIN_STEP : 0.0), air + (which == 2 ? by * AIR_STEP : 0));
    }

    // ---- what an engine would like ----

    /**
     * What {@code engine} runs best on with throats {@code bore} millimeters wide, with so much boost at the top of its revs. No two sorts of engine want quite
     * the same, which is why there's a box of these and not just one. (Not rounded to anything there is: {@code [idle, main, air]}.)
     */
    public static double[] wanted(CustomPart engine, double bore, double boost) {
        int own = Engines.family(engine).hashCode() * 0x9E3779B9;
        double a = (own >>> 3 & 255) / 127.5 - 1.0;
        double b = (own >>> 11 & 255) / 127.5 - 1.0;
        double c = (own >>> 19 & 255) / 127.5 - 1.0;
        return new double[] {1.5 * bore * (1.0 + 0.09 * away(a)), 4.0 * bore * (1.0 + 0.07 * away(b)) * Math.sqrt(1.0 + 0.3 * boost), 180.0 * (1.0 + 0.16 * away(c))};
    }

    /** Never next to nothing: there's always something to gain by finding out. */
    private static double away(double from) {
        return Math.copySign(0.4 + 0.6 * Math.abs(from), from);
    }

    /** The nearest there are to what {@code engine} wants. */
    public static Jets best(CustomPart engine, double bore, double boost) {
        double[] wanted = wanted(engine, bore, boost);
        return new Jets((int) Math.round(wanted[0]), wanted[1], (int) Math.round(wanted[2]));
    }

    /** How many steps too rich these make it, with nothing but each of the three to go by: below 0, too lean. */
    double[] off(double[] wanted) {
        return new double[] {2.0 * Math.log(idle / wanted[0]) / STEP, 2.0 * Math.log(main / wanted[1]) / STEP, -0.5 * Math.log(air / wanted[2]) / STEP};
    }

    /** "51 / 135 / 180". */
    public String text() {
        return idle + " / " + (main == Math.rint(main) ? Integer.toString((int) main) : Double.toString(main)) + " / " + air;
    }
}
