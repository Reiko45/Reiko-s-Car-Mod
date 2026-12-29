package com.reiko.cars.client;

import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.SoundBuffer;
import com.reiko.cars.sound.EngineSynth;
import com.reiko.cars.sound.EngineVoice;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.sound.sampled.AudioFormat;
import net.minecraft.Util;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.event.sound.SoundEngineLoadEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Has engines' voices made into sound, off to the side while the game goes on, and keeps them while there's a car about that has one.
 * They're played in place of the ordinary engine sound: an {@link EngineLayer} starts as that, and what it plays is swapped for what was
 * made as soon as it does.
 */
final class EngineVoices {
    /** How long one's kept with nothing using it, in milliseconds. */
    private static final long KEPT = 60_000L;
    private static final AudioFormat FORMAT = new AudioFormat(EngineSynth.RATE, 16, 1, true, false);

    /** A voice as sound: a loop for each of its {@code revs}, and after those, one for slowing down. */
    static final class Loops {
        final double[] revs;
        private final short[][] samples;
        // Both only touched on the thread that sounds are played on.
        private final SoundBuffer[] buffers;
        private int loadedFor;

        private Loops(EngineVoice voice) {
            this.revs = voice.revs();
            this.samples = new short[revs.length + 1][];
            for (int i = 0; i < revs.length; i++) {
                samples[i] = EngineSynth.loop(voice, revs[i]);
            }
            samples[revs.length] = EngineSynth.overrun(voice);
            this.buffers = new SoundBuffer[samples.length];
        }

        private SoundBuffer buffer(int i) {
            int now = engine;
            if (loadedFor != now) { // it's been started again since, and everything it had is gone
                loadedFor = now;
                java.util.Arrays.fill(buffers, null);
            }
            if (buffers[i] == null) {
                ByteBuffer bytes = ByteBuffer.allocateDirect(samples[i].length * 2).order(ByteOrder.nativeOrder());
                bytes.asShortBuffer().put(samples[i]);
                buffers[i] = new SoundBuffer(bytes, FORMAT);
            }
            return buffers[i];
        }
    }

    private static final class Made {
        final CompletableFuture<Loops> loops;
        long used;

        Made(CompletableFuture<Loops> loops) {
            this.loops = loops;
        }
    }

    private static final Map<EngineVoice, Made> MADE = new HashMap<>();
    private static final Queue<Loops> DONE_WITH = new ConcurrentLinkedQueue<>();
    /** Counts how many times the game's started its sound up. */
    private static volatile int engine;

    private EngineVoices() {
    }

    /** {@code voice} as sound, or null while it's still being made. */
    @Nullable
    static Loops of(EngineVoice voice) {
        Made made = MADE.computeIfAbsent(voice, it -> new Made(CompletableFuture.supplyAsync(() -> new Loops(it), Util.backgroundExecutor())));
        made.used = Util.getMillis();
        return made.loops.isDone() && !made.loops.isCompletedExceptionally() ? made.loops.join() : null;
    }

    /** Now and then: forgets the ones nothing's used for a while. */
    static void tidy() {
        long now = Util.getMillis();
        for (Iterator<Made> all = MADE.values().iterator(); all.hasNext();) {
            Made made = all.next();
            if (now - made.used > KEPT && made.loops.isDone()) {
                if (!made.loops.isCompletedExceptionally()) {
                    DONE_WITH.add(made.loops.join());
                }
                all.remove();
            }
        }
    }

    /** (On the thread that sounds are played on.) */
    static void onPlay(PlaySoundSourceEvent event) {
        for (Loops old = DONE_WITH.poll(); old != null; old = DONE_WITH.poll()) {
            for (SoundBuffer buffer : old.buffers) {
                if (buffer != null && old.loadedFor == engine) {
                    buffer.discardAlBuffer();
                }
            }
            java.util.Arrays.fill(old.buffers, null);
        }
        if (event.getSound() instanceof EngineLayer layer) {
            Channel channel = event.getChannel();
            channel.stop();
            channel.attachStaticBuffer(layer.loops.buffer(layer.index));
            channel.play();
        }
    }

    static void onLoad(SoundEngineLoadEvent event) {
        engine++;
    }
}
