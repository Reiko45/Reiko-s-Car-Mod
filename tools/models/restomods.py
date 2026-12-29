"""What it takes to put parts made for custom cars on the ready-made ones: how big each one's engine bay is and where its wheels
go (data/reikocars/custom/restomods.json: python3 tools/models/restomods.py), what's to be seen under its hood
(assets/reikocars/custom/bay: python3 tools/models/custom.py bay), and which bits of its own model come off or open.

Its sizes are measured off its model, so a car that's changed there only needs these two run again, and build.py.
"""
import functools
import importlib
import json
import math
import os
import sys

import numpy as np

import custom_dims as D
import kit
import mats as M
import parts as P

TYPES = {
    # what size of custom car's axles fit it, how big an engine (1 to 4), how high that sits, how big a custom wheel it takes; then what
    # it comes with: engine, suspension front and back, rims and tires
    "sedan": ("m", 3, 3.2, 5, "engine_i4", "stock", "stock", "rim_five_spoke", "tire_standard"),
    "taxi": ("m", 3, 3.2, 5, "engine_i4", "stock", "stock", "rim_steel", "tire_standard"),
    "police_car": ("m", 4, 3.2, 5, "engine_v6", "stock", "stock", "rim_steel", "tire_standard"),
    "sports_car": ("s", 4, 2.2, 5, "engine_v6", "stock", "stock", "rim_ten_spoke", "tire_sport"),
    "muscle_car": ("m", 4, 3.2, 5, "engine_v8", "stock", "leaf", "rim_muscle", "tire_standard"),
    "hatchback": ("m", 2, 3.4, 5, "engine_i3", "stock", "stock", "rim_ten_spoke", "tire_standard"),
    "city_ev": ("n", 2, 4.0, 5, "engine_electric", "stock", "stock", "rim_five_spoke", "tire_standard"),
    "electric_sedan": ("m", 3, 3.0, 5, "engine_electric_dual", "stock", "stock", "rim_turbofan", "tire_standard"),
    "minivan": ("l", 3, 5.4, 6, "engine_v6", "stock", "stock", "rim_five_spoke", "tire_standard"),
    "convertible": ("m", 4, 3.0, 5, "engine_i6", "stock", "stock", "rim_wire", "tire_standard"),
    "pickup_truck": ("l", 4, 7.8, 6, "engine_v6", "stock", "leaf", "rim_steel", "tire_standard"),
    "heavy_pickup": ("l", 4, 12.4, 7, "engine_diesel_i6", "heavy", "heavy", "rim_beadlock", "tire_all_terrain"),
    "electric_pickup": ("l", 4, 9.4, 7, "engine_electric_dual", "stock", "stock", "rim_five_spoke", "tire_all_terrain"),
    "off_roader": ("l", 4, 8.4, 7, "engine_i6", "stock", "leaf", "rim_beadlock", "tire_all_terrain"),
    "delivery_van": ("l", 3, 10.0, 6, "engine_diesel_i4", "stock", "leaf", "rim_steel", "tire_standard"),
    "ambulance": ("l", 3, 10.0, 6, "engine_diesel_i4", "stock", "leaf", "rim_steel", "tire_standard"),
    "electric_van": ("l", 3, 9.0, 6, "engine_electric", "stock", "leaf", "rim_steel", "tire_standard"),
    "mail_van": ("l", 3, 10.0, 6, "engine_i4", "stock", "leaf", "rim_steel", "tire_standard"),
    "ice_cream_truck": ("l", 3, 10.0, 6, "engine_i4", "stock", "leaf", "rim_steel", "tire_standard"),
}
# Where a hood starts that doesn't go right down to the nose, and what else goes up with one.
LIPS = {"sports_car": -22.5}
ON_HOOD = {"muscle_car": ("scoop", "scoop_mouth")}
FACTORY_AXLE = ("axle", "differential", "spring")


def model(id):
    """The ready-made car's own model, as it's built."""
    for b in ("cars", "pickups", "vans"):
        made = importlib.import_module(b).MODELS
        if id in made:
            return made[id]()
    raise KeyError(id)


def corners(c):
    """A cube's eight corners, on the car."""
    pts = np.array([[(c.lo, c.hi)[q >> i & 1][i] for i in range(3)] + [1.0] for q in range(8)])
    return (pts @ c.matrix().T)[:, :3]


def is_hood(id, c):
    if c.name == "hood":
        return corners(c)[:, 2].mean() > LIPS.get(id, -99)
    return c.name.startswith("hood_") or c.name in ON_HOOD.get(id, ())


class Bay:
    """One ready-made car: what's measured off it, and what TYPES says."""

    def __init__(self, id):
        self.id = id
        self.size, self.room, self.sump, self.r, self.engine, self.front, self.rear, self.rim, self.tire = TYPES[id]
        self.size = D.SIZES[self.size]
        m = model(id)
        wheel = {n: b.pivot for n, b in m.bones.items() if n.startswith("wheel")}
        self.track, self.own, self.za = abs(wheel["wheel_fl"][0]), wheel["wheel_fl"][1], wheel["wheel_fl"][2]
        self.rear_track, self.rear_own, self.zb = abs(wheel["wheel_rl"][0]), wheel["wheel_rl"][1], wheel["wheel_rl"][2]
        body = np.concatenate([corners(c) for c in m.cubes if not c.bone.top().name.startswith("wheel")])
        self.nose, self.tail, self.roof = body[:, 2].min(), body[:, 2].max(), body[:, 1].max()
        shell = np.concatenate([corners(c) for c in m.cubes if c.bone.top().name == "body" and c.name != "handle"])
        self.width = min(16.0, np.abs(shell[:, 0]).max())
        self.inner = min(np.abs(corners(c)[:, 0]).min() for c in m.cubes if c.name == "wheel_well") - 0.1
        # the hood's edge, front to back: {z: (how far out, how high there)}
        line = {}
        for c in m.cubes:
            if c.name == "hood" and is_hood(id, c):
                p = corners(c)
                for x, y, z in p:
                    k = round(float(z), 1)
                    if k not in line or abs(x) > line[k][0]:
                        line[k] = (abs(float(x)), float(y))
        zs = sorted(line)
        self.line = [(z, *line[z]) for z in zs]
        self.cowl, self.lip = zs[-1], zs[0]
        self.hinge = line[zs[-1]][1]
        # (In a van it goes back under the dashboard: there's hardly any nose to put it in.)
        self.engine_z = round(self.cowl - 2.6 if self.cowl < -26 else self.cowl - max(5.0, min((self.cowl - self.lip - 3.0) / 2 + 0.6, 7.6)), 2)

    def deck(self, z):
        """How high the hood's edge is there."""
        return float(np.interp(z, [p[0] for p in self.line], [p[2] for p in self.line]))

    def edge(self, z):
        return float(np.interp(z, [p[0] for p in self.line], [p[1] for p in self.line]))


@functools.lru_cache(None)
def bay(id):
    return Bay(id)


# ---------------------------------------------------------------- its own model: what opens, and what comes off

def hinge(id, m):
    """Puts the car's hood on hinges, and its own axles where they can be left out. Nothing else about the model changes."""
    if id not in TYPES:
        return m
    hood = [c for c in m.cubes if is_hood(id, c)]
    back = max((corners(c) for c in hood if c.name == "hood"), key=lambda p: p[:, 2].max())
    z = back[:, 2].max()
    y = back[back[:, 2] > z - 0.05][:, 1].max()
    for c in hood:
        top = c.bone.name
        c.bone = m.bone("hood" if top == "body" else "hood_" + top, (0, y, z), parent=top)
    for c in m.cubes:
        if c.name in FACTORY_AXLE and c.bone.name == "trim":
            c.bone = m.bone("axle_front" if corners(c)[:, 2].mean() < 0 else "axle_rear", parent="trim")
    return m


# ---------------------------------------------------------------- what's under the hood

IRON, ALU = M.flat((62, 64, 69), 0.09), M.brushed((186, 189, 196))
ORANGE = M.flat((232, 112, 24), 0.05, edged=False)



def shell(m, b):
    """The sheet metal round the engine, in the car's own paint: the inside of the fenders, the ledge the hood shuts on, the firewall."""
    z0, z1 = max(b.nose + 3.2, b.lip - 0.6 if b.id in LIPS else b.lip + 0.8), b.cowl - 0.25
    low = b.size.r + 0.6 if b.sump < 7 else b.sump - 1.2
    lip = b.lip + 0.25
    zs = [lip] + [z for z, *_ in b.line if lip + 0.6 < z < z1 - 0.6] + [z1]
    top = lambda z: b.deck(z) - 0.4
    for s in (-1, 1):
        for a, c in zip(zs, zs[1:]):
            m.panel("body", [(s * b.inner, low, a), (s * b.inner, top(a), a), (s * b.inner, top(c), c), (s * b.inner, low, c)], M.paint, out=(-s, 0, 0), along=(0, 0, 1), name="apron")
            ea, ec = max(b.inner + 0.3, b.edge(a) - 0.2), max(b.inner + 0.3, b.edge(c) - 0.2)
            m.panel("body", [(s * b.inner, top(a), a), (s * ea, top(a), a), (s * ec, top(c), c), (s * b.inner, top(c), c)], M.paint, out=(0, 1, 0), along=(0, 0, 1), name="ledge")
        for i in range(4):
            z = z0 + 1.6 + (z1 - z0 - 1.6) * (i + 0.5) / 4
            m.box("trim", s * (b.inner + 0.45) - 0.22, top(z) - 0.1, z - 0.22, s * (b.inner + 0.45) + 0.22, top(z) + 0.18, z + 0.22, M.steel, name="bolt", share="bolt")
    front, back = min(b.inner, b.edge(lip) - 0.2), min(b.inner, b.edge(z0 + 0.4) - 0.2)
    if z0 - lip > 0.5:  # the plastic that fills the gap behind the grille
        m.panel("trim", [(-front, top(lip) - 0.1, lip), (front, top(lip) - 0.1, lip), (back, top(z0 + 0.4) - 0.1, z0 + 0.4), (-back, top(z0 + 0.4) - 0.1, z0 + 0.4)], M.on(M.black, M.slats((40, 41, 45), (26, 26, 29), 1.5, 0.3, vertical=True)), out=(0, 1, 0), along=(1, 0, 0), name="grille_cover")
    wide = max(b.inner, b.edge(z1) - 0.3)
    m.box("body", -wide, low, z1 - 0.3, wide, top(z1), z1, M.paint, name="firewall", only=["north", "up"])
    m.box("trim", -wide, top(z1) - 0.05, z1 - 0.7, wide, top(z1) + 0.3, z1 - 0.1, M.rubber, name="weatherstrip")
    m.box("trim", b.inner * 0.42 - 1.5, top(z1) - 2.3, z1 - 0.42, b.inner * 0.42 + 1.5, top(z1) - 1.2, z1 - 0.3, M.on(M.flat((196, 198, 202), 0.03), M.slats((60, 60, 64), (196, 198, 202), 0.5, 0.25)), name="vin_plate")
    return z0, z1, low, top


def under(m, b):
    """What there is under a car's hood besides its engine."""
    z0, z1, low, top = shell(m, b)
    electric = "electric" in b.engine
    # the radiator, in its support, with a fan behind it
    h = top(z0 + 0.8)
    w = b.inner - 1.9
    foot = max(low - 1.0, h - 8.6)
    m.box("trim", -b.inner, h - 0.9, z0 - 0.5, b.inner, h - 0.1, z0 + 1.5, M.black, name="rad_support")
    m.box("trim", -w, foot, z0, w, h - 0.9, z0 + 1.3, {"*": ALU, "south": M.on(M.flat((40, 41, 45), 0.08), M.slats((58, 60, 65), (28, 29, 32), 0.5, 0.25)), "north": M.slats((74, 76, 82), (22, 23, 26), 0.5, 0.25)}, name="radiator")
    m.box("trim", -1.4, h - 0.1, z0 + 0.1, 1.4, h + 0.12, z0 + 1.0, M.on(M.flat((236, 200, 40), 0.03, edged=False), M.slats((40, 40, 44), (236, 200, 40), 0.5, 0.2)), name="fan_label")
    m.box("trim", w * 0.62 - 0.6, h - 0.1, z0 + 0.1, w * 0.62 + 0.6, h + 0.5, z0 + 1.2, M.flat((28, 28, 31), 0.05) if electric else M.brushed((206, 209, 216)), name="rad_cap")
    for x in (-w * 0.48, w * 0.48):
        rr = min(w * 0.40, (h - foot) * 0.36)
        P.roundel(m, "trim", (x, (h + foot) / 2 - 0.4, z0 + 1.42), 2, 1, rr, M.on(M.flat((20, 20, 23), 0.06, edged=False), M.slats((44, 45, 50), (16, 16, 18), 1.0, 0.5, vertical=True)), "fan", "fan")
    # strut towers, bolted through the aprons over the front axle
    zt = min(max(b.za, z0 + 4.6), z1 - 2.6)
    ty = top(zt) - 0.5
    for s in (-1, 1):
        x = s * (b.inner - 1.3)
        P.tube(m, "body", (x, low, zt), (x, ty - 0.4, zt), 1.75, M.paint, 12, "strut_tower", "tower")
        P.tube(m, "trim", (x, ty - 0.4, zt), (x, ty - 0.05, zt), 1.2, M.black, 10, "strut_top", "struttop")
        m.box("trim", x - 0.35, ty - 0.1, zt - 0.35, x + 0.35, ty + 0.25, zt + 0.35, M.steel, name="strut_nut", share="nut")
        for i in range(3):
            t = 2 * math.pi * i / 3
            m.box("trim", x + 1.42 * math.cos(t) - 0.2, ty - 0.45, zt + 1.42 * math.sin(t) - 0.2, x + 1.42 * math.cos(t) + 0.2, ty - 0.15, zt + 1.42 * math.sin(t) + 0.2, M.steel, name="strut_bolt", share="strutbolt")
    # a battery on its tray, in the right front corner
    zb, yb = z0 + 1.8, top(z0 + 3.0) - 0.9
    if zt - 1.8 - zb < 2.6:
        zb = z0 + 1.6
    x1 = b.inner - 0.4
    long = min(3.0, max(2.0, zt - 1.9 - zb))
    m.box("trim", x1 - 3.4, yb - 3.6, zb - 0.15, x1, yb - 3.2, zb + long + 0.15, M.black, name="battery_tray")
    m.box("trim", x1 - 3.2, yb - 3.2, zb, x1 - 0.2, yb, zb + long, {"*": M.flat((30, 31, 34), 0.05), "up": M.flat((48, 50, 56), 0.05), "south": M.on(M.flat((30, 31, 34), 0.05), M.label("12V", (250, 214, 60), (150, 26, 28), size=None))}, name="battery")
    for k, c in ((0.6, (196, 36, 34)), (2.3, (40, 42, 48))):
        m.box("trim", x1 - 3.2 + k - 0.3, yb, zb + long - 1.0, x1 - 3.2 + k + 0.4, yb + 0.45, zb + long - 0.3, M.flat(c, 0.04), name="battery_post", share="post%s" % k)
    m.rod("trim", (x1 - 2.4, yb + 0.25, zb + long - 0.6), (x1 - 0.5, yb + 0.1, zt - 1.6), 0.17, M.flat((176, 32, 30), 0.05, edged=False), "battery_cable")
    # the washer's bottle and the coolant's, in the left one
    x0 = -b.inner + 0.4
    m.box("trim", x0, yb - 3.4, zb, x0 + 2.0, yb - 0.3, zb + min(2.4, long), M.on(M.flat((224, 230, 236), 0.03), M.slats((128, 176, 222), (224, 230, 236), 3.2, 1.9)), name="washer_bottle")
    m.box("trim", x0 + 0.6, yb - 0.3, zb + 0.6, x0 + 1.5, yb + 0.2, zb + 1.5, M.flat((40, 98, 196), 0.03), name="washer_cap")
    # brake booster and master cylinder on the firewall, ahead of the pedals
    side = 1 if b.id in ("mail_van", "ice_cream_truck") else -1
    xb, yc = side * min(5.4, b.inner - 2.4), top(z1) - 2.6
    P.tube(m, "trim", (xb, yc, z1 - 1.5), (xb, yc, z1 - 0.3), 1.65, M.black, 12, "brake_booster", "booster")
    P.tube(m, "trim", (xb, yc, z1 - 3.4), (xb, yc, z1 - 1.5), 0.55, ALU, 8, "master_cylinder", "master")
    m.box("trim", xb - 0.65, yc + 0.5, z1 - 3.2, xb + 0.65, yc + 1.5, z1 - 1.7, M.flat((222, 214, 180), 0.03), name="brake_fluid")
    m.box("trim", xb - 0.5, yc + 1.5, z1 - 2.9, xb + 0.5, yc + 1.85, z1 - 2.0, M.flat((226, 186, 36), 0.03), name="brake_fluid_cap")
    # fuses, and the loom that runs round it all
    m.box("trim", -side * (b.inner - 2.5) - 1.1, top(z1) - 2.2, z1 - 2.2, -side * (b.inner - 2.5) + 1.1, top(z1) - 1.0, z1 - 0.4, {"*": M.black, "up": M.on(M.black, M.label("FUSE", (220, 222, 228), (24, 24, 27), size=None))}, name="fuse_box")
    loom = ORANGE if electric else M.black
    for s in (-1, 1):
        path = [(s * (b.inner - 0.3), top(z0 + 2) - 0.9, z0 + 1.6), (s * (b.inner - 0.3), top(zt) - 1.4, zt - 2.0), (s * (b.inner - 0.3), top(z1) - 1.2, z1 - 0.6)]
        for a, c in zip(path, path[1:]):
            m.rod("trim", a, c, 0.24, loom if s > 0 else M.black, "loom")
    m.rod("trim", (-b.inner + 0.3, top(z1) - 1.2, z1 - 0.55), (b.inner - 0.3, top(z1) - 1.2, z1 - 0.55), 0.24, loom, "loom")
    # what the engine's bolted to
    y = b.sump
    z = b.engine_z
    m.box("trim", -b.inner, y - 1.0, z + 1.6, b.inner, y - 0.1, z + 3.0, IRON, name="cross_member")
    for s in (-1, 1):
        m.box("trim", s * (b.inner - 1.0) - 1.0, y - 1.0, z0 + 0.4, s * (b.inner - 1.0) + 1.0, y + 0.4, z1, IRON, name="rail")
        m.rod("trim", (s * (b.inner - 1.6), y + 0.4, z), (s * 2.4, y + 1.6, z), (0.5, 0.7), IRON, "engine_mount")
        m.box("trim", s * 3.4 - 0.7, y + 0.8, z - 0.8, s * 3.4 + 0.7, y + 1.5, z + 0.8, M.rubber, name="engine_mount_rubber")


def under_hood(m, id):
    under(m, bay(id))


PARTS = {"bay": ("ready", under_hood)}


# ---------------------------------------------------------------- the numbers

def sizes():
    q = lambda v: round(float(v), 3)
    out = {}
    for id in TYPES:
        b = bay(id)
        s = b.size
        places = {
            "frame": [[id, 0, 0, 0, 0, 0]],
            "engine": [["", 0, q(b.sump), q(b.engine_z), 0, 0]],
            "front_suspension": [[s.id, 0, b.r, q(b.za), 0, 0]],
            "rear_suspension": [[s.id, 0, b.r, q(b.zb), 0, 0]],
        }
        for name, side, rear in D.CORNERS:
            track, z = (b.rear_track, b.zb) if rear else (b.track, b.za)
            places["rim_" + name] = places["tire_" + name] = [[str(b.r), q(side * track), b.r, q(z), 0, int(side > 0)]]
        stock = {"engine": b.engine, "front_suspension": "suspension_" + b.front, "rear_suspension": "suspension_" + b.rear}
        if "electric" not in b.engine:
            stock |= {"intake": "intake_stock", "alternator": "alternator_stock"} | ({} if "diesel" in b.engine else {"ignition": "ignition_coils" if b.engine in ("engine_i3", "engine_v6") else "ignition_distributor"})
        for name, *_ in D.CORNERS:
            stock |= {"rim_" + name: b.rim, "tire_" + name: b.tire}
        out[id] = {
            "bay": b.room, "wheels": [b.r, b.r], "own_wheels": [q(b.own), q(b.rear_own)], "nose": q(b.nose), "tail": q(b.tail), "cowl": q(b.cowl), "axles": [q(b.za), q(b.zb)], "width": q(b.width),
            "belt": q(b.hinge), "roof": q(b.roof), "floor": q(b.size.floor), "track": q(b.track), "hood": [q(b.deck(b.lip + 1.5)), q(b.hinge), q(b.cowl - b.lip)], "lip": q(b.lip),
            "seats": [], "section": [], "posts": [], "tips": {}, "places": places, "stock": stock}
        print("%-16s bay %.1f..%.1f hood %.1f..%.1f inner %.1f engine %.1f at %.1f, room over it %.1f" % (id, b.nose, b.cowl, b.deck(b.lip), b.hinge, b.inner, b.sump, b.engine_z, b.deck(b.engine_z) - b.sump))
    path = os.path.join(kit.ROOT, "src/main/resources/data/reikocars/custom/restomods.json")
    open(path, "w").write(json.dumps(out).replace('}, "', '},\n"') + "\n")


if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    sizes()
