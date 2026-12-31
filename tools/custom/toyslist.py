"""Every part an off-road toy can be built from: quads, go-karts, buggies and snowmobiles. In the same form as partslist.py's cars (which
takes these in with its own). The shapes are in tools/models/toy_*.py, under the same ids.

They're made of motorcycle-sized parts, and share a good many with motorcycles: SHARED. So all of these have the stat "bike", as a
motorcycle's parts do, and what these stats mean there they mean here. "toy" is 1 for what only goes on one of these, and 2 for what goes on
a motorcycle too. And these are only here:

  fits     which of them it goes on, where that isn't all of them: 1 for quads, 2 for karts, 4 for buggies and 8 for sleds, added up
  powder   how well a ski or a snow track floats on deep snow (0 to 1)
  spare    how many buckets of fuel are in the cans on its rack
"""

QUAD, KART, BUGGY, SLED = 1, 2, 4, 8
ASTRIDE, SEATED, WHEELED, TALL = QUAD | SLED, KART | BUGGY, QUAD | KART | BUGGY, QUAD | BUGGY | SLED

FRAMES = {
    "quad_frame": ("Sport Quad Frame", 24, "8 iron, 1 iron_gear", "Four fat tires, one saddle, and nothing to hold you on but your hands."),
    "utility_quad_frame": ("Utility Quad Frame", 38, "11 iron, 2 iron_gear", "The one that does the chores. Racks at both ends and a seat for a friend."),
    "kart_frame": ("Racing Kart Frame", 14, "6 iron, 1 gold_gear", "A few tubes, an inch off the ground. You sit beside the engine."),
    "yard_kart_frame": ("Yard Kart Frame", 17, "6 iron", "Off somebody's grandfather's workbench. Any small engine goes on the back."),
    "crosskart_frame": ("Off-Road Kart Frame", 46, "12 iron, 2 iron_gear", "A go-kart that grew a cage and long legs. Two seats, and a chain to the back."),
    "sandrail_frame": ("Sand Rail Frame", 64, "16 iron, 3 iron_gear", "All tube, all engine, and that's behind you. Made for going up dunes."),
    "beach_buggy_frame": ("Beach Buggy Frame", 78, "15 iron, 2 iron_gear", "The floor of an old economy car, cut short. Seats four, wet or dry."),
    "sled_frame": ("Trail Sled Frame", 34, "10 iron, 1 iron_gear", "Skis in front and a track behind. For two, on snow."),
    "mountain_sled_frame": ("Mountain Sled Frame", 28, "9 iron, 1 gold_gear", "Narrow, light and long in the track, for snow over your head."),
}

CAR_NAMES = {
    "quad_frame": "Custom Sport Quad", "utility_quad_frame": "Custom Utility Quad", "kart_frame": "Custom Racing Kart", "yard_kart_frame": "Custom Yard Kart",
    "crosskart_frame": "Custom Off-Road Kart", "sandrail_frame": "Custom Sand Rail", "beach_buggy_frame": "Custom Beach Buggy", "sled_frame": "Custom Trail Sled",
    "mountain_sled_frame": "Custom Mountain Sled",
}

PARTS = {
    # ---- engines, and what's on the back of them ----
    "engine_kart": ("Kart Racing Engine", 16, "5 iron, 1 iron_gear, 1 gold_gear, 2 redstone, 1 piston", dict(hp=42, size=1, burn=.85, heat=1.2, redline=1.7, rpm=14500, litres=.125, cylinders=1), "One tiny cylinder that turns fourteen thousand. Wants a radiator, and ear plugs."),
    "engine_fan_twin": ("Fan-Cooled Twin", 34, "7 iron, 2 iron_gear, 2 redstone, 1 piston", dict(hp=58, size=2, burn=.9, heat=1.05, air=1, redline=1.1, rpm=7200, litres=.5, cylinders=2), "Two strokes, two cylinders, and a fan of its own in a shroud. Air-cooled."),
    "engine_sled_twin": ("Snowmobile Twin", 44, "10 iron, 3 iron_gear, 1 gold_gear, 4 redstone, 2 piston", dict(hp=165, size=3, burn=1.35, heat=1.1, redline=1.2, rpm=8300, litres=.85, cylinders=2, fits=TALL), "Two great big two-stroke cylinders. It pulls like a mule that's been stung."),
    "engine_flat_four": ("Buggy Flat Four", 92, "12 iron, 3 iron_gear, 3 redstone, 2 piston", dict(hp=72, size=4, burn=.8, heat=1.0, air=1, redline=.8, rpm=4800, litres=1.6, cylinders=4, fits=BUGGY), "Out of the back of an old economy car. It'll run on anything, forever. Air-cooled."),
    "engine_sand_v8": ("Sand V8", 168, "20 iron, 5 iron_gear, 2 gold_gear, 5 redstone, 4 piston", dict(hp=460, size=5, burn=1.5, heat=1.15, redline=.95, rpm=7000, litres=5.7, cylinders=8, fits=BUGGY), "An aluminum V8 with a stack for each cylinder. In something that weighs as much as a piano."),
    "gearbox_cvt": ("CVT Drive", 15, "3 iron, 2 iron_gear, 2 slime", dict(rating=220, gears=1.12, pull=1.08), "Two cones and a rubber belt. No gears to change: it's always in the right one."),
    "gearbox_clutch": ("Centrifugal Clutch", 4, "2 iron, 1 iron_gear, 2 nugget", dict(rating=60, gears=.86, pull=1.0), "Rev it and it goes. Let off and it doesn't. Good for 60 hp."),
    "gearbox_transaxle": ("Buggy Transaxle", 42, "8 iron, 5 iron_gear, 1 gold_gear", dict(rating=520, gears=1.4, pull=1.05, speeds=4, sequential=1, fits=BUGGY), "Four gears and the back axle in one box, for an engine hung out behind."),
    "pipes_quiet": ("Quiet Trail Exhaust", 8, "4 iron, 1 wool", dict(loud=.8, free=.2, pipe=1.4, deep=.25, rasp=.1), "With a spark arrester in it. The deer don't look up."),
    "pipes_slip_on": ("Slip-On Exhaust", 5, "4 iron, 1 copper", dict(power=.06, loud=1.25, free=.6, pipe=1.2, rasp=.6), "One brushed can that slides over the end of the old pipe."),
    "pipes_twin": ("Twin Trail Pipes", 9, "6 iron, 1 copper", dict(power=.08, loud=1.35, free=.66, pipe=1.3, split=.6, deep=.2, rasp=.4), "One can over the other."),
    "pipes_tuned": ("Tuned Pipe", 5, "4 iron, 2 copper", dict(power=.13, loud=1.5, free=.8, pipe=.8, rasp=1), "A fat belly of a pipe, wound in where there's room. For two-strokes, and people who like noise."),
    "pipes_stinger": ("Stinger Exhaust", 6, "5 iron, 1 quartz", dict(power=.09, loud=1.55, free=.9, pipe=1.0, deep=.3, rasp=.5), "Everything into one, and out of a megaphone."),
    "pipes_zoomies": ("Zoomie Pipes", 7, "6 iron, 2 copper", dict(power=.11, loud=1.75, free=1.0, pipe=.5, split=1, deep=.2, rasp=.7), "Short, bent up, and pointed at whoever's behind."),
    "radiator_buggy": ("Twin-Fan Buggy Radiator", 9, "6 iron, 5 copper, 1 redstone", dict(cool=560, fits=BUGGY), "Hung up in the cage, for engines that were never meant for the desert."),
    "pump_buggy": ("Twin Buggy Fuel Pumps", 3, "2 iron, 2 copper, 2 redstone", dict(rating=640, up=4, down=4, fits=BUGGY), "Two in a row, for up to 640 hp. If one quits you'll hear it."),
    "tank_plastic": ("Plastic Fuel Tank", 3, "1 iron, 1 bucket, 2 slime", dict(tank=2), "You can see how much is left, if you hold it to the light."),
    "tank_spun": ("Spun Aluminum Tank", 4, "4 iron, 1 bucket, 1 nugget", dict(tank=3), "A bright little barrel with straps round it."),
    "tank_desert": ("Desert Race Tank", 8, "5 iron, 1 bucket, 1 red", dict(tank=5), "As much as will go in. There's nothing out there."),
    "pack_quad": ("Off-Road Battery Pack", 40, "3 iron, 1 battery, 1 slime", dict(tank=2.4), "Sealed against mud, sand and snow, for an electric build. Charge it at a charging station."),
    "pack_quad_large": ("Large Off-Road Battery Pack", 76, "5 iron, 2 battery, 1 gold, 1 slime", dict(tank=5.0), "Twice as far, and twice as heavy."),
    # ---- power to the ground ----
    "final_chain": ("Off-Road Chain Drive", 3, "2 chain, 1 iron", dict(traction=.8, loss=.03, fits=WHEELED), "A chain to the back axle, with a guard to keep your sock out of it."),
    "final_chain_race": ("Gold Kart Chain", 2, "2 chain, 1 gold", dict(traction=.85, loss=.01, fits=WHEELED), "Thin, gold and quick. Mind your sock."),
    "final_shaft": ("Off-Road Shaft Drive", 11, "4 iron, 2 iron_gear", dict(traction=.84, loss=.05, rough=.05, fits=QUAD | BUGGY), "A shaft, a differential and two axles. Nothing to throw off in a ditch."),
    "final_4x4": ("Off-Road Four-Wheel Drive", 24, "8 iron, 4 iron_gear", dict(traction=.95, loss=.08, rough=.18, snow=.1, low=2.7, carry=.1, fits=QUAD | BUGGY), "Shafts to both ends, and a low range for climbing things."),
    "final_chaincase": ("Chaincase", 9, "3 iron, 1 chain, 1 iron_gear", dict(traction=.86, loss=.04, fits=SLED), "A chain in a bath of oil, down to the track."),
    "final_belt": ("Belt Track Drive", 5, "3 iron, 2 slime, 1 gold", dict(traction=.9, loss=.015, fits=SLED), "The same with a toothed belt. Lighter, and nothing to spill."),
    # ---- suspension, steering and brakes ----
    "arms_steel": ("Off-Road Front Arms", 14, "5 iron, 1 slime", dict(rough=.1, fits=TALL), "Two arms and a spring each side."),
    "arms_tube": ("Sport Front Arms", 11, "6 iron, 1 slime, 1 red", dict(turn=.08, grip=.02, rough=.1, fits=TALL), "Red tube and white springs. A little wider, and a little sharper."),
    "arms_long": ("Long-Travel Front Arms", 13, "7 iron, 2 slime, 1 gold", dict(lift=1.0, turn=.03, rough=.34, fits=TALL), "They reach right down into the holes. Land on them as hard as you like."),
    "arms_guarded": ("Guarded Front Arms", 19, "8 iron, 1 slime, 1 yellow", dict(rough=.2, armor=.05, turn=-.02, fits=TALL), "Heavy tube with a plate underneath, for stumps."),
    "arms_beam": ("Beam Front Axle", 21, "7 iron, 1 iron_gear", dict(rough=.16, turn=-.02, fits=BUGGY), "Two tubes with the springs inside, off the same car as the floor."),
    "arms_spindle": ("Kart Spindles", 4, "2 iron, 1 nugget", dict(fits=KART), "No springs at all. You're the spring."),
    "arms_spindle_race": ("Race Kart Spindles", 3, "2 iron, 1 gold", dict(turn=.12, grip=.02, up=3, down=3, fits=KART), "Shimmed, chromed and set by feel."),
    "swing_quad": ("Quad Swingarm", 15, "5 iron, 1 slime, 1 iron_gear", dict(rough=.1, fits=QUAD), "One arm, one spring, and a solid axle."),
    "swing_quad_race": ("Race Quad Swingarm", 11, "5 iron, 1 gold_gear, 1 slime", dict(turn=.08, grip=.02, rough=.14, up=3, down=3, fits=QUAD), "Braced aluminum with a gold shock."),
    "swing_independent": ("Independent Rear Arms", 20, "7 iron, 2 slime, 2 iron_gear", dict(turn=.04, rough=.24, fits=QUAD | BUGGY), "Each wheel goes its own way, and the seat hardly notices."),
    "swing_trailing": ("Trailing Arms", 22, "8 iron, 1 slime", dict(rough=.2, fits=BUGGY), "One arm each side, hinged ahead of the wheel."),
    "swing_trailing_long": ("Long-Travel Trailing Arms", 26, "9 iron, 2 slime, 2 gold", dict(lift=1.0, turn=-.02, rough=.36, fits=BUGGY), "Boxed arms with a bypass shock each. The ground's only a suggestion."),
    "swing_live": ("Live Kart Axle", 7, "3 iron", dict(fits=KART), "One steel bar, turning in two bearings."),
    "swing_live_race": ("Race Kart Axle", 4, "3 iron, 1 gold", dict(turn=.12, grip=.03, up=3, down=3, fits=KART), "Hollow, and just bendy enough to lift a wheel."),
    "stem_steel": ("Steering Column", 4, "2 iron, 1 nugget", dict(turn=1.0), "A rod down to two more rods."),
    "stem_billet": ("Billet Steering Column", 3, "2 iron, 1 gold_gear, 1 red", dict(turn=1.13), "Chrome, red and precise."),
    "stem_power": ("Power-Assisted Column", 8, "3 iron, 1 iron_gear, 2 copper, 2 redstone", dict(turn=1.06, rough=.08), "A little motor that takes the kick out of the rocks."),
    "brake_quad_drum": ("Off-Road Drum Brake", 5, "2 iron, 1 coal", dict(brake=.6), "Sealed up in a drum, so mud can't get at it."),
    "brake_quad_disc": ("Off-Road Disc Brake", 3, "2 iron, 1 copper", dict(brake=.95), "A disc and a caliper at each wheel, or one big one on the axle."),
    "brake_quad_race": ("Race Off-Road Brake", 2, "2 iron, 1 gold, 1 red", dict(brake=1.35), "Wavy, drilled and red."),
    # ---- wheels and tires ----
    "rim_quad_steel": ("Off-Road Steel Wheel", 5, "2 iron, 1 nugget", dict(fits=WHEELED), "Pressed steel, round and cheap."),
    "rim_quad_beadlock": ("Quad Beadlock Wheel", 6, "3 iron, 2 nugget", dict(bolted=1, fits=WHEELED), "A ring of bolts holds the tire on, however little air's in it."),
    "rim_quad_cast": ("Cast Off-Road Wheel", 5, "3 iron", dict(fits=WHEELED), "Spokes like a tree's branches."),
    "rim_quad_turbine": ("Turbine Off-Road Wheel", 4, "2 iron, 1 quartz", dict(fits=WHEELED), "Blades all the way round. They do nothing, quickly."),
    "rim_quad_dish": ("Deep-Dish Wheel", 4, "3 iron, 1 nugget", dict(fits=WHEELED), "Spun aluminum, as deep as a bowl."),
    "rim_quad_carbon": ("Carbon Off-Road Wheel", 2, "1 iron, 5 coal", dict(fits=WHEELED), "Weighs nothing. Costs plenty."),
    "tire_quad_trail": ("Trail Balloon Tire", 6, "1 tire, 1 kelp", dict(grip=.94, wet=.03, snow=.12, rough=.12, mud=.7, sand=.78, rock=.35, patch=1.2, fits=WHEELED), "Fat, soft and good at everything there isn't a road on."),
    "tire_quad_race": ("Off-Road Race Tire", 5, "1 tire, 1 slime", dict(grip=1.04, snow=.05, rough=.1, mud=.55, sand=.66, rock=.2, patch=1.1, fits=WHEELED), "Rows of little square blocks, for hard-packed corners."),
    "tire_quad_mud": ("Mud Lug Tire", 8, "2 tire", dict(grip=.84, wet=.06, snow=.16, rough=.15, mud=1.1, sand=.72, rock=.4, patch=1.25, fits=WHEELED), "Lugs you could lose a shoe between."),
    "tire_quad_sand": ("Sand Scoop Tire", 6, "1 tire, 2 slime", dict(grip=.82, wet=-.05, snow=.2, rough=.13, paddles=.22, mud=.66, sand=1.35, patch=1.3, fits=WHEELED), "Paddles across the back tires, and a single rib on the front ones."),
    "tire_quad_slick": ("Kart Slick", 3, "1 tire, 1 slime, 1 white", dict(grip=1.3, wet=-.4, snow=-.3, rough=-.06, mud=.2, sand=.4, fits=WHEELED), "Warm gum. It wants a dry track, and it wants it now."),
    "tire_quad_turf": ("Turf Tire", 4, "1 tire, 1 kelp, 1 slime", dict(grip=.95, wet=.02, rough=.05, mud=.45, sand=.6, patch=1.1, fits=WHEELED), "Off a ride-on mower. Kind to lawns."),
    "tire_quad_studded": ("Studded Off-Road Tire", 6, "1 tire, 3 nugget", dict(grip=.9, wet=.06, snow=.34, rough=.1, mud=.7, sand=.66, rock=.2, studs=.45, patch=1.15, fits=WHEELED), "For frozen lakes. Don't ride it indoors."),
    "tire_quad_worn": ("Worn-Out Off-Road Tire", 4, "2 kelp", dict(grip=.72, wet=-.15, rough=.02, mud=.35, sand=.55, fits=WHEELED), "Bald in the middle, and full of plugs."),
    "ski_steel": ("Steel Ski", 6, "3 iron", dict(powder=.2, fits=SLED), "Bent up at the front, with a loop to pull it out by."),
    "ski_trail": ("Trail Ski", 4, "1 iron, 2 slime", dict(powder=.35, turn=.02, fits=SLED), "Plastic, with a keel down the middle."),
    "ski_powder": ("Powder Ski", 5, "1 iron, 3 slime", dict(powder=.8, fits=SLED), "As wide as a plank, to stay on top."),
    "ski_race": ("Race Ski", 3, "2 iron, 1 gold", dict(powder=.15, turn=.05, fits=SLED), "Narrow and sharp. It goes where you look."),
    "runner_steel": ("Steel Runner", 1, "1 iron", dict(grip=.95, snow=.3, studs=.12, fits=SLED), "A bar under the ski, to steer by."),
    "runner_carbide": ("Carbide Runner", 1, "1 iron, 2 coal", dict(grip=1.1, snow=.4, studs=.42, turn=.02, fits=SLED), "Sharp enough to steer on ice."),
    "runner_ice": ("Ice Racing Runner", 1, "1 iron, 2 nugget, 1 quartz", dict(grip=1.05, snow=.3, studs=.85, turn=.03, fits=SLED), "A row of teeth. Keep your toes out from under it."),
    "skid_trail": ("Trail Skid Frame", 26, "8 iron, 1 slime, 2 iron_gear", dict(rough=.3, fits=SLED), "What holds the track in shape: rails, springs and little wheels."),
    "skid_race": ("Race Skid Frame", 19, "8 iron, 1 gold_gear, 1 slime", dict(rough=.24, turn=.08, grip=.03, fits=SLED), "Stiff and light, to keep it flat in a corner."),
    "skid_long": ("Long-Travel Skid Frame", 24, "9 iron, 3 slime, 1 gold", dict(rough=.44, turn=-.03, powder=.15, fits=SLED), "Two gold shocks, and all the travel there's room for."),
    "snowtrack_trail": ("Trail Snow Track", 18, "3 tire, 1 string", dict(grip=1.0, wet=.05, snow=.5, rough=.2, sand=.6, powder=.4, slow=.02, fits=SLED), "Rubber, with short lugs. For groomed snow."),
    "snowtrack_powder": ("Powder Paddle Track", 21, "4 tire, 1 slime", dict(grip=.92, wet=.05, snow=.6, rough=.22, powder=1.0, paddles=.3, slow=.05, fits=SLED), "Paddles as long as your hand. It digs, floats and throws snow over the trees."),
    "snowtrack_studded": ("Studded Snow Track", 22, "3 tire, 6 nugget", dict(grip=1.06, wet=.06, snow=.52, rough=.2, powder=.35, studs=.75, slow=.03, fits=SLED), "A picture of a hedgehog, going round and round. For ice."),
    "snowtrack_worn": ("Worn-Out Snow Track", 16, "4 kelp", dict(grip=.76, wet=-.1, snow=.2, rough=.1, powder=.2, slow=.06, fits=SLED), "Half its lugs are somewhere on a mountain."),
    # ---- where the driver goes ----
    "saddle_quad": ("Quad Saddle", 5, "2 leather, 1 slime, 1 iron", dict(fits=ASTRIDE), "Long, soft and wipe-clean. Room for a friend, if the frame has it."),
    "saddle_quad_race": ("Gripper Saddle", 3, "1 leather, 1 wool, 1 red", dict(solo=1, turn=.03, rough=.02, fits=ASTRIDE), "Ribbed, so you don't slide off the back."),
    "saddle_quad_touring": ("Two-Up Touring Saddle", 9, "5 leather, 1 iron, 1 wool", dict(fits=ASTRIDE), "Heated, stepped, and with a back for whoever's behind."),
    "bucket_shell": ("Kart Bucket Seat", 3, "2 iron, 1 slime", dict(turn=.02, fits=SEATED), "A bare shell. Wear thick trousers."),
    "bucket_suspension": ("Suspension Seat", 7, "2 leather, 2 string, 1 iron", dict(rough=.04, belt=3, fits=SEATED), "Slung on cords in a tube frame, with a harness."),
    "bucket_plush": ("Padded Buggy Seat", 9, "4 leather, 1 iron", dict(belt=1, fits=SEATED), "Thick, pleated and hosed down with ease. A strap for the lap."),
    "wheel_kart": ("Kart Steering Wheel", 2, "1 iron, 1 leather, 1 red", dict(turn=.04, fits=SEATED), "Flat across the top, so you can see over it."),
    "wheel_buggy": ("Buggy Steering Wheel", 2, "2 iron, 1 slime", dict(fits=SEATED), "Three spokes and a foam rim, with a cover you can punch."),
    "wheel_dish": ("Metal-Flake Wheel", 3, "1 iron, 1 amethyst, 1 nugget", dict(fits=SEATED), "Deep, chrome and glittering, straight off a boardwalk."),
    "pegs_nerf": ("Nerf Bars", 6, "3 iron, 1 string", dict(armor=.04, fits=QUAD), "Pegs, with a net each side to keep your feet off the tires."),
    "pegs_boards": ("Running Boards", 6, "4 iron", dict(rough=.02, fits=ASTRIDE), "Somewhere flat to stand up on."),
    "pegs_grip": ("Toothed Boards", 4, "3 iron, 1 gold", dict(rough=.05, turn=.02, fits=ASTRIDE), "Mostly holes and teeth. Snow and mud fall straight through."),
    "pegs_pedals": ("Kart Pedals", 2, "2 iron", dict(fits=SEATED), "Go on the right, stop on the left."),
    "pegs_race_pedals": ("Race Pedals", 1, "1 iron, 1 gold", dict(turn=.02, fits=SEATED), "Drilled full of holes, with a stop for your heel."),
    # ---- bodywork ----
    "nose_quad_sport": ("Sport Quad Nose", 3, "2 iron, 1 slime", dict(drag=-.04, fits=QUAD), "Sharp plastic, and a bumper you could bend with a look."),
    "nose_quad_utility": ("Utility Quad Nose", 6, "4 iron, 1 slime", dict(armor=.04, fits=QUAD), "Square and tough, with a grille to catch sticks."),
    "nose_kart_race": ("Race Kart Nose", 2, "1 iron, 2 slime", dict(drag=-.08, armor=.04, fits=KART), "A wedge, with a number on it."),
    "nose_kart_classic": ("Tin Kart Nose", 3, "2 iron, 1 white", dict(drag=-.03, armor=.04, fits=KART), "Folded out of a sheet and riveted, with a round number plate."),
    "nose_buggy_sheet": ("Sheet Metal Nose", 5, "4 iron", dict(drag=-.05, fits=BUGGY), "Flat panels over the tubes, to keep some of the sand out."),
    "nose_buggy_beach": ("Beach Buggy Nose", 9, "3 iron, 3 slime, 1 quartz", dict(drag=-.05, fits=BUGGY), "One big fiberglass curve with a shallow lid."),
    "nose_sled_trail": ("Trail Sled Hood", 6, "2 iron, 3 slime", dict(drag=-.08, fits=SLED), "Round and sensible, with vents down the sides."),
    "nose_sled_race": ("Race Sled Hood", 4, "2 iron, 2 slime, 1 coal", dict(drag=-.12, fits=SLED), "Nothing but a beak."),
    "nose_sled_retro": ("Retro Sled Hood", 9, "4 iron, 1 quartz", dict(drag=-.04, fits=SLED), "A bubble with a chrome strip, from when these were new."),
    "mudguard_quad_sport": ("Sport Quad Fenders", 3, "3 slime", dict(rough=.01, fits=QUAD), "Four sharp-cornered wings. They catch the mud and, now and then, a tree."),
    "mudguard_quad_wide": ("Wide Quad Fenders", 6, "4 slime, 1 iron", dict(rough=.02, fits=QUAD), "They cover the lot. You could serve lunch on them."),
    "mudguard_buggy_cycle": ("Buggy Cycle Fenders", 4, "3 iron", dict(rough=.01, fits=BUGGY), "A strip over each wheel, and no more."),
    "mudguard_beach": ("Beach Buggy Fenders", 12, "3 iron, 4 slime", dict(rough=.02, fits=BUGGY), "Fat round arches, front and back."),
    "panel_quad_shrouds": ("Quad Shrouds", 2, "2 slime", dict(cool=.04, fits=QUAD), "They send air at the radiator, and mud at your knees."),
    "panel_kart_pods": ("Kart Side Pods", 3, "1 iron, 2 slime", dict(drag=-.05, armor=.04, fits=KART), "To bounce off other people with."),
    "panel_kart_bars": ("Kart Side Bars", 3, "2 iron", dict(armor=.06, fits=KART), "A bent tube each side."),
    "panel_buggy_sheet": ("Buggy Side Panels", 6, "4 iron", dict(drag=-.02, fits=BUGGY), "Sheet aluminum, held on with quick turns."),
    "panel_buggy_tub": ("Beach Buggy Tub", 18, "3 iron, 5 slime", dict(drag=-.02, armor=.03, fits=BUGGY), "The rest of the bathtub. Step over the side."),
    "panel_sled_sport": ("Sport Sled Panels", 3, "2 slime, 1 iron", dict(cool=.04, fits=SLED), "Slashed with vents."),
    "panel_sled_retro": ("Retro Sled Panels", 5, "3 iron, 1 white", dict(cool=.02, fits=SLED), "Louvers, and a stripe."),
    "tail_quad_sport": ("Sport Quad Tail", 2, "1 iron, 1 slime", dict(drag=-.02, fits=QUAD), "Kicked up, with a bar underneath to grab."),
    "tail_quad_utility": ("Utility Quad Tail", 4, "3 iron", dict(carry=.05, fits=QUAD), "Low and square, with a tow ball for a trailer."),
    "tail_kart_race": ("Kart Rear Bumper", 3, "1 iron, 2 slime", dict(drag=-.03, armor=.05, fits=KART), "Plastic from one back wheel to the other."),
    "tail_kart_bar": ("Kart Rear Bar", 3, "2 iron", dict(armor=.04, fits=KART), "A hoop to push it home by."),
    "tail_buggy_cage": ("Engine Cage", 9, "5 iron", dict(armor=.08, fits=BUGGY), "Tube round the engine, for when it lands on that."),
    "tail_buggy_beach": ("Beach Buggy Tail", 8, "3 iron, 3 slime", dict(drag=-.02, fits=BUGGY), "Cut off short, to show the engine."),
    "tail_sled_flap": ("Sled Tail and Flap", 4, "1 iron, 2 slime", dict(fits=SLED), "The flap's for whoever's behind."),
    "tail_sled_short": ("Short Sled Tail", 2, "1 iron, 1 slime", dict(drag=-.02, fits=SLED), "Cut off just behind the seat. Follow at a distance."),
    "canopy_sheet": ("Buggy Roof Panel", 5, "4 iron", dict(drag=.01, fits=BUGGY), "A sheet of aluminum between you and the sun."),
    "canopy_surrey": ("Fringed Surrey Top", 4, "3 wool, 1 iron, 2 string", dict(drag=.05, fits=BUGGY), "Striped, with a fringe. Play something on a ukulele."),
    "flyscreen_low": ("Low Smoked Screen", 1, "1 glass, 1 black", dict(drag=-.03, fits=TALL), "Just enough to duck behind."),
    "flyscreen_tall": ("Tall Windscreen", 3, "2 glass, 1 nugget", dict(drag=-.02, fits=TALL), "Keeps your chin warm."),
    "flyscreen_wrap": ("Wraparound Screen", 2, "2 glass, 1 slime", dict(drag=-.05, fits=TALL), "Curved right round your hands."),
    "cargo_racks": ("Cargo Racks", 9, "5 iron", dict(rows=1, drag=.02, carry=.05, fits=TALL), "Tube racks to tie things to. A row of storage."),
    "cargo_box": ("Cargo Box", 13, "3 iron, 1 chest, 1 slime", dict(rows=2, drag=.04, fits=TALL), "A lockable plastic trunk. Two rows of storage."),
    "cargo_cooler": ("Cooler", 6, "1 white, 2 slime, 1 chest", dict(rows=1, drag=.03, fits=TALL), "Keeps lunch cold, or a fish. A row of storage."),
    "cargo_cans": ("Jerrycan Rack", 9, "4 iron, 1 bucket, 1 red", dict(spare=2, drag=.03, fits=TALL), "Two full cans. Another two buckets of fuel before you walk."),
    "whip_flag": ("Whip Flag", 1, "1 iron, 1 string, 1 yellow", dict(), "So people see you coming over the dune."),
    "whip_led": ("Lighted Whip", 1, "1 iron, 1 glowstone, 1 redstone, 1 glass", dict(lit=1), "The same for after dark. Dye it for the color of the light."),
    "wing_buggy": ("Buggy Wing", 7, "5 iron, 1 coal", dict(press=.08, drag=.08, fits=BUGGY), "Up on two struts. It does more than you'd think."),
    "guard_tube": ("Tube Bumpers", 6, "4 iron", dict(armor=.12), "Hoops round the ends of it."),
    "guard_brush": ("Brush Guard", 9, "6 iron, 1 bars", dict(armor=.16, drag=.02, fits=TALL), "Pushes small trees over and says sorry to none of them."),
    "guard_belly": ("Belly Plate", 7, "4 iron", dict(armor=.10, rough=.06), "Aluminum from end to end. Slide over it."),
    "lamp_toy_round": ("Round Trail Lights", 2, "2 iron, 1 glass, 1 glowstone", dict(), "Two chrome buckets with bars across them."),
    "lamp_toy_slit": ("Slit Trail Lights", 1, "1 iron, 1 quartz, 1 glowstone", dict(), "Narrowed, and looking for trouble."),
    "lamp_toy_bug": ("Bug-Eye Lights", 3, "2 iron, 2 glass, 1 glowstone", dict(), "Standing up on stalks, looking surprised."),
    "lamp_bar": ("Trail Light Bar", 2, "2 iron, 1 quartz, 2 glowstone", dict(), "Twelve lamps in a row. Night's over."),
}
PARTS = {id: (name, kg, cost, {**stats, "bike": 1, "toy": 1}, line) for id, (name, kg, cost, stats, line) in PARTS.items()}

# What they share with motorcycles, and which of them it goes on.
SHARED = {id: 0 for id in (
    "engine_mower", "engine_two_stroke", "engine_thumper", "engine_parallel_twin", "engine_vtwin", "engine_big_vtwin", "engine_triple", "engine_inline_four", "engine_hub_motor",
    "engine_hub_dual", "intake_airbox", "intake_teardrop", "intake_pods", "intake_trumpets", "intake_ram_air", "turbo_bike", "ignition_points", "ignition_cdi", "ignition_mapped", "stator_stock", "stator_high",
    "radiator_bike", "radiator_bike_large", "radiator_oil", "battery_bike", "battery_bike_lithium", "nitrous_bike", "pump_petcock", "pump_bike",
    "gearbox_4", "gearbox_5", "gearbox_6", "gearbox_race", "gearbox_single", "sprocket_standard", "sprocket_short", "sprocket_tall",
    "clocks_single", "clocks_twin", "clocks_digital", "clocks_race", "brakelight_round", "brakelight_tombstone", "brakelight_cat_eye", "brakelight_led", "brakelight_twin",
    "underglow_bike_neon", "underglow_bike_rainbow")} | {id: ASTRIDE for id in ("bars_motocross", "bars_street", "bars_drag", "bars_mini_ape", "bars_pullback", "bars_z", "mirror_bike_bar_end")} | {
    id: TALL for id in ("mirror_bike_round", "mirror_bike_teardrop", "mirror_bike_sport")}


def share(parts):
    """`parts`, with what goes on these as well saying so."""
    return {id: (name, kg, cost, stats | ({"toy": 2} | ({"fits": SHARED[id]} if SHARED[id] else {}) if id in SHARED else {}), line) for id, (name, kg, cost, stats, line) in parts.items()}


# What an id starts with, where a car's or a motorcycle's part doesn't start the same: the kind of part that is to the game. What a
# snowmobile has goes in the slots of what comes nearest: a ski for a wheel, its runner for a tire, and its track for a tank's.
KINDS = {"arms": "suspension", "swing": "suspension", "stem": "steering", "final": "drivetrain", "nose": "front", "bucket": "seats", "canopy": "roof", "flyscreen": "windshield", "cargo": "roof_extra",
         "whip": "spoiler", "wing": "spoiler", "ski": "rim", "runner": "tire", "skid": "rollers", "snowtrack": "track"}

# What a page of each kind is called, for these.
KIND_NAMES = {"engine": "Off-Road Engines", "intake": "Off-Road Intakes", "boost": "Off-Road Turbos", "ignition": "Off-Road Ignitions", "alternator": "Off-Road Stators", "radiator": "Off-Road Radiators",
              "battery": "Off-Road Batteries", "nitrous": "Off-Road Nitrous", "tank": "Off-Road Tanks and Battery Packs", "pump": "Off-Road Fuel Pumps", "transmission": "Off-Road Gearboxes",
              "drivetrain": "Chains, Shafts and Chaincases", "differential": "Off-Road Sprockets", "exhaust": "Off-Road Exhausts", "suspension": "Arms and Axles", "steering": "Steering Columns",
              "brake": "Off-Road Brakes", "rim": "Off-Road Wheels and Skis", "tire": "Off-Road Tires and Runners", "rollers": "Skid Frames", "track": "Snow Tracks", "steering_wheel": "Bars and Wheels",
              "dashboard": "Off-Road Gauges", "seats": "Off-Road Seats", "pegs": "Boards and Pedals", "rear": "Tails", "fenders": "Off-Road Fenders", "front": "Noses and Hoods", "skirts": "Side Panels",
              "roof": "Buggy Roofs", "windshield": "Screens", "roof_extra": "Racks and Boxes", "spoiler": "Whips and Wings", "cage": "Bumpers and Guards", "headlights": "Trail Lights",
              "taillights": "Off-Road Taillights", "mirrors": "Off-Road Mirrors", "underglow": "Off-Road Underglow"}
