package com.reiko.cars.client.custom;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wild.Tracks;
import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** The noises that go on for as long as a car's wilder parts are at work: its tracks clattering, water going by, and its jet. */
public final class WildSound extends AbstractTickableSoundInstance {
    /** One of them: what it sounds like, and how loud and how high it is now. */
    private enum Noise {
        TRACKS(ModSounds.TRACKS) {
            @Override
            float loud(CustomCar car) {
                return Tracks.any(car.build()) ? (float) Math.min(1.0, runs(car) * 6.0) * 0.7F : 0.0F;
            }

            @Override
            float high(CustomCar car) {
                return 0.6F + (float) Math.min(1.1, runs(car) * 1.5);
            }

            /** How fast the quicker of its tracks goes round, in blocks a tick. */
            private double runs(CustomCar car) {
                return Math.max(Math.abs(car.trackRun(0, 1.0F) - car.trackRun(0, 0.0F)), Math.abs(car.trackRun(1, 1.0F) - car.trackRun(1, 0.0F))) / 16.0;
            }
        },
        WASH(ModSounds.WASH) {
            @Override
            float loud(CustomCar car) {
                return car.afloat().isAfloat() ? 0.12F + (float) Math.min(0.8, Math.abs(car.displaySpeed()) * 1.6) : 0.0F;
            }

            @Override
            float high(CustomCar car) {
                return 0.8F + (float) Math.min(0.6, Math.abs(car.displaySpeed()) * 0.7);
            }
        },
        WHINE(ModSounds.JET_WHINE) {
            @Override
            float loud(CustomCar car) {
                return pulses(car) ? 0.0F : car.jet().spool(1.0F) * 0.55F;
            }

            @Override
            float high(CustomCar car) {
                return 0.5F + 0.75F * car.jet().spool(1.0F) + 0.12F * car.jet().push(1.0F);
            }
        },
        ROAR(ModSounds.JET_ROAR) {
            @Override
            float loud(CustomCar car) {
                return pulses(car) ? 0.0F : (0.12F * car.jet().spool(1.0F) + 0.95F * car.jet().push(1.0F)) * noisy(car);
            }

            @Override
            float high(CustomCar car) {
                return 0.72F + 0.32F * car.jet().push(1.0F);
            }
        },
        BUZZ(ModSounds.JET_PULSE) {
            @Override
            float loud(CustomCar car) {
                return pulses(car) ? 0.3F * car.jet().spool(1.0F) + 0.6F * car.jet().push(1.0F) : 0.0F;
            }

            @Override
            float high(CustomCar car) {
                return 0.8F + 0.25F * car.jet().push(1.0F);
            }
        };

        private final Supplier<SoundEvent> sound;

        Noise(Supplier<SoundEvent> sound) {
            this.sound = sound;
        }

        abstract float loud(CustomCar car);

        abstract float high(CustomCar car);

        static boolean pulses(CustomCar car) {
            return car.build().has(PartSlot.JET, "jet_pulse");
        }

        static float noisy(CustomCar car) {
            CustomPart jet = car.build().part(PartSlot.JET);
            return jet == null ? 1.0F : jet.stat("loud", 1.0F);
        }
    }

    private static final Map<CustomCar, Map<Noise, WildSound>> PLAYING = new WeakHashMap<>();

    private final CustomCar car;
    private final Noise noise;
    private int quiet;

    private WildSound(CustomCar car, Noise noise) {
        super(noise.sound.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.noise = noise;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.pitch = noise.high(car);
        this.x = car.getX();
        this.y = car.getY();
        this.z = car.getZ();
    }

    /** Starts whichever of them ought to be heard from the cars nearby. Once in a few ticks. */
    public static void start(Minecraft minecraft) {
        if (minecraft.level == null || minecraft.player == null) {
            PLAYING.clear();
            return;
        }
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (!(entity instanceof CustomCar car) || car.isSilent() || car.distanceToSqr(minecraft.player) > 96.0 * 96.0) {
                continue;
            }
            for (Noise noise : Noise.values()) {
                if (noise.loud(car) <= 0.02F) {
                    continue;
                }
                Map<Noise, WildSound> own = PLAYING.computeIfAbsent(car, key -> new EnumMap<>(Noise.class));
                WildSound playing = own.get(noise);
                if (playing == null || playing.isStopped() || !minecraft.getSoundManager().isActive(playing)) {
                    WildSound fresh = new WildSound(car, noise);
                    own.put(noise, fresh);
                    minecraft.getSoundManager().play(fresh);
                }
            }
        }
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        float loud = car.isRemoved() ? 0.0F : noise.loud(car);
        quiet = loud <= 0.01F ? quiet + 1 : 0;
        if (car.isRemoved() || quiet > 20) {
            stop();
            return;
        }
        x = car.getX();
        y = car.getY();
        z = car.getZ();
        volume = Mth.lerp(0.35F, volume, loud);
        pitch = Mth.lerp(0.35F, pitch, noise.high(car));
    }
}
