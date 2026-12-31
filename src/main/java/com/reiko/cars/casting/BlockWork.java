package com.reiko.cars.casting;

import net.minecraft.util.Mth;

/**
 * Casting an engine block and boring it, twenty steps to a second. First the metal's melted, until it's a bit hotter than just runny; then the ladle's swung over the mold and
 * tipped: a mold wants its metal at its own pace, quicker where a cylinder is and slower where it's thin. When it's cold it's knocked out of the sand, and the boring bar
 * goes down every cylinder, and has to be fed as fast as the metal likes, and stopped at the bottom.
 * What's done is sent on, a byte for every step, and the server does the same over again, so both have it come out the same.
 */
public final class BlockWork {
    /** More steps than anybody needs: two minutes. */
    public static final int LONGEST = 2400;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is: whether the button's down, and in the rest of it how high the hand is, 0 to {@link #HIGH}; or this, to swing the ladle over. */
    public static final int DOWN = 128;
    public static final int HIGH = 100;
    public static final int NEXT = 127;
    /** How full it can get before it's run out over the top, and how full it has to be, and may be. */
    public static final float BRIM = 1.12F;
    public static final float FULL = 0.985F;
    private static final float OVER = 1.035F;
    /** How long it can stand in the ladle once it's being poured, and how long it takes to go cold, in steps. */
    private static final int SKIN = 50;
    public static final int COLD = 44;
    /** How many cylinders it bores at the most: with more than that, there are more bars going down at a time. */
    private static final int MOST = 6;
    /** Where the bottom is, near enough; and where it's through into the crankcase. */
    public static final float BOTTOM = 0.97F;
    public static final float THROUGH = 1.1F;
    /** How far off the right depth nobody would notice. */
    private static final float NEAR = 0.012F;
    private static final int PAUSE = 14;

    /** What's being done. */
    public enum Stage {
        MELT, POUR, COOL, BORE, OVER
    }

    private final BlockDesign design;
    private final int seed;
    private final int humps;
    private int steps;
    private Stage stage = Stage.MELT;
    private int pause;

    // The ladle.
    private float heat;
    private float tilt;
    private float fill;
    private int still;
    private int poured;
    private float fast;
    private float slow;
    private float hot;
    private float chilled;
    private int cooling;

    // The boring bar.
    private final int bores;
    private int bored;
    private float feed = 0.5F;
    private float depth;
    private boolean cutting;
    private int cut;
    private float chatter;
    private float glaze;
    private float stops;
    private float deep;
    private float shallow;
    private final float[] missed;
    private final float[] rough;

    public BlockWork(BlockDesign design) {
        this.design = design;
        this.seed = design.code().hashCode() * 31 + 11;
        this.humps = Mth.clamp((design.layout().cylinders + 1) / 2, 1, 4);
        this.bores = Mth.positiveCeilDiv(design.layout().cylinders, together(design.layout().cylinders));
        this.missed = new float[bores];
        this.rough = new float[bores];
    }

    /** One that's been done as {@code trace} says. */
    public static BlockWork of(BlockDesign design, byte[] trace) {
        BlockWork out = new BlockWork(design);
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    public static int input(boolean down, float high) {
        return (down ? DOWN : 0) | Mth.clamp(Math.round(high * HIGH), 0, HIGH);
    }

    /** How many of so many cylinders are bored at a time. */
    private static int together(int cylinders) {
        return cylinders <= MOST ? 1 : cylinders <= MOST * 2 ? 2 : 4;
    }

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}. */
    public void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean next = (input & 255) == NEXT;
        boolean down = (input & DOWN) != 0;
        float hand = next ? 0.0F : Math.min(1.0F, (input & 127) / (float) HIGH);
        if (pause > 0) {
            pause--;
            feed = Mth.lerp(0.35F, feed, hand);
            return;
        }
        switch (stage) {
            case MELT -> melt(down, next);
            case POUR -> pour(hand);
            case COOL -> {
                if (++cooling >= COLD) {
                    stage = Stage.BORE;
                }
            }
            case BORE -> bore(down, hand);
            case OVER -> {
            }
        }
    }

    // ---- the ladle ----

    private void melt(boolean down, boolean next) {
        heat += down ? (1.6F - heat) * 0.0125F : -heat * 0.0012F;
        if (next && heat >= 1.0F) {
            stage = Stage.POUR;
        }
    }

    /** How fast it wants pouring when it's {@code full}, 0 to 1: slowly into the bottom, up and down past the cylinders, and slowly again at the top. */
    public float wants(float full) {
        float at = Mth.clamp(full, 0.0F, 1.0F);
        float middle = 0.55F + (0.13F + (design.walls() == BlockDesign.Walls.THIN ? 0.05F : design.walls() == BlockDesign.Walls.THICK ? -0.03F : 0.0F))
                * Mth.sin(at * Mth.TWO_PI * humps * 0.85F + (seed >>> 3 & 63) / 63.0F * 2.0F);
        float in = smooth(at / 0.16F);
        float out = smooth((1.0F - at) / 0.18F);
        return Mth.lerp(in, 0.3F, Mth.lerp(out, 0.3F, middle));
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** How many steps it takes to fill, with the ladle all the way over: a big block takes a while. */
    private float slowness() {
        return 78.0F + 6.0F * Math.min(12.0F, design.litres());
    }

    private void pour(float hand) {
        heat -= heat * 0.032F / slowness(); // (a big ladle stays hot for longer)
        tilt = Mth.approach(tilt, hand, 0.09F);
        if (poured == 0 && tilt < 0.02F) {
            return; // (it hasn't started coming yet)
        }
        still = tilt < 0.01F ? still + 1 : 0;
        fill += tilt / slowness();
        poured++;
        if (fill < 1.0F) {
            float off = tilt - wants(fill);
            float easy = easy();
            // (Nobody's at the right speed from the first drop.)
            float counts = Math.min(1.0F, poured / 14.0F);
            fast += Math.max(0.0F, off - easy) * counts;
            slow += Math.max(0.0F, -off - easy) * counts;
        }
        hot += Math.max(0.0F, heat - design.metal().high);
        chilled += Math.max(0.0F, design.metal().low - heat);
        if (fill >= BRIM || fill >= FULL && tilt < 0.01F || heat < 1.0F || still > SKIN) {
            stage = Stage.COOL;
            tilt = 0.0F;
        }
    }

    // ---- the boring bar ----

    /** How fast the bar wants to go down when it's {@code deep}, 0 to 1: every cylinder has its hard places. */
    public float feeds(float deep) {
        int which = seed >>> 5 ^ bored * 0x9E37;
        float a = (which & 63) / 63.0F * Mth.TWO_PI;
        float b = (which >>> 6 & 63) / 63.0F * Mth.TWO_PI;
        float at = Mth.clamp(deep, 0.0F, 1.0F);
        float middle = 0.52F + 0.17F * Mth.sin(at * 6.0F + a) + 0.07F * Mth.sin(at * 13.0F + b);
        // (And gently at the bottom.)
        return Mth.lerp(smooth((1.0F - at) / 0.22F), 0.3F, middle);
    }

    private void bore(boolean down, float hand) {
        feed += (hand - feed) * 0.35F;
        if (down) {
            depth += feed / 38.0F;
            cutting = true;
            cut++;
            if (depth < 1.0F) {
                float off = feed - feeds(depth);
                float easy = easy();
                float counts = Math.min(1.0F, cut / 10.0F) / (float) bores;
                chatter += Math.max(0.0F, off - easy) * counts;
                glaze += Math.max(0.0F, -off - easy) * counts;
                rough[bored] += Math.max(0.0F, Math.abs(off) - easy);
            }
            if (depth < THROUGH) {
                return;
            }
        } else if (!cutting) {
            return;
        } else if (depth < BOTTOM) {
            // (Where it stops, there's a ring.)
            stops += 1.0F / bores;
            cutting = false;
            return;
        }
        missed[bored] = depth - 1.0F;
        deep += Math.max(0.0F, depth - 1.0F - NEAR) / bores;
        shallow += Math.max(0.0F, 1.0F - NEAR - depth) / bores;
        bored++;
        cutting = false;
        pause = PAUSE;
        if (bored >= bores) {
            stage = Stage.OVER;
        } else {
            depth = 0.0F;
            cut = 0;
        }
    }

    // ---- how it's going ----

    public Stage stage() {
        return stage;
    }

    public boolean isOver() {
        return stage == Stage.OVER || steps >= LONGEST;
    }

    public boolean isPaused() {
        return pause > 0;
    }

    /** Whether any of the metal's in the mold by now, and there's no getting it back. */
    public boolean isUsed() {
        return poured > 0;
    }

    /** Whether it's hot enough to be liquid. */
    public boolean isMelted() {
        return heat >= 1.0F;
    }

    /** How hot it is: 1 is just melted. */
    public float heat() {
        return heat;
    }

    /** How hot it pours best, from and to. */
    public float low() {
        return design.metal().low;
    }

    public float high() {
        return design.metal().high;
    }

    /** How fast it's coming out of the ladle, and how full the mold is. */
    public float flow() {
        return tilt;
    }

    public float fill() {
        return fill;
    }

    /** How cold it's got in the mold, 0 to 1. */
    public float cooled() {
        return Math.min(1.0F, (float) cooling / COLD);
    }

    /** How far from what it wants the ladle or the bar can be, and nothing's the matter. */
    public float easy() {
        return design.metal().easy;
    }

    /** How many times the bar goes down, how many cylinders at a time, and how often it has. */
    public int bores() {
        return bores;
    }

    public int together() {
        return together(design.layout().cylinders);
    }

    public int bored() {
        return bored;
    }

    /** How fast the bar's fed just now, how far down it is, and whether it's cutting. */
    public float feed() {
        return feed;
    }

    public float depth() {
        return depth;
    }

    public boolean isCutting() {
        return cutting;
    }

    /** How far off the bottom the one numbered {@code bore} was stopped, and how rough it is. */
    public float missed(int bore) {
        return missed[bore];
    }

    public float rough(int bore) {
        return rough[bore];
    }

    public int steps() {
        return steps;
    }

    /** What's taken off for each thing: poured too fast, too slowly, too hot and too cold, not full, and over the top; bored too fast, too slowly, stopped at on the way, too deep and not deep enough; and for not getting done. */
    private float[] faults() {
        float all = Math.max(1, poured);
        float metal = 50.0F;
        float left = stage == Stage.OVER ? 0.0F : stage == Stage.BORE ? metal * (bores - bored) / bores : metal;
        return new float[] {Math.min(26.0F, fast / all * 190.0F), Math.min(26.0F, slow / all * 190.0F), Math.min(24.0F, hot / all * 300.0F), Math.min(24.0F, chilled / all * 300.0F),
            Math.min(metal, Math.max(0.0F, FULL - fill) * 220.0F), Math.min(26.0F, Math.max(0.0F, fill - OVER) * 260.0F), Math.min(24.0F, chatter * 1.6F), Math.min(24.0F, glaze * 1.1F),
            Math.min(12.0F, stops * 3.0F), Math.min(30.0F, deep * 420.0F), Math.min(24.0F, shallow * 420.0F), left};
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
        String[] names = {"fast", "slow", "hot", "cold", "short", "spilled", "chatter", "glazed", "stopped", "deep", "shallow", "unfinished"};
        float[] much = faults();
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 5.0F ? "good" : names[most];
    }

    /** What somebody who's done it a hundred times would do now. (For pictures of it, and for tests.) */
    public int practiced() {
        return switch (stage) {
            case MELT -> heat > Mth.lerp(0.8F, low(), high()) ? NEXT : input(true, 0.0F);
            // (It keeps coming for a moment once the ladle's going back.)
            case POUR -> input(false, fill > 0.995F - tilt * tilt / 0.18F / slowness() ? 0.0F : wants(fill + 0.01F));
            case COOL, OVER -> input(false, 0.4F);
            case BORE -> input(!isPaused() && depth < 0.995F, isPaused() ? feeds(depth) : feeds(depth + 0.03F));
        };
    }
}
