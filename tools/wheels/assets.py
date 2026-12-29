"""Everything about making wheels by hand that isn't code or a shape: words, recipes, what the four machines drop, their block states and
the picture of the wheel weights: python3 tools/wheels/assets.py [folder for a look]

The machines' shapes are in tools/models/wheelshop.py, their noises in tools/sounds/wheels.py, and the two parts in tools/custom/partslist.py.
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

WORDS = [
    ("block.reikocars.wheel_foundry", "Wheel Foundry"),
    ("block.reikocars.tire_press", "Tire Press"),
    ("block.reikocars.tire_machine", "Tire Machine"),
    ("block.reikocars.wheel_balancer", "Wheel Balancer"),
    ("container.reikocars.wheel_foundry", "Wheel Foundry"),
    ("container.reikocars.tire_press", "Tire Press"),
    ("item.reikocars.wheel_weights", "Wheel Weights"),
    ("item.reikocars.wheel_weights.about", "20 grams each. A Wheel Balancer says how many, and where"),
    ("item.reikocars.machinist_blank.casting", "Rough %s"),
    ("item.reikocars.machinist_blank.cast", "✔ Cast: %s out of 100"),
    ("machining.reikocars.barrel", "Turn the barrel"),
    ("machining.reikocars.spokes", "Mill the spokes"),
    ("machining.reikocars.lug_holes", "Drill the lug holes"),
    ("part_stat.reikocars.wears", "%s%% wear"),
    ("part_stat.reikocars.tough", "Toughness: %s of 100"),
    ("part_stat.reikocars.rolls", "Getting rolling: %s%%"),
    ("wheels.reikocars.shaking", "The steering wheel shakes at this speed: a wheel needs balancing"),
    ("wheels.reikocars.knocked", "That knocked a wheel out of balance"),
    ("part_stat.reikocars.tire_size", "Fits rims of size: %s"),
    ("part_stat.reikocars.rim_size", "Size: %s"),
    # What there is to pick from.
    ("wheels.reikocars.rim", "%s %s Rim"),
    ("wheels.reikocars.tire", "%s Tire"),
    ("wheels.reikocars.tire_named", "%s Tire"),
    ("wheels.reikocars.wheel", "%s with %s"),
    ("wheels.reikocars.sizes", "%s is %s, and %s is %s: they have to be the same size"),
    ("wheels.reikocars.sorts", "The %s doesn't go on the %s."),
    ("wheels.reikocars.needs_machine", "%s has to be put on a rim with a Tire Machine first"),
    ("wheels.reikocars.off_together", "The tire's on that rim to stay: take the whole wheel off"),
    ("wheels.reikocars.has_tire", "Tire: %s"),
    ("wheels.reikocars.balanced", "Balanced: %s g out"),
    ("wheels.reikocars.unbalanced", "Out of balance by %s g: it shakes at speed"),
    ("wheels.reikocars.size.small", "Small"),
    ("wheels.reikocars.size.standard", "Standard"),
    ("wheels.reikocars.size.big", "Big"),
    ("wheels.reikocars.spokes.straight", "Straight-Spoke"),
    ("wheels.reikocars.spokes.star", "Star"),
    ("wheels.reikocars.spokes.twin", "Twin-Spoke"),
    ("wheels.reikocars.spokes.split", "Split-Spoke"),
    ("wheels.reikocars.spokes.mesh", "Mesh"),
    ("wheels.reikocars.spokes.turbine", "Turbine"),
    ("wheels.reikocars.spokes.holes", "Drilled"),
    ("wheels.reikocars.spokes.dish", "Moon Disc"),
    ("wheels.reikocars.spokes.fan", "Fan"),
    ("wheels.reikocars.lip.plain", "Plain"),
    ("wheels.reikocars.lip.polished", "Polished Step"),
    ("wheels.reikocars.lip.beadlock", "Beadlock"),
    ("wheels.reikocars.cap.lugs", "Lug Nuts"),
    ("wheels.reikocars.cap.flat", "Flat Cap"),
    ("wheels.reikocars.cap.bullet", "Bullet"),
    ("wheels.reikocars.cap.knock_off", "Knock-Off"),
    ("wheels.reikocars.cap.center_lock", "Center Lock"),
    ("wheels.reikocars.metal.steel", "Steel"),
    ("wheels.reikocars.metal.aluminum", "Aluminum"),
    ("wheels.reikocars.metal.magnesium", "Magnesium"),
    ("wheels.reikocars.metal.copper", "Copper"),
    ("wheels.reikocars.metal.gold", "Gold"),
    ("wheels.reikocars.face.painted", "Painted"),
    ("wheels.reikocars.face.machined", "Machined"),
    ("wheels.reikocars.face.polished", "Polished"),
    ("wheels.reikocars.rubber.everyday", "Everyday"),
    ("wheels.reikocars.rubber.soft", "Soft"),
    ("wheels.reikocars.rubber.hard", "Hard"),
    ("wheels.reikocars.rubber.winter", "Winter"),
    ("wheels.reikocars.rubber.race", "Race"),
    ("wheels.reikocars.depth.shallow", "Shallow"),
    ("wheels.reikocars.depth.normal", "Normal"),
    ("wheels.reikocars.depth.deep", "Deep"),
    ("wheels.reikocars.wall.plain", "Plain"),
    ("wheels.reikocars.wall.letters", "Lettered"),
    ("wheels.reikocars.wall.gold", "Gold"),
    ("wheels.reikocars.wall.whitewall", "Whitewall"),
    ("wheels.reikocars.wall.red_line", "Red Line"),
    ("wheels.reikocars.wall.blue_line", "Blue Line"),
    ("wheels.reikocars.tread.highway", "Highway"),
    ("wheels.reikocars.tread.sport", "Sport"),
    ("wheels.reikocars.tread.slick", "Slick"),
    ("wheels.reikocars.tread.rain", "Rain"),
    ("wheels.reikocars.tread.snow", "Snow"),
    ("wheels.reikocars.tread.all_terrain", "All-Terrain"),
    ("wheels.reikocars.tread.mud", "Mud"),
    ("wheels.reikocars.tread.rocks", "Rocks"),
    ("wheels.reikocars.tread.vintage", "Vintage"),
    ("wheels.reikocars.tread.bricks", "Bricks"),
    ("wheels.reikocars.tread.paws", "Paws"),
    ("wheels.reikocars.tread.hearts", "Hearts"),
    ("wheels.reikocars.tread.lightning", "Lightning"),
    # The Tire Machine and the Wheel Balancer.
    ("wheels.reikocars.machine.wants_rim", "Put a rim on it first"),
    ("wheels.reikocars.machine.wants_tire", "Now it wants a tire"),
    ("wheels.reikocars.machine.finish", "The tire's half on: put air in it first"),
    ("wheels.reikocars.machine.burst", "Too much air: it burst! The tire's worse for it"),
    ("wheels.reikocars.balancer.wants_wheel", "It wants a rim with a tire on it, from a Tire Machine"),
    ("wheels.reikocars.balancer.spin_first", "Spin it first, to see where the weight goes"),
    ("wheels.reikocars.balancer.good", "It's as good as it needs to be"),
    ("wheels.reikocars.hud.empty_machine", "Right-click with a rim"),
    ("wheels.reikocars.hud.empty_machine.also", "or with a wheel, to take its tire off"),
    ("wheels.reikocars.hud.rim", "Right-click with a tire (size: %s)"),
    ("wheels.reikocars.hud.over", "Hold right-click to work the tire over the rim"),
    ("wheels.reikocars.hud.over.now", "Working it over the rim: %s%%"),
    ("wheels.reikocars.hud.air", "Hold right-click for air. Let go in the green"),
    ("wheels.reikocars.hud.beads", "Beads seated: %s of 2"),
    ("wheels.reikocars.hud.too_much", "Too much! Let go"),
    ("wheels.reikocars.hud.letting_out", "Letting some out"),
    ("wheels.reikocars.hud.psi", "%s psi"),
    ("wheels.reikocars.hud.wheel", "It's on. Now it wants balancing"),
    ("wheels.reikocars.hud.wheel_good", "It's on, and balanced"),
    ("wheels.reikocars.hud.wheel.apart", "Hold right-click to take the tire off"),
    ("wheels.reikocars.hud.apart.now", "Taking the tire off: %s%%"),
    ("wheels.reikocars.hud.take", "Sneak + right-click, empty hand: take it off"),
    ("wheels.reikocars.hud.empty_balancer", "Right-click with a wheel"),
    ("wheels.reikocars.hud.empty_balancer.also", "A rim with a tire on it, from a Tire Machine"),
    ("wheels.reikocars.hud.spin", "Right-click to spin it"),
    ("wheels.reikocars.hud.spinning", "Measuring..."),
    ("wheels.reikocars.hud.out", "%s g out"),
    ("wheels.reikocars.hud.turn", "Turn it till the mark's at the top: right-click its left or right side"),
    ("wheels.reikocars.hud.clip", "Now right-click with Wheel Weights: %s of them"),
    ("wheels.reikocars.hud.clip_none", "Now it wants Wheel Weights: %s of them"),
    ("wheels.reikocars.hud.good", "Balanced: %s g out"),
    ("wheels.reikocars.hud.good.also", "It'll run smooth, and wear slower"),
    ("display.reikocars.wheel_balancer.ready", "Ready"),
    ("display.reikocars.wheel_balancer.spin", "Spin it"),
    ("display.reikocars.wheel_balancer.grams", "%s g"),
    ("display.reikocars.wheel_balancer.good", "Balanced"),
    ("display.reikocars.wheel_balancer.out", "out of balance"),
    # The two screens.
    ("gui.reikocars.wheels.one.foundry", "Cast One"),
    ("gui.reikocars.wheels.one.press", "Cure One"),
    ("gui.reikocars.wheels.set", "Set of %s"),
    ("gui.reikocars.wheels.set.hint", "%s at once, all alike, for %1$s times the material"),
    ("gui.reikocars.wheels.copy", "Copy"),
    ("gui.reikocars.wheels.copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    ("gui.reikocars.wheels.copied", "Copied. Send it to a friend, or keep it"),
    ("gui.reikocars.wheels.paste", "Paste"),
    ("gui.reikocars.wheels.pasted", "There it is"),
    ("gui.reikocars.wheels.no_code", "What you copied isn't a rim's or a tire's code"),
    ("gui.reikocars.wheels.other_code", "That code's for the other machine"),
    ("gui.reikocars.wheels.again", "Make More"),
    ("gui.reikocars.wheels.back", "Back to Drawing"),
    ("gui.reikocars.wheels.leave", "Leave It"),
    ("gui.reikocars.wheels.each", "for each"),
    ("gui.reikocars.wheels.carried", "You have %s of %s"),
    ("gui.reikocars.wheels.heat", "Heat"),
    ("gui.reikocars.wheels.pour", "Start Pouring"),
    ("gui.reikocars.wheels.with_tire", "Tire"),
    ("gui.reikocars.wheels.without_tire", "Bare"),
    ("gui.reikocars.wheels.pace", "How fast to pour"),
    ("gui.reikocars.wheels.full", "%s%% full"),
    ("gui.reikocars.wheels.cured", "Cured"),
    ("gui.reikocars.wheels.open", "Open the Press"),
    ("gui.reikocars.wheels.name", "Name on the side"),
    ("gui.reikocars.wheels.own", "Your own"),
    ("gui.reikocars.wheels.signed", "Signed by you"),
    ("gui.reikocars.wheels.unsigned", "Not signed"),
    ("gui.reikocars.wheels.sign.hint", "Whether the tire says who made it"),
    ("gui.reikocars.wheels.row.spokes", "Spokes"),
    ("gui.reikocars.wheels.row.spokes.hint", "What the middle looks like. Discs and drilled ones are tough but heavy; mesh is light, and bends sooner"),
    ("gui.reikocars.wheels.row.count", "How many"),
    ("gui.reikocars.wheels.row.count.hint", "More of them are tougher, and heavier"),
    ("gui.reikocars.wheels.row.width", "Thickness"),
    ("gui.reikocars.wheels.row.width.hint", "Thick spokes are tougher, and heavier"),
    ("gui.reikocars.wheels.row.depth", "Dish"),
    ("gui.reikocars.wheels.row.depth.hint", "How far in from the lip the middle sits"),
    ("gui.reikocars.wheels.row.curve", "Curve"),
    ("gui.reikocars.wheels.row.curve.hint", "Whether the spokes bow in toward the hub, or out"),
    ("gui.reikocars.wheels.row.size", "Size"),
    ("gui.reikocars.wheels.row.size.hint", "How much of the wheel is rim. A big rim wants a big tire, with a thin side: quicker to steer, harder on bumps. The parts from the bench are all Standard"),
    ("gui.reikocars.wheels.row.lip", "Lip"),
    ("gui.reikocars.wheels.row.lip.hint", "The edge. A Beadlock is bolted: tires stay on it with hardly any air in them"),
    ("gui.reikocars.wheels.row.cap", "Center cap"),
    ("gui.reikocars.wheels.row.cap.hint", "What covers the hub"),
    ("gui.reikocars.wheels.row.metal", "Metal"),
    ("gui.reikocars.wheels.row.metal.hint", "Steel is heavy, tough, and easy to pour. Aluminum is light. Magnesium is lightest, and hardest to get right. Copper and gold are heavy, and there to be seen"),
    ("gui.reikocars.wheels.row.face", "Finish"),
    ("gui.reikocars.wheels.row.face.hint", "Painted all over, cut back to bright metal in front with paint left in the gaps, or polished all over"),
    ("gui.reikocars.wheels.row.accent", "Accent"),
    ("gui.reikocars.wheels.row.accent.hint", "The color of its bolts and its cap. The paint itself you dye later, like any rim's"),
    ("gui.reikocars.wheels.row.rubber", "Rubber"),
    ("gui.reikocars.wheels.row.rubber.hint", "Soft rubber grips more and wears faster, hard the other way. Winter stays soft in the cold. Race is all grip, in the dry"),
    ("gui.reikocars.wheels.row.grooves", "Grooves"),
    ("gui.reikocars.wheels.row.grooves.hint", "Deep ones bite in mud and snow and last longer; shallow ones squirm less on the road"),
    ("gui.reikocars.wheels.row.wide", "Width"),
    ("gui.reikocars.wheels.row.wide.hint", "Wide tires grip more in the dry, and float on sand and mud. Narrow ones cut through water and snow"),
    ("gui.reikocars.wheels.row.fits", "For rims"),
    ("gui.reikocars.wheels.row.fits.hint", "The size of rim it goes on. Rims from the bench are all Standard"),
    ("gui.reikocars.wheels.row.studs", "Studs"),
    ("gui.reikocars.wheels.row.studs.hint", "Iron studs hold on to ice, and wear on the road"),
    ("gui.reikocars.wheels.row.wall", "Side"),
    ("gui.reikocars.wheels.row.wall.hint", "What's on the side of it. Give it a name below, and it's written there"),
    ("gui.reikocars.wheels.width.0", "Thin"),
    ("gui.reikocars.wheels.width.1", "Slim"),
    ("gui.reikocars.wheels.width.2", "Medium"),
    ("gui.reikocars.wheels.width.3", "Thick"),
    ("gui.reikocars.wheels.width.4", "Heavy"),
    ("gui.reikocars.wheels.depth.0", "Flush"),
    ("gui.reikocars.wheels.depth.1", "Shallow"),
    ("gui.reikocars.wheels.depth.2", "Medium"),
    ("gui.reikocars.wheels.depth.3", "Deep"),
    ("gui.reikocars.wheels.depth.4", "Very Deep"),
    ("gui.reikocars.wheels.curve.0", "Very Domed"),
    ("gui.reikocars.wheels.curve.1", "Domed"),
    ("gui.reikocars.wheels.curve.2", "Flat"),
    ("gui.reikocars.wheels.curve.3", "Concave"),
    ("gui.reikocars.wheels.curve.4", "Very Concave"),
    ("gui.reikocars.wheels.wide.0", "Narrow"),
    ("gui.reikocars.wheels.wide.1", "Normal"),
    ("gui.reikocars.wheels.wide.2", "Wide"),
    ("gui.reikocars.wheels.wide.3", "Very Wide"),
    ("gui.reikocars.wheels.tool.mirror", "Mirror"),
    ("gui.reikocars.wheels.tool.mirror.hint", "What you draw on one half goes on the other too: straight across, or half a turn on, or not at all"),
    ("gui.reikocars.wheels.tool.mirror.0", "|"),
    ("gui.reikocars.wheels.tool.mirror.1", "<|>"),
    ("gui.reikocars.wheels.tool.mirror.2", "</>"),
    ("gui.reikocars.wheels.tool.up", "Up"),
    ("gui.reikocars.wheels.tool.up.hint", "Moves the whole pattern round the tire by one"),
    ("gui.reikocars.wheels.tool.invert", "Flip"),
    ("gui.reikocars.wheels.tool.invert.hint", "Grooves turn into rubber, and rubber into grooves"),
    ("gui.reikocars.wheels.tool.fill", "Fill"),
    ("gui.reikocars.wheels.tool.fill.hint", "Rubber all over: a clean start"),
    ("gui.reikocars.wheels.tool.undo", "Undo"),
    ("gui.reikocars.wheels.tool.undo.hint", "Takes back the last thing you drew"),
    ("gui.reikocars.wheels.bar.dry", "Dry"),
    ("gui.reikocars.wheels.draw.hint", "Draw the tread here: left-click cuts a groove, right-click fills it in again"),
    ("gui.reikocars.wheels.bar.dry.hint", "Grip on a dry road: plenty of rubber on the ground, not much groove. The white mark is an ordinary tire"),
    ("gui.reikocars.wheels.bar.wet", "Wet"),
    ("gui.reikocars.wheels.bar.wet.hint", "Grip in the rain: grooves that let the water out, along the tire and to its sides"),
    ("gui.reikocars.wheels.bar.snow", "Snow"),
    ("gui.reikocars.wheels.bar.snow.hint", "Grip on snow: lots of small edges, deep grooves, and winter rubber"),
    ("gui.reikocars.wheels.bar.mud", "Mud"),
    ("gui.reikocars.wheels.bar.mud.hint", "Grip in mud: big blocks with wide gaps that open to the sides"),
    ("gui.reikocars.wheels.bar.sand", "Sand"),
    ("gui.reikocars.wheels.bar.sand.hint", "Grip in sand: a wide tire that floats, or paddles across it"),
    ("gui.reikocars.wheels.bar.rock", "Rock"),
    ("gui.reikocars.wheels.bar.rock.hint", "Climbing over rocks: chunky blocks, deep grooves and soft rubber"),
    ("gui.reikocars.wheels.bar.life", "Life"),
    ("gui.reikocars.wheels.bar.life.hint", "How long it lasts: hard rubber, deep grooves and lots of it on the ground"),
    ("gui.reikocars.wheels.bar.speed", "Dirt"),
    ("gui.reikocars.wheels.bar.speed.hint", "How well the car keeps its speed up off the road"),
    ("gui.reikocars.wheels.say.melt", "Hold the mouse or space for the burner, till the metal has melted"),
    ("gui.reikocars.wheels.say.hotter", "A little hotter: up between the green marks"),
    ("gui.reikocars.wheels.say.too_hot", "Too hot! Let go, and let it cool down to the green"),
    ("gui.reikocars.wheels.say.ready", "Just right. Start pouring!"),
    ("gui.reikocars.wheels.say.pouring", "Move the mouse up and down (or W and S) to tip the ladle, and keep the light on the green"),
    ("gui.reikocars.wheels.say.stop", "It's full: stop pouring!"),
    ("gui.reikocars.wheels.say.steam", "Hold the mouse or space for steam, till the heat is in the green"),
    ("gui.reikocars.wheels.say.hold", "Keep it there while the rubber cures"),
    ("gui.reikocars.wheels.say.ease", "Too hot! Let go before the rubber burns"),
    ("gui.reikocars.wheels.say.open", "It's cured. Open the press!"),
    ("gui.reikocars.wheels.say.burning", "It's overdone: open the press!"),
    ("gui.reikocars.wheels.verdict.foundry.good", "Not a bubble in it."),
    ("gui.reikocars.wheels.verdict.foundry.fast", "Poured too fast: it washed sand out of the mold."),
    ("gui.reikocars.wheels.verdict.foundry.slow", "Poured too slow: it began to set on the way in."),
    ("gui.reikocars.wheels.verdict.foundry.hot", "Poured too hot: it's full of little gas holes."),
    ("gui.reikocars.wheels.verdict.foundry.cold", "Poured too cold: it didn't quite fill the corners."),
    ("gui.reikocars.wheels.verdict.foundry.short", "Stopped too soon: the mold wasn't full."),
    ("gui.reikocars.wheels.verdict.foundry.spilled", "Stopped too late: it ran over the top."),
    ("gui.reikocars.wheels.verdict.press.good", "Cured right through, and sharp in every groove."),
    ("gui.reikocars.wheels.verdict.press.burnt", "It got too hot: the rubber's scorched."),
    ("gui.reikocars.wheels.verdict.press.cool", "It wasn't hot enough: the rubber stayed gummy."),
    ("gui.reikocars.wheels.verdict.press.soon", "Opened too soon: it's still soft in the middle."),
    ("gui.reikocars.wheels.verdict.press.late", "Opened too late: the rubber's gone hard."),
    ("gui.reikocars.wheels.then.foundry", "It's rough yet. Turn it on a Lathe, then finish it on a Milling Machine."),
    ("gui.reikocars.wheels.then.press", "Now a Tire Machine puts it on a rim."),
    ("jei.reikocars.about.wheel_foundry", "Draw a rim of your own: spokes, dish, lip, cap, metal and size. Then melt the metal and pour it into the sand. The rough casting is turned on a Lathe and finished on a Milling Machine, and you sign it. The better every step comes out, the better the rim."),
    ("jei.reikocars.about.tire_press", "Draw your own tread, square by square, or start from one of 13. What you draw decides how the tire grips in the dry, the wet, snow, mud and sand, and how long it lasts. Pick the rubber and what's written on the side, and cure it with steam."),
    ("jei.reikocars.about.tire_machine", "Puts a tire on a rim. Right-click with a rim, then with a tire, and hold right-click to work it over the edge. Hold again to put air in: both beads pop into place, and it wants 32 to 38 psi. Past 52 it bursts! A wheel put on it comes apart again."),
    ("jei.reikocars.about.wheel_balancer", "Right-click with a wheel and spin it: it says how many grams it's out, and where. Turn the wheel by hand till the mark is at the top, tap Wheel Weights on there, and spin it again. A wheel that's out shakes the car at speed, grips a little less and wears its tire faster."),
    ("jei.reikocars.about.rim_handmade", "A rim of somebody's own design. Draw it up and cast it at a Wheel Foundry, then finish the casting on a Lathe and a Milling Machine."),
    ("jei.reikocars.about.tire_handmade", "A tire of somebody's own design. Draw its tread and cure it in a Tire Press, then put it on a rim with a Tire Machine and balance the wheel."),
    ("jei.reikocars.about.wheel_weights", "Little lumps of steel, 20 grams each, that balance a wheel on a Wheel Balancer."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from wheels import SOUNDS
    path = os.path.join(ASSETS, "lang/en_us.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    every.update(WORDS)
    every.update(("subtitles.reikocars." + event, says) for _, event, _, says in SOUNDS.values())
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=False) + ("\n" if raw.endswith("\n") else ""))


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
IRON, BLOCK, GEAR = {"tag": "c:ingots/iron"}, {"tag": "c:storage_blocks/iron"}, {"tag": "c:gears/iron"}
RECIPES = {
    "wheel_foundry": ({"B": {"tag": "c:bricks/normal"}, "C": {"item": "minecraft:cauldron"}, "F": {"item": "minecraft:blast_furnace"}, "S": {"item": "minecraft:smooth_stone"}},
                      ["BCB", "BFB", "SSS"]),
    "tire_press": ({"I": IRON, "B": BLOCK, "P": {"item": "minecraft:piston"}, "H": {"item": "minecraft:heavy_weighted_pressure_plate"}, "F": {"item": "minecraft:furnace"}},
                   ["IPI", "IHI", "BFB"]),
    "tire_machine": ({"I": IRON, "B": BLOCK, "P": {"item": "minecraft:piston"}, "G": GEAR, "L": {"item": "minecraft:lever"}}, ["  I", "LGI", "BPB"]),
    "wheel_balancer": ({"I": IRON, "B": BLOCK, "P": {"tag": "c:glass_panes"}, "G": GEAR, "R": {"tag": "c:dusts/redstone"}}, ["PR ", "IGI", "IBI"]),
}


def blocks():
    for name, (key, pattern) in RECIPES.items():
        shop = name in ("wheel_foundry", "tire_press")
        states = {}
        for way, turn in TURNS.items():
            for lit in ("false", "true") if shop else (None,):
                states[f"facing={way}" + (f",lit={lit}" if lit else "")] = {"model": f"reikocars:block/{name}" + ("_lit" if lit == "true" else ""), **({"y": turn} if turn else {})}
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
    write(f"{DATA}/recipe/wheel_weights.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [IRON, {"tag": "c:nuggets/iron"}],
                                               "result": {"count": 8, "id": "reikocars:wheel_weights"}})
    write(f"{ASSETS}/models/item/wheel_weights.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/wheel_weights"}})


# A long one and a short one, each with the clip that goes over a rim's edge.
WEIGHTS = """
................
......kkkk......
.....kcCCck.....
.....kckkck.....
..kkkkckkckkkk..
.kLSSSSSLLLLMMk.
.kLMMMMMMMMMDDk.
.kMMDDDDDDDDDDk.
..kkkkkkkkkkkk..
.......kkkk.....
......kcCck.....
....kkkckckkk...
...kLSSSLLLMMk..
...kLMMMMMMDDk..
...kMDDDDDDDDk..
....kkkkkkkkk...
"""
TONES = {"k": (36, 39, 44), "D": (92, 98, 106), "M": (138, 145, 153), "L": (182, 188, 195), "S": (226, 231, 236), "c": (150, 104, 38), "C": (226, 178, 84)}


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
    im = picture(WEIGHTS)
    im.save(os.path.join(ASSETS, "textures/item/wheel_weights.png"), optimize=True)
    if len(sys.argv) > 1:
        im.resize((256, 256), 0).save(os.path.join(sys.argv[1], "wheel_weights.png"))
