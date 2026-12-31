"""Everything about grilles, bumpers and spoilers people make themselves that isn't code or a shape: words, the Body Kit Bench's recipe, what it drops and its block
states: python3 tools/bodykit/assets.py

The bench's shape is in tools/models/kitbench.py, its noises in tools/sounds/kit.py, and the parts in tools/custom/bodykitlist.py. (Their own shapes are made by the
game: bodykit/KitShapes.java, going by how much room there is on each car, which tools/models/custom_bodykit.py works out.)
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


KIT = "bodykit.reikocars."
GUI = "gui.reikocars.kit."

WORDS = [
    ("block.reikocars.body_kit_bench", "Body Kit Bench"),
    ("container.reikocars.body_kit_bench", "Body Kit Bench"),
    # ---- what there is to pick ----
    *named(KIT + "what.", {"grille": "Grille", "front_bumper": "Front Bumper", "rear_bumper": "Rear Bumper", "spoiler": "Spoiler", "front_bumper.short": "Front Bump.", "rear_bumper.short": "Rear Bump."}),
    *named(KIT + "named.", {"g": "%s Grille", "f": "%s Front Bumper", "r": "%s Rear Bumper", "s": "%s Spoiler"}),
    *named(KIT + "skin.", {"painted": "Body Paint", "enamel": "Accent Color", "chrome": "Chrome", "brushed": "Brushed Metal", "black": "Satin Black", "gloss": "Gloss Black", "steel": "Bare Steel",
                           "carbon": "Carbon Fiber", "plastic": "Plastic", "rubber": "Rubber", "gold": "Gold", "copper": "Copper", "wood": "Wood",
                           "painted.short": "Paint", "enamel.short": "Accent", "brushed.short": "Brushed", "black.short": "Satin", "gloss.short": "Gloss", "steel.short": "Steel", "carbon.short": "Carbon"}),
    *named(KIT + "fill.", {"none": "Nothing", "bars": "Bars", "uprights": "Uprights", "grid": "Egg Crate", "slanted": "Slanted", "crossed": "Crossed", "chevrons": "Chevrons", "rays": "Sun Rays",
                           "rings": "Rings", "waves": "Waves", "teeth": "Teeth", "slats": "Slats", "mesh": "Mesh", "honeycomb": "Honeycomb", "punched": "Punched Holes", "solid": "Solid",
                           "punched.short": "Punched", "honeycomb.short": "Comb"}),
    *hinted(KIT + "dial.", [
        ("accent", "Accent", "The color of whatever's in Accent Color, and of lamps that use it"),
        ("frame", "Frame", "What the frame around the opening is made of"),
        ("around", "Around", "What the panel around the opening is made of. Body Paint is the color you paint the part."),
        ("bars", "Bars", "What the bars are made of"),
        ("cover", "Bumper", "What the bumper is made of. Heavier metals take a harder hit."),
        ("mesh", "Mesh", "What's across the openings"),
        ("wing", "Wing", "What the spoiler is made of. Carbon fiber is the lightest."),
        ("ends", "Ends", "What the end plates and the strip along the back edge are made of"),
        ("legs", "Legs", "What holds it up"),
        ("behind", "Behind", "What you see between the bars. Open shows what's under the hood."),
        ("count", "Openings", "How many openings there are. You draw one, and the others match."),
        ("rim", "Frame", "How wide the frame around the opening is"),
        ("proud", "Sticks Out", "How far the frame stands out from the car"),
        ("fill", "Pattern", "What's across the opening. Pick Nothing and draw every bar yourself, or draw a few over a pattern."),
        ("pitch", "Spacing", "How far it is from one bar to the next. The more open, the better it cools."),
        ("thick", "Thickness", "How wide the bars are"),
        ("deep", "Set Back", "How far back from the frame the bars are"),
        ("nose", "Nose", "How the grille goes from side to side: flat, rounded, to a point, or hollow"),
        ("bow", "How Much", "How far the nose comes forward, or goes in"),
        ("lean", "Lean", "Whether the top leans back or forward"),
        ("make", "Made Of", "Bent from sheet metal, or welded from tubes"),
        ("edge", "Edges", "Whether its edges curve, or go straight from one point to the next"),
        ("section", "Face", "What its face is like from top to bottom, seen from the side"),
        ("swell", "How Much", "How far the face bulges"),
        ("gauge", "Metal", "How thick the metal is. Thicker is heavier and stronger."),
        ("mount", "Stands On", "What holds it: part of the trunk, posts, swan necks from above, its own end plates, or one fin"),
        ("width", "Width", "How wide it is"),
        ("angle", "Angle", "How steep the wing is. Steeper presses harder and drags more, and past 16 degrees the air lets go of it."),
        ("camber", "Curve", "How curved the wing is, from front to back"),
        ("planes", "Wings", "One wing, or two or three, one over the other"),
        ("gap", "Gap", "How far apart the wings are"),
        ("gurney", "Lip", "A little strip that stands up along the back edge. It presses harder for a little more drag."),
        ("plates", "End Plates", "How big the plates at the ends are"),
        ("leg_pairs", "Pairs", "How many pairs of legs it has"),
        ("spread", "Spread", "How far apart the legs are"),
    ]),
    *named(KIT + "behind.", {"dark": "Dark", "mesh": "Mesh", "painted": "Body Paint", "open": "Open"}),
    *named(KIT + "nose.", {"flat": "Flat", "round": "Rounded", "pointed": "Pointed", "hollow": "Hollow"}),
    *named(KIT + "make.", {"sheet": "Sheet", "tubes": "Tubes"}),
    *named(KIT + "edge.", {"soft": "Curvy", "sharp": "Straight"}),
    *named(KIT + "section.", {"flat": "Flat", "round": "Round", "creased": "Creased", "stepped": "Stepped", "chin": "Chin", "tucked": "Tucked", "scooped": "Scooped", "ribbed": "Ribbed"}),
    *named(KIT + "mount.", {"deck": "The Trunk", "posts": "Posts", "swan": "Swan Necks", "sides": "End Plates", "fin": "One Fin", "deck.short": "Trunk", "swan.short": "Swan"}),
    *named(KIT + "lean.", {"upright": "Upright", "back": "Back %s", "forward": "Forward %s", "forward.short": "Fwd %s"}),
    (KIT + "degrees", "%s\u00b0"),
    *hinted(KIT + "thing.", [
        ("hole", "Opening", "A hole cut right through, with mesh, bars or nothing across it. Lets air in."),
        ("panel", "Panel", "A piece of something else let into it: another color, chrome, carbon fiber or rubber"),
        ("plate", "License Plate", "Where the license plate goes. Without one, the car shows no plate at that end."),
        ("lamp", "Round Lamp", "A round lamp, for looks. It doesn't light the road."),
        ("block", "Square Lamp", "A square lamp, for looks. It doesn't light the road."),
        ("strip", "Light Strip", "A line of light, as long as you like. It's for looks."),
        ("emblem", "Emblem", "An emblem to go in the middle, or anywhere else"),
        ("rivets", "Rivets", "A row of rivets, for a homemade look"),
        ("hook", "Tow Hook", "A hook or a ring to pull it out by, for looks"),
        ("guard", "Guard", "An upright that takes the first knock"),
        ("bullet", "Bullet", "A chrome cone, like on the big cars of the fifties"),
        ("canard", "Canard", "A small blade at the corner. Presses the front down a little."),
        ("hoop", "Hoop", "A hoop of tube up over the grille or the trunk. Heavy, but it takes a hard hit."),
        ("splitter", "Splitter", "A tray under the bumper that sticks out. Presses the front down."),
        ("fins", "Diffuser", "Fins under the bumper. They press the back down."),
        ("step", "Step", "Something to stand on"),
        ("ball", "Tow Ball", "A tow ball, built in. Trailers go on it, just like on a hitch. Low down it comes from under the bumper, higher up it stands on top."),
        ("strake", "Strake", "A small fin along the top of the spoiler"),
    ]),
    *named(KIT + "dial.", {"mount.short": "Stands", "plates.short": "Plates"}),
    *named(GUI + "row.", {"bar_both.short": "Mirror", "both.short": "Mirror"}),
    ("part_stat.reikocars.kit_open", "%s%% open to the air"),
    ("part_stat.reikocars.kit_ball", "Has a tow ball built in"),
    ("part_stat.reikocars.kit_stalled", "Too steep: the air lets go of it"),
    *named(KIT + "thing.", {"plate.short": "Plate", "strip.short": "Strip"}),
    (KIT + "shape.own", "Your Own"),
    *listed(KIT + "lens.", ["Warm White", "Yellow", "Ice White", "Red", "Amber", "Accent Color"]),
    *named(KIT + "lens.", {"0.short": "Warm", "2.short": "Ice", "5.short": "Accent"}),
    *named(KIT + "emblem.", {"disc": "Disc", "shield": "Shield", "wings": "Wings", "star": "Star", "bar": "Bar", "heart": "Heart", "bolt": "Lightning", "skull": "Skull"}),
    *listed(KIT + "bullet.shape.", ["Pointed", "Rounded", "Rubber Tip"]),
    *listed(KIT + "hoop.shape.", ["Square", "Rounded", "Tapered"]),
    *listed(KIT + "lamp.style.", ["Flush", "Bucket", "Stone Guard", "Glowing Ring"]),
    *listed(KIT + "block.style.", ["Clear", "Rows", "Louvered"]),
    *listed(KIT + "rivets.style.", ["Close", "Normal", "Wide", "Very Wide"]),
    *listed(KIT + "splitter.style.", ["Plain", "On Rods", "With Fences"]),
    *listed(KIT + "hook.style.", ["Ring", "Hook", "Strap"]),
    *listed(KIT + "guard.style.", ["Plain", "Rubber Strip", "Bent Tube"]),
    *listed(KIT + "hoop.style.", ["One Tube", "Crossbars"]),
    (KIT + "trouble.long", "There's too much on it. Take a few things off."),
    (KIT + "trouble.edge", "%s: there's nothing behind it to bolt it to"),
    *named(KIT + "preset.", {
        "brightwork": "Brightwork", "egg_crate": "Egg Crate", "kidneys": "Kidneys", "wide_mouth": "Wide Mouth", "billet": "Billet", "shark_bite": "Shark Bite", "sunrise": "Sunrise", "scrapyard": "Scrapyard",
        "quiet_one": "Quiet One", "street": "Street", "big_chrome": "Big Chrome", "track_nose": "Track Nose", "trail_boss": "Trail Boss", "tube_work": "Tube Work", "five_mile": "Five Mile", "smile": "Smile",
        "tidy": "Tidy", "bright_tail": "Bright Tail", "diffuser": "Diffuser", "work_step": "Work Step", "tube_tail": "Tube Tail", "afterglow": "Afterglow", "ducktail": "Ducktail", "little_lip": "Little Lip",
        "street_wing": "Street Wing", "time_attack": "Time Attack", "biplane": "Biplane", "box_wing": "Box Wing", "rocket": "Rocket", "whale_tail": "Whale Tail"}),
    # ---- the bench's screen ----
    *hinted(GUI + "tab.", [
        ("shape", "Shape", "What it is, and its outline"),
        ("bars", "Bars", "What's across the opening: a pattern, or bars you draw yourself"),
        ("above", "Above", "Seen from above: how far out it goes"),
        ("ends", "Ends", "Seen from the side: the plates at the ends of the wing"),
        ("parts", "Parts", "Put openings, lamps, emblems and more on it, and move them around"),
        ("look", "Look", "What it's made of, its colors and its name"),
        ("car", "On a Car", "See it on a car before you make it"),
    ]),
    (GUI + "undo", "Undo"),
    (GUI + "one", "Build It"),
    (GUI + "signed", "Signed by You"),
    (GUI + "unsigned", "Not Signed"),
    (GUI + "sign.hint", "Whether it says who made it"),
    (GUI + "copy", "Copy Code"),
    (GUI + "copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    (GUI + "copied", "Copied. Anyone can paste it at a Body Kit Bench."),
    (GUI + "paste", "Paste Code"),
    (GUI + "paste.hint", "Puts the design from a code you've copied on the board"),
    (GUI + "pasted", "There it is"),
    (GUI + "no_code", "What you copied isn't a code for a grille, a bumper or a spoiler"),
    (GUI + "again", "Make Another"),
    (GUI + "back", "Back to Drawing"),
    (GUI + "leave", "Leave It"),
    (GUI + "name", "Name"),
    (GUI + "own", "Your Own"),
    (GUI + "yes", "Yes"),
    (GUI + "no", "No"),
    (GUI + "enough", "%s is the most you can have: %s"),
    (GUI + "most_corners", "%s corners is the most there can be"),
    (GUI + "most_bars", "%s bars of your own is the most there can be"),
    (GUI + "bar.hint", "Right-click to take it out"),
    *hinted(GUI + "row.", [
        ("what", "Make", "What you're drawing. What you drew before stays where you left it."),
        ("preset", "Start", "A finished one to start from. It takes the place of what's on the board."),
        ("outline", "Outline", "A shape to start from. Then drag its corners around."),
        ("round", "Corners", "How round every corner is"),
        ("bar_wide", "Your Bar", "How wide the next bar you draw is"),
        ("bar_both", "Both Sides", "Whether a bar you draw on one side comes on the other side too"),
        ("thing_shape", "Shape", "What shape it is. Your Own has corners you can drag."),
        ("across", "Pattern", "What's across the opening"),
        ("style", "Style", "What it looks like"),
        ("lens", "Light", "What color its glass is"),
        ("emblem", "Emblem", "Which one it is"),
        ("fins", "Fins", "How many fins there are"),
        ("far", "Sticks Out", "How far it sticks out. Further presses harder, and scrapes sooner."),
        ("skin", "Made Of", "What it's made of. Body Paint is the color you paint the part."),
        ("both", "Both Sides", "Whether there's one on each side of the car"),
        ("slant", "Slant", "How far it leans over"),
        ("wide", "Width", "How wide it is. You can also pull its corner, or scroll over it."),
        ("tall", "Height", "How tall it is. You can also pull its corner, or scroll over it."),
        ("long", "Length", "How long it is, from front to back"),
        ("car", "Car", "Which car it's on. If there's one next to you, you can see it on that."),
        ("paint", "Paint", "What color the car is painted here"),
        ("wear", "Whole Kit", "Puts the last grille, bumpers and spoiler you drew on it, all together"),
    ]),
    (GUI + "car.near", "The One Here"),
    (GUI + "car.own_paint", "Its Own"),
    *hinted(GUI + "do.", [
        ("double", "Copy", "Another one just like it, beside it"),
        ("delete", "Delete", "Takes it off. So does a right-click on it, or the Delete key."),
        ("middle", "Middle", "Just one, right in the middle"),
        ("front", "Up/Down", "Puts it over the others, or back under them"),
        ("level", "Level", "Makes both edges straight across"),
        ("clear", "Clear Off", "Takes everything off it"),
        ("last_bar", "Undo Bar", "Takes out the last bar you drew"),
        ("no_bars", "No Bars", "Takes out every bar you drew. The pattern stays."),
        ("surprise", "Surprise", "Picks metals and a color that go together"),
        ("all_same", "All Same", "Makes all of it out of the same thing as the first"),
    ]),
    *named(GUI + "sweep.", {"straight": "Straight", "bowed": "Bowed", "pointed": "Pointed", "hollow": "Hollow", "stepped": "Stepped", "bumper": "A shape to start from, seen from above. Then drag the points.",
                            "wing": "A shape to start from, seen from above. Then drag the points along its front and its back."}),
    *named(GUI + "help.", {
        "shape.grille": "Drag the corners. Click the line to add one, right-click to take one out. Shift moves just one side.",
        "shape.bumper": "Drag the edges up and down, or draw along them. Both sides stay the same.",
        "shape.spoiler": "You're looking from behind. Drag the wing up and down, or draw along it.",
        "bars": "Drag across the opening to lay a bar of your own. Right-click one to take it out.",
        "above.bumper": "You're looking from above. Drag the points to bring the bumper out.",
        "above.spoiler": "You're looking from above. Drag the front edge and the back edge.",
        "ends": "You're looking from the side. Drag the corners of the plate. Click the line to add one.",
        "parts": "Click a part below to put it on, or drag it to where you want it.",
        "car": "Drag to turn the car around. Scroll to come closer."}),
    (GUI + "ends.none", "There's nothing at the ends yet. Turn up End Plates to have some."),
    (GUI + "stalled", "That's too steep: the air lets go of it, so it drags more and presses less."),
    *named(GUI + "num.", {"mass": "%s kg", "armor": "Protection %s%%", "cool": "Cooling %s%%", "press": "Downforce %s%%", "drag": "Drag %s%%"}),
    (GUI + "numbers.hint", "How well you make it counts too"),
    # ---- making one ----
    (GUI + "cut.start", "Hold the mouse button down on the ring, and follow it along the line with the torch."),
    (GUI + "cut.hold", "Keep the button down to cut!"),
    (GUI + "cut.off", "Back to the line!"),
    (GUI + "cut.good", "Nice and steady."),
    (GUI + "rivet.hold", "Rivet %s of %s: hold the button down on it, and let go when the rings meet."),
    (GUI + "rivet.next", "Rivet %s of %s: go to the one that's lit."),
    (GUI + "rivet.now", "Rivet %s of %s: let go when the rings meet!"),
    (GUI + "rivet.done", "All riveted together."),
    *named(GUI + "verdict.", {
        "good": "A clean cut all the way around, and every rivet tight.",
        "shaky": "The cut's a bit wobbly in places.",
        "off": "The torch was off the line a lot of the way.",
        "gaps": "The torch stopped too often, and it shows.",
        "loose": "You let go too soon, so there's a loose rivet or two.",
        "crushed": "You held on too long, so there's a crushed rivet or two.",
        "uneven": "Some rivets are loose and some are crushed."}),
    (GUI + "then", "Put it on a custom car, where any other grille, bumper or spoiler goes. Body Paint takes any color you paint it."),
    # ---- JEI ----
    ("jei.reikocars.about.body_kit_bench", "Draw a grille, a front bumper, a rear bumper or a spoiler of your own. Drag its edges, cut openings in it, lay bars across it, and put lamps, emblems, hooks and hoops on it. "
     "See it on a car before you make it. Then cut it out with a torch and rivet it together by hand: how well you do that decides how good it is."),
    ("jei.reikocars.about.grille_handmade", "A grille of somebody's own design, from a Body Kit Bench. The more open it is, the better the engine cools, and the more air it drags."),
    ("jei.reikocars.about.bumper_front_handmade", "A front bumper of somebody's own design, from a Body Kit Bench. Thick metal and hoops take harder hits, openings cool the engine, and a splitter presses the front down."),
    ("jei.reikocars.about.bumper_rear_handmade", "A rear bumper of somebody's own design, from a Body Kit Bench. It can have a diffuser that presses the back down, a step, or a tow ball for trailers."),
    ("jei.reikocars.about.spoiler_handmade", "A spoiler of somebody's own design, from a Body Kit Bench. Wide, steep wings press the car down for more grip in fast corners, and drag more air. Past 16 degrees they stall."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from kit import SOUNDS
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
    "body_kit_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "A": {"item": "minecraft:anvil"}, "B": {"item": "minecraft:blaze_powder"}, "S": {"item": "minecraft:shears"},
                        "C": {"item": "minecraft:crafting_table"}}, ["SBI", "IAI", "PCP"]),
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
