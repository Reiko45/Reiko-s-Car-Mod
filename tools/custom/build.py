"""Writes the game's files for custom cars from the table in partslist.py: what the parts do, how the Parts Bench makes them, their
item models and their names.

    python3 tools/custom/build.py

The parts' shapes come from tools/models/custom.py, and their pictures from icons.py here.
"""
import json
import os
import re

import bodykitlist
import springlist
import partslist as P

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources")
LANG = RES + "/assets/reikocars/lang/en_us.json"


def write(path, data):
    path = os.path.join(RES, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def materials(text):
    out = []
    for item in text.split(", "):
        n, what = item.split()
        id = P.MATERIALS[what]
        out.append({"tag": id[1:], "count": int(n)} if id[0] == "#" else {"item": id, "count": int(n)})
    return out


def value(text):
    """What a part made of these is worth in dollars, as junk, stock, sport and race: com.reiko.cars.custom.PartRecipe says what the
    grades take."""
    cost = [(int(n), P.VALUES[what]) for n, what in (item.split() for item in text.split(", "))]
    every = sum(n for n, _ in cost)
    stock = sum(n * each for n, each in cost)
    sport = stock + (1 + every // 16) * P.VALUES["gold_gear"]
    race = sport + (1 + every // 20) * P.VALUES["diamond_gear"]
    return [round(v, 2) for v in (sum((n + 1) // 2 * each for n, each in cost), stock, sport, race)]


def clear(folder):
    folder = os.path.join(RES, folder)
    for f in os.listdir(folder) if os.path.isdir(folder) else ():
        os.remove(os.path.join(folder, f))


def painted(id):
    return os.path.exists(os.path.join(RES, "assets/reikocars/textures/item/part/%s_paint.png" % id))


# What each material's worth in iron ingots, for what a part's scrap is worth.
IRON = {"iron": 1, "iron_block": 9, "nugget": 1 / 9, "bars": 6 / 16, "chain": 11 / 9, "piston": 1, "bucket": 3, "iron_gear": 4, "tire": 0}


def scrappable(id, cost):
    """Whether it can go in a blast furnace for a piece of scrap: only what takes more iron than that to make, even as junk."""
    if P.kind(id) in ("tire", "seats", "steering_wheel", "dashboard", "windshield", "underglow", "deck", "trailer_top", "speakers", "subwoofer", "amplifier",
                      "fuse_box", "switch_panel", "backup_camera", "shifter", "gauges", "charm", "hydraulic_pumps", "ornament", "climate", "wipers", "radar", "graphics", "pack_manager", "charge_port",
                      "alarm", "immobilizer", "remote_start", "dash_screen", "dashcam", "cruise_control", "lane_camera", "park_assist", "summon", "brake_balance",
                      "bed", "cupboards", "nook", "menu_board", "awning", "engine_computer", "belts", "airbags", "snorkel", "water_tank", "drawers", "guidance", "bagger", "work_light", "blower_belt", "bottle_warmer", "nitrous_controller"):
        return False
    return sum((int(item.split()[0]) + 1) // 2 * IRON.get(item.split()[1], 0) for item in cost.split(", ")) >= 1


def covered(id):
    """Whether any of it is upholstered."""
    folder = os.path.join(RES, "assets/reikocars/custom", id)
    return os.path.isdir(folder) and any(f.endswith(".cover.png") for f in os.listdir(folder))


def item_model(id):
    layers = ("%s_paint" % id, "%s_rest" % id) if painted(id) else (id,)
    return {"parent": "minecraft:item/generated", "textures": {"layer%d" % i: "reikocars:item/part/" + t for i, t in enumerate(layers)}}


def main():
    table = []
    names = {}
    clear("data/reikocars/recipe/parts")
    for id, (name, mass, cost, line) in (P.FRAMES | P.TRAILERS).items():
        write("data/reikocars/recipe/parts/%s.json" % id, {"type": "reikocars:part_fabrication", "materials": materials(cost), "result": {"id": "reikocars:" + id}})
        write("assets/reikocars/models/item/%s.json" % id, {"parent": "reikocars:item/custom_car"})
        names["item.reikocars." + id] = name
        names["entity.reikocars." + id] = P.CAR_NAMES[id]
        names["item.reikocars." + id + ".about"] = line
    for id, (name, mass, cost, stats, line) in P.PARTS.items():
        table.append({"id": id, "kind": P.kind(id), "mass": mass, "value": value(cost), "stats": stats} | ({"cover": P.cover(id)} if covered(id) or id in ("seat_handmade", "saddle_handmade") else {}))
        if id not in P.ELSEWHERE and id not in P.BY_HAND:
            write("data/reikocars/recipe/parts/%s.json" % id, {"type": "reikocars:part_fabrication", "materials": materials(cost), "result": {"id": "reikocars:" + id}})
        model = item_model(id)
        if P.kind(id) == "rim":  # with a tire on it, it's drawn as it is
            model["overrides"] = [{"predicate": {"reikocars:mounted": 1}, "model": "reikocars:item/mounted_wheel"}]
        if id in P.BY_HAND:
            model = {"parent": "reikocars:item/" + ("cast_engine" if id == "block_handmade" else "mounted_wheel" if P.kind(id) in ("rim", "tire", "brake", "headers", "tank", "muffler", "springs", "shocks", "suspension") or id in ("bars_handmade", "fairing_handmade", "tail_handmade", "saddle_handmade", "windings_handmade", "rotor_handmade", "module_handmade") else "own_glass")}
        if id.startswith("block_"):  # with all its parts in it, it looks like an engine, and it's called one
            if id not in P.BY_HAND:  # (one that somebody's cast is drawn as it is)
                write("assets/reikocars/models/item/%s_built.json" % id, item_model(id + "_built"))
                model["overrides"] = [{"predicate": {"reikocars:built": 1}, "model": "reikocars:item/%s_built" % id}]
            names["item.reikocars." + id + ".built"] = "Cast Engine" if id in P.BY_HAND else P.PARTS[id.replace("block_", "engine_")][0]
        elif id in P.BUILT:  # and so do a gearbox, a driveline, an axle and a turbo
            write("assets/reikocars/models/item/%s_built.json" % id, item_model(id + "_built"))
            model["overrides"] = [{"predicate": {"reikocars:built": 1}, "model": "reikocars:item/%s_built" % id}]
            names["item.reikocars." + id + ".built"] = P.BUILT[id]
        write("assets/reikocars/models/item/%s.json" % id, model)
        names["item.reikocars." + id] = name
        names["item.reikocars." + id + ".about"] = line
    for k, name in P.KIND_NAMES.items():
        names["part_kind.reikocars." + k] = name
    names |= {"part_kind.reikocars.battery_pack": "Battery Packs", "part_kind.reikocars.electric_motor": "Electric Motors"}  # (kinds of tank and engine: see CustomPart)
    write("data/minecraft/tags/item/dyeable.json", {"values": ["reikocars:" + id for id in P.PARTS if painted(id) or id in ("rim_handmade", "brake_handmade", "headers_handmade", "tank_handmade", "bars_handmade", "fairing_handmade", "tail_handmade", "saddle_handmade", "lights_handmade", "taillights_handmade", "dash_handmade", "block_handmade", "muffler_handmade", "cage_handmade", *bodykitlist.PARTS, *springlist.BY_HAND)]})
    write("data/reikocars/tags/item/scrappable.json", {"values": ["reikocars:" + id for id, part in P.PARTS.items() if scrappable(id, part[2])]})
    # All of a kind together, whatever order the table has them in: that's how the bench lists them.
    kinds = list(dict.fromkeys(part["kind"] for part in table))
    table.sort(key=lambda part: kinds.index(part["kind"]))
    path = os.path.join(RES, "data/reikocars/custom/parts.json")
    with open(path, "w") as f:
        frames = json.dumps({id: {"mass": mass, "value": value(cost)[1]} for id, (_, mass, cost, _) in (P.FRAMES | P.TRAILERS).items()})
        f.write('{"frames": ' + frames + ',\n"parts": [\n' + ",\n".join(json.dumps(p) for p in table) + "\n]}\n")
    # The names go in the language file, in place of the ones written there before, and new ones at the end of it.
    text = open(LANG).read()
    lang = json.loads(text)
    old = re.compile(r"(item|entity)\.reikocars\.(%s)(\.about|\.built)?$|part_kind\.reikocars\." % "|".join(list(P.PARTS) + list(P.FRAMES) + list(P.TRAILERS)))
    lang = {k: names.get(k, v) for k, v in lang.items() if k in names or not old.match(k)} | names
    # (Every line that says what it did is left just as it was written.)
    before = {json.loads(k): v for k, v in re.findall(r'^  ("(?:[^"\\\\]|\\\\.)*"): (".*"),?$', text, re.M)}
    lines = ("  %s: %s" % (json.dumps(k), before[k] if k in before and json.loads(before[k]) == v else json.dumps(v)) for k, v in lang.items())
    open(LANG, "w").write("{\n" + ",\n".join(lines) + "\n}\n")
    print(len(table), "parts,", len(P.FRAMES), "frames,", len(P.TRAILERS), "trailer frames")


if __name__ == "__main__":
    main()
