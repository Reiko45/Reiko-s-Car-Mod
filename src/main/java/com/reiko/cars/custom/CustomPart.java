package com.reiko.cars.custom;

import com.reiko.cars.interior.Upholstery;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * One part of a custom car: which kind it is, what it weighs in kilograms, what it's worth new in dollars (to each grade), and its
 * numbers, each by name; and what it comes covered in, if any of it is. A rim, a tire or a light somebody's made themselves has a {@code design}
 * too, and its numbers are what that comes to: see {@link #with}. What the names mean is in {@code tools/custom/partslist.py}, which the game's list of parts is made from.
 */
public record CustomPart(int index, String id, PartKind kind, float mass, List<Float> values, Map<String, Float> stats,
        @Nullable Upholstery cover, @Nullable PartDesign design) {
    /** Every design there's been lately, made up: they're asked for over and over. */
    private static final Map<PartDesign, CustomPart> MADE = new java.util.concurrent.ConcurrentHashMap<>();

    public CustomPart(int index, String id, PartKind kind, float mass, List<Float> values, Map<String, Float> stats, @Nullable Upholstery cover) {
        this(index, id, kind, mass, values, stats, cover, null);
    }

    /** Whether it's one that's made to somebody's design: a rim they've cast, a tire they've pressed, or lights they've built. */
    public boolean isHandmade() {
        return PartDesign.plain(id) != null;
    }

    /** The same part made to {@code design}; or as it is, if there's none, or it's for something else. */
    public CustomPart with(@Nullable PartDesign design) {
        if (design == null || !is(design.part()) || design.equals(this.design)) {
            return this;
        }
        if (MADE.size() > 2000) {
            MADE.clear();
        }
        CustomPart plain = CustomParts.get(id);
        return design.equals(plain.design) ? plain : MADE.computeIfAbsent(design, key -> key.on(plain));
    }

    /** What its shape goes by: see {@link PartMesh#of}. */
    public String shape() {
        return design == null ? id : id + "#" + design.code();
    }

    /** What it's saved as. */
    String key() {
        return design == null || this == CustomParts.byId(id) ? id : shape();
    }

    /** What one made to {@code grade} is worth new, in dollars. */
    public float value(Grade grade) {
        return values.get(grade.ordinal());
    }

    /** Its number called {@code name}, or 0 if it hasn't one. */
    public float stat(String name) {
        return stat(name, 0.0F);
    }

    public float stat(String name, float otherwise) {
        return stats.getOrDefault(name, otherwise);
    }

    /** "V8 Engine". */
    public Component displayName() {
        return design != null ? design.displayName() : Component.translatable("item.reikocars." + id);
    }

    /** "The one with the rumble." */
    public Component about() {
        return Component.translatable("item.reikocars." + id + ".about");
    }

    /** What to ask for, to have another: any panel of its kind, whatever it's been shaped to, but the very rim or tire somebody designed. */
    public CustomPart listed() {
        return design == null ? plain() : this;
    }

    /** It as the list of parts has it: one that's been made to a shape has numbers of its own (see {@link com.reiko.cars.sheet.PanelShape}). */
    public CustomPart plain() {
        return CustomParts.ALL.get(index);
    }

    public boolean is(String other) {
        return id.equals(other);
    }

    /** Made for a motorcycle, or for something built of parts that size: it goes on nothing else, and nothing else goes on one. */
    public boolean isBike() {
        return stat("bike") > 0.0F;
    }

    /** Whether it goes on an off-road toy; most of a motorcycle's engine room does, on both. */
    public boolean isToy() {
        return stat("toy") > 0.0F;
    }

    /** Whether it goes on those and nothing else. */
    public boolean isToyOnly() {
        return stat("toy") == 1.0F;
    }

    /** Made for a tractor, a combine, or what they work a field with: it goes on nothing else. */
    public boolean isFarm() {
        return id.startsWith("farm_");
    }

    /** Whether it's a car's part that goes on a tractor just as well: what's under the hood, and a few things round the driver. */
    public boolean isForTractors() {
        return !isBike() && !isElectric() && !isCase() && stat("rig") <= 0.0F && switch (kind) {
            case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, TRANSMISSION, RADIATOR, BATTERY, PUMP, NITROUS, DIFFERENTIAL, STEERING_WHEEL, ORNAMENT -> true;
            case BRAKE -> design == null; // (what people make themselves is for the road)
            case SHIFTER -> !id.equals("shifter_column"); // (a tractor's column has nothing round it to hang one on)
            case PLOW -> !isFarm();
            default -> false;
        };
    }

    /** What holds the front wheels of something that size (a fork, or a pair of arms), rather than its back ones. */
    public boolean isFork() {
        return id.startsWith("fork_") || id.startsWith("arms_");
    }

    /** What a snowmobile's front end slides on: it steers, and doesn't roll. */
    public boolean isSki() {
        return id.startsWith("ski_") || id.startsWith("runner_");
    }

    /** A fairing that's bolted to the frame, and stays where it is when the bars turn. */
    boolean isFixed() {
        return stat("fixed") > 0.0F;
    }

    /** A drive with only one speed, for an electric motor. */
    public boolean isSingleSpeed() {
        return is("transmission_single") || is("gearbox_single");
    }

    /** What its kind is called: "Steering Wheels", or on a motorcycle, "Handlebars". */
    public Component kindName() {
        return isCase() ? Component.translatable("part_kind.reikocars." + (kind == PartKind.TRANSMISSION ? "gearbox_case" : kind == PartKind.DRIVETRAIN ? "driveline" : isBlowerCase() ? "blower_case" : kind == PartKind.BOOST ? "turbo_core"
                        : isCarburetor() ? "carburetor_body" : isInjection() ? "injection_body" : isPumpBody() ? "pump_body" : isOwnBottle() ? "nitrous_bottle" : isStage() ? "stage_body" : isRadiatorCore() ? "radiator_core" : isWaterPump() ? "water_pump" : "axle_housing"))
                : isOwnTank() ? Component.translatable("part_kind.reikocars.own_tank")
                : isBlock() ? Component.translatable("part_kind.reikocars.engine_block") : !isBike() && isPack() ? Component.translatable("part_kind.reikocars.battery_pack")
                : !isBike() && kind == PartKind.ENGINE && stat("fuel") == 2.0F ? Component.translatable("part_kind.reikocars.electric_motor") : isToyOnly() ? kind.toyName() : isBike() ? kind.bikeName() : isFarm() ? kind.farmName() : kind.displayName();
    }

    /** A battery pack, which goes where the fuel tank would. */
    public boolean isPack() {
        return id.startsWith("pack_");
    }

    /** A roof that leaves the car open over the seats: what's drawn only under a roof goes. */
    public boolean isOpenRoof() {
        return is("roof_open") || is("roof_targa") || isConvertible();
    }

    /** A roof that folds away, or goes over the back, at the touch of a button: up, the car's as good as closed. */
    public boolean isConvertible() {
        return stat("folds") > 0.0F || stat("flips") > 0.0F;
    }

    /** A semi's fuel tanks: one hung on each side of its frame, under the doors, with steps on them. */
    public boolean isSaddle() {
        return stat("saddle") > 0.0F;
    }

    /** A windshield that's too low to hold a closed roof up. */
    public boolean isLowWindshield() {
        return is("windshield_low") || is("windshield_aero") || is("windshield_duvall");
    }

    /** A bare engine block, to build an engine in; not one that comes in one piece. */
    public boolean isBlock() {
        return kind == PartKind.ENGINE && stats.containsKey("scale");
    }

    /** A gearbox's case, a driveline, an axle's housing, a turbo's core, a supercharger's case, a carburetor's body or a bottle, to build one in: see {@link com.reiko.cars.gears.Cases}. */
    public boolean isCase() {
        return stats.containsKey("case");
    }

    /** The middle of a turbo, to build the rest round: see {@link com.reiko.cars.turbo.Turbos}. */
    public boolean isTurboCore() {
        return kind == PartKind.BOOST && isCase() && !isBlowerCase();
    }

    /** A supercharger's case, to build one in: see {@link com.reiko.cars.blower.Blowers}. */
    public boolean isBlowerCase() {
        return kind == PartKind.BOOST && stat("case") == 5.0F;
    }

    /** A carburetor's body, or a few of them, to build up by hand: see {@link com.reiko.cars.fuel.FuelSystems}. */
    public boolean isCarburetor() {
        return kind == PartKind.INTAKE && isCase() && stats.containsKey("barrels");
    }

    /** What fuel injection's built up on: a manifold, or throttles. */
    public boolean isInjection() {
        return kind == PartKind.INTAKE && isCase() && stats.containsKey("plates");
    }

    /** What a fuel pump's built up in. */
    public boolean isPumpBody() {
        return kind == PartKind.PUMP && isCase();
    }

    /** A tank that's cut and welded to size. */
    public boolean isOwnTank() {
        return kind == PartKind.TANK && stats.containsKey("shell");
    }

    /** A bottle for nitrous that's made to size, or a few alike, to put a valve and the rest in: see {@link com.reiko.cars.nitrous.NitrousSystems}. */
    public boolean isOwnBottle() {
        return kind == PartKind.NITROUS && isCase();
    }

    /** What sprays nitrous: a nozzle, a plate, or a nozzle for every cylinder, to put solenoids and jets on. */
    public boolean isStage() {
        return kind == PartKind.NITROUS_STAGE;
    }

    /** Whether it's either of those. */
    public boolean isNitrousCase() {
        return isOwnBottle() || isStage();
    }

    /** Whether it's any of those that other parts go in. */
    public boolean isFuelCase() {
        return isCase() && (kind == PartKind.INTAKE || kind == PartKind.PUMP);
    }

    /** A radiator's core, to build one up round: see {@link com.reiko.cars.cooling.CoolingSystem}. */
    public boolean isRadiatorCore() {
        return kind == PartKind.RADIATOR && isCase();
    }

    /** What a water pump's built up in. */
    public boolean isWaterPump() {
        return kind == PartKind.WATER_PUMP;
    }

    /** Whether it's either of those that other parts go in. */
    public boolean isCoolingCase() {
        return isRadiatorCore() || isWaterPump();
    }

    /** A computer that runs an engine, and has a tune in it. */
    public boolean isComputer() {
        return kind == PartKind.ENGINE_COMPUTER;
    }

    /** Whether other parts go in it, on an Engine Stand. */
    public boolean takesParts() {
        return isBlock() || isCase();
    }

    /** What turns only the front wheels, or only the back ones, whether it comes in one piece or not. */
    public boolean isFrontDrive() {
        return is("drive_front") || is("driveline_front");
    }

    public boolean isRearDrive() {
        return id.startsWith("drive_rear") || is("driveline_rear");
    }

    /** Whether it's got anything to do with driving on electricity, or partly. */
    public boolean isElectric() {
        return kind.group == PartKind.Group.ELECTRIC || kind == PartKind.STATOR || kind == PartKind.ROTOR || kind == PartKind.INVERTER || kind == PartKind.MOTOR_COOLING
                || isPack() || isSingleSpeed() || stat("fuel") == 2.0F || stat("assist") > 0.0F || stat("solar") > 0.0F;
    }

    /** Which of the off-road toys' pages it's on, if it goes on one. */
    public PartKind.Group toyGroup() {
        return kind.group == PartKind.Group.EXTERIOR || kind == PartKind.SEATS ? PartKind.Group.TOY_BODY
                : kind.group == PartKind.Group.WHEELS || kind.group == PartKind.Group.WILD || kind == PartKind.SUSPENSION || kind == PartKind.STEERING || kind == PartKind.BRAKE ? PartKind.Group.TOY_WHEELS
                : PartKind.Group.TOY;
    }

    /** Which page of the Parts Bench it's on. */
    public PartKind.Group group() {
        if (isToyOnly()) {
            return toyGroup();
        }
        if (isBike() && isBlock()) {
            return PartKind.Group.ENGINE;
        }
        if (isBike()) {
            return kind.group == PartKind.Group.EXTERIOR || kind == PartKind.SEATS || kind == PartKind.TANK && !isPack() ? PartKind.Group.BIKE_BODY : PartKind.Group.BIKE;
        }
        if (isFarm()) {
            return switch (kind) {
                case COUPLER, JACK, AXLE, TRAILER_LIGHTS -> PartKind.Group.IMPLEMENT;
                case TOW_GEAR, PLOW -> PartKind.Group.FARM_TOOLS;
                case LIGHT_BAR -> PartKind.Group.FARM_BODY;
                default -> kind.group == PartKind.Group.EXTERIOR || kind.group == PartKind.Group.INTERIOR ? PartKind.Group.FARM_BODY
                        : kind.group == PartKind.Group.MECHANICAL || kind.group == PartKind.Group.WHEELS ? PartKind.Group.FARM : kind.group;
            };
        }
        // (What an electric motor's built up from is with what engines are: it goes on the same stand.)
        return isTurboCore() ? PartKind.Group.TURBO : isBlowerCase() ? PartKind.Group.BLOWER : isFuelCase() || isOwnTank() ? PartKind.Group.FUEL : isNitrousCase() ? PartKind.Group.NITROUS : isCoolingCase() ? PartKind.Group.COOLING : isCase() ? PartKind.Group.GEARS : isBlock() ? PartKind.Group.ENGINE : stat("trip") > 0.0F ? PartKind.Group.EXPEDITION : stat("service") > 0.0F ? PartKind.Group.WORKSHOP
                : stat("duty") > 0.0F ? PartKind.Group.EMERGENCY : isElectric() && kind.group != PartKind.Group.ENGINE ? PartKind.Group.ELECTRIC : kind.group;
    }

    /** What it's painted when it's new. */
    public int factoryColor() {
        return (int) stat("paint", Fitted.PRIMER);
    }

    /** Whether any of it's upholstered, and can be covered again. */
    public boolean isCovered() {
        return cover != null;
    }

    /** Whether what dye does to it is change the color of its light: underglow, rock lights, and speakers that light up; or of its smoke. */
    public boolean isLight() {
        return kind == PartKind.UNDERGLOW || stat("lit") == 1.0F || stat("tint") > 0.0F;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || design != null && other instanceof CustomPart part && id.equals(part.id) && design.equals(part.design);
    }

    @Override
    public int hashCode() {
        return design == null ? id.hashCode() : 31 * id.hashCode() + design.hashCode();
    }

    @Override
    public String toString() {
        return shape();
    }
}
