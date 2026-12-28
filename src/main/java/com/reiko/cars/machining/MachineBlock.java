package com.reiko.cars.machining;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
 * One of a machine shop's two {@link Machine machines}, each in two blocks: a lathe two wide, with its chuck at the left, and a
 * milling machine two tall. Right-click one with a {@link Blank} to put it on; the main block has the {@link MachineBlockEntity}.
 */
public final class MachineBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<MachineBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(Machine::values).fieldOf("machine").forGetter(block -> block.machine), propertiesCodec()
    ).apply(instance, MachineBlock::new));
    /** A lathe's left block, or a milling machine's bottom one. */
    public static final BooleanProperty MAIN = BooleanProperty.create("main");

    // By which way it's lying: along x, along z.
    private static final VoxelShape[] LATHE_HEAD = {
            Shapes.or(Block.box(0, 0, 2, 16, 9, 14), Block.box(5, 9, 2.5, 16, 16, 13.5), Block.box(0, 9, 4, 5, 10.5, 12)),
            Shapes.or(Block.box(2, 0, 0, 14, 9, 16), Block.box(2.5, 9, 5, 13.5, 16, 16), Block.box(4, 9, 0, 12, 10.5, 5))};
    /** The same as {@link #LATHE_HEAD}, for one facing the other way. */
    private static final VoxelShape[] LATHE_BACK = {
            Shapes.or(Block.box(0, 0, 2, 16, 9, 14), Block.box(0, 9, 2.5, 11, 16, 13.5), Block.box(11, 9, 4, 16, 10.5, 12)),
            Shapes.or(Block.box(2, 0, 0, 14, 9, 16), Block.box(2.5, 9, 0, 13.5, 16, 11), Block.box(4, 9, 11, 12, 10.5, 16))};
    private static final VoxelShape[] LATHE_TAIL = {Block.box(0, 0, 2, 16, 12, 14), Block.box(2, 0, 0, 14, 12, 16)};
    private static final VoxelShape MILL_BASE = Block.box(1, 0, 1, 15, 15, 15);
    private static final VoxelShape MILL_HEAD = Block.box(2, 0, 2, 14, 15, 14);

    public final Machine machine;

    public MachineBlock(Machine machine, Properties properties) {
        super(properties);
        this.machine = machine;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MAIN, true));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MAIN);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean main = state.getValue(MAIN);
        if (machine == Machine.MILL) {
            return main ? MILL_BASE : MILL_HEAD;
        }
        Direction facing = state.getValue(FACING);
        int lying = facing.getAxis() == Direction.Axis.Z ? 0 : 1;
        if (!main) {
            return LATHE_TAIL[lying];
        }
        // The headstock's at the far end from the other block.
        return facing == Direction.NORTH || facing == Direction.EAST ? LATHE_HEAD[lying] : LATHE_BACK[lying];
    }

    // ---- placing and breaking both blocks together (as beds and doors do) ----

    /** Which way the other block is from the one that's {@code state}. */
    private Direction other(BlockState state) {
        Direction way = machine == Machine.MILL ? Direction.UP : state.getValue(FACING).getCounterClockWise();
        return state.getValue(MAIN) ? way : way.getOpposite();
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        BlockPos second = context.getClickedPos().relative(other(state));
        Level level = context.getLevel();
        return !level.isOutsideBuildHeight(second) && level.getWorldBorder().isWithinBounds(second) && level.getBlockState(second).canBeReplaced(context)
                && (machine == Machine.MILL || floor(level, second)) ? state : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.relative(other(state)), state.setValue(MAIN, false), Block.UPDATE_ALL);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == other(state)) {
            return neighbor.is(this) && neighbor.getValue(MAIN) != state.getValue(MAIN) ? state : Blocks.AIR.defaultBlockState();
        }
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    private static boolean floor(LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return machine == Machine.MILL && !state.getValue(MAIN) ? level.getBlockState(pos.below()).is(this) : floor(level, pos);
    }

    /** Breaking the second block breaks the main one properly, so the machine drops from there, with what's on it. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !state.getValue(MAIN)) {
            BlockPos main = pos.relative(other(state));
            if (level.getBlockState(main).is(this)) {
                level.destroyBlock(main, !player.isCreative() && player.hasCorrectToolForDrops(level.getBlockState(main), level, main), player);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MachineBlockEntity machine) {
            Block.popResource(level, pos, machine.takeAway());
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // ---- using it ----

    /** The machine that the block at {@code pos} is part of. */
    @Nullable
    private MachineBlockEntity machine(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(state.getValue(MAIN) ? pos : pos.relative(other(state))) instanceof MachineBlockEntity found ? found : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        MachineBlockEntity found = machine(state, level, pos);
        if (Blank.of(stack) == null || found == null || !found.work().isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Component why = found.refusal(stack, player);
            if (why != null) {
                player.displayClientMessage(why, true);
            } else {
                found.put(stack);
                MachineMenu.open(serverPlayer, found);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        MachineBlockEntity found = machine(state, level, pos);
        if (found == null) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Component why = found.busy(player);
            if (why != null) {
                player.displayClientMessage(why, true);
            } else if (player.isSecondaryUseActive() && player.getMainHandItem().isEmpty()) {
                // Anyone can clear it, so one player's work can't keep everybody else off it.
                player.getInventory().placeItemBackInInventory(found.takeAway());
            } else {
                why = found.notYours(found.work(), player);
                if (why != null) {
                    player.displayClientMessage(why, true);
                } else {
                    MachineMenu.open(serverPlayer, found);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(MAIN) ? new MachineBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type != ModBlockEntities.MACHINE.get() ? null : level.isClientSide ? (at, pos, now, entity) -> ((MachineBlockEntity) entity).clientTick()
                : (at, pos, now, entity) -> ((MachineBlockEntity) entity).serverTick();
    }
}
