package com.reiko.cars.sheet;

import com.reiko.cars.machining.Rank;
import net.minecraft.util.Mth;

/**
 * How well a hand does at a Sheet Metal Bench. What's drawn along the metal has a pace to be kept to: too quick and it's skimped, too slow and it's
 * overdone. What's laid on it from corner to corner is pressed, cut or welded once, by stopping a needle that swings back and forth near its middle.
 * The more practice, the more room there is on either side. {@code even} is how it came out, from 0 to 100.
 */
public final class Handwork {
    /** The shortest there's any point to, in the pattern's pixels: a line's length, and a side of what's laid on. */
    public static final float SHORTEST = 1.0F;
    public static final float SMALLEST = 1.4F;
    /** What one go with a planishing hammer does for an uneven spot, and how good that can ever get it. */
    public static final int PLANISH = 7;
    public static final int PLANISHED = 88;
    /** How long the hammer takes, in ticks. */
    public static final int HAMMER_TICKS = 5;
    /** What a stroke's good for that can't have been done in the time it was, whoever says so. */
    private static final int HURRIED = 30;

    private Handwork() {
    }

    /** How fast {@code tool} should go along, in the pattern's pixels a second. */
    public static float pace(SheetTool tool) {
        return switch (tool) {
            case BRAKE -> 9.0F;
            case BEAD -> 10.0F;
            case FIN -> 6.0F;
            case RIVETS -> 8.0F;
            default -> 7.0F;
        };
    }

    /** How far off that it can be either way with nothing the worse for it, as a share of it. */
    public static float room(Rank rank) {
        return 0.26F + 0.05F * rank.ordinal();
    }

    /** What going along at {@code pace} is good for, of what it should be: 0 to 100. */
    public static float score(SheetTool tool, float pace, Rank rank) {
        float off = Math.abs(pace / pace(tool) - 1.0F) - room(rank);
        return Mth.clamp(100.0F - Math.max(0.0F, off) * 120.0F, 0.0F, 100.0F);
    }

    /** Where the needle is {@code millis} after it was let go: from -1 to 1, and it's best at 0. */
    public static float needle(long millis, Rank rank) {
        float turns = millis / 1000.0F * (0.62F - 0.05F * rank.ordinal());
        float in = turns - Mth.floor(turns);
        float swing = in < 0.5F ? 4.0F * in - 1.0F : 3.0F - 4.0F * in; // (it starts from one side)
        // A little slower at its ends than through the middle, as things that swing are.
        return Mth.sin(swing * Mth.HALF_PI);
    }

    /** How far the needle can be from the middle with nothing the worse for it. */
    public static float needleRoom(Rank rank) {
        return 0.09F + 0.03F * rank.ordinal();
    }

    /** What stopping the needle at {@code at} is good for. */
    public static float needleScore(float at, Rank rank) {
        return Mth.clamp(100.0F - Math.max(0.0F, Math.abs(at) - needleRoom(rank)) * 110.0F, 0.0F, 100.0F);
    }

    /** How long {@code stroke} is, in {@code panel}'s pattern's pixels. */
    public static float length(Panel panel, Stroke stroke) {
        float ax = stroke.x0() / 255.0F * panel.width;
        float ay = stroke.y0() / 255.0F * panel.height;
        float bx = stroke.x1() / 255.0F * panel.width;
        float by = stroke.y1() / 255.0F * panel.height;
        float cx = stroke.x2() / 255.0F * panel.width;
        float cy = stroke.y2() / 255.0F * panel.height;
        return Mth.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay)) + Mth.sqrt((cx - bx) * (cx - bx) + (cy - by) * (cy - by));
    }

    /** Whether there's enough of {@code stroke} to be worth doing. */
    public static boolean isEnough(Panel panel, Stroke stroke) {
        if (stroke.tool().drawn) {
            return length(panel, stroke) >= SHORTEST;
        }
        return Math.abs(stroke.x2() - stroke.x0()) / 255.0F * panel.width >= SMALLEST && Math.abs(stroke.y2() - stroke.y0()) / 255.0F * panel.height >= SMALLEST;
    }

    /** {@code stroke} as it's put on {@code panel}: no more even than there's been time for in {@code millis}, and only where that panel has places. */
    static Stroke checked(Panel panel, Stroke stroke, long millis, Rank rank) {
        int even = stroke.even();
        if (stroke.tool().drawn && millis < length(panel, stroke) / (pace(stroke.tool()) * (1.0F + room(rank))) * 800.0F) {
            even = Math.min(even, HURRIED);
        }
        boolean hood = panel == Panel.HOOD;
        return new Stroke(stroke.tool(), hood ? Stroke.FRONT : stroke.ends(), hood && stroke.mirrored(), stroke.backward(), stroke.round(), stroke.x0(), stroke.y0(), stroke.x1(), stroke.y1(),
                stroke.x2(), stroke.y2(), stroke.broad(), stroke.from(), stroke.to(), even);
    }
}
