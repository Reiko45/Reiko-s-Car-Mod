package com.reiko.cars.gears;

import com.reiko.cars.blower.Blowers;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.turbo.Turbos;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Building up what takes an engine's power to the wheels: a gearbox in its case, with its clutch on the front; a driveline, which is a driveshaft and
 * what holds it, with a transfer case if it goes to all four; and an axle in its housing. They go together on an Engine Stand by the same
 * rules an engine does, and {@link com.reiko.cars.custom.Engines} asks here about anything that isn't one. So does a turbo, round its core, and a
 * supercharger in its case: what's different about those is in {@link Turbos} and {@link Blowers}. And so do carburetors, fuel injection and fuel pumps, in their bodies: see {@link FuelSystems}; and radiators and water pumps: see {@link CoolingSystem}.
 * And bottles of nitrous, and what sprays it: {@link NitrousSystems}.
 *
 * <p>A gearbox does without some of its gears: one that isn't there just can't be used. It needs everything else.
 */
public final class Cases {
    private static final List<PartSlot> DRIVEN = List.of(PartSlot.PROP_SHAFT, PartSlot.JOINTS);
    private static final List<PartSlot> SPLIT = List.of(PartSlot.PROP_SHAFT, PartSlot.JOINTS, PartSlot.TRANSFER_CASE);
    private static final List<PartSlot> AXLE = List.of(PartSlot.CARRIER, PartSlot.RING_PINION, PartSlot.AXLE_SHAFTS, PartSlot.DIFF_COVER);

    private static final Map<PartSlot, String> STOCK = Map.ofEntries(Map.entry(PartSlot.GEAR_BEARINGS, "gearbearings_ball"), Map.entry(PartSlot.GEAR_SHAFTS, "gearshafts_forged"),
            Map.entry(PartSlot.SYNCHROS, "synchro_brass"), Map.entry(PartSlot.GEAR_COVER, "gearcover_stamped"), Map.entry(PartSlot.CLUTCH, "clutch_organic"),
            Map.entry(PartSlot.PRESSURE_PLATE, "pressureplate_stock"), Map.entry(PartSlot.PROP_SHAFT, "propshaft_steel"), Map.entry(PartSlot.JOINTS, "joints_cross"),
            Map.entry(PartSlot.TRANSFER_CASE, "transfer_chain"), Map.entry(PartSlot.CARRIER, "carrier_open"), Map.entry(PartSlot.RING_PINION, "ringpinion_helical"),
            Map.entry(PartSlot.AXLE_SHAFTS, "axleshafts_forged"), Map.entry(PartSlot.DIFF_COVER, "diffcover_stamped"));

    private Cases() {
    }

    public static boolean isGearbox(CustomPart part) {
        return part.isCase() && part.kind() == PartKind.TRANSMISSION;
    }

    /** Whether it's one of those that come in one piece, which there's no getting into. */
    public static boolean isWhole(CustomPart part) {
        return !part.isCase() && (part.kind() == PartKind.TRANSMISSION || part.kind() == PartKind.DRIVETRAIN || part.kind() == PartKind.DIFFERENTIAL || part.kind() == PartKind.BOOST
                || !part.isBike() && (part.kind() == PartKind.INTAKE || part.kind() == PartKind.PUMP || part.kind() == PartKind.RADIATOR));
    }

    /** Where in a car the thing is that has {@code slot} in it: its engine, its gearbox, its driveline, its axle, its turbo or supercharger, its intake, its fuel pump, its nitrous, its radiator or its water pump. */
    public static PartSlot home(PartSlot slot) {
        return switch (slot) {
            case PROP_SHAFT, JOINTS, TRANSFER_CASE -> PartSlot.DRIVETRAIN;
            case CARRIER, RING_PINION, AXLE_SHAFTS, DIFF_COVER -> PartSlot.DIFFERENTIAL;
            default -> NitrousSystems.home(slot) != null ? NitrousSystems.home(slot) : CoolingSystem.home(slot) != null ? CoolingSystem.home(slot) : FuelSystems.home(slot) != null ? FuelSystems.home(slot) : slot.kind.group == PartKind.Group.GEARS ? PartSlot.TRANSMISSION : slot.kind.goesInCase() ? PartSlot.BOOST : PartSlot.ENGINE;
        };
    }

    /** The places there are in {@code part}, in the order it's put together. */
    public static List<PartSlot> slots(CustomPart part) {
        if (part.kind() == PartKind.BOOST) {
            return part.isBlowerCase() ? Blowers.slots(part) : Turbos.SLOTS;
        }
        if (part.isFuelCase()) {
            return FuelSystems.slots(part);
        }
        if (part.isNitrousCase()) {
            return NitrousSystems.slots(part);
        }
        if (part.isCoolingCase()) {
            return CoolingSystem.slots(part);
        }
        if (part.kind() == PartKind.DIFFERENTIAL) {
            return AXLE;
        }
        if (part.kind() == PartKind.DRIVETRAIN) {
            return part.stat("both") > 0.0F ? SPLIT : DRIVEN;
        }
        List<PartSlot> out = new ArrayList<>(List.of(PartSlot.GEAR_BEARINGS, PartSlot.GEAR_SHAFTS));
        out.addAll(PartSlot.GEARS.subList(0, (int) part.stat("speeds")));
        out.addAll(List.of(PartSlot.SYNCHROS, PartSlot.GEAR_COVER, PartSlot.CLUTCH, PartSlot.PRESSURE_PLATE));
        return out;
    }

    /** What must be in {@code part} before {@code slot}'s part can be. */
    public static List<PartSlot> needs(CustomPart part, PartSlot slot) {
        if (part.isBlowerCase()) {
            return Blowers.needs(part, slot);
        }
        if (part.isNitrousCase()) {
            return NitrousSystems.needs(slot);
        }
        return part.isCoolingCase() ? CoolingSystem.needs(slot) : part.isFuelCase() ? FuelSystems.needs(part, slot) : switch (slot) {
            case GEAR_SHAFTS -> List.of(PartSlot.GEAR_BEARINGS);
            case GEAR_1, GEAR_2, GEAR_3, GEAR_4, GEAR_5, GEAR_6, GEAR_7, GEAR_8, SYNCHROS, CLUTCH, GEAR_COVER -> List.of(PartSlot.GEAR_SHAFTS);
            case PRESSURE_PLATE -> List.of(PartSlot.CLUTCH);
            case JOINTS -> List.of(PartSlot.PROP_SHAFT);
            case RING_PINION, AXLE_SHAFTS -> List.of(PartSlot.CARRIER);
            case DIFF_COVER -> List.of(PartSlot.RING_PINION);
            default -> Turbos.needs(slot);
        };
    }

    /** What's over {@code slot}, and has to come off to get at it; or null. */
    @Nullable
    public static PartSlot over(PartSlot slot) {
        return switch (slot) {
            case GEAR_BEARINGS, GEAR_SHAFTS, GEAR_1, GEAR_2, GEAR_3, GEAR_4, GEAR_5, GEAR_6, GEAR_7, GEAR_8, SYNCHROS -> PartSlot.GEAR_COVER;
            case CARRIER, RING_PINION -> PartSlot.DIFF_COVER;
            default -> null;
        };
    }

    /** Where {@code gear} would go in {@code engine}, the first place that's free: the last if they're all taken. For any other part, its only place. */
    public static PartSlot slotFor(Fitted engine, CustomPart part) {
        if (part.kind() != PartKind.GEAR_PAIR || !isGearbox(engine.part())) {
            return PartSlot.of(part.kind()).getFirst();
        }
        List<PartSlot> gears = PartSlot.GEARS.subList(0, (int) engine.part().stat("speeds"));
        return gears.stream().filter(slot -> !engine.inside().has(slot)).findFirst().orElse(gears.getLast());
    }

    /** Why {@code part} could never go in {@code in}, whatever's there already, or null. */
    @Nullable
    public static Component unfit(CustomPart in, PartSlot slot, CustomPart part) {
        return slots(in).contains(slot) ? FuelSystems.unfit(in, part) : Component.translatable(part.kind() == PartKind.TRANSFER_CASE && in.kind() == PartKind.DRIVETRAIN
                ? "custom.reikocars.no_transfer" : "custom.reikocars.not_in_case", part.displayName(), in.displayName());
    }

    // ---- how it looks ----

    /** The sizes gears are drawn in, by the teeth on the one that drives; tools/models/custom_gears.py makes one of each. */
    private static final int SIZES = 3;

    /** Which of a pair of gears' models to use in {@code slot} of {@code gearcase}: the nearest to how many teeth it has. */
    public static String gearModel(CustomPart gearcase, PartSlot slot, Fitted pair) {
        return "t" + Math.min(36, Math.max(12, Math.round(Teeth.in(gearcase, slot, pair) / (float) SIZES) * SIZES));
    }

    /** How far back in a gearbox what's in {@code slot} is, in pixels from the front one's. (The same sum as {@code pitch} in custom_gears.py.) */
    public static float along(CustomPart gearcase, PartSlot slot) {
        int gear = PartSlot.GEARS.indexOf(slot);
        return gear < 0 ? 0.0F : gear * 1.05F;
    }

    /** What's missing from {@code built}, or loose in it. */
    public static List<BuildStats.Problem> problems(Fitted built) {
        List<BuildStats.Problem> out = new ArrayList<>();
        boolean geared = !isGearbox(built.part());
        for (PartSlot slot : slots(built.part())) {
            Fitted fitted = built.inside().get(slot);
            if (fitted != null && !fitted.isTight()) {
                out.add(new BuildStats.Problem(slot.displayName(), slot, BuildStats.Reason.LOOSE));
            } else if (fitted == null && slot.kind != PartKind.GEAR_PAIR && slot != PartSlot.BLOWER_BYPASS && !NitrousSystems.isExtra(slot) && !CoolingSystem.isExtra(slot)) { // (those are only nice to have)
                out.add(new BuildStats.Problem(slot.displayName(), slot, BuildStats.Reason.MISSING));
            }
            geared |= fitted != null && slot.kind == PartKind.GEAR_PAIR;
        }
        if (!geared) {
            out.add(new BuildStats.Problem(PartSlot.GEAR_1.displayName(), PartSlot.GEAR_1, BuildStats.Reason.MISSING));
        }
        return out;
    }

    /** {@code part} with these parts in it, and stock ones for the rest, all made to {@code grade} and tight. */
    public static Fitted with(CustomPart part, Grade grade, CustomPart... parts) {
        Build inside = Build.EMPTY;
        for (PartSlot slot : slots(part)) {
            CustomPart in = CustomParts.get(slot.kind == PartKind.GEAR_PAIR ? "gear_helical" : part.isTurboCore() ? Turbos.STOCK.get(slot) : part.isBlowerCase() ? Blowers.STOCK.get(slot) : part.isFuelCase() ? FuelSystems.stock(part, slot)
                    : part.isNitrousCase() ? NitrousSystems.stock(slot) : part.isCoolingCase() ? CoolingSystem.stock(slot) : STOCK.get(slot));
            for (CustomPart other : parts) {
                if (other.kind() == slot.kind) {
                    in = other;
                }
            }
            if (NitrousSystems.isExtra(slot) && !List.of(parts).contains(in)) {
                continue; // (nothing keeps those warm unless somebody asks for it)
            }
            inside = inside.with(slot, new Fitted(in, grade, slot.kind.bolts, in.factoryColor()));
        }
        return new Fitted(part, grade, part.kind().bolts, part.factoryColor(), Rust.CLEAN, inside, 0);
    }

    /** {@code built} with its gears cut to {@code teeth}, first to last (0 for one that's to be left as it came). */
    public static Fitted cut(Fitted built, int... teeth) {
        Build inside = built.inside();
        for (int i = 0; i < teeth.length; i++) {
            PartSlot slot = isGearbox(built.part()) ? PartSlot.GEARS.get(i) : PartSlot.RING_PINION;
            if (inside.has(slot)) {
                inside = inside.with(slot, inside.get(slot).withSetting(teeth[i]));
            }
        }
        return built.withInside(inside);
    }
}
