package com.reiko.cars.offroad;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.wild.Tracks;

/**
 * What a car's tires make of ground that gives.
 *
 * @param mud what they hold on with in mud: 1 for the big lugs of a mud tire
 * @param sand the same in sand, and {@code snow} in snow
 * @param rock how much better than an ordinary tire they climb: 0 to 1
 * @param rubber how much of it there is on the ground, against four ordinary tires
 */
public record Tread(double mud, double sand, double snow, double rock, double rubber) {
    /** How much of its size a wheel puts on the ground: a bigger one's longer there, and most are wider. */
    private static double patch(double radius, double wide) {
        return Math.pow(radius * 16.0 / 5.0, 1.5) * wide;
    }

    public static Tread of(CarEntity car) {
        Tread tread = car instanceof CustomCar custom ? of(custom) : of(car.carType(), car.tireKind());
        double chains = com.reiko.cars.climate.Chains.share(car);
        return chains <= 0.0 ? tread : new Tread(tread.mud + 0.3 * chains, tread.sand, tread.snow + 0.5 * chains, tread.rock, tread.rubber);
    }

    private static Tread of(CarType type, Upgrades.Tires fitted) {
        double rubber = tires(type) * patch(type.wheelRadius(), type.isBike() ? 0.6 : fitted == Upgrades.Tires.OFF_ROAD ? 1.1 : 1.0) / 4.0;
        if (type.isTracked()) {
            return new Tread(1.2, 1.2, 1.2, 0.5, 12.0);
        }
        if (type.isMachine() || type.isPaver()) {
            return new Tread(1.1, 1.0, 1.0, 0.3, rubber * 2.4);
        }
        if (type == CarType.FARM_TRACTOR) {
            return new Tread(1.0, 0.8, 0.8, 0.2, rubber * 1.6);
        }
        Upgrades.Tires kind = fitted == Upgrades.Tires.STOCK && type.offRoad ? Upgrades.Tires.OFF_ROAD : fitted; // (it came on some)
        return switch (kind) {
            case STOCK -> new Tread(0.45, 0.50, 0.45, 0.0, rubber);
            case SPORT -> new Tread(0.33, 0.42, 0.30, 0.0, rubber);
            case OFF_ROAD -> new Tread(0.75, 0.72, 0.70, 0.35, type.offRoad ? rubber * 1.1 : rubber);
            case WINTER -> new Tread(0.52, 0.50, 1.05, 0.1, rubber);
        };
    }

    /** How many tires {@code type} stands on: big trucks have them in pairs. */
    private static int tires(CarType type) {
        return switch (type) {
            case SEMI_TRUCK, DUMP_TRUCK, CEMENT_MIXER, GARBAGE_TRUCK, FLATBED, WRECKER, FIRE_TRUCK -> 10;
            case CITY_BUS -> 6;
            default -> type.wheels;
        };
    }

    private static Tread of(CustomCar car) {
        double mud = 0.0;
        double sand = 0.0;
        double snow = 0.0;
        double rock = 0.0;
        double rubber = 0.0;
        int found = 0;
        for (int wheel = 0; wheel < 4 + 2 * PartSlot.EXTRA_AXLES.size(); wheel++) {
            CustomPart on = Tracks.underneath(car.build(), wheel);
            if (on == null || wheel >= 4 && (car.stats().axles.get(wheel / 2 - 2) == null || (car.liftedAxles() >> wheel / 2 - 2 & 1) != 0) || wheel % 2 == 1 && car.carType().isBike()) {
                continue;
            }
            boolean track = Tracks.covers(car.build(), wheel);
            found++;
            mud += track ? 1.2 : on.stat("mud", 0.45F);
            sand += track ? 1.2 : on.stat("sand", 0.5F);
            snow += track ? 1.2 : 0.45 + 2.0 * Math.max(0.0, on.stat("snow"));
            rock += track ? 0.5 : on.stat("rock");
            double radius = car.layout().hub(wheel)[1] / 16.0;
            rubber += (track ? 3.0 : patch(radius, on.stat("patch", 1.0F) * (car.carType().isBike() ? 0.6 : 1.0)) / 4.0) * (1.0 + on.stat("powder")); // (paddles hold it up)
            CustomPart ski = car.carType().isSled() ? car.build().part(PartSlot.RIMS.get(wheel)) : null;
            rubber += ski == null ? 0.0 : 0.5 + ski.stat("powder"); // (it stands on all of that, and not on its runner)
        }
        return found == 0 ? new Tread(0.1, 0.1, 0.1, 0.0, 1.0) : new Tread(mud / found, sand / found, snow / found, rock / found, rubber);
    }
}
