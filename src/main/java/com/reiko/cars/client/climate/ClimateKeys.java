package com.reiko.cars.client.climate;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.offroad.OffRoadKeys;
import com.reiko.cars.network.ClimatePayload;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;

/** The driver's switches for the weather: the wipers (tapped, to set them; held, for the washers), and the heater and air conditioning. */
public final class ClimateKeys {
    /** Held for longer than this, in ticks, it isn't a tap. */
    private static final int TAP = 6;

    private enum AtTheWheel implements IKeyConflictContext {
        WIPERS, CLIMATE;

        @Override
        public boolean isActive() {
            CarEntity car = OffRoadKeys.driving(Minecraft.getInstance());
            return car != null && Minecraft.getInstance().screen == null && (this == WIPERS ? car.hasWipers() : car.hasCab() || !car.climateUnit().isNone());
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other instanceof AtTheWheel;
        }
    }

    public static final KeyMapping WIPERS = key("wipers", InputConstants.KEY_UP, AtTheWheel.WIPERS);
    public static final KeyMapping CLIMATE = key("climate", InputConstants.KEY_GRAVE, AtTheWheel.CLIMATE);
    public static final List<KeyMapping> KEYS = List.of(WIPERS, CLIMATE);

    private static int held;

    private ClimateKeys() {
    }

    private static KeyMapping key(String name, int key, IKeyConflictContext where) {
        return new KeyMapping("key.reikocars." + name, where, InputConstants.Type.KEYSYM, key, "key.categories.reikocars");
    }

    /** Every tick, before the car's. */
    public static void tick(Minecraft minecraft) {
        CarEntity car = OffRoadKeys.driving(minecraft);
        if (car == null) {
            held = 0;
            KEYS.forEach(KeyMapping::consumeClick);
            return;
        }
        while (CLIMATE.consumeClick()) {
            PacketDistributor.sendToServer(new ClimatePayload(ClimatePayload.CLIMATE));
        }
        boolean tapped = false;
        while (WIPERS.consumeClick()) {
            tapped = true;
        }
        if (WIPERS.isDown()) {
            if (++held > TAP && held % 5 == 0) {
                PacketDistributor.sendToServer(new ClimatePayload(ClimatePayload.SQUIRT));
            }
        } else {
            // (One that came and went between two ticks counts too.)
            if (held > 0 && held <= TAP || held == 0 && tapped) {
                PacketDistributor.sendToServer(new ClimatePayload(ClimatePayload.WIPERS));
            }
            held = 0;
        }
    }
}
