"""The sizes custom motorcycles go together by, as custom_dims.py has custom cars'. In pixels: x to the right, y up from the
ground, z to the back, the middle of the bike at z 0.

What turns with the handlebars is built upright and leaned back by the frame's rake when it's put on (a place's `tilt`), so one
set of bars fits every frame. "Fork space" is that: y runs up the fork from the axle, z is square to it, and the bike steers about
the line OFF behind the fork's legs.

An engine's back is always up against the gearbox, which each frame has in a place of its own, so the drive and the exhaust line up
whatever the engine: every exhaust starts at COLLECTOR, and each engine's header pipes end there.
"""
import math

OFF = 1.1  # how far the steering axis is behind the fork legs
CLAMP = 3.8  # from the lower clamp to the top one
LEGS = 2.1  # how far out each fork leg is
COLLECTOR = (3.3, 0.9, 1.0)  # where header pipes end, on the right: from the gearbox's front, down the middle
RIDER = 1.5  # how far a rider's hips are above the seat's pan


class Wheel:
    """A wheel: its radius, its tire's width, and whether it's a front one (with its disc on the left fork leg)."""

    def __init__(self, id, r, w, front):
        self.id, self.r, self.w, self.front = id, r, w, front


WHEELS = {w.id: w for w in (Wheel("f55", 5.5, 2.3, True), Wheel("f62", 6.25, 2.0, True), Wheel("f36", 3.6, 2.0, True),
                            Wheel("r55", 5.5, 3.2, False), Wheel("x55", 5.5, 4.4, False), Wheel("r36", 3.6, 2.2, False))}


class BikeFrame:
    """One frame. `front` and `rear` are its wheels; `a` and `b` where their axles are; `rake` how far the fork leans, in degrees, and
    `neck` how far up it the lower clamp is. `gear` is the foot of the gearbox's front (y, z), `spine` where the backbone ends (y, z), and
    `seat` the seat's pan: its height, its two ends, how much it climbs, and how many it's for. A passenger who'd
    hang over the end of it sits at `pillion`, on the back fender."""

    def __init__(self, id, title, front, rear, a, b, rake, neck, gear, spine, seat, bay, style, hard=False, tank=None, pillion=None):
        self.id, self.title, self.front, self.rear = id, title, WHEELS[front], WHEELS[rear]
        self.a, self.b, self.rake, self.neck, self.gear, self.spine = a, b, rake, neck, gear, spine
        self.sy, self.s0, self.s1, self.climb, self.riders = seat
        self.bay, self.style, self.hard = bay, style, hard
        self.rf, self.rr = self.front.r, self.rear.r
        self.cos, self.sin = math.cos(math.radians(rake)), math.sin(math.radians(rake))
        self.pivot = (gear[0] + 3.2, gear[1] + 4.3)  # the swingarm's
        self.down = gear[1] - 2 * {1: 2.0, 2: 2.4, 3: 3.2, 4: 3.5}[bay] - 0.8  # where the downtubes meet the cradle
        self.back = self.on_fork(neck + 1.7, OFF + 0.7)  # where the backbone leaves the steering head
        ly, lz = spine[0] - self.back[0], spine[1] - self.back[1]
        self.pitch = math.degrees(math.atan2(-ly, lz))  # how steeply the backbone falls toward the back
        self.tank = (math.hypot(ly, lz) - 1.4) if tank is None else tank  # how long the tank can be
        self.hips = [(self.pan(z) + RIDER, z) for z in ((self.s0 + 4.0,) if self.riders == 1 else (self.s0 + 3.6, self.s1 - 1.8))]
        if pillion is not None:
            self.hips.append((self.pan(self.s1) + RIDER + 0.9, pillion))
            self.riders = 2
        self.face = self.on_fork(neck + CLAMP * 0.5, -0.6)  # the back of the headlight, between the clamps (y, z)
        self.nose, self.tail = round(a - self.rf, 2), round(b + self.rr + 0.6, 2)

    def on_fork(self, h, off=0.0):
        """(y, z) of a point `h` up the fork from the axle and `off` behind it."""
        return self.rf + h * self.cos - off * self.sin, self.a + h * self.sin + off * self.cos

    def pan(self, z):
        """How high the seat's pan is there."""
        t = (z - self.s0) / (self.s1 - self.s0)
        return self.sy + self.climb * max(0.0, t) ** 1.4

    def spine_at(self, z):
        """How high the backbone's middle is there."""
        t = (z - self.back[1]) / (self.spine[1] - self.back[1])
        return self.back[0] + (self.spine[0] - self.back[0]) * t

    def arch(self, z, r):
        """How high a circle of radius r about the back axle is there."""
        return self.rr + math.sqrt(max(0.0, r * r - (z - self.b) ** 2))


FRAMES = {f.id: f for f in (
    BikeFrame("chopper_frame", "Chopper Frame", "f62", "x55", -20.0, 12.0, 40, 13.6, (3.2, 2.6), (12.0, 3.6), (10.5, 3.2, 9.8, 1.7, 1), 4, "cruiser", hard=True, pillion=12.2),
    BikeFrame("bobber_frame", "Bobber Frame", "f55", "r55", -14.0, 11.5, 31, 10.4, (2.8, 2.4), (11.8, 3.4), (10.3, 3.0, 9.0, 1.7, 1), 3, "cruiser", hard=True),
    BikeFrame("tourer_frame", "Touring Frame", "f55", "r55", -14.8, 13.5, 29, 10.4, (2.8, 3.2), (12.4, 3.8), (11.3, 3.4, 14.8, 1.8, 2), 4, "cruiser"),
    BikeFrame("superbike_frame", "Superbike Frame", "f55", "r55", -12.2, 11.5, 24, 9.4, (3.4, 2.0), (12.8, 2.6), (13.0, 2.2, 14.0, 3.4, 2), 4, "sport"),
    BikeFrame("cafe_frame", "Café Racer Frame", "f55", "r55", -12.0, 12.0, 27, 9.2, (3.4, 2.2), (12.6, 3.2), (12.6, 2.8, 13.2, 0.5, 2), 3, "classic"),
    BikeFrame("motocross_frame", "Motocross Frame", "f62", "r55", -13.0, 12.0, 27, 12.0, (5.4, 1.4), (15.6, 2.4), (15.8, 0.6, 12.4, 0.8, 1), 2, "dirt"),
    BikeFrame("adventure_frame", "Adventure Frame", "f62", "r55", -13.5, 12.5, 28, 11.5, (4.8, 1.8), (14.6, 3.2), (14.5, 2.6, 13.8, 1.4, 2), 3, "dirt"),
    BikeFrame("mini_bike_frame", "Mini Bike Frame", "f36", "r36", -8.5, 7.8, 26, 7.8, (2.0, 0.9), (10.9, 1.8), (10.5, 1.0, 8.6, 0.3, 1), 1, "mini", hard=True),
)}


class Engine:
    """How an engine's measured: how high its top is, half its width, half its length, and its size (against a frame's bay). `ports` are its
    exhaust ports and `intakes` where its carburetors go, each (x, y, z) from its foot; `side` if they stick out of its right side."""

    def __init__(self, id, top, wide, half, size, ports, intakes, crank, side=False, plugs=()):
        self.id, self.top, self.wide, self.half, self.size = id, top, wide, half, size
        self.ports, self.intakes, self.crank, self.side, self.plugs = ports, intakes, crank, side, plugs


def row(n, pitch):
    return [round((i - (n - 1) / 2) * pitch, 3) for i in range(n)]


ENGINES = {e.id: e for e in (
    Engine("engine_mower", 6.8, 2.4, 1.9, 1, [(1.2, 3.9, -1.7)], [(-0.6, 4.4, 1.5)], (2.2, 0.0), plugs=[(0, 5.6, -1.9)]),
    Engine("engine_two_stroke", 7.8, 2.1, 1.9, 1, [(0, 4.4, -1.7)], [(0, 4.4, 1.5)], (2.4, 0.2), plugs=[(0, 7.7, 0)]),
    Engine("engine_thumper", 8.6, 2.3, 2.2, 2, [(0, 6.5, -1.9)], [(0, 6.5, 1.6)], (2.4, 0.2), plugs=[(-1.9, 6.8, 0)]),
    Engine("engine_parallel_twin", 8.6, 3.0, 2.3, 2, [(x, 6.6, -1.9) for x in row(2, 2.7)], [(x, 6.6, 1.5) for x in row(2, 2.7)], (2.4, 0.2), plugs=[(x, 8.0, -0.9) for x in row(2, 2.7)]),
    Engine("engine_vtwin", 8.6, 2.4, 3.2, 3, [(1.6, 6.6, -3.1), (1.6, 6.6, 2.7)], [(1.5, 6.5, 0.0)], (2.6, 0.0), side=True, plugs=[(-1.7, 7.2, -2.6), (-1.7, 7.2, 2.6)]),
    Engine("engine_big_vtwin", 9.0, 2.7, 3.5, 4, [(1.8, 6.9, -3.4), (1.8, 6.9, 3.0)], [(1.7, 6.8, 0.0)], (2.7, 0.0), side=True, plugs=[(-1.9, 7.5, -2.8), (-1.9, 7.5, 2.8)]),
    Engine("engine_triple", 8.6, 3.5, 2.4, 3, [(x, 6.4, -2.1) for x in row(3, 2.1)], [(x, 6.6, 1.5) for x in row(3, 2.1)], (2.5, 0.3), plugs=[(x, 8.2, -0.5) for x in row(3, 2.1)]),
    Engine("engine_inline_four", 8.6, 4.0, 2.6, 4, [(x, 6.3, -2.4) for x in row(4, 1.85)], [(x, 6.7, 1.5) for x in row(4, 1.85)], (2.5, 0.4), plugs=[(x, 8.2, -0.6) for x in row(4, 1.85)]),
    Engine("engine_hub_motor", 6.6, 2.7, 2.4, 1, [], [], (3.0, 0.0)),
    Engine("engine_hub_dual", 6.6, 4.0, 2.6, 3, [], [], (3.1, 0.0)),
    # Only for off-road toys: see toy_dims.py.
    Engine("engine_kart", 7.0, 2.1, 1.9, 1, [(0, 4.2, -1.8)], [(0, 3.9, 1.6)], (2.2, 0.0), plugs=[(0, 6.9, 0)]),
    Engine("engine_fan_twin", 8.2, 3.2, 2.3, 2, [(x, 4.6, -1.9) for x in row(2, 2.8)], [(x, 4.6, 1.7) for x in row(2, 2.8)], (2.4, 0.2), plugs=[(x, 7.6, -1.6) for x in row(2, 2.8)]),
    Engine("engine_sled_twin", 7.8, 3.4, 2.5, 3, [(x, 4.8, -2.1) for x in row(2, 3.0)], [(x, 4.6, 1.8) for x in row(2, 3.0)], (2.4, 0.2), plugs=[(x, 7.7, 0) for x in row(2, 3.0)]),
    Engine("engine_flat_four", 8.8, 5.4, 3.3, 4, [(x, 1.9, -2.2) for x in (-4.6, 4.6)], [(x, 6.6, 1.4) for x in (-3.6, 3.6)], (2.8, 0.0), plugs=[(x, 3.6, z) for x in (-5.0, 5.0) for z in (-1.4, 1.4)]),
    Engine("engine_sand_v8", 9.6, 4.8, 4.8, 5, [(x, 5.0, z) for x in (-3.9, 3.9) for z in (-3.4, -0.4)], [(x, 9.0, 1.6) for x in (-1.2, 1.2)], (3.0, 0.0), plugs=[(x, 6.6, z) for x in (-4.6, 4.6) for z in (-3.3, -1.1, 1.1, 3.3)]),
)}
GAS = {k: e for k, e in ENGINES.items() if e.ports}

# The handlebars: where the grips' middles are, on the right, and where a mirror's stalk goes: from the middle of the top clamp, in fork space.
BARS = {
    "bars_ape": ((8.6, 11.0, 4.4), (6.6, 11.8, 2.6)), "bars_mini_ape": ((8.0, 7.0, 3.4), (6.2, 7.6, 2.0)), "bars_drag": ((8.2, 2.3, 1.2), (5.6, 2.5, 0.6)),
    "bars_pullback": ((8.4, 4.4, 6.0), (6.4, 5.0, 2.8)), "bars_clip_on": ((7.2, -1.2, 1.8), (4.6, -0.6, 0.4)), "bars_clubman": ((7.4, -1.8, 2.2), (4.8, 0.8, -1.2)),
    "bars_motocross": ((8.8, 4.6, 2.2), (5.6, 4.8, 0.8)), "bars_street": ((8.2, 3.2, 2.6), (5.6, 3.6, 1.0)), "bars_z": ((8.0, 7.6, 2.8), (6.0, 7.8, 1.6)),
}
LONG = {"fork_extended": 5.0}  # how much longer than the frame was drawn for a fork is


# ---------------------------------------------------------------- where everything goes

def places(f):
    """{slot: [(variant, x, y, z, turned over, turned about, tilt)]}, as custom_dims.places has them for cars. A motorcycle's parts go in
    the slots a car's do that come nearest (see FrameKind.java): its fork's the front suspension, its tank bag the roof rack."""
    whole = [(f.id, 0, 0, 0, False, False, 0)]
    gy, gz = f.gear
    out = {k: whole for k in ("frame", "rear_suspension", "kickstand", "roll_cage", "fuel_tank", "seats", "rear_body", "skirts", "roof_extra", "spoiler", "exhaust",
                              "drivetrain", "pegs", "underglow", "front_end_fixed")}
    if f.hard:
        del out["rear_suspension"]
    fork = lambda v, h, off=0.0: [(v, 0, *f.on_fork(h, off), False, False, f.rake)]
    out["front_suspension"] = out["fenders"] = [(f.id, 0, f.rf, f.a, False, False, f.rake)]
    out["steering"] = fork("", f.neck)
    out["steering_wheel"] = fork("", f.neck + CLAMP)
    out["dashboard"] = fork("", f.neck + CLAMP)
    out["headlights"] = out["front_end"] = [("", 0, *f.face, False, False, 0)]
    out["engine"] = [("", 0, gy, gz, False, False, 0)]  # its back
    out["transmission"] = [("", 0, gy, gz, False, False, 0)]
    out["radiator"] = [("", 0, gy + 8.4, f.down - 0.6 if f.style != "sport" else gz - 7.4, False, False, 0)]
    out["battery"] = [("", 0, f.pivot[0] + 1.6, gz + (2.0 if f.id != "mini_bike_frame" else 1.4), False, False, 0)]
    out["nitrous"] = [("", -3.0, f.pivot[0] + 1.8, f.pivot[1] + 0.8, False, False, 0)]
    out["fuel_pump"] = [("", -1.2, f.spine_at(f.spine[1] - 1.6) - 0.8, f.spine[1] - 1.6, False, False, 0)]
    out["brakes_fl"] = [(f.front.id, 0, f.rf, f.a, False, False, f.rake)]
    out["brakes_rl"] = [(f.rear.id, 0, f.rr, f.b, False, False, 0)]
    out["differential"] = [(f.rear.id, 0, f.rr, f.b, False, False, 0)]
    for name, w, z in (("fl", f.front, f.a), ("rl", f.rear, f.b)):
        out["rim_" + name] = out["tire_" + name] = [(w.id, 0, w.r, z, False, False, 0)]
    _, _, y, z, *_ = out["steering_wheel"][0]
    for bars, (grip, foot) in BARS.items():  # where mirrors go depends on them: on their stalks, and on the ends of the bars
        for k, (mx, my, mz) in (("mirrors_" + bars, foot), ("mirrors_end_" + bars, (grip[0] + 1.8, grip[1], grip[2]))):
            out[k] = [("", q * mx, y + my * f.cos - mz * f.sin, z + my * f.sin + mz * f.cos, q < 0, False, 0) for q in (-1, 1)]
    return out
