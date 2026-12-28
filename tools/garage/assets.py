"""Draws the garage remote and writes the garage doors' and button's block states, models, loot tables and recipes.

The doors' textures come from tools/models/doors.py, and the button's model from tools/models/roadside.py.

Run from the repository root: python3 tools/garage/assets.py
"""
import json
import os
from PIL import Image

ROOT = "src/main/resources"
ASSETS = f"{ROOT}/assets/reikocars"
DATA = f"{ROOT}/data/reikocars"


def save(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def gray(v, a=255):
    return (v, v, v, a)


# ---- textures ----

def remote():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    body = (52, 56, 62, 255)
    edge = (30, 32, 36, 255)
    for x in range(4, 12):
        for y in range(3, 15):
            img.putpixel((x, y), body)
    for x in range(4, 12):
        img.putpixel((x, 3), edge)
        img.putpixel((x, 14), edge)
    for y in range(3, 15):
        img.putpixel((4, y), edge)
        img.putpixel((11, y), edge)
    for corner in ((4, 3), (11, 3), (4, 14), (11, 14)):
        img.putpixel(corner, (0, 0, 0, 0))
    # the keyring loop
    for p in ((7, 0), (8, 0), (6, 1), (9, 1), (6, 2), (9, 2)):
        img.putpixel(p, (170, 172, 178, 255))
    # the red light, and two big buttons
    img.putpixel((7, 5), (230, 60, 50, 255))
    img.putpixel((8, 5), (230, 60, 50, 255))
    for top in (7, 10):
        for x in range(6, 10):
            for y in range(top, top + 2):
                img.putpixel((x, y), (190, 194, 200, 255))
        for x in range(6, 10):
            img.putpixel((x, top + 1), (150, 154, 160, 255))
    return img


# ---- models and states ----

def door_models(name, front, back):
    face = lambda tex, uv=None: dict({"texture": tex, "tintindex": 0}, **({"uv": uv} if uv else {}))
    write(f"{ASSETS}/models/block/{name}.json", {
        "parent": "block/block",
        "textures": {"front": f"reikocars:block/{front}", "back": f"reikocars:block/{back}", "particle": f"reikocars:block/{front}"},
        "elements": [{
            "from": [0, 0, 6.5], "to": [16, 16, 9.5],
            "faces": {
                "south": face("#front"),
                "north": face("#back"),
                "up": face("#back", [0, 0, 16, 3]),
                "down": face("#back", [0, 13, 16, 16]),
                "east": face("#back", [0, 0, 3, 16]),
                "west": face("#back", [13, 0, 16, 16]),
            },
        }],
    })
    # A panel of a finished door: drawn by the door, so no faces of its own.
    write(f"{ASSETS}/models/block/{name}_part.json", {"textures": {"particle": f"reikocars:block/{front}"}})
    rot = {"south": 0, "west": 90, "north": 180, "east": 270}
    variants = {}
    for facing, y in rot.items():
        for part in ("single", "anchor", "member"):
            model = f"reikocars:block/{name}" if part == "single" else f"reikocars:block/{name}_part"
            v = {"model": model}
            if y and part == "single":
                v["y"] = y
            variants[f"facing={facing},part={part}"] = v
    write(f"{ASSETS}/blockstates/{name}.json", {"variants": variants})
    # Flat in the hand and the inventory, as a door is: a panel's face, painted.
    write(f"{ASSETS}/models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"reikocars:block/{front}"}})


def button_states():
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in rot.items():
        for powered in ("false", "true"):
            v = {"model": "reikocars:block/garage_button" + ("_pressed" if powered == "true" else "")}
            if y:
                v["y"] = y
            variants[f"facing={facing},powered={powered}"] = v
    write(f"{ASSETS}/blockstates/garage_button.json", {"variants": variants})


def loot(name):
    write(f"{DATA}/loot_table/blocks/{name}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"reikocars:{name}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"reikocars:blocks/{name}",
    })


def recipes():
    write(f"{DATA}/recipe/garage_door.json", {
        "type": "minecraft:crafting_shaped", "category": "building",
        "pattern": ["IPI", "IPI"],
        "key": {"I": {"tag": "c:ingots/iron"}, "P": {"tag": "minecraft:planks"}},
        "result": {"id": "reikocars:garage_door", "count": 4},
    })
    write(f"{DATA}/recipe/roller_shutter.json", {
        "type": "minecraft:crafting_shaped", "category": "building",
        "pattern": ["NIN", "NIN"],
        "key": {"I": {"tag": "c:ingots/iron"}, "N": {"tag": "c:nuggets/iron"}},
        "result": {"id": "reikocars:roller_shutter", "count": 4},
    })
    write(f"{DATA}/recipe/garage_remote.json", {
        "type": "minecraft:crafting_shapeless", "category": "redstone",
        "ingredients": [{"tag": "c:ingots/iron"}, {"tag": "c:dusts/redstone"}, {"tag": "minecraft:buttons"}],
        "result": {"id": "reikocars:garage_remote", "count": 1},
    })
    write(f"{DATA}/recipe/garage_button.json", {
        "type": "minecraft:crafting_shapeless", "category": "redstone",
        "ingredients": [{"item": "minecraft:stone_button"}, {"tag": "c:dusts/redstone"}, {"tag": "c:nuggets/iron"}],
        "result": {"id": "reikocars:garage_button", "count": 1},
    })


def main():
    save(remote(), f"{ASSETS}/textures/item/garage_remote.png")
    door_models("garage_door", "garage_door", "garage_door_back")
    door_models("roller_shutter", "roller_shutter", "roller_shutter")
    button_states()
    write(f"{ASSETS}/models/item/garage_remote.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "reikocars:item/garage_remote"}})
    for name in ("garage_door", "roller_shutter", "garage_button"):
        loot(name)
    recipes()


if __name__ == "__main__":
    main()
