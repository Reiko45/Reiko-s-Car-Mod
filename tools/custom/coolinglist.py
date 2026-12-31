"""Cooling to build up by hand: radiators, fans, shrouds, caps, water pumps, thermostats, hoses and oil coolers. More of partslist.py's parts, as it has them. The
shapes are in tools/models/custom_cooling.py, and what the numbers mean is at the top of partslist.py."""

# How many ways each can be made on a Cooling Bench (com.reiko.cars.cooling.CoolSizes): every size of one's in the same number.
CORE, FAN, IMPELLER, HOSE, OIL = dict(up=524287), dict(up=2047), dict(up=31), dict(up=15), dict(up=127)

PARTS = {
    # ---- radiators: a core that's as big as you like, and what goes on it ----
    "radcore_brass": ("Brass Radiator Core", 9, "2 iron, 6 copper", dict(CORE, case=10, sheds=1, rank=1.3, ranks=4, bars=1.3, metal=1.9, hot=.15), "Brass tanks, copper fins, and solder in between. Heavy, easy to work, and it looks better every year."),
    "radcore_aluminum": ("Aluminum Radiator Core", 5, "6 iron, 2 copper", dict(CORE, case=10, sheds=1.42, rank=2.2, ranks=3, bars=1.9, metal=.8, hot=.25), "Wide flat tubes, so two rows of these do what three of copper would, at half the weight."),
    "radcore_heavy": ("Bolted-Tank Radiator Core", 16, "7 iron, 7 copper", dict(CORE, case=10, sheds=1.08, rank=1.6, ranks=6, bars=2.4, metal=2.6, hot=.4, carry=.02), "Cast tanks bolted onto a core up to six rows deep. Trucks run a million miles on these."),
    "radfan_belt": ("Belt-Driven Fan", 2, "3 iron", dict(FAN, spun=1, fans=1, moves=1, blank=41), "Bolted to the pulley, so it turns whenever the engine does. Loudest when you least need it."),
    "radfan_clutch": ("Clutch Fan", 4, "4 iron, 1 slime, 1 iron_gear", dict(FAN, spun=2, fans=1, moves=1, blank=41), "There's thick oil in the middle that only grips when it's hot, so it lets go when the wind's doing the work."),
    "radfan_electric": ("Electric Fan", 2, "2 iron, 2 copper, 2 redstone", dict(FAN, spun=3, fans=1, moves=.92, draws=.3, blank=35), "Comes on when it's hot, and goes on turning after you've parked. It doesn't care where the engine is."),
    "radfan_twin": ("Twin Electric Fans", 4, "3 iron, 4 copper, 3 redstone, 1 gold", dict(FAN, spun=3, fans=2, moves=.98, draws=.27, blank=32), "Two side by side cover a wide radiator that one round fan never could."),
    "shroud_plastic": ("Molded Fan Shroud", 1, "3 slime", dict(covers=.85, blocks=.10), "A funnel behind the radiator. With this on, the fan pulls through all of it and not just the round bit in front of the blades."),
    "shroud_aluminum": ("Aluminum Shroud with Flaps", 2, "4 iron, 1 slime", dict(covers=1, blocks=.02, paint=0xB9BDC4), "Covers every corner. Rubber flaps blow open at speed, so it's never in the way."),
    "shroud_ducted": ("Ducted Shroud", 3, "4 iron, 3 slime, 1 gold", dict(covers=.92, blocks=.05, ducts=.3, drag=.008), "Panels at the front as well, so all the air that comes in at the grille has to go through. Racers call it free cooling."),
    "radcap_low": ("Half-Bar Radiator Cap", 0, "1 copper", dict(cap=.5), "Lets go early. Kind to old hoses, and it boils sooner."),
    "radcap_plain": ("Radiator Cap", 0, "1 iron, 1 copper", dict(cap=.9), "The ordinary one. Do not open when hot. Really."),
    "radcap_high": ("High-Pressure Cap", 0, "2 iron, 1 copper", dict(cap=1.4), "More pressure means it boils later. Everything else has to hold that pressure too."),
    "radcap_race": ("Two-Bar Race Cap", 0, "2 iron, 1 gold", dict(cap=2), "With a lever to let the pressure out first. Rubber hoses will not thank you."),
    "overflow_plastic": ("Overflow Bottle", 1, "1 slime, 1 glass", dict(returns=.8), "What boils over ends up in here, and gets sucked back when it cools. You can see how much there is."),
    "overflow_tank": ("Header Tank", 2, "3 iron, 1 copper", dict(returns=1, pint=.15), "A welded can that sits higher than everything else, so the bubbles go there and stay there. Not a drop gets out."),
    # ---- what moves the water ----
    "waterpump_cast": ("Cast Water Pump Body", 4, "4 iron", dict(case=11, spun=1, moves=1), "Iron, a bearing, and a hole that drips when it's time for another one."),
    "waterpump_billet": ("Billet Water Pump Body", 3, "6 iron, 1 gold", dict(case=11, spun=1, moves=1.16), "Cut from solid, with a snail inside that's the same shape as the water wants to go."),
    "waterpump_electric": ("Electric Water Pump Body", 2, "3 iron, 3 copper, 3 redstone", dict(case=11, spun=3, moves=.9, draws=.35), "No belt. Moves as much in traffic as it does flat out, and goes on after you've switched off."),
    "impeller_stamped": ("Stamped Impeller", 0, "1 iron", dict(IMPELLER, flows=.86, tip=.88, blank=68), "Bent out of a sheet. At high revs it makes more froth than flow."),
    "impeller_cast": ("Cast Impeller", 1, "2 iron", dict(IMPELLER, flows=1, tip=1.05, blank=68), "Six curved vanes that have been doing this for a hundred years."),
    "impeller_closed": ("Closed Impeller", 1, "2 iron, 1 gold", dict(IMPELLER, flows=1.12, tip=1.32, blank=68), "There's a lid on the vanes, so nothing slips past them, and it takes a lot of revs to make it froth."),
    "thermostat_cool": ("71° Thermostat", 0, "1 copper, 1 honeycomb", dict(melts=71, calms=.05, burns=1.03), "Opens early. A cooler engine takes more spark and more boost before it knocks, and drinks a bit more."),
    "thermostat_plain": ("82° Thermostat", 0, "1 copper, 1 honeycomb", dict(melts=82, burns=1), "A lump of wax that melts at just the right moment. Shuts when it's cold, opens when it's hot."),
    "thermostat_warm": ("92° Thermostat", 0, "1 iron, 1 honeycomb", dict(melts=92, calms=-.03, burns=.965), "Runs it as hot as it dares, which burns less. There's not much left before it boils."),
    "thermostat_plate": ("Restrictor Plate", 0, "1 iron", dict(melts=0, flows=1.08, calms=.03, burns=1.05), "A washer. It's never shut, so the engine never gets properly warm, and nor will you."),
    # ---- and where it goes ----
    "coolhose_rubber": ("Rubber Coolant Hoses", 1, "3 slime", dict(HOSE, bars=1.3), "Black, bendy, and good until the day it isn't."),
    "coolhose_silicone": ("Silicone Coolant Hoses", 1, "3 slime, 1 wool", dict(HOSE, bars=2.2, paint=0x2456B8), "Five layers thick, holds twice the pressure, and comes in any color you can dye it."),
    "coolhose_braided": ("Braided Coolant Hoses", 2, "4 iron, 2 slime", dict(HOSE, bars=3.4), "Steel braid over rubber. If this goes, everything else went first."),
    "coolhose_copper": ("Copper Coolant Pipes", 3, "5 copper, 1 slime", dict(HOSE, bars=4, sheds=12), "Bent out of pipe, with a bit of hose at each end. They even get rid of a little heat on the way."),
    # ---- the other thing that gets hot ----
    "oilcooler_tube": ("Tube Oil Cooler", 2, "2 iron, 2 copper", dict(OIL, sinks=.72, share=.16), "One long tube that goes back and forth, with fins on. It's more than most cars ever had."),
    "oilcooler_plate": ("Stacked-Plate Oil Cooler", 3, "4 iron, 2 copper", dict(OIL, sinks=1.05, share=.22), "Plates and fins, one on another, with braided lines. An engine that's cooled by air wants the biggest one there's room for."),
    "oilcooler_fan": ("Oil Cooler with a Fan", 4, "4 iron, 3 copper, 2 redstone", dict(OIL, sinks=1, share=.22, draws=.18, fanned=1), "With a fan of its own behind it, so it goes on working in traffic."),
    "oilcooler_water": ("Water-Cooled Oil Cooler", 2, "3 iron, 3 copper", dict(sinks=0, share=0, wets=1, burns=.99), "Bolted on under the oil filter. The coolant warms the oil in the morning and cools it in the afternoon."),
}

KINDS = {
    "radcore": ("radiator", "Radiators"), "radfan": ("fan", "Radiator Fans"), "shroud": ("shroud", "Fan Shrouds"), "radcap": ("radiator_cap", "Radiator Caps"), "overflow": ("overflow", "Overflow Bottles"),
    "waterpump": ("water_pump", "Water Pumps"), "impeller": ("impeller", "Impellers"), "thermostat": ("thermostat", "Thermostats"), "coolhose": ("coolant_hoses", "Coolant Hoses"),
    "oilcooler": ("oil_cooler", "Oil Coolers"),
}

# What the bench calls a page of radiators to build up, which it lists by themselves.
CASES = {"radiator_core": "Radiator Cores"}

# What each is called with everything on it.
BUILT = {"radcore_brass": "Hand-Built Brass Radiator", "radcore_aluminum": "Hand-Built Aluminum Radiator", "radcore_heavy": "Hand-Built Heavy Radiator", "waterpump_cast": "Hand-Built Water Pump",
         "waterpump_billet": "Hand-Built Billet Water Pump", "waterpump_electric": "Hand-Built Electric Water Pump"}
