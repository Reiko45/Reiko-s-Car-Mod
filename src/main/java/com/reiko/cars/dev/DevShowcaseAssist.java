package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.assist.Errand;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.assist.AssistKeys;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.client.dash.DashBigScreen;
import com.reiko.cars.client.dash.DashClient;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.road.Asphalt;
import com.reiko.cars.road.RoadMarking;
import com.reiko.cars.wiring.WiringWork;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What helps with the driving: ./gradlew runClient -Pshowcase=assist (or assist:road, lot, gap, summon, parts, cars, bench, guide). */
final class DevShowcaseAssist {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private DevShowcaseAssist() {
    }

    private static BlockState road(RoadMarking marking, Direction facing) {
        return ModBlocks.ASPHALT.get().defaultBlockState().setValue(Asphalt.MARKING, marking).setValue(Asphalt.FACING, facing);
    }

    /** Four lanes, north and south, and a parking lot beside them with a garage in one corner. */
    private static void town(ServerLevel level) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int z = -190; z <= 60; z++) {
            for (int x = -9; x <= 9; x++) {
                RoadMarking marking = x == 0 ? RoadMarking.CENTER_SOLID : Math.abs(x) == 4 ? RoadMarking.LANE_DASHED : Math.abs(x) == 8 ? RoadMarking.EDGE_LINE : RoadMarking.NONE;
                level.setBlock(pos.set(x, -61, z), road(marking, Direction.NORTH), FLAGS);
            }
            for (int side = -1; side <= 1; side += 2) {
                int seed = Math.floorMod(z * 734287 + side * 912271, 997);
                if (z % 9 == 0 && (side < 0 || z < -40 || z > 34)) {
                    tree(level, side * (13 + seed % 5), z + seed % 4);
                }
            }
        }
        for (int x = 10; x <= 58; x++) {
            for (int z = -24; z <= 24; z++) {
                boolean row = z >= -24 && z < -18 || z >= 18 && z < 24;
                boolean line = row && x >= 22 && (x - 22) % 4 == 0;
                boolean sign = row && x >= 22 && (x - 24) % 4 == 0 && (z == -21 || z == 20) && x < 40;
                level.setBlock(pos.set(x, -61, z), line ? road(RoadMarking.EDGE_LINE, Direction.NORTH) : sign ? road(RoadMarking.PARKING, z < 0 ? Direction.NORTH : Direction.SOUTH)
                        : ModBlocks.ASPHALT.get().defaultBlockState(), FLAGS);
            }
        }
        for (int x = 46; x <= 58; x++) { // a garage, open to the west
            for (int z = -6; z <= 2; z++) {
                boolean wall = z == -6 || z == 2 || x == 58;
                for (int y = -60; y <= -57; y++) {
                    level.setBlock(pos.set(x, y, z), wall ? Blocks.BRICKS.defaultBlockState() : Blocks.AIR.defaultBlockState(), FLAGS);
                }
                level.setBlock(pos.set(x, -56, z), Blocks.DEEPSLATE_TILES.defaultBlockState(), FLAGS);
            }
        }
        for (int z = -14; z <= 10; z++) { // and a hedge across the way to it
            for (int y = -60; y <= -59; y++) {
                level.setBlock(pos.set(30, y, z), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), FLAGS);
            }
        }
    }

    private static void tree(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = -60; y < -55; y++) {
            level.setBlock(pos.set(x, y, z), Blocks.OAK_LOG.defaultBlockState(), FLAGS);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int y = -56; y <= -54 - Math.max(Math.abs(dx), Math.abs(dz)) / 2; y++) {
                    if (level.getBlockState(pos.set(x + dx, y, z + dz)).isAir()) {
                        level.setBlock(pos, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), FLAGS);
                    }
                }
            }
        }
    }

    private static void clear(net.minecraft.server.level.ServerPlayer player, long time) {
        player.stopRiding();
        player.serverLevel().setDayTime(time);
        CARS.forEach(CustomCar::discard);
        CARS.clear();
    }

    private static CustomCar put(ServerLevel level, CarType type, Build build, int color, double x, double z, float yaw) {
        CustomCar car = custom(level, type, build, x, z, yaw);
        car.setColor(color);
        car.setWiring(WiringWork.suggest(car));
        CARS.add(car);
        return car;
    }

    /** One at the wheel, at that place. */
    private static int ride(int t, long time, CarType type, Build build, int color, double x, double z, float yaw) {
        at(t, mc -> {
            mc.options.hideGui = false;
            mc.options.fov().set(70);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                clear(player, time);
                CustomCar car = put(player.serverLevel(), type, build, color, x, z, yaw);
                car.setOwner(player);
                player.startRiding(car, true);
            });
        });
        at(t + 6, mc -> {
            DevShowcase.turnHead(mc, yaw, 8.0F);
            press(mc, com.reiko.cars.client.crash.SeatBelts.KEY, true);
        });
        at(t + 7, mc -> press(mc, com.reiko.cars.client.crash.SeatBelts.KEY, false));
        return t + 12;
    }

    private static void parkedAbout(ServerLevel level) {
        CarType[] types = {CarType.COMPACT_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME, CarType.MICRO_FRAME, CarType.VAN_FRAME, CarType.CRUISER_FRAME};
        double[][] at = {{24.5, -21.0, 0.0}, {32.5, -21.0, 180.0}, {36.5, -21.0, 0.0}, {24.5, 21.0, 180.0}, {28.5, 21.0, 180.0}, {40.5, 21.0, 0.0}};
        for (int i = 0; i < types.length; i++) {
            put(level, types[i], Examples.of(types[i]), Examples.color(types[i]), at[i][0], at[i][1], (float) at[i][2]);
        }
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(7) : "";
        at(8, mc -> server(mc, player -> {
            player.getInventory().clearContent();
            town(player.serverLevel());
        }));
        int t = 60;
        if (only.isEmpty() || only.contains("road")) {
            t = road(t);
        }
        if (only.isEmpty() || only.contains("lot")) {
            t = lot(t);
        }
        if (only.isEmpty() || only.contains("gap")) {
            t = gap(t);
        }
        if (only.isEmpty() || only.contains("summon")) {
            t = summon(t);
        }
        if (only.contains("parts")) {
            t = parts(t);
        }
        if (only.contains("cars")) {
            t = cars(t);
        }
        if (only.contains("bench")) {
            t = bench(t);
        }
        at(t + 5, mc -> mc.stop());
    }

    /** Up the road behind a van, from inside and out. */
    private static int road(int t) {
        Build build = Examples.assisted("robo_shuttle").build();
        t = ride(t, 5000, CarType.SPORT_FRAME, DevShowcaseMoving.with(CarType.SPORT_FRAME, "screen_touch", "fuse_relay", "cruise_radar_long", "lane_keeping", "park_valet", "summon_smart", "windshield_clear"),
                0x2B5FA8, 2.9, 44.0, 180.0F);
        at(t, mc -> {
            DashClient.show(DashClient.Page.DRIVE);
            server(mc, player -> {
                put(player.serverLevel(), CarType.VAN_FRAME, build, 0xF1F3EF, 2.5, 13.0, 180.0F);
                put(player.serverLevel(), CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME), 0x9C2C2C, 6.5, 1.0, 180.0F);
            });
        });
        int start = t + 10;
        for (int i = 0; i < 200; i++) { // the two ahead go along by themselves
            int n = i;
            at(start + i, mc -> server(mc, player -> {
                for (int k = 1; k < CARS.size(); k++) {
                    double pace = Math.min(0.42, n * 0.012) * (k == 1 ? 0.9 : 1.0);
                    CustomCar car = CARS.get(k);
                    car.moveTo(car.getX(), car.getY(), car.getZ() - pace, 180.0F, 0.0F);
                }
            }));
        }
        at(start, mc -> mc.options.keyUp.setDown(true));
        at(start + 26, mc -> {
            mc.options.keyUp.setDown(false);
            press(mc, AssistKeys.CRUISE, true);
        });
        at(start + 28, mc -> press(mc, AssistKeys.CRUISE, false));
        at(start + 30, mc -> {
            press(mc, AssistKeys.FASTER, true);
            log("cruise");
        });
        at(start + 31, mc -> press(mc, AssistKeys.FASTER, false));
        at(start + 50, mc -> shot(mc, "assist_01_set"));
        at(start + 100, mc -> {
            log("following");
            shot(mc, "assist_01_inside");
            DevShowcase.turnHead(mc, 180.0F + 22.0F, 24.0F);
        });
        at(start + 106, mc -> shot(mc, "assist_01_dash"));
        at(start + 107, mc -> mc.setScreen(new DashBigScreen()));
        at(start + 112, mc -> shot(mc, "assist_01_page"));
        at(start + 113, mc -> {
            mc.setScreen(null);
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            DevShowcase.turnHead(mc, 180.0F - 18.0F, 14.0F);
            press(mc, com.reiko.cars.client.ReikoCarsClient.SIGNAL_RIGHT, true);
        });
        at(start + 114, mc -> press(mc, com.reiko.cars.client.ReikoCarsClient.SIGNAL_RIGHT, false));
        at(start + 130, mc -> {
            log("changing");
            shot(mc, "assist_01_outside");
        });
        at(start + 175, mc -> {
            log("over");
            shot(mc, "assist_01_changed");
        });
        return start + 202;
    }

    private static void log(String what) {
        CustomCar car = DriverControls.driving(Minecraft.getInstance());
        if (car != null) {
            ReikoCars.LOGGER.info("[assist] {}: at {} speed {} cruise {} set {} lead {} lanes {} park {} spaces {} left {}", what, car.position(), car.speedNow(), car.assists().cruise().isHolding(),
                    car.assists().cruise().setTo(), car.assists().cruise().lead(), car.assists().lanes().doing(), car.assists().park().doing(), car.assists().park().spaces().size(), car.assists().park().left());
        }
    }

    private static void tapPark(int t) {
        at(t, mc -> press(mc, AssistKeys.PARK, true));
        at(t + 2, mc -> press(mc, AssistKeys.PARK, false));
    }

    /** In a parking lot: the spaces it finds, the way into the one that's looked at, and there it is. */
    private static int lot(int t) {
        t = ride(t, 5000, CarType.MIDSIZE_FRAME, DevShowcaseMoving.with(CarType.MIDSIZE_FRAME, "screen_tower", "fuse_relay", "park_assist", "cruise_radar", "lane_warning", "windshield_clear"),
                0xC4632B, 22.0, -13.0, -90.0F);
        at(t, mc -> {
            server(mc, player -> parkedAbout(player.serverLevel()));
            DashClient.show(DashClient.Page.DRIVE);
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            DevShowcase.turnHead(mc, -90.0F - 42.0F, 26.0F);
        });
        at(t + 10, mc -> shot(mc, "assist_02_hints"));
        tapPark(t + 12);
        at(t + 30, mc -> {
            log("looking");
            shot(mc, "assist_02_looking");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.setScreen(new DashBigScreen());
        });
        at(t + 45, mc -> shot(mc, "assist_02_page"));
        at(t + 46, mc -> {
            mc.setScreen(null);
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        tapPark(t + 50);
        at(t + 75, mc -> {
            log("parking");
            shot(mc, "assist_02_parking");
        });
        at(t + 130, mc -> {
            log("parking");
            shot(mc, "assist_02_further");
        });
        at(t + 240, mc -> {
            log("later");
            shot(mc, "assist_02_parked");
        });
        return t + 242;
    }

    /** Along the side of the road, between two others. */
    private static int gap(int t) {
        t = ride(t, 5000, CarType.COMPACT_FRAME, DevShowcaseMoving.with(CarType.COMPACT_FRAME, "park_assist", "windshield_clear"), 0x4C7FB8, 4.6, 2.0, 180.0F);
        at(t, mc -> {
            server(mc, player -> {
                put(player.serverLevel(), CarType.SPORT_FRAME, Examples.of(CarType.SPORT_FRAME), 0xB3261E, 7.6, 12.6, 180.0F);
                put(player.serverLevel(), CarType.MIDSIZE_FRAME, Examples.of(CarType.MIDSIZE_FRAME), 0x7C9A5E, 7.6, 0.6, 180.0F);
            });
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            DevShowcase.turnHead(mc, 0.0F - 30.0F, 30.0F);
        });
        tapPark(t + 10);
        at(t + 26, mc -> {
            log("gap");
            shot(mc, "assist_03_looking");
        });
        tapPark(t + 28);
        at(t + 60, mc -> shot(mc, "assist_03_parking"));
        at(t + 220, mc -> {
            log("gap");
            shot(mc, "assist_03_parked");
        });
        return t + 222;
    }

    /** Out of the garage and round the hedge, in the evening; and the key that called it. */
    private static int summon(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(60);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                clear(player, 12700);
                parkedAbout(player.serverLevel());
                Examples.Wild shuttle = Examples.assisted("robo_shuttle");
                CustomCar car = put(player.serverLevel(), shuttle.type(), shuttle.build(), shuttle.color(), 52.0, -2.0, -90.0F);
                car.setOwner(player);
                car.setLockCode(com.reiko.cars.key.CarKeys.newCode());
                ItemStack key = com.reiko.cars.key.CarKeys.keyFor(car);
                player.setItemInHand(InteractionHand.MAIN_HAND, key);
            });
        });
        at(t + 2, mc -> aim(mc, 41.0, -59.0, 0.0, -17.0, 6.0, 15.0));
        at(t + 30, mc -> server(mc, player -> com.reiko.cars.security.Fob.open(player, InteractionHand.MAIN_HAND)));
        at(t + 53, mc -> shot(mc, "assist_04_key"));
        at(t + 52, mc -> server(mc, player -> ReikoCars.LOGGER.info("[assist] {}", CARS.getLast().assists().errand().send(player, Errand.Kind.COME))));
        at(t + 80, mc -> {
            shot(mc, "assist_04_key_sent");
            mc.setScreen(null);
        });
        for (int i = 0; i < 6; i++) {
            int n = i;
            at(t + 130 + i * 50, mc -> {
                ReikoCars.LOGGER.info("[assist] coming {} {}", n, CARS.getLast().position());
                shot(mc, "assist_04_coming_" + n);
            });
        }
        for (int at : new int[] {t + 384, t + 420, t + 456}) { // from beside its way there
            at(at, mc -> {
                CustomCar car = CARS.getLast();
                var ahead = car.position().add(car.forward().scale(5.5)).add(car.forward().yRot((float) -Math.PI / 2.0F).scale(4.0));
                aim(mc, car.getX(), car.getY() + 1.1, car.getZ(), ahead.x - car.getX(), 1.3, ahead.z - car.getZ());
            });
            at(at + 12, mc -> shot(mc, "assist_04_there" + (at == t + 384 ? "" : at == t + 420 ? "_later" : "_last")));
        }
        at(t + 470, mc -> ReikoCars.LOGGER.info("[assist] there {} {}", CARS.getLast().position(), CARS.getLast().assists().errand().kind()));
        return t + 474;
    }

    /** Where each of them is on the car: the nose, the back, the roof, the windshield and the dash. */
    private static int parts(int t) {
        CarType[] types = {CarType.MIDSIZE_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME, CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.MICRO_FRAME};
        for (int i = 0; i < types.length; i++) {
            CarType type = types[i];
            Build build = DevShowcaseMoving.with(type, i % 2 == 0 ? "cruise_radar_long" : "cruise_radar", i % 2 == 0 ? "lane_keeping" : "lane_warning", i % 2 == 0 ? "park_valet" : "park_assist",
                    i % 2 == 0 ? "summon_smart" : "summon_basic", "windshield_clear");
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(40);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    clear(player, 5000);
                    put(player.serverLevel(), type, build, Examples.color(type), 20.0, 5.0, 180.0F);
                });
            });
            double half = com.reiko.cars.custom.FrameKind.of(type).length() / 2.0;
            at(t + 1, mc -> aim(mc, 20.0, -59.3, 5.0 - half + 0.6, 2.4, 1.3, -3.6));
            at(t + 20, mc -> shot(mc, "assist_05_" + type.id() + "_front"));
            at(t + 21, mc -> aim(mc, 20.0, -59.3, 5.0 + half - 0.6, -2.4, 1.3, 3.6));
            at(t + 30, mc -> shot(mc, "assist_05_" + type.id() + "_back"));
            at(t + 31, mc -> aim(mc, 20.0, -58.3, 5.0 - half * 0.2, 1.6, 1.5, -3.2));
            at(t + 39, mc -> shot(mc, "assist_05_" + type.id() + "_roof"));
            at(t + 40, mc -> {
                mc.options.fov().set(70);
                server(mc, player -> player.startRiding(CARS.getFirst(), true));
            });
            at(t + 45, mc -> DevShowcase.turnHead(mc, 180.0F + 14.0F, 12.0F));
            at(t + 53, mc -> shot(mc, "assist_05_" + type.id() + "_dash"));
            t += 55;
        }
        return t;
    }

    /** The finished ones, side by side. */
    private static int cars(int t) {
        for (int time : new int[] {5000, 13400}) {
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(50);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    clear(player, time);
                    double x = 27.0;
                    for (Examples.Wild each : Examples.assisted()) {
                        CustomCar car = put(player.serverLevel(), each.type(), each.build(), each.color(), x, 5.0 + (each.id().equals("night_freight") ? 2.6 : 0.0), 180.0F + 28.0F);
                        car.setWiring(each.wiring());
                        x -= 4.2;
                    }
                });
            });
            at(t + 2, mc -> aim(mc, 23.4, -59.2, 5.0, -1.6, 2.0, -8.6));
            at(t + 28, mc -> {
                if (time > 12000) {
                    server(mc, player -> {
                        CARS.getFirst().setOwner(player);
                        CARS.getFirst().assists().errand().send(player, Errand.Kind.COME);
                    });
                }
            });
            at(t + 40, mc -> shot(mc, "assist_06_cars_" + time));
            t += 42;
        }
        return t;
    }

    private static int bench(int t) {
        BlockPos bench = new BlockPos(20, -60, 5);
        at(t, mc -> {
            mc.options.fov().set(70);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                clear(player, 5000);
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH));
            });
        });
        at(t + 3, mc -> aim(mc, 20.5, -59.2, 5.5, 1.2, 1.0, -2.2));
        at(t + 16, mc -> {
            mc.options.hideGui = false;
            net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey());
        });
        String[] parts = {"summon_smart", "lane_keeping", "cruise_radar_long", "park_assist"};
        for (int i = 0; i < parts.length; i++) {
            int n = i;
            at(t + 24 + i * 12, mc -> {
                DevShowcase.showPart(mc, parts[n], PartKind.Group.ASSISTS, com.reiko.cars.custom.Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 34 + i * 12, mc -> shot(mc, "assist_07_bench_" + parts[n]));
        }
        at(t + 74, mc -> mc.setScreen(null));
        return t + 76;
    }
}
