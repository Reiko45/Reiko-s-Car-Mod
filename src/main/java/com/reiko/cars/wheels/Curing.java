package com.reiko.cars.wheels;

import net.minecraft.util.Mth;

/**
 * Curing a tire: the press is shut on it, and steam makes the mold hot, a while after the valve's opened, and goes on for a while after
 * it's shut. The rubber sets by itself as long as it's hot enough: then it's to be let out before it's burnt.
 */
public final class Curing extends Forming {
    /** What a step's input is: the steam off or on, or the press opened. */
    public static final int OFF = 0;
    public static final int STEAM = 1;
    public static final int OPEN = 2;
    /** Burnt through: it opens by itself. */
    private static final float BURNT = 1.4F;
    private static final float ENOUGH = 0.96F;
    private static final float TOO_MUCH = 1.07F;

    private final TireDesign design;
    private float steam;
    private float heat;
    private float cure;
    private boolean open;
    private boolean there;
    private int counted;
    private float hot;
    private float cold;

    public Curing(TireDesign design) {
        this.design = design;
    }

    @Override
    protected void advance(int input) {
        if (input == OPEN) {
            open = true;
            return;
        }
        steam += ((input == STEAM ? 1.0F : 0.0F) - steam) * 1.6F * STEP;
        heat += (0.44F * steam - 0.17F * heat) * STEP;
        cure += Mth.clamp((heat - 0.7F) / 0.3F, 0.0F, 2.0F) / needs() * STEP;
        there |= heat >= low();
        if (there) {
            counted++;
            hot += Math.max(0.0F, heat - high());
            cold += Math.max(0.0F, low() - heat);
        }
    }

    /** How long it takes, in seconds, with the heat just right: the thicker the tread, the longer. */
    public float needs() {
        return 8.0F + 2.0F * design.depth().ordinal() + 0.5F * design.width();
    }

    @Override
    protected boolean ended() {
        return open || cure >= BURNT;
    }

    @Override
    public boolean isUsed() {
        return heat > 0.35F;
    }

    /** How much steam's on, 0 to 1. */
    public float steam() {
        return steam;
    }

    public boolean isOpen() {
        return open;
    }

    /** Whether it's as done as it needs to be, and no more. */
    public boolean isReady() {
        return cure >= ENOUGH && cure <= TOO_MUCH;
    }

    @Override
    public float heat() {
        return heat;
    }

    @Override
    public float low() {
        return 1.0F - design.rubber().easy;
    }

    @Override
    public float high() {
        return 1.0F + design.rubber().easy;
    }

    @Override
    public float done() {
        return cure;
    }

    /** What's taken off for each thing: too hot, too cold, opened too soon, and too late. */
    private float[] faults() {
        float all = Math.max(1, counted);
        return new float[] {Math.min(50.0F, hot / all * 450.0F), Math.min(50.0F, cold / all * 450.0F), Math.max(0.0F, ENOUGH - cure) * 260.0F, Math.max(0.0F, cure - TOO_MUCH) * 230.0F};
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
        return worst(faults(), "burnt", "cool", "soon", "late");
    }
}
