"""A machine shop: the lathe, two blocks wide, and the milling machine, two blocks tall. What moves on them is saved on its own, as it
stands with nothing to do, for the game to turn and slide (see MachineRenderer): the chuck, carriage and tool; the table and spindle."""
import math

import numpy as np

import mats as M
import parts as P
from blockkit import STEEL, Block, T, cab, face, glow_text, pole
from tuning import dial

GREEN = M.coat((74, 116, 100), 0.6)
CREAM = M.coat((226, 218, 194), 0.5)
IRON = M.flat((96, 101, 108), 0.07)
WAYS = M.brushed((176, 181, 187), along="a")
GOLD = M.flat((226, 178, 62), 0.05)
RED = M.flat((200, 36, 30), 0.04)

AXIS = 13.5  # how high the lathe's spindle is
MILL_Z = -1.5  # how far toward the front the milling machine's is


def handwheel(m, c, r, ax=2, d=-1, grip=20.0):
    """A cranked wheel, on a shaft along `ax`, facing `d`."""
    i, j = [k for k in range(3) if k != ax]
    m.ring(T, c, r * 0.78, r, 0.22, 16, M.chrome, ax, "handwheel", "handwheel%.1f%d" % (r, ax))
    hub = list(c)
    hub[ax] -= d * 0.6
    end = list(c)
    end[ax] += d * 0.3
    P.tube(m, T, tuple(hub), tuple(end), r * 0.24, IRON, 8, "handwheel_hub")
    for a in (0, 120, 240):
        t = math.radians(a + grip)
        p = list(c)
        p[i] += math.cos(t) * r * 0.86
        p[j] += math.sin(t) * r * 0.86
        m.rod(T, tuple(c), tuple(p), 0.16, IRON, "handwheel_spoke")
    t = math.radians(grip)
    a = list(c)
    a[i] += math.cos(t) * r * 0.88
    a[j] += math.sin(t) * r * 0.88
    b = list(a)
    b[ax] += d * 1.3
    P.tube(m, T, tuple(a), tuple(b), 0.3, M.black, 8, "handwheel_grip")


def lever(m, a, b, ball=(24, 24, 26)):
    m.rod(T, a, b, 0.2, M.chrome, "lever")
    m.box(T, *(v - 0.42 for v in b), *(v + 0.42 for v in b), M.flat(ball, 0.03), name="lever_ball")


def readout(m, x, y, z, texts, w=5.0):
    """Two rows of glowing numbers in a black box, to the front: where the machine's got to."""
    h = 2.1 * len(texts) + 0.5
    m.box(T, x - w / 2, y, z, x + w / 2, y + h, z + 1.1, M.black, name="readout")
    m.box(T, x - w / 2 - 0.12, y - 0.12, z + 0.2, x + w / 2 + 0.12, y + h + 0.12, z + 0.9, CREAM, name="readout_case")
    for i, (text, c) in enumerate(texts):
        top = y + h - 0.25 - i * 2.1
        face(m, x - w / 2 + 0.25, x + w / 2 - 0.25, top - 2.0, top, z - 0.03, glow_text(text, 0.25, c), "lights", "readout_row", ao=0)


def lathe():
    """It stands on two cabinets, its headstock at the viewer's left (over the middle block), its tailstock over the one beside it."""
    m = Block("lathe", "Lathe")
    # the cabinets, with a chip tray across them
    for x0, x1, doors in ((-7.4, 7.4, 2), (-23.4, -14.4, 1)):
        cab(m, x0 + 0.5, x1 - 0.5, 0.0, 1.0, -4.0, 5.2, 0.6, M.black, top=False, name="kick")
        cab(m, x0, x1, 1.0, 6.4, -4.6, 5.8, 0.8, GREEN, top=False, name="cabinet")
        w = (x1 - x0 - 1.8) / doors
        for i in range(doors):
            a = x0 + 0.9 + i * w
            m.box(T, a + 0.12, 1.7, -4.85, a + w - 0.12, 5.7, -4.5, GREEN, name="cabinet_door")
            m.box(T, a + w - 1.0, 3.2, -5.15, a + w - 0.6, 4.6, -4.8, M.chrome, name="cabinet_handle")
            for k in range(3):
                m.box(T, a + 0.8, 4.5 + k * 0.36, -4.92, a + w - 2.0, 4.66 + k * 0.36, -4.82, M.black, name="cabinet_vent")
    m.box(T, -14.4, 1.0, 3.6, -7.4, 6.4, 4.4, GREEN, name="modesty", split=10)
    m.box(T, -23.6, 6.4, -5.2, 7.6, 6.7, 6.0, IRON, name="tray", split=12)
    for a, b, c, d in ((-23.6, -5.2, 7.6, -4.9), (-23.6, 5.7, 7.6, 6.0), (-23.6, -4.9, -23.3, 5.7), (7.3, -4.9, 7.6, 5.7)):
        m.box(T, a, 6.7, b, c, 7.3, d, IRON, name="tray_lip", split=12)
    rng = np.random.default_rng(4)
    for i in range(26):  # (chips in it)
        x, z = rng.uniform(-22.5, -4.5), rng.uniform(-4.4, -3.4) if i % 2 else rng.uniform(3.6, 5.2)
        a = rng.uniform(0, math.pi)
        m.rod(T, (x - math.cos(a) * 0.45, 6.78, z - math.sin(a) * 0.3), (x + math.cos(a) * 0.45, 6.92, z + math.sin(a) * 0.3), 0.12, M.chrome if i % 3 else GOLD, "chip")
    # the bed, its feet and ways
    for x in (-21.6, -12.5, -4.4):
        m.box(T, x - 1.1, 6.7, -2.9, x + 1.1, 7.6, 2.9, GREEN, name="bed_foot")
    m.box(T, -23.2, 7.5, -2.7, 0.0, 9.0, 2.7, GREEN, name="bed", split=12)
    for z in (-2.05, 2.05):
        m.box(T, -23.2, 9.0, z - 0.55, -2.6, 9.5, z + 0.55, WAYS, name="way", split=11)
    m.box(T, -23.2, 9.0, -1.4, -2.6, 9.06, 1.4, M.void, name="bed_well", split=11)
    P.tube(m, T, (-23.0, 8.1, -3.3), (-2.8, 8.1, -3.3), 0.32, M.chrome, 8, "lead_screw")
    P.tube(m, T, (-23.0, 7.4, -3.3), (-2.8, 7.4, -3.3), 0.24, M.steel, 8, "feed_rod")
    m.box(T, -23.4, 7.0, -3.8, -22.6, 8.7, -2.6, IRON, name="screw_end")
    # the headstock
    cab(m, -3.0, 7.3, 7.4, 16.6, -3.9, 4.1, 0.7, GREEN, top=GREEN, name="headstock", bottom=True)
    cab(m, -3.06, 7.36, 15.2, 15.6, -3.96, 4.16, 0.72, CREAM, top=False, name="headstock_stripe")
    m.box(T, -2.4, 16.6, -3.2, 6.7, 16.8, 3.4, IRON, name="headstock_lid")
    P.tube(m, T, (-3.5, AXIS, 0), (-2.9, AXIS, 0), 2.0, STEEL, 18, "spindle_nose")
    m.box(T, 7.2, 8.6, -2.9, 7.75, 16.0, 3.1, CREAM, name="gear_cover")
    face(m, -2.0, 6.0, 13.1, 15.1, -3.95, M.label("REIKO", (40, 44, 48), None, size=0.25, under=M.flat((226, 218, 194), 0.0, edged=False)), name="maker")
    # its gears are picked with levers, its speed's on a dial
    for i, (x, lean) in enumerate(((-1.6, -0.9), (0.6, 0.0), (2.8, 0.9))):
        P.tube(m, T, (x, 11.4, -4.3), (x, 11.4, -3.8), 0.75, IRON, 12, "lever_boss", "lever_boss")
        lever(m, (x, 11.4, -4.35), (x + lean, 9.4, -4.9), (200, 36, 30) if i == 1 else (24, 24, 26))
    P.tube(m, T, (5.0, 11.5, -4.2), (5.0, 11.5, -3.8), 1.5, M.chrome, 18, "dial_rim")
    P.roundel(m, T, (5.0, 11.5, -4.24), 2, -1, 1.3, dial((5.0, 11.5), 35), "dial")
    P.tube(m, T, (5.0, 8.7, -4.2), (5.0, 8.7, -3.8), 0.85, GOLD, 12, "stop_base")
    P.tube(m, T, (5.0, 8.7, -4.8), (5.0, 8.7, -4.2), 0.6, RED, 12, "stop")
    P.roundel(m, T, (5.0, 8.7, -4.82), 2, -1, 0.58, RED, "stop_face")
    m.box("lights", 2.9, 8.4, -4.0, 3.5, 9.0, -3.85, M.flat((70, 230, 120), 0.0, edged=False), name="power")
    # the numbers on top, and a lamp on a bent arm over the work
    pole(m, 4.6, 1.8, 16.8, 18.2, 0.35, M.black, 8, "readout_post")
    readout(m, 3.4, 18.0, 0.9, (("0.00", (255, 122, 60)), ("0.00", (120, 230, 140))), 6.4)
    m.rod(T, (-1.6, 16.8, 2.6), (-2.6, 21.0, 2.2), 0.28, M.black, "lamp_arm")
    m.rod(T, (-2.6, 21.0, 2.2), (-6.6, 21.6, 0.9), 0.28, M.black, "lamp_arm")
    with m.placed((0, 0, -14), (-7.0, 21.4, 0.8)):
        P.tube(m, T, (-7.0, 20.3, 0.8), (-7.0, 21.7, 0.8), 1.5, GREEN, 14, "lamp", None, 0.6)
        P.roundel(m, "lights", (-7.0, 20.28, 0.8), 1, -1, 1.3, M.flat((255, 246, 214), 0.0, edged=False), "lamp_bulb")
    # a guard behind, for the chips
    m.box(T, -22.8, 7.0, 4.7, -3.4, 16.2, 5.0, CREAM, name="guard", split=10)
    m.box(T, -22.8, 16.2, 4.3, -3.4, 16.5, 5.0, IRON, name="guard_edge", split=10)
    # the tailstock, its center where the work's far end is
    m.box(T, -22.8, 9.4, -2.6, -18.6, 10.3, 2.6, IRON, name="tail_foot")
    cab(m, -22.2, -18.9, 10.2, 12.0, -1.7, 1.7, 0.5, GREEN, top=False, name="tail_post")
    P.tube(m, T, (-22.5, AXIS, 0), (-18.4, AXIS, 0), 1.75, GREEN, 16, "tail_barrel")
    for x, d in ((-22.52, -1), (-18.38, 1)):
        P.roundel(m, T, (x, AXIS, 0), 0, d, 1.7, IRON, "tail_end", "tail_end")
    P.tube(m, T, (-18.4, AXIS, 0), (-16.2, AXIS, 0), 0.8, M.chrome, 12, "quill")
    P.tube(m, T, (-16.2, AXIS, 0), (-15.1, AXIS, 0), 0.7, M.steel, 12, "center", None, 0.05)
    lever(m, (-20.6, 15.0, -0.6), (-19.6, 16.6, -1.4))
    handwheel(m, (-23.3, AXIS, 0), 1.7, 0, -1, 60)
    return m


def lathe_chuck():
    """A three-jaw chuck, about the spindle."""
    m = Block("lathe_chuck", "Lathe Chuck")
    P.tube(m, T, (-5.6, AXIS, 0), (-3.4, AXIS, 0), 3.3, M.brushed((150, 155, 162), along="b", edged=False), 22, "chuck")
    m.ring(T, (-4.5, AXIS, 0), 3.2, 3.42, 0.35, 22, IRON, 0, "chuck_band", "chuck_band", only=["up", "west", "east"])

    def front(F, rgba):
        M.brushed((168, 173, 180), edged=False)(F, rgba)
        y, z = F.y - AXIS, F.z
        r, a = np.hypot(y, z), np.arctan2(z, y)
        rgba[np.abs(r - 2.7) < 0.09, :3] = (92, 96, 103)
        k = np.abs(np.mod(a + math.pi / 3, 2 * math.pi / 3) - math.pi / 3) * r
        rgba[(k < 0.62) & (r > 0.8), :3] = (60, 63, 69)
        rgba[r < 0.85, :3] = (16, 17, 19)
    P.roundel(m, T, (-5.62, AXIS, 0), 0, -1, 3.28, front, "chuck_face")
    P.roundel(m, T, (-3.38, AXIS, 0), 0, 1, 3.28, IRON, "chuck_back")
    for i in range(3):
        with m.placed((i * 120, 0, 0), (-5.6, AXIS, 0)):
            m.box(T, -6.3, AXIS + 1.0, -0.55, -5.5, AXIS + 3.1, 0.55, STEEL, name="jaw")
            m.box(T, -6.9, AXIS + 1.0, -0.5, -6.3, AXIS + 2.1, 0.5, STEEL, name="jaw_step")
        with m.placed((i * 120 + 60, 0, 0), (-4.5, AXIS, 0)):
            m.box(T, -4.8, AXIS + 3.2, -0.3, -4.2, AXIS + 3.4, 0.3, M.void, name="key_hole")
    return m


def lathe_carriage():
    """What slides along the bed, with its apron and wheels in front. Its middle is 11 along from the block's."""
    m = Block("lathe_carriage", "Lathe Carriage")
    m.box(T, -13.4, 9.5, -3.0, -8.6, 10.3, 3.0, IRON, name="saddle")
    for x in (-13.0, -9.0):
        m.box(T, x - 0.5, 10.2, -2.9, x + 0.5, 10.45, 2.9, WAYS, name="saddle_way")
    cab(m, -13.5, -8.5, 7.0, 10.1, -4.7, -3.6, 0.4, GREEN, top=GREEN, name="apron", bottom=True)
    handwheel(m, (-12.2, 8.5, -5.2), 1.25, 2, -1, 35)
    lever(m, (-9.6, 8.8, -4.7), (-9.2, 7.5, -5.5), (200, 36, 30))
    m.box(T, -10.6, 9.0, -4.8, -9.9, 9.7, -4.6, CREAM, name="apron_plate")
    return m


def lathe_tool():
    """The slide on the carriage, with the tool in its post, that goes in to the work. The tool's tip is 3.6 in front of the spindle."""
    m = Block("lathe_tool", "Lathe Tool")
    m.box(T, -12.4, 10.4, -6.0, -9.6, 11.0, 0.6, STEEL, name="cross_slide", split=8)
    P.tube(m, T, (-11.0, 10.4, -7.2), (-11.0, 10.4, -5.9), 0.3, M.chrome, 8, "cross_screw")
    handwheel(m, (-11.0, 10.4, -7.2), 0.95, 2, -1, 110)
    m.box(T, -12.2, 11.0, -6.0, -9.8, 11.7, -3.9, IRON, name="top_slide")
    m.box(T, -12.0, 11.7, -5.9, -10.0, 14.5, -4.1, STEEL, name="tool_post")
    P.tube(m, T, (-11.0, 14.5, -5.0), (-11.0, 15.1, -5.0), 0.55, M.chrome, 8, "post_nut")
    lever(m, (-11.0, 14.9, -5.0), (-12.5, 15.6, -5.7))
    m.box(T, -11.35, 12.9, -6.3, -10.65, AXIS, -3.9, M.flat((122, 112, 84), 0.05), name="tool")
    m.box(T, -11.25, 13.05, -3.95, -10.75, AXIS, -3.6, GOLD, name="tool_tip")
    return m


def milling_machine():
    """A knee mill: a column with its head hung over the front, its table (saved on its own) on a knee below that."""
    m = Block("milling_machine", "Milling Machine")
    z = MILL_Z
    cab(m, -6.4, 6.4, 0.0, 1.6, -6.8, 7.4, 1.0, GREEN, top=IRON, name="base")
    cab(m, -6.46, 6.46, 0.4, 0.8, -6.86, 7.46, 1.02, M.black, top=False, name="base_line")
    cab(m, -3.3, 3.3, 1.6, 22.4, 2.6, 7.4, 0.7, GREEN, top=GREEN, name="column")
    m.box(T, -2.0, 4.0, 7.3, 2.0, 11.0, 7.6, CREAM, name="column_door")
    m.box(T, -1.5, 13.0, 7.35, 1.5, 17.4, 7.55, M.slats((60, 64, 70), (12, 13, 15), size=0.7), name="column_vent")
    for s in (-1, 1):
        m.box(T, s * 1.9 - 0.5, 3.0, 2.1, s * 1.9 + 0.5, 15.0, 2.7, WAYS, name="column_way")
    # the knee, and the screw it goes up and down on
    cab(m, -3.0, 3.0, 6.8, 11.2, -4.6, 2.3, 0.6, GREEN, top=IRON, name="knee", bottom=True)
    P.tube(m, T, (0, 1.6, -2.0), (0, 6.9, -2.0), 0.7, M.chrome, 12, "knee_screw")
    P.tube(m, T, (0, 1.6, -2.0), (0, 2.6, -2.0), 1.3, IRON, 12, "knee_nut")
    m.box(T, -2.1, 8.8, -4.75, 0.6, 10.1, -4.55, CREAM, name="maker")
    P.tube(m, T, (1.8, 7.6, -5.4), (1.8, 7.6, -4.5), 0.35, M.chrome, 8, "knee_shaft")
    m.rod(T, (1.8, 7.6, -5.4), (3.6, 6.2, -5.4), 0.26, IRON, "knee_crank")
    P.tube(m, T, (3.6, 6.2, -6.9), (3.6, 6.2, -5.4), 0.36, M.black, 8, "knee_grip")
    m.box(T, -3.4, 11.2, -4.4, 3.4, 12.5, 1.6, IRON, name="saddle")
    handwheel(m, (-1.4, 11.8, -5.2), 1.15, 2, -1, 140)
    # the ram, and the head on the end of it
    m.box(T, -2.5, 22.4, 1.6, 2.5, 23.2, 7.0, WAYS, name="ram_way")
    cab(m, -2.2, 2.2, 23.2, 26.2, -1.4, 7.6, 0.6, GREEN, top=GREEN, name="ram", bottom=True)
    cab(m, -2.6, 2.6, 21.2, 27.0, z - 2.5, z + 2.3, 0.9, GREEN, top=GREEN, name="head", bottom=True)
    cab(m, -2.66, 2.66, 25.4, 25.8, z - 2.56, z + 2.36, 0.92, CREAM, top=False, name="head_stripe")
    P.tube(m, T, (0, 20.4, z), (0, 21.3, z), 1.35, M.chrome, 14, "quill")
    P.tube(m, T, (0, 27.0, z), (0, 31.2, z), 2.1, M.flat((62, 65, 71), 0.05), 16, "motor")
    for k in range(5):
        m.ring(T, (0, 27.7 + k * 0.7, z), 2.05, 2.25, 0.14, 16, IRON, 1, "motor_fin", "motor_fin")
    P.tube(m, T, (0, 31.2, z), (0, 31.8, z), 1.8, CREAM, 16, "motor_cap", None, 1.2)
    P.roundel(m, T, (0, 31.81, z), 1, 1, 1.2, CREAM, "motor_top")
    m.box(T, 1.8, 28.2, z + 0.4, 3.0, 30.0, z + 1.9, M.black, name="motor_box")
    m.rod(T, (2.6, 28.3, z + 1.4), (2.9, 24.6, 4.6), 0.26, M.rubber, "motor_lead")
    # what's on the head: the quill's lever, the depth dial and a stop button
    P.tube(m, T, (2.5, 23.0, z), (3.4, 23.0, z), 0.8, IRON, 12, "quill_boss")
    for a in (20, 140, 260):
        t = math.radians(a)
        lever(m, (3.2, 23.0, z), (3.7, 23.0 + math.sin(t) * 2.4, z + math.cos(t) * 2.4))
    P.tube(m, T, (0, 23.4, z - 2.8), (0, 23.4, z - 2.4), 1.35, M.chrome, 16, "dial_rim")
    P.roundel(m, T, (0, 23.4, z - 2.84), 2, -1, 1.15, dial((0, 23.4), -20), "dial")
    m.box(T, -3.5, 22.0, z - 1.0, -2.5, 25.0, z + 1.0, M.black, name="switch_box")
    P.tube(m, T, (-3.8, 24.2, z), (-3.4, 24.2, z), 0.5, RED, 10, "stop")
    P.roundel(m, T, (-3.82, 24.2, z), 0, -1, 0.5, RED, "stop_face")
    m.box("lights", -3.56, 22.5, z - 0.35, -3.46, 23.1, z + 0.35, M.flat((70, 230, 120), 0.0, edged=False), name="power")
    # the numbers on an arm to one side, a lamp to the other
    m.rod(T, (-3.0, 19.8, 5.0), (-5.6, 20.6, 1.4), 0.3, M.black, "readout_arm")
    readout(m, -5.6, 19.0, -0.4, (("0.0", (255, 122, 60)), ("0.0", (120, 230, 140))), 4.6)
    m.rod(T, (3.2, 17.6, 4.6), (5.4, 20.4, 1.8), 0.26, M.black, "lamp_arm")
    m.rod(T, (5.4, 20.4, 1.8), (4.0, 20.2, -0.6), 0.26, M.black, "lamp_arm")
    with m.placed((0, 0, -30), (3.6, 19.8, -0.9)):
        P.tube(m, T, (3.6, 19.2, -0.9), (3.6, 20.4, -0.9), 1.2, GREEN, 12, "lamp", None, 0.5)
        P.roundel(m, "lights", (3.6, 19.18, -0.9), 1, -1, 1.05, M.flat((255, 246, 214), 0.0, edged=False), "lamp_bulb")
    return m


def milling_table():
    """The table with a vise on it, that goes from side to side. What's in the vise stands 14.9 up."""
    m = Block("milling_table", "Milling Machine Table")

    def slots(F, rgba):
        M.brushed((172, 177, 184), edged=False)(F, rgba)
        for at in (-3.2, -1.5, 0.2):
            rgba[np.abs(F.z - at) < 0.24, :3] = (44, 47, 52)
            rgba[np.abs(np.abs(F.z - at) - 0.3) < 0.07, :3] = (208, 212, 217)
    m.box(T, -7.6, 12.5, -4.4, 7.6, 14.0, 1.4, {"*": IRON, "up": slots}, name="table", split=16)
    m.box(T, -7.5, 12.9, -4.5, 7.5, 13.5, -4.35, WAYS, name="table_scale", split=16)
    for s in (-1, 1):
        m.box(T, s * 7.6 - 0.2, 12.4, -2.6, s * 7.6 + 0.2, 13.8, -0.4, IRON, name="table_end")
        handwheel(m, (s * 7.75, 13.1, -1.5), 1.0, 0, s, 50 if s > 0 else 200)
    B = M.coat((52, 84, 140), 0.6)
    m.box(T, -2.6, 14.0, -4.0, 2.6, 14.9, 1.0, B, name="vise")
    m.box(T, -2.6, 14.9, 0.1, 2.6, 16.2, 1.0, B, name="vise_back")
    m.box(T, -2.6, 14.9, -4.0, 2.6, 16.2, -3.1, B, name="vise_front")
    for a, b in ((-3.1, -2.95), (-0.05, 0.1)):
        m.box(T, -2.6, 15.0, a, 2.6, 16.15, b, STEEL, name="vise_plate")
    P.tube(m, T, (0, 14.6, -4.8), (0, 14.6, -4.0), 0.3, M.chrome, 8, "vise_screw")
    m.rod(T, (0, 14.6, -4.7), (1.9, 15.2, -4.7), 0.2, M.chrome, "vise_handle")
    return m


def milling_spindle():
    """The spindle's nose, with an end mill in it, its tip 18.4 up."""
    m = Block("milling_spindle", "Milling Machine Spindle")
    z = MILL_Z
    P.tube(m, T, (0, 19.9, z), (0, 21.0, z), 0.95, M.brushed((150, 155, 162), along="b", edged=False), 12, "nose")
    P.tube(m, T, (0, 19.5, z), (0, 19.9, z), 0.6, M.chrome, 12, "collet", None, 0.9)
    P.tube(m, T, (0, 18.4, z), (0, 19.6, z), 0.42, GOLD, 8, "end_mill")
    P.roundel(m, T, (0, 18.38, z), 1, -1, 0.42, GOLD, "end_mill_tip")
    for i in range(2):
        with m.placed((0, i * 90, 0), (0, 0, z)):
            m.box(T, -0.52, 18.4, z - 0.1, 0.52, 19.4, z + 0.1, M.flat((150, 112, 30), 0.03), name="flute")
    for i in range(3):
        with m.placed((0, i * 120, 0), (0, 0, z)):
            m.box(T, 0.85, 20.2, z - 0.16, 1.05, 20.7, z + 0.16, M.void, name="nose_key")
    return m


def toothed(m, c, r, half, teeth, mat, name):
    """A gear lying flat about `c`: a disc with a tooth at a time round it."""
    x, y, z = c
    P.tube(m, T, (x, y - half, z), (x, y + half, z), r * 0.8, mat, 20, name)
    P.roundel(m, T, (x, y + half + 0.01, z), 1, 1, r * 0.8, mat, name + "_top")
    for i in range(teeth):
        a = 2 * math.pi * i / teeth
        m.rod(T, (x + math.cos(a) * r * 0.76, y, z + math.sin(a) * r * 0.76), (x + math.cos(a) * r, y, z + math.sin(a) * r), (half, r * math.pi / teeth * 0.45), mat, name + "_tooth")


def gear_cutter():
    """A little hobbing machine: a gear lies on its table, and a cutter like a screw turns against its edge, on a slide up the column behind."""
    m = Block("gear_cutter", "Gear Cutter")
    # a cabinet with a door, and the tray the chips fall in
    cab(m, -7.2, 7.2, 0.0, 0.9, -7.0, 7.4, 0.8, M.black, top=False, name="plinth")
    cab(m, -7.4, 7.4, 0.9, 6.6, -7.2, 7.6, 0.9, GREEN, top=GREEN, name="cabinet")
    cab(m, -7.46, 7.46, 5.4, 5.8, -7.26, 7.66, 0.92, CREAM, top=False, name="cabinet_stripe")
    m.box(T, -6.0, 1.5, -7.4, -0.6, 5.0, -7.15, GREEN, name="door")
    m.box(T, -1.6, 2.8, -7.62, -1.2, 3.9, -7.35, M.chrome, name="door_handle")
    m.box(T, 0.8, 1.6, -7.35, 5.8, 4.8, -7.15, M.slats((60, 64, 70), (12, 13, 15), size=0.6), name="vent")
    m.box(T, -7.0, 6.6, -6.8, 7.0, 6.9, 3.4, STEEL, name="tray", split=16)
    for a, b, c, d in ((-7.0, -6.8, 7.0, -6.4), (-7.0, -6.4, -6.6, 3.4), (6.6, -6.4, 7.0, 3.4)):
        m.box(T, a, 6.9, b, c, 7.5, d, STEEL, name="tray_edge", split=16)
    for i, (x, z) in enumerate(((-4.6, -4.6), (-3.8, -5.4), (4.4, -4.9), (3.4, -5.7), (5.2, -2.4), (-5.4, -1.8), (0.4, -5.9), (2.0, -6.0))):
        with m.placed((0, i * 47, 0), (x, 7.0, z)):
            m.box(T, x - 0.35, 6.9, z - 0.1, x + 0.35, 7.12, z + 0.1, M.chrome, name="chip")
    # the table that turns the gear, and the gear on its arbor under a nut
    z = -2.4
    P.tube(m, T, (0, 6.9, z), (0, 8.1, z), 2.5, IRON, 20, "table_base")
    P.tube(m, T, (0, 8.1, z), (0, 8.8, z), 2.1, WAYS, 20, "table")
    P.roundel(m, T, (0, 8.81, z), 1, 1, 2.1, M.brushed((172, 177, 184), edged=False), "table_top")
    P.tube(m, T, (0, 8.8, z), (0, 9.7, z), 0.9, IRON, 12, "arbor")
    toothed(m, (0, 10.3, z), 3.0, 0.62, 16, M.brushed((186, 190, 197), edged=False), "blank")
    P.tube(m, T, (0, 10.9, z), (0, 11.5, z), 0.8, IRON, 6, "arbor_nut")
    P.tube(m, T, (0, 11.5, z), (0, 12.1, z), 0.36, M.chrome, 8, "arbor_end")
    # the column, its slide, and the cutter across it
    cab(m, -3.6, 3.6, 6.6, 15.2, 3.6, 7.4, 0.8, GREEN, top=GREEN, name="column")
    cab(m, -3.66, 3.66, 13.9, 14.3, 3.54, 7.46, 0.82, CREAM, top=False, name="column_stripe")
    for s in (-1, 1):
        m.box(T, s * 2.2 - 0.5, 7.0, 3.2, s * 2.2 + 0.5, 14.8, 3.7, WAYS, name="column_way")
    m.box(T, -3.0, 8.6, 2.5, 3.0, 12.6, 3.3, IRON, name="slide")
    for s in (-1, 1):
        m.box(T, s * 2.9 - 0.55, 9.1, 0.4, s * 2.9 + 0.55, 11.9, 2.6, GREEN, name="hob_bearing")
        P.roundel(m, T, (s * 3.47, 10.4, 1.4), 0, s, 0.8, M.chrome, "hob_cap", "hob_cap")
    P.tube(m, T, (-2.4, 10.4, 1.4), (2.4, 10.4, 1.4), 0.6, M.chrome, 10, "hob_shaft")
    for i in range(7):
        P.tube(m, T, (-1.5 + i * 0.5 - 0.16, 10.4, 1.4), (-1.5 + i * 0.5 + 0.16, 10.4, 1.4), 1.12, GOLD, 14, "hob")
        for s in (-1, 1):
            P.roundel(m, T, (-1.5 + i * 0.5 + s * 0.17, 10.4, 1.4), 0, s, 1.1, GOLD, "hob_side", "hob_side")
    P.tube(m, T, (3.4, 10.4, 1.4), (5.6, 10.4, 1.4), 1.15, M.flat((62, 65, 71), 0.05), 14, "hob_motor")
    P.roundel(m, T, (5.62, 10.4, 1.4), 0, 1, 1.15, CREAM, "hob_motor_cap")
    m.rod(T, (4.6, 11.4, 1.8), (3.4, 12.6, 4.6), 0.22, M.rubber, "motor_lead")
    # the wheel that feeds it down, and a hose for the oil
    handwheel(m, (0, 15.0, 2.6), 1.0, 2, -1, 40)
    P.tube(m, T, (0, 12.6, 2.9), (0, 14.6, 2.9), 0.3, M.chrome, 8, "slide_screw")
    m.rod(T, (-3.6, 12.6, 5.0), (-4.2, 12.9, 2.4), 0.24, M.black, "oil_hose")
    m.rod(T, (-4.2, 12.9, 2.4), (-2.6, 12.2, 0.0), 0.24, M.black, "oil_hose")
    m.rod(T, (-2.6, 12.2, 0.0), (-1.5, 11.5, -0.3), 0.18, GOLD, "oil_nozzle")
    # which gear: a box of numbers and its buttons, on a post to one side
    m.rod(T, (-5.8, 6.9, 5.0), (-5.8, 10.2, 5.0), 0.34, IRON, "box_post")
    m.box(T, -7.6, 9.8, 3.6, -4.0, 14.4, 5.8, CREAM, name="control_box")
    face(m, -7.3, -4.3, 11.9, 14.1, 3.56, glow_text("41", 0.25, (255, 122, 60)), "lights", "control_numbers", ao=0)
    for x, c in ((-6.6, (70, 200, 100)), (-5.0, (206, 40, 32))):
        P.tube(m, T, (x, 10.8, 3.3), (x, 10.8, 3.6), 0.5, M.flat(c, 0.03), 10, "control_button")
        P.roundel(m, T, (x, 10.8, 3.28), 2, -1, 0.5, M.flat(c, 0.03), "control_button_face")
    # what it's cut, on a peg down its side
    P.tube(m, T, (7.3, 3.2, 1.6), (8.0, 3.2, 1.6), 0.24, M.chrome, 8, "peg")
    m.ring(T, (7.62, 2.3, 1.6), 0.5, 1.35, 0.2, 14, M.brushed((158, 162, 170), edged=False), 0, "spare", "spare")
    return m


MODELS = {f.__name__: f for f in (lathe, lathe_chuck, lathe_carriage, lathe_tool, milling_machine, milling_table, milling_spindle, gear_cutter)}
