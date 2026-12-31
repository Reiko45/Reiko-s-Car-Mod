package com.reiko.cars.axles;

import com.reiko.cars.custom.AxleRoom;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import net.minecraft.util.Mth;

/**
 * How each wheel of a car with more than four of them is turned and has rolled, or of one whose wheels all turn, to look at: on a client. They
 * swing round from one {@link SteerMode} to the next, and a lifted axle goes up and down.
 */
public final class Wheels {
    /** How far a lifted axle's wheels come up, against how big round they are. */
    public static final float LIFTS = 0.42F;

    private final CustomCar car;
    /** From 0, where its wheels go as they usually do, to 1, where they're all turned to go nowhere. */
    private float spot;
    private float spotO;
    private boolean ring;
    /** How far the wheels on its right have rolled forward, turning where it stands; in blocks for each one out from its middle. */
    private float spun;
    private float spunO;
    private final float[] up = new float[AxleRoom.MOST];
    private final float[] upO = new float[AxleRoom.MOST];
    private final float[] rolled = new float[AxleRoom.MOST];
    private final float[] rolledO = new float[AxleRoom.MOST];
    private boolean seen;

    public Wheels(CustomCar car) {
        this.car = car;
    }

    /** Every tick, on a client: its back wheels have rolled {@code by} radians, and it's come round {@code degrees} to its left. */
    public void tick(float by, float degrees) {
        SteerMode mode = car.steerMode();
        spotO = spot;
        if (mode.isOnTheSpot() && (spot < 0.05F || ring == (mode == SteerMode.SPIN))) {
            ring = mode == SteerMode.SPIN;
            spot = Mth.approach(spot, 1.0F, 0.09F);
        } else {
            spot = Mth.approach(spot, 0.0F, 0.09F);
        }
        spunO = spun;
        if (ring && spot > 0.9F) {
            spun += degrees * Mth.DEG_TO_RAD;
        }
        int lifted = car.liftedAxles();
        for (int i = 0; i < up.length; i++) {
            float to = (lifted >> i & 1) != 0 ? 1.0F : 0.0F;
            upO[i] = up[i];
            up[i] = seen ? Mth.approach(up[i], to, 0.05F) : to;
            rolledO[i] = rolled[i];
            rolled[i] += up[i] > 0.2F ? 0.0F : by;
        }
        if (!seen) {
            System.arraycopy(up, 0, upO, 0, up.length);
            seen = true;
        }
    }

    /** How far up the {@code n}th axle past the second is, 0 on the road to 1. */
    public float up(int n, float partialTick) {
        return Mth.lerp(partialTick, upO[n], up[n]);
    }

    /** How far round {@code wheel} is, in radians to its left, where the front ones would be at {@code front} and the back ones at {@code back}. */
    public float turn(int wheel, float front, float back, float partialTick) {
        float usual = wheel < 2 ? front : wheel < 4 ? back : car.stats().axles.follows(wheel / 2 - 2, front, back);
        float round = Mth.lerp(partialTick, spotO, spot);
        if (round <= 0.0F || wheel >= 4 && (car.liftedAxles() >> wheel / 2 - 2 & 1) != 0) {
            return usual;
        }
        float ease = round * round * (3.0F - 2.0F * round);
        return Mth.lerp(ease, usual, target(wheel));
    }

    private float target(int wheel) {
        if (!ring) {
            return Mth.HALF_PI;
        }
        float[] hub = hub(wheel);
        return (float) Math.atan(-hub[2] / hub[0]);
    }

    private float[] hub(int wheel) {
        Layout layout = car.layout();
        return layout.hub(wheel);
    }

    /** How far {@code wheel}'s rolled forward, in radians, where the ones at its end have by {@code usual}. */
    public float roll(int wheel, float usual, float partialTick) {
        float base = wheel < 4 ? usual : Mth.lerp(partialTick, rolledO[wheel / 2 - 2], rolled[wheel / 2 - 2]);
        float round = Mth.lerp(partialTick, spunO, spun);
        if (round == 0.0F) {
            return base;
        }
        float[] hub = hub(wheel);
        return base + Math.signum(hub[0]) * round * (float) Math.hypot(hub[0], hub[2]) / (wheel < 2 ? car.frame().frontWheel : car.frame().rearWheel);
    }
}
