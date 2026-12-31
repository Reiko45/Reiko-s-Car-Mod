"""Everything about fuel systems that are built by hand that isn't code or a shape: words, sounds, and the recipes, block states and drops of the Fuel Bench and the
Jet Kit: python3 tools/fuel/assets.py

The parts are in tools/custom/fuellist.py, their shapes in tools/models/custom_fuel.py and the bench's in tools/models/fuelbench.py; the sounds themselves are made
by tools/sounds/fuel.py.
"""
import json
import os

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")

WORDS = [
    ("block.reikocars.fuel_bench", "Fuel Bench"),
    ("item.reikocars.jet_kit", "Jet Kit"),
    ("item.reikocars.jet_kit.use1", "With the hood open, right-click a car with carburetors or nitrous you built"),
    ("item.reikocars.jet_kit.use2", "Swap the jets until the spark plugs come out tan, or choose how much nitrous it gets"),
    ("part_group.reikocars.fuel", "Fuel Systems"),
    ("part_slot.reikocars.throats", "Throats"),
    ("part_slot.reikocars.float_bowl", "Float Bowl"),
    ("part_slot.reikocars.jets", "Jets"),
    ("part_slot.reikocars.squirter", "Squirter"),
    ("part_slot.reikocars.air_horns", "Air Intake"),
    ("part_slot.reikocars.throttle", "Throttle"),
    ("part_slot.reikocars.injectors", "Injectors"),
    ("part_slot.reikocars.fuel_rail", "Fuel Rail"),
    ("part_slot.reikocars.regulator", "Pressure Regulator"),
    ("part_slot.reikocars.pump_rotor", "Pump Rotor"),
    ("part_slot.reikocars.pump_motor", "Pump Drive"),
    ("part_slot.reikocars.strainer", "Fuel Filter"),
    ("part_slot.reikocars.fuel_lines", "Fuel Lines"),
    # What the parts say about themselves.
    ("part_stat.reikocars.fuel.barrel", "One throat"),
    ("part_stat.reikocars.fuel.barrels", "%s throats"),
    ("part_stat.reikocars.fuel.barrel_each", "A throat for every cylinder"),
    ("part_stat.reikocars.fuel.plate", "One throttle for all of it"),
    ("part_stat.reikocars.fuel.plates", "%s throttles, and as many injectors"),
    ("part_stat.reikocars.fuel.plate_each", "A throttle for every cylinder"),
    ("part_stat.reikocars.fuel.takes_throats", "Takes throats from %s to %s mm"),
    ("part_stat.reikocars.fuel.takes_plates", "Takes throttles from %s to %s mm"),
    ("part_stat.reikocars.fuel.takes_rotors", "Takes rotors from %s to %s mm"),
    ("part_stat.reikocars.fuel.pushes", "Pushes up to %s bar"),
    ("part_stat.reikocars.fuel.signal", "Pulls evenly from %s%% of the air it lets by"),
    ("part_stat.reikocars.fuel.flows", "Air it lets by: %s%%"),
    ("part_stat.reikocars.fuel.moves", "Fuel it moves: %s%%"),
    ("part_stat.reikocars.fuel.bowl", "Keeps up with %s%% of the air the throats let by"),
    ("part_stat.reikocars.fuel.spills", "Slops away from the jets in a hard corner"),
    ("part_stat.reikocars.fuel.spills_little", "Hardly slops in a corner"),
    ("part_stat.reikocars.fuel.spills_never", "Doesn't care which way is down"),
    ("part_stat.reikocars.fuel.rail", "Feeds up to %s hp"),
    ("part_stat.reikocars.fuel.forgives", "Forgives jets that are off: %s%% less lost"),
    ("part_stat.reikocars.fuel.squirts", "Covers for a boot on the pedal"),
    ("part_stat.reikocars.fuel.squirts_big", "Covers for a boot on the pedal, whatever size the throats are"),
    ("part_stat.reikocars.fuel.squirts_small", "Covers for a gentle foot: big throats stumble"),
    ("part_stat.reikocars.fuel.top", "Power at the top of the revs: %s%%"),
    ("part_stat.reikocars.fuel.bottom", "Power low down: %s%%"),
    ("part_stat.reikocars.fuel.stands", "Stands %s pixels tall"),
    ("part_stat.reikocars.fuel.turndown", "Idles smoothly up to %s times bigger than it needs to be"),
    ("part_stat.reikocars.fuel.squeezes", "Stands the pressure in a cylinder"),
    ("part_stat.reikocars.fuel.wants_squeeze", "Wants high-pressure injectors"),
    ("part_stat.reikocars.fuel.calms", "Cools what's in the cylinders, so it knocks later"),
    ("part_stat.reikocars.fuel.wants_pump", "Wants a pump that pushes hard, so not one run by a lever"),
    ("part_stat.reikocars.fuel.follows", "Set on a Fuel Bench, and goes up with the boost"),
    ("part_stat.reikocars.fuel.adjustable", "Set on a Fuel Bench, from 2 to 6 bar"),
    ("part_stat.reikocars.fuel.fixed", "Holds 3 bar, and that's that"),
    ("part_stat.reikocars.fuel.loses", "Moves %s%% less for every bar it pushes against"),
    ("part_stat.reikocars.fuel.drive_motor", "Runs off the battery. For any pump but a mechanical one"),
    ("part_stat.reikocars.fuel.drive_lever", "Run by the engine. For a mechanical pump"),
    ("part_stat.reikocars.fuel.turns", "Speed it turns the rotor: %s%%"),
    ("part_stat.reikocars.fuel.clean", "Catches everything"),
    ("part_stat.reikocars.fuel.clogs", "Lets the fine dirt by"),
    ("part_stat.reikocars.fuel.holds", "Holds up to %s bar"),
    ("part_stat.reikocars.fuel.foam", "Full of foam: nothing in it slops about"),
    ("part_stat.reikocars.fuel.bench", "Made to your own size on a Fuel Bench"),
    ("part_stat.reikocars.fuel.kit", "Swapped with a Jet Kit"),
    ("part_stat.reikocars.fuel.any_size", "Cut and welded to any size there's room for"),
    ("part_stat.reikocars.fuel.current", "Power it draws: %s%%"),
    # And what a whole one comes to.
    ("part_stat.reikocars.fuel.rotor", "Rotor: %s"),
    ("part_stat.reikocars.fuel.pumps_low", "Feeds carburetors up to %s hp"),
    ("part_stat.reikocars.fuel.pumps_high", "Feeds injection up to %s hp, at 3 bar"),
    ("part_stat.reikocars.fuel.bore", "%s x %s"),
    ("part_stat.reikocars.fuel.bore_each", "One each, %2$s"),
    ("part_stat.reikocars.fuel.air", "Air for up to %s hp"),
    ("part_stat.reikocars.fuel.air_each", "Air for up to %s hp a cylinder"),
    ("part_stat.reikocars.fuel.jets", "Jets: %s"),
    ("part_stat.reikocars.fuel.injectors", "Injectors: %s, at %s bar"),
    # Sizes.
    ("fuel.reikocars.size.bore", "%s mm"),
    ("fuel.reikocars.size.plate", "%s mm"),
    ("fuel.reikocars.size.rotor", "%s mm"),
    ("fuel.reikocars.size.line", "%s inch"),
    ("fuel.reikocars.size.pressure", "%s bar"),
    ("fuel.reikocars.size.injector", "%s cc"),
    ("fuel.reikocars.size.tank", "%s x %s x %s cm"),
    ("fuel.reikocars.tank", "Holds %s buckets. Baffles: %s"),
    ("fuel.reikocars.matched.factory", "matched as they came"),
    ("fuel.reikocars.matched.rough", "not matched"),
    ("fuel.reikocars.matched.good", "well matched"),
    ("fuel.reikocars.matched.dead", "dead even"),
    ("fuel.reikocars.weld.factory", "Welded as it came"),
    ("fuel.reikocars.weld.leaks", "Leaks! Find the holes at a Fuel Bench"),
    ("fuel.reikocars.weld.good", "Tight"),
    ("fuel.reikocars.weld.fine", "Tight, with a weld to be proud of"),
    ("fuel.reikocars.plug.white", "White"),
    ("fuel.reikocars.plug.pale", "Pale"),
    ("fuel.reikocars.plug.tan", "Tan"),
    ("fuel.reikocars.plug.dark", "Dark"),
    ("fuel.reikocars.plug.sooty", "Sooty"),
    ("fuel.reikocars.place.0", "%s at idle"),
    ("fuel.reikocars.place.1", "%s half way"),
    ("fuel.reikocars.place.2", "%s flat out"),
    ("item.reikocars.part.in_fuel", "Goes in a carburetor, injection or pump body, on an Engine Stand"),
    ("item.reikocars.part.as_it_came.bore", "As it came: fits any body it goes in. Cut it to size on a Fuel Bench"),
    ("item.reikocars.part.as_it_came.fuel", "%s, as it came. Change that on a Fuel Bench"),
    ("item.reikocars.part.as_it_came.jets", "As they came: on the rich side of right for any engine"),
    ("item.reikocars.part.as_it_came.tank", "%s, as it came. Make it your own size on a Fuel Bench"),
    ("item.reikocars.part.made_to.fuel", "Made to %s"),
    ("item.reikocars.part.made_to.jets", "Jets: %s"),
    ("item.reikocars.part.made_to.tank", "Welded to %s"),
    # Putting them on.
    ("custom.reikocars.goes_in_fuel.carburetor", "The %s goes in a carburetor's body. Put one on an Engine Stand to fit it."),
    ("custom.reikocars.goes_in_fuel.injection", "The %s goes on fuel injection you build. Put the body on an Engine Stand to fit it."),
    ("custom.reikocars.goes_in_fuel.pump", "The %s goes in a fuel pump's body. Put one on an Engine Stand to fit it."),
    ("custom.reikocars.goes_in_fuel.either", "The %s goes on a carburetor or fuel injection you build. Put the body on an Engine Stand to fit it."),
    ("custom.reikocars.bore_size", "%s mm won't go in the %s: it takes %s to %s mm. Cut it on a Fuel Bench."),
    ("custom.reikocars.wants_high_pressure", "%s would never stand the pressure in the %s. It wants high-pressure ones."),
    ("custom.reikocars.pump_by_lever", "The %s is worked by an arm on the engine. A motor's no use in it."),
    ("custom.reikocars.pump_by_motor", "The %s wants an electric motor: the engine's nowhere near it."),
    ("custom.reikocars.not_on_diesels", "A diesel has no use for the %s: it wants common rail injection."),
    ("custom.reikocars.diesels_only", "The %s only works on a diesel."),
    ("custom.reikocars.no_room_for_fuel", "There's nowhere on this for the %s."),
    ("custom.reikocars.tank_too_big.0", "The %s is %s cm wide, and there's only %s cm for it."),
    ("custom.reikocars.tank_too_big.1", "The %s is %s cm long, and there's only %s cm for it."),
    ("custom.reikocars.tank_too_big.2", "The %s is %s cm deep, and there's only %s cm for it."),
    ("custom.reikocars.smells_of_fuel", "It smells of fuel in here. Something's leaking!"),
    # What one comes to on a car.
    ("custom.reikocars.fuel.carburetors", "Carburetors: %s x %s, jets %s"),
    ("custom.reikocars.fuel.injection", "Injection: %s x %s at %s bar, throttle %s"),
    ("custom.reikocars.fuel.chokes", "The throats choke it from %s rpm. Cut them wider"),
    ("custom.reikocars.fuel.chokes_throttle", "The throttle chokes it from %s rpm. Cut it wider"),
    ("custom.reikocars.fuel.chokes_widest", "Chokes from %s rpm, with throats as wide as they go. A body with more of them would let it breathe"),
    ("custom.reikocars.fuel.chokes_throttle_widest", "Chokes from %s rpm, with the throttle as wide as it goes. A bigger body would let it breathe"),
    ("custom.reikocars.fuel.between", "Lazy below %s rpm, and chokes from %s. No one size does better on this engine"),
    ("custom.reikocars.fuel.lazy", "Lazy below %s rpm: the throats are wide for this engine"),
    ("custom.reikocars.fuel.lazy_throttle", "Lazy below %s rpm: the throttle's wide for this engine"),
    ("custom.reikocars.fuel.short.injectors", "Runs lean from %s rpm: the injectors are %s%% too small"),
    ("custom.reikocars.fuel.short.rail", "Runs lean from %s rpm: the fuel rail's %s%% short"),
    ("custom.reikocars.fuel.short.bowl", "Runs lean from %s rpm: the float bowls run %s%% short"),
    ("custom.reikocars.fuel.short.pump", "Runs lean from %s rpm: the fuel pump's %s%% short"),
    ("custom.reikocars.fuel.short.lines", "Runs lean from %s rpm: the fuel lines are %s%% too narrow"),
    ("custom.reikocars.fuel.short.pressure", "Runs lean from %s rpm: the pump can't push as hard as the injectors want"),
    ("custom.reikocars.fuel.short.pressure_boost", "Runs lean from %s rpm: the boost pushes back harder than the pump"),
    ("custom.reikocars.fuel.plugs", "Spark plugs: %s"),
    ("custom.reikocars.fuel.computer_spark", "The computer sets the spark. Fuel's up to the jets"),
    ("custom.reikocars.fuel.too_big", "The injectors are too big to idle on. It hunts, and drinks"),
    ("custom.reikocars.fuel.stumbles", "Stumbles when you floor it: it wants a bigger squirter"),
    ("custom.reikocars.fuel.loose_lines", "The fuel lines are loose"),
    ("custom.reikocars.fuel.weeps", "The fuel lines weep: they hold %s bar"),
    ("custom.reikocars.fuel.tank_leaks", "The fuel tank leaks. Find the holes at a Fuel Bench"),
    ("custom.reikocars.fuel.tank_sloshes", "What's in the tank slops about. It wants baffles"),
    # The bench.
    ("gui.reikocars.fuel_bench.needs", "Hold throats, a throttle, injectors, a regulator, a pump's rotor, fuel lines or a tank of your own"),
    ("gui.reikocars.fuel_bench.same", "It's that size already"),
    ("gui.reikocars.fuel_bench.no_metal", "You need %s x %s"),
    ("gui.reikocars.fuel_bench.cost", "Takes %s x %s"),
    ("gui.reikocars.fuel_bench.free", "Only takes a turn of the screw"),
    ("gui.reikocars.fuel_bench.done", "%s, made to %s"),
    ("gui.reikocars.fuel_bench.is_now", "%s: %s"),
    ("gui.reikocars.fuel_bench.size.bore", "Throats: %s"),
    ("gui.reikocars.fuel_bench.size.plate", "Throttle: %s"),
    ("gui.reikocars.fuel_bench.size.rotor", "Rotor: %s"),
    ("gui.reikocars.fuel_bench.size.line", "Lines: %s"),
    ("gui.reikocars.fuel_bench.size.pressure", "Pressure: %s"),
    ("gui.reikocars.fuel_bench.size.injector", "Injectors: %s"),
    ("gui.reikocars.fuel_bench.side.0", "Width: %s cm"),
    ("gui.reikocars.fuel_bench.side.1", "Length: %s cm"),
    ("gui.reikocars.fuel_bench.side.2", "Depth: %s cm"),
    ("gui.reikocars.fuel_bench.baffles", "Baffles: %s"),
    ("gui.reikocars.fuel_bench.make.bore", "Bore"),
    ("gui.reikocars.fuel_bench.make.plate", "Bore"),
    ("gui.reikocars.fuel_bench.make.rotor", "Cut"),
    ("gui.reikocars.fuel_bench.make.line", "Make"),
    ("gui.reikocars.fuel_bench.make.pressure", "Set"),
    ("gui.reikocars.fuel_bench.make.injector", "Drill"),
    ("gui.reikocars.fuel_bench.make.tank", "Cut and weld"),
    ("gui.reikocars.fuel_bench.run", "Run them"),
    ("gui.reikocars.fuel_bench.finish", "Done"),
    ("gui.reikocars.fuel_bench.running", "Spraying"),
    ("gui.reikocars.fuel_bench.not_run", "Run them to see"),
    ("gui.reikocars.fuel_bench.apart", "%s%% apart"),
    ("gui.reikocars.fuel_bench.how.match", "Get all the tubes level. Click one for a little more, right-click for less"),
    ("gui.reikocars.fuel_bench.how.weld", "It's full of air and under water. Click wherever bubbles come out"),
    ("gui.reikocars.fuel_bench.worn", "They've been turned enough. Drill them again to start over"),
    ("gui.reikocars.fuel_bench.no_rod", "That was the last of the welding rod. Weld it again to start over"),
    ("gui.reikocars.fuel_bench.near", "%s: %s hp"),
    ("gui.reikocars.fuel_bench.room", "%s has room for %s x %s x %s cm"),
    ("gui.reikocars.fuel_bench.one_lets", "One: air for %s hp"),
    ("gui.reikocars.fuel_bench.two_let", "A pair: air for %s hp"),
    ("gui.reikocars.fuel_bench.four_let", "Four: air for %s hp"),
    ("gui.reikocars.fuel_bench.each_lets", "One each on a V8: air for %s hp"),
    ("gui.reikocars.fuel_bench.pulls_from", "Four pull evenly from %s hp"),
    ("gui.reikocars.fuel_bench.fits", "Fits: %s"),
    ("gui.reikocars.fuel_bench.fits_carburetors", "Fits any carburetor body"),
    ("gui.reikocars.fuel_bench.fits_carburetors_but", "Fits any carburetor body but: %s"),
    ("gui.reikocars.fuel_bench.fits_injections", "Fits any fuel injection"),
    ("gui.reikocars.fuel_bench.fits_injections_but", "Fits any fuel injection but: %s"),
    ("gui.reikocars.fuel_bench.fits_pumps", "Fits any pump body"),
    ("gui.reikocars.fuel_bench.fits_pumps_but", "Fits any pump body but: %s"),
    ("gui.reikocars.fuel_bench.pumps_low", "Carburetors: %s hp"),
    ("gui.reikocars.fuel_bench.pumps_high", "Injection at 3 bar: %s hp"),
    ("gui.reikocars.fuel_bench.pumps_boost", "And at 4.5 bar: %s hp"),
    ("gui.reikocars.fuel_bench.carries", "Carries fuel for %s hp"),
    ("gui.reikocars.fuel_bench.holds", "Holds %s bar"),
    ("gui.reikocars.fuel_bench.pushes", "Injectors let by %s%% of their size"),
    ("gui.reikocars.fuel_bench.pushes_psi", "That's %s psi"),
    ("gui.reikocars.fuel_bench.follows", "Goes up with the boost"),
    ("gui.reikocars.fuel_bench.no_follow", "Down to %s%% of that with 1 bar of boost"),
    ("gui.reikocars.fuel_bench.set_feeds", "%s of them: %s hp"),
    ("gui.reikocars.fuel_bench.idles_from", "%s idle well on engines over %s hp"),
    ("gui.reikocars.fuel_bench.buckets", "Holds %s buckets"),
    ("gui.reikocars.fuel_bench.weighs", "Weighs %s kg empty"),
    ("gui.reikocars.fuel_bench.sheets", "Sheets for it: %s ingots"),
    ("gui.reikocars.fuel_bench.sloshes.much", "Slops about: it wants baffles"),
    ("gui.reikocars.fuel_bench.sloshes.some", "Slops about a little"),
    ("gui.reikocars.fuel_bench.sloshes.none", "Hardly slops at all"),
    # The jets.
    ("jets.reikocars.none", "There are no jets on this that you could change"),
    ("gui.reikocars.jet_kit.title", "Jets in the %s"),
    ("gui.reikocars.jet_kit.fit", "Fit them"),
    ("gui.reikocars.jet_kit.jet.0", "Idle jet"),
    ("gui.reikocars.jet_kit.jet.1", "Main jet"),
    ("gui.reikocars.jet_kit.jet.2", "Air jet"),
    ("gui.reikocars.jet_kit.where.0", "Low revs"),
    ("gui.reikocars.jet_kit.where.1", "Half way up"),
    ("gui.reikocars.jet_kit.where.2", "Flat out"),
    ("gui.reikocars.jet_kit.advice.white", "Starving. Go a few sizes up"),
    ("gui.reikocars.jet_kit.advice.pale", "A bit lean. Go a size or two up"),
    ("gui.reikocars.jet_kit.advice.tan", "Just right"),
    ("gui.reikocars.jet_kit.advice.dark", "A bit rich. Go a size or two down"),
    ("gui.reikocars.jet_kit.advice.sooty", "Drowning. Go a few sizes down"),
    ("gui.reikocars.jet_kit.advice.white.air", "Starving. Less air: go a few sizes down"),
    ("gui.reikocars.jet_kit.advice.pale.air", "A bit lean. Go a size or two down"),
    ("gui.reikocars.jet_kit.advice.tan.air", "Just right"),
    ("gui.reikocars.jet_kit.advice.dark.air", "A bit rich. Go a size or two up"),
    ("gui.reikocars.jet_kit.advice.sooty.air", "Drowning. More air: go a few sizes up"),
    ("gui.reikocars.jet_kit.changed", "Fit them, and the plugs will tell"),
    ("gui.reikocars.jet_kit.how", "Get all three plugs tan. The main jet has a say in the last one too"),
    ("gui.reikocars.dyno.mixture", "plugs"),
    ("gui.reikocars.dyno.mixture_at", "Plugs: %s"),
    ("subtitles.reikocars.fuel_bench.bore", "Fuel Bench cuts"),
    ("subtitles.reikocars.fuel_bench.weld", "Fuel Bench welds"),
    ("subtitles.reikocars.fuel_bench.screw", "Screw turns"),
    ("subtitles.reikocars.fuel_bench.spray", "Injectors spray"),
    ("subtitles.reikocars.fuel_bench.dab", "Welder dabs"),
    ("subtitles.reikocars.fuel.cough", "Carburetor coughs"),
    ("subtitles.reikocars.fuel.starves", "Engine stumbles"),
    ("subtitles.reikocars.fuel.pump", "Fuel pump hums"),
    ("jei.reikocars.about.fuel_bench", "Hold throats, a throttle, injectors, a pressure regulator, a pump's rotor, fuel lines or a tank and right-click it to make that to your own size. Big throats and throttles feed more power at the top, small ones pull better low down. Injectors that have been drilled want matching: run them, and turn each until the tubes fill level. A tank that's been welded has holes in it somewhere: click where the bubbles come out."),
    ("jei.reikocars.about.jet_kit", "Open the hood of a car with carburetors you built and right-click it with this. The color of the spark plugs says how it runs at low revs, half way up and flat out: white is too little fuel, sooty is too much, and tan is right. Swap the jets until all three are tan. On a car with nitrous you built, it changes the jets of each stage and what the controller does."),
]

# How far off each is heard, in blocks.
SOUNDS = {"fuel_bench.bore": 16, "fuel_bench.weld": 24, "fuel_bench.screw": 8, "fuel_bench.spray": 12, "fuel_bench.dab": 16, "fuel.cough": 32, "fuel.starves": 24, "fuel.pump": 10}


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    path = os.path.join(ASSETS, "lang/en_us.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    every.update(WORDS)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=True) + ("\n" if raw.endswith("\n") else ""))


def sounds():
    path = os.path.join(ASSETS, "sounds.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    for name, far in SOUNDS.items():
        every[name] = {"sounds": [{"name": "reikocars:" + name.replace(".", "_"), "attenuation_distance": far}], "subtitle": "subtitles.reikocars." + name}
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=False) + ("\n" if raw.endswith("\n") else ""))


def bench():
    name = "fuel_bench"
    write(f"{ASSETS}/blockstates/{name}.json", {"variants": {f"facing={way}": {"model": f"reikocars:block/{name}"} | ({"y": y} if y else {})
                                                             for way, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
    write(f"{DATA}/loot_table/blocks/{name}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"reikocars:blocks/{name}"})
    key = {"I": {"tag": "c:ingots/iron"}, "G": {"tag": "c:gears/iron"}, "C": {"tag": "c:ingots/copper"}, "R": {"tag": "c:dusts/redstone"}, "B": {"tag": "c:storage_blocks/iron"},
           "L": {"tag": "c:dyes/red"}, "P": {"tag": "c:glass_panes"}}
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": ["PLG", "CRC", "IBI"], "result": {"count": 1, "id": f"reikocars:{name}"}})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    if f"reikocars:{name}" not in tag["values"]:
        tag["values"].append(f"reikocars:{name}")
    write(path, tag)


TONES = {"k": (32, 35, 40), "K": (52, 56, 63), "d": (84, 90, 99), "a": (128, 135, 144), "h": (178, 184, 192), "r": (150, 42, 36), "R": (204, 74, 58), "m": (104, 28, 26),
         "y": (240, 198, 74), "Y": (255, 236, 160), "o": (188, 128, 36), "n": (96, 62, 36), "b": (142, 100, 60)}
# A flat red tin with its lid up: three rows of brass jets in it, and a screwdriver to get them in with.
KIT = """
................
.kkkkkkkkkkkkk..
.kRRRRRRRRRRRk..
.krrrrrrrrrrrk..
.krKKKKKKKKKrkbk
.krKKKKKKKKKrkbk
.kmmmmmmmmmmmknk
.kkkkkkkkkkkkkhk
.kKyKyKyKyKyKkhk
.kKokoKoKoKoKkhk
.kKyKyKyKyKyKkhk
.kKoKoKoKoKoKkak
.kRRRRRRRRRRRkk.
.krrrrrYYrrrrk..
.kmmmmmmmmmmmk..
..kkkkkkkkkkk...
"""


def picture(rows):
    out = np.zeros((16, 16, 4), np.uint8)
    lines = rows.strip("\n").split("\n")
    assert len(lines) == 16 and all(len(line) == 16 for line in lines), lines
    for y, line in enumerate(lines):
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return Image.fromarray(out)


def kit():
    name = "jet_kit"
    picture(KIT).save(f"{ASSETS}/textures/item/{name}.png")
    write(f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"reikocars:item/{name}"}})
    key = {"N": {"tag": "c:nuggets/gold"}, "C": {"tag": "c:ingots/copper"}, "I": {"tag": "c:ingots/iron"}, "L": {"tag": "c:leathers"}}
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": ["NCN", "CIC", "LLL"], "result": {"count": 1, "id": f"reikocars:{name}"}})


if __name__ == "__main__":
    words()
    sounds()
    bench()
    kit()
