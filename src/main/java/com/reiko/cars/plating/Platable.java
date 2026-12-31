package com.reiko.cars.plating;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.registry.ModDataComponents;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Which parts can be buffed and plated: those that are metal, and that anybody'd want to look at. */
public final class Platable {
    private static final Set<PartKind> KINDS = EnumSet.of(PartKind.ENGINE, PartKind.INTAKE, PartKind.BOOST, PartKind.ALTERNATOR, PartKind.NITROUS, PartKind.TRANSMISSION,
            PartKind.DRIVETRAIN, PartKind.DIFFERENTIAL, PartKind.EXHAUST, PartKind.MUFFLER, PartKind.EXHAUST_TIPS, PartKind.STEERING, PartKind.SUSPENSION, PartKind.SPRINGS,
            PartKind.SHOCKS, PartKind.SWAY_BAR, PartKind.BRAKE, PartKind.RIM, PartKind.FRONT, PartKind.GRILLE, PartKind.HEADLIGHTS, PartKind.FRONT_BUMPER, PartKind.HOOD, PartKind.FENDERS, PartKind.DOOR,
            PartKind.ROOF, PartKind.SKIRTS, PartKind.CAGE, PartKind.REAR, PartKind.TAILLIGHTS, PartKind.REAR_BUMPER, PartKind.SPOILER, PartKind.MIRRORS, PartKind.ROOF_EXTRA,
            PartKind.STEERING_WHEEL, PartKind.TANK, PartKind.PEGS, PartKind.KICKSTAND, PartKind.OIL_PAN, PartKind.HEADS, PartKind.COVERS, PartKind.GEAR_COVER, PartKind.DIFF_COVER,
            PartKind.HORN, PartKind.ORNAMENT, PartKind.HYDRAULIC_PUMPS, PartKind.DOOR_HINGES, PartKind.SHIFTER, PartKind.WINCH, PartKind.COUPLER, PartKind.TRAILER_FENDERS,
            PartKind.TONGUE, PartKind.SLEEPER, PartKind.EXTRA_AXLE, PartKind.CAB_LIGHTS, PartKind.COMPRESSOR_COVER, PartKind.CHARGE_PIPES, PartKind.CRANK_PULLEY, PartKind.BLOWER_PULLEY,
            PartKind.BLOWER_NOSE, PartKind.BLOWER_BASE, PartKind.AIR_HORNS,
            PartKind.BARRELS, PartKind.NITROUS_STAGE, PartKind.NITROUS_SOLENOID, PartKind.BOTTLE_VALVE, PartKind.PURGE,
            PartKind.FUEL_RAIL, PartKind.FLOAT_BOWL, PartKind.THROTTLE, PartKind.PUMP, PartKind.HEADERS, PartKind.WATER_PUMP, PartKind.RADIATOR_CAP, PartKind.OVERFLOW, PartKind.COOLANT_HOSES, PartKind.TRUNK_LID);
    /** What isn't metal, whatever kind of thing it is: carbon fiber, leather, canvas, rubber, plastic, lights that somebody's built with trim of their own, a disc that pads have to bite on, springs and shocks whose metal somebody's chosen, or a hot dog. */
    private static final Set<String> OTHERWISE = Set.of("hood_carbon", "roof_carbon", "roof_carson", "canopy_surrey", "farm_roof_umbrella", "panel_leather", "muffler_carbon",
            "tips_carbon", "drive_rear_carbon", "belt_drive", "final_belt", "tank_plastic", "roofext_spare", "roofext_surf", "roofext_ski", "roofext_kayak", "roofext_tree",
            "roofext_burger", "roofext_hot_dog", "roofext_taco", "roofext_pizza", "roofext_donut", "roofext_cone", "roofext_coffee", "roofext_fish", "roofext_solar", "roofext_tent",
            "bags_leather", "bags_bedroll", "cargo_cooler", "whip_flag", "whip_led", "tongue_spare", "lights_handmade", "taillights_handmade", "brake_handmade", "chargepipe_rubber",
            "fueltank_plastic", com.reiko.cars.grips.GripDesign.WHEEL, com.reiko.cars.grips.GripDesign.KNOB, com.reiko.cars.seats.SeatDesign.PART, "grille_handmade", "bumper_front_handmade", "bumper_rear_handmade", "spoiler_handmade", "nosbottle_carbon", "purge_lit", "overflow_plastic", "coolhose_rubber", "coolhose_silicone",
            "springs_handmade", "shocks_handmade", "fork_handmade", "bikeshocks_handmade");

    private Platable() {
    }

    public static boolean takes(CustomPart part) {
        return KINDS.contains(part.kind()) && (part.kind() != PartKind.PUMP || part.isPumpBody()) && !part.isLight() && !part.isPack() && !OTHERWISE.contains(part.id()) && !CustomPartItem.isTwoColored(part);
    }

    /** What's wrong with working on {@code stack} at {@code shop} just now, or null if there's nothing. */
    @Nullable
    public static Component wrong(ItemStack stack, PlatingShop shop) {
        CustomPart part = CustomPartItem.of(stack);
        if (part == null || !takes(part)) {
            return Component.translatable("gui.reikocars.plating.not_metal");
        }
        if (com.reiko.cars.wheels.Mounting.isWheel(stack)) {
            return Component.translatable("gui.reikocars.plating.tire_on");
        }
        if (CustomPartItem.rust(stack) > Rust.CLEAN) {
            return Component.translatable("gui.reikocars.plating.rusty");
        }
        if (CustomPartItem.grade(stack) == Grade.JUNK) {
            return Component.translatable("gui.reikocars.plating.junk");
        }
        Plating plating = stack.get(ModDataComponents.PLATING.get());
        return switch (shop) {
            case WHEEL -> plating != null && plating.metal() != Plating.Metal.POLISHED ? Component.translatable("gui.reikocars.plating.plated_already") : null;
            case TANK, BENCH -> plating == null ? Component.translatable("gui.reikocars.plating.buff_first") : null;
        };
    }
}
