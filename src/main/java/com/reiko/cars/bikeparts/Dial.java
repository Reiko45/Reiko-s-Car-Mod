package com.reiko.cars.bikeparts;

import com.reiko.cars.dashboard.DashColor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** One of the things there are to set about a {@link ShapedDesign}: a number, from {@link #least} to {@link #most}. */
public final class Dial {
    /** What sort of thing it is: how much of something, which of a few, which color, or a dot to pull about on the motorcycle. */
    public enum Kind {
        AMOUNT, WHICH, COLOR, DOT
    }

    /** What it's called in the language file. */
    public final String key;
    public final Kind kind;
    public final int least;
    public final int most;
    public final int usual;
    /** Which one of its design's it is. */
    final int index;
    /** What there is to pick from, for one of a few. */
    @Nullable
    private final Enum<?>[] which;

    private Dial(String key, Kind kind, int least, int most, int usual, int index, @Nullable Enum<?>[] which) {
        this.key = key;
        this.kind = kind;
        this.least = least;
        this.most = most;
        this.usual = usual;
        this.index = index;
        this.which = which;
    }

    /** How many bits it's saved in. (There'll be more colors some day, and more to pick from.) */
    int bits() {
        return kind == Kind.WHICH ? 5 : kind == Kind.COLOR ? 6 : 32 - Integer.numberOfLeadingZeros(most - least);
    }

    /** {@code by} on from {@code now}: round and round, or for how much of something, only as far as it goes. */
    public int next(int now, int by) {
        return kind == Kind.AMOUNT || kind == Kind.DOT ? Math.clamp(now + by, least, most) : least + Math.floorMod(now - least + by, most - least + 1);
    }

    /** What it's called when it's set to {@code value}. */
    public Component says(int value) {
        return switch (kind) {
            case COLOR -> DashColor.values()[value].displayName();
            case WHICH -> BikePartDesign.word(key, which[value]);
            // (A number to go racing with, or none.)
            default -> key.equals("number") && value > 0 ? Component.literal(Integer.toString(value - 1)) : Component.translatable("bikeparts.reikocars." + key + "." + value);
        };
    }

    /** What there is to say about that. */
    public Component about(int value) {
        return kind == Kind.WHICH ? BikePartDesign.about(key, which[value]) : Component.translatable("gui.reikocars.bikeparts.row." + key + ".hint");
    }

    /** What it's called in the language file when it's set to {@code value}, for one of a few. */
    public String word(int value) {
        return which[value].name().toLowerCase(Locale.ROOT);
    }

    /** A row of dots along something, that a curve goes through. */
    public record Line(String key, List<Dial> dots, int color) {
        public Dial at(int station) {
            return dots.get(station);
        }
    }

    /** All of a design's, in the order they're saved in: whatever's new goes at the end, and nothing's ever taken out. */
    static final class All {
        private final List<Dial> dials = new ArrayList<>();

        private Dial add(String key, Kind kind, int least, int most, int usual, @Nullable Enum<?>[] which) {
            Dial dial = new Dial(key, kind, least, most, usual, dials.size(), which);
            dials.add(dial);
            return dial;
        }

        Dial amount(String key, int most, int usual) {
            return add(key, Kind.AMOUNT, 0, most, usual, null);
        }

        Dial which(String key, Enum<?>[] which, Enum<?> usual) {
            return add(key, Kind.WHICH, 0, which.length - 1, usual.ordinal(), which);
        }

        Dial color(String key, DashColor usual) {
            return add(key, Kind.COLOR, 0, DashColor.values().length - 1, usual.ordinal(), null);
        }

        /** {@code of} is three numbers for each dot: the least, the most, and the usual. */
        Line line(String key, int color, int[]... of) {
            List<Dial> dots = new ArrayList<>();
            for (int[] each : of) {
                dots.add(add(key, Kind.DOT, each[0], each[1], each[2], null));
            }
            return new Line(key, List.copyOf(dots), color);
        }

        List<Dial> done() {
            return List.copyOf(dials);
        }
    }
}
