package com.reiko.cars.crash;

import com.reiko.cars.car.CarDamage.Zone;
import net.minecraft.util.Mth;

/**
 * Where on a car something hit it, and how much of it that touched.
 *
 * @param x how far across the car the middle of it is: -1 at its left side, 1 at its right
 * @param z how far along: -1 at its back, 1 at its front
 * @param width the share of the side it hit that it touched, 0 (a post) to 1 (a wall)
 * @param low how much of that was down by the bumper, 0 to 1
 * @param high and how much up by the hood
 */
public record Hit(float x, float z, float width, float low, float high) {
    public Hit {
        x = Mth.clamp(x, -1.0F, 1.0F);
        z = Mth.clamp(z, -1.0F, 1.0F);
        width = Mth.clamp(width, 0.0F, 1.0F);
        low = Mth.clamp(low, 0.0F, 1.0F);
        high = Mth.clamp(high, 0.0F, 1.0F);
    }

    /** Against something flat all across {@code zone}. */
    public static Hit square(Zone zone) {
        return at(zone, 0.5F, 1.0F, 1.0F, 1.0F);
    }

    /** On {@code zone}, {@code place} of the way along it: from the car's left to its right on an end, from its front to its back on a side. */
    public static Hit at(Zone zone, float place, float width, float low, float high) {
        float along = place * 2.0F - 1.0F;
        return switch (zone) {
            case FRONT -> new Hit(along, 1.0F, width, low, high);
            case REAR -> new Hit(along, -1.0F, width, low, high);
            case LEFT -> new Hit(-1.0F, -along, width, low, high);
            case RIGHT -> new Hit(1.0F, -along, width, low, high);
        };
    }

    /** Which side it's on: the one it's nearest the edge of. */
    public Zone zone() {
        return Math.abs(z) >= Math.abs(x) ? z >= 0.0F ? Zone.FRONT : Zone.REAR : x < 0.0F ? Zone.LEFT : Zone.RIGHT;
    }

    /** How far along {@code zone} it is, 0 to 1, as {@link com.reiko.cars.bodyshop.PanelWork}'s spots run. */
    public float place(Zone zone) {
        return (zone == Zone.FRONT || zone == Zone.REAR ? x + 1.0F : 1.0F - z) / 2.0F;
    }

    /** How much of {@code zone} it touched: only the corner, of a side that isn't the one it hit. */
    public float width(Zone zone) {
        return zone == zone() ? width : Math.min(width, 0.15F);
    }
}
