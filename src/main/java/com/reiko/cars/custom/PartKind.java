package com.reiko.cars.custom;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What sort of thing a part is: which slots it goes in, how many bolts hold it, and whether it comes in grades. */
public enum PartKind {
    ENGINE(Group.MECHANICAL, 6, true),
    INTAKE(Group.MECHANICAL, 2, true),
    BOOST(Group.MECHANICAL, 3, true),
    IGNITION(Group.MECHANICAL, 2, true),
    ALTERNATOR(Group.MECHANICAL, 2, true),
    RADIATOR(Group.MECHANICAL, 2, true),
    BATTERY(Group.MECHANICAL, 2, true),
    NITROUS(Group.MECHANICAL, 2, false),
    TANK(Group.MECHANICAL, 4, false),
    PUMP(Group.MECHANICAL, 2, true),
    TRANSMISSION(Group.MECHANICAL, 4, true),
    DRIVETRAIN(Group.MECHANICAL, 4, true),
    DIFFERENTIAL(Group.MECHANICAL, 4, true),
    EXHAUST(Group.MECHANICAL, 3, true),
    MUFFLER(Group.MECHANICAL, 2, false),
    STEERING(Group.MECHANICAL, 3, true),
    SUSPENSION(Group.MECHANICAL, 4, true),
    SWAY_BAR(Group.MECHANICAL, 2, true),
    BRAKE(Group.MECHANICAL, 2, true),
    RIM(Group.WHEELS, 5, false),
    /** Held on by the rim, not by bolts. */
    TIRE(Group.WHEELS, 0, false),
    FRONT(Group.EXTERIOR, 4, false),
    GRILLE(Group.EXTERIOR, 2, false),
    HEADLIGHTS(Group.EXTERIOR, 2, false),
    FRONT_BUMPER(Group.EXTERIOR, 3, false),
    HOOD(Group.EXTERIOR, 2, false),
    FENDERS(Group.EXTERIOR, 4, false),
    WINDSHIELD(Group.EXTERIOR, 2, false),
    DOOR(Group.EXTERIOR, 2, false),
    ROOF(Group.EXTERIOR, 4, false),
    SKIRTS(Group.EXTERIOR, 2, false),
    CAGE(Group.EXTERIOR, 4, false),
    REAR(Group.EXTERIOR, 4, false),
    TAILLIGHTS(Group.EXTERIOR, 2, false),
    REAR_BUMPER(Group.EXTERIOR, 3, false),
    SPOILER(Group.EXTERIOR, 2, false),
    MIRRORS(Group.EXTERIOR, 2, false),
    ROOF_EXTRA(Group.EXTERIOR, 2, false),
    SEATS(Group.INTERIOR, 4, false),
    STEERING_WHEEL(Group.INTERIOR, 1, false),
    DASHBOARD(Group.INTERIOR, 2, false),
    // What plays the radio: see SoundSystem.
    SPEAKERS(Group.INTERIOR, 2, false),
    SUBWOOFER(Group.INTERIOR, 3, false),
    AMPLIFIER(Group.INTERIOR, 2, false),
    UNDERGLOW(Group.EXTERIOR, 2, false),
    EXHAUST_TIPS(Group.EXTERIOR, 1, false),
    /** A motorcycle's foot pegs, with its pedals, and what it leans on when it's parked. */
    PEGS(Group.MECHANICAL, 2, false),
    KICKSTAND(Group.MECHANICAL, 1, false),
    // What an engine's built from, on a stand. (Its block's an ENGINE, like the ones that come in one piece.)
    CRANKSHAFT(Group.ENGINE, 4, true),
    RODS(Group.ENGINE, 2, true),
    PISTONS(Group.ENGINE, 4, true),
    OIL_PAN(Group.ENGINE, 3, true),
    /** Held down by the heads, not by bolts of its own. */
    GASKETS(Group.ENGINE, 0, true),
    HEADS(Group.ENGINE, 6, true),
    CAMSHAFT(Group.ENGINE, 3, true),
    VALVETRAIN(Group.ENGINE, 2, true),
    TIMING(Group.ENGINE, 2, true),
    FLYWHEEL(Group.ENGINE, 3, true),
    COVERS(Group.ENGINE, 2, false),
    // What goes on a trailer's frame: see TrailerFrame. (Its wheels are the same RIMs and TIREs a car has.)
    COUPLER(Group.TRAILER, 4, false),
    JACK(Group.TRAILER, 3, false),
    AXLE(Group.TRAILER, 4, true),
    TRAILER_BRAKES(Group.TRAILER, 2, true),
    TRAILER_FENDERS(Group.TRAILER, 2, false),
    DECK(Group.TRAILER, 6, false),
    SIDES(Group.TRAILER, 6, false),
    GATE(Group.TRAILER, 2, false),
    TRAILER_TOP(Group.TRAILER, 4, false),
    TONGUE(Group.TRAILER, 3, false),
    TRAILER_LIGHTS(Group.TRAILER, 2, false),
    // What a truck can be put to work with: see the addon package.
    WINCH(Group.ADDONS, 4, true),
    PLOW(Group.ADDONS, 4, false),
    TOW_GEAR(Group.ADDONS, 4, false),
    LIGHT_BAR(Group.ADDONS, 2, false),
    /** What makes a car's doors open some other way. */
    DOOR_HINGES(Group.EXTERIOR, 2, false),
    // And what makes it a wild one: see the wild package. (A track's pinned together, end to end.)
    ROLLERS(Group.WILD, 6, true),
    TRACK(Group.WILD, 2, false),
    HULL(Group.WILD, 6, false),
    WATER_DRIVE(Group.WILD, 4, true),
    JET(Group.WILD, 4, true),
    // What only goes on big ones: a row of lamps or a sign over the windshield (any car can have that), what's on a semi's frame
    // behind its cab, and the arm a school bus stops the traffic with.
    CAB_LIGHTS(Group.EXTERIOR, 2, false),
    SLEEPER(Group.EXTERIOR, 6, false),
    STOP_ARM(Group.EXTERIOR, 2, false),
    // What there is to wire up, and to wire it with: see the wiring package.
    FUSE_BOX(Group.WIRING, 2, false),
    SWITCH_PANEL(Group.WIRING, 2, false),
    HORN(Group.WIRING, 2, false),
    SMOKE_MAKER(Group.WIRING, 3, false),
    GADGET_LIGHTS(Group.WIRING, 2, false),
    DOOR_OPENERS(Group.WIRING, 2, false),
    BACKUP_CAMERA(Group.WIRING, 2, false),
    // More of what's inside: see the interior package. (What hangs from the mirror is only tied on.)
    SHIFTER(Group.INTERIOR, 2, false),
    GAUGES(Group.INTERIOR, 2, false),
    CHARM(Group.INTERIOR, 0, false),
    /** A rack of pumps and batteries, to throw a car on hydraulics higher: see {@link Stance}. */
    HYDRAULIC_PUMPS(Group.MECHANICAL, 4, false),
    ORNAMENT(Group.EXTERIOR, 1, false),
    // For the weather: see the climate package.
    CLIMATE(Group.INTERIOR, 2, false),
    WIPERS(Group.EXTERIOR, 2, false),
    // What police, firefighters, ambulances and tow trucks work with: see the emergency package.
    SIREN(Group.EMERGENCY, 2, false),
    FIRE_PUMP(Group.EMERGENCY, 6, false),
    WATER_GUN(Group.EMERGENCY, 4, false),
    RESCUE(Group.EMERGENCY, 4, false),
    RADAR(Group.EMERGENCY, 2, false),
    GRAPHICS(Group.EMERGENCY, 1, false),
    // What a battery pack's built up from, what it's charged through, and what drives a hybrid beside its engine: see the electric package.
    PACK_MODULE(Group.ELECTRIC, 2, true),
    PACK_MANAGER(Group.ELECTRIC, 2, true),
    PACK_COOLER(Group.ELECTRIC, 2, true),
    CHARGE_PORT(Group.ELECTRIC, 2, false),
    ASSIST_MOTOR(Group.ELECTRIC, 4, true),
    HYBRID_PACK(Group.ELECTRIC, 4, true),
    GENERATOR(Group.ELECTRIC, 4, true),
    // And an electric motor, on a stand. (Its housing's an ENGINE, as an engine's block is.)
    STATOR(Group.ENGINE, 4, true),
    ROTOR(Group.ENGINE, 2, true),
    INVERTER(Group.ENGINE, 3, true),
    MOTOR_COOLING(Group.ENGINE, 2, true),
    // What makes a home of a van, or a shop: see the home package.
    BED(Group.CAMPER, 4, false),
    KITCHEN(Group.CAMPER, 4, false),
    CUPBOARDS(Group.CAMPER, 4, false),
    NOOK(Group.CAMPER, 4, false),
    COUNTER(Group.CAMPER, 4, false),
    MENU_BOARD(Group.CAMPER, 2, false),
    AWNING(Group.CAMPER, 2, false),
    // What a gearbox, a driveline and an axle are built from, on the same stand an engine is: see the gears package. (Their cases are a
    // TRANSMISSION, a DRIVETRAIN and a DIFFERENTIAL, like the ones that come in one piece.)
    GEAR_BEARINGS(Group.GEARS, 2, true),
    GEAR_SHAFTS(Group.GEARS, 2, true),
    GEAR_PAIR(Group.GEARS, 1, true),
    SYNCHROS(Group.GEARS, 1, true),
    GEAR_COVER(Group.GEARS, 4, false),
    CLUTCH(Group.GEARS, 1, true),
    PRESSURE_PLATE(Group.GEARS, 3, true),
    PROP_SHAFT(Group.GEARS, 4, true),
    JOINTS(Group.GEARS, 2, true),
    TRANSFER_CASE(Group.GEARS, 4, true),
    CARRIER(Group.GEARS, 2, true),
    RING_PINION(Group.GEARS, 4, true),
    AXLE_SHAFTS(Group.GEARS, 2, true),
    DIFF_COVER(Group.GEARS, 4, false),
    /** What runs an engine by the maps in it: see the tune package. */
    ENGINE_COMPUTER(Group.WIRING, 2, false),
    // What keeps it from being stolen, and the screen on its dash: see the security and dash packages.
    ALARM(Group.SECURITY, 2, false),
    IMMOBILIZER(Group.SECURITY, 2, false),
    REMOTE_START(Group.SECURITY, 2, false),
    DOOR_LOCKS(Group.SECURITY, 4, false),
    DASHCAM(Group.SECURITY, 1, false),
    DASH_SCREEN(Group.WIRING, 2, false),
    // What a crash is survived with: see the crash package.
    BELTS(Group.INTERIOR, 4, false),
    AIRBAGS(Group.INTERIOR, 2, false),
    // What a car takes on a long trip: see the expedition package. (Its tents are things for the roof like any other.)
    SNORKEL(Group.EXPEDITION, 3, false),
    CAN_RACK(Group.EXPEDITION, 4, false),
    WATER_TANK(Group.EXPEDITION, 4, false),
    DRAWERS(Group.EXPEDITION, 4, false),
    // What only a tractor or a combine has: see the farm package. (Its blade, its loader and a combine's header are PLOWs, and its hitch is TOW_GEAR.)
    BELLY(Group.FARM_TOOLS, 4, false),
    BAGGER(Group.FARM_TOOLS, 2, false),
    THRESHER(Group.FARM_TOOLS, 6, true),
    GRAIN_TANK(Group.FARM_TOOLS, 4, false),
    AUGER(Group.FARM_TOOLS, 4, false),
    STRAW_GEAR(Group.FARM_TOOLS, 3, false),
    GUIDANCE(Group.FARM_TOOLS, 1, false),
    // And what goes on the frames they pull and carry, that nothing else on wheels has.
    TOOL(Group.IMPLEMENT, 6, true),
    HOPPER(Group.IMPLEMENT, 4, false),
    WINGS(Group.IMPLEMENT, 6, false),
    FINISHER(Group.IMPLEMENT, 4, false),
    // For suspension that comes without: a pair of each for one end of the car. See the setup package.
    SPRINGS(Group.MECHANICAL, 2, true),
    SHOCKS(Group.MECHANICAL, 2, true),
    // What helps with the driving, or does it: see the assist package.
    CRUISE_CONTROL(Group.ASSISTS, 2, false),
    LANE_CAMERA(Group.ASSISTS, 1, false),
    PARK_ASSIST(Group.ASSISTS, 2, false),
    SUMMON(Group.ASSISTS, 2, false),
    /** What shares the stopping out between the front brakes and the back ones: see {@link com.reiko.cars.brakes.Stopping}. */
    BRAKE_BALANCE(Group.MECHANICAL, 2, false),
    // What a turbo's built up from, on the same stand an engine is; and what there is between one and the engine, on the car. See the turbo
    // package. (Its core's a BOOST, like the turbos that come in one piece.)
    TURBO_BEARINGS(Group.TURBO, 2, true),
    TURBINE_WHEEL(Group.TURBO, 1, true),
    COMPRESSOR_WHEEL(Group.TURBO, 1, true),
    TURBINE_HOUSING(Group.TURBO, 4, true),
    COMPRESSOR_COVER(Group.TURBO, 4, false),
    WASTEGATE(Group.TURBO, 2, true),
    CHARGE_PIPES(Group.TURBO, 4, false),
    INTERCOOLER(Group.TURBO, 4, true),
    BLOW_OFF(Group.TURBO, 2, false),
    // What a truck fixes other cars with: see the workshop package.
    CRANE(Group.WORKSHOP, 6, false),
    PARTS_DRAWERS(Group.WORKSHOP, 4, false),
    WORKBENCH(Group.WORKSHOP, 4, false),
    SHOP_POWER(Group.WORKSHOP, 4, false),
    FLUIDS(Group.WORKSHOP, 4, false),
    WORK_LIGHT(Group.WORKSHOP, 2, false),
    // What a supercharger's built up from, on the same stand again; and what turns one, on the car: a pulley on the end of the engine's crankshaft, one on the
    // blower, and a belt round them both. See the blower package. (Its case is a BOOST too.)
    BLOWER_BEARINGS(Group.BLOWER, 2, true),
    BLOWER_ROTORS(Group.BLOWER, 2, true),
    BLOWER_GEARS(Group.BLOWER, 2, true),
    BLOWER_NOSE(Group.BLOWER, 4, true),
    BLOWER_BASE(Group.BLOWER, 4, true),
    BLOWER_BYPASS(Group.BLOWER, 2, false),
    CRANK_PULLEY(Group.BLOWER, 3, false),
    BLOWER_PULLEY(Group.BLOWER, 3, false),
    /** (What's done up on that is its tensioner.) */
    BLOWER_BELT(Group.BLOWER, 1, false),
    // What a carburetor, a fuel injection or a fuel pump's built up from, on the same stand an engine is; and what there is between the tank and the engine, on the
    // car. See the fuel package. (Their bodies are an INTAKE and a PUMP, like the ones that come in one piece, and tanks made to size are a TANK.)
    THROATS(Group.FUEL, 2, true),
    FLOAT_BOWL(Group.FUEL, 2, true),
    JETS(Group.FUEL, 1, true),
    SQUIRTER(Group.FUEL, 1, true),
    AIR_HORNS(Group.FUEL, 2, false),
    THROTTLE(Group.FUEL, 4, true),
    INJECTORS(Group.FUEL, 1, true),
    FUEL_RAIL(Group.FUEL, 2, true),
    REGULATOR(Group.FUEL, 2, true),
    PUMP_ROTOR(Group.FUEL, 1, true),
    PUMP_MOTOR(Group.FUEL, 2, true),
    STRAINER(Group.FUEL, 1, true),
    FUEL_LINES(Group.FUEL, 4, false),
    /** An axle more than the two a car comes with: see the axles package. */
    EXTRA_AXLE(Group.MECHANICAL, 4, true),
    // Pipes that are bent and welded by hand, from the engine to the exhaust: see the headers package.
    HEADERS(Group.MECHANICAL, 4, true),
    /** What a motorcycle engine's pistons go up and down in, one for each, bolted to its case: a car's are holes in the block. */
    BARRELS(Group.ENGINE, 4, true),
    // What goes in a bottle of nitrous that's been made by hand, and in what sprays it, on the same stand an engine is built on; and on the car, the lines between
    // them, up to three stages, what fires those, and what clears the lines. See the nitrous package. (The bottles are a NITROUS, like the kits.)
    BOTTLE_VALVE(Group.NITROUS, 1, false),
    SIPHON(Group.NITROUS, 1, false),
    BOTTLE_WARMER(Group.NITROUS, 2, false),
    NITROUS_LINES(Group.NITROUS, 4, false),
    NITROUS_STAGE(Group.NITROUS, 2, false),
    NITROUS_SOLENOID(Group.NITROUS, 2, false),
    STAGE_FUEL_SOLENOID(Group.NITROUS, 2, false),
    STAGE_JETS(Group.NITROUS, 1, false),
    NITROUS_CONTROLLER(Group.NITROUS, 2, false),
    PURGE(Group.NITROUS, 2, false),
    // What a radiator's built up from, round its core, and a water pump, in its body, on the same stand an engine is; and what goes between those and the engine, on the
    // car. See the cooling package. (A core's a RADIATOR, like the ones that come in one piece.)
    FAN(Group.COOLING, 4, true),
    SHROUD(Group.COOLING, 4, false),
    RADIATOR_CAP(Group.COOLING, 1, false),
    OVERFLOW(Group.COOLING, 2, false),
    WATER_PUMP(Group.COOLING, 4, true),
    IMPELLER(Group.COOLING, 1, true),
    THERMOSTAT(Group.COOLING, 2, false),
    /** (What's done up on those is their clamps.) */
    COOLANT_HOSES(Group.COOLING, 4, false),
    OIL_COOLER(Group.COOLING, 4, true),
    /** One shaped by hand, instead of the one a rear came with. */
    TRUNK_LID(Group.EXTERIOR, 2, false);

    /** The Parts Bench's pages. */
    public enum Group {
        FRAMES, MECHANICAL, ENGINE, WHEELS, EXTERIOR, INTERIOR, TRAILER, ADDONS, WILD, WIRING, ELECTRIC, CAMPER, SECURITY,
        /** A motorcycle's parts, all but its body, and what goes on that: they're kept apart from the cars'. */
        BIKE, BIKE_BODY,
        /** And the same for off-road toys, which share some of those. */
        TOY, TOY_WHEELS, TOY_BODY,
        /** And what makes one a police car, a fire engine, an ambulance or a tow truck, whichever other page it'd be on. */
        EMERGENCY,
        /** What gets an engine's power to the wheels, when it's built up by hand. */
        GEARS,
        /** What's for long trips, and tents for the roof. */
        EXPEDITION,
        /** What moves a tractor or a combine; what's round its driver; what it works with; and what goes on what it pulls. */
        FARM, FARM_BODY, FARM_TOOLS, IMPLEMENT,
        /** What helps with the driving: holding a speed, keeping to a lane, parking, and coming when it's called. */
        ASSISTS,
        /** Turbos that are built up by hand, and the way from one to the engine. */
        TURBO,
        /** What makes a truck a workshop on wheels: the bodies it's built on, and all that goes on those. */
        WORKSHOP,
        /** Superchargers that are built up by hand, and the pulleys and belts that turn them. */
        BLOWER,
        /** Carburetors, fuel injection, pumps and tanks that are built by hand, and the lines between them. */
        FUEL,
        /** Nitrous that's built by hand: bottles, lines, stages, and what fires them. */
        NITROUS,
        /** Radiators and water pumps that are built up by hand, with their fans, and the hoses and oil coolers that go with them. */
        COOLING;

        public Component displayName() {
            return Component.translatable("part_group.reikocars." + name().toLowerCase(Locale.ROOT));
        }
    }

    public final Group group;
    /** How many bolts hold it on. */
    public final int bolts;
    /** Whether it comes in grades, from junk to race. */
    public final boolean graded;

    PartKind(Group group, int bolts, boolean graded) {
        this.group = group;
        this.bolts = bolts;
        this.graded = graded;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** "Engines", "Front Bumpers". */
    public Component displayName() {
        return Component.translatable("part_kind.reikocars." + id());
    }

    /** What a motorcycle's parts of this kind are called: "Handlebars", for its steering wheels. */
    public Component bikeName() {
        return Component.translatable("part_kind.reikocars." + (this == PEGS || this == KICKSTAND ? "" : "bike_") + id());
    }

    /** And an off-road toy's: "Skid Frames", for its rollers. */
    public Component toyName() {
        return Component.translatable("part_kind.reikocars.toy_" + id());
    }

    /** What a tractor's parts of this kind are called: "Noses", for its front ends. */
    public Component farmName() {
        return Component.translatable("part_kind.reikocars." + (group == Group.FARM_TOOLS || group == Group.IMPLEMENT ? "" : "farm_") + id());
    }

    /** Whether it goes inside something that's built up by hand on an Engine Stand, but isn't an engine: a gearbox, a driveline, an axle, a turbo, a supercharger, a carburetor, a pump, a bottle, a nozzle or a radiator. */
    public boolean goesInCase() {
        return group == Group.GEARS || group == Group.COOLING && this != WATER_PUMP && this != COOLANT_HOSES && this != OIL_COOLER || group == Group.FUEL && this != FUEL_LINES || group == Group.TURBO && this != CHARGE_PIPES && this != INTERCOOLER && this != BLOW_OFF
                || group == Group.BLOWER && this != CRANK_PULLEY && this != BLOWER_PULLEY && this != BLOWER_BELT
                || group == Group.NITROUS && this != NITROUS_LINES && this != NITROUS_STAGE && this != NITROUS_CONTROLLER && this != PURGE;
    }

    /** Whether it's made of metal, and rusts; the rest only gets grimy. */
    public boolean isMetal() {
        return this != TIRE && this != SEATS && this != STEERING_WHEEL && this != DASHBOARD && this != WINDSHIELD && this != UNDERGLOW
                && this != DECK && this != TRAILER_TOP && this != SPEAKERS && this != SUBWOOFER && this != AMPLIFIER
                && this != FUSE_BOX && this != SWITCH_PANEL && this != BACKUP_CAMERA
                && this != SHIFTER && this != GAUGES && this != CHARM && this != CLIMATE && this != WIPERS && this != RADAR && this != GRAPHICS && this != PACK_MANAGER && this != CHARGE_PORT
                && this != BED && this != CUPBOARDS && this != NOOK && this != MENU_BOARD && this != AWNING && this != ENGINE_COMPUTER && this != BELTS && this != AIRBAGS
                && this != ALARM && this != IMMOBILIZER && this != REMOTE_START && this != DASHCAM && this != DASH_SCREEN
                && this != SNORKEL && this != WATER_TANK && this != DRAWERS
                && this != GUIDANCE && this != BAGGER && this != WORK_LIGHT && this != BLOWER_BELT && this != BOTTLE_WARMER && this != NITROUS_CONTROLLER && group != Group.ASSISTS;
    }

    static PartKind byId(String id) {
        return valueOf(id.toUpperCase(Locale.ROOT));
    }
}
