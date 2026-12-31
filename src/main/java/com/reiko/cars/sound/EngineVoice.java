package com.reiko.cars.sound;

/**
 * What an engine sounds like, as numbers: how its cylinders fire, how big they are, how lumpy its camshaft makes it, and what's
 * between them and your ears. {@link EngineSynth} turns one into sound. Two cars built alike have the same voice.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 *
 * @param firing  which cylinders go off when
 * @param litre   how big one cylinder is, in liters
 * @param idle    revs a minute it ticks over at, and {@code redline} the most it turns
 * @param lope    how lumpy it idles, 0 to 1
 * @param open    how little is in the way of the sound: 0 a silencer, 1 bare pipes
 * @param pipe    how long the pipes are, in meters: short ones bark, long ones drone
 * @param split   how far apart the two banks are kept, 0 to 1: a pipe each keeps a V8's rumble, joined ones smooth it out
 * @param deep    how much of the bottom end the muffler keeps and the top it loses, 0 to 1
 * @param rasp    how harsh it is, 0 to 1
 * @param chop    how much the muffler chops it up into beats, 0 to 1
 * @param whistle how much it whistles, 0 to 1
 * @param blower  what blows into it, and {@code boost} how hard
 * @param intake  how much you hear it breathe in, 0 to 1
 * @param clatter how much its valves (or a diesel's injectors) tick, 0 to 1
 * @param dead    how many of its beats don't come, because nothing's firing in there
 * @param whirl   for a supercharger that's been built by hand, how many times it hums for each turn of the engine; 0 for any other
 * @param howl    and how loud it is about it, 1 for one like any other
 * @param uneven  how much further some of them have to go than others before the pipes meet, in meters: it's that which makes some engines burble
 * @param through what's in its muffler, room by room, if somebody's built that themselves; null for any other, which is all in the rest of these
 */
public record EngineVoice(Firing firing, double litre, double idle, double redline, double lope, double open, double pipe, double split, double deep,
                          double rasp, double chop, double whistle, Blower blower, double boost, double intake, double clatter, int dead, double whirl, double howl,
                          double uneven, Muffling through) {
    /** One that fires on every cylinder. */
    public EngineVoice(Firing firing, double litre, double idle, double redline, double lope, double open, double pipe, double split, double deep, double rasp, double chop,
                       double whistle, Blower blower, double boost, double intake, double clatter) {
        this(firing, litre, idle, redline, lope, open, pipe, split, deep, rasp, chop, whistle, blower, boost, intake, clatter, 0, 0.0, 1.0, 0.0, null);
    }

    /** The same engine with a supercharger that hums {@code whirl} times for each turn of it, and is as loud as {@code howl}. */
    public EngineVoice humming(double whirl, double howl) {
        return new EngineVoice(firing, litre, idle, redline, lope, open, pipe, split, deep, rasp, chop, whistle, blower, boost, intake, clatter, dead, whirl, howl, uneven, through);
    }

    /** The same engine through a muffler somebody's built, with {@code through} in it. */
    public EngineVoice through(Muffling through) {
        return new EngineVoice(firing, litre, idle, redline, lope, open, pipe, split, deep, rasp, chop, whistle, blower, boost, intake, clatter, dead, whirl, howl, uneven, through);
    }

    /** The same engine with {@code share} of its cylinders doing nothing. */
    public EngineVoice missing(double share) {
        int beats = share <= 0.0 ? 0 : (int) Math.clamp(Math.round(share * firing.beats()), 1, firing.beats());
        return beats == dead ? this : new EngineVoice(firing, litre, idle, redline, lope, open, pipe, split, deep, rasp, chop, whistle, blower, boost, intake, clatter, beats, whirl, howl, uneven, through);
    }

    /** Whether beat {@code i} is one of those that don't come. */
    boolean isDead(int i) {
        for (int k = 0; k < dead; k++) {
            if ((int) Math.round((k + 0.4) * firing.beats() / dead) % firing.beats() == i) {
                return true;
            }
        }
        return false;
    }

    /** What blows air into an engine. */
    public enum Blower {
        NONE, TURBO, ROOTS, CENTRIFUGAL
    }

    /**
     * When each cylinder fires, in degrees of the 720 that four strokes take; how hard its beat comes out of the pipe; and which of the
     * two banks it's in. It's these that tell engines apart: an inline six's beats are all alike, and a V8's come in ones and twos from
     * either side.
     */
    public enum Firing {
        I3(even(3), w(1, .93, 1.03), b(0, 0, 0)),
        FLAT4(even(4), w(1, .96, .72, .70), b(0, 0, 1, 1)),
        I4(even(4), w(1, .93, 1.02, .95), b(0, 0, 0, 0)),
        ROTARY(even(4), w(1, .86, .98, .88), b(0, 1, 0, 1)),
        V6(even(6), w(1, .84, .97, .86, 1.02, .82), b(0, 1, 0, 1, 0, 1)),
        I6(even(6), w(1, .97, 1.01, .98, 1.02, .96), b(0, 0, 0, 1, 1, 1)),
        V8(even(8), w(1, .92, .98, 1.02, .90, 1, .96, .94), b(0, 1, 1, 0, 1, 0, 0, 1)),
        V12(even(12), w(1, .95, .98, .97, 1.01, .94, 1, .96, .97, .98, 1.02, .95), b(0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1)),
        SINGLE(a(0), w(1), b(0)),
        TWO_STROKE(a(0, 360), w(1, .97), b(0, 0)),
        PARALLEL_TWIN(a(0, 360), w(1, .93), b(0, 1)),
        V_TWIN(a(0, 315), w(1, .94), b(0, 1)),
        TRIPLE(even(3), w(1, .95, 1.02), b(0, 0, 0)),
        // What only comes out of a mold of somebody's own.
        I5(even(5), w(1, .88, 1.04, .9, .97), b(0, 0, 0, 0, 0)),
        I8(even(8), w(1, .98, 1, .97, 1.01, .98, 1, .99), b(0, 0, 1, 1, 0, 0, 1, 1)),
        V4(a(0, 90, 360, 450), w(1, .9, .97, .87), b(0, 1, 0, 1)),
        V10(a(0, 72, 144, 216, 288, 360, 432, 504, 576, 648), w(1, .82, .96, .86, 1.03, .8, .98, .85, 1, .83), b(0, 1, 0, 1, 0, 1, 0, 1, 0, 1)),
        V16(even(16), w(1, .97, .99, .98, 1.01, .97, 1, .98, .99, .98, 1.01, .97, 1, .98, .99, .97), b(0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1, 0, 1)),
        FLAT_TWIN(a(0, 360), w(1, .78), b(0, 0)),
        FLAT6(even(6), w(1, .8, .97, .78, 1.02, .82), b(0, 1, 0, 1, 0, 1));

        final double[] angles;
        final double[] weights;
        final int[] banks;

        Firing(double[] angles, double[] weights, int[] banks) {
            this.angles = angles;
            this.weights = weights;
            this.banks = banks;
        }

        private static double[] even(int n) {
            double[] out = new double[n];
            for (int i = 0; i < n; i++) {
                out[i] = 720.0 * i / n;
            }
            return out;
        }

        private static double[] a(double... angles) {
            return angles;
        }

        private static double[] w(double... weights) {
            return weights;
        }

        private static int[] b(int... banks) {
            return banks;
        }

        /** How many beats there are in two turns. */
        public int beats() {
            return angles.length;
        }
    }

    public EngineVoice {
        // Rounded, so that two that'd sound the same are the same, and are only made once.
        litre = round(litre, 0.05);
        idle = round(idle, 25.0);
        redline = round(Math.max(redline, idle * 2.0), 100.0);
        lope = round(clamp(lope), 0.05);
        open = round(clamp(open), 0.02);
        pipe = round(Math.max(0.2, pipe), 0.05);
        split = round(clamp(split), 0.05);
        deep = round(clamp(deep), 0.05);
        rasp = round(clamp(rasp), 0.05);
        chop = round(clamp(chop), 0.05);
        whistle = round(clamp(whistle), 0.05);
        boost = blower == Blower.NONE ? 0.0 : round(clamp(boost), 0.05);
        intake = round(clamp(intake), 0.05);
        clatter = round(clamp(clatter), 0.05);
        uneven = round(Math.max(0.0, Math.min(1.0, uneven)), 0.02);
    }

    private static double round(double value, double to) {
        return Math.round(value / to) * to;
    }

    private static double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    /** The same on every computer, every time (an enum's own hash isn't): what the unevenness in it comes from. */
    long seed() {
        return firing.ordinal() * 7919L + Math.round(litre * 100.0) * 31L + Math.round(redline);
    }

    /** The revs its loops are made at, slowest first: no more than an octave or so apart, so that none has to be bent far. */
    public double[] revs() {
        double low = idle;
        double high = redline * 0.96;
        int n = Math.max(3, (int) Math.ceil(Math.log(high / low) / Math.log(2.15)) + 1);
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            out[i] = low * Math.pow(high / low, i / (n - 1.0));
        }
        return out;
    }

    /** How much of the loop made at {@code revs[i]} there is at {@code rpm}: they fade into each other half way between. */
    public static double share(double[] revs, int i, double rpm) {
        double at = Math.log(Math.max(1.0, rpm));
        double share = 1.0;
        if (i > 0) {
            share *= fade(at, Math.log(revs[i - 1]), Math.log(revs[i]));
        }
        if (i < revs.length - 1) {
            double over = fade(at, Math.log(revs[i]), Math.log(revs[i + 1]));
            share *= Math.sqrt(1.0 - over * over);
        }
        return share;
    }

    /** From 0 to 1 over the middle of the way from {@code from} to {@code to}, at the same loudness all along. */
    private static double fade(double at, double from, double to) {
        double t = Math.max(0.0, Math.min(1.0, ((at - from) / (to - from) - 0.3) / 0.4));
        return Math.sin(t * Math.PI / 2.0);
    }
}
