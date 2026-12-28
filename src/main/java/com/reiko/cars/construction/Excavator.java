package com.reiko.cars.construction;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * The excavator. Its cab turns to face where the driver looks and its bucket goes there; the left button digs, a bucket's
 * bite at a time, and the right one tips the bucket out: into a truck, a chest, or a heap.
 */
public final class Excavator extends Machine {
    /** A bite, from the bucket opening to its load clear of the ground, in ticks, and when in it the ground gives. */
    public static final int BITE = 22;
    public static final int BITES_AT = 12;
    private static final float[] PACE = {5.0F, 0.32F, 0.32F, 0.16F};

    private int bite;
    private int biteO;
    @Nullable
    private Aim aim;

    Excavator(CarEntity car) {
        super(car);
    }

    @Override
    protected Vector3f stowed() {
        return new Vector3f(0.0F, 4.1F, 0.9F);
    }

    @Override
    protected float[] pace() {
        return PACE;
    }

    @Override
    protected float curlTarget() {
        if (bite > 0) {
            return bite < 8 ? 0.0F : 1.0F;
        }
        return flag(TIPPING) ? -1.0F : 1.0F;
    }

    @Override
    public double limit(double top) {
        return working() ? Math.min(top, 0.1) : top;
    }

    @Override
    public float cabSwing() {
        return swing;
    }

    @Override
    public double drawnWithin() {
        return 10.0;
    }

    @Override
    protected void moved() {
        biteO = bite;
        if (bite > 0 || flag(DIGGING) && settled(0.4)) {
            bite = bite >= BITE ? 0 : bite + 1;
            if (bite == 0) {
                biteO = 0;
            }
        }
        if (bite == BITES_AT && car.level() instanceof ServerLevel level && car.getControllingPassenger() instanceof ServerPlayer driver) {
            bite(level, driver);
        }
    }

    @Override
    protected void work(ServerLevel level, ServerPlayer driver) {
        if (!working()) {
            return;
        }
        aim = aim(driver, 14.0);
        boolean full = Earthworks.full(car);
        boolean dig = held(PRIMARY) && !held(SECONDARY) && aim.block() != null;
        boolean tip = held(SECONDARY) && !car.bed().isEmpty();
        Vector3f there = armTo(aim.at());
        boolean reaches = within(there, aim.at());
        if (held(PRIMARY) && full) {
            tell(driver, Component.translatable("machine.reikocars.bucket_full"));
            dig = false;
        } else if (dig && !reaches) {
            tell(driver, Component.translatable("machine.reikocars.out_of_reach"));
            dig = false;
        } else if (held(SECONDARY) && car.bed().isEmpty() && !flag(TIPPING) && clicked(SECONDARY)) {
            tell(driver, Component.translatable("machine.reikocars.bucket_empty"));
        }
        // Waiting, the bucket hangs over the spot; digging, its teeth go in; tipping, it's up over the truck's side.
        double lift = dig || bite > 0 ? -0.1 : tip ? 1.5 : 0.7;
        car.setArmTarget(armTo(aim.at().add(0.0, lift, 0.0)));
        if (tip != flag(TIPPING)) {
            hydraulics(tip ? 1.25F : 1.1F);
        }
        flag(DIGGING, dig);
        flag(TIPPING, tip);
        if (tip && curl < -0.6F && settled(0.8)) {
            tipOut(level, driver, teeth(), aim.block(), 6);
        }
    }

    /** Whether the arm gets there: {@code to} is as near as it can. */
    private boolean within(Vector3f to, Vec3 at) {
        return inWorld(to.x, to.y, to.z).distanceTo(at) < 0.9;
    }

    private Vec3 teeth() {
        return inWorld(swing, reach + 0.3, height);
    }

    /** One bite: the blocks across the bucket, nearest first, as many as it's strong enough for. */
    private void bite(ServerLevel level, ServerPlayer driver) {
        if (aim == null || aim.block() == null || !within(armTo(aim.at()), aim.at())) {
            return;
        }
        float budget = (float) (6.0 * CarsConfig.get(CarsConfig.MACHINE_POWER));
        boolean any = false;
        boolean kept = false;
        for (BlockPos pos : bites(aim.block(), aim.face())) {
            BlockState state = level.getBlockState(pos);
            if (!Earthworks.solid(state)) {
                continue;
            }
            if (Earthworks.leaves(level, pos, state)) {
                kept |= pos.equals(aim.block());
                continue;
            }
            float work = Earthworks.work(level, pos, state);
            if (any && work > budget || Earthworks.full(car)) {
                break;
            }
            if (Earthworks.dig(level, driver, car, pos, state, !any)) {
                budget -= work;
                any = true;
            }
        }
        if (any) {
            loadChanged();
            com.reiko.cars.advancement.CarAdvancements.award(driver, "dig");
        } else if (kept) {
            tell(driver, Component.translatable("machine.reikocars.too_hard"));
        }
    }

    /**
     * The blocks a bite takes, nearest the teeth first: digging down, three by three; into a bank, three wide and
     * three high. Whatever stands on them comes too.
     */
    private List<BlockPos> bites(BlockPos middle, Direction face) {
        float yaw = (car.getYRot() + swing) * Mth.DEG_TO_RAD;
        Vec3 out = new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
        Vec3 across = new Vec3(out.z, 0.0, -out.x);
        boolean down = face.getAxis() == Direction.Axis.Y;
        List<BlockPos> bites = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-2, -1, -2), middle.offset(2, 1, 2))) {
            Vec3 off = Vec3.atLowerCornerOf(pos.subtract(middle));
            boolean wide = Math.abs(off.dot(across)) <= 1.25;
            boolean deep = down ? Math.abs(off.dot(out)) <= 1.25 && off.y >= 0.0 : Math.abs(off.dot(out)) <= 0.55;
            if (wide && deep) {
                bites.add(pos.immutable());
            }
        }
        bites.sort(Comparator.comparingDouble(pos -> pos.distSqr(middle) - (down ? 0.0 : pos.getY() * 0.01)));
        return bites;
    }

    /** The blocks the next bite takes. */
    @Nullable
    @Override
    public Target target(Player driver) {
        Aim at = aim(driver, 14.0);
        if (!working() || at.block() == null) {
            return null;
        }
        VoxelShape shape = Shapes.empty();
        for (BlockPos pos : bites(at.block(), at.face())) {
            BlockState state = car.level().getBlockState(pos);
            if (Earthworks.solid(state) && !Earthworks.leaves(car.level(), pos, state)) {
                BlockPos off = pos.subtract(at.block());
                shape = Shapes.or(shape, Shapes.block().move(off.getX(), off.getY(), off.getZ()));
            }
        }
        return shape.isEmpty() ? new Target(at.block(), Shapes.block(), false)
                : new Target(at.block(), shape, !Earthworks.full(car) && within(armTo(at.at()), at.at()));
    }

    /** Its arm, this frame: where it's going, and the bucket's scoop as it bites. */
    public ArmGeometry.Digger arm(float partialTick) {
        float at = bite == 0 ? 0.0F : Mth.lerp(partialTick, biteO, bite) / BITE;
        double out = 0.0;
        double up = 0.0;
        if (at > 0.0F) {
            // Out and down into the ground, back toward the cab, and up.
            out = at < 0.35F ? 0.5 * Mth.smoothstep(at / 0.35F) : at < 0.7F ? 0.5 - 1.1 * Mth.smoothstep((at - 0.35F) / 0.35F)
                    : -0.6 * (1.0 - Mth.smoothstep((at - 0.7F) / 0.3F));
            up = at < 0.35F ? 0.0 : at < 0.7F ? -0.25 * Mth.sin((at - 0.35F) / 0.35F * Mth.PI) : 0.8 * Mth.sin((at - 0.7F) / 0.3F * Mth.PI);
        }
        return ArmGeometry.digger(reach(partialTick) + out, height(partialTick) + up, curl(partialTick));
    }
}
