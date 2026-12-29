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
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Crashes: ./gradlew runClient -Pshowcase=crashes (or crashes:bent, people, drive, and guide for the Car Manual). */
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

    private static void sit(ServerLevel level, CarEntity car, EntityType<? extends Mob> kind, int seats) {
        for (int i = 0; i < Math.min(seats, car.seatCount()); i++) {
            Mob mob = kind.create(level);
            mob.moveTo(car.getX(), -60.0, 6.0, 180.0F, 0.0F);
            mob.setNoAi(true);
            level.addFreshEntity(mob);
            mob.startRiding(car, true);
        }
    }

    private static Build fit(Build build, Object... parts) {
        for (int i = 0; i < parts.length; i += 2) {
            build = build.with((PartSlot) parts[i], Fitted.tight(CustomParts.get((String) parts[i + 1])));
        }
        return build;
    }

    /** Who's held in by what; and airbags just gone off, going soft and hanging limp. */
    private static int people(int t) {
        List<One> cars = List.of(new One(CarType.CONVERTIBLE, 0x2E5EAA, CarDamage.NONE), new One(CarType.ROADSTER_FRAME, 0xB03A2E, CarDamage.NONE),
                new One(CarType.HOT_ROD_FRAME, 0x37474F, CarDamage.NONE), new One(CarType.SEDAN, 0x4C8C4A, CarDamage.NONE), new One(CarType.MINIVAN, 0xB0BEC5, CarDamage.NONE),
                new One(CarType.MIDSIZE_FRAME, 0xE9E9E4, CarDamage.NONE));
        t = row(t, cars, 5.0);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.getServer().setDifficulty(net.minecraft.world.Difficulty.EASY, true); // (or there'd be no husks)
            CustomCar racer = (CustomCar) CARS.get(1);
            racer.setBuild(fit(racer.build(), PartSlot.SEATS, "seat_race", PartSlot.SEAT_BELTS, "belts_harness"));
            CustomCar midsize = (CustomCar) CARS.get(5);
            midsize.setBuild(fit(midsize.build(), PartSlot.SEAT_BELTS, "belts_tension", PartSlot.AIRBAGS, "airbag_curtains"));
            sit(level, CARS.get(0), EntityType.VILLAGER, 1);
            sit(level, CARS.get(0), EntityType.HUSK, 1);
            sit(level, racer, EntityType.HUSK, 2);
            sit(level, CARS.get(2), EntityType.HUSK, 2);
        }));
        double[][] from = {{-0.5, 1.2, -1.6}, {-0.3, 1.1, -1.6}, {0.3, 1.1, -1.7}};
        t += 14;
        for (int i = 0; i < from.length; i++) {
            double x = (i - 2.5) * 5.0;
            int n = i;
            at(t, mc -> aim(mc, x, -59.0, 0.7, from[n][0], from[n][1], from[n][2]));
            at(t + 8, mc -> shot(mc, "crash_03_belts_" + n));
            t += 9;
        }
        for (int i = 3; i < 6; i++) {
            double x = (i - 2.5) * 5.0;
            int n = i;
            // (Low, so the glass is still there to see through.)
            at(t, mc -> server(mc, player -> {
                CARS.get(n).crash(0.6, 0.0, null);
                CARS.get(n).crash(0.5, Math.PI / 2.0, null);
            }));
            at(t, mc -> aim(mc, x, -58.9, 0.3, -1.9, 0.6, -1.7));
            at(t + 8, mc -> shot(mc, "crash_04_bags_" + n));
            at(t + 60, mc -> shot(mc, "crash_05_soft_" + n));
            t += 61;
        }
        at(t, mc -> server(mc, player -> player.startRiding(CARS.get(3), true)));
        at(t + 12, mc -> {
            mc.player.setXRot(12.0F);
            mc.options.hideGui = false;
        });
        at(t + 16, mc -> shot(mc, "crash_06_seat"));
        at(t + 17, mc -> server(mc, player -> {
            player.stopRiding();
            CARS.get(4).setBuckled(0, true);
            player.startRiding(CARS.get(5), true);
        }));
        at(t + 28, mc -> shot(mc, "crash_06_seat_custom"));
        return t + 29;
    }

    /** Somebody to sit in {@code car}, who's only there for the picture. */
    private static void extra(Minecraft mc, CarEntity car, String name) {
        Entity there = mc.level.getEntity(car.getId());
        RemotePlayer player = new RemotePlayer(mc.level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(name.getBytes()), name));
        player.setPos(there.position());
        mc.level.addEntity(player);
        player.startRiding(there, true);
    }

    /** The pictures for the Car Manual that aren't of driving. */
    private static int guide(int t) {
        t = row(t, List.of(new One(CarType.ROADSTER_FRAME, 0xB03A2E, CarDamage.NONE), new One(CarType.CONVERTIBLE, 0x26A69A, CarDamage.NONE),
                new One(CarType.SEDAN, 0x2E5EAA, hit(CarDamage.NONE, Zone.FRONT, 0.45F, 0.3F, 0.1F, 1.0F, 1.0F).withCrack(CarDamage.WINDSHIELD, new Crack(0.35F, 0.08F, 13, false, 2)))), 5.0);
        at(t, mc -> server(mc, player -> {
            CustomCar racer = (CustomCar) CARS.getFirst();
            racer.setBuild(fit(racer.build(), PartSlot.SEATS, "seat_race", PartSlot.SEAT_BELTS, "belts_harness"));
            for (int i = 0; i < 2; i++) {
                CARS.get(0).setBuckled(i, true);
                CARS.get(1).setBuckled(i, true);
            }
        }));
        at(t + 12, mc -> {
            for (int i = 0; i < 2; i++) {
                extra(mc, CARS.get(i), "Alex" + i);
                extra(mc, CARS.get(i), "Robin" + i);
            }
            aim(mc, -5.2, -59.25, 0.75, 0.2, 0.42, -1.3);
        });
        at(t + 60, mc -> shot(mc, "crash_09_belts"));
        at(t + 61, mc -> aim(mc, -0.2, -59.25, 0.45, 0.2, 0.42, -1.3));
        at(t + 70, mc -> shot(mc, "crash_09_belts_three"));
        at(t + 71, mc -> aim(mc, 5.0, -59.0, -0.1, -0.5, 0.75, -1.9));
        at(t + 80, mc -> shot(mc, "crash_09_cracks"));
        return t + 81;
    }

    /** Driven into a wall by whoever's playing: belted in a sedan, then with nothing on in a car from before airbags, and on a motorcycle. */
    private static int drive(int t, CarType... what) {
        for (int i = 0; i < what.length; i++) {
            int n = i;
            t = row(t, List.of(new One(what[i], 0x2E5EAA, CarDamage.NONE)), 5.0);
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int z = -90; z <= 10; z++) {
                    for (int x = -6; x <= 6; x++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                        for (int y = 0; y < 3; y++) {
                            level.setBlockAndUpdate(new BlockPos(x, -60 + y, z), z < -87 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                player.setGameMode(GameType.SURVIVAL);
                player.setHealth(20.0F);
                player.startRiding(CARS.getFirst(), true);
            }));
            at(t + 6, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.player.setYRot(180.0F);
                mc.player.setXRot(8.0F);
                if (n == 0) {
                    KeyMapping.click(com.reiko.cars.client.crash.SeatBelts.KEY.getKey());
                }
                mc.options.keyUp.setDown(true);
            });
            at(t + 40, mc -> shot(mc, "crash_07_going_" + n));
            for (int k = 0; k < 260; k++) {
                int tick = k;
                at(t + 41 + k, mc -> {
                    CarEntity car = CARS.getFirst();
                    boolean hit = !car.condition().damage().equals(CarDamage.NONE);
                    if (hit && crashed < 0) {
                        crashed = tick;
                        mc.options.keyUp.setDown(false);
                    }
                    if (hit && tick - crashed == 1 || hit && tick - crashed == 5 || hit && tick - crashed == 30) {
                        shot(mc, tick - crashed == 5 && n == 0 ? "crash_09_airbag" : "crash_08_hit_" + n + "_" + (tick - crashed));
                        com.reiko.cars.ReikoCars.LOGGER.info("crash {} +{}: riding {}, buckled {}, health {}, at {}, {}", n, tick - crashed, mc.player.isPassenger(), car.isBuckled(0),
                                mc.player.getHealth(), mc.player.position(), car.condition().damage());
                    }
                });
            }
            t += 302;
            at(t, mc -> {
                crashed = -1;
                mc.options.keyUp.setDown(false);
                server(mc, player -> {
                    player.stopRiding();
                    player.setGameMode(GameType.SPECTATOR);
                });
            });
            t += 2;
        }
        return t;
    }

    private static int crashed = -1;

    static void script() {
        String what = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1) : "";
        int t = 40;
        for (String one : what.isEmpty() ? new String[] {"bent", "people", "drive"} : what.split(",")) {
            t = switch (one) {
                case "people" -> people(t);
                case "guide" -> drive(guide(t), CarType.SEDAN);
                case "belts" -> guide(t);
                case "drive" -> drive(t, CarType.SEDAN, CarType.MUSCLE_CAR, CarType.SPORT_BIKE);
                default -> bent(t);
            };
        }
        at(t + 10, mc -> mc.stop());
    }
}
