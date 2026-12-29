"""The sizes off-road toys go together by: quads, go-karts, buggies and snowmobiles. As bike_dims.py has it for motorcycles, whose
engines, gearboxes and handlebars most of them take as well. In pixels: x to the right, y up from the ground, z to the back.

An engine's back is up against the gearbox, at `gear`, as on a motorcycle; in a buggy it's turned about, with the gearbox in front
of it, over the back axle. What turns with the bars (or with a steering wheel) is built upright and leaned back by `rake`, and
turns about its own middle, at `stem`.

A snowmobile's skis are its front wheels, and its hubs their spindles. Its one track runs down the middle, and is told of the way
custom_wild.py tells of a tank's: the game sets the links round the loop, and runs them.
"""
import math

import bike_dims as B

RIDER = B.RIDER


class Wheel:
    """A wheel: its radius, its tire's width, and its rim's radius."""

    def __init__(self, id, r, w, rim, front):
        self.id, self.r, self.w, self.rim, self.front = id, r, w, rim, front


WHEELS = {w.id: w for w in (
    Wheel("q46f", 4.6, 3.4, 2.4, True), Wheel("q46r", 4.6, 5.0, 2.3, False), Wheel("u54", 5.4, 4.4, 2.9, True), Wheel("k25", 2.5, 2.6, 1.35, True), Wheel("k28", 2.8, 4.0, 1.4, False),
    Wheel("y32f", 3.2, 2.2, 1.7, True), Wheel("y32r", 3.2, 3.4, 1.7, False), Wheel("x44", 4.4, 3.4, 2.3, True), Wheel("x48", 4.8, 4.8, 2.4, False), Wheel("s52", 5.2, 2.6, 3.0, True),
    Wheel("s66", 6.6, 6.6, 3.4, False), Wheel("b52", 5.2, 3.6, 3.1, True), Wheel("b60", 6.0, 5.4, 3.4, False))}


class Toy:
    """One frame. `front` and `rear` are its wheels, `a` and `b` where their axles are, `track` and `rtrack` how far out. `floor` is the bottom
    of it and `rail` half how wide that is. `gear` is the foot of the gearbox's front (y, z, and x if it isn't in the middle), and `turned` whether the engine's behind that.
    `stem` is the middle of what's steered by, (y, z). `pan` is the seat's: on what's sat astride its height, its two ends and how much it climbs; on the
    rest (x, y, z) of the middle of each one. `hips` are the riders'. `tank` is the middle of the fuel tank, and half its size."""

    def __init__(self, id, title, style, front, rear, a, b, track, rtrack, floor, rail, gear, stem, rake, pan, hips, bay, tank, nose, tail, top, turned=False, kin=None):
        self.id, self.title, self.style, self.front, self.rear = id, title, style, WHEELS.get(front), WHEELS.get(rear)
        self.a, self.b, self.track, self.rtrack, self.floor, self.rail = a, b, track, rtrack, floor, rail
        self.gear, self.gx, self.turned = gear[:2], gear[2] if len(gear) > 2 else 0.0, turned
        self.stem, self.rake, self.bay, self.tank = stem, rake, bay, tank
        self.astride = style in ("quad", "sled")
        self.seats = None if self.astride else pan
        if self.astride:
            self.sy, self.s0, self.s1, self.climb = pan
        self.hips = hips
        self.rf = self.front.r if self.front else SKI
        self.rr = self.rear.r if self.rear else 0.0
        self.nose, self.tail, self.top = nose, tail, top
        self.cos, self.sin = math.cos(math.radians(rake)), math.sin(math.radians(rake))
        self.kin = kin or id

    def pan(self, z):
        """How high the seat's pan is there, on what's sat astride."""
        t = (z - self.s0) / (self.s1 - self.s0)
        return self.sy + self.climb * max(0.0, t) ** 1.4

    def on_stem(self, h, off=0.0):
        """(y, z) of a point `h` up the steering stem from its middle, and `off` behind it."""
        return self.stem[0] + h * self.cos - off * self.sin, self.stem[1] + h * self.sin + off * self.cos

    def longer(self, engine):
        """How much further back an exhaust is on what has its engine turned about, than behind one of the length it's drawn for."""
        return 2 * (engine.half - PIPED)

    @property
    def out(self):
        """Where the chain comes off the gearbox: x, y, z."""
        s = -1 if self.turned else 1
        return self.gx - 3.0 * s, self.gear[0] + 3.2, self.gear[1] + 2.2 * s

    @property
    def way(self):
        """1 if the engine's front is to the front, -1 if it's to the back."""
        return -1 if self.turned else 1


PIPED = 2.4
SKI = 3.2  # how high a ski's spindle is

TOYS = {t.id: t for t in (
    Toy("quad_frame", "Sport Quad Frame", "quad", "q46f", "q46r", -10.8, 10.4, 7.8, 7.4, 4.2, 2.6, (4.4, 2.8), (15.8, -4.8), 24, (13.2, 0.4, 11.6, 1.0), [(0, 14.7, 4.4)], 3, ((0, 13.2, -2.4), (2.6, 1.7, 2.7)), -15.4, 15.0, 27.0),
    Toy("utility_quad_frame", "Utility Quad Frame", "quad", "u54", "u54", -12.2, 12.2, 8.2, 8.2, 5.6, 3.0, (5.8, 3.0), (17.8, -5.0), 21, (14.8, 0.8, 14.6, 0.8), [(0, 16.3, 4.8), (0, 16.9, 11.6)], 4, ((0, 14.8, -2.6), (2.8, 1.8, 3.0)), -17.6, 17.6, 29.0),
    Toy("kart_frame", "Racing Kart Frame", "kart", "k25", "k28", -12.0, 9.2, 8.2, 8.4, 1.5, 4.6, (2.2, 3.4, 5.5), (10.0, -7.8), 60, [(-1.5, 1.8, -0.4)], [(-1.5, 3.4, -0.4)], 2, ((-0.4, 3.4, -7.4), (1.7, 1.5, 2.2)), -16.4, 13.0, 23.0),
    Toy("yard_kart_frame", "Yard Kart Frame", "kart", "y32f", "y32r", -12.4, 10.6, 7.6, 7.6, 2.8, 4.0, (3.6, 6.4), (11.2, -9.6), 56, [(0, 4.0, -2.4)], [(0, 5.6, -2.4)], 2, ((0, 10.6, 1.4), (3.0, 1.4, 1.5)), -16.4, 14.4, 25.0),
    Toy("crosskart_frame", "Off-Road Kart Frame", "buggy", "x44", "x48", -15.4, 14.0, 9.4, 9.8, 4.4, 7.6, (5.0, 9.0), (14.4, -9.0), 58, [(-3.9, 5.2, -1.6), (3.9, 5.2, -1.6)], [(-3.9, 6.8, -1.6), (3.9, 6.8, -1.6)], 4, ((0, 14.6, 6.0), (4.0, 1.6, 1.6)), -21.0, 20.0, 29.0),
    Toy("sandrail_frame", "Sand Rail Frame", "buggy", "s52", "s66", -24.0, 14.0, 10.4, 10.8, 5.6, 7.8, (5.8, 15.6), (15.6, -9.0), 58, [(-4.0, 6.4, -1.4), (4.0, 6.4, -1.4)], [(-4.0, 8.0, -1.4), (4.0, 8.0, -1.4)], 5, ((0, 13.8, 6.6), (5.0, 2.0, 2.0)), -30.0, 29.0, 30.0, turned=True),
    Toy("beach_buggy_frame", "Beach Buggy Frame", "buggy", "b52", "b60", -18.0, 14.6, 10.2, 10.4, 5.8, 6.6, (5.4, 16.2), (16.4, -9.4), 58, [(-4.6, 7.0, -1.2), (4.6, 7.0, -1.2)], [(-4.6, 8.6, -1.2), (4.6, 8.6, -1.2), (-3.4, 11.0, 7.6), (3.4, 11.0, 7.6)], 4, ((0, 13.2, -14.0), (4.6, 1.7, 2.2)), -24.0, 26.0, 30.0, turned=True),
    Toy("sled_frame", "Trail Sled Frame", "sled", None, None, -12.6, 7.0, 7.8, 0.0, 6.0, 4.0, (6.4, -4.2), (18.8, -3.0), 26, (12.4, 0.2, 14.6, 0.9), [(0, 14.2, 4.6), (0, 15.0, 11.4)], 3, ((0, 12.6, -1.4), (2.6, 1.8, 2.0)), -18.6, 20.6, 28.0),
    Toy("mountain_sled_frame", "Mountain Sled Frame", "sled", None, None, -12.6, 9.0, 6.8, 0.0, 6.4, 3.8, (6.8, -4.2), (20.2, -3.4), 20, (13.2, 0.2, 9.0, 0.8), [(0, 15.0, 4.2)], 4, ((0, 13.4, -1.4), (2.4, 1.8, 2.0)), -18.0, 25.0, 29.0),
)}
STYLES = {s: {k: t for k, t in TOYS.items() if t.style == s} for s in ("quad", "kart", "buggy", "sled")}


# ---------------------------------------------------------------- a snowmobile's track

LINK = (3.4, 0.7, 2.3)  # half how wide its links are, how thick, and how long


class Skid:
    """What the track's stretched round, for one frame: as custom_wild.Bogie is for a tank's."""

    def __init__(self, t):
        self.toy = t
        zb = 24.0 if t.id == "mountain_sled_frame" else 19.4
        self.drive, self.idler = (-2.6, 6.8, 2.9), (zb - 3.4, 3.4, 3.4)
        self.a, self.r = 1.4, 1.7
        self.hull = [self.idler, self.drive, (self.a, self.r, self.r)]
        self.wheels = [("drive", self.drive[0], self.drive[1], self.drive[2] - LINK[1]), ("idler", zb - 3.4, 3.4, 3.4 - LINK[1])]
        n = 4 if t.id == "mountain_sled_frame" else 3
        self.wheels += [("bogie", self.a + (zb - 7.6 - self.a) * i / n, self.r, self.r - LINK[1]) for i in range(n)]
        self.hub, self.top, self.back = self.drive[1], self.drive[1] + self.drive[2], zb

    def loop(self):
        return {"x": 0.0, "width": 2 * LINK[0], "hub": self.hub, "top": round(self.top, 3), "lift": 0.0, "size": "s", "pitch": LINK[2], "hull": [[round(q, 3) for q in h] for h in self.hull],
                "wheels": [[role, round(z, 3), y, round(r, 3)] for role, z, y, r in self.wheels]}


SKIDS = {id: Skid(t) for id, t in STYLES["sled"].items()}


# ---------------------------------------------------------------- where everything goes

def corners(t):
    """(slot's end, x, y, z, wheel) for each hub."""
    if t.style == "sled":
        return [("fl", -t.track, t.rf, t.a, "ski"), ("fr", t.track, t.rf, t.a, "ski")]
    return [("fl", -t.track, t.rf, t.a, t.front.id), ("fr", t.track, t.rf, t.a, t.front.id), ("rl", -t.rtrack, t.rr, t.b, t.rear.id), ("rr", t.rtrack, t.rr, t.b, t.rear.id)]


def brakes(t):
    """The same for its brakes: a kart has one, on its back axle, and a snowmobile one on the end of its jackshaft."""
    if t.style == "kart":
        return [("rl", -4.4 if t.gx else 4.6, t.rr, t.b, "axle")]
    if t.style == "sled":
        return [("rl", 4.4, SKIDS[t.id].hub, SKIDS[t.id].drive[0], "axle")]
    return [(c, x, y, z, w) for c, x, y, z, w in corners(t)]


def places(t):
    """{slot: [(variant, x, y, z, turned over, turned about, tilt)]}, as bike_dims.places has them. A sled's skid and its track go in the slots of a tank's left one."""
    whole = [(t.id, 0, 0, 0, False, False, 0)]
    at = lambda x, y, z, tilt=0, v="", mirror=False, turned=False: (v, x, y, z, mirror, turned, tilt)
    out = {k: whole for k in ("frame", "front_suspension", "steering", "fuel_tank", "seats", "pegs", "exhaust", "drivetrain", "differential", "roll_cage", "front_end", "skirts", "rear_body", "underglow")}
    gy, gz = t.gear
    out["engine"] = out["transmission"] = [at(t.gx, gy, gz, turned=t.turned)]
    for c, x, y, z, w in corners(t):
        out["rim_" + c] = out["tire_" + c] = [at(x, y, z, v=w, mirror=x < 0)]
    for c, x, y, z, w in brakes(t):
        out["brakes_" + c] = [at(x, y, z, v=w, mirror=x < 0)]
    if t.style == "sled":
        out["rollers_left"] = whole
        out["track_left"] = [at(0, 0, 0, v="s")]
    else:
        out["rear_suspension"] = whole
    out["steering_wheel"] = [at(0 if t.seats is None else t.seats[0][0], *t.stem, tilt=t.rake)]
    if t.astride:
        out["dashboard"] = [at(0, *t.on_stem(0.2, -0.6), tilt=t.rake)]
    else:
        out["dashboard"] = [at(t.seats[0][0] + (0 if t.style == "buggy" else 0), *dash(t), tilt=34)]
    for bars, (grip, foot) in B.BARS.items():
        for k, (mx, my, mz) in (("mirrors_" + bars, foot), ("mirrors_end_" + bars, (grip[0] + 1.8, grip[1], grip[2]))):
            if t.astride:
                y, z = t.on_stem(my, mz)
                out[k] = [at(q * mx, y, z, mirror=q < 0) for q in (-1, 1)]
    if t.style != "kart":
        out["windshield"] = out["roof_extra"] = whole
    if t.style in ("quad", "buggy"):
        out["fenders"] = whole
    if t.style == "buggy":
        out["roof"] = whole
        x, y, z = rear_view(t)
        out["mirrors"] = [at(q * x, y, z, mirror=q < 0) for q in (-1, 1)]
    out["spoiler"] = whole
    ry, rz = radiator(t)
    out["radiator"] = [at(t.gx if t.gx else 0, ry, rz, turned=t.turned and t.id != "beach_buggy_frame")]
    bx, by, bz = battery(t)
    out["battery"] = [at(bx, by, bz)]
    out["nitrous"] = [at(*bottle(t))]
    (tx, ty, tz), (tw, th, tl) = t.tank
    out["fuel_pump"] = [at(tx - 1.0, ty - th - 0.4, tz + tl * 0.4)]
    for k, (x, y, z) in lamps(t).items():
        out[k] = [at(x, y, z)] if x == 0 else [at(q * x, y, z, mirror=q < 0) for q in (-1, 1)]
    return out


def dash(t):
    """Where the gauges go on what has a wheel: on the hoop, behind it."""
    return t.stem[0] + (1.2 if t.style == "buggy" else 1.6), t.stem[1] - (3.4 if t.style == "buggy" else 1.8)


def rear_view(t):
    """The foot of a mirror's stalk, on what has a cage: on its front posts."""
    return {"crosskart_frame": (7.4, 17.4, -7.4), "sandrail_frame": (7.4, 18.6, -8.0), "beach_buggy_frame": (8.0, 18.2, -9.6)}[t.id]


def radiator(t):
    return {"quad_frame": (t.floor + 7.8, -8.0), "utility_quad_frame": (t.floor + 7.6, -9.4), "kart_frame": (5.0, -3.2), "yard_kart_frame": (7.6, 0.3), "crosskart_frame": (19.0, 7.4),
            "sandrail_frame": (18.4, 11.6), "beach_buggy_frame": (11.4, -21.6), "sled_frame": (12.0, -13.6), "mountain_sled_frame": (12.6, -13.6)}[t.id]


def battery(t):
    return {"quad_frame": (0, 11.6, 9.4), "utility_quad_frame": (0, 12.8, 11.6), "kart_frame": (-6.4, 3.6, 1.4), "yard_kart_frame": (-3.2, 4.8, 3.4), "crosskart_frame": (-5.4, 6.2, 5.6),
            "sandrail_frame": (-5.4, 7.6, 7.0), "beach_buggy_frame": (4.6, 8.0, 4.6), "sled_frame": (2.4, 8.4, -14.2), "mountain_sled_frame": (2.4, 8.8, -14.2)}[t.id]


def bottle(t):
    return {"quad_frame": (-3.4, 9.4, 8.2), "utility_quad_frame": (-3.8, 10.6, 9.2), "kart_frame": (-6.2, 3.4, -3.4), "yard_kart_frame": (4.4, 5.2, 1.6), "crosskart_frame": (6.2, 8.2, 6.0),
            "sandrail_frame": (6.2, 9.4, 7.6), "beach_buggy_frame": (6.8, 9.6, 4.6), "sled_frame": (-4.6, 11.0, 7.0), "mountain_sled_frame": (-4.4, 11.6, 7.0)}[t.id]


def lamps(t):
    """Where headlights go: a pair of them, or one across the middle (`headlights_bar`)."""
    x, y, z = {"quad_frame": (3.6, 13.6, -13.4), "utility_quad_frame": (4.6, 14.6, -15.8), "kart_frame": (3.8, 4.6, -16.6), "yard_kart_frame": (3.8, 6.4, -15.6), "crosskart_frame": (4.4, 11.4, -19.4),
               "sandrail_frame": (3.8, 12.6, -27.6), "beach_buggy_frame": (6.2, 14.4, -20.6), "sled_frame": (2.8, 14.0, -17.0), "mountain_sled_frame": (2.6, 14.6, -16.6)}[t.id]
    bar = {"kart": (y, z), "buggy": (t.top - 0.4, -6.4), "quad": (y + 1.4, z + 0.2), "sled": (y + 0.4, z - 0.2)}[t.style]
    return {"headlights": (x, y, z), "headlights_bar": (0, *bar)}
