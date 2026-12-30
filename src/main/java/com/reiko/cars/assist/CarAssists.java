package com.reiko.cars.assist;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.AssistPayload;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What helps with the driving of a custom car: cruise control, the camera that watches the lines, what parks it, and what has it drive itself
 * to whoever has its key. The first three are worked out where the car's driven from, like the driving itself: on its driver's client. The
 * last is the server's ({@link Errand}), as there's nobody in it.
 */
public final class CarAssists {
    static final PartSlot CRUISE = PartSlot.CRUISE_CONTROL;
    static final PartSlot LANES = PartSlot.LANE_CAMERA;
    static final PartSlot PARK = PartSlot.PARK_ASSIST;
    static final PartSlot SUMMON = PartSlot.SUMMON;

    /** Everyone's told (see {@link CustomCar#assistFlags}): it's driving itself, it's waiting for something, and it's working out how to go. */
    public static final int DRIVING = 1;
    public static final int WAITING = 1 << 1;
    public static final int THINKING = 1 << 2;

    private final CustomCar car;
    private final Cruise cruise;
    private final LaneKeeper lanes;
    private final ParkAssist park;
    private final Errand errand;
    private final ArrayDeque<Note> notes = new ArrayDeque<>();
    /** What's steering this tick, in degrees to the left; and as a share of all it could. */
    private float share;
    private float turned;
    private List<Vec3> path = List.of();

    public CarAssists(CustomCar car) {
        this.car = car;
        cruise = new Cruise(car);
        lanes = new LaneKeeper(car);
        park = new ParkAssist(car);
        errand = new Errand(car);
    }

    public Cruise cruise() {
        return cruise;
    }

    public LaneKeeper lanes() {
        return lanes;
    }

    public ParkAssist park() {
        return park;
    }

    public Errand errand() {
        return errand;
    }

    /** What the part in {@code slot} is good for; 0 if there's none. */
    double stat(PartSlot slot, String stat) {
        CustomPart part = car.build().part(slot);
        return part == null ? 0.0 : part.stat(stat);
    }

    /** Whether there's any of it on it. */
    public boolean any() {
        return car.build().has(CRUISE) || car.build().has(LANES) || car.build().has(PARK) || car.build().has(SUMMON);
    }

    /** Why none of it'll do anything just now, or null. */
    @Nullable
    String cantHelp() {
        return !car.hasCurrent() ? "flat" : !car.isEngineRunning() ? "off" : car.isPassenger() || car.isOnLift() || car.isStored() || car.pluggedIn() != null || car.isOnDyno() ? "held" : null;
    }

    // ---- telling its driver ----

    void note(Note note) {
        if (notes.size() < 8) {
            notes.add(note);
        }
    }

    /** What there is to tell whoever's driving it, one thing at a time; null once that's all. */
    @Nullable
    public Note nextNote() {
        return notes.poll();
    }

    // ---- every tick it's driven, on whichever side does that ----

    /** Has a hand in what's done with the {@code pedals}, before it's worked out where a car going {@code speed} goes. */
    public void drive(Pedals pedals, double speed) {
        share = 0.0F;
        if (errand.isDriving()) {
            errand.drive(pedals, speed);
            return;
        }
        if (car.getControllingPassenger() == null || !any()) {
            if (cruise.setTo() > 0.0) {
                cruise.drop();
            }
            if (park.doing() != ParkAssist.Doing.OFF) {
                park.stop(null);
            }
            notes.clear();
            return;
        }
        park.drive(pedals, speed);
        if (park.isDriving()) {
            if (cruise.isHolding()) {
                cruise.drop();
            }
            lanes.look(null, 0.0);
            return;
        }
        boolean radar = cruise.isHolding() && cruise.kind() >= Cruise.RADAR;
        Lane lane = null;
        if ((lanes.isOn() || radar) && speed > 0.05 && car.onGround()) {
            double reach = Math.max(8.0 + speed * 26.0, radar ? Math.min(cruise.eyes(), 14.0 + speed * 45.0) : 0.0);
            lane = Lane.find(car.level(), car.position(), car.forward(), reach, 0.0);
        }
        lanes.look(lane, speed);
        path = radar ? path(lanes.lane() != null ? lanes.lane() : lane, cruise.eyes() + car.length()) : List.of();
        cruise.drive(pedals, speed, path, lanes.bendLimit(speed));
    }

    /** The way it's going: along its lane, if there's one to be made out; and otherwise on round, the way it's turning now. */
    private List<Vec3> path(@Nullable Lane lane, double reach) {
        List<Vec3> path = new ArrayList<>();
        path.add(car.position());
        Vec3 at = car.position();
        Vec3 way = car.forward();
        if (lane != null && lane.along.dot(way) > 0.85) {
            for (int i = 3; i < lane.steps.size() && i * Lane.STEP <= lane.length() + 1.0; i++) {
                path.add(lane.steps.get(i).at());
            }
            if (path.size() > 2) {
                at = path.getLast();
                Vec3 on = at.subtract(path.get(path.size() - 2)).multiply(1.0, 0.0, 1.0);
                way = on.lengthSqr() > 0.01 ? on.normalize() : way;
            }
        }
        double yaw = Mth.atan2(-way.x, way.z);
        double pace = Math.abs(car.speedNow());
        double bend = path.size() > 2 || pace < 0.05 ? 0.0 : Mth.clamp(-Math.toRadians(turned) / pace, -0.2, 0.2);
        double run = at.distanceTo(car.position());
        double round = 0.0;
        while (run < reach) {
            yaw += bend * 2.0;
            round += Math.abs(bend) * 2.0;
            if (round > 1.2) {
                break; // it won't keep on turning like that
            }
            at = at.add(-Math.sin(yaw) * 2.0, 0.0, Math.cos(yaw) * 2.0);
            path.add(at);
            run += 2.0;
        }
        return path;
    }

    /** What speed it ends the tick at, when it was going {@code before} and what's done with the pedals makes it {@code after}. */
    public double hold(double before, double after) {
        return errand.isDriving() ? errand.hold(before, after) : park.isDriving() ? park.hold(before, after) : cruise.hold(before, after);
    }

    /** Whether it's got the wheel itself, whatever else is being done with it. */
    public boolean hasWheel() {
        return errand.isDriving() || park.isDriving();
    }

    /** How far to turn it this tick, in degrees to the left, when {@code most} is as far as it could; NaN if its driver's steering. */
    public float steer(double speed, float most) {
        float turn = errand.isDriving() ? errand.steer() : park.isDriving() ? park.steer() : lanes.steer(speed, most);
        share = Float.isNaN(turn) ? 0.0F : Mth.clamp(turn / Math.max(0.05F, most) * (speed < 0.0 ? -1.0F : 1.0F), -1.0F, 1.0F);
        return turn;
    }

    /** How it turned out, in degrees to the left. */
    public void turned(float turn) {
        turned = turn;
    }

    /** How far round its front wheels are for that, -1 to 1: to be seen turning. */
    public float wheels() {
        return share;
    }

    // ---- on the server ----

    public void serverTick() {
        errand.tick();
    }

    /** From whoever's driving it: something it's done for them. */
    public void heard(ServerPlayer player, AssistPayload payload) {
        switch (payload.event()) {
            case AssistPayload.CRUISED -> {
                if (cruise.kind() > 0) {
                    CarAdvancements.reach(player, "cruised", payload.amount());
                }
            }
            case AssistPayload.FOLLOWED -> {
                if (cruise.kind() >= Cruise.RADAR) {
                    CarAdvancements.reach(player, "followed", payload.amount());
                }
            }
            case AssistPayload.KEPT_LANE -> {
                if (lanes.kind() >= LaneKeeper.KEEPS) {
                    CarAdvancements.reach(player, "kept_lane", payload.amount());
                }
            }
            case AssistPayload.CHANGED_LANES -> {
                if (lanes.kind() >= LaneKeeper.KEEPS) {
                    CarAdvancements.award(player, "changed_lanes");
                }
            }
            case AssistPayload.PARKED -> {
                if (park.kind() > 0) {
                    CarAdvancements.award(player, "parked");
                    if (Math.round(payload.amount()) == Space.Kind.GAP.ordinal()) {
                        CarAdvancements.award(player, "parked_in_gap");
                    }
                }
            }
            default -> {
            }
        }
    }

    /** Whether the server lets cars drive themselves with nobody in them. */
    static boolean allowed() {
        return CarsConfig.get(CarsConfig.SELF_DRIVING);
    }
}
