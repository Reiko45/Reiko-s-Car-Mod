"""What works on a tractor itself: mowing decks slung under it, bins for the clippings, loaders and blowers in front, and the hitches behind. And the
heads a combine cuts with. Made for each frame. What goes up and down is on `move` and `move_paint`, drawn down: the game lifts it."""
import math

import numpy as np

import farm_dims as D
import mats as M
import parts as P
from farm_bodies import BLACK, CAST, EDGED, IRON, PAINT, RED, SATIN, YELLOW, pipe, rails
from farm_cabs import NET, kk

STEEL = M.brushed((168, 171, 177), 0.10)
WORN = M.on(M.steel, M.slats((176, 179, 185), (128, 131, 137), 2.0, 1.4))
TINE = M.flat((206, 172, 58), 0.05, edged=False)


# ---------------------------------------------------------------- behind: zero's the frame's own

def three_point(m, t, quick=False):
    """Two lift arms, two rods to pull them up by, and a top link. (The arms are on `move`.)"""
    k = kk(t)
    y, z = t.b.r - 3.4 * k, t.z + 2.6 * k
    end = t.tail + 9.0 * k
    x0, x1 = 3.4 * k, 6.6 * k
    top = t.b.r + 5.6 * k
    for q in (-1, 1):
        m.rod("move", (q * x0, y, z), (q * x1, y, end), (0.75 * k, 0.45 * k), IRON, "lift_arm")
        P.tube(m, "move", (q * (x1 - 0.7 * k), y, end), (q * (x1 + 0.7 * k), y, end), 1.0 * k, STEEL, 10, "hitch_ball", "hball")
        m.rod("move", (q * (x0 + x1) / 2, y + 0.4 * k, (z + end) / 2), (q * x0 * 1.1, top, t.tail - 2.0 * k), 0.42 * k, STEEL, "lift_rod", square=False)
        m.rod("trim", (q * x0 * 1.1, top + 0.2, t.tail - 1.8 * k), (q * x0 * 0.9, top - 0.6 * k, t.z + 1.0), (0.7 * k, 0.4 * k), CAST, "rocker_arm")
        m.rod("move", (q * 1.6 * k, y - 0.2, z + 0.6), (q * (x1 - 0.8 * k), y - 0.1, end - 3.0 * k), 0.14 * k, M.chrome, "check_chain")
    m.rod("move", (0, top - 1.6 * k, t.tail - 0.4), (0, y + 8.6 * k, end), 0.5 * k, STEEL, "top_link", square=False)
    m.rod("move", (0, top - 1.0 * k + 0.2, t.tail + 2.4 * k), (0, y + 8.0 * k, end - 2.2 * k), 0.85 * k, YELLOW, "top_link", square=False)
    if quick:
        for q in (-1, 1):
            m.box("move_paint", q * x1 - 0.8 * k, y - 0.8 * k, end + 0.2, q * x1 + 0.8 * k, y + 8.4 * k, end + 1.6 * k, EDGED, name="quick_frame")
            m.box("move", q * x1 - 0.5 * k, y - 0.6 * k, end + 1.6 * k, q * x1 + 0.5 * k, y + 0.2 * k, end + 2.8 * k, STEEL, name="quick_hook")
            m.rod("move", (q * x1, y + 1.4 * k, end + 0.6), (q * (x1 + 1.8 * k), y + 2.0 * k, end + 0.2), 0.2 * k, RED, "release_lever")
        m.box("move_paint", -x1, y + 7.2 * k, end + 0.2, x1, y + 8.8 * k, end + 1.6 * k, EDGED, name="quick_frame")
        m.box("move", -0.7 * k, y + 8.4 * k, end + 0.4, 0.7 * k, y + 10.0 * k, end + 2.6 * k, STEEL, name="quick_hook")


def bar(m, t):
    k = kk(t)
    y = max(3.6, t.b.r - 5.2 * k)
    m.box("trim", -1.3 * k, y - 0.6 * k, t.z - 2.0 * k, 1.3 * k, y + 0.4 * k, t.tail + 4.6 * k, IRON, name="drawbar")
    m.box("trim", -2.6 * k, y - 0.4 * k, t.tail - 3.0 * k, 2.6 * k, y + 1.4 * k, t.tail - 1.8 * k, CAST, name="drawbar_hanger")
    rails(m, "trim", (2.2 * k, y + 1.0, t.tail - 2.4 * k), (2.6 * k, t.b.r, t.tail - 1.6 * k), (0.4 * k, 0.6 * k), CAST, "drawbar_hanger")
    P.tube(m, "trim", (0, y - 1.2 * k, t.tail + 3.6 * k), (0, y + 1.8 * k, t.tail + 3.6 * k), 0.4 * k, STEEL, 8, "hitch_pin")
    m.ring("trim", (0, y + 2.1 * k, t.tail + 3.6 * k), 0.35 * k, 0.6 * k, 0.12, 8, STEEL, 0, "hitch_pin")


def hitch_drawbar(m, t):
    """A bar, a hole and a pin."""
    bar(m, t)


def hitch_three_point(m, t):
    bar(m, t)
    three_point(m, t)


def hitch_quick(m, t):
    """A frame on the arms with three hooks: back up, lift, and go."""
    bar(m, t)
    three_point(m, t, True)


# ---------------------------------------------------------------- mowing decks, between the axles

def deck_spot(t):
    k = kk(t)
    zf, zb = t.a + t.f.r, t.z - t.b.r  # between the wheels
    mid = (zf + zb) / 2 if zb - zf > 3 else (t.a + t.z) / 2
    return k, mid


def hangers(m, t, y, z0, z1, w):
    k = kk(t)
    top = t.eng[0] - 1.2 * k if not t.garden else t.floor - 0.6
    for q in (-1, 1):
        for z in (z0, z1):
            m.rod("move", (q * w, y, z), (q * w * 0.72, top, z), 0.24 * k, STEEL, "deck_link")


def shell_deck(m, t, W, spindles, side, rollers=False):
    """A pan with a hump over each blade. `side` is where it throws the grass: 1 out of the right, 0 behind."""
    k, mid = deck_spot(t)
    R = W / spindles * 1.02
    d = min(R, 5.6 * k)
    y0, y1 = 1.5 * k, 4.2 * k
    xs = [(i - (spindles - 1) / 2) * 2 * W / spindles for i in range(spindles)]
    zs = [mid + (0.9 * k if i % 2 else -0.6 * k) for i in range(spindles)]
    n = 10
    for x, z in zip(xs, zs):
        ring = [(x + R * math.sin(2 * math.pi * (i + 0.5) / n), z + d * math.cos(2 * math.pi * (i + 0.5) / n)) for i in range(n)]
        m.panel("move_paint", [(a, y1, b) for a, b in ring], PAINT, out=(0, 1, 0), name="deck_top")
        for (xa, za), (xb, zb) in zip(ring, ring[1:] + ring[:1]):
            m.surface("move_paint", [(xa, y1, za), (xb, y1, zb), (xb, y0, zb), (xa, y0, za)], PAINT, out=((xa + xb) / 2 - x, 0, (za + zb) / 2 - z), name="deck_side", back=M.dark_paint)
        P.tube(m, "move", (x, y1, z), (x, y1 + 0.8 * k, z), 1.5 * k, CAST, 10, "spindle", "spindle")
        P.tube(m, "move", (x, y1 + 0.8 * k, z), (x, y1 + 1.4 * k, z), 1.9 * k, STEEL, 12, "deck_pulley", "dkp")
        m.box("move", x - R * 0.9, y0 + 0.5 * k, z - 0.5 * k, x + R * 0.9, y0 + 0.75 * k, z + 0.5 * k, STEEL, rot=(0, 24 + x * 3, 0), name="mower_blade")
    m.box("move_paint", -W + 0.6, y1 - 0.7, mid - 1.8 * k, W - 0.6, y1 + 0.2, mid + 1.8 * k, EDGED, name="deck_spine")
    for (xa, za), (xb, zb) in zip(zip(xs, zs), list(zip(xs, zs))[1:]):
        for s in (-1, 1):
            m.rod("move", (xa, y1 + 1.1 * k, za + s * 1.8 * k), (xb, y1 + 1.1 * k, zb + s * 1.8 * k), (0.2, 0.34 * k), M.rubber, "deck_belt")
    if side:
        m.panel("move", [(W * 0.98, y1, mid - d * 0.6), (W * 0.98, y1, mid + d * 0.6), (W + 3.4 * k, y0 + 1.4 * k, mid + d * 0.8), (W + 3.4 * k, y0 + 1.4 * k, mid - d * 0.5)], BLACK, out=(0.3, 1, 0), name="discharge_chute", back=BLACK)
    else:
        m.box("move", -W * 0.5, y0, mid + d - 0.4, W * 0.5, y1 - 0.6, mid + d + 0.6, M.rubber, name="deck_flap")
    for q in (-1, 1):  # little wheels that keep it off the roots
        x = q * (W - 0.4)
        m.rod("move", (x, y1, mid - d * 0.9), (x, 1.5 * k, mid - d - 0.8 * k), 0.3 * k, IRON, "gauge_arm")
        P.tube(m, "move", (x - 0.5 * k, 1.2 * k, mid - d - 0.8 * k), (x + 0.5 * k, 1.2 * k, mid - d - 0.8 * k), 1.2 * k, M.rubber, 10, "gauge_wheel", "gauge")
    if rollers:
        P.tube(m, "move", (-W + 0.4, 1.4 * k, mid + d + 2.2 * k), (W - 0.4, 1.4 * k, mid + d + 2.2 * k), 1.4 * k, M.on(M.flat((60, 62, 68), 0.06), M.slats((70, 72, 78), (46, 48, 52), 3.0, 0.6, vertical=True)), 12, "striping_roller")
        rails(m, "move", (W - 0.8, y1 - 0.4, mid + d * 0.6), (W - 0.8, 1.6 * k, mid + d + 2.2 * k), 0.34 * k, IRON, "roller_arm")
    hangers(m, t, y1, mid - d * 0.7, mid + d * 0.7, W * 0.62)


def reach(t, blocks):
    """Half the width of a deck that cuts `blocks` wide, that still fits behind the wheels' tracks."""
    return blocks * 8.0 - 0.6


def deck_side(m, t):
    """Two blades, and a chute out of the right."""
    shell_deck(m, t, reach(t, 1.6 if t.garden else 2.0), 2, 1)


def deck_stripe(m, t):
    """Three blades and a roller behind, that lays the grass over in stripes."""
    shell_deck(m, t, reach(t, 1.7 if t.garden else 2.4), 3, 0, True)


def deck_mulch(m, t):
    """Deep, shut all round, and hard on leaves: what goes in comes out too small to rake."""
    shell_deck(m, t, reach(t, 1.6 if t.garden else 2.0), 2, 0)
    k, mid = deck_spot(t)
    m.box("move", -reach(t, 1.6 if t.garden else 2.0) * 0.5, 5.0 * k, mid - 0.4 * k, reach(t, 1.6 if t.garden else 2.0) * 0.5, 5.6 * k, mid + 0.4 * k, M.hazard(), name="deck_warning")


# ---------------------------------------------------------------- bins for the clippings, behind the seat

def bagger_twin(m, t):
    """Two cloth bags in a frame, and a fat hose from the deck."""
    k = kk(t)
    z0, z1 = t.back + 0.4, t.back + 8.6 * k
    y0, y1 = t.b.r + 1.6 * k, t.b.r + 12.0 * k
    bag = M.on(M.cloth((52, 54, 60)), M.mesh((40, 42, 48), (76, 78, 86), 0.5))
    for q in (-1, 1):
        m.box("trim", q * 0.4, y0, z0 + 0.3, q * 6.4 * k, y1, z1, bag, name="grass_bag", split=16)
        m.box("body", q * 0.2, y1, z0, q * 6.8 * k, y1 + 0.7 * k, z1 + 0.3, EDGED, name="bag_lid")
        m.rod("body", (q * 2.6 * k, t.b.r + 0.6, t.tail - 1.0), (q * 3.0 * k, y0 - 0.3, z1 - 1.0), 0.5 * k, EDGED, "bagger_frame")
    pipe(m, "trim", [(4.0 * k, y1 - 1.4 * k, z0 + 1.0), (t.C + 1.0, y1 - 1.0 * k, z0 - 2.0), (t.tr + t.b.w * 0.6, t.b.r + 2.0, t.z - t.b.r * 0.9), (reach(t, 1.6 if t.garden else 2.0) + 0.6, 4.0 * k, deck_spot(t)[1])], 1.2 * k, M.on(BLACK, M.slats((58, 60, 64), (30, 31, 34), 0.75, 0.4, vertical=True)), "bagger_hose")


def bagger_hopper(m, t):
    """A steel bin that tips."""
    k = kk(t)
    z0, z1 = t.back + 0.6, t.back + 10.0 * k
    y0, y1 = t.b.r + 0.6 * k, t.b.r + 12.4 * k
    w = min(t.tr + 0.6, 8.6 * k)
    for q in (-1, 1):
        m.panel("body", [(q * w, y0 + 2.0 * k, z0), (q * w, y0, z1 - 2.0), (q * w, y1 - 3.0 * k, z1), (q * w, y1, z0 + 1.0)], PAINT, out=(q, 0, 0), name="hopper_side")
    m.surface("body", [(-w, y0 + 2.0 * k, z0), (w, y0 + 2.0 * k, z0), (w, y1, z0 + 1.0), (-w, y1, z0 + 1.0)], PAINT, out=(0, 0, -1), name="hopper")
    m.surface("body", [(-w, y0, z1 - 2.0), (w, y0, z1 - 2.0), (w, y1 - 3.0 * k, z1), (-w, y1 - 3.0 * k, z1)], PAINT, out=(0, 0, 1), name="hopper")
    m.surface("trim", [(-w, y1, z0 + 1.0), (w, y1, z0 + 1.0), (w, y1 - 3.0 * k, z1), (-w, y1 - 3.0 * k, z1)], NET, out=(0, 1, 0.2), name="hopper_mesh")
    m.surface("body", [(-w, y0 + 2.0 * k, z0), (w, y0 + 2.0 * k, z0), (w, y0, z1 - 2.0), (-w, y0, z1 - 2.0)], PAINT, out=(0, -1, 0), name="hopper")
    rails(m, "trim", (3.0 * k, t.b.r + 1.0, t.tail - 1.0), (w * 0.8, y0 + 2.0 * k, z0 + 1.0), 0.6 * k, IRON, "hopper_arm")
    pipe(m, "trim", [(w * 0.7, y1 - 2.0 * k, z0 + 1.0), (t.tr + t.b.w * 0.6, t.b.r + 3.0, t.z - t.b.r * 0.8), (reach(t, 1.6 if t.garden else 2.0) + 0.6, 4.0 * k, deck_spot(t)[1])], 1.1 * k, BLACK, "bagger_hose")


# ---------------------------------------------------------------- in front: zero is the frame's own; on `move` is what's lifted

def front_frame(m, t):
    """Arms from under the frame, out past the front wheels."""
    k = kk(t)
    y, z = t.eng[0] - 1.0 * k, t.nose
    rails(m, "trim", (2.8 * k, y, z + 5.0 * k), (2.8 * k, y - 0.6 * k, z - 1.0 * k), (0.7 * k, 0.9 * k), IRON, "front_mount")
    m.box("trim", -3.8 * k, y - 1.8 * k, z - 1.8 * k, 3.8 * k, y + 0.6 * k, z - 0.8 * k, IRON, name="front_mount")
    return k, y, t.end - 1.0


def blade(m, t):
    """A blade across the front, for snow and for gravel that's wandered."""
    import custom_addons as A
    k, y, z = front_frame(m, t)
    W = 24.0 - 0.8 if not t.garden else 15.4
    h = 8.6 * k if not t.garden else 6.4
    rails(m, "move", (2.6 * k, y - 0.8 * k, t.nose - 1.0), (3.4 * k, 3.6 * k, z - 3.0), (0.6 * k, 0.8 * k), IRON, "blade_arm")
    m.box("move", -4.2 * k, 2.6 * k, z - 3.8, 4.2 * k, 4.6 * k, z - 2.8, IRON, name="blade_pivot")
    xs = [(x, z - 5.4 + x * 0.10, 1.0) for x in np.linspace(-W, W, 5)]
    A.blade(m, xs, A.curve(h, 2.0, 5), PAINT)
    rails(m, "move", (1.6 * k, y + 0.2, t.nose - 1.2), (2.4 * k, 5.0 * k, z - 3.0), 0.5 * k, STEEL, "blade_ram", square=False)


def blower(m, t):
    """An auger that eats a drift, and a chute that throws it over the hedge."""
    k, y, z = front_frame(m, t)
    W = (21.6 if not t.garden else 14.6)
    h, d = 8.8 * k, 5.4 * k
    z1 = z - 1.6
    z0 = z1 - d
    rails(m, "move", (2.6 * k, y - 0.8 * k, t.nose - 1.0), (3.4 * k, 3.6 * k, z1), (0.6 * k, 0.8 * k), IRON, "blower_arm")
    prof = [(0.4, z0 + 0.6), (0.4, z1 - 1.4), (2.6 * k, z1), (h - 1.4, z1), (h, z1 - 1.6), (h, z0 + 1.4)]
    for (ya, za), (yb, zb) in zip(prof, prof[1:]):
        m.surface("move_paint", [(-W, ya, za), (W, ya, za), (W, yb, zb), (-W, yb, zb)], PAINT, out=(0, (ya + yb) / 2 - h / 2, (za + zb) / 2 - (z0 + z1) / 2), name="blower_box", back=M.dark_paint)
    for q in (-1, 1):
        m.panel("move_paint", [(q * W, a, b) for a, b in prof], PAINT, out=(q, 0, 0), name="blower_end", back=M.dark_paint)
        m.box("move", q * W - 0.5, 0.0, z0 + 0.4, q * W + 0.5, 0.9, z1 - 0.8, STEEL, name="blower_shoe")
    P.tube(m, "move", (-W + 0.4, h * 0.46, z0 + 2.4 * k), (W - 0.4, h * 0.46, z0 + 2.4 * k), 0.7 * k, IRON, 8, "blower_shaft")
    n = 14 if not t.garden else 10
    for i in range(n):  # a ribbon round the shaft, wound the other way on each side
        x = -W + 1.0 + (2 * W - 2.0) * (i + 0.5) / n
        s = 1 if x < 0 else -1
        m.box("move", x - 0.2, h * 0.46 - 2.9 * k, z0 + 2.4 * k - 0.7 * k, x + 0.2, h * 0.46 + 2.9 * k, z0 + 2.4 * k + 0.7 * k, RED, rot=(i * 47, s * 18, 0), name="blower_ribbon", share="ribbon%d" % s)
    P.tube(m, "move_paint", (0, h - 0.4, z1 - 2.4 * k), (0, h + 3.0 * k, z1 - 2.4 * k), 1.9 * k, EDGED, 12, "blower_chute")
    pts = [(h + 2.8 * k, z1 - 2.4 * k, 1.8), (h + 6.6 * k, z1 - 3.0 * k, 1.7), (h + 9.4 * k, z1 - 5.2 * k, 1.5)]
    for (ya, za, wa), (yb, zb, wb) in zip(pts, pts[1:]):
        m.surface("move_paint", [(-wa * k, ya, za + 1.4 * k), (wa * k, ya, za + 1.4 * k), (wb * k, yb, zb + 1.2 * k), (-wb * k, yb, zb + 1.2 * k)], PAINT, out=(0, 0.4, 1), name="blower_spout", back=M.dark_paint)
        for q in (-1, 1):
            m.surface("move_paint", [(q * wa * k, ya, za + 1.4 * k), (q * wa * k, ya, za - 1.0 * k), (q * wb * k, yb, zb - 1.0 * k), (q * wb * k, yb, zb + 1.2 * k)], PAINT, out=(q, 0, 0), name="blower_spout", back=M.dark_paint)
    m.box("move", -W + 0.6, h + 0.05, z1 - 1.4, -W + 6.6, h + 0.2, z1 - 0.4, M.hazard(), name="blower_warning")


def loader_pivot(t):
    """Where a loader's arms turn: (y, z). The game lifts everything on `move` about it."""
    k = kk(t)
    return t.yc - 1.0 * k, t.cowl - 1.0 * k


def loader(m, t):
    """Two long arms off a mast by the cab, a bucket on the end of them, and a spear for bales folded on its back."""
    k = kk(t)
    y, z = loader_pivot(t)
    x = t.H + 1.7 * k
    front = t.end - 1.6
    knee = (y - 0.6 * k, t.nose + 2.0 * k)
    foot = (4.4 * k, front)
    for q in (-1, 1):
        m.box("trim", q * x - 0.9 * k, t.eng[0] - 1.0 * k, z - 2.2 * k, q * x + 0.9 * k, y + 1.2 * k, z + 1.4 * k, IRON, name="loader_mast")
        m.box("trim", q * t.H * 0.5, t.eng[0] - 1.0 * k, z - 1.6 * k, q * x, t.eng[0] + 0.8 * k, z + 0.8 * k, IRON, name="loader_mount")
        m.rod("move_paint", (q * x, y, z), (q * x, *knee), (0.95 * k, 0.6 * k), EDGED, "loader_arm")
        m.rod("move_paint", (q * x, *knee), (q * x, *foot), (0.9 * k, 0.6 * k), EDGED, "loader_arm")
        m.box("move_paint", q * x - 0.75 * k, knee[0] - 1.2 * k, knee[1] - 1.2 * k, q * x + 0.75 * k, knee[0] + 0.9 * k, knee[1] + 1.2 * k, EDGED, name="loader_knee")
        m.rod("move", (q * x, t.eng[0] + 1.0 * k, z - 1.0 * k), (q * x, (y + knee[0]) / 2 - 1.0 * k, (z + knee[1]) / 2), 0.55 * k, STEEL, "loader_ram", square=False)
        m.rod("move", (q * x, knee[0] + 0.4 * k, knee[1] - 1.4 * k), (q * x, foot[0] + 3.4 * k, foot[1] - 0.8 * k), 0.4 * k, STEEL, "bucket_ram", square=False)
    P.tube(m, "move", (-x, foot[0] + 2.4 * k, foot[1] + 2.4 * k), (x, foot[0] + 2.4 * k, foot[1] + 2.4 * k), 0.7 * k, IRON, 10, "loader_cross")
    W, h, d = (15.0 if not t.garden else 9.6), 7.6 * k, 8.0 * k
    zb = front - 1.0  # (it turns on the arms' ends, which client/farm/LoaderLoad and FarmLeaves work out again)
    prof = [(h, zb - 0.8 * k), (h * 0.5, zb), (1.0, zb - 1.0 * k), (0.3, zb - 2.6 * k), (0.3, zb - d)]
    for (ya, za), (yb, zc) in zip(prof, prof[1:]):
        m.surface("tip_paint", [(-W, ya, za), (W, ya, za), (W, yb, zc), (-W, yb, zc)], PAINT, out=(0, (ya + yb) / 2 - h * 0.55, (za + zc) / 2 - zb + d * 0.6), name="bucket", back=WORN)
    for q in (-1, 1):
        m.panel("tip_paint", [(q * W, a, b) for a, b in prof] + [(q * W, h * 0.55, zb - d * 0.72)], PAINT, out=(q, 0, 0), name="bucket_end", back=WORN)
    m.box("tip_trim", -W - 0.2, 0.0, zb - d - 0.6, W + 0.2, 0.5, zb - d + 0.8, STEEL, name="bucket_edge", split=16)
    for sx in (-W * 0.42, W * 0.42):  # the spears, folded up behind the lip
        m.rod("tip_trim", (sx, h - 0.4, zb - 0.2), (sx, h + 7.4 * k, zb - 0.6), 0.34 * k, M.steel, "bale_spear", square=False)


# ---------------------------------------------------------------- a combine's heads

HEAD_Z = -32.4


def head(m, W, y1, deep, mat=PAINT):
    """The back and floor of one, W half wide: a trough that feeds the throat in the middle."""
    z1, z0 = HEAD_Z, HEAD_Z - deep
    m.surface("move_paint", [(-W, 2.0, z1), (W, 2.0, z1), (W, y1, z1), (-W, y1, z1)], mat, out=(0, 0, 1), name="header_back", back=M.dark_paint)
    m.box("move_paint", -W, y1 - 0.6, z1 - 0.8, W, y1 + 0.8, z1 + 0.6, EDGED, name="header_beam", split=16)
    m.surface("move", [(-W, 2.0, z1), (W, 2.0, z1), (W, 0.8, z0), (-W, 0.8, z0)], WORN, out=(0, 1, 0), name="header_floor", back=IRON)
    m.box("move", -7.4, 2.4, z1 + 0.0, 7.4, 13.2, z1 + 0.9, IRON, name="header_mount")
    return z0, z1


def ends(m, W, z0, z1, h, nose):
    for q in (-1, 1):
        m.panel("move_paint", [(q * W, 0.8, z1), (q * W, h, z1), (q * W, h * 0.72, z0 + 1.0), (q * W, 2.6, z0 - nose), (q * W, 0.6, z0 - nose)], PAINT, out=(q, 0, 0), name="header_end", back=PAINT)
        m.box("move", q * W - 0.7, 0.2, z0 - nose - 1.6, q * W + 0.7, 2.4, z0 - nose + 2.0, YELLOW, name="crop_divider")


def feed(m, W, y, z, r):
    P.tube(m, "move", (-W, y, z), (W, y, z), r, SATIN, 12, "header_auger")
    n = 2 * round(W / 3.0)
    for i in range(n):
        x = -W + (2 * W) * (i + 0.5) / n
        s = 1 if x < 0 else -1
        m.box("move", x - 0.16, y - r - 1.0, z - 1.0, x + 0.16, y + r + 1.0, z + 1.0, STEEL, rot=(i * 53, s * 16, 0), name="auger_flight", share="flight%d" % s)


REEL = (12.0, HEAD_Z - 9.0, 6.6)  # a grain head's reel: its axle (y, z) and how big it is. It turns, on `leaf_` bones, about this


def header_grain(m, t, blocks=5):
    """A knife along the ground, and a reel that lays the crop down over it."""
    W = blocks * 8.0 - 0.6
    z0, z1 = head(m, W, 11.0, 8.4)
    ends(m, W, z0, z1, 12.0, 3.0)
    feed(m, W - 0.6, 4.6, z1 - 3.4, 1.6)
    m.box("move", -W, 0.5, z0 - 0.6, W, 0.9, z0 + 0.4, STEEL, name="knife_bar", split=16)
    n = round(W / 1.3)
    for i in range(n):
        x = -W + 0.7 + (2 * W - 1.4) * i / (n - 1)
        m.box("move", x - 0.26, 0.5, z0 - 2.0, x + 0.26, 1.0, z0 - 0.5, SATIN, name="knife_guard", share="kguard")
    y, z, r = REEL
    P.tube(m, "tip_trim", (-W + 1.0, y, z), (W - 1.0, y, z), 0.7, IRON, 8, "reel_shaft")
    for i in range(6):
        u = 2 * math.pi * i / 6
        yy, zz = y + r * math.cos(u), z + r * math.sin(u)
        m.rod("tip_trim", (-W + 1.2, yy, zz), (W - 1.2, yy, zz), 0.36, YELLOW, "reel_bat")
        for x in np.linspace(-W + 2.0, W - 2.0, 5):
            m.rod("tip_trim", (x, y, z), (x, yy, zz), (0.2, 0.32), YELLOW, "reel_arm")
        for x in np.arange(-W + 2.4, W - 2.0, 3.2):
            m.rod("tip_trim", (x, yy, zz), (x, yy - 1.8, zz + 0.5), 0.12, SATIN, "reel_tine", share="rtine")
    for q in (-1, 1):
        m.rod("move", (q * (W - 0.3), 11.0, z1), (q * (W - 0.3), y, z), (0.6, 0.4), IRON, "reel_support")


def header_corn(m, t, rows=5):
    """Snouts like a row of canoes: each gap takes one row, and strips it."""
    W = rows * 8.0 - 0.6
    z0, z1 = head(m, W, 10.0, 6.0)
    feed(m, W - 0.6, 4.6, z1 - 3.2, 1.6)
    pitch = 2 * W / rows
    for i in range(rows + 1):
        x = -W + i * pitch
        w = 2.5 if 0 < i < rows else 1.6
        cx = x if 0 < i < rows else x + (1.0 if i == 0 else -1.0)
        prof = [(z1 - 5.0, 8.4, w), (z1 - 12.0, 7.4, w), (z1 - 18.0, 4.4, w * 0.66), (z1 - 23.0, 1.0, 0.3)]
        for (za, ya, wa), (zb, yb, wb) in zip(prof, prof[1:]):
            for q in (-1, 1):
                m.surface("move_paint", [(cx, ya, za), (cx + q * wa, ya - 3.0, za), (cx + q * wb, max(0.5, yb - 2.4), zb), (cx, yb, zb)], PAINT, out=(q, 0.8, 0), name="snout")
                m.surface("move_paint", [(cx + q * wa, ya - 3.0, za), (cx + q * wa * 0.9, 1.0, za), (cx + q * wb * 0.9, 0.6, zb), (cx + q * wb, max(0.6, yb - 2.4), zb)], PAINT, out=(q, 0, 0), name="snout")
        if i < rows:  # the rollers that pull the stalks down, and chains that carry the ears
            mid = x + pitch / 2
            for q in (-1, 1):
                m.rod("move", (mid + q * 0.7, 2.0, z1 - 5.0), (mid + q * 0.7, 1.2, z1 - 16.0), 0.5, SATIN, "snap_roll")
                m.rod("move", (mid + q * 1.5, 4.0, z1 - 4.6), (mid + q * 1.5, 2.2, z1 - 16.0), (0.24, 0.4), IRON, "gather_chain")


def header_vine(m, t, blocks=5):
    """For pumpkins and melons: soft paddles that roll them in, and leave the vine to grow another."""
    W = blocks * 8.0 - 0.6
    z0, z1 = head(m, W, 12.0, 8.0)
    ends(m, W, z0, z1, 13.0, 1.6)
    m.box("move", -W + 0.6, 2.0, z1 - 6.6, W - 0.6, 2.6, z1 - 0.6, M.on(M.rubber, M.slats((50, 51, 55), (24, 24, 26), 2.0, 0.6, vertical=True)), name="pickup_belt", split=16)
    y, z, r = REEL[0] - 3.0, REEL[1] + 1.0, 5.0
    P.tube(m, "tip_trim", (-W + 1.0, y, z), (W - 1.0, y, z), 1.1, IRON, 10, "paddle_shaft")
    for i in range(5):
        u = 360.0 * i / 5
        with m.placed((u, 0, 0), (0, y, z)):
            m.box("tip_trim", -W + 1.2, y + 0.8, z - 0.24, W - 1.2, y + r + 1.4, z + 0.24, M.flat((206, 96, 40), 0.06), name="paddle", split=16)
    for q in (-1, 1):
        m.rod("move", (q * (W - 0.3), 12.0, z1), (q * (W - 0.3), y, z), (0.6, 0.4), IRON, "reel_support")
