package com.reiko.cars.badge;

import com.reiko.cars.car.CarEntity;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Where on a car a badge goes. */
public enum BadgePlace {
    /** The middle of the grille; on a motorcycle, both sides of the tank. */
    GRILLE,
    /** A cap on the middle of every wheel. */
    WHEELS,
    /** At the left of each number plate. */
    PLATES;

    public static final BadgePlace[] ALL = values();

    /** "Grille", "Wheels" or "Number plates". */
    public Component title(CarEntity car) {
        return Component.translatable("badge.reikocars.place." + (this == GRILLE && car.carType().isLittle() ? car.carType().isBike() ? "tank" : "nose" : name().toLowerCase(java.util.Locale.ROOT)));
    }

    /** Why {@code car} takes no badge here, or null if it does. */
    @Nullable
    public Component refusal(CarEntity car) {
        if (car.carType().isMachine() || car.carType().isPaver()) {
            return Component.translatable("badge.reikocars.machine");
        }
        return this == WHEELS && (car.carType().isBike() || car.carType().isSled()) ? Component.translatable(car.carType().isSled() ? "badge.reikocars.no_wheels" : "badge.reikocars.bike_wheels") : null;
    }
}
