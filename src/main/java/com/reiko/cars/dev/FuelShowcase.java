package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.fuel.FuelBenchScreen;
import com.reiko.cars.client.fuel.JetKitScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.fuel.FuelBenchBlock;
import com.reiko.cars.fuel.FuelSizes;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.fuel.Matcher;
import com.reiko.cars.fuel.TankShape;
import com.reiko.cars.fuel.Welder;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Fuel systems built up by hand: ./gradlew runClient -Pshowcase=fuel (or fuel:stands, bench, jets, cars, under, frames, parts, dyno, drive). */
final class FuelShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final BlockPos BENCH = new BlockPos(4, -60, 4);

    private FuelShowcase() {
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
                CARS.forEach(CustomCar::discard);
                CARS.clear();
                for (int x = -20; x <= 20; x++) {
                    for (int z = -30; z <= 30; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                        level.setBlockAndUpdate(new BlockPos(x, -60, z), Blocks.AIR.defaultBlockState());
                    }
                }
                for (int i = 0; i < which.length; i++) {
                    CustomCar car = custom(level, which[i].type(), which[i].build(), (i - (which.length - 1) / 2.0) * 5.0, 0.5, 180.0F);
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

    private static Fitted tight(String id) {
        return Fitted.tight(CustomParts.get(id));
    }

    private static Fitted built(String body, String parts) {
        return Cases.with(CustomParts.get(body), Grade.STOCK, parts.isEmpty() ? new CustomPart[0] : Arrays.stream(parts.split(" ")).map(CustomParts::get).toArray(CustomPart[]::new));
    }

    /** Going together on the Engine Stand; then every sort there is. */
    private static int stands(int t) {
        t = start(t);
        String[] rows = {"carb_single airhorn_long", "carb_double airhorn_cleaner", "carb_four airhorn_scoop floatbowl_race", "carb_sixpack airhorn_short floatbowl_center", "carb_each airhorn_long floatbowl_race",
                "injection_throttle_body airhorn_cleaner", "injection_port fuelrail_billet", "injection_throttles airhorn_long fuelrail_billet", "injection_direct regulator_boost", "injection_diesel fuelrail_billet",
                "pumpbody_mechanical", "pumpbody_inline", "pumpbody_twin", "pumpbody_heavy"};
        at(t, mc -> server(mc, player -> {
            Fitted whole = built("carb_four", "airhorn_short floatbowl_center jets_emulsion");
            List<PartSlot> order = List.of(PartSlot.THROATS, PartSlot.JETS, PartSlot.FLOAT_BOWL, PartSlot.SQUIRTER, PartSlot.AIR_HORNS);
            for (int stage = 0; stage < 5; stage++) {
                Build inside = Build.EMPTY;
                for (int i = 0; i < new int[] {0, 1, 3, 4, 5}[stage]; i++) {
                    inside = inside.with(order.get(i), whole.inside().get(order.get(i)));
                }
                DevShowcase.stand(player.serverLevel(), stage * 2 - 4, 20, whole.withInside(inside));
            }
            for (int i = 0; i < rows.length; i++) {
                String[] words = rows[i].split(" ", 2);
                DevShowcase.stand(player.serverLevel(), i % 5 * 2 - 4, i < 5 ? 26 : i < 10 ? 10 : 14, built(words[0], words.length > 1 ? words[1] : ""));
            }
        }));
        at(t + 1, mc -> {
            mc.options.fov().set(42);
            aim(mc, 0.5, -59.4, 20.5, 1.6, 3.4, 6.4);
        });
        at(t + 20, mc -> shot(mc, "fuel_01_stages"));
        double[][] rowsAt = {{26.5}, {10.5}, {14.5}};
        for (int row = 0; row < 3; row++) {
            int n = row;
            for (int half = 0; half < 2; half++) {
                double x = half == 0 ? -2.5 : 2.5;
                int k = half;
                at(t + 21 + (row * 2 + half) * 12, mc -> aim(mc, x, -59.2, rowsAt[n][0], 0.4, 1.8, 3.4));
                at(t + 31 + (row * 2 + half) * 12, mc -> shot(mc, "fuel_02_row_" + n + (k == 0 ? "a" : "b")));
            }
        }
        at(t + 94, mc -> mc.options.fov().set(70));
        return t + 96;
    }

    /** The bench, and its screen with throats to bore, injectors to match and a tank to cut and to weld. */
    private static int bench(int t) {
        t = start(t);
        at(t, mc -> {
            server(mc, player -> player.serverLevel().setBlockAndUpdate(BENCH, ModBlocks.FUEL_BENCH.get().defaultBlockState().setValue(FuelBenchBlock.FACING, Direction.NORTH)));
            hold(mc, CustomPartItem.stack(tight("throats_knife")));
        });
        at(t + 1, mc -> aim(mc, 4.5, -59.5, 4.5, -0.8, 0.8, -1.3));
        at(t + 24, mc -> shot(mc, "fuel_03_bench"));
        at(t + 25, mc -> {
            mc.options.hideGui = false;
            FuelBenchScreen.open(BENCH);
        });
        at(t + 32, mc -> shot(mc, "fuel_04_throats"));
        at(t + 33, mc -> mc.player.closeContainer());
        // Injectors, as rough as they come off the bench: run them, see to half, and run them again.
        at(t + 34, mc -> hold(mc, CustomPartItem.stack(tight("injector_multihole").withSetting(FuelSizes.setting(FuelSizes.INJECTOR.nearest(550), FuelSizes.Matched.ROUGH)))));
        at(t + 40, mc -> FuelBenchScreen.open(BENCH));
        at(t + 50, mc -> {
            if (mc.screen instanceof FuelBenchScreen screen) {
                screen.run();
            }
        });
        at(t + 150, mc -> shot(mc, "fuel_04_injectors"));
        at(t + 151, mc -> {
            if (mc.screen instanceof FuelBenchScreen screen) {
                double[] tubes = screen.tubes();
                double middle = Arrays.stream(tubes).average().orElse(0.0);
                for (int tube = 0; tube < 3; tube++) {
                    for (int i = 0; i < Math.round(Math.abs(tubes[tube] - middle)); i++) {
                        screen.turn(tube, tubes[tube] < middle);
                    }
                }
                screen.run();
            }
        });
        at(t + 250, mc -> shot(mc, "fuel_04_injectors_2"));
        at(t + 251, mc -> mc.player.closeContainer());
        at(t + 252, mc -> hold(mc, CustomPartItem.stack(tight("fueltank_aluminum"))));
        at(t + 258, mc -> FuelBenchScreen.open(BENCH));
        at(t + 266, mc -> shot(mc, "fuel_04_tank"));
        at(t + 267, mc -> mc.player.closeContainer());
        at(t + 268, mc -> hold(mc, CustomPartItem.stack(tight("fueltank_aluminum").withSetting(new TankShape(12, 6, 6, 3, TankShape.Weld.LEAKS).setting()))));
        at(t + 274, mc -> FuelBenchScreen.open(BENCH));
        at(t + 290, mc -> {
            if (mc.screen instanceof FuelBenchScreen screen) {
                List<Welder.Hole> holes = screen.holes();
                for (int i = 0; i < holes.size() / 2; i++) {
                    screen.dab(holes.get(i).across(), holes.get(i).down());
                }
            }
        });
        at(t + 310, mc -> shot(mc, "fuel_04_welding"));
        at(t + 311, mc -> mc.player.closeContainer());
        String[] others = {"fuelline_braided", "regulator_boost", "pumprotor_gerotor"};
        for (int i = 0; i < others.length; i++) {
            String id = others[i];
            at(t + 312 + i * 14, mc -> hold(mc, CustomPartItem.stack(tight(id))));
            at(t + 318 + i * 14, mc -> FuelBenchScreen.open(BENCH));
            at(t + 324 + i * 14, mc -> shot(mc, "fuel_04_" + id));
            at(t + 325 + i * 14, mc -> mc.player.closeContainer());
        }
        return t + 356;
    }

    /** The Jet Kit, over an engine with its hood up: as the jets came, then right. */
    private static int jets(int t) {
        Examples.Wild car = Examples.fed("six_appeal");
        Fitted intake = car.build().get(PartSlot.INTAKE);
        t = start(t, car);
        at(t, mc -> {
            server(mc, player -> {
                CARS.getFirst().setBuild(car.build().with(PartSlot.INTAKE, FuelSystems.sized(built("carb_sixpack", "airhorn_short"), PartSlot.THROATS, 38.0)));
                CARS.getFirst().openings().hood(true);
            });
            hold(mc, new ItemStack(ModItems.JET_KIT.get()));
            aim(mc, 0.0, -59.3, -1.0, -1.4, 1.4, -1.8);
        });
        at(t + 24, mc -> {
            mc.options.hideGui = false;
            JetKitScreen.open((CustomCar) mc.level.getEntity(CARS.getFirst().getId()));
        });
        at(t + 32, mc -> shot(mc, "fuel_05_jets"));
        at(t + 33, mc -> {
            mc.player.closeContainer();
            server(mc, player -> CARS.getFirst().setBuild(car.build().with(PartSlot.INTAKE, intake)));
        });
        at(t + 40, mc -> JetKitScreen.open((CustomCar) mc.level.getEntity(CARS.getFirst().getId())));
        at(t + 48, mc -> shot(mc, "fuel_05_jets_right"));
        at(t + 49, mc -> mc.player.closeContainer());
        return t + 52;
    }

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.fed();
        t = start(t, all.toArray(Examples.Wild[]::new));
        at(t, mc -> {
            server(mc, player -> CARS.forEach(car -> car.openings().hood(true)));
            mc.options.fov().set(44);
            aim(mc, 0.0, -58.9, 0.5, -2.0, 5.2, -15.5);
        });
        at(t + 26, mc -> {
            shot(mc, "fuel_06_cars");
            server(mc, player -> CARS.forEach(car -> car.openings().hood(false)));
        });
        for (int i = 0; i < all.size(); i++) {
            double x = (i - (all.size() - 1) / 2.0) * 5.0;
            int n = i;
            boolean rig = all.get(i).type().isHeavyFrame();
            at(t + 27 + i * 24, mc -> {
                mc.options.fov().set(60);
                aim(mc, x, -59.2, -0.5, -2.6, 1.6, rig ? -5.6 : -3.8);
            });
            at(t + 34 + i * 24, mc -> {
                shot(mc, "fuel_06_car_" + n);
                server(mc, player -> CARS.get(n).openings().hood(true));
                mc.options.fov().set(rig ? 32 : 30);
                aim(mc, x, rig ? -58.9 : -59.3, rig ? -1.7 : -1.0, rig ? -3.0 : -1.4, rig ? 3.6 : 2.4, rig ? -0.6 : -1.9);
            });
            at(t + 50 + i * 24, mc -> shot(mc, "fuel_06_car_" + n + "_hood"));
        }
        at(t + 28 + all.size() * 24, mc -> mc.options.fov().set(70));
        return t + 30 + all.size() * 24;
    }

    /** Without a body on them, so that there's something to see of the lines and the tanks: from above and behind, and from underneath. */
    private static int under(int t) {
        for (int i = 0; i < Examples.fed().size(); i++) {
            Examples.Wild each = Examples.fed().get(i);
            int n = i;
            boolean rig = each.type().isHeavyFrame();
            t = start(t);
            at(t, mc -> server(mc, player -> {
                Build build = each.build();
                for (PartSlot slot : build.slots()) {
                    build = switch (slot.kind) {
                        case ENGINE, INTAKE, PUMP, FUEL_LINES, TANK, TRANSMISSION, DRIVETRAIN, DIFFERENTIAL, SUSPENSION, RIM, TIRE, BOOST, CHARGE_PIPES, INTERCOOLER, BLOW_OFF, EXHAUST, RADIATOR, IGNITION, ALTERNATOR -> build;
                        default -> build.without(slot);
                    };
                }
                for (int k = 0; k < 2; k++) {
                    CustomCar car = custom(player.serverLevel(), each.type(), build, k * 6.0 - 3.0, 0.5, 180.0F);
                    car.setNoGravity(true);
                    car.setPos(car.getX(), k == 0 ? -60.0 : -57.2, car.getZ());
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> {
                mc.options.fov().set(rig ? 40 : 32);
                aim(mc, -3.0, -59.5, 0.9, 2.0, 2.4, rig ? 4.6 : 2.8);
            });
            at(t + 20, mc -> {
                shot(mc, "fuel_07_" + n + "_above");
                aim(mc, -3.0, -59.4, rig ? -1.8 : -0.9, -1.5, 1.9, rig ? -3.0 : -2.0);
            });
            at(t + 27, mc -> {
                shot(mc, "fuel_07_" + n + "_front");
                aim(mc, 3.0, -56.9, 0.8, 1.8, -2.4, rig ? 4.4 : 2.8);
            });
            at(t + 34, mc -> shot(mc, "fuel_07_" + n + "_under"));
            t += 36;
        }
        at(t, mc -> mc.options.fov().set(70));
        return t + 1;
    }

    /** What goes on the engine of each frame that takes it, with the hood and the fenders off. */
    private static int frames(int t) {
        List<CarType> types = Arrays.stream(CarType.values()).filter(type -> type.isCustom() && FrameKind.of(type).has(PartSlot.FUEL_LINES)).toList();
        String[] engines = {"engine_i4", "engine_v8", "engine_flat4", "engine_v6", "engine_rotary", "engine_i6", "engine_v12", "engine_big_v8"};
        String[] intakes = {"carb_each airhorn_long", "carb_four airhorn_cleaner", "injection_port ", "carb_sixpack airhorn_short", "injection_throttles airhorn_short", "carb_double airhorn_scoop", "injection_direct ",
                "injection_throttle_body airhorn_cleaner"};
        for (int i = 0; i < types.size(); i++) {
            CarType type = types.get(i);
            int n = i;
            t = start(t);
            at(t, mc -> server(mc, player -> {
                for (int k = 0; k < 2; k++) {
                    int c = n * 2 + k;
                    boolean diesel = com.reiko.cars.custom.Engines.isDiesel(Examples.of(type).part(PartSlot.ENGINE)) && type.isHeavyFrame();
                    String[] words = intakes[(c + n / 4) % 8].split(" ", 2);
                    Build build = Examples.of(type).with(PartSlot.INTAKE, diesel ? built("injection_diesel", "") : built(words[0], words[1].trim())).with(PartSlot.FUEL_PUMP, built(diesel ? "pumpbody_heavy" : c % 3 == 0 ? "pumpbody_mechanical" : c % 3 == 1 ? "pumpbody_inline" : "pumpbody_twin", ""))
                            .with(PartSlot.FUEL_LINES, tight(k == 0 ? "fuelline_braided" : "fuelline_steel"));
                    Fitted tank = tight(k == 0 ? "fueltank_aluminum" : "fueltank_cell");
                    build = TankShape.refusal(FrameKind.of(type), tank) == null ? build.with(PartSlot.FUEL_TANK, tank) : build;
                    build = diesel ? build : build.with(PartSlot.ENGINE, tight(engines[c % 8])).without(PartSlot.BOOST);
                    for (PartSlot off : new PartSlot[] {PartSlot.HOOD, PartSlot.FENDERS, PartSlot.FRONT_END, PartSlot.GRILLE, PartSlot.HEADLIGHTS, PartSlot.FRONT_BUMPER}) {
                        build = build.without(off);
                    }
                    CustomCar car = custom(player.serverLevel(), type, build, k * 5.0 - 2.5, 0.5, 180.0F);
                    car.setOwner(player);
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> {
                mc.options.fov().set(34);
                boolean back = FrameKind.of(type).places("engine").getFirst().turned();
                aim(mc, 0.0, -59.4, back ? 1.6 : -0.8, 1.6, 2.9, back ? 4.6 : -4.6);
            });
            at(t + 16, mc -> shot(mc, "fuel_08_" + String.format("%02d", n) + "_" + type.id()));
            t += 17;
        }
        at(t, mc -> mc.options.fov().set(70));
        return t + 1;
    }

    private static int parts(int t) {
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
        String[] parts = {"carb_four", "injector_multihole", "pumpbody_twin", "fueltank_cell", "fuelline_braided"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + i * 14, mc -> {
                DevShowcase.showPart(mc, id, CustomParts.get(id).group(), Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12 + i * 14, mc -> shot(mc, "fuel_09_" + id));
        }
        at(t + parts.length * 14, mc -> mc.player.closeContainer());
        return t + parts.length * 14 + 4;
    }

    /** On the rollers: too little carburetor and jets that are all wrong, and then what it ought to have. */
    private static int dyno(int t) {
        BlockPos console = new BlockPos(3, -60, 3);
        Examples.Wild car = Examples.fed("six_appeal");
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
            CustomCar put = custom(level, car.type(), car.build().with(PartSlot.INTAKE, FuelSystems.sized(built("carb_four", ""), PartSlot.THROATS, 32.0)), 0.2, 0.4 - car.type().length * 0.3, 180.0F);
            put.setOwner(player);
            put.setColor(car.color());
            CARS.add(put);
        }));
        at(t + 16, mc -> aim(mc, 3.5, -58.6, 3.8, 0.3, 0.3, 1.7));
        at(t + 24, mc -> {
            mc.options.hideGui = false;
            DevShowcase.press(mc, mc.options.keyUse, true);
        });
        at(t + 26, mc -> DevShowcase.press(mc, mc.options.keyUse, false));
        at(t + 36, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 238, mc -> DevShowcase.hover(mc, 4.0, 4.0));
        at(t + 244, mc -> shot(mc, "fuel_10_dyno_before"));
        at(t + 245, mc -> server(mc, player -> CARS.getFirst().setBuild(car.build())));
        at(t + 250, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 459, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 10, mc.getWindow().getGuiScaledHeight() / 2.0 - 40));
        at(t + 462, mc -> shot(mc, "fuel_10_dyno"));
        at(t + 463, mc -> mc.player.closeContainer());
        return t + 465;
    }

    /** At the wheel of the one with a throttle for every cylinder. */
    private static int drive(int t) {
        t = start(t, Examples.fed("deep_breath"));
        at(t, mc -> server(mc, player -> {
            CustomCar car = CARS.getFirst();
            car.moveTo(0.5, -60.0, 24.5, 180.0F, 0.0F);
            player.startRiding(car, true);
        }));
        at(t + 8, mc -> {
            mc.options.hideGui = false;
            DevShowcase.turnHead(mc, 180.0F, 10.0F);
            mc.options.keyUp.setDown(true);
        });
        at(t + 30, mc -> shot(mc, "fuel_11_drive"));
        at(t + 45, mc -> mc.options.keyUp.setDown(false));
        return t + 55;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(5).split(",")) : List.of();
        int t = 20;
        java.util.Map<String, java.util.function.IntUnaryOperator> all = new java.util.LinkedHashMap<>();
        all.put("stands", FuelShowcase::stands);
        all.put("bench", FuelShowcase::bench);
        all.put("jets", FuelShowcase::jets);
        all.put("cars", FuelShowcase::cars);
        all.put("under", FuelShowcase::under);
        all.put("parts", FuelShowcase::parts);
        all.put("drive", FuelShowcase::drive);
        all.put("frames", FuelShowcase::frames);
        all.put("dyno", FuelShowcase::dyno);
        for (var each : all.entrySet()) {
            if (only.isEmpty() || only.contains(each.getKey())) {
                t = each.getValue().applyAsInt(t);
            }
        }
        at(t + 5, mc -> mc.stop());
    }
}
