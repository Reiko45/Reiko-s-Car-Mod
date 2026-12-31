package com.reiko.cars.offroad;

import com.reiko.cars.car.CarEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * How a car sits on rough ground, to look at. As the world has it, a car's a level box that goes up in one piece; this puts each of its wheels
 * on the ground that's under it, tips its body to go with them as far as its springs are long, and lets it down into mud. Only in low range,
 * when it's crawling, does it lean; anything sinks. Only on clients: a car on the server is always level.
 */
public final class Lean {
    /** The furthest it tips, in degrees. */
    private static final float STEEPEST = 38.0F;
    private static final int UP = 0;
    private static final int NOSE = 1;
    private static final int SIDE = 2;
    /** Eight more: how far each wheel's up or down from where the body would have it. */
    private static final int WHEELS = 3;

    private final CarEntity car;
    private final double[] now = new double[11];
    private final double[] was = new double[11];
    private final double[] pace = new double[11];
    private boolean leaning;

    public Lean(CarEntity car) {
        this.car = car;
    }

    /** Once a tick, on a client. */
    public void tick() {
        System.arraycopy(now, 0, was, 0, now.length);
        boolean ground = car.footing().isLow() && !car.isPassenger() && !car.isOnLift() && !car.isStored() && !car.floats() && !car.isInWater() && car.maxUpStep() <= 1.0F;
        double sunk = car.isPassenger() ? 0.0 : car.footing().sunk() - over();
        if (!ground) {
            if (!leaning && sunk == 0.0) {
                return;
            }
            settle(UP, -sunk);
            for (int i = NOSE; i < now.length; i++) {
                settle(i, 0.0);
            }
            leaning = false;
            for (double part : now) {
                leaning |= Math.abs(part) > 1.0E-3;
            }
            if (!leaning) {
                java.util.Arrays.fill(now, 0.0);
            }
            return;
        }
        leaning = true;
        double moved = car.getY() - car.yo;
        now[UP] -= Mth.clamp(moved, -2.5, 2.5); // (the world's moved it at one go; it follows)
        double[] under = new double[8];
        double[][] feet = new double[8][];
        double radius = car.wheelRadius();
        Vec3 forward = car.forward();
        boolean climbing = car.footing().isClimbing();
        double way = car.displaySpeed() < -0.002 || car.footing().spinsBack() ? -1.0 : 1.0;
        int touching = 0;
        for (int wheel = 0; wheel < 8; wheel++) {
            if (!has(wheel)) {
                continue;
            }
            feet[wheel] = Terrain.foot(car, wheel);
            Vec3 at = Terrain.at(car, feet[wheel]);
            double top = Double.NaN;
            for (int bit = -1; bit <= 1; bit++) {
                // (It's round: what's ahead of or behind its middle gets it going up a little before it's there.)
                double height = Terrain.under(car.level(), at.add(forward.scale(bit * radius * 0.7)), 1.05, 2.3, FLOATS).height() - (bit == 0 ? 0.0 : radius * 0.29);
                top = Double.isNaN(top) || height > top ? Double.isNaN(height) ? top : height : top;
            }
            touching += Double.isNaN(top) || wheel >= 4 ? 0 : 1;
            under[wheel] = Double.isNaN(top) ? car.getY() - 0.6 : top;
            if (climbing && (way > 0.0) == (wheel < 2)) {
                under[wheel] = Math.max(under[wheel], car.getY() + 0.05); // on the face of what it's going up
            }
        }
        if (touching == 0) {
            // In the air, everything hangs.
            swing(UP, 0.0, 0.25, 0.5);
            swing(NOSE, Mth.clamp(moved * 30.0, -18.0, 18.0), 0.05, 0.85);
            swing(SIDE, 0.0, 0.05, 0.85);
            for (int wheel = 0; wheel < 8; wheel++) {
                swing(WHEELS + wheel, -travel() * 0.6, 0.3, 0.5);
            }
            return;
        }
        boolean bike = car.carType().isBike();
        double front = (under[0] + under[1]) / 2.0;
        double back = (under[2] + under[3]) / 2.0;
        double left = (under[0] + under[2]) / 2.0;
        double right = (under[1] + under[3]) / 2.0;
        double base = Math.max(0.5, feet[0][1] - feet[2][1]);
        double track = Math.max(0.5, feet[2][0] - feet[3][0]);
        // How much of the unevenness its springs take up, before the body has to.
        double slope = Math.toDegrees(Math.atan2(front - back, base));
        double bank = bike ? 0.0 : Math.toDegrees(Math.atan2(left - right, track));
        double middle = (feet[0][1] + feet[2][1]) / 2.0; // (its wheels aren't quite either side of its middle)
        double tan = Math.tan(Math.toRadians(now[NOSE]));
        swing(UP, Mth.clamp((front + back) / 2.0 - tan * middle - car.getY(), -2.2, 1.0) - sunk, 0.36, 0.48);
        swing(NOSE, Mth.clamp(slope, -STEEPEST, STEEPEST), 0.24, 0.62);
        swing(SIDE, Mth.clamp(bank * (1.0 - travel() * 0.9), -STEEPEST, STEEPEST), 0.18, 0.62);
        double bankNow = Math.tan(Math.toRadians(now[SIDE]));
        for (int wheel = 0; wheel < 8; wheel++) {
            if (feet[wheel] == null) {
                continue; // (it stands on the ones at its ends: what's between them only goes along)
            }
            double body = car.getY() + now[UP] + sunk + tan * feet[wheel][1] + bankNow * feet[wheel][0];
            swing(WHEELS + wheel, bike ? 0.0 : Mth.clamp(under[wheel] - body, -travel(), travel()), 0.45, 0.42);
        }
        // Springs are slow to it, but its wheels don't go through what they're standing on.
        double frontIn = front - (car.getY() + now[UP] + sunk + tan * feet[0][1]) - 0.15;
        double backIn = back - (car.getY() + now[UP] + sunk + tan * feet[2][1]) - 0.15;
        if (frontIn > 0.0 || backIn > 0.0) {
            double a = Math.max(0.0, frontIn) * 0.6;
            double b = Math.max(0.0, backIn) * 0.6;
            now[UP] += (a + b) / 2.0;
            now[NOSE] = Mth.clamp(now[NOSE] + Math.toDegrees(Math.atan2(a - b, base)), -STEEPEST, STEEPEST);
        }
    }

    /** How far up a snowmobile is on the snow that's lying there, which the game would have it go through: the first layer of it's in nobody's way. */
    private double over() {
        return car.carType().isSled() && car.level().getBlockState(car.blockPosition()).is(com.reiko.cars.weather.RoadWeather.SNOW_COVER) ? 0.115 : 0.0;
    }

    /** (It isn't for how it drives: any will do.) */
    private static final Tread FLOATS = new Tread(1.0, 1.0, 1.0, 0.0, 1.0);

    /** How far its wheels go up and down, in blocks. */
    private double travel() {
        if (car instanceof com.reiko.cars.custom.CustomCar toy && toy.frame().toy == com.reiko.cars.custom.FrameKind.Toy.KART) {
            return 0.0; // (it has no springs)
        }
        return 0.12 + 0.5 * Mth.clamp(car.clearance(), 0.0, 0.4);
    }

    /** Whether it has a wheel {@code wheel}: past the fourth, few do. */
    private boolean has(int wheel) {
        return wheel < 4 || car instanceof com.reiko.cars.custom.CustomCar custom && custom.frame() != null && !Float.isNaN(custom.layout().extraAxle(wheel / 2 - 2));
    }

    private void swing(int i, double to, double stiff, double left) {
        pace[i] = (pace[i] + (to - now[i]) * stiff) * left;
        now[i] += pace[i];
    }

    private void settle(int i, double to) {
        pace[i] = 0.0;
        now[i] += (to - now[i]) * 0.3;
    }

    /** Whether it's sitting any other way than the world has it. */
    public boolean isLeaning() {
        return leaning;
    }

    /** How far up it is, in blocks: down, if it's sunk. */
    public double up(float partialTick) {
        return Mth.lerp(partialTick, was[UP], now[UP]);
    }

    /** How far its nose is up, and its left side, in degrees. */
    public float nose(float partialTick) {
        return (float) Mth.lerp(partialTick, was[NOSE], now[NOSE]);
    }

    public float side(float partialTick) {
        return (float) Mth.lerp(partialTick, was[SIDE], now[SIDE]);
    }

    /** How far wheel {@code wheel} is up from where the body would have it, in blocks. */
    public float wheel(int wheel, float partialTick) {
        return leaning ? (float) Mth.lerp(partialTick, was[WHEELS + wheel], now[WHEELS + wheel]) : 0.0F;
    }

    /** How it's turned from level, with its nose toward +z and its left toward +x. */
    public Quaternionf turned(float partialTick) {
        return new Quaternionf().rotateX(-nose(partialTick) * Mth.DEG_TO_RAD).rotateZ(side(partialTick) * Mth.DEG_TO_RAD);
    }

    /** Where {@code at}, somebody's seat in it, has got to: their eyes are what has to stay in the right place in it. */
    public Vec3 seat(Vec3 at) {
        if (!leaning) {
            return at;
        }
        return new Vec3(turned(1.0F).transform(at.add(0.0, EYES, 0.0).toVector3f())).add(0.0, up(1.0F) - EYES, 0.0);
    }

    private static final double EYES = 1.0;
}
