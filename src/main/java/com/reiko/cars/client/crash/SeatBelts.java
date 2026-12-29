package com.reiko.cars.client.crash;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.crash.Belt;
import com.reiko.cars.crash.Occupants;
import com.reiko.cars.network.BeltPayload;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** Your own seat belt: the key that does it up and undoes it, and the chime for whoever drives off without it. */
public final class SeatBelts {
    /** Faster than this, in blocks a tick (about 7 mph), the car starts to mind; it gives up after so many chimes, two seconds apart. */
    private static final double MINDS = 0.15;
    private static final int EVERY = 40;
    private static final int GIVES_UP = 10;

    private static final IKeyConflictContext IN_A_SEAT = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.screen == null && seat(minecraft) >= 0;
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this;
        }
    };

    public static final KeyMapping KEY = new KeyMapping("key.reikocars.belt", IN_A_SEAT, InputConstants.Type.KEYSYM, InputConstants.KEY_RETURN, "key.categories.reikocars");

    /** The car it's about, and how long you've been driven about in it with no belt on. */
    @Nullable
    private static CarEntity in;
    private static int loose;

    private SeatBelts() {
    }

    /** Which seat with a belt you're in, or -1. */
    private static int seat(Minecraft minecraft) {
        if (minecraft.player == null || !(minecraft.player.getVehicle() instanceof CarEntity car)) {
            return -1;
        }
        int seat = car.seatOf(minecraft.player);
        return Belt.at(car, seat) == Belt.NONE ? -1 : seat;
    }

    /** Every tick, before the car's. */
    public static void tick(Minecraft minecraft) {
        Entity vehicle = minecraft.player == null ? null : minecraft.player.getVehicle();
        int seat = seat(minecraft);
        if (seat < 0) {
            in = null;
            while (KEY.consumeClick()) {
                // (There's nothing to do up.)
            }
            return;
        }
        CarEntity car = (CarEntity) vehicle;
        if (car != in) {
            in = car;
            loose = 0;
            if (CarsClientConfig.autoBuckle() && !car.isBuckled(seat)) {
                PacketDistributor.sendToServer(new BeltPayload(true));
            }
        }
        boolean toggled = false;
        while (KEY.consumeClick()) {
            toggled = !toggled;
        }
        if (toggled) {
            PacketDistributor.sendToServer(new BeltPayload(!car.isBuckled(seat)));
        }
        if (!Occupants.isLoose(car, minecraft.player)) {
            loose = 0;
        } else if (car.getDeltaMovement().horizontalDistance() > MINDS && !car.carType().isMachine() && car.isEngineRunning()) {
            if (loose % EVERY == EVERY / 2 && loose < EVERY * GIVES_UP) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.BELT_CHIME.get(), 1.0F, 0.5F));
            }
            loose++;
        }
    }

    /** Whether to remind you, over the dashboard. */
    public static boolean isReminding(Minecraft minecraft, CarEntity car) {
        return Occupants.isLoose(car, minecraft.player);
    }
}
