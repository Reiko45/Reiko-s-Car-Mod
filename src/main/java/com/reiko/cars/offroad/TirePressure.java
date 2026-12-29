package com.reiko.cars.offroad;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The air in a car's tires, as a share of what ought to be in them. With less, a tire spreads out: it floats over soft ground, wraps itself
 * round rocks and holds on to both; and on a road it's slow, vague and soon worn out. With next to none, a hard corner pulls it off its rim,
 * unless that's bolted on.
 */
public final class TirePressure {
    /** What {@link CarEntity#tirePressure} is with nothing in them, as they come, and as hard as they go. */
    public static final float FLAT = 0.0F;
    public static final float RIGHT = 1.0F;
    public static final float HARDEST = 1.25F;
    /** Under this, a tire can come off its rim. */
    public static final float SLIPS_OFF = 0.40F;
    /** Under this, they've been let down on purpose. */
    public static final float LOW = 0.75F;

    private TirePressure() {
    }

    /** What ought to be in {@code car}'s tires, in pounds a square inch. */
    public static int standard(CarEntity car) {
        CarType type = car.carType();
        if (type == CarType.FARM_TRACTOR || type == CarType.MONSTER_FRAME) {
            return 20;
        }
        return type.isToy() ? type == CarType.KART_FRAME || type == CarType.YARD_KART_FRAME ? 14 : 8 : type.isBike() ? 30 : type.isFarmFrame() ? 16 : type.isMachine() || type.isPaver() ? 60 : car.mass() > 4_500.0 ? 90 : 32;
    }

    public static int psi(CarEntity car) {
        return Math.round(car.tirePressure() * standard(car));
    }

    /** "32 psi", colored for what sort of driving it's for. */
    public static Component describe(CarEntity car) {
        return Component.translatable("offroad.reikocars.psi", psi(car)).withStyle(color(car.tirePressure()));
    }

    public static ChatFormatting color(float pressure) {
        return pressure <= 0.02F ? ChatFormatting.RED : pressure < SLIPS_OFF ? ChatFormatting.GOLD : pressure < LOW ? ChatFormatting.AQUA
                : pressure <= 1.05F ? ChatFormatting.GREEN : ChatFormatting.YELLOW;
    }

    /** Whether {@code car} has tires with air in them at all. */
    public static boolean has(CarEntity car) {
        // (There's no air in an iron wheel.)
        return CarsConfig.get(CarsConfig.TIRE_PRESSURE) && car.isOnTires()
                && !(car instanceof CustomCar custom && custom.build().has(PartSlot.TIRE_RL) && custom.build().part(PartSlot.TIRE_RL).stat("clank") > 0.0F);
    }

    /** How far down they are, 0 to 1. */
    private static double down(float pressure) {
        return Mth.clamp(1.0 - pressure, 0.0, 1.0);
    }

    /** What share of its top speed it's good for on them. */
    static double pace(float pressure, boolean hard) {
        return pressure <= 0.02F ? 0.22 : 1.0 - (hard ? 0.42 : 0.18) * Math.pow(down(pressure), 1.4);
    }

    /** How sharply it still turns. */
    static double turn(float pressure, boolean hard) {
        return pressure <= 0.02F ? 0.6 : pressure > RIGHT ? 0.98 : 1.0 - (hard ? 0.28 : 0.08) * down(pressure);
    }

    /** What they hold a road with, to pull away and to stop. */
    static double grip(float pressure, boolean hard) {
        return !hard ? 1.0 : pressure > RIGHT ? 1.0 - 0.4 * (pressure - RIGHT) : 1.0 - 0.16 * down(pressure);
    }

    /** How much sooner they're worn out. */
    static double wear(float pressure, boolean hard) {
        return 1.0 + (hard ? 3.0 : 0.5) * down(pressure);
    }

    /** Whether they're bolted to their rims. */
    public static boolean isBolted(CarEntity car) {
        com.reiko.cars.custom.Build build = car instanceof CustomCar custom ? custom.build() : car.isRestomod() ? car.restomodBuild() : null;
        if (build == null) {
            return car.carType().isMachine() || car.carType().isPaver();
        }
        for (PartSlot rim : PartSlot.RIMS) {
            if (build.has(rim) && build.part(rim).stat("bolted") <= 0.0F) {
                return false;
            }
        }
        return true;
    }
}
