package com.reiko.cars.client;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.SoundSystem;
import com.reiko.cars.radio.CarRadio;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** What a big subwoofer does besides being heard: your view shakes, close to it, and there are notes in the air over one that's being shown off. */
public final class Boom {
    private static final double NEAR = 40.0;
    /** How far the view is thrown, in degrees, sitting on the loudest there is. */
    private static final float SHAKE = 0.55F;

    /** How hard each was hitting a tick ago. */
    private static final Map<CustomCar, Float> BEFORE = new WeakHashMap<>();
    /** How hard your view's being shaken, now and a tick ago. */
    private static float shaken;
    private static float shakenO;

    private Boom() {
    }

    /** How hard {@code car}'s subwoofer is hitting, 0 to 1, for its cones to move and its lights to flash. */
    public static float of(CustomCar car, float partialTick) {
        int radio = car.radioState();
        if (!CarRadio.on(radio) || !car.stats().sound.isFitted()) {
            return 0.0F;
        }
        return RadioPlayer.bass(car, partialTick) * (0.35F + 0.65F * CarRadio.volume(radio) / CarRadio.MAX_VOLUME)
                * (car.stats().sound.hasBass() ? CarRadio.bass(radio) / 10.0F * 0.5F + 0.5F : 1.0F);
    }

    /** How bright what lights up in {@code car}'s sound system is: 0.45 to 1 with the music, or 0 if there isn't any. */
    public static float light(CustomCar car, float partialTick) {
        return CarRadio.on(car.radioState()) ? 0.45F + 0.55F * of(car, partialTick) : 0.0F;
    }

    /** Every client tick. */
    static void tick(Minecraft minecraft) {
        float most = 0.0F;
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(NEAR), RadioPlayer::isPlaying)) {
            SoundSystem sound = car.stats().sound;
            if (!sound.hasBass()) {
                continue;
            }
            float hits = of(car, 0.0F);
            float before = BEFORE.getOrDefault(car, 0.0F);
            BEFORE.put(car, hits);
            boolean rider = minecraft.player.getVehicle() == car;
            double feels = sound.low() * sound.low() * CarRadio.volume(car.radioState()) / CarRadio.MAX_VOLUME * CarRadio.bass(car.radioState()) / 10.0;
            double away = rider ? 0.0 : Math.max(0.0, minecraft.player.distanceTo(car) - 2.0);
            most = Math.max(most, (float) (hits * feels * Math.max(0.0, 1.0 - away / 10.0)));
            if (car.isShowing() && car.trunkOpen(1.0F) > 0.9F && hits > 0.45F && hits - before > 0.12F) {
                Vec3 at = car.partPosition(PartSlot.SUBWOOFER);
                var random = car.getRandom();
                for (int i = random.nextInt(3) - 1; i < 1; i++) {
                    minecraft.level.addParticle(ParticleTypes.NOTE, at.x + (random.nextDouble() - 0.5) * 1.4, at.y + 1.1 + random.nextDouble() * 0.5,
                            at.z + (random.nextDouble() - 0.5) * 1.4, random.nextInt(25) / 24.0, 0.0, 0.0);
                }
            }
        }
        shakenO = shaken;
        shaken = Math.max(most, shaken * 0.6F);
        if (shaken < 0.004F) {
            shaken = 0.0F;
        }
    }

    /** Shakes the view: a little, and only in time with the bass. */
    static void shakeCamera(Minecraft minecraft, ViewportEvent.ComputeCameraAngles event) {
        if (shaken <= 0.0F && shakenO <= 0.0F || !CarsClientConfig.bassShakes() || CarsClientConfig.bassVolume() <= 0.0F || minecraft.player == null) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        float time = minecraft.player.tickCount + partialTick;
        float by = Mth.lerp(partialTick, shakenO, shaken) * SHAKE;
        event.setPitch(event.getPitch() + by * Mth.sin(time * 4.1F));
        event.setRoll(event.getRoll() + by * 0.8F * Mth.sin(time * 3.3F + 1.0F));
    }
}
