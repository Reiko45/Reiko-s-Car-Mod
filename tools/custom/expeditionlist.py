"""What a custom car takes on a long trip, in the same form as partslist.py's (which takes these in with its own). The shapes are in
tools/models/custom_expedition.py, under the same ids.

These stats mean something only here (com.reiko.cars.expedition):

  trip     1 for what's on the Parts Bench's Expedition page
  clam     1 for one whose lid is hinged at the front
  tent     how many can sleep in it: it goes on a roof, and folds out         spreads 1 for one that folds out over the car's side
  lengthwise  1 for one that lies along the car: it needs a long roof, or a pickup's bed behind a short one
  breathes how far over the roof an engine breathes from, in pixels (less than 0 is under it)
  clean    how much of the dust it keeps out of the engine, 0 to 1
  cans     how many Jerry Cans a rack holds
  buckets  how many of water a tank holds                                     pumps   1 for one that fills itself from a river, and tops up the radiator
  shower   1 for one with a shower on the end
  drawer   1 for a drawer that slides out over the tailgate
"""
PARTS = {
    # ---- rooftop tents ----
    "roofext_tent": ("Canvas Rooftop Tent", 42, "3 iron, 6 wool, 3 planks", dict(trip=1, tent=1, spreads=1, rows=1, drag=.09), "Folds out over the side of the car, onto its own ladder. Right-click it to pitch it, and again to sleep in it. A row more storage. Dye its canvas."),
    "roofext_hardshell": ("Pop-Up Hard Shell", 68, "12 iron, 4 wool, 2 piston", dict(trip=1, tent=2, lengthwise=1, drag=.05), "Two latches, and it lifts itself. A mattress for two, always made up. Goes on a long roof, or over a pickup's bed."),
    "roofext_wedge": ("Solar Wedge Tent", 61, "10 iron, 4 wool, 2 glass, 2 quartz, 1 piston", dict(trip=1, tent=2, lengthwise=1, clam=1, drag=.02, solar=5), "Opens like a clam, sleeps two, and hardly minds the wind. Its lid's a solar panel. Goes on a long roof, or over a pickup's bed."),
    "roofext_family": ("Family Tent and Annex", 88, "6 iron, 14 wool, 6 planks, 2 string", dict(trip=1, tent=3, spreads=1, lengthwise=1, rows=1, drag=.12), "Sleeps three up top, and there's a room underneath to stand up in out of the rain. A row more storage. Goes on a long roof, or over a pickup's bed."),
    "roofext_tarp": ("Mattress and Tarp", 34, "4 planks, 4 wool, 3 string, 4 stick", dict(trip=1, tent=1, lengthwise=1, drag=.11), "Two pallets, a mattress and a tarp over a rope. Nobody will steal it. Goes on a long roof, or over a pickup's bed."),
    # ---- snorkels ----
    "snorkel_ram": ("Ram-Head Snorkel", 4, "3 iron, 3 slime, 1 black", dict(trip=1, breathes=3.6, clean=.25), "The engine breathes from up at the roof, so a river can come over the hood. Its mouth faces the wind."),
    "snorkel_cyclone": ("Cyclone Snorkel", 5, "4 iron, 2 slime, 3 glass", dict(trip=1, breathes=3.6, clean=.6), "Spins the dust out into a glass bowl before the engine gets any. The one to have in a desert."),
    "snorkel_stainless": ("Stainless Snorkel", 9, "9 iron, 1 quartz", dict(trip=1, breathes=4.4, power=.01), "Four inches of polished pipe with a flap on top. The engine likes it, too."),
    "snorkel_tall": ("Deep-Wading Snorkel", 17, "14 iron, 1 chain, 1 lime", dict(trip=1, breathes=17, clean=.1), "Off something that was driven onto a beach. It's a block taller than the rest, for rivers that come over the roof."),
    "snorkel_drainpipe": ("Drainpipe Snorkel", 6, "1 iron, 2 kelp, 3 brick, 2 planks", dict(trip=1, breathes=0, clean=-.1), "Off the side of a house, with a flower pot on top. It gets as far as the gutter, which is a good deal better than nothing."),
    # ---- racks for cans ----
    "cans_crate": ("Milk Crate Rack", 7, "4 planks, 2 iron, 1 chain", dict(trip=1, cans=1), "A milk crate on a plank on a gate hinge. Room for one Jerry Can."),
    "cans_rear": ("Twin Can Carrier", 19, "8 iron", dict(trip=1, cans=2), "Two Jerry Cans on the back, on an arm that swings out of the way when you open up. Right-click it with a can to hang it there."),
    "cans_spare": ("Spare Wheel Carrier", 41, "10 iron, 1 tire", dict(trip=1, cans=2), "A spare wheel, and room for two Jerry Cans beside it."),
    "cans_four": ("Four-Can Rack", 33, "15 iron", dict(trip=1, cans=4), "Four Jerry Cans abreast, for the sort of trip where nobody's selling any."),
    # ---- water ----
    "water_tank_shower": ("Roof Shower Tube", 8, "4 iron, 1 kelp, 1 copper", dict(trip=1, buckets=6, shower=1), "Six buckets along the edge of the roof, that the sun warms up. Sneak and right-click it for a shower. For cars with a roof."),
    "water_tank_under": ("Under-Floor Tank", 21, "9 iron, 1 bucket, 1 copper", dict(trip=1, buckets=12), "Twelve buckets under the floor, where they take up no room at all. For trucks and vans."),
    "water_tank_bladder": ("Water Bladder", 5, "4 kelp, 2 slime, 1 string", dict(trip=1, buckets=16), "Sixteen buckets in a soft blue bag, strapped up behind the seats. For wagons, vans, and pickups' beds."),
    "water_tank_steel": ("Steel Tank and Pump", 58, "16 iron, 1 iron_gear, 2 redstone, 1 copper", dict(trip=1, buckets=24, pumps=1), "Twenty-four buckets. Park it in a river and it fills itself, and it keeps the radiator topped up. For wagons, vans, and pickups' beds."),
    # ---- drawer kitchens ----
    "drawers_chuck": ("Chuck Box", 46, "12 planks, 1 iron, 1 campfire, 1 blue", dict(trip=1, drawer=1, burners=1, rows=1), "Oak, brass knobs, and a coffee pot on one ring. The front lets down for a table. A row of storage."),
    "drawers_slide": ("Slide-Out Camp Kitchen", 58, "14 iron, 1 furnace, 1 bucket", dict(trip=1, drawer=1, burners=2, tap=1, rows=1), "Two rings, a board and a sink that slide out over the tailgate, with a lid to keep the wind off. A row of storage."),
    "drawers_chef": ("Chef's Drawer", 84, "20 iron, 2 furnace, 3 copper, 1 quartz", dict(trip=1, drawer=1, burners=3, cook=1.4, tap=1, rows=1), "Stainless all over, three rings, and a tool for everything on hooks in the lid. Cooks nearly half as fast again. A row of storage."),
    "drawers_fridge": ("Fridge Slide", 62, "14 iron, 2 ice, 1 redstone, 2 planks", dict(trip=1, drawer=1, rows=3), "Runs off the car, and cold enough for ice cream. Three rows of storage in it and the larder beside it."),
    "drawers_tools": ("Tool Drawers", 74, "16 iron, 4 planks, 1 bench, 1 red", dict(trip=1, drawer=1, crafts=1, rows=2), "Spanners in their roll, a vise, and a bench to craft at. Two rows of storage."),
}

KINDS = {"snorkel": ("snorkel", "Snorkels"), "cans": ("can_rack", "Can Racks"), "water_tank": ("water_tank", "Water Tanks"), "drawers": ("drawers", "Drawer Kitchens")}
