package com.reiko.cars.assist;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.garage.GarageDoorBlock;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Something a car's been sent to do from its key, with nobody in it: come to whoever has that, go straight ahead or back a bit, or find itself
 * somewhere to park. The server drives it, a good deal more slowly than anybody would, with its hazards going. It stops for whatever's in its
 * way, and for good if it's told to, if anybody gets in, or if it's left waiting too long.
 */
public final class Errand {
    /** What a summoning part can do: its "summons" stat. */
    public static final int STRAIGHT = 1;
    public static final int COMES = 2;

    public enum Kind {
        COME, AHEAD, BACK, PARK;

        String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** How fast it goes on its own, and how fast when it's only going straight there or back, or parking; and how far that is, in blocks. */
    private static final double PACE = 0.26;
    private static final double SLOW = 0.11;
    private static final double STRAIGHT_ON = 10.0;
    /** How near it comes to whoever's called it. */
    private static final double CLOSE = 3.6;
    /** How far round it looks for spaces. */
    private static final double PARKS_WITHIN = 48.0;
    /** How much working out it does in a tick, and how many blocks it'll look at to find its way. */
    private static final int WORK = 4000;
    private static final int CELLS = 60000;
    /** How long it'll wait for something before it works out another way round it, and before it gives up, in ticks. */
    private static final int GOES_ROUND = 90;
    private static final int GIVES_UP = 900;

    private final CustomCar car;
    @Nullable
    private Kind kind;
    @Nullable
    private UUID who;
    @Nullable
    private Vec3 where;
    @Nullable
    private Planner planner;
    /** Whoever wouldn't get out of its way. */
    @Nullable
    private Entity round;
    @Nullable
    private Chauffeur chauffeur;
    private int tries;
    private int waited;
    private double gone;
    @Nullable
    private Vec3 last;

    Errand(CustomCar car) {
        this.car = car;
    }

    public boolean isOn() {
        return kind != null;
    }

    /** Whether it has the wheel: on the server. */
    boolean isDriving() {
        return kind != null;
    }

    @Nullable
    public Kind kind() {
        return kind;
    }

    @Nullable
    public Route route() {
        return chauffeur == null ? null : chauffeur.route();
    }

    /** Whoever sent it, if they're about. */
    @Nullable
    public ServerPlayer who() {
        return who == null || car.getServer() == null ? null : car.getServer().getPlayerList().getPlayer(who);
    }

    /** From how far off it can be sent on one, in blocks; 0 if it can't be. */
    public static int reach(CarEntity car, Kind kind) {
        if (!(car instanceof CustomCar custom) || !CarAssists.allowed()) {
            return 0;
        }
        CustomPart part = custom.build().part(kind == Kind.PARK ? PartSlot.PARK_ASSIST : PartSlot.SUMMON);
        if (part == null || kind == Kind.PARK && part.stat("parks") < ParkAssist.ALONE || kind == Kind.COME && part.stat("summons") < COMES) {
            return 0;
        }
        return Math.min((int) part.stat("calls"), CarsConfig.get(CarsConfig.SUMMON_RANGE));
    }

    // ---- sending it ----

    /** Sends it; says why not if it won't go. The same button again stops it. */
    @Nullable
    public Component send(ServerPlayer player, Kind errand) {
        if (isOn()) {
            boolean same = kind == errand;
            stop();
            if (same) {
                return Component.translatable("assist.reikocars.stopped");
            }
        }
        int reach = reach(car, errand);
        if (reach <= 0) {
            return Component.translatable(CarAssists.allowed() ? "assist.reikocars.cant" : "assist.reikocars.not_allowed");
        }
        if (car.level() != player.level() || car.distanceTo(player) > reach) {
            return Component.translatable("assist.reikocars.too_far", reach);
        }
        Component no = refuses();
        if (no != null) {
            car.playSound(ModSounds.ALARM_CHIRP.get(), 0.8F, 0.7F);
            return no;
        }
        kind = errand;
        who = player.getUUID();
        where = player.position();
        tries = 0;
        waited = 0;
        round = null;
        gone = 0.0;
        last = car.position();
        if (!plan()) {
            kind = null;
            return Component.translatable(errand == Kind.PARK ? "assist.reikocars.no_spaces" : errand == Kind.COME ? "assist.reikocars.no_way" : "assist.reikocars.no_room");
        }
        car.security().stop(); // (it runs by itself now)
        car.setSignal(CarSignals.HAZARDS);
        car.playSound(car.startSound(), 1.0F, 1.0F);
        car.flashLights();
        flags(CarAssists.DRIVING | CarAssists.THINKING);
        return Component.translatable("assist.reikocars." + errand.key());
    }

    /** Why it's not going anywhere, or null. */
    @Nullable
    private Component refuses() {
        if (!car.getPassengers().stream().allMatch(on -> on instanceof TrailerEntity || on instanceof CarEntity) || car.getControllingPassenger() != null) {
            return Component.translatable("assist.reikocars.somebody_in_it");
        }
        if (car.trailer() != null || car.towed() != null) {
            return Component.translatable("assist.reikocars.hitched");
        }
        if (car.isPassenger() || car.isOnLift() || car.isStored() || car.pluggedIn() != null || car.isOnDyno() || car.isImpounded() || car.isInWater() || car.afloat().isAfloat() || car.trip().isPitched() || car.trip().isDrawn() || car.workshop().crane.isOut()) {
            return Component.translatable("assist.reikocars.held");
        }
        if (!car.hasFuel()) {
            return Component.translatable("security.reikocars.no_fuel");
        }
        if (!car.canRun() || car.isBrokenDown() || !car.hasCurrent()) {
            return Component.translatable("security.reikocars.wont_start");
        }
        return null;
    }

    private void flags(int flags) {
        if (car.assistFlags() != flags) {
            car.setAssistFlags(flags);
        }
    }

    /** Stops it where it is, and turns it off. */
    public void stop() {
        if (kind == null) {
            return;
        }
        kind = null;
        planner = null;
        chauffeur = null;
        flags(0);
        if (car.signal() == CarSignals.HAZARDS && !car.isBrokenDown()) {
            car.setSignal(CarSignals.OFF);
        }
        if (car.getControllingPassenger() == null) {
            car.playSound(ModSounds.ENGINE_DIES.get(), 0.5F, 1.2F);
        }
    }

    private void tell(String key, Object... with) {
        ServerPlayer player = who();
        if (player != null) {
            player.displayClientMessage(Component.translatable("assist.reikocars." + key, with), true);
        }
    }

    /** It's no good: says so, and stops. */
    private void giveUp(String key, Object... with) {
        tell(key, with);
        car.playSound(ModSounds.ALARM_CHIRP.get(), 0.8F, 0.7F);
        stop();
    }

    // ---- how to get there ----

    /** Starts on working out how; false if there's no point. */
    private boolean plan() {
        ServerPlayer player = who();
        planner = null;
        chauffeur = null;
        if (player == null || where == null) {
            return false;
        }
        Room.Body body = Chauffeur.body(car);
        Ground ground = Chauffeur.ground(car, player);
        if (kind == Kind.AHEAD || kind == Kind.BACK) {
            Route straight = straight(new Room(ground, body, Chauffeur.boxes(car, car.position(), STRAIGHT_ON + 12.0)), kind == Kind.AHEAD ? 1 : -1);
            if (straight == null) {
                return false;
            }
            chauffeur = new Chauffeur(car, straight, SLOW);
            return true;
        }
        double reach = kind == Kind.COME ? car.position().distanceTo(where) + 24.0 : PARKS_WITHIN + 8.0;
        List<Room.Box> boxes = Chauffeur.boxes(car, car.position(), reach);
        if (round != null && !round.isRemoved()) {
            boxes.add(Chauffeur.box(round));
        }
        Room room = new Room(ground, body, boxes);
        if (kind == Kind.PARK) {
            List<Planner.Pose> goals = new ArrayList<>();
            for (Space space : Space.near(car, room, PARKS_WITHIN, false)) {
                goals.addAll(space.poses(body));
            }
            if (goals.isEmpty()) {
                return false;
            }
            planner = Planner.into(room, Chauffeur.pose(car), goals, CELLS);
        } else {
            planner = Planner.near(room, Chauffeur.pose(car), where, CLOSE + body.half() * 0.5, CELLS);
        }
        return true;
    }

    /** As far as there's room to go in a straight line, up to {@link #STRAIGHT_ON}; null if there's none. */
    @Nullable
    private Route straight(Room room, int gear) {
        Planner.Pose from = Chauffeur.pose(car);
        List<Route.Point> points = new ArrayList<>();
        float y = from.y();
        for (int i = 1; i * Route.STEP <= STRAIGHT_ON; i++) {
            double x = from.x() + Math.sin(from.angle()) * Route.STEP * i * gear;
            double z = from.z() + Math.cos(from.angle()) * Route.STEP * i * gear;
            y = room.fits(x, z, from.angle(), y);
            if (Float.isNaN(y)) {
                break;
            }
            points.add(new Route.Point(x, z, from.angle(), gear, 0.0, y));
        }
        return points.size() < 3 ? null : new Route(points);
    }

    // ---- every tick ----

    /** On the server. */
    void tick() {
        if (kind == null) {
            if (car.assistFlags() != 0) {
                flags(0);
            }
            return;
        }
        if (car.getControllingPassenger() != null || !car.getPassengers().isEmpty()) {
            stop(); // they'll see to it themselves from here
            return;
        }
        ServerPlayer player = who();
        if (player == null || player.level() != car.level()) {
            stop();
            return;
        }
        Component no = refuses();
        if (no != null || reach(car, kind) == 0) {
            if (no != null) {
                player.displayClientMessage(no, true);
            }
            stop();
            return;
        }
        gone += car.position().distanceTo(last);
        last = car.position();
        if (planner != null) {
            if (planner.work(WORK, 3.0)) {
                Route route = planner.route();
                planner = route == null ? planner.tighter() : null;
                if (planner != null) {
                    return;
                }
                if (route == null) {
                    giveUp(kind == Kind.PARK ? "no_way_to_space" : "no_way");
                    return;
                }
                chauffeur = new Chauffeur(car, route, kind == Kind.PARK ? PACE * 0.75 : PACE);
                flags(CarAssists.DRIVING);
            }
            return;
        }
        if (chauffeur == null) {
            stop();
            return;
        }
        switch (chauffeur.going()) {
            case THERE -> arrive(player);
            case LOST -> again();
            case WAITING -> hold();
            default -> {
                flags(CarAssists.DRIVING);
                waited = Math.max(0, waited - 1);
            }
        }
    }

    private void again() {
        if (kind == Kind.AHEAD || kind == Kind.BACK) {
            stop();
        } else if (++tries > 4 || !plan()) {
            giveUp("no_way");
        } else {
            flags(CarAssists.DRIVING | CarAssists.THINKING);
        }
    }

    /** There's something in the way. */
    private void hold() {
        flags(CarAssists.DRIVING | CarAssists.WAITING);
        int now = chauffeur.waited();
        waited++;
        if (chauffeur.blocker() instanceof LivingEntity) {
            if (now == 50 || now > 50 && now % 120 == 0) {
                car.honk();
            }
            if (now == GOES_ROUND * 2) {
                round = chauffeur.blocker(); // it isn't going to move
                again();
                return;
            }
        } else if (now == GOES_ROUND && !(chauffeur.blocker() == null && doorOpens())) {
            again();
            return;
        }
        if (now == 40) {
            tell(chauffeur.blocker() instanceof LivingEntity ? "waiting_for" : "waiting", chauffeur.blocker() == null ? "" : chauffeur.blocker().getDisplayName());
        }
        if (waited > GIVES_UP) {
            giveUp("gave_up", car.blockPosition().getX(), car.blockPosition().getZ());
        }
    }

    /** Whether it's a garage door it's waiting for, on its way up. */
    private boolean doorOpens() {
        BlockPos middle = car.blockPosition();
        int reach = Mth.ceil(car.length() / 2.0F) + 3;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-reach, 0, -reach), middle.offset(reach, 2, reach))) {
            if (car.level().getBlockState(pos).getBlock() instanceof GarageDoorBlock) {
                return true;
            }
        }
        return false;
    }

    private void arrive(ServerPlayer player) {
        Kind done = kind;
        car.level().playSound(null, car.getX(), car.getY() + 0.6, car.getZ(), ModSounds.SUMMON_THERE.get(), SoundSource.NEUTRAL, 1.2F, 1.0F);
        stop();
        car.flashLights();
        who = player.getUUID();
        tell(done.key() + "_done");
        if (done == Kind.COME) {
            CarAdvancements.award(player, "summoned");
            CarAdvancements.reach(player, "summoned_far", gone);
        } else if (done == Kind.PARK) {
            CarAdvancements.award(player, "valet");
        }
    }

    // ---- as it's driven ----

    void drive(Pedals pedals, double speed) {
        if (chauffeur == null) {
            pedals.letGo();
            pedals.brake = Math.abs(speed) > 0.002;
            return;
        }
        chauffeur.drive(pedals, speed);
    }

    double hold(double before, double after) {
        return chauffeur == null ? after : chauffeur.hold(before, after);
    }

    float steer() {
        return chauffeur == null ? 0.0F : chauffeur.steer();
    }
}
