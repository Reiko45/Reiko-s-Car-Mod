package com.reiko.cars.assist;

import com.reiko.cars.custom.CustomCar;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Cruise control: holds a speed; with a radar, keeps its distance from whatever's ahead as well; and with the best of them, down to a
 * standstill and off again. It's worked out where the car's driven from, as the driving is. Speeds are in blocks a tick.
 */
public final class Cruise {
    /** What a cruise control part can do: its "cruise" stat. */
    public static final int PLAIN = 1;
    public static final int RADAR = 2;
    public static final int STOP_AND_GO = 3;

    /** The slowest it can be set to; how slow a car has to go before a radar that can't stop it hands it back; and the most that any's set to. */
    public static final double SLOWEST = 0.2;
    public static final double HANDS_BACK = 0.27;
    /** How far it keeps back, in seconds, for each of its settings; and how far from a standing car's bumper it stops, in blocks. */
    private static final double[] SECONDS = {0.8, 1.4, 2.1};
    private static final double STANDS_OFF = 2.6;
    /** How hard it brakes when there's no hurry, and how much of all it could do it'll use when there is. */
    private static final double EASY = 0.013;
    private static final double HARD = 0.75;

    private final CustomCar car;
    private boolean holding;
    private double set;
    private int gap = 1;
    @Nullable
    private Ahead lead;
    private int leadId = -1;
    private double leadPace;
    private int warned;
    private double next = Double.NaN;
    private boolean pushing;

    Cruise(CustomCar car) {
        this.car = car;
    }

    public int kind() {
        return (int) car.assists().stat(CarAssists.CRUISE, "cruise");
    }

    /** Whether it's holding a speed now. */
    public boolean isHolding() {
        return holding;
    }

    /** What it holds, or held last; 0 if it's not been set. */
    public double setTo() {
        return set;
    }

    /** How far it keeps back, from 0 to 2. */
    public int gap() {
        return gap;
    }

    public void setGap(int gap) {
        this.gap = Mth.clamp(gap, 0, SECONDS.length - 1);
    }

    /** What it's got its eye on, or null. */
    @Nullable
    public Ahead lead() {
        return holding ? lead : null;
    }

    /** How far its radar sees, in blocks; 0 without one. */
    public double eyes() {
        return car.assists().stat(CarAssists.CRUISE, "eyes");
    }

    /** The key, tapped: on at the speed it's doing, off, or back on at the speed it was set to. */
    public void tap() {
        if (holding) {
            stop(Note.CRUISE_OFF);
        } else {
            start(set > 0.0 ? set : car.speedNow(), set > 0.0 ? Note.CRUISE_RESUMED : Note.CRUISE_SET);
        }
    }

    /** The key, held: at the speed it's doing, whatever it was set to. */
    public void setHere() {
        start(car.speedNow(), Note.CRUISE_SET);
    }

    /** Faster or slower, by {@code by}, to a whole number of those. */
    public void turn(double by) {
        if (kind() == 0) {
            return;
        }
        if (set <= 0.0 || !holding) {
            setHere();
            if (!holding) {
                return;
            }
        }
        double step = Math.abs(by);
        double to = by > 0.0 ? Math.floor(set / step + 1.0E-3) * step + step : Math.ceil(set / step - 1.0E-3) * step - step;
        set = Mth.clamp(to, SLOWEST, Math.max(SLOWEST, car.flatOut()));
    }

    private void start(double speed, Note note) {
        if (kind() == 0) {
            return;
        }
        String no = car.assists().cantHelp();
        if (no != null || car.afloat().isAfloat() || !ready()) {
            car.assists().note(Note.CRUISE_CANT);
            return;
        }
        if (car.speedNow() < SLOWEST && kind() < STOP_AND_GO) {
            car.assists().note(Note.CRUISE_TOO_SLOW);
            return;
        }
        set = Mth.clamp(speed, SLOWEST, Math.max(SLOWEST, car.flatOut()));
        holding = true;
        warned = 0;
        car.assists().note(note);
    }

    private void stop(@Nullable Note note) {
        if (holding && note != null) {
            car.assists().note(note);
        }
        holding = false;
        lead = null;
        next = Double.NaN;
    }

    void drop() {
        stop(null);
        set = 0.0;
    }

    /** With a stick shift, it only pulls while it's in gear with the clutch out. */
    private boolean ready() {
        return !car.gearbox().byHand() || car.gearbox().gear() > 0 && !car.gearbox().isClutchIn() && !car.gearbox().isStalled();
    }

    /** Before it's worked out where the car goes: {@code pedals} as its driver has them, going {@code speed}. {@code path} is the way it's going. */
    void drive(Pedals pedals, double speed, List<Vec3> path, double bendLimit) {
        next = Double.NaN;
        if (!holding) {
            return;
        }
        if (kind() == 0) {
            drop();
            return;
        }
        if (pedals.back || pedals.brake || speed < -0.02) {
            stop(Note.CRUISE_OFF);
            return;
        }
        if (car.assists().cantHelp() != null || car.afloat().isAfloat() || !ready() || !car.onGround() && car.fallDistance > 4.0F) {
            stop(Note.CRUISE_CANT);
            return;
        }
        double want = Math.min(set, bendLimit);
        double brakes = car.brakePull();
        double least = speed - EASY;
        lead = null;
        if (kind() >= RADAR) {
            look(path, speed);
            if (lead != null) {
                // Behind something that's going along it's so many seconds back; up to something that isn't it's one long, even stop.
                double moving = Mth.clamp(leadPace / 0.2, 0.0, 1.0);
                double keeps = STANDS_OFF + speed * 20.0 * SECONDS[gap];
                double stop = Math.sqrt(2.0 * EASY * 0.8 * Math.max(0.0, lead.gap() - STANDS_OFF));
                double follow = Mth.lerp(moving, stop, leadPace + (lead.gap() - keeps) * 0.06);
                double safe = Math.sqrt(Math.max(0.0, Math.max(0.0, leadPace) * leadPace + 2.0 * brakes * 0.6 * (lead.gap() - 1.6)));
                if (lead.gap() < STANDS_OFF + 0.6 && leadPace < 0.01) {
                    follow = 0.0;
                }
                want = Math.min(want, Math.max(0.0, Math.min(follow, safe)));
                if (speed > safe) {
                    least = speed - brakes * HARD;
                }
                double needs = (speed * speed - leadPace * Math.max(0.0, leadPace)) / (2.0 * Math.max(0.3, lead.gap() - 0.5));
                if (speed > 0.15 && speed > leadPace + 0.05 && needs > brakes * HARD) {
                    if (warned <= 0) {
                        car.assists().note(Note.BRAKE);
                        warned = 30;
                    }
                }
            }
            if (kind() < STOP_AND_GO && speed < HANDS_BACK && want < HANDS_BACK) {
                stop(Note.OVER_TO_YOU);
                return;
            }
        }
        warned--;
        if (car.gearbox().byHand() && speed < SLOWEST * 0.8) {
            stop(Note.OVER_TO_YOU); // it'd stall
            return;
        }
        if (pedals.gas) {
            return; // more than it was asked for: the driver has it, till they let up
        }
        next = Math.max(want, least);
        pushing = next > speed + 1.0E-4 || next > 0.0 && Math.abs(next - speed) <= 1.0E-4;
        if (pushing) {
            pedals.gas = true;
        } else if (speed - next > speed * 0.008 + 0.0035) {
            pedals.back = true;
        }
    }

    /** Looks down the road. A car's speed is taken a bit at a time, as they come over the wire in jumps. */
    private void look(List<Vec3> path, double speed) {
        double eyes = eyes();
        Ahead seen = Ahead.of(car, path, eyes);
        double stops = Math.min(eyes, speed * speed / (2.0 * Math.max(0.004, car.brakePull() * 0.6)) + 2.5);
        double clear = Ahead.clear(car, path, stops);
        if (clear < stops && (seen == null || clear < seen.gap())) {
            seen = new Ahead(clear, 0.0, null);
        }
        if (seen == null) {
            leadId = -1;
            return;
        }
        int id = seen.who() == null ? -2 : seen.who().getId();
        leadPace = id == leadId ? leadPace + (seen.pace() - leadPace) * 0.2 : seen.pace();
        leadId = id;
        lead = seen;
    }

    /** What speed it ends the tick at, when it was going {@code before} and what's done with the pedals makes it {@code after}. */
    double hold(double before, double after) {
        if (Double.isNaN(next)) {
            return after;
        }
        return pushing ? Math.min(after, Math.max(next, before)) : Math.max(after, next);
    }
}
