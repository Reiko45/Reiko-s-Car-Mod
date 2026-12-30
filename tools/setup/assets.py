"""Everything about setting up a car's suspension that isn't code or a shape: words, recipes, what the rack and its plates drop, their block states and
the picture of the pyrometer: python3 tools/setup/assets.py [folder for a look]

The blocks' shapes are in tools/models/tuning.py, the parts in tools/custom/setuplist.py and their shapes in tools/models/custom_setup.py.
"""
import json
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")

WORDS = [
    ("block.reikocars.alignment_rack", "Alignment Rack"),
    ("block.reikocars.turn_plate", "Turn Plate"),
    ("container.reikocars.alignment_rack", "Alignment Rack"),
    ("item.reikocars.tire_pyrometer", "Tire Pyrometer"),
    ("item.reikocars.tire_pyrometer.tip", "Right-click a tire that's just been driven hard"),
    ("part_slot.reikocars.front_springs", "Front Springs"),
    ("part_slot.reikocars.rear_springs", "Rear Springs"),
    ("part_slot.reikocars.front_shocks", "Front Shocks"),
    ("part_slot.reikocars.rear_shocks", "Rear Shocks"),
    # What the parts say about themselves.
    ("part_stat.reikocars.mounts", "Needs springs and shocks of its own"),
    ("part_stat.reikocars.camber", "Camber: up to %s° either way out of upright"),
    ("part_stat.reikocars.stiff", "Stiffness: %s%% of ordinary springs"),
    ("part_stat.reikocars.damps", "Damping: %s%% of ordinary shocks"),
    ("part_stat.reikocars.antiroll", "Holds the body level: %s%%"),
    ("part_stat.reikocars.antiroll_front", "Holds the front level: %s%%"),
    ("part_stat.reikocars.antiroll_back", "Holds the rear level: %s%%"),
    ("part_stat.reikocars.lock", "Front wheels turn %s° further"),
    ("part_stat.reikocars.rears", "Rear wheels steer too, up to %s°"),
    ("part_stat.reikocars.clicks", "%s clicks to set it by"),
    ("part_stat.reikocars.adjusts_rack", "Set on a bench or an Alignment Rack"),
    ("machining.reikocars.coils", "Wind and turn the coils"),
    ("machining.reikocars.perches", "Face the perches"),
    ("machining.reikocars.valving", "Port the valving"),
    ("custom.reikocars.own_springs", "The %s has its springs and shocks built in"),
    # On the road.
    ("setup.reikocars.knocked", "That knocked your wheel alignment out"),
    ("setup.reikocars.wheel.front_left", "Front left"),
    ("setup.reikocars.wheel.front_right", "Front right"),
    ("setup.reikocars.wheel.rear_left", "Rear left"),
    ("setup.reikocars.wheel.rear_right", "Rear right"),
    ("setup.reikocars.pyrometer.reads", "%s tire: inside %s, middle %s, outside %s"),
    ("setup.reikocars.pyrometer.cold", "%s tire: cold. Drive it hard round some corners first"),
    ("setup.reikocars.pyrometer.even", "Even from edge to edge: this wheel's camber is right"),
    ("setup.reikocars.pyrometer.inside", "Hotter on the inside: it leans in too much. Give it less negative camber"),
    ("setup.reikocars.pyrometer.outside", "Hotter on the outside: it doesn't lean in enough. Give it more negative camber"),
    # What there is to turn besides the wheels.
    ("setup.reikocars.knob.front_height", "Front height"),
    ("setup.reikocars.knob.front_height.about", "How high the front rides. Lower turns sharper, higher clears rough ground."),
    ("setup.reikocars.knob.front_height.needs", "Needs front suspension that can be set for height, such as coilovers"),
    ("setup.reikocars.knob.rear_height", "Rear height"),
    ("setup.reikocars.knob.rear_height.about", "How high the back rides. Lower turns sharper, higher clears rough ground."),
    ("setup.reikocars.knob.rear_height.needs", "Needs rear suspension that can be set for height, such as coilovers"),
    ("setup.reikocars.knob.front_shocks", "Front shocks"),
    ("setup.reikocars.knob.front_shocks.about", "Stiff springs and a heavy car want harder ones. Too soft for the springs, and the front goes on bouncing; too hard, and it skips over bumps. Either way it loses grip."),
    ("setup.reikocars.knob.front_shocks.needs", "Needs adjustable front shocks"),
    ("setup.reikocars.knob.rear_shocks", "Rear shocks"),
    ("setup.reikocars.knob.rear_shocks.about", "Stiff springs and a heavy car want harder ones. Too soft for the springs, and the back goes on bouncing; too hard, and it skips over bumps. Either way it loses grip."),
    ("setup.reikocars.knob.rear_shocks.needs", "Needs adjustable rear shocks"),
    ("setup.reikocars.knob.sway_bars", "Sway bars"),
    ("setup.reikocars.knob.sway_bars.about", "Which end they hold up the harder. More at the back makes the tail come round, more at the front makes the car run wide."),
    ("setup.reikocars.knob.sway_bars.needs", "Needs sway bars that can be set"),
    ("setup.reikocars.knob.steering", "Steering"),
    ("setup.reikocars.knob.steering.about", "Quicker answers the steering wheel sooner. It darts into corners, and gets twitchy at speed."),
    ("setup.reikocars.knob.steering.needs", "Needs a steering rack with a ratio that can be set"),
    ("setup.reikocars.knob.middle", "As it came"),
    ("setup.reikocars.knob.height.more", "%s cm higher"),
    ("setup.reikocars.knob.height.less", "%s cm lower"),
    ("setup.reikocars.knob.shocks.more", "%s harder"),
    ("setup.reikocars.knob.shocks.less", "%s softer"),
    ("setup.reikocars.knob.bars.more", "%s to the back"),
    ("setup.reikocars.knob.bars.less", "%s to the front"),
    ("setup.reikocars.knob.steering.more", "%s quicker"),
    ("setup.reikocars.knob.steering.less", "%s slower"),
    # The rack's screen.
    ("gui.reikocars.alignment.says.no_car", "Park a car next to this rack, with its front wheels on two Turn Plates. Or put it up on a Car Lift."),
    ("gui.reikocars.alignment.says.off_plates", "The front wheels have to stand on Turn Plates, or the car has to be up on a Car Lift."),
    ("gui.reikocars.alignment.says.not_yours", "This car belongs to somebody else."),
    ("gui.reikocars.alignment.factory", "As it came"),
    ("gui.reikocars.alignment.factory.about", "Sets every wheel back to how it was before anybody touched it: straight up, straight ahead, and 4° of caster."),
    ("gui.reikocars.alignment.says.factory", "This car's own suspension can't be set. On a Car Lift, custom suspension can be fitted instead."),
    ("gui.reikocars.alignment.says.no_wheels", "There's nothing to line up yet: this car has no suspension that can be set."),
    ("gui.reikocars.alignment.says.moving", "Stop the car and get out first."),
    ("gui.reikocars.alignment.fixed", "Can't be set"),
    ("gui.reikocars.alignment.both", "Sides: both"),
    ("gui.reikocars.alignment.each", "Sides: each"),
    ("gui.reikocars.alignment.both.about", "Whether setting one wheel sets the one across from it to match. Hold Shift to go five steps at a time."),
    ("gui.reikocars.alignment.straighten", "Straighten"),
    ("gui.reikocars.alignment.straighten.about", "Puts wheels that got knocked back to where you had set them."),
    ("gui.reikocars.alignment.camber", "Camber"),
    ("gui.reikocars.alignment.camber.about", "How far the wheel leans. Negative leans its top in, which keeps the tire flat on the road when the body leans in a corner. Too much, and it grips less and wears its inside edge."),
    ("gui.reikocars.alignment.toe", "Toe"),
    ("gui.reikocars.alignment.toe.about", "Which way the wheel points. Toe-in (positive) keeps the car steady. Toe-out (negative) in front makes it dart into corners. Either one wears tires. At the back, toe-out makes it want to spin."),
    ("gui.reikocars.alignment.caster", "Caster"),
    ("gui.reikocars.alignment.caster.about", "How far the steering leans back. More runs straighter at speed, straightens itself after a corner and catches slides better, but turns in slower."),
    ("gui.reikocars.alignment.goes", "From %s to %s"),
    ("gui.reikocars.alignment.knocked", "Knocked out: you had set it to %s"),
    ("gui.reikocars.alignment.gauge.corner", "Grip"),
    ("gui.reikocars.alignment.gauge.corner.about", "How hard it can corner on a dry road, in g. The mark is where it would be with nothing set."),
    ("gui.reikocars.alignment.gauge.balance", "Balance"),
    ("gui.reikocars.alignment.gauge.balance.about", "Which end lets go first. To the left the front does, and the car runs wide. To the right the back does, and its tail comes round."),
    ("gui.reikocars.alignment.gauge.steady", "Steady"),
    ("gui.reikocars.alignment.gauge.steady.about", "How well it runs straight at speed by itself. To the left, it wanders and you have to keep correcting it."),
    ("gui.reikocars.alignment.gauge.response", "Turn-in"),
    ("gui.reikocars.alignment.gauge.response.about", "How quickly it answers the steering wheel. The mark is an ordinary car."),
    ("gui.reikocars.alignment.gauge.straight", "Traction"),
    ("gui.reikocars.alignment.gauge.straight.about", "How much grip it has left for braking and pulling away. A lot of camber stands the tires on their edges."),
    ("gui.reikocars.alignment.gauge.wear", "Tire wear"),
    ("gui.reikocars.alignment.gauge.wear.about", "How fast it uses up its tires. The mark is an ordinary car."),
    ("gui.reikocars.alignment.balance.even", "Even"),
    ("gui.reikocars.alignment.balance.under", "Runs wide"),
    ("gui.reikocars.alignment.balance.plows", "Plows on"),
    ("gui.reikocars.alignment.balance.over", "Tail-happy"),
    ("gui.reikocars.alignment.balance.spins", "Spins easily"),
    ("gui.reikocars.alignment.steady.wanders", "Wanders"),
    ("gui.reikocars.alignment.steady.nervous", "Nervous"),
    ("gui.reikocars.alignment.steady.fine", "Fine"),
    ("gui.reikocars.alignment.steady.planted", "Planted"),
    ("gui.reikocars.alignment.leans", "Leans"),
    ("gui.reikocars.alignment.leans.about", "The car from the front, going round a right-hand corner as hard as it can: how far the body leans, and how flat that leaves its front tires on the road."),
    ("jei.reikocars.about.alignment_rack", "Sets which way a custom car's wheels point. Park the car with its front wheels on two Turn Plates near it, or on a Car Lift, get out and right-click it. Camber leans the wheels, toe points them in or out, and caster leans the steering back. Shocks, sway bars, height and steering that can be set are there too, and the bars on the right show what it all does to the car."),
    ("jei.reikocars.about.turn_plate", "Put two of these where a car's front wheels will stand, near an Alignment Rack."),
    ("jei.reikocars.about.tire_pyrometer", "Drive a car hard round some corners, stop, get out and right-click a tire with this. It reads the heat at the tire's inside, middle and outside. A hot inside edge wants less negative camber, a hot outside edge wants more, and a hot middle has too much air in it."),
]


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


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
IRON, BLOCK, GEAR, DUST = {"tag": "c:ingots/iron"}, {"tag": "c:storage_blocks/iron"}, {"tag": "c:gears/iron"}, {"tag": "c:dusts/redstone"}
GLASS = {"tag": "c:glass_panes"}
RECIPES = {
    "alignment_rack": ({"I": IRON, "B": BLOCK, "P": GLASS, "S": {"item": "minecraft:spyglass"}, "R": DUST, "D": {"tag": "c:dyes/red"}}, ["SPS", "IRI", "DBD"], 1),
    "turn_plate": ({"I": IRON, "P": {"item": "minecraft:heavy_weighted_pressure_plate"}, "G": GEAR}, [" P ", "IGI"], 2),
    "tire_pyrometer": ({"I": IRON, "C": {"tag": "c:ingots/copper"}, "R": DUST, "P": GLASS}, [" PC", "IRI", " I "], 1),
}
BLOCKS = ("alignment_rack", "turn_plate")


def loot(name):
    entry = {"type": "minecraft:item", "name": f"reikocars:{name}"}
    if name == "alignment_rack":  # (once, for both its halves)
        entry["conditions"] = [{"condition": "minecraft:block_state_property", "block": f"reikocars:{name}", "properties": {"half": "lower"}}]
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": f"reikocars:blocks/{name}"}


def blocks():
    for name in BLOCKS:
        states = {}
        for way, turn in TURNS.items():
            for half in ("lower", "upper") if name == "alignment_rack" else (None,):
                model = {"model": f"reikocars:block/{name}" + ("_upper" if half == "upper" else ""), **({"y": turn} if turn else {})}
                states[f"facing={way}" + (f",half={half}" if half else "")] = model
        write(f"{ASSETS}/blockstates/{name}.json", {"variants": states})
        write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
        write(f"{DATA}/loot_table/blocks/{name}.json", loot(name))
    # The whole console's drawn by its bottom half: its top one has nothing but its specks for when it's broken.
    write(f"{ASSETS}/models/block/alignment_rack_upper.json", {"textures": {"particle": "minecraft:block/red_concrete"}})
    for name, (key, pattern, count) in RECIPES.items():
        write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern, "result": {"count": count, "id": f"reikocars:{name}"}})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    tag["values"] += [f"reikocars:{name}" for name in BLOCKS if f"reikocars:{name}" not in tag["values"]]
    write(path, tag)
    write(f"{ASSETS}/models/item/tire_pyrometer.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": "reikocars:item/tire_pyrometer"}})


# A yellow box with a little screen and a trigger grip, and a needle on a curly lead.
PYROMETER = """
.............kk.
............kSSk
...........kSSk.
..kkkkkkkkkSkk..
.kYYYYYYYYYk....
.kYkkkkkkYYk....
.kYkGgGgkYyk....
.kYkgGrRkYyk....
.kYkkkkkkYyk....
.kyyyyyyyyyk....
..kkkDDDkkk.....
...kDDDMk.......
...kDDMk........
..kDDDMk........
..kDDMk.........
...kkk..........
"""
TONES = {"k": (30, 32, 36), "Y": (246, 200, 52), "y": (206, 154, 30), "G": (120, 214, 128), "g": (52, 120, 66), "r": (226, 90, 50), "R": (250, 150, 60), "S": (214, 220, 226),
         "D": (62, 66, 73), "M": (96, 101, 110)}


def picture(rows):
    out = np.zeros((16, 16, 4), np.uint8)
    for y, line in enumerate(rows.strip("\n").split("\n")):
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return Image.fromarray(out)


if __name__ == "__main__":
    words()
    blocks()
    im = picture(PYROMETER)
    im.save(os.path.join(ASSETS, "textures/item/tire_pyrometer.png"), optimize=True)
    if len(sys.argv) > 1:
        im.resize((256, 256), 0).save(os.path.join(sys.argv[1], "tire_pyrometer.png"))
