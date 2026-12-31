package com.reiko.cars.sound;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What's inside a muffler that somebody's built themselves, and what that lets through. Sound goes down a pipe as waves do down a canal: wherever it gets wider or
 * narrower some of it's sent back, a shut-off room with a few holes into it swallows one note, and packing soaks up the top. Each room does something to how hard the
 * gas pushes and how fast it goes, which is four numbers for every pitch; all the rooms' numbers in a row say how much comes out at the far end ({@link #through}).
 * That's how those who make them for a living work it out too.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 *
 * @param bore  how wide the pipe through it is, in meters
 * @param area  how much room there is across the shell, in square meters
 * @param rooms what there is one after another, from the engine's end
 */
public record Muffling(double bore, double area, List<Room> rooms) {
    /** What's done with a room. */
    public enum Kind {
        /** Nothing in it: the gas comes out of a hole in one wall, and finds the one in the next. */
        OPEN,
        /** The pipe goes on through it with holes all the way round, and packing behind them. */
        PACKED,
        /** The pipe goes on through it with only a few holes in: like blowing over a bottle, it takes one note out. */
        RESONATOR,
        /** The gas is sent back the way it came and round again, through pipes side by side. */
        TURN
    }

    /**
     * One room.
     *
     * @param length how long it is, in meters
     * @param tune   from 0 to 1, whatever there is to set about it: how far out of line the holes of an open one are, how many there are into a resonator, or how far the
     *               pipes reach where the gas turns round
     * @param soaks  how hard it is to blow through what it's packed with, in Pa s/m²; 0 if it isn't
     * @param fresh  how much of that's still there to do any good, 0 to 1: what's burnt bakes the holes shut
     */
    public record Room(Kind kind, double length, double tune, double soaks, double fresh) {
    }

    /** How fast sound goes in gas as hot as that, in meters a second, and how heavy a cubic meter of it is, in kilograms. */
    public static final double FAST = 520.0;
    private static final double HEAVY = 0.46;
    /** How far apart the pitches are that it's worked out at to be turned into an echo, and how many samples long that is. */
    static final int TAPS = 2048;
    /** Nothing keeps in more than this, in decibels: by then what's heard comes through its walls. */
    private static final double MOST = 27.0;
    /** The part of an exhaust's noise that the pipe a meter from the end is, and the gas streaming through it, 0 to 1. */
    private static final double STREAMS = 0.12;

    /** How much of an open room the gas makes use of: it goes by the corners. */
    private static final double FILLS = 0.4;

    /** How much less there is between what it lets through and what it doesn't by the time anybody hears it. */
    private static final double LEAKS = -0.25;

    private static final Map<Muffling, double[]> ECHOES = new ConcurrentHashMap<>();
    private static final int KEPT = 40;

    // ---- what gets through ----

    /** Some numbers with two sides to them: a loudness, and how late. */
    private record C(double re, double im) {
        static final C ONE = new C(1.0, 0.0);
        static final C NONE = new C(0.0, 0.0);

        C plus(C o) {
            return new C(re + o.re, im + o.im);
        }

        C times(C o) {
            return new C(re * o.re - im * o.im, re * o.im + im * o.re);
        }

        C times(double by) {
            return new C(re * by, im * by);
        }

        C over(C o) {
            double d = o.re * o.re + o.im * o.im;
            return new C((re * o.re + im * o.im) / d, (im * o.re - re * o.im) / d);
        }

        /** Times the square root of minus one. */
        C turned() {
            return new C(-im, re);
        }

        C root() {
            double size = Math.hypot(re, im);
            double a = Math.sqrt(Math.max(0.0, (size + re) / 2.0));
            double b = Math.sqrt(Math.max(0.0, (size - re) / 2.0));
            return new C(a, im < 0.0 ? -b : b);
        }

        C cos() {
            return new C(Math.cos(re) * Math.cosh(im), -Math.sin(re) * Math.sinh(im));
        }

        C sin() {
            return new C(Math.sin(re) * Math.cosh(im), Math.cos(re) * Math.sinh(im));
        }

        double size() {
            return Math.hypot(re, im);
        }
    }

    /** What a length of something does: the push and the flow at its near end, from those at its far one. */
    private record Four(C a, C b, C c, C d) {
        static final Four NOTHING = new Four(C.ONE, C.NONE, C.NONE, C.ONE);

        Four then(Four o) {
            return new Four(a.times(o.a).plus(b.times(o.c)), a.times(o.b).plus(b.times(o.d)), c.times(o.a).plus(d.times(o.c)), c.times(o.b).plus(d.times(o.d)));
        }
    }

    /** A pipe {@code length} long and {@code area} across, that waves go down {@code k} turns to the meter; {@code k0} in the open. */
    private static Four pipe(double length, double area, C k, double k0) {
        C kl = k.times(length);
        C y = new C(FAST / area * k0, 0.0).over(k);
        C sin = kl.sin().turned();
        return new Four(kl.cos(), y.times(sin), sin.over(y), kl.cos());
    }

    private static Four pipe(double length, double area, double loses, double k0) {
        return pipe(length, area, new C(k0, -k0 * loses), k0);
    }

    /** What the gas has to squeeze through, which wears down whatever rings in there. */
    private static Four squeeze(double much, double area) {
        return new Four(C.ONE, new C(FAST / area * 0.14 * much, 0.0), C.NONE, C.ONE);
    }

    private double hole() {
        return Math.PI / 4.0 * bore * bore;
    }

    /** Waves in a pipe with holes in and packing behind them: some of them go off into that. */
    private C packed(Room room, double k0) {
        double hz = k0 * FAST / (2.0 * Math.PI);
        double x = Math.max(0.012, Math.min(3.0, HEAVY * hz / Math.max(1.0, room.soaks)));
        C pushes = new C(1.0 + 0.0571 * Math.pow(x, -0.754), -0.087 * Math.pow(x, -0.732));
        C goes = new C(k0 * (1.0 + 0.0978 * Math.pow(x, -0.700)), -k0 * 0.189 * Math.pow(x, -0.595));
        double deep = Math.max(0.004, (area - hole()) / (Math.PI * bore));
        C kd = goes.times(deep);
        C wall = pushes.times(kd.cos()).over(kd.sin()).turned().times(-1.0).plus(new C(0.012, k0 * 0.012));
        C into = C.ONE.over(wall).times(room.fresh);
        C k = new C(k0 * k0, 0.0).plus(into.turned().times(-k0 * 4.0 / bore)).root();
        return k.im > 0.0 ? k.times(-1.0) : k;
    }

    /** The note a shut-off room swallows, in hertz. */
    public double swallows(Room room) {
        return FAST / (2.0 * Math.PI) * Math.sqrt(holes(room) / (NECK * Math.max(1.0E-5, (area - hole()) * room.length)));
    }

    /** How long the way through a hole is as far as the gas knows, in meters; and how much there is across all those into a resonator. */
    private static final double NECK = 0.0085;

    private static double holes(Room room) {
        return (1.0 + 7.0 * room.tune) * 5.4E-5;
    }

    private Four room(Room room, double k0) {
        double hole = hole();
        double rings = 0.012 + 0.05 * k0 / 70.0; // (the higher it is, the sooner it's gone)
        switch (room.kind) {
            case OPEN -> {
                return pipe(room.length, hole + (area - hole) * FILLS, rings, k0).then(squeeze(0.6 + 1.2 * room.tune, hole));
            }
            case PACKED -> {
                return pipe(room.length, hole, packed(room, k0), k0);
            }
            case RESONATOR -> {
                double w = k0 * FAST;
                double w0 = 2.0 * Math.PI * swallows(room);
                double holes = holes(room);
                C blocks = new C(w0 * NECK / holes / 5.0, w * NECK / holes - FAST * FAST / (w * (area - hole) * room.length));
                Four half = pipe(room.length / 2.0, hole, 0.004, k0);
                return half.then(new Four(C.ONE, C.NONE, C.ONE.over(blocks), C.ONE)).then(half);
            }
            default -> {
                double back = room.length * (0.6 + 1.1 * room.tune);
                Four end = pipe(room.length * 0.42, area, rings, k0);
                Four between = pipe(back, hole * 1.15, 0.006, k0).then(squeeze(1.2, hole));
                return end.then(squeeze(1.0, hole)).then(between).then(end).then(squeeze(0.8, hole));
            }
        }
    }

    /** How much of a note of {@code hz} gets through, and how late: as two numbers, the second for what's a quarter of a turn behind. */
    public double[] through(double hz) {
        double k0 = 2.0 * Math.PI * Math.max(1.0, hz) / FAST;
        double hole = hole();
        Four all = Four.NOTHING;
        // What's high enough goes straight, like light: through any holes that are in line.
        double straight = smooth(700.0, 3600.0, hz) * 0.85;
        double long_ = 0.0;
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            all = all.then(room(room, k0));
            if (i < rooms.size() - 1) {
                all = all.then(pipe(0.012, hole, 0.004, k0));
                long_ += 0.012;
            }
            long_ += room.length;
            straight *= switch (room.kind) {
                case OPEN -> Math.pow(1.0 - Math.min(1.0, room.tune), 1.5) * 0.8;
                case PACKED -> Math.exp(packed(room, k0).im * room.length * 0.1);
                case RESONATOR -> 0.96;
                case TURN -> 0.0;
            };
        }
        double y = FAST / hole;
        C out = new C(2.0, 0.0).over(all.a.plus(all.b.times(1.0 / y)).plus(all.c.times(y)).plus(all.d));
        double late = -k0 * long_;
        out = out.times(1.0 - straight).plus(new C(straight * Math.cos(late), straight * Math.sin(late)));
        return new double[] {out.re, out.im};
    }

    /** How much of a note of {@code hz} gets through, 0 to 1 or thereabouts. */
    public double much(double hz) {
        double[] at = through(hz);
        return Math.hypot(at[0], at[1]);
    }

    /** What it keeps in of a note of {@code hz}, in decibels. */
    public double keeps(double hz) {
        return -20.0 * Math.log10(Math.max(1.0E-4, much(hz)));
    }

    private static double smooth(double from, double to, double at) {
        double t = Math.max(0.0, Math.min(1.0, (at - from) / (to - from)));
        return t * t * (3.0 - 2.0 * t);
    }

    // ---- how loud that makes an engine ----

    /** How much an ear makes of a note of {@code hz}, against one of 1,000. */
    static double ear(double hz) {
        double f = hz * hz;
        return 1.2589 * 148693636.0 * f * f / ((f + 424.36) * Math.sqrt((f + 11599.29) * (f + 544496.41)) * (f + 148693636.0));
    }

    /** What's left of the noise an engine makes that fires {@code hz} times a second, as a share of all of it: by the ear, and never less than what comes through the shell. */
    public double leaves(double hz) {
        double all = 0.0;
        double out = 0.0;
        for (int i = 1; i <= 24; i++) {
            // (Half beats are in there too: no engine's cylinders are all alike.)
            double at = hz * i / 2.0;
            if (at > 7000.0) {
                break;
            }
            double loud = (i % 2 == 0 ? 1.0 : 0.35) * ear(at) / Math.pow(1.0 + at / 160.0, 1.15);
            double much = much(at);
            all += loud * loud;
            out += loud * loud * much * much;
        }
        for (double at : new double[] {900.0, 1500.0, 2400.0, 3800.0}) { // the hiss of the gas
            double much = much(at);
            double loud = STREAMS * ear(at) * 0.35;
            all += loud * loud;
            out += loud * loud * much * much;
        }
        double least = Math.pow(10.0, -MOST / 20.0);
        return Math.sqrt(out / all + least * least);
    }

    /** What it takes off an engine with {@code beats} to every two turns, by the ear and all in all, in decibels: from half way up to where it turns {@code redline}. */
    public double quiets(int beats, double redline) {
        double sum = 0.0;
        int n = 7;
        for (int i = 0; i < n; i++) {
            double left = leaves(beats * redline * (0.3 + 0.65 * i / (n - 1.0)) / 120.0);
            sum += left * left;
        }
        return -10.0 * Math.log10(sum / n);
    }

    /** How much louder or quieter an engine is at {@code rpm} than it is on the whole, with what this takes off it there: 1 is just as loud. */
    public double level(int beats, double rpm, double redline) {
        double here = leaves(beats * rpm / 120.0);
        double usual = Math.pow(10.0, -quiets(beats, redline) / 20.0);
        return Math.max(0.55, Math.min(1.3, Math.pow(here / usual, 0.6)));
    }

    // ---- as an echo ----

    /** What comes out for one sharp click going in, a sample at a time. */
    double[] echo() {
        double[] echo = ECHOES.get(this);
        if (echo == null) {
            if (ECHOES.size() > KEPT) {
                ECHOES.clear();
            }
            echo = click();
            ECHOES.put(this, echo);
        }
        return echo;
    }

    private double[] click() {
        double[] re = new double[TAPS];
        double[] im = new double[TAPS];
        for (int i = 0; i <= TAPS / 2; i++) {
            double[] at = through(Math.max(2.0, (double) i * EngineSynth.RATE / TAPS));
            // (Some of it always finds another way out: through the shell, and the floor of the car.)
            double leaks = Math.pow(Math.max(1.0E-4, Math.hypot(at[0], at[1])), LEAKS);
            re[i] = at[0] * leaks;
            im[i] = i == 0 || i == TAPS / 2 ? 0.0 : at[1] * leaks;
            if (i > 0 && i < TAPS / 2) {
                re[TAPS - i] = re[i];
                im[TAPS - i] = -im[i];
            }
        }
        Waves.turn(re, im, true);
        // (What little is left at the end is let die away, or it'd come round to the start again.)
        for (int i = TAPS * 3 / 4; i < TAPS; i++) {
            re[i] *= 0.5 + 0.5 * Math.cos(Math.PI * (i - TAPS * 0.75) / (TAPS * 0.25));
        }
        return re;
    }

    /** {@code in}, which goes round and round, after it's been through this. */
    double[] heard(double[] in) {
        double[] echo = echo();
        int size = Integer.highestOneBit(in.length + echo.length - 1) * 2;
        double[] a = new double[size];
        double[] b = new double[size];
        // (Two for one: neither of them has another side to it, so they can go in as each other's.)
        System.arraycopy(in, 0, a, 0, in.length);
        System.arraycopy(echo, 0, b, 0, echo.length);
        Waves.turn(a, b, false);
        double[] re = new double[size];
        double[] im = new double[size];
        for (int i = 0; i < size; i++) {
            int j = size - i & size - 1;
            double xr = (a[i] + a[j]) / 2.0;
            double xi = (b[i] - b[j]) / 2.0;
            double yr = (b[i] + b[j]) / 2.0;
            double yi = (a[j] - a[i]) / 2.0;
            re[i] = xr * yr - xi * yi;
            im[i] = xr * yi + xi * yr;
        }
        Waves.turn(re, im, true);
        double[] out = new double[in.length];
        for (int i = 0; i < in.length + echo.length - 1; i++) {
            out[i % in.length] += re[i];
        }
        return out;
    }
}
