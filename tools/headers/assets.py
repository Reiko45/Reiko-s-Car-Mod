"""Everything about exhaust headers of people's own that isn't code or a shape: words, the Header Bench's recipe, what it drops and its block states:
python3 tools/headers/assets.py

The bench's shape is in tools/models/headerbench.py, the noises in tools/sounds/headers.py, the part in tools/custom/headerlist.py, and the bends there are to
start from come out of Ready.java. (The headers' own shape is made by the game: headers/HeaderShapes.java.)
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


WORDS = [
    ("block.reikocars.header_bench", "Header Bench"),
    ("container.reikocars.header_bench", "Header Bench"),
    ("part_slot.reikocars.headers", "Exhaust Headers"),
    ("part_stat.reikocars.header_pipes", "%s in pipes, %s in long"),
    ("part_stat.reikocars.header_equal", "Pipes all the same length"),
    ("part_stat.reikocars.header_spread", "Longest pipe is %s in longer than the shortest"),
    ("part_stat.reikocars.header_pairs", "Joined in pairs: pulls over more of the revs"),
    ("part_stat.reikocars.header_all", "Joined all at once: pulls hardest at one speed"),
    ("part_stat.reikocars.header_wrap", "Wrapped: keeps heat in, a bit quieter"),
    ("part_stat.reikocars.header_ceramic", "Ceramic coat: keeps heat in, takes dye"),
    # ---- what they're made of ----
    ("headers.reikocars.headers", "%s %s Headers"),
    ("headers.reikocars.turbo_headers", "%s %s Turbo Headers"),
    ("headers.reikocars.layout.i3", "Inline-3"),
    ("headers.reikocars.layout.i4", "Inline-4"),
    ("headers.reikocars.layout.i6", "Inline-6"),
    ("headers.reikocars.layout.flat4", "Flat-4"),
    ("headers.reikocars.layout.v6", "V6"),
    ("headers.reikocars.layout.v8", "V8"),
    ("headers.reikocars.layout.v12", "V12"),
    ("headers.reikocars.layout.rotary", "Rotary"),
    *hinted("headers.reikocars.metal.", [
        ("mild", "Mild Steel", "Cheap and heavy. Hardly springs back, and welds to anything. The easiest to start with."),
        ("stainless", "Stainless", "Goes the color of straw where it's hot. Springs back a little."),
        ("titanium", "Titanium", "Half the weight, blue and purple from the heat, and it rings. Springs back a lot."),
        ("inconel", "Inconel", "What jet engines are made of: thin and light. The torch has to be just right."),
    ]),
    *hinted("headers.reikocars.finish.", [
        ("bare", "Bare", "Nothing over it, so you can see the welds and the colors."),
        ("ceramic", "Ceramic", "A baked-on coat that keeps heat in the pipes. Takes any dye or paint."),
        ("wrap", "Wrapped", "Tape around every pipe. Keeps the most heat in, and sounds deeper."),
    ]),
    ("headers.reikocars.preset.everyday", "Everyday"),
    ("headers.reikocars.preset.long_tube", "Long Tube"),
    ("headers.reikocars.preset.race", "Race"),
    ("headers.reikocars.preset.snakes", "Snakes"),
    ("headers.reikocars.preset.turbo", "Turbo"),
    ("headers.reikocars.preset.rumbler", "Rumbler"),
    # ---- on a car ----
    ("custom.reikocars.headers.other_engine", "%s are made for a %s. They don't fit the %s"),
    ("custom.reikocars.headers.own", "The %s is all headers already: there's nowhere to put others"),
    ("custom.reikocars.headers.for_turbo", "The %s needs headers that lead up to a turbo"),
    ("custom.reikocars.headers.needs_turbo", "Put a turbo on first: the %s lead up to one"),
    # ---- the bench's screen ----
    ("gui.reikocars.headers.make", "Make Them"),
    ("gui.reikocars.headers.signed", "Signed"),
    ("gui.reikocars.headers.unsigned", "Not Signed"),
    ("gui.reikocars.headers.sign.hint", "Whether they say who made them"),
    ("gui.reikocars.headers.hear", "Hear It"),
    ("gui.reikocars.headers.hush", "Stop"),
    ("gui.reikocars.headers.hear.hint", "Revs the engine up once with these on it and a straight pipe behind them"),
    ("gui.reikocars.headers.copy", "Copy"),
    ("gui.reikocars.headers.copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    ("gui.reikocars.headers.copied", "Copied. Send it to a friend, or keep it"),
    ("gui.reikocars.headers.paste", "Paste"),
    ("gui.reikocars.headers.pasted", "There it is"),
    ("gui.reikocars.headers.no_code", "What you copied isn't a code for headers"),
    ("gui.reikocars.headers.again", "Make Another"),
    ("gui.reikocars.headers.back", "Back to Drawing"),
    ("gui.reikocars.headers.leave", "Leave It"),
    ("gui.reikocars.headers.own", "Your Own"),
    ("gui.reikocars.headers.preset.hint", "Ready-made bends to start from"),
    ("gui.reikocars.headers.shorter", "-"),
    ("gui.reikocars.headers.shorter.hint", "Makes every pipe an inch shorter: more power at high revs"),
    ("gui.reikocars.headers.longer", "+"),
    ("gui.reikocars.headers.longer.hint", "Makes every pipe an inch longer: more pull at low revs"),
    ("gui.reikocars.headers.even", "Even"),
    ("gui.reikocars.headers.even.hint", "Bends the pipes until they're all the same length and out of each other's way"),
    ("gui.reikocars.headers.undo", "\u21b6"),
    ("gui.reikocars.headers.undo.hint", "Undo (Ctrl+Z)"),
    ("gui.reikocars.headers.look", "\u25ce"),
    ("gui.reikocars.headers.look.hint", "Look from another side. You can also drag the engine to turn it, and scroll to get closer"),
    ("gui.reikocars.headers.fitting", "Finding a way around..."),
    ("gui.reikocars.headers.no_room", "There's no room for that. Try another length or thinner pipes"),
    ("gui.reikocars.headers.no_pairs", "It takes four pipes to join them in pairs"),
    ("gui.reikocars.headers.carried", "You have %s, it takes %s"),
    ("gui.reikocars.headers.inches", "%s in"),
    ("gui.reikocars.headers.degrees", "%s\u00b0"),
    ("gui.reikocars.headers.percent", "%s%%"),
    ("gui.reikocars.headers.marks", "%s of %s"),
    ("gui.reikocars.headers.exhaust", "Exhaust"),
    ("gui.reikocars.headers.exhaust.hint", "They run down to the exhaust. For engines with no turbo, or with a supercharger."),
    ("gui.reikocars.headers.turbo", "Turbo"),
    ("gui.reikocars.headers.turbo.hint", "They run up to a turbo. Short, wrapped pipes wake it up sooner."),
    ("gui.reikocars.headers.all", "All at once"),
    ("gui.reikocars.headers.all.hint", "Every pipe meets in one place. The most power, at one engine speed."),
    ("gui.reikocars.headers.pairs", "In pairs"),
    ("gui.reikocars.headers.pairs.hint", "Two and two meet first, and then those two. A little less power, over more of the revs."),
    ("gui.reikocars.headers.collector.0", "Short"),
    ("gui.reikocars.headers.collector.1", "Medium"),
    ("gui.reikocars.headers.collector.2", "Long"),
    ("gui.reikocars.headers.collector.0.hint", "Leaves the most room for the pipes, and suits high revs."),
    ("gui.reikocars.headers.collector.1.hint", "A bit of both."),
    ("gui.reikocars.headers.collector.2.hint", "Pulls a little harder and lower down, but takes up room."),
    ("gui.reikocars.headers.row.engine", "Engine"),
    ("gui.reikocars.headers.row.engine.hint", "Which engine they're for. The curve below shows that one"),
    ("gui.reikocars.headers.row.engine.about", "Turns up to about %s rpm. Every engine with the same cylinders takes the same headers"),
    ("gui.reikocars.headers.row.goes_to", "Lead to"),
    ("gui.reikocars.headers.row.goes_to.hint", "Where they lead: down to the exhaust, or up to a turbo"),
    ("gui.reikocars.headers.row.tube", "Pipes"),
    ("gui.reikocars.headers.row.tube.hint", "How wide each pipe is. Too narrow chokes the engine at high revs, too wide is lazy at low revs"),
    ("gui.reikocars.headers.row.tube.about", "This width suits the engine best at %s rpm"),
    ("gui.reikocars.headers.row.joined", "Joined"),
    ("gui.reikocars.headers.row.joined.hint", "How the pipes meet"),
    ("gui.reikocars.headers.row.collector", "Collector"),
    ("gui.reikocars.headers.row.collector.hint", "How long the piece is where they all become one"),
    ("gui.reikocars.headers.row.metal", "Metal"),
    ("gui.reikocars.headers.row.metal.hint", "What the pipes are made of: how much they weigh, how they sound, and how hard they are to make"),
    ("gui.reikocars.headers.row.finish", "Finish"),
    ("gui.reikocars.headers.row.finish.hint", "What goes over the metal"),
    ("gui.reikocars.headers.pipe", "Pipe %s: %s in, %s\u00b0 of bends"),
    ("gui.reikocars.headers.pipe.hint", "Drag to bend it. Scroll while dragging to move it closer or farther"),
    ("gui.reikocars.headers.trouble.kink", "Too tight: it would kink"),
    ("gui.reikocars.headers.trouble.engine", "Runs into the engine"),
    ("gui.reikocars.headers.trouble.pipe", "Runs into another pipe"),
    ("gui.reikocars.headers.trouble.room", "Won't fit in the car"),
    ("gui.reikocars.headers.figures.length", "%s in long, up to %s in apart"),
    ("gui.reikocars.headers.figures.even", "%s in long, all the same"),
    ("gui.reikocars.headers.figures.best", "%s at %s rpm, %s kg"),
    ("gui.reikocars.headers.figures.trouble", "Pipe %s: %s"),
    ("gui.reikocars.headers.curve.at", "%s rpm: %s power"),
    ("gui.reikocars.headers.curve.tuned", "This length works best at %s rpm"),
    # ---- making them ----
    ("gui.reikocars.headers.stage.bend", "Bend the pipes"),
    ("gui.reikocars.headers.stage.weld", "Weld the seam"),
    ("gui.reikocars.headers.bend.wanted", "Bend it to"),
    ("gui.reikocars.headers.bend.now", "Pulled to"),
    ("gui.reikocars.headers.bend.is", "Came out at"),
    ("gui.reikocars.headers.say.bend", "Hold to pull the lever, and let go just past the green line: this metal springs back %s%%"),
    ("gui.reikocars.headers.say.bending", "Keep pulling"),
    ("gui.reikocars.headers.say.bend_past", "A little past the line, and let go"),
    ("gui.reikocars.headers.say.bend_more", "It sprang back short. Pull it a bit further"),
    ("gui.reikocars.headers.say.bend_good", "Right on the line"),
    ("gui.reikocars.headers.say.bend_over", "Bent too far"),
    ("gui.reikocars.headers.say.bend_under", "Not quite far enough"),
    ("gui.reikocars.headers.say.weld", "Hold to heat it, and follow the seam up and down. Keep the needle in the green"),
    ("gui.reikocars.headers.say.weld_good", "Lovely. Keep it there"),
    ("gui.reikocars.headers.say.weld_hot", "Too hot! Let go before it burns through"),
    ("gui.reikocars.headers.say.weld_cold", "Too cold to melt: hold for more heat"),
    ("gui.reikocars.headers.say.weld_high", "Lower: you're above the seam"),
    ("gui.reikocars.headers.say.weld_low", "Higher: you're below the seam"),
    ("gui.reikocars.headers.verdict.good", "Clean bends, and a bead like a row of coins."),
    ("gui.reikocars.headers.verdict.over", "Some pipes were bent too far."),
    ("gui.reikocars.headers.verdict.under", "Some pipes weren't bent far enough."),
    ("gui.reikocars.headers.verdict.again", "Pulling a pipe over and over creased it."),
    ("gui.reikocars.headers.verdict.hot", "The weld was too hot in places."),
    ("gui.reikocars.headers.verdict.cold", "The weld was too cold to take in places."),
    ("gui.reikocars.headers.verdict.holes", "The torch burned right through."),
    ("gui.reikocars.headers.verdict.wander", "The weld wandered off the seam."),
    ("gui.reikocars.headers.verdict.unfinished", "They were never finished."),
    ("gui.reikocars.headers.then", "They bolt to the engine, under the hood, before or after the exhaust goes on."),
    # ---- JEI ----
    ("jei.reikocars.about.header_bench", "Design exhaust headers of your own: drag the pipes around on the engine, pick how long and how wide they are, and see what that does at every engine speed. Then bend the pipes and weld them by hand: how well you do that decides how good they are."),
    ("jei.reikocars.about.headers_handmade", "Exhaust headers of somebody's own design, from a Header Bench. Long pipes pull at low revs and short ones at high revs, and pipes of the same length sound smoother. They go on under the hood, on any custom car's engine with the same cylinders."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from headers import SOUNDS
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
    "header_bench": ({"I": {"tag": "c:ingots/iron"}, "B": {"tag": "c:storage_blocks/iron"}, "P": {"tag": "minecraft:planks"}, "F": {"item": "minecraft:blast_furnace"}, "L": {"item": "minecraft:lever"},
                      "R": {"tag": "c:rods/blaze"}, "C": {"item": "minecraft:crafting_table"}}, ["LRI", "FBI", "PCP"]),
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
