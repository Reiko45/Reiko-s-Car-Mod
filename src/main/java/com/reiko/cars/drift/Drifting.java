package com.reiko.cars.drift;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.registry.ModStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Drifts, on the server: it sees which way each car goes and which way it's pointed, and keeps its driver's score by that, not by what
 * their client says. Their best, and how far they've gone sideways, are among their statistics.
 */
public final class Drifting {
    /** Turns of a car spinning round on its front wheels that count as doing doughnuts, in degrees. */
    private static final double DOUGHNUTS = 1080.0;

    private Drifting() {
    }

    /** Which wheels a finished car's engine turns. */
    public static Slide.Drive driveOf(CarType type) {
        return type.isBike() ? Slide.Drive.BIKE : switch (type) {
            case HATCHBACK, SEDAN, MINIVAN, CITY_EV, ELECTRIC_VAN -> Slide.Drive.FRONT;
            case OFF_ROADER, HEAVY_PICKUP, ELECTRIC_PICKUP, ELECTRIC_SEDAN -> Slide.Drive.ALL;
            default -> Slide.Drive.REAR;
        };
    }

    /** One tick of {@code car}, that's just moved by {@code way}, with {@code driver} at the wheel. */
    public static void tick(CarEntity car, @Nullable ServerPlayer driver, Vec3 way) {
        DriftScore score = car.driftScore();
        if (driver == null) {
            score.end(DriftScore.State.BANKED); // (they've got out: whoever's next starts afresh)
            if (car.drift() != 0L) {
                car.setDrift(0L);
            }
            car.turnedStanding = 0.0;
            return;
        }
        double moved = way.horizontalDistance();
        double angle = moved < 0.01 ? 0.0 : Mth.atan2(-way.dot(car.left()), way.dot(car.forward())) * Mth.RAD_TO_DEG;
        doughnuts(car, driver, moved);
        boolean spinning = (car.tires() & CarEntity.TIRES_SPINNING) != 0;
        if (score.tick(moved, spinning && car.turnedStanding != 0.0 ? 0.0 : angle, Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG, car.isOnTires() && (car.onGround() || grounded(car)))) {
            ended(car, driver, score);
        } else if (score.state() == DriftScore.State.DRIFTING) {
            driver.awardStat(Stats.CUSTOM.get(ModStats.DRIFT_DISTANCE.get()), (int) Math.round(moved * 100.0));
        }
        if (car.tickCount % 2 == 0 || !score.running()) {
            car.setDrift(score.pack());
        }
    }

    /** (What a driver's client says of it, the server doesn't always hear: it's near enough to the ground.) */
    private static boolean grounded(CarEntity car) {
        return !car.level().noCollision(car, car.getBoundingBox().move(0.0, -0.3, 0.0));
    }

    /** Going round and round where it stands, with the wheels spinning. */
    private static void doughnuts(CarEntity car, ServerPlayer driver, double moved) {
        float yaw = car.getYRot();
        float turned = Mth.wrapDegrees(yaw - car.yawBefore);
        car.yawBefore = yaw;
        if ((car.tires() & CarEntity.TIRES_SPINNING) == 0 || moved > 0.45) {
            car.turnedStanding = 0.0;
            return;
        }
        if (moved < 0.35 && Math.abs(turned) > 1.0F) {
            double before = car.turnedStanding;
            car.turnedStanding = before * turned < 0.0 ? turned : before + turned;
            if (Math.abs(before) < DOUGHNUTS && Math.abs(car.turnedStanding) >= DOUGHNUTS) {
                CarAdvancements.award(driver, "doughnuts");
            }
        }
    }

    /** {@code car} ran into something, hard enough to dent it. */
    public static void crashed(CarEntity car) {
        if (car.driftScore().end(DriftScore.State.CRASHED)) {
            car.setDrift(car.driftScore().pack());
        }
    }

    private static void ended(CarEntity car, ServerPlayer driver, DriftScore score) {
        if (score.last() != DriftScore.State.BANKED) {
            return;
        }
        int total = score.lastTotal();
        var stat = Stats.CUSTOM.get(ModStats.BEST_DRIFT.get());
        if (total > driver.getStats().getValue(stat)) {
            driver.getStats().setValue(driver, stat, total);
            score.best();
        }
        car.log().drifted(driver, total);
        CarAdvancements.award(driver, "sideways");
        CarAdvancements.reach(driver, "drift", total);
        CarAdvancements.reach(driver, "drift_links", score.links());
    }

    /** The most {@code player}'s ever banked. */
    public static int best(ServerPlayer player) {
        return player.getStats().getValue(Stats.CUSTOM.get(ModStats.BEST_DRIFT.get()));
    }
}
