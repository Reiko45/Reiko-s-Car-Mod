package com.reiko.cars.farm;

import com.mojang.serialization.MapCodec;
import com.reiko.cars.config.CarsConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A round bale: four square ones' worth, rolled up. Put one out in a pasture and the animals that eat such things help themselves, so
 * long as it isn't straw, and raise a family on it: each bite feeds two, till there's none of it left or there's a crowd.
 */
public final class RoundBaleBlock extends Block {
    public static final MapCodec<RoundBaleBlock> CODEC = simpleCodec(RoundBaleBlock::new);
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /** How many times it's been fed on. */
    public static final int BITES = 4;
    public static final IntegerProperty EATEN = IntegerProperty.create("eaten", 0, BITES - 1);
    /** How far off it's smelled, in blocks, and how many animals within that are enough. */
    private static final double REACH = 7.0;
    private static final int CROWD = 14;

    private final boolean food;

    /** {@code food}: something would want to eat it. */
    public RoundBaleBlock(Properties properties, boolean food) {
        super(properties);
        this.food = food;
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(EATEN, 0));
    }

    private RoundBaleBlock(Properties properties) {
        this(properties, true);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, EATEN);
    }

    /** (It rolls the way whoever puts it down is looking.) */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getClockWise().getAxis());
    }

    @Override
    protected BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        boolean quarter = rotation == net.minecraft.world.level.block.Rotation.CLOCKWISE_90 || rotation == net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90;
        return quarter ? state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : state;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(0.0, 0.0, 0.0, 16.0, 16.0 - 1.5 * state.getValue(EATEN), 16.0);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        entity.causeFallDamage(distance, 0.2F, level.damageSources().fall());
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return food;
    }

    /** Whether {@code animal} would eat hay: what eats wheat does, and horses. */
    public static boolean eats(Animal animal) {
        return animal.isFood(new ItemStack(Items.WHEAT)) || animal.isFood(new ItemStack(Items.HAY_BLOCK));
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (food && CarsConfig.get(CarsConfig.BALES_FEED)) {
            feed(level, pos, state);
        }
    }

    /** Two animals that are ready for it come and eat, if there are two and it isn't crowded. True if they did. */
    public static boolean feed(ServerLevel level, BlockPos pos, BlockState state) {
        List<Animal> near = level.getEntitiesOfClass(Animal.class, new AABB(pos).inflate(REACH, 3.0, REACH), animal -> animal.isAlive() && eats(animal));
        if (near.size() >= CROWD) {
            return false;
        }
        for (Animal one : near) {
            if (one.getAge() != 0 || !one.canFallInLove()) {
                continue;
            }
            for (Animal other : near) {
                if (other != one && other.getClass() == one.getClass() && other.getAge() == 0 && other.canFallInLove()) {
                    for (Animal eater : List.of(one, other)) {
                        eater.setInLove(null);
                        eater.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.0);
                    }
                    level.playSound(null, pos, SoundEvents.HORSE_EAT, SoundSource.NEUTRAL, 0.8F, 0.9F);
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 20, 0.4, 0.3, 0.4, 0.05);
                    int eaten = state.getValue(EATEN) + 1;
                    if (eaten >= BITES) {
                        level.removeBlock(pos, false);
                    } else {
                        level.setBlock(pos, state.setValue(EATEN, eaten), Block.UPDATE_ALL);
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
