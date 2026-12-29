package com.reiko.cars.client;

import com.reiko.cars.client.badge.BadgeSpots;
import com.reiko.cars.client.model.CarModel;
import org.jetbrains.annotations.Nullable;

/**
 * Where a player's own badge goes on each ready-made vehicle, in model pixels (y up from the ground, z back from the middle, the front
 * facing -z). Measured off the models by tools/models/mounts.py; the building machines take none.
 */
final class BadgeMounts {
    /**
     * On the nose, {@code x} is 0 and {@code y} and {@code z} are the middle of the badge; on a motorcycle, {@code x} is how far out the
     * sides of its tank are, and there's one on each. {@code size} is how big a square it fits in. {@code front} and {@code rear} are how
     * far out of a wheel's pivot the cap on its middle is, and {@code cap} that cap's radius: 0 if it takes none.
     */
    private record Mounts(float x, float y, float z, float size, float front, float rear, float cap) {
    }

    private BadgeMounts() {
    }

    /** Where they go on the vehicle {@code id}, which looks like {@code model} and has these {@code plates}; or null if it takes none. */
    @Nullable
    static BadgeSpots spots(String id, CarModel model, @Nullable PlateMounts.Mount[] plates) {
        Mounts mounts = of(id);
        if (mounts == null) {
            return null;
        }
        float[][] caps = new float[4][];
        for (int wheel = 0; wheel < 4 && mounts.cap > 0.0F; wheel++) {
            float[] hub = model.hub(wheel);
            caps[wheel] = hub == null ? null : new float[] {hub[0], hub[1], hub[2], wheel < 2 ? mounts.front : mounts.rear, mounts.cap};
        }
        return new BadgeSpots(new float[] {mounts.x, mounts.y, mounts.z, mounts.size}, caps, plates == null ? new PlateMounts.Mount[2] : plates);
    }

    @Nullable
    private static Mounts of(String id) {
        return switch (id) {
            case "sedan" -> new Mounts(0.0F, 8.0F, -29.95F, 2.8F, 1.55F, 1.55F, 1.63F);
            case "taxi" -> new Mounts(0.0F, 8.0F, -29.95F, 2.8F, 1.6F, 1.6F, 1.63F);
            case "police_car" -> new Mounts(0.0F, 8.0F, -31.4F, 2.8F, 1.6F, 1.6F, 1.63F);
            case "sports_car" -> new Mounts(0.0F, 7.1F, -30.0F, 2.2F, 1.95F, 1.95F, 1.63F);
            case "muscle_car" -> new Mounts(0.0F, 8.8F, -30.2F, 3.2F, 1.3F, 1.55F, 1.63F);
            case "hatchback" -> new Mounts(0.0F, 8.4F, -25.9F, 2.4F, 1.55F, 1.55F, 1.63F);
            case "city_ev" -> new Mounts(0.0F, 8.0F, -22.6F, 2.8F, 1.85F, 1.85F, 1.63F);
            case "electric_sedan" -> new Mounts(0.0F, 7.2F, -30.7F, 2.4F, 1.85F, 1.85F, 1.63F);
            case "minivan" -> new Mounts(0.0F, 10.9F, -34.15F, 3.0F, 1.63F, 1.63F, 1.96F);
            case "convertible" -> new Mounts(0.0F, 7.2F, -29.25F, 2.8F, 1.55F, 1.55F, 1.63F);
            case "pickup_truck" -> new Mounts(0.0F, 12.6F, -30.8F, 4.2F, 1.83F, 1.83F, 1.96F);
            case "heavy_pickup" -> new Mounts(0.0F, 16.9F, -35.4F, 5.2F, 2.54F, 2.54F, 2.67F);
            case "electric_pickup" -> new Mounts(0.0F, 15.6F, -34.85F, 2.8F, 2.0F, 2.0F, 2.26F);
            case "off_roader" -> new Mounts(0.0F, 15.3F, -29.3F, 3.6F, 2.57F, 2.57F, 2.35F);
            case "delivery_van" -> new Mounts(0.0F, 14.0F, -36.1F, 4.2F, 1.93F, 1.93F, 1.96F);
            case "ambulance" -> new Mounts(0.0F, 14.0F, -36.1F, 4.2F, 1.93F, 1.93F, 1.96F);
            case "electric_van" -> new Mounts(0.0F, 14.6F, -38.2F, 3.2F, 2.22F, 2.22F, 1.96F);
            case "mail_van" -> new Mounts(0.0F, 12.3F, -36.95F, 3.8F, 1.93F, 1.93F, 1.96F);
            case "ice_cream_truck" -> new Mounts(0.0F, 12.3F, -36.95F, 3.8F, 1.93F, 1.93F, 1.96F);
            case "flatbed" -> new Mounts(0.0F, 21.5F, -55.3F, 7.0F, 2.17F, 2.6F, 2.26F);
            case "wrecker" -> new Mounts(0.0F, 21.5F, -55.3F, 7.0F, 2.17F, 2.6F, 2.26F);
            case "garbage_truck" -> new Mounts(0.0F, 21.5F, -55.3F, 7.0F, 2.17F, 2.6F, 2.26F);
            case "dump_truck" -> new Mounts(0.0F, 21.5F, -55.3F, 7.0F, 2.17F, 2.6F, 2.26F);
            case "cement_mixer" -> new Mounts(0.0F, 21.5F, -55.3F, 7.0F, 2.17F, 2.6F, 2.26F);
            case "semi_truck" -> new Mounts(0.0F, 22.0F, -48.2F, 7.0F, 2.11F, 2.11F, 2.59F);
            case "city_bus" -> new Mounts(0.0F, 16.2F, -62.75F, 3.8F, 2.07F, 2.07F, 2.26F);
            case "fire_truck" -> new Mounts(0.0F, 18.5F, -62.3F, 5.4F, 2.17F, 2.4F, 2.26F);
            case "farm_tractor" -> new Mounts(0.0F, 15.0F, -29.0F, 3.6F, 1.7F, 2.63F, 1.71F);
            case "sport_bike" -> new Mounts(4.17F, 16.6F, -4.2F, 2.6F, 0.0F, 0.0F, 0.0F);
            case "cruiser" -> new Mounts(3.99F, 16.0F, -3.6F, 2.4F, 0.0F, 0.0F, 0.0F);
            case "dirt_bike" -> new Mounts(4.22F, 16.4F, -7.4F, 2.2F, 0.0F, 0.0F, 0.0F);
            case "scooter" -> new Mounts(5.35F, 8.0F, 3.0F, 2.8F, 0.0F, 0.0F, 0.0F);
            case "electric_moped" -> new Mounts(4.54F, 8.6F, 3.2F, 2.8F, 0.0F, 0.0F, 0.0F);
            default -> null;
        };
    }
}
