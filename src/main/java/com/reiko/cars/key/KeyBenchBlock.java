package com.reiko.cars.key;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Key Bench: a cutting machine on a chest of little drawers, with a board of blanks behind it. Its lamp's on while somebody's cutting a key at it. */
public final class KeyBenchBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<KeyBenchBlock> CODEC = simpleCodec(KeyBenchBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape TOP = Block.box(0, 0, 0, 16, 14, 16);
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(Direction.NORTH, Shapes.or(TOP, Block.box(0, 14, 13, 16, 30, 16), Block.box(2, 14, 4, 13, 22, 13)),
            Direction.SOUTH, Shapes.or(TOP, Block.box(0, 14, 0, 16, 30, 3), Block.box(3, 14, 3, 14, 22, 12)),
            Direction.WEST, Shapes.or(TOP, Block.box(13, 14, 0, 16, 30, 16), Block.box(4, 14, 3, 13, 22, 14)),
            Direction.EAST, Shapes.or(TOP, Block.box(0, 14, 0, 3, 30, 16), Block.box(3, 14, 2, 12, 22, 13)));

    public KeyBenchBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            KeyMenu.open(serverPlayer, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Lights it, or puts it out. */
    void light(Level level, BlockPos pos, boolean lit) {
        BlockState state = level.getBlockState(pos);
        if (state.is(this) && state.getValue(LIT) != lit) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, lit));
        }
        if (lit) {
            level.scheduleTick(pos, this, Cutting.LONGEST); // (so it doesn't stay lit for good, whatever becomes of whoever's at it)
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        light(level, pos, false);
    }

    /** Sparks and filings off the wheel. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction front = state.getValue(FACING);
        Direction right = front.getCounterClockWise();
        for (int i = 0; i < 2; i++) {
            level.addParticle(random.nextInt(3) > 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.WHITE_ASH, pos.getX() + 0.5 + right.getStepX() * 0.05 + front.getStepX() * 0.12, pos.getY() + 1.12,
                    pos.getZ() + 0.5 + right.getStepZ() * 0.05 + front.getStepZ() * 0.12, front.getStepX() * 0.1 + (random.nextDouble() - 0.5) * 0.12, 0.04 + random.nextDouble() * 0.1,
                    front.getStepZ() * 0.1 + (random.nextDouble() - 0.5) * 0.12);
        }
    }
}
