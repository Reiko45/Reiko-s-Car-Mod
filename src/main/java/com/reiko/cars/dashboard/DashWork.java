package com.reiko.cars.dashboard;

import com.reiko.cars.glass.Tracing;

/** The hand work at a Dashboard Bench: first the sheet's cut out with a jigsaw, all along its edge; then what there is on it that takes current is wired up. */
public final class DashWork {
    /** How much nearer the line than glass wants it: a dashboard's a lot longer than it's high. */
    private static final float STRICT = 0.55F;
    private static final float CUT = 0.7F;
    private static final int STEP = 4;

    private DashWork() {
    }

    /** The cutting of {@code design}, not begun on yet: once round it, in shares of the board's width about the middle of what there is of it. */
    public static Tracing cutting(DashDesign design) {
        float[][] line = design.outline(STEP);
        float middle = middle(design);
        for (float[] at : line) {
            at[0] = at[0] / DashDesign.WIDE - 0.5F;
            at[1] = (at[1] - middle) / DashDesign.WIDE;
        }
        return new Tracing(line, STRICT);
    }

    /** How far down the board its middle is. */
    public static float middle(DashDesign design) {
        float top = DashDesign.TALL;
        float bottom = 0.0F;
        for (int i = 0; i < DashDesign.HANDLES; i++) {
            top = Math.min(top, design.top(i));
            bottom = Math.max(bottom, design.bottom(i));
        }
        return (top + bottom) / 2.0F;
    }

    /** How it came out, 0 to 100: mostly how well it's cut. */
    public static int score(Tracing cut, Loom loom) {
        return loom.count() == 0 ? cut.score() : Math.round(cut.score() * CUT + loom.score() * (1.0F - CUT));
    }
}
