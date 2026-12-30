"""Custom cars' driver assists: cruise control's lever and its radar, lane cameras, parking sensors, and what a car sees with when it comes by itself.

A lever's zero is the steering column, a little below the wheel. A radar's is the foot of the grille, on top of the bumper, and it looks out
at -z. A lane camera hangs beside the mirror, with its back to the windshield. A parking sensor's zero is in the skin of the bumper; there are
four at each end, and a panel on top of the dash. What a car's called with stands on the front of the roof if there's room there, and on the
dash if there isn't (com.reiko.cars.custom.Layout.java picks); what goes round in it is drawn by client/assist/AssistGlare.java."""
import functools
import glob
import os
import struct

import numpy as np

import custom_dims as D
import kit
import mats as M
import parts as P
from custom_wiring import BLACK, DARK, GREY

SHINY = M.on(M.flat((16, 17, 21), 0.0), M.dots((66, 72, 86), [(0.28, 0.72)], 0.16))
CASE = M.flat((38, 40, 46), 0.04)
BLUE = M.flat((70, 170, 255), 0.0, edged=False)
GREEN = M.flat((70, 200, 100), 0.0, edged=False)
LIGHT = M.flat((206, 214, 222), 0.03)


def lens(m, x, y, z, sign, r, share):
    P.tube(m, "trim", (x, y, z), (x, y, z + sign * 0.3), r, BLACK, 10, "lens_ring", share + "r")
    P.roundel(m, "trim", (x, y, z + sign * 0.33), 2, sign, r * 0.76, M.on(M.flat((28, 40, 78), 0.0), M.dots((206, 222, 250), [(0.36, 0.34)], 0.1)), "lens", share)


# ---------------------------------------------------------------- cruise control

def lever(m, tip, buttons):
    """Out from the right of the column, on the passenger's side of the wheel, where it can be seen between the spokes."""
    m.rod("trim", (0.4, 0.0, 0.0), (2.5, -0.7, 0.3), 0.17, BLACK, "cruise_lever", square=False)
    P.tube(m, "trim", (2.3, -0.7, 0.3), (3.3, -0.7, 0.3), 0.3, tip, 10, "cruise_tip")
    for i, c in enumerate(buttons):
        m.box("trim", 2.4 + i * 0.29, -0.86, 0.55, 2.62 + i * 0.29, -0.54, 0.66, M.flat(c, 0.0, edged=False), name="cruise_button", share="crb%d%d%d" % c)


def radar(m, w, h, face, badge):
    """On two brackets, tipped back a little to look over the next dip."""
    for q in (-1, 1):
        m.box("trim", q * w * 0.6 - 0.18, -0.9, 0.1, q * w * 0.6 + 0.18, 0.4, 0.4, M.steel, name="radar_bracket", share="rbr")
    m.box("trim", -w, 0.0, -0.45, w, h, 0.35, CASE, rot=(4, 0, 0), name="radar")
    m.box("trim", -w + 0.18, 0.18, -0.58, w - 0.18, h - 0.18, -0.4, face, rot=(4, 0, 0), name="radar_face")
    m.box("trim", w - 0.5, h - 0.42, -0.63, w - 0.26, h - 0.26, -0.5, badge, rot=(4, 0, 0), name="radar_lamp")


def cruise_stalk(m, where):
    lever(m, GREY, ((206, 214, 222), (70, 200, 100), (226, 58, 50)))


def cruise_radar(m, where):
    if where == "stalk":
        return lever(m, BLACK, ((206, 214, 222), (70, 200, 100), (226, 58, 50)))
    radar(m, 1.2, 1.7, SHINY, GREEN)


def cruise_radar_long(m, where):
    """Two of them in a case, and a camera between."""
    if where == "stalk":
        return lever(m, M.brushed((196, 199, 205)), ((206, 214, 222), (70, 170, 255), (226, 58, 50)))
    radar(m, 2.2, 1.7, M.on(M.flat((16, 17, 21), 0.0), M.slats((24, 26, 32), (14, 15, 18), 0.5, 0.2, vertical=True)), BLUE)
    lens(m, 0.0, 0.85, -0.55, -1, 0.5, "crl")


# ---------------------------------------------------------------- lane cameras

def lane_warning(m):
    m.box("trim", -0.9, -0.75, -0.35, 0.9, 0.55, 0.45, CASE, name="lane_camera")
    lens(m, 0.0, -0.1, -0.3, -1, 0.42, "lcl")
    m.box("trim", -0.3, 0.5, -0.45, 0.3, 0.95, 0.2, BLACK, name="lane_mount")
    m.box("trim", -0.14, -0.3, 0.42, 0.14, -0.02, 0.5, GREEN, name="lane_lamp")


def lane_keeping(m):
    """Three eyes: one for near, one for far, and one for what's at the edges."""
    m.box("trim", -1.7, -0.85, -0.35, 1.7, 0.45, 0.5, CASE, name="lane_camera")
    m.box("trim", -1.3, 0.4, -0.45, 1.3, 0.95, 0.3, BLACK, name="lane_mount")
    for x, r in ((-1.1, 0.34), (0.0, 0.46), (1.1, 0.34)):
        lens(m, x, -0.2, -0.3, -1, r, "lk%d" % (r * 100))
    for x, c in ((-0.35, GREEN), (0.1, BLUE)):
        m.box("trim", x, -0.32, 0.47, x + 0.25, -0.08, 0.55, c, name="lane_lamp", share="lkl%d" % (x > 0))


# ---------------------------------------------------------------- parking sensors

def sensor(m, ring):
    P.tube(m, "trim", (0, 0, 1.6), (0, 0, -0.12), 0.55, ring, 10, "park_sensor", "pse")
    P.roundel(m, "trim", (0, 0, -0.13), 2, -1, 0.55, ring, "park_sensor", "psr")
    P.roundel(m, "trim", (0, 0, -0.17), 2, -1, 0.42, M.flat((26, 27, 31), 0.0), "park_sensor", "psf")


def bars(m, x0, y0, z, step, n):
    """How near it is, in green, yellow and red."""
    for i in range(n):
        c = (70, 200, 100) if i < n - 4 else (244, 196, 48) if i < n - 2 else (226, 58, 50)
        m.box("trim", x0 + i * step, y0, z, x0 + i * step + step * 0.72, y0 + 0.3 + 0.07 * i, z + 0.08, M.flat(c, 0.0, edged=False), name="park_bar", share="pb%d%d" % (i, n))


def park_assist(m, where):
    if where == "eye":
        return sensor(m, BLACK)
    m.box("trim", -1.3, 0.0, -0.4, 1.3, 1.15, 0.4, BLACK, rot=(-8, 0, 0), name="park_panel")
    bars(m, -1.1, 0.3, 0.42, 0.37, 6)


def park_valet(m, where):
    if where == "eye":
        return sensor(m, M.brushed((70, 150, 220)))
    m.box("trim", -1.7, 0.0, -0.4, 1.7, 1.75, 0.4, CASE, rot=(-8, 0, 0), name="park_panel")
    m.box("trim", -1.5, 0.35, 0.34, -0.15, 1.55, 0.5, M.label("P", (250, 252, 255), (42, 104, 214), bold=True), rot=(-8, 0, 0), name="park_sign")
    bars(m, 0.05, 0.45, 0.44, 0.24, 6)


# ---------------------------------------------------------------- what comes when it's called

def summon_basic(m):
    """A puck on a magnet, with an aerial."""
    m.ring("trim", (0, 0.3, 0), 0.0, 1.05, 0.3, 14, BLACK, 1, "summon_puck", "sbp")
    P.roundel(m, "trim", (0, 0.62, 0), 1, 1, 1.0, CASE, "summon_puck", "sbt")
    m.box("trim", -0.2, 0.6, -0.7, 0.2, 0.7, -0.3, GREEN, name="summon_lamp")
    m.rod("trim", (0, 0.5, 0.3), (0, 2.7, 1.2), 0.09, BLACK, "summon_aerial")
    m.box("trim", -0.16, 2.6, 1.04, 0.16, 2.92, 1.36, M.flat((226, 58, 50), 0.02), name="summon_tip")


def summon_smart(m):
    """What goes round and round on top of cars that need nobody in them."""
    m.box("trim", -1.7, 0.0, -1.2, 1.7, 0.5, 1.3, CASE, name="summon_foot")
    for q in (-1, 1):
        m.box("trim", q * 1.35 - 0.3, 0.08, -1.32, q * 1.35 + 0.3, 0.42, -1.1, SHINY, name="summon_eye", share="sse")
    m.ring("trim", (0, 0.7, 0), 0.0, 1.05, 0.22, 16, M.brushed((196, 199, 205)), 1, "summon_neck", "ssn")
    m.ring("trim", (0, 1.5, 0), 0.0, 1.25, 0.6, 16, SHINY, 1, "summon_drum", "ssd")
    m.ring("trim", (0, 1.5, 0), 0.0, 1.29, 0.09, 16, BLUE, 1, "summon_band", "ssb")
    m.ring("trim", (0, 2.2, 0), 0.0, 1.3, 0.14, 16, LIGHT, 1, "summon_cap", "ssc")
    P.roundel(m, "trim", (0, 2.36, 0), 1, 1, 1.26, LIGHT, "summon_cap", "sst")


# ---------------------------------------------------------------- for the inventory's pictures

def dressed(m, id):
    kind = id.split("_")[0]
    make = globals()[id]
    if kind == "cruise":
        if "radar" not in id:
            return make(m, "stalk")
        make(m, "nose")
        with m.placed((0, 0, 0), (0, 0, 0), to=(-1.6, -1.6, -1.2)):
            make(m, "stalk")
    else:
        make(m, "panel")
        for x in (-0.95, 0.95) if id == "park_assist" else (-1.3, 0.0, 1.3):
            with m.placed((0, 180, 0), (0, 0, 0), to=(x, -0.8, 1.2)):
                make(m, "eye")


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places."""
    s, fr, c, r = f.size, f.front, f.cabin, f.rear
    at = lambda x, y, z, turned=False, mirrored=False, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), mirrored, turned)
    front = lambda x, y, z: (fr.bend(np.array([[x, y, z]], float))[0] if fr.bend is not None else (x, y, z))
    back = lambda x, y, z: (r.bend(np.array([[x, y, z]], float))[0] if r.bend is not None else (x, y, z))
    x = D.seat_x(s)
    wheel = min(s.seat + 6.2, s.belt + 0.6)
    out = {}
    rx, ry, rz = front(s.W * 0.24, fr.lo + 0.55, -fr.len)
    out["cruise_control"] = [at(-x, wheel - 1.2, f.cowl + max(6.0, c.rows[0] - 6.0) - 1.1, v="stalk"), at(rx, ry, rz + f.cowl - 0.7, v="nose")]
    out["lane_camera"] = [at(3.9, c.head[1] - 1.2, f.cowl + c.head[0] + 0.45)]
    eyes = []
    for k in (-0.74, -0.44, 0.44, 0.74) if not fr.open else (-0.52, -0.22, 0.22, 0.52):
        ex, ey, ez = front(s.W * k, fr.lo - 0.95, -fr.len)
        eyes.append(at(ex, ey, ez + f.cowl - 0.75, v="eye"))
    for k in (-0.74, -0.44, 0.44, 0.74):
        ex, ey, ez = back(s.W * k, s.sill + 2.8, r.len)
        eyes.append(at(ex, ey if not f.rig else s.rail - 1.2, ez + f.bulk + 0.75, turned=True, v="eye"))
    out["park_assist"] = eyes + [at(s.W * 0.80, s.belt + 0.3, f.cowl + 2.4, v="panel")]
    out["summon"] = [at(0, c.head[1] + 0.35, f.cowl + c.head[0] + 1.7)]
    out["summon_dash"] = [at(-s.W * 0.30, s.belt + 0.3, f.cowl + 1.6)]
    return out


MESHES = os.path.join(kit.ROOT, "src/main/resources/assets/reikocars/custom")


@functools.lru_cache(None)
def skin(part, variant):
    """The triangles of a part as it was written (custom.py's Part.write): [n, 3 corners, 3]."""
    data = open(os.path.join(MESHES, part, variant + ".mesh"), "rb").read()
    out, at = [], 5
    for _ in range(data[4]):
        _, _, count = struct.unpack_from(">BBH", data, at)
        at += 4
        for _ in range(count):
            q = np.array(struct.unpack_from(">12h", data, at), float).reshape(4, 3) / 128
            out += [q[[0, 1, 2]], q[[0, 2, 3]]]
            at += 43
    return np.array(out)


def outermost(faces, x, y, sign):
    """How far out (towards `sign` on z) the last thing is at x, y; NaN if there's nothing."""
    a, u, v = faces[:, 0], faces[:, 1] - faces[:, 0], faces[:, 2] - faces[:, 0]
    d = u[:, 0] * v[:, 1] - v[:, 0] * u[:, 1]
    d = np.where(abs(d) < 1e-6, np.nan, d)
    s = ((x - a[:, 0]) * v[:, 1] - v[:, 0] * (y - a[:, 1])) / d
    t = (u[:, 0] * (y - a[:, 1]) - (x - a[:, 0]) * u[:, 1]) / d
    on = (s >= -1e-6) & (t >= -1e-6) & (s + t <= 1 + 1e-6)
    z = (a[:, 2] + s * u[:, 2] + t * v[:, 2])[on]
    return z.max() if len(z) and sign > 0 else z.min() if len(z) else np.nan


@functools.lru_cache(None)
def socket(part, variant, x, y, z, sign):
    """The flattest bit of a bumper near where an eye goes in a plain one; None if there's no room for one."""
    faces, best = skin(part, variant), None
    faces = faces[(faces[:, :, 0].min(1) < x + 1.8) & (faces[:, :, 0].max(1) > x - 1.8) & (faces[:, :, 1].min(1) < y + 4.6) & (faces[:, :, 1].max(1) > y - 4.6)]
    for dx in (0.0, 0.5, -0.5, 1.1, -1.1):
        for dy in np.arange(-4.0, 4.01, 0.4):
            about = [outermost(faces, x + dx + ox, y + dy + oy, sign) for ox, oy in ((0, 0), (0.45, 0), (-0.45, 0), (0, 0.45), (0, -0.45))]
            if np.isnan(about).any():
                continue
            sunk = sign * (z - about[0])  # (better on the front of it than on something behind)
            cost = abs(dy) * 0.12 + abs(dx) * 0.2 + (max(about) - min(about)) * 2.0 + max(0.0, sunk) * 0.6
            if best is None or cost < best[0]:
                best = (cost, x + dx, y + dy, np.median(about))
    return best and best[1:]


def sensors(f):
    """Where a parking assist's eyes go on frame `f` in each bumper there is, as {"sensors_<bumper>": [...]}: in its skin. Read from the bumpers
    as they were made, so make those first."""
    out = {}
    plain = [e for e in places(f)["park_assist"] if e[0] == "eye"]
    for end, variant, off, sign in (("front", f.front.id, f.cowl, -1), ("rear", f.rear.id, f.bulk, 1)):
        eyes = [e for e in plain if (e[3] < 0) == (sign < 0) and e[1] < 0]  # (the other side's the same)
        for path in sorted(glob.glob(os.path.join(MESHES, "bumper_%s_*" % end, variant + ".mesh"))):
            part = os.path.basename(os.path.dirname(path))
            found = [socket(part, variant, e[1], e[2], round(e[3] - off, 3), sign) for e in eyes]
            if None not in found:
                out["sensors_" + part] = [("eye", round(float(q * x), 2), round(float(y), 2), round(float(z + off + sign * 0.04), 2), False, sign > 0) for x, y, z in found for q in (1, -1)]
    return out


PARTS = {k: ("cruise", v) for k, v in dict(globals()).items() if k.startswith("cruise_radar") and callable(v)}
PARTS |= {"cruise_stalk": ("stalk", cruise_stalk)}
PARTS |= {k: ("park", v) for k, v in dict(globals()).items() if k.startswith("park_") and callable(v)}
PARTS |= {k: ("one", v) for k, v in dict(globals()).items() if k.startswith(("lane_", "summon_")) and callable(v)}
