"""Everything about turbos that are built by hand that isn't code or a shape: words, sounds, and the Turbo Bench's recipe, block states and what it drops:
python3 tools/turbo/assets.py

The parts are in tools/custom/turbolist.py, their shapes in tools/models/custom_turbo.py and the bench's in tools/models/turbobench.py; the sounds themselves
are made by tools/sounds/turbo.py.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")

WORDS = [
    ("block.reikocars.turbo_bench", "Turbo Bench"),
    ("part_group.reikocars.turbo", "Turbos"),
    ("part_slot.reikocars.turbo_bearings", "Turbo Bearings"),
    ("part_slot.reikocars.turbine_wheel", "Turbine Wheel"),
    ("part_slot.reikocars.compressor_wheel", "Compressor Wheel"),
    ("part_slot.reikocars.turbine_housing", "Turbine Housing"),
    ("part_slot.reikocars.compressor_cover", "Compressor Cover"),
    ("part_slot.reikocars.wastegate", "Wastegate"),
    ("part_slot.reikocars.charge_pipes", "Charge Pipes"),
    ("part_slot.reikocars.intercooler", "Intercooler"),
    ("part_slot.reikocars.blow_off", "Blow-Off Valve"),
    ("machining.reikocars.blades", "Mill the blades"),
    # What the parts say about themselves.
    ("part_stat.reikocars.takes_wheels", "Takes wheels from %s to %s mm"),
    ("part_stat.reikocars.spools", "Spins up quicker: %s%%"),
    ("part_stat.reikocars.wants_exhaust", "Exhaust it wants: %s%%"),
    ("part_stat.reikocars.wheel_weight", "Wheel weight: %s%%"),
    ("part_stat.reikocars.wheel_speed", "Speed it stands: %s%%"),
    ("part_stat.reikocars.wheel_air", "Air it moves: %s%%"),
    ("part_stat.reikocars.wheel_exhaust", "Exhaust it lets by: %s%%"),
    ("part_stat.reikocars.passage", "Passage: %s A/R (small wakes early, big breathes)"),
    ("part_stat.reikocars.surges", "Room before it surges: %s%%"),
    ("part_stat.reikocars.whistles", "Whistles"),
    ("part_stat.reikocars.springs", "Boost: %s to %s psi"),
    ("part_stat.reikocars.lets", "Holds boost steady up to %s hp"),
    ("part_stat.reikocars.bursts", "Hoses hold %s psi"),
    ("part_stat.reikocars.soaks", "Takes out up to %s%% of the heat"),
    ("part_stat.reikocars.core", "Cools air for %s hp with ease"),
    ("part_stat.reikocars.room", "Air to fill it: %s l"),
    ("part_stat.reikocars.lets_go.1", "Lift, and the air goes round again"),
    ("part_stat.reikocars.lets_go.2", "Lift, and the air goes out with a hiss"),
    ("part_stat.reikocars.lets_go.3", "Lift, and the turbo keeps spinning. Burns 35%% more fuel"),
    ("part_stat.reikocars.adjusts_boost", "Boost can be set on a Dyno or from a Tuning Laptop"),
    ("part_stat.reikocars.turbo_wheels", "Wheels: %s mm in, %s mm out"),
    ("part_stat.reikocars.turbo_feeds", "Air for up to %s hp"),
    ("part_stat.reikocars.turbo_wakes", "Full boost once the engine makes %s hp by itself"),
    ("part_stat.reikocars.turbo_takes", "Spins up in about %s s on a middling engine"),
    ("turbo.reikocars.balanced.factory", "balanced as it came"),
    ("turbo.reikocars.balanced.rough", "not balanced"),
    ("turbo.reikocars.balanced.good", "well balanced"),
    ("turbo.reikocars.balanced.dead", "dead true"),
    ("item.reikocars.part.in_turbo", "Goes in a turbo core, on an Engine Stand"),
    ("item.reikocars.part.as_it_came.wheel", "As it came: fits any turbo core. Cut it to size on a Turbo Bench"),
    ("item.reikocars.part.as_it_came.pipe", "%s across, as they came. Change that on a Turbo Bench"),
    ("item.reikocars.part.as_it_came.core", "%s thick, as it came. Change that on a Turbo Bench"),
    ("item.reikocars.part.made_to.wheel", "Cut to %s"),
    ("item.reikocars.part.made_to.pipe", "%s across"),
    ("item.reikocars.part.made_to.core", "%s thick"),
    # Putting them on.
    ("custom.reikocars.goes_in_turbo", "The %s goes inside a turbo core. Put one on an Engine Stand to fit it."),
    ("custom.reikocars.wheel_size", "A %s mm wheel won't go in the %s: it takes %s to %s mm. Cut it on a Turbo Bench."),
    ("custom.reikocars.no_pipes", "The %s sits right on the engine: there's nowhere for pipes to go"),
    ("custom.reikocars.no_room_for_pipes", "There's no room for the %s and its pipes in this car"),
    # What one comes to on a car.
    ("custom.reikocars.boost", "Turbo: %s psi, awake from %s rpm, takes %s s"),
    ("custom.reikocars.boost_never", "The turbo hardly turns: it's far too big for this engine"),
    ("custom.reikocars.boost_spins", "Its wheels spin %s%% too fast. Turn the boost down, or fit bigger ones"),
    ("custom.reikocars.boost_small", "The turbo's out of breath at the top"),
    ("custom.reikocars.boost_surges", "It surges from %s to %s rpm: the compressor wheel's too big"),
    ("custom.reikocars.boost_creeps", "Boost creeps past the %s psi it's set to. It wants a bigger wastegate"),
    ("custom.reikocars.boost_backs", "The exhaust backs up behind the turbine"),
    ("custom.reikocars.boost_bursts", "That's more than the charge pipes hold: they're good for %s psi"),
    ("custom.reikocars.no_boost.unfinished", "No boost: the turbo has parts missing"),
    ("custom.reikocars.no_boost.no_pipes", "No boost: the turbo has no charge pipes"),
    ("custom.reikocars.no_boost.loose_pipes", "No boost: the charge pipes are loose"),
    ("custom.reikocars.pipe_off", "A hose came off the %s! Tighten them to get your boost back"),
    ("custom.reikocars.wheel_burst", "The %s burst!"),
    ("custom.reikocars.wheel_burst.eaten", "The %s burst, and the engine swallowed the bits!"),
    # The bench.
    ("gui.reikocars.turbo_bench.needs", "Hold a turbo's wheel, charge pipes or an intercooler"),
    ("gui.reikocars.turbo_bench.same", "It's that size already"),
    ("gui.reikocars.turbo_bench.no_metal.wheel", "You need an iron ingot"),
    ("gui.reikocars.turbo_bench.no_metal.pipe", "You need an iron ingot"),
    ("gui.reikocars.turbo_bench.no_metal.core", "You need a copper ingot"),
    ("gui.reikocars.turbo_bench.cost.wheel", "One iron ingot a cut. It'll want balancing after"),
    ("gui.reikocars.turbo_bench.cost.pipe", "One iron ingot each time"),
    ("gui.reikocars.turbo_bench.cost.core", "One copper ingot each time"),
    ("gui.reikocars.turbo_bench.size.wheel", "Wheel: %s"),
    ("gui.reikocars.turbo_bench.size.pipe", "Pipes: %s across"),
    ("gui.reikocars.turbo_bench.size.core", "Core: %s thick"),
    ("gui.reikocars.turbo_bench.make.wheel", "Cut"),
    ("gui.reikocars.turbo_bench.make.pipe", "Bend"),
    ("gui.reikocars.turbo_bench.make.core", "Build"),
    ("gui.reikocars.turbo_bench.done", "%s, made to %s"),
    ("gui.reikocars.turbo_bench.balance", "Done balancing"),
    ("gui.reikocars.turbo_bench.balanced", "%s: %s"),
    ("gui.reikocars.turbo_bench.out", "Out by %s g"),
    ("gui.reikocars.turbo_bench.how", "The heavy side stops at the bottom. Click there to grind, right-click for less"),
    ("gui.reikocars.turbo_bench.thin", "There's no more metal to spare. Cut it again to start over"),
    ("gui.reikocars.turbo_bench.feeds", "Air for %s hp"),
    ("gui.reikocars.turbo_bench.wakes", "Wakes at %s hp"),
    ("gui.reikocars.turbo_bench.lets_by", "Lets %s hp out"),
    ("gui.reikocars.turbo_bench.spins_up", "Spins up in %s s"),
    ("gui.reikocars.turbo_bench.bursts", "Bursts at %s rpm"),
    ("gui.reikocars.turbo_bench.fits", "Fits: %s"),
    ("gui.reikocars.turbo_bench.lets_through", "Lets %s hp through before they get in the way"),
    ("gui.reikocars.turbo_bench.room", "Air to fill it: %s l"),
    ("gui.reikocars.turbo_bench.cools", "Takes out %s%% of the heat at %s hp"),
    ("subtitles.reikocars.turbo.whine", "Turbo whistles"),
    ("subtitles.reikocars.turbo.flutter", "Turbo flutters"),
    ("subtitles.reikocars.turbo.recirculate", "Air puffs"),
    ("subtitles.reikocars.turbo.blow_off", "Blow-off valve hisses"),
    ("subtitles.reikocars.turbo.bang", "Exhaust bangs"),
    ("subtitles.reikocars.turbo.pipe_off", "Hose pops off"),
    ("subtitles.reikocars.turbo.burst", "Turbo bursts"),
    ("subtitles.reikocars.turbo_bench.cut", "Turbo Bench cuts"),
    ("subtitles.reikocars.turbo_bench.grind", "Grinder touches metal"),
    ("jei.reikocars.about.turbo_bench", "Hold a turbine wheel, a compressor wheel, charge pipes or an intercooler and right-click it to make that to your own size. Small wheels wake up early, big ones feed more power at the top. A wheel that's been cut wants balancing: it rolls until its heavy side is at the bottom, and that's where to grind. One that's dead true can be spun faster and spins up sooner."),
]

# How far off each is heard, in blocks.
SOUNDS = {"turbo.whine": 24, "turbo.flutter": 32, "turbo.recirculate": 16, "turbo.blow_off": 48, "turbo.bang": 64, "turbo.pipe_off": 32, "turbo.burst": 48, "turbo_bench.cut": 16,
          "turbo_bench.grind": 8}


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
    name = "turbo_bench"
    write(f"{ASSETS}/blockstates/{name}.json", {"variants": {f"facing={way}": {"model": f"reikocars:block/{name}"} | ({"y": y} if y else {})
                                                             for way, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
    write(f"{DATA}/loot_table/blocks/{name}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"reikocars:blocks/{name}"})
    key = {"I": {"tag": "c:ingots/iron"}, "G": {"tag": "c:gears/iron"}, "C": {"tag": "c:ingots/copper"}, "R": {"tag": "c:dusts/redstone"}, "B": {"tag": "c:storage_blocks/iron"},
           "L": {"tag": "c:dyes/blue"}, "S": {"item": "minecraft:grindstone"}}
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": ["GLS", "CRC", "IBI"], "result": {"count": 1, "id": f"reikocars:{name}"}})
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
