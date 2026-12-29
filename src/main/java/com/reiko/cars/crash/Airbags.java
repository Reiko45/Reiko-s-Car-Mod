package com.reiko.cars.crash;

import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Airbags: one in the steering wheel, one in front of whoever's beside the driver, and one down each side. Which a car has is for
 * {@link #fitted} to say, and which have gone off for {@link CarDamage#bags()}. Each only goes off once: then it wants a new charge.
 */
public final class Airbags {
    public static final int DRIVER = 1;
    public static final int PASSENGER = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int FRONT = DRIVER | PASSENGER;
    public static final int ALL = FRONT | LEFT | RIGHT;
    /** How hard a hit sets off the ones on that side, in blocks a tick: about 20 mph. */
    static final double GOES_OFF = 0.45;

    private Airbags() {
    }

    /** The ones {@code car} came with, or was built with, whether they've gone off or not: a bit each. */
    public static int fitted(CarEntity car) {
        if (car instanceof CustomCar custom) {
            CustomPart bags = custom.build().part(PartSlot.AIRBAGS);
            return bags == null ? 0 : (int) bags.stat("bags") & ALL;
        }
        return switch (car.carType()) {
            case SEDAN, TAXI, HATCHBACK, MINIVAN, POLICE_CAR, CITY_EV, ELECTRIC_SEDAN, ELECTRIC_PICKUP, SPORTS_CAR -> ALL;
            case PICKUP_TRUCK, HEAVY_PICKUP, OFF_ROADER, CONVERTIBLE, AMBULANCE, DELIVERY_VAN, ELECTRIC_VAN -> FRONT;
            case MAIL_VAN, ICE_CREAM_TRUCK, SEMI_TRUCK -> DRIVER;
            default -> 0;
        };
    }

    /** The ones that are ready to go off. */
    public static int ready(CarEntity car) {
        return fitted(car) & ~car.condition().damage().bags();
    }

    public static int blown(CarEntity car) {
        return fitted(car) & car.condition().damage().bags();
    }

    /** The ones a hit at {@code impact} from {@code angle} sets off, of {@code ready}. */
    static int setOff(int ready, double impact, double angle) {
        int out = 0;
        if (impact * Math.cos(angle) > GOES_OFF) {
            out |= FRONT;
        }
        double side = impact * Math.sin(angle);
        if (Math.abs(side) > GOES_OFF * 0.8) {
            out |= side > 0.0 ? LEFT : RIGHT;
        }
        return out & ready;
    }

    /** Which ones are there for whoever's in {@code seat}, against a hit from {@code angle}. */
    static int forSeat(CarEntity car, int seat, double angle) {
        Vec3 at = car.seatOffset(seat);
        if (Math.cos(angle) > 0.7) {
            return seat == 0 ? DRIVER : seat == 1 && isBeside(car) ? PASSENGER : 0;
        }
        return Math.abs(Math.sin(angle)) <= 0.7 ? 0 : Math.sin(angle) > 0.0 ? at.x > 0.1 ? LEFT : 0 : at.x < -0.1 ? RIGHT : 0;
    }

    /** Whether the second seat's beside the driver's. */
    public static boolean isBeside(CarEntity car) {
        return car.seatCount() > 1 && Math.abs(car.seatOffset(0).z - car.seatOffset(1).z) < 0.2 && car.seatOffset(0).x * car.seatOffset(1).x < 0.0;
    }

    /** Sets off {@code bags} in {@code car}: a bang, a puff of powder, and its hazard lights come on. */
    static void blow(CarEntity car, ServerLevel level, int bags) {
        if (bags == 0) {
            return;
        }
        CarDamage damage = car.condition().damage();
        car.setCondition(car.condition().withDamage(damage.withBags(damage.bags() | bags)));
        level.playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), ModSounds.AIRBAG.get(), SoundSource.NEUTRAL, 1.0F, 0.95F + car.getRandom().nextFloat() * 0.1F);
        Vec3 at = car.position().add(car.seatOffset(0).yRot((float) Math.toRadians(-car.getYRot()))).add(car.forward().scale(0.45)).add(0.0, 0.7, 0.0);
        // (Fine powder: the driver still has to see out.)
        level.sendParticles(new DustParticleOptions(new Vector3f(0.93F, 0.93F, 0.9F), 0.55F), at.x, at.y, at.z, 14, 0.3, 0.12, 0.3, 0.0);
        if (!car.carType().isBike()) {
            car.setSignal(CarSignals.HAZARDS);
        }
        if (car.getControllingPassenger() instanceof ServerPlayer driver && (bags & DRIVER) != 0) {
            com.reiko.cars.advancement.CarAdvancements.award(driver, "airbag");
        }
    }

    /** {@code player} uses what they're holding on {@code car}: a new charge packs away one of its airbags that's gone off. */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ModItems.AIRBAG_CHARGE.get()) || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (car.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        int blown = blown(car);
        if (blown == 0) {
            player.displayClientMessage(Component.translatable(fitted(car) == 0 ? "crash.reikocars.no_airbags" : "crash.reikocars.airbags_ready"), true);
            return InteractionResult.CONSUME;
        }
        int one = Integer.lowestOneBit(blown);
        CarDamage damage = car.condition().damage();
        car.setCondition(car.condition().withDamage(damage.withBags(damage.bags() & ~one)));
        held.consume(1, player);
        car.level().playSound(null, car.getX(), car.getY() + 1.0, car.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
        int left = Integer.bitCount(blown) - 1;
        player.displayClientMessage(left == 0 ? Component.translatable("crash.reikocars.airbags_packed") : Component.translatable("crash.reikocars.airbags_left", left), true);
        return InteractionResult.CONSUME;
    }
}
