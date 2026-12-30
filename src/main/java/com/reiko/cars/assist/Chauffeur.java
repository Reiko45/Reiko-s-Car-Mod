package com.reiko.cars.assist;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.garage.GarageDoorBlockEntity;
import com.reiko.cars.garage.GarageDoors;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Drives a car along a {@link Route}: works out how fast it should be going and how far to turn it each tick, waits for whatever gets in its
 * way, and says when it's there. It's the same one whether it's parking with somebody at the wheel or coming to fetch them with nobody.
 */
public final class Chauffeur {
    /** How it's getting on. */
    public enum Going {
        DRIVING, WAITING, THERE, LOST
    }

    /** How hard it speeds up and slows down, in blocks a tick each tick. */
    private static final double PULLS = 0.006;
    private static final double SLOWS = 0.009;
    private static final double CRAWL = 0.018;
    /** How far off its line it can get before it has to think again. */
    private static final double ASTRAY = 1.3;
    /** How far it looks ahead of itself for somebody in the way, over and above what it'd take to stop. */
    private static final double KEEPS_CLEAR = 1.4;

    private final CustomCar car;
    private final Route route;
    private final double fastest;
    private final Room.Body body;
    private final double[] along;
    private int at;
    private Going going = Going.DRIVING;
    private int waited;
    @Nullable
    private Entity blocker;
    private double want;
    private float turn = Float.NaN;
    private int gear = 1;

    public Chauffeur(CustomCar car, Route route, double fastest) {
        this.car = car;
        this.route = route;
        this.fastest = fastest;
        this.body = body(car);
        along = new double[route.points.size()];
        double run = 0.0;
        for (int i = 1; i < along.length; i++) {
            run += Math.hypot(route.points.get(i).x() - route.points.get(i - 1).x(), route.points.get(i).z() - route.points.get(i - 1).z());
            along[i] = run;
        }
    }

    // ---- the car, and what's round it ----

    /** How big {@code car} is, and how tightly it's asked to turn: not as tightly as it could, so there's something in hand. */
    public static Room.Body body(CustomCar car) {
        double pivot = car.pivotBack();
        double tightest = 0.15 / Math.toRadians(Math.max(1.0, car.turnRate()));
        return new Room.Body(car.length() / 2.0 + pivot, car.length() / 2.0 - pivot, pivot, car.carType().width / 2.0, Math.max(3.0, tightest * 1.45));
    }

    /** Where it is now, as the planner wants it: the point it turns about. */
    public static Planner.Pose pose(CustomCar car) {
        Vec3 at = car.position().subtract(car.forward().scale(car.pivotBack()));
        return new Planner.Pose(at.x, at.z, Route.angle(car.getYRot()), (float) car.getY());
    }

    /** The ground as it has to be for {@code car}, that {@code who} is having driven for them. */
    public static Ground ground(CustomCar car, @Nullable Player who) {
        return new Ground(car.level(), Math.min(1.0, car.maxUpStep()), Math.min(2.4, car.carType().height + 0.1), lets(car, who));
    }

    private static Predicate<BlockPos> lets(CustomCar car, @Nullable Player who) {
        return pos -> {
            GarageDoorBlockEntity door = who == null || car.level().isClientSide ? null : GarageDoors.doorAt(car.level(), pos);
            return door != null && GarageDoors.letsIn(car, who, door);
        };
    }

    /** Every car and trailer within {@code reach} blocks of {@code middle}, but for {@code car}. */
    public static List<Room.Box> boxes(CustomCar car, Vec3 middle, double reach) {
        List<Room.Box> boxes = new ArrayList<>();
        for (Entity entity : car.level().getEntities(car, new AABB(middle, middle).inflate(reach, 12.0, reach), entity -> (entity instanceof CarEntity || entity instanceof TrailerEntity) && Ahead.matters(car, entity))) {
            boxes.add(box(entity));
        }
        return boxes;
    }

    static Room.Box box(Entity entity) {
        double length = entity instanceof CarEntity other ? other.length() : entity instanceof TrailerEntity trailer ? trailer.trailerType().length : entity.getBbWidth();
        double half = entity.getBbWidth() / 2.0;
        return new Room.Box(entity.getX(), entity.getZ(), Route.angle(entity.getYRot()), length / 2.0, half, half);
    }

    // ---- driving it ----

    public Going going() {
        return going;
    }

    public Route route() {
        return route;
    }

    /** What it's waiting for, or null. */
    @Nullable
    public Entity blocker() {
        return blocker;
    }

    /** How long it's been waiting, in ticks. */
    public int waited() {
        return waited;
    }

    /** How much further it is, in blocks. */
    public double left() {
        return along[along.length - 1] - along[at];
    }

    /** Works the pedals: there's nobody's foot on them. */
    void drive(Pedals pedals, double speed) {
        pedals.letGo();
        turn = Float.NaN;
        want = 0.0;
        if (going == Going.THERE || going == Going.LOST) {
            pedals.brake = Math.abs(speed) > 0.002;
            return;
        }
        Planner.Pose now = pose(car);
        follow(now);
        Route.Point point = route.points.get(at);
        double fx = Math.sin(point.angle());
        double fz = Math.cos(point.angle());
        // How far off its line it is: to the left of it, and how far round to the left.
        double off = (now.x() - point.x()) * fz - (now.z() - point.z()) * fx;
        double round = Curves.turn(now.angle() - point.angle());
        double beyond = ((now.x() - point.x()) * fx + (now.z() - point.z()) * fz) * point.gear();
        if (Math.abs(off) > ASTRAY || Math.abs(round) > 0.9 || Math.abs(beyond) > ASTRAY * 1.5) {
            going = Going.LOST;
            pedals.brake = true;
            return;
        }
        int end = legEnd();
        double leg = along[end] - along[at] - beyond;
        if (leg < 0.03 || end == at && Math.abs(speed) < 0.004 && leg < 0.12) {
            // The end of a stretch: it has to stop before it can go the other way.
            if (Math.abs(speed) > 0.004) {
                pedals.brake = true;
                return;
            }
            if (end >= route.points.size() - 1) {
                going = Going.THERE;
                return;
            }
            at = end + 1;
            point = route.points.get(at);
            leg = along[legEnd()] - along[at];
            off = 0.0;
            round = Curves.turn(now.angle() - point.angle());
        }
        gear = point.gear();
        double pace = Math.max(0.0, speed * gear);
        double most = Math.min(fastest, slowFor(pace));
        most = Math.min(most, Math.sqrt(2.0 * SLOWS * 0.8 * Math.max(0.0, leg)) + CRAWL * 0.6);
        double reach = pace * pace / (2.0 * SLOWS) + KEEPS_CLEAR;
        blocker = null;
        if (isBlocked(reach)) {
            most = 0.0;
            if (pace < 0.01) {
                waited++;
                going = Going.WAITING;
            }
        } else {
            waited = 0;
            going = Going.DRIVING;
        }
        want = most <= 0.0 ? Math.max(0.0, pace - SLOWS * 2.2) : Mth.clamp(most, pace - SLOWS * 1.5, pace + PULLS);
        want = most <= 0.0 && want < 0.012 ? 0.0 : Math.max(want, most <= 0.0 ? 0.0 : Math.min(CRAWL, most));
        // Back on to the line as a spring would have it, with just enough drag not to swing past it.
        double back = -0.55 * off * gear - 1.5 * round;
        double limit = 1.35 / body.radius();
        double bend = Mth.clamp(point.bend() + back, -limit, limit);
        turn = (float) Math.toDegrees(bend * Math.max(want, 0.0));
        if (speed * gear < -0.004) {
            pedals.brake = true; // still rolling the other way
            want = 0.0;
            turn = 0.0F;
        } else if (want <= 0.0) {
            pedals.brake = pace > 0.0;
        } else if (gear > 0) {
            pedals.gas = want >= pace - 1.0E-4;
            pedals.back = !pedals.gas;
        } else {
            pedals.back = want >= pace - 1.0E-4;
            pedals.gas = !pedals.back;
        }
    }

    /** Moves its finger along the route to where it is now. */
    private void follow(Planner.Pose now) {
        int end = legEnd();
        double here = away(at, now);
        while (at < end && away(at + 1, now) <= here + 1.0E-6) {
            here = away(++at, now);
        }
    }

    private double away(int i, Planner.Pose now) {
        Route.Point point = route.points.get(i);
        return Math.hypot(point.x() - now.x(), point.z() - now.z());
    }

    /** The last point before it stops to go the other way. */
    private int legEnd() {
        int end = at;
        while (end + 1 < route.points.size() && route.points.get(end + 1).gear() == route.points.get(at).gear()) {
            end++;
        }
        return end;
    }

    /** How fast it can go for what it's got to turn, now and as far ahead as it'd take to slow down. */
    private double slowFor(double pace) {
        double most = fastest;
        double reach = pace * pace / (2.0 * SLOWS) + 1.0;
        double rate = Math.toRadians(car.turnRate());
        for (int i = at; i < route.points.size() && along[i] - along[at] < reach; i++) {
            Route.Point point = route.points.get(i);
            double bend = Math.abs(point.bend());
            if (bend > 0.02) {
                most = Math.min(most, Math.max(0.07, 0.5 * rate / bend * (point.gear() < 0 ? 0.6 : 0.85)));
            }
            if (point.gear() < 0) {
                most = Math.min(most, 0.09);
            }
        }
        return most;
    }

    /** Whether there's anybody, or anything that wasn't there before, on the next {@code reach} blocks of its way. */
    private boolean isBlocked(double reach) {
        Route.Point first = route.points.get(at);
        double long_ = (body.front() + body.back()) / 2.0;
        double ahead = (body.front() - body.back()) / 2.0;
        AABB round = car.getBoundingBox().inflate(reach + long_ + 1.0, 1.5, reach + long_ + 1.0);
        List<Entity> near = car.level().getEntities(car, round, entity -> Ahead.matters(car, entity));
        Planner.Pose now = pose(car);
        for (Entity entity : near) {
            Room.Box box = box(entity);
            if (entity.getY() > car.getY() + car.carType().height || entity.getY() + entity.getBbHeight() < car.getY() - 0.6) {
                continue;
            }
            double room = entity instanceof CarEntity || entity instanceof TrailerEntity ? 0.05 : 0.25;
            double cx = now.x() + Math.sin(now.angle()) * ahead;
            double cz = now.z() + Math.cos(now.angle()) * ahead;
            if (Room.touches(cx, cz, now.angle(), long_ + room, body.half() + room, box)) {
                room = 0.0; // (right beside it as it pulls away: that's all right, so long as they stay out from under)
            }
            for (int i = at; i < route.points.size() && along[i] - along[at] <= reach && route.points.get(i).gear() == first.gear(); i += 2) {
                Route.Point point = route.points.get(i);
                double x = point.x() + Math.sin(point.angle()) * ahead;
                double z = point.z() + Math.cos(point.angle()) * ahead;
                if (Room.touches(x, z, point.angle(), long_ + room, body.half() + room, box)) {
                    blocker = entity;
                    return true;
                }
            }
        }
        return wall(reach);
    }

    /** A door that's shut, or a wall that's gone up since it was worked out. */
    private boolean wall(double reach) {
        Ground ground = new Ground(car.level(), Math.min(1.0, car.maxUpStep()), Math.min(2.4, car.carType().height + 0.1), pos -> false);
        int gear = route.points.get(at).gear();
        double nose = gear > 0 ? body.front() : body.back();
        float y = (float) car.getY();
        for (int i = at; i < route.points.size() && along[i] - along[at] <= reach && route.points.get(i).gear() == gear; i += 2) {
            Route.Point point = route.points.get(i);
            y = point.y();
            for (int side = -1; side <= 1; side++) {
                double across = side * (body.half() - 0.15);
                double x = point.x() + Math.sin(point.angle()) * nose * gear + Math.cos(point.angle()) * across;
                double z = point.z() + Math.cos(point.angle()) * nose * gear - Math.sin(point.angle()) * across;
                float floor = Float.NaN;
                for (float up : new float[] {0.0F, 1.0F, -1.0F, 2.0F, -2.0F}) {
                    floor = ground.floor(x, z, y + up);
                    if (!Float.isNaN(floor)) {
                        break;
                    }
                }
                if (Float.isNaN(floor)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** What speed it ends the tick at: see {@link Cruise#hold}. */
    double hold(double before, double after) {
        if (going == Going.THERE || going == Going.LOST) {
            return Math.abs(after) < 0.003 ? 0.0 : after;
        }
        if (Float.isNaN(turn) || want <= 0.0) {
            // Stopping: gently, however good its brakes are.
            double pace = Math.abs(before);
            return Math.copySign(Math.max(Math.abs(after), Math.max(0.0, pace - SLOWS * 2.2)), before);
        }
        double pace = after * gear;
        return (want >= before * gear - 1.0E-4 ? Math.min(pace, want) : Math.max(pace, want)) * gear;
    }

    /** How far it turns this tick, in degrees to the left. */
    float steer() {
        return Float.isNaN(turn) ? 0.0F : turn;
    }
}
