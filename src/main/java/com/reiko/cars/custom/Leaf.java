package com.reiko.cars.custom;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A piece of a car that opens: a door, a headlight that pops up, one fold of a convertible's top, a wing that rises. Everything on
 * it moves with it, paint, glass, lamps and livery (which faces those are is for {@link Leaves} to say), and one leaf can be on another
 * and go where that goes.
 */
public final class Leaf {
    /** What there is on a car to open. Each opens by itself, and may have several leaves that move with it. */
    public enum Opens {
        DOOR_FL, DOOR_FR, DOOR_RL, DOOR_RR,
        /** A convertible's top: 0 with it up, 1 folded away. Its windows are down by the time it's moving. */
        TOP,
        /** Headlights that hide: 0 down in the nose, 1 up. */
        LIGHT_L, LIGHT_R,
        /** An active wing: 0 down on the trunk, 1 up; and how far it's stood on end to brake. */
        WING, FLAP,
        /** The trunk of a car whose sound system's being shown off, with the subwoofer coming up out of it; and how far out its cones are. */
        TRUNK, CONES,
        /** A bus's stop arm: out while people get on and off. */
        STOP_ARM,
        /** An engine doesn't open, but it does move: this is how far it leans on its mounts ({@link EngineRock}). */
        ENGINE,
        /** The hood. */
        HOOD,
        /** Not so much open as gone: an engine's belt, once it's snapped; and its plugs, which in a car can come out one by one, so they're drawn one by one there. */
        BELT, PLUGS,
        /** What shuts a counter, up while it's open for business; and an awning, out while it's camped. See the home package. */
        HATCH, AWNING,
        /** A tent on the roof, once it's pitched; and what slides out over the tailgate. See the expedition package. */
        TENT, DRAWERS,
        /** On a tractor or a combine (see the farm package): how far up its hitch's arms are, what's in front of it, and what's slung under it. */
        HITCH, FRONT_TOOL, DECK,
        /** How far out a combine's auger is; how far round its reel is; and how far open the flap on a stack is. */
        AUGER, REEL, RAIN_CAP,
        /** On what a tractor pulls: how far up out of the ground it is, how far its wings are folded, how far round what turns on it is, and how far open its back is. */
        IMPLEMENT, WINGS, WORKS, GAPE,
        /** On a truck that's a workshop (see the workshop package): its lockers' doors, its parts drawers, its bench down off the tail, and how far up its lights are. */
        LOCKERS, PULLS, BENCH, MAST,
        /** How far round what turns on its compressor is, in turns; and which way its crane's pointing, how high, how far bent at the elbow, all in degrees. */
        SPIN, CRANE_TURN, CRANE_LIFT, CRANE_ELBOW,
        /** How far out its crane's reaching, in pixels; and how far down the legs it stands on then are. */
        CRANE_REACH, CRANE_LEGS;

        public static final Opens[] ALL = values();

        /** The door in {@code slot}, or null if it isn't one. */
        @Nullable
        public static Opens door(@Nullable PartSlot slot) {
            return slot == null || slot.kind != PartKind.DOOR ? null : ALL[slot.ordinal() - PartSlot.DOOR_FL.ordinal()];
        }

        /** Whether it's something on a farm: those go by what's being done with them, and not by a hand on them. */
        public boolean isFarm() {
            return ordinal() >= HITCH.ordinal() && ordinal() <= GAPE.ordinal();
        }

        /** Whether it's something on a truck that's a workshop, that {@link com.reiko.cars.workshop.Workshop} says how far along is. */
        public boolean isShop() {
            return ordinal() >= LOCKERS.ordinal();
        }

        public boolean isDoor() {
            return ordinal() <= DOOR_RR.ordinal();
        }
    }

    /** How far open each of them is, 0 to 1. */
    public interface Openings {
        Openings SHUT = what -> 0.0F;

        float of(Opens what);
    }

    /**
     * How it gets from shut to open: puts how it is {@code open} of the way there into {@code pose}, in the layout's pixels (x to the
     * car's right, y up, z to its back). {@code pose} is as it is when it's shut to begin with.
     */
    public interface Motion {
        void move(float open, Matrix4f pose);
    }

    /** How far a hood goes up, in degrees. */
    public static final float HOOD_UP = 52.0F;

    public final Opens what;
    /** What it's on, or null for the body. */
    @Nullable
    public final Leaf on;
    /** How far open it's out of sight altogether; more than it ever opens if it never is. (What turns goes on and on.) */
    private final float gone;
    /** How far open it has to be before there's anything of it to see. */
    private final float from;
    private final Motion motion;

    /** {@code goes}: whether it's out of sight once it's all the way open. */
    public Leaf(Opens what, @Nullable Leaf on, boolean goes, Motion motion) {
        this(what, on, goes ? 1.0F : Float.MAX_VALUE, motion);
    }

    public Leaf(Opens what, @Nullable Leaf on, float gone, Motion motion) {
        this(what, on, -Float.MAX_VALUE, gone, motion);
    }

    public Leaf(Opens what, @Nullable Leaf on, float from, float gone, Motion motion) {
        this.what = what;
        this.from = from;
        this.on = on;
        this.gone = gone;
        this.motion = motion;
    }

    /** Where it is, from where it's made, in the layout's pixels; null if it can't be seen. */
    @Nullable
    public Matrix4f pose(Openings openings) {
        float open = openings.of(what);
        if (open >= gone || open < from) {
            return null;
        }
        Matrix4f pose = on == null ? new Matrix4f() : on.pose(openings);
        if (pose != null) {
            motion.move(open, pose);
        }
        return pose;
    }

    /** From 0 to 1 as {@code open} goes from {@code a} to {@code b}, setting off and stopping gently. */
    public static float ease(float open, float a, float b) {
        float t = Math.clamp((open - a) / (b - a), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** Turns {@code pose} about a line through {@code at}, the way x, y and z say, by {@code degrees}. */
    public static void turn(Matrix4f pose, float[] at, float degrees, float x, float y, float z) {
        if (degrees != 0.0F) {
            pose.translate(at[0], at[1], at[2]).rotate((float) Math.toRadians(degrees), x, y, z).translate(-at[0], -at[1], -at[2]);
        }
    }
}
