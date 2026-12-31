package com.reiko.cars.bikeparts;

import java.util.Random;
import net.minecraft.util.Mth;

/**
 * Making a saddle. A block of foam's ground down to the line, all along, and what's off can't be put back. Then the cover's sewn: the pedal gets the machine going, and it
 * takes a moment to stop, while the seam goes where whoever's at it steers it. And then it's pulled over the foam and tacked down underneath, first on one side and then on
 * the other: it's tight enough when the needle's in the green, and it doesn't stay there by itself.
 */
public final class SaddleWork extends BikeWork {
    public static final int GRIND = 0;
    public static final int SEW = 1;
    public static final int TACK = 2;
    public static final int DONE = 3;

    /** How many places along the foam there are to grind; how high it is at first, 1 being the highest place on the line; and how near it has to get to that, and how far under nobody'd notice. */
    public static final int ACROSS = 30;
    public static final float BLOCK = 1.28F;
    public static final float NEARLY = 0.05F;
    public static final float EASY = 0.03F;
    private static final float WHEEL = 2.0F;

    /** How long the seam is, in stitches; how far off it nobody'd notice, against how far the hand can go; and how fast the machine goes, in stitches a step. */
    public static final int SEAM = 150;
    public static final float FINE = 0.045F;
    public static final float FASTEST = 1.5F;

    /** How many tacks there are; and how tight's right, from and to, and where it tears. */
    public static final int TACKS = 10;
    public static final float SNUG = 0.56F;
    public static final float TIGHT = 0.74F;
    public static final float TEARS = 0.94F;

    private final Random random;
    private final int seed;
    private int stage;
    private float at;
    private boolean wasDown;
    private int since = 99;

    private final float[] wants = new float[ACROSS];
    private final float[] high = new float[ACROSS];
    private boolean ground;

    private float sewn;
    private float speed;
    private float needle = 0.5F;
    private final float[] seam = new float[SEAM + 1];

    private int tacked;
    private float pull;
    private float gives;
    private final float[] tacks = new float[TACKS];

    SaddleWork(SaddleDesign design) {
        this.seed = design.code().hashCode();
        this.random = new Random(seed * 31L + 5L);
        float most = 0.0F;
        for (int i = 0; i < ACROSS; i++) {
            wants[i] = design.thick((i + 0.5F) / ACROSS);
            most = Math.max(most, wants[i]);
        }
        for (int i = 0; i < ACROSS; i++) {
            wants[i] = Math.max(0.15F, wants[i] / most);
            high[i] = BLOCK;
        }
        seam[0] = path(0.0F);
        needle = seam[0];
        gives = 0.8F + 0.4F * random.nextFloat();
    }

    @Override
    protected void rest(boolean down, float hand) {
        at += (hand - at) * 0.4F;
        needle += (hand - needle) * 0.3F;
        since++;
        wasDown = down;
    }

    @Override
    protected void work(boolean down, float hand) {
        at += (hand - at) * 0.4F;
        since++;
        switch (stage) {
            case GRIND -> grind(down);
            case SEW -> sew(down, hand);
            default -> tack(down, hand);
        }
        wasDown = down;
    }

    // ---- the grinder ----

    private void grind(boolean down) {
        if (down) {
            ground = true;
            float middle = at * ACROSS - 0.5F;
            for (int i = 0; i < ACROSS; i++) {
                float off = (i - middle) / WHEEL;
                high[i] = Math.max(0.05F, high[i] - 0.075F * (float) Math.exp(-off * off));
            }
        }
        for (int i = 0; i < ACROSS; i++) {
            if (high[i] > wants[i] + NEARLY) {
                return;
            }
        }
        if (!down) {
            stage = SEW;
            pause = PAUSE;
        }
    }

    // ---- the needle ----

    /** Where the seam's drawn after {@code stitches}, 0 to 1. */
    public float path(float stitches) {
        float s = stitches / SEAM;
        float turn = (seed & 7) * 0.8F;
        float in = Curve.smooth(0.0F, 0.08F, s);
        return 0.5F + in * (0.2F * (float) Math.sin(s * 9.0F + turn) + 0.12F * (float) Math.sin(s * 21.0F + turn * 1.7F)) - in * 0.2F * (float) Math.sin(turn) * (1.0F - s) * 0.5F;
    }

    private void sew(boolean down, float hand) {
        needle += (hand - needle) * 0.3F;
        speed = down ? Math.min(FASTEST, speed + 0.05F) : Math.max(0.0F, speed - 0.12F);
        int from = Mth.floor(sewn);
        sewn = Math.min(SEAM, sewn + speed);
        for (int i = from + 1; i <= Mth.floor(sewn); i++) {
            seam[i] = needle;
        }
        if (sewn >= SEAM) {
            stage = TACK;
            pause = PAUSE;
        }
    }

    // ---- the tacks ----

    private void tack(boolean down, float hand) {
        // It gives a bit all the time, and more when it's tight.
        float slips = 0.07F * (float) Math.sin(steps() * 0.17F + tacked * 2.3F) + 0.04F * (float) Math.sin(steps() * 0.41F + seed % 13);
        pull += (hand * gives + slips - pull) * 0.22F;
        if (since < 10) {
            return;
        }
        if (pull >= TEARS || down && !wasDown) {
            tacks[tacked] = Math.max(0.0F, pull);
            tacked++;
            since = 0;
            pull *= 0.4F;
            gives = 0.8F + 0.4F * random.nextFloat();
            if (tacked == TACKS) {
                stage = DONE;
            }
        }
    }

    // ---- how it's going ----

    @Override
    public int stage() {
        return stage;
    }

    @Override
    protected boolean isDone() {
        return stage >= DONE;
    }

    @Override
    public boolean isUsed() {
        return ground;
    }

    /** Where the hand is, 0 to 1. */
    public float at() {
        return at;
    }

    /** How high the line is at place {@code place}; and how high the foam still is. */
    public float wants(int place) {
        return wants[place];
    }

    public float high(int place) {
        return high[place];
    }

    /** How many stitches there are, how fast it's going, where the needle is, and where stitch {@code stitch} went. */
    public float sewn() {
        return sewn;
    }

    public float speed() {
        return speed;
    }

    public float needle() {
        return needle;
    }

    public float stitch(int stitch) {
        return seam[stitch];
    }

    /** How many tacks are in; how tight it was for each; how tight it is now; and how easily it gives. */
    public int tacked() {
        return tacked;
    }

    public float tack(int tack) {
        return tacks[tack];
    }

    public float pull() {
        return pull;
    }

    public float gives() {
        return gives;
    }

    /** Whether the hammer's ready for the next. */
    public boolean isReady() {
        return since >= 10;
    }

    /** Whether it's done, and there isn't a stitch anybody'd notice off the line, or a tear. */
    public boolean isStraight() {
        float[] faults = faults();
        return isDone() && faults[1] < 0.5F && faults[3] == 0.0F;
    }

    @Override
    protected float[] faults() {
        float low = 0.0F;
        for (int i = 0; i < ACROSS; i++) {
            low += Math.max(0.0F, wants[i] - high[i] - EASY);
        }
        float off = 0.0F;
        int done = Mth.floor(sewn);
        for (int i = 1; i <= done; i++) {
            off += Math.min(0.3F, Math.max(0.0F, Math.abs(seam[i] - path(i)) - FINE));
        }
        float baggy = 0.0F;
        int torn = 0;
        for (int i = 0; i < tacked; i++) {
            if (tacks[i] >= TEARS) {
                torn++;
            } else {
                baggy += Math.min(0.4F, Math.max(0.0F, SNUG - tacks[i])) + 0.6F * Math.max(0.0F, tacks[i] - TIGHT);
            }
        }
        float left = switch (stage) {
            case GRIND -> 80.0F;
            case SEW -> 30.0F + 40.0F * (1.0F - sewn / SEAM);
            case TACK -> 28.0F * (1.0F - (float) tacked / TACKS);
            default -> 0.0F;
        };
        return new float[] {Math.min(45.0F, low / ACROSS * 420.0F), Math.min(40.0F, off / SEAM * 420.0F), Math.min(32.0F, baggy / TACKS * 190.0F), Math.min(36.0F, torn * 7.0F), left};
    }

    @Override
    protected String[] names() {
        return new String[] {"foam", "crooked", "baggy", "torn", "unfinished"};
    }

    @Override
    public String toString() {
        return "SaddleWork" + java.util.Arrays.toString(faults()) + Mth.floor(at * 100);
    }
}
