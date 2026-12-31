package com.reiko.cars.gametest;

import com.reiko.cars.key.Cutting;
import com.reiko.cars.key.Teeth;
import java.io.ByteArrayOutputStream;

/** Somebody who's very good at cutting keys, for tests and pictures. */
public final class SteadyHand {
    private SteadyHand() {
    }

    /** Where they'd have their hand next, from the shoulder of the blade, and what they'd be doing with it. {@code over} is how much too deep they go, in depths. */
    public static float[] next(Cutting cutting, float over) {
        for (int i = 0; i < Teeth.CUTS && !cutting.isBrushing(); i++) {
            if (Teeth.at(cutting.teeth(), i) == 0 || cutting.off(i) >= over - 0.1F) {
                if (cutting.down() > 0.0F && Math.abs(cutting.at() - Cutting.notch(i)) < 1.0F) {
                    return new float[] {Cutting.notch(i), Cutting.UP}; // (straight up out of it, before going on)
                }
                continue;
            }
            return new float[] {Cutting.notch(i), Math.abs(cutting.at() - Cutting.notch(i)) < 0.3F ? Cutting.DOWN : Cutting.UP};
        }
        return new float[] {Cutting.LONG * (0.5F + 0.5F * (float) Math.sin(cutting.ticks() * 0.22)), Cutting.BRUSHING};
    }

    /** All they'd do to cut {@code teeth}, as it's sent. */
    public static byte[] cut(int teeth, float over, boolean brushes) {
        Cutting cutting = new Cutting(teeth);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        for (int brushed = 0; brushed < (brushes ? 120 : 1) && !cutting.isOver();) {
            float[] next = next(cutting, over);
            if (next[1] >= Cutting.BRUSH) {
                brushed++;
                if (!brushes) {
                    break;
                }
            }
            int x = Cutting.pack(next[0]);
            cutting.step(x, (int) next[1]);
            trace.write(x);
            trace.write((int) next[1]);
        }
        return trace.toByteArray();
    }
}
