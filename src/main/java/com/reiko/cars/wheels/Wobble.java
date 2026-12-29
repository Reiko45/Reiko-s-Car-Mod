package com.reiko.cars.wheels;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workpiece;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * What wheels that are out of balance do to a car that's being driven: nothing at all in town, but from {@link #STARTS} up they shake
 * it, worst of all at {@link #WORST}, and it holds the road a little less well. And what puts them out: hitting something, or coming
 * down hard, which knocks weights off, the more so the weaker the rim.
 */
public final class Wobble {
    /** Where it starts, in blocks a tick, and where it's at its worst: 34 and 54 mph. */
    public static final double STARTS = 0.75;
    public static final double WORST = 1.2;
    /** How much of it's left, going faster still. */
    private static final double BEYOND = 0.7;
    /** How much of its grip a car that's shaking as hard as can be loses. */
    private static final double SKIPS = 0.12;
    /** Hits softer than this, in blocks a tick, don't bother a wheel, and nor does coming down from less than this many blocks. */
    public static final double KNOCK = 0.35;
    public static final double DROP = 3.0;
    /** Its driver's told about it no more often than this, in ticks. */
    private static final int TELLS = 20 * 90;

    private Wobble() {
    }

    /** How badly {@code car}'s wheels are balanced, 0 to 1, whether or not it's moving. */
    public static double fault(CarEntity car) {
        if (!CarsConfig.get(CarsConfig.WHEEL_BALANCE)) {
            return 0.0;
        }
        return car instanceof CustomCar custom ? custom.stats().shake : car.isRestomod() ? car.restomod().stats().shake : 0.0;
    }

    /** How much of what's the matter shows at {@code pace}, in blocks a tick. */
    public static double at(double pace) {
        double fast = Math.abs(pace);
        return fast <= WORST ? Mth.clamp((fast - STARTS) / (WORST - STARTS), 0.0, 1.0) : Math.max(BEYOND, 1.0 - (fast - WORST) * 0.6);
    }

    /** How hard {@code car} is shaking now, 0 to 1. */
    public static double of(CarEntity car) {
        double pace = car.pace();
        if (pace <= STARTS || !car.onGround()) {
            return 0.0;
        }
        return fault(car) * at(pace);
    }

    /** How well it holds the road, shaking as it is, as a share. */
    public static double grip(CarEntity car) {
        return 1.0 - SKIPS * of(car);
    }

    /** How far its front wheels are flapping to the left just now, in radians. */
    public static float shimmy(CarEntity car, float partialTick) {
        double by = of(car);
        return by <= 0.0 ? 0.0F : (float) by * 0.045F * Mth.sin((car.tickCount + partialTick) * 2.6F);
    }

    // ---- on the server ----

    /** Once a second or so: has a driver whose car's shaking know what it is. Returns when it was last said. */
    public static long tell(CarEntity car, long last) {
        long now = car.level().getGameTime();
        if (!(car.getControllingPassenger() instanceof ServerPlayer driver) || now - last < TELLS || of(car) < 0.12) {
            return last;
        }
        driver.displayClientMessage(Component.translatable("wheels.reikocars.shaking"), true);
        return now;
    }

    /** It hit something at {@code impact} blocks a tick, {@code angle} round from straight ahead (positive to its left). */
    public static void hit(CarEntity car, double impact, double angle) {
        if (impact <= KNOCK) {
            return;
        }
        double ahead = Math.cos(angle);
        double left = Math.sin(angle);
        int hit = 0;
        for (int corner = 0; corner < 4; corner++) {
            boolean front = corner < 2;
            boolean near = corner % 2 == 0;
            if (Math.abs(ahead) > 0.6 ? front == ahead > 0.0 : near == left > 0.0) {
                hit |= 1 << corner;
            }
        }
        knock(car, hit, (impact - KNOCK) * 60.0);
    }

    /** It came down from {@code blocks} up, on all its wheels. */
    public static void landed(CarEntity car, double blocks) {
        if (blocks > DROP) {
            knock(car, 15, (blocks - DROP) * 8.0);
        }
    }

    private static void knock(CarEntity car, int corners, double grams) {
        Workpiece work = car instanceof CustomCar custom ? custom : car.isRestomod() ? car.restomod() : null;
        if (work == null || !CarsConfig.get(CarsConfig.WHEEL_BALANCE)) {
            return;
        }
        Build build = work.build();
        boolean any = false;
        for (PartSlot slot : PartSlot.RIMS) {
            Fitted rim = build.get(slot);
            if ((corners & 1 << slot.corner()) != 0 && Balance.isMounted(rim) && build.has(slot.wheelmate())) {
                int more = knocked(rim, grams, car.getRandom());
                if (more > 0) {
                    any = true;
                    build = build.with(slot, rim.withSetting(Balance.setting(Balance.grams(rim) + more)));
                }
            }
        }
        if (any) {
            work.setBuild(build);
            if (car.getControllingPassenger() instanceof ServerPlayer driver) {
                driver.displayClientMessage(Component.translatable("wheels.reikocars.knocked"), true);
            }
        }
    }

    /** How many grams more it's out by, for a knock that'd put a rim of middling strength out by up to {@code grams}. */
    public static int knocked(Fitted rim, double grams, RandomSource random) {
        double tough = Math.min(1.0, rim.part().stat("tough", 0.6F) * rim.craft().level().quality);
        return (int) Math.round(grams * (1.5 - tough) * (0.4 + 0.6 * random.nextDouble()) / Balance.STEP) * Balance.STEP;
    }
}
