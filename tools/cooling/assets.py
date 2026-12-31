"""Everything about cooling that's built by hand that isn't code or a shape: words, sounds, and the recipe, block states and drops of the Cooling Bench:
python3 tools/cooling/assets.py

The parts are in tools/custom/coolinglist.py, their shapes in tools/models/custom_cooling.py and the bench's in tools/models/coolingbench.py; the sounds themselves
are made by tools/sounds/cooling.py.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")

HOT = {"no_fan": "there's no fan to pull air through it", "no_shroud": "the fan only pulls through the middle. A shroud would help", "air": "it wants a bigger fan, or more blades",
       "core": "the radiator's too small for this engine", "pump": "the water goes round too slowly. Cut a bigger impeller", "froth": "the impeller's too big, and makes froth at these revs",
       "hoses": "the hoses are too narrow", "plain": "it wants a bigger radiator"}
WHEN = {"always": "Overheats at any speed: ", "slow": "Boils in traffic: ", "fast": "Boils flat out: "}

WORDS = [
    ("block.reikocars.cooling_bench", "Cooling Bench"),
    ("part_group.reikocars.cooling", "Cooling"),
    ("part_slot.reikocars.fan", "Radiator Fan"),
    ("part_slot.reikocars.shroud", "Fan Shroud"),
    ("part_slot.reikocars.radiator_cap", "Radiator Cap"),
    ("part_slot.reikocars.overflow", "Overflow Bottle"),
    ("part_slot.reikocars.water_pump", "Water Pump"),
    ("part_slot.reikocars.impeller", "Impeller"),
    ("part_slot.reikocars.thermostat", "Thermostat"),
    ("part_slot.reikocars.coolant_hoses", "Coolant Hoses"),
    ("part_slot.reikocars.oil_cooler", "Oil Cooler"),
    ("part_why.reikocars.water_pump", "Pushes the water round. The one that came with the engine will do, till there's a lot more heat than it was made for."),
    ("part_why.reikocars.coolant_hoses", "Carry the water between the engine and the radiator. Wide ones carry more, and hold less pressure."),
    ("part_why.reikocars.oil_cooler", "Cools the oil as well, which lasts longer for it. An engine that's cooled by air wants one most."),
    # What the parts say about themselves.
    ("part_stat.reikocars.cooling.sheds", "Heat its fins let go of: %s%%"),
    ("part_stat.reikocars.cooling.rows", "Up to %s rows of tubes, %s cm deep each"),
    ("part_stat.reikocars.cooling.seams", "Its seams hold %s bar"),
    ("part_stat.reikocars.cooling.no_fan", "No fan"),
    ("part_stat.reikocars.cooling.fan", "Fan: %s cm, %s blades"),
    ("part_stat.reikocars.cooling.fans", "Two fans: %s cm, %s blades each"),
    ("part_stat.reikocars.cooling.spun.1", "Turned by the engine, all the time"),
    ("part_stat.reikocars.cooling.spun.2", "Turned by the engine, and lets go when it isn't wanted"),
    ("part_stat.reikocars.cooling.spun.3", "Has a motor, so it fits any car, and runs on after you park"),
    ("part_stat.reikocars.cooling.moves", "Air it moves: %s%%"),
    ("part_stat.reikocars.cooling.covers", "Lets the fan pull through %s%% of the radiator"),
    ("part_stat.reikocars.cooling.wind", "Wind that gets through: %s%%"),
    ("part_stat.reikocars.cooling.cap", "Holds %s bar in"),
    ("part_stat.reikocars.cooling.good_for", "Good for %s hp, %s in the wind"),
    ("part_stat.reikocars.cooling.boils", "Boils at %s°C"),
    ("part_stat.reikocars.cooling.returns", "Gives back %s%% of what boils over"),
    ("part_stat.reikocars.cooling.returns_all", "Gives back every drop that boils over"),
    ("part_stat.reikocars.cooling.pump.1", "Turned by a belt, as fast as the engine goes"),
    ("part_stat.reikocars.cooling.pump.3", "Has a motor: just as much at any speed"),
    ("part_stat.reikocars.cooling.flows", "Water it moves: %s%%"),
    ("part_stat.reikocars.cooling.froths", "Makes froth from %s rpm, at %s mm across"),
    ("part_stat.reikocars.cooling.impeller", "Impeller: %s"),
    ("part_stat.reikocars.cooling.melts", "Keeps the engine at %s°C or more"),
    ("part_stat.reikocars.cooling.never_shut", "Never shuts, so the engine takes long to warm up"),
    ("part_stat.reikocars.cooling.calms", "The engine knocks later"),
    ("part_stat.reikocars.cooling.knocks", "The engine knocks sooner"),
    ("part_stat.reikocars.cooling.holds", "Hold %s bar"),
    ("part_stat.reikocars.cooling.oil_air", "Cools the oil with the wind"),
    ("part_stat.reikocars.cooling.oil_fan", "Cools the oil, standing still as well"),
    ("part_stat.reikocars.cooling.oil_wet", "Cools the oil with what's in the radiator"),
    ("part_stat.reikocars.cooling.oil_takes", "Takes up to %s%% of the heat, or %s%% if the engine's air-cooled"),
    ("part_stat.reikocars.cooling.oil_lasts", "Oil lasts %s%% longer"),
    ("part_stat.reikocars.cooling.current", "Power it draws: %s%%"),
    ("part_stat.reikocars.cooling.bench", "Made to your own size on a Cooling Bench"),
    # Sizes.
    ("cooling.reikocars.size.core", "%s x %s cm, rows: %s, fins to the inch: %s"),
    ("cooling.reikocars.size.fan", "%s cm, %s blades at %s°"),
    ("cooling.reikocars.size.impeller", "%s mm"),
    ("cooling.reikocars.size.hose", "%s mm"),
    ("cooling.reikocars.size.oil", "%s plates, %s cm wide"),
    ("cooling.reikocars.solder.factory", "Soldered as it came"),
    ("cooling.reikocars.solder.leaks", "Leaks! Solder it on a Cooling Bench"),
    ("cooling.reikocars.solder.good", "Tight"),
    ("cooling.reikocars.solder.fine", "Tight, with solder like a mirror: holds a quarter more"),
    ("item.reikocars.part.in_cooling", "Goes on a radiator or water pump you build, on an Engine Stand"),
    ("item.reikocars.part.as_it_came.cooling", "%s, as it came. Change that on a Cooling Bench"),
    ("item.reikocars.part.made_to.cooling", "Made to %s"),
    # Putting them on.
    ("custom.reikocars.goes_in_cooling.radiator", "The %s goes on a radiator you build. Put its core on an Engine Stand to fit it."),
    ("custom.reikocars.goes_in_cooling.pump", "The %s goes in a water pump's body. Put one on an Engine Stand to fit it."),
    ("custom.reikocars.fan_too_big", "A %s cm fan won't fit behind the %s: there's room for %s cm. Cut it on a Cooling Bench."),
    ("custom.reikocars.no_water_in_it", "This engine's cooled by air, so there's no water for the %s."),
    ("custom.reikocars.radiator_too_big.0", "The %s is %s cm wide, and there's only %s cm for it."),
    ("custom.reikocars.radiator_too_big.1", "The %s is %s cm tall, and there's only %s cm for it."),
    ("custom.reikocars.fan_wants_engine", "The %s has to have the engine right behind it to turn it. On this one, only a fan with a motor will do."),
    ("custom.reikocars.drips", "There's coolant dripping out. Look at the radiator and the hoses!"),
    ("custom.reikocars.hose_burst", "BANG! A coolant hose burst. Stop, tighten them again, and fill it up."),
    ("custom.reikocars.hose_split", "BANG! One of the hoses it came with split. That cap's too much for them."),
    ("custom.reikocars.seam_split", "BANG! A seam of the radiator let go. It wants soldering again."),
    # What it comes to on a car.
    ("custom.reikocars.cooling.runs", "Runs at %s°C in traffic, %s°C in town, %s°C flat out. Boils at %s°C"),
    ("custom.reikocars.cooling.runs_dry", "Runs at %s°C flat out. Overheats at %s°C"),
    ("custom.reikocars.cooling.runs_flat_out", "Runs at %s°C flat out. Boils at %s°C"),
    ("custom.reikocars.cooling.takes_pump", "Turning the water pump takes %s hp"),
    ("custom.reikocars.cooling.takes", "Turning the fan and the water pump takes %s hp"),
    ("custom.reikocars.cooling.loose_hoses", "The coolant hoses are loose"),
    ("custom.reikocars.cooling.strains", "The cap keeps %s bar in, and the hoses only hold %s. One will burst"),
    ("custom.reikocars.cooling.leaks", "The radiator leaks. Solder it on a Cooling Bench"),
    ("custom.reikocars.cooling.weeps", "The radiator's seams only hold %s bar, and the cap keeps more in"),
] + [(f"custom.reikocars.cooling.hot.{when}.{why}", start + says) for when, start in WHEN.items() for why, says in HOT.items()] + [
    # The bench.
    ("gui.reikocars.cooling_bench.needs", "Hold a radiator's core, a fan, an impeller, coolant hoses or an oil cooler"),
    ("gui.reikocars.cooling_bench.dressed", "Take what's on it off first, on an Engine Stand"),
    ("gui.reikocars.cooling_bench.same", "It's that size already"),
    ("gui.reikocars.cooling_bench.no_metal", "You need %s x %s"),
    ("gui.reikocars.cooling_bench.cost", "Takes %s x %s"),
    ("gui.reikocars.cooling_bench.done", "%s, made to %s"),
    ("gui.reikocars.cooling_bench.is_now", "%s: %s"),
    ("gui.reikocars.cooling_bench.dim.core.wide", "Width: %s cm"),
    ("gui.reikocars.cooling_bench.dim.core.tall", "Height: %s cm"),
    ("gui.reikocars.cooling_bench.dim.core.rows", "Rows of tubes: %s"),
    ("gui.reikocars.cooling_bench.dim.core.fins", "Fins to the inch: %s"),
    ("gui.reikocars.cooling_bench.dim.fan.across", "Across: %s cm"),
    ("gui.reikocars.cooling_bench.dim.fan.blades", "Blades: %s"),
    ("gui.reikocars.cooling_bench.dim.fan.pitch", "Twist: %s°"),
    ("gui.reikocars.cooling_bench.dim.impeller.across", "Across: %s mm"),
    ("gui.reikocars.cooling_bench.dim.hose.bore", "Inside: %s mm"),
    ("gui.reikocars.cooling_bench.dim.oil.plates", "Plates: %s"),
    ("gui.reikocars.cooling_bench.dim.oil.wide", "Width: %s cm"),
    ("gui.reikocars.cooling_bench.make.core", "Cut it"),
    ("gui.reikocars.cooling_bench.make.fan", "Make it"),
    ("gui.reikocars.cooling_bench.make.impeller", "Cut it"),
    ("gui.reikocars.cooling_bench.make.hose", "Make them"),
    ("gui.reikocars.cooling_bench.make.oil", "Stack it"),
    ("gui.reikocars.cooling_bench.finish", "Done"),
    ("gui.reikocars.cooling_bench.covers", "Face: %s square dm"),
    ("gui.reikocars.cooling_bench.thick", "%s cm deep"),
    ("gui.reikocars.cooling_bench.weighs", "Weighs %s kg"),
    ("gui.reikocars.cooling_bench.fan_room", "Room for a %s cm fan, or two of %s"),
    ("gui.reikocars.cooling_bench.wants_fan", "With a good fan: %s hp"),
    ("gui.reikocars.cooling_bench.wants_wind", "With all the wind: %s hp"),
    ("gui.reikocars.cooling_bench.metal", "Metal for it: %s ingots"),
    ("gui.reikocars.cooling_bench.room", "%s has room for %s x %s cm"),
    ("gui.reikocars.cooling_bench.moves", "Air it moves: %s%%"),
    ("gui.reikocars.cooling_bench.best_pitch.less", "More twist would move more"),
    ("gui.reikocars.cooling_bench.best_pitch.right", "About the best twist there is"),
    ("gui.reikocars.cooling_bench.best_pitch.more", "So twisted that it only stirs"),
    ("gui.reikocars.cooling_bench.current", "Power it draws: %s%%"),
    ("gui.reikocars.cooling_bench.takes", "Takes %s hp to turn, %s hp at high revs"),
    ("gui.reikocars.cooling_bench.core_for", "Wants a core of at least %s x %s cm"),
    ("gui.reikocars.cooling_bench.core_for_two", "The two want a core at least %s cm tall and %s wide"),
    ("gui.reikocars.cooling_bench.carries_low", "Idling: %s hp of heat"),
    ("gui.reikocars.cooling_bench.carries_high", "At 3,000 rpm: %s hp"),
    ("gui.reikocars.cooling_bench.froths", "Makes froth from %s rpm"),
    ("gui.reikocars.cooling_bench.pump_takes", "Takes %s hp at 6,000 rpm"),
    ("gui.reikocars.cooling_bench.carries", "Carry %s hp of heat"),
    ("gui.reikocars.cooling_bench.holds", "Hold %s bar"),
    ("gui.reikocars.cooling_bench.oil_sheds", "Cools up to %s hp of heat, out in the wind"),
    ("gui.reikocars.cooling_bench.oil_most", "Never more than %s%% of the engine's, or %s%% if that's air-cooled"),
    ("gui.reikocars.cooling_bench.no_car", "Bring a car up to the bench, and this shows how warm it'll run at every speed."),
    ("gui.reikocars.cooling_bench.not_on", "This won't go on the %s that's here."),
    ("gui.reikocars.cooling_bench.core_too_small", "The core on the %s that's here is too small for that."),
    ("gui.reikocars.cooling_bench.boils", "boils at %s°C"),
    ("gui.reikocars.cooling_bench.standing", "standing: %s°C"),
    ("gui.reikocars.cooling_bench.flat_out", "flat out: %s°C"),
    ("gui.reikocars.cooling_bench.how.solder", "Hold the torch on a tube. When its gauge is in the green, let go: that's when the solder runs in."),
    ("gui.reikocars.cooling_bench.how.beside", "The ones next to it warm up too, so watch where they start."),
    ("gui.reikocars.cooling_bench.how.again", "Not right? Heat it and do it again."),
    ("gui.reikocars.cooling_bench.tight", "Tight: %s of %s"),
    ("gui.reikocars.cooling_bench.gas", "Gas for %s more goes"),
    ("gui.reikocars.cooling_bench.no_gas", "The torch is empty. See what you've got"),
    ("service.reikocars.live.fan_none", "there isn't one"),
    ("subtitles.reikocars.cooling_bench.cut", "Cooling Bench cuts"),
    ("subtitles.reikocars.cooling_bench.bend", "Metal's hammered into shape"),
    ("subtitles.reikocars.cooling_bench.solder", "Solder sizzles"),
    ("subtitles.reikocars.cooling.fan", "Radiator fan whirs"),
    ("subtitles.reikocars.cooling.burst", "Coolant hose bursts"),
    ("jei.reikocars.about.cooling_bench", "Hold a radiator's core, a fan, an impeller, coolant hoses or an oil cooler and right-click it to make that to your own size. Park a car next to it, and it draws how warm that car will run from standing still to flat out: "
     "blue with what you're making, amber as it is now, and red where it'd boil. A core that's been cut has to be soldered: hold the torch on each tube till it's in the green, and let go."),
]

# How far off each is heard, in blocks.
SOUNDS = {"cooling_bench.cut": 16, "cooling_bench.bend": 16, "cooling_bench.solder": 8, "cooling.fan": 14, "cooling.burst": 40}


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
    name = "cooling_bench"
    write(f"{ASSETS}/blockstates/{name}.json", {"variants": {f"facing={way}": {"model": f"reikocars:block/{name}"} | ({"y": y} if y else {})
                                                             for way, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
    write(f"{DATA}/loot_table/blocks/{name}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"reikocars:blocks/{name}"})
    key = {"I": {"tag": "c:ingots/iron"}, "G": {"tag": "c:gears/iron"}, "C": {"tag": "c:ingots/copper"}, "T": {"item": "minecraft:flint_and_steel"}, "B": {"tag": "c:storage_blocks/copper"},
           "L": {"tag": "c:dyes/cyan"}}
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": ["TLG", "CCC", "IBI"], "result": {"count": 1, "id": f"reikocars:{name}"}})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    if f"reikocars:{name}" not in tag["values"]:
        tag["values"].append(f"reikocars:{name}")
    write(path, tag)


if __name__ == "__main__":
    words()
    sounds()
    bench()
