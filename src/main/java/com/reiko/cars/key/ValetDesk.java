package com.reiko.cars.key;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.network.Tell;
import com.reiko.cars.network.ValetPayload;
import com.reiko.cars.network.ValetsPayload;
import com.reiko.cars.security.Fob;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import org.jetbrains.annotations.Nullable;

/** What an owner does about the valet keys that are out for their car, from wherever they are: changes what one can do, or takes it back. */
public final class ValetDesk {
    private ValetDesk() {
    }

    /** The car with that id, wherever it is, so long as it's loaded; or the one a key in {@code player}'s hand's for. */
    @Nullable
    private static CarEntity find(ServerPlayer player, UUID id) {
        if (id.equals(Util.NIL_UUID)) {
            for (InteractionHand hand : InteractionHand.values()) {
                CarEntity car = Fob.find(player, CarKeys.codeOf(player.getItemInHand(hand)));
                if (car != null) {
                    return car;
                }
            }
            return null;
        }
        for (ServerLevel level : player.server.getAllLevels()) {
            if (level.getEntity(id) instanceof CarEntity car) {
                return car;
            }
        }
        return null;
    }

    public static void receive(ServerPlayer player, ValetPayload payload) {
        CarEntity car = find(player, payload.car());
        if (car == null || !act(player, car, payload)) {
            player.displayClientMessage(Component.translatable("key.reikocars.valet.cant_reach"), true);
            return;
        }
        Tell.player(player, list(car));
    }

    /** Does what {@code payload} says, if it's any business of {@code player}'s. */
    public static boolean act(ServerPlayer player, CarEntity car, ValetPayload payload) {
        if (car.owner() == null || !car.canManage(player)) {
            return false;
        }
        Valets valets = car.valets();
        Valet valet = valets.get(payload.code());
        if (valet != null) {
            switch (payload.action()) {
                case ValetPayload.SET -> valets.set(valet.called(payload.label()).with(payload.limits()));
                case ValetPayload.HOME -> valets.moveHome(valet);
                case ValetPayload.AGAIN -> valets.set(valet.startedAt(-1L));
                case ValetPayload.CANCEL -> valets.cancel(valet.code());
                default -> {
                }
            }
        }
        return true;
    }

    public static ValetsPayload list(CarEntity car) {
        Valet driving = car.valets().driving();
        return new ValetsPayload(car.getUUID(), car.getDisplayName(), driving == null ? 0L : driving.code(),
                driving == null || car.getControllingPassenger() == null ? "" : car.getControllingPassenger().getName().getString(), car.valets().all());
    }
}
