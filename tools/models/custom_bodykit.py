"""Where grilles, bumpers and spoilers made at a Body Kit Bench go: how big every front, rear and trunk there is, for the ones that go on it.

    python3 tools/models/custom_bodykit.py        writes data/reikocars/custom/bodykit.json

There's no part to bake here: whatever somebody's designed, the game makes the shape of it itself (bodykit/KitShapes.java), out of the numbers
given here. A few fronts and rears are bent once they've been made (see BENDS in custom_dims.py). What that does is written down as well, as how
far it moves each point of a grid: `x`, `y` and `z` are where the first is, how far apart they are and how many; then every point's own move,
across and up, with x going the quickest and z the slowest. (Nothing's moved along the car, and one side's as the other.)"""
import json
import os

import numpy as np

import custom
import custom_dims as D
import kit

GRID = dict(x=(0.0, 1.5, 13), y=(-2.0, 2.5, 9))


def bent(kind, variant, arg, z0, z1):
    """The grid for one, from z0 to z1, or nothing if it stays as it's made."""
    bend = D.BENDS.get((kind, variant)) or getattr(arg, "bend", None)
    if bend is None:
        return {}
    n = 9
    axes = dict(GRID, z=(round(z0, 3), round((z1 - z0) / (n - 1), 4), n))
    x, y, z = (np.array([a + b * i for i in range(c)]) for a, b, c in (axes["x"], axes["y"], axes["z"]))
    points = np.array([[i, j, k] for k in z for j in y for i in x], float)
    moved = bend(points) - points
    assert np.abs(moved[:, 2]).max() < 1e-6, "%s %s is bent along the car as well" % (kind, variant)
    return {"bend": {"axes": axes, "by": [round(float(q), 3) for q in moved[:, :2].reshape(-1)]}}


def front(variant, f):
    s = f.size
    return dict(W=s.W, sill=s.sill, len=f.len, join=round(f.join, 3), lo=f.lo, hi=f.hi, gw=f.gw, nose=f.nose) | bent("front", variant, f, -f.len - 6.0, -f.len + 6.0)


def rear(variant, r):
    s = r.size
    # How far round its sides a bumper can go before it's in the way of a wheel.
    return dict(W=s.W, sill=s.sill, len=r.len, join=round(min(6.0, r.len - r.arch1 - 0.4), 3), deck=r.deck) | bent("rear", variant, r, r.len - 7.0, r.len + 6.0)


def tail(variant, s):
    slim = D.BENDS.get(("tail", variant))
    return dict(W=round(float(slim(np.array([[s.W, 0.0, 0.0]]))[0, 0]), 3) if slim else s.W, belt=s.belt)


if __name__ == "__main__":
    out = {"front": {v: front(v, f) for v, f in custom.variants("front").items()}, "rear": {v: rear(v, r) for v, r in custom.variants("rear").items()},
           "tail": {v: tail(v, s) for v, s in custom.variants("tail").items()}}
    path = os.path.join(kit.ROOT, "src/main/resources/data/reikocars/custom/bodykit.json")
    open(path, "w").write(json.dumps(out).replace('}, "', '},\n"') + "\n")
    print(", ".join("%d of %s" % (len(one), kind) for kind, one in out.items()), os.path.getsize(path), "bytes")
