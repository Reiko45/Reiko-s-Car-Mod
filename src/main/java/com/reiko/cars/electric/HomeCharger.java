package com.reiko.cars.electric;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Charging a car at home: a box on the garage wall with a cable on it. Take the plug, walk it over to the car and click that with it, and
 * it charges by itself, slowly, for as long as it's left there. Here is what the box, the plug and the car each need to know of the
 * others; {@link HomeChargerBlockEntity} does the work.
 */
public final class HomeCharger {
    /** How full a car is when it starts to charge more slowly, and how slowly it does at the end. */
    private static final double SLOWS_FROM = 0.8;
    private static final double SLOWEST = 0.15;

    /** Who has which charger's plug in their hand; and on a client, as far as the chargers near it say. */
    private static final Map<UUID, GlobalPos> CARRIED = new HashMap<>();
    private static final Map<UUID, GlobalPos> SEEN = new HashMap<>();

    private HomeCharger() {
    }

    /** How far its cable reaches, in blocks. */
    public static double reach() {
        return CarsConfig.get(CarsConfig.HOSE_LENGTH);
    }

    /** How fast a car that's {@code full} takes a charge, as a share of its best. */
    public static double eases(double full) {
        return full <= SLOWS_FROM ? 1.0 : Mth.clamp(1.0 - (1.0 - SLOWEST) * (full - SLOWS_FROM) / (1.0 - SLOWS_FROM), SLOWEST, 1.0);
    }

    /** Whether the charger at {@code pos} still has its plug in {@code car}. (One that isn't loaded can't say, so it does.) */
    public static boolean holds(Level level, BlockPos pos, CarEntity car) {
        return !level.isLoaded(pos) || !car.isPassenger() && level.getBlockEntity(pos) instanceof HomeChargerBlockEntity charger && charger.isPluggedInTo(car);
    }

    // ---- the plug in somebody's hand ----

    static void carry(Player player, BlockPos pos) {
        CARRIED.put(player.getUUID(), GlobalPos.of(player.level().dimension(), pos));
    }

    static void letGo(UUID player) {
        CARRIED.remove(player);
    }

    /** The charger whose plug {@code player} has in their hand, or null. */
    @Nullable
    private static HomeChargerBlockEntity carriedBy(ServerPlayer player) {
        GlobalPos at = CARRIED.get(player.getUUID());
        if (at == null) {
            return null;
        }
        if (at.dimension() == player.level().dimension() && player.level().isLoaded(at.pos())
                && player.level().getBlockEntity(at.pos()) instanceof HomeChargerBlockEntity charger && player.getUUID().equals(charger.carrier())) {
            return charger;
        }
        CARRIED.remove(player.getUUID());
        return null;
    }

    /** On a client: the charger at {@code pos} says who has its plug, if anyone. */
    static void seen(Level level, BlockPos pos, @Nullable UUID carrier) {
        GlobalPos at = GlobalPos.of(level.dimension(), pos);
        SEEN.values().removeIf(at::equals);
        if (carrier != null) {
            SEEN.put(carrier, at);
        }
    }

    /** On a client: whether {@code player} has a charger's plug in their hand. */
    public static boolean seenWithPlug(Player player) {
        GlobalPos at = SEEN.get(player.getUUID());
        if (at == null) {
            return false;
        }
        if (at.dimension() == player.level().dimension() && player.level().getBlockEntity(at.pos()) instanceof HomeChargerBlockEntity charger && player.getUUID().equals(charger.carrier())) {
            return true;
        }
        SEEN.remove(player.getUUID());
        return false;
    }

    /** A click on {@code car}: with a charger's plug in their hand, that's what it's about. Null if it isn't. */
    @Nullable
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return null;
        }
        return player instanceof ServerPlayer user ? plugIn(user, car) ? InteractionResult.CONSUME : null : seenWithPlug(player) ? InteractionResult.SUCCESS : null;
    }

    /** {@code player} clicked {@code car}: plugs it in, if they've a plug in their hand. Whether they had. On the server. */
    public static boolean plugIn(ServerPlayer player, CarEntity car) {
        HomeChargerBlockEntity charger = carriedBy(player);
        if (charger == null) {
            return false;
        }
        Component no = refusal(player, charger, car);
        if (no != null) {
            player.displayClientMessage(no, true);
            return true;
        }
        charger.plugInto(player, car);
        return true;
    }

    @Nullable
    private static Component refusal(ServerPlayer player, HomeChargerBlockEntity charger, CarEntity car) {
        if (!car.takesFuel(FuelType.ELECTRIC)) {
            return Component.translatable(car instanceof com.reiko.cars.custom.CustomCar custom && custom.electricDrive().isElectrified() ? "charger.reikocars.no_plug" : "charge.reikocars.not_electric",
                    car.getDisplayName(), car.fuelType().displayName());
        }
        if (car.pluggedIn() != null) {
            return Component.translatable("charger.reikocars.taken");
        }
        if (!car.canBeUsedBy(player)) {
            return Component.translatable("car.reikocars.not_yours", car.ownerName());
        }
        if (car.isPassenger() || car.getControllingPassenger() != null && Math.abs(car.pace()) > 0.02) {
            return Component.translatable("charger.reikocars.moving");
        }
        return reaches(charger.getBlockPos(), car.plugPoint()) ? null : Component.translatable("charger.reikocars.too_far", car.getDisplayName());
    }

    static boolean reaches(BlockPos pos, Vec3 to) {
        return pos.getCenter().distanceTo(to) <= reach() + 0.75;
    }
}
