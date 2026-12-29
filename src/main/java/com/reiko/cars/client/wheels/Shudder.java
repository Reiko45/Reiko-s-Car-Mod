package com.reiko.cars.client.wheels;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.wheels.Wobble;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** What wheels that are out of balance feel like from the driver's seat: a quick shudder that comes and goes a little. */
public final class Shudder {
    /** How far the view's thrown at the worst, in degrees. */
    private static final float FAR = 0.42F;

    private static float shown;

    private Shudder() {
    }

    public static void shakeCamera(Minecraft minecraft, ViewportEvent.ComputeCameraAngles event) {
        boolean sees = minecraft.player != null && minecraft.options.getCameraType().isFirstPerson() && CarsClientConfig.wheelsShake();
        float by = sees && minecraft.player.getVehicle() instanceof CarEntity car ? (float) Wobble.of(car) : 0.0F;
        shown = Mth.approach(shown, by, 0.03F);
        if (shown < 0.01F || !sees) {
            return;
        }
        float time = minecraft.player.tickCount + (float) event.getPartialTick();
        float far = FAR * shown * (0.75F + 0.25F * Mth.sin(time * 0.31F)); // (the wheels go in and out of step with each other)
        event.setPitch(event.getPitch() + 0.6F * far * Mth.sin(time * 4.4F));
        event.setYaw(event.getYaw() + 0.45F * far * Mth.sin(time * 2.6F));
        event.setRoll(event.getRoll() + far * Mth.sin(time * 2.6F + 0.8F));
    }
}
