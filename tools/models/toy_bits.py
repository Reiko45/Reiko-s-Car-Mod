"""How a whole off-road toy goes together: the same sums as Layout.java's. What it's made of is in the other toy_*.py."""
import math

import bike_dims as B
import toy_dims as D
import toy_wheels
import toy_engines

GROUPS = {"arms": ("quad", "buggy", "sled"), "arms_rear": ("quad", "buggy"), "astride": ("quad", "sled"), "seated": ("kart", "buggy"), "tall": ("quad", "buggy", "sled"), "wheeled": ("quad", "kart", "buggy"),
          "quad": ("quad",), "kart": ("kart",), "buggy": ("buggy",), "sled": ("sled",), "": ("quad", "kart", "buggy", "sled")}


def variants(kind, group=""):
    """What a part is made once for: each frame ("toy"; or "toy:quad" and so on for some of them), wheel, engine..."""
    if kind == "toy":
        return {k: t for k, t in D.TOYS.items() if t.style in GROUPS[group]}
    return {"toy_wheel": D.WHEELS, "toy_brake": D.WHEELS | {"axle": "axle"}, "ski": {"ski": "ski"}, "skid_roller": toy_wheels.ROLLERS, "toy_link": {"s": "s"}, "toy_headers": toy_engines.HEADERS}[kind]


SLOTS = {"arms": "front_suspension", "stem": "steering", "swing": "rear_suspension", "bars": "steering_wheel", "wheel": "steering_wheel", "clocks": "dashboard", "lamp": "headlights", "brakelight": "taillights",
         "mudguard": "fenders", "tail": "rear_body", "tank": "fuel_tank", "pack": "fuel_tank", "saddle": "seats", "bucket": "seats", "panel": "skirts", "cargo": "roof_extra", "flyscreen": "windshield", "canopy": "roof",
         "whip": "spoiler", "wing": "spoiler", "guard": "roll_cage", "pegs": "pegs", "nose": "front_end", "engine": "engine", "gearbox": "transmission", "intake": "intake", "ignition": "ignition", "stator": "alternator",
         "turbo": "boost", "pipes": "exhaust", "final": "drivetrain", "radiator": "radiator", "battery": "battery", "nitrous": "nitrous", "pump": "fuel_pump", "mirror": "mirrors", "rim": "rim", "ski": "rim",
         "tire": "tire", "runner": "tire", "brake": "brakes", "sprocket": "differential", "underglow": "underglow", "skid": "rollers_left", "snowtrack": "track_left"}


def places(t):
    """Everything in toy_dims.places, and the taillights', which depend on the tail they're on."""
    out = D.places(t)
    try:
        import toy_body
    except ImportError:
        return out
    for tail, (y, z, tilt) in toy_body.tails(t).items():
        out["taillights_" + tail] = [("", 0, y, z, False, False, tilt)]
    return out


def pipe_ends(t, pipes):
    """Where an exhaust's pipes end on a frame."""
    import kit
    return [("back", *p) for p in toy_engines.PIPES[pipes](kit.Model(pipes, pipes), t)]


def pieces(t, parts):
    """[(id, variant, x, y, z, turned over, turned about, leaned back)] for frame t with `parts` on it."""
    at = places(t)
    by = {SLOTS[p.split("_")[0]]: p for p in parts}
    engine = B.ENGINES.get(by.get("engine"))
    out = [("toy_frame", *at["frame"][0])]
    for slot, id in by.items():
        if slot in ("engine", "intake", "ignition", "alternator", "boost", "exhaust"):
            _, x, y, z, *how = at["engine"][0]
            z -= engine.half * t.way
            if slot == "exhaust":
                v, a, b, c, *rest = at[slot][0]
                out.append((id, v, a, b, c + (t.longer(engine) if t.turned else 0.0), *rest))
                if engine.ports:
                    out.append(("toy_headers", engine.id + ("_out" if t.turned else ""), x, y, z, *how))
            else:
                out.append((id, "one" if slot == "engine" else engine.id, x, y, z, *how))
        elif slot in ("rim", "tire", "brakes"):
            out += [(id, *q) for c in ("fl", "fr", "rl", "rr") for q in at.get(slot + "_" + c, ())]
        elif slot == "mirrors" and t.astride:
            out += [(id, *q) for q in at[("mirrors_end_" if id.endswith("bar_end") else "mirrors_") + by["steering_wheel"]]]
        elif slot == "taillights":
            out += [(id, *q) for q in at["taillights_" + by["rear_body"]]]
        elif slot == "headlights" and id == "lamp_bar":
            out += [(id, *q) for q in at["headlights_bar"]]
        elif slot == "rollers_left":
            k = D.SKIDS[t.id]
            out.append((id, *at[slot][0]))
            out += [(id + "_wheel", role + "_s", 0, y, z, False, False, 0) for role, z, y, r in k.wheels]
        elif slot == "track_left":
            out += [(id, "s", 0, y, z, False, False, lean) for z, y, lean in links(D.SKIDS[t.id])]
        else:
            out += [(id, *q) for q in at.get(slot, ())]
    return [(id, v or "one", x, y, z, a, b, lean) for id, v, x, y, z, a, b, lean in out]


def links(k):
    """Where each of a track's links goes and which way up it is, only for a look at it: the game has wild/Tracks.java."""
    pts = []
    n = len(k.hull)
    for i in range(n):
        (z0, y0, r0), (z1, y1, r1) = k.hull[i], k.hull[(i + 1) % n]
        d = math.hypot(z1 - z0, y1 - y0)
        th = math.atan2(y1 - y0, z1 - z0) - math.asin((r1 - r0) / d) * -1
        nz, ny = -math.sin(th), math.cos(th)
        best = None
        for s in (1, -1):  # the side the others aren't on
            for q in (math.asin((r0 - r1) / d),):
                a = math.atan2(y1 - y0, z1 - z0) + s * (math.pi / 2 - 0) - s * q * -1
                uz, uy = math.cos(a), math.sin(a)
                far = min((z0 + uz * r0 - z) * uz + (y0 + uy * r0 - y) * uy - r for z, y, r in k.hull)
                if best is None or far > best[0]:
                    best = (far, uz, uy)
        _, uz, uy = best
        pts.append(((z0 + uz * r0, y0 + uy * r0), (z1 + uz * r1, y1 + uy * r1)))
    path = []
    for i in range(n):
        path += [pts[i][0], pts[i][1]]
        (zc, yc, r) = k.hull[(i + 1) % n]
        a0, a1 = (math.atan2(p[1] - yc, p[0] - zc) for p in (pts[i][1], pts[(i + 1) % n][0]))
        turn = (a1 - a0 + math.pi) % (2 * math.pi) - math.pi
        if abs(turn) > 0.05:
            path += [(zc + r * math.cos(a0 + turn * j / 8), yc + r * math.sin(a0 + turn * j / 8)) for j in range(1, 8)]
    path.append(path[0])
    seg = [math.dist(a, b) for a, b in zip(path, path[1:])]
    total = sum(seg)
    count = round(total / D.LINK[2])
    cz, cy = (sum(p[i] for p in path) / len(path) for i in (0, 1))
    out = []
    for j in range(count):
        s = total * j / count
        for (a, b), L in zip(zip(path, path[1:]), seg):
            if s <= L and L > 1e-6:
                break
            s -= L
        z, y = a[0] + (b[0] - a[0]) * s / L, a[1] + (b[1] - a[1]) * s / L
        dz, dy = (b[0] - a[0]) / L, (b[1] - a[1]) / L
        nz, ny = -dy, dz
        if nz * (z - cz) + ny * (y - cy) < 0:
            nz, ny = -nz, -ny
        out.append((z, y, math.degrees(math.atan2(nz, ny))))
    return out


def underglow(tubes):
    def f(m, t):
        """Along both sides, underneath, and across the front."""
        from bike_bits import lit
        k = D.SKIDS.get(t.id)
        y, x = t.floor - 0.6, t.rail + 0.3
        a, b = {"quad": (t.a + 4.6, t.gear[1] + 3.0), "kart": (t.a + 6.6, t.b - 1.6), "buggy": (t.stem[1] + 1.6, t.b - t.rr - 1.0), "sled": (0.6, t.tail - 8.0)}[t.style]
        if k:
            y, x = t.floor - 1.1, D.LINK[0] + 1.1
        for s in (-1, 1):
            lit(m, t, (s * x, y, a), (s * x, y, b), tubes)
        z = a - 1.0 if t.style != "sled" else t.a - 3.0
        lit(m, t, (-x + 1.0, y + (0.6 if k else 0), z), (x - 1.0, y + (0.6 if k else 0), z), tubes)
    return f


PARTS = {}
ALSO = {"underglow_bike_neon": underglow(True), "underglow_bike_rainbow": underglow(None)}
