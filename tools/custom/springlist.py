"""Springs, shocks and forks of people's own, and motorcycle suspension that can be set; in the same form as partslist.py's (which takes these in with its own). The shapes of
the handmade ones are made by the game itself (com.reiko.cars.springs.SpringShapes), and the others' are in tools/models/bike_frames.py.

These stats mean something only here (com.reiko.cars.springs):

  squash, rebound  how hard it is to push together, and to pull apart (without them, both are what `damps` says)
  ways      which knobs there are on it: 1 its spring's preload, 2 squash and rebound, 3 all of them; and how far each goes either way: clicks
  stiff     on a motorcycle's fork or shocks, how stiff its spring is (1 for an ordinary motorcycle)
  mounts    on a swingarm, 1 if it wants shocks of its own; and twin, 1 if those go one on each side
"""

CAR = {
    "springs_handmade": ("Handmade Springs", 9, "4 iron, 1 coal", dict(stiff=1, up=6), "Drawn up and wound by hand at a Spring Bench. Somebody chose every turn."),
    "shocks_handmade": ("Handmade Shocks", 5, "3 iron, 1 slime", dict(damps=1), "Drawn up, filled and bled by hand at a Spring Bench. Give one a push and hear it breathe."),
}

CLICKS = dict(ways=3, clicks=8)

BIKE = {
    "fork_handmade": ("Handmade Fork", 13, "5 iron, 1 slime", dict(stiff=1, damps=1), "Drawn up, filled and bled by hand at a Spring Bench. It's as long as somebody wanted it."),
    "fork_cartridge": ("Cartridge Fork", 11, "6 iron, 1 gold_gear, 1 slime, 1 blue", dict(CLICKS, stiff=1.1, damps=1.1, turn=.08, grip=.02), "A blue knob, a red one, and a nut round them. It's as good as whoever turns them."),
    "fork_adventure": ("Adventure Fork", 14, "6 iron, 1 gold_gear, 2 slime", dict(CLICKS, stiff=.95, damps=1, lift=.8, turn=.02, rough=.28), "A lot of travel, and a lot of say in how it's used."),
    "swingarm_dual": ("Dual-Shock Swingarm", 9, "4 iron", dict(mounts=1, twin=1), "Two bolts, and nothing on them yet. Bring your own shocks."),
    "swingarm_linkage": ("Linkage Swingarm", 8, "5 iron, 1 gold_gear", dict(mounts=1, turn=.06, grip=.01), "Braced aluminum, with room for one shock in the middle. Bring your own."),
    "bikeshocks_chrome": ("Chrome Bike Shocks", 4, "3 iron, 1 slime, 1 quartz", dict(ways=1, clicks=8, stiff=1, damps=1, turn=.02), "Bright springs, and a ring to wind them up with."),
    "bikeshocks_reservoir": ("Reservoir Bike Shocks", 4, "4 iron, 1 slime, 1 gold_gear, 1 yellow", dict(CLICKS, stiff=1.15, damps=1.15, turn=.05, grip=.02), "A gold bottle on the back, and three things to turn."),
    "bikeshocks_long": ("Long Bike Shocks", 5, "4 iron, 2 slime, 1 white", dict(CLICKS, stiff=.95, damps=1, lift=1, rough=.28), "For keeping the back wheel out of your way."),
    "bikeshocks_low": ("Lowering Bike Shocks", 3, "3 iron, 1 slime, 1 black", dict(ways=1, clicks=8, stiff=1.3, damps=1.2, lift=-1.2, turn=.01), "Short and stubby. Your feet will reach the ground, and so will your pegs."),
}
BIKE = {id: (name, kg, cost, {**stats, "bike": 1}, line) for id, (name, kg, cost, stats, line) in BIKE.items()}

KINDS = {"bikeshocks": ("shocks", None)}
KIND_NAMES = {"bike_shocks": "Bike Shocks"}

BY_HAND = ("springs_handmade", "shocks_handmade", "fork_handmade", "bikeshocks_handmade")
BIKE["bikeshocks_handmade"] = ("Handmade Bike Shocks", 4, "3 iron, 1 slime", dict(stiff=1, damps=1, bike=1), "Drawn up, filled and bled by hand at a Spring Bench. A spring and a shock in one, and somebody chose both.")
