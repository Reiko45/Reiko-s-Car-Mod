package com.reiko.cars.casting;

/**
 * How an engine that's been cast to somebody's own size differs from the one of its sort that's drawn: everything on it is that much wider ({@code x}), taller
 * ({@code y}, only above {@code axis}, where the crank is, so that it still stands where it did) and longer ({@code z}). Everything on one engine is stretched alike,
 * and so it all still meets.
 */
public record Stretch(float x, float y, float z, float axis) {
    public static final Stretch NONE = new Stretch(1.0F, 1.0F, 1.0F, 0.0F);
    /** What's between a model's name and this, in the name of one that's stretched. */
    public static final char MARK = '~';

    public Stretch {
        x = round(x);
        y = round(y);
        z = round(z);
    }

    private static float round(float value) {
        return Math.round(value * 500.0F) / 500.0F;
    }

    public boolean isNone() {
        return x == 1.0F && y == 1.0F && z == 1.0F;
    }

    /** Where what was {@code at} high is now. */
    public float up(float at) {
        return at <= axis ? at : axis + (at - axis) * y;
    }

    /** {@code model}'s name, stretched by this. */
    public String of(String model) {
        return isNone() ? model : model + MARK + Math.round(x * 1000.0F) + "," + Math.round(y * 1000.0F) + "," + Math.round(z * 1000.0F) + "," + Math.round(axis * 1000.0F);
    }

    /** What {@code model} is stretched by. */
    public static Stretch in(String model) {
        int mark = model.indexOf(MARK);
        if (mark < 0) {
            return NONE;
        }
        String[] n = model.substring(mark + 1).split(",");
        return new Stretch(Integer.parseInt(n[0]) / 1000.0F, Integer.parseInt(n[1]) / 1000.0F, Integer.parseInt(n[2]) / 1000.0F, Integer.parseInt(n[3]) / 1000.0F);
    }

    /** {@code model}'s name without it. */
    public static String plain(String model) {
        int mark = model.indexOf(MARK);
        return mark < 0 ? model : model.substring(0, mark);
    }
}
