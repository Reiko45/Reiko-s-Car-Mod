package com.reiko.cars.plating;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** The three stops a part makes on its way to shining: the Buffing Wheel, the Plating Tank and the Engraver's Bench. */
public enum PlatingShop implements StringRepresentable {
    WHEEL, TANK, BENCH;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("container.reikocars." + switch (this) {
            case WHEEL -> "buffing_wheel";
            case TANK -> "plating_tank";
            case BENCH -> "engravers_bench";
        });
    }
}
