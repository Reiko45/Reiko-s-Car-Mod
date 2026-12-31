"""Writes down how big each cabin custom cars have is inside, for whoever bends a roll cage to fit one: data/reikocars/custom/cabins.json.

    python3 tools/cages/cabins.py

Run it again when there's a new cabin (or one's been reshaped) in tools/models/custom_dims.py. Everything's in pixels, z from the cowl to the back.
"""
import json
import os
import sys

ROOT = os.path.join(os.path.dirname(__file__), "..", "..")
sys.path.insert(0, os.path.join(ROOT, "tools", "models"))
import custom_dims as D

OUT = os.path.join(ROOT, "src", "main", "resources", "data", "reikocars", "custom", "cabins.json")


def cabin(c):
    s = c.size
    r = lambda *all: [round(float(v), 3) for v in all]
    wheel = (-D.seat_x(s), min(s.seat + 6.2, s.belt + 0.6), max(6.0, c.rows[0] - 6.0))
    return {
        "long": round(c.len, 3), "rows": r(*c.rows), "seat": r(D.seat_x(s), s.seat), "wheel": r(*wheel),
        # The windshield: how far back its top is, and how high; and where the front doors begin and end.
        "windshield": r(*c.head), "doorway": r(c.door0, D.DOORS[c.id + "f"].z1),
        "floor": s.floor, "belt": s.belt, "eave": s.eave, "roof": s.roof, "low": s.xb, "high": s.xr, "wide": s.W}


if __name__ == "__main__":
    with open(OUT, "w") as out:
        json.dump({id: cabin(c) for id, c in D.CABINS.items()}, out, indent=1)
        out.write("\n")
    print(len(D.CABINS), "cabins")
