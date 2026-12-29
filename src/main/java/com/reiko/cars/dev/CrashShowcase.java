package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.spawned;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.crash.Crack;
import com.reiko.cars.crash.Hit;
import com.reiko.cars.custom.Examples;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/** Crashes: ./gradlew runClient -Pshowcase=crashes (or crashes:bent, glass, people, drive). */
final class CrashShowcase {
    private static final List<CarEntity> CARS = new ArrayList<>();

    private CrashShowcase() {
    }

    /** A car, and what's happened to it. */
    private record One(CarType type, int color, CarDamage damage) {
    }

    private static CarDamage hit(CarDamage damage, Zone zone, float deep, float place, float width, float low, float high) {
        return damage.dented(zone, deep, Hit.at(zone, place, width, low, high), 99L);
    }

    static void floor(ServerLevel level) {
        level.setDayTime(5000);
        for (int x = -24; x <= 24; x++) {
            for (int z = -9; z <= 9; z++) {
                level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
            }
        }
    }

    private static int row(int t, List<One> cars, double apart) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                floor(level);
                player.getInventory().clearContent();
                CARS.forEach(CarEntity::discard);
                CARS.clear();
                for (int i = 0; i < cars.size(); i++) {
                    One one = cars.get(i);
                    double x = (i - (cars.size() - 1) / 2.0) * apart;
                    CarEntity car = one.type.isCustom() ? custom(level, one.type, Examples.of(one.type), x, 0.5, 180.0F) : spawned(level, one.type, x, 0.5, 180.0F, 0.5);
                    car.setColor(one.color);
                    car.setCondition(new CarCondition(1.0F, 1.0F, 1.0F, 1.0F, 0.6F, one.damage));
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static int bent(int t) {
        CarDamage none = CarDamage.NONE;
        List<One> cars = List.of(
                new One(CarType.SEDAN, 0x2E5EAA, hit(none, Zone.FRONT, 0.62F, 0.5F, 0.0F, 1.0F, 1.0F).withCrack(CarDamage.WINDSHIELD, new Crack(0.5F, 0.1F, 9, false, 0))),
                new One(CarType.CRUISER_FRAME, 0xB03A2E, hit(none, Zone.FRONT, 0.6F, 0.12F, 0.2F, 1.0F, 1.0F).withCrack(CarDamage.WINDSHIELD, new Crack(0.1F, 0.1F, 6, false, 1))),
                new One(CarType.PICKUP_TRUCK, 0xE9E9E4, hit(none, Zone.FRONT, 0.9F, 0.5F, 1.0F, 1.0F, 1.0F).withCrack(CarDamage.WINDSHIELD, new Crack(0.7F, 0.6F, 13, true, 2))),
                new One(CarType.MIDSIZE_FRAME, 0x4C8C4A, hit(none, Zone.LEFT, 0.65F, 0.45F, 0.1F, 1.0F, 1.0F).withCrack(CarDamage.LEFT_WINDOW, new Crack(0.4F, 0.4F, 10, false, 3))),
                new One(CarType.MINIVAN, 0xB0BEC5, hit(none, Zone.REAR, 0.7F, 0.8F, 0.4F, 1.0F, 1.0F).withCrack(CarDamage.BACK_WINDOW, new Crack(0.8F, 0.5F, 12, false, 0))
                        .withWindow(CarDamage.LEFT_WINDOW, CarDamage.SHATTERED)),
                new One(CarType.SPORTS_CAR, 0xF5C518, hit(none, Zone.FRONT, 0.2F, 0.7F, 0.1F, 1.0F, 0.0F).withCrack(CarDamage.WINDSHIELD, new Crack(0.3F, 0.7F, 1, false, 1))));
        t = row(t, cars, 5.0);
        at(t + 20, mc -> aim(mc, 0.0, -59.0, 0.5, -3.0, 4.0, -15.0));
        at(t + 32, mc -> shot(mc, "crash_01_all"));
        t += 33;
        double[][] from = {{-1.6, 1.3, -2.9}, {1.9, 1.2, -2.7}, {-1.6, 1.4, -3.0}, {-2.9, 1.0, -0.6}, {-1.9, 1.2, 3.2}, {-1.6, 1.2, -2.8}};
        for (int i = 0; i < cars.size(); i++) {
            double x = (i - (cars.size() - 1) / 2.0) * 5.0;
            int n = i;
            at(t, mc -> aim(mc, x, -59.3, n == 4 ? 1.4 : n == 3 ? 0.5 : -0.3, from[n][0], from[n][1], from[n][2]));
            at(t + 8, mc -> shot(mc, "crash_02_near_" + n));
            t += 9;
        }
        return t;
    }

    static void script() {
        String what = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1) : "";
        int t = 40;
        for (String one : what.isEmpty() ? new String[] {"bent"} : what.split(",")) {
            t = switch (one) {
                default -> bent(t);
            };
        }
        at(t + 10, mc -> mc.stop());
    }
}
