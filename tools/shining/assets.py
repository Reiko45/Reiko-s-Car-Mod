"""Everything about plating parts and looking after paint that isn't code or a shape: words, recipes, what the three machines drop, their
block states and the pictures of the things: python3 tools/shining/assets.py [folder for a look]

The machines' shapes are in tools/models/platingshop.py, the noises in tools/sounds/shining.py, the engraving patterns in
tools/plating/patterns.py, and what plated metal mirrors in tools/paint/assets.py.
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
    ("block.reikocars.buffing_wheel", "Buffing Wheel"),
    ("block.reikocars.plating_tank", "Plating Tank"),
    ("block.reikocars.engravers_bench", "Engraver's Bench"),
    ("container.reikocars.buffing_wheel", "Buffing Wheel"),
    ("container.reikocars.plating_tank", "Plating Tank"),
    ("container.reikocars.engravers_bench", "Engraver's Bench"),
    ("item.reikocars.polishing_compound", "Polishing Compound"),
    ("subtitles.reikocars.plating.buff", "Buffing wheel whirs"),
    ("subtitles.reikocars.plating.bath", "Plating tank bubbles"),
    ("subtitles.reikocars.plating.grave", "Graver scratches"),
    # What there is to pick from.
    ("plating.reikocars.metal.polished", "Polished"),
    ("plating.reikocars.metal.chrome", "Chrome"),
    ("plating.reikocars.metal.black_chrome", "Black Chrome"),
    ("plating.reikocars.metal.nickel", "Nickel"),
    ("plating.reikocars.metal.copper", "Copper"),
    ("plating.reikocars.metal.brass", "Brass"),
    ("plating.reikocars.metal.gold", "Gold"),
    ("plating.reikocars.metal.rose_gold", "Rose Gold"),
    ("plating.reikocars.bath.copper", "Copper"),
    ("plating.reikocars.bath.nickel", "Nickel"),
    ("plating.reikocars.bath.chrome", "Chrome"),
    ("plating.reikocars.bath.brass", "Brass"),
    ("plating.reikocars.bath.gold", "Gold"),
    ("plating.reikocars.sheen.mirror", "Mirror"),
    ("plating.reikocars.sheen.satin", "Satin"),
    ("plating.reikocars.sheen.brushed", "Brushed"),
    ("plating.reikocars.sheen_of", "%s %s"),
    ("plating.reikocars.with_edges", " with %s edges"),
    ("plating.reikocars.engraved", "Engraved: %s%s"),
    ("plating.reikocars.filled", " in %s"),
    ("plating.reikocars.enamel", "%s enamel"),
    ("plating.reikocars.place.all_over", "All over"),
    ("plating.reikocars.place.band", "A band"),
    ("plating.reikocars.place.once", "Once"),
    ("plating.reikocars.fill.bare", "Bare"),
    ("plating.reikocars.fill.ink", "Ink"),
    ("plating.reikocars.fill.gold", "Gold"),
    ("plating.reikocars.fill.silver", "Silver"),
    ("plating.reikocars.fill.enamel", "Enamel"),
    ("plating.reikocars.pattern.scrolls", "Scrolls"),
    ("plating.reikocars.pattern.vines", "Vines"),
    ("plating.reikocars.pattern.roses", "Roses"),
    ("plating.reikocars.pattern.flames", "Flames"),
    ("plating.reikocars.pattern.waves", "Waves"),
    ("plating.reikocars.pattern.greek_key", "Greek Key"),
    ("plating.reikocars.pattern.diamonds", "Diamonds"),
    ("plating.reikocars.pattern.web", "Web"),
    ("plating.reikocars.pattern.stars", "Stars"),
    ("plating.reikocars.pattern.skulls", "Skulls"),
    ("plating.reikocars.pattern.bolts", "Lightning"),
    ("plating.reikocars.pattern.scales", "Scales"),
    ("plating.reikocars.pattern.checkers", "Checkers"),
    ("plating.reikocars.pattern.own", "Your own"),
    # What's in the way.
    ("gui.reikocars.plating.not_metal", "That isn't a metal part that can be plated"),
    ("gui.reikocars.plating.tire_on", "Take the tire off first, with a Tire Machine"),
    ("gui.reikocars.plating.rusty", "Sand the rust off it first"),
    ("gui.reikocars.plating.junk", "Junk isn't worth it: it's full of pits"),
    ("gui.reikocars.plating.plated_already", "It's plated already. Strip it in a Plating Tank to buff it again"),
    ("gui.reikocars.plating.buff_first", "Buff it first, at a Buffing Wheel"),
    ("gui.reikocars.plating.no_parts", "Bring a metal part of a custom car: bumpers, rims, engines, fenders…"),
    ("gui.reikocars.plating.pick", "Pick a part"),
    ("custom.reikocars.plated", "It's plated: paint won't stick. Strip it in a Plating Tank first"),
    # The screens.
    ("gui.reikocars.plating.one.wheel", "Buff it"),
    ("gui.reikocars.plating.one.tank", "Plate it"),
    ("gui.reikocars.plating.one.bench", "Engrave it"),
    ("gui.reikocars.plating.all", "All %s of them"),
    ("gui.reikocars.plating.back", "Carry on"),
    ("gui.reikocars.plating.nothing", "It costs nothing but time"),
    ("gui.reikocars.plating.none", "None"),
    ("gui.reikocars.plating.bare", "Bare metal"),
    ("gui.reikocars.plating.buffing.1", "Metal has to shine before it's plated or engraved."),
    ("gui.reikocars.plating.buffing.2", "Hold it to the wheel and move the mouse from end to end."),
    ("gui.reikocars.plating.buffing.3", "Stay in one place for too long and it burns."),
    ("gui.reikocars.plating.buffing.now", "How shiny it is"),
    ("gui.reikocars.plating.buffing.never", "Never been buffed"),
    ("gui.reikocars.plating.buffing.much", "Buffed: %s out of 100"),
    ("gui.reikocars.plating.buffing.next", "Leave it as bright bare metal, take it to a Plating Tank for chrome or gold, or to an Engraver's Bench."),
    ("gui.reikocars.plating.buffing.cut", "Hold the mouse or space, and move it from end to end"),
    ("gui.reikocars.plating.buffing.fine", "Now the pink one: go over all of it again till it shines"),
    ("gui.reikocars.plating.buffing.hot", "It's getting too hot there. Move along!"),
    ("gui.reikocars.plating.buffing.done", "Bright from end to end"),
    ("gui.reikocars.plating.row.sheen", "Sheen"),
    ("gui.reikocars.plating.row.sheen.hint", "Mirror shows the whole world in it. Satin's soft and never glares. Brushed has fine lines along it."),
    ("gui.reikocars.plating.row.edges", "Edges"),
    ("gui.reikocars.plating.row.edges.hint", "Every edge of the part picked out in another metal: gold on black chrome, say. That's one more bath, and a short one."),
    ("gui.reikocars.plating.baths", "Its baths:"),
    ("gui.reikocars.plating.no_baths", "Pick a metal, or edges to go on the bare one"),
    ("gui.reikocars.plating.bath_edges", "%s, edges only"),
    ("gui.reikocars.plating.coat", "Coat"),
    ("gui.reikocars.plating.strip", "Strip it"),
    ("gui.reikocars.plating.strip.hint", "Takes the plating and the engraving off, down to primer that can be painted again. It costs nothing"),
    ("gui.reikocars.plating.stripped", "Stripped"),
    ("gui.reikocars.plating.lift", "Lift it out (Enter)"),
    ("gui.reikocars.plating.dipping.little", "Hold the mouse or space for more current"),
    ("gui.reikocars.plating.dipping.much", "Too much current: let go, or the coat burns"),
    ("gui.reikocars.plating.dipping.good", "Just right: keep the needle in the green"),
    ("gui.reikocars.plating.which", "%s bath, %s of %s"),
    ("gui.reikocars.plating.dipping.ready", "Thick enough: lift it out!"),
    ("gui.reikocars.plating.dipping.late", "It's getting too thick. Lift it out!"),
    ("gui.reikocars.plating.dipping.rinse", "Rinsing it…"),
    ("gui.reikocars.plating.dipping.done", "Out, rinsed and dried"),
    ("gui.reikocars.plating.size.0", "Tiny"),
    ("gui.reikocars.plating.size.1", "Small"),
    ("gui.reikocars.plating.size.2", "Medium"),
    ("gui.reikocars.plating.size.3", "Big"),
    ("gui.reikocars.plating.row.place", "Place"),
    ("gui.reikocars.plating.row.place.hint", "All over the part, in a band round its middle, or once, where there's the most room."),
    ("gui.reikocars.plating.row.size", "Size"),
    ("gui.reikocars.plating.row.size.hint", "How big the pattern is."),
    ("gui.reikocars.plating.row.fill", "Fill"),
    ("gui.reikocars.plating.row.fill.hint", "What the cuts are filled with. Bare ones only catch the light."),
    ("gui.reikocars.plating.row.enamel", "Color"),
    ("gui.reikocars.plating.row.enamel.hint", "The color of the enamel: any dye there is."),
    ("gui.reikocars.plating.words", "Words"),
    ("gui.reikocars.plating.words.none", "None"),
    ("gui.reikocars.plating.words.hint", "Up to 16 letters, if you'd rather have words than a pattern."),
    ("gui.reikocars.plating.words.instead", "These go on instead of the pattern."),
    ("gui.reikocars.plating.tool.mirror.0", "1x"),
    ("gui.reikocars.plating.tool.mirror.1", "2x"),
    ("gui.reikocars.plating.tool.mirror.2", "4x"),
    ("gui.reikocars.plating.tool.mirror", "1x"),
    ("gui.reikocars.plating.tool.mirror.hint", "Draws the same on the other side, or in all four corners"),
    ("gui.reikocars.plating.tool.invert", "Inv"),
    ("gui.reikocars.plating.tool.invert.hint", "Cuts what's bare, and leaves what was cut"),
    ("gui.reikocars.plating.tool.clear", "New"),
    ("gui.reikocars.plating.tool.clear.hint", "An empty square"),
    ("gui.reikocars.plating.tool.undo", "Un"),
    ("gui.reikocars.plating.tool.undo.hint", "Undoes the last thing (Ctrl+Z)"),
    ("gui.reikocars.plating.copy.hint", "A code for this engraving, to give to a friend"),
    ("gui.reikocars.plating.no_code", "That isn't an engraving's code"),
    ("gui.reikocars.plating.graving.push", "Hold the mouse or space to push the graver"),
    ("gui.reikocars.plating.graving.good", "Keep its point on the line with the mouse"),
    ("gui.reikocars.plating.graving.off", "It's wandering: back to the line!"),
    ("gui.reikocars.plating.graving.done", "Cut, and brushed clean"),
    ("gui.reikocars.plating.verdict.wheel.good", "You can see your face in it."),
    ("gui.reikocars.plating.verdict.wheel.dull", "Some of it's still dull."),
    ("gui.reikocars.plating.verdict.wheel.patchy", "One place was missed."),
    ("gui.reikocars.plating.verdict.wheel.burnt", "It got too hot, and burnt in places."),
    ("gui.reikocars.plating.verdict.tank.good", "Bright, even and thick. It'll outlast the car."),
    ("gui.reikocars.plating.verdict.tank.burnt", "Too much current: the edges are burnt."),
    ("gui.reikocars.plating.verdict.tank.cloudy", "Too little current: it's come out cloudy."),
    ("gui.reikocars.plating.verdict.tank.thin", "Lifted out too soon: the coat's thin."),
    ("gui.reikocars.plating.verdict.tank.thick", "Left in too long: the coat's rough."),
    ("gui.reikocars.plating.verdict.bench.good", "Every line clean and deep."),
    ("gui.reikocars.plating.verdict.bench.shaky", "The lines wander a little."),
    ("gui.reikocars.plating.verdict.bench.slipped", "The graver slipped, right across it."),
    ("gui.reikocars.plating.verdict.bench.stopped", "So many stops and starts can be seen."),
    ("gui.reikocars.plating.verdict.bench.unfinished", "It isn't finished."),
    ("gui.reikocars.plating.then.wheel", "Fit it as it is, or plate and engrave it."),
    ("gui.reikocars.plating.then.tank", "The better it was buffed, the better plating looks."),
    ("gui.reikocars.plating.then.bench", "It can still be plated: the engraving stays."),
    ("jei.reikocars.about.buffing_wheel", "Buffs a metal part of a custom car till it shines, with Polishing Compound. Hold it to the wheel and move along: stay too long in one place and it burns. A buffed part can go on the car as bright bare metal, or on to the Plating Tank and the Engraver's Bench."),
    ("jei.reikocars.about.plating_tank", "Plates a buffed part with chrome, black chrome, nickel, copper, brass, gold or rose gold: shiny, satin or brushed, with its edges in another metal if you like. Keep the current in the green and lift the part out when the coat's thick enough. It strips old plating off too."),
    ("jei.reikocars.about.engravers_bench", "Engraves a buffed or plated part. Draw a pattern square by square, start from one of 13, or write up to 16 letters; then keep the graver on its line. The cuts can be filled with ink, gold, silver or enamel."),
    ("jei.reikocars.about.polishing_compound", "For the Buffing Wheel, one for each part, and for the Car Polisher, to polish a car's paint."),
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
        f.write(json.dumps(every, indent=2, ensure_ascii=False) + ("\n" if raw.endswith("\n") else ""))


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}


def item(name):
    return {"item": f"minecraft:{name}"}


IRON, BLOCK, GEAR, COPPER, REDSTONE = {"tag": "c:ingots/iron"}, {"tag": "c:storage_blocks/iron"}, {"tag": "c:gears/iron"}, {"tag": "c:ingots/copper"}, {"tag": "c:dusts/redstone"}
MACHINES = {
    "buffing_wheel": ({"I": IRON, "W": {"tag": "minecraft:wool"}, "G": GEAR, "B": BLOCK}, ["WGW", " I ", "IBI"]),
    "plating_tank": ({"I": IRON, "C": COPPER, "L": item("lightning_rod"), "K": item("cauldron"), "R": REDSTONE}, ["CLC", "KRK", "III"]),
    "engravers_bench": ({"P": {"tag": "minecraft:planks"}, "A": {"tag": "c:gems/amethyst"}, "G": {"tag": "c:glass_panes"}, "I": IRON}, [" GA", "PIP", "P P"]),
}


def crafted(name, key, pattern, count=1):
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern, "result": {"count": count, "id": f"reikocars:{name}"}})


def mixed(name, things, count=1):
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": things, "result": {"count": count, "id": f"reikocars:{name}"}})


def blocks():
    for name, (key, pattern) in MACHINES.items():
        states = {}
        for way, turn in TURNS.items():
            for lit in ("false", "true"):
                states[f"facing={way},lit={lit}"] = {"model": f"reikocars:block/{name}" + ("_lit" if lit == "true" else ""), **({"y": turn} if turn else {})}
        write(f"{ASSETS}/blockstates/{name}.json", {"variants": states})
        write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
        write(f"{DATA}/loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [
            {"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}], "random_sequence": f"reikocars:blocks/{name}"})
        crafted(name, key, pattern)
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    tag["values"] += [f"reikocars:{name}" for name in MACHINES if f"reikocars:{name}" not in tag["values"]]
    write(path, tag)


def recipes():
    mixed("polishing_compound", [item("clay_ball"), {"tag": "c:sands"}, item("honeycomb")], 6)


TONES = {
    "k": (32, 35, 40), "K": (52, 56, 63), "d": (84, 90, 99), "a": (128, 135, 144), "h": (178, 184, 192), "w": (226, 230, 235), "W": (250, 252, 255),
    "n": (86, 54, 32), "b": (128, 82, 46), "B": (166, 112, 66), "l": (204, 154, 100), "p": (206, 128, 126), "P": (232, 172, 166), "q": (164, 94, 94),
    "r": (196, 52, 40), "R": (228, 92, 62), "m": (134, 30, 28), "c": (32, 74, 146), "C": (70, 124, 206), "u": (150, 192, 240),
    "y": (240, 198, 74), "Y": (255, 230, 140), "o": (188, 140, 40), "g": (52, 128, 88), "G": (96, 182, 128), "t": (110, 206, 222), "T": (186, 240, 246), "s": (44, 128, 150),
}

ICONS = {
    # Two bars of it, brown for cutting and pink for the shine, in torn paper.
    "polishing_compound": """
................
.......kkkkk....
.....kkPPPPPkk..
....kPPPPPPPPqk.
...kPPPppppPPqk.
...kpppppppppqk.
.kkkkkkppppqqqk.
knlllllkkqqqkk..
nllBBBBBkkkkk...
kBBBBBBBBBbk....
kBBBBBBBBbbk....
kwwwwwwBbbnk....
khCCCChwbnk.....
kwwwwwwhnk......
.kkkkkkkk.......
................
""",
}


def picture(rows):
    out = np.zeros((16, 16, 4), np.uint8)
    lines = rows.strip("\n").split("\n")
    assert len(lines) == 16, lines
    for y, line in enumerate(lines):
        assert len(line) == 16, line
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return Image.fromarray(out)


if __name__ == "__main__":
    words()
    blocks()
    recipes()
    look = Image.new("RGBA", (len(ICONS) * 170, 170), (139, 139, 139, 255))
    for i, (name, rows) in enumerate(ICONS.items()):
        im = picture(rows)
        im.save(os.path.join(ASSETS, f"textures/item/{name}.png"), optimize=True)
        write(f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"reikocars:item/{name}"}})
        big = im.resize((160, 160), 0)
        look.paste(big, (i * 170 + 5, 5), big)
    if len(sys.argv) > 1:
        look.save(os.path.join(sys.argv[1], "items.png"))
