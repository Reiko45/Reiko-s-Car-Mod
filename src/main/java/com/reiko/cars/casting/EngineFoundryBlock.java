package com.reiko.cars.casting;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

/** An Engine Foundry: a furnace with a ladle hung over a box of sand, and a boring bar beside it. It's lit while somebody's casting something. */
public final class EngineFoundryBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<EngineFoundryBlock> CODEC = simpleCodec(EngineFoundryBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape LOW = Block.box(0, 0, 0, 16, 9, 16);
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(Direction.NORTH, Shapes.or(LOW, Block.box(0, 9, 8, 16, 26, 16)), Direction.SOUTH, Shapes.or(LOW, Block.box(0, 9, 0, 16, 26, 8)),
            Direction.WEST, Shapes.or(LOW, Block.box(8, 9, 0, 16, 26, 16)), Direction.EAST, Shapes.or(LOW, Block.box(0, 9, 0, 8, 26, 16)));

    public EngineFoundryBlock(Properties properties) {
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
            CastingMenu.open(serverPlayer, pos);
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
            level.scheduleTick(pos, this, BlockWork.LONGEST + 300); // (so it doesn't stay lit for good, whatever becomes of whoever's at it)
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        light(level, pos, false);
    }

    /** Smoke out of the chimney, and sparks off the ladle. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction front = state.getValue(FACING);
        Direction left = front.getClockWise(); // (whoever's looking at it, that is)
        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + left.getStepX() * 0.28 - front.getStepX() * 0.26, pos.getY() + 1.7, z + left.getStepZ() * 0.28 - front.getStepZ() * 0.26,
                0.0, 0.03 + random.nextDouble() * 0.02, 0.0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.LAVA, x + front.getStepX() * 0.2, pos.getY() + 0.95, z + front.getStepZ() * 0.2, 0.0, 0.0, 0.0);
        }
        if (random.nextInt(12) == 0) {
            level.playLocalSound(x, pos.getY() + 0.5, z, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8F, 0.8F, false);
        }
    }
}
