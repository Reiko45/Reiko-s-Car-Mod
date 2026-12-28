"""Writes PlateMounts.java and LiveryMounts.java: where the game letters each vehicle's number plates, paints its stripes
and puts its race number, all measured off the models. Run it after changing one: python3 tools/models/mounts.py"""
import os
import re

import numpy as np

import build
from kit import ROOT, Face, fl

JAVA = os.path.join(ROOT, "src/main/java/com/reiko/cars/client")
PLAIN = ("sport_bike", "cruiser", "dirt_bike", "scooter", "electric_moped", "road_paver", "excavator", "bulldozer", "wheel_loader",
         "crane")  # these take no livery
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


def num(v):
    return fl(round(float(v), 2))


def rewrite(name, lines):
    path = os.path.join(JAVA, name)
    s = open(path).read()
    a = s.index("return switch (id) {\n") + len("return switch (id) {\n")
    b = s.index("            default -> null;", a)
    open(path, "w").write(s[:a] + "".join("            " + x + "\n" for x in lines) + s[b:])


if __name__ == "__main__":
    plates, livery = [], []
    for id, make in build.models().items():
        m = make()
        if m.group in ("trailer", "block"):
            continue
        m._texture_layout()
        m._paint()
        P, N, B = texels(m)
        if any(m.plates):
            plates.append('case "%s" -> new Mount[] {%s};' % (id, ", ".join("null" if p is None else "new Mount(%s)" % ", ".join(num(v) for v in p) for p in m.plates)))
        if id in PLAIN:
            continue
        print(id)
        d, s = door(m, P, N), stripes(m, P, N, B)
        print("    stripes:", " ".join("%.1f..%.1f(y%.1f..%.1f)" % (s[i], s[i + 3], s[i + 1], s[i + 4]) for i in range(0, len(s), 6)))
        livery.append('case "%s" -> new Mounts(%s, new float[] {%s});' % (id, "null" if d is None else "new float[] {%s}" % ", ".join(num(v) for v in d), ", ".join(num(v) for v in s)))
    rewrite("PlateMounts.java", plates)
    rewrite("LiveryMounts.java", livery)
