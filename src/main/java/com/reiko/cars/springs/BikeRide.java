package com.reiko.cars.springs;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.setup.Handling;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How a motorcycle's set up, at each end that has something to set: how far it sits down into its travel with somebody on it, how well its oil suits its springs, and which end is
 * the higher for all that. An end on what came in one piece isn't in it: that rides the way it always has.
 *
 * <p>Nearly everybody who does this for a living starts at the same place: a third of the way down, or a little less. Any deeper and it's got nowhere left to go over a bump;
 * any less and it can't reach down into a dip.
 */
public final class BikeRide {
    /** What an ordinary one weighs, and whoever's on it, in kilograms. */
    private static final double ORDINARY = 200.0;
    private static final double RIDER = 75.0;
    /** How far down into its travel it ought to be, how far off that is near enough, and how far off is no good at all. */
    public static final double SAG = 0.30;
    private static final double NEAR = 0.045;
    private static final double FAR = 0.17;
    /** From one axle to the other, in millimeters. */
    private static final double BASE = 1420.0;
    /** What each end that's just right is worth in a corner. */
    private static final double RIGHT = 0.045;

    /** One end of it. */
    public static final class End {
        /** Whether there's anything there to set. The rest is only for one that has: how stiff its springs are, how far it goes, in millimeters, and how much of that it's down by, 0 to 1. */
        public final boolean built;
        public final double stiff;
        public final double travel;
        public final double sag;
        /** How hard its oil is on the way in and on the way out, against what its springs want: 1 for just right. */
        public final double squash;
        public final double rebound;
        /** How good all of that is: 1 for just right, 0 for no better than what comes in one piece, and down to -2. */
        public final double good;

        private End(boolean built, double stiff, double travel, double sag, double squash, double rebound) {
            this.built = built;
            this.stiff = stiff;
            this.travel = travel;
            this.sag = sag;
            this.squash = squash;
            this.rebound = rebound;
            double off = Math.max(0.0, Math.abs(sag - SAG) - NEAR) / (FAR - NEAR);
            double wrong = Math.abs(log2((squash + rebound) / 2.0)) / 0.7;
            double lopsided = Math.abs(log2(rebound / squash));
            this.good = built ? Mth.clamp(1.0 - off * off - wrong * wrong - lopsided * lopsided, -2.0, 1.0) : 0.0;
        }

        /** How well its oil suits its springs, both ways together. */
        public double damped() {
            return (squash + rebound) / 2.0;
        }

        /** How well it holds on, for all that. */
        public double grip() {
            return 1.0 + RIGHT * good;
        }

        /** What's the most wrong with it, as the end of a language key; "good" for nothing much. */
        public String verdict() {
            double off = sag - SAG;
            if (Math.abs(off) > NEAR + 0.4 * (FAR - NEAR)) {
                return off > 0.0 ? "low" : "high";
            }
            double way = log2(damped());
            double lopsided = log2(rebound / squash);
            if (Math.abs(lopsided) > 0.45 && Math.abs(lopsided) > Math.abs(way)) {
                return lopsided > 0.0 ? "packs" : "kicks";
            }
            return Math.abs(way) > 0.35 ? way > 0.0 ? "harsh" : "bounces" : "good";
        }
    }

    public final End front;
    public final End back;
    /** How far its nose is down from where it'd be, set up right, in degrees: that has it turn in quicker, and shake its head sooner. */
    public final double steeper;
    /** How far its nose dips on the brakes, in degrees. */
    public final double dive;

    /** Whether there's anything to set at either end of {@code build}. */
    public static boolean isSet(Build build) {
        return Handling.isBuilt(build, false) || isFork(build.part(PartSlot.FRONT_SUSPENSION));
    }

    private static boolean isFork(@Nullable CustomPart part) {
        return part != null && part.isBike() && part.stat("stiff") > 0.0F;
    }

    public BikeRide(Build build, double mass) {
        double atFront = (mass * 0.48 + RIDER * 0.35) / (ORDINARY * 0.48 + RIDER * 0.35);
        double atBack = (mass * 0.52 + RIDER * 0.65) / (ORDINARY * 0.52 + RIDER * 0.65);
        Fitted fork = build.get(PartSlot.FRONT_SUSPENSION);
        front = fork == null || !isFork(fork.part()) ? new End(false, 1.0, 140.0, SAG, 1.0, 1.0) : end(fork, atFront, 140.0F + 90.0F * fork.part().stat("lift"));
        Fitted shocks = build.get(PartSlot.REAR_SHOCKS);
        back = !Handling.isBuilt(build, false) ? new End(false, 1.0, 120.0, SAG, 1.0, 1.0)
                : shocks == null ? new End(true, 0.2, 120.0, 1.0, 0.2, 0.2) : end(shocks, atBack, 120.0F + 30.0F * shocks.part().stat("lift"));
        double low = (front.sag - SAG) * front.travel - (back.sag - SAG) * back.travel;
        steeper = Math.toDegrees(Math.atan(low / BASE));
        dive = Mth.clamp(2.4 * atFront / (front.stiff * (0.7 + 0.3 * front.squash)), 0.6, 5.0);
    }

    private static End end(Fitted fitted, double load, float travel) {
        double stiff = Math.max(0.1, fitted.part().stat("stiff", 1.0F));
        double wants = Math.sqrt(stiff * load);
        double sag = SAG * load / stiff - Clicks.UNSAGS * Clicks.of(fitted).preload();
        return new End(true, stiff, travel, Mth.clamp(sag, 0.02, 1.0), Clicks.squash(fitted) / wants, Clicks.rebound(fitted) / wants);
    }

    static double log2(double of) {
        return Math.log(Math.max(0.01, of)) / Math.log(2.0);
    }

    // ---- what it comes to ----

    public double cornering() {
        return (front.grip() + back.grip()) / 2.0 - 0.3 * Math.abs(front.grip() - back.grip());
    }

    /** One that dives on its nose has its back wheel in the air when it should be stopping. */
    public double straight() {
        return 1.0 - 0.012 * Math.max(0.0, dive - 2.6);
    }

    public double response() {
        return Mth.clamp(1.0 + 0.045 * steeper, 0.75, 1.3);
    }

    /** Below 0, it weaves: too steep in front, or bouncing. */
    public double steady() {
        double loose = Math.max(0.0, 0.6 - Math.min(front.damped(), back.damped()));
        return Mth.clamp(-0.07 * Math.max(0.0, steeper - 1.0) - 1.1 * loose, -1.2, 0.0);
    }
}
