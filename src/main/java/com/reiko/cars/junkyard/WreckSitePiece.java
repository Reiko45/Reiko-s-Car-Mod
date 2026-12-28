package com.reiko.cars.junkyard;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartsBenchBlock;
import com.reiko.cars.custom.Wrecks;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.WolfVariants;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/**
 * Builds a {@link WreckSite}. Measured from the corner on its front left: x to the right along the front, z to the back, y up from the
 * ground it stands on. (For the game's own turning of blocks that makes south the front, north the back and east the right.)
 *
 * <p>It's built a chunk at a time, each time all over again from the same seed, and only what's in the chunk is kept. So everything
 * that's left to chance takes its turn at {@link #seed}'s dice whether or not it's in this chunk.
 */
public final class WreckSitePiece extends StructurePiece {
    // The junkyard's fence and gate.
    private static final int YARD_WIDTH = 34;
    private static final int YARD_DEPTH = 31;
    private static final int GATE_LEFT = 13;
    private static final int GATE_RIGHT = 20;
    // The barn's ridge, which is how far its roof goes up from either side.
    private static final int BARN_WIDTH = 11;
    private static final int BARN_DEPTH = 15;
    private static final int RIDGE = BARN_WIDTH / 2;

    private static final ResourceKey<LootTable> YARD_CHEST = loot("junkyard");
    private static final ResourceKey<LootTable> BARN_CHEST = loot("old_barn");

    private final Wrecks.Kind kind;
    private final long seed;

    public WreckSitePiece(Wrecks.Kind kind, long seed, BlockPos corner, Direction facing) {
        super(ModWorldgen.WRECK_SITE_PIECE.get(), 0, makeBoundingBox(corner.getX(), corner.getY(), corner.getZ(), facing, width(kind), height(kind), depth(kind)));
        this.kind = kind;
        this.seed = seed;
        setOrientation(facing);
    }

    public WreckSitePiece(CompoundTag tag) {
        super(ModWorldgen.WRECK_SITE_PIECE.get(), tag);
        this.kind = Wrecks.Kind.byName(tag.getString("Site"));
        this.seed = tag.getLong("Seed");
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("Site", kind.getSerializedName());
        tag.putLong("Seed", seed);
    }

    private static ResourceKey<LootTable> loot(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, ReikoCars.id("chests/" + name));
    }

    static int width(Wrecks.Kind kind) {
        return switch (kind) {
            case JUNKYARD -> YARD_WIDTH;
            case ROADSIDE -> 7;
            case BARN -> BARN_WIDTH;
        };
    }

    static int depth(Wrecks.Kind kind) {
        return switch (kind) {
            case JUNKYARD -> YARD_DEPTH;
            case ROADSIDE -> 11;
            case BARN -> BARN_DEPTH;
        };
    }

    private static int height(Wrecks.Kind kind) {
        return switch (kind) {
            case JUNKYARD -> 8;
            case ROADSIDE -> 5;
            case BARN -> 11;
        };
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk,
            ChunkPos chunkPos, BlockPos pos) {
        RandomSource dice = RandomSource.create(seed);
        switch (kind) {
            case JUNKYARD -> yard(level, chunk, dice);
            case ROADSIDE -> roadside(level, chunk, dice);
            case BARN -> barn(level, chunk, dice);
        }
    }

    // ---- the junkyard: a fenced lot with an office, rows of wrecks either side of a lane, and scrap round the edges ----

    private void yard(WorldGenLevel level, BoundingBox chunk, RandomSource dice) {
        ground(level, chunk, YARD_WIDTH, YARD_DEPTH, 8, (x, z) -> {
            boolean lane = x > GATE_LEFT && x < GATE_RIGHT;
            int roll = roll(x, z, 100);
            return roll < (lane ? 45 : 15) ? Blocks.PACKED_MUD : roll < (lane ? 90 : 78) ? Blocks.GRAVEL : roll < 92 ? Blocks.COBBLESTONE : Blocks.TUFF;
        });
        fence(level, chunk);
        office(level, chunk);
        // Wrecks, nose to the lane (or tail to it); where there's none, there's junk.
        for (int bay = 0; bay < 10; bay++) {
            boolean left = bay < 4;
            double x = left ? 8.0 : 26.0;
            double z = left ? 12.5 + bay * 4 : 4.5 + (bay - 4) * 4;
            boolean taken = dice.nextFloat() < 0.8F;
            int way = (left ? 1 : -1) * (dice.nextFloat() < 0.7F ? 1 : -1);
            Wrecks.Wreck wreck = Wrecks.random(kind, dice);
            float askew = dice.nextFloat() * 16.0F - 8.0F;
            double off = dice.nextDouble() * 1.2 - 0.6;
            if (taken) {
                put(level, chunk, wreck, askew, x + off, z, way, 0);
            }
            for (int i = 0; i < 4; i++) {
                int px = Mth.floor(x) - 3 + i * 2 + dice.nextInt(2);
                int pz = Mth.floor(z) - 1 + dice.nextInt(2);
                int what = dice.nextInt(5);
                if (!taken) {
                    junk(level, chunk, what, px, 0, pz);
                }
            }
        }
        // Along the fences, and piled up at the back.
        for (int z = 11; z < YARD_DEPTH - 3; z++) {
            for (int x : new int[] {1, YARD_WIDTH - 2}) {
                int what = dice.nextInt(9);
                int high = 1 + dice.nextInt(2);
                for (int y = 0; what < 5 && y < (what == 0 || what >= 3 ? high : 1); y++) {
                    junk(level, chunk, what, x, y, z);
                }
            }
        }
        for (int x = 1; x < YARD_WIDTH - 1; x++) {
            double hill = 1.6 + 1.5 * Math.sin(x * 0.55 + (seed & 7)) + dice.nextDouble();
            for (int row = 0; row < 2; row++) {
                int high = Mth.clamp(Mth.floor(hill) + row, 0, 4);
                for (int y = 0; y < high; y++) {
                    junk(level, chunk, 0, x, y, YARD_DEPTH - 3 + row);
                }
                if (high < 3 && dice.nextFloat() < 0.35F) {
                    junk(level, chunk, 1, x, high, YARD_DEPTH - 3 + row);
                }
            }
        }
        dog(level, chunk, 10.5, 6.5);
    }

    /** Whether there's a sheet of fence at (x, z), {@code y} up: here and there the top one's gone. */
    private boolean isFenced(int x, int y, int z) {
        boolean side = (x == 0 || x == YARD_WIDTH - 1) && z >= 1 && z < YARD_DEPTH;
        boolean end = (z == 1 || z == YARD_DEPTH - 1) && x >= 0 && x < YARD_WIDTH && (z != 1 || x < GATE_LEFT || x > GATE_RIGHT);
        return (side || end) && !isPost(x, z) && (y == 0 || y == 1 && roll(x, z, 11) != 0);
    }

    private static boolean isPost(int x, int z) {
        boolean side = (x == 0 || x == YARD_WIDTH - 1) && z >= 1 && ((z - 1) % 7 == 0 && z < YARD_DEPTH - 3 || z == YARD_DEPTH - 1);
        return side || z == 1 && (x == 6 || x == GATE_LEFT || x == GATE_RIGHT || x == 27) || z == YARD_DEPTH - 1 && x % 11 == 0;
    }

    private void fence(WorldGenLevel level, BoundingBox chunk) {
        BlockState post = Blocks.SPRUCE_LOG.defaultBlockState();
        for (int x = 0; x < YARD_WIDTH; x++) {
            for (int z = 1; z < YARD_DEPTH; z++) {
                if (isPost(x, z)) {
                    boolean gate = z == 1 && (x == GATE_LEFT || x == GATE_RIGHT);
                    for (int y = 0; y < (gate ? 5 : 3); y++) {
                        placeBlock(level, post, x, y, z, chunk);
                    }
                }
                for (int y = 0; y < 2; y++) {
                    if (isFenced(x, y, z)) {
                        placeBlock(level, ModBlocks.CORRUGATED_FENCE.get().defaultBlockState()
                                .setValue(IronBarsBlock.NORTH, joins(x, y, z + 1)).setValue(IronBarsBlock.SOUTH, joins(x, y, z - 1))
                                .setValue(IronBarsBlock.EAST, joins(x + 1, y, z)).setValue(IronBarsBlock.WEST, joins(x - 1, y, z)), x, y, z, chunk);
                    }
                }
            }
        }
        // Over the gate: a beam high enough for a truck, with a car on it so nobody can miss the place.
        for (int x = GATE_LEFT; x <= GATE_RIGHT; x++) {
            placeBlock(level, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X), x, 5, 1, chunk);
        }
        junk(level, chunk, 0, GATE_LEFT, 6, 1);
        junk(level, chunk, 0, GATE_RIGHT, 6, 1);
        for (int x : new int[] {GATE_LEFT + 1, GATE_RIGHT - 1}) {
            placeBlock(level, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), x, 4, 1, chunk);
        }
        sign(level, chunk, 16, 5, 0, Component.empty(), Component.translatable("junkyard.reikocars.sign.1"), Component.translatable("junkyard.reikocars.sign.2"),
                Component.empty());
        sign(level, chunk, 17, 5, 0, Component.empty(), Component.translatable("junkyard.reikocars.sign.3"), Component.translatable("junkyard.reikocars.sign.4"),
                Component.empty());
    }

    private boolean joins(int x, int y, int z) {
        return isFenced(x, y, z) || isPost(x, z);
    }

    /** A shack inside the gate, with a Parts Bench and whatever the last owner left. */
    private void office(WorldGenLevel level, BoundingBox chunk) {
        for (int x = 2; x <= 8; x++) {
            for (int z = 3; z <= 8; z++) {
                placeBlock(level, Blocks.SPRUCE_PLANKS.defaultBlockState(), x, -1, z, chunk);
                boolean corner = (x == 2 || x == 8) && (z == 3 || z == 8);
                boolean wall = x == 2 || x == 8 || z == 3 || z == 8;
                for (int y = 0; wall && y < 3; y++) {
                    boolean window = y == 1 && (z == 3 && (x == 4 || x == 5) || x == 8 && z == 7);
                    BlockState state = corner ? Blocks.SPRUCE_LOG.defaultBlockState() : !window ? Blocks.SPRUCE_PLANKS.defaultBlockState()
                            : Blocks.GLASS_PANE.defaultBlockState().setValue(IronBarsBlock.EAST, z == 3).setValue(IronBarsBlock.WEST, z == 3)
                                    .setValue(IronBarsBlock.NORTH, z != 3).setValue(IronBarsBlock.SOUTH, z != 3);
                    placeBlock(level, state, x, y, z, chunk);
                }
            }
        }
        for (int x = 1; x <= 9; x++) {
            for (int z = 2; z <= 9; z++) {
                placeBlock(level, Blocks.DARK_OAK_SLAB.defaultBlockState(), x, 3, z, chunk);
            }
        }
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.WEST);
        placeBlock(level, door, 8, 0, 5, chunk);
        placeBlock(level, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 8, 1, 5, chunk);
        placeBlock(level, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(PartsBenchBlock.FACING, Direction.SOUTH), 4, 0, 7, chunk);
        placeBlock(level, Blocks.BARREL.defaultBlockState(), 6, 0, 7, chunk);
        placeBlock(level, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST), 3, 0, 5, chunk);
        placeBlock(level, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 5, 2, 5, chunk);
        chest(level, chunk, 3, 0, 7, Direction.SOUTH, YARD_CHEST);
    }

    // ---- a lone wreck: on what's left of a road, in the weeds, or against the tree that stopped it ----

    private void roadside(WorldGenLevel level, BoundingBox chunk, RandomSource dice) {
        int story = dice.nextInt(3);
        for (int x = 0; x < 7; x++) {
            for (int z = 0; z < 11; z++) {
                int roll = roll(x, z, 100);
                boolean under = x >= 2 && x <= 4 && z >= 2 && z <= 8;
                Block floor = story == 0 && x >= 1 && x <= 5 ? roll < 72 ? ModBlocks.ASPHALT.get() : roll < 92 ? Blocks.GRAVEL : Blocks.PACKED_MUD
                        : under ? roll < 60 ? Blocks.GRAVEL : Blocks.PACKED_MUD : roll < 18 ? Blocks.GRAVEL : null;
                patch(level, chunk, x, z, floor);
            }
        }
        Wrecks.Wreck wreck = Wrecks.random(kind, dice);
        double yaw = (dice.nextDouble() - 0.5) * (story == 0 ? 1.1 : 0.4);
        put(level, chunk, wreck, dice.nextFloat() * 8.0F - 4.0F, 3.5, story == 2 ? 8.8 - wreck.type().length / 2.0 : 5.5, yaw, 1);
        if (story == 2) {
            int high = 3 + dice.nextInt(3);
            for (int y = 0; y < high; y++) {
                placeBlock(level, Blocks.OAK_LOG.defaultBlockState(), 3, y, 9, chunk);
            }
        }
        for (int[] spot : new int[][] {{0, 1}, {6, 3}, {0, 8}, {6, 9}, {1, 10}}) {
            int what = dice.nextInt(8);
            if (what < 4 && what > 0) {
                junk(level, chunk, what, spot[0], 0, spot[1]);
            }
        }
    }

    // ---- an old barn, with something under the dust ----

    private void barn(WorldGenLevel level, BoundingBox chunk, RandomSource dice) {
        ground(level, chunk, BARN_WIDTH, BARN_DEPTH, 11, (x, z) -> roll(x, z, 10) < 5 ? Blocks.PACKED_MUD : Blocks.GRAVEL);
        BlockState boards = Blocks.MANGROVE_PLANKS.defaultBlockState();
        BlockState beam = Blocks.DARK_OAK_LOG.defaultBlockState();
        int back = BARN_DEPTH - 2;
        for (int z = 1; z <= back; z++) {
            boolean end = z == 1 || z == back;
            for (int x = 0; x < BARN_WIDTH; x++) {
                boolean side = x == 0 || x == BARN_WIDTH - 1;
                int top = side ? 4 : 4 + Math.min(x, BARN_WIDTH - 1 - x);
                for (int y = 0; y < top; y++) {
                    if (!side && !end) {
                        continue;
                    }
                    boolean post = y < 4 && (side ? (z - 1) % 4 == 0 : z == 1 && (x == 2 || x == BARN_WIDTH - 3));
                    boolean open = z == 1 && x > 3 && x < BARN_WIDTH - 4 && y < 3 || end && x == RIDGE && y == 6; // the doors, ajar; and the loft's window
                    boolean gone = !post && y > 0 && roll(x * 31 + y, z, 16) == 0;
                    boolean door = z == 1 && y < 3 && (x == 3 || x == BARN_WIDTH - 4);
                    if (!open && !gone) {
                        placeBlock(level, post ? beam : door ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : boards, x, y, z, chunk);
                    }
                }
            }
        }
        for (int z = 0; z < BARN_DEPTH; z++) {
            for (int i = 0; i < RIDGE; i++) {
                if (roll(i * 17, z, 13) != 0) {
                    placeBlock(level, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST), i, 4 + i, z, chunk);
                }
                if (roll(i * 17 + 5, z, 13) != 0) {
                    placeBlock(level, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST), BARN_WIDTH - 1 - i, 4 + i, z, chunk);
                }
            }
            placeBlock(level, Blocks.DARK_OAK_SLAB.defaultBlockState(), RIDGE, 4 + RIDGE, z, chunk);
        }
        // The loft, with a ladder up to it and the best of what's here.
        for (int x = 1; x < BARN_WIDTH - 1; x++) {
            for (int z = back - 3; z < back; z++) {
                if (x != 1 || z != back - 2) {
                    placeBlock(level, Blocks.SPRUCE_PLANKS.defaultBlockState(), x, 4, z, chunk);
                }
            }
        }
        for (int y = 0; y <= 4; y++) {
            placeBlock(level, boards, 0, y, back - 2, chunk);
            placeBlock(level, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST), 1, y, back - 2, chunk);
        }
        chest(level, chunk, 5, 5, back - 1, Direction.SOUTH, BARN_CHEST);
        BlockState hay = Blocks.HAY_BLOCK.defaultBlockState();
        for (int[] at : new int[][] {{8, 0, back - 1}, {9, 0, back - 1}, {9, 0, back - 2}, {9, 1, back - 1}, {3, 5, back - 1}, {7, 5, back - 1}, {7, 5, back - 2}}) {
            placeBlock(level, hay.setValue(RotatedPillarBlock.AXIS, Direction.Axis.VALUES[dice.nextInt(3)]), at[0], at[1], at[2], chunk);
        }
        for (int[] at : new int[][] {{1, 3, 2}, {9, 3, 2}, {9, 3, 9}, {2, 5, back - 1}, {5, 8, 6}, {8, 3, 5}, {4, 7, 3}}) {
            placeBlock(level, Blocks.COBWEB.defaultBlockState(), at[0], at[1], at[2], chunk);
        }
        junk(level, chunk, 3, 1, 0, 2);
        junk(level, chunk, 3, 1, 1, 2);
        placeBlock(level, Blocks.BARREL.defaultBlockState(), 9, 0, 2, chunk);
        placeBlock(level, Blocks.DAMAGED_ANVIL.defaultBlockState(), 1, 0, 6, chunk);
        placeBlock(level, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), RIDGE, 3 + RIDGE, 7, chunk);
        put(level, chunk, Wrecks.random(kind, dice), dice.nextFloat() * 4.0F - 2.0F, 5.5, 6.4, 0, -1);
    }

    // ---- what they're made of ----

    private interface Floor {
        Block at(int x, int z);
    }

    /** Lays a floor, with something under it to stand on, and clears {@code high} blocks over it. */
    private void ground(WorldGenLevel level, BoundingBox chunk, int width, int depth, int high, Floor floor) {
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                if (!isHere(chunk, x, z)) {
                    continue;
                }
                placeBlock(level, floor.at(x, z).defaultBlockState(), x, -1, z, chunk);
                fillColumnDown(level, Blocks.DIRT.defaultBlockState(), x, -2, z, chunk);
                clear(level, chunk, x, z, high);
            }
        }
    }

    /** The same for one block of open country: what's there stays, unless there's a hole or {@code floor} says what goes there. */
    private void patch(WorldGenLevel level, BoundingBox chunk, int x, int z, @org.jetbrains.annotations.Nullable Block floor) {
        if (!isHere(chunk, x, z)) {
            return;
        }
        boolean hole = isReplaceableByStructures(getBlock(level, x, -1, z, chunk));
        if (floor != null || hole) {
            placeBlock(level, (floor != null ? floor : Blocks.GRAVEL).defaultBlockState(), x, -1, z, chunk);
        }
        fillColumnDown(level, Blocks.DIRT.defaultBlockState(), x, -2, z, chunk);
        clear(level, chunk, x, z, 5);
    }

    private void clear(WorldGenLevel level, BoundingBox chunk, int x, int z, int high) {
        for (int y = 0; y < high; y++) {
            if (!getBlock(level, x, y, z, chunk).isAir()) {
                placeBlock(level, Blocks.AIR.defaultBlockState(), x, y, z, chunk);
            }
        }
    }

    private boolean isHere(BoundingBox chunk, int x, int z) {
        return chunk.isInside(getWorldPos(x, 0, z));
    }

    /** One of {@code sides}, the same every time for the same place. */
    private int roll(int x, int z, int sides) {
        return (int) Math.floorMod(Mth.getSeed(x, (int) seed, z) >> 7, (long) sides);
    }

    /** One block of junk: a crushed car (0), a scrap heap (1, 2) or a stack of tires (3 and up). */
    private void junk(WorldGenLevel level, BoundingBox chunk, int what, int x, int y, int z) {
        Direction facing = Direction.from2DDataValue(roll(x + y * 7, z, 4));
        BlockState state = what == 0 ? ModBlocks.CRUSHED_CAR.get().defaultBlockState().setValue(CrushedCarBlock.LOOK, CrushedCarBlock.look(getWorldPos(x, y, z)))
                : what < 3 ? ModBlocks.SCRAP_HEAP.get().defaultBlockState() : ModBlocks.TIRE_STACK.get().defaultBlockState();
        placeBlock(level, state.setValue(JunkBlock.FACING, facing), x, y, z, chunk);
    }

    private void chest(WorldGenLevel level, BoundingBox chunk, int x, int y, int z, Direction facing, ResourceKey<LootTable> loot) {
        BlockPos pos = getWorldPos(x, y, z);
        placeBlock(level, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), x, y, z, chunk);
        if (chunk.isInside(pos)) {
            net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(seed ^ pos.asLong()), pos, loot);
        }
    }

    private void sign(WorldGenLevel level, BoundingBox chunk, int x, int y, int z, Component... lines) {
        placeBlock(level, Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, Direction.SOUTH), x, y, z, chunk);
        BlockPos pos = getWorldPos(x, y, z);
        if (chunk.isInside(pos) && level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            SignText text = new SignText(lines, lines, DyeColor.YELLOW, true);
            // (Not setText: that tells the level it's in, and in a chunk that's still being made it isn't in one yet.)
            CompoundTag tag = sign.saveWithoutMetadata(level.registryAccess());
            SignText.DIRECT_CODEC.encodeStart(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), text)
                    .ifSuccess(written -> tag.put("front_text", written));
            sign.loadWithComponents(tag, level.registryAccess());
        }
    }

    /** {@code wreck} with its middle at (x, z) and its nose toward (dx, dz), but for {@code askew} degrees. */
    private void put(WorldGenLevel level, BoundingBox chunk, Wrecks.Wreck wreck, float askew, double x, double z, double dx, double dz) {
        Vec3 at = at(x, z);
        if (!chunk.isInside(BlockPos.containing(at))) {
            return;
        }
        Vec3 way = at(x + dx, z + dz).subtract(at);
        CustomCar car = Wrecks.create(level.getLevel(), wreck, at, (float) Math.toDegrees(Mth.atan2(-way.x, way.z)) + askew);
        if (car != null) {
            level.addFreshEntityWithPassengers(car);
        }
    }

    /** Beware of it: until you've given it a bone. */
    private void dog(WorldGenLevel level, BoundingBox chunk, double x, double z) {
        Vec3 at = at(x, z);
        if (!chunk.isInside(BlockPos.containing(at))) {
            return;
        }
        Wolf dog = EntityType.WOLF.create(level.getLevel());
        if (dog != null) {
            dog.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            level.registryAccess().registryOrThrow(Registries.WOLF_VARIANT).getHolder(WolfVariants.RUSTY).ifPresent(dog::setVariant);
            dog.setPersistenceRequired();
            level.addFreshEntityWithPassengers(dog);
        }
    }

    /** Where (x, z) is in the world, on the ground: 0 to 1 is the first block, so 0.5's the middle of it. */
    public Vec3 at(double x, double z) {
        BoundingBox box = boundingBox;
        double y = box.minY();
        return switch (getOrientation()) {
            case SOUTH -> new Vec3(box.minX() + x, y, box.minZ() + z);
            case WEST -> new Vec3(box.maxX() + 1 - z, y, box.minZ() + x);
            case EAST -> new Vec3(box.minX() + z, y, box.minZ() + x);
            default -> new Vec3(box.minX() + x, y, box.maxZ() + 1 - z);
        };
    }
}
