"""The sizes custom cars go together by. A body is three modules end to end: the front (nose to cowl), the cabin (cowl to
bulkhead) and the rear (bulkhead to tail). Each is built about its own zero (the cowl, the cowl and the bulkhead), and a
frame says which three it takes, so frames share panels. Cross-sections match where modules meet: see `line`.

All in pixels, as in kit.py: x to the right, y up from the ground, z to the back.
"""


class Size:
    """A width of car: N narrow, M medium, S low sports, L truck."""

    def __init__(self, id, W, sill, mid, belt, eave, roof, xb, xr, r, R, track, tread, floor, seat, rail):
        self.id, self.W, self.sill, self.mid = id, W, sill, mid
        self.belt, self.eave, self.roof, self.xb, self.xr = belt, eave, roof, xb, xr  # the glasshouse: its foot, its top, and half its width there
        self.r, self.R, self.track, self.tread = r, R, track, tread  # wheels: radius, arch, how far out, how wide
        self.floor, self.seat, self.rail = floor, seat, rail


SIZES = {s.id: s for s in (
    Size("n", 11.5, 2.6, 8.0, 12.8, 25.4, 27.0, 10.75, 8.7, 5.0, 6.1, 9.9, 3.2, 4.0, 7.0, 3.2),
    Size("m", 13.0, 2.6, 8.2, 13.0, 27.0, 28.8, 12.15, 9.9, 5.0, 6.1, 11.3, 3.6, 4.0, 7.0, 3.4),
    Size("s", 13.2, 2.2, 7.4, 12.0, 22.8, 24.2, 12.2, 9.4, 5.0, 6.1, 11.4, 3.8, 3.4, 5.0, 3.0),
    Size("l", 14.6, 5.0, 11.0, 17.6, 30.4, 32.0, 13.7, 11.9, 6.0, 7.2, 12.6, 4.2, 7.0, 10.0, 5.0),
)}


class Front:
    """Nose to cowl: `len` long, its axle `axle` ahead of the cowl; the hood drops from the belt to `nose` at the front."""

    def __init__(self, id, size, len, axle, nose, R=None):
        self.id, self.size, self.len, self.axle, self.nose = id, SIZES[size], len, axle, nose
        self.R = R or self.size.R
        self.join = min(5.4, len - axle - self.R - 0.4)  # how long the front end is, back to where the fenders and hood start
        s = self.size
        # the openings in its face: the grille from the middle to gw, a headlight from l0 to l1, both from lo up to hi; the bumper's below
        self.lo, self.hi = round(s.sill + 3.9 + max(0, nose - s.sill - 7.8) * 0.12, 2), round(nose - 0.9, 2)
        self.gw, self.l0, self.l1 = round(s.W * 0.45, 2), round(s.W * 0.48, 2), round(s.W * 0.79, 2)

    def deck(self, z):
        """How high the hood's edge is, z back from the cowl's zero."""
        return self.size.belt + (self.nose - self.size.belt) * -z / self.len


class CabinM:
    def __init__(self, id, size, len, rows):
        self.id, self.size, self.len, self.rows = id, SIZES[size], len, rows  # rows: how far behind the cowl each row's hips are
        s = self.size
        self.head = (7.4, s.eave - 0.1) if size != "s" else (9.6, s.eave - 0.1)
        self.door0, self.door1 = 1.4, len - 2.4  # the doors' ends


class Door:
    """One side's door opening: the front one, or the one behind it (which in a limousine takes in the long middle)."""

    def __init__(self, id, cabin, z0, z1, front):
        self.id, self.cabin, self.size, self.z0, self.z1, self.front = id, cabin, cabin.size, z0, z1, front


class Rear:
    """Bulkhead to tail. `deck` is how high the trunk is at the back; `glass` where a notchback's rear window's foot is."""

    def __init__(self, id, size, len, axle, deck, glass, R=None, box=False):
        self.id, self.size, self.len, self.axle, self.deck, self.glass = id, SIZES[size], len, axle, deck, glass
        self.R = R or self.size.R
        self.box = box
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
)}
CABINS = {c.id: c for c in (
    CabinM("n19", "n", 19.0, (10.6,)),
    CabinM("n27", "n", 27.0, (11.6, 22.6)),
    CabinM("m27", "m", 27.2, (12.0, 23.0)),
    CabinM("m53", "m", 53.0, (12.0, 23.0, 36.0, 47.6)),
    CabinM("s20", "s", 20.4, (13.2,)),
    CabinM("l18", "l", 18.4, (10.4,)),
    CabinM("l29", "l", 29.0, (10.8, 23.4)),
)}
DOORS = {}
for _c in CABINS.values():
    _mid = 14.4 if len(_c.rows) > 1 else _c.door1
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
)}


class FrameSize:
    """A frame: its three modules, its wheels' sizes (front, back), and what fits its engine bay (1 small to 4 huge)."""

    def __init__(self, id, title, front, cabin, rear, wheels, bay, lift=0.0, rear_engine=False, open_cabin=False):
        self.id, self.title = id, title
        self.front, self.cabin, self.rear = FRONTS[front], CABINS[cabin], REARS[rear]
        self.wheels, self.bay, self.lift, self.rear_engine, self.open_cabin = wheels, bay, lift, rear_engine, open_cabin
        self.size = self.front.size
        assert self.size is self.cabin.size is self.rear.size
        self.len = self.front.len + self.cabin.len + self.rear.len
        self.cowl = round(-self.len / 2 + self.front.len, 2)
        self.bulk = round(self.cowl + self.cabin.len, 2)
        self.nose, self.tail = round(self.cowl - self.front.len, 2), round(self.bulk + self.rear.len, 2)
        self.axles = (round(self.cowl - self.front.axle, 2), round(self.bulk + self.rear.axle, 2))

    @property
    def engine(self):
        """Where the engine's middle goes: over the front axle, or behind the back one."""
        if self.rear_engine:
            return self.axles[1] + 3.6
        room = self.front.len - 3.4  # behind the radiator
        return round(self.cowl - max(5.6, min(room / 2 + 0.6, 9.4)), 2)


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
    FrameSize("van_frame", "Van Frame", "l15", "l18", "l38", (6, 6), 3),
)}
WHEELS = (5, 6, 7)  # radii
TREAD = {5: 3.6, 6: 4.4, 7: 5.0}


def line(s, z, w=None, deck=None, belt=True, sill=None):
    """The cross-section every size's panels share where they meet: sill tuck, sill, waist, shoulder, deck edge, middle."""
    w = s.W if w is None else w
    deck = s.belt if deck is None else deck
    y0 = s.sill if sill is None else sill
    tall = s.id == "l"
    edge, sh = (1.0, 1.2) if tall else (1.3, 1.0)
    return (z, [(w - 1.0, y0), (w - 0.25, y0 + 1.6), (w, s.mid), (w - 0.35, deck - sh), (w - edge, deck), (0, deck + (0.2 if tall else 0.35))])
