package com.reiko.cars.cage;

import com.reiko.cars.interior.Fabric;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** Everything there is to pick about a roll cage but where its bars go: each is a number, up to {@link #most}. The order's what a design's saved in: new ones go at the end. */
public enum Pick {
    /** Which cabin it was measured for, by its number: {@link CageRoom#LIST}. */
    CABIN(15, 2),
    /** One of {@link com.reiko.cars.chassis.FrameDesign.Metal}. */
    METAL(2, 0),
    /** How thick the main bars are, by {@link CageDesign#SIZES}; and their walls, by {@link CageDesign#WALLS}. */
    SIZE(4, 2), WALL(3, 1),
    FINISH(2, 1), COLOR(0xFFFFFF, 0x2A2D33),
    PADS(2, 0), FABRIC(Fabric.ALL.size() - 1, Fabric.CLOTH.ordinal()), PAD_COLOR(0xFFFFFF, 0x26272B), THREAD(0xFFFFFF, 0xD8322E),
    GUSSETS(2, 0), NETS(1, 0), NET_COLOR(0xFFFFFF, 0xC42220);

    // What's on the bars.
    public static final int BARE = 0;
    public static final int PAINTED = 1;
    public static final int CHROMED = 2;
    // Where they're padded: nowhere, by everybody's heads, or all over.
    public static final int NO_PADS = 0;
    public static final int BY_HEADS = 1;
    public static final int ALL_OVER = 2;
    // The plates in its corners: none, plain, or with holes in.
    public static final int NO_PLATES = 0;
    public static final int PLATES = 1;
    public static final int DRILLED = 2;

    public static final List<Pick> ALL = List.of(values());

    /** As much as it can be, and what it is till somebody says. */
    public final int most;
    public final int usual;

    Pick(int most, int usual) {
        this.most = most;
        this.usual = usual;
    }

    public boolean isColor() {
        return most == 0xFFFFFF;
    }

    int bits() {
        return 32 - Integer.numberOfLeadingZeros(most);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** "Padding". */
    public Component displayName() {
        return Component.translatable("cage.reikocars.pick." + id());
    }

    /** What {@code value} is called. */
    public Component say(int value) {
        if (isColor()) {
            for (com.reiko.cars.dashboard.DashColor each : com.reiko.cars.dashboard.DashColor.values()) {
                if (each.rgb == value) {
                    return each.displayName();
                }
            }
            return Component.literal(com.reiko.cars.paint.Paint.hex(value));
        }
        return switch (this) {
            case CABIN -> CageRoom.LIST.get(Math.min(value, CageRoom.LIST.size() - 1)).displayName();
            case METAL -> com.reiko.cars.chassis.FrameDesign.Metal.values()[value].displayName();
            case SIZE -> Component.translatable("cage.reikocars.mm", CageDesign.SIZES[value]);
            case WALL -> Component.translatable("cage.reikocars.mm", String.format(Locale.ROOT, "%.1f", CageDesign.WALLS[value]));
            case FABRIC -> Fabric.ALL.get(value).displayName();
            default -> Component.translatable("cage.reikocars." + id() + "." + value);
        };
    }
}
