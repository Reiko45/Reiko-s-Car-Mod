package com.reiko.cars.wild;

import com.reiko.cars.custom.CustomCar;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * How a monster truck, a car on tracks or one that's afloat sits on what's under it, to look at: as the world has it, a car's a box that's
 * level and goes up a step all at once; this leans it back as its front wheels go up, lets it down again behind them, and rocks it on its
 * springs, or on the water. Only on clients: a car on the server is always level.
 */
public final class Ride {
    private static final float STEEPEST = 32.0F;

    private final CustomCar car;
    private boolean riding;
    /** How far it's over where the world has it, in blocks; its nose up, and its left side up, in degrees: now, a tick ago, and how fast it's changing. */
    private final double[] now = new double[3];
    private final double[] was = new double[3];
    private final double[] pace = new double[3];
    private double lastSpeed;
    private double fall;
    private boolean inTheAir;

    public Ride(CustomCar car) {
        this.car = car;
    }

    /** Once a tick, on a client. */
    public void tick() {
        System.arraycopy(now, 0, was, 0, 3);
        boolean afloat = car.afloat().isAfloat();
        boolean rides = (car.stats().wild.rides || afloat) && !car.isPassenger() && !car.isOnDyno();
        if (!rides) {
            if (riding) {
                for (int i = 0; i < 3; i++) {
                    pace[i] = 0.0;
                    now[i] = Math.abs(now[i]) < 0.01 ? 0.0 : now[i] * 0.7;
                }
                riding = now[0] != 0.0 || now[1] != 0.0 || now[2] != 0.0;
            }
            return;
        }
        riding = true;
        double speed = car.displaySpeed();
        if (afloat) {
            // Up at the bow under way, over to the outside in a turn, and never quite still.
            double t = car.tickCount + car.getId() * 7;
            double fast = Mth.clamp(speed / Math.max(0.05, car.stats().wild.swims), -1.0, 1.2);
            swing(0, 0.025 * Math.sin(t * 0.09), 0.12, 0.8);
            swing(1, 3.6 * fast + 90.0 * (speed - lastSpeed) + 0.9 * Math.sin(t * 0.071), 0.08, 0.82);
            swing(2, -Mth.wrapDegrees(car.getYRot() - car.yRotO) * -1.6 + 1.1 * Math.sin(t * 0.053 + 1.0), 0.08, 0.82);
            lastSpeed = speed;
            return;
        }
        lastSpeed = speed;
        if (car.skimming().isSkimming()) {
            // Skis up, chattering over the ripples.
            double t = car.tickCount;
            swing(0, 0.03 * Math.sin(t * 0.9) - 0.07, 0.3, 0.5);
            swing(1, 5.0 + 1.2 * Math.sin(t * 0.7), 0.15, 0.7);
            swing(2, Mth.wrapDegrees(car.getYRot() - car.yRotO) * 1.6 + 1.0 * Math.sin(t * 0.43), 0.12, 0.75);
            inTheAir = false;
            return;
        }
        double up = car.getY() - car.yo;
        double[] under = car.crushing().under();
        int found = 0;
        double near = 0.0;
        for (double at : under) {
            if (!Double.isNaN(at)) {
                found++;
                near = Math.max(near, at - car.getY() + 0.35);
            }
        }
        if (found == 0 || near <= 0.0 && up < 0.0) {
            // In the air: nose up as it takes off, and down as it falls.
            fall = Math.max(fall, -up);
            inTheAir = true;
            swing(0, 0.0, 0.3, 0.5);
            swing(1, Mth.clamp(up * 34.0, -20.0, 20.0), 0.05, 0.85);
            swing(2, 0.0, 0.05, 0.85);
            return;
        }
        now[0] -= up; // (the world's moved it at one go; it follows)
        for (int i = 0; i < 4; i++) {
            under[i] = Double.isNaN(under[i]) ? car.getY() - 0.45 : under[i];
        }
        if (inTheAir) {
            // Down on its springs.
            inTheAir = false;
            pace[0] -= Math.min(0.14, fall * 0.3);
            pace[1] += Math.min(3.0, fall * 6.0);
            fall = 0.0;
        }
        double[] spread = car.crushing().spread();
        double front = (under[0] + under[1]) / 2.0;
        double back = (under[2] + under[3]) / 2.0;
        double left = (under[0] + under[2]) / 2.0;
        double right = (under[1] + under[3]) / 2.0;
        swing(0, Mth.clamp((front + back) / 2.0 - car.getY(), -1.2, 0.6), 0.34, 0.5);
        swing(1, Mth.clamp(Math.toDegrees(Math.atan2(front - back, spread[0])), -STEEPEST, STEEPEST), 0.27, 0.64);
        swing(2, Mth.clamp(Math.toDegrees(Math.atan2(left - right, spread[1])), -STEEPEST, STEEPEST), 0.2, 0.62);
        // Springs are slow to it, but wheels don't go through what they're standing on.
        double tilt = Math.tan(Math.toRadians(now[1])) * spread[0] / 2.0;
        double frontIn = front - (car.getY() + now[0] + tilt) - 0.12;
        double backIn = back - (car.getY() + now[0] - tilt) - 0.12;
        if (frontIn > 0.0 || backIn > 0.0) {
            double a = Math.max(0.0, frontIn) * 0.7;
            double b = Math.max(0.0, backIn) * 0.7;
            now[0] += (a + b) / 2.0;
            now[1] = Mth.clamp(now[1] + Math.toDegrees(Math.atan2(a - b, spread[0])), -STEEPEST, STEEPEST);
        }
        now[0] = Mth.clamp(now[0], -1.7, 1.0);
    }

    private void swing(int i, double to, double stiff, double left) {
        pace[i] = (pace[i] + (to - now[i]) * stiff) * left;
        now[i] += pace[i];
        if (Math.abs(to - now[i]) < 1.0E-4 && Math.abs(pace[i]) < 1.0E-4) {
            now[i] = to;
            pace[i] = 0.0;
        }
    }

    /** Whether it's sitting any other way than the world has it. */
    public boolean isRiding() {
        return riding;
    }

    /** How far up it is, {@code partialTick} of the way through this tick. */
    public double up(float partialTick) {
        return Mth.lerp(partialTick, was[0], now[0]);
    }

    /** How it's turned from level, with its nose toward +z and its left toward +x. */
    public Quaternionf turned(float partialTick) {
        return new Quaternionf().rotateX((float) -Math.toRadians(Mth.lerp(partialTick, was[1], now[1])))
                .rotateZ((float) Math.toRadians(Mth.lerp(partialTick, was[2], now[2])));
    }

    /** Where {@code at}, a point of the car's (its left, up and ahead of its middle), has got to. */
    public Vec3 move(Vec3 at) {
        if (!riding) {
            return at;
        }
        return new Vec3(turned(1.0F).transform(at.toVector3f())).add(0.0, up(1.0F), 0.0);
    }
}
