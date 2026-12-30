package com.reiko.cars.brakes;

import net.minecraft.util.Mth;

/**
 * Making a brake out of what it's drawn up as, twenty steps to a second. First its disc's turned flat on a lathe, by following the line that's marked on it with the tool; then it's
 * drilled or slotted, if it's to be, as each mark comes round under the drill; and then a hole's bored in its caliper for every piston, down to the line and no further.
 * Whoever's at it does it on their own side and sends what they did, a byte for every step; and the server does the same over again, so both have it come out the
 * same. (A disc that's only being turned true again has the first of those, and that's all.)
 */
public final class BrakeWork {
    /** More steps than anybody needs: a minute and a half. */
    public static final int LONGEST = 1800;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is: whether the button's down, and in the rest of it how high the hand is, 0 to {@link #HIGH}. */
    public static final int DOWN = 128;
    public static final int HIGH = 100;
    /** How many steps the tool takes to go all the way across. */
    public static final int ACROSS = 150;
    /** How many marks there are to drill or slot, and how long it is between two of them to begin with. */
    public static final int MARKS = 6;
    private static final float APART = 26.0F;
    /** How far from a line nobody would notice. */
    private static final float EASY = 0.035F;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 14;

    /** What's being done. */
    public enum Stage {
        TURN, DRILL, BORE, OVER
    }

    private final BrakeDesign design;
    /** Whether it's all of it, or only a warped disc being trued up. */
    private final boolean whole;
    private final int seed;
    private int steps;
    private Stage stage = Stage.TURN;
    private int pause;
    private boolean wasDown;

    // The lathe.
    private int fed;
    private float tool = 0.5F;
    private float high;
    private float low;
    private final float[] cut = new float[ACROSS];

    // The drill: where the disc has got to, in marks, and how far off each hole is.
    private float round = -1.6F;
    private int struck;
    private final float[] missed = new float[MARKS];
    private float early;
    private float late;

    // The boring bar.
    private int bored;
    private float depth;
    private float deep;
    private float shallow;

    public BrakeWork(BrakeDesign design, boolean whole) {
        this.design = design;
        this.whole = whole;
        this.seed = design.code().hashCode() * 31 + (whole ? 7 : 3);
    }

    /** One that's been done as {@code trace} says. */
    public static BrakeWork of(BrakeDesign design, boolean whole, byte[] trace) {
        BrakeWork out = new BrakeWork(design, whole);
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    public static int input(boolean down, float high) {
        return (down ? DOWN : 0) | Mth.clamp(Math.round(high * HIGH), 0, HIGH);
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
            tool = Mth.lerp(0.35F, tool, hand);
            wasDown = down;
            return;
        }
        switch (stage) {
            case TURN -> turn(down, hand);
            case DRILL -> drill(down && !wasDown);
            case BORE -> bore(down);
            case OVER -> {
            }
        }
        wasDown = down;
    }

    // ---- the lathe ----

    /** Where the line is, {@code at} of the way across, 0 to 1. */
    public float line(float at) {
        float a = (seed >>> 2 & 63) / 63.0F * Mth.TWO_PI;
        float b = (seed >>> 8 & 63) / 63.0F * Mth.TWO_PI;
        float easing = Mth.clamp(at * 6.0F, 0.0F, 1.0F);
        return 0.5F + easing * (0.17F * Mth.sin(at * 5.2F + a) + 0.1F * Mth.sin(at * 11.0F + b)) - easing * 0.17F * Mth.sin(a) * (1.0F - at);
    }

    /** How hard the metal pushes the tool about there: it's never the same all the way across. */
    public float rough(float at) {
        float push = Mth.sin(at * 23.0F + (seed >>> 14 & 63)) * Mth.sin(at * 7.0F + (seed >>> 20 & 63));
        return push * switch (design.metal()) {
            case COPPER -> 0.03F;
            case IRON -> 0.045F;
            case STEEL -> 0.055F;
            case CARBON -> 0.065F;
        };
    }

    private void turn(boolean down, float hand) {
        // (It follows the hand, but not all at once: there's a wheel to wind.)
        tool += (hand - tool) * 0.32F;
        if (!down) {
            return;
        }
        float at = (float) fed / ACROSS;
        tool = Mth.clamp(tool + rough(at) * 0.35F, 0.0F, 1.0F);
        cut[fed] = tool;
        float off = tool - line(at);
        high += Math.max(0.0F, off - EASY);
        low += Math.max(0.0F, -off - EASY);
        if (++fed >= ACROSS) {
            next();
        }
    }

    // ---- the drill ----

    /** How fast it's going round by now, in marks a step. */
    private float turns() {
        return (1.0F + 0.13F * struck) / APART;
    }

    private void drill(boolean strikes) {
        round += turns();
        if (strikes) {
            float off = round - struck;
            off = Math.abs(off) < EASY ? 0.0F : off;
            // (Half way to the next one is as far off as there is.)
            missed[struck] = Mth.clamp(off, -0.5F, 0.5F);
            if (off < -0.5F) {
                early += 0.5F;
            } else if (off < 0.0F) {
                early -= off;
            } else {
                late += Math.min(0.5F, off);
            }
            struck++;
        } else if (round - struck > 0.5F) {
            missed[struck] = 0.5F;
            late += 0.5F;
            struck++;
        }
        if (struck >= MARKS) {
            next();
        }
    }

    // ---- the boring bar ----

    /** How many holes there are to bore: past four, somebody else is given the rest. */
    public int bores() {
        return Math.min(4, design.caliper().pistons);
    }

    /** How deep the one that's being bored should go, 0 to 1. */
    public float wanted() {
        return wanted(bored);
    }

    /** The same for the one numbered {@code bore}. */
    public float wanted(int bore) {
        return 0.6F + 0.02F * ((seed >>> 3 * bore & 7) - 3.5F);
    }

    private void bore(boolean down) {
        if (down && depth <= 0.0F && wasDown) {
            return; // (it hasn't been let go of since the last thing)
        }
        if (down) {
            // It goes in faster the longer it's leaned on.
            depth = Math.min(1.0F, depth + 0.009F + 0.016F * depth + 0.0035F * bored);
            if (depth < 1.0F) {
                return;
            }
        } else if (depth < 0.12F) {
            depth = Math.max(0.0F, depth - 0.01F); // (it's only been touched)
            return;
        }
        float off = depth - wanted();
        deep += Math.max(0.0F, off - 0.012F);
        shallow += Math.max(0.0F, -off - 0.012F);
        depth = 0.0F;
        if (++bored >= bores()) {
            next();
        }
    }

    private void next() {
        stage = switch (stage) {
            case TURN -> !whole ? Stage.OVER : design.face().isCut() ? Stage.DRILL : Stage.BORE;
            case DRILL -> Stage.BORE;
            case BORE, OVER -> Stage.OVER;
        };
        pause = PAUSE;
    }

    // ---- how it's going ----

    public Stage stage() {
        return stage;
    }

    /** Whether it's between two things. */
    public boolean isPaused() {
        return pause > 0;
    }

    public boolean isOver() {
        return stage == Stage.OVER || steps >= LONGEST;
    }

    /** Whether what it's made of has been cut by now, and there's no getting it back. */
    public boolean isUsed() {
        return fed > 0;
    }

    /** How far across the tool's been, 0 to 1; how high it is; and how high it was {@code step} of the way through {@link #ACROSS}. */
    public float across() {
        return (float) fed / ACROSS;
    }

    public float tool() {
        return tool;
    }

    public float cut(int step) {
        return cut[step];
    }

    public int fed() {
        return fed;
    }

    /** Where the disc's got to: a whole number's a mark right under the drill, and the next to be drilled is {@link #struck}. */
    public float round() {
        return round;
    }

    /** How far it turns in a step, for whoever's drawing it. */
    public float spin() {
        return stage == Stage.DRILL && pause == 0 ? turns() : 0.0F;
    }

    public int struck() {
        return struck;
    }

    /** How far off the one numbered {@code mark} was drilled, -0.5 to 0.5. */
    public float missed(int mark) {
        return missed[mark];
    }

    public int bored() {
        return bored;
    }

    public float depth() {
        return depth;
    }

    public int steps() {
        return steps;
    }

    /** What's taken off for each thing: cut too shallow, cut too deep, drilled too soon, drilled too late, bored too deep, and not deep enough; and for not getting done. */
    private float[] faults() {
        float lathe = whole ? 100.0F * (design.face().isCut() ? 0.45F : 0.6F) : 100.0F;
        float drill = design.face().isCut() && whole ? 25.0F : 0.0F;
        float bore = whole ? 100.0F - lathe - drill : 0.0F;
        float all = Math.max(1, fed);
        float turned = lathe * 8.5F / all;
        float drilled = drill * 3.4F / MARKS;
        float dug = bore * 5.5F / Math.max(1, bored);
        float left = (1.0F - (float) fed / ACROSS) * lathe + (struck < MARKS ? drill * (MARKS - struck) / MARKS : 0.0F) + (bored < bores() ? bore * (bores() - bored) / bores() : 0.0F);
        return new float[] {Math.min(lathe, high * turned), Math.min(lathe, low * turned), Math.min(drill, early * drilled), Math.min(drill, late * drilled),
            Math.min(bore, deep * dug), Math.min(bore, shallow * dug), stage == Stage.OVER ? 0.0F : left};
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
        String[] names = {"high", "low", "early", "late", "deep", "shallow", "unfinished"};
        float[] much = faults();
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 5.0F ? "good" : names[most];
    }
}
