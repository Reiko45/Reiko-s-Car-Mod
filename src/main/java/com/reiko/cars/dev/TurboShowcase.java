package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.car.CarType;
import com.reiko.cars.client.turbo.TurboBenchScreen;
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
import com.reiko.cars.plating.Plating;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.TurboBenchBlock;
import com.reiko.cars.turbo.Turbos;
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

/** Turbos built up by hand: ./gradlew runClient -Pshowcase=turbo (or turbo:stands, bench, cars, frames, parts, dyno, drive). */
final class TurboShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final BlockPos BENCH = new BlockPos(4, -60, 4);

    private TurboShowcase() {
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
                    CustomCar car = custom(level, which[i].type(), which[i].build(), (i - (which.length - 1) / 2.0) * 6.0, 0.5, 180.0F);
                    car.setColor(which[i].color());
                    car.setOwner(player);
                    CARS.add(car);
                }
            });
        });
        return t + 1;
    }

    private static void hold(Minecraft mc, Fitted part) {
        server(mc, player -> player.getInventory().setItem(player.getInventory().selected, CustomPartItem.stack(part)));
    }

    private static Fitted turbo(String core, double exhaust, double intake, String... parts) {
        return Turbos.sized(Cases.with(CustomParts.get(core), Grade.STOCK, java.util.Arrays.stream(parts).map(CustomParts::get).toArray(com.reiko.cars.custom.CustomPart[]::new)), exhaust, intake,
                Sizes.Balanced.GOOD, 0);
    }

    /** Going together on the Engine Stand; then the three cores, each with something else in it. */
    private static int stands(int t) {
        t = start(t);
        at(t, mc -> server(mc, player -> {
            Fitted whole = turbo("turbocore_single", 54, 57, "turbobearings_ball", "compwheel_billet");
            for (int stage = 0; stage < 5; stage++) {
                Build inside = Build.EMPTY;
                for (int i = 0; i < new int[] {1, 2, 4, 5, 6}[stage]; i++) {
                    PartSlot slot = List.of(PartSlot.TURBO_BEARINGS, PartSlot.TURBINE_WHEEL, PartSlot.COMPRESSOR_WHEEL, PartSlot.TURBINE_HOUSING, PartSlot.COMPRESSOR_COVER, PartSlot.WASTEGATE).get(i);
                    inside = inside.with(slot, whole.inside().get(slot));
                }
                DevShowcase.stand(player.serverLevel(), stage * 2 - 4, 20, whole.withInside(inside));
            }
            DevShowcase.stand(player.serverLevel(), -4, 27, turbo("turbocore_single", 36, 36, "turbinehousing_twin_scroll", "wastegate_external", "compcover_ported"));
            DevShowcase.stand(player.serverLevel(), 0, 27, turbo("turbocore_twin", 54, 57, "compcover_mouth"));
            DevShowcase.stand(player.serverLevel(), 4, 27, turbo("turbocore_heavy", 105, 114, "compwheel_titanium", "compcover_mouth", "wastegate_race", "turbinehousing_huge"));
        }));
        at(t + 1, mc -> {
            mc.options.fov().set(42);
            aim(mc, 0.5, -59.4, 20.5, 1.6, 3.4, 6.4);
        });
        at(t + 20, mc -> shot(mc, "turbo_01_stages"));
        double[] xs = {-3.5, 0.5, 4.5};
        for (int i = 0; i < 3; i++) {
            int n = i;
            at(t + 21 + i * 16, mc -> {
                mc.options.fov().set(50);
                aim(mc, xs[n], -59.0, 28.0, 1.7, 0.8, n == 0 ? 0.9 : 1.6);
            });
            at(t + 28 + i * 16, mc -> shot(mc, "turbo_02_stand_" + n));
            at(t + 29 + i * 16, mc -> aim(mc, xs[n], -59.1, 27.5, 1.2, 0.7, -1.5));
            at(t + 36 + i * 16, mc -> shot(mc, "turbo_02_stand_" + n + "_back"));
        }
        at(t + 70, mc -> mc.options.fov().set(70));
        return t + 72;
    }

    /** The bench, and its screen with a wheel to cut, one to balance, pipes and an intercooler. */
    private static int bench(int t) {
        t = start(t);
        at(t, mc -> {
            server(mc, player -> player.serverLevel().setBlockAndUpdate(BENCH, ModBlocks.TURBO_BENCH.get().defaultBlockState().setValue(TurboBenchBlock.FACING, Direction.NORTH)));
            hold(mc, Fitted.tight(CustomParts.get("compwheel_billet")));
        });
        at(t + 1, mc -> aim(mc, 4.5, -59.5, 4.5, -0.8, 0.8, -1.3));
        at(t + 24, mc -> shot(mc, "turbo_03_bench"));
        at(t + 25, mc -> {
            mc.options.hideGui = false;
            TurboBenchScreen.open(BENCH);
        });
        at(t + 32, mc -> shot(mc, "turbo_04_cut"));
        at(t + 33, mc -> mc.player.closeContainer());
        at(t + 34, mc -> hold(mc, Fitted.tight(CustomParts.get("compwheel_billet")).withSetting(Sizes.setting(Sizes.WHEEL.nearest(66), Sizes.Balanced.ROUGH))));
        at(t + 40, mc -> TurboBenchScreen.open(BENCH));
        at(t + 80, mc -> {
            if (mc.screen instanceof TurboBenchScreen screen) {
                screen.grind(screen.heavySide(), false);
                screen.grind(screen.heavySide() + 8, false);
                screen.grind(screen.heavySide() - 5, true);
            }
        });
        at(t + 96, mc -> shot(mc, "turbo_04_balance"));
        at(t + 97, mc -> mc.player.closeContainer());
        String[] others = {"chargepipe_titanium", "intercooler_race", "turbinewheel_aluminide"};
        for (int i = 0; i < others.length; i++) {
            String id = others[i];
            at(t + 98 + i * 14, mc -> hold(mc, Fitted.tight(CustomParts.get(id))));
            at(t + 104 + i * 14, mc -> TurboBenchScreen.open(BENCH));
            at(t + 110 + i * 14, mc -> shot(mc, "turbo_04_" + id));
            at(t + 111 + i * 14, mc -> mc.player.closeContainer());
        }
        return t + 142;
    }

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.blown();
        t = start(t, all.toArray(Examples.Wild[]::new));
        at(t, mc -> aim(mc, 0.0, -59.2, 0.5, -5.6, 3.2, -10.6));
        at(t + 26, mc -> shot(mc, "turbo_05_cars"));
        for (int i = 0; i < all.size(); i++) {
            double x = (i - 1.5) * 6.0;
            int n = i;
            at(t + 27 + i * 24, mc -> {
                mc.options.fov().set(60);
                aim(mc, x, -59.2, -0.5, -3.2, 1.6, -3.6);
            });
            at(t + 34 + i * 24, mc -> {
                shot(mc, "turbo_05_car_" + n);
                server(mc, player -> CARS.get(n).openings().hood(true));
                mc.options.fov().set(45);
                aim(mc, x, -59.4, all.get(n).type().isHeavyFrame() ? -1.6 : -1.0, -1.7, all.get(n).type().isHeavyFrame() ? 3.0 : 2.4, -2.6);
            });
            at(t + 50 + i * 24, mc -> shot(mc, "turbo_05_car_" + n + "_hood"));
        }
        at(t + 128, mc -> mc.options.fov().set(70));
        return t + 130;
    }

    /** Chrome pipes and a gold compressor cover: one on a stand, and the same in a car with its hood up. */
    private static int plated(int t) {
        Examples.Wild car = Examples.blown().get(0);
        Plating chrome = new Plating(Plating.Metal.CHROME, Plating.Sheen.MIRROR, 100, 100, null, null);
        Plating gold = new Plating(Plating.Metal.GOLD, Plating.Sheen.MIRROR, 100, 100, null, null);
        Fitted boost = car.build().get(PartSlot.BOOST);
        Fitted shiny = boost.withInside(boost.inside().with(PartSlot.COMPRESSOR_COVER, boost.inside().get(PartSlot.COMPRESSOR_COVER).withPlating(gold)));
        t = start(t, car);
        at(t, mc -> {
            server(mc, player -> {
                CARS.get(0).setBuild(car.build().with(PartSlot.BOOST, shiny).with(PartSlot.CHARGE_PIPES, car.build().get(PartSlot.CHARGE_PIPES).withPlating(chrome)));
                CARS.get(0).openings().hood(true);
                DevShowcase.stand(player.serverLevel(), 0, 20, shiny);
            });
            mc.options.fov().set(45);
            aim(mc, 0.0, -59.4, -1.0, -1.7, 2.4, -2.6);
        });
        at(t + 26, mc -> {
            shot(mc, "turbo_10_plated_hood");
            aim(mc, 0.5, -59.1, 20.5, 1.2, 0.8, 1.2);
        });
        at(t + 36, mc -> {
            shot(mc, "turbo_10_plated_stand");
            mc.options.fov().set(70);
        });
        return t + 38;
    }

    /** What goes under the hood of each frame that takes it, with the hood and the fenders off. */
    private static int frames(int t) {
        List<CarType> types = java.util.Arrays.stream(CarType.values()).filter(type -> type.isCustom() && com.reiko.cars.custom.FrameKind.of(type).has(PartSlot.CHARGE_PIPES)
                && com.reiko.cars.custom.FrameKind.of(type).takes(PartSlot.BOOST, CustomParts.get("turbocore_single"))).toList();
        String[] cores = {"turbocore_single", "turbocore_twin", "turbocore_heavy"};
        String[] engines = {"engine_i4", "engine_v8", "engine_i6"};
        String[] coolers = {"intercooler_front", "intercooler_side", "intercooler_water", "intercooler_race"};
        String[] pipes = {"chargepipe_aluminum", "chargepipe_steel", "chargepipe_titanium", "chargepipe_rubber"};
        for (int i = 0; i < types.size(); i++) {
            CarType type = types.get(i);
            int n = i;
            t = start(t);
            at(t, mc -> server(mc, player -> {
                for (int k = 0; k < 2; k++) {
                    int c = (n + k) % 3;
                    boolean rig = type.isHeavyFrame();
                    Build build = Examples.of(type).with(PartSlot.BOOST, turbo(cores[c], c == 1 ? 45 : c == 0 ? 54 : 84, c == 1 ? 48 : c == 0 ? 60 : 93)).with(PartSlot.CHARGE_PIPES, Fitted.tight(CustomParts.get(pipes[n % 4])))
                            .with(PartSlot.INTERCOOLER, Fitted.tight(CustomParts.get(rig ? "intercooler_truck" : coolers[(n / 2 + k) % 4]))).with(PartSlot.BLOW_OFF, Fitted.tight(CustomParts.get(k == 0 ? "blowoff_vented" : "blowoff_recirculating")));
                    build = rig ? build : build.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get(engines[c])));
                    build = rig || k == 1 ? build : build.with(PartSlot.HOOD, Fitted.tight(CustomParts.get("hood_flat")));
                    for (PartSlot off : new PartSlot[] {PartSlot.HOOD, PartSlot.FENDERS, PartSlot.FRONT_END, PartSlot.GRILLE, PartSlot.HEADLIGHTS, PartSlot.FRONT_BUMPER}) {
                        build = k == 0 ? build : build.without(off);
                    }
                    CustomCar car = custom(player.serverLevel(), type, build, k * 5.0 - 2.5, 0.5, 180.0F);
                    car.setOwner(player);
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> {
                mc.options.fov().set(48);
                boolean back = com.reiko.cars.custom.FrameKind.of(type).places("engine").getFirst().turned();
                aim(mc, 0.0, -59.4, back ? 1.6 : -0.8, 1.6, 2.9, back ? 4.6 : -4.6);
            });
            at(t + 16, mc -> shot(mc, "turbo_06_" + String.format("%02d", n) + "_" + type.id()));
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
        String[] parts = {"turbinehousing_twin_scroll", "turbocore_heavy", "chargepipe_aluminum", "blowoff_antilag"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + i * 14, mc -> {
                DevShowcase.showPart(mc, id, CustomParts.get(id).group(), Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12 + i * 14, mc -> shot(mc, "turbo_07_" + id));
        }
        at(t + parts.length * 14, mc -> mc.player.closeContainer());
        return t + parts.length * 14 + 4;
    }

    private static int dyno(int t) {
        BlockPos console = new BlockPos(3, -60, 3);
        Examples.Wild quick = Examples.blown("early_bird");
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
        // And again with a turbo that's half as big again on it.
        at(t + 245, mc -> server(mc, player -> {
            CustomCar car = CARS.getFirst();
            car.setBuild(car.build().with(PartSlot.BOOST, Turbos.sized(car.build().get(PartSlot.BOOST), 63, 69, Sizes.Balanced.GOOD, 7)));
        }));
        at(t + 250, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 459, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 10, mc.getWindow().getGuiScaledHeight() / 2.0 - 40));
        at(t + 462, mc -> shot(mc, "turbo_08_dyno"));
        at(t + 463, mc -> mc.player.closeContainer());
        return t + 465;
    }

    /** At the wheel: the boost comes up on the gauge, and in the cabin; then the pedal's let go. */
    private static int drive(int t) {
        t = start(t, Examples.blown("both_barrels"));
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
        for (int i = 0; i < 5; i++) {
            int n = i;
            at(t + 11 + i * 8, mc -> shot(mc, "turbo_09_drive_" + n));
        }
        at(t + 45, mc -> mc.options.keyUp.setDown(false));
        at(t + 47, mc -> shot(mc, "turbo_09_drive_off"));
        return t + 55;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(6).split(",")) : List.of();
        int t = 20;
        java.util.Map<String, java.util.function.IntUnaryOperator> all = new java.util.LinkedHashMap<>();
        all.put("stands", TurboShowcase::stands);
        all.put("bench", TurboShowcase::bench);
        all.put("cars", TurboShowcase::cars);
        all.put("parts", TurboShowcase::parts);
        all.put("drive", TurboShowcase::drive);
        all.put("frames", TurboShowcase::frames);
        all.put("dyno", TurboShowcase::dyno);
        all.put("plated", TurboShowcase::plated);
        for (var each : all.entrySet()) {
            if (only.isEmpty() || only.contains(each.getKey())) {
                t = each.getValue().applyAsInt(t);
            }
        }
        at(t + 5, mc -> mc.stop());
    }
}
