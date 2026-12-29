"""Custom cars' alarms, immobilizers, remote starters and locks, the screen on their dash, and dashcams.

What moves on them isn't here: the game draws what's on a screen, at the places SCREEN below gives (the same as those in
com.reiko.cars.dash.ScreenFace), and an alarm's red light (client/dash/AlarmLamp.java).

A screen's zero is the front edge of the top of the dashboard, a little to the driver's side of the middle; it leans back TILT degrees
about that. An alarm's made twice: "led" is the light on top of the dash, for people to see through the windshield, and "box" is what's
under it. A dashcam stands on top of the dash."""
import custom_dims as D
import mats as M
import parts as P
from custom_wiring import BLACK, DARK, GREY, YELLOW

GLASS = M.flat((14, 17, 20), 0.0, edged=False)
TILT = 12.0
# Each screen: its left edge, its bottom edge, and how wide and how tall the picture is.
SCREEN = {"screen_clip": (-2.2, -0.7, 4.4, 2.6), "screen_touch": (-2.7, -3.3, 5.4, 3.2), "screen_tower": (-2.6, -4.0, 5.2, 5.8)}


# ---------------------------------------------------------------- alarms

def led(m):
    m.box("trim", -0.45, 0.0, -0.45, 0.45, 0.3, 0.45, BLACK, name="alarm_foot")
    m.box("trim", -0.2, 0.3, -0.2, 0.2, 0.55, 0.2, M.flat((92, 22, 20), 0.0, edged=False), name="alarm_led")


def horn_(m, x, y, z, r, mat):
    P.tube(m, "trim", (x, y, z - 0.6), (x, y, z + 0.1), r * 0.55, mat, 10, "alarm_horn")
    P.tube(m, "trim", (x, y, z + 0.1), (x, y, z + 0.7), r, mat, 12, "alarm_horn")
    P.roundel(m, "trim", (x, y, z + 0.74), 2, 1, r * 0.8, DARK, "alarm_horn", "ahorn%.2f" % r)


def alarm_siren(m, where):
    """A black horn, a box and a sticker."""
    if where == "led":
        return led(m)
    m.box("trim", -1.7, -1.9, -1.2, 1.7, 0.1, 0.2, BLACK, name="alarm_box")
    horn_(m, 0.0, -0.95, 0.5, 0.95, M.flat((52, 54, 60), 0.05))


def alarm_pager(m, where):
    if where == "led":
        led(m)
        m.rod("trim", (0.3, 0.2, -0.2), (0.5, 1.7, -0.6), 0.07, BLACK, "alarm_antenna")
        return
    m.box("trim", -1.9, -1.8, -1.2, 1.9, 0.1, 0.5, M.flat((44, 58, 84), 0.05), name="alarm_box")
    m.box("trim", -1.5, -0.7, 0.45, 0.3, -0.2, 0.6, M.flat((206, 214, 222), 0.0), name="alarm_label")
    for i, c in enumerate(((226, 58, 50), (244, 196, 48), (70, 190, 88))):
        m.box("trim", -1.4 + i * 0.6, -1.4, 0.45, -1.05 + i * 0.6, -1.05, 0.62, M.flat(c, 0.0, edged=False), name="alarm_lamp", share="alamp%d" % i)
    horn_(m, 1.15, -0.95, 0.6, 0.6, BLACK)


def alarm_talking(m, where):
    """It has a mouth, which is a mistake in a car alarm."""
    if where == "led":
        led(m)
        m.box("trim", -1.0, 0.0, -0.35, -0.5, 0.55, 0.35, BLACK, name="alarm_sensor")
        m.box("trim", -0.92, 0.12, 0.33, -0.58, 0.45, 0.4, M.flat((60, 90, 150), 0.0, edged=False), name="alarm_sensor")
        return
    m.box("trim", -2.2, -2.2, -1.2, 2.2, 0.1, 0.4, M.flat((206, 208, 212), 0.05), name="alarm_box")
    P.roundel(m, "trim", (-0.9, -1.05, 0.45), 2, 1, 0.9, M.on(BLACK, M.dots((120, 124, 130), [(0.3, 0.3), (0.7, 0.3), (0.5, 0.5), (0.3, 0.7), (0.7, 0.7)], 0.1)), "alarm_mouth")
    horn_(m, 1.2, -1.05, 0.5, 0.75, M.flat((190, 40, 36), 0.05))


# ---------------------------------------------------------------- immobilizers: on the side of the steering column, and remote starters under the dash

def immobilizer_switch(m):
    """Where the switch is, isn't for a model to say. This is only what it's wired to."""
    m.box("trim", -0.7, -1.0, -1.4, 0.7, 0.6, 0.6, BLACK, name="immobilizer_box")
    m.box("trim", -0.45, -0.7, 0.55, 0.45, 0.3, 0.7, YELLOW, name="immobilizer_relay")


def immobilizer_chip(m):
    m.ring("trim", (0, 0, 0.5), 0.55, 1.0, 0.25, 14, M.flat((52, 54, 60), 0.04), 2, "immobilizer_ring", "imring")
    m.box("trim", 0.5, -1.1, -1.3, 1.6, 0.5, 0.2, M.flat((38, 96, 62), 0.05), name="immobilizer_board")
    for y in (-0.8, -0.3, 0.2):
        m.box("trim", 1.55, y - 0.15, -1.0, 1.7, y + 0.15, -0.1, DARK, name="immobilizer_chip", share="imchip")


def immobilizer_tracker(m):
    m.box("trim", -0.9, -1.2, -1.6, 0.9, 0.5, 0.5, M.flat((64, 68, 76), 0.05), name="immobilizer_box")
    m.box("trim", -0.6, -0.9, 0.45, 0.6, 0.1, 0.6, M.flat((230, 126, 40), 0.03), name="immobilizer_label")
    m.box("trim", 0.35, 0.2, 0.45, 0.65, 0.4, 0.62, M.flat((90, 230, 130), 0.0, edged=False), name="immobilizer_lamp")
    P.roundel(m, "trim", (-0.2, 0.52, -0.6), 1, 1, 0.55, M.flat((214, 218, 224), 0.03), "immobilizer_antenna")


def remote_start(m):
    m.box("trim", -1.8, -1.2, -1.4, 1.8, 0.1, 0.8, BLACK, name="starter_box")
    for x in (-1.2, -0.4, 0.4, 1.2):
        m.box("trim", x - 0.28, -0.9, 0.75, x + 0.28, -0.3, 0.95, M.flat((206, 208, 212), 0.03), name="starter_plug", share="rplug")


def remote_start_long(m):
    m.box("trim", -2.2, -1.5, -1.6, 2.2, 0.1, 0.8, M.slats((74, 77, 84), (38, 39, 43), 0.6, 0.2), name="starter_box")
    for x in (-1.6, -0.8, 0.0, 0.8):
        m.box("trim", x - 0.28, -1.1, 0.75, x + 0.28, -0.5, 0.95, M.flat((206, 208, 212), 0.03), name="starter_plug", share="rplug")
    m.box("trim", 1.3, -1.1, 0.75, 1.9, -0.5, 0.95, M.flat((70, 190, 88), 0.0, edged=False), name="starter_lamp")
    m.rod("trim", (2.0, 0.0, -1.2), (2.4, 5.4, -1.9), 0.09, BLACK, "starter_antenna")


# ---------------------------------------------------------------- locks: on the back edge of each front door

def locks_deadbolt(m):
    m.box("trim", -0.5, -1.6, -1.1, 0.5, 1.6, 1.1, M.brushed((150, 154, 162)), name="lock_case")
    m.box("trim", -0.3, -0.5, 1.1, 0.3, 0.5, 2.0, M.brushed((206, 164, 84)), name="lock_bolt")
    for y in (-1.2, 1.2):
        m.box("trim", 0.45, y - 0.2, -0.7, 0.6, y + 0.2, -0.3, M.steel, name="screw", share="lscrew")
    P.roundel(m, "trim", (-0.55, 0, -0.1), 0, -1, 0.42, M.brushed((206, 164, 84)), "lock_face")


# ---------------------------------------------------------------- screens

def panel(m, id, mat, bezel, deep, z=0.0):
    x, y, w, h = SCREEN[id]
    m.box("trim", x - bezel, y - bezel, z - deep, x + w + bezel, y + h + bezel, z, mat, name="screen")
    m.box("trim", x, y, z - 0.02, x + w, y + h, z + 0.04, GLASS, name="screen_glass")


def screen_clip(m):
    """On a clip and a bendy arm, with a wire to the lighter."""
    with m.placed((-TILT, 0, 0), (0, 0, 0)):
        panel(m, "screen_clip", BLACK, 0.24, 0.5, 0.9)
        m.box("trim", -0.7, -1.7, 0.0, 0.7, -0.9, 0.45, GREY, name="screen_clip")
    m.rod("trim", (0, -1.4, -0.4), (0, -1.1, 0.4), 0.28, BLACK, "screen_arm")
    m.rod("trim", (1.6, -0.9, 0.3), (2.4, -3.2, 0.2), 0.1, DARK, "screen_wire")
    m.rod("trim", (2.4, -3.2, 0.2), (1.8, -4.0, 0.0), 0.1, DARK, "screen_wire")
    P.tube(m, "trim", (1.8, -4.0, -0.4), (1.8, -4.0, 0.5), 0.4, BLACK, 10, "lighter_plug")


def screen_touch(m):
    """Flush with the dash, with a knob for whoever misses knobs."""
    with m.placed((-TILT, 0, 0), (0, 0, 0)):
        panel(m, "screen_touch", M.flat((30, 31, 35), 0.03), 0.3, 1.2, 0.8)
        P.tube(m, "trim", (3.35, -0.75, 0.2), (3.35, -0.75, 1.05), 0.34, M.brushed((196, 199, 205)), 12, "screen_knob")
        m.box("trim", 2.95, -3.55, -0.4, 3.75, 0.15, 0.5, M.flat((30, 31, 35), 0.03), name="screen_side")


def screen_tower(m):
    with m.placed((-TILT, 0, 0), (0, 0, 0)):
        panel(m, "screen_tower", M.flat((24, 25, 28), 0.02), 0.22, 0.6, 0.9)
        x, y, w, h = SCREEN["screen_tower"]
        m.box("trim", x - 0.22, y - 0.34, 0.2, x + w + 0.22, y - 0.22, 0.95, M.brushed((196, 199, 205)), name="screen_trim")
    m.box("trim", -1.2, -3.2, -0.9, 1.2, -0.6, 0.3, BLACK, name="screen_mount")


# ---------------------------------------------------------------- dashcams: on top of the dash, looking out (that's -z)

def eye_(m, y, z, sign, r=0.42):
    P.tube(m, "trim", (0, y, z), (0, y, z + sign * 0.35), r, BLACK, 10, "dashcam_ring", "dcr%.2f" % r)
    P.roundel(m, "trim", (0, y, z + sign * 0.38), 2, sign, r * 0.78, M.on(M.flat((30, 44, 84), 0.0), M.dots((206, 222, 250), [(0.36, 0.34)], 0.1)), "dashcam_glass", "dcg%d" % sign)


def dashcam_front(m):
    P.roundel(m, "trim", (0, 0.06, 0), 1, 1, 0.8, DARK, "dashcam_sucker")
    m.box("trim", -0.2, 0.0, -0.2, 0.2, 1.0, 0.2, BLACK, name="dashcam_stalk")
    m.box("trim", -0.95, 0.9, -0.35, 0.95, 2.0, 0.4, M.flat((38, 40, 46), 0.04), name="dashcam")
    eye_(m, 1.45, -0.35, -1)
    m.box("trim", -0.7, 1.1, 0.38, 0.4, 1.8, 0.44, M.flat((60, 96, 130), 0.0, edged=False), name="dashcam_screen")
    m.box("trim", 0.58, 1.6, 0.38, 0.76, 1.78, 0.46, M.flat((220, 40, 36), 0.0, edged=False), name="dashcam_lamp")


def dashcam_dual(m):
    P.roundel(m, "trim", (0, 0.06, 0), 1, 1, 0.8, DARK, "dashcam_sucker")
    m.box("trim", -0.2, 0.0, -0.2, 0.2, 1.0, 0.2, BLACK, name="dashcam_stalk")
    P.tube(m, "trim", (-1.4, 1.5, 0), (1.4, 1.5, 0), 0.62, M.flat((38, 40, 46), 0.04), 12, "dashcam")
    eye_(m, 1.5, -0.4, -1, 0.44)
    eye_(m, 1.5, 0.4, 1, 0.36)
    m.box("trim", 0.95, 1.7, 0.45, 1.12, 1.86, 0.62, M.flat((220, 40, 36), 0.0, edged=False), name="dashcam_lamp")


# ---------------------------------------------------------------- for the inventory's pictures

def picture(tall):
    """What's on a screen, near enough: a map, with a road and a way to go."""
    def f(F, rgba):
        import numpy as np
        u, v = F.a / F.w, F.b / F.h
        rgba[..., :3] = (104, 152, 70)
        rgba[(v > 0.55 + 0.1 * np.sin(u * 7)), :3] = (74, 112, 200)
        road = np.abs(u - 0.42 - 0.18 * np.sin(v * 4)) < 0.07
        rgba[road, :3] = (92, 94, 100)
        rgba[road & (v < 0.55), :3] = (90, 200, 250)
        rgba[np.hypot(u - 0.44, (v - 0.56) * F.h / F.w) < 0.09, :3] = (250, 252, 255)
        rgba[(np.hypot(u - 0.75, (v - 0.25) * F.h / F.w) < 0.08), :3] = (226, 58, 50)
        rgba[v > (0.9 if tall else 0.84), :3] = (24, 27, 34)
    return f


def dressed(m, id):
    if id.startswith("alarm_"):
        globals()[id](m, "box")
        return
    globals()[id](m)
    x, y, w, h = SCREEN[id]
    with m.placed((-TILT, 0, 0), (0, 0, 0)):
        z = 0.8 if id == "screen_touch" else 0.9
        m.box("trim", x, y, z, x + w, y + h, z + 0.1, picture(id == "screen_tower"), name="picture")


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places."""
    s, c = f.size, f.cabin
    under = s.belt - 4.3
    at = lambda x, y, z, turned=False, mirrored=False, v="": (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), mirrored, turned)
    wheel = min(s.seat + 6.2, s.belt + 0.6)
    x = D.seat_x(s)
    return {
        "alarm": [at(-s.W * 0.70, s.belt + 0.3, f.cowl + 1.6, v="led"), at(-s.W * 0.80, under - 0.1, f.cowl + 2.6, v="box")],
        "immobilizer": [at(-x + 1.5, wheel - 1.7, f.cowl + max(6.0, c.rows[0] - 6.0) - 2.6)],
        "remote_start": [at(s.W * 0.20 - 0.5, under - 0.1, f.cowl + 1.9)],  # (clear of an engine computer)
        "door_locks": [at(q * (s.W - 1.5), s.mid + 0.6, f.cowl + D.DOORS[c.id + "f"].z1 - 1.8, mirrored=q > 0) for q in (-1, 1)],
        "dash_screen": [at(-0.9, s.belt + 0.3, f.cowl + 4.2)],
        "dashcam": [at(s.W * 0.60, s.belt + 0.3, f.cowl + 1.9)],
    }


PARTS = {k: ("alarm", v) for k, v in dict(globals()).items() if k.startswith("alarm_") and callable(v)}
PARTS |= {k: ("one", v) for k, v in dict(globals()).items() if k.split("_")[0] in ("immobilizer", "remote", "locks", "screen", "dashcam") and callable(v)}
