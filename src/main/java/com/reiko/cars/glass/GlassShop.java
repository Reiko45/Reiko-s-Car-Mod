package com.reiko.cars.glass;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

/** The two benches that glass is worked at: the Lamp Bench, for lights, and the Glass Bench, for windows. */
public enum GlassShop implements StringRepresentable {
    LAMPS, GLASS;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What {@code code} is of, if it's something that's made here; or null. */
    @Nullable
    public GlassDesign read(String code) {
        return this == LAMPS ? LampDesign.of(code) : PaneDesign.of(code);
    }

    /** What a code somebody's been given is of; or null. */
    @Nullable
    public GlassDesign shared(String text) {
        return this == LAMPS ? LampDesign.shared(text) : PaneDesign.shared(text);
    }

    public Component displayName() {
        return Component.translatable(this == LAMPS ? "container.reikocars.lamp_bench" : "container.reikocars.glass_bench");
    }
}
