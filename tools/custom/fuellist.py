"""Fuel systems to build up by hand: carburetors, fuel injection, pumps, lines and tanks. More of partslist.py's parts, as it has them. The shapes are in
tools/models/custom_fuel.py, and what the numbers mean is at the top of partslist.py."""

# How many sizes there are of what's made on a Fuel Bench (com.reiko.cars.fuel.FuelSizes), and how a set of jets, a set of injectors and a tank keep
# more than one thing in the same number.
THROATS, PLATES, ROTORS, LINES, PRESSURE = dict(up=41), dict(up=38), dict(up=33), dict(up=6), dict(up=17)
JETS, INJECTORS, TANK = dict(up=262143), dict(up=127), dict(up=131071)

PARTS = {
    # ---- carburetors: a body, and what goes in it ----
    "carb_single": ("One-Barrel Carburetor Body", 3, "3 iron, 1 copper", dict(case=5, barrels=1, small=24, large=50, blank=34, power=.03, high=1.5, roar=.15, heat=.02), "One hole, and everything the engine drinks goes down it. How big a hole is up to you."),
    "carb_double": ("Two-Barrel Carburetor Body", 4, "4 iron, 1 copper", dict(case=5, barrels=2, small=22, large=46, blank=34, power=.06, high=1.6, roar=.25, heat=.02), "Two throats side by side. What most cars had, back when they had these."),
    "carb_four": ("Four-Barrel Carburetor Body", 6, "5 iron, 2 copper", dict(case=5, barrels=4, small=22, large=50, blank=34, power=.11, high=1.7, roar=.5, heat=.03), "Two throats to potter about on, and two more for when you mean it."),
    "carb_sixpack": ("Three Two-Barrels", 11, "8 iron, 3 copper", dict(case=5, barrels=6, small=22, large=44, blank=30, power=.14, high=1.7, roar=.65, heat=.04), "Six throats in a row down the middle. They all have to agree."),
    "carb_each": ("Side-by-Side Carburetors", 12, "8 iron, 4 copper", dict(case=5, barrels=0, small=26, large=58, blank=38, power=.19, high=1.7, roar=.8, heat=.04), "One throat for every cylinder. Nothing sounds like it, and nothing's harder to get right."),
    "throats_cast": ("Cast Throats", 1, "2 iron", dict(THROATS, signal=.24, flows=1, burn=1.05), "Plain cones, narrow in the middle. That's where the air hurries and the fuel gets pulled in."),
    "throats_annular": ("Ring Booster Throats", 1, "2 iron, 1 copper", dict(THROATS, signal=.13, flows=.93, burn=.97), "A ring of tiny holes breaks the fuel up fine, even when there's hardly any air going by. It does sit in the way a bit."),
    "throats_knife": ("Knife-Edged Throats", 1, "3 iron, 1 gold", dict(THROATS, signal=.21, flows=1.12, burn=1.02), "Everything that sticks out has been filed thin, so more gets by."),
    "floatbowl_brass": ("Brass Float Bowl", 1, "1 iron, 1 copper", dict(feeds=.86, spills=1), "A little tank with a float in it, like a toilet's. In a hard corner it all goes to one side."),
    "floatbowl_center": ("Center-Hung Float Bowl", 1, "2 iron, 2 copper", dict(feeds=1.15, spills=.35), "The float hangs in the middle, where the fuel is whichever way you're leaning."),
    "floatbowl_race": ("Twin-Needle Float Bowl", 2, "3 iron, 1 copper, 1 slime, 1 gold", dict(feeds=1.8, spills=.08), "Two needles to let it in, and foam to keep it still. You could drive it up a wall."),
    "jets_brass": ("Brass Jets", 1, "2 copper", dict(JETS, fussy=1), "Three little brass screws with a hole down each. The whole engine depends on how big those holes are."),
    "jets_emulsion": ("Jets with Emulsion Tubes", 1, "2 copper, 1 gold", dict(JETS, fussy=.55), "Tubes full of tiny holes mix air in on the way up, which forgives you half of what you got wrong."),
    "squirter_diaphragm": ("Diaphragm Squirter", 1, "1 iron, 1 slime", dict(squirts=.55), "Stamp on the pedal and it spits in a bit of fuel, to be going on with."),
    "squirter_piston": ("Piston Squirter", 1, "1 iron, 1 copper", dict(squirts=.9, burn=1.01), "A proper plunger, and a proper squirt."),
    "squirter_double": ("Double Squirter", 1, "2 iron, 2 copper", dict(squirts=1.4, burn=1.04), "One at each end. It never stumbles, and it's never far from a gas station."),
    # ---- what both of them breathe through ----
    "airhorn_cleaner": ("Round Air Cleaner", 2, "2 iron, 1 wool", dict(tall=.9, hush=.15), "A paper filter under a shiny lid. It keeps out dust, leaves and small birds."),
    "airhorn_short": ("Short Air Horns", 1, "2 iron", dict(tall=1.0, top=.035, bottom=-.012, roar=.25), "Stubby trumpets, for an engine that likes to rev."),
    "airhorn_long": ("Long Air Horns", 2, "3 iron", dict(tall=2.2, top=-.005, bottom=.035, roar=.2), "The air bounces up and down a long pipe, and at low revs it bounces in at just the right moment."),
    "airhorn_scoop": ("Shotgun Scoop", 6, "5 iron, 1 gold_gear", dict(tall=2.9, top=.05, bottom=0, roar=.35, drag=.015), "Faces into the wind and swallows it. You'll want a hole in the hood, and it wants a bit of road."),
    # ---- fuel injection ----
    "injection_throttle_body": ("Throttle-Body Injection", 7, "5 iron, 1 copper, 2 redstone", dict(case=6, plates=2, small=36, large=66, blank=50, power=.06, burn=.99, high=1.6, roar=.2, heat=.02, current=.15), "Looks like a carburetor, sits like a carburetor, and sees to itself. Two injectors, right on top."),
    "injection_port": ("Port Injection Manifold", 10, "7 iron, 2 copper, 3 redstone", dict(case=6, plates=1, small=44, large=110, blank=64, power=.125, burn=.96, high=1.5, roar=.25, heat=.02, current=.2), "A runner for each cylinder, and an injector at the end of each runner. It just works, which is no fun at all until you see what it makes."),
    "injection_throttles": ("Individual Throttles", 11, "7 iron, 2 copper, 3 redstone, 1 gold_gear", dict(case=6, plates=0, small=36, large=60, blank=44, power=.195, burn=.99, high=1.5, roar=.75, heat=.03, current=.2), "A throttle of its own for every cylinder. Breathe on the pedal and it's already gone."),
    "injection_direct": ("Direct Injection Manifold", 12, "8 iron, 3 copper, 4 redstone, 1 gold_gear", dict(case=6, plates=1, small=44, large=110, blank=64, power=.135, burn=.90, high=1.5, roar=.2, heat=.02, current=.3, squeezes=1, calms=.12), "Straight into the cylinders, at a pressure that would cut your finger off. It cools what's in there, so it knocks a good deal later."),
    "injection_diesel": ("Common-Rail Manifold", 14, "10 iron, 3 copper, 4 redstone", dict(case=6, plates=1, small=50, large=110, blank=76, power=.13, burn=.88, high=1.5, roar=.1, heat=.01, current=.3, squeezes=1, diesel=1), "One long pipe with all the pressure in it, and an injector for each cylinder that opens five times before you can blink. For diesels."),
    "throttle_cable": ("Cable Throttle", 2, "2 iron, 1 string", dict(PLATES, flows=1), "A brass plate on a rod, and a cable from there to your foot."),
    "throttle_electronic": ("Electronic Throttle", 2, "2 iron, 2 redstone", dict(PLATES, flows=1, burn=.98), "A motor turns the plate, and it's better at it than you are."),
    "throttle_slide": ("Slide Throttle", 3, "4 iron, 1 gold_gear", dict(PLATES, flows=1.12, burn=1.02, lope=.12), "Nothing's in the way at all once it's open. It sticks a bit when it isn't."),
    "injector_pintle": ("Pintle Injectors", 1, "1 iron, 1 copper, 1 redstone", dict(INJECTORS, turndown=2.3, burn=1), "A needle in a hole. It doesn't care what you put through it."),
    "injector_disc": ("Disc Injectors", 1, "2 iron, 1 copper, 1 redstone", dict(INJECTORS, turndown=2.9, burn=.98), "A little lid that taps up and down, quicker than a needle can."),
    "injector_multihole": ("Multi-Hole Injectors", 1, "2 iron, 1 copper, 2 redstone, 1 gold", dict(INJECTORS, turndown=3.8, burn=.955, power=.01), "Twelve holes you can't see. What comes out is more fog than spray."),
    "injector_pressure": ("High-Pressure Injectors", 1, "3 iron, 1 copper, 2 redstone", dict(INJECTORS, turndown=2.8, burn=1, squeezes=1), "Built like a gun, for direct injection and common rails."),
    "injector_piezo": ("Piezo Injectors", 1, "3 iron, 3 quartz, 2 redstone, 1 gold", dict(INJECTORS, turndown=4.4, burn=.95, power=.01, squeezes=1), "Crystals that swell when you shock them. For direct injection and common rails."),
    "fuelrail_pressed": ("Pressed Fuel Rail", 1, "2 iron", dict(feeds=450), "A square tube with a hole for each injector. Good for 450 hp."),
    "fuelrail_billet": ("Billet Fuel Rail", 2, "3 iron, 1 gold", dict(feeds=1500), "Bored out of a solid bar, and wide enough that the last injector gets as much as the first."),
    "regulator_fixed": ("Fixed Regulator", 1, "1 iron", dict(follows=0), "Holds three bar. Always has, always will."),
    "regulator_adjustable": ("Adjustable Regulator", 1, "2 iron, 1 copper", dict(PRESSURE, follows=0), "There's a screw on top. More pressure gets more out of the same injectors."),
    "regulator_boost": ("Boost-Following Regulator", 1, "2 iron, 1 copper, 1 slime", dict(PRESSURE, follows=1), "A little hose tells it how much boost there is, and it adds just that much. Anything with a turbo wants one."),
    # ---- pumps ----
    "pumpbody_mechanical": ("Mechanical Pump Body", 2, "2 iron, 1 iron_gear", dict(case=7, up=2, down=2, count=1, small=16, large=40, blank=28, bar=.6, swept=.40), "Bolts to the engine, and a bump on the camshaft works it. Enough push for carburetors, and nowhere near enough for injectors."),
    "pumpbody_inline": ("In-Line Pump Body", 2, "3 iron, 1 copper", dict(case=7, up=3, down=3, count=1, small=16, large=40, blank=28, bar=7, swept=.55, electric=1, current=.1), "A tin can in the middle of the fuel line. You can hear it when you turn the key."),
    "pumpbody_twin": ("Twin Pump Hanger", 4, "4 iron, 2 copper", dict(case=7, up=4, down=4, count=2, small=16, large=40, blank=28, bar=8, swept=.55, electric=1, current=.2), "Two of everything, hung in the tank where the fuel keeps them cool."),
    "pumpbody_heavy": ("Heavy Pump Body", 7, "7 iron, 2 copper", dict(case=7, up=4, down=4, count=1, small=28, large=48, blank=38, bar=10, swept=.80, electric=1, current=.25), "Cast iron, and the size of a loaf. For trucks, and people who think like them."),
    "pumprotor_vane": ("Vane Rotor", 1, "1 iron, 1 copper", dict(ROTORS, flows=1, loses=.055, hum=.4), "Little paddles that slide in and out as it turns."),
    "pumprotor_gerotor": ("Gear-in-Gear Rotor", 1, "1 iron, 1 iron_gear", dict(ROTORS, flows=.94, loses=.022, hum=.8), "One gear inside another with a tooth too many. It squeezes hard, doesn't mind pressure, and whines."),
    "pumprotor_turbine": ("Turbine Rotor", 1, "2 iron, 1 gold", dict(ROTORS, flows=1.22, loses=.085, hum=.15), "Flings it round and out. Moves the most, quietly, as long as it hasn't much to push against."),
    "pumpmotor_lever": ("Rocker Arm Drive", 1, "2 iron", dict(drive=1, turns=1), "An arm that rides on the camshaft, for a mechanical pump. No wires."),
    "pumpmotor_brushed": ("Brushed Pump Motor", 1, "1 iron, 2 copper, 1 redstone", dict(drive=2, turns=1, current=.12), "Two carbon brushes and a lot of wire. It gets there."),
    "pumpmotor_brushless": ("Brushless Pump Motor", 1, "2 iron, 2 copper, 2 redstone, 1 gold", dict(drive=2, turns=1.28, current=.08), "Turns faster, on less, and there's nothing in it to wear out."),
    "strainer_sock": ("Sock Strainer", 1, "1 wool", dict(flows=1, clogs=1), "A sock. It keeps the big bits out."),
    "strainer_fine": ("Fine Fuel Filter", 1, "1 iron, 2 paper", dict(flows=.92, clogs=.35), "Folded paper in a can. Almost nothing gets past it, and it slows the fuel down a little."),
    # ---- from the tank to the engine ----
    "fuelline_rubber": ("Rubber Fuel Line", 1, "2 slime", dict(LINES, bars=4.2), "Hose off a roll, and clips. It weeps when the pressure gets up."),
    "fuelline_steel": ("Steel Fuel Line", 3, "3 iron", dict(LINES, bars=14), "Bent to go round everything, and clipped down every foot of the way."),
    "fuelline_nylon": ("Nylon Fuel Line", 1, "1 iron, 2 slime", dict(LINES, bars=8.5), "Light, black, and it clicks together."),
    "fuelline_braided": ("Braided Fuel Line", 2, "4 iron, 1 slime", dict(LINES, bars=26), "Stainless braid on the outside, and red and blue fittings to show you've spent some money."),
    # ---- tanks, cut and welded to size ----
    "fueltank_steel": ("Hand-Built Steel Tank", 12, "6 iron", dict(TANK, shell=1), "Folded out of sheet steel. As big as you like, as long as it fits."),
    "fueltank_aluminum": ("Hand-Built Aluminum Tank", 6, "5 iron, 3 copper", dict(TANK, shell=.42), "Less than half the weight of a steel one, and it shows off your welds."),
    "fueltank_plastic": ("Hand-Built Plastic Tank", 5, "3 iron, 4 slime", dict(TANK, shell=.34), "Sheets of white plastic, melted together at the edges. You can see how much is in it."),
    "fueltank_cell": ("Hand-Built Fuel Cell", 9, "5 iron, 4 slime, 1 gold", dict(TANK, shell=.62, foam=1, armor=.05), "A rubber bag full of foam in an aluminum box. It doesn't slosh and it doesn't burst. The foam takes up some of the room."),
    "fueltank_saddle": ("Hand-Built Saddle Tanks", 50, "2 iron_block, 2 iron", dict(TANK, shell=.62, saddle=1, rig=1), "One each side of a big rig, as long as you've the frame for. With steps, so you can climb up and look proud of them."),
}

KINDS = {
    "carb": ("intake", "Intakes"), "injection": ("intake", "Intakes"), "pumpbody": ("pump", "Fuel Pumps"), "fueltank": ("tank", "Fuel Tanks and Battery Packs"),
    "throats": ("throats", "Carburetor Throats"), "floatbowl": ("float_bowl", "Float Bowls"), "jets": ("jets", "Jets"), "squirter": ("squirter", "Squirters"),
    "airhorn": ("air_horns", "Air Cleaners and Horns"), "throttle": ("throttle", "Throttles"), "injector": ("injectors", "Injectors"), "fuelrail": ("fuel_rail", "Fuel Rails"),
    "regulator": ("regulator", "Pressure Regulators"), "pumprotor": ("pump_rotor", "Pump Rotors"), "pumpmotor": ("pump_motor", "Pump Drives"), "strainer": ("strainer", "Strainers and Filters"),
    "fuelline": ("fuel_lines", "Fuel Lines"),
}

# What the bench calls a page of bodies, and of tanks, which it lists by themselves.
CASES = {"carburetor_body": "Carburetor Bodies", "injection_body": "Fuel Injection", "pump_body": "Pump Bodies", "own_tank": "Tanks Built to Size"}

# What each is called with everything in it.
BUILT = {"carb_single": "Hand-Built One-Barrel Carburetor", "carb_double": "Hand-Built Two-Barrel Carburetor", "carb_four": "Hand-Built Four-Barrel Carburetor", "carb_sixpack": "Hand-Built Three Two-Barrels",
         "carb_each": "Hand-Built Side-by-Side Carburetors", "injection_throttle_body": "Hand-Built Throttle-Body Injection", "injection_port": "Hand-Built Port Injection",
         "injection_throttles": "Hand-Built Individual Throttles", "injection_direct": "Hand-Built Direct Injection", "injection_diesel": "Hand-Built Common Rail",
         "pumpbody_mechanical": "Hand-Built Mechanical Pump", "pumpbody_inline": "Hand-Built In-Line Pump", "pumpbody_twin": "Hand-Built Twin Pumps", "pumpbody_heavy": "Hand-Built Heavy Pump"}
