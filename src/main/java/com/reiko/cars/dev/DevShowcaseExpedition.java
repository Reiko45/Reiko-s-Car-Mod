package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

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
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Tents;
import com.reiko.cars.expedition.JerryCanItem;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** What's for a long trip: ./gradlew runClient -Pshowcase=expedition (or expedition:looks, tents, kinds, near, sleep, river, screens, hero). */
final class DevShowcaseExpedition {
    private static final List<CustomCar> CARS = new ArrayList<>();

    private DevShowcaseExpedition() {
    }

    private static boolean wants(String part) {
        return !DevShowcase.MODE.contains(":") || List.of(DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1).split(",")).contains(part);
    }

    static void script() {
        int t = 20;
        t = wants("looks") ? looks(t) : t;
        t = wants("tents") ? tents(t) : t;
        t = wants("kinds") ? kinds(t) : t;
        t = wants("near") ? near(t) : t;
        t = wants("sleep") ? sleep(t) : t;
        t = wants("river") || wants("banks") ? river(t) : t;
        t = wants("screens") ? screens(t) : t;
        t = wants("hero") ? hero(t) : t;
        at(t + 2, mc -> mc.stop());
    }

    private record Shown(CarType type, Build build, int color) {
        static Shown of(String id) {
            Examples.Wild trip = Examples.trip(id);
            return new Shown(trip.type(), trip.build(), trip.color());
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
                var no = Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part);
                if (no != null) {
                    com.reiko.cars.ReikoCars.LOGGER.warn("Expedition: {} doesn't go on {}: {}", id, type.id(), no.getString());
                    continue;
                }
                build = build.with(slot, Fitted.tight(part).withColor(slot == PartSlot.REAR_BODY ? color : 0xFFFFFF));
            }
            return new Shown(type, build, color);
        }
    }

    private static ItemStack can(Fluid fluid, int buckets) {
        ItemStack can = new ItemStack(ModItems.JERRY_CAN.get());
        JerryCanItem.handler(can).fill(new FluidStack(fluid, buckets * 1000), FluidAction.EXECUTE);
        return can;
    }

    private static Fluid fuel(String id) {
        return BuiltInRegistries.FLUID.get(ResourceLocation.fromNamespaceAndPath("buildcraftreborn", id));
    }

    private static void clear(ServerLevel level) {
        CARS.forEach(CustomCar::discard);
        CARS.clear();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ItemEntity || entity instanceof Villager) {
                entity.discard();
            }
        }
        for (int x = -24; x <= 24; x++) {
            for (int z = -24; z <= 24; z++) {
                level.setBlock(new BlockPos(x, -61, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int y = -60; y < -56; y++) {
                    level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    private static CustomCar put(ServerLevel level, Shown shown, double x, double z, float yaw) {
        CustomCar car = custom(level, shown.type, shown.build, x, z, yaw);
        car.setColor(shown.color);
        car.setCharge(1.0F);
        car.setFuel(car.tankCapacity());
        car.setWater(car.waterCapacity());
        ItemStack[] cans = {can(fuel("fuel_light"), 4), can(Fluids.WATER, 4), can(fuel("fuel_dense"), 4), can(Fluids.EMPTY, 0)};
        for (int i = 0; i < car.trip().canRoom(); i++) {
            car.trip().hang(cans[i]);
        }
        CARS.add(car);
        return car;
    }

    private static int row(int t, long time, double apart, boolean open, Shown... shown) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(time);
                player.stopRiding();
                player.getInventory().clearContent();
                clear(level);
                for (int i = 0; i < shown.length; i++) {
                    CustomCar car = put(level, shown[i], (i - (shown.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.setOwner(player);
                }
            });
        });
        if (open) {
            at(t + 8, mc -> camp(mc, true));
        }
        return t + 1;
    }

    /** Puts everything out that folds, or away again. */
    private static void camp(net.minecraft.client.Minecraft mc, boolean out) {
        server(mc, player -> {
            for (CustomCar car : CARS) {
                for (PartSlot slot : new PartSlot[] {PartSlot.ROOF_EXTRA, PartSlot.DRAWERS}) {
                    boolean is = slot == PartSlot.DRAWERS ? car.trip().isDrawn() : car.trip().isPitched();
                    if (car.build().has(slot) && (slot == PartSlot.DRAWERS || Tents.isTent(car.build().part(slot))) && is != out) {
                        boolean did = slot == PartSlot.DRAWERS ? car.trip().draw(player, out) : car.trip().pitch(player, out);
                        if (!did) {
                            com.reiko.cars.ReikoCars.LOGGER.warn("Expedition: {} won't move on {}", slot.id(), car.carType().id());
                        }
                    }
                }
            }
        });
    }

    private static CustomCar car() {
        return CARS.getFirst();
    }

    /** The finished ones: ready to go, folding out, and out, from each side. */
    private static int looks(int t) {
        for (Examples.Wild trip : Examples.trips()) {
            String name = "expedition_01_" + trip.id();
            t = row(t, 4000, 5.0, false, Shown.of(trip.id()));
            at(t, mc -> aim(mc, 0.6, -58.3, 0.6, 4.0, 1.4, 4.6));
            at(t + 26, mc -> {
                shot(mc, name + "_packed");
                camp(mc, true);
            });
            at(t + 36, mc -> shot(mc, name + "_opening"));
            at(t + 88, mc -> shot(mc, name + "_out"));
            at(t + 89, mc -> aim(mc, 0.8, -58.2, 0.2, 5.0, 1.2, -4.2));
            at(t + 98, mc -> shot(mc, name + "_front"));
            at(t + 99, mc -> aim(mc, 0.2, -58.4, 0.4, -5.0, 2.0, 5.0));
            at(t + 108, mc -> shot(mc, name + "_left"));
            t += 110;
        }
        return t;
    }

    /** Each tent, close up: in at the door, and over the top. */
    private static int tents(int t) {
        for (String id : new String[] {"roofext_tent", "roofext_family", "roofext_hardshell", "roofext_wedge", "roofext_tarp"}) {
            t = row(t, 4000, 5.0, true, Shown.of("adventure_van").with(id, "-drawers"));
            at(t + 8, mc -> aim(mc, 1.0, -56.9, 0.3, 4.2, 0.6, 0.9));
            at(t + 44, mc -> shot(mc, "expedition_02_" + id + "_door"));
            at(t + 45, mc -> aim(mc, 0.6, -56.9, 0.3, -2.4, 3.2, -3.4));
            at(t + 54, mc -> shot(mc, "expedition_02_" + id + "_over"));
            t += 56;
        }
        return t;
    }

    /** On the frames there's no finished one of. */
    private static int kinds(int t) {
        Shown[] all = {
                shown(CarType.MICRO_FRAME, "roofext_tent", "snorkel_drainpipe", "cans_crate", "water_tank_shower", "drawers_chuck"),
                shown(CarType.COMPACT_FRAME, "rear_wagon", "roofext_family", "snorkel_cyclone", "cans_spare", "drawers_slide", "water_tank_shower"),
                shown(CarType.SCHOOL_BUS_FRAME, "roofext_family", "snorkel_tall", "cans_four", "water_tank_steel", "drawers_chef"),
                shown(CarType.MONSTER_FRAME, "rear_bed", "roofext_wedge", "snorkel_stainless", "cans_rear", "water_tank_bladder", "drawers_tools"),
                shown(CarType.DAY_CAB_FRAME, "-sleeper", "roofext_tent", "snorkel_ram", "cans_rear", "water_tank_shower"),
                shown(CarType.CRUISER_FRAME, "roof_hard", "roofext_hardshell", "snorkel_drainpipe", "cans_crate", "water_tank_shower"),
        };
        for (Shown shown : all) {
            String name = "expedition_03_" + shown.type.id();
            double far = shown.type == CarType.SCHOOL_BUS_FRAME || shown.type == CarType.MONSTER_FRAME || shown.type == CarType.DAY_CAB_FRAME ? 1.4 : 1.0;
            t = row(t, 4000, 5.0, true, shown);
            at(t, mc -> aim(mc, 0.4, -58.6, 0.4, 4.6 * far, 1.4, 4.8 * far));
            at(t + 70, mc -> shot(mc, name + "_rear"));
            at(t + 71, mc -> aim(mc, 0.4, -58.4, 0.4, 5.0 * far, 1.4, -4.4 * far));
            at(t + 80, mc -> shot(mc, name + "_front"));
            t += 82;
        }
        return t;
    }

    private static Shown shown(CarType type, String... parts) {
        return new Shown(type, Examples.of(type), Examples.color(type)).with("-roof_extra", "-subwoofer", "-amplifier", "-tow_gear", "-spoiler", "-light_bar", "-cab_lights").with(parts);
    }

    private static void aimAt(net.minecraft.client.Minecraft mc, PartSlot slot, double dx, double dy, double dz) {
        Vec3 at = car().partPosition(slot);
        aim(mc, at.x, at.y, at.z, dx, dy, dz);
    }

    /** Up close: snorkels, racks, tanks and drawers. */
    private static int near(int t) {
        String[][] all = {
                {"overlander", "snorkel_ram", "cans_spare", "water_tank_shower", "drawers_slide"},
                {"desert_rig", "snorkel_cyclone", "cans_four", "water_tank_bladder", "drawers_tools"},
                {"adventure_van", "snorkel_stainless", "cans_rear", "water_tank_steel", "drawers_chef"},
                {"river_runner", "snorkel_tall", "cans_rear", "water_tank_under", "drawers_fridge"},
                {"dirtbag_wagon", "snorkel_drainpipe", "cans_crate", "water_tank_shower", "drawers_chuck"},
        };
        for (String[] each : all) {
            t = row(t, 4000, 5.0, true, Shown.of(each[0]).with("-roof_extra"));
            String name = "expedition_04_";
            at(t + 8, mc -> aimAt(mc, PartSlot.SNORKEL, 2.0, 0.3, -1.6));
            at(t + 40, mc -> shot(mc, name + each[1]));
            at(t + 41, mc -> aimAt(mc, PartSlot.CAN_RACK, 1.4, 0.7, 2.3));
            at(t + 50, mc -> shot(mc, name + each[2] + "_" + each[0]));
            at(t + 51, mc -> aimAt(mc, PartSlot.WATER_TANK, each[3].equals("water_tank_shower") ? -2.0 : -2.6, each[3].equals("water_tank_under") ? -0.05 : 0.6, 1.2));
            at(t + 60, mc -> shot(mc, name + each[3] + "_" + each[0]));
            at(t + 61, mc -> aimAt(mc, PartSlot.DRAWERS, 1.5, 1.2, 2.4));
            at(t + 70, mc -> shot(mc, name + each[4]));
            t += 72;
        }
        return t;
    }

    /** Up the ladder and into bed: what they see, and what everyone else does. */
    private static int sleep(int t) {
        for (String id : new String[] {"overlander", "desert_rig", "adventure_van", "river_runner", "dirtbag_wagon"}) {
            t = row(t, 13500, 5.0, true, Shown.of(id));
            at(t + 30, mc -> server(mc, player -> {
                player.moveTo(car().bedDoor(0));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
                Assembly.act(player, car(), CustomCarActionPayload.USE, PartSlot.ROOF_EXTRA);
            }));
            at(t + 50, mc -> shot(mc, "expedition_05_" + id + "_in_bed"));
            at(t + 51, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            at(t + 60, mc -> shot(mc, "expedition_05_" + id + "_behind"));
            at(t + 61, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> player.stopSleepInBed(true, true));
            });
            t += 66;
        }
        return t;
    }

    /** A river two deep, with a ford down into it and up out of it: along z, from 4 to 17, wide enough to look at. */
    private static void dig(ServerLevel level) {
        for (int x = -24; x <= 24; x++) {
            for (int z = -24; z <= 24; z++) {
                int deep = z < 0 || z > 16 ? 0 : z < 3 || z > 13 ? 1 : 2;
                level.setBlock(new BlockPos(x, -63, z), Blocks.GRAVEL.defaultBlockState(), 2);
                for (int y = 1; y <= 2; y++) {
                    level.setBlock(new BlockPos(x, -60 - y, z), y <= deep ? Blocks.WATER.defaultBlockState() : (deep == 0 ? Blocks.GRASS_BLOCK : Blocks.GRAVEL).defaultBlockState(), 2);
                }
            }
        }
    }

    private static final String[] DRIVES = DevShowcase.MODE.contains("banks") ? new String[0] : new String[] {"snorkel_ram", "-snorkel"};

    /** Through a river, with a snorkel and without one. */
    private static int river(int t) {
        for (String snorkel : DRIVES) {
            String name = "expedition_06_" + (snorkel.startsWith("-") ? "drowned" : "river");
            at(t, mc -> {
                mc.options.hideGui = false;
                server(mc, player -> {
                    ServerLevel level = player.serverLevel();
                    level.setDayTime(4000);
                    player.stopRiding();
                    clear(level);
                    dig(level);
                    player.setGameMode(GameType.SURVIVAL);
                    CustomCar car = put(level, Shown.of("overlander").with(snorkel), 0.5, -7.0, 0.0F);
                    car.setOwner(player);
                    player.startRiding(car, true);
                });
            });
            at(t + 20, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                press(mc, mc.options.keyUp, true);
            });
            for (int i = 1; i <= 8; i++) {
                int n = i;
                at(t + 20 + i * 20, mc -> shot(mc, name + "_" + n));
            }
            at(t + 186, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
            at(t + 196, mc -> {
                shot(mc, name + "_inside");
                press(mc, mc.options.keyUp, false);
                server(mc, player -> {
                    player.stopRiding();
                    player.setGameMode(GameType.CREATIVE);
                    for (int x = -24; x <= 24; x++) {
                        for (int z = -24; z <= 24; z++) {
                            for (int y = -63; y <= -61; y++) {
                                player.serverLevel().setBlock(new BlockPos(x, y, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                            }
                        }
                    }
                });
            });
            t += 200;
        }
        // And from the bank: up to its windows, and still running.
        t = row(t, 4000, 5.0, false);
        at(t, mc -> {
            server(mc, player -> {
                dig(player.serverLevel());
                CustomCar car = put(player.serverLevel(), Shown.of("river_runner"), 0.5, 6.0, 180.0F);
                car.moveTo(0.5, -62.0, 6.0, 180.0F, 0.0F);
                put(player.serverLevel(), Shown.of("overlander"), -5.0, -4.0, 150.0F).setOwner(player);
            });
            aim(mc, 0.6, -59.6, 5.4, 3.9, 1.3, -4.4);
        });
        at(t + 40, mc -> shot(mc, "expedition_06_deep"));
        at(t + 41, mc -> server(mc, player -> {
            for (int x = -24; x <= 24; x++) {
                for (int z = -24; z <= 24; z++) {
                    for (int y = -63; y <= -61; y++) {
                        player.serverLevel().setBlock(new BlockPos(x, y, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                    }
                }
            }
        }));
        return t + 44;
    }

    /** What a hand on each says, the stove in the drawer, a Jerry Can, and the bench's page. */
    private static int screens(int t) {
        t = row(t, 4000, 5.0, true, Shown.of("adventure_van"));
        at(t + 1, mc -> mc.options.hideGui = false);
        PartSlot[] slots = {PartSlot.DRAWERS, PartSlot.CAN_RACK, PartSlot.ROOF_EXTRA};
        double[][] from = {{1.2, 0.9, 1.6}, {0.6, 0.7, 2.0}, {1.3, -1.1, 0.5}};
        for (int i = 0; i < slots.length; i++) {
            PartSlot slot = slots[i];
            double[] way = from[i];
            at(t + 30 + i * 12, mc -> {
                if (slot == PartSlot.DRAWERS) {
                    aimAt(mc, slot, way[0], way[1], way[2]);
                } else {
                    float[] at = slot == PartSlot.ROOF_EXTRA ? Tents.foot(car().layout()) : car().layout().canSpots().getFirst();
                    if (slot == PartSlot.CAN_RACK) { // (it's swung out of the way)
                        org.joml.Vector3f out = car().layout().rackLeaf().pose(what -> 1.0F).transformPosition(new org.joml.Vector3f(at[0], at[1] + 3.0F, at[2]));
                        at = new float[] {out.x, out.y, out.z};
                    } else {
                        at = Tents.reaches(car().layout()).get(24); // (from beside its ladder, up at its door)
                    }
                    Vec3 to = PartPicker.toWorld(car(), at);
                    aim(mc, to.x, to.y, to.z, way[0], way[1], way[2]);
                }
            });
            at(t + 40 + i * 12, mc -> shot(mc, "expedition_07_hand_" + slot.id()));
        }
        t += 40 + slots.length * 12;
        at(t, mc -> {
            aimAt(mc, PartSlot.DRAWERS, 0.9, 0.9, 1.9);
            DevShowcase.hold(mc, can(Fluids.WATER, 2));
        });
        at(t + 12, mc -> {
            shot(mc, "expedition_07_hand_can");
            server(mc, player -> {
                car().home().kitchen().items().setItem(0, new ItemStack(Items.COD, 5));
                car().home().kitchen().items().setItem(1, new ItemStack(Items.POTATO, 8));
                car().home().kitchen().items().setItem(com.reiko.cars.home.Kitchen.FUEL, new ItemStack(Items.COAL, 8));
                for (ItemStack stack : new ItemStack[] {can(fuel("fuel_light"), 3), can(fuel("fuel_dense"), 4), new ItemStack(ModItems.JERRY_CAN.get())}) {
                    player.getInventory().add(stack);
                }
                Assembly.act(player, car(), CustomCarActionPayload.USE, PartSlot.DRAWERS);
            });
        });
        at(t + 60, mc -> shot(mc, "expedition_07_stove"));
        BlockPos bench = new BlockPos(2, -60, 3);
        at(t + 61, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                clear(player.serverLevel());
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH));
            });
        });
        at(t + 66, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 80, mc -> press(mc, mc.options.keyUse, true));
        at(t + 82, mc -> press(mc, mc.options.keyUse, false));
        t += 90;
        for (String id : new String[] {"roofext_wedge", "snorkel_tall", "drawers_chef"}) {
            at(t, mc -> {
                DevShowcase.showPart(mc, id, PartKind.Group.EXPEDITION, Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12, mc -> shot(mc, "expedition_08_bench_" + id));
            t += 14;
        }
        at(t, mc -> {
            mc.setScreen(null);
            server(mc, player -> player.setGameMode(GameType.CREATIVE));
        });
        return t + 4;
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

    private static void stand(ServerLevel level, Vec3 at, float yaw, VillagerProfession work) {
        Villager villager = EntityType.VILLAGER.create(level);
        villager.moveTo(at.x, at.y, at.z, yaw, 0.0F);
        villager.setYBodyRot(yaw);
        villager.setYHeadRot(yaw);
        villager.setNoAi(true);
        villager.setVillagerData(villager.getVillagerData().setProfession(work));
        level.addFreshEntity(villager);
    }

    /** A camp by a lake as the sun goes down: three of them round a fire. */
    private static int hero(int t) {
        t = row(t, 12300, 5.0, false);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -24; x <= 24; x++) {
                for (int z = -24; z <= 24; z++) {
                    double far = Math.hypot(x + 2, z - 3);
                    if (far < 9.0 && Math.floorMod(x * 7 + z * 13 + x * z, 5) != 0) {
                        level.setBlock(new BlockPos(x, -61, z), (far < 6.0 ? Blocks.COARSE_DIRT : Blocks.PODZOL).defaultBlockState(), 2);
                    }
                    if (z < -11 + (x * x) % 3) {
                        level.setBlock(new BlockPos(x, -61, z), Blocks.WATER.defaultBlockState(), 2);
                    }
                }
            }
            for (int[] tree : new int[][] {{-12, -8}, {-15, -3}, {-12, 3}, {-15, 8}, {13, -8}, {16, -2}, {14, 4}, {-9, -9}, {9, -10}}) {
                spruce(level, tree[0], tree[1], 6 + Math.floorMod(tree[0] * 3 + tree[1], 4));
            }
            put(level, Shown.of("overlander"), -5.2, -1.0, 205.0F).setOwner(player);
            put(level, Shown.of("desert_rig"), 0.6, -4.2, 180.0F).setOwner(player);
            put(level, Shown.of("dirtbag_wagon"), 7.0, -1.6, 150.0F).setOwner(player);
            level.setBlockAndUpdate(new BlockPos(0, -60, 3), Blocks.CAMPFIRE.defaultBlockState());
            level.setBlockAndUpdate(new BlockPos(2, -60, 4), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.Z));
            stand(level, new Vec3(-1.4, -60.0, 2.4), -70.0F, VillagerProfession.CARTOGRAPHER);
            stand(level, new Vec3(2.0, -60.0, 1.6), 50.0F, VillagerProfession.FISHERMAN);
        }));
        at(t + 8, mc -> {
            camp(mc, true);
            aim(mc, 0.6, -58.5, -0.6, 0.6, 1.7, 9.4);
        });
        at(t + 60, mc -> shot(mc, "expedition_09_camp"));
        at(t + 61, mc -> aim(mc, -3.6, -58.2, 0.0, 3.0, 0.9, 5.4));
        at(t + 70, mc -> shot(mc, "expedition_09_overlander"));
        at(t + 71, mc -> aim(mc, 0.9, -58.4, -3.4, 1.6, 0.9, 5.6));
        at(t + 80, mc -> shot(mc, "expedition_09_desert_rig"));
        return t + 82;
    }
}
