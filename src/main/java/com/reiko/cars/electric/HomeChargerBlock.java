package com.reiko.cars.electric;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A home charger, on a wall: a plain one, or a big one that's four times as quick. A click takes the plug off its hook or puts it back, or
 * pulls it out of the car it's in; with shift held, it opens the settings.
 */
public final class HomeChargerBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<HomeChargerBlock> CODEC = RecordCodecBuilder.mapCodec(fields -> fields.group(
            com.mojang.serialization.Codec.BOOL.fieldOf("fast").forGetter(HomeChargerBlock::isFast), propertiesCodec()).apply(fields, HomeChargerBlock::new));
    /** Its plug's in somebody's hand, or in a car. */
    public static final BooleanProperty OUT = BooleanProperty.create("out");
    private static final VoxelShape NORTH = Block.box(2.0, 0.0, 3.0, 14.0, 16.0, 16.0);
    private static final VoxelShape SOUTH = Block.box(2.0, 0.0, 0.0, 14.0, 16.0, 13.0);
    private static final VoxelShape WEST = Block.box(3.0, 0.0, 2.0, 16.0, 16.0, 14.0);
    private static final VoxelShape EAST = Block.box(0.0, 0.0, 2.0, 13.0, 16.0, 14.0);

    private final boolean fast;

    public HomeChargerBlock(boolean fast, Properties properties) {
        super(properties);
        this.fast = fast;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OUT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    public boolean isFast() {
        return fast;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OUT);
    }

    // ---- on its wall ----

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        for (Direction way : clicked.getAxis().isHorizontal() ? new Direction[] {clicked} : new Direction[] {context.getHorizontalDirection().getOpposite()}) {
            BlockState state = defaultBlockState().setValue(FACING, way);
            if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                return state;
            }
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos wall = pos.relative(facing.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player && level.getBlockEntity(pos) instanceof HomeChargerBlockEntity charger) {
            charger.setOwner(player);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moved) {
        if (!now.is(this) && level.getBlockEntity(pos) instanceof HomeChargerBlockEntity charger) {
            charger.letGo();
        }
        super.onRemove(state, level, pos, now, moved);
    }

    // ---- using it ----

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer user && level.getBlockEntity(pos) instanceof HomeChargerBlockEntity charger) {
            if (user.isSecondaryUseActive()) {
                HomeChargerMenu.open(user, charger);
            } else {
                charger.usePlug(user);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** How full the car on the end of it is, for a comparator: 15 when it's done. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof HomeChargerBlockEntity charger ? charger.signal() : 0;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HomeChargerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ModBlockEntities.HOME_CHARGER.get() ? null : (tickLevel, pos, tickState, blockEntity) -> ((HomeChargerBlockEntity) blockEntity).serverTick();
    }
}
