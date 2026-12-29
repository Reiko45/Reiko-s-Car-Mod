package com.reiko.cars.client;

import com.reiko.cars.car.CarDamage;
import com.reiko.cars.crash.Crack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Where a model's panes of glass are, as {@link CarWreck} finds them, so a crack can run across all of one: how far each reaches along its
 * window (from the car's left to its right on the windshield and the back window, from its front to its back on a side) and up, in blocks.
 */
final class WindowPanes {
    /** Faces this near each other are of the same pane. */
    private static final float TOUCH = 0.02F;

    static final class Pane {
        float s0;
        float s1;
        float h0;
        float h1;
        /** How far out from the car's middle it is at its foot and at its head: a side window leans in. */
        float foot;
        float head;
        /** How much longer it is up its slope than it's high. */
        private float slope;
        private float area;

        private Pane(float s0, float s1, float h0, float h1, float foot, float head, float slope) {
            this.s0 = s0;
            this.s1 = s1;
            this.h0 = h0;
            this.h1 = h1;
            this.foot = foot;
            this.head = head;
            this.area = Math.max(1.0E-4F, (s1 - s0) * (h1 - h0));
            this.slope = slope * area;
        }

        float wide() {
            return Math.max(0.01F, s1 - s0);
        }

        float slope() {
            return slope / area;
        }

        float tall() {
            return Math.max(0.01F, (h1 - h0) * slope());
        }

        private float away(float s, float h) {
            return Math.max(0.0F, Math.max(s0 - s, s - s1)) + Math.max(0.0F, Math.max(h0 - h, h - h1)) + 0.01F * (Math.abs(s - (s0 + s1) / 2.0F) + Math.abs(h - (h0 + h1) / 2.0F));
        }

        private boolean touches(Pane other) {
            return s0 <= other.s1 + TOUCH && other.s0 <= s1 + TOUCH && h0 <= other.h1 + TOUCH && other.h0 <= h1 + TOUCH;
        }

        private void take(Pane other) {
            s0 = Math.min(s0, other.s0);
            s1 = Math.max(s1, other.s1);
            foot = other.h0 < h0 ? other.foot : foot;
            head = other.h1 > h1 ? other.head : head;
            h0 = Math.min(h0, other.h0);
            h1 = Math.max(h1, other.h1);
            slope += other.slope;
            area += other.area;
        }
    }

    private final List<List<Pane>> panes = new ArrayList<>();

    WindowPanes() {
        for (int i = 0; i < CarDamage.WINDOWS; i++) {
            panes.add(new ArrayList<>());
        }
    }

    /** A face of window {@code window}, whose normal's {@code up} of the way toward straight up. */
    void add(int window, float s0, float s1, float h0, float h1, float foot, float head, float up) {
        panes.get(window).add(new Pane(s0, s1, h0, h1, foot, head, 1.0F / Math.max(0.35F, Mth.sqrt(1.0F - up * up))));
    }

    /** Once they're all in: puts together the faces that are of one pane. */
    void join() {
        for (List<Pane> of : panes) {
            for (int i = 0; i < of.size(); i++) {
                for (int j = of.size() - 1; j > i; j--) {
                    if (of.get(i).touches(of.get(j))) {
                        of.get(i).take(of.remove(j));
                        j = of.size(); // (it's bigger now: look again)
                    }
                }
            }
        }
    }

    /** All of side window {@code window} from {@code s0} back to {@code s1}, as if it were one pane; or null, with no glass there. */
    @Nullable
    Pane side(int window, float s0, float s1) {
        Pane out = null;
        for (Pane pane : panes.get(window)) {
            if (pane.s1 > s0 && pane.s0 < s1 && pane.tall() > 0.1F) {
                if (out == null) {
                    out = new Pane(pane.s0, pane.s1, pane.h0, pane.h1, pane.foot, pane.head, 1.0F);
                } else {
                    out.take(pane);
                }
            }
        }
        if (out != null) {
            out.s0 = Math.max(out.s0, s0);
            out.s1 = Math.min(out.s1, s1);
        }
        return out;
    }

    /** The pane of window {@code window} that a place on it's on, or nearest to. */
    @Nullable
    Pane at(int window, float s, float h) {
        Pane out = null;
        for (Pane pane : panes.get(window)) {
            out = out == null || pane.away(s, h) < out.away(s, h) ? pane : out;
        }
        return out;
    }

    /** Where in the world of {@code window} its crack started: along it, and up. */
    float[] start(int window, Crack crack) {
        float s0 = Float.MAX_VALUE;
        float s1 = -Float.MAX_VALUE;
        for (Pane pane : panes.get(window)) {
            s0 = Math.min(s0, pane.s0);
            s1 = Math.max(s1, pane.s1);
        }
        float s = Mth.lerp(crack.x(), s0, s1);
        Pane on = null;
        for (Pane pane : panes.get(window)) {
            float away = Math.max(0.0F, Math.max(pane.s0 - s, s - pane.s1));
            on = on == null || away < Math.max(0.0F, Math.max(on.s0 - s, s - on.s1)) ? pane : on;
        }
        return on == null ? new float[] {s, 0.0F} : new float[] {Mth.clamp(s, on.s0 + on.wide() * 0.06F, on.s1 - on.wide() * 0.06F), Mth.lerp(crack.y(), on.h0, on.h1)};
    }
}
