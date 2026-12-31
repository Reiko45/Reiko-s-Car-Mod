package com.reiko.cars.chassis;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Frame Table: a flat steel table full of holes to clamp things in, with a little model of a frame standing on it. Using it opens its
 * screen, where that frame's designed and its tubes are cut; a frame of somebody's own, or a blueprint of a car on one, can be put on it to go
 * on from.
 */
public final class FrameTableBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<FrameTableBlock> CODEC = simpleCodec(FrameTableBlock::new);
    private static final VoxelShape SHAPE = Shapes.or(Shapes.box(0.0, 0.62, 0.0, 1.0, 0.82, 1.0), Shapes.box(0.06, 0.0, 0.06, 0.94, 0.62, 0.94));

    public FrameTableBlock(Properties properties) {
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

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FrameTableBlockEntity(pos, state);
    }

    // ---- using it ----

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        FrameDesign design = FrameTableBlockEntity.of(held);
        TrailerDesign trailer = FrameTableBlockEntity.trailer(held);
        if (design == null && trailer == null || !(level.getBlockEntity(pos) instanceof FrameTableBlockEntity table)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Component why = table.busy(player);
            if (why != null) {
                player.displayClientMessage(why, true);
            } else {
                if (trailer != null) {
                    table.takeUp(serverPlayer, held, trailer);
                } else {
                    table.takeUp(serverPlayer, held, design);
                }
                FrameTableMenu.open(serverPlayer, table);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FrameTableBlockEntity table)) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Component why = table.busy(player);
            if (why != null) {
                player.displayClientMessage(why, true);
            } else {
                FrameTableMenu.open(serverPlayer, table);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
