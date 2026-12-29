package com.reiko.cars.client.security;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.security.Hotwiring;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** A car's security on the player's side: getting under its dash with wire strippers. */
public final class SecurityClient {
    private static int notAgainTill;

    private SecurityClient() {
    }

    /** At the wheel with no key and Wire Strippers in hand, the use key takes the cover off the steering column. */
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.isUseItem() || event.isCanceled() || minecraft.player == null || !Hotwiring.hasStrippers(minecraft.player)) {
            return;
        }
        CarEntity car = Hotwiring.wanting(minecraft.player);
        if (car == null) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (event.getHand() == InteractionHand.MAIN_HAND && minecraft.player.tickCount >= notAgainTill) {
            notAgainTill = minecraft.player.tickCount + 10;
            PacketDistributor.sendToServer(new SecurityPayload(SecurityPayload.COVER_OFF));
        }
    }
}
