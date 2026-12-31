"""Everything about keys and fobs of people's own that isn't code or a shape: words, the Key Bench's recipe, what it drops and its block states, and how a key that's
been made by hand is held: python3 tools/keys/assets.py

The bench's shape is in tools/models/keybench.py, its noise in tools/sounds/keys.py, and the little pictures on the buttons in tools/dash/assets.py. (A key's own shape
is drawn by the game: client/key/KeyModel.java.)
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


WORDS = [
    ("block.reikocars.key_bench", "Key Bench"),
    ("container.reikocars.key_bench", "Key Bench"),
    ("item.reikocars.car_key.valet_of", "%s Valet Key"),
    ("item.reikocars.car_key.valet", "Valet key: its owner decides what it can do"),
    ("item.reikocars.car_key.valet_named", "Valet key: %s"),
    ("item.reikocars.car_key.sticks", "Roughly cut: it sticks a little before it turns"),
    ("hud.reikocars.valet", "Valet: %s"),
    ("hud.reikocars.valet_far", "Valet: turn back"),
    ("hud.reikocars.nitrous_valet", "Nitrous: not on this key"),
    ("log.reikocars.valet", "%3$s took it out on a valet key (%2$s)"),
    # ---- what's said about keys out in the world ----
    ("key.reikocars.sticks", "The key sticks a little..."),
    ("key.reikocars.no_button", "This key has no button for that."),
    ("key.reikocars.no_trunk", "It has no trunk to open."),
    ("key.reikocars.trunk_far", "It's too far away to reach into."),
    ("key.reikocars.no_top", "Its roof doesn't open."),
    ("key.reikocars.no_door", "It has no door that opens."),
    ("key.reikocars.bench.gone", "The car this key was for isn't nearby any more."),
    ("key.reikocars.bench.wasted", "This key won't turn in the lock. That blank is wasted."),
    ("key.reikocars.valet", "Valet Key"),
    *named("key.reikocars.valet.", {
        "over": "Time's up on this valet key (%s).",
        "nearly_over": "One minute left on this valet key.",
        "too_far": "That's as far as this valet key goes. Turn back!",
        "strayed": "%s has taken your %s too far. It's at %s, %s.",
        "no_trunk": "A valet key doesn't open that.",
        "no_riders": "This valet key doesn't allow passengers.",
        "only": "This valet key only works for %s.",
        "wont": "A valet key can't do that.",
        "cant_reach": "The car can't be reached right now.",
        "is_one": "That's one of its valet keys. Sneak and right-click the air to see what it can do.",
    }),
    # ---- what there is to pick ----
    ("key.reikocars.own", "Handmade Key"),
    *named("key.reikocars.metal.", {"steel": "Steel", "brass": "Brass", "copper": "Copper", "gold": "Gold", "black": "Black", "burnt": "Burnt Titanium"}),
    *named("key.reikocars.keychain.", {"none": "None", "tag": "Leather Tag", "dice": "Fuzzy Dice", "pompom": "Pom-Pom", "star": "Star", "heart": "Heart", "duck": "Rubber Duck", "car": "Little Car",
                                       "creeper": "Creeper", "eight_ball": "Eight Ball", "bell": "Bell", "slime": "Slime", "skull": "Skull"}),
    *named("key.reikocars.button.", {"lock": "Lock and Unlock", "panic": "Alarm", "start": "Remote Start", "find": "Find It", "come": "Come Here", "ahead": "Roll Forward", "back": "Roll Back",
                                     "park": "Go and Park", "door": "Open the Door", "trunk": "Open the Trunk", "top": "Open the Roof", "lights": "Lights On"}),
    *named("key.reikocars.form.", {"remote": "Remote", "oval": "Oval", "round": "Round", "slab": "Slab", "pebble": "Pebble", "shield": "Shield", "heart": "Heart", "star": "Star", "diamond": "Diamond",
                                   "hexagon": "Hexagon", "pick": "Guitar Pick", "coffin": "Coffin", "paw": "Paw", "car": "Car"}),
    *hinted("key.reikocars.thing.", [
        ("button", "Button", "Lock, alarm, find, lights, trunk, doors, roof, remote start and more. The car needs the parts for some of them."),
        ("emblem", "Emblem", "One of the emblems from the Badge Designer, in any color. Flat or raised."),
        ("badge", "Badge", "A badge you've made yourself. Carry it with you when you make the key: it's set into the fob."),
        ("words", "Letters", "A word or a name, up to ten letters. Flat or raised."),
        ("stone", "Stone", "A gem, set into the fob. Each one takes a real one."),
    ]),
    *named("key.reikocars.gem.", {"diamond": "Diamond", "emerald": "Emerald", "amethyst": "Amethyst", "lapis": "Lapis Lazuli", "quartz": "Quartz", "ruby": "Redstone", "aqua": "Prismarine"}),
    *named("key.reikocars.edge.", {"soft": "Curvy", "sharp": "Sharp"}),
    *named("key.reikocars.thick.", {"card": "Thin as a Card", "slim": "Slim", "medium": "Medium", "chunky": "Chunky"}),
    *named("key.reikocars.join.", {"bare": "All Metal, No Buttons", "fixed": "Fixed Blade", "flip": "Flip-Out Blade", "ring": "Key and Fob on a Ring", "hidden": "Hidden Blade"}),
    *named("key.reikocars.cut.", {"edge": "One Side", "double": "Both Sides", "groove": "Groove Down the Middle"}),
    *named("key.reikocars.preset.", {"daily": "Daily", "old_timer": "Old-Timer", "sport": "Sport", "supercar": "Supercar", "grand_tourer": "Grand Tourer", "sweetheart": "Sweetheart", "trail": "Trail",
                                     "midnight": "Midnight", "butler": "Butler", "royal": "Royal", "paws": "Paws", "valet": "Plain Valet"}),
    *listed("key.reikocars.style.button.", ["Round", "Square", "Long", "Touch"]),
    *listed("key.reikocars.style.emblem.", ["Flat", "Raised"]),
    *listed("key.reikocars.style.words.", ["Flat", "Raised"]),
    *listed("key.reikocars.style.stone.", ["Round Cut", "Square Cut", "Drop"]),
    ("key.reikocars.trouble.long", "There's too much on it. Take a few things off."),
    ("key.reikocars.trouble.bare", "An all-metal key has no room for buttons. Pick another blade, or take them off."),
    ("key.reikocars.trouble.edge", "%s: part of it hangs over the edge"),
    ("key.reikocars.trouble.overlap", "Two buttons are in each other's way: %s and %s"),
    # ---- the bench's screen ----
    *hinted("gui.reikocars.key.tab.", [
        ("car", "Car", "Which car it's for, and how its blade is cut"),
        ("fob", "Fob", "Its shape, and the buttons, emblems and stones on it"),
        ("look", "Look", "What it's made of, its colors and its keychain"),
        ("limits", "Limits", "What a friend can do with a valet key"),
    ]),
    ("gui.reikocars.key.undo", "Undo"),
    ("gui.reikocars.key.one", "Cut the Key"),
    ("gui.reikocars.key.one.valet", "Cut Valet Key"),
    ("gui.reikocars.key.signed", "Signed"),
    ("gui.reikocars.key.unsigned", "Not Signed"),
    ("gui.reikocars.key.sign.hint", "Whether it says who made it"),
    ("gui.reikocars.key.copy", "Copy"),
    ("gui.reikocars.key.copy.hint", "Copies this design as a code, to keep or to send to a friend. What the blade's cut to isn't in it."),
    ("gui.reikocars.key.copied", "Copied. Anyone can paste it at a Key Bench."),
    ("gui.reikocars.key.paste", "Paste"),
    ("gui.reikocars.key.paste.hint", "Puts the key from a code you've copied on the board"),
    ("gui.reikocars.key.pasted", "There it is"),
    ("gui.reikocars.key.no_code", "What you copied isn't a code for a key"),
    ("gui.reikocars.key.again", "Cut Another"),
    ("gui.reikocars.key.back", "Back"),
    ("gui.reikocars.key.leave", "Leave It"),
    ("gui.reikocars.key.brush", "Brush It Off"),
    ("gui.reikocars.key.brush.hint", "Puts the wheel away and takes the burrs off. After that you can't cut any more."),
    ("gui.reikocars.key.done", "Take It Out"),
    ("gui.reikocars.key.name", "Name"),
    ("gui.reikocars.key.words", "Says"),
    ("gui.reikocars.key.called", "Called"),
    ("gui.reikocars.key.called.hint", "Valet Key"),
    ("gui.reikocars.key.only", "Only for"),
    ("gui.reikocars.key.only.anybody", "Whoever has it"),
    ("gui.reikocars.key.own", "Your Own"),
    ("gui.reikocars.key.size", "%s by %s"),
    ("gui.reikocars.key.plated", "%s (%s)"),
    ("gui.reikocars.key.for", "%s, for your %s"),
    ("gui.reikocars.key.for.valet", "%s, a valet key for your %s"),
    ("gui.reikocars.key.enough", "%s is the most you can have: %s"),
    ("gui.reikocars.key.looking", "Looking for your cars..."),
    ("gui.reikocars.key.no_cars", "None of your cars is within %s blocks"),
    ("gui.reikocars.key.no_cars.about", "Park one of your cars within %s blocks of this bench to cut a key for it. You can still draw up your key on the other tabs."),
    ("gui.reikocars.key.no_valets", "Only cars can have valet keys"),
    ("gui.reikocars.key.key_first", "Cut a full key for this car first"),
    ("gui.reikocars.key.too_many", "This car has %s valet keys out already. Cancel one from your own key."),
    ("gui.reikocars.key.no_badge", "Carry a badge with you: it goes into this fob"),
    ("gui.reikocars.key.which.full", "Full Key"),
    ("gui.reikocars.key.which.valet", "Valet Key"),
    ("gui.reikocars.key.teeth.first", "Your Own"),
    ("gui.reikocars.key.teeth.own", "Your Own (New Locks)"),
    ("gui.reikocars.key.teeth.same", "Same as Its Other Keys"),
    ("gui.reikocars.key.teeth.first.about", "It has no key yet. Drag the notches up and down to make your own pattern."),
    ("gui.reikocars.key.teeth.own.about", "This changes the car's locks. Its old keys and valet keys stop working!"),
    ("gui.reikocars.key.teeth.same.about", "A spare key that works like the ones it has. Pick your own teeth to change the locks."),
    ("gui.reikocars.key.teeth.valet.about", "It turns in the same lock, but only does what you say on the Limits tab."),
    *listed("gui.reikocars.key.rim.", ["None", "Thin", "Medium", "Wide"]),
    *hinted("gui.reikocars.key.row.", [
        ("which", "Key", "A full key does everything. A valet key is for friends: you decide what it can do."),
        ("teeth", "Teeth", "Cut it like the car's other keys, or make up a pattern of your own. Your own pattern changes the locks."),
        ("preset", "Start from", "A finished key to start from. It takes the place of what's on the board."),
        ("form", "Shape", "A shape to start from. Then pull its edge around."),
        ("edge", "Edge", "Whether its edge curves, or goes straight from one point to the next"),
        ("thick", "Thickness", "How thick the fob is"),
        ("join", "Blade", "How the blade and the fob go together"),
        ("cut", "Teeth", "Where the teeth are cut"),
        ("finish", "Covered in", "What the fob is covered in. Leather and suede are stitched. Body Paint is the color of the car it's for."),
        ("rim", "Rim", "A band around the edge of the fob"),
        ("metal", "Blade metal", "What the blade is plated with"),
        ("ring", "Ring metal", "What the key ring is made of"),
        ("charm", "Keychain", "What hangs on the ring"),
        ("does", "Does", "What the button does. Special buttons only work if the car has the parts for them."),
        ("emblem", "Emblem", "Which emblem it is"),
        ("gem", "Gem", "What kind of stone it is"),
        ("look", "Style", "What it looks like"),
        ("size", "Size", "How big it is. You can also pull its corner, or scroll over it."),
        ("ready", "Start from", "Limits to start from. Then change the ones you want."),
        ("pace", "Top speed", "How fast the car goes for whoever has this key"),
        ("far", "How far", "How far they can take it from where the car is parked now. Past that it slows to a crawl until they turn back, and you get a message."),
        ("time", "How long", "How much time they have. The clock starts when they first start the car."),
        ("power", "Power", "How much of the engine's power they get. With less than all of it, they can't use the nitrous either"),
        ("trunk", "Trunk", "Whether they can open the trunk and the glovebox"),
        ("riders", "Passengers", "Whether they can take anybody along"),
    ]),
    ("gui.reikocars.key.row.car", "For"),
    ("gui.reikocars.key.row.car.hint", "Which of your cars it's for. It has to be parked within %s blocks."),
    ("gui.reikocars.key.row.color", "Color"),
    ("gui.reikocars.key.row.color.hint", "Click the color to see them all"),
    ("gui.reikocars.key.row.rim_color", "Rim color"),
    ("gui.reikocars.key.row.charm_color", "Its color"),
    ("gui.reikocars.key.row.button_color", "Button color"),
    ("gui.reikocars.key.row.mark_color", "Sign color"),
    *hinted("gui.reikocars.key.do.", [
        ("random", "Shuffle", "Makes up a pattern for you"),
        ("valet", "Make This a Valet Key", "For lending your car: you decide how fast, how far and how long"),
        ("surprise", "Surprise Me", "Picks a cover, colors and metals that go together"),
        ("even", "Even Out", "Makes the left side the same shape as the right"),
        ("over", "Flip", "Swaps left and right, with everything on it"),
        ("clear", "Clear Off", "Takes everything off it"),
        ("double", "Another One", "Another one just like it"),
        ("mirror", "Mirror", "Another one in the same place on the other side"),
        ("front", "Up/Down", "Puts it over the others, or back under them"),
        ("delete", "Take It Off", "So does a right-click on it, or the Delete key"),
    ]),
    ("gui.reikocars.key.put_on", "Put something on it:"),
    ("gui.reikocars.key.fob.about", "Pull the edge to shape it. Both sides move together: hold Shift for only one. Click a button on the fob to change it."),
    ("gui.reikocars.key.thing.about", "Drag it where you want it, or use the arrow keys. Click an empty spot when you're done."),
    ("gui.reikocars.key.limits.none", "A full key does everything your car can do. For a friend, make a valet key instead: you decide how fast they can go, how far, and for how long."),
    ("gui.reikocars.key.limits.about", "You can change all this later, or cancel it: sneak and right-click the air with your own key."),
    # ---- what a valet key's held to ----
    ("gui.reikocars.key.any_pace", "As Fast as It Goes"),
    ("gui.reikocars.key.up_to", "Up to %s"),
    ("gui.reikocars.key.anywhere", "Anywhere"),
    ("gui.reikocars.key.blocks", "%s Blocks"),
    ("gui.reikocars.key.for_ever", "No Time Limit"),
    ("gui.reikocars.key.minutes", "%s Minutes"),
    ("gui.reikocars.key.hour", "%s Hour"),
    ("gui.reikocars.key.hours", "%s Hours"),
    ("gui.reikocars.key.all_power", "All of It"),
    ("gui.reikocars.key.percent", "%s%%"),
    *listed("gui.reikocars.key.ready.", ["Parking", "Errand", "Learner", "Good Friend"]),
    ("gui.reikocars.key.ready.own", "Your Own"),
    # ---- cutting one ----
    *named("gui.reikocars.key.cut.", {
        "start": "Move the wheel over a notch, then hold the mouse button to cut down to the yellow line.",
        "on": "Keep going...",
        "there": "That's it. Let go!",
        "deep": "Too deep! Let go.",
        "between": "There's no notch here!",
        "next": "Move on to the next notch. What's still red has to go.",
        "all": "All seven are cut. Now brush it off, and the key turns more smoothly.",
        "brush": "Hold the button and sweep back and forth to get the burrs off.",
        "clean": "Nice and clean. Take it out!",
    }),
    ("gui.reikocars.key.wasted", "It Won't Turn"),
    *named("gui.reikocars.key.verdict.", {
        "good": "Every notch is just right. It turns like butter.",
        "ragged": "It turns, but the edges are a bit ragged.",
        "deep": "One of the notches went too deep.",
        "shallow": "One of the notches isn't deep enough.",
        "burrs": "The cuts are fine, but there are still burrs on it. Brush it off next time.",
        "wont_turn": "The notches are too far off, so it doesn't fit the lock. Try again with a new blank.",
    }),
    ("gui.reikocars.key.then", "Right-click with it to lock your car. Sneak and right-click the air for its buttons."),
    ("gui.reikocars.key.then.valet", "Give it to your friend. Your own key shows how they're doing: sneak and right-click the air, then Valet Keys."),
    # ---- the valet keys that are out ----
    ("gui.reikocars.key.valets", "Valet Keys"),
    ("gui.reikocars.key.valets.hint", "The keys you've given out for this car, and what they can do"),
    ("gui.reikocars.key.valets.of", "Valet keys for your %s"),
    ("gui.reikocars.key.valets.none", "You haven't given out any valet keys for this car. You can cut one at a Key Bench, for a friend who wants to borrow it."),
    ("gui.reikocars.key.home", "From Here"),
    ("gui.reikocars.key.home.hint", "Measures how far they can go from where the car is right now"),
    ("gui.reikocars.key.from", "Measured from %s, %s"),
    ("gui.reikocars.key.time_again", "More Time"),
    ("gui.reikocars.key.time_again.hint", "Starts their time over, from when they next start the car"),
    ("gui.reikocars.key.cancel", "Cancel"),
    ("gui.reikocars.key.cancel.hint", "This key stops working for good"),
    ("gui.reikocars.key.driving", "%s is driving"),
    ("gui.reikocars.key.time_up", "Time's up"),
    ("gui.reikocars.key.time_left", "%s left"),
    ("gui.reikocars.key.not_used", "Not used yet"),
    ("gui.reikocars.key.used", "Has been used"),
    # ---- more on the screen of a key's buttons ----
    ("gui.reikocars.fob.has_none", "This car can't do that: %s"),
    ("gui.reikocars.fob.door", "Open or shut the driver's door"),
    ("gui.reikocars.fob.trunk", "Open the trunk"),
    ("gui.reikocars.fob.top", "Open or shut the roof"),
    ("gui.reikocars.fob.lights", "Turn the lights on for a bit"),
    # ---- JEI ----
    ("jei.reikocars.about.car_key", "Sneak and right-click your own car with a Blank Key to cut a plain key for it. For one of your own design, with a fob, a keychain and a pattern you made up, use a Key Bench."),
    ("jei.reikocars.about.key_bench", "Cut keys for your cars by hand, and design the fob: its shape, buttons, colors, stones and keychain. The better you cut it, the farther away it works. Make a valet key to lend your car to a friend, with limits on how fast, how far and how long."),
]


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    from keys import SOUNDS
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
    "key_bench": ({"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}, "F": {"item": "minecraft:flint"}, "R": {"tag": "c:dusts/redstone"}, "K": {"item": "reikocars:blank_key"},
                   "C": {"item": "minecraft:crafting_table"}}, ["KFK", "IRI", "PCP"]),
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


def held(turn, move, size):
    return {"rotation": list(turn), "translation": list(move), "scale": [size] * 3}


def item():
    """A key that's been made by hand is drawn by the game, as big as any other in a hand; the rest are a picture."""
    write(f"{ASSETS}/models/item/car_key.json", {
        "parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/car_key_fob", "layer1": "reikocars:item/car_key"},
        "overrides": [{"predicate": {"reikocars:handmade": 1}, "model": "reikocars:item/car_key_handmade"}]})
    third = held((0, 0, 0), (0, 3, 1), 0.5)
    first = held((0, -90, 25), (1.13, 3.6, 1.13), 0.6)
    write(f"{ASSETS}/models/item/car_key_handmade.json", {"parent": "minecraft:builtin/entity", "gui_light": "front", "display": {
        "gui": held((0, 0, 0), (0, 0, 0), 1), "ground": held((0, 0, 0), (0, 2, 0), 0.6), "fixed": held((0, 180, 0), (0, 0, 0), 1), "head": held((0, 180, 0), (0, 13, 7), 1),
        "thirdperson_righthand": third, "thirdperson_lefthand": third, "firstperson_righthand": first, "firstperson_lefthand": held((0, 90, -25), (1.13, 3.6, 1.13), 0.6)}})


if __name__ == "__main__":
    words()
    blocks()
    item()
