package com.reiko.cars.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Building an engine up from its bare block: what goes in it, in what order, and what's still missing. A rotary has fewer parts,
 * of its own sorts; and a diesel takes diesel pistons.
 *
 * <p>An engine that comes in one piece is a finished one of the same sort, in stock parts. It can be used as it is; put it on an
 * Engine Stand, and it's {@link #opened} up into its block and what's in it.
 */
public final class Engines {
    /** What goes in a block, in the order it's put together. */
    public static final List<PartSlot> ORDER = List.of(PartSlot.CRANKSHAFT, PartSlot.RODS, PartSlot.PISTONS, PartSlot.GASKETS, PartSlot.HEADS,
            PartSlot.CAMSHAFT, PartSlot.VALVETRAIN, PartSlot.TIMING, PartSlot.COVERS, PartSlot.OIL_PAN, PartSlot.FLYWHEEL);
    private static final List<PartSlot> ROTARY = List.of(PartSlot.CRANKSHAFT, PartSlot.PISTONS, PartSlot.GASKETS, PartSlot.CAMSHAFT, PartSlot.OIL_PAN,
            PartSlot.FLYWHEEL);

    private static final Map<PartSlot, String> STOCK = Map.ofEntries(Map.entry(PartSlot.CRANKSHAFT, "crank_cast"), Map.entry(PartSlot.RODS, "rods_stock"),
            Map.entry(PartSlot.PISTONS, "pistons_cast"), Map.entry(PartSlot.GASKETS, "gasket_composite"), Map.entry(PartSlot.HEADS, "heads_iron"),
            Map.entry(PartSlot.CAMSHAFT, "cam_stock"), Map.entry(PartSlot.VALVETRAIN, "valves_stock"), Map.entry(PartSlot.TIMING, "timing_belt"),
            Map.entry(PartSlot.COVERS, "covers_stamped"), Map.entry(PartSlot.OIL_PAN, "oil_pan_stock"), Map.entry(PartSlot.FLYWHEEL, "flywheel_stock"));
    private static final Map<PartSlot, String> STOCK_ROTARY = Map.of(PartSlot.CRANKSHAFT, "crank_eccentric", PartSlot.PISTONS, "rotors_cast",
            PartSlot.GASKETS, "seals_iron", PartSlot.CAMSHAFT, "ports_side", PartSlot.OIL_PAN, "oil_pan_stock", PartSlot.FLYWHEEL, "flywheel_stock");

    private Engines() {
    }

    /** What sort of engine it is, block or whole: "v8", "diesel_i4". */
    public static String family(CustomPart engine) {
        return engine.id().substring(engine.id().indexOf('_') + 1);
    }

    public static boolean isRotary(CustomPart engine) {
        return family(engine).equals("rotary");
    }

    public static boolean isDiesel(CustomPart engine) {
        return engine.stat("fuel") == 1.0F;
    }

    /** The places there are in {@code block}. */
    public static List<PartSlot> slots(CustomPart block) {
        return isRotary(block) ? ROTARY : ORDER;
    }

    /** Which of its models {@code part} has in {@code block}: what only goes in one sort of engine only has the one. */
    static String model(CustomPart block, CustomPart part) {
        return part.stat("rotary") > 0.0F && part.kind() != PartKind.GASKETS ? "one" : family(block);
    }

    // ---- the order it goes together in ----

    /** What must be in {@code block} before {@code slot}'s part can be. */
    static List<PartSlot> needs(CustomPart block, PartSlot slot) {
        if (isRotary(block)) {
            return switch (slot) {
                case PISTONS, OIL_PAN, FLYWHEEL -> List.of(PartSlot.CRANKSHAFT);
                case GASKETS -> List.of(PartSlot.PISTONS);
                case CAMSHAFT -> List.of(PartSlot.GASKETS);
                default -> List.of();
            };
        }
        return switch (slot) {
            case RODS, OIL_PAN, FLYWHEEL -> List.of(PartSlot.CRANKSHAFT);
            case PISTONS -> List.of(PartSlot.RODS);
            case GASKETS -> List.of(PartSlot.PISTONS);
            case HEADS -> List.of(PartSlot.GASKETS);
            case CAMSHAFT -> List.of(PartSlot.HEADS);
            case VALVETRAIN, TIMING -> List.of(PartSlot.CAMSHAFT);
            case COVERS -> List.of(PartSlot.VALVETRAIN);
            default -> List.of();
        };
    }

    /** What rests on {@code slot}'s part, and has to come off before it. */
    static List<PartSlot> holds(CustomPart block, PartSlot slot) {
        return slots(block).stream().filter(other -> needs(block, other).contains(slot)).toList();
    }

    /** What's in the way of {@code slot}, or null: the pan, of what's over it; and the valve covers, of what's under them. */
    @Nullable
    private static PartSlot inTheWay(Build inside, PartSlot slot) {
        PartSlot way = switch (slot) {
            case RODS -> PartSlot.OIL_PAN;
            case CAMSHAFT, VALVETRAIN, HEADS -> PartSlot.COVERS;
            default -> null;
        };
        return way != null && inside.has(way) ? way : null;
    }

    /** Why {@code part} can't go in {@code slot} of {@code engine} as it stands, or null if it can. */
    @Nullable
    public static Component refusal(Fitted engine, PartSlot slot, CustomPart part) {
        CustomPart block = engine.part();
        if (!slot.isInside() || slot.kind != part.kind()) {
            return Component.translatable("custom.reikocars.not_in_engine", part.displayName());
        }
        if (!slots(block).contains(slot) || part.stat("rotary") > 0.0F != isRotary(block) && !isShared(part)) {
            return Component.translatable(isRotary(block) ? "custom.reikocars.not_rotary" : "custom.reikocars.only_rotary", part.displayName());
        }
        if (slot == PartSlot.PISTONS && !isRotary(block) && part.stat("diesel") > 0.0F != isDiesel(block)) {
            return Component.translatable(isDiesel(block) ? "custom.reikocars.not_diesel" : "custom.reikocars.only_diesel", part.displayName());
        }
        Build inside = engine.inside();
        if (inside.has(slot)) {
            return Component.translatable("custom.reikocars.taken", slot.displayName(), inside.part(slot).displayName());
        }
        for (PartSlot need : needs(block, slot)) {
            if (!inside.has(need)) {
                return Component.translatable("custom.reikocars.needs_first", need.displayName());
            }
        }
        return stuck(engine, slot);
    }

    /** What fits rotaries and the rest alike. */
    private static boolean isShared(CustomPart part) {
        return part.kind() == PartKind.OIL_PAN || part.kind() == PartKind.FLYWHEEL;
    }

    /** Why what's in {@code slot} can't come out, or null if it can. (Nor can one go in there, with something over where it goes.) */
    @Nullable
    public static Component stuck(Fitted engine, PartSlot slot) {
        for (PartSlot other : holds(engine.part(), slot)) {
            if (engine.inside().has(other)) {
                return Component.translatable("custom.reikocars.take_off_first", other.displayName());
            }
        }
        PartSlot way = inTheWay(engine.inside(), slot);
        return way == null ? null : Component.translatable("custom.reikocars.in_the_way", way.displayName());
    }

    // ---- whether it's finished ----

    /** What's missing from {@code engine}, or loose in it: nothing, for one in one piece. It'll run without its valve covers, for a while. */
    public static List<BuildStats.Problem> problems(Fitted engine) {
        if (!engine.part().isBlock()) {
            return List.of();
        }
        List<BuildStats.Problem> out = new ArrayList<>();
        for (PartSlot slot : slots(engine.part())) {
            Fitted fitted = engine.inside().get(slot);
            if (fitted == null && slot != PartSlot.COVERS) {
                out.add(new BuildStats.Problem(slot.displayName(), slot, BuildStats.Reason.MISSING));
            } else if (fitted != null && !fitted.isTight()) {
                out.add(new BuildStats.Problem(slot.displayName(), slot, BuildStats.Reason.LOOSE));
            }
        }
        return out;
    }

    /** Whether there's nothing missing from it, and nothing loose. */
    public static boolean isFinished(Fitted engine) {
        return problems(engine).isEmpty();
    }

    /** Whether it's open at the top, for its oil to get out. */
    static boolean leaksOil(Fitted engine) {
        return engine.part().isBlock() && !isRotary(engine.part()) && !engine.inside().has(PartSlot.COVERS);
    }

    // ---- in one piece, and in many ----

    /** {@code engine}, if it's in one piece, as its block with everything it came with in it. */
    public static Fitted opened(Fitted engine) {
        if (engine.part().isBlock()) {
            return engine;
        }
        CustomPart block = CustomParts.byId("block_" + family(engine.part()));
        if (block == null) {
            return engine;
        }
        Fitted opened = stock(block, engine.grade()).withBolts(engine.bolts()).withRust(engine.rust());
        Build inside = opened.inside();
        for (PartSlot slot : opened.inside().slots()) {
            inside = inside.with(slot, inside.get(slot).withRust(engine.rust()));
        }
        return opened.withInside(inside);
    }

    /** Whether there's anything to get at in it: an electric motor's sealed. */
    public static boolean opens(CustomPart engine) {
        return engine.isBlock() || CustomParts.byId("block_" + family(engine)) != null;
    }

    /** {@code block} with what a stock engine of its sort has in it, all made to {@code grade}. */
    public static Fitted stock(CustomPart block, Grade grade) {
        return with(block, grade);
    }

    /** {@code block} with these parts in it, and stock ones for the rest, all made to {@code grade} and tight. */
    public static Fitted with(CustomPart block, Grade grade, CustomPart... parts) {
        Build inside = Build.EMPTY;
        for (PartSlot slot : slots(block)) {
            String stock = slot == PartSlot.PISTONS && isDiesel(block) ? "pistons_diesel" : (isRotary(block) ? STOCK_ROTARY : STOCK).get(slot);
            CustomPart part = CustomParts.get(stock);
            for (CustomPart other : parts) {
                if (other.kind() == slot.kind) {
                    part = other;
                }
            }
            inside = inside.with(slot, new Fitted(part, grade, slot.kind.bolts, part.factoryColor()));
        }
        return new Fitted(block, grade, PartKind.ENGINE.bolts, block.factoryColor(), Rust.CLEAN, inside, 0);
    }

    /** What an engine with these parts in it is called: an engine once it's finished, and its block until then. */
    public static Component name(Fitted engine) {
        if (!engine.part().isBlock() || engine.inside().isEmpty()) {
            return engine.part().displayName();
        }
        return isFinished(engine) ? Component.translatable("item.reikocars." + engine.part().id() + ".built")
                : Component.translatable("custom.reikocars.unfinished", engine.part().displayName());
    }
}
