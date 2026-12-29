"""Custom cars' gear levers; zero is on the floor between the seats, just behind the dashboard (or, for a column shifter, on the steering
column). What moves with the gears is on the "move" bone, and tips about that zero."""
import math

import numpy as np

import mats as M
import parts as P
from covers import INSERT, MAIN, hide
from custom_front import CARBON
from kit import S

ALU = M.brushed((186, 189, 196), 0.06)


def ball(m, bone, c, r, mat, n=8, squash=1.0, name="knob"):
    """Round, or near enough."""
    c = np.array(c, float)
    prof = [(r * squash * math.sin(math.radians(a)), max(0.02, r * math.cos(math.radians(a)))) for a in (-90, -52, -18, 18, 52, 90)]
    with m.placed((-90, 0, 0), tuple(c)):
        P.lathe(m, bone, c, prof, n, mat, name)


def spun(m, bone, c, prof, mat, n=8, name="knob"):
    """Turned about a line straight up through `c`: prof is [(height, radius), ...], from the bottom."""
    with m.placed((-90, 0, 0), tuple(c)):
        P.lathe(m, bone, c, prof, n, mat, name)


def console(m, w=1.35, h=1.1, z0=-2.6, z1=3.0, mat=None, top=None):
    m.box("trim", -w, -0.2, z0, w, h, z1, {"*": mat or M.plastic, "up": top or mat or M.plastic}, name="console")
    return h


def boot(m, y, h=2.2, w=1.2, top=0.42, bone="trim"):
    """A cover's gathered in round the lever, in folds."""
    at = y
    k = 3
    for i in range(k):
        a, b = w + (top - w) * (i / k) ** 0.8, w + (top - w) * ((i + 1) / k) ** 0.8
        y1 = at + h / k
        for q in (-1, 1):
            m.panel(bone, [(q * a, at, -a), (q * a, at, a), (q * b, y1, b), (q * b, y1, -b)], hide(MAIN, seam=[("a", 0)]), out=(q, 0.4, 0), name="boot")
            m.panel(bone, [(-a, at, q * a), (a, at, q * a), (b, y1, q * b), (-b, y1, q * b)], hide(MAIN, seam=[("a", 0)]), out=(0, 0.4, q), name="boot")
        m.box(bone, -b - 0.14, y1 - 0.12, -b - 0.14, b + 0.14, y1 + 0.1, b + 0.14, hide(MAIN, tone=0.8), name="boot_fold")
        at = y1
    return at


def ring_plate(m, y, w=1.3, mat=None):
    m.box("trim", -w, y, -w, w, y + 0.2, w, mat or M.chrome, name="boot_ring")


def pattern(ink=(236, 238, 242), under=(20, 21, 24)):
    """The gears' pattern, on top of a knob."""
    def f(F, rgba):
        rgba[..., :3] = under
        i, j = np.floor((F.a - F.w / 2) * S).astype(int), np.floor((F.b - F.h / 2) * S).astype(int)
        on = (np.isin(i, (-2, 0, 1)) | (j == 0)) & (np.abs(i) <= 2) & (np.abs(j) <= 2)
        rgba[on, :3] = ink
    return f


def shifter_lever(m):
    """A chromed lever in a leather boot, with a round black knob."""
    h = console(m)
    ring_plate(m, h)
    boot(m, h + 0.1)
    m.rod("move", (0, h, 0), (0, 6.0, 0.7), 0.22, M.chrome, "lever", square=False)
    ball(m, "move", (0, 6.6, 0.75), 0.82, M.flat((22, 23, 26), 0.03, edged=False), squash=0.9)
    m.box("move", -0.5, 7.2, 0.25, 0.5, 7.4, 1.25, {"*": M.black, "up": pattern()}, name="pattern")


def shifter_eight(m):
    h = console(m, mat=M.flat((38, 39, 43), 0.05))
    ring_plate(m, h)
    boot(m, h + 0.1)
    m.rod("move", (0, h, 0), (0, 5.8, 0.9), 0.24, M.chrome, "lever", square=False)
    c = (0, 6.8, 1.0)
    ball(m, "move", c, 1.15, eight, 10, name="eight_ball")


def eight(F, rgba):
    """Black, with a white spot at the back and on top, and an 8 in it."""
    rgba[..., :3] = (20, 20, 23)
    p = F.P - np.array([0, 6.8, 1.0])
    for u, v, w in ((p[..., 0], p[..., 1], p[..., 2]),):
        spot = (np.hypot(u, v) < 0.62) & (w > 0)
        rgba[spot, :3] = (240, 238, 230)
        for dy in (0.2, -0.22):
            rr = np.hypot(u, v - dy)
            rgba[(rr < 0.27) & (w > 0), :3] = (20, 20, 23)
            rgba[(rr < 0.11) & (w > 0), :3] = (240, 238, 230)
    rgba[(p[..., 1] > 0.75) & (p[..., 0] < 0), :3] = (92, 94, 100)


def shifter_pistol(m):
    """A flat chromed blade, and a wooden grip to pull like a trigger."""
    h = console(m, 1.4, 1.0, mat=M.flat((30, 31, 34), 0.05), top=M.on(M.brushed((160, 163, 170)), M.dots((40, 41, 45), [(0.12, 0.1), (0.88, 0.1), (0.12, 0.9), (0.88, 0.9)], 0.3)))
    boot(m, h, 1.6, 1.0, 0.5)
    m.panel("move", [(0.0, h, -0.5), (0.0, h, 0.5), (0.0, 5.6, 1.6), (0.0, 5.9, 0.5)], M.chrome, out=(1, 0, 0), back=M.chrome, name="lever")
    m.box("move", -0.14, h, -0.35, 0.14, 5.8, 0.35, M.chrome, rot=(11, 0, 0), pivot=(0, h, 0), name="lever")
    wood = M.wood((126, 70, 34))
    with m.placed((24, 0, 0), (0, 5.6, 1.0)):
        m.box("move", -0.42, 5.3, 0.4, 0.42, 7.9, 1.6, wood, name="grip")
        m.box("move", -0.42, 7.5, -0.1, 0.42, 8.3, 1.7, wood, name="grip")
        m.box("move", -0.46, 5.9, 0.75, 0.46, 6.3, 1.15, M.chrome, name="grip_screw", share="screw")
        m.box("move", -0.46, 7.3, 0.75, 0.46, 7.7, 1.15, M.chrome, name="grip_screw", share="screw")
        m.box("move", -0.2, 6.6, -0.3, 0.2, 7.0, 0.4, M.chrome, name="trigger")


def shifter_gated(m):
    """An open gate of polished metal, for a click at every gear."""
    def gate(F, rgba):
        ALU(F, rgba)
        i, j = np.floor((F.a - F.w / 2) * S).astype(int), np.floor((F.b - F.h / 2) * S).astype(int)
        slot = (np.isin(i, (-3, 0, 3)) & (np.abs(j) <= 5)) | (np.abs(j) <= 0) & (np.abs(i) <= 3)
        rgba[slot, :3] = (18, 18, 20)
        rgba[(np.roll(slot, -1, 0) | np.roll(slot, -1, 1)) & ~slot, :3] = (232, 234, 238)
    h = console(m, 1.5, 1.7, -2.4, 2.4, hide(MAIN, tops=True))
    m.box("trim", -1.35, h, -1.9, 1.35, h + 0.25, 1.9, {"*": ALU, "up": gate}, name="gate")
    m.rod("move", (0, h, 0), (0, 6.2, 0.4), 0.2, M.chrome, "lever", square=False)
    ball(m, "move", (0, 6.9, 0.45), 0.85, ALU, 10)


def shifter_skull(m):
    h = console(m, mat=M.flat((30, 31, 34), 0.05))
    ring_plate(m, h, mat=M.gold)
    boot(m, h + 0.1)
    m.rod("move", (0, h, 0), (0, 5.4, 0.6), 0.26, M.chrome, "lever", square=False)
    skull(m, "move", (0, 6.7, 0.8), 1.0)


BONE = M.flat((226, 219, 200), 0.05)


def skull(m, bone, c, k=1.0, eyes=(216, 40, 34), mat=None):
    """Facing the back of the car."""
    x, y, z = c
    mat = mat or BONE

    def face(F, rgba):
        mat(F, rgba)
        a, b = (F.a - F.w / 2) / k, F.b / k
        for q in (-1, 1):
            eye = (np.abs(a - q * 0.5) < 0.32) & (b > 0.72) & (b < 1.36)
            rgba[eye, :3] = (24, 18, 18)
            rgba[(np.abs(a - q * 0.45) < 0.13) & (b > 0.9) & (b < 1.18), :3] = eyes
        rgba[(np.abs(a) < 0.14) & (b > 1.42) & (b < 1.72), :3] = (40, 32, 30)
    m.box(bone, x - 0.98 * k, y - 0.75 * k, z - 1.0 * k, x + 0.98 * k, y + 1.1 * k, z + 0.85 * k, {"*": mat, "south": face}, name="skull")
    m.box(bone, x - 0.72 * k, y + 1.0 * k, z - 0.75 * k, x + 0.72 * k, y + 1.35 * k, z + 0.55 * k, mat, name="skull")

    def teeth(F, rgba):
        mat(F, rgba)
        rgba[(np.floor(F.a * S).astype(int) % 2 == 0) & (F.b > 0.15) & (F.b < F.h - 0.1), :3] = (70, 58, 50)
    m.box(bone, x - 0.66 * k, y - 1.3 * k, z - 0.3 * k, x + 0.66 * k, y - 0.7 * k, z + 0.8 * k, {"*": mat, "south": teeth}, name="jaw")


def shifter_column(m):
    """A thin lever off the steering column, with a little window that says which gear it's in."""
    m.box("trim", -0.8, -0.8, -1.2, 0.8, 0.9, 0.2, M.plastic, name="column_shroud")

    def window(F, rgba):
        rgba[..., :3] = (232, 226, 200)
        rgba[np.floor(F.a * S).astype(int) % 2 == 1, :3] = (60, 58, 50)
        rgba[(F.a > F.w * 0.6) & (F.a < F.w * 0.6 + 0.3), :3] = (220, 60, 30)
    m.box("lights", -0.7, 0.9, -0.5, 0.7, 1.2, 0.1, {"*": M.black, "south": window, "up": window}, name="gear_window")
    m.rod("move", (0.4, 0.2, -0.5), (3.7, 1.5, 0.3), 0.17, M.chrome, "lever", square=False)
    ball(m, "move", (4.0, 1.62, 0.36), 0.48, M.flat((236, 228, 208), 0.03, edged=False), 7)


def shifter_truck(m):
    """As long as your arm, cranked back, with a splitter on its knob."""
    h = console(m, 1.4, 0.8, mat=M.black)
    boot(m, h, 2.6, 1.3, 0.55)
    m.rod("move", (0, h, 0), (0, 4.6, -0.6), 0.32, M.steel, "lever", square=False)
    m.rod("move", (0, 4.6, -0.6), (0, 8.6, 1.2), 0.28, M.chrome, "lever", square=False)
    spun(m, "move", (0, 8.4, 1.15), [(0, 0.3), (0.3, 0.75), (1.1, 1.0), (1.7, 0.95), (2.0, 0.6), (2.02, 0.02)], M.flat((30, 31, 34), 0.04, edged=False))
    m.box("move", -0.35, 9.6, 1.9, 0.35, 10.0, 2.25, M.flat((206, 40, 34), 0.02), name="splitter")
    m.rod("move", (0.3, 8.5, 1.2), (0.36, 4.2, -0.3), 0.1, M.flat((190, 40, 34), 0.03), "air_line")


def shifter_short(m):
    """Low, stiff and quick, on a carbon box."""
    h = console(m, 1.3, 2.4, -2.2, 2.6, CARBON)
    m.box("trim", -1.0, h, -1.3, 1.0, h + 0.18, 1.3, ALU, name="gate")
    for q in (-1, 1):
        for z in (-1.0, 1.0):
            m.box("trim", q * 0.75 - 0.14, h + 0.1, z - 0.14, q * 0.75 + 0.14, h + 0.36, z + 0.14, M.steel, name="bolt", share="bolt")
    red = M.flat((206, 36, 34), 0.03)
    m.rod("move", (0, h, 0), (0, 5.0, 0.3), 0.26, red, "lever", square=False)
    spun(m, "move", (0, 4.8, 0.3), [(0, 0.34), (0.2, 0.62), (0.9, 0.66), (1.5, 0.86), (1.9, 0.8), (2.05, 0.55), (2.06, 0.02)], M.brushed((206, 209, 216), 0.05), 10)
    m.box("move", -0.4, 6.72, -0.1, 0.4, 6.92, 0.7, {"*": M.black, "up": pattern()}, name="pattern")


def shifter_sword(m):
    """Whoever can pull it out of the stone gets to drive."""
    def cobble(F, rgba):
        from kit import grain, noise
        n = noise(F.P, 0.9, 5)
        rgba[..., :3] = (np.array((122, 122, 122)) * (0.72 + 0.5 * n[..., None]))
        rgba[(n > 0.46) & (n < 0.53), :3] = (74, 74, 76)
    h = console(m, 1.3, 0.5, -2.2, 2.4, M.black)
    m.box("trim", -1.35, h, -1.5, 1.35, h + 1.9, 1.5, cobble, name="stone")
    m.box("trim", -1.0, h + 1.8, -1.1, 0.9, h + 2.4, 1.0, cobble, name="stone")
    blade, dia = M.flat((160, 236, 226), 0.04), M.flat((62, 200, 186), 0.05)
    m.box("move", -0.34, h + 1.5, -0.12, 0.34, 5.6, 0.12, blade, name="blade")
    m.box("move", -0.1, h + 1.5, -0.18, 0.1, 5.6, 0.18, M.flat((208, 250, 244), 0.02, edged=False), name="blade")
    m.box("move", -1.4, 5.5, -0.32, 1.4, 6.0, 0.32, dia, name="guard")
    for q in (-1, 1):
        m.box("move", q * 1.35 - 0.3, 5.2, -0.36, q * 1.35 + 0.3, 5.8, 0.36, M.flat((38, 140, 132), 0.05), name="guard")
    m.box("move", -0.25, 6.0, -0.25, 0.25, 7.8, 0.25, M.on(M.wood((104, 74, 38)), M.slats((78, 52, 26), (124, 90, 50), 0.5, 0.25)), name="grip")
    m.box("move", -0.42, 7.7, -0.42, 0.42, 8.5, 0.42, dia, name="pommel")


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("shifter_") and callable(v)}
