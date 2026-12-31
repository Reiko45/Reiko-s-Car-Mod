"""Everything about steering wheels and gear levers of people's own that isn't code or a shape: words, the Carving Bench's recipe, what it drops and its block states:
python3 tools/grips/assets.py

The bench's shape is in tools/models/carvingbench.py, the noises in tools/sounds/grips.py and the parts in tools/custom/partslist.py. (What a wheel or a knob
itself looks like is made by the game: grips/GripShapes.java and grips/GripPaint.java.)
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


def named(start, words):
    return [(start + key, word) for key, word in words.items()]


def listed(start, words):
    return [(start + str(i), word) for i, word in enumerate(words)]


GRIPS = "grips.reikocars."
SCREEN = "gui.reikocars.grips."

WORDS = [
    ("block.reikocars.carving_bench", "Carving Bench"),
    ("container.reikocars.carving_bench", "Carving Bench"),
    ("part_stat.reikocars.grip_wheel", "%s cm across, %s"),
    ("part_stat.reikocars.grip_knob", "Knob weighs %s g, %s"),
    ("part_stat.reikocars.grip_wrapped", "Wrapped in %s: %s"),
    ("part_stat.reikocars.grip_sewn", "%s stitch in %s thread"),
    ("part_stat.reikocars.grip_carries", "%s%% grinding in a worn gearbox"),
    ("part_stat.reikocars.grip_paddles", "Paddles: shifts a little quicker"),
    # ---- what they're called ----
    (GRIPS + "named.wheel", "%s Steering Wheel"),
    (GRIPS + "named.knob", "%s Shifter"),
    (GRIPS + "own.wheel", "%s Steering Wheel"),
    (GRIPS + "own.knob", "%s Shifter"),
    *named(GRIPS + "preset.", {
        "everyday": "Everyday", "gentleman": "Gentleman", "track_day": "Track Day", "cockpit": "Cockpit", "sunday_cruise": "Sunday Cruise", "gravel": "Gravel", "sweetheart": "Sweetheart",
        "emperor": "Emperor", "helm": "Helm", "long_haul": "Long Haul", "black_ball": "Black Ball", "eight_ball": "Eight Ball", "short_throw": "Short Throw", "old_timer": "Old Timer",
        "t_handle": "T-Handle", "dugout": "Dugout", "wizard": "Wizard", "barber": "Barber", "boneyard": "Boneyard", "heavyweight": "Heavyweight"}),
    # ---- what they're made of ----
    *named(GRIPS + "stuff.", {
        "oak": "Oak", "maple": "Maple", "walnut": "Walnut", "mahogany": "Mahogany", "cherry": "Cherry", "acacia": "Acacia", "crimson": "Crimson Wood", "warped": "Warped Wood", "aluminum": "Aluminum",
        "black_steel": "Black Steel", "brass": "Brass", "copper": "Copper", "carbon": "Carbon Fiber", "resin": "Resin", "bone": "Bone", "marble": "Marble", "onyx": "Onyx", "jade": "Jade",
        "amethyst": "Amethyst"}),
    *named(GRIPS + "stuff.", {
        "wood.hint": "Cuts easily and warms up in your hand. Chips if you rush it.",
        "metal.hint": "Slow to carve, heavy and shiny. A little slippery with bare hands.",
        "carbon.hint": "Very light, and it shows its weave. Comes off fast, as dust.",
        "resin.hint": "Poured and dyed in any color you like. The easiest to carve.",
        "bone.hint": "Pale and dry, and good to hold.",
        "stone.hint": "The slowest to carve, and it cracks if you rush. Heavy, and slippery."}),
    *hinted(GRIPS + "covering.", [
        ("leather", "Leather", "Soft, grips well, and looks right in anything."),
        ("perforated", "Perforated Leather", "Little holes all over it, for hands that get warm. Grips better than plain leather."),
        ("suede", "Suede", "Grips the best of all."),
        ("woven", "Woven Leather", "Strips over and under each other. Grips very well."),
        ("snakeskin", "Snakeskin", "Scales. For showing off."),
        ("cord", "Cord", "Wound round and round. There's nothing to sew."),
        ("rubber", "Rubber", "Ribbed, and good with muddy hands. There's nothing to sew."),
        ("fur", "Fur", "Warm, soft and slippery. Nobody will mistake your car for theirs."),
    ]),
    (GRIPS + "centimeters", "%s cm"),
    (GRIPS + "millimeters", "%s mm"),
    # ---- what there is to pick ----
    *listed(GRIPS + "open_top.", ["None", "A Little", "Some", "Wide", "Widest"]),
    *listed(GRIPS + "open_bottom.", ["None", "A Little", "Some", "Wide"]),
    *listed(GRIPS + "grip.", ["Smooth", "Thumb Rests", "Finger Grooves", "Faceted", "Twisted", "Beaded"]),
    *listed(GRIPS + "stitch.", ["None", "Cross", "Straight", "Herringbone", "Laced", "Whip"]),
    *listed(GRIPS + "mark.", ["None", "Stripe", "Three Stripes"]),
    *listed(GRIPS + "spokes.", ["Solid", "Drilled", "Slotted", "Banjo Wires", "Twin", "Tapered"]),
    *listed(GRIPS + "spokes_wide.", ["Slim", "Medium", "Wide", "Widest"]),
    *listed(GRIPS + "dish.", ["Flat", "3 cm", "4 cm", "6 cm", "8 cm", "10 cm", "11 cm"]),
    *listed(GRIPS + "hub.", ["Horn Button", "Soft Pad", "Plain Cap", "Quick Release"]),
    *listed(GRIPS + "face.", ["Plain", "Emblem", "Letters", "Rings"]),
    *listed(GRIPS + "paddles.", ["No", "Yes"]),
    *listed(GRIPS + "spinner.", ["No", "Yes"]),
    *listed(GRIPS + "buttons.", ["None", "Two", "Four"]),
    *listed(GRIPS + "tall.", ["3.5 cm", "4.5 cm", "5.5 cm", "6.5 cm", "7.5 cm", "8 cm", "9 cm", "10 cm"]),
    *listed(GRIPS + "across.", ["Upright", "Sideways"]),
    *listed(GRIPS + "section.", ["Round", "Square", "Six Sides", "Eight Sides", "Fluted", "Three Sides"]),
    *listed(GRIPS + "twist.", ["None", "Slight", "Some", "Strong", "Strongest"]),
    *listed(GRIPS + "knob_face.", ["Plain", "4 Gears", "5 Gears", "6 Gears", "Emblem", "Letters"]),
    *listed(GRIPS + "lever.", ["14 cm", "17 cm", "20 cm", "22 cm", "25 cm", "28 cm", "30 cm", "33 cm"]),
    *listed(GRIPS + "lean.", ["Straight", "Bent", "Bent More"]),
    *listed(GRIPS + "boot.", ["Leather Boot", "Metal Gate", "Rubber Folds", "Open"]),
    *listed(GRIPS + "base.", ["Box", "Plate", "Tower"]),
    # ---- the bench's screen ----
    *named(SCREEN, {
        "wheel": "Wheel", "knob": "Shifter", "page.shape": "Shape", "page.wrap": "Wrap", "page.middle": "Middle", "page.lever": "Lever",
        "make": "Make It", "signed": "Signed", "unsigned": "Not Signed", "sign.hint": "Whether it says who made it",
        "copy": "Copy", "copy.hint": "Copies this design as a code, to keep or to send to a friend", "copied": "Copied. Send it to a friend, or keep it",
        "paste": "Paste", "pasted": "There it is", "no_code": "What you copied isn't a code for one of these",
        "again": "Make Another", "back": "Back to Drawing", "leave": "Leave It", "skip": "Good Enough", "skip.hint": "Go on to the next step with this one as it is",
        "undo": "Undo", "undo.hint": "Takes back the last change (Ctrl+Z)",
        "look": "Look", "look.hint": "Look from another side. You can also drag to turn it, and scroll to get closer",
        "own": "Your Own", "preset.hint": "Ready-made ones to start from",
        "name": "Name", "name.hint": "What to call it. Leave it empty and it's called after what it's made of",
        "unsound": "A spoke has to hold every piece of rim",
        "percent": "%s%%", "carried": "You have %s, it takes %s",
        "figures.wheel": "Steering: %s, in trucks: %s", "figures.knob": "Knob: %s g, %s%% less grinding",
        "dot.wheel": "Drag to pull the rim in or out here. Both sides move together",
        "dot.knob": "Drag to make the knob thicker or thinner here",
        "spoke.on": "Click to put a spoke here", "spoke.off": "Click to take this spoke off",
        "zone.bare": "Bare %s", "zone.covered": "%s: %s", "zone.hint": "Click to change: bare, first wrap, other wrap",
        "view.wheel": "Drag the dots. Click for spokes", "view.knob": "Drag the dots to shape it", "view.wrap": "Click a part to wrap it"}),
    *hinted(SCREEN + "row.", [
        ("size", "Size", "How wide it is. Small wheels turn quicker, big ones suit trucks and buses"),
        ("thick", "Rim", "How thick the rim is. Most hands like about 28 mm"),
        ("grip", "Grip", "How the rim is shaped for your hands"),
        ("open_top", "Open Top", "Leaves out some of the rim at the top, like a yoke"),
        ("open_bottom", "Open Below", "Leaves out some of the rim at the bottom"),
        ("dish", "Dish", "How far the middle sits behind the rim"),
        ("spokes", "Spokes", "How the spokes are made. Click on the wheel to put them in or take them out"),
        ("spokes_wide", "Width", "How wide the spokes are"),
        ("spokes_stuff", "Made Of", "What the spokes are made of"),
        ("color", "Color", "Click to pick a color"),
        ("stuff", "Made Of", "What it's carved from. It shows wherever nothing's wrapped around it"),
        ("cover_a", "First Wrap", "Click on the picture to say where it goes"),
        ("cover_b", "Other Wrap", "For having two. Click on the picture to say where it goes"),
        ("stitch", "Stitch", "How the seam is sewn up"),
        ("thread", "Thread", "The color of the thread"),
        ("mark", "Top Mark", "Shows when your wheels are straight"),
        ("hub", "Middle", "What's in the middle. You can honk on any of them"),
        ("hub_color", "Color", "The color of the middle"),
        ("face", "Face", "What's on it"),
        ("emblem", "Emblem", "Which picture"),
        ("letters", "Letters", "Up to three letters or numbers"),
        ("ink", "Ink", "The color of what's on it"),
        ("paddles", "Paddles", "Behind the wheel. Shifts a little quicker"),
        ("spinner", "Spinner", "A ball on the rim, to turn it with one hand"),
        ("buttons", "Buttons", "They work: look at one from the driver's seat and right-click"),
        ("job", "Button", "What this button does in the car"),
        ("tall", "Height", "How tall the knob is"),
        ("across", "Lies", "Upright, or sideways like the top of a T"),
        ("section", "Sides", "What it looks like from above"),
        ("twist", "Twist", "How far it's twisted from bottom to top"),
        ("ground", "Cap", "The color behind it"),
        ("lever", "Length", "How long the lever is. The three shortest shift a little quicker"),
        ("lean", "Bend", "How far it's bent toward the driver"),
        ("lever_stuff", "Made Of", "What the lever is made of"),
        ("collar", "Collar", "The ring that holds the knob on"),
        ("boot", "Boot", "What's around the bottom of the lever"),
        ("base", "Stands On", "What it all stands on"),
        ("base_stuff", "Made Of", "What it stands on is made of"),
    ]),
    *named(SCREEN + "row.job.", {"0": "Top Left", "1": "Top Right", "2": "Low Left", "3": "Low Right", "0.alone": "Left Button", "1.alone": "Right Button"}),
    # ---- making it ----
    *named(SCREEN + "stage.", {"carve": "Carve it", "oil": "Oil it", "wrap": "Wrap it", "sew": "Sew it up"}),
    *named(SCREEN + "say.", {
        "carve": "Hold and sweep along the green line. Move down for a deeper cut, a little at a time",
        "carving": "Take the pale part off, down to the green line",
        "carve_last_good": "Nearly there. Lightly now",
        "chip_bad": "Too much at once: it's chipping",
        "gouge_bad": "You're below the line. That won't grow back",
        "oil": "Hold and rub oil in everywhere that's bare, until the bars reach the green line",
        "oiling": "Keep rubbing. Go where there's least",
        "oil_last": "Almost done. Find the dry spots",
        "oil_bad": "That's plenty here: it's starting to run",
        "oil_tape_more": "There's tape there. It gets wrapped later",
        "wrap": "Move around the ring, the way the arrows go. The faster you go, the harder it pulls",
        "wrap_good": "That's it. Keep that pull",
        "wrap_hard_bad": "Too hard: it creases. Slow down",
        "wrap_slack_more": "Too loose. Go around a bit faster",
        "sew": "Put the needle in the ringed hole, and hold to pull the thread tight",
        "sewing_good": "Neat. On to the next hole",
        "sew_now_good": "Let go now",
        "sew_tight_bad": "Too tight: it's about to snap",
        "sew_pull_more": "Keep pulling",
        "sew_beside_more": "That one missed its hole. Aim for the ring",
        "sew_loose_more": "That one's loose. Hold a little longer",
        "sew_over_more": "That one's too tight. Let go a little sooner"}),
    *named(SCREEN + "verdict.", {
        "good": "Right on the line, and not a stitch out of place.",
        "proud": "It wasn't carved all the way down to the line.",
        "gouged": "It was carved too deep in places.",
        "chipped": "The chisel took too big a bite, and it chipped.",
        "dull": "It's still dry in places: it wanted more oil.",
        "streaky": "There's too much oil on it in places.",
        "slack": "The wrap was pulled too loosely.",
        "creased": "The wrap was pulled too hard, and it creased.",
        "crooked": "The stitches missed their holes.",
        "loose": "Some stitches are too loose.",
        "tight": "Some stitches are too tight.",
        "unfinished": "It was never finished."}),
    (SCREEN + "then.wheel", "It goes on where any steering wheel goes, in a custom car."),
    (SCREEN + "then.knob", "It goes in where any shifter goes, in a custom car."),
    # ---- JEI ----
    ("jei.reikocars.about.carving_bench", "Design a steering wheel or a shifter of your own: drag its shape, pick from 19 materials and 8 kinds of wrap, and put on spokes, buttons, letters and paddles. Then carve it, oil it, wrap it and "
     "stitch it by hand: how well you do that is how good it turns out. Designs can be copied as codes for your friends."),
    ("jei.reikocars.about.wheel_handmade", "A steering wheel of somebody's own design, from a Carving Bench. Small ones make a car turn quicker, big ones suit trucks and buses, and everything that grips well helps. Its middle honks, and its "
     "buttons work: look at them from the driver's seat and right-click."),
    ("jei.reikocars.about.shifter_handmade", "A shifter of somebody's own design, from a Carving Bench. Short levers shift quicker, and a heavy knob helps a worn gearbox go into gear without grinding."),
    # ---- finished cars ----
    ("plan.reikocars.idea.old_flame", "Old Flame"),
    ("plan.reikocars.idea.white_knuckles", "White Knuckles"),
    ("plan.reikocars.idea.hands_full", "Hands Full"),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from grips import SOUNDS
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
    "carving_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "L": {"tag": "c:leathers"}, "S": {"tag": "c:strings"}, "G": {"tag": "c:gears/iron"},
                       "W": {"tag": "minecraft:logs"}, "C": {"item": "minecraft:crafting_table"}}, ["LSG", "IWI", "PCP"]),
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
