package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.electric.ElectricDrive;
import com.reiko.cars.electric.HomeChargerBlock;
import com.reiko.cars.electric.HomeChargerBlockEntity;
import com.reiko.cars.electric.HomeChargerMenu;
import com.reiko.cars.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Electric and hybrid builds: ./gradlew runClient -Pshowcase=electric (or electric:bare, packs, cars, motors, charger, ports, dyno, screen, gauges, bench). */
final class DevShowcaseElectric {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final BlockPos HOME = new BlockPos(-3, -59, 5);
    private static final BlockPos FAST = new BlockPos(3, -59, 5);

    private DevShowcaseElectric() {
    }

    /** {@code build} with {@code parts} in it too, as many of a module as there's room for; "-slot" takes something out. */
    static Build with(Build build, String... parts) {
        for (String id : parts) {
            if (id.startsWith("-")) {
                build = build.without(PartSlot.valueOf(id.substring(1).toUpperCase(java.util.Locale.ROOT)));
                continue;
            }
            CustomPart part = CustomParts.get(id);
            Fitted fitted = part.isBlock() ? Engines.stock(part, Grade.STOCK) : Fitted.tight(part);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (part.kind() != PartKind.PACK_MODULE || PartSlot.MODULES.indexOf(slot) < build.part(PartSlot.FUEL_TANK).stat("modules")) {
                    build = build.with(slot, fitted);
                }
            }
        }
        return build;
    }

    /** What makes the car for {@code type} go, and what it rolls on, with no body over it. */
    private static Build bare(CarType type, String... parts) {
        Build whole = Examples.of(type);
        Build build = Build.EMPTY;
        for (PartSlot slot : whole.slots()) {
            if (slot.kind.group == PartKind.Group.MECHANICAL || slot.kind.group == PartKind.Group.WHEELS) {
                build = build.with(slot, whole.get(slot));
            }
        }
        return with(build, parts);
    }

    private static int row(int t, long time, CarType[] types, Build[] builds, double apart) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(70);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.stopRiding();
                level.setDayTime(time);
                player.getInventory().clearContent();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -20; x <= 20; x++) {
                    for (int z = -30; z <= 18; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (BlockPos pos : BlockPos.betweenClosed(-7, -60, 5, 7, -56, 6)) { // the garage's wall
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                }
                for (int i = 0; i < types.length; i++) {
                    CustomCar car = custom(level, types[i], builds[i], (i - (types.length - 1) / 2.0) * apart, 0.5, 180.0F);
                    car.electricDrive().setReserve(car.electricDrive().capacity() * 0.7);
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static final String[] ENGINE_BITS = {"-intake", "-ignition", "-alternator", "-battery", "-fuel_pump", "-exhaust"};

    private static String[] electric(String... parts) {
        List<String> all = new ArrayList<>(List.of(ENGINE_BITS));
        all.addAll(List.of(parts));
        return all.toArray(String[]::new);
    }

    private static int bare(int t) {
        CarType[] types = {CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.OFF_ROAD_FRAME, CarType.MIDSIZE_FRAME, CarType.COMPACT_FRAME, CarType.CRUISER_FRAME};
        Build[] builds = {
                bare(types[0], electric("block_electric", "transmission_single", "pack_tray", "module_nickel", "bms_basic", "cooler_fan", "port_home")),
                bare(types[1], electric("block_electric_dual", "transmission_single", "pack_skateboard", "module_race", "bms_race", "cooler_chiller", "port_ring")),
                bare(types[2], electric("block_electric_dual", "transmission_single", "pack_floor", "module_iron", "bms_smart", "cooler_plate", "port_fast", "generator_twin")),
                bare(types[3], "drive_front", "assist_axle", "hybrid_plugin", "port_home"),
                bare(types[4], "drive_front", "assist_hubs", "hybrid_nickel", "alternator_hybrid"),
                bare(types[5], "assist_flywheel", "hybrid_capacitor")};
        t = row(t, 5000, types, builds, 4.6);
        at(t, mc -> aim(mc, 0.0, -59.6, 0.5, -4.0, 6.0, -12.0));
        at(t + 24, mc -> shot(mc, "electric_01_bare"));
        for (int i = 0; i < types.length; i++) {
            double x = (i - 2.5) * 4.6;
            int n = i;
            at(t + 25 + i * 18, mc -> aim(mc, x, -59.5, 0.5, -1.7, 2.9, -2.6));
            at(t + 33 + i * 18, mc -> shot(mc, "electric_01_bare_" + n + "_a"));
            at(t + 34 + i * 18, mc -> aim(mc, x, -59.5, 0.8, 1.7, 2.3, 3.0));
            at(t + 42 + i * 18, mc -> shot(mc, "electric_01_bare_" + n + "_b"));
        }
        return t + 135;
    }

    /** Every sort of case, with a different module in each place. */
    private static int packs(int t) {
        String[] cases = {"pack_tray", "pack_skateboard", "pack_floor", "pack_floor"};
        String[] sorts = {"module_lead", "module_nickel", "module_iron", "module_lithium", "module_race", "module_solid"};
        CarType[] types = {CarType.MIDSIZE_FRAME, CarType.MIDSIZE_FRAME, CarType.MIDSIZE_FRAME, CarType.MIDSIZE_FRAME};
        String[] coolers = {"cooler_fan", "cooler_plate", "cooler_chiller", "cooler_plate"};
        String[] managers = {"bms_basic", "bms_smart", "bms_race", "bms_smart"};
        Build[] builds = new Build[4];
        for (int i = 0; i < 4; i++) {
            Build build = with(Build.EMPTY, cases[i], managers[i], coolers[i]);
            for (int m = 0; m < build.part(PartSlot.FUEL_TANK).stat("modules") && i < 3; m++) {
                build = build.with(PartSlot.MODULES.get(m), Fitted.tight(CustomParts.get(sorts[(i == 0 ? m + 2 : m) % sorts.length])));
            }
            builds[i] = build;
        }
        t = row(t, 5000, types, builds, 4.4);
        for (int i = 0; i < 4; i++) {
            double x = (i - 1.5) * 4.4;
            int n = i;
            at(t + i * 12, mc -> aim(mc, x, -59.7, 0.5, -0.9, 2.2, -1.3));
            at(t + 10 + i * 12, mc -> shot(mc, "electric_02_pack_" + n));
        }
        return t + 50;
    }

    private static int cars(int t, long time, String name) {
        List<Examples.Wild> all = Examples.electric();
        t = row(t, time, all.stream().map(Examples.Wild::type).toArray(CarType[]::new), all.stream().map(Examples.Wild::build).toArray(Build[]::new), 6.0);
        at(t, mc -> {
            aim(mc, 0.0, -59.2, 0.5, -4.6, 3.0, -8.6);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    CARS.get(i).setColor(all.get(i).color());
                }
            });
        });
        at(t + 26, mc -> shot(mc, "electric_03_cars_" + name));
        for (int i = 0; i < all.size(); i++) {
            double x = (i - 1) * 6.0;
            int n = i;
            at(t + 27 + i * 10, mc -> aim(mc, x, -59.2, 0.5, -3.2, 1.6, -3.6));
                at(t + 36 + i * 10, mc -> shot(mc, "electric_03_car_" + n + "_" + name));
        }
        return t + 60;
    }

    /** What's in a motor, half together and whole. */
    private static int motors(int t) {
        String[] ids = {"block_electric", "block_electric_dual", "block_electric_rig"};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                player.stopRiding();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int i = 0; i < 5; i++) {
                    DevShowcase.stand(player.serverLevel(), i * 2 - 4, 20, DevShowcase.engineStage("block_electric", i));
                }
                for (int i = 0; i < 3; i++) {
                    DevShowcase.stand(player.serverLevel(), i * 3 - 3, 30, DevShowcase.engineStage(ids[i], 4));
                }
                String[][] kits = {{"windings_hand", "rotor_cage", "inverter_homemade", "jacket_fins"}, {"windings_hairpin", "rotor_magnet", "inverter_silicon", "jacket_water"},
                        {"windings_axial", "rotor_carbon", "inverter_carbide", "jacket_oil"}};
                for (int i = 0; i < 3; i++) {
                    Fitted motor = Engines.stock(CustomParts.get("block_electric"), Grade.STOCK);
                    for (String id : kits[i]) {
                        CustomPart part = CustomParts.get(id);
                        motor = motor.withInside(motor.inside().with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part)));
                    }
                    DevShowcase.stand(player.serverLevel(), i * 3 - 3, 40, motor);
                }
            });
        });
        at(t + 1, mc -> aim(mc, 0.5, -59.4, 20.5, 0.0, 1.8, 5.4));
        at(t + 20, mc -> shot(mc, "electric_04_motor_stages"));
        at(t + 21, mc -> aim(mc, 0.5, -59.4, 30.5, 0.0, 1.6, 5.0));
        at(t + 32, mc -> shot(mc, "electric_04_motors"));
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 33 + i * 10, mc -> aim(mc, n * 3 - 2.5, -59.2, 40.5, 0.9, 0.9, 1.5));
            at(t + 42 + i * 10, mc -> shot(mc, "electric_04_motor_" + n));
        }
        return t + 65;
    }

    /** A garage's back wall with a charger of each sort on it, and a car plugged in to each. */
    private static int garage(int t, long time, boolean plugged) {
        t = row(t, time, new CarType[] {CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME}, new Build[] {Examples.electric("plug_in_wagon").build(), Examples.electric("silent_runner").build()}, 6.0);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -7; x <= 7; x++) {
                for (int y = 0; y < 5; y++) {
                    level.setBlockAndUpdate(new BlockPos(x, -60 + y, 6), y == 0 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.WHITE_TERRACOTTA.defaultBlockState());
                }
            }
            com.reiko.economy.api.EconomyApi.get().deposit(level.getServer(), player.getUUID(), 100_000, "showcase");
            for (BlockPos pos : List.of(HOME, FAST)) {
                level.setBlockAndUpdate(pos, (pos == HOME ? ModBlocks.HOME_CHARGER : ModBlocks.FAST_CHARGER).get().defaultBlockState().setValue(HomeChargerBlock.FACING, Direction.NORTH));
                HomeChargerBlockEntity charger = (HomeChargerBlockEntity) level.getBlockEntity(pos);
                charger.setOwner(player);
                charger.addMj(pos == HOME ? 9_000 : 60_000);
                CustomCar car = CARS.get(pos == HOME ? 0 : 1);
                car.setOwner(player);
                car.moveTo(pos.getX() + 0.5, -60.0, 1.6, 180.0F, 0.0F);
                car.setFuel(car.tankCapacity() * 0.44);
                car.electricDrive().setReserve(car.electricDrive().capacity() * 0.3);
                if (plugged) {
                    plugIn(player, pos, car);
                }
            }
        }));
        return t + 1;
    }

    /** As they'd do it by hand: the plug off the box, and into the car. */
    private static void plugIn(net.minecraft.server.level.ServerPlayer player, BlockPos pos, CustomCar car) {
        ServerLevel level = player.serverLevel();
        net.minecraft.world.phys.Vec3 was = player.position();
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() - 1.0);
        player.setShiftKeyDown(false);
        level.getBlockState(pos).useWithoutItem(level, player, new net.minecraft.world.phys.BlockHitResult(pos.getCenter(), Direction.NORTH, pos, false));
        car.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND);
        player.setPos(was);
    }

    private static int charger(int t) {
        t = garage(t, 5000, true);
        at(t, mc -> aim(mc, 0.5, -58.9, 3.0, 0.0, 2.6, -8.5));
        at(t + 26, mc -> shot(mc, "electric_05_garage"));
        at(t + 27, mc -> aim(mc, -2.5, -58.5, 5.6, 0.3, 0.2, -1.3));
        at(t + 36, mc -> shot(mc, "electric_05_home"));
        at(t + 37, mc -> aim(mc, 3.5, -58.5, 5.6, 0.3, 0.2, -1.3));
        at(t + 46, mc -> shot(mc, "electric_05_fast"));
        at(t + 47, mc -> aim(mc, -3.0, -59.2, 2.4, -3.4, 1.9, -0.6));
        at(t + 56, mc -> shot(mc, "electric_05_cable_home"));
        at(t + 57, mc -> aim(mc, 4.4, -59.2, 2.4, 3.6, 1.9, -1.2));
        at(t + 66, mc -> shot(mc, "electric_05_cable_fast"));
        at(t + 67, mc -> server(mc, player -> player.serverLevel().setDayTime(18000)));
        at(t + 68, mc -> aim(mc, 0.5, -58.9, 3.0, 1.0, 2.4, -7.5));
        at(t + 90, mc -> shot(mc, "electric_05_night"));
        return t + 92;
    }

    /** Where each sort is plugged in, with and without. */
    private static int ports(int t, boolean all) {
        t = garage(t, 5000, true);
        for (int i = 0; i < 2; i++) {
            int n = i;
            at(t + 10 + i * 24, mc -> {
                CustomCar car = mc.level.getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(-40, -70, -60, 40, -40, 60)).stream()
                        .filter(any -> any.carType() == (n == 0 ? CarType.MIDSIZE_FRAME : CarType.SPORT_FRAME)).findFirst().orElseThrow();
                net.minecraft.world.phys.Vec3 at = car.plugPoint();
                aim(mc, at.x, at.y, at.z, at.x > car.getX() ? 0.9 : -0.9, 0.35, -0.55);
            });
            at(t + 18 + i * 24, mc -> shot(mc, "electric_09_port_" + n));
            at(t + 19 + i * 24, mc -> mc.options.fov().set(30));
            at(t + 20 + i * 24, mc -> {
                shot(mc, "electric_09_port_" + n + "_near");
                mc.options.fov().set(70);
            });
            at(t + 21 + i * 24, mc -> server(mc, player -> {
                HomeChargerBlockEntity charger = (HomeChargerBlockEntity) player.serverLevel().getBlockEntity(n == 0 ? HOME : FAST);
                player.serverLevel().getBlockState(charger.getBlockPos()).useWithoutItem(player.serverLevel(), player,
                        new net.minecraft.world.phys.BlockHitResult(charger.getBlockPos().getCenter(), Direction.NORTH, charger.getBlockPos(), false));
            }));
            at(t + 32 + i * 24, mc -> shot(mc, "electric_09_port_" + n + "_out"));
        }
        t += 60;
        if (!all) {
            return t;
        }
        // And on all sorts of wings.
        String[] fenders = {"-fenders", "fenders_wide", "fenders_boxed", "fenders_attack", "fenders_clad", "fenders_smooth"};
        CarType[] types = {CarType.MIDSIZE_FRAME, CarType.SPORT_FRAME, CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.CABOVER_FRAME, CarType.COACH_FRAME};
        String[] ports = {"port_home", "port_fast", "port_ring", "port_fast", "port_ring", "port_home"};
        Build[] builds = new Build[types.length];
        for (int i = 0; i < types.length; i++) {
            builds[i] = with(Examples.of(types[i]), fenders[i], ports[i]);
        }
        t = row(t, 5000, types, builds, 7.0);
        at(t, mc -> mc.options.fov().set(45));
        for (int i = 0; i < types.length; i++) {
            int n = i;
            at(t + 14 + i * 12, mc -> {
                CustomCar car = mc.level.getEntitiesOfClass(CustomCar.class, new net.minecraft.world.phys.AABB(-40, -70, -60, 40, -40, 60)).stream()
                        .filter(any -> any.carType() == types[n]).findFirst().orElseThrow();
                net.minecraft.world.phys.Vec3 at = car.plugPoint();
                aim(mc, at.x, at.y, at.z, at.x > car.getX() ? 1.5 : -1.5, 0.4, -0.8);
            });
            at(t + 24 + i * 12, mc -> shot(mc, "electric_09_wing_" + n));
        }
        return t + 100;
    }

    /** One built by hand, on the rollers. */
    private static int dyno(int t) {
        BlockPos console = new BlockPos(3, -60, 3);
        t = row(t, 5000, new CarType[0], new Build[0], 1.0);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -2; x <= 1; x++) {
                level.setBlockAndUpdate(new BlockPos(x, -60, 0), ModBlocks.DYNO_ROLLERS.get().defaultBlockState());
            }
            net.minecraft.world.level.block.state.BlockState state = ModBlocks.DYNO.get().defaultBlockState().setValue(com.reiko.cars.dyno.DynoBlock.FACING, Direction.SOUTH);
            level.setBlock(console, state, 3);
            ModBlocks.DYNO.get().setPlacedBy(level, console, state, player, new net.minecraft.world.item.ItemStack(ModBlocks.DYNO.get()));
            CustomCar car = custom(level, CarType.SPORT_FRAME, com.reiko.cars.custom.Dial.CURRENT.set(Examples.electric("silent_runner").build(), 2), 0.2,
                    0.4 - CarType.SPORT_FRAME.length * 0.3, 180.0F);
            car.setOwner(player);
            CARS.add(car);
        }));
        at(t + 16, mc -> aim(mc, 3.5, -58.6, 3.8, 0.3, 0.3, 1.7));
        at(t + 24, mc -> {
            mc.options.hideGui = false;
            press(mc, mc.options.keyUse, true);
        });
        at(t + 26, mc -> press(mc, mc.options.keyUse, false));
        at(t + 36, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 245, mc -> shot(mc, "electric_10_dyno"));
        at(t + 246, mc -> mc.setScreen(null));
        return t + 248;
    }

    private static int screen(int t) {
        t = garage(t, 5000, false);
        at(t, mc -> aim(mc, -2.5, -58.45, 5.6, 0.5, 0.3, -1.9));
        at(t + 1, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getAbilities().mayfly = player.getAbilities().flying = true;
            player.onUpdateAbilities();
        }));
        at(t + 10, mc -> {
            mc.options.hideGui = false;
            press(mc, mc.options.keyUse, true);
        });
        at(t + 12, mc -> press(mc, mc.options.keyUse, false));
        at(t + 20, mc -> shot(mc, "electric_06_plug_in_hand"));
        at(t + 21, mc -> press(mc, mc.options.keyUse, true));
        at(t + 23, mc -> {
            press(mc, mc.options.keyUse, false);
            server(mc, player -> plugIn(player, HOME, CARS.getFirst()));
        });
        at(t + 30, mc -> server(mc, player -> HomeChargerMenu.open(player, (HomeChargerBlockEntity) player.serverLevel().getBlockEntity(HOME))));
        at(t + 34, mc -> DevShowcase.hover(mc, 4.0, 4.0));
        at(t + 44, mc -> shot(mc, "electric_06_screen"));
        at(t + 45, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                player.setGameMode(GameType.CREATIVE);
                player.serverLevel().setDayTime(18000);
                HomeChargerBlockEntity charger = (HomeChargerBlockEntity) player.serverLevel().getBlockEntity(FAST);
                plugIn(player, FAST, CARS.get(1));
                charger.set(80, true, true, true);
                HomeChargerMenu.open(player, charger);
            });
        });
        at(t + 58, mc -> shot(mc, "electric_06_screen_fast"));
        at(t + 59, mc -> mc.setScreen(null));
        return t + 62;
    }

    /** At the wheel: the gauges, and what each way of driving looks like on them. */
    private static int gauges(int t) {
        String[] who = {"silent_runner", "plug_in_wagon", "long_way_round"};
        for (int i = 0; i < 3; i++) {
            int n = i;
            Examples.Wild wild = Examples.electric(who[i]);
            t = row(t, 5000, new CarType[] {wild.type()}, new Build[] {wild.build()}, 6.0);
            at(t, mc -> server(mc, player -> {
                CustomCar car = CARS.getFirst();
                car.moveTo(0.5, -60.0, 14.5, 180.0F, 0.0F);
                if (n == 2) {
                    car.setFuel(car.tankCapacity() * 0.2);
                }
                player.startRiding(car, true);
            }));
            at(t + 8, mc -> {
                mc.options.hideGui = false;
                DevShowcase.turnHead(mc, 180.0F, 10.0F);
            });
            at(t + 16, mc -> {
                shot(mc, "electric_07_" + who[n] + "_still");
                mc.options.keyUp.setDown(true);
            });
            at(t + 32, mc -> shot(mc, "electric_07_" + who[n] + "_go"));
            at(t + 50, mc -> {
                shot(mc, "electric_07_" + who[n] + "_fast");
                mc.options.keyUp.setDown(false);
            });
            at(t + 55, mc -> shot(mc, "electric_07_" + who[n] + "_lift"));
            at(t + 56, mc -> press(mc, DriverControls.DRIVE_MODE, true));
            at(t + 58, mc -> press(mc, DriverControls.DRIVE_MODE, false));
            at(t + 60, mc -> press(mc, DriverControls.REGEN_MORE, true));
            at(t + 62, mc -> press(mc, DriverControls.REGEN_MORE, false));
            at(t + 66, mc -> shot(mc, "electric_07_" + who[n] + "_keys"));
            at(t + 67, mc -> server(mc, player -> {
                CARS.getFirst().electricDrive().setMode(n == 1 ? ElectricDrive.Mode.CHARGE : ElectricDrive.Mode.AUTO);
                CARS.getFirst().electricDrive().setBraking(ElectricDrive.Braking.ONE_PEDAL);
            }));
            at(t + 80, mc -> shot(mc, "electric_07_" + who[n] + "_set"));
            t += 82;
        }
        return t;
    }

    private static int bench(int t) {
        BlockPos bench = new BlockPos(2, -60, 3);
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.stopRiding();
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH));
            });
        });
        at(t + 5, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 20, mc -> press(mc, mc.options.keyUse, true));
        at(t + 22, mc -> press(mc, mc.options.keyUse, false));
        t += 30;
        String[] parts = {"pack_skateboard", "module_race", "assist_axle", "generator_twin", "windings_hairpin", "block_electric_dual"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + i * 14, mc -> {
                DevShowcase.showPart(mc, id, i(id) < 4 ? PartKind.Group.ELECTRIC : PartKind.Group.ENGINE, Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12 + i * 14, mc -> shot(mc, "electric_08_bench_" + id));
        }
        at(t + parts.length * 14, mc -> mc.setScreen(null));
        return t + parts.length * 14 + 4;
    }

    private static int i(String id) {
        return Arrays.asList("pack_skateboard", "module_race", "assist_axle", "generator_twin", "windings_hairpin", "block_electric_dual").indexOf(id);
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(9).split(",")) : List.of();
        int t = 20;
        if (only.isEmpty() || only.contains("bare")) {
            t = bare(t);
        }
        if (only.isEmpty() || only.contains("packs")) {
            t = packs(t);
        }
        if (only.isEmpty() || only.contains("cars")) {
            t = cars(t, 5000, "day");
            t = cars(t, 13600, "dusk");
        }
        if (only.isEmpty() || only.contains("motors")) {
            t = motors(t);
        }
        if (only.isEmpty() || only.contains("charger")) {
            t = charger(t);
        }
        if (only.isEmpty() || only.contains("ports") || only.contains("port")) {
            t = ports(t, !only.contains("port"));
        }
        if (only.isEmpty() || only.contains("dyno")) {
            t = dyno(t);
        }
        if (only.isEmpty() || only.contains("screen")) {
            t = screen(t);
        }
        if (only.isEmpty() || only.contains("gauges")) {
            t = gauges(t);
        }
        if (only.isEmpty() || only.contains("bench")) {
            t = bench(t);
        }
        at(t + 5, mc -> mc.stop());
    }
}
