package com.reiko.cars.client.wiring;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wiring.Device;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A wired-up horn, for as long as there's current to it, or a smoke machine at work. Some horns play what they play once through, however quick you let go. */
final class GadgetSound extends AbstractTickableSoundInstance {
    /** The ones that are going, and whether there was current to each a tick ago. */
    private static final Map<CustomCar, GadgetSound[]> PLAYING = new WeakHashMap<>();
    private static final Map<CustomCar, Integer> BEFORE = new WeakHashMap<>();

    private final CustomCar car;
    private final Device device;
    private final CustomPart part;
    private final boolean once;
    private final float full;
    private int gone;

    private GadgetSound(CustomCar car, Device device, CustomPart part, SoundEvent sound, boolean once, float full) {
        super(sound, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.car = car;
        this.device = device;
        this.part = part;
        this.once = once;
        this.full = full;
        this.looping = !once;
        this.delay = 0;
        this.volume = full;
        this.pitch = 1.0F;
        move();
    }

    static void forget(boolean all) {
        if (all) {
            PLAYING.clear();
            BEFORE.clear();
        }
    }

    /** Starts whatever {@code car} ought to be heard at now. */
    static void hear(Minecraft minecraft, CustomCar car) {
        boolean horn = car.isPowered(Device.HORN);
        boolean smoke = car.isPowered(Device.SMOKE);
        int now = (horn ? 1 : 0) | (smoke ? 2 : 0);
        int came = now & ~BEFORE.getOrDefault(car, 0);
        if (now == 0 && !BEFORE.containsKey(car) || car.isSilent()) {
            return;
        }
        if (now == 0) {
            BEFORE.remove(car);
        } else {
            BEFORE.put(car, now);
        }
        if (horn) {
            CustomPart part = car.build().part(PartSlot.HORN);
            boolean once = part.is("horn_aooga") || part.is("horn_musical");
            SoundEvent sound = switch (part.id()) {
                case "horn_aooga" -> ModSounds.HORN_AOOGA.get();
                case "horn_musical" -> ModSounds.HORN_MUSICAL.get();
                case "horn_air" -> ModSounds.HORN_AIR.get();
                case "horn_train" -> ModSounds.HORN_TRAIN.get();
                case "horn_beeper" -> ModSounds.BACKUP_BEEP.get();
                default -> ModSounds.HORN_TWIN.get();
            };
            if (!once || (came & 1) != 0) {
                start(minecraft, car, 0, Device.HORN, part, sound, once, 1.0F);
            }
        }
        if (smoke) {
            CustomPart part = car.build().part(PartSlot.SMOKE_MAKER);
            boolean bubbles = part.is("smoke_bubbles");
            start(minecraft, car, 1, Device.SMOKE, part, bubbles ? ModSounds.BUBBLE_POPS.get() : ModSounds.SMOKE_HISS.get(), false, part.is("smoke_screen") ? 0.8F : 0.5F);
        }
    }

    private static void start(Minecraft minecraft, CustomCar car, int index, Device device, CustomPart part, SoundEvent sound, boolean once, float full) {
        GadgetSound[] own = PLAYING.computeIfAbsent(car, key -> new GadgetSound[2]);
        GadgetSound playing = own[index];
        if (playing == null || playing.isStopped() || playing.part != part || !minecraft.getSoundManager().isActive(playing)) {
            own[index] = new GadgetSound(car, device, part, sound, once, full);
            minecraft.getSoundManager().play(own[index]);
        }
    }

    private void move() {
        Vec3 at = car.partPosition(device.slot);
        x = at.x;
        y = at.y;
        z = at.z;
    }

    @Override
    public void tick() {
        if (car.isRemoved() || !car.build().has(device.slot, part.id())) {
            stop();
            return;
        }
        move();
        if (once) {
            return; // (it stops by itself)
        }
        boolean on = car.isPowered(device);
        gone = on ? 0 : gone + 1;
        volume = on ? full : Mth.lerp(0.55F, volume, 0.0F);
        if (gone > 4) {
            stop();
        }
    }
}
