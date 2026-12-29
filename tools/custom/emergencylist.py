"""What makes a custom car a police car, a fire engine, an ambulance or a tow truck, in the same form as partslist.py's (which takes
these in with its own). The shapes are in tools/models/custom_emergency.py, under the same ids.

These stats mean something only here (com.reiko.cars.emergency):

  duty       which crew it's for, and so that it's on the Parts Bench's Emergency page: 1 police, 2 fire, 3 ambulance, 4 towing, 5 any of them
  emergency  1 for lamps that flash with the light bar's; `flash` is what color those on its left and right come in, twelve bits each
  beat       how a light bar flashes: 1 LEDs, 2 lamps that turn, 3 one lamp that turns, 4 pods that turn, 5 amber and slow
  inside     1 for a light bar behind the windshield, which needs no roof
  siren      which siren: 1 electronic, 2 two-tone, 3 one that winds up, 4 electronic with a rumbler, 5 cranked by hand
  volume     how far off it's heard, in sixteens of blocks
  water      buckets of water a fire pump's tank holds         jet      how hard a water gun throws, in blocks a tick
  front      1 for a gun on the front bumper
  aid        what's in the back: 1 a first aid locker, 2 a stretcher, 3 a stretcher and life support, 4 a cell
  radar      1 for one that reads speeds, 2 for one that reads plates too
  letters    which lettering: 1 police, 2 fire, 3 ambulance, 4 towing
  lifts      1 for tow gear that lifts anything there is       under    1 for tow gear that goes on whatever's on the truck's back
  hauls      1 for a rear body that carries a whole car        slot     1 for a rear body with a gap for a pump
  truck      1 for what only goes on trucks and big rigs, with room for it at the back:    bed, bed_most   from how many pixels to how many
"""
BLUE_RED, RED_RED, RED_WHITE, AMBER = 0x25FF22, 0xF22F22, 0xF22FFF, 0xFA1FA1

PARTS = {
    # ---- light bars ----
    "lightbar_patrol": ("Patrol Light Bar", 9, "4 iron, 4 glass, 6 quartz, 3 redstone", dict(duty=5, emergency=1, beat=1, tint=1, paint=BLUE_RED, flash=BLUE_RED, current=.012), "LEDs all the way round, in two colors. Dye either side. K turns it on."),
    "lightbar_rotators": ("Twin Rotator Bar", 14, "5 iron, 4 glass, 2 glowstone, 1 iron_gear", dict(duty=5, emergency=1, beat=2, tint=1, paint=RED_RED, flash=RED_RED, current=.018), "Two big domes on a chrome bar, with lamps that really turn in them. Dye either side."),
    "lightbar_gumball": ("Gumball Beacon", 4, "2 iron, 2 glass, 1 glowstone, 1 redstone", dict(duty=5, emergency=1, beat=3, tint=1, paint=RED_RED, flash=RED_RED, current=.008), "One round lamp in the middle of the roof, as it was done in 1960."),
    "lightbar_vee": ("V Light Bar", 13, "4 iron, 6 glass, 3 glowstone, 2 iron_gear", dict(duty=5, emergency=1, beat=4, tint=1, paint=BLUE_RED, flash=BLUE_RED, current=.02), "Seven turning pods in a V, so some of them always face you."),
    "lightbar_visor": ("Hidden Visor Lights", 2, "2 iron, 2 glass, 4 quartz, 3 redstone", dict(duty=5, emergency=1, beat=1, inside=1, tint=1, paint=BLUE_RED, flash=BLUE_RED, current=.008), "Behind the top of the windshield, where nobody sees it till it's behind them. Needs no roof."),
    "lightbar_tow": ("Amber Arrow Bar", 10, "4 iron, 4 glass, 3 quartz, 2 yellow, 3 redstone", dict(duty=5, emergency=1, beat=5, tint=1, paint=AMBER, flash=AMBER, current=.012), "Slow amber flashes, and a row of arrows at the back that points the traffic round you."),
    # ---- sirens ----
    "siren_electronic": ("Electronic Siren", 4, "4 iron, 2 copper, 4 redstone", dict(duty=5, siren=1, volume=6, current=.01), "Wail, yelp and phaser, out of two speakers behind the bumper. Hold K for it, H changes its tune."),
    "siren_two_tone": ("Two-Tone Horns", 6, "4 iron, 2 copper, 2 redstone", dict(duty=5, siren=2, volume=6, current=.01), "Two trumpets, a fourth apart. H changes how fast they take turns."),
    "siren_growler": ("Growler Siren", 11, "6 iron, 2 iron_gear, 2 copper", dict(duty=5, siren=3, volume=8, current=.03), "A chrome drum with a fan in it. It takes its time winding up, and longer to forgive you."),
    "siren_rumbler": ("Rumbler Siren", 9, "6 iron, 3 copper, 5 redstone, 1 gold", dict(duty=5, siren=4, volume=8, current=.02), "Everything the electronic one does, and two bass drivers that people feel before they hear."),
    "siren_hand": ("Hand-Cranked Siren", 5, "4 iron, 1 iron_gear, 1 stick", dict(duty=5, siren=5, volume=5, current=0), "No battery and no wires. Turn the handle, and turn it faster."),
    # ---- police ----
    "radar_gun": ("Speed Radar", 2, "2 iron, 2 copper, 4 redstone, 1 quartz", dict(duty=1, radar=1), "Reads the speed of whatever's ahead or behind, and shows it on the dashboard."),
    "radar_plates": ("Plate Reader", 3, "2 iron, 2 copper, 4 redstone, 1 quartz, 1 gold", dict(duty=1, radar=2), "Reads speeds and plates, and speaks up about a car that's due for a tow, or a driver who shouldn't be driving."),
    "bumper_front_push": ("Push Bumper", 38, "11 iron, 1 slime, 2 quartz, 1 redstone", dict(duty=1, armor=.18, emergency=1, flash=BLUE_RED), "Steel and rubber ahead of the grille, for moving what won't move. The two lamps in it flash with the light bar."),
    "rescue_cell": ("Holding Cell", 62, "10 bars, 4 iron, 1 iron_gear", dict(duty=1, aid=4), "A bench and bars, in the back of a wagon, a van or a pickup. Right-click it to put whoever's nearest in, on a lead or not."),
    # ---- fire ----
    "rear_pumper": ("Fire Pumper Body", 210, "2 iron_block, 10 iron, 6 wool, 2 iron_gear", dict(duty=2, rows=4, drag=.05, truck=1, bed=22, slot=1, emergency=1, flash=RED_WHITE), "Roll-up lockers, a ladder and a bed of hose, with a gap behind the cab for a pump. Four rows of storage. For trucks."),
    "pumper_midship": ("Midship Pump", 190, "1 iron_block, 6 iron, 4 iron_gear, 4 gold, 3 copper", dict(duty=2, water=120, truck=1, bed=22), "A wall of gauges and couplings and 120 buckets of water. It stands in a Fire Pumper Body."),
    "pumper_skid": ("Skid Pump", 85, "8 iron, 2 iron_gear, 2 bucket, 2 copper", dict(duty=2, water=40), "A tank, a pump and a reel of hose that drop into any pickup's bed or onto a flat deck. 40 buckets."),
    "gun_deck": ("Deck Water Gun", 34, "6 iron, 2 gold, 1 iron_gear, 1 red", dict(duty=2, jet=1.45), "On a pipe up out of the pump. Press G in the seat, look where you want it, and hold the left mouse button."),
    "gun_bumper": ("Bumper Water Gun", 18, "4 iron, 1 gold, 1 iron_gear, 1 red", dict(duty=2, jet=1.15, front=1), "Out on the front bumper, and aimed the same way. It drinks from the pump's tank."),
    "bumper_front_fire": ("Fire Engine Bumper", 58, "14 iron, 1 wool, 1 redstone", dict(duty=2, armor=.2, emergency=1, flash=RED_WHITE), "Chrome, as deep as a doorstep, with a hose in a trough and a flasher at each corner."),
    # ---- ambulance ----
    "rear_ambulance": ("Ambulance Box", 230, "2 iron_block, 12 iron, 4 glass, 2 white", dict(duty=3, rows=3, drag=.09, opens=3, truck=1, bed=22, bed_most=40, emergency=1, flash=RED_WHITE), "A room on wheels, with double doors and a lamp in every corner. Three rows of storage. For trucks."),
    "rescue_first_aid": ("First Aid Locker", 8, "3 iron, 4 wool, 2 honeycomb, 1 white", dict(duty=3, aid=1), "Bandages and splints. It sees to everybody aboard, a little at a time."),
    "rescue_stretcher": ("Stretcher", 24, "5 iron, 4 wool, 2 leather, 4 slime", dict(duty=3, aid=2, bed=21), "Right-click it to load the nearest patient, or sneak and right-click to lie down yourself. Heals slowly."),
    "rescue_life_support": ("Life Support", 46, "8 iron, 4 wool, 2 copper, 4 redstone, 1 gold, 1 glass", dict(duty=3, aid=3, bed=21, current=.01), "A stretcher with oxygen, a drip and a wall of machines. Heals fast, and cures poison, wither and hunger."),
    # ---- tow trucks ----
    "rear_wrecker": ("Wrecker Body", 160, "1 iron_block, 12 iron, 4 chain", dict(duty=4, rows=4, drag=.05, truck=1, bed=22, emergency=1, flash=AMBER), "Steel toolboxes either side of a tread plate deck, for a boom to stand on. Four rows of storage. For trucks."),
    "rear_rollback": ("Rollback Deck", 320, "4 iron_block, 8 iron, 4 iron_gear, 2 piston, 2 chain", dict(duty=4, drag=.04, truck=1, bed=60, carry=.5, hauls=1, lamps=7.8, emergency=1, flash=AMBER), "A steel deck as long as a car. Press G and it winches one up its ramp, and carries it off with all four wheels off the ground. For big rigs."),
    "tow_wheel_lift": ("Wheel Lift", 95, "8 iron, 1 piston, 2 iron_gear, 1 yellow", dict(duty=4, hoist=1, under=1), "Just the arm, from underneath, so it goes on whatever's on the truck's back."),
    "tow_rotator": ("Rotator Boom", 390, "5 iron_block, 4 iron_gear, 1 gold_gear, 3 piston, 4 chain", dict(duty=4, hoist=1, lifts=1, rotator=1), "Fifty tons of boom on a turntable. It picks up trucks, buses, and other tow trucks. For the Heavy Hauler and big rigs."),
    "bumper_rear_chevron": ("Chevron Step Bumper", 30, "8 iron, 1 red, 1 yellow", dict(duty=5, armor=.1, emergency=1, flash=RED_WHITE), "Red and yellow stripes nobody runs into twice, and somewhere to stand."),
    # ---- lettering ----
    "graphics_police": ("Police Lettering", 1, "1 iron, 1 white, 1 black, 1 paper", dict(duty=1, letters=1), "White doors with POLICE on them, and a radio antenna. Unbolt it and it's nobody's business again."),
    "graphics_fire": ("Fire Department Lettering", 1, "1 iron, 1 white, 1 gold, 1 paper", dict(duty=2, letters=2), "A white belt edged in gold, FIRE RESCUE, and a radio antenna."),
    "graphics_rescue": ("Ambulance Lettering", 1, "1 iron, 1 blue, 1 yellow, 1 paper", dict(duty=3, letters=3), "Checks down both sides, AMBULANCE on them, and a radio antenna."),
    "graphics_tow": ("Towing Lettering", 1, "1 iron, 1 yellow, 1 black, 1 paper", dict(duty=4, letters=4), "Diagonal stripes, 24 HR TOWING, and a CB antenna."),
}

KINDS = {
    "siren": ("siren", "Sirens"), "pumper": ("fire_pump", "Fire Pumps"), "gun": ("water_gun", "Water Guns"), "rescue": ("rescue", "Stretchers, First Aid and Cells"),
    "radar": ("radar", "Radar"), "graphics": ("graphics", "Lettering"),
}
