package com.reiko.cars.composite;

import com.reiko.cars.glass.Tracing;

/** Cutting a panel out along its edge, once it's hard: a saw that has to be kept on the line all the way round (see {@link Tracing}). */
public final class Trimming implements HandJob {
    public final Tracing line;

    public Trimming(Bed bed) {
        line = new Tracing(bed.edge, bed.aspect);
    }

    @Override
    public void step(int input) {
        line.step(input & 0xFFFF);
    }

    @Override
    public boolean isUsed() {
        return line.isUsed();
    }

    @Override
    public boolean isOver() {
        return line.isOver();
    }

    @Override
    public int score() {
        return Math.max(WORST, line.score());
    }

    @Override
    public String verdict() {
        return line.verdict();
    }
}
