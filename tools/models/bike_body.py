"""Custom motorcycles' bodywork: tanks, seats, fenders, tails, fairings, side covers and luggage. Each fits itself to the frame it's for."""
import math

import numpy as np

import bike_dims as D
import mats as M
import parts as P
from bike_frames import path
from covers import INSERT, MAIN, hide
from custom_frames import coated, tube

BLACK, IRON, ALU, GOLD = M.flat((34, 35, 38), 0.05), M.flat((78, 80, 86), 0.08), M.brushed((186, 189, 196), 0.07), M.brushed((214, 170, 74), 0.06)
HIDE, TAN, OX = M.leather((42, 43, 47)), M.leather((126, 78, 42)), M.leather((92, 34, 30))
SMOKE, CLEAR = M.glass((60, 72, 88), 130, seal=0.3), M.glass((150, 170, 184), 80, seal=0.3)


def shell(m, bone, secs, mat=None, caps=(True, True), name="panel", closed=False, back=None, tol=0.2, grow=0.15):
    """A shape lofted along z, both sides of the middle: `secs` are (z, [(x, y), ...]) half sections from the bottom round to the top."""
    mat = mat or M.paint
    secs = [(float(z), np.array(p, float)) for z, p in secs]
    for (z0, p), (z1, q) in zip(secs, secs[1:]):
        mid = np.array([0, (p[:, 1].mean() + q[:, 1].mean()) / 2, (z0 + z1) / 2])
        for j in range(len(p) - 1):
            quad = np.array([(*p[j], z0), (*p[j + 1], z0), (*q[j + 1], z1), (*q[j], z1)])
            for s in (-1, 1):
                k = quad * [s, 1, 1]
                m.surface(bone, k, mat, None, name, tol, back, k.mean(0) - mid * [1, 1, 1], grow)
        if closed:
            m.surface(bone, np.array([(-p[0][0], p[0][1], z0), (p[0][0], p[0][1], z0), (q[0][0], q[0][1], z1), (-q[0][0], q[0][1], z1)]), mat, None, name, 0.4, back, (0, -1, 0))
    for (z, p), o, on in ((secs[0], -1, caps[0]), (secs[-1], 1, caps[1])):
        if on:
            for a, b in zip(p, p[1:]):
                if abs(a[1] - b[1]) > 0.02:
                    m.panel(bone, [(-a[0], a[1], z), (a[0], a[1], z), (b[0], b[1], z), (-b[0], b[1], z)], mat, out=(0, 0, o), name=name)


# ---------------------------------------------------------------- tanks: along the backbone, from its front

def on_spine(m, f, up=0.0):
    return m.placed((f.pitch, 0, 0), (0, 0, 0), (0, f.back[0] + up, f.back[1] + 0.8))


def cap(m, y, z, mat=M.chrome, r=0.75, x=0.0):
    P.tube(m, "trim", (x, y - 0.3, z), (x, y + 0.45, z), r, mat, 10, "fuel_cap", "fuelcap")


def tank(shape, mat=None, extra=None, fill=1.0, up=0.0):
    """`shape` is [(how far along it, [(x, y), ...])], for a tank 9 long."""
    def f(m, f):
        L = f.tank * fill
        k = min(1.12, max(0.62, L / 9.0))
        with on_spine(m, f, up):
            shell(m, "body", [(t * L, [(x * k, y * k) for x, y in p]) for t, p in shape], mat, closed=True, name="tank")
            if extra:
                extra(m, L, k)
    return "bike", f


def badge(m, x, y, z, w=1.6, h=0.7, mat=M.chrome):
    for s in (-1, 1):
        m.box("trim", s * x - 0.12, y - h / 2, z - w / 2, s * x + 0.12, y + h / 2, z + w / 2, mat, name="tank_badge")


def drop(m, L, k):
    cap(m, 5.0 * k, L * 0.34)
    badge(m, 3.72 * k, 2.6 * k, L * 0.36, 2.2)
    m.box("trim", -0.35, 3.9 * k, L * 0.55, 0.35, 4.3 * k, L * 0.8, M.chrome, rot=(16, 0, 0), name="tank_strip")


TEARDROP = [(0.0, [(0.9, 0.4), (1.7, 1.2), (1.9, 2.6), (1.0, 3.6), (0, 3.8)]), (0.14, [(1.6, -0.6), (3.0, 0.8), (3.2, 2.8), (1.9, 4.4), (0, 4.8)]), (0.42, [(1.7, -0.9), (3.4, 0.6), (3.6, 2.6), (2.1, 4.4), (0, 4.9)]),
            (0.75, [(1.2, -0.4), (2.4, 0.5), (2.5, 1.8), (1.5, 3.1), (0, 3.5)]), (1.0, [(0.5, 0.2), (0.9, 0.6), (0.9, 1.1), (0.5, 1.6), (0, 1.7)])]
PEANUT = [(0.0, [(0.7, 0.8), (1.3, 1.4), (1.4, 2.6), (0.8, 3.4), (0, 3.6)]), (0.16, [(1.2, 0.3), (2.0, 1.2), (2.1, 3.0), (1.3, 4.2), (0, 4.5)]), (0.75, [(1.2, 0.3), (2.0, 1.1), (2.0, 2.7), (1.2, 3.7), (0, 4.0)]),
          (1.0, [(0.7, 0.7), (1.1, 1.2), (1.1, 2.0), (0.6, 2.6), (0, 2.8)])]
FAT = [(0.0, [(1.1, 0.0), (2.2, 1.0), (2.4, 2.6), (1.4, 3.7), (0, 3.7)]), (0.14, [(1.9, -1.2), (3.6, 0.4), (3.9, 2.6), (2.4, 4.4), (0, 4.3)]), (0.5, [(2.0, -1.4), (4.0, 0.2), (4.2, 2.4), (2.6, 4.2), (0, 4.1)]),
       (0.82, [(1.6, -0.8), (3.1, 0.2), (3.2, 1.8), (1.9, 3.1), (0, 3.1)]), (1.0, [(0.9, -0.1), (1.7, 0.4), (1.7, 1.4), (1.0, 2.1), (0, 2.1)])]
COFFIN = [(0.0, [(1.2, 0.2), (1.2, 2.6), (0.7, 3.2), (0, 3.3)]), (0.3, [(3.4, 0.2), (3.4, 3.0), (2.4, 3.9), (0, 4.0)]), (1.0, [(1.3, 0.2), (1.3, 1.9), (0.8, 2.4), (0, 2.5)])]
CAFE = [(0.0, [(1.2, 0.2), (2.0, 1.2), (2.1, 2.8), (1.3, 3.8), (0, 4.0)]), (0.12, [(1.9, -0.6), (3.2, 0.8), (3.4, 3.0), (2.4, 4.4), (0, 4.8)]), (0.5, [(1.9, -0.7), (3.4, 0.7), (3.6, 2.9), (2.4, 4.4), (0, 4.8)]),
        (0.66, [(1.4, -0.5), (2.2, 0.7), (2.4, 2.7), (2.2, 4.0), (0, 4.4)]), (1.0, [(1.2, -0.2), (1.9, 0.6), (2.0, 2.0), (1.5, 3.0), (0, 3.2)])]
SPORT = [(0.0, [(1.4, 0.8), (2.4, 1.8), (2.6, 3.8), (1.6, 5.0), (0, 5.3)]), (0.2, [(2.2, 0.0), (3.6, 1.6), (4.1, 4.2), (2.6, 6.0), (0, 6.5)]), (0.52, [(2.2, 0.0), (3.8, 1.4), (4.0, 3.8), (2.6, 5.6), (0, 6.1)]),
         (0.76, [(1.6, 0.0), (2.2, 1.0), (2.4, 2.8), (1.8, 4.2), (0, 4.7)]), (1.0, [(1.4, 0.0), (1.9, 0.6), (1.9, 1.6), (1.3, 2.5), (0, 2.7)])]
SLIM = [(0.0, [(0.8, 0.4), (1.4, 1.2), (1.4, 2.6), (0.8, 3.4), (0, 3.6)]), (0.2, [(1.4, -0.4), (2.4, 0.8), (2.4, 2.6), (1.4, 3.6), (0, 3.9)]), (0.7, [(1.4, -0.4), (2.2, 0.6), (2.1, 2.0), (1.3, 3.0), (0, 3.2)]),
        (1.0, [(1.1, 0.0), (1.6, 0.5), (1.6, 1.4), (1.0, 2.0), (0, 2.1)])]


def fat(m, L, k):
    """A chrome console down the middle, and a cap each side of it."""
    m.box("trim", -0.95, 3.8 * k, L * 0.14, 0.95, 4.75 * k, L * 0.7, M.chrome, rot=(3, 0, 0), name="tank_console")
    for s in (-1, 1):
        cap(m, 3.9 * k, L * 0.3, r=0.7, x=s * 2.1 * k)
    badge(m, 4.3 * k, 2.2 * k, L * 0.42, 2.6, 0.6)


def coffin(m, L, k):
    cap(m, 4.0 * k, L * 0.34)
    for s in (-1, 1):  # a line along its edge
        m.rod("trim", (s * 1.25 * k, 2.9 * k, 0.1), (s * 3.45 * k, 3.45 * k, L * 0.3), 0.12, GOLD, "pinstripe")
        m.rod("trim", (s * 3.45 * k, 3.45 * k, L * 0.3), (s * 1.35 * k, 2.2 * k, L), 0.12, GOLD, "pinstripe")


def cafe(m, L, k):
    cap(m, 4.8 * k, L * 0.36, M.steel, 0.85)
    m.box("trim", -0.4, 4.6 * k, 0.4, 0.4, 5.05 * k, L * 0.26, M.leather((126, 78, 42)), name="tank_strap")
    for s in (-1, 1):  # rubber, where knees go
        m.panel("trim", [(s * 2.5 * k, 0.9 * k, L * 0.68), (s * 2.55 * k, 2.8 * k, L * 0.68), (s * 2.15 * k, 2.2 * k, L * 0.94), (s * 2.1 * k, 0.8 * k, L * 0.94)], M.slats((52, 53, 58), (30, 31, 34), 0.5, 0.3), out=(s, 0, 0), name="knee_pad")
    badge(m, 3.6 * k, 2.4 * k, L * 0.34, 2.0, 0.6)


def sport(m, L, k):
    cap(m, 6.5 * k, L * 0.3, M.brushed((60, 62, 68)), 0.95)
    m.panel("trim", [(-1.1 * k, 5.9 * k, L * 0.55), (1.1 * k, 5.9 * k, L * 0.55), (0.6 * k, 4.9 * k, L * 0.76), (-0.6 * k, 4.9 * k, L * 0.76)], M.flat((38, 39, 43), 0.05), out=(0, 1, 0.4), name="tank_pad")


def slim(m, L, k):
    cap(m, 3.9 * k, L * 0.28, M.flat((206, 40, 36), 0.03))
    m.rod("trim", (0, 4.3 * k, L * 0.28), (0.4, 5.0 * k, -0.8), 0.12, BLACK, "breather_hose")


def tank_jerry(m, f):
    """Somebody's jerrycan, on its side."""
    L = min(f.tank * 0.86, 8.4)
    with on_spine(m, f):
        k = min(1.0, max(0.66, L / 7.4))
        m.box("body", -1.9 * k, 0.2, 0.3, 1.9 * k, 4.9 * k, L, M.paint_edged, name="tank")
        for s in (-1, 1):
            for a, b in (((0.9, 1.0), (4.2, L - 0.8)), ((4.2, 1.0), (0.9, L - 0.8))):  # the X pressed in its sides
                m.rod("body", (s * 1.95 * k, a[0] * k, a[1]), (s * 1.95 * k, b[0] * k, b[1]), (0.3, 0.12), M.paint_edged, "tank_press")
            m.box("trim", s * 2.0 * k - 0.1, 0.0, L * 0.22, s * 2.0 * k + 0.1, 5.1 * k, L * 0.32, HIDE, name="tank_strap")
        m.box("trim", -2.0 * k, 4.8 * k, L * 0.22, 2.0 * k, 5.1 * k, L * 0.32, HIDE, name="tank_strap")
        cap(m, 5.0 * k, 1.2, BLACK, 0.6)
        for x in (-1.0, 0, 1.0):
            m.box("body", x * k - 0.22, 5.5 * k, L * 0.42, x * k + 0.22, 5.9 * k, L * 0.8, M.paint_edged, name="can_handle", share="canhandle")
        for z in (0.42, 0.78):
            m.box("body", -1.25 * k, 4.8 * k, L * z - 0.2, 1.25 * k, 5.8 * k, L * z + 0.2, M.paint_edged, name="can_handle", share="canpost")


def pack(big):
    """A battery where the tank would be, with a gauge along it; a bigger one hangs down over the motor as well."""
    glow = M.flat((60, 220, 130), 0.02, edged=False)

    def f(m, f):
        L = f.tank
        k = min(1.12, max(0.62, L / 9.0))
        with on_spine(m, f):
            shell(m, "body", [(0.0, [(1.8 * k, 0.4), (2.4 * k, 1.4 * k), (2.4 * k, 3.2 * k), (1.6 * k, 4.2 * k), (0, 4.3 * k)]), (L * 0.22, [(2.6 * k, 0.0), (3.3 * k, 1.2 * k), (3.3 * k, 3.8 * k), (2.3 * k, 4.9 * k), (0, 5.0 * k)]),
                              (L * 0.72, [(2.4 * k, 0.0), (3.0 * k, 1.0 * k), (3.0 * k, 3.0 * k), (2.1 * k, 4.0 * k), (0, 4.1 * k)]), (L, [(1.4 * k, 0.2), (1.8 * k, 0.8 * k), (1.8 * k, 1.8 * k), (1.2 * k, 2.4 * k), (0, 2.5 * k)])],
                  closed=True, name="battery_shell")
            for s in (-1, 1):
                m.panel("trim", [(s * 3.36 * k, 1.5 * k, L * 0.26), (s * 3.36 * k, 2.9 * k, L * 0.26), (s * 3.12 * k, 2.4 * k, L * 0.68), (s * 3.12 * k, 1.2 * k, L * 0.68)], BLACK, out=(s, 0, 0), name="battery_gauge")
                for i in range(5):
                    z = L * (0.29 + i * 0.075)
                    x = 3.44 * k - i * 0.05
                    m.panel("lights", [(s * x, 1.8 * k - i * 0.08, z), (s * x, 2.6 * k - i * 0.08, z), (s * x, 2.55 * k - i * 0.08, z + L * 0.045), (s * x, 1.75 * k - i * 0.08, z + L * 0.045)], glow, out=(s, 0, 0), name="battery_gauge")
            m.box("trim", -0.7, 4.6 * k, L * 0.3, 0.7, 5.3 * k, L * 0.48, M.flat((240, 126, 24), 0.03), name="charge_port")
        if big:
            y, z = f.gear
            top = f.spine_at(z - 1.0) - 0.7
            m.box("trim", -2.3, y + 6.7, f.down + 1.0, 2.3, max(y + 7.6, top), z + 1.4, {"*": coated((52, 54, 60)), "east": M.on(coated((52, 54, 60)), M.letters("400V", (240, 200, 40))), "west": M.on(coated((52, 54, 60)), M.letters("400V", (240, 200, 40)))}, name="battery_box")
            for s in (-1, 1):
                for t in (0.25, 0.75):
                    zz = f.down + 1.0 + (z + 0.4 - f.down) * t
                    m.box("trim", s * 2.36 - 0.14, y + 6.6, zz - 0.3, s * 2.36 + 0.14, max(y + 7.6, top) + 0.1, zz + 0.3, ALU, name="battery_strap")
    return "bike", f


# ---------------------------------------------------------------- seats

# A saddle can be covered in anything; so can what somebody leans on.
COVER = hide(MAIN, puff=0.05)


def pad(m, f, z0, z1, rows, mat=COVER, low=0.0, name="seat", bone="trim"):
    """A cushion on the seat's pan: `rows` are (how far along it, half its width, how thick)."""
    secs = []
    for t, w, h in rows:
        z = z0 + (z1 - z0) * t
        y = f.pan(z) + low
        secs.append((z, [(w * 0.8, y), (w, y + h * 0.42), (w * 0.76, y + h * 0.9), (0, y + h)]))
    shell(m, bone, secs, mat, name=name)


def width(f):
    return 0.72 if f.style == "mini" else 1.0


def pan(m, f, z0, z1, w, mat=BLACK):
    a, b = f.pan(z0), f.pan(z1)
    mid = (z0 + z1) / 2
    for p, q in ((z0, mid), (mid, z1)):
        m.panel("trim", [(-w, f.pan(p) - 0.08, p), (w, f.pan(p) - 0.08, p), (w, f.pan(q) - 0.08, q), (-w, f.pan(q) - 0.08, q)], mat, out=(0, -1, 0), name="seat_pan")


def saddle_spring(m, f):
    """A sprung tractor seat in tan leather."""
    k = width(f)
    z = f.hips[0][1]
    y = f.pan(z) + 1.4
    for s in (-1, 1):
        for i in range(4):
            P.tube(m, "trim", (s * 1.7 * k, f.pan(z + 2.0) - 0.4 + i * 0.5, z + 2.0), (s * 1.7 * k, f.pan(z + 2.0) - 0.15 + i * 0.5, z + 2.0), 0.62, M.chrome, 8, "seat_spring", "seatspring")
    m.rod("trim", (0, f.pan(z - 3.4) - 0.2, z - 3.2), (0, y + 0.1, z - 2.6), 0.4, IRON, "seat_hinge")
    k *= 1.0
    shell(m, "trim", [(z - 3.8, [(0.5 * k, y), (0.8 * k, y + 0.4), (0.5 * k, y + 0.8), (0, y + 0.9)]), (z - 1.6, [(1.2 * k, y - 0.1), (1.7 * k, y + 0.4), (1.2 * k, y + 0.9), (0, y + 0.9)]),
                      (z + 0.8, [(2.9 * k, y - 0.1), (3.7 * k, y + 0.5), (3.0 * k, y + 1.1), (0, y + 0.7)]), (z + 2.8, [(3.0 * k, y + 0.2), (3.7 * k, y + 1.1), (2.9 * k, y + 1.9), (0, y + 1.6)]),
                      (z + 3.6, [(2.2 * k, y + 0.8), (2.6 * k, y + 1.4), (2.0 * k, y + 2.0), (0, y + 1.9)])], COVER, closed=True, name="seat")
    for s in (-1, 1):
        for i in range(4):
            m.box("trim", s * (1.4 + i * 0.62) * k - 0.14, y + 1.2 + i * 0.1, z + 2.9 - i * 0.12, s * (1.4 + i * 0.62) * k + 0.14, y + 1.5 + i * 0.1, z + 3.2 - i * 0.12, M.chrome, name="stud", share="stud")


def saddle_solo(m, f):
    k = width(f)
    z = f.hips[0][1]
    z1 = min(f.s1, z + 4.4)
    pan(m, f, f.s0, z1, 2.4 * k)
    pad(m, f, f.s0 - 0.4, z1, [(0, 1.1 * k, 1.0), (0.35, 1.9 * k, 1.3), (0.62, 3.3 * k, 1.4), (0.88, 3.4 * k, 2.3), (1, 2.8 * k, 2.6)])


def saddle_king_queen(m, f):
    """A deep seat in front, a throne behind, and button tufting all over."""
    k = width(f)
    tuft = hide(INSERT, puff=0.06)
    z = f.hips[0][1]
    z1 = max(f.s1, z + 4.4)
    pan(m, f, f.s0, f.s1, 2.4 * k)
    step = z + 2.2
    pad(m, f, f.s0 - 0.4, step, [(0, 1.1 * k, 1.0), (0.4, 2.2 * k, 1.4), (0.7, 3.4 * k, 1.5), (1, 3.4 * k, 2.8)], tuft)
    pad(m, f, step, z1, [(0, 2.9 * k, 3.2), (0.4, 2.8 * k, 2.8), (1, 2.4 * k, 3.0)], tuft)
    y = f.pan(z1)
    m.box("trim", -2.1 * k, y + 1.6, z1 - 0.9, 2.1 * k, y + 8.6, z1 + 0.5, tuft, rot=(-12, 0, 0), pivot=(0, y + 1.6, z1), name="queen_back")
    m.box("trim", -2.3 * k, y + 8.2, z1 - 1.3, 2.3 * k, y + 9.0, z1 + 1.1, tuft, rot=(-12, 0, 0), pivot=(0, y + 1.6, z1), name="queen_back")


def saddle_banana(m, f):
    """Long, narrow and ribbed, straight off a kid's bicycle."""
    k = width(f)
    ribs = hide(INSERT)
    pan(m, f, f.s0, f.s1, 1.9 * k)
    pad(m, f, f.s0 - 0.6, f.s1 + 0.6, [(0, 1.0 * k, 1.0), (0.25, 2.0 * k, 1.3), (0.6, 2.4 * k, 1.5), (0.85, 2.4 * k, 2.3), (1, 1.9 * k, 3.0)], ribs)


def saddle_cafe(m, f):
    """A flat strip of leather, and a hump where a passenger would be."""
    k = width(f)
    z1 = f.s1 + 0.6
    hump = max(f.hips[0][1] + 1.9, z1 - 5.0)
    pan(m, f, f.s0, f.s1, 2.1 * k)
    pad(m, f, f.s0 - 0.4, hump + 0.3, [(0, 1.4 * k, 1.0), (0.4, 2.3 * k, 1.2), (1, 2.5 * k, 1.4)], hide(INSERT))
    y0, y1 = f.pan(hump), f.pan(z1)
    shell(m, "body", [(hump, [(2.0 * k, y0 - 0.3), (2.6 * k, y0 + 0.8), (2.2 * k, y0 + 2.4), (0, y0 + 3.0)]), (hump + (z1 - hump) * 0.5, [(2.0 * k, y0 - 0.2), (2.6 * k, y0 + 1.0), (2.0 * k, y0 + 2.6), (0, y0 + 3.2)]),
                      (z1 + 0.8, [(1.2 * k, y1 + 0.4), (1.5 * k, y1 + 0.9), (1.2 * k, y1 + 1.6), (0, y1 + 1.9)])], closed=True, name="seat_hump")


def saddle_sport(m, f):
    """A thin pad for the rider, and a thinner one, higher up, for somebody brave."""
    k = width(f)
    z = f.hips[0][1]
    step = z + 2.4
    grip = hide(INSERT)
    pan(m, f, f.s0, f.s1, 2.0 * k)
    pad(m, f, f.s0 - 0.6, step, [(0, 1.5 * k, 0.9), (0.45, 2.3 * k, 1.1), (0.8, 2.7 * k, 1.2), (1, 2.4 * k, 2.2)])
    if f.s1 - step > 2.0:
        pad(m, f, step + 0.2, f.s1 + 0.4, [(0, 1.9 * k, 2.0), (0.5, 2.0 * k, 1.8), (1, 1.4 * k, 1.5)], grip)


def saddle_motocross(m, f):
    """As narrow as it can be, all the way up the tank."""
    k = width(f)
    c = hide(INSERT)
    pan(m, f, f.s0, f.s1, 1.5 * k)
    pad(m, f, f.s0 - 2.0, f.s1 + 0.4, [(0, 1.1 * k, 1.9), (0.3, 1.7 * k, 1.6), (0.7, 1.9 * k, 1.8), (1, 1.5 * k, 1.5)], c)
    pad(m, f, f.s0 + 1.0, f.s1 - 0.8, [(0, 1.1 * k, 0.5), (1, 1.2 * k, 0.5)], M.slats((52, 53, 58), (34, 35, 38), 0.5, 0.3), low=1.42, name="gripper")


def saddle_touring(m, f):
    """An armchair. Two, if there's room."""
    k = width(f)
    z = f.hips[0][1]
    step = z + 2.4
    seam = hide(INSERT, puff=0.06)
    z1 = max(f.s1, step + 2.0)
    pan(m, f, f.s0, f.s1, 2.6 * k)
    pad(m, f, f.s0 - 0.4, step, [(0, 1.4 * k, 1.1), (0.35, 2.6 * k, 1.5), (0.68, 3.9 * k, 1.8), (1, 4.0 * k, 3.4)], seam)
    pad(m, f, step, z1, [(0, 3.4 * k, 3.4), (0.4, 3.5 * k, 3.0), (1, 3.1 * k, 3.4)], seam)
    y = f.pan(step)
    m.box("trim", -1.9 * k, y + 3.2, step - 0.5, 1.9 * k, y + 6.4, step + 0.4, seam, rot=(-10, 0, 0), name="backrest")
    for s in (-1, 1):
        m.rod("trim", (s * 0.8 * k, y + 1.8, step + 0.4), (s * 0.8 * k, y + 5.0, step + 0.6), 0.24, M.chrome, "backrest_post")


# ---------------------------------------------------------------- the back fender or tail, which carries the taillight and the plate

def gap(f):
    """How far out a fixed fender is, to clear the wheel on its springs."""
    return f.rr + (0.75 if f.hard else 1.7 if f.style != "dirt" else 2.2)


def at(f, R, deg):
    t = math.radians(deg)
    return f.rr + R * math.cos(t), f.b + R * math.sin(t)


def struts(m, f, R, deg, mat, w, r=0.3, up=0.0):
    """What holds a fender up: from the axle on a hardtail, or from the seat rails."""
    y, z = at(f, R + up, deg)
    for s in (-1, 1):
        if f.hard:
            tube(m, (s * (w + 0.5), f.rr, f.b + 0.4), (s * (w + 0.2), y, z), r, mat, name="fender_strut")
        else:
            tube(m, (s * 1.9, f.pan(f.s1 - 1.0) - 0.6, f.s1 - 1.0), (s * (w + 0.1), y, z), r, mat, name="fender_strut")


# where each kind of tail puts the taillight: y, z, and how far it leans back
def lamp(f, tail):
    k = tail[5:]
    if k in ("cowl", "loop", "motocross"):
        lift, back = {"cowl": (1.0, 4.2), "loop": (-0.6, 1.7), "motocross": (0.2, 6.2)}[k]
        return f.pan(f.s1) + lift + (0.5 if k == "cowl" else 0), f.s1 + back * (0.75 if f.style == "mini" else 1.0), 0.0
    deg, extra = {"bobbed": (56, 0.5), "classic": (58, 0.7), "ducktail": (48, 0.9), "stretched": (64, 0.8)}[k]
    y, z = at(f, gap(f) + extra, deg)
    return y, z, 0.0


FENDERS = ("tail_bobbed", "tail_classic", "tail_stretched", "tail_loop")


def holder(m, f, tail):
    """A plate under the taillight, on a bracket."""
    y, z0, _ = lamp(f, tail)
    z, drop = z0, 2.9
    if tail in FENDERS:  # clear of the fender it's on, which is further back lower down
        R = gap(f) + (0.9 if tail != "tail_loop" else 0.4)
        z = min(z0 + 1.6, max(z0, f.b + math.sqrt(max(0.0, R * R - (y - drop - 1.4 - f.rr) ** 2))))
    m.rod("trim", (0, y - 0.2, z0 - 0.5), (0, y - drop, z + 0.1), 0.35, BLACK, "plate_hanger")
    P.plate(m, 1, y - drop, z + 0.55, w=4.0 if f.style != "mini" else 3.2, h=2.4)


def arc(m, bone, f, R, a0, a1, half, mat=None, n=None, thick=0.45, name="fender"):
    n = n or max(4, int(abs(a1 - a0) / 15))
    m.ring(bone, (0, f.rr, f.b), R, R + thick, half, n, mat or M.paint, 0, name, "fender%s" % name, start=a0, arc=a1 - a0)


def skirt(m, bone, f, R, a0, a1, x, deep=1.2, mat=None, n=None, name="fender_side"):
    n = n or max(4, int(abs(a1 - a0) / 15))
    for s in (-1, 1):
        m.ring(bone, (s * x, f.rr, f.b), R - deep, R + 0.2, 0.16, n, mat or M.paint, 0, name, "skirt%s" % name, start=a0, arc=a1 - a0)


def front_end(f, R):
    """How far forward a fender can come before it's into the seat post."""
    return -34 if f.hard else -28


def tail_bobbed(m, f):
    """Cut short."""
    R, w = gap(f), f.rear.w / 2 + 0.35
    arc(m, "body", f, R, front_end(f, R), 72, w)
    skirt(m, "body", f, R, front_end(f, R), 72, w, 0.7)
    struts(m, f, R, 40, M.chrome, w)
    holder(m, f, "tail_bobbed")


def tail_classic(m, f):
    """Deep, down to the axle, with a chrome rib along it."""
    R, w = gap(f), f.rear.w / 2 + 0.55
    arc(m, "body", f, R, front_end(f, R), 108, w)
    skirt(m, "body", f, R, front_end(f, R), 108, w, 1.9)
    arc(m, "trim", f, R + 0.42, front_end(f, R) + 6, 100, 0.22, M.chrome, thick=0.2, name="fender_rib")
    struts(m, f, R, 36, M.chrome, w)
    struts(m, f, R, 84, M.chrome, w, 0.24)
    holder(m, f, "tail_classic")


def tail_ducktail(m, f):
    """Kicks up at the end."""
    R, w = gap(f), f.rear.w / 2 + 0.4
    arc(m, "body", f, R, front_end(f, R), 46, w)
    skirt(m, "body", f, R, front_end(f, R), 46, w, 1.0)
    y, z = at(f, R + 0.2, 45)
    m.panel("body", [(-w, y, z), (w, y, z), (w * 0.72, y - 0.6, z + 3.2), (-w * 0.72, y - 0.6, z + 3.2)], M.paint, out=(0, 1, 0), name="ducktail", back=BLACK)
    m.panel("body", [(-w * 0.72, y - 0.6, z + 3.2), (w * 0.72, y - 0.6, z + 3.2), (w * 0.5, y + 0.7, z + 4.6), (-w * 0.5, y + 0.7, z + 4.6)], M.paint, out=(0, 1, -0.6), name="ducktail", back=BLACK)
    struts(m, f, R, 30, M.chrome, w)
    holder(m, f, "tail_ducktail")


def tail_stretched(m, f):
    """All the way down, and wide enough for bags to tuck into."""
    R, w = gap(f) + 0.1, f.rear.w / 2 + 0.9
    arc(m, "body", f, R, front_end(f, R), 112, w)
    skirt(m, "body", f, R, front_end(f, R), 112, w, 3.0)
    for s in (-1, 1):
        m.ring("trim", (s * (w + 0.18), f.rr, f.b), R - 2.9, R - 2.6, 0.08, 9, M.chrome, 0, "fender_trim", "stretchtrim", start=front_end(f, R), arc=112 - front_end(f, R))
    struts(m, f, R, 30, M.chrome, w)
    holder(m, f, "tail_stretched")


def tail_cowl(m, f):
    """A sharp little tail, high over the wheel."""
    k = 0.75 if f.style == "mini" else 1.0
    z, y = f.s1 - 1.6 * k, f.pan(f.s1 - 1.6)
    ly, lz, _ = lamp(f, "tail_cowl")
    shell(m, "body", [(z, [(2.0 * k, y - 1.5), (2.7 * k, y - 0.6), (2.5 * k, y + 0.4), (1.6 * k, y + 0.6), (0, y + 0.6)]), (z + 2.8 * k, [(1.6 * k, y - 0.8), (2.4 * k, y + 0.2), (2.0 * k, y + 1.3), (1.2 * k, y + 1.7), (0, y + 1.8)]),
                      (lz - 0.2, [(0.7 * k, ly - 0.6), (1.2 * k, ly - 0.1), (1.0 * k, ly + 0.5), (0.6 * k, ly + 0.8), (0, ly + 0.9)])], name="tail_cowl")
    m.panel("trim", [(-2.0 * k, y - 1.5, z), (2.0 * k, y - 1.5, z), (0.8 * k, ly - 0.6, lz - 0.2), (-0.8 * k, ly - 0.6, lz - 0.2)], BLACK, out=(0, -1, 0), name="undertail")
    arc(m, "trim", f, f.rr + 0.5, -50, 18, f.rear.w / 2 + 0.2, BLACK, 5, 0.3, "hugger")
    holder(m, f, "tail_cowl")


def tail_loop(m, f):
    """A hoop of tube round the end of the seat, and as little else as the law allows."""
    y, z = f.pan(f.s1) - 0.5, f.s1
    path(m, [(-1.8, y, z - 1.6), (-1.8, y + 0.1, z), (-1.0, y + 0.4, z + 1.3), (1.0, y + 0.4, z + 1.3), (1.8, y + 0.1, z), (1.8, y, z - 1.6)], 0.36, M.steel, name="seat_loop")
    R = gap(f) - 0.4
    arc(m, "body", f, R, front_end(f, R), 34, f.rear.w / 2 + 0.2, thick=0.35)
    struts(m, f, R, 24, M.steel, f.rear.w / 2 + 0.1, 0.22)
    holder(m, f, "tail_loop")


def tail_motocross(m, f):
    """One long tongue of plastic, a good way over the wheel."""
    k = 0.75 if f.style == "mini" else 1.0
    y, z = f.pan(f.s1 - 1.0) - 0.7, f.s1 - 1.0
    L = 8.4 * k
    shell(m, "body", [(z, [(1.7 * k, y), (2.1 * k, y + 0.4), (1.7 * k, y + 0.7), (0, y + 0.9)]), (z + L * 0.5, [(1.8 * k, y + 0.7), (2.1 * k, y + 1.1), (1.7 * k, y + 1.4), (0, y + 1.6)]), (z + L, [(0.9 * k, y + 1.0), (1.1 * k, y + 1.3), (0.8 * k, y + 1.5), (0, y + 1.6)])], name="rear_fender")
    m.panel("trim", [(-1.8 * k, y, z), (1.8 * k, y, z), (1.8 * k, y + 0.7, z + L * 0.5), (-1.8 * k, y + 0.7, z + L * 0.5)], BLACK, out=(0, -1, 0), name="undertail")
    m.panel("trim", [(-1.8 * k, y + 0.7, z + L * 0.5), (1.8 * k, y + 0.7, z + L * 0.5), (0.9 * k, y + 1.0, z + L), (-0.9 * k, y + 1.0, z + L)], BLACK, out=(0, -1, 0), name="undertail")
    holder(m, f, "tail_motocross")


# ---------------------------------------------------------------- front fenders; in fork space, about the axle. Their arcs are measured from straight up.

def front_arc(m, f, R, a0, a1, half, mat=None, bone="body", side=0.0, thick=0.4, name="front_fender"):
    n = max(4, int((a1 - a0) / 15))
    a0, a1 = a0 - f.rake, a1 - f.rake
    m.ring(bone, (0, 0, 0), R, R + thick, half, n, mat or M.paint, 0, name, name, start=a0, arc=a1 - a0)
    if side:
        for s in (-1, 1):
            m.ring(bone, (s * half, 0, 0), R - side, R + 0.2, 0.14, n, mat or M.paint, 0, name + "_side", name + "side", start=a0, arc=a1 - a0)


def stays(m, f, R, degs, mat, x):
    for d in degs:
        t = math.radians(d - f.rake)
        for s in (-1, 1):
            m.rod("trim", (s * (x + 0.4), 0, 0), (s * x, R * math.cos(t), R * math.sin(t)), 0.18, mat, "fender_stay")


def mudguard_classic(m, f):
    R, w = f.rf + 0.7, f.front.w / 2 + 0.45
    front_arc(m, f, R, -62, 92, w, side=1.7)
    front_arc(m, f, R + 0.36, -54, 84, 0.2, M.chrome, "trim", thick=0.2, name="fender_rib")
    stays(m, f, R, (64,), M.chrome, w)


def mudguard_bobbed(m, f):
    R, w = f.rf + 0.6, f.front.w / 2 + 0.3
    front_arc(m, f, R, -4, 74, w, side=0.6)
    stays(m, f, R, (12, 62), M.chrome, w)


def mudguard_sport(m, f):
    """Close round the tire, and pointed at the front."""
    R, w = f.rf + 0.35, f.front.w / 2 + 0.35
    front_arc(m, f, R, -38, 70, w, side=1.0, thick=0.3)
    t0 = math.radians(-38 - f.rake)
    t1 = math.radians(-58 - f.rake)
    a, b = [(0, r * math.cos(t), r * math.sin(t)) for r, t in ((R + 0.25, t0), (R + 0.5, t1))]
    m.panel("body", [(-w, a[1], a[2]), (w, a[1], a[2]), (0.4, b[1], b[2]), (-0.4, b[1], b[2])], M.paint, out=(0, math.cos(t1), math.sin(t1)), name="front_fender", back=BLACK)
    for s in (-1, 1):
        m.box("trim", s * (w + 0.25) - 0.25, 1.2, -0.7, s * (w + 0.25) + 0.25, R * 0.82, 0.5, BLACK, name="fender_bracket")


def mudguard_blade(m, f):
    """A thin strip, chromed."""
    R, w = f.rf + 0.6, f.front.w / 2 + 0.1
    front_arc(m, f, R, -30, 88, w, M.chrome, "trim", thick=0.25)
    stays(m, f, R, (-20, 78), M.chrome, w)


def mudguard_motocross(m, f):
    """High up under the clamps, so mud doesn't jam it."""
    y = max(f.neck - 1.5, f.rf + 1.3)
    c, s = math.cos(math.radians(f.rake)), math.sin(math.radians(f.rake))
    # level, which in fork space slopes: a point `up` and `back` of where it bolts on
    q = lambda up, back: (y + up * c + back * s, -0.6 - up * s + back * c)
    k = 0.7 if f.style == "mini" else 1.0
    rows = ((4.4, -0.3, 1.0), (0.4, 0.25, 1.9), (-4.6, 0.0, 1.7), (-8.4, -0.9, 0.7))
    for (b0, u0, w0), (b1, u1, w1) in zip(rows, rows[1:]):
        p, r = q(u0 * k, b0 * k), q(u1 * k, b1 * k)
        m.panel("body", [(-w0 * k, *p), (w0 * k, *p), (w1 * k, *r), (-w1 * k, *r)], M.paint, out=(0, c, -s), name="front_fender", back=BLACK)
        for g in (-1, 1):
            e, h = q((u0 - 0.5) * k, b0 * k), q((u1 - 0.5) * k, b1 * k)
            m.panel("body", [(g * w0 * k, *p), (g * w1 * k, *r), (g * (w1 + 0.25) * k, *h), (g * (w0 + 0.25) * k, *e)], M.paint, out=(g, 0, 0), name="front_fender", back=BLACK)
    m.box("trim", -1.2, y - 0.2, -0.9, 1.2, f.neck - 0.2, 0.9, BLACK, name="fender_mount")


# ---------------------------------------------------------------- fairings that turn with the bars; zero is the headlight's back, between the clamps

def fairing_bikini(m):
    """A little cowl round the headlight, with a chin of screen."""
    rows = [(-3.4, 2.1, 2.0), (-2.4, 3.0, 2.9), (-0.6, 3.7, 3.6), (1.4, 4.0, 3.9)]
    ring = lambda w, h, z: [(w * 0.9, -h * 0.35, z), (w, h * 0.35, z), (w * 0.62, h * 0.95, z), (0, h * 1.1, z)]
    for (z0, w0, h0), (z1, w1, h1) in zip(rows, rows[1:]):
        p, q = ring(w0, h0, z0), ring(w1, h1, z1)
        for a, b, c, d in zip(p, p[1:], q[1:], q):
            for s in (-1, 1):
                k = np.array([a, b, c, d]) * [s, 1, 1]
                m.surface("body", k, M.paint, None, "fairing", 0.4, BLACK, k.mean(0) - [0, 0, z1 + 4])
    m.panel("trim", [(-1.9, 3.0, -1.6), (1.9, 3.0, -1.6), (1.3, 6.6, 1.6), (-1.3, 6.6, 1.6)], SMOKE, out=(0, 1, -1), name="windscreen")
    for s in (-1, 1):
        m.panel("trim", [(s * 1.9, 3.0, -1.6), (s * 3.3, 2.9, 1.2), (s * 1.3, 6.6, 1.6)], SMOKE, out=(s, 0.6, -0.6), name="windscreen")


def fairing_windshield(m):
    """A tall clear one on brackets."""
    c, sn = math.cos(math.radians(18)), math.sin(math.radians(18))
    q = lambda x, up, out=0.0: (x, 2.2 + up * c, -2.2 + up * sn + out)
    m.panel("trim", [q(-2.6, 0), q(2.6, 0), q(2.9, 6.6), q(2.0, 9.4), q(-2.0, 9.4), q(-2.9, 6.6)], CLEAR, out=(0, 0.3, -1), name="windscreen")
    for s in (-1, 1):
        m.panel("trim", [q(s * 2.6, 0), q(s * 5.4, 0.6, 1.9), q(s * 5.6, 6.0, 1.9), q(s * 2.9, 6.6)], CLEAR, out=(s, 0, -1), name="windscreen")
        m.panel("trim", [q(s * 2.9, 6.6), q(s * 5.6, 6.0, 1.9), q(s * 2.0, 9.4)], CLEAR, out=(s, 0, -1), name="windscreen")
        for up in (0.6, 3.4):
            m.rod("trim", q(s * 2.4, up), (s * D.LEGS, 1.0 + up * 0.2, 0.2), 0.24, M.chrome, "screen_bracket")
        m.rod("trim", q(0, 0.9, -0.1), q(s * 2.7, 0.9, -0.1), 0.2, M.chrome, "screen_strap")


def fairing_batwing(m):
    """Wide as a barn door, with a stereo in it."""
    top = [(0, 4.0, -1.5), (3.2, 3.8, -0.9), (6.4, 2.6, 1.0), (8.2, 0.6, 3.0)]
    low = [(0, 1.9, -2.8), (2.9, 0.9, -2.0), (5.6, -0.6, -0.2), (7.6, -0.9, 2.4)]
    for s in (-1, 1):
        flip = lambda p: (s * p[0], p[1], p[2])
        for i in range(3):
            m.surface("body", [flip(low[i]), flip(low[i + 1]), flip(top[i + 1]), flip(top[i])], M.paint, None, "fairing", 0.4, BLACK, (s * 0.2 * i, 0.3, -1))
        m.panel("body", [flip(low[1]), flip(low[2]), (s * 4.2, -2.4, -0.2), (s * 2.6, -2.0, -1.4)], M.paint, out=(s * 0.4, -0.2, -1), name="fairing", back=BLACK)
        # the inside: a dash and its speakers
        m.panel("trim", [(0, 3.6, -0.9), (s * 5.8, 2.3, 1.2), (s * 5.2, 0.2, 1.0), (0, 1.2, -0.6)], BLACK, out=(0, 0.3, 1), name="fairing_dash")
        P.roundel(m, "trim", (s * 4.0, 1.6, 0.95), 2, 1, 1.0, M.mesh((22, 23, 26), (92, 95, 101), 0.5), "speaker")
        m.panel("trim", [flip((0, 3.9, -1.5)), flip((3.2, 3.7, -0.9)), flip((2.6, 7.4, 1.6)), flip((0, 7.8, 1.2))], CLEAR, out=(s * 0.2, 0.4, -1), name="windscreen")
        m.panel("trim", [flip((3.2, 3.7, -0.9)), flip((6.0, 2.7, 0.9)), flip((2.6, 7.4, 1.6))], CLEAR, out=(s * 0.5, 0.4, -1), name="windscreen")


def fairing_number(m):
    """A race plate, and that's all."""
    white = M.coat((238, 239, 242))
    m.panel("body", [(-2.2, 2.3, -2.6), (2.2, 2.3, -2.6), (2.9, 5.2, -1.6), (1.8, 7.2, -0.9), (-1.8, 7.2, -0.9), (-2.9, 5.2, -1.6)], M.paint, out=(0, 0.3, -1), name="number_plate", back=BLACK)
    m.panel("trim", [(-1.8, 2.7, -2.56), (1.8, 2.7, -2.56), (2.4, 5.1, -1.74), (1.5, 6.7, -1.17), (-1.5, 6.7, -1.17), (-2.4, 5.1, -1.74)], M.on(white, M.label("7", (26, 26, 30), None, size=0.45, bold=True)), out=(0, 0.3, -1), name="number_plate")
    for s in (-1, 1):
        m.rod("trim", (s * 1.8, 3.2, -2.1), (s * D.LEGS, 1.4, 0.2), 0.2, BLACK, "plate_bracket")


# ---------------------------------------------------------------- and those bolted to the frame

def prow(f, fairing):
    """The headlight's place in one of these: y, z."""
    y, z = f.on_fork(f.neck + D.CLAMP * 0.4)
    k = 0.72 if f.style == "mini" else 1.0
    return {"fairing_race": (y + 0.4 * k, z - 6.6 * k), "fairing_half": (y + 0.8 * k, z - 5.4 * k), "fairing_beak": (y + 1.8 * k, z - 4.0 * k)}[fairing]


def upper(m, f, y, z, k, sharp):
    """The nose, from the lamp back past the clamps, and its screen."""
    secs = [(z + 0.3, [(1.7 * k, y - 1.5 * k), (2.2 * k, y - 0.6 * k), (2.2 * k, y + 0.8 * k), (1.4 * k, y + 1.6 * k), (0, y + 1.8 * k)]),
            (z + 2.6 * k, [(2.9 * k, y - 2.4 * k), (3.7 * k, y - 0.8 * k), (3.7 * k, y + 1.4 * k), (2.6 * k, y + 2.9 * k), (0, y + 3.3 * k)]),
            (z + 6.4 * k, [(3.8 * k, y - 3.0 * k), (4.7 * k, y - 1.0 * k), (4.8 * k, y + 1.4 * k), (3.9 * k, y + 3.0 * k), (2.6 * k, y + 3.7 * k)]),
            (z + 8.8 * k, [(4.1 * k, y - 3.2 * k), (4.8 * k, y - 1.4 * k), (4.8 * k, y + 0.4 * k), (4.4 * k, y + 1.8 * k), (4.2 * k, y + 2.0 * k)])]
    shell(m, "body", secs, caps=(False, False), name="fairing", back=BLACK, tol=0.5)
    m.panel("body", [(-1.7 * k, y - 1.5 * k, z + 0.3), (1.7 * k, y - 1.5 * k, z + 0.3), (2.9 * k, y - 2.4 * k, z + 2.6 * k), (-2.9 * k, y - 2.4 * k, z + 2.6 * k)], M.paint, out=(0, -1, -0.4), name="fairing", back=BLACK)
    if sharp:
        m.panel("body", [(-2.2 * k, y + 0.8 * k, z + 0.35), (2.2 * k, y + 0.8 * k, z + 0.35), (0.5, y + 1.6 * k, z - 0.9), (-0.5, y + 1.6 * k, z - 0.9)], M.paint, out=(0, 1, -1), name="fairing", back=BLACK)
    a, b = (y + 3.0 * k, z + 2.6 * k), (y + 7.4 * k, z + 6.8 * k)
    m.panel("trim", [(-1.7 * k, *a), (1.7 * k, *a), (1.4 * k, *b), (-1.4 * k, *b)], SMOKE, out=(0, 1, -1), name="windscreen")
    for s in (-1, 1):
        m.panel("trim", [(s * 1.7 * k, *a), (s * 3.6 * k, y + 3.0 * k, z + 6.4 * k), (s * 2.8 * k, y + 6.4 * k, z + 7.8 * k), (s * 1.4 * k, *b)], SMOKE, out=(s, 0.6, -0.6), name="windscreen")
    return secs


def fairing_race(m, f):
    """Nose, sides and belly: all of it out of the wind."""
    k = 0.72 if f.style == "mini" else 1.0
    y, z = prow(f, "fairing_race")
    upper(m, f, y, z, k, True)
    gy, gz = f.gear
    z0, z1 = z + 6.4 * k, z + 8.8 * k
    front, end = min(f.down - 1.6, z1 + 1.0), gz + 2.2
    belly = gy - 0.9
    for s in (-1, 1):
        p = lambda x, yy, zz: (s * x, yy, zz)
        m.surface("body", [p(3.8 * k, y - 3.0 * k, z0), p(5.1, gy + 6.6, front + 0.4), p(5.6, gy + 8.0, end), p(4.8 * k, y - 1.4 * k, z1)], M.paint, None, "fairing", 0.5, BLACK, (s, 0, 0))
        m.surface("body", [p(5.1, gy + 6.6, front + 0.4), p(4.0, gy + 1.4, front + 0.6), p(4.4, gy + 1.2, end), p(5.6, gy + 8.0, end)], M.on(M.paint, vents(gy, front)), None, "fairing", 0.5, BLACK, (s, 0, 0))
        m.surface("body", [p(4.0, gy + 1.4, front + 0.6), p(2.0, belly, front + 1.6), p(2.0, belly, end + 0.6), p(4.4, gy + 1.2, end)], M.paint, None, "belly_pan", 0.5, BLACK, (s, -1, 0))
    m.panel("body", [(-2.0, belly, front + 1.6), (2.0, belly, front + 1.6), (2.0, belly, end + 0.6), (-2.0, belly, end + 0.6)], M.paint, out=(0, -1, 0), name="belly_pan", back=BLACK)
    m.panel("body", [(-4.0, gy + 1.4, front + 0.6), (4.0, gy + 1.4, front + 0.6), (2.0, belly, front + 1.6), (-2.0, belly, front + 1.6)], M.paint, out=(0, -0.4, -1), name="belly_pan", back=BLACK)


def vents(gy, z0):
    """Two slots, for the radiator's air to get out of."""
    def f(F, rgba):
        for i in range(2):
            c = z0 + 3.0 + i * 1.9
            on = (np.abs(F.z - c - (F.y - gy - 4.4) * 0.3) < 0.5) & (np.abs(F.y - gy - 4.4) < 1.6)
            rgba[on, :3] = (12, 12, 14)
        return rgba
    return f


def fairing_half(m, f):
    """The top half of one, with the engine left showing."""
    k = 0.72 if f.style == "mini" else 1.0
    y, z = prow(f, "fairing_half")
    upper(m, f, y, z, k, False)
    for s in (-1, 1):
        m.surface("body", [(s * 3.8 * k, y - 3.0 * k, z + 6.4 * k), (s * 4.1 * k, y - 3.2 * k, z + 8.8 * k), (s * 3.4 * k, y - 6.2 * k, z + 8.0 * k), (s * 3.2 * k, y - 5.4 * k, z + 6.6 * k)], M.paint, None, "fairing", 0.5, BLACK, (s, 0, 0))
        m.rod("trim", (s * 3.4 * k, y - 3.4 * k, z + 7.6 * k), (s * 1.6, f.back[0] - 2.4, f.back[1] + 0.8), 0.24, BLACK, "fairing_stay")


def fairing_beak(m, f):
    """A tall screen, a beak, and guards for your hands."""
    k = 0.72 if f.style == "mini" else 1.0
    y, z = prow(f, "fairing_beak")
    shell(m, "body", [(z + 0.4, [(2.2 * k, y - 1.7 * k), (2.6 * k, y), (2.1 * k, y + 1.7 * k), (0, y + 2.0 * k)]), (z + 3.0 * k, [(3.6 * k, y - 2.2 * k), (4.2 * k, y), (3.4 * k, y + 2.0 * k), (0, y + 2.4 * k)]),
                      (z + 6.4 * k, [(4.0 * k, y - 3.6 * k), (4.7 * k, y - 1.2 * k), (4.2 * k, y + 0.8 * k), (3.8 * k, y + 1.2 * k)])], caps=(False, False), name="fairing", back=BLACK, tol=0.5)
    by, bz = f.on_fork(f.neck - 0.6)
    lo = max(by - 0.6, f.rf * 2 + 1.0)
    for a, b in (((y - 1.9 * k, z + 1.0, 2.4), (lo + 0.4, z - 1.4 * k, 1.9)), ((lo + 0.4, z - 1.4 * k, 1.9), (lo - 0.5, z - 5.2 * k, 0.7))):
        m.panel("body", [(-a[2] * k, a[0], a[1]), (a[2] * k, a[0], a[1]), (b[2] * k, b[0], b[1]), (-b[2] * k, b[0], b[1])], M.paint, out=(0, 1, -0.6), name="beak", back=BLACK)
    for s in (-1, 1):
        m.panel("body", [(s * 2.4 * k, y - 1.9 * k, z + 1.0), (s * 1.9 * k, lo + 0.4, z - 1.4 * k), (s * 0.7 * k, lo - 0.5, z - 5.2 * k), (s * 2.2 * k, lo - 0.4, z + 0.4)], M.paint, out=(s, -0.3, 0), name="beak", back=BLACK)
    a, b = (y + 2.0 * k, z + 1.2 * k), (y + 8.8 * k, z + 5.4 * k)
    m.panel("trim", [(-2.2 * k, *a), (2.2 * k, *a), (2.6 * k, (a[0] + b[0]) / 2 + 1, (a[1] + b[1]) / 2 + 0.6), (1.7 * k, *b), (-1.7 * k, *b), (-2.6 * k, (a[0] + b[0]) / 2 + 1, (a[1] + b[1]) / 2 + 0.6)], CLEAR, out=(0, 1, -1), name="windscreen")
    for s in (-1, 1):
        m.rod("trim", (s * 2.6 * k, y + 1.0, z + 4.4 * k), (s * 1.0, f.back[0], f.back[1]), 0.3, BLACK, "fairing_stay")


# ---------------------------------------------------------------- side covers, below the seat

def flank(f):
    """The middle of the space behind the engine and under the seat: y, z, and half its height."""
    z = f.pivot[1] + (0.4 if f.style != "mini" else -0.4)
    y0, y1 = f.pivot[0] + 0.6, f.pan(z) - 0.5
    return (y0 + y1) / 2, z, max(1.1, (y1 - y0) / 2)


def reach(f):
    """How far out they are: past whatever's on that frame."""
    return {"sport": 3.95, "mini": 2.6}.get(f.style, 3.0)


def panel_oval(m, f):
    y, z, h = flank(f)
    x = reach(f)
    for s in (-1, 1):
        t = [(s * x, y + h * math.sin(a), z + 2.3 * math.cos(a)) for a in np.linspace(0, 2 * math.pi, 9)[:-1]]
        m.panel("body", t, M.paint, out=(s, 0, 0), name="side_cover", back=BLACK)
        m.box("trim", s * (x + 0.08) - 0.08, y - 0.3, z - 1.2, s * (x + 0.08) + 0.08, y + 0.3, z + 1.2, M.chrome, name="side_badge")
        m.rod("trim", (s * (x - 0.1), y, z), (s * (x - 1.2), y, z), 0.5, BLACK, "cover_mount")


def panel_number(m, f):
    """Ovals with a race number on them."""
    y, z, h = flank(f)
    x, h = reach(f), h * 1.15
    white = M.on(M.coat((238, 239, 242)), M.label("7", (26, 26, 30), None, size=0.34, bold=True))
    for s in (-1, 1):
        ring = lambda k, dx: [(s * (x + dx), y + h * k * math.sin(a), z + 2.7 * k * math.cos(a)) for a in np.linspace(0, 2 * math.pi, 13)[:-1]]
        m.panel("body", ring(1.0, 0.0), M.paint, out=(s, 0, 0), name="side_cover", back=BLACK)
        m.panel("trim", ring(0.82, 0.1), white, out=(s, 0, 0), name="side_number")
        m.rod("trim", (s * (x - 0.1), y, z), (s * (x - 1.2), y, z), 0.5, BLACK, "cover_mount")


def panel_oil_tank(m, f):
    """A round tank for the oil on the right, and one to match on the left for the wiring."""
    y, z, h = flank(f)
    r = min(1.9, h + 0.3)
    x = reach(f) - 1.4
    for s in (-1, 1):
        P.tube(m, "body", (s * x, y, z), (s * (x + 1.6), y, z), r, M.paint_edged, 12, "oil_tank", "oiltank")
        for dx in (0.1, 1.45):
            P.tube(m, "trim", (s * (x + dx - 0.1), y, z), (s * (x + dx + 0.1), y, z), r + 0.12, M.chrome, 12, "oil_tank_band", "oilband")
    P.tube(m, "trim", (x + 0.8, y + r - 0.2, z), (x + 0.8, y + r + 0.5, z), 0.45, M.chrome, 8, "oil_cap")
    m.rod("trim", (x + 0.6, y - r, z), (1.6, f.gear[0] + 1.6, f.gear[1] - 0.6), 0.2, BLACK, "oil_line")


def panel_leather(m, f):
    """A tool roll strapped on each side."""
    y, z, h = flank(f)
    x, h = reach(f), min(h, 1.8)
    for s in (-1, 1):
        a, b = sorted((s * (x - 0.6), s * (x + 0.9)))
        m.box("trim", a, y - h, z - 2.2, b, y + h, z + 2.0, TAN, name="tool_bag")
        a, b = sorted((s * (x - 0.5), s * (x + 1.1)))
        m.box("trim", a, y + h * 0.1, z - 2.3, b, y + h + 0.25, z + 2.1, M.leather((104, 62, 32)), name="tool_bag_flap")
        for dz in (-1.1, 0.9):
            m.box("trim", s * (x + 1.15) - 0.12, y - h * 0.7, z + dz - 0.3, s * (x + 1.15) + 0.12, y + h * 0.6, z + dz + 0.3, M.leather((70, 40, 22)), name="strap")
            m.box("trim", s * (x + 1.25) - 0.1, y - h * 0.3, z + dz - 0.42, s * (x + 1.25) + 0.12, y + 0.1, z + dz + 0.42, M.chrome, name="buckle")


def panel_mesh(m, f):
    y, z, h = flank(f)
    x = reach(f)
    for s in (-1, 1):
        pts = [(s * x, y - h, z - 1.4), (s * x, y + h * 0.9, z - 2.2), (s * x, y + h, z + 1.8), (s * x, y - h * 0.4, z + 2.2)]
        m.panel("trim", pts, M.mesh((22, 23, 26), (116, 119, 126), 0.75), out=(s, 0, 0), name="side_mesh")
        for a, b in zip(pts, pts[1:] + pts[:1]):
            m.rod("body", a, b, 0.24, M.paint_edged, "side_cover")


def panel_shrouds(m, f):
    """Plastic wings from the tank down past the radiator, and a plate behind."""
    y, z, h = flank(f)
    x = reach(f)
    t0, t1 = f.back[1] + 0.8, f.spine[1] - 0.6
    ty = lambda q: f.spine_at(q)
    k = 0.65 if f.style == "mini" else 1.0
    stripe = M.coat((240, 240, 244))
    for s in (-1, 1):
        w = [(s * 4.2 * k, ty(t0) + 1.6 * k, t0 - 1.6 * k), (s * 4.7 * k, ty(t0) - 4.0 * k, t0 - 0.4), (s * 4.2 * k, ty(t0) - 5.0 * k, t0 + 1.6 * k), (s * 2.7 * k, ty(t1) + 0.2, t1), (s * 2.6 * k, ty(t0) + 2.2 * k, t0 + 5.0 * k)]
        m.panel("body", w[:4], M.paint, out=(s, 0.1, 0), back=BLACK, name="shroud")
        m.panel("body", [w[0], w[3], w[4]], M.paint, out=(s, 0.4, 0), back=BLACK, name="shroud")
        g = lambda i, j, t: np.array(w[i]) * (1 - t) + np.array(w[j]) * t + (s * 0.1, 0, 0)
        m.panel("trim", [g(0, 1, 0.35), g(0, 1, 0.55), g(3, 2, 0.32), g(3, 2, 0.12)], stripe, out=(s, 0.1, 0), name="shroud_stripe")
        m.panel("body", [(s * (x - 0.3), y + h, z - 2.4), (s * x, y - h * 0.9, z - 1.2), (s * x, y - h * 0.7, z + 2.2), (s * (x - 0.6), f.pan(f.s1 - 1.5) - 0.2, f.s1 - 1.5)], M.paint, out=(s, 0, 0), back=BLACK, name="side_cover")


# ---------------------------------------------------------------- luggage

def beside(f):
    """Where a bag hangs: how far out its inside is, its middle's y and z."""
    k = 0.7 if f.style == "mini" else 1.0
    return f.rear.w / 2 + 1.5, max(f.rr + 3.9 * k, f.pan(f.s1) - 3.4 * k), f.b + 0.6, k


def bags_leather(m, f):
    x, y, z, k = beside(f)
    for s in (-1, 1):
        a, b = sorted((s * x, s * (x + 3.2 * k)))
        m.box("trim", a, y - 2.7 * k, z - 3.6 * k, b, y + 2.5 * k, z + 3.6 * k, TAN, name="saddlebag")
        a, b = sorted((s * (x - 0.1), s * (x + 3.5 * k)))
        m.box("trim", a, y + 1.2 * k, z - 3.9 * k, b, y + 3.0 * k, z + 3.9 * k, TAN, name="saddlebag_lid")
        for dz in (-1.9 * k, 1.7 * k):
            m.box("trim", s * (x + 3.4 * k) - 0.15, y - 1.6 * k, z + dz - 0.45, s * (x + 3.4 * k) + 0.2, y + 2.0 * k, z + dz + 0.45, M.leather((78, 46, 24)), name="strap")
            m.box("trim", s * (x + 3.5 * k) - 0.1, y - 0.8 * k, z + dz - 0.65, s * (x + 3.5 * k) + 0.25, y + 0.2 * k, z + dz + 0.65, M.chrome, name="buckle")
        for i in range(5):
            m.box("trim", s * (x + 3.5 * k) - 0.05, y + 2.3 * k, z + (-3.2 + i * 1.6) * k - 0.2, s * (x + 3.5 * k) + 0.14, y + 2.7 * k, z + (-3.2 + i * 1.6) * k + 0.2, M.chrome, name="stud", share="bagstud")
    m.box("trim", -x - 0.2, y + 2.4 * k, z - 1.0 * k, x + 0.2, y + 2.8 * k, z + 1.0 * k, TAN, name="saddlebag_yoke")


def bags_hard(m, f):
    """Painted to match, with a lid that latches."""
    x, y, z, k = beside(f)
    y -= 0.6 * k
    for s in (-1, 1):
        o = lambda dx: s * (x + dx * k)
        secs = [(z - 4.6 * k, [(1.8, -1.2), (2.6, 0.4), (2.2, 2.2), (0.2, 2.6)]), (z - 2.4 * k, [(2.4, -2.8), (3.5, -0.6), (3.2, 2.4), (0.2, 3.0)]), (z + 3.2 * k, [(2.4, -3.0), (3.5, -0.8), (3.2, 2.0), (0.2, 2.6)]), (z + 5.2 * k, [(1.8, -2.4), (2.6, -0.8), (2.2, 0.8), (0.2, 1.4)])]
        for (z0, p), (z1, q) in zip(secs, secs[1:]):
            for a, b, c, d in zip(p, p[1:], q[1:], q):
                m.surface("body", [(o(a[0]), y + a[1] * k, z0), (o(b[0]), y + b[1] * k, z0), (o(c[0]), y + c[1] * k, z1), (o(d[0]), y + d[1] * k, z1)], M.paint, None, "hard_bag", 0.5, None, (s, (a[1] + b[1]) * 0.4, 0))
        for zz, p, o2 in ((secs[0][0], secs[0][1], -1), (secs[-1][0], secs[-1][1], 1)):
            m.panel("body", [(o(q[0]), y + q[1] * k, zz) for q in p] + [(o(0.2), y + p[0][1] * k, zz)], M.paint, out=(0, 0, o2), name="hard_bag")
        m.panel("body", [(o(0.2), y - 3.0 * k, z - 2.4 * k), (o(2.4), y - 2.9 * k, z - 2.4 * k), (o(2.4), y - 3.0 * k, z + 3.2 * k), (o(0.2), y - 3.0 * k, z + 3.2 * k)], M.paint, out=(0, -1, 0), name="hard_bag")
        m.panel("trim", [(o(0.1), y - 3.0 * k, z - 4.4 * k), (o(0.1), y + 2.8 * k, z - 4.4 * k), (o(0.1), y + 2.0 * k, z + 5.0 * k), (o(0.1), y - 2.8 * k, z + 5.0 * k)], BLACK, out=(-s, 0, 0), name="hard_bag")
        m.rod("trim", (o(3.36), y + 1.0 * k, z - 2.4 * k), (o(3.36), y + 0.7 * k, z + 3.2 * k), 0.14, M.chrome, "bag_trim")
        m.box("trim", o(3.5) - 0.2, y + 0.1 * k, z - 0.2, o(3.5) + 0.2, y + 1.3 * k, z + 0.8 * k, M.chrome, name="bag_latch")


def bags_panniers(m, f):
    """Aluminum boxes, dented on a different continent."""
    x, y, z, k = beside(f)
    metal = M.on(M.brushed((178, 181, 188), 0.08), M.dots((96, 98, 104), [(0.08, 0.1), (0.92, 0.1), (0.08, 0.9), (0.92, 0.9)], 0.22))
    for s in (-1, 1):
        a, b = sorted((s * (x + 0.2), s * (x + 3.8 * k)))
        m.box("trim", a, y - 2.9 * k, z - 3.8 * k, b, y + 2.4 * k, z + 3.8 * k, metal, name="pannier")
        a, b = sorted((s * (x + 0.1), s * (x + 3.95 * k)))
        m.box("trim", a, y + 2.3 * k, z - 3.95 * k, b, y + 3.0 * k, z + 3.95 * k, metal, name="pannier_lid")
        for dy, dz in ((-2.6, -3.5), (-2.6, 3.5), (2.0, -3.5), (2.0, 3.5)):
            m.box("trim", s * (x + 3.8 * k) - 0.2, y + dy * k - 0.4, z + dz * k - 0.4, s * (x + 3.8 * k) + 0.18, y + dy * k + 0.4, z + dz * k + 0.4, BLACK, name="pannier_corner", share="pancorner")
        for dz in (-1.8, 1.8):
            m.box("trim", s * (x + 3.95 * k) - 0.15, y + 1.5 * k, z + dz * k - 0.4, s * (x + 3.95 * k) + 0.2, y + 2.7 * k, z + dz * k + 0.4, M.steel, name="pannier_latch", share="panlatch")
        path(m, [(s * 1.9, f.pan(f.s1 - 1.0) - 0.7, f.s1 - 1.0), (s * (x + 0.1), y + 1.4 * k, z + 1.0), (s * (x + 0.1), y - 1.8 * k, z - 2.4 * k), (s * 2.6, f.pivot[0] + 1.6, f.pivot[1] + 0.6)], 0.26, IRON, name="pannier_rack")


def rack(m, f, mat):
    """A flat rack behind the seat: how high it is, and its ends."""
    k = 0.7 if f.style == "mini" else 1.0
    y = f.pan(f.s1) + 1.6
    z0, z1 = f.s1 + 0.6, f.s1 + 0.6 + 6.2 * k
    for s in (-1, 1):
        path(m, [(s * 1.8, f.pan(f.s1 - 1.0) - 0.4, f.s1 - 1.0), (s * 2.2 * k, y, z0), (s * 2.2 * k, y, z1)], 0.26, mat, name="rack")
        m.rod("trim", (s * 1.7, f.pan(f.s1 - 1.0) - 0.4, f.s1 - 0.8), (s * 2.0 * k, y, z0 + (z1 - z0) * 0.6), 0.2, mat, "rack")
    for i in range(4):
        z = z0 + (z1 - z0) * i / 3
        m.rod("trim", (-2.2 * k, y, z), (2.2 * k, y, z), 0.2, mat, "rack")
    return y + 0.25, z0, z1, k


def bags_top_box(m, f):
    y, z0, z1, k = rack(m, f, IRON)
    z0 += 0.2
    m.box("body", -3.6 * k, y, z0, 3.6 * k, y + 3.0 * k, z1 + 1.0, M.paint_edged, name="top_box")
    m.box("body", -3.3 * k, y + 3.0 * k, z0 + 0.3, 3.3 * k, y + 4.6 * k, z1 + 0.7, M.paint_edged, name="top_box_lid")
    m.box("trim", -3.7 * k, y + 2.8 * k, z0 - 0.1, 3.7 * k, y + 3.1 * k, z1 + 1.1, BLACK, name="top_box_seal")
    m.box("trim", -0.7, y + 2.2 * k, z1 + 0.9, 0.7, y + 3.6 * k, z1 + 1.3, M.chrome, name="top_box_latch")
    for s in (-1, 1):
        m.box("lights", s * 2.4 * k - 0.9 * k, y + 1.6 * k, z1 + 0.95, s * 2.4 * k + 0.9 * k, y + 2.2 * k, z1 + 1.12, M.red, name="reflector")
    m.box("trim", -2.2 * k, y + 3.4 * k, z0 - 0.6, 2.2 * k, y + 4.8 * k, z0 + 0.3, HIDE, name="top_box_pad")


def bags_bedroll(m, f):
    """A blanket roll and a duffel, under two straps."""
    y, z0, z1, k = rack(m, f, M.chrome)
    plaid = M.cloth((126, 44, 38), (44, 60, 46), 1.0)
    P.tube(m, "trim", (-4.6 * k, y + 1.5 * k, z0 + 1.4 * k), (4.6 * k, y + 1.5 * k, z0 + 1.4 * k), 1.5 * k, plaid, 12, "bedroll")
    m.box("trim", -3.2 * k, y, z0 + 3.0 * k, 3.2 * k, y + 2.6 * k, z1 + 0.6, M.flat((92, 98, 68), 0.10), name="duffel")
    for s in (-1, 1):
        P.tube(m, "trim", (s * 2.2 * k - 0.3, y + 1.5 * k, z0 + 1.4 * k), (s * 2.2 * k + 0.3, y + 1.5 * k, z0 + 1.4 * k), 1.62 * k, HIDE, 12, "strap", "rollstrap")
        m.box("trim", s * 1.6 * k - 0.3, y - 0.1, z0 + 2.9 * k, s * 1.6 * k + 0.3, y + 2.75 * k, z1 + 0.75, HIDE, name="strap")
        m.box("trim", s * 1.6 * k - 0.45, y + 1.0 * k, z1 + 0.7, s * 1.6 * k + 0.45, y + 1.8 * k, z1 + 0.95, M.chrome, name="buckle")


# ---------------------------------------------------------------- behind the passenger

def posts(f):
    """Where a sissy bar bolts on: how far out, y, z at the bottom, and z at the seat."""
    return f.rear.w / 2 + 1.0, (f.rr + 0.6 if f.hard else f.pan(f.s1 - 1.0) - 1.2), (f.b if f.hard else f.s1 - 1.0), f.s1 + 0.7


def sissy_short(m, f):
    """With a pad to lean on."""
    x, y, z, zs = posts(f)
    top = f.pan(f.s1) + 6.4
    path(m, [(-x, y, z), (-x * 0.9, f.pan(f.s1) + 1.0, zs), (-1.6, top, zs + 1.0), (1.6, top, zs + 1.0), (x * 0.9, f.pan(f.s1) + 1.0, zs), (x, y, z)], 0.32, M.chrome, name="sissy_bar")
    m.box("trim", -1.7, top - 4.0, zs - 0.6, 1.7, top - 0.6, zs + 0.5, hide(INSERT, puff=0.08), rot=(8, 0, 0), name="sissy_pad")


def sissy_tall(m, f):
    """As high as your head, and it does nothing at all."""
    x, y, z, zs = posts(f)
    top = f.pan(f.s1) + 15.0
    for s in (-1, 1):
        path(m, [(s * x, y, z), (s * x * 0.9, f.pan(f.s1) + 1.0, zs), (s * 1.9, top - 3.0, zs + 3.0), (0, top, zs + 3.6)], 0.34, M.chrome, name="sissy_bar")
        # twisted square bar inside it
        m.rod("trim", (s * 0.9, f.pan(f.s1) + 2.0, zs + 0.3), (s * 0.9, top - 3.4, zs + 2.8), 0.26, M.on(M.chrome, M.slats((226, 228, 233), (120, 122, 130), 0.5, 0.3, vertical=True)), "sissy_twist")
    for h in (2.0, 6.0, 10.0):
        m.rod("trim", (-1.9, f.pan(f.s1) + h, zs + h * 0.21), (1.9, f.pan(f.s1) + h, zs + h * 0.21), 0.24, M.chrome, "sissy_cross")
    m.box("trim", -1.6, f.pan(f.s1) + 2.4, zs - 0.6, 1.6, f.pan(f.s1) + 6.4, zs + 0.5, hide(INSERT, puff=0.08), rot=(11, 0, 0), name="sissy_pad")


def sissy_sword(m, f):
    """Two blades and a cross."""
    x, y, z, zs = posts(f)
    top = f.pan(f.s1) + 11.5
    blade = M.brushed((206, 209, 215), 0.05)
    for s in (-1, 1):
        m.rod("trim", (s * x, y, z), (s * x * 0.8, f.pan(f.s1) + 1.0, zs), 0.32, M.chrome, "sissy_bar", square=False)
        m.rod("trim", (s * x * 0.8, f.pan(f.s1) + 0.8, zs), (s * 1.3, top - 1.6, zs + 2.2), (0.22, 0.55), blade, "sissy_blade")
        m.rod("trim", (s * 1.3, top - 1.7, zs + 2.2), (s * 0.7, top, zs + 2.5), (0.2, 0.36), blade, "sissy_blade")
    yy = f.pan(f.s1) + 6.8
    zz = zs + 1.4
    m.box("trim", -0.45, yy - 2.0, zz - 0.25, 0.45, yy + 2.0, zz + 0.25, GOLD, rot=(11, 0, 0), name="sissy_cross")
    m.box("trim", -1.9, yy - 0.4, zz - 0.22, 1.9, yy + 0.5, zz + 0.28, GOLD, rot=(11, 0, 0), name="sissy_cross")


def sissy_grab_rail(m, f):
    """For the passenger to hold on to."""
    y, z = f.pan(f.s1) + 0.8, f.s1
    path(m, [(-1.9, y - 1.6, z - 2.6), (-3.0, y + 0.2, z - 1.6), (-2.7, y + 0.7, z + 1.4), (-1.2, y + 0.9, z + 2.4), (1.2, y + 0.9, z + 2.4), (2.7, y + 0.7, z + 1.4), (3.0, y + 0.2, z - 1.6), (1.9, y - 1.6, z - 2.6)], 0.36, BLACK, name="grab_rail")


PARTS = {"tank_teardrop": tank(TEARDROP, extra=drop), "tank_peanut": tank(PEANUT, extra=lambda m, L, k: (cap(m, 4.5 * k, L * 0.4, r=0.65), badge(m, 2.12 * k, 2.2 * k, L * 0.45, 1.8, 0.6)), fill=0.82, up=0.2),
         "tank_fat": tank(FAT, extra=fat), "tank_coffin": tank(COFFIN, extra=coffin), "tank_cafe": tank(CAFE, extra=cafe), "tank_sport": tank(SPORT, extra=sport), "tank_motocross": tank(SLIM, extra=slim),
         "tank_jerry": ("bike", tank_jerry), "pack_bike": pack(False), "pack_bike_large": pack(True)}
for _fn in (saddle_spring, saddle_solo, saddle_king_queen, saddle_banana, saddle_cafe, saddle_sport, saddle_motocross, saddle_touring, tail_bobbed, tail_classic, tail_ducktail, tail_stretched, tail_cowl,
            tail_loop, tail_motocross, mudguard_classic, mudguard_bobbed, mudguard_sport, mudguard_blade, mudguard_motocross, fairing_race,
            fairing_half, fairing_beak, panel_oval, panel_number, panel_oil_tank, panel_leather, panel_mesh, panel_shrouds, bags_leather, bags_hard, bags_panniers, bags_top_box, bags_bedroll, sissy_short,
            sissy_tall, sissy_sword, sissy_grab_rail):
    PARTS[_fn.__name__] = ("bike", _fn)
for _fn in (fairing_bikini, fairing_windshield, fairing_batwing, fairing_number):
    PARTS[_fn.__name__] = ("one", _fn)
TAILS = ("tail_bobbed", "tail_classic", "tail_ducktail", "tail_stretched", "tail_cowl", "tail_loop", "tail_motocross")
FIXED = ("fairing_race", "fairing_half", "fairing_beak")
