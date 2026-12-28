package com.reiko.cars.custom;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * An Engine Stand: an engine bolted by its back to a post, at a height to work on. Right-click it with an engine block, or with an
 * engine in one piece, to put it on; then parts go in by hand, as they do on a car (see {@link EngineStandBlockEntity}). With an
 * empty hand it turns the engine over a quarter at a time, and sneaking, takes it off.
 */
public final class EngineStandBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<EngineStandBlock> CODEC = simpleCodec(EngineStandBlock::new);
    /** Whether there's an engine on it, and room taken up. */
    public static final BooleanProperty LOADED = BooleanProperty.create("engine");
    private static final Map<Direction, VoxelShape> EMPTY = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> FULL = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape post = switch (facing) {
                case SOUTH -> Block.box(5, 0, 0, 11, 16, 4);
                case EAST -> Block.box(0, 0, 5, 4, 16, 11);
                case WEST -> Block.box(12, 0, 5, 16, 16, 11);
                default -> Block.box(5, 0, 12, 11, 16, 16);
            };
            VoxelShape foot = facing.getAxis() == Direction.Axis.Z ? Block.box(1, 0, 0, 15, 3, 16) : Block.box(0, 0, 1, 16, 3, 15);
            VoxelShape engine = switch (facing) {
                case SOUTH -> Block.box(2, 6, 3, 14, 16, 16);
                case EAST -> Block.box(3, 6, 2, 16, 16, 14);
                case WEST -> Block.box(0, 6, 2, 13, 16, 14);
                default -> Block.box(2, 6, 0, 14, 16, 13);
            };
            EMPTY.put(facing, Shapes.or(foot, post).optimize());
            FULL.put(facing, Shapes.or(foot, post, engine).optimize());
        }
    }

    public EngineStandBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LOADED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LOADED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(LOADED) ? FULL : EMPTY).get(state.getValue(FACING));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EngineStandBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return !level.isClientSide ? null : (at, pos, now, entity) -> {
            if (entity instanceof EngineStandBlockEntity stand) {
                stand.clientTick();
            }
        };
    }

    // ---- using it ----

    /** An engine goes on the stand. (What goes in one is told by where the player's looking: see EngineStandActionPayload.) */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof EngineStandBlockEntity stand)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        CustomPart part = CustomPartItem.of(held);
        if (part == null || hand != InteractionHand.MAIN_HAND) {
            // Tools and dyes with nothing to use them on, and blocks to put down, do what they always do.
            return held.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            Component no = stand.refusal(held);
            if (no != null) {
                player.displayClientMessage(no, true);
            } else {
                stand.put(held);
                held.consume(1, player);
                level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4F, 1.3F);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof EngineStandBlockEntity stand) || !player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (stand.engine() == null) {
                player.displayClientMessage(Component.translatable("custom.reikocars.stand_empty"), true);
            } else if (player.isSecondaryUseActive()) {
                ItemStack engine = stand.take();
                if (!player.getInventory().add(engine)) {
                    player.drop(engine, false);
                }
                level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.8F, 0.7F);
            } else {
                stand.turnOver();
                level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof EngineStandBlockEntity stand && stand.engine() != null) {
            Block.popResource(level, pos, stand.take());
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** How far on the engine is: 0 with none on it, 15 with a finished one. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof EngineStandBlockEntity stand ? stand.signal() : 0;
    }
}
