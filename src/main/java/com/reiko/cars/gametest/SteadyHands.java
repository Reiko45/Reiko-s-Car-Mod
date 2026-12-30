package com.reiko.cars.gametest;

import com.reiko.cars.composite.Baking;
import com.reiko.cars.composite.HandJob;
import com.reiko.cars.composite.Rolling;
import com.reiko.cars.composite.Trimming;
import com.reiko.cars.glass.Tracing;
import java.io.ByteArrayOutputStream;
import java.util.ArrayDeque;
import net.minecraft.util.Mth;

/** Somebody who's made panels of cloth and resin all their life: does whatever job there is at the Layup Table or the Autoclave as well as it can be done. */
public final class SteadyHands {
    /** Where the roller or the saw is, on the work. */
    public float x;
    public float y;
    /** Whether that's held down on it, or the heat's on; and whether the button for it's pressed. */
    public boolean holds;
    public boolean presses;

    private final HandJob job;
    /** Where the roller's still to go: across, down, and whether it's pressed down on the way there. */
    private final ArrayDeque<float[]> way = new ArrayDeque<>();
    private int round = -1;
    private int passes;
    private boolean dips;
    private float heatWas;

    public SteadyHands(HandJob job) {
        this.job = job;
    }

    /** What they do next. */
    public int next() {
        presses = false;
        return switch (job) {
            case Rolling rolling -> roll(rolling);
            case Baking baking -> bake(baking);
            case Trimming trimming -> trim(trimming.line);
            default -> throw new IllegalStateException(job.toString());
        };
    }

    /** Does all of it, as whoever's at the screen would send it. */
    public static byte[] all(HandJob job) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        SteadyHands hands = new SteadyHands(job);
        while (!job.isOver()) {
            int input = hands.next() & 0xFFFF;
            out.write(input >> 8);
            out.write(input & 255);
            job.step(input);
        }
        return out.toByteArray();
    }

    /** From the middle out to one side, then to the other, row after row, till it's all wet and there's no air left in it. */
    private int roll(Rolling rolling) {
        if (rolling.round() != round) {
            round = rolling.round();
            passes = 0;
            way.clear();
        }
        float[] now = rolling.now();
        if (way.isEmpty() && passes > 0 && now[1] < 0.015F && now[2] < 0.01F && now[3] < 0.015F || rolling.runny() < 0.03F) {
            presses = true;
            holds = false;
            return Rolling.NEXT;
        }
        if (way.isEmpty()) {
            int bands = Math.max(1, Mth.ceil(rolling.bed.rows / 2.4F));
            float middle = rolling.bed.columns / 2.0F;
            for (int i = 0; i < bands; i++) {
                float row = rolling.bed.rows * (((i % 2 == 0 ? bands / 2 + i / 2 : bands / 2 - 1 - i / 2) + bands) % bands + 0.5F) / bands;
                for (int side = -1; side <= 1; side += 2) {
                    way.add(new float[] {middle - side * 1.5F, row, 0.0F});
                    way.add(new float[] {middle + side * (middle + 1.8F), row, 1.0F});
                }
            }
            passes++;
        }
        float[] to = way.peek();
        boolean lifted = to[2] == 0.0F;
        dips = lifted && (rolling.load() < 0.3F || dips && rolling.load() < (passes == 1 ? 0.97F : 0.7F));
        if (dips) { // (before the next stroke)
            x = rolling.bed.columns + Rolling.ROOM + Rolling.TRAY / 2.0F;
            y = rolling.bed.rows / 2.0F;
            holds = true;
            return rolling.pack(x, y);
        }
        float far = (float) Math.hypot(to[0] - x, to[1] - y);
        float goes = lifted ? 9.0F : 1.1F;
        x = far <= goes ? to[0] : x + (to[0] - x) * goes / far;
        y = far <= goes ? to[1] : y + (to[1] - y) * goes / far;
        if (far <= goes) {
            way.poll();
        }
        holds = !lifted;
        return lifted ? Rolling.LIFTED : rolling.pack(x, y);
    }

    /** Keeps an eye on how fast it's getting hotter, too. */
    private int bake(Baking baking) {
        float rises = baking.heat() - heatWas;
        heatWas = baking.heat();
        float done = baking.done();
        holds = baking.heat() + rises * 14.0F < Baking.wants(Math.min(1.0F, done + 14.0F / Baking.TAKES));
        presses = done > (Baking.THINS + Baking.SETS) / 2.0F && baking.opened() < 0.0F;
        return (holds ? Baking.HEAT : 0) | (presses ? Baking.PRESSURE : 0);
    }

    private int trim(Tracing line) {
        float[] at = line.target(1.0F);
        x = at[0];
        y = at[1];
        holds = true;
        return Tracing.pack(Mth.clamp(x, -2.0F, 2.0F), Mth.clamp(y, -2.0F, 2.0F));
    }
}
