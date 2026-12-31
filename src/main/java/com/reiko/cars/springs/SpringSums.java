package com.reiko.cars.springs;

import net.minecraft.util.Mth;

/**
 * What a coil spring does, worked out the way anybody who winds them does it: stiffer by the fourth power of how thick its wire is, softer by the third of how wide it's wound,
 * and softer again for every turn. Millimeters, newtons and megapascals; it's all about one spring of a pair.
 */
public final class SpringSums {
    /** What rests on each spring of an ordinary car; how stiff those are, in newtons a millimeter; and how tall they stand then. */
    public static final float ORDINARY_LOAD = 2900.0F;
    public static final float ORDINARY_RATE = 30.3F;
    public static final float ORDINARY_HEIGHT = 234.0F;
    /** What an ordinary car weighs, in kilograms; and one of the model's pixels, in millimeters. */
    public static final float ORDINARY_MASS = 1300.0F;
    public static final float PIXEL = 62.5F;
    /** How much further down a big bump pushes it. */
    private static final float BUMP = 85.0F;
    /** A spring that's this many times as tall as it's wide bows out in the middle; and how much wire there has to be left to squash for it to be a spring at all. */
    public static final float BOWS = 4.3F;
    private static final float LEAST_ROOM = 60.0F;

    /** Which of the two sorts a spring's stiffness is of, how thick, how wide, how many turns, and how long. */
    public final float wire;
    public final float width;
    public final float turns;
    public final float free;
    public final Steel steel;
    private final int wound;
    private final int form;
    /** How stiff it'd be wound the same all the way up. */
    public final float rate;
    /** How tall it is with all of its turns touching. */
    public final float solid;

    static float wire(int pick) {
        return 9.0F + 0.5F * pick;
    }

    static float width(int pick) {
        return 80.0F + 5.0F * pick;
    }

    static float turns(int pick) {
        return 3.0F + 0.5F * pick;
    }

    static float length(int pick) {
        return 200.0F + 10.0F * pick;
    }

    SpringSums(SpringDesign design) {
        wire = wire(design.get(Pick.WIRE));
        width = width(design.get(Pick.WIDTH));
        turns = turns(design.get(Pick.TURNS));
        free = length(design.get(Pick.LENGTH));
        steel = design.steel();
        wound = design.get(Pick.WOUND);
        form = design.get(Pick.FORM);
        rate = rate(steel, wire, width, turns);
        // (A turn at each end lies flat, and does nothing. Turns that aren't all as wide as each other go down inside one another.)
        solid = (turns + 1.8F) * wire * (form == Pick.STRAIGHT ? 1.0F : form == Pick.CONE ? 0.5F : 0.84F);
    }

    /** How far up the wire is, 0 to 1, once {@code s} of it's been wound (0 to 1): flat at each end, and between them as it's spaced. */
    static float climbs(float s, float turns, int wound) {
        float end = Math.min(0.2F, 0.85F / turns);
        float t = Math.clamp((s - end * 0.6F) / (1.0F - 1.2F * end), 0.0F, 1.0F);
        float eased = t * t * (3.0F - 2.0F * t) * 0.18F + t * 0.82F;
        return switch (wound) {
            // (Close together at the foot, and further and further apart; or close for a third of the way, and then not.)
            case Pick.PROGRESSIVE -> (float) Math.pow(eased, 1.75);
            case Pick.DUAL -> t < 0.42F ? 0.2F * t / 0.42F : 0.2F + 0.8F * (t - 0.42F) / 0.58F;
            default -> eased;
        };
    }

    /** Newtons for a millimeter. */
    public static float rate(Steel steel, float wire, float width, float turns) {
        return steel.twists * 1000.0F * wire * wire * wire * wire / (8.0F * width * width * width * turns);
    }

    /** How far down it goes before it's solid. */
    public float room() {
        return Math.max(0.0F, free - solid);
    }

    /** Whether there's anything to it that could be squashed. */
    public boolean isSound() {
        return room() >= LEAST_ROOM;
    }

    /** What it pushes back with, {@code down} millimeters shorter than it is with nothing on it. */
    public float force(float down) {
        float room = Math.max(1.0F, room());
        float in = Math.min(down, room);
        float force = switch (wound) {
            // (The close turns shut one after another, and leave fewer to do the work.)
            case Pick.PROGRESSIVE -> rate * in * (0.78F + 0.42F * in / room);
            case Pick.DUAL -> in < 0.36F * room ? 0.62F * rate * in : 0.62F * rate * 0.36F * room + 1.32F * rate * (in - 0.36F * room);
            default -> rate * in;
        };
        return force + Math.max(0.0F, down - room) * rate * 40.0F; // (and then it's a lump of steel)
    }

    /** How stiff it is just there. */
    public float stiffAt(float down) {
        return (force(down + 1.0F) - force(Math.max(0.0F, down - 1.0F))) / (down < 1.0F ? 1.0F + down : 2.0F);
    }

    /** How far {@code load} pushes it down. */
    public float down(float load) {
        float low = 0.0F;
        float high = free;
        for (int i = 0; i < 24; i++) {
            float middle = (low + high) / 2.0F;
            if (force(middle) < load) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return (low + high) / 2.0F;
    }

    /** What rests on each spring of a car that weighs {@code mass} kilograms. */
    public static float load(double mass) {
        return (float) (ORDINARY_LOAD * mass / ORDINARY_MASS);
    }

    /** How hard its wire's being twisted, {@code down} from the top, in megapascals: more on the inside of a tight coil. */
    public float strain(float down) {
        float index = width / wire;
        float bent = (4.0F * index - 1.0F) / (4.0F * index - 4.0F) + 0.615F / index;
        return bent * 8.0F * force(Math.min(down, room())) * width / (Mth.PI * wire * wire * wire);
    }

    /** How far it goes when a car that rests {@code load} on it hits something. */
    public float bump(float load) {
        return Math.min(room(), down(load) + BUMP);
    }

    /** How much more than that it'd stand, under {@code load}: 1 is only just enough, and less than that and it'll sag. */
    public float safe(float load) {
        return steel.stands / Math.max(1.0F, strain(bump(load)));
    }

    /** How far there is to go under {@code load} before its turns touch. */
    public float left(float load) {
        return Math.max(0.0F, room() - down(load));
    }

    /** Whether it bows out in the middle instead of going down. */
    public boolean bows() {
        return free / width > (form == Pick.BARREL ? BOWS + 0.5F : BOWS);
    }

    /** What one of them weighs, in kilograms. */
    public float weighs() {
        float long_ = Mth.PI * width * (form == Pick.STRAIGHT ? 1.0F : form == Pick.CONE ? 0.8F : 0.9F) * (turns + 2.0F) / 10.0F;
        float across = Mth.PI * wire * wire / 400.0F;
        return long_ * across * steel.dense / 1000.0F;
    }
}
