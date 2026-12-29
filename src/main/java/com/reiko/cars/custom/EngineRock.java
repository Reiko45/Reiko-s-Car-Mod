package com.reiko.cars.custom;

import net.minecraft.util.Mth;

/**
 * How an engine leans on its rubber mounts while it runs, for everyone who can see it: it shivers ticking over, rolls about with a wild
 * camshaft in it, twists against the gas when that's blipped, and rocks once more as it's shut off. On a client only.
 */
public final class EngineRock {
    /** How far it leans at 1, in degrees. */
    static final float DEGREES = 3.0F;

    private float at;
    private float was;
    private float speed;
    private double beat;
    private double rpmBefore;
    private boolean ran;

    /** One tick of it. {@code lope} is how lumpy it idles, 0 to 1, and {@code smooth} how evenly its cylinders fire. */
    void tick(boolean runs, double rpm, double idle, double redline, float lope, float smooth) {
        was = at;
        float pushed = 0.0F;
        if (runs && idle > 0.0) {
            // It fires unevenly at half the speed it turns at: that's what shakes it, less and less the faster it goes.
            double slow = Mth.clamp(1.6 - rpm / (idle * 1.9), 0.0, 1.0);
            beat += Math.min(rpm, 1100.0) / 60.0 / 20.0 * Math.PI;
            float lumps = (float) (Math.sin(beat) * 0.65 + Math.sin(beat * 0.31 + 1.0) * 0.35);
            pushed = lumps * (0.5F + 1.0F * lope) * (1.0F - 0.6F * smooth) * (float) slow;
            // And a little all the time, too quick to follow.
            pushed += ((beat * 7.3 % 1.0) < 0.5 ? 0.09F : -0.09F) * (1.0F - 0.5F * smooth);
            double jump = redline <= 0.0 ? 0.0 : (rpm - rpmBefore) / redline;
            pushed += (float) Mth.clamp(jump * 9.0, -0.5, 1.0);
        } else if (ran) {
            speed += 0.35F; // (off: the last cylinder that fires throws it over)
        }
        ran = runs;
        rpmBefore = rpm;
        speed += (pushed - at) * 0.55F;
        speed *= 0.62F;
        at = Mth.clamp(at + speed, -1.2F, 1.2F);
        if (!runs && Math.abs(at) + Math.abs(speed) < 0.004F) {
            at = speed = 0.0F;
        }
    }

    /** How far it leans, from -1 to 1 or a bit more: to its right. */
    public float lean(float partialTick) {
        return Mth.lerp(partialTick, was, at);
    }
}
