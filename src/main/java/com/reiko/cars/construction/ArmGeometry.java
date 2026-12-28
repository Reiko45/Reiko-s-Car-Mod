package com.reiko.cars.construction;

import com.reiko.cars.car.CarType;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Where the parts of a construction machine's arm go. It's all worked out in the upright plane the arm moves in, in
 * model pixels (16 to a block): {@code out} is how far in front of the middle of the machine, {@code up} how far above
 * the ground, and angles are in radians up from level. The game works out where the teeth and the hook are from the
 * same numbers that pose the model, so what you see is what digs.
 *
 * <p>The sizes here are the models' ({@code tools/models/machines.py}); change both together.
 */
public final class ArmGeometry {
    /** Where a part turns, and the way it points. */
    public record Joint(double out, double up, double angle) {
        /** The point {@code along} this part from where it turns, and {@code off} square to it (upward, for a level part). */
        public Joint at(double along, double off) {
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            return new Joint(out + along * cos - off * sin, up + along * sin + off * cos, angle);
        }

        /** This point, for a part that points from it toward {@code to}. */
        public Joint toward(Joint to) {
            return new Joint(out, up, Math.atan2(to.up - up, to.out - out));
        }

        public double distance(Joint to) {
            return Math.hypot(to.out - out, to.up - up);
        }
    }

    private ArmGeometry() {
    }

    // ---- the excavator: a boom, a stick and a bucket that digs back toward the cab ----

    /** The excavator's arm: the boom from its foot, the stick from the boom's end, and the bucket from the stick's. */
    public record Digger(Joint boom, Joint stick, Joint bucket) {
    }

    public static final double BOOM_FOOT_OUT = 12.0;
    public static final double BOOM_FOOT_UP = 29.0;
    public static final double BOOM = 78.0;
    public static final double STICK = 48.0;
    /** The stick's end above the bucket's teeth, and in front of them, while it digs. */
    public static final double WRIST_UP = 17.0;
    public static final double WRIST_OUT = 3.0;

    /**
     * The excavator's arm with its teeth {@code reach} blocks out and {@code height} up. {@code curl} is how the
     * bucket's turned: 1 rolled up to carry, 0 teeth down to dig, -1 tipped out.
     */
    public static Digger digger(double reach, double height, double curl) {
        double out = reach * 16.0 + WRIST_OUT - BOOM_FOOT_OUT;
        double up = height * 16.0 + WRIST_UP - BOOM_FOOT_UP;
        double distance = Mth.clamp(Math.hypot(out, up), BOOM - STICK + 1.0, BOOM + STICK - 0.5);
        double line = Math.atan2(up, out);
        double lift = Math.acos(Mth.clamp((BOOM * BOOM + distance * distance - STICK * STICK) / (2.0 * BOOM * distance), -1.0, 1.0));
        Joint boom = new Joint(BOOM_FOOT_OUT, BOOM_FOOT_UP, line + lift);
        Joint elbow = boom.at(BOOM, 0.0);
        Joint wrist = new Joint(BOOM_FOOT_OUT + distance * Math.cos(line), BOOM_FOOT_UP + distance * Math.sin(line), 0.0);
        Joint stick = elbow.toward(wrist);
        return new Digger(boom, stick, new Joint(wrist.out, wrist.up, Math.toRadians(-100.0 - 85.0 * curl)));
    }

    // ---- the wheel loader: a pair of arms and a wide bucket in front ----

    /** The loader's arms from their pivot, and the bucket from their end. */
    public record Loader(Joint arms, Joint bucket) {
    }

    public static final double LOADER_PIVOT_OUT = 14.0;
    public static final double LOADER_PIVOT_UP = 38.0;
    public static final double LOADER_ARMS = 45.0;
    /** The bucket's pivot above its floor. */
    public static final double LOADER_BUCKET_UP = 6.0;
    /** How far in front of its pivot the bucket's lip is. */
    public static final double LOADER_LIP = 23.0;

    /** The loader's arms with the bucket's floor {@code height} blocks off the ground; {@code curl}: 1 rolled back to carry, 0 flat, -1 tipped out. */
    public static Loader loader(double height, double curl) {
        double angle = Math.asin(Mth.clamp((height * 16.0 + LOADER_BUCKET_UP - LOADER_PIVOT_UP) / LOADER_ARMS, -0.95, 0.95));
        Joint arms = new Joint(LOADER_PIVOT_OUT, LOADER_PIVOT_UP, angle);
        Joint end = arms.at(LOADER_ARMS, 0.0);
        return new Loader(arms, new Joint(end.out, end.up, Math.toRadians(curl > 0.0 ? 42.0 * curl : 52.0 * curl)));
    }

    // ---- the bulldozer: a blade on two push arms ----

    public static final double BLADE_PIVOT_OUT = -2.0;
    public static final double BLADE_PIVOT_UP = 10.0;
    /** From the push arms' pivot out to the blade. */
    public static final double BLADE_ARMS = 45.0;

    /** The blade's push arms, with the blade's edge {@code height} blocks off the ground. */
    public static Joint blade(double height) {
        return new Joint(BLADE_PIVOT_OUT, BLADE_PIVOT_UP, Math.asin(Mth.clamp(height * 16.0 / BLADE_ARMS, -0.6, 0.6)));
    }

    // ---- the crane: a boom that lifts and slides out, and a hook on a cable ----

    /** The crane's boom from its foot, how long it is, and its tip, which the cable hangs from. */
    public record Crane(Joint boom, double length, Joint tip) {
    }

    public static final double CRANE_FOOT_OUT = -16.0;
    public static final double CRANE_FOOT_UP = 46.0;
    /** The boom's length with every section in, and with every section out. */
    public static final double CRANE_SHORT = 88.0;
    public static final double CRANE_LONG = 316.0;
    /** The cable is never shorter than this. */
    public static final double CRANE_CABLE = 9.0;

    /**
     * The crane's boom with its hook {@code reach} blocks out and {@code height} up; {@code set} is 1 when it's set up
     * for lifting and 0 folded down for the road.
     */
    public static Crane crane(double reach, double height, double set) {
        double out = Math.max(reach * 16.0 - CRANE_FOOT_OUT, 20.0);
        double hook = height * 16.0 + CRANE_CABLE;
        // Up at least 30 degrees when it's working, so there's cable to swing the load on; and as steep as it has to be
        // to stay above the hook, or not to be shorter than it can be.
        double up = Math.max(hook, CRANE_FOOT_UP + out * Math.tan(Math.toRadians(1.0 + 34.0 * set))) - CRANE_FOOT_UP;
        double least = out < CRANE_SHORT ? Math.sqrt(CRANE_SHORT * CRANE_SHORT - out * out) : 0.0;
        double most = out < CRANE_LONG ? Math.sqrt(CRANE_LONG * CRANE_LONG - out * out) : 0.0;
        up = Math.max(least, Math.min(up, most));
        Joint boom = new Joint(CRANE_FOOT_OUT, CRANE_FOOT_UP, Math.atan2(up, out));
        double length = Mth.clamp(Math.hypot(out, up), CRANE_SHORT, CRANE_LONG);
        return new Crane(boom, length, boom.at(length, 0.0));
    }

    // ---- how far each can reach ----

    /**
     * The nearest the arm can get to a point: {@code x} is how far round it has to swing, in degrees, {@code y} how far
     * out and {@code z} how far up, in blocks.
     */
    public static Vector3f clamp(CarType type, float swing, float reach, float height) {
        if (type == CarType.EXCAVATOR) {
            float out = Mth.clamp(reach, 3.2F, 8.4F);
            float up = Mth.clamp(height, -6.0F, 7.0F);
            // Pulled in along the line from the boom's foot, if it's too far for the arm.
            double dx = out * 16.0 + WRIST_OUT - BOOM_FOOT_OUT;
            double dy = up * 16.0 + WRIST_UP - BOOM_FOOT_UP;
            double most = BOOM + STICK - 1.0;
            double distance = Math.hypot(dx, dy);
            if (distance > most) {
                dy = Mth.clamp(dy, -most * 0.96, most * 0.96);
                dx = Math.sqrt(Math.max(0.0, most * most - dy * dy));
                out = (float) ((dx + BOOM_FOOT_OUT - WRIST_OUT) / 16.0);
                up = (float) ((dy + BOOM_FOOT_UP - WRIST_UP) / 16.0);
            }
            return new Vector3f(swing, out, up);
        }
        if (type == CarType.CRANE) {
            float out = Mth.clamp(reach, 3.6F, 17.0F);
            double dx = out * 16.0 - CRANE_FOOT_OUT;
            double most = (CRANE_FOOT_UP + Math.sqrt(CRANE_LONG * CRANE_LONG - dx * dx) - CRANE_CABLE) / 16.0;
            return new Vector3f(swing, out, (float) Mth.clamp(height, -24.0, most));
        }
        return new Vector3f(0.0F, 0.0F, height);
    }
}
