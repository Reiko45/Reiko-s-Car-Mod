package com.reiko.cars.nitrous;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Bottles of nitrous that have been rolled to size: how many there are side by side, how {@code wide} and how {@code far} long each of them is, as the number of
 * each on its list, and how well they stood up to being {@code tested}. It's all kept in one number, in {@link Fitted#setting}.
 */
public record BottleShape(int count, int wide, int far, Tested tested) {
    /** What's known of how strong they are: as they came, never tried since they were rolled, or pumped up to see; and pumped to the very mark. */
    public enum Tested {
        FACTORY(1.0, 1.0), NEVER(0.84, 1.0), GOOD(1.0, 1.0), FINE(1.06, 1.04);

        /** What they take before their disc goes, and what goes in them, against ones off the bench. */
        public final double holds;
        public final double fills;

        Tested(double holds, double fills) {
            this.holds = holds;
            this.fills = fills;
        }

        public Component displayName() {
            return Component.translatable("nitrous.reikocars.tested." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final int MOST = 4;
    public static final int WIDTHS = 16;
    public static final int LENGTHS = 32;
    private static final int SET = 1 << 13;
    private static final int NARROWEST = 10;
    private static final int SHORTEST = 26;
    private static final int LONGER = 2;
    /** How thick their walls are, both sides, in centimeters; how much of their length the ends take up, in widths; and the pounds that go in a cubic centimeter. */
    private static final double WALLS = 1.2;
    private static final double ENDS = 0.55;
    private static final double POUNDS = 0.00113;
    /** Pixels to a centimeter: the cars are drawn 16 to a block. */
    public static final double PIXEL = 0.16;
    /** What there is between one and the next, and in front of them for their valves, in pixels. */
    public static final float GAP = 0.35F;
    public static final float VALVE = 1.9F;
    /** The ones that come off the Parts Bench: ten pounds, as most are. */
    private static final BottleShape ORDINARY = new BottleShape(1, 9, 10, Tested.FACTORY);

    public BottleShape {
        count = Mth.clamp(count, 1, MOST);
        wide = Mth.clamp(wide, 0, WIDTHS - 1);
        far = Mth.clamp(far, 0, LENGTHS - 1);
    }

    public static BottleShape of(Fitted bottles) {
        return of(bottles.setting());
    }

    public static BottleShape of(int setting) {
        return !isSet(setting) ? ORDINARY : new BottleShape((setting & 3) + 1, setting >> 2 & 15, setting >> 6 & 31, Tested.values()[setting >> 11 & 3]);
    }

    public static boolean isSet(int setting) {
        return (setting & SET) != 0;
    }

    public int setting() {
        return SET | count - 1 | wide << 2 | far << 6 | tested.ordinal() << 11;
    }

    /** With one of its numbers changed: 0 how many, 1 how wide, 2 how long. */
    public BottleShape with(int side, int size) {
        return new BottleShape(side == 0 ? size : count, side == 1 ? size : wide, side == 2 ? size : far, tested);
    }

    public BottleShape tested(Tested how) {
        return new BottleShape(count, wide, far, how);
    }

    /** How wide and how long one is, in centimeters. */
    public int across() {
        return NARROWEST + wide;
    }

    public int length() {
        return SHORTEST + LONGER * far;
    }

    /** The biggest number on a list that's no more than {@code cm}, or -1 if they all are. */
    public static int widest(double cm) {
        return (int) Math.min(WIDTHS - 1, Math.floor(cm + 0.01) - NARROWEST);
    }

    public static int longest(double cm) {
        return (int) Math.min(LENGTHS - 1, Math.floor((cm + 0.01 - SHORTEST) / LONGER));
    }

    /** How many pounds go in one of them, and in all of them together. */
    public double each() {
        double in = across() - WALLS;
        return Math.max(0.5, Math.round(POUNDS * Math.PI / 4.0 * in * in * Math.max(2.0, length() - ENDS * across()) * tested.fills * 10.0) / 10.0);
    }

    public double pounds() {
        return each() * count;
    }

    /** What they weigh empty, in kilograms: a wide one needs thicker walls. */
    public double mass(CustomPart bottle) {
        double d = across() / 100.0;
        double l = length() / 100.0;
        return count * (0.6 + Math.PI * d * (l + d * 0.5) * 100.0 * d * bottle.stat("shell"));
    }

    /** What it takes to roll them, in ingots: a pair at least. */
    public int ingots() {
        double d = across() / 100.0;
        double l = length() / 100.0;
        return Math.max(2, (int) Math.ceil(count * Math.PI * d * (l + d * 0.5) * 11.0));
    }

    /** The pounds to the square inch their disc lets go at. */
    public double bursts(CustomPart bottle) {
        return bottle.stat("bursts") * tested.holds;
    }

    /** "2 x 10 lb (18 x 50 cm)". */
    public Component text() {
        return Component.translatable(count > 1 ? "nitrous.reikocars.size.bottles" : "nitrous.reikocars.size.bottle", count, pounds(each()), across(), length());
    }

    public static String pounds(double much) {
        return much == Math.rint(much) ? Integer.toString((int) much) : String.format(Locale.ROOT, "%.1f", much);
    }

    // ---- where they go ----

    /** All of them side by side, and how long they are with their valves on, in the pixels a car's drawn in. */
    public float row() {
        return (float) (count * across() * PIXEL) + (count - 1) * GAP;
    }

    public float deep() {
        return (float) (length() * PIXEL) + VALVE;
    }

    /** The room there is for them on {@code frame}, in pixels: between its back wheels, and from the seats to its tail; none where there's nowhere for a bottle. */
    public static float[] room(FrameKind frame) {
        List<Place> spots = frame.places(PartSlot.NITROUS.id());
        if (spots.isEmpty()) {
            return new float[2];
        }
        return new float[] {Math.min(16.0F, 2.0F * (frame.width - 5.0F)), Mth.clamp(frame.tail - front(frame) - 1.4F, 7.0F, 16.2F)};
    }

    /** How far back the front of them is: just behind the seats. */
    public static float front(FrameKind frame) {
        return frame.places(PartSlot.NITROUS.id()).getFirst().z() - 3.3F;
    }

    /** How far to the right the middle of the row is, on {@code frame}: as near where a kit's bottle goes as leaves them clear of the wheels. */
    public float middle(FrameKind frame) {
        return Math.min(frame.places(PartSlot.NITROUS.id()).getFirst().x(), room(frame)[0] * 0.5F - row() * 0.5F);
    }

    /** Why these don't go on {@code frame}, or null if they do. */
    @Nullable
    public Component refusal(FrameKind frame, CustomPart bottle) {
        float[] room = room(frame);
        if (row() > room[0] + 0.1F) {
            return Component.translatable("custom.reikocars.bottles_too_wide", bottle.displayName(), Math.round(row() / PIXEL), Math.round(room[0] / PIXEL));
        }
        return deep() > room[1] + 0.1F ? Component.translatable("custom.reikocars.bottles_too_long", bottle.displayName(), length(), (int) ((room[1] - VALVE) / PIXEL)) : null;
    }
}
