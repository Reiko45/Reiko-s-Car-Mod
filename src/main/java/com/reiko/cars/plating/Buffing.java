package com.reiko.cars.plating;

import com.reiko.cars.wheels.Forming;
import net.minecraft.util.Mth;

/**
 * Buffing a part: it's held against a spinning cotton wheel and moved along, first with the compound that cuts, which takes the
 * scratches out, and then with the fine one, which brings the shine up. Held in one place for too long, it burns.
 */
public final class Buffing extends Forming {
    /** How many places along a part there are to be buffed. */
    public static final int PLACES = 20;
    /** What a step's input is: where along the part the wheel's on it, 0 to {@link #END}; or one of these. */
    public static final int END = 100;
    public static final int LIFTED = 127;
    public static final int FINISHED = 126;
    /** How shiny it gets with the first compound. */
    public static final float CUT = 0.4F;
    private static final float ENOUGH = 0.97F;
    private static final float REACH = 2.2F;

    private final float[] shine = new float[PLACES];
    private final float[] heat = new float[PLACES];
    private final float[] burnt = new float[PLACES];
    private float at = 0.5F;
    private boolean pressed;
    private boolean fine;
    private boolean finished;
    private boolean used;

    @Override
    protected void advance(int input) {
        if (input == FINISHED) {
            finished = true;
            return;
        }
        pressed = input >= 0 && input <= END;
        if (pressed) {
            at = input / (float) END;
            used = true;
        }
        for (int i = 0; i < PLACES; i++) {
            float weight = pressed ? Math.max(0.0F, 1.0F - Math.abs(at * (PLACES - 1) - i) / REACH) : 0.0F;
            heat[i] += (1.5F * weight - 0.55F * heat[i]) * STEP;
            if (heat[i] > 1.0F && weight > 0.0F) {
                burnt[i] = Math.min(1.0F, burnt[i] + (heat[i] - 1.0F) * 2.2F * STEP);
            }
            float most = fine ? 1.0F : CUT;
            shine[i] = Math.min(most, shine[i] + weight * 1.05F * STEP);
        }
        if (!fine) {
            float least = 1.0F;
            for (float each : shine) {
                least = Math.min(least, each);
            }
            fine = least >= CUT * ENOUGH;
        }
    }

    @Override
    protected boolean ended() {
        return finished;
    }

    @Override
    public boolean isUsed() {
        return used;
    }

    /** Whether it's on to the fine compound. */
    public boolean isFine() {
        return fine;
    }

    /** Whether there's nothing left to buff. */
    public boolean isShiny() {
        return done() >= 0.985F;
    }

    public boolean isPressed() {
        return pressed;
    }

    /** Where along it the wheel was last, 0 to 1. */
    public float at() {
        return at;
    }

    /** How shiny it is at {@code place}, 0 to 1. */
    public float shine(int place) {
        return shine[place] * (1.0F - 0.75F * burnt[place]);
    }

    /** How hot it is there: at 1 it starts to burn. */
    public float heat(int place) {
        return heat[place];
    }

    public float burnt(int place) {
        return burnt[place];
    }

    @Override
    public float heat() {
        float most = 0.0F;
        for (float each : heat) {
            most = Math.max(most, each);
        }
        return most;
    }

    @Override
    public float low() {
        return 0.0F;
    }

    @Override
    public float high() {
        return 1.0F;
    }

    @Override
    public float done() {
        float all = 0.0F;
        for (float each : shine) {
            all += each;
        }
        return all / PLACES;
    }

    /** What's taken off for each thing: what's still dull, one place worse than the rest, and what's burnt. */
    private float[] faults() {
        float least = 1.0F;
        float burns = 0.0F;
        for (int i = 0; i < PLACES; i++) {
            least = Math.min(least, shine[i]);
            burns += burnt[i];
        }
        return new float[] {Math.max(0.0F, 0.99F - done()) * 90.0F, Math.max(0.0F, done() - least - 0.03F) * 30.0F, Math.min(60.0F, burns * 9.0F)};
    }

    @Override
    public int score() {
        float score = 100.0F;
        for (float fault : faults()) {
            score -= fault;
        }
        return Mth.clamp(Math.round(score), WORST, 100);
    }

    @Override
    public String verdict() {
        return worst(faults(), "dull", "patchy", "burnt");
    }
}
