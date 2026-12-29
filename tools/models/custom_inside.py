"""Custom cars' interiors: seats, steering wheels and dashboards."""
import numpy as np

import custom_dims as D
import mats as M
import parts as P
from custom_front import CARBON
from kit import S

# ---------------------------------------------------------------- one seat; zero is the hips of whoever's in it

CLOTH, CLOTH2 = M.cloth((70, 74, 84), (62, 66, 76)), M.cloth((98, 104, 118), (88, 94, 108), 0.5)


def seat_cloth(m):
    P.seat(m, 0, 0, 0, 7.4, mat=CLOTH, insert=CLOTH2, side=-1)


def seat_leather(m):
    """Stitched and bolstered, with a badge pressed into the headrest."""
    tan = M.leather((146, 98, 58), piping=(206, 170, 120))
    P.seat(m, 0, 0, 0, 7.8, mat=tan, insert=M.leather((164, 114, 70), seam=1.25), side=-1)
    for q in (-1, 1):
        m.box("trim", q * 4.1 - 0.35, 2.6, -2.6, q * 4.1 + 0.35, 3.4, 2.0, tan, name="armrest")


def seat_race(m):
    """A shell with a harness."""
    red = M.cloth((186, 34, 36), (170, 28, 30), 0.5)
    P.seat(m, 0, 0, 0, 7.4, high=13.5, mat=CARBON, insert=red, rake=14, head=False, belt=False)
    with m.placed((14, 0, 0), (0, -0.6, 1.8)):
        for q in (-1, 1):
            m.box("trim", q * 1.5 - 0.45, -0.2, 1.05, q * 1.5 + 0.45, 11.6, 1.3, M.flat((240, 196, 30), 0.05, edged=False), name="harness")
            m.box("trim", q * 3.4 - 0.5, 7.0, -0.4, q * 3.4 + 0.5, 11.0, 2.2, CARBON, name="seat_wing")
        m.box("trim", -0.9, 3.0, 0.9, 0.9, 4.4, 1.2, M.steel, name="harness_buckle")
        m.box("trim", -2.4, 11.4, 1.0, 2.4, 14.0, 2.3, {"*": CARBON, "north": red}, name="headrest")


def seat_tuck(m):
    """Low-backed, buttoned and pleated, with chrome piping."""
    white = M.leather((226, 220, 206), seam=1.0)
    P.seat(m, 0, 0, 0, 8.6, high=9.4, mat=M.leather((176, 40, 42)), insert=white, rake=14, head=False, belt=False)
    m.box("trim", -4.2, -1.0, -4.65, 4.2, -0.7, -4.3, M.chrome, name="seat_trim")


def seat_crate(m):
    """An actual crate, with a blanket on it."""
    slats = M.on(M.wood((156, 116, 72)), M.slats((112, 80, 46), (164, 124, 78), 1.25, 0.25))
    m.box("trim", -3.4, -3.0, -4.0, 3.4, -0.6, 2.2, slats, name="crate")
    m.box("trim", -3.7, -0.6, -4.2, 3.7, 0.0, 2.4, M.cloth((86, 110, 78), (150, 60, 52), 1.5), name="blanket")
    m.box("trim", -3.4, 0.0, 1.8, 3.4, 7.6, 2.8, slats, rot=(10, 0, 0), pivot=(0, 0, 2.2), name="crate_back")


# ---------------------------------------------------------------- steering wheels; zero is its middle

def wheel_standard(m):
    P.steering(m, 0, 0, 0, 2.9)


def wheel_wood(m):
    """Big and thin, polished, on drilled spokes."""
    P.steering(m, 0, 0, 0, 3.3, 28, mat=M.wood((132, 76, 38)), spokes=(90, -90, 180), hub=M.chrome)


def wheel_sport(m):
    """Small and fat, flat along the bottom."""
    P.steering(m, 0, 0, 0, 2.6, 20, mat=M.leather((40, 41, 46)), spokes=(90, -90, 150, -150), hub=M.flat((176, 34, 36), 0.04))
    with m.placed((-20, 0, 0), (0, 0, 0)):
        m.box("trim", -0.5, 2.1, -0.35, 0.5, 2.75, 0.35, M.flat((240, 196, 30), 0.03), name="centre_mark")


def wheel_yoke(m):
    """Two grips and a screen."""
    with m.placed((-20, 0, 0), (0, 0, 0)):
        for q in (-1, 1):
            m.box("trim", q * 2.6 - 0.45, -1.7, -0.4, q * 2.6 + 0.45, 1.5, 0.4, M.leather((40, 41, 46)), name="yoke_grip")
            m.box("trim", q * 1.7 - 0.9, 0.9, -0.3, q * 1.7 + 0.9, 1.6, 0.3, CARBON, name="yoke")
            m.box("trim", q * 1.7 - 0.9, -1.7, -0.3, q * 1.7 + 0.9, -1.0, 0.3, CARBON, name="yoke")
            m.box("lights", q * 1.25 - 0.25, -0.8, 0.2, q * 1.25 + 0.25, -0.4, 0.42, M.glow_red if q < 0 else M.flat((60, 200, 90), 0.02), name="button")
        m.box("trim", -1.5, -1.3, -0.35, 1.5, 1.3, 0.3, CARBON, name="yoke_hub")
        m.box("lights", -1.0, -0.1, 0.25, 1.0, 1.0, 0.4, {"*": M.black, "south": P.gauges("screen")}, name="yoke_screen")
        m.box("trim", -0.5, -0.5, -4.0, 0.5, 0.5, -0.3, M.plastic, name="steering_column")


# ---------------------------------------------------------------- dashboards, from the cowl back; zero is the cowl

def slab(m, s, mat, top=None, z1=4.2, h=4.6, drop=0.0):
    x = s.W - 2.4
    y1 = s.belt + 0.3 - drop
    m.box("trim", -x, y1 - h, 0.9, x, y1, z1, {"*": mat, "up": top or mat}, name="dashboard", split=15)
    return x, y1


def driver(s):
    return -round(D.seat_x(s), 2)


def cluster(m, x, y, z, w=5.0, h=2.4, kind="round", shell=None):
    m.box("trim", x - w / 2 - 0.3, y - 0.2, z - 1.6, x + w / 2 + 0.3, y + h + 0.3, z + 0.1, shell or M.black, name="gauge_hood")
    m.box("lights", x - w / 2, y + 0.1, z, x + w / 2, y + h - 0.1, z + 0.2, {"*": M.black, "south": P.gauges(kind)}, name="gauges")


def dash_basic(m, s):
    x, y = slab(m, s, M.plastic, M.soft)
    d = driver(s)
    cluster(m, d, y - 1.2, 4.0)
    m.box("lights", -1.6, y - 2.4, 4.1, 1.6, y - 0.8, 4.35, {"*": M.black, "south": P.screen("radio")}, name="radio")
    for vx in (-x + 1.6, -2.9, 2.9, x - 1.6):
        P.vent(m, vx, y - 1.4, 4.25)
    m.box("trim", 3.4, y - 4.2, 4.1, x - 0.8, y - 2.4, 4.4, M.soft, name="glove_box")
    m.box("trim", (3.4 + x - 0.8) / 2 - 0.6, y - 2.9, 4.35, (3.4 + x - 0.8) / 2 + 0.6, y - 2.6, 4.6, M.black, name="glove_box")


def dash_wood(m, s):
    """Polished timber, chrome rings, a row of round dials and a clock."""
    x, y = slab(m, s, M.leather((116, 74, 44)), M.leather((74, 48, 32)))
    m.box("trim", -x + 0.4, y - 3.2, 4.1, x - 0.4, y - 0.4, 4.4, M.wood((128, 74, 38)), name="wood_panel", split=15)
    d = driver(s)
    for i, dx in enumerate((-1.7, 1.7)):
        P.tube(m, "trim", (d + dx, y - 1.8, 4.3), (d + dx, y - 1.8, 4.65), 1.35, M.chrome, 10, "dial", "dial")
        P.roundel(m, "lights", (d + dx, y - 1.8, 4.7), 2, 1, 1.12, dial, "dial")
    for dx in (-1.6, 0.0, 1.6):
        P.tube(m, "trim", (dx + 0.6, y - 1.8, 4.3), (dx + 0.6, y - 1.8, 4.55), 0.72, M.chrome, 8, "dial", "dials")
        P.roundel(m, "lights", (dx + 0.6, y - 1.8, 4.6), 2, 1, 0.56, dial, "dial")
    m.box("trim", x - 5.4, y - 2.9, 4.3, x - 1.0, y - 0.8, 4.55, M.wood((146, 88, 48)), name="glove_box")
    m.box("trim", x - 3.5, y - 1.5, 4.5, x - 2.9, y - 1.1, 4.8, M.chrome, name="glove_box")


def dial(F, rgba):
    rr, th = np.hypot(F.a - F.w / 2, F.b - F.h / 2), np.arctan2(F.b - F.h / 2, F.a - F.w / 2)
    rgba[..., :3] = (236, 230, 210)
    rgba[(rr > F.w * 0.36) & (np.floor(th * 4).astype(int) % 2 == 0), :3] = (60, 56, 50)
    rgba[(np.abs(np.sin(th + 0.9)) * rr < 0.2) & (np.cos(th + 0.9) > -0.2), :3] = (196, 40, 30)


def dash_digital(m, s):
    """Screens, side to side."""
    x, y = slab(m, s, M.leather((44, 46, 52)), M.leather((36, 37, 42)), h=4.0)
    d = driver(s)
    m.box("trim", d - 3.2, y - 0.6, 3.6, x * 0.45, y + 1.7, 4.0, M.black, rot=(-6, 0, 0), name="screen")
    m.box("lights", d - 3.0, y - 0.4, 3.9, d + 3.0, y + 1.5, 4.15, {"*": M.black, "south": P.gauges("screen")}, rot=(-6, 0, 0), name="gauges")
    m.box("lights", d + 3.4, y - 0.4, 3.9, x * 0.45 - 0.3, y + 1.5, 4.15, {"*": M.black, "south": P.screen("map")}, rot=(-6, 0, 0), name="screen")
    m.box("lights", -x + 0.4, y - 1.6, 4.1, x - 0.4, y - 1.4, 4.3, M.flat((70, 160, 255), 0.02, edged=False), name="ambient_light", split=15)
    m.box("trim", -1.6, y - 4.1, 3.4, 1.6, y - 2.0, 4.9, M.leather((52, 54, 60)), name="console")  # (no lower: a switch panel hangs there)


def dash_race(m, s):
    """Bare metal: a tacho, toggle switches, a fire bottle's pull."""
    x = s.W - 2.4
    y = s.belt + 0.1
    m.box("trim", -x, y - 3.4, 1.0, x, y - 0.2, 1.6, M.on(M.brushed((150, 153, 160)), M.dots((90, 92, 98), [(i / 12, 0.2) for i in range(1, 12)], 0.2)), name="dash_panel", split=15)
    m.rod("trim", (-x, y - 0.6, 3.6), (x, y - 0.6, 3.6), 0.4, M.flat((206, 40, 36), 0.05), "dash_bar", square=False)
    d = driver(s)
    P.tube(m, "trim", (d, y + 0.6, 2.6), (d, y + 0.6, 4.0), 1.7, M.black, 12, "tacho", "tacho")
    P.roundel(m, "lights", (d, y + 0.6, 4.08), 2, 1, 1.45, tacho, "tacho")
    m.box("trim", d + 2.4, y - 0.4, 2.6, d + 3.2, y + 0.4, 3.8, M.black, name="shift_light")
    m.box("lights", d + 2.5, y - 0.2, 3.8, d + 3.1, y + 0.3, 3.95, M.glow_red, name="shift_light")
    m.box("trim", -2.0, y - 2.8, 1.6, 4.4, y - 0.8, 2.6, CARBON, name="switch_panel")
    for i in range(6):
        xx = -1.4 + i * 1.0
        m.box("trim", xx - 0.15, y - 1.9, 2.55, xx + 0.15, y - 1.3, 3.0, M.chrome, rot=(20, 0, 0), name="toggle", share="toggle")
        m.box("lights", xx - 0.15, y - 2.5, 2.55, xx + 0.15, y - 2.2, 2.72, M.glow_red if i % 2 else M.flat((70, 210, 90), 0.02), name="warning_lamp")
    m.ring("trim", (x - 2.0, y - 2.0, 2.2), 0.5, 0.9, 0.2, 8, M.flat((220, 40, 36), 0.03), 2, "fire_pull", "pull")


def tacho(F, rgba):
    rr, th = np.hypot(F.a - F.w / 2, F.b - F.h / 2), np.arctan2(F.b - F.h / 2, F.a - F.w / 2)
    rgba[..., :3] = (18, 19, 22)
    ring = (rr > F.w * 0.34) & (rr < F.w * 0.44)
    rgba[ring & (np.floor(th * 5).astype(int) % 2 == 0), :3] = (232, 234, 238)
    rgba[ring & (th > -0.9) & (th < 0.5), :3] = (232, 40, 36)
    rgba[(np.abs(np.sin(th + 0.5)) * rr < 0.2) & (np.cos(th + 0.5) > -0.2), :3] = (255, 120, 40)


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("seat", "wheel") and callable(v)}
PARTS |= {k: ("size", v) for k, v in dict(globals()).items() if k.startswith("dash_") and callable(v)}
