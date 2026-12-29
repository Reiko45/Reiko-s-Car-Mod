package com.reiko.cars.client.sheet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The noise of a tool going along the metal, for as long as it is: higher the quicker it goes. */
final class SheetSound extends AbstractTickableSoundInstance {
    private final float base;
    /** How fast it's going, against how fast it should. */
    float pace;
    private boolean over;

    private SheetSound(SoundEvent sound, BlockPos at, float base) {
        super(sound, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.base = base;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.02F;
        this.pitch = base;
        Vec3 middle = Vec3.atCenterOf(at);
        this.x = middle.x;
        this.y = middle.y + 0.5;
        this.z = middle.z;
    }

    static SheetSound start(SoundEvent sound, BlockPos at, float base) {
        SheetSound noise = new SheetSound(sound, at, base);
        Minecraft.getInstance().getSoundManager().play(noise);
        return noise;
    }

    void end() {
        over = true;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (over && volume <= 0.03F || !(Minecraft.getInstance().screen instanceof SheetBenchScreen)) {
            stop();
            return;
        }
        volume = Mth.approach(volume, over ? 0.0F : Math.min(0.7F, 0.08F + pace * 0.5F), 0.18F);
        pitch = base * Mth.clamp(0.75F + 0.25F * pace, 0.7F, 1.4F);
    }
}
