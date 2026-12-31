package com.reiko.cars.client;

import com.reiko.cars.registry.ModSounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;

/** One of the loops a custom car's engine is heard as: all of them play at once, and {@link EngineSounds} says how much of each there is. */
final class EngineLayer extends AbstractTickableSoundInstance {
    /** What a set of these are all of: how far on it is, and where. */
    interface Source {
        boolean isDone();

        /** How much there is of {@code layer} just now, and how much higher than it was made it's played. */
        float volume(EngineLayer layer);

        float pitch(EngineLayer layer);

        double[] place();
    }

    private final Source engine;
    final EngineVoices.Loops loops;
    final int index;
    private final int reach;

    EngineLayer(Source engine, EngineVoices.Loops loops, int index, double reach) {
        super(ModSounds.ENGINE.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.engine = engine;
        this.loops = loops;
        this.index = index;
        this.reach = (int) Math.round(reach);
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        stand();
    }

    private void stand() {
        double[] at = engine.place();
        x = at[0];
        y = at[1];
        z = at[2];
    }

    /** (Heard from as far off as this engine is, not as an ordinary one.) */
    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        WeighedSoundEvents events = super.resolve(manager);
        if (events != null) {
            sound = new Sound(sound.getLocation(), ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, false, false, reach);
        }
        return events;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (engine.isDone()) {
            stop();
            return;
        }
        stand();
        volume = engine.volume(this);
        pitch = engine.pitch(this);
    }
}
