"""Draws the vehicles' inventory pictures from their models: the whole vehicle (its paint on a layer of its own, for the game to
dye), its body shell, its seats and dash, and its chassis.

    python3 icons.py [ids...] [--look OUT.png] [--part 1/4]
"""
import re
import sys

import numpy as np
from PIL import Image

import build
import kit
import view

N, SS = 64, 8  # the picture's size, and how much finer it's drawn first
ITEMS = kit.ROOT + "/src/main/resources/assets/reikocars/textures/item/"
VIEW = (-58, 17)
CABIN = re.compile(r"(seat|bench|headrest|dash|steering|gauges|screen|vent$|console|glove|pedal|shift|armrest)")
CHASSIS = re.compile(r"(axle|differential|drive_shaft|frame|frame_rail|rail|cross_member|spring|leaf_spring|shock|shock_spring|floor|engine|engine_cover|"
                     r"cylinder|transmission|exhaust|exhaust_link|muffler|muffler_band|muffler_tip|swingarm|chain|radiator|battery|battery_pack|subframe|"
                     r"fuel_tank|fuel_tank_strap|fuel_tank_cap|gear_tunnel|axle_housing|axle_pivot|front_axle|axle_block|motor|hub_motor|tongue|coupler|"
                     r"jack|jack_foot|jack_wheel|hitch|fan_belt|oil_filter|platform|fifth_wheel.*|brake_chamber|air_tank|stand|track|track_.*|roller|sprocket)$")
BIKES = ("sport_bike", "cruiser", "dirt_bike", "scooter", "electric_moped")
MACHINES = ("excavator", "bulldozer", "wheel_loader", "crane")
UNDER = re.compile(r"(rear_frame|front_frame|axle_housing|bend_pin|bend_yoke|hull|idler_yoke|carrier_roller|steering_ram|track_.*)$")
BARE = re.compile(r"(seat_well|bench_box)")


def small(a):
    h, w = a.shape[:2]
    return a.reshape(h // SS, SS, w // SS, SS, *a.shape[2:]).mean((1, 3))


def shots(mesh, at):
    """The mesh drawn with white paint and with black, on black; and how much of each pixel it covers."""
    size = (N * SS, N * SS)
    white, z = view.draw(mesh, at, size, 0xFFFFFF, bg=(0, 0, 0), ss=1, raw=True)
    black, _ = view.draw(mesh, at, size, 0x000000, bg=(0, 0, 0), ss=1, raw=True)
    there = (z > 0).astype(float)
    c = small(there)
    k = np.maximum(c, 1e-6)[..., None]
    return small(white * there[..., None]) / k, small(black * there[..., None]) / k, c


def outline(rgb, on, by=0.5):
    """Darken the pixels round the edge, so it stands out in a slot."""
    p = np.pad(on, 1)
    edge = on & ~(p[:-2, 1:-1] & p[2:, 1:-1] & p[1:-1, :-2] & p[1:-1, 2:])
    rgb = rgb.copy()
    rgb[edge] *= by
    return rgb


def layer(rgb, on):
    out = np.zeros((N, N, 4), np.uint8)
    out[..., :3] = np.clip(rgb, 0, 255)
    out[..., 3] = np.where(on, 255, 0)
    out[~on] = 0
    return Image.fromarray(out)


def crisp(rgb):
    """A little more contrast than a photo has: it's seen very small."""
    m = rgb.mean(-1, keepdims=True)
    return np.clip((rgb - m) * 1.12 + (m - 96) * 1.18 + 104, 0, 255)


def ends(q):
    M = q.matrix()
    p = np.array([M @ [(q.lo, q.hi)[i][0], (q.lo, q.hi)[j][1], (q.lo, q.hi)[k][2], 1] for i in (0, 1) for j in (0, 1) for k in (0, 1)])[:, :3]
    return p.min(0) - 0.6, p.max(0) + 0.6


def under(cubes, low=11):
    """The wheels, and what holds them together: not a rail or a tank that hangs in the air once the body's gone."""
    wheels = [q for q in cubes if q.bone.top().name.startswith(("wheel", "fork"))]
    rest = [q for q in cubes if q.bone.top().name in ("trim", "detail") and CHASSIS.match(q.name) or q.name in ("floorboard", "underside")]
    box = [ends(q) for q in rest]
    left, keep = set(range(len(rest))), []
    while left:
        todo, clump = [left.pop()], []
        while todo:
            a = todo.pop()
            clump.append(a)
            near = [b for b in left if (box[a][0] <= box[b][1]).all() and (box[b][0] <= box[a][1]).all()]
            left.difference_update(near)
            todo += near
        if min(box[a][0][1] for a in clump) < low:
            keep += clump
    return wheels + [rest[a] for a in keep]


def undercarriage(cubes):
    """What a construction machine runs on: its tracks or its wheels, and the frame between them."""
    return [q for q in cubes if q.bone.top().name.startswith(("wheel", "track", "under")) or UNDER.match(q.name)]


def piece(m, cubes, at, c, gain=1.0, lift=0):
    m.cubes = cubes
    a, b, cover = shots(m.mesh(), at)
    on = cover > 0.42
    return layer(outline(crisp(b + np.maximum(c, 0.15) * (a - b)) * gain + lift, on), on)


def pictures(id, tint):
    m = build.models()[id]().finish(rays=8, cull=False)  # its shadows needn't be fine at this size
    c = np.array([tint >> 16 & 255, tint >> 8 & 255, tint & 255], float) / 255
    a, b, cover = shots(m.mesh(), VIEW)
    on = cover > 0.42
    share = (a - b).mean(-1) / np.maximum(a.mean(-1), 1)
    paint = on & (share > 0.45)
    grey = np.repeat((a - b).mean(-1, keepdims=True) + 0.4 * b.mean(-1, keepdims=True), 3, -1) * 1.06
    out = {id + "_paint": layer(outline(grey, on), paint), id + "_trim": layer(outline(crisp(b + c * (a - b)), on), on & ~paint)}
    cubes = m.cubes
    if m.group != "trailer":
        inside = [q for q in cubes if q.bone.top().name in ("trim", "lights") and CABIN.match(q.name) and not BARE.match(q.name)]
        if id in BIKES:
            inside = [q for q in cubes if q.name.startswith("seat")]
        if id in MACHINES:
            inside = [q for q in inside if q.name != "steering_ram"]
        z = [(q.matrix() @ np.append((q.lo + q.hi) / 2, 1))[2] for q in inside]
        inside = [q for q, d in zip(inside, z) if d < min(z) + 34]  # only the front rows of a bus's many
        out[id + "_interior"] = piece(m, inside, (-140, 24), c, 1.15, 10)
        out[id + "_chassis"] = piece(m, undercarriage(cubes) if id in MACHINES else under(cubes), VIEW, c, 1.3, 16)
    elif id == "box_trailer":
        out["trailer_chassis"] = piece(m, under(cubes, 20), VIEW, c, 1.3, 16)
    out[id + "_body"] = piece(m, [q for q in cubes if q.bone.top().name == "body" and q.name != "track_frame"], VIEW, c, 1, 14 if c.max() < 0.25 else 0)
    return out


if __name__ == "__main__":
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    paints = build.paints()
    look = part = None
    if "--look" in sys.argv:
        look = sys.argv[sys.argv.index("--look") + 1]
        args.remove(look)
    if "--part" in sys.argv:
        part = sys.argv[sys.argv.index("--part") + 1]
        args.remove(part)
    known = build.models()
    ids = args or [i for i in paints if i in known]
    if part:
        i, n = (int(x) for x in part.split("/"))
        ids = ids[i - 1::n]
    rows = []
    for id in ids:
        tint = int(paints[id], 16)
        pics = pictures(id, tint)
        if look:
            c = np.array([tint >> 16 & 255, tint >> 8 & 255, tint & 255], float) / 255
            p = np.array(pics[id + "_paint"]).astype(float)
            p[..., :3] *= c
            whole = Image.fromarray(p.astype(np.uint8))
            whole.alpha_composite(pics[id + "_trim"])
            rows.append([whole] + [pics[k] for k in pics if not k.endswith(("_paint", "_trim"))])
        else:
            for k, p in pics.items():
                p.save(ITEMS + k + ".png")
        print(id, flush=True)
    if look:
        o = Image.new("RGB", (5 * 200, 200 * len(rows)), (139, 139, 139))
        for j, row in enumerate(rows):
            for i, p in enumerate(row):
                q = p.resize((192, 192), 0)
                o.paste(q, (i * 200 + 4, j * 200 + 4), q)
        o.save(look)
