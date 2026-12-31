"""Writes the mod's advancements (data/reikocars/advancement/*.json) and their names in en_us.json.

Every advancement has one criterion, the mod's own trigger reikocars:car, with the event it waits for (and, for the
ones that count, the least it has to reach); or several, all of them needed, if its event is a list. The events are fired by com.reiko.cars.advancement.CarAdvancements.

Run from the repository root: python3 tools/advancements/advancements.py
"""
import json
import os

ROOT = os.path.join(os.path.dirname(__file__), '..', '..')
DATA = os.path.join(ROOT, 'src/main/resources/data/reikocars/advancement')
LANG = os.path.join(ROOT, 'src/main/resources/assets/reikocars/lang/en_us.json')

# (id, parent, icon, title, description, event, min, frame, experience)
ADVANCEMENTS = [
    ('root', None, 'reikocars:sedan', "Reiko's Cars", 'Get behind the wheel and drive', 'drive', 0, 'task', 0),

    # On the road
    ('first_road_trip', 'root', 'reikocars:convertible', 'First Road Trip', 'Drive 1,000 blocks without getting out', 'trip', 1000, 'task', 0),
    ('cross_country', 'first_road_trip', 'reikocars:off_roader', 'Cross Country', 'Drive 10,000 blocks without getting out', 'trip', 10000,
     'challenge', 100),

    # Drifting
    ('sideways', 'root', 'reikocars:muscle_car', 'Sideways', 'Drift: steer, pull the handbrake, let it go and keep your foot down', 'sideways', 0, 'task', 0),
    ('side_to_side', 'sideways', 'reikocars:sports_car', 'Side to Side', 'Swing from one side to the other five times in one drift', 'drift_links', 5, 'goal', 0),
    ('drift_king', 'side_to_side', 'minecraft:golden_helmet', 'Drift King', 'Score 20,000 in one drift', 'drift', 20000, 'challenge', 100),
    ('doughnuts', 'sideways', 'reikocars:tire_sport', 'Fresh Doughnuts', 'Spin a car round on the spot three times over', 'doughnuts', 0, 'task', 0),

    # Off the road
    ('stuck', 'root', 'reikocars:deep_mud', 'Stick in the Mud', 'Get a car well and truly stuck', 'stuck', 0, 'task', 0),
    ('unstuck', 'stuck', 'reikocars:tire_mud', 'Out Again', 'Get a car that was stuck back on its way', 'unstuck', 0, 'task', 0),
    ('boards', 'stuck', 'reikocars:traction_board', 'Get on Board', 'Put Traction Boards under the wheels of a stuck car', 'boards', 0, 'task', 0),
    ('aired_down', 'stuck', 'reikocars:tire_gauge', 'Aired Down', 'Drive 100 blocks off the road on soft tires', 'aired_down', 0, 'task', 0),
    ('off_the_rim', 'aired_down', 'reikocars:foot_pump', 'Off the Rim', 'Turn too hard on tires that are nearly flat', 'off_the_rim', 0, 'task', 0),
    ('crawled', 'unstuck', 'reikocars:tire_crawler', 'Rock Crawler', 'Crawl up a ledge a block and a half tall', 'crawled', 1.4, 'goal', 50),

    # The weather
    ('snowed_in', 'root', 'reikocars:tire_chains', 'Unchained Melody', 'Put chains on a car\'s tires', 'chains_fitted', 0, 'task', 0),
    ('weakest_link', 'snowed_in', 'minecraft:chain', 'The Weakest Link', 'Drive too fast on tire chains, and snap them', 'chains_snapped', 0, 'task', 0),
    ('early_start', 'root', 'reikocars:ice_scraper', 'Early Start', 'Scrape the frost off a car\'s windows', 'scraped', 0, 'task', 0),
    ('clear_view', 'early_start', 'reikocars:climate_heater', 'Now I Can See', 'From the driver\'s seat, clear windows you couldn\'t see out of', 'windows_cleared', 0,
     'task', 0),
    ('boiling_point', 'root', 'reikocars:coolant', 'Boiling Point', 'Overheat an engine in the heat of the desert', 'boiled_over', 0, 'task', 0),
    ('hot_stuff', 'boiling_point', 'reikocars:radiator_desert', 'An Old Desert Trick', 'Cool a boiling engine by turning the heater up in the heat', 'heater_trick', 0,
     'goal', 50),
    ('all_year_round', 'root', 'minecraft:snowball', 'All Year Round', 'Drive in spring, summer, fall and winter', 'seasons', 4, 'goal', 50),

    # Fuel
    ('fill_up', 'root', 'reikocars:gas_pump', "Fill 'Er Up", 'Fill up a car at a gas or diesel pump', 'fuel', 0, 'task', 0),
    ('plugged_in', 'fill_up', 'reikocars:charging_station', 'Plugged In', 'Charge an electric car at a charging station', 'charge', 0, 'task', 0),
    ('running_on_empty', 'fill_up', 'minecraft:bucket', 'Running on Empty', 'Run out of fuel (or a flat battery) while driving', 'out_of_fuel', 0,
     'task', 0),

    # Owning cars
    ('off_the_lot', 'root', 'reikocars:dealership', 'Off the Lot', 'Buy a car from a dealership or from its owner', 'buy_car', 0, 'task', 0),
    ('fleet_owner', 'off_the_lot', 'reikocars:car_key', 'Fleet Owner', 'Own five cars at once', 'fleet', 5, 'goal', 0),
    ('key_player', 'off_the_lot', 'reikocars:key_bench', 'Key Player', 'Cut a key of your own at a Key Bench', 'own_key', 0, 'task', 0),
    ('turns_like_butter', 'key_player', 'reikocars:blank_key', 'It Turns Like Butter', 'Cut a key so well that it\'s precision work', 'locksmith', 0, 'goal', 50),
    ('push_my_buttons', 'key_player', 'minecraft:stone_button', 'Push My Buttons', 'Cut a key with eight buttons on its fob', 'all_buttons', 0, 'goal', 25),
    ('under_lock_and_key', 'key_player', 'minecraft:iron_door', 'Under Lock and Key', 'Give a car locks with a pattern you made up yourself', 'own_lock', 0, 'task', 0),
    ('not_a_scratch', 'key_player', 'reikocars:car_key', 'Not a Scratch, Please', 'Cut a valet key, to lend a car to a friend', 'valet_key', 0, 'task', 0),
    ('for_the_record', 'off_the_lot', 'reikocars:logbook', 'For the Record', "Read a car's Logbook", 'logbook', 0, 'task', 0),
    ('high_mileage', 'for_the_record', 'reikocars:taxi', 'High Mileage', 'Be at the wheel as a car gets to 100 miles', 'miles', 100, 'challenge', 100),
    ('top_shelf', 'off_the_lot', 'reikocars:storage_lift', 'Top Shelf', 'Put a car up on a Storage Lift', 'storage_lift', 0, 'task', 0),
    ('layer_cake', 'top_shelf', 'minecraft:cake', 'Layer Cake', 'Park three cars or more one over the other', 'car_stack', 0, 'goal', 0),
    ('off_the_hook', 'top_shelf', 'reikocars:key_rack', 'Off the Hook', 'Have a key on every hook of a Key Rack', 'key_rack', 0, 'goal', 50),
    ('open_sesame', 'off_the_lot', 'reikocars:garage_remote', 'Open Sesame', 'Drive up to a garage door that opens for you', 'garage', 0, 'task', 0),

    # Custom cars
    ('some_assembly', 'root', 'reikocars:parts_bench', 'Some Assembly Required', 'Fit a part to a custom car\'s frame', 'first_part', 0, 'task', 0),
    ('built_not_bought', 'some_assembly', 'reikocars:car_wrench', 'Built, Not Bought', 'Build a custom car from the frame up, and tighten its last bolt',
     'built_by_hand', 0, 'goal', 0),
    ('rust_bucket', 'built_not_bought', 'reikocars:engine_i3', 'Rust Bucket', "Finish a class F custom car. It runs, and that's all it does", 'rust_bucket', 0,
     'task', 0),
    ('masterpiece', 'built_not_bought', 'reikocars:engine_v12', 'Masterpiece', 'Finish a class S custom car', 'class_points', 175, 'challenge', 100),
    ('on_two_wheels', 'built_not_bought', 'reikocars:chopper_frame', 'On Two Wheels', 'Build a custom motorcycle from the frame up', 'built_bike', 0, 'goal', 0),
    ('front_wheel_optional', 'on_two_wheels', 'reikocars:tire_bike_knobby', 'Front Wheel Optional', 'Pull away so hard on a custom motorcycle that its front wheel '
     'leaves the ground', 'wheelie', 0, 'task', 0),
    ('go_play_outside', 'built_not_bought', 'reikocars:quad_frame', 'Go Play Outside', 'Build a quad, a go-kart or a dune buggy from the frame up', 'built_toy', 0,
     'goal', 0),
    ('fresh_powder', 'built_not_bought', 'reikocars:sled_frame', 'Fresh Powder', 'Build a snowmobile from the frame up', 'built_sled', 0, 'goal', 0),
    ('skipping_stone', 'fresh_powder', 'reikocars:ski_powder', 'Skipping Stone', 'Cross 12 blocks of open water on a snowmobile without going down', 'sled_on_water', 0,
     'challenge', 50),
    ('fenders_optional', 'built_not_bought', 'reikocars:highboy_frame', 'Fenders Optional', 'Build a hot rod or a lowrider: a custom car on a Highboy, Hot Rod or Lowrider Frame',
     'built_rod', 0, 'goal', 0),
    ('block_party', 'some_assembly', 'reikocars:engine_stand', 'Block Party', 'Put an engine together on an Engine Stand', 'engine_builder', 0, 'goal', 0),
    ('threw_a_rod', 'block_party', 'reikocars:rods_stock', 'Threw a Rod', 'Ask more of an engine than what\'s in it can take, and blow it up', 'blown_engine', 0,
     'task', 0),
    # Engine blocks of people's own, and motorcycles' engines.
    ('solid_start', 'block_party', 'reikocars:engine_foundry', 'Off to a Solid Start', 'Cast an engine block of your own at an Engine Foundry', 'own_block', 0, 'goal', 0),
    ('home_brew', 'solid_start', 'reikocars:block_handmade', 'Home-Brewed Horsepower', 'Drive a car or a motorcycle with an engine that was cast by hand', 'drove_own_block', 0, 'goal', 25),
    ('sweet_sixteen', 'solid_start', 'minecraft:cake', 'Sweet Sixteen', 'Cast a V16', 'sweet_sixteen', 0, 'goal', 25),
    ('nether_say_die', 'solid_start', 'minecraft:netherite_scrap', 'Nether Say Die', 'Cast an engine block with netherite in it', 'nether_block', 0, 'goal', 25),
    ('cracked_up', 'solid_start', 'minecraft:cracked_stone_bricks', 'Cracked Up', 'Give an engine that was cast by hand so much boost that its block cracks', 'cracked_block', 0, 'task', 0),
    ('half_pint', 'block_party', 'reikocars:barrels_iron', 'Half-Pint', 'Put a motorcycle engine together on an Engine Stand', 'bike_engine_builder', 0, 'goal', 0),
    ('ring_a_ding', 'half_pint', 'reikocars:reeds_carbon', 'Ring-a-Ding', 'Put a two-stroke engine together on an Engine Stand', 'two_stroke_builder', 0, 'task', 0),
    ('box_of_cogs', 'some_assembly', 'reikocars:gearcase_6', 'A Box of Cogs', 'Put a gearbox together on an Engine Stand', 'gearbox_builder', 0, 'goal', 0),
    ('all_the_way_back', 'box_of_cogs', 'reikocars:axlehousing_iron', 'All the Way Back', 'Put a gearbox, a driveline and an axle together yourself',
     ['gearbox_builder', 'driveline_builder', 'axle_builder'], 0, 'goal', 50),
    ('a_cut_above', 'box_of_cogs', 'reikocars:gear_cutter', 'A Cut Above', 'Cut a pair of gears to a ratio of your own', 'own_ratio', 0, 'task', 0),
    ('final_say', 'a_cut_above', 'reikocars:ringpinion_helical', 'The Final Say', 'Cut a ring and pinion to a ratio of your own', 'own_final', 0, 'task', 0),
    ('missing_teeth', 'box_of_cogs', 'reikocars:gear_helical', 'Missing Teeth', 'Strip a gear with more power than it can take', 'stripped_gear', 0, 'task', 0),
    ('it_just_snapped', 'box_of_cogs', 'reikocars:propshaft_steel', 'It Just Snapped', 'Break a driveshaft, a joint or an axle', 'snapped_driveline', 0, 'task', 0),
    ('which_wire', 'block_party', 'reikocars:ecu_standalone', 'Which One Is Red?', 'Connect all ten wires of an engine computer by hand', 'wired_engine', 0, 'goal', 0),
    ('hello_engine', 'block_party', 'reikocars:tuning_laptop', 'Hello, Engine', 'Write a map to an engine computer with a Tuning Laptop', 'wrote_map', 0, 'task', 0),
    ('marbles_in_a_can', 'hello_engine', 'reikocars:pistons_cast', 'Marbles in a Can', 'Drive a car with an engine computer hard enough to hear it knock', 'engine_knocked', 0, 'task', 0),
    ('dialed_in', 'hello_engine', 'reikocars:ecu_race', 'Dialed In', 'On a dyno, get 4% more out of an engine than its factory map does, without a knock', 'dialed_in', 0,
     'challenge', 100),
    ('snail_mail', 'block_party', 'reikocars:turbocore_single', 'Snail Mail', 'Put a turbo together on an Engine Stand', 'turbo_builder', 0, 'goal', 0),
    ('cut_to_fit', 'snail_mail', 'reikocars:turbo_bench', 'Cut to Fit', 'Cut a turbo wheel to a size of your own on a Turbo Bench', 'own_wheel', 0, 'task', 0),
    ('not_a_wobble', 'cut_to_fit', 'reikocars:compwheel_titanium', 'Not a Wobble', 'Balance a turbo wheel as well as anybody could', 'dead_true', 0, 'challenge', 50),
    ('under_pressure', 'snail_mail', 'reikocars:chargepipe_aluminum', 'Under Pressure', 'Put your foot down in a car with a turbo that was built by hand', 'own_boost', 0, 'task', 0),
    ('thirty_pounds', 'under_pressure', 'reikocars:wastegate_race', 'Thirty Pounds of Air', 'Put your foot down in a car whose hand-built turbo makes 30 psi', 'thirty_pounds', 0,
     'challenge', 100),
    ('popped_off', 'under_pressure', 'reikocars:chargepipe_rubber', 'Popped Off', 'Blow a hose off your charge pipes', 'popped_off', 0, 'task', 0),
    ('shrapnel', 'under_pressure', 'reikocars:compwheel_cast', 'Shrapnel', 'Spin a turbo\'s wheel until it bursts', 'shrapnel', 0, 'task', 0),
    ('no_lag', 'block_party', 'reikocars:blowercase_big', 'No Lag Whatsoever', 'Put a supercharger together on an Engine Stand', 'blower_builder', 0, 'goal', 0),
    ('plot_twist', 'no_lag', 'reikocars:blower_bench', 'Plot Twist', 'Cut a pair of rotors your own way on a Blower Bench', 'own_rotors', 0, 'task', 0),
    ('hairs_breadth', 'plot_twist', 'reikocars:blowerrotors_billet', 'By a Hair\'s Breadth', 'Fit a pair of rotors as close and as even as anybody could', 'snug_rotors', 0, 'challenge', 50),
    ('metal_on_metal', 'plot_twist', 'reikocars:blowerrotors_magnesium', 'Metal on Metal', 'Leave your rotors so little room that they seize', 'seized_rotors', 0, 'task', 0),
    ('pulley_together', 'no_lag', 'reikocars:blowerpulley_billet', 'Pulley Yourself Together', 'Turn a pulley to a size of your own on a Blower Bench', 'own_pulley', 0, 'task', 0),
    ('belted_up', 'no_lag', 'reikocars:blowerbelt_wide', 'Belted Up', 'Put your foot down in a car with a supercharger that was built by hand', 'belted_up', 0, 'task', 0),
    ('twenty_pounds', 'belted_up', 'reikocars:blowerbelt_race', 'Twenty Pounds of Air', 'Put your foot down in a car whose hand-built supercharger makes 20 psi', 'twenty_pounds', 0,
     'challenge', 50),
    ('just_a_belt', 'belted_up', 'reikocars:blowerbelt_toothed', 'It\'s Only a Belt', 'Ask so much of a supercharger that its belt snaps', 'blower_belt', 0, 'task', 0),
    ('cheap_insurance', 'belted_up', 'reikocars:blowerbypass_panel', 'Cheap Insurance', 'Have a burst panel give way so that your supercharger doesn\'t have to', 'cheap_insurance', 0, 'task', 0),
    ('mixing_drinks', 'block_party', 'reikocars:carb_four', 'Mixing Drinks', 'Put a carburetor together on an Engine Stand', 'carb_builder', 0, 'goal', 0),
    ('by_the_drop', 'block_party', 'reikocars:injection_port', 'By the Drop', 'Put a fuel injection together on an Engine Stand', 'injection_builder', 0, 'goal', 0),
    ('pumped_up', 'block_party', 'reikocars:pumpbody_twin', 'Pumped', 'Put a fuel pump together on an Engine Stand', 'pump_builder', 0, 'task', 0),
    ('made_to_measure', 'mixing_drinks', 'reikocars:fuel_bench', 'Made to Measure', 'Make a throat, a line or a tank to a size of your own on a Fuel Bench', 'made_to_measure', 0,
     'task', 0),
    ('just_right', 'mixing_drinks', 'reikocars:jet_kit', 'Just Right', 'Screw in jets that turn a spark plug tan at low, middling and high revs', 'three_tans', 0, 'challenge', 50),
    ('fair_shares', 'made_to_measure', 'reikocars:injector_multihole', 'Fair Shares', 'Match a set of injectors as well as anybody could', 'dead_even', 0, 'challenge', 50),
    ('not_a_drop', 'made_to_measure', 'reikocars:fueltank_aluminum', 'Not a Drop', 'Weld up a tank without missing a hole, or wasting a dab', 'not_a_drop', 0, 'challenge', 50),
    ('well_to_wheel', 'pumped_up', 'reikocars:fuelline_braided', 'Well to Wheel', 'Put your foot down in a car that gets its fuel from a tank, a pump and an intake that were all built by hand',
     'own_fuel', 0, 'goal', 50),
    ('core_values', 'block_party', 'reikocars:radcore_brass', 'Core Values', 'Build a radiator up from its core on an Engine Stand', 'radiator_builder', 0, 'goal', 0),
    ('go_with_the_flow', 'core_values', 'reikocars:impeller_closed', 'Go with the Flow', 'Put a water pump together on an Engine Stand', 'waterpump_builder', 0, 'task', 0),
    ('soldering_on', 'core_values', 'reikocars:cooling_bench', 'Soldering On', "Solder all eight tubes of a radiator so well that they shine", 'fine_solder', 0, 'goal', 50),
    ('no_loitering', 'core_values', 'reikocars:radcap_race', 'No Loitering', 'Boil a car with no fan by sitting in traffic', 'fanless_boil', 0, 'task', 0),
    ('letting_off_steam', 'core_values', 'reikocars:coolhose_rubber', 'Letting Off Steam', 'Put more pressure in a coolant hose than it holds', 'burst_hose', 0, 'task', 0),
    ('keep_your_cool', 'go_with_the_flow', 'reikocars:radfan_twin', 'Keep Your Cool', 'Drive a car with a radiator, a water pump and hoses that were all built by hand', 'own_cooling', 0,
     'goal', 50),
    ('oils_well', 'keep_your_cool', 'reikocars:oilcooler_plate', "Oil's Well", 'Drive an air-cooled car with an oil cooler on it', 'oil_cooled', 0, 'task', 0),
    ('dry_heat', 'keep_your_cool', 'reikocars:radcore_heavy', "But It's a Dry Heat", 'Go flat out for 40 seconds in the heat of the desert with a radiator you built, and stay cool', 'cool_desert', 0,
     'challenge', 100),
    ('cold_blooded', 'keep_your_cool', 'reikocars:radcore_aluminum', 'Cold Blooded', 'Keep 1,000 horsepower cool for 40 seconds flat out with a radiator you built', 'cool_thousand', 0, 'challenge',
     100),
    ('on_the_rollers', 'some_assembly', 'reikocars:dyno', 'On the Rollers', 'Measure a custom car on a dyno', 'dyno', 0, 'task', 0),
    ('four_digits', 'on_the_rollers', 'reikocars:supercharger_roots', 'Four Digits', 'Make 1,000 horsepower on a dyno', 'dyno_power', 1000, 'challenge', 100),
    ('chips_fly', 'some_assembly', 'reikocars:lathe', 'Chips Fly', 'Make a part by hand, on a Lathe and a Milling Machine', 'machined', 0, 'task', 0),
    ('signature_move', 'chips_fly', 'reikocars:crank_forged', 'Signature Move', 'Fit a part with your own name on it', 'own_work', 0, 'task', 0),
    ('from_a_flat_sheet', 'some_assembly', 'reikocars:sheet_metal_bench', 'From a Flat Sheet', 'Shape a panel at a Sheet Metal Bench and put your name on it', 'panel_shaped', 0,
     'task', 0),
    ('one_of_one', 'from_a_flat_sheet', 'reikocars:hood_handmade', 'One of One', 'Have a custom car with both a hood and fenders shaped by hand', 'one_of_one', 0, 'goal', 0),
    ('knock_knock', 'from_a_flat_sheet', 'reikocars:door_handmade', 'Knock, Knock', 'Shape a door of your own at a Sheet Metal Bench', 'own_door', 0, 'task', 0),
    ('four_of_a_kind', 'knock_knock', 'minecraft:iron_door', 'Four of a Kind', 'Shape four doors at once, all alike', 'four_doors', 0, 'goal', 0),
    ('raise_the_roof', 'from_a_flat_sheet', 'reikocars:roof_handmade', 'Raise the Roof', 'Shape a roof that stands 20 centimeters higher than a flat one', 'raised_roof', 0, 'task', 0),
    ('tail_feathers', 'from_a_flat_sheet', 'reikocars:trunk_handmade', 'Tail Feathers', 'Turn up the back edge of a trunk lid far enough to press the car down at speed', 'ducktail', 0, 'task', 0),
    ('skin_deep', 'one_of_one', 'reikocars:sheet_metal_bench', 'Skin Deep', 'Have a custom car whose hood, fenders, doors, roof and trunk lid were all shaped by hand', 'whole_skin', 0, 'challenge',
     100),
    ('within_a_hair', 'chips_fly', 'reikocars:pistons_race', 'Within a Hair', 'Make a Masterpiece of a part', 'masterpiece', 0, 'challenge', 100),
    ('master_machinist', 'chips_fly', 'reikocars:milling_machine', 'Old Hand', 'Become a Master Machinist', 'machinist', 3, 'goal', 50),
    # Frames of people's own.
    ('back_of_a_napkin', 'some_assembly', 'reikocars:frame_table', 'Back of a Napkin', 'Draw a frame of your own at a Frame Table and cut the tubes for it', 'frame_drawn', 0,
     'task', 0),
    ('good_bones', 'back_of_a_napkin', 'reikocars:chromoly_tube', 'Good Bones', 'Weld every joint of a frame of your own', 'own_frame', 0, 'goal', 25),
    # Big rigs and buses of people's own.
    ('thinking_big', 'back_of_a_napkin', 'reikocars:day_cab_frame', 'Thinking Big', 'Draw a big rig or a bus at a Frame Table and cut the tubes for it', 'heavy_drawn', 0, 'task', 0),
    ('bigger_bones', 'thinking_big', 'reikocars:steel_tube', 'Bigger Bones', 'Weld every joint of a big rig or a bus you drew', 'own_heavy', 0, 'goal', 50),
    ('pulling_its_weight', 'bigger_bones', 'reikocars:tow_fifth', 'Pulling Its Weight', 'Hitch a semi-trailer to a big rig you drew', 'drawn_rig', 0, 'goal', 50),
    ('room_for_two_more', 'bigger_bones', 'reikocars:school_bus_frame', 'Room for Two More', 'Open the doors at a bus stop, in a bus you drew with more rows of seats than it came with', 'long_bus', 0, 'goal', 50),
    ('cheating_the_wind', 'bigger_bones', 'minecraft:feather', 'Cheating the Wind', 'Drive a big rig or a bus you drew at 35 mph, with lines the wind slips round', 'slippery_heavy', 0, 'challenge', 100),
    # Motorcycles of people's own.
    ('tank_you', 'on_two_wheels', 'reikocars:motorcycle_bench', 'Tank You Very Much', 'Beat and weld a gas tank of your own at a Motorcycle Bench', 'own_tank', 0, 'task', 0),
    ('holds_water', 'tank_you', 'minecraft:water_bucket', 'Holds Water', 'Weld a gas tank so well that not one bubble comes out of it the first time under water', 'holds_water', 0, 'goal', 25),
    ('behind_bars', 'on_two_wheels', 'reikocars:bars_handmade', 'Behind Bars', 'Bend and wire handlebars of your own at a Motorcycle Bench', 'own_bars', 0, 'task', 0),
    ('reach_for_the_sky', 'behind_bars', 'minecraft:feather', 'Reach for the Sky', 'Make handlebars 20 inches high or more', 'reach_for_the_sky', 0, 'task', 0),
    ('out_of_your_head', 'on_two_wheels', 'reikocars:tank_handmade', 'Straight Out of Your Head', 'Finish a motorcycle whose frame, gas tank and handlebars were all drawn and made by hand', 'own_motorcycle', 0, 'challenge', 100),
    ('wind_breaker', 'on_two_wheels', 'reikocars:fairing_handmade', 'Wind Breaker', 'Roll, cut and fasten a fairing of your own at a Motorcycle Bench', 'own_fairing', 0, 'task', 0),
    ('slippery_customer', 'wind_breaker', 'minecraft:phantom_membrane', 'Slippery Customer', 'Make a fairing that leaves a quarter less wind to push against', 'slips_through', 0, 'goal', 25),
    ('tail_to_tell', 'on_two_wheels', 'reikocars:tail_handmade', 'A Tail to Tell', 'Make a tail cowl or a rear fender of your own at a Motorcycle Bench', 'own_tail', 0, 'task', 0),
    ('saddle_up', 'on_two_wheels', 'reikocars:saddle_handmade', 'Saddle Up', 'Carve, sew and tack down a saddle of your own at a Motorcycle Bench', 'own_saddle', 0, 'task', 0),
    ('not_a_stitch_wrong', 'saddle_up', 'minecraft:string', 'Not a Stitch Out of Place', 'Sew a saddle without once leaving the line, and pull it tight without tearing it', 'straight_seam', 0, 'goal', 25),
    ('head_to_tail', 'wind_breaker', 'reikocars:motorcycle_bench', 'Dressed Head to Tail', 'Finish a motorcycle whose fairing, handlebars, gas tank, saddle and tail were all made by hand', 'head_to_tail', 0, 'challenge', 100),
    ('hot_metal', 'some_assembly', 'reikocars:wheel_foundry', 'Hot Metal', 'Cast a rim of your own at a Wheel Foundry', 'cast_rim', 0, 'task', 0),
    ('new_tire_smell', 'some_assembly', 'reikocars:tire_press', 'New Tire Smell', 'Cure a tire of your own in a Tire Press', 'cured_tire', 0, 'task', 0),
    ('leave_your_mark', 'new_tire_smell', 'reikocars:tire_mud', 'Leave Your Mark', 'Make a tire with a tread you drew yourself', 'own_tread', 0, 'goal', 0),
    ('on_the_bead', 'hot_metal', 'reikocars:tire_machine', 'Pop, Pop', 'Put a tire on a rim with a Tire Machine', 'mounted_tire', 0, 'task', 0),
    ('in_balance', 'on_the_bead', 'reikocars:wheel_balancer', 'A Balanced Life', 'Balance a wheel to within 5 grams', 'balanced_wheel', 0, 'goal', 25),
    # Brakes of people's own.
    ('stop_right_there', 'some_assembly', 'reikocars:brake_bench', 'Stop Right There', 'Make a brake of your own at a Brake Bench', 'own_brake', 0, 'task', 0),
    ('cherry_red', 'stop_right_there', 'reikocars:brake_handmade', 'Cherry Red', 'Brake till a disc of your own glows', 'glowing_brakes', 0, 'task', 0),
    ('sinking_feeling', 'cherry_red', 'minecraft:magma_cream', 'That Sinking Feeling', 'Ask so much of your brakes that they fade', 'brake_fade', 0, 'task', 0),
    ('flat_as_a_pancake', 'cherry_red', 'reikocars:lathe', 'Flat as a Pancake', 'Turn a warped disc flat again at a Brake Bench', 'skimmed_disc', 0, 'goal', 25),
    ('fair_share', 'stop_right_there', 'reikocars:bias_knob', 'Fair Share', 'Set the balance between front and rear brakes just right, on a car with two of your own', 'brake_balance', 0, 'goal', 50),
    # Dashboards of people's own.
    ('on_the_dash', 'some_assembly', 'reikocars:dash_bench', 'Dash It All', 'Make a dashboard of your own at a Dashboard Bench', 'own_dashboard', 0, 'task', 0),
    ('all_the_switches', 'on_the_dash', 'reikocars:switches_cockpit', 'Prepare for Takeoff', 'Make a dashboard with 12 switches or more', 'many_switches', 0, 'goal', 25),
    ('need_to_know', 'on_the_dash', 'reikocars:gauges_nixie', 'Need to Know', 'Make a dashboard with 8 gauges or more', 'many_gauges', 0, 'goal', 25),
    ('gloves_optional', 'on_the_dash', 'minecraft:leather', 'Gloves Optional', 'Put something in the glovebox of a dashboard of your own', 'glovebox', 0, 'task', 0),
    # Grilles, bumpers and spoilers of people's own.
    ('face_lift', 'some_assembly', 'reikocars:body_kit_bench', 'Face Lift', 'Make a grille, a bumper or a spoiler of your own at a Body Kit Bench', 'own_body_kit', 0, 'task', 0),
    ('riveting', 'face_lift', 'minecraft:iron_nugget', 'Riveting Stuff', 'Get every rivet just right', 'perfect_rivets', 0, 'goal', 25),
    ('high_beams', 'face_lift', 'minecraft:glowstone', 'Moth Magnet', 'Make a bumper with 6 lamps in it or more', 'many_lamps', 0, 'task', 0),
    ('glued_down', 'face_lift', 'minecraft:slime_ball', 'Glued to the Road', 'Make a spoiler that adds 9% grip at speed or more', 'glued_down', 0, 'goal', 25),
    ('about_face', 'face_lift', 'reikocars:grille_handmade', 'About Face', 'Have a custom car with a grille, two bumpers and a spoiler that were all drawn by hand', 'whole_kit', 0, 'goal', 50),
    # More axles, and steering with all of them.
    ('more_is_more', 'some_assembly', 'reikocars:xaxle_drive', 'More Is More', 'Build a car with three axles', 'extra_axles', 1, 'task', 0),
    ('eight_is_enough', 'more_is_more', 'reikocars:xaxle_portal', 'Eight Is Enough', 'Build a car with four axles', 'extra_axles', 2, 'goal', 50),
    ('tuck_your_feet_up', 'more_is_more', 'reikocars:xaxle_lift', 'Tuck Your Feet Up', 'Raise a lift axle off the road', 'lift_axle', 0, 'task', 0),
    ('pinch_me', 'some_assembly', 'reikocars:steering_crab', 'Pinch Me', 'Switch a car to crab steering', 'crab_walk', 0, 'task', 0),
    ('parking_wizard', 'pinch_me', 'reikocars:steering_corner', 'Parking Wizard', 'Switch a car to drive straight sideways', 'drive_sideways', 0, 'goal', 25),
    # Exhaust headers of people's own.
    ('round_the_bend', 'some_assembly', 'reikocars:header_bench', 'Round the Bend', 'Bend and weld exhaust headers of your own at a Header Bench', 'own_headers', 0, 'task', 0),
    ('bundle_of_snakes', 'round_the_bend', 'reikocars:headers_handmade', 'Bundle of Snakes', 'Make twisty headers with every pipe within half an inch of the same length', 'bundle_of_snakes', 0, 'goal',
     25),
    ('potato_potato', 'round_the_bend', 'minecraft:potato', 'Potato, Potato', 'Make headers with one pipe 9 inches longer than another, just for the sound', 'lopsided_pipes', 0, 'task', 0),
    ('under_wraps', 'round_the_bend', 'minecraft:string', 'Under Wraps', 'Put wrapped headers of your own between an engine and its turbo', 'wrapped_turbo', 0, 'task', 0),
    ('full_song', 'round_the_bend', 'reikocars:dyno', 'In Full Song', 'Put a car on the Dyno whose own headers add 8% power or more', 'full_song', 0, 'goal', 50),
    # Mufflers of people's own.
    ('pipe_down', 'some_assembly', 'reikocars:muffler_bench', 'Pipe Down', 'Make a muffler of your own at a Muffler Bench', 'own_muffler', 0, 'task', 0),
    ('library_voice', 'pipe_down', 'minecraft:bookshelf', 'Library Voice', 'Make a muffler that keeps in 22 dB or more', 'quiet_muffler', 0, 'goal', 25),
    ('rooms_to_let', 'pipe_down', 'reikocars:muffler_handmade', 'Rooms to Let', 'Make a muffler with 4 empty rooms in it', 'empty_rooms', 0, 'task', 0),
    ('baa_humbug', 'pipe_down', 'minecraft:white_wool', 'Baa, Humbug', 'Pack a muffler with wool', 'wool_muffler', 0, 'task', 0),
    ('get_stuffed', 'pipe_down', 'reikocars:muffler_packing', 'Get Stuffed', 'Put fresh packing in a muffler of your own', 'repacked_muffler', 0, 'task', 0),
    ('drone_gone', 'pipe_down', 'minecraft:bell', 'Drone, Gone', 'Have a car with a muffler that swallows the very note its engine drones at on a long road', 'no_drone', 0, 'goal', 50),
    # Steering wheels and gear levers of people's own.
    ('get_a_grip', 'some_assembly', 'reikocars:carving_bench', 'Get a Grip', 'Make a steering wheel of your own at a Carving Bench', 'own_steering_wheel', 0, 'task', 0),
    ('stick_with_it', 'get_a_grip', 'reikocars:shifter_handmade', 'Stick With It', 'Make a shifter of your own at a Carving Bench', 'own_knob', 0, 'task', 0),
    ('steady_as_she_goes', 'get_a_grip', 'reikocars:wheel_handmade', 'Steady as She Goes', 'Make a steering wheel or a shifter that comes out 95 out of 100 or better', 'steady_hands', 0, 'challenge', 50),
    ('warm_and_fuzzy', 'get_a_grip', 'minecraft:pink_wool', 'Warm and Fuzzy', 'Make a steering wheel covered in fur', 'furry_wheel', 0, 'task', 0),
    ('heavy_handed', 'stick_with_it', 'minecraft:gold_ingot', 'Heavy-Handed', 'Turn a knob so heavy it halves the grinding of a worn gearbox', 'heavy_knob', 0, 'goal', 25),
    # Springs, shocks and forks of people's own.
    ('boing', 'some_assembly', 'reikocars:spring_bench', 'Boing', 'Wind a pair of springs of your own at a Spring Bench', 'own_springs', 0, 'task', 0),
    ('shock_therapy', 'boing', 'reikocars:shocks_handmade', 'Shock Therapy', 'Fill and bleed a pair of shocks of your own at a Spring Bench', 'own_shocks', 0, 'task', 0),
    ('stick_a_fork_in_it', 'boing', 'reikocars:fork_handmade', 'Stick a Fork in It', 'Make a fork or a pair of shocks of your own for a motorcycle', 'own_bike_suspension', 0, 'task', 0),
    ('spring_in_your_step', 'boing', 'reikocars:springs_handmade', 'A Spring in Your Step', 'Make springs, shocks or a fork that come out 95 out of 100 or better', 'spring_in_your_step', 0, 'challenge', 50),
    ('stiff_upper_lip', 'boing', 'reikocars:springs_load', 'Stiff Upper Lip', 'Wind springs two and a half times as stiff as an ordinary car\'s', 'stiff_upper_lip', 0, 'goal', 25),
    ('spring_cleaning', 'boing', 'minecraft:magma_cream', 'Spring Cleaning', 'Harden a pair of sagged springs until they\'re as good as new', 'spring_cleaning', 0, 'task', 0),
    ('goldilocks', 'some_assembly', 'reikocars:shock_spanner', 'Goldilocks', 'Click a motorcycle round with a Shock Spanner until both ends are just right', 'goldilocks', 0, 'goal', 25),
    # Seats of people's own.
    ('take_a_seat', 'some_assembly', 'reikocars:seat_bench', 'Take a Seat', 'Make seats of your own at a Seat Bench', 'own_seats', 0, 'task', 0),
    ('snug_fit', 'take_a_seat', 'reikocars:seat_handmade', 'Snug as a Bug', 'Make seats that come out 95 out of 100 or better', 'snug_fit', 0, 'challenge', 50),
    ('dressed_to_match', 'take_a_seat', 'reikocars:upholstery', 'Dressed to Match', 'Cover the seats you make in a roll you sewed yourself', 'own_roll', 0, 'task', 0),
    ('bear_hug', 'take_a_seat', 'minecraft:honeycomb', 'Bear Hug', 'Make seats that hold you 75% or better', 'bear_hug', 0, 'goal', 25),
    ('couch_potato', 'take_a_seat', 'minecraft:baked_potato', 'Couch Potato', 'Make seats with 85% comfort or more', 'couch_potato', 0, 'task', 0),
    # Roll cages of people's own.
    ('raising_the_bar', 'some_assembly', 'reikocars:cage_bench', 'Raising the Bar', 'Bend and weld a roll cage of your own at a Cage Bench', 'own_cage', 0, 'task', 0),
    ('dead_square', 'raising_the_bar', 'reikocars:cage_handmade', 'Fair and Square', 'Make a roll cage that comes out 95 out of 100 or better', 'dead_square', 0, 'challenge', 50),
    ('all_four_sides', 'raising_the_bar', 'minecraft:shield', 'From All Sides', 'Make a roll cage that keeps off 75% or more from ahead, both sides, behind and above', 'all_four_sides', 0, 'goal', 25),
    ('light_and_strong', 'raising_the_bar', 'minecraft:feather', 'Skin and Bones', 'Make a chromoly or alloy roll cage of 32 kg or less that keeps off 75% or more, taking all sides together', 'light_and_strong', 0, 'goal', 25),
    ('cage_match', 'raising_the_bar', 'minecraft:iron_bars', 'Cage Match', 'Live through a hard crash, hit where a handmade roll cage keeps off 60% or more', 'saved_by_the_cage', 0, 'goal', 25),
    ('lined_up', 'some_assembly', 'reikocars:alignment_rack', 'Straight and Narrow', 'Set a car up on an Alignment Rack', 'lined_up', 0, 'task', 0),
    ('on_rails', 'lined_up', 'reikocars:shocks_race', 'On Rails', 'Pick a car\'s springs and shocks yourself, and line it up to corner 5% harder than it did', 'on_rails', 0, 'goal', 50),
    ('even_tires', 'lined_up', 'reikocars:tire_pyrometer', 'Read the Rubber', 'Read a warm tire that\'s just as hot at both edges, on a car that\'s set up to corner', 'even_tires', 0,
     'goal', 50),
    ('stanced', 'lined_up', 'reikocars:suspension_stance', 'Weak at the Knees', 'Lean all four wheels in by 10 degrees or more', 'stanced', 0, 'task', 0),
    ('bright_idea', 'some_assembly', 'reikocars:lamp_bench', 'Bright Idea', 'Make a pair of headlights of your own at a Lamp Bench', 'own_headlights', 0, 'task', 0),
    ('last_thing_they_see', 'bright_idea', 'reikocars:taillights_handmade', 'The Last Thing They See', 'Make a pair of taillights of your own', 'own_taillights', 0, 'task', 0),
    ('showtime', 'bright_idea', 'reikocars:lights_handmade', 'Showtime', 'Make lights that come on in an order you painted yourself', 'own_light_show', 0, 'goal', 0),
    ('clear_cut', 'some_assembly', 'reikocars:glass_bench', 'Clear Cut', 'Cut a pane of your own at a Glass Bench', 'own_glass', 0, 'task', 0),
    ('rose_tinted', 'clear_cut', 'reikocars:suction_cups', 'Rose-Tinted', 'Put glass of your own in a window of a custom car', 'new_glass', 0, 'task', 0),
    ('eye_opener', 'clear_cut', 'reikocars:window_glass', 'Eye-Opener', 'Cut a window where there never was one', 'cut_window', 0, 'goal', 0),
    ('let_the_sun_in', 'eye_opener', 'minecraft:sunflower', 'Let the Sun In', 'Put a sunroof that opens in a roof', 'own_sunroof', 0, 'goal', 25),
    ('ups_and_downs', 'some_assembly', 'reikocars:car_lift', 'Look Out Below', 'Raise a car on a Car Lift', 'car_lift', 0, 'task', 0),
    ('heart_transplant', 'ups_and_downs', 'reikocars:engine_hoist', 'Heart Transplant', 'Lift an engine out of a car with an Engine Hoist, and set one in',
     ['hoist_out', 'hoist_in'], 0, 'goal', 0),
    ('not_from_the_factory', 'heart_transplant', 'reikocars:engine_big_v8', "They Didn't Come With That", 'Get a ready-made car running with another engine in it',
     'restomod', 0, 'goal', 0),
    ('sleeper', 'not_from_the_factory', 'reikocars:minivan', 'Sleeper', 'Put at least twice the power it came with in a minivan or a van', 'sleeper', 0,
     'challenge', 100),
    ('hold_on_tight', 'some_assembly', 'reikocars:nitrous_single', 'Hold On Tight', 'Use nitrous', 'nitrous', 0, 'task', 0),
    ('all_bottled_up', 'hold_on_tight', 'reikocars:nosbottle_steel', 'All Bottled Up', 'Put a nitrous bottle together on an Engine Stand', 'bottle_builder', 0, 'task', 0),
    ('proof_in_the_pumping', 'all_bottled_up', 'reikocars:nitrous_bench', 'The Proof Is in the Pumping', 'Pump up a bottle you rolled yourself, and stop right on the mark', 'proof_tested', 0,
     'challenge', 50),
    ('let_off_steam', 'all_bottled_up', 'reikocars:bottlewarmer_heater', 'Let Off Some Steam', 'Get a nitrous bottle so hot that its safety disc gives way', 'bottle_pops', 0, 'task', 0),
    ('stage_presence', 'hold_on_tight', 'reikocars:nosstage_fogger', 'Stage Presence', 'Put a nitrous stage together on an Engine Stand', 'stage_builder', 0, 'task', 0),
    ('homebrew', 'stage_presence', 'reikocars:nosjets_brass', 'Home Brew', 'Spray nitrous that you built by hand', 'own_nitrous', 0, 'goal', 0),
    ('clearing_your_throat', 'homebrew', 'reikocars:purge_tower', 'Ahem', 'Clear your nitrous lines in a big white cloud', 'purged', 0, 'task', 0),
    ('three_course_meal', 'homebrew', 'reikocars:noscontrol_stages', 'Three-Course Meal', 'Have three stages of nitrous spraying at once', 'three_stages', 0, 'goal', 50),
    ('big_shot', 'three_course_meal', 'reikocars:nosstage_direct', 'Big Shot', 'Spray 500 horsepower of nitrous, and live', 'big_shot', 0, 'challenge', 100),
    ('gesundheit', 'homebrew', 'reikocars:nosstage_plate', 'Gesundheit', 'Spray too much nitrous into an engine that\'s hardly turning', 'nitrous_cough', 0, 'task', 0),
    ('meltdown', 'homebrew', 'reikocars:pistons_cast', 'Meltdown', 'Break an engine with nitrous', 'nitrous_melt', 0, 'task', 0),
    ('all_the_gears', 'some_assembly', 'reikocars:transmission_manual6', 'Row Your Own', 'Go up through every gear with your own foot on the clutch, and miss none',
     'all_the_gears', 0, 'task', 0),
    ('money_shift', 'all_the_gears', 'reikocars:transmission_manual4', 'Money Shift', 'Shift into far too low a gear, far too fast', 'money_shift', 0, 'task', 0),
    ('hop', 'some_assembly', 'reikocars:suspension_hydraulic', 'Hop to It', 'Time your bounces until your hydraulics throw the car as high as they can', 'hop', 0,
     'goal', 0),
    ('this_high', 'hop', 'reikocars:hop_stick', 'You Must Be This High', 'Hop a car 30 inches up a Hop Stick', 'hop_stick', 0, 'task', 0),
    ('sky_high', 'this_high', 'reikocars:pumps_show', 'Sky High', 'Hop a car 80 inches up a Hop Stick', 'sky_high', 0, 'challenge', 100),
    ('three_wheel', 'hop', 'reikocars:rim_wire', 'Three-Wheel Motion', 'Drive on hydraulics with a wheel up in the air', 'three_wheel', 0, 'task', 0),
    ('wake_the_neighbors', 'some_assembly', 'reikocars:muffler_race', 'Wake the Neighbors', 'Rev a custom car that\'s louder than anyone would like', 'loud_exhaust', 0,
     'task', 0),
    ('show_off', 'some_assembly', 'reikocars:sub_twin', 'Pop the Trunk', 'Park, open the trunk and let your subwoofers show off', 'show_off', 0, 'goal', 0),
    ('wall_of_sound', 'show_off', 'reikocars:sub_wall', 'Wall of Sound', 'Show off with a system that can be heard streets away', 'loudest_system', 0, 'challenge', 100),
    # Speaker boxes of people's own.
    ('box_office', 'some_assembly', 'reikocars:speaker_bench', 'Box Office Hit', 'Build a speaker box of your own at a Speaker Bench', 'own_speaker_box', 0, 'task', 0),
    ('not_a_whisper', 'box_office', 'reikocars:sub_handmade', 'Not a Whisper', 'Build a speaker box that comes out 95 out of 100 or better', 'airtight', 0, 'challenge', 50),
    ('nothing_to_hide', 'box_office', 'minecraft:glass', 'Nothing to Hide', 'Build a speaker box you can see right through, with a light in it', 'nothing_to_hide', 0, 'task', 0),
    ('felt_not_heard', 'box_office', 'minecraft:sculk_sensor', 'Felt, Not Heard', 'Tune a port to 28 Hz or lower, where your ears give up', 'below_the_music', 0, 'goal', 25),
    ('a_tight_squeeze', 'box_office', 'reikocars:rear_wagon', 'A Tight Squeeze', 'Fit a speaker box of your own that takes up nine tenths of the room there was', 'tight_squeeze', 0, 'goal', 50),
    ('was_that_important', 'some_assembly', 'reikocars:exhaust_stock', 'Was That Important?', 'Have a part with loose bolts fall off while you\'re driving',
     'part_fell_off', 0, 'task', 0),
    ('doors_up', 'some_assembly', 'reikocars:hinges_scissor', 'Doors Up', 'Open a car door that goes up instead of out', 'doors_up', 0, 'task', 0),
    ('wink', 'some_assembly', 'reikocars:lights_popup', 'Wink Wink', 'Wink your pop-up headlights at somebody', 'wink', 0, 'task', 0),
    ('badge_of_honor', 'root', 'reikocars:badge', 'Badge of Honor', 'Put a badge you designed on a car', 'own_badge', 0, 'task', 0),
    ('thats_a_wrap', 'root', 'reikocars:car_wrap', 'That\'s a Wrap', 'Put a wrap on a car', 'own_wrap', 0, 'task', 0),
    ('pull_a_line', 'root', 'reikocars:striping_brush', 'Pull a Line', 'Paint a pinstripe on a car with a Striping Brush', 'pinstripes', 0, 'task', 0),
    ('steady_hand', 'pull_a_line', 'minecraft:gold_ingot', 'Steady Hand', 'Paint 60 pinstripes with one brush', 'steady_hand', 60, 'goal', 0),
    ('fresh_threads', 'some_assembly', 'reikocars:sewing_machine', 'Fresh Threads', 'Cover something inside a custom car in upholstery you sewed', 'reupholstered', 0,
     'task', 0),
    ('matching_set', 'fresh_threads', 'reikocars:seat_tuck', 'Matching Set', 'Have everything inside a custom car covered in the same upholstery', 'matching_interior', 0,
     'goal', 0),
    ('on_paper', 'some_assembly', 'reikocars:blueprint', 'On Paper', 'Draw a blueprint of a custom car', 'blueprint', 0, 'task', 0),
    ('drawing_board', 'on_paper', 'minecraft:spyglass', 'Drawing Board', 'Plan a car in the Build Planner, and draw it on a blueprint', 'planned', 0, 'task', 0),
    ('paper_trail', 'on_paper', 'reikocars:box_trailer', 'Paper Trail', 'Draw a blueprint of a trailer', 'trailer_blueprint', 0, 'task', 0),
    ('one_step', 'some_assembly', 'reikocars:car_wrench', 'One Step at a Time', 'Build a car with the First Build showing you how, and drive it 100 blocks', 'first_build', 0, 'task', 50),
    ('flames_make_it_faster', 'some_assembly', 'minecraft:blaze_powder', 'Flames Make It Faster', 'Paint flames on a custom car at a Tuning Bench', 'flames', 0,
     'task', 0),
    ('hitch_it_yourself', 'some_assembly', 'reikocars:tandem_trailer_frame', 'Hitch It Yourself', 'Build a trailer from the frame up, ready for the road',
     'built_trailer', 0, 'goal', 0),
    ('what_could_go_wrong', 'hitch_it_yourself', 'reikocars:axle_heavy', 'What Could Go Wrong?', 'Set off with more on a trailer than it can bear',
     'overloaded', 0, 'task', 0),
    ('bring_it_along', 'back_of_a_napkin', 'reikocars:small_trailer_frame', 'Bring It Along', 'Draw a trailer of your own at a Frame Table and cut the tubes for it', 'trailer_drawn', 0,
     'task', 0),
    ('it_holds', 'bring_it_along', 'reikocars:welder', 'It Holds!', 'Weld every joint of a trailer you drew', 'own_trailer', 0, 'goal', 25),
    ('beast_of_burden', 'it_holds', 'reikocars:gooseneck_trailer_frame', 'Beast of Burden', 'Haul 5,000 kg on a trailer you drew, and don\'t overload it', 'own_trailer_load', 0, 'goal', 50),
    ('tail_wags_the_dog', 'it_holds', 'minecraft:bone', 'The Tail Wags the Dog', 'Tow a trailer you drew with too little weight on its hitch', 'own_trailer_sways', 0, 'task', 0),
    ('reeled_in', 'some_assembly', 'reikocars:winch_electric', 'Reeled In', 'Winch a car or a trailer in from 8 blocks off', 'winched', 0, 'task', 0),
    ('snow_day', 'some_assembly', 'reikocars:plow_straight', 'Snow Day', 'Plow the snow off a good stretch of road', 'plowed', 0, 'task', 0),
    ('flattened', 'some_assembly', 'reikocars:tire_monster', 'Flattened', 'Drive a monster truck, or a tank, over a car', 'crushed_car', 0, 'task', 0),
    ('making_room', 'flattened', 'reikocars:track_spiked', 'Making Room', 'Flatten five cars with the same truck', 'car_crusher', 0, 'goal', 0),
    ('it_floats', 'some_assembly', 'reikocars:hull_boat', 'It Floats!', 'Drive a custom car into the water, and keep going', 'amphibious', 0, 'task', 0),
    ('light_it_up', 'some_assembly', 'reikocars:jet_turbojet', 'Light It Up', 'Light the jet on a custom car', 'jet_car', 0, 'task', 0),
    ('hold_my_drink', 'light_it_up', 'reikocars:jet_fighter', 'Hold My Drink', 'Do 70 mph with a jet behind you', 'jet_fast', 0, 'challenge', 100),

    # Semis and buses
    ('eighteen_wheels', 'some_assembly', 'reikocars:long_nose_frame', 'Eighteen Wheels', 'Hitch a semi-trailer to a big rig you put together', 'own_rig', 0, 'goal', 50),
    ('home_is_the_road', 'eighteen_wheels', 'reikocars:sleeper_studio', 'Home Is the Road', 'Spend the night in a sleeper', 'sleeper_cab', 0, 'task', 0),
    ('next_town_over', 'eighteen_wheels', 'reikocars:roofext_train_horns', 'The Next Town Over', 'Blow a train horn from behind the wheel', 'train_horn', 0, 'task', 0),
    ('all_aboard', 'some_assembly', 'reikocars:school_bus_frame', 'All Aboard', 'Open the doors at a bus stop, in a bus you put together', 'own_bus', 0, 'goal', 0),

    # Wear and servicing
    ('under_the_hood', 'some_assembly', 'reikocars:socket_wrench', 'Under the Hood', 'Put a new part in a custom car that needs servicing', 'serviced', 0, 'task', 0),
    ('check_engine', 'under_the_hood', 'reikocars:oxygen_sensor', 'Check Engine', 'Drive a custom car until its check engine light comes on', 'check_engine', 0, 'task', 0),
    ('diagnosis', 'check_engine', 'reikocars:scan_tool', 'Diagnosis', 'Find a bad part by testing it with a Scan Tool', 'found_fault', 0, 'task', 0),
    ('light_goes_out', 'diagnosis', 'reikocars:relay', 'The Light Goes Out', 'Fix everything a check engine light was on for, then clear the codes', 'light_out', 0, 'goal', 50),
    ('something_snapped', 'under_the_hood', 'reikocars:drive_belt', 'Something Snapped', 'Drive on an old belt until it breaks', 'belt_snapped', 0, 'task', 0),
    ('oil_change', 'under_the_hood', 'reikocars:motor_oil', 'Fresh Oil', 'Drain the old oil out of a custom car and pour in new', 'oil_change', 0, 'task', 0),
    ('you_forgot_the_pan', 'oil_change', 'reikocars:drain_pan', 'You Forgot the Pan', 'Drain the oil with no Drain Pan under the car', 'oil_on_the_floor', 0, 'task', 0),

    # Electric and hybrid
    ('batteries_included', 'some_assembly', 'reikocars:pack_tray', 'Batteries Included', 'Get a custom car running on a battery pack you filled a module at a time',
     'pack_builder', 0, 'goal', 0),
    ('wound_up', 'block_party', 'reikocars:windings_hairpin', 'Wound Up', 'Put an electric motor together on an Engine Stand', 'motor_builder', 0, 'task', 0),
    ('going_in_circles', 'wound_up', 'reikocars:winding_bench', 'Going in Circles', 'Wind the coils of an electric motor yourself at a Winding Bench', 'own_coils', 0, 'goal', 0),
    ('no_room_to_spare', 'going_in_circles', 'minecraft:copper_ingot', 'No Room to Spare', 'Pack the slots of a stator with flat wire until 70% is metal, and do it neatly', 'no_room_to_spare', 0, 'goal', 25),
    ('opposites_attract', 'wound_up', 'reikocars:rotor_handmade', 'Opposites Attract', 'Make a rotor of your own at a Winding Bench', 'opposites_attract', 0, 'goal', 0),
    ('animal_magnetism', 'opposites_attract', 'minecraft:lodestone', 'Animal Magnetism', 'Make a rotor with lodestone magnets', 'animal_magnetism', 0, 'goal', 25),
    ('cell_by_cell', 'batteries_included', 'reikocars:cell_bench', 'Cell by Cell', 'Roll, fill and weld a battery module yourself at a Cell Bench', 'own_cells', 0, 'goal', 0),
    ('production_run', 'cell_by_cell', 'reikocars:module_handmade', 'Production Run', 'Make six battery modules in one go, and make them well', 'production_run', 0, 'goal', 25),
    ('plug_and_play', 'on_two_wheels', 'reikocars:pack_bike_four', 'Plug and Play', 'Get a custom motorcycle running on a battery pack you filled a module at a time', 'bike_pack_builder', 0, 'goal', 0),
    ('current_events', 'cell_by_cell', 'reikocars:engine_hub_dual', 'Current Events', 'Drive on nothing but coils, a rotor and battery modules that were all made by hand', 'drove_own_electric', 0, 'challenge', 100),
    ('something_for_nothing', 'batteries_included', 'reikocars:brake_sport', 'Something for Nothing', 'Put 2,000 MJ back in the pack by slowing down', 'regen', 0,
     'task', 0),
    ('range_anxiety', 'batteries_included', 'minecraft:redstone_torch', 'Range Anxiety', 'Run an electric custom car flat on the way somewhere', 'ran_flat', 0, 'task', 0),
    ('full_by_morning', 'root', 'reikocars:home_charger', 'Full by Morning', 'Plug a car in at a charger on your own wall', 'home_charge', 0, 'task', 0),
    ('sneaking_out', 'some_assembly', 'reikocars:assist_flywheel', 'Sneaking Out', 'Drive a hybrid 300 blocks without waking its engine', 'hybrid_quiet', 0, 'goal', 0),

    # Campers and food trucks
    ('van_life', 'some_assembly', 'reikocars:bed_platform', 'Van Life', 'Spend the night in a camper you put together', 'van_life', 0, 'task', 0),
    ('happy_campers', 'van_life', 'reikocars:awning_canvas', 'Happy Campers', 'Roll out an awning beside a custom camper', 'camped', 0, 'task', 0),
    ('home_cooking', 'van_life', 'reikocars:kitchen_galley', 'Home Cooking', 'Cook something in the back of a custom camper or food truck', 'home_cooking', 0, 'task', 0),
    ('order_up', 'some_assembly', 'reikocars:counter_awning', 'Order Up', 'Open a food truck, with something on its menu', 'food_truck', 0, 'task', 0),
    ('first_dollar', 'order_up', 'reikocars:burger', 'The First Dollar', 'Sell something from your food truck, to a player or a villager', 'first_sale', 0, 'goal', 0),

    # Expedition rigs
    ('room_with_a_view', 'some_assembly', 'reikocars:roofext_tent', 'Room With a View', 'Spend the night in a tent on the roof of a custom car', 'rooftop_tent', 0, 'task', 0),
    ('tailgate_party', 'room_with_a_view', 'reikocars:drawers_slide', 'Tailgate Party', 'Cook something in a drawer kitchen', 'tailgate_cooking', 0, 'task', 0),
    ('fresh_as_a_daisy', 'room_with_a_view', 'reikocars:water_tank_shower', 'Fresh as a Daisy', 'Take a shower beside a custom car', 'roof_shower', 0, 'task', 0),
    ('the_last_can', 'room_with_a_view', 'reikocars:jerry_can', 'The Last Can', 'Fill an empty tank from the Jerry Cans on the rack', 'jerry_can', 0, 'task', 0),
    ('house_call', 'some_assembly', 'reikocars:workshop_kit', 'House Call', 'Repair a car out on the road with the welder on a workshop truck', 'roadside_repair', 0, 'task', 0),
    ('up_in_the_air', 'house_call', 'reikocars:crane_electric', 'Up in the Air', 'Hang a car from the crane of a workshop truck', 'crane_lift', 0, 'task', 0),
    ('heart_surgery', 'up_in_the_air', 'reikocars:crane_davit', 'Heart Surgery', 'Lift an engine out of a car, or into one, with the crane of a workshop truck', 'crane_engine', 0, 'goal', 0),
    ('bright_spark', 'house_call', 'reikocars:shoppower_welder', 'Bright Spark', 'Start a car that has a flat battery from a workshop truck', 'roadside_start', 0, 'task', 0),
    ('full_service', 'house_call', 'reikocars:fluids_fuel', 'Full Service', 'Fill up a car from the tank on a workshop truck', 'fuel_call', 0, 'task', 0),
    ('mobile_office', 'house_call', 'reikocars:workbench_fold', 'Mobile Office', 'Make a part at the workbench on a workshop truck', 'roadside_bench', 0, 'task', 0),
    ('night_shift', 'house_call', 'reikocars:worklight_mast', 'Night Shift', 'Turn on the work lights of a workshop truck in the dark', 'night_shift', 0, 'task', 0),
    ('deep_breath', 'some_assembly', 'reikocars:snorkel_ram', 'Deep Breath', 'Drive a custom car through water that is over its hood, and out on the other side', 'river_crossing', 0,
     'goal', 0),
    ('hydrolocked', 'some_assembly', 'minecraft:water_bucket', 'Hydrolocked', 'Drown the engine of a custom car', 'hydrolocked', 0, 'task', 0),

    # On the farm
    ('built_tractor', 'built_not_bought', 'reikocars:utility_tractor_frame', 'Farm Strong', 'Build a custom tractor or a combine from the frame up', 'built_tractor', 0, 'goal', 0),
    ('field_work', 'some_assembly', 'reikocars:farm_tool_disc', 'Field Day', 'Hitch a tool to a tractor, let it down and work a field with it', 'field_work', 0, 'task', 0),
    ('plowed_up', 'field_work', 'minecraft:friend_pottery_sherd', 'What Turned Up', 'Plow up something that somebody lost a long time ago', 'plowed_up', 0, 'task', 0),
    ('nine_wide', 'field_work', 'reikocars:farm_imp_wings', 'Wingspan', 'Work nine blocks at once', 'nine_wide', 0, 'goal', 0),
    ('baled', 'field_work', 'reikocars:meadow_bale', 'Make Hay', 'Tie up a bale with a Square Baler', 'baled', 0, 'task', 0),
    ('round_bale', 'baled', 'reikocars:round_hay_bale', 'On a Roll', 'Roll up a round bale', 'round_bale', 0, 'task', 0),
    ('harvested', 'built_tractor', 'reikocars:farm_header_grain', 'Bring It In', 'Harvest a crop with a combine', 'harvested', 0, 'goal', 0),
    ('unloaded', 'harvested', 'reikocars:farm_auger_long', 'Pouring It On', "Empty a combine's grain tank through its auger", 'unloaded', 0, 'task', 0),
    ('mowed_lawn', 'some_assembly', 'reikocars:grass_clippings', 'Get Off My Lawn', 'Mow grass with a deck under a tractor', 'mowed_lawn', 0, 'task', 0),
    ('striped_lawn', 'mowed_lawn', 'reikocars:farm_deck_stripe', 'Earning Your Stripes', 'Mow 100 blocks of lawn in stripes without lifting the deck', 'striped_lawn', 0, 'goal', 0),
    ('loader', 'some_assembly', 'reikocars:farm_loader', 'Heavy Bucket', 'Dig something up with a Front Loader', 'loader', 0, 'task', 0),

    # Bodywork by hand
    ('panel_beater', 'root', 'reikocars:body_hammer', 'Panel Beater', 'Mend a whole side of a crashed car by hand: hammer, filler, sandpaper and paint', 'bodywork', 0,
     'task', 0),
    ('dead_flat', 'panel_beater', 'minecraft:iron_ingot', 'Dead Flat', 'Hammer a dent out so well that it needs no filler', 'metal_finish', 0, 'goal', 0),
    ('show_quality', 'panel_beater', 'reikocars:sanding_block', 'Show Quality', 'Mend a side with nothing on it less than Flawless', 'flawless_bodywork', 0, 'challenge', 100),
    ('good_from_afar', 'panel_beater', 'reikocars:body_filler', 'Good From Afar', 'Paint over bodywork that is far from good', 'bad_bodywork', 0, 'task', 0),

    # Plating, engraving and looking after paint
    ('elbow_grease', 'some_assembly', 'reikocars:buffing_wheel', 'Elbow Grease', 'Buff a part of a custom car to bare, shiny metal', 'buffed_part', 0, 'task', 0),
    ('heavy_metal', 'elbow_grease', 'reikocars:plating_tank', 'Heavy Metal', 'Plate a part in a Plating Tank', 'plated_part', 0, 'task', 0),
    ('triple_chrome', 'heavy_metal', 'minecraft:quartz', 'Triple Chrome', 'Chrome a part so well that it scores 90 or more', 'show_chrome', 0, 'goal', 50),
    ('gilding_the_lily', 'heavy_metal', 'minecraft:gold_ingot', 'Gilding the Lily', 'Plate a part, or only its edges, in gold', 'gold_trim', 0, 'goal', 0),
    ('written_in_steel', 'elbow_grease', 'reikocars:engravers_bench', 'Written in Steel', 'Engrave a part at an Engraver\'s Bench', 'engraved_part', 0, 'task', 0),

    # Carbon fiber and fiberglass
    ('breaking_the_mold', 'some_assembly', 'reikocars:layup_table', 'Breaking the Mold', 'Make a mold of a body part at a Layup Table', 'panel_mold', 0, 'task', 0),
    ('glass_half_full', 'breaking_the_mold', 'reikocars:fiberglass_cloth', 'Glass Half Full', 'Make a body part out of fiberglass', 'fiberglass_part', 0, 'task', 0),
    ('carbon_footprint', 'breaking_the_mold', 'reikocars:carbon_cloth', 'Carbon Footprint', 'Make a body part out of carbon fiber, or anything else but plain glass', 'carbon_part', 0, 'task', 0),
    ('pressure_cooker', 'carbon_footprint', 'reikocars:autoclave', 'Pressure Cooker', 'Bake a part in an Autoclave so well that it scores 90 or more', 'autoclave', 0, 'goal', 0),
    ('dream_weaver', 'pressure_cooker', 'reikocars:aramid_cloth', 'Dream Weaver', 'Make a carbon fiber or fiberglass part of 95% or better', 'flawless_weave', 0, 'challenge', 100),
    ('bounce_back', 'carbon_footprint', 'minecraft:slime_ball', 'Bounce Back', 'Hit something, and have your light body parts spring back', 'sprang_back', 0, 'task', 0),
    ('patch_things_up', 'breaking_the_mold', 'reikocars:patch_kit', 'Patch Things Up', 'Patch a cracked panel', 'patched_up', 0, 'task', 0),
    ('smooth_operator', 'squeaky_clean', 'reikocars:clay_bar', 'Smooth Operator', 'Take the grit out of the paint of a whole car with a Clay Bar', 'clayed_car', 0, 'task', 0),
    ('see_yourself_in_it', 'smooth_operator', 'reikocars:car_polisher', 'See Yourself in It', 'Polish a whole car to a mirror', 'polished_car', 0, 'goal', 0),
    ('wax_on_wax_off', 'smooth_operator', 'reikocars:car_wax', 'Wax On, Wax Off', 'Wax a whole car and wipe it off again', 'waxed_car', 0, 'task', 0),
    ('water_off_a_duck', 'see_yourself_in_it', 'reikocars:ceramic_coating', 'Water off a Duck', 'Give a whole car a ceramic coating', 'coated_car', 0, 'goal', 50),
    ('hard_as_glass', 'water_off_a_duck', 'reikocars:microfiber_cloth', 'Hard as Glass', 'Give a whole car a ceramic coating that holds 90% or more', 'flawless_coating', 0, 'challenge', 100),

    # Cutting and welding
    ('chop_shop', 'some_assembly', 'reikocars:angle_grinder', 'Chop Shop', 'Cut the roof off a custom car and weld it back on lower', 'chopped', 0, 'task', 0),
    ('stretch_goals', 'chop_shop', 'reikocars:body_section', 'Stretch Goals', 'Stretch a custom car by all of 225 centimeters', 'stretched', 36, 'goal', 0),
    ('cut_and_shut', 'chop_shop', 'reikocars:welder', 'Cut and Shut', 'Weld the front of one car to the back of another', 'two_halves', 0, 'goal', 50),
    ('stack_of_dimes', 'chop_shop', 'reikocars:welding_mask', 'Stack of Dimes', 'Close a whole cut with nothing but perfect welds', 'perfect_welds', 0, 'goal', 50),
    ('parting_ways', 'cut_and_shut', 'reikocars:welding_rod', 'Parting Ways', 'Be in a badly welded car when it breaks in two', 'snapped', 0, 'task', 0),

    # Wiring and gadgets
    ('live_wire', 'some_assembly', 'reikocars:wire', 'Live Wire', 'Wire something in a custom car to a switch, through its fuse box', 'wired_up', 0, 'task', 0),
    ('what_does_this_do', 'live_wire', 'reikocars:switches_cockpit', 'What Does This Button Do?', 'Flip a switch in a custom car that does something', 'flip_switch', 0, 'task', 0),
    ('thats_what_its_for', 'live_wire', 'reikocars:fuse', 'That\'s What It\'s For', 'Blow a fuse', 'blew_fuse', 0, 'task', 0),
    ('do_you_smell_smoke', 'thats_what_its_for', 'minecraft:copper_ingot', 'Do You Smell Smoke?', 'Let so much current through a wire that it burns', 'burnt_wire', 0, 'task', 0),
    ('eyes_in_the_back', 'live_wire', 'reikocars:camera_color', 'Eyes in the Back', 'Wire a backup camera to come on in reverse', 'backup_camera', 0, 'task', 0),
    ('vanishing_act', 'live_wire', 'reikocars:smoke_screen', 'Vanishing Act', 'Lose something that was after you in a smoke screen', 'smoke_screen', 0, 'goal', 0),
    ('mission_control', 'live_wire', 'reikocars:fuse_relay', 'Mission Control', 'Have ten working circuits in one car', 'ten_circuits', 0, 'goal', 50),

    # Keys and security, and the dash screen
    ('warming_up', 'some_assembly', 'reikocars:remote_start', 'Warming Up', 'Start a custom car from its key, with nobody in it', 'remote_start', 0, 'task', 0),
    ('not_so_fast', 'warming_up', 'reikocars:immobilizer_tracker', 'Not So Fast', 'Cut your car\'s engine off while somebody\'s driving away with it', 'foiled', 0, 'goal', 0),
    ('smile', 'warming_up', 'reikocars:dashcam_dual', 'Smile!', 'Have a dashcam see who was messing with your parked car', 'caught_on_camera', 0, 'task', 0),
    ('one_is_binding', 'warming_up', 'reikocars:lock_picks', 'One Is Binding', 'Pick a car\'s lock', 'lock_picked', 0, 'task', 0),
    ('just_like_the_movies', 'one_is_binding', 'reikocars:wire_strippers', 'Just Like in the Movies', 'Start a car by touching its wires together', 'hotwired', 0, 'goal', 0),
    ('recalculating', 'some_assembly', 'reikocars:screen_touch', 'Recalculating...', 'Pick a place to go on a dash screen\'s map', 'dash_map', 0, 'task', 0),
    ('hands_free', 'recalculating', 'reikocars:screen_clip', 'Hands-Free', 'Talk to another car on the phone', 'car_call', 0, 'task', 0),
    ('party_line', 'hands_free', 'reikocars:screen_tower', 'Party Line', 'Have four cars in one call', 'party_line', 0, 'goal', 50),
    ('mixtape', 'recalculating', 'minecraft:music_disc_cat', 'Mixtape', 'Copy five songs on to one dash screen', 'five_songs', 0, 'task', 0),
    ('exhibit_a', 'recalculating', 'reikocars:dashcam_front', 'Exhibit A', 'Crash with a dashcam running', 'dashcam_crash', 0, 'task', 0),

    # What helps with the driving
    ('set_it_and_forget_it', 'some_assembly', 'reikocars:cruise_stalk', 'Set It and Forget It', 'Go 1,000 blocks on cruise control without touching a pedal', 'cruised', 1000, 'task', 0),
    ('after_you', 'set_it_and_forget_it', 'reikocars:cruise_radar', 'After You', 'Let adaptive cruise control follow other cars for 300 blocks', 'followed', 300, 'task', 0),
    ('look_no_hands', 'set_it_and_forget_it', 'reikocars:lane_keeping', 'Look, No Hands', 'Let a car steer itself down its lane for 500 blocks', 'kept_lane', 500, 'goal', 0),
    ('thats_what_blinkers_do', 'look_no_hands', 'reikocars:lane_warning', 'So That\'s What Blinkers Do', 'Signal, and have the car change lanes for you', 'changed_lanes', 0, 'task', 0),
    ('nailed_it', 'some_assembly', 'reikocars:park_assist', 'Nailed It', 'Have a custom car park itself', 'parked', 0, 'task', 0),
    ('like_a_glove', 'nailed_it', 'reikocars:tire', 'Like a Glove', 'Have a custom car park itself next to other cars, with no lines to go by', 'parked_in_gap', 0, 'goal', 0),
    ('no_tip_required', 'nailed_it', 'reikocars:park_valet', 'No Tip Required', 'Get out, and have your car go and park by itself', 'valet', 0, 'goal', 0),
    ('here_boy', 'some_assembly', 'reikocars:summon_smart', 'Here, Boy!', 'Call your car from its key and have it drive to you', 'summoned', 0, 'task', 0),
    ('took_you_long_enough', 'here_boy', 'minecraft:clock', 'Took You Long Enough', 'Have your car drive 100 blocks by itself to get to you', 'summoned_far', 100, 'goal', 50),

    # Emergency and work vehicles
    ('on_duty', 'some_assembly', 'reikocars:lightbar_patrol', 'On Duty', 'Switch on the flashing lights of a custom car', 'on_duty', 0, 'task', 0),
    ('speed_trap', 'on_duty', 'reikocars:radar_gun', 'Speed Trap', 'Catch somebody doing 50 mph on your radar', 'radar', 0, 'task', 0),
    ('book_em', 'on_duty', 'reikocars:rescue_cell', 'Book \'Em', 'Lock a monster up in the back of a police car', 'arrest', 0, 'goal', 0),
    ('hose_it_down', 'on_duty', 'reikocars:gun_deck', 'Hose It Down', 'Put out ten fires from one fire engine\'s water gun', 'water_gun', 0, 'goal', 0),
    ('on_the_mend', 'on_duty', 'reikocars:rescue_stretcher', 'On the Mend', 'Drive somebody who was badly hurt till they\'re all better', 'patient', 0, 'goal', 0),
    ('piggyback', 'on_duty', 'reikocars:rear_rollback', 'Piggyback', 'Winch a car up onto a Rollback Deck', 'rolled_up', 0, 'task', 0),
    ('who_tows_the_tow_truck', 'piggyback', 'reikocars:tow_rotator', 'Who Tows the Tow Truck?', 'Tow a tow truck', 'towed_tow_truck', 0, 'goal', 0),

    # Paint
    ('fresh_paint', 'tuned_up', 'reikocars:paint_booth', 'Fresh Paint', 'Paint a car at a Paint Booth or with a Spray Gun', 'paint', 0, 'task', 0),
    ('all_that_glitters', 'fresh_paint', 'reikocars:spray_gun', 'All That Glitters', 'Use every special finish: high gloss, matte, metallic, metal flake, candy, '
     'pearl, chrome and color-shift', ['paint_' + f for f in ('gloss', 'matte', 'metallic', 'flake', 'candy', 'pearl', 'chrome', 'shift')], 0, 'challenge', 100),
    ('hall_of_mirrors', 'fresh_paint', 'reikocars:bumper_rear_chrome', 'Hall of Mirrors', 'Have a whole car painted chrome', 'all_chrome', 0, 'goal', 0),

    # Wrecks
    ('pick_a_part', 'some_assembly', 'reikocars:crushed_car', 'Pick-a-Part', 'Take a part off a wreck', 'strip', 0, 'task', 0),
    ('back_from_the_dead', 'pick_a_part', 'reikocars:wire_brush', 'Back From the Dead', 'Restore a wreck: no rust, nothing missing and nothing worn out',
     'restored', 0, 'goal', 50),
    ('concours', 'back_from_the_dead', 'reikocars:bumper_front_chrome', 'Best in Show', 'Take a restored wreck to class A or better', 'restored_points', 140,
     'challenge', 100),

    # The law
    ('licensed', 'root', 'reikocars:drivers_license', 'Licensed to Drive', 'Pass the driving test at a DMV', 'license', 0, 'task', 0),
    ('vanity_plate', 'licensed', 'reikocars:dmv_office', 'Vanity Plate', 'Buy a custom license plate at a DMV', 'plate', 0, 'task', 0),
    ('caught_on_camera', 'licensed', 'reikocars:speed_sign', 'Smile for the Camera', 'Get fined by a red-light or speed camera', 'camera', 0,
     'task', 0),

    # Looking after a car, from a wash to a race
    ('squeaky_clean', 'root', 'reikocars:car_wash', 'Squeaky Clean', 'Wash a dirty car clean, at a car wash, a wash bay or with a bucket of water',
     'wash', 0, 'task', 0),
    ('fender_bender', 'squeaky_clean', 'reikocars:body_panel', 'Fender Bender', 'Dent a car in a crash', 'crash', 0, 'task', 0),
    ('click_it', 'root', 'reikocars:belts_three', 'Click It', 'Do up your seat belt', 'buckled_up', 0, 'task', 0),
    ('saved_by_the_belt', 'click_it', 'reikocars:belts_harness', 'Saved by the Belt', 'Live through a hard crash with your seat belt on', 'saved_by_the_belt', 0, 'goal', 0),
    ('face_first', 'click_it', 'reikocars:airbag_driver', 'Face First', 'Be at the wheel when the airbag goes off', 'airbag', 0, 'task', 0),
    ('should_have_buckled_up', 'click_it', 'reikocars:car_window', 'Should Have Buckled Up', 'Go through a windshield', 'through_the_glass', 0, 'task', 0),
    ('over_the_handlebars', 'should_have_buckled_up', 'reikocars:sport_bike', 'Over the Handlebars', 'Come off a motorcycle, a quad or a snowmobile in a crash', 'off_a_bike', 0, 'task', 0),
    ('good_as_new', 'fender_bender', 'reikocars:repair_bench', 'Good as New', 'Have a car fixed up at a Repair Bench', 'repair', 0, 'task', 0),
    ('tuned_up', 'good_as_new', 'reikocars:turbocharger', 'Tuned Up', 'Fit a kit to a car at a Tuning Bench', 'tune', 0, 'task', 0),
    ('checkered_flag', 'tuned_up', 'reikocars:race_flag', 'Checkered Flag', 'Win a race', 'race_win', 0, 'goal', 0),

    # Trailers
    ('hitched', 'root', 'reikocars:box_trailer', 'Hitched', 'Hitch up a trailer', 'hitch', 0, 'task', 0),
    ('big_rig', 'hitched', 'reikocars:semi_truck', 'Big Rig', 'Hitch a semi-trailer to a semi truck', 'semi', 0, 'task', 0),
    ('happy_camper', 'hitched', 'reikocars:camper', 'Happy Camper', 'Sleep in a camper', 'camper', 0, 'task', 0),

    # Work
    ('on_the_job', 'root', 'reikocars:delivery_van', 'On the Job', 'Get paid for a driving job: a taxi fare, a bus stop, a delivery, a tow and more',
     'job', 0, 'task', 0),
    ('keep_the_change', 'on_the_job', 'reikocars:taxi', 'Keep the Change', 'Get paid a taxi fare', 'job_taxi_ride', 0, 'task', 0),
    ('next_stop', 'on_the_job', 'reikocars:bus_stop_sign', 'Next Stop', "Stop at the next bus stop on your bus's route", 'job_bus_stop', 0, 'task', 0),
    ('special_delivery', 'on_the_job', 'reikocars:parcel', 'Special Delivery', 'Deliver a parcel from a mail van', 'delivery', 0, 'task', 0),
    ('on_the_hook', 'on_the_job', 'reikocars:wrecker', 'On the Hook', "Tow someone's broken-down car to a Repair Bench", 'job_tow', 0, 'task', 0),
    ('road_crew', 'on_the_job', 'reikocars:road_paver', 'Road Crew', 'Lay 100 blocks of road with a Road Paver in one go', 'pave', 100, 'task', 0),
    ('breaking_ground', 'on_the_job', 'reikocars:excavator', 'Breaking Ground', 'Dig with an excavator, a bulldozer or a wheel loader', 'dig', 0, 'task', 0),
    ('heavy_lifting', 'breaking_ground', 'reikocars:crane', 'Heavy Lifting', 'Pick something up with a crane', 'crane', 0, 'task', 0),
]


def advancement(entry):
    aid, parent, icon, title, description, event, least, frame, experience = entry
    conditions = {'event': event}
    if least:
        conditions['min'] = least
    display = {
        'icon': {'id': icon},
        'title': {'translate': f'advancements.reikocars.{aid}.title'},
        'description': {'translate': f'advancements.reikocars.{aid}.description'},
        'frame': frame,
        'show_toast': parent is not None,
        'announce_to_chat': parent is not None,
        'hidden': False,
    }
    if parent is None:
        display['background'] = 'reikocars:textures/block/asphalt.png'
    data = {}
    if parent is not None:
        data['parent'] = f'reikocars:{parent}'
    data['display'] = display
    events = event if isinstance(event, list) else [event]
    data['criteria'] = {e: {'trigger': 'reikocars:car', 'conditions': {**conditions, 'event': e}} for e in events}
    data['requirements'] = [[e] for e in events]
    if experience:
        data['rewards'] = {'experience': experience}
    return data


def main():
    os.makedirs(DATA, exist_ok=True)
    ids = {entry[0] for entry in ADVANCEMENTS}
    assert len(ids) == len(ADVANCEMENTS), 'two advancements with the same name: ' + str({entry[0] for entry in ADVANCEMENTS if [other[0] for other in ADVANCEMENTS].count(entry[0]) > 1})
    for name in os.listdir(DATA):
        if name.endswith('.json') and name[:-5] not in ids:
            os.remove(os.path.join(DATA, name))  # one that's gone from the list
    for entry in ADVANCEMENTS:
        assert entry[1] is None or entry[1] in ids, entry
        with open(os.path.join(DATA, entry[0] + '.json'), 'w', encoding='utf-8') as f:
            json.dump(advancement(entry), f, indent=2)
            f.write('\n')
    with open(LANG, encoding='utf-8') as f:
        lang = json.load(f)
    names = {}
    for aid, _, _, title, description, *_ in ADVANCEMENTS:
        names[f'advancements.reikocars.{aid}.title'] = title
        names[f'advancements.reikocars.{aid}.description'] = description
    # (Those that are there stay where they are in the file, so that only what's new shows up as changed.)
    lang = {k: v for k, v in lang.items() if not k.startswith('advancements.reikocars.') or k in names} | names
    with open(LANG, 'w', encoding='utf-8') as f:
        f.write(json.dumps(lang, indent=2, ensure_ascii=True) + '\n')
    print(f'{len(ADVANCEMENTS)} advancements')


if __name__ == '__main__':
    main()
