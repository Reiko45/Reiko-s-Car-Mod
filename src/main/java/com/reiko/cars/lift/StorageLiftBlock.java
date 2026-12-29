package com.reiko.cars.lift;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.registry.ModBlockEntities;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A Storage Lift: four posts with a deck between them that a car's driven onto. Up it goes, and there's room for another car underneath.
 * Put another Storage Lift to it and it gets another deck, and posts to go with it, up to {@link StorageLiftBlockEntity#MOST} of them. It
 * isn't for working under cars: that's what a {@link CarLiftBlock} is for.
 *
 * <p>All four posts are put down and broken together. {@link #FACING} is the way a car goes on; the {@link #CORNER} that's numbered 0 has the
 * {@link StorageLiftBlockEntity} at its foot, 1 is {@link #WIDE} blocks to its right, 2 is {@link #LONG} blocks on from it, and 3 is both.
 */
public final class StorageLiftBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<StorageLiftBlock> CODEC = simpleCodec(StorageLiftBlock::new);
    public static final IntegerProperty CORNER = IntegerProperty.create("corner", 0, 3);
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    /** How many blocks it is from one post to the next, across and along. */
    public static final int WIDE = 4;
    public static final int LONG = 5;
    /** How many blocks of post there are to a deck. */
    public static final int TIERS = 3;

    private static final VoxelShape POST = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape FOOT = Shapes.or(POST, Block.box(1, 0, 1, 15, 1, 15)).optimize();
    /** Flat enough on the floor to stand a lift over. */
    private static final double FLAT = 0.13;

    /** The second block up is where the first post has its buttons. */
    public enum Part implements StringRepresentable {
        FOOT, PANEL, SHAFT, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public StorageLiftBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CORNER, 0).setValue(PART, Part.FOOT));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CORNER, PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PART) == Part.FOOT ? FOOT : POST;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** The foot of post {@code corner} of the lift whose main post's foot is at {@code main}. */
    public static BlockPos corner(BlockPos main, Direction facing, int corner) {
        return main.relative(facing.getClockWise(), (corner & 1) * WIDE).relative(facing, (corner >> 1) * LONG);
    }

    /** The foot of its main post, from any block of any of them. */
    public static BlockPos main(BlockGetter level, BlockState state, BlockPos pos) {
        BlockPos foot = pos;
        for (int i = 0; i < TIERS * StorageLiftBlockEntity.MOST && level.getBlockState(foot).is(state.getBlock()) && level.getBlockState(foot).getValue(PART) != Part.FOOT; i++) {
            foot = foot.below();
        }
        int corner = state.getValue(CORNER);
        Direction facing = state.getValue(FACING);
        return foot.relative(facing.getClockWise(), -(corner & 1) * WIDE).relative(facing, -(corner >> 1) * LONG);
    }

    @Nullable
    public static StorageLiftBlockEntity lift(BlockGetter level, BlockState state, BlockPos pos) {
        return level.getBlockEntity(main(level, state, pos)) instanceof StorageLiftBlockEntity lift ? lift : null;
    }

    // ---- putting it up and taking it down, all of it at once ----

    /** It goes up ahead of whoever puts it there: to the right of where they put it, or to the left if there's only room there. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        for (int corner = 0; corner <= 1; corner++) {
            if (fits(context, context.getClickedPos().relative(facing.getClockWise(), -corner * WIDE), facing)) {
                return defaultBlockState().setValue(FACING, facing).setValue(CORNER, corner);
            }
        }
        if (context.getPlayer() != null && context.getLevel().isClientSide) {
            context.getPlayer().displayClientMessage(Component.translatable("storage.reikocars.no_room", WIDE + 1, LONG + 1, TIERS), true);
        }
        return null;
    }

    private static boolean fits(BlockPlaceContext context, BlockPos main, Direction facing) {
        Level level = context.getLevel();
        for (int corner = 0; corner <= 3; corner++) {
            BlockPos foot = corner(main, facing, corner);
            if (!floor(level, foot) || !level.getWorldBorder().isWithinBounds(foot)) {
                return false;
            }
            for (int tier = 0; tier < TIERS; tier++) {
                BlockPos at = foot.above(tier);
                if (level.isOutsideBuildHeight(at) || !level.getBlockState(at).canBeReplaced(context)) {
                    return false;
                }
            }
        }
        for (int across = 1; across < WIDE; across++) {
            for (int along = 0; along <= LONG; along++) {
                BlockPos at = main.relative(facing.getClockWise(), across).relative(facing, along);
                if (level.getBlockState(at).getCollisionShape(level, at).max(Direction.Axis.Y) > FLAT) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        putUp(level, main(level, state, pos), state.getValue(FACING));
    }

    /** Puts up a whole lift with one deck, its main post at {@code main}, for cars to go on heading {@code facing}. */
    public void putUp(Level level, BlockPos main, Direction facing) {
        posts(level, main, facing, 0, 1);
    }

    /** Puts up all four posts for decks {@code from} to {@code decks}, on top of what there is for the ones before. */
    void posts(Level level, BlockPos main, Direction facing, int from, int decks) {
        BlockState state = defaultBlockState().setValue(FACING, facing);
        int top = decks * TIERS - 1;
        // (From the top down, so none's ever without what it goes with; and without telling any of them till they're all there.)
        for (int corner = 3; corner >= 0; corner--) {
            for (int tier = top; tier >= Math.max(0, from * TIERS - 1); tier--) {
                level.setBlock(corner(main, facing, corner).above(tier), state.setValue(CORNER, corner).setValue(PART, tier == 0 ? Part.FOOT : tier == top ? Part.TOP : tier == 1 ? Part.PANEL : Part.SHAFT),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
        for (int corner = 0; corner <= 3; corner++) {
            for (int tier = from * TIERS; tier < decks * TIERS; tier++) {
                level.updateNeighborsAt(corner(main, facing, corner).above(tier), this);
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Part part = state.getValue(PART);
        if (direction == Direction.UP && part != Part.TOP || direction == Direction.DOWN && part != Part.FOOT) {
            boolean whole = neighbor.is(this) && neighbor.getValue(CORNER).equals(state.getValue(CORNER)) && neighbor.getValue(FACING) == state.getValue(FACING)
                    && neighbor.getValue(PART) != (direction == Direction.UP ? Part.FOOT : Part.TOP);
            return whole ? state : Blocks.AIR.defaultBlockState();
        }
        if (direction == Direction.DOWN && !floor(level, pos)) {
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
        return state.getValue(PART) != Part.FOOT || floor(level, pos);
    }

    /** Whichever block of it's broken, it's the main post's foot that drops the lift. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos main = main(level, state, pos);
        if (!level.isClientSide && !main.equals(pos) && level.getBlockState(main).is(this)) {
            level.destroyBlock(main, !player.isCreative() && player.hasCorrectToolForDrops(state, level, pos), player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        boolean gone = !state.is(newState.getBlock());
        if (gone && level.getBlockEntity(pos) instanceof StorageLiftBlockEntity lift) {
            lift.letGo();
        }
        super.onRemove(state, level, pos, newState, moved);
        if (gone && state.getValue(PART) == Part.FOOT) {
            // None of the posts is any good without the others.
            BlockPos main = main(level, state, pos);
            Direction facing = state.getValue(FACING);
            for (int corner = 0; corner <= 3; corner++) {
                BlockPos other = corner(main, facing, corner);
                BlockState there = level.getBlockState(other);
                if (corner != state.getValue(CORNER) && there.is(this) && there.getValue(PART) == Part.FOOT && there.getValue(CORNER) == corner && there.getValue(FACING) == facing) {
                    level.destroyBlock(other, corner == 0);
                }
            }
        }
    }

    /** As many lifts as went into it. */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof StorageLiftBlockEntity lift) {
            drops.forEach(drop -> drop.setCount(drop.getCount() * lift.decks()));
        }
        return drops;
    }

    // ---- working it ----

    /** Another lift goes on top. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(asItem())) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        StorageLiftBlockEntity lift = lift(level, state, pos);
        if (lift != null && !level.isClientSide && lift.extend(player)) {
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        StorageLiftBlockEntity lift = lift(level, state, pos);
        if (lift == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            lift.press(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** A signal sends the next deck up, and one comes down when that stops. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
        super.neighborChanged(state, level, pos, neighbor, from, moved);
        if (!level.isClientSide && !neighbor.defaultBlockState().is(this)) {
            StorageLiftBlockEntity lift = lift(level, state, pos);
            if (lift != null) {
                lift.signal(isPowered(level, lift));
            }
        }
    }

    private static boolean isPowered(Level level, StorageLiftBlockEntity lift) {
        for (int corner = 0; corner <= 3; corner++) {
            BlockPos foot = corner(lift.getBlockPos(), lift.along(), corner);
            for (int tier = 0; tier < lift.decks() * TIERS; tier++) {
                if (level.hasNeighborSignal(foot.above(tier))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** How far up its decks are, from 0 with all of them down to 15 with all of them up. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        StorageLiftBlockEntity lift = lift(level, state, pos);
        return lift == null ? 0 : lift.signalStrength();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(CORNER) == 0 && state.getValue(PART) == Part.FOOT ? new StorageLiftBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type != ModBlockEntities.STORAGE_LIFT.get() ? null : level.isClientSide ? (at, pos, now, entity) -> ((StorageLiftBlockEntity) entity).clientTick()
                : (at, pos, now, entity) -> ((StorageLiftBlockEntity) entity).serverTick();
    }
}
