"""What charging at home needs besides the chargers' shapes (tools/models/garage.py) and the cars' parts (tools/custom): block states, item
models, loot tables, recipes and tags.

    python3 tools/electric/assets.py
"""
import json
import os

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources")
ASSETS, DATA = RES + "/assets/reikocars", RES + "/data/reikocars"
TURNS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(data, indent=2) + "\n")


def tagged(path, *names):
    """Puts these in a tag that has other things in it already."""
    path = RES + "/data/" + path
    had = json.load(open(path)) if os.path.exists(path) else {"values": []}
    had["values"] += ["reikocars:" + n for n in names if "reikocars:" + n not in had["values"]]
    write(path, had)


def recipe(name, pattern, **key):
    write(DATA + "/recipe/%s.json" % name, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key, "result": {"count": 1, "id": "reikocars:" + name}})


def main():
    for name in ("home_charger", "fast_charger"):
        # `out` is while its plug's in somebody's hand, or in a car.
        write(ASSETS + "/blockstates/%s.json" % name, {"variants": {
            "facing=%s,out=%s" % (f, out): {"model": "reikocars:block/" + name + tail} | ({"y": y} if y else {})
            for out, tail in (("false", ""), ("true", "_out")) for f, y in TURNS}})
        write(ASSETS + "/models/item/%s.json" % name, {"parent": "reikocars:block/" + name})
        write(DATA + "/loot_table/blocks/%s.json" % name, {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "reikocars:" + name, "functions": [
                {"function": "minecraft:copy_components", "source": "block_entity", "include": ["reikocars:charger_energy"]}]}],
                "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "reikocars:blocks/" + name})
    iron, copper, redstone = {"tag": "c:ingots/iron"}, {"tag": "c:ingots/copper"}, {"tag": "c:dusts/redstone"}
    recipe("home_charger", ["IGI", "CRC", "IKI"], I=iron, G={"tag": "c:glass_panes"}, C=copper, R=redstone, K={"tag": "c:gears/iron"})
    recipe("fast_charger", ["CDC", "BHB", "CKC"], C={"tag": "c:storage_blocks/copper"}, D={"tag": "c:gems/diamond"}, B={"item": "reikocars:battery_pack"},
           H={"item": "reikocars:home_charger"}, K={"tag": "c:gears/gold"})
    tagged("minecraft/tags/block/mineable/pickaxe.json", "home_charger", "fast_charger")


if __name__ == "__main__":
    main()
