package com.reiko.cars.speaker;

import java.util.Arrays;

/**
 * What a box does to the speakers in it, worked out the way it's done for real ones: a cone's a weight on a spring, the air shut in behind it is another spring, and a
 * port's a plug of air that bounces on that one. Everything's taken against how low the speaker rings by itself, so 1 is that. (No Minecraft in here, so it can be tried by itself.)
 */
public final class BoxTuning {
    /** Shut up tight; with a hole to breathe through; and with the speakers inside, where only the hole's heard. */
    public static final int SEALED = 0;
    public static final int PORTED = 1;
    public static final int BANDPASS = 2;
    /** What's worked out: every hertz from here to there. */
    public static final int LOWEST = 16;
    public static final int HIGHEST = 160;
    /** What bass there is in music goes from here to there, near enough. */
    private static final int MUSIC_LOW = 32;
    private static final int MUSIC_HIGH = 80;
    /** How much of what goes round a port leaks away. */
    private static final double LOSS = 7.0;
    /** The speed of sound, in centimeters a second. */
    private static final double SOUND = 34_300.0;
    /** How much louder it is shut up in a car than out in a field. */
    private static final double CAR = 10.0;
    /** As much as there's an amplifier for, near enough: what it could take past that is no use to anyone. */
    private static final double MOST = 4400.0;
    /** How fast the air in a port can go before you hear that instead, in meters a second; and how much faster till there's not much else to hear. */
    private static final double BREEZE = 19.0;
    private static final double GALE = 26.0;

    public final int kind;
    /** What it's tuned to, in hertz: where a port sings, or where a sealed box rings. */
    public final float tuned;
    /** How much a sealed one's let ring: 0.7's flat, more booms, and less is tight. */
    public final float rings;
    /** How loud each hertz from {@link #LOWEST} up is, in decibels, with all it can take put into it. */
    private final float[] loud = new float[HIGHEST - LOWEST + 1];
    /** What it can take before the cones hit something, or cook, in watts; and which of those it is. */
    public final int watts;
    public final boolean bottoms;
    /** How fast the air in its port goes then, in meters a second. */
    public final float wind;
    /** How loud it is for what goes into it, next to what a car's sound system reckons with: see {@link com.reiko.cars.custom.SoundSystem}. */
    public final float louder;
    /** How many decibels louder it is at its loudest than in the middle of it all, and the lowest it plays well, in hertz. */
    public final float peaks;
    public final float low;

    // Its equation, for whatever's played through it to go through as well.
    private final double ringing;
    private final double[] below;

    /**
     * @param each   one of the speakers, in size {@code size}, and {@code count} how many
     * @param liters how much air there is for all of them; behind them, if it's a {@link #BANDPASS}, and {@code front} is how much there is in front
     * @param mouth  how big the hole is, in square centimeters, all of them together; {@code each} of {@code ports} being {@code length} centimeters long
     * @param stuffed how much bigger what's in it makes it seem, as a share
     * @param gives  how many decibels go into shaking the box
     */
    public BoxTuning(int kind, Woofer each, int size, int count, double liters, double front, int ports, double mouth, double length, double stuffed, double gives) {
        this.kind = kind;
        double fs = each.rings(size);
        double vas = each.springs(size) * count;
        double q = 1.0 / (1.0 / each.damped + 0.8 * stuffed); // (what it's stuffed with slows it down a bit too)
        double back = Math.max(0.05, liters * (1.0 + stuffed) / vas);
        double air = kind == BANDPASS ? Math.max(0.05, front / vas) : back;
        double fb = kind == SEALED ? 0.0 : sings(kind == BANDPASS ? front : liters * (1.0 + stuffed), ports, mouth, length);
        double b = fb / fs;
        double g = b * air / LOSS;
        this.ringing = fs;
        // What's under the line, from the highest power down to 1.
        if (kind == SEALED) {
            this.below = new double[] {1.0, 1.0 / q, 1.0 + 1.0 / back};
            this.tuned = (float) (fs * Math.sqrt(1.0 + 1.0 / back));
            this.rings = (float) (q * Math.sqrt(1.0 + 1.0 / back));
        } else {
            double stiff = kind == BANDPASS ? 1.0 + 1.0 / back : 1.0;
            double spring = b * b * air;
            this.below = new double[] {air, g + air / q, spring + g / q + air * stiff + 1.0, spring / q + g * stiff, spring * stiff};
            this.tuned = (float) fb;
            this.rings = 0.0F;
        }
        // One watt into one of them out of the box, a meter off: and then how far that moves its cone.
        double efficient = 9.64E-10 * fs * fs * fs * each.springs(size) / each.magnet;
        double one = 112.1 + 10.0 * Math.log10(efficient);
        double pascals = 2.0E-5 * Math.pow(10.0, one / 20.0);
        double ws = 2.0 * Math.PI * fs;
        double cone = Woofer.area(size) * 1.0E-4;
        double reach = pascals * 2.0 * Math.PI / (1.2 * ws * ws * cone) * Math.sqrt(2.0); // (in meters, for how far off X is 1)
        double all = each.watts(size) * count;
        double takes = all;
        double blows = 0.0;
        for (int hertz = 26; hertz <= 100; hertz += 2) {
            double s = hertz / fs;
            double x = reach * size(moves(s, b, air, g)) * 100.0;
            // (There's less and less in a song under thirty, and it's all at once that a drum's loud, not for good.)
            double share = hertz < 34 ? 0.45 + 0.55 * (hertz - 26) / 8.0 : 1.0;
            double most = each.throwFar * 1.35 / Math.max(1.0E-9, x * share);
            takes = Math.min(takes, most * most * count);
        }
        takes = Math.max(40.0 * count, takes);
        this.watts = (int) Math.round(takes / 10.0) * 10;
        this.bottoms = takes < all * 0.97;
        if (kind != SEALED) {
            for (int hertz = 26; hertz <= 90; hertz += 2) {
                double s = hertz / fs;
                double share = hertz < 34 ? 0.45 + 0.55 * (hertz - 26) / 8.0 : 1.0;
                double x = reach * Math.sqrt(watts / (double) count) * share;
                double[] moved = moves(s, b, air, g);
                double[] port = over(new double[] {b * b * air, 0.0}, new double[] {b * b * air - air * s * s, g * s});
                blows = Math.max(blows, x * size(times(moved, port)) * 2.0 * Math.PI * hertz * cone * count / (mouth * 1.0E-4) * 0.72);
            }
        }
        this.wind = (float) blows;
        double top = one + 10.0 * Math.log10(count) + 10.0 * Math.log10(watts) + CAR - gives;
        for (int i = 0; i < loud.length; i++) {
            loud[i] = (float) (top + 20.0 * Math.log10(Math.max(1.0E-6, size(plays((LOWEST + i) / fs, b, air, g)))));
        }
        double sum = 0.0;
        float most = 0.0F;
        for (int hertz = MUSIC_LOW; hertz <= MUSIC_HIGH; hertz++) {
            sum += Math.pow(10.0, loud(hertz) / 10.0);
            most = Math.max(most, loud(hertz));
        }
        double middle = 10.0 * Math.log10(sum / (MUSIC_HIGH - MUSIC_LOW + 1));
        this.peaks = (float) (most - middle);
        int from = LOWEST;
        while (from < MUSIC_HIGH && loud(from) < middle - 6.0) {
            from++;
        }
        this.low = from;
        // (Nobody listens to the wind.)
        double gets = Math.min(MOST, watts);
        this.louder = (float) (middle + 10.0 * Math.log10(gets / watts) - 1.5 * chuffs() - (99.0 + 16.0 * Math.log10(gets / 20.0)));
    }

    /** What a port that's {@code length} long sings at on {@code liters} of air, in hertz: the air just outside each end of it goes along with it. */
    public static double sings(double liters, int ports, double mouth, double length) {
        return SOUND / (2.0 * Math.PI) * Math.sqrt(mouth / (Math.max(1.0, liters) * 1000.0 * (length + ends(ports, mouth))));
    }

    /** How long it has to be to sing at {@code hertz}, in centimeters: less than nothing, if there's no such port. */
    public static double length(double liters, int ports, double mouth, double hertz) {
        double turn = SOUND / (2.0 * Math.PI * hertz);
        return turn * turn * mouth / (Math.max(1.0, liters) * 1000.0) - ends(ports, mouth);
    }

    private static double ends(int ports, double mouth) {
        return 0.823 * Math.sqrt(mouth / Math.max(1, ports));
    }

    /** How far a cone goes at {@code s} times what it rings at, against how far it would if it were held only by its own spring: a number with two parts to it, how far and how late. */
    private double[] moves(double s, double b, double air, double g) {
        double[] top = kind == SEALED ? new double[] {1.0, 0.0} : new double[] {b * b * air - air * s * s, g * s};
        return over(top, under(s));
    }

    /** And how loud that is, against one with nothing round it that's played high. */
    private double[] plays(double s, double b, double air, double g) {
        double[] top = switch (kind) {
            case SEALED -> new double[] {-s * s, 0.0};
            case PORTED -> new double[] {s * s * s * s * air, 0.0};
            default -> new double[] {-s * s * b * b * air, 0.0};
        };
        return over(top, under(s));
    }

    private double[] under(double s) {
        double re = 0.0;
        double im = 0.0;
        for (double each : below) { // (times s, a quarter turn on, and the next)
            double turned = -im * s;
            im = re * s;
            re = turned + each;
        }
        return new double[] {re, im};
    }

    private static double[] times(double[] a, double[] b) {
        return new double[] {a[0] * b[0] - a[1] * b[1], a[0] * b[1] + a[1] * b[0]};
    }

    private static double[] over(double[] a, double[] b) {
        double by = Math.max(1.0E-12, b[0] * b[0] + b[1] * b[1]);
        return new double[] {(a[0] * b[0] + a[1] * b[1]) / by, (a[1] * b[0] - a[0] * b[1]) / by};
    }

    private static double size(double[] a) {
        return Math.hypot(a[0], a[1]);
    }

    /** How loud it is at {@code hertz}, in decibels, with all it can take. */
    public float loud(int hertz) {
        return loud[Math.clamp(hertz, LOWEST, HIGHEST) - LOWEST];
    }

    /** How much of what comes out of its port is wind: 0 to 1. */
    public double chuffs() {
        return kind == SEALED ? 0.0 : Math.clamp((wind - BREEZE) / GALE, 0.0, 1.0);
    }

    /** What it's like to listen to, as the end of a language key. */
    public String sounds() {
        if (kind == BANDPASS) {
            return peaks > 2.6F ? "one_note" : "punchy";
        }
        if (peaks > 3.4F || kind == SEALED && rings > 1.05F) {
            return "boomy";
        }
        if (kind == SEALED) {
            return low <= 27.0F ? "deep" : rings < 0.62F ? "dry" : "tight";
        }
        return low <= 30.0F ? "deep" : low > 44.0F ? "thin" : tuned >= 42.0F ? "loud" : "full";
    }

    // ---- to play something through ----

    /**
     * What that does to a sound, as filters to put it through one after another: for each, what's multiplied by the last three samples in (0, 1 and 2 back) and the last two out.
     * Together they're as loud as the box is where it's loudest, and no louder.
     */
    public double[][] filters(float rate) {
        double[][] quads = kind == SEALED ? new double[][] {below} : factors(below);
        double[][] out = new double[quads.length][];
        double ws = 2.0 * Math.PI * ringing;
        for (int i = 0; i < quads.length; i++) {
            // One quarter of it, as s², s and 1 over each other: with all of s² on top if it lets high notes by, or only s if it's to stop those too.
            double[] top = kind == BANDPASS ? new double[] {0.0, 1.0, 0.0} : new double[] {1.0, 0.0, 0.0};
            double k = 2.0 * rate / ws;
            double[] over = quads[i];
            double a0 = over[0] * k * k + over[1] * k + over[2];
            out[i] = new double[] {(top[0] * k * k + top[1] * k + top[2]) / a0, 2.0 * (top[2] - top[0] * k * k) / a0, (top[0] * k * k - top[1] * k + top[2]) / a0,
                    2.0 * (over[2] - over[0] * k * k) / a0, (over[0] * k * k - over[1] * k + over[2]) / a0};
        }
        double most = 0.0;
        for (int hertz = LOWEST; hertz <= HIGHEST; hertz++) {
            most = Math.max(most, passes(out, hertz, rate));
        }
        for (int i = 0; i < 3; i++) {
            out[0][i] /= Math.max(1.0E-9, most);
        }
        return out;
    }

    /** How much of {@code hertz} gets through {@code filters}. */
    public static double passes(double[][] filters, double hertz, float rate) {
        double w = 2.0 * Math.PI * hertz / rate;
        double out = 1.0;
        for (double[] each : filters) {
            double[] top = {each[0] + each[1] * Math.cos(w) + each[2] * Math.cos(2 * w), -each[1] * Math.sin(w) - each[2] * Math.sin(2 * w)};
            double[] under = {1.0 + each[3] * Math.cos(w) + each[4] * Math.cos(2 * w), -each[3] * Math.sin(w) - each[4] * Math.sin(2 * w)};
            out *= size(over(top, under));
        }
        return out;
    }

    /** What a line with a fourth power in it is made up of: two with a square. Found by closing in on where it crosses nothing, all four at once. */
    static double[][] factors(double[] line) {
        double[][] roots = new double[4][];
        for (int i = 0; i < 4; i++) {
            double turn = 0.4 + 2.0 * Math.PI * i / 4.0;
            double far = Math.pow(line[4] / line[0], 0.25);
            roots[i] = new double[] {far * Math.cos(turn), far * Math.sin(turn)};
        }
        for (int round = 0; round < 200; round++) {
            double moved = 0.0;
            for (int i = 0; i < 4; i++) {
                double[] at = {1.0, 0.0};
                for (int k = 1; k < 5; k++) {
                    at = times(at, roots[i]);
                    at[0] += line[k] / line[0];
                }
                double[] by = {1.0, 0.0};
                for (int k = 0; k < 4; k++) {
                    if (k != i) {
                        by = times(by, new double[] {roots[i][0] - roots[k][0], roots[i][1] - roots[k][1]});
                    }
                }
                double[] off = over(at, by);
                roots[i][0] -= off[0];
                roots[i][1] -= off[1];
                moved = Math.max(moved, size(off));
            }
            if (moved < 1.0E-13) {
                break;
            }
        }
        // They come in pairs, one the other upside down; what's left over are plain numbers, and go together.
        Arrays.sort(roots, (p, q) -> Double.compare(Math.abs(q[1]), Math.abs(p[1])));
        double[][] out = new double[2][];
        for (int i = 0; i < 2; i++) {
            double[] p = roots[i * 2];
            double[] q = roots[i * 2 + 1];
            out[i] = new double[] {1.0, -(p[0] + q[0]), p[0] * q[0] - p[1] * q[1]};
        }
        if (Math.abs(roots[0][1] + roots[1][1]) > 1.0E-6 && Math.abs(roots[0][1] + roots[2][1]) < 1.0E-6) { // (two pairs as far up as each other)
            out[0] = pair(roots[0], roots[2]);
            out[1] = pair(roots[1], roots[3]);
        } else if (Math.abs(roots[0][1] + roots[1][1]) > 1.0E-6) {
            out[0] = pair(roots[0], roots[3]);
            out[1] = pair(roots[1], roots[2]);
        }
        return out;
    }

    private static double[] pair(double[] p, double[] q) {
        return new double[] {1.0, -(p[0] + q[0]), p[0] * q[0] - p[1] * q[1]};
    }
}
