"""The Frame Table: a thick steel table drilled full of holes, with clamps and stops on it, tubes to cut on the shelf under it and a drawing pinned to its side."""
import mats as M
import parts as P
from blockkit import Block

T = "trim"
BLUE, IRON, STEEL = M.coat((38, 74, 116), 0.6), M.flat((46, 49, 56), 0.07), M.brushed((172, 178, 186))
TOP = 13.2


def frame_table():
    m = Block("frame_table", "Frame Table")
    plate = M.brushed((120, 126, 135), 0.1)
    red = M.flat((190, 48, 38))
    # legs of square tube, with leveling feet, and rails between them
    for x in (-1, 1):
        for z in (-1, 1):
            m.box(T, min(x * 7.4, x * 5.8), 0.9, min(z * 7.4, z * 5.8), max(x * 7.4, x * 5.8), 11.4, max(z * 7.4, z * 5.8), BLUE, name="leg")
            P.tube(m, T, (x * 6.6, 0.0, z * 6.6), (x * 6.6, 0.4, z * 6.6), 1.2, IRON, 10, "foot")
            P.tube(m, T, (x * 6.6, 0.4, z * 6.6), (x * 6.6, 1.0, z * 6.6), 0.4, STEEL, 8, "screw")
    for z in (-7.0, 6.2):
        m.box(T, -5.8, 3.0, z, 5.8, 4.0, z + 0.8, BLUE, name="rail")
        m.box(T, -5.8, 10.2, z, 5.8, 11.4, z + 0.8, BLUE, name="rail")
    for x in (-7.0, 6.2):
        m.box(T, x, 3.0, -5.8, x + 0.8, 4.0, 5.8, BLUE, name="rail")
        m.box(T, x, 10.2, -5.8, x + 0.8, 11.4, 5.8, BLUE, name="rail")
    # the top: a thick plate, holes in it all over, and a chamfer round it
    m.box(T, -7.7, 11.4, -7.7, 7.7, 11.8, 7.7, IRON, name="under")
    holes = [((i + 0.5) / 7, (j + 0.5) / 7) for i in range(7) for j in range(7)]
    m.box(T, -8.0, 11.8, -8.0, 8.0, TOP, 8.0, {"*": M.brushed((104, 110, 119), 0.1), "up": M.on(plate, M.dots((20, 22, 26), holes, 0.34))}, name="top")
    # on the shelf: lengths of tube, round and square, waiting to be cut
    m.box(T, -6.2, 3.6, -6.2, 6.2, 4.0, 6.2, IRON, name="shelf")
    colors = (STEEL, M.brushed((104, 112, 128)), STEEL, M.brushed((206, 211, 218)), M.brushed((104, 112, 128)))
    for i, c in enumerate(colors):
        P.tube(m, T, (-7.6 + 0.3 * (i % 3), 4.75, -4.2 + i * 1.5), (7.5 - 0.5 * (i % 2), 4.75, -4.2 + i * 1.5), 0.72, c, 10, "stock")
    for i, c in enumerate(colors[1:4]):
        P.tube(m, T, (-7.2 + 0.4 * i, 6.0, -3.45 + i * 1.5), (7.2 - 0.3 * i, 6.0, -3.45 + i * 1.5), 0.72, c, 10, "stock")
    m.box(T, -7.3, 4.0, 4.0, 7.0, 5.4, 5.4, M.brushed((150, 156, 165)), name="square_stock")
    # clamps and stops round the edge
    for x, z in ((-6.6, -6.6), (6.6, -6.6), (-6.6, 6.6), (6.6, 6.6)):
        m.box(T, x - 0.7, TOP, z - 0.7, x + 0.7, TOP + 0.5, z + 0.7, STEEL, name="stop")
        P.tube(m, T, (x, TOP + 0.5, z), (x, TOP + 1.5, z), 0.3, M.chrome, 8, "pin")
        m.box(T, x - 0.55, TOP + 1.3, z - 0.15, x + 0.55, TOP + 1.6, z + 0.15, red, name="handle")
    # a drawing pinned to the front, and a square and a tape hung beside it
    front = -7.75
    m.box(T, -3.6, 5.2, front - 0.02, 3.4, 10.6, front + 0.1, M.flat((26, 74, 122)), name="drawing")
    ink = M.flat((214, 232, 246))
    for x0, y0, x1, y1 in ((-2.8, 6.6, 2.6, 6.75), (-2.8, 6.6, -2.65, 7.8), (2.45, 6.6, 2.6, 7.9), (-2.8, 7.7, -1.1, 7.85), (1.0, 7.8, 2.6, 7.95), (-0.7, 9.3, 0.7, 9.45), (-3.2, 5.6, 0.2, 5.7), (1.2, 5.6, 3.0, 6.1)):
        m.box(T, x0, y0, front - 0.06, x1, y1, front, ink, name="line")
    m.rod(T, (-1.1, 7.8, front - 0.03), (-0.65, 9.4, front - 0.03), 0.07, ink, "line")
    m.rod(T, (1.05, 7.9, front - 0.03), (0.65, 9.4, front - 0.03), 0.07, ink, "line")
    for x in (-3.3, 3.1):
        m.box(T, x - 0.2, 10.1, front - 0.12, x + 0.2, 10.5, front, red, name="pin")
    m.box(T, 4.2, 6.2, front, 4.7, 10.8, front + 0.2, STEEL, name="square_blade")
    m.box(T, 4.2, 6.2, front, 6.6, 6.7, front + 0.2, STEEL, name="square_foot")
    m.box(T, -5.9, 7.6, front - 0.4, -4.3, 9.2, front + 0.5, M.flat((226, 178, 46)), name="tape")
    m.box(T, -5.5, 8.0, front - 0.5, -4.7, 8.8, front - 0.3, IRON, name="tape_middle")
    return m


MODELS = {"frame_table": frame_table}
