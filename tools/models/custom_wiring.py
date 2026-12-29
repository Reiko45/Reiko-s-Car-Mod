"""Custom cars' wiring: fuse boxes, switch panels, horns, smoke makers, gadget lights, what opens doors, and backup cameras.

The switches, the fuses and the wires themselves aren't here: they move and change color, so the game draws them on (client/wiring),
at the places PANEL and BOARD below give, which are the same as those in com.reiko.cars.wiring.Board.

A switch panel's zero is the bottom edge of the dashboard, in the middle, at its face; it hangs from there, tipped up TILT degrees
to face whoever's looking down at it. A fuse box's is the same edge, in front of the passenger. A camera's made twice: "cam" is what's
on the tail, and "screen" what's on the dash. See `places` for the rest. What's lit is on `move`, as a light bar's lamps are."""
import math

import numpy as np

import custom_dims as D
from custom_rigs import LAMPS
import mats as M
import parts as P

BLACK = M.flat((40, 41, 45), 0.07)
DARK = M.flat((28, 29, 32), 0.05)
GREY = M.flat((92, 95, 102), 0.07)
RED = M.flat((206, 40, 36), 0.05)
YELLOW = M.flat((238, 186, 32), 0.05)
BRASS = M.brushed((206, 164, 84))
ALU = M.brushed((196, 199, 205))
TIN = M.flat((160, 166, 172), 0.12)
GLASSY = M.lens((214, 222, 232), ribs=0, core=(246, 248, 252))
LIT = M.flat((252, 253, 255), 0.0, edged=False)

TILT = 50.0
# Each panel: how wide and how tall its plate is, along itself. Its switches are laid out in the game.
PANEL = {"switches_toggle": (7.0, 2.8), "switches_rocker": (7.6, 2.4), "switches_arcade": (6.6, 3.9), "switches_cockpit": (7.8, 4.3), "switches_touch": (8.2, 4.2)}


# ---------------------------------------------------------------- fuse boxes: under the dash, facing back

def screws(m, xs, ys, z, bone="trim"):
    for x in xs:
        for y in ys:
            m.box(bone, x - 0.16, y - 0.16, z - 0.05, x + 0.16, y + 0.16, z + 0.1, M.steel, name="screw", share="wscrew")


def fuse_homemade(m):
    """A bit of plank, some nails, and a tobacco tin for a lid. Nobody died."""
    m.box("trim", -2.6, -2.5, -0.9, 2.6, 0.2, -0.2, M.wood((168, 128, 82)), name="fuse_plank")
    for q in (-1, 1):
        m.box("trim", q * 2.1 - 0.3, -0.4, -1.4, q * 2.1 + 0.3, 0.9, -0.85, M.steel, name="fuse_strap")
    for i in range(3):
        for y in (-0.55, -1.95):
            m.rod("trim", ((i - 1) * 1.5, y, -0.2), ((i - 1) * 1.5, y, 0.35), 0.13, M.steel, "fuse_nail", share="wnail")
    m.box("trim", -2.6, -3.1, -0.8, 2.6, -2.5, 0.0, M.on(TIN, M.slats((150, 156, 164), (128, 70, 48), 1.3, 0.2, vertical=True)), name="fuse_tin")


def fuse_glass(m):
    """Bakelite and glass tubes."""
    brown = M.flat((74, 48, 38), 0.06)
    m.box("trim", -2.7, -2.7, -1.4, 2.7, 0.0, -0.1, brown, name="fuse_box")
    m.box("trim", -2.4, -2.4, -0.15, 2.4, -0.3, 0.05, DARK, name="fuse_bed")
    for y in (-0.62, -2.08):
        m.box("trim", -2.3, y - 0.14, 0.0, 2.3, y + 0.14, 0.2, BRASS, name="fuse_rail")
    screws(m, (-2.55, 2.55), (-0.15, -2.55), 0.0)


LID = 28


def fuse_blade(m):
    """Black plastic with a clear lid, and a diagram nobody's ever read inside it."""
    m.box("trim", -3.0, -2.9, -1.6, 3.0, 0.0, -0.1, BLACK, name="fuse_box")
    m.box("trim", -2.75, -2.65, -0.15, 2.75, -0.25, 0.0, DARK, name="fuse_bed")
    # (The lid hangs open below, or it would hide the fuses from whoever's looking down at them.)
    m.box("trim", -3.1, -3.1, -0.3, 3.1, -2.88, 0.2, BLACK, name="fuse_lid_hinge")
    m.box("trim", -3.0, -3.12, 0.1, 3.0, -2.98, 2.3, {"*": M.flat((150, 160, 172), 0.03), "up": M.on(M.flat((186, 196, 206), 0.03), M.dots((92, 100, 112), [(0.12 + 0.11 * i, y) for i in range(8) for y in (0.3, 0.7)], 0.17))}, rot=(LID, 0, 0), pivot=(0, -3.05, 0.1), name="fuse_lid")
    for x in (-2.4, 2.4):
        m.box("trim", x - 0.3, -3.5, -1.0, x + 0.3, -2.9, -0.5, GREY, name="fuse_plug", share="wplug")


def fuse_relay(m):
    """A row of breakers, a row of relays, and a master switch, in an aluminium box off a race car."""
    m.box("trim", -3.7, -3.1, -1.8, 3.7, 0.0, -0.1, ALU, name="relay_box", split=15)
    m.box("trim", -3.3, -2.0, -0.15, 3.3, -0.2, 0.0, DARK, name="fuse_bed")
    for i in range(6):
        x = -2.75 + i * 1.1
        m.box("trim", x - 0.42, -2.95, -0.1, x + 0.42, -2.15, 0.55, {"*": BLACK, "south": M.on(BLACK, M.dots((206, 210, 216), [(0.3, 0.3), (0.7, 0.3), (0.5, 0.7)], 0.09))}, name="relay", share="wrelay")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 2.9, -3.3, -0.9), (q * 2.9, -3.0, -0.9), 0.4, DARK, 8, "relay_gland", "wgland")
        m.box("trim", q * 4.0 - 0.35, -0.9, -1.2, q * 4.0 + 0.35, -0.6, -0.5, ALU, name="relay_ear")


# ---------------------------------------------------------------- switch panels

def face(m, id):
    """Everything drawn inside it is on the plate: x across, y up along it from its top edge, z out of it."""
    w, h = PANEL[id]
    for q in (-1, 1):
        m.box("trim", q * (w / 2 - 1.0) - 0.3, 0.0, -1.0, q * (w / 2 - 1.0) + 0.3, 1.0, 0.5, BLACK, name="panel_bracket", share="wbracket")
    return m.placed((-TILT, 0, 0), (0, 0.6, 0.2)), w, h


def plate(m, w, h, mat, thick=0.45, name="switch_plate", over=0.0):
    m.box("trim", -w / 2, -h, -thick, w / 2, 0.0, over, mat, name=name, split=15)


def switches_toggle(m):
    """Three toggles in a strip of aluminium."""
    placed, w, h = face(m, "switches_toggle")
    with placed:
        plate(m, w, h, ALU)
        screws(m, (-w / 2 + 0.4, w / 2 - 0.4), (-0.4, 0.4 - h), 0.0)
        for i in range(3):
            P.tube(m, "trim", ((i - 1) * 2.1, -1.75, -0.05), ((i - 1) * 2.1, -1.75, 0.18), 0.42, M.chrome, 8, "toggle_nut", "wnut")


def switches_rocker(m):
    """Five rockers in a row, lit from behind."""
    placed, w, h = face(m, "switches_rocker")
    with placed:
        plate(m, w, h, BLACK, 0.9)
        m.box("trim", -w / 2 + 0.25, -h + 0.25, -0.05, w / 2 - 0.25, -0.25, 0.08, DARK, name="rocker_bezel")


def switches_arcade(m):
    """Six big buttons out of a dead arcade machine."""
    placed, w, h = face(m, "switches_arcade")
    with placed:
        def cosmos(F, rgba):
            rgba[..., :3] = (34, 26, 72)
            for k, c in enumerate(((236, 60, 140), (60, 200, 236), (246, 206, 60))):
                line = np.abs(F.b - F.h * (0.16 + 0.05 * k) - 0.5 * np.sin(F.a * 1.1 + k)) < 0.09
                rgba[line, :3] = c
            rgba[(np.sin(F.a * 37.1) * np.sin(F.b * 53.7) > 0.985), :3] = (240, 240, 255)
        m.box("trim", -w / 2, -h, -1.0, w / 2, 0.0, 0.0, {"*": BLACK, "south": cosmos}, name="arcade_plate")
        for q in (-1, 1):
            m.box("trim", q * w / 2 - 0.12, -h - 0.05, -1.05, q * w / 2 + 0.12, 0.05, 0.12, M.chrome, name="arcade_trim", share="wtrim")
        for c in range(3):
            for r in range(2):
                P.tube(m, "trim", ((c - 1) * 1.95, -1.15 - r * 1.65, -0.02), ((c - 1) * 1.95, -1.15 - r * 1.65, 0.16), 0.74, DARK, 10, "arcade_ring", "wring")


def switches_cockpit(m):
    """Eight toggles with red covers, out of something with wings."""
    placed, w, h = face(m, "switches_cockpit")
    with placed:
        green = M.flat((86, 98, 92), 0.08)
        plate(m, w, h, green, 0.5)
        m.box("trim", -w / 2 + 0.3, -h / 2 - 0.12, -0.02, w / 2 - 0.3, -h / 2 + 0.0, 0.06, M.flat((214, 216, 208), 0.02, edged=False), name="cockpit_line")
        screws(m, (-w / 2 + 0.35, 0, w / 2 - 0.35), (-0.3, 0.3 - h), 0.0)
        m.box("trim", -w / 2 + 0.3, -0.42, -0.02, -w / 2 + 1.9, -0.14, 0.05, M.hazard(size=0.5), name="cockpit_warning")
        for c in range(4):
            for r in range(2):
                P.tube(m, "trim", ((c - 1.5) * 1.8, -1.3 - r * 1.95, -0.05), ((c - 1.5) * 1.8, -1.3 - r * 1.95, 0.14), 0.36, M.steel, 8, "toggle_nut", "wnutc")


def switches_touch(m):
    """A sheet of black glass that lights up."""
    placed, w, h = face(m, "switches_touch")
    with placed:
        plate(m, w, h, M.flat((24, 25, 28), 0.02), 0.5)
        m.box("trim", -w / 2 - 0.12, -h - 0.12, -0.6, w / 2 + 0.12, 0.12, -0.2, ALU, name="touch_frame")
        m.box("trim", -w / 2 + 0.2, -h + 0.2, -0.05, w / 2 - 0.2, -0.2, 0.04, M.flat((10, 13, 20), 0.0, edged=False), name="touch_glass")


# ---------------------------------------------------------------- horns: on the fender by the windshield, facing forward

def trumpet(m, x, y, z, L, r, mat=M.chrome, name="trumpet", n=12):
    """Its mouth's `L` ahead of (x, y, z)."""
    P.lathe(m, "trim", (x, y, z), [(-L, r), (-L * 0.94, r * 0.8), (-L * 0.8, r * 0.52), (-L * 0.5, r * 0.32), (0, r * 0.24)], n, mat, name)
    P.roundel(m, "trim", (x, y, z - L * 0.955), 2, -1, r * 0.82, DARK, name + "_mouth", "wmouth%.2f" % r)


def bracket(m, w=0.6):
    """What it's bolted to the firewall by, on a car with no fender to stand on. A fender hides it."""
    m.box("trim", -w, -0.4, 0.0, w, -0.1, 3.7, M.steel, name="horn_bracket")


def horn_twin(m):
    """Two red snails, high and low, on a bracket behind the grille."""
    m.box("trim", -3.4, -0.3, -0.4, 3.4, 0.1, 0.1, M.steel, name="horn_bracket")
    for q in (-1, 1):
        P.tube(m, "trim", (q * 2.2, 1.6, -1.0), (q * 2.2, 1.6, 0.1), 1.65, RED, 14, "snail_horn", "wsnail")
        P.tube(m, "trim", (q * 2.2, 1.6, 0.1), (q * 2.2, 1.6, 0.6), 1.0, BLACK, 10, "horn_motor", "wsnailm")
        m.box("trim", q * 2.2 - 0.75, -0.6, -1.3, q * 2.2 + 0.75, 0.5, -0.5, RED, name="snail_mouth", share="wsnailb")
        P.roundel(m, "trim", (q * 2.2, 1.6, -1.06), 2, -1, 0.8, M.on(RED, M.dots((250, 250, 250), [(0.5, 0.5)], 0.35)), "snail_badge", "wsnailc")


def horn_aooga(m):
    """A brass Klaxon with a rubber mount. It says what it says."""
    bracket(m)
    m.box("trim", -0.4, -0.2, -0.6, 0.4, 1.0, 0.6, BLACK, name="klaxon_foot")
    P.lathe(m, "trim", (0, 2.2, 0.6), [(-6.0, 1.75), (-5.7, 1.4), (-4.8, 0.85), (-3.0, 0.5), (-1.2, 0.42)], 14, BRASS, "klaxon")
    P.roundel(m, "trim", (0, 2.2, -5.1), 2, -1, 1.4, DARK, "klaxon_mouth", "wkmouth")
    P.tube(m, "trim", (0, 2.2, -0.7), (0, 2.2, 1.2), 1.3, BLACK, 12, "klaxon_motor", "wkmotor")
    P.tube(m, "trim", (0, 2.2, 1.2), (0, 2.2, 1.5), 0.9, BRASS, 10, "klaxon_cap", "wkcap")


def horn_air(m):
    """A pair of chrome trumpets a truck driver would nod at."""
    bracket(m)
    m.box("trim", -1.6, -0.2, -1.0, 1.6, 0.3, 0.8, BLACK, name="horn_foot")
    trumpet(m, -0.85, 1.35, 0.8, 8.4, 1.0)
    trumpet(m, 0.95, 1.15, 0.8, 6.6, 0.85)
    for x, y in ((-0.85, 1.35), (0.95, 1.15)):
        P.tube(m, "trim", (x, y, 0.7), (x, y, 1.5), 0.55, M.chrome, 10, "horn_diaphragm", "whd")
        m.box("trim", x - 0.18, 0.1, -1.2, x + 0.18, y, -0.8, M.chrome, name="horn_post", share="whpost%.2f" % y)


def horn_train(m):
    """Five chimes off a locomotive, and the tank to feed them. It wants thirty amps and an apology."""
    bracket(m)
    red = M.flat((168, 36, 34), 0.08)
    m.box("trim", -1.9, -0.2, -1.6, 1.9, 0.4, 1.8, M.iron, name="horn_foot")
    P.tube(m, "trim", (-1.8, 1.7, 0.9), (1.8, 1.7, 0.9), 0.62, M.iron, 10, "horn_manifold")
    for i, (x, y, L, r) in enumerate(((-1.35, 1.5, 7.2, 1.0), (0.05, 1.35, 5.4, 0.85), (1.35, 1.5, 6.2, 0.92), (-0.72, 3.0, 4.6, 0.78), (0.78, 3.0, 5.0, 0.8))):
        trumpet(m, x, y, 0.8, L, r, red, "chime")
        P.tube(m, "trim", (x, y, 0.7), (x, y, 1.5), 0.6, M.iron, 8, "chime_cap", "wccap")
    m.rod("trim", (0.0, 3.0, 1.2), (0.0, 1.6, 1.4), 0.24, BRASS, "horn_pipe")


def horn_musical(m):
    """Six little trumpets and a compressor that only knows one tune."""
    bracket(m)
    red = M.flat((214, 44, 40), 0.03)
    m.box("trim", -1.9, -0.2, -0.6, 1.9, 0.3, 1.0, BLACK, name="horn_foot")
    for i in range(6):
        x = -1.65 + i * 0.66
        trumpet(m, x, 1.0 + (i % 2) * 0.55, 0.8, 3.2 + i * 0.62, 0.4, red, "tune_trumpet", 8)
    P.tube(m, "trim", (-1.8, 0.95, 1.2), (1.8, 0.95, 1.2), 0.55, ALU, 10, "tune_pump")


def horn_beeper(m):
    """A yellow box off a forklift that only knows one word."""
    bracket(m)
    m.box("trim", -1.5, -0.2, -0.9, 1.5, 0.2, 0.9, BLACK, name="beeper_foot")
    m.box("trim", -1.3, 0.2, -0.9, 1.3, 2.4, 0.6, YELLOW, name="beeper")
    P.roundel(m, "trim", (0, 1.3, -0.95), 2, -1, 0.9, M.on(BLACK, M.dots((90, 92, 98), [(0.3, 0.3), (0.7, 0.3), (0.5, 0.5), (0.3, 0.7), (0.7, 0.7)], 0.12)), "beeper_grille", "wbeep")


# ---------------------------------------------------------------- smoke makers: under the tail, pointing back

def nozzles(m, xs, y, z0, z1, r=0.62, mat=M.steel):
    for x in xs:
        m.ring("trim", (x, y, (z0 + z1) / 2), r - 0.18, r, (z1 - z0) / 2, 10, mat, 2, "nozzle", "wnoz%.2f" % r)


def smoke_machine(m):
    """Off a dance floor. The bottle's the color of the smoke."""
    m.box("trim", -3.4, -1.9, -4.4, 3.4, 0.2, -0.6, BLACK, name="smoke_box", split=15)
    m.box("trim", -3.0, -1.6, -0.65, 3.0, -0.1, -0.45, M.slats((60, 62, 68), (24, 25, 28), 0.4, 0.2), name="smoke_grille")
    nozzles(m, (-1.7, 1.7), -0.85, -0.6, 0.8)
    P.tube(m, "body", (-2.0, -2.5, -2.4), (2.0, -2.5, -2.4), 0.85, M.paint, 10, "smoke_bottle")
    for q in (-1, 1):
        m.box("trim", q * 1.3 - 0.2, -3.45, -3.3, q * 1.3 + 0.2, -1.6, -1.5, M.steel, name="bottle_strap", share="wstrap")


def smoke_screen(m):
    """What's in the briefcase doesn't concern you."""
    m.box("trim", -4.2, -1.7, -4.6, 4.2, 0.2, -0.8, M.flat((58, 61, 68), 0.08), name="smoke_box", split=15)
    nozzles(m, (-3.1, 3.1), -0.75, -0.8, 0.9, 0.95, M.flat((36, 37, 41), 0.06))
    for q in (-1, 1):
        P.tube(m, "trim", (q * 1.5, -2.2, -4.2), (q * 1.5, -2.2, -1.0), 0.75, M.flat((84, 96, 66), 0.08), 10, "smoke_canister", "wcan")
        m.box("trim", q * 1.5 - 0.8, -3.0, -2.2, q * 1.5 + 0.8, -2.85, -1.6, YELLOW, name="canister_band", share="wband")
    m.box("trim", -1.1, -1.4, -0.85, 1.1, -0.3, -0.65, M.hazard(size=0.8), name="smoke_warning")


def smoke_fog(m):
    """Dry ice, a fan, and a slot as wide as the car's low enough to need."""
    m.box("trim", -4.6, -1.5, -4.2, 4.6, 0.2, -0.4, ALU, name="fog_box", split=15)
    m.box("trim", -4.3, -1.35, -0.5, 4.3, -0.55, 0.3, DARK, name="fog_slot", split=15)
    m.ring("trim", (0, -1.55, -2.3), 0.9, 1.25, 0.12, 12, BLACK, 1, "fog_fan", "wfan")
    P.roundel(m, "trim", (0, -1.58, -2.3), 1, -1, 0.95, M.slats((70, 73, 80), (24, 25, 28), 0.45, 0.25), "fog_fan", "wfanb")


def smoke_bubbles(m):
    """Every wedding should end with one of these."""
    pink = M.flat((240, 130, 180), 0.03)
    m.box("trim", -2.6, -2.2, -3.6, 2.6, 0.2, -0.7, pink, name="bubble_box")
    m.ring("trim", (0, -1.0, -0.4), 1.1, 1.5, 0.3, 14, M.flat((90, 200, 230), 0.03), 2, "bubble_wheel", "wbub")
    for i in range(6):
        a = math.radians(i * 60)
        m.ring("trim", (0.74 * math.cos(a), -1.0 + 0.74 * math.sin(a), -0.4), 0.2, 0.34, 0.12, 8, M.flat((250, 246, 160), 0.02), 2, "bubble_wand", "wwand")
    m.box("trim", -2.65, -2.0, -3.0, -2.55, -0.4, -1.4, M.flat((140, 214, 240), 0.03), name="bubble_window")


# ---------------------------------------------------------------- gadget lights

def glight_beacon(m):
    """A magnetic one: slap it on the roof and look like you know the way."""
    m.ring("trim", (0, 0.35, 0), 0.0, 1.75, 0.35, 14, BLACK, 1, "beacon_base", "wbb")
    amber = M.flat((236, 142, 34), 0.03, edged=False)
    m.ring("trim", (0, 1.7, 0), 0.0, 1.35, 1.0, 12, M.on(amber, M.slats((248, 164, 52), (212, 120, 22), 0.45, 0.2, vertical=True)), 1, "beacon", "wbg")
    P.roundel(m, "trim", (0, 0.72, 0), 1, 1, 1.72, BLACK, "beacon_base", "wbt")
    P.roundel(m, "trim", (0, 2.7, 0), 1, 1, 1.38, amber, "beacon_top", "wbc")
    m.ring("move", (0, 1.72, 0), 0.0, 1.44, 1.04, 12, M.on(M.flat((255, 176, 50), 0.0, edged=False), M.slats((255, 208, 100), (255, 164, 36), 0.45, 0.2, vertical=True)), 1, "lit", "wbl")
    P.roundel(m, "move", (0, 2.78, 0), 1, 1, 1.46, M.flat((255, 200, 90), 0.0, edged=False), "lit", "wblt")


def glight_search(m):
    """Chrome, on a post by the windshield, with a handle inside. For house numbers and raccoons."""
    m.rod("trim", (1.6, -0.6, 0.6), (0, 0.6, 0.2), 0.34, M.chrome, "search_arm", square=False)
    m.box("trim", -0.4, 0.2, -0.3, 0.4, 0.9, 0.5, M.chrome, name="search_swivel")
    P.lathe(m, "trim", (0, 2.1, 0), [(-2.2, 1.65), (-1.9, 1.7), (-0.9, 1.5), (0.2, 1.05), (0.9, 0.5)], 14, M.chrome, "searchlight")
    P.roundel(m, "trim", (0, 2.1, 0.9), 2, 1, 0.55, M.chrome, "searchlight", "wsb")
    P.roundel(m, "trim", (0, 2.1, -2.2), 2, -1, 1.6, GLASSY, "search_glass", "wsg")
    P.roundel(m, "move", (0, 2.1, -2.34), 2, -1, 1.5, M.on(LIT, M.dots((255, 255, 255), [(0.5, 0.5)], 0.6)), "lit", "wsl")


def glight_rock(m):
    """One of four, under the sills, for seeing what you're about to hit. Dye it for the color."""
    m.box("trim", -1.0, -0.45, -1.3, 1.0, 0.0, 1.3, BLACK, name="rock_light")
    for z in (-0.65, 0.0, 0.65):
        m.box("trim", -0.7, -0.52, z - 0.22, 0.7, -0.44, z + 0.22, GLASSY, name="rock_led", share="wrl")
    m.box("move_paint", -0.85, -0.6, -1.05, 0.85, -0.5, 1.05, M.flat((255, 255, 255), 0.0, edged=False), name="lit", shades=False)
    m.box("move_paint", 0.95, -0.45, -1.05, 1.06, -0.12, 1.05, M.flat((255, 255, 255), 0.0, edged=False), name="lit", shades=False)


def glight_strobe(m):
    """One of four little ones that nobody notices till they go off."""
    m.box("trim", -1.15, -0.4, -0.12, 1.15, 0.4, 0.2, BLACK, name="strobe")
    for i in range(3):
        m.box("trim", -0.95 + i * 0.66, -0.24, -0.2, -0.95 + i * 0.66 + 0.56, 0.24, -0.1, GLASSY, name="strobe_led", share="wst")
    m.box("move", -1.0, -0.3, -0.28, 1.0, 0.3, -0.18, LIT, name="lit", ao=0, shades=False)


# ---------------------------------------------------------------- what opens the doors: inside, at the back of each

def opener_poppers(m):
    """A coil that kicks the latch, and a rubber plunger that kicks the door."""
    P.tube(m, "trim", (0, -0.6, -0.8), (0, 0.9, -0.8), 0.6, M.on(M.flat((178, 104, 54), 0.05), M.slats((196, 118, 62), (150, 82, 40), 0.3, 0.12)), 10, "popper_coil")
    for y in (-0.75, 0.9):
        m.box("trim", -0.75, y, -1.5, 0.75, y + 0.2, -0.1, BLACK, name="popper_cheek", share="wpc")
    m.rod("trim", (0, 1.1, -0.8), (0, 1.8, -0.8), 0.18, M.chrome, "popper_rod")
    P.tube(m, "trim", (-1.2, 0.0, 0.3), (0.3, 0.0, 0.3), 0.35, M.rubber, 8, "popper_plunger")


def opener_motors(m):
    """A gearbox and a good motor for each. The door goes both ways, and minds its fingers."""
    m.box("trim", -0.8, -1.0, -2.0, 0.8, 0.8, -0.2, ALU, name="door_gearbox")
    P.tube(m, "trim", (0, -0.1, -0.2), (0, -0.1, 1.6), 0.72, BLACK, 10, "door_motor")
    P.tube(m, "trim", (-1.1, -0.1, -1.3), (-0.8, -0.1, -1.3), 0.5, M.steel, 10, "door_shaft")
    m.box("trim", -1.3, -0.4, -1.6, -1.1, 0.2, 0.6, M.steel, name="door_arm")


# ---------------------------------------------------------------- backup cameras: "cam" on the tail, "screen" on the dash

def monitor(m, w, h, mat, foot, z=0.0, deep=0.7, bezel=0.3):
    """A screen `w` by `h`, whose picture the game puts on it (com.reiko.cars.wiring.Board.SCREEN)."""
    m.box("trim", -0.9, 0.0, z - 1.4, 0.9, 0.3, z - 0.1, foot, name="monitor_foot")
    m.box("trim", -0.3, 0.2, z - 0.9, 0.3, 1.3, z - 0.5, foot, name="monitor_neck")
    m.box("trim", -w / 2 - bezel, 1.1 - bezel, z - deep, w / 2 + bezel, 1.1 + h + bezel, z, mat, name="monitor")
    m.box("trim", -w / 2, 1.1, z - 0.02, w / 2, 1.1 + h, z + 0.03, M.flat((14, 17, 20), 0.0, edged=False), name="monitor_glass")


def eye(m, mat, r=0.5, lens=(30, 44, 84)):
    m.box("trim", -0.9, -0.5, -0.3, 0.9, 0.7, 0.4, mat, name="camera")
    P.tube(m, "trim", (0, 0.0, 0.3), (0, 0.0, 0.8), r, BLACK, 10, "camera_ring", "wcr%.2f" % r)
    P.roundel(m, "trim", (0, 0.0, 0.84), 2, 1, r * 0.8, M.on(M.flat(lens, 0.0), M.dots((206, 222, 250), [(0.36, 0.34)], 0.1)), "camera_glass", "wcg%.2f" % r)


def camera_sonar(m, where):
    """Four round ears in the bumper and a row of lamps on the dash. No picture, just opinions."""
    if where == "cam":
        for x in (-6.6, -2.4, 2.4, 6.6):
            P.tube(m, "trim", (x, 0, -0.2), (x, 0, 0.35), 0.55, GREY, 10, "sonar", "wso")
            P.roundel(m, "trim", (x, 0, 0.4), 2, 1, 0.34, BLACK, "sonar", "wsob")
        return
    monitor(m, 4.4, 1.3, BLACK, BLACK)


def camera_tube(m, where):
    """A security camera and a five-inch television, both older than the car."""
    if where == "cam":
        m.box("trim", -0.35, -0.9, -0.3, 0.35, 0.3, 0.1, M.steel, name="camera_bracket")
        m.box("trim", -0.8, 0.0, -0.4, 0.8, 1.5, 2.2, M.flat((206, 204, 192), 0.07), name="camera")
        P.tube(m, "trim", (0, 0.75, 2.2), (0, 0.75, 2.9), 0.55, BLACK, 10, "camera_ring")
        P.roundel(m, "trim", (0, 0.75, 2.94), 2, 1, 0.44, M.flat((30, 44, 84), 0.0), "camera_glass")
        return
    cream = M.flat((222, 210, 180), 0.05)
    monitor(m, 3.9, 2.9, cream, BLACK, deep=3.0, bezel=0.42)
    m.box("trim", 2.37, 0.7, -3.0, 3.5, 4.4, 0.0, M.wood((132, 84, 50)), name="monitor_side")
    for y in (3.5, 2.5):
        P.tube(m, "trim", (2.94, y, 0.0), (2.94, y, 0.25), 0.34, M.chrome, 8, "monitor_knob", "wkn")
    for q in (-1, 1):
        m.rod("trim", (q * 0.3, 4.4, -1.6), (q * 2.6, 7.4, -2.0), 0.09, M.chrome, "monitor_antenna")


def camera_color(m, where):
    """A little lens over the plate and a clear bright screen, with lines on it that bend when you steer."""
    eye(m, BLACK) if where == "cam" else monitor(m, 5.0, 2.8, M.flat((30, 31, 35), 0.03), BLACK, deep=0.55, bezel=0.24)


def camera_night(m, where):
    """Sees in the dark. What it sees, you may wish it hadn't."""
    if where == "cam":
        eye(m, M.flat((74, 84, 62), 0.07), 0.62, (120, 30, 60))
        for x, y in ((-0.62, 0.45), (0.62, 0.45), (-0.62, -0.32), (0.62, -0.32)):
            m.box("trim", x - 0.13, y - 0.13, 0.38, x + 0.13, y + 0.13, 0.46, M.flat((150, 30, 40), 0.0, edged=False), name="camera_infrared", share="wir")
        return
    green = M.flat((74, 84, 62), 0.08)
    monitor(m, 5.0, 2.8, green, BLACK, deep=1.1, bezel=0.42)
    for q in (-1, 1):
        m.rod("trim", (q * 3.1, 0.9, 0.1), (q * 3.1, 4.1, 0.1), 0.2, BLACK, "monitor_handle", square=False)


# ---------------------------------------------------------------- what the game draws on them, for the inventory's pictures

# How many switches or fuses, in how many columns, how far apart across and down, and how far down the first row is (as in Board.java).
BOARD = {"switches_toggle": (3, 3, 2.1, 0, 1.75), "switches_rocker": (5, 5, 1.42, 0, 1.2), "switches_arcade": (6, 3, 1.95, 1.65, 1.15), "switches_cockpit": (8, 4, 1.8, 1.95, 1.3),
         "switches_touch": (10, 5, 1.54, 1.9, 1.15), "fuse_homemade": (3, 3, 1.5, 0, 1.25), "fuse_glass": (5, 5, 0.92, 0, 1.35), "fuse_blade": (8, 4, 1.28, 1.15, 0.85),
         "fuse_relay": (12, 6, 1.05, 0.85, 0.68)}
COLORS = ((226, 58, 50), (244, 196, 48), (70, 190, 88), (62, 134, 226), (240, 240, 244), (238, 128, 40), (176, 84, 210), (250, 130, 180))


def view_behind(sees):
    """What a camera might see: a street, and the lines to reverse by."""
    def f(F, rgba):
        u, v = F.a / F.w, F.b / F.h
        rgba[..., :3] = np.where((v < 0.4)[..., None], (150, 196, 236), np.where((np.abs(u - 0.5) < 0.12 + 0.5 * (v - 0.4))[..., None], (98, 100, 106), (104, 152, 70)))
        rgba[(v > 0.24) & (v < 0.44) & (u > 0.62) & (u < 0.84), :3] = (196, 70, 56)
        if sees == 2:
            for lo, hi, c in ((0.44, 0.6, (80, 220, 90)), (0.6, 0.78, (246, 206, 60)), (0.78, 0.96, (236, 62, 50))):
                side = np.abs(np.abs(u - 0.5) - 0.10 - 0.5 * (v - 0.4)) < 0.035
                rgba[side & (v >= lo) & (v < hi) | (np.abs(v - lo) < 0.025) & (np.abs(u - 0.5) < 0.10 + 0.5 * (v - 0.4)), :3] = c
        else:
            grey = rgba[..., :3].astype(float).mean(-1)
            k = np.array((0.9, 0.98, 0.9) if sees == 1 else (0.35, 1.15, 0.4))
            rgba[..., :3] = np.clip(grey[..., None] * k, 0, 255)
    return f


def dressed(m, id):
    """`id` with its switches in, or its fuses, or something to look at."""
    if id.startswith("camera"):
        globals()[id](m, "screen")
        if id == "camera_sonar":
            for i in range(9):
                m.box("trim", -2.0 + i * 0.45, 1.35, 0.0, -1.68 + i * 0.45, 2.15, 0.1, M.flat(COLORS[2 if i < 4 else 1 if i < 7 else 0], 0.0, edged=False), name="lamp")
        else:
            w, h = (3.9, 2.9) if id == "camera_tube" else (5.0, 2.8)
            m.box("trim", -w / 2, 1.1, 0.0, w / 2, 1.1 + h, 0.08, view_behind({"camera_tube": 1, "camera_color": 2, "camera_night": 3}[id]), name="picture")
        return
    globals()[id](m)
    n, cols, dx, dy, top = BOARD[id]
    kind = id.split("_")[1]
    with m.placed((-TILT, 0, 0), (0, 0.6, 0.2)) if id.startswith("switches") else m.placed():
        for i in range(n):
            x, y, c = (i % cols - (cols - 1) / 2) * dx, -top - i // cols * dy, M.flat(COLORS[i % 8], 0.02, edged=False)
            if kind in ("toggle", "cockpit"):
                m.rod("trim", (x, y, 0.1), (x, y + (0.7 if i % 2 else -0.7), 1.1), 0.2, M.chrome, "toggle", square=False)
                if kind == "cockpit":
                    m.box("trim", x - 0.55, y - 0.75 if i % 3 else y + 0.8, 0.0, x + 0.55, y + 0.75 if i % 3 else y + 1.0, 1.2 if i % 3 else 1.5, RED, name="toggle_guard")
                else:
                    m.box("trim", x - 0.2, -0.75, 0.0, x + 0.2, -0.4, 0.2, c, name="toggle_lamp")
            elif kind == "rocker":
                m.box("trim", x - 0.58, y - 0.85, 0.0, x + 0.58, y + 0.85, 0.4, GREY, name="rocker")
                m.box("trim", x - 0.36, y + 0.25, 0.3, x + 0.36, y + 0.55, 0.46, c, name="rocker_lamp")
            elif kind == "arcade":
                P.tube(m, "trim", (x, y, 0.1), (x, y, 0.6), 0.56, c, 10, "arcade_button")
            elif kind == "touch":
                m.box("trim", x - 0.62, y - 0.75, 0.0, x + 0.62, y + 0.75, 0.08, c, name="touch_tile")
            elif kind in ("homemade", "glass"):
                m.box("trim", x - 0.2, y - 0.7, 0.05, x + 0.2, y + 0.7, 0.45, M.flat((206, 220, 226), 0.03), name="fuse")
                for q in (-1, 1):
                    m.box("trim", x - 0.24, y + q * 0.6 - 0.16, 0.0, x + 0.24, y + q * 0.6 + 0.16, 0.5, M.chrome, name="fuse_cap")
            elif kind == "blade":
                m.box("trim", x - 0.42, y - 0.3, 0.0, x + 0.42, y + 0.3, 0.4, c, name="blade_fuse")
            else:
                m.box("trim", x - 0.34, y - 0.3, 0.0, x + 0.34, y + 0.3, 0.3, GREY, name="breaker")
                m.box("trim", x - 0.12, y - 0.02, 0.3, x + 0.12, y + 0.22, 0.6, c, name="breaker_lever")


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places."""
    s, fr, c, r = f.size, f.front, f.cabin, f.rear
    under = s.belt - 4.3  # the dashboard's bottom edge
    at = lambda x, y, z, turned=False, mirrored=False, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), mirrored, turned)
    front = lambda x, y, z: (fr.bend(np.array([[x, y, z]], float))[0] if fr.bend is not None else (x, y, z))
    back = lambda x, y, z: (r.bend(np.array([[x, y, z]], float))[0] if r.bend is not None else (x, y, z))
    out = {"switch_panel": [at(0, under, f.cowl + 4.2)], "fuse_box": [at(s.W * 0.5, under, f.cowl + 3.9)],
           "engine_computer": [at(s.W * 0.5 + (0.0 if s.id == "k" else 1.2), max(s.floor + 2.2, under - 4.2), f.cowl + 0.7)]}  # on the firewall, over the passenger's feet
    x, y, z = front(s.W * 0.72, fr.deck(-3.4), -3.4)
    out["horn"] = [at(x, y, z + f.cowl)]
    if fr.open:  # beside the hood, bolted to the firewall
        out["horn"] = [at(s.W * 0.94, s.belt - 0.6, f.cowl - 3.4)]
    if fr.flat:  # no hood to stand them on: up on the roof
        out["horn"] = [at(s.xr * 0.55, s.roof - 0.1, f.cowl + c.head[0] + (13.4 if c.coach else 9.6))]
    out["horn_inside"] = [at(0, fr.nose - 7.0, f.nose + 2.2)]
    x, y, z = back(0, s.sill, r.len)
    out["smoke_maker"] = [at(0, y - 0.1 if not f.rig else s.rail - 2.0, z + f.bulk - 0.2)]  # (under the end of a big rig's frame)
    out["beacon"] = [at(-s.xr * 0.45, s.roof - 0.1, f.cowl + c.head[0] + (6.4 if c.coach else 3.4))]  # (a bus has a sign there)
    out["searchlight"] = [at(-s.xb - 1.4, s.belt + 1.4, f.cowl + 0.6)]
    out["rock_lights"] = [at(q * (s.W - 1.6), s.sill + 0.05, f.cowl + z, mirrored=q < 0) for z in (1.6, c.len - 2.0) for q in (-1, 1)]
    out["strobes"] = []
    for q in (-1, 1):
        x, y, z = front(q * s.W * 0.30, fr.lo - 1.4, -fr.len)
        out["strobes"].append(at(x, y, z + f.cowl - 0.4))
    for q in (-1, 1):
        x, y, z = back(q * s.W * 0.30, r.lo - 1.3, r.len)
        out["strobes"].append(at(x, y if not f.rig else s.rail - 1.2, z + f.bulk + 0.4, turned=True))
    out["door_openers"] = [at(q * (s.W - 2.5), s.mid - 1.6, f.cowl + D.DOORS[c.id + e].z1 - 1.6, mirrored=q > 0) for e in ("f", "r")[:1 if c.coach else min(2, len(c.rows))] for q in (-1, 1)]
    x, y, z = back(0, r.deck - 1.9 if not f.rig else LAMPS + (r.hi - r.lo) / 2, r.len)  # (on what a big rig's taillights are on)
    out["backup_camera"] = [at(0, y, z + f.bulk + 0.2, v="cam"), at(0.6, s.belt + 0.3, f.cowl + 3.0, v="screen")]
    return out


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("fuse", "switches", "horn", "smoke", "glight", "opener") and callable(v)}
PARTS |= {k: ("camera", v) for k, v in dict(globals()).items() if k.startswith("camera_") and callable(v)}
