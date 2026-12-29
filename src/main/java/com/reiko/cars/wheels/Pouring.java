package com.reiko.cars.wheels;

import net.minecraft.util.Mth;

/**
 * Casting a rim. First the metal's melted, with the burner on for as long as it takes to get it just hot enough; then it's poured, by
 * tipping the ladle. Every part of a mold wants its metal at its own pace: too fast and there's air in it, too slow and it's cold
 * before it's joined up. When it's full to the line that's the end of it.
 */
public final class Pouring extends Forming {
    /** What a step's input is: the burner off or on, or from here up, the ladle tipped by one less than a hundredth for each. */
    public static final int OFF = 0;
    public static final int BURN = 1;
    public static final int TIP = 2;
    /** How far from what it wants the stream can be and nothing's the matter. */
    public static final float EASY = 0.1F;
    /** How full it can get before it's run out over the top, and how full it can be and still do. */
    private static final float BRIM = 1.12F;
    private static final float FULL = 0.985F;
    private static final float OVER = 1.035F;
    /** How long it can stand in the ladle once it's being poured, in steps. */
    private static final int SKIN = 40;

    private final RimDesign design;
    /** How fast it wants pouring, at five places from the bottom of it to the top. */
    private final float[] wants = new float[5];
    private float heat;
    private float tilt;
    private float fill;
    private boolean pouring;
    private int still;
    private int poured;
    private float fast;
    private float slow;
    private float hot;
    private float cold;

    public Pouring(RimDesign design) {
        this.design = design;
        int hash = 17;
        for (byte b : design.bytes()) {
            hash = hash * 31 + b;
        }
        // Slow into the bottom and at the top, and by its shape in between.
        wants[0] = 0.36F;
        wants[1] = 0.6F + 0.12F * design.solid();
        wants[2] = 0.4F + 0.38F * design.solid() + 0.07F * ((hash >>> 3 & 3) - 1.5F);
        wants[3] = 0.6F + 0.12F * design.solid() + 0.05F * ((hash >>> 7 & 3) - 1.5F);
        wants[4] = 0.32F;
    }

    /** How fast it wants pouring when it's {@code full}, 0 to 1. */
    public float wants(float full) {
        float at = Mth.clamp(full, 0.0F, 1.0F) * (wants.length - 1);
        int i = Math.min((int) at, wants.length - 2);
        float t = at - i;
        return Mth.lerp(t * t * (3.0F - 2.0F * t), wants[i], wants[i + 1]);
    }

    @Override
    protected void advance(int input) {
        if (input >= TIP && heat >= 1.0F) {
            pouring = true;
        }
        if (!pouring) {
            heat += (input == BURN ? (1.6F - heat) * 0.21F : -heat * 0.02F) * STEP;
            return;
        }
        heat -= heat * 0.008F * STEP;
        float to = input >= TIP ? Math.min(1.0F, (input - TIP) / 100.0F) : 0.0F;
        tilt = Mth.approach(tilt, to, 1.8F * STEP);
        if (poured == 0 && tilt < 0.02F) {
            return; // (it hasn't started coming yet)
        }
        still = tilt < 0.01F ? still + 1 : 0;
        fill += tilt * STEP / 4.2F;
        poured++;
        if (fill < 1.0F) {
            float off = tilt - wants(fill);
            // (Nobody's at the right speed from the first drop.)
            float counts = Math.min(1.0F, poured / 14.0F);
            fast += Math.max(0.0F, off - EASY) * counts;
            slow += Math.max(0.0F, -off - EASY) * counts;
        }
        hot += Math.max(0.0F, heat - high());
        cold += Math.max(0.0F, low() - heat);
    }

    @Override
    protected boolean ended() {
        return fill >= BRIM || fill >= FULL && tilt < 0.01F || pouring && heat < 1.0F || pouring && still > SKIN;
    }

    @Override
    public boolean isUsed() {
        return pouring;
    }

    /** Whether it's hot enough to be liquid. */
    public boolean isMelted() {
        return heat >= 1.0F;
    }

    public boolean isPouring() {
        return pouring;
    }

    /** How fast it's coming out. */
    public float flow() {
        return tilt;
    }

    @Override
    public float heat() {
        return heat;
    }

    @Override
    public float low() {
        return design.metal().low;
    }

    @Override
    public float high() {
        return design.metal().high;
    }

    @Override
    public float done() {
        return fill;
    }

    /** What's taken off for each thing: too fast, too slow, too hot, too cold, not full, and over the top. */
    private float[] faults() {
        float all = Math.max(1, poured);
        return new float[] {Math.min(45.0F, fast / all * 340.0F), Math.min(45.0F, slow / all * 340.0F), Math.min(40.0F, hot / all * 500.0F), Math.min(40.0F, cold / all * 500.0F),
            Math.max(0.0F, FULL - fill) * 400.0F, Math.max(0.0F, fill - OVER) * 420.0F};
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
        return worst(faults(), "fast", "slow", "hot", "cold", "short", "spilled");
    }
}
