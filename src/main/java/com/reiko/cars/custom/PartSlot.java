package com.reiko.cars.custom;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * A place on a frame where a part goes. Some need another part there first ({@link #needs}), and some can't be reached with
 * another in the way ({@link #blockedBy}). A car won't start until its {@link #core} parts are all on, and tight; the rest it can
 * do without, and if they're loose they can fall off on the road.
 *
 * <p>A motorcycle's parts go in the same places as a car's that come nearest: its fork is its front suspension, the clamps that
 * hold that its steering, its handlebars its steering wheel, and it has only the left one of each pair of wheels. What they're
 * called on one, and what needs what, is for its {@link FrameKind} to say.
 */
public enum PartSlot {
    FRONT_SUSPENSION(PartKind.SUSPENSION, true),
    REAR_SUSPENSION(PartKind.SUSPENSION, true),
    STEERING(PartKind.STEERING, true),
    SWAY_BARS(PartKind.SWAY_BAR, false),
    BRAKES_FL(PartKind.BRAKE, false),
    BRAKES_FR(PartKind.BRAKE, false),
    BRAKES_RL(PartKind.BRAKE, false),
    BRAKES_RR(PartKind.BRAKE, false),
    ENGINE(PartKind.ENGINE, true),
    INTAKE(PartKind.INTAKE, false),
    BOOST(PartKind.BOOST, false),
    IGNITION(PartKind.IGNITION, false),
    ALTERNATOR(PartKind.ALTERNATOR, false),
    EXHAUST(PartKind.EXHAUST, false),
    MUFFLER(PartKind.MUFFLER, false),
    RADIATOR(PartKind.RADIATOR, false),
    BATTERY(PartKind.BATTERY, false),
    FUEL_TANK(PartKind.TANK, true),
    FUEL_PUMP(PartKind.PUMP, false),
    NITROUS(PartKind.NITROUS, false),
    TRANSMISSION(PartKind.TRANSMISSION, true),
    DRIVETRAIN(PartKind.DRIVETRAIN, true),
    DIFFERENTIAL(PartKind.DIFFERENTIAL, true),
    RIM_FL(PartKind.RIM, false),
    RIM_FR(PartKind.RIM, false),
    RIM_RL(PartKind.RIM, false),
    RIM_RR(PartKind.RIM, false),
    TIRE_FL(PartKind.TIRE, false),
    TIRE_FR(PartKind.TIRE, false),
    TIRE_RL(PartKind.TIRE, false),
    TIRE_RR(PartKind.TIRE, false),
    DASHBOARD(PartKind.DASHBOARD, false),
    STEERING_WHEEL(PartKind.STEERING_WHEEL, true),
    SEATS(PartKind.SEATS, true),
    SPEAKERS(PartKind.SPEAKERS, false),
    SUBWOOFER(PartKind.SUBWOOFER, false),
    AMPLIFIER(PartKind.AMPLIFIER, false),
    FRONT_END(PartKind.FRONT, false),
    GRILLE(PartKind.GRILLE, false),
    HEADLIGHTS(PartKind.HEADLIGHTS, false),
    FRONT_BUMPER(PartKind.FRONT_BUMPER, false),
    HOOD(PartKind.HOOD, false),
    FENDERS(PartKind.FENDERS, false),
    WINDSHIELD(PartKind.WINDSHIELD, false),
    DOOR_FL(PartKind.DOOR, false),
    DOOR_FR(PartKind.DOOR, false),
    DOOR_RL(PartKind.DOOR, false),
    DOOR_RR(PartKind.DOOR, false),
    ROLL_CAGE(PartKind.CAGE, false),
    ROOF(PartKind.ROOF, false),
    SKIRTS(PartKind.SKIRTS, false),
    REAR_BODY(PartKind.REAR, false),
    TAILLIGHTS(PartKind.TAILLIGHTS, false),
    REAR_BUMPER(PartKind.REAR_BUMPER, false),
    SPOILER(PartKind.SPOILER, false),
    MIRRORS(PartKind.MIRRORS, false),
    ROOF_EXTRA(PartKind.ROOF_EXTRA, false),
    UNDERGLOW(PartKind.UNDERGLOW, false),
    EXHAUST_TIPS(PartKind.EXHAUST_TIPS, false),
    // Places in an engine, not on a car: see Engines.
    CRANKSHAFT(PartKind.CRANKSHAFT, false),
    RODS(PartKind.RODS, false),
    PISTONS(PartKind.PISTONS, false),
    OIL_PAN(PartKind.OIL_PAN, false),
    GASKETS(PartKind.GASKETS, false),
    HEADS(PartKind.HEADS, false),
    CAMSHAFT(PartKind.CAMSHAFT, false),
    VALVETRAIN(PartKind.VALVETRAIN, false),
    TIMING(PartKind.TIMING, false),
    FLYWHEEL(PartKind.FLYWHEEL, false),
    COVERS(PartKind.COVERS, false),
    // Only on a motorcycle.
    PEGS(PartKind.PEGS, false),
    KICKSTAND(PartKind.KICKSTAND, false),
    // Places on a trailer: see TrailerFrame. Its first two axles' wheels go in the slots a car's do, and the third's here.
    COUPLER(PartKind.COUPLER, true),
    JACK(PartKind.JACK, true),
    AXLE_1(PartKind.AXLE, true),
    AXLE_2(PartKind.AXLE, true),
    AXLE_3(PartKind.AXLE, true),
    RIM_3L(PartKind.RIM, false),
    RIM_3R(PartKind.RIM, false),
    TIRE_3L(PartKind.TIRE, false),
    TIRE_3R(PartKind.TIRE, false),
    TRAILER_BRAKES(PartKind.TRAILER_BRAKES, false),
    TRAILER_FENDERS(PartKind.TRAILER_FENDERS, false),
    DECK(PartKind.DECK, false),
    SIDES(PartKind.SIDES, false),
    GATE(PartKind.GATE, false),
    TRAILER_TOP(PartKind.TRAILER_TOP, false),
    TONGUE(PartKind.TONGUE, false),
    TRAILER_LIGHTS(PartKind.TRAILER_LIGHTS, false),
    // What a truck works with: see the addon package.
    WINCH(PartKind.WINCH, false),
    PLOW(PartKind.PLOW, false),
    TOW_GEAR(PartKind.TOW_GEAR, false),
    LIGHT_BAR(PartKind.LIGHT_BAR, false),
    /** What a car's doors turn on, all of them: with none, they open the way doors do. */
    DOOR_HINGES(PartKind.DOOR_HINGES, false),
    // Tank tracks, in place of the wheels; what keeps it afloat, and pushes it along there; and a jet. See the wild package.
    ROLLERS_LEFT(PartKind.ROLLERS, false),
    ROLLERS_RIGHT(PartKind.ROLLERS, false),
    TRACK_LEFT(PartKind.TRACK, false),
    TRACK_RIGHT(PartKind.TRACK, false),
    HULL(PartKind.HULL, false),
    WATER_DRIVE(PartKind.WATER_DRIVE, false),
    JET(PartKind.JET, false),
    // Over the windshield; behind a semi's cab; and by a bus driver's window.
    CAB_LIGHTS(PartKind.CAB_LIGHTS, false),
    SLEEPER(PartKind.SLEEPER, false),
    STOP_ARM(PartKind.STOP_ARM, false),
    // The box all the wires go to, the switches at the other end of them, and what they work. See the wiring package.
    FUSE_BOX(PartKind.FUSE_BOX, false),
    SWITCH_PANEL(PartKind.SWITCH_PANEL, false),
    HORN(PartKind.HORN, false),
    SMOKE_MAKER(PartKind.SMOKE_MAKER, false),
    GADGET_LIGHTS(PartKind.GADGET_LIGHTS, false),
    DOOR_OPENERS(PartKind.DOOR_OPENERS, false),
    BACKUP_CAMERA(PartKind.BACKUP_CAMERA, false),
    // What's nice to have inside: see the interior package.
    SHIFTER(PartKind.SHIFTER, false),
    GAUGES(PartKind.GAUGES, false),
    /** Something hanging from the mirror. */
    CHARM(PartKind.CHARM, false),
    // A lowrider's: more pumps for its hydraulics, in the trunk; and something to stand on the end of its hood.
    PUMPS(PartKind.HYDRAULIC_PUMPS, false),
    ORNAMENT(PartKind.ORNAMENT, false),
    /** What warms it and cools it, under the dash; and wipers, in place of the plain ones every windshield comes with. */
    CLIMATE(PartKind.CLIMATE, false),
    WIPERS(PartKind.WIPERS, false),
    // What makes it a police car, a fire engine, an ambulance or a tow truck: see the emergency package.
    SIREN(PartKind.SIREN, false),
    FIRE_PUMP(PartKind.FIRE_PUMP, false),
    WATER_GUN(PartKind.WATER_GUN, false),
    /** What's in the back for whoever's hurt, or under arrest. */
    RESCUE(PartKind.RESCUE, false),
    RADAR(PartKind.RADAR, false),
    GRAPHICS(PartKind.GRAPHICS, false),
    // The modules in a battery case, as many as it has room for, and what looks after them; what it's charged through; and what helps an
    // engine along, or an electric car on its way. See the electric package.
    MODULE_1(PartKind.PACK_MODULE, false),
    MODULE_2(PartKind.PACK_MODULE, false),
    MODULE_3(PartKind.PACK_MODULE, false),
    MODULE_4(PartKind.PACK_MODULE, false),
    MODULE_5(PartKind.PACK_MODULE, false),
    MODULE_6(PartKind.PACK_MODULE, false),
    MODULE_7(PartKind.PACK_MODULE, false),
    MODULE_8(PartKind.PACK_MODULE, false),
    MODULE_9(PartKind.PACK_MODULE, false),
    MODULE_10(PartKind.PACK_MODULE, false),
    MODULE_11(PartKind.PACK_MODULE, false),
    MODULE_12(PartKind.PACK_MODULE, false),
    PACK_MANAGER(PartKind.PACK_MANAGER, false),
    PACK_COOLER(PartKind.PACK_COOLER, false),
    CHARGE_PORT(PartKind.CHARGE_PORT, false),
    ASSIST_MOTOR(PartKind.ASSIST_MOTOR, false),
    HYBRID_PACK(PartKind.HYBRID_PACK, false),
    GENERATOR(PartKind.GENERATOR, false),
    // Places in an electric motor.
    STATOR(PartKind.STATOR, false),
    ROTOR(PartKind.ROTOR, false),
    INVERTER(PartKind.INVERTER, false),
    MOTOR_COOLING(PartKind.MOTOR_COOLING, false),
    // What there's room for in the back of a van, a bus or a box body: see the home package. (The counter's in its side.)
    BED(PartKind.BED, false),
    KITCHEN(PartKind.KITCHEN, false),
    CUPBOARDS(PartKind.CUPBOARDS, false),
    NOOK(PartKind.NOOK, false),
    COUNTER(PartKind.COUNTER, false),
    MENU_BOARD(PartKind.MENU_BOARD, false),
    AWNING(PartKind.AWNING, false),
    // Places in a gearbox, a driveline and an axle that are built up by hand: see com.reiko.cars.gears.Cases.
    GEAR_BEARINGS(PartKind.GEAR_BEARINGS, false),
    GEAR_SHAFTS(PartKind.GEAR_SHAFTS, false),
    GEAR_1(PartKind.GEAR_PAIR, false),
    GEAR_2(PartKind.GEAR_PAIR, false),
    GEAR_3(PartKind.GEAR_PAIR, false),
    GEAR_4(PartKind.GEAR_PAIR, false),
    GEAR_5(PartKind.GEAR_PAIR, false),
    GEAR_6(PartKind.GEAR_PAIR, false),
    GEAR_7(PartKind.GEAR_PAIR, false),
    GEAR_8(PartKind.GEAR_PAIR, false),
    SYNCHROS(PartKind.SYNCHROS, false),
    GEAR_COVER(PartKind.GEAR_COVER, false),
    CLUTCH(PartKind.CLUTCH, false),
    PRESSURE_PLATE(PartKind.PRESSURE_PLATE, false),
    PROP_SHAFT(PartKind.PROP_SHAFT, false),
    JOINTS(PartKind.JOINTS, false),
    TRANSFER_CASE(PartKind.TRANSFER_CASE, false),
    CARRIER(PartKind.CARRIER, false),
    RING_PINION(PartKind.RING_PINION, false),
    AXLE_SHAFTS(PartKind.AXLE_SHAFTS, false),
    DIFF_COVER(PartKind.DIFF_COVER, false),
    /** What runs the engine, under the dash: see the tune package. */
    ENGINE_COMPUTER(PartKind.ENGINE_COMPUTER, false),
    // An alarm, what stops it starting for just anybody, what starts it from the key, and better locks; and what looks out of the
    // windshield, and the screen it's all shown on. See the security and dash packages.
    ALARM(PartKind.ALARM, false),
    IMMOBILIZER(PartKind.IMMOBILIZER, false),
    REMOTE_START(PartKind.REMOTE_START, false),
    DOOR_LOCKS(PartKind.DOOR_LOCKS, false),
    DASHCAM(PartKind.DASHCAM, false),
    DASH_SCREEN(PartKind.DASH_SCREEN, false),
    // What keeps whoever's in it in one piece: see the crash package.
    SEAT_BELTS(PartKind.BELTS, false),
    AIRBAGS(PartKind.AIRBAGS, false),
    // Up the windshield's pillar; on the back; behind the seats, under the floor or along the roof; and over the tailgate. See the expedition package.
    SNORKEL(PartKind.SNORKEL, false),
    CAN_RACK(PartKind.CAN_RACK, false),
    WATER_TANK(PartKind.WATER_TANK, false),
    DRAWERS(PartKind.DRAWERS, false),
    // Only on a tractor or a combine: what's slung under its middle, what that blows its clippings into, and a combine's insides.
    BELLY(PartKind.BELLY, false),
    BAGGER(PartKind.BAGGER, false),
    THRESHER(PartKind.THRESHER, false),
    GRAIN_TANK(PartKind.GRAIN_TANK, false),
    AUGER(PartKind.AUGER, false),
    STRAW_GEAR(PartKind.STRAW_GEAR, false),
    GUIDANCE(PartKind.GUIDANCE, false),
    // And only on what they pull and carry.
    TOOL(PartKind.TOOL, true),
    HOPPER(PartKind.HOPPER, false),
    WINGS(PartKind.WINGS, false),
    FINISHER(PartKind.FINISHER, false),
    // What goes in suspension that comes without, at each end. See the setup package.
    FRONT_SPRINGS(PartKind.SPRINGS, false),
    REAR_SPRINGS(PartKind.SPRINGS, false),
    FRONT_SHOCKS(PartKind.SHOCKS, false),
    REAR_SHOCKS(PartKind.SHOCKS, false),
    // On the steering column, and behind the grille; behind the windshield; in the bumpers; and out where they can see all round. See the assist package.
    CRUISE_CONTROL(PartKind.CRUISE_CONTROL, false),
    LANE_CAMERA(PartKind.LANE_CAMERA, false),
    PARK_ASSIST(PartKind.PARK_ASSIST, false),
    SUMMON(PartKind.SUMMON, false),
    /** By the pedals: what sets how much the front brakes do, and how much the back ones. */
    BRAKE_BALANCE(PartKind.BRAKE_BALANCE, false),
    // Places in a turbo that's built up by hand; and the way from there to the engine: see the turbo package.
    TURBO_BEARINGS(PartKind.TURBO_BEARINGS, false),
    TURBINE_WHEEL(PartKind.TURBINE_WHEEL, false),
    COMPRESSOR_WHEEL(PartKind.COMPRESSOR_WHEEL, false),
    TURBINE_HOUSING(PartKind.TURBINE_HOUSING, false),
    COMPRESSOR_COVER(PartKind.COMPRESSOR_COVER, false),
    WASTEGATE(PartKind.WASTEGATE, false),
    CHARGE_PIPES(PartKind.CHARGE_PIPES, false),
    INTERCOOLER(PartKind.INTERCOOLER, false),
    BLOW_OFF(PartKind.BLOW_OFF, false),
    // On a service body: on its right-hand box; on its left-hand one; hung on its tail; two on its deck; and up over the cab or on a pole. See the workshop package.
    CRANE(PartKind.CRANE, false),
    PARTS_DRAWERS(PartKind.PARTS_DRAWERS, false),
    WORKBENCH(PartKind.WORKBENCH, false),
    SHOP_POWER(PartKind.SHOP_POWER, false),
    FLUIDS(PartKind.FLUIDS, false),
    WORK_LIGHT(PartKind.WORK_LIGHT, false),
    // Places in a supercharger that's built up by hand (one that's half a turbo has that half's as well); and what turns it: see the blower package.
    BLOWER_BEARINGS(PartKind.BLOWER_BEARINGS, false),
    BLOWER_ROTORS(PartKind.BLOWER_ROTORS, false),
    BLOWER_GEARS(PartKind.BLOWER_GEARS, false),
    BLOWER_NOSE(PartKind.BLOWER_NOSE, false),
    BLOWER_BASE(PartKind.BLOWER_BASE, false),
    BLOWER_BYPASS(PartKind.BLOWER_BYPASS, false),
    CRANK_PULLEY(PartKind.CRANK_PULLEY, false),
    BLOWER_PULLEY(PartKind.BLOWER_PULLEY, false),
    BLOWER_BELT(PartKind.BLOWER_BELT, false),
    // Places in a carburetor, a fuel injection and a fuel pump that are built up by hand; and what runs from the tank to the engine: see the fuel package.
    THROATS(PartKind.THROATS, false),
    FLOAT_BOWL(PartKind.FLOAT_BOWL, false),
    JETS(PartKind.JETS, false),
    SQUIRTER(PartKind.SQUIRTER, false),
    AIR_HORNS(PartKind.AIR_HORNS, false),
    THROTTLE(PartKind.THROTTLE, false),
    INJECTORS(PartKind.INJECTORS, false),
    FUEL_RAIL(PartKind.FUEL_RAIL, false),
    REGULATOR(PartKind.REGULATOR, false),
    PUMP_ROTOR(PartKind.PUMP_ROTOR, false),
    PUMP_MOTOR(PartKind.PUMP_MOTOR, false),
    STRAINER(PartKind.STRAINER, false),
    FUEL_LINES(PartKind.FUEL_LINES, false),
    // More axles than two, wherever there's room for them: see AxleRoom. The first one's wheels go in the slots a trailer's third axle's do, and the
    // other's here; and both have brakes of their own.
    EXTRA_AXLE_1(PartKind.EXTRA_AXLE, false),
    EXTRA_AXLE_2(PartKind.EXTRA_AXLE, false),
    RIM_4L(PartKind.RIM, false),
    RIM_4R(PartKind.RIM, false),
    TIRE_4L(PartKind.TIRE, false),
    TIRE_4R(PartKind.TIRE, false),
    BRAKES_3L(PartKind.BRAKE, false),
    BRAKES_3R(PartKind.BRAKE, false),
    BRAKES_4L(PartKind.BRAKE, false),
    BRAKES_4R(PartKind.BRAKE, false),
    // On the side of the engine, or both sides: see the headers package.
    HEADERS(PartKind.HEADERS, false),
    /** In a motorcycle's engine: see Engines. */
    BARRELS(PartKind.BARRELS, false),
    // Places in a bottle of nitrous and in what sprays it, when those are built up by hand; and on the car, from the one to the other: see the nitrous package.
    BOTTLE_VALVE(PartKind.BOTTLE_VALVE, false),
    SIPHON(PartKind.SIPHON, false),
    BOTTLE_WARMER(PartKind.BOTTLE_WARMER, false),
    NITROUS_LINES(PartKind.NITROUS_LINES, false),
    NITROUS_STAGE_1(PartKind.NITROUS_STAGE, false),
    NITROUS_STAGE_2(PartKind.NITROUS_STAGE, false),
    NITROUS_STAGE_3(PartKind.NITROUS_STAGE, false),
    NITROUS_SOLENOID(PartKind.NITROUS_SOLENOID, false),
    STAGE_FUEL_SOLENOID(PartKind.STAGE_FUEL_SOLENOID, false),
    STAGE_JETS(PartKind.STAGE_JETS, false),
    NITROUS_CONTROLLER(PartKind.NITROUS_CONTROLLER, false),
    PURGE(PartKind.PURGE, false),
    // Places on a radiator's core, and in a water pump, that are built up by hand; and what else keeps an engine cool: see the cooling package.
    FAN(PartKind.FAN, false),
    SHROUD(PartKind.SHROUD, false),
    RADIATOR_CAP(PartKind.RADIATOR_CAP, false),
    OVERFLOW(PartKind.OVERFLOW, false),
    WATER_PUMP(PartKind.WATER_PUMP, false),
    IMPELLER(PartKind.IMPELLER, false),
    THERMOSTAT(PartKind.THERMOSTAT, false),
    COOLANT_HOSES(PartKind.COOLANT_HOSES, false),
    OIL_COOLER(PartKind.OIL_COOLER, false),
    TRUNK_LID(PartKind.TRUNK_LID, false),
    /** On a trailer of somebody's own that has that many. (Its wheels are in the slots a car's fourth axle's are.) */
    AXLE_4(PartKind.AXLE, true);

    /** Front left, front right, rear left, rear right, as the slots with four of a thing go. */
    public static final List<PartSlot> BRAKES = List.of(BRAKES_FL, BRAKES_FR, BRAKES_RL, BRAKES_RR);
    public static final List<PartSlot> RIMS = List.of(RIM_FL, RIM_FR, RIM_RL, RIM_RR);
    public static final List<PartSlot> TIRES = List.of(TIRE_FL, TIRE_FR, TIRE_RL, TIRE_RR);
    /** The same, with those of any more axles after them: which one's which is their {@link #corner}. */
    public static final List<PartSlot> ALL_BRAKES = List.of(BRAKES_FL, BRAKES_FR, BRAKES_RL, BRAKES_RR, BRAKES_3L, BRAKES_3R, BRAKES_4L, BRAKES_4R);
    public static final List<PartSlot> ALL_RIMS = List.of(RIM_FL, RIM_FR, RIM_RL, RIM_RR, RIM_3L, RIM_3R, RIM_4L, RIM_4R);
    public static final List<PartSlot> ALL_TIRES = List.of(TIRE_FL, TIRE_FR, TIRE_RL, TIRE_RR, TIRE_3L, TIRE_3R, TIRE_4L, TIRE_4R);
    public static final List<PartSlot> EXTRA_AXLES = List.of(EXTRA_AXLE_1, EXTRA_AXLE_2);
    public static final List<PartSlot> DOORS = List.of(DOOR_FL, DOOR_FR, DOOR_RL, DOOR_RR);
    public static final List<PartSlot> MODULES = List.of(MODULE_1, MODULE_2, MODULE_3, MODULE_4, MODULE_5, MODULE_6, MODULE_7, MODULE_8, MODULE_9, MODULE_10,
            MODULE_11, MODULE_12);
    /** The stages nitrous is sprayed in, in the order they go off. */
    public static final List<PartSlot> STAGES = List.of(NITROUS_STAGE_1, NITROUS_STAGE_2, NITROUS_STAGE_3);
    /** The gears in a gearbox, first to last. */
    public static final List<PartSlot> GEARS = List.of(GEAR_1, GEAR_2, GEAR_3, GEAR_4, GEAR_5, GEAR_6, GEAR_7, GEAR_8);

    public final PartKind kind;
    /** Whether the car can't start with this off, or loose. */
    public final boolean core;

    PartSlot(PartKind kind, boolean core) {
        this.kind = kind;
        this.core = core;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** (On a frame, {@link FrameKind#slotName} is what to ask: a three-wheeler's one back wheel isn't on its left.) */
    public Component displayName() {
        return Component.translatable("part_slot.reikocars." + id());
    }

    /** Whether it's a place inside an engine, or in a gearbox, an axle, a turbo or a supercharger that's built up the same way, rather than on a car. */
    public boolean isInside() {
        return kind.group == PartKind.Group.ENGINE || kind.goesInCase();
    }

    /**
     * Which corner it's at (0 front left, 1 front right, 2 rear left, 3 rear right, 4 and 5 on a third axle, and 6 and 7 on a fourth),
     * for brakes, rims and tires; -1 for the rest.
     */
    public int corner() {
        return switch (kind) {
            case BRAKE -> corner(BRAKES_FL, BRAKES_3L, BRAKES_4L);
            case RIM -> corner(RIM_FL, RIM_3L, RIM_4L);
            case TIRE -> corner(TIRE_FL, TIRE_3L, TIRE_4L);
            default -> -1;
        };
    }

    private int corner(PartSlot first, PartSlot third, PartSlot fourth) {
        return ordinal() >= fourth.ordinal() ? 6 + ordinal() - fourth.ordinal() : ordinal() >= third.ordinal() ? 4 + ordinal() - third.ordinal() : ordinal() - first.ordinal();
    }

    /** The rim that tire goes on, or the tire that goes on that rim, or null. */
    @Nullable
    public PartSlot wheelmate() {
        return switch (kind) {
            case RIM -> ALL_TIRES.get(corner());
            case TIRE -> ALL_RIMS.get(corner());
            default -> null;
        };
    }

    /** For a wheel or a brake that's on neither the front axle nor the back one, the axle it's on; or null. */
    @Nullable
    public PartSlot extraAxle() {
        return corner() < 4 ? null : EXTRA_AXLES.get(corner() / 2 - 2);
    }

    /** Whether it's one of the axles past the second, or something on one. */
    public boolean isExtra() {
        return kind == PartKind.EXTRA_AXLE || corner() >= 4;
    }

    /** For springs and shocks, the suspension at their end of the car; or null. */
    @Nullable
    public PartSlot suspension() {
        return switch (this) {
            case FRONT_SPRINGS, FRONT_SHOCKS -> FRONT_SUSPENSION;
            case REAR_SPRINGS, REAR_SHOCKS -> REAR_SUSPENSION;
            default -> null;
        };
    }

    /** What must be on a motorcycle before this can be: from the clamps down to the front wheel, and from the engine back to the other. */
    List<PartSlot> bikeNeeds() {
        return switch (this) {
            case FRONT_SUSPENSION, STEERING_WHEEL, DASHBOARD, HEADLIGHTS, FRONT_END -> List.of(STEERING);
            case BRAKES_FL, RIM_FL, FENDERS -> List.of(FRONT_SUSPENSION);
            case BRAKES_RL, RIM_RL, REAR_SHOCKS -> List.of(REAR_SUSPENSION);
            case DRIVETRAIN -> List.of(TRANSMISSION, REAR_SUSPENSION);
            case DIFFERENTIAL -> List.of(DRIVETRAIN);
            case MIRRORS -> List.of(STEERING_WHEEL);
            case TAILLIGHTS -> List.of(REAR_BODY);
            case STEERING, SPOILER, ROOF_EXTRA -> List.of();
            default -> needs();
        };
    }

    /** The same on an off-road toy: from the arms to the wheels, and from the engine back to whatever it turns. */
    List<PartSlot> toyNeeds(FrameKind.Toy toy) {
        return switch (this) {
            case STEERING -> List.of(FRONT_SUSPENSION);
            case STEERING_WHEEL, DASHBOARD -> List.of(STEERING);
            case DRIVETRAIN -> List.of(TRANSMISSION, toy == FrameKind.Toy.SLED ? ROLLERS_LEFT : REAR_SUSPENSION);
            case DIFFERENTIAL -> List.of(DRIVETRAIN);
            case BRAKES_RL -> List.of(toy == FrameKind.Toy.SLED ? DRIVETRAIN : REAR_SUSPENSION); // (a sled's is on the end of a shaft)
            case FENDERS -> toy == FrameKind.Toy.BUGGY ? List.of(FRONT_SUSPENSION, REAR_SUSPENSION) : List.of();
            case HEADLIGHTS -> List.of(FRONT_END);
            case WINDSHIELD -> toy.isAstride() ? List.of(FRONT_END) : List.of(); // (a buggy has its cage to hold one)
            case MIRRORS -> toy.isAstride() ? List.of(STEERING_WHEEL) : List.of();
            case TAILLIGHTS -> List.of(REAR_BODY);
            case ROOF, SPOILER, ROOF_EXTRA, ROLLERS_LEFT -> List.of();
            default -> needs();
        };
    }

    /** What must be on a tractor or a combine before this can be. */
    List<PartSlot> farmNeeds() {
        return switch (this) {
            case HEADLIGHTS, HOOD, SKIRTS, ORNAMENT -> List.of(FRONT_END);
            case WINDSHIELD, ROOF, MIRRORS, TAILLIGHTS, FENDERS, FRONT_BUMPER -> List.of();
            case DOOR_FL, DOOR_FR, GUIDANCE, LIGHT_BAR -> List.of(ROOF);
            case TOW_GEAR -> List.of(REAR_SUSPENSION);
            case PLOW -> List.of(FRONT_SUSPENSION);
            case BELLY -> List.of(FRONT_SUSPENSION, REAR_SUSPENSION);
            case BAGGER -> List.of(BELLY);
            case AUGER -> List.of(GRAIN_TANK);
            case STRAW_GEAR -> List.of(THRESHER);
            case DRIVETRAIN -> List.of(TRANSMISSION);
            default -> needs();
        };
    }

    /** What must be on the car before this can be. (On a frame, {@link FrameKind#needs} is what to ask: a motorcycle's go together differently.) */
    public List<PartSlot> needs() {
        return switch (this) {
            case STEERING -> List.of(FRONT_SUSPENSION);
            case SWAY_BARS -> List.of(FRONT_SUSPENSION, REAR_SUSPENSION);
            case FRONT_SPRINGS, REAR_SPRINGS, FRONT_SHOCKS, REAR_SHOCKS -> List.of(suspension());
            case BRAKES_FL, BRAKES_FR, RIM_FL, RIM_FR -> List.of(FRONT_SUSPENSION);
            case BRAKES_RL, BRAKES_RR, RIM_RL, RIM_RR -> List.of(REAR_SUSPENSION);
            case TIRE_FL, TIRE_FR, TIRE_RL, TIRE_RR, TIRE_3L, TIRE_3R, TIRE_4L, TIRE_4R -> List.of(wheelmate());
            case EXTRA_AXLE_1, EXTRA_AXLE_2 -> List.of(REAR_SUSPENSION);
            case RIM_3L, RIM_3R, RIM_4L, RIM_4R, BRAKES_3L, BRAKES_3R, BRAKES_4L, BRAKES_4R -> List.of(extraAxle());
            case INTAKE, BOOST, IGNITION, ALTERNATOR, EXHAUST, TRANSMISSION, HEADERS, WATER_PUMP, OIL_COOLER -> List.of(ENGINE);
            case COOLANT_HOSES -> List.of(ENGINE, RADIATOR);
            case CHARGE_PIPES -> List.of(BOOST);
            case CRANK_PULLEY -> List.of(ENGINE);
            case BLOWER_PULLEY -> List.of(BOOST);
            case BLOWER_BELT -> List.of(CRANK_PULLEY, BLOWER_PULLEY);
            case INTERCOOLER, BLOW_OFF -> List.of(CHARGE_PIPES);
            case FUEL_PUMP -> List.of(FUEL_TANK);
            case FUEL_LINES -> List.of(FUEL_TANK, ENGINE);
            case NITROUS_LINES -> List.of(NITROUS, ENGINE);
            case NITROUS_STAGE_1, NITROUS_STAGE_2, NITROUS_STAGE_3 -> List.of(INTAKE);
            case NITROUS_CONTROLLER -> List.of(DASHBOARD);
            case PURGE -> List.of(FRONT_END);
            case DRIVETRAIN -> List.of(TRANSMISSION);
            case DIFFERENTIAL -> List.of(DRIVETRAIN, FRONT_SUSPENSION, REAR_SUSPENSION);
            case STEERING_WHEEL -> List.of(STEERING, DASHBOARD);
            case GRILLE, HEADLIGHTS, HOOD, ORNAMENT -> List.of(FRONT_END);
            case ROOF, MIRRORS, LIGHT_BAR, DOOR_HINGES, CHARM, WIPERS, SNORKEL, LANE_CAMERA -> List.of(WINDSHIELD);
            case CRUISE_CONTROL -> List.of(STEERING_WHEEL, FRONT_END);
            case BRAKE_BALANCE -> List.of(STEERING);
            case PARK_ASSIST -> List.of(STEERING, FRONT_BUMPER, REAR_BUMPER);
            case SUMMON -> List.of(STEERING, FRONT_END);
            case SHIFTER -> List.of(TRANSMISSION);
            case SEAT_BELTS -> List.of(SEATS);
            case AIRBAGS -> List.of(STEERING_WHEEL, DASHBOARD);
            case GAUGES, CLIMATE, RADAR -> List.of(DASHBOARD);
            case ROOF_EXTRA, CAB_LIGHTS -> List.of(ROOF);
            case STOP_ARM -> List.of(DOOR_RL); // (on a bus, that's its whole side)
            case TAILLIGHTS, SPOILER, TRUNK_LID, SUBWOOFER, AMPLIFIER, PUMPS, FIRE_PUMP, RESCUE, BED, KITCHEN, CUPBOARDS, NOOK, COUNTER, MENU_BOARD, AWNING, CAN_RACK, DRAWERS,
                    CRANE, PARTS_DRAWERS, WORKBENCH, SHOP_POWER, FLUIDS, WORK_LIGHT -> List.of(REAR_BODY);
            case EXHAUST_TIPS, MUFFLER -> List.of(EXHAUST);
            case ROLLERS_LEFT, ROLLERS_RIGHT -> List.of(FRONT_SUSPENSION, REAR_SUSPENSION);
            case TRACK_LEFT -> List.of(ROLLERS_LEFT);
            case TRACK_RIGHT -> List.of(ROLLERS_RIGHT);
            case JET -> List.of(FUEL_TANK);
            case FUSE_BOX, SWITCH_PANEL, ENGINE_COMPUTER, ALARM, REMOTE_START, DASHCAM, DASH_SCREEN -> List.of(DASHBOARD);
            case IMMOBILIZER -> List.of(DASHBOARD, STEERING);
            case DOOR_LOCKS -> List.of(DOOR_FL, DOOR_FR);
            case BACKUP_CAMERA -> List.of(DASHBOARD, REAR_BODY);
            case HORN, SIREN, GRAPHICS -> List.of(FRONT_END);
            case WATER_GUN -> List.of(FIRE_PUMP);
            case MODULE_1, MODULE_2, MODULE_3, MODULE_4, MODULE_5, MODULE_6, MODULE_7, MODULE_8, MODULE_9, MODULE_10, MODULE_11, MODULE_12, PACK_MANAGER, PACK_COOLER ->
                    List.of(FUEL_TANK);
            case ASSIST_MOTOR -> List.of(ENGINE, DRIVETRAIN, FRONT_SUSPENSION, REAR_SUSPENSION);
            case HYBRID_PACK, GENERATOR -> List.of(ENGINE);
            default -> List.of();
        };
    }

    /** Whether it's part of a workshop on wheels, and so goes on a service body. */
    public boolean isShop() {
        return kind.group == PartKind.Group.WORKSHOP;
    }

    /** Whether it's part of a home or a shop on wheels. */
    public boolean isHome() {
        return kind.group == PartKind.Group.CAMPER;
    }

    /** What must come off before this can go on or come off: the hood, to get at the engine; a wheel, to get at its brake. */
    public List<PartSlot> blockedBy() {
        return switch (this) {
            case ENGINE, INTAKE, BOOST, IGNITION, ALTERNATOR, TRANSMISSION, CHARGE_PIPES, BLOW_OFF, CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT, HEADERS, NITROUS_STAGE_1, NITROUS_STAGE_2, NITROUS_STAGE_3, WATER_PUMP, COOLANT_HOSES -> List.of(HOOD);
            case BRAKES_FL, BRAKES_FR, BRAKES_RL, BRAKES_RR, BRAKES_3L, BRAKES_3R, BRAKES_4L, BRAKES_4R -> List.of(ALL_RIMS.get(corner()));
            default -> List.of();
        };
    }

    /** Whether it can fall off on the road when its bolts are loose. */
    public boolean falls() {
        return !core && switch (kind) {
            case TIRE, DASHBOARD, SWAY_BAR, SPEAKERS, SUBWOOFER, AMPLIFIER, FUSE_BOX, SWITCH_PANEL, DOOR_OPENERS, BACKUP_CAMERA, SHIFTER, GAUGES, CHARM, HYDRAULIC_PUMPS, CLIMATE,
                    FIRE_PUMP, RESCUE, RADAR, GRAPHICS,
                    PACK_MODULE, PACK_MANAGER, PACK_COOLER, HYBRID_PACK,
                 BED, KITCHEN, CUPBOARDS, NOOK, THRESHER, GRAIN_TANK, TOOL, WATER_TANK, DRAWERS, ENGINE_COMPUTER, ALARM, IMMOBILIZER, REMOTE_START, DOOR_LOCKS, DASHCAM, DASH_SCREEN, BELTS, AIRBAGS,
                 SPRINGS, SHOCKS, EXTRA_AXLE, CRUISE_CONTROL, LANE_CAMERA, PARK_ASSIST, SUMMON, BRAKE_BALANCE,
                 CHARGE_PIPES, BLOWER_BELT, FUEL_LINES, NITROUS_LINES, NITROUS_STAGE, NITROUS_CONTROLLER, COOLANT_HOSES, WATER_PUMP -> false; // (it's their hoses that come off; and a slack belt only slips)
            default -> true;
        };
    }

    /** The slots {@code kind} goes in, in the order they're filled. */
    public static List<PartSlot> of(PartKind kind) {
        return BY_KIND[kind.ordinal()];
    }

    @SuppressWarnings("unchecked")
    private static final List<PartSlot>[] BY_KIND = Arrays.stream(PartKind.values())
            .map(kind -> Arrays.stream(values()).filter(slot -> slot.kind == kind).toList()).toArray(List[]::new);
}
