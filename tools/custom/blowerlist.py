"""Superchargers to build up by hand, and the pulleys and belts that turn them: more of partslist.py's parts, as it has them. The shapes are in
tools/models/custom_blower.py, and what the numbers mean is here, since there's nothing else like them:

  sort     how a case blows: 0 a pair of rotors, 1 a pair of screws, 2 a wheel on gears
  small, large, blank   the rotors that go in it, in inches (or a wheel, in millimeters), and how long they are as they come
  tall     how high it stands over the engine, in pixels
  inch     litres of air for each inch of rotor, each time round          steps    how many times a wheel goes round for each turn of the pulley
  turns    the revs it's good for                      whirls   how much of that something in it is good for (1)
  rubs     how hard it is to turn (1)                  slack    thousandths of an inch the rotors move about in their bearings, flat out
  grows    thousandths they grow for each hundred degrees                 soft     1 if they can touch without coming to harm
  slips    how much air gets back past them (1)        whines   how loud it is about it, 0 to 1
  snout    the horsepower its drive shaft takes        rests    1 if a clutch lets it stand still when there's no call for it
  soaks, core   as an intercooler has them (turbolist.py)
  saves    how much less it drinks when it's only going along, as a share                         panel    1 if it lets a backfire out
  bites    how well a belt holds on to a pulley (1)    carries  the horsepower a belt takes       teeth    1 for one that can't slip, and snaps
"""

# How many sizes there are of what's made on a Blower Bench (com.reiko.cars.blower.RotorCut and Pulleys).
CUT, CRANK, BLOWER = dict(up=524287), dict(up=41), dict(up=61)

PARTS = {
    # ---- what a supercharger's built up from ----
    "blowercase_compact": ("Compact Supercharger Case", 9, "6 iron, 1 copper", dict(case=5, sort=0, small=4, large=9, blank=6, inch=.21, tall=2.7, turns=15000, heat=.28), "Sits down in the middle of the engine and gives a small one the lungs of a bigger one."),
    "blowercase_big": ("Big Supercharger Case", 24, "12 iron, 2 copper", dict(case=5, sort=0, small=8, large=16, blank=9, inch=.36, tall=3.6, turns=10500, heat=.32), "They came off diesel buses to begin with. Then somebody put one on a hot rod, and cut a hole in the hood."),
    "blowercase_screw": ("Twin-Screw Supercharger Case", 14, "8 iron, 2 copper, 1 gold_gear", dict(case=5, sort=1, small=5, large=12, blank=7, inch=.28, tall=2.9, turns=17000, heat=.24), "Two screws that wind into each other and squeeze the air on the way. Cooler than rotors, and fussier to make."),
    "blowercase_head": ("Centrifugal Supercharger Head", 8, "5 iron, 1 copper", dict(case=5, sort=2, small=45, large=96, blank=63, steps=8, turns=15000, heat=.22), "Half a turbo, on a gearbox instead of the exhaust. It hangs off the front, takes a turbo's compressor wheel, and pulls harder the faster you go."),
    "blowerbearings_ball": ("Supercharger Bearings", 1, "2 iron", dict(rubs=1, slack=1), "A ball bearing at each end of each shaft. Oil them and forget them."),
    "blowerbearings_angular": ("Angular Contact Bearings", 1, "2 iron, 1 gold", dict(rubs=.94, slack=.45, whirls=1.08), "Set against each other in pairs, so nothing moves that shouldn't. Rotors can run closer in these."),
    "blowerbearings_ceramic": ("Ceramic Supercharger Bearings", 1, "2 iron, 4 quartz, 1 gold", dict(rubs=.72, slack=.6, whirls=1.18), "Light glass balls, and hardly any drag. They don't mind being hurried."),
    "blowerrotors_cast": ("Cast Rotors", 6, "5 iron", dict(CUT, grows=4.2), "Poured, and finished by hand. They grow a good bit when they're hot, so leave them room."),
    "blowerrotors_billet": ("Billet Rotors", 5, "6 iron, 1 gold_gear", dict(CUT, grows=3.4, whirls=1.12), "Cut from one solid bar each. Truer, tougher, and a joy to look at for the week before they're bolted in."),
    "blowerrotors_magnesium": ("Magnesium Rotors", 3, "4 iron, 3 quartz, 1 gold", dict(CUT, grows=5.4, whirls=1.24, rubs=.7), "Next to nothing to turn, and they'll take any speed. They grow like bread in an oven."),
    "blowerrotors_coated": ("Coated Rotors", 6, "6 iron, 3 kelp, 1 gold", dict(CUT, grows=4.0, soft=1, slips=.8), "Dipped in something slippery that wears itself to fit. They can touch, and nobody's upset."),
    "blowergears_helical": ("Helical Timing Gears", 2, "2 iron, 1 iron_gear", dict(whines=.25), "Keep the two halves of it from ever meeting. Cut on a slant, so they do it quietly."),
    "blowergears_straight": ("Straight-Cut Timing Gears", 2, "2 iron, 2 iron_gear", dict(whines=1, rubs=.88, whirls=1.06), "Less drag, and a howl you can hear from the next village. That's half the reason to have one."),
    "blowergears_hardened": ("Ground Timing Gears", 2, "3 iron, 1 gold_gear", dict(whines=.45, rubs=.92, whirls=1.22), "Hardened, then ground to a mirror. They stand more speed than the rest of it does."),
    "blowernose_plain": ("Drive Snout", 3, "3 iron", dict(snout=125), "A shaft in a tube, with a pulley to go on the end of it."),
    "blowernose_heavy": ("Heavy Drive Snout", 6, "5 iron, 1 gold_gear", dict(snout=560), "Twice as thick, with a bearing right behind the pulley. For belts as wide as your hand."),
    "blowernose_clutch": ("Clutched Drive Snout", 5, "4 iron, 4 redstone, 2 copper", dict(snout=165, rests=1), "A magnet in the pulley lets go when you're taking it easy, and clicks in when you put your foot down."),
    "blowerbase_plain": ("Blower Manifold", 6, "4 iron", dict(), "What it stands on. The air goes down through the middle and off to the cylinders."),
    "blowerbase_cooled": ("Cooled Blower Manifold", 9, "4 iron, 4 copper, 1 redstone", dict(soaks=.55, core=420), "There's a little radiator in the floor of it, with cold water going round. The boost comes out a good deal cooler."),
    "blowerbase_race": ("Ice Tank Manifold", 14, "5 iron, 7 copper, 2 ice", dict(soaks=.78, core=900), "The same, with a bigger core and a tank of ice water. What comes out would keep a fish fresh."),
    "blowerbypass_vacuum": ("Bypass Valve", 1, "1 iron, 1 copper", dict(saves=.7), "Lets the air go round and round when you're only cruising, so it isn't pushing against anything. Easier on fuel."),
    "blowerbypass_panel": ("Burst Panel", 1, "2 iron, 4 nugget", dict(panel=1), "A thin sheet that gives way when the engine coughs back up the pipes. Far cheaper than a new supercharger."),
    "blowerbypass_race": ("Race Bypass", 2, "3 iron, 1 copper, 1 gold", dict(saves=.55, panel=1), "A valve and a burst panel in one, held shut by springs. Heavier than either, and worth it."),
    # ---- what turns it ----
    "crankpulley_steel": ("Steel Crank Pulley", 6, "4 iron", dict(CRANK, bites=1), "Goes on the end of the crankshaft. The bigger it is, the faster it turns everything else."),
    "crankpulley_billet": ("Billet Crank Pulley", 3, "4 iron, 1 gold", dict(CRANK, bites=1.05, spin=.01), "Mostly holes. The engine's glad of the difference."),
    "crankpulley_gritted": ("Gritted Crank Pulley", 5, "4 iron, 1 diamond", dict(CRANK, bites=1.35), "Diamond dust baked onto the face of it. Belts hold on tight, and don't live as long."),
    "blowerpulley_steel": ("Steel Blower Pulley", 2, "2 iron", dict(BLOWER, bites=1), "The small end of it. Turn it down and the rotors go round quicker: that's where boost comes from."),
    "blowerpulley_billet": ("Billet Blower Pulley", 1, "2 iron, 1 gold", dict(BLOWER, bites=1.05, spin=.005), "Lighter, and it shines."),
    "blowerpulley_gritted": ("Gritted Blower Pulley", 2, "2 iron, 1 diamond", dict(BLOWER, bites=1.35), "Rough enough to file your nails on. For little pulleys that belts would sooner slide over."),
    "blowerbelt_ribbed": ("Ribbed Blower Belt", 1, "1 slime, 2 kelp", dict(carries=62), "Six ribs, like the one that turns the alternator. Ask too much of it, and it squeals and slides."),
    "blowerbelt_wide": ("Wide Ribbed Belt", 1, "2 slime, 3 kelp, 1 string", dict(carries=135), "Ten ribs and a tensioner with a stiff spring. It'll still slip before it breaks."),
    "blowerbelt_toothed": ("Toothed Blower Belt", 2, "3 slime, 4 kelp, 2 string", dict(carries=300, teeth=1, whines=.35), "Teeth, so it can't slip. When it's had enough, it goes all at once."),
    "blowerbelt_race": ("Three-Inch Race Belt", 3, "4 slime, 5 kelp, 2 chain", dict(carries=680, teeth=1, whines=.5), "As wide as a saw blade, and nobody stands next to it."),
}

KINDS = {
    "blowercase": ("boost", "Turbos and Superchargers"), "blowerbearings": ("blower_bearings", "Supercharger Bearings"), "blowerrotors": ("blower_rotors", "Rotors"),
    "blowergears": ("blower_gears", "Timing Gears"), "blowernose": ("blower_nose", "Drive Snouts"), "blowerbase": ("blower_base", "Blower Manifolds"),
    "blowerbypass": ("blower_bypass", "Bypasses and Burst Panels"), "crankpulley": ("crank_pulley", "Crank Pulleys"), "blowerpulley": ("blower_pulley", "Blower Pulleys"),
    "blowerbelt": ("blower_belt", "Blower Belts"),
}

# What the bench calls a page of cases, which it lists by themselves.
CASES = {"blower_case": "Supercharger Cases"}

# What each is called with everything in it.
BUILT = {"blowercase_compact": "Hand-Built Compact Supercharger", "blowercase_big": "Hand-Built Big Supercharger", "blowercase_screw": "Hand-Built Twin-Screw Supercharger",
         "blowercase_head": "Hand-Built Centrifugal Supercharger"}
