package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.client.electric.hand.HandBenchScreen;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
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
import com.reiko.cars.registry.ModBlocks;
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

/** DEV ONLY: motors wound and batteries made by hand: {@code ./gradlew runClient -Pshowcase=hand:benches}, or screens, wind, magnets, bars, cells, wall, stands, bikes, cars. */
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
}
