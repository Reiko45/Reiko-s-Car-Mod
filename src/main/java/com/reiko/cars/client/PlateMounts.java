package com.reiko.cars.client;

import org.jetbrains.annotations.Nullable;

/**
 * Where each vehicle's number plates are on its model: the plate panels the models were built with, in model pixels
 * (y up from the ground, z back from the middle, the front facing -z). Written by tools/models/mounts.py; a vehicle
 * missing here (the tractor, the dirt bike) has no plates to write on.
 */
public final class PlateMounts {
    /** A plate: the height of its middle, the z of the face it's read from, and its width and height. */
    public record Mount(float y, float z, float width, float height) {
    }

    private PlateMounts() {
    }

    /** The front and back plates of the vehicle {@code id} (either may be null), or null for none. */
    @Nullable
    static Mount[] of(String id) {
        return switch (id) {
            case "sedan" -> new Mount[] {new Mount(4.7F, -29.95F, 6.0F, 3.0F), new Mount(9.0F, 29.95F, 6.0F, 3.0F)};
            case "taxi" -> new Mount[] {new Mount(4.7F, -29.95F, 6.0F, 3.0F), new Mount(9.0F, 29.95F, 6.0F, 3.0F)};
            case "police_car" -> new Mount[] {new Mount(4.7F, -29.95F, 6.0F, 3.0F), new Mount(9.0F, 29.95F, 6.0F, 3.0F)};
            case "sports_car" -> new Mount[] {null, new Mount(8.1F, 29.95F, 6.0F, 3.0F)};
            case "muscle_car" -> new Mount[] {null, new Mount(7.4F, 31.95F, 6.0F, 3.0F)};
            case "hatchback" -> new Mount[] {new Mount(4.9F, -25.8F, 6.0F, 3.0F), new Mount(9.0F, 25.3F, 6.0F, 3.0F)};
            case "city_ev" -> new Mount[] {new Mount(4.7F, -22.55F, 6.0F, 3.0F), new Mount(8.2F, 22.3F, 6.0F, 3.0F)};
            case "electric_sedan" -> new Mount[] {new Mount(4.1F, -30.75F, 6.0F, 2.6F), new Mount(8.6F, 30.3F, 6.0F, 3.0F)};
            case "minivan" -> new Mount[] {new Mount(6.0F, -34.05F, 6.0F, 3.0F), new Mount(11.4F, 34.5F, 6.0F, 3.0F)};
            case "convertible" -> new Mount[] {new Mount(4.0F, -30.2F, 5.4F, 2.0F), new Mount(6.4F, 29.3F, 6.0F, 3.0F)};
            case "pickup_truck" -> new Mount[] {new Mount(6.6F, -31.95F, 6.0F, 3.0F), new Mount(8.8F, 31.0F, 6.0F, 2.6F)};
            case "heavy_pickup" -> new Mount[] {new Mount(7.4F, -36.6F, 6.0F, 3.0F), new Mount(10.9F, 35.4F, 6.0F, 2.6F)};
            case "electric_pickup" -> new Mount[] {new Mount(9.0F, -35.25F, 6.0F, 2.6F), new Mount(10.4F, 34.4F, 6.0F, 2.6F)};
            case "off_roader" -> new Mount[] {new Mount(8.8F, -33.25F, 5.4F, 2.4F), new Mount(8.8F, 30.75F, 6.0F, 2.4F)};
            case "delivery_van" -> new Mount[] {new Mount(6.4F, -37.25F, 6.0F, 2.6F), new Mount(6.5F, 38.35F, 6.0F, 2.6F)};
            case "ambulance" -> new Mount[] {new Mount(6.4F, -37.25F, 6.0F, 2.6F), new Mount(6.5F, 38.35F, 6.0F, 2.6F)};
            case "electric_van" -> new Mount[] {new Mount(7.2F, -38.9F, 6.0F, 2.6F), new Mount(7.1F, 39.95F, 6.0F, 2.6F)};
            case "mail_van" -> new Mount[] {new Mount(7.0F, -38.95F, 6.0F, 2.6F), new Mount(6.1F, 39.15F, 6.0F, 2.6F)};
            case "ice_cream_truck" -> new Mount[] {new Mount(7.0F, -38.95F, 6.0F, 2.6F), new Mount(6.1F, 39.15F, 6.0F, 2.6F)};
            case "flatbed" -> new Mount[] {new Mount(8.2F, -58.8F, 6.0F, 2.8F), new Mount(10.0F, 59.6F, 6.0F, 2.8F)};
            case "wrecker" -> new Mount[] {new Mount(8.2F, -58.8F, 6.0F, 2.8F), new Mount(11.0F, 41.9F, 6.0F, 2.8F)};
            case "garbage_truck" -> new Mount[] {new Mount(8.2F, -58.8F, 6.0F, 2.8F), new Mount(9.0F, 66.1F, 6.0F, 2.6F)};
            case "dump_truck" -> new Mount[] {new Mount(8.2F, -58.8F, 6.0F, 2.8F), new Mount(9.4F, 59.6F, 6.0F, 2.8F)};
            case "cement_mixer" -> new Mount[] {new Mount(8.2F, -58.8F, 6.0F, 2.8F), new Mount(9.4F, 60.9F, 6.0F, 2.8F)};
            case "semi_truck" -> new Mount[] {new Mount(8.9F, -52.7F, 6.0F, 3.0F), null};
            case "city_bus" -> new Mount[] {new Mount(11.0F, -62.7F, 6.0F, 2.8F), new Mount(25.6F, 62.8F, 6.0F, 2.6F)};
            case "fire_truck" -> new Mount[] {new Mount(8.4F, -66.0F, 6.0F, 2.8F), new Mount(9.9F, 57.4F, 6.0F, 2.6F)};
            case "road_paver" -> new Mount[] {new Mount(13.0F, -40.1F, 6.0F, 2.8F), new Mount(20.5F, 23.3F, 6.0F, 2.8F)};
            case "excavator" -> new Mount[] {null, new Mount(19.9F, 33.0F, 6.0F, 2.6F)};
            case "bulldozer" -> new Mount[] {null, new Mount(22.2F, 32.1F, 6.0F, 2.6F)};
            case "wheel_loader" -> new Mount[] {null, new Mount(23.0F, 46.4F, 6.0F, 2.6F)};
            case "crane" -> new Mount[] {null, new Mount(22.2F, 46.5F, 6.0F, 2.6F)};
            case "sport_bike" -> new Mount[] {null, new Mount(10.8F, 17.2F, 4.0F, 3.0F)};
            case "cruiser" -> new Mount[] {null, new Mount(8.6F, 20.7F, 4.0F, 3.0F)};
            case "scooter" -> new Mount[] {null, new Mount(6.7F, 14.8F, 4.0F, 3.0F)};
            case "electric_moped" -> new Mount[] {null, new Mount(7.6F, 16.7F, 4.0F, 3.0F)};
            default -> null;
        };
    }
}
