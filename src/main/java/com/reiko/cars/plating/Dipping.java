package com.reiko.cars.plating;

import com.reiko.cars.wheels.Forming;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Plating a part: it hangs in one bath after another with a current through it, and metal settles on it. The more current, the faster;
 * but too much burns the coat and too little leaves it dull, and how much is just right goes up and down as it stirs. Each time it's to
 * be lifted out when the coat's thick enough, and not much later.
 */
public final class Dipping extends Forming {
    /** What a step's input is: the current let go or turned up, or the part lifted out. */
    public static final int DOWN = 0;
    public static final int UP = 1;
    public static final int LIFT = 2;
    /** How long it's rinsed for between two baths, in steps. */
    public static final int RINSE = 24;
    public static final float ENOUGH = 0.95F;
    public static final float TOO_MUCH = 1.12F;
    /** It lifts itself out. */
    private static final float MOST = 1.4F;
    /** How far to either side of just right is as good. */
    private static final float EASY = 0.11F;
    /** How long there is to get the current up when a part goes into a bath, before it's held against anybody, in steps. */
    private static final int WARMS = 30;

    private final List<Plating.Bath> baths;
    /** How long each takes, in seconds. */
    private final float[] seconds;
    private final float shift;
    private int bath;
    private int rinsing;
    private int warming = WARMS;
    private float current;
    private float speed;
    private float coat;
    private boolean used;
    private int counted;
    private float hot;
    private float cold;
    private float thin;
    private float thick;

    /** For {@code metal}, with the edges picked out in {@code edges} after. */
    public Dipping(Plating.Metal metal, @Nullable Plating.Metal edges) {
        baths = new ArrayList<>(metal.baths);
        if (edges != null) {
            baths.add(edges.baths.isEmpty() ? Plating.Bath.NICKEL : edges.baths.getLast());
        }
        seconds = new float[baths.size()];
        for (int i = 0; i < seconds.length; i++) {
            seconds[i] = baths.get(i).seconds * (edges != null && i == seconds.length - 1 ? 0.6F : 1.0F); // (there's not much to a few edges)
        }
        shift = metal.ordinal() * 1.7F + (edges == null ? 0.0F : edges.ordinal() * 0.9F);
    }

    @Override
    protected void advance(int input) {
        if (bath >= baths.size()) {
            return;
        }
        if (rinsing > 0) {
            rinsing--;
            current = speed = 0.0F;
            if (rinsing == 0) {
                bath++;
                coat = 0.0F;
                warming = WARMS;
            }
            return;
        }
        if (input == LIFT && coat > 0.05F || coat >= MOST) {
            thin += Math.max(0.0F, ENOUGH - coat);
            thick += Math.max(0.0F, coat - TOO_MUCH);
            rinsing = RINSE;
            return;
        }
        speed += ((input == UP ? 1.15F : -1.25F) - speed * 2.4F) * STEP;
        current += speed * STEP * 1.35F;
        if (current <= 0.0F || current >= 1.0F) {
            current = Mth.clamp(current, 0.0F, 1.0F);
            speed = 0.0F;
        }
        used |= current > 0.2F;
        float right = right();
        coat += Math.min(1.35F, current / right) / seconds[bath] * STEP;
        warming = current >= right - EASY ? 0 : Math.max(0, warming - 1);
        if (used && warming == 0) { // (it has to come up first, in each of them)
            counted++;
            hot += Math.max(0.0F, current - right - EASY);
            cold += Math.max(0.0F, right - EASY - current);
        }
    }

    /** How much current is just right, just now. */
    private float right() {
        float time = steps * STEP + shift + bath * 2.3F;
        return 0.52F + 0.17F * Mth.sin(time * 0.62F) + 0.07F * Mth.sin(time * 1.55F + 1.0F);
    }

    @Override
    protected boolean ended() {
        return bath >= baths.size();
    }

    @Override
    public boolean isUsed() {
        return used;
    }

    public List<Plating.Bath> baths() {
        return baths;
    }

    /** Which bath it's in, or was in last. */
    public int bath() {
        return Math.min(bath, baths.size() - 1);
    }

    /** How long it'll be rinsed for yet, in steps; 0 when it's in a bath. */
    public int rinsing() {
        return rinsing;
    }

    /** How much current there is, 0 to 1. */
    @Override
    public float heat() {
        return current;
    }

    @Override
    public float low() {
        return right() - EASY;
    }

    @Override
    public float high() {
        return right() + EASY;
    }

    /** How thick the coat is: 1 is enough. */
    @Override
    public float done() {
        return coat;
    }

    /** Whether it's to be lifted out now. */
    public boolean isReady() {
        return rinsing == 0 && coat >= ENOUGH && coat <= TOO_MUCH;
    }

    /** What's taken off for each thing: too much current, too little, and coats that are too thin or too thick. */
    private float[] faults() {
        float all = Math.max(1, counted);
        // (A bath it's never been in leaves nothing on it at all.)
        float missed = Math.max(0.0F, baths.size() - bath - (rinsing > 0 ? 1.0F : Math.min(1.0F, coat / ENOUGH)));
        return new float[] {Math.min(45.0F, hot / all * 420.0F), Math.min(45.0F, cold / all * 330.0F), Math.min(85.0F, (thin + missed) * 95.0F), Math.min(40.0F, thick * 90.0F)};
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
        return worst(faults(), "burnt", "cloudy", "thin", "thick");
    }
}
