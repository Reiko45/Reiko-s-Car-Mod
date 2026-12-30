package com.reiko.cars.setup;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.offroad.Terrain;
import com.reiko.cars.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What an Alignment Rack has in front of it: the car with its front wheels on {@link TurnPlateBlock Turn Plates} near the console, or one that's up
 * on a Car Lift there; and what of it there is to set.
 */
public final class Rack {
    /** How far from the console its plates can be, or a car on a lift. */
    public static final int REACH = 7;
    /** How far from the middle of a plate a wheel can be and still be on it. */
    private static final double ON = 1.05;

    /** How things stand with whatever's there. */
    public enum Status {
        NO_CAR, OFF_PLATES, NOT_YOURS, FACTORY, NO_WHEELS, MOVING, READY;

        public static final Status[] ALL = values();
    }

    private Rack() {
    }

    // ---- which car ----

    /** The plates near a console at {@code pos}. */
    private static List<BlockPos> plates(Level level, BlockPos pos) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-REACH, -2, -REACH), pos.offset(REACH, 1, REACH))) {
            if (level.getBlockState(at).is(ModBlocks.TURN_PLATE.get())) {
                found.add(at.immutable());
            }
        }
        return found;
    }

    /** Whether {@code car}'s front wheels are both on plates. */
    private static boolean isOn(CarEntity car, List<BlockPos> plates) {
        for (int wheel = 0; wheel < 2; wheel++) {
            Vec3 at = Terrain.at(car, Terrain.foot(car, wheel));
            if (plates.stream().noneMatch(plate -> Math.abs(plate.getX() + 0.5 - at.x) < ON && Math.abs(plate.getZ() + 0.5 - at.z) < ON && Math.abs(plate.getY() - at.y) < 1.0)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSort(CarEntity car) {
        return !car.carType().isBike() && !car.carType().isFarmFrame() && !car.carType().isMachine();
    }

    /** The car it's working on, the nearest if there are two; or null. */
    @Nullable
    public static CarEntity car(Level level, BlockPos pos) {
        List<BlockPos> plates = plates(level, pos);
        return nearest(level, pos, car -> car.isOnLift() || isOn(car, plates));
    }

    @Nullable
    private static CarEntity nearest(Level level, BlockPos pos, java.util.function.Predicate<CarEntity> which) {
        Vec3 from = Vec3.atCenterOf(pos);
        CarEntity best = null;
        for (CarEntity car : level.getEntitiesOfClass(CarEntity.class, new AABB(pos).inflate(REACH + 3.0, 4.0, REACH + 3.0))) {
            if (isSort(car) && which.test(car) && (best == null || car.distanceToSqr(from) < best.distanceToSqr(from))) {
                best = car;
            }
        }
        return best;
    }

    /** How things stand, for {@code player}. */
    public static Status status(Level level, BlockPos pos, Player player) {
        CarEntity car = car(level, pos);
        if (car == null) {
            return nearest(level, pos, near -> true) == null ? Status.NO_CAR : Status.OFF_PLATES;
        }
        return status(car, player);
    }

    static Status status(CarEntity car, Player player) {
        if (!car.canManage(player)) {
            return Status.NOT_YOURS;
        }
        Workpiece work = Knocks.work(car);
        if (work == null || !isSettable(work, true) && !isSettable(work, false)) {
            return work instanceof CustomCar ? Status.NO_WHEELS : Status.FACTORY;
        }
        return car.pace() > 0.02 || car.getControllingPassenger() != null ? Status.MOVING : Status.READY;
    }

    /** Whether there's anything to line up at that end of {@code work}: a ready-made car's own suspension is part of it, and isn't made to be set. */
    public static boolean isSettable(Workpiece work, boolean front) {
        PartSlot slot = front ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION;
        Build build = work.build();
        FrameKind frame = work.layout().frame;
        return build.has(slot) && Alignment.isSet(build.part(slot)) && frame != null && !frame.isFactory(build, slot) && !com.reiko.cars.wild.Tracks.covers(build, front ? 0 : 2);
    }

    // ---- setting it ----

    /** {@code work}'s wheels at one end, set: {@code what} to {@code steps}, on {@code both} sides alike if that's wanted. The same build, if that's nothing new. */
    public static Build set(Workpiece work, boolean front, Alignment.What what, int steps, boolean both) {
        Build build = work.build();
        if (!isSettable(work, front) || what == Alignment.What.CASTER && !front) {
            return build;
        }
        PartSlot slot = front ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION;
        Alignment align = build.get(slot).align().with(what, steps);
        if (both && what != Alignment.What.CASTER) {
            align = align.with(what.across(), steps);
        }
        return build.with(slot, build.get(slot).withAlign(align));
    }

    /** {@code work}'s wheels all as they came; or, if they're only to be {@code straightened}, where they were last set. */
    public static Build reset(Workpiece work, boolean straightened) {
        Build build = work.build();
        for (boolean front : new boolean[] {true, false}) {
            PartSlot slot = front ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION;
            if (isSettable(work, front)) {
                build = build.with(slot, build.get(slot).withAlign(straightened ? build.get(slot).align().straightened() : Alignment.FACTORY));
            }
        }
        return build;
    }

    /** How hard {@code work} corners as it stands, in g, on a dry road. */
    public static double corners(Workpiece work, Handling handling) {
        double grip = work instanceof CustomCar custom ? custom.stats().grip : work instanceof com.reiko.cars.custom.Restomod mods ? mods.stats().grip : 1.0;
        return 0.86 * Math.max(0.0, grip) * handling.cornering;
    }

    /** What {@code work}'s setup does to the way it drives. */
    public static Handling handling(Workpiece work) {
        return work instanceof CustomCar custom ? custom.stats().handling : work instanceof com.reiko.cars.custom.Restomod mods ? mods.stats().handling : Handling.PLAIN;
    }
}
