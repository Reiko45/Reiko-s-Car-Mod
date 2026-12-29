package com.reiko.cars.wheels;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

/** A Tire Machine, or a Wheel Balancer: there's a rim or a wheel on it, and it's worked by using it, or holding use on it. */
public final class WheelStandBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<WheelStandBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            com.mojang.serialization.Codec.BOOL.fieldOf("balancer").forGetter(block -> block.balancer), propertiesCodec()
    ).apply(instance, WheelStandBlock::new));
    private static final VoxelShape TABLE = Shapes.or(Block.box(1, 0, 1, 15, 11, 15), Block.box(2, 11, 2, 14, 12, 14));
    private static final VoxelShape CABINET = Block.box(1, 0, 1, 15, 16, 15);

    public final boolean balancer;

    public WheelStandBlock(boolean balancer, Properties properties) {
        super(properties);
        this.balancer = balancer;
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
        return balancer ? CABINET : TABLE;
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
        return balancer ? new BalancerBlockEntity(pos, state) : new TireMachineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type != ModBlockEntities.TIRE_MACHINE.get() && type != ModBlockEntities.WHEEL_BALANCER.get() ? null
                : (at, pos, now, entity) -> ((WheelStandBlockEntity) entity).tick();
    }

    // ---- using it ----

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // (Whatever's in the hand that isn't for this, it's worked as with an empty one.)
        return hand == InteractionHand.MAIN_HAND && !held.isEmpty() ? use(level, pos, player, held, hit) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return use(level, pos, player, ItemStack.EMPTY, hit).result();
    }

    private static ItemInteractionResult use(Level level, BlockPos pos, Player player, ItemStack held, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WheelStandBlockEntity stand)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            // To which side of it, seen from its front: turning a wheel by hand, that's which way it goes.
            Direction right = level.getBlockState(pos).getValue(FACING).getCounterClockWise();
            double side = (hit.getLocation().x - pos.getX() - 0.5) * right.getStepX() + (hit.getLocation().z - pos.getZ() - 0.5) * right.getStepZ();
            stand.use(player, held, side);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WheelStandBlockEntity stand) {
            stand.takeAll().forEach(stack -> Block.popResource(level, pos, stack));
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
