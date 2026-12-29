package com.reiko.cars.farm;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.config.CarsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.lighting.LightEngine;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

/** Grass that's been mown: short and even, and rolled one way or the other by a mower that stripes. In a while it's grown again, and is grass like any other. */
public final class MownGrassBlock extends Block {
    public static final MapCodec<MownGrassBlock> CODEC = simpleCodec(MownGrassBlock::new);
    public static final EnumProperty<Stripe> STRIPE = EnumProperty.create("stripe", Stripe.class);

    /** The way it lies: light where it was mown away from whoever's looking north, dark where it was mown towards them. */
    public enum Stripe implements StringRepresentable {
        NONE("none"),
        LIGHT("light"),
        DARK("dark");

        private final String name;

        Stripe(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        /** How grass rolled by something going {@code way} lies. */
        public static Stripe rolled(Direction way) {
            return way == Direction.NORTH || way == Direction.WEST ? LIGHT : DARK;
        }
    }

    public MownGrassBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STRIPE, Stripe.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STRIPE);
    }

    private static boolean getsLight(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos over = pos.above();
        BlockState above = level.getBlockState(over);
        return LightEngine.getLightBlockInto(level, state, pos, above, over, Direction.UP, above.getLightBlock(level, over)) < level.getMaxLightLevel();
    }

    /** It grows; or, with something built on it, dies, as grass does. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!getsLight(state, level, pos)) {
            level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
        } else if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextDouble() < 1.0 / Math.max(1.0, CarsConfig.get(CarsConfig.GRASS_REGROWS))) {
            level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState());
        }
    }

    /** A hoe and a shovel do to it what they do to grass. */
    @Override
    @Nullable
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        boolean clear = context.getLevel().getBlockState(context.getClickedPos().above()).isAir();
        return ability == ItemAbilities.HOE_TILL && clear ? Blocks.FARMLAND.defaultBlockState()
                : ability == ItemAbilities.SHOVEL_FLATTEN && clear ? Blocks.DIRT_PATH.defaultBlockState() : super.getToolModifiedState(state, context, ability, simulate);
    }
}
