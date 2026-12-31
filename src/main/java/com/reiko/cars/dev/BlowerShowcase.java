package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.blower.BlowerBenchBlock;
import com.reiko.cars.blower.Blowers;
import com.reiko.cars.blower.Pulleys;
import com.reiko.cars.blower.RotorCut;
import com.reiko.cars.blower.RotorFit;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.blower.BlowerBenchScreen;
import com.reiko.cars.custom.Assembly;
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
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.turbo.Sizes;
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

/** Superchargers built up by hand: ./gradlew runClient -Pshowcase=blower (or blower:stands, bench, cars, parts, drive, frames, dyno). */
final class BlowerShowcase {
    private static final List<CustomCar> CARS = new ArrayList<>();
    private static final BlockPos BENCH = new BlockPos(4, -60, 4);

    private BlowerShowcase() {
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

    private static Fitted blower(String id, @org.jetbrains.annotations.Nullable RotorCut cut, String... parts) {
        Fitted made = Cases.with(CustomParts.get(id), Grade.STOCK, java.util.Arrays.stream(parts).map(CustomParts::get).toArray(CustomPart[]::new));
        return cut == null ? made : Blowers.cut(made, cut);
    }

    private static RotorCut cut(double inches, RotorCut.Lobes lobes, int twist) {
        return new RotorCut(inches, lobes, twist, 7, RotorCut.Even.DEAD);
    }

    /** Going together on the Engine Stand; then the four sorts, each with something else in it. */
    private static int stands(int t) {
        t = start(t);
        at(t, mc -> server(mc, player -> {
            Fitted whole = blower("blowercase_big", cut(11.0, RotorCut.Lobes.THREE, 80), "blowerrotors_billet", "blowernose_heavy", "blowergears_straight", "blowerbypass_race");
            for (int stage = 0; stage < 6; stage++) {
                Build inside = Build.EMPTY;
                for (int i = 0; i <= stage; i++) {
                    PartSlot slot = List.of(PartSlot.BLOWER_BEARINGS, PartSlot.BLOWER_ROTORS, PartSlot.BLOWER_GEARS, PartSlot.BLOWER_NOSE, PartSlot.BLOWER_BASE, PartSlot.BLOWER_BYPASS).get(i);
                    inside = inside.with(slot, whole.inside().get(slot));
                }
                DevShowcase.stand(player.serverLevel(), stage * 2 - 5, 20, whole.withInside(inside));
            }
            DevShowcase.stand(player.serverLevel(), -6, 27, blower("blowercase_compact", cut(4.0, RotorCut.Lobes.FOUR, 160), "blowerrotors_coated", "blowernose_clutch", "blowerbase_cooled"));
            DevShowcase.stand(player.serverLevel(), -2, 27, blower("blowercase_big", cut(16.0, RotorCut.Lobes.TWO, 60), "blowerrotors_magnesium", "blowernose_heavy", "blowerbase_race"));
            DevShowcase.stand(player.serverLevel(), 2, 27, blower("blowercase_screw", cut(9.0, RotorCut.Lobes.FOUR_SIX, 240), "blowerrotors_billet", "blowernose_heavy", "blowerbypass_panel"));
            DevShowcase.stand(player.serverLevel(), 6, 27, Blowers.sized(blower("blowercase_head", null, "compwheel_billet", "compcover_ported", "blowernose_plain"), 84, Sizes.Balanced.GOOD));
        }));
        at(t + 1, mc -> {
            mc.options.fov().set(42);
            aim(mc, 0.5, -59.4, 20.5, 1.6, 3.6, 7.6);
        });
        at(t + 20, mc -> shot(mc, "blower_01_stages"));
        double[] xs = {-5.5, -1.5, 2.5, 6.5};
        for (int i = 0; i < 4; i++) {
            int n = i;
            at(t + 21 + i * 16, mc -> {
                mc.options.fov().set(50);
                aim(mc, xs[n], -59.0, 28.0, 1.5, 0.9, 1.3);
            });
            at(t + 28 + i * 16, mc -> shot(mc, "blower_02_stand_" + n));
            at(t + 29 + i * 16, mc -> aim(mc, xs[n], -59.1, 27.7, 0.3, 1.8, -0.6));
            at(t + 36 + i * 16, mc -> shot(mc, "blower_02_stand_" + n + "_top"));
        }
        at(t + 86, mc -> mc.options.fov().set(70));
        return t + 88;
    }

    /** The bench, and its screen: rotors to cut, screws, the same being fitted by somebody who goes by the gauge, and a pulley of each sort. */
    private static int bench(int t) {
        t = start(t);
        at(t, mc -> {
            server(mc, player -> player.serverLevel().setBlockAndUpdate(BENCH, ModBlocks.BLOWER_BENCH.get().defaultBlockState().setValue(BlowerBenchBlock.FACING, Direction.NORTH)));
            hold(mc, Fitted.tight(CustomParts.get("blowerrotors_billet")));
        });
        at(t + 1, mc -> aim(mc, 4.5, -59.5, 4.5, -0.8, 0.8, -1.3));
        at(t + 24, mc -> shot(mc, "blower_03_bench"));
        at(t + 25, mc -> {
            mc.options.hideGui = false;
            BlowerBenchScreen.open(BENCH);
        });
        at(t + 32, mc -> shot(mc, "blower_04_cut"));
        at(t + 33, mc -> mc.player.closeContainer());
        Object[][] others = {{"blowerrotors_magnesium", new RotorCut(10.0, RotorCut.Lobes.FOUR_SIX, 240, 5, RotorCut.Even.ROUGH).setting()}, {"blowerpulley_billet", Pulleys.BLOWER.nearest(3.4)},
                {"crankpulley_steel", Pulleys.CRANK.nearest(8.0)}};
        for (int i = 0; i < others.length; i++) {
            Object[] each = others[i];
            at(t + 34 + i * 14, mc -> hold(mc, Fitted.tight(CustomParts.get((String) each[0])).withSetting((Integer) each[1])));
            at(t + 40 + i * 14, mc -> BlowerBenchScreen.open(BENCH));
            at(t + 46 + i * 14, mc -> shot(mc, "blower_04_" + each[0]));
            at(t + 47 + i * 14, mc -> mc.player.closeContainer());
        }
        int f = t + 34 + others.length * 14;
        at(f, mc -> hold(mc, Fitted.tight(CustomParts.get("blowerrotors_billet")).withSetting(new RotorCut(9.0, RotorCut.Lobes.THREE, 80, 3, RotorCut.Even.ROUGH).setting())));
        at(f + 6, mc -> BlowerBenchScreen.open(BENCH));
        at(f + 12, mc -> shot(mc, "blower_05_rough"));
        for (int i = 0; i < 30; i++) {
            at(f + 13 + i, mc -> {
                if (mc.screen instanceof BlowerBenchScreen screen && RotorFit.off(screen.room()) > RotorFit.DEAD) {
                    double[] room = screen.room();
                    int tightest = 0;
                    for (int k = 1; k < room.length; k++) {
                        tightest = room[k] < room[tightest] ? k : tightest;
                    }
                    screen.turnTo(tightest);
                    screen.grind(tightest, RotorFit.off(room) < 0.8);
                }
            });
        }
        at(f + 18, mc -> shot(mc, "blower_05_grinding"));
        at(f + 60, mc -> shot(mc, "blower_05_even"));
        at(f + 61, mc -> mc.player.closeContainer());
        return f + 63;
    }

    private static int cars(int t) {
        List<Examples.Wild> all = Examples.driven();
        t = start(t, all.toArray(Examples.Wild[]::new));
        at(t, mc -> aim(mc, 0.0, -59.2, 0.5, -5.6, 3.2, -10.6));
        at(t + 26, mc -> shot(mc, "blower_06_cars"));
        for (int i = 0; i < all.size(); i++) {
            double x = (i - 1.5) * 6.0;
            int n = i;
            at(t + 27 + i * 34, mc -> {
                mc.options.fov().set(60);
                aim(mc, x, -59.2, -0.5, -3.2, 1.6, -3.6);
            });
            at(t + 34 + i * 34, mc -> {
                shot(mc, "blower_06_car_" + n);
                server(mc, player -> CARS.get(n).openings().hood(true));
                mc.options.fov().set(45);
                aim(mc, x, -59.4, -1.0, -1.7, 2.4, -2.6);
            });
            at(t + 50 + i * 34, mc -> {
                shot(mc, "blower_06_car_" + n + "_hood");
                server(mc, player -> CARS.get(n).setBuild(CARS.get(n).build().without(PartSlot.HOOD).without(PartSlot.FRONT_END).without(PartSlot.FRONT_BUMPER).without(PartSlot.GRILLE)
                        .without(PartSlot.HEADLIGHTS).without(PartSlot.RADIATOR)));
                aim(mc, x, -59.4, -1.6, -1.4, 0.9, -2.4);
            });
            at(t + 59 + i * 34, mc -> shot(mc, "blower_06_car_" + n + "_front"));
        }
        at(t + 166, mc -> mc.options.fov().set(70));
        return t + 168;
    }

    /** What goes under the hood of each frame that takes one, with the hood, the fenders and all that's in front of it off: two sorts at a time. */
    private static int frames(int t) {
        List<CarType> types = java.util.Arrays.stream(CarType.values()).filter(type -> type.isCustom() && FrameKind.of(type).has(PartSlot.BLOWER_BELT)).toList();
        String[] engines = {"engine_i4", "engine_v8", "engine_i6", "engine_big_v8", "engine_v6", "engine_v12", "engine_rotary", "engine_flat4", "engine_i3"};
        for (int i = 0; i < types.size(); i++) {
            CarType type = types.get(i);
            int n = i;
            t = start(t);
            at(t, mc -> server(mc, player -> {
                for (int k = 0; k < 2; k++) {
                    Build build = Examples.of(type).without(PartSlot.CHARGE_PIPES).without(PartSlot.INTERCOOLER).without(PartSlot.BLOW_OFF);
                    int e = (n + k * 4) % engines.length;
                    build = type.isHeavyFrame() || FrameKind.of(type).farm || CustomParts.byId(engines[e]) == null ? build : build.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get(engines[e])));
                    Fitted made = switch ((n + k * 2) % 4) {
                        case 0 -> blower("blowercase_compact", cut(7.0, RotorCut.Lobes.FOUR, 160), "blowerbase_cooled");
                        case 1 -> blower("blowercase_big", cut(12.0, RotorCut.Lobes.THREE, 80), "blowernose_heavy");
                        case 2 -> blower("blowercase_screw", cut(8.0, RotorCut.Lobes.FOUR_SIX, 200), "blowernose_clutch");
                        default -> Blowers.sized(blower("blowercase_head", null, "blowernose_heavy", "compwheel_billet"), 75, Sizes.Balanced.GOOD);
                    };
                    if (Assembly.refusal(FrameKind.of(type), build.without(PartSlot.BOOST).without(PartSlot.HOOD), PartSlot.BOOST, made) != null) {
                        made = blower("blowercase_compact", null);
                    }
                    build = Blowers.driven(build.with(PartSlot.BOOST, made), "crankpulley_billet", 6.0 + n % 3, "blowerpulley_steel", 3.0 + n % 4, List.of("blowerbelt_ribbed", "blowerbelt_wide", "blowerbelt_toothed", "blowerbelt_race").get(n % 4));
                    build = Blowers.isHead(made.part()) ? build.with(PartSlot.CHARGE_PIPES, Fitted.tight(CustomParts.get("chargepipe_aluminum"))).with(PartSlot.INTERCOOLER, Fitted.tight(CustomParts.get(type.isHeavyFrame() ? "intercooler_truck" : "intercooler_front"))) : build;
                    for (PartSlot off : new PartSlot[] {PartSlot.HOOD, PartSlot.FENDERS, PartSlot.FRONT_END, PartSlot.GRILLE, PartSlot.HEADLIGHTS, PartSlot.FRONT_BUMPER, PartSlot.RADIATOR}) {
                        build = build.without(off);
                    }
                    CustomCar car = custom(player.serverLevel(), type, build, k * 5.0 - 2.5, 0.5, 180.0F);
                    car.setOwner(player);
                    CARS.add(car);
                }
            }));
            at(t + 1, mc -> {
                mc.options.fov().set(48);
                boolean back = FrameKind.of(type).places("engine").getFirst().turned();
                aim(mc, 0.0, -59.4, back ? 1.6 : -0.8, 1.6, 2.4, back ? 4.8 : -4.8);
            });
            at(t + 16, mc -> shot(mc, "blower_07_" + String.format("%02d", n) + "_" + type.id()));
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
        String[] parts = {"blowercase_big", "blowerrotors_billet", "crankpulley_steel", "blowerbelt_wide", "blowernose_clutch"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + i * 14, mc -> {
                DevShowcase.showPart(mc, id, CustomParts.get(id).group(), Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 12 + i * 14, mc -> shot(mc, "blower_08_" + id));
        }
        at(t + parts.length * 14, mc -> mc.player.closeContainer());
        return t + parts.length * 14 + 4;
    }

    private static int dyno(int t) {
        BlockPos console = new BlockPos(3, -60, 3);
        Examples.Wild quick = Examples.driven("right_now");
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
        // And again with a smaller pulley on it.
        at(t + 245, mc -> server(mc, player -> {
            CustomCar car = CARS.getFirst();
            car.setBuild(car.build().with(PartSlot.BLOWER_PULLEY, Pulleys.turned(car.build().get(PartSlot.BLOWER_PULLEY), 3.6)));
        }));
        at(t + 250, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(com.reiko.cars.network.DynoActionPayload.RUN, 0)));
        at(t + 459, mc -> DevShowcase.hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 10, mc.getWindow().getGuiScaledHeight() / 2.0 - 40));
        at(t + 462, mc -> shot(mc, "blower_09_dyno"));
        at(t + 463, mc -> mc.player.closeContainer());
        return t + 465;
    }

    /** At the wheel: the boost comes up on the gauge, and in the cabin; then the pedal's let go. */
    private static int drive(int t) {
        t = start(t, Examples.driven("blowhard"));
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
            at(t + 11 + i * 8, mc -> shot(mc, "blower_10_drive_" + n));
        }
        at(t + 45, mc -> mc.options.keyUp.setDown(false));
        at(t + 47, mc -> shot(mc, "blower_10_drive_off"));
        return t + 55;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(DevShowcase.MODE.indexOf(':') + 1).split(",")) : List.of();
        int t = 20;
        java.util.Map<String, java.util.function.IntUnaryOperator> all = new java.util.LinkedHashMap<>();
        all.put("stands", BlowerShowcase::stands);
        all.put("bench", BlowerShowcase::bench);
        all.put("cars", BlowerShowcase::cars);
        all.put("parts", BlowerShowcase::parts);
        all.put("drive", BlowerShowcase::drive);
        all.put("frames", BlowerShowcase::frames);
        all.put("dyno", BlowerShowcase::dyno);
        for (var each : all.entrySet()) {
            if (only.isEmpty() || only.contains(each.getKey())) {
                t = each.getValue().applyAsInt(t);
            }
        }
        at(t + 5, mc -> mc.stop());
    }
}
