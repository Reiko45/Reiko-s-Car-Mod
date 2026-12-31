package com.reiko.cars.dev;

import com.reiko.cars.bikeparts.BarsWork;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.TankWork;
import com.reiko.cars.bikeparts.BarsDesign;
import java.io.ByteArrayOutputStream;
import java.util.Random;

/** DEV ONLY: somebody at a Motorcycle Bench who watches what they're doing, for pictures and for tests. */
public final class SteadyHand {
    private final Random random;
    /** How unsteady it is: 0 for not at all, 1 for somebody who's never done it before. */
    private final float shaky;
    private float off;

    public SteadyHand(long seed, float shaky) {
        this.random = new Random(seed);
        this.shaky = shaky;
        this.off = (float) random.nextGaussian() * shaky * 4.0F;
    }

    /** What to do next, as {@link BikeWork#step} takes it. */
    public int next(BikeWork work, BikePartDesign design) {
        return work instanceof TankWork tank ? tank(tank) : bars((BarsWork) work, (BarsDesign) design);
    }

    private float about(float where, float by) {
        return where + (float) random.nextGaussian() * shaky * by;
    }

    private int tank(TankWork work) {
        switch (work.stage()) {
            case 0 -> {
                int worst = 0;
                for (int i = 1; i < TankWork.ACROSS; i++) {
                    worst = work.wants(i) - work.deep(i) > work.wants(worst) - work.deep(worst) ? i : worst;
                }
                float to = about((worst + 0.5F) / TankWork.ACROSS, 0.03F);
                return BikeWork.input(Math.abs(work.at() - to) < 0.03F + shaky * 0.05F, to);
            }
            case 1 -> {
                for (int i = 0; i < TankWork.SEAM; i++) {
                    if (work.bead(i) < 1.0F && !work.isHole(i)) {
                        float to = about((i + 0.5F) / TankWork.SEAM, 0.02F);
                        return BikeWork.input(Math.abs(work.at() - to) < 0.02F + shaky * 0.03F, to);
                    }
                }
                return BikeWork.input(false, 1.0F);
            }
            default -> {
                for (TankWork.Leak leak : work.leaks()) {
                    if (leak.closed() < 1.0F) {
                        return BikeWork.input(true, leak.at);
                    }
                }
                return BikeWork.input(false, 0.5F);
            }
        }
    }

    private int bars(BarsWork work, BarsDesign design) {
        if (work.stage() == 0) {
            float left = work.mark(Math.min(BarsWork.BENDS - 1, work.bent())) / (1.0F - design.metal().springs) + off - work.pulled();
            if (left <= 0.2F) {
                off = (float) random.nextGaussian() * shaky * 4.0F;
                return BikeWork.input(false, 0.2F);
            }
            return BikeWork.input(true, left > 12.0F ? 0.8F : left > 3.0F ? 0.3F : 0.05F);
        }
        return BikeWork.input(true, about(work.middle(work.along() + 0.012F), 0.06F));
    }

    /** All that it'd do to make {@code design}, a byte a step. */
    public static byte[] making(BikePartDesign design, long seed, float shaky) {
        SteadyHand hand = new SteadyHand(seed, shaky);
        BikeWork work = design.work();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (!work.isOver()) {
            int input = hand.next(work, design);
            out.write(input);
            work.step(input);
        }
        return out.toByteArray();
    }
}
