package com.reiko.cars.crash;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * What there is to hold somebody in their seat, and how well it does: how much of a crash still gets to them, from the front and from any
 * other way. Every car's seats have one or another, but it only works once it's done up.
 */
public enum Belt {
    NONE(1.0, 0.8), LAP(0.45, 0.5), THREE_POINT(0.2, 0.34), HARNESS(0.1, 0.2);

    private static final Belt[] ALL = values();
    final double ahead;
    final double aside;

    Belt(double ahead, double aside) {
        this.ahead = ahead;
        this.aside = aside;
    }

    public Component displayName() {
        return Component.translatable("belt.reikocars." + name().toLowerCase(Locale.ROOT));
    }

    /** The one on seat {@code seat} of {@code car}: 0's the driver's. */
    public static Belt at(CarEntity car, int seat) {
        CarType type = car.carType();
        if (seat < 0 || type.isAstride()) {
            return NONE;
        }
        if (car instanceof CustomCar custom) {
            CustomPart belts = custom.build().part(PartSlot.SEAT_BELTS);
            CustomPart seats = custom.build().part(PartSlot.SEATS);
            if (type.isToy()) { // (a kart's bare shell has nothing at all)
                return seats == null ? NONE : ALL[Math.min(ALL.length - 1, (int) seats.stat("belt"))];
            }
            // (Racing seats come with a harness; any others, with a strap across the lap.)
            float best = Math.max(belts == null ? 0.0F : belts.stat("belt"), seats == null ? 0.0F : Math.max(1.0F, seats.stat("belt")));
            return ALL[Math.min(ALL.length - 1, (int) best)];
        }
        return switch (type) {
            case MUSCLE_CAR, FARM_TRACTOR, ROAD_PAVER, EXCAVATOR, BULLDOZER, WHEEL_LOADER, CRANE -> LAP;
            case CITY_BUS -> seat == 0 ? THREE_POINT : NONE;
            default -> THREE_POINT;
        };
    }

    /** How much of a crash the belts in {@code car} take up themselves: ones that pull tight as it happens take some. */
    static double takes(CarEntity car) {
        CustomPart belts = car instanceof CustomCar custom ? custom.build().part(PartSlot.SEAT_BELTS) : null;
        return belts == null ? 0.0 : belts.stat("tight");
    }

    /** Whether {@code rider} is held in by one. Animals and villagers always are, if there's one there: whoever put them in saw to it. */
    public static boolean holds(CarEntity car, Entity rider) {
        int seat = car.seatOf(rider);
        return at(car, seat) != NONE && (!(rider instanceof Player) || car.isBuckled(seat));
    }
}
