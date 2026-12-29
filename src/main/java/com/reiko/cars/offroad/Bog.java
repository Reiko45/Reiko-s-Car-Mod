package com.reiko.cars.offroad;

/**
 * A car in ground that won't hold it up. How far it goes in depends on how much of it there is on how much tire, and on keeping moving: slow
 * down and it settles, and the deeper it's settled the more there is to push out of the way. What it's got to push with is what its tires
 * can hold on to, shared out by its differentials; ask for more and they only dig. Stuck, it can still be rocked: a little way forward and a
 * little way back, packing the ruts down each time, until it climbs out of them.
 *
 * <p>The driver's own client works it out, as it does the rest of their driving. Depths are in blocks and speeds in blocks a tick. (Nothing of
 * the game's in here, so it can be tried out by itself.)
 */
public final class Bog {
    /**
     * What one wheel's on.
     *
     * @param depth how far down it's soft: 0 for what holds up anything
     * @param bite what its tire holds on with there: about 0.45 for a road tire in mud, and 3 or so on anything firm
     * @param touches whether it's on the ground at all
     */
    public record Wheel(double depth, double bite, boolean touches) {
        public static final Wheel FIRM = new Wheel(0.0, 3.0, true);

        boolean isSoft() {
            return depth > 0.0;
        }

        private double holds() {
            return touches ? bite : 0.0;
        }
    }

    /**
     * What it's trying to get about with.
     *
     * @param load how hard it presses on the ground, against an ordinary car on ordinary tires with the right air in them
     * @param pressure the air in them, as a share of the right amount
     * @param front the share of its weight that's on driven wheels at the front, and {@code rear} at the back
     * @param frontLock how far locked the differential is there, 0 to 1, and {@code rearLock} at the back
     */
    public record Car(double load, double pressure, double front, double rear, double frontLock, double rearLock) {
    }

    /** What tires push with at most, all of a car's weight on them and biting as they ought to, and what being half a block down takes. */
    static final double PULL = 0.030;
    static final double DRAG = 0.033;
    private static final double AXLES_DEEP = 0.5;
    /** How much harder that is the faster it's going, and how much going faster keeps it up. */
    private static final double THICK = 0.09;
    private static final double RIDES_UP = 2.4;
    /** How much of what two locked wheels can do an open differential's worth with the same under both: one's always got a little less. */
    private static final double OPEN = 0.7;
    /** How much each tick of spinning its wheels digs, and how far past where it'd settle that goes, as a share of how deep it is. */
    private static final double DIGS = 0.0016;
    private static final double DUG_MOST = 0.18;
    /** How far it can shift about in the hole it's made. */
    private static final double RUT = 0.3;
    /** How much of the ground's hold rocking it out takes off, in the end, and how many goes that is. */
    private static final double PACKS = 0.85;
    private static final double GOES = 6.0;
    /** How short a go counts as one: any further, and it's somewhere else. */
    private static final double SHORT = 3.0;

    private double sunk;
    private double dug;
    private double packed;
    private boolean stuck;
    private double rut;
    private double turnedAt;
    private int way;
    private boolean spinning;
    private int spun;
    private double asked;
    private int still;

    /** How far down it is, in blocks. */
    public double sunk() {
        return sunk;
    }

    /** Whether it's in deep enough, and going slowly enough, that it isn't going anywhere by itself. */
    public boolean isStuck() {
        return stuck;
    }

    /** Whether its wheels are going round faster than it is. */
    public boolean isSpinning() {
        return spinning;
    }

    /** How well trodden the ground round it is, 0 to 1: by rocking it, or somebody with a shovel. */
    public double packed() {
        return packed;
    }

    /** Starts again from being {@code sunk} deep. */
    public void set(double sunk, double packed) {
        this.sunk = sunk;
        this.packed = packed;
        dug = 0.0;
        stuck = false;
        rut = turnedAt = 0.0;
        way = still = 0;
        spinning = false;
    }

    public void pack(double by) {
        packed = Math.min(1.0, packed + by);
    }

    /** Somebody's pulled it {@code by} blocks: up out of it, a little at a time. */
    public void pulled(double by) {
        sunk = Math.max(0.0, sunk - by * 0.5);
        dug *= 0.9;
        stuck = false;
    }

    /** What two wheels an axle turns can push with between them, {@code lock} of the way to locked together. */
    static double axle(Wheel left, Wheel right, double lock) {
        double a = left.holds();
        double b = right.holds();
        double open = 2.0 * Math.min(a, b) * OPEN;
        return open + (a + b - open) * lock;
    }

    /** The most it can push itself along with, with {@code on} under its wheels (front left, front right, rear left, rear right). */
    public static double traction(Car car, Wheel[] on) {
        double lower = Math.pow(Math.max(0.25, car.pressure), -0.35);
        return PULL * lower * (car.front * axle(on[0], on[1], car.frontLock) + car.rear * axle(on[2], on[3], car.rearLock)) / 2.0;
    }

    /** How deep it'd settle, standing on {@code on}. */
    public static double settles(Car car, Wheel[] on) {
        double weighs = Math.max(0.2, Math.min(1.0, car.load * Math.pow(Math.max(0.15, car.pressure), 0.7)));
        double sum = 0.0;
        for (Wheel wheel : on) {
            sum += wheel.touches ? wheel.depth * weighs : 0.0;
        }
        return sum / on.length;
    }

    /** What it takes to push through it, {@code sunk} deep and going {@code pace}. */
    public static double drag(double sunk, double pace) {
        return DRAG * Math.pow(Math.max(0.0, sunk) / AXLES_DEEP, 1.3) + THICK * sunk * pace;
    }

    /**
     * One tick: how fast it's going after it, having gone {@code speed}, when its engine and its brakes alone would have had it at
     * {@code wants}. {@code gas} is which way its driver's trying to go: 1 on, -1 back, or 0; and {@code grip} what the weather leaves its tires.
     */
    public double tick(Car car, Wheel[] on, double speed, double wants, int gas, double grip) {
        double pace = Math.abs(speed);
        boolean soft = sunk > 0.0;
        double deepest = 0.0;
        for (Wheel wheel : on) {
            soft |= wheel.isSoft();
            deepest += wheel.touches ? wheel.depth / on.length : 0.0;
        }
        spinning = false;
        if (!soft) {
            stuck = false;
            packed = Math.max(0.0, packed - pace * 0.3);
            dug = 0.0;
            return wants;
        }
        settle(car, on, pace, gas, deepest);
        // What the engine puts on is only worth what the tires can do with it.
        double most = traction(car, on) * (0.5 + 0.5 * Math.min(1.0, grip));
        double gain = wants - speed;
        asked = gas != 0 && gain * gas > 0.0 ? Math.abs(gain) : 0.0;
        if (asked > most) {
            gain = gas * most;
            spinning = pace < 0.16 && sunk > 0.03;
        }
        double after = speed + gain;
        double holds = drag(sunk, pace) * (1.0 - PACKS * packed);
        rut += after;
        rock(gas);
        if (stuck) {
            // In a hole of its own making: it rolls about in the bottom of it, and it's the sides that stop it.
            holds *= Math.abs(rut) < RUT || rut * after < 0.0 ? 0.18 : 1.0;
        }
        if (Math.abs(after) <= holds) {
            after = 0.0;
        } else {
            after -= Math.copySign(holds, after);
        }
        still = gas != 0 && Math.abs(after) < 0.004 ? still + 1 : 0;
        if (!stuck && sunk > 0.04 && still > 12) {
            stuck = true;
            turnedAt -= rut;
            rut = 0.0;
        }
        if (stuck) {
            if (Math.abs(rut) > 1.3) {
                stuck = false;
            }
        } else {
            packed = Math.max(0.0, packed - Math.abs(after) * 0.10);
        }
        if (after == 0.0 && gas != 0) {
            spinning = true;
        }
        return after;
    }

    /** Goes down in it, or comes up. */
    private void settle(Car car, Wheel[] on, double pace, int gas, double deepest) {
        spun = spinningHard(pace, gas) ? spun + 1 : 0;
        dug = spun > 20 ? Math.min(deepest * DUG_MOST, dug + DIGS) : dug * (1.0 - Math.min(0.2, pace * 0.2));
        double to = Math.min(deepest * 1.1, settles(car, on) / (1.0 + RIDES_UP * pace) + dug / (1.0 + 6.0 * pace));
        if (to > sunk) {
            sunk += Math.min(to - sunk, 0.006 + 0.10 * pace);
        } else {
            sunk -= Math.min(sunk - to, (gas != 0 ? 0.004 : 0.0) + 0.25 * pace);
        }
        if (sunk < 0.002 && to <= 0.0) {
            sunk = 0.0;
        }
    }

    private boolean spinningHard(double pace, int gas) {
        return gas != 0 && pace < 0.012 && asked > 0.0 && sunk > 0.04;
    }

    /** Going back the other way in its own ruts treads them down. */
    private void rock(int gas) {
        if (gas == 0 || gas == way) {
            return;
        }
        double went = Math.abs(rut - turnedAt);
        if (way != 0 && sunk > 0.04 && went > 0.05 && went < SHORT) {
            packed = Math.min(1.0, packed + 1.0 / GOES);
            dug *= 0.6;
        }
        way = gas;
        turnedAt = rut;
    }
}
