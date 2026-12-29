"""What a garage lifts things with: the car lift's two posts and what moves on them, and the engine hoist. What moves is a model of
its own, made about what it turns on or slides from: see CarLiftRenderer and EngineHoistRenderer. And the air compressor, and a board
for a stuck car to climb out on."""
import math

import mats as M
import parts as P
from blockkit import DARK, HAZ, STEEL, Block, T, cab, face, hose, screws, turn
from tuning import BLUE, RED, dial, tyred

YELLOW = M.flat((242, 196, 24), 0.04)
CREAM = M.flat((236, 236, 230), 0.03)
GREASY = M.brushed((150, 154, 161), edged=False)

# The car lift, in pixels: the front of a post's column is at its block's middle, facing the other post.
COLUMN = 50.0


def _post(m, main, reach=32.0):
    # the foot, bolted down
    m.box(T, -7.4, 0.0, -2.6, 7.4, 0.7, 7.6, {"*": BLUE}, name="foot", split=16)
    for x in (-6.5, 6.5):
        for z in (-1.7, 6.7):
            P.tube(m, T, (x, 0.7, z), (x, 1.2, z), 0.5, M.chrome, 6, "anchor", "anchor")
    # the column: a deep channel, open toward the car, that the carriage goes up and down in
    m.box(T, -5.0, 0.7, 6.0, 5.0, COLUMN, 7.0, BLUE, name="column_back", split=17)
    for s in (-1, 1):
        m.box(T, s * 4.5 - 0.5, 0.7, 0.0, s * 4.5 + 0.5, COLUMN, 6.0, BLUE, name="column_side", split=17)
        m.box(T, s * 3.55 - 0.5, 0.7, 0.0, s * 3.55 + 0.5, COLUMN, 0.8, BLUE, name="column_lip", split=17)
        m.box(T, s * 5.02 - 0.03, 2.0, 0.1, s * 5.02 + 0.03, 10.0, 5.9, HAZ, name="column_stripes")
        m.panel(T, [(s * 5.0, 0.7, 7.0), (s * 7.2, 0.7, 7.0), (s * 5.0, 6.0, 7.0)], BLUE, out=(0, 0, 1), name="gusset", grow=0.0, back=BLUE)
        # the ladder its lock drops into on the way up
        m.box(T, s * 2.9 - 0.12, 3.0, 5.6, s * 2.9 + 0.12, COLUMN - 1.0, 6.0, STEEL, name="lock_ladder", split=17)
    # the ram that does the work, and the chain
    P.tube(m, T, (0, 1.0, 4.2), (0, 26.0, 4.2), 1.05, M.black, 12, "ram")
    P.tube(m, T, (0, 26.0, 4.2), (0, 26.7, 4.2), 1.3, M.chrome, 12, "ram_collar")
    P.tube(m, T, (0, 26.7, 4.2), (0, COLUMN - 1.2, 4.2), 0.6, M.chrome, 10, "ram_rod")
    m.box(T, 1.5, 1.0, 4.9, 2.1, COLUMN - 1.4, 5.2, M.slats((92, 95, 102), (24, 25, 28), size=0.7, thick=0.62), name="lift_chain", split=17)
    # the top
    m.box(T, -5.3, COLUMN, -0.3, 5.3, COLUMN + 0.7, 7.3, BLUE, name="cap")
    P.tube(m, T, (-1.0, COLUMN - 1.0, 4.4), (1.0, COLUMN - 1.0, 4.4), 1.3, STEEL, 12, "sheave")
    # its name down the outside
    lab = M.label("2T", (240, 240, 236), None)
    face(m, -4.0, 4.0, 31.0, 38.6, 7.04, M.on(BLUE, lab), name="rating", d=1)
    # the plate between the posts, that the hose goes across under: this post's half of it
    m.box(T, -2.6, 0.0, -reach, 2.6, 0.5, -2.6, {"*": M.tread_plate()}, name="floor_plate", split=16)
    for s in (-1, 1):
        m.panel(T, [(s * 2.6, 0.5, -reach), (s * 2.6, 0.5, -2.6), (s * 3.5, 0.0, -2.6), (s * 3.5, 0.0, -reach)], M.hazard(size=1.6), out=(s, 1, 0), along=(0, 0, 1), name="plate_edge", grow=0.0)
    if not main:
        return
    # the power unit: a motor over its tank of oil, a lever to let it down, and the box with its buttons
    m.box(T, 5.0, 22.6, 1.6, 6.0, 36.0, 5.6, STEEL, name="bracket")
    m.box(T, 6.0, 23.0, 1.2, 9.6, 29.4, 6.0, M.black, name="oil_tank")
    m.box(T, 6.4, 24.0, 1.12, 7.0, 28.4, 1.22, M.flat((206, 160, 60), 0.02), name="oil_level")
    P.tube(m, T, (7.8, 29.4, 3.6), (7.8, 30.3, 3.6), 1.9, STEEL, 12, "pump")
    P.tube(m, T, (7.8, 30.3, 3.6), (7.8, 35.4, 3.6), 1.75, BLUE, 14, "motor")
    for k in range(6):
        m.ring(T, (7.8, 30.9 + 0.7 * k, 3.6), 1.7, 1.95, 0.14, 14, BLUE, 1, "motor_fin", "motor_fin")
    P.tube(m, T, (7.8, 35.4, 3.6), (7.8, 35.9, 3.6), 1.6, M.black, 14, "motor_cap", None, 0.0)
    m.rod(T, (7.0, 29.8, 2.0), (7.0, 28.6, -0.6), 0.22, M.chrome, "down_lever")
    P.tube(m, T, (7.0, 28.7, -0.4), (7.0, 28.2, -1.3), 0.45, M.flat((206, 30, 26), 0.04), 8, "lever_grip")
    hose(m, [(6.6, 23.0, 4.8), (6.4, 20.0, 5.2), (5.6, 8.0, 5.6), (5.2, 1.4, 4.4)], 0.32, M.rubber, "oil_hose")
    m.box(T, 5.0, 15.6, 0.6, 6.4, 21.4, 4.6, YELLOW, name="button_box")
    for y, c in ((20.0, (52, 170, 80)), (18.5, (206, 30, 26)), (17.0, (40, 42, 46))):
        P.tube(m, T, (6.4, y, 2.6), (6.75, y, 2.6), 0.55, M.flat(c, 0.03), 10, "button")
        P.roundel(m, T, (6.77, y, 2.6), 0, 1, 0.5, M.flat(c, 0.03), "button_top")
    m.box("lights", 6.38, 21.0, 0.9, 6.46, 21.25, 1.4, M.flat((70, 230, 120), 0.0, edged=False), name="power_light")


def car_lift():
    m = Block("car_lift", "Car Lift")
    _post(m, True)
    return m


def car_lift_far():
    """The other post, with nothing to work it on it."""
    m = Block("car_lift_far", "Car Lift, Far Post")
    _post(m, False)
    return m


def car_lift_item():
    """The picture of both posts in the inventory, closer together than they stand, with their arms up."""
    m = Block("car_lift", "Car Lift", item=True)
    for s, main in ((-1, True), (1, False)):
        with m.placed((0, s * 90, 0), (0, 0, 0), (s * 21.0, 0, 0)):
            _post(m, main, 21.0)
        with m.placed((0, s * 90, 0), (0, 0, 0), (s * 21.0, 21.0, 0)):
            _carriage(m)
        for q in (-1, 1):
            with m.placed((0, 90 + s * 90 - s * q * 28, 0), (0, 0, 0), (s * 17.8, 21.0, q * 5.0)):
                _arm(m)
                m.box(T, 13.0, 1.6, -0.75, 15.0, 2.4, 0.75, GREASY, name="slider")
                P.tube(m, T, (15.4, 1.2, 0), (15.4, 3.6, 0), 1.4, M.rubber, 12, "pad")
    return m


def car_lift_carriage():
    """What slides in a post's channel and holds its two arms, at the bottom of the way. The arms turn 5 px either side, 3.2 in front."""
    m = Block("car_lift_carriage", "Car Lift Carriage")
    _carriage(m)
    return m


def _carriage(m):
    m.box(T, -3.0, 1.0, 0.9, 3.0, 10.0, 2.6, M.black, name="slider")
    m.box(T, -2.9, 1.0, -0.9, 2.9, 9.4, 0.9, YELLOW, name="block")
    m.box(T, -6.2, 0.9, -1.5, 6.2, 3.4, -0.7, YELLOW, name="yoke")
    for y in (0.7, 2.7):
        m.box(T, -6.6, y, -4.4, 6.6, y + 0.6, -1.0, YELLOW, name="yoke_plate", split=14)
    for s in (-1, 1):
        P.tube(m, T, (s * 5.0, 0.5, -3.2), (s * 5.0, 3.8, -3.2), 0.7, M.chrome, 10, "arm_pin", "arm_pin")
        m.panel(T, [(s * 2.9, 9.0, -0.9), (s * 2.9, 3.3, -0.9), (s * 2.9, 3.3, -4.2)], YELLOW, out=(s, 0, 0), name="web", grow=0.0, back=YELLOW)
    m.box(T, -2.0, 5.6, -0.98, 2.0, 7.8, -0.88, HAZ, name="stripes")


def car_lift_arm():
    """An arm, from the pin it turns on out along x: 13 long, and open at the end."""
    m = Block("car_lift_arm", "Car Lift Arm")
    _arm(m)
    return m


def _arm(m):
    P.tube(m, T, (0, 1.35, 0), (0, 2.65, 0), 1.25, YELLOW, 12, "knuckle")
    m.box(T, 0.8, 1.3, -1.0, 13.0, 1.55, 1.0, YELLOW, name="arm_floor", split=16)
    m.box(T, 0.8, 2.45, -1.0, 13.0, 2.7, 1.0, YELLOW, name="arm_top", split=16)
    for s in (-1, 1):
        m.box(T, 0.8, 1.55, s * 0.9 - 0.12, 13.0, 2.45, s * 0.9 + 0.12, YELLOW, name="arm_side", split=16)
    m.box(T, 12.6, 1.2, -1.1, 13.1, 2.8, 1.1, HAZ, name="arm_end")


def car_lift_slider():
    """What slides out of the arm, with the cup for its pad at the end: from 0 to 13 along x."""
    m = Block("car_lift_slider", "Car Lift Slider")
    m.box(T, 0.0, 1.6, -0.75, 11.6, 2.4, 0.75, GREASY, name="slider", split=16)
    P.tube(m, T, (12.2, 1.2, 0), (12.2, 2.5, 0), 1.15, STEEL, 12, "cup")
    return m


def car_lift_pad():
    """The pad on its screw, about the middle of the cup: rubber side up, 3 high when it's all the way down."""
    m = Block("car_lift_pad", "Car Lift Pad")
    P.tube(m, T, (0, -2.2, 0), (0, 2.5, 0), 0.62, M.slats((186, 190, 197), (96, 99, 106), size=0.4, thick=0.6), 10, "screw")
    P.tube(m, T, (0, 2.5, 0), (0, 3.0, 0), 1.5, M.rubber, 14, "pad")
    P.roundel(m, T, (0, 3.01, 0), 1, 1, 1.45, M.rubber, "pad_top")
    return m


# ---------------------------------------------------------------- the engine hoist

PIVOT = (28.0, 6.0)  # how high and how far back its boom turns
RAM = (10.0, 3.4)  # and the foot of its ram
BOOM = 22.0


def _hoist_base(m):
    for s in (-1, 1):
        # a leg, spreading toward the front, on three casters
        m.rod(T, (s * 4.2, 3.0, 8.0), (s * 7.4, 3.0, -15.0), (0.9, 0.75), RED, "leg", roll=0.0)
        m.box(T, s * 7.4 - 1.0, 2.0, -15.9, s * 7.4 + 1.0, 4.0, -14.6, M.black, name="leg_end")
        tyred(m, s * 7.3, -14.4)
        tyred(m, s * 4.4, 7.6, 0.95)
        m.rod(T, (s * 5.2, 3.6, 0.6), (s * 0.9, 18.5, 5.6), 0.42, RED, "stay")
    m.box(T, -5.2, 2.2, 5.0, 5.2, 3.9, 7.0, RED, name="cross")
    m.box(T, -1.2, 3.9, 4.8, 1.2, 27.0, 7.2, RED, name="mast", split=16)
    m.box(T, -1.24, 14.0, 4.76, 1.24, 17.0, 7.24, M.black, name="mast_band")
    for s in (-1, 1):
        m.box(T, s * 1.35 - 0.2, 24.6, 4.4, s * 1.35 + 0.2, 29.2, 7.6, RED, name="cheek")
    P.tube(m, T, (-1.9, PIVOT[0], PIVOT[1]), (1.9, PIVOT[0], PIVOT[1]), 0.55, M.chrome, 10, "boom_pin")
    m.box(T, -1.4, RAM[0] - 1.2, 2.6, 1.4, RAM[0] + 0.6, 4.9, STEEL, name="ram_shoe")
    P.tube(m, T, (-1.8, RAM[0], RAM[1]), (1.8, RAM[0], RAM[1]), 0.4, M.chrome, 8, "ram_pin")
    # the bar it's pushed by, and the sticker
    for s in (-1, 1):
        m.rod(T, (s * 0.9, 19.5, 7.0), (s * 3.8, 20.4, 9.6), 0.32, M.black, "handle_arm")
    P.tube(m, T, (-5.0, 20.4, 9.6), (5.0, 20.4, 9.6), 0.5, M.rubber, 10, "handle")
    face(m, -1.1, 1.1, 20.6, 24.4, 7.26, M.on(CREAM, M.label("1T", (196, 36, 32), None)), name="sticker", d=1)


def _hoist_boom(m, y=0.0, z=0.0):
    """Out along -z from what it turns on."""
    m.box(T, -1.0, y - 1.0, z - 14.0, 1.0, y + 1.0, z + 1.4, RED, name="boom", split=16)
    m.box(T, -1.06, y - 1.06, z - 14.2, 1.06, y + 1.06, z - 13.4, M.black, name="boom_collar")
    m.box(T, -0.72, y - 0.72, z - BOOM - 0.8, 0.72, y + 0.72, z - 13.6, GREASY, name="boom_slide")
    for k in range(3):
        P.tube(m, T, (-0.8, y, z - 16.0 - 1.9 * k), (0.8, y, z - 16.0 - 1.9 * k), 0.3, M.void, 8, "pin_hole")
    P.tube(m, T, (-1.25, y, z - 12.0), (1.25, y, z - 12.0), 0.35, M.chrome, 8, "slide_pin")
    m.box(T, -0.9, y - 2.0, z - 9.4, 0.9, y - 0.9, z - 7.6, RED, name="ram_lug")
    P.tube(m, T, (-1.1, y - 1.5, z - 8.5), (1.1, y - 1.5, z - 8.5), 0.35, M.chrome, 8, "ram_pin")
    m.box(T, -0.35, y - 1.6, z - BOOM - 0.4, 0.35, y - 0.6, z - BOOM + 0.4, STEEL, name="chain_eye")


def _hoist_hook(m, y=0.0, z=0.0):
    """The bar that levels it, and its chains: they come down to an engine's top, 7 below the end of the boom."""
    m.rod(T, (0, y - 1.4, z), (0, y - 3.4, z), 0.32, STEEL, "link")
    P.tube(m, T, (0, y - 3.4, z - 0.6), (0, y - 3.4, z + 0.6), 0.75, M.chrome, 10, "swivel")
    m.box(T, -0.6, y - 4.6, z - 3.6, 0.6, y - 3.7, z + 3.6, RED, name="leveler")
    P.tube(m, T, (0, y - 4.1, z + 3.6), (0, y - 4.1, z + 4.8), 0.28, M.chrome, 8, "leveler_screw")
    m.rod(T, (0, y - 4.1, z + 4.7), (0, y - 5.2, z + 4.7), 0.2, M.black, "leveler_crank")
    chain = M.slats((176, 180, 187), (70, 72, 78), size=0.62, thick=0.55)
    for a in (-1, 1):
        for s in (-1, 1):
            m.rod(T, (0, y - 4.4, z + a * 3.2), (s * 1.7, y - 7.0, z + a * 3.5), 0.2, chain, "sling")


def engine_hoist_base():
    m = Block("engine_hoist_base", "Engine Hoist Base")
    _hoist_base(m)
    return m


def engine_hoist_boom():
    m = Block("engine_hoist_boom", "Engine Hoist Boom")
    _hoist_boom(m)
    return m


def engine_hoist_ram():
    """The ram's body, standing on what it turns on."""
    m = Block("engine_hoist_ram", "Engine Hoist Ram")
    P.tube(m, T, (0, -0.6, 0), (0, 10.5, 0), 1.0, M.black, 12, "ram")
    P.tube(m, T, (0, 10.5, 0), (0, 11.2, 0), 1.2, STEEL, 12, "ram_collar")
    P.tube(m, T, (0, 1.2, 0), (0, 2.6, 0), 1.35, M.black, 12, "ram_foot")
    m.rod(T, (0, 1.8, 0.8), (3.4, 4.4, 1.6), 0.28, M.chrome, "pump_handle")
    return m


def engine_hoist_rod():
    """The ram's rod, down from the pin on the boom."""
    m = Block("engine_hoist_rod", "Engine Hoist Rod")
    P.tube(m, T, (0, -13.0, 0), (0, 0.5, 0), 0.55, M.chrome, 10, "rod")
    return m


def engine_hoist_hook():
    m = Block("engine_hoist_hook", "Engine Hoist Hook")
    _hoist_hook(m)
    return m


def engine_hoist():
    """The picture of it in the inventory."""
    m = Block("engine_hoist", "Engine Hoist", item=True)
    _hoist_base(m)
    a = 14.0
    with m.placed((a, 0, 0), (0, 0, 0), (0, PIVOT[0], PIVOT[1])):
        _hoist_boom(m)
    r = math.radians(a)
    lug = (PIVOT[0] - 1.5 * math.cos(r) + 8.5 * math.sin(r), PIVOT[1] - 8.5 * math.cos(r) - 1.5 * math.sin(r))
    d = (lug[0] - RAM[0], lug[1] - RAM[1])
    n = math.hypot(*d)
    mid = (RAM[0] + d[0] * 0.62, RAM[1] + d[1] * 0.62)
    P.tube(m, T, (0, RAM[0], RAM[1]), (0, *mid), 1.0, M.black, 12, "ram")
    P.tube(m, T, (0, *mid), (0, *lug), 0.55, M.chrome, 10, "rod")
    _hoist_hook(m, PIVOT[0] + BOOM * math.sin(r), PIVOT[1] - BOOM * math.cos(r))
    return m


ORANGE = M.flat((240, 112, 24), 0.05)
RUST = M.coat((186, 34, 28), 0.4)


def compressor(running):
    """Its tank lying on two wheels and a foot, and on top of that the motor, the pump it turns, and the belt between them."""
    m = Block("air_compressor" + ("_running" if running else ""), "Air Compressor")
    # the tank, with its bands, its feet and its plate
    P.tube(m, T, (-6.6, 4.9, 0.4), (6.6, 4.9, 0.4), 3.5, RUST, 18, "tank")
    for s in (-1, 1):
        P.tube(m, T, (s * 6.6, 4.9, 0.4), (s * 7.3, 4.9, 0.4), 3.0, RUST, 18, "tank_end")
        P.tube(m, T, (s * 7.3, 4.9, 0.4), (s * 7.6, 4.9, 0.4), 2.0, RUST, 14, "tank_end")
        m.ring(T, (s * 4.3, 4.9, 0.4), 3.4, 3.72, 0.7, 18, M.black, 0, "tank_band", "tank_band")
    lab = M.letters("AIR", (244, 240, 232))
    face(m, -2.5, 2.5, 3.65, 6.15, -3.16, M.on(M.flat((34, 36, 40), 0.03), lab), name="plate")
    for s in (-1, 1):
        P.tube(m, T, (4.7, 2.1, 0.4 + s * 3.3), (4.7, 2.1, 0.4 + s * 4.5), 2.1, M.rubber, 14, "wheel")
        P.roundel(m, T, (4.7, 2.1, 0.4 + s * 4.52), 2, s, 1.1, M.chrome, "hub")
        m.box(T, -5.6, 0.0, 0.4 + s * 2.4 - 0.7, -3.6, 2.6, 0.4 + s * 2.4 + 0.7, M.black, name="foot")
    P.tube(m, T, (4.7, 2.1, -3.4), (4.7, 2.1, 4.2), 0.4, STEEL, 8, "axle")
    # the handle it's wheeled about by
    for s in (-1, 1):
        m.rod(T, (-6.6, 6.4, 0.4 + s * 2.3), (-7.6, 10.4, 0.4 + s * 2.3), 0.34, M.black, "handle_bar")
    P.tube(m, T, (-7.6, 10.4, -2.4), (-7.6, 10.4, 3.2), 0.5, M.flat((40, 42, 46), 0.05), 8, "handle_grip")
    # the shelf on top
    m.box(T, -5.4, 8.1, -2.6, 5.4, 8.7, 3.4, M.black, name="deck")
    # the pump: a crankcase, and a finned cylinder standing on it
    P.tube(m, T, (3.2, 10.0, -2.0), (3.2, 10.0, 2.0), 1.7, M.iron, 12, "crankcase")
    for k in range(4):
        m.box(T, 1.5 - 0.1 * (k % 2), 11.0 + 0.62 * k, -1.7, 4.9 + 0.1 * (k % 2), 11.36 + 0.62 * k, 1.7, STEEL, name="fin")
    m.box(T, 1.9, 11.0, -1.3, 4.5, 13.4, 1.3, M.flat((112, 116, 124), 0.05), name="cylinder")
    m.box(T, 1.6, 13.3, -1.6, 4.8, 13.9, 1.6, STEEL, name="head")
    # the motor, with its fins and its box of switches
    P.tube(m, T, (-2.4, 10.6, -2.0), (-2.4, 10.6, 2.4), 1.9, BLUE, 14, "motor")
    for k in range(5):
        m.ring(T, (-2.4, 10.6, -1.5 + 0.8 * k), 1.8, 2.1, 0.14, 14, BLUE, 2, "motor_fin", "motor_fin")
    m.box(T, -3.5, 12.3, -1.3, -1.3, 13.5, 0.9, M.flat((34, 36, 40), 0.03), name="switch_box")
    m.box("lights" if running else T, -2.75, 13.4, -0.6, -2.05, 13.75, 0.1, M.flat((90, 240, 110) if running else (48, 74, 52), 0.0, edged=False), name="lamp")
    # the belt between them, behind a guard
    m.box(T, -4.3, 8.7, 2.5, 5.0, 12.2, 3.3, M.slats((52, 56, 62), (18, 19, 22), size=0.6), name="belt_guard")
    # the pipe down to the tank, the gauge, and the hose hung in a coil
    hose(m, [(4.9, 12.4, -0.6), (6.4, 12.0, -0.8), (6.6, 9.6, -0.6), (6.0, 7.6, -0.4)], 0.28, M.flat((196, 122, 72), 0.04))
    P.tube(m, T, (0.4, 8.7, -1.7), (0.4, 9.9, -1.7), 0.3, STEEL, 8, "gauge_stem")
    P.tube(m, T, (0.4, 10.4, -1.9), (0.4, 10.4, -1.2), 1.0, M.chrome, 14, "gauge_rim")
    P.roundel(m, T, (0.4, 10.4, -1.96), 2, -1, 0.94, dial((0.4, 10.4), 40), "gauge")
    for k, r in enumerate((1.9, 1.62, 1.9)):
        m.ring(T, (-5.7, 6.4, -2.6 - 0.42 * k), r - 0.3, r, 0.4, 12, M.flat((238, 186, 40), 0.05), 2, "hose_coil", "hose_coil")
    return m


def air_compressor():
    return compressor(False)


def air_compressor_running():
    return compressor(True)


def traction_board():
    """A plastic board, as long as its block: a slot to hold it by at each end, a row of teeth down each side, and studs between."""
    m = Block("traction_board", "Traction Board")
    dark = M.flat((196, 84, 14), 0.05)
    for s in (-1, 1):
        m.box(T, s * 4.35 - 0.65, 0.0, -8.0, s * 4.35 + 0.65, 0.85, 8.0, ORANGE, name="rail", split=17)
        m.box(T, s * 2.6 - 1.1, 0.0, -7.2, s * 2.6 + 1.1, 0.45, 7.2, dark, name="web", split=17)
    m.box(T, -1.5, 0.0, -5.6, 1.5, 0.45, 5.6, dark, name="web", split=17)
    for e in (-1, 1):  # the ends, on either side of the slot
        m.box(T, -3.7, 0.0, e * 7.6 - 0.4, 3.7, 0.7, e * 7.6 + 0.4, ORANGE, name="end")
        m.box(T, -3.7, 0.0, e * 5.75 - 0.35, 3.7, 0.7, e * 5.75 + 0.35, ORANGE, name="bar")
    for i in range(9):
        z = -4.8 + 1.2 * i
        for x in (-3.0, -1.0, 1.0, 3.0):
            m.box(T, x - 0.55, 0.4, z - 0.24, x + 0.55, 1.05, z + 0.24, ORANGE if (i + int(x)) % 2 else dark, rot=(0, 24 if x > 0 else -24, 0), pivot=(x, 0.5, z), name="tooth")
    return m


# ---------------------------------------------------------------- chargers: on a wall, which is at their back

GLOW = M.flat((92, 236, 150), 0.0, edged=False)
SKY = M.flat((86, 200, 255), 0.0, edged=False)
RUBBER = M.flat((34, 36, 40), 0.05)
PLUG = (4.4, 9.6)  # where the holster is, from the middle, and how high: HomeChargerBlockEntity knows it too


def plug_in(m, x, y, z, c):
    """The plug, nose down in its holster, with the cable off the end of its grip."""
    P.tube(m, T, (x, y - 1.0, z), (x, y + 0.8, z), 0.85, M.black, 12, "plug")
    m.rod(T, (x, y + 0.6, z), (x + 0.5, y + 2.9, z - 0.7), (0.6, 0.75), RUBBER, "plug_grip")
    m.box(T, x - 0.25, y + 1.0, z - 0.95, x + 0.25, y + 1.7, z - 0.6, c, name="plug_button")


def home(out):
    """A white box with a line of green light, and a hook with the cable round it."""
    m = Block("home_charger" + ("_out" if out else ""), "Home Charger")
    w = M.coat((236, 238, 240), 0.5)
    m.box(T, -4.6, 3.6, 7.4, 4.6, 14.6, 8.0, M.flat((120, 124, 132), 0.05), name="wall_plate")
    cab(m, -4.0, 2.4, 4.4, 14.0, 5.2, 7.6, 0.9, {"*": w}, name="charger_box", bottom=True)
    s = M.Sheet("xy", -3.3, 8.4, 1.7, 13.2)
    s.poly([(-1.1, 13.0), (0.5, 10.7), (-0.5, 10.7), (-0.2, 8.6), (-2.1, 11.3), (-0.9, 11.3)], (92, 236, 150))
    face(m, -3.3, 1.7, 8.4, 13.2, 5.16, M.on(RUBBER, s), name="charger_front")
    m.box("lights", -3.1, 7.5, 5.05, 1.5, 7.9, 5.25, GLOW, name="charger_line")
    x, y = PLUG
    m.box(T, x - 1.2, y - 2.4, 5.4, x + 1.2, y + 0.2, 7.6, M.black, name="holster")
    P.tube(m, T, (x, y - 0.4, 6.2), (x, y + 0.35, 6.2), 1.1, M.black, 12, "holster_ring", r0=0.8)
    P.tube(m, T, (-0.8, 2.6, 5.4), (-0.8, 2.6, 7.6), 0.9, M.black, 10, "cable_hook")
    P.tube(m, T, (-0.8, 2.6, 5.0), (-0.8, 2.6, 5.4), 1.4, M.black, 10, "cable_hook")
    P.tube(m, T, (-0.8, 3.6, 6.4), (-0.8, 4.6, 6.4), 0.5, M.black, 8, "gland")
    if not out:
        for k, r in enumerate((2.5, 2.1, 2.4)):
            m.ring(T, (-0.8, 2.6, 5.75 + 0.6 * k), r - 0.5, r, 0.27, 14, RUBBER, 2, "cable_coil", "cable_coil%d" % k)
        hose(m, [(1.4, 2.4, 6.2), (3.4, 2.6, 6.0), (5.8, 5.0, 5.6), (6.2, 9.0, 5.4), (5.7, 12.0, 5.4), (5.0, 12.4, 5.5)], 0.3, RUBBER, "cable")
        plug_in(m, x, y, 6.2, GLOW)
    return m


def home_charger():
    return home(False)


def home_charger_out():
    return home(True)


def fast(out):
    """A dark steel cabinet with fins down its sides, a screen, and a cable as thick as a wrist."""
    m = Block("fast_charger" + ("_out" if out else ""), "Fast Home Charger")
    d = M.coat((44, 48, 56), 0.5)
    m.box(T, -6.4, 0.8, 7.4, 4.4, 15.6, 8.0, M.flat((120, 124, 132), 0.05), name="wall_plate")
    cab(m, -6.0, 2.6, 1.4, 15.0, 3.6, 7.6, 0.8, {"*": d}, name="charger_box", bottom=True)
    for i in range(9):
        m.box(T, -6.35, 2.6 + i * 1.3, 4.6, -5.9, 3.0 + i * 1.3, 7.4, STEEL, name="charger_fin")
    m.box(T, -5.0, 9.0, 3.42, 1.6, 13.8, 3.62, M.black, name="charger_screen")
    face(m, -4.6, 1.2, 9.4, 13.4, 3.4, M.on(M.flat((12, 26, 40), 0.0), M.slats((26, 86, 128), (12, 26, 40), 1.0, 0.18)), name="charger_screen")
    m.box("lights", -4.2, 9.9, 3.3, -0.6, 10.7, 3.4, SKY, name="charger_bar")
    m.box("lights", -4.2, 11.6, 3.3, -2.6, 12.9, 3.4, SKY, name="charger_bar")
    m.box("lights", -5.4, 14.1, 3.4, 2.0, 14.45, 3.65, SKY, name="charger_line")
    face(m, -4.8, 1.4, 3.0, 6.4, 3.56, M.letters("FAST", (220, 226, 234)), name="charger_name")
    m.box(T, -5.0, 7.2, 3.4, 1.6, 7.7, 3.65, HAZ, name="charger_stripe")
    x, y = PLUG
    x += 0.8
    m.box(T, x - 1.5, y - 3.0, 4.2, x + 1.5, y + 0.2, 7.6, M.black, name="holster")
    P.tube(m, T, (x, y - 0.4, 5.6), (x, y + 0.4, 5.6), 1.35, M.black, 12, "holster_ring", r0=1.0)
    P.tube(m, T, (1.0, 0.6, 5.6), (1.0, 1.6, 5.6), 0.8, M.black, 8, "gland")
    if not out:
        plug_in(m, x, y, 5.6, SKY)
        hose(m, [(1.0, 0.8, 5.6), (2.6, 0.5, 5.4), (5.6, 1.6, 5.0), (7.2, 5.4, 4.7), (7.2, 10.2, 4.6), (6.4, 12.4, 4.7), (5.7, 12.5, 4.9)], 0.5, RUBBER, "cable")
    return m


def fast_charger():
    return fast(False)


def fast_charger_out():
    return fast(True)


MODELS = {f.__name__: f for f in (home_charger, home_charger_out, fast_charger, fast_charger_out, car_lift, car_lift_item, car_lift_far, car_lift_carriage, car_lift_arm, car_lift_slider, car_lift_pad, engine_hoist_base, engine_hoist_boom, engine_hoist_ram,
                                  engine_hoist_rod, engine_hoist_hook, engine_hoist, air_compressor, air_compressor_running, traction_board)}
