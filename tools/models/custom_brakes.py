"""What sets how a custom car's brakes are shared out, front and back: a valve in the line, a knob on a cable, a pair of cylinders with a bar
between them, and an anti-lock pump. (The brakes themselves are in custom_wheels.py; ones players make are shaped by the game.)

"foot" stands on the floor against the firewall, in front of the driver: its zero's in the middle of its foot there, and it comes out at +z.
"knob" is under the edge of the dashboard, to the left of the wheel, and hangs down from zero."""
import mats as M
import parts as P
from custom_wiring import BLACK, DARK, GREY

BRASS = M.flat((206, 164, 78), 0.05)
RED = M.flat((206, 40, 34), 0.03)
ALLOY = M.brushed((186, 189, 196))
LINE = M.flat((196, 118, 70), 0.04)
RUBBER = M.flat((38, 40, 45), 0.08)
FLUID = M.flat((226, 206, 140), 0.02)


def line(m, points, r=0.09):
    """A brake line, bent round to each of `points`."""
    for a, b in zip(points, points[1:]):
        m.rod("trim", a, b, r, LINE, "bias_line")


def dial(m, r, mat):
    """A knob to turn, facing whoever's driving, on a plate with a mark at each end of how far it goes."""
    m.box("trim", -1.3, -2.6, 0.0, 1.3, 0.0, 0.22, {"*": BLACK, "south": M.on(M.flat((24, 25, 29), 0.0), M.dots((236, 238, 240), [(0.12, 0.88)], 0.14), M.dots((226, 58, 50), [(0.88, 0.88)], 0.14))}, name="bias_plate")
    P.tube(m, "trim", (0, -1.2, 0.2), (0, -1.2, 0.75), r, mat, 14, "bias_knob", "bias_knob")
    P.tube(m, "trim", (0, -1.2, 0.75), (0, -1.2, 1.0), r * 0.7, mat, 10, "bias_grip", "bias_grip")
    m.box("trim", -0.12, -1.2, 1.0, 0.12, -1.2 + r * 0.7, 1.08, M.flat((250, 250, 250)), name="bias_pointer")


def pedal(m, x, top, wide, swing=0.0):
    """Hung from above, with a pad of rubber on the end of it."""
    m.rod("trim", (x, top, 0.9), (x, 1.0, 1.9 + swing), 0.16, ALLOY, "pedal_arm")
    m.box("trim", x - wide, 0.35, 1.7 + swing, x + wide, 1.45, 2.05 + swing, {"*": ALLOY, "south": RUBBER}, rot=(-18, 0, 0), name="pedal_pad", share="pedal%d" % round(wide * 10))


def bias_valve(m, where):
    """A brass block with one line in, one out, and a screw with a lever on the end of it."""
    m.box("trim", -1.2, 1.4, 0.0, 1.2, 3.0, 0.2, M.steel, name="valve_plate")
    P.tube(m, "trim", (-0.75, 2.2, 0.75), (0.95, 2.2, 0.75), 0.5, BRASS, 12, "valve_body")
    P.tube(m, "trim", (-1.2, 2.2, 0.75), (-0.75, 2.2, 0.75), 0.34, BRASS, 6, "valve_nut", "valve_nut")
    P.tube(m, "trim", (0.95, 2.2, 0.75), (1.5, 2.2, 0.75), 0.2, M.chrome, 8, "valve_screw")
    m.box("trim", 1.35, 1.9, 0.62, 1.6, 3.2, 0.88, RED, name="valve_lever")
    line(m, [(-1.2, 2.2, 0.75), (-1.9, 2.2, 0.6), (-1.9, 0.4, 0.3)])
    line(m, [(0.1, 1.8, 0.75), (0.1, 0.9, 0.7), (0.9, 0.2, 0.3)])


def bias_knob(m, where):
    if where == "knob":
        dial(m, 0.95, RED)
        return m.rod("trim", (0, -1.0, 0.0), (0.5, -1.6, -2.4), 0.14, BLACK, "bias_cable")
    # the cable comes to a screw that shifts the bar from one cylinder toward the other
    m.box("trim", -1.3, 1.5, 0.0, 1.3, 3.1, 0.22, M.steel, name="bias_mount")
    m.rod("trim", (-1.2, 2.3, 0.7), (1.2, 2.3, 0.7), 0.14, M.chrome, "bias_bar")
    for q in (-1, 1):
        m.box("trim", q * 0.75 - 0.24, 1.9, 0.2, q * 0.75 + 0.24, 2.7, 1.0, BRASS, name="bias_clevis", share="bias_clevis")
    P.tube(m, "trim", (-0.2, 2.3, 0.7), (0.2, 2.3, 0.7), 0.38, ALLOY, 10, "bias_bearing")
    m.rod("trim", (-1.2, 2.3, 0.7), (-1.9, 3.3, 0.9), 0.14, BLACK, "bias_cable")


def bias_pedals(m, where):
    if where == "knob":
        dial(m, 0.9, M.brushed((96, 102, 116)))
        return m.rod("trim", (0, -1.0, 0.0), (0.7, -1.5, -2.4), 0.14, RED, "bias_cable")
    # a frame bolted to the firewall, with two cylinders side by side and a pot over each
    m.box("trim", -2.3, 3.1, 0.0, 2.3, 3.5, 1.3, M.brushed((58, 62, 72)), name="pedal_frame")
    for q in (-1, 1):
        m.box("trim", q * 2.1 - 0.16, 1.9, 0.0, q * 2.1 + 0.16, 3.5, 1.3, M.brushed((58, 62, 72)), name="pedal_side", share="pedal_side")
        P.tube(m, "trim", (q * 0.62, 2.4, 0.0), (q * 0.62, 2.4, 0.95), 0.36, ALLOY, 10, "cylinder", "cylinder")
        m.box("trim", q * 0.62 - 0.36, 2.65, 0.1, q * 0.62 + 0.36, 3.1, 0.8, FLUID, name="pot", share="pot")
    m.rod("trim", (-1.1, 2.4, 1.05), (1.1, 2.4, 1.05), 0.14, M.chrome, "bias_bar")
    P.tube(m, "trim", (-0.18, 2.4, 1.05), (0.18, 2.4, 1.05), 0.34, BRASS, 10, "bias_bearing")
    pedal(m, 0.0, 3.1, 0.62)
    pedal(m, 1.55, 3.1, 0.4, -0.3)
    pedal(m, -1.55, 3.1, 0.55)


def bias_antilock(m, where):
    """A block of alloy with a pump's motor on one side, its brains on the other, and a line in it for every wheel."""
    m.box("trim", -1.7, 0.7, 0.0, 1.7, 1.0, 1.7, M.steel, name="pump_tray")
    m.box("trim", -0.6, 1.0, 0.1, 0.9, 2.9, 1.6, ALLOY, name="pump_block")
    P.tube(m, "trim", (0.9, 1.95, 0.85), (2.1, 1.95, 0.85), 0.72, BLACK, 14, "pump_motor")
    m.box("trim", -1.7, 1.0, 0.15, -0.6, 2.8, 1.55, {"*": DARK, "south": M.on(M.flat((34, 36, 41), 0.0), M.dots((250, 190, 60), [(0.3, 0.3), (0.5, 0.3), (0.7, 0.3)], 0.12))}, name="pump_brain")
    for i in range(4):
        x = -0.4 + i * 0.37
        P.tube(m, "trim", (x, 2.9, 0.5 + 0.35 * (i % 2)), (x, 3.12, 0.5 + 0.35 * (i % 2)), 0.15, BRASS, 6, "pump_nut", "pump_nut")
        line(m, [(x, 3.1, 0.5 + 0.35 * (i % 2)), (x + (i - 1.5) * 0.5, 3.6, 0.3), (x + (i - 1.5) * 0.9, 3.6, 0.05)], 0.07)
    m.rod("trim", (-1.2, 1.0, 1.0), (-1.9, 0.2, 0.3), 0.14, GREY, "pump_lead")


# ---------------------------------------------------------------- for the inventory's pictures

def dressed(m, id):
    make = globals()[id]
    make(m, "foot")
    if id in ("bias_knob", "bias_pedals"):
        with m.placed((0, 0, 0), (0, 0, 0), to=(2.6 if id == "bias_knob" else 3.6, 3.4, 0.6)):
            make(m, "knob")


# ---------------------------------------------------------------- where it all goes

def places(f):
    """{slot: [...]}, as in custom_dims.places. The game leaves out the one a part has no shape for."""
    import custom_dims as D
    s = f.size
    at = lambda x, y, z, v: (v, round(float(x), 3), round(float(y), 3), round(float(z), 3), False, False)
    x = D.seat_x(s)
    return {"brake_balance": [at(-x, s.floor + 0.05, f.cowl + 0.75, "foot"), at(-min(x + 2.9, s.W * 0.78), s.belt - 4.3, f.cowl + 4.3, "knob")]}


PARTS = {k: ("foot", v) for k, v in dict(globals()).items() if k in ("bias_valve", "bias_antilock")}
PARTS |= {k: ("balance", v) for k, v in dict(globals()).items() if k in ("bias_knob", "bias_pedals")}
