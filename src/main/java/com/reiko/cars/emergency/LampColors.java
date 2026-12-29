package com.reiko.cars.emergency;

import com.reiko.cars.custom.Fitted;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** The two colors of a light bar that flashes: its left side's and its right side's, kept as one number, twelve bits each. */
public final class LampColors {
    private LampColors() {
    }

    /** One side's color. */
    public static int side(int pair, boolean left) {
        int color = left ? pair >> 12 & 0xFFF : pair & 0xFFF;
        return (color >> 8 & 15) * 0x110000 | (color >> 4 & 15) * 0x1100 | (color & 15) * 0x11;
    }

    /** {@code pair} with that side dyed {@code rgb}, as bright as a lamp has to be. */
    public static int dyed(int pair, boolean left, int rgb) {
        int light = grey(rgb) ? 0xFFFFFF : Fitted.glow(rgb);
        int color = Math.round((light >> 16 & 255) / 17.0F) << 8 | Math.round((light >> 8 & 255) / 17.0F) << 4 | Math.round((light & 255) / 17.0F);
        return left ? pair & 0xFFF | color << 12 : pair & 0xFFF000 | color;
    }

    /** (White, and grey and black, are all just clear glass.) */
    private static boolean grey(int rgb) {
        int most = Mth.clamp(Math.max(rgb >> 16 & 255, Math.max(rgb >> 8 & 255, rgb & 255)), 1, 255);
        return most - Math.min(rgb >> 16 & 255, Math.min(rgb >> 8 & 255, rgb & 255)) < most * 0.2F;
    }

    /** Both of them, to look at. */
    public static Component swatch(int pair) {
        return Component.translatable("duty.reikocars.lamps", Component.literal("\u2588\u2588").withColor(side(pair, true)), Component.literal("\u2588\u2588").withColor(side(pair, false)));
    }
}
