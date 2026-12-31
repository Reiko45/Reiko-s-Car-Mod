package com.reiko.cars.client;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.SoundSystem;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.sound.Amplified;
import com.reiko.cars.sound.Beat;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ShortBuffer;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import org.jetbrains.annotations.Nullable;

/**
 * A car radio's track (or disc), following the car, started {@code offset} seconds in so it's in step with the
 * broadcast. Riders hear it at the radio's volume; anyone else nearby hears a quarter of that, or half from an
 * open-top car or a bike.
 *
 * <p>Through a sound system ({@link SoundSystem}) it's louder, and heard from further off. Its subwoofer is a sound of its own, played
 * along with this one: doors and glass keep the rest of the music in, but not that.
 */
public final class RadioSound extends AbstractTickableSoundInstance {
    private final CarEntity car;
    private final double offset;
    /** What it's played through, or null for a plain car radio; whether this is only the subwoofer; and how hard the music's hitting. */
    @Nullable
    private final SoundSystem system;
    private final boolean sub;
    final Beat beat = new Beat();
    /** When it was first heard, in game time; below 0 until it has been. */
    private long began = -1L;

    public RadioSound(CarEntity car, SoundEvent sound, double offset, @Nullable SoundSystem system, boolean sub) {
        super(sound, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.car = car;
        this.offset = Math.max(0.0, offset);
        this.system = system;
        this.sub = sub;
        this.looping = false;
        this.delay = 0;
        this.x = car.getX();
        this.y = car.getY();
        this.z = car.getZ();
        this.volume = level();
    }

    private float level() {
        int state = car.radioState();
        float volume = CarRadio.volume(state) / (float) CarRadio.MAX_VOLUME;
        Minecraft minecraft = Minecraft.getInstance();
        boolean rider = minecraft.player != null && minecraft.player.getVehicle() == car;
        float open = car instanceof CustomCar custom ? custom.trunkOpen(1.0F) : 0.0F;
        if (sub) {
            return volume * CarRadio.bass(state) / CarRadio.MAX_VOLUME * (float) system.low() * CarsClientConfig.bassVolume()
                    * (rider ? 1.0F : car.openTop() ? 0.85F : 0.7F + 0.3F * open);
        }
        return rider ? volume : volume * Math.max(car.openTop() ? 0.5F : 0.25F, 0.9F * open);
    }

    /** (Heard from as far off as what it's played through carries.) */
    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents events = super.resolve(manager);
        if (events != null && system != null) {
            sound = new Sound(sound.getLocation(), ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, true, false, (int) reach(system, sub));
        }
        return events;
    }

    /** How far off {@code system}, or only its {@code sub}, is heard on this server. */
    static double reach(SoundSystem system, boolean sub) {
        return Math.min(com.reiko.cars.config.CarsConfig.get(com.reiko.cars.config.CarsConfig.SOUND_REACH), sub ? system.bassReach() : system.highReach());
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    /** The track's stream, wound on to where the broadcast is. (Only streamed sounds can start part way in.) */
    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean looping) {
        CompletableFuture<AudioStream> stream = buffers.getStream(sound.getPath(), false);
        if (offset >= 0.05) {
            stream = stream.thenApplyAsync(audio -> new SkippingStream(audio, offset).wound(), net.minecraft.Util.nonCriticalIoPool());
        }
        return system == null ? stream : stream.thenApply(audio -> new SystemStream(audio, system, sub ? null : beat));
    }

    @Override
    public void tick() {
        if (car.isRemoved()) {
            stop();
            return;
        }
        x = car.getX();
        y = car.getY() + 0.8;
        z = car.getZ();
        volume = level();
        if (began < 0L && beat.isGoing()) {
            began = car.level().getGameTime();
        }
    }

    /** How many seconds of it have been heard. */
    double heard(float partialTick) {
        return began < 0L ? -1.0 : (car.level().getGameTime() - began + partialTick) / 20.0;
    }

    /** An audio stream that throws away its first {@code seconds} the first time it's read. */
    private static final class SkippingStream implements AudioStream {
        private final AudioStream inner;
        private long skip;

        SkippingStream(AudioStream inner, double seconds) {
            this.inner = inner;
            AudioFormat format = inner.getFormat();
            this.skip = (long) (seconds * format.getSampleRate()) * format.getFrameSize();
        }

        /** Winds on to a second before where it's to start. (Here, and not while everything else that's playing waits for it.) */
        SkippingStream wound() {
            long second = (long) inner.getFormat().getSampleRate() * inner.getFormat().getFrameSize();
            try {
                while (skip > second * 2) {
                    ByteBuffer discard = inner.read((int) Math.min(skip - second, 1 << 16));
                    if (discard == null || !discard.hasRemaining()) {
                        break;
                    }
                    skip -= discard.remaining();
                }
            } catch (IOException e) {
                // (It'll say so again when it's read.)
            }
            return this;
        }

        @Override
        public AudioFormat getFormat() {
            return inner.getFormat();
        }

        @Override
        public ByteBuffer read(int size) throws IOException {
            while (skip > 0) {
                ByteBuffer discard = inner.read((int) Math.min(skip, 1 << 16));
                if (discard == null || !discard.hasRemaining()) {
                    skip = 0;
                    return discard;
                }
                skip -= discard.remaining();
                if (skip < 0) {
                    // read past the mark: hand back the rest of this chunk, from the right sample
                    long keep = -skip;
                    skip = 0;
                    ByteBuffer rest = discard.slice((int) (discard.remaining() - keep), (int) keep);
                    ByteBuffer copy = org.lwjgl.BufferUtils.createByteBuffer(rest.remaining());
                    copy.put(rest).flip();
                    return copy;
                }
            }
            return inner.read(size);
        }

        @Override
        public void close() throws IOException {
            inner.close();
        }
    }

    /** The music on its way through a sound system: see {@link Amplified}. */
    private static final class SystemStream implements AudioStream {
        private final AudioStream inner;
        private final Amplified amplified;
        private final AudioFormat format;

        /** With a {@code beat} to keep, what its speakers play; without, what its subwoofer does. */
        SystemStream(AudioStream inner, SoundSystem system, @Nullable Beat beat) {
            this.inner = inner;
            AudioFormat in = inner.getFormat();
            this.amplified = beat == null ? Amplified.subwoofer(in.getChannels(), in.getSampleRate(), system.tone())
                    : Amplified.speakers(in.getChannels(), in.getSampleRate(), Math.max(1.0, system.high()), beat);
            this.format = beat == null ? new AudioFormat(in.getSampleRate(), 16, 1, true, in.isBigEndian()) : in;
        }

        @Override
        public AudioFormat getFormat() {
            return format;
        }

        @Override
        public ByteBuffer read(int size) throws IOException {
            ByteBuffer read = inner.read(size * inner.getFormat().getChannels() / format.getChannels());
            if (read == null || !read.hasRemaining()) {
                return read;
            }
            ShortBuffer samples = read.order(java.nio.ByteOrder.nativeOrder()).asShortBuffer();
            short[] in = new short[samples.remaining()];
            samples.get(in);
            short[] out = amplified.play(in);
            ByteBuffer played = org.lwjgl.BufferUtils.createByteBuffer(out.length * 2);
            played.asShortBuffer().put(out);
            return played;
        }

        @Override
        public void close() throws IOException {
            inner.close();
        }
    }
}
