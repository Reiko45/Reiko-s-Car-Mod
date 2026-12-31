package com.reiko.cars.axles;

import com.reiko.cars.custom.AxleRoom;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.wild.Tracks;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a car has more of than two axles, and which of its wheels turn: what it can do with them, worked out from the parts it's built of. An
 * axle that's still short of a wheel is on the car, and in the way, but it carries nothing.
 */
public final class Axles {
    /** As little as an axle that steers itself can be turned, in degrees, and still go along when a car crabs. */
    private static final double LEAST = 5.0;

    /** Each of them that has both its wheels on, or null; and how far back it is, as a share of the way from the front axle to the back one. */
    private final CustomPart[] on = new CustomPart[AxleRoom.MOST];
    private final double[] along = new double[AxleRoom.MOST];
    /** How many of those there are. */
    public final int count;
    /** How far its back wheels turn when they're told to, in degrees; and whether they all go round as far as they like. */
    public final double turns;
    private final boolean pivots;

    public Axles(FrameKind frame, Build build) {
        float[] at = AxleRoom.places(frame, build);
        int count = 0;
        for (int i = 0; i < at.length; i++) {
            if (!Float.isNaN(at[i]) && build.has(PartSlot.ALL_TIRES.get(4 + 2 * i)) && build.has(PartSlot.ALL_TIRES.get(5 + 2 * i))) {
                on[i] = build.part(PartSlot.EXTRA_AXLES.get(i));
                along[i] = (at[i] - frame.frontAxle) / Math.max(1.0F, frame.rearAxle - frame.frontAxle);
                count++;
            }
        }
        this.count = count;
        CustomPart steering = build.part(PartSlot.STEERING);
        boolean can = steering != null && AxleRoom.suits(frame) && !Tracks.any(build);
        this.turns = can ? steering.stat("crab") : 0.0;
        this.pivots = can && steering.stat("pivots") > 0.0F;
    }

    /** The {@code n}th axle past its second (from 0), if it's there and has its wheels; or null. */
    @Nullable
    public CustomPart get(int n) {
        return on[n];
    }

    /** Whether the {@code n}th of them is turned by the engine, in a car whose {@code back} wheels are. */
    public boolean isDriven(int n, boolean back) {
        return back && on[n] != null && on[n].stat("drives") > 0.0F;
    }

    private static boolean lifts(CustomPart axle) {
        return axle != null && axle.stat("lifts") > 0.0F;
    }

    /** Which of its axles can be picked up off the road, one bit each. */
    public int lifts() {
        int out = 0;
        for (int i = 0; i < on.length; i++) {
            out |= lifts(on[i]) ? 1 << i : 0;
        }
        return out;
    }

    /** The {@code n}th's {@code stat}, if it's on the road: {@code lifted} has a bit for each that's been picked up. */
    private float down(int n, String stat, int lifted) {
        return on[n] == null || (lifted >> n & 1) != 0 ? 0.0F : on[n].stat(stat);
    }

    /** How much of its {@code stat} is up in the air. */
    public double lifted(String stat, int lifted) {
        double out = 0.0;
        for (int i = 0; i < on.length; i++) {
            out += on[i] != null && (lifted >> i & 1) != 0 ? on[i].stat(stat) : 0.0;
        }
        return out;
    }

    /** How much less keenly it turns, for the wheels that are dragged round a corner without being turned: 1 if there are none. */
    public double drags(int lifted) {
        double out = 1.0;
        for (int i = 0; i < on.length; i++) {
            out -= on[i] != null && (lifted >> i & 1) == 0 && on[i].stat("steers") <= 0.0F ? 0.05 : 0.0;
        }
        return out;
    }

    /** The first axle on the road that won't go along with {@code mode}, or null if it can be done. */
    @Nullable
    public CustomPart stops(SteerMode mode, int lifted) {
        for (int i = 0; i < on.length; i++) {
            if (on[i] == null || (lifted >> i & 1) != 0 || mode == SteerMode.ROAD || mode == SteerMode.CIRCLE) {
                continue;
            }
            float steers = on[i].stat("steers");
            if (steers < LEAST || mode.isOnTheSpot() && on[i].stat("trails") > 0.0F) {
                return on[i];
            }
        }
        return null;
    }

    /** Whether it's steered in a way that has {@code mode}, whatever's in the way of it. */
    public boolean has(SteerMode mode) {
        return mode == SteerMode.ROAD || turns > 0.0 && (pivots || !mode.isOnTheSpot());
    }

    /** Whether there's more than one way for its wheels to go. */
    public boolean hasModes() {
        return turns > 0.0;
    }

    /** How far all of its wheels turn together, in degrees: no further than the one that turns the least. */
    public double crabs(int lifted) {
        double out = turns;
        for (int i = 0; i < on.length; i++) {
            float steers = down(i, "steers", lifted);
            out = steers > 0.0F ? Math.min(out, steers) : out;
        }
        return out;
    }

    /** How much sooner it comes round in {@link SteerMode#CIRCLE}, at {@code pace}. */
    public double circles(double pace, int lifted) {
        return 1.0 + 0.036 * turns * Math.max(0.0, 1.0 - pace / SteerMode.CIRCLES) * drags(lifted);
    }

    /**
     * How far round the wheels of the {@code n}th axle past the second are, in radians, for its front ones at {@code front} and its back ones at
     * {@code back}: whatever lets them roll along without being dragged, if they turn that far.
     */
    public float follows(int n, float front, float back) {
        float steers = on[n] == null ? 0.0F : on[n].stat("steers") * Mth.DEG_TO_RAD;
        double across = Mth.lerp(along[n], Math.tan(Mth.clamp(front, -1.2F, 1.2F)), Math.tan(Mth.clamp(back, -1.2F, 1.2F)));
        return Mth.clamp((float) Math.atan(across), -steers, steers);
    }

    /** "6x4", as anybody'd say it: how many wheels it has, and how many of them it drives. */
    public Component wheels(FrameKind frame, boolean front, boolean back) {
        int axles = 2 + count + (frame.places(PartSlot.RIM_RL.id()).size() - 1);
        int driven = (front ? 1 : 0) + (back ? frame.places(PartSlot.RIM_RL.id()).size() : 0);
        for (int i = 0; i < on.length; i++) {
            driven += isDriven(i, back) ? 1 : 0;
        }
        return Component.literal(2 * axles + "x" + 2 * driven);
    }

    /** Whether {@code build} has an axle past its second on it, whether that's of any use yet or not. */
    public static boolean any(Build build) {
        return build.has(PartSlot.EXTRA_AXLE_1) || build.has(PartSlot.EXTRA_AXLE_2);
    }

    /** What's in {@code build} for the axle in {@code slot}. */
    @Nullable
    public static Fitted fitted(Build build, int n) {
        return build.get(PartSlot.EXTRA_AXLES.get(n));
    }
}
