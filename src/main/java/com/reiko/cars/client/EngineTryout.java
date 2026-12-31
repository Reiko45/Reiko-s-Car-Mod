package com.reiko.cars.client;

import com.reiko.cars.sound.EngineVoice;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** An engine that isn't there, revved up once, to hear what it'd sound like: from a bench where some part of it's being made. */
public final class EngineTryout implements EngineLayer.Source {
    /** When it starts going up, when it's all the way there, when the pedal's let go, when it's back down, and when it's over, in ticks. */
    private static final float[] WHEN = {8.0F, 42.0F, 50.0F, 82.0F, 92.0F};
    @Nullable
    private static EngineTryout now;

    private final EngineVoice voice;
    private final Vec3 at;
    private final float loudness;
    @Nullable
    private EngineVoices.Loops loops;
    private int age;
    private boolean stopped;

    private EngineTryout(EngineVoice voice, float loudness, Vec3 at) {
        this.voice = voice;
        this.loudness = loudness;
        this.at = at;
    }

    /** Has {@code voice} heard from {@code at}, as soon as it's been made; anything that was being tried out before stops. */
    public static void start(EngineVoice voice, float loudness, Vec3 at) {
        stop();
        now = new EngineTryout(voice, loudness, at);
    }

    public static void stop() {
        if (now != null) {
            now.stopped = true;
            now = null;
        }
    }

    /** Whether there's one going, or on its way; and what it's turning at, from 0 ticking over to 1 flat out. */
    public static boolean isGoing() {
        return now != null;
    }

    public static float high() {
        return now == null || now.loops == null ? 0.0F : now.share();
    }

    /** Each tick, from whatever started it. */
    public static void tick() {
        if (now != null) {
            now.step();
        }
    }

    private void step() {
        if (loops == null) {
            loops = EngineVoices.of(voice);
            if (loops != null) {
                for (int i = 0; i <= loops.revs.length; i++) {
                    Minecraft.getInstance().getSoundManager().play(new EngineLayer(this, loops, i, 24.0));
                }
            }
            return;
        }
        EngineVoices.of(voice); // (it's still wanted)
        if (++age > WHEN[4]) {
            stop();
        }
    }

    private float share() {
        return age < WHEN[2] ? Mth.square(Mth.clamp((age - WHEN[0]) / (WHEN[1] - WHEN[0]), 0.0F, 1.0F)) : (float) Math.pow(1.0F - Mth.clamp((age - WHEN[2]) / (WHEN[3] - WHEN[2]), 0.0F, 1.0F), 1.4);
    }

    private double rpm() {
        return Mth.lerp(share(), voice.idle(), voice.redline() * 0.97);
    }

    @Override
    public boolean isDone() {
        return stopped;
    }

    @Override
    public double[] place() {
        return new double[] {at.x, at.y, at.z};
    }

    @Override
    public float volume(EngineLayer layer) {
        boolean pulls = age > WHEN[0] && age < WHEN[2];
        double over = age < WHEN[2] ? 0.0 : Mth.clamp((share() - 0.18) / 0.35, 0.0, 1.0);
        double loud = Math.min(1.0, 0.5 * Math.pow(loudness, 0.8)) * (0.42 + 0.58 * Math.pow(share(), 0.8)) * (pulls ? 1.0 : 0.62) * Mth.clamp((WHEN[4] - age) / 10.0F, 0.0F, 1.0F) * Math.min(1.0F, age / 5.0F)
                * CarsClientConfig.engineVolume();
        return (float) (layer.index == loops.revs.length ? loud * over * (0.45 + 0.9 * voice.open()) : loud * EngineVoice.share(loops.revs, layer.index, rpm()) * (1.0 - 0.5 * over));
    }

    @Override
    public float pitch(EngineLayer layer) {
        return (float) Mth.clamp(rpm() / (layer.index == loops.revs.length ? voice.redline() * 0.62 : loops.revs[layer.index]), 0.5, 2.0);
    }
}
