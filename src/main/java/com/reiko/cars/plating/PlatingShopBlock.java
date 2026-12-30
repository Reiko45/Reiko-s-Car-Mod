package com.reiko.cars.plating;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.wheels.Forming;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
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

/** A Buffing Wheel, a Plating Tank or an Engraver's Bench. It's lit while somebody's working at it. */
public final class PlatingShopBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<PlatingShopBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(PlatingShop::values).fieldOf("shop").forGetter(block -> block.shop), propertiesCodec()
    ).apply(instance, PlatingShopBlock::new));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape WHEEL = Shapes.or(Block.box(3, 0, 3, 13, 11, 13), Block.box(1, 7, 4, 15, 16, 12));
    private static final VoxelShape TANK = Block.box(0, 0, 0, 16, 14, 16);
    private static final VoxelShape BENCH = Shapes.or(Block.box(0, 0, 0, 16, 12, 16), Block.box(4, 12, 4, 12, 16, 12));

    public final PlatingShop shop;

    public PlatingShopBlock(PlatingShop shop, Properties properties) {
        super(properties);
        this.shop = shop;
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
        return switch (shop) {
            case WHEEL -> WHEEL;
            case TANK -> TANK;
            case BENCH -> BENCH;
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            PlatingMenu.open(serverPlayer, pos, shop);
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
            level.scheduleTick(pos, this, Forming.LONGEST + 200); // (so it doesn't stay lit for good, whatever becomes of whoever's at it)
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        light(level, pos, false);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        switch (shop) {
            case WHEEL -> level.addParticle(ParticleTypes.WHITE_ASH, x, pos.getY() + 0.8, z, 0.0, 0.0, 0.0);
            case TANK -> {
                level.addParticle(ParticleTypes.BUBBLE_POP, x, pos.getY() + 0.88, z, 0.0, 0.02, 0.0);
                if (random.nextInt(3) == 0) {
                    level.addParticle(ParticleTypes.WHITE_SMOKE, x, pos.getY() + 0.9, z, 0.0, 0.02, 0.0);
                }
            }
            case BENCH -> level.addParticle(ParticleTypes.WAX_OFF, x, pos.getY() + 0.95, z, 0.0, 0.0, 0.0);
        }
    }
}
