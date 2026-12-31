package com.reiko.cars.crash;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.CrashPayload;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a crash does to the people in the car. How hard they're hurt goes by how fast the car stopped, what's holding them in, and whether
 * there was an airbag for them; with nothing on, somebody in the front can go through the windshield, and the riders of a motorcycle, a quad or a snowmobile come off.
 */
public final class Occupants {
    /** Killed in a crash; with no belt on; and thrown out of it. */
    public static final ResourceKey<DamageType> CRASH = ResourceKey.create(Registries.DAMAGE_TYPE, ReikoCars.id("crash"));
    public static final ResourceKey<DamageType> UNBELTED = ResourceKey.create(Registries.DAMAGE_TYPE, ReikoCars.id("crash_unbelted"));
    public static final ResourceKey<DamageType> THROWN = ResourceKey.create(Registries.DAMAGE_TYPE, ReikoCars.id("crash_thrown"));

    /** A crash slower than this (about 14 mph) hurts nobody; and what each block a tick over it does, to somebody with nothing holding them. */
    static final double HURTS_FROM = 0.32;
    static final double HURTS = 22.0;
    /** What's left of it with an airbag: for somebody belted in, and somebody who isn't; and with one at the side. */
    private static final double BAG_BELTED = 0.6;
    private static final double BAG_LOOSE = 0.45;
    private static final double BAG_SIDE = 0.5;
    /** Going through the windshield takes this much of a crash (about 43 mph), and coming off a motorcycle this much (about 18). */
    static final double THROUGH = 0.95;
    static final double OFF_A_BIKE = 0.4;
    /** Somebody's head stars the windshield from here (about 22 mph). */
    static final double HEAD = 0.5;

    private Occupants() {
    }

    /** How many half hearts a crash at {@code impact} from {@code angle} takes off somebody held in by {@code belt}. */
    public static double hurt(double impact, double angle, Belt belt, double tight, boolean bag) {
        double ahead = Math.cos(angle);
        boolean front = ahead > 0.7;
        // (From behind, it's the seat that takes it.)
        double felt = impact * (ahead < -0.7 ? 0.6 : 1.0);
        double through = front ? belt.ahead : belt.aside;
        through *= 1.0 - tight;
        through *= !bag ? 1.0 : !front ? BAG_SIDE : belt == Belt.NONE ? BAG_LOOSE : BAG_BELTED;
        return Math.max(0.0, felt - HURTS_FROM) * HURTS * through;
    }

    /** {@code car} has crashed at {@code impact}, on the side {@code angle} says. */
    static void shaken(CarEntity car, ServerLevel level, double impact, double angle) {
        List<Entity> riders = car.riding();
        int bags = Airbags.setOff(Airbags.ready(car), impact, angle);
        Airbags.blow(car, level, bags);
        PacketDistributor.sendToPlayersTrackingEntity(car, new CrashPayload(car.getId(), (float) impact, (float) angle));
        double much = CarsConfig.get(CarsConfig.CRASH_INJURIES);
        for (int seat = 0; seat < riders.size(); seat++) {
            if (!(riders.get(seat) instanceof LivingEntity rider) || !rider.isAlive()) {
                continue;
            }
            Belt belt = Belt.holds(car, rider) ? Belt.at(car, seat) : Belt.NONE;
            boolean bag = (bags & Airbags.forSeat(car, seat, angle)) != 0;
            boolean front = Math.cos(angle) > 0.7;
            boolean inFront = front && (seat == 0 || seat == 1 && Airbags.isBeside(car));
            double hurt = hurt(impact, angle, belt, belt.compareTo(Belt.THREE_POINT) >= 0 ? Belt.takes(car) : 0.0, bag) * much;
            Vec3 at = car.seatOffset(seat);
            com.reiko.cars.cage.CageFit cage = car instanceof CustomCar custom ? custom.stats().cage : null;
            if (!front && at.x * Math.sin(angle) > 0.0) {
                // (It's their door that's coming in: unless there are bars across it that stop it.)
                hurt *= cage == null ? 1.25 : 1.25 - 0.25 * cage.guard(com.reiko.cars.cage.CageTest.Hit.SIDE);
            }
            if (cage != null && cage.design().is(com.reiko.cars.cage.Pick.NETS) && Math.abs(Math.sin(angle)) > 0.7) {
                hurt *= 0.92; // (a net keeps their arms in)
            }
            if (car instanceof CustomCar custom) {
                // A car too stiff to fold up passes more of it on; and a cage's bars are hard, for a head that can reach them.
                hurt *= 1.0 + 0.3 * Mth.clamp(1.0 - custom.stats().crashShare(angle), 0.0, 1.0);
                hurt *= belt == Belt.HARNESS ? 1.0 : cage != null ? cage.bump() : custom.build().has(PartSlot.ROLL_CAGE) ? 1.15 : 1.0;
            }
            boolean thrown = false;
            if (CarsConfig.get(CarsConfig.CRASH_EJECTS)) {
                if (car.carType().isAstride()) {
                    thrown = impact > OFF_A_BIKE;
                } else if (inFront && belt == Belt.NONE && !bag && !car.carType().isMachine()) {
                    thrown = impact > (car.airy() > 0.4F ? THROUGH * 0.75 : THROUGH);
                }
            }
            if (inFront && belt == Belt.NONE && !bag && !thrown && impact > HEAD && car.hasWindshield()) {
                star(car, seat, impact);
            }
            if (thrown) {
                throwOut(car, level, rider, impact);
            }
            if (hurt >= 0.5) {
                rider.hurt(car.damageSources().source(thrown ? THROWN : belt == Belt.NONE && Belt.at(car, seat) != Belt.NONE ? UNBELTED : CRASH), (float) hurt);
            }
            if (rider instanceof ServerPlayer player && rider.isAlive() && impact > 0.9 && belt != Belt.NONE) {
                CarAdvancements.award(player, "saved_by_the_belt");
            }
            if (cage != null && cage.guard(com.reiko.cars.cage.CageTest.Hit.at(angle)) >= 0.6F && impact > 0.9 && rider instanceof ServerPlayer player && rider.isAlive()) {
                CarAdvancements.award(player, "saved_by_the_cage");
            }
        }
    }

    /** Somebody's head has met the windshield in front of {@code seat}. */
    private static void star(CarEntity car, int seat, double impact) {
        CarDamage damage = car.condition().damage();
        if (damage.window(CarDamage.WINDSHIELD) == CarDamage.SHATTERED) {
            return;
        }
        float across = (float) (0.5 - car.seatOffset(seat).x / (car.across() * 0.86));
        car.setCondition(car.condition().withDamage(damage.withCrack(CarDamage.WINDSHIELD, new Crack(across, 0.62F, 4 + (int) (impact * 6.0), true, car.getRandom().nextInt(Crack.PATTERNS)))));
    }

    /** {@code rider} leaves {@code car} the way it was going, and it isn't. */
    static void throwOut(CarEntity car, ServerLevel level, LivingEntity rider, double impact) {
        CarDamage damage = car.condition().damage();
        boolean glass = car.hasWindshield() && damage.window(CarDamage.WINDSHIELD) != CarDamage.SHATTERED;
        Vec3 ahead = car.forward();
        Vec3 side = car.left().scale(car.seatOffset(Math.max(0, car.seatOf(rider))).x);
        rider.stopRiding();
        double high = car.getY() + car.tall();
        Vec3 beyond = car.position().add(ahead.scale(car.length() / 2.0 + 0.5)).add(side);
        Vec3 onTop = car.position().add(ahead.scale(car.length() * 0.2)).add(side);
        for (Vec3 to : new Vec3[] {beyond.add(0.0, car.tall() * 0.55, 0.0), new Vec3(beyond.x, high, beyond.z), new Vec3(onTop.x, high + 0.05, onTop.z)}) {
            if (level.noBlockCollision(rider, rider.getDimensions(Pose.STANDING).makeBoundingBox(to))) {
                rider.teleportTo(to.x, to.y, to.z);
                rider.setDeltaMovement(ahead.scale(Math.min(1.6, impact * 0.75)).add(0.0, 0.28 + 0.12 * impact, 0.0));
                rider.hurtMarked = true;
                break;
            }
        }
        if (glass) {
            car.setCondition(car.condition().withDamage(car.condition().damage().withWindow(CarDamage.WINDSHIELD, CarDamage.SHATTERED)));
        }
        if (rider instanceof ServerPlayer player) {
            CarAdvancements.award(player, car.carType().isAstride() ? "off_a_bike" : "through_the_glass");
        }
    }

    /** {@code player} does up their belt, or undoes it. */
    public static void buckle(ServerPlayer player, boolean on) {
        if (!(player.getVehicle() instanceof CarEntity car)) {
            return;
        }
        int seat = car.seatOf(player);
        if (seat < 0 || Belt.at(car, seat) == Belt.NONE || car.isBuckled(seat) == on) {
            return;
        }
        car.setBuckled(seat, on);
        car.level().playSound(null, player.getX(), player.getY() + 0.6, player.getZ(), on ? ModSounds.BELT_CLICK.get() : ModSounds.BELT_OFF.get(), SoundSource.PLAYERS, 0.6F, 1.0F);
        if (on) {
            CarAdvancements.award(player, "buckled_up");
        }
    }

    /** Whether {@code rider} would be glad of a reminder: there's a belt there, and it isn't on. */
    public static boolean isLoose(CarEntity car, @Nullable Entity rider) {
        int seat = rider == null ? -1 : car.seatOf(rider);
        return seat >= 0 && Belt.at(car, seat) != Belt.NONE && !car.isBuckled(seat);
    }
}
