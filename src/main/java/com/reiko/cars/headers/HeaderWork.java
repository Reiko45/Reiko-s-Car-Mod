package com.reiko.cars.headers;

import com.reiko.cars.headers.HeaderRoute.Pipe;
import net.minecraft.util.Mth;

/**
 * Making a set of headers out of what they're drawn up as, twenty steps to a second. First pipe's bent: it's pulled round to the mark and let go of, and springs back
 * a little, more or less for what it's made of. Pulled too short, it can be pulled again; too far, and that's how it stays. Then the pipes are welded into the end of
 * what joins them up: the torch goes round by itself, and whoever's at it keeps it on the seam and the puddle neither too hot nor too cold.
 * What they do is sent on, a byte for every step, and the server does the same over again, so both have it come out the same.
 */
public final class HeaderWork {
    /** More steps than anybody needs: a minute and a half. */
    public static final int LONGEST = 1800;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is: whether the button's down, and in the rest of it how high the hand is, 0 to {@link #HIGH}. */
    public static final int DOWN = 128;
    public static final int HIGH = 100;
    /** How many steps the torch takes to go all the way round. */
    public static final int SEAM = 170;
    /** How hot the puddle should be, of all it could be; and where it goes through. */
    public static final float RIGHT = 0.6F;
    public static final float BURNS = 0.93F;
    /** Colder than this, there isn't one, and the torch waits for it. */
    private static final float MELTS = 0.24F;
    /** How far from a mark, in degrees, nobody would notice; and how much too little can be left to pull again. */
    private static final float NEAR = 0.8F;
    public static final float SHORT = 2.5F;
    /** The furthest pipe can be pulled. */
    public static final float FURTHEST = 178.0F;
    /** How far off the seam nobody would notice. */
    private static final float EASY = 0.05F;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 14;

    /** What's being done. */
    public enum Stage {
        BEND, WELD, OVER
    }

    private final HeaderDesign design;
    private final int seed;
    private int steps;
    private Stage stage = Stage.BEND;
    private int pause;

    // The bender: how far it's been pulled, how far it's bent once it's let go, and how far off each has been.
    private final float[] marks;
    private int bent;
    private float pulled;
    private float set;
    private int pulls;
    private int held;
    private final float[] missed;
    private float over;
    private float under;
    private float again;

    // The torch.
    private int run;
    private float torch = 0.5F;
    private float heat;
    private float hot;
    private float cold;
    private float off;
    private int holes;
    private final float[] bead = new float[SEAM];
    private final float[] heats = new float[SEAM];

    public HeaderWork(HeaderDesign design) {
        this.design = design;
        this.seed = design.code().hashCode() * 31 + 5;
        this.marks = marks(design);
        this.missed = new float[marks.length];
    }

    /** One that's been done as {@code trace} says. */
    public static HeaderWork of(HeaderDesign design, byte[] trace) {
        HeaderWork out = new HeaderWork(design);
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    public static int input(boolean down, float high) {
        return (down ? DOWN : 0) | Mth.clamp(Math.round(high * HIGH), 0, HIGH);
    }

    /** The bends there are to make, in degrees: the sharpest there is in each pipe, and the next sharpest if there aren't enough pipes. */
    private static float[] marks(HeaderDesign design) {
        HeaderRoute route = design.route();
        float[] out = new float[design.layout().bends()];
        for (int i = 0; i < out.length; i++) {
            float[] turns = turns(route.pipes.get(i % route.pipes.size()));
            out[i] = Mth.clamp(Math.round(turns[turns.length - 1 - i / route.pipes.size()]), 24, 150);
        }
        return out;
    }

    /** How far {@code pipe} turns at each of its corners, in degrees, least first. */
    private static float[] turns(Pipe pipe) {
        float[][] corners = pipe.corners();
        float[] out = new float[corners.length - 2];
        for (int i = 0; i < out.length; i++) {
            float[] in = HeaderRoute.unit(HeaderRoute.minus(corners[i + 1], corners[i]));
            float[] on = HeaderRoute.unit(HeaderRoute.minus(corners[i + 2], corners[i + 1]));
            out[i] = (float) Math.toDegrees(Math.acos(Mth.clamp(HeaderRoute.dot(in, on), -1.0F, 1.0F)));
        }
        java.util.Arrays.sort(out);
        return out;
    }

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}. */
    public void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean down = (input & DOWN) != 0;
        float hand = Math.min(1.0F, (input & 127) / (float) HIGH);
        if (pause > 0) {
            pause--;
            torch = Mth.lerp(0.35F, torch, hand);
            held = down ? held : 0;
            return;
        }
        switch (stage) {
            case BEND -> bend(down);
            case WELD -> weld(down, hand);
            case OVER -> {
            }
        }
    }

    // ---- the bender ----

    /** How far the bend that's being made should go, in degrees; and the same for the one numbered {@code bend}. */
    public float mark() {
        return marks[Math.min(bent, marks.length - 1)];
    }

    public float mark(int bend) {
        return marks[bend];
    }

    public int bends() {
        return marks.length;
    }

    private void bend(boolean down) {
        if (down) {
            if (held == 0) {
                // It has to be pulled back to where it was before it bends any more.
                pulled = set / (1.0F - design.metal().springs);
                pulls++;
            }
            held++;
            pulled = Math.min(FURTHEST, pulled + 0.7F + Math.min(1.9F, 0.055F * held));
            return;
        }
        if (held > 0) {
            set = pulled * (1.0F - design.metal().springs);
            float off = set - mark();
            if (off < -SHORT) {
                pulled = set;
                held = 0;
                return;
            }
            missed[bent] = off;
            over += Math.max(0.0F, off - NEAR);
            under += Math.max(0.0F, -off - NEAR);
            again += Math.max(0, pulls - 2);
            bent++;
            held = 0;
            pulls = 0;
            pause = PAUSE;
            if (bent >= marks.length) {
                stage = Stage.WELD;
            }
            pulled = 0.0F;
            set = 0.0F;
        }
        held = 0;
    }

    // ---- the torch ----

    /** Where the seam is, {@code at} of the way round, 0 to 1. */
    public float seam(float at) {
        float a = (seed >>> 2 & 63) / 63.0F * Mth.TWO_PI;
        float b = (seed >>> 8 & 63) / 63.0F * Mth.TWO_PI;
        // (In and out between one pipe and the next, all the way round.)
        int pipes = design.layout().pipes;
        float easing = Mth.clamp(at * 7.0F, 0.0F, 1.0F);
        return 0.5F + easing * (0.15F * Mth.sin(at * Mth.TWO_PI * pipes * 0.5F + a) + 0.09F * Mth.sin(at * 9.0F + b)) - easing * 0.12F * Mth.sin(a) * (1.0F - at);
    }

    /** How fast heat gets away there: into the thick of a flange, or hardly at all where the metal's thin. */
    public float sinks(float at) {
        return 1.0F + 0.35F * Mth.sin(at * 17.0F + (seed >>> 14 & 63)) * Mth.sin(at * 5.0F + (seed >>> 20 & 63));
    }

    private void weld(boolean down, float hand) {
        torch += (hand - torch) * 0.34F;
        float at = (float) run / SEAM;
        heat += down ? 0.062F * (1.12F - heat) / design.metal().heavy() : -0.05F * heat * sinks(at) - 0.004F;
        heat = Mth.clamp(heat, 0.0F, 1.0F);
        if (heat < MELTS) {
            return;
        }
        if (heat > BURNS) {
            holes++;
            heat = 0.46F; // (whoever it is jumps, and lets it cool)
        }
        bead[run] = torch;
        heats[run] = heat;
        // (It's only just melted when it starts: that's nobody's fault.)
        if (run > 8) {
            hot += Math.max(0.0F, heat - RIGHT - design.metal().easy);
            cold += Math.max(0.0F, RIGHT - design.metal().easy - heat);
        }
        off += Math.max(0.0F, Math.abs(torch - seam(at)) - EASY);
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

    /** Whether what it's made of has been bent by now, and there's no getting it back. */
    public boolean isUsed() {
        return bent > 0 || set > 0.0F || held > 6;
    }

    /** How many bends have been made, how far off the one numbered {@code bend} came out, and how far the pipe that's in the bender is round just now. */
    public int bent() {
        return bent;
    }

    public float missed(int bend) {
        return missed[bend];
    }

    public float pulled() {
        return pulled;
    }

    /** How often the pipe that's in the bender has been pulled. */
    public int pulls() {
        return pulls;
    }

    /** How far round the torch has been, in steps; how high it is; how hot the puddle is; and what they were at step {@code step}. */
    public int run() {
        return run;
    }

    public float torch() {
        return torch;
    }

    public float heat() {
        return heat;
    }

    public float bead(int step) {
        return bead[step];
    }

    public float heat(int step) {
        return heats[step];
    }

    public int holes() {
        return holes;
    }

    /** How far off just right the heat can be. */
    public float easy() {
        return design.metal().easy;
    }

    public int steps() {
        return steps;
    }

    /** What's taken off for each thing: bent too far, not far enough, and in too many goes; too hot, too cold, burnt through, and off the seam; and for not getting done. */
    private float[] faults() {
        float bending = 45.0F;
        float welding = 55.0F;
        float each = bending / marks.length;
        float round = Math.max(1, run);
        float left = (float) (marks.length - bent) / marks.length * bending + (1.0F - (float) run / SEAM) * welding;
        return new float[] {Math.min(bending, over * each * 0.12F), Math.min(bending, under * each * 0.14F), Math.min(10.0F, again * 2.0F), Math.min(welding, hot / round * 330.0F),
            Math.min(welding, cold / round * 330.0F), Math.min(30.0F, holes * 7.0F), Math.min(welding, off / round * 420.0F), stage == Stage.OVER ? 0.0F : left};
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
        String[] names = {"over", "under", "again", "hot", "cold", "holes", "wander", "unfinished"};
        float[] much = faults();
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 5.0F ? "good" : names[most];
    }
}
