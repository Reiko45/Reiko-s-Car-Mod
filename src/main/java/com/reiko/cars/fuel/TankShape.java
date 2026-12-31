package com.reiko.cars.fuel;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * A tank that's been cut and welded to size: how {@code wide}, {@code far} back and {@code deep} it is, as the number of each on its list, how many
 * {@code baffles} there are across the inside to keep what's in it from sloshing about, and how well it's {@code welded}. It's all kept in one number, in
 * {@link Fitted#setting}. A pair of saddle tanks has the size of one of them.
 */
public record TankShape(int wide, int far, int deep, int baffles, Weld welded) {
    /** How well its seams are welded: as it came, with holes in it somewhere, tight, or as well as anybody could. */
    public enum Weld {
        FACTORY(0.0), LEAKS(1.0), GOOD(0.0), FINE(0.0);

        /** How badly it leaks, 0 to 1. */
        public final double leaks;

        Weld(double leaks) {
            this.leaks = leaks;
        }

        public Component displayName() {
            return Component.translatable("fuel.reikocars.weld." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** How many sizes there are each way, and the most baffles. */
    public static final int SIZES = 16;
    public static final int BAFFLES = 3;
    private static final int SET = 1 << 16;
    /** Pixels to a centimeter: the cars are drawn 16 to a block. */
    public static final double PIXEL = 0.16;
    /** Buckets to a cubic pixel, for one under the floor and for one that hangs on the side of a big rig: the tanks there are off the bench hold as much for their size. */
    private static final double BUCKETS = 0.0405;
    private static final double SADDLE_BUCKETS = 0.0122;
    /** The smallest each way, and how much bigger the next one is, in centimeters: under the floor, and on the side of a big rig. */
    private static final int[][] UNDER = {{40, 4}, {20, 5}, {12, 2}};
    private static final int[][] SIDE = {{28, 2}, {50, 5}, {28, 2}};

    public TankShape {
        wide = Mth.clamp(wide, 0, SIZES - 1);
        far = Mth.clamp(far, 0, SIZES - 1);
        deep = Mth.clamp(deep, 0, SIZES - 1);
        baffles = Mth.clamp(baffles, 0, BAFFLES);
    }

    /** What {@code tank} comes as, before anybody's cut one: about what the ordinary one holds. */
    public static TankShape factory(CustomPart tank) {
        return tank.isSaddle() ? new TankShape(7, 9, 7, 1, Weld.FACTORY) : new TankShape(7, 2, 4, 1, Weld.FACTORY);
    }

    public static TankShape of(Fitted tank) {
        return of(tank.part(), tank.setting());
    }

    public static TankShape of(CustomPart tank, int setting) {
        return !isSet(setting) ? factory(tank) : new TankShape(setting & 15, setting >> 4 & 15, setting >> 8 & 15, setting >> 12 & 3, Weld.values()[setting >> 14 & 3]);
    }

    public static boolean isSet(int setting) {
        return (setting & SET) != 0;
    }

    public int setting() {
        return SET | wide | far << 4 | deep << 8 | baffles << 12 | welded.ordinal() << 14;
    }

    public TankShape with(int side, int size) {
        return new TankShape(side == 0 ? size : wide, side == 1 ? size : far, side == 2 ? size : deep, side == 3 ? size : baffles, welded);
    }

    public TankShape welded(Weld how) {
        return new TankShape(wide, far, deep, baffles, how);
    }

    private static int[][] sizes(CustomPart tank) {
        return tank.isSaddle() ? SIDE : UNDER;
    }

    /** How big it is, in centimeters: side 0 is across, 1 from front to back, and 2 from top to bottom. */
    public int cm(CustomPart tank, int side) {
        int[] list = sizes(tank)[side];
        return list[0] + list[1] * (side == 0 ? wide : side == 1 ? far : deep);
    }

    /** The biggest number on its list that's no bigger than {@code cm}, or -1 if they all are. */
    public static int within(CustomPart tank, int side, double cm) {
        int[] list = sizes(tank)[side];
        return (int) Math.min(SIZES - 1, Math.floor((cm + 0.01 - list[0]) / list[1]));
    }

    /** The same, in the pixels a car's drawn in. */
    public float pixels(CustomPart tank, int side) {
        return (float) (cm(tank, side) * PIXEL);
    }

    /** How many buckets go in it: foam takes up some of the room, and so do baffles. */
    public double buckets(CustomPart tank) {
        double room = pixels(tank, 0) * pixels(tank, 1) * pixels(tank, 2) * (tank.isSaddle() ? 2.0 * SADDLE_BUCKETS : BUCKETS);
        return Math.max(0.5, Math.round(room * (tank.stat("foam") > 0.0F ? 0.86 : 1.0) * (1.0 - 0.015 * baffles) * 2.0) / 2.0);
    }

    /** What it weighs empty, in kilograms: as much as there is of its sides. */
    public double mass(CustomPart tank) {
        double w = cm(tank, 0) / 100.0;
        double l = cm(tank, 1) / 100.0;
        double d = cm(tank, 2) / 100.0;
        double sheet = 2.0 * (w * l + w * d + l * d) + baffles * w * d * 0.8;
        return (1.5 + sheet * 13.0 * tank.stat("shell")) * (tank.isSaddle() ? 2.0 : 1.0);
    }

    /** What sheets it takes to make, in ingots. */
    public int sheets(CustomPart tank) {
        double w = cm(tank, 0) / 100.0;
        double l = cm(tank, 1) / 100.0;
        double d = cm(tank, 2) / 100.0;
        return (int) Math.ceil(2.0 * (w * l + w * d + l * d) * (tank.isSaddle() ? 2.0 : 1.0) * 1.5);
    }

    /** How much what's in it sloshes about, 0 to 1: foam stops nearly all of it, and every baffle half of the rest. */
    public double sloshes(CustomPart tank) {
        return (tank.stat("foam") > 0.0F ? 0.12 : 1.0) * Math.pow(0.5, baffles) * Math.min(1.0, 0.6 + pixels(tank, 0) / 32.0);
    }

    /** "88 x 40 x 22 cm". */
    public Component text(CustomPart tank) {
        return Component.translatable("fuel.reikocars.size.tank", cm(tank, 0), cm(tank, 1), cm(tank, 2));
    }

    // ---- where it goes ----

    /** The most room there is for {@code tank} under {@code frame}, in centimeters, side by side as {@link #cm} has them. */
    public static double[] room(FrameKind frame, CustomPart tank) {
        List<Place> spots = frame.places(PartSlot.FUEL_TANK.id());
        if (tank.isSaddle()) {
            return new double[] {52.0, frame.rearType == CarType.CABOVER_FRAME ? 70.0 : 115.0, 52.0}; // (behind a cabover's wheels there isn't much)
        }
        if (spots.isEmpty()) {
            return new double[3];
        }
        double[] out;
        if (frame.rearType.isRigFrame()) { // on one side of the frame, where the steps are
            out = new double[] {10.4, 13.6, 7.0};
        } else if (frame.rearType.isBusFrame()) { // under the floor, in between
            out = new double[] {15.0, 15.0, 6.6};
        } else if (isBehind(frame)) { // behind the axle, as far as the bumper
            out = new double[] {frame.width > 14.0F ? 15.0 : 14.0, Mth.clamp(back(frame) - frame.rearAxle - 1.5, 5.6, 15.2), 4.9};
        } else {
            out = new double[] {12.2, 6.8, 4.9};
        }
        return new double[] {out[0] / PIXEL, out[1] / PIXEL, out[2] / PIXEL};
    }

    /** Whether it's behind the back axle, and can go on toward that from the back of the car. */
    public static boolean isBehind(FrameKind frame) {
        List<Place> spots = frame.places(PartSlot.FUEL_TANK.id());
        return !spots.isEmpty() && !frame.rearType.isRigFrame() && !frame.rearType.isBusFrame() && spots.getFirst().z() > frame.rearAxle + 1.0F;
    }

    /** Where the back of one that's behind the axle is: just inside the bumper. */
    public static float back(FrameKind frame) {
        return frame.tail - 0.8F;
    }

    /** Why {@code tank} doesn't go on {@code frame}, or null if it does: the first way it's too big. */
    @Nullable
    public static Component refusal(FrameKind frame, Fitted tank) {
        double[] room = room(frame, tank.part());
        TankShape shape = of(tank);
        for (int side = 0; side < 3; side++) {
            if (shape.cm(tank.part(), side) > room[side] + 0.5) {
                return Component.translatable("custom.reikocars.tank_too_big." + side, tank.part().displayName(), shape.cm(tank.part(), side), (int) room[side]);
            }
        }
        return null;
    }
}
