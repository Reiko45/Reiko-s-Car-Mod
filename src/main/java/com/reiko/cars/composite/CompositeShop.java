package com.reiko.cars.composite;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** Where panels are made of cloth and resin: the Layup Table, and the Autoclave they can be baked in. */
public enum CompositeShop implements StringRepresentable {
    TABLE, AUTOCLAVE;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("block.reikocars." + (this == TABLE ? "layup_table" : "autoclave"));
    }
}
