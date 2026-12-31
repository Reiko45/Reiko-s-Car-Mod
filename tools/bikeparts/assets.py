"""Everything about gas tanks and handlebars of people's own that isn't code or a shape: words, the Motorcycle Bench's recipe, what it drops and its block states:
python3 tools/bikeparts/assets.py

The bench's shape is in tools/models/motorcyclebench.py and the parts in tools/custom/bikeslist.py. (Their own shapes are made by the game:
bikeparts/BikePartShapes.java.)
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")


def hinted(start, words):
    """Words that come with something said about them: (key, word, hint)."""
    return [pair for key, word, hint in words for pair in ((start + key, word), (start + key + ".hint", hint))]


def called(start, words):
    return [(start + key, word) for key, word in words]


WORDS = [
    ("block.reikocars.motorcycle_bench", "Motorcycle Bench"),
    ("container.reikocars.motorcycle_bench", "Motorcycle Bench"),
    ("part_stat.reikocars.bars_size", "%s in wide, %s in high"),
    *called("part_stat.reikocars.bars_sits.", [
        ("sky", "Hands up in the sky"),
        ("ears", "Hands up by the ears"),
        ("shoulders", "Hands at shoulder height"),
        ("chest", "Sitting up straight"),
        ("forward", "Leaning forward a little"),
        ("tucked", "Tucked right down"),
    ]),
    # ---- what they're made of ----
    ("bikeparts.reikocars.tank", "%s Gas Tank"),
    ("bikeparts.reikocars.bars", "%s Handlebars"),
    *hinted("bikeparts.reikocars.cap.", [
        ("flip", "Flip-Up", "A round chrome cap that flips up."),
        ("flush", "Flush", "Level with the tank, with a ring of little bolts."),
        ("twin", "Twin", "One on each side of the middle. Only one of them's real."),
        ("monza", "Monza", "A big polished one off a race bike, that snaps open."),
    ]),
    *hinted("bikeparts.reikocars.top.", [
        ("none", "Nothing", "Just the metal."),
        ("strip", "Chrome Strip", "A chrome strip down the middle."),
        ("strap", "Leather Strap", "A leather strap with a buckle, from front to back."),
        ("console", "Console", "A chrome console with a clock in it."),
    ]),
    *hinted("bikeparts.reikocars.sides.", [
        ("plain", "Plain", "Nothing on them."),
        ("rubber", "Knee Pads", "Rubber where knees go."),
        ("chrome", "Chrome Panels", "A chrome panel on each side, further forward."),
        ("both", "Both", "Chrome in front, and rubber where knees go."),
    ]),
    *hinted("bikeparts.reikocars.metal.", [
        ("steel", "Steel", "Heavy, cheap and forgiving. The easiest to start with."),
        ("aluminum", "Aluminum", "Less than half the weight. Every blow goes deep, and it melts quickly."),
        ("stainless", "Stainless", "Hard work with a mallet. It never rusts."),
        ("copper", "Copper", "Soft and heavy, and much too pretty to paint."),
    ]),
    *hinted("bikeparts.reikocars.finish.", [
        ("paint", "Painted", "Takes any dye or paint."),
        ("polished", "Polished", "The metal itself, shined up."),
        ("brushed", "Brushed", "The metal itself, with a satin look."),
    ]),
    *hinted("bikeparts.reikocars.brace.", [
        ("none", "None", "Open in the middle."),
        ("bar", "Crossbar", "A thin bar from one side to the other."),
        ("padded", "Padded", "A crossbar with a soft pad round it, for landing on."),
    ]),
    *hinted("bikeparts.reikocars.grips.", [
        ("rubber", "Rubber", "Ribbed black rubber."),
        ("leather", "Leather", "Leather, wound round and round."),
        ("waffle", "Waffle", "The old kind, with little squares all over."),
        ("foam", "Foam", "Fat and soft, for a long way."),
    ]),
    *hinted("bikeparts.reikocars.ends.", [
        ("plain", "Caps", "Just a cap on each."),
        ("weights", "Weights", "A metal weight on each, so they don't buzz."),
        ("streamers", "Streamers", "Bright ribbons that hang off the ends. Everyone wants them."),
    ]),
    *hinted("bikeparts.reikocars.tube.", [
        ("steel", "Steel", "Stays where it's bent. The easiest to start with."),
        ("chromoly", "Chromoly", "Stronger, so it's thinner and lighter. Springs back some."),
        ("aluminum", "Aluminum", "Half the weight. Springs back more."),
        ("titanium", "Titanium", "Light and very strong. It fights back the most."),
    ]),
    *hinted("bikeparts.reikocars.bars_finish.", [
        ("chrome", "Chrome", "Shiny all over."),
        ("black", "Black", "Black all over."),
        ("paint", "Painted", "Takes any dye or paint."),
        ("brushed", "Brushed", "The metal itself, with a satin look."),
    ]),
    *called("bikeparts.reikocars.tank_preset.", [
        ("teardrop", "Teardrop"), ("cafe", "Caf\u00e9"), ("peanut", "Peanut"), ("fat", "Fat"), ("coffin", "Coffin"), ("hump", "Superbike"), ("slim", "Slim"), ("board_track", "Board Track"),
    ]),
    *called("bikeparts.reikocars.bars_preset.", [
        ("street", "Street"), ("drag", "Drag"), ("tracker", "Tracker"), ("clubman", "Clubman"), ("ape", "Ape Hangers"), ("zed", "Z-Bars"), ("buckhorn", "Buckhorn"), ("banana", "Banana Bike"),
    ]),
    # ---- the bench's screen ----
    *called("gui.reikocars.bikeparts.", [
        ("make", "Make It"),
        ("signed", "Signed"),
        ("unsigned", "Not Signed"),
        ("sign.hint", "Whether it says who made it"),
        ("copy", "Copy"),
        ("copy.hint", "Copies this design as a code, to keep or to send to a friend"),
        ("copied", "Copied. Send it to a friend, or keep it"),
        ("paste", "Paste"),
        ("pasted", "There it is"),
        ("no_code", "What you copied isn't a code for a tank or handlebars"),
        ("again", "Make Another"),
        ("back", "Back to Drawing"),
        ("leave", "Leave It"),
        ("enough", "Good Enough"),
        ("enough.hint", "Leaves the rest of the leaks alone. It won't be as good a tank"),
        ("own", "Your Own"),
        ("preset.hint", "Ready-made shapes to start from"),
        ("undo", "\u21b6"),
        ("undo.hint", "Undo (Ctrl+Z)"),
        ("look", "\u25ce"),
        ("look.hint", "Look from another side. You can also drag the motorcycle to turn it, and scroll to get closer"),
        ("carried", "You have %s, it takes %s"),
        ("degrees", "%s\u00b0"),
        ("percent", "%s%%"),
        ("marks", "%s of %s"),
        ("nearby", "%s, over there"),
        ("tab.tank", "Gas Tank"),
        ("tab.bars", "Handlebars"),
        ("round.0", "Square"),
        ("round.1", "Sharp"),
        ("round.2", "Soft"),
        ("round.3", "Round"),
        ("round.4", "Very Round"),
        ("dents.0", "None"),
        ("dents.1", "Slight"),
        ("dents.2", "Medium"),
        ("dents.3", "Deep"),
        ("gauge.0", "Thin"),
        ("gauge.1", "Medium"),
        ("gauge.2", "Fat"),
        ("gauge.3", "Extra Fat"),
        ("row.bike", "Bike"),
        ("row.bike.hint", "Which motorcycle to see it on. It fits every other one too"),
        ("row.bike.about", "Tanks stretch or shrink to fit the frame they go on"),
        ("row.bike.near", "The one that's standing by the bench"),
        ("row.round", "Corners"),
        ("row.round.hint", "How round it is, seen from the front"),
        ("row.round.about", "How round it is, seen from the front"),
        ("row.dents", "Knees"),
        ("row.dents.hint", "How deep the dents for your knees are"),
        ("row.dents.about", "Something to hold on to with your knees helps in corners, but takes up room for gas"),
        ("row.cap", "Cap"),
        ("row.cap.hint", "What the gas goes in under"),
        ("row.top", "On Top"),
        ("row.top.hint", "What runs along the top of it"),
        ("row.sides", "Sides"),
        ("row.sides.hint", "What's on each side"),
        ("row.metal", "Metal"),
        ("row.metal.hint", "What it's made of: how much it weighs, and how hard it is to make"),
        ("row.finish", "Finish"),
        ("row.finish.hint", "What goes over the metal"),
        ("row.gauge", "Tube"),
        ("row.gauge.hint", "How thick the tube is"),
        ("row.gauge.about", "Fat tube looks tough and weighs more, but can't be bent as tight"),
        ("row.brace", "Brace"),
        ("row.brace.hint", "What goes across the middle"),
        ("row.grips", "Grips"),
        ("row.grips.hint", "What your hands hold on to"),
        ("row.ends", "Ends"),
        ("row.ends.hint", "What's on the ends"),
        ("dot.hint", "Drag it up or down. Hold Shift to move the whole line"),
        ("dot.top", "How high the top is"),
        ("dot.wide", "How wide it is"),
        ("dot.low", "How far down it hangs"),
        ("dot.lift", "How high the risers are"),
        ("dot.inner", "The first bend"),
        ("dot.outer", "The second bend"),
        ("dot.grip", "The grip"),
        ("dot.tip", "Which way the grip points"),
        ("dot.bend.hint", "Drag to move it. Scroll while dragging to move it closer or farther"),
        ("dot.tip.hint", "Drag to turn it"),
        ("size.tank", "Holds %s buckets"),
        ("size.tank_one", "Holds %s bucket"),
        ("size.bars", "%s in wide, %s in high"),
        ("sits.sky", "Hands up in the sky"),
        ("sits.ears", "Hands up by the ears"),
        ("sits.shoulders", "Hands at shoulder height"),
        ("sits.chest", "Sitting up straight"),
        ("sits.forward", "Leaning forward a bit"),
        ("sits.tucked", "Tucked right down"),
        ("rides.turn", "Corners %s"),
        ("rides.drag", "Wind %s"),
        ("rides.mass", "Weighs %s kg"),
        ("trouble.small", "Too small to hold any gas"),
        ("trouble.kink", "Bent too tight: the tube would kink"),
        ("trouble.fork", "It runs into the fork"),
        ("trouble.tank", "Your hands would hit the tank"),
        ("trouble.short", "There's no room for a grip"),
        # ---- making them ----
        ("stage.beat", "Beat it into shape"),
        ("stage.seam", "Weld the two halves"),
        ("stage.water", "Look for leaks"),
        ("stage.bend", "Bend the tube"),
        ("stage.wire", "Pull the wires through"),
        ("tight", "No leaks"),
        ("leaks", "Leaks: %s"),
        ("bend.wanted", "Bend it to"),
        ("bend.match", "Match the left"),
        ("bend.now", "Pulled to"),
        ("bend.is", "Came out at"),
        ("say.beat", "Hold to swing the mallet, and move along the sheet. Beat it down to the green line"),
        ("say.beating", "Keep going, down to the green line"),
        ("say.beat_there", "That's deep enough here. Move along"),
        ("say.beat_rest", "Nearly there. Find the places that are still too high"),
        ("say.beat_over", "Too deep! There's no beating it back up"),
        ("say.seam", "Hold to weld, and move slowly along the seam. Every place should turn green"),
        ("say.seam_more", "Stay a little longer, till it's green"),
        ("say.seam_good", "Good. Move along"),
        ("say.seam_lump", "That's a lump. Move faster"),
        ("say.seam_hole", "It burned right through! That can be fixed later"),
        ("say.seam_done", "It's all joined. Let go, and see if it's tight"),
        ("say.dunk", "Into the water with it..."),
        ("say.leaks", "Hold the torch on the bubbles till they stop"),
        ("say.tight", "Not one bubble!"),
        ("say.bend", "Hold to pull the lever, and let go just past the green line: this metal springs back %s%%"),
        ("say.bend_other", "Now the right side. Whatever the left came out as, make this one the same"),
        ("say.bending", "Keep pulling. Lower the mouse to go slower"),
        ("say.bend_past", "A little past the line, and let go"),
        ("say.bend_more", "It sprang back short. Pull it a bit further"),
        ("say.bend_good", "Right on the line"),
        ("say.bend_over", "Bent too far"),
        ("say.bend_under", "Not quite far enough"),
        ("say.wire", "Hold to push the wires in, and steer them around the bends"),
        ("say.wiring", "Stay in the middle"),
        ("say.wire_nearly", "There's the end!"),
        ("say.wire_stuck", "It's caught. Wiggle it loose"),
        ("verdict.tank.good", "Smooth as an egg, and it doesn't leak a drop."),
        ("verdict.tank.deep", "Some places were beaten too deep."),
        ("verdict.tank.holes", "The torch burned right through."),
        ("verdict.tank.lumps", "The weld is lumpy in places."),
        ("verdict.tank.leaks", "It leaked like a sieve before you fixed it."),
        ("verdict.tank.unfinished", "It was never finished."),
        ("verdict.bars.good", "Both sides the same, and not a kink in them."),
        ("verdict.bars.over", "Some bends went too far."),
        ("verdict.bars.under", "Some bends didn't go far enough."),
        ("verdict.bars.unlike", "The two sides don't match."),
        ("verdict.bars.again", "Pulling a bend over and over creased it."),
        ("verdict.bars.snags", "The wires kept catching on the bends."),
        ("verdict.bars.scrapes", "The wires got scraped on the way through."),
        ("verdict.bars.unfinished", "They were never finished."),
        ("then", "Put it on any custom motorcycle, where the ordinary one would go."),
    ]),
    # ---- the finished ones, among the planner's ideas ----
    *called("plan.reikocars.idea.", [
        ("long_goodbye", "Long Goodbye"), ("street_sweeper", "Street Sweeper"), ("board_walk", "Board Walk"), ("pocket_rocket", "Pocket Rocket"), ("fat_chance", "Fat Chance"), ("mule", "Mule"),
    ]),
    # ---- JEI ----
    ("jei.reikocars.about.motorcycle_bench", "Draw a gas tank or handlebars of your own, right on the motorcycle they're for: drag the dots to shape them, and pick the metal, the cap, the grips and more. Then make them by hand. A tank is beaten out, welded and checked for leaks under water. Handlebars are bent, both sides the same, and wired. How well you do that decides how good they are."),
    ("jei.reikocars.about.tank_handmade", "A gas tank of somebody's own design, from a Motorcycle Bench. It fits every custom motorcycle that takes a gas tank, and holds as much as its shape has room for."),
    ("jei.reikocars.about.bars_handmade", "Handlebars of somebody's own design, from a Motorcycle Bench. They fit every custom motorcycle. High ones catch the wind, low ones duck under it, and wide ones turn more easily."),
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
RECIPES = {
    "motorcycle_bench": ({"I": {"tag": "c:ingots/iron"}, "B": {"tag": "c:storage_blocks/iron"}, "P": {"tag": "minecraft:planks"}, "S": {"tag": "minecraft:sand"}, "F": {"item": "minecraft:blast_furnace"},
                          "W": {"item": "minecraft:water_bucket"}, "C": {"item": "minecraft:crafting_table"}}, ["ISI", "FBW", "PCP"]),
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


if __name__ == "__main__":
    words()
    blocks()
