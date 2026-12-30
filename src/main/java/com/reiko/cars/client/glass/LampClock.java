package com.reiko.cars.client.glass;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.glass.LampState;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Keeps time for the lights people have built themselves: how long each car's have been on, and whatever else they do something about. */
public final class LampClock {
    private static final Map<CarEntity, LampClock> OF = new WeakHashMap<>();
    /** How long they stay on, once they've come on because somebody unlocked it, in ticks. */
    private static final int WELCOME = 50;
    /** How much pace a car loses in a tick, in blocks, before it must be the brakes. */
    private static final double BRAKING = 0.009;
    /** How long brake lights stay on once it's standing still. */
    private static final int HELD = 60;

    private long tick = Long.MIN_VALUE;
    private boolean on;
    private long switched = Long.MIN_VALUE / 2;
    private boolean flashed;
    private long welcome = Long.MIN_VALUE;
    private double pace;
    /** When its brakes went on, and until when they are. */
    private long braked;
    private long brakes = Long.MIN_VALUE;

    private LampClock() {
    }

    /** How {@code car}'s are right now. */
    public static LampState of(CustomCar car, float partialTick) {
        LampClock clock = OF.computeIfAbsent(car, it -> new LampClock());
        long now = car.level().getGameTime();
        if (clock.tick != now) {
            clock.tick(car, now);
        }
        boolean alarm = car.alarmOn();
        return new LampState(clock.on, Math.min(1.0E5F, now - clock.switched + partialTick), blink(car, true, partialTick), blink(car, false, partialTick),
                now < clock.brakes ? now - clock.braked + partialTick : -1.0F, car.isEngineRunning() && car.displaySpeed() < -0.02,
                alarm && CarSignals.blinkOn(car) || !alarm && car.lightsFlashing() && now >= clock.welcome, isCalm());
    }

    /** Whether whoever's looking would rather nothing flickered. */
    static boolean isCalm() {
        return CarsClientConfig.calmFlashers() || Minecraft.getInstance().options.hideLightningFlash().get();
    }

    private void tick(CustomCar car, long now) {
        boolean first = tick == Long.MIN_VALUE || now - tick > 100L || now < tick;
        boolean flash = car.lightsFlashing() && !car.alarmOn();
        if (flash && !flashed && !car.isEngineRunning() && now >= welcome) {
            int takes = Math.max(takes(car, PartSlot.HEADLIGHTS), takes(car, PartSlot.TAILLIGHTS));
            welcome = takes == 0 ? welcome : now + takes + WELCOME;
        }
        flashed = flash;
        boolean lit = car.isEngineRunning() || now < welcome;
        if (first) {
            on = lit; // (it's only just come into sight: that's not when they came on)
            switched = now - 100_000L;
        } else if (lit != on) {
            on = lit;
            switched = now;
        }
        double at = car.displaySpeed();
        boolean slowing = car.isBraking() || !first && Math.abs(at) > 0.02 && Math.abs(pace) - Math.abs(at) > BRAKING;
        boolean held = now < brakes && Math.abs(at) <= 0.02 && now - braked < HELD + 40L;
        if (slowing || held) {
            if (now >= brakes) {
                braked = now;
            }
            brakes = Math.max(brakes, now + (slowing ? 6L : 2L));
        }
        pace = at;
        tick = now;
    }

    private static int takes(CustomCar car, PartSlot slot) {
        CustomPart part = car.build().part(slot);
        return part != null && part.design() instanceof LampDesign own ? own.takes() : 0;
    }

    private static float blink(CustomCar car, boolean left, float partialTick) {
        return CarSignals.blinking(car, left) ? Math.floorMod(car.level().getGameTime() + car.getId(), 2 * CarSignals.BLINK) + partialTick : -1.0F;
    }

    /** What's drawn over a lamp for how it's lit: its color, and how much of that there is as how solid it is. */
    public static int shine(LampDesign design, int tag, LampState now) {
        float bright = design.lit(tag, now);
        return bright <= 0.004F ? 0 : Math.min(255, Math.round(bright * 255.0F)) << 24 | hot(design.shine(tag, now), bright);
    }

    /** What color it is on a screen, where nothing's drawn over anything. */
    public static int color(LampDesign design, int tag, LampState now) {
        float bright = design.lit(tag, now);
        int dull = design.dull(tag);
        return 0xFF000000 | (bright <= 0.0F ? dull : mix(dull, hot(design.shine(tag, now), bright), bright));
    }

    /** Nearer white the brighter it is, as anything that shines looks. */
    private static int hot(int rgb, float bright) {
        return mix(rgb, 0xFFFFFF, 0.16F * bright);
    }

    static int mix(int a, int b, float much) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out |= Mth.clamp(Math.round(Mth.lerp(much, a >> shift & 255, b >> shift & 255)), 0, 255) << shift;
        }
        return out;
    }
}
