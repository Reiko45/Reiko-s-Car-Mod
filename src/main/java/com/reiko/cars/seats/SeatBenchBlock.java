package com.reiko.cars.seats;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Seat Bench: a seat's frame clamped on top of it to weld, blocks of foam underneath, and rolls of cloth on a rail along the back. It's lit while somebody's making something at it. */
public final class SeatBenchBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<SeatBenchBlock> CODEC = simpleCodec(SeatBenchBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape TOP = Shapes.or(Block.box(0, 12, 0, 16, 14, 16), Block.box(1, 0, 1, 15, 12, 15));
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(Direction.NORTH, Shapes.or(TOP, Block.box(0, 14, 5, 16, 24, 15)), Direction.SOUTH, Shapes.or(TOP, Block.box(0, 14, 1, 16, 24, 11)),
            Direction.WEST, Shapes.or(TOP, Block.box(5, 14, 0, 15, 24, 16)), Direction.EAST, Shapes.or(TOP, Block.box(1, 14, 0, 11, 24, 16)));

    public SeatBenchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            SeatMenu.open(serverPlayer, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Lights it, or puts it out. */
    void light(Level level, BlockPos pos, boolean lit) {
        BlockState state = level.getBlockState(pos);
        if (state.is(this) && state.getValue(LIT) != lit) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, lit));
        }
        if (lit) {
            level.scheduleTick(pos, this, SeatWork.LONGEST + 300); // (so it doesn't stay lit for good, whatever becomes of whoever's at it)
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        light(level, pos, false);
    }

    /** Sparks off the frame, and crumbs of foam. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction front = state.getValue(FACING);
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 1.1, z, front.getStepX() * 0.3, 0.25, front.getStepZ() * 0.3);
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.YELLOW_WOOL.defaultBlockState()), x, pos.getY() + 1.15, z, front.getStepX() * 0.1, 0.1, front.getStepZ() * 0.1);
    }
}
