"""Gearboxes, drivelines and axles to build up by hand, and computers to run an engine with: more of partslist.py's parts, as it has them.
The shapes are in tools/models/custom_gears.py, and what the numbers mean is at the top of partslist.py."""

GEARS = dict(up=38)  # the drive gear's teeth, once it's been cut (com.reiko.cars.gears.Teeth)
WEARS = dict(up=100)  # how worn it is, in hundredths

PARTS = {
    # ---- gearboxes: a case, and what goes in it ----
    "gearcase_4": ("Four-Speed Gearbox Case", 19, "7 iron", dict(case=1, speeds=4, holds=520), "Cast iron, and room for four gears. Short, so its shafts hardly bend."),
    "gearcase_5": ("Five-Speed Gearbox Case", 17, "6 iron, 1 copper", dict(case=1, speeds=5, holds=600), "Aluminum, and room for five gears, each cut to the ratio you want."),
    "gearcase_6": ("Six-Speed Gearbox Case", 20, "7 iron, 2 copper", dict(case=1, speeds=6, holds=760), "Room for six. Stack them close, or make the last one long and quiet."),
    "gearcase_dog": ("Sequential Gearbox Case", 18, "7 iron, 1 gold_gear", dict(case=1, speeds=6, sequential=1, holds=1250), "Magnesium, with a drum that turns one notch at a time. Up and down without the clutch."),
    "gearcase_heavy": ("Heavy Eight-Speed Case", 62, "2 iron_block, 2 iron", dict(case=1, speeds=8, carry=.28, holds=1700), "Big enough for a semi, and it takes eight gears to fill."),
    "gearbearings_ball": ("Ball Bearings", 3, "2 iron, 4 nugget", dict(holds=430, loss=.014), "They roll. Nobody's ever thought about them since."),
    "gearbearings_roller": ("Roller Bearings", 4, "3 iron, 1 iron_gear", dict(holds=950, loss=.011), "Tapered, so they hold the shafts from the side as well."),
    "gearbearings_ceramic": ("Ceramic Bearings", 2, "2 iron, 4 quartz, 1 gold", dict(holds=1350, loss=.004), "Spin one and go and have lunch. It'll still be going."),
    "gearshafts_forged": ("Forged Gearbox Shafts", 11, "3 iron, 1 iron_gear", dict(holds=440), "Input, main and counter. Good for an ordinary engine."),
    "gearshafts_alloy": ("Alloy Gearbox Shafts", 10, "4 iron, 1 iron_gear, 1 copper", dict(holds=850), "Nickel steel, with rolled splines."),
    "gearshafts_billet": ("Billet Gearbox Shafts", 9, "5 iron, 1 gold_gear", dict(holds=1500, spin=.01), "Turned out of a solid bar and drilled down the middle."),
    "gear_helical": ("Helical Gear Pair", 4, "1 iron_gear", dict(GEARS, holds=460, loss=.003), "Slanted teeth that slide into each other without a sound."),
    "gear_wide": ("Wide-Face Gear Pair", 6, "1 iron, 1 iron_gear", dict(GEARS, holds=880, loss=.004), "Half as wide again and shot-peened. Quiet, and hard to hurt."),
    "gear_straight": ("Straight-Cut Gear Pair", 4, "1 iron_gear, 1 gold", dict(GEARS, holds=1500, loss=.001, whine=1), "Square teeth, as race cars have. Everyone will hear which gear you're in."),
    "synchro_brass": ("Brass Synchros", 2, "2 copper, 1 iron", dict(WEARS), "They rub the gears up to speed before the teeth meet. Use the clutch, or they'll wear away."),
    "synchro_carbon": ("Carbon Synchros", 1, "1 iron, 4 coal, 1 gold", dict(WEARS, quick=1, lasts=2), "They bite sooner and last twice as long, so every shift's quicker."),
    "synchro_dog": ("Dog Rings", 2, "2 iron, 1 gold_gear", dict(WEARS, quick=1, dogs=1, lasts=4, jolts=.35), "Big square teeth and no synchros. Shift without the clutch, hard, and hear it clank."),
    "gearcover_stamped": ("Gearbox Cover", 2, "2 iron", dict(), "Keeps the oil in and the road out."),
    "gearcover_finned": ("Finned Gearbox Cover", 3, "2 iron, 2 copper", dict(chills=.1), "Fins and more oil. Cool gears take a tenth more before they give."),
    # ---- clutches ----
    "clutch_organic": ("Organic Clutch Disc", 3, "2 iron, 1 leather", dict(WEARS, bites=270, lasts=1), "Soft, smooth and forgiving. An ordinary engine is as much as it holds."),
    "clutch_kevlar": ("Kevlar Clutch Disc", 3, "2 iron, 1 leather, 1 string", dict(WEARS, bites=400, lasts=2, grabs=.2), "Nearly as smooth, and it lasts twice as long."),
    "clutch_ceramic": ("Ceramic Puck Clutch", 3, "2 iron, 3 brick, 1 copper", dict(WEARS, bites=620, lasts=1.4, grabs=.8), "Six pucks. It's either out or it's in, and your neck will know which."),
    "clutch_twin": ("Twin-Disc Carbon Clutch", 5, "3 iron, 6 coal, 1 gold_gear", dict(WEARS, bites=1000, lasts=2.2, grabs=.4), "Two discs where there was one. Holds what nothing else will."),
    "pressureplate_stock": ("Pressure Plate", 5, "3 iron", dict(clamps=1), "One big spring that squeezes the clutch."),
    "pressureplate_heavy": ("Heavy-Duty Pressure Plate", 6, "4 iron, 1 iron_gear", dict(clamps=1.35), "Squeezes a third harder."),
    "pressureplate_race": ("Race Pressure Plate", 5, "4 iron, 1 gold_gear", dict(clamps=1.7), "Holds on like a vise. So will your left leg."),
    # ---- drivelines: which wheels it goes to, and what takes it there ----
    "driveline_rear": ("Rear Driveline", 9, "3 iron", dict(case=2, traction=.8, loss=.008), "Yokes and a bearing. Give it a shaft and joints, and the back wheels are driven."),
    "driveline_front": ("Front Driveline", 12, "4 iron", dict(case=2, traction=.66, loss=.004, snow=.06), "Turns the front wheels by a short shaft each. Light, and it pulls itself through snow."),
    "driveline_all": ("All-Wheel Driveline", 24, "6 iron, 1 iron_gear", dict(case=2, both=1, traction=.96, loss=.012, rough=.25, snow=.12), "Goes to every wheel. It needs a transfer case to share the work out."),
    "driveline_four": ("Four-Wheel Driveline", 38, "9 iron, 1 iron_gear", dict(case=2, both=1, traction=.9, loss=.022, rough=.5, snow=.14, carry=.1), "A solid axle at the front, for trucks. It needs a transfer case, and with the right one it has low range."),
    "propshaft_steel": ("Steel Driveshaft", 14, "4 iron", dict(holds=430), "A tube, welded at both ends and balanced."),
    "propshaft_aluminum": ("Aluminum Driveshaft", 7, "3 iron, 3 copper", dict(holds=520, spin=.01), "Half the weight to spin up."),
    "propshaft_chromoly": ("Chromoly Driveshaft", 12, "5 iron, 2 coal", dict(holds=1150), "What drag cars have, and a hoop under it in case."),
    "propshaft_carbon": ("Carbon Fiber Driveshaft", 4, "2 iron, 8 coal, 1 gold", dict(holds=1000, spin=.025), "Weighs nothing. When it lets go it turns to string instead of coming through the floor."),
    "joints_cross": ("Universal Joints", 3, "2 iron", dict(holds=420, loss=.012), "A cross in a pair of yokes. Older than cars."),
    "joints_heavy": ("Heavy-Duty Universal Joints", 5, "3 iron, 1 iron_gear", dict(holds=1250, loss=.013), "Solid crosses, no grease holes to crack from."),
    "joints_cv": ("CV Joints", 4, "2 iron, 1 iron_gear, 1 slime", dict(holds=760, loss=.004), "Six balls in a cage. Smooth at any angle."),
    "transfer_chain": ("Chain Transfer Case", 22, "4 iron, 1 chain, 1 iron_gear", dict(splits=1, holds=460, loss=.018), "A wide chain to a second shaft. Quiet and light."),
    "transfer_planetary": ("Center Differential", 26, "5 iron, 2 iron_gear, 1 gold_gear", dict(splits=1, holds=900, loss=.016, turn=.03), "Lets the front and the back turn at their own speeds, so it still goes round corners."),
    "transfer_gear": ("Gear Transfer Case", 40, "8 iron, 3 iron_gear", dict(splits=1, holds=1200, loss=.032, low=2.7), "All gears, no chain, and a lever for low range."),
    "transfer_crawler": ("Crawler Transfer Case", 48, "10 iron, 5 iron_gear", dict(splits=1, holds=1300, loss=.042, low=4.2, carry=.02, rough=.02), "Low range, geared down again. It climbs like a tractor."),
    # ---- axles ----
    "axlehousing_iron": ("Iron Axle Housing", 21, "5 iron", dict(case=3, holds=620), "A pumpkin with a tube out of each side."),
    "axlehousing_aluminum": ("Aluminum Axle Housing", 13, "4 iron, 3 copper", dict(case=3, holds=560, turn=.01), "Less weight for the springs to hold down."),
    "axlehousing_heavy": ("Heavy-Duty Axle Housing", 34, "1 iron_block", dict(case=3, holds=1600, carry=.04), "Braced and welded, with bearings either side of the pinion."),
    "carrier_open": ("Open Carrier", 6, "2 iron, 1 iron_gear", dict(holds=520), "Lets the wheels turn as they like. So does one in the mud."),
    "carrier_clutch": ("Clutch-Pack Limited-Slip Carrier", 8, "3 iron, 1 iron_gear, 1 gold_gear", dict(slip=1, traction=.08, turn=.03, holds=700), "Clutches either side that drag the slow wheel along."),
    "carrier_helical": ("Helical Limited-Slip Carrier", 8, "3 iron, 3 iron_gear", dict(slip=1, traction=.07, turn=.05, holds=860), "Worm gears that bind before a wheel can spin. Nothing in it wears out."),
    "carrier_locker": ("Locking Carrier", 10, "4 iron, 2 iron_gear, 2 redstone", dict(slip=2, both=1, traction=.12, rough=.15, turn=-.03, holds=1000), "Open on the road, and locked at the press of a key off it. There's one for the front axle too."),
    "carrier_spool": ("Spool", 4, "4 iron", dict(slip=3, traction=.13, rough=.12, turn=-.10, holds=1800), "Not a differential at all: a solid lump. Both wheels, always."),
    "ringpinion_helical": ("Ring and Pinion", 8, "1 iron, 1 iron_gear", dict(up=17, holds=480, loss=.006), "The last gears before the wheels. Cut it for speed, or for getting there."),
    "ringpinion_wide": ("Wide Ring and Pinion", 11, "2 iron, 1 iron_gear", dict(up=17, holds=960, loss=.007), "More steel in every tooth."),
    "ringpinion_race": ("Race Ring and Pinion", 9, "2 iron, 1 gold_gear", dict(up=17, holds=1500, loss=.002, whine=.6), "Polished, treated, and as loud as it is strong."),
    "axleshafts_forged": ("Forged Axle Shafts", 9, "3 iron", dict(holds=440), "One to each wheel."),
    "axleshafts_chromoly": ("Chromoly Axle Shafts", 9, "4 iron, 2 coal", dict(holds=1000), "They twist a little before they'll break. That's what you want."),
    "axleshafts_drilled": ("Gun-Drilled Axle Shafts", 6, "5 iron, 1 gold_gear", dict(holds=1600, spin=.01), "Hollow down the middle, where the steel wasn't doing anything."),
    "diffcover_stamped": ("Differential Cover", 2, "2 iron", dict(), "Ten bolts and a gasket."),
    "diffcover_girdle": ("Girdle Differential Cover", 5, "3 iron, 1 copper", dict(chills=.15), "Finned, and it props the bearings up from behind. What's under it takes more."),
    # ---- computers ----
    "ecu_piggyback": ("Piggyback Computer", 1, "2 iron, 2 copper, 4 redstone", dict(maps=1, trims=5, plugs=1), "Clips in between the engine and what ran it before. No wiring, and small changes to the fuel and the spark."),
    "ecu_standalone": ("Standalone Computer", 2, "3 iron, 4 copper, 6 redstone, 1 quartz", dict(maps=1, trims=12, boosts=60, overs=10, launches=1, hears=1), "Runs the whole engine, any engine, once you've wired it up. Whatever you tell it."),
    "ecu_race": ("Race Computer", 1, "3 iron, 3 gold, 8 redstone, 2 quartz, 1 gold_gear", dict(maps=1, trims=20, boosts=120, overs=20, launches=1, hears=1, saves=1), "All that and a knock sensor that takes the spark back before it hurts. Mostly before."),
}

KINDS = {
    "gearcase": ("transmission", "Transmissions"), "driveline": ("drivetrain", "Drivetrains"), "axlehousing": ("differential", "Differentials"),
    "gearbearings": ("gear_bearings", "Gearbox Bearings"), "gearshafts": ("gear_shafts", "Gearbox Shafts"), "gear": ("gear_pair", "Gears"),
    "synchro": ("synchros", "Synchros and Dog Rings"), "gearcover": ("gear_cover", "Gearbox Covers"), "clutch": ("clutch", "Clutch Discs"),
    "pressureplate": ("pressure_plate", "Pressure Plates"), "propshaft": ("prop_shaft", "Driveshafts"), "joints": ("joints", "Driveshaft Joints"),
    "transfer": ("transfer_case", "Transfer Cases"), "carrier": ("carrier", "Differential Carriers"), "ringpinion": ("ring_pinion", "Ring and Pinions"),
    "axleshafts": ("axle_shafts", "Axle Shafts"), "diffcover": ("diff_cover", "Differential Covers"), "ecu": ("engine_computer", "Engine Computers"),
}

# What the bench calls a page of those that are built up from parts, which it lists by themselves (as it does engine blocks).
CASES = {"gearbox_case": "Gearbox Cases", "driveline": "Drivelines", "axle_housing": "Axle Housings"}

# What each case is called with everything in it.
BUILT = {
    "gearcase_4": "Four-Speed Gearbox", "gearcase_5": "Five-Speed Gearbox", "gearcase_6": "Six-Speed Gearbox", "gearcase_dog": "Six-Speed Sequential Gearbox", "gearcase_heavy": "Eight-Speed Heavy Gearbox",
    "driveline_rear": "Rear-Wheel Drive", "driveline_front": "Front-Wheel Drive", "driveline_all": "All-Wheel Drive", "driveline_four": "Four-Wheel Drive",
    "axlehousing_iron": "Iron-Cased Axle", "axlehousing_aluminum": "Aluminum-Cased Axle", "axlehousing_heavy": "Heavy-Duty Axle",
}
