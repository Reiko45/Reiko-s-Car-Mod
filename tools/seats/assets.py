"""Everything about seats of people's own that isn't code or a shape: words, the Seat Bench's recipe, what it drops and its block states:
python3 tools/seats/assets.py

The bench's shape is in tools/models/seatbench.py, the noises in tools/sounds/seats.py and the part in tools/custom/partslist.py. (What a seat itself looks like is
made by the game: seats/SeatShapes.java and seats/SeatPaint.java.)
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


SEATS = "seats.reikocars."
SCREEN = "gui.reikocars.seats."

WORDS = [
    ("block.reikocars.seat_bench", "Seat Bench"),
    ("container.reikocars.seat_bench", "Seat Bench"),
    ("part_stat.reikocars.seat_made_of", "%s frame, %s foam"),
    ("part_stat.reikocars.seat_holds", "Holds you %s%% in corners"),
    ("part_stat.reikocars.seat_soft", "%s%% comfortable"),
    # ---- what they're called ----
    (SEATS + "named", "%s Seats"),
    (SEATS + "own.bucket", "%s Seats"),
    (SEATS + "own.bench", "%s Bench Seats"),
    *named(SEATS + "preset.", {
        "everyday": "Everyday", "grand_tourer": "Grand Tourer", "lap_record": "Lap Record", "canyon": "Canyon", "boulevard": "Boulevard", "malt_shop": "Malt Shop", "bare_bones": "Bare Bones",
        "beach_hut": "Beach Hut", "captain": "Captain", "million_miles": "Million Miles", "cotton_candy": "Cotton Candy", "throne": "Throne", "tail_gunner": "Tail Gunner"}),
    # ---- what they're made of ----
    *hinted(SEATS + "tube.", [
        ("steel", "Steel", "Cheap and strong, in any color you like"),
        ("chrome", "Chrome", "Steel that shines. A little heavier"),
        ("aluminum", "Aluminum", "Half the weight of steel"),
        ("copper", "Copper", "Warm to look at, and heavy"),
        ("brass", "Brass", "Gold tubes, for those who want them seen"),
        ("carbon", "Carbon Fiber", "The lightest there is. It's glued, not welded"),
        ("oak", "Oak", "Light, pale wood. It's glued, not welded"),
        ("walnut", "Walnut", "Dark wood with a deep grain. It's glued, not welded"),
        ("bamboo", "Bamboo", "Bent, light and springy. It's glued, not welded"),
    ]),
    *hinted(SEATS + "foam.", [
        ("firm", "Firm", "Holds you best, and carves cleanly. Not very soft"),
        ("medium", "Medium", "A bit of everything"),
        ("soft", "Soft", "Comfortable, but it lets you slide, and the knife wanders in it"),
        ("gel", "Gel", "Soft and still holds you. Heavy, and slow to carve"),
        ("horsehair", "Horsehair", "What they used in old cars. Springy and light brown"),
        ("sprung", "Springs", "Like a sofa. The softest of the old ways, and it lets you slide"),
    ]),
    (SEATS + "degrees", "%s\u00b0"),
    (SEATS + "centimeters", "%s cm"),
    # ---- what there is to pick ----
    *listed(SEATS + "much.side_wide.", ["Slim", "Narrow", "Medium", "Wide", "Widest"]),
    *listed(SEATS + "much.lumbar.", ["None", "A Little", "Some", "Plenty", "Most"]),
    *listed(SEATS + "much.front.", ["Falls Away", "Low", "Level", "Raised", "High"]),
    *listed(SEATS + "much.head_tall.", ["Lowest", "Low", "Medium", "Tall", "Tallest"]),
    *listed(SEATS + "much.head_wide.", ["Slim", "Narrow", "Medium", "Wide", "Widest"]),
    *listed(SEATS + "pick.kind.", ["Buckets", "Bench"]),
    *listed(SEATS + "pick.head.", ["None", "On Posts", "Built In", "Winged", "Open Hoop", "Strapped Roll"]),
    *listed(SEATS + "pick.arms.", ["None", "One", "Both"]),
    *listed(SEATS + "pick.brace.", ["One Bar", "Ladder", "Cross", "V", "Diamond", "Net"]),
    *listed(SEATS + "pick.back.", ["Covered", "Open Frame", "Shell"]),
    *listed(SEATS + "pick.base.", ["Rails", "Brackets", "Pedestal", "Coil Springs", "Legs"]),
    *listed(SEATS + "pick.piping.", ["None", "Single", "Double"]),
    *listed(SEATS + "pick.slots.", ["None", "Two", "One Wide", "Four Round"]),
    *listed(SEATS + "pick.harness.", ["No", "Yes"]),
    *listed(SEATS + "pick.badge.", ["None", "Emblem", "Letters"]),
    *listed(SEATS + "pick.badge_at.", ["Headrest", "Shoulders", "Behind"]),
    # ---- the bench's screen ----
    *named(SCREEN, {
        "page.shape": "Shape", "page.frame": "Frame", "page.cover": "Cover", "page.extras": "Extras",
        "make": "Make Them", "signed": "Signed", "unsigned": "Not Signed", "sign.hint": "Whether it says who made them",
        "copy": "Copy", "copy.hint": "Copies this design as a code, to keep or to send to a friend", "copied": "Copied. Send it to a friend, or keep it",
        "paste": "Paste", "pasted": "There it is", "no_code": "What you copied isn't a code for seats",
        "again": "Make More", "back": "Back to Drawing", "leave": "Leave It", "skip": "Good Enough", "skip.hint": "Go on to the next bit with this one as it is",
        "undo": "Undo", "undo.hint": "Takes back the last change (Ctrl+Z)",
        "look": "Look", "look.hint": "Look from another side. You can also drag to turn it, and scroll to get closer",
        "layer.0": "Whole", "layer.1": "Foam", "layer.2": "Frame", "layers.hint": "Takes the cover off, and then the foam, to see what's inside",
        "own": "Your Own", "preset.hint": "Ready-made ones to start from",
        "name": "Name", "name.hint": "What to call them. Leave it empty and they're called after what they're covered in",
        "roll": "Use My Roll", "roll.hint": "Covers them in the upholstery you're carrying, from a Sewing Machine. When it matches, the roll is used instead of leather or wool",
        "rolled": "Covered like your roll",
        "percent": "%s%%", "joint": "Joint %s of %s", "carried": "You have %s, it takes %s",
        "figures": "Holds: %s%%, comfort: %s%%, %s kg", "figures.car": "Turning %s, off-road %s",
        "dot.wide": "Drag to make the back wider or narrower here", "dot.tall": "Drag to make the back taller", "dot.rake": "Drag to lean it back", "dot.thick": "Drag for thicker foam",
        "dot.side_low": "Drag the sides out at your waist", "dot.side_mid": "Drag the sides out at your ribs", "dot.side_high": "Drag the sides out at your shoulders",
        "dot.side_wide": "Drag to make the sides wider", "dot.lumbar": "Drag to fill out the small of the back", "dot.long": "Drag to make the cushion longer",
        "dot.lap_wide": "Drag to make the cushion wider", "dot.lap_side": "Drag the sides of the cushion up", "dot.front": "Drag the front edge up or down",
        "dot.head_tall": "Drag to make the headrest taller", "dot.head_wide": "Drag to make the headrest wider",
        "view.dots": "Drag the dots to shape it", "view.behind": "Turn it round to shape it"}),
    *hinted(SCREEN + "row.", [
        ("kind", "Kind", "A seat for each person, or one all the way across"),
        ("tall", "Height", "How tall the back is"),
        ("rake", "Lean", "How far it leans back"),
        ("thick", "Padding", "How thick the foam is. Thicker is more comfortable, and heavier"),
        ("side_wide", "Sides", "How wide the sides are. How far they come out holds you in corners: drag the dots on them"),
        ("lumbar", "Lower Back", "How far the small of the back is filled out"),
        ("long", "Cushion", "How long the cushion is"),
        ("front", "Front Edge", "How high the front edge of the cushion is"),
        ("head", "Headrest", "What's behind your head"),
        ("head_tall", "Its Height", "How tall the headrest is"),
        ("head_wide", "Its Width", "How wide the headrest is"),
        ("arms", "Armrests", "Somewhere for your elbows"),
        ("tube", "Made Of", "What the frame is made of"),
        ("tube_color", "Color", "The color the frame is painted. Click to pick one"),
        ("brace", "Braces", "The bars inside the frame. More of them means more joints to weld"),
        ("back", "Behind", "What people see from the back seat: the cover, the bare frame, or a hard shell"),
        ("base", "Stands On", "What holds it to the floor. Coil springs are the most comfortable"),
        ("foam", "Foam", "What the padding is made of"),
        ("fabric", "Fabric", "What it's covered in. Suede holds you best, metal flake lets you slide"),
        ("stitch", "Pattern", "How the middle is sewn"),
        ("main", "Main Color", "The outside. Click to pick a color, or mix one"),
        ("insert", "Middle", "The color of the middle. Click to pick a color, or mix one"),
        ("thread", "Thread", "The color of the stitches"),
        ("piping", "Piping", "A cord sewn along the edges"),
        ("piping_color", "Color", "The color of the piping"),
        ("slots", "Holes", "Holes in the back for a harness to go through"),
        ("harness", "Harness", "Straps over both shoulders. It counts as a harness in a crash"),
        ("harness_color", "Color", "The color of the straps"),
        ("badge", "Badge", "Something sewn on: a picture, or letters"),
        ("badge_at", "Goes On", "Where it's sewn on"),
        ("emblem", "Picture", "Which picture"),
        ("letters", "Letters", "Up to four letters or numbers"),
        ("badge_color", "Color", "The color of what's sewn on"),
    ]),
    # ---- making them ----
    *named(SCREEN + "stage.", {"weld": "Weld the frame", "glue": "Glue the frame", "carve": "Carve the foam", "cover": "Pull on the cover"}),
    *named(SCREEN + "say.", {
        "weld": "Hold, and follow the seam from one end to the other at an even pace",
        "welding_good": "That's it. Keep moving",
        "weld_off_more": "You're beside the seam. Follow the dark line",
        "weld_slow_bad": "Too hot! Move on before it burns through",
        "weld_gaps_more": "There are gaps left. Go over the short bars again",
        "weld_let_good": "That's solid. Let go",
        "weld_next": "On to the next joint",
        "glue": "Hold, and run glue along the seam from one end to the other at an even pace",
        "glueing_good": "That's it. Keep moving",
        "glue_off_more": "You're beside the seam. Follow the dark line",
        "glue_slow_bad": "Too much! Move on before it runs",
        "glue_gaps_more": "There are gaps left. Go over the short bars again",
        "glue_let_good": "That'll hold. Let go",
        "glue_next": "On to the next joint",
        "carve": "Hold, and take the knife around the green line, all the way round",
        "carving": "Follow the line. The pale part comes off",
        "carving_soft": "Follow the line. The knife wanders a little in soft foam",
        "carve_deep_bad": "You're inside the line. That won't grow back",
        "carve_last_good": "Nearly there. Find the bits that are left",
        "cover": "Grab the cover at a dot, pull it outward, and let go when the needle's in the green",
        "cover_pull_more": "Keep pulling, away from the seat",
        "cover_now_good": "Let go now",
        "cover_hard_bad": "Too tight: it's about to tear",
        "cover_side_more": "It's going crooked. Pull the other side next",
        "cover_slack_more": "That one's loose. Pull a little further",
        "cover_over_more": "That one's too tight. Pull a little less",
        "covering_good": "Smooth. Now the other side"}),
    *named(SCREEN + "verdict.", {
        "good": "Solid, smooth, and not a wrinkle on them.",
        "gaps": "Some of the welds have gaps in them.",
        "gaps.glued": "There wasn't enough glue in some of the joints.",
        "burnt": "The torch burned through the tubes in places.",
        "burnt.glued": "There was too much glue, and it ran.",
        "spatter": "A lot of the weld went beside the seams.",
        "spatter.glued": "A lot of the glue went beside the seams.",
        "lumpy": "The foam wasn't carved all the way down to the line.",
        "gouged": "The foam was cut too deep in places.",
        "loose": "The cover's too loose, and it wrinkles.",
        "tight": "The cover was pulled too tight.",
        "crooked": "The cover was pulled to one side, and it's crooked.",
        "torn": "The cover was torn.",
        "unfinished": "They were never finished."}),
    (SCREEN + "then", "They go where any seats go, in custom cars, trucks and buses."),
    # ---- JEI ----
    ("jei.reikocars.about.seat_bench", "Design seats of your own: drag their shape, pick a frame, foam, fabric and colors, and add piping, a harness, armrests or your letters. Then weld the frame, carve the foam and pull the "
     "cover on by hand: how well you do that is how good they turn out. A roll of your own upholstery that matches is used for the cover. Designs can be copied as codes for your friends."),
    ("jei.reikocars.about.seat_handmade", "Seats of somebody's own design, from a Seat Bench. Deep sides, firm foam and a cover that grips hold you in corners, so the car turns better. Soft, thick ones smooth out bumps. They can be "
     "covered again with any roll of upholstery."),
    # ---- finished cars ----
    ("plan.reikocars.idea.hot_seat", "Hot Seat"),
    ("plan.reikocars.idea.love_seat", "Love Seat"),
    ("plan.reikocars.idea.seat_of_power", "Seat of Power"),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay just as they're written."""
    from seats import SOUNDS
    path = os.path.join(ASSETS, "lang/en_us.json")
    with open(path, encoding="utf-8") as f:
        lines = f.read().rstrip()[:-1].rstrip().split("\n")
    new = dict(WORDS) | {"subtitles.reikocars." + event: says for _, event, _, says in SOUNDS.values()}
    at = {}
    for i, line in enumerate(lines[1:], 1):
        at[json.loads(line.strip().split('": ', 1)[0] + '"')] = i
    lines = [line.rstrip(",") for line in lines]
    for key, says in new.items():
        line = "  %s: %s" % (json.dumps(key), json.dumps(says))
        if key in at:
            lines[at[key]] = line
        else:
            lines.append(line)
    with open(path, "w", encoding="utf-8") as f:
        f.write(lines[0] + "\n" + ",\n".join(lines[1:]) + "\n}\n")


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
RECIPES = {
    "seat_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "L": {"tag": "c:leathers"}, "W": {"tag": "minecraft:wool"}, "B": {"tag": "c:storage_blocks/iron"},
                    "C": {"item": "minecraft:crafting_table"}, "S": {"item": "minecraft:shears"}}, ["LSW", "IBI", "PCP"]),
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
