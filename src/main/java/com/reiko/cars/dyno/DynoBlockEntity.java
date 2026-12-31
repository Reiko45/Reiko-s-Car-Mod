package com.reiko.cars.dyno;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A dyno: the car on its rollers, the run it's making or made last, and the one before that to hold it up against. */
public final class DynoBlockEntity extends BlockEntity {
    /** How far from the console its rollers can be, in blocks. */
    public static final int REACH = 6;
    /** How much headers of somebody's own have to add at their best to be in full song. */
    private static final double SONG = 0.08;
    /** How far from the middle of a set of rollers an axle can be and still be on them. */
    private static final double ON = 1.3;
    /** A run, in ticks: the engine starts and ticks over, goes all the way up its revs, and comes back down. */
    public static final int WARM = 24;
    public static final int SWEEP = 130;
    public static final int COAST = 36;

    /** How things stand with whatever's on the rollers. */
    public enum Status {
        NO_ROLLERS, NO_CAR, FACTORY, NOT_YOURS, UNFINISHED, FLAT_BATTERY, NO_FUEL, WORN_OUT, READY, RUNNING;

        public static final Status[] ALL = values();
    }

    @Nullable
    private DynoRun run;
    @Nullable
    private DynoRun before;
    /** The game time the run under way started at, or -1. */
    private long started = -1L;
    @Nullable
    private UUID carOn;
    @Nullable
    private UUID runBy;
    private List<BlockPos> rollers = List.of();
    private long lookedAt = -1L;

    public DynoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DYNO.get(), pos, state);
    }

    /** The run under way, or the last one; null before the first. */
    @Nullable
    public DynoRun run() {
        return run;
    }

    @Nullable
    public DynoRun before() {
        return before;
    }

    public boolean isRunning() {
        return started >= 0L;
    }

    /** How fast the engine's turning, {@code ticks} into a run, as a share of its redline. */
    public static double revs(double ticks, double idle) {
        if (ticks < WARM) {
            return idle * Math.min(1.0, ticks / (WARM * 0.4));
        }
        if (ticks < WARM + SWEEP) {
            return idle + (1.0 - idle) * (ticks - WARM) / SWEEP;
        }
        return Math.max(0.0, 1.0 - (ticks - WARM - SWEEP) / COAST);
    }

    /** How far the run's got, as a share of the redline: all the way, for one that's finished. */
    public double progress(float partialTick) {
        if (!isRunning() || run == null || level == null) {
            return 1.0;
        }
        double ticks = level.getGameTime() - started + partialTick;
        return ticks >= WARM + SWEEP ? 1.0 : revs(ticks, run.idle() / run.redline());
    }

    /** What its engine's turning at now, as a share of its redline, for the needle; 0 when nothing's running. */
    public double needle(float partialTick) {
        return !isRunning() || run == null || level == null ? 0.0 : revs(level.getGameTime() - started + partialTick, run.idle() / run.redline());
    }

    // ---- what's on the rollers ----

    /** The rollers near it. Looked for again now and then. */
    private List<BlockPos> rollers() {
        if (level != null && (lookedAt < 0L || level.getGameTime() - lookedAt >= 10L || level.getGameTime() < lookedAt)) {
            lookedAt = level.getGameTime();
            List<BlockPos> found = new ArrayList<>();
            for (BlockPos pos : BlockPos.betweenClosed(worldPosition.offset(-REACH, -2, -REACH), worldPosition.offset(REACH, 1, REACH))) {
                if (level.getBlockState(pos).is(ModBlocks.DYNO_ROLLERS.get())) {
                    found.add(pos.immutable());
                }
            }
            rollers = found;
        }
        return rollers;
    }

    /** Where one of {@code car}'s axles is, on the ground. */
    private static Vec3 axle(CustomCar car, boolean front) {
        FrameKind frame = car.frame();
        return car.position().add(car.forward().scale(-(front ? frame.frontAxle : frame.rearAxle) / 16.0));
    }

    /** Which end of {@code car} is on the rollers: one it drives, if there's a choice. */
    private static boolean frontDrives(CustomCar car) {
        return car.stats().drives(0) && !car.stats().drives(2);
    }

    /** The middle of the rollers within {@code far} of {@code point}, on top of them, or null. */
    @Nullable
    private Vec3 rollersAt(Vec3 point, double far) {
        double x = 0.0;
        double z = 0.0;
        double y = 0.0;
        int count = 0;
        for (BlockPos pos : rollers()) {
            double dx = pos.getX() + 0.5 - point.x;
            double dz = pos.getZ() + 0.5 - point.z;
            if (dx * dx + dz * dz <= far * far && Math.abs(pos.getY() - point.y) < 1.2) {
                x += pos.getX() + 0.5;
                z += pos.getZ() + 0.5;
                y = pos.getY() + DynoRollersBlock.HEIGHT;
                count++;
            }
        }
        return count == 0 ? null : new Vec3(x / count, y, z / count);
    }

    /** The custom car with a driven axle on the rollers, the nearest if there are several; or null. */
    @Nullable
    public CustomCar car() {
        if (level == null) {
            return null;
        }
        CustomCar best = null;
        for (CustomCar car : level.getEntitiesOfClass(CustomCar.class, new AABB(worldPosition).inflate(REACH + 4.0, 3.0, REACH + 4.0))) {
            if ((best == null || car.distanceToSqr(Vec3.atCenterOf(worldPosition)) < best.distanceToSqr(Vec3.atCenterOf(worldPosition)))
                    && (rollersAt(axle(car, frontDrives(car)), ON) != null || car.stats().drives(0) && rollersAt(axle(car, true), ON) != null)) {
                best = car;
            }
        }
        return best;
    }

    /** How things stand, for {@code player}. */
    public Status status(Player player) {
        if (isRunning()) {
            return Status.RUNNING;
        }
        if (rollers().isEmpty()) {
            return Status.NO_ROLLERS;
        }
        CustomCar car = car();
        if (car == null) {
            for (CarEntity other : level.getEntitiesOfClass(CarEntity.class, new AABB(worldPosition).inflate(REACH + 3.0, 3.0, REACH + 3.0))) {
                if (!other.carType().isCustom() && rollersAt(other.position(), other.length() / 2.0) != null) {
                    return Status.FACTORY;
                }
            }
            return Status.NO_CAR;
        }
        return !car.canManage(player) ? Status.NOT_YOURS : !car.stats().canRun() ? Status.UNFINISHED : car.isBatteryFlat() ? Status.FLAT_BATTERY
                : car.isBrokenDown() ? Status.WORN_OUT : !car.hasFuel() ? Status.NO_FUEL : Status.READY;
    }

    // ---- a run ----

    /** Straps the car on the rollers down and runs it up, if it's ready to. */
    public boolean start(Player player) {
        if (level == null || level.isClientSide || status(player) != Status.READY) {
            return false;
        }
        CustomCar car = car();
        if (car == null || car.isMoving()) {
            return false;
        }
        lineUp(car);
        before = run != null && run.reached() > run.first() + 4 ? run : before;
        run = DynoRun.of(car);
        carOn = car.getUUID();
        runBy = player.getUUID();
        started = level.getGameTime();
        car.turnOnDyno(0.0);
        level.playSound(null, worldPosition, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 1.4F);
        changed();
        return true;
    }

    /** Moves a parked car square onto the rollers, if there's nothing in its way. */
    private void lineUp(CustomCar car) {
        boolean front = frontDrives(car);
        Vec3 middle = rollersAt(axle(car, front), 1.7);
        if (middle == null || car.getControllingPassenger() != null || level == null) {
            return;
        }
        BlockState state = level.getBlockState(BlockPos.containing(middle.x, middle.y - 0.1, middle.z));
        Direction way = Direction.fromYRot(car.getYRot());
        Direction along = state.is(ModBlocks.DYNO_ROLLERS.get()) ? state.getValue(HorizontalDirectionalBlock.FACING) : way;
        if (along.getAxis() == way.getAxis()) {
            along = way;
        } else {
            Vec3 heading = car.forward();
            along = heading.dot(Vec3.atLowerCornerOf(along.getNormal())) >= 0.0 ? along : along.getOpposite();
        }
        double back = -(front ? car.frame().frontAxle : car.frame().rearAxle) / 16.0;
        Vec3 to = middle.subtract(Vec3.atLowerCornerOf(along.getNormal()).scale(back));
        AABB room = car.getBoundingBox().move(to.subtract(car.position())).deflate(0.05);
        if (level.noCollision(car, room.move(0.0, 0.1, 0.0))) {
            car.moveTo(to.x, to.y, to.z, along.toYRot(), 0.0F);
            car.setDeltaMovement(Vec3.ZERO);
        }
    }

    /** Stops the run under way where it's got to. */
    public void stop() {
        if (isRunning() && run != null) {
            finish(run.cut(progress(0.0F), false));
        }
    }

    private void finish(DynoRun done) {
        run = done;
        started = -1L;
        carOn = null;
        runBy = null;
        changed();
    }

    void serverTick() {
        if (!isRunning() || level == null || run == null) {
            return;
        }
        CustomCar car = car();
        long ticks = level.getGameTime() - started;
        if (car == null || !car.getUUID().equals(carOn) || !car.stats().canRun() || !car.hasFuel() || ticks < 0L) {
            finish(run.cut(ticks < 0L ? 0.0 : progress(0.0F), false));
            return;
        }
        double revs = revs(ticks, run.idle() / run.redline());
        car.turnOnDyno(revs);
        car.setFuel(car.fuel() - car.fuelPerBlock() * CarsConfig.get(CarsConfig.FUEL_USE) * revs * 0.25);
        if (ticks >= WARM && ticks < WARM + SWEEP && ticks % 4 == 0) {
            car.hearEngine(revs);
        }
        if (ticks >= WARM && ticks < WARM + SWEEP && revs > 0.45 && car.strainEngine(0.022 * revs * revs)) {
            if (runBy != null && level.getPlayerByUUID(runBy) instanceof ServerPlayer player) {
                CarAdvancements.award(player, "blown_engine");
                com.reiko.cars.custom.Fitted engine = car.build().get(com.reiko.cars.custom.PartSlot.ENGINE);
                if (engine != null && engine.part().design() != null && car.condition().engine() <= 0.0F) {
                    CarAdvancements.award(player, "cracked_block");
                }
            }
            finish(run.cut(revs, true));
            return;
        }
        if (ticks >= WARM && ticks < WARM + SWEEP && revs > 0.45 && (car.turbo().strain(0.022 * revs * revs) || car.blower().strain(0.022 * revs * revs))) {
            finish(run.cut(revs, true));
            return;
        }
        if (ticks == WARM + SWEEP && runBy != null && level.getPlayerByUUID(runBy) instanceof ServerPlayer player) {
            car.log().write(com.reiko.cars.logbook.Logbook.Kind.DYNO, net.minecraft.network.chat.Component.empty(), com.reiko.cars.logbook.CarLog.name(player), run.power()[Math.max(0, run.peakPower())]);
            CarAdvancements.award(player, "dyno");
            if (!run.knocked() && com.reiko.cars.tune.Managed.gained(car) >= 0.04) {
                CarAdvancements.award(player, "dialed_in");
            }
            if (car.stats().engine.headers() != null && car.stats().engine.headers().best(run.redline())[0] >= SONG) {
                CarAdvancements.award(player, "full_song");
            }
            CarAdvancements.reach(player, "dyno_power", run.power()[Math.max(0, run.peakPower())]);
        }
        if (ticks >= WARM + SWEEP + COAST) {
            finish(run);
        }
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    }

    // ---- saving, and telling clients ----

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (run != null) {
            tag.put("Run", run.save());
        }
        if (before != null) {
            tag.put("Before", before.save());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        run = tag.contains("Run") ? DynoRun.load(tag.getCompound("Run")) : null;
        before = tag.contains("Before") ? DynoRun.load(tag.getCompound("Before")) : null;
        started = tag.contains("Started") ? tag.getLong("Started") : -1L; // (only sent, not saved)
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        if (isRunning()) {
            tag.putLong("Started", started);
        }
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
