"""More axles than two, and steering that turns every wheel: more of partslist.py's parts, as it has them. The shapes are in
tools/models/custom_axles.py, and what the numbers mean is at the top of partslist.py."""

# How far ahead of the back axle and behind it one can go on (com.reiko.cars.custom.AxleRoom), in pixels: a car's whole length, and then some.
PLACED = dict(up=60, down=120)

PARTS = {
    # ---- a third axle, and a fourth: each with its own springs, and with room for two wheels and two brakes ----
    "xaxle_tag": ("Tag Axle", 78, "10 iron, 1 iron_gear", dict(PLACED, carry=.16, drag=.02, rough=.03), "It doesn't drive and it doesn't steer. It just turns up every day and carries its share."),
    "xaxle_lift": ("Lift Axle", 92, "11 iron, 1 iron_gear, 2 slime, 1 redstone", dict(PLACED, lifts=1, carry=.18, drag=.02, rough=.03), "Rides on air bags, and tucks its wheels up when there's nothing to carry. Down for work, up for the way home."),
    "xaxle_steer": ("Self-Steering Axle", 96, "11 iron, 2 iron_gear, 1 slime", dict(PLACED, steers=18, trails=1, carry=.15, drag=.02, rough=.03, turn=.02), "Its wheels follow round behind a corner by themselves, like a shopping cart's, only on purpose."),
    "xaxle_drive": ("Tandem Drive Axle", 128, "14 iron, 3 iron_gear", dict(PLACED, drives=1, carry=.14, drag=.03, rough=.05), "A shaft goes in, a shaft comes out, and two more wheels push."),
    "xaxle_drive_steer": ("Steering Drive Axle", 142, "14 iron, 3 iron_gear, 1 gold_gear", dict(PLACED, drives=1, steers=26, carry=.13, drag=.03, rough=.06, turn=.03), "Pushes and steers at once. Put it behind the front wheels, and four of them turn."),
    "xaxle_beam": ("Walking Beam Axle", 150, "2 iron_block, 3 iron_gear", dict(PLACED, drives=1, carry=.2, drag=.04, rough=.13), "One long beam a side, that rocks. When one wheel climbs a rock, the rest stay where they were."),
    "xaxle_portal": ("Portal Drive Axle", 138, "13 iron, 3 iron_gear, 1 diamond_gear", dict(PLACED, drives=1, steers=24, carry=.1, drag=.04, rough=.17), "Gears in its hubs hold the whole axle up out of the way of the rocks. It steers, too."),
    "xaxle_sport": ("Wishbone Axle", 58, "8 iron, 2 gold_gear", dict(PLACED, drives=1, carry=.04, drag=.02, turn=.02, grip=.05), "For cars that already had too much power for four tires. Now they've six."),
    # ---- steering that does more than turn its front wheels ----
    "steering_crab": ("Crab Steering", 32, "9 iron, 3 gold_gear, 4 redstone", dict(turn=1.12, rears=6, crab=22), "Turns all the wheels the same way, and the car walks off sideways like something on a beach. Or the other way, and it turns round on a plate."),
    "steering_heavy_all": ("All-Wheel Rig Steering", 74, "2 iron_block, 3 gold_gear, 4 redstone", dict(turn=1.12, rears=5, crab=30, rams=1), "A ram for every wheel, and a pump the size of a bucket. For what's too long to go round corners."),
    "steering_corner": ("Corner Modules", 60, "10 iron, 4 copper, 2 gold_gear, 1 diamond_gear, 6 redstone", dict(turn=1.2, rears=7, crab=32, pivots=1), "A motor on top of every wheel turns it as far as it'll go. Drive sideways into a parking spot, or spin on one."),
}

KINDS = {"xaxle": ("extra_axle", "Extra Axles")}
