package com.reiko.cars.wheels;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** The two machines that wheels of somebody's own come out of: the Wheel Foundry, for rims, and the Tire Press. */
public enum WheelShop implements StringRepresentable {
    FOUNDRY, PRESS;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Whether {@code design} is for something it makes. */
    public boolean makes(WheelDesign design) {
        return design instanceof RimDesign == (this == FOUNDRY);
    }

    public Component displayName() {
        return Component.translatable(this == FOUNDRY ? "container.reikocars.wheel_foundry" : "container.reikocars.tire_press");
    }
}
