"""What a custom trailer's built from: its frame, and everything that goes on one. The sizes are at the top: a trailer's middle is
the middle of its bed, z back from there, as a whole trailer's is in the game.

Most parts are made once for every frame (the "trailer" kind), from its sizes. What goes on a tongue is made only for the ones that
have one ("tball"), and what goes on a semi's fifth wheel for the others ("tfifth"); fenders for each number of axles ("taxles"). Moving pieces are on bones of their own: `move`
and `move_paint`; TrailerFrame.java and client/custom/CustomTrailerRenderer.java say how each kind moves."""
import copy
import json
import math
import os

import numpy as np

import kit
import mats as M
import parts as P

BALL, KINGPIN = 10.0, 18.0  # how high a tow ball and a fifth wheel are (TrailerType.java)


class Trailer:
    """A size of trailer. The bed runs from z0 to z1, half W wide, on rails whose top is at `floor`; the whole of it from nose to
    tail, where it's `back` high. `need` of its axles have to be on; the rest are for more weight."""

    def __init__(self, id, title, W, floor, bed, coupler, axles, need, r, track, dual=False, ends=None, back=None, deep=2.4):
        self.id, self.title, self.W, self.floor, (self.z0, self.z1) = id, title, W, floor, bed
        self.coupler, self.axles, self.need, self.r, self.track, self.dual, self.deep = coupler, axles, need, r, track, dual, deep
        self.nose, self.tail = ends or bed
        self.back = back or floor
        self.ball = id in ("small_trailer_frame", "tandem_trailer_frame", "long_trailer_frame")
        self.neck = id == "gooseneck_trailer_frame"
        self.low = id == "lowboy_trailer_frame"
        self.over = track < W  # the bed goes over the wheels, not between them
        self.tread = {5: 3.6, 6: 4.4, 7: 5.0}[r]
        self.top = floor + 1.4  # where the load stands

    @property
    def len(self):
        return self.z1 - self.z0

    @property
    def inner(self):
        """How far out the inside of the innermost wheel is."""
        return self.track - self.tread / 2 - (self.tread + 0.3 if self.dual else 0)

    @property
    def tall(self):
        """How high above the bed a closed body's roof is."""
        return {"small_trailer_frame": 25.0, "tandem_trailer_frame": 31.0, "lowboy_trailer_frame": 34.0}.get(self.id, 36.0)


TRAILERS = {t.id: t for t in (
    Trailer("small_trailer_frame", "Small Trailer Frame", 12.5, 10.4, (-22, 22), -46, (3,), 1, 5, 15.6),
    Trailer("tandem_trailer_frame", "Tandem Trailer Frame", 13.6, 10.8, (-38, 38), -66, (2, 14.4), 1, 5, 16.8),
    Trailer("long_trailer_frame", "Deck-Over Trailer Frame", 17.0, 15.8, (-54, 54), -84, (10, 24.6, 39.2), 2, 6, 14.2, deep=3.4),
    Trailer("gooseneck_trailer_frame", "Gooseneck Trailer Frame", 17.0, 18.6, (-56, 56), -86, (18, 34.6, 1.4), 2, 7, 14.4, True, deep=4.2),
    Trailer("semi_trailer_frame", "Semi Trailer Frame", 17.0, 19.4, (-72, 72), -56, (42, 58.6, 25.4), 2, 7, 14.4, True, deep=4.6),
    Trailer("lowboy_trailer_frame", "Lowboy Trailer Frame", 17.0, 7.4, (-49, 47), -61, (59, 72.4, 85.8), 2, 6, 14.6, True, (-74, 96), 14.8, deep=4.0),
)}
TBALL = {k: t for k, t in TRAILERS.items() if t.ball}
TFIFTH = {k: t for k, t in TRAILERS.items() if not t.ball}


def with_axles(t, n):
    """The same trailer with only the first n of its axles on: what its fenders have to cover."""
    out = copy.copy(t)
    out.axles = t.axles[:n]
    return out


TAXLES = {"%s_%d" % (k, n): with_axles(t, n) for k, t in TRAILERS.items() for n in range(t.need, len(t.axles) + 1)}

DARK = M.flat((44, 45, 49), 0.08)
IRON = M.flat((74, 76, 81), 0.08)
GALV = M.brushed((150, 154, 159), 0.10)
ZINC = M.flat((206, 176, 92), 0.05)
RED = M.flat((206, 40, 36), 0.05)
YELLOW = M.flat((238, 186, 32), 0.05)
RUB = M.rubber
OAK, SPRUCE, GREYED = (158, 118, 74), (112, 82, 50), (140, 132, 120)
TREAD, ALU = M.tread_plate(), M.brushed((186, 189, 195), 0.07)
PAINT, EDGED = M.paint, M.paint_edged


def lengths(a, b, step):
    """Evenly spaced from a to b, about `step` apart."""
    n = max(1, round((b - a) / step))
    return [a + (b - a) * i / n for i in range(n + 1)]


def bolt(m, x, y, z, ax=1, r=0.34, bone="trim", mat=None):
    h = [r, r, r]
    h[ax] = 0.18
    m.box(bone, x - h[0], y - h[1], z - h[2], x + h[0], y + h[1], z + h[2], mat or M.steel, name="bolt", share="tbolt%d%s" % (ax, r))


def both(m, bone, x0, y0, z0, x1, y1, z1, mat, **k):
    m.pair(bone, x0, y0, z0, x1, y1, z1, mat, **k)


def rails(m, bone, a, b, r, mat, name="", **k):
    """A bar and its mirror image."""
    for q in (-1, 1):
        m.rod(bone, (q * a[0], a[1], a[2]), (q * b[0], b[1], b[2]), r, mat, name, **k)


# ---------------------------------------------------------------- the frames

def tongue(m, t, spread, y=BALL, at=4.0):
    """An A-frame from the bed's front corners to the coupler."""
    zc = t.coupler
    rails(m, "body", (spread, y, t.z0 + 3.0), (1.5, y, zc + at), (1.1, 0.8), EDGED, "tongue")
    k = (t.z0 + 3.0 - zc - at)
    z = t.z0 - k * 0.30
    x = 1.5 + (spread - 1.5) * (z - zc - at) / k
    m.box("body", -x, y - 0.9, z - 0.7, x, y + 0.9, z + 0.7, EDGED, name="tongue_brace", split=15)
    m.box("body", -1.9, y - 1.0, zc + at - 0.4, 1.9, y + 1.0, zc + at + 5.0, EDGED, name="tongue_nose")
    for q in (-1, 1):  # what the safety chains hook to
        m.box("trim", q * 2.3 - 0.3, y - 1.5, zc + at + 2.0, q * 2.3 + 0.3, y - 0.5, zc + at + 3.2, M.steel, name="chain_loop")


def wiring(m, t, x=2.2, y=None):
    y = t.floor - 1.6 if y is None else y
    z0 = t.coupler + 7 if t.ball else t.z0 + 4
    m.rod("trim", (x, BALL - 1.1 if t.ball else y, z0), (x, y, t.z0 + 5), 0.22, M.black, "wiring")
    for a, b in zip(lengths(t.z0 + 5, t.z1 - 1, 15), lengths(t.z0 + 5, t.z1 - 1, 15)[1:]):
        m.rod("trim", (x, y, a), (x, y, b), 0.22, M.black, "wiring")


def small_frame(m, t):
    W, y, h = t.W, t.floor, t.deep
    both(m, "body", W - 1.4, y - h, t.z0, W, y, t.z1, EDGED, name="side_rail", split=15)
    for z in (t.z0, t.z1 - 1.4):
        m.box("body", -W + 1.4, y - h, z, W - 1.4, y, z + 1.4, EDGED, name="end_rail", split=15)
    for z in lengths(t.z0, t.z1 - 1.2, 7.4)[1:-1]:
        m.box("trim", -W + 1.4, y - h + 0.4, z, W - 1.4, y - 0.3, z + 1.2, DARK, name="crossmember", split=15)
    if t.id == "tandem_trailer_frame":
        both(m, "trim", 5.4, y - h - 0.6, t.z0 + 1.4, 6.8, y - 0.5, t.z1 - 1.4, DARK, name="stringer", split=15)
    tongue(m, t, W - 2.0, BALL - 1.0 if y < 11 else BALL)
    for q in (-1, 1):
        for z in lengths(t.z0 + 2.5, t.z1 - 2.5, 13):
            m.box("trim", q * W - 0.1, y - h + 0.5, z - 0.9, q * W + 0.55, y - 0.3, z + 0.9, IRON, name="stake_pocket", share="stake")
        for z in t.axles:  # what the springs hang from
            for d in (-5.4, 5.4):
                m.box("trim", q * (t.W - 0.7) - 0.6, y - h - 1.6, z + d - 0.7, q * (t.W - 0.7) + 0.6, y - h + 0.3, z + d + 0.7, DARK, name="hanger", share="hang")
        m.box("trim", q * (W - 0.7) - 0.9, y - h - 0.5, t.z1 - 2.6, q * (W - 0.7) + 0.9, y - h, t.z1 - 1.0, M.steel, name="gusset")
    wiring(m, t)


def beam(m, x, y0, y1, z0, z1, bone="body", w=1.4, mat=None, split=30):
    """An I-beam each side, lying along the trailer."""
    mat = mat or EDGED
    for q in (-1, 1):
        m.box(bone, q * x - 0.3, y0 + 0.6, z0, q * x + 0.3, y1 - 0.6, z1, mat, name="beam_web", split=split)
        m.box(bone, q * x - w, y0, z0, q * x + w, y0 + 0.6, z1, mat, name="beam_flange", split=split)
        m.box(bone, q * x - w, y1 - 0.6, z0, q * x + w, y1, z1, mat, name="beam_flange", split=split)


def deckover(m, t, z0=None, z1=None, y=None, beams=True):
    """A bed over the wheels: two I-beams, joists through them, and a channel round the edge."""
    z0, z1, y = t.z0 if z0 is None else z0, t.z1 if z1 is None else z1, t.floor if y is None else y
    W, h = t.W, t.deep
    bx = min(8.0, t.inner - 1.0) if not t.dual else 7.4
    if beams:
        beam(m, bx, y - h, y - 0.8, z0 + 1.0, z1 - 1.0)
    for z in lengths(z0 + 1.0, z1 - 2.0, 9.0):
        m.box("trim", -W + 1.0, y - 1.9, z, W - 1.0, y, z + 0.9, DARK, name="joist", split=17)
    both(m, "body", W - 1.1, y - 2.2, z0, W, y, z1, EDGED, name="side_rail", split=30)
    for z in (z0, z1 - 1.2):
        m.box("body", -W + 1.1, y - 2.6, z, W - 1.1, y, z + 1.2, EDGED, name="end_rail", split=16)
    both(m, "trim", W + 0.05, y - 1.4, z0 + 1.0, W + 0.5, y - 0.5, z1 - 1.0, IRON, name="rub_rail", split=30)
    for q in (-1, 1):
        for z in lengths(z0 + 3.0, z1 - 3.0, 12):
            m.box("trim", q * W - 0.1, y - 2.0, z - 0.8, q * W + 0.62, y - 0.1, z + 0.8, IRON, name="stake_pocket", share="stake2")
    return bx


def long_frame(m, t):
    bx = deckover(m, t)
    y = BALL + 0.4
    # the beams run on under the front, and in to the coupler
    rails(m, "body", (bx, t.floor - 2.4, t.z0 + 10), (bx, y, t.z0 - 1.0), (1.4, 0.8), EDGED, "tongue_drop")
    rails(m, "body", (bx, y, t.z0 + 0.4), (1.6, y, t.coupler + 4), (1.4, 0.9), EDGED, "tongue")
    m.box("body", -1.9, y - 1.4, t.coupler + 3.6, 1.9, y + 1.0, t.coupler + 9.5, EDGED, name="tongue_nose")
    m.box("body", -5.2, y - 1.0, t.z0 - 11, 5.2, y + 1.0, t.z0 - 9.4, EDGED, name="tongue_brace")
    for q in (-1, 1):
        m.box("trim", q * 2.3 - 0.3, y - 1.9, t.coupler + 6, q * 2.3 + 0.3, y - 0.9, t.coupler + 7.2, M.steel, name="chain_loop")
    hangers(m, t, bx)
    wiring(m, t)


def hangers(m, t, x, top=None):
    top = t.floor - t.deep if top is None else top
    zs = sorted(t.axles)
    half = (zs[1] - zs[0]) / 2
    for z in [zs[0] - half] + [z + half for z in zs]:
        both(m, "trim", x - 1.0, max(top - 2.6, t.r + 1.0), z - 0.9, x + 1.0, top + 0.1, z + 0.9, DARK, name="hanger")


def gooseneck_frame(m, t):
    bx = deckover(m, t)
    hangers(m, t, bx)
    # up over the truck's bed: a riser either side, and two beams drawing in to the kingpin
    top, low = 30.6, t.floor - 0.6
    zr = t.z0 - 5.0
    rails(m, "body", (bx, low - 1.6, t.z0 + 8), (bx, low, zr - 0.8), (1.6, 1.0), EDGED, "neck_foot")
    rails(m, "body", (bx, low - 1.4, zr), (bx, top, zr), (1.5, 1.0), EDGED, "neck_riser")
    rails(m, "body", (bx, top - 1.2, zr + 1.0), (3.4, top - 1.2, t.coupler + 2.6), (1.4, 1.0), EDGED, "neck")
    rails(m, "body", (bx, top - 2.4, zr - 1.0), (bx, low + 6.0, zr + 7.6), (0.8, 0.7), EDGED, "neck_brace")
    rails(m, "body", (bx, low + 6.0, zr + 7.4), (bx, t.floor + 0.2, t.z0 + 6.4), (0.8, 0.7), EDGED, "neck_brace")
    for y in (low + 3.4, top - 6.0):
        m.box("body", -bx + 1, y - 0.8, zr - 0.7, bx - 1, y + 0.8, zr + 0.7, EDGED, name="neck_cross", split=15)
    m.box("body", -4.6, top - 2.6, t.coupler - 1.8, 4.6, top + 0.2, t.coupler + 4.2, EDGED, name="neck_head")
    m.box("trim", -bx + 0.8, top - 0.2, t.coupler + 5.0, bx - 0.8, top + 0.2, zr - 1.4, TREAD, name="neck_plate", split=15)
    wiring(m, t, y=t.floor - 2.6)
    m.rod("trim", (2.2, t.floor - 2.6, t.z0 + 5), (2.2, low, zr), 0.22, M.black, "wiring")
    m.rod("trim", (2.2, low, zr), (2.2, top - 2.8, zr - 0.9), 0.22, M.black, "wiring")
    m.rod("trim", (2.2, top - 2.8, zr - 0.9), (2.2, top - 2.8, t.coupler + 4), 0.22, M.black, "wiring")


def semi_frame(m, t):
    W, y, h = t.W, t.floor, t.deep
    bx = 7.4
    deckover(m, t, beams=False)
    beam(m, bx, y - h - 1.0, y - 0.8, t.coupler + 20, t.z1 - 1.0)
    beam(m, bx, y - 2.8, y - 0.8, t.z0 + 1.0, t.coupler + 20)
    rails(m, "body", (bx, y - h + 1.4, t.coupler + 20.4), (bx, y - 1.8, t.coupler + 13), (0.9, 1.1), EDGED, "beam_taper")
    hangers(m, t, bx, y - h - 1.0)
    # the guard across the back
    both(m, "trim", 10.0, 7.4, t.z1 - 2.2, 11.6, y - 2.0, t.z1 - 0.8, DARK, name="guard_post")
    m.box("trim", -14.8, 6.2, t.z1 - 1.9, 14.8, 8.2, t.z1 - 0.5, {"*": DARK, "south": M.reflector(size=4.0)}, name="guard", split=15)
    rails(m, "trim", (10.8, 8.4, t.z1 - 1.6), (bx + 1, y - h - 0.6, t.z1 - 8), 0.45, DARK, "guard_brace")
    # an air tank between the beams, and its lines
    P.tube(m, "trim", (-5.6, y - h - 1.4, 12), (5.6, y - h - 1.4, 12), 1.7, M.steel, 10, "air_tank")
    wiring(m, t, 2.2, y - 2.6)
    wiring(m, t, -2.2, y - 2.6)
    m.box("trim", -5.0, y - 1.8, t.z0 - 0.35, 5.0, y + 0.9, t.z0, DARK, name="connection_plate")
    for x, c in ((-3.4, (206, 34, 34)), (3.4, (40, 90, 200))):
        m.box("trim", x - 0.9, y - 1.2, t.z0 - 0.9, x + 0.9, y + 0.5, t.z0 - 0.3, M.flat(c, 0.04), name="gladhand")
    m.box("trim", -1.2, y - 1.2, t.z0 - 0.9, 1.2, y + 0.6, t.z0 - 0.3, M.flat((60, 62, 68), 0.04), name="power_socket")


def lowboy_frame(m, t):
    W, y = t.W, t.floor
    # the well, hung between two deep side beams
    for q in (-1, 1):
        m.box("body", q * (W - 0.9) - 0.9, y - t.deep, t.z0, q * (W - 0.9) + 0.9, y, t.z1, EDGED, name="side_beam", split=30)
        m.box("trim", q * W - 0.02, y - 2.4, t.z0 + 1.0, q * W + 0.5, y - 1.5, t.z1 - 1.0, IRON, name="rub_rail", split=30)
        for z in lengths(t.z0 + 5, t.z1 - 5, 10):
            m.box("trim", q * W, y - 1.4, z - 0.9, q * W + 0.5, y - 0.2, z + 0.9, IRON, name="chain_point", share="lowchain")
    beam(m, 6.4, y - t.deep + 0.4, y - 0.6, t.z0 + 1, t.z1 - 1)
    for z in lengths(t.z0, t.z1 - 1.4, 9.0):
        m.box("trim", -W + 1.8, y - 2.4, z, W - 1.8, y, z + 1.2, DARK, name="joist", split=16)
    # the neck, up over the fifth wheel
    n, top = t.nose, 24.6
    for q in (-1, 1):
        m.panel("body", [(q * 14.6, y - t.deep, t.z0 + 1.0), (q * 14.6, y, t.z0 + 1.0), (q * 14.6, top, t.z0 - 3.4), (q * 14.6, top, n + 1.4), (q * 14.6, 19.2, n + 0.2), (q * 14.6, 19.2, t.z0 - 5.2)],
                M.on(PAINT), out=(q, 0, 0), name="neck_side")
        m.panel("body", [(q * 12.6, y - t.deep, t.z0 + 1.0), (q * 12.6, y, t.z0 + 1.0), (q * 12.6, top, t.z0 - 3.4), (q * 12.6, top, n + 1.4), (q * 12.6, 19.2, n + 0.2), (q * 12.6, 19.2, t.z0 - 5.2)],
                M.on(PAINT), out=(-q, 0, 0), name="neck_side")
        for z in (n + 6, n + 14, n + 21):
            bolt(m, q * 14.7, 21.6, z, 0, 0.5)
    m.box("trim", -14.6, top - 0.5, n + 1.4, 14.6, top, t.z0 - 3.4, TREAD, name="neck_deck", split=15)
    m.box("trim", -14.6, 19.0, n + 0.2, 14.6, 19.6, t.z0 - 5.2, DARK, name="neck_floor", split=15)
    m.surface("body", [(-14.6, 19.2, n + 0.2), (14.6, 19.2, n + 0.2), (14.6, top, n + 1.4), (-14.6, top, n + 1.4)], PAINT, out=(0, 0.2, -1), name="neck_front")
    m.surface("body", [(-14.6, y, t.z0 + 1.0), (14.6, y, t.z0 + 1.0), (14.6, top, t.z0 - 3.4), (-14.6, top, t.z0 - 3.4)], PAINT, out=(0, 0.2, 1), name="neck_back")
    m.surface("trim", [(-14.6, y - t.deep, t.z0 + 1.0), (14.6, y - t.deep, t.z0 + 1.0), (14.6, 19.2, t.z0 - 5.2), (-14.6, 19.2, t.z0 - 5.2)], DARK, out=(0, -0.3, -1), name="neck_under")
    m.box("trim", -10.0, top + 0.02, t.z0 - 6.6, 10.0, top + 0.1, t.z0 - 4.6, M.hazard(), name="neck_hazard")
    for x, c in ((-3.4, (206, 34, 34)), (3.4, (40, 90, 200)), (0, (60, 62, 68))):
        m.box("trim", x - 0.9, 20.4, n - 0.3, x + 0.9, 22.4, n + 0.9, M.flat(c, 0.04), name="gladhand")
    # the back: a slope up from the well, and a deck over the wheels, dipping again at the tail
    b = t.back
    zs = t.z1 + 5.0
    ze = t.tail - 9.0
    rails(m, "body", (W - 0.9, y - 1.4, t.z1 - 0.5), (W - 0.9, b - 1.0, zs + 0.4), (1.0, 0.9), EDGED, "back_slope")
    rails(m, "body", (W - 0.9, b - 1.0, ze - 0.3), (W - 0.9, b - 2.6, t.tail - 0.3), (1.0, 0.9), EDGED, "tail_rail")
    both(m, "body", W - 1.8, b - 2.0, zs, W, b, ze, EDGED, name="back_rail", split=30)
    m.surface("trim", [(-W + 1.8, y + 1.2, t.z1 - 0.2), (W - 1.8, y + 1.2, t.z1 - 0.2), (W - 1.8, b, zs), (-W + 1.8, b, zs)], TREAD, out=(0, 1, -1), name="back_ramp")
    m.box("trim", -W + 1.8, b - 0.6, zs, W - 1.8, b, ze, TREAD, name="back_deck", split=16)
    m.surface("trim", [(-W + 1.8, b, ze), (W - 1.8, b, ze), (W - 1.8, b - 1.6, t.tail), (-W + 1.8, b - 1.6, t.tail)], TREAD, out=(0, 1, 0.2), name="tail_deck")
    for x in (-13.0, -6.6, 6.6, 13.0):
        m.box("trim", x - 0.35, b - 0.02, zs + 0.5, x + 0.35, b + 0.12, ze, M.on(YELLOW), name="deck_line", split=16)
    m.box("body", -W + 1.8, b - 5.0, t.tail - 1.4, W - 1.8, b - 1.7, t.tail - 0.1, EDGED, name="tail_board", split=16)
    m.box("trim", -10.0, b - 2.6, t.tail - 0.12, 10.0, b - 1.9, t.tail + 0.1, M.hazard(), name="tail_hazard", split=10)
    beam(m, 6.4, b - 4.2, b - 0.6, zs, ze)
    rails(m, "body", (6.4, y - 1.6, t.z1 - 2), (6.4, b - 2.2, zs + 2.2), (1.3, 0.9), EDGED, "beam_slope")
    zs2 = sorted(t.axles)
    for z in [zs2[0] - 7.2] + [z + 7.2 for z in zs2[:-1]]:
        both(m, "trim", 5.4, t.r + 1.6, z - 0.9, 7.4, b - 4.1, z + 0.9, DARK, name="hanger")


def trailer_frame(m, t):
    {"small": small_frame, "tandem": small_frame, "long": long_frame, "gooseneck": gooseneck_frame, "semi": semi_frame, "lowboy": lowboy_frame}[t.id.split("_")[0]](m, t)


# ---------------------------------------------------------------- couplers: zero is the ball's middle, or the kingpin's foot

def ball_mount(m, eye=False):
    """What it's on, behind the truck: drawn only while it's hitched, turned with the truck."""
    if eye:
        m.box("move", -1.3, -3.6, -2.4, 1.3, 1.8, -0.6, IRON, name="pintle")
        m.rod("move", (0, -1.2, -1.0), (0, -1.0, 1.6), 0.7, IRON, "pintle_hook")
        m.rod("move", (0, -1.0, 1.5), (0, 1.2, 1.3), 0.6, IRON, "pintle_hook")
        m.box("move", -0.9, 1.5, -2.0, 0.9, 2.3, 1.7, RED, name="pintle_lock")
    else:
        P.tube(m, "move", (0, -1.4, 0), (0, 0.8, 0), 1.3, M.chrome, 10, "ball")
        P.tube(m, "move", (0, -2.6, 0), (0, -1.2, 0), 0.75, M.chrome, 8, "ball_neck")
        m.box("move", -1.6, -4.0, -3.0, 1.6, -2.4, 2.0, IRON, name="ball_bar")
    m.box("move", -1.0, -4.0 if not eye else -2.0, -9.4, 1.0, -2.4 if not eye else -0.2, -2.4, IRON, name="ball_shank")
    m.rod("move", (-1.9, -3.2 if not eye else -1.1, -6.6), (1.9, -3.2 if not eye else -1.1, -6.6), 0.32, M.chrome, "ball_pin")


def chains(m, t, mat=None, drop=2.6):
    mat = mat or M.chrome
    for q in (-1, 1):
        a, b, c = (q * 2.3, -1.4, 6.6), (q * 2.7, -1.4 - drop, 2.6), (q * 1.5, -2.4, -1.4)
        for p, r in ((a, b), (b, c)):
            m.rod("trim", p, r, 0.25, M.on(mat, M.slats((190, 193, 199), (96, 99, 105), 0.75, 0.45, vertical=True)), "safety_chain")


def coupler_latch(m, t):
    """Pressed steel with a lever on top."""
    g = M.flat((178, 181, 188), 0.06)
    m.box("trim", -1.8, -0.4, -2.6, 1.8, 1.9, 4.2, g, name="coupler")
    m.box("trim", -2.1, -1.3, -2.2, 2.1, 0.0, 2.4, g, name="coupler")
    m.box("trim", -1.3, 0.4, 3.6, 1.3, 1.7, 7.4, g, name="coupler_neck")
    m.box("trim", -0.45, 1.8, -1.0, 0.45, 2.6, 3.4, RED, rot=(-10, 0, 0), name="coupler_latch")
    chains(m, t)
    ball_mount(m)


def coupler_cast(m, t):
    """Forged and plated, with a collar that slides over the ball."""
    P.tube(m, "trim", (0, 0.4, 7.0), (0, 0.4, 0.4), 1.35, ZINC, 10, "coupler_barrel")
    P.tube(m, "trim", (0, 0.4, 2.8), (0, 0.4, 0.6), 1.75, M.brushed((216, 188, 108), 0.06), 12, "coupler_collar")
    P.tube(m, "trim", (0, -1.2, 0), (0, 1.9, 0), 1.9, ZINC, 12, "coupler_cup")
    P.tube(m, "trim", (0, 1.8, 0), (0, 2.3, 0), 1.2, ZINC, 10, "coupler_cap")
    m.box("trim", -0.4, 1.7, 1.2, 0.4, 2.9, 2.2, M.black, name="coupler_trigger")
    chains(m, t, M.gold)
    ball_mount(m)


def coupler_pintle(m, t):
    """A ring as thick as your wrist, for a hook."""
    m.ring("trim", (0, 0.0, 0), 1.1, 2.1, 0.55, 12, IRON, 1, "lunette", "lunette")
    m.box("trim", -1.0, -0.6, 1.9, 1.0, 0.6, 4.4, IRON, name="lunette_shank")
    m.box("trim", -1.7, -1.5, 4.2, 1.7, 1.5, 5.4, IRON, name="lunette_plate")
    m.box("trim", -1.2, -1.0, 5.2, 1.2, 1.2, 7.4, DARK, name="coupler_neck")
    for q in (-1, 1):
        for y in (-1.0, 1.0):
            bolt(m, q * 1.2, y, 4.1, 2, 0.32)
    chains(m, t, M.steel, 3.4)
    ball_mount(m, True)


def coupler_spread(m, t):
    """A big ball coupler with a spring bar each side, hung from chains, to lay the weight on both ends of the truck."""
    coupler_latch(m, t)
    for q in (-1, 1):
        a, b = (q * 2.6, -2.4, -0.6), (q * (3.4 + 3.0), -1.8, 17.0)
        m.rod("trim", a, b, (0.55, 0.45), M.brushed((92, 95, 101)), "spring_bar")
        m.rod("trim", (b[0], b[1], b[2] - 0.8), (b[0] - q * 0.2, 1.6, b[2] - 0.8), 0.2, M.chrome, "bar_chain")
        m.box("trim", b[0] - 0.7, 0.8, b[2] - 1.9, b[0] + 0.7, 2.0, b[2] + 0.2, RED, name="bar_bracket")
    m.box("trim", -3.2, -3.0, -1.4, 3.2, -1.6, 0.4, IRON, name="bar_head")


def king(m, t, plate, w, back, front):
    """A kingpin under its plate, set in whatever the frame has there."""
    P.tube(m, "trim", (0, -2.2, 0), (0, 0.2, 0), 1.0, M.chrome, 10, "kingpin")
    P.tube(m, "trim", (0, -2.4, 0), (0, -1.6, 0), 1.4, M.chrome, 10, "kingpin")
    m.box("trim", -w, 0.0, -front, w, 0.8, back, plate, name="kingpin_plate", split=16)


def neck(m, t, mat, bone="trim"):
    """What reaches down from a gooseneck's head to the kingpin."""
    if t.neck:
        m.box(bone, -2.4, 0.6, -2.4, 2.4, 10.2, 2.4, mat, name="kingpin_tube")
        for q in (-1, 1):
            m.panel(bone, [(q * 1.6, 0.8, 2.3), (q * 1.6, 9.6, 2.3), (q * 1.6, 9.6, 9.0)], mat, out=(q, 0, 0), name="kingpin_gusset")
            for y in (2.4, 5.0, 7.6):
                bolt(m, q * 2.5, y, 0, 0, 0.45)


def coupler_kingpin(m, t):
    king(m, t, M.flat((70, 72, 78), 0.12), *((4.6, 5.0, 4.6) if t.neck else (11.4, 11.0, 12.0)))
    neck(m, t, DARK)
    if not t.neck:
        for x in (-9.6, -4.8, 4.8, 9.6):
            for z in (-10, 9):
                bolt(m, x, -0.05, z, 1, 0.45)


def coupler_cushion(m, t):
    """The same, on rubber: it takes the knocks out of the load."""
    w, back, front = (4.8, 5.2, 4.8) if t.neck else (11.4, 11.0, 12.0)
    king(m, t, GALV, w, back, front)
    if t.neck:
        neck(m, t, GALV)
        for y in (3.4, 6.2, 9.0):
            m.box("trim", -2.9, y - 0.6, -2.9, 2.9, y + 0.6, 2.9, RUB, name="cushion")
    else:
        both(m, "trim", 8.2, 0.7, -9.0, 10.6, 1.6, 8.0, RUB, name="cushion")
        for q in (-1, 1):
            for z in (-7.4, 6.4):
                bolt(m, q * 9.4, -0.05, z, 1, 0.5, mat=ZINC)


# ---------------------------------------------------------------- jacks: zero is the ground, at the middle

def foot(m, x, z, y1, r=0.75, pad=2.0, mat=None):
    """The part of a jack that goes up out of the way."""
    P.tube(m, "move", (x, 0.6, z), (x, y1, z), r, mat or M.chrome, 8, "jack_tube", "jt%s%s" % (r, y1))
    m.box("move", x - pad, 0.0, z - pad, x + pad, 0.7, z + pad, IRON, name="jack_foot", share="jf%s" % pad)


def jack_crank(m, t):
    z = t.coupler + 11.0
    foot(m, 0, z, 7.0)
    P.tube(m, "trim", (0, 5.0, z), (0, 21.0, z), 1.15, M.black, 10, "jack_post")
    m.box("trim", -2.0, BALL - 1.4, z - 1.8, 2.0, BALL + 1.4, z + 1.8, IRON, name="jack_plate")
    m.box("trim", -1.4, 20.6, z - 1.4, 1.4, 22.4, z + 1.4, M.black, name="jack_head")
    m.rod("trim", (0, 22.0, z + 1.2), (0, 22.0, z + 4.4), 0.3, M.chrome, "jack_crank")
    P.tube(m, "trim", (0, 22.0, z + 4.0), (0, 24.0, z + 4.0), 0.55, RED, 8, "jack_knob")


def jack_wheel(m, t):
    """On the side of the tongue, with a wheel to push it about on."""
    z, x = t.coupler + 13.0, -4.6
    P.tube(m, "move", (x, 3.0, z), (x, 8.0, z), 0.7, M.chrome, 8, "jack_tube")
    m.ring("move", (x, 1.7, z), 0.9, 1.7, 0.6, 12, RUB, 0, "caster", "caster")
    m.box("move", x - 0.62, 0.8, z - 0.9, x + 0.62, 2.6, z + 0.9, M.flat((206, 208, 214), 0.04), name="caster_hub")
    for q in (-1, 1):
        m.box("move", x + q * 0.95 - 0.18, 1.3, z - 0.6, x + q * 0.95 + 0.18, 3.8, z + 0.6, M.steel, name="caster_fork", share="cfork")
    P.tube(m, "trim", (x, 6.0, z), (x, 17.0, z), 1.0, GALV, 10, "jack_post")
    m.box("trim", x + 0.6, BALL - 1.0, z - 1.2, x + 2.6, BALL + 1.0, z + 1.2, IRON, name="jack_swivel")
    m.box("trim", x - 1.1, 16.8, z - 1.1, x + 1.1, 18.0, z + 1.1, M.black, name="jack_head")
    m.rod("trim", (x, 17.6, z), (x - 3.2, 17.6, z), 0.28, M.chrome, "jack_crank")
    P.tube(m, "trim", (x - 3.0, 17.6, z), (x - 3.0, 19.4, z), 0.5, M.black, 8, "jack_knob")


def jack_electric(m, t):
    z = t.coupler + 11.0
    foot(m, 0, z, 7.0, 0.85, 2.3)
    P.tube(m, "trim", (0, 5.0, z), (0, 18.0, z), 1.25, M.black, 10, "jack_post")
    m.box("trim", -2.2, BALL - 1.4, z - 2.0, 2.2, BALL + 1.4, z + 2.0, IRON, name="jack_plate")
    m.box("trim", -2.0, 17.6, z - 2.4, 2.0, 23.6, z + 2.2, M.flat((38, 39, 43), 0.05), name="jack_motor")
    m.box("trim", -1.5, 23.5, z - 1.8, 1.5, 24.3, z + 1.6, M.flat((58, 60, 65), 0.05), name="jack_cap")
    m.box("trim", -1.2, 20.4, z - 2.55, 1.2, 22.4, z - 2.3, M.label("UP", (240, 240, 240), (170, 40, 36)), name="jack_switch")
    m.box("lights", -0.8, 18.4, z - 2.6, 0.8, 19.2, z - 2.35, M.lens((240, 246, 255), core=(255, 255, 255)), name="jack_lamp")


def legs(t):
    """Where a fifth-wheel trailer's legs stand: z, and how high up they're bolted."""
    return {"gooseneck": (t.z0 + 4.0, t.floor), "semi": (t.coupler + 22.0, t.floor - 0.4), "lowboy": (t.nose + 23.0, 19.4)}[t.id.split("_")[0]]


def jack_legs(m, t):
    """A pair, geared together, with a crank on the side."""
    z, top = legs(t)
    x = 12.6 if not t.low else 10.6
    for q in (-1, 1):
        m.box("trim", q * x - 1.25, 5.4, z - 1.25, q * x + 1.25, top, z + 1.25, DARK, name="landing_leg")
        m.box("move", q * x - 0.85, 1.2, z - 0.85, q * x + 0.85, 7.4, z + 0.85, IRON, name="landing_leg_inner")
        m.box("move", q * x - 2.3, 0.0, z - 2.2, q * x + 2.3, 1.0, z + 2.2, IRON, name="landing_foot")
        if not t.low:
            m.rod("trim", (q * x, 7.6, z + 1.0), (q * 8.4, top - 1.6, z + 9.0), 0.5, DARK, "leg_brace")
    m.rod("trim", (-x, 9.6, z), (x, 9.6, z), 0.4, M.steel, "leg_shaft")
    m.rod("trim", (x + 1.2, 11.6, z), (x + 3.6, 11.6, z), 0.35, M.iron, "crank")
    m.rod("trim", (x + 3.6, 11.6, z), (x + 3.6, 8.2, z), 0.35, M.iron, "crank_handle")
    P.tube(m, "trim", (x + 3.2, 8.2, z), (x + 4.8, 8.2, z), 0.5, RED, 6, "crank_grip")


def jack_hydraulic(m, t):
    z, top = legs(t)
    x = 12.6 if not t.low else 10.6
    for q in (-1, 1):
        P.tube(m, "trim", (q * x, 6.4, z), (q * x, top - 1.0, z), 1.6, M.flat((232, 178, 28), 0.05), 12, "leg_ram")
        P.tube(m, "trim", (q * x, 6.0, z), (q * x, 6.8, z), 1.85, M.steel, 12, "leg_gland")
        P.tube(m, "move", (q * x, 1.0, z), (q * x, 8.0, z), 1.05, M.chrome, 10, "leg_rod")
        P.tube(m, "move", (q * x, 0.0, z), (q * x, 1.0, z), 2.6, IRON, 12, "leg_foot")
        m.box("trim", q * x - 2.0, top - 1.2, z - 2.0, q * x + 2.0, top, z + 2.0, DARK, name="leg_plate")
        m.rod("trim", (q * x, top - 2.0, z + 1.5), (q * 3.0, top - 1.4, z + 3.0), 0.28, M.black, "leg_hose")
    m.box("trim", -3.2, top - 4.2, z + 1.4, 3.2, top - 0.6, z + 4.8, M.flat((52, 54, 60), 0.05), name="pump_box")


# ---------------------------------------------------------------- axles: zero is the middle of the hub's line

def hubs(m, t, big=False):
    x = t.track - t.tread / 2 + 0.3
    k = 1.25 if big else 1.0
    for q in (-1, 1):
        P.tube(m, "trim", (q * (t.inner - 0.6), 0, 0), (q * x, 0, 0), 0.75 * k, M.iron, 8, "hub_spindle")


def seat(t):
    """Where the springs are, and how far above the hub the frame's underside is."""
    if t.over:
        return (6.4 if t.low else 7.4 if t.dual else min(8.0, t.inner - 1.0)), (t.back if t.low else t.floor) - t.deep - (1.0 if t.id.startswith("semi") else 0.0) - t.r
    return t.W - 0.7, t.floor - t.deep - t.r


def tube_axle(m, t, r, mat, square=False, y=0.0):
    x = t.inner - 0.4
    if square:
        m.box("trim", -x, y - r, -r, x, y + r, r, mat, name="axle_beam", split=15)
    else:
        P.tube(m, "trim", (-x, y, 0), (x, y, 0), r, mat, 8, "axle_tube")


def axle_beam(m, t):
    """Bolted straight up to the frame. What's a spring?"""
    tube_axle(m, t, 0.85, IRON, True)
    x, h = seat(t)
    for q in (-1, 1):
        m.box("trim", q * x - 0.8, 0.7, -1.1, q * x + 0.8, max(1.2, h + 0.2), 1.1, IRON, name="axle_block")
        for z in (-1.4, 1.4):
            m.rod("trim", (q * x, -1.2, z), (q * x, max(1.4, h), z), 0.24, M.steel, "u_bolt")
        m.box("trim", q * x - 0.9, -1.4, -1.8, q * x + 0.9, -1.0, 1.8, M.steel, name="u_plate")
    hubs(m, t)


def leaves(m, t, n, mat, half=5.4, thick=0.5, wide=0.75, y=None):
    x, h = seat(t)
    y = 0.8 if y is None else y
    for q in (-1, 1):
        for i in range(n):
            k = half * (1 - 0.72 * i / max(1, n - 1)) if n > 1 else half
            lift = 0.2 * (i == 0)
            m.box("trim", q * x - wide, y + (n - 1 - i) * thick, -k, q * x + wide, y + (n - 1 - i) * thick + thick * 0.92, k, mat, name="leaf_spring")
        top = y + n * thick
        for z in (-half, half):
            P.tube(m, "trim", (q * (x - wide - 0.1), top - thick / 2, z), (q * (x + wide + 0.1), top - thick / 2, z), 0.45, M.steel, 8, "spring_eye", "eye%s" % wide)
            if h > top:
                m.box("trim", q * x - wide - 0.25, top - thick / 2, z - 0.35, q * x - wide, h + 0.1, z + 0.35, IRON, name="shackle")
                m.box("trim", q * x + wide, top - thick / 2, z - 0.35, q * x + wide + 0.25, h + 0.1, z + 0.35, IRON, name="shackle")
        for z in (-0.9, 0.9):
            m.box("trim", q * x - wide - 0.3, -1.1, z - 0.18, q * x + wide + 0.3, y + n * thick + 0.15, z + 0.18, M.steel, name="u_bolt")


def axle_leaf(m, t):
    tube_axle(m, t, 0.95, IRON)
    leaves(m, t, 4, M.flat((92, 95, 101), 0.06))
    hubs(m, t)


def axle_heavy(m, t):
    """A square beam you could moor a ship to, under eight leaves."""
    tube_axle(m, t, 1.25, M.flat((58, 60, 65), 0.08), True)
    leaves(m, t, 6, M.flat((150, 48, 36), 0.06), 6.0, 0.55, 0.95, 1.2)
    hubs(m, t, True)
    m.box("trim", -2.4, -1.5, -1.5, 2.4, 1.5, 1.5, M.flat((58, 60, 65), 0.08), name="axle_collar")


def axle_torsion(m, t):
    """A square tube with rubber in it, and an arm at each end."""
    x, h = seat(t)
    y = min(2.6, h - 1.0)
    m.box("trim", -t.inner + 1.4, y - 1.0, -5.0, t.inner - 1.4, y + 1.0, -3.0, GALV, name="torsion_tube", split=15)
    for q in (-1, 1):
        a = q * (t.inner - 0.9)
        m.rod("trim", (a, y, -4.0), (a, 0, 0), (0.9, 0.5), GALV, "torsion_arm")
        P.tube(m, "trim", (a - 0.6, y, -4.0), (a + 0.6, y, -4.0), 1.15, M.steel, 8, "torsion_boss")
        m.box("trim", q * x - 1.2, y + 0.9, -5.6, q * x + 1.2, h + 0.1, -2.4, GALV, name="torsion_bracket")
        P.tube(m, "trim", (q * (t.inner - 1.6), 0, 0), (q * (t.inner - 0.2), 0, 0), 0.95, M.iron, 8, "hub")
    hubs(m, t)


def axle_coil(m, t):
    """Coil springs and a pair of shocks."""
    tube_axle(m, t, 0.9, IRON)
    x, h = seat(t)
    top = max(3.2, h)
    for q in (-1, 1):
        n = max(3, int((top - 1.2) / 0.85))
        for i in range(n):
            m.ring("trim", (q * x, 1.2 + (top - 1.4) * (i + 0.5) / n, 0), 0.95, 1.35, 0.17, 8, M.flat((40, 104, 196), 0.04), 1, "coil", "coil", start=i * 20)
        P.tube(m, "trim", (q * x, 0.7, 0), (q * x, 1.2, 0), 1.6, M.steel, 10, "coil_seat")
        P.tube(m, "trim", (q * x, top - 0.3, 0), (q * x, top + 0.1, 0), 1.6, M.steel, 10, "coil_seat")
        m.rod("trim", (q * x, 0, 0), (q * x, h - 0.2, 6.6), 0.5, YELLOW, "shock", square=False)
        m.rod("trim", (q * x, 0.2, -0.4), (q * x, h - 0.2, -6.0), (0.6, 0.45), IRON, "trailing_arm")
    hubs(m, t)


def axle_air(m, t):
    """Rides on two bags of air."""
    tube_axle(m, t, 1.0, M.flat((58, 60, 65), 0.06))
    x, h = seat(t)
    top = max(3.4, h)
    for q in (-1, 1):
        m.rod("trim", (q * x, 0.4, 5.4), (q * x, h - 1.0, -6.0), (0.75, 0.7), M.flat((58, 60, 65), 0.06), "trailing_arm")
        m.box("trim", q * x - 0.8, -1.2, -1.3, q * x + 0.8, 1.6, 1.3, IRON, name="axle_seat")
        m.box("trim", q * x - 1.0, h - 2.2, -6.8, q * x + 1.0, h + 0.1, -5.0, DARK, name="air_hanger")
        P.tube(m, "trim", (q * x, 0.6, 4.4), (q * x, 1.2, 4.4), 1.9, M.steel, 12, "bag_plate")
        for i in range(3):
            y = 1.2 + (top - 1.4) * i / 3
            P.tube(m, "trim", (q * x, y, 4.4), (q * x, y + (top - 1.4) / 3 - 0.08, 4.4), 2.1 - 0.15 * (i == 1), RUB, 12, "air_bag", "bag%d" % (i % 2))
        P.tube(m, "trim", (q * x, top - 0.2, 4.4), (q * x, top + 0.1, 4.4), 1.9, M.steel, 12, "bag_plate")
        m.rod("trim", (q * (x - 1.6), 0.2, 0.6), (q * (x - 1.6), h - 0.4, 2.0), 0.42, M.black, "shock", square=False)
    hubs(m, t, True)


# ---------------------------------------------------------------- brakes: zero is the wheel's middle; made for the left, facing out

def brake_drums(m, r=2.7):
    m.ring("trim", (1.4, 0, 0), 0.8, r, 0.45, 14, M.brushed((118, 121, 127)), 0, "drum", "tdrum")
    m.ring("trim", (0.7, 0, 0), 0.7, r - 0.15, 0.4, 14, M.iron, 0, "drum_edge", "tdrum2")
    P.roundel(m, "trim", (1.86, 0, 0), 0, 1, r - 0.1, M.flat((58, 60, 65), 0.08), "backing_plate")


def tbrake_drum(m):
    """Electric: a magnet in a drum."""
    brake_drums(m)
    m.box("trim", 1.8, -1.9, -0.5, 2.3, -0.9, 0.5, M.flat((52, 54, 60), 0.05), name="magnet")
    m.rod("trim", (2.2, -1.2, 0.2), (3.0, 1.8, 0.4), 0.2, M.flat((40, 104, 196), 0.04), "brake_wire")


def tbrake_disc(m):
    m.ring("trim", (1.4, 0, 0), 1.2, 2.9, 0.18, 16, M.brushed((178, 181, 188)), 0, "disc", "tdisc")
    m.ring("trim", (1.2, 0, 0), 0.6, 1.3, 0.6, 10, M.iron, 0, "disc_hat", "tdisch")
    m.box("trim", 0.8, 0.6, -2.9, 2.0, 2.6, -0.7, M.flat((206, 40, 36), 0.05), rot=(-38, 0, 0), name="caliper")
    m.rod("trim", (1.9, 1.8, -1.6), (3.0, 2.4, 0.2), 0.2, M.black, "brake_hose")


def tbrake_air(m):
    brake_drums(m, 3.0)
    P.tube(m, "trim", (3.2, 1.6, 1.0), (3.2, 1.6, 3.0), 1.2, M.iron, 10, "brake_chamber")
    P.tube(m, "trim", (3.2, 1.6, 1.8), (3.2, 1.6, 2.2), 1.4, M.steel, 10, "chamber_clamp")
    m.rod("trim", (3.2, 1.6, 1.0), (2.6, 0.4, -0.6), 0.25, M.steel, "slack_adjuster")
    m.rod("trim", (3.2, 2.2, 3.0), (3.4, 3.4, 4.0), 0.2, RED, "air_line")


# ---------------------------------------------------------------- fenders

def spans(t):
    """The first axle and the last."""
    zs = sorted(t.axles)
    return zs[0], zs[-1]


def quarter(m, t, mat, bone):
    """A deck-over has no room over its wheels: a curl of guard behind and ahead of them instead."""
    a, b = spans(t)
    R = t.r + 1.0
    x0, x1 = t.inner - 0.2, t.track + t.tread / 2 + 0.5
    for q in (-1, 1):
        c = q * (x0 + x1) / 2
        for z, s in ((b, 1), (a, -1)):
            for i in range(5):
                t0, t1 = [math.radians(-6 + 52 * (i + k) / 5) for k in (0, 1)]
                p = [(z + s * R * math.cos(u), t.r + R * math.sin(u)) for u in (t0, t1)]
                m.surface(bone, [(c - (x1 - x0) / 2, p[0][1], p[0][0]), (c + (x1 - x0) / 2, p[0][1], p[0][0]), (c + (x1 - x0) / 2, p[1][1], p[1][0]), (c - (x1 - x0) / 2, p[1][1], p[1][0])],
                          mat, out=(0, 0.3, s), name="fender")
            m.rod("trim", (c, t.r + 1.2, z + s * R), (c, (t.back if t.low else t.floor) - 2.0, z + s * (R + 0.6)), 0.4, IRON, "fender_stay")


def arches(m, t, fn):
    """Calls fn(q, z ahead, z behind) for the one guard each side of a bed that's between its wheels."""
    a, b = spans(t)
    for q in (-1, 1):
        fn(q, a, b)


def flaps(m, t, chrome=False):
    a, b = spans(t)
    z = b + t.r + 2.0
    top = (t.back if t.low else t.floor) - 2.0
    x0, x1 = t.inner if t.over else t.W + 0.6, t.track + t.tread / 2 + 0.3
    for q in (-1, 1):
        l, r = sorted((q * x0, q * x1))
        m.box("trim", l, 1.6, z, r, top - 0.6, z + 0.4, RUB, name="mudflap")
        m.box("trim", l, top - 0.8, z - 0.2, r, top, z + 0.8, IRON, name="flap_bracket")
        if chrome:
            m.box("trim", l + 0.2, 1.6, z + 0.38, r - 0.2, 3.0, z + 0.62, M.chrome, name="mudflap_weight")
            c = (l + r) / 2
            m.box("trim", c - 1.3, 5.4, z + 0.38, c + 1.3, 8.4, z + 0.5, M.on(M.chrome, M.dots((90, 94, 102), [(0.5, 0.5)], 0.7)), name="flap_badge")


def fend(t):
    return t.W + 0.3, t.track + t.tread / 2 + 0.9


def tfender_round(m, t):
    """Rolled steel, painted."""
    if t.over:
        return quarter(m, t, PAINT, "body")
    x0, x1 = fend(t)
    R = t.r + 1.5

    def one(q, a, b):
        n = 8
        arc = [(a - R * math.cos(math.radians(90 * i / n)), t.r + R * math.sin(math.radians(90 * i / n))) for i in range(n + 1)]
        path = arc + [(b + (a - z), y) for z, y in reversed(arc)]
        for (z, y), (zz, yy) in zip(path, path[1:]):
            m.surface("body", [(q * x0, y, z), (q * x1, y, z), (q * x1, yy, zz), (q * x0, yy, zz)], PAINT, out=(0, 1, (z + zz) / 2 - (a + b) / 2), name="fender")
            m.surface("body", [(q * x1, y, z), (q * x1, yy, zz), (q * x1, yy - 0.8, zz), (q * x1, y - 0.8, z)], EDGED, out=(q, 0, 0), name="fender_lip")
        for z in (a - R + 0.4, b + R - 0.4):
            m.rod("trim", (q * (t.W - 0.6), t.floor - 1.8, z), (q * x1 * 0.98, t.r + 0.6, z), 0.35, IRON, "fender_stay")
    arches(m, t, one)


def tfender_square(m, t):
    """Tread plate, boxed, to stand on."""
    if t.over:
        return quarter(m, t, M.tread_plate((120, 123, 129)), "trim")
    x0, x1 = fend(t)
    R, top = t.r + 1.4, 2 * t.r + 1.6

    def one(q, a, b):
        path = [(a - R - 3.2, t.r - 0.6), (a - R + 1.0, top), (b + R - 1.0, top), (b + R + 3.2, t.r - 0.6)]
        for (z, y), (zz, yy) in zip(path, path[1:]):
            m.surface("trim", [(q * x0, y, z), (q * x1, y, z), (q * x1, yy, zz), (q * x0, yy, zz)], TREAD, out=(0, 1, (z + zz) / 2 - (a + b) / 2), name="fender")
            m.surface("trim", [(q * x1, y, z), (q * x1, yy, zz), (q * x1, yy - 1.1, zz), (q * x1, y - 1.1, z)], M.alu, out=(q, 0, 0), name="fender_lip")
        m.box("lights", q * x1 - 0.1, top - 1.0, (a + b) / 2 - 0.9, q * x1 + 0.3, top - 0.2, (a + b) / 2 + 0.9, M.amber_plain, name="fender_marker")
    arches(m, t, one)


def tfender_teardrop(m, t):
    """Polished, and drawn out behind like a drop of water."""
    if t.over:
        return quarter(m, t, M.chrome, "trim")
    x0, x1 = fend(t)
    R = t.r + 1.5

    def one(q, a, b):
        pts = [(a - R, t.r - 0.4)]
        pts += [(a - R * math.cos(math.radians(u)), t.r + R * math.sin(math.radians(u))) for u in (20, 40, 60, 80, 90)]
        L = b + R + 5.0 - a
        pts += [(a + L * k, t.r - 1.0 + (R + 1.0) * (1 - max(0.0, (a + L * k - b) / (a + L - b)) ** 1.8)) for k in (0.25, 0.45, 0.6, 0.7, 0.8, 0.9, 1.0)]
        for (z, y), (zz, yy) in zip(pts, pts[1:]):
            m.surface("trim", [(q * x0, y, z), (q * x1, y, z), (q * x1, yy, zz), (q * x0, yy, zz)], ALU, out=(0, 1, (z + zz) / 2 - (a + b) / 2), name="fender")
            m.surface("trim", [(q * x1, y, z), (q * x1, yy, zz), (q * x1, yy - 1.4, zz), (q * x1, y - 1.4, z)], M.chrome, out=(q, 0, 0), name="fender_lip")
    arches(m, t, one)


def tfender_flaps(m, t):
    """Big rubber flaps with chrome on them."""
    flaps(m, t, True)
    if not t.over:
        a, b = spans(t)
        x0, x1 = fend(t)
        top = 2 * t.r + 1.4
        both(m, "trim", x0, top, a - t.r, x1, top + 0.4, b + t.r + 2.4, M.flat((46, 47, 51), 0.06), name="fender", split=16)
        rails(m, "trim", (x1 - 0.4, top, b + t.r + 2.2), (x1 - 0.4, t.floor - 2, b + t.r + 2.2), 0.3, IRON, "fender_stay")


# ---------------------------------------------------------------- decks

def rim(m, t, mat, bone="trim", h=1.4):
    """The edge a bed's boards stop at."""
    y = t.floor
    both(m, bone, t.W - 0.5, y, t.z0, t.W, y + h + 0.1, t.z1, mat, name="deck_edge", split=30)


def rings(m, t, step=16, y=None):
    y = t.top if y is None else y
    for z in lengths(t.z0 + 5, t.z1 - 5, step):
        for q in (-1, 1):
            m.box("trim", q * (t.W - 2.4) - 0.9, y, z - 0.6, q * (t.W - 2.4) + 0.9, y + 0.16, z + 0.6, M.steel, name="tie_plate", share="tie")
            m.ring("trim", (q * (t.W - 2.4), y + 0.24, z), 0.45, 0.8, 0.12, 8, M.chrome, 1, "tie_ring", "tiering")


def boards(m, t, mat, w=3.4, gap=0.0, x=None):
    """Lengthwise boards; each its own box, so the ends and gaps show."""
    x = t.W - 0.5 if x is None else x
    n = max(1, round(2 * x / w))
    w = 2 * x / n
    for i in range(n):
        a = -x + w * i
        m.box("trim", a + 0.09, t.floor, t.z0 + 0.1, a + w - 0.09, t.top + 0.04 * ((i * 7) % 3 - 1), t.z1 - 0.1, mat, name="deck_board", split=30)


def screws(m, t, color, step=9.0, n=8):
    x = t.W - 2.0
    for z in lengths(t.z0 + 1.5, t.z1 - 1.5, step):
        for i in range(n):
            a = -x + 2 * x * i / (n - 1)
            m.box("trim", a - 0.16, t.top + 0.02, z - 0.16, a + 0.16, t.top + 0.1, z + 0.16, M.flat(color, 0.02, edged=False), name="deck_screw", share="dscrew", ao=0, shades=False)


def deck_planks(m, t):
    boards(m, t, M.wood(OAK))
    screws(m, t, (84, 78, 72))
    rim(m, t, DARK)
    rings(m, t)


def deck_dark(m, t):
    """Tarred hardwood, with steel strips let into it for the wheels."""
    boards(m, t, M.wood((86, 62, 42)), 2.6)
    for x in (-t.W * 0.7, -t.W * 0.36, 0, t.W * 0.36, t.W * 0.7):
        m.box("trim", x - 0.45, t.top - 0.1, t.z0 + 0.3, x + 0.45, t.top + 0.14, t.z1 - 0.3, M.brushed((150, 153, 159)), name="deck_strip", split=30)
    rim(m, t, IRON)
    rings(m, t)


def deck_tread(m, t):
    m.box("trim", -t.W + 0.4, t.floor, t.z0, t.W - 0.4, t.top, t.z1, {"*": M.steel, "up": TREAD}, name="deck", split=16)
    rim(m, t, M.steel)
    rings(m, t)


def deck_steel(m, t):
    """Smooth plate, painted to match, with chain slots down the sides."""
    m.box("body", -t.W, t.floor, t.z0, t.W, t.top, t.z1, PAINT, name="deck", split=17)
    for z in lengths(t.z0 + 6, t.z1 - 6, 12):
        for q in (-1, 1):
            m.box("trim", q * (t.W - 1.8) - 1.1, t.top - 0.02, z - 0.45, q * (t.W - 1.8) + 1.1, t.top + 0.06, z + 0.45, M.void, name="chain_slot", share="cslot")
    for x in (-t.W * 0.5, t.W * 0.5):
        m.box("trim", x - 1.4, t.top - 0.02, t.z0 + 1, x + 1.4, t.top + 0.1, t.z1 - 1, M.flat((52, 53, 57), 0.22, edged=False), name="grip_strip", split=30)


def deck_aluminum(m, t):
    """Extruded planks that lock together: light, and it never rusts."""
    boards(m, t, {"*": ALU, "up": M.on(ALU, M.slats((196, 199, 205), (158, 161, 168), 0.75, 0.25, vertical=True))}, 4.0)
    rim(m, t, M.brushed((206, 209, 215)), h=1.7)
    for q in (-1, 1):
        for z in lengths(t.z0 + 4, t.z1 - 4, 14):
            m.box("trim", q * (t.W - 0.7) - 0.6, t.top, z - 1.0, q * (t.W - 0.7) + 0.6, t.top + 0.5, z + 1.0, M.steel, name="tie_cleat", share="cleat")


def deck_mesh(m, t):
    """Expanded steel. Mud, leaves and small change fall straight through."""
    n = max(1, round(t.len / 22))
    for i in range(n):
        a, b = t.z0 + 0.4 + (t.len - 0.8) * i / n, t.z0 + 0.4 + (t.len - 0.8) * (i + 1) / n
        for q in (-1, 1):
            l, r = sorted((0, q * (t.W - 0.4)))
            m.panel("trim", [(l, t.top - 0.2, a), (r, t.top - 0.2, a), (r, t.top - 0.2, b), (l, t.top - 0.2, b)], M.mesh((0, 0, 0), (92, 95, 101), 1.5, cut=True), out=(0, 1, 0), name="deck_mesh")
        m.box("trim", -t.W + 0.4, t.floor, b - 0.4, t.W - 0.4, t.top - 0.25, b + 0.4, IRON, name="deck_bar", split=16)
    rim(m, t, IRON)
    m.box("trim", -0.4, t.floor, t.z0, 0.4, t.top - 0.25, t.z1, IRON, name="deck_bar", split=30)


def deck_runways(m, t):
    """Two tracks of tread plate and nothing between them: for cars, and light."""
    a, b = t.W * 0.40, t.W - 0.2
    for q in (-1, 1):
        l, r = sorted((q * a, q * b))
        m.box("trim", l, t.floor, t.z0, r, t.top, t.z1, {"*": M.steel, "up": M.tread_plate((158, 161, 167))}, name="runway", split=16)
        m.box("trim", q * a - 0.3, t.floor, t.z0, q * a + 0.3, t.top + 0.5, t.z1, IRON, name="runway_lip", split=30)
        m.box("body", q * (t.W - 0.3) - 0.3, t.floor, t.z0, q * (t.W - 0.3) + 0.3, t.top + 0.9, t.z1, EDGED, name="runway_edge", split=30)
        for z in lengths(t.z0 + 6, t.z1 - 6, 20):
            c = q * (a + b) / 2
            m.box("trim", c - 2.6, t.top, z - 0.9, c + 2.6, t.top + 0.18, z + 0.9, YELLOW, name="wheel_strap", share="wstrap")
            m.box("trim", q * (t.W - 1.6) - 0.7, t.top + 0.1, z - 0.9, q * (t.W - 1.6) + 0.7, t.top + 1.0, z + 0.9, IRON, name="ratchet", share="ratch")
    for z in lengths(t.z0 + 0.6, t.z1 - 0.6, 13):
        m.box("trim", -a, t.floor + 0.2, z - 0.5, a, t.floor + 1.0, z + 0.5, DARK, name="deck_bar", split=16)
    m.box("trim", -a, t.floor + 0.2, t.z1 - 7, a, t.top, t.z1, TREAD, name="tail_plate")


def deck_rubber(m, t):
    """Black mats over plywood: easy on hooves and paint."""
    m.box("trim", -t.W + 0.4, t.floor, t.z0, t.W - 0.4, t.top - 0.3, t.z1, M.wood((176, 142, 98)), name="deck", split=16)
    stud = M.on(M.flat((40, 41, 44), 0.12, edged=False), M.dots((58, 60, 64), [((i + 0.5) / 8, (j + 0.5) / 8) for i in range(8) for j in range(8)], 0.3))
    n = max(1, round(t.len / 16))
    for i in range(n):
        for q in (-1, 1):
            l, r = sorted((q * 0.12, q * (t.W - 0.6)))
            m.box("trim", l, t.top - 0.35, t.z0 + t.len * i / n + 0.12, r, t.top, t.z0 + t.len * (i + 1) / n - 0.12, stud, name="deck_mat")
    rim(m, t, M.alu)


# ---------------------------------------------------------------- sides

def posts(t, step=16.0):
    return lengths(t.z0 + 1.0, t.z1 - 1.0, step)


def front_wall(m, t, bone, y0, y1, mat, name, th=0.6):
    m.box(bone, -t.W + 0.1, y0, t.z0 + 0.1, t.W - 0.1, y1, t.z0 + 0.1 + th, mat, name=name, split=17)


def side_rail(m, t):
    """Bent pipe, knee high."""
    h = 7.0
    y0, x = t.floor + 0.4, t.W - 0.6
    for q in (-1, 1):
        for z in posts(t):
            m.rod("body", (q * x, y0, z), (q * x, y0 + h, z), 0.5, PAINT, "rail_post", square=False)
        for y in (h * 0.52, h):
            for a, b in zip(posts(t), posts(t)[1:]):
                m.rod("body", (q * x, y0 + y, a - 0.3), (q * x, y0 + y, b + 0.3), 0.5, PAINT, "rail", square=False)
    for y in (h * 0.52, h):
        m.rod("body", (-x, y0 + y, t.z0 + 1.0), (x, y0 + y, t.z0 + 1.0), 0.5, PAINT, "rail", square=False)


def side_stake(m, t):
    """Boards on stakes, as farms have had since there were farms."""
    h = 13.0 if t.len > 50 else 11.0
    y0, x = t.top, t.W - 0.4
    wood = M.wood((172, 132, 84))
    for q in (-1, 1):
        for z in posts(t, 13.0):
            m.box("trim", q * x - 0.1 - 0.5 * (q > 0), t.floor - 1.6, z - 0.8, q * x + 0.1 + 0.5 * (q < 0), y0 + h + 0.8, z + 0.8, M.wood((142, 106, 66)), name="stake")
        for i in range(4):
            y = y0 + 0.6 + (h - 0.6) * i / 4
            m.box("trim", q * (x - 0.85) - 0.3, y, t.z0 + 0.4, q * (x - 0.85) + 0.3, y + h / 4 - 1.0, t.z1 - 0.4, wood, name="stake_board", split=30)
        for z in posts(t, 13.0):
            for i in range(4):
                bolt(m, q * (x + 0.35), y0 + 1.2 + (h - 0.6) * i / 4, z, 0, 0.26)
    for i in range(4):
        y = y0 + 0.6 + (h - 0.6) * i / 4
        m.box("trim", -x + 1.2, y, t.z0 + 0.4, x - 1.2, y + h / 4 - 1.0, t.z0 + 1.0, wood, name="stake_board", split=16)
    for a in (-x * 0.6, 0, x * 0.6):
        m.box("trim", a - 0.8, t.floor, t.z0 - 0.2, a + 0.8, y0 + h + 0.8, t.z0 + 0.4, M.wood((142, 106, 66)), name="stake")


def ribbed(step):
    """Folded sheet: a rib every `step` along it."""
    def f(F, rgba):
        PAINT(F, rgba)
        if abs(F.n[1]) > 0.5:
            return
        u = F.z if abs(F.n[0]) > 0.5 else F.x
        k = np.mod(u, step) / step
        rgba[..., :3] *= np.where(k < 0.14, 1.07, np.where(k < 0.24, 0.80, np.where(k > 0.92, 0.88, 1.0)))[..., None]
    f.decorated = True
    return f


def side_steel(m, t):
    """Folding steel panels, latched to posts."""
    h = 9.0
    y0, x = t.top - 0.6, t.W
    ps = lengths(t.z0 + 0.6, t.z1 - 0.6, 26.0)
    for q in (-1, 1):
        for z in ps:
            m.box("trim", q * (x - 0.6) - 0.65, t.floor - 1.0, z - 0.7, q * (x - 0.6) + 0.65, y0 + h + 0.4, z + 0.7, M.steel, name="side_post")
        for a, b in zip(ps, ps[1:]):
            m.box("body", q * (x - 0.5) - 0.4, y0, a + 0.8, q * (x - 0.5) + 0.4, y0 + h, b - 0.8, {"*": ribbed(3.25), "up": EDGED}, name="side_panel")
            m.box("trim", q * (x - 0.5) - 0.5, y0 + h - 0.1, a + 0.8, q * (x - 0.5) + 0.5, y0 + h + 0.35, b - 0.8, M.alu, name="side_cap")
            for z in (a + 1.6, b - 1.6):
                m.box("trim", q * x - 0.1, y0 + h - 2.4, z - 0.5, q * x + 0.35, y0 + h - 0.8, z + 0.5, M.chrome, name="side_latch", share="slatch")
                m.box("trim", q * x - 0.1, y0 - 0.5, z - 0.7, q * x + 0.4, y0 + 0.5, z + 0.7, IRON, name="side_hinge", share="shinge")
    front_wall(m, t, "body", y0, y0 + h, {"*": ribbed(3.4), "up": EDGED}, "front_panel", 0.8)


def side_mesh(m, t):
    """Wire mesh in a frame, for leaves and branches."""
    h = 16.0 if t.len > 50 else 13.0
    y0, x = t.floor + 0.6, t.W - 0.5
    wire = M.mesh((0, 0, 0), (60, 62, 68), 1.0, cut=True)
    ps = posts(t, 14.0)
    for q in (-1, 1):
        for z in ps:
            m.box("body", q * x - 0.45, y0, z - 0.45, q * x + 0.45, y0 + h, z + 0.45, EDGED, name="mesh_post")
        m.box("body", q * x - 0.45, y0 + h - 0.45, t.z0 + 0.5, q * x + 0.45, y0 + h + 0.45, t.z1 - 0.5, EDGED, name="mesh_rail", split=30)
        m.box("body", q * x - 0.35, y0 + h * 0.5 - 0.3, t.z0 + 0.5, q * x + 0.35, y0 + h * 0.5 + 0.3, t.z1 - 0.5, EDGED, name="mesh_rail", split=30)
        for a, b in zip(ps, ps[1:]):
            m.panel("trim", [(q * x, y0, a), (q * x, y0 + h, a), (q * x, y0 + h, b), (q * x, y0, b)], wire, out=(q, 0, 0), name="mesh")
    m.box("body", -x, y0 + h - 0.45, t.z0 + 0.5, x, y0 + h + 0.45, t.z0 + 1.4, EDGED, name="mesh_rail", split=16)
    m.panel("trim", [(-x, y0, t.z0 + 1.0), (0, y0, t.z0 + 1.0), (0, y0 + h, t.z0 + 1.0), (-x, y0 + h, t.z0 + 1.0)], wire, out=(0, 0, -1), name="mesh")
    m.panel("trim", [(x, y0, t.z0 + 1.0), (0, y0, t.z0 + 1.0), (0, y0 + h, t.z0 + 1.0), (x, y0 + h, t.z0 + 1.0)], wire, out=(0, 0, -1), name="mesh")


def side_grain(m, t):
    """Tall, smooth inside and ribbed out, with a catwalk to look in from."""
    h = min(24.0, t.tall - 8.0)
    y0, x = t.floor + 0.2, t.W
    for q in (-1, 1):
        m.box("body", q * (x - 0.6) - 0.35, y0, t.z0, q * (x - 0.6) + 0.35, y0 + h, t.z1, PAINT, name="grain_side", split=30)
        for z in lengths(t.z0 + 0.7, t.z1 - 0.7, 8.0):
            m.box("body", q * (x - 0.1) - 0.45, y0, z - 0.6, q * (x - 0.1) + 0.45, y0 + h - 0.6, z + 0.6, EDGED, name="grain_rib")
        m.box("trim", q * (x - 0.4) - 0.8, y0 + h - 0.6, t.z0, q * (x - 0.4) + 0.8, y0 + h + 0.7, t.z1, M.alu, name="grain_cap", split=30)
        m.box("trim", q * (x + 0.2) - 0.2, y0 + 1.2, t.z0 + 1, q * (x + 0.2) + 0.3, y0 + 2.4, t.z1 - 1, M.reflector(size=4.0), name="reflective_tape", split=24)
    front_wall(m, t, "body", y0, y0 + h, PAINT, "grain_front", 0.7)
    for a in (-x * 0.6, 0, x * 0.6):
        m.box("body", a - 0.6, y0, t.z0 - 0.6, a + 0.6, y0 + h, t.z0 + 0.1, EDGED, name="grain_rib")
    m.box("trim", -x, y0 + h - 0.6, t.z0 - 0.4, x, y0 + h + 0.7, t.z0 + 1.0, M.alu, name="grain_cap", split=17)
    for z in (t.z0 + t.len * 0.34, t.z0 + t.len * 0.67):
        m.box("trim", -x + 1, y0 + h - 0.2, z - 0.4, x - 1, y0 + h + 0.4, z + 0.4, M.alu, name="grain_tie", split=16)


def skin(m, t, y0, y1, side, bone="body", front=None, roof=None, r=1.6):
    """A closed body's skin: rounded where the sides and front meet the roof."""
    x = t.W
    front = front or side
    roof = roof or PAINT
    for q in (-1, 1):
        for a, b in zip(lengths(t.z0 + r, t.z1, 24), lengths(t.z0 + r, t.z1, 24)[1:]):
            m.panel(bone, [(q * x, y0, a), (q * x, y1 - r, a), (q * x, y1 - r, b), (q * x, y0, b)], side, out=(q, 0, 0), name="box_side", back=LINER)
            m.surface(bone, [(q * x, y1 - r, a), (q * (x - r * 0.3), y1 - r * 0.3, a), (q * (x - r * 0.3), y1 - r * 0.3, b), (q * x, y1 - r, b)], roof, out=(q, 0.5, 0), name="box_corner")
            m.surface(bone, [(q * (x - r * 0.3), y1 - r * 0.3, a), (q * (x - r), y1, a), (q * (x - r), y1, b), (q * (x - r * 0.3), y1 - r * 0.3, b)], roof, out=(q * 0.5, 1, 0), name="box_corner")
            l, rr = sorted((0, q * (x - r)))
            m.panel(bone, [(l, y1, a), (rr, y1, a), (rr, y1, b), (l, y1, b)], roof, out=(0, 1, 0), name="box_roof", back=LINER)
        # the front's rounded edges
        m.surface(bone, [(q * x, y0, t.z0 + r), (q * (x - r * 0.3), y0, t.z0 + r * 0.3), (q * (x - r * 0.3), y1 - r * 0.6, t.z0 + r * 0.3), (q * x, y1 - r, t.z0 + r)], front, out=(q, 0, -0.5), name="box_corner")
        m.surface(bone, [(q * (x - r * 0.3), y0, t.z0 + r * 0.3), (q * (x - r), y0, t.z0), (q * (x - r), y1 - r, t.z0), (q * (x - r * 0.3), y1 - r * 0.6, t.z0 + r * 0.3)], front, out=(q * 0.5, 0, -1), name="box_corner")
        l, rr = sorted((0, q * (x - r)))
        m.panel(bone, [(l, y0, t.z0), (rr, y0, t.z0), (rr, y1 - r, t.z0), (l, y1 - r, t.z0)], front, out=(0, 0, -1), name="box_front", back=LINER)
        m.surface(bone, [(l, y1 - r, t.z0), (rr, y1 - r, t.z0), (rr, y1, t.z0 + r), (l, y1, t.z0 + r)], roof, out=(0, 0.5, -1), name="box_corner")
        m.panel(bone, [(q * (x - r), y1 - r, t.z0), (q * (x - r * 0.3), y1 - r * 0.6, t.z0 + r * 0.3), (q * x, y1 - r, t.z0 + r), (q * (x - r * 0.3), y1 - r * 0.3, t.z0 + r), (q * (x - r), y1, t.z0 + r)], roof, out=(q, 1, -1), name="box_corner")


LINER = M.on(M.wood((186, 154, 110)), lambda F, c: c.__setitem__((np.mod(F.z, 12.0) < 0.3, slice(None, 3)), 96.0))


def doorway(m, t, y0, y1, bone="trim", mat=None):
    """The frame a box's back doors shut into."""
    mat = mat or M.alu
    x, z = t.W, t.z1
    both(m, bone, x - 1.2, y0, z - 1.0, x + 0.06, y1, z + 0.1, mat, name="door_frame")
    m.box(bone, -x + 1.2, y1 - 1.6, z - 1.0, x - 1.2, y1 + 0.06, z + 0.1, mat, name="door_header", split=16)


def seams(step, screwed=True):
    """Sheets riveted together every `step`."""
    def f(F, rgba):
        PAINT(F, rgba)
        if abs(F.n[1]) > 0.5:
            return
        u = F.z if abs(F.n[0]) > 0.5 else F.x
        k = np.mod(u, step)
        rgba[..., :3] *= np.where(k < 0.3, 0.72, np.where(k < 0.6, 1.08, 1.0))[..., None]
        if screwed:
            dot = (np.abs(k - 0.95) < 0.2) & (np.mod(F.y, 2.0) < 0.35)
            rgba[..., :3] *= np.where(dot, 0.74, 1.0)[..., None]
    f.decorated = True
    return f


def side_box(m, t):
    """A closed body: aluminium sheet on ribs, a door in the side, vents in the roof."""
    y0, y1 = t.floor - 0.2, t.floor + t.tall
    skin(m, t, y0, y1, seams(8.0))
    x = t.W
    both(m, "trim", x - 0.1, y0, t.z0 + 1.6, x + 0.35, y0 + 1.8, t.z1, M.alu, name="box_skirt", split=30)
    both(m, "trim", x - 0.05, y1 - 2.4, t.z0 + 1.6, x + 0.3, y1 - 1.7, t.z1, M.alu, name="box_trim", split=30)
    m.box("trim", -x + 1.6, y0, t.z0 - 0.35, x - 1.6, y0 + 7.0, t.z0 + 0.1, TREAD, name="stone_guard", split=16)
    doorway(m, t, y0, y1)
    # the side door, on the right near the front
    dz = t.z0 + min(6.0, t.len * 0.1)
    w, h = min(11.0, t.len * 0.34), min(23.0, t.tall - 4.0)
    m.box("body", x + 0.02, y0 + 1.6, dz, x + 0.34, y0 + 1.6 + h, dz + w, EDGED, name="side_door")
    m.box("trim", x + 0.02, y0 + 1.1, dz - 0.5, x + 0.26, y0 + 2.1 + h, dz + w + 0.5, M.alu, name="side_door_frame")
    m.box("trim", x + 0.3, y0 + 1.6 + h * 0.46, dz + w - 2.0, x + 0.8, y0 + 1.6 + h * 0.46 + 1.8, dz + w - 0.8, M.chrome, name="side_door_handle")
    for y in (0.18, 0.82):
        m.box("trim", x + 0.2, y0 + 1.6 + h * y - 0.8, dz - 0.4, x + 0.6, y0 + 1.6 + h * y + 0.8, dz + 0.6, M.chrome, name="side_door_hinge", share="sdhinge")
    for z in ((t.z0 + t.z1) / 2,) if t.len < 90 else (t.z0 + t.len * 0.3, t.z0 + t.len * 0.7):
        m.box("trim", -3.0, y1 - 0.1, z - 3.0, 3.0, y1 + 0.9, z + 3.0, M.flat((222, 224, 228), 0.05), name="roof_vent")
        m.box("trim", -2.4, y1 + 0.85, z - 2.4, 2.4, y1 + 1.2, z + 2.4, M.flat((196, 198, 203), 0.05), name="roof_vent")


def side_reefer(m, t):
    """Smooth, white inside, and cold: with a refrigerating unit on its nose."""
    y0, y1 = t.floor - 0.2, t.floor + t.tall
    skin(m, t, y0, y1, seams(24.0, False), r=1.0)
    x = t.W
    both(m, "trim", x - 0.1, y0, t.z0 + 1.0, x + 0.3, y0 + 1.4, t.z1, M.brushed((206, 209, 215)), name="box_skirt", split=30)
    doorway(m, t, y0, y1, mat=M.brushed((206, 209, 215)))
    w, h = min(11.0, x - 2.6), min(16.0, t.tall - 12.0)
    yb = y1 - h - 2.0
    grey = M.flat((228, 230, 233), 0.04)
    d = 4.2 if t.ball or t.neck else 4.0
    m.box("trim", -w, yb, t.z0 - d, w, y1 - 1.6, t.z0 + 0.1, grey, name="cooling_unit", split=16)
    m.box("trim", -w * 0.86, yb + 1.0, t.z0 - d - 0.25, w * 0.86, yb + h * 0.42, t.z0 - d + 0.1, M.slats((92, 95, 101), (24, 25, 28), 1.0, 0.5), name="cooling_grille", split=16)
    for q in (-1, 1):
        P.roundel(m, "trim", (q * w * 0.45, yb + h * 0.70, t.z0 - d - 0.12), 2, -1, h * 0.19, M.mesh((22, 23, 26), (120, 123, 129), 1.0), "cooling_fan", "cfan")
        m.ring("trim", (q * w * 0.45, yb + h * 0.70, t.z0 - d - 0.1), h * 0.19, h * 0.22, 0.2, 14, M.black, 2, "fan_ring", "cfanr")
    m.box("trim", -1.6, yb + h * 0.58, t.z0 - d - 0.2, 1.6, yb + h * 0.80, t.z0 - d + 0.1, M.label("-18", (90, 226, 255), (16, 20, 28)), name="cooling_panel")


def side_curtain(m, t):
    """A roof on posts, with a curtain either side pulled tight on straps."""
    y0, y1 = t.floor, t.floor + t.tall - 1.0
    x = t.W
    span = lengths(t.z0 + 1.6, t.z1 - 1.4, 24)

    def cloth(F, rgba):
        PAINT(F, rgba)
        u = F.z
        rgba[..., :3] *= (0.95 + 0.06 * np.sin(u * 1.35) + 0.03 * np.sin(u * 3.1 + F.y * 0.2))[..., None]
        k = np.mod(u - t.z0, 6.0)
        rgba[..., :3] *= np.where(np.abs(k - 3.0) < 0.12, 0.78, 1.0)[..., None]
    cloth.decorated = True
    for q in (-1, 1):
        for a, b in zip(span, span[1:]):
            m.panel("body", [(q * x, y0 + 0.8, a), (q * x, y1 - 1.2, a), (q * x, y1 - 1.2, b), (q * x, y0 + 0.8, b)], cloth, out=(q, 0, 0), name="curtain")
        for z in np.arange(t.z0 + 3.0, t.z1 - 1.0, 6.0):
            m.box("trim", q * x - 0.1, y0 - 1.6, z - 0.3, q * x + 0.24, y0 + 5.0, z + 0.3, M.flat((42, 43, 47), 0.06, edged=False), name="curtain_strap", share="cstrap")
            m.box("trim", q * x + 0.02, y0 + 1.0, z - 0.6, q * x + 0.5, y0 + 2.2, z + 0.6, M.chrome, name="curtain_buckle", share="cbuckle")
        m.box("trim", q * (x - 0.3) - 0.5, y1 - 1.4, t.z0, q * (x - 0.3) + 0.5, y1, t.z1, M.alu, name="curtain_rail", split=30)
        for z in (t.z0 + 0.6, t.z1 - 0.7):
            m.box("trim", q * (x - 0.6) - 0.65, y0, z - 0.7, q * (x - 0.6) + 0.65, y1, z + 0.7, M.alu, name="curtain_post")
        for z in lengths(t.z0, t.z1, 24)[1:-1]:
            m.box("trim", q * (x - 1.2) - 0.4, y0, z - 0.6, q * (x - 1.2) + 0.4, y1 - 1, z + 0.6, GALV, name="curtain_post")
    for a, b in zip(lengths(t.z0, t.z1, 24), lengths(t.z0, t.z1, 24)[1:]):
        for q in (-1, 1):
            l, r = sorted((0, q * (x - 0.2)))
            m.panel("trim", [(l, y1, a), (r, y1, a), (r, y1, b), (l, y1, b)], M.flat((226, 228, 231), 0.05, edged=False), out=(0, 1, 0), name="curtain_roof")
    m.box("trim", -x + 0.4, y0, t.z0, x - 0.4, y1, t.z0 + 0.7, {"*": M.flat((222, 224, 228), 0.05), "north": M.on(M.flat((222, 224, 228), 0.05), M.slats((228, 230, 233), (196, 198, 203), 3.0, 2.6, vertical=True))}, name="curtain_front", split=17)
    doorway(m, t, y0, y1)


def side_stock(m, t):
    """Slats to breathe through and a roof for the shade: for animals."""
    y0, y1 = t.floor, t.floor + 35.0  # room for a horse's head
    x = t.W - 0.3
    ps = lengths(t.z0 + 0.7, t.z1 - 0.7, 14.0)
    rows = [(0.0, 7.6), (9.4, 13.0), (14.8, 18.4), (20.2, 23.8)]
    for q in (-1, 1):
        for z in ps:
            m.box("body", q * x - 0.5, y0, z - 0.7, q * x + 0.5, y1 - 0.8, z + 0.7, EDGED, name="stock_post")
        for a, b in rows:
            m.box("body", q * x - 0.3, y0 + a, t.z0 + 0.4, q * x + 0.3, y0 + b, t.z1 - 0.4, {"*": ribbed(4.0) if a == 0 else PAINT}, name="stock_slat", split=28)
        m.box("body", q * x - 0.6, y1 - 1.6, t.z0, q * x + 0.6, y1, t.z1, EDGED, name="stock_rail", split=30)
        m.box("trim", q * (x + 0.45) - 0.15, y0 + 3.0, t.z0 + 1, q * (x + 0.45) + 0.1, y0 + 4.2, t.z1 - 1, M.reflector(size=4.0), name="reflective_tape", split=24)
    # an arched roof
    n = 6
    arc = [(x * math.cos(math.radians(180 * (i / n))), y1 + 2.4 * math.sin(math.radians(180 * i / n))) for i in range(n + 1)]
    for (xa, ya), (xb, yb) in zip(arc, arc[1:]):
        for a, b in zip(lengths(t.z0, t.z1, 24), lengths(t.z0, t.z1, 24)[1:]):
            m.surface("body", [(xa, ya, a), (xb, yb, a), (xb, yb, b), (xa, ya, b)], PAINT, out=(0, 1, 0), name="stock_roof")
    for z in (t.z0, t.z1):
        m.panel("body", [(xx, yy, z) for xx, yy in arc], PAINT, out=(0, 0, 1 if z > 0 else -1), name="stock_gable")
    m.box("body", -x, y0, t.z0, x, y0 + 13.0, t.z0 + 0.6, ribbed(4.0), name="stock_front", split=17)
    for a, b in ((14.8, 18.4), (20.2, 23.8)):
        m.box("body", -x, y0 + a, t.z0, x, y0 + b, t.z0 + 0.6, PAINT, name="stock_front", split=17)
    for a in (-x * 0.5, 0, x * 0.5):
        m.box("body", a - 0.6, y0, t.z0 - 0.3, a + 0.6, y1, t.z0 + 0.3, EDGED, name="stock_post")


def side_tank(m, t):
    """A tank on saddles, with a hatch on top, a ladder, and valves underneath."""
    R = min(t.W - 2.2, 13.6)
    c = t.top + R + 1.0
    z0, z1 = t.z0 + 2.0, t.z1 - 2.0
    n = 18
    shell = M.on(PAINT)
    ring = [(R * math.sin(2 * math.pi * i / n + math.pi / n), c + R * math.cos(2 * math.pi * i / n + math.pi / n)) for i in range(n + 1)]
    for (xa, ya), (xb, yb) in zip(ring, ring[1:]):
        for a, b in zip(lengths(z0 + 2, z1 - 2, 24), lengths(z0 + 2, z1 - 2, 24)[1:]):
            m.surface("body", [(xa, ya, a), (xb, yb, a), (xb, yb, b), (xa, ya, b)], shell, out=(xa + xb, ya + yb - 2 * c, 0), name="tank")
        for z, e, s in ((z0 + 2, z0, -1), (z1 - 2, z1, 1)):  # dished ends
            k = 0.72
            m.surface("body", [(xa, ya, z), (xb, yb, z), (xb * k, c + (yb - c) * k, e), (xa * k, c + (ya - c) * k, e)], shell, out=(xa + xb, ya + yb - 2 * c, s * 2 * R), name="tank_end")
    for e, s in ((z0, -1), (z1, 1)):
        P.roundel(m, "body", (0, c, e), 2, s, R * 0.73, PAINT, "tank_end")
    for z in lengths(z0 + 5, z1 - 5, 24):
        m.ring("trim", (0, c, z), R - 0.1, R + 0.25, 0.5, n, ALU, 2, "tank_band", "tband")
        m.box("trim", -R * 0.8, t.top - 0.4, z - 1.0, R * 0.8, c - R * 0.62, z + 1.0, DARK, name="saddle", split=16)
    m.box("trim", -2.4, c + R - 0.2, z0 + 3, 2.4, c + R + 0.3, z1 - 3, TREAD, name="catwalk", split=30)
    for z in (((z0 + z1) / 2,) if t.len < 90 else (z0 + (z1 - z0) * 0.3, z0 + (z1 - z0) * 0.7)):
        P.tube(m, "trim", (0, c + R, z), (0, c + R + 1.6, z), 2.2, ALU, 12, "hatch")
        m.ring("trim", (0, c + R + 1.5, z), 1.2, 1.6, 0.2, 10, RED, 1, "hatch_wheel", "hatchw")
    for q in (-1, 1):
        m.rod("trim", (q * 1.7, t.top, z1 + 0.6), (q * 1.7, c + R + 1.2, z1 - 0.2), 0.3, ALU, "ladder_rail")
        P.tube(m, "trim", (q * 5.0, t.top + 1.6, z1 - 1.0), (q * 5.0, t.top + 1.6, z1 + 1.6), 1.0, M.steel, 8, "valve")
        P.tube(m, "trim", (q * 5.0, t.top + 1.6, z1 + 1.4), (q * 5.0, t.top + 1.6, z1 + 2.0), 1.35, RED if q < 0 else M.flat((40, 90, 200), 0.05), 8, "valve_cap")
    for y in np.arange(t.top + 1.4, c + R + 0.6, 2.2):
        m.box("trim", -1.7, y - 0.2, z1 + 0.2, 1.7, y + 0.2, z1 + 0.7, ALU, name="ladder_rung", share="trung")
    with_placard(m, t, c, R)


def with_placard(m, t, c, R):
    for q in (-1, 1):
        x = q * (R + 0.12)
        z = (t.z0 + t.z1) / 2
        m.panel("trim", [(x, c - 2.4, z), (x, c, z - 2.4), (x, c + 2.4, z), (x, c, z + 2.4)], M.flat((222, 40, 34), 0.03, edged=False), out=(q, 0, 0), name="placard")
        m.panel("trim", [(x + q * 0.05, c - 1.0, z - 0.6), (x + q * 0.05, c + 1.2, z - 0.1), (x + q * 0.05, c + 1.2, z + 0.1), (x + q * 0.05, c - 1.0, z + 0.6)], M.flat((250, 250, 250), 0.0, edged=False), out=(q, 0, 0), name="placard")


def side_logs(m, t):
    """Steel bunks with stakes, chained round a load of logs."""
    zs = lengths(t.z0 + 5.0, t.z1 - 5.0, 30.0)
    x = t.W - 0.8
    h = 19.0 if t.len > 50 else 14.0
    for z in zs:
        m.box("trim", -x, t.top - 0.2, z - 1.2, x, t.top + 1.4, z + 1.2, DARK, name="bunk", split=16)
        for q in (-1, 1):
            m.box("body", q * x - 0.8, t.top, z - 0.9, q * x + 0.8, t.top + h, z + 0.9, EDGED, name="log_stake")
            m.box("trim", q * x - 0.85, t.top + h - 0.1, z - 0.95, q * x + 0.85, t.top + h + 0.6, z + 0.95, YELLOW, name="stake_cap")
    # a headboard to keep them out of the cab
    for a in np.linspace(-x, x, 6):
        m.box("body", a - 0.6, t.top, t.z0 + 0.4, a + 0.6, t.top + h + 3, t.z0 + 1.6, EDGED, name="headboard")
    for y in (t.top + 2, t.top + h * 0.6, t.top + h + 2.4):
        m.box("body", -x, y - 0.6, t.z0 + 0.3, x, y + 0.6, t.z0 + 1.7, EDGED, name="headboard", split=17)


# ---------------------------------------------------------------- gates: hinged at the bed's back edge

def leaf_y(t):
    return t.back + 0.9


def gate_drop(m, t):
    """A tailgate that drops flat."""
    x, y, z, h = t.W - 1.6, leaf_y(t), t.tail, 9.0
    m.box("move_paint", -x, y, z - 0.9, x, y + h, z - 0.1, {"*": ribbed(3.4), "up": EDGED}, name="tailgate", split=17)
    m.box("move", -x, y + h - 0.2, z - 1.0, x, y + h + 0.3, z, M.alu, name="tailgate_cap", split=17)
    for q in (-1, 1):
        P.tube(m, "trim", (q * x * 0.7 - 1.4, y - 0.2, z - 0.5), (q * x * 0.7 + 1.4, y - 0.2, z - 0.5), 0.5, IRON, 8, "gate_hinge", "ghinge")
        m.box("move", q * (x - 1.0) - 0.6, y + h - 2.4, z - 0.2, q * (x - 1.0) + 0.6, y + h - 0.8, z + 0.3, M.chrome, name="gate_latch", share="glatch")


def ramp_len(t):
    """Long enough to reach the ground at a slope a car can climb."""
    return min(34.0, max(22.0, (t.back + 1.0) * 1.75))


def gate_ramp(m, t):
    """A wire ramp the width of the trailer, that stands up behind the load."""
    x, y, z, L = t.W - 0.8, leaf_y(t), t.tail, ramp_len(t)
    wire = M.mesh((0, 0, 0), (60, 62, 68), 1.0, cut=True)
    for q in (-1, 1):
        m.box("move_paint", q * (x - 0.5) - 0.5, y, z + 0.0, q * (x - 0.5) + 0.5, y + L, z + 1.1, EDGED, name="ramp_side")
        l, r = sorted((0.0, q * (x - 0.6)))
        for a, b in ((0, L / 2), (L / 2, L)):
            m.panel("move", [(l, y + a, z + 0.3), (r, y + a, z + 0.3), (r, y + b, z + 0.3), (l, y + b, z + 0.3)], wire, out=(0, 0, -1), name="ramp_mesh")
        P.tube(m, "trim", (q * x * 0.75 - 1.8, y - 0.2, z + 0.4), (q * x * 0.75 + 1.8, y - 0.2, z + 0.4), 0.55, IRON, 8, "gate_hinge", "ghinge2")
        m.rod("trim", (q * (x - 1.8), y - 0.2, z + 0.4), (q * (x - 5.0), y - 0.2, z + 0.4), 0.42, M.flat((40, 104, 196), 0.05), "ramp_spring")
    for k in lengths(0.5, L - 0.5, 5.2):
        m.box("move_paint", -x + 1.0, y + k - 0.5, z + 0.1, x - 1.0, y + k + 0.5, z + 1.0, EDGED, name="ramp_bar", split=16)


def gate_ramps(m, t):
    """Two ramps for two wheels each, folded up at the back."""
    y, z, L = leaf_y(t), t.tail, ramp_len(t)
    a, b = t.W * 0.42, t.W - 0.6
    for q in (-1, 1):
        for x in (a, b):
            m.box("move_paint", q * x - 0.45, y, z + 0.1, q * x + 0.45, y + L, z + 1.7, EDGED, name="ramp_rail")
        l, r = sorted((q * (a + 0.4), q * (b - 0.4)))
        for k in lengths(1.4, L - 1.0, 2.9):
            m.box("move", l, y + k - 0.45, z + 0.3, r, y + k + 0.45, z + 1.2, {"*": M.steel, "north": TREAD}, name="ramp_rung")
        P.tube(m, "trim", (q * (a - 0.8), y - 0.3, z + 0.9), (q * (b + 0.5), y - 0.3, z + 0.9), 0.65, IRON, 8, "gate_hinge")
        m.rod("move", (q * (a + b) / 2, y + L - 1.2, z + 1.4), (q * (a + b) / 2, y + L * 0.55, z + 2.6), 0.4, M.chrome, "ramp_prop")
    m.box("trim", -a + 1.0, y - 1.0, z + 0.0, a - 1.0, y + 0.4, z + 1.0, TREAD, name="gate_sill", split=16)


def closed(t):
    """How high a closed body's back is."""
    return t.floor + t.tall


def gate_doors(m, t):
    """Two barn doors, with bars that turn to lock them."""
    x, y0, y1, z = t.W - 1.3, t.floor + 0.4, closed(t) - 1.8, t.z1
    for q in (-1, 1):
        l, r = sorted((q * 0.12, q * x))
        m.box("move_paint", l, y0, z - 0.3, r, y1, z + 0.4, {"*": seams(5.0, False)}, name="barn_door")
        for xx in (0.30, 0.68):
            a = q * x * xx
            P.tube(m, "move", (a, y0 + 0.2, z + 0.9), (a, y1 - 0.2, z + 0.9), 0.34, M.chrome, 8, "lock_rod", "lrod")
            for yy in (y0 + 1.4, (y0 + y1) / 2, y1 - 1.4):
                m.box("move", a - 0.7, yy - 0.5, z + 0.35, a + 0.7, yy + 0.5, z + 1.2, M.steel, name="rod_guide", share="rguide")
            m.box("move", min(a, a + q * 3.2), y0 + (y1 - y0) * 0.34 - 0.35, z + 1.0, max(a, a + q * 3.2), y0 + (y1 - y0) * 0.34 + 0.35, z + 1.5, M.chrome, name="lock_handle")
        for yy in lengths(y0 + 2.6, y1 - 2.6, 9.0):
            m.box("move", q * x - 0.9, yy - 0.7, z + 0.1, q * x + 0.5, yy + 0.7, z + 0.75, M.steel, name="door_hinge", share="dhinge")
        m.box("move", l + 0.4, y0 + 0.8, z + 0.38, r - 0.4, y0 + 2.0, z + 0.5, M.reflector(size=3.0), name="reflective_tape")


def gate_roller(m, t):
    """It rolls up under the roof."""
    x, y0, y1, z = t.W - 1.3, t.floor + 0.4, closed(t) - 1.8, t.z1

    def slatted(F, rgba):
        PAINT(F, rgba)
        k = np.mod(F.y - y0, 3.6)
        rgba[..., :3] *= np.where(k < 0.3, 0.70, np.where(k < 0.7, 1.08, np.where(k > 3.3, 0.9, 1.0)))[..., None]
    slatted.decorated = True
    m.box("move_paint", -x, y0, z - 0.7, x, y1, z - 0.1, slatted, name="roller_door", split=17)
    m.box("move", -x, y0, z - 0.8, x, y0 + 1.0, z + 0.1, RUB, name="roller_seal", split=17)
    m.box("move", -2.0, y0 + 2.0, z - 0.2, 2.0, y0 + 3.2, z + 0.5, M.chrome, name="roller_handle")
    m.rod("move", (0, y0 + 2.0, z + 0.2), (0, y0 - 2.0, z + 0.4), 0.18, M.flat((196, 170, 60), 0.05), "roller_strap")


def gate_ramp_door(m, t):
    """The whole back of a box, hinged along its foot."""
    x, y0, z = t.W - 1.3, t.floor + 0.4, t.z1
    y1 = closed(t) - 1.8
    m.box("move_paint", -x, y0, z - 0.3, x, y1, z + 0.5, {"*": seams(6.5, False), "north": TREAD}, name="ramp_door", split=17)
    for q in (-1, 1):
        m.box("move", q * x * 0.72 - 0.5, y0 + 0.6, z + 0.45, q * x * 0.72 + 0.5, y1 - 0.6, z + 0.9, M.alu, name="ramp_door_rib", split=30)
        m.box("move", q * (x - 0.9) - 0.8, y1 - 4.0, z + 0.3, q * (x - 0.9) + 0.8, y1 - 1.6, z + 1.2, M.chrome, name="ramp_door_latch")
        P.tube(m, "trim", (q * x * 0.7 - 2.0, y0 - 0.3, z + 0.3), (q * x * 0.7 + 2.0, y0 - 0.3, z + 0.3), 0.55, IRON, 8, "gate_hinge", "ghinge3")
        m.rod("trim", (q * (x + 0.5), y1 - 1.0, z + 0.3), (q * (x + 0.5), y0 + 1.0, z + 0.3), 0.22, M.chrome, "ramp_cable")
    m.box("move", -x + 1.0, y0 + (y1 - y0) * 0.5 - 0.6, z + 0.48, x - 1.0, y0 + (y1 - y0) * 0.5 + 0.6, z + 0.62, M.reflector(size=3.0), name="reflective_tape", split=16)


def gate_bar(m, t):
    """A pipe gate on two pins."""
    x, y, z, h = t.W - 1.0, leaf_y(t), t.tail - 0.6, 6.4
    for yy in (y + 0.6, y + h):
        m.rod("move_paint", (-x, yy, z), (x, yy, z), 0.5, PAINT, "gate_bar", square=False)
    for a in np.linspace(-x + 0.5, x - 0.5, 6):
        m.rod("move_paint", (a, y + 0.6, z), (a, y + h, z), 0.42, PAINT, "gate_bar", square=False)
    for q in (-1, 1):
        m.box("trim", q * (x + 0.3) - 0.6, y - 0.8, z - 0.7, q * (x + 0.3) + 0.6, y + 1.4, z + 0.7, IRON, name="gate_pin")


# ---------------------------------------------------------------- tops

def top_canvas(m, t):
    """Hoops and canvas, wagon-train style."""
    y0, x = t.top + 7.0, t.W - 0.4
    H = min(26.0, t.tall - 9.0)
    n = 10
    arc = [(x * math.cos(math.pi * i / n), y0 + H * math.sin(math.pi * i / n) ** 0.62) for i in range(n + 1)]
    hoops = lengths(t.z0 + 1.2, t.z1 - 1.2, 15.0)

    def canvas(F, rgba):
        PAINT(F, rgba)
        d = np.min([np.abs(F.z - h) for h in hoops], 0)
        rgba[..., :3] *= (0.90 + 0.13 * np.exp(-d * 0.55) + 0.02 * np.sin(F.y * 2.0))[..., None]
    canvas.decorated = True
    for a, b in zip(hoops, hoops[1:]):
        mid = (a + b) / 2
        for (xa, ya), (xb, yb) in zip(arc, arc[1:]):
            s = lambda px, py: (px * 0.985, y0 + (py - y0) * 0.975, mid)
            m.surface("body", [(xa, ya, a), (xb, yb, a), s(xb, yb), s(xa, ya)], canvas, out=((xa + xb), (ya + yb - 2 * y0) + 1, 0), name="canvas", back=M.flat((186, 178, 160), 0.06, edged=False))
            m.surface("body", [s(xa, ya), s(xb, yb), (xb, yb, b), (xa, ya, b)], canvas, out=((xa + xb), (ya + yb - 2 * y0) + 1, 0), name="canvas", back=M.flat((186, 178, 160), 0.06, edged=False))
    for z in hoops:
        for q in (-1, 1):
            m.rod("trim", (q * x, t.top, z), (q * x, y0 + 0.4, z), 0.45, GALV, "hoop_post")
        for (xa, ya), (xb, yb) in zip(arc, arc[1:]):
            m.rod("trim", (xa * 0.985, ya - 0.3, z), (xb * 0.985, yb - 0.3, z), 0.3, GALV, "hoop")
    for q in (-1, 1):
        m.rod("trim", (q * (x + 0.2), y0 + 0.2, hoops[0]), (q * (x + 0.2), y0 + 0.2, hoops[-1]), 0.26, M.flat((222, 206, 164), 0.06), "canvas_rope")
        for z in np.arange(hoops[0] + 3, hoops[-1] - 1, 7.0):
            m.rod("trim", (q * (x + 0.2), y0 + 0.2, z), (q * (x + 0.3), t.top + 0.6, z + 1.2), 0.16, M.flat((222, 206, 164), 0.06), "canvas_rope")


def top_tarp(m, t):
    """A tarp rolled across on arms, tied down at the edges."""
    y, x = t.top + 16.6, t.W + 0.3
    if t.len < 60:
        y = t.top + 14.0
    ts = lengths(t.z0 + 0.4, t.z1 - 0.4, 12)

    def sheet(F, rgba):
        PAINT(F, rgba)
        rgba[..., :3] *= (0.95 + 0.05 * np.sin(F.z * 0.9 + F.x * 0.25))[..., None]
    sheet.decorated = True
    for i, (a, b) in enumerate(zip(ts, ts[1:])):
        for q in (-1, 1):
            m.surface("body", [(0, y + 1.8, a), (q * x, y, a), (q * x, y, b), (0, y + 1.8, b)], sheet, out=(0, 1, 0), name="tarp", back=M.flat((60, 62, 68), 0.06, edged=False))
            m.surface("body", [(q * x, y, a), (q * x, y - 3.0, a), (q * x, y - 3.0, b), (q * x, y, b)], sheet, out=(q, 0, 0), name="tarp")
        m.rod("trim", (0, y + 1.6, a), (0, y + 1.6, b), 0.3, GALV, "tarp_ridge")
    for z in ts[::2]:
        for q in (-1, 1):
            m.rod("trim", (q * (x - 0.6), t.top, z), (q * (x - 0.6), y - 0.2, z), 0.4, GALV, "tarp_post")
            m.rod("trim", (q * (x - 0.6), y - 0.3, z), (0, y + 1.5, z), 0.3, GALV, "tarp_bow")
            m.rod("trim", (q * (x + 0.05), y - 2.8, z), (q * (x + 0.1), t.top + 0.4, z), 0.14, M.flat((236, 186, 34), 0.05), "tarp_cord")
    for z in (ts[0], ts[-1]):
        m.panel("body", [(-x, y, z), (0, y + 1.8, z), (x, y, z), (x, y - 3.0, z), (-x, y - 3.0, z)], sheet, out=(0, 0, 1 if z > 0 else -1), name="tarp")


def top_rack(m, t):
    """A rack over the load, with a ladder and pipes tied to it."""
    y, x = t.top + 23.0, t.W - 0.8
    zs = lengths(t.z0 + 2.0, t.z1 - 2.0, 30.0)
    for z in zs:
        for q in (-1, 1):
            m.box("body", q * x - 0.6, t.top, z - 0.6, q * x + 0.6, y, z + 0.6, EDGED, name="rack_post")
            m.rod("body", (q * x, y - 4.0, z), (q * (x - 4.0), y - 0.2, z), 0.4, PAINT, "rack_brace")
        m.box("body", -x - 0.6, y - 0.6, z - 0.6, x + 0.6, y + 0.6, z + 0.6, EDGED, name="rack_bar", split=17)
        m.box("trim", -x - 0.9, y + 0.5, z - 0.5, -x - 0.1, y + 2.0, z + 0.5, M.steel, name="rack_stop")
        m.box("trim", x + 0.1, y + 0.5, z - 0.5, x + 0.9, y + 2.0, z + 0.5, M.steel, name="rack_stop")
    for q in (-1, 1):
        m.box("body", q * x - 0.5, y - 0.5, zs[0], q * x + 0.5, y + 0.5, zs[-1], EDGED, name="rack_rail", split=30)
    a, b = zs[0] - 1.0, min(zs[-1] + 1.0, zs[0] + 56)
    for xx in (-x + 2.0, -x + 7.0):
        m.box("trim", xx - 0.35, y + 0.6, a, xx + 0.35, y + 1.7, b, YELLOW, name="ladder_side", split=30)
    for z in np.arange(a + 1.5, b - 0.5, 3.0):
        m.box("trim", -x + 2.2, y + 0.9, z - 0.3, -x + 6.8, y + 1.4, z + 0.3, M.alu, name="ladder_rung", share="lrung")
    for i, (xx, r, c) in enumerate(((x - 2.0, 0.8, (206, 122, 72)), (x - 4.0, 0.8, (206, 122, 72)), (x - 6.4, 1.1, (222, 224, 228)))):
        for u, v in zip(lengths(a, b - 4, 26), lengths(a, b - 4, 26)[1:]):
            P.tube(m, "trim", (xx, y + 0.6 + r, u), (xx, y + 0.6 + r, v), r, M.flat(c, 0.05), 8, "rack_pipe")
    m.box("trim", x - 7.0, y + 1.0, b - 4.2, x - 5.6, y + 2.6, b - 4.0, RED, name="rack_flag")


# ---------------------------------------------------------------- what goes at the front: on the tongue, or on the bed's nose

def perch(t):
    """Where there's room for it: the middle's z, its floor's y, half as wide as it can be."""
    if t.ball:
        return t.z0 - 5.4, BALL + 1.0, 7.0 if t.len < 50 else 8.6
    return {"gooseneck": (t.z0 - 14.0, 30.9, 6.2), "semi": (t.z0 + 5.0, t.top, 11.0), "lowboy": (t.nose + 12.0, 24.7, 11.0)}[t.id.split("_")[0]]


def tongue_toolbox(m, t):
    z, y, w = perch(t)
    d = 3.8
    m.box("trim", -w, y, z - d, w, y + 6.2, z + d, TREAD, name="toolbox", split=16)
    m.box("trim", -w - 0.3, y + 6.0, z - d - 0.3, w + 0.3, y + 7.0, z + d + 0.3, M.tread_plate((168, 171, 178)), name="toolbox_lid", split=16)
    for q in (-1, 1):
        m.box("trim", q * w * 0.55 - 0.8, y + 4.6, z - d - 0.4, q * w * 0.55 + 0.8, y + 6.4, z - d, M.black, name="toolbox_latch")
        m.box("trim", q * w - 0.05 - 0.3 * (q < 0), y + 2.6, z - 1.4, q * w + 0.05 + 0.3 * (q > 0), y + 3.4, z + 1.4, M.steel, name="toolbox_handle")


def tongue_spare(m, t):
    z, y, w = perch(t)
    r = t.r
    m.box("trim", -0.9, y - 0.6, z - 0.9, 0.9, y + r + 1.4, z + 0.9, IRON, name="spare_post")
    c = (0, y + r + 0.6, z - 1.6)
    m.ring("trim", c, r * 0.62, r, 1.7, 18, RUB, 2, "spare_tire", "sparet")
    P.roundel(m, "trim", (0, c[1], c[2] - 1.5), 2, -1, r * 0.64, M.on(M.steel, M.dots((52, 54, 60), [(0.5 + 0.28 * math.cos(u), 0.5 + 0.28 * math.sin(u)) for u in np.linspace(0, 2 * math.pi, 6)[:-1]], 0.4)), "spare_rim")
    P.roundel(m, "trim", (0, c[1], c[2] + 1.5), 2, 1, r * 0.64, M.flat((52, 54, 60), 0.06), "spare_rim")
    P.tube(m, "trim", (0, c[1], c[2] - 2.2), (0, c[1], c[2] - 1.4), 0.9, M.chrome, 8, "spare_nut")


def tongue_winch(m, t):
    """For what won't drive aboard by itself."""
    z, y, w = perch(t)
    top = max(y, t.top) + 0.4
    if t.ball:
        both(m, "trim", 3.4, y - 0.4, z - 1.0, 4.6, top + 0.4, z + 1.0, IRON, name="winch_stand")
        m.box("trim", -5.0, top - 0.4, z - 2.4, 5.0, top + 0.4, z + 2.6, IRON, name="winch_plate")
    P.tube(m, "trim", (-2.6, top + 2.2, z), (2.6, top + 2.2, z), 1.3, M.slats((186, 189, 196), (120, 123, 130), 0.5, 0.25, vertical=True), 10, "winch_drum")
    for q in (-1, 1):
        m.box("trim", q * 3.0 - 0.45, top + 0.2, z - 1.8, q * 3.0 + 0.45, top + 4.0, z + 1.8, M.flat((52, 54, 60), 0.05), name="winch_cheek")
    P.tube(m, "trim", (3.4, top + 2.2, z), (6.6, top + 2.2, z), 1.5, M.flat((206, 40, 36), 0.05), 10, "winch_motor")
    P.tube(m, "trim", (-5.4, top + 2.2, z), (-3.4, top + 2.2, z), 1.6, M.flat((62, 64, 70), 0.05), 10, "winch_gears")
    m.rod("trim", (0, top + 3.2, z + 0.8), (0, max(top + 1.0, t.top + 1.0), z + 7.4), 0.2, M.steel, "winch_rope")
    m.box("trim", -0.6, max(top + 0.4, t.top + 0.2), z + 7.0, 0.6, max(top + 1.6, t.top + 1.4), z + 8.6, RED, name="winch_hook")


def tongue_propane(m, t):
    z, y, w = perch(t)
    m.box("trim", -5.6, y, z - 2.8, 5.6, y + 0.8, z + 2.8, IRON, name="bottle_tray")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 2.8, y + 0.8, z), (q * 2.8, y + 8.0, z), 2.4, M.flat((232, 234, 237), 0.04), 14, "gas_bottle")
        P.tube(m, "trim", (q * 2.8, y + 8.0, z), (q * 2.8, y + 8.9, z), 1.6, M.flat((222, 224, 228), 0.04), 12, "gas_shoulder")
        m.ring("trim", (q * 2.8, y + 9.6, z), 1.1, 1.4, 0.7, 10, M.flat((222, 224, 228), 0.04), 1, "gas_collar", "gcollar")
        P.tube(m, "trim", (q * 2.8, y + 8.8, z), (q * 2.8, y + 10.4, z), 0.4, ZINC, 6, "gas_valve")
    m.rod("trim", (-2.8, y + 10.0, z), (2.8, y + 10.0, z), 0.2, M.black, "gas_hose")
    m.rod("trim", (0, y + 0.6, z), (0, y + 11.4, z), 0.3, M.steel, "bottle_rod")
    m.box("trim", -1.0, y + 10.9, z - 0.5, 1.0, y + 11.6, z + 0.5, M.steel, name="bottle_nut")


def tongue_generator(m, t):
    z, y, w = perch(t)
    case = M.flat((206, 44, 38), 0.05)
    m.box("trim", -5.8, y + 0.6, z - 3.4, 5.8, y + 7.6, z + 3.4, case, name="generator")
    m.box("trim", -5.2, y + 1.4, z - 3.6, -0.4, y + 6.6, z - 3.3, M.slats((74, 76, 82), (22, 23, 26), 1.0, 0.5), name="generator_grille")
    m.box("trim", 0.4, y + 2.2, z - 3.65, 5.0, y + 6.4, z - 3.3, M.flat((36, 37, 41), 0.05), name="generator_panel")
    for x in (1.4, 3.2):
        m.box("trim", x, y + 2.8, z - 3.8, x + 1.2, y + 4.0, z - 3.6, M.flat((232, 234, 237), 0.03), name="generator_socket")
    m.box("lights", 1.4, y + 5.0, z - 3.8, 2.0, y + 5.6, z - 3.6, M.flat((90, 230, 120), 0.0, edged=False), name="generator_lamp")
    P.tube(m, "trim", (-2.4, y + 7.6, z), (-2.4, y + 8.4, z), 1.0, M.black, 8, "fuel_cap")
    for q in (-1, 1):
        for zz in (z - 3.0, z + 3.0):
            m.box("trim", q * 6.0 - 0.3, y, zz - 0.4, q * 6.0 + 0.3, y + 9.0, zz + 0.4, M.black, name="generator_cage", share="gcage")
        m.rod("trim", (q * 6.0, y + 8.7, z - 3.2), (q * 6.0, y + 8.7, z + 3.2), 0.35, M.black, "generator_cage")
    P.tube(m, "trim", (4.4, y + 7.4, z + 1.4), (4.4, y + 9.6, z + 1.4), 0.6, M.steel, 8, "generator_exhaust")


def tongue_headboard(m, t):
    """A rack across the front, with a window in it, to stop what comes forward."""
    x, y0, z = t.W - 0.4, t.top, t.z0 + 0.2
    h = 18.0 if t.len > 50 else 14.0
    if t.low:
        h = 28.0
    for a in (-x + 0.6, -x * 0.36, x * 0.36, x - 0.6):
        m.box("body", a - 0.65, y0 - 1.0, z - 0.9, a + 0.65, y0 + h, z + 0.4, EDGED, name="headboard_post")
    for y in (y0 + 0.8, y0 + h * 0.45, y0 + h):
        m.box("body", -x, y - 0.65, z - 0.8, x, y + 0.65, z + 0.3, EDGED, name="headboard_rail", split=17)
    wire = M.mesh((0, 0, 0), (74, 76, 82), 1.5, cut=True)
    m.panel("trim", [(-x + 1.2, y0 + h * 0.45, z - 0.2), (x - 1.2, y0 + h * 0.45, z - 0.2), (x - 1.2, y0 + h - 0.6, z - 0.2), (-x + 1.2, y0 + h - 0.6, z - 0.2)], wire, out=(0, 0, -1), name="headboard_mesh")
    m.box("body", -x + 1.2, y0 + 1.2, z - 0.4, x - 1.2, y0 + h * 0.45 - 0.4, z, PAINT, name="headboard_plate", split=16)
    for q in (-1, 1):
        m.panel("body", [(q * x, y0, z), (q * x, y0 + h * 0.7, z), (q * x, y0, z + 7.0)], PAINT, out=(q, 0, 0), name="headboard_gusset")
        m.box("lights", q * (x - 1.6) - 0.9, y0 + h + 0.6, z - 0.7, q * (x - 1.6) + 0.9, y0 + h + 1.5, z + 0.1, M.amber_plain, name="headboard_lamp")


# ---------------------------------------------------------------- lights: on the tail's edge, and down the sides

def lamp_y(t):
    return (t.back - 3.4 if t.over else t.back - t.deep + 0.2), (t.back - 0.9 if t.over else t.back - 0.3)


def markers(m, t, mat=None, w=1.0):
    zs = lengths(t.z0 + 4, t.z1 - 4, 34.0)
    y = t.floor - 1.7
    for q in (-1, 1):
        for i, z in enumerate(zs):
            m.box("lights", q * t.W - 0.05, y, z - w, q * t.W + 0.72, y + 0.9, z + w, mat or (M.red if i == len(zs) - 1 else M.amber_plain), name="side_marker")


def tlight_square(m, t):
    y0, y1 = lamp_y(t)
    z = t.tail
    for q in (-1, 1):
        a, b = sorted((q * (t.W - 5.2), q * (t.W - 0.4)))
        c = (a + b) / 2
        m.box("trim", a - 0.2, y0 - 0.2, z - 0.1, b + 0.2, y1 + 0.2, z + 0.6, M.black, name="taillight_box")
        l, r = (a, c - 0.1) if q > 0 else (c + 0.1, b)
        m.box("lights", l + 0.1, y0, z + 0.4, r, y1, z + 0.9, M.red, name="taillight")
        l, r = (c + 0.1, b) if q > 0 else (a, c - 0.1)
        m.box("trim", l, y0, z + 0.4, r - 0.1, y1, z + 0.9, M.amber, name="turn_signal")
        P.signal(m, q, l, y0, z + 0.4, r - 0.1, y1, z + 0.9)
    markers(m, t)


def tlight_round(m, t):
    y0, y1 = lamp_y(t)
    z, r, c = t.tail, (y1 - y0) / 2, (y0 + y1) / 2
    for q in (-1, 1):
        for i, x in enumerate((t.W - 1.6, t.W - 4.6, t.W - 7.6)):
            P.tube(m, "trim", (q * x, c, z - 0.1), (q * x, c, z + 0.4), r + 0.25, M.chrome, 12, "taillight_ring", "tring")
            if i == 0:
                P.tube(m, "trim", (q * x, c, z + 0.3), (q * x, c, z + 0.8), r, M.amber, 12, "turn_signal", "tamber")
                b = "signal_r" if q > 0 else "signal_l"
                P.tube(m, b, (q * x, c, z + 0.3), (q * x, c, z + 0.95), r + 0.1, M.glow_amber, 12, "signal", "tsig")
            else:
                P.tube(m, "lights", (q * x, c, z + 0.3), (q * x, c, z + 0.8), r, M.red if i == 1 else M.reverse, 12, "taillight", "tred%d" % i)
    markers(m, t)


def tlight_led(m, t):
    """Thin strips, right across."""
    y0, y1 = lamp_y(t)
    z = t.tail
    x = t.W - 0.6
    diode = lambda c: M.on(M.flat(c, 0.0, edged=False), lambda F, k: k.__setitem__((np.mod(F.a, 1.0) > 0.7, slice(None, 3)), np.array(c) * 0.6))
    m.box("trim", -x - 0.2, y1 - 1.3, z - 0.1, x + 0.2, y1 + 0.1, z + 0.35, M.black, name="taillight_box", split=17)
    m.box("lights", -x + 4.6, y1 - 1.0, z + 0.25, x - 4.6, y1 - 0.2, z + 0.5, diode((255, 40, 40)), name="taillight", split=13)
    for q in (-1, 1):
        l, r = sorted((q * (x - 4.4), q * x))
        m.box("trim", l, y1 - 1.0, z + 0.25, r, y1 - 0.2, z + 0.5, diode((236, 150, 40)), name="turn_signal")
        P.signal(m, q, l, y1 - 1.0, z + 0.25, r, y1 - 0.2, z + 0.5, grow=0.2)
        m.box("lights", l, y0 + 0.1, z + 0.02, r, y0 + 0.9, z + 0.3, diode((255, 255, 255)), name="reverse_lamp")
        m.box("trim", q * t.W - 0.05, t.floor - 1.6, t.z0 + 2, q * t.W + 0.64, t.floor - 0.8, t.z1 - 2, M.black, name="marker_strip", split=30)
        m.box("lights", q * t.W + 0.1, t.floor - 1.45, t.z0 + 2.4, q * t.W + 0.72, t.floor - 0.95, t.z1 - 2.4, diode((255, 176, 48)), name="side_marker", split=30)


def tlight_truck(m, t):
    """Everything the law asks for, twice, with reflective tape."""
    y0, y1 = lamp_y(t)
    z = t.tail
    for q in (-1, 1):
        for i, (a, b) in enumerate(((t.W - 3.6, t.W - 0.4), (t.W - 7.2, t.W - 4.0), (t.W - 10.8, t.W - 7.6))):
            l, r = sorted((q * a, q * b))
            m.box("trim", l - 0.15, y0 - 0.15, z - 0.1, r + 0.15, y1 + 0.15, z + 0.5, M.black, name="taillight_box")
            if i == 0:
                m.box("trim", l, y0, z + 0.3, r, y1, z + 0.8, M.amber, name="turn_signal")
                P.signal(m, q, l, y0, z + 0.3, r, y1, z + 0.8)
            else:
                m.box("lights", l, y0, z + 0.3, r, y1, z + 0.8, M.red if i == 1 else M.reverse, name="taillight")
        m.box("trim", q * t.W - 0.02, t.floor - 0.7, t.z0 + 1, q * t.W + 0.66, t.floor + 0.1, t.z1 - 1, M.reflector(size=4.0), name="reflective_tape", split=24)
    for x in (-2.0, 0, 2.0):
        m.box("lights", x - 0.7, y1 - 0.7, z - 0.05, x + 0.7, y1 + 0.1, z + 0.4, M.red, name="marker_lamp", share="mlamp")
    markers(m, t, w=1.3)


def tlight_beehive(m, t):
    """Little glass beehives on stalks, off something from the forties."""
    y0, y1 = lamp_y(t)
    z = t.tail
    for q in (-1, 1):
        x = q * (t.W - 2.4)
        m.rod("trim", (x, y0, z), (x, y1 + 1.8, z + 0.8), 0.35, M.chrome, "lamp_stalk")
        P.lathe(m, "lights", (x, y1 + 2.4, z + 0.6), [(0, 1.7), (0.5, 1.6), (1.0, 1.25), (1.5, 0.9), (2.0, 0.3)], 12, M.red, "taillight")
        P.lathe(m, "trim", (x, y1 + 2.4, z + 0.6), [(-1.6, 0.6), (-0.9, 1.5), (0.0, 1.85), (0.1, 1.85)], 12, M.chrome, "lamp_shell")
        xx = q * (t.W - 6.4)
        P.lathe(m, "trim", (xx, (y0 + y1) / 2, z), [(0, 1.2), (0.5, 1.1), (0.9, 0.7), (1.2, 0.2)], 10, M.amber_plain, "turn_signal")
        P.lathe(m, "signal_r" if q > 0 else "signal_l", (xx, (y0 + y1) / 2, z), [(0, 1.35), (0.55, 1.25), (1.0, 0.8), (1.35, 0.2)], 10, M.glow_amber, "signal", ao=0)
        for zz in lengths(t.z0 + 4, t.z1 - 4, 34.0):
            P.tube(m, "trim", (q * t.W, t.floor - 1.2, zz), (q * (t.W + 0.5), t.floor - 1.2, zz), 0.9, M.chrome, 10, "marker_ring", "mring")
            P.tube(m, "lights", (q * (t.W + 0.4), t.floor - 1.2, zz), (q * (t.W + 1.0), t.floor - 1.2, zz), 0.65, M.amber_plain, 10, "side_marker", "mglass")


# ---------------------------------------------------------------- a load, for whoever looks over the side: zero is its foot

def load_crate(m):
    wood, edge = M.planks((176, 138, 88), 2.0), M.wood((132, 98, 60))
    m.box("trim", -4.6, 0.4, -4.6, 4.6, 8.6, 4.6, wood, name="crate")
    for x in (-4.4, 4.4):
        for z in (-4.4, 4.4):
            m.box("trim", x - 0.6, 0, z - 0.6, x + 0.6, 9.0, z + 0.6, edge, name="crate_post", share="cpost")
    for y in (0.6, 8.4):
        for q in (-1, 1):
            m.box("trim", -4.0, y - 0.6, q * 4.6 - 0.35, 4.0, y + 0.6, q * 4.6 + 0.35, edge, name="crate_rail")
            m.box("trim", q * 4.6 - 0.35, y - 0.6, -4.0, q * 4.6 + 0.35, y + 0.6, 4.0, edge, name="crate_rail")


def load_barrel(m):
    c = M.flat((44, 98, 168), 0.06)
    P.tube(m, "trim", (0, 0, 0), (0, 10.4, 0), 3.7, c, 14, "drum")
    for y in (0.3, 3.5, 6.9, 10.1):
        m.ring("trim", (0, y, 0), 3.6, 3.95, 0.28, 14, c, 1, "drum_hoop", "dhoop")
    P.tube(m, "trim", (1.8, 10.3, 0), (1.8, 10.8, 0), 0.6, M.steel, 8, "drum_bung")


def load_sacks(m):
    c = M.cloth((190, 166, 122), (178, 154, 112), 0.5)
    for i, (x, y, z, r) in enumerate(((-2.4, 0, -2.4, 4), (2.4, 0, -2.2, -5), (-2.3, 0, 2.4, -3), (2.4, 0, 2.3, 6), (-2.3, 2.6, 0, 86), (2.4, 2.6, 0.2, 93), (0, 5.2, 0, 8))):
        m.box("trim", x - 2.3, y, z - 2.1, x + 2.3, y + 2.6, z + 2.1, c, rot=(0, r, 0), name="sack")


def load_log(m):
    """One log, as long as a bunk's apart; they're laid side by side and on each other."""
    bark, end = M.wood((92, 68, 44)), M.flat((188, 152, 104), 0.08)
    P.tube(m, "trim", (0, 3.0, -15.0), (0, 3.0, 15.0), 3.0, bark, 10, "log")
    for s in (-1, 1):
        P.roundel(m, "trim", (0, 3.0, s * 15.06), 2, s, 2.9, M.on(end, lambda F, c: c.__setitem__((np.mod(np.hypot(F.x, F.y - 3.0), 0.9) < 0.25, slice(None, 3)), (150, 114, 72))), "log_end")


# ---------------------------------------------------------------- where it all goes

def places(t):
    """{slot: [(variant, x, y, z, turned over, turned about)]}, as custom_dims.places has them for cars."""
    here = [(t.id, 0, 0, 0, False, False)]
    out = {k: here for k in ("frame", "deck", "sides", "gate", "trailer_top", "tongue", "trailer_fenders", "trailer_lights", "jack")}
    out["coupler"] = [(t.id, 0, BALL if t.ball else KINGPIN, t.coupler, False, False)]
    out["trailer_brakes"] = []
    for i, z in enumerate(t.axles):
        out["axle_%d" % (i + 1)] = [(t.id, 0, t.r, z, False, False)]
        for s, q in (("l", -1), ("r", 1)):
            at = [(q * t.track, t.r, z, False, q > 0)]
            if t.dual:
                at.append((q * (t.track - t.tread - 0.3), t.r, z, False, q > 0))
            name = ("f" + s, "r" + s, "3" + s)[i]
            out["tire_" + name] = [(str(t.r),) + a for a in at]
            out["rim_" + name] = [(str(t.r),) + at[0]]
            out["trailer_brakes"].append(("", q * (t.inner - 0.4), t.r, z, False, q > 0))
    return out


def sizes():
    """trailers.json: what the game needs to know of them."""
    data = {}
    for t in TRAILERS.values():
        data[t.id] = {
            "ball": t.ball, "width": t.W, "floor": t.top, "bed": [t.z0, t.z1], "nose": t.nose, "tail": t.tail, "back": t.back + 0.9, "coupler": t.coupler, "axles": list(t.axles), "need": t.need,
            "wheel": t.r, "track": t.track, "tall": t.tall, "ramp": round(ramp_len(t), 2), "legs": 5.0 if t.ball else 4.4, "heap": round(t.floor + 0.2 + min(24.0, t.tall - 8.0) - t.top - (14.0 if t.len < 60 else 16.6) + 3.4, 2),
            "places": {k: [[v, round(x, 3), round(y, 3), round(z, 3), int(m), int(a)] for v, x, y, z, m, a in ps] for k, ps in places(t).items()}}
    import farm_dims as FD
    for t in FD.IMPLEMENTS.values():
        data[t.id] = {
            "farm": t.kind, "ball": False, "width": t.W, "floor": t.floor, "bed": [t.z0, t.z1], "nose": t.nose, "tail": t.tail, "back": t.floor - 3.0, "coupler": t.coupler, "axles": list(t.axles), "need": len(t.axles),
            "wheel": t.wheel.r if t.wheel else 0.0, "track": t.track, "tall": 24.0, "ramp": 0.0, "legs": 0.0, "heap": 0.0, "wings": t.wings, "bar": FD.BAR,
            "places": {k: [[v, round(x, 3), round(y, 3), round(z, 3), int(m), int(a)] for v, x, y, z, m, a in ps] for k, ps in FD.implement_places(t).items()}}
    path = os.path.join(kit.ROOT, "src/main/resources/data/reikocars/custom/trailers.json")
    open(path, "w").write(json.dumps(data).replace('}, "', '},\n"') + "\n")
    print("trailers.json")


ONE = ("tbrake_", "load_")
BALLS, FIFTHS = ("coupler_latch", "coupler_cast", "coupler_pintle", "coupler_spread", "jack_crank", "jack_wheel", "jack_electric"), ("coupler_kingpin", "coupler_cushion", "jack_legs", "jack_hydraulic")
MADE = ("coupler_", "jack_", "axle_", "tbrake_", "tfender_", "deck_", "side_", "gate_", "top_", "tongue_", "tlight_", "load_")
NOT = ("side_door", "tongue_nose")
PARTS = {k: ("one" if k.startswith(ONE) else "tball" if k in BALLS else "tfifth" if k in FIFTHS else "taxles" if k.startswith("tfender_") else "trailer", v) for k, v in dict(globals()).items()
         if k.startswith(MADE) and callable(v) and k not in NOT}
PARTS["trailer_frame"] = ("trailer", trailer_frame)
