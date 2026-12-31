package com.reiko.cars.grips;

import com.reiko.cars.glass.ShapeMaker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.Mth;

/**
 * Making a steering wheel or a knob out of what it's drawn up as, twenty steps to a second. First it's carved: whoever's at it takes the tool along the line and brings it
 * in a bit at a time, and what's gone too deep is gone. What's to be left bare is rubbed up with oil, evenly; what isn't is wrapped, going round and round at a steady
 * pull; and that's sewn up, a hole at a time, each stitch pulled just tight enough.
 * What they do is sent on, two bytes for every step, and the server does the same over again, so both have it come out the same.
 */
public final class GripWork {
    /** More steps than anybody needs: two minutes. */
    public static final int LONGEST = 2400;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a hand's place is out of, each way; and what's added to the first of a step's two bytes with the button down, and to the second to be done with this and go on. */
    public static final int FAR = 127;
    private static final int FLAG = 128;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 14;

    /** How many places the line's looked at in; how near to it nobody would notice; and how long there is to get there, in steps. */
    public static final int CELLS = 40;
    public static final float NEAR = 0.05F;
    private static final float DONE = 0.075F;
    private static final int LONGEST_CARVE = 900;
    /** The deepest and the shallowest the tool goes: 0's the line, and 1 what the blank starts out at. */
    public static final float DEEPEST = -0.35F;
    public static final float SHALLOWEST = 1.15F;
    /** How much of the way along it the tool can go in a step before it tears. */
    private static final float RUSHED = 0.12F;
    /** What's oiled is looked at in as many places as this: each wants this much on it, and not much more than that. */
    public static final int RUBS = 26;
    public static final float ENOUGH = 0.8F;
    public static final float PLENTY = 1.45F;
    private static final int LONGEST_RUB = 500;
    /** How hard to pull what it's wrapped in: between these. Any harder than the last and it creases. */
    public static final float SLACK = 0.42F;
    public static final float TAUT = 0.78F;
    public static final float CREASES = 1.1F;
    /** How many turns to a step is pulling as hard as {@code 1}. */
    private static final float HARD = 0.1F;
    private static final int LONGEST_WRAP = 700;
    /** How tight a stitch should be: between these; and where the thread goes. */
    public static final float LOOSE = 0.6F;
    public static final float TIGHT = 0.95F;
    public static final float SNAPS = 1.3F;
    /** How much wider than it's high what's being sewn is; and how far off a hole, of how high that is, nobody would notice. */
    public static final float ASPECT = 2.6F;
    public static final float BESIDE = 0.05F;

    /** What's being done. */
    public enum Stage {
        CARVE(40.0F), OIL(15.0F), WRAP(25.0F), SEW(20.0F), OVER(0.0F);

        final float counts;

        Stage(float counts) {
            this.counts = counts;
        }
    }

    private final GripDesign design;
    private final Stuff.Sort sort;
    private final List<Stage> stages = new ArrayList<>();
    private int at;
    private int steps;
    private int here;
    private int pause;
    private boolean downBefore;

    // The blank: how far there is to go to the line, all along it.
    private final float[] left = new float[CELLS];
    private float rough;
    private float toolAt = 0.5F;
    private float toolDeep = SHALLOWEST;
    private boolean cutting;
    private boolean chipping;
    private int chips;
    private boolean cut;

    // The oil: how much there is on it, where it's to have any.
    private final float[] oil = new float[RUBS];
    private final boolean[] bare = new boolean[RUBS];
    private float rubbed = Float.NaN;

    // What it's wrapped in.
    private final int turns;
    private float turned;
    private float angle = Float.NaN;
    private float pull;
    private int creases;
    private int smoothing;
    private float slack;
    private float hard;
    private int winding;

    // The stitches: how far beside its hole each went in, and how tight it was pulled.
    private final float[] beside;
    private final float[] tight;
    private int sewn;
    private boolean pulling;
    private float thread;
    private int snapped;

    public GripWork(GripDesign design) {
        this.design = design;
        this.sort = design.stuff().sort;
        int seed = design.code().hashCode();
        for (int i = 0; i < CELLS; i++) {
            left[i] = 1.0F + 0.12F * (ShapeMaker.hash(i, 1, seed) - 0.5F);
        }
        for (int i = 0; i < RUBS; i++) {
            float along = (i + 0.5F) / RUBS;
            bare[i] = design.zone(zoneAt(along)) == Choice.BARE;
        }
        stages.add(Stage.CARVE);
        if (design.bare() > 0.01F) {
            stages.add(Stage.OIL);
        }
        if (design.wrapped() > 0.01F) {
            stages.add(Stage.WRAP);
        }
        if (design.sewn() > 0.01F) {
            stages.add(Stage.SEW);
        }
        stages.add(Stage.OVER);
        turns = design.wrapped() > 0.01F ? 5 + Math.round(6.0F * design.wrapped()) : 0;
        int stitches = design.sewn() > 0.01F ? 7 + Math.round(5.0F * design.sewn()) : 0;
        beside = new float[stitches];
        tight = new float[stitches];
    }

    /** One that's been done as {@code trace} says. */
    public static GripWork of(GripDesign design, byte[] trace) {
        GripWork out = new GripWork(design);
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

    /** Which of its parts is {@code along} the way: on a wheel, that's from the top of the rim down either side; on a knob, from its foot up. */
    public int zoneAt(float along) {
        return design.isWheel() ? GripForm.zone(degrees(design, along)) : GripForm.knobZone(along);
    }

    /** How far round a wheel that is: from where its rim starts at the top to where it stops. */
    public static float degrees(GripDesign design, float along) {
        return Mth.lerp(along, GripForm.openTop(design), 180.0F - GripForm.openBottom(design));
    }

    /** Goes on a twentieth of a second, with whoever's at it doing that: see {@link #across} and {@link #up}. */
    public void step(int across, int up) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean down = (across & FLAG) != 0;
        float x = (across & FAR) / (float) FAR;
        float y = (up & FAR) / (float) FAR;
        boolean enough = (up & FLAG) != 0;
        if (pause > 0) {
            pause--;
            toolAt = x;
            toolDeep = Mth.lerp(y, DEEPEST, SHALLOWEST);
            angle = Float.NaN;
            rubbed = Float.NaN;
            downBefore = down;
            return;
        }
        here++;
        boolean done = switch (stage()) {
            case CARVE -> carve(down, x, y) || here >= LONGEST_CARVE;
            case OIL -> oil(down, x) || here >= LONGEST_RUB;
            case WRAP -> wrap(x, y) || here >= LONGEST_WRAP;
            case SEW -> sew(down, x, y);
            case OVER -> false;
        };
        downBefore = down;
        if (done || enough && stage() != Stage.SEW && cut) {
            at++;
            here = 0;
            pause = PAUSE;
            pull = 0.0F;
            cutting = chipping = false;
        }
    }

    // ---- carving ----

    private boolean carve(boolean down, float x, float y) {
        float rushed = downBefore && down ? Math.max(0.0F, Math.abs(x - toolAt) - RUSHED) : 0.0F;
        toolAt = x;
        toolDeep = Mth.lerp(y, DEEPEST, SHALLOWEST);
        cutting = chipping = false;
        if (!down) {
            return isCarved();
        }
        float on = x * CELLS - 0.5F;
        for (int i = Math.max(0, (int) on - 1); i <= Math.min(CELLS - 1, (int) on + 2); i++) {
            float share = 1.0F - Math.abs(i - on) / 1.9F;
            float deep = left[i] - toolDeep;
            if (share <= 0.0F || deep <= 0.0F) {
                continue;
            }
            cutting = true;
            cut = true;
            left[i] -= Math.min(deep, sort.cuts * share * (0.75F + deep));
            // Too much at once, and it goes where the grain does instead.
            if (deep > sort.bites && share > 0.5F) {
                chipping = true;
                rough += (deep - sort.bites) * share * 0.022F;
                left[i] -= 0.012F * share * ShapeMaker.hash(steps, i, 7);
            }
        }
        if (cutting && rushed > 0.0F) { // (nor does it like being torn along)
            chipping = true;
            rough += rushed * 0.12F;
        }
        chips += chipping ? 1 : 0;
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

    // ---- oil ----

    private boolean oil(boolean down, float x) {
        float moved = Float.isNaN(rubbed) ? 0.0F : Math.abs(x - rubbed);
        rubbed = x;
        toolAt = x;
        cutting = down;
        if (down) {
            // (Left in one place, it soaks in there and nowhere else.)
            float much = moved < 0.006F ? 0.11F : 0.085F;
            float on = x * RUBS - 0.5F;
            float reach = 1.6F + Math.min(3.0F, moved * RUBS * 0.5F);
            for (int i = 0; i < RUBS; i++) {
                float share = 1.0F - Math.abs(i - on) / reach;
                if (bare[i] && share > 0.0F) {
                    oil[i] += much * Math.min(1.0F, share * 1.6F);
                }
            }
        }
        for (int i = 0; i < RUBS; i++) {
            if (bare[i] && oil[i] < ENOUGH) {
                return false;
            }
        }
        return true;
    }

    // ---- wrapping ----

    private boolean wrap(float x, float y) {
        float dx = (x - 0.5F) * ASPECT;
        float dy = 0.5F - y;
        float by = 0.0F;
        if (dx * dx + dy * dy > 0.012F) {
            float now = (float) (Math.atan2(dx, -dy) / (2.0 * Math.PI)); // (clockwise, in turns)
            if (!Float.isNaN(angle)) {
                by = now - angle;
                by -= Math.round(by);
            }
            angle = now;
        }
        by = Mth.clamp(by, 0.0F, 0.3F); // (there's no going back)
        turned += by;
        pull = Mth.lerp(0.24F, pull, by / HARD);
        if (turned > 0.3F) {
            winding++;
            slack += Math.max(0.0F, SLACK - pull);
            hard += Math.max(0.0F, pull - TAUT);
            smoothing = Math.max(0, smoothing - 1);
            if (pull > CREASES && smoothing == 0) {
                creases++;
                smoothing = 16;
            }
        }
        return turned >= turns;
    }

    // ---- sewing ----

    /** Where hole {@code which} is, across and up, 0 to 1. */
    public float[] hole(int which) {
        float x = 0.07F + 0.86F * (which + 0.5F) / beside.length;
        float off = design.stitch() == Choice.LACE ? 0.24F : design.stitch() == Choice.STRAIGHT || design.stitch() == Choice.WHIP ? 0.12F : 0.18F;
        return new float[] {x, 0.52F + (which % 2 == 0 ? off : -off)};
    }

    private boolean sew(boolean down, float x, float y) {
        if (sewn >= beside.length) {
            return true;
        }
        if (!pulling) {
            if (down && !downBefore) {
                float[] hole = hole(sewn);
                beside[sewn] = (float) Math.hypot((x - hole[0]) * ASPECT, y - hole[1]);
                pulling = true;
                thread = 0.0F;
            }
            return false;
        }
        if (down) {
            thread += 0.036F + 0.018F * thread;
            if (thread < SNAPS) {
                return false;
            }
            snapped++;
        }
        tight[sewn] = thread;
        pulling = false;
        sewn++;
        return sewn >= beside.length;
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
        return cut;
    }

    public int steps() {
        return steps;
    }

    /** How far there is to go to the line at place {@code cell}: less than none, if it's gone too deep. */
    public float left(int cell) {
        return left[cell];
    }

    /** Where the tool is, along it and how deep; whether it's cutting anything; and whether that's coming off in lumps. */
    public float toolAt() {
        return toolAt;
    }

    public float toolDeep() {
        return toolDeep;
    }

    public boolean isCutting() {
        return cutting;
    }

    public boolean isChipping() {
        return chipping;
    }

    /** How much of what was to come off has, 0 to 1. */
    public float carved() {
        float sum = 0.0F;
        for (float each : left) {
            sum += Mth.clamp(1.0F - (each - NEAR), 0.0F, 1.0F);
        }
        return sum / CELLS;
    }

    public boolean isBare(int rub) {
        return bare[rub];
    }

    public float oil(int rub) {
        return oil[rub];
    }

    public float oiled() {
        int all = 0;
        float some = 0.0F;
        for (int i = 0; i < RUBS; i++) {
            all += bare[i] ? 1 : 0;
            some += bare[i] ? Math.min(1.0F, oil[i] / ENOUGH) : 0.0F;
        }
        return all == 0 ? 1.0F : some / all;
    }

    /** How many turns there are to go round it, how many it's been, how hard it's being pulled, and how often it's creased. */
    public int turns() {
        return turns;
    }

    public float turned() {
        return Math.min(turned, turns);
    }

    public float pull() {
        return pull;
    }

    public int creases() {
        return creases;
    }

    public int stitches() {
        return beside.length;
    }

    public int sewn() {
        return sewn;
    }

    public boolean isPulling() {
        return pulling;
    }

    public float thread() {
        return thread;
    }

    public float beside(int stitch) {
        return beside[stitch];
    }

    public float tight(int stitch) {
        return tight[stitch];
    }

    public int snapped() {
        return snapped;
    }

    private static final String[] FAULTS = {"proud", "gouged", "chipped", "dull", "streaky", "slack", "creased", "crooked", "loose", "tight", "unfinished"};

    /** What's taken off for each of {@link #FAULTS}. */
    private float[] faults() {
        float all = 0.0F;
        for (Stage stage : stages()) {
            all += stage.counts;
        }
        float[] out = new float[FAULTS.length];
        for (int i = 0; i < stages.size() - 1; i++) {
            Stage stage = stages.get(i);
            float counts = stage.counts / all * 100.0F;
            if (i > at) {
                out[10] += counts;
                continue;
            }
            switch (stage) {
                case CARVE -> {
                    float over = 0.0F;
                    float under = 0.0F;
                    for (float each : left) {
                        over += Math.max(0.0F, each - DONE);
                        under += Math.max(0.0F, -each - NEAR);
                    }
                    out[0] = Math.min(counts, over / CELLS * 3.0F * counts);
                    out[1] = Math.min(counts, under / CELLS * 9.0F * counts);
                    out[2] = Math.min(counts * 0.6F, rough * counts * 0.35F);
                }
                case OIL -> {
                    float more = 0.0F;
                    int places = 0;
                    for (int k = 0; k < RUBS; k++) {
                        places += bare[k] ? 1 : 0;
                        more += bare[k] ? Math.max(0.0F, oil[k] - PLENTY) : 0.0F;
                    }
                    out[3] = (1.0F - oiled()) * counts;
                    out[4] = Math.min(counts, more / Math.max(1, places) * 1.6F * counts);
                }
                case WRAP -> {
                    float time = Math.max(1, winding);
                    float share = Math.min(1.0F, turned / turns);
                    out[5] = Math.min(counts, slack / time * 3.4F * counts);
                    out[6] = Math.min(counts, hard / time * 3.0F * counts + creases * counts * 0.09F);
                    out[10] += (1.0F - share) * counts;
                }
                case SEW -> {
                    float each = counts / beside.length;
                    for (int k = 0; k < sewn; k++) {
                        out[7] += each * Mth.clamp((beside[k] - BESIDE) * 6.0F, 0.0F, 1.0F);
                        out[8] += each * Mth.clamp((LOOSE - tight[k]) * 2.2F, 0.0F, 1.0F);
                        out[9] += each * Mth.clamp((tight[k] - TIGHT) * 2.6F, 0.0F, 1.0F);
                    }
                    out[10] += each * (beside.length - sewn);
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
        switch (stage()) {
            case CARVE -> {
                // Along it and back, never much under what's there, nor under the line.
                int pass = 34;
                float t = here % (2 * pass) / (float) pass;
                float along = t < 1.0F ? t : 2.0F - t;
                float least = SHALLOWEST;
                for (int i = Math.max(0, (int) (along * CELLS) - 2); i <= Math.min(CELLS - 1, (int) (along * CELLS) + 2); i++) {
                    least = Math.min(least, left[i]);
                }
                float deep = Math.max(0.0F, least - sort.bites * 0.5F) + shake;
                return new int[] {across(!isCarved() && pause == 0, along), up(false, (deep - DEEPEST) / (SHALLOWEST - DEEPEST))};
            }
            case OIL -> {
                // Wherever there's least of it.
                int least = 0;
                for (int i = 0; i < RUBS; i++) {
                    least = bare[i] && (!bare[least] || oil[i] < oil[least]) ? i : least;
                }
                return new int[] {across(pause == 0, (least + 0.5F) / RUBS + shake), up(false, 0.5F)};
            }
            case WRAP -> {
                double turn = 2.0 * Math.PI * (Float.isNaN(angle) ? 0.0F : angle + 0.06F * (1.0F + shake * 4.0F));
                return new int[] {across(false, (float) (0.5 + Math.sin(turn) * 0.34 / ASPECT)), up(false, (float) (0.5 + Math.cos(turn) * 0.34))};
            }
            case SEW -> {
                float[] hole = hole(Math.min(sewn, beside.length - 1));
                boolean press = pause == 0 && (pulling ? thread < 0.76F : !downBefore);
                return new int[] {across(press, hole[0] + shake * 0.3F), up(false, hole[1] + shake * 0.5F)};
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
