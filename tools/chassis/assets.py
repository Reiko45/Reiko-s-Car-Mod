"""Everything about frames of people's own design that isn't code or a shape: words, recipes, what the Frame Table drops, its block states, and
the pictures of the tubes: python3 tools/chassis/assets.py [folder for a look]

The table's shape is in tools/models/frametable.py. The frames themselves are made as the game runs (chassis/FrameShape.java).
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

WORDS = [
    ("block.reikocars.frame_table", "Frame Table"),
    ("container.reikocars.frame_table", "Frame Table"),
    ("item.reikocars.steel_tube", "Steel Tube"),
    ("item.reikocars.chromoly_tube", "Chromoly Tube"),
    ("item.reikocars.alloy_tube", "Alloy Tube"),
    ("jei.reikocars.about.frame_table", "Where you design a custom car's frame yourself, tube by tube, for a body with whatever nose, cabin, tail and size you like. It does motorcycles too: pick Bike on the Body page. It's tested as you draw: how stiff it is, how much it "
     "takes, and what's still not held up.\n\nCutting the tubes gives you the frame, tacked together. Set it down and weld every joint with a Welder. A bare frame of your own can go back on the table, and so can a "
     "blueprint of a car on one."),
    # What a frame's called and what there is to say about it.
    ("chassis.reikocars.frame", "Custom Frame"),
    ("chassis.reikocars.car", "Custom Car"),
    ("chassis.reikocars.short", "Custom"),
    ("chassis.reikocars.weld_it", "Set it down and weld its joints with a Welder"),
    ("chassis.reikocars.line.tube", "%s blocks of %s tube, %s kg"),
    ("chassis.reikocars.line.stiff", "Takes %s Nm to twist it by a degree: %s"),
    ("chassis.reikocars.line.guard", "In a crash: %s"),
    ("chassis.reikocars.stiff.floppy", "floppy"),
    ("chassis.reikocars.stiff.soft", "soft"),
    ("chassis.reikocars.stiff.fair", "firm"),
    ("chassis.reikocars.stiff.stiff", "stiff"),
    ("chassis.reikocars.stiff.very_stiff", "very stiff"),
    ("chassis.reikocars.guard.none", "nothing round you"),
    ("chassis.reikocars.guard.some", "something round you"),
    ("chassis.reikocars.guard.good", "well guarded"),
    ("chassis.reikocars.guard.full", "a full cage"),
    ("chassis.reikocars.gauge.thin", "Thin"),
    ("chassis.reikocars.gauge.standard", "Standard"),
    ("chassis.reikocars.gauge.heavy", "Heavy"),
    ("chassis.reikocars.gauge.box", "Square"),
    ("chassis.reikocars.metal.steel", "Steel"),
    ("chassis.reikocars.metal.chromoly", "Chromoly"),
    ("chassis.reikocars.metal.alloy", "Alloy"),
    ("chassis.reikocars.size.dash", "Hood"),
    ("chassis.reikocars.size.overhang", "Nose"),
    ("chassis.reikocars.size.cabin", "Cabin"),
    ("chassis.reikocars.size.back", "Behind the cabin"),
    ("chassis.reikocars.size.tail", "Tail"),
    ("chassis.reikocars.size.width", "Width"),
    ("chassis.reikocars.size.belt", "Side height"),
    ("chassis.reikocars.size.glass", "Window height"),
    ("chassis.reikocars.size.front_track", "Front wheels out"),
    ("chassis.reikocars.size.rear_track", "Back wheels out"),
    ("chassis.reikocars.size.ride", "Ride height"),
    ("chassis.reikocars.size.front_wheel", "Front wheels"),
    ("chassis.reikocars.size.rear_wheel", "Back wheels"),
    ("chassis.reikocars.template.ladder", "Ladder"),
    ("chassis.reikocars.template.perimeter", "Perimeter"),
    ("chassis.reikocars.template.backbone", "Backbone"),
    ("chassis.reikocars.template.space", "Space"),
    ("chassis.reikocars.template.caged", "Full Cage"),
    ("chassis.reikocars.template.blank", "Blank"),
    ("chassis.reikocars.mount.front_spring", "Front spring"),
    ("chassis.reikocars.mount.rear_spring", "Back spring"),
    ("chassis.reikocars.mount.front_arm", "Front wheel arms"),
    ("chassis.reikocars.mount.rear_arm", "Back wheel arms"),
    ("chassis.reikocars.mount.engine", "Engine"),
    ("chassis.reikocars.mount.seat", "Seat"),
    ("chassis.reikocars.mount.radiator", "Radiator"),
    ("chassis.reikocars.fault.empty", "There's nothing to it yet"),
    ("chassis.reikocars.fault.loose", "A joint isn't joined to the rest"),
    ("chassis.reikocars.fault.halves", "Nothing joins its left side to its right"),
    ("chassis.reikocars.fault.mount", "%s: no tube near enough to hold it"),
    ("chassis.reikocars.fault.somebody", "A tube goes through somebody's seat"),
    ("chassis.reikocars.fault.engine", "A tube goes through the engine"),
    ("chassis.reikocars.fault.wheel", "A tube's in the way of a wheel"),
    ("chassis.reikocars.fault.weak", "A big bump would bend it here"),
    ("chassis.reikocars.fault.floppy", "It twists too easily: it won't corner well"),
    # Welding one.
    ("custom.reikocars.weld.line.own", "Own frame: %s"),
    ("custom.reikocars.weld.line.tacked", "Joints still to weld: %s"),
    ("custom.reikocars.weld.joints_left", "%s. Joints still to weld: %s"),
    ("custom.reikocars.weld.closed_joints", "The frame's welded up. All in all: %s"),
    ("custom.reikocars.weld.joints_first", "Weld up the rest of its joints first"),
    ("custom.reikocars.weld.joints_to_do", "The frame's only tacked together. Weld its joints first: %s to go"),
    ("custom.reikocars.weld.bit.joints", "Frame joint"),
    ("custom.reikocars.tube_in_the_way", "The %s won't fit: a tube of the frame's in the way"),
    ("custom.reikocars.problem.joints_tacked", "The frame's only tacked together. Joints to weld: %s"),
    # The screen.
    ("gui.reikocars.frame_table.name", "Name it"),
    ("gui.reikocars.frame_table.page.tubes", "Tubes"),
    ("gui.reikocars.frame_table.page.body", "Body"),
    ("gui.reikocars.frame_table.page.sizes", "Sizes"),
    ("gui.reikocars.frame_table.page.test", "Test"),
    ("gui.reikocars.frame_table.view.side", "Side"),
    ("gui.reikocars.frame_table.view.top", "Top"),
    ("gui.reikocars.frame_table.view.front", "Front"),
    ("gui.reikocars.frame_table.view.free", "3D"),
    ("gui.reikocars.frame_table.undo", "<<"),
    ("gui.reikocars.frame_table.undo.hint", "Undo (Ctrl+Z)"),
    ("gui.reikocars.frame_table.redo", ">>"),
    ("gui.reikocars.frame_table.redo.hint", "Do it again (Ctrl+Y)"),
    ("gui.reikocars.frame_table.copy", "Copy"),
    ("gui.reikocars.frame_table.copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    ("gui.reikocars.frame_table.paste", "Paste"),
    ("gui.reikocars.frame_table.paste.hint", "Draws up a design from a code you've copied. The code of a blueprint of a car on its own frame does too"),
    ("gui.reikocars.frame_table.no_code", "What you copied isn't a frame's code"),
    ("gui.reikocars.frame_table.cut_it", "Cut the Tubes"),
    ("gui.reikocars.frame_table.done", "Tacked together. Set it down and weld it"),
    ("gui.reikocars.frame_table.needs", "It takes %s of these: %s"),
    ("gui.reikocars.frame_table.not_sound", "Something's still wrong with it. The Test page says what"),
    ("gui.reikocars.frame_table.full", "There's no room for any more"),
    ("gui.reikocars.frame_table.tool.move", "Drag a joint or a tube. Shift: finer steps"),
    ("gui.reikocars.frame_table.tool.move.hint", "Move: drag a joint, or a whole tube. Shift goes in finer steps, Delete takes out what's picked. Let go of a joint on another and they're one. Drag the background to turn or push the view, scroll to zoom"),
    ("gui.reikocars.frame_table.tool.tube", "Click where a tube starts"),
    ("gui.reikocars.frame_table.tool.tube.to", "Click where it ends. Right-click: stop"),
    ("gui.reikocars.frame_table.tool.tube.hint", "Tube: click where it starts and where it ends, on a joint, along another tube or on empty paper. It goes on from there until you right-click. From the side, clicking the same joint twice runs a tube straight across to the other side"),
    ("gui.reikocars.frame_table.tool.thicken", "Click a tube to make it as thick as picked"),
    ("gui.reikocars.frame_table.tool.thicken.hint", "Thickness: click a tube to make it as thick as is picked on the Tubes page"),
    ("gui.reikocars.frame_table.tool.cut", "Click a tube or a joint to take it out"),
    ("gui.reikocars.frame_table.tool.cut.hint", "Cut: click a tube to take it out, or a joint to take out everything that goes to it"),
    ("gui.reikocars.frame_table.at", "Joint: %s out, %s up, %s back"),
    ("gui.reikocars.frame_table.tube", "%s tube, %s blocks long"),
    ("gui.reikocars.frame_table.mount.held", "%s: held"),
    ("gui.reikocars.frame_table.mount.loose", "%s: needs a tube near here to hold it"),
    ("gui.reikocars.frame_table.behind.hint", "What's behind the frame: all that goes on it, only its works, or nothing"),
    ("gui.reikocars.frame_table.behind.car", "The car"),
    ("gui.reikocars.frame_table.behind.works", "Its works"),
    ("gui.reikocars.frame_table.behind.nothing", "Nothing"),
    ("gui.reikocars.frame_table.row.template", "Start"),
    ("gui.reikocars.frame_table.row.template.hint", "Something to start from, laid out for the body you've picked. Ladder: two rails and rungs. Perimeter: rails round the outside. Backbone: one spine down the middle. Space: thin tubes in triangles. Full Cage: the same, and over your head. For a motorcycle: one loop round the engine or two, a thick spine it hangs from, short tubes in triangles, or two great beams"),
    ("gui.reikocars.frame_table.lay_out", "Lay It Out"),
    ("gui.reikocars.frame_table.lay_out.hint", "Draws that kind of frame in place of what's here. Undo brings yours back"),
    ("gui.reikocars.frame_table.wipe", "Start Clean"),
    ("gui.reikocars.frame_table.wipe.hint", "Takes every tube out, for a frame that's all yours"),
    ("gui.reikocars.frame_table.row.gauge", "Tube"),
    ("gui.reikocars.frame_table.row.gauge.hint", "How thick the next tube is, or the one that's picked. Thick ones are stiffer, and heavier"),
    ("gui.reikocars.frame_table.row.metal", "Metal"),
    ("gui.reikocars.frame_table.row.metal.hint", "Steel does for most things. Chromoly is as stiff, and takes twice as much before it bends. Alloy weighs a third, and bends three times as easily"),
    ("gui.reikocars.frame_table.row.finish", "Finish"),
    ("gui.reikocars.frame_table.row.finish.hint", "Bare metal with its welds showing, the car's own paint, or powder coat in any dye's color, once it's welded"),
    ("gui.reikocars.frame_table.finish.bare", "Bare"),
    ("gui.reikocars.frame_table.finish.car", "Car's"),
    ("gui.reikocars.frame_table.row.nose", "Nose"),
    ("gui.reikocars.frame_table.row.nose.hint", "Whose hood and fenders it has"),
    ("gui.reikocars.frame_table.row.cabin", "Cabin"),
    ("gui.reikocars.frame_table.row.cabin.hint", "Whose doors and roof it has, and how many it seats"),
    ("gui.reikocars.frame_table.row.tail", "Tail"),
    ("gui.reikocars.frame_table.row.tail.hint", "What's behind the cabin: a trunk, a hatch, a bed or a box"),
    ("gui.reikocars.frame_table.row.engine", "Engine"),
    ("gui.reikocars.frame_table.row.engine.hint", "Whether the engine's in front or at the back"),
    ("gui.reikocars.frame_table.engine.front", "In Front"),
    ("gui.reikocars.frame_table.engine.rear", "Behind"),
    ("gui.reikocars.frame_table.row.behind", "Show"),
    ("gui.reikocars.frame_table.row.behind.hint", "What's drawn behind the frame"),
    ("gui.reikocars.frame_table.body.about", "The body's panels are made to meet wherever these do. Its sizes are on the next page, and the tubes come along."),
    ("gui.reikocars.frame_table.ordinary", "Ordinary"),
    ("gui.reikocars.frame_table.ordinary.hint", "Puts every size back to what it'd be"),
    ("gui.reikocars.frame_table.surprise", "Surprise"),
    ("gui.reikocars.frame_table.surprise.hint", "Something nobody's seen before, on a frame that carries it"),
    ("gui.reikocars.frame_table.facts", "%s joints, %s tubes, %s blocks of it"),
    ("gui.reikocars.frame_table.weight", "%s kg, %s"),
    ("gui.reikocars.frame_table.sound", "It'll hold. Cut the tubes when you like it"),
    ("gui.reikocars.frame_table.bar.stiffness", "Stiffness"),
    ("gui.reikocars.frame_table.bar.strength", "Strength"),
    ("gui.reikocars.frame_table.bar.guard", "Crash guard"),
    ("gui.reikocars.frame_table.bar.light", "Lightness"),
    ("custom.reikocars.weld.tacked", "Only tacked"),
    ("gui.reikocars.frame_table.sag", "Sags %s mm, loaded up"),
    ("gui.reikocars.frame_table.twist", "Twist It"),
    ("gui.reikocars.frame_table.twist.hint", "One wheel up on a curb and one down in a dip: how much it gives, shown larger than it is"),
    ("gui.reikocars.frame_table.load", "Bump It"),
    ("gui.reikocars.frame_table.load.hint", "Loaded up and over a big bump: which tubes carry it, and how it bends, shown larger than it is"),
    ("gui.reikocars.frame_table.stop", "Stop"),
    # Motorcycles.
    ("custom.reikocars.weld.name.chopper_frame", "Chopper"),
    ("custom.reikocars.weld.name.bobber_frame", "Bobber"),
    ("custom.reikocars.weld.name.tourer_frame", "Tourer"),
    ("custom.reikocars.weld.name.superbike_frame", "Superbike"),
    ("custom.reikocars.weld.name.cafe_frame", "Café"),
    ("custom.reikocars.weld.name.motocross_frame", "Dirt Bike"),
    ("custom.reikocars.weld.name.adventure_frame", "Adventure"),
    ("custom.reikocars.weld.name.mini_bike_frame", "Mini Bike"),
    ("chassis.reikocars.bike_frame", "Custom Motorcycle Frame"),
    ("chassis.reikocars.bike", "Custom Motorcycle"),
    ("chassis.reikocars.stance.rake", "Fork's lean"),
    ("chassis.reikocars.stance.rake.hint", "How far the fork leans back. More of it looks long and low, and keeps the bike going straight; less turns quickly"),
    ("chassis.reikocars.stance.head", "Steering head up"),
    ("chassis.reikocars.stance.head.hint", "How high up the fork meets the frame. Higher makes for a longer fork"),
    ("chassis.reikocars.stance.reach", "Steering head out"),
    ("chassis.reikocars.stance.reach.hint", "How far ahead of the engine the fork is: room for a longer tank, and a longer bike"),
    ("chassis.reikocars.stance.engine", "Engine height"),
    ("chassis.reikocars.stance.engine.hint", "How far off the ground the engine hangs"),
    ("chassis.reikocars.stance.seat", "Seat height"),
    ("chassis.reikocars.stance.seat.hint", "How high up you sit"),
    ("chassis.reikocars.stance.perch", "Seat back"),
    ("chassis.reikocars.stance.perch.hint", "How far back you sit, and how long the tank ahead of you is"),
    ("chassis.reikocars.stance.bench", "Seat length"),
    ("chassis.reikocars.stance.bench.hint", "How long the seat is. Two can sit on a long one"),
    ("chassis.reikocars.stance.swing", "Back wheel out"),
    ("chassis.reikocars.stance.swing.hint", "How far behind the engine the back wheel is. A long bike is steady, and slow to turn"),
    ("chassis.reikocars.stance.room", "Engine room"),
    ("chassis.reikocars.stance.front_wheel", "Front wheel"),
    ("chassis.reikocars.stance.rear_wheel", "Back wheel"),
    ("chassis.reikocars.stance.rigid", "Back end"),
    ("chassis.reikocars.template.single", "Loop"),
    ("chassis.reikocars.template.double", "Cradle"),
    ("chassis.reikocars.template.spine", "Spine"),
    ("chassis.reikocars.template.trellis", "Trellis"),
    ("chassis.reikocars.template.spars", "Twin Beam"),
    ("chassis.reikocars.mount.head_low", "Bottom of the steering head"),
    ("chassis.reikocars.mount.head_top", "Top of the steering head"),
    ("chassis.reikocars.mount.engine_front", "Front of the engine"),
    ("chassis.reikocars.mount.engine_back", "Back of the engine"),
    ("chassis.reikocars.mount.saddle_front", "Front of the seat"),
    ("chassis.reikocars.mount.saddle_back", "Back of the seat"),
    ("chassis.reikocars.mount.axle", "Back axle"),
    ("chassis.reikocars.mount.pivot", "Swingarm"),
    ("chassis.reikocars.mount.shock", "Back spring"),
    ("chassis.reikocars.fault.rider", "A tube goes through whoever's riding it"),
    ("chassis.reikocars.fault.tank", "A tube goes through the tank"),
    ("chassis.reikocars.fault.fork", "A tube's in the way of the fork when it turns"),
    ("chassis.reikocars.line.trail", "%s cm of trail, its fork leaning %s\u00b0: %s"),
    ("chassis.reikocars.steers.twitchy", "twitchy"),
    ("chassis.reikocars.steers.quick", "quick"),
    ("chassis.reikocars.steers.even", "even"),
    ("chassis.reikocars.steers.steady", "steady"),
    ("chassis.reikocars.steers.lazy", "lazy"),
    ("gui.reikocars.frame_table.row.kind", "Kind"),
    ("gui.reikocars.frame_table.row.kind.hint", "Whether it's a frame for a car or for a motorcycle. What you've drawn of the other is still there when you change back"),
    ("gui.reikocars.frame_table.kind.car", "Car"),
    ("gui.reikocars.frame_table.kind.bike", "Bike"),
    ("gui.reikocars.frame_table.row.style", "Style"),
    ("gui.reikocars.frame_table.row.style.hint", "The sort of motorcycle to start from. Every bit of it can be moved on the next page"),
    ("gui.reikocars.frame_table.row.front_wheel", "Front"),
    ("gui.reikocars.frame_table.row.front_wheel.hint", "The front wheel: middling, tall and narrow, or small"),
    ("gui.reikocars.frame_table.row.rear_wheel", "Back"),
    ("gui.reikocars.frame_table.row.rear_wheel.hint", "The back wheel: middling, fat, or small"),
    ("gui.reikocars.frame_table.wheel.f55", "Middling"),
    ("gui.reikocars.frame_table.wheel.f62", "Tall"),
    ("gui.reikocars.frame_table.wheel.f36", "Small"),
    ("gui.reikocars.frame_table.wheel.r55", "Middling"),
    ("gui.reikocars.frame_table.wheel.x55", "Fat"),
    ("gui.reikocars.frame_table.wheel.r36", "Small"),
    ("gui.reikocars.frame_table.row.back", "Back end"),
    ("gui.reikocars.frame_table.row.back.hint", "On springs, with a swingarm; or rigid, with the wheel bolted straight to the frame, as they were in the old days"),
    ("gui.reikocars.frame_table.back.sprung", "Sprung"),
    ("gui.reikocars.frame_table.back.rigid", "Rigid"),
    ("gui.reikocars.frame_table.row.room", "Room"),
    ("gui.reikocars.frame_table.row.room.hint", "How big an engine there's room for: 1 for a mower's or a two-stroke, 4 for the biggest there are"),
    ("gui.reikocars.frame_table.room", "Size %s"),
    ("gui.reikocars.frame_table.behind.car.bike", "The bike"),
    ("gui.reikocars.frame_table.body.about.bike", "How it stands is on the next page: the fork's lean, where you sit, how long it is. The tubes come along."),
    ("gui.reikocars.frame_table.bar.steering", "Steering"),
    ("gui.reikocars.frame_table.trail", "The front wheel trails by %s cm"),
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


IRON, BLOCK = {"tag": "c:ingots/iron"}, {"tag": "c:storage_blocks/iron"}
STEEL = {"item": "reikocars:steel_tube"}


def shaped(name, key, pattern, count=1):
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern, "result": {"count": count, "id": f"reikocars:{name}"}})


def blocks():
    name = "frame_table"
    write(f"{ASSETS}/blockstates/{name}.json", {"variants": {f"facing={way}": {"model": f"reikocars:block/{name}", **({"y": turn} if turn else {})}
                                                             for way, turn in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
    write(f"{DATA}/loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [
        {"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}], "random_sequence": f"reikocars:blocks/{name}"})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    if f"reikocars:{name}" not in tag["values"]:
        tag["values"].append(f"reikocars:{name}")
        write(path, tag)
    shaped(name, {"B": BLOCK, "S": {"item": "reikocars:steel_tube"}, "P": {"item": "minecraft:paper"}}, ["SPS", "BBB", "S S"])
    # An ingot a tube, near enough; what's better than plain steel takes something with it.
    shaped("steel_tube", {"I": IRON}, ["I", "I", "I"], 4)
    shaped("chromoly_tube", {"S": STEEL, "R": {"tag": "c:dusts/redstone"}, "C": {"tag": "minecraft:coals"}}, ["SSS", "RCR", "SSS"], 6)
    shaped("alloy_tube", {"S": STEEL, "Q": {"tag": "c:gems/quartz"}}, ["SSS", " Q ", "SSS"], 6)


# A bundle of three, cut square, going off up to the right.
TUBES = """
............kkk.
..........kkSSLk
........kkSLLMDk
......kkSLLMDDkk
....kkSLLMDkkSLk
..kkSLLMDkkSLMDk
.koLLMDkkSLLMDk.
kohoMDkkSLLMDkk.
kohokkkoLMDkkSLk
.kokkkohoDkkSLMk
..kkSLohokkSLMDk
.koLLMkokkoLMDk.
.kohoDkkkohoDk..
.kohokk..kohok..
..kok.....kok...
...k.......k....
"""
TONES = {
    "steel": {"k": (38, 42, 50), "D": (92, 99, 110), "M": (130, 138, 149), "L": (168, 176, 187), "S": (212, 218, 226), "o": (150, 157, 168), "h": (24, 27, 33)},
    "chromoly": {"k": (24, 27, 35), "D": (58, 66, 84), "M": (84, 94, 116), "L": (114, 126, 150), "S": (160, 174, 198), "o": (118, 128, 150), "h": (14, 16, 22)},
    "alloy": {"k": (78, 84, 94), "D": (150, 157, 168), "M": (184, 190, 200), "L": (212, 217, 225), "S": (246, 249, 252), "o": (204, 210, 219), "h": (56, 61, 70)},
}


def picture(rows, tones):
    out = np.zeros((16, 16, 4), np.uint8)
    for y, line in enumerate(rows.strip("\n").split("\n")):
        assert len(line) == 16, line
        for x, c in enumerate(line):
            if c != ".":
                out[y, x] = (*tones[c], 255)
    return Image.fromarray(out)


if __name__ == "__main__":
    words()
    blocks()
    look = Image.new("RGBA", (640, 208), (139, 139, 139, 255))
    for i, (metal, tones) in enumerate(TONES.items()):
        im = picture(TUBES, tones)
        im.save(os.path.join(ASSETS, f"textures/item/{metal}_tube.png"), optimize=True)
        write(f"{ASSETS}/models/item/{metal}_tube.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"reikocars:item/{metal}_tube"}})
        look.alpha_composite(im.resize((192, 192), 0), (i * 208 + 8, 8))
    if len(sys.argv) > 1:
        look.save(os.path.join(sys.argv[1], "tubes.png"))
