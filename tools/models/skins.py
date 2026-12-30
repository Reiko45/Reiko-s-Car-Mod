"""Measures where the paint is on each ready-made car, for whoever polishes it: data/reikocars/care/skins.json.
Run it after changing a car's shape: python3 tools/models/skins.py

A car's paint is divided into patches (com.reiko.cars.care.Skin says the same): six along and two up on its left and its right, three
across its front and its back, and six along by three across what looks up (hood, roof and trunk). For each, this finds the painted metal
nearest its middle and which way that looks: x to the car's right, y up from the ground, z to its back, in the model's pixels; or nothing.
How far the paint reaches comes with them: left, right, front, back and top. (Custom cars' are measured in the game, off their parts.)
"""
import json
import os

import numpy as np

import build
import kit
import mounts

SKIP = ("road_paver", "excavator", "bulldozer", "wheel_loader", "crane")
FEW = 30
# Nobody gets at a roof any higher than this from the ground, nor sees it.
OUT_OF_REACH = 31


def patches(P, N, B, wheels):
    p, n = P[B], N[B]
    x0, x1, z0, z1, top = p[:, 0].min(), p[:, 0].max(), p[:, 2].min(), p[:, 2].max(), p[:, 1].max()
    behind = np.zeros(len(p), bool)
    for z, y, r in wheels:
        behind |= np.hypot(p[:, 2] - z, p[:, 1] - y) < r + 0.5
    along, across, up = (p[:, 2] - z0) / (z1 - z0), (p[:, 0] - x0) / (x1 - x0), p[:, 1] / top
    out = []

    def find(on, middle):
        if on.sum() < FEW:
            out.append(None)
            return
        q = p[on]
        k = np.argmin(((q - middle) ** 2).sum(1))
        near = on & (((p - q[k]) ** 2).sum(1) < 9)
        way = n[near].mean(0)
        way /= max(1e-6, np.linalg.norm(way))
        out.append([round(float(c), 1) for c in q[k]] + [round(float(c), 2) for c in way])

    for sign, edge in ((-1, x0), (1, x1)):
        for low, high in ((0.1, 0.4), (0.4, 0.92)):
            for i in range(6):
                on = ~behind & (n[:, 0] * sign > 0.5) & (along >= i / 6) & (along <= (i + 1) / 6) & (up > low) & (up <= high) & (np.abs(p[:, 0] - edge) < (x1 - x0) * 0.4)
                find(on, (np.median(p[on, 0]) if on.any() else 0, (low + min(high, 0.62)) / 2 * top, z0 + (i + 0.5) / 6 * (z1 - z0)))
    for sign, edge in ((-1, z0), (1, z1)):
        for i in range(3):
            on = (n[:, 2] * sign > 0.5) & (across >= i / 3) & (across <= (i + 1) / 3) & (np.abs(p[:, 2] - edge) < (z1 - z0) * 0.25)
            find(on, (x0 + (i + 0.5) / 3 * (x1 - x0), np.median(p[on, 1]) if on.any() else 0, edge))
    for i in range(6):
        for j in range(3):
            on = (n[:, 1] > 0.6) & (along >= i / 6) & (along <= (i + 1) / 6) & (across >= j / 3) & (across <= (j + 1) / 3) & (up > 0.3) & (p[:, 1] < OUT_OF_REACH)
            high = p[on, 1].max() if on.any() else 0
            on &= p[:, 1] > high - 3
            find(on, (x0 + (j + 0.5) / 3 * (x1 - x0), high, z0 + (i + 0.5) / 6 * (z1 - z0)))
    return {"ends": [round(float(e), 1) for e in (x0, x1, z0, z1, top)], "spots": out}


if __name__ == "__main__":
    all = {}
    for id, make in build.models().items():
        m = make()
        if m.group in ("trailer", "block") or id in SKIP:
            continue
        m._texture_layout()
        m._paint()
        try:
            all[id] = patches(*mounts.texels(m), [(b.pivot[2], b.pivot[1], b.pivot[1]) for name, b in m.bones.items() if name.startswith("wheel")])
        except ValueError as e:
            print(id, "has no paint", e)
            continue
        print("%-16s %2d %s" % (id, sum(s is not None for s in all[id]["spots"]), "".join("." if s is None else "#" for s in all[id]["spots"])), flush=True)
    path = os.path.join(kit.ROOT, "src/main/resources/data/reikocars/care/skins.json")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(json.dumps(all).replace('}, "', '},\n"') + "\n")
