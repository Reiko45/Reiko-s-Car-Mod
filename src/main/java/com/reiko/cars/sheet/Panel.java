package com.reiko.cars.sheet;

import com.reiko.cars.custom.CustomPart;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * What a sheet of metal is worked into. Its pattern is the same for every frame, and it's stretched to fit whichever one it goes on: so many
 * pixels wide and tall ({@code tools/models/custom_sheet.py} has the same). A hood's has the nose along its top. A set of fenders' has the
 * edge round the wheel along its bottom, unrolled from the front over the top to the back, once for the front wheels and once for the back ones.
 */
public enum Panel {
    HOOD("hood_handmade", 24, 16, 4),
    FENDERS("fenders_handmade", 28, 6, 6);

    /** The part it makes. */
    public final String part;
    public final int width;
    public final int height;
    /** How many sheets it takes to start one. */
    public final int sheets;

    Panel(String part, int width, int height, int sheets) {
        this.part = part;
        this.width = width;
        this.height = height;
        this.sheets = sheets;
    }

    /** What {@code part} is made as, or null if it isn't made at a Sheet Metal Bench. */
    @Nullable
    public static Panel of(@Nullable CustomPart part) {
        for (Panel panel : values()) {
            if (part != null && part.is(panel.part)) {
                return panel;
            }
        }
        return null;
    }

    public Component displayName() {
        return Component.translatable("sheet.reikocars.panel." + name().toLowerCase(Locale.ROOT));
    }
}
