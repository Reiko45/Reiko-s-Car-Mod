"""Writes PlateMounts.java, LiveryMounts.java and BadgeMounts.java: where the game letters each vehicle's number plates, paints
its stripes, puts its race number and puts a player's own badge, all measured off the models. Run it after changing one:
python3 tools/models/mounts.py"""
import os
import re

import numpy as np

import build
from kit import ROOT, Face, fl

JAVA = os.path.join(ROOT, "src/main/java/com/reiko/cars/client")
PLAIN = ("sport_bike", "cruiser", "dirt_bike", "scooter", "electric_moped", "road_paver", "excavator", "bulldozer", "wheel_loader",
         "crane")  # these take no livery
NOSE = {  # the middle of a badge on the nose (how high), and how big it goes there
    "sedan": (8.0, 2.8), "taxi": (8.0, 2.8), "police_car": (8.0, 2.8), "sports_car": (7.1, 2.2), "muscle_car": (8.8, 3.2),
    "hatchback": (8.4, 2.4), "city_ev": (8.0, 2.8), "electric_sedan": (7.2, 2.4), "minivan": (10.9, 3.0), "convertible": (7.2, 2.8),
    "pickup_truck": (12.6, 4.2), "heavy_pickup": (16.9, 5.2), "electric_pickup": (15.6, 2.8), "off_roader": (15.3, 3.6),
    "delivery_van": (14.0, 4.2), "ambulance": (14.0, 4.2), "electric_van": (14.6, 3.2), "mail_van": (12.3, 3.8),
    "ice_cream_truck": (12.3, 3.8), "flatbed": (21.5, 7.0), "wrecker": (21.5, 7.0), "garbage_truck": (21.5, 7.0), "dump_truck": (21.5, 7.0),
    "cement_mixer": (21.5, 7.0), "semi_truck": (22.0, 7.0), "city_bus": (16.2, 3.8), "fire_truck": (18.5, 5.4), "farm_tractor": (15.0, 3.6),
}
SIDES = {  # and on a motorcycle's tank, or its side panels: how high, how far back, how big
    "sport_bike": (16.6, -4.2, 2.6), "cruiser": (16.0, -3.6, 2.4), "dirt_bike": (16.4, -7.4, 2.2), "scooter": (8.0, 3.0, 2.8),
    "electric_moped": (8.6, 3.2, 2.8),
}
STEP = 0.25
IN, OUT = 1.5, 3.5  # the stripes: from this far out to this far, on both sides of the middle


def texels(m):
    """Every solid texel of the still parts: its place, the way it faces, and whether it's painted bodywork."""
    P, N, B = [], [], []
    for c in m.cubes:
        if m._group(c) != "car":
            continue
        for name, al in c.alpha.items():
            F = Face(c, name)
            on = al > 0
            if on.any():
                P.append(F.P[on])
                N.append(np.repeat(F.n[None], on.sum(), 0))
                B.append(np.full(on.sum(), c.bone.top().name == "body"))
    return np.concatenate(P), np.concatenate(N), np.concatenate(B)


def tops(P, B, x, z0, n):
    """The height of the bodywork along a line `x` from the middle; nothing where something else is on top."""
    y, body = np.full(n, -1.0), np.zeros(n, bool)
    near = np.abs(P[:, 0] - x) < 0.3
    p, b = P[near], B[near]
    i = ((p[:, 2] - z0) / STEP).astype(int)
    for k in np.argsort(p[:, 1], kind="stable"):
        if 0 <= i[k] < n:
            y[i[k]], body[i[k]] = p[k, 1], b[k]
    y[~body] = np.nan
    return y


def fit(z, y, tol=0.13):
    """Straight pieces through the heights y (one column for each edge), split where they stray from it."""
    k = np.linspace(0, 1, len(z))[:, None]
    line = y[0] * (1 - k) + y[-1] * k
    off = np.abs(y - line).max(1)
    if len(z) < 4 or off.max() <= tol:
        return [(z[0], y[0], z[-1], y[-1], max(0.0, (y - line).max()))]
    i = min(max(int(off.argmax()), 1), len(z) - 2)
    return fit(z[:i + 1], y[:i + 1], tol) + fit(z[i:], y[i:], tol)


def stripes(m, P, N, B):
    up = N[:, 1] > 0.75  # not down a windscreen or the car's nose
    P, B = P[up], B[up]
    z0, z1 = P[:, 2].min(), P[:, 2].max()
    n = int((z1 - z0) / STEP) + 1
    z = z0 + (np.arange(n) + 0.5) * STEP
    # nothing but bodywork may lie across the whole width of either stripe
    cols = [np.fmax(tops(P, B, x, z0, n), np.nan) for x in (IN, 2.0, 2.5, 3.0, OUT, -IN, -2.0, -2.5, -3.0, -OUT)]
    ok = ~np.isnan(np.stack(cols)).any(0)
    y = np.stack([np.maximum(cols[0], cols[5]), np.maximum(cols[4], cols[9])], 1)
    mid = np.maximum(cols[2], cols[7])
    ok &= np.abs(mid - y.mean(1)) < 0.35
    ok[:1] = ok[-1:] = False
    runs, a = [], None
    for i in range(n + 1):
        go = i < n and ok[i] and (a is None or np.abs(y[i] - y[i - 1]).max() < 0.4)
        if a is not None and not go:
            if (i - a) * STEP >= 2.0:
                runs += fit(z[a:i], y[a:i])
            a = None
        if i < n and ok[i] and a is None:
            a = i
    out = []
    for za, ya, zb, yb, lift in runs:
        out += [za, ya[0] + lift, ya[1] + lift, zb, yb[0] + lift, yb[1] + lift]
    return out


def door(m, P, N):
    if not m.door or m.door[3] <= 0:
        return None
    _, y, z, size = m.door
    r = size / 2 + 0.3
    on = (np.abs(P[:, 1] - y) < r) & (np.abs(P[:, 2] - z) < r) & (N[:, 0] > 0.7)
    p = P[on]
    grid = {}
    for q in p:
        k = (int(q[1] * 2), int(q[2] * 2))
        grid[k] = max(grid.get(k, 0), q[0])
    x = np.array(list(grid.values()))
    top, low = [np.median([v for (a, _), v in grid.items() if (a / 2 > y) == s]) for s in (True, False)]
    print("    door: x %.2f to %.2f, upper half %.2f, lower half %.2f" % (np.percentile(x, 3), x.max(), top, low))
    return [x.max(), y, z, size]


def points(m):
    """Every solid texel, wheels and all: its place, the way it faces, and its bone's name."""
    P, N, G = [], [], []
    for c in m.cubes:
        for name, al in c.alpha.items():
            on = al > 0
            if on.any():
                F = Face(c, name)
                P.append(F.P[on])
                N.append(np.repeat(F.n[None], on.sum(), 0))
                G += [c.bone.top().name] * int(on.sum())
    return np.concatenate(P), np.concatenate(N), np.array(G)


def badge(m, id):
    """A badge's place on the nose (or on both sides, on a motorcycle), and how far a cap on each wheel's middle is from its pivot."""
    P, N, G = points(m)
    if id in SIDES:
        y, z, size = SIDES[id]
        on = (np.abs(P[:, 1] - y) < size * 0.4) & (np.abs(P[:, 2] - z) < size * 0.4) & (N[:, 0] > 0.3)
        return "new Mounts(%s, %s, %s, %s, 0.0F, 0.0F, 0.0F)" % (num(P[on, 0].max()), num(y), num(z), num(size))
    y, size = NOSE[id]
    on = (np.abs(P[:, 0]) < size * 0.45) & (np.abs(P[:, 1] - y) < size * 0.45) & (N[:, 2] < -0.3) & ~np.char.startswith(G, "wheel")
    z = P[on, 2].min()
    pivots = {c.bone.top().name: c.bone.top().pivot for c in m.cubes}
    out, cap = [], 0
    for wheel in ("wheel_fr", "wheel_rr"):
        x0, y0, z0 = pivots[wheel]
        p = P[G == wheel]
        r = p[:, 1].max() - y0
        near = np.hypot(p[:, 1] - y0, p[:, 2] - z0)
        cap = cap or round(r * 0.32, 2)
        out.append(p[near < cap, 0].max() - x0)
    print("    badge: z %.2f, caps %.2f and %.2f out, %.2f across" % (z, out[0], out[1], cap * 2))
    return "new Mounts(0.0F, %s, %s, %s, %s, %s, %s)" % tuple(num(v) for v in (y, z, size, out[0], out[1], cap))


def num(v):
    return fl(round(float(v), 2))


def rewrite(name, lines):
    path = os.path.join(JAVA, name)
    s = open(path).read()
    a = s.index("return switch (id) {\n") + len("return switch (id) {\n")
    b = s.index("            default -> null;", a)
    open(path, "w").write(s[:a] + "".join("            " + x + "\n" for x in lines) + s[b:])


if __name__ == "__main__":
    plates, livery, badges = [], [], []
    for id, make in build.models().items():
        m = make()
        if m.group in ("trailer", "block"):
            continue
        m._texture_layout()
        m._paint()
        P, N, B = texels(m)
        if any(m.plates):
            plates.append('case "%s" -> new Mount[] {%s};' % (id, ", ".join("null" if p is None else "new Mount(%s)" % ", ".join(num(v) for v in p) for p in m.plates)))
        print(id)
        if id in NOSE or id in SIDES:
            badges.append('case "%s" -> %s;' % (id, badge(m, id)))
        if id in PLAIN:
            continue
        d, s = door(m, P, N), stripes(m, P, N, B)
        print("    stripes:", " ".join("%.1f..%.1f(y%.1f..%.1f)" % (s[i], s[i + 3], s[i + 1], s[i + 4]) for i in range(0, len(s), 6)))
        livery.append('case "%s" -> new Mounts(%s, new float[] {%s});' % (id, "null" if d is None else "new float[] {%s}" % ", ".join(num(v) for v in d), ", ".join(num(v) for v in s)))
    rewrite("PlateMounts.java", plates)
    rewrite("LiveryMounts.java", livery)
    rewrite("BadgeMounts.java", badges)
