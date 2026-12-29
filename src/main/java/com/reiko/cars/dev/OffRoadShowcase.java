package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;
import static com.reiko.cars.dev.DevShowcase.turnHead;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.offroad.OffRoadKeys;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.offroad.Footing;
import com.reiko.cars.offroad.TractionBoardBlock;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** DEV ONLY: mud, rocks, and what gets a car through them: {@code ./gradlew runClient -Pshowcase=offroad[:mud,rocks,climb,parts,kit,bench,seat]}, or offroad:holes for the
 * mud holes there are in a real world's swamps and jungles. */
final class OffRoadShowcase {
    private static CarEntity car;

    private OffRoadShowcase() {
    }

    /** Looks for the middle of a big swamp and of a big jungle, and for what mud holes there are round there. */
    private static void holes() {
        BlockPos[] found = {null, null};
        var looked = new java.util.concurrent.CountDownLatch(1);
        at(20, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            found[0] = holes(level, net.minecraft.world.level.biome.Biomes.SWAMP);
            found[1] = holes(level, net.minecraft.world.level.biome.Biomes.JUNGLE);
            looked.countDown();
        }));
        // (Making that much of the world takes a while, and there's nothing to look at till it's done.)
        at(60, mc -> {
            try {
                looked.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            mc.options.hideGui = true;
        });
        for (int i = 0; i < 2; i++) {
            int each = i;
            at(70 + i * 200, mc -> {
                if (found[each] != null) {
                    aim(mc, found[each].getX(), found[each].getY(), found[each].getZ(), 5.0, 9.0, 8.0);
                }
            });
            at(260 + i * 200, mc -> shot(mc, "offroad_hole_" + each));
        }
        at(464, Minecraft::stop);
    }

    /** One mud hole of the ones in the 11 by 11 chunks that have the most of a biome in them, or null. */
    private static BlockPos holes(ServerLevel level, net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> biome) {
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var climate = level.getChunkSource().randomState().sampler();
        // Every third chunk is looked at, 384 of them out each way.
        int far = 128;
        boolean[][] is = new boolean[far * 2 + 1][far * 2 + 1];
        for (int x = -far; x <= far; x++) {
            for (int z = -far; z <= far; z++) {
                is[x + far][z + far] = source.getNoiseBiome(x * 12 + 2, 16, z * 12 + 2, climate).is(biome);
            }
        }
        int most = 0;
        int cx = 0;
        int cz = 0;
        for (int x = -far + 2; x <= far - 2; x++) {
            for (int z = -far + 2; z <= far - 2; z++) {
                int here = 0;
                for (int i = 0; i < 25; i++) {
                    here += is[x + far + i / 5 - 2][z + far + i % 5 - 2] ? 1 : 0;
                }
                if (here > most) {
                    most = here;
                    cx = x * 3;
                    cz = z * 3;
                }
            }
        }
        BlockPos found = null;
        int holes = 0;
        int blocks = 0;
        for (int i = 0; i < 121; i++) {
            var chunk = level.getChunk(cx + i / 11 - 5, cz + i % 11 - 5);
            int here = 0;
            for (int at = 0; at < 256; at++) {
                BlockPos pos = chunk.getPos().getBlockAt(at / 16, chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, at / 16, at % 16), at % 16);
                if (chunk.getBlockState(pos).is(ModBlocks.DEEP_MUD.get())) {
                    here++;
                    found = found == null || here == 20 ? pos : found;
                }
            }
            holes += here > 6 ? 1 : 0;
            blocks += here;
        }
        ReikoCars.LOGGER.info("Off-road holes: {} ({} of 25) round chunk {}, {}: {} chunks of 121 with a mud hole, {} blocks of it, one at {}", biome.location(), most, cx, cz, holes, blocks, found);
        return found;
    }

    static void script(List<String> only) {
        if (only.contains("holes")) {
            holes();
            return;
        }
        at(20, mc -> server(mc, player -> {
            player.serverLevel().setDayTime(4000);
            player.getInventory().clearContent();
            scenery(player.serverLevel());
        }));
        int t = 40;
        for (String each : only.isEmpty() ? List.of("mud", "rocks", "climb", "parts", "kit") : only) {
            t = switch (each) {
                case "mud" -> mud(t);
                case "rocks" -> rocks(t);
                case "climb" -> climb(t);
                case "rigs" -> rigs(t);
                case "parts" -> parts(t);
                case "kit" -> kit(t);
                case "bench" -> bench(t);
                case "seat" -> seat(t);
                default -> throw new IllegalArgumentException(each);
            };
        }
        at(t + 4, Minecraft::stop);
    }

    private static void fill(ServerLevel level, int x0, int z0, int x1, int z1, int y, BlockState state) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                level.setBlock(new BlockPos(x, y, z), state, 2);
            }
        }
    }

    /** A mud hole with a rim of ordinary mud at (0, 0), a garden of rocks at (40, 0), and a ledge two blocks tall at (80, 8). */
    private static void scenery(ServerLevel level) {
        RandomSource random = RandomSource.create(5L);
        for (int x = -9; x <= 9; x++) {
            for (int z = -14; z <= 16; z++) {
                double r = Math.hypot(x / 6.0, z / 11.0) + (random.nextDouble() - 0.5) * 0.12;
                if (r < 1.25) {
                    level.setBlock(new BlockPos(x, -61, z), (r < 1.0 ? ModBlocks.DEEP_MUD.get() : random.nextInt(3) == 0 ? Blocks.COARSE_DIRT : Blocks.MUD).defaultBlockState(), 2);
                    level.setBlock(new BlockPos(x, -62, z), Blocks.DIRT.defaultBlockState(), 2);
                }
            }
        }
        BlockState[] whole = {Blocks.STONE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState()};
        BlockState[] half = {Blocks.STONE_SLAB.defaultBlockState(), Blocks.ANDESITE_SLAB.defaultBlockState(), Blocks.COBBLESTONE_SLAB.defaultBlockState(), Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState()};
        for (int x = 32; x <= 48; x++) {
            for (int z = -6; z <= 26; z++) {
                int kind = random.nextInt(4);
                level.setBlock(new BlockPos(x, -61, z), whole[kind], 2);
                double high = 0.75 + 0.8 * Math.sin(x * 0.9 + 0.4) * Math.cos(z * 0.62) + (random.nextDouble() - 0.5) * 0.7 + (z > 8 ? 0.5 : 0.0) - (z < -2 ? 0.8 : 0.0);
                int halves = Math.max(0, (int) Math.round(high * 2.0));
                for (int y = 0; y < halves; y += 2) {
                    level.setBlock(new BlockPos(x, -60 + y / 2, z), halves - y == 1 ? half[kind] : whole[kind], 2);
                }
            }
        }
        for (int y = 0; y < 2; y++) {
            for (int x = 70; x <= 90; x++) {
                for (int z = 8; z <= 24; z++) {
                    level.setBlock(new BlockPos(x, -60 + y, z), whole[random.nextInt(3)], 2);
                }
            }
        }
    }

    // ---- driving ----

    private static void keys(Minecraft mc, String keys) {
        mc.options.keyUp.setDown(keys.contains("w"));
        mc.options.keyDown.setDown(keys.contains("s"));
        mc.options.keyLeft.setDown(keys.contains("a"));
        mc.options.keyRight.setDown(keys.contains("d"));
        for (KeyMapping key : OffRoadKeys.KEYS) {
            boolean down = keys.contains(key == OffRoadKeys.LOCKERS ? "=" : key == OffRoadKeys.RANGE ? "\\" : key == OffRoadKeys.AIR_OUT ? "[" : "]");
            if (down && !key.isDown()) {
                KeyMapping.click(key.getKey());
            }
            key.setDown(down);
        }
    }

    /** Puts the player at the wheel of {@code which}: one of the finished custom cars, or a ready-made one's name. */
    private static void drive(Minecraft mc, String which, double x, double z, float yaw) {
        keys(mc, "");
        mc.options.hideGui = false;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        server(mc, player -> {
            player.stopRiding();
            if (car != null) {
                car.discard();
            }
            car = put(player.serverLevel(), which, x, z, yaw);
            player.startRiding(car, true);
        });
    }

    private static CarEntity put(ServerLevel level, String which, double x, double z, float yaw) {
        for (Examples.Wild wild : Examples.wild()) {
            if (wild.id().equals(which)) {
                CarEntity made = custom(level, wild.type(), wild.build(), x, z, yaw);
                made.setColor(wild.color());
                return made;
            }
        }
        String[] with = which.split("\\+");
        for (CarType type : CarType.values()) {
            if (type.isCustom() && type.id().equals(with[0])) {
                com.reiko.cars.custom.Build build = Examples.of(type);
                for (int i = 1; i < with.length; i++) {
                    com.reiko.cars.custom.CustomPart part = com.reiko.cars.custom.CustomParts.get(with[i]);
                    for (com.reiko.cars.custom.PartSlot slot : com.reiko.cars.custom.PartSlot.of(part.kind())) {
                        build = com.reiko.cars.custom.FrameKind.of(type).takes(slot, part) ? build.with(slot, com.reiko.cars.custom.Fitted.tight(part).withColor(part.factoryColor())) : build;
                    }
                }
                CarEntity made = custom(level, type, build, x, z, yaw);
                made.setColor(Examples.color(type));
                return made;
            }
        }
        CarType type = java.util.Arrays.stream(CarType.PRESETS).filter(each -> each.id().equals(which)).findFirst().orElseThrow();
        CarEntity made = ModEntities.car(type).create(level);
        made.moveTo(x, -60.0, z, yaw, 0.0F);
        made.setFuel(type.tankCapacity());
        level.addFreshEntity(made);
        return made;
    }

    /** Each step's the keys held, and for how many ticks; {@code shots} are ticks into it to take pictures at. */
    private static int driven(int t, String name, String steps, int... shots) {
        int at = t;
        for (String step : steps.split(" ")) {
            String[] split = step.split(":");
            at(at, mc -> keys(mc, split[0]));
            at += Integer.parseInt(split[1]);
        }
        for (int i = t; i < at; i += 10) {
            at(i, mc -> note(mc, name));
        }
        for (int shot : shots) {
            at(t + shot, mc -> shot(mc, "offroad_" + name + "_" + shot));
        }
        return at;
    }

    /** How it's going, in the log, as its driver has it and as the server does. */
    private static void note(Minecraft mc, String what) {
        CarEntity ours = OffRoadKeys.driving(mc);
        if (ours != null && car != null) {
            Footing footing = ours.footing();
            ReikoCars.LOGGER.info("Off-road {}: z {} y {} pace {}, {} down (server {}), stuck {} spinning {} climbing {} (server {}), gearing {} air {}, lean {} {} up {}, wheels {} {} {} {}", what,
                    String.format("%.2f", ours.getZ()), String.format("%.2f", ours.getY()), String.format("%.3f", ours.pace()), String.format("%.2f", footing.sunk()), String.format("%.2f", car.sunk()),
                    footing.isStuck(), footing.isSpinning(), footing.isClimbing(), car.footing().isClimbing(), car.gearing(), ours.tirePressure(),
                    Math.round(ours.groundLean().nose(1.0F)), Math.round(ours.groundLean().side(1.0F)), String.format("%.2f", ours.groundLean().up(1.0F)),
                    String.format("%.2f", ours.groundLean().wheel(0, 1.0F)), String.format("%.2f", ours.groundLean().wheel(1, 1.0F)), String.format("%.2f", ours.groundLean().wheel(2, 1.0F)),
                    String.format("%.2f", ours.groundLean().wheel(3, 1.0F)));
        }
    }

    private static int mud(int t) {
        // In it, as it comes; then locked, in low.
        at(t, mc -> drive(mc, "off_roader", 0.5, -13.0, 0.0F));
        at(t + 8, mc -> turnHead(mc, 60.0F, 14.0F));
        int next = driven(t + 10, "mud", "w:70 :4 =:2 :4 =:2 :4 \\:2 :4 w:110 :6", 40, 68, 120, 160);
        at(next, mc -> drive(mc, "sedan", 0.5, -8.0, 0.0F));
        at(next + 8, mc -> turnHead(mc, -65.0F, 10.0F));
        next = driven(next + 10, "stuck", "w:70 s:14 w:14 s:14 w:14", 50, 69, 100) + 4;
        at(next, mc -> drive(mc, "mud_truck", 0.5, -13.0, 0.0F));
        at(next + 8, mc -> turnHead(mc, 40.0F, 8.0F));
        return driven(next + 10, "truck", "\\:2 w:100", 40, 70) + 4;
    }

    private static int rocks(int t) {
        at(t, mc -> drive(mc, "off_roader", 40.5, -9.0, 0.0F));
        at(t + 8, mc -> turnHead(mc, 70.0F, 10.0F));
        int next = driven(t + 10, "rocks", "\\:2 :4 =:2 :4 =:2 :4 w:260", 60, 110, 160, 210, 260) + 4;
        at(next, mc -> drive(mc, "rock_crawler", 40.5, -9.0, 0.0F));
        at(next + 8, mc -> turnHead(mc, -60.0F, 12.0F));
        return driven(next + 10, "crawler", "\\:2 :4 =:2 :4 =:2 [:50 :4 w:400", 130, 200, 260, 330, 400) + 4;
    }

    /** Up two blocks at once, from beside it. */
    private static int climb(int t) {
        at(t, mc -> drive(mc, "rock_crawler", 80.5, 4.0, 0.0F));
        at(t + 8, mc -> turnHead(mc, 80.0F, 6.0F));
        return driven(t + 10, "climb", "\\:2 :4 =:2 :4 =:2 [:50 :4 w:160", 80, 95, 110, 125, 140, 160, 200) + 4;
    }

    /** The big ones, with two axles at the back: into the mud as they come; and built for it, over the rocks and up the ledge. */
    private static int rigs(int t) {
        String built = "day_cab_frame+drive_crawler+suspension_crawler+tire_crawler+diff_air";
        at(t, mc -> drive(mc, "long_nose_frame", 0.5, -14.0, 0.0F));
        at(t + 8, mc -> turnHead(mc, 60.0F, 14.0F));
        int next = driven(t + 10, "rig_mud", "w:100 s:20 w:20", 40, 80, 130) + 4;
        at(next, mc -> drive(mc, built, 0.5, -14.0, 0.0F));
        at(next + 8, mc -> turnHead(mc, 60.0F, 14.0F));
        next = driven(next + 10, "rig_built", "\\:2 :4 =:2 :4 =:2 [:50 :4 w:150", 120, 160, 200) + 4;
        at(next, mc -> drive(mc, built, 40.5, -9.0, 0.0F));
        at(next + 8, mc -> turnHead(mc, 70.0F, 10.0F));
        return driven(next + 10, "rig_rocks", "\\:2 :4 =:2 :4 =:2 [:50 :4 w:300", 130, 190, 250, 310, 360) + 4;
    }

    private static int seat(int t) {
        at(t, mc -> drive(mc, "off_roader", 40.5, -9.0, 0.0F));
        at(t + 8, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            turnHead(mc, 0.0F, 6.0F);
        });
        return driven(t + 10, "seat", "\\:2 :4 =:2 :4 =:2 :4 w:160", 60, 110, 160) + 4;
    }

    // ---- standing still ----

    private static int parts(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                put(player.serverLevel(), "rock_crawler", -40.0, 0.0, 0.0F);
                put(player.serverLevel(), "mud_truck", -46.0, 0.0, 0.0F);
            });
        });
        at(t + 4, mc -> aim(mc, -40.0, -59.2, 0.4, 3.6, 0.9, 4.0));
        at(t + 24, mc -> shot(mc, "offroad_parts_crawler_front"));
        at(t + 25, mc -> aim(mc, -40.0, -59.3, -0.8, 3.0, 0.2, -3.6));
        at(t + 32, mc -> shot(mc, "offroad_parts_crawler_rear"));
        at(t + 33, mc -> aim(mc, -46.0, -59.2, 0.4, -4.4, 1.0, 4.4));
        at(t + 40, mc -> shot(mc, "offroad_parts_truck_front"));
        at(t + 41, mc -> aim(mc, -46.0, -59.4, -0.6, -3.4, 0.0, -4.2));
        at(t + 48, mc -> shot(mc, "offroad_parts_truck_rear"));
        return t + 50;
    }

    private static int kit(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                ServerLevel level = player.serverLevel();
                fill(level, -70, -4, -60, 6, -61, ModBlocks.DEEP_MUD.get().defaultBlockState());
                CarEntity jeep = put(level, "off_roader", -65.0, 0.5, 0.0F);
                jeep.setSunk(0.42F);
                jeep.setTirePressure(0.4F);
                BlockState board = ModBlocks.TRACTION_BOARD.get().defaultBlockState();
                for (int x : new int[] {-66, -65}) {
                    level.setBlock(new BlockPos(x, -60, 2), board.setValue(TractionBoardBlock.FACING, Direction.NORTH), 2);
                    level.setBlock(new BlockPos(x, -60, 3), board.setValue(TractionBoardBlock.FACING, Direction.NORTH), 2);
                }
                level.setBlock(new BlockPos(-59, -60, 1), ModBlocks.AIR_COMPRESSOR.get().defaultBlockState().setValue(com.reiko.cars.offroad.AirCompressorBlock.FACING, Direction.SOUTH), 2);
                level.setBlock(new BlockPos(-57, -60, 1), ModBlocks.AIR_COMPRESSOR.get().defaultBlockState().setValue(com.reiko.cars.offroad.AirCompressorBlock.FACING, Direction.EAST)
                        .setValue(com.reiko.cars.offroad.AirCompressorBlock.RUNNING, true), 2);
                player.getInventory().setItem(0, new ItemStack(ModItems.TIRE_GAUGE.get()));
                player.getInventory().setItem(1, new ItemStack(ModItems.FOOT_PUMP.get()));
                player.getInventory().setItem(2, new ItemStack(ModItems.TRACTION_BOARD.get(), 4));
                player.getInventory().setItem(3, new ItemStack(ModItems.AIR_COMPRESSOR.get()));
                player.getInventory().setItem(4, new ItemStack(ModItems.DEEP_MUD.get(), 12));
                player.getInventory().setItem(5, new ItemStack(ModItems.kit(com.reiko.cars.tuning.TuningKit.LOCKERS)));
                player.getInventory().setItem(20, new ItemStack(ModItems.customPart(com.reiko.cars.custom.CustomParts.get("diff_air"))));
                player.getInventory().setItem(21, new ItemStack(ModItems.customPart(com.reiko.cars.custom.CustomParts.get("tire_crawler"))));
            });
        });
        at(t + 4, mc -> aim(mc, -65.0, -59.4, 1.6, 3.4, 1.8, 4.0));
        at(t + 24, mc -> shot(mc, "offroad_kit_boards"));
        at(t + 25, mc -> aim(mc, -57.6, -59.6, 1.5, 0.4, 0.8, 2.4));
        at(t + 32, mc -> shot(mc, "offroad_kit_compressor"));
        at(t + 33, mc -> {
            mc.options.hideGui = false;
            aim(mc, -65.0, -59.2, 0.5, 2.4, 0.8, 0.0);
        });
        at(t + 40, mc -> server(mc, player -> player.serverLevel().getEntitiesOfClass(CarEntity.class, player.getBoundingBox().inflate(6.0)).getFirst().interact(player, InteractionHand.MAIN_HAND)));
        at(t + 44, mc -> shot(mc, "offroad_kit_gauge"));
        at(t + 45, mc -> server(mc, player -> player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)));
        for (int i = 0; i < 3; i++) {
            int column = i;
            at(t + 50 + i * 10, mc -> {
                if (!(mc.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen)) {
                    mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
                }
            });
            at(t + 53 + i * 10, mc -> {
                var screen = (net.minecraft.client.gui.screens.inventory.InventoryScreen) mc.screen;
                DevShowcase.hover(mc, screen.getGuiLeft() + (column == 2 ? 16.0 : 52.0 + 18.0 * column), screen.getGuiTop() + (column == 2 ? 150.0 : 110.0));
            });
            at(t + 58 + i * 10, mc -> shot(mc, "offroad_kit_tooltip_" + column));
        }
        at(t + 82, mc -> mc.setScreen(null));
        return t + 84;
    }

    private static int bench(int t) {
        at(t, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                ServerLevel level = player.serverLevel();
                BlockPos pos = new BlockPos(-90, -60, 0);
                level.setBlockAndUpdate(pos, ModBlocks.TUNING_BENCH.get().defaultBlockState().setValue(com.reiko.cars.tuning.TuningBenchBlock.FACING, Direction.SOUTH));
                var bench = (com.reiko.cars.tuning.TuningBenchBlockEntity) level.getBlockEntity(pos);
                bench.setOwner(player);
                int slot = 0;
                for (com.reiko.cars.tuning.TuningKit kit : com.reiko.cars.tuning.TuningKit.values()) {
                    bench.stock().insertItem(slot++, new ItemStack(ModItems.kit(kit), 3), false);
                    player.getInventory().add(new ItemStack(ModItems.kit(kit)));
                }
                put(level, "sedan", -86.5, 2.0, 0.0F).setOwner(player);
            });
        });
        at(t + 4, mc -> aim(mc, -89.5, -59.5, 0.5, 0.4, 0.9, 2.4));
        at(t + 12, mc -> server(mc, player -> player.serverLevel().getBlockState(new BlockPos(-90, -60, 0)).useWithoutItem(player.serverLevel(), player,
                new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(-89.5, -59.5, 1.0), Direction.SOUTH, new BlockPos(-90, -60, 0), false))));
        at(t + 24, mc -> shot(mc, "offroad_bench_0"));
        for (int tab = 1; tab < 4; tab++) {
            int which = tab;
            at(t + 20 + tab * 10, mc -> {
                if (mc.screen != null) {
                    List<net.minecraft.client.gui.components.AbstractWidget> buttons = mc.screen.children().stream().filter(net.minecraft.client.gui.components.AbstractWidget.class::isInstance)
                            .map(net.minecraft.client.gui.components.AbstractWidget.class::cast).toList();
                    if (which < buttons.size()) {
                        buttons.get(which).mouseClicked(buttons.get(which).getX() + 2, buttons.get(which).getY() + 2, 0);
                    }
                }
            });
            at(t + 27 + tab * 10, mc -> shot(mc, "offroad_bench_" + which));
        }
        at(t + 62, mc -> mc.setScreen(null));
        return t + 64;
    }
}
