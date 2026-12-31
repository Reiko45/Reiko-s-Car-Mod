package com.reiko.cars.headers;

import java.util.Locale;

/** Lengths, the way people who bend pipes for a living say them. */
public final class HeaderText {
    private static final String[] EIGHTHS = {"", "1/8", "1/4", "3/8", "1/2", "5/8", "3/4", "7/8"};

    private HeaderText() {
    }

    /** How wide the pipes are: "1 5/8". */
    public static String tube(HeaderPlan plan) {
        int all = Math.round(plan.inches() * 8.0F);
        return all % 8 == 0 ? Integer.toString(all / 8) : all / 8 + " " + EIGHTHS[all % 8];
    }

    /** "30.5", or "30" when that's all there is to it. */
    public static String inches(double inches) {
        String out = String.format(Locale.ROOT, "%.1f", inches);
        return out.endsWith(".0") ? out.substring(0, out.length() - 2) : out;
    }

    /** "6,200". */
    public static String revs(double rpm) {
        return String.format(Locale.ROOT, "%,d", Math.round(rpm / 50.0) * 50);
    }
}
