package com.reiko.cars.dyno;

import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.fuel.Plug;
import java.util.Arrays;
import net.minecraft.nbt.CompoundTag;

/**
 * What a car made on a dyno, from ticking over to its redline: horsepower at the wheels, past the fuel pump, the gearbox and the
 * drivetrain, with the engine as worn as it was. {@code power} is at even steps of the revs, from none; {@code reached} is how many
 * of them it got to before it was stopped, or something broke; {@code knock} is how near to knocking it was at each: over 1, it did; and
 * {@code boost} is the psi there was, with a turbo or a supercharger; and {@code rich} how many steps
 * too rich it ran, with a carburetor or a fuel injection that somebody's built by hand, and is empty with any other. {@code sprayed} is the horsepower there'd have been
 * with its nitrous on, if somebody's built that: the bottle just warm enough, the lines full, and its stages coming in as its controller has them.
 */
public record DynoRun(String car, float redline, float idle, float[] power, float[] knock, float[] boost, float[] rich, float[] sprayed, int reached, boolean blew, float engine) {
    public static final int POINTS = 61;
    /** Torque in Nm is this much horsepower, over the revs a minute. */
    private static final float NM = 7121.0F;
    /** About how many ticks a run takes, from nothing to the redline: that's what a stage that waits, waits for. */
    private static final double TAKES = 130.0;

    /** What {@code car} makes, as it is now, if nothing breaks. */
    public static DynoRun of(CustomCar car) {
        BuildStats stats = car.stats();
        double worn = car.condition().power() * car.symptoms().power;
        double through = stats.horsepower <= 0.0 ? 0.0 : stats.wheelPower / Math.min(stats.horsepower, stats.passes); // less the drivetrain's share
        float[] power = new float[POINTS];
        float[] knock = new float[POINTS];
        float[] boost = new float[POINTS];
        float[] rich = new float[stats.engine.fuel == null ? 0 : POINTS];
        for (int i = 0; i < rich.length; i++) {
            rich[i] = (float) stats.engine.richAt(stats.engine.redline * i / (POINTS - 1.0));
        }
        for (int i = 0; i < POINTS; i++) {
            boost[i] = (float) stats.engine.psiAt(stats.engine.redline * i / (POINTS - 1.0));
            knock[i] = (float) stats.engine.knockAt(stats.engine.redline * i / (POINTS - 1.0));
            double engine = stats.engine.power(stats.engine.redline * i / (POINTS - 1.0)) * worn;
            power[i] = (float) (Math.min(engine, stats.passes) * through);
        }
        float[] sprayed = new float[stats.spray == null || car.nitrous() <= 0.0F ? 0 : POINTS];
        for (int i = 0; i < sprayed.length; i++) {
            double extra = stats.spray.along(i / (POINTS - 1.0), TAKES).horsepower();
            double engine = Math.min(stats.engine.power(stats.engine.redline * i / (POINTS - 1.0)) * worn, stats.passes);
            sprayed[i] = i == 0 ? 0.0F : (float) (Math.min(engine + extra, Math.max(engine, stats.carries)) * through);
        }
        return new DynoRun(car.getDisplayName().getString(64), (float) stats.engine.redline, (float) stats.engine.idle, power, knock, boost, rich, sprayed, POINTS, false,
                (float) (stats.horsepower * worn));
    }

    /** It, stopped at {@code share} of its redline. */
    public DynoRun cut(double share, boolean blew) {
        return new DynoRun(car, redline, idle, power, knock, boost, rich, sprayed, Math.min(reached, Math.max(1, (int) (share * (POINTS - 1)) + 1)), blew, engine);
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

    /** Whether it knocked anywhere, as far as it got. */
    public boolean knocked() {
        for (int i = first(); i < reached; i++) {
            if (knock[i] > 1.0F) {
                return true;
            }
        }
        return false;
    }

    /** The most boost there was, as far as it got: 0 for an engine that breathes for itself. */
    public float mostBoost() {
        float most = 0.0F;
        for (int i = first(); i < reached; i++) {
            most = Math.max(most, boost[i]);
        }
        return most;
    }

    /** The color its plugs would come out at {@code rpm}, or null if nobody's built what feeds it. */
    @org.jetbrains.annotations.Nullable
    public Plug plug(float rpm) {
        return rich.length != POINTS ? null : Plug.of(rich[Math.clamp(Math.round(rpm / redline * (POINTS - 1)), 0, POINTS - 1)]);
    }

    /** The most there'd have been with the nitrous on, as far as it got: 0 without any. */
    public float mostSprayed() {
        float most = 0.0F;
        for (int i = first(); i < Math.min(reached, sprayed.length); i++) {
            most = Math.max(most, sprayed[i]);
        }
        return most;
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
            most = Math.max(most, Math.max(sprayed.length > i ? sprayed[i] : power[i], torque(i)));
        }
        return most;
    }

    // ---- saved, and sent to clients, in tenths of a horsepower ----

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Car", car);
        tag.putFloat("Redline", redline);
        tag.putFloat("Idle", idle);
        int[] tenths = new int[power.length];
        Arrays.setAll(tenths, i -> Math.round(power[i] * 10.0F));
        tag.putIntArray("Power", tenths);
        int[] hundredths = new int[knock.length];
        Arrays.setAll(hundredths, i -> Math.round(knock[i] * 100.0F));
        tag.putIntArray("Knock", hundredths);
        int[] pounds = new int[boost.length];
        Arrays.setAll(pounds, i -> Math.round(boost[i] * 10.0F));
        tag.putIntArray("Boost", pounds);
        if (rich.length > 0) {
            int[] steps = new int[rich.length];
            Arrays.setAll(steps, i -> Math.round(rich[i] * 10.0F));
            tag.putIntArray("Rich", steps);
        }
        if (sprayed.length > 0) {
            int[] with = new int[sprayed.length];
            Arrays.setAll(with, i -> Math.round(sprayed[i] * 10.0F));
            tag.putIntArray("Sprayed", with);
        }
        tag.putInt("Reached", reached);
        tag.putBoolean("Blew", blew);
        tag.putFloat("Engine", engine);
        return tag;
    }

    /** The one in {@code tag}, or null if there isn't one that makes sense. */
    @org.jetbrains.annotations.Nullable
    public static DynoRun load(CompoundTag tag) {
        int[] tenths = tag.getIntArray("Power");
        if (tenths.length != POINTS || !(tag.getFloat("Redline") > 0.0F)) {
            return null;
        }
        int[] hundredths = tag.getIntArray("Knock"); // (there's none in one from an older version)
        int[] pounds = tag.getIntArray("Boost"); // (nor any of that)
        int[] steps = tag.getIntArray("Rich");
        float[] rich = new float[steps.length == POINTS ? POINTS : 0];
        for (int i = 0; i < rich.length; i++) {
            rich[i] = steps[i] / 10.0F;
        }
        int[] with = tag.getIntArray("Sprayed");
        float[] sprayed = new float[with.length == POINTS ? POINTS : 0];
        for (int i = 0; i < sprayed.length; i++) {
            sprayed[i] = Math.max(0, with[i]) / 10.0F;
        }
        float[] power = new float[POINTS];
        float[] knock = new float[POINTS];
        float[] boost = new float[POINTS];
        for (int i = 0; i < POINTS; i++) {
            boost[i] = pounds.length == POINTS ? Math.max(0, pounds[i]) / 10.0F : 0.0F;
            knock[i] = hundredths.length == POINTS ? hundredths[i] / 100.0F : 0.0F;
            power[i] = Math.max(0, tenths[i]) / 10.0F;
        }
        return new DynoRun(tag.getString("Car"), tag.getFloat("Redline"), tag.getFloat("Idle"), power, knock, boost, rich, sprayed, Math.clamp(tag.getInt("Reached"), 1, POINTS),
                tag.getBoolean("Blew"), tag.getFloat("Engine"));
    }
}
