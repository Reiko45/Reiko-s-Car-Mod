"""Where everything that's serviced is on each engine: python3 tools/service/spots.py

Writes data/reikocars/custom/service.json, which com.reiko.cars.service.Spots reads. In the engine's own pixels, as custom_mech.py has
them: the middle of the crank at x 0, the sump at y 0, the front to -z. It's measured off the engines' own shapes, so run it again after
changing one:

    plugs     for each cylinder, the front one first: where its plug screws in, and the way that sticks out. (On a V, the left bank's
              are 1, 3, 5... and the right one's 2, 4, 6..., as they're counted on a real one.) Diesels' are glow plugs.
    coils     what sparks each of them, on top
    belt      the front of the belt: its middle, and how far across
    filter, filler, dipstick, drain
"""
import json
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "../models"))

import bike_dims as B  # noqa: E402
import custom  # noqa: E402
import custom_bike_engine as BE  # noqa: E402
import custom_engine as E  # noqa: E402
import custom_mech as C  # noqa: E402

OUT = os.path.join(HERE, "../../src/main/resources/data/reikocars/custom/service.json")


def pieces(known, id, variant):
    """Everything in a part's shape, by name: [(the middle, the ends along x)]."""
    m = custom.Part(id)
    arg = custom.variants(known[id][0])[variant]
    known[id][1](m) if arg is None else known[id][1](m, arg)
    out = {}
    for c in m.cubes:
        M = c.matrix()
        lo, hi = (M @ np.append(p, 1.0) for p in (c.lo, c.hi))
        ends = [(M @ np.array([x, *((c.lo + c.hi) / 2)[1:], 1.0]))[:3] for x in (c.lo[0], c.hi[0])]
        out.setdefault(c.name, []).append(((lo[:3] + hi[:3]) / 2, ends))
    return out


def middle(ps):
    return np.mean([p for p, _ in ps], axis=0)


def far(ps):
    pts = np.array([e for _, ends in ps for e in ends])
    return pts.min(0), pts.max(0)


def plugs(f):
    """A car engine's, from the block it's built on."""
    if f.kind == "rotary":
        return [((2.1, 4.0, z), (1.0, 0.18, 0.0)) for z in (-1.45, 0.88)], [((-0.7, 5.6, z), None) for z in (-1.45, 0.88)]
    out, coils = [], []
    for i in range(len(f.zs)):
        for b in f.banks:
            x = b.s * (b.hw - 0.3)
            a, e = b.at(x, b.deck + b.hh * 0.72), b.at(x + b.s * 0.7, b.top + 0.18)
            if f.diesel:  # low in the side of the head, across from the injectors
                a, e = b.at(b.s * b.hw, b.deck + b.hh * 0.78), b.at(b.s * (b.hw + 0.8), b.deck + b.hh * 0.78 + 0.35)
            way = np.array([e[0] - a[0], e[1] - a[1], 0.0])
            out.append(((*a, b.zs[i]), tuple(way / np.linalg.norm(way))))
            coils.append(((*b.at(0, b.top + b.ch + 0.05), b.zs[i]), None))
    return out, coils


def flathead():
    """The Flathead V8's, which only comes in one piece: straight up out of its heads (custom_rods.py)."""
    c, out, coils = math.sqrt(0.5), [], []
    for i in range(4):
        z = -3.9 + (i + 0.5) * 1.95 + 0.5
        for s in (-1, 1):
            out.append(((s * 3.7 * c, 1.4 + 3.7 * c, z), (s * c, c, 0.0)))
            coils.append(((s * 5.0 * c, 1.4 + 5.0 * c, z), None))
    return out, coils


def main():
    known = custom.books()
    engines = {}

    def put(id, **spots):
        def flat(v):
            return [round(float(q), 3) for q in v]
        engines[id] = {k: [flat([*at, *(way or ())]) for at, way in v] if isinstance(v, list) else flat(v) for k, v in spots.items()}

    for name in C.ENGINES:
        if "electric" in name:
            continue
        f = E.FAMILIES.get(name[7:])
        ps, cs = plugs(f) if f else flathead()
        # In one piece.
        q = pieces(known, name, "one")
        lo, hi = far(q["belt"])
        pan = far(q["oil_pan"])
        put(name, plugs=ps, coils=cs, belt=(*((lo + hi) / 2)[:2], lo[2], (hi - lo)[:2].max() / 2), filter=max((e for _, ends in q["oil_filter"] for e in ends), key=lambda e: e[0]),
            filler=max((e for _, ends in q["oil_cap"] for e in ends), key=lambda e: e[1]), dipstick=q["dipstick"][-1][0] if "dipstick" in q else (2.0, 5.0, 2.0),
            drain=(0.0, pan[0][1], pan[1][2] - 1.6))
        if not f:
            continue
        # And built up by hand on the bare block: what's on it is much the same, a little further forward.
        cap = f.banks[0].at(0, f.banks[0].top + f.banks[0].ch + 0.35) if f.banks else (-2.3, 6.4)
        z0 = f.banks[0].z0 + 1.15 if f.banks else -2.3
        put("block_" + f.id, plugs=ps, coils=cs, belt=(*((lo + hi) / 2)[:2], lo[2] - 0.36, (hi - lo)[:2].max() / 2), filter=(f.half + 1.2, 1.95, -f.h * 0.3 - 1.0),
            filler=(*cap, z0), dipstick=(-f.half - 0.6, 5.55, f.h - 1.2), drain=(0.0, -0.5, f.h - 2.2))
    # The same on one somebody's cast themselves, before it's stretched to their own size: some sorts don't come any other way.
    for name, f in E.CASTABLE.items():
        ps, cs = plugs(f)
        r = 0.9 + 0.432 * f.half
        put("cast_" + name, plugs=ps, coils=cs, belt=(r - 1.2, {"inline": 3.55 + 0.45 * (f.banks[0].top - 5.3) * 0.8, "vee": 3.475}.get(f.kind, 3.25), -f.h - 0.78, r), filter=(f.half + 1.2, 1.95, -f.h * 0.3 - 1.0),
            filler=(*f.banks[0].at(0, f.banks[0].top + f.banks[0].ch + 0.35), f.banks[0].z0 + 1.15), dipstick=(-f.half - 0.6, 5.55, f.h - 1.2), drain=(0.0, -0.5, f.h - 2.2))
    for id, e in B.GAS.items():
        q = pieces(known, id, "one")
        # (Where the leads end is where the plugs are.)
        ps = []
        for x, y, z in e.plugs:
            way = (0, 0, -1) if id == "engine_mower" else (math.copysign(1, x), 0, 0) if e.side or id in ("engine_thumper", "engine_flat_four", "engine_sand_v8") else (0, 1, 0)
            ps.append(((x, y, z), way))
        if "oil_filter" in q:
            filt = min((end for _, ends in q["oil_filter"] for end in ends), key=lambda p: p[2])
        else:
            filt = (e.wide * 0.6, 1.4, -e.half - 0.2)
        # (Built up from its case, or from one somebody's cast, it's all where it is on the one in one piece.)
        for each in (id, *(["block_" + id[7:]] if id[7:] in BE.FAMILIES else []), *(["cast_" + id[7:]] if id[7:] in BE.CASTABLE else [])):
            put(each, plugs=ps, coils=[((x * 0.8, y + 1.1, z + 0.9), None) for x, y, z in e.plugs], filter=filt, filler=(e.wide + 0.1, 3.7, e.half * 0.55), dipstick=(e.wide + 0.1, 2.3, e.half * 0.75),
                drain=(0.0, 0.1, 0.4))
    # A tractor's own two (farm_wheels.py): a V-twin with its plugs up in its heads, and two cylinders lying down with theirs in front.
    s, c = math.sin(math.radians(50)), math.cos(math.radians(50))
    ps = [((q * 6.1 * s, 2.0 + 4.1 * c, -1.1), (q * s, c, 0.0)) for q in (-1, 1)]
    put("farm_engine_twin", plugs=ps, coils=[((q * 1.8, 5.2, -1.6), None) for q in (-1, 1)], belt=(0.0, 2.3, -2.95, 1.6), filter=(-3.8, 1.2, 0.8), filler=(1.0, 2.6, 2.3), dipstick=(3.2, 4.4, 1.6),
        drain=(0.0, 0.0, 1.0))
    put("farm_engine_popper", plugs=[((q * 1.3, 5.2, -4.4), (0.0, 1.0, 0.0)) for q in (-1, 1)], coils=[((q * 0.6, 6.1, 0.2), None) for q in (-1, 1)], belt=(3.3, 2.8, 0.0, 2.0), filter=(2.6, 1.2, -2.6),
        filler=(1.6, 6.4, 2.6), dipstick=(-1.6, 5.4, 2.8), drain=(0.0, 0.0, 2.4))
    lines = ",\n".join('"%s": %s' % (k, json.dumps(v)) for k, v in engines.items())
    open(OUT, "w").write("{\n" + lines + "\n}\n")
    print(len(engines), "engines")


if __name__ == "__main__":
    main()
