"""Everything about springs, shocks and forks of people's own that isn't code or a shape: words, the Spring Bench's recipe, what it drops and its block states, and the Shock
Spanner: python3 tools/springs/assets.py

The bench's shape is in tools/models/springbench.py, the noises in tools/sounds/springs.py and the parts in tools/custom/springlist.py. (What a spring, a shock or a fork
somebody's made looks like is worked out by the game: springs/SpringShapes.java.)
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


def named(start, words):
    return [(start + key, word) for key, word in words.items()]


def listed(start, words):
    return [(start + str(i), word) for i, word in enumerate(words)]


def told(start, words):
    """The same with something said about each: (word, hint)."""
    return [pair for i, (word, hint) in enumerate(words) for pair in ((start + str(i), word), (start + str(i) + ".hint", hint))]


SPRINGS = "springs.reikocars."
SCREEN = "gui.reikocars.springs."
CLICKS = "gui.reikocars.clicks."

WORDS = [
    ("block.reikocars.spring_bench", "Spring Bench"),
    ("container.reikocars.spring_bench", "Spring Bench"),
    ("item.reikocars.shock_spanner", "Shock Spanner"),
    ("item.reikocars.shock_spanner.use1", "Right-click a custom car or motorcycle with shocks that have knobs"),
    ("item.reikocars.shock_spanner.use2", "Click them round, and watch how it sits"),
    ("item.reikocars.part.snapped", "Snapped. Make new ones"),
    ("item.reikocars.part.sagged", "Sagged by %s mm. A Spring Bench can harden them again"),
    ("part_slot.reikocars.bike_rear_shocks", "Rear Shocks"),
    ("part_stat.reikocars.spring_wire", "%s wire, %s"),
    ("part_stat.reikocars.spring_shape", "%s long, %s across"),
    ("part_stat.reikocars.shock_ways", "Damping: %s%% going in, %s%% coming out"),
    ("part_stat.reikocars.shock_make", "%s, %s gas"),
    ("part_stat.reikocars.fork_make", "%s tubes, %s"),
    ("part_stat.reikocars.fork_longer", "%s longer than usual"),
    ("part_stat.reikocars.fork_shorter", "%s shorter than usual"),
    ("part_stat.reikocars.spanner", "Set with a Shock Spanner"),
    # ---- what they are ----
    *named(SPRINGS + "what.", {"springs": "Springs", "shocks": "Shocks", "fork": "Fork", "coilover": "Bike Shocks"}),
    *named(SPRINGS + "named.", {"springs": "%s Springs", "shocks": "%s Shocks", "fork": "%s Fork", "coilover": "%s Bike Shocks"}),
    *named(SPRINGS + "own.", {"springs": "%s Springs", "shocks": "%s Shocks", "fork": "%s Fork", "coilover": "%s Bike Shocks"}),
    *named(SPRINGS + "preset.", {
        "everyday": "Everyday", "corner_carver": "Corner Carver", "magic_carpet": "Magic Carpet", "elephant": "Elephant", "tiptoe": "Tiptoe", "hummingbird": "Hummingbird",
        "plain_oil": "Plain Oil", "hot_lap": "Hot Lap", "nosebleed": "Nosebleed", "dune_tune": "Dune Tune", "sunday_best": "Sunday Best",
        "plain_legs": "Plain Legs", "gold_rush": "Gold Rush", "long_shot": "Long Shot", "accordion": "Accordion", "hang_time": "Hang Time",
        "plain_pair": "Plain Pair", "banana": "Banana", "limbo": "Limbo", "big_air": "Big Air"}),
    # ---- what there is to choose ----
    *hinted(SPRINGS + "pick.", [
        ("wire", "Wire", "How thick the wire is. It does the most: a tenth thicker is half as stiff again, and takes more weight."),
        ("width", "Coil Width", "How wide the coil is. Wider is a lot softer, and doesn't bow so easily, but its wire has more to put up with."),
        ("turns", "Turns", "How many turns do any work. More is softer and easier on the wire, but there's less room before they all touch."),
        ("length", "Length", "How long it is before there's a car on it. That's how high the car sits. Too long and thin, and it bows."),
        ("steel", "Steel", "What it's wound from: how much it takes before it sags or snaps."),
        ("wound", "Winding", "How far apart its turns are."),
        ("form", "Shape", "What it looks like from the side."),
        ("make", "Build", "What's inside, and how long that goes on working when it's hot."),
        ("body", "Bore", "How wide the tube is inside. Wider pushes back harder, and stays cool for longer."),
        ("oil", "Oil", "How thick the oil is. Thin oil and more shims stay the same when they're hot."),
        ("squash", "Going In", "Shims for going in. They hold the car up in a corner, or when it lands. Too many, and every bump comes through."),
        ("rebound", "Coming Out", "Shims for coming out. They stop the springs from bouncing. Too many, and it doesn't get back out in time for the next bump."),
        ("gas", "Gas", "What keeps the oil from foaming. Too little and it fades, too much and it's hard on seals and on you."),
        ("stroke", "Travel", "How far it goes in. More gets over bigger things."),
        ("rate", "Spring", "How stiff its spring is. A heavy motorcycle wants a stiffer one: it should sit about a third of the way down with you on it."),
        ("long", "Length", "Longer pushes the front wheel out ahead and up: steady on a straight, and in no hurry to turn."),
        ("high", "Length", "Longer lifts the back, which has it turn in quicker. Shorter gets your feet on the ground."),
        ("tube", "Tubes", "How thick its tubes are. Thick ones don't bend on the brakes, but they weigh more."),
        ("flip", "Way Up", "Which end is the thick one. Upside down is stiffer where it's held."),
        ("level", "Oil Height", "How far down from the top the oil is. Less room for air is firmer near the end. Too little oil foams, and too much is like hitting a wall."),
        ("knobs", "Knobs", "What can be clicked round with a Shock Spanner once it's on."),
        ("cover", "Cover", "What keeps the mud off."),
        ("finish", "Metal", "What its metal's been given.")]),
    (SPRINGS + "pick.color", "Color"),
    (SPRINGS + "pick.color.hint", "What color it is. Click to choose from all of them."),
    *named(SPRINGS + "pick.color.", {"shocks": "Body", "fork": "Legs", "coilover": "Spring"}),
    *hinted(SPRINGS + "pick.", [("cover_color", "Cover Color", "What color its cover is, and its bottle. Click to choose from all of them.")]),
    *named(SPRINGS + "unit.", {"mm": "%s mm", "turns": "%s", "oil": "%s weight", "shims": "%s shims", "shim": "%s shim", "bar": "%s bar", "rate": "%s N/mm", "cm": "%s cm"}),
    (SPRINGS + "gas.0", "None"),
    (SPRINGS + "usual", "Usual"),
    *hinted(SPRINGS + "steel.", [
        ("carbon", "Carbon", "Ordinary spring steel. Cheap, and it'll do for most things."),
        ("vanadium", "Vanadium", "Chrome vanadium. It takes a sixth more, and shrugs off knocks."),
        ("silicon", "Silicon", "Chrome silicon, as race cars have. It takes a third more than carbon steel."),
        ("stainless", "Stainless", "It shines and doesn't mind the rain, but it can't take quite as much."),
        ("titanium", "Titanium", "Half the weight and half as stiff, so it wants thicker wire. It costs a lot more.")]),
    *told(SPRINGS + "wound.", [
        ("Even", "The same all the way up: twice the weight, twice as far down."),
        ("Progressive", "Closer and closer together. Soft over small bumps, and stiffer the harder you push."),
        ("Dual Rate", "Close for a third of the way, and then not: soft to ride on, and stiff once the close ones touch.")]),
    *told(SPRINGS + "form.", [
        ("Straight", "The same width all the way up."),
        ("Barrel", "Wide in the middle. Its turns go down inside each other, so there's more room."),
        ("Hourglass", "Narrow in the middle, with room for the turns to go down inside each other."),
        ("Cone", "Narrow at the top. It goes down almost flat.")]),
    *told(SPRINGS + "make.", [
        ("Twin-Tube", "One tube inside another. Cheap and soft, and it fades when it's worked hard."),
        ("Monotube", "One tube, with gas behind a piston of its own. It stays cool for longer, and holds the road better."),
        ("Reservoir", "A monotube with a bottle on the side for the gas and more oil. It keeps going longest."),
        ("Bypass", "Pipes down the outside let the oil round: easy in the middle, and hard before the end. For landing.")]),
    *listed(SPRINGS + "flip.", ["Usual", "Upside Down"]),
    *listed(SPRINGS + "knobs.", ["None", "One", "All"]),
    *listed(SPRINGS + "cover.", ["None", "Rubber Boots", "Tin Covers", "Stone Guards"]),
    *listed(SPRINGS + "finish.", ["Brushed", "Chrome", "Black", "Gold"]),
    # ---- knobs ----
    (SPRINGS + "knob.preload", "Preload"),
    (SPRINGS + "knob.preload.about", "The ring that winds the spring up. More has it sit higher, less has it sit lower. It doesn't make it any stiffer."),
    (SPRINGS + "knob.squash", "Going in"),
    (SPRINGS + "knob.squash.about", "How hard it is to push in. Harder dives less on the brakes. Too hard, and every bump comes through."),
    (SPRINGS + "knob.rebound", "Coming out"),
    (SPRINGS + "knob.rebound.about", "How slowly it comes back out. Slower stops the bouncing. Too slow, and it stays down."),
    (SPRINGS + "knob.both", "Damping"),
    (SPRINGS + "knob.both.about", "One knob for both ways. Harder stops the bouncing. Too hard, and it skips over bumps."),
    (SPRINGS + "knob.middle", "In the middle"),
    (SPRINGS + "knob.wound.more", "%s up"),
    (SPRINGS + "knob.wound.less", "%s down"),
    (SPRINGS + "knob.turned.more", "%s harder"),
    (SPRINGS + "knob.turned.less", "%s softer"),
    (SPRINGS + "knob.says", "%s: %s"),
    # ---- what becomes of them ----
    (SPRINGS + "snapped", "A spring snapped!"),
    (SPRINGS + "sagged", "Your springs have sagged"),
    (SPRINGS + "no_knobs", "There's nothing on it to click round"),
    # ---- what's to be said about a drawing ----
    *named(SPRINGS + "says.", {
        "no_room": "Its turns don't fit in its length",
        "rate": "%s N/mm: %s an ordinary one",
        "bows": "Too long and thin: it bows",
        "carries": "A pair holds up %s kg",
        "stiff": "Spring: %s an ordinary one",
        "damps": "%s as hard in, %s out",
        "lasts": "Stays cool for %s hard minutes",
        "gas.low": "Too little gas: the oil foams",
        "gas.high": "Too much gas: hard on its seals",
        "level.low": "Too little oil: it foams",
        "level.high": "Too much oil: it hits a wall",
        "packs": "It goes in, and doesn't come out",
        "kicks": "It comes out with a kick",
        "no_mounts": "%s has no room for them",
        "no_mounts.bike": "%s has its shocks built in",
        "sits": "%s sits as usual",
        "sits.higher": "%s sits %s cm higher",
        "sits.lower": "%s sits %s cm lower",
        "snaps": "Under that, they'll snap",
        "sags": "Under that, they'll sag in time",
        "bottoms": "They'll bang on every bump",
        "left": "%s mm left for bumps",
        "sag": "%s sits %s%% down",
        "front": "Front: %s",
        "back": "Back: %s"}),
    *named(SPRINGS + "verdict.", {
        "good": "Just right", "low": "Sits too low", "high": "Sits too high", "packs": "Comes back too slowly", "kicks": "Kicks back", "harsh": "Too hard", "bounces": "Goes on bouncing"}),
    *named(SPRINGS + "advice.", {
        "good": "That's it. Go and find a road with corners.",
        "low": "Wind up the preload till it sits in the green. If it won't, it wants a stiffer spring.",
        "high": "Wind the preload down till it sits in the green. If it won't, it wants a softer spring.",
        "packs": "It comes out too slowly. Turn Coming out softer, or Going in harder.",
        "kicks": "It comes out too fast. Turn Coming out harder, or Going in softer.",
        "harsh": "Too hard for its springs. Turn it softer.",
        "bounces": "Too soft for its springs. Turn it harder."}),
    # ---- the screen ----
    *named(SCREEN + "tab.", {"springs": "Springs", "shocks": "Shocks", "fork": "Fork", "coilover": "Bike Shocks"}),
    (SCREEN + "make", "Make It"),
    (SCREEN + "signed", "Signed"),
    (SCREEN + "unsigned", "Not Signed"),
    (SCREEN + "sign.hint", "Whether it says who made it"),
    (SCREEN + "harden", "Harden Again"),
    (SCREEN + "harden.hint", "Hold springs of your own that have sagged. They're heated through and dropped in oil again, and come out as long as they were"),
    (SCREEN + "copy", "Copy"),
    (SCREEN + "copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    (SCREEN + "copied", "Copied. Send it to a friend, or keep it"),
    (SCREEN + "paste", "Paste"),
    (SCREEN + "pasted", "There it is"),
    (SCREEN + "no_code", "What you copied isn't a code for one of these"),
    (SCREEN + "again", "Make Another"),
    (SCREEN + "back", "Back to Drawing"),
    (SCREEN + "leave", "Leave It"),
    (SCREEN + "undo", "Undo"),
    (SCREEN + "undo.hint", "Takes back the last change (Ctrl+Z)"),
    (SCREEN + "preset.hint", "Ready-made ones to start from"),
    (SCREEN + "own", "Your Own"),
    (SCREEN + "name", "Name"),
    (SCREEN + "name.hint", "What to call it. Leave it empty and it's called after what it's made of"),
    (SCREEN + "carried", "You have %s of %s"),
    (SCREEN + "nothing_near", "Park a custom car here to try it on"),
    (SCREEN + "nothing_near.bike", "Park a motorcycle here to try it on"),
    *named(SCREEN + "graph.", {"force": "Force", "down": "How far down", "in": "Going in", "out": "Coming out", "speed": "Speed"}),
    (SCREEN + "graph.springs.hint", "How hard it pushes back, the further down it goes. The mark is where the nearest car sits on it, and red is where its turns touch."),
    (SCREEN + "graph.oil.hint", "How hard it pushes back, the faster it's moved: coming out above the line, and going in below it."),
    *named(SCREEN + "stage.", {"wind": "Wind It", "quench": "Harden It", "temper": "Temper It", "fill": "Fill It", "bleed": "Bleed It", "gas": "Gas It Up"}),
    *named(SCREEN + "gauge.", {"heat": "Heat", "glow": "Glow", "soaked": "Cooled", "speed": "Speed", "air": "Air"}),
    *named(SCREEN + "side.", {"left": "Left", "right": "Right"}),
    *named(SCREEN + "say.", {
        "heating": "Let the wire warm up. When it glows, hold to wind it on",
        "wind": "Hold to wind, and guide the wire along with the mark",
        "winding_good": "Just like that",
        "ahead_more": "Too far ahead: its turns are getting gaps",
        "behind_more": "Too far behind: its turns are piling up",
        "cold_bad": "The wire's gone cold. Let go, and let it warm up",
        "too_hot": "Too hot yet. Wait till its glow is in the green",
        "dunk_good": "Now! Click to drop it in the oil",
        "too_cool_bad": "It's getting too cool. Click, quick",
        "steaming": "Leave it in till it stops bubbling",
        "soaked_good": "That's cooled right through",
        "warming": "It's warming up again. Watch it turn from straw to brown to blue",
        "pull_good": "Now! Click to take it out",
        "too_blue_bad": "Too far: it's going soft. Click, quick",
        "fill": "Hold to pour, and let go at the line",
        "fill_other": "Now the other one: hold to pour, and let go at the line",
        "filling": "Keep pouring",
        "full_good": "Let go now",
        "spill_bad": "Too much: it's running out of the top",
        "bleed": "Hold the rod, and take it slowly all the way up and down",
        "bleed_up": "Slowly, all the way up",
        "bleed_down": "Slowly, all the way down",
        "froth_bad": "Too fast: the oil's frothing up",
        "gas": "Hold to let gas in, and let go in the green",
        "gas_other": "Now the other one: hold, and let go in the green",
        "charging": "Keep it coming",
        "gas_good": "Let go now",
        "gas_bad": "Too much: it's hard on the seals"}),
    *named(SCREEN + "verdict.", {
        "good": "Not a thing wrong with that. No factory does it better.",
        "ahead": "Its turns got too far apart: the wire ran ahead of the mark.",
        "behind": "Its turns piled up: the wire fell behind the mark.",
        "cold": "It was wound cold in places, and it fought back.",
        "early": "It went in the oil too hot, and that's how steel cracks.",
        "late": "It went in the oil too cool to get properly hard.",
        "soft": "It came out of the oil before it had cooled through.",
        "hard": "It came out of the heat too soon, and it's still brittle.",
        "blue": "It stayed in the heat too long, and went soft again.",
        "over": "There's too much oil in it.",
        "under": "There isn't enough oil in it.",
        "froth": "There's air in its oil: the rod went up and down too fast.",
        "much": "There's too much gas in it.",
        "little": "There isn't enough gas in it.",
        "unfinished": "It was never finished."}),
    *named(SCREEN + "then.", {
        "springs": "They go on a custom car's front or back, on arms that take springs of their own.",
        "shocks": "They go beside springs of any sort, on a custom car's front or back.",
        "fork": "It goes on the front of a custom motorcycle.",
        "coilover": "They go on a custom motorcycle, on a swingarm that takes shocks of its own.",
        "hardened": "They're as long as the day they were wound.",
        "still": "They're still sagged. Give it another go."}),
    # ---- the spanner ----
    (CLICKS + "title", "Setting up %s"),
    (CLICKS + "front", "Front"),
    (CLICKS + "back", "Back"),
    (CLICKS + "nothing", "Nothing here to click round"),
    (CLICKS + "sag", "Sits %s%% down with you on it"),
    (CLICKS + "damped", "Soft or hard for its springs"),
    # ---- JEI ----
    ("jei.reikocars.about.spring_bench", "Design springs, shocks and motorcycle forks of your own. Pick a spring's wire, width, turns and length, and see what your car would weigh on it; or a shock's oil, shims and gas. "
     "Then make a pair by hand: wind hot wire, drop it in oil and warm it again, or fill, bleed and charge. How well you do that is how good they turn out. Designs can be copied as codes for your friends."),
    ("jei.reikocars.about.shock_spanner", "Right-click a custom car or motorcycle with adjustable shocks or an adjustable fork. Preload sets how high it sits; the other two set how hard it is to push in and to pull out. "
     "On a motorcycle, get both ends to sit in the green with you on it, and it holds the road best."),
    ("jei.reikocars.about.springs_handmade", "Springs of somebody's own design, from a Spring Bench. Stiff ones corner flatter, long ones sit higher. Too much weight on them and they sag, or snap: a Spring Bench hardens sagged ones again."),
    ("jei.reikocars.about.shocks_handmade", "Shocks of somebody's own design, from a Spring Bench. They want to suit the springs they're beside: too soft and the car goes on bouncing, too hard and it skips over bumps."),
    ("jei.reikocars.about.fork_handmade", "A motorcycle's fork of somebody's own design, from a Spring Bench: as long, as stiff and as thick as they wanted it, with knobs to click round if they gave it any."),
    ("jei.reikocars.about.bikeshocks_handmade", "Shocks for the back of a motorcycle, of somebody's own design, from a Spring Bench. They go on a Dual-Shock or a Linkage Swingarm."),
    # ---- finished ones ----
    *named("plan.reikocars.idea.", {"spring_break": "Spring Break", "shock_value": "Shock Value", "bounce_house": "Bounce House", "fork_lift": "Fork Lift",
                                    "fork_in_the_road": "Fork in the Road", "spring_chicken": "Spring Chicken"}),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from springs import SOUNDS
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
    "spring_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "C": {"tag": "c:ingots/copper"}, "G": {"tag": "c:gears/iron"}, "B": {"item": "minecraft:bucket"},
                      "F": {"item": "minecraft:blast_furnace"}, "W": {"item": "minecraft:crafting_table"}}, ["CBG", "IFI", "PWP"]),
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


TONES = {"k": (30, 33, 38), "d": (78, 84, 93), "a": (128, 135, 144), "h": (186, 192, 200), "w": (228, 232, 236), "r": (156, 40, 34), "R": (208, 70, 54), "m": (104, 26, 24)}
# A hook that goes round a shock's ring, on a handle that's been dipped in red.
SPANNER = """
...kkkkk........
..khwhhak.......
.khakkkadk......
.kak...kdk......
.khk....k.......
.kak............
..kak...........
..kwhkk.........
...khahk........
....kahhk.......
.....kaRRk......
......kRRRk.....
.......krRRk....
........krRRk...
.........krrmk..
..........kkk...
"""


def picture(rows):
    out = np.zeros((16, 16, 4), np.uint8)
    lines = rows.strip("\n").split("\n")
    assert len(lines) == 16 and all(len(line) == 16 for line in lines), lines
    for y, line in enumerate(lines):
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return Image.fromarray(out)


def spanner():
    name = "shock_spanner"
    picture(SPANNER).save(f"{ASSETS}/textures/item/{name}.png")
    write(f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"reikocars:item/{name}"}})
    key = {"I": {"tag": "c:ingots/iron"}, "R": {"tag": "c:dyes/red"}, "S": {"tag": "c:rods/wooden"}}
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "key": key, "pattern": ["II ", "I  ", " RS"], "result": {"count": 1, "id": f"reikocars:{name}"}})


if __name__ == "__main__":
    words()
    blocks()
    spanner()
