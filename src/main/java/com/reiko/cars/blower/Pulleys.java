package com.reiko.cars.blower;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How big the pulleys are that a supercharger's belt goes round, in inches across: kept in a part's {@link Fitted#setting}, in steps from the smallest, with a 0 there
 * for one that's as it came. A big one on the crankshaft and a little one on the blower turn it faster than the engine, and the faster it's turned, the more it blows.
 */
public enum Pulleys {
    CRANK(5.0, 41, 6.0), BLOWER(2.0, 61, 5.0);

    public static final double STEP = 0.1;

    public final double least;
    /** How many sizes there are. */
    public final int count;
    /** How big one is as it came. */
    public final double stock;

    Pulleys(double least, int count, double stock) {
        this.least = least;
        this.count = count;
        this.stock = stock;
    }

    /** Which sort {@code part} is, or null if it isn't one. */
    @Nullable
    public static Pulleys of(@Nullable CustomPart part) {
        return part == null ? null : part.kind() == PartKind.CRANK_PULLEY ? CRANK : part.kind() == PartKind.BLOWER_PULLEY ? BLOWER : null;
    }

    /** How wide number {@code step} is, from 1; or what they come as, for 0. */
    public double at(int step) {
        return step <= 0 ? stock : Math.round((least + (Mth.clamp(step, 1, count) - 1) * STEP) * 10.0) / 10.0;
    }

    /** The number of the size nearest to {@code inches}. */
    public int nearest(double inches) {
        return Mth.clamp((int) Math.round((inches - least) / STEP) + 1, 1, count);
    }

    /** How wide {@code pulley} is. */
    public static double across(@Nullable Fitted pulley) {
        Pulleys sort = pulley == null ? null : of(pulley.part());
        return sort == null ? 0.0 : sort.at(pulley.setting());
    }

    /** {@code pulley}, turned to {@code inches} across. */
    public static Fitted turned(Fitted pulley, double inches) {
        Pulleys sort = of(pulley.part());
        return sort == null ? pulley : pulley.withSetting(sort.nearest(inches));
    }
}
