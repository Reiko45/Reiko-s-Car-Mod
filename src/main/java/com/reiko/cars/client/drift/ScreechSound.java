package com.reiko.cars.client.drift;

import com.reiko.cars.car.CarEntity;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/** Tires howling as they slide, one loop to a car: louder the harder they're slipping, and higher the faster. It goes quiet by itself. */
final class ScreechSound extends AbstractTickableSoundInstance {
    private final CarEntity car;
    private int quiet;
    private int age;

    ScreechSound(CarEntity car) {
        super(DriftClient.screech(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        this.pitch = 0.9F;
        this.x = car.getX();
        this.y = car.getY();
        this.z = car.getZ();
    }

    @Override
    public boolean canPlaySound() {
        return !car.isSilent();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    /** Whether it's had time to start, if it's going to. */
    boolean isOld() {
        return age > 20 || ++age > 20;
    }

    @Override
    public void tick() {
        age++;
        float slip = car.isRemoved() ? 0.0F : DriftClient.slip(car);
        quiet = slip > 0.02F ? 0 : quiet + 1;
        if (car.isRemoved() || quiet > 30) {
            stop();
            return;
        }
        x = car.getX();
        y = car.getY();
        z = car.getZ();
        boolean soft = car.getBlockStateOn().is(CarEntity.OFF_ROAD);
        float target = (soft ? 0.2F : 0.85F) * (float) Math.sqrt(slip);
        volume += (target - volume) * (target > volume ? 0.45F : 0.3F);
        float high = (soft ? 0.6F : 0.82F) + 0.3F * (float) Mth.clamp(car.groundSpeed() / 1.1, 0.0, 1.0) + (car.isBurningRubber() ? 0.12F : 0.0F);
        pitch += (high - pitch) * 0.2F;
    }
}
