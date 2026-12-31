package com.reiko.cars.seats;

import com.reiko.cars.glass.ShapeMaker;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Mth;

/**
 * Making a set of seats out of what they're drawn up as, twenty steps to a second. First their frame's welded: along every joint at an even pace, since too slow burns
 * through it, and too quick doesn't hold. Then the foam's carved, by taking a knife round the outline of it: what's left on can come off yet, but what's gone is gone. And
 * then the cover's pulled over that, and clipped down all round it, a bit at a time: tight, but not too tight, and first on one side and then on the other, or it ends up
 * crooked. What they do is sent on, two bytes for every step, and the server does the same over again, so both have it come out the same.
 */
public final class SeatWork {
    /** More steps than anybody needs: three and a half minutes. */
    public static final int LONGEST = 4200;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a hand's place is out of, each way; and what's added to the first of a step's two bytes with the button down, and to the second to be done with this and go on. */
    public static final int FAR = 127;
    private static final int FLAG = 128;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 14;
    /** How much wider than it's high the bench is. */
    public static final float ASPECT = 2.6F;

    /** How many places a seam's looked at in; how far off it, of how high the bench is, the torch still does it some good; and how much metal a place wants, and is too much for it. */
    public static final int BEADS = 14;
    public static final float BESIDE = 0.13F;
    public static final float ENOUGH = 0.8F;
    public static final float BURNT = 1.75F;
    private static final float HOTTEST = 2.6F;
    /** How much of that goes down in a step, right under the torch and next to it. */
    private static final float DROPS = 0.27F;
    private static final float DROPS_BESIDE = 0.11F;
    private static final int LONGEST_WELD = 1900;

    /** How near the line nobody would notice; and how near it is to be done with. Out of how high the bench is. */
    public static final float NEAR = 0.012F;
    private static final float DONE = 0.022F;
    /** How far the block goes past the line, and how much of the line the knife's on at once. */
    public static final float SPARE = 0.13F;
    private static final float BLADE = 0.035F;
    private static final int LONGEST_CARVE = 1000;

    /** How many clips there are to do; how near one to take hold of the cover there; and how far to pull it for it to be as tight as {@code 1}. */
    public static final int CLIPS = 12;
    public static final float REACH = 0.075F;
    public static final float PULL = 0.17F;
    /** How tight it should be: between these. Any tighter than the last and it tears. */
    public static final float SLACK = 0.55F;
    public static final float TIGHT = 0.86F;
    public static final float TEARS = 1.2F;
    /** How far to one side the cover can have been pulled before it creeps. */
    private static final float CREEPS = 1.9F;
    private static final int LONGEST_COVER = 1100;

    /** What's being done. */
    public enum Stage {
        WELD(32.0F), CARVE(34.0F), COVER(34.0F), OVER(0.0F);

        final float counts;

        Stage(float counts) {
            this.counts = counts;
        }
    }

    private static final Stage[] STAGES = Stage.values();
    private final SeatDesign design;
    private final int seed;
    private int at;
    private int steps;
    private int here;
    private int pause;
    private boolean downBefore;
    private boolean used;

    // The welding: how much metal there is along each joint.
    private final List<float[]> joints;
    private final float[][] beads;
    private int joint;
    private boolean sparks;
    private float spatter;
    private int burns;

    // The foam: how far there is to go to the line, all round it; and where the knife is.
    private final float[][] line;
    private final float[] left = new float[SeatForm.ROUND];
    private float knifeX = 0.5F * ASPECT;
    private float knifeY = 1.0F;
    private boolean cutting;

    // The cover: how tight it is at every clip, less than nothing where it isn't yet.
    private final float[] clips = new float[CLIPS];
    private int holding = -1;
    private float pull;
    private float leansX;
    private float leansY;
    private float crept;
    private int torn;
    private int done;
    private int last = -1;

    public SeatWork(SeatDesign design) {
        this.design = design;
        this.seed = design.code().hashCode();
        this.joints = SeatForm.joints(design);
        this.beads = new float[joints.size()][BEADS];
        this.line = placed(design);
        for (int i = 0; i < left.length; i++) {
            left[i] = SPARE * (0.86F + 0.28F * ShapeMaker.hash(i / 3, 1, seed));
        }
        Arrays.fill(clips, -1.0F);
    }

    /** One that's been done as {@code trace} says. */
    public static SeatWork of(SeatDesign design, byte[] trace) {
        SeatWork out = new SeatWork(design);
        for (int i = 0; i + 1 < trace.length; i += 2) {
            out.step(trace[i] & 255, trace[i + 1] & 255);
        }
        return out;
    }

    /** The first byte of a step: how far across the hand is, 0 to 1, and whether the button's down. And the second: how far up, and whether they've had enough of this. */
    public static int across(boolean down, float x) {
        return (down ? FLAG : 0) | Mth.clamp(Math.round(x * FAR), 0, FAR);
    }

    public static int up(boolean enough, float y) {
        return (enough ? FLAG : 0) | Mth.clamp(Math.round(y * FAR), 0, FAR);
    }

    /** How much of the bench's height a pixel of the back is, laid down on it on its side: its head's on the right. */
    public static float scale(SeatDesign design) {
        float wide = 0.0F;
        for (int i = 0; i <= 10; i++) {
            wide = Math.max(wide, 2.0F * SeatForm.half(design, i / 10.0F));
        }
        return Math.min(0.66F / wide, (ASPECT - 0.7F) / SeatForm.tall(design));
    }

    /** Where on the bench a point of the back is that's {@code x} to the right of its middle, and {@code up} it: across (0 to {@link #ASPECT}) and up (0 to 1). */
    public static float[] laid(SeatDesign design, float x, float up) {
        float scale = scale(design);
        return new float[] {ASPECT / 2.0F + (up - SeatForm.tall(design) / 2.0F) * scale, 0.5F + x * scale};
    }

    /** The outline, laid down on the bench, and which way's out from there. */
    private static float[][] placed(SeatDesign design) {
        float[][] out = SeatForm.outline(design);
        for (int i = 0; i < out.length; i++) {
            float[] at = laid(design, out[i][0], out[i][1]);
            out[i] = new float[] {at[0], at[1], out[i][3], out[i][2]};
        }
        return out;
    }

    /** Goes on a twentieth of a second, with whoever's at it doing that: see {@link #across} and {@link #up}. */
    public void step(int across, int up) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean down = (across & FLAG) != 0;
        float x = (across & FAR) / (float) FAR * ASPECT;
        float y = (up & FAR) / (float) FAR;
        boolean enough = (up & FLAG) != 0;
        if (pause > 0) {
            pause--;
            knifeX = x;
            knifeY = y;
            downBefore = down;
            return;
        }
        here++;
        boolean over = switch (stage()) {
            case WELD -> weld(down, x, y, enough) || here >= LONGEST_WELD;
            case CARVE -> carve(down, x, y) || enough && used || here >= LONGEST_CARVE;
            case COVER -> cover(down, x, y) || enough || here >= LONGEST_COVER;
            case OVER -> false;
        };
        downBefore = down;
        if (over) {
            at++;
            here = 0;
            pause = PAUSE;
            sparks = cutting = false;
            holding = -1;
        }
    }

    // ---- welding ----

    /** How far up the seam of joint {@code which} is, {@code along} it from 0 to 1. */
    public float seam(int which, float along) {
        float bend = 0.26F * (ShapeMaker.hash(which, 2, seed) - 0.5F);
        float slope = 0.24F * (ShapeMaker.hash(which, 3, seed) - 0.5F);
        return 0.5F + slope * (along - 0.5F) + bend * (1.0F - 4.0F * (along - 0.5F) * (along - 0.5F));
    }

    /** Where on the bench a seam starts, and how long it is. */
    public static final float SEAM_X = 0.62F;
    public static final float SEAM = 1.36F;

    private boolean weld(boolean down, float x, float y, boolean enough) {
        sparks = false;
        float along = (x - SEAM_X) / SEAM;
        if (down && along > -0.04F && along < 1.04F) {
            float off = Math.abs(y - seam(joint, Mth.clamp(along, 0.0F, 1.0F)));
            float good = Mth.clamp(1.25F - off / BESIDE * 1.25F, 0.0F, 1.0F);
            sparks = off < BESIDE * 2.0F;
            used |= good > 0.0F;
            if (good < 0.75F) { // (what doesn't go in the seam goes everywhere else)
                spatter += (0.75F - good) * 0.02F;
            }
            float on = Mth.clamp(along, 0.0F, 1.0F) * BEADS - 0.5F;
            float[] bead = beads[joint];
            for (int i = Math.max(0, (int) on - 2); i <= Math.min(BEADS - 1, (int) on + 3); i++) {
                float far = Math.abs(i - on);
                float much = far < 0.5F ? DROPS : far < 1.5F ? DROPS_BESIDE + (DROPS - DROPS_BESIDE) * (1.5F - far) * 0.35F : 0.0F;
                boolean was = bead[i] > BURNT;
                bead[i] = Math.min(HOTTEST, bead[i] + much * good);
                burns += !was && bead[i] > BURNT ? 1 : 0;
            }
        }
        boolean whole = true;
        for (float each : beads[joint]) {
            whole &= each >= ENOUGH;
        }
        if (whole && !down || enough) {
            joint++;
        }
        return joint >= joints.size();
    }

    // ---- carving ----

    private boolean carve(boolean down, float x, float y) {
        cutting = false;
        if (!down) {
            knifeX = x;
            knifeY = y;
            return isCarved();
        }
        // It only goes so fast; and in soft stuff it doesn't go quite where it's pushed.
        Foam foam = design.foam();
        float dx = x - knifeX;
        float dy = y - knifeY;
        float far = (float) Math.hypot(dx, dy);
        float go = far < 1.0E-4F ? 0.0F : Math.min(1.0F, foam.cuts / far);
        float toX = knifeX + dx * go;
        float toY = knifeY + dy * go;
        int parts = Math.max(1, (int) Math.ceil(far * go / 0.02F));
        for (int k = 1; k <= parts; k++) {
            float share = (float) k / parts;
            float px = Mth.lerp(share, knifeX, toX) + foam.wanders * Mth.sin(steps * 0.9F + seed % 7);
            float py = Mth.lerp(share, knifeY, toY) + foam.wanders * Mth.cos(steps * 0.7F + seed % 5);
            for (int i = 0; i < left.length; i++) {
                float ox = px - line[i][0];
                float oy = py - line[i][1];
                float out = ox * line[i][2] + oy * line[i][3];
                float beside = Math.abs(ox * line[i][3] - oy * line[i][2]);
                if (beside < BLADE && out < left[i] && out > -0.16F) {
                    left[i] = out;
                    cutting = true;
                    used = true;
                }
            }
        }
        knifeX = toX;
        knifeY = toY;
        return false;
    }

    private boolean isCarved() {
        for (float each : left) {
            if (each > DONE) {
                return false;
            }
        }
        return true;
    }

    // ---- covering ----

    /** Which clip would pull the cover back to the middle the most, or -1 if they're all in. */
    public int next() {
        int next = -1;
        float best = Float.MAX_VALUE;
        for (int i = 0; i < CLIPS; i++) {
            float[] at = clip(i);
            float leans = (float) Math.hypot(leansX + at[2], leansY + at[3]);
            if (clips[i] < 0.0F && leans < best - 0.01F) {
                best = leans;
                next = i;
            }
        }
        return next;
    }

    /** Which place on the outline clip {@code which} goes at. */
    public static int place(int which) {
        return (which * SeatForm.ROUND / CLIPS + SeatForm.ROUND / CLIPS / 2) % SeatForm.ROUND;
    }

    /** Where clip {@code which} goes: across, and up, and which way to pull it. */
    public float[] clip(int which) {
        return line[place(which)];
    }

    private boolean cover(boolean down, float x, float y) {
        if (holding < 0) {
            if (down && !downBefore) {
                float best = REACH;
                for (int i = 0; i < CLIPS; i++) {
                    float[] at = clip(i);
                    float far = (float) Math.hypot(x - at[0], y - at[1]);
                    if (clips[i] < 0.0F && far < best) {
                        best = far;
                        holding = i;
                    }
                }
                pull = 0.0F;
            }
            return done >= CLIPS;
        }
        float[] at = clip(holding);
        float to = Math.max(0.0F, ((x - at[0]) * at[2] + (y - at[1]) * at[3]) / PULL);
        // (It gives a bit as it's pulled, so it's a moment before it's as tight as it's going to be.)
        pull = Mth.lerp(0.45F, pull, to);
        if (down) {
            if (pull > TEARS) {
                torn++;
                holding = -1;
                pull = 0.0F;
            }
            return false;
        }
        if (pull > 0.2F) { // (let go sooner than that, and it hasn't caught)
            clips[holding] = pull;
            last = holding;
            done++;
            leansX += at[2] * pull;
            leansY += at[3] * pull;
            crept += Math.max(0.0F, (float) Math.hypot(leansX, leansY) - CREEPS);
        }
        holding = -1;
        return done >= CLIPS;
    }

    // ---- how it's going ----

    public Stage stage() {
        return STAGES[at];
    }

    public int stagesDone() {
        return at;
    }

    public boolean isPaused() {
        return pause > 0;
    }

    public boolean isOver() {
        return stage() == Stage.OVER || steps >= LONGEST;
    }

    /** Whether any of it's been done by now, and there's no getting it back. */
    public boolean isUsed() {
        return used;
    }

    public int steps() {
        return steps;
    }

    /** How many joints there are, which is being done, and where on the frame each is. */
    public int joints() {
        return joints.size();
    }

    public int joint() {
        return Math.min(joint, joints.size() - 1);
    }

    public boolean isWelded(int which) {
        return which < joint;
    }

    public float[] jointAt(int which) {
        return joints.get(which);
    }

    /** How much metal's gone down on a joint, at one place along it. */
    public float bead(int which, int place) {
        return beads[which][place];
    }

    public boolean isSparking() {
        return sparks;
    }

    public int burns() {
        return burns;
    }

    /** The outline of it, and how far there is to go to that. */
    public float[] line(int place) {
        return line[place];
    }

    public float left(int place) {
        return left[place];
    }

    public float knifeX() {
        return knifeX;
    }

    public float knifeY() {
        return knifeY;
    }

    public boolean isCutting() {
        return cutting;
    }

    /** How tight it is there, less than 0 if there's no clip in it yet. */
    public float tight(int clip) {
        return clips[clip];
    }

    /** Which clip somebody has hold of, or -1; how hard they're pulling; and which was the last to go in. */
    public int holding() {
        return holding;
    }

    public float pull() {
        return pull;
    }

    public int last() {
        return last;
    }

    public int clipped() {
        return done;
    }

    public int torn() {
        return torn;
    }

    /** How far the cover's been pulled to one side by now, across and up; and whether that's too far. */
    public float[] leans() {
        return new float[] {leansX, leansY};
    }

    public boolean isLopsided() {
        return Math.hypot(leansX, leansY) > CREEPS * 0.75F;
    }

    /** How much of what's being done is, 0 to 1. */
    public float share() {
        return switch (stage()) {
            case WELD -> {
                float some = joint;
                if (joint < joints.size()) {
                    for (float each : beads[joint]) {
                        some += Math.min(1.0F, each / ENOUGH) / BEADS;
                    }
                }
                yield some / joints.size();
            }
            case CARVE -> {
                float sum = 0.0F;
                for (float each : left) {
                    sum += each <= DONE ? 1.0F : 0.0F;
                }
                yield sum / left.length;
            }
            case COVER -> (float) done / CLIPS;
            case OVER -> 1.0F;
        };
    }

    private static final String[] FAULTS = {"gaps", "burnt", "spatter", "lumpy", "gouged", "loose", "tight", "crooked", "torn", "unfinished"};

    /** What's taken off for each of {@link #FAULTS}. */
    private float[] faults() {
        float[] out = new float[FAULTS.length];
        for (Stage stage : STAGES) {
            float counts = stage.counts;
            if (stage.ordinal() > at) {
                out[9] += counts;
                continue;
            }
            switch (stage) {
                case WELD -> {
                    float gaps = 0.0F;
                    float burnt = 0.0F;
                    for (float[] bead : beads) {
                        for (float each : bead) {
                            gaps += Math.max(0.0F, ENOUGH - each) / ENOUGH;
                            burnt += Mth.clamp((each - BURNT + 0.15F) / 0.5F, 0.0F, 1.0F);
                        }
                    }
                    float all = beads.length * BEADS;
                    out[0] = Math.min(counts, gaps / all * 1.3F * counts);
                    out[1] = Math.min(counts, burnt / all * 1.6F * counts);
                    out[2] = Math.min(counts * 0.3F, spatter / beads.length * 2.2F * counts);
                }
                case CARVE -> {
                    float over = 0.0F;
                    float under = 0.0F;
                    for (float each : left) {
                        over += Math.max(0.0F, each - NEAR);
                        under += Math.max(0.0F, -each - NEAR);
                    }
                    out[3] = Math.min(counts, over / left.length / SPARE * 1.6F * counts);
                    out[4] = Math.min(counts, under / left.length * 22.0F * counts);
                }
                case COVER -> {
                    float each = counts / CLIPS;
                    for (float tight : clips) {
                        if (tight < 0.0F) {
                            out[9] += each;
                        } else {
                            out[5] += each * Mth.clamp((SLACK - tight) * 3.0F, 0.0F, 1.0F);
                            out[6] += each * Mth.clamp((tight - TIGHT) * 3.0F, 0.0F, 1.0F);
                        }
                    }
                    out[7] = Math.min(counts * 0.5F, crept * 0.12F * counts);
                    out[8] = Math.min(counts * 0.5F, torn * 4.0F);
                }
                case OVER -> {
                }
            }
        }
        return out;
    }

    /** How it's come out, {@link #WORST} to 100. */
    public int score() {
        float score = 100.0F;
        for (float fault : faults()) {
            score -= fault;
        }
        return Mth.clamp(Math.round(score), WORST, 100);
    }

    /** What was the most wrong with it, as the end of a language key; "good" for nothing much. */
    public String verdict() {
        float[] much = faults();
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 5.0F ? "good" : FAULTS[most];
    }

    /**
     * What somebody with good hands would do next, as a step's two bytes. (For game tests, and for pictures of it being done.)
     *
     * @param off how far off it they are, each way, 0 for not at all
     */
    public int[] steady(float off) {
        float shake = off * (ShapeMaker.hash(steps, 3, 11) - 0.5F) * 2.0F;
        boolean wait = pause > 0;
        switch (stage()) {
            case WELD -> {
                float[] bead = beads[joint];
                int next = 0;
                while (next < BEADS && bead[next] >= ENOUGH + 0.18F) {
                    next++;
                }
                float along = Mth.clamp((next + 0.5F) / BEADS, 0.0F, 1.0F);
                boolean done = true;
                for (float each : bead) {
                    done &= each >= ENOUGH;
                }
                return new int[] {across(!wait && !done, (SEAM_X + along * SEAM) / ASPECT), up(false, seam(joint, along) + shake)};
            }
            case CARVE -> {
                // Round it, a little further on every time.
                float on = Math.max(0, here - 6) * design.foam().cuts * 0.75F;
                float gone = 0.0F;
                int i = 0;
                while (i < line.length && gone < on) {
                    float[] a = line[i % line.length];
                    float[] b = line[(i + 1) % line.length];
                    gone += (float) Math.hypot(a[0] - b[0], a[1] - b[1]);
                    i++;
                }
                boolean round = i >= line.length;
                float[] to = line[i % line.length];
                float by = 0.004F + shake;
                return new int[] {across(!wait && (!round || downBefore && here % 3 != 0), (to[0] + to[2] * by) / ASPECT), up(round && here > 40 && !isCarved(), to[1] + to[3] * by)};
            }
            case COVER -> {
                if (holding < 0) {
                    int next = next();
                    float[] at = clip(Math.max(0, next));
                    return new int[] {across(!wait && !downBefore && next >= 0, at[0] / ASPECT), up(false, at[1])};
                }
                float[] at = clip(holding);
                float far = ((SLACK + TIGHT) / 2.0F + shake * 3.0F) * PULL;
                return new int[] {across(Math.abs(pull - far / PULL) > 0.09F, (at[0] + at[2] * far) / ASPECT), up(false, at[1] + at[3] * far)};
            }
            default -> {
                return new int[] {0, 0};
            }
        }
    }

    @Override
    public String toString() {
        return stage() + " " + score() + " " + verdict() + " " + Arrays.toString(faults());
    }
}
