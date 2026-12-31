"""Everything about roll cages of people's own that isn't code or a shape: words, the Cage Bench's recipe, what it drops and its block states:
python3 tools/cages/assets.py

The bench's shape is in tools/models/cagebench.py, the noises in tools/sounds/cages.py, the part in tools/custom/partslist.py and how big every cabin is in
tools/cages/cabins.py. (What a cage itself looks like is made by the game: cage/CageShapes.java.)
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


CAGES = "cage.reikocars."
SCREEN = "gui.reikocars.cages."

WORDS = [
    ("block.reikocars.cage_bench", "Cage Bench"),
    ("container.reikocars.cage_bench", "Cage Bench"),
    ("custom.reikocars.cage_through", "%s was bent for another cabin, and would go through somebody in this one"),
    ("part_stat.reikocars.cage_made_of", "%s, %s mm bars"),
    ("part_stat.reikocars.cage_guards", "Keeps off %s%% from ahead, %s%% from the side"),
    ("part_stat.reikocars.cage_guards_more", "%s%% from behind, %s%% from above"),
    ("part_stat.reikocars.cage_cabin", "Bent for: %s"),
    # ---- what they're called ----
    (CAGES + "named", "%s Roll Cage"),
    *named(CAGES + "preset.", {
        "roll_bar": "Roll Bar", "half": "Half Cage", "full": "Full Cage", "rally": "Rally Cage", "oval": "Oval Cage", "drag": "Drag Cage", "birdcage": "Birdcage", "basket": "Basket Handle", "ribs": "Rib Cage",
        "cobweb": "Cobweb Cage", "monkey_bars": "Monkey Bars", "show": "Show Cage"}),
    *named(CAGES + "cabin.", {
        "n19": "Small, 2 Doors", "n27": "Small, 4 Doors", "m27": "Midsize", "m53": "Limousine", "s20": "Sports Car", "s30": "Lowrider", "l18": "Pickup or Van", "l29": "Off-Roader", "c19": "Roadster", "k18": "Highboy",
        "h20": "Big Rig", "h25": "Cab-Over", "b61": "Bus", "b78": "Long Bus"}),
    # ---- what there is to pick ----
    *named(CAGES + "pick.", {
        "cabin": "Cabin", "metal": "Metal", "size": "Bars", "wall": "Walls", "finish": "Finish", "color": "Color", "pads": "Padding", "fabric": "Fabric", "pad_color": "Its Color", "thread": "Thread",
        "gussets": "Corners", "nets": "Nets", "net_color": "Net Color"}),
    *listed(CAGES + "finish.", ["Bare Metal", "Painted", "Chromed"]),
    *listed(CAGES + "pads.", ["None", "By Heads", "All Over"]),
    *listed(CAGES + "gussets.", ["Plain", "Plates", "Drilled Plates"]),
    *listed(CAGES + "nets.", ["No", "Yes"]),
    (CAGES + "mm", "%s mm"),
    # ---- what a crash does to it ----
    *named(CAGES + "hit.", {"front": "Ahead", "side": "Side", "rear": "Behind", "roof": "Rolling"}),
    *named(CAGES + "fault.", {
        "empty": "There are no bars yet", "loose": "A bar isn't joined to anything", "no_feet": "Nothing holds it to the floor", "somebody": "A bar goes through somebody",
        "wheel": "A bar goes through the wheel", "weak": "The red bar bends first", "hanging": "A bar ends in the air", "head": "A bare bar's close to a head"}),
    # ---- the bench's screen ----
    *named(SCREEN, {
        "page.bars": "Bars", "page.finish": "Finish",
        "make": "Make It", "signed": "Signed", "unsigned": "Not Signed", "sign.hint": "Whether it says who made it",
        "copy": "Copy", "copy.hint": "Copies this design as a code, to keep or to send to a friend", "copied": "Copied. Send it to a friend",
        "paste": "Paste", "pasted": "There it is", "no_code": "That isn't a code for a cage",
        "again": "Make Another", "back": "Back to Drawing", "leave": "Leave It",
        "undo": "Undo", "undo.hint": "Takes back the last change (Ctrl+Z)",
        "tool.move": "Move", "tool.move.hint": "Drag a joint to move it. Drag the middle of a bar to put a bend in it. Click a bar to pick it",
        "tool.bar": "Bar", "tool.bar.hint": "Drag from one place to another to weld in a brace. It snaps to joints and bars. On nothing, look from the side, the top or the front first",
        "tool.erase": "Erase", "tool.erase.hint": "Click a bar to take it out, or a bend to straighten it. The Delete key takes out the bar you picked",
        "tool.move.joint": "Drag to move it", "tool.move.bar": "Drag to bend it, click to pick it",
        "tool.bar.joint": "Drag to start a brace here", "tool.bar.bar": "Drag to start a brace here",
        "tool.erase.joint": "Click to take this out", "tool.erase.bar": "Click to take the bar out",
        "look.free": "3D", "look.side": "Side", "look.top": "Top", "look.front": "Front", "look.hint": "Look from another side. In 3D, drag to turn it; the right button moves it, and scrolling gets you closer",
        "view.move": "Drag joints, or pull bends into bars", "view.bar": "Drag to weld in a brace", "view.erase": "Click what should go",
        "own": "Your Own", "preset.hint": "Ready-made ones to start from",
        "name": "Name", "name.hint": "What to call it. It says \"Roll Cage\" after that by itself",
        "percent": "%s%%", "carried": "You have %s, it takes %s",
        "full": "That's as many bars as fit", "full.bends": "That bar has all the bends it can take",
        "figures": "%s kg, %s m of tubing", "figures.car": "Armor +%s%%, turning +%s%%",
        "bar.main": "Main Bar", "bar.brace": "Brace", "sides.both": "Both Sides", "sides.one": "One Side", "sides.across": "Across",
        "is.foot": "Foot, bolted to the floor", "is.bend": "Bend", "is.joint": "Joint",
        "load": "Hardest from: %s, at %s%% of what it takes", "load.bends": "Bends first from: %s, at %s%% of what it takes",
        "guard.front.hint": "How much it keeps off of a crash into something ahead. The bars show which work hardest: green has plenty left, red bends",
        "guard.side.hint": "How much it keeps off when something hits a door. Bars across the doors do most of it",
        "guard.rear.hint": "How much it keeps off when something runs into the back. Braces running down behind the seats do most of it",
        "guard.roof.hint": "How much it keeps off when the car rolls over, or a monster truck drives over it. Hoops and bars across the roof do most of it"}),
    *hinted(SCREEN + "row.", [
        ("cabin", "Cabin", "Which cabin it's bent for. In another one it's a little weaker, because it has to be cut to fit"),
        ("metal", "Metal", "What the bars are made of"),
        ("size", "Bars", "How thick the main bars are. Braces are one size thinner"),
        ("wall", "Walls", "How thick the metal of the tube is. Thicker is stronger, and heavier"),
        ("gussets", "Corners", "Plates welded into the corners make joints stiffer. Drilled ones are lighter"),
        ("bar", "This Bar", "Main bars are thick and hold everything up. Braces are thinner and lighter"),
        ("sides", "Goes On", "Whether the same bar is on the other side of the car too"),
        ("finish", "Finish", "Bare metal, painted, or chromed"),
        ("color", "Color", "The color it's painted. Click to pick one"),
        ("pads", "Padding", "Foam around the bars, so a head that hits one hurts less"),
        ("fabric", "Fabric", "What the padding is covered in"),
        ("pad_color", "Its Color", "The color of the padding. Click to pick one"),
        ("thread", "Thread", "The color of the stitches"),
        ("nets", "Nets", "Nets in the front windows. They keep arms in when something hits the side"),
        ("net_color", "Net Color", "The color of the nets. Click to pick one"),
    ]),
    (SCREEN + "row.cabin.near", "Measured for the %s that's standing here"),
    (SCREEN + "metal.steel.hint", "Cheap, strong and heavy"),
    (SCREEN + "metal.chromoly.hint", "Twice as strong as steel, so thinner bars will do. It springs back further when you bend it"),
    (SCREEN + "metal.alloy.hint", "A third of the weight, but it bends sooner. It needs thick bars and plenty of braces"),
    # ---- making it ----
    *named(SCREEN + "stage.", {"bend": "Bend the bars", "notch": "Notch the ends", "weld": "Weld it together"}),
    *named(SCREEN, {
        "bend.of": "Bend %s of %s", "notch.of": "Notch %s of %s", "weld.of": "Joint %s of %s", "degrees": "%s\u00b0",
        "wanted": "Wanted", "is": "It came out at", "now": "Now", "square": "Square"}),
    *named(SCREEN + "say.", {
        "slide": "Slide the tube until its mark is over the die, then click",
        "slide_good": "That's the mark. Click to clamp it",
        "pump": "Hold to push the ram, let go to take another stroke",
        "pump_springs": "Hold to push the ram. Go a little past the angle: it springs back",
        "pumping": "It's coming round. Watch the angle",
        "pump_let_good": "Stop there, and let it spring back",
        "pump_again_more": "Not far enough yet. Give it another stroke",
        "bend_good": "Right on the angle",
        "bend_over_bad": "Bent too far. It won't go back",
        "bend_short_more": "Not bent quite far enough",
        "slant": "Tip the saw until its line matches the other bar, then click",
        "slant_good": "That's the angle. Click to lock it",
        "notch_good": "That fits like a glove",
        "notch_slant_more": "That was a little off, so there'll be a gap to fill",
        "saw": "Hold to push the saw through. Let up when it digs in",
        "sawing_good": "Good pressure. Keep it there",
        "saw_hard_bad": "Too hard! Let up before it grabs",
        "saw_grab_bad": "It grabbed. Start again, more gently",
        "weld": "Click a joint, and hold until the ring is full. Start wherever you like",
        "welding": "Hold it there until the ring is full",
        "weld_let_good": "That's all the way round. Let go",
        "weld_burns_bad": "Too hot! Let go before it burns through",
        "weld_next": "Now one on the opposite side, so the heat doesn't pull it crooked",
        "weld_pulled_more": "The heat's pulling it out of square. Weld on the other side"}),
    *named(SCREEN + "verdict.", {
        "good": "Square, tight and solid all over.",
        "slipped": "Some of the bends aren't where the marks were.",
        "over": "Some of the bars were bent too far.",
        "under": "Some of the bars weren't bent far enough.",
        "slant": "Some of the notches were cut at the wrong angle, and left gaps.",
        "grabbed": "The saw grabbed and tore the ends of some bars.",
        "rubbed": "The saw spent a lot of time rubbing instead of cutting.",
        "thin": "Some of the welds don't go all the way round.",
        "burnt": "The torch burned through the tubes in places.",
        "crooked": "The heat pulled it out of square. Go from side to side next time.",
        "unfinished": "It was never finished."}),
    (SCREEN + "then", "It goes where any roll cage goes, in a custom car. It fits best in the cabin it was bent for: %s."),
    # ---- JEI ----
    ("jei.reikocars.about.cage_bench", "Design roll cages of your own: drag joints, pull bends into bars and weld in braces, right in the cabin of the car that's standing nearby. The bars change color to show which would bend "
     "first in a crash from ahead, the side, behind or upside down. Then bend, notch and weld it by hand: how well you do that is how strong it turns out. Designs can be copied as codes for your friends."),
    ("jei.reikocars.about.cage_handmade", "A roll cage of somebody's own design, from a Cage Bench. How much of a crash it keeps off depends on where its bars are and which side is hit. It's strongest in the cabin it was "
     "bent for."),
    # ---- finished cars ----
    ("plan.reikocars.idea.gilded_cage", "Gilded Cage"),
    ("plan.reikocars.idea.monkey_bars", "Monkey Bars"),
    ("plan.reikocars.idea.rib_cage", "Rib Cage"),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay just as they're written."""
    from cages import SOUNDS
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
    "cage_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "R": {"tag": "c:dusts/redstone"}, "B": {"tag": "c:storage_blocks/iron"}, "C": {"item": "minecraft:crafting_table"},
                    "S": {"item": "minecraft:piston"}, "F": {"item": "minecraft:flint_and_steel"}}, ["SFR", "IBI", "PCP"]),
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
