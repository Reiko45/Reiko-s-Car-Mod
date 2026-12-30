"""Suspension that's put together out of arms, springs and shocks, more sway bars, and more to steer with: more of partslist.py's parts, as it
has them. The shapes are in tools/models/custom_setup.py, and what the numbers mean is at the top of partslist.py."""

HEIGHT = dict(up=3, down=3)  # its spring seats screw up and down (com.reiko.cars.custom.Dial)

PARTS = {
    # ---- what the wheels are held by, with room for a spring and a shock at each corner ----
    "suspension_arms": ("Control Arms", 18, "5 iron, 1 iron_gear", dict(HEIGHT, mounts=1, camber=5, turn=.02), "Two arms a side and nothing between them yet. Bring your own springs and shocks."),
    "suspension_struts": ("Strut Arms", 13, "4 iron, 1 iron_gear", dict(HEIGHT, mounts=1, camber=3.5), "One arm underneath, and the shock does the rest. Light and simple."),
    "suspension_multilink": ("Multi-Link Arms", 20, "6 iron, 1 gold_gear", dict(HEIGHT, mounts=1, camber=6, turn=.03, grip=.02), "Five little arms a side, that keep the tire flat on the road whatever the body's doing."),
    "suspension_four_link": ("Four-Link Axle", 52, "9 iron, 1 iron_gear", dict(up=4, down=2, mounts=1, camber=1, turn=-.03, carry=.1, rough=.08, travel=.1), "One solid axle on four long bars. Its wheels stay square to the road, or to the rock."),
    "suspension_stance": ("Camber Arms", 16, "5 iron, 1 gold_gear, 1 pink", dict(up=2, down=5, mounts=1, camber=12, lift=-.5, turn=.01), "They wind in and in, until the wheels lean together at the top as if they're sharing a secret."),
    # ---- springs, a pair for one end ----
    "springs_soft": ("Comfort Springs", 9, "3 iron", dict(stiff=.7, turn=-.04, rough=.06), "Soft as a sofa. Leans like one, too."),
    "springs_touring": ("Touring Springs", 9, "3 iron", dict(stiff=1), "What an ordinary car comes on."),
    "springs_sport": ("Sport Springs", 8, "3 iron, 1 red", dict(stiff=1.4, turn=.04, lift=-.5, rough=-.06), "A little shorter, and half as stiff again."),
    "springs_race": ("Race Springs", 7, "4 iron, 1 gold_gear", dict(stiff=2.1, turn=.07, lift=-.8, rough=-.14), "You'll meet every pebble in person. It hardly leans at all."),
    "springs_progressive": ("Progressive Springs", 9, "3 iron, 1 iron_gear", dict(stiff=1.2, turn=.04, lift=-.2, carry=.04, rough=.02), "Wound close at one end: soft over the bumps, and stiffer the further they're pushed."),
    "springs_long": ("Long-Travel Springs", 12, "5 iron, 1 slime", dict(stiff=.8, turn=-.06, lift=1.8, rough=.16, travel=.08, drag=.02), "Tall, soft and in no hurry. For where the road isn't."),
    "springs_load": ("Load Springs", 14, "6 iron", dict(stiff=1.8, turn=-.02, lift=.4, carry=.2, rough=.04), "They don't move until there's a ton on them."),
    # ---- shocks, a pair for one end ----
    "shocks_oil": ("Oil Shocks", 5, "2 iron, 1 slime", dict(damps=1), "A tube, a piston and a cup of oil."),
    "shocks_gas": ("Gas Shocks", 4, "2 iron, 1 slime, 1 yellow", dict(damps=1.2, turn=.01, grip=.01), "Gas keeps the oil from foaming, so they don't fade."),
    "shocks_adjustable": ("Adjustable Shocks", 5, "3 iron, 1 slime, 1 iron_gear, 1 red", dict(damps=1.2, turn=.015, grip=.015, up=5, down=5), "There's a knob at the bottom. Click it round until the car stops bouncing."),
    "shocks_race": ("Race Shocks", 5, "3 iron, 1 slime, 1 gold_gear, 1 blue", dict(damps=1.5, turn=.02, grip=.03, up=8, down=8), "A bottle of their own each, and sixteen clicks to get lost in."),
    "shocks_bypass": ("Bypass Shocks", 9, "5 iron, 2 slime, 1 gold_gear", dict(damps=1, turn=-.02, rough=.16, travel=.08, up=3, down=3), "Pipes down their sides let the oil round: easy in the middle, and firm before they hit the end."),
    # ---- sway bars ----
    "sway_bar_front": ("Front Sway Bar", 5, "2 iron", dict(turn=.025, antiroll=.5, ends=1), "Only at the front. It'd sooner push wide than spin."),
    "sway_bar_rear": ("Rear Sway Bar", 5, "2 iron, 1 red", dict(turn=.03, antiroll=.6, ends=2), "Only at the back. The nose tucks in, and the tail comes along behind."),
    "sway_bar_blade": ("Blade Sway Bars", 7, "4 iron, 1 gold_gear, 1 quartz", dict(turn=.08, antiroll=1.1, up=5, down=5), "Flat arms to turn on edge, five notches either way: more at the back, or more at the front."),
    # ---- steering ----
    "steering_ratio": ("Adjustable Rack", 11, "5 iron, 1 gold_gear, 1 iron_gear", dict(turn=1.05, up=4, down=4), "Change the gears in it: slow and calm, or half a turn of the wrist."),
    "steering_angle": ("Drift Angle Kit", 13, "6 iron, 1 gold_gear, 1 pink", dict(turn=1.1, lock=22), "Long arms and a cut-down rack. The front wheels turn until they're nearly sideways."),
    "steering_four_wheel": ("Four-Wheel Steering", 26, "8 iron, 2 gold_gear, 3 redstone", dict(turn=1.12, rears=6), "The back wheels steer as well: against the front ones when you're parking, and with them when you're flying."),
}

KINDS = {"springs": ("springs", "Springs"), "shocks": ("shocks", "Shocks")}

# What can be set on an alignment rack on suspension that comes in one piece, and how stiff its springs are; and how far its sway bars hold it up.
ONE_PIECE = {
    "suspension_leaf": dict(camber=.5, stiff=1.1), "suspension_stock": dict(camber=1.5), "suspension_lowered": dict(camber=2.5, stiff=1.3),
    "suspension_coilover": dict(camber=4, stiff=1.8), "suspension_air": dict(camber=7, stiff=1), "suspension_hydraulic": dict(camber=3, stiff=.9),
    "suspension_lift": dict(camber=1, stiff=.9), "suspension_crawler": dict(camber=.5, stiff=.6), "suspension_monster": dict(camber=.5, stiff=.8),
    "suspension_heavy": dict(camber=.5, stiff=1.7), "suspension_long_haul": dict(camber=.5, stiff=1.5), "suspension_dropped": dict(camber=.5, stiff=1),
    "sway_bar_steel": dict(antiroll=.5), "sway_bar_race": dict(antiroll=.9, up=3, down=3),
}


def tuned(parts):
    """`parts` with those numbers added to the ones they've got."""
    return {id: (*part[:3], part[3] | ONE_PIECE[id], part[4]) if id in ONE_PIECE else part for id, part in parts.items()}
