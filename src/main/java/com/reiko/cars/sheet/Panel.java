package com.reiko.cars.sheet;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * What a sheet of metal is worked into. Its pattern is the same for every frame, and it's stretched to fit whichever one it goes on: so many
 * pixels wide and tall ({@code tools/models/custom_sheet.py} has the same). One that's on top of a car, a hood or a roof or a trunk lid, has the
 * car's front along its top, and one that's on its side has the front at its left. A set of fenders' has the edge round the wheel along its
 * bottom, unrolled from the front over the top to the back, once for the front wheels and once for the back ones; a door's has its
 * window's edge along its top. (New ones go at the end: they're saved by where they are here.)
 */
public enum Panel {
    HOOD("hood_handmade", 24, 16, 4, true, 1),
    FENDERS("fenders_handmade", 28, 6, 6, false, 1),
    DOOR("door_handmade", 18, 12, 3, false, 4),
    ROOF("roof_handmade", 24, 18, 5, true, 1),
    TRUNK("trunk_handmade", 24, 16, 4, true, 1);

    /** The part it makes. */
    public final String part;
    public final int width;
    public final int height;
    /** How many sheets it takes to start one. */
    public final int sheets;
    /** Whether it lies across the top of a car, so that what's done to one side of it can be done to the other at once. */
    public final boolean top;
    /** How many can be clamped down together, and come out alike. */
    public final int most;

    Panel(String part, int width, int height, int sheets, boolean top, int most) {
        this.part = part;
        this.width = width;
        this.height = height;
        this.sheets = sheets;
        this.top = top;
        this.most = most;
    }

    /** Whether there's one for the front of a car and one for the back of it, on the bench at the same time. */
    public boolean hasEnds() {
        return this == FENDERS;
    }

    /** Where it goes on a car, or the first of the places it does. */
    public PartSlot slot() {
        return switch (this) {
            case HOOD -> PartSlot.HOOD;
            case FENDERS -> PartSlot.FENDERS;
            case DOOR -> PartSlot.DOOR_FL;
            case ROOF -> PartSlot.ROOF;
            case TRUNK -> PartSlot.TRUNK_LID;
        };
    }

    /** Every place there is for one: there are four doors to a car, or two. */
    public List<PartSlot> slots() {
        return this == DOOR ? PartSlot.DOORS : List.of(slot());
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
