"""Where lights made at a Lamp Bench go: the room there is for them on every front and rear.

    python3 tools/models/custom_lamps.py        writes data/reikocars/custom/lamps.json

There's no part to bake here: whatever somebody's designed, the game makes the shape of it itself (glass/LampShapes.java), in the place
given here. That's for the lamp on the side where x is more than 0: how far out it starts and ends, how low and how high, and how far
forward or back the nose or the tail is there. (They're all flat, and look straight ahead or behind.)"""
import json
import os

import numpy as np

import custom
import custom_dims as D
import kit


def place(kind, variant, arg):
    """x0, x1, y0, y1 and z, bent the way everything on that front or rear is, or None if it's never got lights."""
    goes = D.goes({"front": "lights_round", "rear": "taillights_block"}[kind], kind, variant, arg)
    if not goes:
        return None
    shift, what = goes[0]
    if kind == "front":
        y0, y1 = (what.y0, what.y1) if what.open else (what.lo, what.hi)
        x0, x1, z = what.l0, what.l1, -what.len
    else:
        x0, x1, y0, y1, z = what.t0, what.t1, what.lo, what.hi, what.len
    points = np.array([[x, y, z] for x in (x0, x1) for y in (y0, y1)], float)
    bend = D.BENDS.get((kind, variant)) or getattr(arg, "bend", None)
    if bend is not None:
        points = bend(points)
    lo, hi = points.min(0), points.max(0)
    assert hi[2] - lo[2] < 0.05, "%s %s isn't flat there" % (kind, variant)
    return [round(float(q), 3) for q in (lo[0], hi[0], lo[1], hi[1], lo[2] + shift)]


if __name__ == "__main__":
    out = {kind: {v: p for v, arg in custom.variants(kind).items() if (p := place(kind, v, arg))} for kind in ("front", "rear")}
    path = os.path.join(kit.ROOT, "src/main/resources/data/reikocars/custom/lamps.json")
    open(path, "w").write(json.dumps(out).replace('], "', '],\n"').replace('}, "', '},\n"') + "\n")
    print("%d fronts, %d rears" % (len(out["front"]), len(out["rear"])))
