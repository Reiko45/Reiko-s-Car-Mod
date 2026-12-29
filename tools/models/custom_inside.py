"""Custom cars' steering wheels and dashboards. (Their seats are in custom_seats.py, their gear levers in custom_shifters.py, their
extra gauges in custom_gauges.py and what hangs from the mirror in custom_charms.py.)"""
import numpy as np

import custom_dims as D
import mats as M
import parts as P
from covers import MAIN, hide
from custom_front import CARBON
from custom_gauges import BLACK, IVORY, bar, dial, digits, mark

# ---------------------------------------------------------------- steering wheels; zero is its middle

def wheel_standard(m):
    P.steering(m, 0, 0, 0, 2.9, mat=hide(MAIN))


def wheel_wood(m):
    """Big and thin, polished, on drilled spokes."""
    P.steering(m, 0, 0, 0, 3.3, 28, mat=M.wood((132, 76, 38)), spokes=(90, -90, 180), hub=M.chrome)


def wheel_sport(m):
    """Small and fat, flat along the bottom."""
    P.steering(m, 0, 0, 0, 2.6, 20, mat=hide(MAIN), spokes=(90, -90, 150, -150), hub=M.flat((176, 34, 36), 0.04))
    with m.placed((-20, 0, 0), (0, 0, 0)):
        m.box("trim", -0.5, 2.1, -0.35, 0.5, 2.75, 0.35, M.flat((240, 196, 30), 0.03), name="centre_mark")


def wheel_yoke(m):
    """Two grips and a screen."""
    with m.placed((-20, 0, 0), (0, 0, 0)):
        for q in (-1, 1):
            m.box("trim", q * 2.6 - 0.45, -1.7, -0.4, q * 2.6 + 0.45, 1.5, 0.4, hide(MAIN), name="yoke_grip")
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


def cluster(m, x, y, z, w=5.0, h=2.4, shell=None, style=BLACK):
    """How fast, and how fast the engine's turning; and between them, fuel and heat."""
    m.box("trim", x - w / 2 - 0.3, y - 0.2, z - 1.6, x + w / 2 + 0.3, y + h + 0.3, z + 0.1, shell or M.black, name="gauge_hood")
    m.box("lights", x - w / 2, y + 0.1, z, x + w / 2, y + h - 0.1, z + 0.2, M.flat((14, 16, 20), 0.0, edged=False), name="gauges")
    r = h / 2 - 0.12
    dial(m, "speed", (x - w / 2 + r + 0.1, y + h / 2, z + 0.24), r, style, red=2)
    dial(m, "rpm", (x + w / 2 - r - 0.1, y + h / 2, z + 0.24), r, style, red=0.82)
    for i, (what, color) in enumerate((("fuel", (90, 220, 140)), ("temp", (255, 110, 70)))):
        bar(m, what, (x, y + h / 2 + 0.25 - i * 0.5, z + 0.26), w - 4 * r - 0.5, 0.25, color)


def dash_basic(m, s):
    x, y = slab(m, s, M.plastic, hide(MAIN, tops=True))
    d = driver(s)
    cluster(m, d, y - 1.2, 4.0, w=5.6)
    m.box("lights", -1.6, y - 2.4, 4.1, 1.6, y - 0.8, 4.35, {"*": M.black, "south": P.screen("radio")}, name="radio")
    for vx in (-x + 1.6, -2.9, 2.9, x - 1.6):
        P.vent(m, vx, y - 1.4, 4.25)
    m.box("trim", 3.4, y - 4.2, 4.1, x - 0.8, y - 2.4, 4.4, M.soft, name="glove_box")
    m.box("trim", (3.4 + x - 0.8) / 2 - 0.6, y - 2.9, 4.35, (3.4 + x - 0.8) / 2 + 0.6, y - 2.6, 4.6, M.black, name="glove_box")


def dash_wood(m, s):
    """Polished timber, chrome rings, a row of round dials and a clock."""
    x, y = slab(m, s, hide(MAIN), hide(MAIN, tops=True))
    m.box("trim", -x + 0.4, y - 3.2, 4.1, x - 0.4, y - 0.4, 4.4, M.wood((128, 74, 38)), name="wood_panel", split=15)
    d = driver(s)
    for dx, what in ((-1.7, "speed"), (1.7, "rpm")):
        dial(m, what, (d + dx, y - 1.8, 4.72), 1.2, IVORY, rim=M.chrome, red=0.82 if what == "rpm" else 2)
    for dx, what in ((-1.6, "fuel"), (0.0, "temp"), (1.6, "time")):
        dial(m, what, (dx + 0.6, y - 1.8, 4.62), 0.6, IVORY, rim=M.chrome, red=0.8 if what == "temp" else 2, needle=(28, 40, 84) if what == "time" else None)
    m.box("trim", x - 5.4, y - 2.9, 4.3, x - 1.0, y - 0.8, 4.55, M.wood((146, 88, 48)), name="glove_box")
    m.box("trim", x - 3.5, y - 1.5, 4.5, x - 2.9, y - 1.1, 4.8, M.chrome, name="glove_box")


def night(F, rgba):
    """A screen's glass, with a glow up from its foot."""
    t = F.b / F.h
    rgba[..., :3] = np.stack([14 + 10 * t, 24 + 34 * t, 44 + 60 * t], -1)
    rgba[(F.a < 0.27) | (F.a > F.w - 0.27) | (F.b < 0.27) | (F.b > F.h - 0.27), :3] = (12, 13, 16)


def dash_digital(m, s):
    """Screens, side to side."""
    x, y = slab(m, s, hide(MAIN), hide(MAIN, tops=True), h=4.0)
    d = driver(s)
    m.box("trim", d - 3.2, y - 0.6, 3.6, x * 0.45, y + 1.7, 4.0, M.black, rot=(-6, 0, 0), name="screen")
    m.box("lights", d - 3.0, y - 0.4, 3.9, d + 3.0, y + 1.5, 4.15, {"*": M.black, "south": night}, rot=(-6, 0, 0), name="gauges")
    m.box("lights", d + 3.4, y - 0.4, 3.9, x * 0.45 - 0.3, y + 1.5, 4.15, {"*": M.black, "south": P.screen("map")}, rot=(-6, 0, 0), name="screen")
    with m.placed((-6, 0, 0), (d, y + 0.55, 4.0)):
        digits(m, "speed", (d - 1.5, y + 0.62, 4.22), 1.15, (236, 246, 255))
        bar(m, "rpm", (d, y + 1.28, 4.22), 5.2, 0.22, (90, 190, 255))
        for i, (what, color) in enumerate((("fuel", (110, 240, 170)), ("temp", (255, 130, 90)))):
            bar(m, what, (d + 1.5, y + 0.8 - i * 0.5, 4.22), 2.2, 0.25, color)
    m.box("lights", -x + 0.4, y - 1.6, 4.1, x - 0.4, y - 1.4, 4.3, M.flat((70, 160, 255), 0.02, edged=False), name="ambient_light", split=15)
    m.box("trim", -1.6, y - 4.1, 3.4, 1.6, y - 2.0, 4.9, hide(MAIN), name="console")  # (no lower: a switch panel hangs there)


def dash_race(m, s):
    """Bare metal: a tacho, toggle switches, a fire bottle's pull."""
    x = s.W - 2.4
    y = s.belt + 0.1
    m.box("trim", -x, y - 3.4, 1.0, x, y - 0.2, 1.6, M.on(M.brushed((150, 153, 160)), M.dots((90, 92, 98), [(i / 12, 0.2) for i in range(1, 12)], 0.2)), name="dash_panel", split=15)
    m.rod("trim", (-x, y - 0.6, 3.6), (x, y - 0.6, 3.6), 0.4, M.flat((206, 40, 36), 0.05), "dash_bar", square=False)
    d = driver(s)
    dial(m, "rpm", (d, y + 0.6, 4.08), 1.45, BLACK, rim=M.black, red=0.82, depth=1.4, big=True)
    m.box("trim", d + 2.4, y - 0.4, 2.6, d + 3.2, y + 0.4, 3.8, M.black, name="shift_light")
    m.box("trim", d + 2.5, y - 0.2, 3.8, d + 3.1, y + 0.3, 3.95, M.flat((110, 28, 24), 0.03), name="shift_light")
    mark(m, "shift", "lamp", (d + 2.8, y + 0.05, 4.0), 0.28, 0, 0, (255, 60, 40))
    m.box("trim", -2.0, y - 2.8, 1.6, 4.4, y - 0.8, 2.6, CARBON, name="switch_panel")
    for i in range(6):
        xx = -1.4 + i * 1.0
        m.box("trim", xx - 0.15, y - 1.9, 2.55, xx + 0.15, y - 1.3, 3.0, M.chrome, rot=(20, 0, 0), name="toggle", share="toggle")
        m.box("lights", xx - 0.15, y - 2.5, 2.55, xx + 0.15, y - 2.2, 2.72, M.glow_red if i % 2 else M.flat((70, 210, 90), 0.02), name="warning_lamp")
    m.ring("trim", (x - 2.0, y - 2.0, 2.2), 0.5, 0.9, 0.2, 8, M.flat((220, 40, 36), 0.03), 2, "fire_pull", "pull")


PARTS = {k: ("one", v) for k, v in dict(globals()).items() if k.startswith("wheel_") and callable(v)}
PARTS |= {k: ("size", v) for k, v in dict(globals()).items() if k.startswith("dash_") and callable(v)}
