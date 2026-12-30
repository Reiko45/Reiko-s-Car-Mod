"""Everything about brakes of people's own that isn't code or a shape: words, the Brake Bench's recipe, what it drops and its block states:
python3 tools/brakes/assets.py

The bench's shape is in tools/models/brakebench.py, those of what sets the balance in tools/models/custom_brakes.py, the noises in
tools/sounds/brakes.py, and the parts in tools/custom/brakelist.py. (A brake's own shape is made by the game: brakes/BrakeShapes.java.)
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


WORDS = [
    ("block.reikocars.brake_bench", "Brake Bench"),
    ("container.reikocars.brake_bench", "Brake Bench"),
    ("key.reikocars.brakes", "Brake Heat and Balance"),
    ("part_slot.reikocars.brake_balance", "Brake Balance"),
    ("item.reikocars.part.warped", "Warped: %s mm out of true"),
    ("part_stat.reikocars.disc", "Disc: %s mm across, %s"),
    ("part_stat.reikocars.fades_from", "Fades above %s°C"),
    ("part_stat.reikocars.warps_at", "Warps above %s°C"),
    ("part_stat.reikocars.pads_wear", "%s%% pad wear"),
    ("part_stat.reikocars.balance", "Moves up to %s%% of the braking front or back"),
    ("part_stat.reikocars.balance_knob", "Set it as you drive: hold %s and scroll"),
    ("part_stat.reikocars.balance_valve", "Set it standing still: hold %s and scroll"),
    ("part_stat.reikocars.antilock", "Wheels never lock when you brake"),
    # ---- what they're made of ----
    ("brakes.reikocars.brake", "%s %s Brake"),
    *hinted("brakes.reikocars.metal.", [
        ("iron", "Iron", "Bites hard and holds a lot of heat. Warps from about 680°C, and cracks out of shape if you drive it into water hot."),
        ("steel", "Steel", "A little less bite, and very hard to warp."),
        ("copper", "Copper", "Gets rid of heat faster than anything, but it's soft: it warps first."),
        ("carbon", "Carbon", "Light, bites hardest, and glows long before it minds. Weak until it's warm."),
    ]),
    *hinted("brakes.reikocars.vents.", [
        ("solid", "Solid", "One thick piece. Holds more heat, and is slow to lose it."),
        ("straight", "Straight", "Straight vanes between two faces, for air to go through."),
        ("curved", "Curved", "Curved vanes that pump air out as it turns. Cools fastest."),
    ]),
    *hinted("brakes.reikocars.face.", [
        ("plain", "Plain", "Nothing cut in it. The strongest, and one step less to make. A bit weak in the wet."),
        ("drilled", "Drilled", "Holes let water and heat out. It warps sooner for them."),
        ("slotted", "Slotted", "Slots keep the pads clean, so they fade later. They wear faster too."),
        ("both", "Both", "Drilled and slotted: cool, clean, and the first to warp."),
        ("wave", "Wave", "An edge like a flower's, with holes in. Light and cool."),
    ]),
    *hinted("brakes.reikocars.caliper.", [
        ("single", "One-Piston", "Cheap and light. Squeezes from one side."),
        ("twin", "Two-Piston", "What most cars have."),
        ("four", "Four-Piston", "Bolted down, with two pistons on each side."),
        ("six", "Six-Piston", "Three a side. Room for a name on it."),
        ("eight", "Eight-Piston", "Four a side. More than most tires can use."),
    ]),
    *hinted("brakes.reikocars.pads.", [
        ("street", "Street", "Good stone cold. Fades from about 340°C."),
        ("long_life", "Long-Life", "Lasts twice as long, and bites a little less."),
        ("sport", "Sport", "Wants to be warm. Good for mountain roads and fast ones."),
        ("race", "Race", "Weak when it's cold, and nothing beats it when it's hot. Wears fast."),
    ]),
    *hinted("brakes.reikocars.backing.", [
        ("none", "None", "Open at the back."),
        ("shield", "Dust Shield", "Keeps water and dirt off the disc, and some of the heat in."),
        ("duct", "Air Duct", "A hose from the front of the car. Cools better the faster you go."),
    ]),
    ("brakes.reikocars.preset.everyday", "Everyday"),
    ("brakes.reikocars.preset.big_red", "Big Red"),
    ("brakes.reikocars.preset.track_day", "Track Day"),
    ("brakes.reikocars.preset.ceramics", "Ceramics"),
    ("brakes.reikocars.preset.mountain", "Mountain"),
    ("brakes.reikocars.preset.hot_rod", "Hot Rod"),
    ("brakes.reikocars.preset.muddy", "Muddy"),
    ("brakes.reikocars.preset.lightweight", "Lightweight"),
    # ---- on a car ----
    ("brakes.reikocars.too_big", "A %s mm disc doesn't fit inside the %s"),
    ("brakes.reikocars.warped", "%s: the disc got too hot, and warped"),
    ("brakes.reikocars.quenched", "%s: cold water on a hot iron disc warped it"),
    ("brakes.reikocars.no_control", "No balance part fitted"),
    ("brakes.reikocars.stop_first", "Stop the car to set this valve"),
    ("brakes.reikocars.pyrometer", "Brake disc: %s, flat to %s mm"),
    ("brakes.reikocars.pyrometer.warped", "Brake disc: %s, warped %s mm"),
    ("hud.reikocars.brakes.title", "Brakes"),
    ("hud.reikocars.brakes.share", "%s/%s"),
    ("hud.reikocars.brakes.front_locked", "FRONT LOCK"),
    ("hud.reikocars.brakes.back_locked", "REAR LOCK"),
    ("hud.reikocars.brakes.balance", "Front %s%%, rear %s%%"),
    ("hud.reikocars.brakes.warp", "warped %s mm"),
    ("hud.reikocars.brakes.key", "%s: brake heat and balance"),
    ("hud.reikocars.brakes.fading", "Brakes are fading: let them cool"),
    ("hud.reikocars.brakes.warping", "Brakes are too hot: discs are warping"),
    ("hud.reikocars.brakes.scroll", "Scroll: up for front"),
    ("hud.reikocars.brakes.balanced", "Just right"),
    ("hud.reikocars.brakes.bit_front", "A bit to the front"),
    ("hud.reikocars.brakes.bit_back", "A bit to the rear"),
    ("hud.reikocars.brakes.front_locks", "Front wheels lock first"),
    ("hud.reikocars.brakes.back_locks", "Rear wheels lock first"),
    # ---- the bench's screen ----
    ("gui.reikocars.brakes.one", "Make One"),
    ("gui.reikocars.brakes.pair", "Make a Pair"),
    ("gui.reikocars.brakes.pair.hint", "Two alike, for both sides of the car. They're made in one go, and take twice as much"),
    ("gui.reikocars.brakes.true_up", "True Up Disc"),
    ("gui.reikocars.brakes.true_up.hint", "Turns the warped disc in your hand flat again. It costs nothing"),
    ("gui.reikocars.brakes.copy", "Copy"),
    ("gui.reikocars.brakes.copy.hint", "Copies this design as a code, to keep or to send to a friend"),
    ("gui.reikocars.brakes.copied", "Copied. Send it to a friend, or keep it"),
    ("gui.reikocars.brakes.paste", "Paste"),
    ("gui.reikocars.brakes.pasted", "There it is"),
    ("gui.reikocars.brakes.no_code", "What you copied isn't a code for a brake"),
    ("gui.reikocars.brakes.again", "Make Another"),
    ("gui.reikocars.brakes.back", "Back to Drawing"),
    ("gui.reikocars.brakes.leave", "Leave It"),
    ("gui.reikocars.brakes.name", "Name on it"),
    ("gui.reikocars.brakes.own", "Your Own"),
    ("gui.reikocars.brakes.signed", "Signed by You"),
    ("gui.reikocars.brakes.unsigned", "Not Signed"),
    ("gui.reikocars.brakes.sign.hint", "Whether it says who made it"),
    ("gui.reikocars.brakes.each", "for each"),
    ("gui.reikocars.brakes.carried", "You have %s, it takes %s"),
    ("gui.reikocars.brakes.mm", "%s mm"),
    ("gui.reikocars.brakes.size.big", "Bigger stops harder, holds more heat and weighs more. This one doesn't fit inside Small rims."),
    ("gui.reikocars.brakes.size.any", "Bigger stops harder, holds more heat and weighs more. This one fits any car rim."),
    ("gui.reikocars.brakes.thick.0", "Thin"),
    ("gui.reikocars.brakes.thick.1", "Medium"),
    ("gui.reikocars.brakes.thick.2", "Thick"),
    *hinted("gui.reikocars.brakes.row.", [
        ("metal", "Metal", "What the disc's made of"),
        ("size", "Disc", "How big the disc is. The two biggest need a rim that isn't Small"),
        ("thick", "Thickness", "A thicker disc takes longer to get hot, and weighs more"),
        ("vents", "Vents", "What's between the two faces of the disc"),
        ("face", "Face", "What's cut in the disc, after it's been turned"),
        ("hat", "Middle", "The color of the middle of the disc"),
        ("caliper", "Caliper", "What squeezes the disc. Dye or paint it like any other part"),
        ("pads", "Pads", "What rubs on the disc"),
        ("backing", "Behind it", "What's between the disc and the car"),
        ("letters", "Letters", "The color of the name on the caliper"),
    ]),
    ("gui.reikocars.brakes.curve.at", "%s: %s%% braking"),
    ("gui.reikocars.brakes.curve.cold", "Still too cold to bite its best"),
    ("gui.reikocars.brakes.curve.best", "At its best"),
    ("gui.reikocars.brakes.curve.fades", "The pads fade here"),
    ("gui.reikocars.brakes.curve.warps", "The disc warps here"),
    *hinted("gui.reikocars.brakes.bar.", [
        ("stops", "Stopping", "How hard it stops at its best. The mark is an ordinary Disc Brake"),
        ("cold", "Cold", "How hard it stops on the first touch, stone cold"),
        ("holds", "Heat", "How much heat it takes in before it's hot"),
        ("cools", "Cooling", "How fast it gets rid of heat"),
        ("life", "Pad life", "How long the pads last"),
        ("wet", "Wet", "How well it bites in the rain, until it's dried itself"),
        ("light", "Lightness", "The lighter it is, the longer this bar"),
    ]),
    ("gui.reikocars.brakes.marks", "%s of %s"),
    # ---- making one ----
    ("gui.reikocars.brakes.stage.turn", "Turn the disc"),
    ("gui.reikocars.brakes.stage.true", "Turn it flat again"),
    ("gui.reikocars.brakes.stage.drill", "Drill it"),
    ("gui.reikocars.brakes.stage.slot", "Cut the slots"),
    ("gui.reikocars.brakes.stage.bore", "Bore the caliper"),
    ("gui.reikocars.brakes.say.turn", "Hold the mouse button to cut, and move up and down to follow the green line"),
    ("gui.reikocars.brakes.say.turn_on", "Hold on to keep cutting"),
    ("gui.reikocars.brakes.say.turn_good", "Right on the line"),
    ("gui.reikocars.brakes.say.turn_high", "Lower: there's metal left on"),
    ("gui.reikocars.brakes.say.turn_low", "Higher! You're cutting too deep"),
    ("gui.reikocars.brakes.say.drill", "Click when the yellow mark is right under the drill"),
    ("gui.reikocars.brakes.say.drill_good", "Dead on"),
    ("gui.reikocars.brakes.say.drill_early", "A bit early"),
    ("gui.reikocars.brakes.say.drill_late", "A bit late"),
    ("gui.reikocars.brakes.say.drill_gone", "That one went by"),
    ("gui.reikocars.brakes.say.bore", "Hold to bore, and let go at the green line. One hole for each piston"),
    ("gui.reikocars.brakes.say.boring", "Keep going"),
    ("gui.reikocars.brakes.say.bore_now", "Nearly: let go at the line"),
    ("gui.reikocars.brakes.say.bore_deep", "Too deep!"),
    ("gui.reikocars.brakes.verdict.good", "Flat, true, and every hole where it should be."),
    ("gui.reikocars.brakes.verdict.flat", "A clean cut, all the way across."),
    ("gui.reikocars.brakes.verdict.high", "There's metal left on the disc where the tool was too high."),
    ("gui.reikocars.brakes.verdict.low", "The tool went too deep in the disc."),
    ("gui.reikocars.brakes.verdict.early", "Most of the holes were drilled a bit early."),
    ("gui.reikocars.brakes.verdict.late", "Most of the holes were drilled a bit late."),
    ("gui.reikocars.brakes.verdict.deep", "The pistons' holes went in too deep."),
    ("gui.reikocars.brakes.verdict.shallow", "The pistons' holes aren't deep enough."),
    ("gui.reikocars.brakes.verdict.unfinished", "It was never finished."),
    ("gui.reikocars.brakes.then", "Bolt it on where any other brake goes. The caliper can be dyed or painted."),
    ("gui.reikocars.brakes.then.flat", "The disc is flat again."),
    ("gui.reikocars.brakes.then.half", "It's half as warped as it was. Turn it once more."),
    # ---- JEI ----
    ("jei.reikocars.about.brake_bench", "Design brakes of your own: disc, caliper, pads, and a name on it. Then turn the disc, drill it and bore the caliper by hand: how well you do that decides how good it is. Come back with a warped disc in your hand to turn it flat again."),
    ("jei.reikocars.about.brake_handmade", "A brake of somebody's own design, from a Brake Bench. It gets hot when it's used hard: it glows, then fades, and if you keep going the disc warps. Let it cool, or build a bigger one."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from brakes import SOUNDS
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
    "brake_bench": ({"I": {"tag": "c:ingots/iron"}, "B": {"tag": "c:storage_blocks/iron"}, "P": {"tag": "minecraft:planks"}, "S": {"item": "minecraft:grindstone"}, "R": {"tag": "c:dusts/redstone"},
                     "C": {"item": "minecraft:crafting_table"}}, ["ISI", "RBR", "PCP"]),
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
