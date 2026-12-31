package com.reiko.cars.casting;

import com.reiko.cars.casting.BlockDesign.Metal;
import com.reiko.cars.casting.BlockDesign.Walls;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Blocks to start from. */
public enum BlockPreset {
    /** What's in half the cars there are. */
    EVERYDAY(BlockLayout.I4, false, 86, 86, Metal.IRON, Walls.ORDINARY),
    /** Two cylinders, and hardly anything to carry about. */
    SHOEBOX(BlockLayout.FLAT2, false, 94, 74, Metal.ALUMINUM, Walls.ORDINARY),
    ODD_ONE(BlockLayout.I5, false, 90, 86, Metal.IRON, Walls.ORDINARY),
    /** Six lying down, and as light as they come. */
    PANCAKE(BlockLayout.FLAT6, false, 98, 72, Metal.MAGNESIUM, Walls.THICK),
    /** Wide and short, for revs. */
    REVVER(BlockLayout.V8, false, 104, 70, Metal.ALUMINUM, Walls.ORDINARY),
    /** And as much as goes into one. */
    BORED_OUT(BlockLayout.V8, false, 114, 94, Metal.TOUGH_IRON, Walls.ORDINARY),
    HOWLER(BlockLayout.V10, false, 98, 76, Metal.ALUMINUM, Walls.ORDINARY),
    SIXTEEN(BlockLayout.V16, false, 84, 80, Metal.BRONZE, Walls.ORDINARY),
    LONG_HAUL(BlockLayout.I6, true, 120, 150, Metal.TOUGH_IRON, Walls.THICK),
    BIG_LUMP(BlockLayout.THUMPER, false, 112, 96, Metal.ALUMINUM, Walls.ORDINARY),
    HEARTBEAT(BlockLayout.VTWIN, false, 107, 110, Metal.IRON, Walls.ORDINARY),
    HORNET(BlockLayout.INLINE_FOUR, false, 82, 48, Metal.MAGNESIUM, Walls.THICK);

    public final BlockDesign design;

    BlockPreset(BlockLayout layout, boolean diesel, int bore, int stroke, Metal metal, Walls walls) {
        this.design = new BlockDesign(layout, diesel, bore, stroke, metal, walls);
    }

    public Component displayName() {
        return Component.translatable("casting.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }

    /** Which one {@code design} is, or null. */
    @Nullable
    public static BlockPreset of(BlockDesign design) {
        for (BlockPreset preset : values()) {
            if (preset.design.equals(design)) {
                return preset;
            }
        }
        return null;
    }
}
