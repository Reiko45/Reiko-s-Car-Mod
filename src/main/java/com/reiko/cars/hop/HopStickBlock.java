package com.reiko.cars.hop;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** A ruler four blocks tall, stood beside a car on hydraulics to see how high it hops: three blocks of it, and a board on top. */
public final class HopStickBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<HopStickBlock> CODEC = simpleCodec(HopStickBlock::new);
    public static final int TALL = 4;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, TALL - 1);
    private static final VoxelShape STICK = Block.box(5, 0, 5, 11, 16, 11);
    private static final VoxelShape BOARD = Block.box(1, 0, 5, 15, 16, 11);
    private static final VoxelShape BOARD_TURNED = Block.box(5, 0, 1, 11, 16, 15);

    public HopStickBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PART) < TALL - 1 ? STICK : state.getValue(FACING).getAxis() == Direction.Axis.Z ? BOARD : BOARD_TURNED;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (int i = 1; i < TALL; i++) {
            BlockPos above = context.getClickedPos().above(i);
            if (above.getY() >= context.getLevel().getMaxBuildHeight() || !context.getLevel().getBlockState(above).canBeReplaced(context)) {
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        for (int i = 1; i < TALL; i++) {
            level.setBlock(pos.above(i), state.setValue(PART, i), 3);
        }
    }

    /** It comes down all at once. */
    @Override
    protected BlockState updateShape(BlockState state, Direction from, BlockState other, LevelAccessor level, BlockPos pos, BlockPos there) {
        int part = state.getValue(PART);
        boolean missing = from == Direction.DOWN && part > 0 && !(other.is(this) && other.getValue(PART) == part - 1)
                || from == Direction.UP && part < TALL - 1 && !(other.is(this) && other.getValue(PART) == part + 1);
        return missing ? Blocks.AIR.defaultBlockState() : super.updateShape(state, from, other, level, pos, there);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        int part = state.getValue(PART);
        BlockPos foot = pos.below(part);
        if (!level.isClientSide && player.isCreative() && part > 0 && level.getBlockState(foot).is(this)) {
            level.setBlock(foot, Blocks.AIR.defaultBlockState(), 35); // (nothing's dropped for someone who has it all)
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos.below(state.getValue(PART))) instanceof HopStickBlockEntity stick) {
            stick.use(server);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // ---- a comparator says how high the last hop was ----

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos.below(state.getValue(PART))) instanceof HopStickBlockEntity stick ? stick.signal() : 0;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == 0 ? new HopStickBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type != ModBlockEntities.HOP_STICK.get() ? null : (at, pos, now, entity) -> ((HopStickBlockEntity) entity).tick();
    }
}
