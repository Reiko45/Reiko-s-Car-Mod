package com.reiko.cars.client.fuel;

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
import org.jetbrains.annotations.Nullable;

/** An electric fuel pump that somebody's built, humming away: some rotors a good deal louder than others, and none of them loud enough to be heard over an engine that's working. */
public final class PumpHum extends AbstractTickableSoundInstance {
    private static final double FARTHEST = 10.0;
    private static final Map<CustomCar, PumpHum> PLAYING = new WeakHashMap<>();

    private final CustomCar car;

    private PumpHum(CustomCar car) {
        super(ModSounds.FUEL_PUMP.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        place();
    }

    /** The pump on {@code car}, if it's one of those and there's a rotor in it. */
    @Nullable
    private static Fitted pump(CustomCar car) {
        Fitted pump = car.build().get(PartSlot.FUEL_PUMP);
        return pump != null && pump.part().isPumpBody() && pump.part().stat("electric") > 0.0F && pump.inside().has(PartSlot.PUMP_ROTOR) && pump.inside().has(PartSlot.PUMP_MOTOR) ? pump : null;
    }

    /** Every client tick: starts it on whatever's near with one to hear. */
    public static void tick(Minecraft minecraft) {
        if (minecraft.level.getGameTime() % 10 != 0) {
            return;
        }
        PLAYING.values().removeIf(hum -> hum.isStopped() || !minecraft.getSoundManager().isActive(hum));
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(FARTHEST), car -> car.isEngineRunning() && pump(car) != null)) {
            if (!PLAYING.containsKey(car)) {
                PumpHum hum = new PumpHum(car);
                PLAYING.put(car, hum);
                minecraft.getSoundManager().play(hum);
            }
        }
    }

    private void place() {
        var at = car.partPosition(PartSlot.FUEL_PUMP);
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
        Fitted pump = pump(car);
        if (car.isRemoved() || pump == null || !car.isEngineRunning()) {
            stop();
            return;
        }
        place();
        float hum = pump.inside().part(PartSlot.PUMP_ROTOR).stat("hum");
        volume = (0.03F + 0.13F * hum) * Math.max(1.0F, pump.part().stat("count") * 0.7F) * com.reiko.cars.client.CarsClientConfig.engineVolume();
        pitch = (0.8F + 0.35F * hum) * (0.7F + 0.3F * pump.inside().part(PartSlot.PUMP_MOTOR).stat("turns")) * (pump.part().stat("small") > 20.0F ? 0.75F : 1.0F);
    }
}
