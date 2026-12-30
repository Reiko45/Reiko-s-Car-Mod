package com.reiko.cars.assist;

import com.reiko.cars.garage.GarageDoorBlock;
import com.reiko.cars.road.Asphalt;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The ground, as a car that's driving itself sees it: how high it is, whether there's room to be on it, and how good it'd be to drive on.
 * What it's found out it keeps, so one of these is only good for as long as things stay where they are: a second or two.
 */
public final class Ground {
    /** What it's like to drive on, a block of it against a block of road; and something nobody'd thank it for driving over. */
    private static final float ROAD = 1.0F;
    private static final float FIRM = 1.25F;
    private static final float SOFT = 1.7F;
    private static final float GARDEN = 9.0F;

    private final Level level;
    /** How high a step it gets up, how far down it'd go, and how much room it needs over its floor. */
    private final double up;
    private final double down;
    private final double tall;
    /** Which closed garage doors would open for it. */
    private final Predicate<BlockPos> opens;
    private final Long2FloatOpenHashMap floors = new Long2FloatOpenHashMap();
    private final Long2FloatOpenHashMap walls = new Long2FloatOpenHashMap();
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

    public Ground(Level level, double up, double tall, Predicate<BlockPos> opens) {
        this.level = level;
        this.up = up + 0.02;
        this.down = Math.max(1.0, up) + 0.05;
        this.tall = tall;
        this.opens = opens;
        floors.defaultReturnValue(Float.NaN);
        walls.defaultReturnValue(Float.NaN);
    }

    public Level level() {
        return level;
    }

    private static long key(int x, int z) {
        return (long) x << 32 | z & 0xFFFFFFFFL;
    }

    /** How high the ground is in the column at {@code x}, {@code z}, coming to it from height {@code from}; or NaN if it can't go there. */
    public float floor(int x, int z, float from) {
        long key = key(x, z);
        float known = floors.get(key);
        if (!Float.isNaN(known) && known <= from + up && known >= from - down) {
            return known;
        }
        float wall = walls.get(key);
        if (!Float.isNaN(wall) && Math.abs(wall - from) < 0.3F) {
            return Float.NaN;
        }
        float found = look(x, z, from);
        if (Float.isNaN(found)) {
            walls.put(key, from);
        } else {
            floors.put(key, found);
        }
        return found;
    }

    public float floor(double x, double z, float from) {
        return floor(Mth.floor(x), Mth.floor(z), from);
    }

    private float look(int x, int z, float from) {
        if (!level.hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) {
            return Float.NaN;
        }
        int lowest = Mth.floor(from - down) - 1;
        float top = Float.NaN;
        for (int y = Mth.floor(from + up); y >= lowest; y--) {
            BlockState state = level.getBlockState(at.set(x, y, z));
            if (!state.getFluidState().isEmpty()) {
                return Float.NaN; // water, or worse
            }
            VoxelShape shape = shape(state);
            if (shape.isEmpty()) {
                if (state.is(BlockTags.FIRE) || state.is(Blocks.POWDER_SNOW)) {
                    return Float.NaN;
                }
                continue;
            }
            top = y + (float) shape.max(net.minecraft.core.Direction.Axis.Y);
            break;
        }
        if (Float.isNaN(top) || top > from + up || top < from - down) {
            return Float.NaN;
        }
        for (int y = Mth.floor(top + 0.01F); y < top + tall; y++) {
            BlockState state = level.getBlockState(at.set(x, y, z));
            VoxelShape shape = shape(state);
            if (!shape.isEmpty() && y + shape.max(net.minecraft.core.Direction.Axis.Y) > top + 0.01 && y + shape.min(net.minecraft.core.Direction.Axis.Y) < top + tall) {
                return Float.NaN;
            }
        }
        return top;
    }

    private VoxelShape shape(BlockState state) {
        if (state.isAir()) {
            return net.minecraft.world.phys.shapes.Shapes.empty();
        }
        if (state.getBlock() instanceof GarageDoorBlock && opens.test(at)) {
            return net.minecraft.world.phys.shapes.Shapes.empty();
        }
        return state.getCollisionShape(level, at);
    }

    /** How much a block of what's at height {@code floor} there is to drive on, against a block of road. */
    public float cost(int x, int z, float floor) {
        BlockState under = level.getBlockState(at.set(x, Mth.floor(floor - 0.01F), z));
        if (under.is(Asphalt.ROAD)) {
            return ROAD;
        }
        if (under.getBlock() instanceof FarmBlock || level.getBlockState(at.move(0, 1, 0)).getBlock() instanceof CropBlock) {
            return GARDEN;
        }
        return under.is(BlockTags.DIRT) || under.is(BlockTags.SAND) || under.is(BlockTags.SNOW) ? SOFT : FIRM;
    }
}
