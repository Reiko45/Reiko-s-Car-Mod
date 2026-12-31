package com.reiko.cars.springs;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What becomes of a spring of somebody's own that's asked for more than its steel can stand: each time, it stays a little shorter than it was, and one that's asked for far too much
 * snaps. It's kept as the spring's setting, in steps, and a Spring Bench can put it right.
 */
public final class Tired {
    /** As short as one gets; and what a broken one's is. */
    public static final int SAGGED = 5;
    public static final int WORST = 6;
    /** How much lower each step lets a car down, in the model's pixels, and how much softer it is; and the same for a broken one. */
    private static final float LOWER = 0.22F;
    private static final float SOFTER = 0.03F;
    private static final float BROKEN_LOWER = 1.8F;
    private static final float BROKEN = 0.45F;
    /** From how many blocks up coming down counts for anything, and how much more weight each of those puts on it. */
    private static final double DROP = 1.2;
    private static final double EACH = 0.32;
    /** What share of what it can stand is left when one snaps, instead of only sagging. */
    private static final float SNAPS = 0.7F;

    private Tired() {
    }

    /** Whether {@code part}'s one that can: only springs made by hand ever do. */
    public static boolean canTire(CustomPart part) {
        return part.design() instanceof SpringDesign design && design.what == What.SPRINGS;
    }

    /** How tired {@code springs} are, in steps. */
    public static int of(@Nullable Fitted springs) {
        return springs != null && canTire(springs.part()) ? Mth.clamp(springs.setting(), 0, WORST) : 0;
    }

    public static boolean isBroken(@Nullable Fitted springs) {
        return of(springs) >= WORST;
    }

    /** How much lower that lets a car down, in the model's pixels. */
    public static float lowers(@Nullable Fitted springs) {
        int steps = of(springs);
        return steps >= WORST ? BROKEN_LOWER : steps * LOWER;
    }

    /** What's left of how stiff they are. */
    public static float left(@Nullable Fitted springs) {
        int steps = of(springs);
        return steps >= WORST ? BROKEN : 1.0F - steps * SOFTER;
    }

    /** {@code car} came down from {@code blocks} up, on all its wheels. */
    public static void landed(CarEntity car, double blocks) {
        if (!(car instanceof CustomCar custom) || blocks < DROP || !CarsConfig.get(CarsConfig.SPRING_FAILURES)) {
            return;
        }
        Build build = custom.build();
        float load = SpringSums.load(custom.stats().mass) * (float) (1.0 + EACH * (blocks - DROP));
        boolean broke = false;
        boolean sagged = false;
        for (PartSlot slot : new PartSlot[] {PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS}) {
            Fitted springs = build.get(slot);
            if (springs == null || !(springs.part().design() instanceof SpringDesign design) || isBroken(springs)) {
                continue;
            }
            float safe = design.coil().safe(load) * (float) springs.quality();
            if (safe >= 1.0F) {
                continue;
            }
            boolean snaps = safe < SNAPS;
            int to = snaps ? WORST : Math.min(SAGGED, of(springs) + 1);
            broke |= snaps;
            sagged |= !snaps && to > of(springs);
            build = build.with(slot, springs.withSetting(to));
        }
        if (!broke && !sagged) {
            return;
        }
        custom.setBuild(build);
        if (broke) {
            car.level().playSound(null, car.getX(), car.getY(), car.getZ(), ModSounds.SPRING_SNAP.get(), SoundSource.NEUTRAL, 1.0F, 0.9F + 0.2F * car.getRandom().nextFloat());
        }
        if (car.getControllingPassenger() instanceof ServerPlayer driver) {
            driver.displayClientMessage(Component.translatable(broke ? "springs.reikocars.snapped" : "springs.reikocars.sagged"), true);
        }
    }
}
