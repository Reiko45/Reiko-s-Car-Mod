package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.Place;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A battery that's built up on a motorcycle: a case on the backbone, where the gas tank would be, with the same modules in it that cars have, what
 * looks after those on its lid, and what keeps them cool hung under the backbone in front. It's as long as what's in it, whatever the frame's like, so a
 * long one needs a long backbone. (Where it all goes is the same sums as in bike_electric.py, along the backbone from the front of the case.)
 */
public final class BikePack {
    /** The most modules there's room for in any of them. */
    public static final int MOST = 6;
    /** A module, how far over the middle of the backbone a case's floor is, how thick its lid is, and how far apart modules stand in a row. */
    private static final float WIDE = 3.6F;
    private static final float TALL = 1.6F;
    private static final float DEEP = 4.2F;
    private static final float LOW = 0.55F;
    private static final float LID = 0.55F;
    private static final float PITCH = TALL + 0.12F;

    private BikePack() {
    }

    /** Whether {@code part} is something of a car's battery that a motorcycle can have as well: modules, what looks after them, what cools them, and somewhere to plug in. */
    public static boolean isShared(CustomPart part) {
        return switch (part.kind()) {
            case PACK_MODULE, PACK_MANAGER, PACK_COOLER, CHARGE_PORT -> !part.isBike() && !part.isFarm();
            default -> false;
        };
    }

    /** How many modules the biggest case that goes on a backbone with room for a tank as long as {@code backbone} takes. (What each of them wants is its stat "spine".) */
    public static int room(float backbone) {
        return backbone >= 7.4F ? MOST : backbone >= 5.1F ? 2 : 0;
    }

    private static float length(int modules) {
        return modules == 2 ? DEEP + 0.9F : PITCH * 4 + 0.6F;
    }

    /** How far along the backbone the front of the case with room for {@code modules} is. */
    private static float start(BikeStance is, int modules) {
        return 0.95F + Math.max(0.0F, is.tank() - length(modules)) * 0.35F;
    }

    /** Somewhere {@code y} over the backbone and {@code s} along it. */
    private static Place on(BikeStance is, String model, float x, float y, float s, boolean turned) {
        float falls = com.reiko.cars.bikeparts.BikePartShapes.falls(is);
        float cos = (float) Math.cos(Math.toRadians(falls));
        float sin = (float) Math.sin(Math.toRadians(falls));
        return new Place(model, x, is.backY + y * cos - s * sin, is.backZ + y * sin + s * cos, false, turned, falls);
    }

    /** Where {@code slot}'s part goes on {@code frame}, with a case for {@code modules} on it; or null if there's no room for it in that. */
    @Nullable
    static Place place(FrameKind frame, PartSlot slot, int modules) {
        BikeStance is = BikeStance.of(frame);
        float start = start(is, modules);
        float top = LOW + 0.1F + (modules == 2 ? 2 * (TALL + 0.08F) : WIDE);
        return switch (slot.kind) {
            case TANK -> on(is, "one", 0.0F, 0.0F, start, false);
            case PACK_MODULE -> {
                int i = PartSlot.MODULES.indexOf(slot);
                if (i >= modules) {
                    yield null;
                }
                // One on the other; or in a row like books, and then one down each side.
                yield modules == 2 ? on(is, "one", 0.0F, LOW + 0.1F + i * (TALL + 0.08F), start + 0.45F + DEEP / 2.0F, false)
                        : i < 4 ? on(is, "up", 0.0F, LOW + 0.1F + WIDE / 2.0F, start + 0.36F + i * PITCH, false)
                        : on(is, "side", i == 4 ? 0.78F : -0.78F, LOW - 0.35F - WIDE / 2.0F, start + 1.5F + DEEP / 2.0F, i == 5);
            }
            case PACK_MANAGER -> on(is, "one", 0.0F, top + LID, start + length(modules) * 0.5F, false);
            case PACK_COOLER -> on(is, "bike", 0.0F, 0.0F, start + 0.55F, false);
            default -> null;
        };
    }

    /** Where it's plugged in: on the right, where there's no chain, under the front of the seat and over what holds the pegs; {@code out} is how far out what's over that is. */
    static Place port(FrameKind frame, float out) {
        BikeStance is = BikeStance.of(frame);
        return new Place("bike", Math.max(2.75F, out), Math.max(is.pivotY + 2.4F, is.seat - 2.3F), is.pivotZ - 0.6F, false, true);
    }
}
