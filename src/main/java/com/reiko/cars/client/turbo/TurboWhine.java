package com.reiko.cars.client.turbo;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.TurboCurve;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/** The whistle of a turbo that's been built by hand: it goes up as that spins up and not as the engine turns, and the smaller its wheels are, the higher it is. */
public final class TurboWhine extends AbstractTickableSoundInstance {
    private static final double FARTHEST = 32.0;
    private static final Map<CustomCar, TurboWhine> PLAYING = new WeakHashMap<>();

    private final CustomCar car;

    private TurboWhine(CustomCar car) {
        super(ModSounds.TURBO_WHINE.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
        place();
    }

    /** Every client tick: starts it on whatever's near with one to hear. */
    public static void tick(Minecraft minecraft) {
        if (minecraft.level.getGameTime() % 5 != 0) {
            return;
        }
        PLAYING.values().removeIf(whine -> whine.isStopped() || !minecraft.getSoundManager().isActive(whine));
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(FARTHEST), car -> car.isEngineRunning() && car.stats().engine.turbo != null)) {
            if (!PLAYING.containsKey(car)) {
                TurboWhine whine = new TurboWhine(car);
                PLAYING.put(car, whine);
                minecraft.getSoundManager().play(whine);
            }
        }
    }

    private void place() {
        var at = car.partPosition(PartSlot.BOOST);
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
        TurboCurve curve = car.stats().engine.turbo;
        Fitted turbo = car.build().get(PartSlot.BOOST);
        double wheel = curve == null || curve.most <= 0.0 ? 0.0 : Mth.clamp(car.turbo().spool().wheel() / curve.most, 0.0, 1.0);
        if (car.isRemoved() || curve == null || turbo == null || !car.isEngineRunning() && wheel < 0.02) {
            stop();
            return;
        }
        place();
        float loud = turbo.inside().part(PartSlot.COMPRESSOR_COVER) == null ? 0.0F : turbo.inside().part(PartSlot.COMPRESSOR_COVER).stat("whistle");
        volume = (float) (Math.pow(wheel, 1.6) * (0.10 + 0.16 * loud) * com.reiko.cars.client.CarsClientConfig.engineVolume());
        // (Twice as wide, and it only turns half as fast for the same air.)
        double small = Mth.clamp(Math.pow(54.0 / Sizes.wheel(turbo.part(), turbo.inside().get(PartSlot.COMPRESSOR_WHEEL)), 0.6), 0.6, 1.3);
        pitch = (float) Mth.clamp((0.45 + 0.85 * Math.sqrt(wheel)) * small, 0.5, 2.0);
    }
}
