package com.reiko.cars.composite;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.registry.ModDataComponents;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Which parts a mold can be taken off, and then made of cloth and resin: panels, near enough, that somebody'd paint. */
public final class Moldable {
    private static final Set<PartKind> KINDS = EnumSet.of(PartKind.FRONT, PartKind.GRILLE, PartKind.FRONT_BUMPER, PartKind.HOOD, PartKind.FENDERS, PartKind.DOOR, PartKind.ROOF, PartKind.SKIRTS,
            PartKind.REAR, PartKind.REAR_BUMPER, PartKind.SPOILER, PartKind.MIRRORS, PartKind.TANK, PartKind.TRAILER_FENDERS, PartKind.SLEEPER, PartKind.TRUNK_LID);
    /** What's been made of it all along, and what isn't a panel at all: a soft top, or a drum. */
    private static final Set<String> OTHERWISE = Set.of("hood_carbon", "roof_carbon", "roof_carson", "roof_soft", "roof_folding", "canopy_surrey", "farm_roof_umbrella", "farm_weights_suitcase",
            "grille_handmade", "bumper_front_handmade", "bumper_rear_handmade", "spoiler_handmade");
    /** How much of what can be seen of it has to be panel: less of a door, as there's so much to the inside of one, and a window in it. */
    private static final float ENOUGH = 0.24F;
    private static final float ENOUGH_DOOR = 0.08F;
    private static final Map<String, Boolean> TAKES = new ConcurrentHashMap<>();

    private Moldable() {
    }

    public static boolean takes(@Nullable CustomPart part) {
        return part != null && KINDS.contains(part.kind()) && !part.isHandmade() && !OTHERWISE.contains(part.id()) && !part.isLight() && !part.isPack() && !CustomPartItem.isTwoColored(part)
                && TAKES.computeIfAbsent(part.id(), id -> Bed.painted(part) >= (part.kind() == PartKind.DOOR ? ENOUGH_DOOR : ENOUGH));
    }

    /** What's wrong with taking a mold off {@code stack} just now, or null if there's nothing. */
    @Nullable
    static Component wrong(ItemStack stack) {
        if (!takes(CustomPartItem.of(stack))) {
            return Component.translatable("gui.reikocars.composite.not_panel");
        }
        if (CustomPartItem.rust(stack) > Rust.CLEAN) {
            return Component.translatable("gui.reikocars.composite.rusty");
        }
        return CustomPartItem.grade(stack) == Grade.JUNK ? Component.translatable("gui.reikocars.composite.junk") : null;
    }

    /** Whether {@code stack} is a part with cloth in it and paint on that: it can be sanded back to the weave. */
    static boolean isPaintedOver(ItemStack stack) {
        return CustomPartItem.of(stack) != null && stack.has(ModDataComponents.COMPOSITE.get()) && !CustomPartItem.fitted(stack, 0).isWoven();
    }

    /** How much of it's hinges, brackets, glass and the like, which stay as they are whatever the panel's made of: 0 to 1, by weight. */
    static float metal(PartKind kind) {
        return switch (kind) {
            case DOOR, SLEEPER -> 0.25F;
            case FRONT, REAR, GRILLE, TANK, MIRRORS -> 0.18F;
            case FRONT_BUMPER, REAR_BUMPER -> 0.15F;
            default -> 0.05F;
        };
    }

    /** How many sheets of cloth one layer of {@code part} takes: it goes by how big it is, and so by what one in steel weighs. */
    public static int sheets(CustomPart part) {
        float mass = part.plain().mass();
        return mass <= 9.0F ? 1 : mass <= 26.0F ? 2 : mass <= 70.0F ? 3 : 5;
    }
}
