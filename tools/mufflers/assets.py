"""Everything about mufflers of people's own that isn't code or a shape: words, recipes, what the Muffler Bench drops and its block states, and what a roll of
packing looks like:
python3 tools/mufflers/assets.py

The bench's shape is in tools/models/mufflerbench.py, the noises in tools/sounds/mufflers.py, and the part in tools/custom/mufflerlist.py. (The mufflers' own shape is
made by the game: mufflers/MufflerShapes.java.)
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
sys.path.insert(0, os.path.join(HERE, "../sounds"))


def hinted(start, words):
    """Words that come with something said about them: (key, word, hint)."""
    return [pair for key, word, hint in words for pair in ((start + key, word), (start + key + ".hint", hint))]


WORDS = [
    ("block.reikocars.muffler_bench", "Muffler Bench"),
    ("container.reikocars.muffler_bench", "Muffler Bench"),
    ("item.reikocars.muffler_packing", "Muffler Packing"),
    ("item.reikocars.muffler_packing.use1", "Goes in a handmade muffler once its packing has burned out"),
    ("part_stat.reikocars.muffler_size", "%s in across, %s in long, with a %s in pipe"),
    *[("part_stat.reikocars.muffler_rooms.%d" % n, ("One room: %s" if n == 1 else "Rooms: %s")) for n in range(1, 6)],
    ("part_stat.reikocars.muffler_packing", "Packed with: %s"),
    ("part_stat.reikocars.muffler_quiets", "Takes about %s dB off the engine"),
    # ---- what they're made of ----
    ("mufflers.reikocars.muffler.1", "%s One-Room Muffler"),
    ("mufflers.reikocars.muffler.2", "%s Two-Room Muffler"),
    ("mufflers.reikocars.muffler.3", "%s Three-Room Muffler"),
    ("mufflers.reikocars.muffler.4", "%s Four-Room Muffler"),
    ("mufflers.reikocars.muffler.5", "%s Five-Room Muffler"),
    ("mufflers.reikocars.and", "%s, %s"),
    ("mufflers.reikocars.room.open", "empty"),
    ("mufflers.reikocars.room.packed", "packed"),
    ("mufflers.reikocars.room.resonator", "resonator"),
    ("mufflers.reikocars.room.turn", "turnaround"),
    *hinted("mufflers.reikocars.shell.", [
        ("round", "Round", "A plain can, and the easiest end to roll shut."),
        ("oval", "Oval", "Low and wide, so there's more room in it and it still clears the road."),
        ("box", "Box", "The most room of all, but the roller has to get around four corners."),
    ]),
    *hinted("mufflers.reikocars.metal.", [
        ("aluminized", "Aluminized", "Steel with a skin of aluminum. Cheap, heavy, and easy to roll."),
        ("stainless", "Stainless", "Keeps its shine. A little harder to roll."),
        ("titanium", "Titanium", "Half the weight. It rings, and turns blue and purple at the hot end."),
        ("carbon", "Carbon Fiber", "Weighs almost nothing and takes the edge off the sound. The ends are titanium."),
    ]),
    *hinted("mufflers.reikocars.finish.", [
        ("brushed", "Brushed", "Just as it comes off the bench."),
        ("polished", "Polished", "Rubbed until you can see the road in it."),
        ("black", "Black", "Matte black, so nobody notices it's there."),
        ("painted", "Painted", "Red until you give it a dye or some paint."),
    ]),
    *hinted("mufflers.reikocars.packing.", [
        ("fiberglass", "Fiberglass", "What most people use. Lasts about 60,000 blocks."),
        ("steel_wool", "Steel Wool", "Has to be packed tight to keep anything in, but it hardly ever burns out."),
        ("basalt", "Basalt", "Spun rock: quiet, and lasts about 200,000 blocks. Heavy."),
        ("wool", "Sheep's Wool", "As quiet as any if you pack it loosely, and the first to go: about 14,000 blocks. Smells of dinner."),
    ]),
    *hinted("mufflers.reikocars.extra.", [
        ("none", "Nothing", "Just the muffler."),
        ("valve", "Valve", "A way around the whole muffler, with a valve in it. Open it from the driver's seat to let everything out."),
        ("whistle", "Whistle", "A plate with a slot in it over the way out. It whistles, and it doesn't stop."),
    ]),
    ("mufflers.reikocars.preset.everyday", "Everyday"),
    ("mufflers.reikocars.preset.library", "Library"),
    ("mufflers.reikocars.preset.two_room", "Two-Room"),
    ("mufflers.reikocars.preset.four_room", "Four-Room"),
    ("mufflers.reikocars.preset.bullet", "Bullet"),
    ("mufflers.reikocars.preset.race", "Race"),
    ("mufflers.reikocars.preset.drone_killer", "Drone Killer"),
    ("mufflers.reikocars.preset.two_faced", "Two-Faced"),
    ("mufflers.reikocars.preset.sheepish", "Sheepish"),
    ("mufflers.reikocars.preset.teakettle", "Teakettle"),
    # ---- on a car ----
    ("service.reikocars.part.muffler", "Muffler packing"),
    ("service.reikocars.job.packing", "Fresh muffler packing"),
    ("service.reikocars.hud.does.repack", "Hold: pack it again"),
    ("service.reikocars.burnt_out", "The packing in the muffler has burned out. It will be louder until you put new Muffler Packing in"),
    # ---- the bench's screen ----
    ("gui.reikocars.mufflers.make", "Make It"),
    ("gui.reikocars.mufflers.signed", "Signed"),
    ("gui.reikocars.mufflers.unsigned", "Not Signed"),
    ("gui.reikocars.mufflers.sign.hint", "Whether it says who made it"),
    ("gui.reikocars.mufflers.hear", "Hear It"),
    ("gui.reikocars.mufflers.hush", "Stop"),
    ("gui.reikocars.mufflers.hear.hint", "Revs the engine up once with this on it. Change something while it runs, and you'll hear the change"),
    ("gui.reikocars.mufflers.new", "When New"),
    ("gui.reikocars.mufflers.burnt", "Burned Out"),
    ("gui.reikocars.mufflers.burnt.hint", "See and hear it with new packing, or after the packing has burned out"),
    ("gui.reikocars.mufflers.copy", "Copy"),
    ("gui.reikocars.mufflers.copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    ("gui.reikocars.mufflers.copied", "Copied. Send it to a friend, or keep it"),
    ("gui.reikocars.mufflers.paste", "Paste"),
    ("gui.reikocars.mufflers.pasted", "There it is"),
    ("gui.reikocars.mufflers.no_code", "What you copied isn't a code for a muffler"),
    ("gui.reikocars.mufflers.again", "Make Another"),
    ("gui.reikocars.mufflers.back", "Back to Drawing"),
    ("gui.reikocars.mufflers.leave", "Leave It"),
    ("gui.reikocars.mufflers.own", "Your Own"),
    ("gui.reikocars.mufflers.preset.hint", "Ready-made mufflers to start from"),
    ("gui.reikocars.mufflers.wall.hint", "Puts a wall in the chosen room, so it becomes two"),
    ("gui.reikocars.mufflers.no_wall.hint", "Takes a wall out, so the chosen room and the next become one"),
    ("gui.reikocars.mufflers.undo", "\u21b6"),
    ("gui.reikocars.mufflers.undo.hint", "Undo (Ctrl+Z)"),
    ("gui.reikocars.mufflers.look", "Look"),
    ("gui.reikocars.mufflers.look.hint", "Look at the outside, or back inside. Drag the outside to turn it"),
    ("gui.reikocars.mufflers.one_room", "It needs at least one room"),
    ("gui.reikocars.mufflers.most_rooms", "Five rooms is the most that fit"),
    ("gui.reikocars.mufflers.no_room", "That room is too short for a wall. Drag it longer first"),
    ("gui.reikocars.mufflers.carried", "You have %s, it takes %s"),
    ("gui.reikocars.mufflers.inches", "%s in"),
    ("gui.reikocars.mufflers.pipes.1", "One"),
    ("gui.reikocars.mufflers.pipes.1.hint", "One pipe out of the back, so all the gas goes through one muffler."),
    ("gui.reikocars.mufflers.pipes.2", "Two"),
    ("gui.reikocars.mufflers.pipes.2.hint", "A pipe on each side with a muffler on each, so each one only gets half the gas."),
    ("gui.reikocars.mufflers.row.engine", "Engine"),
    ("gui.reikocars.mufflers.row.engine.hint", "Which engine to try it on. It fits any car, but it sounds different on each"),
    ("gui.reikocars.mufflers.row.engine.about", "Makes the most power near %s rpm"),
    ("gui.reikocars.mufflers.row.pipes", "Pipes"),
    ("gui.reikocars.mufflers.row.pipes.hint", "How many pipes the exhaust has that you're trying it on"),
    ("gui.reikocars.mufflers.row.shell", "Shape"),
    ("gui.reikocars.mufflers.row.shell.hint", "What it looks like from the end"),
    ("gui.reikocars.mufflers.row.wide", "Width"),
    ("gui.reikocars.mufflers.row.wide.hint", "How wide it is"),
    ("gui.reikocars.mufflers.row.wide.about", "Wider means bigger rooms, which keep in more of the low notes."),
    ("gui.reikocars.mufflers.row.across", "Across"),
    ("gui.reikocars.mufflers.row.across.about", "A round one is as wide as it's tall. Bigger rooms keep in more of the low notes."),
    ("gui.reikocars.mufflers.row.tall", "Height"),
    ("gui.reikocars.mufflers.row.tall.hint", "How tall it is"),
    ("gui.reikocars.mufflers.row.tall.about", "Taller means bigger rooms, which keep in more of the low notes."),
    ("gui.reikocars.mufflers.row.bore", "Bore"),
    ("gui.reikocars.mufflers.row.bore.hint", "How wide the pipe through it is"),
    ("gui.reikocars.mufflers.row.bore.about", "A wide pipe lets the engine breathe but lets more sound out. A big engine pushes against %s kPa here."),
    ("gui.reikocars.mufflers.row.metal", "Metal"),
    ("gui.reikocars.mufflers.row.metal.hint", "What the shell is made of"),
    ("gui.reikocars.mufflers.row.finish", "Finish"),
    ("gui.reikocars.mufflers.row.finish.hint", "What the outside looks like"),
    ("gui.reikocars.mufflers.row.packing", "Packing"),
    ("gui.reikocars.mufflers.row.packing.hint", "What goes around the pipe in the packed rooms"),
    ("gui.reikocars.mufflers.row.extra", "Extra"),
    ("gui.reikocars.mufflers.row.extra.hint", "Something more on the end of it"),
    ("gui.reikocars.mufflers.no_packing", "None"),
    ("gui.reikocars.mufflers.no_packing.hint", "None of its rooms are packed. Make one a packed room first"),
    ("gui.reikocars.mufflers.row.kind", "Room %s of %s"),
    ("gui.reikocars.mufflers.row.kind.hint", "What the chosen room does. Click a room above to choose it"),
    ("gui.reikocars.mufflers.row.tune.hint", "Tunes the chosen room. You can also scroll over the room above"),
    *hinted("gui.reikocars.mufflers.kind.", [
        ("open", "Empty", "Sound bounces around in here and cancels itself out. It takes the most out of low notes, and gives that chopped-up beat."),
        ("packed", "Packed", "The pipe goes straight through with holes in it and packing around it. Soaks up high notes, and hardly slows the gas."),
        ("resonator", "Resonator", "A closed room with a few holes into it. It swallows one note and leaves the rest alone: good against drone."),
        ("turn", "Turnaround", "The gas goes there, back, and there again. Very quiet, but the engine has to push."),
    ]),
    *hinted("gui.reikocars.mufflers.tune.", [
        ("open", "Offset", "How far out of line the holes in its walls are. More is quieter and choppier, but harder to get through."),
        ("packed", "Tightness", "How tight it's packed. A thin muffler is quietest packed tight, and a fat one packed loosely."),
        ("resonator", "Swallows", "The note it swallows. More holes make it a higher one, and a longer room a lower one."),
        ("turn", "Overlap", "How far the pipes reach. Longer ones keep in lower notes."),
    ]),
    ("gui.reikocars.mufflers.tuned.open", "%s of %s"),
    ("gui.reikocars.mufflers.tuned.packed", "%s of %s"),
    ("gui.reikocars.mufflers.tuned.turn", "%s of %s"),
    ("gui.reikocars.mufflers.tuned.resonator", "%s Hz"),
    ("gui.reikocars.mufflers.room.is", "%s, %s in long"),
    ("gui.reikocars.mufflers.room.hint", "Click to choose it. Scroll to tune it, and right-click to make it something else"),
    ("gui.reikocars.mufflers.drag.hint", "Drag to move this wall"),
    ("gui.reikocars.mufflers.end.hint", "Drag to make the muffler longer or shorter"),
    ("gui.reikocars.mufflers.dragging", "%s in and %s in"),
    ("gui.reikocars.mufflers.long", "%s in long"),
    ("gui.reikocars.mufflers.curve.at", "%s Hz: keeps in %s dB"),
    ("gui.reikocars.mufflers.curve.revs", "%s makes this note at %s rpm"),
    ("gui.reikocars.mufflers.curve.hint", "How much sound stays inside, from low notes to high ones. Yellow lines are the engine's notes on the road, and orange dots are after the packing burns out"),
    ("gui.reikocars.mufflers.figures.quiet", "-%s dB, %s"),
    ("gui.reikocars.mufflers.figures.packed", "-%s dB (%s burned out), %s"),
    ("gui.reikocars.mufflers.figures.power", "%s power at %s rpm"),
    ("gui.reikocars.mufflers.figures.resonator", "Swallows %s Hz: %s rpm"),
    ("gui.reikocars.mufflers.figures.size", "%s in long, %s kg"),
    ("gui.reikocars.mufflers.like.plain", "smooth"),
    ("gui.reikocars.mufflers.like.whistling", "whistling"),
    ("gui.reikocars.mufflers.like.choppy", "choppy"),
    ("gui.reikocars.mufflers.like.raspy", "raspy"),
    ("gui.reikocars.mufflers.like.deep", "deep"),
    ("gui.reikocars.mufflers.like.open", "open"),
    ("gui.reikocars.mufflers.trouble.size", "It has to be 6 to 16 inches long"),
    ("gui.reikocars.mufflers.trouble.bore", "The pipe is too wide for this shell"),
    ("gui.reikocars.mufflers.trouble.turn", "Three pipes don't fit side by side in there"),
    # ---- making it ----
    ("gui.reikocars.mufflers.stage.punch", "Punch the pipe"),
    ("gui.reikocars.mufflers.stage.pack", "Pack a room"),
    ("gui.reikocars.mufflers.stage.wall", "Knock in a wall"),
    ("gui.reikocars.mufflers.stage.roll", "Roll the end shut"),
    ("gui.reikocars.mufflers.hole", "Hole %s of %s"),
    ("gui.reikocars.mufflers.hole.good", "Right on the mark"),
    ("gui.reikocars.mufflers.hole.early", "A bit early"),
    ("gui.reikocars.mufflers.hole.late", "A bit late"),
    ("gui.reikocars.mufflers.hole.missed", "Missed one"),
    ("gui.reikocars.mufflers.punch.how", "Click or press space just as each chalk ring comes under the punch"),
    ("gui.reikocars.mufflers.knock", "%s of %s"),
    ("gui.reikocars.mufflers.knock.good", "Right on the line"),
    ("gui.reikocars.mufflers.knock.over", "Too far in"),
    ("gui.reikocars.mufflers.last_blow", "Last hit"),
    ("gui.reikocars.mufflers.power", "Power"),
    ("gui.reikocars.mufflers.pack.how", "Hold to raise the mallet, and let go to hit. Pack it down to the green line: too far, and it won't come back"),
    ("gui.reikocars.mufflers.wall.how", "Hold to raise the mallet, and let go to hit. Knock the wall in to the green line: too far, and it won't come back"),
    ("gui.reikocars.mufflers.round", "%s%% of the way"),
    ("gui.reikocars.mufflers.harder", "Harder"),
    ("gui.reikocars.mufflers.softer", "Softer"),
    ("gui.reikocars.mufflers.roll.how", "Hold to lean on the roller, and let go to ease off. Keep the dot in the green"),
    ("gui.reikocars.mufflers.verdict.good", "Every hole on its mark, and a seam you could run a finger around."),
    ("gui.reikocars.mufflers.verdict.late", "Some holes are off their marks."),
    ("gui.reikocars.mufflers.verdict.missing", "Some holes were never punched."),
    ("gui.reikocars.mufflers.verdict.stray", "There are holes where there shouldn't be any."),
    ("gui.reikocars.mufflers.verdict.over", "What's inside went in too far."),
    ("gui.reikocars.mufflers.verdict.blows", "All those little taps left it dented."),
    ("gui.reikocars.mufflers.verdict.hard", "The roller leaned too hard, and the seam split in places."),
    ("gui.reikocars.mufflers.verdict.soft", "The seam is loose in places. It will hiss."),
    ("gui.reikocars.mufflers.verdict.unfinished", "It was never finished."),
    ("gui.reikocars.mufflers.then", "It bolts on under the car, on the end of an exhaust that takes a muffler."),
    # ---- finished cars ----
    ("plan.reikocars.idea.quiet_please", "Quiet, Please"),
    ("plan.reikocars.idea.sheep_in_wolfs_clothing", "Sheep in Wolf's Clothing"),
    ("plan.reikocars.idea.kettles_on", "Kettle's On"),
    ("plan.reikocars.idea.dawn_and_midnight", "Dawn and Midnight"),
    # ---- JEI ----
    ("jei.reikocars.about.muffler_bench", "Design a muffler of your own: divide it into rooms, choose what each room does, and hear what that does to an engine. Then make it by hand: punch the pipe, pack the rooms and roll the end shut. How well you do that decides how good it is."),
    ("jei.reikocars.about.muffler_handmade", "A muffler of somebody's own design, from a Muffler Bench. Empty rooms keep in low notes, packing soaks up high ones, and a resonator swallows one note. It goes under a custom car, on any exhaust that takes a muffler."),
    ("jei.reikocars.about.muffler_packing", "Packing in a handmade muffler burns away as you drive, and the car gets louder. Hold this and use it on the muffler under the car to pack it again. It's quicker on a lift."),
]

# A roll of it, end on, with a loose end.
PINK = {"k": (92, 46, 60), "d": (188, 112, 132), "a": (222, 150, 168), "h": (240, 184, 198), "w": (252, 218, 226), "x": (40, 26, 32)}
PACKING = """
................
.....kkkkkkk....
...kkhwwwwhhkk..
..khwwhhhhhhhakk
.khwhhkkkkkhhadk
.kwhhkaahhakhadk
khwhkahdddakhadk
kwhhkhdkxkdkhadk
kwhhkhdxxkdkhadk
kwhhkadkkddkhadk
khhhhkaddakhhadk
.khhhhkkkkhhaddk
.kahhhhhhhhaddkk
..kkaaaaaaadddhk
...kkkddddddkhak
.....kkkkkkkkkk.
"""


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from mufflers import SOUNDS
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
    "muffler_bench": ({"I": {"tag": "c:ingots/iron"}, "B": {"tag": "c:storage_blocks/iron"}, "P": {"tag": "minecraft:planks"}, "S": {"item": "minecraft:piston"}, "W": {"tag": "minecraft:wool"},
                       "R": {"item": "minecraft:smooth_stone"}, "C": {"item": "minecraft:crafting_table"}}, ["WSI", "RBR", "PCP"]),
}


def packing():
    """What goes in a muffler again once it's burnt out."""
    img = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(PACKING.strip("\n").splitlines()):
        for x, c in enumerate(row):
            if c != ".":
                img[y, x] = PINK[c] + (255,)
    Image.fromarray(img).save(f"{ASSETS}/textures/item/muffler_packing.png", optimize=True)
    write(f"{ASSETS}/models/item/muffler_packing.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/muffler_packing"}})
    write(f"{DATA}/recipe/muffler_packing.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": {"G": {"tag": "c:glass_blocks"}, "S": {"item": "minecraft:string"}},
                                                  "pattern": ["GGG", "SSS"], "result": {"count": 2, "id": "reikocars:muffler_packing"}})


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


if __name__ == "__main__":
    words()
    blocks()
    packing()
