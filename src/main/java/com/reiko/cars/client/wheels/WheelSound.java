package com.reiko.cars.client.wheels;

import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.wheels.BalancerBlockEntity;
import com.reiko.cars.wheels.TireMachineBlockEntity;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/** A noise that goes on for as long as something's going on: a table turning, a wheel spinning, a burner, metal running, or steam. */
public final class WheelSound extends AbstractTickableSoundInstance {
    private final DoubleSupplier loud;
    private final DoubleSupplier high;
    private final Runnable after;
    private int quiet;

    /** One at {@code at}, as loud as {@code loud} says (less than 0: that's the end of it) and as high as {@code high}. */
    public WheelSound(SoundEvent sound, Vec3 at, DoubleSupplier loud, DoubleSupplier high, Runnable after) {
        super(sound, SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.loud = loud;
        this.high = high;
        this.after = after;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.x = at.x;
        this.y = at.y;
        this.z = at.z;
    }

    private static boolean isGone(BlockEntity entity) {
        return entity.isRemoved() || entity.getLevel() != Minecraft.getInstance().level;
    }

    public static void start(TireMachineBlockEntity machine) {
        machine.humming = true;
        Minecraft.getInstance().getSoundManager().play(new WheelSound(ModSounds.WHEEL_TURN.get(), Vec3.atCenterOf(machine.getBlockPos()),
                () -> isGone(machine) ? -1.0 : machine.isTurning() ? 0.6 : 0.0, () -> 1.0, () -> machine.humming = false));
    }

    public static void start(BalancerBlockEntity balancer) {
        balancer.humming = true;
        float[] speed = new float[1];
        Minecraft.getInstance().getSoundManager().play(new WheelSound(ModSounds.WHEEL_SPIN.get(), Vec3.atCenterOf(balancer.getBlockPos()), () -> {
            speed[0] = Mth.approach(speed[0], balancer.isSpinning() ? 1.0F : 0.0F, 0.06F);
            return isGone(balancer) ? -1.0 : speed[0] * 0.6;
        }, () -> 0.6 + 0.5 * speed[0], () -> balancer.humming = false));
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        double want = loud.getAsDouble();
        volume = want < 0.0 ? 0.0F : Mth.approach(volume, (float) want, 0.12F);
        pitch = (float) high.getAsDouble();
        quiet = volume <= 0.01F ? quiet + 1 : 0;
        if (want < 0.0 || quiet > 20) {
            after.run();
            stop();
        }
    }
}
