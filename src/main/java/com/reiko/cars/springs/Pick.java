package com.reiko.cars.springs;

import com.reiko.cars.dashboard.DashColor;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;

/**
 * Everything there is to choose about springs, shocks and forks of somebody's own: each is a number from 0 to its {@link #most}, and some are for more than one of them.
 * They're saved in the order they're in here, so whatever's new goes at the end, and nothing's ever taken out.
 */
public enum Pick {
    /** How thick the wire is, from 9 mm in halves; how wide the coil is across the middle of that, from 80 mm in fives; how many turns of it do any work, from 3 in halves; and how long it is with nothing on it, from 200 mm in tens. */
    WIRE("s", 24, 7), WIDTH("s", 14, 6), TURNS("s", 18, 6), LENGTH("s", 30, 13),
    STEEL("s", Steel.values().length - 1, 0),
    WOUND("sc", 2, 0),
    FORM("s", 3, 0),

    /** How a shock's made, and how wide inside its tube is. */
    MAKE("dc", 3, 0), BODY("dc", 4, 1),
    OIL("dfc", 8, 3),
    /** How hard it is to push together, and to pull apart: the shims on each side of the piston. */
    SQUASH("dfc", 10, 5), REBOUND("dfc", 10, 5),
    /** How much gas is behind the oil, two bar at a time. */
    GAS("dc", 12, 3),
    /** How far it goes in. */
    STROKE("df", 6, 2),

    /** How stiff a motorcycle's springs are. */
    RATE("fc", 24, 8),
    /** How much longer than usual a fork is, half a pixel at a time ({@link #USUAL_LONG} is none); and a shock for the back, that holds that up. */
    LONG("f", 12, 2), HIGH("c", 8, 3),
    /** How thick a fork's tubes are; whether they're the wrong way up; and how high the oil is in them. */
    TUBE("f", 5, 2), FLIP("f", 1, 0), LEVEL("f", 8, 4),

    /** What there is to turn: nothing, one thing, or all there is. */
    KNOBS("dfc", 2, 0),
    /** What's over it, to keep the mud off. */
    COVER("dfc", 3, 0),
    /** What its metal's been given. */
    FINISH("dfc", 3, 0),
    COLOR("sdfc", 31, DashColor.RED.ordinal()), COVER_COLOR("dfc", 31, DashColor.BLACK.ordinal());

    public static final int USUAL_LONG = 2;
    public static final int USUAL_HIGH = 3;
    /** What {@link #WOUND} can be: the same all the way up, closer and closer together, or two springs in one. */
    public static final int EVEN = 0;
    public static final int PROGRESSIVE = 1;
    public static final int DUAL = 2;
    /** And {@link #FORM}. */
    public static final int STRAIGHT = 0;
    public static final int BARREL = 1;
    public static final int WAISTED = 2;
    public static final int CONE = 3;
    /** And {@link #MAKE}: one tube inside another; one tube, with gas behind a piston of its own; the same with that in a bottle on a hose; or with pipes down the outside. */
    public static final int TWIN_TUBE = 0;
    public static final int MONO_TUBE = 1;
    public static final int BOTTLE = 2;
    public static final int BYPASS = 3;
    /** And {@link #KNOBS}. */
    public static final int NO_KNOBS = 0;
    public static final int ONE_KNOB = 1;
    public static final int ALL_KNOBS = 2;
    /** And {@link #COVER}: nothing, rubber bellows, a tube of tin, or a plate in front. */
    public static final int BARE = 0;
    public static final int BOOTS = 1;
    public static final int SHROUD = 2;
    public static final int GUARD = 3;
    /** And {@link #FINISH}. */
    public static final int BRUSHED = 0;
    public static final int CHROME = 1;
    public static final int BLACK = 2;
    public static final int GOLD = 3;

    private static final Map<What, List<Pick>> FOR = new EnumMap<>(What.class);

    static {
        for (What what : What.values()) {
            FOR.put(what, Arrays.stream(values()).filter(pick -> pick.isFor(what)).toList());
        }
    }

    private final String whose;
    public final int most;
    /** What it is when nobody's said. */
    final int usual;

    Pick(String whose, int most, int usual) {
        this.whose = whose;
        this.most = most;
        this.usual = usual;
    }

    public static List<Pick> of(What what) {
        return FOR.get(what);
    }

    public boolean isFor(What what) {
        return whose.indexOf(what.letter) >= 0;
    }

    int bits() {
        return 32 - Integer.numberOfLeadingZeros(most);
    }

    public boolean isColor() {
        return this == COLOR || this == COVER_COLOR;
    }

    /** Whether it's one of a few things, each with a name, and not so much of something. */
    public boolean isNamed() {
        return switch (this) {
            case STEEL, WOUND, FORM, MAKE, FLIP, KNOBS, COVER, FINISH -> true;
            default -> false;
        };
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What it's about, for its row on the screen. */
    public Component displayName(What what) {
        return Component.translatable("springs.reikocars.pick." + (this == COLOR && what != What.SPRINGS ? "color." + what.key() : key()));
    }

    /** What it's called when it's set to {@code value}, on one of {@code what}. */
    public Component says(What what, int value) {
        if (isColor()) {
            return DashColor.values()[value].displayName();
        }
        if (this == STEEL) {
            return Steel.values()[value].displayName();
        }
        return switch (this) {
            case WIRE -> unit("mm", tenths(SpringSums.wire(value)));
            case WIDTH -> unit("mm", tenths(SpringSums.width(value)));
            case TURNS -> unit("turns", tenths(SpringSums.turns(value)));
            case LENGTH -> unit("mm", tenths(SpringSums.length(value)));
            case BODY -> unit("mm", tenths(DamperSums.bore(value)));
            case OIL -> unit("oil", tenths(DamperSums.oil(value)));
            case SQUASH, REBOUND -> unit(value == 0 ? "shim" : "shims", Integer.toString(value + 1));
            case GAS -> value == 0 ? Component.translatable("springs.reikocars.gas.0") : unit("bar", tenths(DamperSums.gas(value)));
            case STROKE -> unit("mm", tenths(DamperSums.stroke(what, value)));
            case RATE -> unit("rate", tenths(DamperSums.rate(what, value)));
            case LONG -> away(value - USUAL_LONG);
            case HIGH -> away(value - USUAL_HIGH);
            case TUBE -> unit("mm", tenths(DamperSums.tube(value)));
            case LEVEL -> unit("mm", tenths(DamperSums.level(value)));
            default -> Component.translatable("springs.reikocars." + key() + "." + value);
        };
    }

    /** What's to be said about {@code value} of it, for one that has more to it than its name. */
    public Component about(int value) {
        return Component.translatable("springs.reikocars." + (this == STEEL ? "steel." + Steel.values()[value].name().toLowerCase(Locale.ROOT) : key() + "." + value) + ".hint");
    }

    /** So many half pixels, in centimeters: there are sixteen of those pixels to a meter. */
    private static Component away(int halves) {
        return halves == 0 ? Component.translatable("springs.reikocars.usual") : unit("cm", (halves > 0 ? "+" : "\u2212") + tenths(Math.abs(halves) * 3.125F));
    }

    /** How much longer or shorter than usual a fork is that's so many of those out, without saying which. */
    public static Component longer(int halves) {
        return unit("cm", tenths(Math.abs(halves) * 3.125F));
    }

    private static Component unit(String unit, String much) {
        return Component.translatable("springs.reikocars.unit." + unit, much);
    }

    /** As it's read out: "12.5", or "8". */
    static String tenths(float number) {
        String out = String.format(Locale.ROOT, "%.1f", number);
        return out.endsWith(".0") ? out.substring(0, out.length() - 2) : out;
    }
}
