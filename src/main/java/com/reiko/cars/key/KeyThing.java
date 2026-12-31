package com.reiko.cars.key;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.wheels.WheelLetters;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * One thing on a key's fob: a button, an emblem, a player's own badge, some letters or a stone. Where it is and how big are in points of the board it's drawn on (see
 * {@link KeyDesign#WIDE}), across from the left and down from the top. {@code what} is which {@link FobButton}, emblem or {@link Gem} it is, by its number. Whatever's
 * asked for, it comes out a size and in a place it can be.
 */
public record KeyThing(Kind kind, int x, int y, int w, int h, int style, DashColor a, DashColor b, int what, String text) {
    /** The sorts there are: how wide and how tall they come, how many looks each has, and how many there can be. */
    public enum Kind {
        /** a: the button, b: what's on it. Round, square, a pill, or only a mark on the case that's touched. */
        BUTTON(9, 40, 9, 22, 13, 13, 4, 8),
        /** a: its color. Flat, or raised. */
        EMBLEM(6, 40, 6, 40, 16, 16, 2, 4),
        /** What's drawn on the badge that was made into it. */
        BADGE(10, 40, 10, 40, 22, 22, 1, 1),
        /** a: the letters. Flat, or raised. */
        WORDS(3, 64, 5, 14, 30, 7, 2, 4),
        /** Round, square or a drop. */
        STONE(3, 14, 3, 14, 5, 5, 3, 8);

        public final int leastWide;
        public final int mostWide;
        public final int leastTall;
        public final int mostTall;
        public final int wide;
        public final int tall;
        public final int styles;
        public final int most;

        Kind(int leastWide, int mostWide, int leastTall, int mostTall, int wide, int tall, int styles, int most) {
            this.leastWide = leastWide;
            this.mostWide = mostWide;
            this.leastTall = leastTall;
            this.mostTall = mostTall;
            this.wide = wide;
            this.tall = tall;
            this.styles = styles;
            this.most = most;
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("key.reikocars.thing." + key());
        }
    }

    /** What a stone can be. */
    public enum Gem {
        DIAMOND(0x9CEFF0, "c:gems/diamond"), EMERALD(0x2FD468, "c:gems/emerald"), AMETHYST(0xB07CF0, "c:gems/amethyst"), LAPIS(0x3A62D8, "c:gems/lapis"),
        QUARTZ(0xF4EEE8, "c:gems/quartz"), RUBY(0xE8322E, "c:dusts/redstone"), AQUA(0x7FD8C8, "c:gems/prismarine");

        public final int rgb;
        final String takes;

        Gem(int rgb, String takes) {
            this.rgb = rgb;
            this.takes = takes;
        }

        public static Gem of(int what) {
            return values()[Math.floorMod(what, values().length)];
        }

        public Component displayName() {
            return Component.translatable("key.reikocars.gem." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final int BUTTON_ROUND = 0;
    public static final int BUTTON_SQUARE = 1;
    public static final int BUTTON_PILL = 2;
    public static final int BUTTON_FLAT = 3;
    public static final int LONGEST_TEXT = 10;
    private static final String USUAL_TEXT = "KEY";

    public KeyThing {
        style = Math.floorMod(style, kind.styles);
        text = kind == Kind.WORDS ? tidy(text) : "";
        h = Math.clamp(h, kind.leastTall, kind.mostTall);
        w = Math.clamp(w, kind.leastWide, kind.mostWide);
        if (kind == Kind.WORDS) {
            w = Math.min(KeyDesign.WIDE, (int) Math.ceil(WheelLetters.width(text.isEmpty() ? USUAL_TEXT : text) * h / (float) WheelLetters.HEIGHT));
        } else if (kind == Kind.BUTTON && style == BUTTON_PILL) {
            w = Math.max(w, h + 2);
        } else {
            w = Math.min(w, kind.mostTall);
            h = w;
        }
        x = Math.clamp(x, 0, KeyDesign.WIDE - w);
        y = Math.clamp(y, 0, KeyDesign.TALL - h);
        what = switch (kind) {
            case BUTTON -> Math.floorMod(what, FobButton.values().length);
            case EMBLEM -> Math.floorMod(what, Stamp.EMBLEMS.length);
            case STONE -> Gem.of(what).ordinal();
            default -> 0;
        };
    }

    /** A plain one of {@code kind}, with its middle at ({@code x}, {@code y}). */
    public static KeyThing fresh(Kind kind, int x, int y) {
        DashColor a = switch (kind) {
            case BUTTON -> DashColor.CHARCOAL;
            case EMBLEM -> DashColor.SILVER;
            default -> DashColor.WHITE;
        };
        return new KeyThing(kind, 0, 0, kind.wide, kind.tall, 0, a, DashColor.WHITE, 0, "").middle(x, y);
    }

    public static KeyThing button(FobButton job, int x, int y, int size, int style, DashColor a, DashColor b) {
        return new KeyThing(Kind.BUTTON, 0, 0, style == BUTTON_PILL ? size * 2 : size, size, style, a, b, job.ordinal(), "").middle(x, y);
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

    public KeyThing at(int x, int y) {
        return new KeyThing(kind, x, y, w, h, style, a, b, what, text);
    }

    /** With its middle there, as near as it goes. */
    public KeyThing middle(int x, int y) {
        return at(x - w / 2, y - h / 2);
    }

    /** Another size, about the same middle. */
    public KeyThing sized(int w, int h) {
        KeyThing next = new KeyThing(kind, x, y, w, h, style, a, b, what, text);
        return next.at(x + (this.w - next.w) / 2, y + (this.h - next.h) / 2);
    }

    public KeyThing styled(int style) {
        KeyThing next = new KeyThing(kind, x, y, kind == Kind.BUTTON && Math.floorMod(style, kind.styles) == BUTTON_PILL ? h * 2 : w, h, style, a, b, what, text);
        return next.at(x + (w - next.w) / 2, y + (h - next.h) / 2);
    }

    public KeyThing colored(DashColor a, DashColor b) {
        return new KeyThing(kind, x, y, w, h, style, a, b, what, text);
    }

    public KeyThing of(int what) {
        return new KeyThing(kind, x, y, w, h, style, a, b, what, text);
    }

    public KeyThing saying(String text) {
        KeyThing next = new KeyThing(kind, x, y, w, h, style, a, b, what, text);
        return next.at(x + (w - next.w) / 2, y);
    }

    public KeyThing mirrored() {
        return at(KeyDesign.WIDE - x - w, y);
    }

    // ---- what it is ----

    public FobButton job() {
        return FobButton.values()[kind == Kind.BUTTON ? what : 0];
    }

    public Gem gem() {
        return Gem.of(kind == Kind.STONE ? what : 0);
    }

    /** What it says, or would if somebody had said what. */
    public String words() {
        return text.isEmpty() ? USUAL_TEXT : text;
    }

    public float midX() {
        return x + w / 2.0F;
    }

    public float midY() {
        return y + h / 2.0F;
    }

    /** Whether its corners aren't there. */
    public boolean isRound() {
        return kind == Kind.BUTTON && (style == BUTTON_ROUND || style == BUTTON_FLAT) || kind == Kind.STONE && style != 1;
    }

    /** How far ({@code px}, {@code py}) is inside it, in points: less than nothing for outside. */
    public float inside(float px, float py) {
        float dx = Math.abs(px - midX());
        float dy = Math.abs(py - midY());
        if (isRound()) {
            return w / 2.0F - (float) Math.hypot(dx, dy);
        }
        float round = kind == Kind.BUTTON ? style == BUTTON_PILL ? h / 2.0F : 2.2F : 0.0F;
        float ox = dx - (w / 2.0F - round);
        float oy = dy - (h / 2.0F - round);
        return round - (ox > 0.0F && oy > 0.0F ? (float) Math.hypot(ox, oy) : Math.max(ox, oy));
    }

    public boolean holds(float px, float py) {
        return inside(px, py) >= 0.0F;
    }

    /** Whether the two of them are in each other's way: only buttons mind, and those only other buttons. */
    public boolean hits(KeyThing other) {
        if (kind != Kind.BUTTON || other.kind != Kind.BUTTON) {
            return false;
        }
        if (isRound() && other.isRound()) {
            return Math.hypot(midX() - other.midX(), midY() - other.midY()) < (w + other.w) / 2.0F - 0.5F;
        }
        return x < other.x + other.w - 0.5F && other.x < x + w - 0.5F && y < other.y + other.h - 0.5F && other.y < y + h - 0.5F;
    }

    /** How far it stands out of the case, in points. */
    public float rises() {
        return switch (kind) {
            case BUTTON -> style == BUTTON_FLAT ? 0.0F : 1.6F;
            case EMBLEM, WORDS -> style == 1 ? 1.0F : 0.0F;
            case BADGE -> 0.8F;
            case STONE -> 1.8F;
        };
    }
}
