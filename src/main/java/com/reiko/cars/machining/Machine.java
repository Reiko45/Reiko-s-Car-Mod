package com.reiko.cars.machining;

import com.reiko.cars.registry.ModBlocks;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** The two machines in a machine shop: one turns the work against a cutter, the other turns the cutter against the work. */
public enum Machine implements StringRepresentable {
    LATHE, MILL;

    public Component displayName() {
        return (this == LATHE ? ModBlocks.LATHE : ModBlocks.MILLING_MACHINE).get().getName();
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
