"""What keeps a custom car from being stolen, and the screen on its dash, in the same form as partslist.py's (which takes these in with its
own). The shapes are in tools/models/custom_security.py, under the same ids.

These stats mean something only here (com.reiko.cars.security and com.reiko.cars.dash):

  alarm        which alarm: 1 a siren of its own, 2 one that pages you, 3 one that talks to people first
  immobilizer  which: 1 a hidden switch, 2 a chip in the key, 3 a tracker that can cut the engine
  starts       how far off, in blocks, a key starts the engine      minutes   how long it's left running
  pins         how many pins there are in its locks (5 in an ordinary one)
  screen       which screen: 1 one on a clip, 2 one in the dash, 3 a tall one
  socket       1 for what plugs into the lighter, and needs no wiring
  records      1 for a dashcam that looks ahead, 2 for one that looks behind it as well
"""

PARTS = {
    # ---- alarms ----
    "alarm_siren": ("Six-Tone Alarm", 2, "3 iron, 2 copper, 3 redstone", dict(alarm=1), "Whoops, yelps and wails, one after another, for as long as anybody can stand it. Arms itself when you lock the car."),
    "alarm_pager": ("Two-Way Alarm", 2, "3 iron, 3 copper, 4 redstone, 1 quartz", dict(alarm=2), "Feels it when the car's lifted or towed, and pages your key wherever you are."),
    "alarm_talking": ("Talking Alarm", 3, "3 iron, 3 copper, 5 redstone, 1 gold, 1 amethyst", dict(alarm=3), "Asks whoever's hanging about to step away from the car. It only asks once. Pages you too."),
    # ---- immobilizers ----
    "immobilizer_switch": ("Hidden Kill Switch", 1, "2 iron, 1 copper, 1 redstone", dict(immobilizer=1), "Cuts the spark until it's found. You choose where it's hidden, from your key."),
    "immobilizer_chip": ("Chip Key Immobilizer", 1, "2 iron, 2 copper, 3 redstone, 1 quartz", dict(immobilizer=2), "Only starts for a key it knows. Two more wires in the column for a thief to work out."),
    "immobilizer_tracker": ("Tracker and Engine Cut-Off", 2, "3 iron, 3 copper, 4 redstone, 1 gold, 1 compass", dict(immobilizer=3), "Tells you when it's driven without its key, and lets you turn the engine off from wherever you are."),
    # ---- remote start ----
    "remote_start": ("Remote Start", 1, "2 iron, 2 copper, 3 redstone", dict(starts=48, minutes=4), "Starts the engine from your key, 48 blocks off, so the heater's had time to work. Runs for four minutes."),
    "remote_start_long": ("Long-Range Remote Start", 2, "3 iron, 3 copper, 4 redstone, 1 gold, 1 quartz", dict(starts=160, minutes=10), "The same from 160 blocks, for ten minutes, with an antenna to match."),
    # ---- locks ----
    "locks_deadbolt": ("Deadbolt Door Locks", 6, "6 iron, 2 iron_gear, 1 gold", dict(pins=7), "Seven pins instead of five, and two of them lie about it."),
    # ---- screens ----
    "screen_clip": ("Clip-On Screen", 1, "2 iron, 1 glass, 3 redstone, 1 slime", dict(screen=1, socket=1), "Map, phone, music and dashcam, on a clip. It plugs into the lighter, so there's nothing to wire."),
    "screen_touch": ("Dash Touchscreen", 2, "3 iron, 2 copper, 1 glass, 4 redstone, 1 quartz", dict(screen=2, amps=3), "Where the old radio was, and a good deal bigger. Wire it to the ignition."),
    "screen_tower": ("Tower Screen", 4, "4 iron, 3 copper, 2 glass, 5 redstone, 2 quartz, 1 gold", dict(screen=3, amps=5), "As tall as the dash, and then some. Twice the map, and no room left for gauges on top."),
    # ---- dashcams ----
    "dashcam_front": ("Dashcam", 1, "1 iron, 1 copper, 1 glass, 2 redstone", dict(records=1, socket=1), "Keeps the last half minute of what's ahead, and saves it when you crash. Plugs into the lighter."),
    "dashcam_dual": ("Two-Way Dashcam", 1, "2 iron, 2 copper, 2 glass, 3 redstone", dict(records=2, amps=2), "One eye on the road and one on the cabin. Parked, it sees who's been at the doors, from any side."),
}

KINDS = {
    "alarm": ("alarm", "Alarms"), "immobilizer": ("immobilizer", "Immobilizers"), "remote": ("remote_start", "Remote Start"), "locks": ("door_locks", "Door Locks"),
    "screen": ("dash_screen", "Dash Screens"), "dashcam": ("dashcam", "Dashcams"),
}
