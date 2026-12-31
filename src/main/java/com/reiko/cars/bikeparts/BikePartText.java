package com.reiko.cars.bikeparts;

import java.util.Locale;

/** Numbers about tanks and handlebars, as people write them. */
public final class BikePartText {
    private BikePartText() {
    }

    /** "3 1/4": {@code number} to the nearest quarter. */
    public static String quarters(float number) {
        int all = Math.round(number * 4.0F);
        String rest = switch (all % 4) {
            case 1 -> "1/4";
            case 2 -> "1/2";
            case 3 -> "3/4";
            default -> "";
        };
        return all < 4 && !rest.isEmpty() ? rest : rest.isEmpty() ? Integer.toString(all / 4) : all / 4 + " " + rest;
    }

    /** "3.2", or "3" for a whole one. */
    public static String kilos(float number) {
        return number == Math.round(number) ? Integer.toString(Math.round(number)) : String.format(Locale.ROOT, "%.1f", number);
    }

    /** How comfortable a saddle is, as the end of a language key. */
    public static String comfort(SaddleDesign saddle) {
        float is = saddle.comfort();
        return is > 0.8F ? "armchair" : is > 0.62F ? "soft" : is > 0.42F ? "fine" : is > 0.25F ? "firm" : "plank";
    }

    /** "+4%". */
    public static String percent(float share) {
        int all = Math.round(share * 100.0F);
        return (all > 0 ? "+" : "") + all + "%";
    }
}
