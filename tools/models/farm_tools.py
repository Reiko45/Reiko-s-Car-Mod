"""What tractors pull and carry, built from parts as custom trailers are: a bar or a chassis, what hitches it, what works the ground (or the
hay), and what's bolted on besides. Made for each frame of farm_dims.py's IMPLEMENTS, where they go, down and working: zero is the
middle of it, on the ground. Tools for bars are made for the "wing" of a drawn one as well: the right one, that's turned over for the left."""
import math

import numpy as np

import farm_dims as D
import mats as M
import parts as P
from farm_bodies import BLACK, CAST, EDGED, IRON, PAINT, RED, RUST, SATIN, YELLOW, pipe, rails, round_box
from farm_front import STEEL, WORN

BAR = D.BAR
HAY = M.flat((206, 178, 84), 0.24, edged=False)


class Wing:
    """The outer part of a drawn bar, on the right: where a tool's units go on it."""
    id, kind, W = "wing", "wing", 0.0
    x0, x1 = 40.4, 71.6


def span(t):
    """From where to where a tool's on a bar."""
    return (t.x0, t.x1) if t.kind == "wing" else (-t.W + 0.5, t.W - 0.5)


def along(t, pitch):
    """The middles of units about `pitch` apart, from end to end."""
    a, b = span(t)
    n = max(1, round((b - a) / pitch))
    return [a + (b - a) * (i + 0.5) / n for i in range(n)], (b - a) / n


# ---------------------------------------------------------------- frames, and what hitches them

def tube_along(m, a, b, y, z, r=1.5, bone="body", mat=EDGED, name="toolbar"):
    m.box(bone, a, y - r, z - r, b, y + r, z + r, mat, name=name, split=16)


def imp_frame(m, t):
    if t.kind == "carried":
        tube_along(m, -t.W, t.W, BAR, 0)
        tube_along(m, -t.W * 0.8, t.W * 0.8, BAR, -6.4, 1.2)
        for x in (-t.W * 0.72, -5.6, 5.6, t.W * 0.72):
            m.box("body", x - 0.9, BAR - 1.0, -6.4, x + 0.9, BAR + 1.0, 0, EDGED, name="bar_link")
        for q in (-1, 1):  # the mast the three points pin to
            m.box("body", q * 6.6 - 0.9, BAR - 3.6, -10.6, q * 6.6 + 0.9, BAR + 1.4, -5.6, EDGED, name="hitch_plate")
            m.rod("body", (q * 5.8, BAR + 1.0, -6.4), (q * 1.4, BAR + 11.0, -9.0), (0.8, 0.8), EDGED, "mast")
            m.rod("body", (q * 1.2, BAR + 10.6, -9.0), (q * 3.8, BAR + 1.2, 0.4), (0.6, 0.6), EDGED, "mast_brace")
            m.box("trim", q * (t.W - 0.2) - 0.1, BAR - 1.2, -1.2, q * (t.W - 0.2) + 0.3, BAR + 1.2, 1.2, M.reflector((214, 60, 30), (240, 200, 60), 2.0), name="bar_end")
        m.box("body", -1.8, BAR + 9.8, -10.0, 1.8, BAR + 11.8, -7.6, EDGED, name="mast_head")
        m.box("trim", -8.0, BAR + 1.5, -0.6, 8.0, BAR + 1.8, 0.6, M.on(EDGED, M.letters("REIKO", (240, 240, 236))), name="bar_name")
    elif t.kind == "drawn":
        for z in (-9.0, 0.0, 9.0):
            tube_along(m, -t.W, t.W, BAR, z, 1.4)
        for x in (-t.W + 1.4, -t.W * 0.5, -t.track + 5.6, t.track - 5.6, t.W * 0.5, t.W - 1.4):
            m.box("body", x - 1.2, BAR - 1.2, -9.0, x + 1.2, BAR + 1.2, 9.0, EDGED, name="bar_link")
        for q in (-1, 1):  # and what holds the wheels
            m.box("body", q * (t.track - 4.8) - 0.8, t.wheel.r - 0.8, t.axles[0] - 1.4, q * (t.track - 4.8) + 0.8, BAR + 3.0, t.axles[0] + 1.4, EDGED, name="wheel_leg")
            m.rod("trim", (q * (t.track - 5.0), BAR + 2.6, t.axles[0]), (q * (t.track - 5.0), BAR + 2.6, -8.0), 0.7, STEEL, "lift_ram", square=False)
            m.box("trim", q * t.W - 0.6, BAR - 1.8, -1.8, q * t.W + 0.4, BAR + 1.8, 1.8, CAST, name="wing_hinge")
        m.box("trim", -9.0, BAR + 1.4, -9.6, 9.0, BAR + 1.7, -8.4, M.on(EDGED, M.letters("REIKO", (240, 240, 236))), name="bar_name")
    else:
        y = t.floor
        for q in (-1, 1):
            m.box("body", q * 9.0 - 1.1, y - 3.2, t.z0, q * 9.0 + 1.1, y - 0.2, t.z1, EDGED, name="chassis_rail", split=16)
        for z in np.linspace(t.z0 + 1.0, t.z1 - 1.0, 4):
            m.box("body", -13.0, y - 2.6, z - 1.0, 13.0, y - 0.6, z + 1.0, EDGED, name="chassis_beam")
        for q in (-1, 1):
            m.box("body", q * 13.0 - 0.8, y - 3.0, t.z0, q * 13.0 + 0.8, y, t.z1, EDGED, name="chassis_side", split=16)


def imp_coupler_links(m, t):
    """What the tractor's arms close on: two pins and a hole."""
    for q in (-1, 1):
        P.tube(m, "trim", (q * 5.0, BAR - 3.0, -9.6), (q * 8.6, BAR - 3.0, -9.6), 0.6, STEEL, 8, "hitch_pin", "lpin")
        m.box("trim", q * 8.4 - 0.2, BAR - 3.8, -10.2, q * 8.4 + 0.2, BAR - 2.2, -9.0, YELLOW, name="linch_pin")
    P.tube(m, "trim", (-2.4, BAR + 10.8, -9.6), (2.4, BAR + 10.8, -9.6), 0.55, STEEL, 8, "top_pin")


def tongue(m, t, shaft=False):
    z0 = t.coupler
    zf = -9.0 if t.kind == "drawn" else t.z0
    y = BAR if t.kind == "drawn" else t.floor - 1.8
    w = 12.0 if t.kind == "drawn" else 8.6
    for q in (-1, 1):
        m.rod("body", (q * w, y, zf), (0.6 * q, 8.0, z0 + 6.0), (1.1, 1.0), EDGED, "tongue")
    m.box("body", -1.8, 7.0, z0 + 1.6, 1.8, 9.2, z0 + 9.0, EDGED, name="tongue_head")
    m.box("trim", -1.0, 7.4, z0 - 1.4, 1.0, 7.9, z0 + 2.4, IRON, name="clevis")
    m.box("trim", -1.0, 8.5, z0 - 1.4, 1.0, 9.0, z0 + 2.4, IRON, name="clevis")
    P.tube(m, "trim", (0, 6.8, z0), (0, 9.6, z0), 0.4, STEEL, 8, "hitch_pin")
    for q in (-1, 1):
        pipe(m, "trim", [(q * 1.0, 10.4, z0 - 2.0), (q * 1.2, 9.8, z0 + 4.0), (q * 1.6, y + 1.4, zf)], 0.22, M.black, "hydraulic_hose")
        m.box("trim", q * 1.0 - 0.3, 10.1, z0 - 3.0, q * 1.0 + 0.3, 10.7, z0 - 1.8, RED if q > 0 else M.flat((50, 110, 210), 0.04), name="hose_end")
    if shaft:
        yy = 11.6
        m.rod("trim", (0, yy, z0 + 0.6), (0, y + 2.4, zf + 2.0), 0.9, M.flat((238, 186, 32), 0.05), "drive_shaft", square=False)
        for z, v in ((z0 + 0.4, yy), (zf + 2.0, y + 2.4)):
            m.box("trim", -1.3, v - 1.3, z - 0.8, 1.3, v + 1.3, z + 0.8, BLACK, name="shaft_guard", share="sguard")


def imp_coupler_clevis(m, t):
    tongue(m, t)


def imp_coupler_shaft(m, t):
    """With a drive shaft along it, for tools that turn."""
    tongue(m, t, True)


def imp_jack(m, t):
    """A foot to stand on when there's no tractor. (On `move`: it's wound up when there is.)"""
    z = t.coupler + 8.0
    P.tube(m, "trim", (3.0, 6.0, z), (3.0, 12.0, z), 0.9, CAST, 10, "jack_post")
    m.rod("trim", (3.0, 11.6, z), (5.0, 11.6, z), 0.24, STEEL, "jack_crank")
    m.rod("trim", (5.0, 11.6, z), (5.0, 13.2, z), 0.36, RED, "jack_handle")
    m.rod("trim", (0.8, 8.2, z), (3.0, 8.2, z), 0.6, IRON, "jack_mount")
    P.tube(m, "move", (3.0, 0.6, z), (3.0, 6.4, z), 0.6, STEEL, 8, "jack_leg")
    m.box("move", 1.4, 0, z - 1.6, 4.6, 0.6, z + 1.6, IRON, name="jack_foot")


def imp_axle(m, t):
    z, y, x = t.axles[0], t.wheel.r, t.track
    if t.kind == "drawn":
        for q in (-1, 1):
            P.tube(m, "trim", (q * (x - 5.4), y, z), (q * (x + 0.4), y, z), 0.9, CAST, 8, "spindle", "spin")
            m.box("trim", q * (x - 4.8) - 0.5, y - 0.4, z - 1.0, q * (x - 4.8) + 0.5, BAR + 1.6, z + 1.0, STEEL, name="wheel_slide")  # (inside the frame's leg, till that's lifted)
    else:
        m.box("body", -x + 2.6, y - 1.1, z - 1.1, x - 2.6, y + 1.1, z + 1.1, EDGED, name="axle", split=16)
        for q in (-1, 1):
            P.tube(m, "trim", (q * (x - 2.8), y, z), (q * (x + 0.4), y, z), 1.0, CAST, 8, "spindle", "spin")
            m.box("body", q * 9.0 - 1.4, y + 0.8, z - 1.8, q * 9.0 + 1.4, t.floor - 3.0, z + 1.8, EDGED, name="axle_block")


def imp_wings(m, t):
    """More bar either side, on hinges, that folds up to get through a gate. (The left half; the right's drawn turned over.)"""
    a, b = t.W + 0.4, t.W + t.wings
    for s in (-1, 1):
        for z in (-9.0, 0.0, 9.0):
            tube_along(m, *sorted((s * a, s * b)), BAR, z, 1.2)
        for x in (a + 1.0, (a + b) / 2, b - 1.0):
            m.box("body", s * x - 1.0, BAR - 1.0, -9.0, s * x + 1.0, BAR + 1.0, 9.0, EDGED, name="wing_link")
        m.rod("trim", (s * (a - 9.0), BAR + 3.0, 0), (s * (a + 7.0), BAR + 1.6, 0), 0.7, STEEL, "wing_ram", square=False)
        P.tube(m, "trim", (s * (b - 3.4), 2.6, 11.4), (s * (b - 1.0), 2.6, 11.4), 2.6, M.rubber, 14, "gauge_wheel", "wgauge")
        P.tube(m, "trim", (s * (b - 3.6), 2.6, 11.4), (s * (b - 0.8), 2.6, 11.4), 1.2, SATIN, 10, "gauge_hub", "wghub")
        m.rod("trim", (s * (b - 4.0), 2.6, 11.4), (s * (b - 4.0), BAR, 9.0), (0.4, 0.7), IRON, "gauge_arm")
        m.box("trim", s * b - 0.2, BAR - 1.6, -1.6, s * b + 0.3, BAR + 1.6, 1.6, M.reflector((214, 60, 30), (240, 200, 60), 2.0), name="bar_end")


def imp_lights(m, t):
    x, y, z = (t.W - 2.0, BAR + 3.4, 3.0) if t.kind == "carried" else (t.track + 9.0, BAR + 4.0, 10.0) if t.kind == "drawn" else (12.0, t.floor + 1.8, t.z1 + 0.4)
    for q in (-1, 1):
        m.rod("trim", (q * x, y - 2.6, z - 0.6), (q * x, y + 0.4, z - 0.4), 0.3, IRON, "lamp_stalk")
        m.box("trim", q * x - 1.8, y - 0.8, z - 0.5, q * x + 1.8, y + 0.9, z + 0.4, BLACK, name="lamp_box", share="ibox")
        m.box("lights", q * x - 0.2 - 1.2 * (q > 0), y - 0.55, z + 0.4, q * x + 0.2 + 1.2 * (q < 0), y + 0.65, z + 0.7, M.red, name="taillight")
        a, b = sorted((q * (x + 0.5), q * (x + 1.6)))
        m.box("trim", a, y - 0.55, z + 0.4, b, y + 0.65, z + 0.7, M.amber, name="turn_signal")
        P.signal(m, q, a, y - 0.55, z + 0.4, b, y + 0.65, z + 0.7)
    zz = z + 0.6
    for r, c in ((3.0, M.flat((214, 40, 30), 0.04, edged=False)), (2.2, M.flat((255, 126, 20), 0.04, edged=False))):
        zz += 0.08
        m.panel("trim", [(-r, y - r * 0.62, zz), (r, y - r * 0.62, zz), (0, y + r * 1.15, zz)], c, out=(0, 0, 1), name="slow_triangle")
    m.rod("trim", (0, y - 2.4, z - 0.4), (0, y + 1.0, z + 0.2), 0.3, IRON, "triangle_post")


# ---------------------------------------------------------------- what works the ground: hung on a bar

def moldboard(m, t):
    """A row of plowshares, each a little behind the last, that turn the ground right over."""
    xs, w = along(t, 15.6)
    w *= 0.92
    for i, x in enumerate(xs):
        k = i - (len(xs) - 1) / 2
        z = k * 2.6
        m.rod("body", (x, BAR, z * 0.4), (x + 0.4, 4.6, z + 1.0), (0.8, 1.2), EDGED, "plow_leg")
        m.box("body", x - 1.6, BAR - 2.2, z * 0.4 - 2.0, x + 1.6, BAR + 2.2, z * 0.4 + 2.0, EDGED, name="plow_clamp")
        # the board: a curl of polished steel, in four strips, twisting as it goes back
        rows = []
        for j in range(5):
            u = j / 4
            rows.append([(x - w * 0.42 + w * 0.30 * u * u, 0.2 + 7.6 * u, z - 6.0 + 4.0 * u ** 1.4), (x + w * 0.10 + w * 0.30 * u, 0.2 + 8.6 * u, z + 1.0 + 1.6 * u), (x + w * 0.44 + w * 0.12 * u, 1.6 + 7.6 * u, z + 6.8 + 0.8 * u)])
        for a, b in zip(rows, rows[1:]):
            for j in range(2):
                m.surface("trim", [a[j], a[j + 1], b[j + 1], b[j]], WORN, out=(0.8, 0.5, -1), name="moldboard", back=IRON)
        m.rod("trim", (x - w * 0.46, 0.1, z - 6.4), (x + w * 0.12, 0.1, z + 0.6), (0.7, 0.5), M.steel, "plowshare")
        m.box("trim", x - w * 0.42, 0.2, z - 3.0, x - w * 0.38, 2.0, z + 3.6, IRON, name="landside")
        P.tube(m, "trim", (x - w * 0.44, 3.4, z - 9.4), (x - w * 0.40, 3.4, z - 9.4), 3.2, STEEL, 14, "coulter", "coulter")
        m.rod("trim", (x - w * 0.36, 3.4, z - 9.4), (x - w * 0.2, BAR - 0.6, z * 0.4 - 1.0), 0.4, IRON, "coulter_arm")


def gang(m, a, b, y, z, r, turn, pitch=4.4):
    """Dished blades on one shaft, set at an angle."""
    n = max(2, round((b - a) / pitch))
    mid = (a + b) / 2
    with m.placed((0, turn, 0), (mid, y, z)):
        P.tube(m, "trim", (a + 0.4, y, z), (b - 0.4, y, z), 0.6, IRON, 8, "gang_shaft")
        for i in range(n):
            x = a + (b - a) * (i + 0.5) / n
            P.tube(m, "trim", (x - 0.14, y, z), (x + 0.14, y, z), r, STEEL, 14, "disc_blade", "disc%s" % r)
            P.tube(m, "trim", (x + 0.14, y, z), (x + 0.8, y, z), r * 0.5, IRON, 10, "disc_hub", "dhub%s" % r)
        for x in (a + (b - a) * 0.22, a + (b - a) * 0.78):
            m.rod("body", (x, y + 0.4, z), (x, BAR, z), (0.7, 0.9), EDGED, "gang_hanger")


def discs(m, t):
    """Two rows of dished blades, the front ones throwing out and the back ones in."""
    a, b = span(t)
    zs = (-5.0, 5.0) if t.kind == "carried" else (-9.0, 9.0)
    halves = [(a, b)] if t.kind == "wing" else [(a, -0.6), (0.6, b)]
    for z, s in zip(zs, (1, -1)):
        for i, (u, v) in enumerate(halves):
            gang(m, u, v, 4.0, z, 4.2, s * (14 if u >= 0 else -14))
    if t.kind == "carried":
        for q in (-1, 1):
            m.box("body", q * 14.0 - 1.0, BAR - 1.0, -5.0, q * 14.0 + 1.0, BAR + 1.0, 5.6, EDGED, name="gang_beam")
        tube_along(m, a, b, BAR, 5.0, 1.0)


def tiller(m, t):
    """A shaft of bent knives, driven off the tractor, under a hood: a seedbed in one go."""
    a, b = span(t)
    y, z = 4.2, 3.0
    P.tube(m, "tip_trim", (a + 0.6, y, z), (b - 0.6, y, z), 1.0, IRON, 10, "tiller_shaft")
    n = round((b - a) / 2.4)
    for i in range(n):
        x = a + 1.0 + (b - a - 2.0) * i / (n - 1)
        for j in range(2):
            with m.placed((i * 41 + j * 180, 0, 0), (x, y, z)):
                m.box("tip_trim", x - 0.18, y + 0.8, z - 0.5, x + 0.18, y + 3.4, z + 0.5, STEEL, name="tine", share="tine")
                m.box("tip_trim", x - 0.18, y + 3.2, z - 0.4, x + (1.0 if i % 2 else -1.0), y + 3.7, z + 0.5, STEEL, name="tine_foot", share="tfoot%d" % (i % 2))
    arc = D.arc(y, z, 5.2, -80, 96, 6)
    for (ya, za), (yb, zb) in zip(arc, arc[1:]):
        m.surface("body", [(a, ya, za), (b, ya, za), (b, yb, zb), (a, yb, zb)], PAINT, out=(0, (ya + yb) / 2 - y, (za + zb) / 2 - z), name="tiller_hood", back=M.dark_paint)
    ends = (a, b) if t.kind != "wing" else (b,)
    for x in ends:
        m.panel("body", [(x, v, w) for v, w in arc] + [(x, 1.6, z)], PAINT, out=(1 if x > 0 else -1, 0, 0), name="tiller_end", back=PAINT)
    m.box("trim", a, 1.0, z + 5.2, b, y + 0.4, z + 5.5, M.rubber, name="tiller_flap", split=16)
    for x in np.linspace(a + 4.0, b - 4.0, 4 if t.kind != "wing" else 2):
        m.box("body", x - 0.9, y + 4.6, z - 3.6, x + 0.9, BAR + 1.0, z - 1.6, EDGED, name="tiller_hanger")
    if t.kind != "wing":
        m.box("trim", -2.6, BAR - 4.0, z - 5.6, 2.6, BAR + 3.6, z + 0.4, M.flat((60, 62, 68), 0.08), name="tiller_gearbox")
        P.tube(m, "trim", (0, BAR + 0.4, z - 9.0), (0, BAR + 0.4, z - 5.6), 0.8, YELLOW, 10, "drive_shaft")


def opener(m, x, z, r=2.7, wheel=True):
    """Two thin discs that open a slot, a tube that drops the seed in it, and a wheel that shuts it again."""
    m.rod("trim", (x, BAR - 0.6, z), (x, 4.0, z + 1.6), (0.5, 0.8), IRON, "row_arm")
    for q in (-1, 1):
        with m.placed((0, q * 5, 0), (x, r, z + 1.6)):
            P.tube(m, "trim", (x + q * 0.36 - 0.08, r, z + 1.6), (x + q * 0.36 + 0.08, r, z + 1.6), r, STEEL, 14, "opener_disc", "odisc%s" % r)
    if wheel:
        P.tube(m, "trim", (x - 0.6, 1.8, z + 7.2), (x + 0.6, 1.8, z + 7.2), 1.8, M.rubber, 12, "press_wheel", "press")
        m.rod("trim", (x + 0.9, 3.6, z + 2.4), (x + 0.9, 1.8, z + 7.2), (0.24, 0.5), IRON, "press_arm")


def drill(m, t):
    """A slot every few inches, and a hose down to each."""
    xs, _ = along(t, 5.4)
    for i, x in enumerate(xs):
        z = 0.6 if i % 2 else 3.6
        opener(m, x, z, 2.5, True)
        pipe(m, "trim", [(x, BAR + 4.6, 1.0), (x, BAR - 1.0, z + 0.6), (x, 3.0, z + 3.0)], 0.4, M.on(BLACK, M.slats((60, 62, 66), (30, 31, 34), 0.5, 0.25, vertical=True)), "seed_hose")


def planter(m, t):
    """One heavy unit to a row, each with a box of its own, that drops them one at a time."""
    xs, w = along(t, 16.0)
    for x in xs:
        opener(m, x, 1.4, 3.2, False)
        m.box("body", x - 1.6, 4.4, 0.6, x + 1.6, 8.4, 9.0, EDGED, name="row_frame")
        round_box(m, "trim", x - 2.8, 8.4, 2.6, x + 2.8, 15.0, 8.6, 1.0, M.flat((226, 190, 52), 0.05), "seed_box")
        m.box("trim", x - 2.9, 15.0, 2.4, x + 2.9, 15.6, 8.8, BLACK, name="seed_lid")
        P.tube(m, "trim", (x + 1.6, 6.4, 5.4), (x + 2.4, 6.4, 5.4), 1.7, M.flat((70, 72, 78), 0.05), 12, "seed_meter", "meter")
        for q in (-1, 1):
            with m.placed((0, 0, q * 24), (x, 2.2, 10.4)):
                P.tube(m, "trim", (x + q * 1.0 - 0.3, 2.2, 10.4), (x + q * 1.0 + 0.3, 2.2, 10.4), 2.0, M.rubber, 12, "closing_wheel", "close")
            for s in (-1, 1):
                m.rod("trim", (x + q * 1.4, BAR + s * 1.0, 0.8), (x + q * 1.4, 7.0 + s * 1.0, 2.0), (0.24, 0.4), IRON, "parallel_arm")
        P.tube(m, "trim", (x - 2.5, 2.4, 3.8), (x - 1.5, 2.4, 3.8), 2.4, M.rubber, 14, "depth_wheel", "depth")
        m.rod("trim", (x, 5.0, 8.0), (x, 2.6, 10.4), (0.5, 0.6), IRON, "closing_arm")


def mower(m, t):
    """Discs in a row down a low bar, each with two knives; whatever stands there lies down."""
    a, b = span(t)
    m.box("trim", a, 1.0, -2.0, b, 2.2, 2.0, IRON, name="cutter_bar", split=16)
    xs, w = along(t, 7.8)
    for i, x in enumerate(xs):
        P.tube(m, "trim", (x, 2.2, 0), (x, 3.2, 0), 2.7, RED if i % 2 else YELLOW, 12, "mower_disc", "mdisc%d" % (i % 2))
        with m.placed((0, i * 57, 0), (x, 2.6, 0)):
            m.box("trim", x - 3.9, 2.3, -0.4, x + 3.9, 2.6, 0.4, STEEL, name="mower_knife", share="mknife")
        m.box("trim", x - 1.6, 0.0, -2.4, x + 1.6, 1.0, 2.6, M.steel, name="mower_shoe", share="mshoe")
    cloth = M.cloth((214, 116, 34))
    y = 8.6
    m.box("body", a, y, -4.6, b, y + 0.7, 5.6, EDGED, name="mower_shield", split=16)
    for z, s in ((-4.6, -1), (5.6, 1)):
        m.panel("trim", [(a, y, z), (b, y, z), (b, 2.4, z + s * 0.8), (a, 2.4, z + s * 0.8)], cloth, out=(0, 0, s), name="mower_curtain", back=cloth)
    for x in np.linspace(a + 3.0, b - 3.0, 4 if t.kind != "wing" else 3):
        m.rod("body", (x, y + 0.4, 0), (x, BAR, 0), (0.8, 0.8), EDGED, "mower_hanger")
    if t.kind != "wing":
        m.box("trim", -2.4, y + 0.6, -2.4, 2.4, BAR + 2.0, 1.4, CAST, name="mower_gearbox")


def rake(m, t):
    """Wheels of spring wire that roll the hay in from both sides into one row."""
    xs, w = along(t, 11.0)
    wire = M.flat((214, 176, 58), 0.05, edged=False)
    for i, x in enumerate(xs):
        s = 1 if x > 0 else -1 if x < 0 else 1
        r = 6.0
        z = 2.0 - abs(x) * (0.10 if t.kind != "wing" else 0.0)
        m.rod("body", (x, BAR, z * 0.3), (x, r + 0.4, z - 1.0), (0.6, 0.8), EDGED, "rake_arm")
        with m.placed((0, s * 40, 0), (x, r, z)):
            m.ring("tip_trim", (x, r, z), r * 0.62, r * 0.70, 0.18, 16, IRON, 0, "rake_ring", "rring")
            for j in range(10):
                with m.placed((36.0 * j, 0, 0), (x, r, z)):
                    m.rod("tip_trim", (x, r, z), (x, r + r * 0.66, z), 0.18, YELLOW, "rake_spoke", share="rspoke")
                    for d in (-9, 9):
                        with m.placed((d, 0, 0), (x, r, z)):
                            m.rod("tip_trim", (x, r + r * 0.64, z), (x + 0.4, r + r * 1.0, z + 0.7), 0.12, wire, "rake_tooth", share="rtooth")
            P.tube(m, "tip_trim", (x - 0.6, r, z), (x + 0.6, r, z), 1.0, RED, 10, "rake_hub", "rhub")


def box_blade(m, t):
    """A box with no bottom: teeth to loosen it, a blade to carry it, and it lands level."""
    a, b = span(t)
    h = 7.4
    for x in ((a, b) if t.kind != "wing" else (b,)):
        m.box("body", x - 0.4, 0.2, -6.0, x + 0.4, h, 6.4, EDGED, name="box_side")
        m.box("trim", x - 0.6, 0.0, -6.2, x + 0.6, 0.6, 6.6, STEEL, name="box_shoe")
    for z, s in ((4.4, 1), (6.0, -1)):
        prof = [(0.4, z - 0.8), (2.6, z), (h - 0.6, z)]
        for (ya, za), (yb, zb) in zip(prof, prof[1:]):
            m.surface("body", [(a, ya, za), (b, ya, za), (b, yb, zb), (a, yb, zb)], PAINT, out=(0, 0, -s), name="box_blade", back=PAINT)
        m.box("trim", a, 0.0, z - 1.1, b, 0.9, z - 0.5, STEEL, name="box_edge", split=16)
    m.box("body", a, h - 1.0, -4.0, b, h + 0.8, -2.2, EDGED, name="ripper_bar", split=16)
    xs, _ = along(t, 7.6)
    for x in xs:
        m.box("trim", x - 0.5, 1.2, -3.8, x + 0.5, h + 2.2, -2.4, IRON, name="ripper", share="ripper")
        m.box("trim", x - 0.6, 0.0, -5.4, x + 0.6, 1.4, -2.8, STEEL, rot=(-20, 0, 0), name="ripper_tooth", share="rtoot")
    for x in np.linspace(a + 3.0, b - 3.0, 4 if t.kind != "wing" else 2):
        m.box("body", x - 0.9, h + 0.6, -3.6, x + 0.9, BAR + 0.6, 1.0, EDGED, name="box_hanger")


def post_driver(m, t):
    """A weight in a mast that comes down on whatever's under it: a fence as fast as you can drive."""
    x, z = 0.0, 6.6
    for q in (-1, 1):
        m.box("body", x + q * 2.2 - 0.6, 6.0, z - 0.8, x + q * 2.2 + 0.6, 38.0, z + 0.8, EDGED, name="driver_mast", split=16)
    m.box("body", x - 2.8, 37.0, z - 1.0, x + 2.8, 38.6, z + 1.0, EDGED, name="driver_head")
    m.box("move", x - 1.6, 26.0, z - 1.6, x + 1.6, 34.0, z + 1.8, M.on(IRON, M.hazard()), name="driver_weight")
    P.tube(m, "trim", (x, 38.6, z), (x, 39.8, z), 1.0, YELLOW, 10, "driver_pulley")
    m.rod("trim", (x, 34.0, z), (x, 38.4, z), 0.2, STEEL, "driver_cable")
    for q in (-1, 1):
        m.rod("body", (x + q * 2.2, 26.0, z), (x + q * 7.0, BAR + 0.6, 0.6), (0.6, 0.6), EDGED, "driver_brace")
    m.box("body", x - 3.0, BAR - 1.0, 0.0, x + 3.0, BAR + 1.6, z, EDGED, name="driver_mount")
    wood = M.wood((132, 98, 60))
    for i in range(5):  # a rack of posts on each side
        for q in (-1, 1):
            m.box("trim", q * (9.0 + 2.2 * i) - 0.9, BAR + 1.5, -2.2, q * (9.0 + 2.2 * i) + 0.9, BAR + 15.0, -0.4, wood, name="spare_post", share="spost")
    for q in (-1, 1):
        m.box("trim", q * 7.6, BAR + 9.0, -2.6, q * 19.4, BAR + 9.8, 0.0, IRON, name="post_rack")


# ---------------------------------------------------------------- what's on a chassis

def hay_mat():
    return M.on(HAY, M.slats((214, 188, 98), (178, 150, 66), 0.75, 0.4))


def pickup(m, w, z, y=3.4):
    """Spring teeth on a drum, that comb a row up off the ground."""
    P.tube(m, "tip_trim", (-w, y, z), (w, y, z), 1.4, IRON, 10, "pickup_drum")
    for i in range(6):
        with m.placed((60.0 * i, 0, 0), (0, y, z)):
            for x in np.linspace(-w + 0.8, w - 0.8, 10):
                m.rod("tip_trim", (x, y + 1.0, z), (x, y + 3.0, z + 0.5), 0.14, YELLOW, "pickup_tooth", share="ptooth")
    for q in (-1, 1):
        m.panel("body", [(q * (w + 0.4), 1.0, z - 1.0), (q * (w + 0.4), 6.8, z - 1.6), (q * (w + 0.4), 9.0, z + 5.0), (q * (w + 0.4), 3.0, z + 5.0)], PAINT, out=(q, 0, 0), name="pickup_side", back=PAINT)
        P.tube(m, "trim", (q * (w + 1.0), 2.0, z + 1.0), (q * (w + 2.0), 2.0, z + 1.0), 2.0, M.rubber, 12, "pickup_wheel", "pwheel")
    for x in np.linspace(-w * 0.8, w * 0.8, 6):
        m.rod("trim", (x, 8.4, z + 3.6), (x, 5.6, z - 2.6), 0.16, SATIN, "wind_guard")


def baler_square(m, t):
    """Combs a row up, packs it into a brick with a ram, ties it twice and drops it behind."""
    f = t.floor
    pickup(m, 13.0, -20.0)
    m.box("body", -9.6, f, -14.0, 9.6, f + 12.0, 26.0, EDGED, name="bale_chamber", split=16)
    m.box("body", -13.0, f - 2.0, -18.0, 13.0, f + 7.4, -8.0, EDGED, name="feeder", split=16)
    m.surface("body", [(-13.0, f + 7.4, -8.0), (13.0, f + 7.4, -8.0), (9.6, f + 12.0, -2.0), (-9.6, f + 12.0, -2.0)], PAINT, out=(0, 1, -0.4), name="feeder_top")
    P.tube(m, "trim", (-15.2, f + 6.0, -6.0), (-13.4, f + 6.0, -6.0), 6.8, CAST, 20, "flywheel")
    m.ring("trim", (-14.4, f + 6.0, -6.0), 5.8, 7.0, 0.9, 20, RED, 0, "flywheel_rim", "fwrim")
    round_box(m, "body", 9.8, f + 1.0, -4.0, 14.6, f + 11.0, 14.0, 1.4, PAINT, "twine_box")
    m.box("trim", 14.5, f + 4.0, 2.0, 14.75, f + 7.4, 11.0, M.label("REIKO", (30, 32, 36), (240, 240, 236)), name="baler_name")
    m.box("body", -6.6, f + 12.0, 4.0, 6.6, f + 16.0, 13.0, EDGED, name="knotter_cover")
    for x in (-4.0, 4.0):
        m.box("trim", x - 0.7, f + 11.6, 13.0, x + 0.7, f + 14.0, 15.4, STEEL, name="knotter")
        m.rod("trim", (x, f + 12.2, 15.0), (x, f + 12.2, 26.0), 0.12, M.flat((224, 160, 60), 0.05), "twine")
    m.box("trim", -8.0, f + 1.0, 26.0, 8.0, f + 11.4, 29.0, hay_mat(), name="bale_end")
    for q in (-1, 1):
        m.rod("body", (q * 7.6, f, 26.0), (q * 7.0, 4.0, 37.0), (0.5, 0.7), EDGED, "bale_chute")
        m.rod("trim", (q * 6.2, f + 13.4, 18.0), (q * 6.2, f + 13.4, 27.0), 0.5, YELLOW, "tension_rail")
    for i in range(5):
        k = i / 4
        P.tube(m, "trim", (-7.2, f - (f - 4.0) * k, 26.6 + 10.0 * k), (7.2, f - (f - 4.0) * k, 26.6 + 10.0 * k), 0.6, SATIN, 8, "chute_roller", "croll")


ROUND = (24.6, 7.0, 11.6)  # a round baler's chamber: its middle (y, z) and how big it is. The back half opens about the top


def baler_round(m, t):
    """Rolls it up like a carpet, wraps it, opens like a clam and lets it go."""
    f = t.floor
    pickup(m, 13.0, -20.0)
    cy, cz, R = ROUND
    W = 12.4
    # the front half's the frame's; the back half's a gate (on `move_paint`)
    front = D.arc(cy, cz, R + 1.4, 180, 360, 9)
    back = D.arc(cy, cz, R + 1.4, 0, 172, 9)
    for arc, bone, name in ((front, "body", "baler_shell"), (back, "move_paint", "baler_gate")):
        for (ya, za), (yb, zb) in zip(arc, arc[1:]):
            m.surface(bone, [(-W, ya, za), (W, ya, za), (W, yb, zb), (-W, yb, zb)], PAINT, out=(0, (ya + yb) / 2 - cy, (za + zb) / 2 - cz), name=name, back=M.dark_paint)
        for q in (-1, 1):
            m.panel(bone, [(q * W, y, z) for y, z in arc], PAINT, out=(q, 0, 0), name=name + "_side", back=M.dark_paint)
            for y, z in arc[1::2]:
                m.box("trim" if bone == "body" else "move", q * W - 0.1, (y + cy) / 2 - 1.0, (z + cz) / 2 - 1.0, q * W + 0.3, (y + cy) / 2 + 1.0, (z + cz) / 2 + 1.0, CAST, name="roller_end", share="rend")
    for q in (-1, 1):
        x = q * (W + 0.5)
        pts = [(cy + 6.0, cz - 7.0), (cy - 6.0, cz - 8.0), (cy, cz - 1.6)]
        for (ya, za), (yb, zb) in zip(pts, pts[1:] + pts[:1]):
            m.rod("trim", (x, ya, za), (x, yb, zb), (0.2, 0.5), M.rubber, "drive_chain")
        for y, z in pts:
            P.tube(m, "trim", (x - 0.4, y, z), (x + 0.4, y, z), 1.6, YELLOW, 10, "sprocket", "sprk")
        m.rod("trim", (q * (W + 0.8), cy + R - 1.0, cz - 3.0), (q * (W + 0.8), cy + 2.0, cz + 8.0), 0.6, STEEL, "gate_ram", square=False)
    m.box("body", -W, f - 1.0, -14.0, W, f + 7.0, cz - R + 1.0, EDGED, name="feeder", split=16)
    round_box(m, "body", -W, cy + 3.0, cz - R - 6.0, W, cy + 10.0, cz - R + 3.4, 1.2, PAINT, "net_box")
    m.box("trim", -5.0, cy + 5.0, cz - R - 6.15, 5.0, cy + 8.0, cz - R - 5.95, M.label("REIKO", (30, 32, 36), (240, 240, 236)), name="baler_name")
    rails(m, "body", (11.0, f - 0.4, cz + 2.0), (11.0, cy - R + 3.0, cz - 4.0), 1.0, EDGED, "baler_leg")


def spreader(m, t):
    """A hopper, and a spinning plate under the back of it."""
    f = t.floor
    a, b = (13.6, -18.0, 16.0), (6.0, -10.0, 9.0)
    y0, y1 = f + 1.0, f + 17.0
    for q in (-1, 1):
        m.surface("body", [(q * b[0], y0, b[1]), (q * b[0], y0, b[2]), (q * a[0], y1, a[2]), (q * a[0], y1, a[1])], PAINT, out=(q, -0.3, 0), name="spreader_hopper", back=M.flat((176, 180, 186), 0.06))
    for i, s in ((1, -1), (2, 1)):
        m.surface("body", [(-b[0], y0, b[i]), (b[0], y0, b[i]), (a[0], y1, a[i]), (-a[0], y1, a[i])], PAINT, out=(0, -0.3, s), name="spreader_hopper", back=M.flat((176, 180, 186), 0.06))
    rim = [(-a[0], a[1]), (a[0], a[1]), (a[0], a[2]), (-a[0], a[2])]
    for (xa, za), (xb, zb) in zip(rim, rim[1:] + rim[:1]):
        m.rod("body", (xa, y1, za), (xb, y1, zb), 0.5, EDGED, "hopper_rim")
    m.panel("trim", [(-12.0, y1 - 2.4, -16.0), (12.0, y1 - 2.4, -16.0), (12.0, y1 - 2.4, 14.4), (-12.0, y1 - 2.4, 14.4)], M.flat((224, 224, 216), 0.2, edged=False), out=(0, 1, 0), name="hopper_load")
    P.tube(m, "tip_trim", (0, f - 4.2, 26.0), (0, f - 3.4, 26.0), 5.0, STEEL, 16, "spinner")
    for i in range(4):
        with m.placed((0, 90 * i, 0), (0, f, 26.0)):
            m.box("tip_trim", 0.8, f - 3.4, 25.8, 4.8, f - 2.2, 26.2, SATIN, name="spinner_vane", share="svane")
    m.box("trim", -2.0, f - 3.2, 9.0, 2.0, f + 0.6, 26.0, BLACK, name="spreader_chute")
    m.panel("trim", [(-9.0, f + 3.0, 21.0), (9.0, f + 3.0, 21.0), (11.0, f - 1.0, 29.0), (-11.0, f - 1.0, 29.0)], BLACK, out=(0, 1, 0.4), name="spreader_shield", back=BLACK)


def sprayer(m, t):
    """A tank, a pump, and long arms with a nozzle every foot. (The arms are the bits that fold.)"""
    f = t.floor
    tank = M.flat((226, 230, 226), 0.05)
    P.lathe(m, "trim", (0, f + 9.0, 0), [(-17.0, 4.0), (-15.0, 8.0), (-12.0, 9.2), (12.0, 9.2), (15.0, 8.0), (17.0, 4.0)], 14, tank, "spray_tank")
    for z in (-9.0, 0.0, 9.0):
        m.ring("trim", (0, f + 9.0, z), 9.2, 9.5, 0.5, 14, IRON, 2, "tank_strap", "tstrap")
        for q in (-1, 1):
            m.rod("body", (q * 6.4, f + 2.2, z), (q * 9.0, f - 0.6, z), (0.6, 0.8), EDGED, "tank_cradle")
    P.tube(m, "trim", (0, f + 18.0, -4.0), (0, f + 19.6, -4.0), 2.4, BLACK, 14, "tank_lid")
    m.box("trim", 9.0, f + 0.4, 12.0, 13.4, f + 6.0, 18.0, RED, name="spray_pump")
    z = 25.0
    m.box("body", -13.0, f - 2.4, z - 1.0, 13.0, f + 0.4, z + 1.0, EDGED, name="boom_centre")
    rails(m, "body", (9.0, f - 1.0, 21.0), (9.0, f - 1.0, z), 1.0, EDGED, "boom_arm")
    for q in (-1, 1):
        for y in (f - 2.0, f + 0.2):
            m.rod("move_paint", (q * 13.4, y, z), (q * 71.0, y + (0.0 if y < f - 1 else -1.6), z), (0.5, 0.5), EDGED, "boom")
        for i in range(8):
            x0, x1 = 13.4 + 7.2 * i, 13.4 + 7.2 * (i + 1)
            m.rod("move_paint", (q * x0, f - 2.0, z), (q * x1, f + 0.0 - 1.5 * (i + 1) / 8, z), 0.3, EDGED, "boom_brace")
        for x in np.arange(16.0, 71.0, 6.0):
            m.box("move", q * x - 0.4, f - 4.4, z - 0.4, q * x + 0.4, f - 2.4, z + 0.4, BLACK, name="nozzle", share="nozzle")
            m.box("move", q * x - 0.3, f - 4.9, z - 0.3, q * x + 0.3, f - 4.3, z + 0.3, YELLOW, name="nozzle", share="nozzle2")
    for x in (-9.0, -3.0, 3.0, 9.0):
        m.box("trim", x - 0.4, f - 4.4, z - 0.4, x + 0.4, f - 2.4, z + 0.4, BLACK, name="nozzle", share="nozzle")


def bale_wagon(m, t):
    """A table that tips, and an arm down its left side that scoops bales up as you go by."""
    f = t.floor
    wood = M.planks((156, 118, 74), 3.0, "b")
    m.box("trim", -15.4, f, -22.0, 15.4, f + 1.0, 28.0, {"*": M.wood((132, 98, 60)), "up": wood}, name="wagon_bed", split=16)
    for q in (-1, 1):
        m.box("body", q * 15.4 - 0.5, f - 0.6, -22.0, q * 15.4 + 0.5, f + 1.4, 28.0, EDGED, name="wagon_side", split=16)
    for x in (-14.4, -5.0, 5.0, 14.4):
        m.rod("body", (x, f + 0.6, -21.6), (x, f + 32.0, -22.4), (0.6, 0.6), EDGED, "wagon_rack")
    for y in (12.0, 22.0, 31.6):
        m.rod("body", (-14.8, f + y, -22.0), (14.8, f + y, -22.0), (0.5, 0.5), EDGED, "wagon_rack")
    x = -21.0
    for y in (1.6, 5.0):
        m.rod("body", (x - 4.0, y, -30.0), (x, y + 1.0, -16.0), (0.4, 0.5), EDGED, "pickup_guide")
        m.rod("body", (x, y + 1.0, -16.0), (x + 4.0, f + y - 1.6, 2.0), (0.4, 0.5), EDGED, "pickup_chute")
        m.rod("body", (x + 2.0, y + 1.0, -16.0), (x + 6.0, f + y - 1.6, 2.0), (0.4, 0.5), EDGED, "pickup_chute")
    m.rod("body", (x + 2.0, f - 1.0, -8.0), (-13.0, f - 1.0, -8.0), (0.8, 0.8), EDGED, "pickup_mount")


# ---------------------------------------------------------------- what's bolted on besides

def seed_box(m, t):
    """A long box over the bar, with a lid, and what's to be sown in it."""
    a, b = -t.W + 1.0, t.W - 1.0
    y0, y1 = BAR + 3.6, BAR + 12.0
    for s, x in ((-1, a), (1, b)):
        m.panel("body", [(x, y0, 0.0), (x, y0, 3.0), (x, y1, 6.4), (x, y1, -3.4)], PAINT, out=(s, 0, 0), name="seed_hopper")
    m.surface("body", [(a, y0, 0.0), (b, y0, 0.0), (b, y1, -3.4), (a, y1, -3.4)], PAINT, out=(0, 0, -1), name="seed_hopper")
    m.surface("body", [(a, y0, 3.0), (b, y0, 3.0), (b, y1, 6.4), (a, y1, 6.4)], PAINT, out=(0, 0, 1), name="seed_hopper")
    m.box("trim", a - 0.3, y1, -3.8, b + 0.3, y1 + 0.7, 6.8, BLACK, name="hopper_lid", split=16)
    for x in np.linspace(a + 3.0, b - 3.0, 4):
        m.rod("body", (x, BAR + 1.0, 0.4), (x, y0 + 1.0, 1.0), (0.6, 0.6), EDGED, "hopper_post")
        m.box("trim", x - 0.6, y1 - 0.8, -4.1, x + 0.6, y1 + 0.5, -3.6, STEEL, name="lid_catch", share="lcatch")


def seed_tubs(m, t):
    """Two plastic tubs as tall as you are, and an air line to everything."""
    tub = M.flat((232, 234, 230), 0.05)
    for q in (-1, 1):
        x = q * min(11.0, t.W * 0.5)
        P.tube(m, "trim", (x, BAR + 4.0, 0.4), (x, BAR + 15.0, 0.4), 6.2, tub, 16, "seed_tub", "tub")
        P.tube(m, "trim", (x, BAR + 2.0, 0.4), (x, BAR + 4.0, 0.4), 4.0, tub, 14, "seed_tub", "tub2")
        P.tube(m, "trim", (x, BAR + 15.0, 0.4), (x, BAR + 16.4, 0.4), 3.2, BLACK, 14, "tub_lid", "tlid")
        for u in (45, 135, 225, 315):
            c, s = 6.0 * math.cos(math.radians(u)), 6.0 * math.sin(math.radians(u))
            m.rod("body", (x + c, BAR + 0.6, 0.4 + s * 0.4), (x + c, BAR + 9.0, 0.4 + s), (0.5, 0.5), EDGED, "tub_post")
        m.ring("body", (x, BAR + 9.0, 0.4), 6.2, 6.7, 0.5, 16, EDGED, 1, "tub_ring", "tring")
    m.rod("trim", (-t.W * 0.86, BAR + 2.6, 2.4), (t.W * 0.86, BAR + 2.6, 2.4), 0.8, BLACK, "air_line", square=False)


def roller_cage(m, t):
    """A drum of bars that rolls behind and breaks what the rest left."""
    halves = [(-t.W + 0.6, t.W - 0.6)]
    z, r = (13.6, 3.6) if t.kind == "carried" else (21.0, 3.8)
    for a, b in halves:
        for x in np.linspace(a, b, 6):
            m.ring("tip_trim", (x, r, z), r - 1.0, r - 0.4, 0.2, 12, IRON, 0, "cage_ring", "cring")
        for i in range(10):
            u = 2 * math.pi * i / 10
            m.box("tip_trim", a, r + (r - 0.35) * math.cos(u) - 0.35, z + (r - 0.35) * math.sin(u) - 0.35, b, r + (r - 0.35) * math.cos(u) + 0.35, z + (r - 0.35) * math.sin(u) + 0.35, RUST, name="cage_bar", split=16)
        for x in (a + 2.0, b - 2.0, (a + b) / 2):
            m.rod("body", (x, r, z), (x, BAR, 0.6 if t.kind == "carried" else 9.0), (0.6, 0.8), EDGED, "cage_arm")


def roller_chain(m, t):
    """A row of spikes on chains, dragged along to rake it all smooth."""
    a, b = -t.W + 0.6, t.W - 0.6
    z0 = 10.4 if t.kind == "carried" else 18.0
    for z in (z0, z0 + 4.4, z0 + 8.8):
        m.box("body", a, 2.4, z - 0.4, b, 3.2, z + 0.4, EDGED, name="harrow_bar", split=16)
        for x in np.arange(a + 1.0 + (z - z0) * 0.3, b, 3.2):
            m.rod("trim", (x, 3.0, z), (x, 0.0, z + 0.8), 0.24, STEEL, "harrow_spike", share="hspike")
    for x in np.linspace(a + 3.0, b - 3.0, 5):
        m.box("trim", x - 0.3, 2.5, z0, x + 0.3, 2.9, z0 + 8.8, IRON, name="harrow_link")
        m.rod("trim", (x, 3.0, z0), (x, BAR - 1.0, 0.6 if t.kind == "carried" else 9.0), 0.2, STEEL, "harrow_chain")


TOOLS = {"farm_tool_moldboard": moldboard, "farm_tool_disc": discs, "farm_tool_tiller": tiller, "farm_tool_drill": drill, "farm_tool_planter": planter, "farm_tool_mower": mower,
         "farm_tool_rake": rake, "farm_tool_box": box_blade}
