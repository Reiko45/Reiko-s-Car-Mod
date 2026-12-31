package com.reiko.cars.wild;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * A monster truck, or a tank on steel tracks, driving over cars. It isn't stopped by one it may crush: each of its wheels climbs up over
 * the car as it comes to it, and the car's flattened under them, a little by the weight alone, more with every pass, and most of all by
 * coming down on it out of the air.
 *
 * <p>Where it goes is worked out by whoever's driving it; what becomes of the cars, by the server.
 */
public final class Crushing {
    /** Anything taller than this it drives into, not over, in blocks. */
    private static final float TALLEST = 2.35F;
    /** How flat the weight of it alone gets a car, for one that crushes as hard as can be; and how quickly, a tick. */
    private static final double WEIGHT = 0.5;
    private static final double SINKS = 0.07;
    /** What each wheel adds for every block it rolls over it. */
    private static final double ROLLED = 0.028;
    /** What coming down on it at a block a tick adds. */
    private static final double LANDED = 0.95;
    /** Falling slower than this isn't landing on it. */
    private static final double DROP = 0.18;

    private final CustomCar truck;
    /** Where each corner of it stands, in blocks: to its left, and ahead of its middle. */
    private final double[][] feet = new double[4][];
    private Object feetFor;
    /** Half as wide as its tires are, or its tracks. */
    private double wide;
    private double lastY = Double.NaN;
    private double fell;
    /** Whether it's standing on a car now. */
    private boolean up;
    /** Whether it was on its way up onto one a tick ago. */
    private boolean lifted;
    private int crushed;

    public Crushing(CustomCar truck) {
        this.truck = truck;
    }

    public boolean isUp() {
        return up;
    }

    // ---- which cars ----

    /** Whether {@code truck} goes over {@code entity} instead of into it. */
    public static boolean goesOver(CustomCar truck, Entity entity) {
        if (!(entity instanceof CarEntity car) || truck.stats().wild.crush <= 0.0 || !CarsConfig.get(CarsConfig.CRUSHING)) {
            return false;
        }
        if (car == truck || car.isPassenger() || truck.isPassenger() || car.tall() > TALLEST || car.carType().isMachine() || car.carType().isTractor()) {
            return false;
        }
        if (CarsConfig.get(CarsConfig.CRUSH_ANYONES)) {
            return true;
        }
        return truck.getControllingPassenger() instanceof Player driver ? car.canManage(driver) : car.owner() == null || car.owner().equals(truck.owner());
    }

    private List<CarEntity> near() {
        return truck.level().getEntitiesOfClass(CarEntity.class, truck.getBoundingBox().inflate(truck.length() / 2.0 + 1.5, 1.5, truck.length() / 2.0 + 1.5),
                car -> goesOver(truck, car));
    }

    // ---- how high it stands ----

    /** Where corner {@code corner} (0 front left, 1 front right, 2 rear left, 3 rear right) of it stands on the ground. */
    double[] foot(int corner) {
        if (feetFor != truck.layout()) {
            feetFor = truck.layout();
            Tracks.Loop track = Tracks.loop(truck.frame(), truck.build(), 0);
            wide = track != null ? track.width / 32.0 : 0.3;
            for (int i = 0; i < 4; i++) {
                float[] hub = truck.layout().hub(i);
                Tracks.Loop loop = Tracks.covers(truck.build(), i) ? Tracks.loop(truck.frame(), truck.build(), i % 2) : null;
                // (Layouts have x to the right and z to the back, in pixels.)
                feet[i] = new double[] {-hub[0] / 16.0, -(loop == null ? hub[2] : i < 2 ? loop.front : loop.back) / 16.0};
            }
        }
        double[] at = feet[corner];
        Vec3 forward = truck.forward();
        Vec3 left = truck.left();
        return new double[] {truck.getX() + left.x * at[0] + forward.x * at[1], truck.getZ() + left.z * at[0] + forward.z * at[1]};
    }

    /** How far apart its front and back feet are, and its left and right ones. */
    double[] spread() {
        foot(0);
        return new double[] {Math.max(0.5, feet[0][1] - feet[2][1]), Math.max(0.5, feet[2][0] - feet[3][0])};
    }

    /** How big round it is where it meets a car: how soon it starts to climb. */
    private double climbs() {
        return Math.max(0.55, truck.layout().hub(0)[1] / 16.0) * 1.15 + 0.25;
    }

    /** How high {@code car}'s top is at (x, z), over its own feet, for a wheel that starts to climb {@code early} blocks before it; 0 off it. */
    double top(CarEntity car, double x, double z, double early) {
        double dx = x - car.getX();
        double dz = z - car.getZ();
        Vec3 forward = car.forward();
        Vec3 left = car.left();
        double along = Math.abs(dx * forward.x + dz * forward.z);
        double across = Math.abs(dx * left.x + dz * left.z);
        double half = car.length() / 2.0;
        double off = Math.hypot(Math.max(0.0, along - half * 0.94), Math.max(0.0, across - car.across() / 2.0 * 0.92 - wide));
        if (off >= early) {
            return 0.0;
        }
        // Its hood and trunk are lower than its roof, until it's all as flat as each other.
        float flat = car.condition().damage().roof();
        double cabin = smooth((0.72 - along / half) / 0.3);
        double tall = car.tall() * (0.64 + 0.36 * cabin);
        double least = car.tall() * 0.34;
        double left0 = least + Math.max(0.0, tall - least) * (1.0 - 0.8 * flat);
        return left0 * smooth(1.0 - off / early);
    }

    private static double smooth(double t) {
        double in = Mth.clamp(t, 0.0, 1.0);
        return in * in * (3.0 - 2.0 * in);
    }

    /** How high the ground is under one of its corners, or the car that's there; NaN if there's neither. */
    double under(int corner, List<CarEntity> cars, double climbs) {
        double[] at = foot(corner);
        double ground = Ground.under(truck.level(), at[0], at[1], truck.getY() + truck.maxUpStep() + 0.05, truck.getY() - 2.6);
        for (CarEntity car : cars) {
            double top = top(car, at[0], at[1], climbs);
            if (top > 0.0) {
                ground = Double.isNaN(ground) ? car.getY() + top : Math.max(ground, car.getY() + top);
            }
        }
        return ground;
    }

    /** The heights under all four, as big round as it is there: up a step a little before it's at it. The cars near it are looked up. */
    double[] under() {
        List<CarEntity> cars = truck.stats().wild.crush > 0.0 ? near() : List.of();
        double climbs = climbs();
        double[] out = new double[4];
        for (int i = 0; i < 4; i++) {
            out[i] = under(i, cars, climbs);
            double[] at = foot(i);
            for (int way = -1; way <= 1; way += 2) {
                double ground = Ground.under(truck.level(), at[0] + truck.forward().x * 0.4 * way, at[1] + truck.forward().z * 0.4 * way,
                        truck.getY() + truck.maxUpStep() + 0.05, truck.getY() - 2.6) - 0.15;
                out[i] = Double.isNaN(out[i]) || ground > out[i] ? ground : out[i];
            }
        }
        return out;
    }

    /** How high the cars under it hold it up, or NaN with no wheel on one. */
    private double held() {
        List<CarEntity> cars = near();
        if (cars.isEmpty()) {
            return Double.NaN;
        }
        double climbs = climbs();
        boolean any = false;
        double sum = 0.0;
        for (int i = 0; i < 4; i++) {
            double[] at = foot(i);
            for (CarEntity car : cars) {
                any |= top(car, at[0], at[1], climbs) > 0.02;
            }
            double under = under(i, cars, climbs);
            sum += Double.isNaN(under) ? truck.getY() : under;
        }
        return any ? sum / 4.0 : Double.NaN;
    }

    /** Before it drives, on whichever side works out where it goes: whether it has cars under its wheels to drive on. */
    public boolean stand() {
        up = false;
        if (truck.stats().wild.crush <= 0.0) {
            return false;
        }
        double held = held();
        up = !Double.isNaN(held) && held > truck.getY() - 0.12;
        return up;
    }

    /** After it's worked out where it's going next, at {@code speed}: {@code vy}, or what keeps it up on what's under it. */
    public double climb(double vy, double speed) {
        double held = truck.stats().wild.crush <= 0.0 ? Double.NaN : held();
        double needs = Double.isNaN(held) ? -1.0 : held - truck.getY();
        if (needs > vy) {
            lifted = true;
            return Math.min(needs * 0.75, 0.42);
        }
        if (lifted) {
            // Over the top: flat out, it takes off from there; at a crawl it only tips over.
            lifted = false;
            return Math.min(vy, Math.max(needs, Math.abs(speed) * 0.32 - 0.08));
        }
        return vy;
    }

    // ---- what it does to them ----

    /** Once a tick on the server, having gone {@code moved} blocks. */
    public void press(double moved) {
        double y = truck.getY();
        double down = Double.isNaN(lastY) ? 0.0 : lastY - y;
        lastY = y;
        double strength = truck.stats().wild.crush;
        if (strength <= 0.0) {
            up = false;
            return;
        }
        fell = down > DROP ? Math.max(fell, down) : down > 0.02 ? fell : fell * 0.5;
        boolean on = false;
        for (CarEntity car : near()) {
            int wheels = 0;
            for (int i = 0; i < 4; i++) {
                double[] at = foot(i);
                wheels += top(car, at[0], at[1], 0.12) > 0.02 && y > car.getY() + 0.05 ? 1 : 0;
            }
            double over = y - car.getY() - car.tall();
            if (wheels == 0 || over > 0.5) {
                continue;
            }
            on = true;
            float roof = car.condition().damage().roof();
            double flat = roof;
            double most = Math.min(1.0, strength + 0.15);
            if (car instanceof com.reiko.cars.custom.CustomCar custom && custom.stats().cage != null) {
                most *= 1.0 - 0.65 * custom.stats().cage.guard(com.reiko.cars.cage.CageTest.Hit.ROOF); // (it stands on the bars over their heads)
            }
            if (roof < WEIGHT * strength) {
                flat = Math.min(WEIGHT * strength, flat + SINKS * wheels * 0.5);
            }
            flat += ROLLED * strength * wheels * moved;
            if (fell > DROP && !up) {
                flat += LANDED * strength * (fell - DROP * 0.5);
            }
            if (Math.min(most, flat) > roof) {
                car.flatten((float) Math.min(most, flat), truck.getControllingPassenger());
                if (roof < 0.5F && flat >= 0.5F && truck.getControllingPassenger() instanceof ServerPlayer driver) {
                    crushed++;
                    CarAdvancements.award(driver, "crushed_car");
                    if (crushed == 5) {
                        CarAdvancements.award(driver, "car_crusher");
                    }
                }
            }
        }
        if (on) {
            fell = 0.0;
        }
        up = on;
    }
}
