"""What makes a truck a workshop on wheels: the bodies it's built on, with lockers that open; cranes, and the legs that hold the truck
still under them; drawers full of parts; benches that fold down off the tail; what makes the air, the power and the sparks; fuel and
oil on reels; and lights to work by.

Zero is where each is bolted on: see `places`, and com.reiko.cars.custom.ServiceLeaves, which moves them and has to know the numbers in
capitals here. A body's made for each truck's rear; its deck is just over the wheels, and the boxes down its sides are seven high on it
whatever the truck (`spots`). A crane's made lying along the box, its hook at the cab:
  move         turns with it                                 leaf   goes up and down, on that
  tip          comes out of the boom, or folds against it    and `<crane>_ext` has what comes out of that, on its leaf and tip"""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_addons import CABLE
from custom_cabin import LINING
from custom_emergency import ALU, BLACK, GREY, RED, TREAD, TRUCKS, WHITE, YELLOW, Truck, lamp, side_lamp, whip
from custom_rear import span

ORANGE = M.flat((228, 104, 28), 0.05)
BLUE = M.flat((36, 92, 176), 0.05)
GREEN = M.flat((52, 128, 66), 0.05)
CAST = M.flat((64, 66, 72), 0.09)
SHUTTER = M.slats((206, 209, 215), (150, 153, 160), 0.75, 0.25)
FLOOD = M.on(M.lens((238, 242, 250), ribs=0.0, core=(255, 255, 255)), M.dots((255, 255, 255), [((i + 0.5) / 4, (j + 0.5) / 2) for i in range(4) for j in range(2)], 0.34))
MAPLE = M.planks((186, 142, 90), 1.6)
HOSE = {"red": M.flat((196, 44, 38), 0.05), "black": M.flat((40, 41, 45), 0.06), "yellow": M.flat((236, 184, 40), 0.05), "blue": M.flat((44, 104, 196), 0.05)}
COLORS = [M.flat(c, 0.04) for c in ((206, 52, 44), (44, 104, 190), (238, 186, 42), (58, 142, 74), (226, 112, 34), (120, 124, 132))]

TALL = 7.0  # how high the boxes stand over the deck, for each `k`


class Spots:
    """Where things go on a service body."""

    def __init__(self, r):
        s = r.size
        self.k = k = s.W / 15
        self.W, self.z0, self.L = s.W + 0.2, r.sleeper + 1.6, r.len
        self.over = s.r + r.R + 0.7
        self.deck = round(self.over + 0.2, 2)
        self.top = round(self.deck + TALL * k, 2)
        self.xi = round(self.W - 5.0 * k, 2)
        self.low = s.sill + (0.6 if s.id != "h" else -3.0)
        self.box = self.W - 2.5 * k  # the middle of a box's top
        self.crane = self.L - 3.2 * k
        self.half = 6.4 * k  # half as wide as what hangs on the tail, between the lamps


# ---------------------------------------------------------------- bodies

def things(m, i, q, x0, x1, y, z0, z1, high):
    """What's on a locker's shelf: nobody's is empty."""
    a, c = sorted((q * x0, q * x1))
    n = max(1, int((z1 - z0) / 2.0))
    step = (z1 - z0) / n
    what = i % 5
    if what == 0:  # bins, with their mouths out
        for j in range(n):
            z = z0 + step * j + 0.12
            mat = COLORS[(i + j) % 5]
            h = min(high - 0.3, 1.5)
            m.box("trim", a, y, z, c, y + h, z + step - 0.24, mat, name="bin")
            o, e = span(q, x1 - 0.05, x1 + 0.05)
            m.box("trim", o, y + h * 0.35, z + 0.2, e, y + h - 0.15, z + step - 0.44, M.void, name="bin_mouth", share="binm")
    elif what == 1:  # a toolbox
        h = min(high - 0.6, 2.0)
        m.box("trim", a, y, z0 + 0.4, c, y + h, z1 - 0.4, RED, name="toolbox")
        o, e = span(q, x1, x1 + 0.12)
        for z in (z0 + 0.4 + (z1 - z0) * 0.25, z1 - 0.4 - (z1 - z0) * 0.25):
            m.box("trim", o, y + h * 0.45, z - 0.25, e, y + h * 0.75, z + 0.25, M.chrome, name="toolbox_catch", share="catch")
        m.rod("trim", ((a + c) / 2, y + h + 0.25, z0 + 1.2), ((a + c) / 2, y + h + 0.25, z1 - 1.2), 0.16, BLACK, "toolbox_handle")
    elif what == 2:  # cans of oil
        r = min(0.75, step * 0.42)
        for j in range(n):
            z = z0 + step * (j + 0.5)
            P.tube(m, "trim", (q * (x1 - r - 0.1), y, z), (q * (x1 - r - 0.1), y + min(high - 0.2, 1.7), z), r, COLORS[(i + 2 * j) % 6], 8, "oil_can")
    elif what == 3:  # a coil of hose, on a hook
        r = min(high * 0.46, (z1 - z0) * 0.36, 1.8)
        for d in (0.0, 0.5):
            m.ring("trim", (q * (x1 - 1.0 + d), y + r + 0.1, (z0 + z1) / 2), r * 0.62, r, 0.26, 12, HOSE["yellow" if d else "red"], 0, "locker_hose")
    else:  # spanners, big to small, and a hammer
        o, e = span(q, x0 + 0.05, x0 + 0.3)
        m.box("trim", o, y + 0.2, z0 + 0.3, e, y + high - 0.2, z1 - 0.3, M.flat((58, 60, 66), 0.04), name="tool_board")
        k = max(3, int((z1 - z0 - 1.0) / 0.8))
        for j in range(k):
            z = z0 + 0.8 + (z1 - z0 - 1.6) * j / (k - 1)
            h = (high - 1.0) * (0.95 - 0.5 * j / (k - 1))
            o, e = span(q, x0 + 0.3, x0 + 0.5)
            m.box("trim", o, y + high - 0.5 - h, z - 0.16, e, y + high - 0.5, z + 0.16, M.chrome, name="board_spanner")


def lockers(t, holes, back):
    """The boxes' insides: `holes` are (z0, z1, y0, y1), the same both sides."""
    m, W = t.m, t.W
    for i, (z0, z1, y0, y1) in enumerate(holes):
        for q in (-1, 1):
            for pts, out in (([(q * back, y0, z0), (q * back, y1, z0), (q * back, y1, z1), (q * back, y0, z1)], (q, 0, 0)),
                             ([(q * back, y0, z0), (q * W, y0, z0), (q * W, y0, z1), (q * back, y0, z1)], (0, 1, 0)),
                             ([(q * back, y1, z0), (q * W, y1, z0), (q * W, y1, z1), (q * back, y1, z1)], (0, -1, 0)),
                             ([(q * back, y0, z0), (q * W, y0, z0), (q * W, y1, z0), (q * back, y1, z0)], (0, 0, 1)),
                             ([(q * back, y0, z1), (q * W, y0, z1), (q * W, y1, z1), (q * back, y1, z1)], (0, 0, -1))):
                m.panel("trim", pts, LINING, out=out, name="locker_inside")
            high = y1 - y0
            n = max(1, int(high / 3.4))
            for j in range(n):
                y = y0 + high * j / n
                if j:
                    a, c = span(q, back, W - 0.9)
                    m.box("trim", a, y - 0.2, z0, c, y, z1, M.steel, name="locker_shelf")
                things(m, i * 2 + j + (1 if q > 0 else 0) + (i > 1), q, back, W - 1.3, y, z0 + 0.15, z1 - 0.15, high / n - 0.3)


def service(m, r, shutters):
    """Lockers down both sides, a deck of tread plate between them just over the wheels, and a tail that things hang on. Everything
    that opens is hinged, or rolls up, along the one line under the tops of the boxes."""
    s, L = r.size, r.len
    p = Spots(r)
    t = Truck(m, r, p.W, p.z0)
    k, W, low, over, z0, xi, deck, top = p.k, p.W, p.low, p.over, p.z0, p.xi, p.deck, p.top
    lid = round(top - 0.7, 2)  # where every door's top edge is
    # where the lockers are: tall ones between the wheels, and low ones over them
    holes = []
    for a, c in t.runs(z0 + 0.3, L - 3.6):
        holes += [(a, c, low + 0.7, lid)]
    a0, a1 = max(z0 + 0.4, r.axles[0] - r.R - 0.4), min(L - 3.7, r.axles[-1] + r.R + 0.4)
    n = max(1, round((a1 - a0) / 9.0))
    holes += [(a0 + (a1 - a0) * i / n, a0 + (a1 - a0) * (i + 1) / n, over + 0.5, lid) for i in range(n)]
    wide = []
    for a, c, y0, y1 in holes:  # (a long one's two)
        n = max(1, round((c - a) / 10.0)) if y0 < over else 1
        wide += [(a + (c - a) * i / n + 0.3, a + (c - a) * (i + 1) / n - 0.3, y0, y1) for i in range(n)]
    keep = lambda F: np.all([np.hypot(F.y - s.r, F.z - a) > r.R for a in r.axles] + [(F.z < a) | (F.z > c) | (F.y < y0) | (F.y > y1) for a, c, y0, y1 in wide], axis=0)
    n = max(1, math.ceil((L - z0) / 16 - 1e-6))
    for i in range(n):
        a, c = z0 + (L - z0) * i / n, z0 + (L - z0) * (i + 1) / n
        for q in (-1, 1):
            m.panel("body", [(q * W, low, a), (q * W, top, a), (q * W, top, c), (q * W, low, c)], M.paint, out=(q, 0, 0), cut=keep, back=LINING, name="side")
    t.arches(M.black)
    lockers(t, wide, xi + 0.3)
    for a, c, y0, y1 in wide:
        for q in (-1, 1):
            x0, x1 = span(q, W - 0.1, W + 0.14)
            for box in ((y0 - 0.3, a - 0.3, y0, c + 0.3), (y1, a - 0.3, y1 + 0.3, c + 0.3), (y0, a - 0.3, y1, a), (y0, c, y1, c + 0.3)):
                m.box("trim", x0, box[0], box[1], x1, box[2], box[3], M.chrome, name="locker_frame", split=15)
            x0, x1 = span(q, W - 0.12, W + 0.1)
            if shutters:
                m.box("leaf_trim", x0, y0, a, x1, y1, c, SHUTTER, name="shutter", split=15)
                x0, x1 = span(q, W + 0.05, W + 0.36)
                m.box("leaf_trim", x0, y0 + 0.1, a + 0.3, x1, y0 + 0.55, c - 0.3, M.chrome, name="shutter_bar", split=15)
            else:
                m.box("leaf_paint", x0, y0, a, x1, y1, c, {"*": M.paint_edged, "east" if q < 0 else "west": LINING}, name="locker_door", split=15)
                x0, x1 = span(q, W + 0.05, W + 0.2)
                m.box("leaf_trim", x0, y0 + 0.6, (a + c) / 2 - 1.0, x1, y0 + 1.6, (a + c) / 2 + 1.0, BLACK, name="locker_pan", share="lpan")
                x0, x1 = span(q, W + 0.2, W + 0.42)
                m.box("leaf_trim", x0, y0 + 0.95, (a + c) / 2 - 0.8, x1, y0 + 1.25, (a + c) / 2 + 0.8, M.chrome, name="locker_handle", share="lhandle")
    # the deck, and the boxes' tops and insides
    t.flat(deck, z0, L, TREAD, w=xi + 0.1, name="deck")
    skin, bone = (TREAD, "trim") if shutters else (M.paint, "body")
    for q in (-1, 1):
        a, c = span(q, xi, W)
        for za, zc in ((z0, (z0 + L) / 2), ((z0 + L) / 2, L)):
            m.panel(bone, [(a, top, za), (c, top, za), (c, top, zc), (a, top, zc)], skin, out=(0, 1, 0), back=M.steel, name="box_top")
            m.panel("trim", [(q * xi, deck, za), (q * xi, top, za), (q * xi, top, zc), (q * xi, deck, zc)], TREAD, out=(-q, 0, 0), name="box_inner")
        for z, d in ((z0, -1), (L, 1)):
            m.panel("body", [(a, low, z), (c, low, z), (c, top, z), (a, top, z)], M.paint, out=(0, 0, d), back=M.steel, name="box_end")
        x0, x1 = span(q, W - 0.5, W + 0.16)  # a drip rail along the edge, in chrome on the good one
        m.box("trim", x0, top - 0.12, z0, x1, top + 0.22, L, M.chrome if shutters else BLACK, name="drip_rail", split=15)
        side_lamp(m, q, W, low + (0.9 if low + 3 < s.r else 0.5), L - 2.0, 1.1, 0.5)
        lamp(m, q * (W - 1.6 * k), top - 1.3, L + 0.02, 0.9 * k, 0.55, 1)
        # what the tail lamps are on
        a, c = span(q, r.t0 - 0.5, xi + 0.1)
        m.box("body", a, deck, L - 1.6, c, max(top, r.hi + 0.5), L - 0.03, M.paint_edged, name="lamp_post")
        for z in (z0 + 4.0, (z0 + L) / 2, L - 5.0):  # to tie things down by
            m.ring("trim", (q * (xi - 0.2), deck + 0.9, z), 0.35, 0.6, 0.12, 8, M.chrome, 0, "tie_ring", "tiering")
    # the end, for a bench to hang on, over a step
    m.box("trim", -xi, deck - 1.4, L - 0.6, xi, deck + 0.05, L, M.steel, name="deck_edge", split=15)
    m.box("body", -xi - 0.2, low + 1.6, L - 0.5, xi + 0.2, deck - 0.2, L - 0.05, M.paint, name="tail_panel", split=15)
    if shutters:
        w = p.half - 0.4
        m.panel("trim", [(-w, low + 2.2, L + 0.02), (w, low + 2.2, L + 0.02), (w, deck - 1.8, L + 0.02), (-w, deck - 1.8, L + 0.02)], TREAD, out=(0, 0, 1), name="tail_plate")
    # a rack behind the cab: bars over the window, and a mesh to see out through
    y1 = s.eave - 1.0
    for x in (-xi, xi):
        m.box("trim", x - 0.45, deck, z0 + 0.1, x + 0.45, y1, z0 + 0.9, BLACK, name="headboard", split=15)
    for y in (top + 0.4, y1 - 0.5):
        m.box("trim", -xi, y - 0.45, z0 + 0.1, xi, y + 0.45, z0 + 0.9, BLACK, name="headboard", split=15)
    m.panel("trim", [(-xi, top + 0.8, z0 + 0.5), (xi, top + 0.8, z0 + 0.5), (xi, y1 - 0.9, z0 + 0.5), (-xi, y1 - 0.9, z0 + 0.5)], M.mesh((0, 0, 0), (92, 95, 102), 1.5, cut=True), out=(0, 0, 1), name="headboard_mesh")
    t.frame_end(low + 1.6)


def rear_service(m, r):
    """Painted steel, with doors that lift up out of the way on both sides."""
    service(m, r, False)


def rear_rollup(m, r):
    """The good one: tread plate, chrome, and shutters that roll up into nothing."""
    service(m, r, True)


# ---------------------------------------------------------------- cranes: zero is on top of the right-hand box, near the tail

PIVOT = 7.6   # how high what it's hinged on is
REACHES = {"crane_davit": (15.0, 12.0, 12.0), "crane_electric": (16.0, 15.0, 15.0), "crane_telescopic": (17.0, 16.0, 32.0), "crane_knuckle": (16.0, 17.0, 34.0)}  # the boom, then how much further tip and ext go


def foot(m, r, h, mat):
    """What it stands on, bolted down."""
    P.tube(m, "trim", (0, 0, 0), (0, 0.5, 0), r + 0.9, CAST, 14, "crane_plate")
    for i in range(6):
        a = math.radians(60 * i + 30)
        P.tube(m, "trim", (math.cos(a) * (r + 0.45), 0.5, math.sin(a) * (r + 0.45)), (math.cos(a) * (r + 0.45), 0.8, math.sin(a) * (r + 0.45)), 0.24, M.steel, 6, "crane_bolt", "cbolt")
    P.tube(m, "trim", (0, 0.5, 0), (0, h, 0), r, mat, 14, "crane_post")


def boom(m, bone, z0, z1, w, h, mat, y=PIVOT, name="crane_boom"):
    """A square tube along the box, from `z0` (nearer the tail) to `z1`."""
    m.box(bone, -w, y - h, min(z0, z1), w, y + h, max(z0, z1), mat, name=name, split=15)


def nose(m, bone, z, w, h, y=PIVOT, mat=M.steel):
    """The wheel the rope goes over, at the end of the last piece."""
    for q in (-1, 1):
        a, c = span(q, 0.35, 0.65)
        m.box(bone, a, y - 0.6, z - 1.0, c, y + 0.7, z + 0.4, mat, name="sheave_cheek", share="scheek")
    P.tube(m, bone, (-0.35, y + 0.05, z - 0.4), (0.35, y + 0.05, z - 0.4), 0.8, BLACK, 10, "sheave", "sheave")


def ram(m, bone, a, b, r=0.55):
    a, b = np.array(a, float), np.array(b, float)
    P.tube(m, bone, a, a + (b - a) * 0.6, r, BLACK, 8, "crane_ram")
    P.tube(m, bone, a + (b - a) * 0.6, b, r * 0.62, M.chrome, 8, "crane_ram_rod")


def crane_davit(m):
    """A post, an arm and a handle, and a winch you wind yourself. It lifts an engine and it won't lift anything else."""
    L0, one, _ = REACHES["crane_davit"]
    foot(m, 1.5, 3.4, RED)
    m.box("move", -1.0, 3.4, -1.0, 1.0, PIVOT + 1.2, 1.0, RED, name="davit_mast")
    P.tube(m, "move", (-1.2, PIVOT, 0), (1.2, PIVOT, 0), 0.6, M.steel, 10, "crane_pin", "cpin")
    boom(m, "leaf_trim", 1.0, -L0, 0.75, 0.75, RED)
    for z in (-4, -7, -10, -13):
        P.roundel(m, "leaf_trim", (0.76, PIVOT, z), 0, 1, 0.24, M.void, "davit_hole", "dhole")
        P.roundel(m, "leaf_trim", (-0.76, PIVOT, z), 0, -1, 0.24, M.void, "davit_hole", "dholel")
    ram(m, "leaf_trim", (0, PIVOT - 3.2, -1.3), (0, PIVOT - 0.7, -6.4), 0.4)
    # the winch, on the mast, with its handle
    P.tube(m, "move", (-0.9, 5.2, 1.7), (0.9, 5.2, 1.7), 0.8, CABLE, 10, "davit_drum")
    for q in (-1, 1):
        P.tube(m, "move", (q * 0.9, 5.2, 1.7), (q * 1.15, 5.2, 1.7), 1.3, BLACK, 12, "davit_gear", "dgear")
    m.rod("move", (1.4, 5.2, 1.7), (1.4, 7.6, 2.6), 0.18, M.steel, "davit_crank")
    P.tube(m, "move", (1.4, 7.6, 2.6), (2.6, 7.6, 2.6), 0.32, OAK, 8, "davit_grip")
    boom(m, "tip_trim", -1.4, -L0 - 0.8, 0.52, 0.52, M.steel, name="crane_stage")


def crane_davit_ext(m):
    L0 = REACHES["crane_davit"][0]
    boom(m, "leaf_trim", -1.4, -L0 - 1.2, 0.34, 0.34, GREY, name="crane_stage")
    nose(m, "leaf_trim", -L0 - 1.6, 0.4, 0.4)


OAK = M.wood((168, 122, 72))


def crane_electric(m):
    """The sort every service truck has: an electric winch on the back of a square boom, and a box you hold in your hand."""
    L0, one, _ = REACHES["crane_electric"]
    foot(m, 1.9, 3.8, WHITE)
    P.tube(m, "move", (0, 3.8, 0), (0, 4.8, 0), 2.2, BLACK, 16, "crane_turntable")
    for q in (-1, 1):
        a, c = span(q, 1.15, 1.7)
        m.box("move", a, 4.8, -1.8, c, PIVOT + 1.0, 1.6, WHITE, name="crane_cheek", share="ccheek")
    P.tube(m, "move", (-1.95, PIVOT, 0), (1.95, PIVOT, 0), 0.7, M.chrome, 10, "crane_pin", "cpin2")
    ram(m, "leaf_trim", (0, PIVOT - 2.4, -1.6), (0, PIVOT - 1.0, -8.0))
    boom(m, "leaf_trim", 2.0, -L0, 1.1, 1.2, WHITE)
    m.box("leaf_trim", -1.12, PIVOT - 0.5, -L0 + 1.0, 1.12, PIVOT + 0.5, -3.0, M.hazard((240, 186, 34), (30, 30, 33), 2.0), name="crane_stripes", only=["east", "west"], split=15)
    # the winch: a motor one side, its gears the other
    P.tube(m, "leaf_trim", (-0.9, PIVOT + 2.0, 1.0), (0.9, PIVOT + 2.0, 1.0), 0.9, CABLE, 10, "crane_drum")
    P.tube(m, "leaf_trim", (0.9, PIVOT + 2.0, 1.0), (2.8, PIVOT + 2.0, 1.0), 0.8, BLACK, 10, "crane_motor")
    P.tube(m, "leaf_trim", (-1.9, PIVOT + 2.0, 1.0), (-0.9, PIVOT + 2.0, 1.0), 1.1, GREY, 10, "crane_gears")
    m.rod("leaf_trim", (0, PIVOT + 2.5, 0.2), (0, PIVOT + 1.45, -L0), 0.12, CABLE, "crane_rope")
    # the box with the buttons, on its hook
    m.box("trim", -2.6, 1.6, 0.6, -1.9, 4.0, 1.8, YELLOW, name="crane_pendant")
    for i, mat in enumerate((RED, GREEN)):
        m.box("trim", -2.75, 2.2 + i * 0.8, 0.95, -2.6, 2.7 + i * 0.8, 1.45, mat, name="crane_button", share="cbutton%d" % i)
    boom(m, "tip_trim", -1.4, -L0 - 0.6, 0.85, 0.92, M.chrome, name="crane_stage")


def crane_electric_ext(m):
    L0 = REACHES["crane_electric"][0]
    boom(m, "leaf_trim", -1.4, -L0 - 1.2, 0.62, 0.68, GREY, name="crane_stage")
    nose(m, "leaf_trim", -L0 - 1.6, 0.6, 0.6)


def crane_telescopic(m):
    """Six-sided, hydraulic, and as much of it again folded away inside itself, twice."""
    L0 = REACHES["crane_telescopic"][0]
    foot(m, 2.2, 3.6, M.paint)
    P.tube(m, "move", (0, 3.6, 0), (0, 4.8, 0), 2.6, BLACK, 18, "crane_turntable")
    for q in (-1, 1):
        a, c = span(q, 1.45, 2.05)
        m.box("move_paint", a, 4.8, -2.4, c, PIVOT + 1.2, 2.0, M.paint_edged, name="crane_cheek")
    P.tube(m, "move", (-2.3, PIVOT, 0), (2.3, PIVOT, 0), 0.8, M.chrome, 10, "crane_pin", "cpin3")
    m.box("move", -1.3, 5.0, 1.8, 1.3, PIVOT + 0.4, 2.8, GREY, name="crane_valves")
    for i in range(3):
        m.rod("move", (-0.8 + 0.8 * i, PIVOT + 0.4, 2.3), (-0.8 + 0.8 * i, PIVOT + 1.7, 2.7), 0.12, BLACK, "crane_lever", share="clever")
    for q in (-0.7, 0.7):
        ram(m, "leaf_trim", (q, PIVOT - 2.5, -1.8), (q, PIVOT - 1.2, -9.0), 0.5)
    six(m, "leaf_paint", 2.2, -L0, 1.35, 1.5, M.paint)
    m.box("leaf_trim", -1.42, PIVOT - 1.6, -L0 + 0.1, 1.42, PIVOT + 1.6, -L0 + 1.2, BLACK, name="boom_collar")
    P.tube(m, "leaf_trim", (-1.0, PIVOT + 2.3, 0.8), (1.0, PIVOT + 2.3, 0.8), 0.9, CABLE, 10, "crane_drum")
    for q in (-1, 1):
        P.tube(m, "leaf_trim", (q * 1.0, PIVOT + 2.3, 0.8), (q * 1.5, PIVOT + 2.3, 0.8), 1.3, BLACK, 12, "crane_flange", "cflange")
    m.rod("leaf_trim", (0, PIVOT + 3.0, 0.2), (0, PIVOT + 1.8, -L0), 0.12, CABLE, "crane_rope")
    six(m, "tip_trim", -1.4, -L0 - 0.6, 1.08, 1.2, WHITE)


def six(m, bone, z0, z1, w, h, mat, y=PIVOT):
    """A boom with six sides: square, with its bottom folded to a keel."""
    boom(m, bone, z0, z1, w, h * 0.62, mat, y + h * 0.38)
    n = max(1, math.ceil(abs(z1 - z0) / 16))
    for i in range(n):
        a, c = z0 + (z1 - z0) * i / n, z0 + (z1 - z0) * (i + 1) / n
        for q in (-1, 1):
            m.panel(bone, [(q * w, y - h * 0.24, a), (q * w * 0.45, y - h, a), (q * w * 0.45, y - h, c), (q * w, y - h * 0.24, c)], mat, out=(q, -1, 0), name="boom_keel")
        m.panel(bone, [(-w * 0.45, y - h, a), (w * 0.45, y - h, a), (w * 0.45, y - h, c), (-w * 0.45, y - h, c)], mat, out=(0, -1, 0), name="boom_keel")
    for z, d in ((z0, 1), (z1, -1)):
        m.panel(bone, [(-w, y - h * 0.24, z), (w, y - h * 0.24, z), (w * 0.45, y - h, z), (-w * 0.45, y - h, z)], mat, out=(0, 0, d), name="boom_keel")


def crane_telescopic_ext(m):
    L0 = REACHES["crane_telescopic"][0]
    six(m, "leaf_trim", -1.4, -L0 - 1.2, 0.84, 0.94, YELLOW)
    six(m, "tip_trim", -1.4, -L0 - 1.8, 0.62, 0.7, M.chrome)
    nose(m, "tip_trim", -L0 - 2.2, 0.6, 0.6)


JIB = 2.7   # how far over the boom the jib lies, folded


def crane_knuckle(m):
    """An arm with an elbow, folded up on itself: the sort that puts a pallet of bricks through an upstairs window, gently."""
    L0, one, _ = REACHES["crane_knuckle"]
    foot(m, 2.4, 3.4, BLACK)
    P.tube(m, "move", (0, 3.4, 0), (0, 4.8, 0), 2.8, M.steel, 18, "crane_turntable")
    m.box("move_paint", -1.7, 4.8, -1.7, 1.7, PIVOT - 1.1, 1.9, M.paint_edged, name="knuckle_post")
    for q in (-1, 1):
        a, c = span(q, 1.35, 1.95)
        m.box("move_paint", a, PIVOT - 1.6, -1.6, c, PIVOT + 1.1, 1.6, M.paint_edged, name="crane_cheek")
    P.tube(m, "move", (-2.2, PIVOT, 0), (2.2, PIVOT, 0), 0.85, M.chrome, 10, "crane_pin", "cpin4")
    ram(m, "leaf_trim", (0, PIVOT - 2.4, -1.5), (0, PIVOT - 1.2, -7.6), 0.75)
    boom(m, "leaf_paint", 1.2, -L0 + 0.8, 1.25, 1.25, M.paint_edged)
    for q in (-1, 1):  # the elbow
        a, c = span(q, 0.95, 1.45)
        m.box("leaf_trim", a, PIVOT - 1.3, -L0 - 1.0, c, PIVOT + JIB + 0.6, -L0 + 1.8, BLACK, name="knuckle_elbow", share="celbow")
    P.tube(m, "leaf_trim", (-1.7, PIVOT + JIB, -L0), (1.7, PIVOT + JIB, -L0), 0.7, M.chrome, 10, "knuckle_pin")
    ram(m, "leaf_trim", (0, PIVOT + 1.6, -5.4), (0, PIVOT + 1.5, -L0 + 1.0), 0.45)
    y = PIVOT + JIB  # the jib lies back along the boom, from the elbow to the tail
    boom(m, "tip_paint", -L0 - 0.8, -L0 + one, 0.9, 1.0, M.paint_edged, y, "knuckle_jib")
    m.box("tip_trim", -0.95, y - 1.05, -L0 + one - 1.0, 0.95, y + 1.05, -L0 + one + 0.1, YELLOW, name="jib_collar")
    for q in (-1, 1):  # its hoses, in a loop over the elbow
        m.rod("tip_trim", (q * 0.5, y + 1.15, -L0 + 1.0), (q * 0.5, y + 1.15, -L0 + one - 2.0), 0.2, M.rubber, "jib_hose", share="jhose")


def crane_knuckle_ext(m):
    L0, one, _ = REACHES["crane_knuckle"]
    y = PIVOT + JIB
    boom(m, "leaf_trim", -L0 + 0.6, -L0 + one + 0.6, 0.68, 0.76, M.chrome, y, "crane_stage")
    boom(m, "tip_trim", -L0 + 0.6, -L0 + one + 1.2, 0.48, 0.54, GREY, y, "crane_stage")
    P.tube(m, "tip_trim", (0, y - 1.2, -L0 + one + 0.8), (0, y - 0.4, -L0 + one + 0.8), 0.5, BLACK, 8, "jib_swivel")


def crane_legs(m):
    """What comes down at a corner of the tail when the crane's at work: zero is the bottom of the body."""
    m.box("trim", -1.2, -0.3, -1.2, 1.2, 1.4, 1.2, BLACK, name="leg_socket")
    m.box("leaf_trim", -0.8, -0.8, -0.8, 0.8, 9.0, 0.8, M.chrome, name="leg_ram")
    m.box("leaf_trim", -1.7, -1.3, -1.7, 1.7, -0.7, 1.7, YELLOW, name="leg_foot")
    m.box("leaf_trim", -1.0, -0.7, -1.0, 1.0, -0.4, 1.0, BLACK, name="leg_ankle")


# ---------------------------------------------------------------- drawers: zero is on top of the left-hand box, halfway along; they come out to the left

OUT = 3.4        # how far a drawer comes out
DEEP, LONG = 2.3, 9.4


def chest(m, y0, y1, z0, z1, mat, name="chest"):
    """A box for drawers: its back, top and ends, with its front open."""
    m.box("trim", -DEEP + 0.35, y0, z0, DEEP, y1, z1, mat, name=name, split=15)


def pull(m, bone, y0, y1, z0, z1, mat, label=False, handle=M.chrome):
    """One drawer: its front, its handle, and the tray behind that comes out with it."""
    x = -DEEP
    m.box(bone, x, y0 + 0.06, z0 + 0.08, x + 0.36, y1 - 0.06, z1 - 0.08, mat, name="drawer_front", split=15)
    m.box(bone, x + 0.36, y0 + 0.2, z0 + 0.25, x + 4.0, y0 + 0.3, z1 - 0.25, M.steel, name="drawer_tray", split=15)
    for z in (z0 + 0.2, z1 - 0.3):
        m.box(bone, x + 0.36, y0 + 0.2, z, x + 4.0, y1 - 0.3, z + 0.1, M.steel, name="drawer_side")
    # full of small parts
    n = max(2, int((z1 - z0) / 1.1))
    for i in range(n):
        z = z0 + 0.3 + (z1 - z0 - 0.6) * i / n
        m.box(bone, x + 0.5, y0 + 0.3, z + 0.06, x + 3.8, y0 + 0.3 + (y1 - y0 - 0.7) * (0.45 + 0.4 * ((i * 7 + int(z0 * 3) + int(y0 * 5)) % 5) / 4), z + (z1 - z0 - 0.6) / n - 0.06, (COLORS + [M.steel, BRASS, CAST])[(i * 5 + int(y0 * 3) + int(abs(z0))) % 9], name="drawer_parts", share="dpart%d" % ((i + int(y0 * 2)) % 4))
    if handle is not None:
        y = (y0 + y1) / 2 + (0.12 if label else 0.0)
        w = min(1.4, (z1 - z0) * 0.32)
        m.box(bone, x - 0.24, y1 - 0.5, (z0 + z1) / 2 - w, x, y1 - 0.24, (z0 + z1) / 2 + w, handle, name="drawer_pull", share="dpull%.1f" % w)
    if label and y1 - y0 > 1.2:
        m.box(bone, x - 0.04, y0 + 0.24, (z0 + z1) / 2 - 0.55, x, y0 + 0.68, (z0 + z1) / 2 + 0.55, M.flat((240, 240, 232), 0.02), name="drawer_label", share="dlabel")


BRASS = M.brushed((206, 164, 74), 0.06)


def rows(m, y0, highs, z0, z1, columns, mat, **k):
    """Rows of drawers from the bottom up; every other one's on the tip, so they come out one after another."""
    y = y0
    for i, h in enumerate(highs):
        n = columns[i % len(columns)] if isinstance(columns, (list, tuple)) else columns
        for j in range(n):
            pull(m, ("leaf_trim", "tip_trim")[(i + j) % 2], y, y + h, z0 + (z1 - z0) * j / n, z0 + (z1 - z0) * (j + 1) / n, mat[(i + j) % len(mat)] if isinstance(mat, list) else mat, **k)
        y += h
    return y


def partsdrawer_bins(m):
    """Plastic bins on a steel rack, one color for each sort of thing, till somebody puts the washers back wrong."""
    for z in (-LONG, 0, LONG):
        m.box("trim", DEEP - 0.5, 0, z - 0.25, DEEP, 7.6, z + 0.25, M.steel, name="bin_post", split=15)
    m.box("trim", DEEP - 0.3, 0.4, -LONG, DEEP - 0.1, 7.6, LONG, M.slats((122, 125, 131), (84, 87, 94), 0.75, 0.3), name="bin_back", split=15)
    n = 7
    step = 2 * LONG / n
    for i in range(3):
        y = 0.4 + 2.4 * i
        m.box("trim", -DEEP + 0.4, y - 0.2, -LONG, DEEP - 0.3, y, LONG, M.steel, name="bin_shelf", split=15)
        for j in range(n):
            z = -LONG + step * j
            bone, mat = ("leaf_trim", "tip_trim")[(i + j) % 2], COLORS[(j + i * 2) % 5]
            m.box(bone, -DEEP + 0.4, y, z + 0.14, DEEP - 0.4, y + 0.25, z + step - 0.14, mat, name="plastic_bin", share="pbinb%d" % ((j + i * 2) % 5))
            for zz in (z + 0.14, z + step - 0.34):
                m.box(bone, -DEEP + 0.4, y, zz, DEEP - 0.4, y + 1.7, zz + 0.2, mat, name="plastic_bin", share="pbins%d" % ((j + i * 2) % 5))
            m.box(bone, -DEEP + 0.2, y, z + 0.14, -DEEP + 0.4, y + 1.0, z + step - 0.14, mat, name="plastic_bin", share="pbinf%d" % ((j + i * 2) % 5))
            m.box(bone, -DEEP + 0.14, y + 0.3, z + step / 2 - 0.5, -DEEP + 0.2, y + 0.7, z + step / 2 + 0.5, M.flat((240, 240, 232), 0.02), name="bin_label", share="binlabel")
            m.box(bone, -DEEP + 0.5, y + 0.25, z + 0.4, DEEP - 0.6, y + 0.6 + 0.6 * ((i * 3 + j * 5) % 4) / 3, z + step - 0.4, (M.steel, BRASS, CAST, BLACK)[(i + j) % 4], name="bin_parts", share="binp%d" % ((i + j) % 4))


def partsdrawer_cabinet(m):
    """Grey steel, thirty small drawers, thirty paper labels. Whoever wrote those knew what a grommet was."""
    grey = M.flat((92, 104, 116), 0.05)
    chest(m, 0, 8.6, -LONG, LONG, grey)
    m.box("trim", -DEEP - 0.1, 8.6, -LONG - 0.1, DEEP + 0.1, 8.9, LONG + 0.1, M.flat((74, 84, 96), 0.05), name="chest_top", split=15)
    rows(m, 0.2, [1.68] * 5, -LONG + 0.2, LONG - 0.2, 6, M.flat((112, 124, 138), 0.04), label=True, handle=BLACK)


def partsdrawer_chest(m):
    """A roll cab somebody saved up for: shallow drawers for sockets, deep ones for hammers, and a lid."""
    red = M.flat((196, 30, 28), 0.03)
    dark = M.flat((150, 22, 22), 0.03)
    chest(m, 0, 9.0, -LONG, LONG, dark)
    y = rows(m, 0.2, [2.2, 1.8, 1.4, 1.2, 1.2], -LONG + 0.3, LONG - 0.3, [2, 3, 2, 3, 2], red)
    m.box("trim", -DEEP + 0.1, 9.0, -LONG, DEEP, 9.8, LONG, red, name="chest_lid", split=15)
    m.box("trim", -DEEP, 9.0, -LONG, -DEEP + 0.14, 9.2, LONG, M.chrome, name="chest_strip", split=15)
    m.box("trim", -DEEP + 0.02, 9.3, -1.6, -DEEP + 0.12, 9.65, 1.6, M.chrome, name="chest_badge")
    for z in (-LONG, LONG):
        d = -1 if z < 0 else 1
        m.rod("trim", (-1.0, 5.2, z + d * 0.4), (1.4, 5.2, z + d * 0.4), 0.2, M.chrome, "chest_handle", share="chandle")


def partsdrawer_wall(m):
    """All of it: deep drawers under small ones, bins over those, and a light along the top. There's a list of what's in it, in it."""
    black = M.flat((44, 46, 52), 0.04)
    chest(m, 0, 8.0, -LONG, LONG, black)
    rows(m, 0.2, [2.4, 1.8, 1.3, 1.2, 1.1], -LONG + 0.3, LONG - 0.3, [3, 4, 6, 6, 6], [M.flat((238, 122, 30), 0.03), M.flat((60, 63, 70), 0.04)], label=False)
    n = 8
    step = 2 * LONG / n
    m.box("trim", -DEEP + 0.35, 8.0, -LONG, DEEP, 8.3, LONG, M.steel, name="wall_shelf", split=15)
    m.box("trim", DEEP - 0.3, 8.0, -LONG, DEEP, 11.4, LONG, black, name="wall_back", split=15)
    for z in (-LONG, LONG - 0.4):
        m.box("trim", -DEEP + 0.6, 8.0, z, DEEP, 11.4, z + 0.4, black, name="wall_end")
    for j in range(n):
        z = -LONG + step * j
        m.box("trim", -DEEP + 0.8, 8.3, z + 0.45 if j == 0 else z + 0.12, DEEP - 0.5, 9.9, z + step - (0.45 if j == n - 1 else 0.12), COLORS[(j * 2) % 5], name="wall_bin", share="wbin%d" % (j * 2 % 5) if 0 < j < n - 1 else None)
        m.box("trim", -DEEP + 0.74, 9.1, z + 0.5, -DEEP + 0.84, 9.75, z + step - 0.5, M.void, name="bin_mouth", share="wbinm")
    m.box("trim", -DEEP + 0.2, 11.4, -LONG - 0.05, DEEP + 0.05, 11.8, LONG + 0.05, M.flat((238, 122, 30), 0.03), name="wall_top", split=15)
    m.box("trim", -DEEP + 0.3, 11.2, -LONG + 0.6, -DEEP + 0.7, 11.42, LONG - 0.6, M.glow_white, name="wall_light", split=15)


# ---------------------------------------------------------------- benches: zero is the tail, at the deck. They hang folded up against the tail

BENCH = 11.0   # how far out one goes
HALF = 6.2


def vise(m, x, z, mat, big=1.0):
    """On a bench that's folded up, so its top faces the cab: `z` is how far out along the bench it is."""
    b, f = big, "leaf_trim"
    m.box(f, x - 1.3 * b, z - 1.3 * b, -0.9, x + 1.3 * b, z + 1.3 * b, -0.1, M.iron, name="vise_base")
    m.box(f, x - 1.0 * b, z - 1.6 * b, -2.6 * b, x + 1.0 * b, z - 0.2, -0.9, mat, name="vise")
    m.box(f, x - 1.0 * b, z + 0.4, -2.6 * b, x + 1.0 * b, z + 1.4 * b, -0.9, mat, name="vise_jaw")
    m.box(f, x - 1.05 * b, z - 0.25, -2.7 * b, x + 1.05 * b, z - 0.05, -1.9 * b, M.chrome, name="vise_lip", share="vlip%.1f" % b)
    m.box(f, x - 1.05 * b, z + 0.25, -2.7 * b, x + 1.05 * b, z + 0.45, -1.9 * b, M.chrome, name="vise_lip", share="vlip%.1f" % b)
    m.rod(f, (x, z + 1.0, -1.5 * b), (x, z + 2.7 * b, -1.5 * b), 0.26, M.steel, "vise_screw")
    m.rod(f, (x - 1.2 * b, z + 2.6 * b, -1.5 * b), (x + 1.2 * b, z + 2.6 * b, -1.5 * b), 0.13, M.steel, "vise_bar")


def bench_frame(m, mat):
    for q in (-1, 1):
        a, c = span(q, HALF - 0.9, HALF)
        m.box("trim", a, -1.6, 0.0, c, 0.5, 0.35, mat, name="bench_bracket", share="bbracket")
        P.tube(m, "trim", (q * (HALF - 0.9), 0.1, 0.5), (q * HALF, 0.1, 0.5), 0.34, M.steel, 8, "bench_hinge", "bhinge")
        a, c = span(q, HALF - 0.55, HALF - 0.1)  # its legs, folded against it
        m.box("tip_trim", a, BENCH - 10.4, 1.15, c, BENCH - 0.6, 1.6, mat, name="bench_leg")
        P.roundel(m, "tip_trim", (q * (HALF - 0.32), BENCH - 10.4, 1.38), 1, -1, 0.5, M.rubber, "bench_foot", "bfoot")


def workbench_fold(m):
    """Two planks of maple, a vise on the corner, and a place where somebody's coffee always stands."""
    bench_frame(m, M.iron)
    m.box("leaf_trim", -HALF, 0.3, 0.1, HALF, BENCH, 1.0, {"*": M.wood((160, 116, 70)), "north": MAPLE, "south": M.wood((140, 100, 60))}, name="bench_top", split=15)
    m.box("leaf_trim", -HALF, BENCH, 0.0, HALF, BENCH + 0.3, 1.1, M.steel, name="bench_edge", split=15)
    vise(m, HALF - 2.0, BENCH - 2.2, BLUE)
    P.tube(m, "leaf_trim", (-HALF + 1.6, 3.0, -1.0), (-HALF + 1.6, 3.0, 0.1), 0.5, WHITE, 8, "coffee_mug")
    m.box("leaf_trim", -HALF + 3.4, 4.0, -0.25, -HALF + 7.6, 4.5, 0.1, M.chrome, name="bench_spanner")
    m.box("leaf_trim", -HALF + 3.0, 6.0, -0.3, -HALF + 6.4, 8.6, 0.1, M.flat((222, 226, 220), 0.02), name="bench_manual")


def workbench_machinist(m):
    """Steel, dead flat, with a big vise, a grinder, a drill in its stand and a lamp to see what you've just done to your thumb."""
    steel, green = M.brushed((150, 154, 160), 0.06), M.flat((64, 104, 84), 0.05)
    bench_frame(m, green)
    m.box("leaf_trim", -HALF, 0.3, 0.1, HALF, BENCH + 0.2, 1.1, {"*": green, "north": steel}, name="bench_top", split=15)
    vise(m, HALF - 2.1, BENCH - 2.4, green, 1.15)
    # the grinder, by the hinge: two stones on one motor
    z = 2.0
    P.tube(m, "leaf_trim", (-HALF + 1.7, z, -1.9), (-HALF + 4.1, z, -1.9), 1.0, green, 12, "grinder_motor")
    m.box("leaf_trim", -HALF + 2.2, z - 0.8, -1.2, -HALF + 3.6, z + 0.8, 0.1, green, name="grinder_foot")
    for x in (-HALF + 0.9, -HALF + 4.3):
        P.tube(m, "leaf_trim", (x, z, -1.9), (x + 0.6, z, -1.9), 1.3, M.flat((150, 146, 138), 0.1), 12, "grinder_stone", "gstone")
    # the drill press lies back by the vise's other side
    x = -HALF + 2.2
    P.tube(m, "leaf_trim", (x, BENCH - 3.6, 0.1), (x, BENCH - 3.6, -3.2), 0.3, M.chrome, 8, "drill_column")
    m.box("leaf_trim", x - 0.9, BENCH - 4.4, -3.9, x + 0.9, BENCH - 1.6, -2.7, ORANGE, name="drill_head")
    P.tube(m, "leaf_trim", (x, BENCH - 2.2, -2.7), (x, BENCH - 2.2, -1.5), 0.24, M.steel, 6, "drill_bit")
    m.box("leaf_trim", x - 1.2, BENCH - 4.4, -0.2, x + 1.2, BENCH - 1.2, 0.1, M.iron, name="drill_base")
    # and a rail of tools along the outside edge
    m.box("leaf_trim", -HALF, BENCH + 0.2, 0.0, HALF, BENCH + 0.5, 1.2, M.chrome, name="bench_edge", split=15)


# ---------------------------------------------------------------- air, sparks and power: zero is the deck, just behind the cab, at the middle of the machine

HX, HZ = 7.6, 3.7  # half as wide as they are, and half as deep


def skid(m, mat=BLACK, x0=-HX, x1=HX, z1=HZ):
    m.box("trim", x0, 0, -z1, x1, 0.7, z1, mat, name="skid", split=15)


def tank(m, y, z, r, x0, x1, mat, bone="trim", name="air_tank"):
    """Lying down, with domed ends."""
    P.tube(m, bone, (x0 + r * 0.4, y, z), (x1 - r * 0.4, y, z), r, mat, 14, name)
    for q, x in ((-1, x0), (1, x1)):
        P.tube(m, bone, (x + (r * 0.4 if q < 0 else -r * 0.4), y, z), (x + (r * 0.12 if q < 0 else -r * 0.12), y, z), r * 0.86, mat, 14, name)
        P.tube(m, bone, (x + (r * 0.12 if q < 0 else -r * 0.12), y, z), (x, y, z), r * 0.55, mat, 12, name)


def engine_(m, x, y, z, mat=RED):
    """A small engine: a finned cylinder leaning over, a pull start, and a fuel tank on top."""
    m.box("trim", x - 1.5, y, z - 1.4, x + 1.5, y + 2.4, z + 1.4, M.on(CAST, M.slats((78, 80, 86), (40, 41, 45), 0.5, 0.35)), name="small_engine")
    m.box("trim", x - 1.7, y + 2.4, z - 1.5, x + 1.7, y + 3.9, z + 1.5, mat, name="small_tank")
    P.tube(m, "trim", (x, y + 3.9, z), (x, y + 4.2, z), 0.5, BLACK, 8, "small_cap")
    P.tube(m, "trim", (x, y + 1.2, z + 1.4), (x, y + 1.2, z + 1.75), 1.1, BLACK, 12, "pull_start")
    m.box("trim", x + 1.5, y + 1.2, z - 1.0, x + 2.1, y + 2.2, z + 1.0, M.slats((130, 134, 140), (60, 62, 68), 0.5, 0.3), name="small_muffler")


def pump_(m, x, y, z, r=1.7, color=BLUE):
    """A two-cylinder compressor in a V, and the wheel that turns it, which is on the bone that moves."""
    m.box("trim", x - 0.9, y, z - 1.0, x + 1.1, y + 1.6, z + 1.0, color, name="compressor_case")
    for q in (-1, 1):
        a = np.array([x + 0.1, y + 1.2, z])
        b = a + np.array([0.0, 1.9, q * 1.5])
        m.rod("trim", a, b, 0.8, M.on(CAST, M.slats((112, 115, 121), (58, 60, 65), 0.45, 0.4)), "compressor_cylinder")
        m.rod("trim", b, b + (b - a) * 0.12, 0.95, color, "compressor_head")
    P.tube(m, "move", (x - 1.6, y + 1.3, z), (x - 1.1, y + 1.3, z), r, BLACK, 16, "flywheel_rim", r0=r * 0.74)
    for i in range(5):
        a = math.radians(72 * i)
        m.rod("move", (x - 1.35, y + 1.3, z), (x - 1.35, y + 1.3 + math.cos(a) * r * 0.8, z + math.sin(a) * r * 0.8), 0.2, BLACK, "flywheel_spoke", share="fspoke")
    P.tube(m, "move", (x - 1.65, y + 1.3, z), (x - 1.0, y + 1.3, z), 0.45, M.steel, 8, "flywheel_hub")


def reel(m, x, y, z, r, mat, w=0.9, bone="trim", stand=True, axis=0):
    """A hose, wound on a reel that stands across the truck."""
    P.tube(m, bone, (x - w, y, z), (x + w, y, z), r * 0.84, mat, 14, "reel_hose")
    for q in (-1, 1):
        P.tube(m, bone, (x + q * w, y, z), (x + q * (w + 0.2), y, z), r, M.steel, 16, "reel_flange", "rflange%.1f" % r)
        P.tube(m, bone, (x + q * (w + 0.2), y, z), (x + q * (w + 0.34), y, z), r * 0.34, BLACK, 10, "reel_hub", "rhub%.1f" % r)
        if stand:
            m.box(bone, x + q * (w + 0.45) - 0.12, y - r - 0.5, z - 0.45, x + q * (w + 0.45) + 0.12, y + 0.4, z + 0.45, BLACK, name="reel_stand", share="rstand%.1f" % r)


def gauge(m, x, y, z, r=0.6, out=1):
    P.tube(m, "trim", (x, y, z), (x, y, z + out * 0.22), r + 0.12, M.chrome, 10, "gauge_rim")
    P.roundel(m, "trim", (x, y, z + out * 0.24), 2, out, r, M.on(WHITE, M.dots((200, 40, 36), [(0.62, 0.4)], 0.14)), "gauge_face", "gface%d" % out)


def shoppower_compressor(m):
    """Two cylinders, a wheel, and enough air in the tank for every wheel nut on the truck stop."""
    skid(m)
    tank(m, 2.8, 0, 2.1, -HX + 0.3, HX - 0.3, BLUE)
    for x in (-4.6, 4.6):
        m.box("trim", x - 0.5, 0.7, -1.8, x + 0.5, 1.4, 1.8, BLACK, name="tank_foot")
    m.box("trim", -5.6, 4.9, -1.8, 5.8, 5.2, 1.8, BLACK, name="pump_plate", split=15)
    pump_(m, -2.6, 5.2, 0)
    engine_(m, 3.4, 5.2, 0)
    m.box("trim", -4.3, 5.4, -1.9, 1.9, 8.4, -1.7, M.mesh((0, 0, 0), (70, 72, 78), 1.0, cut=True), name="belt_guard", split=15)
    gauge(m, 0.2, 4.2, 2.0)
    P.tube(m, "trim", (6.6, 4.4, 1.0), (6.6, 6.0, 1.0), 0.3, BRASS, 8, "air_valve")


def shoppower_welder(m):
    """An engine, a generator and two leads, in one yellow box. It melts metal together, and starts cars that have given up."""
    skid(m)
    m.box("trim", -HX + 0.2, 0.7, -HZ + 0.2, HX - 0.2, 7.4, HZ - 0.2, YELLOW, name="welder_box", split=15)
    m.box("trim", -HX, 7.4, -HZ, HX, 7.9, HZ, BLACK, name="welder_lid", split=15)
    for q in (-1, 1):
        x0, x1 = span(q, HX - 0.25, HX - 0.1)
        m.box("trim", x0, 2.0, -2.4, x1, 6.4, 2.4, M.slats((60, 62, 68), (20, 20, 22), 0.75, 0.4), name="welder_louvers")
    z = HZ - 0.2
    m.box("trim", -HX + 0.8, 1.4, z, -0.6, 6.8, z + 0.12, GREY, name="welder_panel")
    gauge(m, -HX + 2.0, 5.6, z + 0.1, 0.65)
    gauge(m, -HX + 4.0, 5.6, z + 0.1, 0.65)
    P.tube(m, "trim", (-HX + 3.0, 3.6, z + 0.1), (-HX + 3.0, 3.6, z + 0.5), 0.8, BLACK, 10, "welder_dial")
    for i, mat in enumerate((RED, BLACK)):
        P.tube(m, "trim", (-2.4 + 1.0 * i, 2.4, z + 0.1), (-2.4 + 1.0 * i, 2.4, z + 0.6), 0.4, mat, 8, "welder_stud", "wstud%d" % i)
    for i, mat in enumerate((HOSE["red"], HOSE["black"])):  # its leads, coiled on the front
        for d in (0.0, 0.4):
            m.ring("trim", (1.8 + 3.2 * i, 4.2, z + 0.35 + d), 0.95, 1.5, 0.22, 12, mat, 2, "welder_lead", "wlead%d" % i)
        m.box("trim", 1.5 + 3.2 * i, 5.4, z, 2.1 + 3.2 * i, 5.9, z + 1.0, M.steel, name="lead_hook", share="leadhook")
    P.tube(m, "trim", (HX - 1.6, 7.9, -HZ + 1.6), (HX - 1.6, 9.8, -HZ + 1.6), 0.45, CAST, 8, "welder_stack")
    m.rod("trim", (-3.0, 8.5, 0), (3.0, 8.5, 0), 0.3, BLACK, "welder_bail", square=False)
    for x in (-3.0, 3.0):
        m.rod("trim", (x, 7.9, 0), (x, 8.5, 0), 0.3, BLACK, "welder_bail")


def shoppower_rotary(m):
    """A screw where the pistons would be, a cooler, and a hose reel. It fills a truck tire while you look for the cap."""
    skid(m)
    green = M.flat((70, 142, 96), 0.05)
    m.box("trim", -HX + 0.2, 0.7, -HZ + 0.2, 1.6, 6.6, HZ - 0.2, green, name="rotary_box", split=15)
    m.box("trim", -HX + 0.8, 6.6, -HZ + 0.8, 1.0, 7.1, HZ - 0.8, BLACK, name="rotary_lid", split=15)
    P.tube(m, "trim", (-3.0, 7.1, 0), (-3.0, 7.4, 0), 2.4, BLACK, 16, "fan_ring", r0=2.0)
    for i in range(6):  # the fan's on the bone that turns: about its own middle, which is up
        a = math.radians(60 * i)
        c = (-3.0, 7.2, 0)
        m.rod("move", c, (c[0] + math.cos(a) * 1.9, 7.2, math.sin(a) * 1.9), (0.08, 0.45), GREY, "fan_blade", share="fblade")
    P.tube(m, "move", (-3.0, 7.05, 0), (-3.0, 7.4, 0), 0.5, M.steel, 8, "fan_hub")
    m.box("trim", -HX + 1.0, 2.0, HZ - 0.25, -1.4, 5.6, HZ - 0.1, M.slats((60, 62, 68), (20, 20, 22), 0.75, 0.4), name="rotary_louvers", split=15)
    gauge(m, 0.4, 5.0, HZ - 0.2, 0.6)
    gauge(m, 0.4, 3.2, HZ - 0.2, 0.6)
    tank(m, 2.6, -1.6, 1.8, 1.9, HX, green)
    reel(m, 4.6, 5.0 + 1.6, 0.4, 2.6, HOSE["yellow"], 1.6)


def shoppower_combo(m):
    """Air, sparks and power off one diesel, for whoever gets sent where nobody else will go."""
    skid(m)
    m.box("trim", -HX + 0.2, 0.7, -HZ + 0.2, 0.8, 7.8, HZ - 0.2, WHITE, name="combo_box", split=15)
    m.box("trim", -HX, 7.8, -HZ, 1.0, 8.3, HZ, BLACK, name="combo_lid", split=15)
    z = HZ - 0.2
    m.box("trim", -HX + 0.7, 1.4, z, 0.3, 7.2, z + 0.12, BLACK, name="combo_panel")
    for i in range(3):
        gauge(m, -HX + 1.9 + 2.2 * i, 6.0, z + 0.1, 0.6)
    m.box("trim", -HX + 1.2, 3.6, z + 0.1, -HX + 4.4, 5.0, z + 0.2, M.flat((60, 200, 120), 0.0), name="combo_screen")
    for i, mat in enumerate((RED, BLACK, YELLOW)):
        P.tube(m, "trim", (-HX + 1.8 + 1.4 * i, 2.4, z + 0.1), (-HX + 1.8 + 1.4 * i, 2.4, z + 0.6), 0.4, mat, 8, "combo_stud", "cstud%d" % i)
    m.ring("trim", (-1.0, 3.6, z + 0.4), 0.9, 1.5, 0.3, 12, HOSE["red"], 2, "welder_lead", "wleadc")
    m.box("trim", -HX, 1.0, -HZ + 0.1, -HX + 0.22, 7.0, HZ - 0.6, M.slats((60, 62, 68), (20, 20, 22), 0.75, 0.4), name="combo_louvers")
    tank(m, 2.6, 0, 1.9, 1.1, HX, GREY)
    m.box("trim", 1.6, 4.5, -1.6, HX - 0.4, 4.8, 1.6, BLACK, name="pump_plate")
    pump_(m, 4.6, 4.8, 0, 1.6, GREY)
    P.tube(m, "trim", (-HX + 1.4, 8.3, -HZ + 1.4), (-HX + 1.4, 10.6, -HZ + 1.4), 0.5, M.chrome, 8, "welder_stack")


# ---------------------------------------------------------------- fuel and oil: zero is the deck, behind that, at the middle

FX, FZ = 7.6, 2.9


def nozzle(m, x, y, z):
    m.box("trim", x - 0.4, y, z, x + 0.4, y + 1.2, z + 0.7, GREEN, name="fuel_nozzle")
    m.rod("trim", (x, y + 0.2, z + 0.5), (x, y - 1.4, z + 1.0), 0.18, M.chrome, "nozzle_spout")
    m.rod("trim", (x, y + 1.2, z + 0.3), (x, y + 2.0, z + 0.1), 0.24, M.rubber, "nozzle_hose")


def fluids_fuel(m):
    """A steel tank, a pump on its lid and a proper nozzle. It says NO SMOKING, twice."""
    red = M.flat((198, 40, 36), 0.04)
    m.box("trim", -FX, 0, -FZ, FX, 6.4, FZ, red, name="fuel_tank", split=15)
    for x in (-4.0, 4.0):
        m.box("trim", x - 0.5, 0, -FZ - 0.08, x + 0.5, 6.5, FZ + 0.08, BLACK, name="fuel_strap")
    m.box("trim", -1.6, 2.2, FZ + 0.02, 1.6, 4.6, FZ + 0.12, M.hazard((240, 186, 34), (30, 30, 33), 1.4), name="fuel_sign")
    P.tube(m, "trim", (-5.4, 6.4, 0), (-5.4, 6.9, 0), 0.9, M.chrome, 10, "fuel_cap")
    m.box("trim", 2.0, 6.4, -1.3, 5.0, 8.8, 1.3, GREY, name="fuel_pump")
    m.box("trim", 2.4, 7.2, 1.3, 4.6, 8.4, 1.42, M.flat((226, 230, 220), 0.02), name="fuel_meter")
    m.box("trim", 5.0, 6.8, -0.5, 5.6, 8.4, 0.5, BLACK, name="nozzle_holder")
    nozzle(m, 6.0, 7.2, -0.3)
    m.ring("trim", (-1.6, 7.0, 0), 1.3, 2.0, 0.3, 14, M.rubber, 1, "fuel_hose", "fhose")
    m.ring("trim", (-1.6, 7.6, 0), 1.2, 1.9, 0.3, 14, M.rubber, 1, "fuel_hose", "fhose2")


def fluids_lube(m):
    """Five reels in a row: engine oil, gear oil, grease, coolant, and one that nobody's sure about."""
    m.box("trim", -FX, 0, -FZ, FX, 2.6, FZ, GREY, name="lube_tank", split=15)
    for x in (-FX + 0.25, FX - 0.25):
        m.box("trim", x - 0.25, 2.6, -0.5, x + 0.25, 9.4, 0.5, BLACK, name="lube_frame", split=15)
    m.box("trim", -FX, 9.0, -0.5, FX, 9.5, 0.5, BLACK, name="lube_frame", split=15)
    n = 5
    step = (2 * FX - 1.0) / n
    for i, mat in enumerate((HOSE["black"], HOSE["red"], HOSE["yellow"], M.flat((60, 160, 90), 0.05), HOSE["blue"])):
        x = -FX + 0.5 + step * (i + 0.5)
        reel(m, x, 5.8, 0, 2.5, mat, step * 0.36, stand=False)
        m.box("trim", x - 0.2, 3.0, FZ - 0.9, x + 0.2, 4.6, FZ - 0.5, M.chrome, name="lube_gun", share="lgun")
        m.box("trim", x - 0.6, 0.8, FZ + 0.0, x + 0.6, 1.8, FZ + 0.1, mat, name="lube_label", share="lublabel%d" % i)
    m.rod("trim", (-FX + 0.5, 5.8, 0), (FX - 0.5, 5.8, 0), 0.24, M.steel, "reel_axle", square=False)


def fluids_both(m):
    """Half a tank and three reels, side by side."""
    red = M.flat((198, 40, 36), 0.04)
    m.box("trim", -FX, 0, -FZ, -0.4, 6.2, FZ, red, name="fuel_tank", split=15)
    m.box("trim", -4.6, 0, -FZ - 0.08, -3.6, 6.3, FZ + 0.08, BLACK, name="fuel_strap")
    P.tube(m, "trim", (-6.2, 6.2, 0), (-6.2, 6.7, 0), 0.8, M.chrome, 10, "fuel_cap")
    m.box("trim", -3.4, 6.2, -1.1, -1.2, 8.2, 1.1, GREY, name="fuel_pump")
    m.box("trim", -3.1, 7.0, 1.1, -1.5, 7.9, 1.22, M.flat((226, 230, 220), 0.02), name="fuel_meter")
    nozzle(m, -4.2, 7.0, -0.3)
    m.box("trim", 0.0, 0, -FZ, FX, 2.4, FZ, GREY, name="lube_tank", split=15)
    n = 3
    step = (FX - 0.6) / n
    for i, mat in enumerate((HOSE["black"], HOSE["yellow"], M.flat((60, 160, 90), 0.05))):
        x = 0.3 + step * (i + 0.5)
        reel(m, x, 5.2, 0, 2.3, mat, step * 0.34, stand=False)
        m.box("trim", x - 0.6, 0.7, FZ, x + 0.6, 1.7, FZ + 0.1, mat, name="lube_label", share="lublabelb%d" % i)
    for x in (0.2, FX - 0.2):
        m.box("trim", x - 0.2, 2.4, -0.45, x + 0.2, 8.2, 0.45, BLACK, name="lube_frame", split=15)
    m.box("trim", 0.0, 7.9, -0.45, FX, 8.3, 0.45, BLACK, name="lube_frame", split=15)


# ---------------------------------------------------------------- lights to work by

def flood(m, x, y, z, turn, tilt=14.0, w=2.0, h=1.3, bone="trim", glow="glow", share="flood"):
    """A box of LEDs on a bracket, looking down a bit the way it's turned (0 is back)."""
    with m.placed((-tilt, 0, 0) if turn == 0 else (0, turn, 0), about=(0, 0, 0), to=(x, y, z)):
        m.box(bone, -w, -h, -0.9, w, h, 0.3, BLACK, name="flood_case", share=share + "c")
        m.box(glow, -w + 0.2, -h + 0.2, 0.3, w - 0.2, h - 0.2, 0.42, FLOOD, name="flood_glass", share=share + "g", only=["south"])


def worklight_scene(m, s):
    """Four of them on a bar behind the cab, looking back and to both sides: zero is the boxes' tops, just behind the cab."""
    k = s.W / 15
    x, y = 13.4 * k, round(s.roof - 0.6 - (s.r + s.R + 0.9 + TALL * k), 2)
    for q in (-1, 1):
        m.box("trim", q * x - 0.4, 0, -0.4, q * x + 0.4, y, 0.4, BLACK, name="light_post", split=15)
        m.box("trim", q * x - 1.0, 0, -1.0, q * x + 1.0, 0.3, 1.0, BLACK, name="light_foot", share="lfoot")
        flood(m, q * (x + 0.9), y + 1.6, 0, q * 90, 0)
        flood(m, q * x * 0.52, y + 1.7, 0.7, 0)
    m.box("trim", -x, y - 0.4, -0.4, x, y + 0.4, 0.4, BLACK, name="light_bar", split=15)
    for q in (-1, 1):
        m.box("trim", q * x * 0.52 - 0.3, y + 0.3, -0.3, q * x * 0.52 + 0.3, y + 0.8, 0.3, BLACK, name="light_stem", share="lstem")


MAST = 12.0    # how long each piece of a mast is, and each comes nearly all the way out of the last


def mast(m, r=0.8):
    m.box("trim", -1.3, 0, -1.3, 1.3, 0.8, 1.3, BLACK, name="mast_foot")
    P.tube(m, "trim", (0, 0.8, 0), (0, MAST, 0), r, M.steel, 12, "mast")
    P.tube(m, "trim", (0, MAST - 0.7, 0), (0, MAST, 0), r + 0.25, BLACK, 12, "mast_collar")
    P.tube(m, "leaf_trim", (0, 1.2, 0), (0, MAST + 0.6, 0), r * 0.76, M.chrome, 10, "mast_stage")
    P.tube(m, "leaf_trim", (0, MAST, 0), (0, MAST + 0.6, 0), r + 0.1, BLACK, 10, "mast_collar2")
    P.tube(m, "tip_trim", (0, 1.6, 0), (0, MAST + 1.4, 0), r * 0.52, GREY, 10, "mast_stage2")


def worklight_mast(m):
    """Four floodlights on a pole that goes up as high as a house, so there are no shadows to lose a washer in."""
    mast(m)
    m.box("tip_trim", -0.6, MAST + 1.2, -0.6, 0.6, MAST + 2.0, 0.6, BLACK, name="mast_head")
    for i in range(4):
        a = 90 * i + 45
        x, z = math.sin(math.radians(a)) * 1.7, math.cos(math.radians(a)) * 1.7
        m.rod("tip_trim", (0, MAST + 1.6, 0), (x * 0.7, MAST + 1.6, z * 0.7), 0.25, BLACK, "mast_arm", share="marm")


def worklight_mast_ext(m):
    """Its lamps, which are lit whether it's up or not: they're on a bone that's lit, and go where the top of the pole does."""
    for i in range(4):
        a = 90 * i + 45
        x, z = math.sin(math.radians(a)) * 1.7, math.cos(math.radians(a)) * 1.7
        flood(m, x, MAST + 2.0, z, a, 0, 1.6, 1.2)


def worklight_balloon(m):
    """A lantern as big as a washtub, full of soft light. Moths come from the next county."""
    mast(m, 0.7)
    P.tube(m, "tip_trim", (0, MAST + 1.2, 0), (0, MAST + 1.7, 0), 1.6, BLACK, 12, "balloon_base")


def worklight_balloon_ext(m):
    glow = M.flat((250, 248, 240), 0.0, edged=False)
    y = MAST + 1.7
    rings = [(1.5, 0.0), (2.9, 0.8), (3.7, 2.0), (3.9, 3.2), (3.4, 4.4), (2.2, 5.3), (0.3, 5.7)]
    for (r0, a), (r1, b) in zip(rings, rings[1:]):
        n = 14
        for i in range(n):
            t0, t1 = math.radians(360 * i / n), math.radians(360 * (i + 1) / n)
            at = lambda r, t, h: (math.sin(t) * r, y + h, math.cos(t) * r)
            mid = (t0 + t1) / 2
            m.panel("glow", [at(r0, t0, a), at(r0, t1, a), at(r1, t1, b), at(r1, t0, b)], glow, out=(math.sin(mid) * (b - a), r0 - r1, math.cos(mid) * (b - a)), name="balloon", share="balloon%.1f" % a, shades=False)


# ---------------------------------------------------------------- lettering

def graphics_mechanic(m):
    """A spanner on each door, MOBILE MECHANIC under it, and an antenna to get the calls on."""
    whip(m, 10.0, M.flat((236, 108, 28), 0.04))
    m.box("trim", -0.5, 0.2, 0.7, 0.5, 1.2, 1.7, BLACK, name="cb_box")


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places. Only trucks have any: everything but the lettering is on a service body."""
    r = f.rear
    if r.id not in TRUCKS:
        return {}
    p = Spots(r)
    at = lambda x, y, z, v="", mirrored=False, turned=False: (v, round(float(x), 3), round(float(y), 3), round(float(f.bulk + z), 3), mirrored, turned)
    k = p.k
    z = p.z0 + 1.2 + HZ
    x = p.xi - HX - 0.3
    return {"crane": [at(p.box, p.top, p.crane)],
            "crane_legs": [at(q * (p.W - 2.0 * k), p.low, p.L - 1.9 * k, mirrored=q < 0) for q in (-1, 1)],
            "parts_drawers": [at(-p.box, p.top, max(p.z0 + LONG + 0.5, (p.z0 + p.L) / 2))],
            "workbench": [at(0, p.deck, p.L)],
            "shop_power": [at(x, p.deck, z)],
            "fluids": [at(x, p.deck, z + HZ + FZ + 0.5)],
            "work_light_bar": [at(0, p.top, p.z0 + 0.6, r.size.id)],
            "work_light": [at(-p.xi + 1.7, p.deck, z)]}


KINDS = {"crane": "one", "partsdrawer": "one", "workbench": "one", "shoppower": "one", "fluids": "one", "worklight": "one", "graphics": "one"}
PARTS = {k: (KINDS[k.split("_")[0]], v) for k, v in dict(globals()).items() if k.split("_")[0] in KINDS and callable(v)}
PARTS |= {"rear_service": ("rear", rear_service), "rear_rollup": ("rear", rear_rollup), "worklight_scene": ("size", worklight_scene)}
