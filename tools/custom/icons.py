"""Draws the custom car parts' inventory pictures from their baked models, the paintwork on a layer of its own for the game to dye.

    python3 tools/custom/icons.py [ids...] [--look OUT.png] [--part 1/4]

Run build.py after it: a part with a painted layer gets a two-layer item model.
"""
import colorsys
import json
import os
import struct
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../models"))
import covers  # noqa: E402
import icons as I  # noqa: E402  (the vehicles' icons: the same size, outline and contrast)
import view  # noqa: E402

import partslist as P  # noqa: E402

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars/")
OUT = RES + "textures/item/part/"
BONES = ["body", "trim", "lights", "signal_l", "signal_r", "up_paint", "up_trim", "up_lights", "glow", "move", "move_paint",
         "leaf_paint", "leaf_trim", "leaf_lights", "tip_paint", "tip_trim", "up_leaf_paint", "up_leaf_trim", "up_leaf_lights"]
# Which of a part's sizes is drawn, and from where (round, then up): most from the front left, what's at the back from there.
SIZES = ["one", "screen", "back", "c", "floor", "pod", "m15", "m27", "m27f", "m16", "midsize_frame", "m", "5", "small_trailer_frame", "small_trailer_frame_1", "gooseneck_trailer_frame", "x55", "cafe_frame", "engine_vtwin", "l31", "h68", "b30", "l38x", "b61", "l22",
         "quad_frame", "sled_frame", "beach_buggy_frame", "kart_frame", "q46r", "ski", "s", "l", "big"]
# The motorcycle parts that show better on some other frame or engine than those.
BIKE_SIZES = {"fork": "bobber_frame", "tail_classic": "tourer_frame", "tail_bobbed": "bobber_frame", "tail_stretched": "chopper_frame", "tail_motocross": "motocross_frame",
              "mudguard_classic": "tourer_frame", "mudguard_motocross": "motocross_frame", "fairing": "superbike_frame", "fairing_beak": "adventure_frame",
              "saddle_king": "chopper_frame", "saddle_touring": "tourer_frame", "saddle_motocross": "motocross_frame", "saddle_sport": "superbike_frame",
              "bags": "tourer_frame", "bags_panniers": "adventure_frame", "swingarm_long": "motocross_frame", "swingarm_race": "superbike_frame",
              "sissy": "chopper_frame", "sissy_grab": "tourer_frame", "ignition": "engine_vtwin", "stator": "engine_vtwin", "mudguard_blade": "superbike_frame",
              "mudguard_sport": "superbike_frame", "tank_motocross": "motocross_frame", "tank_sport": "superbike_frame", "tank_coffin": "chopper_frame",
              "panel_shrouds": "motocross_frame", "guard_highway": "tourer_frame"}
# The frame and the engine each set of motorcycle pipes is drawn as it's on.
PIPES = {"pipes_stock": ("cafe_frame", "engine_parallel_twin"), "pipes_dual": ("tourer_frame", "engine_vtwin"), "pipes_drag": ("chopper_frame", "engine_vtwin"),
         "pipes_fishtail": ("tourer_frame", "engine_vtwin"), "pipes_shorty": ("bobber_frame", "engine_vtwin"), "pipes_race": ("superbike_frame", "engine_inline_four"),
         "pipes_underseat": ("superbike_frame", "engine_inline_four"), "pipes_scrambler": ("adventure_frame", "engine_parallel_twin"),
         "pipes_chamber": ("motocross_frame", "engine_two_stroke")}
# The same for off-road toys, which have as many shapes.
TOY_SIZES = {"arms_beam": "beach_buggy_frame", "arms_spindle": "kart_frame", "swing_trailing": "sandrail_frame", "swing_live": "kart_frame", "swing_independent": "utility_quad_frame",
             "stem": "quad_frame", "bucket": "kart_frame", "nose_buggy_sheet": "sandrail_frame", "nose_quad_utility": "utility_quad_frame", "tail_quad_utility": "utility_quad_frame",
             "tail_buggy_cage": "sandrail_frame", "mudguard_quad_wide": "utility_quad_frame", "mudguard_buggy": "crosskart_frame", "panel_buggy_sheet": "sandrail_frame", "saddle_quad_touring": "utility_quad_frame",
             "pegs_pedals": "kart_frame", "pegs_race": "kart_frame", "canopy_sheet": "sandrail_frame", "wing": "sandrail_frame", "cargo": "utility_quad_frame", "guard_brush": "utility_quad_frame",
             "tire_quad_sand": "s66", "tire_quad_slick": "k28", "tire_quad_turf": "y32r", "rim_quad_dish": "s66", "rim_quad": "q46r", "brake_quad": "q46f", "final_shaft": "crosskart_frame", "final_4x4": "utility_quad_frame",
             "nose_sled_race": "mountain_sled_frame", "tail_sled_short": "mountain_sled_frame", "tank_desert": "sandrail_frame", "pack_quad_large": "sandrail_frame", "flyscreen_tall": "utility_quad_frame",
             "flyscreen_wrap": "sled_frame"}
TOY_PIPES = {"pipes_quiet": ("utility_quad_frame", "engine_thumper"), "pipes_slip_on": ("quad_frame", "engine_thumper"), "pipes_twin": ("utility_quad_frame", "engine_parallel_twin"),
             "pipes_tuned": ("sled_frame", "engine_sled_twin"), "pipes_stinger": ("beach_buggy_frame", "engine_flat_four"), "pipes_zoomies": ("sandrail_frame", "engine_sand_v8")}
FRONT, BACK, SIDE = (-52, 20), (-140, 24), (-90, 8)
VIEWS = {"front": (-38, 12), "grille": (-24, 8), "lights": (-34, 10), "bumper_front": (-30, 16), "hood": (-45, 38), "fenders": (-66, 14), "windshield": (-48, 22),
         "door": (-104, 6), "hinges": (-60, 14), "roof": (-48, 30), "skirts": (-70, 22), "cage": (-52, 22), "rear": (-142, 26), "trunk": (-138, 44), "taillights": (-146, 12), "bumper_rear": (-150, 16),
         "spoiler": (-140, 24), "mirror": (-30, 12), "roofext": (-52, 24), "rim": (-70, 6), "tire": (-62, 10), "brake": (-68, 8), "seat": (-36, 20), "wheel": (-160, 24),
         "dash": (-150, 26), "exhaust": (-136, 30), "drive": (-52, 34), "suspension": (-40, 20), "sway_bar": (-40, 30), "steering": (-40, 30), "radiator": (-30, 14),
         "block": (-46, 30), "crank": (-52, 24), "rods": (-24, 14), "pistons": (-38, 26), "gasket": (-52, 44), "heads": (-46, 34), "cam": (-52, 26), "valves": (-24, 12),
         "timing": (-28, 10), "flywheel": (-140, 10), "covers": (-46, 38), "seals": (-40, 34), "ports": (-34, 12), "rotors": (-28, 14),
         "tips": (-136, 16), "muffler": (-136, 26), "speaker": (-152, 8), "sub": (-154, 16), "amp": (-150, 34),
         "coupler": (-40, 24), "jack": (-40, 14), "axle": (-40, 22), "tfender": (-66, 16), "deck": (-52, 34), "side": (-46, 26), "gate": (-150, 16), "top": (-52, 26),
         "tongue": (-36, 20), "tlight": (-144, 18), "winch": (-34, 24), "plow": (-34, 18), "tow": (-140, 22), "lightbar": (-34, 14),
         "rollers": (-62, 12), "track": (-40, 30), "hull": (-48, 22), "waterdrive": (-136, 18), "jet": (-138, 18),
         "fuse": (-150, 18), "switches": (-160, 48), "horn": (-40, 20), "smoke": (-146, 20), "smoke_machine": (-146, -16), "glight": (-36, 18), "glight_rock": (-36, -34), "opener": (-140, 20), "camera": (-154, 16),
         "alarm": (-150, 16), "immobilizer": (-140, 20), "remote": (-140, 22), "locks": (-60, 14), "screen": (-158, 12), "dashcam": (-34, 14), "dashcam_dual": (-140, 16), "cruise": (-34, 16), "cruise_stalk": (-160, 24), "lane": (-34, 12), "park": (-156, 18), "summon": (-34, 18),
         "siren": (-36, 16), "siren_rumbler": (-36, -14), "pumper": (-140, 24), "gun": (-50, 14), "rescue": (-140, 26), "radar": (-152, 22), "graphics": (-40, 12),
         "cab": (-34, 14), "sleeper": (-132, 18), "stoparm": (-70, 8), "shifter": (-142, 20), "gauges": (-162, 14), "charm": (-152, 8), "climate": (-152, 14), "climate_swamp": (-34, 16), "wiper": (-14, 6), "belts": (-36, 18), "airbag": (-150, 22),
         "pack_tray": (-38, 32), "pack_skateboard": (-38, 36), "pack_floor": (-38, 36), "module": (-38, 30), "bms": (-142, 30), "cooler": (-34, 24), "port": (-62, 10),
         "assist": (-52, 16), "hybrid": (-38, 32), "generator": (-34, 24), "windings": (-40, 20), "rotor": (-44, 18), "inverter": (-38, 28), "jacket": (-44, 18),
         "kitchen": (56, 20), "bed": (-28, 26), "cupboards": (-58, 24), "nook": (52, 22), "counter": (54, 14), "menu": (62, 10), "awning": (-58, 10),
         "gearcase": (-46, 36), "gearbearings": (-40, 20), "gearshafts": (-50, 26), "gear": (-44, 18), "synchro": (-46, 30), "gearcover": (-46, 34), "clutch": (-26, 8), "pressureplate": (-26, 8),
         "driveline": (-58, 20), "propshaft": (-52, 24), "joints": (-140, 24), "transfer": (-48, 22), "axlehousing": (146, 24), "carrier": (146, 24), "ringpinion": (-52, 18), "axleshafts": (-128, 22),
         "diffcover": (150, 16), "turbocore": (-58, 20), "turbobearings": (-44, 22), "turbinewheel": (-128, 22), "compwheel": (-42, 22), "turbinehousing": (-116, 16), "compcover": (-46, 16),
         "wastegate": (-120, 20), "chargepipe": (-40, 28), "intercooler": (-34, 16), "blowoff": (-40, 20), "blowercase": (-40, 26), "blowercase_head": (-52, 18),
         "blowerbearings": (-44, 22), "blowerrotors": (-52, 24), "blowergears": (-34, 16), "blowernose": (-52, 18), "blowerbase": (-40, 30), "blowerbypass": (-52, 20), "crankpulley": (-38, 14),
         "blowerpulley": (-38, 14), "blowerbelt": (-34, 18), "ecu": (152, 14),
         "carb": (-38, 26), "throats": (-36, 34), "floatbowl": (-34, 24), "jets": (-34, 18), "squirter": (-34, 22), "airhorn": (-36, 24), "injection": (38, 28), "throttle": (-36, 32), "injector": (-28, 14),
         "fuelrail": (-52, 24), "regulator": (-150, 22), "pumpbody": (-48, 20), "pumprotor": (-34, 16), "pumpmotor": (-146, 20), "strainer": (-42, 18), "fuelline": (-38, 34), "fueltank": (-40, 24),
         "nosbottle": (-142, 22), "bottlevalve": (-146, 18), "siphon": (-124, 22), "bottlewarmer": (-52, 26), "nosline": (-44, 30), "nosstage": (-40, 24), "nosstage_plate": (-44, 34), "nosstage_direct": (-50, 28),
         "nossolenoid": (-40, 22), "gassolenoid": (-40, 22), "nosjets": (-40, 30), "noscontrol": (-160, 18), "purge": (-38, 18),
         "radcore": (-34, 16), "radfan": (-146, 14), "shroud": (-146, 18), "shroud_ducted": (-34, 18), "radcap": (-34, 42), "overflow": (-34, 16), "waterpump": (-36, 18), "impeller": (-146, 24), "thermostat": (-40, -22),
         "coolhose": (-38, 26), "oilcooler": (-34, 16), "oilcooler_fan": (-146, 16),
         "springs": (-28, 16), "shocks": (-28, 14), "sway_bar_blade": (-40, 30), "snorkel": (-40, 10), "cans": (-146, 22), "water_tank": (-146, 24), "water_tank_shower": (52, 18), "water_tank_under": (-52, 14), "drawers": (-140, 24), "roofext_wedge": (-128, 16),
         "roofext_tent": (-24, 18), "roofext_family": (-24, 18), "roofext_hardshell": (-132, 16), "roofext_tarp": (-34, 18)}
BIKE_VIEWS = {"fork": (-34, 8), "swingarm": (-136, 24), "clamps": (-36, 26), "bars": (-150, 24), "clocks": (-156, 30), "saddle": (-128, 24), "tail": (-130, 18),
              "mudguard": (-58, 14), "fairing": (-44, 14), "panel": (-70, 14), "bags": (-128, 18), "sissy": (-128, 14), "guard": (-46, 16), "lamp": (-34, 10),
              "brakelight": (-146, 12), "pegs": (-56, 26), "kickstand": (-60, 16), "pipes": (-104, 14), "gearbox": (-70, 18), "chain": (-76, 12),
              "belt": (-76, 12), "sprocket": (-68, 8), "stator": (-66, 12), "tank": (-60, 22), "pack": (-60, 22), "intake": (-60, 18), "ignition": (-70, 14),
              "engine": (-62, 14), "turbo": (-60, 16), "rim": (-70, 6), "tire": (-62, 10), "brake": (-68, 8), "mirror": (-152, 14)}
TOY_VIEWS = BIKE_VIEWS | {"arms": (-34, 22), "swing": (-138, 26), "stem": (-40, 24), "final": (-62, 22), "nose": (-40, 20), "bucket": (-44, 20), "wheel": (-158, 26), "canopy": (-46, 26), "flyscreen": (-40, 16),
             "cargo": (-46, 26), "whip": (-50, 10), "wing": (-140, 24), "ski": (-52, 18), "runner": (-52, 14), "skid": (-52, 20), "snowtrack": (-40, 30), "mudguard": (-50, 26), "tail": (-138, 22),
             "panel": (-62, 16), "guard": (-46, 24), "pegs": (-50, 32), "saddle": (-128, 26), "tank": (-50, 24), "pack": (-50, 24), "lamp": (-30, 10), "brake": (-66, 8), "gearbox": (-60, 20)}
# The tractors' and the implements' parts: the frame each is drawn off, and from where.
FARM_SIZES = {"tire_rib": "r_front", "tire_turf": "g_rear", "tire_wide": "u_rear", "rim": "u_rear", "tire": "r_rear", "blower": "garden_tractor_frame", "deck": "garden_tractor_frame", "bagger": "garden_tractor_frame",
              "imp_lights": "drawn_bar_frame", "tool_moldboard": "three_point_bar_frame", "hopper": "three_point_bar_frame", "roller": "three_point_bar_frame", "tool": "three_point_bar_frame"}
FARM_VIEWS = {"exhaust": (-60, 8), "door": (-104, 6), "seat": (-36, 20), "dash": (-156, 24), "fenders": (-60, 20), "roof": (-44, 18), "glass": (-44, 14), "hood": (-45, 34), "sides": (-62, 14), "hitch": (-146, 22),
              "tail": (-146, 12), "final": (-138, 18), "bagger": (-138, 22), "auger": (-60, 18), "straw": (-142, 18), "bin": (-46, 34), "deck": (-44, 32), "rim": (-66, 6), "tire": (-58, 10), "brake": (-66, 8),
              "worklights": (-34, 10), "nose": (-34, 12), "lamps": (-34, 10), "weights": (-38, 18), "header": (-38, 22), "blade": (-38, 16), "blower": (-38, 18), "loader": (-52, 18), "engine": (-50, 16),
              "tool": (-140, 24), "tool_drill": (-140, 24), "tool_baler_round": (-128, 14), "tool_baler_square": (-50, 18), "imp_axle": (-40, 22), "imp_lights": (-146, 16), "hopper": (-40, 24), "roller": (-140, 26),
              "guidance": (-40, 16), "beacon": (-40, 10), "tank": (-46, 24), "gearbox": (-52, 24), "tool_sprayer": (-142, 20), "tool_wagon": (-46, 26)}
# What's on a block in the picture of one that's been built up.
BUILT = ("oil_pan_stock", "heads_iron", "timing_chain", "flywheel_stock", "covers_chrome")
BUILT_ROTARY = ("oil_pan_stock", "ports_side", "flywheel_stock")
BUILT_TWO_STROKE = ("barrels_aluminum", "heads_aluminum", "flywheel_stock")
BUILT_ELECTRIC = ("windings_round", "rotor_magnet", "inverter_silicon", "jacket_water")

# And what's on a gearbox's, a driveline's and an axle's.
BUILT_CASES = {"gearcase": ("gearcover_stamped", "clutch_organic", "pressureplate_stock", "gearshafts_forged"), "driveline": ("propshaft_steel", "joints_cross"),
               "axlehousing": ("axleshafts_forged", "diffcover_stamped")}


def fed(id):
    """A carburetor, a fuel injection or a pump with what comes in one, where com.reiko.cars.custom.FuelShapes puts that on a stand."""
    kind, sort = id.split("_", 1)
    rows = [(0, z) for z in (-2.42, -0.81, 0.81, 2.42)]
    out = [(id, "one", (0, 0, 0))]
    if kind == "pumpbody":
        ends = {"mechanical": (-0.62, 0.72), "inline": (-0.95, 1.15), "twin": (-0.95, 1.05), "heavy": (-1.05, 1.25)}[sort]
        for x in (-0.74, 0.74) if sort == "twin" else (0,):
            out += [("pumpmotor_" + ("lever" if sort == "mechanical" else "brushed"), "one", (x, 0, ends[1])), ("strainer_sock", "one", (x, 0, ends[0]))]
        return out
    if kind == "carb":
        import custom_fuel
        if sort == "each":
            return out + [("floatbowl_brass", "side", (-0.58, 0.70, z), 0.62) for _, z in rows] + [("squirter_diaphragm", "side", (0.58, 0.83, z), 0.62, True) for _, z in rows] + [("airhorn_cleaner", "sock", (0, 1.6, z), 0.92) for _, z in rows]
        c = custom_fuel.CARBS[sort]
        middles = (-2.35, 0, 2.35) if sort == "sixpack" else (0,)
        out += [("floatbowl_brass", "one", (0, 0.62, z - c["z"])) for z in middles] + [("squirter_diaphragm", "side", (c["x"], 0.75, z), 1, True) for z in middles]
        wide = {"single": (0.62, 1, 0.62), "double": (0.75, 1, 0.75), "four": (0.95, 1, 1.0), "sixpack": (0.75, 1, 1.4)}[sort]
        return out + [("airhorn_cleaner", "one", (0, c["high"], 0), wide)]
    if sort == "throttle_body":
        return out + [("throttle_cable", "one", (x, 1.6, 0)) for x in (-0.72, 0.72)] + [("injector_pintle", "one", (x, 0.55, -1.07), 0.85) for x in (-0.72, 0.72)] + [("regulator_fixed", "one", (0.9, 1.0, 0.9)), ("airhorn_cleaner", "one", (0, 1.94, 0), (0.75, 1, 0.75))]
    injector = "injector_pressure" if sort in ("direct", "diesel") else "injector_pintle"
    x, y = (0.70, 0.36) if sort == "throttles" else (1.80, 0.68) if sort == "port" else (2.10, 0.16)
    out += [(injector, "one", (x, y, z), 0.85) for _, z in rows] + [("fuelrail_pressed", "one", (x, y + 0.83, 0), (0.9, 0.9, 1)), ("regulator_fixed", "one", (x, y + 0.83, 3.3))]
    if sort == "throttles":
        return out + [("throttle_cable", "one", (0, 1.42, z)) for _, z in rows] + [("airhorn_cleaner", "sock", (0, 1.76, z), 0.92) for _, z in rows]
    return out + [("throttle_cable", "front", (0, 1.02, -3.46), (1.16, 1.16, 1)), ("airhorn_cleaner", "front", (0, 1.02, -4.01), (1.16, 1.16, 1))]


def sprayed(id):
    """A bottle or a stage of nitrous with what goes on one, where com.reiko.cars.custom.NitrousShapes puts that on a stand."""
    kind = id.split("_")[1]
    if id.startswith("nosbottle_"):
        return [(id, "one", (0, 0, 0)), ("bottlevalve_highflow", "one", (0, 0, -4.0)), ("bottlewarmer_blanket", "one", (0, 0, 0))]
    x, y = {"plate": (0.12, -0.17), "direct": (1.02, 0.45)}.get(kind, (0.42, 0.18))
    out = [(id, "one", (0, 0, 0)), ("nossolenoid_big", "one", (1.5, -0.2, -0.52)), ("nosjets_brass", "dry" if kind == "dry" else "in", (x, y, 0))]
    return out if kind == "dry" else out + [("gassolenoid_brass", "one", (1.5, -0.2, 0.52))]


def built(id):
    """A block with an engine's worth of parts on it; or a case, with what shows of what's in it."""
    import custom
    kind = id.split("_")[0]
    if kind == "turbocore":
        heavy, twin = id.endswith("heavy"), id.endswith("twin")
        turbo = [(load(id), (0, 0, 0))]
        for part in ("turbinehousing_middling", "compcover_mouth" if heavy else "compcover_plain", "turbinewheel_nickel", "compwheel_billet", "wastegate_external" if heavy else "wastegate_internal"):
            m = load(part)
            if heavy:  # as TurboShapes makes them bigger
                m.pos = m.pos * 1.4 + (0, 0, .3 * (-1 if part.startswith("comp") else 1))
            turbo.append((m, (0, 0, 0)))
        one = custom.together(turbo)
        return custom.together([(one, (0, 0, -2.2)), (one, (0, 0, 2.2))]) if twin else one
    if kind == "blowercase":  # with its pulley on
        import custom_blower
        case = id.split("_")[1]
        one = [(load(id), (0, 0, 0))] + [(load(part, case), (0, 0, 0)) for part in ("blowernose_heavy", "blowerbase_plain") if case != "head" or part != "blowerbase_plain"]
        if case == "head":
            wheel, high, end = load("compwheel_billet"), 0, 0.0
            cover = load("compcover_plain")
            wheel.pos, cover.pos = (m.pos * 1.2 * (-1, 1, -1) + (0, 0, -0.5) for m in (wheel, cover))  # (BlowerShapes: the other way round)
            wheel.nrm, cover.nrm = (m.nrm * (-1, 1, -1) for m in (wheel, cover))
            one += [(wheel, (0, 0, 0)), (cover, (0, 0, 0))]
        else:
            c, was, m = custom_blower.CASES[case], custom_blower.CASES["compact"], load("blowerrotors_billet")
            m.pos = (m.pos - (0, 0.8, 0)) * (c.r / was.r, c.r / was.r, c.half / was.half) + (0, c.high, 0)
            one, high, end = one + [(m, (0, 0, 0))], c.high, c.half
        return custom.together(one + [(load("blowerpulley_billet"), (0, high, -end - 1.4))])
    if kind == "radcore":  # with its fan, a shroud and a cap, as com.reiko.cars.custom.CoolingShapes puts those on one that's as big as it comes
        shroud, fan = load("shroud_aluminum"), load("radfan_belt")
        shroud.pos, fan.pos = shroud.pos * (4.2 / 3.9, 5.36 / 4.6, 1), fan.pos * (0.8, 0.8, 1)
        return custom.together([(load(id), (0, 0, 0)), (shroud, (0, 0, 0)), (fan, (0, 2.68, 0.52)), (load("radcap_plain"), (3.2, 5.62, -0.25))])
    if kind == "waterpump":
        return custom.together([(load(id), (0, 0, 0)), (load("thermostat_plain"), (0, 0.92, 0.05)), (load("impeller_cast"), (0, 0, 0.34))])
    if kind in ("carb", "injection", "pumpbody"):
        pieces = []
        for part, variant, at, *how in fed(id):
            m = load(part, variant)
            m.pos = m.pos * np.array(how[0] if how else 1.0)
            pieces.append((m, at, bool(how[1:] and how[1])))
        return custom.together(pieces)
    if kind in ("nosbottle", "nosstage"):
        return custom.together([(load(part, variant), at) for part, variant, at in sprayed(id)])
    if kind in BUILT_CASES:
        size = "x%d" % P.PARTS[id][3].get("speeds", 0)
        parts = BUILT_CASES[kind] + (("transfer_chain" if id == "driveline_all" else "transfer_gear",) if P.PARTS[id][3].get("both") else ())
        return custom.together([(load(id), (0, 0, 0))] + [(load(k, size if os.path.exists(RES + "custom/%s/%s.mesh" % (k, size)) else "one"), (0, 0, 0)) for k in parts])
    family = id[6:]
    bike = P.PARTS[id][3].get("bike")
    if family == "handmade":
        family = "v8"
    pieces = [load(id)]
    for part in BUILT_ROTARY if family == "rotary" else BUILT_ELECTRIC if family.startswith("electric") or family.startswith("hub_") else BUILT_TWO_STROKE if family == "two_stroke" else ("barrels_aluminum",) + BUILT if bike else BUILT:
        pieces.append(load(part, family if os.path.exists(RES + "custom/%s/%s.mesh" % (part, family)) else "one"))
    return custom.together([(m, (0, 0, 0)) for m in pieces])


def pipes(id):
    """A motorcycle's pipes, from the engine's ports to where they end."""
    import custom
    frame, engine = PIPES[id]
    with open(RES + "../../data/reikocars/custom/frames.json") as f:
        data = json.load(f)
    places, engines = data["frames"][frame]["places"], data["engines"]
    back, front = places["exhaust"][0], places["engine"][0]
    front[3] -= engines[engine][2]  # (the engine's back goes there)
    return custom.together([(load(id, frame), back[1:4]), (load(id, engine), front[1:4])])


def toy_pipes(id):
    """An off-road toy's, the same way."""
    import custom
    sys.path.insert(1, os.path.join(os.path.dirname(os.path.abspath(__file__)), "../models"))
    import toy_bits
    frame, engine = TOY_PIPES[id]
    toy = toy_bits.D.TOYS[frame]
    return custom.together([(load(i, v), (x, y, z), a, b, lean) for i, v, x, y, z, a, b, lean in toy_bits.pieces(toy, [engine, id]) if i in (id, "toy_headers")])


def dressed(id):
    """A switch panel with its switches in, a fuse box with its fuses, wipers with their arms on, or belts rolled up: the game draws those on."""
    import custom
    import custom_assist
    import custom_brakes
    import custom_security
    import custom_crash
    import custom_weather
    import custom_wiring
    if id.startswith("belts_"):
        return custom.together([(custom.make(id, "one", lambda m: custom_crash.dressed(m, id), "one").picture(), (0, 0, 0))])
    if id.startswith("wiper_"):
        return custom.together([(custom.make(id, "one", lambda m: custom_weather.dressed(m, id), "one").picture(), (0, 0, 0))])
    if id.startswith(("cruise_", "park_")):
        return custom.together([(custom.make(id, "one", lambda m: custom_assist.dressed(m, id), "one").picture(), (0, 0, 0))])
    if id.startswith("bias_"):
        return custom.together([(custom.make(id, "one", lambda m: custom_brakes.dressed(m, id), "one").picture(), (0, 0, 0))])
    if id.startswith(("alarm_", "screen_")):
        return custom.together([(custom.make(id, "one", lambda m: custom_security.dressed(m, id), "one").picture(), (0, 0, 0))])
    return custom.together([(custom.make(id, "one", lambda m: custom_wiring.dressed(m, id), "one").picture(), (0, 0, 0))])


def load(id, size=None):
    folder = RES + "custom/" + id
    names = [f[:-5] for f in os.listdir(folder) if f.endswith(".mesh")]
    if id.startswith("farm_"):
        size = size or next((FARM_SIZES[k] for k in ("_".join(id.split("_")[1:3]), id.split("_")[1]) if FARM_SIZES.get(k) in names), None) or next(k for k in ("one", "utility_tractor_frame", "combine_frame", "field_chassis_frame", "row_crop_frame", "three_point_bar_frame", "drawn_bar_frame") if k in names)
    sizes = TOY_SIZES if P.PARTS.get(id, (0, 0, 0, {}))[3].get("toy") == 1 else BIKE_SIZES
    size = size or next((sizes[k] for k in (id, "_".join(id.split("_")[:2]), id.split("_")[0]) if sizes.get(k) in names), None)
    path = folder + "/" + (size or next(s for s in SIZES if s in names))
    m = view.Mesh()
    m.tex = np.array(Image.open(path + ".png").convert("RGBA"))
    if os.path.exists(path + ".cover.png"):  # in what it comes in
        m.tex = covers.dress(m.tex, np.array(Image.open(path + ".cover.png").convert("RGB")), *P.cover(id))
    data = open(path + ".mesh", "rb").read()
    w, h, groups = struct.unpack_from(">HHB", data)
    at = 5
    for _ in range(groups):
        bone, detail, n = struct.unpack_from(">BBH", data, at)
        at += 4
        for _ in range(n):
            p = np.array(struct.unpack_from(">12h", data, at), float).reshape(4, 3) / 128
            nr = np.array(struct.unpack_from(">3b", data, at + 24), float) / 127
            uv = np.array(struct.unpack_from(">8H", data, at + 27), float).reshape(4, 2) / 8
            at += 43
            if BONES[bone].startswith("signal") or P.PARTS.get(id, (0, 0, 0, {}))[3].get("tent") and p[:, 1].min() < -1.0:
                continue  # (a tent's shown without its ladder, that reaches the ground)
            m.pos.append(p)
            m.nrm.append(nr)
            m.uv.append(uv)
            m.tint.append(BONES[bone] == "body" or BONES[bone].endswith("_paint") or BONES[bone] == "glow" and P.PARTS.get(id, (0, 0, 0, {}))[3].get("lit") == 1)
            m.bone.append(BONES[bone])
    stats = P.PARTS.get(id, (0, 0, 0, {}))[3]
    if stats.get("emergency"):  # its lamps, in the colors it comes in: the left ones, and the right
        h, both = m.tex.shape[0], stats["flash"]
        tinted = [np.concatenate([m.tex[..., :3] * [(c >> 8 & 15) / 15, (c >> 4 & 15) / 15, (c & 15) / 15], m.tex[..., 3:]], -1).astype(np.uint8) for c in (both >> 12, both & 0xFFF)]
        m.tex = np.concatenate([m.tex] + tinted)
        m.uv = [uv + (0, h * (1 if p[:, 0].mean() < -0.01 or p[:, 0].mean() <= 0 and id == "lightbar_gumball" else 2)) if b == "glow" else uv for uv, p, b in zip(m.uv, m.pos, m.bone)]
    if os.path.exists(path + ".dials.json"):
        import custom_gauges
        shown = {"speed": 88, "speed0": 8, "speed1": 8, "speed2": 0, "rpm": 0.62, "temp": 0.45, "fuel": 0.8, "time": 0.2, "compass": 0.9}
        lit = [(q, d["color"]) for d in json.load(open(path + ".dials.json")) for q in custom_gauges.strokes(d, shown.get(d["what"], 0.55) if d["kind"] == "digits" or d["what"] != "speed" else 0.5)]
        h = m.tex.shape[0]
        m.tex = np.concatenate([m.tex, np.zeros((1, m.tex.shape[1], 4), np.uint8)])
        colors = sorted({c for _, c in lit})
        for k, c in enumerate(colors):
            m.tex[h, k] = (c >> 16, c >> 8 & 255, c & 255, 255)
        for q, c in lit:
            m.pos.append(np.array(q) + (0, 0, 0.08))
            m.nrm.append(np.array((0, 0, 1.0)))
            m.uv.append(np.array([[colors.index(c) + 0.5, h + 0.5]] * 4))
            m.tint.append(False)
            m.bone.append("lights")
    m.pos, m.nrm, m.uv, m.tint = np.array(m.pos), np.array(m.nrm), np.array(m.uv), np.array(m.tint)
    return m


def underglow(id):
    """It goes all round a car, and as a whole it's as thin as a thread: here's a pair of its lamps, lit, on their cable."""
    fine = 4
    y, x = (np.mgrid[0:I.N * fine, 0:I.N * fine] + 0.5) / fine
    rgb, on, lit = np.zeros(x.shape + (3,)), np.zeros(x.shape, bool), np.zeros(x.shape, bool)
    kind = id.split("_")[-1]
    tube = kind in ("neon", "pulse")
    cable = np.abs(np.hypot(x - 47, y - 33) - 12.5) < 1.3
    cable &= x > 47
    rgb[cable], on[cable] = (46, 47, 51), True
    for cy in (22, 45):
        # Along the lamp, 0 to 1, and across it, -1 to 1.
        dx, dy = x - 29.5, y - cy
        turn = np.radians(-17)
        along = (dx * np.cos(turn) + dy * np.sin(turn)) / 50 + 0.5
        across = (dy * np.cos(turn) - dx * np.sin(turn)) / 6.6
        shape = (np.abs(across) < 1) & (np.abs(along - 0.5) < 0.5)
        caps = np.abs(along - 0.5) > 0.40
        light = np.sqrt(np.clip(1 - across ** 2, 0, 1)) if tube else np.where(np.abs(across + 0.1) < 0.55, 1.0, 0.0)
        glow = shape & ~caps & (light > 0)
        share = {"neon": 1.0, "pulse": 0.55 + 0.45 * np.cos((along - 0.5) * 13), "chase": 0.25 + 0.75 * np.clip(along * 1.25 - 0.1, 0, 1) ** 2,
                 "rainbow": 1.0, "rev": 0.35 + 0.65 * np.clip((along - 0.1) / 0.8, 0, 1)}[kind] * np.ones(x.shape)
        if kind in ("chase", "rev"):  # one lamp after another
            step = np.floor((along - 0.1) / 0.8 * 6)
            share = (0.22 + 0.78 * ((step + 0.5) / 6) ** (2 if kind == "chase" else 1)) * np.where(((along - 0.1) / 0.8 * 6) % 1 < 0.2, 0.3, 1)
            if kind == "rev":
                glow &= np.abs(across + 0.1) < 0.12 + 0.08 * (step + 1)
        metal = 150 + 70 * np.sqrt(np.clip(1 - (across + 0.35) ** 2, 0, 1)) - 60 * np.clip(across, 0, 1)
        rgb[shape] = np.repeat((metal * (1.0 if tube else 0.42))[..., None], 3, -1)[shape]
        rgb[shape & caps] *= 0.8 if tube else 1.7
        color = np.ones(x.shape + (3,))
        if kind == "rainbow":
            hues = np.array([colorsys.hsv_to_rgb(h / 256, 0.85, 1) for h in range(256)])
            color = hues[np.clip((along - 0.1) / 0.8 * 235, 0, 255).astype(int)]
        bright = 255 * share * (0.62 + 0.38 * light if tube else 1.0)
        rgb[glow] = (bright[..., None] * color)[glow]
        on |= shape
        lit |= glow

    def small(a):
        return a.reshape(I.N, fine, I.N, fine, -1).mean((1, 3)).squeeze()

    whole, glow = small(on.astype(float)) > 0.42, small(lit.astype(float)) > 0.5
    out = I.outline(small(rgb * on[..., None]) / np.maximum(small(on.astype(float)), 0.3)[..., None], whole, 0.6)
    if kind == "rainbow":
        return {id: I.layer(out, whole)}
    return {id + "_paint": I.layer(out, whole & glow), id + "_rest": I.layer(out, whole & ~glow)}


def lettering(id):
    """A sheet of vinyl with what goes on the doors, peeling at one corner, and the antenna that comes with it."""
    from PIL import ImageDraw
    n = I.N
    im = Image.new("RGBA", (n, n))
    d = ImageDraw.Draw(im)
    main, trim, text = {"police": ((238, 240, 244), (34, 60, 150), "POLICE"), "fire": ((196, 34, 32), (240, 200, 70), "FIRE"),
                        "rescue": ((238, 240, 244), (34, 92, 204), "RESCUE"), "tow": ((240, 178, 34), (30, 31, 35), "TOWING"), "mechanic": ((236, 108, 28), (30, 31, 35), "FIX")}[id.split("_")[1]]
    d.rectangle((5, 18, n - 11, n - 9), fill=main + (255,))
    ink = (238, 240, 244) if id.endswith("fire") else trim
    word = Image.fromarray((mask(text) * 255).astype(np.uint8), "L")
    word = word.resize((min(n - 22, word.width * 2), word.height * 2), 0)
    im.paste(ink + (255,), (5 + (n - 16 - word.width) // 2, 25), word)
    for x in range(5, n - 11, 1):
        for y in range(n - 22, n - 13):
            k = {"police": y > n - 20 and y < n - 16, "fire": y in (n - 21, n - 20, n - 15, n - 14), "rescue": ((x - 5) // 4 + (y - n + 22) // 4) % 2 == 0, "tow": ((x + y) // 4) % 2 == 0, "mechanic": y in (n - 20, n - 19)}[id.split("_")[1]]
            if k:
                im.putpixel((x, y), ((246, 214, 30) if id.endswith("rescue") and (x - 5) // 8 % 2 else trim) + (255,))
    d.polygon([(n - 11, 18), (n - 17, 18), (n - 11, 24)], fill=(0, 0, 0, 0))
    d.polygon([(n - 17, 18), (n - 11, 24), (n - 17, 24)], fill=(206, 210, 218, 255))
    d.line((n - 7, 6, n - 5, n - 10), fill=(44, 45, 50, 255), width=1)
    d.rectangle((n - 8, n - 14, n - 4, n - 9), fill=(60, 62, 68, 255))
    a = np.array(im)
    return {id: I.layer(I.outline(a[..., :3].astype(float), a[..., 3] > 0, 0.6), a[..., 3] > 0)}


def mask(text):
    """Lettering as a mask, a dot to a pixel."""
    from mats import FONT
    rows = [[] for _ in range(7)]
    for ch in text:
        for j, row in enumerate(FONT[ch]):
            rows[j] += [c == "#" for c in row] + [False]
    return np.array(rows)[:, :-1]


def pictures(id, whole=False):
    if id.startswith("graphics_"):
        return lettering(id)
    if id.startswith("underglow"):
        return underglow(id)
    if id in ("hood_handmade", "fenders_handmade", "door_handmade", "roof_handmade", "trunk_handmade"):
        import custom
        import custom_sheet
        m = custom_sheet.sample(id)
        if id in ("door_handmade", "roof_handmade"):
            rest = load(id, custom_sheet.SAMPLES[id][1])
            low = rest.pos[..., 1].max(1) < 150  # (all but what the metal's painted with)
            rest.pos, rest.nrm, rest.uv, rest.tint = rest.pos[low], rest.nrm[low], rest.uv[low], rest.tint[low]
            m = custom.together([(m, (0, 0, 0)), (rest, (0, 0, 0))])
        return drawn(m, id, VIEWS[id.split("_")[0]])
    m = built(id) if whole else pipes(id) if id in PIPES else toy_pipes(id) if id in TOY_PIPES else dressed(id) if id.startswith(("fuse_", "switches_", "camera_", "wiper_", "alarm_", "screen_", "belts_", "cruise_", "park_", "bias_")) else load(id)
    if P.PARTS[id][3].get("can"):  # with the muffler it comes with
        import custom
        m = custom.together([(m, (0, 0, 0)), (load(id + "_can"), (0, 0, 0))])
    if whole:
        return drawn(m, id + "_built", (-146, 18) if id.startswith("radcore_") else VIEWS[id.split("_")[0]])
    if id.split("_")[0] in ("lights", "taillights", "mirror") and id != "taillights_bar" and not P.PARTS[id][3].get("bike"):
        side = m.pos[..., 0].mean(1) < 0  # one of the pair: both together would be two specks
        m.pos, m.nrm, m.uv, m.tint = m.pos[side], m.nrm[side], m.uv[side], m.tint[side]
    if id.startswith("arms_spindle") or id in ("suspension_arms", "suspension_struts", "suspension_stance"):  # and one end of a kart's front axle, or one wheel's arms
        side = m.pos[..., 0].mean(1) < 0
        m.pos, m.nrm, m.uv, m.tint = m.pos[side], m.nrm[side], m.uv[side], m.tint[side]
    if id.startswith("tlight_"):  # those along the sides would be specks too: what's on the tail, or half of it
        z = m.pos[..., 2].mean(1)
        tail = z > z.max() - 2.5
        if id != "tlight_led":
            tail &= m.pos[..., 0].mean(1) < 0
        m.pos, m.nrm, m.uv, m.tint = m.pos[tail], m.nrm[tail], m.uv[tail], m.tint[tail]
    if id.startswith(("joints_", "axleshafts_", "blowerbearings_")):  # and these: one of the two, or the ones in front
        side = m.pos[..., 0 if id.startswith("axleshafts_") else 2].mean(1) < 0
        m.pos, m.nrm, m.uv, m.tint = m.pos[side], m.nrm[side], m.uv[side], m.tint[side]
    if id.startswith(("springs_", "shocks_")):  # a pair, side by side, and not a car's width apart
        x = m.pos[..., 0].mean(1)
        for side in (x < 0, x >= 0):
            m.pos[side] -= ((m.pos[side][..., 0].min() + m.pos[side][..., 0].max()) / 2 - (1.75 if x[side][0] > 0 else -1.75), 0, 0)
    if id.startswith("farm_"):
        words = id.split("_")[1:]
        if words[0] == "mirrors":
            side = m.pos[..., 0].mean(1) < 0
            m.pos, m.nrm, m.uv, m.tint = m.pos[side], m.nrm[side], m.uv[side], m.tint[side]
        return drawn(m, id, next((FARM_VIEWS[k] for k in ("_".join(words[:2]), "_".join(words[:3]), words[0]) if k in FARM_VIEWS), FRONT))
    views = TOY_VIEWS if P.PARTS[id][3].get("toy") == 1 else BIKE_VIEWS if P.PARTS[id][3].get("bike") else VIEWS
    at = next((views[k] for k in ("_".join(id.split("_")[:2]), id.split("_")[0]) if k in views), FRONT)
    return drawn(m, id, at)


def drawn(m, id, at):
    white, black, cover = I.shots(m, at)
    on = cover > 0.42
    share = (white - black).mean(-1) / np.maximum(white.mean(-1), 1)
    paint = on & (share > 0.45)
    bare = I.outline(np.clip(I.crisp(black) * 1.15 + 14, 0, 255), on)
    if paint.sum() < 12:
        return {id: I.layer(bare, on)}
    grey = np.repeat((white - black).mean(-1, keepdims=True) + 0.4 * black.mean(-1, keepdims=True), 3, -1) * 1.06
    return {id + "_paint": I.layer(I.outline(grey, on), paint), id + "_rest": I.layer(bare, on & ~paint)}


if __name__ == "__main__":
    args = sys.argv[1:]
    look = args[args.index("--look") + 1] if "--look" in args else None
    part = args[args.index("--part") + 1] if "--part" in args else "1/1"
    ids = [a for a in args if a in P.PARTS] or list(P.PARTS)
    i, n = (int(x) for x in part.split("/"))
    os.makedirs(OUT, exist_ok=True)
    shown = []
    for id, whole in [(id, w) for id in ids for w in (False, True) if not w or id.startswith("block_") or id in P.BUILT][i - 1::n]:
        pics = pictures(id, whole)
        id += "_built" if whole else ""
        flat = Image.new("RGBA", (I.N, I.N))
        for name, im in pics.items():
            for old in (id, id + "_paint", id + "_rest"):
                if old not in pics and os.path.exists(OUT + old + ".png"):
                    os.remove(OUT + old + ".png")
            im.save(OUT + name + ".png", optimize=True)
            if name.endswith("_paint"):
                a = np.array(im)
                a[..., :3] = a[..., :3] * [0.72, 0.73, 0.74]
                im = Image.fromarray(a)
            flat.alpha_composite(im)
        shown.append(flat)
    if look:
        cols = 16
        sheet = Image.new("RGBA", (cols * 68, (len(shown) + cols - 1) // cols * 68), (139, 139, 139, 255))
        for k, im in enumerate(shown):
            sheet.alpha_composite(im, (k % cols * 68 + 2, k // cols * 68 + 2))
        sheet.save(look)
    print(len(shown), "pictures")
