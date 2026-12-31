package com.reiko.cars.speaker;

import com.reiko.cars.glass.ShapeMaker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Mth;

/**
 * Building a speaker box out of what it's drawn up as, twenty steps to a second. First the holes are sawn out, one of each sort for a pattern: the blade goes after the hand, no
 * faster than it can cut. Then there's glue along every seam, at an even pace; then screws, each driven till it's flush and no further. Last it's made to sound right: a port starts
 * out too long, and is trimmed till it sings what it should, and there's no putting any back on; and a box without one is gone over for leaks.
 * What they do is sent on, three bytes for every step, and the server does the same over again, so both have it come out the same.
 */
public final class BoxWork {
    /** More steps than anybody needs: two minutes; and how many bytes there are to each. */
    public static final int LONGEST = 2400;
    public static final int BYTES = 3;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a hand's place is out of, each way; and what else there is to a step: the button being down, and being done with this and going on. */
    private static final int FAR = 1023;
    private static final int DOWN = 1 << 20;
    private static final int ENOUGH = 1 << 21;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 14;
    /** How much wider than it's high the place it's done in is. Everything here's in its heights, from its bottom left corner. */
    public static final float ASPECT = 2.0F;
    public static final float MIDDLE = ASPECT / 2.0F;

    // Sawing: how big the line is, how many places it's looked at in, how fast the blade goes, and how far off the line nobody would notice.
    public static final float HOLE = 0.34F;
    public static final int CUTS = 60;
    private static final float CUTTING = 0.017F;
    private static final float FORCED = 0.13F;
    public static final float NEAR = 0.012F;
    private static final int LONGEST_SAW = 700;
    /** Where the seam is that's glued, as far from the middle; how near to it is on it; how much each place wants, and how much is too much. */
    public static final float SEAM_X = 0.8F;
    public static final float SEAM_Y = 0.36F;
    public static final int BEADS = 44;
    public static final float ON_SEAM = 0.05F;
    public static final float THIN = 0.55F;
    public static final float THICK = 1.7F;
    private static final int LONGEST_GLUE = 600;
    /** How far down a screw's flush: between these; and where it strips. */
    public static final float PROUD = 0.9F;
    public static final float SUNK = 1.06F;
    public static final float STRIPS = 1.32F;
    /** How far off its hole one can be started. */
    public static final float BESIDE = 0.022F;
    private static final float REACH = 0.09F;
    /** How far off the note nobody would hear, as a share of it. */
    public static final float TRUE = 0.012F;
    private static final int LONGEST_TUNE = 900;
    /** How near a leak has to be to stop it, and to feel it. */
    public static final float STOPS = 0.055F;
    public static final float FEELS = 0.2F;

    /** What's being done. */
    public enum Stage {
        SAW(30.0F), GLUE(20.0F), SCREWS(25.0F), TUNE(25.0F), LEAKS(25.0F), OVER(0.0F);

        final float counts;

        Stage(float counts) {
            this.counts = counts;
        }
    }

    private final BoxDesign design;
    private final int seed;
    private final List<Stage> stages = new ArrayList<>();
    private int at;
    private int steps;
    private int here;
    private int pause;
    private boolean downBefore;
    private float handX = MIDDLE;
    private float handY = 0.5F;

    // The holes: which one, where the blade is, and how far off the line it went, all round each of them.
    private final boolean[] slots;
    private int hole;
    private float bladeX = MIDDLE;
    private float bladeY = 0.5F;
    private boolean sawing;
    private boolean forcing;
    private final float[][] off;
    private final boolean[][] cut;
    private int last = -1;
    private float rough;
    private boolean started;

    // The glue.
    private final float[] bead = new float[BEADS];
    private float dripped;
    private boolean squeezing;

    // The screws: how far beside its hole each is, and how far down.
    private final float[][] holes;
    private final float[] beside;
    private final float[] down;
    private int driving = -1;
    private final float bites;

    // The port: how long it still is against how long it should be; and how hard it's being cut.
    private float port;
    private int quiet = 100;
    private float trimming;

    // Leaks.
    private final float[][] leaks;
    private final boolean[] stopped;
    private int wasted;

    public BoxWork(BoxDesign design) {
        this.design = design;
        this.seed = design.code().hashCode();
        boolean sealed = design.kind() == BoxTuning.SEALED;
        this.slots = sealed ? new boolean[] {false} : new boolean[] {false, design.is(BoxChoice.SLOT)};
        this.off = new float[slots.length][CUTS];
        this.cut = new boolean[slots.length][CUTS];
        int screws = 8;
        this.holes = new float[screws][];
        for (int i = 0; i < screws; i++) {
            holes[i] = seam((i + 0.5F) / screws);
        }
        this.beside = new float[screws];
        this.down = new float[screws];
        this.bites = switch (design.wood().sort) { // (what's soft lets one in quicker)
            case PRESSED -> 0.036F;
            case PLY -> 0.031F;
            case WOOD -> 0.028F;
            case METAL, CLEAR -> 0.024F;
        };
        this.port = 1.45F + 0.25F * ShapeMaker.hash(1, 2, seed);
        this.leaks = new float[4][];
        for (int i = 0; i < leaks.length; i++) {
            leaks[i] = seam((i + 0.15F + 0.7F * ShapeMaker.hash(i, 3, seed)) / leaks.length);
        }
        this.stopped = new boolean[leaks.length];
        stages.addAll(List.of(Stage.SAW, Stage.GLUE, Stage.SCREWS, sealed ? Stage.LEAKS : Stage.TUNE, Stage.OVER));
    }

    /** One that's been done as {@code trace} says. */
    public static BoxWork of(BoxDesign design, byte[] trace) {
        BoxWork out = new BoxWork(design);
        for (int i = 0; i + BYTES - 1 < trace.length; i += BYTES) {
            out.step(trace[i] & 255 | (trace[i + 1] & 255) << 8 | (trace[i + 2] & 255) << 16);
        }
        return out;
    }

    /** A step, as a number with {@link #BYTES} to it: whether the button's down, whether they've had enough of this, and where the hand is. */
    public static int hand(boolean down, boolean enough, float x, float y) {
        return Mth.clamp(Math.round(x / ASPECT * FAR), 0, FAR) | Mth.clamp(Math.round(y * FAR), 0, FAR) << 10 | (down ? DOWN : 0) | (enough ? ENOUGH : 0);
    }

    /** Where {@code along} the seam is, 0 to 1: it starts at the bottom left, and goes round by the right. */
    public static float[] seam(float along) {
        float all = 4.0F * (SEAM_X + SEAM_Y);
        float at = Mth.positiveModulo(along, 1.0F) * all;
        if (at < 2.0F * SEAM_X) {
            return new float[] {MIDDLE - SEAM_X + at, 0.5F - SEAM_Y};
        }
        at -= 2.0F * SEAM_X;
        if (at < 2.0F * SEAM_Y) {
            return new float[] {MIDDLE + SEAM_X, 0.5F - SEAM_Y + at};
        }
        at -= 2.0F * SEAM_Y;
        if (at < 2.0F * SEAM_X) {
            return new float[] {MIDDLE + SEAM_X - at, 0.5F + SEAM_Y};
        }
        return new float[] {MIDDLE - SEAM_X, 0.5F + SEAM_Y - (at - 2.0F * SEAM_X)};
    }

    /** How far from the middle the line to saw along is, {@code turn} of the way round (0 to 1, from the right, over the top): a circle, or a slot with round corners. */
    public static float line(boolean slot, float turn) {
        if (!slot) {
            return HOLE;
        }
        float cos = Math.abs(Mth.cos(turn * 2.0F * Mth.PI)) / 0.62F;
        float sin = Math.abs(Mth.sin(turn * 2.0F * Mth.PI)) / 0.2F;
        return (float) Math.pow(Math.pow(cos, 8.0) + Math.pow(sin, 8.0), -1.0 / 8.0);
    }

    /** Goes on a twentieth of a second, with whoever's at it doing that: see {@link #hand}. */
    public void step(int hand) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean press = (hand & DOWN) != 0;
        float x = (hand & FAR) / (float) FAR * ASPECT;
        float y = (hand >> 10 & FAR) / (float) FAR;
        if (pause > 0) {
            pause--;
            handX = bladeX = x;
            handY = bladeY = y;
            downBefore = true; // (nothing starts till it's been let go of)
            return;
        }
        here++;
        boolean done = switch (stage()) {
            case SAW -> saw(press, x, y) || here >= LONGEST_SAW;
            case GLUE -> glue(press, x, y) || here >= LONGEST_GLUE;
            case SCREWS -> screw(press, x, y);
            case TUNE -> tune(press, y) || here >= LONGEST_TUNE;
            case LEAKS -> leak(press, x, y) || here >= LONGEST_TUNE;
            case OVER -> false;
        };
        downBefore = press;
        handX = x;
        handY = y;
        if (done || (hand & ENOUGH) != 0 && started && (stage() != Stage.SAW || hole > 0)) {
            if (stage() == Stage.SAW && hole + 1 < slots.length) {
                hole++;
                last = -1;
            } else {
                at++;
            }
            here = 0;
            pause = PAUSE;
            sawing = forcing = squeezing = false;
            trimming = 0.0F;
        }
    }

    // ---- sawing ----

    private boolean saw(boolean press, float x, float y) {
        sawing = forcing = false;
        if (!press) {
            // (Up out of the wood it's wherever the hand is.)
            bladeX = x;
            bladeY = y;
            last = -1;
            return isSawn();
        }
        float dx = x - bladeX;
        float dy = y - bladeY;
        float far = (float) Math.hypot(dx, dy);
        forcing = far > FORCED && downBefore;
        float by = Math.min(1.0F, CUTTING / Math.max(1.0E-5F, far));
        float wander = forcing ? (far - FORCED) * 0.16F * (ShapeMaker.hash(steps, 5, seed) - 0.3F) : 0.0F;
        bladeX += dx * by - (far > 0.0F ? dy / far * wander : 0.0F);
        bladeY += dy * by + (far > 0.0F ? dx / far * wander : 0.0F);
        float outX = bladeX - MIDDLE;
        float outY = bladeY - 0.5F;
        float turn = Mth.positiveModulo((float) (Math.atan2(outY, outX) / (2.0 * Math.PI)), 1.0F);
        float past = (float) Math.hypot(outX, outY) - line(slots[hole], turn);
        int cell = Math.min(CUTS - 1, (int) (turn * CUTS));
        if (Math.abs(past) > 0.09F) { // (it's nowhere near)
            last = -1;
            return false;
        }
        sawing = true;
        started = true;
        rough += forcing ? 1.0F : 0.0F;
        // Every place there is from where it was to where it is.
        int from = last < 0 ? cell : last;
        int step = Mth.positiveModulo(cell - from + CUTS / 2, CUTS) - CUTS / 2;
        for (int i = 0; i <= Math.abs(step); i++) {
            int k = Mth.positiveModulo(from + (step < 0 ? -i : i), CUTS);
            if (!cut[hole][k] || Math.abs(past) > Math.abs(off[hole][k])) { // (it's as far off as it's ever been)
                off[hole][k] = past;
            }
            cut[hole][k] = true;
        }
        last = cell;
        return isSawn();
    }

    private boolean isSawn() {
        for (boolean each : cut[hole]) {
            if (!each) {
                return false;
            }
        }
        return true;
    }

    // ---- glue ----

    private boolean glue(boolean press, float x, float y) {
        squeezing = press;
        if (press) {
            float nearest = Float.MAX_VALUE;
            for (int i = 0; i < BEADS; i++) {
                nearest = Math.min(nearest, apart(seam((i + 0.5F) / BEADS), x, y));
            }
            if (nearest > ON_SEAM) {
                dripped += 1.0F;
            } else {
                // As much comes out as it's squeezed for, over however far that was.
                float moved = downBefore ? (float) Math.hypot(x - handX, y - handY) : 0.0F;
                int spread = Math.max(1, Math.round(moved / 0.012F));
                for (int k = 0; k < spread; k++) {
                    float t = (k + 1.0F) / spread;
                    float px = downBefore ? Mth.lerp(t, handX, x) : x;
                    float py = downBefore ? Mth.lerp(t, handY, y) : y;
                    int on = 0;
                    float least = Float.MAX_VALUE;
                    for (int i = 0; i < BEADS; i++) {
                        float far = apart(seam((i + 0.5F) / BEADS), px, py);
                        if (far < least) {
                            least = far;
                            on = i;
                        }
                    }
                    bead[on] += 0.4F / spread;
                }
            }
        }
        for (float each : bead) {
            if (each < THIN) {
                return false;
            }
        }
        return true;
    }

    private static float apart(float[] at, float x, float y) {
        return (float) Math.hypot(at[0] - x, at[1] - y);
    }

    // ---- screws ----

    private boolean screw(boolean press, float x, float y) {
        if (driving >= 0) {
            if (press && down[driving] < STRIPS) {
                down[driving] += bites * (0.55F + 0.75F * down[driving]);
                return false;
            }
            driving = -1;
        } else if (press && !downBefore) {
            for (int i = 0; i < holes.length; i++) {
                float far = apart(holes[i], x, y);
                if (far < REACH && down[i] < PROUD) { // (one that's not all the way in can be gone back to)
                    beside[i] = down[i] == 0.0F ? far : beside[i];
                    driving = i;
                    break;
                }
            }
        }
        for (float each : down) {
            if (each < PROUD) {
                return false;
            }
        }
        return driving < 0;
    }

    // ---- the note ----

    private boolean tune(boolean press, float y) {
        trimming = press ? 0.0005F + 0.0075F * y * y : 0.0F; // (the further up, the harder)
        port = Math.max(0.3F, port - trimming);
        quiet = press ? 0 : quiet + 1;
        return false; // (they're the one to say when it's right)
    }

    /** What it'd sing at, against what it should: 1's right, and less is too low. */
    public float note() {
        return (float) (BoxTuning.sings(volume(), Math.max(1, design.ports()), design.mouth(), design.portLong() * port)
                / BoxTuning.sings(volume(), Math.max(1, design.ports()), design.mouth(), design.portLong()));
    }

    private double volume() {
        return design.kind() == BoxTuning.BANDPASS ? design.front() : design.air();
    }

    /** What it's to sing at, in hertz. */
    public float wanted() {
        return design.tuning().tuned;
    }

    /** How long it's been since it was last cut, in steps: it takes a moment for the needle to come up. */
    public int quiet() {
        return quiet;
    }

    // ---- leaks ----

    private boolean leak(boolean press, float x, float y) {
        if (press && !downBefore) {
            boolean any = false;
            for (int i = 0; i < leaks.length; i++) {
                if (!stopped[i] && apart(leaks[i], x, y) < STOPS) {
                    stopped[i] = true;
                    any = true;
                }
            }
            wasted += any ? 0 : 1;
        }
        for (boolean each : stopped) {
            if (!each) {
                return false;
            }
        }
        return true;
    }

    /** How hard the air blows on something held at a place, 0 to 1. */
    public float blows(float x, float y) {
        float out = 0.0F;
        for (int i = 0; i < leaks.length; i++) {
            if (!stopped[i]) {
                out = Math.max(out, 1.0F - apart(leaks[i], x, y) / FEELS);
            }
        }
        return out * out;
    }

    // ---- how it's going ----

    public Stage stage() {
        return stages.get(at);
    }

    /** What there is to do to this one, in order. */
    public List<Stage> stages() {
        return stages.subList(0, stages.size() - 1);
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

    /** Whether any of it's been cut by now, and there's no getting it back. */
    public boolean isUsed() {
        return started;
    }

    public int steps() {
        return steps;
    }

    /** Which hole it's at, and how many there are; and whether that's a slot. */
    public int hole() {
        return hole;
    }

    public int holes() {
        return slots.length;
    }

    public boolean isSlot() {
        return slots[hole];
    }

    public float bladeX() {
        return bladeX;
    }

    public float bladeY() {
        return bladeY;
    }

    public boolean isSawing() {
        return sawing;
    }

    public boolean isForcing() {
        return forcing;
    }

    public boolean isCut(int cell) {
        return cut[hole][cell];
    }

    /** How far outside the line it's been cut there. */
    public float off(int cell) {
        return off[hole][cell];
    }

    /** How much of the hole's been cut, 0 to 1. */
    public float sawn() {
        int some = 0;
        for (boolean each : cut[hole]) {
            some += each ? 1 : 0;
        }
        return (float) some / CUTS;
    }

    public boolean isSqueezing() {
        return squeezing;
    }

    public float bead(int which) {
        return bead[which];
    }

    public int screws() {
        return holes.length;
    }

    public float[] screwAt(int which) {
        return holes[which];
    }

    public float down(int screw) {
        return down[screw];
    }

    /** The screw that's being driven, or -1. */
    public int driving() {
        return driving;
    }

    public float trimming() {
        return trimming;
    }

    /** How long the port still is, against how long it's to be. */
    public float port() {
        return port;
    }

    public int leaks() {
        return leaks.length;
    }

    public float[] leakAt(int which) {
        return leaks[which];
    }

    public boolean isStopped(int leak) {
        return stopped[leak];
    }

    private static final String[] FAULTS = {"ragged", "forced", "gaps", "messy", "crooked", "proud", "stripped", "flat", "sharp", "leaky", "smeared", "unfinished"};

    /** What's taken off for each of {@link #FAULTS}. */
    private float[] faults() {
        float[] out = new float[FAULTS.length];
        for (int i = 0; i < stages.size() - 1; i++) {
            Stage stage = stages.get(i);
            float counts = stage.counts;
            if (i > at) {
                out[11] += counts;
                continue;
            }
            switch (stage) {
                case SAW -> {
                    float each = counts / slots.length / CUTS;
                    for (int h = 0; h < slots.length; h++) {
                        for (int k = 0; k < CUTS; k++) {
                            if (cut[h][k]) {
                                out[0] += each * Mth.clamp((Math.abs(off[h][k]) - NEAR) * 26.0F, 0.0F, 1.0F);
                            } else {
                                out[11] += each;
                            }
                        }
                    }
                    out[1] = Math.min(counts * 0.5F, rough * 0.12F);
                }
                case GLUE -> {
                    float each = counts / BEADS;
                    for (float some : bead) {
                        out[2] += each * Mth.clamp(1.0F - some / THIN, 0.0F, 1.0F);
                        out[3] += each * Mth.clamp((some - THICK) * 0.7F, 0.0F, 1.0F);
                    }
                    out[3] = Math.min(counts * 0.8F, out[3] + dripped * 0.22F);
                }
                case SCREWS -> {
                    float each = counts / holes.length;
                    for (int k = 0; k < holes.length; k++) {
                        if (down[k] == 0.0F) {
                            out[11] += each;
                            continue;
                        }
                        out[4] += each * 0.6F * Mth.clamp((beside[k] - BESIDE) * 16.0F, 0.0F, 1.0F);
                        out[5] += each * Mth.clamp((PROUD - down[k]) * 2.4F, 0.0F, 1.0F);
                        out[6] += each * Mth.clamp((down[k] - SUNK) * 4.2F, 0.0F, 1.0F);
                    }
                }
                case TUNE -> {
                    float by = note() - 1.0F;
                    out[by < 0.0F ? 7 : 8] = counts * Mth.clamp((Math.abs(by) - TRUE) * 9.0F, 0.0F, 1.0F);
                }
                case LEAKS -> {
                    for (boolean each : stopped) {
                        out[9] += each ? 0.0F : counts / stopped.length;
                    }
                    out[10] = Math.min(counts * 0.5F, wasted * 1.6F);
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
     * What somebody with good hands would do next, as a step. (For game tests, and for pictures of it being done.)
     *
     * @param shaky how far off it they are, 0 for not at all
     */
    public int steady(float shaky) {
        float shakeX = shaky * (ShapeMaker.hash(steps / 6, 3, 11) - 0.5F) * 2.0F;
        float shakeY = shaky * (ShapeMaker.hash(steps / 6, 4, 11) - 0.5F) * 2.0F;
        boolean ready = pause == 0;
        switch (stage()) {
            case SAW -> {
                // Round it, a little way ahead of the blade.
                float turn = Mth.positiveModulo((float) (Math.atan2(bladeY - 0.5F, bladeX - MIDDLE) / (2.0 * Math.PI)), 1.0F);
                boolean set = ready && sawing || !ready || Math.abs(Math.hypot(bladeX - MIDDLE, bladeY - 0.5) - line(isSlot(), turn)) < 0.01;
                float next = !ready || !set ? 0.0F : turn;
                float r = line(isSlot(), next);
                float x = r * Mth.cos(next * 2.0F * Mth.PI);
                float y = r * Mth.sin(next * 2.0F * Mth.PI);
                for (int i = 0; i < 40 && ready && set && Math.hypot(MIDDLE + x - bladeX, 0.5F + y - bladeY) < 0.03F; i++) {
                    next += 0.002F;
                    r = line(isSlot(), next);
                    x = r * Mth.cos(next * 2.0F * Mth.PI);
                    y = r * Mth.sin(next * 2.0F * Mth.PI);
                }
                return hand(ready && set, false, MIDDLE + x + shakeX, 0.5F + y + shakeY);
            }
            case GLUE -> {
                int thin = 0;
                while (thin < BEADS - 1 && bead[thin] >= 0.9F) {
                    thin++;
                }
                float[] to = seam((thin + 0.5F) / BEADS);
                return hand(ready && apart(to, handX, handY) < 0.1F, false, to[0] + shakeX * 0.6F, to[1] + shakeY * 0.6F);
            }
            case SCREWS -> {
                int next = driving;
                for (int i = 0; i < holes.length && next < 0; i++) {
                    next = down[i] < PROUD ? i : -1;
                }
                next = Math.max(0, next);
                boolean press = ready && (driving >= 0 ? down[next] < 0.955F + shakeY : !downBefore && apart(holes[next], handX, handY) < 0.02F + shaky);
                return hand(press, false, holes[next][0] + shakeX * 0.4F, holes[next][1] + shakeY * 0.4F);
            }
            case TUNE -> {
                float low = 1.0F - note() + shakeX;
                return hand(ready && low > 0.002F, ready && low <= 0.002F && here > 4, MIDDLE, low > 0.05F ? 1.0F : 0.2F);
            }
            case LEAKS -> {
                int next = 0;
                while (next < leaks.length - 1 && stopped[next]) {
                    next++;
                }
                return hand(ready && !downBefore && apart(leaks[next], handX, handY) < 0.03F + shaky, false, leaks[next][0] + shakeX * 0.5F, leaks[next][1] + shakeY * 0.5F);
            }
            default -> {
                return 0;
            }
        }
    }

    @Override
    public String toString() {
        return stage() + " " + score() + " " + verdict() + " " + Arrays.toString(faults());
    }
}
