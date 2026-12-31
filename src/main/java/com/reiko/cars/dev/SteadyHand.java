package com.reiko.cars.dev;

import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.BarsWork;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.SaddleWork;
import com.reiko.cars.bikeparts.SkinWork;
import com.reiko.cars.bikeparts.TailDesign;
import com.reiko.cars.bikeparts.TankDesign.Metal;
import com.reiko.cars.bikeparts.TankWork;
import java.io.ByteArrayOutputStream;
import java.util.Random;

/** DEV ONLY: somebody at a Motorcycle Bench who watches what they're doing, for pictures and for tests. */
public final class SteadyHand {
    private final Random random;
    /** How unsteady it is: 0 for not at all, 1 for somebody who's never done it before. */
    private final float shaky;
    private float off;
    private int waited;

    public SteadyHand(long seed, float shaky) {
        this.random = new Random(seed);
        this.shaky = shaky;
        this.off = (float) random.nextGaussian() * shaky * 4.0F;
    }

    /** What to do next, as {@link BikeWork#step} takes it. */
    public int next(BikeWork work, BikePartDesign design) {
        return work instanceof TankWork tank ? tank(tank) : work instanceof SkinWork skin ? skin(skin, design instanceof FairingDesign of ? of.metal() : ((TailDesign) design).metal())
                : work instanceof SaddleWork saddle ? saddle(saddle) : bars((BarsWork) work, (BarsDesign) design);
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

    private int skin(SkinWork work, Metal metal) {
        switch (work.stage()) {
            case SkinWork.WHEEL -> {
                // Whichever way to push it does the most good; and if none does, over to where it's still the flattest, with the wheels open.
                float best = 0.004F;
                float minds = 3.0F / (1.0F + 0.1F * waited); // (it can't wait for ever)
                float to = -1.0F;
                for (int i = 0; i <= 24; i++) {
                    float hand = i / 24.0F;
                    float far = Math.abs(SkinWork.under(hand) - SkinWork.under(work.at())) * 0.4F;
                    if (far < 0.5F) {
                        continue;
                    }
                    float good = 0.0F;
                    int hops = Math.max(1, (int) Math.ceil(far));
                    for (int place = 0; place < SkinWork.ACROSS; place++) {
                        float adds = 0.0F;
                        for (int n = 1; n <= hops; n++) {
                            float off = (place - SkinWork.under(work.at() + (hand - work.at()) * 0.4F * n / hops)) / 1.5F;
                            adds += 0.31F * metal.gives * Math.min(far, 5.0F) / hops * (float) Math.exp(-off * off);
                        }
                        float left = work.wants(place) - work.round(place);
                        // (What's round enough already can take a little more.)
                        float need = Math.max(0.0F, left - 0.03F);
                        good += Math.min(adds, need) - minds * (Math.max(0.0F, adds - left - 0.06F) - Math.max(0.0F, -left - 0.06F)) - 0.1F * Math.max(0.0F, adds - need);
                    }
                    if (good > best) {
                        best = good;
                        to = hand;
                    }
                }
                waited = to >= 0.0F ? Math.max(0, waited - 1) : waited + 1;
                if (to >= 0.0F) {
                    return BikeWork.input(true, about(to, 0.05F));
                }
                int worst = 0;
                for (int i = 1; i < SkinWork.ACROSS; i++) {
                    worst = work.wants(i) - work.round(i) > work.wants(worst) - work.round(worst) ? i : worst;
                }
                // (From a bit to one side of it, to roll over it from there.)
                float side = work.steps() / 12 % 2 == 0 ? -0.09F : 0.09F;
                return BikeWork.input(false, Math.clamp((worst + 0.5F + SkinWork.PAST) / (SkinWork.ACROSS + 2.0F * SkinWork.PAST) + side, 0.0F, 1.0F));
            }
            case SkinWork.SNIPS -> {
                return BikeWork.input(work.isOpen() && work.steps() % 6 == 0, about(work.line(Math.min(SkinWork.BITES, work.bites() + 1)), 0.05F));
            }
            case SkinWork.HEAT -> {
                int cold = 0;
                for (int i = 1; i < SkinWork.PANE; i++) {
                    cold = work.warm(i) < work.warm(cold) ? i : cold;
                }
                int here = Math.clamp((int) (work.at() * SkinWork.PANE), 0, SkinWork.PANE - 1);
                return BikeWork.input(work.warm(here) < 0.82F + shaky * 0.15F, about((cold + 0.5F) / SkinWork.PANE, 0.03F));
            }
            default -> {
                boolean on = work.turned() + work.speed() * 0.5F < SkinWork.QUARTER + off;
                if (!on) {
                    off = (float) random.nextGaussian() * shaky * 7.0F;
                }
                return BikeWork.input(on, 0.5F);
            }
        }
    }

    private int saddle(SaddleWork work) {
        switch (work.stage()) {
            case SaddleWork.GRIND -> {
                int worst = 0;
                for (int i = 1; i < SaddleWork.ACROSS; i++) {
                    worst = work.high(i) - work.wants(i) > work.high(worst) - work.wants(worst) ? i : worst;
                }
                float to = about((worst + 0.5F) / SaddleWork.ACROSS, 0.02F);
                return BikeWork.input(Math.abs(work.at() - to) < 0.02F + shaky * 0.04F && work.high(worst) > work.wants(worst) + 0.03F, to);
            }
            case SaddleWork.SEW -> {
                return BikeWork.input(work.speed() < 1.2F, about(work.path(Math.min(SaddleWork.SEAM, work.sewn() + work.speed() * 3.0F)), 0.09F));
            }
            default -> {
                float good = about((SaddleWork.SNUG + SaddleWork.TIGHT) / 2.0F, 0.02F);
                return BikeWork.input(work.isReady() && Math.abs(work.pull() - good) < 0.05F && work.steps() % 2 == 0, about(good / work.gives(), 0.06F));
            }
        }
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
