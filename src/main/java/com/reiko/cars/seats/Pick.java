package com.reiko.cars.seats;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.paint.Paint;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * Everything there is to choose about a seat of somebody's own: each is a number from 0 to its {@link #most}. They're saved in the order they're in here, so whatever's
 * new goes at the end, and nothing's ever taken out.
 */
public enum Pick {
    /** A seat to each, or one all the way across. */
    KIND(1, 0),
    /** How wide the back is, at six places from the hips to the top of it. */
    WIDE_0(15, 7), WIDE_1(15, 6), WIDE_2(15, 7), WIDE_3(15, 9), WIDE_4(15, 9), WIDE_5(15, 5),
    TALL(9, 5), RAKE(6, 2), THICK(5, 2),
    /** How far its sides come forward: at the waist, the ribs and the shoulders. */
    SIDE_LOW(7, 3), SIDE_MID(7, 3), SIDE_HIGH(7, 1), SIDE_WIDE(4, 2), LUMBAR(4, 1),
    /** And what's sat on: how far forward it goes, how wide it is there, how far its sides come up, and how high its front edge is. */
    LONG(6, 3), LAP_WIDE(7, 4), LAP_SIDE(6, 2), FRONT(4, 2),
    HEAD(5, 1), HEAD_TALL(4, 2), HEAD_WIDE(4, 2), ARMS(2, 0),
    FOAM(Foam.values().length - 1, 1), TUBE(Tube.values().length - 1, 0), TUBE_COLOR(0x35383E), BRACE(5, 1), BACK(2, 0), BASE(4, 0),
    FABRIC(Fabric.ALL.size() - 1, 1), STITCH(Stitch.ALL.size() - 1, 1), MAIN(0x2A2B2F), INSERT(0x3A3C42), THREAD(0x71777F), PIPING(2, 0), PIPING_COLOR(0xBCC1C9),
    SLOTS(3, 0), HARNESS(1, 0), HARNESS_COLOR(0xDC2C26),
    BADGE(2, 0), BADGE_AT(2, 0), EMBLEM(Stamp.EMBLEMS.length - 1, 0), LETTER_0(36, 0), LETTER_1(36, 0), LETTER_2(36, 0), LETTER_3(36, 0), BADGE_COLOR(0xF2F3F1);

    /** A {@link #KIND}. */
    public static final int BUCKET = 0;
    public static final int BENCH = 1;
    /** A {@link #HEAD}: none, on two posts, one piece with the back, with a wing either side of your head, an open hoop, or a roll strapped on. */
    public static final int NO_HEAD = 0;
    public static final int POSTS = 1;
    public static final int BUILT_IN = 2;
    public static final int WINGED = 3;
    public static final int HOOP = 4;
    public static final int ROLL = 5;
    /** What {@link #ARMS} there are: none, one towards the middle of the car, or both. */
    public static final int NO_ARMS = 0;
    public static final int ONE_ARM = 1;
    /** How the frame's {@link #BRACE}d, inside the hoop that goes round it. */
    public static final int BAR = 0;
    public static final int LADDER = 1;
    public static final int CROSS = 2;
    public static final int VEE = 3;
    public static final int DIAMOND = 4;
    public static final int NET = 5;
    /** What there is behind you: more of the cover, the frame for all to see, or a shell of what that's made of. */
    public static final int COVERED = 0;
    public static final int OPEN = 1;
    public static final int SHELL = 2;
    /** What it stands on. */
    public static final int RAILS = 0;
    public static final int BRACKETS = 1;
    public static final int PEDESTAL = 2;
    public static final int COILS = 3;
    public static final int LEGS = 4;
    /** What goes along its edges: nothing, a cord, or a double one. */
    public static final int NO_PIPING = 0;
    public static final int DOUBLE = 2;
    /** Holes for a harness: none, two, one wide one, or four round ones. */
    public static final int NO_SLOTS = 0;
    public static final int TWO_SLOTS = 1;
    public static final int WIDE_SLOT = 2;
    public static final int FOUR_HOLES = 3;
    /** What's sewn on it, and where: on the headrest, between the shoulders, or on the back of it. */
    public static final int NO_BADGE = 0;
    public static final int STAMPED = 1;
    public static final int LETTERED = 2;
    public static final int AT_HEAD = 0;
    public static final int AT_SHOULDERS = 1;
    public static final int BEHIND = 2;

    public static final List<Pick> ALL = List.of(values());
    /** How many places the width of the back's set at, and how many letters there's room for. */
    public static final int WIDES = 6;
    public static final int LETTERS = 4;

    public final int most;
    public final int usual;
    private final boolean color;

    Pick(int most, int usual) {
        this.most = most;
        this.usual = usual;
        this.color = false;
    }

    /** One that's a color: red, green and blue. */
    Pick(int usual) {
        this.most = 0xFFFFFF;
        this.usual = usual;
        this.color = true;
    }

    int bits() {
        // (There'll be more of some of these some day, and what's been drawn up by then still has to be read.)
        return switch (this) {
            case FOAM, TUBE, FABRIC, STITCH, HEAD, BRACE, BASE -> 5;
            default -> 32 - Integer.numberOfLeadingZeros(most);
        };
    }

    public static Pick wide(int which) {
        return ALL.get(WIDE_0.ordinal() + which);
    }

    public static Pick letter(int which) {
        return ALL.get(LETTER_0.ordinal() + which);
    }

    /** What a letter's number stands for: nothing for the first, then the letters and the digits. */
    public static char letterOf(int number) {
        return number == 0 ? ' ' : number <= 26 ? (char) ('A' + number - 1) : (char) ('0' + number - 27);
    }

    public static int numberOf(char letter) {
        char c = Character.toUpperCase(letter);
        return c >= 'A' && c <= 'Z' ? c - 'A' + 1 : c >= '0' && c <= '9' ? c - '0' + 27 : 0;
    }

    public boolean isColor() {
        return color;
    }

    /** Whether it's a matter of how much, and not of which. */
    public boolean isAmount() {
        return ordinal() >= WIDE_0.ordinal() && ordinal() <= FRONT.ordinal() || this == HEAD_TALL || this == HEAD_WIDE;
    }

    /** What it's called when it's set to {@code value}. */
    public Component says(int value) {
        if (color) {
            for (DashColor each : DashColor.values()) {
                if (each.rgb == value) {
                    return each.displayName();
                }
            }
            return Component.literal(Paint.hex(value));
        }
        return switch (this) {
            case FOAM -> Foam.values()[value].displayName();
            case TUBE -> Tube.values()[value].displayName();
            case FABRIC -> Fabric.ALL.get(value).displayName();
            case STITCH -> Stitch.ALL.get(value).displayName();
            case EMBLEM -> Component.translatable("badge.reikocars.emblem." + Stamp.EMBLEMS[value]);
            case RAKE -> Component.translatable("seats.reikocars.degrees", Math.round(SeatForm.rake(value)));
            case TALL -> Component.translatable("seats.reikocars.centimeters", Math.round(SeatForm.tall(value) * SeatForm.CENTIMETERS));
            case THICK -> Component.translatable("seats.reikocars.centimeters", Math.round(SeatForm.thick(value) * SeatForm.CENTIMETERS));
            case LONG -> Component.translatable("seats.reikocars.centimeters", Math.round((SeatForm.ahead(value) + SeatForm.BEHIND) * SeatForm.CENTIMETERS));
            case SIDE_WIDE, LUMBAR, FRONT, HEAD_TALL, HEAD_WIDE -> Component.translatable("seats.reikocars.much." + key() + "." + value);
            default -> Component.translatable("seats.reikocars.pick." + key() + "." + value);
        };
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
