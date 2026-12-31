package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockLayout;
import com.reiko.cars.casting.BlockPreset;
import com.reiko.cars.casting.BlockWork;
import com.reiko.cars.client.casting.CastingScreen;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModBlocks;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** DEV ONLY: engine blocks cast by hand, and motorcycle engines on a stand: {@code ./gradlew runClient -Pshowcase=casting:foundry}, or screens, make, wall, stands, cars, bikes. */
final class CastingShowcase {
    private static final BlockPos FOUNDRY = new BlockPos(0, -60, 0);

    private CastingShowcase() {
    }

    static void script(List<String> only) {
        at(20, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(4200);
                player.getInventory().clearContent();
                player.serverLevel().setBlock(FOUNDRY, ModBlocks.ENGINE_FOUNDRY.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 3);
            });
        });
        int t = 24;
        for (String one : only.isEmpty() ? List.of("foundry", "screens", "make", "wall", "stands", "cars", "bikes") : only) {
            t = switch (one) {
                case "foundry" -> foundry(t);
                case "screens" -> screens(t);
                case "make" -> make(t, BlockPreset.EVERYDAY.design, "make");
                case "makebig" -> make(t, BlockPreset.SIXTEEN.design, "makebig");
                case "wall" -> wall(t);
                case "stands" -> stands(t);
                case "cars" -> cars(t, false);
                default -> cars(t, true);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void snap(int time, String name) {
        at(time - 1, mc -> {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        });
        at(time, mc -> shot(mc, "casting_" + name));
    }

    private static CustomPart block(BlockDesign design) {
        return CustomParts.get(BlockDesign.PART).with(design);
    }

    private static void open(int time) {
        at(time, mc -> {
            mc.options.hideGui = false;
            aim(mc, 0.5, -59.0, 0.6, 0.3, 0.9, 2.0);
        });
        at(time + 4, mc -> server(mc, player -> player.serverLevel().getBlockState(FOUNDRY).useWithoutItem(player.serverLevel(), player, new BlockHitResult(Vec3.atCenterOf(FOUNDRY), Direction.SOUTH, FOUNDRY, false))));
        at(time + 8, mc -> DevShowcase.hover(mc, 1.0, 1.0));
    }

    private static int foundry(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.3, 0.5, 0.9, 1.0, 1.9);
        });
        snap(t + 12, "foundry");
        at(t + 13, mc -> server(mc, player -> player.serverLevel().setBlock(FOUNDRY, player.serverLevel().getBlockState(FOUNDRY).setValue(BlockStateProperties.LIT, true), 3)));
        snap(t + 40, "foundry_lit");
        at(t + 41, mc -> server(mc, player -> player.serverLevel().setBlock(FOUNDRY, player.serverLevel().getBlockState(FOUNDRY).setValue(BlockStateProperties.LIT, false), 3)));
        return t + 44;
    }

    /** What there is to draw up, bare and with everything in it. */
    private static int screens(int t) {
        open(t);
        snap(t + 14, "screen_first");
        BlockDesign[] designs = {BlockPreset.SIXTEEN.design, BlockPreset.PANCAKE.design, BlockPreset.HEARTBEAT.design, BlockPreset.LONG_HAUL.design, BlockPreset.HOWLER.design,
            new BlockDesign(BlockLayout.V8, false, 130, 112, BlockDesign.Metal.NETHERITE, BlockDesign.Walls.THICK)};
        for (int i = 0; i < designs.length; i++) {
            BlockDesign design = designs[i];
            boolean whole = i % 2 == 0;
            at(t + 16 + i * 10, mc -> ((CastingScreen) mc.screen).show(design, whole));
            snap(t + 25 + i * 10, "screen_" + (i + 1));
        }
        int end = t + 16 + designs.length * 10;
        at(end, mc -> mc.player.closeContainer());
        return end + 4;
    }

    /** Somebody practiced at it, from the burner to the last cylinder. */
    private static int make(int t, BlockDesign design, String name) {
        open(t);
        at(t + 12, mc -> {
            CastingScreen screen = (CastingScreen) mc.screen;
            screen.show(design, false);
            screen.start();
        });
        boolean[] taken = new boolean[8];
        int long_ = 1000;
        for (int i = 14; i < long_; i++) {
            at(t + i, mc -> {
                if (!(mc.screen instanceof CastingScreen screen) || screen.work() == null) {
                    return;
                }
                BlockWork work = screen.work();
                screen.input(work.practiced());
                int which = switch (work.stage()) {
                    case MELT -> work.heat() > 0.6F ? 0 : -1;
                    case POUR -> work.fill() > 0.75F ? 2 : work.fill() > 0.3F ? 1 : -1;
                    case COOL -> work.cooled() > 0.5F ? 3 : -1;
                    case BORE -> work.bored() == 1 && work.depth() > 0.5F ? 5 : work.bored() == 0 && work.depth() > 0.4F ? 4 : -1;
                    default -> -1;
                };
                if (which >= 0 && !taken[which]) {
                    taken[which] = true;
                    shot(mc, "casting_" + name + "_" + (which + 1));
                }
            });
        }
        at(t + long_, mc -> com.reiko.cars.ReikoCars.LOGGER.info("[casting] {} came out at {}, in {} steps: {}", name, ((CastingScreen) mc.screen).work().score(), ((CastingScreen) mc.screen).work().steps(),
                ((CastingScreen) mc.screen).work().verdict()));
        snap(t + long_ + 2, name + "_7done");
        at(t + long_ + 3, mc -> mc.player.closeContainer());
        return t + long_ + 6;
    }

    private static void hang(ServerLevel level, BlockPos back, net.minecraft.world.item.ItemStack stack) {
        level.setBlock(back, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        ItemFrame frame = new ItemFrame(level, back.south(), Direction.SOUTH);
        frame.setItem(stack, false);
        frame.setInvisible(true);
        level.addFreshEntity(frame);
    }

    /** One of every sort on a wall: the block, and an engine built up from it. */
    private static int wall(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                BlockLayout[] all = BlockLayout.values();
                BlockDesign.Metal[] metals = BlockDesign.Metal.values();
                for (int i = 0; i < all.length; i++) {
                    BlockDesign design = new BlockDesign(all[i], false, all[i].bore(false), all[i].stroke(false), metals[i % metals.length], BlockDesign.Walls.ORDINARY);
                    int y = -55 - i / 10 * 2;
                    hang(player.serverLevel(), new BlockPos(40 + i % 10, y, 60), CustomPartItem.fresh(block(design)));
                    hang(player.serverLevel(), new BlockPos(40 + i % 10, y - 1, 60), CustomPartItem.stack(Engines.stock(block(design), Grade.STOCK)));
                }
            });
        });
        at(t + 4, mc -> {
            mc.options.fov().set(46);
            aim(mc, 45.0, -56.0, 61.0, 0.0, 0.0, 5.6);
        });
        snap(t + 24, "wall");
        at(t + 25, mc -> mc.options.fov().set(70));
        return t + 28;
    }

    /** Motorcycle engines on stands, half built and whole. */
    private static int stands(int t) {
        Fitted[] engines = {Engines.stock(CustomParts.get("block_two_stroke"), Grade.STOCK), Examples.cast("ring_ding").build().get(PartSlot.ENGINE), Engines.stock(CustomParts.get("block_big_vtwin"), Grade.STOCK),
            Examples.cast("ton_up").build().get(PartSlot.ENGINE), Examples.cast("hornets_nest").build().get(PartSlot.ENGINE), Examples.cast("sweet_sixteen").build().get(PartSlot.ENGINE)};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                for (int i = 0; i < engines.length; i++) {
                    Fitted engine = engines[i];
                    if (i == 0 || i == 2) { // (opened up as far as its barrels)
                        for (PartSlot off : List.of(PartSlot.COVERS, PartSlot.TIMING, PartSlot.VALVETRAIN, PartSlot.CAMSHAFT, PartSlot.HEADS, PartSlot.GASKETS)) {
                            engine = i == 0 && off == PartSlot.CAMSHAFT ? engine : engine.withInside(engine.inside().without(off));
                        }
                    }
                    BlockPos at = new BlockPos(20 + i * 3, -60, 0);
                    player.serverLevel().setBlock(at, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH), 3);
                    ((EngineStandBlockEntity) player.serverLevel().getBlockEntity(at)).put(CustomPartItem.stack(engine));
                }
            });
        });
        for (int i = 0; i < engines.length; i++) {
            double x = 20.5 + i * 3;
            int now = t + 12 + i * 12;
            at(now, mc -> {
                mc.options.fov().set(46);
                aim(mc, x, -59.35, 0.5, now == t + 12 + 5 * 12 ? 1.9 : 0.9, 0.9, now == t + 12 + 5 * 12 ? 1.7 : 1.5);
            });
            snap(now + 10, "stand_" + (i + 1));
        }
        int end = t + 13 + engines.length * 12;
        at(end, mc -> mc.options.fov().set(70));
        return end + 2;
    }

    private static Vec3 engineOf(Minecraft mc, double x, double z) {
        return mc.level.getEntitiesOfClass(CustomCar.class, new AABB(x - 3, -64, z - 3, x + 3, -50, z + 3)).getFirst().partPosition(PartSlot.ENGINE);
    }

    /** The finished ones, whole and with the hood off. */
    private static int cars(int t, boolean bikes) {
        List<Examples.Wild> all = Examples.cast().stream().filter(each -> each.type().isBike() == bikes).toList();
        double z = bikes ? 80.0 : 40.0;
        at(t, mc -> {
            mc.options.hideGui = true;
            aim(mc, 40.0, -59.35, z, 3.6, 1.1, 6.0);
            server(mc, player -> {
                for (int i = 0; i < all.size(); i++) {
                    Examples.Wild each = all.get(i);
                    custom(player.serverLevel(), each.type(), each.build(), 40.0 + i * 14.0, z, 0.0F).setColor(each.color());
                    if (!bikes) {
                        custom(player.serverLevel(), each.type(), each.build().without(PartSlot.HOOD), 40.0 + i * 14.0, z + 14.0, 0.0F).setColor(each.color());
                    }
                }
            });
        });
        for (int i = 0; i < all.size(); i++) {
            Examples.Wild each = all.get(i);
            double x = 40.0 + i * 14.0;
            int now = t + 24 + i * 30;
            at(now, mc -> {
                mc.options.fov().set(38);
                aim(mc, x, bikes ? -59.5 : -59.35, z + 0.2, bikes ? 2.6 : 3.6, 1.1, bikes ? 1.6 : each.type().length / 2.0 + 3.6);
            });
            snap(now + 12, "car_" + each.id());
            at(now + 13, mc -> {
                Vec3 at = engineOf(mc, x, bikes ? z : z + 14.0);
                aim(mc, at.x, at.y, at.z, bikes ? 1.1 : 1.3, bikes ? 0.25 : 1.7, bikes ? 0.35 : 1.3);
            });
            snap(now + 25, "engine_" + each.id());
        }
        at(t + 25 + all.size() * 30, mc -> mc.options.fov().set(70));
        return t + 26 + all.size() * 30;
    }
}
