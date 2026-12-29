package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.home.Home;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Campers and food trucks: ./gradlew runClient -Pshowcase=campers (or campers:looks, parts, inside, screens, sleep, night, customers, kinds, road, hero). */
final class DevShowcaseCampers {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseCampers() {
    }

    private record Shown(CarType type, Build build, int color) {
        static Shown of(Examples.Wild home) {
            return new Shown(home.type(), home.build(), home.color());
        }
    }

    /** Something to eat, and what it costs. */
    static void stock(Home home, CustomCar car) {
        ItemLike[] food = {ModItems.BURGER, ModItems.FRIES, ModItems.HOT_DOG, ModItems.COFFEE, ModItems.DONUT, ModItems.TACO, ModItems.PIZZA_SLICE, ModItems.FISH_AND_CHIPS, Items.CAKE};
        int[] prices = {850, 350, 500, 300, 250, 600, 450, 975, 1200};
        for (int i = 0; i < Math.min(food.length, home.most()); i++) {
            car.bed().setItem(i, new ItemStack(food[i], food[i] == Items.CAKE ? 1 : 12 + i));
            home.price(new ItemStack(food[i]), prices[i]);
        }
    }

    private static int row(int t, long time, double apart, boolean open, Shown... shown) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(time);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(60.0)).forEach(net.minecraft.world.entity.Entity::discard);
                for (int x = -20; x <= 20; x++) {
                    for (int z = -14; z <= 14; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRASS_BLOCK.defaultBlockState());
                    }
                }
                for (int i = 0; i < shown.length; i++) {
                    CustomCar car = custom(level, shown[i].type, shown[i].build, (i - (shown.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setColor(shown[i].color);
                    CARS.add(car);
                    car.setOwner(player);
                    if (open) {
                        open(player, car);
                    }
                }
            });
        });
        return t + 1;
    }

    private static void open(ServerPlayer player, CustomCar car) {
        if (car.home().has(PartSlot.COUNTER)) {
            stock(car.home(), car);
            car.home().serve(player, true);
        }
        if (car.home().has(PartSlot.AWNING)) {
            car.home().camp(player, true);
        }
    }

    private static boolean wants(String part) {
        return !DevShowcase.MODE.contains(":") || List.of(DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1).split(",")).contains(part);
    }

    static void script() {
        int t = 20;
        t = wants("looks") ? looks(t) : t;
        t = wants("parts") ? parts(t) : t;
        t = wants("inside") ? inside(t) : t;
        t = wants("screens") ? screens(t) : t;
        t = wants("sleep") ? sleep(t) : t;
        t = wants("night") ? night(t) : t;
        t = wants("customers") ? customers(t) : t;
        t = wants("kinds") ? kinds(t) : t;
        t = wants("road") ? road(t) : t;
        t = wants("hero") ? hero(t) : t;
        at(t + 2, mc -> mc.stop());
    }

    /** What's lit when it's open, after dark. */
    private static int night(int t) {
        for (String id : new String[] {"taco_truck", "burger_bus", "skoolie", "truck_camper"}) {
            boolean left = Examples.home(id).build().has(PartSlot.AWNING);
            t = row(t, 15500, 5.0, true, Shown.of(Examples.home(id)));
            at(t + 1, mc -> aim(mc, 0.0, -58.7, 1.0, left ? -4.4 : 4.4, 0.8, left ? 2.6 : -2.6));
            at(t + 40, mc -> shot(mc, "campers_06_" + id + "_night"));
            t += 42;
        }
        return t;
    }

    /** Villagers who've smelled something. */
    private static int customers(int t) {
        t = row(t, 4000, 5.0, true, Shown.of(Examples.home("taco_truck")));
        at(t + 1, mc -> {
            aim(mc, 1.6, -59.0, 1.2, 4.6, 1.2, -2.8);
            server(mc, player -> {
                for (int i = 0; i < 3; i++) {
                    Villager villager = EntityType.VILLAGER.create(player.serverLevel());
                    villager.moveTo(6.0 + i * 1.5, -60.0, 3.0 + i, 90.0F, 0.0F);
                    player.serverLevel().addFreshEntity(villager);
                }
                car().home().customers().hurry();
            });
        });
        for (int i = 1; i <= 4; i++) {
            int n = i;
            at(t + i * 40, mc -> {
                shot(mc, "campers_07_customers_" + n);
                server(mc, player -> car().home().customers().hurry());
            });
        }
        at(t + 162, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(60.0)).forEach(Villager::discard)));
        return t + 164;
    }

    private static Shown with(String id, String... parts) {
        Examples.Wild home = Examples.home(id);
        return new Shown(home.type(), with(home.build(), home.type(), home.color(), parts), home.color());
    }

    private static Shown with(CarType type, String... parts) {
        return new Shown(type, with(Examples.of(type), type, Examples.color(type), parts), Examples.color(type));
    }

    /** {@code parts} go on instead of what's there ("-slot" takes something off). */
    private static Build with(Build build, CarType type, int color, String... parts) {
        for (String id : parts) {
            if (id.startsWith("-")) {
                build = build.without(PartSlot.valueOf(id.substring(1).toUpperCase(java.util.Locale.ROOT)));
                continue;
            }
            var part = com.reiko.cars.custom.CustomParts.get(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (com.reiko.cars.custom.FrameKind.of(type).has(slot)) {
                    var no = Assembly.refusal(com.reiko.cars.custom.FrameKind.of(type), build.without(slot), slot, part);
                    if (no != null) {
                        com.reiko.cars.ReikoCars.LOGGER.warn("Campers: {} doesn't go on {}: {}", id, type.id(), no.getString());
                    }
                    build = build.with(slot, com.reiko.cars.custom.Fitted.tight(part).withColor(color));
                }
            }
        }
        return build;
    }

    /** The rest of the parts, on the rest of the frames: from each side, and from inside. */
    private static int kinds(int t) {
        Shown[] all = {
                with(CarType.MONSTER_FRAME, "-roof_extra", "-spoiler", "rear_camper", "bed_captain", "kitchen_smoker", "awning_lights"),
                with(CarType.DAY_CAB_FRAME, "-sleeper", "-tow_gear", "rear_foodbox", "kitchen_pizza", "counter_hatch", "menu_chalk", "cupboards_shelves", "roofext_pizza"),
                with(CarType.COACH_FRAME, "-roof_extra", "bed_bunks", "kitchen_smoker", "nook_workbench", "cupboards_fridge", "awning_tiki", "counter_hatch", "menu_lit"),
                with("camper_van", "rear_wagon", "bed_captain", "kitchen_full", "cupboards_steel", "counter_glass", "menu_neon", "roofext_donut"),
                with(CarType.PICKUP_FRAME, "-roof_extra", "-spoiler", "rear_foodbox", "kitchen_fryer", "counter_wood", "menu_lit", "cupboards_shelves", "roofext_cone"),
                with(CarType.VAN_FRAME, "-roof_extra", "rear_foodbox", "kitchen_fryer", "counter_awning", "menu_neon", "cupboards_steel", "bed_platform", "roofext_fish"),
                with("skoolie", "-roof_extra", "bed_canopy", "kitchen_griddle", "nook_dinette", "counter_awning", "menu_chalk", "cupboards_wood", "roofext_hot_dog"),
        };
        for (int i = 0; i < all.length; i++) {
            Shown shown = all[i];
            boolean big = shown.type.id().contains("coach") || shown.type.id().contains("bus") || shown.type.id().contains("day_cab");
            double far = big ? 1.35 : 1.0;
            String name = "campers_08_" + i + "_" + shown.type.id();
            t = row(t, 4000, 5.0, true, shown);
            at(t, mc -> aim(mc, 0.0, -58.4, 1.0, 5.4 * far, 1.2, -3.0 * far));
            at(t + 34, mc -> shot(mc, name + "_right"));
            at(t + 35, mc -> aim(mc, 0.0, -58.4, 1.0, -5.4 * far, 1.6, 4.4 * far));
            at(t + 44, mc -> shot(mc, name + "_left"));
            at(t + 45, mc -> {
                CustomCar car = car();
                Vec3 front = car.home().spots("home_front").getFirst();
                double back = 0.5 + (car.frame().tail - 3.0) / 16.0;
                aim(mc, 0.0, front.y + 0.9, front.z, 0.0, 0.55, back - front.z);
            });
            at(t + 54, mc -> shot(mc, name + "_inside"));
            t += 56;
        }
        return t;
    }

    /** A row of food trucks at lunch, and a camp at sundown. */
    private static int hero(int t) {
        t = scene(t, 11600, 180.0F, new double[] {-6.6, 0.0, 7.2}, "taco_truck", "coffee_van", "burger_bus");
        at(t + 1, mc -> {
            aim(mc, 0.8, -58.8, -0.7, 9.8, 1.5, -2.6);
            server(mc, player -> {
                for (int i = 0; i < 3; i++) {
                    Vec3 at = CARS.get(i).home().spots("customer").getFirst();
                    for (int n = 0; n < 1 + i % 2; n++) {
                        stand(player.serverLevel(), at.add(0.3 + n * 0.5, 0.0, i == 0 ? -0.7 : n * 1.0 + 0.4), 90.0F, i + n);
                    }
                }
            });
        });
        at(t + 50, mc -> shot(mc, "campers_10_food_trucks"));
        at(t + 51, mc -> aim(mc, 0.9, -58.6, CARS.getFirst().getZ() + 0.5, 3.5, 0.4, 2.3));
        at(t + 60, mc -> shot(mc, "campers_11_taco_truck"));
        t = scene(t + 61, 12700, 0.0F, new double[] {-3.4, 3.6}, "camper_van", "skoolie");
        at(t + 1, mc -> {
            aim(mc, 1.4, -59.0, -0.4, 6.6, 1.0, -4.2);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setBlockAndUpdate(new BlockPos(5, -60, 1), Blocks.CAMPFIRE.defaultBlockState());
                stand(level, new Vec3(4.4, -60.0, 3.4), 200.0F, 1);
                stand(level, new Vec3(6.4, -60.0, 3.2), 150.0F, 3);
            });
        });
        at(t + 50, mc -> shot(mc, "campers_12_camp"));
        at(t + 51, mc -> {
            CustomCar bus = CARS.getLast();
            Vec3 front = bus.home().spots("home_front").getFirst();
            Vec3 back = bus.partPosition(PartSlot.BED);
            Vec3 eye = front.add(0.0, 1.25, 0.0).add(front.subtract(back).normalize().multiply(0.4, 0.0, 0.4));
            Vec3 way = eye.subtract(back.add(0.0, 0.2, 0.0));
            aim(mc, back.x, back.y + 0.2, back.z, way.x + 0.25, way.y, way.z);
        });
        at(t + 60, mc -> shot(mc, "campers_13_inside"));
        at(t + 61, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(60.0)).forEach(Villager::discard)));
        return t + 63;
    }

    /** {@code ids} parked nose to tail along the edge of a clearing, all open. */
    private static int scene(int t, long time, float yaw, double[] at, String... ids) {
        t = row(t, time, 5.0, false);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(60.0)).forEach(Villager::discard);
            for (int x = -3; x <= 9; x++) {
                for (int z = -14; z <= 14; z++) {
                    if ((x * 7 + z * 13 + x * z) % 5 != 0 || x > 1 && x < 6) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), (yaw == 0.0F ? Blocks.COARSE_DIRT : Blocks.GRAVEL).defaultBlockState());
                    }
                }
            }
            for (int[] tree : new int[][] {{-7, -13}, {-10, -8}, {-6, -3}, {-9, 1}, {-7, 6}, {-10, 10}, {-6, 14}, {-13, -4}, {-14, 5}}) {
                spruce(level, tree[0], tree[1], 5 + Math.floorMod(tree[0] * 3 + tree[1], 4));
            }
            for (int i = 0; i < ids.length; i++) {
                Examples.Wild home = Examples.home(ids[i]);
                CustomCar car = custom(level, home.type(), home.build(), 0.0, at[i], yaw);
                car.setColor(home.color());
                CARS.add(car);
                car.setOwner(player);
                open(player, car);
            }
        }));
        return t + 1;
    }

    private static void spruce(ServerLevel level, int x, int z, int high) {
        for (int y = 0; y < high; y++) {
            int reach = y < 1 ? 0 : y == high - 1 ? 1 : (high - y) % 2 == 0 ? 2 : 1;
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= reach) {
                        level.setBlock(new BlockPos(x + dx, -60 + y, z + dz), (dx == 0 && dz == 0 ? Blocks.SPRUCE_LOG : Blocks.SPRUCE_LEAVES).defaultBlockState(), 2);
                    }
                }
            }
        }
        level.setBlock(new BlockPos(x, -60 + high, z), Blocks.SPRUCE_LEAVES.defaultBlockState(), 2);
    }

    private static final List<net.minecraft.world.entity.npc.VillagerProfession> WORK = List.of(net.minecraft.world.entity.npc.VillagerProfession.FARMER,
            net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN, net.minecraft.world.entity.npc.VillagerProfession.MASON, net.minecraft.world.entity.npc.VillagerProfession.SHEPHERD);

    private static Villager stand(ServerLevel level, Vec3 at, float yaw, int who) {
        Villager villager = EntityType.VILLAGER.create(level);
        villager.moveTo(at.x, at.y, at.z, yaw, 0.0F);
        villager.setYBodyRot(yaw);
        villager.setYHeadRot(yaw);
        villager.setNoAi(true);
        villager.setVillagerData(villager.getVillagerData().setProfession(WORK.get(who % WORK.size())));
        level.addFreshEntity(villager);
        return villager;
    }

    /** At the table in a bus, on the move. */
    private static int road(int t) {
        t = row(t, 4000, 5.0, false, Shown.of(Examples.home("burger_bus")));
        at(t + 1, mc -> server(mc, player -> {
            for (int i = 0; i < car().seatCount(); i++) {
                Villager villager = EntityType.VILLAGER.create(player.serverLevel());
                villager.moveTo(3.0, -60.0, 3.0, 90.0F, 0.0F);
                player.serverLevel().addFreshEntity(villager);
                villager.startRiding(car(), true);
            }
        }));
        at(t + 2, mc -> {
            Vec3 front = car().home().spots("home_front").getFirst();
            aim(mc, -0.5, front.y + 0.8, front.z + 2.3, 1.2, 0.5, -1.6);
        });
        at(t + 24, mc -> {
            shot(mc, "campers_09_booth");
            Vec3 front = car().home().spots("home_front").getFirst();
            aim(mc, -0.5, front.y + 0.8, front.z + 2.3, 1.2, 0.5, 1.6);
        });
        at(t + 34, mc -> {
            shot(mc, "campers_09_booth_back");
            server(mc, player -> player.serverLevel().getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(60.0)).forEach(Villager::discard));
        });
        return t + 40;
    }

    /** The finished ones: shut, then open, from the customers' side and from the campers'. */
    private static int looks(int t) {
        List<Examples.Wild> homes = Examples.homes();
        for (int i = 0; i < homes.size(); i++) {
            Examples.Wild home = homes.get(i);
            boolean big = home.type() == CarType.SCHOOL_BUS_FRAME || home.type() == CarType.COACH_FRAME;
            double far = big ? 1.5 : 1.0;
            String name = "campers_01_" + home.id();
            t = row(t, 4000, 5.0, false, Shown.of(home));
            at(t, mc -> aim(mc, 0.0, -58.6, 0.8, 5.6 * far, 1.6, -5.0 * far));
            at(t + 26, mc -> {
                shot(mc, name + "_shut");
                server(mc, player -> open(player, CARS.getFirst()));
            });
            at(t + 32, mc -> shot(mc, name + "_opening"));
            at(t + 56, mc -> shot(mc, name + "_open"));
            at(t + 57, mc -> aim(mc, 0.0, -58.6, 0.8, -6.2 * far, 2.0, 5.6 * far));
            at(t + 70, mc -> shot(mc, name + "_left"));
            t += 72;
        }
        return t;
    }

    /** Up close: the counter, the menu, and the camp. */
    private static int parts(int t) {
        for (Examples.Wild home : Examples.homes()) {
            t = row(t, 4000, 5.0, true, Shown.of(home));
            String name = "campers_02_" + home.id();
            at(t + 2, mc -> {
                List<Vec3> at = CARS.getFirst().home().spots(home.build().has(PartSlot.COUNTER) ? "customer" : "home_front");
                Vec3 to = at.isEmpty() ? Vec3.ZERO : at.getFirst();
                aim(mc, 0.6, -58.7, to.z + 0.4, home.build().has(PartSlot.COUNTER) ? 2.7 : -4.6, home.build().has(PartSlot.COUNTER) ? 0.5 : 0.1, home.build().has(PartSlot.COUNTER) ? 0.5 : 0.4);
            });
            at(t + 40, mc -> shot(mc, name + "_near"));
            t += 42;
        }
        return t;
    }

    /** From between the seats, looking back; and from the bed, looking forward. */
    private static int inside(int t) {
        for (Examples.Wild home : Examples.homes()) {
            t = row(t, 4000, 5.0, true, Shown.of(home));
            String name = "campers_03_" + home.id();
            at(t + 2, mc -> {
                CustomCar car = CARS.getFirst();
                double front = car.home().spots("home_front").getFirst().z;
                double floor = car.home().spots("home_front").getFirst().y;
                boolean box = home.id().equals("taco_truck") || home.id().equals("truck_camper");
                if (box) { // (there's a wall behind the cab: from its back doors, then)
                    aim(mc, 0.0, floor + 0.75, front, 0.0, 0.35, home.id().equals("taco_truck") ? 1.75 : 1.3);
                } else {
                    aim(mc, 0.0, floor + 0.7, front + 3.0, 0.0, 0.45, -3.2);
                }
            });
            at(t + 34, mc -> shot(mc, name + "_back"));
            at(t + 35, mc -> {
                CustomCar car = CARS.getFirst();
                Vec3 front = car.home().spots("home_front").getFirst();
                Vec3 kitchen = car.home().has(PartSlot.KITCHEN) ? car.partPosition(PartSlot.KITCHEN) : front;
                aim(mc, kitchen.x, kitchen.y - 0.1, kitchen.z, 1.0, 0.5, 0.9);
            });
            at(t + 46, mc -> shot(mc, name + "_kitchen"));
            t += 48;
        }
        return t;
    }

    /** The two screens, both sides of the second. */
    private static int screens(int t) {
        t = row(t, 4000, 5.0, true, Shown.of(Examples.home("burger_bus")));
        at(t + 1, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.6, -58.7, 0.0, 3.0, 0.0, 0.0);
            server(mc, player -> {
                CustomCar car = CARS.getFirst();
                car.bed().setItem(20, new ItemStack(Items.COD, 32));
                car.bed().setItem(21, new ItemStack(Items.POTATO, 40));
                car.bed().setItem(22, new ItemStack(Items.COAL, 20));
                car.bed().setItem(24, new ItemStack(Items.COOKED_SALMON, 9));
                car.bed().setItem(25, new ItemStack(Items.APPLE, 9));
                car.home().mind(true);
                car.home().kitchen().items().setItem(12, new ItemStack(Items.COAL, 8));
            });
        });
        at(t + 24, mc -> server(mc, player -> car().home().use(player, PartSlot.CUPBOARDS, false)));
        at(t + 90, mc -> shot(mc, "campers_04_home"));
        at(t + 91, mc -> {
            if (mc.screen != null) {
                mc.screen.mouseScrolled(0, 0, 0, -1);
            }
        });
        at(t + 96, mc -> shot(mc, "campers_04_home_page_2"));
        at(t + 97, mc -> server(mc, player -> car().home().use(player, PartSlot.COUNTER, false)));
        at(t + 110, mc -> shot(mc, "campers_04_prices"));
        at(t + 111, mc -> server(mc, player -> {
            player.closeContainer();
            car().setOwner(new java.util.UUID(1, 2), "Gus");
        }));
        t += 120;
        return t;
    }

    private static CustomCar car() {
        return CARS.getFirst();
    }

    /** Into bed in the back. */
    private static int sleep(int t) {
        for (String id : new String[] {"camper_van", "skoolie", "truck_camper"}) {
            t = row(t, 13500, 5.0, false, Shown.of(Examples.home(id)));
            at(t + 20, mc -> server(mc, player -> {
                player.moveTo(car().bedDoor());
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 400, 0, false, false));
                Assembly.act(player, car(), CustomCarActionPayload.USE, PartSlot.BED);
            }));
            at(t + 40, mc -> shot(mc, "campers_05_" + id + "_in_bed"));
            at(t + 41, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            at(t + 50, mc -> shot(mc, "campers_05_" + id + "_behind"));
            at(t + 51, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> player.stopSleepInBed(true, true));
            });
            t += 56;
        }
        return t;
    }
}
