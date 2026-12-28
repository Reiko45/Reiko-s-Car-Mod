package com.reiko.cars.client.machining;

import com.reiko.cars.machining.MachineBlockEntity;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A lathe's or milling machine's noise, looping for as long as it's on: its motor, or the metal it's cutting, which comes and goes. */
public final class MachineSound extends AbstractTickableSoundInstance {
    private final MachineBlockEntity machine;
    private final boolean cutting;

    private MachineSound(MachineBlockEntity machine, boolean cutting) {
        super((cutting ? ModSounds.MACHINE_CUT : ModSounds.MACHINE_RUN).get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.machine = machine;
        this.cutting = cutting;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        Vec3 at = Vec3.atCenterOf(machine.getBlockPos());
        this.x = at.x;
        this.y = at.y;
        this.z = at.z;
    }

    /** Starts the noise of {@code machine}, which has just come on. */
    public static void start(MachineBlockEntity machine) {
        machine.humming = true;
        Minecraft.getInstance().getSoundManager().play(new MachineSound(machine, false));
        Minecraft.getInstance().getSoundManager().play(new MachineSound(machine, true));
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        boolean busy = machine.doing() != MachineBlockEntity.Doing.NOTHING;
        if (machine.isRemoved() || machine.getLevel() != Minecraft.getInstance().level || !machine.isOn() && volume <= 0.02F) {
            machine.humming = false;
            stop();
            return;
        }
        volume = Mth.approach(volume, !machine.isOn() ? 0.0F : !cutting ? 0.35F : busy ? 0.55F : 0.01F, cutting ? 0.2F : 0.05F);
        // Deeper in, the metal sings lower.
        pitch = cutting ? 1.05F - Math.min(0.12F, machine.ticks(0.0F) * 0.0015F) : busy ? 0.95F : 1.0F;
    }
}
