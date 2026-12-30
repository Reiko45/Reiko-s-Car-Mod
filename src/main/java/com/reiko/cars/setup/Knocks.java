package com.reiko.cars.setup;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workpiece;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

/**
 * What knocks a car's wheels out of line: hitting something, or coming down hard. Only what's been lined up on a rack, or was put together out of
 * arms, springs and shocks: whatever came in one piece and was left alone stays as it is.
 */
public final class Knocks {
    /** Hits softer than this, in blocks a tick, don't move anything, and nor does coming down from less than this many blocks. */
    public static final double KNOCK = 0.4;
    public static final double DROP = 4.0;

    private Knocks() {
    }

    /** The car somebody can work on that {@code car} is, or null if it's neither a custom car nor a ready-made one with other parts in it. */
    @Nullable
    public static Workpiece work(CarEntity car) {
        return car instanceof CustomCar custom ? custom : car.isRestomod() ? car.restomod() : null;
    }

    /** It hit something at {@code impact} blocks a tick, {@code angle} round from straight ahead (positive to its left). */
    public static void hit(CarEntity car, double impact, double angle) {
        if (impact <= KNOCK) {
            return;
        }
        double ahead = Math.cos(angle);
        double left = Math.sin(angle);
        for (int end = 0; end < 2; end++) {
            boolean front = end == 0;
            boolean[] sides = new boolean[2];
            for (int side = 0; side < 2; side++) {
                sides[side] = Math.abs(ahead) > 0.6 ? front == ahead > 0.0 : side == 0 == left > 0.0;
            }
            knock(car, front, sides, (impact - KNOCK) * 9.0);
        }
    }

    /** It came down from {@code blocks} up, on all its wheels. */
    public static void landed(CarEntity car, double blocks) {
        if (blocks > DROP) {
            knock(car, true, new boolean[] {true, true}, (blocks - DROP) * 0.9);
            knock(car, false, new boolean[] {true, true}, (blocks - DROP) * 0.7);
        }
    }

    /** Knocks the wheels at one end of {@code car} out, on the {@code sides} that were hit, by up to {@code by} tenths of a degree or so. */
    private static void knock(CarEntity car, boolean front, boolean[] sides, double by) {
        Workpiece work = work(car);
        if (work == null || !sides[0] && !sides[1] || !CarsConfig.get(CarsConfig.ALIGNMENT)) {
            return;
        }
        PartSlot slot = front ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION;
        Build build = work.build();
        Fitted arms = build.get(slot);
        if (arms == null || !holds(arms)) {
            return;
        }
        Alignment align = arms.align();
        for (int side = 0; side < 2; side++) {
            align = sides[side] ? knocked(align, side == 0, by, car.getRandom()) : align;
        }
        if (!align.within(arms.part()).equals(arms.align())) {
            work.setBuild(build.with(slot, arms.withAlign(align)));
            if (car.getControllingPassenger() instanceof ServerPlayer driver) {
                driver.displayClientMessage(Component.translatable("setup.reikocars.knocked"), true);
            }
        }
    }

    /** Whether {@code suspension} is of the sort that can be knocked out. */
    public static boolean holds(Fitted suspension) {
        return Alignment.isSet(suspension.part()) && (suspension.part().stat("mounts") > 0.0F || !suspension.align().equals(Alignment.FACTORY));
    }

    /** One wheel of it knocked about by up to {@code by}: in at the top, mostly, and either way in front. */
    static Alignment knocked(Alignment align, boolean left, double by, RandomSource random) {
        int camber = -(int) Math.round(by * (0.3 + 0.7 * random.nextDouble()));
        int toe = (int) Math.round(by * 1.6 * (0.3 + 0.7 * random.nextDouble())) * (random.nextInt(3) == 0 ? 1 : -1);
        return align.knocked(left, camber, toe);
    }
}
