package com.reiko.cars.tow;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.job.CarJobs;
import com.reiko.cars.repair.RepairService;
import java.util.Comparator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The tow trucks. Driving one, the hitch key (G) picks up the car behind: the flatbed winches it up onto its deck,
 * facing forward; the wrecker lifts its front wheels on the wheel-lift and tows it with its back wheels on the road,
 * swinging round behind on bends as a trailer does. G again puts it down. A towed car rides the truck as a passenger,
 * so it goes wherever the truck goes, and is saved with it. It doesn't drive, burn fuel or wear while it's towed.
 *
 * <p>Any car the driver may use can be towed (their own, or an unlocked one), broken down or not, as long as nobody is
 * in it and it isn't too big (see {@link CarType#towableBy}); so can a car parked at an expired parking meter, locked or
 * not, to be taken to an impound lot (see {@code ImpoundService}).
 */
public final class Towing {
    /** How close, in blocks, the car must be to the deck's tail or the wheel-lift to be picked up. */
    public static final double REACH = 2.5;
    /** The flatbed's deck: its top's height and the back of its tail, and where the head of it is. */
    public static final double DECK_TOP = 20 / 16.0;
    public static final double DECK_TAIL = 59 / 16.0;
    private static final double DECK_HEAD = -2 / 16.0;
    private static final double DECK_MIDDLE = 27 / 16.0;
    /** The wrecker's wheel-lift: how far behind the truck's middle the forks hold a car's front wheels. */
    public static final double LIFT_BACK = 61 / 16.0;
    /** How far the wheel-lift raises a car's front wheels. */
    public static final double LIFT_RISE = 0.35;
    /** How far a car on the wheel-lift can swing round from straight behind, in degrees. */
    public static final float MAX_SWING = 70.0F;
    /** How much slower a loaded tow truck is: top speed and acceleration. */
    public static final double LOADED_SPEED = 0.9;
    public static final double LOADED_ACCELERATION = 0.8;

    /**
     * What a truck picks cars up with: how far behind its middle the car's end is held, how far that raises its front wheels, and
     * whether it's carried on a deck, or only pulled on a strap, all four of its wheels on the road. A deck's {@code top} is how high
     * it is, its {@code head} how far back it starts, and its {@code middle} where a car stands on it.
     */
    public record Rig(double back, double rise, boolean deck, boolean strap, double top, double head, double middle) {
        public Rig(double back, double rise, boolean deck, boolean strap) {
            this(back, rise, deck, strap, 0.0, 0.0, 0.0);
        }

        /** How far behind the truck's middle that of a car {@code length} long is, on its deck: further back for a long one, so it clears the winch. */
        double middle(double length) {
            return Math.max(middle, head + length / 2.0);
        }
    }

    /** How far behind its deck's tail a car starts up it, in blocks: how long the ramp is. */
    private static final double RAMP = 1.75;

    public static final Rig FLATBED = new Rig(DECK_TAIL, 0.0, true, false, DECK_TOP, -DECK_HEAD, DECK_MIDDLE);
    public static final Rig WRECKER = new Rig(LIFT_BACK, LIFT_RISE, false, false);

    private Towing() {
    }

    /** The car {@code truck} is towing, if any. */
    @Nullable
    public static CarEntity towed(CarEntity truck) {
        for (var passenger : truck.getPassengers()) {
            if (passenger instanceof CarEntity car) {
                return car;
            }
        }
        return null;
    }

    /** How far ahead of its middle a car's front axle is, roughly, in blocks. */
    public static double frontAxle(CarType type) {
        return type.length * 0.32;
    }

    /** Where the flatbed's tail or the wrecker's forks are, on the ground. */
    public static Vec3 pickupPoint(CarEntity truck) {
        Rig rig = truck.towRig();
        return truck.position().add(truck.forward().scale(rig == null ? 0.0 : -rig.back));
    }

    /**
     * The car {@code truck} would pick up: the nearest one {@code driver} may use, with nobody in it, small enough,
     * whose front (for the wrecker) or nearer end (for the flatbed) is up against the truck's back. A car shut in a
     * garage only by someone with its key.
     */
    @Nullable
    public static CarEntity towable(CarEntity truck, Player driver) {
        if (truck.towRig() == null || towed(truck) != null) {
            return null;
        }
        Vec3 point = pickupPoint(truck);
        return truck.level().getEntitiesOfClass(CarEntity.class, new AABB(point, point).inflate(8.0),
                        car -> car != truck && car.isAlive() && !car.isPassenger() && car.getPassengers().isEmpty()
                                && truck.picksUp(car)
                                && (car.canBeUsedBy(driver) || com.reiko.cars.impound.ImpoundService.badlyParked(car))
                                && (car.owner() == null || car.holdsKeyFor(driver) || !com.reiko.cars.garage.GarageDoors.garaged(car))
                                && Math.abs(car.getY() - truck.getY()) <= 1.5
                                && reach(truck, car, point) <= REACH)
                .stream().min(Comparator.comparingDouble(car -> reach(truck, car, point))).orElse(null);
    }

    /** How far the car's end is from the pickup point: its front for the wrecker, either end for the flatbed. */
    private static double reach(CarEntity truck, CarEntity car, Vec3 point) {
        Vec3 half = car.forward().scale(car.length() / 2.0);
        double front = horizontal(car.position().add(half), point);
        if (!truck.towRig().deck) {
            // facing the same way as the truck, more or less, so its front is toward the truck's back
            float off = Math.abs(Mth.wrapDegrees(car.getYRot() - truck.getYRot()));
            return off <= 60.0F ? front : Double.MAX_VALUE;
        }
        return Math.min(front, horizontal(car.position().subtract(half), point));
    }

    private static double horizontal(Vec3 a, Vec3 b) {
        return Math.sqrt(Mth.square(a.x - b.x) + Mth.square(a.z - b.z));
    }

    /** The hitch key in a tow truck, on the server: picks up the car behind, or puts down the one it has. */
    public static void use(ServerPlayer driver, CarEntity truck) {
        CarEntity carried = towed(truck);
        if (carried != null) {
            if (drop(driver, truck, carried)) {
                towedIn(driver, carried);
                com.reiko.cars.impound.ImpoundService.towedIn(driver, carried);
            }
            return;
        }
        CarEntity car = towable(truck, driver);
        if (car == null) {
            driver.displayClientMessage(Component.translatable(truck.towRig().deck ? "tow.reikocars.nothing_flatbed"
                    : truck.towRig().strap ? "tow.reikocars.nothing_strap" : "tow.reikocars.nothing_wrecker"), true);
            return;
        }
        boolean badlyParked = com.reiko.cars.impound.ImpoundService.badlyParked(car);
        car.stopDead();
        if (!car.startRiding(truck, true)) {
            driver.displayClientMessage(Component.translatable("tow.reikocars.cant_tow", car.getDisplayName()), true);
            return;
        }
        car.setTowedFrom(car.position());
        car.setTowedBadlyParked(badlyParked);
        sound(truck, true);
        driver.displayClientMessage(Component.translatable("tow.reikocars.towing", car.getDisplayName()), true);
        if (truck.winchesUp()) {
            com.reiko.cars.advancement.CarAdvancements.award(driver, "rolled_up");
        }
        if (car.towRig() != null) {
            com.reiko.cars.advancement.CarAdvancements.award(driver, "towed_tow_truck");
        }
    }

    /**
     * A tow that pays the Mechanic job: someone else's broken-down car, brought at least {@link CarJobs#MIN_TOW_BLOCKS}
     * and put down where a repair bench can reach it. Once per breakdown.
     */
    static void towedIn(ServerPlayer driver, CarEntity car) {
        Vec3 from = car.towedFrom();
        car.setTowedFrom(null);
        boolean junk = car.owner() == null && car instanceof com.reiko.cars.custom.CustomCar found && found.past() == com.reiko.cars.custom.Past.WRECK; // (nobody's waiting for it)
        if (from == null || junk || car.towPaid() || car.condition().brokenPart() == null || driver.getUUID().equals(car.owner())
                || horizontal(from, car.position()) < CarJobs.MIN_TOW_BLOCKS || RepairService.benchNear(car) == null) {
            return;
        }
        car.setTowPaid(true);
        CarJobs.work(driver, CarJobs.TOW, 1);
    }

    /** Puts the towed car down: rolled off the back of the flatbed, or let down off the wheel-lift where it is. */
    public static boolean drop(@Nullable ServerPlayer driver, CarEntity truck, CarEntity car) {
        Vec3 spot;
        float yaw;
        if (truck.towRig() != null && truck.towRig().deck) {
            Vec3 back = truck.forward().scale(-1.0);
            spot = pickupPoint(truck).add(back.scale(car.length() / 2.0 + 0.5));
            yaw = truck.getYRot();
        } else {
            spot = new Vec3(car.getX(), truck.getY(), car.getZ());
            yaw = car.getYRot();
        }
        spot = new Vec3(spot.x, truck.getY(), spot.z);
        AABB room = car.getType().getDimensions().makeBoundingBox(spot);
        if (!car.level().noBlockCollision(car, room)) {
            if (driver != null) {
                driver.displayClientMessage(Component.translatable("tow.reikocars.no_room", car.getDisplayName()), true);
            }
            return false;
        }
        car.stopRiding();
        car.stopDead();
        car.setTowPitch(0.0F);
        car.moveTo(spot.x, spot.y, spot.z, yaw, 0.0F);
        sound(truck, false);
        if (driver != null) {
            driver.displayClientMessage(Component.translatable("tow.reikocars.dropped", car.getDisplayName()), true);
        }
        return true;
    }

    /** How much of the way up a wheel is that's {@code back} behind the middle of the truck, if its ramp ends at {@code top}. */
    private static double climbed(double top, double back) {
        return Mth.clamp((top + RAMP - back) / RAMP, 0.0, 1.0);
    }

    private static void sound(CarEntity truck, boolean up) {
        Vec3 at = pickupPoint(truck);
        truck.level().playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1.0F, up ? 0.8F : 1.0F);
        if (truck.towRig() != null && truck.winchesUp()) {
            truck.level().playSound(null, at.x, at.y, at.z, com.reiko.cars.registry.ModSounds.DECK_MOVE.get(), SoundSource.NEUTRAL, 1.0F, up ? 1.0F : 1.1F);
            return;
        }
        truck.level().playSound(null, at.x, at.y, at.z, up ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT,
                SoundSource.NEUTRAL, 0.6F, 0.7F);
    }

    /**
     * Puts the towed car where the truck holds it, every tick, on both sides. On the flatbed: on the deck, facing
     * forward, its middle a little behind the deck's (further back for a long one, so it clears the winch). On the
     * wrecker: its front wheels in the forks, raised, its back wheels trailing behind on the road.
     */
    public static void position(CarEntity truck, CarEntity car, Entity.MoveFunction move) {
        Rig rig = truck.towRig();
        if (rig == null) {
            return; // it's just come off: see CustomCar.setBuild
        }
        if (rig.deck) {
            // Winched up from behind it, if this one does it slowly enough to see.
            double axle = frontAxle(car.carType());
            double top = Math.max(rig.back, rig.middle(car.length()) + axle); // (the very back of a long one may hang over)
            double middle = Mth.lerp(truck.winchedUp(), rig.back + RAMP + car.length() / 2.0, rig.middle(car.length()));
            double front = rig.top * climbed(top, middle - axle);
            double rear = rig.top * climbed(top, middle + axle);
            Vec3 at = truck.position().add(truck.forward().scale(-middle));
            move.accept(car, at.x, truck.getY() + (front + rear) / 2.0, at.z);
            car.setYRot(truck.getYRot());
            car.setTowPitch((float) Math.toDegrees(Math.atan2(front - rear, 2.0 * axle)));
            return;
        }
        Vec3 lift = pickupPoint(truck);
        double axle = frontAxle(car.carType());
        // (A strap's hooked to its very front.)
        double front = rig.strap ? car.length() / 2.0 : axle;
        // The back axle trails: the car points from where its back axle was toward the lift.
        Vec3 rear = car.position().subtract(car.forward().scale(axle));
        double dx = lift.x - rear.x;
        double dz = lift.z - rear.z;
        float yaw = dx * dx + dz * dz < 1.0E-6 ? car.getYRot() : (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);
        float relative = Mth.wrapDegrees(yaw - truck.getYRot());
        if (Math.abs(relative) > MAX_SWING) {
            yaw = truck.getYRot() + Math.copySign(MAX_SWING, relative);
        }
        yaw = car.getYRot() + Mth.wrapDegrees(yaw - car.getYRot()); // turn smoothly, never jumping by 360
        float radians = yaw * Mth.DEG_TO_RAD;
        Vec3 direction = new Vec3(-Mth.sin(radians), 0.0, Mth.cos(radians));
        move.accept(car, lift.x - direction.x * front, truck.getY() + rig.rise / 2.0, lift.z - direction.z * front);
        car.setYRot(yaw);
        car.setTowPitch((float) Math.toDegrees(Math.asin(Math.min(1.0, rig.rise / (2.0 * axle)))));
    }
}
