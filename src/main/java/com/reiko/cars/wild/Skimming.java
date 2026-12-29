package com.reiko.cars.wild;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.weather.RoadWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What only a snowmobile does: it flies over snow and ice and crawls over anything else, and flat out it goes right across water, until somebody lets go of the gas. */
public final class Skimming {
    /** How fast it has to be going to stay on top of the water when it gets to it, and once it's out there, in blocks a tick. */
    public static final double STARTS = 0.5;
    public static final double STAYS = 0.34;
    /** How far over the water it goes. */
    private static final double OVER = 0.05;
    /** How far across it has to get for it to count. */
    private static final double FAR = 12.0;
    /** How long it's driven on bare ground before it says what's wrong, in ticks. */
    private static final int COMPLAINS = 60;

    private final CustomCar car;
    private boolean skimming;
    private double crossed;
    private int bare;

    public Skimming(CustomCar car) {
        this.car = car;
    }

    /** How fast it goes on what's under it, as a share of what it'd do on a hard, flat floor with snow on. */
    public double surface() {
        return onSnow() ? 1.0 : car.isOffRoad() ? 0.5 : 0.38; // (grass is nearly as slippery as it looks, and stone isn't at all)
    }

    /** Whether it's on something its skis like. */
    public boolean onSnow() {
        BlockPos on = car.getOnPos();
        return slides(car.level().getBlockState(on)) || slides(car.level().getBlockState(car.blockPosition())) || slides(car.level().getBlockState(on.above()));
    }

    private static boolean slides(BlockState ground) {
        return ground.is(RoadWeather.SNOW_COVER) || ground.is(BlockTags.SNOW) || ground.is(BlockTags.ICE) || ground.is(RoadWeather.THIN_ICE);
    }

    public boolean isSkimming() {
        return skimming;
    }

    /** How far it has to go up or down this tick to stay on top of the water, at {@code speed} and with its driver on the {@code gas} or not; NaN if there's none, or it doesn't. */
    public double hold(double speed, boolean gas) {
        double water = car.carType().isSled() && gas && speed >= (skimming ? STAYS : STARTS) ? Ground.water(car.level(), car.getX(), car.getZ(), car.getY() + 0.9, car.getY() - 0.7) : Double.NaN;
        skimming = !Double.isNaN(water);
        return skimming ? Math.clamp(water + OVER - car.getY(), -0.35, 0.5) : Double.NaN;
    }

    /** Tells whoever's at the handlebars that it's snow it wants, when they've been on the gas a while without any. On their own client, once a tick. */
    public void mind(boolean gas) {
        if (!gas || car.isInWater() || skimming) {
            return;
        }
        bare = onSnow() ? 0 : bare + 1;
        if (bare == COMPLAINS && car.getControllingPassenger() instanceof Player driver) {
            driver.displayClientMessage(Component.translatable("custom.reikocars.sled_wants_snow"), true);
        }
    }

    /** On the server, when it's just gone {@code blocks} further: true if that's got it across a good stretch of water. */
    public boolean crossed(double blocks) {
        boolean over = blocks > STAYS * 0.7 && !car.isInWater() && !Double.isNaN(Ground.water(car.level(), car.getX(), car.getZ(), car.getY() + 0.3, car.getY() - 0.5));
        double before = crossed;
        crossed = over ? crossed + blocks : 0.0;
        return before < FAR && crossed >= FAR;
    }

    /** What its skis and its track throw up off the water. On a client, once a tick. */
    public void splash() {
        double speed = car.displaySpeed();
        if (!car.carType().isSled() || speed < STAYS * 0.8 || car.isInWater()) {
            return;
        }
        double water = Ground.water(car.level(), car.getX(), car.getZ(), car.getY() + 0.3, car.getY() - 0.4);
        if (Double.isNaN(water)) {
            return;
        }
        RandomSource random = car.getRandom();
        Vec3 forward = car.forward();
        Vec3 left = car.left();
        Vec3 middle = new Vec3(car.getX(), water + 0.05, car.getZ());
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                Vec3 at = middle.add(forward.scale(0.7 - random.nextDouble() * 0.7)).add(left.scale(side * 0.5));
                car.level().addParticle(ParticleTypes.SPLASH, at.x, at.y, at.z, left.x * side * 0.2 + forward.x * 0.1, 0.12, left.z * side * 0.2 + forward.z * 0.1);
            }
        }
        for (int i = 0; i < 9; i++) {
            Vec3 at = middle.add(forward.scale(-0.9 - random.nextDouble() * 0.5)).add(left.scale((random.nextDouble() - 0.5) * 0.4));
            car.level().addParticle(ParticleTypes.SPLASH, at.x, at.y + random.nextDouble() * 0.5, at.z, -forward.x * 0.3 + random.nextGaussian() * 0.05, 0.3, -forward.z * 0.3 + random.nextGaussian() * 0.05);
        }
        if (random.nextInt(2) == 0) {
            Vec3 at = middle.add(forward.scale(-1.3));
            car.level().addParticle(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, -forward.x * 0.05, 0.04, -forward.z * 0.05);
        }
    }
}
