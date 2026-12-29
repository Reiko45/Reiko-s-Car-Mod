package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.ReikoCarsClient;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;

/** Emergency and work vehicles: ./gradlew runClient -Pshowcase=emergency (or emergency:looks, night, gun, patients, radar, tow, dash, screens, hero, fire). */
final class DevShowcaseEmergency {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final List<Entity> OTHERS = new ArrayList<>();

    private DevShowcaseEmergency() {
    }

    private static Examples.Wild[] named(String... ids) {
        return Arrays.stream(ids).map(Examples::duty).toArray(Examples.Wild[]::new);
    }

    /** Those cars side by side on concrete, facing the camera's side (north). */
    private static int row(int t, long time, double apart, Examples.Wild... cars) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(70);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.stopRiding();
                level.setDayTime(time);
                level.getServer().setDifficulty(net.minecraft.world.Difficulty.EASY, true);
                player.getInventory().clearContent();
                OTHERS.forEach(Entity::discard);
                OTHERS.clear();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -28; x <= 28; x++) {
                    for (int z = -20; z <= 24; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < cars.length; i++) {
                    CustomCar car = custom(level, cars[i].type(), cars[i].build(), (i - (cars.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setColor(cars[i].color());
                    car.setWater(car.waterCapacity());
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static void lit(int t, boolean on) {
        at(t, mc -> server(mc, player -> CARS.forEach(car -> { if (car.isBarLit() != on) { car.switchLightBar(player); } })));
    }

    static void script() {
        String only = DevShowcase.MODE.contains(":") ? DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1) : "";
        int t = 20;
        if (only.isEmpty() || only.contains("looks")) {
            t = looks(t, named("patrol_car", "county_cruiser", "prison_van"), 5.0, "police");
            t = looks(t, named("fire_engine", "brush_truck", "ambulance"), 5.5, "fire");
            t = looks(t, named("wrecker", "rotator", "rollback"), 6.5, "tow");
        }
        if (only.isEmpty() || only.contains("night")) {
            t = night(t, named("patrol_car", "county_cruiser", "prison_van"), 5.0, "police");
            t = night(t, named("fire_engine", "brush_truck", "ambulance"), 5.5, "fire");
            t = night(t, named("wrecker", "rotator", "rollback"), 6.5, "tow");
        }
        if (only.isEmpty() || only.contains("gun")) {
            t = gun(t);
        }
        if (only.isEmpty() || only.contains("patients")) {
            t = patients(t);
        }
        if (only.isEmpty() || only.contains("dash")) {
            t = dash(t);
        }
        if (only.isEmpty() || only.contains("tow")) {
            t = tow(t);
        }
        if (only.isEmpty() || only.contains("radar")) {
            t = radar(t);
        }
        if (only.isEmpty() || only.contains("screens")) {
            t = screens(t);
        }
        if (only.isEmpty() || only.contains("hero")) {
            t = hero(t);
        }
        if (only.isEmpty() || only.contains("fire")) {
            t = fire(t);
        }
        at(t + 5, Minecraft::stop);
    }

    /** By day, each by itself: from the front, the side and behind. */
    private static int looks(int t, Examples.Wild[] cars, double apart, String name) {
        t = row(t, 5000, 14.0, cars);
        at(t, mc -> aim(mc, 0.0, -59.0, 0.5, -4.0, 3.5, -11.0));
        t += 14;
        for (int i = 0; i < cars.length; i++) {
            double x = (i - (cars.length - 1) / 2.0) * 14.0;
            double far = i > 0 && name.equals("tow") ? 1.75 : name.equals("police") ? 1.15 : 1.4;
            String id = cars[i].id();
            at(t, mc -> {
                mc.options.fov().set(38);
                aim(mc, x, -59.1, 0.5, -3.6 * far, 1.8 * far, -4.6 * far);
            });
            at(t + 9, mc -> shot(mc, "duty_02_" + id + "_front"));
            at(t + 10, mc -> aim(mc, x, -59.1, 0.5, 3.6 * far, 1.9 * far, 4.8 * far));
            at(t + 16, mc -> shot(mc, "duty_02_" + id + "_back"));
            at(t + 17, mc -> aim(mc, x, -59.1, 0.5, 6.0 * far, 0.9 * far, 0.0));
            at(t + 23, mc -> shot(mc, "duty_02_" + id + "_side"));
            t += 24;
        }
        return t;
    }

    /** By night, with everything flashing: a few moments a few ticks apart. */
    private static int night(int t, Examples.Wild[] cars, double apart, String name) {
        t = row(t, 18000, apart, cars);
        lit(t + 2, true);
        at(t, mc -> aim(mc, 0.0, -59.0, 0.5, -4.0, 3.5, -11.0));
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 30 + i * 4, mc -> shot(mc, "duty_03_" + name + "_night_" + n));
        }
        at(t + 40, mc -> aim(mc, 0.0, -59.0, 0.5, 4.0, 3.5, 12.0));
        at(t + 50, mc -> shot(mc, "duty_03_" + name + "_night_back"));
        return t + 52;
    }

    /** The fire engine and the brush truck, putting out a fire. */
    private static int gun(int t) {
        for (String id : new String[] {"fire_engine", "brush_truck"}) {
            t = row(t, 13200, 6.0, named(id));
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                for (int x = -3; x <= 3; x++) {
                    for (int y = 0; y < 4; y++) {
                        level.setBlockAndUpdate(new BlockPos(x, -60 + y, -16), Blocks.OAK_PLANKS.defaultBlockState());
                    }
                    level.setBlockAndUpdate(new BlockPos(x, -61, -15), Blocks.NETHERRACK.defaultBlockState());
                    level.setBlockAndUpdate(new BlockPos(x, -60, -15), Blocks.FIRE.defaultBlockState());
                    level.setBlockAndUpdate(new BlockPos(x, -56, -16), Blocks.NETHERRACK.defaultBlockState());
                    level.setBlockAndUpdate(new BlockPos(x, -55, -16), Blocks.FIRE.defaultBlockState());
                }
                CARS.getFirst().switchLightBar(player);
                player.startRiding(CARS.getFirst(), true);
            }));
            at(t + 14, mc -> DevShowcase.turnHead(mc, 180.0F, -4.0F));
            at(t + 16, mc -> press(mc, ReikoCarsClient.HITCH, true));
            at(t + 18, mc -> press(mc, ReikoCarsClient.HITCH, false));
            at(t + 22, mc -> {
                mc.options.hideGui = false;
                press(mc, mc.options.keyAttack, true);
            });
            at(t + 40, mc -> shot(mc, "duty_04_" + id + "_seat"));
            at(t + 41, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                DevShowcase.turnHead(mc, 180.0F, 4.0F);
            });
            at(t + 56, mc -> shot(mc, "duty_04_" + id + "_behind"));
            at(t + 57, mc -> DevShowcase.turnHead(mc, 130.0F, -6.0F));
            at(t + 78, mc -> shot(mc, "duty_04_" + id + "_side"));
            at(t + 79, mc -> press(mc, mc.options.keyAttack, false));
            at(t + 80, mc -> server(mc, player -> {
                for (BlockPos pos : BlockPos.betweenClosed(-3, -60, -16, 3, -54, -15)) {
                    player.serverLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                }
            }));
            t += 84;
        }
        return t;
    }

    /** Somebody on the stretcher, in the box and in a wagon; and somebody in the cell. */
    private static int patients(int t) {
        Examples.Wild pickup = new Examples.Wild("pickup", CarType.PICKUP_FRAME, 0xF1F2EE, DevShowcaseMoving.with(CarType.PICKUP_FRAME, "rescue_stretcher", "lightbar_vee",
                "graphics_rescue"), com.reiko.cars.wiring.Wiring.NONE);
        Examples.Wild cell = new Examples.Wild("cell", CarType.PICKUP_FRAME, 0x17191D, DevShowcaseMoving.with(CarType.PICKUP_FRAME, "rescue_cell", "lightbar_patrol",
                "graphics_police"), com.reiko.cars.wiring.Wiring.NONE);
        Examples.Wild[] cars = {Examples.duty("ambulance"), pickup, Examples.duty("prison_van"), cell};
        t = row(t, 5000, 6.0, cars);
        List<EntityType<? extends Mob>> who = List.of(EntityType.VILLAGER, EntityType.VILLAGER, EntityType.PILLAGER, EntityType.PILLAGER);
        at(t + 2, mc -> server(mc, player -> {
            for (int i = 0; i < CARS.size(); i++) {
                Mob mob = who.get(i).create(player.serverLevel());
                mob.moveTo(CARS.get(i).getX(), -60.0, CARS.get(i).getZ() + 5.0, 0.0F, 0.0F);
                mob.setPersistenceRequired();
                player.serverLevel().addFreshEntity(mob);
                OTHERS.add(mob);
                CARS.get(i).duty().patients.load(mob, null);
                CARS.get(i).openings().show(com.reiko.cars.custom.Leaf.Opens.TRUNK, true);
            }
        }));
        at(t + 3, mc -> aim(mc, 0.0, -58.9, 1.5, 4.0, 4.0, 13.0));
        at(t + 26, mc -> shot(mc, "duty_05_patients"));
        t += 27;
        for (int i = 0; i < cars.length; i++) {
            double x = (i - 1.5) * 6.0;
            int n = i;
            at(t, mc -> aim(mc, x, -58.8, 1.5, 0.8, 1.9, 3.6));
            at(t + 6, mc -> shot(mc, "duty_05_patient_" + n + "_back"));
            at(t + 7, mc -> aim(mc, x, -58.8, 1.5, 2.2, 1.7, 1.4));
            at(t + 13, mc -> shot(mc, "duty_05_patient_" + n + "_side"));
            t += 14;
        }
        // And lying on it.
        at(t, mc -> server(mc, player -> {
            Entity patient = OTHERS.get(1);
            patient.stopRiding();
            patient.discard();
        }));
        at(t + 2, mc -> server(mc, player -> CARS.get(1).duty().patients.load(player, player)));
        at(t + 16, mc -> {
            mc.options.hideGui = false;
            shot(mc, "duty_05_lying_down");
        });
        at(t + 18, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(t + 24, mc -> shot(mc, "duty_05_lying_down_out"));
        at(t + 25, mc -> server(mc, player -> player.stopRiding()));
        return t + 30;
    }

    /** What's on the dashboard and the screen: at the wheel, with the lights, the siren, the radar and the gauges. */
    private static int dash(int t) {
        for (String id : new String[] {"patrol_car", "county_cruiser", "fire_engine", "ambulance", "rotator"}) {
            t = row(t, 5000, 6.0, named(id));
            at(t, mc -> server(mc, player -> {
                CustomCar ahead = custom(player.serverLevel(), CarType.SPORT_FRAME, Examples.of(CarType.SPORT_FRAME), 0.0, -14.0, 180.0F);
                OTHERS.add(ahead);
                CARS.getFirst().switchLightBar(player);
                CARS.getFirst().duty().setSiren(true);
                player.startRiding(CARS.getFirst(), true);
            }));
            at(t + 8, mc -> {
                mc.options.hideGui = false;
                DevShowcase.turnHead(mc, 180.0F, 12.0F);
            });
            at(t + 26, mc -> shot(mc, "duty_06_" + id + "_seat"));
            t += 28;
        }
        return t;
    }

    /** Each tow truck with something behind it, or on it: a car, a hauler, and a sports car on its way up the deck. */
    private static int tow(int t) {
        String[] trucks = {"wrecker", "rotator", "rollback"};
        CarType[] loads = {CarType.MIDSIZE_FRAME, CarType.HAULER_FRAME, CarType.SPORT_FRAME};
        t = row(t, 5000, 14.0, named(trucks));
        at(t + 2, mc -> server(mc, player -> {
            for (int i = 0; i < 3; i++) {
                CustomCar truck = CARS.get(i);
                net.minecraft.world.phys.Vec3 at = com.reiko.cars.tow.Towing.pickupPoint(truck);
                CustomCar load = custom(player.serverLevel(), loads[i], Examples.of(loads[i]), at.x, at.z + com.reiko.cars.tow.Towing.frontAxle(loads[i]), 180.0F);
                OTHERS.add(load);
            }
        }));
        for (int i = 0; i < 3; i++) {
            int n = i;
            double x = (i - 1) * 14.0;
            at(t + 8, mc -> server(mc, player -> {
                CustomCar truck = CARS.get(n);
                player.startRiding(truck, true);
                com.reiko.cars.tow.Towing.use(player, truck);
                player.stopRiding();
            }));
            at(t + 9, mc -> {
                mc.options.fov().set(45);
                aim(mc, x, -59.0, 3.0, 7.0, 3.0, 5.5);
            });
            for (int k = 0; k < (n == 2 ? 4 : 1); k++) {
                int m = k;
                at(t + 20 + k * 14, mc -> shot(mc, "duty_07_" + trucks[n] + "_" + m));
            }
            t += n == 2 ? 66 : 24;
        }
        return t;
    }

    /** At the wheel of the patrol car, with somebody going by in a hurry. */
    private static int radar(int t) {
        t = row(t, 5000, 6.0, named("patrol_car"));
        at(t, mc -> server(mc, player -> {
            CustomCar ahead = custom(player.serverLevel(), CarType.SPORT_FRAME, Examples.of(CarType.SPORT_FRAME), 2.8, 11.0, 180.0F);
            ahead.setColor(0xD8341E);
            OTHERS.add(ahead);
            CARS.getFirst().switchLightBar(player);
            player.startRiding(CARS.getFirst(), true);
        }));
        at(t + 8, mc -> {
            mc.options.hideGui = false;
            DevShowcase.turnHead(mc, 180.0F, 9.0F);
            mc.gui.setOverlayMessage(net.minecraft.network.chat.Component.empty(), false); // (how to get out)
        });
        for (int i = 0; i < 24; i++) {
            at(t + 18 + i, mc -> server(mc, player -> {
                Entity ahead = OTHERS.getFirst();
                ahead.moveTo(ahead.getX(), ahead.getY(), ahead.getZ() - 1.3, 180.0F, 0.0F);
            }));
        }
        for (int i = 0; i < 4; i++) {
            int n = i;
            at(t + 34 + i * 2, mc -> shot(mc, "duty_08_radar_" + n));
        }
        at(t + 44, mc -> server(mc, player -> player.stopRiding()));
        return t + 46;
    }

    /** The Parts Bench's Emergency page, a kit in the inventory, and a siren on the wiring screen. */
    private static int screens(int t) {
        BlockPos bench = new BlockPos(2, -60, 3);
        t = row(t, 5000, 6.0);
        at(t + 1, mc -> server(mc, player -> {
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            player.serverLevel().setBlockAndUpdate(bench, com.reiko.cars.registry.ModBlocks.PARTS_BENCH.get().defaultBlockState()
                    .setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, net.minecraft.core.Direction.NORTH));
            for (com.reiko.cars.emergency.KitItem.Kit kit : com.reiko.cars.emergency.KitItem.Kit.values()) {
                player.getInventory().add(new net.minecraft.world.item.ItemStack(com.reiko.cars.registry.ModItems.DUTY_KITS.get(kit).get()));
            }
            player.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 64));
        }));
        at(t + 3, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 16, mc -> {
            mc.options.hideGui = false;
            press(mc, mc.options.keyUse, true);
        });
        at(t + 18, mc -> press(mc, mc.options.keyUse, false));
        String[] parts = {"lightbar_patrol", "gun_deck", "rear_ambulance", "tow_rotator", "graphics_police"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + 24 + i * 12, mc -> {
                DevShowcase.showPart(mc, id, com.reiko.cars.custom.PartKind.Group.EMERGENCY, com.reiko.cars.custom.Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 34 + i * 12, mc -> shot(mc, "duty_09_bench_" + id));
        }
        t += 26 + parts.length * 12;
        at(t, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        for (int i = 0; i < 4; i++) {
            int n = i;
            at(t + 2 + i * 5, mc -> {
                if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen screen) {
                    DevShowcase.hover(mc, screen.getGuiLeft() + 16 + n * 18, screen.getGuiTop() + 150);
                }
            });
            at(t + 6 + i * 5, mc -> shot(mc, "duty_09_kit_" + n));
        }
        at(t + 24, mc -> mc.setScreen(null));
        t = row(t + 25, 5000, 6.0, new Examples.Wild("wired", CarType.PICKUP_FRAME, 0xF1F2EE, DevShowcaseMoving.with(CarType.PICKUP_FRAME, "fuse_blade", "switches_rocker",
                "siren_electronic", "lightbar_patrol", "graphics_police"), com.reiko.cars.wiring.Wiring.NONE));
        at(t + 2, mc -> server(mc, player -> CARS.getFirst().setWiring(com.reiko.cars.wiring.WiringWork.suggest(CARS.getFirst()))));
        at(t + 12, mc -> {
            mc.options.hideGui = false;
            com.reiko.cars.client.wiring.WiringScreen.open(mc.level.getEntitiesOfClass(CustomCar.class, mc.player.getBoundingBox().inflate(40.0)).getFirst());
            DevShowcase.hover(mc, 2.0, 2.0);
        });
        at(t + 18, mc -> shot(mc, "duty_09_wiring"));
        at(t + 19, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                player.serverLevel().setBlockAndUpdate(bench, Blocks.AIR.defaultBlockState());
                player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            });
        });
        return t + 22;
    }

    /** All nine together, by day and by night. */
    private static int hero(int t) {
        t = row(t, 1500, 5.4, named("rollback", "rotator", "fire_engine", "ambulance", "wrecker"));
        at(t, mc -> {
            mc.options.fov().set(46);
            aim(mc, -1.0, -59.7, -4.0, -8.4, 4.4, -15.8);
            server(mc, player -> {
                Examples.Wild[] front = named("brush_truck", "prison_van", "county_cruiser", "patrol_car");
                for (int i = 0; i < front.length; i++) {
                    CustomCar car = custom(player.serverLevel(), front[i].type(), front[i].build(), (i - 1.5) * 5.0, -9.0, 180.0F);
                    car.setColor(front[i].color());
                    CARS.add(car);
                }
            });
        });
        at(t + 60, mc -> shot(mc, "duty_10_nine_day"));
        at(t + 61, mc -> server(mc, player -> player.serverLevel().setDayTime(13400)));
        lit(t + 61, true);
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 80 + i * 4, mc -> shot(mc, "duty_10_nine_night_" + n));
        }
        return t + 92;
    }

    /** A house on fire, with everyone there. */
    private static int fire(int t) {
        t = row(t, 13000, 7.0, named("patrol_car", "ambulance", "fire_engine"));
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -4; x <= 4; x++) {
                for (int y = 0; y < 5; y++) {
                    for (int z = -21; z <= -16; z++) {
                        boolean edge = Math.abs(x) == 4 || z == -21 || z == -16 || y == 4;
                        boolean window = z == -16 && (Math.abs(x) == 2) && (y == 1 || y == 2);
                        boolean door = z == -16 && x == 0 && y < 2;
                        if (edge && !window && !door) {
                            level.setBlockAndUpdate(new BlockPos(x + 7, -60 + y, z), (y == 4 ? Blocks.NETHERRACK : Math.abs(x) == 4 && z == -16 ? Blocks.OAK_LOG
                                    : Blocks.OAK_PLANKS).defaultBlockState());
                        }
                        if (y == 0 && !edge) {
                            level.setBlockAndUpdate(new BlockPos(x + 7, -61, z), Blocks.NETHERRACK.defaultBlockState());
                            level.setBlock(new BlockPos(x + 7, -60, z), Blocks.FIRE.defaultBlockState(), 2);
                        }
                    }
                }
            }
            for (int x = -4; x <= 4; x++) {
                for (int z = -21; z <= -16; z++) {
                    if ((x + z) % 3 != 0) {
                        level.setBlock(new BlockPos(x + 7, -55, z), Blocks.FIRE.defaultBlockState(), 2);
                    }
                }
            }
            CARS.forEach(car -> car.switchLightBar(player));
            CARS.get(1).openings().show(com.reiko.cars.custom.Leaf.Opens.TRUNK, true);
            player.startRiding(CARS.get(2), true);
        }));
        // (Seen by somebody else: from the seat, and from behind it, the truck's own cab hides its water.)
        double[][] from = {{21.5, -58.8, -9.5, 6.0, -57.6, -7.6}, {17.0, -57.6, 8.5, 4.6, -56.9, -7.0}};
        at(t + 2, mc -> server(mc, player -> {
            for (double[] at : from) {
                net.minecraft.world.entity.decoration.ArmorStand eyes = EntityType.ARMOR_STAND.create(player.serverLevel());
                eyes.moveTo(at[0], at[1] - eyes.getEyeHeight(), at[2]);
                eyes.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, new net.minecraft.world.phys.Vec3(at[3], at[4], at[5]));
                eyes.setYBodyRot(eyes.getYRot());
                eyes.setInvisible(true);
                eyes.setNoGravity(true);
                player.serverLevel().addFreshEntity(eyes);
                OTHERS.add(eyes);
            }
        }));
        at(t + 14, mc -> DevShowcase.turnHead(mc, 180.0F, -4.0F));
        at(t + 16, mc -> press(mc, ReikoCarsClient.HITCH, true));
        at(t + 18, mc -> press(mc, ReikoCarsClient.HITCH, false));
        at(t + 22, mc -> press(mc, mc.options.keyAttack, true));
        for (int i = 0; i < from.length; i++) {
            int n = i;
            at(t + 26 + i * 16, mc -> {
                mc.options.fov().set(n == 0 ? 58 : 44);
                mc.setCameraEntity(mc.level.getEntity(OTHERS.get(n).getId()));
            });
            at(t + 38 + i * 16, mc -> shot(mc, "duty_10_fire_" + n));
        }
        at(t + 58, mc -> {
            press(mc, mc.options.keyAttack, false);
            mc.setCameraEntity(mc.player);
        });
        return t + 60;
    }
}
