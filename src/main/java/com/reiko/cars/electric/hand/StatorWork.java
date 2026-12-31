package com.reiko.cars.electric.hand;

import net.minecraft.util.Mth;

/**
 * Winding a motor's coils. The crank turns for as long as the button's down, and runs on for a bit when it isn't; the other hand holds the wire, as tight as it likes just
 * then. Every coil's to have as many turns as the one before it. Then it's all dipped in varnish, and kept hot till that's set.
 */
public final class StatorWork extends HandWork {
    /** How many coils there are to wind by hand: the rest are the same again. */
    public static final int COILS = 6;
    /** How far off the right number nobody'd ever know, as a share of that; and where the coil comes off the tooth. */
    private static final float NEAR = 0.022F;
    public static final float BURST = 1.18F;
    private static final float ENOUGH = 0.88F;
    private static final int PAUSE = 12;
    private static final String[] NAMES = {"tight", "loose", "over", "under", "stopped", "scorched", "cooled", "unfinished"};

    private final StatorDesign design;
    private final float easy;
    private int coil;
    private float wound;
    private float speed;
    private float pull = 0.3F;
    private boolean started;
    private boolean let;
    private int pause;
    private float tight;
    private float loose;
    private float over_;
    private float under;
    private float stops;
    private final float[] missed = new float[COILS];
    private final float[] rough = new float[COILS];
    private final Oven oven = new Oven();
    private boolean baking;

    StatorWork(StatorDesign design) {
        super(design);
        this.design = design;
        this.easy = design.metal().easy * (design.shape() == StatorDesign.Wire.FLAT ? 0.88F : 1.0F);
    }

    /** How tight it wants the wire held with {@code at} of the coil on, 0 to 1: thick wire's stiff, and it's got to be pulled round the ends. */
    public float wants(float at) {
        float stiff = 0.36F + 0.24F * Mth.clamp((design.wire() - 8) / 34.0F, 0.0F, 1.0F);
        float a = some(coil * 2) * Mth.TWO_PI;
        float b = some(coil * 2 + 1) * Mth.TWO_PI;
        at = Mth.clamp(at, 0.0F, 1.0F);
        return stiff + 0.13F * Mth.sin(at * 7.0F + a) + 0.05F * Mth.sin(at * 15.0F + b) + 0.08F * at;
    }

    @Override
    protected void go(boolean down, boolean next, float hand) {
        if (hand >= 0.0F) {
            pull = Mth.lerp(0.32F, pull, hand);
        }
        if (baking) {
            oven.step(down);
            over = oven.isDone();
            return;
        }
        if (pause > 0) {
            pause--;
            return;
        }
        speed += down ? (1.0F - speed) * 0.11F : -speed * 0.17F;
        if (speed < 0.02F && !down) {
            speed = 0.0F;
        }
        started |= down;
        used |= started;
        if (!started) {
            return;
        }
        wound += speed / 46.0F;
        if (wound < 1.0F) {
            float off = pull - wants(wound);
            float counts = Math.min(1.0F, wound / 0.09F) * speed / COILS;
            tight += Math.max(0.0F, off - easy) * counts;
            loose += Math.max(0.0F, -off - easy) * counts;
            rough[coil] += Math.max(0.0F, Math.abs(off) - easy) * speed;
        }
        if (speed == 0.0F && wound < ENOUGH) {
            if (!let) {
                stops += 1.0F / COILS;
            }
            let = true;
            return;
        }
        let = false;
        if (wound < BURST && (speed > 0.0F || down)) {
            return;
        }
        missed[coil] = wound - 1.0F;
        over_ += Math.max(0.0F, wound - 1.0F - NEAR) / COILS;
        under += Math.max(0.0F, 1.0F - NEAR - wound) / COILS;
        coil++;
        wound = 0.0F;
        speed = 0.0F;
        started = false;
        pause = PAUSE;
        baking = coil >= COILS;
    }

    @Override
    public String stage() {
        return baking ? "varnish" : "wind";
    }

    @Override
    public int rounds() {
        return baking ? 1 : COILS;
    }

    @Override
    public int round() {
        return baking ? 1 : Math.min(coil + 1, COILS);
    }

    /** How much of the coil's on, 1 for all of it; how fast it's going on; and how tight the wire is. */
    public float wound() {
        return wound;
    }

    public float speed() {
        return speed;
    }

    public float pull() {
        return pull;
    }

    public float easy() {
        return easy;
    }

    /** How many are done, and how far off each was, as a share of what it should be; and how rough it is. */
    public int done() {
        return coil;
    }

    public float missed(int coil) {
        return missed[coil];
    }

    public float rough(int coil) {
        return rough[coil];
    }

    public boolean isPaused() {
        return pause > 0;
    }

    public boolean isStarted() {
        return started;
    }

    public Oven oven() {
        return oven;
    }

    @Override
    protected String[] names() {
        return NAMES;
    }

    @Override
    protected float[] faults() {
        float left = over ? 0.0F : baking ? 14.0F * (1.0F - oven.set()) : 20.0F + 50.0F * (COILS - coil) / COILS;
        return new float[] {Math.min(28.0F, tight * 7.5F), Math.min(28.0F, loose * 7.5F), Math.min(34.0F, over_ * 260.0F), Math.min(34.0F, under * 260.0F), Math.min(12.0F, stops * 12.0F),
            oven.scorched(), oven.cooled(), left};
    }

    @Override
    public int practiced() {
        if (baking) {
            return input(oven.practiced(), 0.4F);
        }
        // (It runs on for about this much once the handle's let go.)
        return input(!isPaused() && wound + speed * 0.105F < 0.998F, isPaused() ? wants(0.02F) : wants(wound + 0.03F));
    }
}
