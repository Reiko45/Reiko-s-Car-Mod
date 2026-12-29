package com.reiko.cars.climate;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.weather.RoadWeather;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Chains round a car's tires, a pair to an axle. They bite into snow and ice like nothing else, and help in mud; on a bare road they're
 * worse than nothing and wear away, and going fast on them snaps them. How much is left of each pair is kept on the car: front and back,
 * {@link #NEW} for new ones, and none is 0.
 */
public final class Chains {
    /** What there is in a new pair, which is what the item can take. */
    public static final int NEW = 1200;
    /** The fastest they're good for, in blocks a tick: 35 mph. */
    public static final double FASTEST = 35.0 / 44.7387;
    /** What they take of the grip on a bare road, with a pair on each axle. */
    private static final double BARE = 0.14;
    /** What they wear a block, on a bare road and on snow or ice. */
    private static final double WEARS_BARE = 1.0;
    private static final double WEARS_SNOW = 0.12;

    private Chains() {
    }

    /** Whether {@code car} has tires to put them round. (A motorcycle's hasn't room for any, nor has an off-road toy's.) */
    public static boolean fits(CarEntity car) {
        return car.isOnTires() && !car.carType().isLittle();
    }

    public static int pack(int front, int back) {
        return Mth.clamp(front, 0, NEW) | Mth.clamp(back, 0, NEW) << 12;
    }

    public static int left(int packed, boolean front) {
        return packed >> (front ? 0 : 12) & 0xFFF;
    }

    public static int left(CarEntity car, boolean front) {
        return left(car.chains(), front);
    }

    /** How much of the car's on them: 1 with a pair on each axle; and on one, more if those are wheels it drives. */
    public static double share(CarEntity car) {
        int packed = car.chains();
        if (packed == 0) {
            return 0.0;
        }
        boolean front = left(packed, true) > 0;
        boolean back = left(packed, false) > 0;
        if (front && back) {
            return 1.0;
        }
        var drive = car.drivetrain();
        return (front ? drive.front() : drive.rear()).isDriven() ? 0.65 : 0.4;
    }

    /** What's left of the grip that'd be {@code grip} on {@code road} without them. */
    public static double grip(double share, RoadWeather.Condition road, double grip) {
        return share <= 0.0 ? grip : switch (road) {
            case SNOW -> Mth.lerp(share, grip, Math.max(grip, 0.95));
            case ICE, BLACK_ICE -> Mth.lerp(share, grip, Math.max(grip, 0.75));
            default -> grip * (1.0 - BARE * share);
        };
    }

    // ---- wearing them out ----

    /** A tick of driving {@code moved} blocks on them, on the server. */
    static void tick(CarEntity car, double moved) {
        int packed = car.chains();
        if (packed == 0 || moved <= 0.0) {
            return;
        }
        double rate = CarsConfig.get(CarsConfig.CHAIN_WEAR);
        RoadWeather.Condition road = RoadWeather.at(car);
        boolean bites = road == RoadWeather.Condition.SNOW || road == RoadWeather.Condition.ICE || road == RoadWeather.Condition.BLACK_ICE || car.sunk() > 0.03F;
        double wears = moved * (bites ? WEARS_SNOW : WEARS_BARE) * rate;
        int whole = (int) wears + (car.getRandom().nextDouble() < wears % 1.0 ? 1 : 0);
        ServerPlayer driver = car.getControllingPassenger() instanceof ServerPlayer player ? player : null;
        boolean fast = moved > FASTEST && rate > 0.0;
        for (boolean front : new boolean[] {true, false}) {
            int left = left(car, front);
            if (left == 0) {
                continue;
            }
            // (Two or three seconds of it too fast, and they go; sooner, the faster it is.)
            if (left - whole <= 0 || fast && car.getRandom().nextDouble() < 0.016 * (moved / FASTEST - 0.95) * 5.0) {
                snap(car, front, driver);
            } else if (whole > 0) {
                set(car, front, left - whole);
            }
        }
        if (fast && driver != null && car.chains() != 0 && car.tickCount % 20 == 0) {
            driver.displayClientMessage(Component.translatable("climate.reikocars.chains_too_fast"), true);
        }
        if (car.chains() != 0 && !bites && moved > 0.05 && car.tickCount % 5 == 0) {
            car.level().playSound(null, car.getX(), car.getY(), car.getZ(), SoundEvents.CHAIN_STEP, SoundSource.NEUTRAL, 0.35F, 0.9F + car.getRandom().nextFloat() * 0.3F);
        }
    }

    private static void set(CarEntity car, boolean front, int left) {
        int packed = car.chains();
        car.setChains(front ? pack(left, left(packed, false)) : pack(left(packed, true), left));
    }

    private static void snap(CarEntity car, boolean front, ServerPlayer driver) {
        set(car, front, 0);
        Vec3 at = axle(car, front);
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1.2F, 0.7F);
        if (car.level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ModItems.TIRE_CHAINS.get())), at.x, at.y + 0.3, at.z, 24, car.carType().width * 0.4, 0.2, 0.2, 0.12);
        }
        if (driver != null) {
            driver.displayClientMessage(Component.translatable(front ? "climate.reikocars.chains_snapped_front" : "climate.reikocars.chains_snapped_back"), true);
            CarAdvancements.award(driver, "chains_snapped");
        }
    }

    // ---- putting them on ----

    private static Vec3 axle(CarEntity car, boolean front) {
        return car.position().add(car.forward().scale(car.length() * (front ? 0.32 : -0.32))).add(0.0, car.wheelRadius(), 0.0);
    }

    /** Whether {@code player}'s nearer the front of {@code car} than the back. */
    private static boolean atFront(CarEntity car, Player player) {
        return player.position().subtract(car.position()).dot(car.forward()) > 0.0;
    }

    /** {@code player} has a pair in their hand: puts it on the axle they're by, or the other one if that has some. */
    static InteractionResult fit(CarEntity car, Player player, InteractionHand hand) {
        if (car.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack held = player.getItemInHand(hand);
        String wrong = !fits(car) ? "climate.reikocars.chains_no_tires" : left(car, true) > 0 && left(car, false) > 0 ? "climate.reikocars.chains_on" : null;
        if (wrong != null) {
            player.displayClientMessage(Component.translatable(wrong), true);
            return InteractionResult.CONSUME;
        }
        boolean front = atFront(car, player);
        if (left(car, front) > 0) {
            front = !front;
        }
        set(car, front, Math.max(1, NEW - held.getDamageValue()));
        held.consume(1, player);
        Vec3 at = axle(car, front);
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1.0F, 0.8F);
        player.displayClientMessage(Component.translatable(front ? "climate.reikocars.chains_on_front" : "climate.reikocars.chains_on_back"), true);
        if (player instanceof ServerPlayer server) {
            CarAdvancements.award(server, "chains_fitted");
        }
        return InteractionResult.CONSUME;
    }

    /** Takes them off the axle {@code player}'s by, or the other: true if there were any. */
    static boolean takeOff(CarEntity car, Player player) {
        if (car.chains() == 0) {
            return false;
        }
        if (!car.level().isClientSide) {
            boolean front = atFront(car, player);
            if (left(car, front) == 0) {
                front = !front;
            }
            ItemStack pair = stack(left(car, front));
            set(car, front, 0);
            if (!player.addItem(pair)) {
                player.drop(pair, false);
            }
            Vec3 at = axle(car, front);
            car.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_HIT, SoundSource.NEUTRAL, 1.0F, 0.8F);
            player.displayClientMessage(Component.translatable("climate.reikocars.chains_off"), true);
        }
        return true;
    }

    /** A pair with so much {@code left} in it. */
    public static ItemStack stack(int left) {
        ItemStack pair = new ItemStack(ModItems.TIRE_CHAINS.get());
        pair.setDamageValue(NEW - left);
        return pair;
    }
}
