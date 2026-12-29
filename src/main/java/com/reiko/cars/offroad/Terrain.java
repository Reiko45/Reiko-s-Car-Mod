package com.reiko.cars.offroad;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.weather.RoadWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The ground under a car's wheels: how high it is there, what it is, and how far down it's soft. */
public final class Terrain {
    /** Mud with no bottom to speak of; ordinary mud; what a car settles into but can drive on; and what's only slippery when it's wet. */
    public static final TagKey<Block> DEEP = BlockTags.create(ReikoCars.id("bogs/deep"));
    public static final TagKey<Block> MUD = BlockTags.create(ReikoCars.id("bogs/mud"));
    public static final TagKey<Block> SOFT = BlockTags.create(ReikoCars.id("bogs/soft"));
    public static final TagKey<Block> WHEN_WET = BlockTags.create(ReikoCars.id("bogs/when_wet"));

    /** Dust and ash, lying on whatever it is in layers. */
    public static final TagKey<Block> LOOSE = BlockTags.create(ReikoCars.id("bogs/loose"));

    /** How far down each of those goes, in blocks, for a wheel. */
    static final double DEEP_MUD = 0.5;
    static final double ORDINARY_MUD = 0.25;
    static final double SAND = 0.10;
    static final double DRIFTED = 0.12;
    static final double WET_DIRT = 0.07;
    /** What anything firm holds on with. */
    private static final double FIRM = 3.0;
    private static final double BOARD = 2.0;

    /** One wheel's bit of it: how high it is there (NaN with nothing in reach), and what it's like. */
    public record Spot(double height, BlockState ground, Bog.Wheel wheel) {
    }

    private Terrain() {
    }

    /** Where {@code car}'s wheel {@code wheel} (0 front left, 1 front right, 2 rear left, 3 rear right) is, to its left and ahead of its middle, in blocks. */
    public static double[] foot(CarEntity car, int wheel) {
        if (car instanceof CustomCar custom && custom.frame() != null) {
            float[] hub = custom.layout().hub(wheel);
            return new double[] {-hub[0] / 16.0, -hub[2] / 16.0}; // (layouts have x to the right and z to the back, in pixels)
        }
        double across = car.carType().isBike() ? 0.0 : car.carType().width * 0.4;
        return new double[] {wheel % 2 == 0 ? across : -across, wheel < 2 ? car.length() * 0.32 : -car.rearWheel()};
    }

    /** Where that is in the world. */
    public static Vec3 at(CarEntity car, double[] foot) {
        Vec3 left = car.left();
        Vec3 forward = car.forward();
        return new Vec3(car.getX() + left.x * foot[0] + forward.x * foot[1], car.getY(), car.getZ() + left.z * foot[0] + forward.z * foot[1]);
    }

    /** What's under a wheel at {@code at}, no higher than {@code over} that and no lower than {@code below} it. */
    public static Spot under(Level level, Vec3 at, double over, double below, Tread tread) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x = Mth.floor(at.x);
        int z = Mth.floor(at.z);
        for (int y = Mth.floor(at.y + over); y >= Mth.floor(at.y - below) - 1; y--) {
            BlockState state = level.getBlockState(pos.set(x, y, z));
            VoxelShape shape = state.getCollisionShape(level, pos);
            if (shape.isEmpty()) {
                continue;
            }
            double top = y + shape.max(Direction.Axis.Y, at.x - x, at.z - z);
            if (top > at.y + over || Double.isInfinite(top)) {
                continue;
            }
            if (top < at.y - below) {
                break;
            }
            // (Mud's a little lower than a whole block, and what's lying on it is in the block above all the same.)
            BlockState on = level.getBlockState(pos.set(x, top - y > 0.8 ? y + 1 : Mth.floor(top + 0.01), z));
            return new Spot(top, state, wheel(level, pos, state, on, tread));
        }
        return new Spot(Double.NaN, Blocks.AIR.defaultBlockState(), new Bog.Wheel(0.0, 0.0, false));
    }

    /** How many layers of it there are. (Other mods' blocks don't all go by the game's own way of counting them.) */
    private static int layers(BlockState state) {
        for (Property<?> each : state.getProperties()) {
            if (each instanceof IntegerProperty count && each.getName().equals("layers")) {
                return state.getValue(count);
            }
        }
        return 1;
    }

    /** What {@code ground} is to a wheel on it, with {@code on} lying on top of it, at {@code pos}. */
    static Bog.Wheel wheel(Level level, BlockPos pos, BlockState ground, BlockState on, Tread tread) {
        if (on.is(ModBlocks.TRACTION_BOARD.get())) {
            return new Bog.Wheel(0.0, BOARD, true);
        }
        double how = CarsConfig.get(CarsConfig.MUD_DEPTH);
        if (how <= 0.0) {
            return Bog.Wheel.FIRM;
        }
        double depth;
        double bite;
        if (ground.is(DEEP)) {
            depth = DEEP_MUD;
            bite = tread.mud();
        } else if (ground.is(MUD)) {
            depth = ORDINARY_MUD;
            bite = tread.mud();
        } else if (on.is(RoadWeather.SNOW_COVER) || ground.is(BlockTags.SNOW)) {
            depth = on.is(RoadWeather.SNOW_COVER) ? Math.min(DRIFTED, 0.03 * layers(on)) : DRIFTED;
            bite = tread.snow();
        } else if (on.is(LOOSE)) {
            depth = Math.min(SAND, 0.02 * layers(on));
            bite = tread.sand();
        } else if (ground.is(SOFT)) {
            depth = SAND * (ground.is(Blocks.SOUL_SAND) || ground.is(Blocks.SOUL_SOIL) ? 1.6 : 1.0);
            bite = tread.sand();
        } else if (ground.is(WHEN_WET) && com.reiko.cars.weather.RoadWeather.rainingAt(level, pos)) {
            depth = WET_DIRT;
            bite = tread.mud() + 0.15;
        } else {
            return new Bog.Wheel(0.0, FIRM, true);
        }
        return new Bog.Wheel(depth * Math.min(how, depth >= DEEP_MUD ? 1.0 : 2.0), bite, true);
    }
}
