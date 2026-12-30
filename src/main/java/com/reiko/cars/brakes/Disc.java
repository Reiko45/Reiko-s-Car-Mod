package com.reiko.cars.brakes;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.wheels.RimDesign;
import org.jetbrains.annotations.Nullable;

/**
 * One wheel's brake, on a car: what's asked of it, and what that does to it.
 *
 * @param design what somebody made it to, or null for one that came ready made
 * @param force its share of all the stopping the car's brakes do, 0 to 1; none for a wheel without one
 * @param holds how much heat it takes to make it a degree hotter, and how fast it's rid of it, both against an ordinary disc
 * @param limit how hot it can get before it warps, in degrees Celsius
 * @param shows whether there's a disc there, to see glow: a drum keeps it all to itself
 * @param warp how far out of true it is: see {@link Warp}
 */
public record Disc(@Nullable BrakeDesign design, float force, float holds, float cools, float limit, boolean shows, int warp) {
    /** What everything's as cold as when it's been left alone, in degrees Celsius. */
    public static final float COLD = 20.0F;
    /** From here on a disc can be seen to glow in the dark; and by here it's bright, and orange. */
    public static final float GLOWS = 460.0F;
    public static final float BRIGHT = 860.0F;
    /** As hot as one's ever let get. */
    public static final float MOST = 1250.0F;
    /** One that isn't there. */
    public static final Disc NONE = new Disc(null, 0.0F, 1.0F, 1.0F, 9000.0F, false, 0);

    /** {@code brake}, doing {@code force} of the stopping, behind {@code rim}. */
    public static Disc of(@Nullable Fitted brake, @Nullable Fitted rim, float force) {
        if (brake == null) {
            return NONE;
        }
        CustomPart part = brake.part();
        float airy = rim == null ? 1.3F : rim.part().design() instanceof RimDesign made ? openness(made) : 1.0F;
        if (part.design() instanceof BrakeDesign design) {
            return new Disc(design, force, design.holds(), design.cools() * airy, design.limit(), true, Warp.of(brake));
        }
        return switch (part.id()) {
            case "brake_drum" -> new Disc(null, force, 1.7F, 0.6F, 9000.0F, false, 0);
            case "brake_disc" -> new Disc(null, force, 1.0F, airy, 9000.0F, true, 0);
            case "brake_sport" -> new Disc(null, force, 1.35F, 1.4F * airy, 9000.0F, true, 0);
            case "brake_ceramic" -> new Disc(null, force, 1.2F, 1.6F * airy, 9000.0F, true, 0);
            default -> new Disc(null, force, 2.0F, 0.8F, 9000.0F, false, 0);
        };
    }

    /** How well air gets through {@code rim} to what's behind it. */
    private static float openness(RimDesign rim) {
        return switch (rim.spokes()) {
            case FAN -> 1.25F;
            case TURBINE -> 1.15F;
            case STRAIGHT, STAR, TWIN, SPLIT -> 1.05F;
            case MESH -> 0.95F;
            case HOLES -> 0.85F;
            case DISH -> 0.75F;
        };
    }

    /** Whether somebody made it themselves: only those mind how hot they are. */
    public boolean isHandmade() {
        return design != null;
    }

    /** How well it bites with its disc at {@code heat}, and soaking wet or not, against what it does at its best. */
    public float bites(float heat, boolean wet) {
        if (design == null) {
            return 1.0F;
        }
        return design.bite(heat) * Warp.bites(warp) * (wet && heat < 110.0F ? design.wet() : 1.0F);
    }

    /**
     * How hot it'll be in a twentieth of a second, from {@code heat}, going {@code pace} blocks a tick.
     *
     * @param soaked whether it's in water
     */
    public float cooled(float heat, double pace, boolean soaked) {
        if (heat <= COLD + 0.05F) {
            return COLD;
        }
        double ducted = design != null && design.backing() == BrakeDesign.Backing.DUCT ? 1.0 + Math.min(0.6, pace) : 1.0;
        double sheds = (1.0 + 3.2 * Math.min(1.6, pace) * ducted) * cools / 1300.0;
        // (Red hot, it's rid of it by shining, and more so the hotter it is.)
        double kelvin = (heat + 273.0) / 1000.0;
        double shines = heat < 300.0F ? 0.0 : kelvin * kelvin * kelvin * kelvin * 0.42;
        double off = ((heat - COLD) * sheds + shines) / Math.pow(holds, 0.8);
        if (soaked) {
            off += (heat - COLD) * 0.06;
        }
        return (float) Math.max(COLD, heat - off);
    }

    /** How bright it glows at {@code heat}, 0 to 1. */
    public static float glow(float heat) {
        float t = Math.clamp((heat - GLOWS) / (BRIGHT - GLOWS), 0.0F, 1.0F);
        return t * (1.6F - 0.6F * t);
    }

    /** The color of something that hot: nothing to see, then the darkest red, and through cherry and orange nearly to yellow. */
    public static int color(float heat) {
        float[] at = {GLOWS, 560.0F, 680.0F, 800.0F, 950.0F, 1150.0F};
        int[] color = {0x3A0500, 0x8E1404, 0xD8300A, 0xFF5E14, 0xFF9430, 0xFFD070};
        if (heat <= at[0]) {
            return color[0];
        }
        for (int i = 1; i < at.length; i++) {
            if (heat < at[i]) {
                return net.minecraft.util.FastColor.ARGB32.lerp((heat - at[i - 1]) / (at[i] - at[i - 1]), 0xFF000000 | color[i - 1], 0xFF000000 | color[i]) & 0xFFFFFF;
            }
        }
        return color[color.length - 1];
    }
}
