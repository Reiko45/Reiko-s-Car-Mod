package com.reiko.cars.dyno;

import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import java.util.Arrays;
import net.minecraft.nbt.CompoundTag;

/**
 * What a car made on a dyno, from ticking over to its redline: horsepower at the wheels, past the fuel pump, the gearbox and the
 * drivetrain, with the engine as worn as it was. {@code power} is at even steps of the revs, from none; {@code reached} is how many
 * of them it got to before it was stopped, or something broke.
 */
public record DynoRun(String car, float redline, float idle, float[] power, int reached, boolean blew, float engine) {
    public static final int POINTS = 61;
    /** Torque in Nm is this much horsepower, over the revs a minute. */
    private static final float NM = 7121.0F;

    /** What {@code car} makes, as it is now, if nothing breaks. */
    public static DynoRun of(CustomCar car) {
        BuildStats stats = car.stats();
        double worn = car.condition().power() * car.symptoms().power;
        double through = stats.horsepower <= 0.0 ? 0.0 : stats.wheelPower / Math.min(stats.horsepower, stats.passes); // less the drivetrain's share
        float[] power = new float[POINTS];
        for (int i = 0; i < POINTS; i++) {
            double engine = stats.engine.power(stats.engine.redline * i / (POINTS - 1.0)) * worn;
            power[i] = (float) (Math.min(engine, stats.passes) * through);
        }
        return new DynoRun(car.getDisplayName().getString(64), (float) stats.engine.redline, (float) stats.engine.idle, power, POINTS, false,
                (float) (stats.horsepower * worn));
    }

    /** It, stopped at {@code share} of its redline. */
    public DynoRun cut(double share, boolean blew) {
        return new DynoRun(car, redline, idle, power, Math.min(reached, Math.max(1, (int) (share * (POINTS - 1)) + 1)), blew, engine);
    }

    public float rpm(int point) {
        return redline * point / (POINTS - 1);
    }

    /** The first point worth showing: where it ticks over. */
    public int first() {
        return Math.max(1, (int) Math.ceil(idle / redline * (POINTS - 1)));
    }

    public float torque(int point) {
        return point <= 0 ? 0.0F : power[point] * NM / rpm(point);
    }

    /** Where it made the most power, or -1 if it never got going. */
    public int peakPower() {
        int best = -1;
        for (int i = first(); i < reached; i++) {
            if (best < 0 || power[i] > power[best]) {
                best = i;
            }
        }
        return best;
    }

    public int peakTorque() {
        int best = -1;
        for (int i = first(); i < reached; i++) {
            if (best < 0 || torque(i) > torque(best) + 0.01F) {
                best = i;
            }
        }
        return best;
    }

    /** The highest number on it, horsepower or newton meters. */
    public float highest() {
        float most = 0.0F;
        for (int i = first(); i < power.length; i++) {
            most = Math.max(most, Math.max(power[i], torque(i)));
        }
        return most;
    }

    // ---- saved, and sent to clients, in tenths of a horsepower ----

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Car", car);
        tag.putFloat("Redline", redline);
        tag.putFloat("Idle", idle);
        int[] tenths = new int[power.length];
        Arrays.setAll(tenths, i -> Math.round(power[i] * 10.0F));
        tag.putIntArray("Power", tenths);
        tag.putInt("Reached", reached);
        tag.putBoolean("Blew", blew);
        tag.putFloat("Engine", engine);
        return tag;
    }

    /** The one in {@code tag}, or null if there isn't one that makes sense. */
    @org.jetbrains.annotations.Nullable
    static DynoRun load(CompoundTag tag) {
        int[] tenths = tag.getIntArray("Power");
        if (tenths.length != POINTS || !(tag.getFloat("Redline") > 0.0F)) {
            return null;
        }
        float[] power = new float[POINTS];
        for (int i = 0; i < POINTS; i++) {
            power[i] = Math.max(0, tenths[i]) / 10.0F;
        }
        return new DynoRun(tag.getString("Car"), tag.getFloat("Redline"), tag.getFloat("Idle"), power, Math.clamp(tag.getInt("Reached"), 1, POINTS),
                tag.getBoolean("Blew"), tag.getFloat("Engine"));
    }
}
