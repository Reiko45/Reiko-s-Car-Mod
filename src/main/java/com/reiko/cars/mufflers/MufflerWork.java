package com.reiko.cars.mufflers;

import com.reiko.cars.mufflers.MufflerDesign.Room;
import com.reiko.cars.sound.Muffling.Kind;
import net.minecraft.util.Mth;

/**
 * Making a muffler out of what it's drawn up as, twenty steps to a second. First its pipe goes along under a punch, which has to come down just as each mark goes by.
 * Then the walls are knocked in as far as their marks, and packing's rammed into the rooms that take any: the longer the mallet's been wound up for, the further it all
 * goes, and what's gone too far doesn't come back. Last the end's rolled on: the roller goes round by itself, leaning in for as long as it's held to and easing off when
 * it isn't, and whoever's at it keeps it pushing just hard enough.
 * What they do is sent on, a byte for every step, and the server does the same over again, so both have it come out the same.
 */
public final class MufflerWork {
    /** More steps than anybody needs: a minute and a half. */
    public static final int LONGEST = 1800;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is, if the button's down. */
    public static final int DOWN = 1;

    /** How far off a mark, in steps, nobody would notice; how far off the punch still finds it; and how long there is before the first. */
    private static final float ON_TIME = 1.0F;
    public static final float FINDS = 6.0F;
    private static final int LEAD = 26;
    /** How long the mallet takes to wind up all the way; and how far off its mark something can be left. */
    public static final int WINDS = 22;
    public static final float NEAR = 0.035F;
    /** How many blows nobody would think twice about. */
    private static final int FAIR = 4;
    /** The most there is to knock in. */
    private static final int MOST_KNOCKS = 4;
    /** How many steps the roller takes to go all the way round. */
    public static final int SEAM = 170;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 14;
    private static final int SETTLES = 7;

    /** What's being done. */
    public enum Stage {
        PUNCH, KNOCK, ROLL, OVER
    }

    private final MufflerDesign design;
    private final int seed;
    private int steps;
    private Stage stage = Stage.PUNCH;
    private int pause;
    private boolean was;

    // The punch: when each mark goes under it, how far off each hole came out (or not at all), and how far the pipe's gone.
    private final float[] marks;
    private final float[] missed;
    private int hole;
    private int gone;
    private float late;
    private int unpunched;
    private int strays;
    private int struck = 99;

    // The mallet: how far in what's being knocked in is, and how long it's been wound up for.
    private final boolean[] packs;
    private final float[] depths;
    private final float[] ends;
    private int knock;
    private float in;
    private int wound;
    private int blows;
    private float over;
    private float extra;
    private float lastBlow;

    // The roller.
    private int run;
    private float push = 0.5F;
    private float speed;
    private float hard;
    private float soft;
    private final float[] pushes = new float[SEAM];

    public MufflerWork(MufflerDesign design) {
        this.design = design;
        this.seed = design.code().hashCode() * 31 + 7;
        this.marks = marks();
        this.missed = new float[marks.length];
        int knocks = Math.min(MOST_KNOCKS, Math.max(2, design.rooms().size()));
        this.packs = new boolean[knocks];
        this.depths = new float[knocks];
        this.ends = new float[knocks];
        for (int i = 0; i < knocks; i++) {
            Room room = design.rooms().get(i % design.rooms().size());
            packs[i] = room.kind() == Kind.PACKED;
            // (Packing goes in as far as it's to be tight; a wall as far as it's drawn.)
            depths[i] = packs[i] ? 0.56F + 0.045F * room.tune() : 0.6F + 0.3F * bits(4 + 5 * i);
        }
    }

    /** One that's been done as {@code trace} says. */
    public static MufflerWork of(MufflerDesign design, byte[] trace) {
        MufflerWork out = new MufflerWork(design);
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    /** Some of what makes one of these unlike another, 0 to 1. */
    private float bits(int from) {
        return (seed >>> from % 27 & 31) / 31.0F;
    }

    /** When each hole's mark goes by: closer together for as long as it takes to get the hang of it, and never quite even. */
    private float[] marks() {
        int holes = 9 + Math.min(4, design.count(Kind.PACKED) * 2 + design.count(Kind.RESONATOR));
        float[] out = new float[holes];
        float at = LEAD;
        for (int i = 0; i < holes; i++) {
            out[i] = Math.round(at);
            at += 19.0F - 5.0F * i / holes + 7.0F * (bits(3 * i) - 0.4F);
        }
        return out;
    }

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}. */
    public void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean down = (input & DOWN) != 0;
        boolean pressed = down && !was;
        boolean let = !down && was;
        was = down;
        struck++;
        if (pause > 0) {
            pause--;
            return;
        }
        switch (stage) {
            case PUNCH -> punch(pressed);
            case KNOCK -> knock(down, let);
            case ROLL -> roll(down);
            case OVER -> {
            }
        }
    }

    private void next(Stage stage) {
        this.stage = stage;
        pause = PAUSE;
    }

    // ---- the punch ----

    private void punch(boolean pressed) {
        gone++;
        while (hole < marks.length && gone > marks[hole] + FINDS) { // it's gone by
            missed[hole++] = Float.NaN;
            unpunched++;
        }
        if (pressed) {
            struck = 0;
            float off = hole < marks.length ? gone - marks[hole] : FINDS + 1.0F;
            if (Math.abs(off) <= FINDS) {
                missed[hole++] = off;
                late += Math.max(0.0F, Math.abs(off) - ON_TIME);
            } else {
                strays++;
            }
        }
        if (hole >= marks.length) {
            next(Stage.KNOCK);
        }
    }

    // ---- the mallet ----

    private void knock(boolean down, boolean let) {
        if (down) {
            wound++;
            return;
        }
        if (!let || wound == 0) {
            wound = 0;
            return;
        }
        float hit = power();
        wound = 0;
        blows++;
        struck = 0;
        // (A wall slides as well at the end as it did to begin with; packing pushes back.)
        lastBlow = 0.02F + 0.44F * (float) Math.pow(hit, 1.5) * (packs[knock] ? 1.0F - 0.55F * in : 1.0F);
        in = Math.min(1.0F, in + lastBlow);
        pause = SETTLES;
        if (in >= depths[knock] - NEAR) {
            over += Math.max(0.0F, in - depths[knock] - NEAR);
            extra += Math.max(0, blows - FAIR);
            ends[knock] = in;
            knock++;
            in = 0.0F;
            blows = 0;
            pause = PAUSE;
            if (knock >= depths.length) {
                next(Stage.ROLL);
            }
        }
    }

    /** How far back the mallet is, 0 to 1: held too long, and it sinks again. */
    public float power() {
        int at = wound % (2 * WINDS);
        return (at <= WINDS ? at : 2 * WINDS - at) / (float) WINDS;
    }

    // ---- the roller ----

    /** How hard it should push {@code at} of the way round, 0 to 1. */
    public float wants(float at) {
        float easing = Mth.clamp(at * 6.0F, 0.0F, 1.0F);
        // (Round a corner it has to be let up, and leant on again.)
        float corners = design.shell() == MufflerDesign.Shell.ROUND ? 0.07F * Mth.sin(at * 11.0F + 6.0F * bits(2)) : design.shell() == MufflerDesign.Shell.OVAL
                ? 0.15F * Mth.sin(at * Mth.TWO_PI * 2.0F + 1.0F) : 0.17F * Mth.sin(at * Mth.TWO_PI * 2.0F + 2.0F) + 0.05F * Mth.sin(at * Mth.TWO_PI * 4.0F);
        return 0.52F + easing * (corners + 0.08F * Mth.sin(at * 7.0F + 6.0F * bits(9)));
    }

    /** How far off that it can be. */
    public float easy() {
        return design.metal().easy;
    }

    private void roll(boolean down) {
        speed += down ? 0.0052F : -0.0052F;
        speed *= 0.93F;
        push += speed;
        if (push < 0.0F || push > 1.0F) {
            push = Mth.clamp(push, 0.0F, 1.0F);
            speed = 0.0F;
        }
        float off = push - wants((float) run / SEAM);
        pushes[run] = push;
        if (run > 12) { // (nobody's got hold of it yet when it starts)
            hard += Math.max(0.0F, off - easy());
            soft += Math.max(0.0F, -off - easy());
        }
        if (++run >= SEAM) {
            stage = Stage.OVER;
        }
    }

    // ---- how it's going ----

    public Stage stage() {
        return stage;
    }

    public boolean isPaused() {
        return pause > 0;
    }

    public boolean isOver() {
        return stage == Stage.OVER || steps >= LONGEST;
    }

    /** Whether what it's made of has been cut by now, and there's no getting it back. */
    public boolean isUsed() {
        return stage != Stage.PUNCH || strays > 0 || hole > unpunched;
    }

    public int steps() {
        return steps;
    }

    /** How long ago the punch or the mallet came down, in steps. */
    public int struck() {
        return struck;
    }

    /** How far the pipe's gone, and when each mark's under the punch, both in steps; how many of them have been by; and how far off each was, or NaN for one that was let go by. */
    public float gone() {
        return gone;
    }

    public int holes() {
        return marks.length;
    }

    public float mark(int hole) {
        return marks[hole];
    }

    public int hole() {
        return hole;
    }

    public float missed(int hole) {
        return missed[hole];
    }

    public int strays() {
        return strays;
    }

    /** How many things there are to knock in, which one it's up to, whether that's packing, how far in it's to go, how far it is, and where the ones before ended up. */
    public int knocks() {
        return depths.length;
    }

    public int knock() {
        return knock;
    }

    public boolean packs(int knock) {
        return packs[Math.min(knock, packs.length - 1)];
    }

    public float depth(int knock) {
        return depths[Math.min(knock, depths.length - 1)];
    }

    public float in() {
        return in;
    }

    public float end(int knock) {
        return ends[knock];
    }

    public int blows() {
        return blows;
    }

    /** How far the last blow drove it. */
    public float lastBlow() {
        return lastBlow;
    }

    /** How far round the roller's been, in steps; how hard it's pushing; and how hard it was at step {@code step}. */
    public int run() {
        return run;
    }

    public float push() {
        return push;
    }

    public float push(int step) {
        return pushes[step];
    }

    /** What's taken off for each thing: holes off their marks, not there at all, and where there shouldn't be any; knocked in too far, and in too many goes; rolled too hard, or not hard enough; and for not getting done. */
    private float[] faults() {
        float punching = 34.0F;
        float knocking = 33.0F;
        float rolling = 33.0F;
        float hole = punching / marks.length;
        float round = Math.max(1, run);
        float left = (float) (marks.length - this.hole) / marks.length * punching + (float) (depths.length - knock) / depths.length * knocking + (1.0F - (float) run / SEAM) * rolling;
        return new float[] {Math.min(punching, late * hole * 0.2F), unpunched * hole, Math.min(15.0F, strays * 3.0F), Math.min(knocking, over / depths.length * 230.0F), Math.min(10.0F, extra * 1.5F),
            Math.min(rolling, hard / round * 420.0F), Math.min(rolling, soft / round * 420.0F), stage == Stage.OVER ? 0.0F : left};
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
        String[] names = {"late", "missing", "stray", "over", "blows", "hard", "soft", "unfinished"};
        float[] much = faults();
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 5.0F ? "good" : names[most];
    }

    /** What somebody who's good at it would do next: for tests, and for pictures of it. */
    public boolean expert() {
        return switch (stage) {
            case PUNCH -> !was && pause == 0 && hole < marks.length && gone + 1 >= marks[hole];
            case KNOCK -> {
                if (pause > 0) {
                    yield false;
                }
                float far = depths[knock] - in;
                float gives = packs[knock] ? 1.0F - 0.55F * in : 1.0F;
                float want = (float) Math.pow(Math.max(0.0F, Math.min(far, 0.4F * gives) - 0.02F) / 0.44F / gives, 1.0 / 1.5);
                yield wound < Math.max(1, Math.round(want * WINDS - 0.35F));
            }
            case ROLL -> push + speed * 9.0F < wants(Math.min(1.0F, (run + 5.0F) / SEAM));
            case OVER -> false;
        };
    }
}
