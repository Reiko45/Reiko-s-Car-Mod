package com.reiko.cars.construction;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The bulldozer. With its blade down it levels the ground as it drives: what's above its grade is cut away and pushed
 * along, and dips are filled in with it. The left button takes it down a ramp and the right one up. With the blade
 * full, the rest rolls off its ends in a ridge each side; raising the blade leaves what's in front in a heap.
 */
public final class Bulldozer extends Grader {
    private static final float[] PACE = {1.0F, 1.0F, 0.07F, 0.1F};

    Bulldozer(CarEntity car) {
        super(car);
    }

    @Override
    protected Vector3f stowed() {
        return new Vector3f(0.0F, 0.0F, 0.8F);
    }

    @Override
    protected float[] pace() {
        return PACE;
    }

    @Override
    protected float curlTarget() {
        return 0.0F;
    }

    @Override
    protected double edge() {
        return 3.1;
    }

    @Override
    protected int headroom() {
        return 4;
    }

    @Override
    protected boolean takes(BlockState state) {
        return true;
    }

    @Override
    protected float power() {
        return 2.4F;
    }

    @Override
    protected boolean climbs() {
        return true;
    }

    @Override
    public double limit(double top) {
        return working() ? Math.min(top, CarsConfig.get(CarsConfig.BULLDOZER_SPEED) / 20.0) : top;
    }

    @Override
    protected void work(ServerLevel level, ServerPlayer driver) {
        if (!working()) {
            if (!car.bed().isEmpty()) {
                leaveHeap(level, driver, 16);
            }
            return;
        }
        int gone = cut(level, driver);
        gone += fillDips(level, driver);
        aimBlade(held(PRIMARY) ? -0.2F : held(SECONDARY) ? 0.3F : workingHeight());
        flag(DIGGING, gone > 0);
        if (gone > 0) {
            com.reiko.cars.advancement.CarAdvancements.award(driver, "dig");
        }
    }

    /** Fills the holes it's about to drive over from what it's pushing, if they aren't too deep and it has enough. */
    private int fillDips(ServerLevel level, ServerPlayer driver) {
        int floor = gradeBlock();
        int deepest = CarsConfig.get(CarsConfig.BULLDOZER_FILL_DEPTH);
        int filled = 0;
        for (BlockPos column : columns(0.6, edge())) {
            int depth = 0;
            while (depth <= deepest && !Earthworks.ground(level, column.atY(floor - 1 - depth), level.getBlockState(column.atY(floor - 1 - depth)))) {
                depth++;
            }
            if (depth == 0 || depth > deepest) {
                continue; // level already, or a cliff
            }
            for (int y = floor - depth; y < floor; y++) {
                ItemStack earth = Earthworks.unload(car, Earthworks::fill);
                if (earth.isEmpty()) {
                    return filled;
                }
                if (!Earthworks.place(level, driver, column.atY(y), earth)) {
                    car.bed().addItem(earth);
                    break;
                }
                filled++;
                loadChanged();
            }
        }
        return filled;
    }

    /** Off the ends of the blade, a ridge each side. */
    @Override
    protected boolean makeRoom(ServerLevel level, ServerPlayer driver) {
        for (int i = 0; i < 6; i++) {
            ItemStack one = Earthworks.unload(car, stack -> true);
            if (one.isEmpty()) {
                return true;
            }
            double side = (car.tickCount + i) % 2 == 0 ? 3.6 : -3.6;
            Vec3 at = car.position().add(car.left().scale(side)).add(car.forward().scale(1.0));
            BlockPos middle = BlockPos.containing(at.x, gradeBlock(), at.z);
            if (!heap(level, driver, middle, 1, one)) {
                Block.popResource(level, middle, one);
            }
        }
        return true;
    }

    /** The blade's up: what it was pushing stays in a heap in front. */
    private void leaveHeap(ServerLevel level, ServerPlayer driver, int blocks) {
        Vec3 at = car.position().add(car.forward().scale(edge() + 2.0));
        BlockPos middle = BlockPos.containing(at.x, car.getY(), at.z);
        for (int i = 0; i < blocks; i++) {
            ItemStack one = Earthworks.unload(car, stack -> true);
            if (one.isEmpty()) {
                break;
            }
            if (!heap(level, driver, middle, 5, one)) {
                Block.popResource(level, middle.above(), one);
            }
        }
        loadChanged();
    }

    @Override
    protected boolean stop(ServerPlayer driver) {
        if (!car.bed().isEmpty()) {
            tell(driver, Component.translatable("machine.reikocars.left_heap"));
        }
        return true;
    }
}
