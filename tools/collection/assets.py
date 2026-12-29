"""What the storage lift, the key rack and the logbook need besides their shapes (tools/models/collection.py): the logbook's picture, block
states, item models, loot tables, recipes, tags, and all that's said about them.

    python3 tools/collection/assets.py
"""
import json
import os

import numpy as np
from PIL import Image

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources")
ASSETS, DATA = RES + "/assets/reikocars", RES + "/data/reikocars"

TONES = {
    "k": (38, 22, 14), "b": (110, 62, 34), "B": (146, 88, 50), "d": (82, 44, 24), "w": (244, 236, 214), "W": (222, 208, 176), "s": (186, 170, 136),
    "g": (206, 160, 60), "G": (250, 214, 116), "r": (196, 44, 36), "R": (140, 26, 24),
}

# A leather book with a steering wheel on it in gold, and a ribbon to keep its place.
LOGBOOK = """
................
..kkkkkkkkkkk...
.kdBBBBBBBBBbk..
.kdBbbbbbbbbbkk.
.kdbbGGGGgbbbkwk
.kdbGgbbbggbbkWk
.kdbGbbbbbgbbkwk
.kdbGGGGGggbbkWk
.kdbGbbGbbgbbkwk
.kdbGgbGbggbbkWk
.kdbbggggGbbbkwk
.kdbbbbbbbbbbkWk
.kddddddddddddsk
..kkwWwWwWwrRwk.
....kkkkkkkrRk..
...........kk...
"""

TEXTS = {
    "block.reikocars.storage_lift": "Storage Lift",
    "block.reikocars.key_rack": "Key Rack",
    "entity.reikocars.storage_deck": "Storage Lift",
    "item.reikocars.logbook": "Logbook",
    "item.reikocars.logbook.hint": "Right-click a car to read what's written about it",
    "item.reikocars.logbook.hint2": "Right-click the air for all your cars",
    "item.reikocars.car.logbook": "%s mi, %s owners",
    "item.reikocars.car.logbook.one": "%s mi, one owner",
    # Working the lift.
    "storage.reikocars.no_room": "It needs clear, level ground %s blocks wide and %s long ahead of here, and %s blocks of air for its posts.",
    "storage.reikocars.no_room_above": "There isn't room for %s more blocks of post on all four corners.",
    "storage.reikocars.enough": "%s decks is as many as it takes.",
    "storage.reikocars.empty_it": "Bring all its decks down, and get everything off them, before you put another on.",
    "storage.reikocars.extended": "Room for %s cars, with one on the floor.",
    "storage.reikocars.cars_only": "Only cars and motorcycles go up on it: take the rest off first.",
    "storage.reikocars.over_edge": "It's hanging over the edge: park it in the middle of the deck.",
    "storage.reikocars.too_tall": "A %s is too tall to go under the next deck up.",
    "storage.reikocars.underneath": "Somebody's under it!",
    "storage.reikocars.in_the_way": "There's something in the way underneath.",
    "storage.reikocars.ceiling": "That's as high as it goes in here.",
    "storage.reikocars.heads": "Mind your head! It's stopped.",
    "storage.reikocars.not_up": "It isn't up on a storage lift.",
    "storage.reikocars.busy": "The lift's busy with another deck.",
    "storage.reikocars.in_front": "There's a car on the deck below it: that one has to come down, and be driven off, first.",
    "storage.reikocars.far": "The lift it's on is too far away.",
    "storage.reikocars.coming": "Your %s is on its way down.",
    # The rack.
    "rack.reikocars.protected": "This Key Rack is %s's: only they can take it down.",
    "rack.reikocars.not_yours": "These are %s's keys.",
    "rack.reikocars.full": "There's a key on every hook.",
    # The logbook's pages.
    "logbook.reikocars.locked": "It's locked, and its logbook's in the glove box.",
    "logbook.reikocars.far": "Nobody's near it, so there's only its front page to read.",
    "gui.reikocars.logbook.history": "History",
    "gui.reikocars.logbook.owners": "Owners",
    "gui.reikocars.logbook.drivers": "Drivers",
    "gui.reikocars.logbook.topic.all": "All",
    "gui.reikocars.logbook.topic.owners": "Owners",
    "gui.reikocars.logbook.topic.work": "Work",
    "gui.reikocars.logbook.topic.road": "Road",
    "gui.reikocars.logbook.topic.notes": "Notes",
    "gui.reikocars.logbook.topic.all.hint": "Everything that's written in it",
    "gui.reikocars.logbook.topic.owners.hint": "Whose it's been, and its plates",
    "gui.reikocars.logbook.topic.work.hint": "Services, parts, paint and repairs",
    "gui.reikocars.logbook.topic.road.hint": "Crashes, races, drifts and miles",
    "gui.reikocars.logbook.topic.notes.hint": "What its owners have written",
    "gui.reikocars.logbook.note": "Write a note",
    "gui.reikocars.logbook.write": "Write",
    "gui.reikocars.logbook.back": "Back",
    "gui.reikocars.logbook.nothing": "Nothing's written here yet.",
    "gui.reikocars.logbook.nobodys": "It's nobody's.",
    "gui.reikocars.logbook.undriven": "Nobody's driven it yet.",
    "gui.reikocars.logbook.plate": "%s, %s",
    "gui.reikocars.logbook.mi": "%s mi",
    "gui.reikocars.logbook.km": "%s km",
    "gui.reikocars.logbook.unit.mi": "miles",
    "gui.reikocars.logbook.unit.km": "km",
    "gui.reikocars.logbook.when": "Day %s, at %s",
    "gui.reikocars.logbook.when_who": "Day %s, at %s, by %s",
    "gui.reikocars.logbook.owner": "%1$s on day %2$s. %3$s in their hands.",
    "gui.reikocars.logbook.how.built": "Built it",
    "gui.reikocars.logbook.how.new": "Had it new",
    "gui.reikocars.logbook.how.found": "Found it",
    "gui.reikocars.logbook.how.already": "Had it by",
    "gui.reikocars.logbook.how.bought": "Paid %s",
    "gui.reikocars.logbook.how.traded": "Took it in for %s",
    "gui.reikocars.logbook.how.repossessed": "Took it back",
    "gui.reikocars.logbook.how.given": "Was given it",
    "gui.reikocars.logbook.driver": "%s, %s%% of the way",
    "gui.reikocars.logbook.top_speed": "Top speed",
    "gui.reikocars.logbook.longest_trip": "Longest trip",
    "gui.reikocars.logbook.crashes": "Crashes",
    "gui.reikocars.logbook.crashed": "%s, worst %s",
    "gui.reikocars.logbook.none": "None",
    "gui.reikocars.logbook.best_drift": "Best drift",
    "gui.reikocars.logbook.wins": "Races won",
    "gui.reikocars.logbook.dry": "Ran out of fuel",
    "gui.reikocars.logbook.fuel": "Fuel",
    "gui.reikocars.logbook.charge": "Charge",
    "gui.reikocars.logbook.condition": "Condition",
    # The list of cars.
    "gui.reikocars.collection.title": "My Collection",
    "gui.reikocars.collection.rack": "%s's Keys",
    "gui.reikocars.collection.no_cars": "None of your cars are out in the world. (One that's been picked up isn't on the list till you put it down again.)",
    "gui.reikocars.collection.no_keys": "No keys yet. Right-click a hook with a car's key to hang it up. Sneak and right-click a car of yours with a Blank Key to cut one.",
    "gui.reikocars.collection.row": "%s, %s",
    "gui.reikocars.collection.taken": "Taken by %s",
    "gui.reikocars.collection.has_key": "%s has its key",
    "gui.reikocars.collection.away": "Not out in the world",
    "gui.reikocars.collection.away.hint": "It's been picked up, or it's a trailer, or its locks have been changed since this key was cut.",
    "gui.reikocars.collection.here": "right here",
    "gui.reikocars.collection.near": "%s blocks away",
    "gui.reikocars.collection.at": "at %s, %s, %s, %s blocks away",
    "gui.reikocars.collection.dimension": "in the %s",
    "gui.reikocars.collection.parked": "Parked %s",
    "gui.reikocars.collection.lift": "Up on a storage lift, deck %s, %s",
    "gui.reikocars.collection.driven": "%s is driving it, %s",
    "gui.reikocars.collection.carried": "Being carried, %s",
    "gui.reikocars.collection.impounded": "Impounded, %s",
    "gui.reikocars.collection.far": "%s, %s owners",
    "gui.reikocars.collection.far.one": "%s, one owner",
    "gui.reikocars.collection.last_driver": "Last driven by %s",
    "gui.reikocars.collection.read": "Logbook",
    "gui.reikocars.collection.read.hint": "Open its logbook",
    "gui.reikocars.collection.flash": "Flash Lights",
    "gui.reikocars.collection.flash.hint": "Flash its lights, to see which one it is",
    "gui.reikocars.collection.lower": "Bring It Down",
    "gui.reikocars.collection.lower.hint": "Bring it down off its storage lift, if you're within 48 blocks of it",
    "gui.reikocars.collection.take": "Take Key",
    "gui.reikocars.collection.take.hint": "Take its key off the hook",
    "gui.reikocars.collection.shared": "Anybody can use it",
    "gui.reikocars.collection.private": "Only you can use it",
    "gui.reikocars.collection.share.hint": "Click to change who can hang up keys, take them and see this list",
    # What's written in it. Each is given a number, what it's about and who did it, in that order.
    "log.reikocars.started": "%2$s started this logbook",
    "log.reikocars.new": "Brand new, for %2$s",
    "log.reikocars.frame": "%2$s put down a bare frame",
    "log.reikocars.found": "%2$s found it, a wreck",
    "log.reikocars.built": "Finished! %3$s built it",
    "log.reikocars.restored": "%3$s restored it",
    "log.reikocars.bought": "%2$s bought it from %3$s for %1$s",
    "log.reikocars.traded": "%2$s took it from %3$s in part exchange",
    "log.reikocars.repossessed": "%2$s took it back from %3$s, who owed for it",
    "log.reikocars.given": "%3$s gave it to %2$s",
    "log.reikocars.rented": "Rented to %2$s",
    "log.reikocars.impounded": "Impounded",
    "log.reikocars.released": "Out of the impound lot",
    "log.reikocars.plate": "New plate: %2$s",
    "log.reikocars.service": "%2$s",
    "log.reikocars.bodywork": "Bodywork on %2$s",
    "log.reikocars.engine": "Engine fitted: %2$s",
    "log.reikocars.parts": "Fitted: %2$s",
    "log.reikocars.parts.more": "Fitted %1$s parts, down to the %2$s",
    "log.reikocars.stripped": "Taken off: %2$s",
    "log.reikocars.stripped.more": "Took off %1$s parts, down to the %2$s",
    "log.reikocars.paint": "Painted: %2$s",
    "log.reikocars.wrap": "Wrap: %2$s",
    "log.reikocars.tuned": "Tuned: %2$s",
    "log.reikocars.welded": "Cut and welded: %2$s",
    "log.reikocars.dyno": "Made %1$s hp on a dyno",
    "log.reikocars.crash": "Crashed at %1$s, %2$s first",
    "log.reikocars.flattened": "Flattened!",
    "log.reikocars.blown": "Blew its engine up: %2$s",
    "log.reikocars.snapped": "Snapped at a weld",
    "log.reikocars.race": "%3$s won a race in it, in %2$s",
    "log.reikocars.drift": "Its best drift yet: %1$s",
    "log.reikocars.miles": "%1$s on the clock!",
    "log.reikocars.note": "\u201c%2$s\u201d",
    "log.reikocars.crash.front": "nose",
    "log.reikocars.crash.back": "tail",
    "log.reikocars.crash.left": "left side",
    "log.reikocars.crash.right": "right side",
    "log.reikocars.side": "%s: %s",
    "log.reikocars.livery": "a new design",
    "log.reikocars.livery_off": "its design came off",
    "log.reikocars.stripes": "%s pinstripes, by hand",
    "log.reikocars.stripes_one": "a pinstripe, by hand",
    "log.reikocars.stripes_off": "its pinstripes came off",
    "log.reikocars.wrap_on": "%s",
    "log.reikocars.wrap_off": "taken off",
    "log.reikocars.welded_plain": "back in one piece",
    "log.reikocars.cut_in_two": "in two",
}


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(data, indent=2) + "\n")


def icon(text):
    rows = text.strip("\n").split("\n")
    out = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(rows):
        for x, c in enumerate(row[:16]):
            if c != ".":
                out[y, x] = (*TONES[c], 255)
    return out


def tagged(path, *names):
    """Puts these in a tag that has other things in it already."""
    path = RES + "/data/" + path
    had = json.load(open(path)) if os.path.exists(path) else {"values": []}
    had["values"] += ["reikocars:" + n for n in names if "reikocars:" + n not in had["values"]]
    write(path, had)


def crafted(name, count=1, category="misc", **how):
    shape = "shaped" if "pattern" in how else "shapeless"
    write(DATA + "/recipe/%s.json" % name, {"type": "minecraft:crafting_" + shape, "category": category, **how, "result": {"count": count, "id": "reikocars:" + name}})


def dropped(name, **when):
    conditions = [{"condition": "minecraft:survives_explosion"}]
    if when:
        conditions.append({"condition": "minecraft:block_state_property", "block": "reikocars:" + name, "properties": when})
    write(DATA + "/loot_table/blocks/%s.json" % name, {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": "reikocars:" + name}], "conditions": conditions}],
        "random_sequence": "reikocars:blocks/" + name})


def said():
    """All the texts, together, after the car lift's."""
    path = ASSETS + "/lang/en_us.json"
    out = {}
    for key, text in json.load(open(path)).items():
        if key not in TEXTS:
            out[key] = text
        if key == "lift.reikocars.underneath":
            out.update(TEXTS)
    assert "storage.reikocars.no_room" in out
    with open(path, "w") as f:
        f.write(json.dumps(out, indent=2, ensure_ascii=False) + "\n")


def main():
    Image.fromarray(icon(LOGBOOK)).save(ASSETS + "/textures/item/logbook.png", optimize=True)
    write(ASSETS + "/models/item/logbook.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/logbook"}})
    write(ASSETS + "/models/item/key_rack.json", {"parent": "reikocars:block/key_rack", "display": {"gui": {"rotation": [14, 158, 0], "translation": [-2.8, 0, 0], "scale": [1.0, 1.0, 1.0]}}})
    turns = (("north", 0), ("east", 90), ("south", 180), ("west", 270))
    write(ASSETS + "/blockstates/key_rack.json", {"variants": {"facing=" + f: {"model": "reikocars:block/key_rack"} | ({"y": y} if y else {}) for f, y in turns}})
    # A post's slot, to the north of its model, faces the deck: to the right of the way in for the near posts, and to the left for the others.
    posts = {}
    for f, y in turns:
        for corner in range(4):
            for part in ("foot", "panel", "shaft", "top"):
                model = {"foot": "main" if corner == 0 else "foot", "panel": "controls" if corner == 0 else "shaft"}.get(part, part)
                turn = (y + (270 if corner & 1 else 90)) % 360
                posts["corner=%d,facing=%s,part=%s" % (corner, f, part)] = {"model": "reikocars:block/storage_lift_" + model} | ({"y": turn} if turn else {})
    write(ASSETS + "/blockstates/storage_lift.json", {"variants": posts})
    dropped("storage_lift", corner="0", part="foot")
    dropped("key_rack")
    crafted("storage_lift", key={
        "I": {"tag": "c:storage_blocks/iron"}, "P": {"item": "minecraft:piston"}, "G": {"tag": "c:gears/iron"}, "H": {"item": "minecraft:heavy_weighted_pressure_plate"},
        "O": {"tag": "c:dyes/orange"}}, pattern=["IOI", "PHP", "IGI"])
    crafted("key_rack", key={"P": {"tag": "minecraft:planks"}, "N": {"tag": "c:nuggets/gold"}}, pattern=["PPP", "NNN", "PPP"])
    crafted("logbook", ingredients=[{"item": "minecraft:book"}, {"item": "reikocars:blank_key"}])
    tagged("minecraft/tags/block/mineable/pickaxe.json", "storage_lift")
    tagged("minecraft/tags/block/mineable/axe.json", "key_rack")
    said()


if __name__ == "__main__":
    main()
