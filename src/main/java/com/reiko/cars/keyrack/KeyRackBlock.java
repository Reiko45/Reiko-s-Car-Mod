package com.reiko.cars.keyrack;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/**
 * A Key Rack: a board on a wall with a dozen hooks for car keys. Right-click a hook with a key to hang it up, and with nothing to take it down;
 * anywhere else on it (or sneaking) shows what the keys are for: where each car is, how it is, and who's got its key if it isn't here.
 */
public final class KeyRackBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<KeyRackBlock> CODEC = simpleCodec(KeyRackBlock::new);
    public static final int ACROSS = 4;
    public static final int DOWN = 3;
    /** Where its hooks are on it, in sixteenths: the first one's column and row, from the top left as you look at it, and how far on the next is. */
    public static final double FIRST_X = 3.2;
    public static final double FIRST_Y = 3.4;
    public static final double NEXT_X = 3.2;
    public static final double NEXT_Y = 4.1;

    private static final VoxelShape NORTH = Block.box(0.5, 1.0, 14.0, 15.5, 15.0, 16.0);
    private static final VoxelShape SOUTH = Block.box(0.5, 1.0, 0.0, 15.5, 15.0, 2.0);
    private static final VoxelShape WEST = Block.box(14.0, 1.0, 0.5, 16.0, 15.0, 15.5);
    private static final VoxelShape EAST = Block.box(0.0, 1.0, 0.5, 2.0, 15.0, 15.5);

    public KeyRackBlock(Properties properties) {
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
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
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
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos wall = pos.relative(facing.getOpposite());
        return level.getBlockState(wall).isFaceSturdy(level, wall, facing);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction.getAxis().isHorizontal()) {
                BlockState state = defaultBlockState().setValue(FACING, direction.getOpposite());
                if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KeyRackBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player && level.getBlockEntity(pos) instanceof KeyRackBlockEntity rack) {
            rack.setOwner(player);
        }
    }

    // ---- hooks ----

    /** The hook that {@code at} is on or just under, or -1. Counted from the top left, along and then down. */
    public static int hook(BlockState state, BlockPos pos, Vec3 at) {
        Direction facing = state.getValue(FACING);
        Direction right = facing.getCounterClockWise(); // (as somebody facing it has it)
        Vec3 off = at.subtract(Vec3.atCenterOf(pos));
        double x = (off.x * right.getStepX() + off.z * right.getStepZ()) * 16.0 + 8.0;
        double y = 8.0 - off.y * 16.0;
        double column = (x - FIRST_X) / NEXT_X;
        double row = (y - FIRST_Y + 0.6) / NEXT_Y; // (a key hangs down from its hook)
        int across = (int) Math.floor(column + 0.5);
        int down = (int) Math.floor(row);
        return across < 0 || across >= ACROSS || down < 0 || down >= DOWN ? -1 : down * ACROSS + across;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.CAR_KEY.get()) || !stack.has(ModDataComponents.CAR_KEY.get()) || !(level.getBlockEntity(pos) instanceof KeyRackBlockEntity rack)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide && rack.allows(player, true)) {
            rack.hang(player, stack, hook(state, pos, hit.getLocation()));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer reader && level.getBlockEntity(pos) instanceof KeyRackBlockEntity rack && rack.allows(player, true)) {
            int hook = hook(state, pos, hit.getLocation());
            if (hook < 0 || player.isSecondaryUseActive() || !player.getMainHandItem().isEmpty() || !rack.take(player, hook)) {
                rack.show(reader);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof KeyRackBlockEntity rack) {
            Containers.dropContents(level, pos, rack.keys());
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** How many keys are on it. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof KeyRackBlockEntity rack ? rack.count() : 0;
    }

    /** Only its owner (or an admin) can break it, so everybody's keys are safe. */
    @EventBusSubscriber(modid = ReikoCars.MODID)
    public static final class Protection {
        private Protection() {
        }

        @SubscribeEvent
        static void onBreak(BlockEvent.BreakEvent event) {
            if (event.getState().getBlock() instanceof KeyRackBlock && event.getLevel().getBlockEntity(event.getPos()) instanceof KeyRackBlockEntity rack && !rack.canManage(event.getPlayer())) {
                event.setCanceled(true);
                event.getPlayer().displayClientMessage(Component.translatable("rack.reikocars.protected", rack.ownerName()), true);
            }
        }
    }
}
