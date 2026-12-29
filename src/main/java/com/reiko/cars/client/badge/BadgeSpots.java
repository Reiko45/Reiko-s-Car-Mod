package com.reiko.cars.client.badge;

import com.reiko.cars.badge.BadgePlace;
import com.reiko.cars.client.PlateMounts;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Where badges go on a car, in the pixels its parts are made in: x to its right, y up from the ground and z back from its middle.
 *
 * @param nose the middle of the one on its grille, and how big a square it goes in: {x, y, z, size}. On a motorcycle's tank x isn't 0:
 * there's one on each side. Null if it has no grille.
 * @param caps for each wheel (0 front left, 1 front right, 2 rear left, 3 rear right) its hub, how far out of that its cap is and the
 * cap's radius: {x, y, z, out, radius}; or null
 * @param plates its number plates, front and back, either of them null
 */
public record BadgeSpots(@Nullable float[] nose, float[][] caps, PlateMounts.Mount[] plates) {
    /** How far from a spot (in blocks) somebody can point and still mean it. */
    private static final double[] NEAR = {1.0, 0.62, 0.4};
    private static final double REACH = 6.0;

    public boolean isTank() {
        return nose != null && nose[0] != 0.0F;
    }

    /** A place somebody's pointing at: how far off it they are, from 0 up to 1, and how far away it is, in blocks. */
    public record Pointed(BadgePlace place, double off, double away) {
    }

    /** What {@code player}'s pointing at on a car at {@code at}, turned to {@code yaw} degrees: the spot they're looking the nearest to, or null. */
    @Nullable
    public Pointed pointedAt(Player player, Vec3 at, float yaw, float partialTick) {
        // Turned about so that the car's at zero and its front's toward -z.
        float turn = (180.0F - yaw) * net.minecraft.util.Mth.DEG_TO_RAD;
        Vec3 eye = player.getEyePosition(partialTick).subtract(at).yRot(-turn);
        Vec3 look = player.getViewVector(partialTick).yRot(-turn);
        Pointed found = null;
        for (BadgePlace place : BadgePlace.ALL) {
            for (double[] spot : spots(place)) {
                Vec3 to = new Vec3(spot[0] / 16.0, spot[1] / 16.0, spot[2] / 16.0).subtract(eye);
                double along = to.dot(look);
                // On the side they can see, in front of them, and near the middle of where they're looking.
                if (along > 0.0 && along < REACH && to.x * spot[3] + to.z * spot[4] < 0.0) {
                    double off = Math.sqrt(Math.max(0.0, to.lengthSqr() - along * along)) / NEAR[place.ordinal()];
                    if (off < (found == null ? 1.0 : found.off)) {
                        found = new Pointed(place, off, along);
                    }
                }
            }
        }
        return found;
    }

    /** Each spot at {@code place}: its x, y and z, and which way it faces (x and z). */
    private double[][] spots(BadgePlace place) {
        return switch (place) {
            case GRILLE -> nose == null ? new double[0][] : isTank()
                    ? new double[][] {{nose[0], nose[1], nose[2], 1, 0}, {-nose[0], nose[1], nose[2], -1, 0}}
                    : new double[][] {{0, nose[1], nose[2], 0, -1}};
            case WHEELS -> java.util.Arrays.stream(caps).filter(java.util.Objects::nonNull)
                    .map(cap -> new double[] {cap[0] + Math.signum(cap[0]) * cap[3], cap[1], cap[2], Math.signum(cap[0]), 0}).toArray(double[][]::new);
            case PLATES -> java.util.stream.IntStream.range(0, plates.length).filter(i -> plates[i] != null)
                    .mapToObj(i -> new double[] {0, plates[i].y(), plates[i].z(), 0, i == 0 ? -1 : 1}).toArray(double[][]::new);
        };
    }
}
