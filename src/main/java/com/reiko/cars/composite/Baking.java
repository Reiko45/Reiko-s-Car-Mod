package com.reiko.cars.composite;

import net.minecraft.util.Mth;

/**
 * Baking a panel in an autoclave: the heat has to go up as the resin wants it, wait there, go on up and come down again; and once it's gone thin, but
 * before it sets, the pressure has to come on, to squeeze the last of the air out of it.
 */
public final class Baking implements HandJob {
    /** What whoever's at it can be doing. */
    public static final int HEAT = 1;
    public static final int PRESSURE = 2;
    /** How long it takes, in steps. */
    public static final int TAKES = 520;
    private static final float[][] WANTS = {{0.0F, 0.05F}, {0.2F, 0.52F}, {0.4F, 0.55F}, {0.56F, 0.95F}, {0.8F, 0.95F}, {1.0F, 0.35F}};
    /** When the resin's thin: from then to then, as shares of all of it. */
    public static final float THINS = 0.24F;
    public static final float SETS = 0.44F;

    /** How far off what it wants is still all right. */
    public final float slack;
    private int steps;
    private float heat = 0.05F;
    private float rises;
    private float good;
    private float hot;
    private float cold;
    private int opened = -1;

    public Baking(Fiber fiber) {
        slack = fiber == Fiber.GLASS ? 0.1F : 0.075F;
    }

    /** How hot it's to be when {@code share} of it's done. */
    public static float wants(float share) {
        for (int i = 1; i < WANTS.length; i++) {
            if (share <= WANTS[i][0]) {
                float t = (share - WANTS[i - 1][0]) / (WANTS[i][0] - WANTS[i - 1][0]);
                return Mth.lerp(t * t * (3.0F - 2.0F * t), WANTS[i - 1][1], WANTS[i][1]);
            }
        }
        return WANTS[WANTS.length - 1][1];
    }

    @Override
    public void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        rises = Mth.clamp(rises * 0.93F + ((input & HEAT) != 0 ? 0.00072F : -0.00066F), -0.009F, 0.0105F);
        heat = Mth.clamp(heat + rises, 0.0F, 1.35F);
        if (heat <= 0.0F) {
            rises = 0.0F;
        }
        if ((input & PRESSURE) != 0 && opened < 0) {
            opened = steps;
        }
        float off = heat - wants(done());
        good += Mth.clamp(1.0F - (Math.abs(off) - slack) / 0.14F, 0.0F, 1.0F);
        hot += Math.max(0.0F, off - slack);
        cold += Math.max(0.0F, -off - slack);
    }

    /** How far along it is, 0 to 1. */
    public float done() {
        return (float) steps / TAKES;
    }

    public float heat() {
        return heat;
    }

    /** How much pressure's on, 0 to 1. */
    public float pressure() {
        return opened < 0 ? 0.0F : Math.min(1.0F, (steps - opened) / 30.0F);
    }

    /** When the pressure came on, as a share of all of it; or -1 if it hasn't. */
    public float opened() {
        return opened < 0 ? -1.0F : (float) opened / TAKES;
    }

    /** How well timed that was: 0 to 1. */
    private float timing() {
        float at = opened();
        return at < 0.0F ? 0.0F : at < THINS ? Math.max(0.1F, 1.0F - (THINS - at) * 7.0F) : at > SETS ? Math.max(0.0F, 1.0F - (at - SETS) * 6.0F) : 1.0F;
    }

    @Override
    public boolean isUsed() {
        return steps > 60;
    }

    @Override
    public boolean isOver() {
        return steps >= TAKES;
    }

    @Override
    public int score() {
        float band = Mth.clamp((good / Math.max(1, steps) - 0.2F) / 0.76F, 0.0F, 1.0F) * done();
        return Mth.clamp(Math.round((0.72F * band + 0.28F * timing()) * 100.0F), WORST, 100);
    }

    @Override
    public String verdict() {
        float timed = timing();
        return score() >= 85 ? "good" : timed < 0.55F ? opened < 0 ? "no_pressure" : opened() < THINS ? "early" : "late" : hot >= cold ? "hot" : "cold";
    }
}
