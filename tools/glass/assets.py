"""Everything about lights and glass of people's own that isn't code or a shape: words, recipes, what the two benches drop, their block
states and the picture of the suction cups: python3 tools/glass/assets.py [folder for a look]

The benches' shapes are in tools/models/glassbench.py, where lights go on each frame in tools/models/custom_lamps.py, the noises in
tools/sounds/glass.py, and the two parts in tools/custom/partslist.py.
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


def words_for(start, **words):
    return [(start + key.rstrip("_"), text) for key, text in words.items()]


def hinted(start, words):
    """Words that come with something said about them: (key, word, hint)."""
    return [pair for key, word, hint in words for pair in ((start + key, word), (start + key + ".hint", hint))]


WORDS = [
    ("block.reikocars.lamp_bench", "Lamp Bench"),
    ("block.reikocars.glass_bench", "Glass Bench"),
    ("container.reikocars.lamp_bench", "Lamp Bench"),
    ("container.reikocars.glass_bench", "Glass Bench"),
    ("item.reikocars.window_glass", "Window Glass"),
    ("item.reikocars.window_glass.size", "%s by %s pixels"),
    ("item.reikocars.window_glass.lets", "Lets in %s%% of the light. Trim: %s"),
    ("item.reikocars.window_glass.use", "Hold right-click on metal to cut a window, or on a window to change its glass"),
    ("item.reikocars.window_glass.opens", "In a roof, it tips open with the top key"),
    ("item.reikocars.suction_cups", "Suction Cups"),
    ("item.reikocars.suction_cups.about", "Hold right-click on glass that's been put in, to take it out again"),
    ("part_stat.reikocars.beam_power", "Lights the road: %s%% of an ordinary pair"),
    ("part_stat.reikocars.lamps", "%s little lamps"),
    ("part_stat.reikocars.lights_up", "Comes on: %s"),
    # ---- lights ----
    ("lamps.reikocars.headlights", "%s %s Headlights"),
    ("lamps.reikocars.taillights", "%s %s Taillights"),
    *words_for("lamps.reikocars.fit.", fitted="To Fit the Car", square="Square", wide="A Bit Wide", double="Twice as Wide", triple="Three Times", strip="A Strip"),
    *words_for("lamps.reikocars.lamp.", halogen="Halogen", xenon="Xenon", led="LED", laser="Laser"),
    *words_for("lamps.reikocars.cut.", clear="Clear", ribbed="Ribbed", fluted="Fluted", diamond="Diamond", pebbled="Pebbled"),
    *words_for("lamps.reikocars.housing.", chrome="Chrome", black="Black", white="White", painted="Body Color", carbon="Carbon", copper="Copper"),
    *words_for("lamps.reikocars.bezel.", none="None", chrome="Chrome", black="Black", painted="Body Color", brass="Brass"),
    *words_for("lamps.reikocars.startup.", instant="All at Once", sweep_out="Sweep Out", sweep_in="Sweep In", from_middle="From Middle", wipe_up="Rising", wipe_down="Falling",
               eyelids="Opening Eyes", clock="Clock Hand", chase="Chase", scanner="Scanner", twice="There, Back", blink="Blink Twice", breathe="Breathe", sparkle="Sparkle",
               flicker="Flicker", own_order="Your Order"),
    *words_for("lamps.reikocars.turn.", blink="Blink", sweep="Sweep", chase="Chase", pulse="Pulse"),
    *words_for("lamps.reikocars.braking.", solid="Straight On", flash="Flash First", wipe="Spread", bloom="Bloom"),
    *words_for("lamps.reikocars.lit.", beam="Main beam", running="Running", tail="Tail", signal="Turn signal", brake="Brake", reverse="Reverse"),
    *hinted("lamps.reikocars.kind.", [
        ("none", "Nothing", "Leaves the housing showing"),
        ("beam", "Main Beam", "Lights the road: the more of these, the further you see"),
        ("running", "Running Light", "There to be seen, and to look good"),
        ("tail", "Tail Light", "On whenever the lights are"),
        ("signal", "Turn Signal", "Blinks when you turn"),
        ("switchback", "Switchback", "On with the lights, and turns into a turn signal"),
        ("brake", "Brake Light", "Only on when you brake"),
        ("tail_brake", "Tail and Brake", "Dim with the lights, bright when you brake"),
        ("reverse", "Reverse Light", "On when you back up"),
        ("reflector", "Reflector", "No lamp, only glass that shines back"),
    ]),
    *words_for("lamps.reikocars.color.", warm="Warm White", white="White", ice="Ice White", yellow="Yellow", amber="Amber", orange="Orange", red="Red", crimson="Crimson", pink="Pink",
               magenta="Magenta", purple="Purple", blue="Blue", sky="Sky Blue", cyan="Cyan", green="Green", lime="Lime"),
    *words_for("lamps.reikocars.preset.", classic="Classic", halos="Halos", evil_eyes="Evil Eyes", slashes="Slashes", pixels="Pixels", lasers="Lasers", french="French Yellow",
               night_bats="Night Bats", tricolor="Three Colors", afterburners="Afterburners", light_blade="Light Blade", three_bars="Three Bars", scanner="Scanner",
               sweethearts="Sweethearts", bolts="Bolts"),
    # ---- glass ----
    ("glass.reikocars.pane", "%s %s Window"),
    ("glass.reikocars.pane.opens", "%s %s Sunroof"),
    ("glass.reikocars.has_glass", "Glass: %s"),
    ("glass.reikocars.has_window", "Cut in it: %s"),
    *words_for("glass.reikocars.look.", clear="Clear", tinted="Tinted", smoked="Smoked", dark="Blackout", etched="Etched", stained="Stained"),
    *words_for("glass.reikocars.finish.", clear="Clear", frosted="Frosted", mirror="Mirror", rainbow="Rainbow"),
    *words_for("glass.reikocars.trim.", flush="Flush", rubber="Rubber", chrome="Chrome", body="Body Color", brass="Brass", rivets="Riveted"),
    *words_for("glass.reikocars.outline.", own="Custom", rectangle="Rectangle", rounded="Rounded", circle="Round", slant="Slanted", teardrop="Teardrop", arch="Arched",
               triangle="Triangle", diamond="Diamond", hexagon="Hexagon", star="Star", heart="Heart", moon="Moon", bolt="Bolt", bat="Bat", fin="Shark Fin", eye="Eye", slim="Slim"),
    *words_for("glass.reikocars.ink.", clear="Clear (rubs out)", mist="Etched: Mist", frost="Etched: Frost", deep="Etched: Deep", white="White", silver="Silver", grey="Gray", black="Black",
               brown="Brown", red="Red", orange="Orange", yellow="Yellow", lime="Lime", green="Green", cyan="Cyan", sky="Sky Blue", blue="Blue", purple="Purple", magenta="Magenta",
               pink="Pink"),
    *words_for("glass.reikocars.preset.", porthole="Porthole", sunroof="Sunroof", glass_roof="Glass Roof", limo="Limo Tint", fin="Shark Fin", bubble="Bubble", sweetheart="Sweetheart",
               rose="Rose Window", snowed_in="Snowed In", starlight="Starlight", looking_glass="Looking Glass", oil_slick="Oil Slick", bathroom="Bathroom", night_bat="Night Bat"),
    ("glass.reikocars.fit.shut_first", "Shut it first"),
    ("glass.reikocars.fit.no.not_here", "Glass can't go in there"),
    ("glass.reikocars.fit.no.too_many", "There are enough windows in that already"),
    ("glass.reikocars.fit.no.no_metal", "There isn't enough metal there"),
    ("glass.reikocars.fit.no.off_edge", "Too near the edge: move it in, or make a smaller pane"),
    ("glass.reikocars.fit.no.bent", "The metal's too curved there"),
    ("glass.reikocars.fit.no.steep", "Look at it more straight on"),
    ("glass.reikocars.fit.no.same", "That's the glass it has"),
    ("glass.reikocars.fit.no.stays", "That's the glass it came with. Put another in with a pane of your own"),
    ("glass.reikocars.fit.cut", "%s cut into the %s"),
    ("glass.reikocars.fit.put", "%s put in the %s"),
    ("glass.reikocars.fit.out", "Took out the %s"),
    ("glass.reikocars.fit.out_own", "Took out the %s: its own glass is back"),
    ("glass.reikocars.fit.there", "There now: %s"),
    ("glass.reikocars.fit.there_own", "Its own glass"),
    ("glass.reikocars.fit.do_take", "Hold %s to take it out"),
    ("glass.reikocars.fit.do_cut", "Hold %s to cut it in"),
    ("glass.reikocars.fit.do_put", "Hold %s to swap the glass"),
    ("glass.reikocars.fit.trimmed", "It'll be ground down to %s by %s to fit"),
    ("glass.reikocars.fit.sneak", "%s: place it anywhere, scroll to turn it"),
    # ---- the two screens ----
    ("gui.reikocars.glass.one.lamps", "Build a Pair"),
    ("gui.reikocars.glass.one.glass", "Cut the Glass"),
    ("gui.reikocars.glass.signed", "Signed by You"),
    ("gui.reikocars.glass.unsigned", "Not Signed"),
    ("gui.reikocars.glass.sign.hint", "Whether it says who made it"),
    ("gui.reikocars.glass.copy", "Copy"),
    ("gui.reikocars.glass.copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    ("gui.reikocars.glass.copied", "Copied. Send it to a friend, or keep it"),
    ("gui.reikocars.glass.paste", "Paste"),
    ("gui.reikocars.glass.pasted", "There it is"),
    ("gui.reikocars.glass.no_code", "What you copied isn't a code for this"),
    ("gui.reikocars.glass.other_code", "That code's for the other bench"),
    ("gui.reikocars.glass.again", "Make Another"),
    ("gui.reikocars.glass.back", "Back to Drawing"),
    ("gui.reikocars.glass.leave", "Leave It"),
    ("gui.reikocars.glass.none", "None"),
    ("gui.reikocars.glass.of", "%s of %s"),
    ("gui.reikocars.glass.own", "Your Own"),
    ("gui.reikocars.glass.percent", "%s%%"),
    ("gui.reikocars.glass.pixels", "%s pixels"),
    ("gui.reikocars.glass.squares", "%s wide"),
    ("gui.reikocars.glass.middle", "In the Middle"),
    ("gui.reikocars.glass.in", "%s In"),
    ("gui.reikocars.glass.out", "%s Out"),
    ("gui.reikocars.glass.down", "%s Down"),
    ("gui.reikocars.glass.up", "%s Up"),
    ("gui.reikocars.glass.backward", "Backward"),
    ("gui.reikocars.glass.at_once", "All at Once"),
    ("gui.reikocars.glass.step", "Comes on %s of %s"),
    ("gui.reikocars.glass.end.front", "Headlights"),
    ("gui.reikocars.glass.end.rear", "Taillights"),
    *words_for("gui.reikocars.glass.speed.", **{"0": "Very Slow", "1": "Slow", "2": "Medium", "3": "Quick", "4": "Very Quick"}),
    *words_for("gui.reikocars.glass.with.", brush="Brush", bucket="Bucket", line="Straight Line", stamp="Stamp", text="Letters"),
    ("gui.reikocars.glass.letters", "What to write"),
    ("gui.reikocars.glass.letters.hint", "Write something"),
    ("gui.reikocars.glass.pick_corner", "Click a corner first, then take it out"),
    ("gui.reikocars.glass.most_corners", "%s corners is the most there can be"),
    ("gui.reikocars.glass.bad_shape", "It can't be cut like that: the edge crosses itself, or there's nothing left"),
    ("gui.reikocars.glass.shape.hint", "Drag corners. Click the edge to add one, right-click to take one out"),
    *hinted("gui.reikocars.glass.tab.", [
        ("shape", "Shape", "The lens: what shape it is, how big, and how many"),
        ("lamps", "Lamps", "What's behind the lens, lamp by lamp, and what color all of it is"),
        ("show", "Show", "How they come on, turn and brake. Try them out here"),
        ("pane", "Shape", "What shape it is, how big, and what goes round it"),
        ("glass", "Glass", "Tint, smoke and finish"),
        ("etching", "Etching", "Draw on it: frost it with acid, or stain it in color"),
    ]),
    *hinted("gui.reikocars.glass.tool.", [
        ("less", "Less", "Takes out the corner you clicked last"),
        ("flip", "Flip", "Left for right"),
        ("over", "Over", "Upside down"),
        ("fill", "Fit", "Stretches the shape to reach every edge"),
        ("undo", "Undo", "Takes back the last thing you did (Ctrl+Z)"),
        ("draw", "Draw", "Paints one lamp at a time. Right-click rubs out"),
        ("bucket", "Fill", "Fills everything that's joined up and alike"),
        ("clear", "Clear", "Takes everything off"),
        ("on", "On/Off", "Turns the lights on or off, to see the show"),
        ("left", "Left", "Left turn signal"),
        ("right", "Right", "Right turn signal"),
        ("brake", "Brake", "On the brakes, or off them"),
        ("back", "Back", "Reverse lights"),
        ("cover", "Cover", "All of it, in the color that's picked"),
    ]),
    *hinted("gui.reikocars.glass.row.", [
        ("end", "For", "Headlights or taillights. Changing over makes a pair to match, in the same shape"),
        ("start", "Start from", "Designs that are ready to change, or to make just as they are"),
        ("outline", "Outline", "Shapes to start from. Then drag the corners on the board"),
        ("round", "Corners", "How round every corner is"),
        ("fit", "Lens", "How wide each lens is for its height"),
        ("count", "How many", "Lenses on each side of the car, next to each other"),
        ("size", "Size", "How much of the room there is for lights they fill"),
        ("aside", "Across", "In toward the middle of the car, or out"),
        ("lift", "Height", "Up or down, if there's room"),
        ("bezel", "Rim", "The ring round the edge of the lens"),
        ("lamp", "Lamp", "Halogen warms up and fades out. Xenon strikes, then gets brighter. LED is instant. Laser reaches furthest, and costs a diamond"),
        ("lens", "Lens cut", "The pattern pressed into the glass"),
        ("tint", "Tint", "What color the glass itself is"),
        ("strength", "How strong", "How much of that color there is in it"),
        ("smoke", "Smoke", "Darkens the lens. It looks mean, and takes some light off the road"),
        ("dome", "Dome", "How far the glass bulges out"),
        ("housing", "Housing", "What the lamps sit in. Body color takes the paint of the part"),
        ("startup", "Coming on", "The show when the lights come on. For an order of your own, pick a color under the board and paint the lamps with it: violet comes on last"),
        ("speed", "Speed", "How long the show takes"),
        ("goodbye", "Going off", "Whether the show runs backward when they're turned off"),
        ("turn", "Turning", "How the turn signals go"),
        ("braking", "Braking", "How the brake lights come on"),
        ("wide", "Width", "16 pixels are one block. A sunroof is about 14, a side window about 12"),
        ("tall", "Height", "16 pixels are one block. In a roof, this is front to back"),
        ("trim", "Trim", "What goes round it. Flush is glued in, with nothing to see"),
        ("opens", "Tips open", "For a sunroof: in a roof, it tips up with the key that folds down a top"),
        ("finish", "Finish", "Frosted can't be seen through. Mirror shows the sky. Rainbow changes across the glass"),
        ("dark", "Smoke", "How dark it is. All the way is limo tint"),
        ("strip", "Sun strip", "A dark band along the top"),
        ("tool", "Draw with", "What a click on the glass does. Right-click always rubs out"),
        ("thick", "Thickness", "How wide the brush is"),
        ("stamp", "Stamp", "A picture to put on in one go"),
        ("scale", "How big", "How big it goes on"),
        ("both", "Both sides", "What you draw on one side goes on the other too"),
    ]),
    ("gui.reikocars.glass.row.color.hint", "What color these lamps are"),
    # ---- making them ----
    ("gui.reikocars.glass.say.lamps.start", "Hold the mouse on the ring to start. Then follow it round with the sealant"),
    ("gui.reikocars.glass.say.lamps.hold", "Keep holding: a gap lets the water in"),
    ("gui.reikocars.glass.say.lamps.good", "Stay with the ring, all the way round"),
    ("gui.reikocars.glass.say.lamps.off", "Off the edge! Get back on the line"),
    ("gui.reikocars.glass.say.glass.start", "Hold the mouse on the ring to start. Then follow it round with the grinder"),
    ("gui.reikocars.glass.say.glass.hold", "Keep holding: that bit's still sharp"),
    ("gui.reikocars.glass.say.glass.good", "Stay with the ring, all the way round"),
    ("gui.reikocars.glass.say.glass.off", "Off the edge! Get back on the line"),
    ("gui.reikocars.glass.verdict.lamps.good", "Sealed tight, all the way round."),
    ("gui.reikocars.glass.verdict.lamps.gaps", "There are gaps in the sealant: they'll fog up in the rain."),
    ("gui.reikocars.glass.verdict.lamps.off", "Half the sealant's on the lens."),
    ("gui.reikocars.glass.verdict.lamps.shaky", "It's sealed, if a bit wobbly."),
    ("gui.reikocars.glass.verdict.glass.good", "A smooth, even edge, all the way round."),
    ("gui.reikocars.glass.verdict.glass.gaps", "Parts of the edge were never ground."),
    ("gui.reikocars.glass.verdict.glass.off", "It's chipped where the wheel ran off the edge."),
    ("gui.reikocars.glass.verdict.glass.shaky", "It'll fit, but the edge is a bit wavy."),
    ("gui.reikocars.glass.then.lamps", "Bolt them on like any other lights."),
    ("gui.reikocars.glass.then.glass", "Hold it up to a custom car, and hold right-click to put it in."),
    # ---- JEI ----
    ("jei.reikocars.about.lamp_bench", "Draw headlights and taillights of your own: the shape of the lens, every little lamp behind it, the colors, and the show they put on when they come on. Then seal them by hand: how steady you are decides how good they are."),
    ("jei.reikocars.about.glass_bench", "Draw windows, sunroofs and glass roofs of your own: any shape, tinted, mirrored, etched or stained. Grind the edge by hand, and then put the pane in a custom car yourself."),
    ("jei.reikocars.about.window_glass", "A pane of somebody's own design, from a Glass Bench. Hold right-click on a custom car's roof, doors, hood, trunk or bed to cut a window there, or on one of its windows to change the glass. Suction Cups take it out again."),
    ("jei.reikocars.about.suction_cups", "Take glass you've put in a car out again, in one piece. A window that was cut is closed up; one the car came with gets its own glass back."),
    ("jei.reikocars.about.lights_handmade", "Headlights of somebody's own design. Draw them up and seal them at a Lamp Bench."),
    ("jei.reikocars.about.taillights_handmade", "Taillights of somebody's own design. Draw them up and seal them at a Lamp Bench."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from glass import SOUNDS
    path = os.path.join(ASSETS, "lang/en_us.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    every.update(WORDS)
    every.update(("subtitles.reikocars." + event, says) for _, event, _, says in SOUNDS.values())
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2) + ("\n" if raw.endswith("\n") else ""))


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
IRON, GLASS, WOOD = {"tag": "c:ingots/iron"}, {"tag": "c:glass_blocks"}, {"tag": "minecraft:planks"}
RECIPES = {
    "lamp_bench": ({"L": {"item": "minecraft:redstone_lamp"}, "I": IRON, "P": WOOD, "G": {"tag": "c:glass_panes"}, "C": {"item": "minecraft:crafting_table"}}, ["GLG", "III", "PCP"]),
    "glass_bench": ({"G": GLASS, "I": IRON, "P": WOOD, "S": {"item": "minecraft:grindstone"}, "C": {"item": "minecraft:crafting_table"}}, ["GGG", "ISI", "PCP"]),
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
    write(f"{DATA}/recipe/suction_cups.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "key": {"S": {"tag": "c:slime_balls"}, "I": IRON, "D": {"tag": "c:dyes/black"}},
                                              "pattern": ["III", "S S", "D D"], "result": {"count": 1, "id": "reikocars:suction_cups"}})
    write(f"{ASSETS}/models/item/suction_cups.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": "reikocars:item/suction_cups"}})
    write(f"{ASSETS}/models/item/window_glass.json", {"parent": "reikocars:item/own_glass"})


# A handle with a cup at either end, as somebody'd hold it.
CUPS = """
................
...........kkk..
..........kRrrk.
.........kRrrrrk
........kwRrrrok
.......kMkkrrok.
......kMLk.kok..
.....kMLk...k...
..kkkMLk........
.kRrkLk.........
kRrrrk..........
kwRrrrk.........
.krrrok.........
..krok..........
...kk...........
................
"""
TONES = {"k": (24, 25, 29), "o": (62, 64, 70), "r": (88, 91, 98), "R": (124, 128, 136), "w": (196, 200, 206), "M": (206, 58, 44), "L": (240, 120, 92)}


def picture(rows):
    out = np.zeros((16, 16, 4), np.uint8)
    for y, line in enumerate(rows.strip("\n").split("\n")):
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return Image.fromarray(out)


if __name__ == "__main__":
    words()
    blocks()
    im = picture(CUPS)
    im.save(os.path.join(ASSETS, "textures/item/suction_cups.png"), optimize=True)
    if len(sys.argv) > 1:
        im.resize((256, 256), 0).save(os.path.join(sys.argv[1], "suction_cups.png"))
