package com.reiko.cars.client.emergency;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.emergency.Siren;
import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.network.WaterGunPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a police car's or a fire engine's keys and buttons do on the player's side: the siren key does one thing pressed and another held
 * down, and the attack button's the water gun's while they're on that.
 */
public final class DutyKeys {
    /** How long the siren key's held before it's the siren and not the lights, in ticks. */
    private static final int HOLDS = 7;
    /** How often the server's told the water's still on, in ticks. */
    private static final int REMINDS = 10;

    /** How long it's been down, or -1; and whether that's been told to the server. */
    private static int down = -1;
    private static boolean told;
    private static boolean sprays;
    private static int since;
    /** A click too quick to still be down at the next tick. */
    private static boolean clicked;

    private DutyKeys() {
    }

    /** Takes the siren key, if they're driving a custom car with a siren on it. */
    public static void tick(Minecraft minecraft, KeyMapping key) {
        spray(minecraft);
        CustomCar car = minecraft.player != null && minecraft.player.getVehicle() instanceof CustomCar driven && driven.getControllingPassenger() == minecraft.player
                && driven.duty().siren() != null ? driven : null;
        if (car == null) {
            down = -1;
            told = false;
            return;
        }
        boolean pressed = false;
        while (key.consumeClick()) {
            pressed = true;
        }
        boolean held = key.isDown() && minecraft.screen == null;
        if (down < 0 && !pressed && !held) {
            return;
        }
        down = Math.max(down, 0) + 1;
        boolean lights = car.build().has(PartSlot.LIGHT_BAR) || car.duty().hasFlashers();
        if (!told && held && (down >= HOLDS || car.duty().siren() == Siren.HAND && !lights)) {
            told = true;
            send(CarActionPayload.SIREN_HOLD);
        }
        if (!held) {
            send(told ? CarActionPayload.SIREN_LET_GO : CarActionPayload.SIREN);
            down = -1;
            told = false;
        }
    }

    private static void send(int action) {
        PacketDistributor.sendToServer(new CarActionPayload(action));
    }

    /** The car whose water gun they're on, if they are. */
    @Nullable
    public static CustomCar gunning(Minecraft minecraft) {
        return minecraft.player != null && minecraft.player.getVehicle() instanceof CustomCar car && car.duty().gun.gunner() == minecraft.player ? car : null;
    }

    private static void spray(Minecraft minecraft) {
        boolean on = gunning(minecraft) != null && minecraft.screen == null && (minecraft.options.keyAttack.isDown() || clicked);
        clicked = false;
        since++;
        if ((on != sprays || on && since >= REMINDS) && minecraft.getConnection() != null) {
            PacketDistributor.sendToServer(new WaterGunPayload(on));
            sprays = on;
            since = 0;
        }
    }

    /** No punching what's in front of the car while the button's the gun's. */
    public static void keepHands(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && gunning(Minecraft.getInstance()) != null) {
            clicked = true;
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }
}
