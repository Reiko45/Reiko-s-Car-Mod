package com.reiko.cars.grips;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.Job;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * Everything there is to choose about a steering wheel, or a gear lever, of somebody's own: each is a number from 0 to its {@link #most}. They're saved in the order
 * they're in here, so whatever's new goes at the end of its kind's, and nothing's ever taken out.
 */
public enum Choice {
    // ---- a steering wheel's ----
    /** How far out the rim is, at nine places from the top of it to the bottom: the other side's the same. {@link #ROUND} is round. */
    OUT_0(true, 31, 22), OUT_1(true, 31, 22), OUT_2(true, 31, 22), OUT_3(true, 31, 22), OUT_4(true, 31, 22), OUT_5(true, 31, 22), OUT_6(true, 31, 22), OUT_7(true, 31, 22), OUT_8(true, 31, 22),
    /** How wide it is all the way across, from 26 centimeters in twos; and how thick the rim is. */
    SIZE(true, 12, 5), THICK(true, 7, 3),
    /** How much of the rim's left out at the top, and at the bottom, an eighth of half a turn at a time. */
    OPEN_TOP(true, 4, 0), OPEN_BOTTOM(true, 3, 0),
    GRIP(true, 5, 0), STUFF(true, Stuff.values().length - 1, 2), STUFF_COLOR(true, 31, 0),
    /** What's over the rim, from the top down: {@link #BARE}, or the first or second covering. */
    ZONE_0(true, 2, 1), ZONE_1(true, 2, 1), ZONE_2(true, 2, 1), ZONE_3(true, 2, 1), ZONE_4(true, 2, 1),
    COVER_A(true, Covering.values().length - 1, 0), COLOR_A(true, 31, 0), COVER_B(true, Covering.values().length - 1, 1), COLOR_B(true, 31, 1),
    STITCH(true, 5, 1), THREAD(true, 31, 12),
    /** What marks the top of the rim, so it's plain when the wheels are straight. */
    MARK(true, 2, 0), MARK_COLOR(true, 31, 15),
    /** Whether there's a spoke straight up, and then every 30 degrees round to straight down, with one just like it on the other side. */
    SPOKE_0(true, 1, 0), SPOKE_1(true, 1, 0), SPOKE_2(true, 1, 0), SPOKE_3(true, 1, 1), SPOKE_4(true, 1, 0), SPOKE_5(true, 1, 0), SPOKE_6(true, 1, 1),
    SPOKES(true, 5, 0), SPOKES_WIDE(true, 3, 1), SPOKES_STUFF(true, Stuff.values().length - 1, 8), SPOKES_COLOR(true, 31, 0),
    /** How far the middle's sunk in behind the rim. */
    DISH(true, 6, 1),
    HUB(true, 3, 0), HUB_COLOR(true, 31, 0), FACE(true, 3, 0), EMBLEM(true, Stamp.EMBLEMS.length - 1, 0), LETTER_0(true, 36, 0), LETTER_1(true, 36, 0), LETTER_2(true, 36, 0), INK(true, 31, 4),
    PADDLES(true, 1, 0), SPINNER(true, 1, 0),
    /** How many buttons there are on each side of the middle, and what each does: the top left one, the top right, and the two under those. */
    BUTTONS(true, 2, 0), JOB_0(true, Job.values().length - 1, Job.LEFT.ordinal()), JOB_1(true, Job.values().length - 1, Job.RIGHT.ordinal()), JOB_2(true, Job.values().length - 1, Job.RADIO.ordinal()),
    JOB_3(true, Job.values().length - 1, Job.HAZARDS.ordinal()),

    // ---- a gear lever's ----
    /** How thick the knob is, at eight places from its foot to the top of it. */
    ROUND_0(false, 15, 5), ROUND_1(false, 15, 8), ROUND_2(false, 15, 9), ROUND_3(false, 15, 10), ROUND_4(false, 15, 10), ROUND_5(false, 15, 9), ROUND_6(false, 15, 7), ROUND_7(false, 15, 5),
    TALL(false, 7, 3),
    /** Whether it lies across the lever, like the top of a T. */
    ACROSS(false, 1, 0),
    SECTION(false, 5, 0), TWIST(false, 4, 0), KNOB_STUFF(false, Stuff.values().length - 1, 13), KNOB_COLOR(false, 31, 0),
    /** What's over it, from its foot up. */
    KNOB_ZONE_0(false, 2, 0), KNOB_ZONE_1(false, 2, 0), KNOB_ZONE_2(false, 2, 0),
    KNOB_COVER_A(false, Covering.values().length - 1, 0), KNOB_COLOR_A(false, 31, 0), KNOB_COVER_B(false, Covering.values().length - 1, 1), KNOB_COLOR_B(false, 31, 12),
    KNOB_STITCH(false, 5, 1), KNOB_THREAD(false, 31, 12),
    KNOB_FACE(false, 5, 2), KNOB_EMBLEM(false, Stamp.EMBLEMS.length - 1, 0), KNOB_LETTER_0(false, 36, 0), KNOB_LETTER_1(false, 36, 0), KNOB_LETTER_2(false, 36, 0), KNOB_GROUND(false, 31, 0), KNOB_INK(false, 31, 4),
    COLLAR(false, Stuff.values().length - 1, 8),
    /** How long the lever is, how it's bent towards whoever's driving, and what it's made of. */
    LEVER(false, 7, 4), LEAN(false, 2, 1), LEVER_STUFF(false, Stuff.values().length - 1, 8),
    BOOT(false, 3, 0), BOOT_COLOR(false, 31, 0), BASE(false, 2, 0), BASE_STUFF(false, Stuff.values().length - 1, 13), BASE_COLOR(false, 31, 1);

    /** What {@link #OUT_0} and the rest are for a rim that's as far out there as anywhere. */
    public static final int ROUND = 22;
    /** What a {@link #ZONE_0} can be. */
    public static final int BARE = 0;
    public static final int FIRST = 1;
    public static final int SECOND = 2;
    /** A {@link #GRIP}: how the rim's shaped for hands. */
    public static final int SMOOTH = 0;
    public static final int THUMBS = 1;
    public static final int FINGERS = 2;
    public static final int FACETED = 3;
    public static final int TWISTED = 4;
    public static final int BEADED = 5;
    /** A {@link #STITCH}. */
    public static final int NO_STITCH = 0;
    public static final int CROSS = 1;
    public static final int STRAIGHT = 2;
    public static final int HERRINGBONE = 3;
    public static final int LACE = 4;
    public static final int WHIP = 5;
    /** How {@link #SPOKES} are made. */
    public static final int SOLID = 0;
    public static final int DRILLED = 1;
    public static final int SLOTTED = 2;
    public static final int BANJO = 3;
    public static final int TWIN = 4;
    public static final int TAPERED = 5;
    /** What's in the middle: a horn button in a ring, a padded cover, a plain cap with screws in it, or a quick release. */
    public static final int BUTTON = 0;
    public static final int PAD = 1;
    public static final int CAP = 2;
    public static final int RELEASE = 3;
    /** What's on the {@link #FACE} of that, or on top of a knob. */
    public static final int PLAIN = 0;
    public static final int STAMPED = 1;
    public static final int LETTERED = 2;
    public static final int RINGED = 3;
    /** For a knob, there are the gears as well: four, five, or six. */
    public static final int GEARS_4 = 1;
    public static final int GEARS_5 = 2;
    public static final int GEARS_6 = 3;
    public static final int KNOB_STAMPED = 4;
    public static final int KNOB_LETTERED = 5;
    /** What a knob is, looked at from the end of it. */
    public static final int CIRCLE = 0;
    public static final int SQUARE = 1;
    public static final int HEXAGON = 2;
    public static final int OCTAGON = 3;
    public static final int FLUTED = 4;
    public static final int TRIANGLE = 5;
    /** What's round the foot of the lever. */
    public static final int GATHERED = 0;
    public static final int GATE = 1;
    public static final int BELLOWS = 2;
    public static final int OPEN = 3;
    /** And what it stands on. */
    public static final int CONSOLE = 0;
    public static final int PLATE = 1;
    public static final int TOWER = 2;

    public static final List<Choice> WHEEL = Arrays.stream(values()).filter(each -> each.wheel).toList();
    public static final List<Choice> KNOB = Arrays.stream(values()).filter(each -> !each.wheel).toList();
    /** How many places a rim's shape is set at, how many parts it can be covered in, and how many places there are for spokes. */
    public static final int OUTS = 9;
    public static final int ZONES = 5;
    public static final int SPOKE_PLACES = 7;
    public static final int ROUNDS = 8;
    public static final int KNOB_ZONES = 3;

    /** Whether it's about a wheel, and not a lever. */
    public final boolean wheel;
    public final int most;
    public final int usual;

    Choice(boolean wheel, int most, int usual) {
        this.wheel = wheel;
        this.most = most;
        this.usual = usual;
    }

    /** Which of its kind's it is. */
    int index() {
        return wheel ? ordinal() : ordinal() - WHEEL.size();
    }

    int bits() {
        // (There'll be more a button can do some day, and what's been drawn up by then still has to be read.)
        return this == JOB_0 || this == JOB_1 || this == JOB_2 || this == JOB_3 ? 6 : 32 - Integer.numberOfLeadingZeros(most);
    }

    public static Choice out(int which) {
        return values()[OUT_0.ordinal() + which];
    }

    public static Choice zone(boolean wheel, int which) {
        return values()[(wheel ? ZONE_0 : KNOB_ZONE_0).ordinal() + which];
    }

    public static Choice spoke(int which) {
        return values()[SPOKE_0.ordinal() + which];
    }

    public static Choice job(int which) {
        return values()[JOB_0.ordinal() + which];
    }

    public static Choice round(int which) {
        return values()[ROUND_0.ordinal() + which];
    }

    public static Choice letter(boolean wheel, int which) {
        return values()[(wheel ? LETTER_0 : KNOB_LETTER_0).ordinal() + which];
    }

    /** What a letter's number stands for: nothing for the first, then the letters and the digits. */
    public static char letter(int number) {
        return number == 0 ? ' ' : number <= 26 ? (char) ('A' + number - 1) : (char) ('0' + number - 27);
    }

    /** Whether what it's set to is a color: one of {@link DashColor}'s. */
    public boolean isColor() {
        return switch (this) {
            case STUFF_COLOR, COLOR_A, COLOR_B, THREAD, MARK_COLOR, SPOKES_COLOR, HUB_COLOR, INK, KNOB_COLOR, KNOB_COLOR_A, KNOB_COLOR_B, KNOB_THREAD, KNOB_GROUND, KNOB_INK, BOOT_COLOR, BASE_COLOR -> true;
            default -> false;
        };
    }

    /** Whether it's one of what things are made of. */
    public boolean isStuff() {
        return this == STUFF || this == SPOKES_STUFF || this == KNOB_STUFF || this == COLLAR || this == LEVER_STUFF || this == BASE_STUFF;
    }

    public boolean isCovering() {
        return this == COVER_A || this == COVER_B || this == KNOB_COVER_A || this == KNOB_COVER_B;
    }

    /** What it's called when it's set to {@code value}. */
    public Component says(int value) {
        if (isColor()) {
            return DashColor.values()[value].displayName();
        }
        if (isStuff()) {
            return Stuff.values()[value].displayName();
        }
        if (isCovering()) {
            return Covering.values()[value].displayName();
        }
        return switch (this) {
            case SIZE -> Component.translatable("grips.reikocars.centimeters", GripForm.centimeters(value));
            case THICK -> Component.translatable("grips.reikocars.millimeters", GripForm.millimeters(value));
            case EMBLEM, KNOB_EMBLEM -> Component.translatable("badge.reikocars.emblem." + Stamp.EMBLEMS[value]);
            case JOB_0, JOB_1, JOB_2, JOB_3 -> Job.values()[value].displayName();
            case KNOB_STITCH -> STITCH.says(value);
            case LETTER_0, LETTER_1, LETTER_2, KNOB_LETTER_0, KNOB_LETTER_1, KNOB_LETTER_2 -> Component.literal(String.valueOf(letter(value)));
            default -> Component.translatable("grips.reikocars." + key() + "." + value);
        };
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
