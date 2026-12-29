"""Measures where the dents a crash leaves on each ready-made car can be worked on by hand: data/reikocars/bodyshop/panels.json.
Run it after changing a car's shape: python3 tools/models/panels.py

A car's four sides are each divided into a grid of spots (com.reiko.cars.bodyshop.PanelWork says the same): four across and two up on
its front and its back, six along and two up on its left and its right. For each, this finds the painted metal nearest its middle: its
place, in the model's pixels (x to the car's right, y up from the ground, z to its back), or nothing where there's no metal, or
only some behind a wheel. Beside them goes how far the paintwork reaches: to its front, back, left and right of the middle, and up.
(Custom cars' are measured in the game, off their parts: com.reiko.cars.bodyshop.Panels.)
"""
import json
import os

import numpy as np

import build
import kit
import mounts

SKIP = ("sport_bike", "cruiser", "dirt_bike", "scooter", "electric_moped", "road_paver", "excavator", "bulldozer", "wheel_loader", "crane")
ZONES = ("front", "rear", "left", "right")
COLUMNS = {"front": 4, "rear": 4, "left": 6, "right": 6}
ROWS = (0.25, 0.43)       # how high the middle of each row is, of the car's height
SPAN = (0.11, 0.37, 0.62)  # and where they start and end
FEW = 40                   # fewer texels than this within a pixel and a half is a sliver of metal, not a panel


def spots(P, N, B, wheels):
    """`wheels` are z, y and radius: nobody can get at what's behind one."""
    p, n = P[B], N[B]
    top = p[:, 1].max()
    ends = [-p[:, 2].min(), p[:, 2].max(), -p[:, 0].min(), p[:, 0].max()]
    long, wide = ends[0] + ends[1], ends[2] + ends[3]
    out = []
    for zone in ZONES:
        end = zone in ("front", "rear")
        sign = -1 if zone in ("front", "left") else 1
        axis = 2 if end else 0
        edge = ends[ZONES.index(zone)]
        deep = edge - p[:, axis] * sign                             # how far in from that side
        u = (ends[2] + p[:, 0]) / wide if end else (ends[0] + p[:, 2]) / long
        v = p[:, 1] / top
        looks = n[:, axis] * sign
        behind = np.zeros(len(p), bool)
        for z, y, radius in () if end else wheels:
            behind |= np.hypot(p[:, 2] - z, p[:, 1] - y) < radius + 1.0
        reach = np.clip(long / 16 * 0.22, 0.35, 1.1) * 16 * 0.55 if end else 6.0
        for row, middle in enumerate(ROWS):
            on = ~behind & (deep < reach) & (v > SPAN[row]) & (v < SPAN[row + 1])
            on &= (looks > 0.5) | (end and row == 1) & (n[:, 1] > 0.6)
            for column in range(COLUMNS[zone]):
                at = (column + 0.5) / COLUMNS[zone]
                across = np.abs(u - at)
                here = on & (across < 0.42 / COLUMNS[zone])
                if here.sum() < FEW:
                    out.append(None)
                    continue
                q = p[here]
                off = (across[here] * (wide if end else long)) ** 2 + ((v[here] - middle) * top) ** 2 + (deep[here] * 0.8) ** 2
                found = None
                for k in np.argsort(off)[::max(1, len(off) // 60)]:
                    if (((q - q[k]) ** 2).sum(1) < 2.25).sum() >= FEW:
                        found = [round(float(c), 1) for c in q[k]]
                        break
                out.append(found)
    return {"ends": [round(float(e), 2) for e in ends + [top]], "spots": out}


if __name__ == "__main__":
    all = {}
    for id, make in build.models().items():
        m = make()
        if m.group in ("trailer", "block") or id in SKIP:
            continue
        m._texture_layout()
        m._paint()
        all[id] = spots(*mounts.texels(m), [(b.pivot[2], b.pivot[1], b.pivot[1]) for name, b in m.bones.items() if name.startswith("wheel")])
        have = [s is not None for s in all[id]["spots"]]
        print("%-16s %s" % (id, " ".join("".join("#" if h else "." for h in have[a:b]) for a, b in ((0, 4), (4, 8), (8, 12), (12, 16), (16, 22), (22, 28), (28, 34), (34, 40)))), flush=True)
    path = os.path.join(kit.ROOT, "src/main/resources/data/reikocars/bodyshop/panels.json")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w").write(json.dumps(all).replace('}, "', '},\n"') + "\n")
