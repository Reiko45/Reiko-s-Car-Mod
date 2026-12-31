"""Everything about electric motors that people wind themselves and batteries they make themselves (and the packs in electric motorcycles) that isn't code or a shape: words,
the Winding Bench's and the Cell Bench's recipes, what they drop, and their block states:
python3 tools/electric/hand.py

The benches' shapes are in tools/models/handbenches.py, their noises in tools/sounds/hand.py, and the parts in tools/custom/partslist.py and bikeslist.py. (What coils, rotors
and modules look like is up to whoever drew them: the game makes that itself, in electric/hand/HandShapes.java.)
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


def rows(words):
    """The rows there are to pick from: (key, word, what it is[, how to set it])."""
    out = []
    for key, word, hint, *about in words:
        out += [(G + "row." + key, word), (G + "row." + key + ".hint", hint)] + [(G + "row." + key + ".about", a) for a in about]
    return out


G = "gui.reikocars.hand_bench."
E = "electric.reikocars."
WORDS = [
    ("block.reikocars.winding_bench", "Winding Bench"),
    ("block.reikocars.cell_bench", "Cell Bench"),
    ("part_stat.reikocars.corner_up", "Weaker low down, and pulls on to higher speeds"),
    # ---- motorcycles with a battery that's built up ----
    ("item.reikocars.part.fits_both", "Custom car and motorcycle part: %s"),
    ("part_stat.reikocars.backbone", "Too long for a mini bike"),
    ("part_stat.reikocars.long_backbone", "Too long for a mini bike or a dirt bike"),
    ("custom.reikocars.short_backbone", "The %s is longer than this frame's backbone. Use a shorter case, or a frame with a longer backbone."),
    *[(f"part_slot.reikocars.bike_module_{i}", f"Battery Module {i}") for i in range(1, 7)],
    ("part_slot.reikocars.bike_pack_manager", "Pack Manager"),
    ("part_slot.reikocars.bike_pack_cooler", "Pack Cooler"),
    ("part_slot.reikocars.bike_charge_port", "Charge Port"),
    # ---- what there is to choose from ----
    (E + "stator", "%s-Tooth %s Stator"),
    (E + "rotor", "%s-Pole %s Rotor"),
    (E + "module", "%s Module, %s"),
    *hinted(E + "wire.", [
        ("round", "Round", "Easy to wind, but there are gaps between the turns."),
        ("flat", "Flat", "No gaps, so far more metal fits. It's stiff, and fussier about how tight you pull."),
    ]),
    *hinted(E + "metal.", [
        ("copper", "Copper", "What nearly every motor has in it."),
        ("aluminum", "Aluminum", "A third of the weight, but it carries less and breaks more easily."),
        ("gold", "Gold", "Soft as butter to wind, and heavy. It carries a bit less than copper, and looks like a million."),
    ]),
    *hinted(E + "magnets.", [
        ("cage", "Copper-Bar", "No magnets at all: bars of copper that turn into some while there's current. Tough and fast, with a bit less power and weaker braking."),
        ("plain", "Iron-Magnet", "Cheap ones. They're weaker, and gentle on your fingers."),
        ("strong", "Strong-Magnet", "What good motors have. They jump at the steel when they get near."),
        ("lodestone", "Lodestone", "The strongest there are. Hold on tight when you set them."),
    ]),
    *hinted(E + "sleeve.", [
        ("none", "None", "Only glue. It can't spin as fast before a magnet comes off."),
        ("steel", "Steel", "Bands around the magnets, heated so they shrink on."),
        ("carbon", "Carbon", "Wrapped in carbon fiber: it can spin much faster."),
    ]),
    *hinted(E + "plus.", [
        ("iron", "Iron", "Holds less, but charges fast. Cheap and patient."),
        ("nickel", "Nickel", "Good at everything. What most electric cars have."),
        ("lapis", "Lapis", "Holds the most, but gives less at once and charges slowly."),
        ("blaze", "Blaze", "Gives it all at once, and doesn't hold much."),
    ]),
    *hinted(E + "minus.", [
        ("graphite", "Graphite", "Plain pencil lead. It does the job."),
        ("silicon", "Silicon", "Holds more, and charges a bit faster."),
        ("crystal", "Amethyst", "Holds the most and weighs the least, but it charges slowly."),
    ]),
    *hinted(E + "form.", [
        ("cylinders", "Round Cells", "Rolled up in cans. Air gets between them, so they stay cooler and give more. Some room is wasted."),
        ("pouches", "Pouches", "Flat bags, stacked. The lightest way, and the most fits in, but they get warm."),
        ("bricks", "Bricks", "Folded into square cans. Heavy and strong, and a bit of both."),
    ]),
    (E + "preset.street", "Street"),
    (E + "preset.square_deal", "Square Deal"),
    (E + "preset.stump_puller", "Stump Puller"),
    (E + "preset.screamer", "Screamer"),
    (E + "preset.featherweight", "Featherweight"),
    (E + "preset.gilded", "Gilded"),
    (E + "preset.every_other", "Every Other"),
    (E + "preset.bird_cage", "Bird Cage"),
    (E + "preset.fridge_door", "Fridge Door"),
    (E + "preset.whirlwind", "Whirlwind"),
    (E + "preset.hold_tight", "Hold Tight"),
    (E + "preset.bear_hug", "Bear Hug"),
    (E + "preset.everyday", "Everyday"),
    (E + "preset.old_faithful", "Old Faithful"),
    (E + "preset.long_way_round", "Long Way Round"),
    (E + "preset.short_fuse", "Short Fuse"),
    (E + "preset.coffee_break", "Coffee Break"),
    (E + "preset.pack_mule", "Pack Mule"),
    # ---- the benches' screen ----
    (G + "make", "Make It"),
    (G + "make.cells", "Make Them"),
    (G + "signed", "Signed"),
    (G + "unsigned", "Not Signed"),
    (G + "sign.hint", "Whether it says who made it"),
    (G + "copy", "Copy"),
    (G + "copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    (G + "copied", "Copied. Send it to a friend, or keep it"),
    (G + "paste", "Paste"),
    (G + "pasted", "There it is"),
    (G + "no_code", "What you copied isn't a code for coils or a rotor"),
    (G + "no_code.cells", "What you copied isn't a code for a battery module"),
    (G + "again", "Make Another"),
    (G + "back", "Back to Drawing"),
    (G + "leave", "Leave It"),
    (G + "turn", "Turn It Over"),
    (G + "cap", "Put the Cap On"),
    (G + "own", "Your Own"),
    (G + "preset.hint", "Ready-made designs to start from"),
    (G + "whole.hint", "Show it alone, or with what goes with it. Drag to turn it, scroll to get closer"),
    (G + "alone", "By Itself"),
    (G + "together", "Together"),
    (G + "with.rotor", "With: %s"),
    (G + "with.stator", "In: %s"),
    (G + "many.hint", "How many to make at a time. You do one by hand, and the rest turn out the same"),
    (G + "one", "Make 1"),
    (G + "many", "Make %s"),
    (G + "many_of", "%s x %s"),
    (G + "cells", "%s cells in each"),
    (G + "carried", "You have %s, it takes %s"),
    (G + "mm", "%s mm"),
    (G + "number", "%s"),
    (G + "part.stator", "Stator"),
    (G + "part.stator.hint", "The coils. They stand still, and pull the rotor around."),
    (G + "part.rotor", "Rotor"),
    (G + "part.rotor.hint", "What spins inside the coils, with magnets on it."),
    (G + "star", "Star"),
    (G + "star.hint", "Joined at one end. Pulls harder from low down."),
    (G + "delta", "Delta"),
    (G + "delta.hint", "Joined in a ring. Revs higher and pulls less low down, just as if it had fewer turns."),
    *rows([
        ("part", "Making", "Which half of the motor to make"),
        ("teeth", "Teeth", "How many coils there are. More of them pull more smoothly from low down, but leave less room for wire", "12, 18, 24, 36 or 48"),
        ("turns", "Turns", "How many times the wire goes around each tooth. More pulls harder low down, and fewer revs higher", "Drag, scroll or use the arrows"),
        ("wire", "Wire", "How thick the wire is. Fill the slots as full as you can: more metal means more power", "Drag, scroll or use the arrows"),
        ("shape", "Shape", "Round wire or flat"),
        ("metal", "Metal", "What the wire is made of"),
        ("joined", "Joined", "How the coils are joined up"),
        ("magnets", "Magnets", "What turns it"),
        ("poles", "Poles", "How many magnets go around it. More pull harder from low down, and fewer let it rev", "4, 6, 8, 10, 12 or 16"),
        ("thick", "Thickness", "How thick they are. Thicker pulls and brakes harder, but weighs more, so it can't spin as fast", "Drag, scroll or use the arrows"),
        ("gap", "Gap", "How far it is from the coils. Closer pulls harder, but under 0.6 mm it can't spin as fast", "Drag, scroll or use the arrows"),
        ("sleeve", "Sleeve", "What stops the magnets from flying off"),
        ("plus", "Positive", "What's on one of the two foils"),
        ("minus", "Negative", "What's on the other foil"),
        ("form", "Cells", "What the foil is made into"),
        ("size", "Size", "How thick each cell is. Big ones waste less room, and small ones give and charge faster", "Drag, scroll or use the arrows"),
        ("coat", "Coating", "How thick it's spread on the foil. Thick holds more, and thin gives and charges faster", "Drag, scroll or use the arrows"),
        ("apart", "Gap", "How much room there is between cells. It keeps them cool, but leaves room for fewer", "Drag, scroll or use the arrows"),
        ("strap", "Straps", "How thick the copper that joins them is. Thicker lets more power through, and weighs more", "Drag, scroll or use the arrows"),
    ]),
    (G + "curve.at", "%s rpm: %s hp, %s Nm"),
    (G + "curve.stock", "In an Electric Motor Housing. Grey is one with stock parts"),
    (G + "figures.power", "%s hp, up to %s rpm"),
    (G + "figures.fill", "Slots %s%% full, %s%% at most"),
    (G + "figures.too_full", "Too much wire: %s%% of %s%%"),
    (G + "figures.fits", "Only %s turns of this fit"),
    (G + "figures.takes", "Takes %s%% current, %s kg"),
    (G + "figures.regen", "%s%% energy back from braking"),
    (G + "figures.pack", "Four: %s MJ, %s hp"),
    (G + "figures.mass", "%s kg each"),
    (G + "figures.cool", "Stays cool"),
    (G + "figures.warm", "Gets warm"),
    (G + "figures.plain", "Gets no hotter than most"),
    (G + "bars.store", "Holds"),
    (G + "bars.push", "Gives"),
    (G + "bars.fill", "Fills"),
    (G + "bars.hint", "Holds in MJ, gives in hp, and charges in MJ a tick"),
    (G + "bars.notch", "The white line is a Lithium Module"),
    # ---- making it ----
    (G + "round", "%s of %s"),
    (G + "stage.wind", "Wind the coils"),
    (G + "stage.varnish", "Bake the varnish"),
    (G + "stage.magnets", "Set the magnets"),
    (G + "stage.bars", "Set the bars"),
    (G + "stage.glue", "Set the glue"),
    (G + "stage.sleeve", "Shrink the sleeve on"),
    (G + "stage.roll", "Roll the foil"),
    (G + "stage.fill", "Fill the cell"),
    (G + "stage.weld", "Weld the straps"),
    (G + "turns", "%s of %s turns"),
    (G + "coils", "Coils"),
    (G + "tension", "How tight to hold it"),
    (G + "on", "%s%% on"),
    (G + "hold", "How hard to hold it back"),
    (G + "squeeze", "How hard to squeeze it"),
    (G + "deep", "%s%% of the way down"),
    (G + "north", "North"),
    (G + "south", "South"),
    (G + "heat", "How hot it is"),
    (G + "set", "%s%% done"),
    (G + "rolled", "%s%% rolled up"),
    (G + "edge", "Where the edge is"),
    (G + "level", "%s%% full"),
    (G + "soaked", "%s%% soaked in"),
    (G + "weld_heat", "How hot the weld is"),
    (G + "say.wind", "Hold to turn the crank. The mouse sets how tight you hold the wire: stay in the green, and let go at the yellow line"),
    (G + "say.wind_on", "You stopped too soon. Hold to go on"),
    (G + "say.winding", "Neat and tight. Keep it there"),
    (G + "say.wind_tight", "Too tight: the wire is stretching"),
    (G + "say.wind_loose", "Too loose: it's going on in a tangle"),
    (G + "say.wind_stop", "Nearly there. It runs on a little after you let go"),
    (G + "say.wind_good", "That's the right number"),
    (G + "say.wind_over", "Too many turns"),
    (G + "say.wind_under", "Not enough turns"),
    (G + "say.varnish", "Hold to burn. Keep the needle in the green until the varnish is hard"),
    (G + "say.glue", "Hold to burn. Keep the needle in the green until the glue is hard"),
    (G + "say.sleeve", "Hold to burn. Keep the needle in the green: hot enough for the sleeve to slide on, and no hotter"),
    (G + "say.oven_good", "Just right. Keep it there"),
    (G + "say.oven_hot", "Too hot! Let go"),
    (G + "say.oven_cold", "It's cooling off. A bit more"),
    (G + "say.magnets", "The mouse holds the magnet back: up holds harder. Stay in the green, and let it down gently"),
    (G + "say.which_way", "Red and blue take turns. If this one is wrong, turn it over with the button or Enter"),
    (G + "say.gently", "Gently now: the nearer it gets, the harder it pulls"),
    (G + "say.bars", "It fits tighter here and looser there. Up squeezes harder: stay in the green all the way in"),
    (G + "say.set_good", "Sat down nicely"),
    (G + "say.set_hard", "Bang! That one chipped"),
    (G + "say.set_wrong", "That one is the wrong way around"),
    (G + "say.roll", "Hold to roll. The colored foil wanders: move the mouse up and down to keep it in the middle"),
    (G + "say.roll_on", "Hold to go on"),
    (G + "say.rolling", "Edge to edge. Keep it there"),
    (G + "say.roll_up", "It's running low: move up"),
    (G + "say.roll_down", "It's running high: move down"),
    (G + "say.fill", "Hold to fill it, up to the yellow line"),
    (G + "say.filling", "Up to the yellow line, and no further"),
    (G + "say.fill_drinks", "The foil is soaking it up. Let it drink"),
    (G + "say.fill_wait", "Up to the line. Now wait for it to soak in"),
    (G + "say.fill_more", "It drank some. A drop more, up to the line"),
    (G + "say.fill_good", "Right on the line"),
    (G + "say.fill_over", "Too much!"),
    (G + "say.weld", "Hold to weld, and let go in the green"),
    (G + "say.welding", "Getting hot"),
    (G + "say.weld_now", "Let go!"),
    (G + "say.weld_good", "That will hold"),
    (G + "say.weld_weak", "Too cold: it only just sticks"),
    (G + "say.weld_burned", "Burned through"),
    (G + "verdict.good", "You could sell this, and nobody would guess it was made on a bench."),
    (G + "verdict.tight", "The wire was pulled too tight, so it's thin in places."),
    (G + "verdict.loose", "The wire was loose, so the coils are a tangle."),
    (G + "verdict.over", "Some coils have too many turns."),
    (G + "verdict.under", "Some coils are short of a few turns."),
    (G + "verdict.stopped", "Stopping halfway let the wire go slack."),
    (G + "verdict.scorched", "It got too hot in the oven."),
    (G + "verdict.cooled", "It cooled off before it was done."),
    (G + "verdict.chipped", "Some of them went in too hard, and chipped or bent."),
    (G + "verdict.backwards", "Some magnets are the wrong way around, so they fight the rest."),
    (G + "verdict.slow", "It took so long that the glue was half dry."),
    (G + "verdict.crooked", "The foil went on crooked."),
    (G + "verdict.dry", "It wasn't filled up to the line, so some of the foil is dry."),
    (G + "verdict.wet", "It was filled over the line."),
    (G + "verdict.spilled", "It ran over, all across the bench."),
    (G + "verdict.weak", "Some welds never got hot enough to stick."),
    (G + "verdict.burned", "Some welds burned through the strap."),
    (G + "verdict.unfinished", "It was never finished."),
    (G + "then.stator", "Put a motor housing on an Engine Stand, and slide it in. Any electric motor takes it: cars, trucks, motorcycles and quads."),
    (G + "then.rotor", "Put a motor housing on an Engine Stand, and slide it in after the stator. Any electric motor takes it."),
    (G + "then.cells", "Put them in a battery case, in a car or on a motorcycle. A smart pack manager lets you mix them with others."),
    # ---- JEI ----
    ("jei.reikocars.about.winding_bench", "Make the insides of electric motors yourself. For a stator, choose how many teeth it has, how many turns of wire go around each, how thick the wire is and what it's made of. For a rotor, choose its magnets, how many there are, how thick they are and what holds them on. The bench shows what a motor with it would make. Then you wind the coils or set the magnets by hand: how well you do that decides how good it is."),
    ("jei.reikocars.about.windings_handmade", "Coils of somebody's own design, from a Winding Bench. They go in any electric motor housing on an Engine Stand."),
    ("jei.reikocars.about.rotor_handmade", "A rotor of somebody's own design, from a Winding Bench. It goes in any electric motor housing on an Engine Stand."),
    ("jei.reikocars.about.cell_bench", "Make battery modules yourself. Choose what goes on the foil, how thick it's spread, how big the cells are and what shape, how much room is left between them and how thick the straps are, and see how much a module like that holds, gives and takes. Then roll the foil, fill a cell and weld the straps by hand. You can make up to twelve at once: you do one, and the rest turn out the same."),
    ("jei.reikocars.about.module_handmade", "A battery module of somebody's own design, from a Cell Bench. It goes in any battery case, in a car or on a motorcycle."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from hand import SOUNDS
    path = os.path.join(ASSETS, "lang/en_us.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    every.update(WORDS)
    every.update(("subtitles.reikocars." + event, says) for _, event, _, says in SOUNDS.values())
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2) + ("\n" if raw.endswith("\n") else ""))


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
IRON, COPPER, REDSTONE = {"tag": "c:ingots/iron"}, {"tag": "c:ingots/copper"}, {"tag": "c:dusts/redstone"}
RECIPES = {
    "winding_bench": ({"C": COPPER, "K": {"tag": "c:storage_blocks/copper"}, "I": IRON, "G": {"tag": "c:gears/iron"}, "W": {"item": "minecraft:crafting_table"}, "L": {"tag": "c:storage_blocks/redstone"}},
                      ["CKC", "GWG", "ILI"]),
    "cell_bench": ({"C": COPPER, "P": {"item": "minecraft:paper"}, "R": REDSTONE, "I": IRON, "W": {"item": "minecraft:crafting_table"}, "B": {"item": "minecraft:brewing_stand"}, "Q": {"tag": "c:gems/quartz"}},
                   ["CPC", "BWQ", "IRI"]),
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
