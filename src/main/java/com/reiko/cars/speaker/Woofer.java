package com.reiko.cars.speaker;

/**
 * The speakers there are to put in a box, by how they're made. Each comes in every size there is ({@link #INCHES}). The numbers are the ones a real one would come with
 * a sheet of: how low it rings by itself, how much of that its magnet stops, and how big a boxful of air's as springy as its cone is.
 */
public enum Woofer {
    /** Out of a catalog, two for one. */
    THRIFT(new float[] {48, 41, 35, 31, 29}, 0.68F, 0.82F, new float[] {13, 28, 58, 125, 210}, 0.55F, new int[] {90, 120, 160, 200, 250}, 0.75F, 6.0F),
    STREET(new float[] {40, 34, 29, 26, 24}, 0.50F, 0.56F, new float[] {12, 26, 52, 115, 200}, 1.05F, new int[] {180, 250, 350, 450, 550}, 1.0F, 14.0F),
    /** It goes a very long way in and out, and it's in no hurry about it. */
    LONG_THROW(new float[] {35, 30, 26, 23, 21}, 0.42F, 0.46F, new float[] {9, 18, 36, 80, 150}, 2.0F, new int[] {350, 500, 700, 900, 1100}, 1.3F, 36.0F),
    /** A magnet as big as a cake, and no manners. */
    COMPETITION(new float[] {46, 41, 37, 33, 31}, 0.36F, 0.39F, new float[] {7, 15, 32, 72, 130}, 2.3F, new int[] {800, 1000, 1400, 1900, 2300}, 1.45F, 80.0F);

    /** How big across they are, in inches: speakers are, wherever they're from. */
    public static final int[] INCHES = {8, 10, 12, 15, 18};

    /** How low each size rings by itself, in hertz; how much of that's let ring (its own stiffness and all, and only the magnet's doing); and its springiness as liters of air. */
    private final float[] rings;
    public final float damped;
    final float magnet;
    private final float[] springs;
    /** How far its cone can go each way, in centimeters, and what goes into each size before it's cooked, in watts. */
    public final float throwFar;
    private final int[] watts;
    /** How deep it is against most of them; and what a twelve's worth, in dollars. */
    final float deep;
    final float worth;

    Woofer(float[] rings, float damped, float magnet, float[] springs, float throwFar, int[] watts, float deep, float worth) {
        this.rings = rings;
        this.damped = damped;
        this.magnet = magnet;
        this.springs = springs;
        this.throwFar = throwFar;
        this.watts = watts;
        this.deep = deep;
        this.worth = worth;
    }

    public float rings(int size) {
        return rings[size];
    }

    public float springs(int size) {
        return springs[size];
    }

    public int watts(int size) {
        return watts[size];
    }

    /** How much of it moves air, in square centimeters. */
    public static float area(int size) {
        float across = INCHES[size] * 2.54F * 0.84F;
        return (float) Math.PI * across * across / 4.0F;
    }

    /** How big the hole for one is, in centimeters across, and its frame, which goes over the edge of that. */
    public static float hole(int size) {
        return INCHES[size] * 2.54F * 0.93F;
    }

    public static float across(int size) {
        return INCHES[size] * 2.54F + 1.5F;
    }

    /** How far it sticks into the box behind its frame, in centimeters. */
    public float deep(int size) {
        return (4.5F + INCHES[size] * 0.95F) * deep;
    }

    /** How much of the box's air it takes up, in liters. */
    float fills(int size) {
        return 0.0011F * INCHES[size] * INCHES[size] * INCHES[size] * deep;
    }

    /** What it weighs, in kilograms, and what it's worth, in dollars. */
    float mass(int size) {
        float inches = INCHES[size] / 12.0F;
        return 6.0F * inches * inches * deep * deep;
    }

    float worth(int size) {
        return worth * INCHES[size] * INCHES[size] / 144.0F;
    }

    public net.minecraft.network.chat.Component displayName() {
        return net.minecraft.network.chat.Component.translatable("speaker.reikocars.model." + ordinal());
    }
}
