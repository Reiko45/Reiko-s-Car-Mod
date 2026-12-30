package com.reiko.cars.assist;

import com.reiko.cars.custom.CustomCar;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Parks the car with its driver still in it. Its key has it look about for spaces, which are marked on the ground; the driver looks at the one
 * they want and presses it again, and it does the rest. Touching anything gives them the car back. It's worked out where the car's driven from.
 */
public final class ParkAssist {
    /** What a parking assist can do: its "parks" stat. */
    public static final int WITH_DRIVER = 1;
    public static final int ALONE = 2;

    public enum Doing {
        OFF, LOOKING, THINKING, PARKING
    }

    /** How far off it looks for spaces, how fast it can still be going while it does, and how fast it goes itself. */
    public static final double LOOKS = 15.0;
    private static final double TOO_FAST = 0.5;
    private static final double PACE = 0.11;
    /** How much working out it does in a tick, and how many blocks round about it looks at in all. */
    private static final int WORK = 8000;
    private static final int CELLS = 5000;
    /** How long it waits for whoever's in its way, in ticks. */
    private static final int PATIENCE = 400;

    private final CustomCar car;
    private Doing doing = Doing.OFF;
    private List<Space> spaces = List.of();
    private int chosen = -1;
    @Nullable
    private Vec3 looking;
    @Nullable
    private Space into;
    private Space.Kind kindIn = Space.Kind.LINES;
    @Nullable
    private Planner planner;
    @Nullable
    private Chauffeur chauffeur;
    private boolean handsOff;
    private int hurried;
    private int tries;
    private int ticks;

    ParkAssist(CustomCar car) {
        this.car = car;
    }

    public int kind() {
        return (int) car.assists().stat(CarAssists.PARK, "parks");
    }

    public Doing doing() {
        return doing;
    }

    /** The spaces it's found, the nearest first; which of them it'd park in; and the one it's going into. */
    public List<Space> spaces() {
        return spaces;
    }

    @Nullable
    public Space chosen() {
        return doing == Doing.LOOKING ? chosen >= 0 && chosen < spaces.size() ? spaces.get(chosen) : null : into;
    }

    @Nullable
    public Route route() {
        return chauffeur == null ? null : chauffeur.route();
    }

    /** Whether it has the wheel. */
    public boolean isDriving() {
        return doing == Doing.THINKING || doing == Doing.PARKING;
    }

    /** Whether it's stopped for something, and isn't just being slow. */
    public boolean isWaiting() {
        return chauffeur != null && chauffeur.going() == Chauffeur.Going.WAITING;
    }

    /** How much further it has to go, in blocks; 0 if it doesn't know yet. */
    public double left() {
        return chauffeur == null ? 0.0 : chauffeur.left();
    }

    /** Which way whoever's driving is looking: at {@code point}, on the ground. */
    public void lookAt(@Nullable Vec3 point) {
        looking = point;
    }

    /** Its key. */
    public void press() {
        if (kind() == 0) {
            return;
        }
        if (doing == Doing.OFF) {
            if (car.assists().cantHelp() != null || car.trailer() != null || car.towed() != null || car.afloat().isAfloat()) {
                car.assists().note(Note.PARK_CANT);
                return;
            }
            doing = Doing.LOOKING;
            ticks = 0;
            hurried = 0;
            look();
            car.assists().note(Note.PARK_LOOKING);
        } else if (doing == Doing.LOOKING) {
            if (chosen() == null) {
                stop(spaces.isEmpty() ? Note.PARK_NONE : Note.PARK_OFF);
                return;
            }
            take(chosen());
        } else {
            stop(Note.PARK_STOPPED);
        }
    }

    /** Into that one of the spaces it's found. */
    public void take(Space space) {
        if (doing != Doing.LOOKING) {
            return;
        }
        into = space;
        kindIn = space.kind();
        doing = Doing.THINKING;
        handsOff = false;
        planner = null;
        tries = 0;
        car.assists().note(Note.PARK_STARTED);
    }

    /** What kind of space it went into last. */
    public Space.Kind lastIn() {
        return kindIn;
    }

    /** Never mind. */
    public void stop(@Nullable Note note) {
        if (doing != Doing.OFF && note != null) {
            car.assists().note(note);
        }
        doing = Doing.OFF;
        spaces = List.of();
        chosen = -1;
        into = null;
        planner = null;
        chauffeur = null;
    }

    private void look() {
        Room room = new Room(Chauffeur.ground(car, null), Chauffeur.body(car), Chauffeur.boxes(car, car.position(), LOOKS + 8.0));
        Space before = chosen();
        spaces = Space.near(car, room, LOOKS, true);
        choose(before);
    }

    private void choose(@Nullable Space before) {
        chosen = spaces.isEmpty() ? -1 : 0;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < spaces.size(); i++) {
            Space space = spaces.get(i);
            double away = looking != null ? space.at().distanceTo(looking) : before != null ? space.at().distanceTo(before.at()) : space.at().distanceTo(car.position());
            if (away < nearest) {
                nearest = away;
                chosen = i;
            }
        }
    }

    /** Before it's worked out where the car goes. */
    void drive(Pedals pedals, double speed) {
        if (doing == Doing.OFF) {
            return;
        }
        if (kind() == 0 || car.assists().cantHelp() != null || car.afloat().isAfloat() || car.trailer() != null) {
            stop(Note.PARK_CANT);
            return;
        }
        ticks++;
        if (doing == Doing.LOOKING) {
            if (ticks % 10 == 0) {
                if (Math.abs(speed) > TOO_FAST) {
                    spaces = List.of();
                    if (++hurried >= 4) {
                        stop(Note.PARK_OFF); // they're off somewhere
                        return;
                    }
                } else {
                    hurried = 0;
                    look();
                }
            }
            choose(null);
            return;
        }
        // Whoever's driving has to have let go before touching anything means they want it back.
        if (!pedals.any()) {
            handsOff = true;
        } else if (handsOff) {
            stop(Note.PARK_STOPPED);
            return;
        }
        if (doing == Doing.THINKING) {
            pedals.letGo();
            pedals.brake = true;
            if (Math.abs(speed) < 0.004) {
                think();
            }
            return;
        }
        chauffeur.drive(pedals, speed);
        switch (chauffeur.going()) {
            case THERE -> stop(Note.PARKED);
            case LOST -> again();
            case WAITING -> {
                if (chauffeur.waited() == 60) {
                    car.assists().note(Note.PARK_BLOCKED);
                } else if (chauffeur.waited() > PATIENCE) {
                    stop(Note.PARK_STOPPED);
                }
            }
            default -> {
            }
        }
    }

    private void again() {
        chauffeur = null;
        planner = null;
        if (++tries > 3) {
            stop(Note.PARK_STOPPED);
        } else {
            doing = Doing.THINKING;
        }
    }

    private void think() {
        if (planner == null) {
            Room room = new Room(Chauffeur.ground(car, car.getControllingPassenger() instanceof Player player ? player : null), Chauffeur.body(car),
                    Chauffeur.boxes(car, car.position(), LOOKS + 14.0));
            planner = Planner.into(room, Chauffeur.pose(car), into.poses(Chauffeur.body(car)), CELLS);
        }
        if (planner.work(WORK, 7.0)) {
            Route route = planner.route();
            planner = route == null ? planner.tighter() : null;
            if (planner != null) {
                return;
            }
            if (route == null) {
                stop(Note.PARK_NO_WAY);
                return;
            }
            chauffeur = new Chauffeur(car, route, PACE);
            doing = Doing.PARKING;
        }
    }

    /** See {@link Cruise#hold}. */
    double hold(double before, double after) {
        return chauffeur != null ? chauffeur.hold(before, after) : after;
    }

    float steer() {
        return chauffeur != null ? chauffeur.steer() : 0.0F;
    }
}
