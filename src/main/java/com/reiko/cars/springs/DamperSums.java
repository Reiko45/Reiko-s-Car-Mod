package com.reiko.cars.springs;

import net.minecraft.util.Mth;

/**
 * What oil does as it's pushed through a shock, or a fork's leg: harder the wider the piston is, the thicker the oil and the more shims it has to lift; and one way for going in,
 * another for coming back out. How hard is against what suits an ordinary car, or an ordinary motorcycle: 1 for either.
 */
public final class DamperSums {
    private static final float[] BORES = {30.0F, 36.0F, 40.0F, 46.0F, 55.0F};
    private static final float[] OILS = {2.5F, 5.0F, 7.5F, 10.0F, 12.5F, 15.0F, 20.0F, 25.0F, 30.0F};
    private static final float[] TUBES = {33.0F, 37.0F, 41.0F, 43.0F, 48.0F, 50.0F};
    /** By {@link Pick#MAKE}: the least gas that keeps the oil from foaming and the most its seals like, in bar; how many minutes of rough road it takes to wear one out; and how well it keeps a tire down. */
    private static final float[] LOW = {4.0F, 14.0F, 12.0F, 10.0F};
    private static final float[] HIGH = {10.0F, 22.0F, 24.0F, 18.0F};
    private static final float[] LASTS = {5.0F, 13.0F, 28.0F, 24.0F};
    private static final float[] HOLDS = {0.0F, 0.02F, 0.025F, 0.005F};
    /** What an ordinary one pushes back with going in at a third of a meter a second, and coming out: newtons. */
    public static final float IN = 550.0F;
    public static final float OUT = 1250.0F;
    /** How stiff an ordinary motorcycle's springs are, in newtons a millimeter: each of a fork's, and the one at the back. */
    private static final float FORK_RATE = 8.0F;
    private static final float BACK_RATE = 60.0F;
    /** How far an ordinary shock goes in, and an ordinary fork, in millimeters. */
    private static final float USUAL_STROKE = 170.0F;
    private static final float USUAL_TRAVEL = 140.0F;

    private final SpringDesign design;
    private final What what;
    /** How hard it is to push in, and to pull out. */
    public final float squash;
    public final float rebound;
    /** How far it goes, in millimeters. */
    public final float stroke;

    static float bore(int pick) {
        return BORES[pick];
    }

    static float oil(int pick) {
        return OILS[pick];
    }

    static float tube(int pick) {
        return TUBES[pick];
    }

    static float gas(int pick) {
        return 2.0F * pick;
    }

    /** How far down from the top of the leg the oil is. */
    static float level(int pick) {
        return 160.0F - 10.0F * pick;
    }

    static float stroke(What what, int pick) {
        return what == What.SHOCKS ? 120.0F + 25.0F * pick : what == What.FORK ? 90.0F + 25.0F * pick : 60.0F;
    }

    static float rate(What what, int pick) {
        return what == What.FORK ? 4.0F + 0.5F * pick : 20.0F + 5.0F * pick;
    }

    DamperSums(SpringDesign design) {
        this.design = design;
        this.what = design.what;
        float wide = what == What.FORK ? (float) Math.pow(tube(design.get(Pick.TUBE)) / 41.0F, 1.2) : Mth.square(bore(design.get(Pick.BODY)) / 36.0F);
        float thick = (float) Math.pow(oil(design.get(Pick.OIL)) / 10.0F, 0.4);
        squash = wide * thick * (0.4F + 0.12F * design.get(Pick.SQUASH));
        rebound = wide * thick * (0.4F + 0.12F * design.get(Pick.REBOUND));
        stroke = what == What.COILOVER ? 60.0F + 6.0F * (design.get(Pick.HIGH) - Pick.USUAL_HIGH) : stroke(what, design.get(Pick.STROKE));
    }

    /** How hard it is to move, both ways together. */
    public float damps() {
        return (squash + rebound) / 2.0F;
    }

    /** How stiff a motorcycle's springs are, against an ordinary one's. */
    public float stiff() {
        return rate(what, design.get(Pick.RATE)) / (what == What.FORK ? FORK_RATE : BACK_RATE) * (what == What.COILOVER && design.get(Pick.WOUND) == Pick.DUAL ? 0.95F : 1.0F);
    }

    /** How far out the two ways are with each other: 0 for just right, 1 for twice as hard one way as it should be. */
    public float lopsided() {
        return Math.abs((float) (Math.log(rebound / squash) / Math.log(2.0)));
    }

    /** How much its oil foams for want of gas on top of it, or enough of it: 0 to 1. */
    public float foams() {
        if (what == What.FORK) {
            return Math.max(0.0F, 2 - design.get(Pick.LEVEL)) / 2.0F * 0.8F;
        }
        float low = LOW[design.get(Pick.MAKE)];
        return Mth.clamp((low - gas(design.get(Pick.GAS))) / low, 0.0F, 1.0F);
    }

    /** How hard it is on its seals, and on everybody's teeth, with more in it than there should be: 0 to 1. */
    public float harsh() {
        return what == What.FORK ? Math.max(0.0F, design.get(Pick.LEVEL) - 6) / 2.0F * 0.8F : Mth.clamp((gas(design.get(Pick.GAS)) - HIGH[design.get(Pick.MAKE)]) / 8.0F, 0.0F, 1.0F);
    }

    /** What there ought to be in it: from so much gas to so much, in bar; or from so far down to so far, for a fork's oil. */
    public float[] wants() {
        return what == What.FORK ? new float[] {level(6), level(2)} : new float[] {LOW[design.get(Pick.MAKE)], HIGH[design.get(Pick.MAKE)]};
    }

    /** How long it goes on doing it before it's too hot to, in minutes. */
    public float lasts() {
        float big = what == What.FORK ? 1.6F * (float) Math.pow(tube(design.get(Pick.TUBE)) / 41.0F, 2.0) : bore(design.get(Pick.BODY)) / 36.0F;
        return LASTS[what == What.FORK ? Pick.MONO_TUBE : design.get(Pick.MAKE)] * big * (1.0F - 0.75F * foams());
    }

    /** What it pushes back with at {@code speed} meters a second, going {@code in} or coming out, in newtons. */
    public float force(float speed, boolean in) {
        float to = speed / 0.3F;
        // (One tube's piston opens up all at once; two let the oil by a little at a time. And with pipes down the side there's a way round, till it's nearly all the way in.)
        int make = what == What.FORK ? Pick.TWIN_TUBE : design.get(Pick.MAKE);
        float curve = make == Pick.TWIN_TUBE ? (float) Math.pow(to, 0.9) : make == Pick.BYPASS ? (float) Math.pow(to, 1.25) : (float) Math.pow(to, 0.62);
        return (in ? IN * squash : OUT * rebound) * curve;
    }

    /** How well it keeps a tire on the road. */
    float grip() {
        float out = what == What.FORK ? (design.is(Pick.FLIP) ? 0.015F : 0.005F) : HOLDS[design.get(Pick.MAKE)] + (design.get(Pick.BODY) >= 2 ? 0.005F : 0.0F);
        return Math.round((out - 0.02F * foams() - 0.01F * harsh() - 0.02F * Math.min(1.0F, lopsided())) * 1000.0F) / 1000.0F;
    }

    /** How much further it goes than an ordinary one, in millimeters. */
    float further() {
        return stroke - (what == What.SHOCKS ? USUAL_STROKE : what == What.FORK ? USUAL_TRAVEL : 60.0F);
    }
}
