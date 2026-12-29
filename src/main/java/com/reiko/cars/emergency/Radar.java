package com.reiko.cars.emergency;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.license.LicenseService;
import com.reiko.cars.network.RadarPayload;
import com.reiko.cars.registry.ModSounds;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A police car's radar: how fast the car ahead of it is going, and the one behind, for whoever's sitting up front. One that reads plates
 * says whose they are too, and speaks up about somebody who shouldn't be driving, or a car that should be in the impound lot.
 */
public final class Radar {
    /** How far it sees, in blocks, how wide (as the cosine of the angle), and how often it looks, in ticks. */
    public static final double SEES = 72.0;
    private static final double WIDE = 0.95;
    private static final int EVERY = 5;
    /** What's wrong with who's driving a car, or with it. */
    public static final int UNLICENSED = 1;
    public static final int SUSPENDED = 2;
    public static final int IMPOUNDED = 4;
    /** Driven off without its key. */
    public static final int STOLEN = 8;
    /** Fast enough that it's worth telling somebody about, in blocks a tick: 50 mph. */
    private static final double FAST = 1.1175;

    /** One car it sees: how fast that's going (blocks a tick), how far off it is, its plate and whose it is (empty if it can't read them), and what's wrong. */
    public record Reading(int car, float speed, float away, String plate, String owner, int wrong) {
        public static final Reading NOTHING = new Reading(-1, 0.0F, 0.0F, "", "", 0);

        public boolean isAnything() {
            return car >= 0;
        }
    }

    private final CustomCar car;
    private boolean blank = true;
    /** The car it last spoke up about. */
    @Nullable
    private UUID warned;

    Radar(CustomCar car) {
        this.car = car;
    }

    // ---- what the server's told this client ----

    @Nullable
    private static RadarPayload seen;
    private static long seenAt;

    /** On a client: something new from the server. */
    public static void receive(RadarPayload payload) {
        seen = payload;
        seenAt = net.minecraft.Util.getMillis();
    }

    /** On a client: what {@code car}'s radar saw last, or null if it hasn't been anything for a while. */
    @Nullable
    public static RadarPayload seen(CustomCar car) {
        return seen != null && seen.car() == car.getId() && net.minecraft.Util.getMillis() - seenAt < 1500L ? seen : null;
    }

    void serverTick() {
        CustomPart part = car.build().part(PartSlot.RADAR);
        if (part == null || car.tickCount % EVERY != 0) {
            return;
        }
        ServerPlayer driver = null;
        ServerPlayer mate = null;
        for (Entity passenger : car.getPassengers()) {
            if (passenger instanceof ServerPlayer player) {
                int seat = car.seatOf(player);
                driver = seat == 0 ? player : driver;
                mate = seat == 1 ? player : mate;
            }
        }
        if (driver == null && mate == null) {
            return;
        }
        Reading ahead = car.hasCurrent() ? read(1.0, part.stat("radar") >= 2.0F) : Reading.NOTHING;
        Reading behind = car.hasCurrent() ? read(-1.0, part.stat("radar") >= 2.0F) : Reading.NOTHING;
        if (blank && !ahead.isAnything() && !behind.isAnything()) {
            return;
        }
        blank = !ahead.isAnything() && !behind.isAnything();
        for (ServerPlayer player : new ServerPlayer[] {driver, mate}) {
            if (player != null) {
                PacketDistributor.sendToPlayer(player, new RadarPayload(car.getId(), ahead, behind));
            }
        }
        for (Reading reading : new Reading[] {ahead, behind}) {
            Entity seen = reading.isAnything() ? car.level().getEntity(reading.car()) : null;
            if (seen != null && reading.wrong() != 0 && !seen.getUUID().equals(warned)) {
                warned = seen.getUUID();
                Vec3 at = car.partPosition(PartSlot.RADAR);
                car.level().playSound(null, at.x, at.y, at.z, ModSounds.PLATE_ALERT.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
            }
            if (reading.isAnything() && Math.abs(reading.speed()) >= FAST && driver != null) {
                CarAdvancements.award(driver, "radar");
            }
        }
    }

    /** The nearest car it sees that way: 1 ahead, -1 behind. */
    public Reading read(double way, boolean plates) {
        Vec3 look = car.forward().scale(way);
        Vec3 eye = car.position().add(0.0, 1.1, 0.0);
        CarEntity best = null;
        double nearest = SEES;
        for (CarEntity other : car.level().getEntitiesOfClass(CarEntity.class, car.getBoundingBox().inflate(SEES, 16.0, SEES),
                other -> other != car && other.getVehicle() == null && other.isAlive())) {
            Vec3 to = other.position().add(0.0, 0.7, 0.0).subtract(eye);
            double away = to.length();
            if (away >= nearest || to.scale(1.0 / away).dot(look) < WIDE) {
                continue;
            }
            if (car.level().clip(new ClipContext(eye, eye.add(to), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, car)).getType() != HitResult.Type.MISS) {
                continue;
            }
            nearest = away;
            best = other;
        }
        if (best == null) {
            return Reading.NOTHING;
        }
        int wrong = 0;
        if (plates) {
            if (best.getControllingPassenger() instanceof ServerPlayer driver && CarsConfig.get(CarsConfig.LICENSE_REQUIRED)) {
                LicenseService.Status status = LicenseService.status(driver.server, driver.getUUID());
                wrong = status == LicenseService.Status.NONE ? UNLICENSED : status == LicenseService.Status.SUSPENDED ? SUSPENDED : 0;
            }
            if (com.reiko.cars.impound.ImpoundService.badlyParked(best)) {
                wrong |= IMPOUNDED;
            }
            if (best.isStolen()) {
                wrong |= STOLEN;
            }
        }
        return new Reading(best.getId(), (float) best.averageSpeed(), (float) nearest, plates ? best.plate() : "", plates ? best.ownerName() : "", wrong);
    }
}
