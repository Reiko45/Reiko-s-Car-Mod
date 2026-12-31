package com.reiko.cars.bikeparts;

import java.util.Random;
import net.minecraft.util.Mth;

/**
 * Making a fairing or a tail out of a flat sheet. It's rolled back and forth between the wheels of an English wheel till it's as round as the drawing, all along: it's only
 * rolling that does that, and wherever it stops with the wheels shut, there's a ridge. Then it's cut out with snips, a bite at a time, along the line. If there's a
 * screen, that's a flat piece too, warmed till it's soft all over at once and drops over its mold; and too hot, there are bubbles in it. Last, it's put on, with
 * fasteners that hold after a quarter of a turn, and don't any more after a good deal more than that.
 */
public final class SkinWork extends BikeWork {
    public static final int WHEEL = 0;
    public static final int SNIPS = 1;
    public static final int HEAT = 2;
    public static final int FASTEN = 3;
    public static final int DONE = 4;

    /** How many places along the sheet there are to roll. */
    public static final int ACROSS = 24;
    /** How far to each side the wheels reach, in places; and how far it has to go in a step not to leave a ridge. */
    private static final float WHEELS = 1.5F;
    private static final float CREEPS = 0.35F;
    /** How far past each end of the sheet they can go, in places. */
    public static final float PAST = 2.5F;
    /** How near to round enough is round enough, and how much too round nobody'd notice. */
    public static final float NEARLY = 0.08F;
    public static final float EASY = 0.08F;

    /** How many bites it takes to get along the line; and how far off it nobody'd notice, against how high the hand can go. */
    public static final int BITES = 18;
    public static final float FINE = 0.035F;
    /** How long the snips take to open again. */
    private static final int OPENS = 4;

    /** How many places along the screen there are to warm; how warm it has to be to drop, and how hot it bubbles; and how many steps it takes to drop. */
    public static final int PANE = 14;
    public static final float SOFT = 0.62F;
    public static final float BUBBLES = 1.0F;
    public static final int DROPS = 26;

    /** Where a fastener holds, in degrees; how much to each side of that will do; and where it gives. */
    public static final float QUARTER = 90.0F;
    public static final float NEAR = 10.0F;
    public static final float GIVES = 125.0F;

    private final Random random;
    private final boolean screen;
    private final int fasteners;
    private final float gives;
    private int stage;
    private float at;
    private boolean wasDown;

    private final float[] wants = new float[ACROSS];
    private final float[] round = new float[ACROSS];
    private final float[] ridges = new float[ACROSS];
    private boolean rolled;

    private final float[] line = new float[BITES + 1];
    private final float[] cut = new float[BITES + 1];
    private int bites;
    private int since = 99;

    private final float[] warm = new float[PANE];
    private final boolean[] bubbles = new boolean[PANE];
    private int dropped;

    private int fastened;
    private float turned;
    private float speed;
    private final float[] ended;

    SkinWork(ShapedDesign design) {
        this.random = new Random(design.code().hashCode() * 31L + 7L);
        this.screen = design instanceof FairingDesign fairing && fairing.screen().isThere();
        boolean big = design instanceof FairingDesign fairing && fairing.isLong();
        this.fasteners = big ? 8 : design instanceof FairingDesign ? 6 : 4;
        this.ended = new float[fasteners];
        this.gives = (design instanceof FairingDesign fairing ? fairing.metal() : ((TailDesign) design).metal()).gives;
        // How round it has to be is how fast it turns there.
        float most = 0.01F;
        for (int i = 0; i < ACROSS; i++) {
            float t = (i + 0.5F) / ACROSS;
            float[] top = edge(design, Math.max(0.0F, t - 0.07F));
            float[] here = edge(design, t);
            float[] far = edge(design, Math.min(1.0F, t + 0.07F));
            float bends = 0.0F;
            for (int n = 0; n < 3; n++) {
                bends += Math.abs(top[n] + far[n] - 2.0F * here[n]);
            }
            wants[i] = 0.5F * (here[1] + 0.35F * (here[0] - here[2])) + 2.2F * bends;
            most = Math.max(most, wants[i]);
        }
        for (int i = 0; i < ACROSS; i++) {
            wants[i] = Math.clamp(wants[i] / most, 0.28F, 1.0F);
        }
        // (The wheels are as wide as a few of those places, so there's nothing sharper than they are.)
        for (int pass = 0; pass < 3; pass++) {
            float[] was = wants.clone();
            for (int i = 0; i < ACROSS; i++) {
                wants[i] = (was[Math.max(0, i - 1)] + 2.0F * was[i] + was[Math.min(ACROSS - 1, i + 1)]) / 4.0F;
            }
        }
        // And the line's its low edge: all of what the snips can reach, whatever that is.
        float low = Float.MAX_VALUE;
        float high = -Float.MAX_VALUE;
        for (int i = 0; i <= BITES; i++) {
            line[i] = edge(design, (float) i / BITES)[2];
            low = Math.min(low, line[i]);
            high = Math.max(high, line[i]);
        }
        for (int i = 0; i <= BITES; i++) {
            line[i] = 0.2F + 0.6F * (high - low < 0.4F ? 0.5F : (line[i] - low) / (high - low)) + 0.05F * (float) Math.sin(i * 0.9F);
        }
        cut[0] = line[0];
        nextFastener();
    }

    /** {top, wide, low}, {@code t} of the way along it. */
    private static float[] edge(ShapedDesign design, float t) {
        if (design instanceof FairingDesign fairing) {
            float v = t * fairing.end();
            return new float[] {fairing.top(v), fairing.wide(v), fairing.low(v)};
        }
        TailDesign tail = (TailDesign) design;
        return new float[] {tail.top(t), tail.wide(t), tail.low(t)};
    }

    @Override
    protected void rest(boolean down, float hand) {
        at += (hand - at) * 0.4F;
        since++;
        wasDown = down;
    }

    @Override
    protected void work(boolean down, float hand) {
        float was = at;
        at += (hand - at) * 0.4F;
        since++;
        switch (stage) {
            case WHEEL -> roll(down, was);
            case SNIPS -> snip(down, hand);
            case HEAT -> heat(down);
            default -> fasten(down);
        }
        wasDown = down;
    }

    private void next() {
        stage++;
        if (stage == HEAT && !screen) {
            stage++;
        }
        pause = PAUSE;
    }

    // ---- the wheel ----

    private void roll(boolean down, float was) {
        if (down) {
            rolled = true;
            float far = Math.abs(under(at) - under(was));
            // (All of what's gone under it since: a few places at a time.)
            int hops = Math.max(1, (int) Math.ceil(far));
            for (int n = 1; n <= hops; n++) {
                float middle = under(was + (at - was) * n / hops);
                for (int i = 0; i < ACROSS; i++) {
                    float off = (i - middle) / WHEELS;
                    float near = (float) Math.exp(-off * off);
                    round[i] += 0.062F * gives / 0.2F * Math.min(far, 5.0F) / hops * near;
                    if (far < CREEPS) {
                        ridges[i] += 0.03F * (1.0F - far / CREEPS) * near;
                    }
                }
            }
        }
        for (int i = 0; i < ACROSS; i++) {
            if (round[i] < wants[i] - NEARLY) {
                return;
            }
        }
        if (!down) {
            next();
        }
    }

    /** Which place is between the wheels with the hand {@code at}: it can go off either end. */
    public static float under(float at) {
        return at * (ACROSS + 2.0F * PAST) - PAST - 0.5F;
    }

    // ---- the snips ----

    private void snip(boolean down, float hand) {
        if (down && !wasDown && since >= OPENS) {
            since = 0;
            bites++;
            cut[bites] = hand;
            if (bites == BITES) {
                next();
            }
        }
    }

    // ---- the heat gun ----

    private void heat(boolean down) {
        float[] now = warm.clone();
        float middle = at * PANE - 0.5F;
        boolean soft = true;
        for (int i = 0; i < PANE; i++) {
            float left = now[Math.max(0, i - 1)];
            float right = now[Math.min(PANE - 1, i + 1)];
            float off = (i - middle) / 1.6F;
            warm[i] = now[i] + 0.06F * (left + right - 2.0F * now[i]) - 0.0055F * now[i] + (down ? 0.055F * (float) Math.exp(-off * off) : 0.0F);
            if (warm[i] > BUBBLES) {
                bubbles[i] = true;
            }
            soft &= warm[i] >= SOFT;
        }
        if (soft) {
            dropped++;
            if (dropped >= DROPS) {
                next();
            }
        }
    }

    // ---- the fasteners ----

    private void nextFastener() {
        speed = 3.6F + 3.4F * random.nextFloat();
        turned = 0.0F;
    }

    private void fasten(boolean down) {
        if (since < 8) {
            return; // (on to the next)
        }
        if (down) {
            turned = Math.min(GIVES + 20.0F, turned + speed);
        }
        if (!down && turned > 0.0F && turned >= QUARTER - NEAR || turned >= GIVES) {
            ended[fastened] = turned;
            fastened++;
            since = 0;
            if (fastened == fasteners) {
                stage = DONE;
            } else {
                nextFastener();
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
        return rolled;
    }

    /** Where the hand is, 0 to 1. */
    public float at() {
        return at;
    }

    /** How round the sheet should be at place {@code place}, 0 to 1; how round it is; and how much of a ridge there is. */
    public float wants(int place) {
        return wants[place];
    }

    public float round(int place) {
        return round[place];
    }

    public float ridge(int place) {
        return ridges[place];
    }

    /** How high the line is after {@code bite} bites, 0 to 1; how high it's been cut there; and how many there have been. */
    public float line(int bite) {
        return line[bite];
    }

    public float cut(int bite) {
        return cut[bite];
    }

    public int bites() {
        return bites;
    }

    /** Whether the snips are open again. */
    public boolean isOpen() {
        return since >= OPENS;
    }

    /** How warm the screen is at place {@code place}, 1 for so hot it bubbles; whether it has; and how far down it's dropped, 0 to 1. */
    public float warm(int place) {
        return warm[place];
    }

    public boolean isBubbled(int place) {
        return bubbles[place];
    }

    public float dropped() {
        return Math.min(1.0F, (float) dropped / DROPS);
    }

    public boolean hasScreen() {
        return screen;
    }

    /** How many fasteners there are, how many are done, how far each of those was turned, and how far the one that's next has been. */
    public int fasteners() {
        return fasteners;
    }

    public int fastened() {
        return fastened;
    }

    public float ended(int fastener) {
        return ended[fastener];
    }

    public float turned() {
        return stage == FASTEN ? turned : 0.0F;
    }

    public float speed() {
        return speed;
    }

    @Override
    protected float[] faults() {
        float over = 0.0F;
        float rough = 0.0F;
        float short_ = 0.0F;
        for (int i = 0; i < ACROSS; i++) {
            over += Math.max(0.0F, round[i] - wants[i] - EASY);
            rough += Math.min(1.0F, ridges[i]);
            short_ += Math.max(0.0F, wants[i] - NEARLY - round[i]);
        }
        float off = 0.0F;
        for (int i = 1; i <= bites; i++) {
            float by = cut[i] - line[i];
            // (What's left on can be filed off, and what isn't there can't be put back.)
            off += Math.min(0.3F, Math.max(0.0F, Math.abs(by) - FINE)) * (by > 0.0F ? 1.5F : 0.8F);
        }
        int popped = 0;
        for (boolean each : bubbles) {
            popped += each ? 1 : 0;
        }
        float loose = 0.0F;
        for (int i = 0; i < fastened; i++) {
            float past = Math.abs(ended[i] - QUARTER) - NEAR;
            loose += ended[i] >= GIVES ? 1.0F : past > 0.0F ? 0.4F * past / (GIVES - QUARTER - NEAR) : 0.0F;
        }
        float left = switch (stage) {
            case WHEEL -> 60.0F + 30.0F * short_ / ACROSS;
            case SNIPS -> 40.0F + 20.0F * (1.0F - (float) bites / BITES);
            case HEAT -> 30.0F;
            case FASTEN -> 22.0F * (1.0F - (float) fastened / fasteners);
            default -> 0.0F;
        };
        return new float[] {Math.min(40.0F, over / ACROSS * 190.0F), Math.min(30.0F, rough / ACROSS * 150.0F), Math.min(40.0F, off / BITES * 380.0F), Math.min(28.0F, popped * 5.0F), Math.min(26.0F, 26.0F * loose / fasteners), left};
    }

    @Override
    protected String[] names() {
        return new String[] {"round", "ridges", "ragged", "bubbles", "stripped", "unfinished"};
    }

    @Override
    public String toString() {
        return "SkinWork" + java.util.Arrays.toString(faults()) + Mth.floor(at * 100);
    }
}
