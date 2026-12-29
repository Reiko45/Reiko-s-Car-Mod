package com.reiko.cars.farm;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * What a mower leaves lying in a field, and a combine behind it: a layer of cut grass, hay, straw or wheat, or several raked up into a row. Grass
 * dries into hay in the sun, or as soon as it's been turned over by a rake; a baler picks up all but that.
 */
public final class SwathBlock extends Block {
    public static final MapCodec<SwathBlock> CODEC = simpleCodec(SwathBlock::new);
    /** How many layers there can be on one block. */
    public static final int MOST = 8;
    public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, MOST);
    public static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);
    private static final VoxelShape[] SHAPES = new VoxelShape[MOST];

    static {
        for (int i = 0; i < MOST; i++) {
            double in = i < 2 ? 0.0 : 0.5 + i * 0.25;
            SHAPES[i] = Block.box(in, 0.0, in, 16.0 - in, 1.5 + i * 1.5, 16.0 - in);
        }
    }

    public enum Kind implements StringRepresentable {
        GRASS("grass"),
        HAY("hay"),
        STRAW("straw"),
        WHEAT("wheat");

        static final Kind[] ALL = values();
        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public SwathBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LAYERS, 1).setValue(KIND, Kind.GRASS));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS, KIND);
    }

    /** Lays {@code layers} of {@code kind} at {@code pos}, on whatever's there of the same: how many there was room for. */
    public static int lay(ServerLevel level, BlockPos pos, Kind kind, int layers) {
        BlockState there = level.getBlockState(pos);
        boolean swath = there.is(ModBlocks.SWATH.get());
        int had = swath ? there.getValue(LAYERS) : 0;
        BlockState lies = ModBlocks.SWATH.get().defaultBlockState().setValue(KIND, kind);
        int more = Math.min(layers, MOST - had);
        if (more <= 0 || swath && there.getValue(KIND) != kind || !swath && !(there.canBeReplaced() && there.getFluidState().isEmpty()) || !lies.canSurvive(level, pos)) {
            return 0;
        }
        level.setBlock(pos, lies.setValue(LAYERS, had + more), Block.UPDATE_ALL);
        return more;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LAYERS) - 1];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.empty(); // (you wade through it)
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState under = level.getBlockState(pos.below());
        return under.is(Blocks.FARMLAND) || under.is(Blocks.DIRT_PATH) || under.isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction way, BlockState other, LevelAccessor level, BlockPos pos, BlockPos at) {
        return way == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, way, other, level, pos, at);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(KIND) == Kind.GRASS;
    }

    /** It dries by day, out in the open, when it isn't raining on it; a thick row more slowly than a thin one. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.isDay() && level.canSeeSky(pos) && !level.isRainingAt(pos.above()) && random.nextInt(1 + state.getValue(LAYERS) / 3) == 0 && CarsConfig.get(CarsConfig.HAY_DRIES)) {
            level.setBlock(pos, state.setValue(KIND, Kind.HAY), Block.UPDATE_ALL);
        }
    }
}
