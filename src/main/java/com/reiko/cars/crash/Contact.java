package com.reiko.cars.crash;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.trailer.TrailerPart;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What a car's just run into, as near as can be told from where it's come to rest: looked for with a grid of feelers from inside the car
 * out through the side it was stopped on.
 *
 * @param hit where on the car it is
 * @param struck the other vehicle, if that's what it is
 * @param at where that is in the world
 */
public record Contact(Hit hit, @Nullable Entity struck, Vec3 at) {
    /** How many feelers there are across a side. */
    private static final int ACROSS = 9;
    /** How high up they are, of the car's height: two by the bumper, two by the hood. */
    private static final double[] UP = {0.16, 0.30, 0.42, 0.55};
    /** How far past the car's edge they reach: the car may have been stopped a little short. */
    private static final double PAST = 0.9;
    /** How much further out than the nearest one a feeler can touch and still be touching the same thing. */
    private static final double DEEP = 0.4;

    /** What {@code car} has hit, going by {@code angle}, the way it was stopped from going (as {@link CarEntity#crash(double, double)} has it); null if there's nothing there. */
    @Nullable
    public static Contact find(CarEntity car, double angle) {
        double ahead = Math.cos(angle);
        double aside = Math.sin(angle);
        boolean end = Math.abs(ahead) >= Math.abs(aside);
        double wide = car.carType().width / 2.0;
        double half = car.length() / 2.0;
        Vec3 out = end ? car.forward().scale(Math.signum(ahead)) : car.left().scale(Math.signum(aside));
        Vec3 across = end ? car.left().scale(-1.0) : car.forward(); // (toward 1 of a Hit's x, or its z)
        double far = end ? half : wide;
        double spread = (end ? wide : half) * 0.94;
        double tall = car.carType().height;
        Vec3 middle = car.position();

        List<Entity> others = new ArrayList<>();
        AABB round = car.getBoundingBox().inflate(half + PAST, 0.0, half + PAST);
        for (Entity other : car.level().getEntities(car, round, other -> (other instanceof CarEntity || other instanceof TrailerPart || other.canBeCollidedWith())
                && other.getRootVehicle() != car.getRootVehicle() && car.canCollideWith(other))) {
            others.add(other);
        }
        double[][] touched = new double[ACROSS][UP.length];
        Entity[][] by = new Entity[ACROSS][UP.length];
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < ACROSS; i++) {
            Vec3 side = across.scale(((i + 0.5) / ACROSS * 2.0 - 1.0) * spread);
            for (int j = 0; j < UP.length; j++) {
                Vec3 from = middle.add(side).add(0.0, tall * UP[j], 0.0).add(out.scale(far * 0.25));
                Vec3 to = from.add(out.scale(far * 0.75 + PAST));
                BlockHitResult block = car.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, car));
                double away = block.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : block.getLocation().distanceTo(from);
                for (Entity other : others) {
                    double gap = other.getBoundingBox().clip(from, to).map(from::distanceTo).orElse(Double.MAX_VALUE);
                    if (gap < away) {
                        away = gap;
                        by[i][j] = other;
                    }
                }
                touched[i][j] = away;
                nearest = Math.min(nearest, away);
            }
        }
        if (nearest == Double.MAX_VALUE) {
            return null;
        }
        double sum = 0.0;
        double weight = 0.0;
        double low = 0.0;
        double high = 0.0;
        int columns = 0;
        Entity struck = null;
        for (int i = 0; i < ACROSS; i++) {
            boolean any = false;
            for (int j = 0; j < UP.length; j++) {
                if (touched[i][j] > nearest + DEEP) {
                    continue;
                }
                any = true;
                sum += (i + 0.5) / ACROSS * 2.0 - 1.0;
                weight++;
                low += j < 2 ? 0.5 : 0.0;
                high += j < 2 ? 0.0 : 0.5;
                struck = struck == null ? by[i][j] : struck;
            }
            columns += any ? 1 : 0;
        }
        float place = (float) (sum / weight);
        float width = columns == 1 ? 0.0F : columns / (float) ACROSS;
        Hit hit = end ? new Hit(place, (float) Math.signum(ahead), width, (float) (low / columns), (float) (high / columns))
                : new Hit(aside > 0.0 ? -1.0F : 1.0F, place, width, (float) (low / columns), (float) (high / columns));
        Vec3 at = middle.add(across.scale(place * spread)).add(out.scale(far * 0.25 + nearest)).add(0.0, tall * 0.35, 0.0);
        return new Contact(hit, struck instanceof TrailerPart part ? part.getParent() : struck, at);
    }

    /** Where on {@code car} a place in the world is. */
    public static Hit on(CarEntity car, Vec3 at, float width, float low, float high) {
        Vec3 from = at.subtract(car.position());
        return new Hit((float) (-from.dot(car.left()) / (car.carType().width / 2.0)), (float) (from.dot(car.forward()) / (car.length() / 2.0)), width, low, high);
    }
}
