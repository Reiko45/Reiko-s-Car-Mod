package com.reiko.cars.machining;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.PartKind;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * One step of making a part by hand: on which machine, and what there is to do. Half of them are cut to size, by stopping the feed
 * on the line; the other half follow a line with the cutter (see {@link Cutting} for how each is judged).
 */
public record Operation(String id, Machine machine, Look look) {
    /** What it looks like on the machine's screen. */
    public enum Look {
        /** A bar gets thinner, a hole gets wider, or a face gets lower. */
        TURN(false), BORE(false), FACE(false),
        /** Straight runs with steps between them, teeth, a winding port, or a curve with a corner in it. */
        SLOT(true), TEETH(true), PORT(true), CURVE(true);

        /** Whether it follows a line, instead of being cut to size. */
        public final boolean traced;

        Look(boolean traced) {
            this.traced = traced;
        }
    }

    private static Operation lathe(String id, Look look) {
        return new Operation(id, Machine.LATHE, look);
    }

    private static Operation mill(String id, Look look) {
        return new Operation(id, Machine.MILL, look);
    }

    /** "Turn the journals". */
    public Component displayName() {
        return Component.translatable("machining.reikocars." + id);
    }

    /** Whether {@code part} can be made by hand: what comes in grades does, but for a car's engine in one piece, which is made of parts that do. */
    public static boolean makes(CustomPart part) {
        return part.kind().graded && (part.kind() != PartKind.ENGINE || part.isBlock() || !Engines.opens(part) || Engines.isMotor(part) || part.isBike());
    }

    /** The same for a motorcycle's, or null for those that are made as a car's are. */
    @Nullable
    private static List<Operation> ofBike(CustomPart part) {
        return switch (part.kind()) {
            case ENGINE -> part.stat("fuel") == 2.0F ? null : List.of(mill("deck", Look.FACE), mill("cylinders", Look.BORE), lathe("journals", Look.TURN));
            case DRIVETRAIN -> part.isToyOnly() && !part.id().startsWith("final_chain") ? null : List.of(mill("links", Look.CURVE), lathe("pins", Look.TURN));
            case DIFFERENTIAL -> List.of(lathe("face", Look.FACE), mill("gears", Look.TEETH));
            case EXHAUST -> List.of(lathe("flange", Look.FACE), mill("baffles", Look.SLOT));
            case STEERING -> List.of(mill("clamps", Look.BORE), lathe("stem", Look.TURN));
            case SUSPENSION -> part.isFork() && !part.isToyOnly() ? List.of(lathe("tubes", Look.TURN), mill("lowers", Look.CURVE)) : null;
            default -> null;
        };
    }

    /** What it takes to make {@code part}, in order. */
    public static List<Operation> of(CustomPart part) {
        List<Operation> bike = part.isBike() ? ofBike(part) : null;
        return bike != null ? bike : switch (part.kind()) {
            case ENGINE -> part.isBlock() && Engines.isMotor(part) ? List.of(lathe("can", Look.TURN), mill("bearings", Look.BORE), mill("fins", Look.TEETH))
                    : part.isBlock() ? List.of(mill("deck", Look.FACE), mill("cylinders", Look.BORE), mill("galleries", Look.SLOT))
                    : List.of(lathe("rotor", Look.TURN), mill("windings", Look.TEETH), lathe("balance", Look.FACE));
            case INTAKE -> part.isCase() ? List.of(lathe("flange", Look.TURN), mill("bores", Look.BORE), mill("runners", Look.PORT)) : List.of(lathe("flange", Look.TURN), mill("runners", Look.PORT));
            case BOOST -> part.isCase() ? List.of(lathe("journals", Look.TURN), mill("galleries", Look.SLOT), lathe("face", Look.FACE)) : List.of(lathe("shaft", Look.TURN), mill("volute", Look.CURVE), lathe("wheel", Look.PORT));
            case IGNITION -> List.of(lathe("shaft", Look.TURN), mill("housing", Look.CURVE));
            case ALTERNATOR -> List.of(lathe("rotor", Look.TURN), mill("windings", Look.TEETH));
            case RADIATOR -> List.of(mill("fins", Look.TEETH), mill("tanks", Look.FACE));
            case BATTERY -> List.of(mill("case", Look.CURVE), lathe("posts", Look.TURN));
            case PUMP -> List.of(mill("bore", Look.BORE), mill("housing", Look.CURVE));
            case TRANSMISSION -> part.isCase() ? List.of(mill("rail", Look.FACE), mill("bearings", Look.BORE), mill("housing", Look.CURVE)) : List.of(lathe("shafts", Look.TURN), mill("gears", Look.TEETH), mill("bearings", Look.BORE));
            case DRIVETRAIN -> part.isCase() ? List.of(lathe("face", Look.FACE), mill("bearings", Look.BORE)) : List.of(lathe("shaft", Look.TURN), mill("splines", Look.TEETH));
            case DIFFERENTIAL -> part.isCase() ? List.of(lathe("hubs", Look.TURN), mill("bearings", Look.BORE), mill("rail", Look.FACE)) : List.of(lathe("carrier", Look.TURN), mill("gears", Look.TEETH), mill("bearings", Look.BORE));
            case EXHAUST -> List.of(lathe("flange", Look.FACE), mill("collector", Look.PORT));
            case STEERING -> List.of(mill("rack", Look.TEETH), lathe("pinion", Look.TURN));
            case SUSPENSION -> List.of(lathe("shocks", Look.TURN), mill("arms", Look.CURVE));
            case SWAY_BAR -> List.of(lathe("bar", Look.TURN), mill("ends", Look.SLOT));
            case SPRINGS -> List.of(lathe("coils", Look.TURN), lathe("perches", Look.FACE));
            case SHOCKS -> List.of(lathe("tubes", Look.TURN), mill("valving", Look.PORT));
            case BRAKE, TRAILER_BRAKES -> List.of(lathe("disc", Look.FACE), mill("vents", Look.CURVE));
            case CRANKSHAFT -> List.of(lathe("journals", Look.TURN), lathe("throws", Look.TURN), mill("keyway", Look.SLOT));
            case BARRELS -> List.of(lathe("barrel", Look.TURN), mill("fins", Look.TEETH), mill("cylinders", Look.BORE));
            case RODS -> List.of(mill("beams", Look.CURVE), mill("big_ends", Look.BORE));
            case PISTONS -> part.stat("rotary") > 0.0F ? List.of(mill("flanks", Look.CURVE), mill("bearings", Look.BORE))
                    : List.of(lathe("skirts", Look.TURN), lathe("grooves", Look.TEETH), mill("reliefs", Look.PORT));
            case OIL_PAN -> List.of(mill("rail", Look.FACE), mill("baffles", Look.SLOT));
            case GASKETS -> part.stat("rotary") > 0.0F ? List.of(mill("faces", Look.FACE), mill("tips", Look.CURVE))
                    : List.of(mill("outline", Look.CURVE), mill("bores", Look.BORE));
            case HEADS -> List.of(mill("deck", Look.FACE), mill("ports", Look.PORT), mill("seats", Look.BORE));
            case CAMSHAFT -> part.stat("rotary") > 0.0F ? List.of(mill("faces", Look.FACE), mill("ports", Look.PORT))
                    : List.of(lathe("journals", Look.TURN), lathe("lobes", Look.PORT));
            case VALVETRAIN -> List.of(lathe("valves", Look.TURN), mill("rockers", Look.CURVE));
            case TIMING -> List.of(lathe("hubs", Look.TURN), mill("gears", Look.TEETH));
            case FLYWHEEL -> List.of(lathe("face", Look.FACE), mill("gears", Look.TEETH));
            case STATOR -> List.of(mill("windings", Look.TEETH), lathe("face", Look.FACE));
            case ROTOR -> List.of(lathe("rotor", Look.TURN), lathe("balance", Look.FACE));
            case INVERTER -> List.of(mill("case", Look.CURVE), mill("fins", Look.TEETH));
            case MOTOR_COOLING -> List.of(mill("fins", Look.TEETH), mill("ports", Look.PORT));
            case PACK_MODULE, HYBRID_PACK -> List.of(mill("case", Look.CURVE), lathe("posts", Look.TURN));
            case PACK_MANAGER -> List.of(mill("case", Look.CURVE), mill("ports", Look.PORT));
            case PACK_COOLER -> List.of(mill("fins", Look.TEETH), mill("tanks", Look.FACE));
            case ASSIST_MOTOR -> List.of(lathe("rotor", Look.TURN), mill("windings", Look.TEETH), lathe("balance", Look.FACE));
            case GENERATOR -> List.of(mill("cylinders", Look.BORE), lathe("rotor", Look.TURN), mill("windings", Look.TEETH));
            // (A rim that's been cast at a Wheel Foundry; nobody makes the others this way.)
            case RIM -> List.of(lathe("barrel", Look.TURN), mill("spokes", Look.CURVE), mill("lug_holes", Look.BORE));
            case AXLE, EXTRA_AXLE -> List.of(lathe("hubs", Look.TURN), mill("bearings", Look.BORE));
            case ROLLERS -> List.of(lathe("hubs", Look.TURN), mill("gears", Look.TEETH), mill("beams", Look.CURVE));
            case WATER_DRIVE -> List.of(lathe("shaft", Look.TURN), mill("blades", Look.CURVE));
            case JET -> List.of(lathe("shaft", Look.TURN), mill("blades", Look.CURVE), mill("ports", Look.PORT));
            case WINCH -> List.of(lathe("drum", Look.TURN), mill("gears", Look.TEETH), mill("case", Look.CURVE));
            case GEAR_BEARINGS -> List.of(lathe("face", Look.FACE), lathe("grooves", Look.TEETH));
            case GEAR_SHAFTS -> List.of(lathe("shafts", Look.TURN), mill("splines", Look.TEETH), mill("keyway", Look.SLOT));
            case GEAR_PAIR -> List.of(lathe("hubs", Look.TURN), mill("gears", Look.TEETH));
            case SYNCHROS -> List.of(lathe("face", Look.FACE), mill("gears", Look.TEETH));
            case GEAR_COVER, DIFF_COVER -> List.of(mill("rail", Look.FACE), mill("fins", Look.TEETH));
            case CLUTCH -> List.of(lathe("disc", Look.FACE), mill("splines", Look.TEETH));
            case PRESSURE_PLATE -> List.of(lathe("face", Look.FACE), mill("vents", Look.CURVE));
            case PROP_SHAFT -> List.of(lathe("shaft", Look.TURN), mill("ends", Look.SLOT));
            case JOINTS -> List.of(lathe("journals", Look.TURN), mill("ends", Look.BORE));
            case TRANSFER_CASE -> List.of(lathe("shafts", Look.TURN), mill("gears", Look.TEETH), mill("housing", Look.CURVE));
            case CARRIER -> List.of(lathe("carrier", Look.TURN), mill("bearings", Look.BORE));
            case RING_PINION -> List.of(lathe("pinion", Look.TURN), mill("gears", Look.TEETH));
            case AXLE_SHAFTS -> List.of(lathe("shafts", Look.TURN), mill("splines", Look.TEETH));
            case TURBO_BEARINGS -> List.of(lathe("face", Look.FACE), lathe("grooves", Look.TEETH));
            case TURBINE_WHEEL -> List.of(lathe("shaft", Look.TURN), mill("blades", Look.CURVE), lathe("balance", Look.FACE));
            case COMPRESSOR_WHEEL -> List.of(lathe("hubs", Look.TURN), mill("blades", Look.CURVE), lathe("balance", Look.FACE));
            case TURBINE_HOUSING -> List.of(mill("rail", Look.FACE), mill("volute", Look.CURVE), mill("ports", Look.PORT));
            case WASTEGATE -> List.of(lathe("valves", Look.TURN), mill("housing", Look.CURVE));
            case BLOWER_BEARINGS -> List.of(lathe("face", Look.FACE), lathe("races", Look.TEETH));
            case BLOWER_ROTORS -> List.of(lathe("shafts", Look.TURN), mill("lobes", Look.CURVE), lathe("balance", Look.FACE));
            case BLOWER_GEARS -> List.of(lathe("hubs", Look.TURN), mill("gears", Look.TEETH));
            case BLOWER_NOSE -> List.of(lathe("shaft", Look.TURN), mill("bearings", Look.BORE), mill("keyway", Look.SLOT));
            case BLOWER_BASE -> List.of(mill("deck", Look.FACE), mill("ports", Look.PORT));
            case INTERCOOLER -> List.of(mill("fins", Look.TEETH), mill("tanks", Look.FACE));
            case THROATS -> List.of(lathe("barrel", Look.TURN), mill("bores", Look.BORE), mill("ports", Look.PORT));
            case FLOAT_BOWL -> List.of(mill("case", Look.CURVE), mill("rail", Look.FACE));
            case JETS -> List.of(lathe("stem", Look.TURN), mill("bores", Look.BORE));
            case SQUIRTER, REGULATOR -> List.of(lathe("valves", Look.TURN), mill("housing", Look.CURVE));
            case THROTTLE -> List.of(lathe("barrel", Look.TURN), mill("bores", Look.BORE));
            case INJECTORS -> List.of(lathe("pins", Look.TURN), mill("valving", Look.PORT));
            case FUEL_RAIL -> List.of(mill("rail", Look.FACE), mill("bores", Look.BORE));
            case PUMP_ROTOR -> List.of(lathe("rotor", Look.TURN), mill("gears", Look.TEETH), lathe("balance", Look.FACE));
            case PUMP_MOTOR -> part.stat("drive") > 1.0F ? List.of(mill("beams", Look.CURVE), lathe("pins", Look.TURN)) : List.of(lathe("rotor", Look.TURN), mill("windings", Look.TEETH));
            case STRAINER -> List.of(lathe("can", Look.TURN), mill("ports", Look.PORT));
            case BOTTLE_VALVE -> List.of(lathe("stem", Look.TURN), mill("ports", Look.PORT));
            case NITROUS_SOLENOID, STAGE_FUEL_SOLENOID -> List.of(lathe("pins", Look.TURN), mill("housing", Look.CURVE));
            case STAGE_JETS -> List.of(lathe("stem", Look.TURN), mill("bores", Look.BORE));
            case FAN, IMPELLER -> List.of(lathe("hubs", Look.TURN), mill("blades", Look.CURVE), lathe("balance", Look.FACE));
            case WATER_PUMP -> List.of(mill("bearings", Look.BORE), mill("volute", Look.CURVE), mill("ports", Look.PORT));
            case OIL_COOLER -> List.of(mill("fins", Look.TEETH), mill("tanks", Look.FACE));
            // Whatever else comes in grades some day: once on each machine.
            default -> List.of(lathe("shaft", Look.TURN), mill("housing", Look.CURVE));
        };
    }
}
