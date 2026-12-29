"""The sizes custom tractors, the combine and what they pull go together by, as custom_dims.py has custom cars'. In pixels: x to the
right, y up from the ground, z to the back, the middle of the machine at z 0.

A tractor takes the engines, gearboxes and the like that cars do, which are one size; the rest is made for each frame from what's here.
"""
import math

GROUND = 0.0


class Wheel:
    """A wheel's size: its tire's radius and width, and its rim's radius."""

    def __init__(self, id, r, w, rim):
        self.id, self.r, self.w, self.rim = id, r, w, rim


class Tractor:
    """One frame. `f` and `b` are its front and back wheels, `a` and `z` where their axles are, `tf` and `tr` how far out the middle of
    each wheel is, and `tight` how far out the front ones are on a narrow axle (0 if it can't have one). `eng` is the foot of the engine's middle (y, z). The hood is `H` half wide, from `nose` to `cowl`, `low` at
    its bottom edge, `yn` high at the nose and `yc` at the cowl. `floor` is what the driver's feet are on, `hips` where they sit, `wheel`
    the middle of the steering wheel. A cab is `C` half wide, from `c0` to `c1`, and `roof` high. `tail` is the back of the frame."""

    def __init__(self, id, title, bay, f, b, a, z, tf, tr, tight, eng, H, nose, cowl, low, yn, yc, floor, hips, wheel, C, c0, c1, roof, tail):
        self.id, self.title, self.bay = id, title, bay
        self.f, self.b = Wheel(id[0] + "_front", *f), Wheel(id[0] + "_rear", *b)
        self.a, self.z, self.tf, self.tr, self.tight, self.eng = a, z, tf, tr, tight, eng
        self.H, self.nose, self.cowl, self.low, self.yn, self.yc = H, nose, cowl, low, yn, yc
        self.floor, self.hips, self.wheel = floor, hips, wheel
        self.C, self.c0, self.c1, self.roof, self.tail = C, c0, c1, roof, tail
        self.combine = id == "combine_frame"
        self.garden = id == "garden_tractor_frame"

    @property
    def end(self):
        """The front of the whole thing, wheels and all."""
        return min(self.nose - 0.6, self.a - self.f.r)

    @property
    def back(self):
        return max(self.tail, self.z + self.b.r)

    @property
    def wide(self):
        """Half its width, over the tires."""
        return max(self.tf + self.f.w / 2, self.tr + self.b.w / 2)

    def top_at(self, z):
        """How high the hood is there."""
        return self.yn + (self.yc - self.yn) * (z - self.nose) / (self.cowl - self.nose)


TRACTORS = {t.id: t for t in (
    Tractor("garden_tractor_frame", "Garden Tractor Frame", 1, (3.6, 3.0, 1.9), (5.2, 4.6, 2.7), -11.0, 8.0, 6.4, 7.0, 0, (5.0, -7.6),
            5.8, -15.6, -2.6, 6.6, 13.2, 14.4, 5.0, (12.2, 6.8), (15.6, 0.4), 8.6, -3.4, 14.4, 32.5, 14.6),
    Tractor("row_crop_frame", "Row-Crop Tractor Frame", 3, (5.0, 2.7, 3.0), (12.6, 5.4, 7.2), -24.0, 12.0, 11.0, 14.0, 2.6, (10.2, -13.6),
            5.8, -25.4, -4.6, 14.6, 21.0, 22.6, 10.0, (20.2, 10.4), (23.8, 1.6), 9.8, -4.8, 18.0, 41.5, 22.0),
    Tractor("utility_tractor_frame", "Utility Tractor Frame", 4, (7.6, 4.8, 4.4), (11.6, 6.6, 6.8), -21.0, 11.0, 11.8, 13.2, 0, (10.8, -12.4),
            6.6, -26.0, -3.8, 14.4, 21.6, 24.6, 10.4, (20.8, 9.0), (24.6, 0.4), 10.8, -4.8, 17.0, 43.0, 21.6),
    Tractor("field_tractor_frame", "Field Tractor Frame", 5, (12.4, 7.2, 7.4), (14.0, 8.2, 8.4), -27.0, 14.0, 14.4, 15.4, 0, (14.0, -19.0),
            7.8, -38.0, -7.4, 18.6, 27.6, 31.6, 15.6, (27.0, 9.4), (30.8, 0.6), 12.6, -8.0, 20.0, 52.0, 28.0),
    Tractor("combine_frame", "Combine Harvester Frame", 5, (12.6, 8.4, 7.4), (7.4, 5.2, 4.2), -13.0, 24.0, 16.6, 13.6, 0, (37.6, 23.0),
            7.4, 12.0, 34.0, 37.0, 48.4, 48.4, 25.0, (35.6, -17.0), (39.6, -25.4), 12.8, -33.0, -8.6, 58.0, 42.0),
)}
FIELD = {k: t for k, t in TRACTORS.items() if not t.combine}
COMBINE = {k: t for k, t in TRACTORS.items() if t.combine}
BIG = {k: t for k, t in FIELD.items() if not t.garden}
TIGHT = {k: t for k, t in TRACTORS.items() if t.tight}
WHEELS = {w.id: w for t in TRACTORS.values() for w in (t.f, t.b)} | {"i_small": Wheel("i_small", 5.0, 3.0, 2.8), "i_large": Wheel("i_large", 6.6, 4.4, 3.6)}

# A combine's body: a box round what threshes the grain, half W wide.
BODY_W, BODY = 12.4, (-7.0, 36.0, 15.0, 37.0)  # z from and to, y from and to
TANK = (-6.6, 11.6, 37.0, 47.0)  # and its grain tank, on top of that: z from and to, y from and to
DUAL = 1.0  # how much further out than its own tire's width the second of a pair of wheels is


# ---------------------------------------------------------------- what's pulled along behind

class Implement:
    """A frame a farm tool's built on, W half wide where it works. `kind` is how it goes: "carried" on a three-point hitch, "drawn" on wheels
    of its own, with its tools hung under a bar at `bar`, or a "chassis" with its machinery on top. zero is the middle of it."""

    def __init__(self, id, title, kind, W, floor, bed, coupler, axles, wheel, track, tall, wings=0.0):
        self.id, self.title, self.kind, self.W, self.floor, (self.z0, self.z1) = id, title, kind, W, floor, bed
        self.coupler, self.axles, self.wheel, self.track, self.tall, self.wings = coupler, axles, WHEELS[wheel] if wheel else None, track, tall, wings
        self.nose, self.tail = bed


BAR = 12.0  # how high the middle of a toolbar is, working
IMPLEMENTS = {t.id: t for t in (
    Implement("three_point_bar_frame", "Three-Point Toolbar", "carried", 24.0, BAR, (-9.0, 9.0), -12.0, (), None, 0, 14.0),
    Implement("drawn_bar_frame", "Drawn Toolbar", "drawn", 40.0, BAR, (-14.0, 16.0), -44.0, (4.0,), "i_large", 13.0, 14.0, 32.0),
    Implement("field_chassis_frame", "Field Machine Chassis", "chassis", 24.0, 12.0, (-22.0, 22.0), -46.0, (3.0,), "i_large", 17.4, 26.0),
)}
BARS = {k: t for k, t in IMPLEMENTS.items() if t.kind != "chassis"}
DRAWN = {k: t for k, t in IMPLEMENTS.items() if t.kind == "drawn"}
CHASSIS = {k: t for k, t in IMPLEMENTS.items() if t.kind == "chassis"}


# ---------------------------------------------------------------- where everything goes

WHOLE = ("frame", "front_suspension", "rear_suspension", "steering", "drivetrain", "fuel_tank", "exhaust", "front_end", "hood", "headlights", "fenders", "roof", "windshield",
         "seats", "dashboard", "mirrors", "taillights", "front_bumper", "light_bar", "guidance")


def places(t):
    """{slot: [(variant, x, y, z, turned over, turned about)]}, as custom_dims.places has them for cars."""
    whole = [(t.id, 0, 0, 0, False, False)]
    out = {k: whole for k in WHOLE}
    if t.combine:
        for k in ("front_end", "fenders", "front_bumper"):
            del out[k]
        out |= {k: whole for k in ("skirts", "thresher", "grain_tank", "auger", "straw_gear", "plow")}
    else:
        out |= {k: whole for k in ("skirts", "tow_gear", "belly", "bagger")}
        out["plow"] = whole
        out["snow_plow"] = [("", 0, 0, t.end - 1.0, False, False)]  # (the ones trucks have)
        out["ornament"] = [("", 0, t.yn + 0.1, t.nose + 1.6, False, False)]
    # A roll bar's further back than a roof's front, and lower: its beacon and its globe go along. (The same sums as roof_rollbar in farm_cabs.py.)
    k = 0.68 if t.garden else 1.0 if t.f.r < 9 else 1.25
    x, y, z = t.C - 1.6 if t.combine else min(t.C - 1.6, t.tr - t.b.w / 2 - 1.0), t.roof - 4.25 * k, (t.c1 - 1.6 if t.combine else t.hips[1] + 4.6 * k) + 0.4
    out["light_bar_bar"] = [(t.id, x - 3.6 * k - (t.C - 2.4 * k), y - (t.roof - 0.3), z - (t.c1 - 3.0 * k), False, False)]
    out["guidance_bar"] = [(t.id, 0, y - (t.roof - 0.2), z - (t.c0 + 1.0 - 0.1 * k), False, False)]
    out["door_fl"], out["door_fr"] = whole, [(t.id, 0, 0, 0, True, False)]
    ey, ez = t.eng
    out["engine"] = [("", 0, ey, ez, False, False)]
    if t.combine:
        out["radiator"] = [("", 0, ey + 2.0, t.nose + 1.6, False, False)]
        out["battery"] = [("", 9.6, BODY[3] + 0.5, 31.0, False, False)]
        out["fuel_pump"] = [("", -8.6, ey + 1.2, 28.0, False, False)]
        out["nitrous"] = [("", -10.0, BODY[3] + 0.4, 18.0, False, False)]
    else:
        out["radiator"] = [("", 0, t.low - (0.6 if t.garden else 0.0), t.nose + 3.2, False, False)]
        out["battery"] = [("", 0, t.floor + 0.4, t.hips[1] - 3.0, False, False)] if t.garden else [("", -t.H - 3.4, t.floor + 0.6, t.cowl + 3.6, False, False)]
        out["fuel_pump"] = [("", -t.H + 1.4, ey + 0.8, t.cowl - 1.6, False, False)]
        out["nitrous"] = [("", t.H + 2.6, t.floor + 0.4, t.cowl + 4.0, False, False)]
    y, z = t.wheel
    out["steering_wheel"] = [("", 0, y, z, False, False)]
    out["shifter"] = [("", 4.4 if not t.garden else 3.4, t.floor + (0.4 if t.garden else 1.4), t.hips[1] - (5.0 if t.garden else 6.4), False, False)]
    drives = t.a if t.combine else t.z
    out["differential"] = [("", 0, t.f.r if t.combine else t.b.r, drives, False, t.combine)]
    for name, q, i in (("fl", -1, 0), ("fr", 1, 0), ("rl", -1, 1), ("rr", 1, 1)):
        w, x, at = (t.b, t.tr, t.z) if i else (t.f, t.tf, t.a)
        spot = (q * x, w.r, at, False, q > 0)
        out["rim_" + name] = out["tire_" + name] = [(w.id,) + spot]
        if i != t.combine:  # (they're on the axle that's driven)
            out["brakes_" + name] = [("", q * (x - w.w / 2 + 0.2), w.r, at, False, q > 0)]
    return out


def tips(t):
    """Where each exhaust's pipes end: {part: [("back" or "up", x, y, z)]}, for what goes on the ends of them."""
    import farm_bodies
    return {k: [("up", x, y, z) for x, y, z in f(t)] for k, f in farm_bodies.TIPS.items()}


def implement_places(t):
    whole = [(t.id, 0, 0, 0, False, False)]
    out = {k: whole for k in ("frame", "coupler", "tool", "hopper", "finisher", "trailer_lights", "wings")}
    if t.kind == "carried":
        for k in ("wings",):
            del out[k]
    elif t.kind == "chassis":
        for k in ("wings", "finisher", "hopper"):
            del out[k]
    if t.axles:
        out["jack"] = out["axle_1"] = whole
        for name, q in (("fl", -1), ("fr", 1)):
            spot = (q * t.track, t.wheel.r, t.axles[0], False, q > 0)
            out["rim_" + name] = out["tire_" + name] = [(t.wheel.id,) + spot]
    return out


def arc(cy, cz, r, a0, a1, n):
    """Points (y, z) round part of a circle: 0 degrees is up, 90 to the back."""
    return [(cy + r * math.cos(math.radians(a0 + (a1 - a0) * i / n)), cz + r * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]
