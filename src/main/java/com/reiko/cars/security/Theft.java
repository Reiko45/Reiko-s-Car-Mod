package com.reiko.cars.security;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Getting into a car, and off with it, without its key: whose cars that can be done to, which is for the server to say
 * ({@code driving.carTheft}), and what comes of it. Anybody can do it to a car that's their own.
 */
public final class Theft {
    /** Whose locks can be picked, and cars hotwired, besides one's own. */
    public enum Rule {
        /** Nobody's. */
        NOBODY,
        /** Anybody's who's on the server at the time, and could do something about it. */
        OWNER_ONLINE,
        /** Anybody's. */
        ANYBODY
    }

    private Theft() {
    }

    /** Why {@code player} may not try to get into {@code car} without its key, or null if they may. */
    @Nullable
    public static Component refusal(Player player, CarEntity car) {
        if (car.isImpounded()) {
            return Component.translatable("impound.reikocars.held");
        }
        if (car.owner() == null || car.holdsKeyFor(player)) {
            return null;
        }
        if (car.isForSale() || car.rental() != null) {
            return Component.translatable("security.reikocars.not_this_one");
        }
        Rule rule = CarsConfig.theft();
        if (rule == Rule.NOBODY) {
            return Component.translatable("security.reikocars.theft_off", car.ownerName());
        }
        if (rule == Rule.OWNER_ONLINE && (player.getServer() == null || player.getServer().getPlayerList().getPlayer(car.owner()) == null)) {
            return Component.translatable("security.reikocars.owner_offline", car.ownerName());
        }
        if (com.reiko.cars.garage.GarageDoors.garaged(car)) {
            return Component.translatable("car.reikocars.garaged", car.ownerName());
        }
        return null;
    }

    /** Whether it's somebody else's that {@code player} has no key to. */
    public static boolean isThief(Player player, CarEntity car) {
        return car.owner() != null && !car.holdsKeyFor(player);
    }

    /** {@code thief} did that to {@code car}, which is parked: its dashcam may have seen them. */
    public static void note(CarEntity car, @Nullable Player thief, Incident.Kind kind) {
        if (car instanceof CustomCar custom && !car.level().isClientSide) {
            custom.security().note(kind, thief);
        }
    }

    /** {@code thief} has got it running without its key. */
    static void drivenOff(ServerPlayer thief, CarEntity car) {
        note(car, thief, Incident.Kind.HOTWIRED);
        car.setStolen(true);
        car.log().write(Logbook.Kind.STOLEN, Component.empty(), CarLog.name(thief), -1.0);
        if (car instanceof CustomCar custom && custom.security().kind(PartSlot.IMMOBILIZER) == CarSecurity.TRACKER) {
            tellOwner(car, Component.translatable("security.reikocars.driven_off", car.kindName(), car.blockPosition().getX(), car.blockPosition().getY(), car.blockPosition().getZ()));
        }
    }

    /** Pages its owner, wherever they are; false if they aren't on. */
    static boolean tellOwner(CarEntity car, Component message) {
        ServerPlayer owner = car.owner() == null || car.getServer() == null ? null : car.getServer().getPlayerList().getPlayer(car.owner());
        if (owner == null) {
            return false;
        }
        owner.sendSystemMessage(message.copy().withStyle(ChatFormatting.RED));
        owner.playNotifySound(ModSounds.PAGER.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    /** Whether a slip with a pick, or a wrong wire, sets it off: likelier with an alarm that's more than what it came with. */
    static void risk(ServerPlayer player, CarEntity car, float chance, Incident.Kind kind) {
        boolean better = car instanceof CustomCar custom && custom.security().kind(PartSlot.ALARM) > 0;
        if (isThief(player, car) && car.getRandom().nextFloat() < (better ? chance * 2.0F : chance)) {
            CarSignals.triggerAlarm(car, player, kind);
        } else {
            note(car, player, kind);
        }
    }

    static BlockPos at(CarEntity car) {
        return car.blockPosition();
    }
}
