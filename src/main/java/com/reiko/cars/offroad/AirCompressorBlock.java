package com.reiko.cars.offroad;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An air compressor on its tank: switched on, it pumps the tires of whatever's parked by it up to what they ought to have in them, and stops. */
public final class AirCompressorBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<AirCompressorBlock> CODEC = simpleCodec(AirCompressorBlock::new);
    public static final BooleanProperty RUNNING = BooleanProperty.create("running");
    /** How far its hose reaches, in blocks; how often it gives another burst, in ticks; and how much air's in one. */
    private static final double REACH = 5.0;
    private static final int EVERY = 4;
    private static final float BURST = 0.05F;
    private static final VoxelShape ALONG_X = Block.box(0.0, 0.0, 3.0, 16.0, 14.0, 13.0);
    private static final VoxelShape ALONG_Z = Block.box(3.0, 0.0, 0.0, 13.0, 14.0, 16.0);

    public AirCompressorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(RUNNING, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, RUNNING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? ALONG_X : ALONG_Z;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** What's near enough, and wants air. */
    private static List<CarEntity> wanting(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(CarEntity.class, new AABB(pos).inflate(REACH), car -> TirePressure.has(car) && Math.abs(car.tirePressure() - TirePressure.RIGHT) > 0.001F
                && car.getBoundingBox().distanceToSqr(pos.getCenter()) < REACH * REACH);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (state.getValue(RUNNING)) {
            level.setBlock(pos, state.setValue(RUNNING, false), UPDATE_ALL);
        } else if (wanting(level, pos).isEmpty()) {
            player.displayClientMessage(Component.translatable("offroad.reikocars.compressor_nothing"), true);
        } else {
            level.setBlock(pos, state.setValue(RUNNING, true), UPDATE_ALL);
            level.scheduleTick(pos, this, EVERY);
            player.displayClientMessage(Component.translatable("offroad.reikocars.compressor_on"), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(RUNNING)) {
            return;
        }
        List<CarEntity> cars = wanting(level, pos);
        for (CarEntity car : cars) {
            float wants = TirePressure.RIGHT - car.tirePressure();
            car.setTirePressure(Math.abs(wants) <= BURST ? TirePressure.RIGHT : car.tirePressure() + Math.copySign(BURST, wants));
        }
        if (cars.isEmpty()) {
            level.setBlock(pos, state.setValue(RUNNING, false), UPDATE_ALL);
            level.playSound(null, pos, ModSounds.AIR_OUT.get(), SoundSource.BLOCKS, 0.6F, 1.3F);
        } else {
            level.playSound(null, pos, ModSounds.PUMP_UP.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
            level.scheduleTick(pos, this, EVERY);
        }
    }
}
