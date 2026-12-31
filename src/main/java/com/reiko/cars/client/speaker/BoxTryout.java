package com.reiko.cars.client.speaker;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.sound.Amplified;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxTone;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A few bars of bass through a box that's only been drawn up yet, to hear what it'd be like: there's a tune that goes up and down over everything it can play, and then one long
 * note that slides all the way down. It's made out of nothing, and it goes through the same as the music in a car does (see {@link Amplified}).
 */
final class BoxTryout extends AbstractTickableSoundInstance {
    static final int RATE = 44_100;
    /** How long a beat is, in seconds, and what's played on each half of one: in hertz, or 0 to rest, or -1 to hold on to the last. */
    private static final float BEAT = 0.46F;
    private static final float[] TUNE = {41.2F, -1, 0, 41.2F, 49.0F, -1, 55.0F, 0, 32.7F, -1, -1, 0, 36.7F, 41.2F, 61.7F, 73.4F, 41.2F, -1, 0, 82.4F, 55.0F, -1, 49.0F, 0};
    /** The long one: how long it is, and from where to where it goes. */
    private static final float SLIDE = 2.6F;
    private static final float FROM = 98.0F;
    private static final float TO = 20.0F;
    private static final float SECONDS = TUNE.length * BEAT / 2.0F + SLIDE + 0.2F;

    @Nullable
    private static BoxTryout now;

    private final BoxTone tone;
    private final float loud;
    /** When the first of it was asked for, in milliseconds; 0 until then. */
    private volatile long began;

    private BoxTryout(BoxDesign design, Vec3 at) {
        super(ModSounds.SPEAKER_TONE.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        tone = design.tone(0.0F);
        // (Between the quietest of them and the loudest there's more than anybody's speakers have room for: half as much is still plenty to tell them apart by.)
        loud = Mth.clamp(0.3F + (design.tuning().loud(50) - 112.0F) * 0.022F, 0.22F, 1.0F);
        x = at.x;
        y = at.y;
        z = at.z;
        looping = false;
        delay = 0;
        volume = loud * CarsClientConfig.bassVolume();
    }

    /** Has {@code design} heard from {@code at}. Whatever was being tried out before stops. */
    static void start(BoxDesign design, Vec3 at) {
        end();
        now = new BoxTryout(design, at);
        Minecraft.getInstance().getSoundManager().play(now);
    }

    static void end() {
        if (now != null) {
            now.stop();
            now = null;
        }
    }

    static boolean isGoing() {
        return now != null;
    }

    /** How far into it things are, in seconds. */
    private static float seconds() {
        return now == null || now.began == 0L ? 0.0F : (Util.getMillis() - now.began) / 1000.0F;
    }

    /** What's being played just now, in hertz; 0 if nothing is. */
    static float hertz() {
        return now == null || now.began == 0L ? 0.0F : hertz(seconds());
    }

    /** How far the cones are out just now, -1 to 1: slower than they'd be, or there'd be nothing to see. */
    static float cone() {
        float hertz = hertz();
        return hertz <= 0.0F ? 0.0F : Mth.sin(seconds() * Mth.TWO_PI * (4.0F + hertz / 12.0F)) * hit(seconds());
    }

    private static float hertz(float at) {
        int half = (int) (at / BEAT * 2.0F);
        if (half < TUNE.length) {
            while (half > 0 && TUNE[half] < 0.0F) {
                half--;
            }
            return Math.max(0.0F, TUNE[half]);
        }
        float along = (at - TUNE.length * BEAT / 2.0F) / SLIDE;
        return along > 1.0F ? 0.0F : FROM * (float) Math.pow(TO / FROM, along);
    }

    /** How hard what's being played is still being played: each note starts with a thump, and dies away a bit. */
    private static float hit(float at) {
        int half = (int) (at / BEAT * 2.0F);
        if (half >= TUNE.length) {
            float into = at - TUNE.length * BEAT / 2.0F;
            return Mth.clamp(into / 0.03F, 0.0F, 1.0F) * Mth.clamp((SLIDE - into) / 0.2F, 0.0F, 1.0F) * 0.9F;
        }
        int from = half;
        while (from > 0 && TUNE[from] < 0.0F) {
            from--;
        }
        int to = half + 1;
        while (to < TUNE.length && TUNE[to] < 0.0F) {
            to++;
        }
        float into = at - from * BEAT / 2.0F;
        float left = to * BEAT / 2.0F - at;
        return TUNE[from] == 0.0F ? 0.0F : Mth.clamp(into / 0.008F, 0.0F, 1.0F) * Mth.clamp(left / 0.05F, 0.0F, 1.0F) * (0.62F + 0.38F * (float) Math.exp(-into / 0.12F));
    }

    /** All of it, played through {@code tone}. */
    static short[] play(BoxTone tone) {
        int samples = (int) (SECONDS * RATE);
        short[] bass = new short[samples];
        double[] rest = new double[samples];
        RandomSource random = RandomSource.create(7L);
        double turn = 0.0;
        double was = 0.0;
        for (int i = 0; i < samples; i++) {
            float at = (float) i / RATE;
            float hertz = hertz(at);
            turn += hertz / RATE;
            double wave = Math.sin(2.0 * Math.PI * turn) + 0.3 * Math.sin(4.0 * Math.PI * turn) + 0.12 * Math.sin(6.0 * Math.PI * turn);
            float hit = hertz > 0.0F ? hit(at) : 0.0F;
            float beat = at % BEAT;
            boolean tune = at < TUNE.length * BEAT / 2.0F;
            // (A drum on every beat, which starts high and drops.)
            double drum = tune ? 0.55 * Math.sin(2.0 * Math.PI * (52.0 * beat + 4.6 * (1.0 - Math.exp(-beat / 0.03)))) * Math.exp(-beat / 0.09) : 0.0;
            bass[i] = (short) (32767.0 * Math.clamp(0.5 * wave * hit + drum * 0.6, -1.0, 1.0));
            // Everything that isn't the subwoofer's: the top of the bass, and a hat between the beats.
            double noise = random.nextDouble() * 2.0 - 1.0;
            float off = (at + BEAT / 2.0F) % BEAT;
            double hat = tune ? (noise - was) * Math.exp(-off / 0.02) * 0.2 : 0.0;
            was = noise;
            rest[i] = 0.05 * hit * Math.sin(8.0 * Math.PI * turn) + 0.035 * hit * Math.sin(12.0 * Math.PI * turn) + hat * 0.6 + drum * 0.05;
        }
        short[] out = Amplified.subwoofer(1, RATE, tone).play(bass);
        for (int i = 0; i < samples; i++) {
            float end = Math.min(1.0F, (samples - i) / (0.05F * RATE));
            out[i] = (short) (32767.0 * Math.clamp((out[i] / 32768.0 * 0.85 + rest[i]) * end, -1.0, 1.0));
        }
        return out;
    }

    // ---- as a sound ----

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents events = super.resolve(manager);
        if (events != null) {
            sound = new Sound(sound.getLocation(), ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, true, false, 24);
        }
        return events;
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean looping) {
        return CompletableFuture.supplyAsync(() -> new Made(play(tone)), Util.backgroundExecutor());
    }

    @Override
    public void tick() {
        if (now != this || began != 0L && Util.getMillis() - began > SECONDS * 1000.0F + 200.0F) {
            stop();
            if (now == this) {
                now = null;
            }
        }
    }

    /** What's been made up, a second at a time. */
    private final class Made implements AudioStream {
        private final short[] all;
        private int at;

        private Made(short[] all) {
            this.all = all;
        }

        @Override
        public AudioFormat getFormat() {
            return new AudioFormat(RATE, 16, 1, true, false);
        }

        @Override
        public ByteBuffer read(int size) {
            if (at == 0) {
                began = Util.getMillis();
            }
            int count = Math.min(size / 2, all.length - at);
            ByteBuffer out = org.lwjgl.BufferUtils.createByteBuffer(count * 2);
            out.asShortBuffer().put(all, at, count);
            at += count;
            return out;
        }

        @Override
        public void close() {
        }
    }
}
