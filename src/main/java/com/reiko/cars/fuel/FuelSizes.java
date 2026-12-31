package com.reiko.cars.fuel;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How big things are made on a Fuel Bench: carburetors' throats, throttle plates, pumps' rotors, fuel lines and injectors, and how hard a regulator pushes. It's
 * kept in a part's {@link Fitted#setting}, as the number of its size; one that's never been on a bench has a 0 there, and is as it came. A set of injectors has how
 * well they're matched in it as well. ({@link Jets} and {@link TankShape} keep three sizes each in theirs.)
 */
public enum FuelSizes {
    /** Across the narrowest bit of each throat, in millimeters. */
    BORE(18.0, 1.0, 41),
    /** Across a throttle's plate, in millimeters. */
    PLATE(36.0, 2.0, 38),
    /** Across a pump's rotor, in millimeters. */
    ROTOR(16.0, 1.0, 33),
    /** Across the inside of a line, in inches. */
    LINE(0.25, 0.3125, 0.375, 0.5, 0.625, 0.75),
    /** What a regulator holds it at, in bar. */
    PRESSURE(2.0, 0.25, 17),
    /** What an injector lets by in a minute if it's never shut, in cubic centimeters, at three bar. */
    INJECTOR(120, 150, 190, 240, 300, 370, 440, 550, 650, 750, 850, 1000, 1200, 1350, 1600, 2000);

    /** How well a set of injectors is matched, one to another: as they came, all over the place, well, or as well as anybody could. */
    public enum Matched {
        FACTORY(1.0, 0.0), ROUGH(0.97, 0.12), GOOD(1.0, 0.0), DEAD(1.012, 0.0);

        /** What the engine makes for it, against what it should; and how lumpy it idles. */
        public final double makes;
        public final double lope;

        Matched(double makes, double lope) {
            this.makes = makes;
            this.lope = lope;
        }

        public Component displayName() {
            return Component.translatable("fuel.reikocars.matched." + name().toLowerCase(Locale.ROOT));
        }
    }

    private static final int STEPS = 31;
    private static final int MATCH = 5;
    /** The names of the sizes lines come in, in inches. */
    private static final String[] INCHES = {"1/4", "5/16", "3/8", "1/2", "5/8", "3/4"};

    private final double[] sizes;

    FuelSizes(double least, double step, int count) {
        this.sizes = new double[count];
        for (int i = 0; i < count; i++) {
            sizes[i] = least + i * step;
        }
    }

    FuelSizes(double... sizes) {
        this.sizes = sizes;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What {@code part} is measured by, or null if it only comes the one way, or there's more to it than one size. */
    @Nullable
    public static FuelSizes of(@Nullable CustomPart part) {
        return part == null ? null : switch (part.kind()) {
            case THROATS -> BORE;
            case THROTTLE -> PLATE;
            case PUMP_ROTOR -> ROTOR;
            case FUEL_LINES -> LINE;
            case REGULATOR -> part.stat("up") > 0.0F ? PRESSURE : null;
            case INJECTORS -> INJECTOR;
            default -> null;
        };
    }

    /** How many sizes there are. */
    public int count() {
        return sizes.length;
    }

    /** How big number {@code step} is, from 1. */
    public double at(int step) {
        return sizes[Mth.clamp(step, 1, sizes.length) - 1];
    }

    /** The number of the size nearest to {@code big}. */
    public int nearest(double big) {
        int best = 1;
        for (int i = 1; i <= sizes.length; i++) {
            best = Math.abs(at(i) - big) < Math.abs(at(best) - big) ? i : best;
        }
        return best;
    }

    /** How big it is in one that's as it came, and not in anything yet that says otherwise. */
    public double factory() {
        return switch (this) {
            case BORE -> 34.0;
            case PLATE -> 64.0;
            case ROTOR -> 28.0;
            case LINE -> 0.375;
            case PRESSURE -> 3.0;
            case INJECTOR -> 240.0;
        };
    }

    /** Which size {@code fitted} is made to, or 0 for as it came. */
    public static int step(@Nullable Fitted fitted) {
        FuelSizes sizes = fitted == null ? null : of(fitted.part());
        return sizes == null ? 0 : sizes == INJECTOR ? fitted.setting() & STEPS : fitted.setting();
    }

    public static Matched matched(@Nullable Fitted injectors) {
        return injectors == null || injectors.part().kind() != PartKind.INJECTORS ? Matched.FACTORY : Matched.values()[injectors.setting() >> MATCH & 3];
    }

    /** What to keep in a set of injectors of size number {@code step}, matched that well. */
    public static int setting(int step, Matched matched) {
        return Mth.clamp(step, 0, INJECTOR.sizes.length) | matched.ordinal() << MATCH;
    }

    /** {@code fitted} made as near to {@code big} as it comes; or as it was, if it isn't measured. */
    public static Fitted sized(Fitted fitted, double big) {
        FuelSizes sizes = of(fitted.part());
        return sizes == null ? fitted : fitted.withSetting(sizes == INJECTOR ? setting(sizes.nearest(big), matched(fitted)) : sizes.nearest(big));
    }

    /** How big {@code fitted} is, by whatever it's measured by: in {@code body}, if it's in one, one that's as it came is right in the middle of what fits. */
    public static double big(@Nullable CustomPart body, @Nullable Fitted fitted) {
        FuelSizes sizes = fitted == null ? null : of(fitted.part());
        if (sizes == null) {
            return fitted != null && fitted.part().kind() == PartKind.REGULATOR ? PRESSURE.factory() : 0.0;
        }
        int step = step(fitted);
        return step > 0 ? sizes.at(step) : isBore(fitted.part()) && body != null ? body.stat("blank", (float) sizes.factory()) : sizes.factory();
    }

    /** Whether it's something round that has to suit the hole there is for it. */
    static boolean isBore(CustomPart part) {
        return part.kind() == PartKind.THROATS || part.kind() == PartKind.THROTTLE || part.kind() == PartKind.PUMP_ROTOR;
    }

    /** Whether one that size goes in {@code body}. */
    public static boolean fits(CustomPart body, Fitted fitted) {
        if (!isBore(fitted.part())) {
            return true;
        }
        double mm = big(body, fitted);
        return mm >= body.stat("small") && mm <= body.stat("large");
    }

    /** "44 mm", "3/8 inch", "3.25 bar", "440 cc". */
    public Component text(double big) {
        return Component.translatable("fuel.reikocars.size." + id(), this == LINE ? INCHES[nearest(big) - 1] : this == PRESSURE ? String.format(Locale.ROOT, "%.2f", big) : Integer.toString((int) Math.round(big)));
    }
}
