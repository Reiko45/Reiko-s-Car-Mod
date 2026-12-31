package com.reiko.cars.bikeparts;

import com.reiko.cars.bikeparts.TankDesign.Form;
import com.reiko.cars.bikeparts.TankDesign.Line;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

/**
 * Making a gas tank. A flat sheet's beaten down into a bag of sand with a mallet till it's as deep as the drawing, all along; it can be beaten again where it isn't
 * deep enough, but nothing makes it shallower. Then its two halves are welded together, as slowly as the bead needs. And then it's filled with air and held
 * under water: wherever there's too little weld, or a hole, there are bubbles, and each of those has to be brazed shut.
 */
public final class TankWork extends BikeWork {
    /** How many places along the sheet there are to beat, and along the seam to weld. */
    public static final int ACROSS = 28;
    public static final int SEAM = 60;
    /** Steps between one blow and the next while the button's held, and the soonest there can be another if it's let go of. */
    private static final int BLOW = 5;
    private static final int QUICK = 3;
    /** How far to each side a blow reaches, in places. */
    private static final float MALLET = 1.7F;
    /** How near to deep enough is deep enough, and how much too deep nobody'd notice. */
    public static final float NEARLY = 0.05F;
    public static final float EASY = 0.07F;
    /** How much weld there has to be to hold the halves together, to keep gas in, and before there's a lump; and how much goes right through. 1 is just right. */
    public static final float JOINED = 0.5F;
    public static final float TIGHT = 0.8F;
    public static final float LUMP = 1.95F;
    public static final float THROUGH = 2.9F;
    private static final float TORCH = 1.5F;
    /** How long a leak takes to close, and how near to it the torch has to be, in places along the seam. */
    public static final int BRAZE = 24;
    private static final float NEAR = 2.4F;
    private static final int MOST_LEAKS = 5;

    /** Somewhere that air gets out. */
    public static final class Leak {
        /** Where along the seam, and how much of it. */
        public final float at;
        public final boolean hole;
        private int closed;

        private Leak(float at, boolean hole) {
            this.at = at;
            this.hole = hole;
        }

        /** How far shut it is, 0 to 1. */
        public float closed() {
            return Math.min(1.0F, (float) closed / (hole ? BRAZE * 3 / 2 : BRAZE));
        }
    }

    private final TankDesign design;
    private int stage;
    private float at = 0.0F;

    private final float[] wants = new float[ACROSS];
    private final float[] deep = new float[ACROSS];
    private int blows;
    private int since = 99;
    private float struck = -1.0F;

    private final float[] bead = new float[SEAM];
    private final boolean[] holes = new boolean[SEAM];
    private int burnt;
    private final List<Leak> leaks = new ArrayList<>();
    private int found;

    public TankWork(TankDesign design) {
        this.design = design;
        float most = 0.0F;
        for (int i = 0; i < ACROSS; i++) {
            float t = (i + 0.5F) / ACROSS;
            wants[i] = design.form().at(Line.TOP, t) - design.form().at(Line.LOW, t) + 0.35F * design.form().at(Line.WIDE, t);
            most = Math.max(most, wants[i]);
        }
        for (int i = 0; i < ACROSS; i++) {
            wants[i] = Math.max(0.2F, wants[i] / most);
        }
    }

    @Override
    protected void rest(boolean down, float hand) {
        at += (hand - at) * 0.4F;
        since++;
        struck = -1.0F;
    }

    @Override
    protected void work(boolean down, float hand) {
        at += (hand - at) * 0.4F;
        since++;
        struck = -1.0F;
        switch (stage) {
            case 0 -> beat(down);
            case 1 -> weld(down);
            default -> braze(down);
        }
    }

    // ---- the mallet ----

    private boolean wasDown;

    private void beat(boolean down) {
        if (down && (since >= BLOW || !wasDown && since >= QUICK)) {
            since = 0;
            blows++;
            struck = at;
            float middle = at * ACROSS - 0.5F;
            for (int i = 0; i < ACROSS; i++) {
                float off = (i - middle) / MALLET;
                deep[i] += design.metal().gives * (float) Math.exp(-off * off);
            }
        }
        wasDown = down;
        for (int i = 0; i < ACROSS; i++) {
            if (deep[i] < wants[i] - NEARLY) {
                return;
            }
        }
        stage = 1;
        pause = PAUSE;
        wasDown = false;
    }

    // ---- the torch ----

    private void weld(boolean down) {
        boolean joined = true;
        if (down) {
            float middle = at * SEAM - 0.5F;
            for (int i = 0; i < SEAM; i++) {
                float off = (i - middle) / TORCH;
                bead[i] += 0.17F * design.metal().melts * (float) Math.exp(-off * off);
                if (bead[i] > THROUGH && !holes[i]) {
                    holes[i] = true;
                    burnt++;
                    for (int k = Math.max(0, i - 2); k <= Math.min(SEAM - 1, i + 2); k++) { // (it all goes at once)
                        holes[k] = true;
                    }
                }
            }
        }
        for (float each : bead) {
            joined &= each >= JOINED;
        }
        if (joined && !down) {
            stage = 2;
            pause = PAUSE * 2;
            dunk();
        }
    }

    /** Under the water with it: finds everywhere it leaks. */
    private void dunk() {
        List<float[]> all = new ArrayList<>(); // (where, how badly, and 1 if it's a hole)
        int from = -1;
        for (int i = 0; i <= SEAM; i++) {
            boolean leaks = i < SEAM && (holes[i] || bead[i] < TIGHT);
            if (leaks && from < 0) {
                from = i;
            } else if (!leaks && from >= 0) {
                boolean hole = false;
                float worst = 0.0F;
                int where = from;
                for (int k = from; k < i; k++) {
                    hole |= holes[k];
                    float bad = holes[k] ? 2.0F : TIGHT - bead[k];
                    if (bad > worst) {
                        worst = bad;
                        where = holes[k] ? (from + i - 1) / 2 : k;
                    }
                }
                all.add(new float[] {where, worst, hole ? 1.0F : 0.0F});
                from = -1;
            }
        }
        all.sort((a, b) -> Float.compare(b[1], a[1]));
        for (float[] each : all.subList(0, Math.min(MOST_LEAKS, all.size()))) {
            leaks.add(new Leak((each[0] + 0.5F) / SEAM, each[2] > 0.0F));
        }
        found = leaks.size();
        if (found == 0) {
            stage = 3;
        }
    }

    private void braze(boolean down) {
        if (down) {
            for (Leak leak : leaks) {
                if (Math.abs(leak.at - at) * SEAM < NEAR && leak.closed() < 1.0F) {
                    leak.closed++;
                    break;
                }
            }
        }
        if (leaks.stream().allMatch(leak -> leak.closed() >= 1.0F)) {
            stage = 3;
        }
    }

    // ---- how it's going ----

    @Override
    public int stage() {
        return stage;
    }

    @Override
    protected boolean isDone() {
        return stage >= 3;
    }

    @Override
    public boolean isUsed() {
        return blows > 0;
    }

    /** Where the hand is along it, 0 to 1. */
    public float at() {
        return at;
    }

    /** How deep the sheet should be at place {@code place}, 0 to 1, and how deep it is. */
    public float wants(int place) {
        return wants[place];
    }

    public float deep(int place) {
        return deep[place];
    }

    /** Where a blow's just landed, or -1; and how many steps ago the last was. */
    public float struck() {
        return struck;
    }

    public int sinceBlow() {
        return since;
    }

    /** How much weld there is at place {@code place}; and whether that's gone through. */
    public float bead(int place) {
        return bead[place];
    }

    public boolean isHole(int place) {
        return holes[place];
    }

    public int burnt() {
        return burnt;
    }

    public List<Leak> leaks() {
        return leaks;
    }

    /** Whether it's been under water, and nothing came out. */
    public boolean isTightAtOnce() {
        return stage >= 3 && found == 0;
    }

    @Override
    protected float[] faults() {
        float over = 0.0F;
        for (int i = 0; i < ACROSS; i++) {
            over += Math.max(0.0F, deep[i] - wants[i] - EASY);
        }
        float lumps = 0.0F;
        float done = 0.0F;
        for (float each : bead) {
            lumps += Math.max(0.0F, Math.min(each, THROUGH) - LUMP);
            done += Math.min(1.0F, each / JOINED);
        }
        long open = leaks.stream().filter(leak -> leak.closed() < 1.0F).count();
        float left = stage == 0 ? 80.0F : stage == 1 ? 25.0F + 45.0F * (1.0F - done / SEAM) : open * 11.0F;
        return new float[] {Math.min(45.0F, over / ACROSS * 200.0F), Math.min(30.0F, burnt * 9.0F), Math.min(25.0F, lumps / SEAM * 85.0F), Math.min(20.0F, found * 3.5F), left};
    }

    @Override
    protected String[] names() {
        return new String[] {"deep", "holes", "lumps", "leaks", "unfinished"};
    }

    @Override
    public String toString() {
        return "TankWork" + java.util.Arrays.toString(faults()) + Mth.floor(at * 100);
    }
}
