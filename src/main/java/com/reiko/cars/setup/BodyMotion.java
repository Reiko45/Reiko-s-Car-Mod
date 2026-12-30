package com.reiko.cars.setup;

import com.reiko.cars.custom.CustomCar;
import net.minecraft.util.Mth;

/**
 * How a custom car's body moves about on its springs as it's driven, to look at: over to the outside of a corner, down in front as it stops, down
 * behind as it goes, and up and down after a drop. How far is for its springs and its sway bars, and how soon it's over for its shocks. Only on
 * clients; how it drives is worked out by itself, in {@link Handling}.
 */
public final class BodyMotion {
    private static final int UP = 0;
    private static final int NOSE = 1;
    private static final int SIDE = 2;
    /** What an ordinary car corners with, and gets away and stops with, in blocks a tick a tick. */
    private static final double CORNERS = 0.035;
    private static final double PULLS = 0.011;
    private static final double STOPS = 0.034;
    /** The furthest it goes, in pixels and in degrees. */
    private static final double FURTHEST = 3.5;
    private static final double NOSE_MOST = 5.0;
    private static final double SIDE_MOST = 10.0;

    /** Pixels up, and degrees its nose and its right side are up. */
    private final double[] now = new double[3];
    private final double[] speed = new double[3];
    private double paceBefore;
    private double sideways;
    private double pushed;
    private float yawBefore;
    private double fell;
    private boolean started;

    /** Once a tick. Gives it all to {@code car}'s stance, which moves everything that's on the body. */
    public void tick(CustomCar car, boolean shows) {
        Handling handling = car.handling();
        float yaw = Mth.wrapDegrees(car.getYRot() - yawBefore);
        double pace = car.displaySpeed();
        double gained = pace - paceBefore;
        yawBefore = car.getYRot();
        paceBefore = pace;
        boolean ground = car.onGround() || Math.abs(car.getY() - car.yo) < 0.01;
        double drops = car.getY() - car.yo;
        boolean moves = shows && handling.sways && !car.isPassenger() && !car.isOnLift() && !car.isOnDyno() && !car.stance().moves();
        if (!moves || !started || Math.abs(yaw) > 40.0F || Math.abs(gained) > 0.4) {
            started = moves;
            sideways = pushed = fell = 0.0;
            if (!moves) {
                java.util.Arrays.fill(now, 0.0);
                java.util.Arrays.fill(speed, 0.0);
                car.stance().sway(0.0F, 0.0F, 0.0F);
                return;
            }
        }
        // (What it's seen to do comes in fits and starts, another player's car more than one's own.)
        sideways += (Math.toRadians(yaw) * car.groundSpeed() * Math.signum(pace) - sideways) * 0.3;
        pushed += (gained - pushed) * 0.3;
        double heavy = Mth.clamp(car.stats().mass / 1300.0, 0.5, 2.5);
        double roll = handling.roll * Mth.clamp(sideways / CORNERS, -1.3, 1.3);
        double nose = pushed > 0.0 ? 0.6 * handling.dive * Math.min(1.3, pushed / PULLS) : handling.dive * Math.max(-1.3, pushed / STOPS);
        double stiff = (handling.front.spring + handling.back.spring) / 2.0;
        double damped = Math.min(handling.front.damped, handling.back.damped);
        double leans = stiff + (handling.front.bar + handling.back.bar) / 2.0;
        if (ground && fell < -0.25) { // down it comes
            speed[UP] += Math.max(-2.4, fell * 2.2 / Math.sqrt(stiff));
        }
        fell = ground ? 0.0 : Math.min(drops, 0.0);
        // Going up a step, it's thrown up after it.
        if (car.onGround() && drops > 0.2 && drops < 1.2) {
            speed[UP] -= 0.5 * drops;
            speed[NOSE] += 1.2 * drops;
        }
        swing(UP, 0.0, stiff / heavy, damped, FURTHEST);
        swing(NOSE, ground ? nose : 0.0, stiff / heavy, damped, NOSE_MOST);
        swing(SIDE, ground ? roll : 0.0, leans / heavy, damped, SIDE_MOST);
        car.stance().sway((float) now[UP], (float) Math.toRadians(now[NOSE]), (float) Math.toRadians(now[SIDE]));
    }

    /** One tick on a spring that's {@code stiff}, with a shock that's {@code damped} of what it wants. */
    private void swing(int i, double to, double stiff, double damped, double most) {
        double k = Mth.clamp(0.075 * stiff, 0.02, 0.3);
        double drag = Mth.clamp(1.15 * damped, 0.12, 2.2) * Math.sqrt(k);
        speed[i] = (speed[i] + k * (to - now[i])) / (1.0 + drag);
        now[i] = Mth.clamp(now[i] + speed[i], -most, most);
        if (Math.abs(now[i]) < 0.01 && Math.abs(speed[i]) < 0.004 && to == 0.0) {
            now[i] = speed[i] = 0.0;
        }
    }
}
