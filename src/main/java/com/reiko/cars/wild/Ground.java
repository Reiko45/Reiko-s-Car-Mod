package com.reiko.cars.wild;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** How high the ground, or the water, is at a point. */
final class Ground {
    private Ground() {
    }

    /** The top of the highest thing to stand on at (x, z) that's no higher than {@code from} and no lower than {@code to}; NaN if there's none. */
    static double under(Level level, double x, double z, double from, double to) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(from); y >= Mth.floor(to) - 1; y--) {
            at.set(Mth.floor(x), y, Mth.floor(z));
            VoxelShape shape = level.getBlockState(at).getCollisionShape(level, at);
            if (shape.isEmpty()) {
                continue;
            }
            double top = y + shape.max(Direction.Axis.Y, x - at.getX(), z - at.getZ());
            if (top > from) {
                return Double.NaN; // a wall
            }
            if (top >= to) {
                return top;
            }
        }
        return Double.NaN;
    }

    /** The water's surface at (x, z), looking down from {@code from} to {@code to}; NaN if there's none. */
    static double water(Level level, double x, double z, double from, double to) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(from); y >= Mth.floor(to); y--) {
            at.set(Mth.floor(x), y, Mth.floor(z));
            FluidState fluid = level.getFluidState(at);
            if (fluid.is(FluidTags.WATER)) {
                return y + fluid.getHeight(level, at);
            }
        }
        return Double.NaN;
    }
}
