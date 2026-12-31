package com.reiko.cars.mufflers;

import java.util.Locale;

/** Sizes and the like, the way people who build mufflers say them. */
public final class MufflerText {
    private static final String[] QUARTERS = {"", "1/4", "1/2", "3/4"};

    private MufflerText() {
    }

    /** "2 1/4". */
    public static String inches(double inches) {
        int all = (int) Math.round(inches * 4.0);
        return all % 4 == 0 ? Integer.toString(all / 4) : all < 4 ? QUARTERS[all] : all / 4 + " " + QUARTERS[all % 4];
    }

    /** "10 x 4". */
    public static String across(MufflerDesign design) {
        return design.shell() == MufflerDesign.Shell.ROUND ? inches(design.tall()) : inches(design.wide()) + " x " + inches(design.tall());
    }

    /** "6,200". */
    public static String revs(double rpm) {
        return String.format(Locale.ROOT, "%,d", Math.round(rpm / 50.0) * 50);
    }

    /** "1.2", or "12". */
    public static String tenths(double n) {
        String out = String.format(Locale.ROOT, "%.1f", n);
        return out.endsWith(".0") ? out.substring(0, out.length() - 2) : out;
    }

    /** "+2.4%". */
    public static String percent(double share) {
        return String.format(Locale.ROOT, "%+.1f%%", share * 100.0);
    }
}
