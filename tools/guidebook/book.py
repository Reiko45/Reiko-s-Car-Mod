"""Writes the Car Manual (a Patchouli book) into the mod: python3 tools/guidebook/book.py

Book: data/reikocars/patchouli_books/car_manual/book.json
Contents: assets/reikocars/patchouli_books/car_manual/en_us/{categories,entries}/...
Vehicle entries are generated from the workbench recipes and the README's car table; the rest is written below.
"""
import json, os, re, shutil

REPO = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
RES = REPO + '/src/main/resources'
BOOK = 'car_manual'
OUT = f'{RES}/assets/reikocars/patchouli_books/{BOOK}/en_us'
LANG = json.load(open(f'{RES}/assets/reikocars/lang/en_us.json'))
RECIPES = {f[:-5] for f in os.listdir(f'{RES}/data/reikocars/recipe') if f.endswith('.json')}
ADVANCEMENTS = len(os.listdir(f'{RES}/data/reikocars/advancement'))
IMAGES = set()


def wide(title):
    """About how wide a title is, in screenshot pixels; a page is 232."""
    return sum(6 if c in "il.,'!:;|" else 8 if c in ' tIfk' else 11.5 for c in title)


def fits(title):
    return wide(title) <= 228


def output(recipe):
    """The name of what a recipe makes, as a crafting page titles it; None if it isn't one of ours."""
    if ':' in recipe:
        return None
    result = json.load(open(f'{RES}/data/reikocars/recipe/{recipe}.json')).get('result', {}).get('id', '')
    return name(result.split(':')[1]) if result.startswith('reikocars:') else None


def name(item):
    return LANG.get(f'item.reikocars.{item}') or LANG.get(f'block.reikocars.{item}') or item


def I(item):
    """An item's name, highlighted."""
    return f'$(item){name(item)}$()'


def K(key):
    """A key binding, as the player has it set."""
    return f'$(k:{key if "." in key else "key.reikocars." + key})'


ATTACK, USE = K('key.attack'), K('key.use')


def L(entry, text):
    return f'$(l:{entry}){text}$(/l)'


# ---- pages ----

def text(t, title=None):
    p = {'type': 'patchouli:text', 'text': t}
    if title:
        p['title'] = title
    return p


def craft(recipe, recipe2=None, t=None, title=None):
    for r in (recipe, recipe2):
        if r and r.split(':')[-1] not in RECIPES and not r.startswith('minecraft:'):
            raise SystemExit('no recipe ' + r)
    p = {'type': 'patchouli:crafting', 'recipe': 'reikocars:' + recipe if ':' not in recipe else recipe}
    for r in (recipe, recipe2):
        if r and not title and output(r) and not fits(output(r)):
            raise SystemExit(f'{output(r)}: too wide for a page title')
    if recipe2:
        if t:
            raise SystemExit(f'{recipe}/{recipe2}: a page with two recipes shows no text')
        p['recipe2'] = 'reikocars:' + recipe2 if ':' not in recipe2 else recipe2
    if t:
        p['text'] = t
    if title:
        p['title'] = title
    return p


def spot(item, t, title=None):
    p = {'type': 'patchouli:spotlight', 'item': 'reikocars:' + item if ':' not in item else item, 'text': t}
    if title:
        p['title'] = title
    return p


def image(img, t=None, title=None):
    imgs = img if isinstance(img, list) else [img]
    for i in imgs:
        IMAGES.add(i)
    p = {'type': 'patchouli:image', 'images': [f'reikocars:textures/gui/guide/{i}.png' for i in imgs], 'border': True}
    if t:
        p['text'] = t
    if title:
        p['title'] = title
    return p


def entity(eid, scale, t, offset=0.0, name_=None):
    p = {'type': 'patchouli:entity', 'entity': 'reikocars:' + eid, 'scale': round(scale, 3), 'rotate': True, 'text': t}
    if offset:
        p['offset'] = offset
    if name_:
        p['name'] = name_
    return p


# ---- the book ----

CATEGORIES = []   # (id, name, description, icon, sortnum, parent)
ENTRIES = []      # (category, id, name, icon, sortnum, pages, extra)


def category(cid, title, desc, icon, sort, parent=None):
    CATEGORIES.append((cid, title, desc, icon, sort, parent))


def entry(cat, eid, title, icon, pages, sort=0, priority=False):
    ENTRIES.append((cat, eid, title, icon, sort, pages, priority))


category('getting_started', 'Getting Started', 'What the mod is, building your first car, the Car Workbench, and the advancements.', 'reikocars:car_workbench', 0)
category('driving', 'Driving', 'The controls, keys, drifting, going off the road, turn signals, the radio, the GPS, the weather and the seasons.', 'reikocars:car_key', 1)
category('vehicles', 'Vehicles', 'Every car, truck, motorcycle and trailer, and how to build each one.', 'reikocars:sedan', 2)
category('vehicles/cars', 'Cars and Pickups', 'Everyday cars, SUVs and pickups.', 'reikocars:sedan', 0, 'vehicles')
category('vehicles/electric', 'Electric Vehicles', 'Cars that run on BuildCraft MJ.', 'reikocars:city_ev', 1, 'vehicles')
category('vehicles/motorcycles', 'Motorcycles', 'Two wheels: they lean into turns.', 'reikocars:sport_bike', 2, 'vehicles')
category('vehicles/trucks', 'Work Vehicles', 'Diesel trucks, tow trucks, vans, the tractor and the road paver.', 'reikocars:semi_truck', 3, 'vehicles')
category('vehicles/machines', 'Construction', 'The excavator, the bulldozer, the wheel loader and the crane.', 'reikocars:excavator', 4, 'vehicles')
category('vehicles/service', 'Public Service', 'The taxi, bus, police car, ambulance and fire truck.', 'reikocars:city_bus', 5, 'vehicles')
category('vehicles/trailers', 'Trailers', 'The semi\'s trailers, campers and livestock trailers.', 'reikocars:box_trailer', 6, 'vehicles')
category('custom', 'Custom Cars', 'Building a car or a motorcycle of your own, part by part, on a bare frame.', 'reikocars:hot_rod_frame', 3)
category('custom/farm', 'Tractors and Farming', 'Tractors, combines and field tools of your own: plowing, sowing, hay, harvests and lawns.', 'reikocars:row_crop_frame', 0, 'custom')
category('fuel', 'Fuel and Charging', 'Gasoline, diesel and electricity: where they come from and how to sell them.', 'reikocars:gas_pump', 4)
category('care', 'Repairs and Washing', 'Parts wear out; fix them at a Repair Bench, tow broken cars, wash dirty ones.', 'reikocars:repair_bench', 5)
category('trailers', 'Towing', 'Hitching trailers to a semi or a pickup, campers and livestock.', 'reikocars:box_trailer', 6)
category('roads', 'Roads and Traffic', 'Asphalt, markings, the road paver, traffic lights, cameras, parking meters and tolls.', 'reikocars:traffic_light', 7)
category('construction', 'Construction', 'Working the excavator, the bulldozer, the wheel loader and the crane.', 'reikocars:excavator', 8)
category('garages', 'Garages', 'Garage doors any size, remotes and buttons, keeping cars safe, parking garages, storage lifts, logbooks and key racks.', 'reikocars:garage_door', 9)
category('business', 'Money and Business', 'Selling cars, dealerships, loans, rentals, impound lots, insurance, the DMV and jobs.', 'reikocars:dealership', 10)
category('services', 'Public Services', 'Bus routes, mail, emergency vehicles and the work trucks.', 'reikocars:bus_stop_sign', 11)
category('tuning', 'Tuning and Racing', 'Upgrade kits, liveries, and race tracks.', 'reikocars:tuning_bench', 12)

def off_roaders():
    """The vehicles that keep their speed off-road (CarType's off-road column), by name."""
    src = open(f'{REPO}/src/main/java/com/reiko/cars/car/CarType.java').read()
    found = []
    for m in re.finditer(r'^\s{4}([A-Z_]+)\(([^)]*\))', src, re.M):
        values = [v.strip() for v in m.group(2).split(',')]
        if len(values) > 13 and values[13] == 'true' and not m.group(1).endswith('_FRAME'):  # (custom tractors have a chapter of their own)
            found.append(name(m.group(1).lower()))
    return found


def listed(names):
    names = ['the ' + n.lower() for n in names]
    return ', '.join(names[:-1]) + ' and ' + names[-1]


OFF_ROAD = off_roaders()

# -- Getting started --

entry('getting_started', 'welcome', 'Welcome', 'reikocars:sedan', [
    text(f'$(l)Reiko\'s Car Mod$() adds over thirty drivable cars, trucks and motorcycles, and trailers to tow behind them. '
         'They run on $(thing)BuildCraft Reborn$() fuels (or its MJ, for the electric ones), and everything you buy is paid in '
         '$(thing)Reiko\'s Economy Mod$() money, by card or cash.'),
    image('welcome', 'Cars wear out, get dirty, need keys, fuel and insurance, and earn their keep.'),
    text('This book has a chapter for each part of the mod. Start with ' + L('getting_started/first_car', 'Your First Car') + ', then look things up '
         'as you need them.$(br2)Most blocks in this mod belong to whoever puts them down: only they (or an admin) can break them, '
         'and they set the prices and keep the money.'),
    craft('car_manual', None, 'Lost this book? Make another from a book and an iron ingot, or open it from the Car Workbench\'s Guide button.'),
], sort=0, priority=True)

entry('getting_started', 'first_car', 'Your First Car', 'reikocars:sedan', [
    text(f'$(li)Craft a {I("car_workbench")} and put it down.'
         f'$(li)Craft the car\'s three parts: its $(thing)chassis$(), $(thing)body$() and $(thing)interior$() (see '
         + L('vehicles', 'Vehicles') + ' for each car\'s).'
         f'$(li)Craft an engine (a {I("car_engine")} for most cars) and four {I("tire")}s.'),
    text('$(li)Build the car at the workbench (see ' + L('getting_started/workbench', 'The Car Workbench') + ') and put it down.'
         f'$(li)Cut a key: sneak and right-click the car with a {I("blank_key")} (' + L('driving/keys', 'Car Keys') + ').'
         '$(li)Fill it up at a pump (' + L('fuel/pumps', 'Gas and Diesel Pumps') + ') and drive off (' + L('driving/controls', 'Controls') + ').'),
    craft('tire', None, 'Tires are made from dried kelp and black dye.'),
    craft('car_engine', None, 'The engine is built round a BuildCraft Combustion Engine.'),
    text('That\'s a car that comes ready made. To put one together yourself, bolt by bolt, start with ' + L('custom/first_build', 'your first build') +
         ': pick one of four easy cars, and it shows you each step on the car itself.'),
], sort=1, priority=True)

entry('getting_started', 'workbench', 'The Car Workbench', 'reikocars:car_workbench', [
    text('Cars and trailers are put together at a $(item)Car Workbench$(). Right-click it: the buttons along the top are the '
         'vehicles it builds. Hover over one to see which parts you have; click it to put every part you carry into place. '
         'A green tick means you carry them all.'),
    craft('car_workbench'),
    image('workbench', 'Slots laid out like the car from above; parts not fitted yet show as blue ghosts.'),
    text('Every car takes a $(thing)chassis$(), a $(thing)body$(), an $(thing)interior$(), an engine and four tires; a motorcycle '
         'two tires; an excavator or a bulldozer four $(item)Crawler Track$()s. Diesel trucks take a $(item)Diesel Engine$(), motorcycles a $(item)Motorcycle Engine$() and electric cars an '
         '$(item)Electric Motor$(). A trailer takes the $(item)Trailer Chassis$(), its own body and four tires.$(br2)'
         'Parts left in the workbench go back to you when you close it. With $(thing)JEI$(), each vehicle has a recipe page too.'),
    craft('diesel_engine', 'motorcycle_engine'),
    craft('electric_motor', 'trailer_chassis'),
], sort=2)

entry('getting_started', 'advancements', 'Advancements', 'minecraft:knowledge_book', [
    text('The mod has its own tab of $(thing)advancements$() (press ' + K('key.advancements') + f'): {ADVANCEMENTS} of them, starting with your first '
         'drive. Its branches: road trips, fuel, owning cars, custom cars, the law, looking after a car (from a wash to a dent, a repair, a '
         'tuning kit and a race), trailers, and the driving jobs.'),
    image('advancement_toast', 'Five cars to your name: a goal reached.'),
    text('The hardest:$(li)$(l)Cross Country$(): 10,000 blocks without getting out, worth 100 experience$(li)$(l)Fleet Owner$(): '
         'five cars of your own at once$(li)$(l)Masterpiece$(): a class S custom car, worth 100 too$(li)$(l)Four Digits$(): 1,000 horsepower on a dyno$(li)$(l)Within a Hair$(): a Masterpiece of a part$(li)$(l)Checkered Flag$(): win a race$(li)$(l)Road Crew$(): 100 blocks of road with a '
         'Road Paver in one go'),
    image('advancements', 'The Reiko\'s Cars tab, with your first drive at its root.'),
], sort=3)

# -- Driving --

entry('driving', 'controls', 'Controls', 'reikocars:car_key', [
    text('Right-click a car to get in: the first one in drives, with one of its keys in your inventory. '
         '$(k:forward) $(k:left) $(k:back) $(k:right) drive and steer, $(k:jump) is the handbrake and $(k:sneak) gets out.'
         f'$(br2){K("horn")} horn$(br){K("lock")} lock or unlock$(br){K("hitch")} hitch, load, tow, or a work vehicle\'s job'),
    text(f'{K("siren")} lights and siren (police, ambulance, fire)$(br){K("signal_left")} and {K("signal_right")} turn signals$(br)'
         f'{K("hazards")} hazards$(br){K("radio")} radio$(br){K("gps")} GPS$(br2)'
         f'{K("wipers")} wipers: tap to set them, hold for the washers$(br){K("climate")} heater and air conditioning$(br){K("belt")} seat belt$(br2)'
         'All of these can be changed under Controls, in the Reiko\'s Car Mod section.'),
    image('dashboard', 'The dashboard shows your speed, fuel, the road and any warning lights.'),
    text('$(l)Owning a car:$() whoever puts it down owns it. New cars start locked. A dye paints one. '
         'Punch it a few times to pick it up (owner only): it keeps its fuel, paint, locks and wear.$(br2)'
         '$(l)Off-road:$() grass, sand, snow and dirt slow every car but ' + listed(OFF_ROAD) + '. Mud does worse: see ' + L('driving/off_road', 'Off the Road') + '.'),
    text('$(l)Headlights$() come on with the engine and really light the road in the dark, about twelve blocks ahead.$(br2)'
         '$(l)Running things over$() hurts mobs and knocks them aside; players only with PvP on. Cars climb a full block, so curbs and '
         'stairs don\'t stop them, and can\'t be blown up or burned.'),
], sort=0, priority=True)

entry('driving', 'keys', 'Car Keys', 'reikocars:car_key', [
    text('Every vehicle needs one of its keys to start, $(l)even for its owner$(). With none in your inventory the dashboard says '
         f'$(4)NO KEY$().$(br2)Craft {I("blank_key")}s, then sneak and right-click your car with one to cut a key for it. Only the '
         'owner can cut keys; cut as many as you like and hand them out.'),
    craft('blank_key'),
    text('A key lets whoever carries it start and drive the car, get in when it\'s locked, open its trunk and lock or unlock it. '
         'Right-click with a key to lock its car from up to 32 blocks away.$(br2)$(l)Lost one?$() Sneak and right-click the car twice '
         'with one of its keys: only that key fits from then on. Trailers take keys too.$(br2)Its other buttons, and alarms: ' + L('custom/security', 'Alarms and Locks') + '.$(br2)Design one: ' + L('driving/own_keys', 'Your Own Keys') + '.'),
], sort=1)

entry('driving', 'own_keys', 'Your Own Keys', 'reikocars:key_bench', [
    text(f'At a {I("key_bench")} you cut a key by hand, for any car of yours within 64 blocks, and design its fob.$(br)$(li)$(l)Car:$() which one it\'s for, and its teeth$(li)$(l)Fob:$() its shape, and what\'s on it$(li)$(l)Look:$() '
         'colors, metals and a keychain$(li)$(l)Limits:$() for ' + L('driving/valet_keys', 'a friend\'s key')),
    craft('key_bench'),
    image('own_key_fob', 'Pull its edge to any shape you like.'),
    text('$(l)Teeth:$() the same as the car\'s other keys, or drag the seven notches to your own pattern. That $(l)changes the locks$(): old keys stop working.$(br2)$(l)Cutting:$() hold the button to press the wheel in, and let '
         'go at the yellow line. Then brush the burrs off.'),
    image('own_key_cut', 'What\'s still red has to go.'),
    text('A well-cut key works $(l)from farther away$(). A rough one sticks when you start the car. Your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' decides how good yours can get.$(br2)The blade can be fixed, '
         'fold out, hide in the fob or hang on a ring beside it.'),
    text(f'$(l)Buttons:$() up to eight, of 12 kinds. $(l)Doors$(), $(l)trunk$(), $(l)top$() and $(l)lights$() are only on handmade keys. What you leave off, it can\'t do: with no lock button, it only locks from close by.$(br2)Sneak and '
         f'click {USE} at the air with it to push them.'),
    image('own_key_ignition', 'It swings in the turns.'),
], sort=1)

entry('driving', 'valet_keys', 'Valet Keys', 'reikocars:car_key', [
    text('To lend somebody your car, cut them a $(l)valet key$() on the $(l)Limits$() tab of a ' + L('driving/own_keys', 'Key Bench') + '. You decide:$(li)how fast it goes$(li)how much power it has (and nitrous only with all of it)$(li)how far they can take it, and '
         'how long they have$(li)the trunk and passengers$(li)whose key it is'),
    image('valet_limits', 'Off to the store and back.'),
    text('$(l)Too far:$() the car slows to a crawl until they turn back, and you\'re told where it is.$(br2)$(l)Time\'s up:$() it won\'t start any more. The clock starts when they first start it.$(br2)It can\'t cut keys, change '
         'the locks or start the car from outside.'),
    image('valet_list', 'Who has a key, and who\'s driving.'),
    text(f'Sneak and click {USE} at the air with $(l)your own$() key, then press $(l)Valet Keys$(). Change what one can do, give them $(l)More Time$(), measure how far $(l)From Here$(), or $(l)Cancel$() it. It works from anywhere, for '
         'up to eight keys for each car.$(br2)To see what it\'s like, drive with it in your hand.'),
], sort=1)

entry('driving', 'signals', 'Signals and Alarms', 'minecraft:redstone_torch', [
    text(f'{K("signal_left")} and {K("signal_right")} signal a turn: that side\'s lamps blink amber and an arrow blinks on the dashboard. '
         f'A signal cancels itself after the turn. {K("hazards")} blinks both sides; a car that breaks down puts its hazards on by itself.'),
    text('$(l)Car alarms:$() a locked car\'s alarm goes off when someone without its key hits it or tries to get in. It sounds for '
         'half a minute with every light flashing, and its owner is told where and who. Stop it with ' + K('lock') + ', with its key, '
         'or by getting in.'),
], sort=2)

entry('driving', 'radio', 'Car Radio', 'minecraft:jukebox', [
    text(f'Everyone riding can press {K("radio")} to open the radio: power, three stations and a disc slot.$(br)'
         '$(li)$(l)88.1 Neon FM$(): synthwave$(li)$(l)94.5 Chill FM$(): lo-fi beats$(li)$(l)101.3 Dusty Roads$(): country guitar$(br2)'
         'The stations play round the clock, so every car on one hears the same moment of the same song.'),
    image('radio', 'DISC plays the music disc in the slot, on repeat. People outside hear it too.'),
    text('A custom car can have proper speakers, and a trunk full of bass: see ' + L('custom/sound_systems', 'Sound Systems') + '. Its ' + L('custom/dash_screen', 'dash screen') + ' holds a dozen songs.'),
], sort=3)

entry('driving', 'gps', 'GPS', 'minecraft:compass', [
    text(f'Press {K("gps")}, in a car or on foot, and pick somewhere to go:$(li)$(l)Places$(): gas stations, chargers, mechanics, '
         'car washes, dealerships, junkyards and every other business, nearest first, with their prices. Type to search.'
         '$(li)$(l)My Cars$(): your cars, wherever you left them.$(li)$(l)Coordinates$(): any X and Z.$(br2)A chime tells you when you\'ve arrived.'),
    image('gps_places', 'The Places list, with prices.'),
    image('gps_driving', 'An arrow at the top points the way, with the distance and time to go.'),
    text('$(l)With Xaero\'s Minimap$(), the destination shows as a $(thing)GPS$() waypoint on the minimap and World Map, your cars '
         'show on the minimap, and a $(l)Waypoints$() tab lists your waypoints to head for.$(br2)A custom car can have a map in its dash: see ' + L('custom/dash_screen', 'The Dash Screen') + '.'),
], sort=4)

entry('driving', 'weather', 'Weather', 'minecraft:snowball', [
    text('Rain, snow and storms take away grip: a car is slower to get going, takes longer to stop, and slides wide in hard '
         'turns.$(br)$(li)Rain: 80% grip$(li)Thunderstorm: 65%$(li)Snow: 55%$(li)Ice: like glass$(br2)'
         'The dashboard shows WET, STORM, SNOW or ICE.'),
    image('rain', 'Wipers sweep the windshield in rain and snow; water sprays up behind the wheels.'),
    image('snow_on_cars', 'Snow covers parked cars, and blows off once they\'re driven.'),
    text('Snow on the ground, and snow on the windows: see ' + L('driving/seasons', 'Seasons and Ice') + ' and ' + L('driving/windows', 'Clear Windows') + '.$(br2)'
         'Lightning sometimes strikes a car in a storm, but the people inside are safe.$(br2)'
         '$(item)Winter Tires$(), fitted at a ' + L('tuning/tuning', 'Tuning Bench') + ', win back most of the grip on snow and ice '
         'and half of it in the rain. Headlights come on by themselves in bad weather.'),
    # (Only with Reiko's Terrain and Weather installed.)
    text('Out in a real storm, a car that\'s shut is $(l)shelter$(): from hail, ash and stinging rain, and from the cold and the heat, with the heater or the '
         'air conditioning on.$(br2)$(l)Freezing rain$() ices up the windshield as you drive, and glazes the road. $(l)Hail$() dents what\'s left out in it: park under a roof.',
         'Wild Weather') | {'flag': 'mod:reikos_weather'},
    text('A $(l)crosswind$() pushes you across the road: vans and motorcycles most.$(br2)$(l)Tornadoes$() go by weight. A weak one drags a car about, and an '
         'EF2 or EF3 throws it. It takes an EF4 or more to lift a bus.$(br2)Don\'t outrun it on the road it\'s coming down. Turn off to the side.') | {'flag': 'mod:reikos_weather'},
], sort=5)

entry('driving', 'seasons', 'Seasons and Ice', 'reikocars:tire_chains', [
    text('The year goes round: a week each of $(l)spring$(), $(l)summer$(), $(l)fall$() and $(l)winter$(). The line over the dashboard says which it is, and '
         'how warm it is outside.$(br2)In winter it snows on the plains and the woods, where it would rain otherwise. It melts again in spring. '
         'Snow you put down yourself stays.'),
    image('winter_drive', 'Winter on the plains, and a car that\'s dressed for it.'),
    text('$(l)Tires$() mind the cold. Below freezing, ordinary ones lose a tenth of their grip, and sport tires twice that. Winter and snow tires keep '
         'all of theirs, but go soft on a hot day.$(br2)$(l)Bridges$() freeze first. On a cold night, or in the wet, there are patches of $(l)black ice$() '
         'on them that you can\'t see. The dashboard warns you: slow down before you\'re on it.'),
    text('$(l)Tire Chains$() bite into snow and ice like nothing else. Right-click a car by its front or its back to put a pair on that end. One pair is '
         'best on the wheels that drive it, and two are best of all.$(br2)Sneak and right-click with an empty hand to take them off.', 'Tire Chains'),
    image('chains', 'Two pairs, and nothing stops it.'),
    text('Keep it $(l)under 35 mph$(): faster, and they snap. On a bare road they wear out, grip less, and rattle. A pair lasts about 1,200 blocks on '
         'the road, and eight times that on snow.$(br2)They go on every car with tires, but not on a motorcycle.'),
    craft('tire_chains'),
    # (Only with Serene Seasons installed.)
    text('With Serene Seasons in this world, the year is the one on its $(l)Calendar$(), and the dashboard says the same: "Mid Winter". Where it snows, '
         'it\'s freezing.$(br2)Deserts, savannas and jungles have no winter, but a $(l)wet season$() and a $(l)dry season$(). It rains in the desert '
         'in the middle of the wet one, and engines run hottest in the dry one.', 'Serene Seasons') | {'flag': 'mod:sereneseasons'},
], sort=6)

entry('driving', 'windows', 'Clear Windows', 'reikocars:ice_scraper', [
    text('$(l)Fog:$() people breathing in a cold or wet car fog its windows up. The $(l)heater$() clears them, once the engine\'s warm, and the $(l)air '
         'conditioning$() dries them faster.$(br2)Press ' + K('climate') + ' to go through off, warm and cold. With neither, it\'s a wipe with your sleeve.'),
    image('window_fog', 'It clears from the bottom, over the vents.'),
    text('$(l)Frost:$() a car left outside in the cold freezes over. Scrape it with an $(l)Ice Scraper$(), or sit with the heater on till it melts. '
         'Ordinary wipers stay frozen to the glass until then.$(br2)Parked under a roof, it doesn\'t frost at all.'),
    image('window_frost', 'Three goes with a scraper.'),
    text('$(l)Mud:$() driving through dirt covers the windshield. Hold ' + K('wipers') + ' for the washers, and the wipers clean what they reach.$(br2)'
         'A tap of ' + K('wipers') + ' sets the wipers: when it rains, off, slow or fast. The washers run dry in the end: right-click the car with '
         '$(l)Washer Fluid$(). A car wash fills them too.'),
    image('window_mud', 'Two clean fans, and the rest can wait for the car wash.'),
    craft('ice_scraper', 'washer_fluid'),
], sort=7)

entry('driving', 'drifting', 'Drifting', 'reikocars:muscle_car', [
    text('Get up to speed, steer, and tap the handbrake ($(k:jump)): the back swings out. Let it go, keep your foot on the gas, and steer to '
         'hold it there.$(br)$(li)Steer $(l)into$() the slide for more angle.$(li)Steer $(l)out$() of it to swing over to the other side.'
         '$(li)Let go of the gas to straighten up.$(li)Hold the handbrake too long and you spin.'),
    image('drift', 'Smoke, black marks on the road, and a score.'),
    text('$(l)The score$() counts how far, how fast and how sideways you go. Every swing from one side to the other multiplies it, and so does '
         'distance, up to eight times.$(br2)Drive straight for a second and a half and it\'s yours. Crash or spin out, and it\'s gone. Going round '
         'and round in one circle soon stops paying.', 'Points'),
    text('Your best is under $(thing)Statistics$(), as Best Drift Score.$(br2)The needle under the score shows your angle: keep it in the green, and '
         'out of the red.$(br2)$(l)Which cars:$() rear-wheel drive hangs out furthest. All-wheel drive is steadier. Front-wheel drive pulls itself '
         'straight again.'),
    image('doughnuts', 'Gas and handbrake together, standing still, is a burnout. Steer, and it\'s doughnuts.'),
    text('$(l)Dirt$() is looser than road, and throws up dust. Wet and snowy roads are looser still.$(br2)$(l)Clutch kick:$() in a custom car you shift '
         'yourself with the clutch, hold the clutch and the gas in a turn, then let the clutch out.$(br2)It\'s hard on tires. Nothing drifts with '
         'a trailer on.'),
], sort=8)

entry('driving', 'off_road', 'Off the Road', 'reikocars:deep_mud', [
    text('Cars sink into $(l)mud$(). With a run-up most get across the ordinary kind. $(item)Deep Mud$(), in holes in swamps and jungles, stops '
         'them. Sand, deep snow and wet dirt give a little too; grass doesn\'t.$(br2)More gas than the tires can use only digs. Heavy cars go in '
         'further. Big, soft, knobbly tires stay up.'),
    image('mud_stuck', 'A sedan, and it\'s not going anywhere.'),
    text('$(li)$(l)Rock it:$() forward a little, back a little, and again.$(li)$(l)Dig$() round it with a shovel.$(li)Right-click it with a '
         '$(l)Traction Board$() to put two under its wheels.$(li)Let some $(l)air$() out of the tires.$(li)Lock the $(l)differentials$() and use '
         '$(l)low range$().$(li)$(l)Winch$() or tow it.', 'Getting Out'),
    craft('traction_board', 'deep_mud'),
    text('Soft tires lie longer on the ground: they sink less, and hold on to more. Right-click a car with a $(l)Tire Gauge$() to read them, and '
         'sneak to let some air out.$(br2)On a road they\'re slow, and wear fast. Under 40%, a hard turn pulls one off its rim, unless that\'s a '
         'Beadlock.', 'Tire Pressure'),
    text('A $(l)Foot Pump$() puts air back a little at a time. An $(l)Air Compressor$() does the whole car, parked within 5 blocks of it.$(br2)'
         f'With Air Suspension or Air Lockers there\'s one on board: hold {K("air_down")} to let air out from the wheel, and {K("air_up")} to '
         'pump it up.', 'Air Back In'),
    craft('tire_gauge', 'foot_pump'),
    craft('air_compressor'),
    text(f'{K("lock_diffs")} locks the back differential, then the front too, then neither. Locked, both wheels turn together, so one in the air '
         f'doesn\'t get it all. It turns wider.$(br2){K("low_range")} is low range: slow, and strong.$(br2)The off-roader and the working pickups have '
         'both. Other cars take $(l)Locking Differentials$() at a ' + L('tuning/tuning', 'Tuning Bench') + '.', 'Locked, in Low'),
    image('mud_out', 'Locked, in low range, and out the other side.'),
    text('In low range a car climbs slowly, one wheel at a time, and leans with the rocks under it. Lift off, and it lets itself down again.'
         '$(br2)Locked and aired down it gets up more than a block: the off-roader one and a half, and a ' + L('custom/crawlers', 'custom crawler')
         + ' two.', 'Over Rocks'),
    image('rocks', 'Each wheel finds its own way.'),
    text('$(li)$(l)Wheels:$() green holds on, red slips$(li)$(l)Gold:$() locked$(li)$(l)4L:$() low range (4H and 2H: high)$(li)$(l)psi:$() air in the tires$(li)How far it '
         'leans, and how deep it\'s in$(br2)It shows while there\'s anything to say.', 'The Panel'),
], sort=9)

# -- Fuel --

entry('fuel', 'fuels', 'Gasoline and Diesel', 'reikocars:diesel_pump', [
    text('Cars run on $(thing)gasoline$(): BuildCraft\'s $(item)Light Fuel$() (and the Mixed Light and Gaseous Fuels), or other mods\' '
         'gasoline. Diesel trucks run on $(thing)diesel$(): BuildCraft\'s $(item)Dense Fuel$() and Mixed Heavy Fuels, or other mods\' '
         'diesel. Neither takes the other\'s fuel, and nothing runs on crude oil.'),
    text('A sedan goes about 600 blocks on a bucket, a semi about 250. A car burns fuel for every block it drives, and a little '
         'while idling. Its tooltip says what it runs on.$(br2)Refine BuildCraft oil into fuel, pipe it into a pump, and sell it: '
         'see ' + L('fuel/pumps', 'Gas and Diesel Pumps') + '.'),
], sort=0)

entry('fuel', 'pumps', 'Gas and Diesel Pumps', 'reikocars:gas_pump', [
    text('The $(item)Gas Pump$() sells gasoline and the $(item)Diesel Pump$() diesel. Each is two blocks tall and holds 16 buckets. '
         'Pipe fuel into either half from any side (nothing comes back out), or fill it from a bucket.'),
    craft('gas_pump', 'diesel_pump'),
    image('pump', 'Right-click a pump to fill the car at its hose (within 6 blocks) or your buckets.'),
    text('Pay by card or cash. The money goes straight to the pump\'s owner, even while they\'re offline. The owner fills up free, and sets the price '
         'per bucket at the bottom of the screen; the display on the pump shows it, or EMPTY.'),
], sort=1)

entry('fuel', 'charging', 'Electric Cars', 'reikocars:charging_station', [
    text('Five vehicles run on electricity: the City EV, Electric Sedan, Electric Pickup, Electric Van and Electric Moped. '
         'Their batteries are charged at a $(item)Charging Station$(), in BuildCraft MJ. They don\'t idle, they need no oil, and '
         'braking puts some charge back.'),
    craft('charging_station'),
    text('A charging station stores 500,000 MJ, fed by BuildCraft engines or kinesis pipes on either half (or other mods\' cables). '
         'Park within 6 blocks, right-click it and pay by card or cash for as much charge as you want. A full charge costs far less '
         'than a tank of gasoline.$(br2)Or charge it at home: see ' + L('custom/hybrids', 'Hybrids and Charging') + '.'),
], sort=2)

# -- Care --

entry('care', 'wear', 'Wear and Tear', 'reikocars:engine_parts', [
    text('Each car has five parts, from 100% down to 0%:$(li)$(l)Oil$(): an oil change every 50,000 blocks or so$(li)$(l)Engine$(): '
         'slowly, and in hard crashes$(li)$(l)Tires$(): by distance, faster off-road$(li)$(l)Brakes$(): every stop$(li)$(l)Body$(): crashes'),
    text('Worn parts make a car slower, thirstier and slower to stop. The dashboard\'s warning lights turn amber, then orange, and '
         'flash red when a part is gone: at 0% the car $(4)breaks down$() and won\'t run until it\'s repaired. Cars are never '
         'destroyed.$(br2)Trailers wear their tires, brakes and body too. Electric cars have no oil. Crashes also leave '
         + L('care/crash_damage', 'dents, broken glass and smashed lamps') + '.'),
], sort=0)

entry('care', 'repair_bench', 'The Repair Bench', 'reikocars:repair_bench', [
    text('Park within 6 blocks of a $(item)Repair Bench$() and right-click it. It shows the car part by part. $(l)Fit$() puts in '
         'parts you carry, free; the $(l)price$() button has the bench fit parts from its own stock, paid to its owner by card or cash.'),
    craft('repair_bench'),
    text('An oil change takes a $(item)Motor Oil$(), brakes a set of $(item)Brake Pads$(). $(item)Engine Parts$() put back a quarter '
         'of the engine, $(item)Body Panel$()s a fifth of the body, and tires take a full set of $(item)Tire$()s. Diesel trucks and '
         'trailers take two of each.$(br2)A $(item)Car Window$() mends a broken window, a $(item)Car Light$() a smashed lamp.'),
    craft('motor_oil', 'brake_pads'),
    craft('engine_parts', 'body_panel'),
    craft('car_window', 'car_light'),
    text('The bench\'s owner gets '
         '$(l)Stock$() and $(l)Prices$() tabs, to run it as a mechanic\'s shop: hoppers and pipes can fill its stock. Fitting parts to '
         'someone else\'s car pays the $(thing)Mechanic$() job.'),
], sort=1)

entry('care', 'crash_damage', 'Crash Damage', 'reikocars:car_window', [
    text('The metal folds up $(l)where it was hit$(): a post leaves a notch, a wall flattens the whole nose, and a corner takes it all if that\'s what you clip. '
         'The harder the hit, the deeper. The glass nearest it cracks, then shatters, and the lamps there get smashed.$(br2)Hit another car and $(l)both$() are bent.'),
    image('crash_head_on', 'Head on: the hood crumpled, the windshield in pieces, both headlights out.'),
    text('A $(l)crack$() starts at the side of the window nearest the hit, and it doesn\'t stop there. It runs on as you drive, faster off the road, and hard landings make it worse. '
         'Once it\'s all the way across, the next jolt brings the glass down.$(br2)So does a head: see ' + L('care/belts', 'Belts and Airbags') + '.'),
    image('crash_cracks', 'It started small.'),
    text('It\'s not only looks:$(li)Smashed headlights don\'t light the road; with one left it\'s dimmer$(li)A smashed lamp\'s '
         'turn signal stops blinking$(li)A car bent badly on one side $(4)pulls$() toward it$(li)An engine worn below about a '
         'third smokes from under the hood'),
    image('crash_side', 'Hit on the left: that side caved in, its window shattered.'),
    text('Fix it all at a ' + L('care/repair_bench', 'Repair Bench') + ':$(li)$(item)Body Panel$()s take the dents out as they '
         'mend the body, or do it ' + L('care/bodywork', 'by hand') + '$(li)a $(item)Car Window$() mends one window, the shattered ones first$(li)a $(item)Car Light$() puts back '
         'one smashed lamp$(br2)' + L('business/insurance', 'Insurance') + ' pays for crash damage, glass and lamps too.'),
    craft('car_window', 'car_light'),
    image('crash_night', 'One headlight left, and a smoking engine.'),
], sort=2)

entry('care', 'belts', 'Belts and Airbags', 'reikocars:belts_three', [
    text(f'A hard crash hurts the people in the car. From about 14 mph with nothing on; the faster, the worse.$(br2)Press {K("belt")} to $(l)buckle up$(), and again to undo it. The dashboard reminds '
         'you, and the car chimes if you drive off without. (Your own settings can do it up for you.) Animals and villagers are always strapped in.'),
    text('What gets through to you, head on:$(li)$(l)No belt:$() all of it$(li)$(l)Lap belt:$() under half$(li)$(l)Three-point belt:$() a fifth$(li)$(l)Harness:$() a tenth$(br2)With no belt on in the '
         'front, past about 43 mph, you go $(4)out through the windshield$(). On a motorcycle, a quad or a snowmobile there\'s nothing to hold you on at all.'),
    image('crash_belts', 'Three-point belts, across the chest and the lap.'),
    text('$(l)Airbags$() go off by themselves in a hit over about 20 mph: the front two when it\'s head on, and a curtain down the side windows when it\'s from the side. They help whether or not you\'re belted in, '
         'and keep you out of the windshield.$(br2)Most newer cars have them. The muscle car and the machines don\'t.'),
    image('crash_airbag', "The driver's airbag, just after."),
    text(f'An airbag only goes off $(l)once$(). After that it hangs there limp until somebody packs it away: get out, and right-click the car with an {I("airbag_charge")} for each.'),
    craft('airbag_charge'),
    text('$(l)Custom cars$() have a lap belt in every seat, and a harness if the seats are racing or rally ones. For more, fit:$(li)' + I('belts_three') + ', ' + I('belts_tension') + ' or ' + I('belts_harness')
         + '. The second kind pull tight as you hit$(li)' + I('airbag_driver') + ', ' + I('airbag_front') + ' or ' + I('airbag_curtains') + ', for one, two or all four airbags$(br2)Go-karts and buggies go by their seats: ' + I('bucket_suspension') + ' has a harness, ' + I('bucket_plush') + ' a lap belt.'),
], sort=3)

entry('care', 'bodywork', 'Bodywork by Hand', 'reikocars:body_hammer', [
    text(f'You can take a dent out yourself: $(l)hammer$() it, $(l)fill$() it, $(l)sand$() it and $(l)paint$() it. It costs next to nothing, and how it comes out '
         f'is up to you.$(br2)With one of the tools in hand, a dented car shows $(l)rings$() where it wants work. Look at one, and hold {USE}.'),
    image('body_dents', 'A side that\'s been hit. Every hollow is a spot to mend.'),
    craft('body_hammer', 'body_filler'),
    craft('sanding_block', 'touch_up_paint'),
    text(f'$(l)Hammer:$() hold {USE} to swing back, let go to hit. The further back, the harder. The picture beside the crosshair is a cut through the panel: '
         'the $(2)green line$() is where it should be, the white one where it would end up if you hit now.$(br2)Big hits first, then taps. Too hard, and it goes out past flat; tap '
         'that back. After six hits the metal $(4)stretches$().'),
    image('body_gauge', 'Let go now, and it\'s not quite there.'),
    text(f'$(l)Filler:$() for what the hammer leaves. Hold {USE} to spread it to just $(l)over$() the line. It takes ten seconds to set.$(br2)Keep it thin. More than 40 mm is '
         'never better than fair, and $(4)cracks$() out in the next crash.'),
    image('body_filler', 'Bare metal, wet filler and sanded filler.'),
    text(f'$(l)Sanding:$() hold {USE} and sweep the crosshair from side to side. It takes high filler down and makes it smooth. $(4)Held still, it digs a hole.$() '
         f'Stop once it\'s flat and at 100%.$(br2)$(l)Paint:$() hold {USE} for a second. It comes out in the car\'s own color. A {I("spray_gun")} or a Paint Booth does all the bare spots at once.'),
    text('Each spot comes out $(4)Rough$(), $(6)Fair$(), $(2)Good$() or $(3)Flawless$(), and a side is as good as its worst one. $(l)Good$() is as good as new. Anything less leaves ripples, and '
         'some of the damage. Sand the paint off to have another go.$(br2)A dent you get out with only a hammer needs no filler: just sand it and paint it.'),
    image('body_bad', 'Painted before it was flat.'),
    text('Motorcycles, trailers and construction machines take $(item)Body Panel$()s, and so does a crushed roof. Glass and lamps are mended at the '
         + L('care/repair_bench', 'Repair Bench') + '.$(br2)Doing it on someone else\'s car pays the $(thing)Mechanic$() job, more for better work.'),
], sort=3)

entry('care', 'servicing', 'Servicing by Hand', 'reikocars:socket_wrench', [
    text(f'On a ' + L('custom/building', 'custom car') + f', what wears out is there to see and to change: $(l)spark plugs$(), the $(l)drive belt$(), the $(l)oil$() and its filter, the air filter and '
         f'each wheel\'s $(l)brake pads$().$(br2)With a tool or a new part in hand, $(l)rings$() show where it goes. Look at one, and hold {USE}. The hood opens by itself for that, or right-click it.'),
    image('service_hood', 'The hood up, and a worn plug on its way out.'),
    text('$(l)Spark plugs$() last about 40,000 blocks. Take one out with a ' + I('socket_wrench') + ', and its end says how the engine\'s been:$(li)$(l)Light brown:$() fine$(li)$(l)White:$() too much air'
         '$(li)$(l)Sooty:$() too much fuel$(li)$(l)Oily:$() a worn engine$(li)$(l)Wet:$() no spark$(li)$(l)Burned away:$() worn out$(br2)Diesels have $(item)Glow Plug$()s, to start in the cold.'),
    craft('socket_wrench', 'spark_plug'),
    craft('iridium_spark_plug', 'glow_plug'),
    text('$(l)The belt$() turns the alternator and the water pump. It squeals when it\'s old, and then it $(4)snaps$(): the battery runs down and the engine boils.$(br2)$(l)The air filter$() clogs, sooner on dirt roads, and the engine smokes black.'),
    craft('drive_belt', 'air_filter'),
    text('$(l)Changing the oil:$()$(li)hold a ' + I('drain_pan') + ' under the engine$(li)undo the drain plug: three turns of the wrench$(li)let it run out, and fit a new ' + I('oil_filter')
         + '$(li)do the plug up again$(li)pour ' + I('motor_oil') + ' in at the filler cap$(li)take the pan out with an empty hand', title='Oil'),
    image('service_oil', 'Out it runs. Without the pan, it\'s on the floor.'),
    craft('drain_pan', 'oil_filter'),
    text('Oil poured in on top of the old gets it only to 60%. $(item)Used Oil$() burns in a furnace. An empty hand on the $(l)dipstick$() shows how much there is, and how black.$(br2)$(l)Brake pads:$() take that '
         'wheel\'s rim off, and hold new ones on the brake. A set does both wheels at that end.$(br2)A ' + L('care/repair_bench', 'Repair Bench') + ' still does oil and pads all at once.'),
], sort=4)

entry('care', 'diagnosis', 'Finding a Fault', 'reikocars:scan_tool', [
    text('Now and then something small goes wrong with a custom car. You can feel it, hear it or smell it, and after a while the $(6)check engine light$() comes on. It $(l)blinks$() while a cylinder isn\'t firing.$(br2)'
         f'Use a ' + I('scan_tool') + ' on the car, or in its driver\'s seat, to read why.'),
    image('service_light', 'The light on the right: something\'s up.'),
    craft('scan_tool'),
    image('service_codes', 'Trouble codes: what the car has noticed.'),
    text('A $(l)code$() says what the car noticed, not what to buy. $(l)Live data$() shows what everything reads, next to what it should be, and how much work each cylinder does.$(br2)'
         f'Then $(l)test$() what it could be: hold {USE} on it with the scan tool. It beeps, good or bad.'),
    image('service_probe', 'A bad vacuum hose, found.'),
    text('$(l)Runs rough, down on power:$() a plug or its coil. Put that plug in another cylinder: if the misfire goes with it, it\'s the plug.$(br2)$(l)No pull, runs hot:$() a split vacuum hose or the fuel filter.$(br2)'
         '$(l)Black smoke, drinks fuel:$() the oxygen sensor or the air filter.', title='What it could be'),
    text('$(l)Always hot:$() the thermostat.$(br2)$(l)Hot only when slow:$() the fan\'s relay.$(br2)$(l)Battery runs flat:$() the belt, the alternator\'s relay, or crusty battery terminals. A ' + I('wire_brush')
         + ' cleans those.$(br2)$(l)A cold diesel won\'t start:$() its glow plugs.'),
    craft('ignition_coil', 'vacuum_hose'),
    craft('fuel_filter', 'oxygen_sensor'),
    craft('thermostat', 'relay'),
    text('Fitting a new part where the old one was fine costs you nothing but time: you get to keep it.$(br2)When it\'s fixed, press $(l)Clear codes$() to put the light out, or drive on and it goes out by itself.$(br2)'
         'On ready-made cars, the scan tool shows the five things that wear.'),
], sort=5)

entry('care', 'washing', 'Dirt and Car Washes', 'reikocars:car_wash', [
    text('Cars get dirty as they\'re driven, more off-road, most in mud, twice as fast in the rain. A filthy car sells for '
         'less and its body slowly $(4)rusts$().$(br2)Right-click a car with a $(item)Water Bucket$() to wash some of it off, or use a car wash.'),
    image('car_wash', 'The Car Wash: drive up, press ' + K('hitch') + ' to pay, then drive through slowly.'),
    craft('car_wash', 'wash_bay'),
    image('wash_bay', 'The Wash Bay rents you a pressure washer: hold right-click to spray a car clean.'),
], sort=6)

entry('care', 'detailing', 'Clay, Polish and Wax', 'reikocars:car_polisher', [
    text(f'A car\'s paint can be better than new. $(l)Wash$() it, $(l)clay$() it, $(l)polish$() it, and then keep it that way with $(l)wax$() or $(l)ceramic coating$(). It works on any '
         f'car or motorcycle.$(br2)With one of these in hand, dots on the car show what\'s left to do, and so does the little map of it. Look at the paint and hold {USE}.'),
    craft('clay_bar', 'car_polisher'),
    text('$(l)Clay Bar:$() look back and forth to rub it along. It lifts out the grit that washing leaves. Paint with grit in it never gets past 60% of a shine.$(br2)'
         '$(l)Car Polisher:$() keep it moving, but $(l)slowly$(). If it stands still, the paint heats up and $(4)burns$(). It uses Polishing Compound from your inventory.'),
    image('polishing', 'The door shines. The map shows the rest.'),
    craft('car_wax', 'ceramic_coating'),
    text('Both go on the same way: rub it on under a roof, let it dry, and wipe it off with a Microfiber Cloth. Too soon, and half of it comes off too.$(br2)$(l)Car Wax$() dries to a '
         'white haze, and then it can wait. It keeps off nearly $(l)half$() the dirt, for about two weeks. It needs doing again after that.'),
    image('wax_haze', 'Dry: that can come off now.'),
    text('$(l)Ceramic Coating$() keeps off nearly $(l)three quarters$(), for about three months. But it only holds well on paint that\'s been clayed and polished, never on wax, and it has to be wiped '
         'off $(l)while it shimmers$(): left too long, it sets with marks in it.$(br2)Neither wears off in a garage.'),
    craft('microfiber_cloth'),
    image('water_beads', 'Rain beads up, and runs off.'),
    text('A cared-for car gets dirty slower, washes cleaner with one bucket or in the rain, and $(2)sells for more$(). Doing somebody else\'s pays the $(thing)Mechanic$() job.'
         '$(br2)Matte paint isn\'t for polishing or waxing, only for coating. New paint starts from the beginning, wherever it is.'),
], sort=6)

entry('care', 'towing', 'Tow Trucks', 'reikocars:flatbed', [
    text(f'Two diesel tow trucks fetch broken-down cars. Back up to the car and press {K("hitch")}:'
         '$(li)The $(l)flatbed$() winches it up onto its deck.$(li)The $(l)wrecker$() lifts it by its front wheels; it swings out behind on bends.$(br2)'
         f'{K("hitch")} again puts it down.'),
    text('They take any car, van or pickup up to about 4.8 blocks long (the flatbed takes motorcycles too), if it\'s yours or '
         'unlocked and nobody\'s in it. Towing someone else\'s broken-down car to a Repair Bench pays the Mechanic job. '
         'Cars at an expired parking meter can be towed to an ' + L('business/impound', 'impound lot') + ', locked or not.'),
], sort=7)

# -- Towing --

entry('trailers', 'semis', 'Semi Trailers', 'reikocars:box_trailer', [
    text('The $(item)Semi Truck$() pulls one trailer at a time:$(li)$(l)Box Trailer$(): 54 slots of cargo$(li)$(l)Tanker Trailer$(): '
         '64 buckets of any fluid$(li)$(l)Car Hauler$(): two cars$(li)and the big $(l)Fifth-Wheel Camper$() and $(l)Semi Livestock Trailer$()'),
    image('semi', 'Put a trailer down facing the way you\'ll drive, back the semi under its front and press ' + K('hitch') + '.'),
    text('The trailer swings round behind you and cuts corners, so take them wide. Pulling one, the semi is slower and burns '
         'more fuel. Back up too far round and it $(4)jackknifes$().$(br2)Trailers are solid, and the rig stops if the trailer would '
         'hit a wall.'),
    text('$(l)The tanker:$() fill it with a bucket, or park it beside tanks and right-click it with an empty hand to load from '
         'them all, or unload into them: a row of pumps, say.$(br2)$(l)The car hauler:$() drive a car up to its back and press '
         + K('hitch') + ' to drive on; ' + K('hitch') + ' again drives off.'),
], sort=0)

entry('trailers', 'tow_ball', 'The Tow Ball', 'reikocars:pickup_truck', [
    text('The pickups, the Off-Roader, the Minivan and the Farm Tractor have a $(l)tow ball$(). They pull the $(item)Camper$() and the '
         '$(item)Livestock Trailer$().$(br2)Put the trailer down, back up to its tongue so the ball is under the coupler, '
         'and press ' + K('hitch') + '. Press it again to unhitch.$(br2)You can ' + L('custom/trailers', 'build your own trailer') + ', or even ' + L('custom/own_trailers', 'draw one') + '.'),
    image('pickup_camper', 'A camper on a pickup\'s ball: it swings round behind on bends.'),
], sort=1)

entry('trailers', 'campers', 'Campers', 'reikocars:camper', [
    text('Right-click a camper to go inside: $(l)cupboards$() for your things, a $(l)stove$() that cooks food as a smoker does (only '
         'while it\'s parked), and a $(l)Sleep$() button.'),
    image('camper_screen', 'Food on top, fuel underneath, and what\'s cooked on the right.'),
    text('$(l)Sleeping$() works like a bed: it sets your spawn outside the door, and once enough players are asleep the night '
         'passes. Only in a parked camper, at night, with no monsters close by. Each camper sleeps two; you wake outside.'),
    image('camp', 'Parked, the camp unfolds: awning, lights, steps, jacks, and chairs to sit in.'),
    image('camp_night', 'At night the lights and the windows glow. Hitch it and everything folds away.'),
], sort=2)

entry('trailers', 'livestock', 'Livestock', 'reikocars:livestock_trailer', [
    text('Livestock trailers carry cows, sheep, pigs, goats, horses, donkeys, mules, llamas and chickens. Each pen holds one '
         'horse, two cows, or four chickens.$(br2)Parked, the back gate drops down as a $(l)ramp$().'),
    image('livestock_ramp', 'Lead animals up the ramp on leads and they walk in. You get the leads back.'),
    text('$(li)Right-click the trailer with animals following on leads to load them all.$(li)Right-click with an empty hand to let '
         'them all out down the ramp.$(li)Right-click with a lead to take the last one out on it.$(br2)Inside, they ride along '
         'between the slats.'),
    image('livestock', 'Animals ride wherever the trailer goes.'),
], sort=3)

# -- Roads --

entry('roads', 'roads', 'Roads', 'reikocars:asphalt', [
    text('Cars go $(l)15% faster$() on $(item)Asphalt$(), and their tires wear slower. $(item)Road Paint$() marks it: right-click the air '
         'to pick a marking (center lines, lane and edge lines, stop lines, crosswalks, arrows, a P for parking, and lines from corner to corner for '
         'roads at 45 degrees), then the asphalt. Paint the same thing again to scrape it off.'),
    craft('asphalt', 'road_paint'),
    image('roads', 'Street Poles hold up traffic lights, signs and street lamps, which come on at dusk.'),
    craft('street_pole', 'street_lamp'),
    craft('stop_sign'),
], sort=0)

entry('roads', 'paver', 'The Road Paver', 'reikocars:road_paver', [
    text('The ' + L('vehicles/trucks/road_paver', 'Road Paver') + ' lays a road as you drive it. Fill its hopper (sneak and right-click '
         'it), get in and press ' + K('hitch') + ' to lower the screed, then drive slowly forward: the road appears behind it, '
         'with its lines, sidewalks and lamps. ' + K('hitch') + ' again raises it.'),
    image('paving', 'Laying a road, sidewalks and street lamps as it goes.'),
    text('Its screen sets the road:$(li)its width, 3 to 15 blocks$(li)a dashed or double yellow center line, lanes each way, edge '
         'lines$(li)sidewalks, either side$(li)a street lamp every so many blocks$(li)shaping the land$(li)buying what\'s missing'),
    image('paver_screen', 'The road it lays: sneak and right-click the paver.'),
    text('$(l)Shaping the land:$() ahead of it, it cuts through hills and fills dips to an even grade, no steeper than a block in '
         'four, the land beside sloping back. Over water or a drop deeper than four blocks it carries on level as a bridge, on '
         'pillars, with railings. Off, the road lies on the ground as it is.'),
    image('paver_bridge', 'Bridging a ravine: a deck on pillars, with railings.'),
    text('$(l)Materials:$() asphalt, road paint for the lines, slabs for sidewalks (smooth stone for the curb), earth or stone to '
         'fill with, four poles and a lamp for each lamp, and walls for railings. It takes them from the hopper, then your '
         'pockets, then (if set to) buys the rest from your bank account. In creative it\'s free. What it digs up goes in the hopper.'),
    text('Left alone, it steers itself straight, to the nearest 45 degrees, so the road runs straight; at 45 degrees its lines '
         'run from corner to corner of each block. Round a bend it follows you, and so do its lines. Where it crosses a road, it '
         'leaves that road as it is.'),
    image('paver_crossing', 'Two roads crossing, one at 45 degrees.'),
    image('paver_bend', 'Round a bend, its lines following it.'),
], sort=1)

entry('roads', 'traffic_lights', 'Traffic Lights', 'reikocars:traffic_light', [
    text('All $(item)Traffic Light$()s run on one clock: green, yellow, red, with north-south and east-west taking turns. Put one up '
         'facing each road into a crossing. Redstone holds a light on red.'),
    craft('traffic_light', 'speed_sign'),
    text('$(l)Cameras:$() a light\'s owner right-clicks it to set a fine for running its red; a $(item)Speed Limit Sign$()\'s owner sets '
         'the limit and a speeding fine. Fines come out of the car owner\'s bank account, go to the camera\'s owner, and put penalty '
         'points on the driver\'s ' + L('business/dmv', 'license') + '.'),
], sort=2)

entry('roads', 'parking', 'Parking Meters', 'reikocars:parking_meter', [
    text('A $(item)Parking Meter$() charges the car parked beside it (within 3 blocks). Right-click it, choose 10 to 120 minutes, and '
         'pay by card or cash to its owner.$(br2)Overstay and, after a minute\'s grace, the car\'s owner gets a $(4)parking ticket$(), '
         'and another every 15 minutes.'),
    craft('parking_meter'),
    text('The owner\'s cars park free. The $(l)Settings$() tab sets the rate and the fine. A car left at an expired meter can be '
         'towed to an ' + L('business/impound', 'impound lot') + '.'),
], sort=3)

entry('roads', 'tolls', 'Toll Gates', 'reikocars:toll_gate', [
    text('A $(item)Toll Gate$() closes the road until the toll is paid. Drive up and press ' + K('hitch') + ' to pay by card or cash, '
         'and the arm swings up. A $(item)Toll Booth$() within 12 blocks sets the toll; its owner gets the money and drives through free.'),
    craft('toll_gate', 'toll_booth'),
], sort=4)

# -- Construction --

entry('construction', 'machines', 'Construction Machines', 'reikocars:excavator', [
    text('Four machines that move earth and lift things:$(li)the ' + L('construction/excavator', 'Excavator') + ' digs and loads '
         'trucks$(li)the ' + L('construction/bulldozer', 'Bulldozer') + ' levels the ground$(li)the '
         + L('construction/wheel_loader', 'Wheel Loader') + ' scoops up loose earth$(li)the ' + L('construction/crane', 'Crane')
         + ' lifts vehicles and blocks$(br2)They run on diesel, and go anywhere: rough ground doesn\'t slow them.'),
    text('$(l)Working one:$() get in and press ' + K('hitch') + ' to start work, and again to stop. While it works, the $(l)mouse '
         'buttons$() run the machine instead of your hands: hold ' + ATTACK + ' or ' + USE + '. What each does shows above the '
         'dashboard, with how full the bucket is.'),
    text('$(l)What they dig:$() earth, stone and ores, dropped as a diamond pickaxe would. Not chests or anything with things inside, '
         'nor obsidian, bedrock, or the mod\'s own blocks (but asphalt, yes). They dig only where you may: claims and spawn '
         'protection hold.$(br2)Each block dug burns a little diesel.'),
    text('$(l)Trucks:$() the excavator and the wheel loader tip into a $(l)Dump Truck$(), a pickup\'s bed or a Road Paver\'s hopper, '
         'and into chests. Drive the truck away and press ' + K('hitch') + ' to dump its load.$(br2)Tipped on the ground, earth and '
         'stone pile up in a heap, block by block.'),
    craft('crawler_track'),
    text('The excavator and the bulldozer run on $(item)Crawler Track$()s: they never need tires, and turn on the spot.'),
], sort=0, priority=True)

entry('construction', 'excavator', 'The Excavator', 'reikocars:excavator', [
    text('Press ' + K('hitch') + ' and the arm unfolds: the cab turns to face where you look, and the bucket goes there. The blocks it '
         'would dig are outlined, in red if it can\'t.$(li)Hold ' + ATTACK + ' to $(l)dig$(): three blocks by three a bite, or '
         'three wide and three high into a bank. Stone takes more bites.$(li)Hold ' + USE + ' to $(l)tip$() the bucket out where '
         'you\'re looking.'),
    image('excavator', 'Look at a truck\'s bed and tip the bucket out into it.'),
    text('It reaches about $(l)8 blocks$() out, 6 down and 7 up, all the way round, and its bucket holds $(l)64 blocks$(). A dump '
         'truck beside it takes many buckets.$(br2)It creeps along while it works, so a trench can be dug backing up. Fold the '
         'arm away (' + K('hitch') + ') to drive at full speed.'),
    image('excavator_seat', 'From the seat. The gauge under the fuel is the bucket.'),
], sort=1)

entry('construction', 'bulldozer', 'The Bulldozer', 'reikocars:bulldozer', [
    text('Press ' + K('hitch') + ' to lower the blade, and drive. It levels the ground to the height it started at: what\'s higher is '
         'cut away and pushed along, and dips up to 4 blocks deep are $(l)filled in$() from what it\'s pushing. It cuts a strip '
         'wide enough to drive through, four blocks high, trees and all.'),
    image('bulldozer', 'Out the far side of a bank, cut level.'),
    text('$(l)Ramps:$() hold ' + ATTACK + ' to cut a ramp down as you drive, or ' + USE + ' to build one up, about one block in three. '
         'Let go, and it carries on level from there.$(br2)$(l)Its blade$() pushes up to $(l)256 blocks$(). Past that, the rest rolls '
         'off the ends in a ridge each side. Raise the blade to leave the pile in a heap in front.'),
    image('bulldozer_ditch', 'Filling a ditch with what it cut from the bank.'),
], sort=2)

entry('construction', 'wheel_loader', 'The Wheel Loader', 'reikocars:wheel_loader', [
    text('Press ' + K('hitch') + ' to lower the bucket, and drive into earth, sand, gravel, clay or snow: whatever a shovel digs, and '
         'anything lying on the ground, goes in. The bucket holds $(l)128 blocks$(). Hold ' + ATTACK + ' to cut a ramp down.$(br2)It '
         'doesn\'t dig stone; that\'s for the excavator and the bulldozer.'),
    image('wheel_loader', 'Lift the bucket, drive up to a truck and tip it in.'),
    text('Click ' + USE + ' to $(l)lift$() the bucket, high enough to clear a dump truck\'s side, and again to let it down. With it '
         'up, hold ' + ATTACK + ' to $(l)tip$() it out: into a truck, a chest, or a heap.$(br2)It\'s quick on the road, so it\'s the '
         'one to carry earth a short way without a truck.'),
    image('loader_scooping', 'Driving into a pile of gravel, bucket down.'),
], sort=3)

entry('construction', 'crane', 'The Crane', 'reikocars:crane', [
    text('Stop on the ground and press ' + K('hitch') + ': its outriggers go down and the boom goes up. It can\'t drive again until '
         'you fold it away.$(br2)The hook hangs over whatever you look at. Hold ' + ATTACK + ' on a vehicle or a block to $(l)pick it '
         'up$(), look at where it should go, and hold ' + USE + ' to $(l)set it down$().'),
    image('crane', 'A car on the hook, swinging round to where you look.'),
    text('It reaches $(l)17 blocks$() out and about 20 up.$(li)$(l)Vehicles:$() any you have the key for, with nobody in it.$(li)'
         '$(l)Blocks$() keep what\'s inside: a chest its things, a furnace its fire, a barrel its goods. Not doors, beds, '
         'spawners, or this mod\'s shops and pumps.'),
    image('crane_seat', 'The outline shows where a block will go.'),
], sort=4)

# -- Custom cars --

entry('custom', 'building', 'Building a Custom Car', 'reikocars:hot_rod_frame', [
    text('The cars at the ' + L('getting_started/workbench', 'Car Workbench') + ' come ready made. A $(l)custom car$() is one you put '
         'together yourself: start with a bare frame, bolt on every part by hand, and it drives as well (or as badly) as what '
         'you put in it.$(br2)There are $(l)23 frames$() and over 550 parts, and more again for ' + L('custom/bikes', 'motorcycles') + ', ' + L('custom/toys', 'quads, karts and buggies') + ' and '
         + L('custom/trailers', 'trailers') + '.'),
    image('custom_stages', 'Halfway there: running gear, wheels and seats, and no body yet.'),
    text('$(l)New to it?$() ' + L('custom/first_build', 'Your first build') + ' takes an easy car and tells you what to do next, from the bare frame to the '
         'first drive.$(br2)$(l)Got something in mind?$() The ' + L('custom/planner', 'Build Planner') + ' tries any part on any car, on paper, before '
         'you\'ve made a thing.'),
    text(f'$(li)Make a frame and some parts at a {I("parts_bench")} (' + L('custom/parts_bench', 'the next page') + '), or draw ' + L('custom/own_frame', 'a frame of your own') + '.'
         f'$(li)Put the frame down: it stands on jacks.$(li)Hold a part and look at the frame. A $(l)green$() ghost shows where it '
         f'goes; click {USE} to put it there. If it\'s $(l)red$(), the panel beside it says why.$(li)Do its bolts up with a '
         f'{I("car_wrench")}.'),
    image('custom_ghost', 'An engine, about to go in.'),
    text(f'$(l)Bolts:$() a part goes on finger-tight. With the wrench in your hand, hold {USE} on it until every bolt\'s done up. '
         f'Hold {K("key.sneak")} as well to undo them; with none left, the part comes off into your pockets.$(br2)To reach a part '
         f'behind another, sneak and scroll. BuildCraft\'s wrench does as well as ours.'),
    image('custom_bolts', 'Two of six done. Under them, what the car still needs.'),
    text('$(l)What goes first:$() brakes and rims need the suspension, tires need rims, the transmission needs the engine, and the '
         'drivetrain the transmission. Take the hood off to get at the engine. A tall engine needs a hood with a scoop or a cutout.'
         '$(br2)The panel lists what\'s left; when it says $(l)Ready to drive$(), fill it up and go.'),
    craft('car_wrench'),
    text('Then it\'s a car like any other: it needs a key, a license plate and fuel, and you can wash it, fix it at a Repair '
         'Bench, sell it, or pick it up (it keeps its parts).$(br2)Tuning kits don\'t go on it. To tune it, change its parts, or put it on a '
         + L('custom/dyno', 'Dyno') + '.'),
], sort=0, priority=True)

entry('custom', 'parts_bench', 'The Parts Bench', 'reikocars:parts_bench', [
    text(f'A {I("parts_bench")} makes every frame and part. It has a tab for each sort, with trailers, truck add-ons and the wild ones last. Click a part to see it turn, what it does and what it takes; the bench uses what you\'re carrying. A green '
         'square means you have enough.$(br2)$(l)Make 4$() makes a set: tires, rims, brakes or doors.'),
    craft('parts_bench'),
    image('parts_bench', 'What it takes is along the bottom, in red if you\'re short.'),
    text('$(l)Grades:$() mechanical parts come in four.$(li)$(l)Junk$(): half the materials. Weak, heavy, and soon worn out'
         '$(li)$(l)Stock$(): what it says on the box$(li)$(l)Sport$(): 12% better, for a few gold gears$(li)$(l)Race$(): 25% better '
         'and lighter, for gold and diamond gears$(br2)Mix them as you like.'),
], sort=1)

entry('custom', 'own_frame', 'A Frame of Your Own', 'reikocars:frame_table', [
    text(f'Every frame at the Parts Bench is somebody else\'s idea. At a {I("frame_table")} you draw $(l)your own$(): where the tubes run, how long, wide, low and tall '
         'the car is, and whose nose, doors and tail it has. The body\'s panels are made to fit, whatever you come up with.$(br2)Then you cut the tubes and weld it together, joint by joint. It does ' + L('custom/own_bikes', 'motorcycles') + ', ' + L('custom/own_rigs', 'big rigs and buses') + ' and ' + L('custom/own_trailers', 'trailers') + ' too.'),
    craft('frame_table'),
    craft('steel_tube', 'chromoly_tube'),
    image('own_frame_draw', 'White squares are joints. The body\'s there to go by.'),
    text('$(l)Start$() with one of five sorts, laid out for the body you\'ve picked, or press $(l)Start Clean$().$(li)$(l)Ladder$() and $(l)Perimeter$(): two rails, inside the cabin or round it'
         '$(li)$(l)Backbone$(): one spine$(li)$(l)Space$(): thin tubes in triangles$(li)$(l)Full Cage$(): the same, over your heads$(br2)Every tube you draw is on both sides of the car.'),
    text('$(l)The tools:$()$(li)$(l)Move$(): drag a joint or a tube. Drop a joint on another, and they\'re one$(li)$(l)Tube$(): click where it starts, and where it ends$(li)$(l)Thickness$()$(li)$(l)Cut$()'
         f'$(br2)Drag the paper to turn it, scroll to come closer, and press $(l)1$() to $(l)4$() for the side, top, front and all round. {K("key.sneak")} goes in finer steps.'),
    text('$(l)Body$() picks a nose, a cabin and a tail, and which end the engine\'s at. $(l)Sizes$() has 13 sliders: a longer hood, a wider track, bigger wheels, windows like slits. The tubes come '
         'along with the body.$(br2)Can\'t think of anything? Press $(l)Surprise$().'),
    text('$(l)Test$() says whether it\'ll hold.$(li)$(l)Stiffness$(): a stiff frame corners better$(li)$(l)Strength$(): a weak one keeps less of a crash off you$(li)$(l)Crash guard$(): how much tube there is round you'
         '$(li)$(l)Lightness$()$(br2)$(l)Twist It$() and $(l)Bump It$() show where it gives: blue tubes have it easy, red ones are about to bend. $(l)Triangles$() don\'t give. Squares do.'),
    image('own_frame_test', 'Twisted, and shown larger than life.'),
    text('Axles, engine and seats each need a tube within reach, and tubes can\'t go through people, wheels or the engine. The Test page says what\'s wrong; click a line to see where.$(br2)$(l)Metals:$() '
         'steel does for most. $(l)Chromoly$() takes twice as much before it bends. $(l)Alloy$() weighs a third, but gives more.'),
    text('Press $(l)Cut the Tubes$(), and you get the frame, only tacked together. Put it down and weld every joint, as in ' + L('custom/welding', 'Cutting and Welding') + '. Nothing bolts on until they\'re all done. Good welds '
         'make it stiffer.$(br2)Then it\'s a frame like any other: it takes nearly every part there is.'),
    image('own_frame_weld', 'Eighteen to go.'),
    text(f'$(l)Changed your mind?$() Use the bare frame on the table, and it comes apart into tubes again: all of them if it\'s only tacked, three in four once it\'s welded.$(br2)$(l)Copy$() gives you a code for the design, and $(l)Paste$() '
         'draws up a friend\'s. A ' + L('custom/blueprints', 'Blueprint') + ' of the car has its frame in it too.'),
    image('own_frame_cars', 'Tall Order, and what\'s under it.'),
], sort=1, priority=False)

entry('custom', 'own_rigs', 'Big Rigs of Your Own', 'reikocars:coach_frame', [
    text(f'A {I("frame_table")} does $(l)big rigs$() and $(l)buses$() too. Click the arrow by $(l)Kind$() till it says so.$(br2)Pick a nose, a cab and a back end. A long nose on a day cab? A bus\'s cabin on a truck, for a crew of four? Go ahead. Everything at the '
         'Parts Bench bends to fit.'),
    image('own_rig_draw', 'Every dot bends a line.'),
    text('$(l)Lines$() is a page that only these have. The dots on the drawing are the lines of the body: the hood, the roof and the sides. $(l)Drag one$(), and the body bends to it. There are sliders for them, too.$(br2)Lay the windshield back, drop the nose, or run the roof up '
         'to the top of a trailer. $(l)Corners$() makes the bends sharp ones.'),
    text('$(l)Sizes$() has the 13 sliders cars have. On a bus, $(l)Rows of seats$() puts more in, or takes some out, each with its own window. On a rig, plenty $(l)Behind the cabin$() leaves room for a sleeper behind the cab.'),
    image('own_rig_lines', 'Streamliner, from above.'),
    text('$(l)Test$() has more to say about these. The tubes are thicker, and there\'s a trailer\'s weight on the fifth wheel, or a bus full of people.$(li)$(l)In the wind$(): how well it slips through the air. The slipperier it is, the faster it goes$(br2)The five sorts of '
         'frame at $(l)Start$() are laid out for whatever you\'ve drawn. A $(l)Ladder$() is what most trucks have. A $(l)Full Cage$() suits a bus.'),
    image('own_rig_test', 'Twisted. Red tubes are about to bend.'),
    text('Then it\'s like ' + L('custom/own_frame', 'any frame of your own') + ': cut the tubes, weld every joint, and build it up.$(br2)A rig takes a fifth wheel and pulls any semi-trailer there is. A bus runs routes, whoever\'s nose it has. With a truck\'s back end, a bus\'s cabin is just a big '
         'cab, and nobody waits for it at the stop.'),
    image('own_rigs', 'Six that somebody\'s drawn already.'),
], sort=1, priority=False)

entry('custom', 'machine_shop', 'The Machine Shop', 'reikocars:lathe', [
    text(f'The bench\'s parts are fine. Yours can be better. On a {I("lathe")} and a {I("milling_machine")} you cut a part by hand, and '
         'sign it. The closer you cut, the better it is, by up to $(l)15%$() over one off the bench.$(br2)It works for everything that '
         'comes in grades, from brakes to camshafts, except junk ones and engines in one piece.'),
    craft('lathe', 'milling_machine'),
    text(f'$(li)At the {I("parts_bench")}, pick a part and press $(l)Blank$(): a rough lump of metal, for the same materials. Hold shift '
         f'for four alike.$(li)Click {USE} on the machine with it. The boxes along the top say what it needs, and on which machine. Most need '
         'some work on each.$(li)Press $(l)Take it off$(), and carry it to the other one.'),
    image('machine_shop', 'Chips fly.'),
    text('$(l)Cut to size:$() hold to feed the cutter in, and let go at the $(l)gold line$(). It speeds up the longer you hold. You get three '
         'cuts, so take most of it off with the first and creep up with the rest; the dial shows the last little bit.$(br2)Too much off can\'t '
         'be put back.'),
    image('machine_size', 'Two cuts left, and some way to go.'),
    text('$(l)Follow the line:$() the table moves by itself. Keep the cutter on the line with the mouse, or with up and down. Look ahead of '
         'it, not at it.$(br2)Each step is scored out of 100. Together they make the part $(l)Rough$(), $(l)Sound$() (as the bench\'s), '
         '$(l)Good$(), $(l)Fine$(), $(l)Precision$() or a $(l)Masterpiece$().'),
    image('machine_line', 'Valve reliefs, following the plan.'),
    text('$(l)Practice$() makes you better. Every step earns points, more for Sport and Race parts.$(li)$(l)Apprentice$(): up to Good'
         '$(li)$(l)Machinist$(): up to Fine$(li)$(l)Toolmaker$(): up to Precision$(li)$(l)Master Machinist$(): Masterpieces$(br2)With '
         'every rank the machines get easier to keep up with, too.'),
    text('$(l)Signing:$() when it\'s done, put your shop\'s name to it if you have one, and press $(l)Sign it$(). Your name stays on the '
         'part for good, on or off a car, and a car says who made what\'s in it.$(br2)Well-made parts are worth more, so there\'s a living in '
         'making them for other people.'),
    image('machine_signed', 'Somebody\'s best work.'),
], sort=2)

entry('custom', 'sheet_metal', 'Shaping Panels', 'reikocars:sheet_metal_bench', [
    text(f'At a {I("sheet_metal_bench")} you make a $(l)hood$(), $(l)fenders$(), a $(l)door$(), a $(l)roof$() or a $(l)trunk lid$() that nobody else has: rolled, folded, cut and welded out of flat sheets, by '
         'hand. Whatever you do to the metal shows on your car in the picture beside it, and it fits every frame that takes one.'),
    craft('sheet_metal_bench'),
    craft('steel_sheet', 'copper_sheet'),
    text('Choose a metal:$(li)$(l)Steel$() does as it\'s told$(li)$(l)Copper$() stretches furthest, and shows every slip$(li)$(l)Alloy$() weighs under half as much, but won\'t go as far$(br2)A door takes three sheets, a hood or a trunk lid four, a roof five and fenders '
         'six. Every scoop or fin is one more. The arrows under the picture change which car it\'s shown on, and $(l)Bare$() whether it\'s painted.'),
    image('sheet_bench', 'A bulge, folds, nostrils and louvers.'),
    text('Pick a tool, set how high and how wide, and draw along the metal. The needle shows your pace: $(l)keep it in the gold$() and the work comes out even.$(li)$(l)Rollers:$() smooth curves$(li)$(l)Folding brake:$() sharp creases'
         '$(li)$(l)Bead roller:$() thin ridges$(li)$(l)Snips:$() holes$(li)$(l)Scoop, louvers, fin, rivets:$() drag out where it goes'),
    text('$(l)Planishing hammer:$() tap along what\'s uneven to smooth it out. It can make bad work decent, but not perfect.$(br2)Right-click any of it to take it out again; what was welded on comes back as a sheet. A finished panel can go '
         'back on the bench too.'),
    image('sheet_cars', 'One frame, and some of what can be done to it.'),
    text('$(l)Doors:$() clamp down up to four on top of each other, and they come out alike. One fits any doorway, left or right, front or back.$(br2)$(l)Roofs:$() what stands on one goes up with it. A hole lets the daylight '
         'in.$(br2)$(l)Trunk lids$() go on a Notchback, Coupe or Turtle-Deck Rear and open like the old one did. Other rears have none.'),
    image('sheet_doors', 'Doors, a roof and a trunk lid, by hand.'),
    text('$(l)The shape matters:$()$(li)Scoops, louvers and holes cool the engine; scoops and tall shapes catch the wind$(li)A bulge or a hole makes room for a tall engine$(li)Wide fenders turn '
         'better$(li)Folds and ridges stiffen doors and roofs for a crash; holes weaken them$(li)A trunk lid with its back edge turned up grips at speed'),
    text('$(l)Sign and finish$() puts your name on it, and your shop\'s. How good it is goes by how even all of it came out, up to what your rank in ' + L('custom/machine_shop', 'the Machine Shop')
         + ' allows: it\'s the same practice.$(br2)Panels come off bare. Paint them on the car, like any other, or don\'t.'),
], sort=2)

entry('custom', 'composites', 'Carbon Fiber', 'reikocars:carbon_cloth', [
    text(f'Nearly any painted body part can be made again in $(l)carbon fiber$() or $(l)fiberglass$(), by hand: the same shape, at a quarter of the weight. It never rusts. You need a {I("layup_table")} and, for carbon, '
         f'an {I("autoclave")}.$(br2)What you work on stays in your inventory.'),
    craft('layup_table', 'autoclave'),
    craft('fiberglass_cloth', 'epoxy_resin'),
    text('$(l)1. The mold:$() bring a body part to the table, with Fiberglass Cloth, Epoxy Resin and a honeycomb, and roll the resin in. You keep the part. A mold is good for up to 20 more, and every mark in it shows on '
         'all of them.$(br2)A hood you\'ve $(l)' + L('custom/sheet_metal', 'shaped yourself') + '$() makes a mold of just that hood.'),
    image('layup_pick', 'Any cloth, any weave, any finish.'),
    text('$(l)2. Laying it up:$() pick the mold, then the cloth, the weave, the layers and the finish. The bars show how light and how strong it\'ll be.$(li)$(l)Fiberglass:$() cheap and easy$(li)$(l)Carbon:$() stiff and light'
         '$(li)$(l)Aramid:$() hardest to break$(li)$(l)Hybrid:$() carbon and dyed aramid$(br2)A honeycomb $(l)core$() makes it much stiffer.'),
    craft('carbon_cloth', 'aramid_cloth'),
    craft('honeycomb_core', 'patch_kit'),
    image('layup_rolling', 'White is dry. Bubbles are air.'),
    text(f'Hold {ATTACK} and roll $(l)from the middle out$(), to chase the air over the edge. When the roller\'s dry, $(l)dip it$() in the tray. Too much resin only makes it heavy.$(br2)Three layers go down at a time. The resin '
         'won\'t stay runny for ever, so don\'t dawdle.'),
    text(f'$(l)3. Baking:$() take it to the Autoclave while it\'s wet. Hold {ATTACK} for heat, and stay in the $(2)green$(). While the resin\'s thin, in the $(9)blue$(), put the $(l)pressure$() on.$(br2)Or leave it: '
         'it hardens by itself in three minutes. Fiberglass hardly minds. Carbon comes out weaker.'),
    image('autoclave', 'Now for the pressure.'),
    text('$(l)4. Trimming:$() back at the table, follow the ring round the edge with the saw. Sign it if you like, and bolt it on.$(br2)$(l)Paint$() goes on it like on any part. The table can $(l)sand it off$() again, down to '
         'the weave, for nothing.'),
    image('carbon_car', 'Twill, wherever it isn\'t painted.'),
    text(f'$(l)Crashes:$() it doesn\'t dent. A small knock $(l)springs back$(); a hard one $(4)cracks$() it, and a hammer won\'t help. Hold a {I("patch_kit")} on the crack till it\'s closed. Then let it set, sand it flat and '
         'touch it up, as with ' + L('care/bodywork', 'filler') + '.'),
    image('cracked_panel', 'That one didn\'t spring back.'),
], sort=2)

entry('custom', 'rims', 'Rims of Your Own', 'reikocars:wheel_foundry', [
    text(f'At a {I("wheel_foundry")} you draw up a rim, and then you cast it. There are 9 kinds of $(l)spokes$(), from stars to moon discs, and you pick how many, '
         'how thick, how deep they sit and how they curve, the lip, the cap, the metal and the finish.$(br2)Drag the wheel to turn it, and see it '
         'with a tire on or bare.'),
    craft('wheel_foundry'),
    image('own_rim', 'Ten thin spokes in gold: pretty, heavy, and not very tough.'),
    text('$(l)Metals:$() magnesium\'s the lightest, and a light rim gets a car rolling sooner. Steel\'s heavy and tough. Gold is soft, and shows off.$(li)More '
         'and thicker spokes are $(l)tougher$().$(li)A $(l)Beadlock$() lip holds a tire that\'s run soft, off the road.$(li)$(l)Fan$() spokes cool the brakes.'
         '$(li)The $(l)size$() has to be the tire\'s, too. Ordinary tires go on Standard.'),
    text(f'$(l)Casting it:$() hold {ATTACK} for the burner till the heat\'s in the green, and press $(l)Start Pouring$(). Then tip the ladle with the mouse, up and down: '
         'keep the light on the green band, which wants more metal for the wide parts of the mold than for the thin ones.$(br2)Stop when it\'s full. '
         'Too fast, too slow, too hot, too cold: it all shows.'),
    image('pour_rim', 'Halfway up the spokes.'),
    text('What comes out is a rough casting. Take it to ' + L('custom/machine_shop', 'the Machine Shop') + ': turn it on the Lathe, mill the spokes and drill the holes, and '
         'sign it. The pouring counts for as much as a step there.$(br2)$(l)Copy$() gives you a code for the rim, to keep or give away; '
         '$(l)Paste$() draws up somebody else\'s.'),
], sort=2)

entry('custom', 'tires', 'Tires of Your Own', 'reikocars:tire_press', [
    text(f'A {I("tire_press")} makes a tire with $(l)your own tread$(). Draw it square by square: {ATTACK} cuts a groove, {USE} fills it in again. It '
         'goes on round the tire, over and over. Draw one side and have the other the same, or start from one of 13 there are.'),
    craft('tire_press'),
    image('own_tire', 'Paw prints, in winter rubber with studs.'),
    text('$(l)What you draw is how it drives.$() The bars show it, against an ordinary tire\'s at the little mark.$(li)Lots of $(l)rubber$() holds a dry road, and '
         'lasts$(li)$(l)Grooves$() along it let water out$(li)$(l)Edges$() and thin cuts bite in snow$(li)Big $(l)blocks$() with wide gaps throw out mud, and climb '
         'rocks'),
    text('Then pick the $(l)rubber$(), from hard, which lasts, to soft, which sticks; how deep the grooves are, how wide it is, and whether it has $(l)studs$() for ice. '
         'Put a $(l)name$() on its side, in white or gold if you like.'),
    text(f'$(l)Curing it:$() hold {ATTACK} for steam. Keep the heat in the green, and mind that it goes on rising for a bit after you let go. When the '
         'clock says it\'s cured, $(l)open the press$(): too soon and it\'s soft in the middle, too late and it\'s gone hard.$(br2)Better tires grip a little '
         'more and last longer. How good yours can be goes by your rank as a machinist.'),
    image('cure_tire', 'Just hot enough, and halfway there.'),
], sort=2)

entry('custom', 'wheels', 'Wheels, Put Together', 'reikocars:tire_machine', [
    text(f'A tire from the press goes on its rim with a {I("tire_machine")}.$(li)Click {USE} with the rim, then with the tire.$(li)Hold {USE} to work the tire '
         'over the edge.$(li)Let go, and hold it again for $(l)air$(). Both beads pop into place, and it wants 32 to 38 psi: let go in the green. Over 52, it '
         '$(l)bursts$().'),
    craft('tire_machine', 'wheel_balancer'),
    image('tire_machine', 'Two pops, and the needle in the green.'),
    text(f'Sneak and click {USE} with an empty hand to take the wheel off. It bolts to a car in $(l)one piece$(), and comes off in one, so you can have a winter set on '
         f'the shelf.$(br2)To get the tire off again, put the wheel back on the machine and hold {USE}. Ordinary rims and tires can go on it as well.'),
    text(f'$(l)Balancing:$() a new wheel\'s never quite even all round. Put it on a {I("wheel_balancer")}, and click {USE} with an empty hand to $(l)spin$() it. It says '
         f'how many grams it\'s out.$(li)Turn it by hand, left or right, till the mark\'s at the $(l)top$()$(li)Click with {I("wheel_weights")} to clip them on$(li)Spin it '
         'again, to see if you got it'),
    image('wheel_balancer', 'The light side\'s at the top: three weights go on there.'),
    text('Out of balance, a wheel $(l)shakes the car$() from about 35 mph, worst at 55. You feel it in the wheel, the car holds on a little less, and the tires wear faster. '
         'Balanced to 5 grams, they last longer than any.$(br2)A crash knocks weights off, and so does a drop of more than three blocks. A tough rim minds it less.'),
    image('own_wheels', 'Drawn, poured, cured, balanced.'),
    craft('wheel_weights'),
], sort=2)

entry('custom', 'own_lights', 'Lights of Your Own', 'reikocars:lamp_bench', [
    text(f'At a {I("lamp_bench")} you draw headlights and taillights that nobody else has. Start from one of 15 there are, or from nothing.$(br2)$(l)Shape:$() pick an outline '
         f'and drag its corners about. {ATTACK} on an edge adds a corner, {USE} takes one out. Up to three lenses go on each side.'),
    craft('lamp_bench'),
    image('own_lights', 'Burning, at sundown.'),
    text('$(l)Lamps:$() behind the lens is a board of little lamps. Paint what each one\'s for:$(li)$(l)Main beam$() lights the road$(li)$(l)Running$() and $(l)tail$() lights are there to be seen'
         '$(li)$(l)Turn signals$(), and $(l)Switchbacks$(), which turn into them$(li)$(l)Brake$() and $(l)reverse$() lights$(li)$(l)Reflectors$()'),
    image('lamp_bench', 'An angry eye, one lamp at a time.'),
    text('The more main beam there is, the $(l)further you see$() at night. With none, the road stays dark.$(br2)Halogen warms up and fades out, xenon strikes and then gets brighter, LED is instant, and $(l)laser$() '
         'reaches furthest. Smoked glass looks mean, and costs you some light.$(br2)There are 16 colors for the lamps and the glass. Pick a pattern for the lens, a housing and a rim.'),
    text('$(l)Show:$() how they come on. They sweep, chase, sparkle, open like eyes, or go in $(l)your own order$(): pick a color under the board, and paint the lamps with it. Violet comes on last.'
         '$(br2)Turn signals can sweep and brake lights can spread, too. Try it all out right there, before you build them.'),
    text(f'$(l)Building them:$() hold {ATTACK} on the ring, and follow it round the lens with the sealant. A steady hand makes brighter lights that are worth more, as far as your rank in '
         + L('custom/machine_shop', 'the Machine Shop') + ' lets you.$(br2)They bolt on like any other lights, on every custom car. $(l)Copy$() gives you a code for the design, and $(l)Paste$() draws up a friend\'s.'),
], sort=2)

entry('custom', 'own_glass', 'Glass of Your Own', 'reikocars:glass_bench', [
    text(f'A {I("glass_bench")} makes windows in any shape: portholes, hearts, shark fins, $(l)sunroofs$() and whole $(l)glass roofs$(). Drag the corners, and say how wide and tall it is. 16 pixels are one block.'
         '$(br2)Then pick the tint, the smoke, a sun strip, how far it bulges, and the trim round it.'),
    craft('glass_bench', 'suction_cups'),
    image('own_glass', 'A heart in the door, a rainbow in the window, and the roof tipped up.'),
    text('$(l)Finish:$() clear, frosted, a mirror, or a rainbow.$(br2)$(l)Etching:$() draw on it. Three acids frost it, and 16 colors stain it like a church window. There are pictures to stamp, and letters, and it can '
         'do both sides alike.$(br2)Grinding the edge goes like sealing ' + L('custom/own_lights', 'a lens') + ': follow the ring.'),
    image('glass_bench', 'Stained, like a rose window.'),
    text(f'$(l)Putting it in:$() hold it up to a custom car, and you see where it would go.$(li)On metal, hold {USE} to $(l)cut a window$() there: in a door, a roof, a hood, or the back$(li)On a window, hold {USE} to '
         f'$(l)swap the glass$()$(li)Hold {K("key.sneak")} to put it exactly where you point, and scroll to turn it$(li)One that\'s too big gets ground down a little, till it fits'),
    image('cut_window', 'Mind the sparks.'),
    text(f'Up to six windows can be cut in one part. A soft top takes none, and nor does a motorcycle.$(br2)A pane that $(l)tips open$() makes a sunroof: press {K("top")}, like you would for a soft top.'
         f'$(br2)To take glass out again, hold {USE} on it with {I("suction_cups")}. The hole\'s closed up, and you get the pane back.'),
], sort=2)

entry('custom', 'own_brakes', 'Brakes of Your Own', 'reikocars:brake_bench', [
    text(f'At a {I("brake_bench")} you make brakes nobody else has: the disc, the caliper, and a name on it. Start from one of eight there are, or from what you\'re holding.$(br2)The bars show what it comes to, '
         'each marked with an ordinary Disc Brake\'s, and the curve how well it bites as it gets hot.'),
    craft('brake_bench'),
    image('own_brakes', 'The eight there are to start from.'),
    text('$(li)$(l)Bigger$() discs stop harder and take more heat. The two biggest don\'t fit in Small rims$(li)$(l)Vents, holes$() and $(l)slots$() keep it cool, but holes make it warp sooner$(li)$(l)More pistons$() '
         'squeeze harder$(li)$(l)Race pads$() are weak until they\'re hot, and $(l)Street$() pads fade first$(li)An $(l)air duct$() cools, a $(l)dust shield$() keeps out the wet'),
    image('brake_bench', 'Follow the green line.'),
    text(f'$(l)Making it:$()$(li)$(l)Turn$() the disc: hold {ATTACK} and follow the line$(li)$(l)Drill$() it: click when a mark\'s right under the bit$(li)$(l)Bore$() the caliper: hold, and let go at the line$(br2)'
         'A steady hand makes a better brake, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you. $(l)Copy$() and $(l)Paste$() share designs.'),
], sort=2)

entry('custom', 'cast_block', 'Casting a Block', 'reikocars:engine_foundry', [
    text(f'At an {I("engine_foundry")} you cast an engine block nobody else has: how many $(l)cylinders$(), how they\'re $(l)set out$(), how big they are, what it\'s made of and how thick its $(l)walls$() are.$(br2)'
         'The curve shows what an engine like that makes with stock parts, and below it is which frames it fits.'),
    craft('engine_foundry'),
    image('foundry_screen', 'Sixteen cylinders, in bronze.'),
    text('$(li)$(l)Bore$() is how wide a cylinder is. Wider makes more power, and a longer engine$(li)$(l)Stroke$() is how far the piston goes. Longer pulls harder but revs less, and makes a taller engine$(li)$(l)Diesels$() are '
         'heavy and slow, and pull$(br2)$(l)Hear It$() revs it up. $(l)Copy$() and $(l)Paste$() share designs.'),
    text('$(l)Iron$() is cheap and easy to pour. $(l)Tough iron$() takes more boost. $(l)Aluminum$() is half the weight, $(l)magnesium$() lighter still but weak. $(l)Bronze$() is for looks. A scrap of $(l)netherite$() makes one that takes '
         'any boost you like.$(br2)Point at anything on the screen to read what it does.'),
    image('foundry_pour', 'Up to pour faster, down to slow.'),
    text(f'$(l)Melt it:$() hold {ATTACK} until the needle\'s in the green, then press $(l)Pour$().$(br2)$(l)Pour it:$() move the mouse up to pour faster and down to slow. Stay in the green, and stop at the yellow line. Too fast makes bubbles, and '
         'too slow lets it set in layers.'),
    image('foundry_bore', 'Slowly, now.'),
    text(f'$(l)Bore it:$() hold {ATTACK} to cut. The mouse sets how fast. Stay in the green, and let go at the yellow line.$(br2)A steady hand makes a stronger block, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop')
         + ' lets you.$(br2)Then put it on an ' + L('custom/engines', 'Engine Stand') + ' and build it up.'),
    image('cast_v16', 'It wants a very long hood.'),
], sort=4)

entry('custom', 'bike_engines', 'Motorcycle Engines', 'reikocars:barrels_big', [
    text(f'Motorcycle engines can be built by hand too, on an {I("engine_stand")}, like ' + L('custom/engines', 'a car\'s') + '. There are $(l)8 cases$(), from a lawnmower\'s to an inline four. Find them on the engine page of the '
         + L('custom/parts_bench', 'Parts Bench') + ', under $(l)Motorcycles$().$(br2)With stock parts they\'re as strong as the ones that come in one piece.'),
    image('bike_engine_stand', 'A parallel twin, nearly done.'),
    text('$(l)Barrels$() are the cylinders. They go on after the rods and pistons. $(l)Aluminum$() ones are light and run cool, $(l)big-bore$() ones make a bigger engine, and $(l)plated$() ones are the strongest and rev the most.$(br2)'
         'The rest is what goes in a car\'s engine: crank, rods, pistons, gaskets, heads and cam.'),
    text('$(l)A two-stroke$() has no cam, no valves and no oil pan. It takes $(l)reeds$() instead: steel, fiberglass or carbon.$(br2)$(l)An electric$() bike motor takes windings, a rotor and an inverter, like a car\'s: ' + L('custom/bike_electric', 'more here') + '.$(br2)You can also '
         + L('custom/cast_block', 'cast a motorcycle\'s block') + '. Its cylinders are part of it, so it takes no barrels.'),
], sort=4)

entry('custom', 'own_headers', 'Headers of Your Own', 'reikocars:header_bench', [
    text(f'$(l)Headers$() are the pipes from each cylinder of an engine to its exhaust, or to its turbo. At a {I("header_bench")} you bend and weld your own.$(br2)Pick an engine and one of six designs to start from. '
         'Then $(l)drag the dots$() to move the pipes. A red pipe is too tight, or in the way of something.'),
    craft('header_bench'),
    image('own_headers', 'Drag it round to see behind.'),
    text('$(li)$(l)-$() and $(l)+$() make every pipe an inch shorter or longer, and $(l)Even$() makes them all one length$(li)$(l)Hear It$() revs the engine up with your pipes on it$(li)$(l)Copy$() and $(l)Paste$() share designs$(br2)'
         'Only one side is drawn. The other\'s the same.$(br2)They bolt on under the hood, to any engine with the same cylinders. Any exhaust can go behind them, but for zoomies and open headers, which are headers already.'),
    image('header_bench', 'Keep the needle in the green.'),
    text(f'$(l)Making them:$()$(li)$(l)Bend:$() hold {ATTACK} to pull the lever, and let go a little past the green line, as the pipe $(l)springs back$(). Titanium does most$(li)$(l)Weld:$() follow the seam up and down. Hold for more heat, '
         'and let go before it burns through$(br2)A steady hand makes better ones, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you.'),
], sort=2)

entry('custom', 'header_shapes', 'What Pipes Do', 'reikocars:headers_handmade', [
    text('$(l)How long:$() long pipes pull at $(l)low revs$(), short ones at $(l)high revs$(). The curve at the bench shows what yours add, and a yellow line where they work best.$(br2)$(l)How wide:$() narrow ones choke the engine '
         'up high. Too wide, and it\'s lazy down low.$(br2)$(l)How even:$() pipes all of one length add the most.'),
    image('header_shapes', 'Six designs for the same engine.'),
    text('$(l)How it sounds:$() even pipes howl. Uneven ones make it $(l)lope$(), like an old flat four. Longer ones are deeper, titanium rings, and wrapping hushes it a little.$(br2)$(l)Joined in pairs$(), they help over more of the '
         'revs, but add less at the best of it.'),
    image('headers_on', 'A bundle of snakes.'),
    text('$(l)For a turbo:$() pick $(l)Turbo$() under Lead to. Short, narrow, $(l)wrapped$() pipes keep the heat in, and it wakes up sooner. See ' + L('custom/turbos', 'Building a Turbo') + '.$(br2)$(l)Finish:$() wrap or ceramic keeps the engine bay '
         'cooler. Ceramic takes any color. Bare pipes turn blue and gold where they\'re hot.'),
], sort=2)

entry('custom', 'own_muffler', 'Mufflers of Your Own', 'reikocars:muffler_bench', [
    text(f'At a {I("muffler_bench")} you build a muffler from the inside out, and set your own exhaust sound.$(br2)It\'s drawn cut open. $(l)Click$() a room to choose it, $(l)drag$() a wall to move it, and scroll over a room to tune it. '
         '$(l)+$() puts a wall in, $(l)-$() takes one out. Ten are ready to start from.'),
    craft('muffler_bench'),
    image('own_muffler', 'Two resonators, and packing between.'),
    text('$(li)$(l)Hear It$() revs the engine up with it on. Change something, and you hear it$(li)$(l)Look$() turns to the outside$(li)$(l)Copy$() and $(l)Paste$() share designs$(br2)It bolts on under any custom car, truck or bus, where the '
         'exhaust ends: one for each pipe, or up on the stacks. See ' + L('custom/exhaust_notes', 'Exhaust Notes') + ' for the ones that come in one piece.'),
    image('muffler_making', 'Click just as the ring comes under it.'),
    text(f'$(l)Making one:$()$(li)$(l)Punch$() each hole on its chalk ring$(li)$(l)Knock$() in the walls and the packing: hold {ATTACK} to raise the mallet, and let go to hit. Down to the green line, and no further$(li)$(l)Roll$() the '
         'end shut: hold to lean on it, let go to ease off$(br2)A bad seam leaks. Good work lets the engine breathe better, too.'),
    craft('muffler_packing'),
    text(f'$(l)Packing burns out$() as you drive, and the car gets louder. Boost burns it sooner. Look at the muffler under it with {I("muffler_packing")} in your hand, and hold {USE} to pack it again. On a lift it\'s quicker.$(br2)What you '
         'packed it with to begin with is what it\'s like again.'),
], sort=5)

entry('custom', 'muffler_rooms', 'What Rooms Do', 'reikocars:muffler_handmade', [
    text('$(li)$(l)Empty:$() sound bounces around and cancels itself out. Takes the most out of low notes, and chops up the beat$(li)$(l)Packed:$() soaks up high notes, and hardly slows the gas$(li)$(l)Resonator:$() swallows one note, and '
         'leaves the rest$(li)$(l)Turnaround:$() there, back, and there again. Very quiet, but the engine has to push'),
    image('muffler_shapes', 'Nine of the ten to start from.'),
    text('$(l)The curve$() shows what stays inside, from low notes to high ones. Yellow lines are the notes your engine makes out on the road.$(br2)$(l)Too much drone?$() Give it a resonator, and tune it until its bump sits on the first yellow '
         'line. More holes make it swallow a higher note, a longer room a lower one.'),
    image('muffler_curve', 'The bump on the left is right on the drone.'),
    text('$(l)Bore:$() a wide pipe lets a big engine breathe, but lets more sound out.$(br2)$(l)Size:$() bigger rooms keep in more of the low notes.$(br2)$(l)Metal:$() titanium rings, and carbon fiber takes the edge off.$(br2)$(l)Extra:$() a whistle, '
         f'or a valve that lets everything out past the muffler: {K("valve")} opens it.'),
    text('$(l)Packing:$()$(li)$(l)Fiberglass$() lasts about 60,000 blocks$(li)$(l)Steel wool$() 400,000, but it has to be packed tight$(li)$(l)Basalt$() 200,000, and it\'s heavy$(li)$(l)Sheep\'s wool$() 14,000$(br2)A thin muffler is quietest '
         'packed tight, and a fat one packed loosely.'),
], sort=5)

entry('custom', 'hot_brakes', 'Hot Brakes', 'reikocars:bias_knob', [
    text('Every stop makes $(l)brakes of your own$() hotter. They glow, then smoke and $(l)fade$(): you stop less and less. Drive on, and they cool.$(br2)Keep going and the disc $(l)warps$(). The pedal shakes. Cold water '
         f'on a red hot iron disc does it too. Hold the brake at a {I("brake_bench")} to turn it flat again.'),
    image('hot_brakes', 'With the wheel off, it\'s easy to see.'),
    text(f'At the wheel, press {K("brakes")} to see all four discs and the $(l)balance$(): how much of the stopping is done at the front.$(br2)A car leans on its front wheels when it stops, so those should do most. '
         '$(li)Too much, and they $(l)lock$(): it won\'t turn$(li)Too little, and the back ones do: its $(l)tail comes round$()'),
    image('brake_panel', 'Too much at the back, and much too hot.'),
    text(f'Bigger brakes at one end shift the balance. To set it exactly, fit one of these, hold {K("brakes")} and scroll till it\'s in the green:$(li){I("bias_valve")}: only standing still$(li){I("bias_knob")}: as you drive'
         f'$(li){I("bias_pedals")}: further, as you drive$(li){I("bias_antilock")}: a little, but no wheel ever locks'),
], sort=2)

entry('custom', 'own_dashboard', 'Your Own Dashboard', 'reikocars:dash_bench', [
    text(f'At a {I("dash_bench")} you lay out a dashboard yourself, down to the last switch. Start from one of eleven there are, or from what you\'re holding.$(br)$(li)$(l)Shape:$() pull its edges up and down$(li)$(l)Parts:$() '
         'put things on and drag them where you want them$(li)$(l)Look:$() covers, colors and a name$(li)$(l)Try It:$() step on the gas and watch the needles'),
    craft('dash_bench'),
    image('dash_bench', 'Try it before you make it.'),
    text('$(li)$(l)Gauges$(): round, fan, bars or digits, for 14 different things$(li)$(l)Warning lights$() for 14 more$(li)$(l)Switches$() for the horn, wipers, doors, cruise control and more. $(l)Wired$() ones work '
         + L('custom/wiring', 'circuits') + ', like a switch panel$(li)$(l)Vents$() share out the heat: have some on both sides$(li)A $(l)Screen$() is ' + L('custom/dash_screen', 'a dash screen')
         + ', built in$(li)A $(l)Glovebox$() holds nine stacks'),
    image('dash_wires', 'Which one is it?'),
    text('$(l)Making it:$()$(li)$(l)Saw$() it out: hold the button down and follow the ring along the line$(li)$(l)Wire$() it: drag every plug to the socket with the same color, stripe and pins. The wrong one sparks$(br2)'
         'A steady hand makes a better one, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you. $(l)Copy$() and $(l)Paste$() share designs.'),
    image('dash_seat', 'Everything where you want it.'),
    text(f'It goes in any custom car, where another dashboard would. Its gauges show what the car\'s really doing.$(br2)From a front seat, look at a switch, a vent or the glovebox and click {USE}.$(br2)With no vents, the heater '
         'hardly clears the windshield. $(l)Body Paint$() takes the color you paint the part.'),
], sort=2)

entry('custom', 'own_grips', 'Wheels and Shift Knobs', 'reikocars:carving_bench', [
    text(f'At a {I("carving_bench")} you make a steering wheel or a shifter of your own. Start from one of twenty, then $(l)drag the dots$() to change its shape. Click on a wheel to put in $(l)spokes$() or take them out.$(br2)'
         'Carve it from wood, metal, carbon fiber, resin, bone or stone, and put what you like in the middle.'),
    craft('carving_bench'),
    image('own_grips', 'Drag it round to see it from behind.'),
    text('On the $(l)Wrap$() page, click a part to cover it: in leather, suede, snakeskin, fur and more, with a seam in any color.$(br2)$(l)Making it:$()$(li)$(l)Carve:$() down to the green line, a little at a time$(li)$(l)Oil$() what stays bare'
         '$(li)$(l)Wrap:$() go round the ring at a steady pace$(li)$(l)Sew:$() start in the ringed hole, hold, and let go in the green'),
    image('grip_wrap', 'Faster pulls harder.'),
    text('$(l)Steering:$() small wheels turn a car quicker. Trucks and buses want a big one. It helps if it grips well: suede is best, fur the worst.$(br2)$(l)Shifting:$() short levers and $(l)paddles$() are quicker. A $(l)heavy knob$() '
         'makes a worn gearbox grind less.$(br2)A steady hand makes a better one, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you.'),
    image('grip_seat', 'The buttons work.'),
    text(f'They go where any other would, in custom cars. Karts, buggies and tractors only take the wheel.$(br2)From the driver\'s seat, look at the $(l)middle$() of the wheel and click {USE} to honk. Its $(l)buttons$() do what you picked: '
         'signals, wipers, radio, cruise control and more.$(br2)$(l)Copy$() and $(l)Paste$() share designs.'),
], sort=2)

entry('custom', 'own_seats', 'Seats by Hand', 'reikocars:seat_bench', [
    text(f'At a {I("seat_bench")} you make seats of your own: $(l)buckets$(), or a $(l)bench$() all the way across. Start from one of thirteen, and $(l)drag the dots$() to change its shape.$(br2)Weld the frame from steel, aluminum, copper or '
         'brass, or glue it from wood, bamboo or carbon fiber. Pick what goes behind you, what it stands on, and the foam.'),
    craft('seat_bench'),
    image('own_seats', 'Drag it round to see all of it.'),
    text('On the $(l)Cover$() page, pick a fabric, a pattern, three colors and piping. Or carry a roll from a ' + L('custom/interiors', 'Sewing Machine') + ' and click $(l)Use My Roll$(): the seats take that, and no leather or wool.$(br2)'
         '$(l)Extras:$() holes, a harness, and a badge or up to four letters.'),
    image('seat_weld', 'Watch the bars under it.'),
    text('$(l)Making them:$()$(li)$(l)Weld$() each joint: hold, and move along the seam till every bar is green$(li)$(l)Carve$() the foam: follow the line. Soft foam wanders$(li)$(l)Cover$() them: hold a clip, pull it away, and let go in the '
         'green. Do opposite sides in turn, or it sits crooked'),
    image('seat_cover', 'Pull too hard, and it tears.'),
    text('$(l)Deep sides$(), firm foam and suede hold you in place, so the car turns quicker. $(l)Soft, thick$() seats are comfortable, and quicker off the road. A $(l)harness$() is as good as any racing belt.$(br2)A steady hand makes '
         'better ones, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you.'),
    image('seat_love', 'Love Seat, from the creative menu.'),
    text('They go where any other seats would, in custom cars, trucks and buses. A bench leaves a gap for a shifter on the floor.$(br2)Karts, buggies, motorcycles and tractors keep their own.$(br2)$(l)Copy$() and $(l)Paste$() share designs.'),
], sort=2)

entry('custom', 'own_cages', 'Roll Cages by Hand', 'reikocars:cage_bench', [
    text(f'At a {I("cage_bench")} you draw a roll cage right inside the cabin it\'s for, and make it. Park a custom car next to the bench, and it\'s measured for that one. Start from one of twelve, or from what you\'re holding.$(br2)The gray '
         'shapes are people. Bars can\'t go through them, or through the wheel.'),
    craft('cage_bench'),
    image('own_cages', 'Red bars bend first.'),
    text('$(li)$(l)Move:$() drag a joint, or pull a bend into the middle of a bar$(li)$(l)Bar:$() drag from one place to another to weld in a brace$(li)$(l)Erase:$() click what should go$(br2)Click a bar to pick it. It can be a thick '
         '$(l)main bar$() or a thin $(l)brace$(), on one side or both. Look from the side, the top or the front to put things just so.'),
    image('cage_rally', 'Rally Cage, from the side.'),
    text('$(l)Four bars$() show how much it keeps off in a crash: from ahead, the side, behind, and when the car rolls. Point at one to see which bars do the work.$(br)$(li)Bars across the $(l)doors$() for the sides$(li)Braces down to the back '
         'for behind$(li)Hoops and a cross for the roof'),
    text('$(l)Steel$() is cheap and heavy. $(l)Chromoly$() is twice as strong, so thinner bars will do. $(l)Alloy$() weighs a third as much, but wants thick bars.$(br2)On the $(l)Finish$() page, paint it or chrome it. $(l)Padding$() is kinder to '
         'heads, and $(l)nets$() keep arms in when something hits the side.'),
    image('cage_bend', 'It springs back a little.'),
    text('$(l)Making it:$()$(li)$(l)Bend:$() click with the mark over the die, then pump up to the green line. Go a little past it: tubes spring back$(li)$(l)Notch:$() tip the saw to the green line, click, then hold and let up to keep it from '
         'grabbing$(li)$(l)Weld:$() hold on a joint till its ring is full'),
    image('cage_weld', 'Keep the dot in the middle.'),
    text('Every weld $(l)pulls the cage$() to its own side. Do one across from it next, or it all comes out crooked.$(br2)A steady hand makes a better one, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop')
         + ' lets you. The better it\'s made, the more it keeps off.'),
    image('cage_gilded', 'Gilded Cage, from the creative menu.'),
    text('It goes in custom cars, trucks and buses, where any roll cage does. In a cabin it wasn\'t bent for it\'s a little weaker, as it has to be cut to fit.$(br2)Good roof bars also stand up to $(l)monster trucks$().$(br2)$(l)Copy$() and '
         '$(l)Paste$() share designs.'),
], sort=2)

entry('custom', 'own_speaker_box', 'Your Own Speaker Box', 'reikocars:speaker_bench', [
    text(f'At a {I("speaker_bench")} you draw a subwoofer box that fits your trunk, and build it. Start from one of ten, or from what you\'re holding.$(br)$(li)$(l)Shape:$() size and wood$(li)$(l)Cones:$() one to eight speakers'
         '$(li)$(l)Tune:$() what the air does$(li)$(l)Looks:$() carpet, lights'),
    craft('speaker_bench'),
    image('own_box', 'Drag anything on the front.'),
    text('The $(l)Trunk$() tab cuts a trunk open, from the side and from behind. Cars parked near the bench come first. Drag the box\'s corners, or press $(l)Fit It$() for the biggest one that goes in.$(br2)The blue block is where an '
         '$(l)amplifier$() goes. Give it one that\'s as strong as the watts the box takes.'),
    image('own_box_trunk', 'Every last inch.'),
    text('$(li)$(l)Sealed:$() smooth and tight. More air plays lower$(li)$(l)Ported:$() louder, most of all at the port\'s own note. A longer port sings lower$(li)$(l)Bandpass:$() very loud, for a few notes$(br2)On the $(l)Sound$() tab, drag '
         'the blue line to tune a port, and press $(l)Hear It$().'),
    image('own_box_curve', 'High is loud. Left is low.'),
    text('Music is mostly between 30 and 80 Hz. A $(l)port that\'s too small$() whistles. $(l)Thin, wide sides$() rattle: use braces, or thicker boards.$(br2)$(l)Building it:$()$(li)$(l)Cut$() along the line$(li)$(l)Glue$() all the way around'
         '$(li)$(l)Screw$() it shut: let go when it\'s flush'),
    image('own_box_tune', 'You can\'t put any back.'),
    text('$(li)$(l)Tune$() the port: trim a little, then stop and listen until the needle\'s in the green$(li)A sealed box: look for $(l)leaks$() with the smoke, and click where it blows away$(br2)A steady hand makes a better one, as far as your rank in '
         + L('custom/machine_shop', 'the Machine Shop') + ' lets you. A bad one\'s quieter, and rattles.'),
    image('own_box_show', 'Parlor Music, showing off.'),
    text('It goes in a custom car\'s trunk, like any subwoofer. The radio plays through it, so you hear what you built. Press $(l)SHOW$() to bring it up out of the trunk: see ' + L('custom/sound_systems', 'Sound Systems')
         + '.$(br2)$(l)Copy$() and $(l)Paste$() share designs.'),
], sort=2)

entry('custom', 'own_body_kit', 'Your Own Body Kit', 'reikocars:body_kit_bench', [
    text(f'At a {I("body_kit_bench")} you draw $(l)grilles, front bumpers, rear bumpers$() and $(l)spoilers$() of your own. Start from one of the 30 there are, or from what you\'re holding.$(br)$(li)$(l)Shape:$() drag its corners or '
         'edges$(li)$(l)Above:$() how far it comes out$(li)$(l)Parts:$() put things on it$(li)$(l)Look:$() metals, colors, a name$(li)$(l)On a Car:$() see it on before you make it'),
    craft('body_kit_bench'),
    image('kit_draw', 'Both sides stay the same.'),
    text('$(l)Grilles:$() pick a pattern, or drag across the opening to lay every bar yourself. The more open it is, the better the engine cools, and the more air it drags.$(br2)$(l)Bumpers:$() bent from sheet metal or welded from '
         'tubes. Cut openings in them, and add lamps, guards, hooks, a hoop, a step, or a $(l)tow ball$() that trailers go on. The lamps are for looks.'),
    image('kit_smile', 'All Smiles, from the creative menu.'),
    text('$(l)What it does:$()$(li)Thick, heavy metal and hoops take harder hits, and weigh more$(li)Openings in front cool the engine$(li)A $(l)splitter$(), a $(l)diffuser$() and a $(l)wing$() press the car down: more grip in fast corners, '
         'for a little drag$(li)Low ones catch on rough ground$(li)A wing past 16 degrees $(l)stalls$(): all drag, no grip'),
    image('kit_rivet', 'Let go when the rings meet.'),
    text('$(l)Making it:$()$(li)$(l)Cut$() it out: hold the button down and follow the ring along the line$(li)$(l)Rivet$() it: hold the button on each rivet, and let go when the rings meet$(br2)A steady hand makes a better one, as far as your rank in '
         + L('custom/machine_shop', 'the Machine Shop') + ' lets you. $(l)Copy Code$() and $(l)Paste Code$() share designs.'),
    image('kit_ball', 'With a tow ball, and room for a license plate.'),
    text('They go on any custom car, truck or bus, where another grille, bumper or spoiler would, and come out the right size for it. $(l)Body Paint$() takes the color you paint the part. Dents, rust and '
         + L('care/bodywork', 'the body shop') + ' work on them as on any other.$(br2)A bumper without a $(l)License Plate$() on it shows no plate at that end.'),
], sort=2)

entry('custom', 'mechanical', 'Under the Hood', 'reikocars:engine_v8', [
    text('$(l)Engine:$() 17 to choose from, in five sizes, or ' + L('custom/engines', 'build your own') + '. It has to fit the frame\'s '
         'engine bay. A diesel burns diesel and needs no ignition.$(li)Good ' + L('custom/fuel_systems', 'intakes') + ', $(l)ignitions$() and $(l)exhausts$() add a little power. An engine will run without an '
         'exhaust, loudly.$(li)A $(l)turbo$() or a $(l)supercharger$() adds a lot, and a lot of heat. You can build ' + L('custom/turbos', 'a turbo') + ' or ' + L('custom/superchargers', 'a supercharger') + ' too.'),
    text('$(l)Getting it to the road:$() the $(l)fuel pump$() and the $(l)transmission$() only pass on so many horsepower, so a big '
         'engine needs good ones. The panel says if one\'s holding it back.$(li)$(l)Front$(), $(l)rear$() or $(l)all-wheel drive$(): '
         'front is light and good in snow, rear gets away harder, and all four pull hardest but weigh the most.'),
    text('$(l)Heat:$() a powerful engine needs a big $(l)radiator$(), or ' + L('custom/cooling', 'your own') + '. If the gauge on the dashboard turns red, ease off: past boiling, '
         'the engine wears out fast. The desert makes it worse: see ' + L('custom/climate', 'Heat and Cold') + '.$(br2)$(l)Battery:$() it runs the engine\'s electrics, and the $(l)alternator$() charges it. If '
         'it goes flat, rub $(item)Redstone Dust$() on the car.'),
    text(f'$(l)Nitrous:$() hold {K("nitrous")} for a hard shove, for a few seconds a bottle. It heats the engine and wears it. Fill the '
         'bottle back up with $(item)Blaze Powder$(). Or ' + L('custom/nitrous', 'build your own') + '.$(br2)$(l)Electric:$() fit a motor, a $(l)battery pack$() where the fuel tank '
         'goes, and a single-speed drive. Or have ' + L('custom/hybrids', 'both') + '. More in ' + L('custom/electric', 'Packs and Motors') + '.'),
    image('custom_nitrous', 'On the nitrous, with the gauges for heat, battery and the bottle.'),
    text('$(l)Front and back$() are set up separately: springs, brakes, rims and tires can all be different. Soft springs and mud '
         'tires go further off the road; stiff ones and slicks turn sharper on it.$(br2)Everything has a $(l)weight$(), and a '
         'light car is quicker, stops sooner and burns less.'),
], sort=3)

entry('custom', 'engines', 'Building an Engine', 'reikocars:engine_stand', [
    text(f'An engine from the bench comes in one piece, and it\'s fine. One you build yourself, on an {I("engine_stand")}, can be a lot '
         'more: 14 $(l)blocks$(), and about 50 parts to go in them.$(br2)Make a block and the parts at the '
         + L('custom/parts_bench', 'Parts Bench') + ', on the engine page, or ' + L('custom/cast_block', 'cast a block yourself') + '. ' + L('custom/bike_engines', 'Motorcycle engines') + ' go together here too.'),
    craft('engine_stand'),
    text(f'$(li)Click {USE} on the stand with a block to put it on.$(li)Hold a part and look at the engine: it goes in where the green ghost '
         f'is, as on a car. Do its bolts up with a {I("car_wrench")}.$(li)With an empty hand, {USE} rolls the engine over. Sneak as well to take '
         'it off.$(li)When it says $(l)Ready to go in a car$(), carry it to one.'),
    image('engine_build', 'A forged crank, finger-tight.'),
    text('$(l)In this order:$() the $(l)crankshaft$(), the $(l)rods$(), the $(l)pistons$(), the $(l)gaskets$(), the $(l)heads$(), the '
         '$(l)camshaft$() and the $(l)valvetrain$(). The $(l)timing set$() goes on the front, the $(l)flywheel$() on the back, the '
         '$(l)oil pan$() underneath and the $(l)valve covers$() on top.$(br2)Something in the way? The panel says what.'),
    image('engine_stages', 'From a bare block to a whole V8.'),
    text('$(l)More air:$() better heads make more power. A race cam moves it all up high: nothing at a stoplight, everything at the '
         'redline. A towing cam does the reverse, and an economy cam saves fuel.$(br2)$(l)More revs:$() stiffer valve springs, '
         'lighter rods and a lighter crank let it spin faster. You need both for a race cam to be worth it.'),
    text('$(l)More squeeze:$() pistons with domed tops make more of every drop, but $(l)knock$() with ' + L('custom/turbos', 'a turbo') + '.$(br2)$(l)Strength:$() an '
         'engine is as strong as the weakest of its crank, rods, pistons and gaskets. Its panel says how much boost it\'s good for. '
         'Forged parts take a lot. A stroker crank makes any block bigger.'),
    text('$(l)Too much$() and something lets go, with a bang. In an engine you built, only the weakest part is scrap: take the engine to '
         'the stand and put in a better one. An engine in one piece is finished until it\'s repaired.$(br2)You can open up a one-piece '
         f'engine on the stand too. What\'s in a rusty one is rusty: use a {I("wire_brush")}.'),
], sort=4)

entry('custom', 'gearboxes', 'Building a Gearbox', 'reikocars:gearcase_6', [
    text(f'A gearbox, a driveline and an axle can be built by hand too, on an {I("engine_stand")}, like ' + L('custom/engines', 'an engine') + '. Then the $(l)gears are yours$() to choose.'
         '$(br2)Their cases, and all that goes in them, are on the Gearbox page of the ' + L('custom/parts_bench', 'Parts Bench') + '. The ones that come in one piece still work, and never break.'),
    image('gearbox_stages', 'From an empty case to a five-speed.'),
    text('$(l)A gearbox:$() the $(l)bearings$(), the $(l)shafts$(), a $(l)pair of gears$() for each speed, the $(l)synchros$() and the $(l)cover$(). On the front go the '
         '$(l)clutch disc$() and its $(l)pressure plate$().$(br2)It can do without some of its gears. It skips those.'),
    text('$(l)A driveline:$() a $(l)driveshaft$() and its $(l)joints$(), and a $(l)transfer case$() for one that turns all four wheels.$(br2)$(l)An axle:$() the $(l)carrier$(), which is '
         'the differential, the $(l)ring and pinion$(), the $(l)axle shafts$() and the $(l)cover$().'),
    image('axle_build', 'An axle, with its cover still off.'),
    craft('gear_cutter'),
    text(f'$(l)Your own ratios:$() hold a pair of gears, or a ring and pinion, and click {USE} on a {I("gear_cutter")}. Choose how many teeth. Each cut takes an iron ingot.$(br2)Gears you '
         'don\'t cut are whatever the case comes with. They\'re fine.'),
    image('gear_cutting', 'Twenty teeth turn forty.'),
    text('$(l)A higher number$() pulls harder and runs out sooner. $(l)A lower one$() goes faster.$(br2)Each gear should start where the last one runs out. Too far apart, and the revs drop '
         'off the engine\'s power. Too close, and you\'re always shifting.$(br2)The ring and pinion changes $(l)all$() of them at once.'),
    text('$(l)How strong:$() every part is good for so many horsepower, and low gears twist harder. Ask too much and a gear $(l)strips$(), or a driveshaft snaps. A stripped gear is just '
         'gone. With anything else broken, the car stays put until you\'ve changed it.'),
    text('$(l)The clutch$() slips if the engine\'s too much for it, and wears as it does. Dropping it with the revs up is quick, and hard on everything behind it.$(br2)$(l)Synchros$() '
         'wear when you grind them. $(l)Dog rings$() don\'t mind, and need no clutch, but they clank. See ' + L('custom/shifting', 'Shifting for Yourself') + '.'),
], sort=4)

entry('custom', 'turbos', 'Turbos by Hand', 'reikocars:turbocore_single', [
    text(f'A turbo from the bench comes in one piece, and works as it always has. Build your own on an {I("engine_stand")}, and it\'s $(l)as big as you like$(): small ones wake up early, '
         'big ones feed more power at the top.$(br2)All that goes in one is on the Turbos page of the ' + L('custom/parts_bench', 'Parts Bench') + '. Put a $(l)turbo core$() on the stand to start.'),
    image('turbo_stages', 'From a bare core to a whole turbo.'),
    text('$(l)In this order:$() the $(l)bearings$(), the $(l)turbine wheel$() and its $(l)housing$(), the $(l)compressor wheel$() and its $(l)cover$(), and the $(l)wastegate$().$(br2)The exhaust '
         'spins the turbine. That turns the compressor, on the other end, and it squeezes air into the engine.$(br2)What goes in one of the $(l)twins$() goes in the other as well.'),
    text('$(l)In the car$() it goes on like any turbo, and then wants:$(li)$(l)Charge pipes$(), to get to the engine. No pipes, no boost.$(li)An $(l)intercooler$(), if you like. Squeezed air is '
         'hot. Cooled down, it makes more power and knocks less.$(li)A $(l)blow-off valve$(), for when you lift.$(br2)A one-piece turbo can have them too.'),
    image('turbo_hood', 'It gets busy in there.'),
    craft('turbo_bench'),
    text(f'$(l)Your own sizes:$() hold a wheel, charge pipes or an intercooler, and click {USE} on a {I("turbo_bench")}. Slide it to the size you want and it says what that\'s good for.$(br2)'
         'It takes an ingot each time: iron, or copper for an intercooler. A core only takes wheels of some sizes.'),
    image('turbo_cutting', 'Smaller to the left, bigger to the right.'),
    text('$(l)Balance$() a wheel once it\'s cut. The heavy side rolls to the bottom: click there to grind a bit off, or right-click for less. Take off too much and the other side\'s the heavy one.$(br2)A '
         'wheel that\'s $(l)dead true$() spins up sooner and stands more speed. One nobody\'s balanced does neither.'),
    image('turbo_balance', 'A gram and a quarter out.'),
], sort=4)

entry('custom', 'choosing_a_turbo', 'Choosing a Turbo', 'reikocars:turbo_bench', [
    text('$(l)How big?$() Start with the $(l)compressor$(): the bench says how much power it has air for. Then a $(l)turbine$() of about the same size.$(br2)Roughly:$(li)45 mm: a small four, 300 hp'
         '$(li)Two of 57 mm: a V8, 850 hp$(li)84 mm: a six, 1,050 hp$(li)99 mm: a big rig'),
    text('$(l)Lag:$() until there\'s enough exhaust, nothing much happens. Then it all happens. The bigger the wheels, the higher up the revs that is, and the longer it takes when you put your foot '
         'down.$(br2)Light wheels, ball bearings and a wheel that\'s balanced all help. So does a gear lower.'),
    text('$(l)The turbine housing$() is how wide a way the exhaust gets round the wheel. $(l)Tight$() wakes it up early and chokes the engine at the top. $(l)Open$() is the other way about. '
         '$(l)Twin-scroll$() does a bit of both, on four cylinders or more.'),
    image('turbo_dyno', 'Green is the boost.'),
    text('$(l)How much boost:$() the $(l)wastegate$() lets exhaust past once there\'s enough. Each has a range. Set it on ' + L('custom/dyno', 'the Dyno') + ', a pound at a time, or with '
         + L('custom/computers', 'a computer') + '.$(br2)More boost is more power, heat and knock. The engine has to be up to it: see ' + L('custom/engines', 'Building an Engine') + '.'),
    text('$(l)Pipes and intercoolers$() have to be filled with air before the engine gets any. Too big is slow. Too small, and the air can\'t get through.$(br2)The bench says how much power each size '
         'is good for. The car\'s panel says how long the turbo takes, and what\'s wrong with it if something is.'),
    text('$(l)Lift off$(), and that air has to go somewhere:$(li)$(l)No valve:$() back through the wheel, with a flutter. It slows down.$(li)$(l)Recirculating:$() quietly round again.$(li)$(l)Blow-off:$() '
         'out, with a hiss.$(li)$(l)Anti-lag:$() keeps it spinning, with bangs, flames and 35% more fuel.'),
    text(f'$(l)What goes wrong:$() too much boost for the pipes, and a $(l)hose pops off$(). Tighten them with a {I("car_wrench")}.$(br2)A small wheel asked for too much air spins too fast, and '
         '$(l)bursts$(). With no intercooler in the way, the engine eats the bits. The panel warns you. Fit a bigger one, or turn it down.'),
], sort=4)

entry('custom', 'superchargers', 'Superchargers', 'reikocars:blowercase_big', [
    text(f'A turbo waits for exhaust. A supercharger\'s turned by the engine itself, with a belt, so it\'s there $(l)as soon as you put your foot down$(). It takes some power to turn, too.$(br2)Build your own on an '
         f'{I("engine_stand")}. Start with a $(l)supercharger case$(), from the Superchargers page of the ' + L('custom/parts_bench', 'Parts Bench') + '.'),
    image('blower_stages', 'From a bare case to a whole supercharger.'),
    text('$(l)In this order:$() the $(l)bearings$(), the $(l)rotors$(), the $(l)timing gears$() that keep those from ever touching, the $(l)drive snout$() that turns them, the $(l)manifold$() underneath, and a '
         '$(l)bypass$() or a burst panel, if you like.$(br2)A $(l)centrifugal head$() is built like a turbo: it takes a compressor wheel and a cover instead of rotors.'),
    text('$(l)In the car$() it goes on like any supercharger, and then wants:$(li)A $(l)crank pulley$()$(li)A $(l)blower pulley$()$(li)A $(l)belt$() round the two$(br2)No belt, no boost. A centrifugal head wants $(l)charge pipes$() '
         'as well, and can have an intercooler.$(br2)The belt and pulleys come off before the engine does.'),
    image('blower_front', 'With the front of the car off, you can see what turns what.'),
    craft('blower_bench'),
    text(f'$(l)Cutting rotors:$() hold a pair and click {USE} on a {I("blower_bench")}. Choose how long they are, how many $(l)lobes$() they have, and how far they\'re $(l)twisted$(). It says how big an engine that\'s good for.'
         '$(br2)It takes an iron ingot each time. A case only takes rotors of some lengths.'),
    image('blower_fit', 'The needle says how much room there is, just there.'),
    text('$(l)Fitting them:$() fresh from the cutter, they\'re close, with high spots. $(l)Scroll$() to turn them and watch the needle. Where it\'s tight, $(l)click$() to grind a bit off, or right-click for less.'
         '$(br2)$(l)All round$() takes a little off everywhere. When it\'s even, press $(l)Done$(). There\'s no putting metal back, except by cutting them again.'),
    text('$(l)How close?$() Air slips back through the gap, most of all at low revs. But metal $(l)grows$() when it\'s hot, and more boost is more heat. If rotors have no room left, they rub, or $(l)seize$().$(br2)'
         'Around 5 thousandths of an inch is close, and 8 does for most. $(l)Coated$() rotors can touch and come to no harm.'),
], sort=4)

entry('custom', 'choosing_a_supercharger', 'Pulleys and Boost', 'reikocars:crankpulley_billet', [
    text('$(l)Which case?$()$(li)$(l)Compact$(): small engines, to 3 liters$(li)$(l)Big$(): V8s, and it stands up through the hood$(li)$(l)Twin-screw$(): cooler air, more power for the same boost$(li)$(l)Centrifugal$(): '
         'little at low revs, and more and more the faster the engine turns$(br2)Longer rotors move more air, and take more turning.'),
    text(f'$(l)Pulleys set the boost.$() Hold one and click {USE} on a {I("blower_bench")} to turn it to size.$(li)Bigger on the $(l)crankshaft$(): more boost$(li)Bigger on the $(l)supercharger$(): less$(br2)Six inches turning '
         'four is one and a half times engine speed. There\'s no dial for it, on the Dyno or anywhere else.'),
    image('blower_pulley', 'Eight inches on the crankshaft is a lot.'),
    text('$(l)The belt$() only carries so many horsepower, and a small pulley gives it less to hold on to.$(li)$(l)Ribbed$() belts squeal and $(l)slip$(). You lose boost, but nothing breaks right away.$(li)$(l)Toothed$() '
         'belts never slip. They $(l)snap$().$(br2)Gritted pulleys hold on better.'),
    image('blower_dyno', 'Green is the boost: nearly all of it, all the way.'),
    text('$(l)Lobes and twist:$() two lobes move the most air, and four the smoothest. A bit of twist helps. Too much, and the air gets straight through.$(br2)Screws are another matter: the more $(l)twist$(), the more boost '
         'they like.$(br2)The $(l)Dyno$() and the car\'s panel tell you how you did.'),
    text('$(l)What goes wrong:$()$(li)Too much for the $(l)snout$(), and its shaft shears off$(li)Too fast, and the $(l)bearings$() go$(li)Too close, and the $(l)rotors$() seize$(li)An engine that knocks can $(l)backfire$() '
         'up through it. A $(l)burst panel$() gives way instead of the rotors$(br2)The panel warns you about all of them.'),
    text('$(l)Heat:$() it squeezes air right on top of a hot engine. A $(l)cooled manifold$() has water in it, and the $(l)ice tank$() is better still. Cooler air makes more power, knocks less, and lets rotors run closer.$(br2)More boost '
         'wants a stronger engine: see ' + L('custom/engines', 'Building an Engine') + '.'),
], sort=4)

entry('custom', 'fuel_systems', 'Fuel Systems by Hand', 'reikocars:carb_four', [
    text(f'Intakes, fuel pumps and tanks from the bench come in one piece, and work as they always have. You can build all of it yourself, to $(l)suit your engine$().$(br2)The parts are on the Fuel Systems page of the '
         + L('custom/parts_bench', 'Parts Bench') + f'. Carburetors, injection and pumps go together on an {I("engine_stand")}.'),
    image('fuel_stages', 'Throats, jets, bowl, squirter, horns.'),
    text('$(l)A carburetor:$() a body, then the $(l)throats$(), the $(l)jets$(), the $(l)float bowl$(), the $(l)squirter$(), and an $(l)air cleaner$() or horns on top.$(br2)$(l)An injection:$() a body, the '
         '$(l)throttle$(), the $(l)injectors$(), a $(l)fuel rail$() and a $(l)regulator$(), and horns if you like.$(br2)$(l)A pump:$() a body, a $(l)drive$(), a $(l)rotor$() and a $(l)strainer$().'),
    image('fuel_hood', 'One throat for every cylinder.'),
    text('$(l)Which?$() Carburetors are cheap and loud, and they want jetting. Injection sips fuel and suits a turbo. $(l)Direct injection$() knocks least. Diesels only take a $(l)common rail$().$(br2)Tall ones need room: '
         'a hood with a hole in it, or none.$(br2)Fuel $(l)lines$() and $(l)tanks$() go straight on the car.'),
    craft('fuel_bench'),
    text(f'$(l)Your own sizes:$() hold throats, a throttle, a rotor, injectors, fuel lines or a tank, and click {USE} on a {I("fuel_bench")}. It says what each size is good for.$(br2)Most take an ingot. A tank takes more the '
         'bigger it is. A regulator only takes a turn of the screw.'),
    image('fuel_boring', 'Four of these feed 340 hp.'),
    text('$(l)Match$() injectors once they\'re drilled. Run them, and see how full the tubes get. Click a tube for a little more, right-click for less, and run them again.$(br2)Within 4% is well matched. Within 1.5%, '
         'they\'re $(l)dead even$(), and make a bit more power.'),
    image('fuel_matching', 'Not very even yet.'),
    text('$(l)Weld$() a tank up once it\'s cut. It goes under water, and bubbles come out wherever there\'s a hole. Click each one.$(br2)Leave one, and it $(l)leaks$() on the road.$(br2)Bigger holds more, as long as it fits. '
         '$(l)Baffles$() stop fuel sloshing about when the tank\'s low. A $(l)fuel cell$() is full of foam, and hardly needs any.'),
    image('fuel_welding', 'Two done, two to go.'),
], sort=4)

entry('custom', 'matching_fuel', 'Jets and Injectors', 'reikocars:jet_kit', [
    text('$(l)Throats:$() too small, and they choke the engine at the top. Too big, and the air dawdles through them: it\'s lazy low down, and stumbles when you stamp on the pedal.$(br2)The bench says how much power each size '
         'has air for. The car\'s panel says what\'s wrong, and from what revs.'),
    text('$(l)Long horns$() help low down and $(l)short ones$() at the top. $(l)Ring boosters$() pull fuel better when there isn\'t much air. $(l)Knife edges$() let more by.$(br2)A better $(l)squirter$() cures stumbling. A better '
         '$(l)float bowl$() doesn\'t run dry in a long hard corner.'),
    text('$(l)Jets$() decide how much fuel goes with the air, and every sort of engine wants its own. Read the $(l)spark plugs$():$(li)White or pale: too little. It runs hot, knocks and is weak.$(li)Tan: just right.'
         '$(li)Dark or sooty: too much. It\'s thirsty and weak.'),
    craft('jet_kit'),
    text(f'Open the hood and click {USE} on the car with a {I("jet_kit")}.$(li)The $(l)idle jet$() sees to low revs.$(li)The $(l)main jet$() sees to the middle, and to the top as well.$(li)The $(l)air jet$() trims the top. That '
         'one\'s the other way round: bigger is leaner.'),
    image('fuel_jets', 'More at the bottom, less air at the top.'),
    text('$(l)Injectors$() want to be big enough at full power and no bigger, or it idles badly. $(l)Multi-hole$() and $(l)piezo$() ones can be bigger and still idle well.$(br2)More $(l)pressure$() gets more out of them, if the '
         'pump and the lines can take it. With a turbo, get a regulator that $(l)follows the boost$().'),
    text('$(l)Pumps:$() a wide rotor moves more, and any pump moves less the harder it has to push. Mechanical ones only have enough push for carburetors.$(br2)$(l)Lines:$() 3/8 inch feeds 490 hp and 1/2 inch 880. Rubber holds '
         '4 bar, braided 26.$(br2)Whatever runs out first makes it run lean, and the panel says which.'),
    image('fuel_dyno', 'The bar on top is the plugs.'),
    text('On ' + L('custom/dyno', 'the Dyno') + ', the bar along the top is the color of the plugs, all the way up.$(br2)' + L('custom/computers', 'An engine computer') + ' does the mixture for injection. It has no say in what '
         'carburetors do.$(br2)Built intakes don\'t go on motorcycles, off-road toys or tractors.'),
], sort=4)

entry('custom', 'nitrous', 'Nitrous by Hand', 'reikocars:nosbottle_steel', [
    text(f'A Nitrous Kit comes in one piece, and works as it always has. Build your own, and you decide how much, and when.$(br2)The parts are on the Nitrous page of the ' + L('custom/parts_bench', 'Parts Bench')
         + f'. Bottles and stages go together on an {I("engine_stand")}.'),
    image('nitrous_bottles', 'One, two or three, side by side.'),
    text('$(l)A bottle:$() a $(l)siphon tube$(), then a $(l)valve$(), and a $(l)blanket$() or a $(l)heater$() if you like.$(br2)$(l)A stage:$() a nozzle or a plate, a $(l)nitrous solenoid$(), a $(l)fuel solenoid$(), and '
         '$(l)jets$() last. A dry nozzle has no fuel.'),
    image('nitrous_stages', 'Plate, fogger, direct port, dry.'),
    text('$(l)On the car:$() the bottles, a $(l)line$() forward, up to three stages on the intake, and a $(l)controller$() on the dashboard. A $(l)purge kit$() if you want clouds.$(br2)Your own bottles come empty. Rub '
         '$(item)Blaze Powder$() on the car: each one is 2.5 lb.'),
    craft('nitrous_bench'),
    text(f'$(l)Your own sizes:$() hold a bottle, jets, a line or a controller, and click {USE} on a {I("nitrous_bench")}.$(br2)Bottles can be as wide and as long as there\'s room for behind the seats. The bench says how long '
         'they last, and how much $(item)Blaze Powder$() fills them.'),
    image('nitrous_roll', 'Ten pounds, in one.'),
    text('$(l)Test$() a bottle once you\'ve rolled it. Hold the mouse on the pump and let go before the needle\'s in the green: it runs on a bit. Top it up if you stopped short.$(br2)Right on $(l)1,800 psi$(), and it holds '
         'a bit more of everything. Too far, and the test disc pops: start over.'),
    image('nitrous_pump', 'Let go about here.'),
], sort=4)

entry('custom', 'spraying', 'Jets and Purges', 'reikocars:purge_tower', [
    text(f'$(l)Foot down,$() {K("nitrous")} sprays. The lines are full of gas at first, so it bogs for a moment.$(br2)$(l)Foot off the gas,$() the same key $(l)purges$(), if there\'s a purge kit. Do it on the line, and then it hits at '
         'once.'),
    image('nitrous_purge', 'A Lit Cowl Purge, dyed blue.'),
    text(f'$(l)Jets:$() blue is nitrous, red is fuel. Too much fuel is wasted. $(4)Too little melts pistons.$()$(br2)Open the hood and click {USE} on the car with a {I("jet_kit")}. $(l)Match the fuel$() works out the red one. '
         'With carburetors, it\'s a lot bigger than with injection.'),
    image('nitrous_kit', 'Three stages, all mixed right.'),
    text('$(l)Controllers:$() a button sprays everything at once. A $(l)stage controller$() waits for the revs you set, and brings in one stage after another. A $(l)progressive$() one opens each of them gently, which is kinder to '
         'your tires.$(br2)From a standstill, it\'s mostly smoke. Spray once you\'re rolling.'),
    text('$(l)Warm bottles$() push harder. 32\u00b0C (90\u00b0F) is just right. Spraying chills them: a $(l)blanket$() helps, and a $(l)heater$() puts it right again.$(br2)Too hot, and the $(l)safety disc$() lets it all out. '
         'Nylon lines burst sooner than that.'),
    text('$(l)How much?$() Every engine takes only so much, and forged insides take a lot more. The car\'s panel says so before a piston does.$(br2)At low revs it can\'t take much at all: the puddle goes off with a '
         '$(l)bang$(). Give it a controller that waits.'),
    text('$(l)What holds it back:$() the panel says what\'s too small: the nozzle, a solenoid, the valve, the lines, or the fuel pump.$(br2)The clutch counts too. More than the gearbox carries, and it only slips.'),
    image('nitrous_dyno', 'Violet is with the nitrous on.'),
    text(L('custom/dyno', 'The Dyno') + ' draws what it makes with the nitrous on, stage by stage.$(br2)Nitrous of your own doesn\'t go on motorcycles, off-road toys or tractors.'),
], sort=4)

entry('custom', 'cooling', 'Cooling by Hand', 'reikocars:radcore_brass', [
    text(f'Radiators from the bench come in one piece, and work as they always have. You can build all of it yourself, to $(l)match your engine\'s heat$().$(br2)The parts are on the Cooling page of the '
         + L('custom/parts_bench', 'Parts Bench') + f'. Radiators and water pumps go together on an {I("engine_stand")}.'),
    image('cooling_stages', 'Core, fan, shroud, cap, bottle.'),
    text('$(l)A radiator:$() a core, then a $(l)fan$(), a $(l)shroud$() behind it, a $(l)cap$() and an $(l)overflow bottle$(). It works with only a core and a cap.$(br2)$(l)A water pump:$() a body, an $(l)impeller$() and a '
         '$(l)thermostat$().$(br2)$(l)Hoses$() and $(l)oil coolers$() go straight on the car, once the engine and the radiator are in.'),
    image('cooling_hood', 'Brass, copper, and a fan on a belt.'),
    craft('cooling_bench'),
    text(f'$(l)Your own sizes:$() hold a core, a fan, an impeller, hoses or an oil cooler, and click {USE} on a {I("cooling_bench")}.$(br2)With a car beside it, it draws $(l)how warm that will run$() from standing still to flat out: '
         'blue with what you\'re making, amber as it is now, red where it boils.'),
    image('cooling_core', 'Two rows, for 320 hp.'),
    text('$(l)Solder$() a core once it\'s cut. Hold the torch on a tube, and let go when its gauge is in the $(l)green$(). The tubes beside it warm up too, so don\'t go straight down the line.$(br2)Leave one that isn\'t tight, and it '
         '$(l)drips$(). Get all eight just right, and it holds a quarter more pressure.'),
    image('cooling_solder', 'Four done, four to go.'),
    text('Too much pressure $(l)bursts a hose$(), or a seam. The coolant ends up on the road, and the engine boils. Do the bolts on the hoses up again, or solder the core again, and '
         + L('custom/climate', 'fill it up') + '.$(br2)Built cooling doesn\'t go on motorcycles, off-road toys or tractors.'),
], sort=4)

entry('custom', 'matching_cooling', 'Fans, Pumps and Caps', 'reikocars:radfan_twin', [
    text('A core gets rid of so much heat, if there\'s enough $(l)air$() going through it and enough $(l)water$() going round.$(br2)Bigger is better. More $(l)rows$() and more $(l)fins$() help too, but they\'re harder to blow through, so '
         'they want a good fan or a lot of speed.'),
    text('$(l)At speed$() the wind does the work. $(l)In traffic$() there\'s only the fan. With none, it\'s light and costs no power, and it boils at the lights.$(br2)$(l)Shrouds$() let a fan pull through the whole core. A plastic one gets '
         'in the wind\'s way a bit, one with flaps doesn\'t, and ducts help at speed.'),
    image('cooling_panel', 'Point a wrench at any of it.'),
    text('$(l)Belt-driven:$() cheap, but takes more and more horsepower the faster the engine turns, and does little at idle.$(li)$(l)Clutch:$() the same, but lets go before that gets bad.$(li)$(l)Electric:$() takes none, only current. It fits any '
         'car, wherever its engine is.$(li)$(l)Twin:$() two, for a wide core.'),
    text('$(l)Impellers:$() a bigger one moves more at low revs, and makes $(l)froth$() sooner at high ones. A closed one can turn a lot faster.$(br2)$(l)Hoses:$() wider ones carry more heat, and hold less pressure.$(br2)Whatever carries '
         'least is the limit, and the panel says what that is.'),
    text('$(l)Caps:$() more pressure in, and it boils later: 112 degrees with the ordinary one, 122 with a two-bar cap. But the hoses and the seams have to hold it. Rubber hoses hold less than silicone, and braided ones or copper pipes '
         'the most.$(br2)A $(l)bottle$() catches what boils over and gives it back.'),
    text('$(l)Thermostats$() keep an engine from running too cold. A $(l)cool$() one makes it knock later and burn a bit more. A $(l)warm$() one burns less. A $(l)plate$() never shuts, so it takes longest to get warm.$(br2)$(l)Oil coolers$() take a '
         'share of the heat, and the oil lasts longer. They\'re all that cools an $(l)air-cooled$() engine, besides the wind.'),
    image('cooling_steam', 'No fan, and the lights are red.'),
], sort=4)

entry('custom', 'computers', 'Engine Computers', 'reikocars:tuning_laptop', [
    text('An $(l)engine computer$() runs a gas or a diesel engine by a $(l)map$() of your own: how much fuel, and when the spark comes, wherever the engine is.$(br2)Get it right and '
         'there\'s more power for nothing. Get it wrong and there\'s an engine all over the road.'),
    craft('tuning_laptop', 'plug_in_harness'),
    text('It goes on the firewall, over the passenger\'s feet. There are three:$(li)$(l)Piggyback$(): clips in, no wires. Small changes to fuel and spark.$(li)$(l)Standalone$(): boost, '
         'revs, a launch, and it hears knock.$(li)$(l)Race$(): all that, further, and it takes the spark back by itself when it knocks.'),
    text(f'$(l)Wiring:$() click {USE} on the car with a {I("tuning_laptop")}, or use it in the driver\'s seat. The diagram says which color each wire is and which pin it goes on. Drag it '
         f'there. Every kind of engine is different.$(br2)In a hurry? A {I("plug_in_harness")} does all ten.'),
    image('tuning_wires', 'Five done, and one of those is wrong.'),
    text('$(l)Start$() with $(l)Base Map$(), then $(l)Write to the Car$(). Nothing changes until it\'s written.$(br2)On the $(l)Fuel$() and $(l)Spark$() pages, revs go across and how hard '
         'it\'s working goes down. Drag over cells to pick them, then scroll, or press + and -. The green square is where the engine is now.'),
    image('tuning_spark', 'Red corners are where it knocked.'),
    text('$(l)Spark:$() earlier is stronger, up to a point. Too early and it $(l)knocks$(), like marbles in a can. Boost and low revs make it worse.$(br2)$(l)Fuel:$() more is cooler and '
         'safer. Much less, with boost, and a piston melts.$(br2)$(l)Boost$() and the $(l)rev limit$() go up too. The parts have to be up to it.'),
    text('Nobody can tell you what an engine wants. Change a little, and run it on ' + L('custom/dyno', 'the Dyno') + ': red along the bottom of the graph is knock.$(br2)When it does blow, the $(l)Log$() page has '
         'the last thing the computer saw. Fix the engine on a stand and try again.'),
    text(f'$(l)Launch control:$() set it on the Limits page. Shifting for yourself, stopped in first, hold the gas and the brake, and it holds the revs there. Let go of the brake.$(br2)$(l)Files:$() a laptop '
         'keeps eight tunes, to put in other cars. A map only suits the kind of engine it was made for.'),
], sort=4)

entry('custom', 'workshop', 'The Lift and the Hoist', 'reikocars:car_lift', [
    text(f'Two machines for a proper garage.$(br2)A {I("car_lift")} raises a car over your head, to work on what\'s under it. Bolts turn '
         f'$(l)twice as fast$() on a car that\'s up.$(br2)An {I("engine_hoist")} swings a whole engine out of a car in one go, or into one, with '
         'everything that\'s bolted to it.'),
    craft('car_lift', 'engine_hoist'),
    text(f'$(l)The lift:$() it needs clear, level ground: its posts are four blocks apart. Drive in between them, straight, and get out. Click '
         f'{USE} on a post: the arms swing in under the car, and up it goes. Click again to bring it down, or to stop it halfway.$(br2)A '
         '$(l)redstone signal$() raises it too.'),
    image('car_lift', 'Everything\'s easier from under here.'),
    text('It takes any car, pickup or van. Motorcycles, trailers, big trucks and construction machines are the wrong shape for it.$(br2)It won\'t '
         'come down on anybody, and won\'t go up into a ceiling.'),
    text(f'$(l)The hoist:$() click {USE} on its handle to take hold of it, and it rolls along in front of you; click again to let go. Park its '
         f'hook over the engine, with the hood off or open and the engine\'s $(l)bolts undone$().$(br2)Then sneak and click {USE}: down '
         'goes the hook, and out comes the engine. Do the same to set it in.'),
    image('engine_hoist', 'Out it comes, gearbox and all.'),
    text('Click with an engine in your hand to hang it on the hook. Sneak and click with no car there, and it\'s set down.$(br2)It works at an '
         + L('custom/engines', 'Engine Stand') + ' too: roll it up, and the engine goes on the stand or comes off it.'),
], sort=5)

entry('custom', 'restomods', 'Restomods', 'reikocars:muscle_car', [
    text('A $(l)restomod$() is an ordinary car with better things in it. Any ready-made car, pickup or van can have another '
         '$(l)engine$(), other $(l)suspension$() and other $(l)rims and tires$(), from the ' + L('custom/parts_bench', 'Parts Bench')
         + '.$(br2)What it had comes out as parts, for something else.'),
    image('restomod_mixes', 'It didn\'t leave the factory like that.'),
    text(f'$(l)The engine:$()$(li)Click {USE} on the hood with a {I("car_wrench")} to open it.$(li)Undo the engine\'s bolts, and lift it out with an '
         + L('custom/workshop', 'Engine Hoist') + '.$(li)Swing another in, and do it up.$(li)Give it an intake, an ignition and an alternator, if '
         'they didn\'t come with it.$(br2)The hood shuts by itself when you drive off.'),
    image('restomod_hood', 'Looking at the hood, wrench in hand.'),
    text('$(l)What fits:$() small cars take engines up to size 2, sedans, minivans and vans up to 3, and sports cars, muscle cars, pickups and '
         'off-roaders anything there is.$(br2)One that\'s too tall comes up $(l)through the hood$().$(br2)A diesel or an electric motor will '
         'do too. Then it takes that to run, and what was in the tank is gone.'),
    image('restomod_engine', 'A blown V8, where there was a four.'),
    text('$(l)Suspension and wheels:$() put the car up on a ' + L('custom/workshop', 'Car Lift') + ' first. A tire comes off by itself, and a rim takes '
         'its tire with it.$(br2)Lift it on mud tires to go anywhere, or lower it on slicks to go round corners. All four wheels can '
         'be different.'),
    image('restomod_wheel', 'A slick, about to go on.'),
    text('The rest of it stays what it was: a quick minivan is still a minivan. How much faster it goes depends on how much more power it '
         'has than it came with.$(br2)Kits from a ' + L('tuning/tuning', 'Tuning Bench') + ' only go on parts the car came with, and come off with '
         'them. Put its own parts back, and it\'s as it was.'),
], sort=5)

entry('custom', 'electric', 'Packs and Motors', 'reikocars:pack_skateboard', [
    text('An electric car takes a motor, a single-speed drive, and a $(l)battery pack$() where the tank goes. The sealed packs just work.$(br2)Or build one: fit a '
         '$(l)battery case$(), and fill it with $(l)modules$() by hand, one at a time. It won\'t run without a $(l)pack manager$(). It\'s all on the Electric page of the '
         + L('custom/parts_bench', 'Parts Bench') + '.'),
    image('electric_pack', 'One of each. That needs a smart manager.'),
    text('$(l)Modules:$()$(li)$(l)Lead-acid:$() cheap and very heavy$(li)$(l)Nickel:$() light$(li)$(l)Iron-phosphate:$() charges fast for its price$(li)$(l)Lithium:$() goes '
         'far$(li)$(l)Race:$() all the power there is, not for long$(li)$(l)Solid-state:$() the best at nearly everything$(br2)More of them go further, and give more '
         'horsepower. Or ' + L('custom/own_cells', 'make your own') + '.'),
    text('$(l)Managers:$() with a basic one, the worst module holds the rest back. A smart one lets you mix them. A race one gets a quarter more out of them.$(br2)$(l)Coolers:$() '
         'a pack that\'s kept cold charges up to two and a half times as fast.$(br2)If the pack\'s too weak for the motor, the panel says so.'),
    image('electric_motor', 'Copper, magnets and a tin of electronics.'),
    text('$(l)Motors$() can be built on an ' + L('custom/engines', 'Engine Stand') + ': a housing, windings, a rotor and an inverter, and cooling if you want it.$(br2)Hairpin windings '
         'make the most power, or you can ' + L('custom/own_motors', 'wind your own') + '. A carbon rotor spins faster. A carbide inverter goes further.$(br2)The ' + L('custom/dyno', 'Dyno') + ' can give it more $(l)current$(), '
         'as far as it\'ll stand.'),
], sort=5)

entry('custom', 'own_motors', 'Winding a Motor', 'reikocars:winding_bench', [
    text(f'At a {I("winding_bench")} you make the two halves of an electric motor yourself: the $(l)coils$(), which stand still, and the $(l)rotor$(), which spins inside them.$(br2)Start from a ready-made design or draw your own. '
         'The curve shows what a motor makes with it, next to one with stock parts.'),
    craft('winding_bench'),
    image('winding_screen', 'Flat wire, and hardly a gap.'),
    text('$(l)Coils:$()$(li)More $(l)turns$() pull harder low down. Fewer rev higher$(li)Fill the slots: more $(l)metal$() makes more power$(li)$(l)Flat$() wire packs tighter than round, but it\'s stiff$(li)$(l)Aluminum$() is light, and $(l)gold$() is '
         'easy to wind$(br2)$(l)Copy$() and $(l)Paste$() share designs.'),
    text(f'$(l)Wind them:$() hold {ATTACK} to turn the crank. The mouse sets how tight you hold the wire. Stay in the green, and let go at the yellow line.$(br2)Then $(l)bake$() the varnish: hold to burn, and keep the needle in the green.'),
    image('winding_wind', 'Neat and tight.'),
    text('$(l)Rotors:$()$(li)$(l)Strong$() magnets are what good motors have. $(l)Lodestone$() is stronger still$(li)$(l)Copper bars$() need no magnets$(li)$(l)Thicker$() ones pull more and spin slower$(li)A $(l)carbon$() sleeve lets it spin the fastest'),
    text('$(l)Set the magnets:$() they jump at the steel, so move the mouse up to hold them back, and let them down gently. Red and blue take turns. If one\'s wrong, $(l)turn it over$().$(br2)Both halves go in a motor housing on an '
         + L('custom/engines', 'Engine Stand') + ', and a steady hand makes better ones.'),
    image('winding_motor', 'Gold wire, in a big housing.'),
], sort=5)

entry('custom', 'own_cells', 'Cells of Your Own', 'reikocars:cell_bench', [
    text(f'At a {I("cell_bench")} you make $(l)battery modules$() of your own, for any battery case in ' + L('custom/electric', 'a car') + ' or on ' + L('custom/bike_electric', 'a motorcycle') + '.$(br2)You do one by hand, and '
         'as many as twelve come out just like it.'),
    craft('cell_bench'),
    image('cell_screen', 'The usual sort: good at everything.'),
    text('$(l)What\'s in them:$()$(li)$(l)Nickel$() does everything well$(li)$(l)Iron$() charges fast and costs little$(li)$(l)Lapis$() holds the most$(li)$(l)Blaze$() gives it all at once$(br2)On the other foil, $(l)graphite$() is plain, '
         '$(l)silicon$() holds more, and $(l)amethyst$() holds the most and is light.'),
    text('$(li)A thick $(l)coating$() goes far. A thin one gives more power and charges faster$(li)A $(l)gap$() between cells keeps them cool$(li)Thick $(l)straps$() let more power through$(br2)The bars show what it holds, gives and takes. '
         'The white line is a Lithium Module.'),
    image('cell_roll', 'Edge to edge.'),
    text(f'$(l)Roll:$() hold {ATTACK}, and move the mouse to keep the colored foil in the middle.$(br2)$(l)Fill:$() up to the yellow line. The foil drinks some, so wait, and top it up.$(br2)$(l)Weld:$() hold to heat the strap, and let go in the green.'),
    image('cell_weld', 'Let go when it\'s green.'),
], sort=5)

entry('custom', 'hybrids', 'Hybrids and Charging', 'reikocars:home_charger', [
    text('A $(l)hybrid$() has an engine, and an electric motor with a little pack of its own. It moves off without a sound, the engine helps when it\'s needed, and '
         f'stops at the lights.$(br2)Press {K("drive_mode")} for $(l)Auto$(), $(l)Electric$(), $(l)Sport$() or $(l)Charge$().$(br2)A $(l)starter-generator$() on the belt only helps '
         'the engine along.'),
    image('electric_gauges', 'What\'s going in and out, and the little pack.'),
    text(f'$(l)Lift off the gas$() and the motors slow the car and charge it. {K("regen_more")} and {K("regen_less")} set how hard, up to $(l)One Pedal$(), which stops it by '
         'itself.$(br2)A $(l)range extender$() is an engine that only makes electricity. It starts by itself when an electric car\'s pack is low. Fill it with gasoline.$(br2)A '
         '$(l)solar roof$() makes a little all day.'),
    craft('home_charger', 'fast_charger'),
    text(f'$(l)At home:$() put a charger on a wall near where you park. Click {USE} on it for the plug, then on the car. Click the charger to unplug it. Sneak and click for '
         'its screen.$(br2)It works with every electric car, and with hybrids that have a $(l)plug-in pack$() and a $(l)charge port$(). Better ports charge faster.'),
    image('electric_charger', 'The cable reaches six blocks.'),
    text('Power from BuildCraft $(l)engines$(), pipes and cables is free, and is used first. The rest comes off the grid, on its owner\'s bank account, at '
         '$(l)half price at night$().$(br2)It can wait for the night by itself, and stop at whatever you say.'),
    image('electric_screen', 'Its owner\'s side of it.'),
], sort=5)

entry('custom', 'dyno', 'The Dyno', 'reikocars:dyno', [
    text(f'A {I("dyno")} measures what a custom car really makes, and lets you tune it.$(br2)Lay {I("dyno_rollers")} side by side, wide enough '
         f'for the car, with the Dyno near them. Drive on until the wheels sit on the rollers, get out, and click {USE} on the Dyno. '
         '$(l)Run$() takes the engine from idle to its redline.'),
    craft('dyno', 'dyno_rollers'),
    image('dyno_car', 'Strapped down.'),
    text('The graph shows power in blue and torque in orange, all the way up the revs. Point at it to read it. After a change, the run '
         'before stays behind the new one.$(br2)Below are the top speed and what holds it back, how hard it pulls, and the '
         '$(l)weak link$(): a fuel pump or a gearbox that can\'t pass all that power on.'),
    image('dyno_graph', 'The same car, before and after.'),
    text('$(l)Gearing:$() short gears pull harder, long ones go faster.$(br)$(l)Boost:$() more air from a turbo or a supercharger.$(br)'
         '$(l)Timing:$() a little early is stronger. Too early knocks.$(br)$(l)Fuel mixture:$() rich is cool and safe, lean is cheap and hot.$(br)'
         '$(l)Height,$() front and rear: low grips the road, high clears the rough. It needs coilovers, air suspension or hydraulics.'),
    text('$(l)Muffler packing:$() how much is stuffed in a muffler that has any. Less is louder. $(l)Exhaust$() and $(l)Loudness$() say what comes out '
         'of the pipes: see ' + L('custom/exhaust_notes', 'Exhaust Notes') + '.'),
    text('Watch the bars. $(l)Pressure$() is how hard the engine\'s pushed, against what its weakest part can hold. $(l)Knock$() is the fuel '
         'going off too soon: it costs power and wears the engine out.$(br2)Past the mark is asking for it. The engine can blow on the '
         'dyno, or on the road.$(br2)Tuning stays with the parts, so it survives taking them off.'),
    text('Red along the bottom of the graph is where it knocked.$(br2)An engine with ' + L('custom/computers', 'a computer') + ' has its fuel, its spark and usually its boost set from a Tuning Laptop '
         'instead. An axle ' + L('custom/gearboxes', 'you built') + ' has whatever gears you cut for it.'),
    image('dyno_heights', 'Pumped up, as it came, and let down.'),
], sort=5)

entry('custom', 'springs', 'Springs and Shocks', 'reikocars:springs_sport', [
    text('Suspension from the bench comes in one piece, and it\'s fine. If you want a car to go round corners $(l)your$() way, put it together yourself: $(l)arms$() to hold the '
         'wheels, and a pair of $(l)springs$() and a pair of $(l)shocks$() at each end.$(br2)There are five kinds of arms. They\'re with the suspension at the '
         + L('custom/parts_bench', 'Parts Bench') + ', and the springs and shocks are beside them. Or ' + L('custom/own_springs', 'make your own') + '.'),
    image('setup_springs', 'Control arms, red springs, and the shocks inside them.'),
    text('$(l)Springs$() are soft or stiff. Stiff ones lean less in a corner and turn in sooner. Soft ones ride over rough ground.$(br2)$(l)Shocks$() have to suit them. Too weak for '
         'the springs and the car\'s weight, and it goes on bouncing. Too strong, and it skips. Some can be clicked softer or harder, on an '
         + L('custom/alignment', 'Alignment Rack') + '.'),
    image('setup_lean', 'Comfort Springs, in a corner.'),
    text('$(l)Sway bars$() keep a car from leaning, and whichever end is the stiffer lets go first.$(li)Stiffer in $(l)front$(), and it runs wide.$(li)Stiffer at the $(l)back$(), and the '
         'tail comes round.$(br2)There are bars for the front, for the back and for both, and Race and Blade Sway Bars can be shifted from one to the other.'),
    text(f'$(l)Steering:$()$(li)An {I("steering_ratio")} goes from calm to darting.$(li)A {I("steering_angle")} turns the front wheels much further, for long slides.$(li)'
         f'{I("steering_four_wheel")} turns the back ones too: the other way when you\'re parking, the same way when you\'re flying.$(br2)Springs, shocks and all go in '
         + L('custom/restomods', 'restomods') + ' as well.'),
], sort=5)

entry('custom', 'own_springs', 'Springs of Your Own', 'reikocars:spring_bench', [
    text(f'Red springs too stiff, and gray ones too soft? At a {I("spring_bench")} you $(l)wind$() your own, and $(l)fill$() shocks to go with them.$(br2)Pick a tab, and something to start from. Park the car close by, and the bench says '
         'how it\'ll sit on them. They fit wherever ' + L('custom/springs', 'bought ones') + ' do.'),
    craft('spring_bench', 'shock_spanner'),
    image('own_springs', 'The mark is where the car sits.'),
    text('$(l)Springs:$()$(li)Thicker $(l)wire$() is a lot stiffer$(li)$(l)Wider$() ones, and $(l)more turns$(), are softer$(li)$(l)Longer$() ones lift the car$(li)$(l)Progressive$() ones start soft and end stiff$(br2)Ask too much of the wire and it '
         'sags. Too many turns, and they touch before the wheel\'s all the way up. The graph shows that in $(l)red$().'),
    text('$(l)Shocks:$()$(li)More $(l)shims$(), or thicker $(l)oil$(), hold back harder. There\'s one stack for going in and one for coming out$(li)$(l)Gas$() keeps the oil from frothing up on rough ground$(li)$(l)Knobs$() let you change your mind '
         'later$(br2)The bench knows which car is parked there, and says what\'s too weak or too strong for it.'),
    text(f'$(l)Winding springs:$()$(li)$(l)Wind$() the wire while it glows. Hold {ATTACK}, and guide it along with the mark$(li)$(l)Harden$() it: click when the glow is in the green, and leave it in the oil till it stops bubbling$(li)$(l)Temper$() it: take '
         'it out when it\'s turned as blue as the box says'),
    image('own_springs_winding', 'Not too fast.'),
    text(f'$(l)Filling shocks:$()$(li)$(l)Fill$() both to the line$(li)$(l)Bleed$() them: move the rod all the way up and down, slowly, till there\'s no air left$(li)$(l)Gas$() them up, and let go in the green$(br2)A steady hand makes better ones, as far as your '
         'rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you.'),
    text('$(l)Sagging:$() big jumps with a heavy load ask more of thin wire than it can stand. It stays a bit shorter, or $(l)snaps$(). Take the springs back to the bench, and $(l)Harden Again$() puts them right.$(br2)$(l)Copy$() and $(l)Paste$() share '
         'designs with friends, as codes.'),
    image('own_springs_cars', 'Orange wire, and green shocks inside.'),
], sort=5)

entry('custom', 'more_axles', 'Six Wheels, or Eight', 'reikocars:xaxle_drive', [
    text(f'An $(l)extra axle$() goes on anywhere along a frame there\'s room. Hold it up to the car, and click {USE} where you want it. The body gets arches by itself. Then give it rims, tires and brakes. A car can have '
         f'two.$(br2)Easiest is the {I("multi_axle_frame")}: it\'s made for them.'),
    image('axle_fit', 'Two on, waiting for wheels.'),
    text('$(l)Too short?$() Most frames are. The panel says how many $(item)Body Sections$() to ' + L('custom/welding', 'weld in') + '. Or draw one longer on a ' + L('custom/own_frame', 'Frame Table') + '.$(br2)More axles carry, tow, '
         'grip and brake better, and sink less into mud. They\'re heavy, and those that don\'t steer drag a bit in corners.'),
    text(f'$(li){I("xaxle_tag")}: only carries$(li){I("xaxle_lift")}: {K("lift_axles")} picks it up$(li){I("xaxle_steer")}: follows round corners$(li){I("xaxle_drive")}: pushes$(li){I("xaxle_drive_steer")}: pushes and steers'
         f'$(li){I("xaxle_beam")}: for rough ground$(li){I("xaxle_portal")}: for rocks; steers$(li){I("xaxle_sport")}: for speed'),
    image(['axle_eight', 'axle_six'], 'Eight wheels, and six.'),
    text(f'A $(l)lift axle$() that\'s up saves fuel, and the car turns sharper. It carries nothing until you let it down again with {K("lift_axles")}.$(br2)Axles drive only with $(l)rear$() or $(l)four-wheel drive$().'),
], sort=5)

entry('custom', 'crab_steering', 'Walking Sideways', 'reikocars:steering_crab', [
    text(f'With the right steering, $(l)every$() wheel turns. At the wheel, {K("steer_mode")} changes how:$(li)$(l)Road$(): as usual$(li)$(l)Circle$(): the back wheels turn against the front ones, for tight turns$(li)$(l)Crab$(): '
         'all the same way. It goes off at an angle, still facing ahead'),
    image('crab_walk', 'Off to the left, facing ahead.'),
    text(f'$(li){I("steering_crab")}: turns the back wheels 22°$(li){I("steering_heavy_all")}: 30°, for anything long$(li){I("steering_corner")}: 32°, and two more ways:$(br2)$(l)Sideways$() slides straight into a parking space. '
         '$(l)Spin$() turns the car where it stands. Stop first, then steer left or right.'),
    image('park_sideways', 'No room to spare, and none needed.'),
    text(f'An ' + L('custom/more_axles', 'extra axle') + f' has to steer too, or be lifted, before a car can crab. A {I("xaxle_steer")} does Crab, but not Sideways or Spin.$(br2)If a way is skipped, the message says why. With a trailer on, there\'s no '
         'going sideways.'),
], sort=5)

entry('custom', 'alignment', 'Lining Up the Wheels', 'reikocars:alignment_rack', [
    text(f'An {I("alignment_rack")} sets which way each wheel points.$(li)Lay two {I("turn_plate")}s near it$(li)Park with the front wheels on them, and get out$(li)Click {USE} on the '
         'rack$(br2)A car up on a ' + L('custom/workshop', 'Car Lift') + ' next to it will do as well. Hold Shift to go five steps at a time.'),
    craft('alignment_rack', 'turn_plate'),
    image('alignment_rack', 'Front wheels on the plates.'),
    text('$(l)Camber$() is how far a wheel leans; negative is in at the top. A car leans in a corner, and a wheel set 2° or 3° in stands up straight just then, and holds on better. '
         'Too much, and it grips less and wears out its inside edge.$(br2)The stiffer the car, the less it wants.'),
    image('alignment_screen', 'The bars say what it all comes to.'),
    text('$(l)Toe$() is which way a wheel points. Toe-in runs straighter. Toe-out in front darts into corners; at the back, it wants to spin. Both wear tires.$(br2)$(l)Caster$() leans the '
         'steering back. More runs straighter and helps catch a slide, but turns in slower.'),
    image('camber', 'As far in as Camber Arms go, with the toe out.'),
    text('$(l)Balance$() is which end lets go first. Runs wide? Softer in front, stiffer behind. Tail-happy? The other way about, with a little toe-in at the back.$(br2)A crash, or a drop of '
         'over four blocks, $(l)knocks$() wheels out, and the car pulls to one side. $(l)Straighten$() puts them back as you had them.'),
    spot('tire_pyrometer', f'Drive hard round some corners, stop, get out and click {USE} on a tire. $(l)Hot inside:$() it leans in too much. $(l)Hot outside:$() not enough. The same at '
         'both, and it\'s right. A hot middle has too much air in it.'),
    image('tire_pyrometer', 'Reading a front tire.'),
    craft('tire_pyrometer'),
], sort=5)

entry('custom', 'shifting', 'Shifting for Yourself', 'reikocars:transmission_manual6', [
    text(f'A manual or sequential gearbox, on a car or a motorcycle, shifts itself, unless you\'d rather. At the wheel, {K("shifting")} goes round three ways:$(li)'
         '$(l)Automatic$()$(li)$(l)Stick$(): you shift. It won\'t let you go wrong.$(li)$(l)Stick and clutch$(): it\'s all up to you. Quickest, '
         f'in good hands.$(br2){K("shift_up")} shifts up and {K("shift_down")} down. Holding {K("clutch")} is the clutch.'),
    image('shifting', 'Second gear, and time for third.'),
    text(f'$(l)Setting off:$() hold {K("clutch")}, shift up into first, press the gas, and let go of the clutch as the revs come up. '
         'Too few revs and it bogs; too many and the tires spin.$(br2)$(l)On the move:$() the bar by the gear is the engine\'s revs. '
         'It pulls hardest near the red. Hold the clutch, shift, let go.'),
    text('$(l)Going wrong:$()$(li)No clutch, no gear: it grinds, and you\'re in neither. Shift again.$(li)Stopped in gear, it $(l)stalls$(). '
         'Hold the clutch and the gas to start it.$(li)Too low a gear, too fast, and the wheels spin the engine past its red: a '
         '$(l)money shift$(). It can break it.$(br2)A sequential box only needs the clutch to set off.'),
], sort=5)

entry('custom', 'hydraulics', 'Air and Hydraulics', 'reikocars:suspension_hydraulic', [
    text(f'$(item)Air Suspension$() and $(item)Hydraulics$() move while you drive. Hold {K("suspension")}, and the movement keys lean the car '
         f'in place of steering. The mouse wheel raises and lowers it, and {K("bounce")} drops it on the ground, or brings it back '
         'level.$(br2)Low turns sharper; high clears the rough. The pumps use the battery.'),
    image('hydraulics_lean', 'Leaning over to one side.'),
    text(f'$(l)Hydraulics$() are quick enough to $(l)hop$(). Press {K("bounce")}, and again just as it lands: each one in time goes higher. '
         f'With {K("suspension")} held and a direction, only that end or side hops.$(br2)Lean it all the way over to drive on three wheels. A car '
         'that\'s towing won\'t hop.'),
    image('hydraulics_hop', 'In time, that\'s about a block.'),
], sort=5)

entry('custom', 'hopping', 'Hopping Higher', 'reikocars:hop_stick', [
    text(f'A $(l)rack of pumps$() in the trunk throws a car on ' + L('custom/hydraulics', 'hydraulics') + f' up harder: the {I("pumps_double")} a '
         f'little, the {I("pumps_quad")} a lot, and the {I("pumps_show")} most of all. It needs hydraulics at one end or both.$(br2)Pumps drink the '
         'battery. A bigger one, and a better alternator, keep you hopping.'),
    text('A $(l)Hop Stick$() measures how high. Stand it beside the car, by the front wheels or the back. Its red slider goes up with the wheels, and '
         f'the board says how far, and who\'s done best.$(br2){USE} on it for the five best hops there. Sneak to wipe it clean.$(br2)A comparator reads it: '
         'one more for every 20 centimeters or so.'),
    craft('hop_stick'),
    image('hop_stick', 'Six feet and change.'),
    text(f'$(l)Show them off:$() pumps are made to be looked at. Park, open the radio with {K("radio")} and press $(l)SHOW$(), or put the trunk on a '
         + L('custom/wiring', 'switch') + '.$(br2)In a small trunk there\'s room for pumps or a subwoofer, not both. A Lowrider\'s takes the two.'),
], sort=5)

entry('custom', 'sound_systems', 'Sound Systems', 'reikocars:sub_twin', [
    text('A custom car\'s radio plays through what you fit:$(li)$(l)Speakers$() in the doors, for the music$(li)A $(l)subwoofer$() in the trunk, for the '
         'bass$(li)An $(l)amplifier$(), to drive them$(br2)Without an amp there\'s hardly any power, and an amp does no more than its speakers can take: '
         'match the $(l)watts$(). Its loudness is on the panel, in decibels.'),
    image('sound_glass', 'A Glass Show Box. Dye it, and light-up speakers, any color.'),
    text(f'{K("radio")} opens the radio. Under the volume is the $(l)bass$(), and the meter jumps with the music.$(br2)The louder it is, the further off it\'s '
         'heard, and bass goes furthest: up to 64 blocks. A big one shakes your view, and sets off the alarms of locked cars nearby.'),
    image('sound_radio', 'Volume in green, bass in blue.'),
    text('$(l)Show it off:$() park, and press $(l)SHOW$() on the radio. The trunk opens, the speakers come up and the cones pump to the music. It plays on '
         'after you get out. Drive off, or press it again, to pack up.'),
    image('sound_wall', 'The Speaker Wall. That\'s the whole trunk.'),
    text('$(l)Power:$() a big amp drinks the battery, most of all turned right up. A $(l)high-output alternator$() and a $(l)heavy-duty battery$() keep up with '
         'it. With the engine off it plays until there\'s just enough left to start.$(br2)Subwoofers take up room in the trunk: a small one none, a big one '
         'a row, the Speaker Wall nearly all of it. Or build ' + L('custom/own_speaker_box', 'your own') + ' to fit.'),
], sort=5)

entry('custom', 'exhaust_notes', 'Exhaust Notes', 'reikocars:muffler_chambered', [
    text('No two custom cars sound the same. The sound\'s made from what\'s in it:$(li)$(l)Cylinders:$() a V8 rumbles, a straight six sings, a rotary buzzes'
         '$(li)$(l)Camshaft:$() a race cam chops at idle$(li)$(l)Pipes:$() long and wide is deep, short is sharp$(li)$(l)Boost:$() a turbo whistles and '
         'hisses, a supercharger whines$(li)$(l)Muffler:$() the last word'),
    image('exhaust_side_pipes', 'Side pipes, with glasspacks.'),
    text('$(l)Mufflers$() go on last. Quiet ones hold the engine back a little, and loud ones let it breathe:$(li)$(l)Luxury Silencer:$() a whisper$(li)$(l)Stock, '
         'Turbo:$() for every day$(li)$(l)Chambered:$() that muscle car chop$(li)$(l)Glasspack, Carbon, Race:$() loud, with crackles$(li)$(l)Whistle '
         'Tip:$() screams$(li)$(l)Muffler Delete:$() everything'),
    text(f'The $(l)Valved Muffler$() is two in one: the {K("valve")} key opens and shuts it as you drive.$(br2)Standing still, hold the {K("rev")} key to $(l)rev$() the engine. '
         'Let go quickly from high up and a loud exhaust pops and bangs.$(br2)$(l)Zoomies$() are a short pipe for each cylinder, and nothing\'s louder. No '
         'muffler goes on those.'),
    image('exhaust_zoomies', 'Zoomies on a hot rod.'),
    text('Fitting it in: the muffler goes where the pipes end, so side pipes and stacks carry theirs in plain sight. The panel says what it all adds up to, '
         'such as $(l)loud, choppy V8$(), and how loud.$(br2)A ' + L('custom/dyno', 'Dyno') + ' shows it too, and has a dial for how tightly a muffler\'s '
         'packed. Loud pipes carry further.$(br2)Or ' + L('custom/own_muffler', 'build your own') + ', room by room.'),
], sort=5)

entry('custom', 'looks', 'Bodywork and Paint', 'reikocars:hood_scoop', [
    text('$(l)Outside:$() front ends, grilles, headlights, bumpers, hoods, fenders, windshields, doors, roofs, skirts, roll cages, '
         'backs, taillights, spoilers, mirrors and things for the roof. None of it is needed to drive.$(br2)Most add a little '
         'weight. Leaving them off costs a little speed to the wind. You can also ' + L('custom/own_body_kit', 'draw your own') + '.'),
    image('custom_lineup', 'Same bench, different ideas.'),
    text(f'$(l)Paint:$() every panel has a color of its own. Hold a dye and click {USE} on a part to paint that part; sneak and click '
         'to paint the whole car. For chrome, candy and the rest there\'s the ' + L('custom/paint_booth', 'Paint Booth') + '.$(br2)$(l)Inside:$() '
         'seats, a steering wheel, a dashboard and more: see ' + L('custom/interiors', 'Custom Interiors') + '. You can\'t get in until it has seats.'),
    image('custom_paint', 'One yellow door.'),
    text('$(l)Liveries:$() park it by a ' + L('tuning/tuning', 'Tuning Bench') + ' and open the $(l)Livery$() tab for stripes, flames, a '
         'second color and a race number. They\'re free.$(br2)Pick a row, a color for it, and a style with the arrows. The picture '
         'shows it on your car; $(l)Paint it on$() makes it so.'),
    image('custom_livery', 'Every hot rod needs some.'),
], sort=6)

entry('custom', 'interiors', 'Custom Interiors', 'reikocars:sewing_machine', [
    text(f'Sew your own $(l)upholstery$() at a {I("sewing_machine")}. Pick a fabric, a pattern and three colors: the main one, the middle of the '
         'seats, and the thread. It\'s shown on the nearest custom car\'s own seats, doors and dashboard.$(br2)A roll takes the wool or leather and the '
         'string you\'re carrying. Any color, and no dye.'),
    craft('sewing_machine'),
    image('interior_sewing', 'Drag the part to turn it.'),
    text(f'$(l)Putting it on:$() hold a roll, look at a seat, a door, the dashboard, the wheel or the roof, and click {USE}. Hold {K("key.sneak")} to do the '
         'whole inside at once. It takes one roll a part. Motorcycles\' saddles can be covered too.$(br2)A dye on a covered seat changes its main color. You can also ' + L('custom/own_seats', 'make the seats yourself') + '.'),
    image('interior_covers', 'Tan leather, and dice to go with it.'),
    text('$(l)Shifters$() move with the gears. A short throw changes gear a little quicker.$(br2)$(l)Gauges$() show what the car\'s really doing: revs, '
         'boost, oil, water, volts. A clock tells the time, and a compass the way.$(br2)$(l)Mirror hangers$() swing as you drive. They need a windshield '
         'with a mirror, so not a low one.'),
    image('interior_gauges', 'The Monster Tach.'),
    text('$(l)Roll cages$() take some of a crash, more the more tubes there are. Painting the whole car leaves the cage alone: hold a dye and click on the cage '
         'to give it a color of its own.'),
], sort=6)

entry('custom', 'paint_booth', 'The Paint Booth', 'reikocars:paint_booth', [
    text(f'A dye gives plain paint. A {I("paint_booth")} gives any color there is, in eight finishes, on $(l)every$() car, custom or not.'
         f'$(br2)Lay {I("booth_floor")} for the car to stand on, within 8 blocks of the Paint Booth, and put a roof over it. Park, get out, and '
         f'click {USE} on the Paint Booth.'),
    craft('paint_booth', 'booth_floor'),
    image('paint_booth', 'From nose to tail.'),
    text('$(li)$(l)High Gloss$(): a deep clear coat$(li)$(l)Matte$(): no shine at all$(li)$(l)Metallic$(): fine metal in it$(li)$(l)Metal '
         'Flake$(): big ones, that glitter$(li)$(l)Candy$(): color over silver$(li)$(l)Pearl$(): a sheen of a second color$(li)$(l)Chrome$(): '
         'a mirror, in any color$(li)$(l)Color-Shift$(): turns to another color as you walk by'),
    image('paint_finishes', 'In front: Color-Shift, Chrome and Candy.'),
    text('$(l)Mixing:$() pick a finish, then a color: from the square, a dye, or type its code. The car wears it on the screen before you pay.'
         '$(br2)Paint $(l)all$() of a custom car, its body, its wheels or its frame; or click on a part to do only that. Right-click a part to '
         'copy its paint.'),
    image('paint_screen', 'Teal that turns to purple.'),
    text('$(l)What it takes:$() for each pot, the nearest dye, a second color\'s if there is one, and for the finish: honeycomb '
         '(gloss), clay (matte), iron nuggets (metallic), glowstone dust (flake), sugar (candy), quartz (pearl), iron ingots (chrome) or amethyst '
         '(color-shift).$(br2)A car takes 3 or 4 pots, a motorcycle one, a few parts one.'),
    text(f'A {I("spray_gun")} paints by hand. Fill it at a Paint Booth, for one pot, then click {USE} on a custom car\'s part, or an engine '
         'on its stand. That\'s enough for 8 parts, or for one whole car that isn\'t custom.$(br2)Dyes still work on special paint: they '
         'change the color and keep the finish. Paint won\'t stick to rust.'),
    craft('spray_gun', 'booth_wall'),
    craft('booth_light'),
], sort=6)

entry('custom', 'plating', 'Plating and Engraving', 'reikocars:plating_tank', [
    text(f'Any metal part of a custom car can be $(l)buffed$(), $(l)plated$() and $(l)engraved$(), at three machines, before it goes on. You keep the parts on you all the '
         f'while, and do up to four at once.$(br2)$(l)First, buff it:$() at a {I("buffing_wheel")}, with a {I("polishing_compound")} for each part. Hold {ATTACK} and move '
         'from end to end. Stay in one place too long, and it burns.'),
    craft('buffing_wheel', 'polishing_compound'),
    image('buffing', 'The pink compound, and nearly there.'),
    text('Go over all of it twice: once to take the scratches out, and again till it $(l)shines$(). You can fit it like that, as bright bare metal, or carry on. The better '
         'it\'s buffed, the better whatever goes on it looks.$(br2)Rusty parts have to be sanded first. Junk, carbon fiber, leather and rubber won\'t do.'),
    craft('plating_tank', 'engravers_bench'),
    text('$(l)Plating:$() at the Plating Tank, pick $(l)chrome$(), black chrome, nickel, copper, brass, $(6)gold$() or rose gold; a mirror, satin or brushed; and another metal '
         f'for the $(l)edges$() if you like.$(br2)It goes from bath to bath. Hold {ATTACK} for current and keep the needle in the $(2)green$(), which wanders. When the coat\'s thick '
         'enough, $(l)lift it out$().'),
    image('plating_bath', 'Copper first, on its way to chrome.'),
    text('Too much current burns it, too little leaves it cloudy, and too long makes it rough. Poor plating looks $(l)hazy$() on the car.$(br2)Plating isn\'t paint: dyes and '
         'Spray Guns leave it be. $(l)Strip it$() in the tank, for nothing, to paint it again. It doesn\'t wear off, but a part that\'s left to $(4)rust$() loses it.'),
    text(f'$(l)Engraving:$() at the Engraver\'s Bench, start from one of 13 patterns or draw your own, square by square. Or write up to 16 letters. Put it all over, in a '
         f'band, or once, and fill the cuts with ink, gold, silver or colored enamel.$(br2)Then hold {ATTACK} to push the graver, and keep its point $(l)on the line$() with the mouse.'),
    image('engraving', 'Steady now.'),
    text('An engraved part can still be plated, and the other way round. $(l)Copy$() gives you a code for your engraving to give away, $(l)Paste$() takes somebody else\'s.'
         '$(br2)All of it adds to what a part\'s worth, gold the most.'),
    image('plated_car', 'Chrome, with gold edges and scrolls in ink.'),
], sort=6)

entry('custom', 'first_build', 'Your First Build', 'reikocars:car_wrench', [
    text('New to this? $(c:/firstbuild)Click here$(/c), or press $(l)First Build$() at a ' + L('custom/parts_bench', 'Parts Bench') + ', and pick one of four easy cars.$(br2)A panel then says what to do next, '
         'what it takes and why, from crafting the bench to the first drive.'),
    image('first_build', 'The engine goes there.'),
    text('The next part shows as a $(l)blue ghost$() where it goes, with an arrow over it. At the bench, $(l)Make these$() makes everything the step takes.$(br2)'
         'It goes by the car as it stands. Do things in another order, or put on other parts, and it keeps up. The screen you picked the car on puts the panel away.'),
    text('$(l)Any plan will do:$() press $(l)Build it$() on the ' + L('custom/planner', 'planner') + '\'s shopping list. It shows you engines, superchargers and carburetors going together on the '
         + L('custom/engines', 'Engine Stand') + ', says when to cut and weld the frame, and sends you to the right bench for what you make by hand.'),
], sort=-1, priority=True)

entry('custom', 'planner', 'The Build Planner', 'minecraft:spyglass', [
    text('Try any part on any car before you make it. $(c:/planner)Click here$(/c), or press $(l)Planner$() at a ' + L('custom/parts_bench', 'Parts Bench') + '.$(br2)Start from a finished car, a bare frame, an idea, '
         'a friend\'s code or the car next to you.'),
    image('planner', 'A turbo: more power, a little more weight, and a shorter range.'),
    text('Pick a place on the car, then point at a part: it\'s on the car, with what it changes in green or red. Click to keep it. A part brings along what it needs, takes off what\'s in its way, or says why it won\'t '
         'go.$(br2)$(l)Finish it$() fills in what the car still needs to drive.'),
    text('Headers and mufflers that suit your engine, dashboards, engine blocks, steering wheels, grilles, bumpers, spoilers, gas tanks and handlebars are there to try as well, before you make your own.$(br2)$(l)The frame:$() $(l)+$() and $(l)-$() make it longer or shorter. An ' + L('custom/more_axles', 'extra axle') + ' finds a place clear '
         'of the rest by itself, and makes the frame as long as that takes.'),
    text('$(l)Shopping List$() counts what\'s still to make, and what that takes.$(li)$(l)Draw it$(): on a blank ' + L('custom/blueprints', 'blueprint') + '$(li)$(l)Copy code$(): for a friend$(li)$(l)Build it$(): be '
         'walked through building it, as with ' + L('custom/first_build', 'your first') + '$(br2)Drag to turn the car, scroll to zoom. Your last 60 plans are kept.'),
], sort=8)

entry('custom', 'blueprints', 'Blueprints', 'reikocars:blueprint', [
    text(f'A $(item)Blueprint$() is a custom car or trailer on paper: its frame, its parts, its paint. Click {USE} on yours with a blank one to '
         f'draw it.$(br2)Click {USE} in the air to unroll it. Its $(l)shopping list$() ticks off what\'s on the one you\'re building '
         'and what you\'re carrying. $(l)Materials$() adds up what the rest takes.'),
    craft('blueprint'),
    image('blueprint', 'What\'s still to get comes first.'),
    text('With one in your pockets, the ' + L('custom/parts_bench', 'Parts Bench') + ' has a $(l)Blueprint$() button: everything still to '
         'make, on one page.$(br2)$(l)Sharing:$() craft it with blank ones to copy it. Or press $(l)Copy code$() and send the text to a '
         'friend, on any server. They unroll a blank one and press $(l)Paste code$().'),
], sort=8)
entry('custom', 'styles', 'Kits and Underglow', 'reikocars:underglow_rainbow', [
    text('$(l)Widebody kits:$() Riveted, Box, Time Attack and Trophy Truck. Each is a set of fenders, bumpers and skirts for any frame, and the '
         'fenders push the wheels out to fill them. Mix the pieces as you like.$(br2)$(l)Roof loads:$() racks, skis, bikes, a kayak, a tent, '
         'a taxi sign and more. They need a closed roof.'),
    image('custom_styles', 'Kits and underglow, just after sunset.'),
    text('$(l)Underglow$() lights the ground while the engine runs, and parked at night. Dye it for its color; black makes a blacklight. '
         'Painting the whole car leaves it alone.$(li)Neon: steady$(li)Pulsing: in and out$(li)Chasing: round and round$(li)Rainbow: every '
         'color$(li)Speed: brighter as you go'),
    text('$(l)Exhaust tips$() go on the ends of any exhaust, and change how loud the car is.$(br2)$(l)Flame-Thrower$() and $(l)Dragon$() tips '
         'spit fire: go fast, then lift off the gas.$(br2)A $(l)three-wheeler$() takes three rims, tires and brakes, not four.'),
    image('custom_flames', 'Lifting off.'),
], sort=7)

entry('custom', 'moving', 'Doors, Tops and Wings', 'reikocars:hinges_scissor', [
    text(f'Every door $(l)opens$(). Yours does by itself as you get in and out. Click {USE} on one with an empty hand, or press {K("door")} '
         'from your seat, and it stays open till you shut it or drive off.$(br2)$(l)Door hinges$() change how. Scissor: up on end. '
         'Butterfly: out and up. Gullwing: up from the edge of a closed roof. Coach: from the back edge.'),
    image('moving_doors', 'Butterfly, gullwing and scissor.'),
    text(f'$(l)Tops:$() a Convertible Top folds away behind the seats, a Flip-Over Roof lies down on a long trunk, and a Sunroof slides. '
         f'Press {K("top")}, or click {USE} on it. A whole top only moves with the car standing still, and takes some of the battery.$(br2)With '
         'the top down, rain gets in.'),
    image('moving_top', 'Halfway there.'),
    text(f'$(l)Pop-Up$() and $(l)Hidden Headlights$() come up in the dark and in the rain. {K("pop_ups")} puts them up or down yourself. '
         f'Hold it to $(l)wink$().$(br2)An $(l)Active Wing$() lies flat in town, where it does little. It comes up at speed for its grip, and '
         f'stands on end when you brake hard. {K("wing")} keeps it up.'),
    image('moving_wink', 'Evening.'),
], sort=7)
entry('custom', 'wiring', 'Wiring It Up', 'reikocars:fuse_blade', [
    text(f'Fit a $(l)fuse box$() and a $(l)switch panel$() under the dash. Then click {USE} on the car with $(item)Wire Strippers$() in hand, or on the fuse box from '
         'the front seats.$(br2)On the left is what turns things on, on the right what they work, and the fuse box is in the middle. Pick a circuit, click '
         'one of each, and put in a fuse. Or drag the wires.'),
    image('wiring_screen', 'Wire It For Me does it all at once.'),
    craft('wire', 'wire_strippers'),
    craft('fuse', 'heavy_wire'),
    text(f'$(l)Switches:$() click {USE} on them, or hold {K("switches")} and press a number.$(br2)Things the car does turn circuits on too: the brakes, reverse, the horn '
         'button, an open door, or its key.$(br2)Right-click a switch on the screen to label it, or make it $(l)spring back$(): then it\'s only on while you '
         'hold it.'),
    image('wiring_panel', 'Your own wires, in your own colors.'),
    text('$(l)Amps:$() add up what a circuit draws. More than its fuse, and that $(l)blows$(). More than its wire, with a fuse in that lets it, and the wire '
         'smokes and $(l)burns through$(). Thin wire takes 15, heavy wire 40.$(br2)A copper ingot fits where a fuse goes, and never blows. Don\'t.$(br2)A '
         '$(l)Relay Box$() has breakers: click to reset them.'),
], sort=7)
entry('custom', 'gadgets', 'Gadgets and Cameras', 'reikocars:horn_train', [
    text('What to put on the ends of the wires:$(li)$(l)Horns:$() aooga, musical, air or train. On the horn button they take over from the car\'s own. Loud ones clear '
         'the road$(li)$(l)Smoke:$() any color, fog, bubbles, or a $(l)Smoke Screen$() that loses mobs behind you$(li)$(l)Lights:$() a beacon, a spotlight, rock '
         'lights or strobes$(li)$(l)Door openers:$() poppers, or motors that shut them too'),
    image('wiring_smoke', 'Dye the machine for the color.'),
    text('$(l)Already in the car:$() a switch can also work the roof, pop-up lights, an active wing, a valved muffler, a light bar, underglow, a plow, the '
         'trunk show and hydraulics.$(br2)Set a circuit to $(l)blink$() for lights that flash.$(br2)Dye Rock Lights and a Smoke Machine any color.'),
    image('wiring_lights', 'Rock lights, and a spotlight.'),
    text('$(l)Backup cameras:$() wire one to $(l)Reverse$(). The picture\'s live, on the dash and at the side of your screen. Lines bend the way you\'ll go: '
         'stop at the red one. It beeps faster the closer you get.$(br2)The $(l)Old Tube$() warms up first, $(l)Night Vision$() sees in the dark, and $(l)Parking '
         'Sensors$() only have lamps.'),
    image('wiring_camera', 'Mind the cow.'),
], sort=7)
entry('custom', 'security', 'Alarms and Locks', 'reikocars:alarm_siren', [
    text('These are on the Parts Bench\'s $(l)Security$() tab.$(br2)$(l)Alarms$() arm when you lock up. A $(l)Two-Way Alarm$() feels a tow truck, pages you, and '
         'works your key from 96 blocks. A $(l)Talking Alarm$() asks people to step away first.$(br2)'
         f'Sneak and click {USE} on the air with your $(item)Car Key$() for all its buttons.'),
    image('security_fob', 'Lock, panic, start, find. And who\'s been at it.'),
    text('$(l)Remote starters$() run the engine for four or ten minutes, so the windows are clear when you get there.$(br2)$(l)Immobilizers:$() a $(l)hidden '
         'switch$() (pick where, on your key), a $(l)chip$() that knows its own key, or a $(l)tracker$() that says where the car is, and cuts its engine from '
         'any distance.$(br2)A $(l)Dashcam$() remembers who touched it. The Two-Way one sees all round.'),
    craft('lock_picks', t='Locked out? It always works on your own.'),
    text(f'$(l)Picking a lock:$() click {USE} on the car with a $(item)Lock Pick Set$(). One pin at a time is stiff. Push that one, and let go when it clicks: too '
         'far, and it slips. $(l)Deadbolts$() have seven pins, and some click early to fool you.$(br2)Any slip can set the alarm off.'),
    image('security_lock', 'Feel for the stiff one.'),
    text(f'$(l)Hotwiring:$() at the wheel with no key, click {USE} with $(item)Wire Strippers$(). Touch wires together and see what each does. Twist the live one '
         'to the ignition\'s, then the starter\'s to that. Every car\'s colors are different.$(br2)$(l)Other people\'s cars$() can only be broken into if the '
         'server allows it. Yours always can.'),
    image('security_wires', 'Red to... no. Not red.'),
], sort=7)
entry('custom', 'dash_screen', 'The Dash Screen', 'reikocars:screen_touch', [
    text('For a custom car: $(l)Clip-On$() (just plugs in), $(l)Touchscreen$() or $(l)Tower$() (wire those to the ignition). It has a map, a phone, music, '
         f'the dashcam and the backup camera.$(br2)Look at it and click {USE} to tap it, or press {K("dash_screen")} for a bigger one. When you see the car from '
         'outside, it\'s in the corner.'),
    image('dash_cabin', 'In the dash, where you can see it.'),
    text('$(l)The map$() draws itself as you drive, and remembers. Tap anywhere to go there, or to save it as a $(l)waypoint$() with a name. The star has your '
         'waypoints, your cars and what\'s nearby. It finds a way $(l)along the roads$() and says where to turn. Miss one, and it thinks again.$(br2)Go off its '
         'roads and it only points.'),
    image('dash_map', 'In 130 feet, turn right.'),
    text(f'$(l)The phone$() calls other cars with a dash screen, up to four in a call. {K("dash_screen")} answers. While you\'re talking, your $(l)chat$() goes to '
         'the call: start with $(l)!$() for everybody. The bubble has things to say at a tap, and the pin sends them where you are.$(br2)The bell turns it to '
         '$(l)do not disturb$().'),
    image('dash_phone', 'Hands on the wheel, please.'),
    text('$(l)Music:$() the radio\'s stations, and up to twelve songs of your own. Hold a music disc, or put it in the radio, and tap $(l)Copy a disc$(). You keep '
         'the disc.$(br2)$(l)Dashcam:$() keeps the last half minute, and saves it when you crash, or when you tap $(l)Keep$(). They\'re moving pictures, in your '
         'game\'s $(l)dashcam$() folder.'),
    image('dash_cam', 'It wasn\'t the wall\'s fault.'),
], sort=7)
entry('custom', 'cruise', 'Cruise and Lanes', 'reikocars:cruise_radar_long', [
    text('From the Parts Bench\'s $(l)Driver Assists$() tab. None of it needs wiring.$(br2)'
         f'$(l)Cruise control:$() press {K("cruise")} to hold the speed you\'re doing, up hill and down. {K("cruise_faster")} and {K("cruise_slower")} change it by 5, and so does the wheel of your '
         f'mouse with {K("cruise")} held. The brake or {K("cruise")} turns it off, and {K("cruise")} brings the same speed back. Hold it to set a new one.'),
    image('assist_cruise', 'Set to 45, and minding the van.'),
    text('$(l)Adaptive$() cruise has a radar. It slows down behind other cars, and picks up again once they\'re gone. The $(l)Stop-and-Go$() one sees further, and stops and sets off '
         f'with the traffic.$(br2){K("cruise")} held, {K("cruise_faster")} and {K("cruise_slower")} set how far it keeps back: the little bars on the dashboard.'),
    text(f'$(l)Lane cameras:$() {K("lane_keeping")} turns one on. They go by painted lines, or the edge of the asphalt. A $(l)Lane Camera$() buzzes the wheel when you wander. A $(l)Lane Keeping '
         'Camera$() steers, round bends too, and slows for tight ones. $(l)Signal$(), and it changes lanes for you when there\'s room.$(br2)Steer yourself any time: you always win.'),
    image('assist_page', 'What it sees, on a dash screen.'),
    text('It won\'t turn at crossroads, read traffic lights or see a creeper. Neither will your insurance company, if you blame it.$(br2)A $(l)dash screen$() ('
         + L('custom/dash_screen', 'The Dash Screen') + ') gets a page with the road ahead on it, and buttons for all of this.'),
], sort=7)
entry('custom', 'parking', 'Parking and Summoning', 'reikocars:summon_smart', [
    text(f'$(l)Parking Assist:$() slow down and press {K("park")}. Spaces it fits in light up on the ground: between two white lines, at a painted $(l)P$(), or in a gap between parked cars. '
         f'Look at one, press {K("park")} again and let go of everything. Touch the wheel or a pedal to have the car back.'),
    image('assist_space', 'Blue: that one, please.'),
    text('$(l)Valet Parking$() does that with nobody in the car: get out, open your key (sneak and click ' + USE + ' on the air) and press $(l)P$().$(br2)'
         '$(l)Paint a lot$() for it with $(item)Road Paint$(): lines three to five blocks apart, or one $(l)P$() in the middle of each space, facing the way cars go in.'),
    text('$(l)Straight Summon$() rolls the car ahead or back from your key, up to ten blocks: out of a tight garage, say.$(br2)$(l)Smart Summon$() drives it to where you\'re standing, from up to '
         '128 blocks away. It finds its own way, opens your garage doors, waits for whoever\'s in front of it, and gives up if it has to wait too long.'),
    image('assist_fob', 'Come here, ahead, back, and go park.'),
    text('Its hazards blink all the while. Press the same button again to stop it, or just get in.$(br2)It won\'t go with somebody in it, a trailer on, no fuel, or something broken. And it needs '
         'a way there: it won\'t climb more than a block, swim, or go over your crops if it can help it.'),
    image('assist_summon', 'Good car.'),
], sort=7)
entry('custom', 'badges', 'Your Own Badge', 'reikocars:badge', [
    text(f'Start a make of your own: draw a $(item)Badge$(), and put it on your cars. Custom ones, motorcycles, and the ready-made ones '
         f'too.$(br2)Click {USE} in the air with blank badges to draw on them. Pick a shape, an emblem, a few letters, or draw it all '
         'yourself, in 16 colors and 4 metals. Then give your make a name.'),
    craft('badge'),
    image('badge_screen', 'Two colors at a time, one on each mouse button.'),
    text(f'$(l)Putting it on:$() look at the grille, a wheel or a license plate and click {USE}. On a motorcycle it goes on the tank.$(br2)Again, '
         f'on the grille: another size. On a wheel: the caps stay upright as it turns.$(br2)Hold {K("key.sneak")} to take one off. You get '
         'it back.'),
    image('badge_car', 'On the grille, the wheels and the plate.'),
    text('$(l)Copies:$() craft a badge with blank ones.$(br2)$(l)Sharing:$() press $(l)Copy$() on its screen and send the text to a friend, on '
         'any server. They press $(l)Paste$() on a blank one\'s screen.$(br2)Badges stay on when a car\'s picked up or sold. Construction '
         'machines take none.'),
], sort=8)
entry('custom', 'wraps', 'Your Own Wrap', 'reikocars:car_wrap', [
    text(f'A $(item)Car Wrap$() is vinyl for a whole car, with whatever you draw on it. It goes over the paint of any car, truck or motorcycle.$(br2)'
         f'Click {USE} in the air, or on a car, with blank wraps to draw on them. The car\'s right there to draw on: drag beside it to turn it, and '
         'use the wheel to get closer.'),
    craft('car_wrap'),
    image('wrap_screen', 'Two colors at a time, one on each mouse button.'),
    text('$(l)Left$(), $(l)Right$(), $(l)Top$(), $(l)Front$() and $(l)Back$() show every pixel of one side. Pixels that miss this car\'s bodywork are '
         'faint: other cars may have some there.$(br2)There are 16 patterns, 24 emblems and your own words to stamp on, and pictures: '
         'drop a PNG or a JPG on the window.'),
    text(f'$(l)Putting it on:$() click {USE} on the car, or press $(l)Put on$() on the screen. Hold {K("key.sneak")} to take one off. You get it '
         'back.$(br2)$(l)Colors:$() the sliders mix color 1, and change it everywhere it\'s used. $(l)Finish$() makes the whole wrap matte, metallic or '
         'even chrome.'),
    image('wrap_cars', 'Flames, stripes and a tiger.'),
    text('$(l)Copies:$() craft a wrap with blank ones.$(br2)$(l)Sharing:$() press $(l)Copy$() on its screen and send the text to a friend, on '
         'any server. They press $(l)Paste$() on a blank one\'s screen.$(br2)Wraps stay on when a car\'s picked up or sold. Rusty parts and '
         'construction machines take none.'),
], sort=9)

entry('custom', 'pinstriping', 'Pinstriping', 'reikocars:striping_brush', [
    text(f'A {I("striping_brush")} paints fine lines on any car, truck or motorcycle, by hand. Look at the bodywork, hold {USE} and $(l)pull$(): the line '
         f'follows, over seams and curves, till you let go.$(br2)The wheel makes it finer or wider. Hold {K("key.sneak")} for a steadier hand, and press '
         f'{ATTACK} to wipe the last line off.'),
    craft('striping_brush'),
    image('stripe_pull', 'Slow and steady.'),
    text(f'$(l)The paint box:$() {USE} in the air. It has lettering enamel, $(l)metal leaf$() that shines, and $(l)glow paint$() for the night; or give it '
         'any color you like.$(br2)$(l)Both Sides Alike$() paints the other side of the car as you paint this one. The $(l)rag$() rubs lines off '
         'again.'),
    image('stripe_box', '33 pots, or a color of your own.'),
    text('Lines go on over paint and wraps, up to 500 a car, and dirt covers them. They stay on when it\'s picked up, sold or cut in two.$(br2)'
         '$(l)Sharing:$() $(l)Copy$() makes a code of all the lines on the nearest car. Send it to a friend, who presses $(l)Paste$() beside their own.'
         '$(br2)Only a car\'s owner can stripe it.'),
], sort=9)

entry('custom', 'loose_parts', 'Loose Parts', 'reikocars:car_wrench', [
    text('A car will drive with loose bolts, as long as its engine, steering and other works are tight. The rest $(l)rattles$(), and '
         'sooner or later $(l)falls off$() on the road, the faster you go the sooner. You\'ll be told what\'s rattling: stop and '
         'tighten it.$(br2)What falls off lies where it fell. Go back for it.'),
    text('A $(l)crash$() works bolts loose on the side it hit, and a hard one knocks bumpers, doors and mirrors clean off. Roll cages and '
         'steel bumpers take some of the blow.$(br2)$(l)Class:$() the panel gives a finished car a score, from class $(l)F$() (it moves) '
         'to class $(l)S$(). An ordinary car from the workbench would be about a C.'),
], sort=9)

entry('custom', 'welding', 'Cutting and Welding', 'reikocars:welder', [
    text(f'Chop the roof lower, stretch the frame, or make one car out of two halves. It takes an {I("angle_grinder")}, a {I("welder")} and '
         f'{I("welding_rod")}s.$(br2)Look at a car with one in your hand, and $(l)chalk lines$() show where it can be cut: through the '
         '$(l)pillars$() of its roof, and right around its $(l)middle$(), behind the front doors.'),
    craft('angle_grinder', 'welder'),
    craft('welding_rod', 'welding_mask'),
    text(f'$(l)Cutting:$() hold {USE} on a line with the grinder, bit by bit, till you\'re through all of it.$(br2)$(l)Welding:$() hold {USE} on a '
         f'cut with the welder. Each bit takes a rod. Wear a {I("welding_mask")}, or the glare spoils your work. Until every cut is welded, the car won\'t '
         'start.'),
    image('weld_grinder', 'Mind the sparks.'),
    text('$(l)A good weld:$() the bar shows how $(l)hot$() it is. Too cold won\'t stick; too hot burns a hole. Let go now and then to keep it in '
         'the blue, and it\'s perfect.$(br2)A weld that isn\'t can be gone over with the welder, for another rod. Sneak with the grinder cuts one open again. '
         'Without sneaking, it grinds it $(l)flat$(): nobody will ever know.'),
    image('weld_heat', 'Through the mask. That\'s hot enough.'),
    text(f'$(l)Chop the roof:$() cut every pillar. Then {USE} with the grinder lets the roof down 6 centimeters at a time, and sneaking puts it back '
         'up. How far it goes depends on the frame. A lower car slips through the air, so it\'s faster. Whoever drives it will have to lie back a bit.'),
    image('weld_chopped', 'Four notches down.'),
    text(f'$(l)Stretch it:$() cut all around the middle. Each {I("body_section")} you put in makes it 25 centimeters longer, up to 225, and there\'s '
         'another row of seats for every 75 or so. It weighs more and turns wider.$(br2)Sneak with the grinder to take one out.'),
    craft('body_section'),
    image('weld_long', 'A Micro Car, for the whole family.'),
    text(f'$(l)Pull it apart:$() with the middle cut and no sections in it, {USE} with the grinder makes two halves. Every part goes with its own '
         f'half. Then put the front of one near the back of $(l)any other$(), and {USE} on one with the welder joins them. What there\'d be two of '
         'is left on the ground.'),
    image('weld_mixed', 'Half a Midsize and half a Pickup.'),
    text('$(l)Halves$() turn up in ' + L('custom/junkyards', 'junkyards') + ' too, going cheap.$(br2)$(l)Will it hold?$() A car with poor welds '
         'around its middle can break in two in a hard crash. Fair ones may, good ones don\'t. Good, flat welds add to what a car\'s worth; bad ones '
         'take some off.'),
], sort=9)

entry('custom', 'junkyards', 'Junkyards and Wrecks', 'reikocars:crushed_car', [
    text('Out in the country there are $(l)junkyards$(): a fence of rusty iron, a wall of crushed cars, and rows of wrecks nobody '
         'wants. Help yourself. Mind the dog, or bring it a bone.$(br2)A Cartographer sells a $(thing)Junkyard Map$() to one, and any '
         'you\'ve been to is on your ' + L('driving/gps', 'GPS') + '. In the office there\'s a chest, and a Parts Bench.'),
    image('junkyard', 'Come in. Pick your own.'),
    text('$(l)Strip them:$() with a wrench, take off whatever you like. It\'s the cheap way to a first car. Rusty $(l)bolts$() are '
         'seized, so keep at them, and a rusted-out part may $(l)crumble$() to scrap.$(br2)Tires, brakes and engines are as worn as '
         'the car was: a new one\'s worth making.'),
    text(f'$(l)Rust$() makes a part do its job worse, and paint won\'t stick to it. Hold a {I("wire_brush")} and keep {USE} down on a '
         'part to brush it clean. What\'s behind another part can\'t be reached until that\'s off. A loose part can be brushed on '
         'a crafting table.$(br2)Glass, seats and tires don\'t rust; they only get filthy.'),
    image('junkyard_brush', 'Clean, a part at a time. The panel counts what\'s left.'),
    craft('wire_brush'),
    text('$(l)Restore one:$() work on a wreck and it\'s yours. Tow it home, or pick it up. Then brush off all the rust, find what\'s '
         'missing, change what\'s worn out and fill it up. When nothing\'s left to do, it\'s a $(l)restored$() car, and says so.'
         '$(br2)Until then, wreck or not, it drives as soon as it has all it needs.'),
    text('$(l)Old barns$() stand alone in the fields. There\'s one car in each, under the dust: nearly whole, not very rusty, and '
         'often something good. Look in the loft too.$(br2)Lone $(l)wrecks$() lie by old roads, in the weeds, and up against the '
         'tree that stopped them.'),
    image('junkyard_barn', 'Forty years under the dust.'),
    text(f'$(l)Scrap:$() break scrap heaps and crushed cars for {I("scrap_metal")}. Now and then a heap has a part in it that '
         'somebody missed. Parts you don\'t want can be melted down for it in a $(item)Blast Furnace$(). Scrap smelts into '
         'iron.$(br2)Crushed cars, tire stacks and corrugated fence can be made too, for a yard of your own.'),
], sort=10)

# -- Garages --

entry('garages', 'doors', 'Garage Doors', 'reikocars:garage_door', [
    text('Build a garage door any size from panels: fill a doorway with $(item)Garage Door$()s or $(item)Roller Shutter$()s and, '
         'once they make a full rectangle, they join into one door, up to 16 wide and 10 high.$(br2)Right-click it to open or '
         'close it. It won\'t come down on anything in the way.'),
    image('garage_opening', 'A Garage Door\'s panels roll up into the garage, under the ceiling if there\'s room.'),
    craft('garage_door', 'roller_shutter'),
    image('shutter', 'A Roller Shutter\'s slats coil up into a box over the opening.'),
    text('$(l)Paint$() a door with any dye. A Garage Door has a row of $(l)windows$() along its top.$(br2)Sneak-right-click a door '
         'with an empty hand for its screen: its name, windows on or off, opening for cars, and which side\'s the garage (it tells '
         'by the roof). Only its owner, or an admin, can paint it, set it up or break it.'),
    image('garage_inside', 'Up under the ceiling, on its rails.'),
], sort=0)

entry('garages', 'opening', 'Remotes and Buttons', 'reikocars:garage_remote', [
    text('A door opens for its owner, an admin, and anyone carrying a $(item)Garage Remote$() linked to it. From inside, anyone '
         'can open it: nobody\'s shut in.$(br2)Drive up to it and it $(l)opens by itself$(), then shuts behind you once you\'re '
         'through. ' + K('hitch') + ' opens or closes it from the car, too.'),
    image('opens_for_car', 'Its owner\'s cars open it, whoever\'s driving.'),
    text('$(l)Remotes:$() sneak-right-click your door with one to link it (up to 4 doors) and give it to whoever you want to let '
         'in. Right-click it, even driving, to open or close the nearest of its doors within 64 blocks. $(l)Reset remotes$() on the '
         'door\'s screen stops them all working.$(br2)A $(item)Garage Door Button$() on a wall works the nearest door within 16 blocks.'),
    craft('garage_remote', 'garage_button'),
    text('$(l)Safe inside:$() a car shut in a garage, behind a closed door and under a roof, can\'t be stolen, towed or impounded. '
         'Locked or not, only its owner and whoever has its key can get in it or tow it away.$(br2)It doesn\'t rust while it\'s in '
         'there, and no snow settles on it.'),
    image('garage_shut', 'Shut, painted, windows along the top: whatever\'s inside is safe.'),
], sort=1)

entry('garages', 'parking_garages', 'Parking Garages', 'reikocars:roller_shutter', [
    text('On a door\'s screen, turn on $(l)Parking garage$() and set its prices: an hour and a day.$(br2)Drivers pull up and press '
         + K('hitch') + ' to pay for 1 to 12 hours or 1 to 7 days, by card or cash, to you. The door then opens for their car, '
         'coming and going, until its time\'s up.'),
    image('parking_screen', 'Pull up, press ' + K('hitch') + ', and pay.'),
    text('A car still inside when its time\'s up pays for the hours it\'s overstayed to get out. Your own cars park free, and '
         'anyone with a remote.$(br2)Parking garages are on the ' + L('driving/gps', 'GPS') + ', with their hourly price. An hour is a '
         'Minecraft hour (50 seconds), a day a Minecraft day.'),
    image('garage_evening', 'Open for business.'),
], sort=2)

entry('garages', 'storage_lift', 'The Storage Lift', 'reikocars:storage_lift', [
    text(f'A {I("storage_lift")} parks one car over another. Unlike the ' + L('custom/workshop', 'Car Lift') + ', it\'s for keeping them on, not for '
         'working underneath.$(br2)It needs clear, level ground 5 wide and 6 long, with 3 blocks of air for its posts. They go up ahead of you, for a car '
         'to drive on the way you\'re facing, or from the other end.'),
    craft('storage_lift'),
    text(f'Drive onto the deck, stop in the middle and get out. Click {USE} on any post, and up it goes. Now there\'s room for another car '
         '$(l)underneath$().$(br2)Click again to bring it down, or to stop it halfway. It won\'t come down on anything, and won\'t go up into '
         'a ceiling.'),
    image('storage_lift', 'Four cars, and room for one.'),
    text(f'$(l)Higher:$() bring it down, get everything off it, and click {USE} on a post with another Storage Lift for a $(l)second$() deck, and again for '
         'a $(l)third$(). The posts grow with it: 9 blocks for three.$(br2)The top deck\'s loaded first. A car can only come down once the decks under it '
         'are empty.'),
    image('storage_controls', 'Any post will do, but this is the one with the button.'),
    text('It takes cars, pickups, vans and motorcycles, custom or not, up to 6 blocks long. Trucks, buses, trailers and machines are too much for '
         'it, and a car can\'t go up under another deck if it\'s nearly 3 blocks tall.$(br2)Nobody can drive off with a car that\'s up there.$(br2)A '
         '$(l)redstone signal$() raises a deck, and losing it brings one down.'),
], sort=3)

entry('garages', 'collection', 'Logbook and Key Rack', 'reikocars:logbook', [
    text(f'Every car has a $(l)logbook$() in its glove box. Click {USE} on a car with a {I("logbook")} in your hand to read it.$(br2)One Logbook reads '
         'them all. You can read your own cars\', any that isn\'t locked, and any that\'s for sale: always look before you buy.'),
    image('logbook', 'She\'s got stories.'),
    text('On the left: its $(l)miles$(), top speed, longest trip, and what it\'s been through.$(br2)On the right: its $(l)history$(), with the last thing '
         'first, everybody who\'s $(l)owned$() it, and who\'s $(l)driven$() it how far.$(br2)Services, parts, paint, crashes, races and '
         'drifts write themselves in. Its owner can add a note at the bottom.'),
    craft('logbook', 'key_rack'),
    text(f'Click {USE} on the $(l)air$() with a Logbook for a list of $(l)all your cars$(): where they are, how they are, and what they\'ve done. '
         '$(l)Flash Lights$() helps to find one.$(br2)A car keeps its logbook when it\'s sold, or picked up and put down again.'),
    image('collection', 'So that\'s where that one went.'),
    text(f'A {I("key_rack")} hangs on a wall, with a dozen hooks. Click {USE} on a hook with a car\'s ' + L('driving/keys', 'key') + ' to hang it up, and with '
         'an empty hand to take it.$(br2)Click its frame, or sneak and click, for the $(l)list$(): which cars they\'re for, where those are, and who took '
         'the ones that are gone.'),
    image('key_rack', 'Every key in its own car\'s color.'),
    text('Only you can use your rack, till you click $(l)Only you can use it$() on the list. Nobody else can ever break it.$(br2)If a car\'s '
         'up on a ' + L('garages/storage_lift', 'Storage Lift') + ' within 48 blocks, $(l)Bring It Down$() sends for it, so it\'s waiting when you get '
         'there.$(br2)A comparator counts the keys.'),
], sort=4)

# -- Business --

entry('business', 'selling', 'Buying and Selling', 'reikocars:for_sale_sign', [
    text('Right-click your car with a $(item)For Sale Sign$() to put it up for sale at a price. Anyone else right-clicks it to buy, '
         'by card or cash, and the money goes to you. The buyer gets a key for new locks, so your keys stop fitting.'),
    craft('for_sale_sign'),
], sort=0)

entry('business', 'dealerships', 'Dealerships and Loans', 'reikocars:dealership', [
    text('A $(item)Car Dealership$()\'s owner parks cars within 10 blocks of it to make a lot, prices them on the $(l)Lot$() tab, and '
         'sets what it pays for trade-ins. Customers buy from the lot, or sell their own car to the dealership.'),
    craft('dealership'),
    text('$(l)Custom cars$() are the last page of the Trade-ins tab: the owner sets what share of a car\'s worth to pay, in percent.'
         '$(br2)It\'s worth what its parts are, by grade, less for wear and dirt. A high class adds up to half as much again. One '
         'that can\'t drive fetches 60%.'),
    image('custom_worth', 'The card at the side shows what it\'s worth.'),
    image('finance', 'Buy on $(l)finance$(): 20% down, then ten daily payments, with 10% interest.'),
    text('Until a loan\'s paid off, the car can\'t be sold or picked up. Miss three payments in a row and it\'s $(4)repossessed$() '
         'to the nearest impound lot. Pay off the loan early from the dealership\'s Trade in tab.'),
], sort=1)

entry('business', 'rentals', 'Car Rentals', 'reikocars:rental_desk', [
    text('Park your cars within 10 blocks of a $(item)Car Rental Desk$() to make a fleet. Customers pick a car and rent it for 1 to 7 '
         'days (a day is 20 minutes), paid to the desk\'s owner.$(br2)A renter drives it without a key. When the time\'s up, it '
         'drives itself back to the lot once nobody\'s in it.'),
    craft('rental_desk'),
    image('rentals', 'A rental lot.'),
], sort=2)

entry('business', 'impound', 'Impound Lots', 'reikocars:impound_office', [
    text('An $(item)Impound Office$()\'s lot is everything within 10 blocks. Cars towed in from expired parking meters, and cars '
         'repossessed over missed loan payments, are held there under an $(4)IMPOUNDED$() sign.$(br2)Right-click the office to pay '
         'the release fee and get your car back.'),
    craft('impound_office'),
    image('impound', 'An impound lot.'),
], sort=3)

entry('business', 'insurance', 'Insurance', 'reikocars:insurance_office', [
    text('Park within 10 blocks of an $(item)Insurance Office$() and buy cover: a term of 7 Minecraft days. Then when crash damage '
         '(the body, the glass, the lamps) is repaired at a Repair Bench, the insurer pays back what it cost over the deductible, up to the claim limit.'
         '$(br2)Wear isn\'t covered. The office\'s owner sets the prices and pays the claims.'),
    craft('insurance_office'),
], sort=4)

entry('business', 'dmv', 'Licenses and the DMV', 'reikocars:dmv_office', [
    text('Every car gets its own $(l)license plate$(). At a $(item)DMV Office$() you can pay for the $(l)driving test$(), buy a new license '
         'card, or buy a $(l)custom plate$() for a car parked nearby.'),
    craft('dmv_office', 'traffic_cone'),
    image('dmv', 'The test: drive through the DMV\'s numbered Traffic Cones in order, inside 5 minutes.'),
    text('Red-light and speed cameras put $(l)penalty points$() on your license; 12 at once suspends it for 3 days. Without a valid '
         'license, cameras add a $25 fine, and a $(thing)Police Officer$() with a $(item)Ticket Book$() can fine you.'),
    craft('ticket_book'),
], sort=5)

entry('business', 'fares', 'Taxi and Bus Fares', 'reikocars:taxi', [
    text('$(l)The bus:$() sit down while someone\'s driving and pay the fare, by card or cash.$(br2)$(l)The taxi:$() get in and the '
         'meter runs; when you get out the fare comes out of your bank account. Both are paid to the driver.$(br2)The owner sets '
         'the fares by sneaking and right-clicking the vehicle with an empty hand.'),
], sort=6)

entry('business', 'jobs', 'Car Jobs', 'minecraft:emerald', [
    text('Reiko\'s Economy Mod\'s job board has seven car jobs, which pay as you work:$(li)$(l)Driver$(): taxi rides, bus passengers, '
         'bus stops$(li)$(l)Mail Carrier$(): parcels$(li)$(l)Mechanic$(): repairs, tuning, tow-ins'),
    text('$(li)$(l)Trucker$(): fuel delivered by tanker, and hauling a loaded trailer$(li)$(l)Garbage Collector$(): trash cans emptied'
         '$(li)$(l)Firefighter$(): fires put out$(li)$(l)Police Officer$(): unlicensed drivers ticketed'),
], sort=7)

# -- Services --

entry('services', 'bus_stops', 'Bus Stops', 'reikocars:bus_stop_sign', [
    text('A $(item)Bus Stop Sign$() or a $(item)Bus Shelter$() makes a stop. Its owner right-clicks it to name it and put it on up to '
         'three $(l)routes$(), with its stop number on each.'),
    craft('bus_stop_sign', 'bus_shelter'),
    image('bus_shelter', 'Right-click a stop to wait there, or sit on a shelter\'s bench.'),
    text('Give a bus a route where its fare is set. Stopped at a stop, its driver presses ' + K('hitch') + ' to open the doors: '
         'whoever rang gets off and whoever\'s waiting gets on. Passengers press ' + K('hitch') + ' to ring for the next stop. '
         'Villagers ride too, and pay.'),
    image('bus_route', 'Everyone aboard is told each stop, and the next one.'),
], sort=0)

entry('services', 'mail', 'Mail', 'reikocars:mailbox', [
    text('$(item)Mailbox$()es send parcels between players. Right-click one, type who it\'s for, put things in and pay the postage: '
         'the parcel waits in the mailbox and its flag goes up.$(br2)The $(item)Mail Van$() carries the mail: drive up beside a mailbox '
         'and press ' + K('hitch') + ' to collect and deliver. The driver earns each parcel\'s postage.'),
    craft('mailbox'),
], sort=1)

entry('services', 'emergency', 'Police and Ambulance', 'reikocars:police_car', [
    text(f'The driver\'s {K("siren")} turns on the $(l)light bar and siren$(). The $(item)Ambulance$() heals everyone riding in the back. '
         'A $(thing)Police Officer$() checks plates and licenses with a $(item)Ticket Book$() (see ' + L('business/dmv', 'the DMV') + ').'),
], sort=2)

entry('services', 'fire', 'Fire Trucks', 'reikocars:fire_truck', [
    text('The $(item)Fire Truck$() has a $(l)water tank$(), a $(l)hose$() and an $(l)aerial ladder$(). Hold right-click with a '
         '$(item)Fire Hose$() within 16 blocks of it to spray water up to twenty blocks: it puts out fire, campfires and burning mobs.'),
    image('hose', 'Every fire put out pays the Firefighter job.'),
    text('Fill the tank at a $(item)Fire Hydrant$() (park within 6 blocks), from open water beside the truck, or by the bucket.$(br2)'
         'Park and press ' + K('hitch') + ': the ladder swings up behind the truck, up to 16 blocks. Climb it like scaffolding.'),
    craft('fire_hose', 'fire_hydrant'),
    image('ladder', 'The ladder runs up a wall when the truck backs up to a building.'),
], sort=3)

entry('services', 'work_trucks', 'Work Trucks', 'reikocars:garbage_truck', [
    text('$(l)Garbage truck:$() back its hopper up to $(item)Trash Can$()s and press ' + K('hitch') + ' to empty them.$(br2)'
         '$(l)Dump truck:$() load its bed (sneak + right-click, or with an ' + L('construction/excavator', 'Excavator') + '), then ' + K('hitch') + ' tips it out.$(br2)'
         '$(l)Cement mixer:$() its drum sets concrete powder into concrete while the engine runs; ' + K('hitch') + ' pours it.'),
    craft('trash_can'),
    text('$(l)Ice cream truck:$() a shop on wheels. Stock its freezer (sneak + right-click), price each kind at the serving hatch, '
         'and everyone else buys from it by card or cash. Its horn plays a jingle.'),
    craft('vanilla_ice_cream', 'chocolate_ice_cream'),
], sort=4)

# -- Tuning --

entry('tuning', 'tuning', 'The Tuning Bench', 'reikocars:tuning_bench', [
    text('Park within 6 blocks of a $(item)Tuning Bench$() and right-click it to fit upgrade kits: fit your own free, or buy them '
         'from the bench\'s stock. Only a car\'s owner can have it tuned.'),
    craft('tuning_bench'),
    image('tune_tab', 'The Tune tab shows each kit and how far the car has it.'),
    text('$(li)$(l)Engine Tune Kit$(): +6% speed a stage (up to 3)$(li)$(l)Turbocharger$(): +25% acceleration$(li)$(l)Sport Tires$(): '
         'turn sharper$(li)$(l)Off-Road Tires$(): less slowed off-road$(li)$(l)Winter Tires$(): grip on snow and ice'),
    text('$(li)$(l)Performance Brakes$(): stop harder$(li)$(l)Lowering Springs$(): turn sharper$(li)$(l)Lift Kit$(): better off-road'
         '$(li)$(l)Locking Differentials$(): get out of mud$(li)$(l)Extended Fuel Tank$() or $(l)Extra Battery Module$(): go further$(br2)Each has a cost: fuel, wear '
         'or a little speed.$(br2)For more than a kit can do, see ' + L('custom/restomods', 'Restomods') + '.'),
    craft('engine_tune_kit', 'turbocharger'),
    craft('sport_tires', 'off_road_tires'),
    craft('winter_tires', 'performance_brakes'),
    craft('lowering_springs', 'lift_kit'),
    craft('extended_fuel_tank', 'battery_module'),
    craft('locking_differentials'),
], sort=0)

entry('tuning', 'livery', 'Liveries', 'minecraft:white_dye', [
    text('The Tuning Bench\'s $(l)Livery$() tab puts a $(l)race number$() on both doors and $(l)racing stripes$() in any color along '
         'the hood, roof and trunk. It\'s free.$(br2)A ' + L('custom/looks', 'custom car') + ' takes flames and a second color as well.$(br2)For chrome '
         'or metallic paint, see the ' + L('custom/paint_booth', 'Paint Booth') + '.'),
    image('livery', 'A car with a race number and stripes.'),
], sort=1)

entry('tuning', 'racing', 'Racing', 'reikocars:race_control', [
    text('A $(item)Race Control$() is the start and finish line. Put down $(item)Race Flag$()s and right-click each to number it: '
         'a lap is every flag in order and back over the line.$(br2)$(l)Time trials$() are free. $(l)Races$() take an entry fee '
         'into a pot, and the winner takes it.'),
    craft('race_control', 'race_flag'),
    image('racing', 'Racing: the clock, your lap, the next checkpoint and your place.'),
], sort=2)

# -- Vehicles, from the workbench recipes, CarType/TrailerType and the README's car table --

def car_dimensions():
    src = open(f'{REPO}/src/main/java/com/reiko/cars/car/CarType.java').read()
    dims = {}
    for m in re.finditer(r'^\s{4}([A-Z_]+)\(\s*([\d.]+)f,\s*([\d.]+)f,\s*([\d.]+)f,', src, re.M):
        dims[m.group(1).lower()] = tuple(float(m.group(i)) for i in (2, 3, 4))  # width, height, length
    return dims


def trailer_dimensions():
    src = open(f'{REPO}/src/main/java/com/reiko/cars/trailer/TrailerType.java').read()
    dims = {}
    for m in re.finditer(r'^\s{4}([A-Z_]+)\(\s*Hitch\.\w+,\s*([\d.]+)f,\s*([\d.]+)f,\s*([\d.]+)f,', src, re.M):
        dims[m.group(1).lower()] = (float(m.group(3)), float(m.group(4)), float(m.group(2)))  # width, height, length
    return dims


def readme_cars():
    rows = {}
    for line in open(f'{REPO}/README.md'):
        m = re.match(r'^\| ([A-Z][^|]+?) \| (\d+) \| (\d+ mph) \| ([^|]+?) \| ([^|]+?) \|$', line)
        if m:
            rows[m.group(1)] = m.group(2, 3, 4, 5)
    return rows


def plain(md):
    """README markdown to plain book text: links and bold dropped."""
    md = re.sub(r'\[([^\]]+)\]\([^)]+\)', r'\1', md)
    md = re.sub(r'\s*\(see [^)]*\)', '', md)
    return md.replace('**', '').strip()


# How long a construction machine is with its arm or blade in front, for its 3D view: it turns about its middle.
ARMS = {'excavator': 9.6, 'bulldozer': 5.6, 'wheel_loader': 8.2, 'crane': 8.4}


def scaled(width, height, length):
    size = max(1.0, width, height)
    default = 100.0 / size * 0.8
    target = 82.0 / max(length, height * 1.25, 1.0)
    offset = height / 2.0 - max(height, size) / 2.0
    return target / default, round(offset, 3)


def lines(t, width=30):
    """About how many lines text takes on a page."""
    t = re.sub(r'\$\(k:[^)]+\)', 'G', t)
    t = re.sub(r'\$\(br2\)', '\n\n', t)
    t = re.sub(r'\$\((br|li)\)', '\n', t)
    t = re.sub(r'\$\([^)]*\)', '', t)
    n = 0
    for para in t.split('\n'):
        line = 0
        n += 1
        for word in para.split(' '):
            if line and line + 1 + len(word) > width:
                n += 1
                line = len(word)
            else:
                line += (1 if line else 0) + len(word)
    return n


DIMS = car_dimensions()
TDIMS = trailer_dimensions()
TABLE = readme_cars()

GROUPS = {
    'vehicles/cars': ['sedan', 'hatchback', 'sports_car', 'muscle_car', 'convertible', 'minivan', 'off_roader', 'pickup_truck', 'heavy_pickup'],
    'vehicles/electric': ['city_ev', 'electric_sedan', 'electric_pickup', 'electric_van', 'electric_moped'],
    'vehicles/motorcycles': ['sport_bike', 'cruiser', 'dirt_bike', 'scooter'],
    'vehicles/trucks': ['semi_truck', 'delivery_van', 'farm_tractor', 'flatbed', 'wrecker', 'garbage_truck', 'dump_truck', 'cement_mixer',
                        'ice_cream_truck', 'mail_van', 'road_paver'],
    'vehicles/machines': ['excavator', 'bulldozer', 'wheel_loader', 'crane'],
    'vehicles/service': ['taxi', 'city_bus', 'police_car', 'ambulance', 'fire_truck'],
}
TRAILERS = {
    'box_trailer': '54 slots of cargo, opened like a double chest.',
    'tanker_trailer': '64 buckets of any one fluid, loaded and unloaded at tanks.',
    'car_hauler': 'Carries two cars: drive them up to its back and press ' + K('hitch') + '.',
    'camper': 'On a tow ball. Sleeps 2; 27 cupboard slots, a stove, and a camp when parked.',
    'livestock_trailer': 'Bumper-pull, on a tow ball. Pens for 6 cows, 3 horses or 12 chickens.',
    'fifth_wheel_camper': 'For the semi. Sleeps 2; 45 cupboard slots, a stove, a slide-out and a camp.',
    'semi_livestock_trailer': 'For the semi. Pens for 12 cows, 6 horses or 24 chickens.',
}
SHORT = {  # shorter notes, to fit under the 3D view; the README has the full ones
    'Heavy-Duty Pickup': 'Lifted 4x4: full speed off-road, tow ball',
    'Farm Tractor': 'Full speed on grass, dirt and farmland; tow ball',
    'Wrecker Tow Truck': 'Lifts a car by its front wheels; 18-slot toolboxes',
    'Cement Mixer': 'Its drum sets concrete powder into concrete',
    'Ice Cream Truck': 'A shop on wheels, with a 27-slot freezer',
    'Mail Van': 'Collects and delivers parcels; 36 slots of mail',
    'City Bus': 'A driver and nine paying passengers; swing wide',
    'Ambulance': 'Siren; heals whoever rides in the back',
    'Fire Truck': 'Siren, water tank, fire hose and a ladder',
    'Road Paver': 'Lays a road as it\'s driven; 27-slot hopper',
    'Excavator': 'Digs where you look and loads trucks',
    'Bulldozer': 'Levels the ground and fills dips as it drives',
    'Wheel Loader': 'Scoops up loose earth and tips it into trucks',
    'Crane': 'Lifts vehicles, and blocks with what\'s in them',
}
TRACKED = ('excavator', 'bulldozer')
ENGINE = {}
for f in os.listdir(f'{RES}/data/reikocars/recipe'):
    if not f.endswith('.json'):
        continue  # the Parts Bench's, in a folder of their own
    d = json.load(open(f'{RES}/data/reikocars/recipe/{f}'))
    if d.get('type') == 'reikocars:car_assembly':
        ENGINE[f[:-5]] = (d.get('engine', {}).get('item', '').split(':')[-1], d.get('wheels', 4))

entry('vehicles', 'building', 'Building a Vehicle', 'reikocars:car_workbench', [
    text('Every vehicle in this chapter is built at the ' + L('getting_started/workbench', 'Car Workbench') + ' from its own parts. '
         'Each entry shows the vehicle turning in 3D, what it does, and how to craft its parts.'),
], sort=-1, priority=True)

for cat, cars in GROUPS.items():
    for n, car in enumerate(cars):
        title = name(car)
        seats, speed, tank, notes = TABLE[title]
        w, h, l = DIMS[car]
        scale, offset = scaled(w, h, ARMS.get(car, l))
        engine, wheels = ENGINE[car]
        stats = f'$(l){seats}$() seat{"s" if seats != "1" else ""} · $(l){speed}$() · {tank}'
        note = SHORT.get(title) or plain(notes)
        later = ''
        if lines(stats + '$(br)' + note) <= 3:
            stats += '$(br)' + note
        else:
            later = plain(notes) + '.$(br2)'  # the whole note, on the interior's page where there's room
        pages = [entity(car, scale, stats, offset)]
        chassis, body, interior = f'{car}_chassis', f'{car}_body', f'{car}_interior'
        if fits(output(chassis)) and fits(output(body)):
            pages.append(craft(chassis, body))
        else:
            pages.append(craft(chassis, None, None, None if fits(output(chassis)) else 'Chassis'))
            pages.append(craft(body, None, None, None if fits(output(body)) else 'Body'))
        tires = 'two Tires' if wheels == 2 else f'four {I("crawler_track")}s' if car in TRACKED else 'four Tires'
        pages.append(craft(interior, None, later + f'Then at the Car Workbench, with {I(engine)} and {tires}.',
                           None if fits(output(interior)) else 'Interior'))
        entry(cat, car, title, f'reikocars:{car}', pages, sort=n)

for n, (trailer, what) in enumerate(TRAILERS.items()):
    w, h, l = TDIMS[trailer]
    scale, offset = scaled(w, h, l)
    pages = [entity(trailer, scale, what, offset),
             craft(f'{trailer}_body', None, f'Then at the Car Workbench, on a {I("trailer_chassis")} with four Tires.',
                   None if fits(output(f'{trailer}_body')) else 'Body')]
    entry('vehicles/trailers', trailer, name(trailer), f'reikocars:{trailer}', pages, sort=n)

entry('vehicles/motorcycles', 'riding', 'Riding Motorcycles', 'reikocars:motorcycle_engine', [
    text('Motorcycles ride like cars (same keys, fuel, locks and pumps), but turn tighter and $(l)lean into turns$(), more the '
         'faster you go, and so do their riders. Parked, a bike stands on its kickstand.$(br2)They\'re built with a '
         '$(item)Motorcycle Engine$() and two tires: the front wheel in the front left slot, the back wheel in the rear left.$(br2)You can also build '
         'one of your own, ' + L('custom/bikes', 'part by part') + '.'),
], sort=-1)


FRAMES = json.load(open(f'{RES}/data/reikocars/custom/frames.json'))['frames']
FRAME_TEXT = {
    'micro_frame': 'Tiny, and easy to park',
    'compact_frame': 'Short and nimble',
    'midsize_frame': 'Takes almost any engine',
    'cruiser_frame': 'Long hood, long trunk',
    'sport_frame': 'Low and wide, with a low hood',
    'hot_rod_frame': 'Big back wheels, engine out front',
    'buggy_frame': 'Bent tube; its engine is in the back',
    'limo_frame': 'Four rows of seats',
    'pickup_frame': 'Room for a bed; tows',
    'off_road_frame': 'Tall, on big wheels; tows',
    'hauler_frame': 'Made for towing trailers',
    'multi_axle_frame': 'Room for two more axles',
    'van_frame': 'The rest is for cargo',
    'highboy_frame': 'Narrow nose, wheels in the open',
    'lowrider_frame': 'Long and low, with a big trunk',
    'monster_frame': 'Drives over cars',
    'trike_frame': 'Three wheels; light and quick to turn',
    'roadster_frame': 'Long hood, no roof, any engine',
}

entry('custom', 'frames', 'Frames', 'reikocars:sport_frame', [
    text('Every frame has its own size, seats and engine bay, from size 1 to 4. Bigger ones are heavier.$(br2)The frame decides the '
         'shape of what goes on it: the same hood comes out short on a compact and long on a cruiser.$(br2)To tow, a pickup or an '
         'off-roader needs a $(item)Steel Step Bumper$() or some ' + L('custom/tow_gear', 'tow gear') + '. The hauler has its own hitch.'),
] + [
    entity(frame, scaled(*DIMS[frame])[0], f'$(l){len(FRAMES[frame]["seats"])}$() seats · engine bay $(l)size {FRAMES[frame]["bay"]}$()$(br){about}',
           scaled(*DIMS[frame])[1]) for frame, about in FRAME_TEXT.items()
], sort=2)

entry('custom', 'bikes', 'Custom Motorcycles', 'reikocars:chopper_frame', [
    text('A $(l)custom motorcycle$() goes together by hand, as a ' + L('custom/building', 'custom car') + ' does: put down a bare frame, hold a '
         f'part up to it, click {USE} where the ghost\'s green, and do its bolts up.$(br2)There are $(l)8 frames$() and 177 parts, behind '
         f'$(l)Motorcycles$() at the top of the {I("parts_bench")}. Car parts don\'t go on bikes, but every bike part goes on $(l)every$() bike. You can also ' + L('custom/own_bikes', 'draw your own') + '.'),
    image('bike_stages', 'From a bare frame to a chopper.'),
    text('$(l)At the front:$() the $(l)triple clamps$() go on first. They hold the $(l)fork$(), the $(l)handlebars$(), the gauges and the headlight. '
         'The fork holds the front brake, wheel and fender.$(br2)$(l)At the back:$() the $(l)swingarm$() holds the brake and the wheel. Choppers, '
         'bobbers and mini bikes are $(l)hardtails$(): they have none, and the wheel goes straight on the frame.'),
    image('bike_ghost', 'A tank, about to go on.'),
    text('$(l)In the middle:$() the engine, with its intake, ignition, stator, exhaust and gearbox. The $(l)chain$() needs the gearbox and the '
         'swingarm, and the $(l)sprocket$() the chain.$(br2)A full race fairing covers all that. Take it off to get at the engine.$(br2)It also '
         'takes a tank, a petcock or pump, a battery, a $(l)saddle$() and tires. The panel lists what\'s left.'),
    text('$(l)Riding:$() it steers by its fork and $(l)leans$() into turns. With enough engine, the front wheel comes up as you pull away, on '
         'a short bike sooner than on a long one. You can ' + L('custom/shifting', 'shift') + ' for yourself.$(br2)Fit a $(l)kickstand$() or a center stand. Without one, it lies down when you get off.$(br2)A '
         'passenger fits if the frame has two seats, and the saddle\'s made for two.'),
    image('bike_wheelie', 'The front wheel is optional.'),
], sort=11)

entry('custom', 'bike_parts', 'Motorcycle Parts', 'reikocars:engine_vtwin', [
    text('$(l)Engines:$() nine, from a lawnmower\'s to a screaming inline four. The lawnmower\'s, the big single and the twins are $(l)air-cooled$() and '
         'run without a radiator. The two-stroke, the triple and the four want one.$(br2)They come in one piece, or you can ' + L('custom/bike_engines', 'build them') + ' on an Engine Stand.'),
    text('$(l)Forks:$() an extended one puts the front wheel out ahead, and turns wider for it. Long-travel ones stand the bike up for rough '
         'ground. Upside-down ones turn sharper, and set how high it rides on a ' + L('custom/dyno', 'Dyno') + '.$(br2)$(l)Sprockets:$() a big one leaps away, a small '
         'one goes on longer.$(br2)$(l)Tires:$() slicks and sport tires for the road, knobbly ones for everywhere else.'),
    image('bike_mixes', 'Nobody said it had to make sense.'),
    text('$(l)Wind$() hits a rider hard. A $(l)fairing$() does more for a bike\'s top speed than another few horsepower. Tall ape hangers do the '
         'reverse.$(br2)$(l)Luggage$() goes on behind: saddlebags, a top box, panniers or a bedroll, for one or two rows of storage.$(br2)$(l)Looks:$() '
         'sissy bars, side covers, guards, fenders, mirrors, lights and underglow.'),
    image('bike_livery', 'Stripes, flames and numbers follow the tank.'),
    text(L('custom/bike_electric', 'Electric') + ' ones have a motor, a battery where the tank goes, and a single-speed drive.$(br2)Paint, '
         + L('custom/blueprints', 'blueprints') + ', the Dyno, the machine shop and dealerships work as they do for cars, and some of the '
         + L('custom/junkyards', 'wrecks') + ' out there are bikes.'),
    image('bike_wrecks', 'A few afternoons\' work.'),
], sort=12)

entry('custom', 'bike_electric', 'Electric Motorcycles', 'reikocars:pack_bike_four', [
    text('An electric motorcycle takes a $(l)bike motor$(), a $(l)single-speed drive$(), and a battery where the tank goes. Sealed packs just work.$(br2)Or build one up: a $(l)battery case$() sits on the backbone, and takes the same $(l)modules$(), '
         'managers and coolers as ' + L('custom/electric', 'a car\'s') + '.'),
    image('bike_battery', 'Four modules, and nothing to hide.'),
    text('$(l)Cases:$()$(li)Two modules fit on everything but a mini bike$(li)Four or six need a longer backbone: not a dirt bike$(li)On ' + L('custom/own_bikes', 'a frame you drew') + ', it\'s as long as you made it$(br2)It needs a $(l)pack manager$(), '
         'like any battery that\'s built up.'),
    text('Modules are heavy. Two good ones leap away. Six go a very long way.$(br2)The $(l)big motor$() makes twice the power of the small one. Both have a housing, so you can ' + L('custom/own_motors', 'wind your own') + '.$(br2)One gear does it all: a '
         '$(l)small sprocket$() goes faster, a $(l)big one$() pulls harder.'),
    image('bike_volts', 'No Smoking. It means it.'),
    text(f'$(l)Charging:$() fit a $(l)charge port$() on its right side, and plug it in ' + L('custom/hybrids', 'at home') + ' or at a charging station.$(br2)Slowing down charges it too. ' + f'{K("regen_more")} and {K("regen_less")} set how hard.$(br2)A '
         '$(l)pack cooler$() under the backbone lets it charge faster.'),
], sort=12)

BIKE_TEXT = {
    'chopper_frame': 'Long, low and raked out; a hardtail',
    'bobber_frame': 'Plain and rigid; a hardtail',
    'tourer_frame': 'Heavy and comfortable, for long roads',
    'superbike_frame': 'Two beams round the biggest engine',
    'cafe_frame': 'Light, with a flat back for low bars',
    'motocross_frame': 'Tall and narrow, for off the road',
    'adventure_frame': 'A tall trellis, for any road or none',
    'mini_bike_frame': 'Tiny, with tiny wheels; a hardtail',
}

entry('custom', 'bike_frames', 'Motorcycle Frames', 'reikocars:superbike_frame', [
    text('The frame sets how long and how tall a motorcycle is, how far its fork\'s $(l)raked$() out, how big an engine goes in, and how many can ride.'
         '$(br2)The parts bend to fit it: the same pipes run long on a chopper and short on a mini bike.$(br2)None of these quite right? ' + L('custom/own_bikes', 'Draw your own') + '.'),
] + [
    entity(frame, scaled(*DIMS[frame])[0] * 1.35, f'$(l){len(FRAMES[frame]["seats"])}$() seat{"s" * (len(FRAMES[frame]["seats"]) > 1)} · engine bay '
           f'$(l)size {FRAMES[frame]["bay"]}$()$(br){about}', scaled(*DIMS[frame])[1]) for frame, about in BIKE_TEXT.items()
], sort=13)

entry('custom', 'own_bikes', 'Bikes of Your Own', 'reikocars:motorcycle_bench', [
    text(f'Eight frames not enough? Draw $(l)your own$(): how far the fork leans, how long and low it is, and where every tube goes. Then make a $(l)gas tank$() and $(l)handlebars$() to go on it, and ' + L('custom/own_bodywork', 'everything over them') + f'.$(br2)Frames are drawn at a {I("frame_table")}, '
         f'as in ' + L('custom/own_frame', 'A Frame of Your Own') + f'. Tanks and handlebars come off a {I("motorcycle_bench")}.'),
    craft('motorcycle_bench'),
    image('own_bike_draw', 'A bobber, before it\'s a bobber.'),
    text('$(l)The frame:$() on the table\'s $(l)Body$() page, set $(l)Kind$() to Bike and pick one of eight styles. Engine room, wheels, and whether it has springs behind are there too.$(br2)$(l)Sizes$() has the rest: the fork\'s lean, where the '
         'steering head is, how high and how long the seat is, and how far out the back wheel. The tubes come along, and every part bends to fit.'),
    text('$(l)Start$() with one of five sorts:$(li)$(l)Loop$() and $(l)Cradle$(): one tube down the front, or two$(li)$(l)Spine$(): one fat tube the engine hangs from$(li)$(l)Trellis$(): thin tubes in triangles$(li)$(l)Twin Beam$(): two beams round the '
         'engine$(br2)$(l)Test$() also says how it\'ll $(l)steer$(). Lean the fork back and it\'s steady, but slow to turn. Stand it up and it\'s quick, and a bit twitchy.'),
    text('Cut the tubes, put the frame down and weld every joint, as with a car\'s: see ' + L('custom/welding', 'Cutting and Welding') + '. Then build it like any ' + L('custom/bikes', 'custom motorcycle') + '.'),
    image('own_bike_weld', 'Fourteen to go.'),
    text(f'$(l)The tank and the handlebars:$() use the {I("motorcycle_bench")}, and pick a tab. If one of your motorcycles is close by, it shows on that; or pick any other. $(l)Drag the dots$() to shape them. Eight of each are there to start from.'
         '$(br2)The bench says what they come to: how much gas a tank holds, and how somebody sits with bars that high.'),
    image('own_tank', 'Drag it till you like it.'),
    text('$(l)A big tank$() goes further, but it\'s heavy up high. $(l)Dents for your knees$() help in corners, and leave less room for gas.$(br2)$(l)High handlebars$() put you out in the wind, and $(l)low ones$() tuck you in under it. Wide ones turn more easily. '
         'Whoever\'s riding $(l)reaches$() for them, wherever you put them.'),
    text(f'$(l)Making a tank:$()$(li)$(l)Beat$() the sheet down to the green line. Hold {ATTACK} to swing, and don\'t go too deep$(li)$(l)Weld$() the two halves. Go slowly along the seam till it\'s green all the way$(li)$(l)Dunk$() it in water, and hold the torch on any '
         'bubbles$(br2)If there aren\'t any, somebody\'s good at this.'),
    image('own_tank_making', 'Slow and steady.'),
    text(f'$(l)Making handlebars:$()$(li)$(l)Bend$() them: hold {ATTACK} and let go a little past the green line, as they $(l)spring back$(). The right side has to match the left$(li)$(l)Wire$() them: hold to push the wires in, and steer them round the bends$(br2)'
         'A steady hand makes better ones, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you.'),
    text('Tanks and handlebars fit any custom motorcycle, yours or not. Painted ones take dyes, stripes, ' + L('custom/wraps', 'wraps') + ' and badges, and either can be ' + L('custom/plating', 'plated') + '.$(br2)$(l)Copy$() and $(l)Paste$() share designs, as they do at '
         'the Frame Table.'),
    image('own_bikes', 'Somebody\'s, all of them.'),
], sort=13)

entry('custom', 'own_bodywork', 'Fairings and Saddles', 'reikocars:fairing_handmade', [
    text(f'The {I("motorcycle_bench")} has five tabs. Two of them are for ' + L('custom/own_bikes', 'tanks and handlebars') + ', and with the rest you make what goes over a motorcycle: a $(l)fairing$() in front, a $(l)tail$() or a rear fender behind, and a $(l)saddle$() '
         'to sit on.$(br2)They bend to fit any custom motorcycle, yours or not.'),
    image('own_fairing', 'Drag it till the wind likes it.'),
    text('$(l)Drag the dots:$() yellow is its top, blue its side and green how far down it goes. Hold Shift to move a whole row. $(l)Page$() has the rest of what there is to pick: vents, windscreens, stripes, race numbers, fabrics, studs, fringe and more.$(br2)There are 25 to start from.'),
    text('$(l)Fairings$() hide you and the engine from the $(l)wind$(), so the bike goes faster. Long, narrow ones do that best.$(li)A closed one keeps the engine\'s $(l)heat$() in. Give it vents$(li)Bolted to the $(l)handlebars$(), it turns with them, and a heavy one slows you down in corners$(li)A $(l)beak$() '
         'helps off the road'),
    image('own_bodywork_bikes', 'Quack.'),
    text('$(l)Tails$() are either a pointed $(l)cowl$() behind the seat, which the wind likes, or a $(l)fender$() around the wheel, with bars to hold it up, or a hoop to lean on. The taillight and the license plate move with them.'
         '$(br2)$(l)Saddles$() that are slim and firm and don\'t slip help you in $(l)corners$(). Thick soft ones are quicker over $(l)rough ground$(), and heavier. On coil springs you sit high up. Short ones and ones with a hump have no room for a passenger.'),
    text(f'$(l)Making a fairing or a tail:$()$(li)$(l)Roll$() the sheet between two wheels: hold {ATTACK} and keep moving, up to the green line$(li)$(l)Cut$() it out, one click a bite$(li)$(l)Warm$() the screen, all of it at once, till it drops over the mold$(li)$(l)Fasten$() it: let go after a quarter of a turn$(br2)'
         'Stop while the wheels are shut and there\'s a ridge in it.'),
    image('own_fairing_making', 'Back and forth.'),
    text(f'$(l)Making a saddle:$()$(li)$(l)Grind$() the foam down to the green line$(li)$(l)Sew$() the cover: hold {ATTACK} and steer. It gets faster the longer you hold$(li)$(l)Pull$() it tight and click in the green to tack it down$(br2)Tired of the cover? A roll from the {I("sewing_machine")} goes over it, as on any seat.'),
    image('own_saddle_making', 'Steady...'),
    text('A steady hand makes better ones, as far as your rank in ' + L('custom/machine_shop', 'the Machine Shop') + ' lets you.$(br2)Painted ones take dyes, stripes, ' + L('custom/wraps', 'wraps') + ' and badges, and metal ones can be ' + L('custom/plating', 'plated') + '. Lights ' + L('custom/own_lights', 'you\'ve made') + ' go on them too. $(l)Copy$() and $(l)Paste$() share designs.'),
], sort=13)

entry('custom', 'bike_suspension', 'Forks and Bike Shocks', 'reikocars:bikeshocks_reservoir', [
    text(f'A motorcycle rides on its $(l)fork$() in front and its $(l)shocks$() behind. Some forks have knobs. For shocks you can pick, start with a {I("swingarm_dual")} or a {I("swingarm_linkage")}, and bolt '
         f'on a pair, or one.$(br2)Or make either yourself, at a {I("spring_bench")}, as in ' + L('custom/own_springs', 'Springs of Your Own') + '.'),
    image('bike_shocks', 'Yellow, and proud of it.'),
    text(f'$(l)Clicking them round:$() hold a {I("shock_spanner")} and click {USE} on the motorcycle.$(li)$(l)Preload$() sets how high it sits$(li)$(l)Going in$() is how hard it is to push down$(li)$(l)Coming out$() is how slowly it comes back$(br2)The '
         'mouse wheel turns them too. It works on cars with adjustable shocks as well.'),
    image('bike_clicks', 'Too low. Wind it up a bit.'),
    text('$(l)Sag$() is how far it sinks with you on it. About a third is right. Sits too low? Wind up the preload. Too high? Let it out. If the knob runs out first, it wants another spring.$(br2)Set up right at both ends, a motorcycle holds on '
         'better in corners, and nothing is left to luck.'),
    text('$(l)Watch it move:$() the fork $(l)dives$() when you brake, and the back $(l)squats$() when you pull away. Soft ones do it more. In the air, both come out all the way.$(br2)A $(l)long fork$() lifts the front: fine on a chopper, but slower to turn. '
         '$(l)Long shocks$() give the back wheel more room over rough ground. $(l)Low ones$() bring the seat down.'),
    image('bike_forks', 'A long way up, and a long way out.'),
], sort=13)

entry('custom', 'toys', 'Off-Road Toys', 'reikocars:quad_frame', [
    text('$(l)Quads$(), $(l)go-karts$(), $(l)dune buggies$() and ' + L('custom/snowmobiles', 'snowmobiles') + ' go together as a ' + L('custom/bikes', 'custom motorcycle') +
         f' does.$(br2)Press $(l)Off-Road Toys$() at the top of the {I("parts_bench")}: $(l)9 frames$(), and parts of their own. A motorcycle\'s engines, gearboxes, bars, '
         'gauges and mirrors go on them too.'),
    image('toys_sand', 'A sand rail, and what comes out behind.'),
    text('$(l)In front:$() a pair of $(l)arms$(), or a kart\'s spindles, holds the brakes, wheels and tires. The $(l)steering column$() holds the bars or the wheel.$(br2)'
         '$(l)Behind:$() a $(l)swingarm$(), trailing arms or a live axle, and a chain, a shaft or $(l)four-wheel drive$().$(br2)Noses, tails, fenders and seats '
         'each go on one sort. Their tooltips say which.'),
    image('toys_quads', 'A quad, a rail, a beach buggy and a hauler.'),
    text('$(l)Quads$() climb, and lift their front wheels. With a $(l)Utility Quad Tail$() they pull a ' + L('custom/trailers', 'trailer') + '.$(br2)$(l)Karts$() turn quicker than '
         'anything, on a road. On grass they slide.$(br2)$(l)Buggies$() carry their engine behind. $(l)Sand Scoop Tires$() dig in where others spin. For a Sand V8, '
         'fit the Twin Buggy Fuel Pumps and the Twin-Fan Buggy Radiator.'),
    image('toys_karts', 'An inch off the ground, or a foot.'),
], sort=13)

entry('custom', 'snowmobiles', 'Snowmobiles', 'reikocars:sled_frame', [
    text('A snowmobile has $(l)skis$() with $(l)runners$() under them where front wheels would be, and one $(l)skid frame$() and one $(l)snow track$() behind. '
         'The rest is an ' + L('custom/toys', 'off-road toy') + '\'s.$(br2)A trail sled seats two. A mountain sled is longer in the track, for deeper snow.'),
    image('toys_snow', 'It doesn\'t sink.'),
    text('$(l)On snow and ice$() it goes flat out, and stays on top however deep it is.$(li)On grass it does half that$(li)On roads and stone, a third$(br2)Powder skis, '
         'a long skid frame and a $(l)Powder Paddle Track$() float best. $(l)Carbide$() and $(l)ice$() runners steer best on ice.'),
    text('$(l)On water:$() get to it at over 22 mph, stay on the gas, and it $(l)skims$() right across. Under 15 mph it goes down.$(br2)The dashboard shows how fast you '
         'are. Don\'t stop to look at the fish.'),
    image('toys_lake', 'Don\'t let off.'),
], sort=13)

TOY_TEXT = {
    'quad_frame': 'Four fat tires and a saddle',
    'utility_quad_frame': 'Racks, a seat for a friend, and a hitch',
    'kart_frame': 'An inch off the ground, with no springs',
    'yard_kart_frame': 'For any small engine',
    'crosskart_frame': 'A kart with a cage and long legs',
    'sandrail_frame': 'All tube, with a big engine behind',
    'beach_buggy_frame': 'Short, round, and for four',
    'sled_frame': 'Two skis and a track, for two',
    'mountain_sled_frame': 'Narrow and light, for deep snow',
}

entry('custom', 'toy_frames', 'Off-Road Frames', 'reikocars:sandrail_frame', [
    text('What a frame is decides what goes on it. $(l)Quads$() and $(l)sleds$() are ridden astride, with bars. In $(l)karts$() and $(l)buggies$() you sit down '
         'inside, behind a wheel.$(br2)The biggest engine bay\'s the sand rail\'s.'),
] + [
    entity(frame, scaled(*DIMS[frame])[0] * 1.2, f'$(l){len(FRAMES[frame]["seats"])}$() seat{"s" * (len(FRAMES[frame]["seats"]) > 1)} · engine bay '
           f'$(l)size {FRAMES[frame]["bay"]}$()$(br){about}', scaled(*DIMS[frame])[1]) for frame, about in TOY_TEXT.items()
], sort=13)

# -- Custom trailers and what trucks work with --

entry('custom', 'trailers', 'Building a Trailer', 'reikocars:tandem_trailer_frame', [
    text(f'A $(l)custom trailer$() goes together as a ' + L('custom/building', 'custom car') + ' does. The frames and parts are on the Trailers tab '
         f'of the {I("parts_bench")}. Put a frame down, hold a part up to it, click {USE} where the ghost\'s green, and do its bolts up.$(br2)'
         'There are $(l)6 frames$() and 64 parts, and it takes the same rims and tires as a car. Or ' + L('custom/own_trailers', 'draw a frame of your own') + '.'),
    image('trailer_stages', 'From a bare frame to a stock trailer.'),
    text('$(l)To roll,$() it needs a $(l)coupler$(), a $(l)jack$() or legs, and an $(l)axle$() (the big frames two) with a rim and a tire at each end. '
         'The panel lists what\'s left, and says when it\'s $(l)Ready for the road$().$(br2)Then lay a $(l)deck$(), and put on it what you '
         'like: sides, a gate, a top, fenders, lights, brakes.'),
    text(f'$(l)Hitching:$() back up to it and press {K("hitch")}, as with any trailer. Three frames go on a $(l)tow ball$(). A gooseneck goes on a '
         '$(l)fifth wheel$(), which a pickup can have too. A semi trailer and a lowboy take a semi truck, or a custom hauler with a '
         + L('custom/tow_gear', 'fifth-wheel hitch') + '.$(br2)A better jack lets you hitch from further off.'),
    text('$(l)Weight:$() a trailer\'s as hard to pull, and to stop, as it\'s heavy. The panel says how much it carries, and what gives out first: '
         'its axles, its coupler or its deck.$(br2)Put on more, and it drags, sways and wears out fast. $(l)Trailer brakes$() stop it for you.$(br2)'
         'Loose bolts shake looser, and what they hold falls off.'),
    image('trailer_load', 'A roadster on a tandem.'),
], sort=14)

entry('custom', 'own_trailers', 'A Trailer of Your Own', 'reikocars:tandem_trailer_frame', [
    text(f'A {I("frame_table")} does trailers too. Click the arrow by $(l)Kind$() till it says $(l)Trailer$(), or use a trailer\'s blueprint on it.$(br2)You draw how it runs: its $(l)edge$() from above, and its $(l)floor$() and its $(l)roof$() '
         'from the side. Every deck, side, roof, gate and fender at the Parts Bench bends to fit.'),
    image('own_trailer_draw', 'Yellow\'s the floor, and blue\'s the roof.'),
    text('$(l)Start$() with one of nine and press $(l)Lay It Out$(): a teardrop, a V-nose, a drop center and more. Or press $(l)Surprise$().$(br2)$(l)The tools:$()$(li)$(l)Move$(): drag a dot, a line, a wheel, or the arrows at each end$(li)$(l)Dot$(): '
         'puts one more on a line$(li)$(l)Bend$(): makes a dot round, or a corner$(li)$(l)Rub out$()$(br2)Side and Top are for drawing. $(l)3D$() is for looking.'),
    text('$(l)Hitch:$() a $(l)tow ball$(), a $(l)gooseneck$() that goes up over a pickup\'s bed, or a $(l)fifth wheel$() under its front.$(br2)$(l)Axles:$() one to four, with wheels as big as you like. $(l)Beside$() the bed, the floor can be low. $(l)Under$() it, '
         'the bed can be as wide as the road allows, and have double tires.$(br2)$(l)Metal:$() four sizes of rail, three metals, and powder coat in any dye\'s color.'),
    image('own_trailer_top', 'From above: its edge, and its axles.'),
    text('$(l)Test$() shows how much of a load hangs on the hitch. Keep it in the green.$(br2)$(l)Too little$(), and the trailer sways behind you. $(l)Too much$(), and it carries less. $(l)Balance It$() moves the axles to the right place, and $(l)Make It Fit$() '
         'mends whatever else is wrong.$(br2)Long beds on thin rails bend. Thicker ones bear more, and weigh more.'),
    image('own_trailer_test', 'Eighteen percent. Just right.'),
    text('Press $(l)Cut the Tubes$(), set the frame down and weld every joint: they glow till they\'re done. ' + L('custom/welding', 'Cutting and Welding') + ' says how. Then ' + L('custom/trailers', 'build it up') + ' as you would any trailer.$(br2)What you drew is what you get. '
         'A tall roof holds more, a pointed front is easier to pull, and what you load stands on the floor however it slopes.'),
    image('own_trailer_weld', 'Seven to go.'),
    text('$(l)Copy$() and $(l)Paste$() share a design. A ' + L('custom/blueprints', 'Blueprint') + ' keeps the whole trailer, with its parts and its paint. Any custom trailer goes on one now, drawn or not.$(br2)Changed your mind? Use the bare frame on the table, and it comes apart '
         'into tubes again.'),
    image('own_trailers', 'Six that somebody\'s drawn already.'),
], sort=15)

entry('custom', 'trailer_parts', 'What Trailers Carry', 'reikocars:side_box', [
    text(f'$(l)Things:$() click {USE} on it to open it. A bare deck holds a little, rails and stakes more, and a grain body or a closed one the '
         'most: up to 6 rows. A toolbox or a ladder rack adds one.$(br2)Whatever isn\'t closed or under a tarp can $(l)bounce out$() on rough '
         'ground.'),
    text('$(l)Fluids:$() a tank body holds 32 buckets on a tandem, and more on a longer frame. It works as the Tanker Trailer\'s does.$(br2)'
         f'$(l)Gates:$() click {USE} on one to open or shut it. Closed bodies take doors, a roller door or a ramp door.'),
    text('$(l)Animals:$() stock or mesh sides with a gate make pens. Lead them up, or click with them on their leads, as with a '
         + L('trailers/livestock', 'livestock trailer') + '.$(br2)The longer the trailer, the more pens: up to 6.'),
    image('trailer_animals', 'Room for their heads, too.'),
    text(f'$(l)Vehicles:$() with a deck and a $(l)ramp$() on the back, drive up behind it, lined up, and press {K("hitch")}. {K("hitch")} again from its '
         f'driver\'s seat drives it off. It takes whatever\'s short and narrow enough, one behind another, even machines.$(br2)If it won\'t drive, park it '
         f'behind the ramp and click {USE} on a $(l)Loading Winch$() on the tongue.'),
    text('$(l)Axles$() and what they\'re like: a beam axle is cheap and hard. Coils, torsion and air ride soft, so less bounces out and comes '
         'loose. A heavy one bears the most.$(br2)$(l)On the tongue:$() a spare that goes on by itself, a toolbox, a winch, a headboard, a '
         'generator that charges what\'s towing it, or two bottles of propane. Drive carefully.'),
], sort=15)

entry('custom', 'winches', 'Winches', 'reikocars:winch_electric', [
    text('A $(l)pickup$(), an $(l)off-roader$(), a $(l)hauler$() and a $(l)van$() have places for what a truck works with: a winch, a plow, tow gear and a light bar, on the '
         f'Add-Ons tab of the {I("parts_bench")}. They go on like any part, and are bolted on.$(br2)A $(l)winch$() pulls cars out of ditches, or '
         'your truck out of one.'),
    text(f'$(li)With empty hands, click {USE} on the winch to take its hook.$(li)Walk it over and click {USE} on a car, a trailer or a block.$(li)Click {USE} on the '
         f'winch to reel in, and again to stop. At the wheel, {K("winch")} does it.$(li)Sneak and click to let the hook go.$(br2)Hooked to a block, or to something '
         'much heavier, it\'s the truck that moves.'),
    image('addon_winch', 'Backwards, but out.'),
    text('$(li)$(l)Hand-cranked:$() 12 blocks of rope. Each click\'s a turn of the handle$(li)$(l)Electric:$() 20 blocks, off the battery$(li)$(l)Synthetic rope:$() '
         '30 blocks, and quickest$(li)$(l)Hydraulic:$() pulls twice as much, off the running engine$(li)$(l)Recovery:$() 32 blocks, and pulls '
         'machines$(br2)Too heavy? It says what it weighs, and what the winch pulls.'),
], sort=16)

entry('custom', 'plows', 'Snow Plows', 'reikocars:plow_straight', [
    text(f'Fit a $(l)plow$() to a truck\'s nose. At the wheel, {K("hitch")} lowers it and raises it. Drive, and it clears the snow ahead and throws it '
         'on a bank beside the road. With it down, the truck\'s about a third slower.$(br2)It leaves alone what you\'re not allowed to break.'),
    image('addon_plow', 'Three blocks at a time.'),
    text('$(li)$(l)Timber:$() two blocks wide, and only for a dusting$(li)$(l)Snow plow:$() three wide, thrown right$(li)$(l)V-plow:$() through deep '
         'drifts, half to each side$(li)$(l)Box plow:$() keeps it all, as snowballs in the back of the truck$(li)$(l)Highway plow:$() rolls it up and '
         'throws it five blocks'),
    image('addon_v_plow', 'A V-plow, for the deep stuff.'),
], sort=17)

entry('custom', 'tow_gear', 'Tow Gear and Lights', 'reikocars:tow_hook', [
    text(f'$(l)Tow gear$() goes on the back. Back up to a car or a trailer and press {K("hitch")}; again lets it go.$(li)$(l)Receiver hitch:$() a tow ball$(li)'
         '$(l)Hook and strap:$() pulls a car along on its own wheels$(li)$(l)Tow crane$() and $(l)tow boom:$() lift it by its front, as the '
         + L('care/towing', 'wrecker') + ' does. They need a bed or a flatbed$(li)$(l)Fifth-wheel hitch:$() for goosenecks, and on a hauler for semi trailers'),
    image('addon_wrecker', 'A tow boom on a hauler.'),
    text(f'A $(l)light bar$() goes on the roof. {K("siren")} at the wheel switches it, or click {USE} on it with empty hands. It lights the road much '
         'further off than headlights do, for real, so nothing spawns there.$(br2)LED, curved, round and searchlights run on the battery, and will '
         'flatten it with the engine off. $(l)Barn lanterns$() don\'t. The $(l)amber$() one flashes.'),
    image('addon_lights', 'Rally lamps.'),
], sort=18)

# -- Big rigs and buses --

entry('custom', 'rigs', 'Big Rigs', 'reikocars:long_nose_frame', [
    text('Three frames are for hauling: the $(l)Day Cab$(), the $(l)Long-Nose$() and the $(l)Cabover$(), which sits right on its engine. They go together '
         'like any ' + L('custom/building', 'custom car') + ', with parts of any sort, and take the biggest engines there are.$(br2)Or ' + L('custom/own_rigs', 'draw your own') + '.'),
    image('rigs_three', 'A cabover, a long-nose and a day cab.'),
    text('To pull a ' + L('trailers/semis', 'semi-trailer') + ', give it a $(l)Fifth-Wheel Hitch$(), from the ' + L('custom/tow_gear', 'Add-Ons') + ' tab. It stands '
         'on a $(l)Bare Rig Deck$() or a flatbed. Back up under the trailer and press ' + K('hitch') + '.$(br2)Long-haul springs, a 13-speed and a big '
         'diesel all pull harder.$(li)$(l)Saddle Tanks$() hang under the doors.'),
    text('$(l)Sleepers$() go behind the cab of the long-nose and the cabover. Park, and at night ' + USE + ' on one to get into bed, as in a camper. You wake up '
         'beside it, and that\'s where you\'ll respawn.$(br2)There are six, from a bunk and a lamp to a $(l)Studio$() with its own front door. The tall ones sleep '
         'two, and all of them hold cargo.'),
    image('rigs_bunk', 'Home, for tonight.'),
    text('$(l)Chrome:$() stacks up past the roof, cut off at a slant or curved back at the top; a visor, a bumper down to the road, marker lights and air '
         'cleaners like milk churns. Most of it fits a pickup as well.$(br2)$(l)Horns:$() trumpets on the roof carry four times as far as a car\'s. Train '
         'Horns carry eight.'),
], sort=24)

entry('custom', 'buses', 'Buses', 'reikocars:school_bus_frame', [
    text('A $(l)School Bus Frame$() seats 14 and has its engine out in front. A $(l)Coach Frame$() seats 16, flat-nosed, with its engine in the back. Give either a '
         'big diesel and a Bus Automatic.$(br2)They run ' + L('services/bus_stops', 'routes') + ' for fares, as a City Bus does.'),
    image('rigs_buses', 'Mind the doors.'),
    text('Everyone gets on by the $(l)front door$(), on the right. From the driver\'s seat ' + K('door') + ' opens and shuts it. It opens by itself at a bus stop on your '
         'route.$(li)A $(l)Stop Arm$() swings out while it\'s open, and warning lights flash$(li)A $(l)Destination Sign$() shows your route and the next stop. Off a '
         'route, it shows the name you gave the bus with a name tag'),
], sort=25)

# -- Vans, trucks and buses to live in, or to sell lunch out of --

entry('custom', 'campers', 'Campers', 'reikocars:bed_platform', [
    text('Live in a ' + L('custom/building', 'custom car') + ' you built. You need somewhere to put a home:$(li)a $(l)van$(), with its own back on$(li)a $(l)pickup$(), hauler or day cab, '
         'with a $(l)Camper Box$() or a $(l)Step-Van Box$() behind the cab$(li)a $(l)bus$()$(br2)Then fill it from the $(l)Campers$() tab: a bed at the back, a kitchen '
         'on the left, cupboards on the right.'),
    image('campers_camp', 'Out for the weekend.'),
    text(f'With empty hands, click {USE} on:$(li)the $(l)bed$() at night, parked, to sleep. You\'ll respawn beside it$(li)the $(l)kitchen$() or the $(l)cupboards$() to open them$(li)the '
         f'$(l)awning$() to roll it out, with two chairs. Click a chair to sit. Sneak and click rolls it up$(br2)Drive off and it packs itself up.'),
    image('campers_inside', 'Everything and the kitchen sink.'),
    text('A $(l)kitchen$() cooks what a smoker does, on any furnace fuel, even on the road. Set it to $(l)keep cooking$() and it takes raw food and fuel from the cupboards, and '
         'puts back what\'s done.$(br2)A Barrel Smoker does six at a time, slowly. Twin Fryers are the quickest.'),
    image('campers_screen', 'Dinner\'s on.'),
    text('Everything adds storage, and it\'s all one big cupboard.$(br2)$(l)Bunk Beds$() sleep two, where the roof\'s high enough.$(br2)A $(l)bus$() has room for one thing more: a '
         '$(l)Diner Booth$() with two more seats, a $(l)Wood Stove$() that heals whoever\'s near while you\'re parked, or a $(l)Workbench$() to craft at.'),
], sort=30)

entry('custom', 'food_trucks', 'Food Trucks', 'reikocars:burger', [
    text('A food truck is a ' + L('custom/campers', 'camper') + ' with a $(l)serving counter$() in its right side. A $(l)menu board$() beside it writes itself, and there\'s a giant '
         'burger, taco or coffee for the roof.$(br2)Everything it sells comes out of its cupboards.'),
    image('food_truck', 'Lunch.'),
    text(f'$(li)Fill the cupboards$(li)Park, and click {USE} on the counter to open up$(li)Click it again for the prices. Pick a food, type a price, and it\'s on the menu$(li)Sneak and '
         'click to close$(br2)A counter has room for four, six or nine things.'),
    image('food_truck_prices', 'Nine things on the menu.'),
    text(f'$(l)Players$() click {USE} on the counter and pay with cash or by card, straight to you.$(br2)$(l)Villagers$() nearby walk over by day, one at a time, and each eats once '
         'or twice a day. They pay more for what fills them up more, and nothing that costs too much. The prices screen says what they\'d pay.'),
    image('food_truck_coffee', 'Coffee first.'),
    craft('burger', 'hot_dog'),
    craft('taco', 'pizza_slice'),
    craft('fries', 'fish_and_chips'),
    craft('donut', t='$(l)Coffee$() is cocoa beans, roasted in any kitchen or smoker. A $(l)Coffee Bar$() does it three times as fast. It makes you quicker on your feet and at work for a '
          'minute and a half.'),
], sort=31)

# -- A long way from anywhere --

entry('custom', 'expeditions', 'Expedition Rigs', 'reikocars:roofext_tent', [
    text('For trips where there\'s no road, no pump and no bed. The $(l)Expedition$() tab of the Parts Bench has tents, snorkels, racks for cans, water tanks and kitchens in '
         'drawers. They go on nearly any ' + L('custom/building', 'custom car') + '; wagons, vans and pickups take the lot.$(br2)An $(l)Expedition Kit$() has one of each in it.'),
    image('trip_camp', 'Nobody for miles.'),
    text(f'$(l)Rooftop tents:$() park, and click {USE} with empty hands to pitch it. Click it again at night to climb up to bed. You\'ll respawn at the foot of the ladder.$(br2)Sneak and '
         'click packs it. Drive off and it packs itself.$(br2)The canvas one goes on any hard roof. The rest are as long as you are, and want a long roof or a pickup\'s bed. The '
         '$(l)Family Tent$() sleeps three.'),
    image('trip_tent', 'Breakfast in bed is up to you.'),
    text(f'$(l)Drawer kitchens$() slide out over the tailgate. Click {USE} on one to pull it out, and again to cook, as in a ' + L('custom/campers', 'camper') + '. Sneak and click slides it '
         'in, and nothing cooks in a shut drawer.$(li)Two have a $(l)sink$(): click it with a bucket$(li)A $(l)Fridge Slide$() is three rows of storage$(li)$(l)Tool Drawers$() have a '
         'workbench'),
    image('trip_drawer', 'Three rings and a sink.'),
    text(f'$(l)Water tanks$() hold 6 to 24 buckets. Fill one with a bucket or a Jerry Can, anywhere on the car. Click {USE} on the tank with a bucket, a bottle or a can to get some '
         'out.$(li)Sneak and click a $(l)Roof Shower Tube$() for a shower. It puts you out, cures what ails you and heals you a little$(li)A $(l)Steel Tank and Pump$() fills itself in a '
         'river, and tops up your ' + L('custom/climate', 'radiator') + '. It feeds a fire hose too'),
    craft('expedition_kit'),
], sort=32)

entry('custom', 'deep_water', 'Rivers and Jerry Cans', 'reikocars:jerry_can', [
    text('An engine breathes air. Drive a custom car into water that\'s $(l)over its hood$() and it breathes that instead: it stops, and it\'s the worse for it.$(br2)Hold the gas to '
         '$(l)creep out$() on the starter, while the battery lasts. Ten seconds out of the water and it\'s dry again.$(br2)Electric cars don\'t mind, and nor does anything with a '
         + L('custom/hulls', 'hull') + '.'),
    image('trip_river', 'Up to the windows, and still running.'),
    text('A $(l)snorkel$() lets it breathe from up at the roof, and it wades faster. Whoever\'s in it has air, too, under a proper roof.$(br2)The off-road panel shows how deep you '
         'are. The white line is as deep as it goes.$(li)$(l)Deep-Wading$() stands a block taller$(li)$(l)Cyclone$() keeps dust out, so the '
         + L('care/servicing', 'air filter') + ' lasts'),
    craft('jerry_can', t=f'Holds four buckets of $(l)gasoline$(), $(l)diesel$() or $(l)water$(). Click {USE} on a pond to fill it, or buy fuel in it at a ' + L('fuel/pumps', 'pump') + '. Click a car '
          'to pour it in.'),
    text(f'$(l)Racks$() on the back hold one to four cans, and anyone can see what\'s in them by their color.$(li)Click {USE} on one with a can to hang it there$(li)Click it with empty '
         'hands to take a can$(li)Sneak and click to pour the right fuel straight into the car$(br2)They swing out of the way of the back doors.'),
    image('trip_cans', 'Red\'s gasoline, yellow\'s diesel, blue\'s water.'),
], sort=33)

entry('custom', 'service_trucks', 'Mobile Workshops', 'reikocars:rear_service', [
    text('A truck that brings the garage to the breakdown. The $(l)Workshop$() tab of the Parts Bench has 23 parts for it. Start with a $(l)Service Body$(), on a pickup, a heavy hauler, a '
         'van\'s frame, a monster truck or a big rig: the rest stands on that.$(br2)Park, and click things to use them. Drive off and it all packs itself away.'),
    image('shop_breakdown', 'Help\'s here.'),
    craft('workshop_kit'),
    text(f'$(l)Parts drawers$() sort whatever\'s in the truck. Click {USE} on them for a tab for each sort of thing, a search, and a button that puts away every part you\'re carrying.$(br2)$(l)The '
         'workbench$() folds down off the tail. Click it again and it\'s a ' + L('custom/building', 'Parts Bench') + ' that takes what it needs from the drawers.'),
    image('shop_drawers', 'Everything in its place, for once.'),
    text('$(l)Air:$() click a compressor to start it. Near the truck, one turn of your wrench does two bolts, or three, and soft tires fill up.$(br2)$(l)Welder:$() click it to mend cars near by, '
         'as at a ' + L('care/repair_bench', 'Repair Bench') + ', with the parts in the drawers. It\'s free for the truck\'s owner; others pay. Sneak and click to start a car with a '
         '$(l)flat battery$().'),
    text('$(l)Fuel Transfer Tank:$() fill it with buckets, cans or a pipe. Click it with empty hands and it fills up the nearest car.$(br2)$(l)Lube Reels$() change the nearest car\'s oil and top up '
         'its ' + L('custom/climate', 'coolant') + ', with Motor Oil from the drawers.$(br2)$(l)Work lights$() light up the ground round the truck. They run off its battery.'),
    image('shop_night', 'The night shift.'),
], sort=34)

entry('custom', 'truck_cranes', 'The Truck\'s Crane', 'reikocars:crane_electric', [
    text(f'Click {USE} on the crane to take its $(l)hook$(). Walk over to a car and click that. The panel says what you\'ll get: the whole car, or just its engine.$(br2)A $(l)car$() goes up a '
         'block, and you can do all to it that you can on a ' + L('custom/workshop', 'Car Lift') + '. Click the crane to bring it down. The truck stays put for as long.'),
    image('shop_crane', 'One good car, slightly used.'),
    text('$(l)Engines$() that have been undone come out as they do with an ' + L('custom/workshop', 'Engine Hoist') + '. Swing it into another car, or onto an Engine Stand. Click the crane to leave '
         'it hanging, or sneak and click to put it away in the drawers.$(br2)To lift the whole car when its engine\'s loose, hold ' + K('key.sneak') + '.'),
    image('shop_engine', 'It only looks easy.'),
    text('$(li)$(l)Hand-Cranked:$() engines only, and no battery needed$(li)$(l)Electric:$() 1,900 kg, which is most cars$(li)$(l)Telescopic:$() 3,600 kg, and it reaches further$(li)$(l)Knuckle '
         'Boom:$() 9,000 kg. Anything with wheels'),
], sort=35)

# -- Monster trucks, tracks, hulls and jets --

entry('custom', 'hot_rods', 'Rods and Lowriders', 'reikocars:highboy_frame', [
    text('A $(l)Highboy Frame$() has a nose as narrow as its grille, all four wheels out in the open, and room for any engine. Leave the hood off: the engine '
         '$(l)rocks$() on its mounts as you blip the gas.$(br2)Give it a $(l)Deuce$() or a $(l)Track-Nose Front End$(), a $(l)Dropped Axle$() and '
         '$(l)Lakes Pipes$(), and ' + L('custom/welding', 'chop its roof') + '.'),
    image('rods_bucket', 'A T-bucket. Not much car, a lot of engine.'),
    text('A $(l)Lowrider Frame$() is long, wide and low, with two long doors. It wants $(l)Skirted Fenders$(), a $(l)Toothy Grille$(), a '
         '$(l)Continental Kit$() behind and $(l)Knock-Off Wire Wheels$() with a hundred spokes.$(br2)Put it on ' + L('custom/hydraulics', 'hydraulics') +
         ', with a rack of ' + L('custom/hopping', 'pumps') + ' in the trunk.'),
    image('rods_low', 'Candy, gold leaf and a hundred spokes.'),
    text('All of it goes on other frames too, and other parts on these.$(br2)$(l)Hood ornaments:$() there are nine, from a ram to an ender dragon. They '
         'go on nearly any nose.$(br2)$(l)Carburetors$() by threes and a $(l)Bug Catcher Scoop$() stand up through the hood, or where it was.$(br2)To '
         'finish it off, ' + L('custom/pinstriping', 'pinstripe') + ' it.'),
], sort=19)

entry('custom', 'emergency', 'Emergency Vehicles', 'reikocars:police_kit', [
    text('Any custom car can be a $(l)police car$(), an $(l)ambulance$(), a $(l)fire truck$() or a $(l)tow truck$().$(br2)The quickest way is a $(l)kit$(): right-click '
         'the box to open it, and bolt on what\'s inside. Or pick from the $(l)Emergency$() tab of the Parts Bench: 34 parts, some only for trucks.'),
    image('duty_lights', 'Everybody\'s here.'),
    craft('police_kit', 'ambulance_kit'),
    craft('fire_kit', 'tow_kit'),
    text(f'Tap {K("siren")} for the $(l)flashing lights$(). Hold it for the $(l)siren$(), and hold it again to stop. {K("horn")} changes its tune.$(br2)Animals and '
         'villagers get out of the way of a siren. Dye the left or the right of a light bar to give each its own color.$(br2)Both can be wired to '
         f'{L("custom/wiring", "switches")} too.'),
    text('$(l)Radar$() shows how fast whatever\'s ahead and behind is going. A $(l)Plate Reader$() reads plates as well. It beeps at a car that\'s due for a tow, or a '
         'driver who hasn\'t a license.$(br2)$(l)Lettering$() is a part like any other: unbolt it, and it\'s only a car.'),
    image('duty_radar', 'Somebody\'s in a hurry.'),
], sort=26)
entry('custom', 'fire_engines', 'Building a Fire Engine', 'reikocars:gun_deck', [
    text('A water gun needs a $(l)pump$() with a tank. A $(l)Skid Pump$() drops into a pickup\'s bed or onto a flat deck, and holds 40 buckets. A $(l)Midship Pump$() holds '
         '120, and stands in a $(l)Fire Pumper Body$() on a truck.$(br2)Fill it like a '
         f'{L("services/fire", "Fire Truck")}: stop by a hydrant or open water, or use a bucket.'),
    image('duty_gun', 'It throws water 37 blocks.'),
    text(f'$(l)The water gun:$() sit up front and press {K("hitch")} to take it. Look where you want the water, and hold {ATTACK}. It works out how high to aim. '
         f'{K("hitch")} again lets go.$(br2)It works from beside the driver too, so one can drive while the other sprays. A $(l)Fire Hose$() runs off the same '
         'pump. Fires you put out pay firefighters.'),
], sort=27)
entry('custom', 'stretchers', 'Stretchers and Cells', 'reikocars:rescue_stretcher', [
    text(f'$(l)Stretchers$() go in a wagon, a van, a pickup or an Ambulance Box. Click {USE} on one to load whoever\'s nearest, on a lead or not. Hold {K("key.sneak")} as '
         'you do to lie down yourself.$(br2)Patients get half a heart back every two seconds. On $(l)Life Support$() it\'s a heart a second, and it cures '
         'poison and hunger.'),
    image('duty_stretcher', 'Mind the bumps.'),
    text(f'A $(l)First Aid Locker$() fits any car. It slowly heals everyone aboard, and clicking {USE} on it gets you a bandage.$(br2)A $(l)Holding Cell$() holds mobs '
         'you want kept: pillagers, zombies, whoever. The sun doesn\'t burn them in it. Click it again to let them out. Players can always sneak to get out.'),
    image('duty_cell', 'Here till further notice.'),
], sort=28)
entry('custom', 'wreckers', 'Building a Tow Truck', 'reikocars:tow_rotator', [
    text(f'Back up to a car and press {K("hitch")}. What happens depends on the truck:$(li)A $(l)Wheel Lift$() picks up its front from underneath. It goes under any rear '
         'body$(li)A $(l)Rotator Boom$() lifts anything: trucks, buses, even other tow trucks$(li)A $(l)Rollback Deck$() winches the whole car up and carries it'),
    image('duty_wheel_lift', 'Home, on two wheels.'),
    text(f'A car on a $(l)Rollback Deck$() has no wheels on the ground, so it doesn\'t matter if it has any. The deck is as long as a car, and only goes on the longest '
         f'big rigs.$(br2)Press {K("hitch")} again to let the car down behind. The $(l)Amber Arrow Bar$() points the traffic round you while you work.'),
    image('duty_rollback', 'All aboard.'),
], sort=29)
FARM_TEXT = {
    'garden_tractor_frame': 'For lawns, gardens and snow',
    'row_crop_frame': 'Tall and narrow; can have three wheels',
    'utility_tractor_frame': 'Does everything, and lifts',
    'field_tractor_frame': 'For the widest tools and the biggest engines',
    'combine_frame': 'Harvests five blocks wide',
}

entry('custom/farm', 'tractors', 'Building a Tractor', 'reikocars:row_crop_frame', [
    text('A $(l)custom tractor$() goes together by hand, as a ' + L('custom/building', 'custom car') + ' does. There are five frames and over 120 parts for them, on the '
         '$(l)Tractors$() side of the Parts Bench.$(br2)It takes a car\'s $(l)engine$() too, with its turbos and whatever else you\'ve built, and its battery, pump and radiator. '
         'The biggest ones only fit the biggest frames.'),
    image('farm_all', 'Something for every field.'),
] + [
    entity(frame, scaled(*DIMS[frame])[0], f'Engine bay $(l)size {FRAMES[frame]["bay"]}$()$(br){about}', scaled(*DIMS[frame])[1],
           'Combine Harvester' if frame == 'combine_frame' else name(frame).removesuffix(' Frame')) for frame, about in FARM_TEXT.items()
] + [
    text('What it pulls with:$(li)$(l)Pull$() is on the panel as you build. It\'s horsepower, less what the tires can\'t put down$(li)$(l)Lugged$() and $(l)Rice Tires$() bite, '
         '$(l)Turf Tires$() are kind to a lawn$(li)$(l)Four-wheel drive$() needs a front axle that\'s driven$(li)$(l)Weights$() on its nose or in its wheels help, and so do '
         '$(l)dual wheels$()'),
    image('farm_seat', 'The Field Monitor, by your right hand.'),
    text(f'An open tractor has a pan seat and the weather. A $(l)cab$() has a windshield and doors, and keeps you warm and dry.$(br2)On the roof, or on a roll bar, goes an '
         f'$(l)Auto-Steer Globe$(). Let a tool down, press {K("farm_guide")}, and it holds the tractor straight down the row till you steer.$(br2)Paint, '
         f'{L("custom/wraps", "wraps")}, badges and the rest go on as on any car.'),
], sort=0)

entry('custom/farm', 'tools', 'Field Tools', 'reikocars:three_point_bar_frame', [
    text('A tool\'s built on a frame of its own, like a ' + L('custom/trailers', 'trailer') + ':$(li)A $(l)Three-Point Toolbar$() is three blocks wide. A tractor with a '
         '$(l)Three-Point Hitch$() picks it up and carries it$(li)A $(l)Drawn Toolbar$() is five wide, or nine with $(l)Folding Wings$(). It has wheels, and any drawbar pulls it$(li)A '
         '$(l)Field Machine Chassis$() is for balers, spreaders, sprayers and wagons'),
    image('farm_tools', 'Bolt on what you need.'),
    text(f'Back up to it and press {K("hitch")}. Then tap {K("hitch")} to $(l)let it down$() and to pick it up, and hold it to unhitch.$(br2)Drive, and it works the ground behind you, '
         f'as wide as it is. It goes at its own pace, however hard you press.$(br2)What turns needs a $(l)Tongue and Drive Shaft$(): mowers, tillers, balers, spreaders.'),
    text('Every tool takes so much $(l)pull$(), and the dashboard shows it beside what your tractor has. Short of it, you go slower; far too short, and it $(l)bogs down$().$(br2)So a '
         'garden tractor won\'t drag a nine-block plow. Take the wings off, or get better tires, more weight or a bigger engine.', 'Bogged down'),
], sort=1)

entry('custom/farm', 'plowing', 'Plowing and Sowing', 'reikocars:farm_tool_moldboard', [
    text('$(l)To make farmland:$()$(li)A $(l)Moldboard Plow$() turns over anything soft in one go. It\'s heavy work, and sometimes turns up something old$(li)A $(l)Disc Harrow$() is '
         'quick, but grass takes it two passes$(li)A $(l)Rotary Tiller$() does it in one, slowly$(br2)What\'s sown behind a $(l)Cage Roller$() comes up a stage ahead.'),
    image('farm_plow', 'Five blocks at a time.'),
    text('$(l)To sow:$() put seed in the hopper; right-click it to open it.$(li)A $(l)Grain Drill$() sows every block, with the first seed it has$(li)A $(l)Row Planter$() has a box to a row: '
         'the first slots, left to right. Leave one empty for a gap, and melons have somewhere to grow$(br2)Seeds, carrots, potatoes, nether wart on soul sand: whatever would grow there.'),
    image('farm_plant', 'Three crops, side by side.'),
    text('$(l)To help it along:$()$(li)A $(l)Fertilizer Spreader$() throws bone meal nine blocks wide, a pinch to every third block$(li)A $(l)Field Sprayer$() waters dry farmland, and puts out '
         'fires. Fill its tank with a bucket$(br2)Tractors don\'t trample what\'s growing, unless they\'re on $(l)Rice Tires$() or $(l)Cleated Steel Wheels$().'),
], sort=2)

entry('custom/farm', 'hay', 'Making Hay', 'reikocars:round_hay_bale', [
    text('$(l)1.$() A $(l)Disc Mower$() lays grass down in swaths.$(br)$(l)2.$() It dries to $(l)hay$() in the sun. A $(l)Wheel Rake$() turns it at once, and rolls it into one row.$(br)$(l)3.$() A '
         '$(l)baler$() picks the row up. It won\'t take grass that\'s still green.$(br2)Straw from behind a ' + L('custom/farm/combines', 'combine') + ' bales the same way. Mown grass grows '
         'back.'),
    image('farm_hay', 'While the sun shines.'),
    text(f'A $(l)Square Baler$() drops a bale for every 9 it packs. A $(l)Round Baler$() rolls 36 into one, and leaves it on the field.$(br2)A $(l)Bale Wagon$() scoops up bales on its left as '
         f'you drive by. {K("farm_unload")} sets the stack down behind.$(br2)Put a round bale by your cows, sheep or horses, and they\'ll eat from it, and have young.'),
    craft('meadow_bale', 'straw_bale'),
], sort=3)

entry('custom/farm', 'combines', 'Combine Harvesters', 'reikocars:combine_frame', [
    text('A $(l)combine$() cuts, threshes and carries. It needs a $(l)header$(), a $(l)thresher$() and a $(l)grain tank$(), and a big engine to turn them.$(li)$(l)Grain Header$(): wheat, '
         'carrots, potatoes, beetroot$(li)$(l)Row Header$(): sugar cane and bamboo, cut so they grow again$(li)$(l)Melon Header$(): pumpkins and melons, off the vine'),
    image('farm_combine', 'Straw in rows, ready to bale.'),
    text(f'Press {K("farm_front")} to let the header down, and drive in. It leaves what isn\'t ripe for the next time, and the seed comes in with the grain.$(br2)A $(l)Straw Chute$() leaves the straw in a '
         f'row. A $(l)Straw Chopper$() feeds it to the ground.$(br2)With the tank full, press {K("farm_unload")} to swing the $(l)auger$() out over a trailer, a pickup\'s bed or a chest.'),
    image('farm_unload', 'A long auger pours on the move.'),
], sort=4)

entry('custom/farm', 'yard', 'Lawns and Loaders', 'reikocars:garden_tractor_frame', [
    text(f'A $(l)mowing deck$() goes under a tractor. {K("farm_deck")} lets it down. It cuts grass and ferns, and goes round flowers.$(br2)A $(l)Striping Deck$() leaves the lawn light one '
         f'way and dark the other. A $(l)Mulching Deck$() leaves nothing.$(br2)Clippings go in a $(l)Twin Bagger$() or a $(l)Tipping Hopper$(). {K("farm_unload")} empties it.'),
    image('farm_lawn', 'Down one way, back the other.'),
    text(f'On the front goes a $(l)blade$(), a $(l)snow blower$() or a $(l)loader$(). {K("farm_front")} lets it down.$(br2)A $(l)Front Loader$() digs dirt, sand, gravel and snow, up to 18 '
         f'blocks, or spears bales. Hold {K("farm_front")} to $(l)tip it out$() where you\'re pointing, or into a trailer, a truck or a chest.'),
    image('farm_loader', 'Sand in one, a bale on the other.'),
    text('Two more for the back of a tractor:$(li)A $(l)Box Blade$() shaves off bumps, fills hollows, and leaves a path behind it$(li)A $(l)Post Driver$() puts up a fence as you drive, out '
         'of its hopper or your pockets$(br2)A $(l)Snow Blower$() throws the snow six blocks to the side.'),
], sort=5)

entry('custom', 'monsters', 'Monster Trucks', 'reikocars:monster_frame', [
    text('Start with a $(l)Monster Truck Frame$(), and give it $(l)Monster Suspension$() and four $(l)Monster Tires$(). The rest is a truck\'s: any '
         'engine, a bed or a van\'s back, whatever front you like.$(br2)It climbs a block and a half without a run-up, wades, and leans back on '
         'its springs as its nose goes up.'),
    image('wild_crush', 'Two down, two to go.'),
    text('$(l)Crushing cars:$() drive at one, and it goes up over it instead of into it. The car\'s flattened a little more by each wheel and each pass, '
         'and most of all if you come down on it from a jump. Whoever\'s in it gets out unhurt.$(br2)Anything taller than a van it runs into, like '
         'anyone else.'),
    text('It only crushes cars that are yours, or nobody\'s. Other people\'s stop it as a wall would.$(br2)A flattened car '
         'can\'t be driven. New $(l)body panels$() at the ' + L('care/repair_bench', 'Repair Bench') + ' push its roof back up.'),
    image('wild_flat', 'It\'ll buff out.'),
], sort=19)

entry('custom', 'climate', 'Heat and Cold', 'reikocars:radiator_desert', [
    text('The hotter it is outside, the hotter an engine runs. By day in the $(l)desert$(), a big one that\'s worked hard boils, and its $(l)coolant$() '
         'boils away with it. The less there is, the worse it gets.$(br2)Ease off, drive by night, or fit a bigger radiator. The $(l)Desert Radiator$() '
         'shrugs off half the heat.'),
    image('desert_boiling', 'The desert, at noon, on an ordinary radiator.'),
    text('Let it cool, then right-click the car with $(l)Coolant$(), or a bucket of water. Take the cap off a hot one and it scalds you.$(br2)Water does the '
         'job, but it $(l)freezes$() in the cold, and that splits a hose. Coolant doesn\'t.$(br2)An old trick: turn the $(l)heater$() up. It takes some of the '
         'heat out of the engine, and gives it to you.', 'Coolant'),
    craft('coolant'),
    text('$(li)$(l)Under-Dash Heater:$() warm air$(li)$(l)Air Conditioner:$() warm or cold. Cold works the engine harder$(li)$(l)Climate Control:$() sees to '
         'it all by itself$(li)$(l)Dash Fan:$() no heat, but a little help with the fog$(li)$(l)Window Swamp Cooler:$() cold air for nothing, where it\'s '
         'dry', 'Under the Dash'),
    image('climate_parts', 'A digital one, at the end of the dash.'),
    text('Sitting in a hot car makes you hungry sooner. Something to cool it helps, and so does having no roof.$(br2)$(l)Wipers$() come in five sorts. '
         'Winter ones break the ice off the glass; heavy-duty ones, three to a windshield, clear it quickest. They want a full windshield.', 'Comfort'),
    text('$(li)$(l)Snow Tires$() are best on snow$(li)$(l)Studded Winter Tires$() are best on ice$(li)$(l)Tire Chains$() beat both, slowly: see '
         + L('driving/seasons', 'Seasons and Ice') + '$(br2)Three finished cars in the creative tab show how it goes together: a snow wagon, a desert '
         'cruiser and an ice road truck.', 'For the Snow'),
], sort=5)

entry('custom', 'crawlers', 'Rock Crawlers', 'reikocars:tire_crawler', [
    text('For mud and rocks, start with an $(l)off-road frame$(), and give it:$(li)$(l)Crawler Four-Wheel Drive$(): very low gears$(li)$(l)Air Lockers$(): '
         'lock both ends, and do the tires$(li)$(l)Crawler Suspension$(): clears more, and reaches down$(li)$(l)Rock Crawling Tires$() on '
         '$(l)Beadlocks$()'),
    image('crawler', 'Two blocks, straight up.'),
    text('Low range, lockers and soft tires each get it up a little higher, to two blocks at the most. See ' + L('driving/off_road', 'Off the Road') + ' for how to '
         'drive it.$(br2)On the road it\'s slow, and it sways.$(br2)A $(l)Mud Truck$() wants $(l)Mud Tires$(), weight off, and power.'),
    text('$(li)$(l)Four-Wheel Drive$() has low range too, not as low.$(li)A $(l)Locking Differential$() locks one end.$(li)A $(l)Welded$() one is cheap, and '
         'always locked: it fights you round corners.$(li)A $(l)Limited-Slip$() one helps by itself, a little.', 'Making Do'),
], sort=20)

entry('custom', 'tracks', 'Tracks', 'reikocars:track_steel', [
    text('Tracks go where wheels would, on any custom car but the three-wheeler. Fit a $(l)track frame$() to each side\'s suspension, then put a '
         '$(l)track$() round it. Both sides take the same kind.$(br2)On tracks it climbs a block and a half, and mud, sand and snow hardly slow it. The road '
         'does: they\'re heavy to drag round.'),
    image('wild_tank', 'An off-roader, once.'),
    text('$(li)$(l)Tank$() and $(l)sprung$() frames take the place of both wheels on their side. It steers by its tracks, so it turns on the spot, like a '
         'bulldozer.$(li)A $(l)half-track$() frame takes the back wheel\'s place. The front ones stay, and steer.$(br2)Sprung ones turn quicker.'),
    text('$(li)$(l)Rubber:$() the quickest, and good on roads$(li)$(l)Snowcat:$() twice the grip on snow$(li)$(l)Steel:$() slow, and drives over cars as a '
         + L('custom/monsters', 'monster truck') + ' does$(li)$(l)Spiked:$() slower still, and flatter still$(br2)With steel or spikes on, mind where you park.'),
    image('wild_snow_cat', 'A compact, and winter.'),
], sort=21)

entry('custom', 'hulls', 'Cars That Swim', 'reikocars:hull_boat', [
    text('Bolt a $(l)hull$() or some $(l)floats$() to a custom car and it drives off the bank and keeps going. Each says how heavy a car it keeps up. If '
         'yours weighs more, it sinks, as cars do. The panel says which.'),
    image('wild_swim', 'No bridge? No matter.'),
    text('$(li)$(l)Inflatable collar:$() light, for light cars$(li)$(l)Boat hull:$() slips through the air best$(li)$(l)Pontoons:$() for something heavier$(li)$(l)Oil '
         'drums:$() float anything$(br2)With nothing else, its wheels paddle it along slowly. Paddle Tires do it better.'),
    text('A $(l)water drive$() on the back does it properly, off the engine: a propeller or two, an outboard, a paddle wheel, or a $(l)water jet$(), the '
         'quickest at 30 mph. It steers with the same keys, and backs up.$(br2)To get out, drive at a bank no higher than a block.'),
    image('wild_paddle', 'It gets there.'),
], sort=22)

entry('custom', 'jets', 'Jet Engines', 'reikocars:jet_fighter', [
    text(f'A $(l)jet$() goes on the back, in the bed or on the roof, wherever there\'s room, and pushes the car whatever its wheels are doing. It needs a '
         f'tank of gas or diesel, and no spoiler in the way.$(br2)With the engine running, {K("jet")} lights it. Give it time to wind up, then hold '
         f'{K("key.forward")}. {K("jet")} again shuts it off.'),
    image('wild_jet', 'Afterburning.'),
    text('$(li)$(l)Pulse jet:$() cheap, instant and very loud$(li)$(l)Turbojet$() and $(l)twins:$() a good shove$(li)$(l)Turbofan:$() slow to wind up, and '
         'easiest on fuel$(li)$(l)Fighter jet:$() past 100 mph, if you can feed it$(br2)A jet drinks a tank dry in minutes. The dashboard says how far it\'s wound up.'),
    text('$(l)Stand clear.$() What comes out blows over whoever\'s behind it, sets them on fire, and melts snow. It pushes in the air too, so jumps go '
         'further.$(br2)Brakes aren\'t part of the kit. Buy good ones.'),
    image('wild_jets', 'A turbofan, on a van.'),
], sort=23)


# ---- writing it out ----

FITS = {'patchouli:image': 4, 'patchouli:entity': 3}  # text starts 120 and 115 px down a 156 px page

def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def main():
    if os.path.isdir(OUT):
        shutil.rmtree(OUT)
    write(f'{RES}/data/reikocars/patchouli_books/{BOOK}/book.json', {
        'name': 'Car Manual',
        'landing_text': 'Everything about $(l)Reiko\'s Car Mod$(): building and driving cars, keeping them running, and making money '
                        'with them.$(br2)Open a chapter on the right, or search for anything.',
        'subtitle': 'Reiko\'s Car Mod',
        'use_resource_pack': True,
        'model': 'reikocars:car_manual',
        'creative_tab': 'reikocars:cars',
        'show_progress': False,
        'text_overflow_mode': 'resize',
        'index_icon': 'reikocars:sedan',
        'header_color': '7A1F1F',
        'nameplate_color': 'E8C060',
    })
    for cid, title, desc, icon, sort, parent in CATEGORIES:
        data = {'name': title, 'description': desc, 'icon': icon, 'sortnum': sort}
        if parent:
            data['parent'] = 'reikocars:' + parent
        write(f'{OUT}/categories/{cid}.json', data)
    ids = set()
    for cat, eid, title, icon, sort, pages, priority in ENTRIES:
        path = f'{cat}/{eid}'
        assert path not in ids, path
        ids.add(path)
        data = {'name': title, 'icon': icon, 'category': 'reikocars:' + cat, 'sortnum': sort, 'pages': pages}
        if priority:
            data['priority'] = True
        write(f'{OUT}/entries/{path}.json', data)
    # Titles must fit across the page.
    for cid, title, *_ in CATEGORIES:
        assert fits(title), title
    for cat, eid, title, icon, sort, pages, priority in ENTRIES:
        assert fits(title), title
        for page in pages:
            assert fits(page.get('title', '')), page['title']
    # Text under a picture must fit.
    for cat, eid, title, icon, sort, pages, priority in ENTRIES:
        for page in pages:
            room = FITS.get(page['type'])
            if room and lines(page.get('text', '')) > room:
                raise SystemExit(f'{eid}: too much text under the picture: {page["text"]}')
    # Every link must go somewhere.
    for cat, eid, title, icon, sort, pages, priority in ENTRIES:
        for page in pages:
            for link in re.findall(r'\$\(l:([^)]+)\)', page.get('text', '')):
                assert link in ids or link in {c[0] for c in CATEGORIES}, (eid, link)
    # Every spread, for the dev showcase that reads the whole book (./gradlew runClient -Pshowcase=book).
    os.makedirs(f'{REPO}/run', exist_ok=True)
    with open(f'{REPO}/run/guide-spreads.txt', 'w') as f:
        for cat, eid, title, icon, sort, pages, priority in ENTRIES:
            for page in range(0, len(pages), 2):
                f.write(f'{cat}/{eid} {page}\n')
    print(len(CATEGORIES), 'categories,', len(ENTRIES), 'entries,', sum(len(e[5]) for e in ENTRIES), 'pages')
    print('images:', ' '.join(sorted(IMAGES)))


main()
