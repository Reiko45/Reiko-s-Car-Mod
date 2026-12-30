package com.reiko.cars.plating;

import com.reiko.cars.wheels.Forming;
import net.minecraft.util.Mth;

/** Engraving: the graver goes along by itself while it's pushed, and it's to be kept on the line that's been scribed. */
public final class Graving extends Forming {
    /** What a step's input is: how high the hand's held, 0 to {@link #TOP}, plus this if it isn't pushing. */
    public static final int TOP = 60;
    public static final int IDLE = 64;
    /** Off the line by no more than this is as good as on it. */
    public static final float EASY = 0.07F;

    private final float[] waves = new float[5];
    private final float length;
    private float hand = 0.0F;
    private float gone;
    private boolean pushing;
    private int stops;
    private int counted;
    private float off;
    private float slips;

    public Graving(Engraving engraving) {
        // Every pattern has a line of its own, and the more there is to it, the longer it takes.
        int seed = java.util.Arrays.hashCode(engraving.pattern().bytes()) * 31 + engraving.words().hashCode();
        java.util.Random random = new java.util.Random(seed);
        for (int i = 0; i < waves.length; i++) {
            waves[i] = random.nextFloat() * 6.28F;
        }
        length = 8.0F + 8.0F * Math.min(0.5F, engraving.pattern().much()) + 0.25F * engraving.words().length();
    }

    @Override
    protected void advance(int input) {
        boolean push = input < IDLE;
        float to = (input & 63) / (float) TOP * 2.0F - 1.0F;
        hand += (Mth.clamp(to, -1.0F, 1.0F) - hand) * 9.0F * STEP;
        if (pushing && !push) {
            stops++;
        }
        pushing = push;
        if (push) {
            gone += STEP / length;
            counted++;
            float by = Math.abs(hand - line(gone));
            off += Math.max(0.0F, by - EASY);
            slips += by > 0.4F ? STEP : 0.0F;
        }
    }

    /** Where the line is, -1 to 1, {@code along} of the way through. */
    public float line(float along) {
        float x = along * length;
        float ease = Mth.clamp(x / 1.2F, 0.0F, 1.0F);
        return ease * (0.42F * Mth.sin(x * 0.9F + waves[0]) + 0.26F * Mth.sin(x * 1.7F + waves[1]) + 0.12F * Mth.sin(x * 3.1F + waves[2]));
    }

    /** How long there is to go at it for in all, in seconds. */
    public float length() {
        return length;
    }

    /** Where the graver is, -1 to 1. */
    public float hand() {
        return hand;
    }

    public boolean isPushing() {
        return pushing;
    }

    @Override
    protected boolean ended() {
        return gone >= 1.0F;
    }

    @Override
    public boolean isUsed() {
        return gone > 0.0F;
    }

    @Override
    public float heat() {
        return hand;
    }

    @Override
    public float low() {
        return line(gone) - EASY;
    }

    @Override
    public float high() {
        return line(gone) + EASY;
    }

    @Override
    public float done() {
        return gone;
    }

    /** What's taken off for each thing: a shaky line, slips right across it, stopping and starting, and what was never cut. */
    private float[] faults() {
        return new float[] {Math.min(60.0F, off / Math.max(1, counted) * 330.0F), Math.min(30.0F, slips * 9.0F), Math.min(15.0F, Math.max(0, stops - 2) * 2.0F), Math.max(0.0F, 0.99F - gone) * 90.0F};
    }

    @Override
    public int score() {
        float score = 100.0F;
        for (float fault : faults()) {
            score -= fault;
        }
        return Mth.clamp(Math.round(score), WORST, 100);
    }

    @Override
    public String verdict() {
        return worst(faults(), "shaky", "slipped", "stopped", "unfinished");
    }
}
