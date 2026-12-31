package com.reiko.cars.fuel;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Fuel systems that are built up by hand: carburetors, fuel injection and fuel pumps, each put together from parts in a body on an Engine Stand the way a gearbox
 * is ({@link com.reiko.cars.gears.Cases}); and the lines and the tank that go with them. This is what goes in what, and how much each lets by. What an engine makes
 * of it all is {@link FuelCurve}'s to say.
 *
 * <p>What comes in one piece does just what it always has: only an intake that somebody's built up is ever too small, too big, too lean or too rich.
 */
public final class FuelSystems {
    /** The places there are in a carburetor, a fuel injection and a pump, in the order they're put together. */
    private static final List<PartSlot> CARBURETOR = List.of(PartSlot.THROATS, PartSlot.JETS, PartSlot.FLOAT_BOWL, PartSlot.SQUIRTER, PartSlot.AIR_HORNS);
    private static final List<PartSlot> INJECTION = List.of(PartSlot.THROTTLE, PartSlot.INJECTORS, PartSlot.FUEL_RAIL, PartSlot.REGULATOR, PartSlot.AIR_HORNS);
    /** (One that sprays in at the top has nowhere for a rail.) */
    private static final List<PartSlot> THROTTLE_BODY = List.of(PartSlot.THROTTLE, PartSlot.INJECTORS, PartSlot.REGULATOR, PartSlot.AIR_HORNS);
    private static final List<PartSlot> PUMP = List.of(PartSlot.PUMP_MOTOR, PartSlot.PUMP_ROTOR, PartSlot.STRAINER);
    /** What a plain one has in it. */
    private static final Map<PartSlot, String> STOCK = Map.ofEntries(Map.entry(PartSlot.THROATS, "throats_cast"), Map.entry(PartSlot.JETS, "jets_brass"),
            Map.entry(PartSlot.FLOAT_BOWL, "floatbowl_brass"), Map.entry(PartSlot.SQUIRTER, "squirter_diaphragm"), Map.entry(PartSlot.AIR_HORNS, "airhorn_cleaner"),
            Map.entry(PartSlot.THROTTLE, "throttle_cable"), Map.entry(PartSlot.INJECTORS, "injector_pintle"), Map.entry(PartSlot.FUEL_RAIL, "fuelrail_pressed"),
            Map.entry(PartSlot.REGULATOR, "regulator_fixed"), Map.entry(PartSlot.PUMP_MOTOR, "pumpmotor_brushed"), Map.entry(PartSlot.PUMP_ROTOR, "pumprotor_vane"),
            Map.entry(PartSlot.STRAINER, "strainer_sock"));

    /** Horsepower's worth of air that goes through a throat, and past a throttle's plate, for every square millimeter of a square round it. */
    private static final double THROAT = 0.065;
    private static final double PLATE = 0.085;
    /** How much of that a throat, or a throttle, is worth that only one cylinder breathes through: it stands idle most of the time. */
    private static final double ALONE = 0.45;
    /** Horsepower's worth of fuel that goes through a line, for every square inch. */
    private static final double LINE = 3500.0;
    /** And through what a car comes with, before anybody's put lines of their own on it: plenty for an ordinary one. */
    private static final double STOCK_LINES = 450.0;
    /** How much fuel a horsepower takes, in cubic centimeters a minute: gasoline, and what goes bang by itself. */
    private static final double GASOLINE = 5.6;
    private static final double DIESEL = 4.4;
    /** How much of the time an injector can be open before it's as good as always. */
    static final double DUTY = 0.9;
    /** The pressure an injector's size is given at; and all that carburetors take. */
    static final double BAR = 3.0;
    private static final double BOWL = 0.3;
    /** What a mechanical pump that comes in one piece gets up to. */
    private static final double LEVER = 0.6;
    /** Pounds to the square inch in a bar. */
    public static final double PSI = 14.5;

    private FuelSystems() {
    }

    // ---- what goes in what ----

    public static List<PartSlot> slots(CustomPart body) {
        return body.isPumpBody() ? PUMP : body.isCarburetor() ? CARBURETOR : hasRail(body) ? INJECTION : THROTTLE_BODY;
    }

    private static boolean hasRail(CustomPart body) {
        return !body.is("injection_throttle_body");
    }

    public static String stock(CustomPart body, PartSlot slot) {
        return slot == PartSlot.INJECTORS && body.stat("squeezes") > 0.0F ? "injector_pressure" : slot == PartSlot.PUMP_MOTOR && body.stat("electric") <= 0.0F ? "pumpmotor_lever" : STOCK.get(slot);
    }

    /** What must be in {@code body} before {@code slot}'s part can be. */
    public static List<PartSlot> needs(CustomPart body, PartSlot slot) {
        return switch (slot) {
            case JETS -> List.of(PartSlot.THROATS);
            case FLOAT_BOWL -> List.of(PartSlot.JETS); // (they're screwed in behind it)
            case SQUIRTER -> List.of(PartSlot.FLOAT_BOWL);
            case AIR_HORNS -> List.of(body.isCarburetor() ? PartSlot.THROATS : PartSlot.THROTTLE);
            case FUEL_RAIL -> List.of(PartSlot.INJECTORS);
            case REGULATOR -> List.of(hasRail(body) ? PartSlot.FUEL_RAIL : PartSlot.INJECTORS);
            case PUMP_ROTOR -> List.of(PartSlot.PUMP_MOTOR);
            case STRAINER -> List.of(PartSlot.PUMP_ROTOR);
            default -> List.of();
        };
    }

    /** Which sort of thing {@code part}, that goes in one of these, is for: "carburetor", "injection", "pump", or "either" of the first two. */
    public static String goesIn(CustomPart part) {
        PartSlot slot = PartSlot.of(part.kind()).getFirst();
        return PUMP.contains(slot) ? "pump" : !CARBURETOR.contains(slot) ? "injection" : INJECTION.contains(slot) ? "either" : "carburetor";
    }

    /** Whether {@code slot}'s in one of these, and which thing on a car that is: the intake, the pump, or null. (What air goes in through is on either sort of intake.) */
    @Nullable
    public static PartSlot home(PartSlot slot) {
        return switch (slot) {
            case THROATS, JETS, FLOAT_BOWL, SQUIRTER, AIR_HORNS, THROTTLE, INJECTORS, FUEL_RAIL, REGULATOR -> PartSlot.INTAKE;
            case PUMP_ROTOR, PUMP_MOTOR, STRAINER -> PartSlot.FUEL_PUMP;
            default -> null;
        };
    }

    /** Why {@code part}, of a sort that goes in {@code body}, would never work there; or null if it would. */
    @Nullable
    public static Component unfit(CustomPart body, CustomPart part) {
        if (part.kind() == PartKind.INJECTORS && body.stat("squeezes") > 0.0F && part.stat("squeezes") <= 0.0F) {
            return Component.translatable("custom.reikocars.wants_high_pressure", part.displayName(), body.displayName());
        }
        if (part.kind() == PartKind.PUMP_MOTOR && part.stat("drive") > 1.0F != body.stat("electric") > 0.0F) {
            return Component.translatable(part.stat("drive") > 1.0F ? "custom.reikocars.pump_by_lever" : "custom.reikocars.pump_by_motor", body.displayName());
        }
        return null;
    }

    /** Why {@code fitted} is the wrong size for {@code body}, or null if it goes in. */
    @Nullable
    public static Component wrongSize(CustomPart body, Fitted fitted) {
        return FuelSizes.fits(body, fitted) ? null : Component.translatable("custom.reikocars.bore_size", (int) FuelSizes.big(body, fitted), body.displayName(), (int) body.stat("small"),
                (int) body.stat("large"));
    }

    /** Why {@code intake} doesn't go on {@code engine}, or null: diesels have nothing to do with the likes of carburetors. */
    @Nullable
    public static Component refusal(CustomPart engine, CustomPart intake) {
        boolean diesel = Engines.isDiesel(engine);
        return !intake.isFuelCase() || diesel == intake.stat("diesel") > 0.0F ? null : Component.translatable(diesel ? "custom.reikocars.not_on_diesels" : "custom.reikocars.diesels_only", intake.displayName());
    }

    /** Whether {@code fitted} is one that's been built up by hand, and has all it needs. */
    public static boolean isWhole(@Nullable Fitted fitted) {
        return fitted != null && fitted.part().isFuelCase() && Engines.isFinished(fitted);
    }

    /** Whether anything on {@code build} that feeds its engine was built by hand. */
    public static boolean isAny(Build build) {
        CustomPart intake = build.part(PartSlot.INTAKE);
        CustomPart pump = build.part(PartSlot.FUEL_PUMP);
        CustomPart tank = build.part(PartSlot.FUEL_TANK);
        return intake != null && intake.isFuelCase() || pump != null && pump.isFuelCase() || tank != null && tank.isOwnTank() || build.has(PartSlot.FUEL_LINES);
    }

    /** Whether it's carburetors somebody's built that feed {@code build}'s engine: no computer has any say in how much fuel those let by. */
    public static boolean isCarbureted(Build build) {
        CustomPart intake = build.part(PartSlot.INTAKE);
        return intake != null && intake.isCarburetor();
    }

    // ---- made to size ----

    /** {@code body} with what's in {@code slot} made as near as it comes to {@code big}. */
    public static Fitted sized(Fitted body, PartSlot slot, double big) {
        Fitted in = body.inside().get(slot);
        return in == null ? body : body.withInside(body.inside().with(slot, FuelSizes.sized(in, big)));
    }

    /** A carburetor with throats that wide, and the best jets there are for {@code engine} with those, and that much boost. */
    public static Fitted jetted(Fitted body, double bore, CustomPart engine, double boost) {
        Fitted sized = sized(body, PartSlot.THROATS, bore);
        Fitted jets = sized.inside().get(PartSlot.JETS);
        return jets == null ? sized : sized.withInside(sized.inside().with(PartSlot.JETS, jets.withSetting(Jets.best(engine, bore(sized), boost).setting())));
    }

    /** The injectors in {@code body} matched that well. */
    public static Fitted matched(Fitted body, FuelSizes.Matched how) {
        Fitted in = body.inside().get(PartSlot.INJECTORS);
        return in == null ? body : body.withInside(body.inside().with(PartSlot.INJECTORS, in.withSetting(FuelSizes.setting(Math.max(FuelSizes.step(in), FuelSizes.INJECTOR.nearest(FuelSizes.big(null, in))), how))));
    }

    /** How wide the throats or the throttles in {@code body} are, in millimeters. */
    public static double bore(Fitted body) {
        return FuelSizes.big(body.part(), body.inside().get(body.part().isCarburetor() ? PartSlot.THROATS : PartSlot.THROTTLE));
    }

    /** What's in its jets. */
    public static Jets jets(Fitted body) {
        Fitted jets = body.inside().get(PartSlot.JETS);
        return jets == null ? Jets.factory(bore(body)) : Jets.of(jets.setting(), bore(body));
    }

    /** How many buckets {@code tank} holds, whether it's one off the bench or one that was made to size. */
    public static double holds(Fitted tank) {
        return tank.part().isOwnTank() ? TankShape.of(tank).buckets(tank.part()) : tank.part().stat("tank");
    }

    // ---- how much gets by ----

    /** How many throats or throttles {@code body} has on an engine with that many cylinders. */
    public static int holes(CustomPart body, int cylinders) {
        int own = (int) body.stat(body.isCarburetor() ? "barrels" : "plates");
        return own > 0 ? own : Math.max(1, cylinders);
    }

    /** The horsepower's worth of air that goes through {@code body} with {@code part} in it that wide, on an engine with that many cylinders, before it's all it can do. */
    public static double air(CustomPart body, CustomPart part, double mm, int cylinders) {
        boolean each = body.stat(body.isCarburetor() ? "barrels" : "plates") <= 0.0F;
        return holes(body, cylinders) * (each ? ALONE : 1.0) * (body.isCarburetor() ? THROAT : PLATE) * mm * mm * part.stat("flows", 1.0F);
    }

    /** How many injectors there are in {@code body}: one for each cylinder, but for the sort that sits on top. */
    public static int injectors(CustomPart body, int cylinders) {
        return hasRail(body) ? Math.max(1, cylinders) : (int) body.stat("plates");
    }

    /** The horsepower that {@code count} injectors like that feed, at {@code bar}. */
    public static double feeds(double cc, int count, double bar, boolean diesel) {
        return count * cc * Math.sqrt(Math.max(0.05, bar) / BAR) * DUTY / (diesel ? DIESEL : GASOLINE);
    }

    /** The horsepower {@code pump} feeds pushing against {@code bar}: none, past what it can push. */
    public static double pumps(CustomPart body, CustomPart rotor, double mm, double turns, double strains, double bar) {
        return bar > body.stat("bar") + 0.01 ? 0.0
                : Math.max(1.0F, body.stat("count")) * body.stat("swept") * mm * mm * rotor.stat("flows") * turns * strains * Math.max(0.1, 1.0 - rotor.stat("loses") * bar);
    }

    /** The same for the pump on {@code build}, whichever sort it is: as good as there's no end to it if there isn't one. */
    public static double pumps(Build build, double bar) {
        Fitted pump = build.get(PartSlot.FUEL_PUMP);
        if (pump == null) {
            return Double.MAX_VALUE;
        }
        if (!pump.part().isPumpBody()) {
            return pump.part().stat("rating") <= 0.0F ? Double.MAX_VALUE : pump.good("rating");
        }
        Fitted rotor = pump.inside().get(PartSlot.PUMP_ROTOR);
        CustomPart motor = pump.inside().part(PartSlot.PUMP_MOTOR);
        CustomPart strainer = pump.inside().part(PartSlot.STRAINER);
        return rotor == null || motor == null ? 0.0 : pumps(pump.part(), rotor.part(), FuelSizes.big(pump.part(), rotor), motor.stat("turns"), strainer == null ? 1.0 : strainer.stat("flows"), bar)
                * Math.pow(Math.max(0.3, pump.quality() * rotor.quality()), 0.35);
    }

    /** The most pressure there is to be had from it, in bar. */
    public static double pushes(Build build) {
        CustomPart pump = build.part(PartSlot.FUEL_PUMP);
        return pump == null ? BAR : pump.isPumpBody() ? pump.stat("bar") : pump.is("pump_mechanical") ? LEVER : 6.0;
    }

    /** The horsepower's worth of fuel that gets down a line {@code inches} wide. */
    public static double carries(double inches) {
        return LINE * inches * inches;
    }

    /** The same for what's on {@code build}: with nobody's lines on it, it has what it came with, which is all an ordinary car needs. */
    public static double lines(Build build) {
        Fitted lines = build.get(PartSlot.FUEL_LINES);
        return lines == null ? STOCK_LINES : lines.isTight() ? carries(FuelSizes.big(null, lines)) : carries(FuelSizes.big(null, lines)) * 0.4;
    }

    /** What {@code intake} is fed at by itself, in bar: hardly anything, for a carburetor. */
    public static double pressure(Fitted intake) {
        return intake.part().isInjection() ? FuelSizes.big(null, intake.inside().get(PartSlot.REGULATOR)) : BOWL;
    }

    /** What there is in the lines of {@code build}, in bar, with {@code psi} of boost up; none without a carburetor or fuel injection that's been built by hand. */
    public static double inLines(Build build, double psi) {
        Fitted intake = build.get(PartSlot.INTAKE);
        if (intake == null || !intake.part().isInjection()) {
            return BOWL;
        }
        CustomPart regulator = intake.inside().part(PartSlot.REGULATOR);
        return Math.min(pushes(build), pressure(intake) + (regulator != null && regulator.stat("follows") > 0.0F ? psi / PSI : 0.0));
    }

    /** What stops {@code build}'s engine being fed, short of what's in its intake: the horsepower the pump and the lines let by, for one that comes in one piece. */
    public static double passes(Build build) {
        Fitted pump = build.get(PartSlot.FUEL_PUMP);
        boolean built = pump != null && pump.part().isPumpBody();
        return Math.min(built ? pumps(build, Math.min(BAR, pushes(build))) : Double.MAX_VALUE, build.has(PartSlot.FUEL_LINES) ? lines(build) : Double.MAX_VALUE);
    }

    /** What {@code build}'s intake and pump take from its battery, in amounts of the rest. */
    public static double draws(Build build) {
        double out = 0.0;
        for (PartSlot slot : new PartSlot[] {PartSlot.INTAKE, PartSlot.FUEL_PUMP}) {
            Fitted fitted = build.get(slot);
            if (fitted != null && fitted.part().isFuelCase()) {
                out += fitted.stat("current");
            }
        }
        return out;
    }

    /** Whatever of {@code body} has to do with the way it sounds: its own roar, and what the horns on it add or its filter takes away. */
    public static double roars(Fitted body) {
        CustomPart horns = body.inside().part(PartSlot.AIR_HORNS);
        return Math.max(0.0, body.part().stat("roar") + (horns == null ? 0.0 : horns.stat("roar") - horns.stat("hush")));
    }

    /** How high {@code intake} stands on its engine, in pixels: its horns count, whatever they're on. */
    public static float height(Fitted intake) {
        CustomPart horns = intake.part().isFuelCase() ? intake.inside().part(PartSlot.AIR_HORNS) : null;
        return intake.part().stat("high") + (horns == null || !isUpright(intake.part()) ? 0.0F : horns.stat("tall"));
    }

    /** Whether the air goes in at the top of {@code body}, rather than at the front. */
    public static boolean isUpright(CustomPart body) {
        return body.isCarburetor() || body.is("injection_throttle_body") || body.is("injection_throttles");
    }

    /** What's on a bench's list of things made to size, for it to say what's what. */
    public static List<PartSlot> measured(CustomPart body) {
        List<PartSlot> out = new ArrayList<>(slots(body));
        out.removeIf(slot -> slot.kind != PartKind.THROATS && slot.kind != PartKind.THROTTLE && slot.kind != PartKind.PUMP_ROTOR && slot.kind != PartKind.INJECTORS && slot.kind != PartKind.REGULATOR);
        return out;
    }
}
