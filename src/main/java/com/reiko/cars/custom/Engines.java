package com.reiko.cars.custom;

import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockLayout;
import com.reiko.cars.gears.Cases;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Building an engine up from its bare block: what goes in it, in what order, and what's still missing. A rotary has fewer parts,
 * of its own sorts; a diesel takes diesel pistons; and an electric motor's built the same way, out of windings, a rotor, an
 * inverter and what cools it.
 *
 * <p>A motorcycle's has a case with barrels bolted to it, where a car's has holes in a block; and a two-stroke has neither a camshaft nor valves, but reeds, and no
 * sump. A block somebody's cast themselves ({@link BlockDesign}) takes what any of its sort does, made to its size: a motorcycle's comes with its barrels cast on.
 *
 * <p>An engine that comes in one piece is a finished one of the same sort, in stock parts. It can be used as it is; put it on an
 * Engine Stand, and it's {@link #opened} up into its block and what's in it.
 *
 * <p>A gearbox, a driveline, an axle or a turbo goes together by the same rules, in a case of its own instead of a block: what's different about those is in
 * {@link Cases}.
 */
public final class Engines {
    /** What goes in a block, in the order it's put together. */
    public static final List<PartSlot> ORDER = List.of(PartSlot.CRANKSHAFT, PartSlot.RODS, PartSlot.PISTONS, PartSlot.GASKETS, PartSlot.HEADS,
            PartSlot.CAMSHAFT, PartSlot.VALVETRAIN, PartSlot.TIMING, PartSlot.COVERS, PartSlot.OIL_PAN, PartSlot.FLYWHEEL);
    private static final List<PartSlot> ROTARY = List.of(PartSlot.CRANKSHAFT, PartSlot.PISTONS, PartSlot.GASKETS, PartSlot.CAMSHAFT, PartSlot.OIL_PAN,
            PartSlot.FLYWHEEL);
    /** The same in a motorcycle's case; and in a two-stroke's, whose reeds go where the others have a camshaft. */
    private static final List<PartSlot> BIKE = List.of(PartSlot.CRANKSHAFT, PartSlot.RODS, PartSlot.PISTONS, PartSlot.BARRELS, PartSlot.GASKETS, PartSlot.HEADS,
            PartSlot.CAMSHAFT, PartSlot.VALVETRAIN, PartSlot.TIMING, PartSlot.COVERS, PartSlot.OIL_PAN, PartSlot.FLYWHEEL);
    private static final List<PartSlot> TWO_STROKE = List.of(PartSlot.CRANKSHAFT, PartSlot.RODS, PartSlot.PISTONS, PartSlot.BARRELS, PartSlot.GASKETS, PartSlot.HEADS,
            PartSlot.CAMSHAFT, PartSlot.FLYWHEEL);
    /** What goes in an electric motor's housing. */
    private static final List<PartSlot> MOTOR = List.of(PartSlot.STATOR, PartSlot.ROTOR, PartSlot.INVERTER, PartSlot.MOTOR_COOLING);

    private static final Map<PartSlot, String> STOCK_MOTOR = Map.of(PartSlot.STATOR, "windings_round", PartSlot.ROTOR, "rotor_magnet",
            PartSlot.INVERTER, "inverter_silicon", PartSlot.MOTOR_COOLING, "jacket_water");
    private static final Map<PartSlot, String> STOCK = Map.ofEntries(Map.entry(PartSlot.CRANKSHAFT, "crank_cast"), Map.entry(PartSlot.RODS, "rods_stock"),
            Map.entry(PartSlot.PISTONS, "pistons_cast"), Map.entry(PartSlot.GASKETS, "gasket_composite"), Map.entry(PartSlot.HEADS, "heads_iron"),
            Map.entry(PartSlot.CAMSHAFT, "cam_stock"), Map.entry(PartSlot.VALVETRAIN, "valves_stock"), Map.entry(PartSlot.TIMING, "timing_belt"),
            Map.entry(PartSlot.COVERS, "covers_stamped"), Map.entry(PartSlot.OIL_PAN, "oil_pan_stock"), Map.entry(PartSlot.FLYWHEEL, "flywheel_stock"),
            Map.entry(PartSlot.BARRELS, "barrels_iron"));
    private static final Map<PartSlot, String> STOCK_ROTARY = Map.of(PartSlot.CRANKSHAFT, "crank_eccentric", PartSlot.PISTONS, "rotors_cast",
            PartSlot.GASKETS, "seals_iron", PartSlot.CAMSHAFT, "ports_side", PartSlot.OIL_PAN, "oil_pan_stock", PartSlot.FLYWHEEL, "flywheel_stock");

    private Engines() {
    }

    /** What sort of engine it is, block or whole: "v8", "diesel_i4". */
    public static String family(CustomPart engine) {
        return engine.design() instanceof BlockDesign cast ? cast.family() : engine.id().substring(engine.id().indexOf('_') + 1);
    }

    public static boolean isRotary(CustomPart engine) {
        return family(engine).equals("rotary");
    }

    public static boolean isDiesel(CustomPart engine) {
        return engine.stat("fuel") == 1.0F;
    }

    /** Whether it's a two-stroke: it has reeds, and no valves. */
    public static boolean isTwoStroke(CustomPart engine) {
        return engine.stat("strokes") == 2.0F;
    }

    /** Whether its barrels come off: a motorcycle's, unless somebody's cast it all in one. */
    public static boolean hasBarrels(CustomPart block) {
        return block.isBike() && block.isBlock() && !isMotor(block) && block.design() == null;
    }

    /** Whether it's an electric motor, or the housing of one. */
    public static boolean isMotor(CustomPart engine) {
        return engine.stat("fuel") == 2.0F;
    }

    /** The places there are in {@code block}. */
    public static List<PartSlot> slots(CustomPart block) {
        return block.isCase() ? Cases.slots(block) : isMotor(block) ? MOTOR : isRotary(block) ? ROTARY : isTwoStroke(block) ? TWO_STROKE : hasBarrels(block) ? BIKE : ORDER;
    }

    /** What {@code slot} is called in {@code block}. */
    public static Component slotName(CustomPart block, PartSlot slot) {
        return slot == PartSlot.CAMSHAFT && isTwoStroke(block) ? Component.translatable("part_slot.reikocars.reeds") : slot.displayName();
    }

    /** Whether {@code part} only goes in a motorcycle's engine, or is the case of one; and whether it goes in one at all. */
    public static boolean isForBikes(CustomPart part) {
        return part.kind() == PartKind.BARRELS || part.stat("reeds") > 0.0F || part.isBlock() && part.isBike();
    }

    public static boolean goesInBikes(CustomPart part) {
        return isForBikes(part) || part.kind().group == PartKind.Group.ENGINE && (part.stat("rotary") <= 0.0F || isShared(part)) && part.stat("diesel") <= 0.0F;
    }

    /** What sort of place that is, among all the engines': an electric motor's part never goes in anything that burns something, or the other way about. */
    private static boolean isMotorPart(PartSlot slot) {
        return MOTOR.contains(slot);
    }

    /** Which of its models {@code part} has in {@code block}: what only goes in one sort of engine only has the one. */
    static String model(CustomPart block, CustomPart part) {
        if (block.isCase()) {
            return switch (part.kind()) {
                case GEAR_BEARINGS, GEAR_SHAFTS, SYNCHROS, GEAR_COVER -> "x" + (int) block.stat("speeds"); // as long as the case
                default -> "one";
            };
        }
        if (block.design() instanceof BlockDesign cast) {
            return cast.model(part);
        }
        return part.stat("rotary") > 0.0F && part.kind() != PartKind.GASKETS ? "one" : family(block);
    }

    /** Which of its models what's bolted to {@code engine} on a motorcycle has: it's made to go on one sort of engine, whether that's in one piece or not. */
    static String mounts(CustomPart engine, String more) {
        String model = "engine_" + family(engine) + more;
        return engine.design() instanceof BlockDesign cast ? cast.stretch().of(model) : model;
    }

    /** What headers for it have to reach: its sort, and how that's stretched if somebody's cast it. */
    static String flank(CustomPart engine) {
        return engine.design() instanceof BlockDesign cast ? cast.stretch().of(family(engine)) : family(engine);
    }

    // ---- the order it goes together in ----

    /** What must be in {@code block} before {@code slot}'s part can be. */
    public static List<PartSlot> needs(CustomPart block, PartSlot slot) {
        if (block.isCase()) {
            return Cases.needs(block, slot);
        }
        if (isMotor(block)) {
            return slot == PartSlot.ROTOR || slot == PartSlot.INVERTER ? List.of(PartSlot.STATOR) : List.of();
        }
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
            case BARRELS -> List.of(PartSlot.PISTONS); // (they go down over those)
            case GASKETS -> List.of(hasBarrels(block) ? PartSlot.BARRELS : PartSlot.PISTONS);
            case HEADS -> List.of(PartSlot.GASKETS);
            case CAMSHAFT -> List.of(isTwoStroke(block) ? PartSlot.BARRELS : PartSlot.HEADS); // (reeds go over the way in, in the side of one)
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
        PartSlot way = slot.kind.goesInCase() ? Cases.over(slot) : switch (slot) {
            case RODS -> PartSlot.OIL_PAN;
            case CAMSHAFT, VALVETRAIN, HEADS -> PartSlot.COVERS;
            default -> null;
        };
        return way != null && inside.has(way) ? way : null;
    }

    /** Why {@code slot} can't be got at in {@code engine}, or null if it can: see {@link Assembly#reachable}. */
    @Nullable
    public static Component reachable(Fitted engine, PartSlot slot) {
        PartSlot way = inTheWay(engine.inside(), slot);
        return way == null ? null : Component.translatable("custom.reikocars.in_the_way", way.displayName());
    }

    /** Why {@code part} can't go in {@code slot} of {@code engine} as it stands, or null if it can. */
    @Nullable
    public static Component refusal(Fitted engine, PartSlot slot, CustomPart part) {
        CustomPart block = engine.part();
        if (!slot.isInside() || slot.kind != part.kind() || slot.kind.goesInCase() != block.isCase()) {
            return block.isCase() ? Component.translatable("custom.reikocars.not_in_case", part.displayName(), block.displayName())
                    : Component.translatable("custom.reikocars.not_in_engine", part.displayName());
        }
        if (block.isCase()) {
            Component no = Cases.unfit(block, slot, part);
            return no != null ? no : refusal(engine, slot);
        }
        if (isMotor(block) != isMotorPart(slot)) {
            return Component.translatable(isMotor(block) ? "custom.reikocars.not_in_motor" : "custom.reikocars.only_motor", part.displayName());
        }
        if (slot == PartSlot.BARRELS && !slots(block).contains(slot)) {
            return Component.translatable(block.isBike() ? "custom.reikocars.barrels_cast_in" : "custom.reikocars.only_bike", part.displayName());
        }
        if (part.stat("reeds") > 0.0F != isTwoStroke(block) && slot == PartSlot.CAMSHAFT || isTwoStroke(block) && (!slots(block).contains(slot) || part.is("heads_four_valve"))) {
            return Component.translatable(isTwoStroke(block) ? "custom.reikocars.not_two_stroke" : "custom.reikocars.only_two_stroke", part.displayName());
        }
        if (!slots(block).contains(slot) || part.stat("rotary") > 0.0F != isRotary(block) && !isShared(part)) {
            return Component.translatable(isRotary(block) ? "custom.reikocars.not_rotary" : "custom.reikocars.only_rotary", part.displayName());
        }
        if (slot == PartSlot.PISTONS && !isRotary(block) && part.stat("diesel") > 0.0F != isDiesel(block)) {
            return Component.translatable(isDiesel(block) ? "custom.reikocars.not_diesel" : "custom.reikocars.only_diesel", part.displayName());
        }
        return refusal(engine, slot);
    }

    /** Why nothing can go in {@code slot} as it stands, though something might some time. */
    @Nullable
    private static Component refusal(Fitted engine, PartSlot slot) {
        CustomPart block = engine.part();
        Build inside = engine.inside();
        if (inside.has(slot)) {
            return Component.translatable("custom.reikocars.taken", slotName(block, slot), inside.part(slot).displayName());
        }
        for (PartSlot need : needs(block, slot)) {
            if (!inside.has(need)) {
                return Component.translatable("custom.reikocars.needs_first", slotName(block, need));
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
                return Component.translatable("custom.reikocars.take_off_first", slotName(engine.part(), other));
            }
        }
        PartSlot way = inTheWay(engine.inside(), slot);
        return way == null ? null : Component.translatable("custom.reikocars.in_the_way", way.displayName());
    }

    // ---- whether it's finished ----

    /** What's missing from {@code engine}, or loose in it: nothing, for one in one piece. It'll run without its valve covers, for a while. */
    public static List<BuildStats.Problem> problems(Fitted engine) {
        if (engine.part().isCase()) {
            return Cases.problems(engine);
        }
        if (!engine.part().isBlock()) {
            return List.of();
        }
        List<BuildStats.Problem> out = new ArrayList<>();
        for (PartSlot slot : slots(engine.part())) {
            Fitted fitted = engine.inside().get(slot);
            if (fitted == null && slot != PartSlot.COVERS) {
                out.add(new BuildStats.Problem(slotName(engine.part(), slot), slot, BuildStats.Reason.MISSING));
            } else if (fitted != null && !fitted.isTight()) {
                out.add(new BuildStats.Problem(slotName(engine.part(), slot), slot, BuildStats.Reason.LOOSE));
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
        return engine.part().isBlock() && slots(engine.part()).contains(PartSlot.COVERS) && !engine.inside().has(PartSlot.COVERS);
    }

    // ---- in one piece, and in many ----

    /** {@code engine}, if it's in one piece, as its block with everything it came with in it. */
    public static Fitted opened(Fitted engine) {
        if (engine.part().takesParts()) {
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

    /** What engines of {@code family} are called. */
    public static Component familyName(String family) {
        CustomPart one = CustomParts.byId("engine_" + family);
        CustomPart block = one == null ? CustomParts.byId("block_" + family) : one;
        return block != null ? block.displayName() : BlockLayout.of(family) == null ? Component.literal(family) : BlockLayout.familyName(family);
    }

    /** Whether there's anything to get at in it: a go-kart's is sealed. */
    public static boolean opens(CustomPart engine) {
        return engine.takesParts() || engine.kind() == PartKind.ENGINE && CustomParts.byId("block_" + family(engine)) != null;
    }

    /** {@code block} with what a stock engine of its sort has in it, all made to {@code grade}. */
    public static Fitted stock(CustomPart block, Grade grade) {
        return with(block, grade);
    }

    /** {@code block} with these parts in it, and stock ones for the rest, all made to {@code grade} and tight. */
    public static Fitted with(CustomPart block, Grade grade, CustomPart... parts) {
        if (block.isCase()) {
            return Cases.with(block, grade, parts);
        }
        Build inside = Build.EMPTY;
        for (PartSlot slot : slots(block)) {
            String stock = slot == PartSlot.PISTONS && isDiesel(block) ? "pistons_diesel" : slot == PartSlot.CAMSHAFT && isTwoStroke(block) ? "reeds_steel" : (isMotor(block) ? STOCK_MOTOR : isRotary(block) ? STOCK_ROTARY : STOCK).get(slot);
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

    /** What's in {@code slot} of {@code engine}, or the block itself if there's nothing. */
    private static CustomPart part(Fitted engine, PartSlot slot) {
        CustomPart part = engine.inside().part(slot);
        return part == null ? engine.part() : part;
    }

    /** What an engine with these parts in it is called: an engine once it's finished, and its block until then. */
    public static Component name(Fitted engine) {
        if (!engine.part().takesParts() || engine.inside().isEmpty()) {
            return engine.part().displayName();
        }
        return isFinished(engine) ? engine.part().design() instanceof BlockDesign cast ? cast.builtName() : Component.translatable("item.reikocars." + engine.part().id() + ".built")
                : Component.translatable("custom.reikocars.unfinished", engine.part().displayName());
    }

    /**
     * Something in {@code car}'s engine lets go, for {@code risk}'s reasons if there are any to know of: in one that's been built by hand, that part is scrap; one in one
     * piece is finished, and so is one whose block has cracked. A computer that was running it has it written down.
     */
    public static void blow(CarEntity car, Workpiece on, EnginePower power, @Nullable EnginePower.Risk risk) {
        Fitted engine = on.build().get(PartSlot.ENGINE);
        if (engine == null) {
            return;
        }
        Vec3 at = on.partPosition(PartSlot.ENGINE);
        PartSlot first = risk != null && risk.part() != null ? risk.part() : power.weakest;
        boolean cracked = first == PartSlot.ENGINE;
        PartSlot weakest = cracked ? null : first;
        CarCondition worn = car.condition();
        Component what;
        if (engine.part().isBlock() && weakest != null) {
            what = Component.translatable("custom.reikocars.blew_part", part(engine, weakest).displayName());
            on.setBuild(on.build().with(PartSlot.ENGINE, engine.withInside(engine.inside().without(weakest))));
            car.setCondition(worn.with(CarCondition.Part.ENGINE, worn.engine() * 0.6F).with(CarCondition.Part.OIL, worn.oil() * 0.4F));
        } else {
            what = Component.translatable(cracked ? "custom.reikocars.blew_block" : "custom.reikocars.blew");
            car.setCondition(worn.with(CarCondition.Part.ENGINE, 0.0F).with(CarCondition.Part.OIL, worn.oil() * 0.4F));
        }
        Fitted computer = on.build().get(PartSlot.ENGINE_COMPUTER);
        if (computer != null && risk != null) {
            double rpm = risk.rpm();
            double load = power.loadAt(rpm);
            on.setBuild(on.build().with(PartSlot.ENGINE_COMPUTER, computer.withTune(computer.tune().withFailure(new com.reiko.cars.tune.EngineTune.Failure(
                    risk.cause().name().toLowerCase(java.util.Locale.ROOT), engine.part().isBlock() && weakest != null ? part(engine, weakest).id() : "", (int) Math.round(rpm),
                    (float) power.psiAt(rpm), power.managed == null ? 0.0F : (float) power.managed.mixture(load, power.richAt(rpm)),
                    power.managed == null ? 0 : (int) Math.round(power.managed.degrees(power.mapAt(rpm), load, power.earlyAt(rpm))), (float) power.knockAt(rpm))))));
            what = Component.translatable("custom.reikocars.blew_for", what, Component.translatable("custom.reikocars.blew." + risk.cause().name().toLowerCase(java.util.Locale.ROOT)));
        }
        car.log().write(com.reiko.cars.logbook.Logbook.Kind.BLOWN, engine.part().displayName(), com.reiko.cars.logbook.CarLog.name(car.getControllingPassenger() instanceof ServerPlayer driver ? driver : null), -1.0);
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 0.7F, 1.6F);
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.8F, 0.6F);
        if (car.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.3, at.z, 40, 0.35, 0.3, 0.35, 0.03);
            server.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 14, 0.25, 0.2, 0.25, 0.04);
            for (ServerPlayer player : server.players()) {
                if (player.distanceToSqr(car) < 16.0 * 16.0 && (player.getVehicle() == car || car.canManage(player))) {
                    player.displayClientMessage(what, true);
                }
            }
        }
        if (car.getControllingPassenger() instanceof ServerPlayer driver) {
            com.reiko.cars.advancement.CarAdvancements.award(driver, "blown_engine");
            if (cracked && engine.part().design() != null) {
                com.reiko.cars.advancement.CarAdvancements.award(driver, "cracked_block");
            }
        }
    }
}
