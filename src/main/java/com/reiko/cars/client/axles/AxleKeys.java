package com.reiko.cars.client.axles;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.client.offroad.OffRoadKeys;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.network.CarActionPayload;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The switches for how a car's wheels all turn, and for picking its lift axles up: at the wheel of one that has them. */
public final class AxleKeys {
    private enum AtTheWheel implements IKeyConflictContext {
        STEERS, LIFTS;

        @Override
        public boolean isActive() {
            CustomCar car = driving(Minecraft.getInstance());
            return car != null && Minecraft.getInstance().screen == null && (this == STEERS ? car.stats().axles.hasModes() : car.stats().axles.lifts() != 0);
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this;
        }
    }

    public static final KeyMapping MODE = key("steer_mode", InputConstants.KEY_BACKSPACE, AtTheWheel.STEERS);
    public static final KeyMapping LIFT = key("lift_axles", InputConstants.KEY_RSHIFT, AtTheWheel.LIFTS);
    public static final List<KeyMapping> KEYS = List.of(MODE, LIFT);

    private AxleKeys() {
    }

    private static KeyMapping key(String name, int key, IKeyConflictContext where) {
        return new KeyMapping("key.reikocars." + name, where, InputConstants.Type.KEYSYM, key, "key.categories.reikocars");
    }

    /** The car somebody built that we're at the wheel of, or null. */
    @Nullable
    static CustomCar driving(Minecraft minecraft) {
        return OffRoadKeys.driving(minecraft) instanceof CustomCar car ? car : null;
    }

    /** Every tick, before the car's. */
    public static void tick(Minecraft minecraft) {
        CustomCar car = driving(minecraft);
        while (MODE.consumeClick()) {
            if (car != null) {
                PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.STEER_MODE));
            }
        }
        while (LIFT.consumeClick()) {
            if (car != null) {
                PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.LIFT_AXLES));
            }
        }
    }
}
