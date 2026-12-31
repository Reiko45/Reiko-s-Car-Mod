"""What an engine's built from by hand, on an Engine Stand: the bare blocks, and everything that goes in them and on them.

A block's hollow, with its bores open at the top and its crank at the bottom; each part inside is made once for every block it
fits (custom.py's "engine" variants), about the same zero as whole engines have: the middle of the crank, the sump at y 0, the
front to -z. Put together they're as big as the whole engine of the same sort (custom_mech.ENGINES), so whatever bolts to that
bolts to this. The variant called "one" is the part by itself, as you'd lay it on a bench: for its icon, and the Parts Bench."""
import math

import numpy as np

import custom_mech as C
import mats as M
import parts as P
from custom_frames import bolt, coated
from custom_mech import ALU, CAST, IRON, fins
from kit import grain, noise, smooth

AXIS = 2.6  # how high the crank is
SIDES = ("down", "north", "south", "east", "west")  # a box with no lid


class Bank:
    """A row of cylinders. In its own frame they stand straight up: `rot` about (0, `py`, 0) leans it into place. `s` is the side
    its exhaust's on; `deck` how high its cylinders' tops are; hw, hh the head's half width and height; cw, ch the cover's."""

    def __init__(self, s, rot, py, deck, hw, hh, cw, ch, z0, z1, zs):
        self.s, self.rot, self.py, self.deck, self.hw, self.hh, self.cw, self.ch, self.z0, self.z1, self.zs = s, rot, py, deck, hw, hh, cw, ch, z0, z1, zs
        self.top = deck + hh
        self.cam = self.top + 0.52

    def __call__(self, m):
        return m.placed((0, 0, self.rot), (0, self.py, 0))

    def local(self, F):
        """Each of a face's texels, across and along the bank."""
        t = math.radians(self.rot)
        return F.x * math.cos(t) + (F.y - self.py) * math.sin(t), F.z

    def at(self, x, y):
        """Where (x, y) in its own frame is on the engine."""
        t = math.radians(self.rot)
        return x * math.cos(t) - (y - self.py) * math.sin(t), self.py + x * math.sin(t) + (y - self.py) * math.cos(t)


class Family:
    """One sort of block. `kind` is inline, vee, flat or rotary."""
    bike = False  # (custom_bike_engine.py has a motorcycle's)

    def __init__(self, id, kind, L, w, n, throws=(), tall=0.0, angle=45.0, diesel=False, badge="", pan=IRON):
        self.id, self.kind, self.L, self.w, self.n, self.tall, self.diesel, self.badge, self.pan = id, kind, L, w, n, tall, diesel, badge, pan
        h = self.h = L / 2
        self.throws = throws
        self.axis = 3.0 if kind == "rotary" else AXIS
        if kind == "inline":
            self.pitch = (L - 1.6) / n
            zs = [-h + 0.8 + self.pitch * (i + 0.5) for i in range(n)]
            self.half, self.floor = w * 0.44, 3.9 + tall
            self.banks = [Bank(1, 0, 0, 3.9 + tall, w * 0.42, 1.4, w * 0.35, 0.9, -h + 0.2, h - 0.2, zs)]
        elif kind == "vee":
            per = n // 2
            self.pitch = L / per
            zs = [-h + (i + 0.5) * self.pitch for i in range(per)]
            self.half, self.floor = w * 0.72 * 0.44, 3.4
            self.banks = [Bank(s, -s * angle, 1.6, 5.0 + tall, 1.7, 0.9, 1.45, 1.0, -h, h, zs) for s in (-1, 1)]
        elif kind == "flat":
            self.pitch = 2.9
            self.half, self.floor = 1.85, 4.2
            zs = [(i - (n // 2 - 1) / 2) * self.pitch for i in range(n // 2)]
            self.banks = [Bank(s, -s * 90, 3.0, 7.0, 1.3, 0.8, 1.1, 0.7, -h + 0.2, h - 0.2, zs) for s in (-1, 1)]
        else:
            self.pitch, self.half, self.floor, self.banks = 2.4, 2.0, 0.0, []
        if self.banks:
            self.zs = self.banks[0].zs
            self.bore = min(self.pitch * 0.42, self.banks[0].hw * 0.68)


FAMILIES = {f.id: f for f in (
    Family("i3", "inline", 6.0, 4.0, 3, (0, 120, 240)),
    Family("flat4", "flat", 6.2, 4.2, 4, (0, 180), pan=ALU),
    Family("i4", "inline", 7.6, 4.4, 4, (0, 180, 180, 0), badge="16V"),
    Family("rotary", "rotary", 5.6, 4.0, 2),
    Family("v6", "vee", 6.2, 7.6, 6, (0, 120, 240), badge="V6"),
    Family("i6", "inline", 10.4, 4.4, 6, (0, 120, 240, 240, 120, 0), badge="SIX"),
    Family("v8", "vee", 7.8, 8.2, 8, (0, 90, 270, 180), badge="V8"),
    Family("big_v8", "vee", 8.8, 9.0, 8, (0, 90, 270, 180), tall=0.5, badge="454"),
    Family("v12", "vee", 11.6, 8.0, 12, (0, 120, 240, 240, 120, 0), angle=34.0, badge="V12", pan=ALU),
    Family("diesel_i4", "inline", 8.0, 4.8, 4, (0, 180, 180, 0), tall=0.6, diesel=True),
    Family("diesel_i6", "inline", 11.0, 5.2, 6, (0, 120, 240, 240, 120, 0), tall=1.0, diesel=True),
    Family("big_six", "inline", 14.4, 5.8, 6, (0, 120, 240, 240, 120, 0), tall=1.8, diesel=True, badge="SIX"),
    Family("long_v8", "vee", 10.8, 9.6, 8, (0, 90, 270, 180), tall=1.4, diesel=True, badge="V8"),
    Family("screamer", "vee", 10.2, 9.0, 8, (0, 90, 270, 180), tall=0.8, angle=32.0, diesel=True),
    # What nobody sells, and somebody might cast themselves (see com.reiko.cars.casting): the shapes there are to start from, which the game
    # stretches to the bore and the stroke they're drawn up with.
    Family("i2", "inline", 4.6, 4.2, 2, (0, 180), badge="TWIN"),
    Family("i5", "inline", 9.0, 4.4, 5, (0, 144, 216, 288, 72), badge="FIVE"),
    Family("i8", "inline", 13.4, 4.4, 8, (0, 180, 90, 270, 270, 90, 180, 0), badge="EIGHT"),
    Family("v4", "vee", 4.3, 7.8, 4, (0, 180), badge="V4"),
    Family("v10", "vee", 9.7, 8.2, 10, (0, 72, 216, 288, 144), badge="V10"),
    Family("v16", "vee", 15.2, 8.0, 16, (0, 180, 90, 270, 270, 90, 180, 0), angle=34.0, badge="V16", pan=ALU),
    Family("flat2", "flat", 3.4, 4.2, 2, (0,), pan=ALU),
    Family("flat6", "flat", 9.1, 4.2, 6, (0, 120, 240), pan=ALU),
)}
# The same burning diesel. Only their blocks, heads and pistons are any different: the rest is what's in the one they're named after (com.reiko.cars.custom.Engines knows).
DIESELS = {f.id: f for f in (
    Family("diesel_i3", "inline", 6.0, 4.0, 3, (0, 120, 240), diesel=True),
    Family("diesel_i5", "inline", 9.0, 4.4, 5, (0, 144, 216, 288, 72), diesel=True, badge="FIVE"),
    Family("diesel_v6", "vee", 6.2, 7.6, 6, (0, 120, 240), diesel=True, badge="V6"),
    Family("diesel_v8", "vee", 7.8, 8.2, 8, (0, 90, 270, 180), diesel=True, badge="V8"),
    Family("diesel_v10", "vee", 9.7, 8.2, 10, (0, 72, 216, 288, 144), diesel=True, badge="V10"),
    Family("diesel_v12", "vee", 11.6, 8.0, 12, (0, 120, 240, 240, 120, 0), angle=34.0, diesel=True, badge="V12"),
)}
# Those nobody sells a block for: there's only one that somebody's cast.
CAST_ONLY = ("i2", "i5", "i8", "v4", "v10", "v16", "flat2", "flat6")
CASTABLE = {k: f for k, f in (FAMILIES | DIESELS).items() if k not in ("rotary", "big_v8", "big_six", "long_v8", "screamer")}

# How big those are that don't come in one piece: how high, how far out each side, half how long, and how high their exhaust ports are, as custom_mech.ENGINES has the rest.
SIZES = {"i2": (6.2, 2.4, 2.3, 4.4), "i5": (6.2, 2.6, 4.5, 4.4), "i8": (6.2, 2.6, 6.7, 4.4), "v4": (4.9, 5.0, 2.15, 3.6), "v10": (4.9, 5.0, 4.85, 3.6), "v16": (5.0, 4.6, 7.6, 4.2),
         "flat2": (5.0, 5.4, 1.7, 1.6), "flat6": (5.0, 5.4, 4.55, 1.6)}
SIZES |= {"diesel_i3": C.ENGINES["engine_i3"], "diesel_i5": SIZES["i5"], "diesel_v6": C.ENGINES["engine_v6"], "diesel_v8": C.ENGINES["engine_v8"], "diesel_v10": SIZES["v10"],
          "diesel_v12": C.ENGINES["engine_v12"]}

STEEL, BRIGHT, BRASS, COPPER = M.brushed((150, 153, 160)), M.brushed((204, 207, 214)), M.flat((206, 172, 92), 0.05), M.flat((198, 112, 66), 0.05)
BLUED, TITAN, GOLDEN, RED = M.brushed((104, 112, 138)), M.brushed((172, 158, 178)), M.brushed((222, 184, 96)), M.flat((184, 36, 38), 0.05)
BLACK = M.flat((36, 37, 41), 0.06)


# ---------------------------------------------------------------- materials

def paint(F, rgba):
    """A casting, painted: light grey, for the game to tint."""
    k = 1 + 0.10 * (noise(F.P, 2.4, 7) - 0.5) + 0.07 * (grain(F.P, 5) - 0.5)
    rgba[..., :3] = np.array([228, 228, 231.0]) * k[..., None]
    M.edge(F, rgba, 1.08, 0.80)


def plugs(zs, y, r=0.42):
    """Core plugs along a block's side."""
    def f(F, rgba):
        if abs(F.n[0]) < 0.6:
            return
        for z in zs:
            d = np.hypot(F.z - z, F.y - y)
            rgba[d < r, :3] = (150, 146, 128)
            rgba[(d > r * 0.55) & (d < r * 0.8), :3] = (112, 108, 94)
            rgba[(d >= r) & (d < r + 0.2), :3] *= 0.72
    return f


def holes(b, base, spots, r, lip=None, wide=0.2):
    """A face with round holes right through it, at `spots` (across and along bank `b`), with a machined lip."""
    def f(F, rgba):
        base(F, rgba)
        u, v = b.local(F)
        d = np.min([np.hypot(u - x, v - z) for x, z in spots], axis=0)
        if lip is not None:
            rgba[d < r + wide, :3] = lip
        rgba[d < r, 3] = 0
    return f


def bolted(b, base, spots, r=0.2, c=(196, 199, 206)):
    """A face with bolt heads painted on it, across and along bank `b`."""
    def f(F, rgba):
        base(F, rgba)
        u, v = b.local(F)
        for x, z in spots:
            d = np.maximum(np.abs(u - x), np.abs(v - z))
            rgba[d < r + 0.14, :3] *= 0.6
            rgba[d < r, :3] = c
    return f


def ringed(c, rings, hub=0.0, hubc=(60, 62, 68)):
    """A turned disc: rings is [(from, to, how bright)], as shares of its radius."""
    c = M.col(c)

    def f(F, rgba):
        d = np.linalg.norm(F.P - F.cube.pivot_mid, axis=-1)
        R = max(d.max() / math.sqrt(2), 0.1)
        rgba[..., :3] = c * (1 + 0.05 * np.sin(d * 14))[..., None]
        for a, b, k in rings:
            rgba[(d >= a * R) & (d < b * R), :3] *= k
        if hub:
            rgba[d < hub * R, :3] = hubc
    return f


def disc(m, c, ax, sign, r, mat, name, cut=None, share=None, bone="trim"):
    """A round flat piece, less what `cut(distance, angle)` says to leave out."""
    cube = P.roundel(m, bone, c, ax, sign, r, mat, name, share)
    if cut is not None:
        was = cube.shape
        u, v = (ax + 1) % 3, (ax + 2) % 3

        def shape(F):
            q = F.P - F.cube.pivot_mid
            return was(F) & ~cut(np.linalg.norm(q, axis=-1), np.arctan2(q[..., v], q[..., u]))
        cube.shape = shape
    return cube


def cog(m, x, y, z0, z1, r, c, teeth=0, spokes=0, name="gear", hub=(70, 72, 78)):
    """A toothed wheel about the crank's way, from z0 (its face) back to z1."""
    teeth = teeth or max(8, int(r * 15))

    def cut(d, a):
        gone = (d > r * 0.90) & (np.mod(a * teeth / (2 * math.pi), 1.0) < 0.46)
        if spokes:
            gone |= (d > r * 0.36) & (d < r * 0.68) & (np.abs(np.mod(a * spokes / (2 * math.pi), 1.0) - 0.5) < 0.33)
        return gone
    face = ringed(c, [(0.68, 0.86, 0.9), (0.86, 1.1, 1.12)], 0.26, hub)
    disc(m, (x, y, z0), 2, -1, r, face, name, cut)
    m.ring("trim", (x, y, (z0 + z1) / 2), r * 0.62, r * 0.88, abs(z1 - z0) / 2, 10, M.brushed(tuple(int(v * 0.85) for v in c)), 2, name, only=["up"])
    disc(m, (x, y, z1), 2, 1, r, face, name, cut)


# ---------------------------------------------------------------- the blocks

def bores(m, f, b, deck):
    """The cylinders' open tops, let into the deck."""
    for z in b.zs:
        m.ring("trim", (0, deck - 0.22, z), f.bore, f.bore + 0.12, 0.21, 10, M.brushed((128, 131, 138), edged=False), 1, "liner", "liner%s" % f.bore, only=("down",))
        P.roundel(m, "trim", (0, deck - 0.43, z), 1, 1, f.bore + 0.06, M.void, "bore", "bore%s" % f.bore)


def deck_bolts(f, b, x):
    out = []
    for i in range(len(b.zs) + 1):
        z = b.zs[0] - f.pitch / 2 + i * f.pitch
        z = min(max(z, b.z0 + 0.4), b.z1 - 0.4)
        out += [(-x, z), (x, z)]
    return out


def crankcase(m, f, mat, top):
    """The bottom half of a block: walls round the crank, open underneath, and its back plate."""
    h, x, L = f.h, f.half, f.L
    sides = M.on(mat, plugs(f.zs if f.kind != "flat" else (), 2.55))
    for s in (-1, 1):
        a, b = sorted((s * x, s * (x - 0.45)))
        m.box("body", a, 1.4, -h, b, top, h, {"*": mat, "east": sides, "west": sides}, name="engine_block")
        m.box("trim", s * x - 0.22, 1.12, -h - 0.08, s * x + 0.22, 1.42, h + 0.08, M.steel, name="pan_rail")
        # its mount, and the ribs that hold it
        lo, hi = sorted((s * x, s * (x + 0.45)))
        m.box("body", lo, 1.7, -1.1, hi, 2.9, 0.7, mat, name="engine_mount")
        for z in (-0.7, 0.3):
            bolt(m, s * (x + 0.5), 2.3, z, 0, 0.22)
    for z in (-h, h - 0.45):
        m.box("body", -x + 0.45, 1.4, z, x - 0.45, top, z + 0.45, mat, name="engine_block")
        m.box("trim", -x, 1.12, z + 0.02, x, 1.42, z + 0.43, M.steel, name="pan_rail")
    # what the crank hangs from, between one cylinder and the next
    for a, b in zip(f.zs, f.zs[1:]):
        z = (a + b) / 2
        m.box("trim", -x + 0.45, AXIS, z - 0.16, x - 0.45, top, z + 0.16, M.iron, name="main_web")
    bell(m, h, min(x + 0.55, 2.5), mat)


def bell(m, z, x, mat):
    """The plate on the back of it that a gearbox bolts to."""
    m.box("body", -x, 1.6, z, x, 4.0, z + 0.15, mat, name="bell_plate")
    m.box("body", -x * 0.72, 0.8, z, x * 0.72, 4.8, z + 0.13, mat, name="bell_plate")
    for s in (-1, 1):
        for xx, y in ((x - 0.3, 1.9), (x - 0.3, 3.7), (x * 0.72 - 0.25, 1.05), (x * 0.72 - 0.25, 4.55)):
            bolt(m, s * xx, y, z + 0.15, 2, 0.17)


def block(m, f):
    if f.kind == "rotary":
        return block_rotary(m, f)
    mat = paint
    if f.kind == "inline":
        b = f.banks[0]
        crankcase(m, f, mat, b.deck - 0.5)
        face = holes(b, bolted(b, M.brushed((158, 161, 168)), deck_bolts(f, b, f.half - 0.32), 0.15, (52, 54, 60)), [(0, z) for z in b.zs], f.bore, (212, 215, 222))
        m.box("body", -f.half, b.deck - 0.5, -f.h, f.half, b.deck - 0.02, f.h, mat, name="engine_block", only=SIDES)
        m.box("trim", -f.half, b.deck - 0.5, -f.h, f.half, b.deck, f.h, face, name="deck", only=("up",))
        bores(m, f, b, b.deck)
        if f.diesel:
            m.box("trim", -f.half - 1.4, 2.6, -f.h + 0.6, -f.half, 4.6, f.L * 0.12, CAST, name="injection_pump")
            for i in range(f.n):
                bolt(m, -f.half - 0.7, 4.75, -f.h + 1.1 + i * (f.L * 0.62 - 1.0) / f.n, 1, 0.2, BRASS)
    elif f.kind == "vee":
        crankcase(m, f, mat, 3.0)
        m.box("body", -f.half, 3.0, -f.h, f.half, 3.4, f.h, mat, name="engine_block")
        m.box("body", -1.7, 3.2, -f.h + 0.4, 1.7, 4.75 + f.tall, f.h - 0.4, mat, name="valley")
        for b in f.banks:
            with b(m):
                m.box("body", -1.5, 4.0, b.z0 + 0.1, 1.5, b.deck - 0.5, b.z1 - 0.1, mat, name="cylinder_bank")
                face = holes(b, bolted(b, M.brushed((158, 161, 168)), deck_bolts(f, b, 1.32), 0.15, (52, 54, 60)), [(0, z) for z in b.zs], f.bore, (212, 215, 222))
                m.box("body", -1.6, b.deck - 0.5, b.z0 + 0.05, 1.6, b.deck - 0.02, b.z1 - 0.05, mat, name="cylinder_bank", only=SIDES)
                m.box("trim", -1.6, b.deck - 0.5, b.z0 + 0.05, 1.6, b.deck, b.z1 - 0.05, face, name="deck", only=("up",))
                bores(m, f, b, b.deck)
    else:
        crankcase(m, f, mat, 3.8)
        m.box("body", -f.half, 3.8, -f.h, f.half, 4.2, f.h, mat, name="engine_block")
        m.box("trim", -0.12, 4.2, -f.h + 0.1, 0.12, 4.32, f.h - 0.1, M.steel, name="case_seam")
        m.box("body", -1.6, 4.2, 1.4 - f.h, 1.6, 4.85, f.h - 1.4, mat, name="valley")
        for b in f.banks:
            with b(m):
                for z in b.zs:  # each cylinder in its own jacket of fins
                    P.tube(m, "body", (0, 4.7, z), (0, b.deck - 0.35, z), 1.28, slatted, 10, "cylinder", "barrel%d" % b.s)
                face = holes(b, M.brushed((158, 161, 168)), [(0, z) for z in b.zs], f.bore, (212, 215, 222))
                m.box("body", -1.25, b.deck - 0.4, b.z0 + 0.1, 1.25, b.deck - 0.02, b.z1 - 0.1, mat, name="cylinder_bank", only=SIDES)
                m.box("trim", -1.25, b.deck - 0.4, b.z0 + 0.1, 1.25, b.deck, b.z1 - 0.1, face, name="deck", only=("up",))
                bores(m, f, b, b.deck)


def slatted(F, rgba):
    """Cooling fins round a cylinder that lies on its side."""
    paint(F, rgba)
    t = np.mod(np.abs(F.x), 0.5)
    rgba[t < 0.25, :3] *= 0.42


def trochoid(R=1.9, e=0.28, n=20, grow=0.0):
    """The waisted hole a rotor turns in, long way up."""
    out = []
    for i in range(n):
        a = 2 * math.pi * i / n
        r = np.array([e * math.sin(3 * a) + R * math.sin(a), e * math.cos(3 * a) + R * math.cos(a)])
        k = np.linalg.norm(r)
        out.append(r * (k + grow) / k)
    return out


PLATES = ((-0.7, 0.1), (1.6, 2.4))  # iron end plates: the middle and the back
HOUSINGS = ((-2.15, -0.75), (0.15, 1.55))


def outline(m, bone, pts, z0, z1, r, mat, name, y):
    for p, q in zip(pts, pts[1:] + pts[:1]):
        d = (q - p) / np.linalg.norm(q - p) * 0.06
        m.rod(bone, (p[0] - d[0], p[1] - d[1] + y, (z0 + z1) / 2), (q[0] + d[0], q[1] + d[1] + y, (z0 + z1) / 2), (r, (z1 - z0) / 2), mat, name)


def plate(m, bone, z, sign, mat, name, y, grow=0.42, cut=None):
    """A flat plate the shape of the housings' outside."""
    pts = [(p[0], p[1] + y, z) for p in trochoid(grow=grow)]
    # (the waist is hollow, and a panel can't be: its two lobes are pieces of their own)
    top = [p for p in pts if p[1] >= y - 0.7]
    low = [p for p in pts if p[1] <= y + 0.7]
    for part in (top, low):
        m.panel(bone, part, mat, out=(0, 0, sign), name=name, cut=cut)


def block_rotary(m, f):
    """Two housings and the iron plates between and behind them, open at the front."""
    y = f.axis
    inside = trochoid(grow=0.2)
    for z0, z1 in HOUSINGS:
        outline(m, "body", inside, z0, z1, 0.2, paint, "rotor_housing", y)
    for z0, z1 in PLATES:
        outline(m, "trim", trochoid(grow=0.24), z0, z1, 0.18, M.iron, "end_plate", y)

        def ports(F, rgba):
            M.brushed((112, 115, 122))(F, rgba)
            d = np.hypot(F.x + 1.25, (F.y - y - 0.5) * 0.6)
            rgba[d < 0.42, :3] = (16, 16, 18)
        plate(m, "trim", z0, -1, ports, "end_plate", y, 0.1)
        plate(m, "trim", z1, 1, ports, "end_plate", y, 0.1)
    for z in (-1.45, 0.85):
        m.box("trim", 1.75, 1.9, z - 0.5, 2.9, 2.9, z + 0.5, M.iron, name="exhaust_port")
        m.box("trim", 2.85, 1.75, z - 0.6, 3.05, 3.05, z + 0.6, M.steel, name="exhaust_port")
    m.box("body", -2.0, 0.75, -2.1, 2.0, 1.2, 2.35, paint, name="engine_foot")
    bell(m, 2.4, 2.4, paint)


# ---------------------------------------------------------------- cranks, rods and pistons

def crank(m, f, mat, r=0.62, web=0.24, counter=0.84, drilled=False):
    h, y = f.h, f.axis
    if f.kind == "rotary":
        return eccentric(m, f, mat)
    m.rod("trim", (0, y, -h), (0, y, h + 0.12), 0.34, mat, "crankshaft", square=False, ends=False)
    P.tube(m, "trim", (0, y, -h - 0.62), (0, y, -h + 0.1), 0.38, mat, 10, "crankshaft", "cranknose")
    m.box("trim", -0.1, y + 0.32, -h - 0.55, 0.1, y + 0.46, -h - 0.05, BRASS, name="crank_key")
    P.tube(m, "trim", (0, y, h + 0.12), (0, y, h + 0.26), 0.62, mat, 10, "crankshaft", "crankend")
    p = f.pitch
    webs = M.on(mat, lambda F, c: hole(F, c, y)) if drilled else mat
    for z, t in zip(f.zs, f.throws):
        with m.placed((0, 0, t), (0, y, 0)):
            wide = min(p * 0.27, 0.62)
            m.box("trim", -0.27, y + r - 0.52, z - wide + 0.02, 0.27, y + r + 0.02, z + wide - 0.02, BRIGHT, name="crank_pin")
            for s in (-1, 1):
                a, b = sorted((z + s * wide, z + s * (wide + web)))
                m.box("trim", -0.36, y - 0.1, a, 0.36, y + r + 0.12, b, webs, name="crank_web")
                m.box("trim", -0.72, y - counter, a, 0.72, y + 0.1, b, webs, name="counterweight")
    for a, b in zip(f.zs, f.zs[1:]):  # the caps that hold it up
        z = (a + b) / 2
        m.box("trim", -0.95, y - 0.55, z - 0.16, 0.95, y - 0.02, z + 0.16, CAST, name="main_cap")
        for x in (-0.72, 0.72):
            bolt(m, x, y - 0.6, z, 1, 0.14)


def hole(F, rgba, y):
    if abs(F.n[2]) > 0.6:
        c = F.cube
        mid = (c.lo + c.hi) / 2 - c.pivot
        d = np.linalg.norm(F.L - c.pivot - mid, axis=-1)
        rgba[d < 0.24, :3] = (40, 41, 45)


def eccentric(m, f, mat):
    y = f.axis
    P.tube(m, "trim", (0, y, -f.h - 0.75), (0, y, f.h + 0.2), 0.45, mat, 10, "crankshaft", "eshaft")
    P.tube(m, "trim", (0, y, f.h + 0.12), (0, y, f.h + 0.26), 0.62, mat, 10, "crankshaft", "crankend")
    for (z0, z1), s in zip(HOUSINGS, (1, -1)):
        P.tube(m, "trim", (0.0, y + s * 0.28, z0 + 0.2), (0.0, y + s * 0.28, z1 - 0.2), 0.78, BRIGHT, 12, "eccentric", "eccentric")


def rods(m, f, mat, ends=BRIGHT):
    """From below: each rod's big end round its pin, and as much of the rod as there is before the bore."""
    y, r = f.axis, 0.62
    for i, (z, t) in enumerate(zip(f.zs, f.throws)):
        px, py = -r * 0.62 * math.sin(math.radians(t)), y + r * 0.62 * math.cos(math.radians(t))
        for k, b in enumerate(f.banks):
            zz = z + (0 if len(f.banks) == 1 else (-0.17 if k == 0 else 0.17))
            wide = 0.22 if len(f.banks) == 1 else 0.15
            tx, ty = b.at(0, b.deck - 0.6)
            d = np.array([tx - px, ty - py])
            L = np.linalg.norm(d)
            d = d / max(L, 1e-3)
            if L > 0.62:
                m.rod("trim", (px + d[0] * 0.4, py + d[1] * 0.4, zz), (tx, ty, zz), (0.24, wide * 0.7), mat, "rod")
            n = np.array([-d[1], d[0]])
            m.rod("trim", (px - n[0] * 0.56, py - n[1] * 0.56, zz), (px + n[0] * 0.56, py + n[1] * 0.56, zz), (0.42, wide), mat, "rod_end")
            for s in (-1, 1):  # its cap's bolts
                at = (px + s * n[0] * 0.44 - d[0] * 0.46, py + s * n[1] * 0.44 - d[1] * 0.46)
                m.rod("trim", (at[0] - d[0] * 0.07, at[1] - d[1] * 0.07, zz), (at[0] + d[0] * 0.07, at[1] + d[1] * 0.07, zz), 0.11, ends, "rod_bolt")


def crown(kind):
    """A piston's top: valve reliefs, a dome, a dish or a diesel's bowl."""
    c = {"cast": (146, 148, 154), "high": (176, 179, 186), "forged": (150, 156, 172), "race": (222, 186, 98), "diesel": (120, 122, 128), "diesel_forged": (134, 130, 124)}[kind]

    def f(F, rgba):
        q = F.P - F.cube.pivot_mid
        d = np.linalg.norm(q, axis=-1)
        R = F.w / 2
        rgba[..., :3] = M.col(c) * (1 + 0.05 * np.sin(d * 15))[..., None]
        rgba[d > R * 0.86, :3] *= 0.66
        x, z = F.a - F.w / 2, F.b - F.h / 2
        if kind == "forged":
            rgba[d < R * 0.62, :3] *= 0.62
            rgba[(d >= R * 0.62) & (d < R * 0.74), :3] *= 1.2
        elif kind.startswith("diesel"):
            rgba[d < R * 0.56, :3] = (46, 45, 46)
            rgba[d < R * 0.2, :3] = M.col(c) * 0.85
            rgba[(d >= R * 0.56) & (d < R * 0.68), :3] *= 1.25
        else:  # a relief for each valve
            for s in (-1, 1):
                rgba[np.hypot(x - s * R * 0.52, z) < R * 0.34, :3] *= 0.70
    return f


def pistons(m, f, kind):
    """In their bores, each as far up as its crank throw has it."""
    for b in f.banks:
        with b(m):
            for i, z in enumerate(b.zs):
                up = 0.5 + 0.5 * math.cos(math.radians(f.throws[i] - b.rot * 2))
                y = b.deck - 0.34 + 0.27 * up
                P.roundel(m, "trim", (0, y, z), 1, 1, f.bore - 0.02, crown(kind), "piston", "piston%d" % round(f.bore * 100))
                if kind == "high" or kind == "race":
                    P.tube(m, "trim", (0, y, z), (0, y + (0.10 if kind == "high" else 0.16), z), f.bore * 0.52, BRIGHT if kind == "high" else GOLDEN, 8, "piston_dome", "dome%d" % round(f.bore * 100))


def rotors(m, f, c, light=False):
    """Fat triangles with bowed sides, one to a housing."""
    y = f.axis
    for i, (z0, z1) in enumerate(HOUSINGS):
        turn, cy = (90, y + 0.28) if i == 0 else (270, y - 0.28)
        pts = []
        R, bow = 1.68, 1.18
        for k in range(12):
            a = math.radians(turn + k * 30)
            q = (k % 4) / 4.0
            r = 1 / ((1 - 2 * abs(q - 0.5)) / bow + 2 * abs(q - 0.5) / R)
            pts.append((r * math.cos(a), cy + r * math.sin(a)))

        def face(F, rgba, cy=cy):
            d = np.hypot(F.x, F.y - cy)
            rgba[..., :3] = M.col(c) * (1 + 0.05 * np.sin(d * 12))[..., None]
            rgba[d < 0.86, :3] = (62, 64, 70)
            rgba[(d >= 0.86) & (d < 1.0), :3] = (206, 209, 216)
            a = np.arctan2(F.y - cy, F.x)
            if light:
                rgba[(d > 1.08) & (d < 1.32) & (np.mod(a * 9 / (2 * math.pi), 1.0) < 0.5), :3] = (48, 49, 54)
        for z, s in ((z0 + 0.14, -1), (z1 - 0.14, 1)):
            m.panel("trim", [(px, py, z) for px, py in pts], face, out=(0, 0, s), name="rotor", cut=lambda F, cy=cy: np.hypot(F.x, F.y - cy) > 0.80)
        for (ax, ay), (bx, by) in zip(pts, pts[1:] + pts[:1]):
            m.panel("trim", [(ax, ay, z0 + 0.14), (bx, by, z0 + 0.14), (bx, by, z1 - 0.14), (ax, ay, z1 - 0.14)], M.brushed(tuple(int(v * 0.9) for v in c)),
                    out=((ax + bx) / 2, (ay + by) / 2 - cy, 0), name="rotor")


def seals(m, f, c):
    """Along each rotor's three edges, and round its faces."""
    y = f.axis
    for i, (z0, z1) in enumerate(HOUSINGS):
        turn, cy = (90, y + 0.28) if i == 0 else (270, y - 0.28)
        for k in range(3):
            a = math.radians(turn + k * 120)
            x, yy = 1.70 * math.cos(a), cy + 1.70 * math.sin(a)
            m.box("trim", x - 0.13, yy - 0.13, z0 + 0.05, x + 0.13, yy + 0.13, z1 - 0.05, M.flat(c, 0.03, edged=False), rot=(0, 0, math.degrees(a)), name="apex_seal")
        for k in range(12):
            a, b = [math.radians(turn + (k + q) * 30) for q in (0, 1)]
            rr = [1 / ((1 - 2 * abs(((k + q) % 4) / 4.0 - 0.5)) / 1.18 + 2 * abs(((k + q) % 4) / 4.0 - 0.5) / 1.68) * 0.92 for q in (0, 1)]
            m.rod("trim", (rr[0] * math.cos(a), cy + rr[0] * math.sin(a), z0 + 0.11), (rr[1] * math.cos(b), cy + rr[1] * math.sin(b), z0 + 0.11), 0.05, M.flat(c, 0.03, edged=False), "side_seal")


# ---------------------------------------------------------------- the pan

def oil_pan(m, f, kind):
    h, w = f.h, f.half
    mat = {"stock": f.pan, "deep": fins((172, 175, 181), (112, 115, 121), 0.8), "dry": M.brushed((150, 153, 160))}[kind]
    y1 = 0.95 if f.kind == "rotary" else 1.3
    if kind == "dry":
        m.box("trim", -w * 0.86, 0.45, -h + 0.5, w * 0.86, y1, h - 0.4, mat, name="oil_pan")
        # its pump, driven off the front of the crank; and its tank, at the back
        m.box("trim", -w - 0.9, 0.5, -h + 0.4, -w * 0.86, 1.6, -h + 2.4, {"*": BLUED}, name="oil_pump")
        for i in range(3):
            m.box("trim", -w - 1.0, 0.42, -h + 0.55 + i * 0.62, -w * 0.84, 1.68, -h + 0.75 + i * 0.62, BLACK, name="oil_pump")
        P.tube(m, "trim", (-w - 0.95, 1.6, h - 1.2), (-w - 0.95, 4.6, h - 1.2), 0.8, BRIGHT, 10, "oil_tank", "oiltank")
        P.tube(m, "trim", (-w - 0.95, 4.6, h - 1.2), (-w - 0.95, 4.95, h - 1.2), 0.45, RED, 8, "oil_cap", "oilcap")
        for a, b in (((-w - 0.6, 1.0, -h + 2.3), (-w - 0.75, 1.0, h - 1.4)), ((-w - 0.75, 1.0, h - 1.4), (-w - 0.95, 1.7, h - 1.2))):
            m.rod("trim", a, b, 0.2, M.flat((58, 60, 66), 0.05, edged=False), "oil_line")
        for at, c in (((-w - 0.6, 1.0, -h + 2.5), (40, 84, 200)), ((-w - 0.77, 1.05, h - 1.6), (204, 40, 40))):
            m.box("trim", at[0] - 0.27, at[1] - 0.27, at[2] - 0.2, at[0] + 0.27, at[1] + 0.27, at[2] + 0.2, M.flat(c, 0.03), name="fitting")
    else:
        low = -0.9 if kind == "deep" else -0.5
        m.box("trim", -w * 0.82, 0.0, -h + 0.6, w * 0.82, y1, h - 1.4, mat, name="oil_pan")
        m.box("trim", -w * (0.9 if kind == "deep" else 0.7), low, h - (4.8 if kind == "deep" and f.L > 6.5 else 3.6), w * (0.9 if kind == "deep" else 0.7), y1 - 0.02, h - 0.8, mat, name="oil_pan")
        bolt(m, w * 0.4, low + 0.4, h - 0.74, 2, 0.24, BRASS)
        P.tube(m, "trim", (w, 1.95, -h * 0.3 - 1.0), (w + 1.2, 1.95, -h * 0.3 - 1.0), 0.72, M.flat((226, 226, 220), 0.03) if kind == "stock" else M.flat((40, 74, 150), 0.03), 8, "oil_filter", "oil_filter")
        m.rod("trim", (-w - 0.15, 1.9, h - 1.7), (-w - 0.6, 5.4, h - 1.2), 0.11, M.steel, "dipstick")
        m.box("trim", -w - 0.9, 5.3, h - 1.5, -w - 0.3, 5.8, h - 0.9, M.flat((240, 206, 40), 0.03), name="dipstick")
    m.box("trim", -w * 0.95, y1 - 0.12, -h + 0.05, w * 0.95, y1 + 0.02, h - 0.05, {"*": M.steel, "up": M.flat((40, 41, 45), 0.05)}, name="oil_pan")


# ---------------------------------------------------------------- heads and what's on them

def gasket(m, f, c, ring, thick=0.09):
    base = M.flat(c, 0.05, edged=False)
    for b in f.banks:
        with b(m):
            face = holes(b, base, [(0, z) for z in b.zs], f.bore + 0.04, ring, 0.16)
            m.box("trim", -b.hw - 0.09, b.deck, b.z0 - 0.02, b.hw + 0.09, b.deck + thick, b.z1 + 0.02, {"*": base, "up": face}, name="head_gasket", only=("up", "north", "south", "east", "west"))


def heads(m, f, kind):
    side = {"iron": IRON, "aluminum": ALU, "ported": BRIGHT, "four_valve": M.brushed((188, 192, 202))}[kind]
    port = {"iron": M.iron, "aluminum": CAST, "ported": GOLDEN, "four_valve": RED}[kind]
    text = {"iron": "", "aluminum": "ALU", "ported": "PORTED", "four_valve": "4V"}[kind]
    low, high = 0.18, 0.78
    for b in f.banks:
        with b(m):
            y0, y1 = b.deck + 0.05, b.top
            spots = [(x * b.hw * (0.42 if kind != "four_valve" else 0.46), z + d * f.pitch) for z in b.zs for x in (-1, 1) for d in ((0,) if kind != "four_valve" else (-0.2, 0.2))]

            def top(F, rgba, b=b, spots=spots):
                side(F, rgba)
                x, z = b.local(F)
                tray = (np.abs(x) < b.hw * 0.78) & (z > b.z0 + 0.35) & (z < b.z1 - 0.35)
                rgba[tray, :3] *= 0.72
                for sx, sz in spots:
                    d = np.hypot(x - sx, z - sz)
                    rgba[d < 0.26, :3] = (196, 176, 118)
                    rgba[d < 0.13, :3] = (30, 30, 33)
            outer = M.on(side, M.letters(text, (52, 54, 60) if kind != "iron" else (150, 152, 158))) if text else side
            m.box("trim", -b.hw, y0, b.z0, b.hw, y1, b.z1, {"*": side, "up": top, "east" if b.s > 0 else "west": outer}, name="cylinder_head")
            k = b.hh / 1.4
            for z in b.zs:
                for d in ((0,) if kind != "four_valve" else (-0.24, 0.24)):
                    zz, half = z + d * f.pitch, 0.44 if kind != "four_valve" else 0.24
                    m.box("trim", *sorted((b.s * b.hw, b.s * (b.hw + 0.65)))[:1], b.deck + low * k, zz - half, sorted((b.s * b.hw, b.s * (b.hw + 0.65)))[1], b.deck + high * k, zz + half,
                          {"*": port, "east" if b.s > 0 else "west": M.on(port, inset)}, name="exhaust_port")
                    a, c = sorted((-b.s * b.hw, -b.s * (b.hw + 0.5)))
                    m.box("trim", a, b.deck + (low + 0.12) * k, zz - half, c, b.deck + (high + 0.1) * k, zz + half, {"*": side, "west" if b.s > 0 else "east": M.on(side, inset)}, name="intake_port")
                if f.diesel:
                    m.rod("trim", (-b.hw * 0.72, y1 + 0.35, z), (-b.hw - 0.9, 4.7, z * 0.5 - f.h * 0.35), 0.1, M.steel, "injector_line")
                    m.box("trim", -b.hw * 0.72 - 0.2, y1 - 0.1, z - 0.2, -b.hw * 0.72 + 0.2, y1 + 0.5, z + 0.2, M.steel, name="injector", share="injector")
                else:
                    x = b.s * (b.hw - 0.3)
                    # (on a bone of its own: in a car they come out one by one, and the game draws them)
                    m.rod("leaf_trim", (x, b.deck + b.hh * 0.72, z), (x + b.s * 0.7, b.top + 0.18, z), 0.13, M.flat((236, 236, 230), 0.02, edged=False), "spark_plug", share="plug")
            for x, z in deck_bolts(f, b, b.hw - 0.22):
                m.box("trim", x - 0.15, b.top, z - 0.15, x + 0.15, b.top + 0.14, z + 0.15, M.steel if kind != "iron" else M.iron, name="head_bolt", share="headbolt")


def facing(mat, left):
    """Lettering on top of something, to be read from its left or its right."""
    def f(F, rgba):
        mat(F, rgba if left else rgba[::-1, ::-1])
    return f


def inset(F, rgba):
    """The dark mouth of a port."""
    e = min(0.2, F.w * 0.3, F.h * 0.3)
    rgba[(F.a > e) & (F.a < F.w - e) & (F.b > e) & (F.b < F.h - e), :3] = (18, 18, 20)


def cam(m, f, mat, lobe, big):
    """Along the top of each head, in its bearing caps."""
    for b in f.banks:
        with b(m):
            m.rod("trim", (0, b.cam, b.z0 - 0.1), (0, b.cam, b.z1 - 0.3), 0.15, mat, "camshaft", square=False)
            for i, z in enumerate(b.zs):
                for d, t in ((-0.22, i * 97 + 20), (0.22, i * 97 + 130)):
                    with m.placed((0, 0, t), (0, b.cam, 0)):
                        zz = z + d * f.pitch
                        m.box("trim", -0.2, b.cam - 0.2, zz - 0.13, 0.2, b.cam + big, zz + 0.13, lobe, name="cam_lobe", share="lobe")
            for i in range(len(b.zs) + 1):
                z = min(max(b.zs[0] + (i - 0.5) * f.pitch, b.z0 + 0.25), b.z1 - 0.5)
                m.box("trim", -0.52, b.top, z - 0.14, 0.52, b.cam + 0.02, z + 0.14, ALU, name="cam_cap", share="camcap")


def valves(m, f, spring, cap, twin=None):
    """A pair of springs for each cylinder, their retainers, and the rockers the cam works them by."""
    for b in f.banks:
        with b(m):
            for z in b.zs:
                for s in (-1, 1):
                    x, zz = s * b.hw * 0.56, z - s * 0.22 * f.pitch
                    P.tube(m, "trim", (x, b.top, zz), (x, b.top + 0.36, zz), 0.27, coil(spring, b.rot), 8, "valve_spring", "spring%d" % b.s)
                    if twin is not None:
                        m.ring("trim", (x, b.top + 0.07, zz), 0.27, 0.34, 0.07, 8, twin, 1, "valve_spring", "springfoot")
                    P.tube(m, "trim", (x, b.top + 0.36, zz), (x, b.top + 0.45, zz), 0.23, cap, 8, "retainer", "retainer")
                    m.rod("trim", (x * 1.12, b.top + 0.52, zz), (s * 0.18, b.top + 0.44, zz), (0.07, 0.13), cap, "rocker")


def coil(c, lean=0.0):
    """A spring's turns, on a tube that stands up in a bank leaning `lean` degrees."""
    c, t = M.col(c), math.radians(lean)

    def f(F, rgba):
        up = F.y * math.cos(t) - F.x * math.sin(t)
        rgba[..., :3] = np.where((np.mod(up, 0.5) < 0.25)[..., None], c, c * 0.35)
    return f


# ---------------------------------------------------------------- at the ends of it

def timing(m, f, kind):
    """From the crank up to the cams, and the pulleys and belt in front of it all."""
    h, y = f.h, f.axis
    ends = [b.at(0, b.cam) for b in f.banks]
    z, big = -h, 0.74 if f.bike else 1.0  # (there's a tank just over a motorcycle's)

    def flat(x, yy, wide, deep):
        """A rod's two halves, for one that's wide across the front of the engine. (One that's nearly upright has them the other way round.)"""
        return (deep, wide) if f.bike and abs(yy - y) > 0.9 * np.hypot(x, yy - y) else (wide, deep)
    if kind == "chain":
        # it runs in oil, behind a cover
        cover = M.brushed((176, 179, 186))
        for x, yy in ends:
            m.rod("trim", (0, y, z - 0.18), (x, yy, z - 0.18), flat(x, yy, 0.78 * big, 0.17), cover, "timing_cover")
            P.tube(m, "trim", (x, yy, z - 0.38), (x, yy, z), 0.82 * big, cover, 12, "timing_cover", "timingcover%s" % big)
            for q in (0.3, 0.6):
                for s in (-1, 1):
                    d = np.array([x, yy - y]) / np.hypot(x, yy - y)
                    bolt(m, x * q - s * d[1] * 0.62 * big, y + (yy - y) * q + s * d[0] * 0.62 * big, z - 0.4, 2, 0.13)
        P.tube(m, "trim", (0, y, z - 0.36), (0, y, z), 1.12 * big, cover, 12, "timing_cover", "timingcoverlow%s" % big)
    elif kind == "belt":
        cog(m, 0, y, z - 0.34, z - 0.04, 0.5, (150, 153, 160), 12)
        for x, yy in ends:
            cog(m, x, yy, z - 0.34, z - 0.04, 0.78 * big, (62, 64, 70), 20, 5)
            d = np.array([x, yy - y])
            d = d / np.linalg.norm(d)
            for s in (-1, 1):
                a, b = (-s * d[1] * 0.52, y + s * d[0] * 0.52), (x - s * d[1] * 0.80 * big, yy + s * d[0] * 0.80 * big)
                m.rod("trim", (*a, z - 0.19), (*b, z - 0.19), flat(x, yy, 0.06, 0.16), M.on(M.rubber, M.slats((24, 24, 26), (52, 52, 56), 0.5, 0.25, vertical=True)), "timing_belt")
            P.tube(m, "trim", (x * 0.5 + d[1] * 0.75, (y + yy) / 2 - d[0] * 0.75, z - 0.34), (x * 0.5 + d[1] * 0.75, (y + yy) / 2 - d[0] * 0.75, z), 0.3, BRIGHT, 8, "tensioner", "tensioner")
    else:
        gold = (218, 178, 88)
        cog(m, 0, y, z - 0.38, z - 0.04, 0.58, (150, 153, 160), 12)
        for x, yy in ends:
            L = np.hypot(x, yy - y)
            idlers = 2 if f.bike else 1  # that fill what's between
            r = (L - 0.52 - 0.8 * big) / 2 / idlers * 1.04
            for i in range(idlers):
                k = 0.52 + r * 0.97 * (2 * i + 1)
                cog(m, x * k / L, y + (yy - y) * k / L, z - 0.38, z - 0.04, max(r, 0.4), (176, 179, 186), 0, 5)
            cog(m, x, yy, z - 0.38, z - 0.04, 0.86 * big, gold, 22, 6)
    if f.bike:
        return
    C.pulleys(m, z - 0.36, (1.8 if f.kind == "rotary" else f.w * 0.4), y, 5.4 + f.tall if f.kind == "inline" else 4.6 if f.kind == "flat" else 5.2)


def flywheel(m, f, kind):
    z0 = f.h + 0.15
    z1 = z0 + {"heavy": 0.62, "stock": 0.42, "light": 0.3}[kind]
    c = {"heavy": (92, 95, 102), "stock": (142, 145, 152), "light": (192, 196, 204)}[kind]
    y, R = max(f.axis, 2.8), 2.0
    face = ringed(c, [(0.50, 0.86, 1.16 if kind != "light" else 1.05), (0.86, 0.90, 0.6)], 0.20, (54, 56, 62))

    def dress(F, rgba):
        face(F, rgba)
        q = F.P - F.cube.pivot_mid
        d, a = np.linalg.norm(q, axis=-1), np.arctan2(q[..., 1], q[..., 0])
        rgba[(np.abs(d - 0.62) < 0.13) & (np.abs(np.mod(a * 8 / (2 * math.pi), 1.0) - 0.5) < 0.2), :3] = (214, 217, 224)
        if kind == "stock":
            rgba[(np.abs(d - 0.97) < 0.12) & (np.abs(np.mod(a * 6 / (2 * math.pi), 1.0) - 0.5) < 0.10), :3] = (40, 41, 45)

    def cut(d, a):
        gone = (d > R * 0.94) & (np.mod(a * 44 / (2 * math.pi), 1.0) < 0.45)
        if kind == "light":
            gone |= (np.hypot(d - 1.22, 0) < 0.24) & (np.abs(np.mod(a * 8 / (2 * math.pi), 1.0) - 0.5) < 0.24)
        return gone
    disc(m, (0, y, z1), 2, 1, R, dress, "flywheel", cut)
    m.ring("trim", (0, y, (z0 + z1) / 2), R * 0.7, R * 0.93, (z1 - z0) / 2, 18, M.brushed(tuple(int(v * 0.8) for v in c)), 2, "flywheel", "flywheelrim", only=["up"])
    disc(m, (0, y, z0 + 0.02), 2, -1, R, face, "flywheel", cut)


def covers(m, f, kind):
    for i, b in enumerate(f.banks):
        with b(m):
            z0, z1 = b.z0 + (0.2 if f.kind == "inline" else 0.3), b.z1 - (0.2 if f.kind == "inline" else 0.3)
            y, w = b.top, b.cw
            y1 = y + b.ch + (0.22 if kind == "tall" and f.kind != "flat" else 0.0)
            m.box("trim", -w - 0.15, y - 0.03, z0 - 0.12, w + 0.15, y + 0.12, z1 + 0.12, M.steel, name="valve_cover")
            L = z1 - z0
            nb = 3 if L < 8 else 4
            if kind == "coil":
                top = M.on(BLACK, M.slats((52, 53, 58), (32, 33, 36), 1.0, 0.5))
                m.box("trim", -w, y + 0.05, z0, w, y1 - 0.12, z1, {"*": BLACK, "up": top}, name="valve_cover")
                m.rod("trim", (w * 0.62, y1 + 0.02, z0 + 0.3), (w * 0.62, y1 + 0.02, z1 - 0.3), 0.13, M.flat((206, 104, 30), 0.03, edged=False), "coil_loom")
                for z in b.zs:
                    m.box("trim", -0.42, y1 - 0.14, z - 0.36, 0.42, y1 + 0.16, z + 0.36, M.on(M.flat((58, 60, 66), 0.05), M.dots((206, 209, 216), [(0.5, 0.25)], 0.12)), name="coil_pack", share="coilpack")
                    m.rod("trim", (0.4, y1 + 0.02, z), (w * 0.62, y1 + 0.02, z), 0.08, M.flat((206, 104, 30), 0.03, edged=False), "coil_loom")
                continue
            if kind == "chrome":
                m.box("trim", -w, y + 0.05, z0, w, y1 - 0.14, z1, M.chrome, name="valve_cover")
                m.box("trim", -w + 0.3, y1 - 0.14, z0 + 0.3, w - 0.3, y1, z1 - 0.3, M.chrome, name="valve_cover")
            elif kind == "finned":
                m.box("body", -w, y + 0.05, z0, w, y1 - 0.14, z1, paint, name="valve_cover")
                k = 5
                for j in range(k):
                    x = -w + 0.18 + j * (2 * w - 0.36) / (k - 1)
                    m.box("trim", x - 0.1, y1 - 0.14, z0 + 0.25, x + 0.1, y1 + 0.04, z1 - 0.25, BRIGHT, name="cover_fin", share="coverfin")
            else:
                name = f.badge or "OHC"
                stamp = M.on(paint, facing(M.letters(name, (92, 92, 96)), b.s < 0 or f.kind == "inline"))
                m.box("body", -w, y + 0.05, z0, w, y1 - 0.2, z1, paint, name="valve_cover")
                m.box("body", -w + 0.22, y1 - 0.2, z0 + 0.22, w - 0.22, y1, z1 - 0.22, {"*": paint, "up": stamp}, name="valve_cover")
            for j in range(nb):
                z = z0 + 0.45 + j * (L - 0.9) / (nb - 1)
                for s in (-1, 1):
                    m.box("trim", s * (w - 0.02) - 0.13, y + 0.1, z - 0.13, s * (w - 0.02) + 0.13, y + 0.32, z + 0.13, M.steel, name="cover_bolt", share="coverbolt")
            if kind == "tall":
                for z in (z0 + 0.9, z1 - 0.9):
                    P.tube(m, "trim", (-b.s * w * 0.45, y1, z), (-b.s * w * 0.45, y1 + 0.5, z), 0.4, M.chrome, 8, "breather", "breather")
            elif i == 0:
                P.tube(m, "trim", (0, y1, z0 + 0.95), (0, y1 + 0.32, z0 + 0.95), 0.42, BLACK, 8, "oil_cap", "oil_cap")


def ports(m, f, kind):
    """What closes up a rotary: its front plate, the bolts right through it, and the ways in."""
    y = f.axis
    outline(m, "trim", trochoid(grow=0.24), -2.75, -2.2, 0.18, M.iron, "end_plate", y)
    plate(m, "trim", -2.75, -1, coated((92, 95, 101)), "end_plate", y, 0.1)
    plate(m, "trim", -2.2, 1, M.iron, "end_plate", y, 0.1)
    for x, yy in ((-1.7, 1.35), (1.7, 1.35), (-1.7, 4.7), (1.7, 4.7), (-2.05, 3.0), (2.05, 3.0)):
        m.rod("trim", (x, yy, -2.95), (x, yy, 2.45), 0.14, M.steel, "tension_bolt")
    c = {"side": CAST, "bridge": M.flat((46, 96, 190), 0.05), "peripheral": RED}[kind]
    for z in ((-2.45, -0.3, 2.0) if kind != "peripheral" else (-1.45, 0.85)):
        r = 0.42 if kind == "side" else 0.55
        m.box("trim", -3.0, 3.7 - r, z - r, -1.75, 3.7 + r, z + r, {"*": c, "west": M.on(c, inset)}, name="intake_port")
        if kind != "side":
            m.box("trim", -3.12, 3.7 - r - 0.15, z - r - 0.15, -2.92, 3.7 + r + 0.15, z + r + 0.15, {"*": BRIGHT, "west": M.on(BRIGHT, inset)}, name="intake_port")
    P.tube(m, "trim", (0, y, -3.0), (0, y, -2.7), 1.0, ALU, 12, "front_cover", "rotaryfront")
    C.pulleys(m, -3.0, 1.8, y, 5.4)


# ---------------------------------------------------------------- by themselves, for their icons

def show_rods(m, mat, ends=BRIGHT):
    for i in range(4):
        x = (i - 1.5) * 1.5
        m.box("trim", x - 0.2, 1.3, -0.22, x + 0.2, 4.2, 0.22, {"*": mat, "north": M.on(mat, groove), "south": M.on(mat, groove)}, name="rod")
        for y, r, k in ((0.85, 0.72, 0.42), (4.45, 0.48, 0.24)):
            m.ring("trim", (x, y, 0), k, r, 0.32, 12, mat, 2, "rod_end", "rodend%s" % r)
        for s in (-1, 1):
            m.box("trim", x + s * 0.6 - 0.13, 0.35, -0.2, x + s * 0.6 + 0.13, 1.35, 0.2, ends, name="rod_bolt", share="showbolt")


def groove(F, rgba):
    rgba[(F.a > F.w * 0.3) & (F.a < F.w * 0.7), :3] *= 0.6


def show_pistons(m, kind):
    side = {"cast": (150, 152, 158), "high": (182, 185, 192), "forged": (150, 158, 178), "race": (196, 199, 206), "diesel": (124, 126, 132), "diesel_forged": (138, 134, 128)}[kind]
    skirt = M.flat((54, 55, 60), 0.05, edged=False) if kind in ("race", "forged") else M.brushed(side)
    for i in range(4):
        x, z = (i % 2 - 0.5) * 3.0, (i // 2 - 0.5) * 3.0
        tall = 1.0 if kind == "race" else 2.2 if kind.startswith("diesel") else 1.6
        P.tube(m, "trim", (x, 0, z), (x, tall, z), 1.12, skirt, 12, "piston_skirt", "pskirt")

        def rings(F, rgba):
            rgba[..., :3] = M.col(side)
            rgba[np.mod(F.b, 0.5) < 0.25, :3] = (40, 41, 45)
        P.tube(m, "trim", (x, tall, z), (x, tall + 1.0, z), 1.24, rings, 12, "piston", "pring")
        P.roundel(m, "trim", (x, tall + 1.03, z), 1, 1, 1.2, crown(kind), "piston", "pcrown")
        if kind in ("high", "race"):
            P.tube(m, "trim", (x, tall + 1.0, z), (x, tall + (1.25 if kind == "high" else 1.4), z), 0.62, BRIGHT if kind == "high" else GOLDEN, 8, "piston_dome", "pdome")
        m.box("trim", x - 0.36, 0.5, z - 1.3, x + 0.36, 1.1, z + 1.3, BRIGHT, name="wrist_pin", share="wrist")


def show_valves(m, spring, cap, twin=None):
    for i in range(4):
        x = (i - 1.5) * 1.7
        P.tube(m, "trim", (x, 0, 0), (x, 0.22, 0), 0.72, M.brushed((170, 173, 180)), 12, "valve", "valvehead")
        P.tube(m, "trim", (x, 0.2, 0), (x, 4.6, 0), 0.16, BRIGHT, 8, "valve", "valvestem")
        P.tube(m, "trim", (x, 2.3, 0), (x, 4.1, 0), 0.56, coil(spring), 10, "valve_spring", "showspring")
        if twin is not None:
            m.ring("trim", (x, 2.34, 0), 0.5, 0.7, 0.14, 10, twin, 1, "valve_spring", "showfoot")
        P.tube(m, "trim", (x, 4.1, 0), (x, 4.35, 0), 0.5, cap, 10, "retainer", "showcap")
        m.rod("trim", (x, 4.75, 0.1), (x, 4.95, -2.0), (0.18, 0.3), cap, "rocker")


def show_seals(m, c):
    mat = M.flat(c, 0.03)
    for i in range(6):
        m.box("trim", (i - 2.5) * 0.9 - 0.18, 0, -2.6, (i - 2.5) * 0.9 + 0.18, 0.55, 2.6, mat, name="apex_seal", share="showseal")
    m.ring("trim", (0, 0.9, 0), 1.6, 1.85, 0.12, 16, mat, 1, "side_seal", "showring")


def show_gasket(m, c, ring):
    gasket(m, FAMILIES["i4"], c, ring, 0.14)


# ---------------------------------------------------------------- which parts there are

RODS = {"stock": (IRON, STEEL), "forged": (BRIGHT, BLACK), "titanium": (TITAN, GOLDEN)}
CRANKS = {"cast": dict(mat=CAST), "forged": dict(mat=BRIGHT), "stroker": dict(mat=BLUED, r=0.70, counter=0.86), "light": dict(mat=M.brushed((190, 194, 204)), web=0.16, counter=0.70, drilled=True)}
GASKETS = {"composite": ((58, 60, 66), (150, 152, 158)), "steel": ((168, 171, 178), (220, 223, 230)), "copper": ((198, 112, 66), (228, 152, 100))}
CAMS = {"economy": (IRON, STEEL, 0.28), "stock": (STEEL, BRIGHT, 0.32), "torque": (BRASS, BRIGHT, 0.34), "sport": (BLUED, BRIGHT, 0.37), "race": (GOLDEN, BRIGHT, 0.42)}
VALVES = {"stock": ((168, 171, 178), STEEL, None), "dual": ((44, 92, 200), BRIGHT, RED), "titanium": ((206, 44, 44), TITAN, GOLDEN)}
SEALS = {"iron": (92, 95, 102), "ceramic": (236, 234, 226)}


def each(fn, alone=None, kind="piston", like="v8"):
    """Made for every block of `kind` (custom.py's variants), and by itself as "one": `alone`, or as it is in a V8."""
    return kind, lambda m, f=None: fn(m, f) if f is not None else alone(m) if alone else fn(m, FAMILIES[like])


PARTS = {"block_" + f.id: ("one", lambda m, f=f: block(m, f)) for f in FAMILIES.values() if f.id not in CAST_ONLY}
PARTS |= {"block_handmade": ("cast", lambda m, f=None: block(m, f or FAMILIES["v8"]))}
PARTS |= {"crank_" + k: each(lambda m, f, a=a: crank(m, f, **a)) for k, a in CRANKS.items()}
PARTS |= {"rods_" + k: each(lambda m, f, a=a: rods(m, f, *a), lambda m, a=a: show_rods(m, *a)) for k, a in RODS.items()}
PARTS |= {"pistons_" + k: each(lambda m, f, k=k: pistons(m, f, k), lambda m, k=k: show_pistons(m, k)) for k in ("cast", "high", "forged", "race")}
PARTS |= {"pistons_" + k: each(lambda m, f, k=k: pistons(m, f, k), lambda m, k=k: show_pistons(m, k), "diesel") for k in ("diesel", "diesel_forged")}
PARTS |= {"oil_pan_" + k: each(lambda m, f, k=k: oil_pan(m, f, k), kind="engine") for k in ("stock", "deep", "dry")}
PARTS |= {"heads_" + k: each(lambda m, f, k=k: heads(m, f, k), kind="head", like="i4") for k in ("iron", "aluminum", "ported", "four_valve")}
PARTS |= {"gasket_" + k: each(lambda m, f, a=a: gasket(m, f, *a), lambda m, a=a: show_gasket(m, *a)) for k, a in GASKETS.items()}
PARTS |= {"cam_" + k: each(lambda m, f, a=a: cam(m, f, *a), like="i4") for k, a in CAMS.items()}
PARTS |= {"valves_" + k: each(lambda m, f, a=a: valves(m, f, *a), lambda m, a=a: show_valves(m, *a)) for k, a in VALVES.items()}
PARTS |= {"timing_" + k: each(lambda m, f, k=k: timing(m, f, k)) for k in ("belt", "chain", "gears")}
PARTS |= {"flywheel_" + k: each(lambda m, f, k=k: flywheel(m, f, k), kind="engine") for k in ("heavy", "stock", "light")}
PARTS |= {"covers_" + k: each(lambda m, f, k=k: covers(m, f, k), like="i4") for k in ("stamped", "finned", "chrome", "tall", "coil")}
PARTS |= {"crank_eccentric": ("one", lambda m: eccentric(m, FAMILIES["rotary"], BRIGHT)),
          "rotors_cast": ("one", lambda m: rotors(m, FAMILIES["rotary"], (122, 125, 132))), "rotors_light": ("one", lambda m: rotors(m, FAMILIES["rotary"], (182, 186, 194), True)),
          **{"seals_" + k: each(lambda m, f, c=c: seals(m, f, c), lambda m, c=c: show_seals(m, c), "rotary") for k, c in SEALS.items()}}
PARTS |= {"ports_" + k: ("one", lambda m, k=k: ports(m, FAMILIES["rotary"], k)) for k in ("side", "bridge", "peripheral")}
