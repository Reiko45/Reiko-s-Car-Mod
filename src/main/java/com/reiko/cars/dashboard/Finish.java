package com.reiko.cars.dashboard;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a dashboard, or a panel let into it, is covered in or made of. */
public enum Finish {
    VINYL(0.0F, 1.0F), LEATHER(5.0F, 1.1F), SUEDE(6.0F, 0.95F), WOOD(4.0F, 1.15F), BRUSHED(3.0F, 1.1F), TURNED(5.0F, 1.1F), CARBON(9.0F, 0.6F), GLOSS(3.0F, 1.0F),
    /** In whatever color the part's painted. */
    PAINTED(2.0F, 1.05F);

    /** What a whole dashboard of it is worth more than a plain one, and weighs against it. */
    final float worth;
    final float heavy;

    Finish(float worth, float heavy) {
        this.worth = worth;
        this.heavy = heavy;
    }

    /** Whether it's sewn, so there's a seam along its edge. */
    public boolean isSewn() {
        return this == LEATHER || this == SUEDE;
    }

    public Component displayName() {
        return Component.translatable("dashboard.reikocars.finish." + name().toLowerCase(Locale.ROOT));
    }

    /** Which one its number {@code what} is of, on something that keeps it as that. */
    public static Finish of(int what) {
        return values()[Math.floorMod(what, values().length)];
    }
}
