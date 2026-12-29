package com.reiko.cars.client.emergency;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.client.FireHoseLines;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.emergency.WaterGun;
import com.reiko.cars.fire.Firefighting;
import com.reiko.cars.registry.ModSounds;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** The water out of a fire engine's water gun: what it looks like, and what it sounds like. */
public final class GunJet {
    private static final Map<CustomCar, Rush> RUSHING = new WeakHashMap<>();

    private GunJet() {
    }

    /** Draws it. {@code pose} is at the car's place, not turned. */
    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        WaterGun gun = car.duty().gun;
        if (gun.isSpraying()) {
            Firefighting.Jet jet = gun.trace(partialTick);
            // (Drawn from the end of the barrel: jet() starts a little ahead of the hand it's given.)
            FireHoseLines.jet(pose, buffers, car.getPosition(partialTick), jet, gun.muzzle(partialTick).subtract(gun.way(partialTick).scale(0.4)), 2.2F);
        }
    }

    /** Whether it has to be drawn though it's out of sight: its water may not be. */
    public static boolean isOut(CustomCar car) {
        return car.duty().gun.isSpraying();
    }

    public static void hear(Minecraft minecraft) {
        RUSHING.values().removeIf(AbstractTickableSoundInstance::isStopped);
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(40.0), car -> car.duty().gun.isSpraying())) {
            Rush playing = RUSHING.get(car);
            if (playing == null || !minecraft.getSoundManager().isActive(playing)) {
                Rush fresh = new Rush(car);
                RUSHING.put(car, fresh);
                minecraft.getSoundManager().play(fresh);
            }
        }
    }

    private static final class Rush extends AbstractTickableSoundInstance {
        private final CustomCar car;

        Rush(CustomCar car) {
            super(ModSounds.HOSE_SPRAY.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.car = car;
            this.looping = true;
            this.delay = 0;
            this.volume = 1.0F;
            this.pitch = 0.78F;
            follow();
        }

        private void follow() {
            Vec3 at = car.duty().gun.muzzle(1.0F);
            x = at.x;
            y = at.y;
            z = at.z;
        }

        @Override
        public void tick() {
            if (car.isRemoved() || !car.duty().gun.isSpraying()) {
                stop();
                return;
            }
            follow();
        }
    }
}
