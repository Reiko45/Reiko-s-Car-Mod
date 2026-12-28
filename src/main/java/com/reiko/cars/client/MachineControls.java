package com.reiko.cars.client;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.construction.Machine;
import com.reiko.cars.network.MachineInputPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The mouse buttons, in a construction machine that's working: they run the machine, not the driver's hands. */
final class MachineControls {
    private static int sent;
    private static int since;
    /** A click too quick to still be down at the next tick. */
    private static int clicked;

    private MachineControls() {
    }

    /** The machine the player's working, if they are. */
    @Nullable
    static Machine working(Minecraft minecraft) {
        if (minecraft.player == null || !(minecraft.player.getVehicle() instanceof CarEntity car) || car.getControllingPassenger() != minecraft.player) {
            return null;
        }
        Machine machine = car.machine();
        return machine != null && machine.working() ? machine : null;
    }

    /** Tells the server which buttons are down, as they change (and now and then, so it knows they still are). */
    static void tick(Minecraft minecraft) {
        int buttons = 0;
        if (working(minecraft) != null && minecraft.screen == null) {
            buttons = clicked | (minecraft.options.keyAttack.isDown() ? Machine.PRIMARY : 0) | (minecraft.options.keyUse.isDown() ? Machine.SECONDARY : 0);
        }
        clicked = 0;
        since++;
        if (buttons != sent || buttons != 0 && since >= 10) {
            sent = buttons;
            since = 0;
            if (minecraft.getConnection() != null) {
                PacketDistributor.sendToServer(new MachineInputPayload(buttons));
            }
        }
    }

    /** No punching, placing or opening things while the buttons are the machine's. */
    static void keepHands(InputEvent.InteractionKeyMappingTriggered event) {
        if ((event.isAttack() || event.isUseItem()) && working(Minecraft.getInstance()) != null) {
            clicked |= event.isAttack() ? Machine.PRIMARY : Machine.SECONDARY;
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }
}
