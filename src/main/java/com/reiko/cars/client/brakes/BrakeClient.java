package com.reiko.cars.client.brakes;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.brakes.CarBrakes;
import com.reiko.cars.brakes.Disc;
import com.reiko.cars.brakes.Stopping;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.BrakeHeatPayload;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a player sees, hears and does about the brakes of custom cars: smoke off pads that are too hot and steam off discs in the wet, a pedal that shakes when a disc's warped,
 * and one key. Tapped, it shows how hot all four are and how they share the work; held, the mouse's wheel shares it out differently. And it's a car's driver's client
 * that tells the server how hot its brakes are.
 */
public final class BrakeClient {
    /** Where the key does anything: at the wheel of a car with brakes that somebody's had a hand in. */
    private static final IKeyConflictContext WITH_BRAKES = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return Minecraft.getInstance().screen == null && minds(DriverControls.driving(Minecraft.getInstance()));
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this;
        }
    };

    public static final KeyMapping KEY = new KeyMapping("key.reikocars.brakes", WITH_BRAKES, InputConstants.Type.KEYSYM, InputConstants.KEY_F, "key.categories.reikocars");

    /** Held this long, in ticks, it isn't a tap. */
    private static final int HELD = 7;
    private static final double NEAR = 48.0;

    @Nullable
    private static CustomCar told;
    private static int sent;
    private static int held;
    private static boolean scrolled;
    /** Whether the panel stays up by itself. */
    private static boolean pinned;
    /** What it's been turned to that the server may not have said yes to by now, and for how much longer that's what to go by. */
    private static int wanted;
    private static int wanting;
    private static float shook;
    @Nullable
    private static BrakeSound fading;
    @Nullable
    private static BrakeSound shuddering;

    private BrakeClient() {
    }

    /** Whether {@code car} has brakes there's anything to say about. */
    static boolean minds(@Nullable CustomCar car) {
        return car != null && car.brakes().stopping().own;
    }

    /** "480 °C", or in what whoever's here goes by. */
    static Component degrees(float heat) {
        boolean fahrenheit = CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.MPH;
        return Component.literal(Math.round((fahrenheit ? heat * 1.8F + 32.0F : heat) / 5.0F) * 5 + (fahrenheit ? " °F" : " °C"));
    }

    // ---- every tick, before the cars' ----

    public static void tick(Minecraft minecraft) {
        CustomCar car = DriverControls.driving(minecraft);
        if (car != told) {
            told = car;
            sent = car == null ? 0 : car.brakeHeat();
            held = 0;
            wanting = 0;
            shook = 0.0F;
            KEY.consumeClick();
        }
        wanting = Math.max(0, wanting - 1);
        press(minecraft, car);
        if (car != null) {
            int heat = car.brakes().pack();
            if (heat != sent && car.tickCount % 4 == 0) {
                sent = heat;
                PacketDistributor.sendToServer(new BrakeHeatPayload(false, heat));
            }
            sounds(minecraft, car);
        }
        if (minecraft.level != null && minecraft.player != null && !minecraft.isPaused()) {
            for (CustomCar near : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(NEAR), one -> one.brakes().hottest() > 110.0F)) {
                smoke(minecraft, near);
            }
        }
    }

    private static void press(Minecraft minecraft, @Nullable CustomCar car) {
        boolean tapped = false;
        while (KEY.consumeClick()) {
            tapped = true;
        }
        if (!minds(car)) {
            held = 0;
            return;
        }
        if (minecraft.options.keySwapOffhand.getKey().equals(KEY.getKey())) {
            while (minecraft.options.keySwapOffhand.consumeClick()) {
                // (not at the wheel of this)
            }
        }
        if (KEY.isDown()) {
            held++;
        } else {
            if ((held > 0 && held < HELD || held == 0 && tapped) && !scrolled) {
                pinned = !pinned;
                click(pinned ? 1.1F : 0.9F);
            }
            held = 0;
            scrolled = false;
        }
    }

    /** Whether to show all there is about them; and whether that's with the key held, to do something about it. */
    static boolean isShown() {
        return pinned || held >= 3;
    }

    static boolean isHeld() {
        return held >= 3;
    }

    /** For pictures of it. */
    public static void pin(boolean on) {
        pinned = on;
    }

    /** What the balance is set to, in steps. */
    static int setting(CustomCar car) {
        Fitted control = car.brakes().control();
        return control == null ? 0 : wanting > 0 ? wanted : control.setting();
    }

    /** With the key held, the wheel shares the braking out: up's more to the front. */
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = DriverControls.driving(minecraft);
        if (!minds(car) || minecraft.screen != null || event.getScrollDeltaY() == 0.0 || !KEY.isDown()) {
            return;
        }
        scrolled = true;
        event.setCanceled(true);
        turn(minecraft, car, event.getScrollDeltaY() > 0.0 ? 1 : -1);
    }

    private static void turn(Minecraft minecraft, CustomCar car, int by) {
        CarBrakes brakes = car.brakes();
        Fitted control = brakes.control();
        if (control == null || !brakes.canSet(car.displaySpeed())) {
            minecraft.gui.setOverlayMessage(Component.translatable(control == null ? "brakes.reikocars.no_control" : "brakes.reikocars.stop_first"), false);
            return;
        }
        int now = setting(car);
        int to = control.withSetting(now + by).setting();
        if (to != now) {
            wanted = to;
            wanting = 30;
            PacketDistributor.sendToServer(new BrakeHeatPayload(true, to));
            click(1.0F + 0.012F * to);
        }
    }

    private static void click(float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.BRAKE_CLICK.get(), pitch, 0.5F));
    }

    // ---- what they do ----

    /** How far gone the pads are, all together, 0 to 1. */
    private static double fades(CustomCar car) {
        double out = 0.0;
        for (int i = 0; i < 4; i++) {
            Disc disc = car.brakes().stopping().discs.get(i);
            BrakeDesign design = disc.design();
            if (design != null && car.brakes().heat(i) > design.fadesFrom()) {
                out += disc.force() * (1.0 - design.bite(car.brakes().heat(i))) / 0.66;
            }
        }
        return Math.min(1.0, out);
    }

    private static void sounds(Minecraft minecraft, CustomCar car) {
        boolean stopping = car.isBraking() && Math.abs(car.displaySpeed()) > 0.12;
        if (stopping && fades(car) > 0.1 && isOver(minecraft, fading)) {
            fading = new BrakeSound(ModSounds.BRAKE_FADE.get(), car, of -> of.isBraking() && Math.abs(of.displaySpeed()) > 0.08 ? 0.7 * fades(of) : 0.0);
            minecraft.getSoundManager().play(fading);
        }
        if (stopping && car.brakes().shakes() > 0.05F && isOver(minecraft, shuddering)) {
            shuddering = new BrakeSound(ModSounds.BRAKE_SHUDDER.get(), car, of -> of.isBraking() && Math.abs(of.displaySpeed()) > 0.08 ? 0.25 + 0.6 * of.brakes().shakes() : 0.0);
            minecraft.getSoundManager().play(shuddering);
        }
    }

    private static boolean isOver(Minecraft minecraft, @Nullable BrakeSound sound) {
        return sound == null || sound.isStopped() || !minecraft.getSoundManager().isActive(sound) && sound.isOld();
    }

    /** Smoke off its pads, steam off its discs, and fire if it's got to that. */
    private static void smoke(Minecraft minecraft, CustomCar car) {
        ParticleStatus most = minecraft.options.particles().get();
        if (most == ParticleStatus.MINIMAL) {
            return;
        }
        RandomSource random = car.getRandom();
        Vec3 way = car.position().subtract(car.xo, car.yo, car.zo).scale(0.5);
        boolean soaked = car.isInWater();
        for (int i = 0; i < 4; i++) {
            Disc disc = car.brakes().stopping().discs.get(i);
            float heat = car.brakes().heat(i);
            if (!disc.shows() || heat < 110.0F || !car.build().has(PartSlot.BRAKES.get(i))) {
                continue;
            }
            float from = disc.design() == null ? 620.0F : disc.design().fadesFrom();
            float smokes = Mth.clamp((heat - from) / 260.0F, 0.0F, 1.0F) * 0.7F;
            boolean steams = soaked || heat < 300.0F && car.brakes().isWet() && car == told;
            if (steams && random.nextFloat() < (soaked ? 0.8F : 0.06F)) {
                puff(minecraft, ParticleTypes.CLOUD, car, i, way, random, 0.05);
                if (soaked && random.nextInt(8) == 0) {
                    Vec3 at = car.partPosition(PartSlot.BRAKES.get(i));
                    minecraft.level.playLocalSound(at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.25F, 1.4F + random.nextFloat() * 0.3F, false);
                }
            } else if (random.nextFloat() < smokes) {
                puff(minecraft, random.nextInt(3) == 0 ? ParticleTypes.SMOKE : ParticleTypes.WHITE_SMOKE, car, i, way, random, 0.02);
            }
            if (heat > 930.0F && random.nextInt(5) == 0) {
                puff(minecraft, ParticleTypes.SMALL_FLAME, car, i, way, random, 0.01);
            }
        }
    }

    private static void puff(Minecraft minecraft, net.minecraft.core.particles.ParticleOptions what, CustomCar car, int wheel, Vec3 way, RandomSource random, double up) {
        Vec3 at = car.partPosition(PartSlot.BRAKES.get(wheel));
        minecraft.level.addParticle(what, at.x + (random.nextDouble() - 0.5) * 0.3, at.y + (random.nextDouble() - 0.3) * 0.3, at.z + (random.nextDouble() - 0.5) * 0.3,
                way.x + random.nextGaussian() * 0.01, up + random.nextDouble() * 0.02, way.z + random.nextGaussian() * 0.01);
    }

    /** A disc that isn't flat pushes back at whoever's foot's on the pedal, once a turn. */
    public static void shakeCamera(Minecraft minecraft, ViewportEvent.ComputeCameraAngles event) {
        CustomCar car = DriverControls.driving(minecraft);
        boolean feels = car != null && minecraft.options.getCameraType().isFirstPerson() && CarsClientConfig.wheelsShake() && car.isBraking();
        double pace = feels ? Math.abs(car.displaySpeed()) : 0.0;
        shook = Mth.approach(shook, feels && pace > 0.08 ? car.brakes().shakes() : 0.0F, 0.04F);
        if (shook < 0.01F || !feels) {
            return;
        }
        float time = minecraft.player.tickCount + (float) event.getPartialTick();
        float fast = (float) Mth.clamp(1.2 + pace * 2.6, 1.2, 3.0);
        event.setPitch(event.getPitch() + 0.55F * shook * Mth.sin(time * fast));
        event.setRoll(event.getRoll() + 0.2F * shook * Mth.sin(time * fast * 0.5F + 0.6F));
    }

    /** What the balance does with a road like the one it's on, as the end of a language key. */
    static String says(Stopping stopping, double front, double grip) {
        int locks = stopping.locks(front, grip);
        double off = front - stopping.wants(grip);
        return locks > 0 ? "front_locks" : locks < 0 ? "back_locks" : Math.abs(off) <= 0.02 ? "balanced" : off > 0.0 ? "bit_front" : "bit_back";
    }
}
