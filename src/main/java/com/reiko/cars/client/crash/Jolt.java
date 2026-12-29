package com.reiko.cars.client.crash;

import com.reiko.cars.network.CrashPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** A crash as it feels from inside the car: your head's thrown the way you were going, and comes back. Minecraft's Damage Tilt setting says how far. */
public final class Jolt {
    /** How far the hardest crash throws it, in degrees a tick to begin with; how it's pulled back, and how it settles. */
    private static final float THROWS = 9.0F;
    private static final float PULL = 0.32F;
    private static final float SETTLES = 0.62F;

    /** How far it's nodded and leaned over, now and a tick ago, and how fast it's going. */
    private static float nod;
    private static float nodO;
    private static float nodding;
    private static float lean;
    private static float leanO;
    private static float leaning;

    private Jolt() {
    }

    /** The server says a car's crashed: it's yours to feel if you're in it. */
    public static void felt(CrashPayload crash) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.getVehicle() == null || minecraft.player.getVehicle().getId() != crash.car()) {
            return;
        }
        float much = Mth.clamp((crash.impact() - 0.1F) * 1.1F, 0.0F, 1.0F) * THROWS;
        nodding += much * Mth.cos(crash.angle());
        leaning -= much * Mth.sin(crash.angle());
    }

    /** Every client tick. */
    public static void tick() {
        nodO = nod;
        leanO = lean;
        nodding = (nodding - nod * PULL) * SETTLES;
        leaning = (leaning - lean * PULL) * SETTLES;
        nod += nodding;
        lean += leaning;
        if (Math.abs(nod) + Math.abs(nodding) < 0.01F) {
            nod = nodding = 0.0F;
        }
        if (Math.abs(lean) + Math.abs(leaning) < 0.01F) {
            lean = leaning = 0.0F;
        }
    }

    public static void shakeCamera(Minecraft minecraft, ViewportEvent.ComputeCameraAngles event) {
        if (nod == 0.0F && nodO == 0.0F && lean == 0.0F && leanO == 0.0F || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        float tilt = minecraft.options.damageTiltStrength().get().floatValue();
        event.setPitch(event.getPitch() + Mth.lerp(partialTick, nodO, nod) * tilt);
        event.setRoll(event.getRoll() + Mth.lerp(partialTick, leanO, lean) * tilt);
    }
}
