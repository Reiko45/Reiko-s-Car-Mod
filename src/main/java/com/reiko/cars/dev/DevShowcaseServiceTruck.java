package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.spawned;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Trucks that bring the workshop along: ./gradlew runClient -Pshowcase=servicetruck (or servicetruck:looks, near, crane, engine, hook, screens, night, hero). */
final class DevShowcaseServiceTruck {
    private static final List<CarEntity> CARS = new ArrayList<>();

    private DevShowcaseServiceTruck() {
    }

    private static boolean wants(String part) {
        return !DevShowcase.MODE.contains(":") || List.of(DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1).split(",")).contains(part);
    }

    static void script() {
        int t = 60;
        t = wants("looks") ? looks(t) : t;
        t = wants("near") ? near(t) : t;
        t = wants("crane") ? crane(t) : t;
        t = wants("engine") ? engine(t) : t;
        t = wants("hook") ? hook(t) : t;
        t = wants("screens") ? screens(t) : t;
        t = wants("night") ? night(t) : t;
        t = wants("hero") ? hero(t) : t;
        at(t + 2, mc -> mc.stop());
    }

    private record Shown(CarType type, Build build, int color) {
        static Shown of(String id) {
            Examples.Wild truck = Examples.service(id);
            return new Shown(truck.type(), truck.build(), truck.color());
        }

        /** With {@code parts} on it instead of what's there ("-slot" takes something off). */
        Shown with(String... parts) {
            Build build = this.build;
            for (String id : parts) {
                if (id.startsWith("-")) {
                    build = build.without(PartSlot.valueOf(id.substring(1).toUpperCase(java.util.Locale.ROOT)));
                    continue;
                }
                CustomPart part = CustomParts.get(id);
                PartSlot slot = PartSlot.of(part.kind()).getFirst();
                Component no = Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part);
                if (no != null) {
                    com.reiko.cars.ReikoCars.LOGGER.warn("Service truck: {} doesn't go on {}: {}", id, type.id(), no.getString());
                    continue;
                }
                build = build.with(slot, Fitted.tight(part).withColor(slot == PartSlot.REAR_BODY ? color : 0xFFFFFF));
            }
            return new Shown(type, build, color);
        }
    }

    private static void clear(ServerLevel level) {
        CARS.forEach(CarEntity::discard);
        CARS.clear();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ItemEntity || entity instanceof CarEntity) {
                entity.discard();
            }
        }
        for (int x = -20; x <= 20; x++) {
            for (int z = -20; z <= 20; z++) {
                level.setBlock(new BlockPos(x, -61, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int y = -60; y < -56; y++) {
                    level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static CustomCar put(net.minecraft.server.level.ServerPlayer player, Shown shown, double x, double z, float yaw) {
        CustomCar car = custom(player.serverLevel(), shown.type, shown.build, x, z, yaw);
        car.setColor(shown.color);
        car.setCharge(1.0F);
        car.setFuel(car.tankCapacity());
        car.setOwner(player);
        CARS.add(car);
        return car;
    }

    private static int scene(int t, long time, java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> what) {
        at(t, mc -> {
            mc.setScreen(null);
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(time);
                player.stopRiding();
                player.getInventory().clearContent();
                player.setGameMode(GameType.CREATIVE);
                clear(player.serverLevel());
                what.accept(player);
            });
        });
        return t + 1;
    }

    /** Puts everything out that folds. */
    private static void spread(Minecraft mc) {
        server(mc, player -> {
            for (CarEntity car : CARS) {
                if (car instanceof CustomCar truck && truck.workshop().isShop()) {
                    if (!truck.workshop().isOpen()) {
                        truck.workshop().use(player, PartSlot.REAR_BODY, true);
                    }
                    truck.workshop().fold(player, true);
                    truck.workshop().light(player, true);
                    if (truck.workshop().blows() == 0) {
                        truck.workshop().run(player, true);
                    }
                }
            }
        });
    }

    private static CustomCar truck() {
        return (CustomCar) CARS.getFirst();
    }

    private static void aimAt(Minecraft mc, PartSlot slot, double dx, double dy, double dz) {
        Vec3 at = truck().partPosition(slot);
        aim(mc, at.x, at.y, at.z, dx, dy, dz);
    }

    /** The finished ones: packed up, and with everything out, from all round. */
    private static int looks(int t) {
        for (Examples.Wild truck : Examples.service()) {
            String name = "servicetruck_01_" + truck.id();
            double far = truck.type() == CarType.PICKUP_FRAME ? 1.0 : 1.3;
            t = scene(t, 4000, player -> put(player, Shown.of(truck.id()), 0.5, 0.5, 180.0F));
            at(t, mc -> aim(mc, 0.6, -58.7, 1.0, 4.4 * far, 1.6, 4.2 * far));
            at(t + 26, mc -> {
                shot(mc, name + "_packed");
                spread(mc);
            });
            at(t + 70, mc -> shot(mc, name + "_out"));
            at(t + 71, mc -> aim(mc, 0.4, -58.7, 1.0, -4.6 * far, 2.2, 3.6 * far));
            at(t + 80, mc -> shot(mc, name + "_left"));
            at(t + 81, mc -> aim(mc, 0.5, -58.8, 0.0, 4.4 * far, 1.0, -4.4 * far));
            at(t + 90, mc -> shot(mc, name + "_front"));
            at(t + 91, mc -> aim(mc, 0.5, -58.6, 2.0, 0.2, 3.4, 3.8 * far));
            at(t + 100, mc -> shot(mc, name + "_behind"));
            t += 102;
        }
        return t;
    }

    /** Every part up close, on the pickup or the hauler. */
    private static int near(int t) {
        String[][] all = {
                {"service_truck", "crane_davit", "partsdrawer_bins", "shoppower_rotary", "fluids_fuel", "worklight_balloon", "workbench_machinist"},
                {"service_truck", "crane_telescopic", "partsdrawer_wall", "shoppower_combo", "fluids_lube", "worklight_mast", "workbench_fold"},
                {"field_mechanic", "crane_electric", "partsdrawer_chest", "shoppower_welder", "fluids_both", "worklight_scene", "workbench_fold"},
        };
        for (String[] each : all) {
            t = scene(t, 4000, player -> put(player, Shown.of(each[0]).with(java.util.Arrays.copyOfRange(each, 1, each.length)), 0.5, 0.5, 180.0F));
            String name = "servicetruck_02_";
            at(t + 8, DevShowcaseServiceTruck::spread);
            PartSlot[] slots = {PartSlot.CRANE, PartSlot.PARTS_DRAWERS, PartSlot.SHOP_POWER, PartSlot.FLUIDS, PartSlot.WORK_LIGHT, PartSlot.WORKBENCH};
            for (int i = 0; i < slots.length; i++) {
                PartSlot slot = slots[i];
                String id = each[i + 1];
                boolean left = i == 1 || i == 3;
                at(t + 40 + i * 10, mc -> aimAt(mc, slot, left ? -1.6 : 1.6, 1.2, 1.6));
                at(t + 49 + i * 10, mc -> shot(mc, name + id));
            }
            t += 102;
        }
        return t;
    }

    /** Each crane with what it can lift, from both sides. */
    private static int crane(int t) {
        String[][] all = {{"service_truck", "sedan"}, {"night_shift", "heavy_pickup"}, {"field_mechanic", "delivery_van"}};
        for (String[] each : all) {
            String name = "servicetruck_03_" + each[0];
            t = scene(t, 4000, player -> {
                CustomCar truck = put(player, Shown.of(each[0]), 0.5, 0.5, 180.0F);
                CarType type = CarType.valueOf(each[1].toUpperCase(java.util.Locale.ROOT));
                CARS.add(spawned(player.serverLevel(), type, 0.5 + truck.across() / 2.0 + type.width / 2.0 + 0.5, 0.5 + truck.length() * 0.45, 180.0F, 0.5));
            });
            at(t + 10, mc -> server(mc, player -> {
                Component no = truck().workshop().crane.refusalToLift(player, CARS.get(1));
                if (no != null) {
                    com.reiko.cars.ReikoCars.LOGGER.warn("Service truck: {} won't lift the {}: {}", each[0], each[1], no.getString());
                } else {
                    truck().workshop().crane.lift(player, CARS.get(1));
                }
            }));
            at(t + 10, mc -> aim(mc, 2.0, -58.4, 1.6, 5.2, 1.8, 6.4));
            at(t + 30, mc -> shot(mc, name + "_swinging"));
            at(t + 110, mc -> shot(mc, name + "_up"));
            at(t + 111, mc -> aim(mc, 1.8, -58.2, 1.0, 2.4, 1.6, -7.6));
            at(t + 120, mc -> shot(mc, name + "_up_front"));
            at(t + 121, mc -> aim(mc, 1.4, -58.2, 1.6, -5.6, 3.4, 5.0));
            at(t + 130, mc -> shot(mc, name + "_up_left"));
            t += 132;
        }
        return t;
    }

    /** An engine on the end of each: let go of, and in somebody's hand. */
    private static int engine(int t) {
        String[] all = {"service_truck", "shade_tree", "field_mechanic"};
        for (String each : all) {
            String name = "servicetruck_04_" + each;
            t = scene(t, 4000, player -> {
                put(player, Shown.of(each), 0.5, 0.5, 180.0F);
                player.getInventory().setItem(0, new ItemStack(ModItems.customPart(CustomParts.get("engine_v8"))));
                player.getInventory().selected = 0;
            });
            at(t + 6, mc -> mc.player.getInventory().selected = 0);
            at(t + 10, mc -> aimAt(mc, PartSlot.CRANE, 2.6, 0.9, 2.2));
            at(t + 16, mc -> server(mc, player -> truck().workshop().use(player, PartSlot.CRANE, false)));
            at(t + 80, mc -> shot(mc, name + "_engine"));
            at(t + 81, mc -> server(mc, player -> truck().workshop().use(player, PartSlot.CRANE, false)));
            at(t + 82, mc -> aim(mc, 1.4, -58.8, 2.2, 1.6, 1.2, 5.0));
            at(t + 120, mc -> shot(mc, name + "_engine_far"));
            t += 122;
        }
        return t;
    }

    /** Has whoever's looking stand at x and z, on their feet, and look at {@code at}. */
    private static void stand(Minecraft mc, Vec3 at, double x, double z) {
        aim(mc, at.x, at.y, at.z, x - at.x, -58.38 - at.y, z - at.z);
    }

    private static void click(int t) {
        at(t, mc -> press(mc, mc.options.keyUse, true));
        at(t + 1, mc -> press(mc, mc.options.keyUse, false));
    }

    /** With its hook in hand, what's beside the crosshair, and what a right click does. */
    private static int hook(int t) {
        String name = "servicetruck_05_";
        t = scene(t, 4000, player -> {
            put(player, Shown.of("service_truck"), 0.5, 0.5, 180.0F);
            CARS.add(spawned(player.serverLevel(), CarType.SEDAN, 3.3, 3.0, 180.0F, 0.5));
            player.setGameMode(GameType.SURVIVAL);
        });
        at(t + 4, mc -> mc.options.hideGui = false);
        at(t + 10, mc -> stand(mc, truck().workshop().crane.post().add(0.0, -0.2, 0.0), 0.4, 4.4));
        at(t + 24, mc -> shot(mc, name + "a_on_the_crane"));
        click(t + 26);
        at(t + 50, mc -> shot(mc, name + "b_taken"));
        at(t + 51, mc -> stand(mc, new Vec3(3.3, -59.1, 4.4), 3.0, 7.0));
        at(t + 70, mc -> shot(mc, name + "c_at_the_car"));
        click(t + 71);
        at(t + 82, mc -> stand(mc, new Vec3(2.6, -58.6, 3.0), 4.8, 9.6));
        at(t + 130, mc -> shot(mc, name + "d_lifting"));
        at(t + 131, mc -> stand(mc, truck().workshop().crane.post().add(0.0, -0.2, 0.0), 0.4, 4.4));
        at(t + 140, mc -> shot(mc, name + "e_prompt"));
        t += 142;
        // And an engine out of a car it's been unbolted in.
        t = scene(t, 4000, player -> {
            put(player, Shown.of("shade_tree"), 0.5, 0.5, 180.0F);
            CustomCar car = custom(player.serverLevel(), CarType.CRUISER_FRAME, Examples.of(CarType.CRUISER_FRAME).without(PartSlot.HOOD).without(PartSlot.EXHAUST).without(PartSlot.DRIVETRAIN), 2.9, 4.6, 180.0F);
            car.setBuild(car.build().with(PartSlot.ENGINE, car.build().get(PartSlot.ENGINE).withBolts(0)));
            car.setOwner(player);
            CARS.add(car);
            player.setGameMode(GameType.SURVIVAL);
        });
        at(t + 4, mc -> mc.options.hideGui = false);
        at(t + 10, mc -> stand(mc, truck().workshop().crane.post().add(0.0, -0.2, 0.0), 0.0, 4.2));
        click(t + 26);
        at(t + 36, mc -> stand(mc, ((CustomCar) CARS.get(1)).partPosition(PartSlot.ENGINE), 3.5, 0.3));
        at(t + 70, mc -> shot(mc, name + "f_engine"));
        click(t + 71);
        at(t + 100, mc -> shot(mc, name + "g_after"));
        at(t + 101, mc -> {
            aim(mc, 2.2, -58.6, 2.6, 2.6, 1.0, -3.4);
            mc.options.hideGui = true;
        });
        at(t + 122, mc -> shot(mc, name + "h_out"));
        return t + 124;
    }

    private static void open(Minecraft mc, PartSlot slot, boolean other) {
        server(mc, player -> truck().workshop().use(player, slot, other));
    }

    /** The drawers, the bench, repairs by the road, and the parts on the Parts Bench. */
    private static int screens(int t) {
        String name = "servicetruck_06_";
        t = scene(t, 4000, player -> {
            CustomCar truck = put(player, Shown.of("field_mechanic"), 0.5, 0.5, 180.0F);
            CARS.add(spawned(player.serverLevel(), CarType.SEDAN, 4.4, 2.6, 180.0F, 0.5));
            CARS.get(1).setCondition(CARS.get(1).condition().with(com.reiko.cars.car.CarCondition.Part.BODY, 0.45F).with(com.reiko.cars.car.CarCondition.Part.OIL, 0.3F));
            player.setGameMode(GameType.SURVIVAL);
            String[] ids = {"engine_v8", "turbo_twin", "intake_cold_air", "radiator_large", "battery_heavy", "alternator_high", "tire_sport", "tire_mud", "rim_mesh", "rim_steel", "brake_sport", "lights_led",
                    "hood_scoop", "door_plain", "mirror_door", "bumper_front_steel", "seat_race", "wheel_sport", "dash_digital", "horn_train", "exhaust_dual", "spoiler_gt"};
            for (String id : ids) {
                truck.workshop().stash(new ItemStack(ModItems.customPart(CustomParts.get(id)), 1 + id.length() % 3));
            }
            for (ItemStack stack : new ItemStack[] {new ItemStack(Items.IRON_INGOT, 64), new ItemStack(Items.IRON_BLOCK, 24), new ItemStack(Items.REDSTONE, 40), new ItemStack(Items.GLASS_PANE, 16),
                    new ItemStack(Items.CHAIN, 12), new ItemStack(Items.COPPER_INGOT, 48), new ItemStack(ModItems.CAR_WRENCH.get()), new ItemStack(Items.BREAD, 9)}) {
                truck.workshop().stash(stack);
            }
            player.getInventory().setItem(12, new ItemStack(ModItems.customPart(CustomParts.get("engine_i4"))));
            player.getInventory().setItem(13, new ItemStack(Items.APPLE, 5));
            truck.workshop().fold(player, true);
        });
        at(t, mc -> aim(mc, 1.4, -58.6, 1.6, 3.0, 0.9, 3.0));
        at(t + 20, mc -> open(mc, PartSlot.PARTS_DRAWERS, false));
        at(t + 50, mc -> shot(mc, name + "drawers"));
        at(t + 51, mc -> mc.player.closeContainer());
        at(t + 54, mc -> open(mc, PartSlot.WORKBENCH, false));
        at(t + 100, mc -> shot(mc, name + "bench")); // (the frames' pictures take a moment)
        t += 50;
        String[] ids = {"rear_service", "crane_knuckle", "shoppower_combo"};
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            at(t + 51 + i * 14, mc -> {
                DevShowcase.showPart(mc, id, PartKind.Group.WORKSHOP, Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 63 + i * 14, mc -> shot(mc, name + "parts_" + id));
        }
        t += 44;
        at(t + 51, mc -> mc.player.closeContainer());
        at(t + 54, mc -> open(mc, PartSlot.SHOP_POWER, false));
        at(t + 64, mc -> open(mc, PartSlot.SHOP_POWER, false));
        at(t + 78, mc -> shot(mc, name + "repairs"));
        at(t + 79, mc -> mc.player.closeContainer());
        t += 84;
        at(t, mc -> {
            mc.setScreen(null);
            server(mc, player -> player.setGameMode(GameType.CREATIVE));
        });
        return t + 4;
    }

    /** What the work lights light, each sort of them. */
    private static int night(int t) {
        for (String id : new String[] {"service_truck", "field_mechanic", "shade_tree"}) {
            t = scene(t, 18000, player -> {
                put(player, Shown.of(id), 0.5, 0.5, 180.0F);
                CARS.add(spawned(player.serverLevel(), CarType.SEDAN, 4.2, 4.0, 200.0F, 0.5));
            });
            at(t + 8, DevShowcaseServiceTruck::spread);
            at(t + 10, mc -> aim(mc, 1.6, -58.7, 1.6, 3.4, 1.9, 5.2));
            at(t + 60, mc -> shot(mc, "servicetruck_07_" + id));
            t += 62;
        }
        return t;
    }

    /** A breakdown on the road as the sun goes down: the big truck with a car on its hook, and the old one come to look. */
    private static int hero(int t) {
        t = scene(t, 10600, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -20; x <= 20; x++) {
                for (int z = -3; z <= 5; z++) {
                    level.setBlock(new BlockPos(x, -61, z), (z == 1 && Math.floorMod(x, 5) < 3 ? Blocks.YELLOW_CONCRETE : z == -3 || z == 5 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.GRAY_CONCRETE).defaultBlockState(), 2);
                }
            }
            put(player, Shown.of("field_mechanic"), 0.5, -1.0, 90.0F);
            CARS.add(spawned(level, CarType.SPORTS_CAR, 2.6, 2.4, 90.0F, 0.5));
            put(player, Shown.of("shade_tree"), 8.4, -0.4, 100.0F);
        });
        at(t + 8, mc -> {
            spread(mc);
            server(mc, player -> truck().workshop().crane.lift(player, CARS.get(1)));
            aim(mc, 1.5, -58.2, 0.7, -3.6, 1.3, 5.2);
        });
        at(t + 110, mc -> shot(mc, "servicetruck_08_breakdown"));
        at(t + 111, mc -> aim(mc, 2.2, -58.2, 0.8, 2.6, 0.9, 5.4));
        at(t + 134, mc -> shot(mc, "servicetruck_08_on_the_hook"));
        return t + 136;
    }
}
