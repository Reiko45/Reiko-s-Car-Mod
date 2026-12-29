package com.reiko.cars.sheet;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * What a panel's worked with. The first few are drawn along the metal; the rest are laid on it from corner to corner. How wide and how
 * high each goes is in pixels, with what it starts at.
 */
public enum SheetTool {
    /** Rolls a smooth bulge. */
    WHEEL(true, 1.5F, 9.0F, 4.0F, -0.8F, 6.0F, 1.6F),
    /** Folds a sharp crease. */
    BRAKE(true, 1.0F, 7.0F, 2.5F, -0.8F, 6.0F, 1.2F),
    /** Runs a narrow line, raised or sunk. */
    BEAD(true, 0.5F, 1.2F, 0.7F, -0.5F, 0.5F, 0.4F),
    /** Cuts a hole. */
    SNIPS(false, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F),
    /** Welds on a scoop. */
    SCOOP(false, 0.0F, 0.0F, 0.0F, 0.6F, 5.0F, 2.0F),
    /** Presses a row of slots. */
    LOUVERS(false, 0.0F, 0.0F, 0.0F, 0.25F, 0.8F, 0.45F),
    /** Welds on a fin. */
    FIN(true, 0.0F, 0.0F, 0.0F, 0.5F, 4.0F, 1.6F),
    /** Sets a row of rivets. */
    RIVETS(true, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

    public static final List<SheetTool> ALL = List.of(values());

    /** Drawn along the metal, at whatever pace the hand goes, rather than laid on it from corner to corner. */
    public final boolean drawn;
    public final float narrowest;
    public final float widest;
    public final float width;
    public final float lowest;
    public final float highest;
    public final float height;

    SheetTool(boolean drawn, float narrowest, float widest, float width, float lowest, float highest, float height) {
        this.drawn = drawn;
        this.narrowest = narrowest;
        this.widest = widest;
        this.width = width;
        this.lowest = lowest;
        this.highest = highest;
        this.height = height;
    }

    /** Whether it's more metal, welded on: that takes a sheet of its own. */
    public boolean isWelded() {
        return this == SCOOP || this == FIN;
    }

    /** Whether it moves the metal itself, so that it can be hammered smooth. */
    public boolean stretches() {
        return this == WHEEL || this == BRAKE;
    }

    /** Whether it can face either way. */
    public boolean faces() {
        return this == SCOOP || this == LOUVERS;
    }

    public Component displayName() {
        return Component.translatable("sheet.reikocars.tool." + name().toLowerCase(Locale.ROOT));
    }

    public Component about() {
        return Component.translatable("sheet.reikocars.tool." + name().toLowerCase(Locale.ROOT) + ".about");
    }
}
