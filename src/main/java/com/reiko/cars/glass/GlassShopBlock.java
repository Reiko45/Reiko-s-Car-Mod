package com.reiko.cars.glass;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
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

/** A Lamp Bench or a Glass Bench. It's lit while somebody's making something at it. */
public final class GlassShopBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<GlassShopBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(GlassShop::values).fieldOf("shop").forGetter(block -> block.shop), propertiesCodec()
    ).apply(instance, GlassShopBlock::new));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape TOP = Shapes.or(Block.box(0, 12, 0, 16, 14, 16), Block.box(1, 0, 1, 15, 12, 15));
    private static final Map<Direction, VoxelShape> LAMPS = around(12, 16);
    private static final Map<Direction, VoxelShape> GLASS = around(10, 16);

    public final GlassShop shop;

    /** The bench, with what stands along its back, whichever way that is. */
    private static Map<Direction, VoxelShape> around(int from, int high) {
        return Map.of(Direction.NORTH, Shapes.or(TOP, Block.box(0, 14, from, 16, high, 16)), Direction.SOUTH, Shapes.or(TOP, Block.box(0, 14, 0, 16, high, 16 - from)),
                Direction.WEST, Shapes.or(TOP, Block.box(from, 14, 0, 16, high, 16)), Direction.EAST, Shapes.or(TOP, Block.box(0, 14, 0, 16 - from, high, 16)));
    }

    public GlassShopBlock(GlassShop shop, Properties properties) {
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
        return (shop == GlassShop.LAMPS ? LAMPS : GLASS).get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) {
            GlassMenu.open(serverPlayer, pos, shop);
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
            level.scheduleTick(pos, this, Tracing.LONGEST + 300); // (so it doesn't stay lit for good, whatever becomes of whoever's at it)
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
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
        level.addParticle(shop == GlassShop.GLASS ? ParticleTypes.SPLASH : ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 1.02, z, 0.0, 0.05, 0.0);
    }
}
