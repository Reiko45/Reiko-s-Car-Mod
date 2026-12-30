package com.reiko.cars.brakes;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How a car's brakes share the work, and what comes of it. A car throws its weight on its front wheels when it stops, so those can do most of it:
 * ask too much of them and they lock, and it goes straight on; ask too much of the back ones and its tail comes round. Best is for each end to do as much as
 * there's weight on it for. Which that is comes from where the car's heavy, and how hard the road lets it stop: in the wet, the back can do more.
 *
 * <p>A car whose brakes all came ready made, with nothing to set their balance, minds none of this, and everything here that something's
 * multiplied by is exactly 1 for it. Nothing of the world's in here.
 */
public final class Stopping {
    /** How much of its weight goes forward, stopping as hard as a dry road lets it, as a share of all of it. */
    private static final double DIVES = 0.08;
    /** What the best balance there is gets out of the same brakes, and the least there is left of them with the worst. */
    public static final double BEST = 1.08;
    private static final double LEAST = 0.7;
    /** How far out it can be before anything locks, on brakes that are as strong as most. */
    private static final double FORGIVES = 0.075;
    /** What one step of whatever sets the balance is, as a share of all the stopping. */
    public static final double STEP = 0.01;

    /** Front left, front right, rear left, rear right. */
    public final List<Disc> discs;
    /** Whether anybody's had a hand in it: a brake they've made, or something to set them with. */
    public final boolean own;
    /** How much of the stopping the front does with nothing done about it, and with that. */
    public final double plainFront;
    public final double front;
    /** How much of the car's weight is on its front wheels, standing still. */
    public final double weight;
    /** How strong all of it is, against four ordinary discs. */
    public final double strength;
    /** How fast their pads wear, all together, against ordinary ones. */
    public final double wears;
    /** Whether there's something in it that lets go of a wheel before it locks. */
    public final boolean antilock;

    public Stopping(FrameKind frame, Build build) {
        double[] force = new double[4];
        double ahead = 0.0;
        double behind = 0.0;
        boolean own = false;
        for (int i = 0; i < 4; i++) {
            Fitted brake = build.get(PartSlot.BRAKES.get(i));
            force[i] = brake == null ? 0.0 : brake.good("brake") * (i < 2 || frame.single ? 0.3 : 0.2);
            own |= brake != null && brake.part().design() instanceof BrakeDesign;
            if (i < 2) {
                ahead += force[i];
            } else {
                behind += force[i];
            }
        }
        Fitted control = build.get(PartSlot.BRAKE_BALANCE);
        strength = ahead + behind;
        plainFront = strength <= 0.0 ? 0.5 : ahead / strength;
        // (There's nothing to share out with brakes at only one end.)
        front = control == null || ahead <= 0.0 || behind <= 0.0 ? plainFront : Mth.clamp(plainFront + control.setting() * STEP, 0.1, 0.95);
        antilock = control != null && control.part().stat("antilock") > 0.0F;
        weight = heavyAhead(frame, build);
        this.own = (own || control != null) && !frame.bike && !frame.farm;
        Disc[] discs = new Disc[4];
        double wears = 0.0;
        for (int i = 0; i < 4; i++) {
            double end = i < 2 ? ahead : behind;
            discs[i] = Disc.of(build.get(PartSlot.BRAKES.get(i)), build.get(PartSlot.RIMS.get(i)), end <= 0.0 ? 0.0F : (float) (force[i] / end * (i < 2 ? front : 1.0 - front)));
            wears += discs[i].force() * (discs[i].design() == null ? 1.0 : discs[i].design().wears());
        }
        this.wears = this.own && strength > 0.0 ? wears : 1.0;
        this.discs = List.of(discs);
    }

    /** What sets the balance on {@code build}, if it has anything that does. */
    @Nullable
    public static CustomPart control(Build build) {
        return build.part(PartSlot.BRAKE_BALANCE);
    }

    /** How much of the weight's on the front wheels: from where each part is between the two axles, with the frame itself, and whoever's in it, a little behind the middle. */
    private static double heavyAhead(FrameKind frame, Build build) {
        double apart = frame.rearAxle - frame.frontAxle;
        if (Math.abs(apart) < 1.0) {
            return 0.5;
        }
        double all = frame.mass + 80.0;
        double ahead = all * 0.45;
        for (PartSlot slot : build.slots()) {
            Fitted fitted = build.get(slot);
            List<FrameKind.Place> places = frame.places(slot.id());
            double at = 0.0;
            for (FrameKind.Place place : places) {
                at += place.z() / places.size();
            }
            double share = places.isEmpty() ? 0.5 : (frame.rearAxle - at) / apart;
            all += fitted.mass();
            ahead += fitted.mass() * Mth.clamp(share, -0.3, 1.3);
        }
        return Mth.clamp(ahead / all, 0.25, 0.75);
    }

    /** How much of the stopping the front ought to do, on a road with {@code grip} (1 for a dry one). */
    public double wants(double grip) {
        return Mth.clamp(weight + DIVES * Mth.clamp(grip, 0.0, 1.0), 0.2, 0.9);
    }

    /** How much of it the front's doing with its discs as hot as {@code heat} says, or as they'd be at their best if that's null. */
    public double front(@Nullable float[] heat, boolean wet) {
        if (heat == null || strength <= 0.0) {
            return front;
        }
        double ahead = 0.0;
        double all = 0.0;
        for (int i = 0; i < 4; i++) {
            double does = discs.get(i).force() * discs.get(i).bites(heat[i], wet);
            all += does;
            ahead += i < 2 ? does : 0.0;
        }
        return all <= 0.0 ? front : ahead / all;
    }

    /** How well they bite, all of them together, against how they do at their best; and with nothing said about their balance. */
    public double bites(float[] heat, boolean wet) {
        if (!own || strength <= 0.0) {
            return 1.0;
        }
        double all = 0.0;
        for (int i = 0; i < 4; i++) {
            all += discs.get(i).force() * discs.get(i).bites(heat[i], wet);
        }
        return all;
    }

    /** What the front doing {@code front} of it is worth, on a road with {@code grip}. */
    public double balance(double front, double grip) {
        if (!own) {
            return 1.0;
        }
        double off = Math.abs(front - wants(grip));
        return Math.max(LEAST, BEST - 1.35 * Math.max(0.0, off - 0.015));
    }

    /** Which wheels lock if the pedal's held down: 1 the front ones, -1 the back ones, 0 none. */
    public int locks(double front, double grip) {
        if (!own || antilock) {
            return 0;
        }
        double off = front - wants(grip);
        double forgives = FORGIVES / Mth.clamp(strength, 0.7, 1.6) * (0.5 + 0.5 * Mth.clamp(grip, 0.0, 1.0));
        return off > forgives ? 1 : off < -forgives ? -1 : 0;
    }

    /** How many steps from where it's set would be right on a road with {@code grip}: more to the front, or less. */
    public int stepsOff(double grip) {
        return (int) Math.round((wants(grip) - front) / STEP);
    }
}
