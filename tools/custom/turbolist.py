"""Turbos to build up by hand, and what goes between one and the engine: more of partslist.py's parts, as it has them. The shapes are in
tools/models/custom_turbo.py, and what the numbers mean is at the top of partslist.py."""

# How many sizes there are of what's made on a Turbo Bench (com.reiko.cars.turbo.Sizes): a wheel has how well it's balanced in there too.
SIZED, PIPED, COOLED = dict(up=127), dict(up=10), dict(up=8)

PARTS = {
    # ---- what a turbo's built up from ----
    "turbocore_single": ("Turbo Core", 5, "3 iron, 1 copper", dict(case=4, turbos=1, small=36, large=78, blank=54, up=30, heat=.3), "The middle of a turbo, with a wheel to go on each end. How big is up to you."),
    "turbocore_twin": ("Twin Turbo Cores", 9, "5 iron, 2 copper", dict(case=4, turbos=2, small=30, large=60, blank=42, up=30, heat=.36), "Two little ones to share the work. Whatever goes in one goes in the other."),
    "turbocore_heavy": ("Heavy Turbo Core", 14, "8 iron, 2 copper", dict(case=4, turbos=1, small=66, large=120, blank=84, up=30, heat=.34), "For wheels the size of dinner plates. Made with trucks in mind, not that it stops anyone."),
    "turbobearings_journal": ("Journal Bearings", 1, "1 iron, 1 copper", dict(rubs=1, eats=1), "The shaft floats on oil, and that's all there is to it."),
    "turbobearings_ball": ("Ball Bearing Cartridge", 1, "2 iron, 6 nugget", dict(rubs=.78, eats=.92), "It spins up a fifth sooner, and wants less exhaust to do it."),
    "turbobearings_ceramic": ("Ceramic Turbo Bearings", 1, "2 iron, 4 quartz, 1 gold", dict(rubs=.62, eats=.86), "Balls you can see through. Blow on the wheel and it's still going when you've put the kettle on."),
    "turbinewheel_nickel": ("Nickel Turbine Wheel", 1, "2 iron, 1 copper", dict(SIZED, heavy=1, edge=1), "Cast to glow all day. The exhaust turns it, and it turns everything else."),
    "turbinewheel_aluminide": ("Light Turbine Wheel", 1, "2 iron, 2 quartz, 1 gold", dict(SIZED, heavy=.55, edge=.93), "Titanium and aluminum in the same crystal. Half the weight, and it doesn't care to be spun too fast."),
    "turbinewheel_highflow": ("High-Flow Turbine Wheel", 1, "3 iron, 1 gold", dict(SIZED, heavy=.9, edge=1.05, passes=1.2, eats=1.06), "Fewer blades with more sky between them, so more gets by at the top."),
    "compwheel_cast": ("Cast Compressor Wheel", 1, "2 iron", dict(SIZED, heavy=1, edge=1), "Aluminum out of a mold. It'll do."),
    "compwheel_billet": ("Billet Compressor Wheel", 1, "2 iron, 1 gold_gear", dict(SIZED, heavy=.85, edge=1.16, flows=1.08), "Cut from a solid bar, with thinner, longer blades. More air from the same size."),
    "compwheel_titanium": ("Titanium Compressor Wheel", 1, "3 iron, 2 quartz, 1 gold_gear", dict(SIZED, heavy=1.1, edge=1.34, flows=1.05), "It'll take a speed that turns the others to shrapnel."),
    "turbinehousing_tight": ("Tight Turbine Housing", 4, "3 iron", dict(passage=.48), "A narrow way round makes the exhaust hurry. Awake early, and out of breath early."),
    "turbinehousing_middling": ("Turbine Housing", 4, "3 iron, 1 copper", dict(passage=.63), "A bit of both. When in doubt, this one."),
    "turbinehousing_open": ("Open Turbine Housing", 5, "4 iron, 1 copper", dict(passage=.82), "Takes its time, and doesn't choke the engine for it."),
    "turbinehousing_huge": ("Huge Turbine Housing", 6, "5 iron, 1 copper", dict(passage=1.05), "Like shouting into a barn. For engines that make their living at the top."),
    "turbinehousing_twin_scroll": ("Twin-Scroll Turbine Housing", 6, "5 iron, 1 gold_gear", dict(passage=.82, eats=.82), "Two ways round, and the cylinders take turns with them: open at the top, and awake like a tight one. It wants four cylinders or more."),
    "compcover_plain": ("Compressor Cover", 2, "2 iron", dict(), "A snail with a hole in the middle."),
    "compcover_ported": ("Ported Compressor Cover", 2, "2 iron, 1 copper", dict(surges=.66, flows=.98, whistle=1), "A slot round the mouth lets spare air back round, so a big wheel doesn't choke on it. It whistles."),
    "compcover_mouth": ("Big-Mouth Compressor Cover", 2, "3 iron, 1 copper", dict(flows=1.05, surges=1.08, whistle=.5), "Polished, with a trumpet on the front. Don't leave your sleeves near it."),
    "wastegate_internal": ("Internal Wastegate", 1, "2 iron", dict(springs=7, adds=8, lets=330), "A flap in the housing, and a can with a spring in it. Seven pounds, and up to fifteen."),
    "wastegate_external": ("External Wastegate", 2, "3 iron, 1 iron_gear", dict(springs=10, adds=16, lets=760), "A valve of its own, that lets more by. Ten pounds, and up to twenty-six."),
    "wastegate_race": ("Race Wastegate", 3, "4 iron, 1 gold_gear", dict(springs=15, adds=30, lets=1700, loud=.2), "As big as a coffee cup, and it lets go straight into the open air. Fifteen pounds, and up to forty-five."),
    # ---- the way from there to the engine ----
    "chargepipe_rubber": ("Rubber Charge Pipes", 4, "2 iron, 3 slime", dict(PIPED, bursts=17), "Hoses all the way. They swell up when it's working hard, and one day one of them comes off."),
    "chargepipe_steel": ("Steel Charge Pipes", 9, "5 iron", dict(PIPED, bursts=34), "Bent out of exhaust tube and welded. Heavy, and nothing bothers them."),
    "chargepipe_aluminum": ("Aluminum Charge Pipes", 4, "3 iron, 3 copper", dict(PIPED, bursts=30), "Light, shiny, and beaded at the ends so the hoses hold on."),
    "chargepipe_titanium": ("Titanium Charge Pipes", 3, "4 iron, 3 quartz, 1 gold", dict(PIPED, bursts=48), "Welded in a tank of gas, so the seams come out in all the colors of a beetle."),
    "intercooler_side": ("Side-Mount Intercooler", 5, "2 iron, 2 copper", dict(COOLED, soaks=.72, core=240, litres=2.5), "Tucked in the corner behind the bumper. Small, and so are the pipes to it."),
    "intercooler_front": ("Front-Mount Intercooler", 11, "4 iron, 4 copper", dict(COOLED, soaks=.84, core=560, litres=6, cool=-.03), "Out in the wind, where everybody can see it. It does keep a bit of that wind off the radiator."),
    "intercooler_race": ("Race Intercooler", 17, "6 iron, 7 copper", dict(COOLED, soaks=.9, core=1250, litres=12, cool=-.07), "As wide as the car. There's a bathtub's worth of air in it to fill before anything happens."),
    "intercooler_water": ("Water-Cooled Intercooler", 13, "4 iron, 4 copper, 1 iron_gear, 1 redstone", dict(COOLED, soaks=.88, core=620, litres=1.6, cool=-.02, current=.2), "Water carries the heat to the front instead of the air, so the pipes are short. It wants a pump, and a battery that's up to it."),
    "intercooler_truck": ("Truck Charge Cooler", 24, "9 iron, 8 copper", dict(COOLED, soaks=.88, core=1500, litres=15, cool=-.05, rig=1), "The whole height of a semi's nose. Nothing's in a hurry that has one."),
    "blowoff_recirculating": ("Recirculating Valve", 1, "1 iron, 1 copper", dict(lets_go=1), "What's left in the pipes goes round again when you lift. The wheel keeps turning, and the neighbors sleep."),
    "blowoff_vented": ("Blow-Off Valve", 1, "2 iron, 1 copper, 1 red", dict(lets_go=2), "It goes straight out, and says so. You'll find reasons to lift."),
    "blowoff_antilag": ("Anti-Lag Valve", 3, "3 iron, 3 redstone, 1 blaze, 1 gold_gear", dict(lets_go=3), "Lights the fuel in the exhaust to keep the turbo spinning. It bangs, it burns, it drinks, and the boost's always there."),
}

KINDS = {
    "turbocore": ("boost", "Turbos and Superchargers"), "turbobearings": ("turbo_bearings", "Turbo Bearings"), "turbinewheel": ("turbine_wheel", "Turbine Wheels"),
    "compwheel": ("compressor_wheel", "Compressor Wheels"), "turbinehousing": ("turbine_housing", "Turbine Housings"), "compcover": ("compressor_cover", "Compressor Covers"),
    "wastegate": ("wastegate", "Wastegates"), "chargepipe": ("charge_pipes", "Charge Pipes"), "intercooler": ("intercooler", "Intercoolers"),
    "blowoff": ("blow_off", "Blow-Off Valves"),
}

# What the bench calls a page of cores, which it lists by themselves.
CASES = {"turbo_core": "Turbo Cores"}

# What each is called with everything in it.
BUILT = {"turbocore_single": "Hand-Built Turbo", "turbocore_twin": "Hand-Built Twin Turbos", "turbocore_heavy": "Hand-Built Heavy Turbo"}
