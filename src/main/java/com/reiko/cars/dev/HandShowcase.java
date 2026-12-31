package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.client.electric.hand.HandBenchScreen;
import com.reiko.cars.client.plan.PlannerScreen;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.electric.hand.CellPreset;
import com.reiko.cars.electric.hand.CellWork;
import com.reiko.cars.electric.hand.CoilPreset;
import com.reiko.cars.electric.hand.HandBench;
import com.reiko.cars.electric.hand.HandDesign;
import com.reiko.cars.electric.hand.HandWork;
import com.reiko.cars.electric.hand.RotorWork;
import com.reiko.cars.electric.hand.StatorWork;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.tuning.Livery;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: motors wound and batteries made by hand: {@code ./gradlew runClient -Pshowcase=hand:benches}, or screens, wind, magnets, bars, cells, wall, stands, bikes, cars, drawn, plan, guide. */
final class HandShowcase {
    private static final BlockPos WINDING = new BlockPos(0, -60, 0);
    private static final BlockPos CELL = new BlockPos(2, -60, 0);

    private HandShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                for (HandBench bench : HandBench.values()) {
                    player.serverLevel().setBlock(where(bench), block(bench).defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
                }
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("benches", "screens", "wind", "magnets", "bars", "cells", "wall", "stands", "bikes", "cars") : only) {
            t = switch (one) {
                case "benches" -> benches(t);
                case "screens" -> screens(t);
                case "wind" -> make(t, CoilPreset.STREET.design, "wind");
                case "windflat" -> make(t, CoilPreset.SQUARE_DEAL.design, "windflat");
                case "magnets" -> make(t, CoilPreset.BEAR_HUG.design, "magnets");
                case "bars" -> make(t, CoilPreset.BIRD_CAGE.design, "bars");
                case "cells" -> make(t, CellPreset.EVERYDAY.design, "cells");
                case "bags" -> make(t, CellPreset.LONG_WAY_ROUND.design, "bags");
                case "wall" -> wall(t);
                case "bikes" -> finished(t, true);
                case "cars" -> finished(t, false);
                case "drawn" -> drawn(t);
                case "toys" -> toys(t);
                case "plan" -> plan(t);
                case "guide" -> guide(t);
                default -> stands(t);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static Block block(HandBench bench) {
        return bench == HandBench.CELL ? ModBlocks.CELL_BENCH.get() : ModBlocks.WINDING_BENCH.get();
    }

    private static BlockPos where(HandBench bench) {
        return bench == HandBench.CELL ? CELL : WINDING;
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "hand_" + name));
    }

    private static void open(int time, HandBench bench) {
        BlockPos pos = where(bench);
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, pos.getX() + 0.5, -59.0, 0.6, 0.3, 0.9, 2.0);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(pos).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static int benches(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 1.5, -59.25, 0.5, 0.5, 0.9, 2.6);
        });
        snap(t + 12, "benches");
        at(t + 13, mc -> server(mc, player -> {
            for (HandBench bench : HandBench.values()) {
                player.serverLevel().setBlock(where(bench), player.serverLevel().getBlockState(where(bench)).setValue(BlockStateProperties.LIT, true), 3);
            }
        }));
        snap(t + 30, "benches_lit");
        at(t + 31, mc -> server(mc, player -> {
            for (HandBench bench : HandBench.values()) {
                player.serverLevel().setBlock(where(bench), player.serverLevel().getBlockState(where(bench)).setValue(BlockStateProperties.LIT, false), 3);
            }
        }));
        return t + 34;
    }

    /** What there is to draw up. */
    private static int screens(int t) {
        int now = t;
        for (HandBench bench : HandBench.values()) {
            open(now, bench);
            List<HandDesign> designs = bench == HandBench.CELL ? List.of(CellPreset.EVERYDAY.design, CellPreset.LONG_WAY_ROUND.design, CellPreset.OLD_FAITHFUL.design, CellPreset.SHORT_FUSE.design)
                    : List.of(CoilPreset.STREET.design, CoilPreset.SQUARE_DEAL.design, CoilPreset.STUMP_PULLER.design, CoilPreset.WHIRLWIND.design, CoilPreset.BEAR_HUG.design, CoilPreset.BIRD_CAGE.design);
            for (int i = 0; i < designs.size(); i++) {
                HandDesign design = designs.get(i);
                int n = i;
                at(now + 12 + i * 8, mc -> ((HandBenchScreen) mc.screen).show(design, new int[] {1, 4, 12, 2}[n % 4], n % 2 == 0));
                snap(now + 18 + i * 8, "screen_" + bench.id + "_" + (i + 1));
            }
            now += 14 + designs.size() * 8;
            at(now, mc -> mc.player.closeContainer());
            now += 4;
        }
        return now;
    }

    /** Somebody practiced at it, from the start to the end. */
    private static int make(int t, HandDesign design, String name) {
        open(t, design.bench());
        at(t + 12, mc -> {
            HandBenchScreen screen = (HandBenchScreen) mc.screen;
            screen.show(design, 1, false);
            screen.start();
        });
        boolean[] taken = new boolean[8];
        int steps = 0;
        HandWork whole = design.work();
        while (!whole.isOver()) {
            whole.step(whole.practiced());
            steps++;
        }
        int all = steps + 24;
        for (int i = 14; i < all; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof HandBenchScreen screen) || screen.work() == null) {
                    return;
                }
                HandWork work = screen.work();
                screen.input(work.practiced());
                int which = switch (work) {
                    case StatorWork stator -> stator.stage().equals("varnish") ? stator.oven().set() > 0.4F ? 3 : -1 : stator.done() == 0 && stator.wound() > 0.55F ? 0 : stator.done() == 2 && stator.wound() > 0.85F ? 1 : stator.done() == 3 && stator.isPaused() ? 2 : -1;
                    case RotorWork rotor -> rotor.oven().heat() > 0.0F ? rotor.oven().set() > 0.4F ? 3 : -1 : rotor.done() == 0 && rotor.height() < 0.7F ? 0 : rotor.done() == 3 && rotor.height() < 0.25F ? 1 : rotor.done() == 5 && rotor.height() > 0.6F && rotor.height() < 0.9F ? 2 : -1;
                    case CellWork cells -> switch (cells.at()) {
                        case ROLL -> cells.rolled() > 0.6F ? 0 : -1;
                        case FILL -> cells.level() > 0.6F ? 1 : -1;
                        case WELD -> cells.welds() == 2 && cells.heat() > 0.4F ? 2 : cells.welds() == 5 && cells.heat() > 0.4F ? 3 : -1;
                    };
                    default -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "hand_" + name + "_" + (which + 1));
                }
            });
        }
        at(t + all + 2, mc -> com.reiko.cars.ReikoCars.LOGGER.info("[hand] {} came out at {}, in {} steps: {}", name, ((HandBenchScreen) mc.screen).work().score(), ((HandBenchScreen) mc.screen).work().steps(),
                ((HandBenchScreen) mc.screen).work().verdict()));
        snap(t + all + 8, name + "_5done");
        at(t + all + 9, mc -> mc.player.closeContainer());
        return t + all + 12;
    }

    private static void hang(ServerLevel level, BlockPos back, net.minecraft.world.item.ItemStack stack) {
        level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        ItemFrame frame = new ItemFrame(level, back.south(), Direction.SOUTH);
        frame.setItem(stack, false);
        frame.setInvisible(true);
        level.addFreshEntity(frame);
    }

    /** One of every ready-made design on a wall. */
    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (CoilPreset preset : CoilPreset.values()) {
                    int i = preset.ordinal();
                    hang(player.serverLevel(), new BlockPos(40 + i % 6, -56 - i / 6, 60), CustomPartItem.fresh(preset.design.made()));
                }
                for (CellPreset preset : CellPreset.values()) {
                    hang(player.serverLevel(), new BlockPos(40 + preset.ordinal(), -58, 60), CustomPartItem.fresh(preset.design.made()));
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(46);
            aim(mc, 43.0, -56.5, 61.0, 0.0, 0.0, 4.0);
        });
        snap(t + 24, "wall");
        at(t + 25, mc -> mc.options.fov().set(70));
        return t + 28;
    }

    /** Housings on stands, with what's been made by hand in them. */
    private static int stands(int t) {
        List<Fitted> motors = List.of(motor("block_electric", CoilPreset.STREET, CoilPreset.EVERY_OTHER, false), motor("block_electric_dual", CoilPreset.GILDED, CoilPreset.WHIRLWIND, false),
                motor("block_hub_motor", CoilPreset.STUMP_PULLER, CoilPreset.BEAR_HUG, false), motor("block_electric_rig", CoilPreset.SCREAMER, CoilPreset.BIRD_CAGE, true));
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < motors.size(); i++) {
                    BlockPos at = new BlockPos(20 + i * 3, -60, 0);
                    player.serverLevel().setBlock(at, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH), 3);
                    ((EngineStandBlockEntity) player.serverLevel().getBlockEntity(at)).put(CustomPartItem.stack(motors.get(i)));
                }
            });
        });
        for (int i = 0; i < motors.size(); i++) {
            double x = 20.5 + i * 3;
            int now = t + 12 + i * 12;
            at(now, mc -> {
                mc.options.fov().set(46);
                aim(mc, x, -59.35, 0.5, 0.9, 0.7, 1.4);
            });
            snap(now + 10, "stand_" + (i + 1));
        }
        int end = t + 13 + motors.size() * 12;
        at(end, mc -> mc.options.fov().set(70));
        return end + 2;
    }

    private static Fitted motor(String housing, CoilPreset coils, CoilPreset rotor, boolean whole) {
        Fitted out = Engines.stock(CustomParts.get(housing), Grade.STOCK);
        out = out.withInside(out.inside().with(PartSlot.STATOR, Fitted.tight(coils.design.made())).with(PartSlot.ROTOR, Fitted.tight(rotor.design.made())));
        return whole ? out : out.withInside(out.inside().without(PartSlot.INVERTER).without(PartSlot.MOTOR_COOLING));
    }

    /** The finished ones: from in front, from the other side, and up close. */
    private static int finished(int t, boolean bikes) {
        List<Examples.Wild> all = Examples.wound().stream().filter(each -> each.type().isBike() == bikes).toList();
        double z = bikes ? 80.0 : 40.0;
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.35, z, 3.6, 1.1, 6.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild each = all.get(i);
                    custom(player.serverLevel(), each.type(), each.build(), 40.0 + i * 14.0, z, 0.0F).setColor(each.color());
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 24 + i * 50;
            at(now, mc -> {
                mc.options.fov().set(38);
                aim(mc, x, bikes ? -59.5 : -59.35, z + 0.2, bikes ? 2.6 : 3.6, 1.1, bikes ? 1.6 : each.type().length / 2.0 + 3.6);
            });
            snap(now + 12, "car_" + each.id());
            at(now + 13, mc -> aim(mc, x, bikes ? -59.35 : -59.35, z, bikes ? -1.6 : -3.6, bikes ? 0.7 : 1.1, bikes ? 0.6 : -each.type().length / 2.0 - 3.6));
            snap(now + 24, "far_" + each.id());
            at(now + 25, mc -> aim(mc, x, -59.35, z + 0.15, bikes ? 1.3 : 2.4, bikes ? 0.35 : 0.2, bikes ? 0.15 : 0.4));
            snap(now + 36, "near_" + each.id());
            at(now + 37, mc -> aim(mc, x, -59.35, z - 0.1, bikes ? -1.2 : 1.6, bikes ? 0.25 : 0.2, bikes ? 0.1 : 0.3));
            snap(now + 48, "side_" + each.id());
        }
        at(t + 25 + all.size() * 50, mc -> mc.options.fov().set(70));
        return t + 26 + all.size() * 50;
    }

    /** On motorcycles somebody's drawn: whatever case there's room for, with a big motor if that fits. */
    private static int drawn(int t) {
        List<Examples.Wild> all = Examples.drawn();
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.35, 120.0, 3.6, 1.1, 6.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild each = all.get(i);
                    custom(player.serverLevel(), each.type(), electric(each), 40.0 + i * 14.0, 120.0, 0.0F).setColor(each.color());
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            double x = 40.0 + i * 14.0;
            int now = t + 24 + i * 26;
            at(now, mc -> {
                mc.options.fov().set(38);
                aim(mc, x, -59.5, 120.2, 2.4, 0.7, 0.8);
            });
            snap(now + 12, "drawn_" + all.get(i).id());
            at(now + 13, mc -> aim(mc, x, -59.35, 120.0, -2.2, 0.5, 0.2));
            snap(now + 24, "drawn_" + all.get(i).id() + "_far");
        }
        at(t + 25 + all.size() * 26, mc -> mc.options.fov().set(70));
        return t + 26 + all.size() * 26;
    }

    /** The big motor in every off-road toy there's room for it in. */
    private static int toys(int t) {
        List<CarType> all = java.util.Arrays.stream(CarType.values()).filter(CarType::isToy).filter(type -> FrameKind.of(type).takes(PartSlot.ENGINE, CustomParts.get("block_hub_dual"))).toList();
        List<CarType> on = new java.util.ArrayList<>();
        for (CarType type : all) {
            Build build = Examples.of(type);
            for (PartSlot slot : List.of(PartSlot.ENGINE, PartSlot.INTAKE, PartSlot.IGNITION, PartSlot.ALTERNATOR, PartSlot.BATTERY, PartSlot.FUEL_PUMP, PartSlot.EXHAUST, PartSlot.RADIATOR, PartSlot.HOOD)) {
                build = build.without(slot);
            }
            Fitted big = Engines.stock(CustomParts.get("block_hub_dual"), Grade.STOCK);
            net.minecraft.network.chat.Component why = Assembly.refusal(FrameKind.of(type), build, PartSlot.ENGINE, big);
            build = build.with(PartSlot.ENGINE, big).with(PartSlot.TRANSMISSION, Fitted.tight(CustomParts.get("gearbox_single"))).with(PartSlot.FUEL_TANK, Fitted.tight(CustomParts.get("pack_quad")));
            BuildStats stats = new BuildStats(FrameKind.of(type), build);
            com.reiko.cars.ReikoCars.LOGGER.info("[hand] {}: {}, {} hp, {} blocks a tick, runs: {}", type.id(), why == null ? "goes" : why.getString(), stats.horsepower, stats.topSpeed, stats.canRun());
            if (why != null) {
                continue;
            }
            Build made = build;
            double x = 40.0 + on.size() * 14.0;
            int now = t + 24 + on.size() * 26;
            on.add(type);
            at(t, mc -> {
                mc.options.hideGui = true;
                aim(mc, 40.0, -59.35, 120.0, 3.6, 1.1, 6.0);
                server(mc, player -> custom(player.serverLevel(), type, made, x, 120.0, 0.0F).setColor(0xD8432F));
            });
            at(now, mc -> {
                mc.options.fov().set(45);
                aim(mc, x, -59.4, 120.2, 2.2, 1.3, 1.6);
            });
            snap(now + 12, "toy_" + type.id());
            at(now + 13, mc -> aim(mc, x, -59.35, 120.0, -2.2, 1.5, -1.8));
            snap(now + 24, "toy_" + type.id() + "_back");
        }
        at(t + 25 + on.size() * 26, mc -> mc.options.fov().set(70));
        return t + 26 + on.size() * 26;
    }

    /** {@code bike} with its engine and its tank out, and a motor and a battery in. */
    private static Build electric(Examples.Wild bike) {
        FrameKind frame = Planner.frame(bike.type(), bike.build());
        Build build = bike.build();
        for (PartSlot slot : List.of(PartSlot.INTAKE, PartSlot.IGNITION, PartSlot.ALTERNATOR, PartSlot.BATTERY, PartSlot.FUEL_PUMP, PartSlot.EXHAUST, PartSlot.RADIATOR)) {
            build = build.without(slot);
        }
        Fitted big = Engines.stock(CustomParts.get("block_hub_dual"), Grade.STOCK);
        build = build.with(PartSlot.ENGINE, Assembly.refusal(frame, build.without(PartSlot.ENGINE), PartSlot.ENGINE, big) == null ? big : Engines.stock(CustomParts.get("block_hub_motor"), Grade.STOCK))
                .with(PartSlot.TRANSMISSION, Fitted.tight(CustomParts.get("gearbox_single")));
        List<CustomPart> cases = java.util.stream.Stream.of("pack_bike_six", "pack_bike_two", "pack_bike").map(CustomParts::get).filter(part -> frame.takes(PartSlot.FUEL_TANK, part)).toList();
        com.reiko.cars.ReikoCars.LOGGER.info("[hand] {} has a backbone {} long: {} and {}", bike.id(), frame.backbone, cases.getFirst().id(), build.part(PartSlot.ENGINE).id());
        build = build.with(PartSlot.FUEL_TANK, Fitted.tight(cases.getFirst()).withColor(bike.color())).with(PartSlot.CHARGE_PORT, Fitted.tight(CustomParts.get("port_home")));
        for (PartSlot slot : PartSlot.MODULES.subList(0, (int) cases.getFirst().stat("modules"))) {
            build = build.with(slot, Fitted.tight(CellPreset.EVERYDAY.design.made())).with(PartSlot.PACK_MANAGER, Fitted.tight(CustomParts.get("bms_smart")))
                    .with(PartSlot.PACK_COOLER, Fitted.tight(CustomParts.get("cooler_fan")));
        }
        return build;
    }

    /** What the planner has to pick from. */
    private static int plan(int t) {
        Examples.Wild bike = Examples.wound("current_affair");
        at(t, mc -> {
            mc.options.hideGui = false;
            DevShowcase.hover(mc, 2.0, 2.0);
            PlannerScreen.look(false, 215.0F, 20.0F);
            PlannerScreen.open(null, new Blueprint("Current Affair", "", bike.type(), bike.build(), bike.color(), Livery.PLAIN), null);
        });
        t++;
        for (PartSlot slot : List.of(PartSlot.ENGINE, PartSlot.FUEL_TANK, PartSlot.MODULE_1, PartSlot.CHARGE_PORT)) {
            at(t, mc -> ((PlannerScreen) mc.screen).show(slot, null));
            snap(t + 8, "plan_" + slot.id());
            t += 10;
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }

    /** What the Car Manual says of all this. */
    private static int guide(int t) {
        for (String entry : List.of("own_motors", "own_cells", "bike_electric")) {
            for (int page = 0; page < (entry.equals("bike_electric") ? 6 : entry.equals("own_cells") ? 8 : 10); page += 2) {
                int from = page;
                at(t, mc -> vazkii.patchouli.api.PatchouliAPI.get().openBookEntry(com.reiko.cars.ReikoCars.id("car_manual"), com.reiko.cars.ReikoCars.id("custom/" + entry), from));
                snap(t + 8, "guide_" + entry + "_" + page);
                t += 10;
            }
        }
        at(t, mc -> mc.setScreen(null));
        return t + 2;
    }
}
