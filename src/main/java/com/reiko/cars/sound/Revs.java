package com.reiko.cars.sound;

/**
 * How fast an engine's turning, for the sound of it: in a car that shifts itself, nothing else in the game needs to know. It's guessed
 * from how fast the car's going and whether it's gaining speed, the way it'd be in one with that many gears.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class Revs {
    /**
     * What it's in: the revs a minute it ticks over at and the most it turns; how many gears there are (1 for a belt that's always in
     * the right one); how fast it goes at the redline in top gear, in blocks a tick; how eagerly it picks up, 1 for an ordinary engine; and
     * how fast each of its gears is against that, or null for gears that step up evenly (see {@link com.reiko.cars.custom.Gearbox.Box}).
     */
    public record Car(double idle, double redline, int gears, double topGear, double eager, double[] steps) {
        public Car(double idle, double redline, int gears, double topGear, double eager) {
            this(idle, redline, gears, topGear, eager, null);
        }
    }

    /** Coming to a stop, it's going too slowly for the lowest gear; and pulling away, the clutch or the converter slips. */
    private static final double SLIP = 0.34;
    /** Ticks between one shift and the next. */
    private static final int SETTLE = 9;

    private double rpm;
    private double pedal;
    private int gear = 1;
    private int settling;
    private double before;
    private double gaining;
    /** How many ticks it's been pulling hard, and whether the driver's just let go. */
    private int pulling;
    private boolean lifted;

    /** One tick: the car's going {@code speed} along the road; {@code revving} is whether somebody's blipping the throttle standing still. */
    public void tick(Car car, double speed, boolean revving) {
        speed = Math.abs(speed);
        gaining += (speed - before - gaining) * 0.4;
        before = speed;
        boolean moving = speed > 0.02;
        // The pedal: right down while it's gaining well, part of the way to keep going, and up when it's slowing down.
        double wants = revving && !moving ? 1.0 : !moving ? 0.0 : gaining > 0.0012 ? 1.0 : gaining > -0.0008 ? 0.42 : 0.0;
        pedal(wants);
        double to;
        if (!moving) {
            gear = 1;
            double top = car.redline * 0.96;
            rpm += revving ? (top - rpm) * 0.17 * car.eager : (car.idle - rpm) * 0.085 * car.eager;
            if (revving && rpm > car.redline * 0.93) {
                rpm = car.redline * 0.80; // it bounces off the limiter
            }
            return;
        }
        if (car.gears <= 1) { // a belt keeps it where it pulls best
            to = car.idle + (car.redline - car.idle) * Math.max(speed / car.topGear, pedal * 0.62 + 0.1);
        } else {
            if (settling > 0) {
                settling--;
            } else if (gear != next(car, gear, 1) && share(car, gear, speed) > 0.52 + 0.40 * pedal) {
                gear = next(car, gear, 1);
                settling = SETTLE;
            } else if (gear != next(car, gear, -1) && share(car, next(car, gear, -1), speed) < 0.34 + 0.36 * pedal) {
                gear = next(car, gear, -1);
                settling = SETTLE;
            }
            to = Math.max(car.idle * 1.1, car.redline * Math.max(share(car, gear, speed), pedal > 0.8 && gear == 1 ? SLIP : 0.0));
        }
        rpm += (Math.min(to, car.redline) - rpm) * 0.38;
    }

    /** The same, for a car whose gearbox or dyno knows: it's turning at {@code rpm}, with the pedal {@code down} or not. */
    public void set(double rpm, boolean down) {
        pedal(down ? 1.0 : rpm > this.rpm + 5.0 ? 0.7 : 0.0);
        this.rpm = rpm;
        gear = 1;
    }

    private void pedal(double wants) {
        pedal += (wants - pedal) * (wants > pedal ? 0.5 : 0.4);
        if (wants > 0.9) {
            pulling = Math.min(pulling + 1, 200);
            lifted = false;
        } else {
            lifted = wants < 0.1 && pulling >= 10;
            if (wants < 0.1) {
                pulling = 0;
            }
        }
    }

    /** The next gear it's got above {@code gear}, or below it; or {@code gear} itself, if there isn't one. */
    private static int next(Car car, int gear, int way) {
        for (int next = gear + way; next >= 1 && next <= car.gears; next += way) {
            if (car.steps == null || car.steps[next - 1] > 0.0) {
                return next;
            }
        }
        return gear;
    }

    /** Going from one ratio to the next, evenly, from a bit over three times as short as top. */
    private static double share(Car car, int gear, double speed) {
        if (car.steps != null) {
            return speed / (car.topGear * Math.max(0.01, car.steps[gear - 1]));
        }
        double first = car.gears <= 3 ? 0.40 : car.gears == 4 ? 0.34 : car.gears == 5 ? 0.30 : 0.24;
        return speed / (car.topGear * Math.pow(first, (double) (car.gears - gear) / (car.gears - 1)));
    }

    public double rpm() {
        return rpm;
    }

    /** How far down the pedal is, 0 to 1. */
    public double pedal() {
        return pedal;
    }

    public int gear() {
        return gear;
    }

    /** Whether the driver's let go of the pedal this tick, after pulling for a while: that's when what's left in the pipes goes off. */
    public boolean hasLifted() {
        return lifted;
    }
}
