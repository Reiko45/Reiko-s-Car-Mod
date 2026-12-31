package com.reiko.cars.client.glass;

import java.util.function.DoubleSupplier;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The noise somebody's work at a bench makes, for as long as they're at it. */
public final class BenchSound extends AbstractTickableSoundInstance {
    private final DoubleSupplier loud;
    private final DoubleSupplier high;

    /** One at {@code at}, as loud as {@code loud} says (less than 0: that's the end of it) and as high as {@code high}. */
    public BenchSound(SoundEvent sound, Vec3 at, DoubleSupplier loud, DoubleSupplier high) {
        super(sound, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.loud = loud;
        this.high = high;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.x = at.x;
        this.y = at.y;
        this.z = at.z;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        double want = loud.getAsDouble();
        if (want < 0.0) {
            stop();
            return;
        }
        volume = Mth.approach(volume, (float) want, 0.16F);
        pitch = (float) high.getAsDouble();
    }
}
