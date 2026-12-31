"""Motorcycles' engines built up from a bare case, and blocks somebody's cast themselves; in the same form as partslist.py's (which takes these in with its
own). The shapes are in tools/models/custom_bike_engine.py and custom_engine.py.

A motorcycle's case with stock parts in it is the engine of the same sort that comes in one piece (bikeslist.py), to the horsepower. Nearly everything that goes
in it is what goes in a car's block. Besides what those say, there's:

  strokes  2 for one with no valves, which takes reeds in place of a camshaft, and no sump
  bore     barrels: how much bigger they make the engine, as a share of what it was
  reeds    1 for a two-stroke's reeds
"""
import bikeslist


def case(like, kg, scale, paint, **more):
    """The numbers of the one-piece engine `like`, for a case of `kg` that everything weighs `scale` of what it does in a V8 in."""
    return kg, dict(bikeslist.PARTS["engine_" + like][3], bike=1, toy=2, scale=scale, paint=paint, **more)


def block(name, like, kg, cost, scale, paint, line, **more):
    kg, stats = case(like, kg, scale, paint, **more)
    return name, kg, cost, stats, line


PARTS = {
    "block_mower": block("Lawnmower Engine Case", "mower", 4, "2 iron", .065, 0xB4B8BE, "The bottom half of a lawnmower, and none of the grass."),
    "block_two_stroke": block("Two-Stroke Case", "two_stroke", 8, "2 iron, 1 iron_gear", .11, 0x4A4D54, "No camshaft, no valves, no sump. It wants reeds, and gasoline with oil in it.", strokes=2),
    "block_thumper": block("Big Single Case", "thumper", 14, "4 iron", .185, 0x9A9DA4, "Two halves of a case with one enormous hole in the top."),
    "block_parallel_twin": block("Parallel Twin Case", "parallel_twin", 20, "5 iron", .265, 0x9A9DA4, "Room for two pistons that go up and down together."),
    "block_vtwin": block("V-Twin Case", "vtwin", 25, "6 iron, 1 iron_gear", .325, 0x9A9DA4, "Two holes, leaning away from each other. Both rods go on one pin."),
    "block_big_vtwin": block("Big V-Twin Case", "big_vtwin", 34, "8 iron, 1 iron_gear", .44, 0x3A3C42, "The same again, for pistons like paint cans."),
    "block_triple": block("Inline-Triple Case", "triple", 24, "6 iron, 1 iron_gear", .27, 0x3A3C42, "Three in a row across the frame. Its barrels have water round them, so it needs a radiator."),
    "block_inline_four": block("Inline-Four Case", "inline_four", 26, "7 iron, 1 gold_gear", .285, 0xB4B8BE, "Four little holes, and a very long way to the redline. Needs a big radiator."),
    "block_hub_motor": block("Bike Motor Housing", "hub_motor", 15, "4 iron, 1 copper", .33, 0xB4B8BE, "A can that lies across the frame. Windings, a rotor and an inverter go in by hand.", up=4, down=3, housing=1),
    "block_hub_dual": block("Big Bike Motor Housing", "hub_dual", 26, "6 iron, 2 copper", .5, 0x888C96, "The same, but as wide as an inline four. Whatever goes in it does twice as much.", up=4, down=3, housing=1),
    "barrels_iron": ("Iron Barrels", 30, "3 iron", dict(strong=1.65), "Cast iron, with fins if there's no water to go round them. For motorcycle engines."),
    "barrels_aluminum": ("Aluminum Barrels", 17, "3 iron, 2 copper", dict(strong=1.8, cool=.05), "Lighter, and they get rid of their heat quicker. For motorcycle engines."),
    "barrels_big": ("Big-Bore Barrels", 26, "4 iron, 1 gold", dict(strong=1.6, bore=.14, revs=-.03), "Black, with polished fins, and as wide inside as they dare. More engine on the same case. For motorcycle engines."),
    "barrels_plated": ("Plated Barrels", 15, "4 iron, 1 gold, 2 quartz", dict(strong=2.6, revs=.06, cool=.04), "Lined with something harder than steel, a hair thick. For motorcycle engines."),
    "reeds_steel": ("Steel Reeds", 2, "1 iron", dict(flat=.68, reeds=1), "Little flaps that let the mixture into a two-stroke, and not out again."),
    "reeds_fiberglass": ("Fiberglass Reeds", 1, "1 iron, 1 glass, 1 slime", dict(power=.05, peak=.05, flat=.72, reeds=1), "Quicker to open than steel ones, and when one breaks it does no harm. For two-strokes."),
    "reeds_carbon": ("Carbon Reeds", 1, "1 iron, 4 coal, 1 gold", dict(power=.09, peak=.12, flat=.77, burn=1.08, lope=.4, reeds=1), "They open if you breathe on them. Everything comes at once, near the top. For two-strokes."),
    # (What one's like is up to whoever drew it: see com.reiko.cars.casting.BlockDesign. These are only so that there's something.)
    "block_handmade": ("Cast Engine Block", 105, "13 iron", dict(hp=355, size=3, burn=1.25, redline=.84, rpm=5600, litres=5.0, cylinders=8, scale=1.0, paint=0x6E7276),
                       "Drawn up, poured and bored by hand at an Engine Foundry. The rest of the engine goes in on an Engine Stand."),
}

KINDS = {"barrels": ("barrels", "Cylinder Barrels"), "reeds": ("camshaft", "Camshafts")}
