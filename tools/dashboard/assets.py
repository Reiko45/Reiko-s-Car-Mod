"""Everything about dashboards of people's own that isn't code or a shape: words, the Dashboard Bench's recipe, what it drops and its block states:
python3 tools/dashboard/assets.py

The bench's shape is in tools/models/dashbench.py, its noises in tools/sounds/dash.py, the little pictures in tools/dashboard/icons.py, and the part in
tools/custom/partslist.py. (A dashboard's own shape is made by the game: dashboard/DashShapes.java.)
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


COLORS = ("Black Charcoal Gray Silver White Cream Tan Saddle Brown Walnut Cherry Oxblood Red Orange Amber Yellow Lime Green Forest Olive Mint Teal Cyan Ice "
          "Blue Navy Purple Magenta Pink Gold Brass Copper").split()

WORDS = [
    ("block.reikocars.dash_bench", "Dashboard Bench"),
    ("container.reikocars.dash_bench", "Dashboard Bench"),
    ("container.reikocars.glovebox", "Glovebox"),
    ("custom.reikocars.has_screen", "The %s already has a screen in it"),
    ("hud.reikocars.dash.none", "Nothing for it to work: no %s"),
    ("hud.reikocars.dash.driver", "Only the driver can"),
    ("hud.reikocars.dash.open", "[%s] Open"),
    ("hud.reikocars.dash.shut", "[%s] Shut"),
    ("hud.reikocars.dash.push", "[%s] Push"),
    ("hud.reikocars.dash.next", "[%s] Next setting"),
    ("part_stat.reikocars.dash_gauges", "Gauges on it: %s"),
    ("part_stat.reikocars.dash_switches", "Switches on it: %s"),
    ("part_stat.reikocars.dash_screen_in", "Has a dash screen built in"),
    ("part_stat.reikocars.dash_air", "Vents spread heating and cooling: %s%%"),
    ("part_stat.reikocars.dash_glovebox", "Glovebox holds %s stacks"),
    # ---- what there is to pick ----
    ("dashboard.reikocars.named", "%s Dashboard"),
    ("dashboard.reikocars.own", "%s Dashboard"),
    *[("dashboard.reikocars.color." + color.lower(), color) for color in COLORS],
    *named("dashboard.reikocars.finish.", {"vinyl": "Vinyl", "leather": "Leather", "suede": "Suede", "wood": "Wood", "brushed": "Brushed Metal", "turned": "Swirled Metal", "carbon": "Carbon Fiber",
                                           "gloss": "Gloss", "painted": "Body Paint"}),
    *named("dashboard.reikocars.reading.", {"speed": "Speed", "rpm": "Engine Speed", "fuel": "Fuel", "temp": "Engine Heat", "oil": "Oil Pressure", "volts": "Battery", "boost": "Boost", "nitrous": "Nitrous",
                                            "brakes": "Brake Heat", "outside": "Outside Temp", "clock": "Clock", "compass": "Compass", "gear": "Gear", "odometer": "Odometer"}),
    *named("dashboard.reikocars.warning.", {"engine": "Check Engine", "oil": "Low Oil", "battery": "Low Battery", "heat": "Engine Hot", "fuel": "Low Fuel", "brakes": "Brakes", "belts": "Seat Belts",
                                            "door": "Door Open", "tires": "Low Tire", "lights": "Lights On", "left": "Left Signal", "right": "Right Signal", "shift": "Shift Now", "cold": "Ice Outside"}),
    *named("dashboard.reikocars.job.", {"spare": "Spare", "wired": "Wired Switch %s", "horn": "Horn", "hazards": "Hazard Lights", "left": "Left Signal", "right": "Right Signal", "wipers": "Wipers",
                                        "washers": "Washers", "climate": "Heat and AC", "radio": "Radio", "pop_ups": "Pop-Up Headlights", "door": "Door", "top": "Roof", "wing": "Wing", "siren": "Siren",
                                        "valve": "Exhaust Valve", "winch": "Winch", "cruise": "Cruise Control", "hitch": "Hitch", "lock": "Door Locks", "drive_mode": "Drive Mode", "jet": "Jet"}),
    # (for where there's no room for all of it)
    *named("dashboard.reikocars.", {"finish.brushed.short": "Brushed", "finish.turned.short": "Swirled", "finish.carbon.short": "Carbon", "finish.painted.short": "Paint", "reading.rpm.short": "RPM", "reading.oil.short": "Oil",
                                    "reading.outside.short": "Outside", "warning.engine.short": "Engine", "warning.battery.short": "Battery", "job.wired.short": "Wired %s", "job.hazards.short": "Hazards",
                                    "job.pop_ups.short": "Pop-Ups", "job.valve.short": "Exhaust", "job.cruise.short": "Cruise", "job.climate.short": "Heat/AC", "form.stack.short": "Stack", "form.twin.short": "Twin",
                                    "preset.grand_tourer.short": "Tourer", "lean.leaned.short": "Leaned", "kind.lamp.short": "Warning", "kind.speaker.short": "Speaker", "kind.grab.short": "Handle",
                                    "style.dial.0.short": "Chrome", "style.dial.4.short": "Glowing", "style.dial.5.short": "Swirled", "style.half.0.short": "Chrome", "style.half.2.short": "Brass",
                                    "style.lamp.2.short": "Sign Only", "style.vent.2.short": "Upright", "style.panel.2.short": "Pill", "style.panel.3.short": "Screwed"}),
    *named("dashboard.reikocars.form.", {"straight": "Straight", "hooded": "Hooded", "twin": "Twin Hoods", "stack": "Center Stack", "swoop": "Swoop", "wave": "Wave", "slim": "Slim", "cockpit": "Cockpit",
                                         "blocky": "Blocky"}),
    *named("dashboard.reikocars.preset.", {"blank": "Blank", "daily": "Daily", "roadster": "Roadster", "grand_tourer": "Grand Tourer", "track_day": "Track Day", "minimal": "Minimal", "neon": "Neon",
                                           "hot_rod": "Hot Rod", "trail_boss": "Trail Boss", "command": "Command", "candy": "Candy"}),
    *named("dashboard.reikocars.edge.", {"soft": "Curvy", "sharp": "Sharp"}),
    *named("dashboard.reikocars.lean.", {"forward": "Forward", "upright": "Upright", "leaned": "Leaned Back", "laid_back": "Laid Back"}),
    *named("dashboard.reikocars.wrap.", {"straight": "Straight", "curved": "Curved", "cockpit": "To Driver"}),
    *named("dashboard.reikocars.brow.", {"none": "None", "small": "Small", "deep": "Deep"}),
    *hinted("dashboard.reikocars.kind.", [
        ("dial", "Dial", "A round gauge with a needle: speed, fuel, boost, a clock, and more."),
        ("half", "Fan Gauge", "Half a dial, for where it's not very high."),
        ("bar", "Bar Gauge", "A row of lights that fills up. Make it tall and it goes up instead of across."),
        ("figures", "Digits", "The number itself, lit up."),
        ("lamp", "Warning Light", "Comes on when something's wrong, or when it's time to shift."),
        ("switch", "Switch", "Look at it from your seat and right-click. It works a part of the car, or a circuit from the fuse box."),
        ("vent", "Vent", "Spreads what the heater and the AC blow. Have some on both sides. You can shut them."),
        ("screen", "Screen", "A dash screen, built in: map, phone, music, dashcam and backup camera."),
        ("panel", "Panel", "A piece of wood, metal or anything else, to go under other things."),
        ("glovebox", "Glovebox", "Holds nine stacks. Right-click it from your seat."),
        ("words", "Lettering", "A name or a word: painted on, raised, or lit up."),
        ("strip", "Light Strip", "A line of light, as long as you like."),
        ("speaker", "Speaker Grille", "It's for looks: speakers go in on their own."),
        ("grab", "Grab Handle", "Something to hold on to, for looks."),
    ]),
    *listed("dashboard.reikocars.style.dial.", ["Chrome Ring", "Sport", "Brass", "Frameless", "Glowing Ring", "Swirled Face"]),
    *listed("dashboard.reikocars.style.half.", ["Chrome Edge", "Black Edge", "Brass Edge"]),
    *listed("dashboard.reikocars.style.bar.", ["Blocks", "Solid", "Frameless"]),
    *listed("dashboard.reikocars.style.figures.", ["Pixels", "Strokes", "Old Display"]),
    *listed("dashboard.reikocars.style.lamp.", ["Round", "Square", "Just the Sign"]),
    *listed("dashboard.reikocars.style.switch.", ["Rocker", "Toggle", "Button", "Covered", "Knob", "Flat Key"]),
    *listed("dashboard.reikocars.style.vent.", ["Slats", "Round", "Upright Slats", "Grille"]),
    *listed("dashboard.reikocars.style.screen.", ["Framed", "Floating", "Flush", "Tall"]),
    *listed("dashboard.reikocars.style.panel.", ["Square", "Rounded", "Round Ends", "Screwed On"]),
    *listed("dashboard.reikocars.style.glovebox.", ["Square", "Rounded"]),
    *listed("dashboard.reikocars.style.words.", ["Painted", "Raised", "Lit Up"]),
    *listed("dashboard.reikocars.style.strip.", ["Steady", "Breathing"]),
    *listed("dashboard.reikocars.style.speaker.", ["Round", "Slotted"]),
    *listed("dashboard.reikocars.style.grab.", ["Bar", "Strap"]),
    *named("dashboard.reikocars.color_of.", {"dial.a": "Face", "dial.b": "Marks", "dial.c": "Needle", "half.a": "Face", "half.b": "Marks", "half.c": "Needle", "bar.a": "Behind", "bar.b": "Light", "bar.c": "Frame",
                                             "figures.a": "Behind", "figures.b": "Digits", "figures.c": "Frame", "lamp.a": "Rim", "lamp.b": "Light", "switch.a": "Switch", "switch.b": "Light", "switch.c": "Plate",
                                             "vent.a": "Slats", "vent.c": "Frame", "screen.c": "Frame", "panel.a": "Color", "glovebox.a": "Door", "glovebox.c": "Catch", "words.a": "Color", "strip.b": "Light",
                                             "speaker.a": "Rim", "speaker.b": "Mesh", "grab.a": "Grip", "grab.c": "Ends"}),
    ("dashboard.reikocars.trouble.long", "There's too much on it. Take a few things off."),
    ("dashboard.reikocars.trouble.edge", "%s: part of it hangs over the edge"),
    ("dashboard.reikocars.trouble.overlap", "Two things are in each other's way: %s and %s"),
    # ---- the bench's screen ----
    *hinted("gui.reikocars.dash.tab.", [
        ("shape", "Shape", "How high and how low it goes, and how it leans"),
        ("parts", "Parts", "Put gauges, switches, vents and more on it, and move them around"),
        ("look", "Look", "What it's covered in, its colors and its name"),
        ("try", "Try It", "See it move and light up before you make it"),
    ]),
    ("gui.reikocars.dash.undo", "Undo"),
    ("gui.reikocars.dash.one", "Build It"),
    ("gui.reikocars.dash.signed", "Signed by You"),
    ("gui.reikocars.dash.unsigned", "Not Signed"),
    ("gui.reikocars.dash.sign.hint", "Whether it says who made it"),
    ("gui.reikocars.dash.copy", "Copy Code"),
    ("gui.reikocars.dash.copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    ("gui.reikocars.dash.copied", "Copied. Anyone can paste it at a Dashboard Bench."),
    ("gui.reikocars.dash.paste", "Paste Code"),
    ("gui.reikocars.dash.paste.hint", "Puts the dashboard from a code you've copied on the board"),
    ("gui.reikocars.dash.pasted", "There it is"),
    ("gui.reikocars.dash.no_code", "What you copied isn't a code for a dashboard"),
    ("gui.reikocars.dash.again", "Make Another"),
    ("gui.reikocars.dash.back", "Back to Drawing"),
    ("gui.reikocars.dash.leave", "Leave It"),
    ("gui.reikocars.dash.name", "Name"),
    ("gui.reikocars.dash.words", "Says"),
    ("gui.reikocars.dash.own", "Your Own"),
    ("gui.reikocars.dash.size", "%s by %s"),
    ("gui.reikocars.dash.about", "%s: %s"),
    ("gui.reikocars.dash.enough", "%s is the most you can have: %s"),
    *hinted("gui.reikocars.dash.row.", [
        ("preset", "Start", "A finished dashboard to start from. It takes the place of what's on the board."),
        ("form", "Outline", "A shape to start from. Then pull its edges around."),
        ("edge", "Edges", "Whether its edges curve, or go straight from one point to the next"),
        ("lean", "Lean", "How far back its face leans"),
        ("wrap", "Bend", "Straight from door to door, curved around you, or with its middle turned to the driver"),
        ("brow", "Lip", "How far its top sticks out over the gauges"),
        ("top", "Top", "What its top is covered in. Leather and suede are stitched. Body Paint is the color you paint the part."),
        ("face", "Face", "What its face is covered in. Body Paint is the color you paint the part."),
        ("shows", "Shows", "What it shows"),
        ("warns", "For", "What it comes on for"),
        ("does", "Works", "What it works. A wired switch works the circuits you set up at the car's fuse box, just like a switch panel does."),
        ("made_of", "Cover", "What it's made of. Body Paint is the color you paint the part."),
        ("look", "Style", "What it looks like"),
        ("size", "Size", "How big it is. You can also pull its corner, or scroll over it."),
    ]),
    ("gui.reikocars.dash.row.color.hint", "Click the color to see them all"),
    ("gui.reikocars.dash.row.top_color", "Color"),
    ("gui.reikocars.dash.row.face_color", "Color"),
    ("gui.reikocars.dash.row.thread", "Stitches"),
    *hinted("gui.reikocars.dash.do.", [
        ("double", "Copy", "Another one just like it, beside it"),
        ("mirror", "Mirror", "Another one in the same place on the other side"),
        ("delete", "Delete", "Takes it off. So does a right-click on it, or the Delete key."),
        ("front", "Up/Down", "Puts it over the others, or back under them"),
        ("over", "Flip", "Swaps left and right, with everything on it"),
        ("even", "Even Out", "Makes the right side the same shape as the left"),
        ("clear", "Clear Off", "Takes everything off it"),
        ("surprise", "Surprise", "Picks colors that go together"),
    ]),
    ("gui.reikocars.dash.shape.hint", "Pull the edges up and down, or draw along them"),
    ("gui.reikocars.dash.parts.hint", "Click a part below to put it on, or drag it to where you want it"),
    ("gui.reikocars.dash.try.hint", "Drag to turn it around. Click its switches, vents and glovebox."),
    ("gui.reikocars.dash.try.about", "Hold down the gas, or the space bar, and watch the gauges. This is just how it moves and lights up in a car."),
    ("gui.reikocars.dash.try.gas", "Hold for Gas"),
    ("gui.reikocars.dash.try.gas.hint", "Revs it up and drives off. The space bar does it too."),
    ("gui.reikocars.dash.try.on", "Turn the Key On"),
    ("gui.reikocars.dash.try.off", "Turn the Key Off"),
    ("gui.reikocars.dash.try.key.hint", "With the key off, nothing lights up"),
    ("gui.reikocars.dash.try.is_on", "%s: on"),
    ("gui.reikocars.dash.try.is_off", "%s: off"),
    ("gui.reikocars.dash.try.is_open", "%s: open"),
    ("gui.reikocars.dash.try.is_shut", "%s: shut"),
    # ---- making one ----
    ("gui.reikocars.dash.cut.start", "Hold the mouse button down on the ring, and follow it along the line with the saw."),
    ("gui.reikocars.dash.cut.hold", "Keep the button down to cut!"),
    ("gui.reikocars.dash.cut.off", "Back to the line!"),
    ("gui.reikocars.dash.cut.good", "Nice and steady."),
    ("gui.reikocars.dash.wire.hint", "Drag every plug to the socket it matches: same color, same stripe, same number of pins."),
    ("gui.reikocars.dash.wire.spark", "That's the wrong one! Look at the stripe and the pins."),
    ("gui.reikocars.dash.wire.done", "All wired up."),
    ("gui.reikocars.dash.verdict.good", "A clean cut all the way around, and every wire where it belongs."),
    ("gui.reikocars.dash.verdict.shaky", "The cut's a bit wobbly in places."),
    ("gui.reikocars.dash.verdict.off", "The saw was off the line a lot of the way."),
    ("gui.reikocars.dash.verdict.gaps", "The saw stopped too often, and it shows."),
    ("gui.reikocars.dash.verdict.sparks", "A few plugs went in the wrong sockets first, and it burned a little."),
    ("gui.reikocars.dash.then", "Put it in a custom car, where any other dashboard goes. Body Paint takes any color you paint it."),
    # ---- JEI ----
    ("jei.reikocars.about.dash_bench", "Draw a dashboard of your own: its shape, and every gauge, switch, vent and screen on it. Try it out on the screen, then saw it out and wire it up by hand: how well you do that decides how good it is."),
    ("jei.reikocars.about.dash_handmade", "A dashboard of somebody's own design, from a Dashboard Bench. Its gauges show what the car's really doing, and you work its switches, vents and glovebox by looking at them from your seat and right-clicking."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from dash import SOUNDS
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
    "dash_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "L": {"tag": "c:leathers"}, "R": {"tag": "c:dusts/redstone"}, "G": {"tag": "c:glass_blocks"},
                    "C": {"item": "minecraft:crafting_table"}}, ["GLR", "IRI", "PCP"]),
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
