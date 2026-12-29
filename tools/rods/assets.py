"""The striping brush's flat picture, model, recipe and words, and the hop stick's all but its shape (tools/models/hop.py): python3 tools/rods/assets.py [folder for a look]

The icon is 16 across, drawn below a letter to a pixel, held tools hand end down on the left. What's on its hair is a second layer, in grays,
which the game tints with the color it's dipped in.
"""
import json
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")

TONES = {
    "k": (32, 30, 32), "n": (92, 40, 26), "b": (150, 58, 36), "B": (196, 92, 56), "l": (232, 150, 104), "g": (150, 104, 38), "G": (206, 156, 66), "Y": (246, 216, 132),
    "h": (96, 66, 44), "H": (140, 102, 70), "1": (150, 150, 150), "2": (205, 205, 205), "3": (255, 255, 255), "4": (104, 104, 104),
}

ICONS = {
    # A sword striper: a stub of a turned handle, a brass collar, and hair longer than both, cut to a slant.
    "striping_brush": """
................
............k...
...........k.k..
..........k..k..
.........k..k...
........k...k...
.......kHhhk....
......kYHhk.....
.....kYGgHk.....
....kkGYggk.....
...kBlkggk......
..kBlbnkk.......
.kbBbnk.........
kBlbnk..........
kbbnk...........
.kkk............
""",
    "striping_brush_paint": """
................
................
............3...
...........32...
..........32....
.........321....
..........4.....
................
................
................
................
................
................
................
................
................
""",
}

WORDS = [
    ("item.reikocars.striping_brush", "Striping Brush"),
    ("item.reikocars.striping_brush.paint", "Hold right-click on a car and pull a line"),
    ("item.reikocars.striping_brush.dip", "Right-click the air to open the paint box"),
    ("item.reikocars.car.striped", "Pinstriped by hand: %s lines"),
    ("item.reikocars.car.striped_one", "Pinstriped by hand: 1 line"),
    ("stripe.reikocars.machine", "That has no paintwork to pinstripe"),
    ("stripe.reikocars.full", "There's no room for more lines on this car. Rub some off first"),
    ("stripe.reikocars.sort.enamel", "Lettering Enamel"),
    ("stripe.reikocars.sort.leaf", "Metal Leaf"),
    ("stripe.reikocars.sort.glow", "Glow Paint"),
    ("stripe.reikocars.hint.paint", "Hold %s and pull: a line"),
    ("stripe.reikocars.hint.wheel", "Mouse wheel: finer or wider   Hold %s: steadier"),
    ("stripe.reikocars.hint.undo", "%s: wipe the last line off"),
    ("stripe.reikocars.hint.rub", "Hold %s and rub: lines come off"),
    ("gui.reikocars.stripe.title", "Pinstriping"),
    ("gui.reikocars.stripe.hint", "Close this, and pull lines on the car itself"),
    ("gui.reikocars.stripe.hex", "Any color, as a code like #F4EEE0"),
    ("gui.reikocars.stripe.width", "Line: %s mm wide"),
    ("gui.reikocars.stripe.both", "Both Sides Alike"),
    ("gui.reikocars.stripe.one", "One Side Only"),
    ("gui.reikocars.stripe.both.about", "Every line you pull on the left goes on the right as well, and the other way around"),
    ("gui.reikocars.stripe.brush", "Brush"),
    ("gui.reikocars.stripe.rag", "Rag"),
    ("gui.reikocars.stripe.rag.about", "Paint lines with the brush, or rub them off with a rag"),
    ("gui.reikocars.stripe.copy", "Copy"),
    ("gui.reikocars.stripe.copy.about", "Copies the lines on the nearest car as a code, to keep or to share"),
    ("gui.reikocars.stripe.paste", "Paste"),
    ("gui.reikocars.stripe.paste.about", "Puts the lines from a copied code on the nearest car"),
    ("gui.reikocars.stripe.clear", "Wipe All"),
    ("gui.reikocars.stripe.clear.about", "Takes every line off the nearest car"),
    ("gui.reikocars.stripe.sure", "Sure?"),
    ("gui.reikocars.stripe.no_car", "There's no car near you that you can paint"),
    ("gui.reikocars.stripe.none", "That car has no lines on it"),
    ("gui.reikocars.stripe.copied", "Copied. Send it to a friend, or keep it"),
    ("gui.reikocars.stripe.not_a_code", "What you copied isn't a pinstripe code"),
    ("gui.reikocars.stripe.pasted", "Those lines are on %s now"),
    ("gui.reikocars.stripe.cleared", "Every line is off %s"),
    ("block.reikocars.hop_stick", "Hop Stick"),
    ("block.reikocars.hop_stick.about", "Stand it beside a car on hydraulics to see how high it hops"),
    ("hop.reikocars.in", "%s in"),
    ("hop.reikocars.cm", "%s cm"),
    ("hop.reikocars.height", "%s in (%s cm)"),
    ("hop.reikocars.record", "New record: %s!"),
    ("hop.reikocars.own_best", "Your best yet: %s"),
    ("hop.reikocars.empty", "Hop a car on hydraulics beside it, and it shows how high the wheels got"),
    ("hop.reikocars.wiped", "Wiped clean"),
    ("hop.reikocars.list", "The highest hops here"),
    ("hop.reikocars.list.line", "%s. %s: %s, in a %s"),
]


def picture(rows):
    lines = rows.strip("\n").split("\n")
    out = np.zeros((16, 16, 4), np.uint8)
    for y, line in enumerate(lines):
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return Image.fromarray(out)


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(data, indent=2) + "\n")


def hop_stick():
    turns = {"north": 0, "east": 90, "south": 180, "west": 270}
    write(os.path.join(ASSETS, "blockstates/hop_stick.json"), {"variants": {f"facing={way},part={part}": {
        "model": "reikocars:block/hop_stick" + (f"_{part}" if part else ""), **({"y": turn} if turn else {})} for way, turn in turns.items() for part in range(4)}})
    write(os.path.join(RES, "data/reikocars/loot_table/blocks/hop_stick.json"), {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [
        {"type": "minecraft:item", "name": "reikocars:hop_stick"}], "conditions": [
            {"condition": "minecraft:block_state_property", "block": "reikocars:hop_stick", "properties": {"part": "0"}}, {"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "reikocars:blocks/hop_stick"})
    write(os.path.join(RES, "data/reikocars/recipe/hop_stick.json"), {"type": "minecraft:crafting_shaped", "category": "misc", "key": {
        "L": {"item": "minecraft:redstone_lamp"}, "Y": {"tag": "c:dyes/yellow"}, "P": {"tag": "minecraft:planks"}, "I": {"tag": "c:ingots/iron"}}, "pattern": [" L ", "YPY", "III"],
        "result": {"count": 1, "id": "reikocars:hop_stick"}})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    raw = open(path).read()
    if '"reikocars:hop_stick"' not in raw:
        open(path, "w").write(raw.replace('    "reikocars:speed_sign",\n', '    "reikocars:speed_sign",\n    "reikocars:hop_stick",\n', 1))


def words(after="gui.reikocars.wrap.pattern.stars"):
    path = os.path.join(ASSETS, "lang/en_us.json")
    raw = open(path).read()
    old = json.loads(raw)
    own = dict(WORDS)
    out = {}
    for key, text in old.items():
        if key not in own:
            out[key] = text
        if key == after:
            out.update(own)
    assert all(key in out for key in own), "nowhere to put them"
    open(path, "w").write(json.dumps(out, indent=2, ensure_ascii=False) + ("\n" if raw.endswith("\n") else ""))


if __name__ == "__main__":
    look = sys.argv[1] if len(sys.argv) > 1 else None
    for name, rows in ICONS.items():
        picture(rows).save(os.path.join(ASSETS, f"textures/item/{name}.png"))
    write(os.path.join(ASSETS, "models/item/striping_brush.json"), {"parent": "minecraft:item/handheld", "textures": {
        "layer0": "reikocars:item/striping_brush", "layer1": "reikocars:item/striping_brush_paint"}})
    write(os.path.join(RES, "data/reikocars/recipe/striping_brush.json"), {"type": "minecraft:crafting_shaped", "category": "equipment", "key": {
        "C": {"tag": "c:ingots/copper"}, "H": {"tag": "c:strings"}, "S": {"tag": "c:rods/wooden"}}, "pattern": ["  H", " C ", "S  "],
        "result": {"count": 1, "id": "reikocars:striping_brush"}})
    hop_stick()
    words()
    if look:
        a, b = (np.asarray(picture(ICONS[n]).convert("RGBA")).astype(float) for n in ("striping_brush", "striping_brush_paint"))
        tint = np.array([244, 60, 60]) / 255
        out = a.copy()
        on = b[..., 3] > 0
        out[on, :3] = b[on, :3] * tint
        out[on, 3] = 255
        bg = np.full((16, 16, 3), 139.0)
        m = out[..., 3:] / 255
        Image.fromarray((bg * (1 - m) + out[..., :3] * m).astype(np.uint8)).resize((256, 256), 0).save(os.path.join(look, "brush.png"))
