package com.reiko.cars.machining;

import com.reiko.cars.custom.Workmanship;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** How practiced a machinist is. It comes from making parts, and it's what decides how good the best of theirs can be. */
public enum Rank {
    APPRENTICE(0, Workmanship.GOOD, 1.0F),
    MACHINIST(150, Workmanship.FINE, 0.92F),
    TOOLMAKER(500, Workmanship.PRECISION, 0.84F),
    MASTER(1200, Workmanship.MASTERPIECE, 0.76F);

    /** The points it takes. A step that comes out just right is worth ten, or up to fifteen on a race part. */
    public final int points;
    /** The best they can make. */
    public final Workmanship best;
    /** How fast the machines get away from them, against a beginner. */
    public final float pace;

    Rank(int points, Workmanship best, float pace) {
        this.points = points;
        this.best = best;
        this.pace = pace;
    }

    public static Rank of(int points) {
        Rank rank = APPRENTICE;
        for (Rank each : values()) {
            if (points >= each.points) {
                rank = each;
            }
        }
        return rank;
    }

    /** The one above it, or null for a master. */
    @Nullable
    public Rank next() {
        return this == MASTER ? null : values()[ordinal() + 1];
    }

    public Component displayName() {
        return Component.translatable("machinist.reikocars." + name().toLowerCase(Locale.ROOT));
    }
}
