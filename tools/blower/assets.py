"""Everything about superchargers that are built by hand that isn't code or a shape: words, sounds, and the Blower Bench's recipe, block states and what it drops:
python3 tools/blower/assets.py

The parts are in tools/custom/blowerlist.py, their shapes in tools/models/custom_blower.py and the bench's in tools/models/blowerbench.py; the sounds themselves
are made by tools/sounds/blower.py.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")

WORDS = [
    ("block.reikocars.blower_bench", "Blower Bench"),
    ("part_group.reikocars.blower", "Superchargers"),
    ("part_slot.reikocars.blower_bearings", "Supercharger Bearings"),
    ("part_slot.reikocars.blower_rotors", "Rotors"),
    ("part_slot.reikocars.blower_gears", "Timing Gears"),
    ("part_slot.reikocars.blower_nose", "Drive Snout"),
    ("part_slot.reikocars.blower_base", "Blower Manifold"),
    ("part_slot.reikocars.blower_bypass", "Bypass or Burst Panel"),
    ("part_slot.reikocars.crank_pulley", "Crank Pulley"),
    ("part_slot.reikocars.blower_pulley", "Blower Pulley"),
    ("part_slot.reikocars.blower_belt", "Blower Belt"),
    ("machining.reikocars.races", "Cut the races"),
    # What the parts say about themselves.
    ("part_stat.reikocars.blower_wheel", "Wheel: %s mm"),
    ("part_stat.reikocars.blower_rotors", "Rotors: %s long, %s, twisted %s degrees"),
    ("part_stat.reikocars.blower_gap", "Between them: %s thousandths, %s"),
    ("part_stat.reikocars.blower_litres", "Air each time round: %s l"),
    ("part_stat.reikocars.blower_suits", "Suits an engine of about %s l"),
    ("part_stat.reikocars.blower_turns", "Good for %s rpm"),
    ("part_stat.reikocars.snout", "Its shaft takes %s hp"),
    ("part_stat.reikocars.takes_rotors", "Takes rotors from %s to %s inches long"),
    ("part_stat.reikocars.blower_drag", "Power it takes to turn: %s%%"),
    ("part_stat.reikocars.blower_speed", "Speed it stands: %s%%"),
    ("part_stat.reikocars.blower_slack", "Lets the rotors move %s thousandths"),
    ("part_stat.reikocars.blower_grows", "Grow %s thousandths for every 100 degrees"),
    ("part_stat.reikocars.blower_slips", "Air that gets back past them: %s%%"),
    ("part_stat.reikocars.blower_soft", "Can touch without coming to harm"),
    ("part_stat.reikocars.whines_much", "Howls"),
    ("part_stat.reikocars.whines", "Whines"),
    ("part_stat.reikocars.whines_little", "Hardly makes a sound"),
    ("part_stat.reikocars.blower_rests", "Stands still when you're taking it easy, and saves fuel"),
    ("part_stat.reikocars.blower_saves", "Burns less fuel when you're only cruising"),
    ("part_stat.reikocars.blower_panel", "Gives way when the engine backfires, instead of the rotors"),
    ("part_stat.reikocars.bites", "Holds on to a belt: %s%%"),
    ("part_stat.reikocars.carries", "Turns up to %s hp worth of supercharger"),
    ("part_stat.reikocars.belt_ribs", "Slips when it's asked for more"),
    ("part_stat.reikocars.belt_teeth", "Never slips. Snaps when it's asked for more"),
    ("blower.reikocars.lobes.two", "2 lobes"),
    ("blower.reikocars.lobes.three", "3 lobes"),
    ("blower.reikocars.lobes.four", "4 lobes"),
    ("blower.reikocars.lobes.three_five", "3 and 5 screw"),
    ("blower.reikocars.lobes.four_six", "4 and 6 screw"),
    ("blower.reikocars.lobes.five_seven", "5 and 7 screw"),
    ("blower.reikocars.even.dead", "dead even"),
    ("blower.reikocars.even.good", "near enough even"),
    ("blower.reikocars.even.rough", "with high spots"),
    ("item.reikocars.part.in_blower", "Goes in a supercharger case, on an Engine Stand"),
    ("item.reikocars.part.as_it_came.pulley", "%s across, as it came. Turn it to size on a Blower Bench"),
    ("item.reikocars.part.as_it_came.rotors", "As they came: they fit any case with rotors or screws. Cut your own on a Blower Bench"),
    ("item.reikocars.part.made_to.pulley", "Turned to %s across"),
    ("item.reikocars.part.made_to.rotors", "Cut %s long, %s, twisted %s degrees"),
    ("item.reikocars.part.made_to.gap", "Fitted %s thousandths apart, %s"),
    # Putting them on.
    ("custom.reikocars.goes_in_blower", "The %s goes inside a supercharger case. Put one on an Engine Stand to fit it."),
    ("custom.reikocars.no_belt_on_motors", "An electric motor has nothing to put a %s on"),
    ("custom.reikocars.only_hand_built", "The %s goes with a supercharger you've built up yourself. The %s has its own."),
    ("custom.reikocars.rotors_screw", "Those are screws, and the %s takes rotors. Cut a pair with lobes on a Blower Bench."),
    ("custom.reikocars.rotors_plain", "The %s takes a pair of screws. Cut some on a Blower Bench."),
    ("custom.reikocars.rotors_length", "Rotors %s long won't go in the %s: it takes %s\" to %s\". Cut a pair on a Blower Bench."),
    # What one comes to on a car.
    ("custom.reikocars.blown", "Supercharger: %s psi, %s of it already there at %s rpm, takes %s hp to turn"),
    ("custom.reikocars.blown_never", "It hardly blows. Fit longer rotors, or a smaller pulley on the supercharger"),
    ("custom.reikocars.blown_shears", "That's more than its shaft takes: it's good for %s hp"),
    ("custom.reikocars.blown_slips", "The belt slips from %s rpm. It wants a wider one, or pulleys that bite"),
    ("custom.reikocars.blown_snaps", "The belt's pulling %s%% more than it should. It'll snap"),
    ("custom.reikocars.blown_spins", "It turns %s%% too fast. Fit a bigger pulley on it, or a smaller one on the crankshaft"),
    ("custom.reikocars.blown_touches", "Once it's hot, the rotors touch. They want more room between them"),
    ("custom.reikocars.blown_rough", "The rotors have high spots. Fit them on a Blower Bench"),
    ("custom.reikocars.not_blown.unfinished", "No boost: the supercharger has parts missing"),
    ("custom.reikocars.not_blown.no_pulleys", "No boost: it wants a pulley on the crankshaft and one on the supercharger"),
    ("custom.reikocars.not_blown.no_belt", "No boost: there's no belt to turn it"),
    ("custom.reikocars.not_blown.loose_belt", "No boost: the belt or a pulley is loose"),
    ("custom.reikocars.not_blown.loose_pipes", "No boost: the charge pipes are loose"),
    ("custom.reikocars.not_blown.no_pipes", "No boost: this kind wants charge pipes"),
    ("custom.reikocars.belt_snapped", "The %s snapped! The supercharger's just along for the ride now"),
    ("custom.reikocars.snout_sheared", "The %s sheared off, pulley and all!"),
    ("custom.reikocars.blower_bearings", "The %s gave out! The supercharger went too fast for them"),
    ("custom.reikocars.rotors_seized", "The %s got hot, met in the middle and seized! They took the belt with them"),
    ("custom.reikocars.rotors_rubbed", "The rotors touched. They've rubbed themselves a bit more room: %s thousandths now"),
    ("custom.reikocars.backfire_panel", "The engine backfired, and the %s gave way like it's meant to. Put a new one in"),
    ("custom.reikocars.backfire", "The engine backfired through the supercharger! There's nothing left of the %s"),
    # The bench.
    ("gui.reikocars.blower_bench.needs", "Hold a pair of rotors or a pulley"),
    ("gui.reikocars.blower_bench.same", "It's that size already"),
    ("gui.reikocars.blower_bench.same_cut", "They're cut like that already"),
    ("gui.reikocars.blower_bench.no_metal", "You need an iron ingot"),
    ("gui.reikocars.blower_bench.cost.rotors", "One iron ingot a cut. They'll want fitting after"),
    ("gui.reikocars.blower_bench.cost.pulley", "One iron ingot each time"),
    ("gui.reikocars.blower_bench.size", "Pulley: %s across"),
    ("gui.reikocars.blower_bench.length", "Rotors: %s long"),
    ("gui.reikocars.blower_bench.twist", "Twist: %s degrees"),
    ("gui.reikocars.blower_bench.make.rotors", "Cut"),
    ("gui.reikocars.blower_bench.make.pulley", "Turn"),
    ("gui.reikocars.blower_bench.cut", "%s, freshly cut. Now fit them to each other"),
    ("gui.reikocars.blower_bench.turned", "%s, turned to %s"),
    ("gui.reikocars.blower_bench.fitted", "%s, fitted %s thousandths apart, %s"),
    ("gui.reikocars.blower_bench.round", "All round"),
    ("gui.reikocars.blower_bench.done", "Done"),
    ("gui.reikocars.blower_bench.gap", "Gap: %s thou"),
    ("gui.reikocars.blower_bench.off", "Uneven by %s"),
    ("gui.reikocars.blower_bench.how", "Scroll to turn them. Click to grind where it's tight, right-click for less"),
    ("gui.reikocars.blower_bench.thin", "There's no more metal to spare. Cut them again to start over"),
    ("gui.reikocars.blower_bench.suits", "For about %s l of engine in a %s"),
    ("gui.reikocars.blower_bench.fits_none", "No case takes a pair like that"),
    ("gui.reikocars.blower_bench.well", "Does its work %s%% as well as could be"),
    ("gui.reikocars.blower_bench.home", "Most at home at %s psi"),
    ("gui.reikocars.blower_bench.twisted", "Past %s degrees, air gets straight through"),
    ("gui.reikocars.blower_bench.leaks_much", "A lot gets back past them at low revs"),
    ("gui.reikocars.blower_bench.leaks", "Some gets back past them at low revs"),
    ("gui.reikocars.blower_bench.leaks_little", "Little gets back past them"),
    ("gui.reikocars.blower_bench.room.tight", "They'll touch when hot"),
    ("gui.reikocars.blower_bench.room.close", "Close, for low boost"),
    ("gui.reikocars.blower_bench.room.safe", "Safe for most"),
    ("gui.reikocars.blower_bench.room.loose", "Loose. It leaks"),
    ("gui.reikocars.blower_bench.ratio", "Turns a %s blower pulley %s times"),
    ("gui.reikocars.blower_bench.ratio_crank", "With %s on the crank: %s turns"),
    ("gui.reikocars.blower_bench.wraps", "Belt holds on to it: %s%%"),
    ("subtitles.reikocars.blower.squeal", "Belt squeals"),
    ("subtitles.reikocars.blower.belt_snap", "Belt snaps"),
    ("subtitles.reikocars.blower.clutch", "Clutch clicks"),
    ("subtitles.reikocars.blower.scrape", "Rotors scrape"),
    ("subtitles.reikocars.blower.seize", "Supercharger seizes"),
    ("subtitles.reikocars.blower.backfire", "Engine backfires"),
    ("subtitles.reikocars.blower_bench.cut", "Blower Bench cuts"),
    ("subtitles.reikocars.blower_bench.turn", "Rotors turn"),
    ("jei.reikocars.about.blower_bench", "Hold a pair of rotors or a pulley and right-click it. Rotors are cut to the length, the lobes and the twist you ask for, and then fitted to each other: scroll to turn them, watch the gauge, and click to grind where they're too close. Close rotors blow better, but metal grows when it gets hot. A big pulley on the crankshaft and a small one on the supercharger make it blow harder, and harder on the belt."),
]

# How far off each is heard, in blocks.
SOUNDS = {"blower.squeal": 32, "blower.belt_snap": 48, "blower.clutch": 12, "blower.scrape": 24, "blower.seize": 48, "blower.backfire": 80, "blower_bench.cut": 16, "blower_bench.turn": 8}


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
    name = "blower_bench"
    write(f"{ASSETS}/blockstates/{name}.json", {"variants": {f"facing={way}": {"model": f"reikocars:block/{name}"} | ({"y": y} if y else {})
                                                             for way, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
    write(f"{DATA}/loot_table/blocks/{name}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"reikocars:blocks/{name}"})
    key = {"I": {"tag": "c:ingots/iron"}, "G": {"tag": "c:gears/iron"}, "C": {"tag": "c:ingots/copper"}, "R": {"tag": "c:dusts/redstone"}, "B": {"tag": "c:storage_blocks/iron"},
           "L": {"tag": "c:dyes/red"}, "S": {"item": "minecraft:grindstone"}}
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": ["GLG", "CSC", "RBI"], "result": {"count": 1, "id": f"reikocars:{name}"}})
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
