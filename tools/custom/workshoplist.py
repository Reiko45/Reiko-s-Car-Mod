"""What makes a truck a workshop on wheels, in the same form as partslist.py's (which takes these in with its own). The shapes are in
tools/models/custom_workshop.py, under the same ids.

These stats mean something only here (com.reiko.cars.workshop):

  service  1 for what's on the Parts Bench's Workshop page
  shop     a body the rest goes on: 1 with doors that lift, 2 with shutters that roll up
  crane    how many kilograms a crane lifts                winds    how fast its hook goes up, in blocks a tick
  davit    1 for one that only lifts engines, by hand      (how far it reaches is in com.reiko.cars.workshop.Boom, as its shape is)
  crafts   1 for a bench to make things at                 handy    how much sooner servicing's done near it, as a share
  blows    1 for one with a compressor: how many turns more a wrench gets out of it near by
  welds    1 for one that mends dents and crashes          burns    how many buckets of the truck's own fuel it uses each second it runs
  carries  how many buckets of fuel it brings              lube     1 for one that changes oil and tops up coolant
  glares   how far its lamps light the ground, in blocks   mast     1 for lamps on a pole that goes up
"""
PARTS = {
    # ---- bodies ----
    "rear_service": ("Service Body", 210, "2 iron_block, 12 iron, 4 iron_gear", dict(service=1, shop=1, rows=3, drag=.05, truck=1, bed=22),
                     "Lockers down both sides, with doors that lift out of the way, and a deck for whatever else you bring to a breakdown. Three rows of storage. For trucks."),
    "rear_rollup": ("Roll-Up Service Body", 245, "3 iron_block, 10 iron, 4 iron_gear, 2 chain", dict(service=1, shop=2, rows=4, drag=.05, truck=1, bed=22),
                    "Tread plate and chrome, and shutters that roll up into nothing. Four rows of storage. For trucks."),
    # ---- cranes ----
    "crane_davit": ("Hand-Cranked Hoist", 48, "9 iron, 1 iron_gear, 2 chain", dict(service=1, crane=450, davit=1, winds=.02),
                    "A post, an arm and a handle. It lifts engines, and nothing heavier, and it never has a flat battery."),
    "crane_electric": ("Electric Service Crane", 130, "2 iron_block, 6 iron, 2 iron_gear, 3 chain, 4 redstone", dict(service=1, crane=1900, winds=.03, current=.02),
                       "Take its hook and hang a car on it, or just the engine. It'll lift most cars, as long as the truck's battery lasts."),
    "crane_telescopic": ("Telescopic Crane", 230, "4 iron_block, 3 iron_gear, 2 piston, 4 chain", dict(service=1, crane=3600, winds=.035, current=.03),
                         "Hydraulic, and most of it's folded away inside itself. It lifts trucks, too, and reaches further."),
    "crane_knuckle": ("Knuckle Boom Crane", 310, "6 iron_block, 4 iron_gear, 1 gold_gear, 3 piston, 4 chain", dict(service=1, crane=9000, winds=.04, current=.035),
                      "An arm with an elbow, that folds up on itself. It lifts anything with wheels on it, and quicker."),
    # ---- parts drawers ----
    "partsdrawer_bins": ("Parts Bins", 38, "7 iron, 2 slime, 1 red, 1 blue, 1 yellow", dict(service=1, rows=1, sorts=1),
                         "Twenty-one plastic bins, a color for each sort of thing. A row more storage, and everything in the truck sorts itself."),
    "partsdrawer_cabinet": ("Steel Parts Drawers", 74, "14 iron, 1 paper, 1 black", dict(service=1, rows=2, sorts=1),
                            "Thirty small drawers with thirty paper labels. Two rows more storage."),
    "partsdrawer_chest": ("Mechanic's Tool Chest", 82, "14 iron, 1 iron_gear, 2 red", dict(service=1, rows=2, sorts=1, handy=.15),
                          "Red, with the good spanners in it, so that servicing near the truck takes less time. Two rows more storage."),
    "partsdrawer_wall": ("Wall of Parts", 120, "2 iron_block, 8 iron, 1 iron_gear, 2 glowstone", dict(service=1, rows=4, sorts=1),
                         "Deep drawers, shallow drawers, bins over those and a light along the top. Four rows more storage."),
    # ---- benches ----
    "workbench_fold": ("Fold-Out Workbench", 34, "6 planks, 5 iron, 1 chain", dict(service=1, crafts=1),
                       "Two planks of maple and a vise, that fold down off the tail. It makes whatever a Parts Bench makes, out of the truck's own drawers."),
    "workbench_machinist": ("Machinist's Bench", 78, "1 iron_block, 8 iron, 2 iron_gear, 1 redstone", dict(service=1, crafts=1, handy=.15),
                            "Steel, with a grinder, a drill and a bigger vise. It does all the other one does, and servicing near it takes less time."),
    # ---- air, sparks and power ----
    "shoppower_compressor": ("Air Compressor", 95, "2 iron_block, 3 iron, 2 iron_gear, 1 slime", dict(service=1, blows=1, burns=.002),
                             "Air for the tools: near the truck, every turn of a wrench does two bolts. Right-click it to start it."),
    "shoppower_rotary": ("Rotary Screw Compressor", 140, "3 iron_block, 4 iron_gear, 2 copper, 2 slime", dict(service=1, blows=2, handy=.1, burns=.003),
                         "More air than you've got tools: every turn of a wrench does three bolts, and tires fill at once."),
    "shoppower_welder": ("Welder and Generator", 120, "2 iron_block, 6 copper, 2 redstone, 1 yellow", dict(service=1, welds=1, burns=.002),
                         "Mends dents and crashes by the side of the road, as a Repair Bench would. Sneak and right-click it to start a car that's got a flat battery."),
    "shoppower_combo": ("Three-in-One Power Unit", 185, "4 iron_block, 4 iron_gear, 6 copper, 4 redstone, 1 gold", dict(service=1, blows=2, welds=1, handy=.1, burns=.0035),
                        "Air, sparks and power off one small diesel. It does everything both of the others do."),
    # ---- fuel and oil ----
    "fluids_fuel": ("Fuel Transfer Tank", 64, "10 iron, 1 iron_gear, 2 bucket, 1 red", dict(service=1, carries=24),
                    "Twenty-four buckets of gasoline or diesel, and a pump with a proper nozzle. Right-click it with a bucket or a can, or without one to fill up the nearest car."),
    "fluids_lube": ("Lube Reels", 72, "9 iron, 2 iron_gear, 3 slime", dict(service=1, lube=1),
                    "Five hoses on five reels. Right-click them to change the nearest car's oil and top up its water, with Motor Oil out of the drawers."),
    "fluids_both": ("Fuel and Lube Skid", 88, "14 iron, 2 iron_gear, 1 bucket, 2 slime", dict(service=1, carries=12, lube=1),
                    "Half of each: twelve buckets of fuel, and three reels. Right-click it for fuel, or sneak and right-click it for oil."),
    # ---- lights ----
    "worklight_scene": ("Work Lights", 12, "4 iron, 4 glass, 4 glowstone, 1 redstone", dict(service=1, glares=7, current=.006),
                        "Four floodlights on a bar behind the cab, looking back and to both sides. Right-click them to turn them on."),
    "worklight_mast": ("Light Mast", 36, "8 iron, 4 glass, 6 glowstone, 1 piston", dict(service=1, glares=11, mast=1, current=.008),
                       "Four floodlights on a pole that goes up as high as a house, so there are no shadows to lose a washer in."),
    "worklight_balloon": ("Balloon Light", 28, "5 iron, 4 wool, 5 glowstone, 1 piston", dict(service=1, glares=9, mast=1, current=.006),
                          "A lantern as big as a washtub, up a pole. Soft light, no glare, and moths from the next county."),
    # ---- lettering ----
    "graphics_mechanic": ("Mobile Mechanic Lettering", 1, "1 iron, 1 black, 1 yellow, 1 paper", dict(service=1, letters=5),
                          "MOBILE MECHANIC on both sides, with a spanner, and an antenna to get the calls on."),
}

KINDS = {
    "crane": ("crane", "Cranes"), "partsdrawer": ("parts_drawers", "Parts Drawers"), "workbench": ("workbench", "Workbenches"),
    "shoppower": ("shop_power", "Compressors and Welders"), "fluids": ("fluids", "Fuel and Oil"), "worklight": ("work_light", "Work Lights"),
}
