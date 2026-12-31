"""Everything about speaker boxes of people's own that isn't code or a shape: words, the Speaker Bench's recipe, what it drops and its block states:
python3 tools/speaker/assets.py

The bench's shape is in tools/models/speakerbench.py, the noises in tools/sounds/speaker.py and the part in tools/custom/partslist.py. (What a box itself looks like is made by the
game: speaker/BoxShapes.java and speaker/BoxPaint.java.)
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


BOX = "speaker.reikocars."
SCREEN = "gui.reikocars.speaker."

WORDS = [
    ("block.reikocars.speaker_bench", "Speaker Bench"),
    ("container.reikocars.speaker_bench", "Speaker Bench"),
    ("part_stat.reikocars.box_size", "%s x %s x %s cm"),
    ("part_stat.reikocars.box_speakers", "%s x %s, %s"),
    ("part_stat.reikocars.box_kind.0", "Sealed"),
    ("part_stat.reikocars.box_kind.1", "Ported, tuned to %s Hz"),
    ("part_stat.reikocars.box_kind.2", "Bandpass, tuned to %s Hz"),
    ("part_stat.reikocars.box_sounds", "Sounds %s"),
    ("custom.reikocars.box_too_big", "%s (%s x %s x %s cm) doesn't fit in this trunk. Try it on at a Speaker Bench"),
    # ---- what they're called ----
    (BOX + "named", "%s Speaker Box"),
    (BOX + "own", "%s Speaker Box"),
    *named(BOX + "preset.", {
        "everyday": "Everyday", "tight_fit": "Tight Fit", "daily_thunder": "Daily Thunder", "long_note": "Long Note", "glass_house": "Glass House", "wall_of_tens": "Wall of Tens",
        "big_eighteen": "Big Eighteen", "party_piece": "Party Piece", "old_oak": "Old Oak", "one_loud_thing": "One Loud Thing"}),
    # ---- what they're made of ----
    *hinted(BOX + "wood.", [
        ("pressed", "Pressed Board", "Sawdust and glue. Heavy and cheap, and as good for this as anything."),
        ("birch", "Birch Plywood", "Lighter than pressed board, and stiffer."),
        ("oak", "Oak", "Hard and heavy, and it looks good bare."),
        ("walnut", "Walnut", "Dark, and too pretty to cover up."),
        ("mahogany", "Mahogany", "Red, light, and stiff enough."),
        ("cherry", "Cherry", "Pink, and as light as wood gets here."),
        ("bamboo", "Bamboo", "Strips glued side by side. The stiffest there is that grows."),
        ("crimson", "Crimson Wood", "From somewhere hot. Heavy."),
        ("warped", "Warped Wood", "It's straight. That's only its name."),
        ("aluminum", "Aluminum", "Hardly gives at all, and weighs a lot."),
        ("acrylic", "Clear Acrylic", "You can see right in. It gives more than wood does, so use thick sheets or braces."),
    ]),
    *hinted(BOX + "model.", [
        ("0", "Bargain Bin", "Needs a big box, can't take much power, and is loud for what it gets."),
        ("1", "Street", "Good at everything, best at nothing."),
        ("2", "Long Throw", "Its cone goes a long way in and out. Plays the lowest notes, and isn't very loud for its power."),
        ("3", "Competition", "A magnet as big as a cake. Takes all the power you have, and happily works in a small box."),
    ]),
    (BOX + "centimeters", "%s cm"),
    (BOX + "millimeters", "%s mm"),
    (BOX + "inches", "%s inch"),
    (BOX + "percent", "%s%%"),
    # ---- what there is to pick ----
    (BOX + "slant.none", "Straight"),
    (BOX + "emblem.none", "None"),
    *hinted(BOX + "kind.", [
        ("0", "Sealed", "No holes at all. Smooth, tight and small, but not the loudest."),
        ("1", "Ported", "A port sings along at one note, and makes everything near it louder. Below that, it drops off fast."),
        ("2", "Bandpass", "The speakers are inside, and all you hear is what comes out of the port. Very loud for a few notes, quiet for the rest."),
    ]),
    *listed(BOX + "up.", ["Back", "Up"]),
    *listed(BOX + "braces.", ["None", "One", "Two", "Three"]),
    *listed(BOX + "stuffing.", ["None", "A Little", "Some", "Full"]),
    *listed(BOX + "cone.", ["Paper", "Plastic", "Woven", "Carbon Fiber", "Metal"]),
    *listed(BOX + "cap.", ["Dome", "Flat", "Bullet"]),
    *listed(BOX + "tweeters.", ["None", "Two", "Four"]),
    *listed(BOX + "slot.", ["Round", "Slot"]),
    *listed(BOX + "cover.", ["Bare", "Carpet", "Vinyl", "Quilted", "Gloss Paint", "Tread Plate"]),
    *listed(BOX + "corners.", ["None", "Metal Caps", "Edged", "Studs"]),
    *listed(BOX + "grille.", ["None", "Mesh", "Bars", "Waffle"]),
    *listed(BOX + "light.", ["None", "Rings", "Edges", "Inside"]),
    *named(BOX + "sounds.", {
        "one_note": "one-note", "punchy": "punchy", "boomy": "boomy", "deep": "deep", "dry": "dry", "tight": "tight", "thin": "thin", "loud": "loud", "full": "full"}),
    # ---- the bench's screen ----
    *named(SCREEN, {
        "tab.box": "Box", "tab.trunk": "Trunk", "tab.sound": "Sound", "page.box": "Shape", "page.speakers": "Cones", "page.air": "Tune", "page.looks": "Looks",
        "make": "Build It", "signed": "Signed", "unsigned": "Not Signed", "sign.hint": "Whether it says who built it",
        "copy": "Copy", "copy.hint": "Copies this design as a code, to keep or to send to a friend", "copied": "Copied. Send it to a friend, or keep it",
        "paste": "Paste", "pasted": "There it is", "no_code": "What you copied isn't a code for one of these",
        "again": "Build Another", "back": "Back to Drawing", "leave": "Leave It", "skip": "Good Enough", "skip.hint": "Go on to the next step with this one as it is",
        "right": "That's the Note", "right.hint": "Stop trimming and glue the port in as it is now",
        "undo": "Undo", "undo.hint": "Takes back the last change (Ctrl+Z)",
        "look": "Look", "look.hint": "Look from another side. You can also drag to turn it, and scroll to get closer",
        "fit": "Fit It", "fit.hint": "Makes it as big as this trunk has room for, with an amplifier next to it",
        "hear": "Hear It", "hear.hint": "Plays some bass through it, with one long note at the end that slides all the way down", "stop": "Stop",
        "own": "Your Own", "preset.hint": "Ready-made ones to start from",
        "name": "Name", "name.hint": "What to call it. Leave it empty and it's called after what it's made of",
        "percent": "%s%%", "hertz": "%s Hz", "carried": "You have %s, it takes %s",
        "round": "%s cm", "slot": "%s x %s cm",
        "tidy": "Tidy Up", "tidy.hint": "Puts everything where it fits best again",
        "thing.cone": "Drag to move this speaker", "thing.port": "Drag to move this port", "thing.tweeter": "Drag to move this tweeter", "thing.letters": "Drag to move the letters",
        "figures.size": "%s x %s x %s cm, %s kg", "figures.sealed": "%s liters of air, takes %s W", "figures.tuned": "Tuned to %s Hz, takes %s W",
        "trunk.frame": "%s, %s", "trunk.seats": "Seats", "trunk.back": "Back", "trunk.behind": "From Behind", "trunk.next": "Another trunk. Cars near the bench come first",
        "trunk.corner": "Drag to make it bigger or smaller",
        "trunk.fits.yes": "It fits, amp and all", "trunk.fits.no": "Too big for this trunk", "trunk.fits.no_amplifier": "It fits, but there's no room for an amp",
        "trunk.done": "As big as this trunk will take", "trunk.smaller": "It fits, with smaller speakers", "trunk.already": "It's already as big as it'll go", "trunk.nothing": "There's no room for one in here",
        "curve.mark": "Drag to tune the port to another note", "curve.music": "music", "curve.sounds": "Sounds %s", "curve.wind": "Wind in the port", "curve.rattle": "The sides rattle",
        "curve.bottoms": "No more than %s W",
        "tune.hertz": "%s Hz, should be %s Hz", "tune.listening": "..."}),
    *named(SCREEN + "wrong.", {
        "cone_edge": "A speaker is over the edge. Use a smaller one, or a bigger box", "edge": "Something is over the edge",
        "cone_close": "The speakers don't have enough room next to each other", "close": "Two things are in the same place",
        "shallow": "Not deep enough for these speakers", "port_long": "There's no room for a port this long", "cramped": "There's not enough air in it for these speakers"}),
    *hinted(SCREEN + "row.", [
        ("wide", "Width", "How wide it is. Hold Shift for bigger steps"),
        ("tall", "Height", "How tall it is. Hold Shift for bigger steps"),
        ("deep", "Depth", "How deep it is at the bottom. Hold Shift for bigger steps"),
        ("slant", "Leans", "How much less deep it is at the top, to go against a back seat"),
        ("up", "Faces", "Which way the speakers look: out of the trunk, or up"),
        ("wood", "Made Of", "What it's built of. Stiffer is better, and bare wood shows"),
        ("wall", "Thickness", "How thick the boards are. Thin ones give, and rattle"),
        ("braces", "Braces", "Struts inside that keep big sides from shaking"),
        ("cones", "Speakers", "How many there are"),
        ("size", "Size", "How big each one is. Big ones move more air, and need more of it behind them"),
        ("model", "Kind", "How they're made"),
        ("cone", "Cone", "What the cone is made of. It's all for looks"),
        ("cone_color", "Color", "The color of the cone"),
        ("surround", "Surround", "The color of the soft edge around the cone"),
        ("ring", "Ring", "The color of the ring that holds it in"),
        ("cap", "Cap", "What's in the middle of the cone"),
        ("cap_color", "Cap Color", "The color of what's in the middle"),
        ("emblem", "Emblem", "A picture on the cap"),
        ("grille", "Grille", "What's in front of the speakers"),
        ("tweeters", "Tweeters", "Little speakers for the rest of the music. They work even without other speakers in the car"),
        ("kind", "Box", "What happens to the air behind the speakers"),
        ("split", "Behind", "How much of the box is behind the speakers. The rest is in front of them"),
        ("ports", "Ports", "How many there are"),
        ("slot", "Shape", "Round pipes, or flat slots"),
        ("port_wide", "Opening", "How big each port is. If it's too small, you hear the wind in it"),
        ("port_long", "Length", "How long each port is. A longer one sings a lower note"),
        ("port_color", "Color", "The color of the ports"),
        ("stuffing", "Stuffing", "Wool inside. The box acts a little bigger than it is"),
        ("cover", "Cover", "What the outside is covered in"),
        ("color", "Color", "The color of the cover"),
        ("corners", "Corners", "What keeps the edges from getting knocked"),
        ("corner_color", "Color", "The color of the corners"),
        ("letters", "Letters", "Up to six letters or numbers"),
        ("ink", "Ink", "The color of the letters"),
        ("light", "Light", "Where it lights up. It dances with the bass"),
        ("light_color", "Color", "The color of the light"),
    ]),
    (SCREEN + "row.light.shut", "You can't see inside this one, so the rings light up instead. Clear acrylic or a port lets the light out"),
    # ---- building it ----
    *named(SCREEN + "stage.", {
        "saw": "Cut the hole", "saw_first": "Cut the speaker hole", "saw_second": "Cut the port hole", "glue": "Glue the back", "screws": "Screw it shut", "tune": "Tune the port",
        "leaks": "Find the leaks"}),
    *named(SCREEN + "say.", {
        "saw": "Put the blade on the line, hold, and lead the saw around it",
        "saw_slot": "Now the slot for the port. Take the corners slowly",
        "sawing": "Hold to go on, from anywhere on the line",
        "sawing_good": "Right on the line. Keep going",
        "saw_out_bad": "You're outside the line",
        "saw_in_bad": "You're inside the line",
        "force_bad": "Too fast: the saw can't keep up, and it wanders",
        "glue": "Hold, and run a bead of glue along the edge, all the way around",
        "gluing": "Keep going, all the way around",
        "gluing_good": "That's a nice even bead",
        "thin_more": "It's thin in places. Go over those again, or slower",
        "thick_bad": "That's too much: it's running",
        "drip_bad": "That's not the edge. It's dripping",
        "screws": "Put the drill on a hole, and hold until the screw is flush with the board",
        "driving": "Keep holding. Watch the green line",
        "flush_good": "Flush. Let go!",
        "proud_more": "That one's sticking out. Give it a bit more",
        "sunk_bad": "That one went in too deep",
        "strip_bad": "Stripped. That one won't hold anything now",
        "tune": "The port is too long, so its note is too low. Hold to trim it: the higher your hand, the faster",
        "tuning": "Stop now and then to listen",
        "listen": "Listening...",
        "close_more": "Close. Keep your hand low, and trim a little at a time",
        "right_good": "The two notes are the same. That's it!",
        "sharp_bad": "Too short: its note is too high now, and there's no putting any back",
        "leaks": "Move the smoke along the joint. Where it blows away, air is getting out",
        "breeze_more": "There's a draft around here somewhere",
        "leak_more": "Right about here. Click to seal it",
        "stopped_good": "Sealed. On to the next one"}),
    *named(SCREEN + "verdict.", {
        "good": "Tight, square, and it doesn't rattle.",
        "ragged": "The holes weren't cut on the line.",
        "forced": "The saw was pushed too hard.",
        "gaps": "There wasn't enough glue in places.",
        "messy": "There's glue everywhere.",
        "crooked": "Some screws missed their holes.",
        "proud": "Some screws are still sticking out.",
        "stripped": "Some screws were driven too far.",
        "flat": "The port is too long, so its note is too low.",
        "sharp": "The port was cut too short, so its note is too high.",
        "leaky": "It still leaks.",
        "smeared": "Sealer went where there wasn't any leak.",
        "unfinished": "It was never finished."}),
    (SCREEN + "then", "It goes in a custom car's trunk, like any subwoofer. Give it an amplifier and a radio."),
    # ---- JEI ----
    ("jei.reikocars.about.speaker_bench", "Design a speaker box to fit your trunk: how big it is, what it's built of, how many speakers it has, and how its port is tuned. Try it in the trunk of any car nearby, and hear "
     "it before you build it. Then saw, glue, screw and tune it by hand: how well you do that is how good it turns out. Designs can be copied as codes for your friends."),
    ("jei.reikocars.about.sub_handmade", "A subwoofer of somebody's own design, from a Speaker Bench. It takes up as much of the trunk as it's big, and plays the way it's tuned: low and long, loud at one note, or tight "
     "and even. It needs an amplifier, like any subwoofer."),
    # ---- finished cars ----
    ("plan.reikocars.idea.trunk_show", "Trunk Show"),
    ("plan.reikocars.idea.sub_urban", "Sub Urban"),
    ("plan.reikocars.idea.parlor_music", "Parlor Music"),
    ("plan.reikocars.idea.mind_the_windows", "Mind the Windows"),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from speaker import SOUNDS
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
    "speaker_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "W": {"tag": "minecraft:wool"}, "R": {"tag": "c:dusts/redstone"}, "G": {"tag": "c:gears/iron"},
                       "N": {"item": "minecraft:note_block"}, "C": {"item": "minecraft:crafting_table"}}, ["WNG", "IRI", "PCP"]),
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
