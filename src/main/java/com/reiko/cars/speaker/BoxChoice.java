package com.reiko.cars.speaker;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * Everything there is to choose about a speaker box of somebody's own: each is a number from 0 to its {@link #most}. They're saved in the order they're in here, so
 * whatever's new goes at the end, and nothing's ever taken out.
 */
public enum BoxChoice {
    /** How wide, how tall and how deep it is, in steps of two centimeters; and how much less deep at the top, for leaning back. */
    WIDE(BoxDesign.WIDEST, 24), TALL(BoxDesign.TALLEST, 8), DEEP(BoxDesign.DEEPEST, 9), SLANT(15, 0),
    /** {@link BoxTuning#SEALED}, {@link BoxTuning#PORTED} or {@link BoxTuning#BANDPASS}; and how much of that last is behind the speakers. */
    KIND(2, 0), SPLIT(6, 3),
    WOOD(BoxWood.values().length - 1, 0), WALL(3, 1), BRACES(3, 0), STUFFING(3, 0),
    /** Whether the speakers look up, and not back at whoever's opened the trunk. */
    UP(1, 0),
    /** How many speakers there are, less one; how big, how they're made, and what of. */
    CONES(7, 0), SIZE(4, 2), MODEL(3, 1),
    CONE(4, 0), CONE_COLOR(31, 1), SURROUND(31, 0), CAP(2, 0), CAP_COLOR(31, 0), EMBLEM(Stamp.EMBLEMS.length, 0), RING(31, 0),
    /** None, two or four little ones for everything that isn't bass. */
    TWEETERS(2, 0),
    /** How many ports there are, less one; whether they're slots; and how big and how long each is, in centimeters. */
    PORTS(3, 0), SLOT(1, 0), PORT_WIDE(20, 5), PORT_LONG(126, 26), PORT_COLOR(31, 0),
    COVER(5, 1), COLOR(31, 1), CORNERS(3, 0), CORNER_COLOR(31, 3),
    GRILLE(3, 0),
    LIGHT(3, 0), LIGHT_COLOR(31, 22),
    INK(31, 3), LETTER_0(36, 0), LETTER_1(36, 0), LETTER_2(36, 0), LETTER_3(36, 0), LETTER_4(36, 0), LETTER_5(36, 0);

    /** What a {@link #CONE} is made of. */
    public static final int PAPER = 0;
    public static final int POLY = 1;
    public static final int WOVEN = 2;
    public static final int CARBON = 3;
    public static final int METAL = 4;
    /** What's in the middle of it. */
    public static final int DOME = 0;
    public static final int FLAT = 1;
    public static final int BULLET = 2;
    /** What the outside's {@link #COVER covered} in. */
    public static final int BARE = 0;
    public static final int CARPET = 1;
    public static final int VINYL = 2;
    public static final int QUILTED = 3;
    public static final int GLOSS = 4;
    public static final int TREAD = 5;
    /** What's on its {@link #CORNERS}. */
    public static final int NO_CORNERS = 0;
    public static final int CAPS = 1;
    public static final int EDGED = 2;
    public static final int STUDDED = 3;
    /** What's in front of the speakers. */
    public static final int NO_GRILLE = 0;
    public static final int MESH = 1;
    public static final int BARS = 2;
    public static final int WAFFLE = 3;
    /** Where there's {@link #LIGHT}: round each speaker, along the edges, or inside. */
    public static final int NO_LIGHT = 0;
    public static final int RINGS = 1;
    public static final int EDGES = 2;
    public static final int INSIDE = 3;

    public static final List<BoxChoice> ALL = List.of(values());
    public static final int LETTERS = 6;

    public final int most;
    public final int usual;

    BoxChoice(int most, int usual) {
        this.most = most;
        this.usual = usual;
    }

    int bits() {
        // (There'll be more to make them out of some day, and more pictures, and what's been drawn up by then still has to be read.)
        return this == WOOD || this == EMBLEM ? 6 : 32 - Integer.numberOfLeadingZeros(most);
    }

    public static BoxChoice letter(int which) {
        return ALL.get(LETTER_0.ordinal() + which);
    }

    /** What a letter's number stands for: nothing for the first, then the letters and the digits. */
    public static char character(int number) {
        return number == 0 ? ' ' : number <= 26 ? (char) ('A' + number - 1) : (char) ('0' + number - 27);
    }

    /** Whether it's a color: one of {@link DashColor}'s. */
    public boolean isColor() {
        return switch (this) {
            case CONE_COLOR, SURROUND, CAP_COLOR, RING, PORT_COLOR, COLOR, CORNER_COLOR, LIGHT_COLOR, INK -> true;
            default -> false;
        };
    }

    /** Whether changing it changes where there's room for what's on the front. */
    boolean isSize() {
        return switch (this) {
            case WIDE, TALL, DEEP, SLANT, UP, WALL, CONES, SIZE, KIND, PORTS, SLOT, PORT_WIDE, TWEETERS -> true;
            default -> ordinal() >= LETTER_0.ordinal();
        };
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What {@code value} of it is called. */
    public Component says(int value) {
        return switch (this) {
            case WIDE -> centimeters(BoxDesign.LEAST_WIDE + value * 2);
            case TALL -> centimeters(BoxDesign.LEAST_TALL + value * 2);
            case DEEP -> centimeters(BoxDesign.LEAST_DEEP + value * 2);
            case SLANT -> value == 0 ? Component.translatable("speaker.reikocars.slant.none") : centimeters(value * 2);
            case SPLIT -> Component.translatable("speaker.reikocars.percent", Math.round(BoxDesign.behind(value) * 100.0F));
            case WOOD -> BoxWood.values()[value].displayName();
            case WALL -> Component.translatable("speaker.reikocars.millimeters", Math.round(BoxDesign.WALLS[value] * 10.0F));
            case CONES, PORTS -> Component.literal(Integer.toString(value + 1));
            case SIZE -> Component.translatable("speaker.reikocars.inches", Woofer.INCHES[value]);
            case MODEL -> Woofer.values()[value].displayName();
            case EMBLEM -> value == 0 ? Component.translatable("speaker.reikocars.emblem.none") : Component.translatable("badge.reikocars.emblem." + Stamp.EMBLEMS[value - 1]);
            case PORT_WIDE -> centimeters(5 + value); // (for a round one)
            case PORT_LONG -> centimeters(BoxDesign.SHORTEST_PORT + value);
            default -> isColor() ? DashColor.values()[value].displayName() : ordinal() >= LETTER_0.ordinal() ? Component.literal(Character.toString(character(value)))
                    : Component.translatable("speaker.reikocars." + key() + "." + value);
        };
    }

    static Component centimeters(int much) {
        return Component.translatable("speaker.reikocars.centimeters", much);
    }
}
