package com.reiko.cars.junkyard;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.Shapes;

/** A car that's been through the crusher: a cube of it. Which color it was depends on where it's put, so a stack isn't all alike. */
public final class CrushedCarBlock extends JunkBlock {
    public static final int LOOKS = 4;
    public static final IntegerProperty LOOK = IntegerProperty.create("look", 0, LOOKS - 1);

    public CrushedCarBlock(Properties properties) {
        super(Shapes.block(), properties);
        registerDefaultState(defaultBlockState().setValue(LOOK, 0));
    }

    /** Which it is at {@code pos}. */
    public static int look(BlockPos pos) {
        return (int) Math.floorMod(Mth.getSeed(pos) >> 5, (long) LOOKS);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LOOK);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(LOOK, look(context.getClickedPos()));
    }
}
