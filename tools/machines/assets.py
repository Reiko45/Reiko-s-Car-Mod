"""The construction machines' assets (1.41.0): the excavator's, the bulldozer's, the wheel loader's and the crane's item
models, recipes and names, the crawler track, and the blocks the machines leave alone (the machines_leave and
crane_cant_lift tags). Their models, textures and icons come from the model scripts, as every vehicle's do.

Usage: python3 tools/machines/assets.py
"""
import json
import os

from PIL import Image

REPO = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
ASSETS = os.path.join(REPO, 'src/main/resources/assets/reikocars')
DATA = os.path.join(REPO, 'src/main/resources/data/reikocars')

IRON = {'tag': 'c:ingots/iron'}
BLOCK = {'tag': 'c:storage_blocks/iron'}
GLASS = {'tag': 'c:glass_panes'}
YELLOW = {'tag': 'c:dyes/yellow'}
PISTON = {'item': 'minecraft:piston'}


def item(name):
    return {'item': name if ':' in name else 'minecraft:' + name}


# (id, name, what's in the middle of its chassis, its body's pattern and what else is in that, what its seat's bolted to, its wheels)
MACHINES = [
    ('excavator', 'Excavator', item('iron_shovel'), ['GGP', 'IDP', 'IBI'], {'P': PISTON, 'B': item('bucket')}, item('lever'), 'crawler_track'),
    ('bulldozer', 'Bulldozer', item('dirt'), ['GG ', 'IDP', 'BBB'], {'P': PISTON, 'B': BLOCK}, item('dirt'), 'crawler_track'),
    ('wheel_loader', 'Wheel Loader', item('bucket'), ['GGG', 'IDP', 'BBB'], {'P': PISTON, 'B': item('bucket')}, item('gravel'), 'tire'),
    ('crane', 'Crane', item('chain'), ['IIC', 'GDC', 'IIH'], {'C': item('chain'), 'H': item('tripwire_hook')}, item('chain'), 'tire'),
]

LANG = {
    'item.reikocars.crawler_track': 'Crawler Track',
    'container.reikocars.bucket': 'Bucket',
    'container.reikocars.blade': 'Blade',
    'item.reikocars.car.excavator': 'Digs where you look and loads trucks: start work with G',
    'item.reikocars.car.bulldozer': 'Levels the ground and fills dips as it drives: blade down with G',
    'item.reikocars.car.wheel_loader': 'Scoops up earth and tips it into trucks: bucket down with G',
    'item.reikocars.car.crane': 'Lifts vehicles and blocks, chests and all: set it up with G',
    # G
    'hud.reikocars.hitch.dig_start': '[%s] Start digging',
    'hud.reikocars.hitch.dig_stop': '[%s] Fold the arm away',
    'hud.reikocars.hitch.blade_down': '[%s] Lower the blade',
    'hud.reikocars.hitch.blade_up': '[%s] Raise the blade',
    'hud.reikocars.hitch.bucket_down': '[%s] Lower the bucket',
    'hud.reikocars.hitch.bucket_up': '[%s] Put the bucket away',
    'hud.reikocars.hitch.crane_start': '[%s] Set up the crane',
    'hud.reikocars.hitch.crane_stop': '[%s] Fold the crane away',
    # the mouse
    'hud.reikocars.machine.excavator.primary': '[%s] Dig (hold)',
    'hud.reikocars.machine.excavator.secondary': '[%s] Tip the bucket out (hold)',
    'hud.reikocars.machine.bulldozer.primary': '[%s] Cut a ramp down (hold)',
    'hud.reikocars.machine.bulldozer.secondary': '[%s] Build a ramp up (hold)',
    'hud.reikocars.machine.wheel_loader.primary': '[%s] Cut a ramp down (hold)',
    'hud.reikocars.machine.wheel_loader.secondary': '[%s] Lift the bucket',
    'hud.reikocars.machine.wheel_loader.primary_raised': '[%s] Tip the bucket out (hold)',
    'hud.reikocars.machine.wheel_loader.secondary_raised': '[%s] Lower the bucket',
    'hud.reikocars.machine.crane.pick_up': '[%s] Pick up (hold)',
    'hud.reikocars.machine.crane.set_down': '[%s] Set down (hold)',
    # what the driver's told
    'machine.reikocars.excavator.started': 'Digging: hold the left mouse button to dig, the right one to tip the bucket out',
    'machine.reikocars.excavator.stopped': 'Arm folded away',
    'machine.reikocars.bulldozer.started': 'Blade down: drive slowly, and the ground ahead comes out level',
    'machine.reikocars.bulldozer.stopped': 'Blade up',
    'machine.reikocars.wheel_loader.started': 'Bucket down: drive into what you want to scoop up, then right-click to lift it',
    'machine.reikocars.wheel_loader.stopped': 'Bucket put away',
    'machine.reikocars.crane.started': 'Putting the outriggers out. Then look at a vehicle or a block and hold the left mouse button',
    'machine.reikocars.crane.stopped': 'Crane folded away',
    'machine.reikocars.engine_off': 'Start the engine first',
    'machine.reikocars.bucket_full': "It's full: tip it into a truck or a chest, or make a heap",
    'machine.reikocars.bucket_empty': "There's nothing in it",
    'machine.reikocars.truck_full': 'The truck is full',
    'machine.reikocars.chest_full': "There's no more room in there",
    'machine.reikocars.out_of_reach': "That's out of reach: drive closer",
    'machine.reikocars.too_hard': "That's more than its teeth can take",
    'machine.reikocars.left_heap': 'The blade let go of its load',
    'machine.reikocars.crane.stand_still': 'Stop on solid ground first: the outriggers need something to stand on',
    'machine.reikocars.crane.still_loaded': "Set down what's on the hook first",
    'machine.reikocars.crane.anchored': 'The outriggers are down: fold the crane away before driving off',
    'machine.reikocars.crane.cant_lift': "The crane can't lift %s",
    'machine.reikocars.crane.cant_lift_occupied': "The crane can't lift the %s with someone in it, or something hitched to it",
    'machine.reikocars.crane.cant_lift_locked': 'The %s is locked: its owner has to unlock it, or give you a key',
    'machine.reikocars.crane.hooked': '%s on the hook',
    'machine.reikocars.crane.no_room': "There's no room to set it down there",
    'machine.reikocars.crane.set_down': '%s set down',
}

LEFT = ['budding_amethyst', 'end_portal_frame', 'reinforced_deepslate', 'respawn_anchor', 'lodestone', 'dragon_egg']
UNLIFTED = ['spawner', 'trial_spawner', 'vault', 'budding_amethyst', 'end_portal_frame', 'reinforced_deepslate', 'dragon_egg', 'piston_head',
            'moving_piston']


def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(obj, f, indent=2)
        f.write('\n')


def shaped(id, pattern, key, count=1):
    write(os.path.join(DATA, 'recipe', id + '.json'), {
        'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern, 'key': key,
        'result': {'count': count, 'id': 'reikocars:' + id}})


def model(id, *layers):
    write(os.path.join(ASSETS, 'models/item', id + '.json'), {
        'parent': 'minecraft:item/generated', 'textures': {f'layer{i}': f'reikocars:item/{name}' for i, name in enumerate(layers)}})


def machine(id, name, middle, body, others, floor, wheel):
    model(id, id + '_paint', id + '_trim')
    for part in ('chassis', 'body', 'interior'):
        model(f'{id}_{part}', f'{id}_{part}')
    shaped(f'{id}_chassis', ['I I', 'BXB', 'I I'], {'I': IRON, 'B': BLOCK, 'X': middle})
    used = set(''.join(body))
    shaped(f'{id}_body', body, {k: v for k, v in {'G': GLASS, 'I': IRON, 'D': YELLOW, **others}.items() if k in used})
    shaped(f'{id}_interior', [' K ', 'LRL', 'IXI'],
           {'K': item('clock'), 'L': {'tag': 'c:leathers'}, 'R': {'tag': 'c:dusts/redstone'}, 'I': IRON, 'X': floor})
    write(os.path.join(DATA, 'recipe', id + '.json'), {
        'type': 'reikocars:car_assembly', **{part: item(f'reikocars:{id}_{part}') for part in ('chassis', 'body', 'interior')},
        'engine': item('reikocars:diesel_engine'), 'wheel': item('reikocars:' + wheel), 'result': {'count': 1, 'id': 'reikocars:' + id}})
    return {f'entity.reikocars.{id}': name, f'item.reikocars.{id}': name, f'item.reikocars.{id}_chassis': name + ' Chassis',
            f'item.reikocars.{id}_body': name + ' Body', f'item.reikocars.{id}_interior': name + ' Interior'}


TRACK = """
................
..aaaaaaaaaaaa..
.abbcbbcbbcbbca.
abddddddddddddba
abdeeeddddeeedba
acdefeddddefedca
abdeeeddddeeedba
abddddddddddddba
.abbcbbcbbcbbca.
..aaaaaaaaaaaa..
................
"""


def crawler_track():
    """A loop of track, seen from its side, with its wheels in it."""
    colours = {'a': (38, 39, 43), 'b': (84, 87, 95), 'c': (118, 122, 131), 'd': (24, 25, 28), 'e': (96, 99, 107), 'f': (170, 174, 183)}
    img = Image.new('RGBA', (16, 16))
    for y, row in enumerate(TRACK.strip().split('\n')):
        for x, c in enumerate(row):
            if c in colours:
                img.putpixel((x, y + 2), colours[c] + (255,))
    img.save(os.path.join(ASSETS, 'textures/item/crawler_track.png'))
    model('crawler_track', 'crawler_track')
    shaped('crawler_track', ['III', 'GKG', 'III'], {'I': IRON, 'G': {'tag': 'c:gears/iron'}, 'K': item('chain')}, 4)


def tag(name, blocks):
    values = ['minecraft:' + b for b in blocks] + [{'id': '#c:relocation_not_supported', 'required': False}]
    write(os.path.join(DATA, 'tags/block', name + '.json'), {'replace': False, 'values': values})


def main():
    names = dict(LANG)
    for m in MACHINES:
        names.update(machine(*m))
    crawler_track()
    tag('machines_leave', LEFT)
    tag('crane_cant_lift', UNLIFTED)
    path = os.path.join(ASSETS, 'lang/en_us.json')
    with open(path, encoding='utf-8') as f:
        lang = json.load(f)
    lang.update(names)
    with open(path, 'w', encoding='utf-8') as f:
        f.write(json.dumps(lang, indent=2, ensure_ascii=True) + '\n')
    print(f'{len(names)} names')


if __name__ == '__main__':
    main()
