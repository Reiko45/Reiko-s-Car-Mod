package com.reiko.cars.client.brakes;

import com.reiko.cars.custom.CustomCar;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/** A noise a car's brakes make for as long as they're made to: pads that have had enough, or a disc that isn't flat. */
final class BrakeSound extends AbstractTickableSoundInstance {
    private final CustomCar car;
    private final ToDoubleFunction<CustomCar> loud;
    private int quiet;
    private int age;

    BrakeSound(SoundEvent sound, CustomCar car, ToDoubleFunction<CustomCar> loud) {
        super(sound, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.loud = loud;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        move();
    }

    private void move() {
        x = car.getX();
        y = car.getY() + 0.3;
        z = car.getZ();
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
        double want = car.isRemoved() ? 0.0 : loud.applyAsDouble(car);
        quiet = want > 0.01 ? 0 : quiet + 1;
        if (car.isRemoved() || quiet > 20) {
            stop();
            return;
        }
        volume = Mth.approach(volume, (float) want, 0.08F);
        // (A disc that isn't flat knocks once a turn.)
        pitch = (float) Mth.clamp(0.6 + 0.7 * Math.abs(car.displaySpeed()), 0.6, 1.4);
        move();
    }
}
