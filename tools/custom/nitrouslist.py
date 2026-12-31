"""Nitrous to build up by hand: bottles, what goes in them, the lines, up to three stages with their solenoids and jets, what fires them, and purges. More of
partslist.py's parts, as it has them. The shapes are in tools/models/custom_nitrous.py, and what the numbers mean is at the top of partslist.py."""

# How much of a number the sizes of what's made on a Nitrous Bench take up: a bottle's, a pair of jets', a line's, and what a controller's set to.
BOTTLE, JETS, LINES, SET = dict(up=32767), dict(up=16383), dict(up=5), dict(up=33554432)
BLUE, CARBON = dict(paint=0x2A5CC8), dict(paint=0x2C2F36)

PARTS = {
    # ---- bottles, rolled to size ----
    "nosbottle_steel": ("Steel Nitrous Bottle", 7, "4 iron, 1 copper", dict(BOTTLE | BLUE, case=8, shell=1, bursts=1330), "As big as you like, as long as it fits. Steel's heavy, and doesn't mind being dropped."),
    "nosbottle_aluminum": ("Aluminum Nitrous Bottle", 4, "4 iron, 3 copper", dict(BOTTLE | BLUE, case=8, shell=.56, bursts=1330), "What most of them are made of. You can carry two at a time and look strong."),
    "nosbottle_carbon": ("Carbon-Wrapped Bottle", 3, "4 iron, 2 copper, 3 string, 1 gold", dict(BOTTLE | CARBON, case=8, shell=.36, bursts=1500), "A thin liner with miles of carbon thread wound round it. Light, strong, and it cost you."),
    "bottlevalve_brass": ("Brass Bottle Valve", 1, "2 copper", dict(lets=300), "A handle on top. Lefty loosey."),
    "bottlevalve_highflow": ("High-Flow Bottle Valve", 1, "2 copper, 1 iron, 1 gold", dict(lets=700), "The hole through it's twice as big, and so is what comes out."),
    "bottlevalve_remote": ("Remote Bottle Valve", 2, "2 copper, 2 iron, 2 redstone", dict(lets=520, shuts=1, current=.05), "An electric motor turns it. If a line lets go it shuts by itself, and you keep what's left."),
    "siphon_straight": ("Straight Siphon Tube", 1, "1 copper", dict(leaves=.22), "A straw to the bottom of the bottle. When it's nearly empty and you're pulling hard, the bottom isn't where the liquid is."),
    "siphon_bent": ("Bent Siphon Tube", 1, "1 copper, 1 iron", dict(leaves=.09), "The end's bent toward the back, which is where it all goes when you put your foot down."),
    "siphon_swinging": ("Swinging Pickup", 1, "1 copper, 1 iron, 1 slime", dict(leaves=.02), "A weight on a bit of hose. It goes wherever the liquid goes, and gets the last drop."),
    "bottlewarmer_blanket": ("Bottle Blanket", 1, "3 wool", dict(keeps=1), "A quilted jacket. It keeps a warm bottle warm for longer, and it's got snaps."),
    "bottlewarmer_heater": ("Bottle Heater", 1, "1 wool, 2 copper, 2 redstone", dict(warms=1, current=.35), "An electric blanket with a thermostat. It holds the bottle just where it works best, for as long as the battery does."),
    # ---- from there to the engine ----
    "nosline_nylon": ("Nylon Nitrous Line", 1, "1 iron, 2 slime", dict(LINES, bars=1130, slow=1.25, keeps=.7), "Cheap, blue, and easy to bend. On a hot day there's more in it than it likes."),
    "nosline_braided": ("Braided Nitrous Line", 2, "4 iron, 1 slime", dict(LINES, bars=2600, slow=1, keeps=1), "Steel braid outside, slippery inside, and a blue fitting on each end."),
    "nosline_hard": ("Hard Nitrous Line", 2, "4 iron, 1 copper", dict(LINES, bars=3600, slow=.8, keeps=1.6), "Stainless tube, bent to go round everything. What's in it stays cold, and stays liquid."),
    # ---- stages ----
    "nosstage_dry": ("Dry Nozzle", 1, "2 iron, 1 copper", dict(case=9, dry=1, most=130), "Sprays nitrous and nothing else. The fuel for it has to come from the injectors, or from a diesel's smoke."),
    "nosstage_fogger": ("Fogger Nozzle", 1, "2 iron, 2 copper", dict(case=9, most=200), "One nozzle, two hoses: nitrous blows the fuel into a mist on the way past."),
    "nosstage_plate": ("Spray Plate", 2, "3 iron, 2 copper", dict(case=9, most=375, spreads=.05), "Goes in under the intake, with two bars across it full of tiny holes."),
    "nosstage_direct": ("Direct Port Nozzles", 3, "4 iron, 4 copper, 1 gold", dict(case=9, most=700, each=1), "A nozzle for every cylinder, and a spider's nest of little pipes to feed them. Jets that small add up."),
    "nossolenoid_small": ("Small Nitrous Solenoid", 1, "1 iron, 1 copper, 1 redstone", dict(lets=160, current=.05), "An electric tap. It's shut, and then it isn't."),
    "nossolenoid_big": ("Big Nitrous Solenoid", 1, "2 iron, 2 copper, 1 redstone", dict(lets=360, current=.08), "Opens a bigger hole against the same thousand pounds of push. Click."),
    "nossolenoid_race": ("Race Nitrous Solenoid", 1, "2 iron, 2 copper, 2 redstone, 1 gold", dict(lets=750, current=.12), "As big as your fist, and it takes all of that to hold it open."),
    "gassolenoid_brass": ("Brass Fuel Solenoid", 1, "2 copper, 1 redstone", dict(lets=230, current=.04), "The red one. It opens when the blue one does, and it had better."),
    "gassolenoid_race": ("Race Fuel Solenoid", 1, "2 copper, 1 iron, 1 redstone, 1 gold", dict(lets=750, current=.08), "Fuel for as much nitrous as anybody could want. More than anybody should."),
    "nosjets_brass": ("Brass Nitrous Jets", 1, "2 copper", dict(JETS, mist=0), "Two little brass jets with a number on each. One for nitrous, one for fuel. Don't mix them up."),
    "nosjets_flared": ("Flared Steel Jets", 1, "1 iron, 1 copper", dict(JETS, mist=.04), "Cut so clean that it comes out as a fog and not a dribble. A bit more of it burns."),
    # ---- what fires it ----
    "noscontrol_button": ("Nitrous Button", 1, "1 iron, 1 red, 1 redstone", dict(), "A red button. Every stage goes at once, whatever the engine happens to be doing."),
    "noscontrol_stages": ("Stage Controller", 1, "2 iron, 1 glass, 3 redstone", dict(SET, window=1, stages=1, current=.02), "Waits till the engine's up to speed, and brings the stages in one after another."),
    "noscontrol_progressive": ("Progressive Controller", 1, "2 iron, 1 glass, 3 redstone, 1 gold", dict(SET, window=1, stages=1, ramps=1, current=.03), "All that, and it can bring them in gently. Your tires will write to thank you."),
    # ---- clearing the lines ----
    "purge_cowl": ("Cowl Purge", 1, "2 copper, 1 redstone", dict(purge=1), "Two little pipes in front of the windshield. It clears the gas out of the lines, and it looks like the car's angry."),
    "purge_fender": ("Fender Purge", 1, "2 copper, 1 redstone", dict(purge=2), "Out of the side, behind each front wheel. Mind the paint of whoever's in the next lane."),
    "purge_tower": ("Purge Stacks", 2, "2 iron, 3 copper, 1 redstone", dict(purge=3), "Two polished stacks at the back of the hood that blow a cloud as tall as a house."),
    "purge_lit": ("Lit Cowl Purge", 1, "2 copper, 2 redstone, 1 glowstone", dict(purge=1, lit=1, tint=1, paint=0x46A0FF), "A lamp in the end of each pipe colors the whole cloud. Dye it to choose the color."),
}

KINDS = {
    "nosbottle": ("nitrous", "Nitrous"), "bottlevalve": ("bottle_valve", "Bottle Valves"), "siphon": ("siphon", "Siphon Tubes"), "bottlewarmer": ("bottle_warmer", "Bottle Warmers"),
    "nosline": ("nitrous_lines", "Nitrous Lines"), "nosstage": ("nitrous_stage", "Nitrous Stages"), "nossolenoid": ("nitrous_solenoid", "Nitrous Solenoids"),
    "gassolenoid": ("stage_fuel_solenoid", "Fuel Solenoids"), "nosjets": ("stage_jets", "Nitrous Jets"), "noscontrol": ("nitrous_controller", "Nitrous Controllers"),
    "purge": ("purge", "Purge Kits"),
}

# What the bench calls a page of bottles, and of what sprays it, which it lists by themselves.
CASES = {"nitrous_bottle": "Nitrous Bottles", "stage_body": "Nozzles and Plates"}

# What each is called with everything in it.
BUILT = {"nosbottle_steel": "Hand-Built Steel Bottles", "nosbottle_aluminum": "Hand-Built Aluminum Bottles", "nosbottle_carbon": "Hand-Built Carbon Bottles",
         "nosstage_dry": "Hand-Built Dry Shot", "nosstage_fogger": "Hand-Built Fogger", "nosstage_plate": "Hand-Built Spray Plate", "nosstage_direct": "Hand-Built Direct Port"}
