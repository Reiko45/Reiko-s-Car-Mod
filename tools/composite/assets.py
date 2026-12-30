"""Everything about body panels made of cloth and resin that isn't code or a shape: words, recipes, what the two machines drop, their
block states and the pictures of the things: python3 tools/composite/assets.py [folder for a look]

The machines' shapes are in tools/models/compositeshop.py and the noises in tools/sounds/composites.py. The weaves are drawn by the game
itself (client/composite/WeaveArt).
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

C, G = "composite.reikocars.", "gui.reikocars.composite."
WORDS = [
    ("block.reikocars.layup_table", "Layup Table"),
    ("block.reikocars.autoclave", "Autoclave"),
    ("container.reikocars.layup_table", "Layup Table"),
    ("container.reikocars.autoclave", "Autoclave"),
    ("item.reikocars.fiberglass_cloth", "Fiberglass Cloth"),
    ("item.reikocars.carbon_cloth", "Carbon Fiber Cloth"),
    ("item.reikocars.aramid_cloth", "Aramid Cloth"),
    ("item.reikocars.epoxy_resin", "Epoxy Resin"),
    ("item.reikocars.honeycomb_core", "Honeycomb Core"),
    ("item.reikocars.panel_mold", "Panel Mold"),
    ("item.reikocars.panel_mold.about", "Made at a Layup Table, off any body part of a custom car"),
    ("item.reikocars.panel_mold.of", "%s Mold"),
    ("item.reikocars.panel_mold.wet", "Laid-Up %s"),
    ("item.reikocars.panel_mold.baked", "Baked %s"),
    ("item.reikocars.panel_mold.shaped", "Taken off a panel shaped by hand"),
    ("item.reikocars.panel_mold.fine", "Smooth: %s out of 100"),
    ("item.reikocars.panel_mold.pulls", "Good for %s more parts"),
    ("item.reikocars.panel_mold.empty", "Lay cloth in it at a Layup Table"),
    ("item.reikocars.panel_mold.hardens", "Hardens by itself in %s, or bake it in an Autoclave"),
    ("item.reikocars.panel_mold.hard", "Hard: trim it at a Layup Table"),
    ("item.reikocars.patch_kit", "Patch Kit"),
    ("item.reikocars.patch_kit.use1", "Hold it on a crack in a carbon fiber or fiberglass panel"),
    ("item.reikocars.patch_kit.use2", "Then sand the patch flat and paint it, as with filler"),
    ("subtitles.reikocars.composite.roll", "Resin squelches"),
    ("subtitles.reikocars.composite.autoclave", "Autoclave hums"),
    ("subtitles.reikocars.composite.vent", "Gas rushes in"),
    ("subtitles.reikocars.composite.release", "Panel pops out of its mold"),
    ("subtitles.reikocars.composite.trim", "Saw whines"),
    ("subtitles.reikocars.composite.crack", "Panel cracks"),
    # What a part's made of.
    (C + "part", "%s %s"),
    (C + "forged", "Forged %s"),
    (C + "mat", "Chopped Mat"),
    (C + "turned", "Slanted %s"),
    (C + "of_cloth", ", %s"),
    (C + "layers", "%s layers"),
    (C + "layers_core", "%s layers, with a honeycomb core"),
    (C + "numbers", "%s%% lighter than steel, %s%% as strong"),
    (C + "painted_over", "Painted: sand it at a Layup Table to see the weave"),
    (C + "fiber.glass", "Fiberglass"),
    (C + "fiber.glass.short", "Glass"),
    (C + "fiber.glass.hint", "Cheap and easy: it hardens just as well without an Autoclave. The heaviest of them, but still far lighter than steel."),
    (C + "fiber.carbon", "Carbon Fiber"),
    (C + "fiber.carbon.short", "Carbon"),
    (C + "fiber.carbon.hint", "Stiff, light and good to look at. It wants an Autoclave: left to harden by itself, it's never as strong."),
    (C + "fiber.aramid", "Aramid"),
    (C + "fiber.aramid.short", "Aramid"),
    (C + "fiber.aramid.hint", "Golden, light, and very hard to break: the best at springing back from a knock."),
    (C + "fiber.hybrid", "Carbon Hybrid"),
    (C + "fiber.hybrid.short", "Hybrid"),
    (C + "fiber.hybrid.hint", "Carbon one way, and aramid dyed any color the other. It takes a sheet of each."),
    (C + "weave.plain", "Plain Weave"),
    (C + "weave.plain.hint", "Over one, under one: small checks. Hardly any air is caught under it."),
    (C + "weave.twill", "Twill Weave"),
    (C + "weave.twill.hint", "Over two, under two: the slanting lines of a race car's hood."),
    (C + "weave.spread", "Spread Tow"),
    (C + "weave.spread.hint", "Flat threads as wide as a finger, in big squares. Lighter and stronger, but a lot of air is caught under it."),
    (C + "weave.honeycomb", "Honeycomb Weave"),
    (C + "weave.honeycomb.hint", "Woven three ways at once, so it looks like stacked cubes."),
    (C + "weave.chopped", "Chopped Fiber"),
    (C + "weave.chopped.hint", "Not woven at all: short bits, pressed every which way, like marble. The easiest to lay, but heavier and weaker."),
    # The screen.
    (G + "nothing.table", "Bring a body part of a custom car to make a mold of, or a mold"),
    (G + "nothing.autoclave", "Lay up a part in its mold at a Layup Table first"),
    (G + "not_panel", "That isn't a body part a mold can be made of"),
    (G + "rusty", "Sand the rust off it first"),
    (G + "junk", "Junk isn't smooth enough to make a mold of"),
    (G + "worn_out", "This mold is worn out. Make a new one"),
    (G + "still_wet", "It's still wet. %s to go, or bake it in an Autoclave"),
    (G + "baked_already", "It's baked already. Trim it at a Layup Table"),
    (G + "hard_already", "It's hardened by itself: it's too late to bake it. Trim it at a Layup Table"),
    (G + "mold_gone", "That was the last part this mold was good for"),
    (G + "slanted", "Slanted"),
    (G + "straight", "Straight"),
    (G + "honeycomb", "Comb"),
    (G + "none", "None"),
    (G + "natural", "Clear"),
    (G + "coat.clear", "Gloss"),
    (G + "coat.satin", "Satin"),
    (G + "coat.paint", "Paint"),
    (G + "coat.matte", "Matte"),
    (G + "row.direction", "Lies"),
    (G + "row.direction.hint", "Whether the threads of the layer that shows run along the car, or slantwise."),
    (G + "row.backing", "Inside"),
    (G + "row.backing.hint", "What the layers behind the one that shows are made of. Glass inside carbon is cheaper; aramid is tougher."),
    (G + "row.layers", "Layers"),
    (G + "row.layers.hint", "More layers are stronger and heavier. Three at a time are rolled down."),
    (G + "row.core", "Core"),
    (G + "row.core.hint", "A honeycomb core between the layers makes a panel much stiffer, for next to no weight."),
    (G + "row.coat", "Finish"),
    (G + "row.coat.hint", "Gloss and satin are clear, so the weave shows through. Paint and matte paint cover it. The part comes out of its mold already finished."),
    (G + "row.color", "Color"),
    (G + "row.color.hint", "The color of the paint, or of a dye in the clear coat. On a hybrid, it's the color of the other threads."),
    (G + "sand", "Sand to weave"),
    (G + "sand.hint", "Takes the paint off a carbon fiber or fiberglass part, so its weave shows again. It costs nothing"),
    (G + "sanded", "Sanded down to the weave"),
    (G + "back", "Carry on"),
    (G + "do.mold", "Make a mold of it"),
    (G + "do.layup", "Lay it up"),
    (G + "do.trim", "Trim it"),
    (G + "do.bake", "Bake it"),
    (G + "weight", "Weight"),
    (G + "strength", "Strength"),
    (G + "steel", "The line is steel"),
    (G + "about.table", "Molds, cloth and trimming: here's where light body parts are made."),
    (G + "about.autoclave", "Heat and pressure make carbon fiber as strong as it can be."),
    (G + "about.mold", "A mold is taken off the part with chopped glass and resin. You keep the part. The smoother the mold, the better what comes out of it."),
    (G + "about.trim", "It's hard. Pop it out of the mold, and cut round its edge with the saw."),
    (G + "about.bake", "Follow the green band with the heat, and put the pressure on while the resin is thin."),
    (G + "wet", "Resin"),
    (G + "cure", "Hardness"),
    (G + "mold", "Mold"),
    (G + "edges", "Edges"),
    (G + "saves", "This part would weigh %s kg less in carbon fiber, or %s kg less in fiberglass."),
    (G + "sign", "Sign your work"),
    (G + "nothing_needed", "It costs nothing"),
    (G + "takes", "from your inventory"),
    # While it's done.
    (G + "resin", "Resin"),
    (G + "sets", "Runny:"),
    (G + "coating", "Glass over the part"),
    (G + "layers_of", "Layers %s to %s of %s"),
    (G + "layer_of", "Layer %s of %s"),
    (G + "next_layers", "Next layers (Enter)"),
    (G + "that_will_do", "That'll do (Enter)"),
    (G + "dry", "Dry %s%%"),
    (G + "bubbles", "Air %s%%"),
    (G + "flooded", "Flooded %s%%"),
    (G + "hint.mold", "Hold the mouse and roll resin into the glass, from the middle out"),
    (G + "hint.roll", "Hold the mouse and roll from the middle out, to chase the air over the edge"),
    (G + "hint.dip", "The roller's dry: dip it in the tray"),
    (G + "heat", "Heat: %s °C"),
    (G + "pressure", "Pressure: %s bar"),
    (G + "pressure_here", "Pressure"),
    (G + "pressure_on", "Pressure on (Enter)"),
    (G + "pressure_is_on", "The pressure's on"),
    (G + "hint.bake", "Hold the mouse or space for more heat, and stay in the green band"),
    (G + "hint.steady", "Just right"),
    (G + "hint.colder", "Too cold: hold for more heat"),
    (G + "hint.hotter", "Too hot: let go"),
    (G + "hint.pressure", "The resin's thin: put the pressure on!"),
    (G + "hint.late", "The resin's setting. Put the pressure on now!"),
    (G + "hint.saw", "Hold the mouse on the ring to start cutting"),
    (G + "hint.follow", "Stay with the ring, along the line"),
    (G + "verdict.layup.good", "Wet through, and not a bubble in it."),
    (G + "verdict.layup.bubbles", "There's still air under it: roll it out over the edge."),
    (G + "verdict.layup.dry", "Some of the cloth is still dry."),
    (G + "verdict.layup.rich", "It's swimming in resin, and heavier for it."),
    (G + "verdict.trim.good", "A clean edge all the way round."),
    (G + "verdict.trim.gaps", "You let go here and there: some of the edge is rough."),
    (G + "verdict.trim.off", "The saw strayed from the line."),
    (G + "verdict.trim.shaky", "The edge is a little wavy."),
    (G + "verdict.bake.good", "Hard, clear, and not a pinhole in it."),
    (G + "verdict.bake.no_pressure", "It never got any pressure, so there are pinholes in it."),
    (G + "verdict.bake.early", "The pressure came on before the resin was thin."),
    (G + "verdict.bake.late", "The pressure came on when the resin had already set."),
    (G + "verdict.bake.hot", "It got too hot, and the resin's gone brittle."),
    (G + "verdict.bake.cold", "It never got hot enough to go really hard."),
    (G + "then.mold", "Pick it here, and choose the cloth to lay in it."),
    (G + "then.layup", "Bake it in an Autoclave while it's wet, or leave it to harden: %s."),
    (G + "then.trim", "It's ready to go on the car."),
    (G + "then.bake", "Trim it at a Layup Table."),
    # Mending it.
    ("bodyshop.reikocars.no.cracked", "That's cracked, not dented. It takes a Patch Kit"),
    ("bodyshop.reikocars.no.metal", "That's metal. Patch Kits are for carbon fiber and fiberglass"),
    ("bodyshop.reikocars.no.patched", "Patched. Sand it flat, then paint it"),
    ("bodyshop.reikocars.patch_on", "The patch is on. Once it's hard, sand it flat"),
    ("bodyshop.reikocars.hud.does.patch", "Hold to patch it"),
    ("jei.reikocars.about.layup_table", "Where light body parts are made by hand. Bring a body part of a custom car (you keep it) and take a mold off it with Fiberglass Cloth and resin. Then lay cloth in the mold, layer by layer, and roll the resin in. Once it's hard, trim it here: that's a part to bolt on, much lighter than steel. Any mold makes several."),
    ("jei.reikocars.about.autoclave", "Bakes a part that's been laid up at a Layup Table, under pressure, while it's still wet. Keep the heat in the green band, and put the pressure on while the resin is thin. Carbon fiber comes out stronger than if it's left to harden by itself."),
    ("jei.reikocars.about.fiberglass_cloth", "For the Layup Table: for every mold, and for fiberglass parts. The cheapest cloth, and it doesn't need an Autoclave."),
    ("jei.reikocars.about.carbon_cloth", "For the Layup Table: for carbon fiber parts, with the weave showing if you like. Five weaves to pick from."),
    ("jei.reikocars.about.aramid_cloth", "For the Layup Table: golden cloth that's very hard to break. With Carbon Fiber Cloth, it makes a hybrid weave in any color."),
    ("jei.reikocars.about.epoxy_resin", "For the Layup Table: what holds the cloth together. Bigger parts and more layers take more."),
    ("jei.reikocars.about.honeycomb_core", "For the Layup Table: put between the layers of cloth, it makes a part much stiffer for next to no weight."),
    ("jei.reikocars.about.panel_mold", "Made at a Layup Table, off any body part of a custom car, even one shaped by hand. Lay cloth in it there. Each mold is good for several parts."),
    ("jei.reikocars.about.patch_kit", "Mends cracks in carbon fiber and fiberglass panels, which can't be hammered out. Hold right-click on the crack until it's closed, wait for it to harden, then sand it flat and paint it."),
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
        f.write(json.dumps(every, indent=2) + ("\n" if raw.endswith("\n") else ""))


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}


def item(name):
    return {"item": f"minecraft:{name}"}


IRON, BLOCK, GEAR, COPPER, REDSTONE = {"tag": "c:ingots/iron"}, {"tag": "c:storage_blocks/iron"}, {"tag": "c:gears/iron"}, {"tag": "c:ingots/copper"}, {"tag": "c:dusts/redstone"}
STRING, SLIME, PANE = {"tag": "c:strings"}, {"tag": "c:slime_balls"}, {"tag": "c:glass_panes"}
MACHINES = {
    "layup_table": ({"I": IRON, "W": {"tag": "minecraft:wool"}, "S": STRING, "G": item("green_dye")}, ["SWS", "IGI", "I I"]),
    "autoclave": ({"I": IRON, "B": BLOCK, "F": item("blast_furnace"), "P": item("piston"), "C": COPPER}, ["CPC", "BFB", "I I"]),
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
    crafted("fiberglass_cloth", {"S": STRING, "G": PANE}, ["SGS", "GSG", "SGS"], 8)
    crafted("carbon_cloth", {"S": STRING, "C": {"tag": "minecraft:coals"}, "B": item("blaze_powder")}, ["CSC", "SBS", "CSC"], 6)
    crafted("aramid_cloth", {"S": STRING, "Y": item("yellow_dye"), "L": SLIME}, ["SYS", "SLS", "SYS"], 6)
    mixed("epoxy_resin", [SLIME, item("honey_bottle"), item("glowstone_dust")], 8)
    crafted("honeycomb_core", {"H": item("honeycomb"), "P": item("paper")}, ["PHP", "HPH", "PHP"], 6)
    mixed("patch_kit", [{"item": "reikocars:fiberglass_cloth"}, {"item": "reikocars:epoxy_resin"}, item("paper"), item("stick")])


TONES = {
    "k": (32, 35, 40), "K": (52, 56, 63), "d": (84, 90, 99), "a": (128, 135, 144), "h": (178, 184, 192), "w": (226, 230, 235), "W": (250, 252, 255),
    "n": (96, 62, 36), "b": (142, 100, 60), "B": (182, 138, 92), "l": (212, 172, 124),
    "r": (196, 52, 40), "R": (228, 92, 62), "m": (134, 30, 28), "c": (32, 74, 146), "C": (70, 124, 206), "u": (150, 192, 240),
    "y": (240, 198, 74), "Y": (255, 230, 140), "o": (188, 128, 36), "O": (222, 160, 56), "e": (198, 92, 28), "E": (236, 132, 48), "f": (252, 172, 92), "q": (150, 62, 18),
}

ROLL = """
................
..kkkkkkkkkkkk..
.kBlk3232323232k
kBnnlk232323232k
kBnnBk121212121k
kbnnBk212121212k
.kbBkk111111111k
..kkkk232323232k
....k3223223223k
....k2332332332k
....k3223223223k
....k2332332332k
....k3223223223k
....k1221221221k
....k.kk.kk.kk.k
................
"""
# Cloth in the three sorts of it: dark, middling and light.
CLOTHS = {
    "fiberglass_cloth": ((168, 184, 172), (208, 220, 208), (244, 248, 242)),
    "carbon_cloth": ((26, 28, 32), (46, 49, 55), (92, 97, 106)),
    "aramid_cloth": ((168, 116, 30), (214, 164, 48), (248, 212, 100)),
}

ICONS = {
    # A can of resin, and a little one of what sets it.
    "epoxy_resin": """
................
...kkkk.........
..kahhak........
.kkkkkkkk.......
kOYYOOOOok......
kOYOOOOOok.kkk..
kkkkkkkkkkkhhak.
kwWWWWWWhkkkkkk.
kwWkkkkWhkuCCck.
kwWWWWWWhkuCCck.
kwWkkkWWhkwwwhk.
kkkkkkkkkkwwwhk.
kOYOOOOOokuCCck.
kOOOOOOookuCCck.
.kkkkkkkk.kkkk..
................
""",
    # A slab of cells.
    "honeycomb_core": """
................
................
....kkkkkkkkkkkk
...kyoYyoYyoYyok
..kYoooYoooYoook
..kyooyyooyyooYk
.kyoYyoYyoYyoYkk
.koYoooYoooYoyok
kYoooYoooYoooklk
kkkkkkkkkkkkklok
koYlkYlkYlkYkok.
koYlkYlkYlkYkk..
koYlkYlkYlkYk...
kkkkkkkkkkkkk...
................
................
""",
    # Bright orange, with the shape of something pressed into it.
    "panel_mold": """
................
................
...kkkkkkkkkk...
..kffffffffffk..
.kfEqqqqqqqqEfk.
.kfqeeeeeeeeqfk.
kfEqeEEEEEEeqEfk
kfqeEEffffEEeqfk
kfqeEEEEEEEEeqfk
kfEqqqqqqqqqqEfk
kfEEEEEEEEEEEEfk
kkkkkkkkkkkkkkkk
keeqeeeqeeeqeeek
kqqqqqqqqqqqqqqk
.kkkkkkkkkkkkkk.
................
""",
    # A tin with a square of cloth, a brush and a tube of resin sticking out of it.
    "patch_kit": """
................
...........kk...
..kkkkkk..kBlk..
.kwhwhwhk.kBlk..
.khwhwhwkkkBkkk.
.kwhwhwhkOYkaak.
.khwhwhwkOYkwwk.
kkkkkkkkkkkkkkkk
kuCCCCCCCCCCCCck
kCCCkkCCCCCCCCck
kyyykyykyyyyyyok
kyyyykkyykyyyyok
kCCCCCCkkkCCCCck
kCCCCCCCCCCCCcck
.kkkkkkkkkkkkkk.
................
""",
}


def picture(rows, tones):
    out = np.zeros((16, 16, 4), np.uint8)
    lines = rows.strip("\n").split("\n")
    assert len(lines) == 16, lines
    for y, line in enumerate(lines):
        assert len(line) == 16, (line, len(line))
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*tones[c], 255)
    return Image.fromarray(out)


if __name__ == "__main__":
    words()
    blocks()
    recipes()
    pictures = {name: picture(ROLL, {**TONES, "1": a, "2": b, "3": c}) for name, (a, b, c) in CLOTHS.items()}
    pictures.update({name: picture(rows, TONES) for name, rows in ICONS.items()})
    look = Image.new("RGBA", (len(pictures) * 170, 170), (139, 139, 139, 255))
    for i, (name, im) in enumerate(pictures.items()):
        im.save(os.path.join(ASSETS, f"textures/item/{name}.png"), optimize=True)
        write(f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"reikocars:item/{name}"}})
        big = im.resize((160, 160), 0)
        look.paste(big, (i * 170 + 5, 5), big)
    if len(sys.argv) > 1:
        look.save(os.path.join(sys.argv[1], "items.png"))
