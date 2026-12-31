package com.reiko.cars.bikeparts;

import net.minecraft.util.Mth;

/**
 * Making handlebars. There are two bends to make on the left and two on the right: the lever's pulled as hard as the hand's high, and what's bent springs back a little
 * when it's let go. Pulled too short, it can be pulled again; too far, and that's how it stays, and then the other side had better be made to match. Then the wires
 * are fished through the inside of it, from the switches to the hole in the middle, round every bend that's just been made.
 */
public final class BarsWork extends BikeWork {
    public static final int BENDS = 4;
    /** How far from a mark, in degrees, nobody would notice; and how much too little can be left to pull again. */
    private static final float NEAR = 0.9F;
    public static final float SHORT = 3.0F;
    public static final float FURTHEST = 150.0F;
    /** The least that's a bend at all. */
    private static final float LEAST = 12.0F;
    /** How far the wire has to go, in steps; how much it moves back when it catches; and how long it takes to get it loose. */
    public static final int THROUGH = 230;
    private static final int BACK = 9;
    private static final int STUCK = 9;
    /** How near the side counts as scraping, of all the room there is. */
    private static final float SCRAPES = 0.8F;

    private final BarsDesign design;
    private final int seed;
    private int stage;

    private final float[] marks = new float[BENDS];
    private final float[] missed = new float[BENDS];
    private int bent;
    private float pulled;
    private float set;
    private int pulls;
    private boolean pulling;
    private int again;
    private float hand = 0.5F;

    private float along;
    private float tip = 0.5F;
    private int snags;
    private int stuck;
    private float scraped;

    public BarsWork(BarsDesign design) {
        this.design = design;
        this.seed = design.code().hashCode() * 31 + 11;
        float[] turns = design.bend().turns();
        for (int i = 0; i < BENDS; i++) {
            marks[i] = Mth.clamp(Math.round(turns[i % 2]), LEAST, 120.0F);
        }
    }

    @Override
    protected void rest(boolean down, float hand) {
        this.hand = hand;
        tip += (hand - tip) * 0.3F;
        pulling = false;
    }

    @Override
    protected void work(boolean down, float hand) {
        this.hand = hand;
        if (stage == 0) {
            bend(down, hand);
        } else {
            thread(down, hand);
        }
    }

    // ---- the bender ----

    /** How far the bend numbered {@code bend} should go, in degrees. On the right, that's however far the left one went. */
    public float mark(int bend) {
        return bend < 2 ? marks[bend] : marks[bend] + (bent > bend - 2 ? missed[bend - 2] : 0.0F);
    }

    /** How fast it goes round with the hand that high, in degrees a step. */
    public static float pull(float hand) {
        return 0.35F + 2.9F * hand * hand;
    }

    private void bend(boolean down, float hand) {
        float springs = design.metal().springs;
        if (down) {
            if (!pulling) {
                // It has to be pulled back to where it was before it bends any more.
                pulled = set / (1.0F - springs);
                pulls++;
                pulling = true;
            }
            pulled = Math.min(FURTHEST, pulled + pull(hand));
            return;
        }
        if (!pulling) {
            return;
        }
        pulling = false;
        set = pulled * (1.0F - springs);
        float off = set - mark(bent);
        if (off < -SHORT) {
            pulled = set;
            return;
        }
        missed[bent] = off;
        again += Math.max(0, pulls - 2);
        bent++;
        pulls = 0;
        pulled = 0.0F;
        set = 0.0F;
        pause = PAUSE;
        if (bent >= BENDS) {
            stage = 1;
            pause = PAUSE * 2;
        }
    }

    // ---- the wire ----

    /** Where the middle of the tube is there, {@code at} of the way through, 0 to 1; and how far to each side of that there's room. */
    public float middle(float at) {
        float out = 0.5F + 0.07F * Mth.sin(at * 11.0F + (seed & 63) * 0.1F) * easing(at);
        for (int i = 0; i < BENDS; i++) {
            float side = (i & 1) == 0 ? 1.0F : -1.0F;
            out += side * (0.1F + 0.13F * marks[i] / 90.0F) * bump(at, i) * ((seed >> i & 1) == 0 ? 1.0F : -1.0F);
        }
        return Mth.clamp(out, 0.14F, 0.86F);
    }

    public float room(float at) {
        float out = 0.15F + 0.012F * design.gauge();
        for (int i = 0; i < BENDS; i++) {
            out -= 0.05F * bump(at, i);
        }
        return out;
    }

    private static float easing(float at) {
        return Mth.clamp(at * 8.0F, 0.0F, 1.0F);
    }

    /** How much of a bend there is there: they're spread out along the way. */
    private static float bump(float at, int bend) {
        float off = (at - (0.2F + 0.2F * bend)) / 0.075F;
        return (float) Math.exp(-off * off);
    }

    private void thread(boolean down, float hand) {
        tip += (hand - tip) * 0.32F;
        if (stuck > 0) {
            stuck--;
            tip = middle(along / THROUGH);
            return;
        }
        if (!down) {
            return;
        }
        float at = (along + 1.0F) / THROUGH;
        float off = Math.abs(tip - middle(at)) / room(at);
        if (off > 1.0F) {
            snags++;
            stuck = STUCK;
            along = Math.max(0.0F, along - BACK);
            return;
        }
        scraped += off > SCRAPES ? 1.0F : 0.0F;
        along++;
        if (along >= THROUGH) {
            stage = 2;
        }
    }

    // ---- how it's going ----

    @Override
    public int stage() {
        return stage;
    }

    @Override
    protected boolean isDone() {
        return stage >= 2;
    }

    @Override
    public boolean isUsed() {
        return bent > 0 || pulled > 6.0F;
    }

    /** How many bends have been made, and how far off the one numbered {@code bend} came out. */
    public int bent() {
        return bent;
    }

    public float missed(int bend) {
        return missed[bend];
    }

    /** How far round what's in the bender is just now; how often it's been pulled; and how hard it's being. */
    public float pulled() {
        return pulled;
    }

    public int pulls() {
        return pulls;
    }

    public float hand() {
        return hand;
    }

    /** How far through the wire's come, 0 to 1; where across the tube its end is; how often it's caught; and whether it has now. */
    public float along() {
        return along / THROUGH;
    }

    public float tip() {
        return tip;
    }

    public int snags() {
        return snags;
    }

    public boolean isStuck() {
        return stuck > 0;
    }

    /** How far apart its two sides are, in degrees: 0 when they're the same. */
    public float lopsided() {
        return bent < 3 ? 0.0F : Math.abs(missed[2]) + (bent < 4 ? 0.0F : Math.abs(missed[3]));
    }

    @Override
    protected float[] faults() {
        float over = 0.0F;
        float under = 0.0F;
        float unlike = 0.0F;
        for (int i = 0; i < bent; i++) {
            if (i < 2) {
                over += Math.max(0.0F, missed[i] - NEAR);
                under += Math.max(0.0F, -missed[i] - NEAR);
            } else {
                unlike += Math.max(0.0F, Math.abs(missed[i]) - NEAR);
            }
        }
        float left = (BENDS - bent) * 15.0F + (stage < 2 ? 30.0F * (1.0F - along / THROUGH) : 0.0F);
        return new float[] {Math.min(35.0F, over * 2.0F), Math.min(35.0F, under * 2.2F), Math.min(45.0F, unlike * 3.4F), Math.min(10.0F, again * 2.0F), Math.min(28.0F, snags * 6.0F),
            Math.min(10.0F, scraped / THROUGH * 40.0F), left};
    }

    @Override
    protected String[] names() {
        return new String[] {"over", "under", "unlike", "again", "snags", "scrapes", "unfinished"};
    }
}
