package com.reiko.cars.assist;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What's in a car's way, along the way it's going: how far off, bumper to bumper, how fast it's going the same way, and what it is ({@code who}
 * is null for a wall, a drop or water).
 */
public record Ahead(double gap, double pace, @Nullable Entity who) {
    public boolean isCar() {
        return who instanceof CarEntity || who instanceof TrailerEntity;
    }

    /** Half of how far {@code entity} reaches, seen from {@code way}: a car's a good deal longer than it's wide. */
    static double reach(Entity entity, Vec3 way) {
        if (entity instanceof CarEntity || entity instanceof TrailerEntity) {
            double length = entity instanceof CarEntity car ? car.length() : ((TrailerEntity) entity).trailerType().length;
            double width = entity.getBbWidth();
            double yaw = Math.toRadians(entity.getYRot());
            double with = Math.abs(-Math.sin(yaw) * way.x + Math.cos(yaw) * way.z);
            return (length * with + width * Math.sqrt(Math.max(0.0, 1.0 - with * with))) / 2.0;
        }
        return entity.getBbWidth() / 2.0;
    }

    /** Where {@code entity}'s middle is: a trailer's is a good way behind what it's hitched by. */
    static Vec3 middle(Entity entity) {
        return entity.position();
    }

    /** Whether it's something {@code car} ought to stop for, and not part of it, or in it, or on it. */
    static boolean matters(CustomCar car, Entity entity) {
        if (entity == car || entity.isRemoved() || entity.isSpectator() || entity.getRootVehicle() == car.getRootVehicle()) {
            return false;
        }
        if (entity instanceof CarEntity || entity instanceof TrailerEntity) {
            return true;
        }
        return entity instanceof LivingEntity living && living.isAlive() && living.getVehicle() == null && !(living instanceof ArmorStand stand && stand.isMarker())
                && !(living instanceof Player player && player.getAbilities().flying) && !(living instanceof net.minecraft.world.entity.ambient.AmbientCreature);
    }

    /**
     * The nearest thing in the way of {@code car} within {@code reach} blocks of its nose, going along {@code path} (which starts at the middle
     * of it, a point every {@link Lane#STEP} blocks or so).
     */
    @Nullable
    public static Ahead of(CustomCar car, List<Vec3> path, double reach) {
        Level level = car.level();
        double nose = car.length() / 2.0;
        double half = car.carType().width / 2.0;
        AABB all = new AABB(path.getFirst(), path.getFirst());
        double run = 0.0;
        int used = 1;
        while (used < path.size() && run < reach + nose + 4.0) {
            run += path.get(used).distanceTo(path.get(used - 1));
            all = all.minmax(new AABB(path.get(used), path.get(used)));
            used++;
        }
        Ahead nearest = null;
        for (Entity entity : level.getEntities(car, all.inflate(half + 3.0, 2.5, half + 3.0), entity -> matters(car, entity))) {
            Vec3 at = middle(entity);
            double along = 0.0;
            for (int i = 1; i < used; i++) {
                Vec3 from = path.get(i - 1);
                Vec3 leg = path.get(i).subtract(from).multiply(1.0, 0.0, 1.0);
                double length = leg.length();
                if (length < 1.0E-4) {
                    continue;
                }
                Vec3 way = leg.scale(1.0 / length);
                Vec3 to = at.subtract(from);
                double s = to.x * way.x + to.z * way.z;
                if (s >= (i == 1 ? -100.0 : 0.0) && (s <= length || i == used - 1)) {
                    double side = Math.abs(to.x * way.z - to.z * way.x);
                    double beyond = reach(entity, way);
                    double gap = along + s - beyond - nose;
                    if (s + along > 0.0 && gap <= reach && gap > -nose && Math.abs(to.y) < 2.6 && side < half + reach(entity, new Vec3(way.z, 0.0, -way.x)) + 0.15
                            && (nearest == null || gap < nearest.gap)) {
                        Vec3 moved = entity instanceof CarEntity || entity instanceof TrailerEntity || level.isClientSide ? entity.position().subtract(entity.xo, entity.yo, entity.zo)
                                : entity.getDeltaMovement();
                        nearest = new Ahead(gap, moved.x * way.x + moved.z * way.z, entity);
                    }
                    break;
                }
                along += length;
            }
        }
        return nearest;
    }

    /** How far {@code car} could go along {@code path} before it'd be up against something, up to {@code reach} blocks from its nose; or that if there's nothing. */
    public static double clear(CustomCar car, List<Vec3> path, double reach) {
        Ground ground = new Ground(car.level(), car.maxUpStep(), Math.min(1.9, car.carType().height), pos -> false);
        double nose = car.length() / 2.0;
        double half = car.carType().width / 2.0 - 0.15;
        float floor = (float) car.getY();
        double run = 0.0;
        for (int i = 1; i < path.size(); i++) {
            Vec3 from = path.get(i - 1);
            Vec3 leg = path.get(i).subtract(from).multiply(1.0, 0.0, 1.0);
            double length = leg.length();
            if (length < 1.0E-4) {
                continue;
            }
            Vec3 way = leg.scale(1.0 / length);
            for (double s = 0.0; s < length; s += 0.6) {
                double x = from.x + way.x * s;
                double z = from.z + way.z * s;
                float on = ground.floor(x, z, floor);
                double gap = run + s - nose;
                if (gap > reach) {
                    return reach;
                }
                boolean blocked = Float.isNaN(on);
                if (!blocked && gap > 0.0) {
                    for (double side : new double[] {half, -half}) {
                        blocked |= Float.isNaN(ground.floor(x + way.z * side, z - way.x * side, on));
                    }
                }
                if (blocked) {
                    if (gap > 0.2) {
                        return gap;
                    }
                    if (Float.isNaN(on)) {
                        return reach; // it's already on whatever it is: there's no telling
                    }
                }
                if (!Float.isNaN(on)) {
                    floor = on;
                }
            }
            run += length;
        }
        return reach;
    }
}
