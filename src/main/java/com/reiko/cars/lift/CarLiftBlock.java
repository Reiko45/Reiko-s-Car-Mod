package com.reiko.cars.lift;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.registry.ModBlockEntities;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A Car Lift: two posts three blocks tall, with three blocks between them for a car to be driven in. Right-click either post, or give it
 * a redstone signal, and it raises the car high enough to walk under; again to stop it on the way, and again to let it down.
 *
 * <p>It's put down and broken all together. The post that's put down, the main one, has the {@link CarLiftBlockEntity} at its foot,
 * and its {@link #FACING} is the way to the other.
 */
public final class CarLiftBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<CarLiftBlock> CODEC = simpleCodec(CarLiftBlock::new);
    /** The post it's worked from, rather than the far one. */
    public static final BooleanProperty MAIN = BooleanProperty.create("main");
    /** How far up its post it is: 0 at the foot. */
    public static final IntegerProperty TIER = IntegerProperty.create("tier", 0, 2);
    /** How many blocks it is from one post to the other. */
    public static final int SPAN = 4;

    private static final Map<Direction, VoxelShape> FOOT = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> POST = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape post = switch (facing) {
                case SOUTH -> Block.box(3, 0, 1, 13, 16, 8);
                case EAST -> Block.box(1, 0, 3, 8, 16, 13);
                case WEST -> Block.box(8, 0, 3, 15, 16, 13);
                default -> Block.box(3, 0, 8, 13, 16, 15);
            };
            VoxelShape foot = switch (facing) {
                case SOUTH -> Block.box(1, 0, 0.5, 15, 0.7, 10.6);
                case EAST -> Block.box(0.5, 0, 1, 10.6, 0.7, 15);
                case WEST -> Block.box(5.4, 0, 1, 15.5, 0.7, 15);
                default -> Block.box(1, 0, 5.4, 15, 0.7, 15.5);
            };
            POST.put(facing, post);
            FOOT.put(facing, Shapes.or(post, foot).optimize());
        }
    }

    public CarLiftBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MAIN, true).setValue(TIER, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MAIN, TIER);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(TIER) == 0 ? FOOT : POST).get(state.getValue(FACING));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** The foot of the main post, from any block of either. */
    public static BlockPos main(BlockState state, BlockPos pos) {
        BlockPos foot = pos.below(state.getValue(TIER));
        return state.getValue(MAIN) ? foot : foot.relative(state.getValue(FACING), SPAN);
    }

    // ---- putting it up and taking it down, all of it at once ----

    /** The other post goes up to the right of where it's put, as whoever puts it there sees it; or to the left, if there's only room there. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction ahead = context.getHorizontalDirection();
        for (Direction facing : new Direction[] {ahead.getClockWise(), ahead.getCounterClockWise()}) {
            if (fits(context, context.getClickedPos()) && fits(context, context.getClickedPos().relative(facing, SPAN))) {
                return defaultBlockState().setValue(FACING, facing);
            }
        }
        if (context.getPlayer() != null && context.getLevel().isClientSide) {
            context.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable("lift.reikocars.no_room"), true);
        }
        return null;
    }

    private static boolean fits(BlockPlaceContext context, BlockPos foot) {
        Level level = context.getLevel();
        if (!floor(level, foot) || !level.getWorldBorder().isWithinBounds(foot)) {
            return false;
        }
        for (int tier = 0; tier <= 2; tier++) {
            BlockPos at = foot.above(tier);
            if (level.isOutsideBuildHeight(at) || !level.getBlockState(at).canBeReplaced(context)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        putUp(level, pos, state.getValue(FACING));
    }

    /** Puts up a whole lift, its main post at {@code foot} and the other {@link #SPAN} blocks {@code facing} from it. */
    public void putUp(Level level, BlockPos foot, Direction facing) {
        BlockState state = defaultBlockState().setValue(FACING, facing);
        BlockState far = state.setValue(MAIN, false).setValue(FACING, facing.getOpposite());
        BlockPos other = foot.relative(facing, SPAN);
        // (From the top down, so none's ever without the one it goes with; and without telling any of them till they're all there.)
        for (int tier = 2; tier >= 0; tier--) {
            level.setBlock(foot.above(tier), state.setValue(TIER, tier), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.setBlock(other.above(tier), far.setValue(TIER, tier), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        for (int tier = 0; tier <= 2; tier++) {
            level.updateNeighborsAt(foot.above(tier), this);
            level.updateNeighborsAt(other.above(tier), this);
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        int tier = state.getValue(TIER);
        if (direction == Direction.UP && tier < 2 || direction == Direction.DOWN && tier > 0) {
            boolean whole = neighbor.is(this) && neighbor.getValue(MAIN) == state.getValue(MAIN) && neighbor.getValue(FACING) == state.getValue(FACING)
                    && neighbor.getValue(TIER) == tier + direction.getStepY();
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
        return state.getValue(TIER) > 0 || floor(level, pos);
    }

    /** Whichever block of it's broken, it's the main post's foot that drops the lift. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos main = main(state, pos);
        if (!level.isClientSide && !main.equals(pos) && level.getBlockState(main).is(this)) {
            level.destroyBlock(main, !player.isCreative() && player.hasCorrectToolForDrops(state, level, pos), player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        boolean gone = !state.is(newState.getBlock());
        if (gone && level.getBlockEntity(pos) instanceof CarLiftBlockEntity lift) {
            lift.letGo();
        }
        super.onRemove(state, level, pos, newState, moved);
        if (gone && state.getValue(TIER) == 0) {
            // One post's no good without the other.
            BlockPos other = pos.relative(state.getValue(FACING), SPAN);
            BlockState there = level.getBlockState(other);
            if (there.is(this) && there.getValue(TIER) == 0 && there.getValue(MAIN) != state.getValue(MAIN) && there.getValue(FACING) == state.getValue(FACING).getOpposite()) {
                level.destroyBlock(other, there.getValue(MAIN));
            }
        }
    }

    // ---- working it ----

    @Nullable
    private static CarLiftBlockEntity lift(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(main(state, pos)) instanceof CarLiftBlockEntity lift ? lift : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        CarLiftBlockEntity lift = lift(state, level, pos);
        if (lift == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            lift.press(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** A signal sends it up, and it comes down when that stops. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
        super.neighborChanged(state, level, pos, neighbor, from, moved);
        if (!level.isClientSide && !neighbor.defaultBlockState().is(this)) {
            CarLiftBlockEntity lift = lift(state, level, pos);
            if (lift != null) {
                lift.signal(isPowered(level, lift.getBlockPos(), state.getValue(MAIN) ? state.getValue(FACING) : state.getValue(FACING).getOpposite()));
            }
        }
    }

    /** Whether any of the lift whose main post's foot is at {@code main} has a signal. */
    private static boolean isPowered(Level level, BlockPos main, Direction facing) {
        for (int tier = 0; tier <= 2; tier++) {
            if (level.hasNeighborSignal(main.above(tier)) || level.hasNeighborSignal(main.relative(facing, SPAN).above(tier))) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** How high the car on it is: 0 with none, or one that's down, to 15 all the way up. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        CarLiftBlockEntity lift = lift(state, level, pos);
        return lift == null ? 0 : (int) Math.ceil(15.0 * lift.height() / CarLiftBlockEntity.RISE);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(MAIN) && state.getValue(TIER) == 0 ? new CarLiftBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return type != ModBlockEntities.CAR_LIFT.get() ? null : level.isClientSide ? (at, pos, now, entity) -> ((CarLiftBlockEntity) entity).clientTick()
                : (at, pos, now, entity) -> ((CarLiftBlockEntity) entity).serverTick();
    }
}
