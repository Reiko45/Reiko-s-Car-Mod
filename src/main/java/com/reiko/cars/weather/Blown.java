package com.reiko.cars.weather;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.mixin.VehicleFloatAccessor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * What a car's up against when the weather's another mod's (see {@link Outside}; the game's own has no wind): a gale blows it sideways as it
 * goes along, a tornado drags it about or, if it's strong enough for a car of that weight, takes it up with it, and hail leaves dents. How
 * much of any of it a car feels goes by its weight, and for the wind by how tall it is too: a van's all over the road when a pickup hardly
 * notices. Which way it's moved is worked out wherever the car is: by its driver's own game, or on the server with nobody at the wheel.
 */
public final class Blown {
    /** The wind that a car this heavy starts to feel, and what it does to it at its worst, in blocks a tick. */
    private static final float BREEZE = 0.3F;
    private static final double SHOVE = 0.035;
    private static final double ORDINARY = 1500.0;
    /** A car of ordinary weight comes off the ground in a tornado rated over this, on the Enhanced Fujita scale; each doubling of its weight takes so much more. */
    private static final double LIFTS = 1.6;
    private static final double EACH_DOUBLING = 0.65;
    /** How much of what a tornado would do to something loose it does to a car that it can't lift. */
    private static final double DRAGS = 0.35;
    /** Less than this and its tires hold it where it is. */
    private static final double HELD = 0.004;
    /** A side wind that shoves it more than this is one its driver has to steer against, in blocks a tick. */
    private static final double FELT = 0.007;
    /** Coming down again's never worse for it than this, in blocks a tick, from however high: it's a sorry sight, but it can be mended. */
    private static final double WRECKED = 0.9;
    /** Dents from hail and what a tornado throws get no deeper than this. */
    private static final float POCKED = 0.2F;

    private final CarEntity car;
    private Vec3 shift = Vec3.ZERO;
    private float turn;
    private boolean gusty;
    private boolean aloft;
    private double falling;

    public Blown(CarEntity car) {
        this.car = car;
    }

    /** What it takes to lift a car that weighs {@code mass} kilograms, on the Enhanced Fujita scale. */
    public static double lifts(double mass) {
        return LIFTS + EACH_DOUBLING * Math.log(Math.max(50.0, mass) / ORDINARY) / Math.log(2.0);
    }

    /** A tick of it, before the car's moved. */
    public void tick() {
        shift = Vec3.ZERO;
        turn = 0.0F;
        gusty = false;
        if (aloft) {
            falling = Math.min(falling, car.getDeltaMovement().y);
            if (car.onGround()) {
                aloft = false;
                car.land(Math.min(WRECKED, -falling));
            }
        }
        if (!Outside.isInstalled()) {
            return;
        }
        Sky sky = car.climate().sky();
        double wind = CarsConfig.get(CarsConfig.WIND);
        if (sky != null && wind > 0.0 && sky.wind() > BREEZE && !car.isInWater() && isOut(car)) {
            wind(sky, wind);
        }
        double tornadoes = CarsConfig.get(CarsConfig.TORNADOES);
        OtherWeather.Pull pull = tornadoes > 0.0 ? Outside.twister(car) : null;
        if (pull != null) {
            twister(pull, tornadoes);
        }
        if (shift.horizontalDistanceSqr() < HELD * HELD && pace() < 0.02) {
            shift = Vec3.ZERO;
        }
    }

    private void wind(Sky sky, double much) {
        Vec3 left = car.left();
        double side = Mth.cos(sky.from()) * left.x + Mth.sin(sky.from()) * left.z;
        double shove = much * shove(sky.wind(), car.mass(), car.standsTall()) * side;
        gusty = isFelt(shove) && pace() > 0.2; // (whatever the gusts are up to, or the dashboard would keep changing its mind)
        shove *= gust();
        // Standing still, its tires hold it; not on ice.
        if (car.onGround()) {
            RoadWeather.Condition road = RoadWeather.at(car);
            boolean slick = road == RoadWeather.Condition.ICE || road == RoadWeather.Condition.BLACK_ICE;
            shove *= Mth.clamp(pace() / 0.35, slick ? 0.5 : 0.0, 1.0) * (slick ? 1.6 : 1.0);
        }
        shift = shift.add(left.scale(shove));
        turn -= (float) Mth.clamp(shove * 3.0, -0.25, 0.25) * (pace() > 0.05 ? 1.0F : 0.0F); // (the nose goes with it)
    }

    /** How hard a side wind of {@code wind} shoves a car that weighs {@code mass} and is so {@code tall}, in blocks a tick. */
    public static double shove(float wind, double mass, double tall) {
        return SHOVE * Math.max(0.0F, wind - BREEZE) * Mth.clamp(tall / 1.6, 0.8, 2.2) * Mth.clamp(ORDINARY / mass, 0.1, 2.5);
    }

    private double pace() {
        return car.getDeltaMovement().horizontalDistance();
    }

    private double gust() {
        double t = car.level().getGameTime();
        return 0.8 + 0.3 * Math.sin(t * 0.09) + 0.2 * Math.sin(t * 0.31 + 1.7);
    }

    private void twister(OtherWeather.Pull pull, double much) {
        Vec3 now = car.getDeltaMovement();
        Vec3 change = pull.way().subtract(now);
        double force = pull.force() * much;
        double needs = Math.max(0.2, lifts(car.mass()));
        double grab = Mth.clamp((force - needs) / 1.2, 0.0, 1.0);
        if (grab > 0.0 && (change.y > 0.0 || !car.onGround())) {
            car.setDeltaMovement(now.add(change.scale(grab)));
            if (!car.onGround()) {
                if (!aloft) {
                    aloft = true;
                    falling = 0.0;
                }
                turn += (float) (5.0 * grab);
            }
        } else {
            shift = shift.add(change.multiply(1.0, 0.0, 1.0).scale(DRAGS * Mth.clamp(force / needs, 0.0, 1.0)));
        }
    }

    /** What it's moved by, over and above its own speed. */
    public Vec3 shift() {
        return shift;
    }

    /** And turned, in degrees. */
    public float turn() {
        return turn;
    }

    public boolean isMoving() {
        return shift != Vec3.ZERO || aloft;
    }

    /** Whether the wind's enough for its driver to have to hold the wheel against. */
    public boolean isGusty() {
        return gusty;
    }

    /** Whether a side wind's push of {@code shove} is. */
    public static boolean isFelt(double shove) {
        return Math.abs(shove) > FELT;
    }

    /** Whether a tornado's got it off the ground. */
    public boolean isAloft() {
        return aloft;
    }

    /** Whether there's nothing over {@code car}: no roof, and no trees. */
    public static boolean isOut(CarEntity car) {
        return car.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(car.getX()), Mth.floor(car.getZ())) <= car.getY() + 1.0;
    }

    // ---- what hits it, on the server ----

    /** A tick of it on the server, whoever's driving: what a strong tornado has thrown about hits it. */
    public void struck() {
        double tornadoes = Outside.isInstalled() ? CarsConfig.get(CarsConfig.TORNADOES) : 0.0;
        OtherWeather.Pull pull = tornadoes > 0.0 ? Outside.twister(car) : null;
        if (pull == null) {
            return;
        }
        if (car.getControllingPassenger() instanceof ServerPlayer driver) {
            // (It's not the driver who's flying.)
            ((VehicleFloatAccessor) driver.connection).reikocars$setVehicleFloating(0);
        }
        double force = pull.force() * tornadoes;
        if (force >= 1.5 && pull.way().subtract(car.getDeltaMovement()).horizontalDistance() > 0.05 && (car.tickCount + car.getId()) % 10 == 0
                && car.getRandom().nextFloat() < 0.15 * force) {
            dent(0.03F, 0.012F, 0.12F);
        }
    }

    /** A second of hail, {@code hail} from 0 to 1. */
    public void hail(float hail) {
        double much = CarsConfig.get(CarsConfig.HAIL_DENTS) * hail;
        if (much <= 0.0 || !isOut(car)) {
            return;
        }
        if (car.getRandom().nextFloat() < 0.6F) {
            car.level().playSound(null, car.getX(), car.getY() + car.tall(), car.getZ(), SoundEvents.METAL_HIT, SoundSource.WEATHER, 0.25F + 0.2F * hail,
                    1.5F + car.getRandom().nextFloat() * 0.5F);
        }
        if (car.getRandom().nextDouble() < 0.25 * much) {
            dent(0.015F, 0.0015F, 0.016F);
        }
    }

    /** Something's hit it somewhere: a dent {@code deep}, that takes {@code body} off its body, and now and then ({@code cracks}) a cracked window. */
    private void dent(float deep, float body, float cracks) {
        CarCondition condition = car.condition();
        CarDamage damage = condition.damage();
        CarDamage.Zone zone = CarDamage.Zone.values()[car.getRandom().nextInt(4)];
        if (damage.dent(zone) < POCKED) {
            damage = damage.dented(zone, deep, car.getRandom().nextLong());
            condition = condition.with(CarCondition.Part.BODY, Math.max(0.0F, condition.body() - body));
        }
        if (car.hasWipers() && car.getRandom().nextFloat() < cracks) {
            int window = car.getRandom().nextInt(CarDamage.WINDOWS);
            if (damage.window(window) == CarDamage.WHOLE) {
                damage = damage.withWindow(window, CarDamage.CRACKED);
                car.level().playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.5F, 1.6F);
            }
        }
        CarCondition before = car.condition();
        car.setCondition(condition.withDamage(damage));
        com.reiko.cars.bodyshop.Cracks.settle(car, before);
        if (car.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CRIT, car.getX(), car.getY() + car.tall(), car.getZ(), 3, car.across() * 0.3, 0.1, car.across() * 0.3, 0.1);
        }
    }
}
