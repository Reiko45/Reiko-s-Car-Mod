package com.reiko.cars.wheels;

import com.reiko.cars.custom.CustomPart;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** How much of a wheel is rim, and how much tire. The tire comes up as high on all of them; what's bigger is the hole in it. */
public enum Size {
    SMALL(0.54F), STANDARD(0.66F), BIG(0.78F);

    /** How big the rim is, as a share of the tire's radius. */
    public final float share;

    Size(float share) {
        this.share = share;
    }

    /** How big the rim is in a tire of radius {@code r}: a monster truck's are nearly all tire. */
    public float rim(float r) {
        return r * (r > 10.0F ? share * 0.7F : share);
    }

    public Component displayName() {
        return Component.translatable("wheels.reikocars.size." + name().toLowerCase(Locale.ROOT));
    }

    /** What size {@code part} is: a rim, or a tire. All but the ones people make themselves are the standard size. */
    public static Size of(@Nullable CustomPart part) {
        return part == null || part.design() == null ? STANDARD : part.design() instanceof RimDesign rim ? rim.size() : ((TireDesign) part.design()).size();
    }

    static Size byIndex(int index) {
        return values()[Math.min(index, values().length - 1)];
    }
}
