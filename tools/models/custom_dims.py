"""The sizes custom cars go together by. A body is three modules end to end: the front (nose to cowl), the cabin (cowl to
bulkhead) and the rear (bulkhead to tail). Each is built about its own zero (the cowl, the cowl and the bulkhead), and a
frame says which three it takes, so frames share panels. Cross-sections match where modules meet: see `line`.

All in pixels, as in kit.py: x to the right, y up from the ground, z to the back.

Some modules are bent once they're built (see "bends"): a roadster's wings and doors rise and dip, and a three-wheeler's tail
draws in to its one back wheel. Every part made for such a module is bent with it, so they all still fit together.
"""
import copy

import numpy as np


class Size:
    """A width of car: N narrow, M medium, S low sports, C a roadster, L truck; H is a big rig, and B a bus. K is an old one's: a slim,
    upright body with its wheels out in the open on either side of it."""

    def __init__(self, id, W, sill, mid, belt, eave, roof, xb, xr, r, R, track, tread, floor, seat, rail):
        self.id, self.W, self.sill, self.mid = id, W, sill, mid
        self.belt, self.eave, self.roof, self.xb, self.xr = belt, eave, roof, xb, xr  # the glasshouse: its foot, its top, and half its width there
        self.r, self.R, self.track, self.tread = r, R, track, tread  # wheels: radius, arch, how far out, how wide
        self.floor, self.seat, self.rail = floor, seat, rail
        self.heavy = id in ("h", "b")  # what needs a big truck's axles under it
        self.tall = id == "l" or self.heavy  # made the way trucks are: square shoulders, and a high floor


SIZES = {s.id: s for s in (
    Size("n", 11.5, 2.6, 8.0, 12.8, 25.4, 27.0, 10.75, 8.7, 5.0, 6.1, 9.9, 3.2, 4.0, 7.0, 3.2),
    Size("m", 13.0, 2.6, 8.2, 13.0, 27.0, 28.8, 12.15, 9.9, 5.0, 6.1, 11.3, 3.6, 4.0, 7.0, 3.4),
    Size("s", 13.2, 2.2, 7.4, 12.0, 22.8, 24.2, 12.2, 9.4, 5.0, 6.1, 11.4, 3.8, 3.4, 5.0, 3.0),
    Size("l", 14.6, 5.0, 11.0, 17.6, 30.4, 32.0, 13.7, 11.9, 6.0, 7.2, 12.6, 4.2, 7.0, 10.0, 5.0),
    Size("c", 11.8, 2.8, 7.4, 11.8, 21.8, 23.2, 10.9, 8.6, 5.0, 5.7, 10.2, 3.2, 3.4, 5.4, 3.0),
    Size("k", 10.4, 4.2, 9.2, 14.8, 26.4, 28.0, 9.7, 8.5, 5.0, 6.1, 13.4, 3.4, 5.0, 7.6, 2.2),
    Size("h", 17.0, 12.0, 20.4, 30.0, 45.0, 47.0, 16.1, 14.9, 8.0, 9.6, 14.2, 5.2, 18.0, 21.4, 11.8),
    Size("b", 18.0, 6.4, 14.0, 23.4, 44.6, 47.4, 17.5, 16.7, 8.0, 9.3, 15.0, 5.2, 10.4, 15.2, 7.6),
)}
# A monster truck's axles: a truck's body goes on them, but they're wider than it, on wheels it stands over the top of.
MONSTER = Size("x", 14.6, 5.0, 11.0, 17.6, 30.4, 32.0, 13.7, 11.9, 14.0, 15.4, 20.4, 9.6, 7.0, 10.0, 5.0)
# What goes on an axle or a tail is made for each size, and once more, narrow, for a three-wheeler's back end; and once for a monster.
AXLES = dict(SIZES, t=SIZES["n"], x=MONSTER, d=SIZES["h"])  # (d has two wheels at each end)


# ---------------------------------------------------------------- bends: (n, 3) points of a module, about its own zero, to where they end up

def rise(a, b, t):
    t = np.clip((t - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def hump(z, c, w):
    """1 at c, easing to nothing w either side."""
    return np.cos(np.clip((z - c) / w, -1, 1) * np.pi / 2) ** 2


def roadster(at):
    """Swept wings: the shoulder rises over each wheel and dips at the door, and the nose and tail draw in. z is `at` behind the cowl."""
    s = SIZES["c"]

    def bend(p):
        x, y, z = p[:, 0], p[:, 1], p[:, 2] + at
        side = rise(s.W * 0.40, s.W * 0.80, np.abs(x))
        up = np.where(y < s.belt, rise(s.mid - 1.4, s.belt, y), np.clip(1 - (y - s.belt) / (s.eave - s.belt), 0, 1))
        nose, tail = rise(-16.5, -23.4, z), rise(27.5, 35.4, z)
        h = side * (3.0 * hump(z, -14.4, 9.5) - 2.3 * hump(z, 9.8, 8.2) + 2.6 * hump(z, 24.4, 9.0)) - 1.5 * nose - 0.8 * tail
        low = 1 - rise(s.sill, s.mid, y)
        wide = 1 - 0.24 * nose ** 1.4 - 0.035 * hump(z, 9.8, 10) - 0.20 * tail ** 1.3
        return np.stack([x * wide, y + h * up + low * (1.1 * nose + 1.4 * tail), p[:, 2]], 1)
    return bend


NOSE_K = 7.0  # half as wide as an open front's nose is


def flare(len, join):
    """An open front's hood and sides, made as narrow as its nose, widen back to the cowl. What's out past them (the lamps, the fenders
    over the wheels) stays where it is."""
    more = SIZES["k"].W - NOSE_K

    def bend(p):
        x, a = p[:, 0], np.abs(p[:, 0])
        t = np.clip((p[:, 2] + len - join) / (len - join), 0, 1)
        return np.stack([x + np.sign(x) * more * t * np.where(a < NOSE_K, a / NOSE_K, 1 - rise(NOSE_K, NOSE_K + 6.0, a)), p[:, 1], p[:, 2]], 1)
    return bend


def boat_tail(p):
    """Drawn in and up toward the back, over a wheel in the middle."""
    s, r = SIZES["n"], REARS["t19"]
    t = np.clip(p[:, 2] / r.len, 0, None)
    k = np.clip((p[:, 1] - s.sill) / (r.deck - s.sill), None, 1)
    return np.stack([p[:, 0] * (1 - 0.56 * t ** 1.5), p[:, 1] + (1 - k) * 3.4 * rise(0, 11, p[:, 2]), p[:, 2]], 1)


def narrow(p):
    """An axle's worth of springs, drawn in to stand either side of one wheel."""
    x = p[:, 0]
    return np.stack([np.sign(x) * np.where(np.abs(x) < 9, np.abs(x) * 0.42, 3.78 + (np.abs(x) - 9) * 0.3), p[:, 1], p[:, 2]], 1)


def between(p):
    """An axle's worth of springs, drawn in between two pairs of wheels, with the axle on out through those."""
    x = np.abs(p[:, 0])
    return np.stack([np.sign(p[:, 0]) * np.where(x < 10.4, x * 0.5, 5.2 + (x - 10.4) * 3.6), p[:, 1], p[:, 2]], 1)


def upright(p):
    """What points back, stood on end."""
    return np.stack([p[:, 0], p[:, 2], -p[:, 1]], 1)


def slim(k):
    """Made narrower, for a tail that draws in."""
    return lambda p: p * [k, 1, 1]


# The bends of parts that aren't made for a module: (what they're made for, which) to what bends them.
BENDS = {("axle", "t"): narrow, ("axle", "d"): between, ("tail", "t"): slim(0.5), ("tail", "c"): slim(0.84), ("way", "up"): upright}


class Front:
    """Nose to cowl: `len` long, its axle `axle` ahead of the cowl; the hood drops from the belt to `nose` at the front. One whose
    axle's behind the cowl is flat: a cabover's or a bus's, with no hood or fenders, and its wheels under whoever's in the cabin.
    An `open` one has a nose no wider than its grille, its lamps on a bar either side of that, and its wheels out in the open beside
    it: its `size` is a narrow one, and its bend widens what's behind the nose to meet the cowl."""

    def __init__(self, id, size, len, axle, nose, R=None, bend=None, open=False):
        self.id, self.size, self.len, self.axle, self.nose, self.bend = id, SIZES[size], len, axle, nose, bend
        self.R = R or self.size.R
        self.flat, self.open = axle < 0, open
        self.join = len - 0.1 if self.flat else min(5.4, len - axle - self.R - 0.4)  # how long the front end is, back to where the fenders and hood start
        s = self.size
        # the openings in its face: the grille from the middle to gw, a headlight from l0 to l1, both from lo up to hi; the bumper's below
        self.lo, self.hi = round(s.sill + 3.9 + max(0, nose - s.sill - 7.8) * 0.12, 2), round(nose - 0.9, 2)
        self.gw, self.l0, self.l1 = round(s.W * 0.45, 2), round(s.W * 0.48, 2), round(s.W * 0.79, 2)
        self.y0, self.y1 = self.lo, self.hi  # how low and high a lamp's opening is
        if open:
            self.size = s = copy.copy(s)
            s.W, self.whole = NOSE_K, SIZES[size]
            self.join, self.lo, self.gw = 3.4, round(s.sill + 1.8, 2), 5.0
            self.l0, self.l1, self.y0, self.y1 = 7.5, 10.9, 8.5, 12.3
            self.bend = flare(len, self.join)

    def deck(self, z):
        """How high the hood's edge is, z back from the cowl's zero."""
        return self.size.belt + (self.nose - self.size.belt) * -z / self.len


class CabinM:
    """Cowl to bulkhead. `head` is how far back the windshield leans; `wheel` how far behind the cowl the front wheels are, if they're
    under it; and `coach` has a whole side of windows behind its front doors, that doesn't open. A `coupe` has two long doors, and
    behind each a side that doesn't open either, with a window for whoever's in the back."""

    def __init__(self, id, size, len, rows, bend=None, head=None, wheel=None, coach=False, coupe=False):
        self.id, self.size, self.len, self.rows, self.bend = id, SIZES[size], len, rows, bend  # rows: how far behind the cowl each row's hips are
        s = self.size
        self.head = (head or (7.4 if size != "s" else 9.6), s.eave - 0.1)
        self.wheel, self.coach, self.coupe = wheel, coach, coupe
        self.arches = [(s.r, wheel, s.R)] if wheel else []
        self.door0, self.door1 = 1.4, len - 2.4  # the doors' ends


class Door:
    """One side's door opening: the front one, or the one behind it (which in a limousine takes in the long middle)."""

    def __init__(self, id, cabin, z0, z1, front):
        self.id, self.cabin, self.size, self.z0, self.z1, self.front = id, cabin, cabin.size, z0, z1, front
        self.bend = cabin.bend
        self.fixed = (cabin.coach or cabin.coupe) and not front  # a wall, and not a door
        self.arches = [a for a in cabin.arches if a[1] + a[2] > z0 and a[1] - a[2] < z1]


class Rear:
    """Bulkhead to tail. `deck` is how high the trunk is at the back; `glass` where a notchback's rear window's foot is. `single`
    has one wheel, in the middle, and so no arches in its sides; `tandem` is how far behind its first axle it has another; `sleeper`
    how much room there is for one behind the cab; and an `open` one's wheels are out past its sides, which have no arches either."""

    def __init__(self, id, size, len, axle, deck, glass, R=None, box=False, bend=None, single=False, tandem=0.0, sleeper=0.0, open=False):
        self.id, self.size, self.len, self.axle, self.deck, self.glass, self.bend, self.single = id, SIZES[size], len, axle, deck, glass, bend, single
        self.R, self.open = R or self.size.R, open
        self.box, self.tandem, self.sleeper = box, tandem, sleeper
        self.axles = (axle, axle + tandem) if tandem else (axle,)
        self.arch0, self.arch1 = axle - self.R, self.axles[-1] + self.R  # where its wheels' room starts and ends
        s = self.size
        # a taillight's place on the back: from t0 to t1 across, and from lo up to hi
        self.t0, self.t1 = round(s.W * 0.47, 2), round(s.W * 0.84, 2)
        self.lo, self.hi = round(deck - 4.4, 2), round(deck - 1.2, 2)


FRONTS = {f.id: f for f in (
    Front("n14", "n", 14.0, 5.2, 10.8),
    Front("n22", "n", 22.0, 14.6, 11.4),
    Front("m15", "m", 15.4, 4.6, 11.0),
    Front("m21", "m", 21.4, 9.4, 11.4),
    Front("s18", "s", 18.0, 7.0, 10.2),
    Front("l15", "l", 15.4, 5.6, 15.4),
    Front("l19", "l", 19.4, 9.6, 16.8),
    Front("c23", "c", 23.4, 14.4, 11.3, bend=roadster(0)),
    Front("k22", "k", 22.0, 19.6, 14.0, open=True),
    Front("s24", "s", 24.6, 12.4, 11.7),
    Front("h4", "h", 4.0, -12.4, 27.4),
    Front("h26", "h", 26.0, 11.8, 25.6),
    Front("h36", "h", 36.0, 20.6, 28.0),
    Front("b4", "b", 4.0, -26.4, 21.8),
    Front("b22", "b", 22.4, 9.9, 20.4),
)}
CABINS = {c.id: c for c in (
    CabinM("n19", "n", 19.0, (10.6,)),
    CabinM("n27", "n", 27.0, (11.6, 22.6)),
    CabinM("m27", "m", 27.2, (12.0, 23.0)),
    CabinM("m53", "m", 53.0, (12.0, 23.0, 36.0, 47.6)),
    CabinM("s20", "s", 20.4, (13.2,)),
    CabinM("l18", "l", 18.4, (10.4,)),
    CabinM("l29", "l", 29.0, (10.8, 23.4)),
    CabinM("c19", "c", 18.8, (11.4,), bend=roadster(0)),
    CabinM("k18", "k", 18.4, (11.0,), head=4.6),
    CabinM("s30", "s", 30.0, (13.0, 24.4), coupe=True),
    CabinM("h20", "h", 20.6, (12.0,), head=5.2),
    CabinM("h25", "h", 25.2, (13.0,), head=2.8, wheel=12.4),
    CabinM("b61", "b", 61.0, (12.0, 23.0, 34.0, 45.0, 56.0, 67.0, 78.0), head=4.4, coach=True),
    CabinM("b78", "b", 78.0, (12.0, 25.0, 36.0, 47.0, 58.0, 69.0, 80.0, 91.0), head=2.8, wheel=26.4, coach=True),
)}
DOORS = {}
for _c in CABINS.values():
    _mid = 19.0 if _c.coupe else 14.4 if len(_c.rows) > 1 else _c.door1
    DOORS[_c.id + "f"] = Door(_c.id + "f", _c, _c.door0, _mid, True)
    if len(_c.rows) > 1:
        DOORS[_c.id + "r"] = Door(_c.id + "r", _c, _mid + 0.1, _c.door1, False)
REARS = {r.id: r for r in (
    Rear("n11", "n", 11.4, 4.2, 13.6, 6.4),
    Rear("n15", "n", 15.0, 6.4, 13.4, 6.6, R=7.2),
    Rear("m16", "m", 16.4, 4.8, 14.4, 7.6),
    Rear("m21", "m", 21.4, 7.4, 14.0, 8.0),
    Rear("s16", "s", 16.0, 4.8, 13.0, 9.0),
    Rear("l16", "l", 16.0, 6.4, 17.8, 5.0),
    Rear("l22", "l", 22.4, 10.4, 17.6, 1.2),
    Rear("l31", "l", 31.0, 14.0, 17.6, 1.2),
    Rear("l38", "l", 38.0, 20.0, 17.8, 1.2, box=True),
    Rear("l49", "l", 49.0, 39.6, 17.6, 1.2),
    Rear("c16", "c", 16.6, 5.6, 11.8, 6.4, bend=roadster(18.8)),
    Rear("t19", "n", 19.0, 11.0, 13.4, 6.8, bend=boat_tail, single=True),
    Rear("k16", "k", 16.4, 7.0, 14.0, 6.6, R=8.3, open=True),
    Rear("s26", "s", 26.0, 8.4, 12.4, 8.6),
    Rear("h38", "h", 38.0, 19.4, 28.4, 1.2),
    Rear("h62", "h", 62.0, 33.4, 28.4, 1.2, tandem=17.4, sleeper=17.0),
    Rear("h68", "h", 68.0, 39.4, 28.4, 1.2, tandem=17.4, sleeper=23.0),
    Rear("b30", "b", 30.0, 11.4, 22.2, 1.2, box=True),
    Rear("b38", "b", 38.0, 11.0, 22.2, 1.2, box=True),
)}


# ---------------------------------------------------------------- rooms: what's behind the seats of what's lived or cooked in

class Room:
    """The inside of a closed van, of a box on a truck's frame, or of a bus from behind its second row of seats. Its zero is on the ground
    at its front end, in the middle. Along the left: a kitchen, and in a bus a nook behind that. Along the right: cupboards, with a hole
    in the side over them for a counter, and a place for a menu board behind that. Across the back: a bed (over everything else, in a
    `loft`, where there's no room for that). All of those are (front, back); the hole and the board also have a bottom and a top."""

    def __init__(self, id, size, len, floor, top, y0, y1, kitchen, hole, bed, bunk, board, nook=None, stand=0.0, awning=None, box=0.0, loft=False):
        s = SIZES[size]
        self.id, self.size, self.len, self.floor, self.top = id, s, len, floor, top
        self.y0, self.y1 = y0, y1  # the counter's hole, bottom and top
        self.kitchen, self.hole, self.bed, self.bunk, self.board, self.nook, self.stand = kitchen, hole, bed, bunk, board, nook, stand  # bed: front, back, its mattress's top; bunk: the upper one's
        self.awning = awning or (1.0, len - 1.4)
        self.box, self.loft = box, loft  # box: how high its own roof is, if it has one
        self.deep = 9.0 if s.heavy else 7.4  # the kitchen, from the wall out
        self.low = 7.4 if s.heavy else 6.0  # and the cupboards
        self.worktop = y0 - 0.5
        self.bend = None

    def out(self, y):
        """Half its width outside, at a height."""
        s = self.size
        if self.box:
            return s.W + BOX_OUT
        return s.W if y < s.belt else s.xb + (s.xr - s.xb) * min(1.0, (y - s.belt) / (s.eave - s.belt))

    def x(self, y):
        """And inside."""
        return self.out(y) - (0.7 if self.box else 1.6 if y < self.size.belt else 0.65)


BOX_OUT = 0.1  # how far a box's sides stand out past the body under them
ROOMS = {r.id: r for r in (
    Room("l38", "l", 38.0, 7.8, 30.0, 18.9, 29.2, (1.0, 20.0), (1.6, 20.4), (22.6, 36.6, 16.4), 24.6, (23.4, 34.4, 19.8, 28.8)),
    Room("l38x", "l", 38.0, 7.8, 37.4, 18.9, 31.4, (1.4, 20.4), (2.0, 20.8), (22.8, 37.0, 16.4), 27.6, (23.6, 35.2, 20.2, 31.0), box=38.0),
    Room("l31x", "l", 31.0, 7.8, 37.4, 18.9, 31.4, (1.4, 15.4), (2.0, 15.6), (16.4, 30.2, 16.4), 27.6, (17.4, 28.6, 20.2, 31.0), box=38.0),
    Room("l49x", "l", 49.0, 7.8, 37.4, 18.9, 31.4, (1.4, 20.4), (2.0, 20.8), (33.8, 48.0, 16.4), 27.6, (23.6, 35.2, 20.2, 31.0), box=38.0),
    Room("l22x", "l", 22.4, 7.8, 37.4, 18.9, 28.0, (1.4, 20.6), (2.0, 13.8), (7.4, 21.6, 31.0), 0.0, (15.2, 21.0, 19.6, 27.6), box=38.0, loft=True),
    Room("h38x", "h", 38.0, 18.6, 50.4, 28.6, 42.0, (1.4, 20.4), (2.0, 20.8), (22.8, 37.0, 27.6), 39.6, (23.6, 35.2, 29.6, 41.0), box=51.0),
    Room("b61", "b", 61.0, 11.2, 44.0, 24.9, 39.4, (8.0, 27.0), (7.4, 27.6), (45.6, 59.6, 20.4), 32.6, (30.6, 43.0, 26.2, 39.4), nook=(29.4, 44.0), stand=6.4, awning=(6.0, 46.0)),
    Room("b78", "b", 84.0, 11.2, 44.0, 24.9, 39.4, (8.0, 27.0), (7.8, 30.4), (68.4, 82.6, 20.4), 32.6, (32.6, 43.0, 26.2, 39.4), nook=(29.4, 44.0), awning=(6.0, 46.0)),
)}
BOXED = ("l22", "l31", "l38", "l49", "h38")  # the back ends a box goes on
# The rooms there are for each back end: in the body's own shape, and with a box on it. And how far behind the bulkhead they start.
ROOMS_OF = {"l22": {"_box": ("l22x", 0.0)}, "l31": {"_box": ("l31x", 0.0)}, "l38": {"": ("l38", 0.0), "_box": ("l38x", 0.0)}, "l49": {"_box": ("l49x", 0.0)}, "h38": {"_box": ("h38x", 0.0)},
            "b30": {"": ("b61", -31.0)}, "b38": {"": ("b78", -46.0)}}
# Where the hole for a counter goes through what's made for something else: (kind, variant) to its room, and how far back that starts. In
# a bus that's the right one of its back doors, which are its whole sides (and are made as the left one is).
HOLES = {("rear", "l38"): ("l38", 0.0), ("door", "b61r"): ("b61", 30.0), ("door", "b78r"): ("b78", 32.0)} | {("box", r): (r + "x", 0.0) for r in BOXED}


def wheel_rooms(id, kind, variant):
    """What the boxes over the wheels take up of a room to live in, as [(how far out they start, how far they go, z, half their length,
    how high they are)]: nothing else in there goes into them, or it'd be seen past the wheel."""
    if kind in ("room", "nook") and id.split("_")[0] in ("kitchen", "bed", "cupboards", "nook"):
        where = [(REARS[rear], back) for rear, rooms in ROOMS_OF.items() for room, back in rooms.values() if room == variant]
    elif (kind, variant) == ("rear", "l38") and id in ("rear_panel", "rear_wagon") or kind == "box":
        where = [(REARS[variant], 0.0)]
    else:
        return []
    out = []
    for r, back in where:
        s = r.size
        for a in r.axles:
            if s.id == "b":  # (custom_frames.py's wheel_box)
                out.append((s.W - 13.2, s.W, a - back, s.R - 0.8, s.r + s.R + 0.2))
            elif not s.heavy:  # (custom_rear.py's home_wheel_box)
                out.append((s.W - 5.7, s.W, a - back, r.R + 0.5, s.r + r.R + 0.8))
    return out


def goes(id, kind, variant, arg):
    """How a part's made, as [(how far back, what for)]: nearly always in one go, for what it says. But sills stop at a wheel under the
    cabin, and go on behind it; rear fenders go over each of a big rig's back axles; and a flat front has no hood or fenders."""
    kind = kind.partition(":")[0]
    if kind == "size" and id.startswith("worklight_") and arg.id not in ("l", "h"):  # (a workshop's always on a truck)
        return []
    if kind == "rear" and id.split("_")[0] in ("rear", "pumper", "rescue"):
        import custom_emergency
        if not custom_emergency.goes(id, arg):
            return []
    if kind == "rear" and id.startswith("sleeper_") and not arg.sleeper and "rack" not in id:
        return []
    if kind == "front" and arg.flat and id.split("_")[0] in ("hood", "fenders"):
        return []
    if kind == "rear" and arg.tandem and id.startswith("fenders_"):
        out = []
        for z in arg.axles:
            one = copy.copy(arg)
            one.axle, one.tandem, one.axles, one.arch0, one.arch1 = z, 0.0, (z,), z - arg.R, z + arg.R
            out.append((0.0, one))
        return out
    if kind == "cabin" and arg.wheel and id.startswith("skirts_"):
        y, R = arg.size.sill + 1.2 - arg.size.r, arg.size.R
        h = (R * R - y * y) ** 0.5 + 0.3
        out = []
        for a, b in ((0.0, arg.wheel - h), (arg.wheel + h, arg.len)):
            if b - a > 3.0:
                one = copy.copy(arg)
                one.len, one.arches = b - a, [(q, z - a, R) for q, z, R in arg.arches]
                out.append((a, one))
        return out
    return [(0.0, arg)]


class FrameSize:
    """A frame: its three modules, its wheels' sizes (front, back), and what fits its engine bay (1 small to 4 huge, and 5 for what's
    made for long hauls). `axle` is the size its axles are, if that isn't its body's; `dual` has two wheels at each end of its back ones."""

    def __init__(self, id, title, front, cabin, rear, wheels, bay, lift=0.0, rear_engine=False, open_cabin=False, axle=None, dual=False):
        self.id, self.title = id, title
        self.front, self.cabin, self.rear = FRONTS[front], CABINS[cabin], REARS[rear]
        self.wheels, self.bay, self.lift, self.rear_engine, self.open_cabin = wheels, bay, lift, rear_engine, open_cabin
        self.size = self.cabin.size
        assert self.size is self.rear.size and self.size.id == self.front.size.id
        self.flat, self.dual, self.tandem = self.front.flat, dual, self.rear.tandem
        self.rig = self.size.id == "h"
        self.on = AXLES[axle or self.size.id]
        # How high its axles are to what's made for its body, which rides `lift` higher than that.
        self.hub = self.on.r - (lift if axle else 0.0)
        self.len = self.front.len + self.cabin.len + self.rear.len
        self.cowl = round(-self.len / 2 + self.front.len, 2)
        self.bulk = round(self.cowl + self.cabin.len, 2)
        self.nose, self.tail = round(self.cowl - self.front.len, 2), round(self.bulk + self.rear.len, 2)
        self.axles = (round(self.cowl - self.front.axle, 2), round(self.bulk + self.rear.axle, 2))
        self.back = [round(self.bulk + z, 2) for z in self.rear.axles]  # every back axle there is

    @property
    def single(self):
        """Whether it has one back wheel, in the middle."""
        return self.rear.single

    @property
    def diff(self):
        """Where the differential goes: on the back axle, or ahead of the one wheel there."""
        return round(self.axles[1] - (self.wheels[1] + 3.2 if self.single else 0), 2)

    @property
    def engine(self):
        """Where the engine's middle goes: over the front axle, or behind the back one."""
        if self.rear_engine:
            return self.axles[1] + (15.0 if self.size.heavy else 3.6)
        if self.flat:  # between whoever's in the cab, under a cover
            return round(self.cowl + 13.4, 2)
        room = self.front.len - 3.4  # behind the radiator
        return round(self.cowl - max(5.6, min(room / 2 + 0.6, 12.6 if self.size.heavy else 9.4)), 2)


FRAMES = {f.id: f for f in (
    FrameSize("micro_frame", "Micro Frame", "n14", "n19", "n11", (5, 5), 1),
    FrameSize("compact_frame", "Compact Frame", "n14", "n27", "n11", (5, 5), 2),
    FrameSize("midsize_frame", "Midsize Frame", "m15", "m27", "m16", (5, 5), 3),
    FrameSize("cruiser_frame", "Long Cruiser Frame", "m21", "m27", "m21", (5, 5), 4),
    FrameSize("sport_frame", "Low Sport Frame", "s18", "s20", "s16", (5, 5), 4),
    FrameSize("hot_rod_frame", "Hot Rod Frame", "n22", "n19", "n15", (5, 6), 4),
    FrameSize("buggy_frame", "Tube Buggy Frame", "n14", "n19", "n15", (5, 6), 3, lift=1.6, rear_engine=True),
    FrameSize("limo_frame", "Stretch Limo Frame", "m15", "m53", "m16", (5, 5), 3),
    FrameSize("pickup_frame", "Pickup Frame", "l19", "l18", "l22", (6, 6), 4),
    FrameSize("off_road_frame", "Off-Road Frame", "l19", "l29", "l16", (7, 7), 4, lift=1.6),
    FrameSize("hauler_frame", "Heavy Hauler Frame", "l19", "l29", "l31", (7, 7), 4, lift=1.0),
    FrameSize("multi_axle_frame", "Multi-Axle Truck Frame", "l19", "l18", "l49", (7, 7), 4, lift=1.0),
    FrameSize("van_frame", "Van Frame", "l15", "l18", "l38", (6, 6), 3),
    FrameSize("trike_frame", "Three-Wheeler Frame", "n14", "n19", "t19", (5, 6), 2),
    FrameSize("roadster_frame", "Classic Roadster Frame", "c23", "c19", "c16", (5, 5), 4),
    FrameSize("monster_frame", "Monster Truck Frame", "l19", "l18", "l22", (14, 14), 4, lift=16.0, axle="x"),
    FrameSize("highboy_frame", "Highboy Frame", "k22", "k18", "k16", (5, 7), 4),
    FrameSize("lowrider_frame", "Lowrider Frame", "s24", "s30", "s26", (5, 5), 4),
    FrameSize("day_cab_frame", "Day Cab Frame", "h26", "h20", "h38", (8, 8), 5, dual=True),
    FrameSize("long_nose_frame", "Long-Nose Frame", "h36", "h20", "h68", (8, 8), 5, dual=True),
    FrameSize("cabover_frame", "Cabover Frame", "h4", "h25", "h62", (8, 8), 5, dual=True),
    FrameSize("school_bus_frame", "School Bus Frame", "b22", "b61", "b30", (8, 8), 5, dual=True),
    FrameSize("coach_frame", "Coach Frame", "b4", "b78", "b38", (8, 8), 5, rear_engine=True, dual=True),
)}
WHEELS = (5, 6, 7, 8, 14)  # radii
TREAD = {5: 3.6, 6: 4.4, 7: 5.0, 8: 5.2, 14: 9.6}
DUAL = 5.7  # how much further in the inner one of a pair of wheels is
# How far the tunnel down the middle of each frame's floor comes up (custom_frames.py's pan), for what stands on it. None: a flat floor.
TUNNEL = {"micro_frame": 1.8, "compact_frame": 2.0, "midsize_frame": 2.2, "cruiser_frame": 2.8, "sport_frame": 2.6, "hot_rod_frame": 2.6, "limo_frame": 2.2,
          "pickup_frame": 2.0, "off_road_frame": 2.0, "hauler_frame": 2.0, "multi_axle_frame": 2.0, "van_frame": 2.0, "trike_frame": 1.8, "roadster_frame": 1.8, "monster_frame": 2.0, "highboy_frame": 2.0, "lowrider_frame": 2.8,
          "day_cab_frame": 2.0, "long_nose_frame": 2.0, "school_bus_frame": 2.0}


def line(s, z, w=None, deck=None, belt=True, sill=None):
    """The cross-section every size's panels share where they meet: sill tuck, sill, waist, shoulder, deck edge, middle."""
    w = s.W if w is None else w
    deck = s.belt if deck is None else deck
    y0 = s.sill if sill is None else sill
    tall = s.tall
    edge, sh = (1.0, 1.2) if tall else (1.3, 1.0)
    return (z, [(w - 1.0, y0), (w - 0.25, y0 + 1.6), (w, s.mid), (w - 0.35, deck - sh), (w - edge, deck), (0, deck + (0.2 if tall else 0.35))])


# ---------------------------------------------------------------- where it's cut in half

def cut(f):
    """Where a grinder goes through a frame, and what the body's cross-section is there: how far back that is, and up one side of it
    (height, half the width). It's just ahead of the front doors' back edges, through their glass, so whatever's behind the cut has the
    door's end and the pillar after it, and any front half closes up against any back one. The game bends the front doors of one car to
    meet the other's section (custom/Metalwork.java); every frame's has the same number of steps."""
    c, s = f.cabin, f.size
    z = DOORS[c.id + "f"].z1 - 1.1
    side = line(s, z)[1][:5]
    at = [(side[0][0], 0.0)] + side + [(s.xb, s.belt + 0.9), (s.xr, s.eave), (s.xr - 0.8, s.roof)]
    if c.bend is not None:
        at = [(x, y) for x, y, _ in c.bend(np.array([[x, y, z] for x, y in at], float))]
    return round(f.cowl + z, 3), [[round(float(y), 3), round(float(x), 3)] for x, y in at]


def joins(f):
    """The body's cross-section where its modules meet, at the cowl and at the bulkhead: up one side of it, (height, half the width), with
    the same steps as `cut`. A frame of somebody's own design has three frames' modules on it, and the game bends each to meet the next
    (custom/Shell.java). And what must stay as it is when it does: each wheel's arch (its radius, and whether there's one at all), and how
    far behind the cowl the doors start, and end."""
    s, c = f.size, f.cabin
    out = []
    for z, on in ((0.0, c), (c.len, c)):
        side = line(s, z)[1][:5]
        at = [(side[0][0], 0.0)] + side + [(s.xb, s.belt + 0.9), (s.xr, s.eave), (s.xr - 0.8, s.roof)]
        if on.bend is not None:
            at = [(x, y) for x, y, _ in on.bend(np.array([[x, y, z] for x, y in at], float))]
        out.append([[round(float(y), 3), round(float(x), 3)] for x, y in at])
    return {"joins": out, "arches": [f.front.R, int(f.front.open), f.rear.R, int(f.rear.open)], "doorway": [c.door0, c.door1]}


def posts(f):
    """What holds the roof up, front to back, for a grinder to cut through: how far back each pillar is, halfway up its window."""
    from custom_cabin import limo, pillar
    c, s = f.cabin, f.size
    front, out = DOORS[c.id + "f"], [pillar(c, (s.belt + s.eave) / 2) + 0.4]
    if len(c.rows) > 1:
        back = DOORS[c.id + "r"]
        out += [front.z1, *(limo(back) if c.coach else limo(back)[1:2]), back.z1 + 1.1]
    else:
        out += [front.z1 + 1.1]
    if f.rear.box:  # its sides go all the way up at the back, too
        out += [c.len + f.rear.len - 1.4]
    return [round(float(f.cowl + z), 2) for z in out]


# ---------------------------------------------------------------- where everything goes

FRONT_SLOTS = ("front_end", "grille", "headlights", "front_bumper", "hood", "fenders")
CABIN_SLOTS = ("windshield", "roof", "skirts", "roll_cage")
REAR_SLOTS = ("rear_body", "taillights", "rear_bumper")
CORNERS = (("fl", -1, 0), ("fr", 1, 0), ("rl", -1, 1), ("rr", 1, 1))


def sump(s):
    """How high the engine sits."""
    return {"n": 3.2, "m": 3.2, "s": 2.4, "l": 6.0, "c": 2.6, "k": 3.6, "h": 8.2, "b": 6.2}[s.id]


def seat_x(s):
    """How far out from the middle each seat of a row is."""
    return s.W * (0.52 if s.id == "b" else 0.47 if s.id == "k" else 0.46)


def places(f):
    """{slot: [(variant, x, y, z, turned over, turned about)]} for one frame, but for what sits on the engine (see on_engine).
    A variant of "" is the part's only one. The axles are where a car stands with stock suspension and wheels: the game moves
    what's on them."""
    s, fr, c, r = f.size, f.front, f.cabin, f.rear
    a, b = f.axles
    out = {"frame": [(f.id, 0, 0, 0, False, False)]}
    for k in FRONT_SLOTS[:4] if fr.flat else FRONT_SLOTS:
        out[k] = [(fr.id, 0, 0, f.cowl, False, False)]
    for k in CABIN_SLOTS:
        out[k] = [(c.id, 0, 0, f.cowl, False, False)]
    for k in REAR_SLOTS:
        out[k] = [(r.id, 0, 0, f.bulk, False, False)]
    if not fr.flat:
        out["fenders_rear"] = [(r.id, 0, 0, f.bulk, False, False)]
    out["door_fl"], out["door_fr"] = [(c.id + "f", 0, 0, f.cowl, False, False)], [(c.id + "f", 0, 0, f.cowl, True, False)]
    if len(c.rows) > 1:
        out["door_rl"], out["door_rr"] = [(c.id + "r", 0, 0, f.cowl, False, False)], [(c.id + "r", 0, 0, f.cowl, True, False)]
    out["cab_lights"] = [(c.id, 0, 0, f.cowl, False, False)]
    if f.rig:
        out["sleeper"] = out["saddle_tank"] = [(r.id, 0, 0, f.bulk, False, False)]
    if s.id == "b":  # on the left, under the window behind the driver's
        out["stop_arm"] = [("", -s.W - 0.1, s.mid + 5.2, f.cowl + DOORS[c.id + "f"].z1 + 3.0, False, False)]
    out["dashboard"] = [(s.id, 0, 0, f.cowl, False, False)]
    top = [0, r.deck, r.len] if r.bend is None else r.bend(np.array([[0, r.deck, r.len]], float))[0]
    out["spoiler"] = [("t" if f.single else s.id, 0, top[1] + 0.1, f.tail - 0.2, False, False)]
    out["roof_extra"] = [(s.id, 0, s.roof, f.cowl + (c.head[0] + c.len) / 2 + 0.6, False, False)]
    out["mirrors"] = [("", q * (s.xb + 0.1), s.belt + 1.0, f.cowl + 3.4, q > 0, False) for q in (-1, 1)]
    x = seat_x(s)
    out["seats"] = [("", q * x, s.seat, f.cowl + z, q > 0, False) for z in c.rows for q in (-1, 1)]
    out["steering_wheel"] = [("", -x, min(s.seat + 6.2, s.belt + 0.6), f.cowl + max(6.0, c.rows[0] - 6.0), False, False)]
    # On the tunnel, sunk in far enough that the lowest console just shows.
    out["shifter"] = [("", 0, round(s.floor + max(0.0, TUNNEL.get(f.id, 0.0) - 0.8), 2), f.cowl + c.rows[0] - 4.0, False, False)]
    out["shifter_column"] = [("", out["steering_wheel"][0][1], out["steering_wheel"][0][2] - 0.9, out["steering_wheel"][0][3] - 1.4, False, False)]
    # The gauges' zero is on top of the dashboard (or, for ones that go up its pillar, the cabin's own).
    out["gauges"] = [("", 0, s.belt + 0.3, f.cowl, False, False)]
    out["gauges_pillar"] = [(c.id, 0, 0, f.cowl, False, False)]
    out["charm"] = [("", 0, c.head[1] - 1.9, f.cowl + c.head[0] + 0.75, False, False)]  # (off the bottom of the mirror)
    out["exhaust"] = out["drivetrain"] = out["underglow"] = [(f.id, 0, 0, 0, False, False)]
    out["engine"] = [("", 0, sump(s), f.engine, False, f.rear_engine)]
    out["radiator"] = [("", 0, fr.nose - 6.6, f.nose + 3.0, False, False)]
    if s.heavy:
        out["radiator"] = [("", 0, sump(s) + 7.0, f.tail - 2.6, False, True)] if f.rear_engine else [("", 0, sump(s) + 7.0 + (3.0 if f.rig else 0.0), f.nose + 3.0, False, False)]
    out["battery"] = [("", -s.W * 0.72, fr.lo - 0.4, f.nose + 3.2, False, False)]
    if fr.bend is not None and not fr.open:  # the nose is too narrow for it: back by the firewall
        out["battery"] = [("", -s.W * 0.62, s.r + 2.0, f.cowl - 2.2, False, False)]
    if fr.open:  # there's no room beside the engine at all: on the frame, under whoever's beside the driver
        out["battery"] = [("", s.W * 0.52, s.sill - 1.6, f.cowl + 6.6, False, False)]
    under = r.id in ROOMS_OF and not f.rig  # there can be a floor to walk about on back there: under it, then
    out["nitrous"] = [("", 3.2, s.r + 3.2 - (0.0 if not under else 4.2 if s.id == "b" else 1.2), f.bulk + 3.8, False, False)]
    out["fuel_tank"] = [("", 0, s.sill + (0.0 if under else 1.0), f.nose + 6.2 if f.rear_engine else f.tail - 3.6, False, False)]
    if s.heavy:  # on the outside of its frame, between the axles, one each side: or under the floor of what has one
        z = f.bulk + (8.0 if r.sleeper else 2.0)
        out["fuel_tank"] = [("", -s.W * 0.6, s.rail - 1.0, z, False, False)] if f.rig else [("", 0, s.sill - 2.4, f.bulk - 12.0, False, False)]  # (clear of a bus's floor)
    if f.single:  # over the differential, ahead of the wheel
        out["fuel_tank"] = [("", 0, s.r + 2.2, f.bulk + 1.8, False, False)]
    out["battery_pack"] = [("", 0, s.floor + 0.05, f.cowl + c.rows[0] - 0.6, False, False)]
    out["fuel_pump"] = [("", -5.4, s.rail + 1.4, f.bulk + 1.0, False, False)]
    on = f.on
    out["differential"] = [("", 0, on.r, f.diff + z - b, False, False) for z in f.back]
    out["front_differential"] = [("", 0, on.r, a, False, False)]
    out["steering"] = [(on.id, 0, on.r, a, False, False)]
    back = "t" if f.single else "d" if f.dual else on.id
    out["front_suspension"], out["rear_suspension"] = [(on.id, 0, on.r, a, False, False)], [(back, 0, on.r, z, False, False) for z in f.back]
    out["sway_bars"] = [(on.id, 0, on.r, a, False, False), (back, 0, on.r, b, False, True)]
    for name, q, i in CORNERS:
        if i and f.single:
            # Its one back wheel is the "left" one, with a rim showing on both sides.
            if q < 0:
                out["brakes_rl"] = [("", -1.2, s.r, b, False, False)]
                out["tire_rl"] = [(str(f.wheels[i]), 0, s.r, b, False, False)]
                out["rim_rl"] = [(str(f.wheels[i]), 0, s.r, b, False, t) for t in (False, True)]
            continue
        at = [(q * on.track, on.r, z, False, q > 0) for z in (f.back if i else (a,))]
        out["brakes_" + name] = [("",) + p for p in at]
        out["rim_" + name] = out["tire_" + name] = [(str(f.wheels[i]),) + p for p in at]
        if i and f.dual:
            out["tire_" + name] = out["tire_" + name] + [(str(f.wheels[i]), p[0] - q * DUAL) + p[1:] for p in at]
    import custom_addons
    import custom_assist
    import custom_brakes
    import custom_emergency
    import custom_electric
    import custom_expedition
    import custom_workshop
    import custom_campers
    import custom_nitrous
    import custom_crash
    import custom_sound
    import custom_weather
    import custom_wild
    import custom_rods
    import custom_security
    import custom_wiring
    return out | custom_campers.places(f) | custom_addons.places(f) | custom_wild.places(f) | custom_sound.places(f) | custom_wiring.places(f) | custom_rods.places(f) | custom_weather.places(f) | custom_emergency.places(f) | custom_security.places(f) | custom_assist.places(f) | custom_brakes.places(f) | custom_electric.places(f) | custom_crash.places(f) | custom_expedition.places(f) | custom_workshop.places(f) | custom_nitrous.places(f)


def on_engine(engine, slot, part, blown):
    """What's bolted to an engine, from its foot: x, y, z. `engine` is (top, side, half its length, its ports' height)."""
    top, side, half, port = engine
    if slot == "intake":
        return 0, top + (3.2 if blown else 0), 0
    if slot == "boost":
        return {"supercharger_roots": (0, top, 0), "supercharger_centrifugal": (side - 2.4, top - 2.4, 3.4 - half)}.get(part, (side, port, 0.6))
    if slot == "ignition":
        return 0, top, half - 0.8
    if slot == "alternator":
        return side + 1.5, 1.9, 1.2 - half
    return 0, 0, half  # the transmission
