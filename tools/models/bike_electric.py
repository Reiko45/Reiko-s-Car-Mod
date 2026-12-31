"""An electric motorcycle's battery, built up by hand: cases that sit on the backbone where the gas tank would be, how the modules that go in
them lie, and what keeps those cool.

A case is made along the backbone it's bolted to, as a tank is: y up from the middle of that and z back from where it starts, 0 being the
front of the case. It's as long as the modules are, not as the frame is, so a frame with a short backbone only takes a short one. Modules, coolers
and charge ports are the same ones cars have (custom_electric.py); here's how they look on a motorcycle. BikePack.java has the same sums."""
import contextlib
import math

import numpy as np

import custom_electric as V
import mats as M
import parts as P
from bike_body import BLACK, HIDE, IRON, shell
from custom_electric import BLUE, DARK, GREY, HV, MD, MH, MW, RED, TRAY, WHITE
from custom_frames import coated
from custom_mech import ALU, cable, fins

LOW = 0.55  # how far over the backbone's middle the floor of a case is
PITCH = MH + 0.12  # from one module to the next, stood on their ends
# Each case: how long it is, and where the modules in it go: how each lies, and where the middle of its foot is.
LONG = {"pack_bike_two": MD + 0.9, "pack_bike_four": PITCH * 4 + 0.6, "pack_bike_six": PITCH * 4 + 0.6}
UP = [("up", 0.0, LOW + 0.1 + MW / 2, 0.36 + i * PITCH, False) for i in range(4)]
SIDE = [("side", q * 0.78, LOW - 0.35 - MW / 2, 1.5 + MD / 2, q < 0) for q in (1, -1)]
MODULES = {"pack_bike_two": [("one", 0.0, LOW + 0.1 + i * (MH + 0.08), 0.45 + MD / 2, False) for i in range(2)], "pack_bike_four": UP, "pack_bike_six": UP + SIDE}
TOP = {"pack_bike_two": LOW + 0.1 + 2 * (MH + 0.08), "pack_bike_four": LOW + 0.1 + MW, "pack_bike_six": LOW + 0.1 + MW}  # where the lid starts
LID = 0.55  # how thick that is: whatever minds the modules is on it

RIM = M.flat((52, 54, 60), 0.06)


@contextlib.contextmanager
def laid(m, way):
    """What's built with this is laid on its side, its foot to the left; or stood on its end, facing forward."""
    was = m.place
    R = np.array([[0, 1, 0], [-1, 0, 0], [0, 0, 1]] if way == "side" else [[0, 0, 1], [1, 0, 0], [0, 1, 0]], float)
    R0, a0, t0 = was if was is not None else (np.eye(3), np.zeros(3), np.zeros(3))
    m.place = (R0 @ R, np.zeros(3), t0 - R0 @ a0)
    try:
        yield
    finally:
        m.place = was


def module(fn):
    """One of a car's modules, as it is and as it lies on a motorcycle."""
    def f(m, way=None):
        if way is None:
            fn(m)
        else:
            with laid(m, way):
                fn(m)
    return f


# ---------------------------------------------------------------- the cases

def case(m, id):
    L, wide, top = LONG[id], 2.3 if id != "pack_bike_two" else 2.02, TOP[id]
    m.box("trim", -wide, LOW - 0.25, 0.1, wide, LOW, L - 0.1, {"*": TRAY, "up": M.on(BLACK, M.slats((44, 45, 50), (30, 31, 34), 0.9, 0.4))}, name="bike_case_floor")
    # Its two ends hold it all together; in between it's open, so what's in it can be seen, but for a bar along each side.
    for z0, z1 in ((0.0, 0.26), (L - 0.26, L)):
        m.box("trim", -wide, LOW - 0.1, z0, wide, top + 0.05, z1, {"*": RIM, "north": M.on(RIM, M.slats((66, 68, 75), (42, 44, 49), 0.8, 0.36)), "south": M.on(RIM, M.slats((66, 68, 75), (42, 44, 49), 0.8, 0.36))}, name="bike_case_end")
    for q in (-1, 1):
        m.box("trim", q * wide - 0.14, LOW - 0.3, 0.05, q * wide + 0.14, LOW + 0.45, L - 0.05, TRAY, name="bike_case_rail")
        for z in (0.5, L - 0.5):
            m.rod("trim", (q * (wide + 0.05), LOW + 0.2, z), (q * (wide + 0.2), LOW + 0.2, z), 0.2, M.steel, "bike_case_bolt")
            m.box("trim", q * 0.75 - 0.25, -0.75, z - 0.3, q * 0.75 + 0.25, LOW - 0.2, z + 0.3, IRON, name="bike_case_clamp", share="caseclamp")
    # The lid's painted, and as near the shape of a gas tank as it'll go: a hump in front, coming down to the seat.
    y = top
    w = wide + 0.25
    a, b, c = LID, 0.42, 0.3
    shell(m, "body", [(-0.35, [(w - 0.75, y - 0.55), (w - 0.5, y - 0.1), (w - 0.95, y + a * 0.7), (0, y + a * 0.8)]), (0.5, [(w, y - 0.75), (w + 0.05, y - 0.1), (w - 0.6, y + a), (0, y + a + 0.06)]),
                      (L * 0.62, [(w, y - 0.7), (w + 0.05, y - 0.15), (w - 0.6, y + b + 0.13), (0, y + a + 0.06)]), (L + 0.3, [(w - 0.55, y - 0.95), (w - 0.5, y - 0.5), (w - 1.0, y + c - 0.2), (0, y + c - 0.05)])], closed=True, name="bike_case_lid")
    for q in (-1, 1):  # what holds that down
        for z in (1.1, L - 1.1):
            m.box("trim", q * (w + 0.1) - 0.14, y - 0.95, z - 0.28, q * (w + 0.1) + 0.14, y - 0.1, z + 0.28, M.steel, name="bike_case_latch", share="caselatch")
    # The two fat cables, down to what's driven with them.
    for q in (-1, 1):
        cable(m, [(q * 0.95, LOW + 0.5, L - 0.05), (q * 0.95, LOW + 0.45, L + 0.4), (q * 0.9, LOW - 0.9, L + 0.35), (q * 0.8, LOW - 2.3, L - 0.3)], 0.2)


def pack_bike_two(m):
    case(m, "pack_bike_two")


def pack_bike_four(m):
    case(m, "pack_bike_four")


def pack_bike_six(m):
    """The same as the last, and a cradle each side of the backbone under it."""
    case(m, "pack_bike_six")
    y0, y1 = SIDE[0][2] - MW / 2, SIDE[0][2] + MW / 2
    z0, z1 = SIDE[0][3] - MD / 2, SIDE[0][3] + MD / 2
    for q in (-1, 1):
        a, b = sorted((q * 0.55, q * 0.78))
        m.box("trim", a, y0, z0, b, y1 + 0.2, z1, TRAY, name="bike_cradle")
        a, b = sorted((q * 0.55, q * 2.5))
        m.box("trim", a, y0 - 0.2, z0 - 0.1, b, y0, z1 + 0.1, TRAY, name="bike_cradle")
        for z in (z0 - 0.2, z1):
            m.box("trim", a, y0 - 0.2, z, b, y0 + 0.7, z + 0.2, RIM, name="bike_cradle_end")
            m.box("trim", q * 2.3 - 0.2, y0 - 0.1, z, q * 2.3 + 0.2, LOW, z + 0.2, RIM, name="bike_cradle_strap")


# ---------------------------------------------------------------- what keeps it cool: hung under the backbone, ahead of whatever's there. Zero is the backbone's middle, and the back of it

def hung(m, w, h, d, mat):
    """The box each of them comes in, and what that's hung by."""
    m.box("trim", -w, -0.75 - h, -d, w, -0.75, 0, mat, name="bike_cooler")
    for q in (-1, 1):
        m.box("trim", q * 0.7 - 0.18, -0.8, -d * 0.7, q * 0.7 + 0.18, 0.2, -d * 0.3, IRON, name="bike_cooler_strap", share="bcstrap")


def fan(m):
    hung(m, 1.9, 1.75, 0.9, BLACK)
    for x in (-0.94, 0.94):
        P.roundel(m, "trim", (x, -1.62, -0.93), 2, -1, 0.72, M.on(GREY, M.slats((40, 41, 45), (112, 116, 124), 0.35, 0.18)), "pack_fan", "bikepackfan")


def plate(m):
    hung(m, 1.9, 1.9, 0.6, {"*": ALU, "north": M.on(ALU, M.slats((150, 154, 162), (84, 88, 96), 0.4, 0.2))})
    for x, c in ((-1.5, BLUE), (1.5, RED)):
        cable(m, [(x, -1.0, -0.1), (x, -0.6, 0.5), (x * 1.1, 0.4, 0.75)], 0.22, c)


def chiller(m):
    hung(m, 2.0, 2.0, 0.75, {"*": ALU, "north": M.on(ALU, M.slats((120, 124, 132), (62, 64, 70), 0.4, 0.2, vertical=True))})
    P.tube(m, "trim", (-1.2, -2.35, -1.2), (1.0, -2.35, -1.2), 0.55, BLACK, 10, "compressor", "bpchl")
    for x, c in ((-1.6, BLUE), (1.6, RED)):
        cable(m, [(x, -1.0, -0.1), (x, -0.6, 0.5), (x * 1.05, 0.4, 0.75)], 0.22, c)
    m.box("trim", 0.5, -1.5, -0.86, 1.7, -0.95, -0.72, M.on(WHITE, M.letters("AC", (40, 100, 190))), name="chiller_label")


COOLERS = {"cooler_fan": fan, "cooler_plate": plate, "cooler_chiller": chiller}


# ---------------------------------------------------------------- where it all goes

def start(f, id):
    """How far along frame f's backbone the front of a case is."""
    return 0.95 + max(0.0, f.tank - LONG[id]) * 0.35


def on_backbone(f, model, x, y, s, turned):
    """(variant, x, y, z, turned over, turned about, tilt) of what's y over frame f's backbone and s along that."""
    t = math.radians(f.pitch)
    return model, x, f.back[0] + y * math.cos(t) - s * math.sin(t), f.back[1] + y * math.sin(t) + s * math.cos(t), False, turned, f.pitch


def pieces(f, parts):
    """The same as `pieces` in bike_bits.py, for what's got to do with a case that's among `parts`: only for a look at it."""
    out = []
    id = next((p for p in parts if p in LONG), None)
    if id is not None:
        s = start(f, id)
        out.append((id, *on_backbone(f, "one", 0, 0, s, False)))
        for p, (model, x, y, z, turned) in zip([p for p in parts if p.startswith("module_")], MODULES[id]):
            out.append((p, *on_backbone(f, model, x, y, s + z, turned)))
        for p in parts:
            if p.startswith("bms_"):
                out.append((p, *on_backbone(f, "one", 0, TOP[id] + LID, s + LONG[id] * 0.5, False)))
            elif p.startswith("cooler_"):
                out.append((p, *on_backbone(f, "bike", 0, 0, s + 0.55, False)))
    for p in parts:
        if p.startswith("port_"):
            out.append((p, *port(f)))
    return out


def port(f):
    return "bike", 2.75, f.pivot[0] + 2.4, f.pivot[1] - 0.6, False, True, 0


PARTS = {id: ("one", fn) for id, fn in (("pack_bike_two", pack_bike_two), ("pack_bike_four", pack_bike_four), ("pack_bike_six", pack_bike_six))}
PARTS |= {id: ("module", module(fn)) for id, (_, fn) in V.PARTS.items() if id.startswith("module_")}
PARTS |= {id: ("onbike", lambda m, bike=None, car=V.PARTS[id][1], fn=fn: car(m) if bike is None else fn(m)) for id, fn in COOLERS.items()}
PARTS |= {id: ("onbike", fn) for id, (_, fn) in V.PARTS.items() if id.startswith("port_")}
