package com.reiko.cars.drift;

/**
 * A car going sideways. As long as its tires hold, a car goes where it's pointed, and none of this is used. Locking its back wheels with
 * the handbrake in a turn (or dropping the clutch with the revs up) breaks them loose, and then it goes on the way it was going while
 * its driver turns it: into the slide for more of an angle, out of it for less, with the gas down to keep it going. It's over once it's
 * going the way it's pointed again.
 *
 * <p>The driver's own client works it out, as it does the rest of their driving. Speeds are in blocks a tick, turns and angles in degrees,
 * positive to the left. (Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class Slide {
    /** The wheels the engine turns: they're what keeps a slide going, or pulls a car out of one. */
    public enum Drive {
        /** How far it goes round held into a slide with the gas down, how fast it straightens up by itself, and how much of its speed it keeps. */
        FRONT(28.0, 0.070, 0.50), REAR(58.0, 0.012, 0.78), ALL(44.0, 0.028, 0.76),
        /** A motorcycle: only the back wheel, and there's no hanging it out as far. */
        BIKE(34.0, 0.035, 0.75);

        final double limit;
        final double straightens;
        final double keeps;

        Drive(double limit, double straightens, double keeps) {
            this.limit = limit;
            this.straightens = straightens;
            this.keeps = keeps;
        }

        /** Whether the engine turns its front wheels, and its back ones. */
        public boolean front() {
            return this == FRONT || this == ALL;
        }

        public boolean rear() {
            return this != FRONT;
        }
    }

    /**
     * What there is to slide with this tick.
     *
     * @param steer the wheel: -1 full right to 1 full left
     * @param rate how sharply it turns at full lock at this speed, in degrees
     * @param hold how much speed sideways its tires take off
     * @param gain speed the engine puts on, along the way it's pointed (see {@link #pull})
     * @param drag speed its brakes and the road take off, whichever way it's going
     * @param lock degrees further than any other car's its front wheels turn, to hold more of an angle
     */
    public record Forces(double steer, double rate, double hold, double gain, double drag, boolean gas, boolean handbrake, double lock) {
        public Forces(double steer, double rate, double hold, double gain, double drag, boolean gas, boolean handbrake) {
            this(steer, rate, hold, gain, drag, gas, handbrake, 0.0);
        }
    }

    /** What {@code gain} an engine that'd put on that much gripping puts on sliding, at {@code pace} of its top speed: a slide's held a good way under that. */
    public static double pull(double gain, double pace) {
        return gain * 1.3 * Math.max(0.0, 1.0 - pace);
    }

    /** Slower than this, its tires hold whatever's done to them. */
    public static final double SLOWEST = 0.22;
    /** How far round it goes with the back wheels locked: past {@link #SPUN}, it's facing the wrong way. */
    private static final double LOCKED = 170.0;
    private static final double COASTING = 30.0;
    /** How much harder it turns with them locked. */
    public static final double YANK = 1.7;
    public static final double SPUN = 100.0;
    /** The most a motorcycle's back wheel comes round, whatever's done to it. */
    private static final double BIKE_LOCKED = 46.0;
    /** Lined up this well for this long, its tires take hold again. */
    private static final double LINED_UP = 5.0;
    private static final int SETTLES = 3;

    private boolean loose;
    /** How fast it's turning, in degrees a tick, and how fast the way it's going is. */
    private double spin;
    private double bend;
    private double angle;
    private int settled;
    private int since;

    private float yaw;
    private double vx;
    private double vz;

    /** Whether its tires have let go. */
    public boolean isLoose() {
        return loose;
    }

    /** How far round it is from the way it's going, in degrees: positive with its nose to the left of it. */
    public double angle() {
        return loose ? angle : 0.0;
    }

    public double spin() {
        return spin;
    }

    /** Lets go of the road, turning at {@code spin} degrees a tick. */
    public void breakLoose(double spin) {
        if (!loose) {
            loose = true;
            this.spin = spin;
            bend = spin;
            angle = 0.0;
            settled = since = 0;
        }
    }

    /** Its tires take hold (or it's stopped, or off the ground for good). */
    public void grip() {
        loose = false;
        angle = bend = 0.0;
        settled = 0;
    }

    /** One tick of it, pointed at {@code yaw} (the game's degrees, which go up to the right) and going ({@code vx}, {@code vz}). */
    public void tick(float yaw, double vx, double vz, Drive drive, Forces by) {
        since++;
        double pace = Math.hypot(vx, vz);
        turn(drive, by, pace);
        this.yaw = (float) (yaw - spin);
        slide(vx, vz, drive, by);
        double after = Math.hypot(this.vx, this.vz);
        // (Going backwards after a spin counts as lined up, too.)
        double off = Math.min(Math.abs(angle), 180.0 - Math.abs(angle));
        settled = !by.handbrake && off < LINED_UP && Math.abs(spin - bend) < 1.6 ? settled + 1 : 0;
        if (settled >= SETTLES || after < 0.08) {
            grip();
        }
    }

    private void turn(Drive drive, Forces by, double pace) {
        double limit = drive == Drive.BIKE ? by.handbrake ? BIKE_LOCKED : drive.limit
                : by.handbrake ? LOCKED : by.gas ? drive.limit + by.lock * 0.7 : Math.min(COASTING, drive.limit) + by.lock * 0.4;
        boolean into = angle == 0.0 || by.steer * angle > 0.0;
        double wheel = by.steer * by.rate * (by.handbrake ? YANK : 1.25);
        if (into) {
            // More and more of the lock goes on holding it there, the further round it is; past what it can hold, it's coming back.
            wheel *= Math.max(-0.5, 1.0 - Math.abs(angle) / limit);
        }
        double straightens = by.handbrake ? 0.0 : by.gas ? drive.straightens : Math.max(0.08, drive.straightens);
        double to = wheel - Math.max(-90.0, Math.min(90.0, angle)) * straightens + (by.handbrake ? 0.6 : 1.0) * bend;
        spin += (to - spin) * 0.35;
    }

    private void slide(double wasX, double wasZ, Drive drive, Forces by) {
        double was = Math.toDegrees(Math.atan2(wasZ, wasX));
        double radians = Math.toRadians(yaw);
        double fx = -Math.sin(radians);
        double fz = Math.cos(radians);
        double ahead = wasX * fx + wasZ * fz + by.gain;
        double side = wasX * fz - wasZ * fx; // to its left
        double pace = Math.hypot(ahead, side);
        double round = Math.abs(Math.toDegrees(Math.atan2(side, Math.abs(ahead))));
        // Its tires drag it round to the way it's pointed: harder, the further off that it is.
        double hold = by.hold * (0.5 + 0.5 * Math.min(1.0, round / 40.0)) * (by.handbrake ? 0.6 : 1.0);
        double left = side > 0.0 ? Math.max(0.0, side - hold) : Math.min(0.0, side + hold);
        // With the wheels turning, most of the speed that costs goes back in the way it's pointed.
        double kept = Math.sqrt(Math.max(0.0, pace * pace - left * left));
        double share = by.gas && !by.handbrake && ahead > 0.0 ? drive.keeps : 0.15;
        double on = ahead + (Math.copySign(Math.max(kept, Math.abs(ahead)), ahead) - ahead) * share;
        double total = Math.hypot(on, left);
        double slower = total < 1.0E-9 ? 0.0 : Math.max(0.0, total - by.drag) / total;
        on *= slower;
        left *= slower;
        vx = fx * on + fz * left;
        vz = fz * on - fx * left;
        angle = total < 1.0E-6 ? 0.0 : Math.toDegrees(Math.atan2(-left, on));
        double way = Math.toDegrees(Math.atan2(vz, vx));
        double turned = -(((way - was) % 360.0 + 540.0) % 360.0 - 180.0);
        bend += (turned - bend) * 0.5;
    }

    // ---- where that leaves it ----

    public float yaw() {
        return yaw;
    }

    public double vx() {
        return vx;
    }

    public double vz() {
        return vz;
    }

    /** Ticks since its tires let go. */
    public int since() {
        return since;
    }
}
