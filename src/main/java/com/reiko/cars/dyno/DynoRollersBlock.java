package com.reiko.cars.dyno;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A dyno's rollers, for a car's driven wheels to stand on: a low deck with two drums in it. Put enough side by side for the car. */
public final class DynoRollersBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<DynoRollersBlock> CODEC = simpleCodec(DynoRollersBlock::new);
    /** How high a car stands on them, in blocks. */
    public static final double HEIGHT = 3.0 / 16.0;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 3, 16);

    public DynoRollersBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Lined up for a car coming the way the player's looking; or with the ones beside it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState beside = context.getLevel().getBlockState(context.getClickedPos().relative(side));
            if (beside.is(this)) {
                return beside;
            }
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
