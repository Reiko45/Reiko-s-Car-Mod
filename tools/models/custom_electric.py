"""Custom cars' electrics: battery cases and the modules that go in them, what looks after those, charge ports, the motors and packs that
make a hybrid, range extenders, solar panels; and what an electric motor's built from on an Engine Stand.

A battery case lies on the floor either side of the tunnel, in two trays with a bridge between them. Its zero's the middle of the floor
under the front seats, as a sealed pack's is, and CASES says where in it each module goes. A charge port's zero is on the panel it's let
into, and it faces left. What goes in a motor is made once for each housing (MOTORS), about the housing's zero, as an engine's parts are."""
import math

import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_bits import feet
from custom_mech import ALU, HV, IRON, cable, coated, fins

BLACK = M.flat((38, 39, 43), 0.06)
DARK = M.flat((26, 27, 30), 0.05)
GREY = M.flat((96, 100, 108), 0.06)
WHITE = M.flat((226, 229, 233), 0.04)
TRAY = M.flat((70, 74, 82), 0.06)
COPPER = M.brushed((204, 118, 66))
WIRE_COPPER = M.on(M.brushed((198, 108, 56), 0.05, edged=False), M.slats((216, 130, 74), (140, 66, 30), 0.5, 0.22))
RED = M.flat((200, 40, 36), 0.04)
GREEN = M.flat((58, 158, 96), 0.05)
BLUE = M.flat((44, 104, 176), 0.05)
LIT = M.flat((150, 232, 255), 0.0, edged=False)

# ---------------------------------------------------------------- battery cases

MW, MH, MD = 3.6, 1.6, 4.2  # a module
IN = 2.5  # how far from the middle the trays start: past the tunnel
CASES = {"pack_tray": (1, 2), "pack_skateboard": (2, 2), "pack_floor": (2, 3)}  # modules across each tray, and along it


def case_size(id):
    """How wide each tray is, and how deep."""
    a, b = CASES[id]
    return a * (MW + 0.2) + 0.5, b * (MD + 0.3) + 0.5


def modules(id):
    """Where each module's foot is, from the case's zero: the left tray's from the front, then the right's."""
    a, b = CASES[id]
    w, d = case_size(id)
    return [(q * (IN + 0.35 + (i + 0.5) * (MW + 0.2)), 0.3, -d / 2 + 0.4 + (k + 0.5) * (MD + 0.3)) for k in range(b) for q in (-1, 1) for i in range(a)]


def case(m, id):
    w, d = case_size(id)
    a, b = CASES[id]
    for q in (-1, 1):
        x0, x1 = sorted((q * IN, q * (IN + w)))
        m.box("trim", x0, 0, -d / 2, x1, 0.3, d / 2, {"*": TRAY, "up": M.on(BLACK, M.slats((44, 45, 50), (30, 31, 34), 0.9, 0.4))}, name="case_floor", split=16)
        for z in (-d / 2, d / 2 - 0.25):
            m.box("trim", x0, 0.3, z, x1, 1.1, z + 0.25, TRAY, name="case_rim", split=16)
        for x in (x0, x1 - 0.25):
            m.box("trim", x, 0.3, -d / 2 + 0.25, x + 0.25, 1.1, d / 2 - 0.25, TRAY, name="case_rim")
        for z in (-d / 2 + 0.9, d / 2 - 0.9):
            m.box("trim", q * (IN + w) - 0.45, 0, z - 0.45, q * (IN + w) + 0.45, 0.35, z + 0.45, M.steel, name="case_foot", share="casefoot")
        # the bars that join them all up, along the inner edge
        m.box("trim", q * IN - 0.18, 1.1, -d / 2 + 0.5, q * IN + 0.18, 1.35, d / 2 - 0.5, HV, name="busbar")
    # over the tunnel, at the back
    m.box("trim", -IN - 0.2, 2.25, d / 2 - 2.8, IN + 0.2, 2.75, d / 2, {"*": TRAY, "up": M.on(TRAY, M.slats((84, 88, 96), (62, 66, 74), 1.1, 0.5))}, name="case_bridge")
    for q in (-1, 1):
        m.box("trim", q * IN - 0.25, 0.9, d / 2 - 2.6, q * IN + 0.25, 2.3, d / 2 - 0.2, TRAY, name="case_bridge")
        cable(m, [(q * 1.6, 2.9, d / 2 - 2.5), (q * IN, 2.7, d / 2 - 3.2), (q * IN, 1.3, d / 2 - 3.4)], 0.2)


def pack_tray(m):
    case(m, "pack_tray")


def pack_skateboard(m):
    case(m, "pack_skateboard")


def pack_floor(m):
    case(m, "pack_floor")
    w, d = case_size("pack_floor")
    m.box("trim", -IN, 2.3, -d / 2, IN, 2.65, -d / 2 + 0.8, TRAY, name="case_strap")
    for q in (-1, 1):
        m.box("trim", q * IN - 0.2, 0.8, -d / 2 + 0.05, q * IN + 0.2, 2.4, -d / 2 + 0.75, TRAY, name="case_strap")


# ---------------------------------------------------------------- modules: zero is the middle of the foot

def brick(m, mat, x=MW / 2, z=MD / 2, y0=0.0, y1=MH, name="module"):
    m.box("trim", -x, y0, -z, x, y1, z, mat, name=name)


def terminals(m, y=MH, z=1.6, c=COPPER):
    for q, tip in ((-1, RED), (1, BLACK)):
        m.box("trim", q * 1.1 - 0.32, y, z - 0.32, q * 1.1 + 0.32, y + 0.22, z + 0.32, tip, name="terminal")
        m.box("trim", q * 1.1 - 0.14, y + 0.2, z - 0.14, q * 1.1 + 0.14, y + 0.36, z + 0.14, c, name="terminal_stud", share="modstud")


def module_lead(m):
    """Three car batteries' worth, in a black box with caps to top it up by."""
    caps = M.dots((232, 196, 44), [((i + 0.5) / 3, (k + 0.5) / 4) for i in range(3) for k in range(4)], 0.34)
    brick(m, {"*": M.on(BLACK, M.slats((44, 45, 50), (28, 29, 32), 1.2, 0.5, vertical=True)), "up": M.on(M.flat((52, 54, 60), 0.05), caps)})
    m.box("trim", -1.0, MH, -0.14, 1.0, MH + 0.22, 0.14, M.flat((132, 136, 142), 0.08), name="lead_strap")
    terminals(m, c=M.steel)


def module_nickel(m):
    """Rows of fat green cells, end to end, strapped together."""
    for i in range(4):
        x = (i - 1.5) * 0.88
        P.tube(m, "trim", (x, 0.5, -MD / 2 + 0.1), (x, 0.5, MD / 2 - 0.1), 0.42, GREEN, 8, "cell", "nicell")
        if i < 3:
            P.tube(m, "trim", (x + 0.44, 1.14, -MD / 2 + 0.1), (x + 0.44, 1.14, MD / 2 - 0.1), 0.42, GREEN, 8, "cell", "nicell")
    for z in (-1.2, 0.0, 1.2):
        m.box("trim", -MW / 2, 0, z - 0.16, MW / 2, 0.3, z + 0.16, M.steel, name="cell_strap")
        m.box("trim", -MW / 2 + 0.5, 1.45, z - 0.16, MW / 2 - 0.5, 1.62, z + 0.16, M.steel, name="cell_strap")
    for z in (-MD / 2, MD / 2 - 0.16):
        m.box("trim", -MW / 2, 0, z, MW / 2, 1.6, z + 0.16, GREY, name="cell_end")


def module_iron(m):
    """Four blue bricks, and copper bars across them."""
    for i in range(4):
        z = -MD / 2 + (i + 0.5) * MD / 4
        m.box("trim", -MW / 2, 0, z - MD / 8 + 0.05, MW / 2, 1.42, z + MD / 8 - 0.05, BLUE, name="brick_cell", share="lfp")
        for q in (-1, 1):
            m.box("trim", q * 1.15 - 0.3, 1.42, z - 0.3, q * 1.15 + 0.3, 1.56, z + 0.3, COPPER, name="brick_tab", share="lfptab")
    for q, zs in ((-1, (-1.05, 1.05)), (1, (0.0,))):
        for z in zs:
            m.box("trim", q * 1.15 - 0.2, 1.5, z - 0.75, q * 1.15 + 0.2, 1.64, z + 0.75, COPPER, name="brick_bar")


def cells(c, nx, nz):
    return M.dots(c, [((i + 0.5) / nx, (k + 0.5) / nz) for i in range(nx) for k in range(nz)], 0.27)


def module_lithium(m):
    """Little round cells, end up, a lot of them."""
    teal = M.flat((30, 104, 112), 0.05)
    brick(m, {"*": M.on(teal, M.slats((58, 138, 146), (24, 84, 92), 0.6, 0.3, vertical=True)), "up": M.on(M.flat((34, 44, 50), 0.04), cells((206, 212, 218), 5, 6))}, y0=0.12, y1=1.4)
    for y0, y1 in ((0.0, 0.22), (1.3, 1.5)):
        for z in (-MD / 2 - 0.02, MD / 2 - 0.2):
            m.box("trim", -MW / 2 - 0.05, y0, z, MW / 2 + 0.05, y1, z + 0.22, BLACK, name="module_frame")
        for x in (-MW / 2 - 0.05, MW / 2 - 0.12):
            m.box("trim", x, y0, -MD / 2, x + 0.17, y1, MD / 2, BLACK, name="module_frame")
    m.box("trim", -0.6, 1.4, -0.35, 0.6, 1.56, 0.35, {"*": HV, "up": M.on(HV, M.letters("HV", (30, 30, 32)))}, name="module_label")


def module_race(m):
    """Silver pouches between cooling plates, bolted end to end."""
    n = 8
    for i in range(n):
        z = -MD / 2 + 0.35 + (i + 0.5) * (MD - 0.7) / n
        m.box("trim", -MW / 2 + 0.15, 0.1, z - 0.15, MW / 2 - 0.15, 1.45, z + 0.15, M.brushed((204, 208, 214)), name="pouch", share="pouch")
    for z in (-MD / 2, MD / 2 - 0.32):
        m.box("trim", -MW / 2, 0, z, MW / 2, 1.55, z + 0.32, {"*": RED, "north": M.on(RED, M.letters("RACE", (240, 240, 240))), "south": M.on(RED, M.letters("RACE", (240, 240, 240)))}, name="pouch_end")
    for q in (-1, 1):
        m.rod("trim", (q * 1.45, 1.3, -MD / 2 + 0.2), (q * 1.45, 1.3, MD / 2 - 0.2), 0.12, M.gold, "pouch_rod")


def module_solid(m):
    """White and sealed, with a violet line round it."""
    brick(m, WHITE, y0=0.0, y1=0.62)
    brick(m, M.flat((150, 92, 226), 0.0, edged=False), MW / 2 - 0.12, MD / 2 - 0.12, 0.62, 0.84, name="solid_line")
    brick(m, {"*": WHITE, "up": M.on(WHITE, M.slats((214, 218, 224), (232, 235, 239), 1.4, 0.7))}, y0=0.84, y1=1.5)
    m.box("trim", -0.7, 1.5, -0.7, 0.7, 1.6, 0.7, M.flat((176, 126, 240), 0.0), name="solid_mark")


# ---------------------------------------------------------------- managers: zero is the middle of the case's bridge, on top

def bms_basic(m):
    m.box("trim", -1.7, 0, -1.0, 1.7, 0.3, 1.0, M.flat((30, 96, 58), 0.05), name="bms_board")
    for x, w in ((-1.0, 0.45), (0.1, 0.35), (1.0, 0.3)):
        m.box("trim", x - w, 0.3, -0.4, x + w, 0.55, 0.4, DARK, name="bms_chip")
    m.box("trim", -1.5, 0.3, 0.6, 1.5, 0.6, 0.9, WHITE, name="bms_plug")


def manager(m, c, lamp, n):
    m.box("trim", -1.9, 0, -1.1, 1.9, 0.85, 1.1, {"*": c, "up": M.on(c, fins((150, 154, 162)))}, name="bms_box")
    for i in range(n):
        x = (i - (n - 1) / 2) * 3.0 / n
        m.box("lights", x - 0.14, 0.45, 1.08, x + 0.14, 0.68, 1.18, lamp, name="bms_lamp")
    for x in (-1.2, 1.2):
        m.box("trim", x - 0.4, 0.1, -1.4, x + 0.4, 0.5, -1.05, BLACK, name="bms_plug")


def bms_smart(m):
    manager(m, ALU, M.flat((96, 232, 130), 0.0, edged=False), 4)


def bms_race(m):
    manager(m, coated((168, 32, 34), 0.05), M.flat((255, 188, 60), 0.0, edged=False), 6)


# ---------------------------------------------------------------- what keeps it cool: zero is the middle of the back of its foot, at the front edge of the right tray

def cooler_fan(m):
    m.box("trim", -2.0, 0, -1.1, 2.0, 1.7, 0, BLACK, name="fan_box")
    for x in (-1.0, 1.0):
        P.roundel(m, "trim", (x, 0.85, -1.12), 2, -1, 0.72, M.on(GREY, M.slats((40, 41, 45), (112, 116, 124), 0.35, 0.18)), "pack_fan", "packfan")


def cooler_plate(m):
    m.box("trim", -2.6, 0, -0.9, 2.6, 0.6, 0, ALU, name="cold_plate")
    for x in (-1.7, 1.7):
        P.tube(m, "trim", (x, 0.3, -1.6), (x, 0.3, -0.8), 0.3, BLUE if x < 0 else RED, 8, "coolant_pipe", "pcp" if x < 0 else "pcr")


def cooler_chiller(m):
    m.box("trim", -2.6, 0, -1.7, 2.6, 1.8, 0, {"*": ALU, "north": M.on(ALU, M.slats((120, 124, 132), (62, 64, 70), 0.4, 0.2, vertical=True))}, name="chiller_core")
    P.tube(m, "trim", (-1.6, 1.3, -2.4), (0.6, 1.3, -2.4), 0.7, BLACK, 10, "compressor", "pchl")
    for x, c in ((1.4, BLUE), (2.0, RED)):
        cable(m, [(x, 1.7, -1.0), (x, 2.2, -0.4), (x + 0.2, 1.6, 0.3)], 0.2, c)
    m.box("trim", 0.9, 0.9, -1.85, 2.2, 1.5, -1.65, M.on(WHITE, M.letters("AC", (40, 100, 190))), name="chiller_label")


# ---------------------------------------------------------------- charge ports: zero's on the panel, and it faces left

def back(m, bike):
    """What holds a port to what it's let into: a motorcycle hasn't as much behind it."""
    m.box("trim", 0.3, -0.7, -0.6, 1.5 if bike else 2.6, 0.9, 0.6, BLACK, name="port_back")
    if not bike:
        m.box("trim", 2.2, -0.3, -0.35, 4.4, 0.4, 0.35, GREY, name="port_bracket")


def socket(m, r, rim, pins, fast, bike=None):
    """A round hole with a rim, and pins in it; and under that, a pair of fat ones. Behind it, what holds it to the car."""
    h = 1.0 if fast else 0.0
    P.tube(m, "trim", (0.3, h * 0.55, 0), (-0.22, h * 0.55, 0), r, rim, 12, "port_rim", "portrim%s" % r)
    P.roundel(m, "trim", (-0.24, h * 0.55, 0), 0, -1, r - 0.22, M.on(DARK, M.dots((206, 176, 98), pins, 0.13)), "port_face", "portface%s" % r)
    if fast:
        m.box("trim", -0.22, -1.35, -0.95, 0.3, -0.3, 0.95, rim, name="port_dc")
        m.box("trim", -0.26, -1.18, -0.78, -0.2, -0.47, 0.78, M.on(DARK, M.dots((214, 186, 108), [(0.27, 0.5), (0.73, 0.5)], 0.2)), name="port_dc_face")
    back(m, bike)


SEVEN = [(0.36, 0.3), (0.64, 0.3), (0.24, 0.52), (0.5, 0.54), (0.76, 0.52), (0.36, 0.75), (0.64, 0.75)]


def port_home(m, bike=None):
    socket(m, 1.0, M.steel, SEVEN, False, bike)
    m.box("trim", -0.28, -0.8, -1.35, 0.0, 0.8, -1.05, GREY, name="port_hinge")
    m.box("trim", -0.2, -1.05, -3.3, -0.04, 1.05, -1.3, M.flat((210, 213, 218), 0.05), name="port_door")


def port_fast(m, bike=None):
    socket(m, 1.05, BLACK, SEVEN, True, bike)
    m.box("trim", -0.28, -1.0, -1.4, 0.0, 1.2, -1.1, GREY, name="port_hinge")
    m.box("trim", -0.2, -1.45, -3.7, -0.04, 1.7, -1.35, BLACK, name="port_door")


RING = 1.25  # the ring of light's middle, round the port: HomeChargerRenderer draws it


def port_ring(m, bike=None):
    P.tube(m, "trim", (0.3, 0.1, 0), (-0.14, 0.1, 0), RING + 0.32, BLACK, 16, "port_bezel", "portbez")
    P.tube(m, "trim", (0.3, 0.1, 0), (-0.2, 0.1, 0), RING + 0.13, M.flat((186, 196, 206), 0.02), 16, "port_ring", "portring")
    P.tube(m, "trim", (0.3, 0.1, 0), (-0.24, 0.1, 0), RING - 0.13, BLACK, 16, "port_bezel", "portbez2")
    P.roundel(m, "trim", (-0.27, 0.5, 0), 0, -1, 0.62, M.on(DARK, M.dots((206, 176, 98), SEVEN, 0.1)), "port_face", "portface_ring")
    m.box("trim", -0.3, -0.78, -0.62, -0.22, -0.26, 0.62, M.on(DARK, M.dots((214, 186, 108), [(0.27, 0.5), (0.73, 0.5)], 0.2)), name="port_dc_face")
    back(m, bike)


# ---------------------------------------------------------------- what makes a hybrid

def alternator_hybrid(m):
    """An alternator twice the size, with orange cables. Its zero's an alternator's."""
    P.tube(m, "trim", (0, 0, -1.2), (0, 0, 1.5), 1.35, M.on(M.brushed((172, 176, 184)), fins((172, 176, 184), size=0.5)), 12, "alternator", "althyb")
    P.tube(m, "trim", (0, 0, -1.7), (0, 0, -1.2), 0.75, M.brushed((120, 123, 130)), 8, "pulley", "althybp")
    m.box("trim", -2.0, -0.6, -0.4, -0.9, 0.3, 0.4, M.iron, name="bracket")
    m.box("trim", -0.8, 1.1, -0.5, 0.8, 1.9, 1.1, {"*": ALU, "up": M.on(ALU, M.letters("48V", (40, 100, 190)))}, name="starter_box")
    for x in (-0.4, 0.4):
        cable(m, [(x, 1.6, 1.0), (x + 0.2, 1.8, 1.8), (x + 0.6, 0.8, 2.3)], 0.16)


def assist_flywheel(m):
    """A disc between the engine and the gearbox. Zero is the engine's back, at its foot."""
    P.tube(m, "trim", (0, 2.75, 0.15), (0, 2.75, 1.75), 3.25, M.on(ALU, M.slats((150, 154, 162), (192, 196, 204), 0.4, 0.2)), 16, "assist_motor", "assistfly")
    P.tube(m, "trim", (0, 2.75, 0.6), (0, 2.75, 1.3), 3.45, M.on(COPPER, M.slats((214, 128, 74), (150, 74, 36), 0.5, 0.25, vertical=True)), 16, "assist_coils", "assistfly2")
    m.box("trim", 1.8, 5.0, 0.3, 3.8, 6.2, 1.6, ALU, name="assist_box")
    for z in (0.5, 0.95, 1.4):
        cable(m, [(3.6, 5.6, z), (4.4, 5.4, z), (4.6, 3.6, z)], 0.17)


def assist_axle(m):
    """Two motors on one shaft, either side of whatever's in the middle. Zero is the middle of the axle."""
    m.rod("trim", (-8.4, 0, 0), (8.4, 0, 0), 0.4, M.steel, "assist_shaft", square=False)
    for q in (-1, 1):
        P.tube(m, "trim", (q * 3.4, 0, 0), (q * 6.4, 0, 0), 1.75, M.on(ALU, M.slats((150, 154, 162), (192, 196, 204), 0.5, 0.25)), 12, "assist_motor", "assistax")
        for x in (3.2, 6.4):
            P.tube(m, "trim", (q * x, 0, 0), (q * (x + 0.25), 0, 0), 1.95, GREY, 12, "assist_end", "assistax%s" % x)
        m.box("trim", q * 4.9 - 1.1, 1.3, -1.0, q * 4.9 + 1.1, 2.3, 1.0, {"*": BLACK, "up": M.on(BLACK, M.letters("4WD", (96, 220, 150)))}, name="assist_box")
        cable(m, [(q * 4.0, 1.9, 0.8), (q * 3.0, 1.6, 1.8), (q * 1.4, 0.6, 2.4), (0, 0.4, 2.5)], 0.2)


def assist_hubs(m):
    """Behind the wheel, and mostly in it. Zero is the wheel's middle, and out is left."""
    P.tube(m, "trim", (0.7, 0, 0), (2.3, 0, 0), 2.7, M.on(ALU, M.slats((148, 152, 160), (190, 194, 202), 0.4, 0.2)), 14, "hub_motor", "hubm")
    P.tube(m, "trim", (2.3, 0, 0), (2.6, 0, 0), 2.1, COPPER, 14, "hub_motor", "hubm2")
    m.box("trim", 1.2, 2.2, -0.9, 2.4, 3.2, 0.9, BLACK, name="hub_box")
    cable(m, [(2.2, 2.9, 0.0), (3.4, 3.0, 0.3), (4.2, 1.6, 0.6)], 0.2)


# hybrids' packs: zero is a battery pack's; the small ones are on the right, under the passenger

def strapped(m, h, d, mat, top, q=1, w=7.0):
    x0, x1 = sorted((q * IN, q * (IN + w)))
    m.box("trim", x0, 0, -d / 2, x1, h, d / 2, {"*": mat, "up": top}, name="hybrid_pack", split=16)
    for z in (-d / 2 + 0.6, d / 2 - 0.6):
        m.box("trim", x0 - 0.12, 0, z - 0.25, x1 + 0.12, h + 0.12, z + 0.25, M.steel, name="hybrid_strap")
    m.box("trim", (x0 + x1) / 2 - 1.0, h, -0.6, (x0 + x1) / 2 + 1.0, h + 0.35, 0.6, {"*": HV, "up": M.on(HV, M.letters("HV", (30, 30, 32)))}, name="service_plug")


def hybrid_nickel(m):
    strapped(m, 1.7, 6.0, M.flat((92, 100, 96), 0.05), M.on(M.flat((104, 112, 108), 0.05), M.slats((116, 126, 120), (82, 90, 86), 1.2, 0.6)))


def hybrid_lithium(m):
    strapped(m, 1.5, 6.4, M.flat((40, 92, 104), 0.05), M.on(M.flat((48, 104, 116), 0.05), M.slats((58, 118, 130), (38, 88, 100), 1.4, 0.7, vertical=True)))


def hybrid_capacitor(m):
    m.box("trim", IN, 0, -2.6, IN + 6.4, 0.35, 2.6, GREY, name="cap_tray")
    for i in range(4):
        for k in range(3):
            x, z = IN + 0.9 + i * 1.55, (k - 1) * 1.6
            P.tube(m, "trim", (x, 0.3, z), (x, 1.75, z), 0.66, M.flat((34, 66, 150), 0.03), 10, "capacitor", "supercap")
            m.box("trim", x - 0.2, 1.75, z - 0.2, x + 0.2, 1.92, z + 0.2, M.steel, name="cap_stud", share="capstud")
    for k in range(3):
        m.box("trim", IN + 0.7, 1.86, (k - 1) * 1.6 - 0.13, IN + 5.8, 1.98, (k - 1) * 1.6 + 0.13, COPPER, name="cap_bar")


def hybrid_plugin(m):
    for q in (-1, 1):
        strapped(m, 1.75, 9.0, M.flat((58, 62, 70), 0.05), M.on(M.flat((78, 84, 94), 0.05), M.slats((90, 96, 106), (64, 70, 80), 1.4, 0.7)), q, 7.2)
    m.box("trim", -IN - 0.1, 2.25, 2.4, IN + 0.1, 2.8, 4.2, M.flat((58, 62, 70), 0.05), name="hybrid_bridge")
    for q in (-1, 1):
        m.box("trim", q * IN - 0.2, 1.5, 2.6, q * IN + 0.2, 2.4, 4.0, M.flat((58, 62, 70), 0.05), name="hybrid_bridge")


# range extenders: zero is a fuel tank's

def generator_twin(m):
    """Two cylinders, a tank not much bigger than a lunch box, and a generator between them."""
    m.box("trim", -6.0, 0, -2.4, 6.0, 0.4, 2.4, IRON, name="generator_tray", split=16)
    m.box("trim", -5.4, 0.4, -1.7, -1.8, 2.6, 1.7, M.flat((120, 124, 132), 0.08), name="generator_engine")
    for z in (-0.85, 0.85):
        m.box("trim", -5.1, 2.6, z - 0.65, -2.1, 3.7, z + 0.65, M.on(M.flat((150, 154, 162), 0.06), M.slats((160, 164, 172), (96, 100, 108), 0.4, 0.2)), name="generator_head")
    P.tube(m, "trim", (-1.8, 1.7, 0), (1.4, 1.7, 0), 1.45, M.on(ALU, fins((168, 171, 178), size=0.5)), 12, "generator", "gentwin")
    P.tube(m, "trim", (2.6, 1.6, -2.0), (2.6, 1.6, 2.0), 1.2, RED, 10, "generator_tank", "gentank")
    P.tube(m, "trim", (2.6, 2.7, 0.8), (2.6, 3.1, 0.8), 0.4, M.chrome, 8, "generator_cap", "gencap")
    m.box("trim", 4.3, 0.4, -1.4, 5.7, 2.6, 1.4, ALU, name="generator_box")
    cable(m, [(0.6, 3.0, 0.4), (2.4, 3.5, 0.0), (4.8, 2.5, 0.0)], 0.18)
    m.rod("trim", (-3.6, 1.0, 1.7), (-3.6, 0.6, 3.4), 0.36, IRON, "generator_pipe", square=False)


def generator_turbine(m):
    """A turbine the size of a bucket, and two tanks to feed it."""
    m.box("trim", -6.2, 0, -2.4, 6.2, 0.4, 2.4, IRON, name="generator_tray", split=16)
    P.lathe(m, "trim", (0, 2.0, 0), [(-2.6, 1.05), (-1.9, 1.5), (0.4, 1.5), (1.0, 1.1), (2.6, 0.85)], 12, M.brushed((178, 170, 160)), "turbine")
    P.roundel(m, "trim", (0, 2.0, -2.62), 2, -1, 0.95, M.on(DARK, M.slats((150, 154, 162), (30, 31, 35), 0.4, 0.2)), "turbine_face", "turbface")
    P.tube(m, "trim", (0, 2.0, 2.4), (0, 2.0, 3.6), 0.8, M.flat((112, 78, 62), 0.12), 10, "turbine_pipe", "turbpipe")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 4.2, 1.7, -2.1), (q * 4.2, 1.7, 2.1), 1.3, WHITE, 10, "generator_tank", "gentank2")
        m.rod("trim", (q * 3.2, 1.3, 1.0), (q * 1.2, 1.2, 1.2), 0.14, M.gold, "generator_line")
    m.box("trim", -1.3, 3.3, -1.4, 1.3, 4.0, 0.6, {"*": ALU, "up": M.on(ALU, M.letters("45", (206, 40, 36)))}, name="generator_box")
    cable(m, [(0.9, 3.8, 0.5), (1.8, 3.4, 1.4), (2.4, 0.8, 2.2)], 0.18)


# ---------------------------------------------------------------- the roof

def roofext_solar(m, s):
    """Two dark panels on rails, along the roof."""
    w, L = s.xr - 1.3, 5.4 if s.id in ("n", "c", "s") else 6.4
    glassy = M.on(M.flat((24, 38, 74), 0.03, edged=False), grid((24, 38, 74), (116, 132, 164), 1.45))
    feet(m, s, (-L + 1.6, L - 1.6), 0.45)
    for q in (-1, 1):
        m.box("trim", q * w * 0.72 - 0.2, 0.4, -L, q * w * 0.72 + 0.2, 0.95, L, M.steel, name="solar_rail")
    for z0, z1 in ((-L, -0.15), (0.15, L)):
        m.box("trim", -w, 0.9, z0, w, 1.3, z1, {"*": ALU, "up": glassy}, name="solar_panel", split=16)
    m.box("trim", w * 0.3, -0.4, L - 0.4, w * 0.3 + 0.9, 0.95, L + 0.5, BLACK, name="solar_box")


def grid(c, line, size):
    """Squares with thin bright lines between them."""
    def f(F, rgba):
        a, b = F.a, F.b
        on = (np.mod(a, size) < 0.14) | (np.mod(b, size) < 0.14)
        fine = (np.mod(b, size / 3) < 0.05) & ~on
        rgba[on, :3] = line
        rgba[fine, :3] = [min(255, v * 1.5) for v in c]
    return f


# ---------------------------------------------------------------- an electric motor, in pieces

class Motor:
    """A housing: its cans, each from z0 to z1, about a shaft y up and r round; where its inverter sits (y, half its width, z0, z1); and
    how far back the end that's bolted to the drive is."""

    def __init__(self, id, cans, y, r, box, end, c, colour=(150, 153, 160)):
        self.id, self.cans, self.y, self.r, self.box, self.end, self.c, self.colour = id, cans, y, r, box, end, c, colour


MOTORS = {m.id: m for m in (
    Motor("electric", ((-2.6, 2.4),), 2.6, 2.4, (5.0, 2.6, -2.8, 1.8), 3.1, ALU),
    Motor("electric_dual", ((-4.4, -0.6), (0.6, 4.0)), 2.6, 2.5, (5.1, 2.8, -4.4, 3.6), 4.7, ALU, (126, 130, 140)),
    Motor("electric_rig", ((-5.6, -2.3), (-1.7, 1.6), (2.2, 5.5)), 3.4, 2.7, (6.8, 2.6, -4.0, 4.0), 5.6, ALU),
)}
ALONE = Motor("one", ((-2.4, 2.4),), 2.6, 2.4, (0.0, 2.6, -2.3, 2.3), 3.1, ALU)


def housing(m, f):
    c = f.colour
    for i, (z0, z1) in enumerate(f.cans):
        P.tube(m, "trim", (0, f.y, z0), (0, f.y, z1), f.r, M.on(M.brushed(c, 0.06, edged=False), M.slats(tuple(min(255, v + 14) for v in c), tuple(v - 22 for v in c), 0.9, 0.3)), 14, "motor", "mh%s" % f.id, r0=f.r - 0.35)
        P.roundel(m, "trim", (0, f.y, z0 + 1.0), 2, -1, f.r - 0.3, DARK, "motor_inside", "mhi%s" % f.id)
        P.tube(m, "trim", (0, f.y, z1 - 0.3), (0, f.y, z1 + 0.35), f.r + 0.25, ALU, 14, "motor_end", "mhe%s" % f.id)
        P.tube(m, "trim", (0, f.y, z0 - 0.1), (0, f.y, z0 + 0.4), f.r + 0.2, ALU, 14, "motor_lip", "mhl%s" % f.id, r0=f.r - 0.35)
        for q in (-1, 1):
            m.box("trim", q * (f.r - 0.5) - 0.35, f.y - f.r - 0.1, z0 + 0.4, q * (f.r - 0.5) + 0.35, f.y - f.r + 1.0, z1 - 0.4, ALU, name="motor_foot")
    a, b = f.cans[0][0] + 0.6, f.cans[-1][1] - 0.4
    m.box("trim", -1.9, max(0.0, f.y - f.r - 0.6), a, 1.9, f.y - f.r + 0.1, b, IRON if f.id == "electric_rig" else ALU, name="motor_mount")
    m.box("trim", -2.6, f.y - 1.8, f.cans[-1][1] + 0.1, 2.6, f.y + 2.4, f.end - 0.05, ALU, name="bell_housing")
    if f.id == "electric_dual":
        m.box("trim", -2.3, 0.6, -0.55, 2.3, 4.6, 0.45, coated((178, 32, 34), 0.05), name="gear_case")


def block_electric(m):
    housing(m, MOTORS["electric"])


def block_electric_dual(m):
    housing(m, MOTORS["electric_dual"])


def block_electric_rig(m):
    housing(m, MOTORS["electric_rig"])


def inside(fn):
    """A part that goes in a housing; by itself, it's on its own stand-in."""
    return lambda m, f=None: fn(m, f or ALONE, f is None)


def coils(m, f, alone, wire, n, proud, r0=0.62, core=(84, 88, 96), tag=""):
    """Steel, with copper round the ends of it."""
    r = f.r - 0.4
    for z0, z1 in f.cans:
        z0, z1 = (z0 + 0.55, z1 - 0.6) if alone else (z0 + 0.35, z0 + 0.95)
        P.tube(m, "trim", (0, f.y, z0), (0, f.y, z1), r, M.on(M.flat(core, 0.05), M.slats(tuple(v + 12 for v in core), tuple(v - 12 for v in core), 0.24, 0.1)), 14, "stator_core", "stc%s%s" % (tag, alone), r0=r * r0)
        for e, s in ((z0, -1), (z1, 1))[:2 if alone else 1]:
            for i in range(n):
                t = 2 * math.pi * (i + 0.5) / n
                a = r * (1 + r0) / 2
                spoke(m, f.y, t, a, 0.94 * math.pi * a / n, r * (1 - r0) * 0.42, e, s * proud, wire, tag)


def spoke(m, y, t, a, half, thick, z, dz, mat, tag):
    """One coil's end, t round the shaft."""
    with m.placed((0, 0, math.degrees(t)), (0, y, 0)):
        m.box("trim", -half, y + a - thick, min(z, z + dz), half, y + a + thick, max(z, z + dz), mat, name="winding", share="wind" + tag)


def windings_hand(m, f, alone):
    coils(m, f, alone, M.on(M.brushed((186, 96, 48), 0.09, edged=False), M.slats((212, 122, 66), (120, 54, 24), 0.35, 0.16)), 9, 0.75, 0.6, (104, 84, 72), "hand")


def windings_round(m, f, alone):
    coils(m, f, alone, WIRE_COPPER, 12, 0.55, 0.62, tag="round")


def windings_hairpin(m, f, alone):
    coils(m, f, alone, M.on(M.brushed((222, 142, 84), 0.04), M.slats((236, 160, 100), (124, 62, 32), 0.45, 0.14, vertical=True)), 18, 0.62, 0.62, (92, 96, 104), "pin")


def windings_axial(m, f, alone):
    coils(m, f, alone, M.on(M.brushed((216, 132, 74), 0.05), M.slats((230, 150, 90), (120, 58, 28), 0.3, 0.12)), 8, 0.4, 0.44, (54, 58, 66), "axial")


def spinner(m, f, alone, mat, end, tag, r=0.0):
    r = r or (f.r - 0.4) * 0.56
    for i, (z0, z1) in enumerate(f.cans):
        a, b = (z0 + 0.4, z1 - 0.3) if alone else (z0 + 0.05, z0 + 0.95)
        P.tube(m, "trim", (0, f.y, a), (0, f.y, b), r, mat, 12, "rotor", "rot%s%s" % (tag, alone))
        P.tube(m, "trim", (0, f.y, a - 0.12), (0, f.y, a + 0.02), r * 0.86, end, 12, "rotor_end", "rote%s" % tag)
        P.tube(m, "trim", (0, f.y, a - 0.9), (0, f.y, a), 0.34, M.steel, 8, "rotor_shaft", "rots")
        if alone:
            P.tube(m, "trim", (0, f.y, b), (0, f.y, b + 1.1), 0.34, M.steel, 8, "rotor_shaft", "rots2")


def rotor_cage(m, f, alone):
    spinner(m, f, alone, M.on(M.flat((104, 108, 116), 0.05), M.slats((112, 116, 124), (204, 122, 70), 0.8, 0.55, vertical=True)), COPPER, "cage")


def rotor_magnet(m, f, alone):
    spinner(m, f, alone, M.on(M.brushed((156, 160, 168), 0.05), M.slats((168, 172, 180), (122, 126, 134), 0.3, 0.14)),
            M.on(M.brushed((150, 154, 162)), M.dots((44, 46, 52), [(0.5 + 0.3 * math.cos(i * math.pi / 3), 0.5 + 0.3 * math.sin(i * math.pi / 3)) for i in range(6)], 0.16)), "mag")


def weave(F, rgba):
    a, b = np.floor(F.a / 0.25).astype(int), np.floor(F.b / 0.25).astype(int)
    rgba[..., :3] = np.where((((a + b) % 4) < 2)[..., None], (50, 52, 58), (28, 29, 33))


def rotor_carbon(m, f, alone):
    spinner(m, f, alone, M.on(M.flat((38, 39, 44), 0.02, edged=False), weave), M.gold, "carb")


def inverter(m, f, h, body, top, cables=HV, tag=""):
    y, w, z0, z1 = f.box
    m.box("trim", -w, y, z0, w, y + h, z1, {"*": body, "up": top}, name="inverter")
    if f.id == "one":
        for x in (-1.4, 0.0, 1.4):
            cable(m, [(x, h * 0.4, z0 + 0.1), (x, h * 0.35, z0 - 0.8), (x, -0.1, z0 - 1.0)], 0.24, cables)
        return
    for z, s in ((z1, 1), (z0, -1))[:2 if len(f.cans) > 1 else 1]:
        for x in (-1.4, 0.0, 1.4):
            cable(m, [(x, y + 0.4, z - 0.1 * s), (x, y + 0.1, z + 0.55 * s), (x, y - 0.8, z + 0.6 * s)], 0.24, cables)


def inverter_homemade(m, f, alone):
    y, w, z0, z1 = f.box
    board = M.wood((176, 136, 88))
    inverter(m, f, 0.4, board, board, M.flat((200, 44, 38), 0.04))
    n = max(2, int((z1 - z0) / 2.0))
    for i in range(n):
        z = z0 + (i + 0.5) * (z1 - z0) / n
        for x in (-1.7, -0.6):
            P.tube(m, "trim", (x, y + 0.4, z), (x, y + 1.25, z), 0.42, M.flat((44, 84, 168), 0.04), 8, "inverter_cap", "homecap")
        m.box("trim", 0.4, y + 0.4, z - 0.6, 2.2, y + 1.1, z + 0.6, M.on(M.flat((60, 62, 68)), M.slats((90, 94, 102), (44, 46, 52), 0.3, 0.14, vertical=True)), name="heat_sink", share="homesink")


def inverter_silicon(m, f, alone):
    inverter(m, f, 1.4, ALU, M.on(fins((168, 171, 178)), M.letters("HV", (240, 200, 40))))


def inverter_carbide(m, f, alone):
    dark = coated((44, 46, 52), 0.05)
    y, w, z0, z1 = f.box
    inverter(m, f, 1.1, dark, M.on(dark, M.letters("SIC", (96, 220, 236))))
    m.box("lights", -w - 0.03, y + 0.45, z0 + 0.3, w + 0.03, y + 0.6, z1 - 0.3, M.flat((96, 220, 236), 0.0, edged=False), name="inverter_line")


def rings(m, f, alone, mat, r, wide, gap, tag):
    for z0, z1 in f.cans:
        n = max(1, int((z1 - z0 - 1.2) / gap))
        for i in range(n):
            z = (z0 + z1) / 2 + (i - (n - 1) / 2) * gap
            P.tube(m, "trim", (0, f.y, z - wide / 2), (0, f.y, z + wide / 2), f.r + r, mat, 14, "motor_fin", "jk%s%s" % (tag, f.id), r0=f.r - (0.1 if alone else 0.02))


def jacket_fins(m, f, alone):
    rings(m, f, alone, M.brushed((166, 170, 178)), 0.45, 0.18, 0.55, "fin")


def jacket_water(m, f, alone):
    for z0, z1 in f.cans:
        P.tube(m, "trim", (0, f.y, z0 + 0.6), (0, f.y, z1 - 0.5), f.r + 0.28, M.brushed((150, 160, 172)), 14, "water_jacket", "jkw%s" % f.id, r0=f.r - 0.02)
        for y, c in ((0.9, BLUE), (-0.7, RED)):
            P.tube(m, "trim", (-f.r - 1.2, f.y + y, (z0 + z1) / 2 + y), (-f.r - 0.1, f.y + y, (z0 + z1) / 2 + y), 0.34, c, 8, "coolant_pipe", "jkp%s" % y)


def jacket_oil(m, f, alone):
    for z0, z1 in f.cans:
        P.tube(m, "trim", (0, f.y, z0 + 0.6), (0, f.y, z1 - 0.5), f.r + 0.24, coated((46, 48, 54), 0.05), 14, "oil_jacket", "jko%s" % f.id, r0=f.r - 0.02)
        for i in range(3):
            z = z0 + 1.0 + i * (z1 - z0 - 1.9) / 2
            m.box("trim", f.r - 0.1, f.y + 0.6, z - 0.22, f.r + 0.6, f.y + 1.05, z + 0.22, M.gold, name="oil_nozzle", share="jkn")
        m.rod("trim", (f.r + 0.55, f.y + 0.82, z0 + 0.8), (f.r + 0.55, f.y + 0.82, z1 - 0.7), 0.17, M.gold, "oil_rail")
    z = f.cans[0][0] + 1.3
    P.tube(m, "trim", (-f.r - 0.9, f.y - 0.6, z - 0.7), (-f.r - 0.9, f.y - 0.6, z + 0.9), 0.75, M.gold, 10, "oil_pump", "jkpump")


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places."""
    s, fr, c, r = f.size, f.front, f.cabin, f.rear
    at = lambda x, y, z, turned=False, mirrored=False, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), mirrored, turned)
    zero = s.floor + 0.05, f.cowl + c.rows[0] - 0.6
    out = {}
    for id in CASES:
        w, d = case_size(id)
        out["modules_" + id] = [at(x, zero[0] + y, zero[1] + z) for x, y, z in modules(id)]
        out["pack_manager_" + id] = [at(0, zero[0] + 2.75, zero[1] + d / 2 - 1.4)]
        out["pack_cooler_" + id] = [at(IN + w / 2, zero[0], zero[1] - d / 2 - 0.05)]
    out["hybrid_pack"] = [at(0, *zero)]
    # In the left front wing, up behind the wheel; or, with no wing there, behind the cab's door or a coach's back wheels.
    x, y, z = -s.W + 0.12, s.belt - 2.0, -1.9
    if fr.flat:
        out["charge_port"] = [at(-s.W - 0.05, s.mid + 2.6, f.bulk + r.arch1 + 4.5 if c.coach else f.bulk - 1.3)]
    else:
        if fr.bend is not None:
            x, y, z = fr.bend(np.array([[x, y, z]], float))[0]
        out["charge_port"] = [at(x, y, f.cowl + z)]
    a, b = f.axles
    out["assist_axle_front"] = [at(0, f.on.r, a)]
    out["assist_axle_rear"] = [at(0, f.on.r, z) for z in f.back] if not f.single else []
    out["assist_hubs_front"] = [at(q * f.on.track, f.on.r, a, turned=q > 0) for q in (-1, 1)]
    out["assist_hubs_rear"] = [at(q * f.on.track, f.on.r, z, turned=q > 0) for z in f.back for q in (-1, 1)] if not f.single else []
    # Where a gasoline car's tank would be.
    x, y, z = tank(f)
    out["generator"] = [at(x, y, z)]
    return out


def tank(f):
    """The same as "fuel_tank" in custom_dims.places."""
    s, r = f.size, f.rear
    if f.single:
        return 0, s.r + 2.2, f.bulk + 1.8
    if s.heavy:
        return (-s.W * 0.6, s.rail - 1.0, f.bulk + (8.0 if r.sleeper else 2.0)) if f.rig else (0, s.sill + 0.4, f.bulk - 12.0)
    return 0, s.sill + 1.0, f.nose + 6.2 if f.rear_engine else f.tail - 3.6


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("pack", "module", "bms", "cooler", "port", "assist", "hybrid", "generator", "block") and "_" in k
         and callable(v)}
PARTS |= {"alternator_hybrid": ("one", alternator_hybrid), "roofext_solar": ("size", roofext_solar)}
PARTS |= {k: ("motor", inside(v)) for k, v in dict(globals()).items() if k.split("_")[0] in ("windings", "rotor", "inverter", "jacket") and "_" in k and callable(v)}
