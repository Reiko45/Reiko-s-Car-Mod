package com.reiko.cars.offroad;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.drift.Drifting;
import com.reiko.cars.drift.Slide;
import com.reiko.cars.tuning.Upgrades;

/**
 * How a car's engine gets to its wheels: the ends of it that are driven, what shares the work out between the two wheels at each, and how
 * far its low range gears it down (1 if it hasn't got one).
 */
public record Drivetrain(Diff front, Diff rear, double low) {
    /** What's between the two wheels of an axle. */
    public enum Diff {
        /** Nothing drives them. */
        NONE(0.0),
        /** Each gets no more than the one with less to hold on to. */
        OPEN(0.0),
        /** Clutches in it carry some of the work across to the wheel that can use it. */
        LIMITED(0.6),
        /** As the open one, until its driver locks it: then the two turn together, whatever's under them. */
        LOCKING(1.0),
        /** Locked for good. */
        WELDED(1.0);

        /** How much of the way from open to locked it goes, once it does. */
        final double locks;

        Diff(double locks) {
            this.locks = locks;
        }

        public boolean isDriven() {
            return this != NONE;
        }

        public boolean canLock() {
            return this == LOCKING;
        }
    }

    /** How much further a transfer case's low range gears a car down than the range it drives around in. */
    public static final double TRANSFER_CASE = 2.7;

    /** Whether there's anything for its driver to lock. */
    public boolean canLock() {
        return front.canLock() || rear.canLock();
    }

    public boolean hasLow() {
        return low > 1.0;
    }

    /** How far locked one end of it is, 0 to 1, with its driver's switches as they are ({@link Footing#LOCK_FRONT}, {@link Footing#LOCK_REAR}). */
    public double locked(boolean atFront, int switches) {
        Diff diff = atFront ? front : rear;
        return diff == Diff.LOCKING ? (switches & (atFront ? Footing.LOCK_FRONT : Footing.LOCK_REAR)) != 0 ? 1.0 : 0.0 : diff.locks;
    }

    /** A ready-made car's, with whatever's been done to it at a Tuning Bench. */
    public static Drivetrain of(CarType type, Upgrades tuned) {
        if (type.isBike()) {
            return new Drivetrain(Diff.NONE, Diff.WELDED, 1.0); // (one wheel's as good as locked to itself)
        }
        if (type.isMachine() || type.isPaver()) {
            return new Drivetrain(Diff.WELDED, Diff.WELDED, 1.0);
        }
        Diff bought = tuned.locker() ? Diff.LOCKING : Diff.OPEN;
        return switch (type) {
            case OFF_ROADER, ELECTRIC_PICKUP -> new Drivetrain(Diff.LOCKING, Diff.LOCKING, TRANSFER_CASE);
            case HEAVY_PICKUP -> new Drivetrain(bought, Diff.LOCKING, TRANSFER_CASE);
            case FARM_TRACTOR -> new Drivetrain(bought == Diff.OPEN ? Diff.NONE : bought, Diff.LOCKING, 3.0);
            // What drives onto building sites has a switch for it.
            case SEMI_TRUCK, DUMP_TRUCK, CEMENT_MIXER, GARBAGE_TRUCK, FLATBED, WRECKER, FIRE_TRUCK -> new Drivetrain(Diff.NONE, Diff.LOCKING, 1.0);
            default -> {
                Slide.Drive drive = Drifting.driveOf(type);
                yield new Drivetrain(drive.front() ? bought : Diff.NONE, drive.rear() ? bought : Diff.NONE, 1.0);
            }
        };
    }

    /** A custom car's, by its drivetrain and what's in its differential. */
    public static Drivetrain of(Build build, BuildStats stats, boolean bike) {
        if (bike) {
            return new Drivetrain(Diff.NONE, Diff.WELDED, 1.0);
        }
        if (stats.wild.tracked) {
            return new Drivetrain(Diff.WELDED, Diff.WELDED, 1.0);
        }
        if (stats.frame.toy != null) {
            // Most have one solid axle, that a chain turns; only what has an arm for each back wheel has anything between them.
            CustomPart arms = build.part(PartSlot.REAR_SUSPENSION);
            boolean solid = arms == null || arms.id().startsWith("swing_quad") || arms.id().startsWith("swing_live");
            CustomPart shafts = build.part(PartSlot.DRIVETRAIN);
            return new Drivetrain(stats.drives(0) ? Diff.LIMITED : Diff.NONE, solid ? Diff.WELDED : Diff.LIMITED, shafts == null ? 1.0 : Math.max(1.0, shafts.stat("low")));
        }
        Fitted diff = build.get(PartSlot.DIFFERENTIAL);
        Diff in = diff == null ? Diff.OPEN : switch ((int) diff.stat("slip")) {
            case 1 -> Diff.LIMITED;
            case 2 -> Diff.LOCKING;
            case 3 -> Diff.WELDED;
            default -> Diff.OPEN;
        };
        boolean front = stats.drives(0);
        boolean rear = stats.drives(2);
        // There's one in the slot: it goes at the back, if the back's driven, and most leave the front with a plain one.
        Diff other = diff != null && diff.stat("both") > 0.0F ? in : Diff.OPEN;
        Fitted drive = build.get(PartSlot.DRIVETRAIN);
        return new Drivetrain(!front ? Diff.NONE : rear ? other : in, rear ? in : Diff.NONE, drive == null ? 1.0 : Math.max(1.0, drive.stat("low")));
    }
}
