package com.reiko.cars.client.workshop;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** The compressor on the back of a truck, thumping away for as long as it runs. */
public final class ShopSound extends AbstractTickableSoundInstance {
    private static final double HEARD = 40.0;
    private static final Map<CustomCar, ShopSound> PLAYING = new WeakHashMap<>();

    private final CustomCar truck;

    private ShopSound(CustomCar truck) {
        super(ModSounds.SHOP_ENGINE.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.truck = truck;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.6F;
        this.pitch = truck.build().part(PartSlot.SHOP_POWER) != null && truck.build().part(PartSlot.SHOP_POWER).stat("blows") > 1.0F ? 1.25F : 1.0F;
        follow();
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level.getGameTime() % 5 != 0) {
            return;
        }
        PLAYING.values().removeIf(AbstractTickableSoundInstance::isStopped);
        for (CustomCar truck : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(HEARD), car -> car.workshop().isRunning())) {
            ShopSound sound = PLAYING.get(truck);
            if (sound == null || !minecraft.getSoundManager().isActive(sound)) {
                ShopSound fresh = new ShopSound(truck);
                PLAYING.put(truck, fresh);
                minecraft.getSoundManager().play(fresh);
            }
        }
    }

    @Override
    public void tick() {
        if (truck.isRemoved() || !truck.workshop().isRunning()) {
            stop();
            return;
        }
        follow();
    }

    private void follow() {
        Vec3 at = truck.partPosition(PartSlot.SHOP_POWER);
        x = at.x;
        y = at.y;
        z = at.z;
    }
}
