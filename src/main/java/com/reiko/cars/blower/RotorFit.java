package com.reiko.cars.blower;

import java.util.Arrays;
import java.util.List;

/**
 * Fitting a pair of rotors to each other by hand. Fresh off the cutter they nearly touch, and closer in some places than in others: at each place a lobe of one goes
 * through a valley of the other, there's some room, and never as much as at the next. Turned over slowly with a gauge between them, that shows; and what's too close can
 * be ground back, a bit at a time. It can't be put back on. When it's the same all the way round, that's a pair that fits; how much there should be is for whoever's
 * building it to say.
 */
public final class RotorFit {
    /** Thousandths of an inch off for each go with the grinder: a proper one, or only a touch. */
    public static final double BITE = 0.5;
    public static final double TOUCH = 0.1;
    /** Added to which place a go was at, for one that was only a touch; and what it is for one that went all the way round. */
    public static final int LIGHT = 100;
    public static final int ROUND = 99;
    /** How many goes anybody gets. */
    public static final int MOST = 160;
    /** How far apart the closest place and the widest can be, and still be near enough; and as good as anybody could get it. */
    public static final double GOOD = 0.8;
    public static final double DEAD = 0.25;

    private RotorFit() {
    }

    /** How many places there are where two rotors with {@code lobes} each go by each other, once round. */
    public static int places(int lobes) {
        return lobes * 2;
    }

    /** The room there is at each of them, in thousandths, fresh off the cutter. The same for the same {@code seed}. */
    public static double[] start(long seed, int places) {
        double[] out = new double[places];
        long mixed = seed;
        for (int i = 0; i < places; i++) {
            mixed += 0x9E3779B97F4A7C15L;
            long z = (mixed ^ mixed >>> 30) * 0xBF58476D1CE4E5B9L;
            z = (z ^ z >>> 27) * 0x94D049BB133111EBL;
            out[i] = 0.4 + Math.round(((z ^ z >>> 31) >>> 40 & 0xFFFF) / 65535.0 * 30.0) / 10.0;
        }
        return out;
    }

    /** The room there is at each place in {@code cut}, whether or not anybody's had a go at fitting that pair: it's still a little closer where it was at first. */
    public static double[] room(long seed, RotorCut cut) {
        double[] out = start(seed, places(cut.lobes().count));
        double middle = Arrays.stream(out).average().orElse(0.0);
        double most = switch (cut.even()) {
            case DEAD -> 0.8 * DEAD;
            case GOOD -> 0.9 * GOOD;
            case ROUGH -> off(out);
        };
        double less = most / Math.max(0.01, off(out));
        double to = cut.even() == RotorCut.Even.ROUGH ? middle + Math.max(0, cut.gap() - gap(out)) : cut.gap();
        for (int i = 0; i < out.length; i++) {
            out[i] = to + (out[i] - middle) * less;
        }
        return out;
    }

    /** What there is in {@code cut} after {@code goes} with the grinder. */
    public static double[] after(long seed, RotorCut cut, List<Integer> goes) {
        double[] out = room(seed, cut);
        for (int i = 0; i < Math.min(MOST, goes.size()); i++) {
            grind(out, goes.get(i));
        }
        return out;
    }

    /** One more go. */
    public static void grind(double[] room, int go) {
        double off = go >= LIGHT ? TOUCH : BITE;
        int at = go % LIGHT;
        for (int i = 0; i < room.length; i++) {
            if (at == ROUND || at == i) {
                room[i] += off;
            }
        }
    }

    /** What a gauge says with the rotors {@code turned} that far round, 0 to 1: the nearest places count, by how near they are. */
    public static double reads(double[] room, double turned) {
        double at = (turned - Math.floor(turned)) * room.length;
        int from = (int) at % room.length;
        double way = at - Math.floor(at);
        double eased = way * way * way * (way * (way * 6.0 - 15.0) + 10.0);
        return room[from] + (room[(from + 1) % room.length] - room[from]) * eased;
    }

    /** Which place the rotors are at, turned that far round. */
    public static int nearest(double[] room, double turned) {
        return (int) Math.round((turned - Math.floor(turned)) * room.length) % room.length;
    }

    /** How far apart the closest place and the widest are. */
    public static double off(double[] room) {
        return Arrays.stream(room).max().orElse(0.0) - Arrays.stream(room).min().orElse(0.0);
    }

    /** The room there is, taking them all together, to the nearest thousandth. */
    public static int gap(double[] room) {
        return (int) Math.max(1, Math.min(RotorCut.WIDEST, Math.round(Arrays.stream(room).average().orElse(1.0))));
    }

    public static RotorCut.Even judge(double off) {
        return off <= DEAD + 1.0E-6 ? RotorCut.Even.DEAD : off <= GOOD + 1.0E-6 ? RotorCut.Even.GOOD : RotorCut.Even.ROUGH;
    }
}
