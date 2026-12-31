package com.reiko.cars.sound;

import java.util.Random;

/**
 * Makes the sound of an engine out of what's in it. Every time a cylinder fires, a puff of gas goes down the pipe: it echoes up and down
 * in there, gets past whatever muffler there is, and what comes out is what you hear. Over that there's the hiss of the gas, the valves
 * ticking, the engine breathing in, and a turbo or a supercharger's whine.
 *
 * <p>What's made is loops, each a whole number of turns of the engine, whose ends meet: everything's run round twice and the second
 * time's kept, by when what was left ringing at the end is ringing at the start as well.
 *
 * <p>(Nothing of the game's in here, so it can be tried out by itself.)
 */
public final class EngineSynth {
    public static final int RATE = 32000;
    /** How much further each cylinder's puff has to go than the first, of the most any does. */
    private static final double[] FURTHER = {0.0, 0.75, 0.3, 1.0, 0.55, 0.1, 0.9, 0.4};
    /** About how long a loop is, in seconds: long enough that you can't tell it's one. */
    private static final double SECONDS = 1.7;
    private static final double OVERRUN_SECONDS = 2.8;

    private final EngineVoice voice;
    private final double rpm;
    private final Random random;
    private final int cycles;
    private final int length;
    /** What comes out of each bank's cylinders, and the same smoothed: how hard the gas is blowing. */
    private final double[][] banks = new double[2][];

    private EngineSynth(EngineVoice voice, double rpm, double seconds, long seed) {
        this.voice = voice;
        this.random = new Random(voice.seed() * 31L + seed);
        double cycle = 120.0 / rpm;
        this.cycles = Math.max(6, (int) Math.round(seconds / cycle));
        this.length = (int) Math.round(cycles * cycle * RATE);
        this.rpm = 120.0 * cycles * RATE / length;
        this.banks[0] = new double[length];
        this.banks[1] = new double[length];
    }

    /** The engine running at {@code rpm}, pulling. */
    public static short[] loop(EngineVoice voice, double rpm) {
        EngineSynth synth = new EngineSynth(voice, rpm, SECONDS, Math.round(rpm));
        synth.fire(1.0);
        return synth.finish((0.17 + 0.05 * synth.high()) * synth.level());
    }

    /** The engine slowing the car down with the pedal up: next to nothing burning, and what's left going off in the pipe. */
    public static short[] overrun(EngineVoice voice) {
        EngineSynth synth = new EngineSynth(voice, voice.redline() * 0.62, OVERRUN_SECONDS, 7L);
        synth.fire(0.22);
        synth.pops();
        return synth.finish(0.12 * synth.level());
    }

    /** How much louder it is just now than most of the time, for what a muffler of somebody's own keeps in of just these notes. */
    private double level() {
        return voice.through() == null ? 1.0 : voice.through().level(voice.firing().beats(), rpm, voice.redline());
    }

    private double high() {
        return Math.min(1.0, rpm / voice.redline());
    }

    /** How far apart two cylinders' beats are, in samples, for all of them the same distance apart. */
    private double beat() {
        return (double) length / cycles / voice.firing().beats();
    }

    // ---- what comes out of the cylinders ----

    private void fire(double hard) {
        EngineVoice.Firing firing = voice.firing();
        // How big a puff is, and how long it takes to get out: it's quicker out of a small cylinder, and with the engine going fast.
        double size = Math.cbrt(Math.max(0.05, voice.litre()) / 0.5);
        double slow = Math.min(0.00115 * size, 60.0 / rpm * 0.085) * RATE;
        double lumpy = voice.lope() * Math.max(0.0, 1.0 - (rpm - voice.idle()) / (voice.idle() * 2.2));
        double hunts = random.nextDouble() * 2.0 * Math.PI;
        int hunting = Math.max(1, cycles / 5);
        double each = 0.05 + 0.03 * voice.rasp();
        for (int cycle = 0; cycle < cycles; cycle++) {
            // A wild cam lets the last puff back in while it's turning over slowly: some beats are weak, some late, and some don't come at all.
            double breath = 1.0 - 0.45 * lumpy * (0.5 + 0.5 * Math.sin(2.0 * Math.PI * hunting * cycle / cycles + hunts));
            for (int i = 0; i < firing.angles.length; i++) {
                double strength = firing.weights[i] * hard * (1.0 + each * random.nextGaussian()) * breath;
                double late = 0.004 * random.nextGaussian();
                if (voice.isDead(i)) { // it only pumps; and now and then what didn't burn in there goes off in the pipe
                    strength *= random.nextDouble() < 0.05 ? 1.5 : 0.07;
                    late += 0.12;
                }
                if (lumpy > 0.0) {
                    strength *= random.nextDouble() < 0.16 * lumpy ? 0.12 : 1.0 + 0.30 * lumpy * random.nextGaussian();
                    late += 0.05 * lumpy * random.nextGaussian();
                }
                double at = (cycle + firing.angles[i] / 720.0 + late * firing.beats() / 24.0) * length / cycles;
                if (voice.uneven() > 0.0) { // it's further out by some pipes than by others, and there's less left of it when it gets there
                    double further = voice.uneven() * FURTHER[i % FURTHER.length];
                    at += further / 480.0 * RATE;
                    strength *= 1.0 - 0.55 * further;
                }
                puff(banks[firing.banks[i]], at, Math.max(0.0, strength), slow);
            }
        }
    }

    /** Fuel that didn't burn in the engine, burning in the pipe: they come in handfuls. */
    private void pops() {
        double keen = 0.35 + 0.65 * voice.open();
        int handfuls = 7;
        for (int i = 0; i < handfuls; i++) {
            double at = (i + 0.15 + 0.7 * random.nextDouble()) / handfuls * length;
            int n = 1 + random.nextInt(4);
            for (int k = 0; k < n; k++) {
                puff(banks[random.nextInt(2)], at, keen * (1.1 + 1.5 * random.nextDouble()), 0.0006 * RATE);
                at += (0.022 + 0.05 * random.nextDouble()) * RATE;
            }
        }
    }

    /** One puff: up almost at once, and dying away. */
    private void puff(double[] out, double at, double strength, double slow) {
        int from = (int) Math.ceil(at);
        int n = (int) (slow * 9.0);
        for (int i = 0; i < n; i++) {
            double t = (from + i - at) / slow;
            out[Math.floorMod(from + i, length)] += strength * t * Math.exp(1.0 - t) * (t < 1.0 ? t : 1.0);
        }
    }

    // ---- what happens to it on the way out ----

    private short[] finish(double loudness) {
        double[] sound = pipes();
        double[] blowing = envelope(sound, 0.0025);
        sound = muffled(sound, blowing);
        double level = rms(sound);
        // The rest's as loud as it is, whatever the muffler does to the exhaust.
        double[] rest = new double[length];
        breathing(rest);
        ticking(rest);
        blowing(rest);
        double carries = 0.55 + 0.45 * voice.open();
        double[] out = new double[length];
        for (int i = 0; i < length; i++) {
            out[i] = sound[i] / Math.max(1.0E-9, level) + rest[i] * (1.5 - carries);
        }
        // As loud as it's heard to be: an ear, and a small speaker, make little of what's very low.
        double[] low = lowPassed(out, 200.0);
        double[] heard = new double[length];
        for (int i = 0; i < length; i++) {
            heard[i] = out[i] - low[i];
        }
        double scale = loudness / Math.sqrt(rms(out) * 1.9 * rms(heard));
        short[] samples = new short[length];
        for (int i = 0; i < length; i++) {
            // What'd be too loud is rounded off, not cut.
            double v = out[i] * scale;
            double most = 0.62;
            if (Math.abs(v) > most) {
                v = Math.signum(v) * (most + (0.97 - most) * Math.tanh((Math.abs(v) - most) / (0.97 - most)));
            }
            samples[i] = (short) Math.round(v * 32767.0);
        }
        return samples;
    }

    /** Down the pipes and out of the end, where some of it's sent back up again. */
    private double[] pipes() {
        double[] out = new double[length];
        double[][] ends = new double[2][];
        for (int bank = 0; bank < 2; bank++) {
            // One bank's pipe is always a little longer than the other's.
            int delay = Math.max(2, (int) Math.round(2.0 * voice.pipe() * (bank == 0 ? 1.0 : 1.09) / 480.0 * RATE));
            double back = 0.34 + 0.30 * voice.open();
            double[] echo = new double[delay];
            double soft = 0.0;
            double a = lowPass(700.0 + 2600.0 * voice.open());
            double[] in = banks[bank];
            double[] end = ends[bank] = new double[length];
            int turns = rounds(delay * 8);
            for (int n = 0; n < turns * length; n++) {
                int i = n % length;
                int k = n % delay;
                soft += a * (echo[k] - soft);
                double here = in[i] - back * soft;
                echo[k] = here;
                end[i] = here;
            }
        }
        // What you hear isn't the gas but how suddenly it comes: the steeper, the brighter.
        double other = 1.0 - 0.38 * voice.split();
        int apart = (int) Math.round((0.0004 + 0.0035 * voice.split()) * RATE);
        double[] both = new double[length];
        for (int i = 0; i < length; i++) {
            both[i] = ends[0][i] + other * ends[1][Math.floorMod(i - apart, length)];
        }
        double mean = 0.0;
        for (double v : both) {
            mean += v / length;
        }
        double sharp = 5.0 + 7.0 * voice.open();
        for (int i = 0; i < length; i++) {
            out[i] = both[i] - mean + sharp * (both[i] - both[Math.floorMod(i - 1, length)]);
        }
        // Loud enough, and it doesn't come out the shape it went in: that's the rasp.
        double level = rms(out);
        double push = 0.35 + 1.9 * voice.rasp() * (0.35 + 0.65 * high());
        for (int i = 0; i < length; i++) {
            double v = out[i] / level * push;
            out[i] = v >= 0.0 ? Math.tanh(v) : Math.tanh(v * 0.72) / 0.72;
        }
        return out;
    }

    /** Through the muffler, with the hiss of the gas let in at both ends of it. */
    private double[] muffled(double[] in, double[] blowing) {
        double open = voice.open();
        double level = rms(in);
        double[] hiss = noise(500.0 + 900.0 * open, 2600.0 + 4200.0 * open);
        double gas = (0.10 + 0.34 * voice.rasp() + 0.12 * open) * (0.45 + 0.75 * high());
        double[] sound = new double[length];
        double most = 0.0;
        for (double v : blowing) {
            most = Math.max(most, v);
        }
        for (int i = 0; i < length; i++) {
            sound[i] = in[i] / level + hiss[i] * gas * (0.25 + 0.75 * blowing[i] / most) * 1.6;
        }
        if (voice.through() != null) { // room by room, just as they were built
            sound = voice.through().heard(sound);
            open = 1.0;
        } else {
            // Chambers: what's gone round one of them comes out late, and takes some of what's coming straight through with it.
            double chamber = 0.55 * (1.0 - open) + 0.35 * voice.chop();
            sound = plus(sound, chamber, 0.0031);
            sound = plus(sound, -0.6 * chamber, 0.0052);
        }
        // The packing soaks up the top.
        double top = (420.0 + 6000.0 * Math.pow(open, 1.7)) * (1.0 - 0.45 * voice.deep()) + 0.05 * rpm;
        sound = lowPassed(sound, top);
        sound = lowPassed(sound, top * 1.7);
        if (voice.deep() > 0.0) {
            double[] low = lowPassed(lowPassed(sound, 150.0), 210.0);
            for (int i = 0; i < length; i++) {
                sound[i] += low[i] * 1.5 * voice.deep();
            }
        }
        if (voice.chop() > 0.0) { // beats stand apart, with a gap between them
            double[] slow = envelope(sound, 0.006);
            double peak = 0.0;
            for (double v : slow) {
                peak = Math.max(peak, v);
            }
            for (int i = 0; i < length; i++) {
                double t = slow[i] / peak;
                sound[i] *= 1.0 - voice.chop() * 0.85 * (1.0 - Math.min(1.0, 1.5 * t * t));
            }
        }
        if (voice.whistle() > 0.0) {
            double[] tone = ringing(noise(300.0, 9000.0), 1150.0 + 900.0 * high(), 0.9975);
            double[] higher = ringing(noise(300.0, 9000.0), 2420.0 + 1700.0 * high(), 0.9965);
            double now = rms(sound);
            for (int i = 0; i < length; i++) {
                sound[i] += now * voice.whistle() * (0.45 + 0.55 * blowing[i] / most) * (0.75 * tone[i] + 0.35 * higher[i]);
            }
        }
        // Nothing below what a speaker can do.
        double[] rumble = lowPassed(sound, 42.0);
        for (int i = 0; i < length; i++) {
            sound[i] -= rumble[i];
        }
        return sound;
    }

    // ---- the rest of the engine ----

    /** The air going in: a growl through a big intake, a moan through trumpets. */
    private void breathing(double[] out) {
        double loud = voice.intake() * (0.10 + 0.55 * high());
        if (loud <= 0.0) {
            return;
        }
        double[] gulps = new double[length];
        double[] hiss = noise(200.0, 2400.0);
        double slow = Math.min(0.0024, 60.0 / rpm * 0.16) * RATE;
        for (int cycle = 0; cycle < cycles; cycle++) {
            for (double angle : voice.firing().angles) {
                puff(gulps, (cycle + (angle + 380.0) / 720.0) * length / cycles, 1.0 + 0.06 * random.nextGaussian(), slow);
            }
        }
        double[] moan = ringing(gulps, 230.0 + 160.0 * high(), 0.985);
        for (int i = 0; i < length; i++) {
            out[i] += loud * (0.6 * moan[i] + 0.55 * hiss[i] * Math.min(1.5, gulps[i]));
        }
    }

    /** Valves, chains and injectors. */
    private void ticking(double[] out) {
        if (voice.clatter() <= 0.0) {
            return;
        }
        double[] ticks = new double[length];
        double[] hiss = noise(1800.0, 7000.0);
        boolean knocks = voice.clatter() > 0.6; // a diesel's: harder, and with every beat
        int each = voice.firing().beats() * (knocks ? 1 : 2);
        double tail = (knocks ? 0.0016 : 0.0007) * RATE;
        for (int cycle = 0; cycle < cycles; cycle++) {
            for (int k = 0; k < each; k++) {
                double at = (cycle + (k + 0.37) / each) * length / cycles;
                double strength = 0.6 + 0.4 * random.nextDouble();
                int from = (int) at;
                for (int i = 0; i < tail * 6; i++) {
                    ticks[(from + i) % length] += strength * Math.exp(-i / tail);
                }
            }
        }
        double[] hard = ringing(ticks, knocks ? 1750.0 : 3100.0, 0.93);
        double loud = voice.clatter() * (knocks ? 0.62 : 0.22) * (1.0 - 0.45 * high());
        for (int i = 0; i < length; i++) {
            out[i] += loud * (hiss[i] * ticks[i] * 0.9 + 0.25 * hard[i]);
        }
    }

    /** The whine of a turbo or a supercharger. */
    private void blowing(double[] out) {
        if (voice.blower() == EngineVoice.Blower.NONE) {
            return;
        }
        double up = Math.max(0.0, (high() - 0.12) / 0.88);
        double loud = (0.35 + 0.65 * voice.boost()) * (voice.blower() == EngineVoice.Blower.ROOTS ? 0.06 + 0.42 * up : 0.42 * up * up);
        switch (voice.blower()) {
            case ROOTS -> { // its rotors' lobes, geared to the crank: a whole number of them to each turn
                double hums = voice.whirl() <= 0.0 ? cycles * 2.0 * 6.0 : Math.max(1.0, Math.round(cycles * 2.0 * voice.whirl())); // (or to each time round the loop, for one that's geared as somebody liked)
                loud *= voice.howl();
                whine(out, hums, loud, 0.8);
                whine(out, hums * 2.0, loud * 0.55, 0.8);
                whine(out, hums * 3.0, loud * 0.28, 0.8);
            }
            case CENTRIFUGAL -> {
                double hums = voice.whirl() <= 0.0 ? cycles * 2.0 * 26.0 : Math.max(1.0, Math.round(cycles * voice.whirl()) * 2.0);
                loud *= voice.howl();
                whine(out, hums, loud * 0.55, 0.5);
                whine(out, hums * 1.5, loud * 0.30, 0.5);
            }
            default -> { // a turbo spins as it likes: a whistle in a rush of air
                double hz = 2300.0 + 4300.0 * high();
                whine(out, Math.round(hz * length / RATE), loud * 0.34, 0.25);
                double[] rush = noise(hz * 0.55, hz * 1.35);
                for (int i = 0; i < length; i++) {
                    out[i] += rush[i] * loud * 0.38;
                }
            }
        }
    }

    /** A tone going round {@code turns} times in the loop, wavering a little. */
    private void whine(double[] out, double turns, double loud, double wavers) {
        if (turns / length > 0.45) {
            return; // (too high to be there at all)
        }
        double phase = random.nextDouble() * 2.0 * Math.PI;
        for (int i = 0; i < length; i++) {
            double t = 2.0 * Math.PI * i / length;
            out[i] += loud * Math.sin(turns * t + phase + wavers * Math.sin(7.0 * t) + 0.5 * wavers * Math.sin(17.0 * t + 1.0));
        }
    }

    // ---- tools, all of them going round the loop ----

    private static double lowPass(double hz) {
        return 1.0 - Math.exp(-2.0 * Math.PI * Math.min(hz, RATE * 0.45) / RATE);
    }

    /** How many times round it takes for {@code samples} of ringing to have died away, and once more. */
    private int rounds(int samples) {
        return 1 + Math.max(1, (int) Math.ceil((double) samples / length));
    }

    private double[] lowPassed(double[] in, double hz) {
        double a = lowPass(hz);
        double[] out = new double[length];
        double v = 0.0;
        for (int n = 0; n < 2 * length; n++) {
            v += a * (in[n % length] - v);
            out[n % length] = v;
        }
        return out;
    }

    /** With itself added, {@code seconds} late. */
    private double[] plus(double[] in, double much, double seconds) {
        int late = (int) Math.round(seconds * RATE);
        double[] out = new double[length];
        for (int i = 0; i < length; i++) {
            out[i] = in[i] + much * in[Math.floorMod(i - late, length)];
        }
        return out;
    }

    private double[] envelope(double[] in, double seconds) {
        double fall = Math.exp(-1.0 / (seconds * RATE));
        double[] out = new double[length];
        double v = 0.0;
        for (int n = 0; n < 2 * length; n++) {
            v = Math.max(Math.abs(in[n % length]), v * fall);
            out[n % length] = v;
        }
        return lowPassed(out, 0.35 / seconds);
    }

    /** What's in {@code in} at about {@code hz}, ringing on; as loud as noise is. */
    private double[] ringing(double[] in, double hz, double on) {
        double w = 2.0 * Math.PI * hz / RATE;
        double a = 2.0 * on * Math.cos(w);
        double b = -on * on;
        double[] out = new double[length];
        double one = 0.0;
        double two = 0.0;
        for (int n = 0; n < 2 * length; n++) {
            int i = n % length;
            double v = in[i] - in[Math.floorMod(i - 1, length)] + a * one + b * two;
            two = one;
            one = v;
            out[i] = v;
        }
        double level = Math.max(1.0E-9, rms(out));
        for (int i = 0; i < length; i++) {
            out[i] /= level;
        }
        return out;
    }

    /** Noise between two pitches, of loudness 1. */
    private double[] noise(double low, double high) {
        double[] white = new double[length];
        for (int i = 0; i < length; i++) {
            white[i] = random.nextGaussian();
        }
        double[] band = lowPassed(lowPassed(white, high), high);
        double[] under = lowPassed(band, low);
        for (int i = 0; i < length; i++) {
            band[i] -= under[i];
        }
        double level = rms(band);
        for (int i = 0; i < length; i++) {
            band[i] /= level;
        }
        return band;
    }

    static double rms(double[] in) {
        double sum = 0.0;
        for (double v : in) {
            sum += v * v;
        }
        return Math.sqrt(sum / in.length);
    }
}
