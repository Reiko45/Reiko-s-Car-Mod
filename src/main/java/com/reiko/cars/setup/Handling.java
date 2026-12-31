package com.reiko.cars.setup;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.springs.BikeRide;
import com.reiko.cars.springs.Clicks;
import com.reiko.cars.springs.Tired;
import com.reiko.cars.wild.Tracks;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a car's springs, shocks, sway bars and wheel alignment do to the way it drives, on top of what each of those parts does by itself. A car
 * on suspension that came in one piece, with its wheels as they come, has none of it: every number here that something's multiplied by is
 * exactly 1 then, and the rest are 0.
 *
 * <p>A car leans on its springs in a corner, and takes its tires off square with it. Wheels that lean in a little (negative camber) stand up straight
 * again just as they're needed; and how much is a little depends on how far it leans, so on how stiff it is. Whichever end is the stiffer lets go
 * first: the front, and it pushes on wide (understeer); the back, and its tail comes round (oversteer).
 *
 * <p>Angles are in degrees, stiffness against an ordinary car's springs. Nothing of the world's in here.
 */
public final class Handling {
    /** What a car that weighs as much as the numbers are for does, in kilograms. */
    private static final double ORDINARY = 1300.0;
    /** How far an ordinary car leans, cornering as hard as it can. */
    private static final double LEANS = 5.0;
    /** What the right camber's worth, in a corner. */
    private static final double RIGHT_CAMBER = 0.08;
    /** The least there is left, however badly its wheels are set. */
    private static final double LEAST = 0.55;
    /** The most that shocks that don't suit their springs can cost. */
    private static final double MISMATCHED = 0.08;
    /** How quickly the steering follows the wheel, a tick: what every car's does. */
    private static final float FOLLOWS = 0.3F;
    /** Past this much oversteer, lifting off the gas in a corner brings its tail round. */
    public static final double LIVELY = 0.45;

    /** One end of it. */
    public static final class End {
        /** How stiff its springs are, and what a sway bar adds to that when the car leans. */
        public final double spring;
        public final double bar;
        /** How well its shocks suit its springs: 1 for just right, less for one that goes on bouncing, more for one that's harsh. */
        public final double damped;
        /** How much harder they are to pull apart than to push together, for how they ought to be: 1 for twice as hard, below 0 the other way about. */
        public final double skewed;
        /** Whether its springs and shocks were picked by hand. */
        public final boolean built;
        /** Its wheels, left and right. */
        public final double[] camber;
        public final double[] toe;
        /** The camber that'd suit it best, and how well it holds on round a corner for how near that it is: 1 for wheels that stand up straight. */
        public final double ideal;
        public final double grip;

        private End(double spring, double bar, double damped, double skewed, boolean built, double[] camber, double[] toe, double ideal) {
            this.spring = spring;
            this.bar = bar;
            this.damped = damped;
            this.skewed = skewed;
            this.built = built;
            this.camber = camber;
            this.toe = toe;
            this.ideal = ideal;
            double holds = 0.0;
            for (int side = 0; side < 2; side++) {
                double off = Math.abs((camber[side] - ideal) / ideal);
                double lost = off <= 1.0 ? off * off : 1.0 + 0.9 * (off - 1.0);
                holds += Math.max(LEAST, 1.0 + RIGHT_CAMBER * (1.0 - lost) - 0.012 * toe[side] * toe[side]) / 2.0;
            }
            grip = holds * (1.0 - (built ? mismatch(damped) + 0.03 * Math.min(1.5, Math.max(0.0, Math.abs(skewed) - 0.15)) : 0.0));
        }

        /** One end of a motorcycle: its wheel stands up as straight as the rest of it does. */
        private End(BikeRide.End end) {
            this.spring = end.stiff;
            this.bar = 0.0;
            this.damped = end.damped();
            this.skewed = Math.log(end.rebound / end.squash) / Math.log(2.0);
            this.built = end.built;
            this.camber = new double[2];
            this.toe = new double[2];
            this.ideal = -1.0;
            this.grip = end.grip();
        }
    }

    /** What shocks that are {@code damped} times as strong as their springs want cost it. */
    private static double mismatch(double damped) {
        return MISMATCHED * Math.pow(Math.min(1.0, Math.abs(Math.log(Math.max(0.05, damped))) / Math.log(2.0)), 1.5);
    }

    public final End front;
    public final End back;
    /** How far it leans, cornering as hard as it can, in degrees; and how far it dips its nose, braking as hard. */
    public final double roll;
    public final double dive;
    /** How well it holds on round a corner, and how well when it's only going straight on, stopping or getting away: as shares of what it'd do as it came. */
    public final double cornering;
    public final double straight;
    /** Which end lets go first: -1 for one that only pushes on wide, through 0 for neither, to 1 for one that's always about to spin. */
    public final double balance;
    /** How quickly it answers the wheel, against a car as it came. */
    public final double response;
    /** How well it keeps straight on: 0 as it came, below that and it wanders. */
    public final double steady;
    /** How far it pulls to one side, in degrees a tick: positive to its left. */
    public final double pull;
    /** How fast its tires wear, and how much of its top speed there is left, for the way its wheels are turned. */
    public final double wears;
    public final double rolls;
    /** Degrees more than any other car's its front wheels turn, and how far its back ones do. */
    public final double lock;
    public final double rears;
    /** How much harder than usual the wheel comes back by itself, in a slide. */
    public final double returns;
    /** Whether its body moves on its springs, to look at. */
    public final boolean sways;
    /** How it's set up, for a motorcycle with something to set; null for one without, and for anything else. */
    @Nullable
    public final BikeRide bike;

    /** What a motorcycle has, or anything else that isn't a car on four springs. */
    public static final Handling PLAIN = new Handling(null, Build.EMPTY, ORDINARY);

    /** What {@code build} does, on a car of {@code frame} that weighs {@code mass} kilograms. */
    public static Handling of(FrameKind frame, Build build, double mass) {
        return frame.isMotorcycle() && BikeRide.isSet(build) ? new Handling(new BikeRide(build, mass)) : frame.bike || frame.farm ? PLAIN : new Handling(frame, build, mass);
    }

    private Handling(BikeRide ride) {
        bike = ride;
        front = new End(ride.front);
        back = new End(ride.back);
        roll = 0.0; // (it leans by itself, and the other way)
        dive = ride.dive;
        cornering = Math.max(LEAST, ride.cornering());
        straight = ride.straight();
        response = ride.response();
        steady = ride.steady();
        balance = pull = lock = rears = returns = 0.0;
        wears = rolls = 1.0;
        sways = false; // (a motorcycle's springs are seen to elsewhere: see BodyMotion)
    }

    private Handling(@Nullable FrameKind frame, Build build, double mass) {
        double heavy = Mth.clamp(mass / ORDINARY, 0.5, 2.5);
        Fitted steering = build.get(PartSlot.STEERING);
        double[] bars = bars(build);
        boolean built = isBuilt(build, true) || isBuilt(build, false);
        double kFront = spring(build, true);
        double kBack = spring(build, false);
        roll = Mth.clamp(LEANS * heavy / ((kFront + bars[0] + kBack + bars[1]) / 2.0), 0.5, 9.0);
        dive = Mth.clamp(2.2 * Math.sqrt(heavy) / ((kFront + kBack) / 2.0), 0.4, 4.5);
        front = end(build, true, kFront, bars[0], heavy);
        back = end(build, false, kBack, bars[1], heavy);
        sways = frame != null;
        bike = null;

        double even = (front.grip + back.grip) / 2.0 - 0.3 * Math.abs(front.grip - back.grip);
        cornering = Math.max(LEAST, even);
        double leaning = (sqr(front.camber[0]) + sqr(front.camber[1]) + sqr(back.camber[0]) + sqr(back.camber[1])) / 4.0;
        straight = Math.max(LEAST, 1.0 - 0.003 * leaning);

        // What springs that came in one piece with the rest did to that's in their numbers already.
        double each = (kFront + kBack) / 2.0;
        double atFront = (built ? kFront : each) + bars[0];
        double atBack = (built ? kBack : each) + bars[1];
        double toeFront = (front.toe[0] + front.toe[1]) / 2.0;
        double toeBack = (back.toe[0] + back.toe[1]) / 2.0;
        balance = Mth.clamp(-3.0 * (atFront / (atFront + atBack) - 0.5) + 4.0 * (front.grip - back.grip) - 0.4 * toeBack - 0.2 * toeFront, -1.0, 1.0);

        double caster = frame == null || Tracks.covers(build, 0) ? 0.0 : Alignment.of(build.get(PartSlot.FRONT_SUSPENSION)).casterDegrees() - Alignment.CASTER;
        double ratio = steering == null || frame == null ? 0.0 : steering.setting();
        lock = steering == null ? 0.0 : steering.part().stat("lock");
        rears = steering == null ? 0.0 : steering.part().stat("rears");
        response = Mth.clamp(1.0 - 0.5 * toeFront + (built ? 0.15 * (each - 1.0) : 0.0) + 0.1 * ratio - 0.04 * caster, 0.35, 2.2);
        steady = Mth.clamp(0.8 * toeFront + 1.2 * toeBack + 0.06 * caster - 0.05 * ratio + (rears > 0.0 ? 0.2 : 0.0), -1.5, 1.5);
        returns = Math.max(0.0, 0.06 * caster);
        // A wheel rolls towards the side its top leans to; and one that's turned in more than the other wins.
        pull = 0.03 * (front.camber[0] - front.camber[1]) + 0.12 * (front.toe[1] - front.toe[0]) - 0.12 * (back.toe[1] - back.toe[0]);

        double scrubs = 0.0;
        double worn = 0.0;
        for (End end : new End[] {front, back}) {
            for (int side = 0; side < 2; side++) {
                scrubs += Math.abs(end.toe[side]) / 4.0;
                worn += (0.012 * sqr(end.camber[side]) + 1.2 * sqr(end.toe[side] / 0.5)) / 4.0;
            }
        }
        wears = Math.min(6.0, 1.0 + worn);
        rolls = 1.0 - Math.min(0.05, 0.02 * scrubs);
    }

    private static double sqr(double n) {
        return n * n;
    }

    // ---- what's at each end ----

    private static PartSlot suspension(boolean front) {
        return front ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION;
    }

    /** Whether its suspension at that end is one that takes springs and shocks of its own. */
    public static boolean isBuilt(Build build, boolean front) {
        CustomPart arms = build.part(suspension(front));
        return arms != null && arms.stat("mounts") > 0.0F;
    }

    private static double spring(Build build, boolean front) {
        Fitted springs = build.get(isBuilt(build, front) ? front ? PartSlot.FRONT_SPRINGS : PartSlot.REAR_SPRINGS : suspension(front));
        return springs == null ? 1.0 : springs.part().stat("stiff", 1.0F) * Tired.left(springs);
    }

    /** What its sway bars add at the front, and at the back: how much of that's where is what's set. */
    private static double[] bars(Build build) {
        Fitted bars = build.get(PartSlot.SWAY_BARS);
        if (bars == null) {
            return new double[2];
        }
        double all = bars.part().stat("antiroll");
        int ends = (int) bars.part().stat("ends");
        double back = 0.15 * bars.setting();
        return ends == 1 ? new double[] {all, 0.0} : ends == 2 ? new double[] {0.0, all} : new double[] {all / 2.0 * (1.0 - back), all / 2.0 * (1.0 + back)};
    }

    private End end(Build build, boolean front, double spring, double bar, double heavy) {
        boolean built = isBuilt(build, front);
        double damped = 1.0;
        double skewed = 0.0;
        if (built) {
            Fitted shocks = build.get(front ? PartSlot.FRONT_SHOCKS : PartSlot.REAR_SHOCKS);
            skewed = shocks == null ? 0.0 : skewed(shocks);
            damped = shocks == null ? 0.2 : damping(shocks) / Math.sqrt(spring * heavy);
        }
        // (What's on tracks has no wheels there to line up.)
        Alignment align = Tracks.covers(build, front ? 0 : 2) ? Alignment.FACTORY : Alignment.of(build.get(suspension(front)));
        return new End(spring, bar, damped, skewed, built, new double[] {align.camber(true), align.camber(false)}, new double[] {align.toe(true), align.toe(false)}, -(0.9 + 0.32 * roll));
    }

    /**
     * How hard {@code shocks} are to push, clicked round as they are: a tenth more, or less, a click. For ones that are harder to push than to pull, or the other way about, by
     * more than they should be, it's as if they were that much too weak, or too strong.
     */
    public static double damping(Fitted shocks) {
        return shocks.part().stat("squash") <= 0.0F ? shocks.good("damps") * Math.max(0.1, 1.0 + 0.1 * shocks.setting()) : (Clicks.squash(shocks) + Clicks.rebound(shocks)) / 2.0;
    }

    /** How much harder {@code shocks} are one way than the other: see {@link End#skewed}. */
    private static double skewed(Fitted shocks) {
        return shocks.part().stat("squash") <= 0.0F ? 0.0 : Math.log(Clicks.rebound(shocks) / Clicks.squash(shocks)) / Math.log(2.0);
    }

    // ---- at the wheel ----

    /** How far the steering goes, a tick, of the way to where its driver wants it. */
    public float follows() {
        return response == 1.0 ? FOLLOWS : (float) Math.min(0.85, FOLLOWS * response);
    }

    /** How much of the turn it's asked for it makes at {@code pace}, in blocks a tick, when it goes {@code top}: less, and it's pushing on wide; more, and its tail's helping. */
    public double turns(double pace, double top) {
        double share = Mth.clamp(pace / Math.max(0.05, top), 0.0, 1.0);
        double round = 1.0 + balance * (balance < 0.0 ? 0.3 : 0.12) * share;
        return rears <= 0.0 ? round : round * (1.0 + 0.04 * rears * Math.max(0.0, 1.0 - pace / 0.45));
    }

    /** Whether its tail steps out by itself: turned hard, going fast, with its driver off the gas. */
    public boolean stepsOut(double steering, double pace, double top, boolean gas) {
        return balance > LIVELY && !gas && Math.abs(steering) > 0.85 && pace > (1.05 - 0.5 * balance) * top;
    }

    /** How far it wanders off by itself this tick, at {@code pace}, in degrees: positive to its left. */
    public double wanders(int ticks, double pace) {
        double fast = Mth.clamp((pace - 0.4) / 0.6, 0.0, 1.0);
        return steady >= 0.0 || fast <= 0.0 ? 0.0 : -steady * 0.4 * fast * (Math.sin(ticks * 0.13) * 0.6 + Math.sin(ticks * 0.071 + 1.3) * 0.4);
    }

    /** Where the wheel goes by itself in a slide that's {@code angle} degrees round, with nobody holding it: into the skid, for the caster that's in it. */
    public double catches(double angle) {
        return returns <= 0.0 ? 0.0 : -Math.signum(angle) * Math.min(1.0, Math.abs(angle) / 25.0) * Math.min(1.0, returns * 1.6);
    }

    /** How far its back wheels are turned for each degree the front ones are, at {@code pace}: the other way at a crawl, and the same way flat out. */
    public double rearShare(double pace) {
        return rears <= 0.0 ? 0.0 : rears / 30.0 * Mth.clamp((pace - 0.5) / 0.3, -1.0, 0.6);
    }

    /** Whether it drives any differently from a car that's as it came. */
    public boolean isPlain() {
        return cornering == 1.0 && straight == 1.0 && balance == 0.0 && response == 1.0 && steady == 0.0 && pull == 0.0 && wears == 1.0 && rolls == 1.0 && lock == 0.0 && rears == 0.0;
    }
}
