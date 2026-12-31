package com.reiko.cars.trailer;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.mail.MailService;
import com.reiko.cars.toll.TollService;
import com.reiko.cars.tow.Towing;
import java.util.Comparator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The hitch key (G). Driving a semi: hitches the trailer whose front you've backed up to, or drops off the one you're
 * pulling; a pickup or SUV does the same with the bumper-pull trailers (campers and livestock trailers) on its tow
 * ball. Driving a tow truck: picks up the car behind, or puts it down ({@link Towing}). Driving the mail van:
 * collects and delivers the mail at the mailboxes beside it ({@link MailService}). Driving a car: drives it onto a car
 * hauler you've pulled up behind, or back off one you're on.
 */
public final class Hitching {
    /** How close the kingpin must be to the fifth wheel (or the coupler to the ball), across the ground, in blocks. */
    public static final double HITCH_REACH = 1.5;
    /** How far a trailer may be turned from the tractor's heading to hitch it, in degrees. */
    public static final float HITCH_ANGLE = 45.0F;
    /** How close a car's front must be to a hauler's back end to drive on, in blocks. */
    public static final double LOAD_REACH = 2.5;

    /** What pressing the key would do now, for the dashboard's hint. */
    public enum Action {
        HITCH,
        UNHITCH,
        LOAD,
        UNLOAD,
        TOW,
        DROP,
        MAIL,
        TOLL,
        WASH,
        TRASH,
        DUMP,
        POUR,
        LADDER_UP,
        LADDER_DOWN,
        DOORS,
        GARAGE,
        PARK,
        LEAVE_PARKING,
        PAVE_START,
        PAVE_STOP,
        DIG_START,
        DIG_STOP,
        BLADE_DOWN,
        BLADE_UP,
        BUCKET_DOWN,
        BUCKET_UP,
        CRANE_START,
        CRANE_STOP,
        MAN_GUN,
        LEAVE_GUN,
        TOOL_DOWN,
        TOOL_UP
    }

    private Hitching() {
    }

    /**
     * Whether the hitch key gets {@code car} onto or off a trailer whatever else it would do there: up against the ramp of one
     * somebody's built, which takes machines and work trucks too, or on it.
     */
    private static boolean loadsFirst(CarEntity car, Player driver) {
        return car.getVehicle() instanceof CustomTrailer || haulerFor(car, driver) instanceof CustomTrailer;
    }

    /** What the hitch key would do for {@code driver} driving {@code car}, or null if nothing. Works on either side. */
    @Nullable
    public static Action available(CarEntity car, Player driver) {
        if (loadsFirst(car, driver)) {
            return car.isPassenger() ? Action.UNLOAD : Action.LOAD;
        }
        if (TollService.gateAhead(car) != null) {
            return Action.TOLL;
        }
        if (car.dirt() > 0.0F && com.reiko.cars.wash.CarWashService.washFor(car) != null) {
            return Action.WASH;
        }
        com.reiko.cars.garage.GarageDoorBlockEntity garage = com.reiko.cars.garage.ParkingService.doorAhead(car);
        if (garage != null) {
            if (com.reiko.cars.garage.ParkingService.wantsTicket(car, driver, garage)) {
                return com.reiko.cars.garage.GarageDoors.depth(car.position(), garage) < 0.0 ? Action.LEAVE_PARKING : Action.PARK;
            }
            if (com.reiko.cars.garage.ParkingService.through(car, driver, garage)
                    || (garage.settings().parking() && com.reiko.cars.garage.ParkingService.paidUp(car, garage))) {
                return Action.GARAGE;
            }
        }
        if (car.runsRoutes()) {
            return com.reiko.cars.bus.BusService.stopNear(car) != null ? Action.DOORS : null;
        }
        if (car.carType().isTowTruck()) {
            return car.towed() != null ? Action.DROP : Towing.towable(car, driver) != null ? Action.TOW : null;
        }
        if (car.carType().isMailVan() && MailService.mailboxesNear(car).size() > 0) {
            return Action.MAIL;
        }
        switch (car.carType()) {
            case GARBAGE_TRUCK -> {
                return com.reiko.cars.garbage.GarbageService.cansNear(car).isEmpty() ? null : Action.TRASH;
            }
            case DUMP_TRUCK -> {
                return car.tipStart() >= 0 ? null : Action.DUMP;
            }
            case CEMENT_MIXER -> {
                return Action.POUR;
            }
            case FIRE_TRUCK -> {
                return car.ladderUp() ? Action.LADDER_DOWN : Action.LADDER_UP;
            }
            case ROAD_PAVER -> {
                return car.paving() ? Action.PAVE_STOP : Action.PAVE_START;
            }
            case EXCAVATOR -> {
                return car.machine().working() ? Action.DIG_STOP : Action.DIG_START;
            }
            case BULLDOZER -> {
                return car.machine().working() ? Action.BLADE_UP : Action.BLADE_DOWN;
            }
            case WHEEL_LOADER -> {
                return car.machine().working() ? Action.BUCKET_UP : Action.BUCKET_DOWN;
            }
            case CRANE -> {
                return car.machine().working() ? Action.CRANE_STOP : Action.CRANE_START;
            }
            default -> {
            }
        }
        if (car.carType().isTractor()) {
            return car.trailer() != null ? Action.UNHITCH : hitchable(car, driver) != null ? Action.HITCH : null;
        }
        if (car.getVehicle() instanceof TrailerEntity) {
            return Action.UNLOAD;
        }
        if (car.canTowTrailers()) {
            if (car.trailer() != null) {
                com.reiko.cars.farm.Implement tool = com.reiko.cars.farm.FarmGear.pulled(car);
                return tool == null ? Action.UNHITCH : tool.isDown() ? Action.TOOL_UP : Action.TOOL_DOWN;
            }
            if (car.towed() == null && hitchable(car, driver) != null) {
                return Action.HITCH;
            }
        }
        if (car.towRig() != null && (car.towed() != null || Towing.towable(car, driver) != null)) {
            return car.towed() != null ? Action.DROP : Action.TOW;
        }
        return haulerFor(car, driver) != null ? Action.LOAD : car instanceof CustomCar truck && truck.build().has(PartSlot.PLOW) && !car.carType().isFarmFrame()
                ? truck.isPlowDown() ? Action.BLADE_UP : Action.BLADE_DOWN : gun(car, driver);
    }

    /** What the hitch key does for {@code player} about a water gun on {@code car}, if they sit where that's worked from. */
    @Nullable
    public static Action gun(CarEntity car, Player player) {
        return car instanceof CustomCar engine && engine.duty().gun.reaches(player) ? engine.duty().gun.gunner() == player ? Action.LEAVE_GUN : Action.MAN_GUN : null;
    }

    /**
     * The nearest trailer {@code tractor} could hitch: unhitched, usable, of a kind it can pull, its kingpin over the
     * fifth wheel (or its coupler over the tow ball).
     */
    @Nullable
    public static TrailerEntity hitchable(CarEntity tractor, Player driver) {
        Vec3 around = tractor.position();
        return tractor.level().getEntitiesOfClass(TrailerEntity.class, new AABB(around, around).inflate(12.0),
                        trailer -> !trailer.isPassenger() && trailer.isAlive() && trailer.canBeUsedBy(driver)
                                && tractor.canTow(trailer.trailerType()) && isOverHitch(tractor, trailer))
                .stream().min(Comparator.comparingDouble(trailer -> horizontalDistance(trailer.coupler(), tractor.hitchPoint(trailer.trailerType())))).orElse(null);
    }

    private static boolean isOverHitch(CarEntity tractor, TrailerEntity trailer) {
        Vec3 hitch = tractor.hitchPoint(trailer.trailerType());
        return horizontalDistance(trailer.coupler(), hitch) <= HITCH_REACH + trailer.hitchReach() && Math.abs(trailer.coupler().y - hitch.y) <= 1.0
                && Math.abs(Mth.wrapDegrees(trailer.getYRot() - tractor.getYRot())) <= HITCH_ANGLE;
    }

    /** The car hauler {@code car} could drive onto: one with room, whose back end its front is up against. */
    @Nullable
    public static TrailerEntity haulerFor(CarEntity car, Player driver) {
        Vec3 front = car.position().add(car.forward().scale(car.length() / 2.0));
        return car.level().getEntitiesOfClass(TrailerEntity.class, car.getBoundingBox().inflate(TrailerType.MAX_LENGTH),
                        hauler -> hauler.isAlive() && hauler.canBeUsedBy(driver) && hauler.takes(car) && car.trailer() == null
                                && horizontalDistance(hauler.rear(), front) <= LOAD_REACH
                                && Math.abs(hauler.rear().y - front.y) <= 1.5
                                && Math.abs(Mth.wrapDegrees(hauler.getYRot() - car.getYRot())) <= 60.0F)
                .stream().min(Comparator.comparingDouble(hauler -> horizontalDistance(hauler.rear(), front))).orElse(null);
    }

    private static double horizontalDistance(Vec3 a, Vec3 b) {
        return Math.sqrt(Mth.square(a.x - b.x) + Mth.square(a.z - b.z));
    }

    /** The hitch key held down, behind the wheel of something with a farm tool on it: lets go of that. (Only pressed, it works it.) On the server. */
    public static void letGo(ServerPlayer player) {
        if (player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == player && com.reiko.cars.farm.FarmGear.pulled(car) != null) {
            unhitch(player, car);
        }
    }

    private static void unhitch(ServerPlayer player, CarEntity car) {
        TrailerEntity hitched = car.trailer();
        hitched.stopRiding();
        if (hitched instanceof com.reiko.cars.custom.CustomTrailer custom && custom.trailerType().isImplement()) {
            custom.implement().unhitched();
        }
        clank(car, 0.8F);
        player.displayClientMessage(Component.translatable("trailer.reikocars.unhitched", hitched.getDisplayName()), true);
    }

    /** The hitch key, on the server. */
    public static void use(ServerPlayer player) {
        if (player.getVehicle() instanceof CarEntity bus && bus.runsRoutes() && bus.getControllingPassenger() != player) {
            com.reiko.cars.bus.BusService.ringBell(player, bus); // a passenger rings for the next stop
            return;
        }
        if (player.getVehicle() instanceof CustomCar engine && engine.getControllingPassenger() != player && gun(engine, player) != null) {
            engine.duty().gun.take(player); // whoever sits beside the driver
            return;
        }
        if (!(player.getVehicle() instanceof CarEntity car) || car.getControllingPassenger() != player) {
            player.displayClientMessage(Component.translatable("trailer.reikocars.drive_first"), true);
            return;
        }
        if (loadsFirst(car, player)) {
            load(player, car);
            return;
        }
        if (TollService.use(player, car)) {
            return;
        }
        if (com.reiko.cars.wash.CarWashService.use(player, car)) {
            return;
        }
        if (com.reiko.cars.garage.ParkingService.use(player, car)) {
            return;
        }
        if (car.runsRoutes()) {
            if (!com.reiko.cars.bus.BusService.openDoors(player, car)) {
                player.displayClientMessage(Component.translatable("bus.reikocars.no_stop"), true);
            }
            return;
        }
        if (car.carType().isTowTruck()) {
            Towing.use(player, car);
            return;
        }
        if (car.carType().isMailVan() && !MailService.mailboxesNear(car).isEmpty()) {
            MailService.serve(player, car);
            return;
        }
        switch (car.carType()) {
            case GARBAGE_TRUCK -> {
                com.reiko.cars.garbage.GarbageService.collect(player, car);
                return;
            }
            case DUMP_TRUCK -> {
                com.reiko.cars.car.WorkVehicles.dump(player, car);
                return;
            }
            case CEMENT_MIXER -> {
                com.reiko.cars.car.WorkVehicles.pour(player, car);
                return;
            }
            case FIRE_TRUCK -> {
                com.reiko.cars.fire.FireLadder.toggle(player, car);
                return;
            }
            case ROAD_PAVER -> {
                com.reiko.cars.road.RoadPaver.toggle(player, car);
                return;
            }
            case EXCAVATOR, BULLDOZER, WHEEL_LOADER, CRANE -> {
                car.machine().toggle(player);
                return;
            }
            default -> {
            }
        }
        if (car.carType().isTractor() || (car.canTowTrailers() && !(car.getVehicle() instanceof TrailerEntity)
                && (car.trailer() != null || car.towed() == null && hitchable(car, player) != null))) {
            TrailerEntity hitched = car.trailer();
            if (hitched != null) {
                com.reiko.cars.farm.Implement tool = com.reiko.cars.farm.FarmGear.pulled(car);
                if (tool != null) {
                    tool.set(!tool.isDown());
                } else {
                    unhitch(player, car);
                }
                return;
            }
            TrailerEntity trailer = hitchable(car, player);
            if (trailer == null) {
                player.displayClientMessage(Component.translatable("trailer.reikocars.nothing_to_hitch"), true);
                return;
            }
            if (!trailer.canBeTowed()) {
                player.displayClientMessage(trailer.whyNotTowed(), true);
                return;
            }
            trailer.startRiding(car, true);
            clank(car, 1.1F);
            player.displayClientMessage(Component.translatable("trailer.reikocars.hitched", trailer.getDisplayName()), true);
            com.reiko.cars.advancement.CarAdvancements.award(player, "hitch");
            if (car.isTractor() && trailer.trailerType().isSemiTrailer()) {
                com.reiko.cars.advancement.CarAdvancements.award(player, "semi");
                if (car instanceof CustomCar rig && rig.frame().rearType.isRigFrame()) {
                    com.reiko.cars.advancement.CarAdvancements.award(player, "own_rig");
                    if (rig.isDrawnHeavy()) {
                        com.reiko.cars.advancement.CarAdvancements.award(player, "drawn_rig");
                    }
                }
            }
            return;
        }
        if (car instanceof CustomCar truck && !(car.getVehicle() instanceof TrailerEntity)) {
            // With something to tow cars with, a car on it or behind it comes first; and its plow last of all.
            boolean plow = truck.build().has(PartSlot.PLOW) && !car.carType().isFarmFrame();
            boolean loads = haulerFor(car, player) != null;
            if (!plow && !loads && gun(car, player) != null && truck.towed() == null && (truck.towRig() == null || Towing.towable(truck, player) == null)) {
                truck.duty().gun.take(player);
                return;
            }
            if (truck.towRig() != null && (truck.towed() != null || Towing.towable(truck, player) != null || !plow && !loads)) {
                Towing.use(player, truck);
                return;
            }
            if (plow && !loads) {
                truck.movePlow();
                return;
            }
        }
        load(player, car);
    }

    /** Drives {@code car} onto the trailer it's up against, or off the one it's on. */
    private static void load(ServerPlayer player, CarEntity car) {
        if (car.getVehicle() instanceof TrailerEntity hauler) {
            unload(player, car, hauler);
            return;
        }
        TrailerEntity hauler = haulerFor(car, player);
        if (hauler == null) {
            player.displayClientMessage(Component.translatable("trailer.reikocars.no_hauler"), true);
            return;
        }
        car.stopDead();
        car.startRiding(hauler, true);
        clank(hauler, 1.3F);
        hauler.loaded(car, player);
    }

    /** Rolls {@code car} off the back of {@code hauler}, turned to drive away. */
    private static void unload(ServerPlayer player, CarEntity car, TrailerEntity hauler) {
        Vec3 back = hauler.forward().scale(-1.0);
        Vec3 spot = hauler.rear().add(back.scale(car.length() / 2.0 + 0.75));
        AABB room = car.getType().getDimensions().makeBoundingBox(spot);
        if (!car.level().noBlockCollision(car, room)) {
            player.displayClientMessage(Component.translatable("trailer.reikocars.no_room_behind"), true);
            return;
        }
        car.stopRiding();
        car.stopDead();
        car.moveTo(spot.x, spot.y, spot.z, hauler.getYRot() + 180.0F, 0.0F);
        // The driver's game moves the car it drives, so tell it where the car is now.
        player.connection.send(new ClientboundMoveVehiclePacket(car));
        clank(hauler, 1.0F);
        player.displayClientMessage(Component.translatable("trailer.reikocars.unloaded"), true);
    }

    private static void clank(net.minecraft.world.entity.Entity at, float pitch) {
        at.level().playSound(null, at.getX(), at.getY(), at.getZ(), SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 1.0F, pitch);
        at.level().playSound(null, at.getX(), at.getY(), at.getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.5F, pitch * 0.8F);
    }
}
