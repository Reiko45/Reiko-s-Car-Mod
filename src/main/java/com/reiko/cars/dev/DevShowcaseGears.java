package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.gears.GearCutterScreen;
import com.reiko.cars.client.tune.TuningScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.gears.GearCutterBlock;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.tune.Harness;
import com.reiko.cars.tune.Lead;
import com.reiko.cars.tune.TuneFile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Gearboxes and axles built up by hand, and engines with a computer: ./gradlew runClient -Pshowcase=gears (or gears:cutter, laptop, cars, stands, bench, dyno, drive). */
final class DevShowcaseGears {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final BlockPos CUTTER = new BlockPos(4, -60, 4);

    private DevShowcaseGears() {
    }

    private static void clear(ServerLevel level) {
        CARS.forEach(CustomCar::discard);
        CARS.clear();
        for (int x = -20; x <= 20; x++) {
            for (int z = -30; z <= 30; z++) {
                level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
            }
        }
    }

    private static int start(int t, Examples.Wild... which) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(70);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.stopRiding();
                player.setGameMode(GameType.CREATIVE);
                level.setDayTime(5000);
                player.getInventory().clearContent();
                clear(level);
                for (int i = 0; i < which.length; i++) {
                    CustomCar car = custom(level, which[i].type(), which[i].build(), (i - (which.length - 1) / 2.0) * 6.0, 0.5, 180.0F);
                    car.setColor(which[i].color());
                    car.setOwner(player);
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static void hold(Minecraft mc, ItemStack stack) {
        server(mc, player -> player.getInventory().setItem(player.getInventory().selected, stack));
    }

    /** The block, and its screen with a pair of gears and with a ring and pinion. */
    private static int cutter(int t) {
        t = start(t);
        at(t, mc -> {
            server(mc, player -> player.serverLevel().setBlockAndUpdate(CUTTER, ModBlocks.GEAR_CUTTER.get().defaultBlockState().setValue(GearCutterBlock.FACING, Direction.NORTH)));
            hold(mc, CustomPartItem.stack(Fitted.tight(CustomParts.get("gear_straight"))));
        });
        at(t + 1, mc -> aim(mc, 4.5, -59.5, 4.5, -0.9, 1.0, -1.7));
        at(t + 24, mc -> shot(mc, "gears_01_cutter"));
        at(t + 25, mc -> {
            mc.options.hideGui = false;
            GearCutterScreen.open(CUTTER);
        });
        at(t + 32, mc -> shot(mc, "gears_02_pair"));
        at(t + 33, mc -> {
            mc.setScreen(null);
            hold(mc, CustomPartItem.stack(Fitted.tight(CustomParts.get("ringpinion_race"))));
        });
        at(t + 40, mc -> GearCutterScreen.open(CUTTER));
        at(t + 46, mc -> shot(mc, "gears_02_ring"));
        at(t + 47, mc -> mc.setScreen(null));
        return t + 48;
    }

    private static CustomCar car(Minecraft mc) {
        return mc.level.getEntitiesOfClass(CustomCar.class, new AABB(-40, -70, -60, 40, -40, 60)).stream().findFirst().orElseThrow();
    }

    private static void tab(Minecraft mc, int which) {
        if (mc.screen instanceof TuningScreen screen) {
            double x = (screen.width - 344) / 2.0 + 20 + which * 46;
            screen.mouseClicked(x, (screen.height - 222) / 2.0 + 28, 0);
        }
    }

    /** Each page of the laptop, on a car that's half wired up, and then on one that somebody's spent a while on. */
    private static int laptop(int t) {
        Examples.Wild quick = Examples.geared("quick_shift");
        t = start(t, quick);
        at(t, mc -> {
            aim(mc, 0.0, -59.0, 0.5, -3.0, 1.2, -3.2);
            server(mc, player -> {
                CustomCar car = CARS.getFirst();
                Fitted computer = car.build().get(PartSlot.ENGINE_COMPUTER);
                EngineTune loose = EngineTune.NEW;
                List<Integer> pins = Harness.diagram(computer.part(), car.build().part(PartSlot.ENGINE));
                for (Lead lead : List.of(Lead.POWER, Lead.GROUND, Lead.CAM, Lead.INJECTORS, Lead.AIR)) {
                    loose = loose.withWire(lead, pins.get(lead.ordinal()));
                }
                loose = loose.withWire(Lead.OXYGEN, pins.get(Lead.CRANK.ordinal()));
                car.setBuild(car.build().with(PartSlot.ENGINE_COMPUTER, computer.withTune(loose)));
                ItemStack laptop = new ItemStack(ModItems.TUNING_LAPTOP.get());
                laptop.set(ModDataComponents.TUNE_FILES.get(), List.of(new TuneFile("Street", computer.tune()), new TuneFile("Race day", computer.tune()), new TuneFile("Diesel", Examples.geared("stump_puller").build().get(PartSlot.ENGINE_COMPUTER).tune())));
                player.getInventory().setItem(player.getInventory().selected, laptop);
            });
        });
        at(t + 20, mc -> {
            mc.options.hideGui = false;
            TuningScreen.open(car(mc));
        });
        at(t + 26, mc -> shot(mc, "gears_03_wires"));
        at(t + 27, mc -> tab(mc, 1));
        at(t + 30, mc -> shot(mc, "gears_03_no_map"));
        at(t + 31, mc -> {
            mc.setScreen(null);
            server(mc, player -> CARS.getFirst().setBuild(quick.build().with(PartSlot.ENGINE_COMPUTER, quick.build().get(PartSlot.ENGINE_COMPUTER)
                    .withTune(quick.build().get(PartSlot.ENGINE_COMPUTER).tune().withHeard(0b11_00000110_00000000_00000000_00000000L)
                            .withFailure(new EngineTune.Failure("knock", "pistons", 6120, 21.4F, 11.8F, 24, 1.42F)).withFailure(new EngineTune.Failure("revs", "valvetrain", 9240, 18.0F, 11.2F, 21, 0.8F))))));
        });
        at(t + 40, mc -> TuningScreen.open(car(mc)));
        String[] names = {"wires", "fuel", "spark", "limits", "gears", "log", "files"};
        for (int i = 0; i < names.length; i++) {
            int n = i;
            at(t + 41 + i * 5, mc -> tab(mc, n));
            at(t + 45 + i * 5, mc -> shot(mc, "gears_04_" + names[n]));
        }
        at(t + 78, mc -> mc.setScreen(null));
        return t + 80;
    }

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.geared();
        t = start(t, all.toArray(Examples.Wild[]::new));
        at(t, mc -> aim(mc, 0.0, -59.2, 0.5, -4.6, 3.0, -8.6));
        at(t + 26, mc -> shot(mc, "gears_05_cars"));
        for (int i = 0; i < all.size(); i++) {
            double x = (i - 1) * 6.0;
            int n = i;
            at(t + 27 + i * 10, mc -> aim(mc, x, -59.2, 0.5, -3.2, 1.6, -3.6));
            at(t + 36 + i * 10, mc -> shot(mc, "gears_05_car_" + n));
        }
        return t + 60;
    }

    /** Going together on the Engine Stand: a gearbox, a driveline and an axle. */
    private static int stands(int t) {
        t = start(t);
        at(t, mc -> server(mc, player -> {
            Fitted box = Cases.with(CustomParts.get("gearcase_dog"), Grade.STOCK, CustomParts.get("gear_straight"), CustomParts.get("synchro_dog"));
            Fitted five = Cases.with(CustomParts.get("gearcase_5"), Grade.STOCK);
            List<PartSlot> order = Cases.slots(five.part());
            for (int stage = 0; stage < 4; stage++) {
                Build inside = Build.EMPTY;
                for (int i = 0; i < order.size() * (stage + 1) / 5; i++) {
                    inside = inside.with(order.get(i), five.inside().get(order.get(i)));
                }
                DevShowcase.stand(player.serverLevel(), stage * 2 - 4, 20, five.withInside(inside));
            }
            DevShowcase.stand(player.serverLevel(), 4, 20, five);
            DevShowcase.stand(player.serverLevel(), -4, 27, box);
            DevShowcase.stand(player.serverLevel(), 0, 27, Cases.with(CustomParts.get("driveline_all"), Grade.STOCK));
            DevShowcase.stand(player.serverLevel(), 4, 27, Cases.with(CustomParts.get("axlehousing_iron"), Grade.STOCK).withInside(
                    Cases.with(CustomParts.get("axlehousing_iron"), Grade.STOCK, CustomParts.get("carrier_helical")).inside().without(PartSlot.DIFF_COVER)));
        }));
        at(t + 1, mc -> {
            mc.options.fov().set(42);
            aim(mc, 0.5, -59.6, 20.5, 1.6, 4.6, 6.4);
        });
        at(t + 20, mc -> shot(mc, "gears_06_stages"));
        double[] xs = {-3.5, 0.5, 4.5};
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 21 + i * 10, mc -> {
                mc.options.fov().set(70);
                aim(mc, xs[n], -59.3, 27.5, n == 1 ? -1.6 : 1.2, 1.1, n == 0 ? 1.7 : 1.3);
            });
            at(t + 30 + i * 10, mc -> shot(mc, "gears_06_stand_" + n));
        }
        at(t + 52, mc -> mc.options.fov().set(70));
        return t + 55;
    }

    private static int bench(int t) {
        BlockPos bench = new BlockPos(2, -60, 3);
        t = start(t);
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH));
            });
        });
        at(t + 5, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 20, mc -> DevShowcase.press(mc, mc.options.keyUse, true));
        at(t + 22, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        t += 30;
        String[] parts = {"gearcase_6", "gear_straight", "ecu_race"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + i * 14, mc -> {
                DevShowcase.showPart(mc, id, id.startsWith("ecu") ? CustomParts.get(id).kind().group : PartKind.Group.GEARS, Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12 + i * 14, mc -> shot(mc, "gears_07_bench_" + id));
        }
        at(t + parts.length * 14, mc -> mc.setScreen(null));
        return t + parts.length * 14 + 4;
    }

    /** A run with the spark set too early, over one with it right. */
    private static int dyno(int t) {
        BlockPos console = new BlockPos(3, -60, 3);
        Examples.Wild quick = Examples.geared("quick_shift");
        t = start(t);
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int x = -2; x <= 1; x++) {
                for (int z = -4; z <= 0; z += 4) {
                    level.setBlockAndUpdate(new BlockPos(x, -60, z), ModBlocks.DYNO_ROLLERS.get().defaultBlockState());
                }
            }
            net.minecraft.world.level.block.state.BlockState state = ModBlocks.DYNO.get().defaultBlockState().setValue(com.reiko.cars.dyno.DynoBlock.FACING, Direction.SOUTH);
            level.setBlock(console, state, 3);
            ModBlocks.DYNO.get().setPlacedBy(level, console, state, player, new ItemStack(ModBlocks.DYNO.get()));
            CustomCar car = custom(level, quick.type(), quick.build(), 0.2, 0.4 - quick.type().length * 0.3, 180.0F);
            car.setOwner(player);
            car.setColor(quick.color());
            CARS.add(car);
        }));
        at(t + 16, mc -> aim(mc, 3.5, -58.6, 3.8, 0.3, 0.3, 1.7));
        at(t + 24, mc -> {
            mc.options.hideGui = false;
            DevShowcase.press(mc, mc.options.keyUse, true);
        });
        at(t + 26, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        at(t + 36, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 245, mc -> server(mc, player -> {
            CustomCar car = CARS.getFirst();
            Fitted computer = Fitted.tight(CustomParts.get("ecu_standalone")); // (one that doesn't save it)
            EngineTune tune = car.build().get(PartSlot.ENGINE_COMPUTER).tune().withWires(Harness.diagram(computer.part(), car.build().part(PartSlot.ENGINE)));
            com.reiko.cars.tune.Table spark = tune.spark();
            for (int column = 0; column < 5; column++) {
                for (int row = 2; row < 5; row++) {
                    spark = spark.with(column, row, 18 - 2 * column);
                }
            }
            car.setBuild(car.build().with(PartSlot.ENGINE_COMPUTER, computer.withTune(tune.withSpark(spark))));
        }));
        at(t + 250, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 459, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 90, mc.getWindow().getGuiScaledHeight() / 2.0 - 50));
        at(t + 462, mc -> shot(mc, "gears_08_dyno"));
        at(t + 463, mc -> mc.setScreen(null));
        return t + 465;
    }

    /** At the wheel, with the pedal down and the laptop open. */
    private static int drive(int t) {
        t = start(t, Examples.geared("quick_shift"));
        at(t, mc -> server(mc, player -> {
            CustomCar car = CARS.getFirst();
            car.moveTo(0.5, -60.0, 24.5, 180.0F, 0.0F);
            player.getInventory().setItem(player.getInventory().selected, new ItemStack(ModItems.TUNING_LAPTOP.get()));
            player.startRiding(car, true);
        }));
        at(t + 8, mc -> {
            mc.options.hideGui = false;
            DevShowcase.turnHead(mc, 180.0F, 10.0F);
            mc.options.keyUp.setDown(true);
        });
        at(t + 24, mc -> shot(mc, "gears_09_drive"));
        at(t + 45, mc -> {
            shot(mc, "gears_09_drive_fast");
            TuningScreen.open((CustomCar) mc.player.getVehicle());
            tab(mc, 2);
            mc.options.keyUp.setDown(true);
        });
        at(t + 50, mc -> shot(mc, "gears_09_live"));
        at(t + 51, mc -> tab(mc, 5));
        at(t + 54, mc -> {
            shot(mc, "gears_09_live_log");
            mc.options.keyUp.setDown(false);
            mc.setScreen(null);
        });
        return t + 60;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(6).split(",")) : List.of();
        int t = 20;
        if (only.isEmpty() || only.contains("cutter")) {
            t = cutter(t);
        }
        if (only.isEmpty() || only.contains("laptop")) {
            t = laptop(t);
        }
        if (only.isEmpty() || only.contains("cars")) {
            t = cars(t);
        }
        if (only.isEmpty() || only.contains("stands")) {
            t = stands(t);
        }
        if (only.isEmpty() || only.contains("bench")) {
            t = bench(t);
        }
        if (only.isEmpty() || only.contains("drive")) {
            t = drive(t);
        }
        if (only.isEmpty() || only.contains("dyno")) {
            t = dyno(t);
        }
        at(t + 5, mc -> mc.stop());
    }
}
