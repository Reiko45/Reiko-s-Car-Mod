package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ReikoCars.MODID);

    /** A seamless loop; its pitch rises with the car's speed. */
    public static final Supplier<SoundEvent> ENGINE = register("car.engine");
    public static final Supplier<SoundEvent> ENGINE_START = register("car.engine_start");
    public static final Supplier<SoundEvent> HORN = register("car.horn");
    public static final Supplier<SoundEvent> LOCK = register("car.lock");
    public static final Supplier<SoundEvent> PUMP = register("gas_pump.pump");
    /** Worn brakes grinding. */
    public static final Supplier<SoundEvent> BRAKE_SQUEAL = register("car.brake_squeal");
    /** The engine sputtering out when a part gives up. */
    public static final Supplier<SoundEvent> BREAKDOWN = register("car.breakdown");
    /** Spanners at work, as parts go on at a repair bench. */
    public static final Supplier<SoundEvent> REPAIR = register("repair_bench.repair");
    /** A police car's or ambulance's siren: a wail, looped. */
    public static final Supplier<SoundEvent> SIREN = register("car.siren");
    /** A fire truck's siren: a mechanical wail rising and falling, looped. */
    public static final Supplier<SoundEvent> FIRE_SIREN = register("car.fire_siren");
    /** The fire hose spraying: rushing water, looped. */
    public static final Supplier<SoundEvent> HOSE_SPRAY = register("fire_hose.spray");
    /** A spray gun: one short hiss. A Paint Booth's are the same, one after another. */
    public static final Supplier<SoundEvent> SPRAY = register("spray_gun.spray");
    /** A grinder on metal, and a welder's arc, looped; and two halves of cars coming together. */
    public static final Supplier<SoundEvent> GRIND = register("angle_grinder.grind");
    public static final Supplier<SoundEvent> ARC = register("welder.arc");
    public static final Supplier<SoundEvent> HALVES_MEET = register("welder.halves_meet");
    /** A body hammer on a panel, and filler going on; and a sanding block on that, looped. */
    public static final Supplier<SoundEvent> BODY_HAMMER = register("body_hammer.hit");
    public static final Supplier<SoundEvent> FILLER_SPREAD = register("body_filler.spread");
    public static final Supplier<SoundEvent> SANDING = register("sanding_block.sand");
    /** Servicing: a ratchet turning, oil going in and running out, a belt that slips (looped) and one that snaps, brakes with no pads left in them (looped). */
    public static final Supplier<SoundEvent> RATCHET = register("service.ratchet");
    public static final Supplier<SoundEvent> OIL_POUR = register("service.oil_pour");
    public static final Supplier<SoundEvent> OIL_DRAIN = register("service.oil_drain");
    public static final Supplier<SoundEvent> BELT_SQUEAL = register("service.belt_squeal");
    public static final Supplier<SoundEvent> BELT_SNAP = register("service.belt_snap");
    public static final Supplier<SoundEvent> BRAKE_GRIND = register("service.brake_grind");
    /** A scan tool, working, and with what it's found; and a check engine light coming on. */
    public static final Supplier<SoundEvent> SCANNER_BEEP = register("service.scanner_beep");
    public static final Supplier<SoundEvent> SCANNER_GOOD = register("service.scanner_good");
    public static final Supplier<SoundEvent> SCANNER_BAD = register("service.scanner_bad");
    public static final Supplier<SoundEvent> CHECK_ENGINE = register("service.check_engine");
    /** The ice cream truck's jingle (Greensleeves). */
    public static final Supplier<SoundEvent> ICE_CREAM_JINGLE = register("car.ice_cream_jingle");
    /** The dump truck's bed going up or down. */
    public static final Supplier<SoundEvent> HYDRAULIC = register("car.hydraulic");
    /** The garbage truck's packer crushing a load. */
    public static final Supplier<SoundEvent> COMPACTOR = register("car.compactor");
    /** A Gear Cutter taking the metal out from between two teeth, and the next two. */
    public static final Supplier<SoundEvent> GEAR_CUT = register("gear_cutter.cut");
    /** A turbo that's been built by hand: its whistle, looped; what's heard when the driver lets go, by what there is to let the air out; and it going wrong. */
    public static final Supplier<SoundEvent> TURBO_WHINE = register("turbo.whine");
    public static final Supplier<SoundEvent> TURBO_FLUTTER = register("turbo.flutter");
    public static final Supplier<SoundEvent> TURBO_RECIRCULATE = register("turbo.recirculate");
    public static final Supplier<SoundEvent> TURBO_BLOW_OFF = register("turbo.blow_off");
    public static final Supplier<SoundEvent> TURBO_BANG = register("turbo.bang");
    public static final Supplier<SoundEvent> TURBO_PIPE_OFF = register("turbo.pipe_off");
    public static final Supplier<SoundEvent> TURBO_BURST = register("turbo.burst");
    /** A Fuel Bench boring something to size, welding up a tank and turning a small screw; injectors ticking away into their tubes; and a bubble. */
    public static final Supplier<SoundEvent> FUEL_BENCH_BORE = register("fuel_bench.bore");
    public static final Supplier<SoundEvent> FUEL_BENCH_WELD = register("fuel_bench.weld");
    public static final Supplier<SoundEvent> FUEL_BENCH_SCREW = register("fuel_bench.screw");
    public static final Supplier<SoundEvent> FUEL_BENCH_SPRAY = register("fuel_bench.spray");
    public static final Supplier<SoundEvent> FUEL_BENCH_DAB = register("fuel_bench.dab");
    /** A Cooling Bench cutting something to size, a hammer on a fan's blades, and solder running into a seam; a radiator's fan with a motor, looped; and a coolant hose bursting. */
    public static final Supplier<SoundEvent> COOLING_BENCH_CUT = register("cooling_bench.cut");
    public static final Supplier<SoundEvent> COOLING_BENCH_BEND = register("cooling_bench.bend");
    public static final Supplier<SoundEvent> COOLING_BENCH_SOLDER = register("cooling_bench.solder");
    public static final Supplier<SoundEvent> COOLING_FAN = register("cooling.fan");
    public static final Supplier<SoundEvent> COOLING_BURST = register("cooling.burst");
    /** An engine that stumbles over what its carburetor gives it, and one that isn't getting any; and an electric fuel pump, looped. */
    public static final Supplier<SoundEvent> FUEL_COUGH = register("fuel.cough");
    public static final Supplier<SoundEvent> FUEL_STARVES = register("fuel.starves");
    public static final Supplier<SoundEvent> FUEL_PUMP = register("fuel.pump");
    /** A Nitrous Bench rolling a bottle, a stroke of its test pump, and a disc that's had too much; a solenoid, nitrous going in, and a purge; an engine choking on it; and a bottle or a line letting go. */
    public static final Supplier<SoundEvent> NITROUS_BENCH_ROLL = register("nitrous_bench.roll");
    public static final Supplier<SoundEvent> NITROUS_BENCH_PUMP = register("nitrous_bench.pump");
    public static final Supplier<SoundEvent> NITROUS_SOLENOID = register("nitrous.solenoid");
    public static final Supplier<SoundEvent> NITROUS_SPRAY = register("nitrous.spray");
    public static final Supplier<SoundEvent> NITROUS_PURGE = register("nitrous.purge");
    public static final Supplier<SoundEvent> NITROUS_BACKFIRE = register("nitrous.backfire");
    public static final Supplier<SoundEvent> NITROUS_BURST = register("nitrous.burst");
    /** A Turbo Bench cutting something to size, and a touch of its grinder. */
    public static final Supplier<SoundEvent> TURBO_BENCH_CUT = register("turbo_bench.cut");
    public static final Supplier<SoundEvent> TURBO_BENCH_GRIND = register("turbo_bench.grind");
    /** A supercharger's belt slipping, and letting go; its clutch; its rotors touching, and seizing; an engine coughing up through it; and making a pair of rotors. */
    public static final Supplier<SoundEvent> BLOWER_SQUEAL = register("blower.squeal");
    public static final Supplier<SoundEvent> BLOWER_BELT_SNAP = register("blower.belt_snap");
    public static final Supplier<SoundEvent> BLOWER_CLUTCH = register("blower.clutch");
    public static final Supplier<SoundEvent> BLOWER_SCRAPE = register("blower.scrape");
    public static final Supplier<SoundEvent> BLOWER_SEIZE = register("blower.seize");
    public static final Supplier<SoundEvent> BLOWER_BACKFIRE = register("blower.backfire");
    public static final Supplier<SoundEvent> BLOWER_BENCH_CUT = register("blower_bench.cut");
    public static final Supplier<SoundEvent> BLOWER_BENCH_TURN = register("blower_bench.turn");
    /** A lathe or milling machine running, and the noise of it cutting metal, looped. */
    public static final Supplier<SoundEvent> MACHINE_RUN = register("machine.run");
    public static final Supplier<SoundEvent> MACHINE_CUT = register("machine.cut");
    /** A Sheet Metal Bench's: metal between two wheels, cut, and pressed. */
    public static final Supplier<SoundEvent> SHEET_ROLL = register("sheet.roll");
    public static final Supplier<SoundEvent> SHEET_SNIP = register("sheet.snip");
    public static final Supplier<SoundEvent> SHEET_PRESS = register("sheet.press");
    public static final Supplier<SoundEvent> SIGNAL_TICK = register("car.signal_tick");
    public static final Supplier<SoundEvent> SIGNAL_TOCK = register("car.signal_tock");
    public static final Supplier<SoundEvent> ALARM = register("car.alarm");
    /** An electric car's motor: a whine, looped, rising with speed. */
    public static final Supplier<SoundEvent> ELECTRIC_MOTOR = register("car.electric_motor");
    /** An electric car's chime as it comes on, where a fuel car's starter would turn. */
    public static final Supplier<SoundEvent> EV_READY = register("car.ev_ready");
    /** A charging station's connector going in and the power coming up. */
    public static final Supplier<SoundEvent> CHARGE = register("charging_station.charge");

    /** A gear going in, and one that won't: teeth on teeth. */
    public static final Supplier<SoundEvent> GEAR_SHIFT = register("car.gear_shift");
    public static final Supplier<SoundEvent> GEAR_GRIND = register("car.gear_grind");
    /** An engine shuddering to a stop, and one being turned a great deal too fast. */
    /** Something in a gearbox or an axle lets go; and an engine knocking. */
    public static final Supplier<SoundEvent> GEAR_STRIP = register("car.gear_strip");
    public static final Supplier<SoundEvent> KNOCK = register("car.knock");
    public static final Supplier<SoundEvent> STALL = register("car.stall");
    public static final Supplier<SoundEvent> OVER_REV = register("car.over_rev");
    /** Air going into a suspension's bags, or out of them; and a hydraulic pump running, and throwing a car in the air. */
    public static final Supplier<SoundEvent> AIR_UP = register("car.air_up");
    public static final Supplier<SoundEvent> AIR_OUT = register("car.air_out");
    public static final Supplier<SoundEvent> PUMP_UP = register("car.pump_up");
    public static final Supplier<SoundEvent> HOP = register("car.hop");
    /** A car's roof folding up under something heavy. */
    public static final Supplier<SoundEvent> CRUNCH = register("car.crunch");
    /** Tank tracks, looped, faster with speed; and water rushing by a car that's afloat. */
    public static final Supplier<SoundEvent> TRACKS = register("car.tracks");
    public static final Supplier<SoundEvent> WASH = register("car.wash");
    /** A jet lighting; its whine and its roar, each looped; and a pulse jet's buzz. */
    public static final Supplier<SoundEvent> JET_LIGHT = register("car.jet_light");
    public static final Supplier<SoundEvent> JET_WHINE = register("car.jet_whine");
    public static final Supplier<SoundEvent> JET_ROAR = register("car.jet_roar");
    public static final Supplier<SoundEvent> JET_PULSE = register("car.jet_pulse");
    public static final Supplier<SoundEvent> DOOR_OPEN = register("car.door_open");
    public static final Supplier<SoundEvent> DOOR_SHUT = register("car.door_shut");
    public static final Supplier<SoundEvent> SERVO = register("car.servo");
    public static final Supplier<SoundEvent> TOP_MOTOR = register("car.top_motor");

    // What's wired up in a custom car: see the wiring package, and client.wiring for the ones that go on for as long as there's current.
    public static final Supplier<SoundEvent> HORN_TWIN = register("car.horn_twin");
    public static final Supplier<SoundEvent> HORN_AOOGA = register("car.horn_aooga");
    public static final Supplier<SoundEvent> HORN_MUSICAL = register("car.horn_musical");
    public static final Supplier<SoundEvent> HORN_AIR = register("car.horn_air");
    public static final Supplier<SoundEvent> HORN_TRAIN = register("car.horn_train");
    /** One blast of either, for the trumpets on a big rig's roof. */
    public static final Supplier<SoundEvent> HORN_AIR_BLAST = register("car.horn_air_blast");
    public static final Supplier<SoundEvent> HORN_TRAIN_BLAST = register("car.horn_train_blast");
    public static final Supplier<SoundEvent> BACKUP_BEEP = register("car.backup_beep");
    /** What a parking sensor says, over and over, faster the closer it is to something. */
    public static final Supplier<SoundEvent> SENSOR_BEEP = register("car.sensor_beep");
    public static final Supplier<SoundEvent> SMOKE_HISS = register("car.smoke_hiss");
    public static final Supplier<SoundEvent> BUBBLE_POPS = register("car.bubble_pops");
    public static final Supplier<SoundEvent> SWITCH_CLICK = register("car.switch_click");
    public static final Supplier<SoundEvent> SWITCH_BEEP = register("car.switch_beep");
    public static final Supplier<SoundEvent> FUSE_BLOW = register("car.fuse_blow");
    public static final Supplier<SoundEvent> FUSE_IN = register("car.fuse_in");
    public static final Supplier<SoundEvent> BREAKER_TRIP = register("car.breaker_trip");
    public static final Supplier<SoundEvent> WIRE_JOIN = register("car.wire_join");
    public static final Supplier<SoundEvent> DOOR_POP = register("car.door_pop");

    // What police cars, fire engines and ambulances somebody's built sound like: the sirens' tunes, looped, and the rest.
    public static final Supplier<SoundEvent> SIREN_WAIL = register("car.siren_wail");
    public static final Supplier<SoundEvent> SIREN_YELP = register("car.siren_yelp");
    public static final Supplier<SoundEvent> SIREN_PHASER = register("car.siren_phaser");
    public static final Supplier<SoundEvent> SIREN_HI_LO = register("car.siren_hi_lo");
    public static final Supplier<SoundEvent> SIREN_HI_LO_QUICK = register("car.siren_hi_lo_quick");
    public static final Supplier<SoundEvent> SIREN_GROWL = register("car.siren_growl");
    public static final Supplier<SoundEvent> SIREN_CRANK = register("car.siren_crank");
    public static final Supplier<SoundEvent> SIREN_RUMBLE = register("car.siren_rumble");
    public static final Supplier<SoundEvent> RADAR_BEEP = register("car.radar_beep");
    public static final Supplier<SoundEvent> PLATE_ALERT = register("car.plate_alert");
    public static final Supplier<SoundEvent> MONITOR_BEEP = register("car.monitor_beep");
    public static final Supplier<SoundEvent> CELL_SHUT = register("car.cell_shut");
    public static final Supplier<SoundEvent> STRETCHER = register("car.stretcher");
    public static final Supplier<SoundEvent> DECK_MOVE = register("car.deck_move");
    // Its security: an alarm with a siren of its own, a two-way one's key, picking a lock, and what happens under a dash. (tools/sounds/security.py)
    public static final Supplier<SoundEvent> ALARM_SIX = register("car.alarm_six");
    public static final Supplier<SoundEvent> ALARM_CHIRP = register("car.alarm_chirp");
    public static final Supplier<SoundEvent> ALARM_ASKS = register("car.alarm_asks");
    public static final Supplier<SoundEvent> PAGER = register("car.pager");
    public static final Supplier<SoundEvent> PIN_SET = register("car.pin_set");
    public static final Supplier<SoundEvent> PIN_SLIP = register("car.pin_slip");
    public static final Supplier<SoundEvent> STARTER_CRANK = register("car.starter_crank");
    public static final Supplier<SoundEvent> ENGINE_DIES = register("car.engine_dies");
    public static final Supplier<SoundEvent> DASH_CHIME = register("car.dash_chime");
    public static final Supplier<SoundEvent> WIRE_SPARK = register("car.wire_spark");
    // And its dash screen.
    public static final Supplier<SoundEvent> PHONE_RING = register("car.phone_ring");
    public static final Supplier<SoundEvent> PHONE_END = register("car.phone_end");
    public static final Supplier<SoundEvent> PHONE_UP = register("car.phone_up");
    public static final Supplier<SoundEvent> SCREEN_TAP = register("car.screen_tap");
    public static final Supplier<SoundEvent> DASHCAM_SAVES = register("car.dashcam_saves");

    // What its driver assists say. (tools/sounds/assist.py)
    public static final Supplier<SoundEvent> ASSIST_ON = register("car.assist_on");
    public static final Supplier<SoundEvent> ASSIST_OFF = register("car.assist_off");
    public static final Supplier<SoundEvent> ASSIST_TICK = register("car.assist_tick");
    public static final Supplier<SoundEvent> ASSIST_TAKE_OVER = register("car.assist_take_over");
    public static final Supplier<SoundEvent> ASSIST_BRAKE = register("car.assist_brake");
    public static final Supplier<SoundEvent> LANE_BUZZ = register("car.lane_buzz");
    public static final Supplier<SoundEvent> PARK_FOUND = register("car.park_found");
    public static final Supplier<SoundEvent> SUMMON_THERE = register("car.summon_there");

    /** Crashes: glass going, metal folding, and what keeps the people in it whole. */
    public static final Supplier<SoundEvent> GLASS_BURST = register("crash.glass_burst");
    public static final Supplier<SoundEvent> GLASS_CRACK = register("crash.glass_crack");
    public static final Supplier<SoundEvent> CRUMPLE_LIGHT = register("crash.crumple_light");
    public static final Supplier<SoundEvent> CRUMPLE_HEAVY = register("crash.crumple_heavy");
    public static final Supplier<SoundEvent> AIRBAG = register("crash.airbag");
    public static final Supplier<SoundEvent> BELT_CLICK = register("crash.belt_click");
    public static final Supplier<SoundEvent> BELT_OFF = register("crash.belt_off");
    public static final Supplier<SoundEvent> BELT_CHIME = register("crash.belt_chime");

    // Tools working a field: earth turning over, seed running down, grass and corn being cut, hay being packed; and a bale coming down.
    public static final Supplier<SoundEvent> FIELD_SOIL = register("farm.soil");
    public static final Supplier<SoundEvent> FIELD_SOW = register("farm.sow");
    public static final Supplier<SoundEvent> FIELD_MOW = register("farm.mow");
    public static final Supplier<SoundEvent> FIELD_BALE = register("farm.bale");
    public static final Supplier<SoundEvent> FIELD_HARVEST = register("farm.harvest");
    public static final Supplier<SoundEvent> BALE_DROP = register("farm.bale_drop");

    /** Tires sliding on a road: a howl, looped, louder and higher the harder they slide. */
    // Shining: a buffing wheel, a plating tank and a graver while they're at it, a polisher, clay, a cloth, and a coating that's ready.
    public static final Supplier<SoundEvent> PLATING_BUFF = register("plating.buff");
    public static final Supplier<SoundEvent> PLATING_BATH = register("plating.bath");
    public static final Supplier<SoundEvent> PLATING_GRAVE = register("plating.grave");
    public static final Supplier<SoundEvent> CARE_POLISHER = register("care.polisher");
    public static final Supplier<SoundEvent> CARE_CLAY = register("care.clay");
    public static final Supplier<SoundEvent> CARE_CLOTH = register("care.cloth");
    public static final Supplier<SoundEvent> CARE_READY = register("care.ready");

    // Cloth and resin: a roller over wet cloth, an autoclave under pressure and letting it go, a part coming out of its mold, its edges being cut; and one cracking.
    public static final Supplier<SoundEvent> RESIN_ROLL = register("composite.roll");
    public static final Supplier<SoundEvent> AUTOCLAVE_HUM = register("composite.autoclave");
    public static final Supplier<SoundEvent> AUTOCLAVE_VENT = register("composite.vent");
    public static final Supplier<SoundEvent> PANEL_RELEASE = register("composite.release");
    public static final Supplier<SoundEvent> TRIM_CUT = register("composite.trim");
    public static final Supplier<SoundEvent> PANEL_CRACK = register("composite.crack");

    // Windows and lights: a hole cut, a pane slid in, pressed home, taken hold of and taken out; and what the two benches do while somebody's at them.
    public static final Supplier<SoundEvent> GLASS_CUT = register("glass.cut");
    public static final Supplier<SoundEvent> GLASS_SLIDE = register("glass.slide");
    public static final Supplier<SoundEvent> GLASS_SET = register("glass.set");
    public static final Supplier<SoundEvent> GLASS_SUCK = register("glass.suck");
    public static final Supplier<SoundEvent> GLASS_OUT = register("glass.out");
    public static final Supplier<SoundEvent> GLASS_WHEEL = register("glass.wheel");
    public static final Supplier<SoundEvent> LAMP_SEAL = register("glass.seal");
    public static final Supplier<SoundEvent> LAMP_CLICK = register("glass.click");
    // Making a dashboard: a jigsaw, a plug going home, and one that's in the wrong place.
    public static final Supplier<SoundEvent> DASH_SAW = register("dash.saw");
    public static final Supplier<SoundEvent> DASH_PLUG = register("dash.plug");
    public static final Supplier<SoundEvent> DASH_SPARK = register("dash.spark");
    // A key being cut: the wheel, and the metal it goes into.
    public static final Supplier<SoundEvent> KEY_WHEEL = register("key.wheel");
    // Making a grille, a bumper or a spoiler: a cutting torch, a rivet gun drawing one up, and that letting go; and it all done.
    public static final Supplier<SoundEvent> KIT_CUT = register("kit.cut");
    public static final Supplier<SoundEvent> KIT_GUN = register("kit.gun");
    public static final Supplier<SoundEvent> KIT_RIVET = register("kit.rivet");
    public static final Supplier<SoundEvent> KIT_DONE = register("kit.done");
    // Making brakes: metal coming off on the lathe, a drill and a boring bar going through; the balance clicking round a step; a pedal that shakes; and pads that have had it.
    public static final Supplier<SoundEvent> BRAKE_TURN = register("brakes.turn");
    public static final Supplier<SoundEvent> BRAKE_DRILL = register("brakes.drill");
    public static final Supplier<SoundEvent> BRAKE_BORE = register("brakes.bore");
    public static final Supplier<SoundEvent> BRAKE_CLICK = register("brakes.click");
    public static final Supplier<SoundEvent> BRAKE_SHUDDER = register("brakes.shudder");
    public static final Supplier<SoundEvent> BRAKE_FADE = register("brakes.fade");
    // Making headers: the bender's ratchet as it's pulled, and a pipe let go of; the torch, and burning through.
    public static final Supplier<SoundEvent> HEADER_BEND = register("headers.bend");
    public static final Supplier<SoundEvent> HEADER_CLUNK = register("headers.clunk");
    public static final Supplier<SoundEvent> HEADER_TORCH = register("headers.torch");
    public static final Supplier<SoundEvent> HEADER_BURN = register("headers.burn");
    // Making mufflers: the punch going through, and only hitting the bed; packing rammed home; and the roller on its way round, and creaking.
    public static final Supplier<SoundEvent> MUFFLER_PUNCH = register("mufflers.punch");
    public static final Supplier<SoundEvent> MUFFLER_MISS = register("mufflers.miss");
    public static final Supplier<SoundEvent> MUFFLER_RAM = register("mufflers.ram");
    public static final Supplier<SoundEvent> MUFFLER_ROLL = register("mufflers.roll");
    public static final Supplier<SoundEvent> MUFFLER_CREAK = register("mufflers.creak");
    // Making steering wheels and knobs: a chisel, and a lump coming off; a rag; hide pulled tight; and a stitch.
    public static final Supplier<SoundEvent> GRIP_CARVE = register("grips.carve");
    public static final Supplier<SoundEvent> GRIP_CHIP = register("grips.chip");
    public static final Supplier<SoundEvent> GRIP_RUB = register("grips.rub");
    public static final Supplier<SoundEvent> GRIP_WRAP = register("grips.wrap");
    public static final Supplier<SoundEvent> GRIP_STITCH = register("grips.stitch");
    // Making springs and shocks: wire winding on, and going in the oil; oil poured, a rod worked up and down, and gas going in; one let go of when it's done; a click round; and one that snaps.
    public static final Supplier<SoundEvent> SPRING_WIND = register("springs.wind");
    public static final Supplier<SoundEvent> SPRING_QUENCH = register("springs.quench");
    public static final Supplier<SoundEvent> SPRING_POUR = register("springs.pour");
    public static final Supplier<SoundEvent> SPRING_PUMP = register("springs.pump");
    public static final Supplier<SoundEvent> SPRING_GAS = register("springs.gas");
    public static final Supplier<SoundEvent> SPRING_BOING = register("springs.boing");
    public static final Supplier<SoundEvent> SPRING_CLICK = register("springs.click");
    public static final Supplier<SoundEvent> SPRING_SNAP = register("springs.snap");
    // Somebody making seats of their own.
    public static final Supplier<SoundEvent> SEAT_WELD = register("seats.weld");
    public static final Supplier<SoundEvent> SEAT_GLUE = register("seats.glue");
    public static final Supplier<SoundEvent> SEAT_CARVE = register("seats.carve");
    public static final Supplier<SoundEvent> SEAT_STRETCH = register("seats.stretch");
    public static final Supplier<SoundEvent> SEAT_CLIP = register("seats.clip");
    public static final Supplier<SoundEvent> SEAT_TEAR = register("seats.tear");
    // Somebody making a roll cage: a hydraulic bender's pump, and its tube creaking; a hole saw, and it grabbing; a welding torch; and a tube that's slid home.
    public static final Supplier<SoundEvent> CAGE_PUMP = register("cages.pump");
    public static final Supplier<SoundEvent> CAGE_CREAK = register("cages.creak");
    public static final Supplier<SoundEvent> CAGE_SAW = register("cages.saw");
    public static final Supplier<SoundEvent> CAGE_GRAB = register("cages.grab");
    public static final Supplier<SoundEvent> CAGE_WELD = register("cages.weld");
    public static final Supplier<SoundEvent> CAGE_CLINK = register("cages.clink");
    // Making a motorcycle's fairing, or a saddle for one.
    public static final Supplier<SoundEvent> SKIN_WHEEL = register("bikeparts.wheel");
    public static final Supplier<SoundEvent> SKIN_HEAT = register("bikeparts.heat");
    public static final Supplier<SoundEvent> SADDLE_SEW = register("bikeparts.sew");
    // Building speaker boxes: a jigsaw, glue, a drill, a screw that's home and one that's stripped; a port being cut, and blown over; air getting out, and stopped.
    public static final Supplier<SoundEvent> SPEAKER_SAW = register("speaker.saw");
    public static final Supplier<SoundEvent> SPEAKER_GLUE = register("speaker.glue");
    public static final Supplier<SoundEvent> SPEAKER_DRILL = register("speaker.drill");
    public static final Supplier<SoundEvent> SPEAKER_FLUSH = register("speaker.flush");
    public static final Supplier<SoundEvent> SPEAKER_STRIP = register("speaker.strip");
    public static final Supplier<SoundEvent> SPEAKER_TRIM = register("speaker.trim");
    public static final Supplier<SoundEvent> SPEAKER_TONE = register("speaker.tone");
    public static final Supplier<SoundEvent> SPEAKER_HISS = register("speaker.hiss");
    public static final Supplier<SoundEvent> SPEAKER_STOP = register("speaker.stop");
    // Casting engine blocks: a block knocked out of its sand; the boring bar, cutting and chattering.
    public static final Supplier<SoundEvent> CASTING_SHAKEOUT = register("casting.shakeout");
    public static final Supplier<SoundEvent> CASTING_BORE = register("casting.bore");
    public static final Supplier<SoundEvent> CASTING_CHATTER = register("casting.chatter");
    // Winding motors and making batteries: a crank with wire going on, a magnet that's gone home; foil going on a roll, a cell being filled, and a spot welder.
    public static final Supplier<SoundEvent> HAND_WIND = register("hand.wind");
    public static final Supplier<SoundEvent> HAND_MAGNET = register("hand.magnet");
    public static final Supplier<SoundEvent> HAND_ROLL = register("hand.roll");
    public static final Supplier<SoundEvent> HAND_FILL = register("hand.fill");
    public static final Supplier<SoundEvent> HAND_WELD = register("hand.weld");
    // Making wheels: a burner, metal and steam while they last; a bead going over or popping out, air going in, out, and all at once.
    public static final Supplier<SoundEvent> WHEEL_BURNER = register("wheels.burner");
    public static final Supplier<SoundEvent> WHEEL_POUR = register("wheels.pour");
    public static final Supplier<SoundEvent> WHEEL_STEAM = register("wheels.steam");
    public static final Supplier<SoundEvent> WHEEL_TURN = register("wheels.turn");
    public static final Supplier<SoundEvent> WHEEL_SPIN = register("wheels.spin");
    public static final Supplier<SoundEvent> TIRE_BEAD = register("wheels.bead");
    public static final Supplier<SoundEvent> TIRE_AIR = register("wheels.air");
    public static final Supplier<SoundEvent> TIRE_HISS = register("wheels.hiss");
    public static final Supplier<SoundEvent> TIRE_BURST = register("wheels.burst");
    public static final Supplier<SoundEvent> WEIGHT_CLIP = register("wheels.clip");
    public static final Supplier<SoundEvent> TIRE_SCREECH = register("car.tire_screech");
    // A workshop on the back of a truck.
    public static final Supplier<SoundEvent> SHOP_ENGINE = register("shop.engine");
    public static final Supplier<SoundEvent> SHOP_START = register("shop.start");
    public static final Supplier<SoundEvent> SHOP_WELD = register("shop.weld");
    public static final Supplier<SoundEvent> SHOP_PUMP = register("shop.pump");
    public static final Supplier<SoundEvent> SHOP_REEL = register("shop.reel");
    public static final Supplier<SoundEvent> IMPACT_WRENCH = register("shop.impact");
    public static final Supplier<SoundEvent> CRANE_WINDS = register("shop.crane");

    private ModSounds() {
    }

    static {
        // the radio's tracks: radio.<track>, looked up by name when they play
        for (com.reiko.cars.radio.RadioStation station : com.reiko.cars.radio.RadioStation.values()) {
            for (String track : station.tracks()) {
                register("radio." + track);
            }
        }
    }

    private static Supplier<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ReikoCars.id(name)));
    }
}
