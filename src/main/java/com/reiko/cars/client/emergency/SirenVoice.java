package com.reiko.cars.client.emergency;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.emergency.Siren;
import com.reiko.cars.registry.ModSounds;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * One custom car's siren, as it's heard: winding up and down as its sort does, the tune it's set to, and a rumbler's rumble under it. As a
 * car comes at you it's a little higher, and as it goes away a little lower.
 */
public final class SirenVoice {
    private static final Map<CustomCar, SirenVoice> VOICES = new WeakHashMap<>();
    private static final double HEARD = 136.0;
    /** How fast sound goes, in blocks a tick. */
    private static final double SOUND = 17.0;
    /** How far a hand siren's handle turns in a tick at full speed, in radians. */
    private static final float CRANKS = 0.62F;

    private final CustomCar car;
    /** How fast it's turning, or how loud it is, 0 to 1; and how far round its handle is, now and a tick ago. */
    private float wound;
    private float turned;
    private float turnedO;
    @Nullable
    private Loop tune;
    @Nullable
    private Loop rumble;

    private SirenVoice(CustomCar car) {
        this.car = car;
    }

    /** Once a tick. */
    public static void tick(Minecraft minecraft) {
        if (minecraft.level == null || minecraft.player == null) {
            VOICES.clear();
            return;
        }
        if (minecraft.level.getGameTime() % 4L == 0L) {
            for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(HEARD, 96.0, HEARD), CustomCar::sirenOn)) {
                VOICES.computeIfAbsent(car, SirenVoice::new);
            }
        }
        VOICES.values().removeIf(voice -> !voice.tickOne(minecraft));
    }

    /** False once it's over and done with. */
    private boolean tickOne(Minecraft minecraft) {
        Siren siren = car.duty().siren();
        if (car.isRemoved() || siren == null || car.level() != minecraft.level) {
            stop();
            return false;
        }
        boolean on = car.sirenOn();
        wound = Mth.clamp(wound + (on ? 1.0F / siren.windsUp : -1.0F / siren.windsDown), 0.0F, 1.0F);
        turnedO = turned;
        turned += CRANKS * wound * (siren == Siren.HAND && on ? 1.0F : 0.4F);
        if (wound <= 0.0F && !on) {
            stop();
            return false;
        }
        Siren.Tune plays = car.duty().tune();
        if (tune == null || tune.tune != plays || !minecraft.getSoundManager().isActive(tune)) {
            if (tune != null) {
                tune.end();
            }
            tune = new Loop(this, plays, plays.sound.get());
            minecraft.getSoundManager().play(tune);
        }
        if (siren == Siren.RUMBLER && (rumble == null || !minecraft.getSoundManager().isActive(rumble))) {
            rumble = new Loop(this, null, ModSounds.SIREN_RUMBLE.get());
            minecraft.getSoundManager().play(rumble);
        }
        return true;
    }

    private void stop() {
        if (tune != null) {
            tune.end();
        }
        if (rumble != null) {
            rumble.end();
        }
    }

    /** Whether it turns faster and slower, rather than louder and quieter. */
    private boolean turns() {
        Siren siren = car.duty().siren();
        return siren == Siren.GROWLER || siren == Siren.HAND;
    }

    /** How far round {@code car}'s siren's handle is, in radians. */
    public static float turned(CustomCar car, float partialTick) {
        SirenVoice voice = VOICES.get(car);
        return voice == null ? 0.0F : Mth.lerp(partialTick, voice.turnedO, voice.turned);
    }

    /** How far wound up {@code car}'s is, for the tests and the pictures. */
    public static float wound(CustomCar car) {
        SirenVoice voice = VOICES.get(car);
        return voice == null ? 0.0F : voice.wound;
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final SirenVoice voice;
        /** Null for the rumble under it. */
        @Nullable
        private final Siren.Tune tune;

        Loop(SirenVoice voice, @Nullable Siren.Tune tune, SoundEvent sound) {
            super(sound, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.voice = voice;
            this.tune = tune;
            this.looping = true;
            this.delay = 0;
            follow();
        }

        void end() {
            stop();
        }

        private void follow() {
            CustomCar car = voice.car;
            Vec3 at = car.partPosition(PartSlot.SIREN);
            x = at.x;
            y = at.y;
            z = at.z;
            Minecraft minecraft = Minecraft.getInstance();
            boolean aboard = minecraft.player != null && minecraft.player.getVehicle() == car;
            float loud = voice.turns() ? Mth.sqrt(voice.wound) : voice.wound;
            volume = loud * CarsClientConfig.sirenVolume() * (aboard ? 0.4F : 1.0F) * (tune == null ? 0.8F : 1.0F);
            pitch = tune != null && voice.turns() ? 0.32F + 0.68F * (float) Math.pow(voice.wound, 0.7) : 1.0F;
            if (!aboard && tune != null) {
                Vec3 ear = minecraft.gameRenderer.getMainCamera().getPosition();
                Vec3 way = ear.subtract(at);
                double far = way.length();
                if (far > 1.0) {
                    double nearing = new Vec3(car.getX() - car.xo, 0.0, car.getZ() - car.zo).dot(way) / far;
                    pitch *= (float) Mth.clamp(1.0 / (1.0 - nearing / SOUND), 0.85, 1.18);
                }
            }
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            follow();
        }
    }
}
