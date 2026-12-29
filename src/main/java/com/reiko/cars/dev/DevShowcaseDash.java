package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.GpsClient;
import com.reiko.cars.client.dash.DashBigScreen;
import com.reiko.cars.client.dash.DashClient;
import com.reiko.cars.client.dash.Waypoints;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.dash.DashInbox;
import com.reiko.cars.network.ContactsPayload;
import com.reiko.cars.network.DashPayload;
import com.reiko.cars.network.PhonePayload;
import com.reiko.cars.network.PhoneTextPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.wiring.WiringWork;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** Dash screens and car security: ./gradlew runClient -Pshowcase=dash (or dash:cabin, big, tower, drive, list, cam, back,
 * security, cars, bench, guide). */
final class DevShowcaseDash {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final UUID GWEN = new UUID(1L, 1L);
    private static final UUID REI = new UUID(1L, 2L);

    private DevShowcaseDash() {
    }

    /** How high the ground is there: a few low hills, but level by the roads. */
    private static int hill(int x, int z) {
        double off = Math.min(road(x, z), 14.0) - 5.0;
        return off <= 0.0 ? 0 : (int) Math.max(0.0, (Math.sin(x * 0.061) * 2.6 + Math.cos(z * 0.047 + x * 0.02) * 2.8 + 1.6) * off / 9.0);
    }

    /** How far off the middle of the nearest road it is. */
    private static double road(int x, int z) {
        double main = Math.abs(x);
        double cross = Math.abs(z + 46 - Math.sin(x * 0.035) * 9.0);
        double far = Math.abs(x - 70 - Math.sin(z * 0.04) * 8.0);
        double south = Math.abs(z - 64);
        return Math.min(Math.min(main, cross), Math.min(far, south));
    }

    private static boolean river(int x, int z) {
        return Math.abs(x + 58 + Math.sin(z * 0.045) * 12.0) < 5.5;
    }

    /** Somewhere to drive round. */
    private static void town(ServerLevel level) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        for (int x = -120; x <= 120; x++) {
            for (int z = -120; z <= 100; z++) {
                double road = road(x, z);
                int top = -61 + hill(x, z);
                BlockState block = road < 3.5 ? ModBlocks.ASPHALT.get().defaultBlockState() : river(x, z) ? Blocks.WATER.defaultBlockState()
                        : river(x - 4, z) || river(x + 4, z) ? Blocks.SAND.defaultBlockState() : null;
                if (block != null) {
                    level.setBlock(pos.set(x, -61, z), block, flags);
                    continue;
                }
                for (int y = -61; y < top; y++) {
                    level.setBlock(pos.set(x, y, z), Blocks.DIRT.defaultBlockState(), flags);
                }
                level.setBlock(pos.set(x, top, z), Blocks.GRASS_BLOCK.defaultBlockState(), flags);
                int seed = Math.floorMod(x * 734287 + z * 912271, 997);
                if (road > 7.0 && seed < (x > 10 ? 14 : 5)) {
                    for (int y = 1; y <= 4; y++) {
                        level.setBlock(pos.set(x, top + y, z), Blocks.OAK_LOG.defaultBlockState(), flags);
                    }
                    BlockState leaves = (seed % 3 == 0 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES).defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            for (int y = 4; y <= 6 - Math.max(Math.abs(dx), Math.abs(dz)) / 2; y++) {
                                if (level.getBlockState(pos.set(x + dx, top + y, z + dz)).isAir()) {
                                    level.setBlock(pos, leaves, flags);
                                }
                            }
                        }
                    }
                }
            }
        }
        int[][] houses = {{-16, -28, 9, 7}, {-18, 10, 10, 8}, {12, -24, 8, 10}, {14, 14, 12, 8}, {-20, -76, 9, 9}, {30, -74, 10, 8}, {88, -30, 9, 9}, {88, 20, 8, 12}, {30, 76, 12, 8}, {-34, 74, 9, 7}};
        BlockState[] walls = {Blocks.BRICKS.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState()};
        BlockState[] roofs = {Blocks.RED_TERRACOTTA.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.BROWN_TERRACOTTA.defaultBlockState()};
        for (int i = 0; i < houses.length; i++) {
            int[] house = houses[i];
            for (int x = 0; x < house[2]; x++) {
                for (int z = 0; z < house[3]; z++) {
                    boolean edge = x == 0 || z == 0 || x == house[2] - 1 || z == house[3] - 1;
                    for (int y = -61; y < -51; y++) {
                        level.setBlock(pos.set(house[0] + x, y, house[1] + z), y < -55 && (edge || y == -61) ? (y == -58 && (x + z) % 3 == 1 ? Blocks.GLASS.defaultBlockState() : walls[i % 4])
                                : y == -55 ? roofs[i % 3] : Blocks.AIR.defaultBlockState(), flags);
                    }
                }
            }
        }
    }

    /** {@code car} alone on the main road, with this player at its wheel. */
    private static int ride(int t, long time, CarType type, Build build, double z) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.fov().set(70);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.stopRiding();
                level.setDayTime(time);
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                CustomCar car = custom(level, type, build, 0.5, z, 180.0F);
                car.setWiring(WiringWork.suggest(car));
                car.setOwner(player);
                CARS.add(car);
                player.startRiding(car, true);
            });
        });
        at(t + 6, mc -> DevShowcase.turnHead(mc, 180.0F + 22.0F, 22.0F));
        return t + 12;
    }

    private static void tap(Minecraft mc, float x, float y) {
        if (mc.screen instanceof DashBigScreen big) {
            CustomCar car = DashClient.car();
            com.reiko.cars.client.dash.ScreenFace face = com.reiko.cars.client.dash.ScreenFace.of(car.build().part(com.reiko.cars.custom.PartSlot.DASH_SCREEN));
            double[] at = big.place(face, x, y);
            big.mouseClicked(at[0], at[1], 0);
            big.mouseReleased(at[0], at[1], 0);
        }
    }

    private static int pages(int t, String name, int ticks) {
        for (DashClient.Page page : DashClient.Page.values()) {
            at(t, mc -> DashClient.show(page));
            at(t + ticks, mc -> shot(mc, name + "_" + page.name().toLowerCase(java.util.Locale.ROOT)));
            t += ticks + 1;
        }
        return t;
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(5) : "";
        at(8, mc -> server(mc, player -> {
            player.getInventory().clearContent();
            town(player.serverLevel());
        }));
        int t = 60;
        if (only.isEmpty() || only.contains("cabin")) {
            String[] screens = {"screen_clip", "screen_touch", "screen_tower"};
            CarType[] types = {CarType.MICRO_FRAME, CarType.SPORT_FRAME, CarType.PICKUP_FRAME};
            for (int i = 0; i < 3; i++) {
                int n = i;
                t = ride(t, 5000, types[i], DevShowcaseMoving.with(types[i], screens[i], "dashcam_front", "fuse_relay", "alarm_siren", "windshield_clear"), 0.5);
                at(t + 30, mc -> shot(mc, "dash_01_" + screens[n] + "_a"));
                at(t + 31, mc -> {
                    DashClient.show(DashClient.Page.MAP);
                    DevShowcase.turnHead(mc, 180.0F, 6.0F);
                });
                at(t + 40, mc -> shot(mc, "dash_01_" + screens[n] + "_b"));
                t += 42;
            }
        }
        if (only.isEmpty() || only.contains("big")) {
            t = big(t, CarType.SPORT_FRAME, "screen_touch", "dash_02_big");
        }
        if (only.isEmpty() || only.contains("tower")) {
            t = big(t, CarType.PICKUP_FRAME, "screen_tower", "dash_03_tower");
        }
        if (only.isEmpty() || only.contains("drive")) {
            t = drive(t);
        }
        if (only.contains("list")) {
            t = list(t);
        }
        if (only.isEmpty() || only.contains("cam")) {
            t = cam(t);
        }
        if (only.isEmpty() || only.contains("back")) {
            t = back(t);
        }
        if (only.isEmpty() || only.contains("security")) {
            t = security(t);
        }
        if (only.contains("cars")) {
            t = cars(t);
        }
        if (only.contains("bench")) {
            t = bench(t);
        }
        if (only.contains("guide")) {
            t = guide(t);
        }
        at(t + 5, mc -> mc.stop());
    }

    /** The finished ones: side by side by day and in the evening, and what's in front of whoever's driving each. */
    private static int cars(int t) {
        List<Examples.Wild> all = List.of(Examples.wired("night_coupe"), Examples.wired("road_tripper"), Examples.wired("first_car"));
        for (int time : new int[] {5000, 13400}) {
            at(t, mc -> {
                mc.options.hideGui = true;
                mc.options.fov().set(50);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    player.stopRiding();
                    player.serverLevel().setDayTime(time);
                    CARS.forEach(CustomCar::discard);
                    CARS.clear();
                    for (int i = 0; i < 3; i++) {
                        CustomCar car = custom(player.serverLevel(), all.get(i).type(), all.get(i).build(), 4.0 - i * 3.6, i * 0.8, 180.0F + 28.0F);
                        car.setWiring(all.get(i).wiring());
                        car.setColor(all.get(i).color());
                        car.setOwner(player);
                        CARS.add(car);
                    }
                });
            });
            at(t + 2, mc -> aim(mc, 0.5, -59.3, 0.5, -2.6, 2.6, -9.6));
            at(t + 40, mc -> shot(mc, "dash_10_cars_" + time));
            t += 42;
        }
        for (int i = 0; i < 3; i++) {
            int n = i;
            t = ride(t, 5000, all.get(i).type(), all.get(i).build(), 0.5);
            at(t, mc -> {
                DashClient.show(n == 1 ? DashClient.Page.MAP : DashClient.Page.HOME);
                server(mc, player -> CARS.getFirst().setColor(all.get(n).color()));
            });
            at(t + 30, mc -> shot(mc, "dash_11_" + all.get(n).id()));
            t += 32;
        }
        return t;
    }

    /** The Parts Bench's page of these. */
    private static int bench(int t) {
        BlockPos bench = new BlockPos(2, -60, 3);
        at(t, mc -> server(mc, player -> {
            CARS.forEach(CustomCar::discard);
            CARS.clear();
            player.stopRiding();
            player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, net.minecraft.core.Direction.NORTH));
        }));
        at(t + 3, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 16, mc -> {
            mc.options.hideGui = false;
            net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey());
        });
        com.reiko.cars.custom.PartKind.Group[] pages = {com.reiko.cars.custom.PartKind.Group.SECURITY, com.reiko.cars.custom.PartKind.Group.SECURITY, com.reiko.cars.custom.PartKind.Group.WIRING};
        String[] parts = {"alarm_talking", "dashcam_dual", "screen_tower"};
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 24 + i * 12, mc -> {
                DevShowcase.showPart(mc, parts[n], pages[n], com.reiko.cars.custom.Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 34 + i * 12, mc -> shot(mc, "dash_12_bench_" + parts[n]));
        }
        at(t + 62, mc -> mc.setScreen(null));
        return t + 64;
    }

    /** For the Car Manual's pictures: with -PwindowSize=854x480. */
    private static int guide(int t) {
        t = security(t);
        at(t, mc -> mc.options.fov().set(70));
        t = ride(t, 5000, CarType.SPORT_FRAME, Examples.wired("night_coupe").build(), 0.5);
        at(t, mc -> {
            DashClient.show(DashClient.Page.MAP);
            GpsClient.navigate(Component.literal("Lakeside Diner"), mc.level.dimension(), new Vec3(74.0, -60.0, -90.0), false, null, 0xFF4CC38A, "LD");
        });
        at(t + 40, mc -> shot(mc, "dash_20_cabin"));
        at(t + 41, mc -> mc.setScreen(new DashBigScreen()));
        at(t + 60, mc -> shot(mc, "dash_20_map"));
        at(t + 61, mc -> {
            mc.setScreen(null);
            GpsClient.stop();
        });
        return cam(t + 62);
    }

    /** Following the way there, from the outside and at the wheel. */
    private static int drive(int t) {
        t = ride(t, 5000, CarType.SPORT_FRAME, DevShowcaseMoving.with(CarType.SPORT_FRAME, "screen_touch", "fuse_relay", "dashcam_front", "alarm_siren", "windshield_clear"), 40.5);
        at(t, mc -> {
            mc.options.hideGui = false;
            DashClient.show(DashClient.Page.MAP);
            GpsClient.navigate(Component.literal("Lakeside Diner"), mc.level.dimension(), new Vec3(74.0, -60.0, -90.0), false, null, 0xFF4CC38A, "LD");
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            DevShowcase.turnHead(mc, 180.0F + 20.0F, 12.0F);
        });
        at(t + 30, mc -> mc.options.keyUp.setDown(true));
        at(t + 60, mc -> shot(mc, "dash_04_drive_outside"));
        at(t + 62, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            DevShowcase.turnHead(mc, 180.0F + 14.0F, 22.0F);
        });
        at(t + 70, mc -> shot(mc, "dash_04_drive_inside"));
        at(t + 71, mc -> mc.options.keyUp.setDown(false));
        at(t + 72, mc -> GpsClient.stop());
        return t + 76;
    }

    /** What's in the lists, and asking for a name. */
    private static int list(int t) {
        t = ride(t, 18000, CarType.SPORT_FRAME, DevShowcaseMoving.with(CarType.SPORT_FRAME, "screen_touch", "fuse_relay", "dashcam_front", "windshield_clear"), 0.5);
        at(t, mc -> {
            mc.options.hideGui = false;
            for (String name : new String[] {"Home", "Fishing Spot", "Gwen's Garage", "The Big Bridge", "Lakeside Diner", "Old Quarry", "Night Market", "Spare Tires"}) {
                Waypoints.add(name, mc.level.dimension(), new Vec3(name.length() * 9 - 90, -60.0, name.hashCode() % 90));
            }
            mc.setScreen(new DashBigScreen());
            DashClient.show(DashClient.Page.MAP);
        });
        at(t + 40, mc -> shot(mc, "dash_07_map_night"));
        at(t + 41, mc -> tap(mc, 228.0F, 69.0F));
        at(t + 45, mc -> shot(mc, "dash_07_list"));
        at(t + 46, mc -> tap(mc, 80.0F, 50.0F));
        at(t + 50, mc -> shot(mc, "dash_07_chosen"));
        at(t + 51, mc -> tap(mc, 150.0F, 40.0F));
        at(t + 53, mc -> tap(mc, 180.0F, 126.0F));
        at(t + 57, mc -> shot(mc, "dash_07_name"));
        at(t + 58, mc -> {
            mc.setScreen(null);
            mc.options.fov().set(30);
            DevShowcase.turnHead(mc, 180.0F + 40.0F, 30.0F);
        });
        at(t + 64, mc -> shot(mc, "dash_07_close"));
        return t + 66;
    }

    /** Into the side of a house, and then what the dashcam has of it. */
    private static int cam(int t) {
        t = ride(t, 5000, CarType.SPORT_FRAME, DevShowcaseMoving.with(CarType.SPORT_FRAME, "screen_touch", "fuse_relay", "dashcam_dual", "alarm_siren", "windshield_clear"), 10.5);
        at(t, mc -> server(mc, player -> {
            for (int x = -4; x <= 4; x++) {
                for (int y = 0; y < 4; y++) {
                    player.serverLevel().setBlockAndUpdate(new BlockPos(x, -60 + y, -26), (x + y & 1) == 0 ? Blocks.BRICKS.defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState());
                }
            }
        }));
        at(t + 20, mc -> mc.options.keyUp.setDown(true));
        at(t + 64, mc -> mc.options.keyUp.setDown(false));
        at(t + 170, mc -> {
            mc.options.hideGui = false;
            mc.setScreen(new DashBigScreen());
            DevShowcase.hover(mc, 2.0, 2.0);
            DashClient.show(DashClient.Page.CAMERA);
        });
        at(t + 175, mc -> shot(mc, "dash_05_cam_kept"));
        at(t + 176, mc -> tap(mc, 180.0F, 24.0F));
        at(t + 200, mc -> shot(mc, "dash_05_cam_playing"));
        at(t + 201, mc -> tap(mc, 140.0F, 134.0F));
        at(t + 204, mc -> shot(mc, "dash_05_cam_later"));
        at(t + 205, mc -> mc.setScreen(null));
        return t + 207;
    }

    /** Backing up, with a camera there. */
    private static int back(int t) {
        String[][] kits = {{"screen_touch", "camera_color"}, {"screen_tower", "camera_night"}, {"screen_touch", "camera_sonar"}};
        CarType[] types = {CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME};
        for (int i = 0; i < 3; i++) {
            int n = i;
            t = ride(t, 5000, types[i], DevShowcaseMoving.with(types[i], kits[i][0], kits[i][1], "fuse_relay", "windshield_clear"), 0.5);
            at(t, mc -> server(mc, player -> {
                for (int x = -4; x <= 4; x++) {
                    for (int y = 0; y < 3; y++) {
                        player.serverLevel().setBlockAndUpdate(new BlockPos(x, -60 + y, 14), (x + y & 1) == 0 ? Blocks.BRICKS.defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState());
                    }
                }
            }));
            at(t + 14, mc -> mc.options.keyDown.setDown(true));
            at(t + 34, mc -> {
                mc.options.keyDown.setDown(false);
                shot(mc, "dash_06_back_" + n);
            });
            t += 38;
        }
        return t;
    }

    /** The key's screen, a lock, a steering column with its cover off, and an alarm's light in the dark. */
    private static int security(int t) {
        CarType type = CarType.MIDSIZE_FRAME;
        t = ride(t, 5000, type, DevShowcaseMoving.with(type, "screen_touch", "fuse_relay", "dashcam_dual", "alarm_talking", "immobilizer_chip", "remote_start_long", "locks_deadbolt", "windshield_clear"), 0.5);
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                com.reiko.cars.config.CarsConfig.CAR_THEFT.set(com.reiko.cars.security.Theft.Rule.ANYBODY);
                CustomCar car = CARS.getFirst();
                player.stopRiding();
                player.teleportTo(player.serverLevel(), -3.0, -60.0, 0.5, -90.0F, 10.0F);
                car.setLockCode(com.reiko.cars.key.CarKeys.newCode());
                ItemStack key = com.reiko.cars.key.CarKeys.keyFor(car);
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, key);
                com.reiko.cars.security.Theft.note(car, null, com.reiko.cars.security.Incident.Kind.values()[0]);
                com.reiko.cars.security.Fob.open(player, net.minecraft.world.InteractionHand.MAIN_HAND);
            });
        });
        at(t + 10, mc -> shot(mc, "security_01_fob"));
        at(t + 11, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                CustomCar car = CARS.getFirst();
                car.setOwner(UUID.nameUUIDFromBytes(new byte[] {1}), "Rei");
                car.setLocked(true);
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(com.reiko.cars.registry.ModItems.LOCK_PICKS.get()));
                com.reiko.cars.security.LockPicking.begin(player, car);
            });
        });
        at(t + 24, mc -> shot(mc, "security_02_lock"));
        at(t + 25, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                CustomCar car = CARS.getFirst();
                car.setLocked(false);
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(com.reiko.cars.registry.ModItems.WIRE_STRIPPERS.get()));
                player.startRiding(car, true);
            });
        });
        at(t + 29, mc -> server(mc, com.reiko.cars.security.Hotwiring::begin));
        at(t + 38, mc -> shot(mc, "security_03_wires"));
        at(t + 39, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                CustomCar car = CARS.getFirst();
                player.stopRiding();
                player.getInventory().clearContent();
                car.setLocked(true);
                player.serverLevel().setDayTime(18000);
            });
        });
        at(t + 44, mc -> aim(mc, 0.5, -59.0, 0.0, -2.2, 1.0, -2.6));
        lampShot(t + 60, "security_04_lamp");
        at(t + 100, mc -> aim(mc, 0.5, -59.0, 0.0, -5.2, 1.4, -7.0));
        lampShot(t + 110, "security_04_lamp_far");
        return t + 150;
    }

    /** A picture of the alarm's light when it's lit, whenever that is in the second and a half from {@code t}. */
    private static void lampShot(int t, String name) {
        for (int i = 0; i < 30; i++) {
            at(t + i, mc -> {
                CustomCar car = mc.level.getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(-40, -70, -60, 40, -40, 60)).getFirst();
                if ((mc.level.getGameTime() + (car.getId() & 31)) % 30L == 1L) {
                    shot(mc, name);
                }
            });
        }
    }

    /** Every page, with something on each. */
    private static int big(int t, CarType type, String screen, String name) {
        t = ride(t, 5000, type, DevShowcaseMoving.with(type, screen, "fuse_relay", "dashcam_dual", "alarm_siren", "windshield_clear"), 0.5);
        at(t, mc -> server(mc, player -> {
            CustomCar car = CARS.getFirst();
            for (net.minecraft.world.item.Item disc : new net.minecraft.world.item.Item[] {Items.MUSIC_DISC_CAT, Items.MUSIC_DISC_BLOCKS, Items.MUSIC_DISC_CREATOR, Items.MUSIC_DISC_PIGSTEP, Items.MUSIC_DISC_OTHERSIDE}) {
                car.radioDisc().setItem(0, new ItemStack(disc));
                car.dash().copy(player);
            }
            car.radioDisc().setItem(0, ItemStack.EMPTY);
            car.dash().play(3);
        }));
        at(t + 1, mc -> {
            mc.options.hideGui = false;
            mc.setScreen(new DashBigScreen());
            DevShowcase.hover(mc, 2.0, 2.0);
            if (Waypoints.in(mc.level.dimension()).isEmpty()) {
                Waypoints.add("Home", mc.level.dimension(), new Vec3(-12.0, -60.0, 14.0));
                Waypoints.add("Fishing Spot", mc.level.dimension(), new Vec3(-50.0, -60.0, -30.0));
            }
        });
        t = pages(t + 40, name, 8);
        at(t, mc -> {
            DashClient.show(DashClient.Page.MAP);
            GpsClient.navigate(Component.literal("Lakeside Diner"), mc.level.dimension(), new Vec3(70.0, -60.0, 60.0), false, null, 0xFF4CC38A, "LD");
        });
        at(t + 30, mc -> shot(mc, name + "_way"));
        at(t + 31, mc -> tap(mc, 150.0F, 40.0F));
        at(t + 36, mc -> shot(mc, name + "_picked"));
        at(t + 37, mc -> DashClient.show(DashClient.Page.HOME));
        at(t + 41, mc -> shot(mc, name + "_home_going"));
        at(t + 42, mc -> {
            CustomCar car = DashClient.car();
            DashInbox.phone.accept(new PhonePayload(car.getId(), PhonePayload.RINGING, 0L, false, List.of(new PhonePayload.Party(GWEN, "Gwen", Component.literal("Sport Coupe"), 0x7A3FE0, true))));
        });
        at(t + 46, mc -> shot(mc, name + "_ringing"));
        at(t + 47, mc -> {
            CustomCar car = DashClient.car();
            DashInbox.phone.accept(new PhonePayload(car.getId(), PhonePayload.TALKING, mc.level.getGameTime() - 900L, false, List.of(new PhonePayload.Party(GWEN, "Gwen", Component.literal("Sport Coupe"), 0x7A3FE0, true),
                    new PhonePayload.Party(REI, "Rei", Component.literal("Pickup"), 0xE0803F, false))));
        });
        at(t + 51, mc -> shot(mc, name + "_call"));
        at(t + 52, mc -> {
            DashInbox.text.accept(new PhoneTextPayload("Gwen", Component.literal("I'm by the river, where are you?"), false));
            DashInbox.text.accept(new PhoneTextPayload("Reiko", Component.translatable("dash.reikocars.phone.say.1"), true));
            DashInbox.text.accept(new PhoneTextPayload("Gwen", Component.translatable("dash.reikocars.phone.say.2"), false));
        });
        at(t + 56, mc -> shot(mc, name + "_talk"));
        at(t + 57, mc -> {
            CustomCar car = DashClient.car();
            DashInbox.phone.accept(new PhonePayload(car.getId(), PhonePayload.NOTHING, 0L, false, List.of()));
            DashInbox.contacts.accept(new ContactsPayload(car.getId(), List.of(new ContactsPayload.Contact(GWEN, "Gwen", Component.literal("Sport Coupe"), "RKO 012", 0x7A3FE0, 240, false),
                    new ContactsPayload.Contact(REI, "Rei", Component.literal("Pickup"), "BIG 1", 0xE0803F, 1320, true)), List.of()));
        });
        at(t + 59, mc -> shot(mc, name + "_contacts"));
        at(t + 60, mc -> {
            GpsClient.stop();
            mc.setScreen(null);
        });
        return t + 62;
    }
}
