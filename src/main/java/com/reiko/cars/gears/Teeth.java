package com.reiko.cars.gears;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import java.util.Locale;

/**
 * Gears, by how many teeth they've got. The two shafts in a gearbox are always as far apart, so the two gears of a pair have sixty teeth between
 * them: the fewer the one that drives has, the more turns of the engine it takes for one of the shaft that goes out. A pinion turns
 * a ring of forty-one the same way.
 *
 * <p>How many the one that drives has is kept as the pair's {@link Fitted#setting}. One that nobody's cut is 0, and is whatever the case it's
 * put in came with in that place.
 */
public final class Teeth {
    /** The two gears of a pair have this many between them. */
    public static final int PAIR = 60;
    public static final int FEWEST = 12;
    public static final int MOST = 38;
    /** An axle's ring, and what its pinion can have. */
    public static final int RING = 41;
    public static final int FEWEST_PINION = 7;
    public static final int MOST_PINION = 17;
    /** The pinion most axles come with: 3.73 to 1. */
    public static final int PINION = 11;

    private static final int[] FOUR = {17, 21, 25, 30};
    private static final int[] FIVE = {14, 20, 25, 30, 33};
    private static final int[] SIX = {14, 19, 24, 28, 32, 36};
    private static final int[] SEQUENTIAL = {16, 21, 26, 30, 34, 37};
    private static final int[] HEAVY = {12, 15, 18, 22, 26, 30, 34, 38};

    private Teeth() {
    }

    public static boolean isGear(CustomPart part) {
        return part.kind() == PartKind.GEAR_PAIR || part.kind() == PartKind.RING_PINION;
    }

    public static int fewest(CustomPart part) {
        return part.kind() == PartKind.RING_PINION ? FEWEST_PINION : FEWEST;
    }

    public static int most(CustomPart part) {
        return part.kind() == PartKind.RING_PINION ? MOST_PINION : MOST;
    }

    /** Turns in for each turn out, with {@code teeth} on the gear that drives. */
    public static double ratio(CustomPart part, int teeth) {
        return part.kind() == PartKind.RING_PINION ? (double) RING / teeth : (double) (PAIR - teeth) / teeth;
    }

    /** What the pair in {@code slot} of {@code gearcase} would have if nobody had cut it. */
    public static int stock(CustomPart gearcase, PartSlot slot) {
        if (slot == PartSlot.RING_PINION) {
            return PINION;
        }
        int[] all = stock(gearcase);
        return all[Math.max(0, Math.min(all.length - 1, PartSlot.GEARS.indexOf(slot)))];
    }

    private static int[] stock(CustomPart gearcase) {
        return switch ((int) gearcase.stat("speeds")) {
            case 4 -> FOUR;
            case 5 -> FIVE;
            case 8 -> HEAVY;
            default -> gearcase.stat("sequential") > 0.0F ? SEQUENTIAL : SIX;
        };
    }

    /** The teeth the pair {@code gear} has in {@code slot} of {@code gearcase}. */
    public static int in(CustomPart gearcase, PartSlot slot, Fitted gear) {
        return gear.setting() == 0 ? stock(gearcase, slot) : Math.max(fewest(gear.part()), Math.min(most(gear.part()), gear.setting()));
    }

    /** "3.29". */
    public static String text(double ratio) {
        return String.format(Locale.ROOT, "%.2f", ratio);
    }

    /** "14/46", as gears are stamped. */
    public static String stamp(CustomPart part, int teeth) {
        return teeth + "/" + (part.kind() == PartKind.RING_PINION ? RING : PAIR - teeth);
    }
}
