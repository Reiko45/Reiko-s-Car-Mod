package com.reiko.cars.weather;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Spray off the tires, on clients: water thrown up behind the wheels on a wet road and snow on a snowy one, more the
 * faster the car goes. Nothing below a crawl, or on a dry road or ice. And what off-road toys dig up, wherever they go.
 */
public final class TireSpray {
    /** Below this speed (blocks a tick) there's no spray. */
    static final double FROM = 0.12;

    private TireSpray() {
    }

    /** One client tick of spray from {@code car}, going {@code speed} blocks a tick (backwards is negative). */
    public static void tick(CarEntity car, double speed) {
        Level level = car.level();
        if (!level.isClientSide || !car.onGround() || Math.abs(speed) < FROM || car.isPassenger()) {
            return;
        }
        if (car.carType().isToy() && car.isEngineRunning()) {
            roost(car, speed);
        }
        RoadWeather.Condition road = RoadWeather.at(car);
        if (road == RoadWeather.Condition.DRY || road == RoadWeather.Condition.ICE || road == RoadWeather.Condition.BLACK_ICE) {
            return;
        }
        boolean snow = road == RoadWeather.Condition.SNOW;
        RandomSource random = car.getRandom();
        CarType type = car.carType();
        Vec3 forward = car.forward();
        Vec3 left = new Vec3(forward.z, 0.0, -forward.x);
        double back = Math.signum(speed);
        double pace = Math.min(1.0, Math.abs(speed) / 0.6);
        // The wheels that throw it: the back pair (going forward) or the front pair (reversing); a bike's one.
        double axle = -back * type.length * 0.32;
        double[] sides = type.isBike() || type.isSled() ? new double[] {0.0} : new double[] {type.width * 0.38, -type.width * 0.38};
        ParticleOptions drop = snow ? ParticleTypes.SNOWFLAKE : ParticleTypes.SPLASH;
        for (double side : sides) {
            int count = (int) (pace * 7.0) + (random.nextFloat() < pace * 7.0 % 1.0 ? 1 : 0);
            Vec3 wheel = car.position().add(forward.scale(axle - back * 0.3)).add(left.scale(side));
            for (int i = 0; i < count; i++) {
                // Thrown back off the tire (a splash given no upward speed of its own flies the way it's thrown).
                double out = 0.12 + random.nextDouble() * 0.25 * (0.5 + pace);
                // (off the top of any snow on the road, or it's drawn dark, inside the snow)
                level.addParticle(drop, wheel.x + random.nextGaussian() * 0.12, car.getY() + (snow ? 0.3 : 0.1) + random.nextDouble() * 0.2,
                        wheel.z + random.nextGaussian() * 0.12, -forward.x * back * out + random.nextGaussian() * 0.05, snow ? 0.08 : 0.0,
                        -forward.z * back * out + random.nextGaussian() * 0.05);
            }
            if (pace > 0.3 && random.nextInt(snow ? 3 : 2) == 0) {
                // a fine mist (or powder) off the road at speed
                level.addParticle(ParticleTypes.CLOUD, wheel.x + random.nextGaussian() * 0.2, car.getY() + (snow ? 0.4 : 0.2), wheel.z + random.nextGaussian() * 0.2,
                        -forward.x * back * 0.04, 0.015, -forward.z * back * 0.04);
            }
        }
    }

    /** What an off-road toy's back wheels, or a snowmobile's track, dig up and throw out behind on ground that's loose: the more of it, the faster it goes. */
    private static void roost(CarEntity car, double speed) {
        Level level = car.level();
        BlockState on = level.getBlockState(car.blockPosition());
        BlockState ground = on.is(RoadWeather.SNOW_COVER) ? on : level.getBlockState(car.getOnPos());
        boolean sled = car.carType().isSled();
        boolean snow = ground.is(RoadWeather.SNOW_COVER) || ground.is(BlockTags.SNOW);
        if (!ground.is(CarEntity.OFF_ROAD) || sled && !snow || ground.is(Blocks.GRASS_BLOCK)) {
            return;
        }
        RandomSource random = car.getRandom();
        double pace = Math.min(1.0, Math.abs(speed) / 0.7);
        Vec3 forward = car.forward().scale(Math.signum(speed));
        Vec3 left = car.left();
        ParticleOptions dug = new BlockParticleOption(ParticleTypes.BLOCK, snow ? Blocks.SNOW_BLOCK.defaultBlockState() : ground);
        double back = car.carType().length * (sled ? 0.46 : 0.34);
        double[] sides = sled ? new double[] {0.0} : new double[] {car.carType().width * 0.38, -car.carType().width * 0.38};
        double lift = 0.12 + (sled ? 0.3 : 0.16) * pace;
        for (double side : sides) {
            Vec3 wheel = car.position().add(forward.scale(-back)).add(left.scale(side));
            for (int i = 0; i < (int) (pace * (sled ? 8.0 : 3.5) + random.nextDouble()); i++) {
                level.addParticle(dug, wheel.x + random.nextGaussian() * 0.08, car.getY() + 0.15 + random.nextDouble() * 0.15, wheel.z + random.nextGaussian() * 0.08,
                        -forward.x * lift * 0.8 + random.nextGaussian() * 0.04, lift, -forward.z * lift * 0.8 + random.nextGaussian() * 0.04);
            }
            if (snow && sled) {
                for (int i = 0; i < 1 + (int) (pace * 5.0); i++) {
                    level.addParticle(ParticleTypes.SNOWFLAKE, wheel.x + random.nextGaussian() * 0.15, car.getY() + 0.3 + random.nextDouble() * 0.4, wheel.z + random.nextGaussian() * 0.15,
                            -forward.x * 0.18 + random.nextGaussian() * 0.06, 0.06 + lift * 0.4, -forward.z * 0.18 + random.nextGaussian() * 0.06);
                }
            }
        }
    }
}
