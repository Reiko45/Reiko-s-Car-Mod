package com.reiko.cars.sound;

import org.jetbrains.annotations.Nullable;

/**
 * What a car's sound system does to the music that goes through it, a stretch at a time: its speakers play it louder than it was ever
 * made to be, and its subwoofer plays only what's at the bottom of it, hard. (No Minecraft in here, so it can be tried by itself.)
 */
public final class Amplified {
    /** Where the subwoofer takes over, in hertz; and where what it adds of its own stops. */
    private static final double CROSSOVER = 105.0;
    private static final double BUZZ = 320.0;
    /** How far quiet bass is brought up, and how loud it's brought up to. */
    private static final double MOST_GAIN = 9.0;
    private static final double AIM = 0.62;

    private final int channels;
    private final double gain;
    private final boolean sub;
    @Nullable
    private final Beat beat;
    private final Low[] low;
    private final Low[] smooth;
    private final int every;
    /** The loudest the bass has been lately, before any gain. */
    private double peak = 0.02;
    private double readPeak = 0.05;
    private final double fades;
    private double sumBass;
    private double sumAll;
    private int summed;
    private double kick;

    private Amplified(int channels, float rate, double gain, boolean sub, @Nullable Beat beat) {
        this.channels = channels;
        this.gain = gain;
        this.sub = sub;
        this.beat = beat;
        this.low = new Low[] {new Low(CROSSOVER, rate, 0.541), new Low(CROSSOVER, rate, 1.307)};
        this.smooth = new Low[] {new Low(BUZZ, rate, 0.707)};
        this.every = Math.max(1, Math.round(rate / Beat.RATE));
        this.fades = Math.exp(-1.0 / (rate * 4.0));
    }

    /** What comes out of speakers {@code gain} times as loud as usual; how hard it hits goes into {@code beat}. */
    public static Amplified speakers(int channels, float rate, double gain, @Nullable Beat beat) {
        return new Amplified(channels, rate, gain, false, beat);
    }

    /** What comes out of a subwoofer: always one channel. */
    public static Amplified subwoofer(int channels, float rate) {
        return new Amplified(channels, rate, 1.0, true, null);
    }

    /** Plays {@code in}, its channels turn about: what comes out is as long, or for a subwoofer has only the one channel. */
    public short[] play(short[] in) {
        int frames = in.length / channels;
        short[] out = new short[sub ? frames : in.length];
        for (int frame = 0; frame < frames; frame++) {
            double mono = 0.0;
            for (int channel = 0; channel < channels; channel++) {
                mono += in[frame * channels + channel];
            }
            mono /= 32768.0 * channels;
            double deep = low[1].next(low[0].next(mono));
            if (sub) {
                peak = Math.max(Math.abs(deep), peak * fades);
                // Up to where it's worth having, and then into cones that only go so far: that puts back in some of what a small
                // speaker (or a laptop's) can play.
                double driven = deep * Math.min(MOST_GAIN, AIM / Math.max(peak, 0.01)) * 2.8;
                double cone = Math.tanh(driven + 0.22 * driven * driven);
                out[frame] = (short) (30000.0 * smooth[0].next(cone) * 0.92);
            } else {
                for (int channel = 0; channel < channels; channel++) {
                    out[frame * channels + channel] = (short) (32767.0 * limit(in[frame * channels + channel] / 32768.0 * gain));
                }
            }
            if (beat != null) {
                read(deep, mono);
            }
        }
        return out;
    }

    /** As it is while it's quiet enough, and squeezed gently into what's left above that. */
    private static double limit(double x) {
        double size = Math.abs(x);
        return size <= 0.55 ? x : Math.signum(x) * (0.55 + 0.44 * Math.tanh((size - 0.55) / 0.44));
    }

    private void read(double deep, double mono) {
        sumBass += deep * deep;
        sumAll += mono * mono;
        if (++summed < every) {
            return;
        }
        double bass = Math.sqrt(sumBass / summed);
        double all = Math.sqrt(sumAll / summed);
        summed = 0;
        sumBass = sumAll = 0.0;
        readPeak = Math.max(bass, readPeak * 0.9985);
        // Up at once, and back down over a few readings, as a cone (and an eye) does.
        double now = Math.min(1.0, bass / Math.max(0.012, readPeak));
        kick = Math.max(now * now, kick * 0.80);
        beat.add((float) kick, (float) Math.min(1.0, all * 3.2));
    }

    /** Lets through what's below {@code hertz}: half of a steep one, or a gentle one. */
    private static final class Low {
        private final double b0;
        private final double a1;
        private final double a2;
        private double x1;
        private double x2;
        private double y1;
        private double y2;

        Low(double hertz, float rate, double q) {
            double w = 2.0 * Math.PI * Math.min(hertz, rate * 0.45) / rate;
            double alpha = Math.sin(w) / (2.0 * q);
            double a0 = 1.0 + alpha;
            this.b0 = (1.0 - Math.cos(w)) / 2.0 / a0;
            this.a1 = -2.0 * Math.cos(w) / a0;
            this.a2 = (1.0 - alpha) / a0;
        }

        double next(double x) {
            double y = b0 * (x + 2.0 * x1 + x2) - a1 * y1 - a2 * y2;
            x2 = x1;
            x1 = x;
            y2 = y1;
            y1 = Math.abs(y) < 1.0E-18 ? 0.0 : y;
            return y;
        }
    }
}
