package com.reiko.cars.setup;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.springs.BikeRide;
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

    /** On a motorcycle: how far each end of it is up on its springs, and not what they do between them. */
    private static final int FRONT = 0;
    private static final int BACK = 1;
    /** How far an ordinary one's front end goes down as it stops, and its back as it gets away; how far it comes up, with nothing on it; and the furthest it goes, down at the front and at the back, and up. */
    private static final double DIVES = 2.3;
    private static final double SQUATS = 1.5;
    private static final double TOPS_OUT = 1.3;
    private static final double[] DEEPEST = {3.2, 2.4};
    private static final double HIGHEST = 1.5;

    /** Once a tick. Gives it all to {@code car}'s stance, which moves everything that's on the body. */
    public void tick(CustomCar car, boolean shows) {
        Handling handling = car.handling();
        boolean bike = car.frame().isMotorcycle();
        float yaw = Mth.wrapDegrees(car.getYRot() - yawBefore);
        double pace = car.displaySpeed();
        double gained = pace - paceBefore;
        yawBefore = car.getYRot();
        paceBefore = pace;
        boolean ground = car.onGround() || Math.abs(car.getY() - car.yo) < 0.01;
        double drops = car.getY() - car.yo;
        boolean moves = shows && (handling.sways || bike) && !car.isPassenger() && !car.isOnLift() && !car.isOnDyno() && !car.stance().moves();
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
        if (bike) {
            ride(car, handling, ground, drops, pace, gained);
            return;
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

    /** The same for a motorcycle: down on its fork as it stops, and down on its tail as it goes. */
    private void ride(CustomCar car, Handling handling, boolean ground, double drops, double pace, double gained) {
        FrameKind frame = car.frame();
        Build build = car.build();
        BikeRide set = handling.bike;
        CustomPart fork = build.part(PartSlot.FRONT_SUSPENSION);
        pushed += (gained - pushed) * 0.3;
        double goes = Mth.clamp(pushed / PULLS, 0.0, 1.3);
        double stops = Mth.clamp(-pushed / STOPS, 0.0, 1.3);
        double leans = Math.min(1.0, Math.abs(Math.toRadians(Mth.wrapDegrees(car.getYRot() - car.yRotO)) * car.groundSpeed()) / CORNERS);
        if (ground && fell < -0.2) {
            speed[FRONT] += Math.max(-2.2, fell * 2.4);
            speed[BACK] += Math.max(-1.8, fell * 2.0);
        }
        fell = ground ? 0.0 : Math.min(drops, 0.0);
        if (car.onGround() && drops > 0.2 && drops < 1.2) {
            speed[FRONT] -= 0.9 * drops;
            speed[BACK] -= 0.5 * drops;
        }
        boolean air = !ground;
        boolean up = car.wheelie(1.0F) > 1.0F;
        // (What came in one piece goes by what sort it is: long legs are soft ones, and girders hardly move.)
        double soft = fork == null ? 1.0 : 1.0 + 0.35 * fork.stat("lift") - (fork.is("fork_girder") || fork.is("fork_springer") ? 0.35 : 0.0);
        double stiff = set != null && set.front.built ? set.front.stiff : 1.0 / soft;
        double damped = set != null && set.front.built ? Mth.clamp(set.front.damped(), 0.15, 2.0) : 0.9;
        swing(FRONT, fork == null ? 0.0 : air || up ? TOPS_OUT : (-DIVES * stops - 0.5 * leans + 0.6 * goes) / stiff, 1.5 * stiff, damped, -DEEPEST[FRONT], HIGHEST);
        if (frame.has(PartSlot.REAR_SUSPENSION)) {
            stiff = set != null && set.back.built ? set.back.stiff : 1.0 / (1.0 + 0.3 * Math.max(0.0, build.has(PartSlot.REAR_SUSPENSION) ? build.part(PartSlot.REAR_SUSPENSION).stat("lift") : 0.0));
            damped = set != null && set.back.built ? Mth.clamp(set.back.damped(), 0.15, 2.0) : 0.9;
            swing(BACK, air ? TOPS_OUT : (-SQUATS * goes - 0.5 * leans + 0.7 * stops - (up ? 0.6 : 0.0)) / stiff, 1.5 * stiff, damped, -DEEPEST[BACK], HIGHEST);
        } else {
            now[BACK] = speed[BACK] = 0.0; // (nothing gives on a hardtail but whoever's on it)
        }
        car.stance().sway((float) (now[FRONT] + now[BACK]) / 2.0F, (float) Math.atan2(now[FRONT] - now[BACK], frame.rearAxle - frame.frontAxle), 0.0F);
    }

    /** One tick on a spring that's {@code stiff}, with a shock that's {@code damped} of what it wants. */
    private void swing(int i, double to, double stiff, double damped, double most) {
        swing(i, to, stiff, damped, -most, most);
    }

    /** The same, that goes no further down than {@code least}, nor up than {@code most}. */
    private void swing(int i, double to, double stiff, double damped, double least, double most) {
        double k = Mth.clamp(0.075 * stiff, 0.02, 0.3);
        double drag = Mth.clamp(1.15 * damped, 0.12, 2.2) * Math.sqrt(k);
        speed[i] = (speed[i] + k * (to - now[i])) / (1.0 + drag);
        now[i] = Mth.clamp(now[i] + speed[i], least, most);
        if (Math.abs(now[i]) < 0.01 && Math.abs(speed[i]) < 0.004 && to == 0.0) {
            now[i] = speed[i] = 0.0;
        }
    }
}
