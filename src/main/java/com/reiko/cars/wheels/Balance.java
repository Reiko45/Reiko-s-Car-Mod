package com.reiko.cars.wheels;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workmanship;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

/**
 * How well a wheel's balanced. A tire that's been put on its rim with a Tire Machine is never quite even all round: there's a heavy
 * spot on it, some grams of it. That's kept as the rim's setting: 0 for a wheel that was put together on the car, bit by bit, and is
 * as good as balanced; or 1 and up for one that was mounted, a step for every {@link #STEP} grams.
 */
public final class Balance {
    /** How many grams a step is; */
    public static final int STEP = 5;
    /** and the most there can be. */
    public static final int WORST = 120;
    /** As close as anybody gets: nobody would feel this much. */
    public static final int GOOD = 5;

    private Balance() {
    }

    /** What a rim's setting can be. */
    public static int tidy(int setting) {
        return Mth.clamp(setting, 0, 1 + WORST / STEP);
    }

    /** The setting of a rim in a wheel that's {@code grams} out. */
    public static int setting(int grams) {
        return tidy(1 + Math.round((float) Math.max(0, grams) / STEP));
    }

    /** How far out one's come that's just been put together: chance, and how true its rim and its tire were made. */
    public static int fresh(RandomSource random, Workmanship rim, Workmanship tire) {
        float crooked = (off(rim) + off(tire)) / 2.0F;
        return Mth.clamp(Math.round((25.0F + random.nextFloat() * 65.0F) * crooked / STEP) * STEP, 10, WORST);
    }

    private static float off(Workmanship level) {
        return switch (level) {
            case ROUGH -> 1.3F;
            case SOUND -> 1.0F;
            case GOOD -> 0.85F;
            case FINE -> 0.7F;
            case PRECISION -> 0.55F;
            case MASTERPIECE -> 0.4F;
        };
    }

    /** Whether it was put together on a Tire Machine, and comes off the car in one piece. */
    public static boolean isMounted(@Nullable Fitted rim) {
        return rim != null && rim.part().kind() == PartKind.RIM && rim.setting() > 0;
    }

    /** How many grams out it is. */
    public static int grams(@Nullable Fitted rim) {
        return isMounted(rim) ? (rim.setting() - 1) * STEP : 0;
    }

    /** How much {@code grams} shake a car, at speed: 0 for what nobody'd feel, 1 for the worst there is. */
    public static double shakes(int grams) {
        return grams <= GOOD ? 0.0 : Math.pow((double) (grams - GOOD) / (WORST - GOOD), 0.8);
    }

    /** How fast {@code build}'s tires wear for how its wheels are balanced: a shaking one scrubs, and one that's just right lasts. */
    public static double wears(Build build) {
        boolean all = true;
        for (PartSlot slot : PartSlot.ALL_RIMS) {
            Fitted rim = build.get(slot);
            all &= rim == null || isMounted(rim) && grams(rim) <= GOOD;
        }
        return all && PartSlot.ALL_RIMS.stream().anyMatch(build::has) ? 0.9 : 1.0 + 0.8 * shakes(build);
    }

    /** How much {@code build}'s wheels shake it, all together; the front ones the most, with the steering on them. */
    public static double shakes(Build build) {
        double most = 0.0;
        double all = 0.0;
        for (PartSlot slot : PartSlot.ALL_RIMS) {
            double here = shakes(grams(build.get(slot))) * (slot.corner() < 2 ? 1.0 : 0.6);
            most = Math.max(most, here);
            all += here;
        }
        return Math.min(1.0, 0.7 * most + 0.3 * all / 3.2); // (3.2 being all four as bad as can be)
    }
}
