"""Puts what tractors, combines and field tools say into the game's English: on the dashboard, over it, on the Parts Bench and on the blocks in a
field. Run it after tools/custom/build.py, which writes the parts' own names.

    python3 tools/farm/words.py
"""
import json
import os

LANG = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../src/main/resources/assets/reikocars/lang/en_us.json")

WORDS = {
    # blocks and what they're made of
    "block": {
        "swath": "Swath", "mown_grass": "Mown Grass", "straw_bale": "Straw Bale", "meadow_bale": "Meadow Hay Bale", "round_hay_bale": "Round Hay Bale", "round_wheat_bale": "Round Wheat Bale",
        "round_straw_bale": "Round Straw Bale"},
    "item": {"grass_clippings": "Grass Clippings", "loose_hay": "Loose Hay", "straw": "Straw"},
    # said to whoever drives
    "farm": {
        "no_hopper": "There's no seed hopper on it to sow from", "no_seed": "The seed's run out", "no_posts": "No fences left, in its hopper or on you",
        "too_green": "Too green to bale: let it dry, or rake it over first", "wagon_full": "The wagon's full", "stacked": "%s bales set down", "no_room_to_stack": "There's no room behind it to stack them",
        "wagon_empty": "There are no bales on it", "no_fertilizer": "The spreader's out of bone meal", "no_water": "The sprayer's out of water",
        "no_front": "There's nothing in front to work", "needs_engine": "Start the engine first", "lift_to_tip": "Lift the loader first, then tip it", "bucket_empty": "The bucket's empty", "bucket_full": "The bucket's full",
        "no_deck": "There's no mowing deck under it", "deck_down": "Deck down, blades turning", "deck_up": "Deck up", "no_guidance": "There's nothing on it that steers by itself",
        "guided": "Auto-steer on: it holds the row until you turn the wheel", "unguided": "Auto-steer off", "nothing_to_unload": "There's nothing to unload", "tipped_out": "Tipped out",
        "bogged": "Bogged down! It takes %s hp to pull, and this puts %s down. Try a narrower tool, better tires or more weight", "bagger_full": "The grass catcher's full",
        "tank_full": "The grain tank's full", "tank_empty": "The grain tank's empty", "nothing_under": "Nothing's under the auger to pour into: a trailer, a car's bed or a chest", "no_more_room": "There's no more room in what's under the auger"},
    "hud": {"farm." + k: v for k, v in {
        "tool_down": "[%s] Lower: %s (hold to unhitch)", "tool_up": "[%s] Raise: %s (hold to unhitch)", "tool_lower": "[%s] Lower: %s", "tool_raise": "[%s] Raise: %s",
        "chamber": "Bale %s%% packed", "hopper": "Hopper %s%% full", "bales": "Wagon %s%% full", "water": "%s buckets of water", "stack": "[%s] Set the bales down", "tip": "Hold [%s] to tip out %s of %s blocks",
        "bucket": "Bucket: %s of %s blocks", "auger_out": "[%s] Swing the auger out: grain tank %s%% full", "auger_in": "[%s] Swing the auger in: grain tank %s%% full", "bagger": "[%s] Empty the grass catcher: %s%% full",
        "guide_on": "[%s] Auto-steer", "guide_off": "[%s] Auto-steer is holding the row", "bogged": "Bogged down: takes %s hp, puts down %s", "heavy": "Working hard: takes %s hp, puts down %s",
        "monitor": "%s blocks worked. Takes %s of %s hp"}.items()},
    "key": {"farm_front": "Tractor: Front Tool (hold to tip the loader)", "farm_deck": "Tractor: Mowing Deck", "farm_unload": "Tractor: Unload or Empty", "farm_guide": "Tractor: Auto-Steer"},
    "gui": {"parts_bench.motorcycles": "Bikes", "parts_bench.tractors": "Tractors"},
    "container": {"grain_tank": "Grain Tank", "grass_catcher": "Grass Catcher"},
    "subtitles": {"farm.soil": "Soil turns", "farm.sow": "Seed drops", "farm.mow": "Blades cut", "farm.bale": "Baler packs", "farm.harvest": "Crops thresh", "farm.bale_drop": "Bale thuds"},
    # why something doesn't go on
    "custom": {
        "for_tractors": "The %s only goes on a tractor, a combine, or a tool one pulls", "needs_cab": "The %s needs a cab over it: a Square Cab or a Round Cab", "combines_only": "The %s only goes on a combine",
        "tractors_only": "The %s goes on a tractor, not on a combine", "row_crops_only": "Only a Row-Crop Tractor stands tall enough for the %s", "drawbar": "Puts %s hp into the ground",
        "problem.needs_shaft": "%s has nothing to turn it: it takes a Tongue and Drive Shaft", "problem.needs_driven_axle": "%s needs a front axle it can turn: a Driven or a Suspended one"},
    "custom_trailer": {
        "for_trailers": "The %s goes on a trailer, not on a field tool", "for_tongues": "The %s is a tongue: this bar takes Three-Point Pins", "for_arms": "The %s goes on a Three-Point Toolbar",
        "for_chassis": "The %s is too big for a bar: it goes on a Field Machine Chassis", "for_bars": "The %s goes on a Three-Point Toolbar or a Drawn Toolbar",
        "frame.three_point_bar_frame": "Works three blocks wide", "frame.drawn_bar_frame": "Works five blocks wide, or nine with wings", "frame.field_chassis_frame": "Carries one machine",
        "frame.arms": "Goes on a three-point hitch", "frame.drawbar": "Goes on any tractor's drawbar"},
    "part_slot": {
        "belly": "Mowing Deck", "bagger": "Grass Catcher", "thresher": "Thresher", "grain_tank": "Grain Tank", "auger": "Unloading Auger", "straw_gear": "Straw Gear", "guidance": "Guidance", "tool": "Field Tool",
        "hopper": "Seed Hopper", "wings": "Folding Wings", "finisher": "Roller or Harrow",
        **{"farm_" + k: v for k, v in {
            "front_suspension": "Front Axle", "rear_suspension": "Rear Axle", "front_end": "Nose", "skirts": "Hood Sides", "combine_skirts": "Side Panels", "front_bumper": "Front Weights", "tow_gear": "Hitch",
            "plow": "Front Tool", "combine_plow": "Header", "light_bar": "Beacon or Field Lights", "door_fl": "Left Door", "door_fr": "Right Door", "drivetrain": "Drive", "transmission": "Gearbox",
            "dashboard": "Instruments", "seats": "Seat", "roof": "Roof or Cab"}.items()}},
    "part_group": {"farm": "Tractor", "farm_body": "Bodywork", "farm_tools": "Tools", "implement": "Implements"},
    "part_stat": {"farm_" + k: v for k, v in {
        "bite": "Holds %s%% in a plowed field", "packs": "Packs the ground, and leaves ruts in a crop", "hubs": "%s%% pull", "arms.1": "Lifts three-point tools: press %s", "arms.2": "Lifts three-point tools twice as fast: press %s",
        "ahead.1": "Down to plow, up to drive: press %s", "ahead.2": "Down to blow snow, up to drive: press %s", "ahead.3": "Digs with 18 blocks in the bucket: press %s, and hold it to tip",
        "header.1": "Cuts grain, roots and beets: press %s", "header.2": "Cuts tall stalks so they grow again: press %s", "header.3": "Picks pumpkins and melons, and leaves the vines: press %s",
        "tool.1": "Turns grass, dirt and more into farmland, in one pass", "tool.2": "Grass to dirt, then dirt to farmland", "tool.3": "Anything soft to farmland, in one pass", "tool.4": "Sows every block with the seed in its hopper",
        "tool.5": "Sows a crop of its own in every row", "tool.6": "Lays grass down in swaths to dry", "tool.7": "Rakes swaths into one row, and dries them", "tool.8": "Levels the ground, and leaves a path",
        "tool.9": "Sets a fence post every block", "tool.10": "Ties nine layers into a bale", "tool.11": "Rolls 36 layers into a round bale", "tool.12": "Spreads bone meal nine blocks wide", "tool.13": "Waters nine blocks wide",
        "tool.14": "Picks up bales, and stacks them", "firms.1": "What's sown behind it starts a stage ahead", "firms.2": "Clears stones, tufts and weeds off the seedbed", "pins.1": "For a three-point hitch", "pins.2": "For any drawbar",
        "cuts": "Mows %s blocks wide: press %s", "wide": "%s blocks wide", "wings": "%s blocks wide in all", "stripes": "Leaves stripes", "mulch": "Leaves no clippings", "tips": "Tips itself out behind",
        "chops": "Leaves no straw, and what's sown there next starts a stage ahead", "steers": "Holds a straight row by itself: press %s", "shaft": "Turns what's behind it", "shaft_needed": "Needs a drive shaft to turn it",
        "tricky": "Turns tighter, but only on a Row-Crop Tractor", "drives": "Can be driven, for four-wheel drive", "four": "Drives the front axle too, if it can be driven", "creeps": "Never bogs down: it only gets slower",
        "stands": "Drives over a crop without treading on it", "watch": "Shows the blocks worked and the power it takes", "holds": "Holds %s stacks", "thresh": "%s%% harvest", "greedy": "Takes %s hp with a header down",
        "pours": "Unloads %s stacks a second, %s blocks to the left: press %s", "draft": "Takes %s hp for every block of its width"}.items()},
}

if __name__ == "__main__":
    with open(LANG, encoding="utf-8") as f:
        lang = json.load(f)
    for group, words in WORDS.items():
        for key, text in words.items():
            lang["%s.reikocars.%s" % (group, key)] = text
    with open(LANG, "w", encoding="utf-8") as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write("\n")
