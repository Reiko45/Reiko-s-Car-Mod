package com.reiko.cars.key;

/**
 * The hand work at a Key Bench: a blank under a cutting wheel that goes where the hand does, slowly, and down into the metal for as long as it's held there. What's cut
 * is cut: a notch that's too deep stays that way. After that the burrs are brushed off. Both sides do it alike, a step every tick, from where the hand was and whether it
 * was pressing, so the server can tell how it came out.
 */
public final class Cutting {
    /** The blade, from its shoulder to its tip, and how much of its height there is to cut into: a depth's this many of that. */
    public static final int LONG = 112;
    public static final int HIGH = 34;
    public static final float DEPTH = 2.5F;
    /** Where the first notch is, and how far on each of the others. */
    public static final int FIRST = 14;
    public static final int APART = 14;
    /** The wheel: how wide its edge is to either side, and how steep its flanks. */
    public static final float FLAT = 2.0F;
    public static final float STEEP = 1.8F;
    /** How high over the blade it waits. */
    public static final float CLEAR = -7.0F;
    private static final float DEEPEST = 21.0F;

    private static final float GLIDES = 2.6F;
    private static final float DRAGS = 0.35F;
    private static final float FALLS = 1.5F;
    private static final float LIFTS = 1.6F;
    private static final float BITES = 0.09F;
    private static final float HURRIES = 0.017F;
    private static final float FASTEST = 0.42F;

    /** What's sent for each tick: how far along the hand is, up to this, and what it was doing. */
    public static final int FINE = 254;
    public static final int UP = 0;
    public static final int DOWN = 1;
    public static final int BRUSH = 2;
    public static final int BRUSHING = 3;
    /** As long as anybody can take over it, in ticks. */
    public static final int LONGEST = 2400;

    /** How many samples of a finished blade are kept, and what stands for none cut off it. */
    public static final int SAMPLES = 56;
    private static final char NONE = 'a';

    private final int teeth;
    private final float[] cut = new float[LONG + 1];
    private final float[] burrs = new float[LONG + 1];
    private float at = LONG / 2.0F;
    private float down = CLEAR;
    private float speed = BITES;
    private boolean brushing;
    private float brushAt = -1.0F;
    private int ticks;
    private boolean used;
    private boolean biting;

    /** A blank to be cut to {@code teeth}, not begun on yet. */
    public Cutting(int teeth) {
        this.teeth = teeth;
    }

    /** Where notch {@code i} is, from the shoulder. */
    public static float notch(int i) {
        return FIRST + i * APART;
    }

    /** How deep the metal should be cut {@code x} from the shoulder, for {@code teeth}. */
    public static float ideal(int teeth, float x) {
        float deep = 0.0F;
        for (int i = 0; i < Teeth.CUTS; i++) {
            deep = Math.max(deep, Teeth.at(teeth, i) * DEPTH - Math.max(0.0F, Math.abs(x - notch(i)) - FLAT) * STEEP);
        }
        return deep;
    }

    /** What's to be sent for a hand {@code x} from the shoulder. */
    public static int pack(float x) {
        return Math.clamp(Math.round(x / LONG * FINE), 0, FINE);
    }

    /** Goes on a tick, with the hand at {@code x} (see {@link #pack}), doing {@code what}. */
    public void step(int x, int what) {
        if (isOver()) {
            return;
        }
        ticks++;
        float to = Math.clamp(x, 0, FINE) / (float) FINE * LONG;
        if (brushing || what >= BRUSH) {
            brush(to, what);
            return;
        }
        // Along: it won't be hurried, and hardly at all with the wheel in the metal.
        float most = down > 0.0F && isTouching() ? DRAGS : GLIDES;
        at = Math.clamp(at + Math.clamp((to - at) * 0.5F, -most, most), 0.0F, LONG);
        biting = false;
        if (what == DOWN) {
            float free = room();
            if (down < free - 0.01F) {
                down = Math.min(down + FALLS, free);
                speed = BITES;
            } else {
                down = Math.min(DEEPEST, down + speed);
                speed = Math.min(FASTEST, speed + HURRIES);
                biting = down < DEEPEST;
            }
        } else {
            down = Math.max(CLEAR, down - LIFTS);
            speed = BITES;
        }
        for (int i = 0; i <= LONG; i++) {
            float deep = down - Math.max(0.0F, Math.abs(i - at) - FLAT) * STEEP;
            if (deep > cut[i] + 1.0E-4F) {
                cut[i] = deep;
                burrs[i] = 1.0F;
                used = true;
            }
        }
    }

    /** How far down the wheel can go before it's at the metal. */
    private float room() {
        float free = DEEPEST;
        for (int i = Math.max(0, (int) (at - 14.0F)); i <= Math.min(LONG, (int) (at + 14.0F)); i++) {
            free = Math.min(free, cut[i] + Math.max(0.0F, Math.abs(i - at) - FLAT) * STEEP);
        }
        return free;
    }

    private boolean isTouching() {
        return down >= room() - 0.05F;
    }

    private void brush(float to, int what) {
        brushing = true;
        down = CLEAR;
        biting = false;
        if (what == BRUSHING && brushAt >= 0.0F) {
            // It only does any good while it's moving.
            float far = Math.min(12.0F, Math.abs(to - brushAt));
            float from = Math.min(to, brushAt) - 5.0F;
            float till = Math.max(to, brushAt) + 5.0F;
            for (int i = Math.max(0, (int) from); i <= Math.min(LONG, (int) till); i++) {
                burrs[i] = Math.max(0.0F, burrs[i] - 0.05F * Math.min(6.0F, far));
            }
        }
        brushAt = to;
    }

    // ---- how it is ----

    public int teeth() {
        return teeth;
    }

    /** How far along the wheel is, and how far down: less than nothing's above the metal. */
    public float at() {
        return at;
    }

    public float down() {
        return down;
    }

    /** Whether it's in the metal, and there's sparks. */
    public boolean isBiting() {
        return biting;
    }

    public boolean isBrushing() {
        return brushing;
    }

    /** How deep it's cut {@code x} from the shoulder. */
    public float cut(int x) {
        return cut[Math.clamp(x, 0, LONG)];
    }

    public float burr(int x) {
        return burrs[Math.clamp(x, 0, LONG)];
    }

    /** Whether anything's been cut: then there's no going back. */
    public boolean isUsed() {
        return used;
    }

    public int ticks() {
        return ticks;
    }

    public boolean isOver() {
        return ticks >= LONGEST;
    }

    /** How many depths notch {@code i} is off: more than nothing for too deep. */
    public float off(int i) {
        return cut[(int) notch(i)] / DEPTH - Teeth.at(teeth, i);
    }

    /** How much of what the wheel left there's been brushed off, 0 to 1. */
    public float clean() {
        float was = 0.0F;
        float left = 0.0F;
        for (int i = 0; i <= LONG; i++) {
            if (cut[i] > 0.0F) {
                was++;
                left += burrs[i];
            }
        }
        return was == 0.0F ? 1.0F : 1.0F - left / was;
    }

    /** Whether it'll turn in the lock at all: one notch can be out by one and a half, or two by nearly one. */
    public boolean turns() {
        int out = 0;
        for (int i = 0; i < Teeth.CUTS; i++) {
            float off = Math.abs(off(i));
            if (off > 1.5F) {
                return false;
            }
            out += off > 0.9F ? 1 : 0;
        }
        return out <= 2;
    }

    /** How it came out, 0 to 100. */
    public int score() {
        float right = 0.0F;
        for (int i = 0; i < Teeth.CUTS; i++) {
            // (Nobody's hand is that steady: near enough's as good as it gets.)
            right += Math.clamp(1.0F - (Math.abs(off(i)) - 0.16F) / 0.9F, 0.0F, 1.0F) / Teeth.CUTS;
        }
        float away = 0.0F;
        for (int i = 0; i <= LONG; i++) {
            away += Math.abs(cut[i] - ideal(teeth, i)) / (LONG + 1);
        }
        float shape = Math.clamp(1.0F - (away - 0.45F) / 2.4F, 0.0F, 1.0F);
        return Math.clamp(Math.round(100.0F * (0.72F * right + 0.28F * shape) * (0.8F + 0.2F * clean())), 0, 100);
    }

    /** What to say about it: the last bit of a translation key. */
    public String verdict() {
        if (!turns()) {
            return "wont_turn";
        }
        float worst = 0.0F;
        for (int i = 0; i < Teeth.CUTS; i++) {
            worst = Math.abs(off(i)) > Math.abs(worst) ? off(i) : worst;
        }
        return Math.abs(worst) > 0.35F ? worst > 0.0F ? "deep" : "shallow" : clean() < 0.8F ? "burrs" : score() >= 88 ? "good" : "ragged";
    }

    /** This, once all of {@code trace} has been done to it, two bytes a tick, or as many as there can have been. */
    public Cutting after(byte[] trace, int most) {
        for (int i = 0; i + 1 < trace.length && i / 2 < most; i += 2) {
            step(trace[i] & 255, trace[i + 1]);
        }
        return this;
    }

    // ---- a finished blade, as text ----

    /** What it looks like, a letter for how deep it is at each of {@link #SAMPLES} places. */
    public String profile() {
        StringBuilder out = new StringBuilder(SAMPLES);
        for (int i = 0; i < SAMPLES; i++) {
            out.append((char) (NONE + Math.clamp(Math.round(cut(i * LONG / (SAMPLES - 1))), 0, 25)));
        }
        return out.toString();
    }

    /** One that's been cut by a machine to {@code teeth}. */
    public static String profile(int teeth) {
        StringBuilder out = new StringBuilder(SAMPLES);
        for (int i = 0; i < SAMPLES; i++) {
            out.append((char) (NONE + Math.clamp(Math.round(ideal(teeth, i * LONG / (float) (SAMPLES - 1))), 0, 25)));
        }
        return out.toString();
    }

    /** How deep {@code profile} is at sample {@code i}, as a share of {@link #HIGH}. */
    public static float deep(String profile, int i) {
        return i >= 0 && i < profile.length() ? Math.clamp(profile.charAt(i) - NONE, 0, 25) / (float) HIGH : 0.0F;
    }
}
