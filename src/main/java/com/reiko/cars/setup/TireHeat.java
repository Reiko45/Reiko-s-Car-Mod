package com.reiko.cars.setup;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.offroad.TirePressure;
import net.minecraft.util.Mth;

/**
 * How warm a car's tires are, for a pyrometer to read off them once it's stopped: they warm up with speed, more so round corners and most of all
 * sliding, and hottest where they've been pressed on the hardest. That's how to tell how they've been standing on the road: the inside edge hot, and
 * they lean in too much; the outside, and they don't lean in enough; the middle, and there's too much air in them.
 *
 * <p>Only on the server, and gone with the car's next loading: nobody minds that they've cooled down.
 */
public final class TireHeat {
    /** Warmer than the air by this much, and there's something to read, in degrees C. */
    public static final double WARM = 12.0;
    /** How far apart its edges can be and it still count as even. */
    public static final double EVEN = 4.0;
    /** The hottest they get. */
    private static final double HOTTEST = 130.0;

    /** Degrees over the air's, and how much hotter the inside is than the outside, for each wheel. */
    private final double[] over = new double[4];
    private final double[] lean = new double[4];
    private float yawBefore;

    /** What a tire reads: its inside, its middle and its outside, in degrees C, and which wheel it is. */
    public record Reading(int wheel, double inside, double middle, double outside, boolean warm) {
        /** How much more camber it could do with: below 0 for one that leans in too much already, 0 for just right. */
        public int verdict() {
            double apart = inside - outside;
            return Math.abs(apart) <= EVEN ? 0 : apart > 0.0 ? -1 : 1;
        }
    }

    /** Once a tick, on the server, having gone {@code moved} blocks. */
    public void tick(CarEntity car, double moved) {
        float yaw = Mth.wrapDegrees(car.getYRot() - yawBefore);
        yawBefore = car.getYRot();
        if (moved < 0.01 && over[0] + over[1] + over[2] + over[3] == 0.0 || car.carType().isBike()) {
            return;
        }
        double turning = Math.min(1.5, Math.toRadians(Math.abs(yaw)) * moved / 0.05);
        boolean slides = (car.tires() & (CarEntity.TIRES_LOCKED | CarEntity.TIRES_SPINNING)) != 0;
        Handling handling = car.handling();
        for (int wheel = 0; wheel < 4; wheel++) {
            Handling.End end = wheel < 2 ? handling.front : handling.back;
            double camber = end.camber[wheel % 2];
            double toe = Math.abs(end.toe[wheel % 2]);
            double work = 28.0 * moved * moved + 62.0 * turning * Math.min(1.0, moved / 0.5) + (slides && wheel >= 2 ? 60.0 : 0.0) + 14.0 * toe * moved;
            double cools = moved < 0.05 ? 0.0004 : 0.004;
            over[wheel] = Math.min(HOTTEST - 20.0, over[wheel] + (work - over[wheel]) * (work > over[wheel] ? 0.007 : cools));
            if (over[wheel] < 0.05 && work < 0.05) {
                over[wheel] = 0.0;
            }
            // Leaning over the way it was set to is what it does going straight; standing up under a leaning car's what counts in a corner.
            double corner = Mth.clamp((end.ideal - camber) / Math.abs(end.ideal), -1.6, 2.5) * 16.0;
            double straight = Mth.clamp(-camber * 1.6, -10.0, 16.0);
            double share = Math.min(1.0, turning * 3.0);
            double want = corner * share + straight * (1.0 - share);
            lean[wheel] += (want - lean[wheel]) * 0.02 * Math.min(1.0, moved * 2.0) * (0.12 + share);
        }
    }

    /** What wheel {@code wheel}'s tire reads now. */
    public Reading read(CarEntity car, int wheel) {
        double air = car.climate().air();
        double full = over[wheel];
        double apart = lean[wheel] * Math.min(1.2, full / 45.0);
        double hard = (car.tirePressure() - 1.0) * 14.0 * Math.min(1.0, full / 45.0);
        return new Reading(wheel, air + full + apart / 2.0 - hard / 2.0, air + full + hard / 2.0, air + full - apart / 2.0 - hard / 2.0, full >= WARM && TirePressure.has(car));
    }

    /** For trying things out: as warm as {@code degrees} over the air, having gone round corners as it's lined up now. */
    public void warm(CarEntity car, double degrees) {
        Handling handling = car.handling();
        for (int wheel = 0; wheel < 4; wheel++) {
            Handling.End end = wheel < 2 ? handling.front : handling.back;
            over[wheel] = degrees;
            lean[wheel] = Mth.clamp((end.ideal - end.camber[wheel % 2]) / Math.abs(end.ideal), -1.6, 2.5) * 16.0;
        }
    }
}
