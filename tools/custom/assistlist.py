"""What helps with the driving of a custom car, or does it: cruise control, lane cameras, parking sensors, and what brings it when it's called; in
the same form as partslist.py's (which takes these in with its own). The shapes are in tools/models/custom_assist.py, under the same ids.

These stats mean something only here (com.reiko.cars.assist):

  cruise   1 for one that only holds a speed, 2 for one that keeps its distance too, 3 for one that also stops and goes with the traffic
  eyes     how far ahead it sees, in blocks
  lanes    1 for one that warns, 2 for one that steers
  parks    1 with somebody in it, 2 by itself as well
  summons  1 straight ahead and straight back, 2 to wherever you are
  calls    from how far away it can be sent, in blocks
  juts     (on bumpers) how far it stands out over the plain one, in pixels
"""

PARTS = {
    # ---- cruise control ----
    "cruise_stalk": ("Cruise Control", 1, "2 iron, 2 copper, 2 redstone", dict(cruise=1), "Holds the speed you set, up hill and down. It can't see a thing, so that's still your job."),
    "cruise_radar": ("Adaptive Cruise Control", 3, "4 iron, 3 copper, 4 redstone, 1 quartz", dict(cruise=2, eyes=40), "A radar on the bumper. Slows down for whoever's ahead, and picks up again once they've gone. Hands it back to you in slow traffic."),
    "cruise_radar_long": ("Stop-and-Go Cruise Control", 4, "5 iron, 4 copper, 6 redstone, 2 quartz, 1 gold", dict(cruise=3, eyes=96), "Sees 96 blocks, brakes to a standstill behind whoever's stopped, and sets off again after them. Traffic jams are its problem now."),
    # ---- lane cameras ----
    "lane_warning": ("Lane Camera", 1, "2 iron, 2 copper, 1 glass, 2 redstone", dict(lanes=1), "Watches the lines from behind the mirror, and buzzes the wheel on the side you're wandering off to."),
    "lane_keeping": ("Lane Keeping Camera", 2, "3 iron, 3 copper, 2 glass, 5 redstone, 1 quartz", dict(lanes=2), "Three cameras and a motor on the column. Steers down the middle of the lane, bends too, and changes lanes when you signal."),
    # ---- parking ----
    "park_assist": ("Parking Assist", 3, "4 iron, 4 copper, 5 redstone, 1 quartz", dict(parks=1), "Eight sensors in the bumpers. Finds a space, then does the wheel, the pedals and the worrying while you sit there."),
    "park_valet": ("Valet Parking", 4, "5 iron, 5 copper, 7 redstone, 2 quartz, 1 gold", dict(parks=2, calls=48), "Get out at the door, press the button on your key, and it goes and finds a space by itself."),
    # ---- coming when it's called ----
    "summon_basic": ("Straight Summon", 2, "3 iron, 3 copper, 4 redstone, 1 compass", dict(summons=1, calls=24), "Rolls straight ahead or straight back from your key. For getting out of a tight garage without being in it."),
    "summon_smart": ("Smart Summon", 5, "5 iron, 5 copper, 8 redstone, 2 quartz, 2 gold, 1 compass", dict(summons=2, calls=128), "A spinning eye on the roof. Comes to where you're standing from up to 128 blocks away, round corners, down roads and out of the garage."),
}

# How far a bumper stands out over the plain one, in pixels: a parking sensor's set in the skin of whichever's there.
JUTS = {"bumper_front_chrome": 1.0, "bumper_front_sport": .2, "bumper_front_steel": 2.0, "bumper_front_tube": 1.2, "bumper_front_plow": .8, "bumper_front_trophy": 1.2,
        "bumper_front_texas": .8, "bumper_front_moose": 1.7, "bumper_front_bus": .4, "bumper_front_nerf": 1.8, "bumper_front_bullet": 1.2, "bumper_front_push": 1.1,
        "bumper_front_fire": 3.6, "bumper_front_boxed": .5, "bumper_rear_chrome": 1.0, "bumper_rear_steel": 1.2, "bumper_rear_tube": 1.0, "bumper_rear_boxed": .5,
        "bumper_rear_trophy": .6, "bumper_rear_bus": .5, "bumper_rear_rig": .8, "bumper_rear_nerf": 1.4, "bumper_rear_continental": 4.1, "bumper_rear_chevron": 1.8}

KINDS = {
    "cruise": ("cruise_control", "Cruise Control"), "lane": ("lane_camera", "Lane Cameras"), "park": ("park_assist", "Parking Assist"), "summon": ("summon", "Summoning"),
}
