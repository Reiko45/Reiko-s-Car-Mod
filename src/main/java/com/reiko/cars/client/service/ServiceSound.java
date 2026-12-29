package com.reiko.cars.client.service;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.service.Symptoms;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

/** What a car that wants servicing sounds like from anywhere near it: a belt that squeals, or brakes with nothing left on their pads. One loop to a car; it goes quiet by itself. */
final class ServiceSound extends AbstractTickableSoundInstance {
    private final CustomCar car;
    private final boolean brakes;
    private int quiet;
    private int age;

    ServiceSound(CustomCar car, boolean brakes) {
        super(brakes ? ModSounds.BRAKE_GRIND.get() : ModSounds.BELT_SQUEAL.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.brakes = brakes;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        this.x = car.getX();
        this.y = car.getY();
        this.z = car.getZ();
    }

    /** How loud a car's belt squeals, 0 to 1: more with it cold, or pulling hard, and all the time once it slips. */
    static float squeal(CustomCar car) {
        Symptoms is = car.symptoms();
        if (!is.squeals || !car.isEngineRunning()) {
            return 0.0F;
        }
        float hard = (float) Math.max(car.revs().pedal(), car.heat() < Symptoms.WARM ? 0.7 : 0.0);
        return is.slips ? 0.55F + 0.45F * hard : 0.12F + 0.5F * hard;
    }

    /** And how loud its brakes grind. (Nobody else's client is told when they're on: it goes by how fast the car's slowing down.) */
    static float grind(CustomCar car) {
        return car.isBraking() && Math.abs(car.displaySpeed()) > 0.03 && car.servicing().thinnest() < 0.08F ? 0.8F : 0.0F;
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
        float target = car.isRemoved() ? 0.0F : brakes ? grind(car) : squeal(car);
        quiet = target > 0.0F ? 0 : quiet + 1;
        if (car.isRemoved() || quiet > 30) {
            stop();
            return;
        }
        x = car.getX();
        y = car.getY();
        z = car.getZ();
        volume += (target * 0.7F - volume) * 0.4F;
        float high = brakes ? 0.8F + (float) Math.min(0.5, Math.abs(car.displaySpeed()) * 0.4) : 0.85F + (float) (0.4 * Math.min(1.0, car.revs().rpm() / 7000.0));
        pitch += (high - pitch) * 0.3F;
    }
}
