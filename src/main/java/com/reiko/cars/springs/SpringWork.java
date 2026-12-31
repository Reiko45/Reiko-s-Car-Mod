package com.reiko.cars.springs;

import net.minecraft.util.Mth;

/**
 * Making springs and shocks out of what they're drawn up as, twenty steps to a second. A spring's wound out of hot wire, which has to be led along as fast as its turns are to
 * climb, and warmed again before it's too cold to bend; then it's dropped in oil while it still glows, and held there till it's done steaming; and then it's warmed through once
 * more, and taken out when it's the right color. Anything with oil in it is filled up to a line, one side and then the other; its rod's worked up and down, slowly, until there's no
 * air left in it; and then it's given its gas. (Springs that have sagged only need the last two of the first lot.)
 *
 * <p>Whoever's at it does it on their own side and sends what they did, a byte for every step; and the server does the same over again, so both have it come out the same.
 */
public final class SpringWork {
    /** More steps than anybody needs: a minute and a half. */
    public static final int LONGEST = 1800;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is: whether the button's down, and in the rest of it where the hand is, 0 to {@link #HIGH}. */
    public static final int DOWN = 128;
    public static final int HIGH = 100;
    /** How many steps of winding there are in a spring. */
    public static final int WHOLE = 180;
    /** How warm wire has to be to bend as it should. */
    public static final float COLD = 0.35F;
    /** How many times its rod's to go up or down, and how far it has to for it to count; and how fast it can go before the oil froths, as a share of the way in a step. */
    public static final int STROKES = 6;
    private static final float END = 0.9F;
    public static final float FROTHS = 0.05F;
    /** How many there are to fill: they come in pairs. */
    public static final int SIDES = 2;
    /** How far from a line nobody would notice. */
    private static final float EASY = 0.03F;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 14;

    /** What's being done. */
    public enum Stage {
        WIND, QUENCH, TEMPER, FILL, BLEED, GAS, OVER
    }

    private final SpringDesign design;
    /** Whether it's all of it, or only a pair that's sagged being hardened again. */
    private final boolean whole;
    private final int seed;
    private int steps;
    private Stage stage;
    private int pause;
    private boolean wasDown;

    // Winding: how much of it's been wound, how warm the wire is, and how far along the hand has it.
    private int wound;
    private float heat = 1.0F;
    private float guide;
    private float ahead;
    private float behind;
    private float cold;

    // The oil it's dropped in: how much it still glows, whether it's in there, and how far through it's got.
    private float glow = 1.0F;
    private boolean dunked;
    private float soaked;
    private float early;
    private float late;
    private float soft;

    // Warming it through again.
    private float warm;
    private float hard;
    private float blue;

    // Filling them: which one, and how full that is.
    private int filled;
    private float level;
    private float over;
    private float under;

    // Letting the air out: where the rod is, how fast it's going, how many times it's been all the way, and how frothy it's got.
    private float rod;
    private float speed;
    private int strokes;
    private float froth;

    // And gas: which one, how much there is in that, and how fast that's going up.
    private int charged;
    private float gas;
    private float rush;
    private boolean opened;
    private float much;
    private float little;

    public SpringWork(SpringDesign design, boolean whole) {
        this.design = design;
        this.whole = whole;
        this.seed = design.code().hashCode() * 31 + (whole ? 7 : 3);
        this.stage = !design.what.isDry() ? Stage.FILL : whole ? Stage.WIND : Stage.QUENCH;
    }

    /** One that's been done as {@code trace} says. */
    public static SpringWork of(SpringDesign design, boolean whole, byte[] trace) {
        SpringWork out = new SpringWork(design, whole);
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    public static int input(boolean down, float hand) {
        return (down ? DOWN : 0) | Mth.clamp(Math.round(hand * HIGH), 0, HIGH);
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
            wasDown = down;
            return;
        }
        switch (stage) {
            case WIND -> wind(down, hand);
            case QUENCH -> quench(down);
            case TEMPER -> temper(down && !wasDown);
            case FILL -> fill(down);
            case BLEED -> bleed(down, hand);
            case GAS -> charge(down);
            case OVER -> {
            }
        }
        wasDown = down;
    }

    /** One of a few numbers that are always the same for the same design, -1 to 1. */
    private float odd(int which) {
        return ((seed >>> 3 * which & 7) - 3.5F) / 3.5F;
    }

    // ---- winding it ----

    /** How far along the spring the wire ought to be, {@code at} of the way through winding it, 0 to 1. */
    public float line(float at) {
        return SpringSums.climbs(at, SpringSums.turns(design.get(Pick.TURNS)) + 1.8F, design.get(Pick.WOUND));
    }

    private void wind(boolean down, float hand) {
        // (It follows the hand, but not all at once: it's stiff.)
        guide += (hand - guide) * 0.4F;
        if (!down) {
            heat = Math.min(1.0F, heat + 0.03F); // (back in the fire)
            return;
        }
        heat = Math.max(0.0F, heat - 0.0065F);
        float off = guide - line((float) wound / WHOLE);
        ahead += Math.max(0.0F, off - EASY);
        behind += Math.max(0.0F, -off - EASY);
        if (heat < COLD) {
            cold += (COLD - heat) / COLD;
        }
        if (++wound >= WHOLE) {
            next();
        }
    }

    // ---- hardening it ----

    /** How much it should still be glowing when it goes in the oil, 0 to 1. */
    public float dips() {
        return 0.62F + 0.05F * odd(1);
    }

    /** How long it's to stay in, 0 to 1. */
    public static final float STEAMS = 0.75F;

    private void quench(boolean down) {
        if (!dunked) {
            glow = Math.max(0.0F, glow - 0.0075F);
            if (down && !wasDown || glow <= 0.2F) {
                float off = glow - dips();
                early = Math.max(0.0F, off - EASY);
                late = Math.max(0.0F, -off - EASY);
                dunked = true;
                soaked = 0.01F;
            }
            return;
        }
        if (down && soaked < 1.0F) {
            soaked = Math.min(1.0F, soaked + 0.014F);
            glow = Math.max(0.0F, glow - 0.04F);
            return;
        }
        soft = Math.max(0.0F, STEAMS - soaked);
        next();
    }

    /** How warm it has to be, from pale straw at the start to gray at the end, 0 to 1: every sort of steel has its own. */
    public float wantsWarm() {
        return switch (design.steel()) {
            case CARBON -> 0.52F;
            case VANADIUM -> 0.62F;
            case SILICON -> 0.68F;
            case STAINLESS -> 0.58F;
            case TITANIUM -> 0.76F;
        } + 0.02F * odd(2);
    }

    private void temper(boolean out) {
        warm = Math.min(1.0F, warm + 0.0045F + 0.006F * warm);
        if (out || warm >= 1.0F) {
            float off = warm - wantsWarm();
            hard = Math.max(0.0F, -off - 0.8F * EASY);
            blue = Math.max(0.0F, off - 0.8F * EASY);
            next();
        }
    }

    // ---- filling it ----

    /** How full the one numbered {@code side} is to be, 0 to 1. */
    public float wants(int side) {
        float level = design.what == What.FORK ? 0.5F + 0.3F * design.get(Pick.LEVEL) / Pick.LEVEL.most : 0.68F;
        // (The two of them alike, as whoever's going to ride on it would like: but the one that's done second goes in quicker.)
        return level + 0.03F * odd(1);
    }

    private void fill(boolean down) {
        if (down && level <= 0.0F && wasDown) {
            return; // (it hasn't been let go of since the last thing)
        }
        if (down) {
            // It comes faster the longer it's tipped, and thin oil faster than thick.
            level = Math.min(1.0F, level + 0.0075F + (0.012F + 0.0006F * (Pick.OIL.most - design.get(Pick.OIL))) * level + 0.003F * filled);
            if (level < 1.0F) {
                return;
            }
        } else if (level < 0.1F) {
            return; // (that was only a drop)
        }
        float off = level - wants(filled);
        over += Math.max(0.0F, off - 0.012F);
        under += Math.max(0.0F, -off - 0.012F);
        level = 0.0F;
        if (++filled >= SIDES) {
            next();
        }
    }

    // ---- letting the air out of it ----

    private void bleed(boolean down, float hand) {
        float was = rod;
        if (down) {
            rod += (hand - rod) * 0.35F;
        }
        speed = rod - was;
        float fast = Math.abs(speed) - FROTHS;
        if (fast > 0.0F) {
            froth += fast;
        }
        // Up, down, up, down: nothing comes out until it's been all the way.
        if (isUp() ? rod >= END : rod <= 1.0F - END) {
            if (++strokes >= STROKES) {
                next();
            }
        }
    }

    /** Whether it's to go up next. */
    public boolean isUp() {
        return strokes % 2 == 0;
    }

    // ---- and its gas ----

    /** Where the needle's to stop, 0 to 1. */
    public float wantsGas() {
        return 0.3F + 0.5F * design.get(Pick.GAS) / Pick.GAS.most + 0.02F * odd(3);
    }

    private void charge(boolean down) {
        if (down && !opened && wasDown) {
            return;
        }
        opened |= down;
        // (There's always a bit more on its way once the valve's been let go of.)
        rush = down ? Math.min(0.03F, rush + 0.0022F) : rush * 0.8F;
        gas = Math.min(1.0F, gas + rush);
        if (!opened || down && gas < 1.0F || rush > 0.0015F && gas < 1.0F) {
            return;
        }
        if (gas < 0.06F) {
            opened = false;
            return;
        }
        float off = gas - wantsGas();
        much += Math.max(0.0F, off - 0.015F);
        little += Math.max(0.0F, -off - 0.015F);
        gas = 0.0F;
        rush = 0.0F;
        opened = false;
        if (++charged >= SIDES) {
            next();
        }
    }

    /** Whether what's being made has gas in it at all. */
    public boolean hasGas() {
        return !design.what.isDry() && design.what != What.FORK && design.get(Pick.GAS) > 0;
    }

    private void next() {
        stage = switch (stage) {
            case WIND -> Stage.QUENCH;
            case QUENCH -> Stage.TEMPER;
            case FILL -> Stage.BLEED;
            case BLEED -> hasGas() ? Stage.GAS : Stage.OVER;
            case TEMPER, GAS, OVER -> Stage.OVER;
        };
        pause = PAUSE;
    }

    // ---- how it's going ----

    public Stage stage() {
        return stage;
    }

    /** What somebody who's good at it would do next; or who does everything {@code off} by a bit, -1 to 1. (For game tests, and for showing how it's done.) */
    public int steady(float off) {
        float by = off * 0.12F;
        if (isPaused()) {
            return input(false, stage == Stage.BLEED ? rod : line(0.0F));
        }
        return switch (stage) {
            case WIND -> input(wasDown ? heat > COLD + 0.05F : heat > 0.97F, Mth.clamp(line(Math.min(1.0F, (wound + 2.5F) / WHOLE)) + by, 0.0F, 1.0F));
            case QUENCH -> input(dunked ? soaked < 1.0F - Math.abs(off) * 0.4F : glow - 0.0075F <= dips() + by, 0.0F);
            case TEMPER -> input(warm + 0.012F >= wantsWarm() + by, 0.0F);
            case FILL -> input(!(level <= 0.0F && wasDown) && level + 0.012F < wants(Math.min(filled, SIDES - 1)) + by, 0.0F);
            case BLEED -> input(true, Mth.clamp(rod + (isUp() ? 1.0F : -1.0F) * (0.13F + Math.abs(off) * 0.2F), 0.0F, 1.0F));
            case GAS -> input(!(gas <= 0.0F && wasDown) && gas + 5.0F * rush < wantsGas() + by, 0.0F);
            case OVER -> 0;
        };
    }

    /** Whether it's between two things. */
    public boolean isPaused() {
        return pause > 0;
    }

    public boolean isOver() {
        return stage == Stage.OVER || steps >= LONGEST;
    }

    /** Whether what it's made of has been bent or poured by now, and there's no getting it back. */
    public boolean isUsed() {
        return wound > 0 || filled > 0 || level > 0.0F || !whole && dunked;
    }

    public int steps() {
        return steps;
    }

    /** How much of it's wound, 0 to 1; how warm the wire is; and where the hand's leading it. */
    public float wound() {
        return (float) wound / WHOLE;
    }

    public float heat() {
        return heat;
    }

    public float guide() {
        return guide;
    }

    public float glow() {
        return glow;
    }

    public boolean isDunked() {
        return dunked;
    }

    public float soaked() {
        return soaked;
    }

    public float warm() {
        return warm;
    }

    /** Which one's being filled, or given its gas; and how full it is. */
    public int side() {
        return stage == Stage.GAS ? charged : filled;
    }

    public float level() {
        return level;
    }

    public float rod() {
        return rod;
    }

    public float speed() {
        return speed;
    }

    /** How much of the air's out, 0 to 1; and how much has gone back in, as froth. */
    public float bled() {
        return (float) strokes / STROKES;
    }

    public float froth() {
        return Math.min(1.0F, froth * 1.5F);
    }

    public float gas() {
        return gas;
    }

    private static final String[] FAULTS = {"ahead", "behind", "cold", "early", "late", "soft", "hard", "blue", "over", "under", "froth", "much", "little", "unfinished"};

    /** What's taken off for each of {@link #FAULTS}. */
    private float[] faults() {
        float[] out = new float[FAULTS.length];
        if (design.what.isDry()) {
            float winding = whole ? 50.0F : 0.0F;
            float dipping = whole ? 30.0F : 60.0F;
            float warming = 100.0F - winding - dipping;
            float all = Math.max(1, wound);
            out[0] = Math.min(winding, ahead * winding * 9.0F / all);
            out[1] = Math.min(winding, behind * winding * 9.0F / all);
            out[2] = Math.min(winding, cold * winding * 2.5F / all);
            out[3] = Math.min(dipping / 2.0F, early * dipping * 2.2F);
            out[4] = Math.min(dipping / 2.0F, late * dipping * 2.2F);
            out[5] = Math.min(dipping / 2.0F, soft * dipping);
            out[6] = Math.min(warming, hard * warming * 4.0F);
            out[7] = Math.min(warming, blue * warming * 4.0F);
            out[13] = stage == Stage.OVER ? 0.0F : warming + (stage == Stage.TEMPER ? 0.0F : dipping) + (1.0F - (float) wound / WHOLE) * winding;
        } else {
            float filling = hasGas() ? 40.0F : 55.0F;
            float bleeding = hasGas() ? 35.0F : 45.0F;
            float charging = 100.0F - filling - bleeding;
            out[8] = Math.min(filling, over * filling * 5.0F / Math.max(1, filled));
            out[9] = Math.min(filling, under * filling * 5.0F / Math.max(1, filled));
            out[10] = Math.min(bleeding, froth * bleeding * 1.5F);
            out[11] = Math.min(charging, much * charging * 5.0F / Math.max(1, charged));
            out[12] = Math.min(charging, little * charging * 5.0F / Math.max(1, charged));
            out[13] = stage == Stage.OVER ? 0.0F : (1.0F - (float) filled / SIDES) * filling + (1.0F - (float) strokes / STROKES) * bleeding + (1.0F - (float) charged / SIDES) * charging;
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

    /** Every one of those there is, for whoever's checking that there's something to say about each. */
    public static String[] verdicts() {
        return FAULTS.clone();
    }
}
