package com.reiko.cars.construction;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * A machine that works the ground in front of it as it drives: the bulldozer and the wheel loader. When its blade (or
 * bucket) goes down it remembers how high the ground is there, and cuts everything ahead down to that height, its
 * grade. Holding the left button takes the grade down as it goes along, for a ramp down.
 */
public abstract class Grader extends Machine {
    /** How near its middle it starts clearing, just in front of its own tracks. */
    private static final double NEAR = 1.4;
    /** Half the width it clears: a little more than its tracks are wide, so it always fits through. */
    private static final double HALF_WIDTH = 2.05;

    /** The height it cuts to: the bottom of the space it clears, exact while it's on a slope. */
    private double grade;
    @Nullable
    private Vec3 last;
    private float budget;

    protected Grader(CarEntity car) {
        super(car);
    }

    /** How far in front of its middle the blade's edge is, in blocks. */
    protected abstract double edge();

    /** How high over its grade it clears. */
    protected abstract int headroom();

    /** Whether it can take this block, of those a machine may. */
    protected abstract boolean takes(BlockState state);

    /** How much it gets through in a tick, in blocks' hardness. */
    protected abstract float power();

    /** How high the arm's held while it works. */
    protected float workingHeight() {
        return 0.0F;
    }

    /** Whether it's down in the dirt: not when the loader's bucket is up. */
    protected boolean down() {
        return working();
    }

    /** The grade, as everyone's told it. */
    protected final int gradeBlock() {
        return Math.round(car.armTarget().y);
    }

    protected final void aimBlade(float height) {
        car.setArmTarget(new Vector3f(0.0F, Mth.floor(grade + 0.5), height));
    }

    @Override
    protected boolean start(ServerPlayer driver) {
        grade = Mth.floor(car.getY() + 0.3);
        last = null;
        budget = 0.0F;
        aimBlade(workingHeight());
        return true;
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        grade = working() ? car.armTarget().y : 0.0;
    }

    /** Digs what's in front down to the grade. Returns how many blocks went. */
    protected final int cut(ServerLevel level, ServerPlayer driver) {
        double moved = 0.0;
        if (last != null) {
            moved = Math.abs(car.position().subtract(last).dot(car.forward()));
            moved = moved > 2.0 ? 0.0 : moved;
        }
        last = car.position();
        if (Math.abs(car.getY() - grade) > 3.0) {
            grade = Mth.floor(car.getY() + 0.3); // it's fallen into a hole, or been moved: it starts again from where it is
        }
        slope(moved);
        float most = power() * (float) CarsConfig.get(CarsConfig.MACHINE_POWER);
        budget = Math.min(budget + most, most * 5.0F);
        int floor = Mth.floor(grade + 0.5);
        int gone = 0;
        for (BlockPos column : columns(NEAR, edge() + 0.5)) {
            boolean tree = false;
            for (int y = floor + headroom() - 1; y >= floor; y--) {
                BlockPos pos = column.atY(y);
                BlockState state = level.getBlockState(pos);
                if (!Earthworks.solid(state) || Earthworks.leaves(level, pos, state) || !takes(state)) {
                    continue;
                }
                float work = Earthworks.work(level, pos, state);
                if (work > budget && budget < most * 4.9F) {
                    return gone; // not strong enough for this one yet: next tick
                }
                if (Earthworks.full(car) && !Earthworks.drops(level, driver, pos, state).isEmpty() && !makeRoom(level, driver)) {
                    return gone;
                }
                if (Earthworks.dig(level, driver, car, pos, state, gone == 0 && car.tickCount % 3 == 0)) {
                    budget -= work;
                    gone++;
                    tree |= state.is(BlockTags.LOGS);
                }
            }
            if (tree) {
                fell(level, driver, column.atY(floor + headroom()));
            }
        }
        if (gone > 0) {
            loadChanged();
        }
        return gone;
    }

    /** Takes the grade up or down as it goes along, for a ramp. */
    private void slope(double moved) {
        boolean lower = held(PRIMARY);
        boolean higher = held(SECONDARY) && climbs();
        if (lower == higher) {
            grade = Mth.floor(grade + 0.5); // straight on from here
        } else {
            grade += (lower ? -1.0 : 1.0) * moved * CarsConfig.get(CarsConfig.MACHINE_SLOPE);
        }
    }

    /** Whether the right button takes it up a ramp. */
    protected boolean climbs() {
        return false;
    }

    /** Its load is full: whether it can let some go to make room. */
    protected boolean makeRoom(ServerLevel level, ServerPlayer driver) {
        tell(driver, Component.translatable("machine.reikocars.bucket_full"));
        return false;
    }

    /** The rest of a tree whose trunk it's knocked over. */
    private void fell(ServerLevel level, ServerPlayer driver, BlockPos up) {
        for (int i = 0; i < 24; i++) {
            BlockPos pos = up.above(i);
            BlockState state = level.getBlockState(pos);
            if (!state.is(BlockTags.LOGS) || !Earthworks.dig(level, driver, car, pos, state, false)) {
                return;
            }
        }
    }

    /** The columns of blocks in front of it, between {@code from} and {@code to} blocks from its middle, nearest first. */
    protected final List<BlockPos> columns(double from, double to) {
        Vec3 forward = car.forward();
        Vec3 left = car.left();
        double range = to + HALF_WIDTH;
        List<BlockPos> columns = new ArrayList<>();
        for (int x = Mth.floor(car.getX() - range); x <= Mth.floor(car.getX() + range); x++) {
            for (int z = Mth.floor(car.getZ() - range); z <= Mth.floor(car.getZ() + range); z++) {
                Vec3 off = new Vec3(x + 0.5 - car.getX(), 0.0, z + 0.5 - car.getZ());
                double ahead = off.dot(forward);
                if (ahead >= from && ahead <= to && Math.abs(off.dot(left)) <= HALF_WIDTH) {
                    columns.add(new BlockPos(x, 0, z));
                }
            }
        }
        columns.sort(Comparator.comparingDouble(column -> (column.getX() + 0.5 - car.getX()) * forward.x + (column.getZ() + 0.5 - car.getZ()) * forward.z));
        return columns;
    }

    /** Whether there's still ground above the grade between it and its blade: it waits for that to go rather than climbing it. */
    @Override
    public boolean blocked() {
        if (!down()) {
            return false;
        }
        int floor = gradeBlock();
        for (BlockPos column : columns(NEAR, edge() - 0.2)) {
            for (int y = floor; y < floor + 3; y++) {
                BlockPos pos = column.atY(y);
                if (Earthworks.ground(car.level(), pos, car.level().getBlockState(pos))) {
                    return true;
                }
            }
        }
        return false;
    }
}
