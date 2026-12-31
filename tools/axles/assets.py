"""The words about axles past the second, and about steering with all of a car's wheels: python3 tools/axles/assets.py

The parts are in tools/custom/axlelist.py, and their shapes in tools/models/custom_axles.py.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
LANG = os.path.join(HERE, "../../src/main/resources/assets/reikocars/lang/en_us.json")

SIDES = (("l", "Left"), ("r", "Right"))
WORDS = [
    ("part_slot.reikocars.extra_axle_1", "Third Axle"),
    ("part_slot.reikocars.extra_axle_2", "Fourth Axle"),
    *[(f"part_slot.reikocars.{kind}_4{side}", f"{word} {name}, Axle 4") for kind, name in (("rim", "Wheel"), ("tire", "Tire")) for side, word in SIDES],
    *[(f"part_slot.reikocars.brakes_{axle}{side}", f"{word} Brake, Axle {axle}") for axle in (3, 4) for side, word in SIDES],
    # What the parts say about themselves.
    ("part_stat.reikocars.axle_goes", "Goes wherever you hold it, if the frame has room"),
    ("part_stat.reikocars.axle_drives", "Driven, in a car with rear or all-wheel drive"),
    ("part_stat.reikocars.axle_steers", "Its wheels steer, up to %s°"),
    ("part_stat.reikocars.axle_trails", "Its wheels follow round corners by themselves, up to %s°"),
    ("part_stat.reikocars.axle_fixed", "Its wheels don't turn, so the car can't crab walk on it"),
    ("part_stat.reikocars.axle_lifts", "%s lifts it off the road"),
    ("part_stat.reikocars.crab", "%s: tight circles and crab walking, up to %s°"),
    ("part_stat.reikocars.pivots", "Also drives sideways, and turns on the spot"),
    # Building.
    ("axles.reikocars.too_short", "Make the frame %s pixels longer first: the %s has no room. Cut it with an Angle Grinder and weld a piece in."),
    ("axles.reikocars.draw_longer", "This frame has no room for the %s. Draw it longer on a Frame Table."),
    ("axles.reikocars.no_room", "This frame can't be made long enough for the %s."),
    ("axles.reikocars.between", "There's no room left beside the axle that's on. Take it off and put it further along."),
    ("axles.reikocars.in_the_way", "The %s is where its wheels would go. Take it off, or hold the axle somewhere else."),
    ("custom.reikocars.problem.no_room", "No room under the frame any more: %s"),
    ("custom.reikocars.wheels", "%s drive"),
    # At the wheel.
    ("key.reikocars.steer_mode", "Steering Mode"),
    ("key.reikocars.lift_axles", "Lift Axles Up/Down"),
    ("hud.reikocars.steer_mode", "[%s] Steering: %s"),
    ("hud.reikocars.lift_axles", "[%s] Lift axle: up / down"),
    ("hud.reikocars.sidle", "%s / %s: move left or right"),
    ("hud.reikocars.spin", "%s / %s: turn on the spot"),
    ("axles.reikocars.mode.road", "Road"),
    ("axles.reikocars.mode.circle", "Circle"),
    ("axles.reikocars.mode.crab", "Crab"),
    ("axles.reikocars.mode.sideways", "Sideways"),
    ("axles.reikocars.mode.spin", "Spin"),
    ("axles.reikocars.mode.road.on", "Steering: Road. Drives as usual."),
    ("axles.reikocars.mode.circle.on", "Steering: Circle. The rear wheels turn against the front ones."),
    ("axles.reikocars.mode.crab.on", "Steering: Crab. All the wheels turn the same way."),
    ("axles.reikocars.mode.sideways.on", "Steering: Sideways. Steer left or right to go there."),
    ("axles.reikocars.mode.spin.on", "Steering: Spin. Steer left or right to turn on the spot."),
    ("axles.reikocars.cannot", "This car's steering has only one mode. Crab Steering or Corner Modules have more."),
    ("axles.reikocars.towing", "no %s steering with a trailer on"),
    ("axles.reikocars.stops_lift", "lift the %s for %s steering"),
    ("axles.reikocars.stops", "the %s can't turn its wheels for %s steering"),
    ("axles.reikocars.stop_first", "stop the car for %s steering"),
    ("axles.reikocars.skipped", "%s (Skipped: %s.)"),
    ("axles.reikocars.no_lift", "This car has no axle that lifts. A Lift Axle does."),
    ("axles.reikocars.lifted", "Lift axle up: less drag, and it carries less"),
    ("axles.reikocars.lowered", "Lift axle down"),
]


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    with open(LANG, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    every.update(WORDS)
    with open(LANG, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=True) + ("\n" if raw.endswith("\n") else ""))


if __name__ == "__main__":
    words()
    print(len(WORDS), "words")
