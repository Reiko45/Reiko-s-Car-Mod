package com.reiko.cars.composite;

import net.minecraft.util.Mth;

/**
 * Working resin into cloth with a roller. It's dipped in the tray, and gives up what's on it as it goes: the cloth has to be wet through, but not
 * swimming in it. There's air caught under the cloth, too, which the roller chases ahead of it, once it's wet: so it's rolled from the middle out,
 * until all of that's gone over the edge. A few layers go down at a time, and the resin only stays runny for so long.
 */
public final class Rolling implements HandJob {
    /** Where the roller can be goes this far past the panel on every side, in squares; and on the right there's the tray as well. */
    public static final float ROOM = 2.5F;
    public static final float TRAY = 6.0F;
    /** What's sent with the roller off it; and for "that'll do", which goes on to the next few layers. */
    public static final int LIFTED = 0xFFFF;
    public static final int NEXT = 0xFFFE;
    private static final float FINE = 250.0F;
    /** How long the resin stays runny, in steps. */
    public static final int RUNNY = 860;
    /** Layers that go down at once. */
    private static final int AT_ONCE = 3;
    /** From how wet to how wet a square's just right: any more's too much. */
    public static final float WET = 0.8F;
    public static final float FLOODED = 1.3F;
    private static final float WIDE = 2.6F;
    /** How wet a full roller makes cloth it stays on: too wet. */
    private static final float SOAKS = 1.55F;
    /** How wet it's best. */
    private static final float RIGHT = 1.0F;
    /** How many rollers full it takes to wet all of a panel, unless that's a very small one or a very big one. */
    private static final float DIPS = 5.0F;

    public final Bed bed;
    /** How many times cloth goes down. */
    public final int rounds;
    private final float air;
    private final float thirst;
    private int round;
    private int steps;
    private int total;
    private boolean used;
    private float resin[];
    private float caught[];
    private float next[];
    private float load = 1.0F;
    private boolean down;
    private float x;
    private float y;
    private float good;
    private float dry;
    private float rich;
    private float bubbly;

    public Rolling(Bed bed, int layers, Weave weave) {
        this.bed = bed;
        this.rounds = 1 + (layers - 1) / AT_ONCE;
        this.air = weave.air;
        this.thirst = Mth.clamp(DIPS / bed.covered, 0.012F, 0.034F);
        lay();
    }

    /** Puts dry cloth down, with air here and there under it. */
    private void lay() {
        int n = bed.columns * bed.rows;
        resin = new float[n];
        caught = new float[n];
        next = new float[n];
        for (int i = 0; i < n; i++) {
            int c = i % bed.columns;
            int r = i / bed.columns;
            if (bed.has(c, r)) {
                float lump = noise(c * 0.42F, r * 0.42F, round * 7 + 3) * 0.7F + noise(c * 1.1F, r * 1.1F, round * 7 + 5) * 0.3F;
                caught[i] = Mth.clamp((lump - 0.42F) * 3.2F * air, 0.0F, 1.0F);
            }
        }
        steps = 0;
        down = false;
    }

    private static float noise(float x, float y, int seed) {
        int x0 = Mth.floor(x);
        int y0 = Mth.floor(y);
        float tx = x - x0;
        float ty = y - y0;
        tx = tx * tx * (3.0F - 2.0F * tx);
        ty = ty * ty * (3.0F - 2.0F * ty);
        return Mth.lerp(ty, Mth.lerp(tx, hash(x0, y0, seed), hash(x0 + 1, y0, seed)), Mth.lerp(tx, hash(x0, y0 + 1, seed), hash(x0 + 1, y0 + 1, seed)));
    }

    private static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1274126177;
        h = (h ^ h >>> 13) * 1103515245;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535.0F;
    }

    private float wide() {
        return bed.columns + ROOM * 2.0F + TRAY;
    }

    private float tall() {
        return bed.rows + ROOM * 2.0F;
    }

    /** What's to be sent for a roller that's pressed down at column {@code x}, row {@code y}. */
    public int pack(float x, float y) {
        return Mth.clamp(Math.round((x + ROOM) / wide() * FINE), 0, 250) << 8 | Mth.clamp(Math.round((y + ROOM) / tall() * FINE), 0, 250);
    }

    @Override
    public void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        total++;
        input &= 0xFFFF;
        if (input == NEXT && steps > 20 || steps >= RUNNY) {
            settle();
            return;
        }
        if (input >= NEXT) {
            down = false;
            return;
        }
        float toX = (input >> 8) / FINE * wide() - ROOM;
        float toY = (input & 255) / FINE * tall() - ROOM;
        if (isTray(toX)) {
            load = Math.min(1.0F, load + 0.09F);
            down = false;
            x = toX;
            y = toY;
            return;
        }
        if (down) {
            float dx = toX - x;
            float dy = toY - y;
            float far = Mth.sqrt(dx * dx + dy * dy);
            // (However fast it goes, it goes over everything on the way.)
            int parts = Mth.clamp(Mth.ceil(far / 0.8F), 1, 8);
            for (int i = 1; i <= parts; i++) {
                press(x + dx * i / parts, y + dy * i / parts, far < 0.05F ? 0.0F : dx / far, far < 0.05F ? 0.0F : dy / far, Math.min(1.0F, far) / parts, 1.0F / parts);
            }
        }
        down = true;
        x = toX;
        y = toY;
    }

    public boolean isTray(float column) {
        return column > bed.columns + ROOM;
    }

    /** Leans on it at one place, going ({@code dx}, {@code dy}): {@code roll} is how far that was, up to 1, and {@code share} how much of a step. */
    private void press(float x, float y, float dx, float dy, float roll, float share) {
        int c0 = Math.max(0, Mth.floor(x - WIDE));
        int c1 = Math.min(bed.columns - 1, Mth.ceil(x + WIDE));
        int r0 = Math.max(0, Mth.floor(y - WIDE));
        int r1 = Math.min(bed.rows - 1, Mth.ceil(y + WIDE));
        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                int i = r * bed.columns + c;
                float away = Mth.sqrt(Mth.square(c + 0.5F - x) + Mth.square(r + 0.5F - y)) / WIDE;
                if (away >= 1.0F || !bed.has(c, r)) {
                    continue;
                }
                float on = Math.min(1.0F, (1.0F - away) * 1.8F);
                // Resin goes from whichever has more of it to the other: off a full roller, and what's too much back onto one that's run dry.
                float wants = Math.min(1.0F, load * 5.0F) * Mth.lerp(load, RIGHT, SOAKS);
                float gives = (resin[i] <= wants ? wants - resin[i] : Math.min(0.0F, Math.max(wants, RIGHT) - resin[i])) * 0.22F * on * share * (roll > 0.0F ? 1.0F : 0.4F);
                gives = Math.min(gives, load * 0.5F);
                resin[i] = Math.max(0.0F, resin[i] + gives);
                load = Mth.clamp(load - gives * thirst, 0.0F, 1.0F);
                used |= gives > 0.0F;
                // And the air under it goes ahead of it, if there's resin for it to slide on.
                if (caught[i] > 0.0F && roll > 0.0F) {
                    float moves = caught[i] * Math.min(1.0F, roll * 1.5F) * on * (resin[i] >= 0.55F ? 0.8F : 0.1F);
                    caught[i] -= moves;
                    push(c + 0.5F + dx * 1.45F, r + 0.5F + dy * 1.45F, moves * 0.985F);
                }
            }
        }
        for (int r = r0; r <= r1; r++) {
            for (int c = c0; c <= c1; c++) {
                int i = r * bed.columns + c;
                caught[i] = Math.min(1.6F, caught[i] + next[i]);
                next[i] = 0.0F;
            }
        }
    }

    /** Leaves {@code much} air at a place between four squares: whatever's past the edge is gone. */
    private void push(float x, float y, float much) {
        int c = Mth.floor(x - 0.5F);
        int r = Mth.floor(y - 0.5F);
        float tx = x - 0.5F - c;
        float ty = y - 0.5F - r;
        for (int k = 0; k < 4; k++) {
            int cc = c + (k & 1);
            int rr = r + (k >> 1);
            if (bed.has(cc, rr)) {
                int i = rr * bed.columns + cc;
                float put = much * ((k & 1) == 0 ? 1.0F - tx : tx) * (k < 2 ? 1.0F - ty : ty);
                if (Math.abs(cc + 0.5F - this.x) <= WIDE + 8.0F) {
                    next[i] += put;
                }
            }
        }
    }

    /** These layers are as they are: on with the next few, if there are any. */
    private void settle() {
        float[] now = now();
        good += now[0] / rounds;
        dry += now[1] / rounds;
        rich += now[2] / rounds;
        bubbly += now[3] / rounds;
        round++;
        if (round < rounds) {
            lay();
        }
    }

    /** How it is just now: how good all in all, and how much of it's dry, flooded, and full of air; each 0 to 1. */
    public float[] now() {
        float[] out = new float[4];
        for (int i = 0; i < resin.length; i++) {
            if (bed.has(i % bed.columns, i / bed.columns)) {
                float wet = resin[i] >= WET ? Mth.clamp(1.0F - (resin[i] - FLOODED) * 1.6F, 0.0F, 1.0F) : resin[i] / WET;
                float clear = 1.0F - Math.min(1.0F, Math.max(0.0F, caught[i] - 0.06F) * 1.7F);
                out[0] += wet * wet * (0.35F + 0.65F * clear);
                out[1] += Math.max(0.0F, 1.0F - resin[i] / WET);
                out[2] += resin[i] > FLOODED ? 1.0F - wet : 0.0F;
                out[3] += 1.0F - clear;
            }
        }
        for (int i = 0; i < 4; i++) {
            out[i] /= bed.covered;
        }
        return out;
    }

    // ---- how it's going, to show ----

    public float resin(int column, int row) {
        return bed.has(column, row) ? resin[row * bed.columns + column] : 0.0F;
    }

    public float air(int column, int row) {
        return bed.has(column, row) ? caught[row * bed.columns + column] : 0.0F;
    }

    /** How much resin's on the roller, 0 to 1. */
    public float load() {
        return load;
    }

    public int round() {
        return Math.min(round, rounds - 1);
    }

    /** How runny the resin still is, from 1 down to 0. */
    public float runny() {
        return 1.0F - (float) steps / RUNNY;
    }

    @Override
    public boolean isUsed() {
        return used;
    }

    @Override
    public boolean isOver() {
        return round >= rounds || total >= LONGEST;
    }

    @Override
    public int score() {
        float sum = round >= rounds ? good : good + now()[0] / rounds;
        return Mth.clamp(Math.round((sum - 0.12F) / 0.82F * 100.0F), WORST, 100);
    }

    @Override
    public String verdict() {
        return score() >= 85 ? "good" : bubbly >= Math.max(dry * 1.4F, rich) ? "bubbles" : dry >= rich ? "dry" : "rich";
    }
}
