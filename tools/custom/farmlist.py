"""Custom tractors, combine harvesters, and what they pull and carry, in the same form as partslist.py's (which takes these in with its
own). The shapes are in tools/models/farm_*.py, under the same ids. Everything here goes on a tractor, a combine or a farm implement and on
nothing else; and engines, gearboxes, radiators, steering wheels and the like go on tractors as they do on cars.

What the numbers mean here (com.reiko.cars.farm), besides what they mean on a car:

  bite     how well a tire holds on in a plowed field, 0 to 1       packs    how hard it packs the ground: over 1, it leaves ruts in a crop
  weight   what a part is there for the weight of                   four     1 for a drive that turns the front wheels too
  arms     1 for a hitch that lifts what's on it, 2 for one that does it without anybody getting down
  ahead    what's in front: 1 a snow blade, 2 a snow blower, 3 a loader
  header   what a combine cuts: 1 grain, 2 tall stalks in rows, 3 vines and their fruit        span     how many blocks wide something works
  cuts     how many blocks wide a mowing deck is     stripes  1 if it rolls the grass over      mulch    1 if it leaves nothing behind
  holds    how many stacks it holds                  thresh   how much of a crop a thresher saves, and `greedy` the power it takes a block
  pours    how many items a tick an auger unloads, and `out` how many blocks to the left
  chops    1 if a combine leaves no straw            hubs     how much more a back axle pulls
  steers   1 for what holds a tractor to its row by itself
  tool     what an implement does: 1 plow, 2 disc, 3 till, 4 drill seed, 5 plant in rows, 6 mow, 7 rake, 8 grade, 9 drive posts,
           10 square bales, 11 round bales, 12 spread, 13 spray, 14 pick bales up
  draft    the horsepower it takes for every block of its width      shaft    1 if it's turned by the tractor, or for what turns it
  pins     1 for what a three-point hitch lifts, 2 for a tongue      sows     how many stacks of seed a hopper holds
  firms    1 for a roller that leaves a seedbed fine: what's sown there comes up a stage ahead; 2 for one that smooths swaths of grass too
"""

FRAMES = {
    "garden_tractor_frame": ("Garden Tractor Frame", 130, "8 iron, 2 iron_gear", "Small enough for a gate and strong enough for a lawn. A deck goes under it, and a blade or a blower in front."),
    "row_crop_frame": ("Row-Crop Tractor Frame", 620, "2 iron_block, 6 iron, 4 iron_gear", "Tall and narrow, to go down a row with the corn on either side. Its front wheels can stand together or apart."),
    "utility_tractor_frame": ("Utility Tractor Frame", 760, "2 iron_block, 12 iron, 4 iron_gear", "The one that does everything: plows on Monday, hay on Friday and a loader in between."),
    "field_tractor_frame": ("Field Tractor Frame", 1500, "5 iron_block, 8 iron_gear", "As big as they come, with room for the biggest engines, to pull the widest tools there are."),
    "combine_frame": ("Combine Harvester Frame", 3200, "9 iron_block, 12 iron_gear", "A factory on wheels. It drives with its front wheels, steers with its back ones, and eats a field five blocks at a time."),
}

IMPLEMENTS = {
    "three_point_bar_frame": ("Three-Point Toolbar", 160, "10 iron", "Three blocks of bar that a tractor's three-point hitch picks up and carries. Any field tool bolts under it."),
    "drawn_bar_frame": ("Drawn Toolbar", 420, "2 iron_block, 6 iron, 1 piston", "Five blocks wide, on wheels of its own, or nine with folding wings. Any drawbar pulls it. For big tractors."),
    "field_chassis_frame": ("Field Machine Chassis", 380, "2 iron_block, 8 iron", "Two wheels and a bed, for the machines that are too big for a bar: balers, spreaders, sprayers and a bale wagon."),
}

CAR_NAMES = {
    "garden_tractor_frame": "Custom Garden Tractor", "row_crop_frame": "Custom Row-Crop Tractor", "utility_tractor_frame": "Custom Utility Tractor", "field_tractor_frame": "Custom Field Tractor",
    "combine_frame": "Custom Combine Harvester", "three_point_bar_frame": "Custom Three-Point Tool", "drawn_bar_frame": "Custom Drawn Tool", "field_chassis_frame": "Custom Field Machine",
}

PARTS = {
    # ---- engines of their own (cars' go in tractors too) ----
    "farm_engine_twin": ("Garden Twin Engine", 38, "6 iron, 2 iron_gear, 2 redstone", dict(hp=26, size=1, burn=.4, heat=.7, air=1, redline=.74, rpm=3600, litres=.7, cylinders=2), "Two cylinders and a fan. It starts on the third pull, or the fourth."),
    "farm_engine_popper": ("Two-Cylinder Popper Engine", 340, "4 iron_block, 4 iron_gear, 2 redstone, 2 piston", dict(hp=58, size=3, burn=.55, heat=.7, redline=.3, rpm=1300, litres=5.8, cylinders=2, carry=.2), "Two pistons the size of buckets, one bang at a time. You can count them from the house."),
    # ---- axles, and what turns them ----
    "farm_axle_wide": ("Wide Front Axle", 70, "7 iron", dict(), "A beam on a pin in the middle, so all four wheels stay on the ground."),
    "farm_axle_tight": ("Tricycle Front End", 46, "5 iron, 1 iron_gear", dict(turn=.22, tricky=1), "Two small wheels side by side under the nose. It turns on the spot. For row-crop tractors."),
    "farm_axle_drive": ("Driven Front Axle", 160, "1 iron_block, 4 iron_gear", dict(drives=1), "Gears in its hubs, for tractors that pull with all four wheels. It needs a four-wheel drive to turn it."),
    "farm_axle_sprung": ("Suspended Front Axle", 190, "1 iron_block, 4 iron_gear, 2 slime, 1 piston", dict(drives=1, rough=.1), "Driven, and on rams that swallow the furrows. Faster over rough ground."),
    "farm_axle_combine": ("Combine Drive Axle", 420, "3 iron_block, 4 iron_gear", dict(), "The big wheels in front do the work here."),
    "farm_final_plain": ("Straight Rear Axle", 210, "2 iron_block, 2 iron_gear", dict(), "Cast iron from wheel to wheel. Nothing in it to go wrong."),
    "farm_final_portal": ("High-Clearance Rear Axle", 260, "2 iron_block, 4 iron_gear", dict(stands=1), "Drop boxes at the wheels hold it up over what's growing: it never tramples a crop."),
    "farm_final_planetary": ("Planetary Rear Axle", 330, "3 iron_block, 6 iron_gear, 1 gold_gear", dict(hubs=.12), "Gears in the hubs, for all the pull there is."),
    "farm_final_combine": ("Steering Rear Axle", 230, "2 iron_block, 1 iron_gear", dict(), "It follows along behind, and does the steering."),
    "farm_steer_drag": ("Drag-Link Steering", 16, "5 iron, 1 iron_gear", dict(turn=.9), "A box, two rods and your own arms."),
    "farm_steer_ram": ("Hydraulic Steering", 28, "5 iron, 1 piston, 1 iron_gear", dict(turn=1.12), "One finger turns five tons."),
    "farm_brake_band": ("Band Brake", 11, "3 iron", dict(brake=.6), "A strap round a drum. You stand on it."),
    "farm_brake_wet": ("Oil-Bath Brake", 18, "4 iron, 1 iron_gear, 1 slime", dict(brake=1.05, wet=.03), "Discs in oil that never get muddy."),
    "farm_drive_two": ("Rear-Wheel Drive Housing", 90, "8 iron, 3 iron_gear", dict(traction=.72, loss=.08, rough=.2), "The big wheels do the pulling, the little ones do the pointing."),
    "farm_drive_four": ("Front-Wheel Assist", 150, "1 iron_block, 6 iron, 6 iron_gear", dict(traction=.95, loss=.1, rough=.35, snow=.14, four=1), "A shaft to the front axle too. A third more pull in soft ground, with an axle that can take it."),
    "farm_gearbox_crash": ("Eight-Speed Crash Box", 120, "1 iron_block, 5 iron_gear", dict(rating=130, gears=.42, pull=1.5, ratios=4, carry=.2), "Two levers, eight gears, and a grinding noise between them."),
    "farm_gearbox_powershift": ("Powershift Gearbox", 210, "2 iron_block, 6 iron_gear, 2 gold_gear, 3 redstone", dict(rating=700, gears=.74, pull=1.45, ratios=16, carry=.3, burn=.92), "Sixteen speeds, and it changes them itself without letting go. The fastest a tractor goes on the road."),
    "farm_gearbox_hydro": ("Hydrostatic Drive", 90, "10 iron, 3 iron_gear, 1 gold_gear, 1 piston", dict(rating=260, gears=.5, pull=1.35, ratios=1, carry=.15, creeps=1), "No gears at all: it goes as fast as your foot says, and never stalls in heavy going."),
    "farm_diff_open": ("Tractor Differential", 60, "8 iron, 3 iron_gear", dict(up=5, down=5), "In a housing big enough to sit on."),
    "farm_diff_lock": ("Pedal-Locked Differential", 70, "8 iron, 4 iron_gear, 1 gold_gear", dict(up=5, down=5, traction=.08, bites=.12), "Stand on the pedal and both wheels pull, however wet it is."),
    # ---- fuel and smoke ----
    "farm_tank_dash": ("Under-Hood Tank", 12, "5 iron, 1 bucket", dict(tank=5), "Five buckets, up where it runs down to the engine by itself."),
    "farm_tank_saddle": ("Side Tanks", 34, "10 iron, 2 bucket", dict(tank=14), "Fourteen buckets, half of them each side. Sunrise to sunset."),
    "farm_tank_barrel": ("Oil Drum Tank", 20, "3 iron, 1 bucket", dict(tank=9), "Nine buckets in a blue drum, strapped on top. Nobody'll steal it."),
    "farm_exhaust_stack": ("Straight Stack", 9, "4 iron", dict(power=.03, loud=1.5, bare=1.6, free=.7, pipe=1.2, deep=.4, rasp=.1), "Up through the hood, with a flap on top that dances."),
    "farm_exhaust_can": ("Muffled Stack", 15, "6 iron", dict(loud=1.0, bare=1.5, free=.35, pipe=1.6, deep=.35), "A can halfway up it, for the neighbors' sake."),
    "farm_exhaust_chrome": ("Chrome Corner Stack", 14, "6 iron, 1 quartz", dict(power=.02, loud=1.25, bare=1.6, free=.5, pipe=1.8, deep=.35), "Beside the cab, in a drilled heat shield, out of the way of what you're looking at."),
    "farm_exhaust_pulling": ("Pulling Stack", 11, "5 iron, 1 gold", dict(power=.06, loud=1.9, bare=1.9, free=1, pipe=.8, deep=.3, rasp=.3, puff=1), "Straight up from the middle of the hood, as wide as a dinner plate. For showing off."),
    "farm_exhaust_low": ("Underslung Exhaust", 10, "4 iron", dict(loud=.95, bare=1.5, free=.2, pipe=2.0, deep=.3), "Underneath and out of the side. Quiet, and it fits in a barn."),
    # ---- body ----
    "farm_nose_vintage": ("Slatted Nose", 24, "6 iron", dict(), "Tall and round-shouldered, with a chrome strip."),
    "farm_nose_square": ("Square Nose", 24, "6 iron", dict(), "Upright bars in a square frame."),
    "farm_nose_modern": ("Raked Nose", 22, "5 iron, 2 bars", dict(drag=-.02), "Black mesh between two sharp cheeks."),
    "farm_nose_open": ("Bar Guard Nose", 12, "4 bars, 2 iron", dict(cool=.05), "No nose at all. Some welded bar, and a good look at the radiator."),
    "farm_hood_vintage": ("Rounded Hood", 20, "5 iron", dict(), "One long curve, with a radiator cap on the end."),
    "farm_hood_square": ("Square Hood", 20, "5 iron, 1 white", dict(), "Flat on top, with a stripe and a name on it."),
    "farm_hood_modern": ("Sloped Hood", 18, "5 iron", dict(), "Swept down in front, so you can see the row."),
    "farm_hood_louvered": ("Louvered Hood", 18, "5 iron, 1 leather", dict(cool=.06), "Vents all down it, and leather straps to hold it."),
    "farm_sides_panels": ("Side Panels", 20, "5 iron", dict(armor=.04), "Closes in the engine. On a combine, doors over all its belts."),
    "farm_sides_screen": ("Side Screens", 14, "4 bars, 1 iron", dict(cool=.05), "Mesh in a frame: the chaff stays out and the air gets in."),
    "farm_lamps_round": ("Pot Headlamps", 6, "2 iron, 2 glass, 1 glowstone", dict(), "Two on stalks, out where a gatepost can find them."),
    "farm_lamps_grille": ("Nose Headlamps", 6, "2 iron, 2 glass, 1 glowstone", dict(), "Square ones, set in the nose."),
    "farm_lamps_led": ("Slanted LED Lamps", 4, "1 iron, 2 glass, 4 quartz, 1 redstone", dict(), "Cold, sharp and very bright."),
    "farm_fenders_shell": ("Clamshell Fenders", 36, "8 iron", dict(), "Round ones, right over the tire."),
    "farm_fenders_flat": ("Flat-Top Fenders", 40, "9 iron", dict(), "Flat enough to sit on, or put your lunch on."),
    "farm_fenders_full": ("Wide Fenders", 44, "8 iron, 1 black", dict(), "Wide enough for a pair of tires each side, with thin ones over the front wheels."),
    "farm_roof_canopy": ("Tin Canopy", 48, "10 iron", dict(drag=.04, perch=2), "Shade and rain cover, on two posts."),
    "farm_roof_umbrella": ("Tractor Umbrella", 6, "4 wool, 1 stick, 1 iron", dict(drag=.03), "Off the beach, by way of a hose clamp."),
    "farm_roof_rollbar": ("Folding Roll Bar", 40, "7 iron", dict(armor=.15, perch=1), "Two posts and a bar that you'll be glad of once."),
    "farm_roof_cab": ("Square Cab", 160, "14 iron, 4 glass", dict(drag=.05, armor=.12, cab=1, perch=2), "Four posts and glass all round. Give it a windshield and doors, and it's warm and dry."),
    "farm_roof_cab_round": ("Panorama Cab", 170, "12 iron, 6 glass, 2 quartz, 1 redstone", dict(drag=.03, armor=.12, cab=1, perch=2), "Thin black posts, a rounded roof, and lamps let into the front of it."),
    "farm_glass_cab": ("Cab Windshield", 26, "1 iron, 4 glass", dict(), "One pane, with a wiper on it."),
    "farm_glass_screen": ("Bug Screen", 9, "1 iron, 2 glass", dict(), "A pane in a tin frame. It needs no cab, and keeps the flies out of your teeth."),
    "farm_door_glass": ("Glass Cab Door", 18, "1 iron, 3 glass", dict(swing=4), "All glass, so you can see the wheel and the row."),
    "farm_door_half": ("Half Door", 14, "3 iron", dict(swing=4), "Tin up to your elbow, and weather above that."),
    "farm_seat_pan": ("Steel Pan Seat", 9, "3 iron", dict(), "Stamped to fit somebody, on one leaf spring."),
    "farm_seat_spring": ("Spring Seat", 22, "2 iron, 3 wool, 1 slime", dict(), "Padded, with a low back and a coil under it."),
    "farm_seat_air": ("Air-Ride Seat", 38, "4 iron, 4 wool, 1 slime, 1 redstone", dict(), "On a bag of air, with a stick on its arm to work the hydraulics."),
    "farm_dash_vintage": ("Brass Clocks", 6, "2 iron, 1 glass, 1 gold", dict(), "Three dials with brass rims, and a key that's always in it."),
    "farm_dash_modern": ("Field Monitor", 8, "2 iron, 2 glass, 3 redstone, 1 quartz", dict(watch=1), "Figures and bars, and a screen by your right hand that shows what's been done and what's still to do."),
    "farm_mirrors_round": ("Round Tractor Mirrors", 4, "2 iron, 1 glass", dict(), "On chrome stalks."),
    "farm_mirrors_long": ("Tall Tractor Mirrors", 7, "3 iron, 2 glass", dict(), "Wide enough to see round a load of hay."),
    "farm_tail_lamps": ("Fender Lamps", 3, "1 iron, 1 glass, 1 redstone, 1 red", dict(), "Red and amber, on the back of each fender."),
    "farm_tail_triangle": ("Slow-Vehicle Triangle", 4, "2 iron, 1 glass, 1 redstone, 1 red", dict(), "Lamps on stalks, and the orange triangle that says: go round me."),
    # ---- weights and wheels ----
    "farm_weights_suitcase": ("Suitcase Weights", 380, "4 iron_block", dict(weight=1), "Eight iron cases on a bar, to keep the nose down with a plow behind."),
    "farm_weights_block": ("Concrete Weight", 300, "24 cobble, 2 iron", dict(weight=1), "Cast in a feed trough. It weighs the same."),
    "farm_bumper_bull": ("Tractor Bull Bar", 60, "8 iron", dict(armor=.1), "Bent tube, in case of cows."),
    "farm_rim_spoke": ("Iron Spoke Wheel", 60, "5 iron", dict(), "Two rows of flat spokes from a hub like a bucket."),
    "farm_rim_disc": ("Pressed Tractor Wheel", 70, "6 iron", dict(), "Dished steel, with eight big nuts."),
    "farm_rim_cast": ("Cast Iron Wheel", 190, "2 iron_block", dict(weight=1), "Thick as a manhole cover. It does the work of a rack of weights."),
    "farm_rim_dual": ("Dual Wheel", 150, "12 iron, 1 iron_gear", dict(twin=1, bite=.12), "Two on each side, clamped together, with a tire on each. More grip and lighter on the soil, and it wants a wide gate."),
    "farm_tire_lug": ("Lugged Tractor Tire", 48, "3 tire", dict(grip=.82, wet=.05, snow=.12, rough=.25, mud=1.0, sand=.8, rock=.4, patch=1.2, bite=.85, packs=1.0), "Chevrons as deep as your hand. What everybody means by a tractor tire."),
    "farm_tire_rib": ("Ribbed Front Tire", 26, "2 tire", dict(grip=.84, rough=.16, mud=.6, sand=.6, patch=1.0, bite=.4, packs=1.0), "Three ribs round it, so the front goes where it's pointed."),
    "farm_tire_turf": ("Turf Tire", 22, "2 tire", dict(grip=.92, wet=.02, rough=.12, mud=.5, sand=.7, patch=1.2, bite=.45, packs=.4), "Low, close blocks that leave a lawn the way they found it."),
    "farm_tire_deep": ("Rice Tire", 60, "3 tire, 1 slime", dict(grip=.72, wet=.09, snow=.14, rough=.25, mud=1.2, sand=.85, rock=.35, patch=1.2, bite=1.0, packs=1.2), "Bars so tall it paddles. The best there is in the wet, and rough on the road."),
    "farm_tire_wide": ("Flotation Tire", 70, "4 tire", dict(grip=.86, wet=.05, snow=.14, rough=.25, mud=1.1, sand=1.1, rock=.3, patch=1.5, bite=.9, packs=.5), "Half as wide again and soft as a cushion: it floats over what the others sink into."),
    "farm_tire_steel": ("Cleated Steel Wheel", 90, "8 iron, 1 iron_gear", dict(grip=.5, snow=.2, rough=.2, mud=.9, sand=.6, rock=.2, patch=.8, bite=.95, packs=1.6, clank=1), "Iron, with cleats bolted across. It was here before rubber, and it never goes flat."),
    # ---- on the roof ----
    "farm_beacon": ("Orange Beacon", 3, "1 iron, 1 glass, 1 yellow, 1 redstone", dict(amber=1, current=.005), "So nobody drives into you on the way home."),
    "farm_worklights": ("Field Lights", 12, "3 iron, 4 glass, 2 glowstone, 1 redstone", dict(current=.012, beam=28, perch=2), "Six in front and two behind, for when there's rain tomorrow."),
    "farm_guidance": ("Auto-Steer Globe", 5, "2 iron, 1 glass, 4 redstone, 1 compass, 1 pearl", dict(steers=1, current=.004), "It knows where it is to the inch. Put a tool down and it holds the tractor dead straight, row beside row."),
    # ---- hitches ----
    "farm_hitch_drawbar": ("Drawbar", 24, "5 iron", dict(), "A bar, a hole and a pin. It pulls anything on wheels."),
    "farm_hitch_three_point": ("Three-Point Hitch", 85, "10 iron, 1 piston", dict(arms=1), "Two arms and a top link that pick a tool up and carry it, and a drawbar under them."),
    "farm_hitch_quick": ("Quick Hitch", 110, "14 iron, 1 piston, 1 iron_gear", dict(arms=2), "A frame of three hooks: it takes tools from further off, and lifts twice as fast."),
    # ---- in front ----
    "farm_blade": ("Front Blade", 120, "12 iron, 1 piston", dict(ahead=1, span=3, clear=3, throw=2, deep=.6), "Clears a path three blocks wide, and piles the snow to one side."),
    "farm_blower": ("Snow Blower", 170, "10 iron, 4 iron_gear, 1 red", dict(ahead=2, span=3, clear=3, throw=6, deep=.9), "An auger that eats a drift, and a chute that throws it over the hedge, six blocks off."),
    "farm_loader": ("Front Loader", 260, "1 iron_block, 10 iron, 3 piston", dict(ahead=3, span=2), "A bucket that digs, carries and tips, and two spears for picking up bales."),
    "farm_deck_side": ("Side-Discharge Deck", 70, "8 iron, 2 iron_gear", dict(cuts=3), "Two blades and a chute. Three blocks at a pass."),
    "farm_deck_stripe": ("Striping Deck", 95, "10 iron, 3 iron_gear", dict(cuts=3, stripes=1), "Three blades and a roller that lays the grass over, light one way and dark the other."),
    "farm_deck_mulch": ("Mulching Deck", 85, "10 iron, 2 iron_gear, 1 gold_gear", dict(cuts=3, mulch=1), "What goes in comes out too small to rake. There's nothing to pick up after it."),
    "farm_bagger_twin": ("Twin Bagger", 22, "3 iron, 4 wool", dict(holds=9), "Two cloth bags on a fat hose. Nine stacks of clippings."),
    "farm_bagger_hopper": ("Tipping Hopper", 60, "9 iron, 1 piston", dict(holds=18, tips=1), "A steel bin behind the seat. Eighteen stacks, and it tips itself out."),
    # ---- a combine's ----
    "farm_header_grain": ("Grain Header", 460, "3 iron_block, 6 iron_gear, 2 yellow", dict(header=1, span=5), "A knife along the ground and a reel over it: wheat, carrots, potatoes, beets, and whatever else stands in a field. Five blocks."),
    "farm_header_corn": ("Row Header", 540, "4 iron_block, 8 iron_gear", dict(header=2, span=5), "Snouts that take a row each: sugar cane, bamboo and every tall crop, cut so that they grow again."),
    "farm_header_vine": ("Melon Header", 420, "3 iron_block, 4 iron_gear, 2 slime", dict(header=3, span=5), "Soft paddles that roll pumpkins and melons in and leave the vine to grow another."),
    "farm_thresher_drum": ("Threshing Drum", 380, "3 iron_block, 4 iron_gear", dict(thresh=1.0, greedy=16), "Rasp bars and straw walkers. Good straw comes out of the back."),
    "farm_thresher_rotor": ("Threshing Rotor", 430, "3 iron_block, 6 iron_gear, 2 gold_gear", dict(thresh=1.2, greedy=24), "One long screw does it all, and saves a fifth more grain. It's harder on the straw, and on the engine."),
    "farm_bin_standard": ("Grain Tank", 120, "12 iron", dict(holds=36), "Thirty-six stacks."),
    "farm_bin_tall": ("Extended Grain Tank", 160, "14 iron, 2 black", dict(holds=54), "Boards that lean out over the top. Fifty-four stacks."),
    "farm_auger_short": ("Unloading Auger", 90, "9 iron, 2 iron_gear", dict(pours=16, out=3), "Swings out over a trailer or a chest and empties the tank into it."),
    "farm_auger_long": ("Long Unloading Auger", 130, "12 iron, 4 iron_gear", dict(pours=32, out=4), "Longer and twice as fast. You can empty it as you go, with somebody alongside."),
    "farm_straw_chute": ("Straw Chute", 30, "5 iron", dict(), "Lets the straw fall in a row, for the baler."),
    "farm_straw_chopper": ("Straw Chopper", 90, "8 iron, 2 iron_gear", dict(chops=1), "Chews the straw small and throws it wide, and the ground's the better for it."),
    # ---- implements: what they hitch by and roll on ----
    "farm_imp_links": ("Three-Point Pins", 14, "4 iron", dict(pins=1), "Two pins and a top link hole, for a tractor's arms."),
    "farm_imp_clevis": ("Clevis Tongue", 60, "8 iron", dict(pins=2), "For tools that are only pulled."),
    "farm_imp_shaft": ("Tongue and Drive Shaft", 85, "10 iron, 2 iron_gear, 1 yellow", dict(pins=2, shaft=1), "The same, with a shaft along it that turns what's behind. Mowers, balers and spreaders need it."),
    "farm_imp_jack": ("Farm Jack Stand", 12, "3 iron, 1 iron_gear", dict(), "A foot to stand on when there's no tractor."),
    "farm_imp_axle": ("Implement Axle", 70, "8 iron", dict(), "Plain and strong, and too far apart to tread on a row."),
    "farm_imp_wings": ("Folding Wings", 340, "2 iron_block, 2 piston, 2 iron_gear", dict(span=4), "Two more blocks of bar each side: nine in all. They fold up when it's lifted, to get through a gate."),
    "farm_imp_lights": ("Implement Lights", 5, "2 iron, 1 glass, 1 redstone, 1 red", dict(), "Lamps and a triangle, for the road home."),
    # ---- implements: what they do ----
    "farm_tool_moldboard": ("Moldboard Plow", 180, "1 iron_block, 8 iron", dict(tool=1, draft=26), "Turns the ground right over: grass, dirt, anything soft becomes farmland, and now and then something old comes up. It takes the most pull of anything."),
    "farm_tool_disc": ("Disc Harrow", 150, "1 iron_block, 4 iron, 1 iron_gear", dict(tool=2, draft=13), "Dished blades that slice bare ground into a seedbed, quickly. Grass takes them two passes."),
    "farm_tool_tiller": ("Rotary Tiller", 170, "12 iron, 4 iron_gear", dict(tool=3, draft=20, shaft=1), "Bent knives on a shaft: rough grass to fine soil in one go. Slow and thorough."),
    "farm_tool_drill": ("Grain Drill", 160, "12 iron, 2 iron_gear, 1 slime", dict(tool=4, draft=9), "Opens a slot every few inches and drops seed down each. It sows every block of its width, out of a seed hopper."),
    "farm_tool_planter": ("Row Planter", 190, "14 iron, 3 iron_gear, 2 yellow", dict(tool=5, draft=9), "One unit to a row, and the hopper's first three slots are their boxes, left to right: three crops side by side, or stems with a gap for the melons. The rest are spare."),
    "farm_tool_mower": ("Disc Mower", 150, "10 iron, 4 iron_gear, 1 wool", dict(tool=6, draft=12, shaft=1), "Whatever stands there lies down, in a swath to dry."),
    "farm_tool_rake": ("Wheel Rake", 90, "8 iron, 2 yellow", dict(tool=7, draft=4), "Wheels of wire that roll it all into one row, and turn it over to dry."),
    "farm_tool_box": ("Box Blade", 170, "1 iron_block, 6 iron", dict(tool=8, draft=16), "Teeth to loosen it, a blade to carry it. It levels ground, and leaves a path behind it."),
    "farm_tool_post": ("Post Driver", 160, "10 iron, 1 iron_block, 1 iron_gear", dict(tool=9, draft=5), "Drives a fence behind you as fast as you can pull it, out of its hopper or your pockets."),
    "farm_tool_baler_square": ("Square Baler", 420, "3 iron_block, 6 iron_gear, 2 piston, 4 string", dict(tool=10, draft=16, shaft=1), "Combs up a swath, packs it, ties it twice and drops a brick of hay behind you."),
    "farm_tool_baler_round": ("Round Baler", 480, "3 iron_block, 8 iron_gear, 1 piston, 4 string", dict(tool=11, draft=20, shaft=1), "Rolls up four bales' worth like a carpet, opens like a clam and lets it go."),
    "farm_tool_spreader": ("Fertilizer Spreader", 180, "12 iron, 2 iron_gear, 1 white", dict(tool=12, draft=5, shaft=1), "A hopper and a spinning plate: bone meal, nine blocks wide."),
    "farm_tool_sprayer": ("Field Sprayer", 210, "10 iron, 4 bucket, 2 iron_gear, 1 white", dict(tool=13, draft=5, shaft=1), "A tank and two long arms. Water for a dry field, nine blocks wide, and it puts out a grass fire."),
    "farm_tool_wagon": ("Bale Wagon", 190, "8 iron, 12 planks, 1 iron_gear", dict(tool=14, draft=3), "Scoops bales up as you go by, stacks them, and sets the stack down where you want it."),
    "farm_hopper_box": ("Seed Hopper", 40, "8 iron, 1 black", dict(sows=9), "A long box over the bar, with a lid. Nine stacks of seed."),
    "farm_hopper_tubs": ("Air-Seeder Tubs", 60, "6 iron, 4 glass, 1 white, 1 iron_gear", dict(sows=27), "Two plastic tubs as tall as you are. Twenty-seven stacks."),
    "farm_roller_cage": ("Cage Roller", 90, "10 bars, 2 iron", dict(firms=1, draft=2), "Breaks what the rest left. What's sown behind it comes up a stage ahead."),
    "farm_roller_chain": ("Spike Harrow", 60, "8 iron, 2 chain", dict(firms=2, draft=2), "Rakes it all smooth, and takes the stones and tufts off with it."),
}

KINDS = {
    # what an id starts with after "farm_": (its kind, what a page of them is called)
    "engine": ("engine", "Engines"), "axle": ("suspension", "Axles"), "final": ("suspension", "Axles"), "steer": ("steering", "Steering"), "brake": ("brake", "Brakes"), "drive": ("drivetrain", "Drives"),
    "gearbox": ("transmission", "Gearboxes"), "diff": ("differential", "Differentials"), "tank": ("tank", "Fuel Tanks"), "exhaust": ("exhaust", "Exhausts"), "nose": ("front", "Noses"), "hood": ("hood", "Hoods"),
    "sides": ("skirts", "Sides"), "lamps": ("headlights", "Headlamps"), "fenders": ("fenders", "Fenders"), "roof": ("roof", "Roofs and Cabs"), "glass": ("windshield", "Windshields"), "door": ("door", "Doors"),
    "seat": ("seats", "Seats"), "dash": ("dashboard", "Instruments"), "mirrors": ("mirrors", "Mirrors"), "tail": ("taillights", "Taillights"), "weights": ("front_bumper", "Weights and Bull Bars"),
    "bumper": ("front_bumper", "Weights and Bull Bars"), "rim": ("rim", "Wheels"), "tire": ("tire", "Tires"), "beacon": ("light_bar", "Beacons and Field Lights"), "worklights": ("light_bar", "Beacons and Field Lights"),
    "guidance": ("guidance", "Guidance"), "hitch": ("tow_gear", "Hitches"), "blade": ("plow", "Front Tools and Headers"), "blower": ("plow", "Front Tools and Headers"), "loader": ("plow", "Front Tools and Headers"),
    "header": ("plow", "Front Tools and Headers"), "deck": ("belly", "Mowing Decks"), "bagger": ("bagger", "Grass Catchers"), "thresher": ("thresher", "Threshers"), "bin": ("grain_tank", "Grain Tanks"),
    "auger": ("auger", "Unloading Augers"), "straw": ("straw_gear", "Straw Gear"), "imp_links": ("coupler", "Hitch Pins and Tongues"), "imp_clevis": ("coupler", "Hitch Pins and Tongues"), "imp_shaft": ("coupler", "Hitch Pins and Tongues"),
    "imp_jack": ("jack", "Jack Stands"), "imp_axle": ("axle", "Axles"), "imp_wings": ("wings", "Folding Wings"), "imp_lights": ("trailer_lights", "Lights"), "tool": ("tool", "Field Tools"), "hopper": ("hopper", "Seed Hoppers"),
    "roller": ("finisher", "Rollers and Harrows"),
}
NEW = ("belly", "bagger", "thresher", "grain_tank", "auger", "straw_gear", "guidance", "tool", "hopper", "finisher", "wings")  # kinds there's nothing like on a car
KIND_NAMES = {(k if k in NEW else "farm_" + k): name for k, name in KINDS.values()}
"""(A kind's page is called what's here if it has only tractors' parts on it, and "farm_" and its name if cars have some too.)"""

COVERS = {
    "farm_seat_spring": ("leather", "plain", 0x26272B, 0x34353B, 0xD8B22E), "farm_seat_air": ("cloth", "ribs", 0x33363E, 0x4A4F5C, 0x9AA0AE),
}


def kind(id):
    """What kind one of these is, by its id."""
    words = id.split("_")[1:]
    return (KINDS.get("_".join(words[:2])) or KINDS[words[0]])[0]
