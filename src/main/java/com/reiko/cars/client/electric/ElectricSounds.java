package com.reiko.cars.client.electric;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.electric.ElectricDrive;
import com.reiko.cars.electric.HybridStats;
import com.reiko.cars.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/**
 * The half of a car that isn't its engine, as far as {@link com.reiko.cars.client.EngineSound} goes: the whine of a hybrid's electric
 * motors, on their own or under its engine; and the little engine droning away in the back of an electric car that has one to charge it.
 */
public final class ElectricSounds {
    private static final double FARTHEST = 48.0;
    private static final Map<CustomCar, Loop> PLAYING = new HashMap<>();

    private ElectricSounds() {
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final CustomCar car;
        private final boolean droning;
        private float level;
        private int quiet;

        private Loop(CustomCar car, boolean droning) {
            super(droning ? ModSounds.ENGINE.get() : ModSounds.ELECTRIC_MOTOR.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.car = car;
            this.droning = droning;
            this.looping = true;
            this.delay = 0;
            this.volume = 0.0F;
            this.x = car.getX();
            this.y = car.getY();
            this.z = car.getZ();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            if (car.isRemoved()) {
                stop();
                return;
            }
            x = car.getX();
            y = car.getY();
            z = car.getZ();
            ElectricDrive drive = car.electricDrive();
            boolean on = car.isEngineRunning() && !car.isSilent() && (droning ? drive.isExtending() : drive.isElectrified());
            level += ((on ? 1.0F : 0.0F) - level) * (on ? 0.12F : 0.2F);
            quiet = on ? 0 : quiet + 1;
            if (quiet > 60) {
                stop();
                return;
            }
            float loud = CarsClientConfig.engineVolume() * level;
            if (droning) {
                HybridStats hybrid = drive.stats();
                boolean turbine = hybrid != null && hybrid.makes > 30.0;
                volume = loud * (turbine ? 0.26F : 0.3F);
                pitch = turbine ? 1.9F : 0.95F;
            } else {
                // (As fast as it's going, whichever's pushing: they're geared to the wheels.)
                float pace = (float) Mth.clamp(Math.abs(car.displaySpeed()) / 0.9, 0.0, 1.2);
                float works = Math.abs(drive.power());
                volume = loud * Math.min(1.0F, pace * 8.0F) * (0.05F + 0.34F * works + 0.12F * pace);
                pitch = 0.6F + 1.15F * pace + (drive.power() < 0.0F ? -0.06F : 0.0F);
            }
        }
    }

    /** Every client tick. */
    public static void tick(Minecraft minecraft) {
        if (minecraft.level.getGameTime() % 5 != 0) {
            return;
        }
        SoundManager sounds = minecraft.getSoundManager();
        PLAYING.values().removeIf(Loop::isStopped);
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(FARTHEST), CustomCar::isEngineRunning)) {
            HybridStats hybrid = car.electricDrive().stats();
            if (hybrid == null || hybrid.isExtended() && !car.electricDrive().isExtending()) {
                continue;
            }
            Loop loop = PLAYING.get(car);
            if (loop == null || loop.droning != hybrid.isExtended() || !sounds.isActive(loop)) {
                if (loop != null) {
                    sounds.stop(loop);
                }
                Loop fresh = new Loop(car, hybrid.isExtended());
                PLAYING.put(car, fresh);
                sounds.play(fresh);
            }
        }
    }
}
