package com.reiko.cars.security;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.HotwirePayload;
import com.reiko.cars.network.Tell;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModParticles;
import com.reiko.cars.registry.ModSounds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Starting a car with no key: the cover's off the steering column, and there's a bundle of wires. What each one is isn't written on it; but
 * touch two together and something happens, or doesn't, and it can be worked out from that. Twist the one that's always live to the
 * ignition's, and then touch the starter's to it. Which color's which is the same every time for one car, until its locks are changed.
 *
 * <p>An immobilizer makes it harder: a chip's two wires have to be joined first, and a hidden switch has to be found.
 */
public final class Hotwiring {
    /** What a wire's for. */
    public enum Wire {
        BATTERY, IGNITION, STARTER, LIGHTS, HORN, GROUND,
        /** A chip key's reader, there and back. */
        CHIP_OUT, CHIP_IN
    }

    /** What came of it. */
    public enum Result {
        /** The cover's off; nothing happens; the dash lights up; sparks, and a jolt; the lights flash; the horn sounds. */
        BEGUN, NOTHING, DASH, SPARK, LIGHTS, HORN,
        /** It turns over and doesn't catch; it runs for a second and dies; it turns over with no spark at all. */
        CRANKS, DIES, NO_SPARK,
        /** The chip's out of the way; and it sets the alarm off. */
        BYPASSED, CHIP_ALARM,
        /** The switch isn't there; and it is. */
        NOT_HERE, FOUND,
        STARTED, OVER;

        public static final Result[] ALL = values();
    }

    /** How long it takes to feel around in one place, in ticks. */
    public static final int SEARCH = 40;

    /** Somebody under a dash. */
    public static final class Attempt {
        final int car;
        final List<Wire> wires;
        boolean live;
        boolean bypassed;
        boolean found;
        private long free;

        Attempt(CarEntity car) {
            this.car = car.getId();
            wires = Hotwiring.wires(car);
        }

        public List<Wire> wires() {
            return wires;
        }

        /** For the game's own tests: ready for the next thing straight away. */
        public void rest() {
            free = 0L;
        }

        public boolean isLive() {
            return live;
        }

        public boolean isFound() {
            return found;
        }

        int flags() {
            return (live ? HotwirePayload.LIVE : 0) | (bypassed ? HotwirePayload.BYPASSED : 0) | (found ? HotwirePayload.FOUND : 0);
        }

        /** What touching wire {@code a} to wire {@code b} does, on a car with that immobilizer. */
        public Result touch(int a, int b, int immobilizer) {
            Wire one = wires.get(a);
            Wire other = wires.get(b);
            if (one.ordinal() > other.ordinal()) {
                Wire swap = one;
                one = other;
                other = swap;
            }
            if (one == Wire.CHIP_OUT && other == Wire.CHIP_IN) {
                bypassed = true;
                return Result.BYPASSED;
            }
            // (Twisted to the battery, the ignition's wire is as live as that is.)
            boolean fed = one == Wire.BATTERY || live && one == Wire.IGNITION;
            if (!fed) {
                return Result.NOTHING;
            }
            return switch (other) {
                case IGNITION -> {
                    live = true;
                    yield Result.DASH;
                }
                case STARTER -> !live ? Result.CRANKS : immobilizer == CarSecurity.CHIP && !bypassed ? Result.DIES
                        : immobilizer == CarSecurity.KILL_SWITCH && !found ? Result.NO_SPARK : Result.STARTED;
                case LIGHTS -> Result.LIGHTS;
                case HORN -> Result.HORN;
                case GROUND -> Result.SPARK;
                default -> Result.CHIP_ALARM;
            };
        }
    }

    private static final Map<UUID, Attempt> AT_IT = new HashMap<>();

    private Hotwiring() {
    }

    /** What each wire in {@code car}'s column is, in the order they hang there. */
    public static List<Wire> wires(CarEntity car) {
        boolean chip = immobilizer(car) == CarSecurity.CHIP;
        List<Wire> wires = new ArrayList<>(List.of(Wire.values()).subList(0, chip ? 8 : 6));
        Collections.shuffle(wires, new Random(car.getUUID().getLeastSignificantBits() * 31L + car.lockCode()));
        return wires;
    }

    static int immobilizer(CarEntity car) {
        return car instanceof CustomCar custom ? custom.security().kind(PartSlot.IMMOBILIZER) : 0;
    }

    public static boolean hasStrippers(Player player) {
        return player.getMainHandItem().is(ModItems.WIRE_STRIPPERS.get()) || player.getOffhandItem().is(ModItems.WIRE_STRIPPERS.get());
    }

    /** Whether {@code player}'s at the wheel of a car that wants a key they haven't got, or one with its wires hanging out: there's something to do there. */
    @Nullable
    public static CarEntity wanting(Player player) {
        return player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == player && !car.isHotwired() && (!car.keyedIn() && !car.unlicensed() || car.hasWiresOut()) ? car : null;
    }

    /** The cover comes off. */
    public static void begin(ServerPlayer player) {
        CarEntity car = wanting(player);
        if (car == null || !hasStrippers(player)) {
            return;
        }
        Component no = Theft.refusal(player, car);
        if (no != null) {
            player.displayClientMessage(no, true);
            return;
        }
        Attempt attempt = new Attempt(car);
        AT_IT.put(player.getUUID(), attempt);
        tell(player, car, attempt, Result.BEGUN, -1, -1);
    }

    /** For the game's own tests: the attempt they're at. */
    @Nullable
    public static Attempt attempt(ServerPlayer player) {
        return AT_IT.get(player.getUUID());
    }

    public static void leave(ServerPlayer player) {
        AT_IT.remove(player.getUUID());
    }

    /** The car they're at, if they're still at it. */
    @Nullable
    private static CarEntity at(ServerPlayer player, @Nullable Attempt attempt) {
        if (attempt == null) {
            return null;
        }
        CarEntity car = wanting(player);
        if (car == null || car.getId() != attempt.car || !hasStrippers(player) || Theft.refusal(player, car) != null) {
            leave(player);
            Tell.player(player, HotwirePayload.over(attempt.car));
            return null;
        }
        return car;
    }

    /** Two wires touched together. */
    public static void touch(ServerPlayer player, int a, int b) {
        Attempt attempt = AT_IT.get(player.getUUID());
        CarEntity car = at(player, attempt);
        long now = player.level().getGameTime();
        if (car == null || a == b || a < 0 || b < 0 || a >= attempt.wires.size() || b >= attempt.wires.size() || now < attempt.free) {
            return;
        }
        attempt.free = now + 4;
        Result result = attempt.touch(a, b, immobilizer(car));
        boolean flat = car instanceof CustomCar custom && !custom.hasCurrent();
        if (flat && result != Result.BYPASSED) {
            result = Result.NOTHING; // there's nothing in the battery for them to do it with
        }
        happen(player, car, result);
        tell(player, car, attempt, result, a, b);
    }

    private static void happen(ServerPlayer player, CarEntity car, Result result) {
        Vec3 at = player.getEyePosition().add(car.forward().scale(0.6)).add(0.0, -0.5, 0.0);
        switch (result) {
            case DASH -> player.level().playSound(null, at.x, at.y, at.z, ModSounds.DASH_CHIME.get(), SoundSource.PLAYERS, 0.6F, 1.0F);
            case SPARK, CHIP_ALARM -> {
                player.level().playSound(null, at.x, at.y, at.z, ModSounds.WIRE_SPARK.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(ModParticles.METAL_SPARK.get(), at.x, at.y, at.z, 9, 0.05, 0.04, 0.05, 0.03);
                }
                player.hurt(player.damageSources().generic(), 1.0F);
                if (result == Result.CHIP_ALARM && Theft.isThief(player, car)) {
                    CarSignals.brokenInto(car, player);
                } else {
                    Theft.risk(player, car, 0.15F, Incident.Kind.TRIED);
                }
            }
            case LIGHTS -> car.flashLights();
            case HORN -> car.honk();
            case CRANKS, NO_SPARK -> car.playSound(ModSounds.STARTER_CRANK.get(), 0.9F, 1.0F);
            case DIES -> car.playSound(ModSounds.ENGINE_DIES.get(), 0.9F, 1.0F);
            case BYPASSED -> player.level().playSound(null, at.x, at.y, at.z, ModSounds.WIRE_JOIN.get(), SoundSource.PLAYERS, 0.6F, 1.0F);
            case STARTED -> start(player, car);
            default -> {
            }
        }
    }

    private static void start(ServerPlayer player, CarEntity car) {
        AT_IT.remove(player.getUUID());
        boolean thief = Theft.isThief(player, car);
        car.setWiresOut(true);
        car.setHotwired(true);
        car.checkKey();
        CarAdvancements.award(player, "hotwired");
        if (thief) {
            Theft.drivenOff(player, car);
        }
    }

    /** With the wires hanging out from the last time, they've only to be put back together. */
    public static void again(ServerPlayer player) {
        CarEntity car = wanting(player);
        if (car == null || !car.hasWiresOut() || immobilizer(car) != 0 || Theft.refusal(player, car) != null || car instanceof CustomCar custom && !custom.hasCurrent()) {
            return;
        }
        start(player, car);
        Tell.player(player, HotwirePayload.over(car.getId()));
    }

    /** They feel around in one of the places there might be a switch. */
    public static void search(ServerPlayer player, int place) {
        Attempt attempt = AT_IT.get(player.getUUID());
        CarEntity car = at(player, attempt);
        long now = player.level().getGameTime();
        if (car == null || attempt.found || now < attempt.free) {
            return;
        }
        attempt.free = now + SEARCH - 4;
        attempt.found = car instanceof CustomCar custom && immobilizer(car) == CarSecurity.KILL_SWITCH && custom.security().hidden() == place;
        player.playNotifySound(attempt.found ? ModSounds.SWITCH_CLICK.get() : net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.7F, 1.0F);
        tell(player, car, attempt, attempt.found ? Result.FOUND : Result.NOT_HERE, place, -1);
    }

    /** Whoever has the key puts the wires back where they were, and the cover on. */
    public static void tidy(ServerPlayer player) {
        if (player.getVehicle() instanceof CarEntity car && car.hasWiresOut() && !car.isHotwired() && car.holdsKeyFor(player)) {
            car.setWiresOut(false);
            car.playSound(ModSounds.WIRE_JOIN.get(), 0.6F, 0.9F);
            player.displayClientMessage(Component.translatable("security.reikocars.tidied"), true);
            leave(player);
            Tell.player(player, HotwirePayload.over(car.getId()));
        }
    }

    private static void tell(ServerPlayer player, CarEntity car, Attempt attempt, Result result, int a, int b) {
        int flags = attempt.flags() | (car.hasWiresOut() ? HotwirePayload.WIRES_OUT : 0) | (car.holdsKeyFor(player) ? HotwirePayload.HAS_KEY : 0)
                | (immobilizer(car) == 0 ? HotwirePayload.PLAIN : 0);
        Tell.player(player, new HotwirePayload(car.getId(), attempt.wires.size(), flags, result.ordinal(), a, b));
    }
}
