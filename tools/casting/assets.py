"""Everything about engine blocks that people cast themselves, and motorcycle engines that go together on a stand, that isn't code or a shape: words, the Engine
Foundry's recipe, what it drops, its block states, and how a cast engine's held:
python3 tools/casting/assets.py

The foundry's shape is in tools/models/enginefoundry.py, its noises in tools/sounds/casting.py, and the parts in tools/custom/enginelist.py. (A block's own shape is one
of those in tools/models/custom_engine.py and custom_bike_engine.py, stretched by the game: see casting/Stretch.java.)
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")
sys.path.insert(0, os.path.join(HERE, "../sounds"))


def hinted(start, words):
    """Words that come with something said about them: (key, word, hint)."""
    return [pair for key, word, hint in words for pair in ((start + key, word), (start + key + ".hint", hint))]


G = "gui.reikocars.casting."
C = "casting.reikocars."
WORDS = [
    ("block.reikocars.engine_foundry", "Engine Foundry"),
    ("container.reikocars.engine_foundry", "Engine Foundry"),
    # ---- motorcycle engines on a stand ----
    ("custom.reikocars.too_long", "Too long: it needs a longer engine bay than this frame has."),
    ("part_slot.reikocars.barrels", "Cylinder Barrels"),
    ("part_slot.reikocars.reeds", "Reeds"),
    ("part_slot.reikocars.engine_block", "Engine Block"),
    ("part_why.reikocars.barrels", "The cylinders of a motorcycle's engine, that its pistons go up and down in."),
    ("custom.reikocars.barrels_cast_in", "This engine's cylinders are cast into its case: the %s has nowhere to go."),
    ("custom.reikocars.only_bike", "The %s only goes in a motorcycle's engine."),
    ("custom.reikocars.not_two_stroke", "The %s has nothing to do in a two-stroke: it has no valves."),
    ("custom.reikocars.only_two_stroke", "The %s only goes in a two-stroke engine."),
    ("custom.reikocars.blew_block", "The engine blew! Its block cracked."),
    ("custom.reikocars.note.firing.i5", "five-cylinder"),
    ("custom.reikocars.note.firing.i8", "straight eight"),
    ("custom.reikocars.note.firing.v4", "V4"),
    ("custom.reikocars.note.firing.v10", "V10"),
    ("custom.reikocars.note.firing.v16", "V16"),
    ("custom.reikocars.note.firing.flat_twin", "flat twin"),
    ("custom.reikocars.note.firing.flat6", "flat six"),
    ("part_stat.reikocars.bore_and_stroke", "%s x %s mm, %s walls"),
    # ---- what there is to choose from ----
    (C + "block", "%s %s Block"),
    (C + "engine", "%s-Liter %s"),
    (C + "diesel_of", "Diesel %s"),
    *hinted(C + "sort.", [
        ("inline", "In a row", "One behind the other. Narrow and simple, but long."),
        ("vee", "In a V", "Two rows, leaning apart. Short for what it holds, and wide."),
        ("flat", "Lying flat", "Two rows, on their sides. Low and smooth, and very wide."),
        ("bike", "Motorcycle", "For motorcycles, quads and other small things. Its cylinders are cast in one piece with its case."),
    ]),
    *hinted(C + "layout.", [
        ("i2", "Straight-Two", "Hardly there at all. It fits anywhere."),
        ("i3", "Straight-Three", "Small and willing, with a warble."),
        ("i4", "Straight-Four", "What most cars have."),
        ("i5", "Straight-Five", "An odd number, and it sounds like it."),
        ("i6", "Straight-Six", "As smooth as they come. It wants a long hood."),
        ("i8", "Straight-Eight", "Very long and very grand. It wants a long hood, and no hurry."),
        ("v4", "V4", "Shorter than it's wide."),
        ("v6", "V6", "A six that fits where a four does."),
        ("v8", "V8", "Rumbles."),
        ("v10", "V10", "Howls."),
        ("v12", "V12", "Twice a straight-six, and just as smooth."),
        ("v16", "V16", "Two V8s, nose to tail. It wants the longest hood you can find."),
        ("flat2", "Flat Twin", "Cooled by air, and light enough to carry."),
        ("flat4", "Flat-Four", "Cooled by air, with a throb to it."),
        ("flat6", "Flat-Six", "Low, wide and fond of revs."),
        ("thumper", "Single", "One big cylinder: thump, thump, thump."),
        ("parallel_twin", "Parallel Twin", "Two side by side. It does everything well enough."),
        ("vtwin", "V-Twin", "Two in a V, and plenty of pull."),
        ("triple", "Triple", "Three side by side: a bit of both."),
        ("inline_four", "Inline Four", "Four side by side. It wants revs, and lots of them."),
    ]),
    *hinted(C + "metal.", [
        ("iron", "Iron", "Heavy and cheap. It's the easiest to pour and to bore."),
        ("tough_iron", "Tough Iron", "Iron that would rather bend than crack. Holds more boost."),
        ("aluminum", "Aluminum", "Half the weight, and it stays cool. Holds a bit less boost."),
        ("magnesium", "Magnesium", "The lightest there is, and the first to crack. Hard to pour."),
        ("bronze", "Bronze", "Heavy, and lovely to look at."),
        ("netherite", "Netherite-Laced", "Iron with netherite scrap in it. It takes any boost you like, but it's hard to pour and to bore."),
    ]),
    *hinted(C + "walls.", [
        ("thin", "Thin", "Lighter, but it cracks sooner. The mold is fussier."),
        ("ordinary", "Ordinary", "Like any engine from a factory."),
        ("thick", "Thick", "Heavier, and takes more boost."),
    ]),
    (C + "preset.everyday", "Everyday Four"),
    (C + "preset.shoebox", "Shoebox"),
    (C + "preset.odd_one", "Odd One"),
    (C + "preset.pancake", "Pancake"),
    (C + "preset.revver", "Revver"),
    (C + "preset.bored_out", "Bored Out"),
    (C + "preset.howler", "Howler"),
    (C + "preset.sixteen", "Sixteen"),
    (C + "preset.long_haul", "Long Haul"),
    (C + "preset.big_lump", "Big Lump"),
    (C + "preset.heartbeat", "Heartbeat"),
    (C + "preset.hornet", "Hornet"),
    # ---- the foundry's screen ----
    (G + "make", "Cast It"),
    (G + "signed", "Signed"),
    (G + "unsigned", "Not Signed"),
    (G + "sign.hint", "Whether it says who cast it"),
    (G + "hear", "Hear It"),
    (G + "hush", "Stop"),
    (G + "hear.hint", "Revs up an engine like this once, with stock parts and an open pipe"),
    (G + "copy", "Copy"),
    (G + "copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    (G + "copied", "Copied. Send it to a friend, or keep it"),
    (G + "paste", "Paste"),
    (G + "pasted", "There it is"),
    (G + "no_code", "What you copied isn't a code for an engine block"),
    (G + "again", "Cast Another"),
    (G + "back", "Back to Drawing"),
    (G + "leave", "Leave It"),
    (G + "pour", "Pour"),
    (G + "own", "Your Own"),
    (G + "preset.hint", "Ready-made designs to start from"),
    (G + "bare", "Bare Block"),
    (G + "whole", "Whole Engine"),
    (G + "whole.hint", "Show the block alone, or an engine built from it with stock parts. Drag to turn it, scroll to get closer"),
    (G + "carried", "You have %s, it takes %s"),
    (G + "mm", "%s mm"),
    (G + "size", "%s x %s x %s cm"),
    (G + "cylinders", "%s"),
    (G + "gasoline", "Gasoline"),
    (G + "gasoline.hint", "Revs higher and weighs less."),
    (G + "diesel", "Diesel"),
    (G + "diesel.hint", "Thicker, heavier and slower, with a lot of pull. It takes diesel pistons, and burns less."),
    (G + "no_diesel", "Nobody makes a mold for a diesel %s"),
    (G + "row.sort", "Type"),
    (G + "row.sort.hint", "How the cylinders are set out"),
    (G + "row.cylinders", "Cylinders"),
    (G + "row.cylinders.hint", "How many there are"),
    (G + "row.fuel", "Runs on"),
    (G + "row.fuel.hint", "What it burns"),
    (G + "row.bore", "Bore"),
    (G + "row.bore.hint", "How wide each cylinder is. Wider makes a bigger engine that still revs, and a longer one"),
    (G + "row.bore.about", "%s to %s mm. Drag, scroll or use the arrows"),
    (G + "row.stroke", "Stroke"),
    (G + "row.stroke.hint", "How far each piston travels. Longer pulls harder but revs less, and makes a taller engine"),
    (G + "row.stroke.about", "%s to %s mm. Drag, scroll or use the arrows"),
    (G + "row.metal", "Metal"),
    (G + "row.metal.hint", "What it's poured from: how heavy it is, how much boost it takes, and how hard it is to cast"),
    (G + "row.walls", "Walls"),
    (G + "row.walls.hint", "How much metal there is around the cylinders"),
    (G + "curve.at", "%s rpm: %s hp, %s Nm"),
    (G + "curve.stock", "With stock parts in it"),
    (G + "figures.power", "%s L, %s hp at %s rpm"),
    (G + "figures.block", "%s kg, holds %s psi"),
    (G + "figures.goes_in", "Fits %s frames"),
    (G + "figures.one", "Fits only a %s"),
    (G + "figures.too_big", "Too big for any frame"),
    (G + "frames", "Fits:"),
    (G + "frames.more", " and %s more"),
    # ---- casting it ----
    (G + "stage.melt", "Melt the metal"),
    (G + "stage.pour", "Fill the mold"),
    (G + "stage.cool", "Let it cool"),
    (G + "stage.bore", "Bore the cylinders"),
    (G + "stage.over", "Bore the cylinders"),
    (G + "heat", "%s%% hot"),
    (G + "full", "%s%% full"),
    (G + "deep", "%s%% deep"),
    (G + "bores", "%s of %s"),
    (G + "bores.together", "%s of %s, %s at a time"),
    (G + "pace", "How fast to pour"),
    (G + "feed", "How fast to feed"),
    (G + "say.melt", "Hold to burn. It has to be hot enough to run"),
    (G + "say.hotter", "It's runny, but a bit hotter is better: get the needle in the green"),
    (G + "say.ready", "Just right. Press Pour"),
    (G + "say.too_hot", "Too hot! Let go and let it cool a little"),
    (G + "say.pouring", "Move the mouse up to pour faster and down to slow: stay in the green, and stop at the line"),
    (G + "say.stop", "It's full. Tip the ladle back!"),
    (G + "say.cooling", "Now it sets. Then it's knocked out of the sand"),
    (G + "say.bore", "Hold to cut. The mouse sets how fast the bar goes down: stay in the green, and let go at the yellow line"),
    (G + "say.bore_on", "You stopped halfway. Hold to go on"),
    (G + "say.boring", "Lovely. Keep it there"),
    (G + "say.bore_fast", "It's chattering: slow down"),
    (G + "say.bore_slow", "It's rubbing, not cutting: a bit faster"),
    (G + "say.bore_stop", "Nearly there. Let go at the yellow line"),
    (G + "say.bore_good", "Right to the bottom"),
    (G + "say.bore_deep", "Too deep"),
    (G + "say.bore_shallow", "Not quite to the bottom"),
    (G + "verdict.good", "Sound metal, and cylinders like mirrors."),
    (G + "verdict.fast", "It was poured too fast, so there are bubbles in it."),
    (G + "verdict.slow", "It was poured too slowly, so it set in layers."),
    (G + "verdict.hot", "The metal was too hot. It burned the sand."),
    (G + "verdict.cold", "The metal was too cold to fill the corners."),
    (G + "verdict.short", "The mold was never filled."),
    (G + "verdict.spilled", "It ran out over the top of the mold."),
    (G + "verdict.chatter", "The bar chattered and left ripples in the cylinders."),
    (G + "verdict.glazed", "The bar rubbed more than it cut."),
    (G + "verdict.stopped", "Stopping halfway left rings in the cylinders."),
    (G + "verdict.deep", "Some cylinders were bored too deep."),
    (G + "verdict.shallow", "Some cylinders weren't bored to the bottom."),
    (G + "verdict.unfinished", "It was never finished."),
    (G + "then", "Put it on an Engine Stand and build the rest of the engine into it."),
    (G + "then.bike", "Put it on an Engine Stand and build it up. Its cylinders are part of it, so it needs no barrels."),
    # ---- JEI ----
    ("jei.reikocars.about.engine_foundry", "Cast engine blocks of your own: choose how many cylinders there are and how they're set out, how big they are, what metal it's made of and how thick its walls are, and see what an engine like that would make and which frames it fits. Then melt the metal, pour it into the mold and bore the cylinders by hand: how well you do that decides how good it is."),
    ("jei.reikocars.about.block_handmade", "An engine block of somebody's own design, from an Engine Foundry. Put it on an Engine Stand and build it up with the same parts as any other engine. A good one is lighter, stronger or bigger than what a factory makes for the same car."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from casting import SOUNDS
    path = os.path.join(ASSETS, "lang/en_us.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    every.update(WORDS)
    every.update(("subtitles.reikocars." + event, says) for _, event, _, says in SOUNDS.values())
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2) + ("\n" if raw.endswith("\n") else ""))


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
RECIPES = {
    "engine_foundry": ({"I": {"tag": "c:ingots/iron"}, "B": {"tag": "c:storage_blocks/iron"}, "S": {"tag": "minecraft:sand"}, "F": {"item": "minecraft:blast_furnace"}, "C": {"item": "minecraft:cauldron"},
                        "D": {"tag": "c:gems/diamond"}, "R": {"item": "minecraft:bricks"}}, ["ICI", "FBD", "RSR"]),
}


def blocks():
    for name, (key, pattern) in RECIPES.items():
        states = {f"facing={way},lit={lit}": {"model": f"reikocars:block/{name}" + ("_lit" if lit == "true" else ""), **({"y": turn} if turn else {})}
                  for way, turn in TURNS.items() for lit in ("false", "true")}
        write(f"{ASSETS}/blockstates/{name}.json", {"variants": states})
        write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
        write(f"{DATA}/loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [
            {"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}], "random_sequence": f"reikocars:blocks/{name}"})
        write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern, "result": {"count": 1, "id": f"reikocars:{name}"}})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    tag["values"] += [f"reikocars:{name}" for name in RECIPES if f"reikocars:{name}" not in tag["values"]]
    write(path, tag)


def held():
    """How a block that somebody's cast is held, and stands in a slot: it's drawn as it is, from the side of its front."""
    at = lambda turn, move, big: {"rotation": turn, "translation": move, "scale": [big] * 3}
    write(f"{ASSETS}/models/item/cast_engine.json", {"parent": "minecraft:builtin/entity", "gui_light": "side", "display": {
        "gui": at([24, 222, 0], [0, 0, 0], 1.0), "thirdperson_righthand": at([75, 45, 0], [0, 2.5, 0], 0.45), "thirdperson_lefthand": at([75, 45, 0], [0, 2.5, 0], 0.45),
        "firstperson_righthand": at([0, 140, 0], [0, 3, 0], 0.55), "firstperson_lefthand": at([0, 140, 0], [0, 3, 0], 0.55), "ground": at([0, 0, 0], [0, 3, 0], 0.5),
        "fixed": at([0, -90, 0], [0, 0, 0], 1.0), "head": at([0, 180, 0], [0, 13, 0], 1.0)}})


if __name__ == "__main__":
    words()
    blocks()
    held()
