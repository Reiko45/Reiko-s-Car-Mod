"""Everything about nitrous that's built by hand that isn't code or a shape: words, sounds, and the recipe, block states and drops of the Nitrous Bench:
python3 tools/nitrous/assets.py

The parts are in tools/custom/nitrouslist.py, their shapes in tools/models/custom_nitrous.py and the bench's in tools/models/nitrousbench.py; the sounds themselves
are made by tools/sounds/nitrous.py.
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")

WORDS = [
    ("block.reikocars.nitrous_bench", "Nitrous Bench"),
    ("part_group.reikocars.nitrous", "Nitrous"),
    ("part_slot.reikocars.siphon", "Siphon Tube"),
    ("part_slot.reikocars.bottle_valve", "Bottle Valve"),
    ("part_slot.reikocars.bottle_warmer", "Bottle Warmer"),
    ("part_slot.reikocars.nitrous_lines", "Nitrous Lines"),
    ("part_slot.reikocars.nitrous_stage_1", "First Nitrous Stage"),
    ("part_slot.reikocars.nitrous_stage_2", "Second Nitrous Stage"),
    ("part_slot.reikocars.nitrous_stage_3", "Third Nitrous Stage"),
    ("part_slot.reikocars.nitrous_solenoid", "Nitrous Solenoid"),
    ("part_slot.reikocars.stage_fuel_solenoid", "Fuel Solenoid"),
    ("part_slot.reikocars.stage_jets", "Jets"),
    ("part_slot.reikocars.nitrous_controller", "Nitrous Controller"),
    ("part_slot.reikocars.purge", "Purge Kit"),
    # What the parts say about themselves.
    ("part_stat.reikocars.nitrous.bursts", "Its disc lets go at %s psi: that's a bottle at %s°C"),
    ("part_stat.reikocars.nitrous.lets", "Lets by up to %s hp of nitrous"),
    ("part_stat.reikocars.nitrous.lets_each", "Lets by up to %s hp of nitrous from each bottle"),
    ("part_stat.reikocars.nitrous.feeds", "Lets by the fuel for %s hp"),
    ("part_stat.reikocars.nitrous.shuts", "Shuts by itself if a line bursts"),
    ("part_stat.reikocars.nitrous.leaves", "Can't reach the last %s%% when you're pulling hard"),
    ("part_stat.reikocars.nitrous.keeps_warm", "The bottle stays warmer, for longer"),
    ("part_stat.reikocars.nitrous.warms", "Holds the bottle at 32°C, which is just right"),
    ("part_stat.reikocars.nitrous.no_warmer", "Nothing round it to keep it warm"),
    ("part_stat.reikocars.nitrous.line_holds", "Holds %s psi: a bottle at %s°C"),
    ("part_stat.reikocars.nitrous.fills", "Takes to fill: %s%%"),
    ("part_stat.reikocars.nitrous.keeps", "Stays full for: %s%%"),
    ("part_stat.reikocars.nitrous.nozzle_each", "A nozzle for every cylinder, with fuel of its own"),
    ("part_stat.reikocars.nitrous.wet", "One nozzle, with fuel of its own"),
    ("part_stat.reikocars.nitrous.dry", "One nozzle, and no fuel: the injectors have to bring that"),
    ("part_stat.reikocars.nitrous.most", "Good for up to %s hp"),
    ("part_stat.reikocars.nitrous.burns", "How much of it burns: %s%%"),
    ("part_stat.reikocars.nitrous.at_once", "Everything at once, for as long as you hold it"),
    ("part_stat.reikocars.nitrous.window", "Sprays only at the revs you set, one stage after another"),
    ("part_stat.reikocars.nitrous.ramps", "Opens each stage as gently as you like"),
    ("part_stat.reikocars.nitrous.purges", "Hold the nitrous key off the gas to clear the lines"),
    ("part_stat.reikocars.nitrous.lit", "Lights the cloud up in its own color"),
    ("part_stat.reikocars.nitrous.bench", "Made to your own size on a Nitrous Bench"),
    ("part_stat.reikocars.nitrous.bench_or_kit", "Set on a Nitrous Bench, or on the car with a Jet Kit"),
    # And what a whole one comes to.
    ("part_stat.reikocars.nitrous.holds", "Holds %s lb: about %s seconds of 100 hp"),
    ("part_stat.reikocars.nitrous.jets", "Jets: %s nitrous, %s fuel"),
    ("part_stat.reikocars.nitrous.jet", "Jet: %s"),
    ("part_stat.reikocars.nitrous.sprays", "Adds about %s hp"),
    ("part_stat.reikocars.nitrous.sprays_each", "Adds about %s hp for each cylinder"),
    # Sizes.
    ("nitrous.reikocars.size.bottle", "%2$s lb (%3$s x %4$s cm)"),
    ("nitrous.reikocars.size.bottles", "%s x %s lb (%s x %s cm)"),
    ("nitrous.reikocars.tested.factory", "Tested before it left the factory"),
    ("nitrous.reikocars.tested.never", "Never tested! It may not hold"),
    ("nitrous.reikocars.tested.good", "Tested: it holds"),
    ("nitrous.reikocars.tested.fine", "Tested to the mark: it holds even more"),
    ("nitrous.reikocars.plan.from", "Sprays from %s up"),
    ("nitrous.reikocars.plan.between", "Sprays from %s to %s"),
    ("nitrous.reikocars.plan.share", "%s%% revs"),
    ("nitrous.reikocars.plan.rpm", "%s rpm"),
    ("nitrous.reikocars.plan.always", "no end"),
    ("nitrous.reikocars.mix.drowned", "Drowning in fuel"),
    ("nitrous.reikocars.mix.rich", "Too rich"),
    ("nitrous.reikocars.mix.right", "Mixed right"),
    ("nitrous.reikocars.mix.lean", "Too lean"),
    ("nitrous.reikocars.mix.melts", "Melts pistons"),
    ("nitrous.reikocars.wants.nitrous", "a bottle"),
    ("nitrous.reikocars.wants.nitrous_lines", "lines"),
    ("nitrous.reikocars.wants.nitrous_stage_1", "a stage"),
    ("nitrous.reikocars.wants.nitrous_controller", "a button or controller"),
    ("item.reikocars.part.in_nitrous", "Goes in a nitrous bottle or stage, on an Engine Stand"),
    ("item.reikocars.part.as_it_came.bottle", "%s, as it came. Roll your own size on a Nitrous Bench"),
    ("item.reikocars.part.as_it_came.nitrous_jets", "As they came: a mild pair that suits any engine"),
    ("item.reikocars.part.as_it_came.nitrous_line", "Size %s, as it came. Change that on a Nitrous Bench"),
    ("item.reikocars.part.made_to.bottle", "Rolled to %s"),
    ("item.reikocars.part.made_to.nitrous_jets", "Drilled to %s nitrous, %s fuel"),
    ("item.reikocars.part.made_to.nitrous_line", "Made to size %s"),
    # Putting them on.
    ("custom.reikocars.goes_in_nitrous.bottle", "The %s goes on a nitrous bottle. Put one on an Engine Stand to fit it."),
    ("custom.reikocars.goes_in_nitrous.stage", "The %s goes on a nitrous stage. Put a nozzle or a plate on an Engine Stand to fit it."),
    ("custom.reikocars.bottles_too_wide", "The %s takes %s cm across, and there's only %s cm between the back wheels."),
    ("custom.reikocars.bottles_too_long", "The %s is %s cm long, and there's only room for %s cm."),
    ("custom.reikocars.kit_has_its_own", "The %s comes with everything it needs. Take off the nitrous you built first."),
    ("custom.reikocars.not_on_a_kit", "The %s doesn't work with the %s: that's all in one piece. Take it off first."),
    ("custom.reikocars.nothing_to_burn", "There's nothing in an electric motor for the %s to burn."),
    ("custom.reikocars.diesels_go_dry", "The %s sprays gasoline, and that'd wreck a diesel. Use a dry nozzle."),
    ("custom.reikocars.dry_wants_injection", "The %s brings no fuel of its own, and the %s can't add any. It wants fuel injection."),
    ("custom.reikocars.no_room_for_nitrous", "There's nowhere on this for the %s."),
    # What it comes to on a car.
    ("custom.reikocars.nitrous.wants", "The nitrous isn't all there. It still wants: %s"),
    ("custom.reikocars.nitrous.loose", "The nitrous won't work yet: something on it is loose or empty"),
    ("custom.reikocars.nitrous.bottles", "Nitrous: %s, gone in %s seconds"),
    ("custom.reikocars.nitrous.adds", "%s: about %s hp more"),
    ("custom.reikocars.nitrous.stages", "%s stages: %s, about %s hp more"),
    ("custom.reikocars.nitrous.plan", "%s"),
    ("custom.reikocars.nitrous.limit.nozzle", "The jets are bigger than the nozzle"),
    ("custom.reikocars.nitrous.limit.solenoid", "The nitrous solenoid's too small for those jets"),
    ("custom.reikocars.nitrous.limit.fuel_solenoid", "The fuel solenoid's too small for those jets"),
    ("custom.reikocars.nitrous.limit.valve", "The bottle's valve won't let any more by"),
    ("custom.reikocars.nitrous.limit.lines", "The nitrous lines are too thin for more"),
    ("custom.reikocars.nitrous.limit.pump", "The fuel pump has no more to give"),
    ("custom.reikocars.nitrous.limit.injectors", "The injectors have no more to give for a dry shot"),
    ("custom.reikocars.nitrous.rich", "Too much fuel in the shot. Drill the fuel jet smaller"),
    ("custom.reikocars.nitrous.lean", "Too little fuel in the shot: it'll melt a piston. Drill the fuel jet bigger"),
    ("custom.reikocars.nitrous.lean_pump", "Not enough fuel for the shot: it'll melt a piston. Get a bigger pump, or smaller jets"),
    ("custom.reikocars.nitrous.melts", "Runs lean enough to melt a piston with the nitrous on"),
    ("custom.reikocars.nitrous.too_much", "More nitrous than this engine takes. It's good for about %s hp of it"),
    ("custom.reikocars.nitrous.too_much_below", "More than the engine takes below %s rpm. Set the controller to wait"),
    ("custom.reikocars.nitrous.too_much_below_button", "More than the engine takes below %s rpm. A controller could wait for that"),
    ("custom.reikocars.nitrous.slips", "With that much more, the clutch slips: it holds %s hp"),
    ("custom.reikocars.nitrous.never_tested", "The bottle's never been tested. Pump it up on a Nitrous Bench"),
    ("custom.reikocars.nitrous.fills", "The lines take %s seconds to fill. A purge kit does that before you go"),
    ("custom.reikocars.nitrous.sucks", "The bottle's sucking air, with %s%% left in it"),
    ("custom.reikocars.nitrous.coughed", "Bang! The engine was turning too slowly for that much nitrous"),
    ("custom.reikocars.nitrous.popped", "The bottle got too hot, and its safety disc let everything out"),
    ("custom.reikocars.nitrous.line_burst", "The %s burst, and all the nitrous is gone"),
    ("custom.reikocars.nitrous.line_burst_shut", "The %s burst, but the valve shut itself. What's in the bottle is still there"),
    # At the wheel.
    ("hud.reikocars.nitrous.purge", "%s Nitrous, or Purge off the gas"),
    ("hud.reikocars.nitrous.stands", "%s psi, lines %s%% full"),
    ("hud.reikocars.nitrous.purging", "Purging"),
    ("hud.reikocars.nitrous.waiting", "Waiting for revs"),
    ("hud.reikocars.nitrous.spinning", "Too much for the tires"),
    ("hud.reikocars.nitrous.bogging", "Lines filling"),
    ("hud.reikocars.nitrous.spraying", "+%s hp"),
    # The bench.
    ("gui.reikocars.nitrous_bench.needs", "Hold a nitrous bottle, jets, lines or a controller"),
    ("gui.reikocars.nitrous_bench.not_empty", "Take the valve and the rest out of it first, on an Engine Stand"),
    ("gui.reikocars.nitrous_bench.same", "It's like that already"),
    ("gui.reikocars.nitrous_bench.no_metal", "You need %s x %s"),
    ("gui.reikocars.nitrous_bench.cost", "Takes %s x %s"),
    ("gui.reikocars.nitrous_bench.free", "Only takes a few presses"),
    ("gui.reikocars.nitrous_bench.done", "%s, made to your size"),
    ("gui.reikocars.nitrous_bench.is_set", "%s, set"),
    ("gui.reikocars.nitrous_bench.is_now", "%s: %s"),
    ("gui.reikocars.nitrous_bench.make.bottle", "Roll it"),
    ("gui.reikocars.nitrous_bench.make.jets", "Drill"),
    ("gui.reikocars.nitrous_bench.make.line", "Make"),
    ("gui.reikocars.nitrous_bench.make.set", "Set"),
    ("gui.reikocars.nitrous_bench.finish", "Done"),
    ("gui.reikocars.nitrous_bench.one_bottle", "One bottle"),
    ("gui.reikocars.nitrous_bench.bottles", "%s bottles"),
    ("gui.reikocars.nitrous_bench.across", "%s cm wide"),
    ("gui.reikocars.nitrous_bench.length", "%s cm long"),
    ("gui.reikocars.nitrous_bench.jet.nitrous", "Nitrous jet: %s"),
    ("gui.reikocars.nitrous_bench.jet.fuel", "Fuel jet: %s"),
    ("gui.reikocars.nitrous_bench.nitrous", "nitrous"),
    ("gui.reikocars.nitrous_bench.fuel", "fuel"),
    ("gui.reikocars.nitrous_bench.line", "Line size: %s"),
    ("gui.reikocars.nitrous_bench.holds", "Holds %s lb of nitrous"),
    ("gui.reikocars.nitrous_bench.lasts", "%s hp for %s seconds"),
    ("gui.reikocars.nitrous_bench.powders", "Fills up with %s blaze powder"),
    ("gui.reikocars.nitrous_bench.weighs", "Weighs %s kg, or %s kg full"),
    ("gui.reikocars.nitrous_bench.takes", "Safe up to %2$s°C"),
    ("gui.reikocars.nitrous_bench.fits", "Fits the %s"),
    ("gui.reikocars.nitrous_bench.one_sprays", "%s hp from one nozzle"),
    ("gui.reikocars.nitrous_bench.eight_spray", "%s hp with one for each of 8 cylinders"),
    ("gui.reikocars.nitrous_bench.mixed_high", "With fuel injection: %s"),
    ("gui.reikocars.nitrous_bench.mixed_low", "With carburetors: %s"),
    ("gui.reikocars.nitrous_bench.dry_too", "A dry nozzle has no fuel jet"),
    ("gui.reikocars.nitrous_bench.line_lets", "Enough for %s hp"),
    ("gui.reikocars.nitrous_bench.line_fills", "Fills in %s seconds"),
    ("gui.reikocars.nitrous_bench.line_holds", "Holds %s psi: a bottle at %s°C"),
    ("gui.reikocars.nitrous_bench.says.window", "Blue is where it sprays: big shots hurt an engine that's turning slowly"),
    ("gui.reikocars.nitrous_bench.says.stages", "The later a stage comes in, the less your tires spin"),
    ("gui.reikocars.nitrous_bench.says.ramps", "Each stage can open bit by bit"),
    ("gui.reikocars.nitrous_bench.says.kit", "A Jet Kit changes this on the car"),
    ("gui.reikocars.nitrous_bench.revs", "Engine revs"),
    ("gui.reikocars.nitrous_bench.power", "Power it adds"),
    ("gui.reikocars.nitrous_bench.plan.0", "From %s"),
    ("gui.reikocars.nitrous_bench.plan.1", "Up to %s"),
    ("gui.reikocars.nitrous_bench.plan.1.never", "Up to the limiter"),
    ("gui.reikocars.nitrous_bench.plan.2", "Stage 2 after %s s"),
    ("gui.reikocars.nitrous_bench.plan.3", "Stage 3 after %s s"),
    ("gui.reikocars.nitrous_bench.plan.4", "Opens over %s s"),
    ("gui.reikocars.nitrous_bench.plan.4.at_once", "Opens at once"),
    ("gui.reikocars.nitrous_bench.plan.5", "Starts %s%% open"),
    ("gui.reikocars.nitrous_bench.how.test", "Hold the mouse on the pump, and let go before the green: the needle runs on a bit"),
    ("gui.reikocars.nitrous_bench.goes", "Goes left on the pump: %s"),
    ("gui.reikocars.nitrous_bench.why", "It's full of water. If it holds 1800 psi, it'll hold any nitrous you put in it"),
    ("gui.reikocars.nitrous_bench.not_there", "Not there yet"),
    ("gui.reikocars.nitrous_bench.popped", "Too much! The test disc went. Start again"),
    ("gui.reikocars.nitrous_bench.drained", "Out of goes. The water's been let out: start again"),
    # On the car.
    ("jets.reikocars.none", "There are no jets on this that you could change"),
    ("item.reikocars.jet_kit.use1", "With the hood open, right-click a car with carburetors or nitrous you built"),
    ("item.reikocars.jet_kit.use2", "Swap the jets until the spark plugs come out tan, or choose how much nitrous it gets"),
    ("gui.reikocars.jet_kit.nitrous", "Nitrous"),
    ("gui.reikocars.nitrous_kit.title", "Nitrous jets"),
    ("gui.reikocars.nitrous_kit.carburetors", "Carburetors"),
    ("gui.reikocars.nitrous_kit.stage", "Stage %s"),
    ("gui.reikocars.nitrous_kit.no_stage", "No stage %s"),
    ("gui.reikocars.nitrous_kit.nitrous", "N2O %s"),
    ("gui.reikocars.nitrous_kit.fuel", "Fuel %s"),
    ("gui.reikocars.nitrous_kit.dry", "No fuel jet"),
    ("gui.reikocars.nitrous_kit.match", "Match the fuel"),
    ("gui.reikocars.nitrous_kit.adds", "+%s hp"),
    ("gui.reikocars.nitrous_kit.all", "%s hp, on top of %s"),
    ("gui.reikocars.nitrous_kit.lasts", "A full bottle lasts %s seconds"),
    ("gui.reikocars.nitrous_kit.never_safe", "More than this engine takes at any revs"),
    ("gui.reikocars.nitrous_kit.always_safe", "The engine takes that at any revs"),
    ("gui.reikocars.nitrous_kit.safe_from", "The engine takes that from %s rpm up"),
    ("gui.reikocars.nitrous_kit.not_all_there", "There's something missing. The car's panel says what"),
    ("gui.reikocars.nitrous_kit.how", "Shift for five sizes at a time"),
    ("gui.reikocars.dyno.sprayed", "nitrous"),
    ("gui.reikocars.dyno.sprayed_at", "With nitrous: %s hp"),
    ("subtitles.reikocars.nitrous_bench.roll", "Metal rolls"),
    ("subtitles.reikocars.nitrous_bench.pump", "Test pump strokes"),
    ("subtitles.reikocars.nitrous.solenoid", "Solenoid clicks"),
    ("subtitles.reikocars.nitrous.spray", "Nitrous sprays"),
    ("subtitles.reikocars.nitrous.purge", "Nitrous purges"),
    ("subtitles.reikocars.nitrous.backfire", "Nitrous backfires"),
    ("subtitles.reikocars.nitrous.burst", "Nitrous bursts out"),
    ("jei.reikocars.about.nitrous_bench", "Hold a nitrous bottle, a pair of jets, nitrous lines or a controller and right-click it. Roll bottles as wide and as long as your car has room for, up to four side by side, then pump them up to test that they hold. Drill the jets: a bigger nitrous jet makes more power, and the fuel jet has to keep up with it. A controller is set to wait for the right revs and to bring the stages in one after another."),
    ("jei.reikocars.about.jet_kit", "Open the hood of a car with carburetors you built and right-click it with this. The color of the spark plugs says how it runs at low revs, half way up and flat out: white is too little fuel, sooty is too much, and tan is right. Swap the jets until all three are tan. On a car with nitrous you built, it changes the jets of each stage and what the controller does."),
]

# How far off each is heard, in blocks.
SOUNDS = {"nitrous_bench.roll": 16, "nitrous_bench.pump": 12, "nitrous.solenoid": 12, "nitrous.spray": 32, "nitrous.purge": 40, "nitrous.backfire": 64, "nitrous.burst": 48}


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")


def words():
    """New words go at the end, in this order; the rest stay where they are."""
    path = os.path.join(ASSETS, "lang/en_us.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    every.update(WORDS)
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=True) + ("\n" if raw.endswith("\n") else ""))


def sounds():
    path = os.path.join(ASSETS, "sounds.json")
    with open(path, encoding="utf-8") as f:
        raw = f.read()
    every = json.loads(raw)
    for name, far in SOUNDS.items():
        every[name] = {"sounds": [{"name": "reikocars:" + name.replace(".", "_"), "attenuation_distance": far}], "subtitle": "subtitles.reikocars." + name}
    with open(path, "w", encoding="utf-8") as f:
        f.write(json.dumps(every, indent=2, ensure_ascii=False) + ("\n" if raw.endswith("\n") else ""))


def bench():
    name = "nitrous_bench"
    write(f"{ASSETS}/blockstates/{name}.json", {"variants": {f"facing={way}": {"model": f"reikocars:block/{name}"} | ({"y": y} if y else {})
                                                             for way, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
    write(f"{DATA}/loot_table/blocks/{name}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"reikocars:blocks/{name}"})
    key = {"I": {"tag": "c:ingots/iron"}, "G": {"tag": "c:gears/iron"}, "C": {"tag": "c:ingots/copper"}, "P": {"item": "minecraft:piston"}, "B": {"tag": "c:storage_blocks/iron"},
           "L": {"tag": "c:dyes/blue"}}
    write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": ["GLG", "CPC", "IBI"], "result": {"count": 1, "id": f"reikocars:{name}"}})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    if f"reikocars:{name}" not in tag["values"]:
        tag["values"].append(f"reikocars:{name}")
    write(path, tag)


if __name__ == "__main__":
    words()
    sounds()
    bench()
