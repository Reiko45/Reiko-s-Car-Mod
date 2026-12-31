package com.reiko.cars.blower;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How a pair of rotors has been cut, on a Blower Bench: how long they are, how many lobes there are on each, how far those twist from one end to the other, and
 * how close they've been fitted to each other after ({@link RotorFit}). It's all kept in a part's {@link Fitted#setting}. A pair that's never been on a bench has a
 * 0 there, and is as it came: an ordinary one, as long as its case wants it.
 *
 * @param inches how long they are
 * @param lobes  how many of those there are, and on what sort of rotor
 * @param twist  how many degrees round they've gone by the far end
 * @param gap    how many thousandths of an inch there are between them, as a rule
 * @param even   how near they are to that all the way round
 */
public record RotorCut(double inches, Lobes lobes, int twist, int gap, Even even) {
    /** The sorts there are: three for an ordinary case, and three for one with screws in it. */
    public enum Lobes {
        TWO(2, false, 1.08, 40, 0.56, 1.15), THREE(3, false, 1.0, 80, 0.60, 1.0), FOUR(4, false, 0.93, 160, 0.645, 0.86),
        THREE_FIVE(3, true, 1.07, 0, 0.77, 0.90), FOUR_SIX(4, true, 1.0, 0, 0.79, 0.78), FIVE_SEVEN(5, true, 0.92, 0, 0.805, 0.68);

        public final int count;
        public final boolean screw;
        /** How much air fits between them, against an ordinary pair of the length. */
        public final double fills;
        /** The twist that's as much as they can do with, before air gets through from one end to the other. (Screws are another matter: it's what says where they're at home.) */
        public final int wants;
        /** How well they do their work at the best of times; and how much gets back past them. */
        public final double well;
        public final double leaks;

        Lobes(int count, boolean screw, double fills, int wants, double well, double leaks) {
            this.count = count;
            this.screw = screw;
            this.fills = fills;
            this.wants = wants;
            this.well = well;
            this.leaks = leaks;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("blower.reikocars.lobes." + id());
        }

        /** The ones a case with screws in it takes, or the ones any other does. */
        public static List<Lobes> of(boolean screw) {
            return Arrays.stream(values()).filter(each -> each.screw == screw).toList();
        }

        /** The least twist and the most there's a cutter for, in degrees. */
        public int least() {
            return screw ? 120 : 0;
        }

        public int most() {
            return screw ? 300 : 180;
        }
    }

    /** How even the room between them is: to a hair, near enough, or with high spots all over. */
    public enum Even {
        DEAD(0.25), GOOD(1.0), ROUGH(2.5);

        /** How much closer than it ought to be it is somewhere, and how much further apart somewhere else, in thousandths. */
        public final double off;

        Even(double off) {
            this.off = off;
        }

        public Component displayName() {
            return Component.translatable("blower.reikocars.even." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** The shortest there are, the longest, and what's between one length and the next, in inches; and degrees between one twist and the next. */
    public static final double SHORTEST = 4.0;
    public static final double LONGEST = 16.0;
    public static final double STEP = 0.5;
    public static final int TURN = 20;
    public static final int WIDEST = 15;
    private static final int MADE = 1 << 18;

    public RotorCut {
        inches = SHORTEST + Mth.clamp(Math.round((inches - SHORTEST) / STEP), 0, Math.round((LONGEST - SHORTEST) / STEP)) * STEP;
        twist = Mth.clamp(Math.round(twist / (float) TURN) * TURN, lobes.least(), lobes.most());
        gap = Mth.clamp(gap, 1, WIDEST);
    }

    /** What {@code setting} says, or null if it's as it came. */
    @Nullable
    public static RotorCut read(int setting) {
        if ((setting & MADE) == 0) {
            return null;
        }
        return new RotorCut(SHORTEST + (setting & 31) * STEP, Lobes.values()[Math.min(Lobes.values().length - 1, setting >> 5 & 7)], (setting >> 8 & 15) * TURN, setting >> 12 & 15,
                Even.values()[Math.min(Even.values().length - 1, setting >> 16 & 3)]);
    }

    /** What to keep in a pair that's been cut like that. */
    public int setting() {
        return MADE | (int) Math.round((inches - SHORTEST) / STEP) | lobes.ordinal() << 5 | twist / TURN << 8 | gap << 12 | even.ordinal() << 16;
    }

    /** What a pair's like as it came, in {@code blower}. */
    public static RotorCut factory(CustomPart blower) {
        boolean screw = blower.stat("sort") == 1.0F;
        return new RotorCut(blower.stat("blank", 6.0F), screw ? Lobes.FOUR_SIX : Lobes.THREE, screw ? 200 : 60, 8, Even.GOOD);
    }

    /** What {@code rotors} are like in {@code blower}. */
    public static RotorCut of(CustomPart blower, @Nullable Fitted rotors) {
        RotorCut cut = rotors == null ? null : read(rotors.setting());
        return cut == null ? factory(blower) : cut;
    }

    /** Whether somebody's cut {@code rotors} themselves. */
    public static boolean isMade(@Nullable Fitted rotors) {
        return rotors != null && read(rotors.setting()) != null;
    }

    public RotorCut fitted(int gap, Even even) {
        return new RotorCut(inches, lobes, twist, gap, even);
    }

    /** Whether {@code other} is the same pair, however it's been fitted. */
    public boolean isLike(RotorCut other) {
        return inches == other.inches && lobes == other.lobes && twist == other.twist;
    }

    /** Whether a pair like that goes in {@code blower}. */
    public boolean fits(CustomPart blower) {
        return lobes.screw == (blower.stat("sort") == 1.0F) && inches >= blower.stat("small") && inches <= blower.stat("large");
    }

    /** The most room there is between them anywhere, in thousandths, and the least. */
    public double loose() {
        return gap + even.off;
    }

    public double tight() {
        return Math.max(0.2, gap - even.off);
    }

    /** How well they'd do their work, at the best of times: twist helps the air along, up to a point. */
    public double well() {
        return lobes.screw ? lobes.well : lobes.well + 0.05 * Math.min(1.0, twist / (double) lobes.wants) - 0.03;
    }

    /** How much gets back past them, against an ordinary pair. Past the twist they can do with, there's a way straight through. */
    public double leaks() {
        return lobes.leaks * (lobes.screw ? 1.0 : 1.0 + 0.022 * Math.max(0, twist - lobes.wants));
    }

    /** The psi they're most at home at: rotors mind it less the less there is, and screws squeeze the air by so much whether it's wanted or not. */
    public double home() {
        return lobes.screw ? 3.0 + (twist - 120) / 10.0 : 6.0;
    }

    /** How smoothly they blow, 0 to 1: with no twist, it comes in thumps. */
    public double smooth() {
        return lobes.screw ? 1.0 : Mth.clamp(twist * lobes.count / 360.0, 0.0, 1.0);
    }
}
