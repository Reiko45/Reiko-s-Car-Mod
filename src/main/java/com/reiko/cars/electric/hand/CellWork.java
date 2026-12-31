package com.reiko.cars.electric.hand;

import net.minecraft.util.Mth;

/**
 * Making battery cells. Two long strips of foil are rolled up together (or folded, or laid one on the other), and they wander, so they've to be steered to keep their edges
 * one over the other. Then the cells are filled, and drink some of it, and want a drop more. And then the straps are welded on: too short, and it doesn't stick; too long, and
 * it's through.
 */
public final class CellWork extends HandWork {
    public static final int WELDS = 6;
    /** How near to the line it should be filled, and where it runs over. */
    private static final float NEAR = 0.025F;
    public static final float BRIM = 1.12F;
    /** How long the foil is, in steps. */
    private static final float LONG = 150.0F;
    /** How much the cells drink, of what it takes to fill them. */
    private static final float DRINKS = 0.24F;
    private static final int PAUSE = 8;
    private static final String[] NAMES = {"crooked", "dry", "wet", "spilled", "weak", "burned", "unfinished"};

    /** What's being done. */
    public enum Stage {
        ROLL, FILL, WELD
    }

    private Stage stage = Stage.ROLL;
    private final int strap;
    // The foil.
    private float rolled;
    private float speed;
    private float off;
    private float steer = 0.5F;
    private float crooked;
    // What goes in.
    private float level;
    private float drunk;
    private float flow;
    private float ended;
    // The straps.
    private int weld;
    private float heat;
    private boolean on;
    private int pause;
    private float weak;
    private float burned;
    private final float[] welded = new float[WELDS];

    CellWork(CellDesign design) {
        super(design);
        this.strap = design.strap();
    }

    /** How far off the foil can be, either way, and nobody'd mind. */
    public float easy() {
        return 0.16F;
    }

    /** Which way the foil's going by itself just now. */
    private float wanders() {
        float at = rolled * 11.0F;
        return 0.62F * Mth.sin(at + some(1) * Mth.TWO_PI) + 0.38F * Mth.sin(at * 2.3F + some(2) * Mth.TWO_PI);
    }

    /** How hot this weld has to get before it's let go, from and to: a thick strap takes more. */
    public float low() {
        return 0.56F + 0.018F * strap + 0.1F * (some(20 + weld) - 0.5F);
    }

    public float high() {
        return low() + 0.13F;
    }

    @Override
    protected void go(boolean down, boolean next, float hand) {
        if (pause > 0) {
            pause--;
            return;
        }
        switch (stage) {
            case ROLL -> {
                if (hand >= 0.0F) {
                    steer = Mth.lerp(0.35F, steer, hand);
                }
                speed = Mth.approach(speed, down ? 1.0F : 0.0F, 0.12F);
                if (speed <= 0.0F) {
                    return;
                }
                used = true;
                off = Mth.clamp(off + speed * (0.052F * wanders() + 0.085F * (steer - 0.5F) * 2.0F), -1.0F, 1.0F);
                crooked += Math.max(0.0F, Math.abs(off) - easy()) * speed / LONG;
                rolled += speed / LONG;
                if (rolled >= 1.0F) {
                    stage = Stage.FILL;
                    pause = PAUSE;
                    speed = 0.0F;
                }
            }
            case FILL -> {
                flow = Mth.approach(flow, down ? 1.0F : 0.0F, 0.14F);
                level += flow * 0.0145F;
                if (level > 0.1F && drunk < DRINKS) {
                    float now = Math.min(DRINKS - drunk, 0.0032F);
                    drunk += now;
                    level -= now;
                }
                // (It's done when they've had enough and it's at the line, or somebody says so; or when it's all over the bench.)
                if (level >= BRIM || flow <= 0.0F && (next && level > 0.3F || drunk >= DRINKS && level >= 1.0F - NEAR)) {
                    ended = level;
                    stage = Stage.WELD;
                    pause = PAUSE;
                }
            }
            case WELD -> {
                if (down) {
                    on = true;
                    heat += (1.35F - heat) * 0.034F;
                }
                if (!on || down && heat < 1.0F) {
                    return;
                }
                welded[weld] = heat < low() ? heat - low() : heat > high() ? heat - high() : 0.0F;
                weak += Math.max(0.0F, low() - heat - 0.012F) / WELDS;
                burned += Math.max(0.0F, heat - high() - 0.012F) / WELDS;
                weld++;
                on = false;
                heat = 0.0F;
                pause = PAUSE;
                over = weld >= WELDS;
            }
        }
    }

    public Stage at() {
        return stage;
    }

    @Override
    public String stage() {
        return stage.name().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public int rounds() {
        return stage == Stage.WELD ? WELDS : 1;
    }

    @Override
    public int round() {
        return stage == Stage.WELD ? Math.min(weld + 1, WELDS) : 1;
    }

    /** How much of the foil's rolled up, 0 to 1, how fast that's going, how far off its edge is, -1 to 1, and which way it's steered, 0 to 1. */
    public float rolled() {
        return rolled;
    }

    public float speed() {
        return speed;
    }

    public float off() {
        return off;
    }

    public float steer() {
        return steer;
    }

    /** How full they are, with 1 at the line; how fast it's going in; and how much of what they'll drink they have, 0 to 1. */
    public float level() {
        return level;
    }

    public float flow() {
        return flow;
    }

    public float drunk() {
        return drunk / DRINKS;
    }

    /** How hot this weld is, and how far off each of those that are done was: under nothing for too cold. */
    public float heat() {
        return heat;
    }

    public int welds() {
        return weld;
    }

    public float welded(int which) {
        return welded[which];
    }

    public boolean isPaused() {
        return pause > 0;
    }

    @Override
    protected String[] names() {
        return NAMES;
    }

    @Override
    protected float[] faults() {
        boolean full = stage == Stage.WELD;
        float left = over ? 0.0F : full ? 34.0F * (WELDS - weld) / WELDS : stage == Stage.FILL ? 60.0F : 60.0F + 30.0F * (1.0F - rolled);
        return new float[] {Math.min(40.0F, crooked * 190.0F), full ? Math.min(34.0F, Math.max(0.0F, 1.0F - NEAR - ended) * 150.0F) : 0.0F,
            full && ended < BRIM ? Math.min(24.0F, Math.max(0.0F, ended - 1.0F - NEAR) * 260.0F) : 0.0F, full && ended >= BRIM ? 28.0F : 0.0F, Math.min(34.0F, weak * 170.0F),
            Math.min(38.0F, burned * 190.0F), left};
    }

    @Override
    public int practiced() {
        return switch (stage) {
            case ROLL -> input(true, Mth.clamp(0.5F - (0.052F * wanders() + off * 0.25F) / 0.17F, 0.0F, 1.0F));
            // (To the line; and then what they've drunk again.)
            case FILL -> input(level + flow * flow * 0.05F < (drunk < DRINKS ? 0.99F : 1.004F), 0.5F);
            case WELD -> input(!isPaused() && heat < (low() + high()) / 2.0F - 0.02F, 0.5F);
        };
    }
}
