package com.reiko.cars.wild;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** A car with a hull or floats, in the water: whether it's floating, and how it goes. */
public final class Afloat {
    /** How fast it turns, in degrees a tick, for one that steers as well as most. */
    private static final double TURN = 2.3;

    private final CustomCar car;
    /** How high the water is where it is; and whether it's holding it up. */
    private double surface = Double.NaN;
    private boolean afloat;

    public Afloat(CustomCar car) {
        this.car = car;
    }

    public boolean isAfloat() {
        return afloat;
    }

    /** Once a tick, before it moves: finds out how deep it's in. */
    public void look() {
        WildStats wild = car.stats().wild;
        boolean was = afloat;
        afloat = false;
        surface = Double.NaN;
        if (!wild.afloat || car.isPassenger() || car.isOnDyno()) {
            return;
        }
        Vec3 forward = car.forward().scale(car.carType().length * 0.38);
        Vec3 left = car.left().scale(car.carType().width * 0.38);
        int wet = 0;
        double sum = 0.0;
        for (int i = 0; i < 5; i++) {
            double ahead = i == 4 ? 0.0 : i < 2 ? 1.0 : -1.0;
            double side = i == 4 ? 0.0 : i % 2 == 0 ? 1.0 : -1.0;
            double at = Ground.water(car.level(), car.getX() + forward.x * ahead + left.x * side, car.getZ() + forward.z * ahead + left.z * side, car.getY() + 2.2,
                    car.getY() - 0.4);
            if (!Double.isNaN(at)) {
                wet++;
                sum += at;
            }
        }
        if (wet >= 3) {
            surface = sum / wet;
            // It's lifted off the bottom once it's in as deep as it floats; in less than that it's driving.
            afloat = surface - car.getY() > wild.draft - (was ? 0.18 : 0.04);
        }
    }

    /** How fast it goes up or down next, falling at {@code vy}: to where it floats, and it rides there. */
    public double rise(double vy) {
        double wants = surface - car.stats().wild.draft - car.getY();
        return Mth.clamp(vy * 0.7 + wants * 0.17, -0.3, 0.24);
    }

    /** How fast it goes next, from {@code speed}: with its driver holding forward, back, the brake or none of them, and the engine running or not. */
    public double pace(double speed, boolean forward, boolean back, boolean brake, boolean engine) {
        double swims = car.stats().wild.swims * com.reiko.cars.config.CarsConfig.get(com.reiko.cars.config.CarsConfig.SPEED);
        if (brake) {
            return speed * 0.93;
        }
        if (!engine || forward == back) {
            return speed * 0.978;
        }
        double wants = forward ? swims : -swims * 0.45;
        return speed + (wants - speed) * (Math.abs(speed) > Math.abs(wants) ? 0.02 : 0.034);
    }

    /** How far it turns this tick, in degrees, steered {@code steering} of the way over. */
    public double turn(double speed, double steering, boolean engine) {
        double way = Mth.clamp(speed / 0.13, -1.0, 1.0);
        // (A propeller's wash on the rudder, or a wheel pulling harder on one side, brings it round a little even from a standstill.)
        double least = engine ? 0.16 : 0.0;
        return steering * TURN * car.stats().wild.helm * (Math.abs(way) < least ? Math.copySign(least, speed < -0.01 ? -1.0 : 1.0) : way);
    }

    /** The bow wave, the wake and what the propeller throws up. On a client, once a tick. */
    public void splash() {
        double speed = car.displaySpeed();
        if (!afloat || Double.isNaN(surface)) {
            return;
        }
        RandomSource random = car.getRandom();
        double fast = Math.abs(speed);
        Vec3 forward = car.forward();
        Vec3 left = car.left();
        double half = car.carType().length / 2.0;
        double wide = car.carType().width / 2.0;
        double y = surface + 0.04;
        Vec3 middle = new Vec3(car.getX(), y, car.getZ());
        if (fast > 0.06) {
            double way = Math.signum(speed);
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < 1 + (int) (fast * 7.0); i++) {
                    double back = random.nextDouble();
                    Vec3 at = middle.add(forward.scale(way * half * (0.95 - 0.9 * back))).add(left.scale(side * wide * (0.55 + 0.45 * Math.min(1.0, back * 3.0))));
                    Vec3 out = left.scale(side * (0.06 + 0.2 * fast)).add(forward.scale(way * 0.12 * fast));
                    car.level().addParticle(ParticleTypes.SPLASH, at.x, at.y, at.z, out.x, 0.06 + 0.22 * fast, out.z);
                }
                if (random.nextFloat() < fast * 2.0F) {
                    Vec3 at = middle.add(forward.scale(-way * half * (0.8 + 0.4 * random.nextDouble()))).add(left.scale(side * wide * random.nextDouble()));
                    car.level().addParticle(ParticleTypes.CLOUD, at.x, at.y, at.z, 0.0, 0.005, 0.0);
                }
            }
        }
        CustomPart drive = car.build().part(PartSlot.WATER_DRIVE);
        if (drive == null || !car.isEngineRunning() || fast < 0.03) {
            return;
        }
        Vec3 stern = middle.add(forward.scale(-half - 0.15));
        if (drive.is("waterdrive_jet")) {
            for (int i = 0; i < 3 + (int) (fast * 10.0); i++) {
                car.level().addParticle(ParticleTypes.SPLASH, stern.x + (random.nextDouble() - 0.5) * 0.3, y + 0.1 + random.nextDouble() * 0.2, stern.z + (random.nextDouble() - 0.5) * 0.3,
                        -forward.x * 0.5, 0.2 + 0.2 * fast, -forward.z * 0.5);
            }
        } else if (drive.is("waterdrive_paddle")) {
            for (int i = 0; i < 4; i++) {
                Vec3 at = stern.add(left.scale((random.nextDouble() - 0.5) * wide * 1.7));
                car.level().addParticle(ParticleTypes.SPLASH, at.x, y + random.nextDouble() * 0.5, at.z, -forward.x * 0.15, 0.16, -forward.z * 0.15);
            }
        }
        for (int i = 0; i < 2; i++) {
            Vec3 at = stern.add(left.scale((random.nextDouble() - 0.5) * wide)).add(forward.scale(-random.nextDouble() * 0.6));
            car.level().addParticle(ParticleTypes.BUBBLE, at.x, y - 0.25, at.z, -forward.x * 0.2, 0.05, -forward.z * 0.2);
        }
    }
}
