package com.reiko.cars.client.cooling;

import com.reiko.cars.cooling.CoolSizes;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** The fan on a radiator that somebody's built, whirring: one with a motor comes on by itself, winds up, and goes on for a while after the engine's off; one that the engine turns roars when that does. */
public final class FanHum extends AbstractTickableSoundInstance {
    private static final double FARTHEST = 14.0;
    private static final Map<CustomCar, FanHum> PLAYING = new WeakHashMap<>();

    private final CustomCar car;

    private FanHum(CustomCar car) {
        super(ModSounds.COOLING_FAN.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        place();
    }

    /** The fan on {@code car}, if somebody's put it there. */
    @Nullable
    private static Fitted fan(CustomCar car) {
        return CoolingSystem.on(car.build(), PartSlot.FAN);
    }

    /** Every client tick: starts it on whatever's near with one that's turning. */
    public static void tick(Minecraft minecraft) {
        if (minecraft.level.getGameTime() % 10 != 5) {
            return;
        }
        PLAYING.values().removeIf(hum -> hum.isStopped() || !minecraft.getSoundManager().isActive(hum));
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(FARTHEST), car -> car.circuit().fans() > 0.05F && fan(car) != null)) {
            if (!PLAYING.containsKey(car)) {
                FanHum hum = new FanHum(car);
                PLAYING.put(car, hum);
                minecraft.getSoundManager().play(hum);
            }
        }
    }

    private void place() {
        var at = car.partPosition(PartSlot.RADIATOR);
        x = at.x;
        y = at.y;
        z = at.z;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        Fitted fan = fan(car);
        float turning = car.circuit().fans();
        if (car.isRemoved() || fan == null || turning < 0.02F) {
            stop();
            return;
        }
        place();
        boolean motor = CoolingSystem.spun(fan.part()) == CoolingSystem.MOTOR;
        double big = CoolingSystem.fan(CoolingSystem.core(car.build()), fan);
        float blades = (float) CoolSizes.big(fan, 1);
        volume = (motor ? 0.20F : 0.08F + 0.10F * turning) * Mth.sqrt(Math.min(1.0F, turning)) * (float) Math.sqrt(big / 38.0) * com.reiko.cars.client.CarsClientConfig.engineVolume();
        pitch = Mth.clamp((0.55F + 0.45F * turning) * (0.75F + 0.036F * blades) * (float) Math.pow(38.0 / big, 0.35), 0.5F, 1.9F);
    }
}
