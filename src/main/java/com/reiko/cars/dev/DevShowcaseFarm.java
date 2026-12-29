package com.reiko.cars.dev;

import static com.reiko.cars.dev.DevShowcase.aim;
import static com.reiko.cars.dev.DevShowcase.at;
import static com.reiko.cars.dev.DevShowcase.custom;
import static com.reiko.cars.dev.DevShowcase.press;
import static com.reiko.cars.dev.DevShowcase.server;
import static com.reiko.cars.dev.DevShowcase.shot;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.farm.FarmGear;
import com.reiko.cars.farm.SwathBlock;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.trailer.TrailerType;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Tractors, combines and what they pull: ./gradlew runClient -Pshowcase=farm (or farm:frames, tools, soil, hay, grain, lawn, loader, eyes, blocks, bench, mods, and hero). */
final class DevShowcaseFarm {
    private static final List<Entity> HERE = new ArrayList<>();
    /** The tractor that's driven, on the server. */
    @Nullable
    private static CustomCar tractor;

    /** Only these jobs, if any are named: farm:soil,=plow. */
    private static final List<String> ONE = java.util.Arrays.stream(DevShowcase.MODE.split("[:,]")).filter(it -> it.startsWith("=")).map(it -> it.substring(1)).toList();

    private DevShowcaseFarm() {
    }

    private static Examples.Wild one(String id) {
        for (CarType type : CarType.values()) {
            if (type.id().equals(id)) {
                return new Examples.Wild(id, type, Examples.color(type), Examples.of(type), com.reiko.cars.wiring.Wiring.NONE);
            }
        }
        return Examples.farm(id);
    }

    /** A clean field: what the ground is, and what's on it, by place. */
    private static void field(ServerPlayer player, long time, BlockState ground, BlockState on) {
        ServerLevel level = player.serverLevel();
        player.stopRiding();
        level.setDayTime(time);
        player.getInventory().clearContent();
        HERE.forEach(Entity::discard);
        HERE.clear();
        level.getEntities((Entity) null, new net.minecraft.world.phys.AABB(-60, -64, -60, 60, 0, 60), each -> !(each instanceof ServerPlayer)).forEach(Entity::discard);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = -26; x <= 26; x++) {
            for (int z = -44; z <= 26; z++) {
                boolean in = Math.abs(x) <= 14 && z >= -40 && z <= 20;
                for (int y = -56; y >= -60; y--) {
                    level.setBlock(at.set(x, y, z), in && (on.is(Blocks.BAMBOO) ? y < -56 && z < 6 : y == -60) ? on : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
                level.setBlock(at.set(x, -61, z), in ? ground : Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        if (pretty) {
            farm(level);
        }
    }

    /** Whether there's a farm round the field: a barn, a silo, fences and trees. For the nice pictures. */
    private static boolean pretty;

    private static void box(ServerLevel level, int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
        for (BlockPos at : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
            level.setBlock(at, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    /** A red barn with its doors open to the west, and white trim. */
    private static void barn(ServerLevel level, int x, int z) {
        BlockState red = Blocks.RED_TERRACOTTA.defaultBlockState();
        BlockState white = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState();
        BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        box(level, x, -61, z, x + 11, -61, z + 14, Blocks.PACKED_MUD.defaultBlockState());
        for (int i = 0; i <= 14; i++) {
            int top = -55 + Math.min(i, 14 - i) * 5 / 7;
            box(level, x, -60, z + i, x, top, z + i, i == 0 || i == 14 ? white : red);
            box(level, x + 11, -60, z + i, x + 11, top, z + i, i == 0 || i == 14 ? white : red);
            box(level, x + 1, -60, z + i, x + 10, top, z + i, i == 0 || i == 14 ? red : Blocks.AIR.defaultBlockState());
            box(level, x - 1, top + 1, z + i, x + 12, top + 1, z + i, roof);
        }
        box(level, x - 1, -55, z - 1, x + 12, -55, z - 1, roof);
        box(level, x - 1, -55, z + 15, x + 12, -55, z + 15, roof);
        box(level, x, -60, z + 3, x, -55, z + 11, white);
        box(level, x, -60, z + 4, x, -56, z + 10, Blocks.AIR.defaultBlockState());
        box(level, x, -52, z + 6, x, -51, z + 8, Blocks.BLACK_TERRACOTTA.defaultBlockState());
        for (int i = 0; i < 6; i++) {
            box(level, x + 7, -60, z + 2 + i * 2, x + 9, -59 + i % 2, z + 2 + i * 2, Blocks.HAY_BLOCK.defaultBlockState());
        }
        box(level, x + 3, -54, z + 7, x + 3, -54, z + 7, Blocks.GLOWSTONE.defaultBlockState());
    }

    private static void silo(ServerLevel level, int x, int z) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double away = Math.sqrt(dx * dx + dz * dz);
                if (away < 3.3) {
                    for (int y = 0; y < 14; y++) {
                        level.setBlock(new BlockPos(x + dx, -60 + y, z + dz), (y % 4 == 3 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.SMOOTH_QUARTZ).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
                if (away < 2.4) {
                    level.setBlock(new BlockPos(x + dx, -46, z + dz), Blocks.GRAY_CONCRETE.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
    }

    private static void tree(ServerLevel level, int x, int z, int high, Block log, Block leaf) {
        BlockState leaves = leaf.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
        for (int y = high - 3; y <= high + 1; y++) {
            int wide = y >= high ? 1 : y == high - 3 ? 2 : 3;
            for (int dx = -wide; dx <= wide; dx++) {
                for (int dz = -wide; dz <= wide; dz++) {
                    if (dx * dx + dz * dz <= wide * wide + 1) {
                        level.setBlock(new BlockPos(x + dx, -60 + y, z + dz), leaves, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }
        box(level, x, -60, z, x, -60 + high - 1, z, log.defaultBlockState());
    }

    private static void farm(ServerLevel level) {
        for (int z = -42; z <= 22; z++) {
            for (int side = -1; side <= 1; side += 2) {
                level.setBlock(new BlockPos(side * 17, -60, z), Blocks.SPRUCE_FENCE.defaultBlockState().setValue(net.minecraft.world.level.block.FenceBlock.NORTH, true)
                        .setValue(net.minecraft.world.level.block.FenceBlock.SOUTH, true), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        barn(level, 22, -36);
        silo(level, 26, -14);
        java.util.Random random = new java.util.Random(7L);
        for (int i = 0; i < 17; i++) {
            boolean birch = random.nextInt(4) == 0;
            tree(level, -50 + i * 6 + random.nextInt(3), -54 - random.nextInt(8), 6 + random.nextInt(4), birch ? Blocks.BIRCH_LOG : Blocks.OAK_LOG, birch ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES);
        }
        for (int i = 0; i < 7; i++) {
            tree(level, -25 - random.nextInt(8), -42 + i * 9, 6 + random.nextInt(3), Blocks.OAK_LOG, Blocks.OAK_LEAVES);
        }
        for (int i = 0; i < 160; i++) {
            BlockPos at = new BlockPos(-24 + random.nextInt(49), -60, -50 + random.nextInt(72));
            if ((Math.abs(at.getX()) > 17 || at.getZ() < -42) && level.getBlockState(at).isAir() && level.getBlockState(at.below()).is(Blocks.GRASS_BLOCK)) {
                level.setBlock(at, (random.nextInt(9) == 0 ? Blocks.OXEYE_DAISY : random.nextInt(9) == 0 ? Blocks.CORNFLOWER : Blocks.SHORT_GRASS).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private static final BlockState MOIST = Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7);

    /** Puts {@code ground}, and {@code on} on it, on the field from x0 to x1: what's been worked already. */
    private static void strip(ServerLevel level, int x0, int x1, BlockState ground, BlockState on) {
        box(level, x0, -61, -40, x1, -61, 20, ground);
        box(level, x0, -60, -40, x1, -60, 20, on);
    }

    private static CustomCar place(ServerLevel level, Examples.Wild one, double x, double z, float yaw) {
        CustomCar car = custom(level, one.type(), one.build(), x, z, yaw);
        car.setColor(one.color());
        HERE.add(car);
        return car;
    }

    private static CustomTrailer tool(ServerLevel level, String id, double x, double z, float yaw) {
        ExampleTrailers.Example example = ExampleTrailers.tool(id);
        CustomTrailer trailer = (CustomTrailer) ModEntities.trailer(example.type()).create(level);
        trailer.setBuild(example.build());
        trailer.setColor(example.color());
        trailer.moveTo(x, -60.0, z, yaw, 0.0F);
        level.addFreshEntity(trailer);
        HERE.add(trailer);
        return trailer;
    }

    /** Looks on from beside (tx, ty, tz) while the player's at the wheel, or from the player's own eyes again. */
    private static void lookOn(Minecraft mc, @Nullable Vec3 target, double dx, double dy, double dz) {
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        if (target == null) {
            mc.setCameraEntity(mc.player);
            return;
        }
        ArmorStand stand = new ArmorStand(mc.level, target.x + dx, target.y + dy - 1.7775, target.z + dz);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        float yaw = (float) Math.toDegrees(Math.atan2(dx, -dz));
        float pitch = (float) Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        stand.moveTo(target.x + dx, target.y + dy - 1.7775, target.z + dz, yaw, pitch);
        stand.yHeadRot = stand.yHeadRotO = yaw;
        mc.setCameraEntity(stand);
    }

    /** What the player's driving, on the client. */
    @Nullable
    private static CarEntity driven(Minecraft mc) {
        return mc.player.getVehicle() instanceof CarEntity car ? car : null;
    }

    private record Work(String name, String tractor, @Nullable String tool, BlockState ground, BlockState on, int ticks, double dx, double dy, double dz, double back,
                        @Nullable BiConsumer<ServerPlayer, CustomCar> before) {
    }

    private static void fill(CustomCar car, ItemStack... stacks) {
        CustomTrailer tool = car.trailer() instanceof CustomTrailer it ? it : null;
        for (int i = 0; i < stacks.length; i++) {
            tool.cargo().setItem(i, stacks[i]);
        }
    }

    /** Drives {@code work}'s tractor up a field with its tool in the ground, and looks at it from two sides. */
    private static int work(int t, Work work) {
        if (!ONE.isEmpty() && !ONE.contains(work.name)) {
            return t;
        }
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                field(player, 4000, work.ground, work.on);
                tractor = place(player.serverLevel(), one(work.tractor), 0.5, 12.0, 180.0F);
                if (work.tool != null) {
                    ExampleTrailers.Example example = ExampleTrailers.tool(work.tool);
                    Vec3 hitch = tractor.hitchPoint(example.type()).subtract(tractor.forward().scale(example.type().couplerForward()));
                    tool(player.serverLevel(), work.tool, hitch.x, hitch.z, 180.0F);
                }
                player.startRiding(tractor, true);
            });
        });
        at(t + 8, mc -> server(mc, player -> {
            if (work.tool != null) {
                Hitching.use(player);
            }
            if (work.before != null) {
                work.before.accept(player, tractor);
            }
            if (work.tool != null) {
                Hitching.use(player);
            }
        }));
        at(t + 24, mc -> press(mc, mc.options.keyUp, true));
        Consumer<Minecraft> camera = mc -> {
            if (driven(mc) != null) {
                lookOn(mc, driven(mc).position().add(0.0, 1.0, work.back), work.dx, work.dy, work.dz);
            }
        };
        int end = t + 24 + work.ticks;
        at(end - 1, camera);
        at(end, mc -> {
            shot(mc, "farm_work_" + work.name + "_1");
            if (driven(mc) != null && driven(mc).trailer() instanceof CustomTrailer tool) {
                ReikoCars.LOGGER.info("Farm: {} turned {}, up {}", work.name, tool.implement().of(com.reiko.cars.custom.Leaf.Opens.WORKS, 1.0F), tool.implement().of(com.reiko.cars.custom.Leaf.Opens.IMPLEMENT, 1.0F));
            }
            server(mc, player -> ReikoCars.LOGGER.info("Farm: {} went to {}, pull {} of {}, done {}", work.name, tractor.position(), FarmGear.draft(tractor), FarmGear.drawbar(tractor),
                    FarmGear.pulled(tractor) == null ? tractor.gear().done() : FarmGear.pulled(tractor).done()));
        });
        at(end + 9, mc -> {
            if (driven(mc) != null) {
                lookOn(mc, driven(mc).position().add(0.0, 0.6, work.back + 1.5), -work.dx * 0.7, work.dy * 0.8, Math.abs(work.dz) + 2.0);
            }
        });
        at(end + 10, mc -> shot(mc, "farm_work_" + work.name + "_2"));
        at(end + 11, mc -> press(mc, mc.options.keyUp, false));
        at(end + 12, mc -> {
            server(mc, Entity::stopRiding);
            lookOn(mc, null, 0, 0, 0);
        });
        return end + 14;
    }

    private static BlockState grown(Block crop) {
        CropBlock block = (CropBlock) crop;
        return block.getStateForAge(block.getMaxAge());
    }

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState();

    private static int soil(int t) {
        BlockState tilled = Blocks.FARMLAND.defaultBlockState();
        for (Work work : List.of(
                new Work("plow", "utility_tractor_frame", "plow", GRASS, AIR, 90, -4.5, 2.4, 1.5, 2.5, null),
                new Work("big_plow", "field_tractor_frame", "big_plow", GRASS, AIR, 90, -6.0, 3.2, 2.0, 4.0, null),
                new Work("disc", "puller", "disc", Blocks.DIRT.defaultBlockState(), AIR, 80, -7.5, 3.6, 3.0, 4.0, null),
                new Work("tiller", "hay_tractor", "tiller", GRASS, AIR, 90, -4.5, 2.4, 1.5, 2.5, null),
                new Work("drill", "utility_tractor_frame", "drill", tilled, AIR, 90, -5.0, 2.6, 2.5, 3.5, (player, car) -> fill(car, new ItemStack(Items.WHEAT_SEEDS, 64), new ItemStack(Items.WHEAT_SEEDS, 64))),
                new Work("planter", "hay_tractor", "planter", tilled, AIR, 100, -4.5, 2.4, 1.5, 2.5,
                        (player, car) -> fill(car, new ItemStack(Items.PUMPKIN_SEEDS, 64), new ItemStack(Items.TORCHFLOWER_SEEDS, 64), new ItemStack(Items.BEETROOT_SEEDS, 64))),
                new Work("spreader", "utility_tractor_frame", "spreader", tilled, Blocks.WHEAT.defaultBlockState(), 90, -5.0, 2.6, 2.5, 4.0, (player, car) -> fill(car, new ItemStack(Items.BONE_MEAL, 64))),
                new Work("sprayer", "utility_tractor_frame", "sprayer", tilled, Blocks.WHEAT.defaultBlockState(), 90, -6.0, 3.0, 2.5, 4.0, (player, car) -> car.trailer().tank().fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 8000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE)),
                new Work("box_blade", "hay_tractor", "box_blade", GRASS, AIR, 90, -4.5, 2.4, 1.5, 2.5, null),
                new Work("post_driver", "utility_tractor_frame", "post_driver", GRASS, AIR, 90, -4.5, 2.4, 1.5, 2.5, (player, car) -> player.getInventory().add(new ItemStack(Items.OAK_FENCE, 64))))) {
            t = work(t, work);
        }
        return t;
    }

    private static int hay(int t) {
        BlockState hay = ModBlocks.SWATH.get().defaultBlockState().setValue(SwathBlock.KIND, SwathBlock.Kind.HAY);
        for (Work work : List.of(
                new Work("mower", "hay_tractor", "mower", GRASS, Blocks.SHORT_GRASS.defaultBlockState(), 90, -5.0, 2.6, 2.0, 2.5, null),
                new Work("rake", "row_crop_frame", "rake", GRASS, hay.setValue(SwathBlock.KIND, SwathBlock.Kind.GRASS), 90, -5.0, 2.8, 2.5, 3.5, null),
                new Work("square_baler", "utility_tractor_frame", "square_baler", GRASS, hay.setValue(SwathBlock.LAYERS, 3), 130, -5.5, 2.8, 2.5, 5.0, null),
                new Work("round_baler", "hay_tractor", "round_baler", GRASS, hay.setValue(SwathBlock.LAYERS, 4), 130, -5.5, 2.8, 3.0, 5.0, null))) {
            t = work(t, work);
        }
        // A wagon, and bales along its left.
        t = work(t, new Work("bale_wagon", "utility_tractor_frame", "bale_wagon", GRASS, AIR, 120, -6.0, 3.0, 2.5, 4.5, (player, car) -> {
            fill(car, new ItemStack(Blocks.HAY_BLOCK, 5), new ItemStack(ModBlocks.MEADOW_BALE.get(), 3), new ItemStack(ModBlocks.ROUND_HAY_BALE.get(), 1));
            for (int i = 0; i < 8; i++) {
                player.serverLevel().setBlockAndUpdate(new BlockPos(-2, -60, 4 - i * 4), Blocks.HAY_BLOCK.defaultBlockState());
            }
        }));
        return t;
    }

    private static int grain(int t) {
        BlockState tilled = Blocks.FARMLAND.defaultBlockState();
        for (Work work : List.of(
                new Work("combine", "combine_frame", null, tilled, grown(Blocks.WHEAT), 130, -7.0, 3.5, -5.5, -1.0, (player, car) -> car.gear().moveFront(player)),
                new Work("corn_combine", "corn_combine", null, GRASS, Blocks.BAMBOO.defaultBlockState(), 130, -7.0, 3.5, -5.5, -1.0, (player, car) -> car.gear().moveFront(player)))) {
            t = work(t, work);
        }
        // Pouring what it's got into a trailer.
        at(t, mc -> server(mc, player -> {
            field(player, 4000, GRASS, AIR);
            tractor = place(player.serverLevel(), one("combine_frame"), 0.5, 4.0, 180.0F);
            for (int i = 0; i < 12; i++) {
                tractor.bed().setItem(i, new ItemStack(i % 3 == 2 ? Items.WHEAT_SEEDS : Items.WHEAT, 64));
            }
            player.startRiding(tractor, true);
        }));
        at(t + 10, mc -> server(mc, player -> {
            tractor.gear().unload(player);
            Vec3 spout = tractor.gear().spout();
            CustomTrailer dump = (CustomTrailer) ModEntities.trailer(TrailerType.SEMI_TRAILER_FRAME).create(player.serverLevel());
            ExampleTrailers.Example grain = ExampleTrailers.get("grain");
            dump.setBuild(grain.build());
            dump.setColor(grain.color());
            dump.moveTo(spout.x, -60.0, spout.z, 180.0F, 0.0F);
            player.serverLevel().addFreshEntity(dump);
            HERE.add(dump);
        }));
        at(t + 50, mc -> lookOn(mc, new Vec3(-2.0, -58.0, 4.0), -4.0, 4.5, -9.0));
        at(t + 52, mc -> shot(mc, "farm_unload_1"));
        at(t + 53, mc -> lookOn(mc, new Vec3(-2.0, -57.5, 4.0), 3.5, 5.0, 8.0));
        at(t + 55, mc -> shot(mc, "farm_unload_2"));
        at(t + 56, mc -> {
            server(mc, Entity::stopRiding);
            lookOn(mc, null, 0, 0, 0);
        });
        return t + 58;
    }

    private static int lawn(int t) {
        t = work(t, new Work("mowing", "garden_tractor_frame", null, GRASS, Blocks.SHORT_GRASS.defaultBlockState(), 110, -3.2, 2.0, -2.2, 0.0, (player, car) -> car.gear().moveDeck(player)));
        at(t, mc -> server(mc, player -> {
            field(player, 4000, GRASS, AIR);
            ServerLevel level = player.serverLevel();
            for (int x = -12; x < 12; x++) {
                for (int z = -24; z < 8; z++) {
                    level.setBlock(new BlockPos(x, -61, z), ModBlocks.MOWN_GRASS.get().defaultBlockState().setValue(com.reiko.cars.farm.MownGrassBlock.STRIPE,
                            Math.floorDiv(x, 2) % 2 == 0 ? com.reiko.cars.farm.MownGrassBlock.Stripe.LIGHT : com.reiko.cars.farm.MownGrassBlock.Stripe.DARK), 2);
                }
            }
            place(level, one("yard_tractor"), 1.0, 2.0, 150.0F);
            place(level, one("garden_tractor_frame"), -3.0, 0.0, 180.0F);
            place(level, one("snow_tractor"), 5.0, 1.0, 200.0F);
        }));
        at(t + 14, mc -> aim(mc, 1.0, -59.5, 0.0, 1.0, 5.5, 12.0));
        at(t + 24, mc -> shot(mc, "farm_lawn_1"));
        at(t + 25, mc -> aim(mc, 1.0, -59.5, 0.5, -1.2, 1.6, -5.5));
        at(t + 33, mc -> shot(mc, "farm_lawn_2"));
        return t + 34;
    }

    private static int loader(int t) {
        t = work(t, new Work("loader", "utility_tractor_frame", null, Blocks.STONE.defaultBlockState(), AIR, 70, -4.0, 2.0, -4.5, -1.5, (player, car) -> {
            for (int x = -1; x <= 1; x++) {
                for (int z = 4; z <= 6; z++) {
                    player.serverLevel().setBlockAndUpdate(new BlockPos(x, -60, z), Blocks.DIRT.defaultBlockState());
                }
            }
            car.gear().moveFront(player);
        }));
        at(t, mc -> server(mc, player -> {
            field(player, 4000, GRASS, AIR);
            tractor = place(player.serverLevel(), one("utility_tractor_frame"), 0.5, 4.0, 180.0F);
            tractor.gear().bucket().setItem(0, new ItemStack(Items.SAND, 12));
            tractor.gear().bucketChanged();
            CustomCar other = place(player.serverLevel(), one("hay_tractor"), 6.5, 4.0, 180.0F);
            other.setBuild(other.build().with(com.reiko.cars.custom.PartSlot.PLOW, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("farm_loader"))));
            other.gear().bucket().setItem(0, new ItemStack(ModBlocks.ROUND_HAY_BALE.get(), 1));
            other.gear().bucketChanged();
        }));
        at(t + 24, mc -> aim(mc, 3.5, -59.0, 2.0, -3.0, 2.4, -7.0));
        at(t + 34, mc -> shot(mc, "farm_loader_load"));
        return t + 35;
    }

    /** From the seat: what it says, and what's in front. */
    private static int eyes(int t) {
        for (String id : List.of("field_tractor_frame", "utility_tractor_frame", "combine_frame", "row_crop_frame", "garden_tractor_frame")) {
            at(t, mc -> {
                mc.options.hideGui = false;
                server(mc, player -> {
                    field(player, 4000, id.equals("combine_frame") ? Blocks.FARMLAND.defaultBlockState() : GRASS, id.equals("combine_frame") ? grown(Blocks.WHEAT) : AIR);
                    tractor = place(player.serverLevel(), one(id), 0.5, 12.0, 180.0F);
                    String pulled = switch (id) {
                        case "field_tractor_frame" -> "big_plow";
                        case "utility_tractor_frame" -> "square_baler";
                        case "row_crop_frame" -> "drill";
                        default -> null;
                    };
                    if (pulled != null) {
                        TrailerType type = ExampleTrailers.tool(pulled).type();
                        Vec3 hitch = tractor.hitchPoint(type).subtract(tractor.forward().scale(type.couplerForward()));
                        tool(player.serverLevel(), pulled, hitch.x, hitch.z, 180.0F);
                    }
                    player.startRiding(tractor, true);
                });
            });
            at(t + 8, mc -> server(mc, player -> {
                if (id.equals("combine_frame")) {
                    tractor.gear().moveFront(player);
                } else if (id.equals("garden_tractor_frame")) {
                    tractor.gear().moveDeck(player);
                } else {
                    Hitching.use(player);
                    Hitching.use(player);
                }
            }));
            at(t + 20, mc -> {
                lookOn(mc, null, 0, 0, 0);
                DevShowcase.turnHead(mc, 180.0F, 12.0F);
                press(mc, mc.options.keyUp, true);
            });
            at(t + 60, mc -> shot(mc, "farm_eyes_" + id + "_1"));
            at(t + 61, mc -> DevShowcase.turnHead(mc, 0.0F, 20.0F));
            at(t + 64, mc -> shot(mc, "farm_eyes_" + id + "_2"));
            at(t + 65, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            at(t + 68, mc -> DevShowcase.turnHead(mc, 180.0F, 15.0F));
            at(t + 72, mc -> shot(mc, "farm_eyes_" + id + "_3"));
            at(t + 73, mc -> {
                press(mc, mc.options.keyUp, false);
                lookOn(mc, null, 0, 0, 0);
                server(mc, Entity::stopRiding);
            });
            t += 75;
        }
        return t;
    }

    private static int frames(int t) {
        List<String> ids = List.of("garden_tractor_frame", "yard_tractor", "snow_tractor", "row_crop_frame", "hay_tractor", "utility_tractor_frame", "field_tractor_frame", "puller", "combine_frame", "corn_combine");
        double[] x = {-20.0, -17.0, -14.0, -10.0, -6.0, -2.0, 3.0, 8.5, 14.5, 21.0};
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                field(player, 4500, GRASS, AIR);
                for (int i = 0; i < ids.size(); i++) {
                    place(player.serverLevel(), one(ids.get(i)), x[i], 0.0, 180.0F);
                }
            });
        });
        at(t + 24, mc -> aim(mc, 0.0, -59.0, 0.0, -4.0, 6.0, -21.0));
        at(t + 36, mc -> shot(mc, "farm_frames_all"));
        t += 37;
        for (int i = 0; i < ids.size(); i++) {
            double far = i < 3 ? 0.55 : i < 6 ? 0.85 : i < 8 ? 1.05 : 1.4;
            double at = x[i];
            String id = ids.get(i);
            at(t, mc -> aim(mc, at, -59.2 + far * 0.3, 0.0, -3.4 * far, 1.9 * far, -5.2 * far));
            at(t + 8, mc -> shot(mc, "farm_frame_" + id + "_1"));
            at(t + 9, mc -> aim(mc, at, -59.2 + far * 0.3, 0.0, 3.4 * far, 1.9 * far, 5.2 * far));
            at(t + 17, mc -> shot(mc, "farm_frame_" + id + "_2"));
            t += 18;
        }
        return t;
    }

    private static int tools(int t) {
        int i = 0;
        for (List<ExampleTrailers.Example> row : List.of(ExampleTrailers.TOOLS.subList(0, 8), ExampleTrailers.TOOLS.subList(8, 15))) {
            int n = i++;
            at(t, mc -> {
                mc.options.hideGui = true;
                server(mc, player -> {
                    field(player, 4500, GRASS, AIR);
                    for (int k = 0; k < row.size(); k++) {
                        tool(player.serverLevel(), row.get(k).id(), (k - 3.5) * 6.5, 0.0, 180.0F);
                    }
                });
            });
            t += 20;
            for (int k = 0; k < row.size(); k++) {
                double x = (k - 3.5) * 6.5;
                String id = row.get(k).id();
                double far = row.get(k).type().isCarried() ? 0.75 : 1.0;
                at(t, mc -> aim(mc, x, -59.4, 0.0, -3.6 * far, 2.4 * far, 5.0 * far));
                at(t + 8, mc -> shot(mc, "farm_tool_" + id));
                t += 9;
            }
        }
        return t;
    }

    /** The blocks: rows of hay, bales of every sort, mown grass, and what the things look like held and lying in a box. */
    private static int blocks(int t) {
        at(t, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                field(player, 4500, GRASS, AIR);
                ServerLevel level = player.serverLevel();
                for (SwathBlock.Kind kind : SwathBlock.Kind.values()) {
                    for (int layers = 1; layers <= SwathBlock.MOST; layers++) {
                        for (int z = 0; z < 2; z++) {
                            level.setBlock(new BlockPos(-8 + kind.ordinal() * 2, -60, layers * 2 - z - 8), ModBlocks.SWATH.get().defaultBlockState().setValue(SwathBlock.KIND, kind).setValue(SwathBlock.LAYERS, layers), 2);
                        }
                    }
                }
                List<BlockState> bales = List.of(ModBlocks.MEADOW_BALE.get().defaultBlockState(), ModBlocks.STRAW_BALE.get().defaultBlockState(), Blocks.HAY_BLOCK.defaultBlockState(),
                        ModBlocks.ROUND_HAY_BALE.get().defaultBlockState(), ModBlocks.ROUND_WHEAT_BALE.get().defaultBlockState(), ModBlocks.ROUND_STRAW_BALE.get().defaultBlockState());
                for (int i = 0; i < bales.size(); i++) {
                    level.setBlock(new BlockPos(1 + i % 3 * 2, -60, -2 - i / 3 * 3), bales.get(i), 2);
                }
                for (int i = 0; i < 4; i++) {
                    level.setBlock(new BlockPos(1 + i * 2, -60, 1), bales.get(3).setValue(com.reiko.cars.farm.RoundBaleBlock.EATEN, i).setValue(com.reiko.cars.farm.RoundBaleBlock.AXIS, net.minecraft.core.Direction.Axis.X), 2);
                }
                for (int x = 9; x < 13; x++) {
                    for (int z = -6; z < 2; z++) {
                        com.reiko.cars.farm.MownGrassBlock.Stripe[] stripes = com.reiko.cars.farm.MownGrassBlock.Stripe.values();
                        level.setBlock(new BlockPos(x, -61, z), ModBlocks.MOWN_GRASS.get().defaultBlockState().setValue(com.reiko.cars.farm.MownGrassBlock.STRIPE, stripes[(x - 9) % stripes.length]), 2);
                    }
                }
            });
        });
        at(t + 14, mc -> aim(mc, -5.0, -60.0, -3.0, 0.0, 3.6, -5.0));
        at(t + 26, mc -> shot(mc, "farm_blocks_rows"));
        at(t + 27, mc -> aim(mc, 4.0, -59.6, -2.0, -1.0, 3.0, -6.0));
        at(t + 35, mc -> shot(mc, "farm_blocks_bales"));
        at(t + 36, mc -> aim(mc, 11.0, -60.0, -2.0, 0.0, 3.0, 5.0));
        at(t + 44, mc -> shot(mc, "farm_blocks_lawn"));
        at(t + 45, mc -> server(mc, player -> {
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            int slot = 9;
            for (net.minecraft.world.level.ItemLike item : List.of(ModBlocks.MEADOW_BALE, ModBlocks.STRAW_BALE, ModBlocks.ROUND_HAY_BALE, ModBlocks.ROUND_WHEAT_BALE, ModBlocks.ROUND_STRAW_BALE, ModBlocks.MOWN_GRASS,
                    com.reiko.cars.registry.ModItems.GRASS_CLIPPINGS, com.reiko.cars.registry.ModItems.LOOSE_HAY, com.reiko.cars.registry.ModItems.STRAW)) {
                player.getInventory().setItem(slot++, new ItemStack(item));
            }
            List<ItemStack> all = new ArrayList<>(ExampleTrailers.TOOLS.stream().map(ExampleTrailers.Example::stack).toList());
            for (int i = 0; i < Math.min(18, all.size()); i++) {
                player.getInventory().setItem(slot++, all.get(i));
            }
        }));
        at(t + 50, mc -> {
            mc.options.hideGui = false;
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        });
        at(t + 58, mc -> shot(mc, "farm_blocks_items"));
        at(t + 59, mc -> {
            mc.setScreen(null);
            server(mc, player -> player.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        });
        return t + 62;
    }

    /** The Parts Bench's side for tractors. */
    private static int bench(int t) {
        BlockPos bench = new BlockPos(2, -60, 3);
        at(t, mc -> server(mc, player -> {
            field(player, 4500, GRASS, AIR);
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, net.minecraft.core.Direction.NORTH));
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 64));
        }));
        at(t + 3, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(t + 16, mc -> {
            mc.options.hideGui = false;
            press(mc, mc.options.keyUse, true);
        });
        at(t + 18, mc -> press(mc, mc.options.keyUse, false));
        String[] parts = {"field_tractor_frame", "farm_header_grain", "farm_tool_moldboard", "farm_roof_cab_round", "farm_tire_lug", "farm_engine_popper", "three_point_bar_frame", "farm_seat_pan", "engine_v8"};
        for (int i = 0; i < parts.length; i++) {
            String id = parts[i];
            at(t + 24 + i * 12, mc -> {
                com.reiko.cars.custom.PartKind.Group page = com.reiko.cars.custom.PartRecipe.sorted(mc.level.getRecipeManager()).stream()
                        .filter(it -> it.id().getPath().endsWith("/" + id)).findFirst().orElseThrow().value().group();
                DevShowcase.showPart(mc, id, page, com.reiko.cars.custom.Grade.STOCK);
                DevShowcase.hover(mc, 4.0, 4.0);
            });
            at(t + 34 + i * 12, mc -> shot(mc, "farm_bench_" + id));
        }
        t += 36 + parts.length * 12;
        at(t, mc -> {
            mc.setScreen(null);
            server(mc, player -> player.setGameMode(net.minecraft.world.level.GameType.CREATIVE));
        });
        return t + 2;
    }

    /** What every car can have, on tractors: badges and plates, paint in patterns, wraps, dents, chains, rust, and an engine on a hoist. */
    private static int mods(int t) {
        String[] ids = {"garden_tractor_frame", "row_crop_frame", "utility_tractor_frame", "field_tractor_frame", "combine_frame"};
        String[] looks = {"bars", "badges", "livery", "wrap", "hurt", "rust"};
        for (String look : looks) {
            if (!ONE.isEmpty() && !ONE.contains(look)) {
                continue;
            }
            at(t, mc -> {
                mc.options.hideGui = true;
                var wraps = DevShowcaseWraps.drawn();
                var badges = DevShowcaseBadges.drawn();
                server(mc, player -> {
                    field(player, 4000, Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.AIR.defaultBlockState());
                    for (int i = 0; i < ids.length; i++) {
                        double x = (i - 2) * 5.6;
                        if (look.equals("rust")) {
                            CarType type = one(ids[i]).type();
                            CustomCar wreck = com.reiko.cars.custom.Wrecks.create(player.serverLevel(), com.reiko.cars.custom.Wrecks.of(type,
                                    i % 2 == 0 ? com.reiko.cars.custom.Wrecks.Kind.BARN : com.reiko.cars.custom.Wrecks.Kind.JUNKYARD, net.minecraft.util.RandomSource.create(i + 3L)), new Vec3(x, -60.0, 0.0), 180.0F);
                            player.serverLevel().addFreshEntity(wreck);
                            HERE.add(wreck);
                            continue;
                        }
                        CustomCar car = place(player.serverLevel(), one(ids[i]), x, 0.0, 180.0F);
                        switch (look) {
                            case "bars" -> {
                                Build build = car.build().without(com.reiko.cars.custom.PartSlot.WINDSHIELD).without(com.reiko.cars.custom.PartSlot.DOOR_FL).without(com.reiko.cars.custom.PartSlot.DOOR_FR);
                                for (String part : new String[] {"farm_roof_rollbar", "farm_beacon", "farm_guidance"}) {
                                    CustomPart what = CustomParts.get(part);
                                    build = build.with(com.reiko.cars.custom.PartSlot.of(what.kind()).getFirst(), com.reiko.cars.custom.Fitted.tight(what));
                                }
                                car.setBuild(i == 4 ? build.without(com.reiko.cars.custom.PartSlot.MIRRORS) : build);
                            }
                            case "badges" -> {
                                car.setBadges(com.reiko.cars.badge.Badges.all(badges.get(i % badges.size())));
                                car.setPlate("FARM " + i);
                            }
                            case "livery" -> car.setLivery(new com.reiko.cars.tuning.Livery(7, 1, com.reiko.cars.tuning.Livery.Stripes.values()[i % 4], com.reiko.cars.tuning.Livery.FIRE,
                                    com.reiko.cars.tuning.Livery.Flames.values()[i % 3], 5, com.reiko.cars.tuning.Livery.TwoTone.values()[i % 4]));
                            case "wrap" -> car.setWrap(wraps.get(i % wraps.size()));
                            default -> {
                                car.setChains(com.reiko.cars.climate.Chains.pack(com.reiko.cars.climate.Chains.NEW, com.reiko.cars.climate.Chains.NEW));
                                car.setDirt(i % 2 == 0 ? 0.9F : 0.0F);
                                var was = car.condition();
                                car.setCondition(new com.reiko.cars.car.CarCondition(was.oil(), was.engine(), was.tires(), was.brakes(), 0.2F, was.damage()
                                        .withDent(com.reiko.cars.car.CarDamage.Zone.FRONT, 1.0F).withDent(com.reiko.cars.car.CarDamage.Zone.LEFT, 1.0F).withDent(com.reiko.cars.car.CarDamage.Zone.RIGHT, 1.0F)));
                            }
                        }
                    }
                });
            });
            t += 24;
            for (int i = 0; i < ids.length; i++) {
                double x = (i - 2) * 5.6;
                float far = i == 0 ? 0.6F : i == 4 ? 1.4F : 1.0F;
                at(t, mc -> aim(mc, x, -59.2 + far * 0.3, 0.0, -2.9 * far, 1.9 * far, -4.4 * far));
                at(t + 8, mc -> shot(mc, "farm_mods_" + look + "_" + ids[(int) Math.round(x / 5.6 + 2)]));
                t += 10;
            }
        }
        if (ONE.isEmpty() || ONE.contains("hoist")) {
            var hoist = new com.reiko.cars.hoist.EngineHoist[1];
            at(t, mc -> server(mc, player -> {
                field(player, 4000, Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.AIR.defaultBlockState());
                Examples.Wild one = one("utility_tractor_frame");
                Build build = one.build();
                for (com.reiko.cars.custom.PartSlot slot : one.build().slots()) {
                    if (slot == com.reiko.cars.custom.PartSlot.PLOW || slot == com.reiko.cars.custom.PartSlot.HOOD || slot == com.reiko.cars.custom.PartSlot.SKIRTS || slot == com.reiko.cars.custom.PartSlot.EXHAUST
                            || slot == com.reiko.cars.custom.PartSlot.DRIVETRAIN || slot == com.reiko.cars.custom.PartSlot.EXHAUST_TIPS || slot == com.reiko.cars.custom.PartSlot.DIFFERENTIAL) {
                        build = build.without(slot);
                    }
                }
                tractor = place(player.serverLevel(), new Examples.Wild(one.id(), one.type(), one.color(), build, one.wiring()), 0.5, 0.0, 0.0F);
                hoist[0] = DevShowcase.hoist(player.serverLevel(), 0.5, 2.6, 180.0F);
                HERE.add(hoist[0]);
            }));
            at(t + 10, mc -> aim(mc, 0.6, -59.0, 2.0, 3.4, 1.6, 3.0));
            at(t + 20, mc -> shot(mc, "farm_mods_hoist_1"));
            at(t + 21, mc -> server(mc, player -> {
                ReikoCars.LOGGER.info("Farm: hoist: {}", com.reiko.cars.hoist.EngineSwap.stuck(tractor.workpiece(), player));
                hoist[0].work(player);
            }));
            at(t + 60, mc -> shot(mc, "farm_mods_hoist_2"));
            at(t + 130, mc -> shot(mc, "farm_mods_hoist_3"));
            t += 132;
        }
        return t;
    }

    /** The pictures: a farm, and everything at work on it. */
    private static int hero(int t) {
        BlockState hay = ModBlocks.SWATH.get().defaultBlockState().setValue(SwathBlock.KIND, SwathBlock.Kind.HAY).setValue(SwathBlock.LAYERS, 4);
        BlockState straw = ModBlocks.SWATH.get().defaultBlockState().setValue(SwathBlock.KIND, SwathBlock.Kind.STRAW).setValue(SwathBlock.LAYERS, 3);
        at(t, mc -> {
            pretty = true;
            server(mc, player -> player.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_RANDOMTICKING).set(0, player.server)); // (or the ground dries out in patches)
        });
        for (Work work : List.of(
                new Work("hero_plow", "field_tractor_frame", "big_plow", GRASS, AIR, 110, -6.5, 3.4, -5.5, 1.5, (player, car) -> strip(player.serverLevel(), 5, 14, Blocks.FARMLAND.defaultBlockState(), AIR)),
                new Work("hero_plant", "hay_tractor", "planter", MOIST, AIR, 100, -5.5, 3.0, 4.5, 2.0, (player, car) -> {
                    fill(car, new ItemStack(Items.WHEAT_SEEDS, 64), new ItemStack(Items.TORCHFLOWER_SEEDS, 64), new ItemStack(Items.BEETROOT_SEEDS, 64));
                    strip(player.serverLevel(), 2, 14, MOIST, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 4));
                }),
                new Work("hero_combine", "combine_frame", null, MOIST, grown(Blocks.WHEAT), 120, -7.0, 4.4, -7.5, -1.0, (player, car) -> {
                    strip(player.serverLevel(), 3, 14, MOIST, AIR);
                    strip(player.serverLevel(), 6, 6, MOIST, straw);
                    strip(player.serverLevel(), 11, 11, MOIST, straw);
                    car.gear().moveFront(player);
                }),
                new Work("hero_hay", "hay_tractor", "round_baler", GRASS, AIR, 130, -6.0, 3.2, 6.0, 4.0, (player, car) -> {
                    for (int x = -10; x <= 0; x += 5) {
                        strip(player.serverLevel(), x, x, GRASS, hay);
                    }
                    for (int i = 0; i < 9; i++) {
                        player.serverLevel().setBlockAndUpdate(new BlockPos(4 + i * 5 % 9, -60, 10 - i * 6), ModBlocks.ROUND_HAY_BALE.get().defaultBlockState());
                    }
                }),
                new Work("hero_lawn", "garden_tractor_frame", null, GRASS, Blocks.SHORT_GRASS.defaultBlockState(), 110, -3.0, 2.2, -3.4, 0.0, (player, car) -> {
                    for (int x = 2; x < 14; x++) {
                        strip(player.serverLevel(), x, x, ModBlocks.MOWN_GRASS.get().defaultBlockState().setValue(com.reiko.cars.farm.MownGrassBlock.STRIPE,
                                Math.floorDiv(x, 2) % 2 == 0 ? com.reiko.cars.farm.MownGrassBlock.Stripe.LIGHT : com.reiko.cars.farm.MownGrassBlock.Stripe.DARK), AIR);
                    }
                    car.gear().moveDeck(player);
                }))) {
            t = work(t, work);
        }
        // Everything there is, in front of the barn.
        if (ONE.isEmpty() || ONE.contains("hero_all")) {
            at(t, mc -> server(mc, player -> {
                field(player, 3000, GRASS, AIR);
                ServerLevel level = player.serverLevel();
                String[] ids = {"garden_tractor_frame", "row_crop_frame", "hay_tractor", "field_tractor_frame", "combine_frame"};
                double[] at = {-7.0, -4.0, -0.4, 4.0, 9.6};
                for (int i = 0; i < ids.length; i++) {
                    place(level, one(ids[i]), at[i], -22.0 - i * 1.1, 28.0F);
                }
            }));
            at(t + 24, mc -> aim(mc, 0.4, -59.0, -24.0, -3.4, 2.0, 10.4));
            at(t + 40, mc -> shot(mc, "farm_hero_all"));
            t += 42;
        }
        if (ONE.isEmpty() || ONE.contains("hero_tools")) {
            at(t, mc -> server(mc, player -> {
                field(player, 3000, GRASS, AIR);
                String[] ids = {"square_baler", "round_baler", "bale_wagon", "sprayer", "disc", "rake", "drill", "big_plow", "planter", "tiller", "mower", "plow"};
                for (int i = 0; i < ids.length; i++) {
                    tool(player.serverLevel(), ids[i], new double[] {-7.6, -2.6, 2.6, 7.6}[i % 4] * (i / 4 == 0 ? 1.0 : i / 4 == 1 ? 1.15 : 0.62), -30.0 + i / 4 * 5.2, 25.0F);
                }
            }));
            at(t + 24, mc -> aim(mc, 0.0, -59.8, -23.4, -0.6, 5.2, 9.6));
            at(t + 40, mc -> shot(mc, "farm_hero_tools"));
            t += 42;
        }
        // Something under forty years of dust, in the back of the barn.
        if (ONE.isEmpty() || ONE.contains("hero_find")) {
            at(t, mc -> server(mc, player -> {
                field(player, 3000, GRASS, AIR);
                CustomCar find = com.reiko.cars.custom.Wrecks.create(player.serverLevel(), com.reiko.cars.custom.Wrecks.of(CarType.ROW_CROP_FRAME, com.reiko.cars.custom.Wrecks.Kind.BARN,
                        net.minecraft.util.RandomSource.create(98L)), new Vec3(27.0, -60.0, -28.6), 50.0F);
                player.serverLevel().addFreshEntity(find);
                HERE.add(find);
                box(player.serverLevel(), 23, -60, -26, 23, -60, -26, Blocks.LANTERN.defaultBlockState());
                box(player.serverLevel(), 25, -60, -32, 25, -60, -32, Blocks.LANTERN.defaultBlockState());
                box(player.serverLevel(), 31, -60, -28, 31, -60, -28, Blocks.LANTERN.defaultBlockState());
            }));
            at(t + 24, mc -> aim(mc, 26.8, -59.2, -28.6, -3.3, 0.9, 1.5));
            at(t + 40, mc -> shot(mc, "farm_hero_find"));
            t += 42;
        }
        at(t, mc -> {
            pretty = false;
            server(mc, player -> player.serverLevel().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_RANDOMTICKING).set(3, player.server));
        });
        return t + 1;
    }

    static void script() {
        List<String> only = DevShowcase.MODE.contains(":") ? List.of(DevShowcase.MODE.substring(5).split(",")) : List.of("frames", "tools", "soil", "hay", "grain", "lawn", "loader", "eyes", "blocks", "bench");
        int t = 20;
        for (String part : only) {
            t = switch (part) {
                case "frames" -> frames(t);
                case "tools" -> tools(t);
                case "soil" -> soil(t);
                case "hay" -> hay(t);
                case "grain" -> grain(t);
                case "lawn" -> lawn(t);
                case "loader" -> loader(t);
                case "eyes" -> eyes(t);
                case "blocks" -> blocks(t);
                case "bench" -> bench(t);
                case "mods" -> mods(t);
                case "hero" -> hero(t);
                default -> t;
            };
        }
        at(t + 2, Minecraft::stop);
    }
}
