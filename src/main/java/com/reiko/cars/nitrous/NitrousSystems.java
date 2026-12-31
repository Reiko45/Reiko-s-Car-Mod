package com.reiko.cars.nitrous;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.fuel.FuelSystems;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Nitrous that's built up by hand: bottles with a valve and a siphon in them, and up to three stages with their solenoids and their jets, each put together on an
 * Engine Stand the way a gearbox is ({@link com.reiko.cars.gears.Cases}); and the lines, the controller and the purge that go on the car. This is what goes in
 * what, and on what. What it all comes to is {@link NitrousSpec}'s to say, and what it does on the road {@link Spraying}'s.
 *
 * <p>Kits that come in one piece do just what they always have, and take none of this.
 */
public final class NitrousSystems {
    private static final List<PartSlot> BOTTLE = List.of(PartSlot.SIPHON, PartSlot.BOTTLE_VALVE, PartSlot.BOTTLE_WARMER);
    private static final List<PartSlot> WET = List.of(PartSlot.NITROUS_SOLENOID, PartSlot.STAGE_FUEL_SOLENOID, PartSlot.STAGE_JETS);
    /** (With no fuel of its own, there's nothing to turn on.) */
    private static final List<PartSlot> DRY = List.of(PartSlot.NITROUS_SOLENOID, PartSlot.STAGE_JETS);
    /** What a plain one has in it. */
    private static final Map<PartSlot, String> STOCK = Map.of(PartSlot.SIPHON, "siphon_straight", PartSlot.BOTTLE_VALVE, "bottlevalve_brass", PartSlot.BOTTLE_WARMER, "bottlewarmer_blanket",
            PartSlot.NITROUS_SOLENOID, "nossolenoid_small", PartSlot.STAGE_FUEL_SOLENOID, "gassolenoid_brass", PartSlot.STAGE_JETS, "nosjets_brass");

    private NitrousSystems() {
    }

    // ---- what goes in what ----

    public static List<PartSlot> slots(CustomPart body) {
        return body.isOwnBottle() ? BOTTLE : isDry(body) ? DRY : WET;
    }

    public static boolean isDry(CustomPart stage) {
        return stage.stat("dry") > 0.0F;
    }

    public static String stock(PartSlot slot) {
        return STOCK.get(slot);
    }

    /** What must be in one before {@code slot}'s part can be. */
    public static List<PartSlot> needs(PartSlot slot) {
        return switch (slot) {
            case BOTTLE_VALVE -> List.of(PartSlot.SIPHON); // (it hangs from the valve, and goes in first)
            case BOTTLE_WARMER -> List.of(PartSlot.BOTTLE_VALVE);
            case STAGE_JETS -> List.of(PartSlot.NITROUS_SOLENOID);
            default -> List.of();
        };
    }

    /** Whether one works without: that's only true of what keeps a bottle warm. */
    public static boolean isExtra(PartSlot slot) {
        return slot == PartSlot.BOTTLE_WARMER;
    }

    /** Which sort of thing {@code part}, that goes in one of these, is for: "bottle" or "stage". */
    public static String goesIn(CustomPart part) {
        return BOTTLE.contains(PartSlot.of(part.kind()).getFirst()) ? "bottle" : "stage";
    }

    /** Which thing on a car {@code slot}'s in, if it's in one of these: the bottles, the first stage, or null. */
    @Nullable
    public static PartSlot home(PartSlot slot) {
        return BOTTLE.contains(slot) ? PartSlot.NITROUS : WET.contains(slot) ? PartSlot.NITROUS_STAGE_1 : null;
    }

    // ---- what goes on what ----

    /** Whether it's one of all these parts. */
    public static boolean isPart(CustomPart part) {
        return part.group() == PartKind.Group.NITROUS;
    }

    /** Whether {@code fitted} has all it needs in it, and tight. */
    public static boolean isWhole(@Nullable Fitted fitted) {
        return fitted != null && fitted.part().isNitrousCase() && Engines.isFinished(fitted);
    }

    /** Whether {@code build} has bottles somebody's made, rather than a kit's or none. */
    public static boolean hasOwn(Build build) {
        CustomPart bottles = build.part(PartSlot.NITROUS);
        return bottles != null && bottles.isOwnBottle();
    }

    /** Whether there's anything of the sort on {@code build}. */
    public static boolean isAny(Build build) {
        return hasOwn(build) || build.has(PartSlot.NITROUS_LINES) || build.has(PartSlot.NITROUS_CONTROLLER) || build.has(PartSlot.PURGE) || PartSlot.STAGES.stream().anyMatch(build::has);
    }

    /** Whether {@code intake} mixes the fuel in itself, whoever made it: nothing tells one of those to put any more in. */
    public static boolean isCarbureted(@Nullable CustomPart intake) {
        return intake != null && (intake.isCarburetor() || intake.is("intake_carburetors") || intake.is("intake_stacks") || intake.is("intake_triple") || intake.is("intake_scoop"));
    }

    /** Why {@code part} doesn't go on {@code build}, for what else is on it; or null if it does. */
    @Nullable
    public static Component refusal(Build build, CustomPart part) {
        CustomPart bottles = build.part(PartSlot.NITROUS);
        if (part.kind() == PartKind.NITROUS && !part.isOwnBottle() && isAny(build)) {
            return Component.translatable("custom.reikocars.kit_has_its_own", part.displayName());
        }
        if (part.kind() != PartKind.NITROUS && isPart(part) && bottles != null && !bottles.isOwnBottle()) {
            return Component.translatable("custom.reikocars.not_on_a_kit", part.displayName(), bottles.displayName());
        }
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (part.isStage() && engine != null) {
            if (engine.stat("fuel") == 2.0F) {
                return Component.translatable("custom.reikocars.nothing_to_burn", part.displayName());
            }
            if (Engines.isDiesel(engine)) {
                return isDry(part) ? null : Component.translatable("custom.reikocars.diesels_go_dry", part.displayName());
            }
            CustomPart intake = build.part(PartSlot.INTAKE);
            if (isDry(part) && isCarbureted(intake)) {
                return Component.translatable("custom.reikocars.dry_wants_injection", part.displayName(), intake.displayName());
            }
        }
        // (And no carburetors behind a dry nozzle's back.)
        if (part.kind() == PartKind.INTAKE && isCarbureted(part) && stages(build).stream().anyMatch(stage -> isDry(stage.part()))) {
            return Component.translatable("custom.reikocars.dry_wants_injection", stages(build).stream().filter(stage -> isDry(stage.part())).findFirst().orElseThrow().part().displayName(), part.displayName());
        }
        return null;
    }

    /** The stages on {@code build}, in the order they go off, whether or not they've all they need. */
    public static List<Fitted> stages(Build build) {
        return PartSlot.STAGES.stream().map(build::get).filter(java.util.Objects::nonNull).toList();
    }

    /** How many cylinders {@code engine} has, for what there's one of to each. */
    public static int cylinders(@Nullable CustomPart engine) {
        return engine == null ? 4 : Math.max(1, (int) engine.stat("cylinders", 4.0F));
    }

    /** How many nozzles there are on {@code stage}. */
    public static int nozzles(CustomPart stage, @Nullable CustomPart engine) {
        return stage.stat("each") > 0.0F ? cylinders(engine) : 1;
    }

    /** The pressure there is in the fuel lines of {@code build}, for a stage to take some from, in bar. */
    public static double bar(Build build) {
        CustomPart intake = build.part(PartSlot.INTAKE);
        return Math.max(0.2, intake != null && intake.isInjection() ? FuelSystems.inLines(build, 0.0) : Math.min(StageJets.isLow(intake) ? 0.4 : 3.0, FuelSystems.pushes(build)));
    }

    /** What a heater round the bottles and a controller take from the battery, all the time. */
    public static double draws(Build build) {
        Fitted bottles = build.get(PartSlot.NITROUS);
        double heats = bottles == null || !bottles.part().isOwnBottle() || !bottles.inside().has(PartSlot.BOTTLE_WARMER) ? 0.0 : bottles.inside().part(PartSlot.BOTTLE_WARMER).stat("current");
        return heats + (build.has(PartSlot.NITROUS_CONTROLLER) ? build.part(PartSlot.NITROUS_CONTROLLER).stat("current") : 0.0);
    }

    // ---- made to size ----

    /** {@code bottles} rolled like that. */
    public static Fitted rolled(Fitted bottles, int count, int across, int length) {
        return bottles.withSetting(new BottleShape(count, BottleShape.widest(across), BottleShape.longest(length), BottleShape.Tested.GOOD).setting());
    }

    /** {@code stage} with jets for so many horsepower, for {@code build}. */
    public static Fitted jetted(Fitted stage, Build build, double horsepower) {
        Fitted jets = stage.inside().get(PartSlot.STAGE_JETS);
        return jets == null ? stage : stage.withInside(stage.inside().with(PartSlot.STAGE_JETS, jets.withSetting(StageJets.best(horsepower, nozzles(stage.part(), build.part(PartSlot.ENGINE)), bar(build)).setting())));
    }
}
