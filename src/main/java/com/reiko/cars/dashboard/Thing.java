package com.reiko.cars.dashboard;

import com.reiko.cars.wheels.WheelLetters;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * One thing on a dashboard of somebody's own: a dial, a switch, a vent, a panel for them to go on. Where it is and how big are in points of the board it's drawn on
 * (see {@link DashDesign#WIDE}), across from the left and down from the top. {@code what} is which {@link Reading}, {@link Warning}, {@link Job} or {@link Finish}
 * it's for, by its number, for those that have one. Whatever's asked for, it comes out a size and in a place it can be.
 */
public record Thing(Kind kind, int x, int y, int w, int h, int style, DashColor a, DashColor b, DashColor c, int what, String text) {
    /** What {@link #what} says. */
    public enum Of {
        NOTHING, READING, WARNING, JOB, FINISH
    }

    /** The sorts there are: how wide and how tall they come, how many looks each has, which colors it has a use for, and how many there can be. */
    public enum Kind {
        /** a: its face, b: what's marked on it, c: its needle. */
        DIAL(12, 44, 12, 44, 26, 26, 6, "abc", Of.READING, 12), HALF(18, 58, 11, 36, 34, 21, 3, "abc", Of.READING, 8),
        /** a: behind what's lit, b: what's lit, c: round it. */
        BAR(5, 90, 4, 44, 34, 8, 3, "abc", Of.READING, 10), FIGURES(14, 64, 7, 24, 30, 11, 3, "abc", Of.READING, 10),
        /** a: what it sits in, b: what color it shines. */
        LAMP(5, 14, 5, 14, 8, 8, 3, "ab", Of.WARNING, 14),
        /** a: the switch, b: its light, c: the plate behind it. */
        SWITCH(7, 20, 7, 24, 10, 13, 6, "abc", Of.JOB, 20),
        /** a: its slats, c: what's round them. */
        VENT(9, 70, 6, 26, 26, 13, 4, "ac", Of.NOTHING, 8),
        /** c: what's round it. */
        SCREEN(36, 96, 22, 58, 54, 32, 4, "c", Of.NOTHING, 1),
        /** a: its color. */
        PANEL(6, 192, 3, 64, 60, 22, 4, "a", Of.FINISH, 12),
        /** a: its door, c: its catch. */
        GLOVEBOX(28, 72, 12, 32, 50, 20, 2, "ac", Of.FINISH, 1),
        /** a: the letters. */
        WORDS(3, 192, 5, 16, 30, 7, 3, "a", Of.NOTHING, 8),
        /** b: its light. */
        STRIP(8, 192, 1, 6, 70, 2, 2, "b", Of.NOTHING, 8),
        /** a: what's round it, b: the mesh. */
        SPEAKER(9, 44, 6, 26, 16, 16, 2, "ab", Of.NOTHING, 6),
        /** a: the bar, c: its ends. */
        GRAB(24, 80, 4, 8, 44, 6, 2, "ac", Of.NOTHING, 2);

        public final int leastWide;
        public final int mostWide;
        public final int leastTall;
        public final int mostTall;
        public final int wide;
        public final int tall;
        public final int styles;
        public final String colors;
        public final Of of;
        public final int most;

        Kind(int leastWide, int mostWide, int leastTall, int mostTall, int wide, int tall, int styles, String colors, Of of, int most) {
            this.leastWide = leastWide;
            this.mostWide = mostWide;
            this.leastTall = leastTall;
            this.mostTall = mostTall;
            this.wide = wide;
            this.tall = tall;
            this.styles = styles;
            this.colors = colors;
            this.of = of;
            this.most = most;
        }

        public Component displayName() {
            return Component.translatable("dashboard.reikocars.kind." + key());
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** Whether other things go on it, rather than beside it. */
        public boolean isUnder() {
            return this == PANEL;
        }

        /** Whether it doesn't matter what it's on. */
        public boolean isOver() {
            return this == WORDS || this == STRIP;
        }

        /** Whether it takes any current. */
        public boolean isWired() {
            return this == DIAL || this == HALF || this == BAR || this == FIGURES || this == LAMP || this == SWITCH || this == SCREEN || this == STRIP;
        }
    }

    // The looks that something goes by besides how it's drawn.
    public static final int DIAL_GLOW = 4;
    public static final int SWITCH_ROCKER = 0;
    public static final int SWITCH_TOGGLE = 1;
    public static final int SWITCH_BUTTON = 2;
    public static final int SWITCH_COVERED = 3;
    public static final int SWITCH_KNOB = 4;
    public static final int SWITCH_KEY = 5;
    public static final int VENT_ROUND = 1;
    public static final int SCREEN_FLOATING = 1;
    public static final int SCREEN_FLUSH = 2;
    public static final int SCREEN_TALL = 3;
    public static final int WORDS_LIT = 2;
    public static final int LONGEST_TEXT = 16;
    private static final String USUAL_TEXT = "NAME";

    public Thing {
        style = Math.floorMod(style, kind.styles);
        text = kind == Kind.WORDS ? tidy(text) : "";
        h = Math.clamp(h, kind.leastTall, kind.mostTall);
        w = Math.clamp(w, kind.leastWide, kind.mostWide);
        if (kind == Kind.WORDS) {
            w = Math.min(DashDesign.WIDE, (int) Math.ceil(WheelLetters.width(text.isEmpty() ? USUAL_TEXT : text) * h / (float) WheelLetters.HEIGHT));
        } else if (kind == Kind.HALF) {
            h = Math.round(w * 0.62F);
        } else if (kind == Kind.SCREEN) {
            w = style == SCREEN_TALL ? Math.min(w, 52) : w;
            h = Math.round(w * (style == SCREEN_TALL ? 268.0F : 142.0F) / 240.0F);
        } else if (round(kind, style)) {
            w = Math.min(w, kind.mostTall);
            h = w;
        }
        x = Math.clamp(x, 0, DashDesign.WIDE - w);
        y = Math.clamp(y, 0, DashDesign.TALL - h);
        what = switch (kind.of) {
            case NOTHING -> 0;
            case READING -> Reading.of(what).goesOn(kind) ? Reading.of(what).ordinal() : 0;
            case WARNING -> Warning.of(what).ordinal();
            case JOB -> Job.of(what).ordinal();
            case FINISH -> Finish.of(what).ordinal();
        };
    }

    /** A plain one of {@code kind}, with its middle at ({@code x}, {@code y}). */
    public static Thing fresh(Kind kind, int x, int y) {
        Thing thing = new Thing(kind, 0, 0, kind.wide, kind.tall, 0, usual(kind, 'a'), usual(kind, 'b'), usual(kind, 'c'), usual(kind), "");
        return thing.at(x - thing.w / 2, y - thing.h / 2);
    }

    private static int usual(Kind kind) {
        return switch (kind) {
            case LAMP -> Warning.ENGINE.ordinal();
            case SWITCH -> Job.HAZARDS.ordinal();
            case PANEL -> Finish.WOOD.ordinal();
            default -> 0;
        };
    }

    private static DashColor usual(Kind kind, char which) {
        return switch (which) {
            case 'a' -> switch (kind) {
                case PANEL -> DashColor.WALNUT;
                case GLOVEBOX, LAMP, SWITCH, GRAB, VENT -> DashColor.CHARCOAL;
                case WORDS -> DashColor.SILVER;
                default -> DashColor.BLACK;
            };
            case 'b' -> switch (kind) {
                case BAR -> DashColor.GREEN;
                case FIGURES, STRIP -> DashColor.ICE;
                case LAMP, SWITCH -> DashColor.AMBER;
                case SPEAKER -> DashColor.CHARCOAL;
                default -> DashColor.WHITE;
            };
            default -> switch (kind) {
                case DIAL, HALF -> DashColor.RED;
                case GLOVEBOX, GRAB -> DashColor.SILVER;
                default -> DashColor.BLACK;
            };
        };
    }

    /** Only letters there are shapes for, in capitals, and no more than fit. */
    public static String tidy(String text) {
        StringBuilder out = new StringBuilder();
        for (char letter : text.toUpperCase(Locale.ROOT).toCharArray()) {
            if (WheelLetters.has(letter) && out.length() < LONGEST_TEXT) {
                out.append(letter);
            }
        }
        return out.toString().stripLeading();
    }

    // ---- one that's nearly the same ----

    public Thing at(int x, int y) {
        return new Thing(kind, x, y, w, h, style, a, b, c, what, text);
    }

    public Thing sized(int w, int h) {
        return new Thing(kind, x, y, w, h, style, a, b, c, what, text);
    }

    /** In another look: about the same middle, if that's another shape. */
    public Thing styled(int style) {
        Thing next = new Thing(kind, x, y, kind == Kind.VENT && this.style == VENT_ROUND ? h * 2 : w, h, style, a, b, c, what, text);
        return next.at(x + (w - next.w) / 2, y + (h - next.h) / 2);
    }

    public Thing colored(char which, DashColor color) {
        return new Thing(kind, x, y, w, h, style, which == 'a' ? color : a, which == 'b' ? color : b, which == 'c' ? color : c, what, text);
    }

    public DashColor color(char which) {
        return which == 'a' ? a : which == 'b' ? b : c;
    }

    public Thing of(int what) {
        return new Thing(kind, x, y, w, h, style, a, b, c, what, text);
    }

    public Thing saying(String text) {
        Thing next = new Thing(kind, x, y, w, h, style, a, b, c, what, text);
        return next.at(x + (w - next.w) / 2, y);
    }

    /** The same on the other side of the car: a signal's for the other way. */
    public Thing mirrored() {
        int what = this.what;
        if (kind == Kind.SWITCH && (job() == Job.LEFT || job() == Job.RIGHT)) {
            what = (job() == Job.LEFT ? Job.RIGHT : Job.LEFT).ordinal();
        } else if (kind == Kind.LAMP && (warning() == Warning.LEFT || warning() == Warning.RIGHT)) {
            what = (warning() == Warning.LEFT ? Warning.RIGHT : Warning.LEFT).ordinal();
        }
        return new Thing(kind, DashDesign.WIDE - x - w, y, w, h, style, a, b, c, what, text);
    }

    // ---- what it is ----

    private static boolean round(Kind kind, int style) {
        return switch (kind) {
            case DIAL -> true;
            case LAMP -> true;
            case SWITCH -> style == SWITCH_BUTTON;
            case VENT -> style == VENT_ROUND;
            case SPEAKER -> style == 0;
            default -> false;
        };
    }

    /** Whether it's as wide as it's tall, whatever it's made to be. */
    public boolean isSquare() {
        return round(kind, style);
    }

    /** Whether its corners aren't there. */
    public boolean isRound() {
        return round(kind, style) && (kind != Kind.LAMP || style == 0);
    }

    public Reading reading() {
        return Reading.of(what);
    }

    public Warning warning() {
        return Warning.of(what);
    }

    public Job job() {
        return Job.of(what);
    }

    public Finish finish() {
        return Finish.of(what);
    }

    /** What's said on it, if it's words: something, even if nobody's said what. */
    public String said() {
        return text.isEmpty() ? USUAL_TEXT : text;
    }

    public float midX() {
        return x + w / 2.0F;
    }

    public float midY() {
        return y + h / 2.0F;
    }

    /** Whether ({@code px}, {@code py}) is on it. */
    public boolean holds(float px, float py) {
        if (isRound()) {
            return Math.hypot(px - midX(), py - midY()) <= w / 2.0F + 0.5F;
        }
        return px >= x - 0.5F && px <= x + w + 0.5F && py >= y - 0.5F && py <= y + h + 0.5F;
    }

    /** Whether there's no room for both it and {@code other}. */
    public boolean hits(Thing other) {
        if (kind.isUnder() || kind.isOver() || other.kind.isUnder() || other.kind.isOver()) {
            return false;
        }
        if (isRound() && other.isRound()) {
            return Math.hypot(midX() - other.midX(), midY() - other.midY()) < (w + other.w) / 2.0F - 0.5F;
        }
        if (isRound()) {
            return other.hits(this);
        }
        if (other.isRound()) {
            float dx = other.midX() - Math.clamp(other.midX(), x, x + w);
            float dy = other.midY() - Math.clamp(other.midY(), y, y + h);
            return Math.hypot(dx, dy) < other.w / 2.0F - 0.5F;
        }
        return x < other.x + other.w && other.x < x + w && y < other.y + other.h && other.y < y + h;
    }
}
