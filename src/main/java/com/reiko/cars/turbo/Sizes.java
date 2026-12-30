package com.reiko.cars.turbo;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How big things are made on a Turbo Bench: a turbo's wheels, charge pipes and intercoolers. It's kept in a part's {@link Fitted#setting}, in steps from the
 * smallest; one that's never been on a bench has a 0 there, and is as big as it came. A wheel's has how well it's balanced in it as well.
 */
public enum Sizes {
    /** Across the end the air or the exhaust goes in or out of, in millimeters. */
    WHEEL(30.0, 3.0, 31),
    /** Across the inside of a pipe, in inches. */
    PIPE(1.75, 0.25, 10),
    /** From the front of an intercooler to the back, in inches. */
    CORE(2.0, 0.5, 8);

    /** How well a wheel's balanced: as it came, no better than it was cut, well, or as well as anybody could. */
    public enum Balanced {
        FACTORY(0.90, 1.0), ROUGH(0.80, 1.12), GOOD(0.96, 0.98), DEAD(1.03, 0.94);

        /** How fast it can go, and how hard it is to turn, against one that's perfect on paper. */
        public final double limit;
        public final double rubs;

        Balanced(double limit, double rubs) {
            this.limit = limit;
            this.rubs = rubs;
        }

        public Component displayName() {
            return Component.translatable("turbo.reikocars.balanced." + name().toLowerCase(Locale.ROOT));
        }
    }

    private static final int STEPS = 31;
    private static final int BALANCE = 5;

    public final double least;
    public final double step;
    /** How many sizes there are. */
    public final int count;

    Sizes(double least, double step, int count) {
        this.least = least;
        this.step = step;
        this.count = count;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What {@code part} is measured by, or null if it only comes the one way. */
    @Nullable
    public static Sizes of(@Nullable CustomPart part) {
        return part == null ? null : switch (part.kind()) {
            case TURBINE_WHEEL, COMPRESSOR_WHEEL -> WHEEL;
            case CHARGE_PIPES -> PIPE;
            case INTERCOOLER -> CORE;
            default -> null;
        };
    }

    public static boolean isWheel(@Nullable CustomPart part) {
        return of(part) == WHEEL;
    }

    /** How big number {@code step} is, from 1. */
    public double at(int step) {
        return least + (Mth.clamp(step, 1, count) - 1) * this.step;
    }

    /** The number of the size nearest to {@code big}. */
    public int nearest(double big) {
        return Mth.clamp((int) Math.round((big - least) / step) + 1, 1, count);
    }

    /** Which size a part's {@code setting} has it made to, or 0 for as it came. */
    public static int step(int setting) {
        return setting & STEPS;
    }

    public static Balanced balanced(int setting) {
        return Balanced.values()[setting >> BALANCE & 3];
    }

    /** What to keep in a part made to size number {@code step}, and balanced that well if it's a wheel. */
    public static int setting(int step, Balanced balanced) {
        return Mth.clamp(step, 0, STEPS) | balanced.ordinal() << BALANCE;
    }

    /** Whether somebody's made it to a size, rather than it being as it came. */
    public static boolean isMade(Fitted fitted) {
        return of(fitted.part()) != null && step(fitted.setting()) > 0;
    }

    /** How wide a wheel is, in millimeters: one that's as it came is right in the middle of what {@code core} takes. */
    public static double wheel(@Nullable CustomPart core, @Nullable Fitted wheel) {
        int step = wheel == null ? 0 : step(wheel.setting());
        return step > 0 ? WHEEL.at(step) : core == null ? 54.0 : core.stat("blank", 54.0F);
    }

    /** Whether a wheel that size goes in {@code core}. */
    public static boolean fits(CustomPart core, Fitted wheel) {
        double mm = wheel(core, wheel);
        return mm >= core.stat("small") && mm <= core.stat("large");
    }

    /** How wide pipes are, in inches. */
    public static double pipe(Fitted pipes) {
        int step = step(pipes.setting());
        return step > 0 ? PIPE.at(step) : 2.5;
    }

    /** How thick an intercooler is, in inches. */
    public static double core(Fitted intercooler) {
        int step = step(intercooler.setting());
        return step > 0 ? CORE.at(step) : 3.0;
    }

    /** How big {@code fitted} is, by whatever it's measured by; 0 for a wheel that's as it came and could be any size, or for what isn't measured. */
    public static double big(Fitted fitted) {
        Sizes sizes = of(fitted.part());
        return sizes == null ? 0.0 : sizes == PIPE ? pipe(fitted) : sizes == CORE ? core(fitted) : step(fitted.setting()) > 0 ? WHEEL.at(step(fitted.setting())) : 0.0;
    }
}
