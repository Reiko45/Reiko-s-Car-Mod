package com.reiko.cars.sheet;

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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A Sheet Metal Bench: a table with an English wheel at the back of it, where flat metal's worked into hoods and fenders for custom cars. Using it opens
 * its screen; sneaking with an empty hand takes off what's on it.
 */
public final class SheetBenchBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<SheetBenchBlock> CODEC = simpleCodec(SheetBenchBlock::new);
    private static final VoxelShape TABLE = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.8, 1.0);

    public SheetBenchBlock(Properties properties) {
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
        return switch (state.getValue(FACING)) {
            case SOUTH -> Shapes.or(TABLE, Shapes.box(0.3, 0.8, 0.0, 0.7, 1.5, 0.3));
            case EAST -> Shapes.or(TABLE, Shapes.box(0.0, 0.8, 0.3, 0.3, 1.5, 0.7));
            case WEST -> Shapes.or(TABLE, Shapes.box(0.7, 0.8, 0.3, 1.0, 1.5, 0.7));
            default -> Shapes.or(TABLE, Shapes.box(0.3, 0.8, 0.7, 0.7, 1.5, 1.0));
        };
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
        return new SheetBenchBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (at, pos, now, entity) -> {
            if (entity instanceof SheetBenchBlockEntity bench) {
                bench.serverTick();
            }
        };
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SheetBenchBlockEntity bench) {
            Block.popResource(level, pos, bench.takeAway());
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    // ---- using it ----

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!SheetBenchBlockEntity.isPanel(held) || !(level.getBlockEntity(pos) instanceof SheetBenchBlockEntity bench) || !bench.work().isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            bench.put(SheetBenchBlockEntity.offTheTop(held));
            SheetBenchMenu.open(serverPlayer, bench);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SheetBenchBlockEntity bench)) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Component why = bench.busy(player);
            if (why != null) {
                player.displayClientMessage(why, true);
            } else if (player.isSecondaryUseActive() && player.getMainHandItem().isEmpty()) {
                player.getInventory().placeItemBackInInventory(bench.takeAway());
            } else {
                SheetBenchMenu.open(serverPlayer, bench);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
