package com.reiko.cars.custom;

import java.util.function.DoubleUnaryOperator;

/**
 * A manual gearbox, its clutch and the engine's revs, for a driver who shifts for themselves. The driver's own client works it, as it
 * does the rest of their driving, and tells the server what gear it's in; everybody else's works out the revs from that.
 *
 * <p>The clutch joins the engine to the wheels. With it out, they turn together: too slow for the engine and it stalls, too fast and it's
 * over-revved. With it in, or out of gear, the engine spins as it likes. Going from one gear to the next takes the clutch, or the
 * gears grind and it's in neither (a missed shift). A sequential box needs the clutch only to set off and to stop, and so does one with dog rings.
 *
 * <p>One that's been built up by hand ({@link com.reiko.cars.gears.GearTrain}) has gears of its own, as far apart as they were cut, and maybe not all of them: the stick goes
 * straight past a gear that isn't there. Its clutch can take hold sooner than most, or not hold what the engine makes.
 *
 * <p>Revs are shares of the engine's redline. (Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class Gearbox {
    /** Who does what: the box shifts itself, as every other car's does; the driver shifts; or the driver shifts and works the clutch. */
    public enum Mode {
        AUTOMATIC, STICK, CLUTCH;

        public Mode next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    /** What's just happened, for the server to make a noise about, and see to what it does to the engine. */
    public enum Event {
        SHIFTED, GROUND, REFUSED, STALLED, CRANKED, OVER_REVVED, SPUN,
        /** The clutch was dropped with the revs up, and the tires held on: something else has to take it. */
        DROPPED
    }

    /** What the driver's feet are doing. */
    public record Feet(boolean gas, boolean brake, boolean handbrake, boolean clutch) {
    }

    /**
     * What the car can do this tick: what it gains with the pedal down in an ordinary car, what its brakes take off, how fast it goes,
     * how much of the road it has hold of, how fast it's going at the redline in top gear, how much harder it could pull before its
     * tires let go, and how much of the engine's power there is at any revs.
     */
    public record Car(double pull, double brakes, double top, double grip, double topGear, double traction, double idle, double eager, DoubleUnaryOperator power) {
    }

    /**
     * What sort of box it is.
     *
     * @param balky  how likely a gear is not to go in, clutch or no clutch: worn out and badly made ones only
     * @param quick  whether the stick hasn't as far to go
     * @param steps  how fast each gear is against the tallest (0 for one that's missing), with reverse on the end; or null for gears that step up evenly
     * @param dogs   whether its gears go in without the clutch, once it's moving
     * @param grabs  how suddenly the clutch takes hold, 0 to 1
     * @param slips  how much of what the engine makes the clutch won't hold, 0 to 1
     * @param launch the revs it's held at for a start, as a share of the redline; 0 if nothing sees to that
     */
    public record Box(int gears, boolean sequential, double balky, boolean quick, double[] steps, boolean dogs, double grabs, double slips, double launch) {
        public static final Box NONE = new Box(0, false, 0.0, false);

        public Box(int gears, boolean sequential, double balky, boolean quick) {
            this(gears, sequential, balky, quick, null, false, 0.0, 0.0, 0.0);
        }
    }

    /** Where the stick is: gears are even, with neutral between each two of them. */
    public static final int REVERSE = 0;
    public static final int NEUTRAL = 1;
    public static final int FIRST = 2;

    /** Ticks for the pedal to go all the way in, and for the clutch to take hold as it comes out. */
    static final int PEDAL = 2;
    private static final int BITE = 3;
    /** Ticks without power while the box works the clutch by itself, in an ordinary one and in a sequential. */
    private static final int SHIFT_TICKS = 4;
    private static final int QUICK_TICKS = 2;
    /** And in an ordinary one with a short shifter. */
    private static final int SHORT_TICKS = 3;
    /** Turning the starter. */
    private static final int CRANK_TICKS = 12;
    /** How hard it pulls at its best against a box that shifts itself, and how much more than that in a low gear. */
    private static final double KEEN = 1.02;
    private static final double LOW = 0.5;
    /** The revs it's held at pulling away, slipping the clutch; the box itself does it better than a foot. */
    private static final double SLIP = 0.35;
    private static final double EASY_SLIP = 0.6;
    /** Below this share of its idle, joined to the wheels, it can't keep going. */
    private static final double STALLS = 0.6;
    /** Revs past which the tires of a car with power to spare are let loose by dropping the clutch. */
    private static final double DUMP = 0.8;
    /** Over-revved this far, it's hurt; and this far, it's wrecked. */
    public static final double HURTS = 1.12;
    public static final double WRECKS = 1.40;

    private Mode mode = Mode.AUTOMATIC;
    private Box box = Box.NONE;
    private int gears;

    private int stick = NEUTRAL;
    private double revs;
    /** How far in the clutch pedal is, in ticks, and how much of a hold the clutch has. */
    private int pedal;
    private double bite;
    /** Ticks left of a shift the box is working the clutch for. */
    private int cut;
    private boolean stalled;
    private int cranked;
    private int lugging;
    private int spinning;
    private boolean kicked;
    private boolean overRevving;
    private boolean gasDown;
    private boolean inHand;

    private final java.util.ArrayDeque<Event> events = new java.util.ArrayDeque<>();
    /** How far over the redline the last over-rev went. */
    private double overRev;

    // ---- what it is ----

    /** Fits a box with {@code gears} gears (0: it's not one to shift by hand). */
    public void fit(int gears, boolean sequential, double balky) {
        fit(gears, sequential, balky, false);
    }

    /** The same, with a stick that hasn't as far to go if it's {@code quick}. */
    public void fit(int gears, boolean sequential, double balky, boolean quick) {
        fit(new Box(gears, sequential, balky, quick));
    }

    public void fit(Box box) {
        if (box == this.box) {
            return;
        }
        if (box.gears != gears || gear() > 0 && !has(box, gear())) {
            stick = NEUTRAL; // (or it was in a gear that isn't there any more)
        }
        this.box = box;
        this.gears = box.gears;
    }

    private static boolean has(Box box, int gear) {
        return gear <= box.gears && (box.steps == null || gear < 1 || box.steps[gear - 1] > 0.0);
    }

    /** Whether there's any such gear in it: one that was built by hand may have been left without. */
    public boolean has(int gear) {
        return has(box, gear);
    }

    /** The next gear there is above {@code gear}, or below it; 0 if there isn't one. */
    private int next(int gear, int way) {
        for (int next = gear + way; next >= 1 && next <= gears; next += way) {
            if (has(next)) {
                return next;
            }
        }
        return 0;
    }

    /** How the driver wants to shift. Changing it over on the move leaves it in the gear it'd be in anyway. */
    public void use(Mode mode, double speed, double topGear) {
        if (mode == this.mode) {
            return;
        }
        boolean was = byHand();
        this.mode = mode;
        if (byHand() != was) {
            reset();
            if (byHand() && speed > 0.03) {
                int gear = Math.max(1, next(0, 1));
                while (next(gear, 1) > 0 && speed / speedIn(gear, topGear) > 0.85) {
                    gear = next(gear, 1);
                }
                stick = gear * 2;
                revs = speed / speedIn(gear, topGear);
                bite = 1.0;
            }
        }
    }

    /** As it's left, with nobody at the wheel: in neutral, its engine off. */
    public void reset() {
        stick = NEUTRAL;
        pedal = cut = cranked = lugging = spinning = 0;
        bite = 0.0;
        revs = 0.12;
        stalled = overRevving = false;
        events.clear();
    }

    public Mode mode() {
        return mode;
    }

    /** Whether the driver's shifting for themselves. */
    public boolean byHand() {
        return gears > 0 && mode != Mode.AUTOMATIC;
    }

    public int gears() {
        return gears;
    }

    public boolean isSequential() {
        return box.sequential;
    }

    /** The gear it's in: -1 for reverse, 0 for none. */
    public int gear() {
        return gear(stick);
    }

    static int gear(int stick) {
        return stick % 2 != 0 ? 0 : stick == REVERSE ? -1 : stick / 2;
    }

    public int stick() {
        return stick;
    }

    /** The engine's revs, as a share of its redline: over 1, it's going faster than it should. */
    public double revs() {
        return revs;
    }

    public boolean isStalled() {
        return stalled;
    }

    public boolean isClutchIn() {
        return pedal > 0 || cut > 0;
    }

    /** Whether the engine's turning the wheels (or they're turning it). */
    public boolean isJoined() {
        return gear() != 0 && bite > 0.0 && !stalled;
    }

    /** Whether the tires have let go, setting off. */
    public boolean isSpinning() {
        return spinning > 0;
    }

    /** Whether the clutch has just come out with the engine turning a good deal faster than the wheels: enough to break them loose, in a turn. */
    public boolean isKicked() {
        return kicked;
    }

    public boolean isGasDown() {
        return gasDown;
    }

    public double overRev() {
        return overRev;
    }

    /** What's next to tell the server, or null. */
    public Event nextEvent() {
        return events.poll();
    }

    private void tell(Event event) {
        if (events.size() < 8) {
            events.add(event);
        }
    }

    // ---- its gears ----

    /** How fast it goes at the redline in {@code gear}, going {@code topGear} in top. Close ratios, stepping up evenly; or whatever they've been cut to. */
    public double speedIn(int gear, double topGear) {
        if (box.steps != null) {
            return topGear * Math.max(0.01, box.steps[gear < 0 ? gears : gear - 1]);
        }
        double first = box.sequential ? 0.36 : gears <= 4 ? 0.36 : gears == 5 ? 0.30 : 0.26;
        return topGear * (gear < 0 ? first * 0.8 : Math.pow(first, gears <= 1 ? 0.0 : (double) (gears - gear) / (gears - 1)));
    }

    /**
     * Moves the stick one gear up or down, going {@code speed}. Up from reverse and down from first is neutral, stopped or not; after a missed shift, it's
     * the gear above or the gear below. {@code luck} is 0 to 1, for a box that doesn't always do as it's told.
     */
    public void shift(boolean up, double speed, double topGear, double luck) {
        if (!byHand()) {
            return;
        }
        boolean stopped = Math.abs(speed) < 0.02;
        int to;
        if (stick % 2 != 0) {
            to = stick + (up ? 1 : -1);
        } else if (up) {
            to = stick == REVERSE ? NEUTRAL : stick + 2;
        } else {
            to = stick == FIRST ? NEUTRAL : stopped ? Math.min(stick, FIRST) : stick - 2;
        }
        if (gear(to) > 0 && !has(gear(to))) { // straight past one that isn't there
            int past = next(gear(to), up ? 1 : -1);
            if (past == 0 && up) {
                return;
            }
            to = past == 0 ? NEUTRAL : past * 2;
        }
        if (to < REVERSE || to > gears * 2 || to == stick) {
            return;
        }
        int gear = gear(to);
        boolean clutchless = (box.sequential || box.dogs) && !stopped;
        boolean backwards = gear < 0 && speed > 0.04 || gear > 0 && speed < -0.04;
        if (mode == Mode.STICK) {
            if (backwards || gear > 0 && speed / speedIn(gear, topGear) > 1.02) {
                tell(Event.REFUSED); // it won't let you
                return;
            }
        } else if (gear != 0 && (backwards || !(pedal >= PEDAL || stopped && stalled || clutchless) || luck < box.balky)) {
            // Not without the clutch. It's come out of the gear it was in, and not gone into the next.
            stick = stick % 2 != 0 ? stick : (stick + to) / 2;
            bite = 0.0;
            tell(Event.GROUND);
            return;
        }
        stick = to;
        cut = box.sequential || box.dogs && (mode == Mode.STICK || pedal < PEDAL) ? QUICK_TICKS : mode == Mode.STICK ? box.quick ? SHORT_TICKS : SHIFT_TICKS : 0;
        bite = 0.0;
        tell(Event.SHIFTED);
    }

    /**
     * How hard it pulls in gear against a box that shifts itself. What it gains makes up for the time that good shifting loses, whatever
     * the car: the quicker it is and the more gears it goes through, the more of its time it's between them.
     */
    private double keen(Car car) {
        int shifts = 0;
        for (int gear = 1; gear < gears; gear++) {
            shifts += has(gear) && speedIn(gear, car.topGear) < car.top * 0.9 ? 1 : 0;
        }
        double takes = 1.2 * car.top / Math.max(car.pull, 1.0E-4);
        double lost = 3.0 + shifts * (box.sequential ? 4.5 : box.dogs ? 5.0 : 7.0);
        return KEEN * takes / Math.max(takes - lost, takes * 0.5);
    }

    // ---- driving it ----

    /** One tick of driving: how fast it's going after it, having gone {@code speed}. {@code on} is whether it'd run at all. */
    public double drive(double speed, Feet feet, Car car, boolean on) {
        int gear = gear();
        double inGear = gear == 0 ? 1.0 : speedIn(gear, car.topGear);
        double wheels = gear == 0 ? 0.0 : Math.max(0.0, speed * gear > 0.0 ? Math.abs(speed) / inGear : 0.0);
        gasDown = feet.gas && on;
        clutch(feet, gear, wheels, car.idle);
        turn(feet.gas && on, gear, wheels, car, on);

        double way = gear < 0 ? -1.0 : 1.0;
        boolean rolling = Math.abs(speed) > 1.0E-4;
        boolean pulls = feet.gas && on && isJoined() && revs < 1.0 && wheels < 1.0;
        boolean taking = bite <= (box.grabs > 0.5 ? 0.5 : 1.0 / BITE) + 1.0E-6; // (it's just begun to)
        kicked = pulls && taking && revs > DUMP && revs - wheels > 0.2;
        if (pulls) {
            if (taking && Math.abs(speed) < 0.05 && revs > DUMP) {
                spinning = car.traction < 2.0 ? 14 : 0;
                tell(spinning > 0 ? Event.SPUN : Event.DROPPED);
            }
            double low = 1.0 + LOW * (1.0 - inGear / car.topGear);
            double keen = keen(car);
            double push = car.power.applyAsDouble(revs) * bite * keen * low;
            push = Math.min(push, car.traction * keen) * (spinning > 0 ? 0.5 : 1.0);
            speed += way * car.pull * push * car.grip * Math.max(0.0, 1.0 - 0.5 * Math.abs(speed) / car.top);
        } else if (rolling && !feet.brake) {
            // Rolling on: slowed by the engine if it's joined to it, and hardly at all if it isn't.
            double drag = 0.0015 + Math.abs(speed) * 0.002 + (isJoined() || stalled && gear != 0 && pedal == 0 ? bite * (0.0025 + 0.008 * wheels) : 0.0);
            speed = toward(speed, 0.0, drag * Math.max(car.grip, 0.3));
        }
        if (spinning > 0) {
            spinning--;
        }
        if (feet.brake) {
            speed = toward(speed, 0.0, car.brakes * car.grip);
        }
        if (feet.handbrake) {
            speed = toward(speed, 0.0, car.brakes * 1.5 * car.grip);
        }
        if (isJoined() && wheels > 1.0) {
            speed = toward(speed, way * inGear, 0.02 * bite * car.grip); // the engine won't have it
        }
        if (Math.abs(speed) > car.top) {
            speed = toward(speed, Math.copySign(car.top, speed), 0.03);
        }
        return speed;
    }

    /** Works the clutch: by the driver's foot, or by itself. */
    private void clutch(Feet feet, int gear, double wheels, double idle) {
        boolean in;
        if (mode == Mode.CLUTCH) {
            pedal = feet.clutch ? Math.min(PEDAL, pedal + 1) : 0;
            in = pedal > 0 || cut > 0;
        } else {
            pedal = 0;
            // (With launch control, both pedals down holds it at its revs until the brake comes up.)
            in = cut > 0 || !feet.gas && wheels < idle * 1.2 || box.launch > 0.0 && gear > 0 && feet.gas && feet.brake && wheels < 0.05;
        }
        if (cut > 0) {
            cut--;
        }
        bite = in || gear == 0 ? 0.0 : Math.min(1.0, bite + 1.0 / (box.grabs > 0.5 || box.sequential && Math.abs(wheels) > SLIP ? 2 : BITE));
    }

    /** Turns the engine over: by itself, by the wheels, or not at all. */
    private void turn(boolean gas, int gear, double wheels, Car car, boolean on) {
        if (!on || stalled) {
            revs = Math.max(0.0, revs - 0.06);
            overRevving = false;
            if (stalled && on && gas && (gear == 0 || pedal >= PEDAL || mode != Mode.CLUTCH)) {
                if (cranked++ == 0) {
                    tell(Event.CRANKED);
                }
                if (cranked >= CRANK_TICKS) {
                    stalled = false;
                    lugging = 0;
                    revs = car.idle * 1.3;
                }
            } else {
                cranked = 0;
            }
            return;
        }
        if (bite <= 0.0) {
            // Free: up to the limiter with the pedal down, which cuts in and out; back to a tickover with it up.
            overRevving = false;
            lugging = 0;
            revs = gas ? revs + 0.065 * car.eager : Math.max(car.idle, revs - 0.035 * car.eager);
            double limit = box.launch > 0.0 && gear > 0 && wheels < 0.05 ? box.launch : 1.0;
            if (revs >= limit) {
                revs = limit < 1.0 ? Math.max(limit - 0.03, revs - 0.1) : 0.95;
            }
            revs = Math.max(revs, Math.min(car.idle, revs + 0.03));
            return;
        }
        // Pulling away in a low gear with some gas on, the clutch slips, and the engine keeps its revs up until the wheels have caught up.
        double slip = mode == Mode.STICK ? EASY_SLIP : SLIP;
        boolean slips = gas && wheels < slip && (Math.abs(gear) <= 2 || mode == Mode.STICK);
        double to = Math.max(wheels, slips ? slip : 0.0);
        if (gas && box.slips > 0.0 && wheels > 0.25) { // it makes more than the clutch holds: the revs get away from the wheels
            to = Math.max(to, Math.min(0.98, wheels + 0.9 * Math.max(0.0, car.power.applyAsDouble(revs) - 1.0 + box.slips)));
        }
        if (revs > to) {
            revs = Math.max(to, revs - (slips ? 0.022 : 0.03 + 0.25 * bite));
        } else {
            revs += slips && wheels < revs ? Math.min(mode == Mode.STICK ? 0.07 : 0.035, to - revs) : (to - revs) * (0.25 + 0.75 * bite);
        }
        if (wheels > HURTS && bite >= 0.6 && !overRevving) {
            overRevving = true;
            overRev = wheels;
            tell(Event.OVER_REVVED);
        } else if (wheels <= 1.0) {
            overRevving = false;
        }
        if (mode == Mode.CLUTCH && bite >= 1.0 && revs < car.idle * STALLS) {
            if (++lugging > (gas ? 14 : 5)) {
                stalled = true;
                cranked = 0;
                tell(Event.STALLED);
            }
        } else {
            lugging = 0;
        }
    }

    private static double toward(double value, double target, double step) {
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }

    // ---- as everyone else sees it ----

    /** All there is to tell about it, in one number; 0 if it's shifting itself. */
    public int pack() {
        return !byHand() ? 0 : 1 | stick << 1 | (isClutchIn() ? 1 << 7 : 0) | (gasDown ? 1 << 8 : 0) | (stalled ? 1 << 9 : 0)
                | (mode == Mode.CLUTCH ? 1 << 10 : 0);
    }

    /** Takes on what somebody else's driver says it's doing. */
    public void unpack(int packed) {
        boolean was = inHand;
        inHand = (packed & 1) != 0;
        mode = !inHand ? Mode.AUTOMATIC : (packed & 1 << 10) != 0 ? Mode.CLUTCH : Mode.STICK;
        stick = inHand ? Math.min(packed >> 1 & 63, Math.max(NEUTRAL, gears * 2)) : NEUTRAL;
        pedal = (packed & 1 << 7) != 0 ? PEDAL : 0;
        gasDown = (packed & 1 << 8) != 0;
        stalled = (packed & 1 << 9) != 0;
        if (inHand && !was) {
            revs = 0.12;
        }
    }

    /** One tick of somebody else's: only its revs, going {@code speed}. */
    public void follow(double speed, double topGear, double idle, double eager) {
        int gear = gear();
        double wheels = gear == 0 ? 0.0 : Math.abs(speed) / speedIn(gear, topGear);
        if (stalled) {
            revs = Math.max(0.0, revs - 0.06);
        } else if (gear == 0 || pedal > 0) {
            revs = gasDown ? revs + 0.065 * eager : Math.max(idle, revs - 0.035 * eager);
            revs = revs >= 1.0 ? 0.95 : revs;
        } else {
            double to = Math.max(wheels, gasDown ? SLIP : idle);
            revs += (to - revs) * 0.35;
        }
    }
}
