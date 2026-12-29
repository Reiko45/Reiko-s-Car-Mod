package com.reiko.cars.client.service;

import com.reiko.cars.client.drift.TireSmokeParticle;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.network.ServicePayload;
import com.reiko.cars.registry.ModParticles;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.service.Places.What;
import com.reiko.cars.service.ServiceHands;
import com.reiko.cars.service.ServiceItem;
import com.reiko.cars.service.ServiceWork.Job;
import com.reiko.cars.service.Symptoms;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Servicing on the player's side: the scan tool's screen, what a bare hand does under a hood, and what there is to see, hear and feel of a car that wants looking at. */
public final class ServiceClient {
    private static final double NEAR = 48.0;
    private static final Map<CustomCar, ServiceSound> BELTS = new WeakHashMap<>();
    private static final Map<CustomCar, ServiceSound> BRAKES = new WeakHashMap<>();
    /** How hard the car we're in shakes. */
    private static float shaking;
    private static float shakingO;
    /** How much of the car's speed its smoke leaves the pipe with: it's pulled along behind. */
    private static final double DRAGGED = 0.8;
    /** Whether the use key's still down from doing something: when the last new part's gone out of their hand, that's not to take it off again, nor get them in the car. */
    private static boolean busy;

    private ServiceClient() {
    }

    public static void register() {
        ServiceItem.openScanner = car -> {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.SCANNER_BEEP.get(), 1.0F, 0.5F));
            minecraft.setScreen(new ScanScreen(car, car instanceof CustomCar custom && !custom.service().isLit() && custom.isEngineRunning()));
        };
    }

    /** With nothing in their hand, the dipstick and the oil pan come before the car they're on. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.isCanceled() || !event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND || minecraft.player == null || !minecraft.player.getMainHandItem().isEmpty()) {
            return;
        }
        if (busy) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        Job at = ServiceHud.aimed();
        if (at != null && at.place() != null && !at.car().isRemoved()) {
            event.setCanceled(true);
            event.setSwingHand(true);
            busy = true;
            PacketDistributor.sendToServer(new ServicePayload(at.car().getId(), at.place().what() == What.DIPSTICK ? ServicePayload.DIPSTICK : ServicePayload.TAKE_PAN));
        }
    }

    public static void tick(Minecraft minecraft) {
        shakingO = shaking;
        busy = minecraft.options.keyUse.isDown() && (busy || minecraft.player != null && ServiceHands.working(minecraft.player) != null);
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            shaking = 0.0F;
            return;
        }
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(NEAR), CustomCar::isEngineRunning)) {
            play(minecraft, BELTS, car, ServiceSound.squeal(car), false);
            play(minecraft, BRAKES, car, ServiceSound.grind(car), true);
            if (car.symptoms().rich || car.symptoms().unlit > 0.0 && car.heat() < Symptoms.WARM) {
                smoke(minecraft, car);
            }
        }
        float target = minecraft.player.getVehicle() instanceof CustomCar car && car.isEngineRunning()
                ? (float) (car.symptoms().shake(car.heat()) * (1.0 - 0.65 * Math.min(1.0, Math.abs(car.displaySpeed()) * 1.6))) : 0.0F;
        shaking += (target - shaking) * 0.2F;
    }

    private static void play(Minecraft minecraft, Map<CustomCar, ServiceSound> playing, CustomCar car, float loud, boolean brakes) {
        ServiceSound sound = playing.get(car);
        if (loud > 0.0F && (sound == null || sound.isStopped() || sound.isOld() && !minecraft.getSoundManager().isActive(sound))) {
            sound = new ServiceSound(car, brakes);
            playing.put(car, sound);
            minecraft.getSoundManager().play(sound);
        }
    }

    /** Black, with more fuel than it can burn; or white, a cold diesel with nothing to light it. */
    private static void smoke(Minecraft minecraft, CustomCar car) {
        RandomSource random = car.getRandom();
        double pedal = car.revs().pedal();
        if (minecraft.options.particles().get() == ParticleStatus.MINIMAL || random.nextDouble() > 0.35 + 0.65 * pedal) {
            return;
        }
        boolean black = car.symptoms().rich;
        for (float[] end : car.layout().pipes()) {
            Vec3 at = PartPicker.toWorld(car, end);
            Vec3 way = end[3] > 0.0F ? new Vec3(0.0, 0.07, 0.0) : car.getForward().scale(-0.06);
            Particle puff = minecraft.particleEngine.createParticle(ModParticles.TIRE_SMOKE.get(), at.x, at.y, at.z, way.x + car.getDeltaMovement().x * DRAGGED, way.y + 0.012,
                    way.z + car.getDeltaMovement().z * DRAGGED);
            if (puff instanceof TireSmokeParticle smoke) {
                smoke.like(0.12F, 0.8F + 0.6F * (float) pedal, black ? 0.62F : 0.45F, 40, 0.014F, 2.0);
                float shade = (black ? 0.07F : 0.86F) + random.nextFloat() * 0.07F;
                smoke.setColor(shade, shade, shade);
            }
        }
    }

    /** An engine that's short of a cylinder can be felt through the seat. */
    public static void shakeCamera(Minecraft minecraft, ViewportEvent.ComputeCameraAngles event) {
        float partialTick = (float) event.getPartialTick();
        float by = Mth.lerp(partialTick, shakingO, shaking);
        if (by < 0.01F || minecraft.player == null || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        float time = minecraft.player.tickCount + partialTick;
        event.setPitch(event.getPitch() + 0.16F * by * Mth.sin(time * 2.9F));
        event.setRoll(event.getRoll() + 0.42F * by * Mth.sin(time * 2.1F) * (0.6F + 0.4F * Mth.sin(time * 0.37F)));
    }
}
