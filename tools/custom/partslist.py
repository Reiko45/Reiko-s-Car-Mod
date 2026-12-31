"""Every part a custom car can be built from: its name, what it weighs, what it does, what it's made of, and a line about it.

`build.py` turns this into the game's files: data/reikocars/custom/parts.json, the Parts Bench's recipes, the item models,
the tags and the names. Shapes are elsewhere, in tools/models/custom_*.py, under the same ids.

A part is id: (name, kilograms, materials, stats, line). Materials are "8 iron, 2 iron_gear" (see MATERIALS). The stats, each
meaning something to com.reiko.cars.custom.BuildStats:

  hp       an engine's horsepower                     size    how big an engine bay it needs, 1 to 5
  heat     heat made for each horsepower (1)          burn    fuel burned against an ordinary engine (1)
  fuel     0 gasoline, 1 diesel, 2 electric           air     1 if it's air-cooled: it needs no radiator
  redline  the engine sound's pitch                   loud    how loud the exhaust is, with the muffler it comes with
  power    power added, as a share                    cool    a radiator's cooling, or a share added to it (hood, grille)
  charge   what a battery holds, or an alternator puts back
  shots    ticks of nitrous a full bottle lasts       tank    buckets (or tens of thousands of MJ in a battery pack)
  rating   the most horsepower it can take            gears   the top speed it's geared for, in blocks a tick
  pull     getting away from a standstill (1)         loss    power lost on the way to the wheels
  traction how much of the power the driven wheels put down            rough   keeping its speed off the road, 0 to 1
  turn     steering (1, or a share added)             brake   stopping (1)
  grip     dry grip (1)      wet, snow  what's left of it in the wet, on snow and ice
  lift     ride height added, in pixels               carry   towing and hauling, as a share
  drag     air resistance added, as a share           press   pressed onto the road at speed, as a share
  armor    crash damage it saves, as a share          rows    rows of storage
  high     how far above the engine it stands, in pixels (intakes)
  wide     how much further out the wheels stand, in pixels (fenders; the same as WIDE in tools/models/custom_kits.py)
  glow     underglow: 1 steady, 2 slow pulse, 3 running round the car, 4 rainbow, 5 brighter with speed
  flames   1 if it spits flames when the driver lifts off (exhaust tips)

What opens, and how (com.reiko.cars.custom.OpenState and Leaves; the shapes are in tools/models/custom_moving.py):

  swing    how doors go on a set of hinges, or hinges of a door's own: 1 scissor, 2 butterfly, 3 gullwing, 4 from the back edge
  pops     1 for headlights in pods that tip up           shutters 1 for ones behind a shutter
  folds    1 for a canvas top that folds away             flips    1 for one in one piece that turns over onto the deck
  slides   1 for a sunroof                                active   1 for a wing that comes up at speed, and stands on end to brake
  opens    a rear body's trunk: 1 with a lid, 2 a hatch, 3 a pair of doors

What an exhaust, a muffler and an intake make of the engine's sound (com.reiko.cars.custom.ExhaustNote):

  bare     how loud an exhaust is with nothing on the end of it       short   1 if there's no room on it for a muffler
  hush     what a muffler makes of that, as a share                   free    how open it is, 0 a silencer to 1 a bare pipe
  pipe     how long the pipes are, in meters                          split   how far apart the two banks are kept, 0 to 1
  deep     how much bottom end it has, 0 to 1                         rasp    how harsh it is, 0 to 1
  chop     how much it chops it into beats, 0 to 1                    whistle how much it whistles, 0 to 1
  can      1 for an exhaust that comes with a muffler you can see, till another's fitted (its shape's called "<exhaust>_can")
  valve    1 if there's a valve in it that opens from the wheel       roar    how much of an intake you hear, 0 to 1

Inside:

  quick    1 for a shifter that gets from gear to gear in less time    lamp   1 for something hanging from the mirror that's lit
  column   1 for a shifter on the steering column                      pillar 1 for gauges up the windshield's pillar, which needs one
  under    1 for gauges hung below the dashboard

For the weather (com.reiko.cars.climate):

  warm     how well a heater blows on the windshield (1)              cold   the same for an air conditioner
  fan      1 for one that only moves the air there is                 dry    1 for one that cools by wetting it, for dry places
  auto     1 for one that sees to itself                              current  what it takes out of the battery (and a radiator's fans)
  belt     how whoever's in the car is held in: 1 across the lap, 2 over the shoulder too, 3 by a harness (seats, belts)
  tight    how much of a crash belts that wind themselves in take up, as a share
  bags     which airbags there are: 1 the driver's, 2 the other front one, 4 and 8 down the sides, added up
  hot      how much of a hot day's air a radiator shrugs off, 0 to 1  studs  how well a tire holds on to ice
  sweep    how well wipers wipe (1)                                   ice    how well they break ice off, 0 to 1

What a sound system's made of (com.reiko.cars.custom.SoundSystem):

  watts    what speakers and a subwoofer take, and an amplifier gives eff     how much louder it is for each, in decibels
  flat     1 for one that lies on its back in the trunk, and stands up
  main     1 for a subwoofer with speakers of its own in it           lit     1 if it lights up with the music, 2 if it does in colors of its own
  current  what an amplifier takes out of the battery, turned right up

What the driver works at the wheel (com.reiko.cars.custom.Gearbox and Stance):

  ratios   gears one that shifts itself has (one with a belt has none)
  speeds   gears a manual gearbox has     sequential   1 if it goes up and down one gear at a time, without the clutch
  reach    pixels a suspension raises the body, over how it's set                 sink   and how far it lets it down
  hops     1 if it does it quickly enough to throw the car off the ground
  punch    how much harder a rack of pumps throws it, as a share                  thirst  battery it empties for each hop, against an ordinary one

What a part's set to on the dyno (see com.reiko.cars.custom.Dial):

  up       how many steps it can be turned up             down   and how many down

A bare engine block has an engine's stats, for one with stock parts in it, and these; so do whole engines, less the last three:

  rpm      where it makes its most power                  litres  how big it is        cylinders  how many it has
  scale    how heavy the parts inside it are, against a V8's
  paint    the color a factory one's painted, as a number (valve covers have it too)

And the parts inside one (com.reiko.cars.custom.EnginePower):

  stroke   more, or less, out of each turn, as a share    revs    how much faster it can be turned, as a share
  strong   the pressure it takes (a stock engine makes 1) seals   the pressure a gasket holds in
  squeeze  compression, in points over an ordinary piston's
  peak     power made at higher revs, or lower, as a share
  flat     how evenly it pulls: where its torque peaks, as a share of where its power does (0.68 is ordinary)
  lope     how lumpy it idles, 0 to 1                     oils    how fast it wears (1)
  spin     getting away from a standstill, as a share     rotary  1 if it only goes in a rotary; diesel 1 for diesels only

And a trailer's (com.reiko.cars.custom.TrailerStats):

  hitch    a coupler or jack: 0 for a tow ball's trailers, 1 for a fifth wheel's
  bear     the kilograms a coupler, an axle or a deck takes
  smooth   how much of the bumps an axle or a cushion keeps from the trailer, 0 to 1
  sway     how much steadier it follows                   reach   how much further off a jack lets it hitch up, in blocks
  stop     how much of its own weight its brakes stop
  rows     rows of storage on a trailer as long as the tandem; longer ones have more
  shut     1 for sides with a roof on them                stock   1 for sides animals can be shut in with
  tank     buckets, on a trailer as long as the tandem    heap    1 for sides taller than a load, that a tarp goes over the top of
  ramp     1 for a gate that vehicles and animals can walk or drive up; it's for open trailers, or with shut 1 for closed ones
  shift    1 for a winch that pulls aboard what can't drive
  power    a generator's: what it puts in the battery of what's towing

And what's bolted on a truck (com.reiko.cars.addon):

  haul     what a winch pulls: 1 is a small car, on the flat
  reach    how much rope's on it, in blocks               reel    how fast it winds, in blocks a tick
  current  what it takes out of the battery
  clear    how wide a plow clears, in blocks              throw   how far it throws the snow
  deep     how deep a drift it goes through without slowing, in blocks
  ball, strap, lift, fifth   1 for tow gear that tows trailers on a ball, cars on a strap, cars lifted, trailers on a fifth wheel
  beam     how far off a light bar lights the road, in blocks             amber   1 if it's a warning light

What's made for big rigs and buses (tools/models/custom_rigs.py):

  rig      1 for what only goes on a big rig              bus     1 for what only goes on a bus
  saddle   1 for tanks that hang either side of a rig's frame                 bunk    how many can sleep in a sleeper
  lamps    how high the taillights hang from a rear body that hasn't any sides, in pixels; or 1 for lights along the front of the roof
  folding  1 for front doors that fold in half            sign    1 for one that says where it's going
  warns    1 for lights that flash while a bus's doors are open               beacons 1 for beacons that flash while it tows
  horn     1 for trumpets on the roof, 2 for a locomotive's

What makes it a camper or a food truck (com.reiko.cars.home; the shapes are in tools/models/custom_campers.py):

  room     1 for a rear body with room to live in behind the seats            box     1 for one that's a box, with a roof of its own
  beds     how many can sleep in it                burners how many things a kitchen cooks at a time
  cook     how fast it cooks them, against a smoker (1)                       thrift  how much further it makes fuel go (1)
  brews    1 for one that's quick at drinks        sells   how many sorts of things a counter has room to show
  shutter  1 for a counter whose shutter rolls up, where the rest are hinged  sign    on something for the roof, 1 if it says what's for sale
  sits     how many can sit in a nook              warms   1 for one that keeps everyone near it cozy
  crafts   1 for one with a bench to work at       chairs  how many can sit under an awning

And what it does off the road (com.reiko.cars.offroad):

  slip     what's in a differential: 1 clutches, 2 a lock its driver works, 3 it's welded       both   1 if there's one at the front as well
  low      how far a transfer case's low range gears it down          compressor   1 if there's one that'll do the tires too
  mud      what a tire holds on with in mud (0.45), sand (0.5) in sand, and rock how much better than a road tire it climbs, 0 to 1
  patch    how much of it's on the ground, against an ordinary tire its size                    bolted  1 for a rim the tire can't come off
  travel   how much taller a ledge a suspension's wheels drop far enough for, in blocks

And what makes it a wild one (com.reiko.cars.wild):

  crush    how hard it presses on a car it drives over, 0 to 1: for tires, on a monster truck's frame alone; and for tracks
  slow     top speed lost to dragging a track round, as a share
  float    the kilograms a hull keeps up      swim    the speed something pushes it through the water at, in blocks a tick
  helm     how well it steers there (1)       paddles  what a tire does as a paddle, as a share of its own speed
  thrust   what a jet adds to its speed each tick, in blocks a tick                         fastest  and the most it gets it up to
  spool    ticks it takes to wind up          thirst  fuel burned, against an ordinary engine flat out
  blast    how far off the hot end's felt, in blocks      after   1 for an afterburner
  axis     how high a jet's middle is over its feet, in pixels      nozzle  how wide its end is      pair    how far out each of two is

And what's wired up (com.reiko.cars.wiring):

  circuits  how many circuits a fuse box takes          breakers  1 if they trip, rather than burn out
  switches  how many switches there are on a panel      amps      what a gadget draws when it's on
  loud      how far off a horn's heard, in sixteens of blocks     inside  1 for one that's behind the grille
  shuts     1 for door openers that shut them too
  tint      1 if dye changes the color of its light, or its smoke                 hides   1 for smoke nothing can follow you through
  sees      a camera's picture: 1 an old tube, 2 color, 3 in the dark              beeps   1 if it beeps at what's behind

And what's electric, or half so (com.reiko.cars.electric):

  modules  how many modules a battery case has room for   store   what a module or a hybrid's pack holds, in tens of thousands of MJ
  push     the horsepower that can be drawn from it       fill    the MJ a tick that can be put in it, or through a charge port
  alone    1 for a manager that works each module by itself, so an odd one doesn't hold back the rest
  gives    a share added to what the whole pack gives     takes   and to how fast it takes a charge
  chill    how cold a pack's kept, 0 to 1                 ring    1 for a charge port with a ring of light round it
  assist   an electric motor's horsepower, beside an engine's                 across  1 if it turns the wheels the engine doesn't
  belt     1 if it only turns the engine, and can't move the car by itself    plug    1 for a hybrid's pack that's charged at home
  makes    the MJ a tick a range extender makes           thirst  gasoline it burns for that, against an ordinary one
  corner   how far up an electric motor's revs its torque lasts, over the ordinary                  regen   how well it brakes, over the ordinary
  solar    the MJ a tick a roof makes in full sun         housing 1 for a motor's housing, that's built up on an Engine Stand

And what turns the wheels, built up by hand (com.reiko.cars.gears; the parts are in gearlist.py):

  case     what's built up in it: 1 a gearbox, 2 a driveline, 3 an axle
  holds    the most horsepower it takes for long: more, and it may break      loss    power lost in it, as a share
  whine    how loudly its gears whine, 0 to 1                   chills  how much more what's under a cover takes, as a share
  dogs     1 for dog rings, which go in without the clutch      jolts   how much harder they go in, as a share
  bites    the horsepower a clutch disc holds before it slips   clamps  how hard a pressure plate squeezes it (1)
  grabs    how suddenly it takes hold, 0 to 1                   lasts   how slowly it wears (1)
  splits   1 for what shares the work out between front and back
  up       how many teeth a gear, or a pinion, can be cut with at the most; or a hundred, for what's worn away by the hundredth

And what runs an engine by computer (com.reiko.cars.tune):

  maps     1 for a computer with a fuel map and a spark map in it             plugs   1 if it needs no wiring
  trims    how far from the factory's map it can go, in steps                 boosts  how much more boost it can ask for, in hundredths
  overs    how far past the redline it'll let the engine turn, in hundredths  launches  1 for launch control
  hears    1 if it notes where it heard the engine knock                      saves   1 if it takes the spark back when it does

And how it's held up and steered (com.reiko.cars.setup; the parts are in setuplist.py, and what people make for themselves in springlist.py):

  mounts   1 for a suspension that needs springs and shocks of its own
  camber   how far its wheels can be leaned in at the top on an alignment rack, in degrees (and out, a third of that)
  stiff    how stiff its springs are (1)             damps   how hard its shocks hold them back (1); each click's a tenth
  antiroll how much a sway bar adds to them when it leans, as a share         ends    1 for one that's only at the front, 2 at the back
  lock     degrees more its front wheels turn        rears   the most its back ones do

And with more axles than two, or with all of its wheels turning (com.reiko.cars.axles; the parts are in axlelist.py):

  drives   1 for an axle that's driven               steers  how far its wheels turn, in degrees; and trails 1 if they only follow
  lifts    1 for one that can be lifted off the road up, down  how far ahead of the back axle it goes on, and how far behind, in pixels
  crab     how far the back wheels turn with the front ones, or against them, once they've been asked to
  pivots   1 if every wheel turns as far as it likes: the car goes sideways, and spins on the spot

And how it's blown (com.reiko.cars.turbo; the parts are in turbolist.py, and 4 is the "case" of a turbo's core):

  turbos   how many there are, all alike             small, large   the sizes of wheel there's room for, in millimeters
  rubs     how hard its bearings hold it back (1)    eats    how much exhaust it takes to get going (1)
  heavy    what a wheel weighs, for its size (1)     edge    how fast its edge can go (1)
  flows    how much air goes through it, for its size (1)    passes  how much exhaust gets by it (1)
  passage  how wide it is round the exhaust wheel, 0.63 for an ordinary one
  surges   how soon the air goes back through a wheel that's too big (1)      whistle  how loud its mouth is, 0 to 1
  springs  the psi a wastegate holds it at as it comes, and "adds" how many more it can be wound up by
  lets     the horsepower's worth of exhaust that gets out past it before the boost creeps up
  bursts   the psi charge pipes hold on to           soaks   the share of the heat an intercooler takes out at its best
  core     the horsepower's worth of air that goes through one without hurrying            litres   the room there is in it
  lets_go  what a blow-off valve does with the air: 1 sends it round again, 2 lets it out, 3 keeps the turbo going without it

A supercharger that's built by hand has numbers of its own (com.reiko.cars.blower): those are in blowerlist.py, with its parts; 5 is the "case" of one.

And how it's fed (com.reiko.cars.fuel; the parts are in fuellist.py, and 5, 6 and 7 are the "cases" of a carburetor, a fuel injection and a pump):

  barrels  how many throats a carburetor has, and "plates" how many throttles a fuel injection does: 0 for one to each cylinder
  small, large, blank   the sizes there's room for in it, and the size a thing in it is that's as it came, in millimeters
  signal   how much of a hurry the air has to be in before a throat pulls evenly, against all it lets by
  flows    how much gets through it, for its size (1)         feeds  the share of its air a float bowl keeps up with; or the horsepower, for a rail
  spills   how much goes to one side in a corner (1)          squirts  how much a squirter gives it when somebody stamps on the pedal
  fussy    how much it matters that jets aren't right (1)     tall   how far horns stick up, in pixels
  top, bottom   the power they add at the top of the revs, and at the bottom          hush  how much of the roar a filter keeps in
  turndown how many times too big injectors can be and still idle                     squeezes  1 for what works at a thousand bar, and for what needs that
  calms    how much later it knocks                           follows  1 for a regulator that adds the boost on
  bar      the most a pump can push                           bars   the most a line holds
  count, swept   how many rotors a pump has, and how much each square millimeter of one moves               loses  the share of that it loses to every bar
  electric 1 for a pump that wants a motor                    drive  1 for an arm on the camshaft, 2 for a motor        turns  how fast it goes (1)
  clogs    how soon it's full of dirt (1)                     hum    how loud a pump is
  shell    what a tank's sheets weigh, against steel's        foam   1 for one full of that

And its nitrous, for one that's been built by hand (com.reiko.cars.nitrous; the parts are in nitrouslist.py, and 8 and 9 are the "cases" of a bottle and a stage):

  shell    what a bottle's walls weigh, against steel's       bursts the psi its safety disc lets go at
  lets     the horsepower's worth of nitrous, or of fuel for it, that a valve or a solenoid lets by
  shuts    1 for a valve that shuts by itself when a line's let go                        leaves the share of a bottle a siphon doesn't reach, pulling away hard
  keeps    1 for what keeps a bottle warm; or how long what's in a line stays liquid (1)  warms  1 for what holds one at its best with electricity
  bars     the most psi a line holds                          slow   how long it takes to fill, for its size (1)
  dry      1 for a nozzle with no fuel of its own             most   the most horsepower a stage sprays, and "each" 1 for a nozzle to every cylinder
  spreads, mist   how much more of it burns, for being spread about or sprayed finer
  window   1 for a controller that waits for the revs; "stages" for one that brings them in one after another; "ramps" for one that can do that gently
  purge    where one comes out: 1 in front of the windshield, 2 behind the front wheels, 3 up at the back of the hood

And how it's kept cool (com.reiko.cars.cooling; the parts are in coolinglist.py, and 8 and 9 are the "cases" of a radiator and a water pump):

  sheds    how much heat a radiator's core gets rid of for its size (1); or the horsepower's worth that pipes do on the way
  rank, ranks how thick each row of its tubes is, in centimeters, and the most there can be          metal  what it weighs for its size
  bars     the most pressure it holds, in bar, and what hoses do                                     cap    what a radiator cap holds it at
  spun     what turns a fan, or a water pump: 1 a belt, 2 a belt with a clutch, 3 a motor            fans   how many there are side by side
  moves    how much a fan or a pump moves, for its size (1)                                          draws  what it takes out of the battery
  covers   how much of a core that the fan doesn't reach a shroud lets it pull through, 0 to 1       blocks how much wind it keeps out, at speed
  ducts    how much more of the wind goes through it                                                 returns  the share of what boils over that it gets back
  pint     how much more coolant there's room for, as a share
  flows    how much an impeller moves, or a thermostat lets by (1)                                   tip    how fast one can go before it only makes froth (1)
  melts    what a thermostat opens at, in degrees C                                                  burns  fuel burned, for how warm that keeps it (1)
  sinks    how much heat an oil cooler gets rid of for its size (1)                                  share  the most of an engine's heat that goes into its oil
  fanned   1 if it has a fan of its own                                                              wets   1 for one that's cooled by the coolant
"""

import assistlist
import blowerlist
import axlelist
import brakelist
import bikeslist
import emergencylist
import gearlist
import headerlist
import mufflerlist
import bodykitlist
import securitylist
import expeditionlist
import farmlist
import fuellist
import nitrouslist
import coolinglist
import setuplist
import springlist
import turbolist
import workshoplist

MATERIALS = {
    "iron": "#c:ingots/iron", "iron_block": "#c:storage_blocks/iron", "nugget": "#c:nuggets/iron", "copper": "#c:ingots/copper",
    "gold": "#c:ingots/gold", "redstone": "#c:dusts/redstone",
    "quartz": "#c:gems/quartz", "glass": "#c:glass_panes", "leather": "#c:leathers", "wool": "#minecraft:wool",
    "planks": "#minecraft:planks", "coal": "#minecraft:coals", "slime": "#c:slime_balls",
    "string": "#c:strings", "chain": "minecraft:chain", "kelp": "minecraft:dried_kelp",
    "bars": "minecraft:iron_bars", "glowstone": "#c:dusts/glowstone", "blaze": "minecraft:blaze_powder",
    "bucket": "minecraft:bucket", "chest": "#c:chests/wooden", "crate": "minecraft:barrel", "bone": "#c:bones",
    "amethyst": "#c:gems/amethyst", "piston": "minecraft:piston", "clock": "minecraft:clock", 
    "iron_gear": "#c:gears/iron", "gold_gear": "#c:gears/gold",
    "diamond_gear": "#c:gears/diamond", "tire": "reikocars:tire", "battery": "reikocars:battery_pack", "white": "#c:dyes/white",
    "black": "#c:dyes/black", "yellow": "#c:dyes/yellow", "red": "#c:dyes/red", "blue": "#c:dyes/blue",
    "lime": "#c:dyes/lime", "pink": "#c:dyes/pink", "diamond": "#c:gems/diamond", "stick": "#c:rods/wooden", "cobble": "#c:cobblestones",
    "compass": "minecraft:compass", "paper": "minecraft:paper", "spruce": "minecraft:spruce_sapling", "feather": "#c:feathers",
    "lantern": "minecraft:lantern", "honeycomb": "minecraft:honeycomb", "pearl": "#c:ender_pearls",
    "brick": "minecraft:brick", "campfire": "minecraft:campfire", "furnace": "minecraft:furnace", "bench": "minecraft:crafting_table", "bamboo": "minecraft:bamboo",
    "hay": "minecraft:hay_block", "wheat": "#c:crops/wheat", "cocoa": "minecraft:cocoa_beans", "ice": "minecraft:ice",
}

# What each is worth, in dollars. A part's worth what it's made of, and a dealership goes by that when it's offered a custom car.
VALUES = {
    "iron": 2, "iron_block": 18, "nugget": .22, "copper": 1, "gold": 5, "redstone": .4, "quartz": .8, "glass": .15, "leather": 1.5, "wool": .5,
    "planks": .1, "coal": .6, "slime": 1, "string": .3, "chain": 2.5, "kelp": .1, "bars": .75, "glowstone": .5, "blaze": 1, "bucket": 6,
    "chest": .8, "crate": .7, "bone": .2, "amethyst": .5, "piston": 3.5, "clock": 21, "iron_gear": 9, "gold_gear": 30, "diamond_gear": 80,
    "tire": 4, "battery": 30, "white": .3, "black": .3, "yellow": .3, "red": .3, "blue": .3,
    "lime": .3, "pink": .3, "diamond": 20, "stick": .05, "cobble": .05, "compass": 9, "paper": .1, "spruce": .3, "feather": .2, "lantern": 2.4,
    "honeycomb": .6, "pearl": 4,
    "brick": .3, "campfire": 2, "furnace": .4, "bench": .4, "bamboo": .05, "hay": 1.8, "wheat": .2, "cocoa": .3, "ice": .2,
}

# The frames: name, kilograms, materials, the line about it.
FRAMES = {
    "micro_frame": ("Micro Car Frame", 180, "10 iron, 2 iron_gear", "Tiny. Two seats, and room for only the smallest engines."),
    "compact_frame": ("Compact Frame", 240, "14 iron, 3 iron_gear", "Short and easy to park, with four seats and a four-cylinder's worth of engine bay."),
    "midsize_frame": ("Midsize Frame", 290, "18 iron, 4 iron_gear", "Four doors, four seats, and room for almost any engine."),
    "cruiser_frame": ("Long Cruiser Frame", 360, "22 iron, 4 iron_gear", "A long hood and a long trunk. Anything fits under that hood."),
    "sport_frame": ("Low Sport Frame", 220, "16 iron, 2 gold_gear, 4 iron_gear", "Low and wide, with two seats and the lowest hood there is."),
    "hot_rod_frame": ("Hot Rod Frame", 230, "16 iron, 4 iron_gear", "Two old-fashioned rails, big back wheels, and an engine out in front of you."),
    "buggy_frame": ("Tube Buggy Frame", 170, "14 iron, 6 bars, 2 iron_gear", "Bent tube and not much else, with its engine behind the seats."),
    "limo_frame": ("Stretch Limo Frame", 520, "34 iron, 6 iron_gear", "Eight seats, in four rows. Give it plenty of engine."),
    "pickup_frame": ("Pickup Frame", 340, "22 iron, 4 iron_gear", "A ladder frame with a cab for two and room for a bed. Tows small trailers."),
    "monster_frame": ("Monster Truck Frame", 640, "2 iron_block, 18 iron, 6 iron_gear", "A truck's frame hung in a cage of tubes, on axles made for tires as tall as you are."),
    "off_road_frame": ("Off-Road Frame", 360, "24 iron, 5 iron_gear", "Stands tall on big wheels, with four seats. Tows small trailers."),
    "hauler_frame": ("Heavy Hauler Frame", 520, "4 iron_block, 8 iron, 6 iron_gear", "Doubled rails and a tow hitch. Pulls any small trailer without slowing much."),
    "multi_axle_frame": ("Multi-Axle Truck Frame", 610, "5 iron_block, 6 iron, 6 iron_gear", "A cab, and then rails and rails and rails. Room behind it for a third axle, and a fourth."),
    "van_frame": ("Van Frame", 380, "24 iron, 4 iron_gear", "Two seats up front and all the rest for cargo."),
    "highboy_frame": ("Highboy Frame", 235, "18 iron, 4 iron_gear, 1 gold", "Boxed rails off something from the thirties, with a narrow nose and all four wheels out in the open. Two seats, and room for any engine."),
    "lowrider_frame": ("Lowrider Frame", 385, "24 iron, 5 iron_gear, 1 gold", "Two long doors, four seats, and a trunk you could sleep in. Long, wide, and as low as you let it."),
    "trike_frame": ("Three-Wheeler Frame", 150, "9 iron, 2 iron_gear, 1 chain", "Two wheels in front, one behind on a chain, and two seats. Light and quick to turn."),
    "roadster_frame": ("Classic Roadster Frame", 225, "16 iron, 2 planks, 4 iron_gear", "A long nose, a short tail and curves all over. Two seats, and room for any engine."),
    "day_cab_frame": ("Day Cab Rig Frame", 1150, "6 iron_block, 14 iron, 8 iron_gear", "A tractor for short trips: a cab for two, and a deck for a fifth wheel."),
    "long_nose_frame": ("Long-Nose Rig Frame", 1550, "9 iron_block, 12 iron, 10 iron_gear", "The one with the hood out in front of it. Two back axles, and room for a big sleeper."),
    "cabover_frame": ("Cabover Rig Frame", 1400, "8 iron_block, 12 iron, 10 iron_gear", "Its cab sits right on top of the engine, so it has no hood. Two back axles, and room for a sleeper."),
    "school_bus_frame": ("School Bus Frame", 1250, "6 iron_block, 20 iron, 8 iron_gear", "Seven rows of seats behind a truck's nose. Give it a diesel."),
    "coach_frame": ("Coach Frame", 1350, "7 iron_block, 18 iron, 8 iron_gear", "Flat in front, with its engine in the back and eight rows of seats between."),
}

# The trailers' frames, the same.
TRAILERS = {
    "small_trailer_frame": ("Small Trailer Frame", 110, "10 iron, 1 iron_gear", "One axle, and as long as a bed. Goes on a tow ball."),
    "tandem_trailer_frame": ("Tandem Trailer Frame", 210, "16 iron, 2 iron_gear", "Room for a car, on one axle or two. Goes on a tow ball."),
    "long_trailer_frame": ("Deck-Over Trailer Frame", 420, "3 iron_block, 3 iron_gear", "Long and wide, with its bed over the wheels. Two axles or three. Goes on a tow ball."),
    "gooseneck_trailer_frame": ("Gooseneck Trailer Frame", 560, "4 iron_block, 3 iron_gear", "Reaches over a truck's bed to a fifth wheel. Two axles or three, with four wheels each."),
    "semi_trailer_frame": ("Semi Trailer Frame", 780, "5 iron_block, 4 iron_gear", "Nine blocks long, for a semi's fifth wheel, or a heavy hauler's. Two axles or three."),
    "lowboy_trailer_frame": ("Lowboy Trailer Frame", 980, "6 iron_block, 4 iron_gear", "Dips almost to the ground between neck and wheels, for the biggest machines there are."),
}

# What a car built on each is called.
CAR_NAMES = {
    "small_trailer_frame": "Custom Small Trailer", "tandem_trailer_frame": "Custom Tandem Trailer", "long_trailer_frame": "Custom Deck-Over Trailer",
    "gooseneck_trailer_frame": "Custom Gooseneck", "semi_trailer_frame": "Custom Semi Trailer", "lowboy_trailer_frame": "Custom Lowboy",
    "micro_frame": "Custom Micro Car", "compact_frame": "Custom Compact", "midsize_frame": "Custom Midsize", "cruiser_frame": "Custom Cruiser",
    "sport_frame": "Custom Sport Car", "hot_rod_frame": "Custom Hot Rod", "buggy_frame": "Custom Buggy", "limo_frame": "Custom Limo",
    "pickup_frame": "Custom Pickup", "off_road_frame": "Custom Off-Roader", "hauler_frame": "Custom Hauler", "multi_axle_frame": "Custom Multi-Axle Truck", "van_frame": "Custom Van", "monster_frame": "Custom Monster Truck",
    "highboy_frame": "Custom Highboy", "lowrider_frame": "Custom Lowrider",
    "trike_frame": "Custom Three-Wheeler", "roadster_frame": "Custom Roadster",
    "day_cab_frame": "Custom Day Cab", "long_nose_frame": "Custom Long-Nose Rig", "cabover_frame": "Custom Cabover", "school_bus_frame": "Custom School Bus",
    "coach_frame": "Custom Coach",
}

PARTS = {
    # ---- engines ----
    "engine_i3": ("Inline-Three Engine", 70, "8 iron, 3 iron_gear, 3 redstone, 1 piston", dict(hp=75, size=1, burn=.62, heat=.9, redline=1.18, rpm=5600, litres=1.0, cylinders=3), "Three little cylinders. Slow, but it sips fuel."),
    "engine_flat4": ("Flat-Four Engine", 95, "10 iron, 3 iron_gear, 3 redstone, 2 piston", dict(hp=92, size=1, burn=.75, heat=.75, air=1, redline=.95, rpm=5000, litres=1.6, cylinders=4), "Air-cooled: it needs no radiator."),
    "engine_i4": ("Inline-Four Engine", 110, "12 iron, 4 iron_gear, 4 redstone, 2 piston", dict(hp=145, size=2, burn=.85, redline=1.08, rpm=6200, litres=2.0, cylinders=4), "Honest, light and cheap to run."),
    "engine_rotary": ("Rotary Engine", 85, "10 iron, 4 iron_gear, 2 gold_gear, 4 redstone", dict(hp=205, size=1, burn=1.35, heat=1.3, redline=1.4, rpm=8000, litres=1.3, cylinders=2), "Tiny and screams. Drinks fuel and runs hot."),
    "engine_v6": ("V6 Engine", 150, "16 iron, 5 iron_gear, 5 redstone, 3 piston", dict(hp=245, size=2, redline=1.0, rpm=6200, litres=3.0, cylinders=6), "Six cylinders folded up short enough for a compact."),
    "engine_i6": ("Inline-Six Engine", 165, "18 iron, 5 iron_gear, 5 redstone, 3 piston", dict(hp=275, size=3, burn=.96, heat=.95, redline=1.04, rpm=6000, litres=3.2, cylinders=6), "Long, smooth and strong."),
    "engine_v8": ("V8 Engine", 210, "22 iron, 6 iron_gear, 1 gold_gear, 6 redstone, 4 piston", dict(hp=355, size=3, burn=1.25, redline=.84, rpm=5600, litres=5.0, cylinders=8), "The one with the rumble."),
    "engine_big_v8": ("Big-Block V8 Engine", 270, "3 iron_block, 8 iron_gear, 2 gold_gear, 8 redstone, 4 piston", dict(hp=490, size=4, burn=1.6, heat=1.1, redline=.74, rpm=5200, litres=7.4, cylinders=8), "Too much engine. Needs a big bay and a big radiator."),
    "engine_v12": ("V12 Engine", 260, "3 iron_block, 6 iron_gear, 4 gold_gear, 1 diamond_gear, 8 redstone, 6 piston", dict(hp=610, size=4, burn=1.7, heat=1.1, redline=1.22, rpm=7600, litres=6.0, cylinders=12), "Twelve cylinders, and the noise to go with them."),
    "engine_diesel_i4": ("Diesel Four Engine", 180, "18 iron, 6 iron_gear, 3 redstone, 3 piston", dict(hp=155, size=3, burn=.75, heat=.85, fuel=1, redline=.8, carry=.15, rpm=3800, litres=2.5, cylinders=4), "Slow to rev and pulls like a mule. Burns diesel, and needs no ignition."),
    "engine_diesel_i6": ("Diesel Six Engine", 330, "4 iron_block, 8 iron_gear, 2 gold_gear, 4 redstone, 4 piston", dict(hp=335, size=4, burn=1.0, heat=.9, fuel=1, redline=.64, carry=.35, rpm=3000, litres=6.7, cylinders=6), "A truck engine. Burns diesel, and needs no ignition."),
    "engine_electric": ("Single Electric Motor", 80, "10 iron, 10 copper, 2 gold_gear, 6 redstone", dict(hp=190, size=1, heat=.2, fuel=2, redline=1.1, rpm=9000), "Silent and quick off the line. Needs a battery pack and a single-speed drive."),
    "engine_electric_dual": ("Dual Electric Motors", 150, "16 iron, 20 copper, 3 gold_gear, 1 diamond_gear, 10 redstone", dict(hp=440, size=2, burn=1.5, heat=.2, fuel=2, redline=1.3, rpm=9500), "Two motors on one shaft. Needs a battery pack and a single-speed drive."),
    # ---- what bolts to the engine ----
    "intake_stock": ("Stock Air Filter", 6, "4 iron, 1 wool", dict(high=.9, roar=.1), "A tin box with a paper filter in it."),
    "intake_cold_air": ("Cold Air Intake", 5, "4 iron, 1 iron_gear, 1 slime", dict(power=.05, high=.9, roar=.35), "A cone filter on a pipe to where the air's cooler."),
    "intake_carburetors": ("Twin Carburetors", 9, "6 iron, 2 iron_gear, 1 copper", dict(power=.10, high=2.6, heat=.04, roar=.6), "Stands tall: check it clears the hood."),
    "intake_stacks": ("Velocity Stacks", 8, "6 iron, 1 gold_gear, 2 copper", dict(power=.14, high=2.55, heat=.05, roar=.85), "One polished trumpet for each cylinder. They like to stick out of the hood."),
    "turbo_single": ("Single Turbo", 14, "6 iron, 2 iron_gear, 1 gold_gear, 2 copper", dict(power=.35, heat=.30, up=6, down=3), "Spun by the exhaust. More power, and more heat."),
    "turbo_twin": ("Twin Turbos", 24, "10 iron, 2 iron_gear, 2 gold_gear, 4 copper", dict(power=.55, heat=.48, up=6, down=3), "Two of them. Bring a big radiator."),
    "supercharger_roots": ("Roots Supercharger", 34, "12 iron, 4 iron_gear, 1 gold_gear", dict(power=.48, heat=.42, high=3.2, up=4, down=2), "Sits on top of the engine and whines. Won't fit under an ordinary hood."),
    "supercharger_centrifugal": ("Centrifugal Supercharger", 18, "8 iron, 3 iron_gear, 1 gold_gear, 1 copper", dict(power=.40, heat=.32, up=4, down=2), "Belt-driven, tucked in beside the engine."),
    "ignition_distributor": ("Distributor", 4, "3 iron, 2 redstone, 1 copper", dict(up=4, down=4), "Points, a cap and a nest of wires."),
    "ignition_coils": ("Coil Packs", 3, "2 iron, 3 redstone, 3 copper", dict(power=.03, up=6, down=6), "A coil for each spark plug."),
    "ignition_race": ("Race Ignition", 3, "2 iron, 4 redstone, 2 copper, 1 gold", dict(power=.07, up=8, down=8), "A fat blue spark, every time."),
    "alternator_stock": ("Alternator", 7, "4 iron, 4 copper, 1 redstone", dict(charge=1), "Keeps the battery up while you drive."),
    "alternator_high": ("High-Output Alternator", 9, "5 iron, 8 copper, 2 redstone, 1 gold", dict(charge=2.4), "Runs every light you have, and fills a flat battery fast."),
    "radiator_small": ("Small Radiator", 5, "4 iron, 2 copper", dict(cool=150), "Enough for a small engine on a cool day."),
    "radiator_standard": ("Radiator", 9, "6 iron, 4 copper", dict(cool=300), "Keeps an ordinary engine happy."),
    "radiator_large": ("Large Radiator", 14, "8 iron, 8 copper", dict(cool=540), "Two fans and three rows of tube, for big engines."),
    "radiator_desert": ("Desert Radiator", 16, "8 iron, 10 copper, 1 bucket, 1 lime", dict(cool=620, hot=.5, current=.25), "All copper, with two big fans, a bottle to boil into and a bag of water hung out front. Shrugs off half of a hot day."),
    "radiator_race": ("Race Radiator", 9, "6 iron, 10 copper, 1 gold_gear", dict(cool=900), "Polished aluminum. Cools almost anything."),
    "battery_standard": ("Car Battery", 15, "3 iron, 2 copper, 2 redstone", dict(charge=100), "Starts the engine and runs the lights."),
    "battery_heavy": ("Heavy-Duty Battery", 24, "5 iron, 4 copper, 4 redstone", dict(charge=220), "Twice the size, for lots of lights or no alternator."),
    "battery_lithium": ("Lithium Battery", 5, "2 iron, 4 copper, 3 redstone, 1 quartz", dict(charge=160), "Weighs next to nothing."),
    "nitrous_single": ("Nitrous Kit", 9, "4 iron, 2 copper, 2 blaze", dict(shots=160), "One blue bottle. Hold the nitrous key for a shove; refill it with blaze powder."),
    "nitrous_twin": ("Twin Nitrous Kit", 17, "8 iron, 4 copper, 4 blaze, 1 gold", dict(shots=340), "Two blue bottles, for a longer shove."),
    # ---- fuel ----
    "tank_small": ("Small Fuel Tank", 8, "4 iron, 1 bucket", dict(tank=3), "Light, and soon empty."),
    "tank_standard": ("Fuel Tank", 14, "6 iron, 1 bucket", dict(tank=6), "Six buckets."),
    "tank_long_range": ("Long-Range Fuel Tank", 24, "10 iron, 2 bucket", dict(tank=12), "Twelve buckets, for a long way from a pump."),
    "tank_race": ("Fuel Cell", 7, "4 iron, 1 bucket, 2 slime, 1 gold", dict(tank=4, armor=.05), "Foam-filled and light."),
    "pack_small": ("Small Battery Pack", 160, "8 iron, 2 battery", dict(tank=6), "Goes where the fuel tank would, in an electric build. Charge it at a charging station."),
    "pack_large": ("Large Battery Pack", 330, "14 iron, 4 battery, 2 gold", dict(tank=14), "More than twice as far on a charge, and more than twice the weight."),
    "pump_mechanical": ("Mechanical Fuel Pump", 2, "2 iron, 1 iron_gear", dict(rating=260, up=2, down=2), "Driven off the engine. Feeds up to 260 hp."),
    "pump_electric": ("Electric Fuel Pump", 2, "2 iron, 1 copper, 1 redstone", dict(rating=520, up=3, down=3), "Feeds up to 520 hp."),
    "pump_high_flow": ("High-Flow Fuel Pump", 3, "3 iron, 2 copper, 2 redstone, 1 gold_gear", dict(rating=1600, up=4, down=4), "Feeds anything."),
    # ---- power to the wheels ----
    "transmission_auto3": ("3-Speed Automatic", 75, "10 iron, 4 iron_gear", dict(rating=300, gears=1.0, pull=.92, ratios=3), "Slushy and simple."),
    "transmission_auto8": ("8-Speed Automatic", 90, "14 iron, 6 iron_gear, 2 gold_gear, 2 redstone", dict(rating=700, gears=1.55, pull=1.08, ratios=8), "Always in the right gear."),
    "transmission_manual4": ("4-Speed Manual", 45, "8 iron, 5 iron_gear", dict(rating=360, gears=1.12, pull=1.02, speeds=4), "Tough and old. Shift it yourself, or let it."),
    "transmission_manual5": ("5-Speed Manual", 48, "9 iron, 6 iron_gear", dict(rating=400, gears=1.3, pull=1.05, speeds=5), "The one most cars should have. Shift it yourself, or let it."),
    "transmission_manual6": ("6-Speed Manual", 55, "10 iron, 6 iron_gear, 1 gold_gear", dict(rating=560, gears=1.5, pull=1.1, speeds=6), "Close gears for fast cars."),
    "transmission_sequential": ("Sequential Gearbox", 42, "10 iron, 4 gold_gear, 1 diamond_gear", dict(rating=1100, gears=1.75, pull=1.2, speeds=6, sequential=1), "Straight-cut gears out of a race car. Up and down without the clutch."),
    "transmission_heavy": ("Heavy-Duty Transmission", 130, "2 iron_block, 8 iron_gear", dict(rating=1000, gears=1.0, pull=1.12, carry=.25, ratios=5), "Low gears for towing."),
    "transmission_cvt": ("CVT", 40, "8 iron, 3 iron_gear, 2 chain", dict(rating=190, gears=1.05, pull=1.04, burn=.88), "One belt and no gears. Saves fuel; hates power."),
    "transmission_single": ("Single-Speed Drive", 28, "8 iron, 3 iron_gear, 1 gold_gear", dict(rating=1000, gears=1.5, pull=1.18), "All an electric motor needs."),
    "drive_front": ("Front-Wheel Drive", 30, "6 iron, 2 iron_gear", dict(traction=.66, loss=.02, snow=.06), "Light, and it pulls itself through snow."),
    "drive_rear": ("Rear-Wheel Drive", 38, "7 iron, 2 iron_gear", dict(traction=.8, loss=.04), "A driveshaft to the back wheels."),
    "drive_rear_carbon": ("Carbon Rear-Wheel Drive", 18, "5 iron, 1 gold_gear, 6 coal", dict(traction=.8, loss=.01), "The same, with a carbon-fiber shaft."),
    "drive_all": ("All-Wheel Drive", 62, "10 iron, 4 iron_gear, 1 gold_gear", dict(traction=.96, loss=.07, rough=.25, snow=.12), "Power to every wheel, on any road."),
    "drive_four": ("Four-Wheel Drive", 90, "14 iron, 6 iron_gear", dict(traction=.9, loss=.10, rough=.5, snow=.14, carry=.1, low=2.7), "A transfer case for mud, sand and hills."),
    "drive_crawler": ("Crawler Four-Wheel Drive", 112, "18 iron, 9 iron_gear, 1 yellow", dict(traction=.9, loss=.12, rough=.52, snow=.14, carry=.12, low=4.2), "Two transfer cases, one behind the other. In low you could get out and walk beside it."),
    "diff_open": ("Open Differential", 24, "5 iron, 2 iron_gear", dict(up=5, down=5), "Lets the wheels turn as they like."),
    "diff_limited": ("Limited-Slip Differential", 27, "6 iron, 2 iron_gear, 1 gold_gear", dict(traction=.08, turn=.03, up=5, down=5, slip=1), "Puts the power down out of corners."),
    "diff_locking": ("Locking Differential", 32, "8 iron, 4 iron_gear", dict(traction=.12, rough=.15, turn=-.05, up=5, down=5, slip=2), "Both wheels turn together, whatever's under them."),
    "diff_welded": ("Welded Differential", 25, "6 iron, 1 coal", dict(traction=.10, rough=.15, turn=-.10, slip=3, up=5, down=5), "Somebody ran out of money and had a welder. It's locked, front and back and for good, and it chirps round corners."),
    "diff_air": ("Air Lockers", 37, "10 iron, 4 iron_gear, 3 copper, 2 redstone", dict(traction=.12, rough=.2, slip=2, both=1, compressor=1, up=5, down=5), "One at each end, and a little compressor to work them. It does the tires too."),
    "exhaust_stock": ("Stock Exhaust", 18, "6 iron", dict(loud=1, bare=1.5, free=.18, pipe=2.8, deep=.3, rasp=.05, can=1), "One pipe and a big quiet muffler."),
    "exhaust_dual": ("Dual Exhaust", 24, "10 iron", dict(power=.04, loud=1.15, bare=1.6, free=.3, pipe=2.8, split=.9, deep=.25, rasp=.15, can=1), "A pipe for each side."),
    "exhaust_straight": ("Straight Pipe", 11, "7 iron, 1 copper", dict(power=.07, loud=1.6, bare=1.6, free=.92, pipe=2.6, rasp=.6), "No muffler at all. Your neighbors will know."),
    "exhaust_side": ("Side Pipes", 20, "10 iron, 2 copper", dict(power=.06, loud=1.45, bare=1.75, free=.7, pipe=1.0, split=1, rasp=.45), "Out by the doors, where you can hear them."),
    "exhaust_stacks": ("Exhaust Stacks", 26, "12 iron", dict(power=.05, loud=1.35, carry=.05, bare=1.65, free=.55, pipe=2.0, split=.8, deep=.35, rasp=.3), "Two chrome chimneys behind the cab."),
    "exhaust_titanium": ("Titanium Exhaust", 8, "6 iron, 1 gold, 2 amethyst", dict(power=.10, loud=1.3, bare=1.6, free=.6, pipe=2.2, split=.2, rasp=.75, can=1), "Weighs nothing and turns blue."),
    "exhaust_x_pipe": ("X-Pipe Exhaust", 15, "8 iron, 1 gold_gear", dict(power=.08, loud=1.25, bare=1.65, free=.5, pipe=2.4, split=.1, rasp=.5, can=1), "Both banks cross over under the floor and come out in step: a higher, sharper note."),
    "exhaust_zoomies": ("Zoomies", 9, "8 iron, 2 copper", dict(power=.09, loud=2, bare=2, free=1, pipe=.5, split=1, rasp=.9, short=1), "One short pipe for each cylinder, straight up and out. There's nowhere to put a muffler."),
    # ---- what goes on the pipes: a muffler ----
    "muffler_stock": ("Stock Muffler", 9, "4 iron, 1 wool", dict(hush=.68, free=.18, deep=.3), "An oval can full of baffles. It's what your neighbors would pick."),
    "muffler_silencer": ("Luxury Silencer", 15, "6 iron, 3 wool", dict(hush=.42, free=0, deep=.8, power=-.02, up=3, down=3), "Twice the size, twice the packing. Is it even running?"),
    "muffler_turbo": ("Turbo Muffler", 8, "4 iron, 1 iron_gear, 1 wool", dict(hush=.76, free=.36, deep=.2, power=.01, up=3, down=3), "Packing instead of baffles. A bit freer and a bit smoother."),
    "muffler_chambered": ("Chambered Muffler", 8, "5 iron", dict(hush=.86, free=.46, deep=.4, rasp=.35, chop=.65, power=.02), "Empty rooms with holes between. The chop you hear at every stop light."),
    "muffler_glasspack": ("Glasspack", 5, "4 iron, 2 glass", dict(hush=.93, free=.68, deep=.15, rasp=.55, chop=.25, power=.02, up=3, down=3), "A straight tube wrapped in fiberglass. It raps and it crackles."),
    "muffler_race": ("Race Can", 4, "3 iron, 1 gold_gear", dict(hush=.97, free=.8, rasp=.75, power=.03, up=3, down=3), "Only there because the rules say there has to be one."),
    "muffler_carbon": ("Carbon Fiber Muffler", 3, "3 iron, 4 coal, 1 gold", dict(hush=.88, free=.6, deep=.15, rasp=.5, power=.03, up=3, down=3), "As light as they come, and a hollow, throaty note."),
    "muffler_valved": ("Valved Muffler", 11, "5 iron, 1 gold_gear, 1 redstone", dict(hush=.5, free=.08, deep=.5, power=.03, valve=1), "There's a valve in it. Shut for the neighbors, open for the tunnel."),
    "muffler_delete": ("Muffler Delete", 2, "2 iron", dict(hush=1, free=.95, rasp=.65, power=.03), "A piece of pipe where the muffler was."),
    "muffler_whistler": ("Whistle Tip Muffler", 7, "4 iron, 1 copper", dict(hush=.92, free=.5, rasp=.3, whistle=.85), "Someone welded a plate across the pipe. It's only for the sound, and that's the trouble."),
    # ---- steering, suspension and brakes ----
    "steering_manual": ("Manual Steering Box", 12, "5 iron, 1 iron_gear", dict(turn=.9), "Heavy going when you're parking."),
    "steering_power": ("Power Steering", 18, "6 iron, 2 iron_gear, 1 slime", dict(turn=1), "Turns with one finger."),
    "steering_quick": ("Quick-Ratio Rack", 10, "5 iron, 1 gold_gear", dict(turn=1.14), "Half a turn from lock to lock."),
    "suspension_leaf": ("Leaf Springs", 48, "8 iron", dict(turn=-.06, carry=.12, rough=.08), "Old, strong and bouncy."),
    "suspension_stock": ("Stock Suspension", 32, "6 iron, 1 slime", dict(), "Coil springs and ordinary shocks."),
    "suspension_lowered": ("Lowered Suspension", 28, "6 iron, 1 slime, 1 red", dict(lift=-.9, turn=.05, rough=-.1), "Shorter, stiffer springs. Low and quick to turn."),
    "suspension_coilover": ("Coilovers", 24, "6 iron, 1 gold_gear, 1 slime, 1 yellow", dict(lift=-.6, turn=.08, grip=.02, up=3, down=3), "Race shocks inside race springs, set as high or low as you like on a dyno."),
    "suspension_air": ("Air Suspension", 34, "8 iron, 3 slime, 2 redstone", dict(lift=-.4, turn=.03, carry=.08, up=5, down=4, reach=3, sink=2.2, compressor=1), "Rides on bags of air: let it down or pump it up as you drive."),
    "suspension_hydraulic": ("Hydraulics", 58, "10 iron, 4 copper, 1 piston, 2 gold_gear, 4 redstone", dict(turn=-.05, carry=.05, up=4, down=4, reach=7, sink=2.5, hops=1), "Pumps and chrome rams. Raise it, drop it, lean it over, or bounce it off the ground."),
    "suspension_lift": ("Lifted Suspension", 44, "10 iron, 2 slime, 1 red", dict(lift=2.2, turn=-.07, rough=.25, drag=.03, travel=.06), "Long-travel shocks, for getting over things."),
    "suspension_crawler": ("Crawler Suspension", 62, "14 iron, 4 slime, 1 yellow", dict(lift=2.6, turn=-.10, rough=.35, drag=.04, travel=.24), "Axles on long links, with a foot of air under them. One wheel can be on a rock while the other three carry on."),
    "suspension_monster": ("Monster Suspension", 120, "16 iron, 2 iron_gear, 4 slime", dict(lift=1.0, turn=-.06, rough=.4, carry=.05, drag=.03, travel=.12), "Four shocks a corner on bars as long as a leg. It's for landing, not for riding."),
    "suspension_heavy": ("Heavy-Duty Springs", 70, "12 iron, 2 iron_gear", dict(lift=.6, turn=-.08, carry=.25, rough=.1), "Doubled leaf springs, for a load."),
    "sway_bar_steel": ("Steel Sway Bars", 10, "4 iron", dict(turn=.05), "Keeps the body flat through a corner."),
    "sway_bar_race": ("Race Sway Bars", 8, "4 iron, 1 gold_gear", dict(turn=.09), "Thicker, and adjustable."),
    "brake_drum": ("Drum Brake", 9, "3 iron", dict(brake=.62), "Shoes in a drum. Leave plenty of room."),
    "brake_disc": ("Disc Brake", 8, "3 iron, 1 copper", dict(brake=1), "A disc and a caliper."),
    "brake_sport": ("Sport Brake", 7, "4 iron, 1 copper, 1 red", dict(brake=1.25), "Drilled discs and big red calipers."),
    "brake_ceramic": ("Ceramic Brake", 5, "3 iron, 1 gold, 2 quartz", dict(brake=1.5), "Stops like a wall."),
    # ---- wheels ----
    "rim_steel": ("Steel Wheel", 9, "3 iron", dict(), "Painted steel, with holes in it."),
    "rim_hubcap": ("Hubcap Wheel", 10, "3 iron, 1 nugget", dict(), "A steel wheel in its Sunday best."),
    "rim_wire": ("Wire Wheel", 8, "2 iron, 4 nugget", dict(), "Dozens of thin bright spokes."),
    "rim_turbofan": ("Turbofan Wheel", 8, "3 iron, 1 white", dict(cool=.01), "Flat white blades that fan the brakes."),
    "rim_monster": ("Planetary Wheel", 26, "7 iron, 1 iron_gear, 2 nugget", dict(rough=.02, bolted=1), "The last of the gears are in the hub, and the tire's bolted on. It isn't going anywhere."),
    "rim_beadlock": ("Beadlock Wheel", 12, "4 iron, 2 nugget", dict(rough=.015, bolted=1), "A ring of bolts holds the tire on."),
    "rim_five_spoke": ("Five-Spoke Wheel", 7, "3 iron, 1 copper", dict(), "Five straight spokes."),
    "rim_ten_spoke": ("Ten-Spoke Wheel", 6, "3 iron, 1 copper", dict(), "Ten thin spokes."),
    "rim_mesh": ("Mesh Wheel", 7, "3 iron, 2 nugget", dict(), "Crossed spokes and a polished lip."),
    "rim_muscle": ("Muscle Wheel", 9, "3 iron, 1 copper", dict(), "Five fat spokes on a deep rim."),
    "rim_deep_dish": ("Deep-Dish Wheel", 8, "4 iron", dict(), "Mostly lip."),
    "rim_forged": ("Forged Wheel", 4, "3 iron, 1 gold", dict(), "The lightest there is."),
    "tire_worn": ("Worn-Out Tire", 8, "3 kelp", dict(grip=.76, wet=-.12, mud=.3, sand=.45), "There was tread on it once."),
    "tire_standard": ("Road Tire", 8, "1 tire", dict(grip=1), "Fine at everything."),
    "tire_whitewall": ("Whitewall Tire", 8, "1 tire, 1 white", dict(grip=.97), "The same, dressed up."),
    "tire_sport": ("Sport Tire", 8, "1 tire, 1 slime", dict(grip=1.12, snow=-.12, mud=.34, sand=.42), "Sticky on a dry road."),
    "tire_slick": ("Racing Slick", 8, "1 tire, 2 slime", dict(grip=1.26, wet=-.35, snow=-.25, rough=-.05, mud=.2, sand=.5, patch=1.1), "No tread at all. Glorious until it rains."),
    "tire_all_terrain": ("All-Terrain Tire", 10, "2 tire", dict(grip=.98, wet=.05, snow=.08, rough=.09, mud=.7, sand=.66, rock=.3, patch=1.05), "Road one day, dirt the next."),
    "tire_monster": ("Monster Tire", 34, "4 tire, 2 slime", dict(grip=.92, wet=.06, snow=.12, rough=.22, crush=.35, paddles=.10, mud=1.1, sand=1.0, rock=.5, patch=1.2), "Off a machine for spreading muck. On a monster truck's frame, cars are something it drives over."),
    "tire_paddle": ("Paddle Tire", 16, "3 tire, 1 slime", dict(grip=.80, wet=-.04, snow=.24, rough=.26, paddles=.22, mud=.72, sand=1.25, patch=1.1), "Smooth, but for the scoops. Throws sand, snow and water behind it, and the car the other way."),
    "tire_mud": ("Mud Tire", 12, "2 tire, 1 slime", dict(grip=.88, wet=.04, snow=.1, rough=.16, mud=1.0, sand=.74, rock=.35, patch=1.1), "Great big lugs. They hum on asphalt."),
    "tire_crawler": ("Rock Crawling Tire", 16, "3 tire, 2 slime", dict(grip=.90, wet=.05, snow=.1, rough=.2, mud=.92, sand=.78, rock=1, patch=1.25), "Soft, sticky and wide, with lugs right down the sides. Let the air out and it takes hold of things."),
    "tire_winter": ("Studded Winter Tire", 9, "1 tire, 2 nugget", dict(grip=.95, wet=.06, snow=.3, rough=.02, mud=.52, rock=.1, studs=.35), "Metal studs that bite into ice."),
    "tire_snow": ("Snow Tire", 9, "1 tire, 1 slime, 1 white", dict(grip=.97, wet=.12, snow=.46, rough=.03, mud=.58), "Soft rubber cut into a thousand little edges. Nothing's better in snow or slush, but ice wants studs."),
}

# The exterior: what they weigh, and what they do besides look good.
PARTS |= {
    "front_round": ("Rounded Front End", 22, "6 iron", dict(drag=-.02), "Soft corners and a friendly face."),
    "front_boxy": ("Boxy Front End", 24, "6 iron", dict(drag=.04), "Drawn with a ruler."),
    "front_wedge": ("Wedge Front End", 18, "6 iron", dict(drag=-.06, press=.02), "A doorstop, in the nicest way."),
    "front_shark": ("Shark-Nose Front End", 23, "7 iron", dict(drag=-.02), "Leans forward, as if it's already moving."),
    "front_retro": ("Retro Front End", 27, "7 iron", dict(drag=.03), "Tall and proud, between two big fenders."),
    "front_bug": ("Bug-Eyed Front End", 19, "6 iron", dict(drag=0), "Round all over."),
    "front_race": ("Race Front End", 13, "5 iron, 2 coal", dict(drag=-.05, press=.05, cool=.05), "Ducts, splitters and more ducts."),
    "grille_bars": ("Bar Grille", 3, "3 bars", dict(cool=.03), "Chrome bars across."),
    "grille_mesh": ("Mesh Grille", 2, "2 bars, 1 string", dict(cool=.06), "Black honeycomb."),
    "grille_waterfall": ("Waterfall Grille", 4, "3 bars, 1 iron", dict(cool=.02), "Tall chrome slats, standing in a row."),
    "grille_split": ("Split Grille", 3, "2 bars, 1 iron", dict(cool=.02), "Two of them, side by side."),
    "grille_egg_crate": ("Egg-Crate Grille", 4, "4 bars", dict(cool=.03), "A grid of little squares."),
    "grille_closed": ("Closed Grille", 2, "2 iron", dict(cool=-.12, drag=-.02), "Smooth, for electric cars. Keeps air out of the radiator."),
    "grille_billet": ("Billet Grille", 4, "3 iron", dict(cool=.04), "Thin bars cut from one block."),
    "lights_round": ("Round Headlights", 4, "1 iron, 1 glass, 1 glowstone", dict(), "One each side, as they used to be."),
    "lights_quad": ("Quad Headlights", 5, "1 iron, 2 glass, 1 glowstone", dict(), "Two each side."),
    "lights_square": ("Square Headlights", 4, "1 iron, 1 glass, 1 glowstone", dict(), "Sealed beams."),
    "lights_led": ("LED Headlights", 3, "1 iron, 1 glass, 1 quartz, 1 glowstone", dict(), "Thin bright strips."),
    "lights_slant": ("Slanted Headlights", 3, "1 iron, 1 glass, 1 glowstone", dict(), "A bit of a scowl."),
    "lights_popup": ("Pop-Up Headlights", 6, "2 iron, 1 glass, 1 glowstone, 1 iron_gear", dict(pops=1), "Up when it's dark, down when it isn't, and a wink for whoever you like."),
    "lights_shutter": ("Hidden Headlights", 7, "2 iron, 2 glass, 1 glowstone, 1 iron_gear", dict(shutters=1), "Two behind a shutter each. By day, there's nobody home."),
    "lights_rally": ("Rally Lights", 6, "2 iron, 2 glass, 2 glowstone", dict(), "Big yellow lamps with covers' clips still on."),
    "lights_handmade": ("Hand-Built Headlights", 4, "2 iron, 2 glass, 2 glowstone, 1 redstone", dict(), "Somebody drew every lamp in them."),
    "bumper_front_chrome": ("Chrome Front Bumper", 14, "5 iron", dict(armor=.08), "Heavy, shiny and square."),
    "bumper_front_smooth": ("Smooth Front Bumper", 8, "3 iron, 1 slime", dict(armor=.05), "Painted to match, or not."),
    "bumper_front_sport": ("Sport Front Bumper", 7, "4 iron, 1 bars", dict(armor=.03, cool=.03), "All mouth."),
    "bumper_front_steel": ("Steel Winch Bumper", 32, "10 iron, 1 chain", dict(armor=.16), "With a winch and two hooks."),
    "bumper_front_tube": ("Tube Front Bumper", 12, "6 bars", dict(armor=.09), "Bent pipe."),
    "bumper_front_split": ("Split Front Bumper", 9, "4 iron", dict(armor=.05), "Two little ones."),
    "bumper_front_plow": ("Ram Bumper", 48, "2 iron_block", dict(armor=.24, drag=.05), "A steel wedge. Things get out of the way."),
    "hood_flat": ("Flat Hood", 16, "4 iron", dict(), "Clean and simple."),
    "hood_scoop": ("Scooped Hood", 17, "5 iron", dict(cool=.06, room=1.6), "A scoop for the engine to breathe through."),
    "hood_cowl": ("Cowl Hood", 17, "5 iron", dict(cool=.04, room=1.4), "Raised toward the windshield."),
    "hood_dome": ("Power-Dome Hood", 17, "5 iron", dict(room=1.0), "A bulge, with something under it."),
    "hood_vented": ("Vented Hood", 14, "4 iron, 1 bars", dict(cool=.12), "Lets the heat out."),
    "hood_louvered": ("Louvered Hood", 15, "5 iron", dict(cool=.10), "Rows of slots, pressed by hand."),
    "hood_cutout": ("Cutout Hood", 11, "4 iron", dict(cool=.08, room=99), "A hole for whatever won't fit under it."),
    "hood_carbon": ("Carbon Hood", 6, "2 iron, 5 coal", dict(cool=.05), "Weighs less than your lunch."),
    "hood_handmade": ("Hand-Shaped Hood", 16, "4 iron", dict(), "Worked out of a flat sheet at the Sheet Metal Bench. There isn't another."),
    "fenders_smooth": ("Smooth Fenders", 18, "6 iron", dict(), "Front and back, both sides."),
    "fenders_flared": ("Flared Fenders", 20, "7 iron", dict(drag=.01), "Lips pulled out over the tires."),
    "fenders_wide": ("Wide-Body Fenders", 22, "8 iron, 4 nugget", dict(drag=.02, turn=.02), "Bolted-on boxes. Wide is good."),
    "fenders_vented": ("Vented Fenders", 17, "7 iron, 1 bars", dict(cool=.03), "Slots behind the wheels."),
    "fenders_pontoon": ("Pontoon Fenders", 28, "9 iron", dict(drag=.03), "Big round ones, a shape of their own."),
    "fenders_cycle": ("Cycle Fenders", 8, "4 iron", dict(drag=.01), "A strip over each wheel, and nothing else."),
    "fenders_handmade": ("Hand-Shaped Fenders", 18, "6 iron", dict(), "Worked out of flat sheets at the Sheet Metal Bench, front and back."),
    "fenders_clad": ("Clad Fenders", 21, "6 iron, 3 slime", dict(armor=.03), "Black plastic along the edges, for scrapes."),
    "windshield_clear": ("Clear Windshield", 14, "4 glass, 1 iron", dict(drag=-.05), "Keeps the flies off."),
    "windshield_tinted": ("Tinted Windshield", 14, "4 glass, 1 iron, 1 black", dict(drag=-.05), "Dark glass, front, sides and back."),
    "windshield_split": ("Split Windshield", 16, "4 glass, 2 iron", dict(drag=-.04), "Two flat panes and a bar."),
    "windshield_visor": ("Visored Windshield", 17, "4 glass, 3 iron", dict(drag=-.03), "With a sun visor over it."),
    "windshield_race": ("Race Windshield", 7, "4 glass, 1 iron, 1 slime", dict(drag=-.05), "Thin plastic and a race banner."),
    "windshield_low": ("Low Windshield", 6, "2 glass, 1 iron", dict(), "Chopped down. Only for cars with no roof."),
    "door_plain": ("Plain Door", 16, "3 iron, 1 glass", dict(), "Opens and shuts."),
    "door_sculpted": ("Sculpted Door", 16, "4 iron, 1 glass", dict(), "A deep crease down its side."),
    "door_wood": ("Wood-Paneled Door", 18, "3 iron, 1 glass, 2 planks", dict(), "For the family wagon."),
    "door_two_tone": ("Two-Tone Door", 17, "3 iron, 1 glass, 1 white", dict(), "A cream flash behind a chrome strip."),
    "door_tube": ("Tube Door", 5, "3 bars", dict(), "Three bars. Mind your elbow."),
    "door_handmade": ("Hand-Shaped Door", 16, "3 iron, 1 glass", dict(), "Its skin was worked out of a flat sheet at the Sheet Metal Bench. It fits any doorway there is."),
    "door_armored": ("Armored Door", 46, "1 iron_block, 1 glass", dict(armor=.05), "Riveted plate and a slit to see through."),
    "door_retro": ("Retro Door", 18, "4 iron, 1 glass", dict(swing=4), "Rounded, with an old chrome handle. The front ones hang on their back edge."),
    "hinges_scissor": ("Scissor Door Hinges", 9, "4 iron, 1 iron_gear, 1 piston", dict(swing=1), "The doors go straight up on end. For low cars and tight garages."),
    "hinges_butterfly": ("Butterfly Door Hinges", 9, "4 iron, 1 gold_gear, 1 piston", dict(swing=2), "The doors go out and up at once, like something about to fly."),
    "hinges_gullwing": ("Gullwing Door Hinges", 12, "6 iron, 2 iron_gear, 1 piston", dict(swing=3), "Hinged along the edge of the roof, so it takes a closed one."),
    "hinges_coach": ("Coach Door Hinges", 6, "4 iron, 2 nugget", dict(swing=4), "Hung on their back edge: both of two doors, or the back pair of four."),
    "roof_hard": ("Hard Top", 20, "5 iron", dict(armor=.03), "A plain steel roof."),
    "roof_carbon": ("Carbon Roof", 7, "2 iron, 6 coal", dict(armor=.02), "Takes weight off the top."),
    "roof_ribbed": ("Ribbed Roof", 21, "6 iron", dict(armor=.04), "Pressed with long ribs."),
    "roof_sunroof": ("Sunroof", 24, "5 iron, 2 glass", dict(armor=.02, slides=1), "A pane that slides."),
    "roof_glass": ("Glass Roof", 26, "2 iron, 6 glass", dict(), "Nothing but sky."),
    "roof_t_top": ("T-Top", 18, "4 iron, 3 glass", dict(), "Two panes and a bar between."),
    "roof_vinyl": ("Vinyl Top", 23, "5 iron, 2 leather", dict(armor=.03), "Padded, like a good chair."),
    "roof_soft": ("Soft Top", 11, "2 iron, 4 wool", dict(drag=.01), "Canvas over hoops."),
    "roof_folding": ("Convertible Top", 19, "3 iron, 6 wool, 1 iron_gear, 1 piston", dict(drag=.01, folds=1), "Canvas, on a motor: up in the rain, down in the sun, and folded away behind the seats."),
    "roof_flip": ("Flip-Over Roof", 24, "4 iron, 5 glass, 2 iron_gear, 1 piston", dict(armor=.01, flips=1), "One pane, which turns right over and lies down on the trunk. It takes a long one."),
    "roof_open": ("Folded Top", 9, "2 iron, 2 wool", dict(drag=.05), "The roof, put away."),
    "roof_targa": ("Targa Bar", 13, "4 iron, 1 glass", dict(drag=.04, armor=.04), "One bright hoop behind the seats."),
    "roof_high": ("High Roof", 34, "8 iron, 2 glass", dict(drag=.08, rows=1), "Stand up inside. A row more storage."),
    "roof_handmade": ("Hand-Shaped Roof", 20, "5 iron", dict(armor=.03), "Worked out of flat sheets at the Sheet Metal Bench, and lined by hand."),
    "roof_scoop": ("Scooped Roof", 21, "6 iron", dict(armor=.03, cool=.04), "With a rally car's scoop on top."),
    "skirts_plain": ("Plain Sills", 8, "2 iron", dict(), "Covers the frame."),
    "skirts_sport": ("Sport Skirts", 9, "3 iron", dict(drag=-.02), "Low, with a duct in front of the back wheel."),
    "skirts_steps": ("Step Bars", 14, "4 iron", dict(), "Something to climb up on."),
    "skirts_boards": ("Running Boards", 16, "4 iron, 1 slime", dict(), "Long flat boards between the fenders."),
    "skirts_rock": ("Rock Sliders", 22, "6 iron", dict(armor=.06, rough=.05), "Heavy tube that takes the knocks."),
    "cage_bar": ("Roll Bar", 16, "6 bars", dict(armor=.10, paint=0x2C2D31), "One hoop behind the seats."),
    "cage_half": ("Half Cage", 24, "9 bars", dict(armor=.16, turn=.01, paint=0xB9BDC4), "The hoop, crossed behind you, and a low rail along each door."),
    "cage_full": ("Full Roll Cage", 38, "14 bars", dict(armor=.24, turn=.02, paint=0xCE2824), "Ties the whole car together, and saves it in a crash."),
    "cage_rally": ("Rally Cage", 46, "18 bars, 4 iron, 2 string", dict(armor=.30, turn=.03, paint=0xE8E9EC), "Every corner braced and plated, crossed bars in the doors and a net at each window."),
    "cage_show": ("Padded Show Cage", 42, "14 bars, 4 leather, 4 nugget", dict(armor=.22, turn=.02), "Chrome tube, with stitched pads wherever a head could meet it."),
    "rear_notchback": ("Notchback Rear", 46, "10 iron, 2 glass", dict(rows=2, opens=1), "A trunk with a proper lid. Two rows of storage."),
    "rear_fastback": ("Fastback Rear", 44, "9 iron, 3 glass", dict(rows=1, drag=-.05, opens=2), "One long slope down to the tail. A row of storage."),
    "rear_wagon": ("Wagon Rear", 62, "12 iron, 4 glass", dict(rows=3, drag=.02, opens=2, room=1), "Long roof, big back door. Three rows of storage."),
    "rear_panel": ("Panel Rear", 68, "16 iron", dict(rows=5, drag=.06, opens=3, room=1), "No windows, all cargo. Five rows of storage."),
    "rear_round": ("Rounded Rear", 42, "9 iron, 2 glass", dict(rows=1, drag=-.02, opens=2), "Curves right down to the bumper. A row of storage."),
    "rear_bed": ("Pickup Bed", 58, "14 iron", dict(rows=3, drag=.05), "Ribbed floor, open top. Three rows of storage."),
    "rear_flatbed": ("Flatbed", 52, "8 iron, 6 planks", dict(rows=4, drag=.05), "Oak planks on a steel deck. Four rows of storage."),
    "rear_tube": ("Tube Rear", 18, "8 bars", dict(drag=.04), "Bent tube around whatever's back there."),
    "trunk_handmade": ("Hand-Shaped Trunk Lid", 12, "4 iron", dict(), "Worked out of a flat sheet at the Sheet Metal Bench. It goes on any rear with a lid, in place of that one."),
    "taillights_block": ("Block Taillights", 3, "1 iron, 1 glass, 1 red, 1 redstone", dict(), "Wide red blocks with an amber square."),
    "taillights_round": ("Round Taillights", 3, "1 iron, 1 glass, 1 red, 1 redstone", dict(), "Afterburners."),
    "taillights_bar": ("Taillight Bar", 4, "1 iron, 2 glass, 1 red, 2 redstone", dict(), "One line of light from side to side."),
    "taillights_tall": ("Tall Taillights", 3, "1 iron, 1 glass, 1 red, 1 redstone", dict(), "Stood on end, in the corners."),
    "taillights_fin": ("Fins", 9, "4 iron, 1 glass, 1 red, 1 redstone", dict(), "Tail fins with rocket lamps in them."),
    "taillights_smoked": ("Smoked Taillights", 3, "1 iron, 1 glass, 1 black, 1 redstone", dict(), "Dark until you brake."),
    "taillights_trailer": ("Trailer Taillights", 2, "1 iron, 1 red, 1 redstone", dict(), "Two bolt-on lamps from a farm shop."),
    "taillights_handmade": ("Hand-Built Taillights", 4, "2 iron, 2 glass, 1 glowstone, 1 redstone", dict(), "They come on the way somebody wanted them to."),
    "bumper_rear_chrome": ("Chrome Rear Bumper", 13, "5 iron", dict(armor=.05), "Heavy, shiny and square."),
    "bumper_rear_smooth": ("Smooth Rear Bumper", 8, "3 iron, 1 slime", dict(armor=.03), "Painted to match, or not."),
    "bumper_rear_sport": ("Diffuser Rear Bumper", 8, "4 iron, 2 coal", dict(armor=.02, press=.03), "Fins underneath, for the air."),
    "bumper_rear_steel": ("Steel Step Bumper", 24, "8 iron", dict(armor=.08), "Diamond plate, and something to stand on."),
    "bumper_rear_tube": ("Tube Rear Bumper", 11, "5 bars", dict(armor=.05), "Bent pipe."),
    "bumper_rear_split": ("Split Rear Bumper", 8, "4 iron", dict(armor=.03), "Two little ones."),
    "spoiler_lip": ("Lip Spoiler", 2, "1 iron", dict(press=.02), "You have to look twice."),
    "spoiler_ducktail": ("Ducktail Spoiler", 5, "2 iron", dict(press=.035), "Kicks up at the back."),
    "spoiler_wing": ("Wing", 7, "3 iron", dict(press=.05, drag=.01), "On two legs."),
    "spoiler_gt": ("GT Wing", 8, "3 iron, 4 coal, 1 gold", dict(press=.09, drag=.03), "Carbon, on swan-neck stands, and very serious."),
    "spoiler_active": ("Active Wing", 11, "3 iron, 2 iron_gear, 2 redstone", dict(press=.07, active=1), "Comes up out of the trunk as you speed up, and stands on end when you brake hard."),
    "spoiler_whale": ("Whale Tail", 9, "4 iron", dict(press=.05, drag=.01), "A shelf with a rubber edge."),
    "spoiler_box": ("Box Wing", 10, "5 iron", dict(press=.07, drag=.03), "Two planes and side plates."),
    "mirror_door": ("Door Mirrors", 2, "1 iron, 1 glass", dict(), "Painted shells."),
    "mirror_chrome": ("Chrome Mirrors", 2, "1 iron, 1 glass, 1 nugget", dict(), "Round, on bright stalks."),
    "mirror_race": ("Race Mirrors", 1, "1 iron, 1 glass, 1 coal", dict(drag=-.005), "Tiny."),
    "mirror_truck": ("Truck Mirrors", 5, "2 iron, 2 glass", dict(drag=.01), "Tall ones, for seeing round a trailer."),
    "mirror_camera": ("Camera Mirrors", 1, "1 iron, 1 glass, 1 redstone", dict(drag=-.01), "Not mirrors at all."),
    "roofext_rack": ("Roof Rack", 14, "4 bars", dict(rows=1, drag=.03), "A row more storage, on the roof."),
    "roofext_lightbar": ("Light Bar", 7, "2 iron, 2 glass, 2 glowstone", dict(drag=.01), "Five lamps across the roof."),
    "roofext_spare": ("Roof Spare", 22, "1 iron, 1 tire", dict(drag=.03), "A spare tire and a shovel, strapped down."),
    "roofext_box": ("Roof Box", 16, "4 iron, 1 chest", dict(rows=2, drag=.04), "Two rows more storage."),
    "roofext_surf": ("Surfboards", 9, "3 planks, 1 white, 1 string", dict(drag=.02), "Two of them. Any day now."),
    "roofext_horns": ("Air Horns", 6, "3 iron, 1 gold", dict(), "They can hear you two villages over."),
    "roofext_steer": ("Steer Horns", 4, "4 bone, 1 leather", dict(), "Off the front of a very large cow."),
    # ---- the interior ----
    "seat_cloth": ("Cloth Seats", 40, "6 wool, 4 iron", dict(), "A seat for everyone the frame has room for."),
    "seat_leather": ("Leather Seats", 48, "6 leather, 4 iron", dict(), "Smells expensive."),
    "seat_race": ("Bucket Seats", 20, "4 wool, 4 iron, 4 coal", dict(turn=.02, belt=3), "Hold you in place, harness and all, and weigh half as much."),
    "seat_tuck": ("Tuck-and-Roll Seats", 52, "8 leather, 4 iron, 2 white", dict(), "Pleated by hand, in two colors."),
    "seat_crate": ("Crate Seats", 16, "3 crate, 1 wool", dict(), "Better than the floor."),
    "seat_sport": ("Sport Bucket Seats", 30, "4 leather, 5 iron, 2 string", dict(turn=.015), "One deep piece from hips to head, quilted down the middle."),
    "seat_rally": ("Rally Bucket Seats", 18, "3 wool, 3 iron, 6 coal", dict(turn=.03, belt=3), "A carbon shell with a wing either side of your head, and a harness that means it."),
    "seat_lowback": ("Low-Back Bucket Seats", 22, "4 leather, 3 iron, 2 nugget", dict(), "Round little ones off a hot rod, with a strip of chrome round the edge."),
    "seat_bomber": ("Bomber Seats", 12, "6 iron, 2 leather, 4 nugget", dict(turn=.01), "Riveted aluminum out of a warplane, drilled for lightness. The pads strap on."),
    "seat_captain": ("Captain's Chairs", 58, "8 wool, 5 iron, 2 planks, 1 gold", dict(), "Armchairs. Buttoned, on a post, with somewhere for your elbows."),
    "wheel_standard": ("Steering Wheel", 3, "2 iron, 1 leather", dict(), "Round. Turns things."),
    "wheel_wood": ("Wood-Rim Steering Wheel", 3, "2 iron, 1 planks", dict(), "Three drilled spokes and a varnished rim."),
    "wheel_sport": ("Sport Steering Wheel", 2, "2 iron, 1 leather, 1 red", dict(turn=.01), "Small and thick, with a red mark at the top."),
    "wheel_yoke": ("Steering Yoke", 2, "2 iron, 1 leather, 1 redstone", dict(turn=.01), "Half a wheel. The better half."),
    "dash_basic": ("Basic Dashboard", 12, "4 iron, 1 glass, 1 redstone", dict(), "A speedometer, and a place for the wheel to go."),
    "dash_wood": ("Wood Dashboard", 15, "2 iron, 4 planks, 1 glass, 1 clock", dict(), "Walnut, with a clock in it."),
    "dash_digital": ("Digital Dashboard", 11, "3 iron, 2 glass, 4 redstone, 1 quartz", dict(), "Screens from door to door."),
    "dash_race": ("Race Dashboard", 6, "2 iron, 1 glass, 3 redstone, 2 coal", dict(), "Switches, and one big dial."),
    "shifter_lever": ("Floor Shifter", 3, "2 iron, 1 leather", dict(), "A chromed lever in a leather boot."),
    "shifter_eight": ("Eight-Ball Shifter", 3, "2 iron, 1 leather, 1 black", dict(), "Will it go into second? Ask again later."),
    "shifter_pistol": ("Pistol Grip Shifter", 3, "2 iron, 1 leather, 1 planks", dict(), "A flat bright blade with a walnut grip."),
    "shifter_gated": ("Gated Shifter", 4, "4 iron, 1 leather", dict(), "An open metal gate that clicks at every gear."),
    "shifter_skull": ("Skull Shifter", 3, "2 iron, 1 leather, 1 bone, 1 redstone", dict(), "Its eyes are on the road, at least."),
    "shifter_column": ("Column Shifter", 2, "2 iron", dict(column=1), "On the steering column, out of everybody's way."),
    "shifter_truck": ("Truck Shifter", 5, "4 iron, 1 leather, 1 redstone", dict(), "As long as your arm, with a splitter on the knob."),
    "shifter_short": ("Short-Throw Shifter", 2, "2 iron, 1 iron_gear, 3 coal", dict(quick=1), "Low, stiff and quick: half the way between gears, so a shift takes less time."),
    "shifter_sword": ("Sword Shifter", 6, "1 diamond, 1 stick, 2 cobble", dict(), "Whoever can pull it out of the stone gets to drive."),
    "gauges_triple": ("Triple Gauge Pod", 2, "2 iron, 1 glass, 2 redstone", dict(), "Oil, water and volts, on top of the dash."),
    "gauges_tach": ("Monster Tach", 2, "2 iron, 1 glass, 2 redstone, 1 glowstone", dict(), "Revs, on a dial as big as a plate, and a light that says when to shift."),
    "gauges_under": ("Under-Dash Gauges", 2, "3 iron, 1 glass, 2 redstone", dict(under=1), "Fuel, oil and water in a brushed panel, hung under the dash."),
    "gauges_pillar": ("Pillar Pods", 1, "1 iron, 1 glass, 3 redstone", dict(pillar=1), "Boost, oil and nitrous, up the windshield's pillar."),
    "gauges_led": ("LED Display", 1, "1 iron, 1 glass, 4 redstone, 2 glowstone", dict(), "Your speed in bright green figures, and bars for everything else."),
    "gauges_nixie": ("Nixie Speedometer", 2, "2 planks, 3 glass, 2 gold, 2 redstone", dict(), "Three glass tubes with glowing figures in them, on a walnut block."),
    "gauges_brass": ("Brass Clock and Compass", 3, "3 copper, 1 clock, 1 compass", dict(), "Off a ship. One tells you when you are, and the other where you're going."),
    # What a crash is survived with. (See the crash package, and tools/models/custom_crash.py.)
    "belts_three": ("Three-Point Seat Belts", 6, "4 wool, 2 iron, 1 iron_gear", dict(belt=2), "Over the shoulder and across the lap. The best thing in any car."),
    "belts_tension": ("Tensioning Seat Belts", 8, "4 wool, 3 iron, 2 redstone, 1 iron_gear", dict(belt=2, tight=.3), "A little charge in each reel winds you back into your seat before you've noticed anything's wrong."),
    "belts_harness": ("Racing Harnesses", 7, "6 wool, 4 iron, 1 red", dict(belt=3, turn=.01), "Four straps and one buckle. You won't be reaching the radio."),
    "airbag_driver": ("Driver's Airbag", 4, "2 wool, 2 iron, 2 redstone", dict(bags=1), "Folded up in the steering wheel, waiting for the worst day of its life."),
    "airbag_front": ("Front Airbags", 8, "4 wool, 3 iron, 3 redstone", dict(bags=3), "One for you, and one for whoever's telling you how to drive."),
    "airbag_curtains": ("Front Airbags and Side Curtains", 13, "8 wool, 4 iron, 4 redstone, 1 quartz", dict(bags=15), "Two in front, and one down each side from the roof. Like hitting a wall in a bouncy castle."),
    # What warms and cools whoever's inside, and keeps the windows clear; wipers. (See the climate package, and tools/models/custom_weather.py.)
    "climate_heater": ("Under-Dash Heater", 7, "4 iron, 2 copper, 1 redstone", dict(warm=1, current=.1), "Two hoses off the engine and a brass fan. Clears the glass, once the engine's warm."),
    "climate_ac": ("Air Conditioner", 14, "5 iron, 3 copper, 2 redstone", dict(warm=1, cold=1, current=.4), "Warm or cold, three vents, and a snowflake to show off about. Dries the glass in no time."),
    "climate_auto": ("Climate Control", 12, "4 iron, 3 copper, 1 glass, 4 redstone, 1 gold_gear", dict(warm=1.15, cold=1.15, auto=1, current=.4), "Tell it 68 and forget about it. It sees to the fog before you've noticed any."),
    "climate_fan": ("Dash Fan", 1, "1 iron, 1 copper, 1 redstone", dict(warm=.4, fan=1, current=.1), "Stirs the air about, and some of the fog with it. Needs no hoses, and never gets warm."),
    "climate_swamp": ("Window Swamp Cooler", 9, "4 iron, 2 wool, 1 bucket", dict(cold=.6, dry=1, drag=.01), "Hangs in the passenger's window, full of water. Lovely in a desert, and no use at all in a swamp."),
    "wiper_chrome": ("Chrome Wipers", 2, "2 iron, 1 kelp", dict(sweep=1.05), "Polished arms that catch the light on their way past."),
    "wiper_single": ("Single-Arm Wiper", 2, "3 iron, 1 kelp, 1 redstone", dict(sweep=1.2), "One long arm, right across the middle. Faster than a pair."),
    "wiper_winter": ("Winter Wipers", 3, "2 iron, 2 kelp, 1 slime", dict(sweep=1.1, ice=1), "In rubber boots, so they can't freeze up. They break ice off the glass."),
    "wiper_heavy": ("Heavy-Duty Wipers", 5, "4 iron, 3 kelp, 2 redstone", dict(sweep=1.5), "Three arms, a motor each, off a truck that never stops for weather."),
    "charm_dice": ("Fuzzy Dice", 0.2, "2 wool, 1 string", dict(paint=0xC8322C), "Dye them any color you like."),
    "charm_spruce": ("Spruce Air Freshener", 0.1, "1 paper, 1 spruce, 1 string", dict(paint=0x3C8C46), "New car smell, by way of the taiga. Dye it any color you like."),
    "charm_catcher": ("Dream Catcher", 0.2, "2 stick, 2 string, 3 feather", dict(), "Keeps the phantoms off."),
    "charm_disco": ("Mirror Ball", 0.4, "2 glass, 1 nugget, 1 chain", dict(), "Throws a bit of light about."),
    "charm_skull": ("Little Skull", 0.3, "2 bone, 1 chain", dict(), "It's seen how you drive."),
    "charm_lantern": ("Tiny Lantern", 0.4, "1 lantern, 1 chain", dict(lamp=1), "Really lit."),
    "charm_creeper": ("Creeper Plush", 0.2, "1 wool, 1 lime, 1 string", dict(), "Harmless, unlike most things that get in your car."),
    "charm_bee": ("Bee Plush", 0.2, "1 wool, 1 honeycomb, 1 string", dict(), "Doesn't sting. Doesn't pay for gas either."),
    "charm_horseshoe": ("Lucky Horseshoe", 0.6, "3 nugget, 1 string", dict(), "Points up, to keep the luck in."),
    "charm_beads": ("Parade Beads", 0.2, "2 glass, 1 string", dict(paint=0x9A3CC8), "Three strings of them. Dye them any color you like."),
    "charm_pearl": ("Pearl in a Net", 0.3, "1 pearl, 2 gold", dict(), "Don't let it drop, or you'll be somewhere else."),
    "charm_axolotl": ("Axolotl Plush", 0.2, "1 wool, 1 pink, 1 string", dict(), "Pleased to be going anywhere at all."),
    # ---- the sound system ----
    "speaker_paper": ("Paper-Cone Speakers", 3, "2 iron, 1 copper, 1 redstone", dict(watts=40, eff=0), "Out of an old sedan. They crackle a little."),
    "speaker_coaxial": ("Coaxial Speakers", 4, "2 iron, 2 copper, 2 redstone", dict(watts=120, eff=1), "A tweeter in the middle of the cone. Clear and simple."),
    "speaker_component": ("Component Speakers", 6, "3 iron, 3 copper, 2 redstone, 1 gold", dict(watts=300, eff=2), "Woofers low, tweeters high, and a crossover between them."),
    "speaker_horn": ("Horn Speakers", 9, "4 iron, 4 copper, 3 redstone, 1 gold", dict(watts=600, eff=7), "Off a stage. They'll hear the words three streets away."),
    "speaker_lit": ("Light-Up Speakers", 6, "3 iron, 2 copper, 2 redstone, 2 glowstone", dict(watts=250, eff=2, lit=1), "Rings of light that jump with the music. Dye them any color."),
    "sub_crate": ("Homemade Subwoofer", 16, "6 planks, 2 wool, 1 iron, 1 copper", dict(watts=200, eff=-2), "Plywood, carpet and an old speaker. It buzzes, but it's yours."),
    "sub_single": ("Twelve-Inch Subwoofer", 18, "3 iron, 2 planks, 2 copper, 2 redstone", dict(watts=400, eff=0), "One twelve in a tidy sealed box."),
    "sub_tube": ("Bass Tube", 11, "3 iron, 1 wool, 2 copper, 2 redstone", dict(watts=300, eff=2), "A long round one, for a trunk you still want to use."),
    "sub_twin": ("Twin Twelves", 32, "5 iron, 4 planks, 4 copper, 3 redstone", dict(watts=900, eff=2, rows=-1), "Two of them, side by side. The mirrors shake."),
    "sub_ported": ("Ported Fifteen", 38, "6 iron, 5 planks, 4 copper, 4 redstone", dict(watts=1200, eff=5, rows=-1), "One great big cone and a hole that blows your hat off."),
    "sub_quad": ("Four Tens", 41, "7 iron, 5 planks, 6 copper, 4 redstone", dict(watts=1600, eff=4, rows=-1), "Four quick ones in a row. Hits like a drum."),
    "sub_glass": ("Glass Show Box", 35, "6 iron, 4 glass, 4 copper, 4 redstone, 2 glowstone", dict(watts=1200, eff=3, rows=-1, lit=1), "Clear sides, mirrors and lights, so everyone can see what's making that noise. Dye it for the color."),
    "sub_jukebox": ("Jukebox Trunk", 44, "4 iron, 6 planks, 4 glass, 3 copper, 3 redstone, 2 glowstone", dict(watts=900, eff=3, rows=-1, lit=2, main=1), "Bubble tubes, chrome and speakers of its own. All it wants is a dance floor."),
    "sub_wall": ("Speaker Wall", 120, "16 iron, 8 planks, 16 copper, 12 redstone, 2 gold_gear", dict(watts=5000, eff=8, rows=-6, main=1, flat=1), "The whole trunk is speakers. There's no room left for anything, least of all quiet."),
    "amp_small": ("Two-Channel Amp", 3, "2 iron, 2 copper, 2 redstone", dict(watts=200, current=.003), "Small enough to hide, loud enough to notice."),
    "amp_four": ("Four-Channel Amp", 5, "3 iron, 4 copper, 3 redstone", dict(watts=600, current=.008), "Runs all your speakers, and a small subwoofer too."),
    "amp_tube": ("Tube Amp", 9, "3 iron, 3 copper, 2 redstone, 2 glass, 1 gold", dict(watts=400, eff=3, current=.008, lit=2), "Glowing glass tubes and a warm, fat sound."),
    "amp_mono": ("Monoblock Amp", 8, "5 iron, 6 copper, 4 redstone, 1 gold", dict(watts=1600, current=.018), "Fins, bolts and more current than your headlights."),
    "amp_rack": ("Amp Rack", 34, "12 iron, 14 copper, 10 redstone, 2 gold_gear", dict(watts=5600, current=.05), "Four big ones on a chrome rack, with their own fans. Get a better alternator."),
}

# Body kits, which go on as fenders, bumpers and skirts; what goes on a roof or a tailpipe; and lights for underneath.
PARTS |= {
    "fenders_riveted": ("Riveted Over-Fenders", 24, "8 iron, 8 nugget", dict(wide=1.5, drag=.03, turn=.04), "Street widebody kit. Round flares with every rivet showing, and the wheels out under them."),
    "bumper_front_riveted": ("Riveted Kit Front Bumper", 9, "4 iron, 2 nugget", dict(armor=.04, press=.02, cool=.02), "Street widebody kit. A long chin held up on rods."),
    "skirts_riveted": ("Riveted Kit Side Blades", 9, "3 iron, 4 nugget", dict(drag=-.01, press=.01), "Street widebody kit. Flat blades out to the wheels."),
    "bumper_rear_riveted": ("Riveted Kit Rear Bumper", 9, "4 iron, 2 nugget", dict(armor=.04, press=.03), "Street widebody kit. Cut away over a finned diffuser."),
    "fenders_boxed": ("Box Fenders", 26, "10 iron", dict(wide=1.2, drag=.03, turn=.03, armor=.02), "Touring car widebody kit. Square blisters, folded into the panels."),
    "bumper_front_boxed": ("Box Kit Front Bumper", 14, "5 iron, 1 slime, 1 glowstone", dict(armor=.08, press=.02), "Touring car widebody kit. Deep and square, with driving lamps let into it."),
    "skirts_boxed": ("Box Kit Side Sills", 12, "4 iron", dict(armor=.02), "Touring car widebody kit. Stepped out flush with the wheels."),
    "bumper_rear_boxed": ("Box Kit Rear Bumper", 14, "5 iron, 1 slime", dict(armor=.08), "Touring car widebody kit. Square, with a slot for the exhaust."),
    "fenders_attack": ("Time Attack Fenders", 14, "6 iron, 8 coal, 1 gold", dict(wide=1.9, drag=.03, turn=.06, cool=.04), "Time attack widebody kit. Louvres on top and wide open behind the wheel."),
    "bumper_front_attack": ("Time Attack Front Bumper", 8, "4 iron, 8 coal, 1 gold", dict(armor=.02, press=.07, cool=.06, drag=.02), "Time attack widebody kit. All opening, with canards and a splitter to serve tea on."),
    "skirts_attack": ("Time Attack Side Floors", 7, "2 iron, 6 coal", dict(press=.03, drag=-.01), "Time attack widebody kit. Carbon, with vanes standing on it."),
    "bumper_rear_attack": ("Time Attack Rear Bumper", 8, "3 iron, 8 coal, 1 gold", dict(armor=.02, press=.07, drag=.01), "Time attack widebody kit. What's left of a bumper, over an enormous diffuser."),
    "fenders_trophy": ("Trophy Truck Fenders", 28, "9 iron, 1 slime, 1 glowstone", dict(wide=1.7, drag=.05, rough=.05, armor=.03), "Desert truck widebody kit. Tall bulges with marker lamps on top."),
    "bumper_front_trophy": ("Trophy Truck Front Bumper", 22, "4 iron, 6 bars, 2 glowstone", dict(armor=.12, rough=.03, drag=.02), "Desert truck widebody kit. Bent tube, a skid plate and a row of lamps."),
    "skirts_trophy": ("Trophy Truck Side Steps", 18, "2 iron, 5 bars", dict(armor=.05, rough=.03), "Desert truck widebody kit. Braced tube, with a plate to tread on."),
    "bumper_rear_trophy": ("Trophy Truck Rear Bumper", 18, "3 iron, 5 bars, 1 red", dict(armor=.10, rough=.02), "Desert truck widebody kit. Bent tube, two hooks and a dust light."),
    "tips_chrome": ("Chrome Tips", 2, "2 iron, 1 quartz", dict(loud=.02), "Polished, with a rolled edge."),
    "tips_slash": ("Slash-Cut Tips", 2, "2 iron, 1 nugget", dict(power=.005, loud=.04), "Cut on a slant."),
    "tips_twin": ("Twin Tips", 3, "4 iron, 1 quartz", dict(power=.005, loud=.03), "Two out of every pipe."),
    "tips_shotgun": ("Over-Under Tips", 3, "4 iron, 1 black", dict(power=.005, loud=.05), "One barrel over the other."),
    "tips_titanium": ("Burnt Titanium Tips", 1, "2 iron, 1 gold, 2 amethyst", dict(power=.015, loud=.05), "Straw, purple and blue, from the heat."),
    "tips_carbon": ("Carbon Tips", 1, "1 iron, 4 coal", dict(power=.01, loud=.03), "A carbon sleeve over polished steel."),
    "tips_square": ("Square Tips", 3, "3 iron", dict(loud=.02), "Wide and flat, as if they came with the bumper."),
    "tips_fishtail": ("Fishtail Tips", 3, "4 iron, 1 quartz", dict(loud=.06), "Spread out flat, like something from the thirties."),
    "tips_megaphone": ("Megaphone Tips", 3, "3 iron, 2 copper, 1 gold", dict(power=.01, loud=.14), "A brass cone, open wide."),
    "tips_cannon": ("Cannon Tips", 6, "7 iron, 1 red", dict(loud=.25), "The size of a drainpipe. They add nothing but noise."),
    "tips_flame": ("Flame-Thrower Tips", 3, "3 iron, 2 blaze, 1 redstone, 1 copper", dict(loud=.12, flames=1), "With a spark plug in each. Lift off at speed and they spit fire."),
    "tips_dragon": ("Dragon Tips", 5, "3 iron, 2 blaze, 2 gold, 2 copper", dict(loud=.10, flames=1), "A brass dragon's head on each pipe. It breathes fire when you lift off at speed."),
    "underglow_neon": ("Neon Underglow", 5, "2 glass, 3 glowstone, 2 copper, 1 redstone", dict(glow=1), "Glass tubes under the sills. Dye it for the color."),
    "underglow_pulse": ("Pulsing Underglow", 5, "2 glass, 3 glowstone, 2 copper, 2 redstone", dict(glow=2), "Neon that breathes slowly in and out. Dye it for the color."),
    "underglow_chase": ("Chasing Underglow", 3, "2 iron, 3 glowstone, 2 copper, 3 redstone", dict(glow=3), "A light that runs round and round the car. Dye it for the color."),
    "underglow_rainbow": ("Rainbow Underglow", 3, "2 iron, 4 glowstone, 2 copper, 2 redstone, 2 amethyst", dict(glow=4), "Every color there is, rolling from nose to tail."),
    "underglow_rev": ("Speed Underglow", 3, "2 iron, 3 glowstone, 2 copper, 2 redstone, 1 quartz", dict(glow=5), "Brighter the faster you go. Dye it for the color."),
    "front_oval": ("Oval-Mouth Front End", 21, "7 iron, 1 quartz", dict(drag=-.04), "One chrome-ringed mouth, and a pod for each lamp."),
    "windshield_aero": ("Aero Screens", 4, "2 glass, 2 nugget", dict(drag=-.02), "A little curved screen for each seat. Only for cars with no roof."),
    "rear_boat": ("Boat-Tail Rear", 47, "10 iron, 3 glass", dict(rows=1, drag=-.05, opens=2), "The roof runs back to a point, with a spine down the middle. A row of storage."),
    "roofext_bars": ("Crossbars", 5, "3 iron", dict(drag=.01), "Two bare bars, ready for anything."),
    "roofext_ski": ("Ski Rack", 12, "3 iron, 2 planks, 1 red", dict(drag=.03), "Skis and poles, clamped down for the mountains."),
    "roofext_bikes": ("Bicycle Rack", 24, "8 iron, 1 leather", dict(drag=.05), "Two bicycles, standing up. Mind the garage door."),
    "roofext_kayak": ("Kayak", 26, "3 iron, 3 slime, 2 string", dict(drag=.04), "On cradles, with its paddle beside it."),
    "roofext_safari": ("Expedition Rack", 48, "6 bars, 2 chest, 1 tire, 2 glowstone", dict(rows=2, drag=.07), "Fuel cans, a spare, a chest, sand ladders and an awning. Two rows more storage."),
    "roofext_luggage": ("Classic Luggage Rack", 22, "3 iron, 3 planks, 3 leather", dict(rows=1, drag=.03), "Chrome rails and varnished slats, with a steamer trunk strapped on. A row more storage."),
    "roofext_ladder": ("Ladder Rack", 28, "7 iron, 2 copper", dict(rows=1, drag=.05), "A tradesman's ladder and pipes, with a flag on the end. A row more storage."),
    "roofext_tree": ("Spruce Tree", 30, "2 iron, 4 planks, 2 string", dict(drag=.08), "Netted, tied on, and dropping needles all the way home."),
    "roofext_taxi": ("Taxi Sign", 4, "2 iron, 2 glowstone, 1 yellow, 1 black", dict(), "Lit while the engine runs. No one checks for a license."),
}

# What an engine's built from by hand, on an Engine Stand: a bare block, and the parts that go in it and on it, each made to fit any
# block. A block with stock parts in it is the whole engine of the same sort, to the horsepower.
PARTS |= {
    "block_i3": ("Inline-Three Block", 35, "5 iron",
        dict(hp=75, size=1, burn=.62, heat=.9, redline=1.18, rpm=5600, litres=1.0, cylinders=3, scale=0.33, paint=0x6E7276), "Bare iron with three holes in it. Everything else goes in by hand."),
    "block_flat4": ("Flat-Four Block", 48, "6 iron, 2 copper",
        dict(hp=92, size=1, burn=.75, heat=.75, air=1, redline=.95, rpm=5000, litres=1.6, cylinders=4, scale=0.45, paint=0xB4B8BE), "Two halves of a case with finned cylinders. Air-cooled: it needs no radiator."),
    "block_i4": ("Inline-Four Block", 55, "7 iron",
        dict(hp=145, size=2, burn=.85, redline=1.08, rpm=6200, litres=2.0, cylinders=4, scale=0.52, paint=0x7C8086), "Small, light, and takes any part ever made for one."),
    "block_rotary": ("Rotary Block", 66, "6 iron, 1 gold_gear",
        dict(hp=205, size=1, burn=1.35, heat=1.3, redline=1.4, rpm=8000, litres=1.3, cylinders=2, scale=0.40, paint=0xB4B8BE), "Housings and no cylinders. It takes rotors, seals and ports of its own."),
    "block_v6": ("V6 Block", 75, "10 iron",
        dict(hp=245, size=2, redline=1.0, rpm=6200, litres=3.0, cylinders=6, scale=0.71, paint=0x85898F), "Six cylinders in a short block."),
    "block_i6": ("Inline-Six Block", 82, "11 iron",
        dict(hp=275, size=3, burn=.96, heat=.95, redline=1.04, rpm=6000, litres=3.2, cylinders=6, scale=0.79, paint=0x50565F), "Seven main bearings: smooth however fast you turn it."),
    "block_v8": ("V8 Block", 105, "13 iron, 1 iron_gear",
        dict(hp=355, size=3, burn=1.25, redline=.84, rpm=5600, litres=5.0, cylinders=8, scale=1.00, paint=0x2A5096), "Where most good stories start."),
    "block_big_v8": ("Big-Block V8 Block", 131, "2 iron_block, 1 iron_gear",
        dict(hp=490, size=4, burn=1.6, heat=1.1, redline=.74, rpm=5200, litres=7.4, cylinders=8, scale=1.29, paint=0xD0561E), "Bores you could lose a cat in. Needs a big bay."),
    "block_v12": ("V12 Block", 126, "2 iron_block, 2 gold_gear, 1 diamond_gear",
        dict(hp=610, size=4, burn=1.7, heat=1.1, redline=1.22, rpm=7600, litres=6.0, cylinders=12, scale=1.24, paint=0xBFC3CA), "Two sixes, back to back. Bring a lot of parts."),
    "block_diesel_i4": ("Diesel Four Block", 84, "11 iron, 1 iron_gear",
        dict(hp=155, size=3, burn=.75, heat=.85, fuel=1, redline=.8, carry=.15, rpm=3800, litres=2.5, cylinders=4, scale=0.86, paint=0x48603F), "Thick walls, for diesel pistons. Burns diesel, and needs no ignition."),
    "block_diesel_i6": ("Diesel Six Block", 155, "3 iron_block, 2 iron_gear",
        dict(hp=335, size=4, burn=1.0, heat=.9, fuel=1, redline=.64, carry=.35, rpm=3000, litres=6.7, cylinders=6, scale=1.57, paint=0xB29830), "Cast for a truck. Burns diesel, and needs no ignition."),
    "crank_cast": ("Cast Crankshaft", 22, "4 iron, 1 iron_gear", dict(strong=1.65), "Out of a sand mold. Fine for an ordinary engine."),
    "crank_forged": ("Forged Crankshaft", 20, "6 iron, 2 iron_gear", dict(strong=2.5, revs=.04), "Hammered out of one bar. Takes big boost."),
    "crank_stroker": ("Stroker Crankshaft", 25, "6 iron, 2 iron_gear, 1 gold", dict(strong=2.1, stroke=.12, revs=-.07), "Longer throws: more engine out of the same block, but not so fast."),
    "crank_light": ("Lightened Crankshaft", 14, "5 iron, 1 iron_gear, 1 gold_gear", dict(strong=1.9, stroke=-.02, revs=.12, spin=.02), "Knife-edged and drilled, for revs."),
    "crank_eccentric": ("Eccentric Shaft", 14, "4 iron, 1 gold_gear", dict(strong=2.4, revs=.05, rotary=1), "What a rotary has for a crankshaft."),
    "rods_stock": ("Stock Rods", 5, "2 iron", dict(strong=1.65), "They've held so far."),
    "rods_forged": ("Forged H-Beam Rods", 6, "4 iron, 1 iron_gear", dict(strong=2.8, revs=.05), "The ones that don't come out through the side."),
    "rods_titanium": ("Titanium Rods", 3, "3 iron, 1 gold, 2 amethyst", dict(strong=2.3, revs=.13), "Half the weight, for twice the revs. Nearly."),
    "pistons_cast": ("Cast Pistons", 5, "2 iron, 1 piston", dict(strong=1.65), "Quiet, cheap and good for a long time, if you're gentle."),
    "pistons_high": ("High-Compression Pistons", 5, "3 iron, 1 piston, 1 copper", dict(strong=1.75, squeeze=1.8, revs=.02), "Domed tops squeeze harder. They don't like boost."),
    "pistons_forged": ("Forged Pistons", 6, "4 iron, 1 piston, 1 gold", dict(strong=2.9, squeeze=-1.2, revs=.02), "Dished and thick, for turbos and superchargers."),
    "pistons_race": ("Race Pistons", 4, "4 iron, 1 piston, 1 gold_gear", dict(strong=2.2, squeeze=3.0, revs=.08), "Gold on top, and hardly any skirt."),
    "pistons_diesel": ("Diesel Pistons", 9, "3 iron, 1 piston", dict(strong=1.65, diesel=1), "A bowl in the top, for the fuel to burn in."),
    "pistons_diesel_forged": ("Forged Diesel Pistons", 9, "5 iron, 1 piston, 1 gold", dict(strong=2.9, squeeze=-.8, revs=.04, diesel=1), "Steel, with oil running through them."),
    "rotors_cast": ("Cast Rotors", 9, "4 iron, 1 iron_gear", dict(strong=1.65, rotary=1), "Two fat triangles, going round and round."),
    "rotors_light": ("Lightened Rotors", 6, "4 iron, 1 gold_gear", dict(strong=2.1, squeeze=1.0, revs=.14, rotary=1), "Milled out on both sides. They'll spin all day."),
    "oil_pan_stock": ("Oil Pan and Pump", 6, "2 iron", dict(oils=1), "Pressed steel, a pump and a filter."),
    "oil_pan_deep": ("Deep Oil Pan", 8, "3 iron, 1 copper, 1 iron_gear", dict(oils=.75, cool=.02), "Finned, with more oil and a stronger pump. The engine lasts longer."),
    "oil_pan_dry": ("Dry Sump", 7, "4 iron, 2 slime, 1 gold_gear", dict(oils=.6, cool=.03, revs=.03, power=.01), "A tray, a tank and a pump with three stages."),
    "heads_iron": ("Iron Heads", 46, "4 iron", dict(), "Heavy, and they never crack."),
    "heads_aluminum": ("Aluminum Heads", 26, "4 iron, 2 copper", dict(power=.04, peak=.01, cool=.04), "They breathe better, and run cooler."),
    "heads_ported": ("Ported Heads", 25, "5 iron, 1 copper, 1 gold_gear", dict(power=.09, peak=.04, cool=.04), "Opened up by hand and polished like a mirror."),
    "heads_four_valve": ("Four-Valve Heads", 31, "6 iron, 2 copper, 2 gold_gear", dict(power=.14, peak=.07, cool=.03, squeeze=-.3), "Twice the valves, for all the air there is."),
    "gasket_composite": ("Composite Head Gaskets", 1, "1 iron, 1 coal", dict(seals=1.7), "Holds an ordinary engine's pressure."),
    "gasket_steel": ("Steel Head Gaskets", 1, "2 iron", dict(seals=2.4), "Three layers. Holds good boost."),
    "gasket_copper": ("Copper Head Gaskets", 1, "3 copper", dict(seals=3.4), "Holds anything you can throw at it."),
    "seals_iron": ("Iron Apex Seals", 1, "2 iron", dict(seals=1.7, rotary=1), "The bit of a rotary that wears out."),
    "seals_ceramic": ("Ceramic Apex Seals", 1, "2 iron, 2 quartz, 1 gold", dict(seals=2.8, revs=.06, rotary=1), "The bit of a rotary that doesn't."),
    "cam_economy": ("Economy Camshaft", 4, "2 iron, 1 iron_gear", dict(power=-.05, peak=-.10, flat=.62, burn=.86), "Small lobes. Less power, and a lot less fuel."),
    "cam_stock": ("Stock Camshaft", 4, "2 iron, 1 iron_gear", dict(flat=.68), "A bit of everything."),
    "cam_torque": ("Towing Camshaft", 4, "3 iron, 1 iron_gear", dict(power=.05, peak=-.14, flat=.58, carry=.10, lope=.1), "All of it down low, where a load needs it."),
    "cam_sport": ("Sport Camshaft", 4, "3 iron, 1 gold_gear", dict(power=.03, peak=.10, flat=.73, burn=1.06, lope=.35), "Wakes up in the middle, and lumpy at a stoplight."),
    "cam_race": ("Race Camshaft", 4, "3 iron, 1 gold_gear, 1 gold", dict(power=.04, peak=.24, flat=.80, burn=1.18, lope=1), "Nothing below, everything above. It needs valves and rods that can take the revs."),
    "ports_side": ("Side Ports", 9, "3 iron", dict(flat=.68, rotary=1), "End plates with modest holes in them."),
    "ports_bridge": ("Bridge Ports", 9, "3 iron, 1 gold_gear", dict(power=.06, peak=.10, flat=.74, burn=1.1, lope=.7, rotary=1), "A second hole, with a bridge of iron between. Brap, brap."),
    "ports_peripheral": ("Peripheral Ports", 10, "4 iron, 1 gold_gear, 1 gold", dict(power=.10, peak=.22, flat=.81, burn=1.25, lope=1, rotary=1), "Straight in through the housing. Race cars only, really."),
    "valves_stock": ("Stock Valvetrain", 3, "1 iron, 4 nugget", dict(), "Springs, rockers and valves. They float if you rev them too far."),
    "valves_dual": ("Dual Valve Springs", 4, "2 iron, 6 nugget", dict(revs=.12), "One spring inside another: more revs before the valves float."),
    "valves_titanium": ("Titanium Valvetrain", 2, "2 iron, 4 nugget, 2 amethyst, 1 gold", dict(revs=.25), "As light as valves get. Redline's a long way off."),
    "timing_belt": ("Timing Belt", 3, "1 iron, 1 iron_gear, 1 slime", dict(), "Rubber, with teeth. Quiet."),
    "timing_chain": ("Timing Chain", 5, "1 iron, 1 iron_gear, 1 chain", dict(revs=.02, power=.005), "Runs in oil behind a steel cover."),
    "timing_gears": ("Timing Gears", 7, "1 iron, 1 iron_gear, 2 gold_gear", dict(revs=.05, power=.015), "Nothing to stretch. You can hear them whine."),
    "flywheel_heavy": ("Heavy Flywheel", 15, "5 iron", dict(spin=-.03, carry=.06), "Keeps turning whatever you hitch to it."),
    "flywheel_stock": ("Stock Flywheel", 9, "3 iron", dict(), "Smooths things out."),
    "flywheel_light": ("Lightened Flywheel", 4, "3 iron, 1 gold_gear", dict(spin=.04), "Aluminum, full of holes. Picks up revs in a blink."),
    "covers_stamped": ("Stamped Valve Covers", 4, "2 iron", dict(paint=0x2E3136), "Pressed steel. Takes paint."),
    "covers_finned": ("Finned Valve Covers", 4, "2 iron, 1 copper", dict(paint=0x2E3136), "Cast fins, bare on top, with paint between them."),
    "covers_chrome": ("Chrome Valve Covers", 4, "2 iron, 1 nugget", dict(), "To see your face in."),
    "covers_tall": ("Tall Valve Covers", 5, "3 iron, 1 bars", dict(paint=0x9A2226), "Two breathers each. Takes paint."),
    "covers_coil": ("Coil-Pack Covers", 3, "1 iron, 1 coal, 1 redstone", dict(), "Black plastic and a neat row of coils."),
    # ---- trailers ----
    "coupler_latch": ("Latch Coupler", 6, "2 iron", dict(hitch=0, bear=2600), "Pressed steel with a lever on top."),
    "coupler_cast": ("Collar Coupler", 9, "4 iron", dict(hitch=0, bear=4500, sway=.05), "Forged and plated. Drops on the ball and locks itself."),
    "coupler_pintle": ("Pintle Ring", 14, "5 iron", dict(hitch=0, bear=9000, sway=-.05), "A ring as thick as your wrist. It rattles, and nothing breaks it."),
    "coupler_spread": ("Weight-Spreading Coupler", 34, "8 iron, 2 chain", dict(hitch=0, bear=6000, sway=.25), "Two spring bars lay the load on both ends of the truck, and keep it from swaying."),
    "coupler_kingpin": ("Kingpin", 40, "8 iron, 1 iron_gear", dict(hitch=1, bear=16000), "What goes in a fifth wheel's jaws."),
    "coupler_cushion": ("Cushioned Kingpin", 52, "9 iron, 1 iron_gear, 4 slime", dict(hitch=1, bear=14000, smooth=.25, sway=.1), "The same on rubber, so the load doesn't feel the road."),
    "jack_crank": ("Tongue Jack", 9, "3 iron, 1 iron_gear", dict(hitch=0), "Wind it down, wind it up."),
    "jack_wheel": ("Jockey Wheel", 8, "3 iron, 1 kelp", dict(hitch=0, reach=.75), "A jack with a wheel under it, so you can nudge the trailer onto the ball."),
    "jack_electric": ("Electric Tongue Jack", 16, "4 iron, 1 iron_gear, 3 redstone", dict(hitch=0, reach=1.5), "Up and down at the push of a button, with a lamp on it."),
    "jack_legs": ("Landing Legs", 60, "10 iron, 2 iron_gear", dict(hitch=1), "A pair, geared together, with a crank on the side."),
    "jack_hydraulic": ("Hydraulic Legs", 74, "10 iron, 2 iron_gear, 2 piston", dict(hitch=1, reach=1.5), "Two rams that lift the nose to wherever the truck is."),
    "axle_beam": ("Beam Axle", 28, "5 iron", dict(bear=1300), "Bolted straight up to the frame. It feels every pebble."),
    "axle_leaf": ("Leaf-Spring Axle", 44, "8 iron", dict(bear=2200, smooth=.35), "Four leaves a side. What most trailers have."),
    "axle_coil": ("Coil-Spring Axle", 46, "8 iron, 1 iron_gear", dict(bear=1900, smooth=.6), "Coils, arms and a pair of shocks. Soft, for loads that spook."),
    "axle_torsion": ("Torsion Axle", 40, "7 iron, 4 slime", dict(bear=2000, smooth=.55, sway=.08), "Rubber cords in a square tube. Quiet, and it follows well."),
    "axle_heavy": ("Heavy Axle", 96, "2 iron_block", dict(bear=5200, smooth=.2, sway=.03), "Six leaves a side on a beam you could moor a ship to."),
    "axle_air": ("Air-Ride Axle", 78, "12 iron, 4 slime, 1 gold_gear", dict(bear=4400, smooth=.85, sway=.1), "Rides on two bags of air. For semis, and for anything that breaks."),
    "tbrake_drum": ("Electric Trailer Brakes", 18, "4 iron, 2 copper, 2 redstone", dict(stop=.7), "A magnet in a drum at every wheel."),
    "tbrake_disc": ("Trailer Disc Brakes", 20, "6 iron, 2 redstone", dict(stop=.9), "Hydraulic, and they work backwards too."),
    "tbrake_air": ("Air Brakes", 34, "8 iron, 1 gold_gear", dict(stop=1.05), "Hiss."),
    "tfender_round": ("Round Trailer Fenders", 8, "4 iron", dict(), "Rolled steel, painted."),
    "tfender_square": ("Tread Plate Fenders", 14, "6 iron", dict(), "Boxed, to stand on, with a marker light."),
    "tfender_teardrop": ("Teardrop Fenders", 10, "5 iron, 2 nugget", dict(), "Polished, and drawn out behind like a drop of water."),
    "tfender_flaps": ("Chrome Mud Flaps", 6, "2 iron, 4 kelp", dict(), "Big rubber flaps with something shiny on them."),
    "deck_planks": ("Oak Deck", 90, "12 planks, 1 iron", dict(bear=5000), "Rough boards and a lot of screws."),
    "deck_dark": ("Tarred Hardwood Deck", 130, "16 planks, 2 iron, 2 coal", dict(bear=9000), "Dark, heavy boards with steel strips let into them."),
    "deck_tread": ("Tread Plate Deck", 150, "14 iron", dict(bear=8000), "Loud when it rains."),
    "deck_steel": ("Smooth Steel Deck", 190, "18 iron", dict(bear=14000), "Painted plate with chain slots down the sides."),
    "deck_aluminum": ("Aluminum Deck", 60, "10 iron, 4 quartz", dict(bear=6000), "Planks that lock together. Light, and never rusts."),
    "deck_mesh": ("Mesh Deck", 45, "8 bars, 2 iron", dict(bear=2600), "Mud, leaves and small change fall straight through."),
    "deck_runways": ("Car Runways", 70, "8 iron", dict(bear=4500), "Two tracks, with a strap for every wheel."),
    "deck_rubber": ("Rubber Mat Deck", 110, "8 planks, 6 kelp, 1 slime", dict(bear=5000, smooth=.1), "Easy on hooves and on paint."),
    "side_rail": ("Pipe Rails", 24, "6 iron", dict(rows=1), "Knee high. Keeps things more or less aboard."),
    "side_stake": ("Stake Sides", 50, "10 planks, 2 iron", dict(rows=2), "Boards on stakes, as farms have always had."),
    "side_steel": ("Folding Steel Sides", 70, "10 iron", dict(rows=2), "Ribbed panels that latch to their posts."),
    "side_mesh": ("Mesh Sides", 46, "10 bars, 2 iron", dict(rows=2, stock=1), "For branches, leaves and sheep."),
    "side_grain": ("Grain Sides", 130, "16 iron", dict(rows=4, heap=1), "Tall, and smooth inside."),
    "side_box": ("Box Body", 180, "20 iron", dict(rows=4, shut=1), "Four walls, a roof and a side door."),
    "side_reefer": ("Refrigerated Body", 240, "20 iron, 6 wool, 4 redstone, 1 iron_gear", dict(rows=3, shut=1, cold=1), "Thick walls and a cooler on its nose."),
    "side_curtain": ("Curtain-Side Body", 120, "10 iron, 10 wool, 1 white", dict(rows=4, shut=1), "A roof on posts, and curtains pulled tight on straps."),
    "side_stock": ("Stock Sides", 120, "14 iron", dict(stock=1), "Slats to breathe through and a roof for the shade. For animals."),
    "side_tank": ("Tank Body", 210, "18 iron, 2 bucket", dict(tank=32), "On saddles, with a hatch, a ladder and two valves."),
    "side_logs": ("Log Bunks", 90, "12 iron, 2 chain", dict(rows=3, logs=1), "Steel stakes, and a rack to keep the load out of the cab."),
    "gate_drop": ("Tailgate", 20, "5 iron", dict(), "Drops flat on two hinges."),
    "gate_ramp": ("Mesh Ramp Gate", 38, "6 bars, 3 iron", dict(ramp=1), "As wide as the trailer, on a spring."),
    "gate_ramps": ("Twin Ramps", 46, "8 iron", dict(ramp=1), "Two of them, stood on end behind the load."),
    "gate_bar": ("Pipe Gate", 14, "3 iron", dict(), "On two pins. Animals respect it."),
    "gate_doors": ("Barn Doors", 48, "8 iron", dict(shut=1), "Two, with bars that turn to lock them."),
    "gate_roller": ("Roller Door", 36, "7 iron, 1 iron_gear", dict(shut=1), "Rolls up under the roof."),
    "gate_ramp_door": ("Ramp Door", 64, "9 iron, 2 chain, 1 iron_gear", dict(shut=1, ramp=1), "The whole back folds down, and a car drives in."),
    "top_canvas": ("Canvas Top", 26, "8 wool, 4 bars", dict(), "Hoops and canvas, wagon-train style."),
    "top_tarp": ("Tarp", 14, "6 wool, 2 string, 2 bars", dict(), "Tied down at every corner."),
    "top_rack": ("Ladder Rack", 34, "8 bars", dict(rows=1), "With a ladder and pipes on it already, and room for more."),
    "tongue_toolbox": ("Trailer Toolbox", 24, "5 iron, 1 chest", dict(rows=1), "Tread plate, and two latches. A row of storage."),
    "tongue_spare": ("Trailer Spare", 20, "2 iron, 1 tire", dict(spare=1), "Bolted to a post. It goes on by itself when a trailer tire wears out."),
    "tongue_winch": ("Loading Winch", 26, "5 iron, 1 iron_gear, 2 string", dict(shift=1), "Pulls aboard what won't drive aboard."),
    "tongue_propane": ("Propane Bottles", 30, "5 iron, 1 copper", dict(), "Two of them, on a tray. Please don't."),
    "tongue_generator": ("Generator", 48, "8 iron, 1 iron_gear, 4 copper, 3 redstone", dict(tops_up=.25), "Keeps the battery of whatever's towing it full."),
    "tongue_headboard": ("Headboard", 30, "6 iron, 2 bars", dict(), "Stops what comes forward, with a window to look back through."),
    "tlight_square": ("Square Trailer Lights", 3, "1 iron, 1 red, 1 redstone", dict(), "The ones every trailer comes with."),
    "tlight_round": ("Round Trailer Lights", 4, "1 iron, 1 glass, 1 red, 1 redstone", dict(), "Three a side, in chrome rings."),
    "tlight_led": ("LED Trailer Lights", 3, "1 iron, 1 glass, 1 quartz, 2 redstone", dict(), "A strip right across, and one down each side."),
    "tlight_truck": ("Truck Trailer Lights", 6, "2 iron, 1 glass, 1 red, 1 yellow, 2 redstone", dict(), "Everything the law asks for, twice."),
    "tlight_beehive": ("Beehive Lights", 4, "1 iron, 2 glass, 1 red, 1 gold, 1 redstone", dict(), "Little ribbed glass domes on stalks."),
    # ---- what goes on a truck ----
    "winch_hand": ("Hand-Cranked Winch", 14, "4 iron, 1 iron_gear, 3 string", dict(haul=.8, reach=12, reel=.03, current=0), "A drum, a ratchet and a long handle. Bring lunch."),
    "winch_electric": ("Electric Winch", 34, "7 iron, 2 iron_gear, 3 redstone", dict(haul=1.6, reach=20, reel=.07, current=.05), "Twenty blocks of steel rope, and a motor to wind it."),
    "winch_rope": ("Synthetic-Rope Winch", 22, "6 iron, 1 gold_gear, 6 string, 3 redstone", dict(haul=1.7, reach=30, reel=.10, current=.05), "Lighter, longer and quicker, and the rope floats."),
    "winch_hydraulic": ("Hydraulic Winch", 52, "10 iron, 3 iron_gear, 2 piston", dict(haul=3, reach=24, reel=.08, current=.01), "Runs off the engine instead of the battery, all day long."),
    "winch_recovery": ("Recovery Winch", 110, "2 iron_block, 1 gold_gear, 4 iron_gear, 4 redstone", dict(haul=6, reach=32, reel=.06, current=.10), "Off a tank wagon. Pulls machines out of holes."),
    "plow_timber": ("Timber Plow", 60, "10 planks, 4 iron", dict(clear=2, throw=1, deep=.4), "Planks off a barn, shod with scrap. It moves snow, mostly."),
    "plow_straight": ("Snow Plow", 130, "14 iron, 1 piston", dict(clear=3, throw=2, deep=.7), "A blade set to throw it all to the right."),
    "plow_v": ("V-Plow", 170, "18 iron, 2 piston", dict(clear=3, throw=2, deep=1.6, both=1), "To a point: straight through a drift, and half of it to each side."),
    "plow_box": ("Box Plow", 180, "20 iron, 4 kelp, 1 piston", dict(clear=3, throw=0, deep=.9, keep=1), "With ends on it, so nothing gets away. The snow ends up in the truck as snowballs."),
    "plow_highway": ("Highway Plow", 260, "3 iron_block, 2 piston, 2 yellow", dict(clear=3, throw=5, deep=1.2), "Off a county truck. It rolls the snow like surf and throws it over the hedge."),
    "tow_ball": ("Receiver Hitch", 22, "6 iron", dict(ball=1), "A tow ball for any truck, whatever its bumper."),
    "tow_hook": ("Tow Hook and Strap", 24, "6 iron, 6 string", dict(strap=1), "Hook a car up behind you and pull it home on its own wheels."),
    "tow_crane": ("Hand-Cranked Tow Crane", 120, "12 iron, 2 iron_gear, 3 chain", dict(hoist=1), "How it was done in 1930. Lifts a car by its front axle."),
    "tow_boom": ("Tow Boom", 170, "2 iron_block, 3 iron_gear, 2 piston, 2 chain", dict(hoist=1, ball=1), "A wheel lift, a boom and two beacons: a wrecker, for the back of any truck."),
    "tow_fifth": ("Fifth-Wheel Hitch", 90, "12 iron, 1 iron_gear", dict(fifth=1), "A plate for a kingpin. Pickups pull goosenecks with it, and heavy haulers semi trailers too."),
    "lightbar_led": ("LED Light Bar", 6, "3 iron, 2 glass, 4 quartz, 2 redstone", dict(beam=28, current=.01), "Twelve lamps in a stick. Lights the road twice as far."),
    "lightbar_curved": ("Curved Light Bar", 8, "3 iron, 3 glass, 6 quartz, 2 redstone", dict(beam=32, current=.015), "Bent to follow the roof, and brighter still."),
    "lightbar_round": ("Rally Lamps", 12, "4 iron, 4 glass, 2 glowstone, 1 redstone", dict(beam=24, current=.02), "Four round ones on a tube. The moths will talk."),
    "lightbar_spots": ("Searchlights", 11, "4 iron, 2 glass, 2 glowstone, 1 iron_gear", dict(beam=36, current=.02), "Two, on swivels. They see a long way and not much to the sides."),
    "lightbar_beacon": ("Amber Warning Light", 5, "2 iron, 2 glass, 1 yellow, 2 redstone", dict(amber=1, current=.005), "For road crews, plow drivers, and anyone who'd like to look busy."),
    "rollers_tank": ("Tank Track Frame", 340, "2 iron_block, 12 iron, 5 iron_gear", dict(drag=.05, armor=.05), "One side of a tank: a sprocket, an idler and big road wheels on arms. Takes the place of both wheels on its side."),
    "rollers_sport": ("Sprung Track Frame", 230, "16 iron, 4 iron_gear, 4 slime", dict(drag=.03, turn=.10, rough=.1), "Lots of little wheels, each on a shock of its own. Lighter, and quicker to turn."),
    "rollers_half": ("Half-Track Frame", 170, "12 iron, 3 iron_gear", dict(drag=.03), "For the back wheel on its side only. The front ones stay, and steer."),
    "track_rubber": ("Rubber Track", 110, "5 tire, 2 slime", dict(grip=1.05, wet=.08, snow=.14, rough=.4, slow=.22), "One endless band. Easy on the road, and on the ears."),
    "track_steel": ("Steel Tank Track", 260, "2 iron_block, 8 iron, 4 nugget", dict(grip=.92, wet=.04, snow=.08, rough=.5, slow=.40, crush=.8, armor=.04), "Cast shoes pinned end to end. Drives over cars, and doesn't notice."),
    "track_snow": ("Snowcat Track", 120, "4 tire, 8 iron", dict(grip=.88, wet=.06, snow=.42, rough=.45, slow=.28, paddles=.12), "Wide belts with an aluminum bar across every one. Made for the top of a mountain."),
    "track_spiked": ("Spiked War Track", 290, "3 iron_block, 12 nugget, 1 red", dict(grip=.98, wet=.05, snow=.30, rough=.5, slow=.44, crush=1.0, armor=.06, studs=.5), "Steel, and then more steel, pointing outward."),
    "hull_boat": ("Boat Hull", 130, "16 iron, 2 slime, 1 white", dict(float=2300, drag=.06), "A tub under the whole car, with a bow on the front. Remember the drain plugs."),
    "hull_pontoons": ("Pontoons", 170, "18 iron, 1 iron_gear", dict(float=2900, drag=.10, turn=-.04), "A pair of aluminum floats off a party barge."),
    "hull_collar": ("Inflatable Collar", 45, "8 leather, 4 slime, 4 string", dict(float=1750, drag=.08, armor=.05), "All the way round, with a rope to hang on to. Keep it away from cacti."),
    "hull_drums": ("Oil Drum Raft", 230, "14 iron, 8 planks, 6 string", dict(float=3400, drag=.16, turn=-.06), "Oil drums, planks, and all the rope there was. Floats anything."),
    "waterdrive_prop": ("Propeller", 30, "3 copper, 3 iron, 1 iron_gear", dict(swim=.40, helm=1.0), "One bronze screw off the back of the gearbox, and a rudder."),
    "waterdrive_twin": ("Twin Propellers", 52, "8 iron, 2 iron_gear, 1 yellow", dict(swim=.50, helm=1.25), "Two of them in rings, turning opposite ways."),
    "waterdrive_jet": ("Water Jet", 60, "8 iron, 1 gold_gear, 1 iron_gear", dict(swim=.66, helm=1.5), "Sucks the water in underneath and throws it out at the back. Nothing sticks out to catch on the bottom."),
    "waterdrive_paddle": ("Paddle Wheel", 95, "10 planks, 6 iron, 1 iron_gear", dict(swim=.32, helm=.8), "A riverboat's. It gets there, and everybody sees it get there."),
    "waterdrive_outboard": ("Outboard Motor", 48, "7 iron, 2 iron_gear, 1 red", dict(swim=.46, helm=1.3), "Clamp it on, and pull the cord."),
    "jet_pulse": ("Pulse Jet", 40, "10 iron, 1 blaze, 2 redstone", dict(thrust=.016, fastest=1.5, spool=12, thirst=3.0, blast=4, axis=3.4, nozzle=1.35, loud=1.0, drag=.02), "A pipe with a flap at the front of it. Nothing else to go wrong, and nothing at all to stop it being heard."),
    "jet_turbojet": ("Turbojet", 130, "1 iron_block, 8 iron, 2 gold_gear, 2 blaze", dict(thrust=.024, fastest=1.8, spool=50, thirst=3.6, blast=6, axis=4.6, nozzle=1.9, loud=1.0, drag=.04), "Off a trainer that didn't need it any more."),
    "jet_twin": ("Twin Turbojets", 170, "1 iron_block, 12 iron, 3 gold_gear, 3 blaze", dict(thrust=.031, fastest=1.95, spool=40, thirst=4.6, blast=6, axis=3.6, nozzle=1.2, pair=2.9, loud=1.05, drag=.05), "Two little ones, in pods. If one's good, then."),
    "jet_turbofan": ("Airliner Turbofan", 330, "3 iron_block, 3 gold_gear, 1 diamond_gear, 2 blaze", dict(thrust=.036, fastest=1.9, spool=90, thirst=2.8, blast=7, axis=6.2, nozzle=2.0, loud=.85, drag=.10), "The mouth's as wide as the roof. Slow to wind up, easy on fuel, and loose hats go in it."),
    "jet_fighter": ("Afterburning Fighter Jet", 260, "2 iron_block, 4 gold_gear, 2 diamond_gear, 6 blaze", dict(thrust=.055, fastest=2.4, spool=60, thirst=8.0, blast=10, axis=5.0, nozzle=2.7, loud=1.25, after=1, drag=.05), "Somebody signed for it. Nobody will say who."),
    "lightbar_lanterns": ("Barn Lanterns", 8, "3 iron, 3 glass, 2 planks, 2 glowstone", dict(beam=14, current=0), "Three on a beam. They won't blind anybody."),
    # What's wired up: see com.reiko.cars.wiring. Fuse boxes, switch panels, and what they're for.
    "fuse_homemade": ("Homemade Fuse Board", 1, "2 planks, 4 nugget, 2 copper", dict(circuits=3), "A plank, some nails and a tobacco tin. Three circuits, if it's not raining."),
    "fuse_glass": ("Glass Fuse Box", 2, "2 iron, 3 copper, 2 glass", dict(circuits=5), "Bakelite and glass tubes, for five circuits."),
    "fuse_blade": ("Blade Fuse Box", 2, "3 iron, 5 copper, 2 redstone", dict(circuits=8), "Eight circuits under a clear lid."),
    "fuse_relay": ("Relay Box", 4, "4 iron, 8 copper, 6 redstone, 1 gold_gear", dict(circuits=12, breakers=1), "Twelve circuits, on breakers: they trip, and you reset them. No fuses to buy."),
    "switches_toggle": ("Toggle Switch Plate", 1, "2 iron, 1 copper, 2 redstone", dict(switches=3), "Three toggles in a strip of aluminium."),
    "switches_rocker": ("Rocker Switch Panel", 1, "2 iron, 2 copper, 3 redstone, 1 glowstone", dict(switches=5), "Five rockers in a row, lit from behind."),
    "switches_arcade": ("Arcade Buttons", 2, "2 iron, 2 copper, 4 redstone, 2 slime", dict(switches=6), "Six big ones out of a dead arcade machine. Hard to miss."),
    "switches_cockpit": ("Cockpit Switch Panel", 3, "4 iron, 3 copper, 5 redstone, 1 iron_gear", dict(switches=8), "Eight toggles under red covers, out of something with wings."),
    "switches_touch": ("Touchscreen Panel", 2, "3 iron, 4 copper, 6 redstone, 3 quartz, 2 glass", dict(switches=10), "Ten buttons on a sheet of glass that lights up."),
    "horn_twin": ("Twin-Tone Horns", 2, "3 iron, 2 copper", dict(amps=10, inside=1, loud=2.6), "A high one and a low one, behind the grille. People move."),
    "horn_aooga": ("Aooga Horn", 3, "2 gold, 2 iron, 1 copper", dict(amps=8, loud=2.6), "A brass one off something your great-grandfather drove."),
    "horn_musical": ("Musical Horns", 3, "4 iron, 2 gold, 2 redstone", dict(amps=15, loud=3), "Six little trumpets that only know one tune."),
    "horn_air": ("Air Horns", 6, "6 iron, 1 iron_gear, 2 copper", dict(amps=20, loud=4), "A pair of chrome trumpets off a long-haul truck."),
    "horn_train": ("Train Horns", 24, "14 iron, 2 iron_gear, 3 copper", dict(amps=30, loud=7), "Five chimes off a locomotive. They want thirty amps and an apology."),
    "horn_beeper": ("Backup Beeper", 1, "1 iron, 1 copper, 1 redstone, 1 yellow", dict(amps=3, inside=1, loud=1.6), "It only knows one word. Wire it to reverse."),
    "smoke_machine": ("Smoke Machine", 9, "5 iron, 2 copper, 1 bucket, 2 redstone", dict(amps=15, tint=1, paint=0xF0F2F4), "Off a dance floor. Dye it for the color of the smoke."),
    "smoke_screen": ("Smoke Screen", 14, "8 iron, 3 copper, 4 coal, 2 iron_gear", dict(amps=25, hides=1), "For when somebody's following you. They won't be."),
    "smoke_fog": ("Ground Fogger", 11, "6 iron, 3 copper, 2 redstone, 1 iron_gear", dict(amps=20), "Fog that rolls out from under the car and stays low."),
    "smoke_bubbles": ("Bubble Machine", 4, "3 iron, 1 copper, 3 slime, 1 redstone", dict(amps=5), "Every wedding should end with one of these."),
    "glight_beacon": ("Magnetic Beacon", 2, "2 iron, 1 glass, 1 yellow, 2 redstone", dict(amps=5), "Slap it on the roof and look like you know the way."),
    "glight_search": ("Spotlight", 3, "3 iron, 1 glass, 2 glowstone", dict(amps=12, beam=34), "Chrome, on a post by the windshield. For house numbers and raccoons."),
    "glight_rock": ("Rock Lights", 2, "2 iron, 4 glass, 2 glowstone, 1 redstone", dict(amps=4, tint=1, paint=0xFFFFFF), "Four under the sills, to see what you're about to hit. Dye them for the color."),
    "glight_strobe": ("Hideaway Strobes", 1, "2 iron, 2 glass, 2 quartz, 3 redstone", dict(amps=6), "Two in front and two behind. Nobody notices them till they go off."),
    "opener_poppers": ("Door Poppers", 4, "3 iron, 4 copper, 1 slime", dict(amps=25), "A coil that kicks each door open. Shutting them is up to you."),
    "opener_motors": ("Power Door Motors", 8, "4 iron, 4 copper, 2 iron_gear, 2 redstone", dict(amps=15, shuts=1), "The doors open and shut by themselves, and mind your fingers."),
    "camera_sonar": ("Parking Sensors", 1, "2 iron, 1 copper, 2 redstone, 1 amethyst", dict(amps=1, beeps=1), "Four round ears and a row of lamps. No picture, just opinions."),
    "camera_tube": ("Old Tube Backup Camera", 7, "3 iron, 2 copper, 2 glass, 3 redstone", dict(amps=6, sees=1), "A security camera and a five-inch television, both older than the car."),
    "camera_color": ("Backup Camera", 1, "2 iron, 2 copper, 2 glass, 4 redstone, 1 quartz", dict(amps=2, sees=2, beeps=1), "A clear picture, with lines on it that bend when you steer."),
    "camera_night": ("Night Vision Camera", 2, "3 iron, 3 copper, 2 glass, 4 redstone, 2 amethyst, 1 gold", dict(amps=4, sees=3, beeps=1), "Sees in the dark. What it sees, you may wish it hadn't."),
}

# Big rigs and buses (tools/models/custom_rigs.py). Most of it goes on any car there is.
PARTS |= {
    # ---- what makes them go ----
    "engine_big_six": ("Big-Bore Diesel Six", 640, "8 iron_block, 10 iron_gear, 3 gold_gear, 6 redstone, 6 piston", dict(hp=565, size=5, burn=1.3, heat=.85, fuel=1, redline=.52, carry=.6, rpm=2100, litres=15.0, cylinders=6), "Fifteen litres, and every one of them pulling. Only a big rig or a bus has the room. Burns diesel."),
    "engine_long_v8": ("Long-Haul Diesel V8", 710, "9 iron_block, 10 iron_gear, 5 gold_gear, 6 redstone, 8 piston", dict(hp=640, size=5, burn=1.5, heat=.9, fuel=1, redline=.56, carry=.55, rpm=2100, litres=16.4, cylinders=8), "The one other drivers walk over to listen to. Only a big rig or a bus has the room. Burns diesel."),
    "engine_screamer": ("Two-Stroke Diesel V8", 560, "7 iron_block, 8 iron_gear, 2 gold_gear, 4 redstone, 8 piston", dict(hp=440, size=5, burn=1.45, heat=1.1, fuel=1, redline=.92, carry=.4, rpm=2300, litres=9.3, cylinders=8), "Fires twice as often as it should, sounds like it's doing twice the speed it is, and leaves a little oil wherever it stops."),
    "engine_electric_rig": ("Triple-Motor Rig Drive", 520, "3 iron_block, 40 copper, 6 gold_gear, 3 diamond_gear, 16 redstone", dict(hp=680, size=5, burn=1.9, heat=.2, fuel=2, redline=.8, carry=.5, rpm=7000), "Three motors on one shaft. It pulls away with forty tons behind it and doesn't say a word."),
    "block_big_six": ("Big-Bore Six Block", 300, "6 iron_block, 3 iron_gear",
        dict(hp=565, size=5, burn=1.3, heat=.85, fuel=1, redline=.52, carry=.6, rpm=2100, litres=15.0, cylinders=6, scale=3.05, paint=0xD69E22), "Get someone to help you lift it. Burns diesel, and needs no ignition."),
    "block_long_v8": ("Long-Haul V8 Block", 330, "7 iron_block, 3 iron_gear",
        dict(hp=640, size=5, burn=1.5, heat=.9, fuel=1, redline=.56, carry=.55, rpm=2100, litres=16.4, cylinders=8, scale=3.4, paint=0xB02622), "Eight pots, a bucket each. Burns diesel, and needs no ignition."),
    "block_screamer": ("Two-Stroke V8 Block", 265, "5 iron_block, 3 iron_gear",
        dict(hp=440, size=5, burn=1.45, heat=1.1, fuel=1, redline=.92, carry=.4, rpm=2300, litres=9.3, cylinders=8, scale=2.64, paint=0x5C8668), "Holes all round the bores, for the blower to breathe through. Burns diesel, and needs no ignition."),
    "transmission_13_speed": ("13-Speed Road Gearbox", 160, "3 iron_block, 10 iron_gear, 1 gold_gear", dict(rating=1300, gears=1.1, pull=1.2, carry=.3, speeds=13), "Two gearboxes, one behind the other. A gear for every hill there is, and you'll use them all."),
    "transmission_auto_bus": ("Bus Automatic", 145, "2 iron_block, 8 iron_gear, 2 redstone", dict(rating=900, gears=1.0, pull=1.18, carry=.1, ratios=6), "Pulls away smoothly from one stop after another, all day long."),
    "tank_saddle": ("Saddle Tanks", 62, "2 iron_block, 4 iron, 2 bucket", dict(tank=22, saddle=1, rig=1), "A round polished one each side, below the cab. Twenty-two buckets. For big rigs."),
    "tank_saddle_square": ("Square Saddle Tanks", 78, "2 iron_block, 8 iron, 3 bucket", dict(tank=30, saddle=1, rig=1), "Boxier, and they hold more: thirty buckets. For big rigs."),
    "exhaust_mitre_stacks": ("Mitre-Cut Stacks", 44, "18 iron, 1 gold", dict(power=.06, loud=1.4, carry=.05, bare=1.7, free=.6, pipe=2.6, split=.9, deep=.6, rasp=.2), "Six inches across, up past the roof, and cut off at a slant."),
    "exhaust_turnout_stacks": ("Turnout Stacks", 40, "16 iron, 1 gold", dict(power=.05, loud=1.3, carry=.05, bare=1.6, free=.5, pipe=2.6, split=.9, deep=.5, rasp=.15), "Curved back at the top, behind shields with slots in them."),
    "exhaust_single_stack": ("Single Stack", 24, "9 iron", dict(power=.03, loud=1.15, bare=1.55, free=.35, pipe=2.6, deep=.5, rasp=.15), "One, up the right side, with a flap that bounces on top."),
    "exhaust_quad_stacks": ("Quad Stacks", 66, "2 iron_block, 10 iron, 2 gold", dict(power=.08, loud=1.6, carry=.03, bare=1.8, free=.8, pipe=2.4, split=1, deep=.5, rasp=.35), "Two each side. Nobody needs four."),
    "suspension_long_haul": ("Long-Haul Air Ride", 95, "2 iron_block, 4 slime, 3 redstone", dict(turn=-.03, carry=.4, up=4, down=4, reach=2.4, sink=2.6), "Air bags behind and long springs in front. Kneels at the curb, and carries whatever you put on it."),
    "brake_air": ("Air Brake", 16, "6 iron, 1 copper, 1 slime", dict(brake=1.32), "A big drum and a can of air to push the shoes. It lets everybody know when you've parked."),
    "rim_ten_hole": ("Ten-Hole Wheel", 14, "5 iron", dict(), "Ten holes for your hand and ten nuts to hold it on."),
    "rim_spoke_hub": ("Cast Spoke Wheel", 18, "6 iron", dict(), "Six cast spokes, with the rim clamped on the ends of them."),
    "rim_bus": ("Bus Wheel", 13, "5 iron", dict(), "Slots all round, and a hubcap that's been against a lot of curbs."),
    "tire_highway": ("Highway Rib Tire", 14, "2 tire, 1 coal", dict(grip=.99, wet=.03, carry=.01, rough=-.02), "Straight grooves, hard rubber, and a hundred thousand miles in it."),
    "tire_drive": ("Drive Lug Tire", 17, "2 tire, 2 slime", dict(grip=.95, wet=.05, snow=.10, carry=.02, rough=.06), "Deep blocks, for getting a load moving."),
    # ---- the front ----
    "front_rig": ("Long-Nose Front End", 46, "12 iron", dict(drag=.05), "Square shoulders either side of a great tall grille."),
    "front_aero_rig": ("Aero Rig Front End", 34, "9 iron, 1 slime", dict(drag=-.02), "Smoothed over in a wind tunnel."),
    "front_bus": ("Bus Front End", 34, "10 iron", dict(drag=.05), "Upright and honest, with a rail across it."),
    "front_coach": ("Coach Front End", 30, "9 iron, 1 black", dict(drag=-.01), "One smooth face, with a dark band across it."),
    "grille_rig": ("Big Rig Grille", 11, "8 bars, 1 iron", dict(cool=.09), "Bright bars from the bumper up to the bird on top."),
    "grille_punched": ("Punched Grille", 6, "4 iron", dict(cool=.05), "Oval holes, stamped in a sheet of steel."),
    "grille_shutter": ("Shutter Grille", 7, "4 iron, 1 redstone", dict(cool=.04, drag=-.01), "Slats across it, for cold mornings."),
    "lights_pod": ("Chrome Pod Headlights", 9, "3 iron, 2 glass, 1 glowstone", dict(), "Two square lamps in a chrome box each side, with a turn signal on top."),
    "lights_swept": ("Swept Headlights", 5, "1 iron, 2 glass, 1 quartz, 1 glowstone", dict(), "Pulled back round the corners."),
    "lights_stacked": ("Stacked Headlights", 6, "2 iron, 2 glass, 1 glowstone", dict(), "One over the other, in a bright frame."),
    "bumper_front_texas": ("Texas Square Bumper", 54, "2 iron_block, 1 gold", dict(armor=.16, drag=.03), "Deep enough to comb your hair in."),
    "bumper_front_moose": ("Moose Bumper", 72, "2 iron_block, 8 bars", dict(armor=.26, drag=.06), "A wall of polished pipe. What it's for is in the name."),
    "bumper_front_bus": ("Bus Front Bumper", 32, "10 iron, 1 black", dict(armor=.14), "Black steel right across, and rubber on the corners."),
    "hood_butterfly": ("Butterfly Hood", 28, "8 iron, 1 nugget", dict(cool=.05), "Hinged down the middle, with vents along its sides."),
    "hood_cleaners": ("Air Cleaner Hood", 38, "9 iron, 2 gold", dict(cool=.04, drag=.01), "A chrome air cleaner as big as a barrel on either side of it."),
    "fenders_sweep": ("Swept Fenders", 34, "12 iron, 2 nugget", dict(drag=.02), "Up over the wheel and away down to the step, edged in chrome."),
    # ---- the cab ----
    "windshield_bowtie": ("Bowtie Visor Windshield", 26, "4 glass, 6 iron", dict(drag=-.01), "Two flat panes under a deep chrome visor, with four lamps in it."),
    "windshield_panorama": ("Panorama Windshield", 24, "8 glass, 2 iron", dict(drag=-.06), "One enormous curved pane, and wipers as long as your arm."),
    "door_rig": ("Rig Door", 26, "5 iron, 1 glass", dict(), "A vent in the window, a grab bar behind it and a little window by your feet."),
    "door_school": ("Folding Bus Door", 24, "4 iron, 2 glass, 1 iron_gear", dict(folding=1), "On a truck or a bus, the front ones fold in half to let everyone in. The rest have rails along them."),
    "door_coach": ("Coach Door", 28, "5 iron, 2 glass", dict(), "Smooth all the way down, with dark glass and lockers below."),
    "skirts_rig": ("Rig Steps", 22, "7 iron, 1 glowstone", dict(), "Tread plate to climb up by, with a lamp over every step."),
    "mirror_west_coast": ("West Coast Mirrors", 9, "4 iron, 2 glass", dict(drag=.015), "As tall as the window, on bright braces, with a round one below."),
    "mirror_bus": ("Bus Mirrors", 8, "3 iron, 2 glass, 1 black", dict(drag=.01), "Long black arms, reaching out ahead of it."),
    "cab_markers": ("Cab Marker Lights", 2, "2 iron, 1 glowstone, 1 yellow", dict(lamps=1), "Five amber bullets along the front of the roof."),
    "cab_strip": ("Cab Light Strip", 2, "1 iron, 2 glowstone, 1 yellow", dict(lamps=1), "One thin line of amber from side to side."),
    "cab_sign": ("Destination Sign", 14, "4 iron, 1 glass, 2 glowstone, 2 redstone", dict(sign=1, drag=.01), "Says where it's going, in lights: its next stop, or what you've named it with a name tag."),
    "cab_warning": ("School Bus Warning Lights", 16, "4 iron, 2 glowstone, 1 redstone, 1 red, 1 yellow", dict(warns=1, drag=.01), "Two amber and two red. They flash while its doors are open."),
    "cab_oversize": ("Oversize Load Sign", 9, "3 iron, 1 glowstone, 2 yellow", dict(beacons=1, drag=.015), "For when what you're towing is wider than the road. The beacons flash while it tows."),
    "stoparm_sign": ("Stop Arm", 6, "3 iron, 1 red, 1 iron_gear", dict(), "Swings out from the side of a bus when its doors open."),
    "stoparm_lit": ("Lighted Stop Arm", 8, "3 iron, 1 red, 1 iron_gear, 2 glowstone", dict(warns=1), "The same, with two lamps on it that flash."),
    "roofext_deflector": ("Wind Deflector", 32, "9 iron, 1 slime", dict(drag=-.05), "Lifts the wind up over whatever's behind you."),
    "roofext_ac": ("Roof Air Conditioner", 30, "6 iron, 2 copper, 1 redstone", dict(drag=.02), "A box of cold air for everyone inside."),
    "roofext_trumpets": ("Chrome Trumpet Horns", 8, "4 iron, 1 gold", dict(horn=1), "Two long ones and a beacon, off a truck that crossed the continent every week."),
    "roofext_train_horns": ("Rooftop Train Horns", 34, "10 iron, 2 copper, 1 redstone", dict(horn=2, drag=.02), "Five of them, off a locomotive, and a tank of air to blow them with. The next town over will wave back."),
    # ---- behind the cab ----
    "rear_deck": ("Bare Rig Deck", 58, "2 iron_block, 4 iron", dict(drag=.02, rig=1, lamps=7.8), "Nothing but frame rails, a catwalk and chrome over the wheels, for a fifth wheel to stand on. For big rigs."),
    "sleeper_flat": ("36-Inch Flat-Top Sleeper", 190, "16 iron, 2 wool, 1 planks", dict(rig=1, bunk=1, rows=1), "A bunk behind the seats, and not a lot else. You can sleep in it. A row of storage."),
    "sleeper_mid": ("Mid-Roof Sleeper", 240, "20 iron, 3 wool, 2 planks, 1 glass", dict(rig=1, bunk=1, rows=1), "Room to sit up in bed, and a window to look out of. A row of storage."),
    "sleeper_high": ("High-Rise Sleeper", 330, "28 iron, 6 wool, 4 planks, 2 glass", dict(rig=1, bunk=2, rows=2, drag=.02), "As tall as the trailer, with one bunk over another. Two rows of storage."),
    "sleeper_aero": ("Aero Sleeper", 300, "24 iron, 3 wool, 2 slime, 2 glass", dict(rig=1, bunk=1, rows=2, drag=-.05), "Smooth from the windshield up to the trailer. Saves fuel in your sleep. Two rows of storage."),
    "sleeper_show": ("Show Sleeper", 340, "26 iron, 4 leather, 2 gold, 4 glowstone", dict(rig=1, bunk=1, rows=1), "Quilted steel, little round windows, and more lamps than a carnival. A row of storage."),
    "sleeper_studio": ("Studio Sleeper", 420, "34 iron, 6 wool, 8 planks, 3 glass, 1 chest", dict(rig=1, bunk=2, rows=3, drag=.03), "A door of its own, a kitchen and a proper bed. Some people never move out. Three rows of storage."),
    "sleeper_rack": ("Headache Rack", 60, "14 iron, 4 chain", dict(rig=1, rows=1, armor=.04), "Keeps the load out of the back of your neck, with hooks for the chains. A row of storage."),
    "sleeper_rack_show": ("Lighted Headache Rack", 72, "16 iron, 2 gold, 4 glowstone, 1 red", dict(rig=1, rows=1, armor=.04), "Polished, with lamps right round it. A row of storage."),
    # ---- a bus's ----
    "rear_school": ("School Bus Rear", 120, "22 iron, 6 glass, 1 yellow, 1 red", dict(rows=2, drag=.03, opens=3, bus=1, warns=1, room=1), "A door to get out of in a hurry, and lamps over the top. Two rows of storage. For buses."),
    "rear_coach": ("Coach Rear", 130, "24 iron, 3 glass, 2 bars, 1 black", dict(rows=4, drag=-.01, opens=2, bus=1, room=1), "Tall dark glass over the engine's doors, and lockers underneath. Four rows of storage. For buses."),
    "taillights_bus": ("Bus Taillights", 6, "2 iron, 2 glass, 1 red, 1 redstone", dict(), "Big round ones: red to stop, amber to turn."),
    "taillights_rig": ("Rig Taillights", 5, "2 iron, 1 glass, 1 red, 2 redstone", dict(), "Three round lamps a side, in a bright panel."),
    "bumper_rear_bus": ("Bus Rear Bumper", 34, "11 iron, 1 yellow", dict(armor=.12), "Black steel right across, and a yellow line that says keep back."),
    "bumper_rear_rig": ("Light Bar and Mud Flaps", 30, "7 iron, 3 slime, 1 glowstone, 1 red", dict(armor=.05), "Chrome, a row of red lamps, and two flaps to keep the stones off whoever's behind."),
    # ---- inside ----
    "dash_rig": ("Rig Dashboard", 24, "4 iron, 4 planks, 2 glass, 3 redstone", dict(), "Walnut, eight gauges, ten switches, and a yellow knob for the brakes."),
    "dash_bus": ("Bus Driver's Desk", 26, "6 iron, 1 glass, 4 redstone, 1 glowstone", dict(), "Lit switches, a lever for the door, and a box for the fares."),
    "wheel_rig": ("Rig Steering Wheel", 5, "3 iron, 2 planks, 1 bone", dict(turn=.01), "As big as a table, with a skull to spin it by."),
    "wheel_bus": ("Bus Steering Wheel", 5, "3 iron, 1 leather, 1 yellow", dict(turn=.01), "Wide and flat, so you can lean on it at the lights."),
    "seat_air_ride": ("Air-Ride Seats", 62, "6 leather, 6 iron, 2 slime", dict(rough=.02), "On a cushion of air, with arms to rest yours on."),
    "seat_bus": ("Bus Bench Seats", 46, "5 leather, 5 iron, 1 slime", dict(), "Green vinyl. Somebody's written on the back of this one."),
    "seat_coach": ("Coach Seats", 58, "8 wool, 5 iron, 1 white", dict(), "High backs, a net for your magazine, and a pattern no one would choose."),
    # ---- campers and food trucks (tools/models/custom_campers.py): what goes behind the seats of a van, in a box, or down a bus ----
    "rear_camper": ("Camper Box", 210, "20 iron, 10 planks, 6 glass, 1 quartz", dict(rows=2, drag=.09, opens=3, room=1, box=1), "Tall enough to stand up in, with windows, a skylight and a ladder. All it wants is something in it. Two rows of storage. For pickups, haulers, vans and day cabs."),
    "rear_foodbox": ("Step-Van Box", 230, "28 iron, 2 glass", dict(rows=2, drag=.10, opens=3, room=1, box=1), "Ribs, rivets and a fan in the roof. Put a kitchen and a counter in it and you're in business. Two rows of storage. For pickups, haulers, vans and day cabs."),
    "kitchen_stove": ("Camp Stove", 26, "5 iron, 3 planks, 1 campfire", dict(burners=1), "Two rings, a kettle and a bottle of gas under the table. Cooks one thing at a time."),
    "kitchen_galley": ("Oak Galley", 74, "6 iron, 10 planks, 1 furnace, 1 copper", dict(burners=2, rows=1), "Oak doors, a sink, and mugs on hooks. Cooks two things at a time. A row of storage."),
    "kitchen_full": ("Full Kitchen", 120, "10 iron, 10 planks, 2 furnace, 6 copper, 2 quartz", dict(burners=3, cook=1.15, rows=1), "An oven, four rings and a copper hood: nicer than most houses. Cooks three things at a time, a bit quicker. A row of storage."),
    "kitchen_griddle": ("Flat-Top Griddle", 130, "22 iron, 2 furnace, 1 paper", dict(burners=4, cook=1.5, thrift=.8), "A yard and a half of hot steel. Cooks four things at a time, half as fast again."),
    "kitchen_fryer": ("Twin Fryers", 110, "20 iron, 2 furnace, 2 bucket", dict(burners=3, cook=1.8, thrift=.8), "Two vats, two baskets, and a warm place for the fries. Cooks three things at a time, nearly twice as fast."),
    "kitchen_pizza": ("Brick Pizza Oven", 340, "6 iron, 24 brick, 1 campfire", dict(burners=4, cook=1.25, thrift=2), "A real one, with a real fire in the back. It weighs about what you'd think. Cooks four things at a time on half the fuel."),
    "kitchen_smoker": ("Barrel Smoker", 160, "18 iron, 1 campfire, 2 planks", dict(burners=6, cook=.8, thrift=3), "Low and slow. Cooks six things at a time, on a third of the fuel, when it's good and ready."),
    "kitchen_coffee": ("Coffee Bar", 90, "10 iron, 8 planks, 2 copper, 2 redstone, 1 glass", dict(burners=2, brews=1, rows=1), "Chrome, steam, and doughnuts under glass. Cooks two things at a time, and roasts coffee three times as fast. A row of storage."),
    "bed_platform": ("Platform Bed", 34, "6 planks, 3 wool, 1 iron", dict(beds=1, rows=1), "A sheet of ply, a mattress and somebody's gran's quilt. Sleeps one. A row of storage under it."),
    "bed_bunks": ("Bunk Beds", 58, "12 planks, 6 wool, 2 iron", dict(beds=2, rows=1), "One up, one down. Sleeps two, where the roof's high enough. A row of storage."),
    "bed_captain": ("Captain's Bed", 64, "14 planks, 3 wool, 2 gold, 1 lantern", dict(beds=1, rows=2), "Dark wood and brass, off a ship, with drawers right down to the floor. Sleeps one. Two rows of storage."),
    "bed_canopy": ("Canopy Bed", 52, "6 planks, 10 wool, 2 gold, 2 glowstone", dict(beds=1), "Velvet, tassels and fairy lights, for somebody who's camping under protest. Sleeps one."),
    "cupboards_shelves": ("Wire Shelves", 22, "5 iron, 1 crate", dict(rows=1), "Tins, a sack and some crates. Goes under the counter. A row of storage."),
    "cupboards_wood": ("Cane Cupboards", 40, "12 planks, 1 gold, 2 bamboo", dict(rows=2), "Oak and cane, with brass knobs. Goes under the counter. Two rows of storage."),
    "cupboards_fridge": ("Fridge and Larder", 74, "12 iron, 4 planks, 2 ice, 1 redstone", dict(rows=3), "Round-shouldered, mint green, and it hums. Goes under the counter. Three rows of storage. Dye it any color you like."),
    "cupboards_steel": ("Prep Chiller", 80, "16 iron, 2 ice, 1 redstone", dict(rows=2), "Steel doors under, and tubs of everything along the top. Goes under the counter. Two rows of storage."),
    "nook_dinette": ("Diner Booth", 60, "6 planks, 4 leather, 3 iron", dict(sits=2), "Two red benches and a table, by the window. Seats two more, even on the road. For buses."),
    "nook_woodstove": ("Wood Stove", 120, "14 iron, 6 brick, 1 campfire", dict(cosy=1), "Cast iron, with a kettle on it. While it's parked, everyone near it feels better. For buses."),
    "nook_workbench": ("Workbench", 66, "10 planks, 4 iron, 1 bench", dict(crafts=1, rows=1), "A vice, a saw, and a birdhouse nobody's finished. Use it to craft on the road. A row of storage. For buses."),
    "counter_hatch": ("Serving Hatch", 30, "9 iron, 1 glowstone", dict(sells=4), "Cuts a hole in the side and hangs the piece on a hinge. Shows four things for sale."),
    "counter_awning": ("Striped Awning Counter", 34, "7 iron, 5 wool, 1 glowstone", dict(sells=6), "Like a shop on the corner, only it goes home at night. Shows six things for sale. Dye its stripes."),
    "counter_wood": ("Oak Bar", 48, "7 iron, 8 planks, 1 glowstone", dict(sells=6, shutter=1), "A slab to lean on, and a shutter that rolls up out of the way. Shows six things for sale."),
    "counter_glass": ("Glass Counter", 46, "9 iron, 8 glass, 2 glowstone", dict(sells=9), "Everything's lit up behind glass, so nobody can walk past it. Shows nine things for sale."),
    "menu_chalk": ("Chalkboard Menu", 8, "3 planks, 1 white, 1 black", dict(), "Writes itself: what's for sale, and for how much."),
    "menu_lit": ("Lighted Menu", 12, "4 iron, 1 glass, 2 glowstone", dict(lit=1), "Black letters on a white light, so they can read the prices from across the road."),
    "menu_neon": ("Neon Menu", 12, "4 iron, 4 glass, 1 pink, 1 redstone", dict(lit=1), "Pink and blue tubes round the prices. It buzzes."),
    "awning_canvas": ("Striped Camp Awning", 30, "5 iron, 6 wool, 2 planks", dict(chairs=2), "Rolls out over two folding chairs and a table with a lantern on it. Dye its stripes."),
    "awning_lights": ("Party Awning", 32, "4 iron, 6 wool, 4 planks, 2 glowstone", dict(chairs=2, lit=1), "Strings of colored lamps, two deck chairs, and something cold in a tub. Dye it any color you like."),
    "awning_tiki": ("Tiki Awning", 44, "2 iron, 12 bamboo, 2 hay, 2 wool", dict(chairs=2, lit=1), "Palm thatch, two torches, two stools and a coconut."),
    "roofext_burger": ("Giant Burger", 70, "5 iron, 1 hay, 2 leather, 1 lime", dict(sign=1, drag=.05), "Two of everything, and sesame on top. They'll see you coming."),
    "roofext_hot_dog": ("Giant Hot Dog", 60, "5 iron, 1 hay, 1 leather, 1 yellow", dict(sign=1, drag=.04), "As long as the roof's wide, with mustard the whole way."),
    "roofext_taco": ("Giant Taco", 56, "5 iron, 1 hay, 1 leather, 1 lime", dict(sign=1, drag=.05), "Crunchy, and the size of a wheelbarrow."),
    "roofext_pizza": ("Giant Pizza Slice", 50, "5 iron, 1 hay, 1 red", dict(sign=1, drag=.05), "One slice. It would feed a village."),
    "roofext_donut": ("Giant Doughnut", 58, "5 iron, 1 hay, 1 pink", dict(sign=1, drag=.05), "Pink, with sprinkles, and a hole you could throw a chicken through."),
    "roofext_cone": ("Giant Ice Cream Cone", 54, "5 iron, 1 hay, 1 pink, 1 white", dict(sign=1, drag=.05), "Three scoops and a cherry. It never drips."),
    "roofext_coffee": ("Giant Coffee Cup", 48, "5 iron, 2 paper, 2 cocoa", dict(sign=1, drag=.05), "To go. A long way, by the size of it."),
    "roofext_fish": ("Giant Fish", 52, "6 iron, 1 bone, 1 quartz", dict(sign=1, drag=.03), "Caught this morning, by the look on its face."),
}
# What's for electric cars and hybrids: battery packs built up out of modules, what looks after them, what they're charged through, and
# the motors that help an engine along. (Their shapes are in tools/models/custom_electric.py.)
PARTS |= {
    "pack_tray": ("Four-Module Battery Case", 32, "8 iron, 4 copper", dict(modules=4), "Room for four modules, and a manager to look after them. Fill it with whatever you've got."),
    "pack_skateboard": ("Eight-Module Battery Case", 58, "14 iron, 8 copper", dict(modules=8, turn=.02, armor=.02), "As wide as the car, down where weight does some good."),
    "pack_floor": ("Twelve-Module Battery Case", 84, "20 iron, 12 copper", dict(modules=12, turn=.03, armor=.04), "The whole floor. It'll cross the map, if you can lift it."),
    "module_lead": ("Lead-Acid Module", 55, "4 iron, 1 coal", dict(store=.8, push=45, fill=3), "Six golf cart batteries in a box. Cheap, heavy, and slow to fill."),
    "module_nickel": ("Nickel Module", 32, "2 iron, 3 copper, 2 redstone", dict(store=1.0, push=90, fill=8), "Out of a taxi with four hundred thousand miles on it, and still good."),
    "module_iron": ("Iron-Phosphate Module", 38, "5 iron, 3 copper, 3 redstone, 1 gold", dict(store=1.5, push=110, fill=16), "Plain and hard to upset. It takes a charge better than most."),
    "module_lithium": ("Lithium Module", 36, "2 iron, 2 copper, 1 battery", dict(store=2.0, push=170, fill=12), "A few hundred little cells, end up in rows. What the sealed packs are full of."),
    "module_race": ("Race Module", 24, "2 iron, 6 copper, 1 battery, 2 blaze", dict(store=1.3, push=320, fill=30, cool=-.03), "Flat pouches squeezed between plates. All the power there is, for not very long."),
    "module_solid": ("Solid-State Module", 34, "2 iron, 4 copper, 2 battery, 2 diamond, 2 amethyst", dict(store=3.0, push=260, fill=24), "No liquid in it at all. Nobody will say who makes them."),
    "module_handmade": ("Handmade Module", 36, "3 iron, 2 copper, 2 gold, 4 coal, 3 redstone", dict(store=2.0, push=170, fill=12), "Its cells were rolled, filled and welded by hand at a Cell Bench."),
    "bms_basic": ("Basic Pack Manager", 3, "2 iron, 2 copper, 3 redstone", dict(), "Keeps the modules in step. The worst one sets the pace."),
    "bms_smart": ("Smart Pack Manager", 3, "2 iron, 2 gold, 4 redstone, 2 quartz", dict(alone=1), "Works every module by itself, so you can mix them, and none is held back."),
    "bms_race": ("Race Pack Manager", 4, "2 iron, 3 gold, 6 redstone, 1 diamond", dict(alone=1, gives=.25, takes=.25), "Lets them give more than they ought to, and watches them do it."),
    "cooler_fan": ("Pack Fans", 4, "2 iron, 1 copper, 1 redstone", dict(chill=.2, cool=.03), "Two fans and a duct. Better than nothing."),
    "cooler_plate": ("Pack Cold Plate", 12, "3 iron, 6 copper", dict(chill=.45, cool=.08), "Coolant, up one side of the modules and down the other."),
    "cooler_chiller": ("Pack Chiller", 21, "5 iron, 8 copper, 2 redstone, 1 iron_gear", dict(chill=.9, cool=.15), "Off an air conditioner. Keeps the pack cold while it charges flat out."),
    "port_home": ("Charge Port", 3, "2 iron, 2 copper, 1 redstone", dict(fill=30), "A socket behind a little door, for charging at home."),
    "port_fast": ("Fast-Charge Port", 5, "2 iron, 6 copper, 2 redstone, 1 gold", dict(fill=120), "Two fat pins under the ordinary ones, for the quick chargers."),
    "port_ring": ("Light-Ring Charge Port", 5, "2 iron, 6 copper, 2 redstone, 1 gold, 2 glowstone", dict(fill=120, ring=1), "A fast one, with a ring of light round it that fills up as the car does."),
    "alternator_hybrid": ("Belt Starter-Generator", 16, "5 iron, 10 copper, 2 redstone, 1 gold_gear", dict(charge=2, assist=25, belt=1), "An alternator that pushes back. Stops the engine at the lights, and helps it away again."),
    "assist_flywheel": ("Flywheel Motor", 38, "6 iron, 12 copper, 2 redstone, 1 gold_gear", dict(assist=70), "A thin one, between the engine and the gearbox. It'll move the car with the engine off."),
    "assist_axle": ("Electric Axle", 64, "10 iron, 16 copper, 4 redstone, 2 gold_gear", dict(assist=140, across=1), "Turns the wheels the engine doesn't. All-wheel drive, with nothing down the middle."),
    "assist_hubs": ("Hub Motors", 46, "8 iron, 16 copper, 4 redstone, 2 gold_gear", dict(assist=100, across=1, rough=-.03), "One inside each of the wheels the engine doesn't turn."),
    "hybrid_nickel": ("Nickel Hybrid Pack", 41, "4 iron, 5 copper, 3 redstone", dict(store=.7, push=70), "Small, and happy to be filled and emptied all day."),
    "hybrid_lithium": ("Lithium Hybrid Pack", 38, "3 iron, 4 copper, 1 battery", dict(store=1.4, push=150), "Twice as far without the engine, and more to push with."),
    "hybrid_capacitor": ("Supercapacitors", 22, "3 iron, 8 copper, 2 gold, 2 quartz", dict(store=.2, push=320), "Full in one stop, empty in one start. Race cars have them."),
    "hybrid_plugin": ("Plug-In Hybrid Pack", 118, "6 iron, 8 copper, 2 battery, 2 redstone", dict(store=4.5, push=170, plug=1), "To work and back on electricity alone. It needs a charge port."),
    "generator_twin": ("Two-Cylinder Range Extender", 72, "12 iron, 8 copper, 1 iron_gear, 1 bucket", dict(tank=1, makes=16), "A little engine with a tank of its own. It never turns the wheels: it keeps the pack from going flat."),
    "generator_turbine": ("Turbine Range Extender", 48, "8 iron, 10 copper, 2 gold_gear, 1 bucket, 2 blaze", dict(tank=2, makes=45, thirst=1.3), "Makes enough to drive on all day, and a noise like an airport."),
    "roofext_solar": ("Solar Roof Panels", 18, "3 iron, 6 glass, 4 redstone, 2 quartz", dict(solar=1.2, drag=.01), "Two dark panels that make a little electricity all day, moving or parked."),
}

# And what an electric motor's built from by hand, on an Engine Stand, as engines are. A housing with stock parts in it is the whole motor
# of the same sort, to the horsepower.
PARTS |= {
    "block_electric": ("Electric Motor Housing", 60, "7 iron, 2 copper",
        dict(hp=190, size=1, heat=.2, fuel=2, redline=1.1, rpm=9000, scale=.4, paint=0xB4B8BE, up=4, down=3, housing=1), "A finned can with nothing in it. Windings, a rotor and an inverter go in by hand."),
    "block_electric_dual": ("Dual-Motor Housing", 113, "10 iron, 4 copper, 1 iron_gear",
        dict(hp=440, size=2, burn=1.5, heat=.2, fuel=2, redline=1.3, rpm=9500, scale=.75, paint=0xB4B8BE, up=4, down=3, housing=1), "Two cans end to end, for two motors on one shaft."),
    "block_electric_rig": ("Triple-Motor Rig Housing", 412, "2 iron_block, 10 copper, 2 iron_gear",
        dict(hp=680, size=5, burn=1.9, heat=.2, fuel=2, redline=.8, carry=.5, rpm=7000, scale=2.2, paint=0x50565F, up=4, down=3, housing=1), "Three of them, each as big as a barrel, in a cradle for a big rig."),
    "windings_hand": ("Hand-Wound Stator", 20, "2 iron, 8 copper", dict(power=-.22, strong=1.15), "Copper wire, wound on by hand over a long evening. Nearly even."),
    "windings_handmade": ("Handmade Stator", 21, "3 iron, 10 copper", dict(strong=1.3), "Drawn up and wound a coil at a time at a Winding Bench."),
    "rotor_handmade": ("Handmade Rotor", 14, "5 iron, 8 redstone", dict(strong=1.35), "Every magnet in it was set by hand at a Winding Bench, and nobody lost a finger."),
    "windings_round": ("Round-Wire Stator", 21, "3 iron, 10 copper", dict(strong=1.3), "Wound by a machine. What most motors have."),
    "windings_hairpin": ("Hairpin Stator", 23, "3 iron, 14 copper, 1 gold", dict(power=.15, strong=1.55), "Square bars bent like hairpins, with no room wasted between them."),
    "windings_axial": ("Axial-Flux Stator", 16, "4 iron, 12 copper, 2 gold", dict(power=.08, strong=1.4, corner=-.12, spin=.10, revs=-.12), "A pancake of coils. Enormous torque, and in no hurry to rev."),
    "rotor_cage": ("Squirrel-Cage Rotor", 16, "5 iron, 3 copper", dict(power=-.08, strong=1.5, revs=.10), "Copper bars and no magnets. Cheap, tough, and a bit weaker."),
    "rotor_magnet": ("Magnet Rotor", 14, "4 iron, 4 redstone", dict(strong=1.35), "Strong magnets, buried in steel."),
    "rotor_carbon": ("Carbon-Sleeved Rotor", 11, "3 iron, 6 redstone, 4 coal, 1 diamond", dict(power=.06, strong=1.7, revs=.35, spin=.03), "Wrapped in carbon fiber so it doesn't fly to bits. Spins half as fast again."),
    "inverter_homemade": ("Homemade Inverter", 9, "3 iron, 4 copper, 3 redstone", dict(power=-.06, strong=1.1, burn=1.18, regen=-.35), "Built on a board, in a lunch box. It hums, and it gets warm."),
    "inverter_silicon": ("Silicon Inverter", 7, "2 iron, 3 copper, 3 redstone, 2 quartz", dict(strong=1.3), "Turns the pack's current into the motor's. A good plain one."),
    "inverter_carbide": ("Carbide Inverter", 6, "2 iron, 3 copper, 5 redstone, 1 diamond", dict(power=.04, strong=1.6, burn=.88, regen=.25), "Wastes next to nothing, driving or braking."),
    "jacket_fins": ("Cooling Fins", 4, "3 iron", dict(strong=1.15, cool=-.05), "Air goes past them. That's all."),
    "jacket_water": ("Water Jacket", 7, "2 iron, 3 copper", dict(strong=1.35), "Coolant, round and round the motor."),
    "jacket_oil": ("Oil-Spray Cooling", 9, "3 iron, 5 copper, 1 iron_gear", dict(strong=1.8, cool=.10), "Oil, squirted straight onto the windings. For when you mean it."),
}


# Hot rods and lowriders (tools/models/custom_rods.py).
PARTS |= {
    "engine_flathead": ("Flathead V8 Engine", 235, "24 iron, 5 iron_gear, 4 copper, 5 redstone, 4 piston", dict(hp=175, size=3, burn=1.15, heat=1.25, redline=.70, rpm=4000, litres=3.9, cylinders=8), "Its valves are down beside its pistons, and its heads are as flat as a griddle, and about as hot. It started all this."),
    "intake_triple": ("Three Carburetors", 12, "7 iron, 3 iron_gear, 2 copper", dict(power=.12, high=2.6, heat=.05, roar=.7), "Three in a row, with a chrome hat on each. Setting one is easy. Setting three is a hobby."),
    "intake_scoop": ("Bug Catcher Scoop", 14, "8 iron, 1 gold_gear, 1 copper", dict(power=.16, high=4.6, heat=.04, roar=1, drag=.02), "A great polished mouth with three brass flaps in it. Catches air. Also bugs."),
    "exhaust_lakes": ("Lakes Pipes", 19, "9 iron, 2 nugget", dict(power=.05, loud=1.5, bare=1.7, free=.62, pipe=1.4, split=1, deep=.25, rasp=.3, short=1), "Chrome cones along the sills, capped for the street. They were for racing on dry lakes, and still are."),
    "exhaust_headers": ("Open Headers", 12, "9 iron, 2 copper", dict(power=.09, loud=1.9, bare=1.95, free=1, pipe=.8, split=1, deep=.15, rasp=.7, short=1), "Four pipes a side, swept down into one open cone. There's no more to it than that, and no muffler either."),
    "suspension_dropped": ("Dropped Axle", 42, "10 iron, 2 iron_gear, 4 nugget", dict(lift=-1.1, turn=-.01, carry=.04, rough=.02), "An axle with its middle bent down, drilled full of holes, on one spring laid across the car. At the back it's much the same."),
    "diff_quick_change": ("Quick-Change Differential", 38, "7 iron, 3 iron_gear, 1 gold_gear", dict(traction=.05, up=9, down=9, slip=1), "Take off six nuts and swap two gears, and it's another car. The widest range of any on the dyno."),
    "front_deuce": ("Deuce Front End", 21, "7 iron, 1 nugget", dict(drag=.02, cool=.03), "One tall painted grille shell, round at the shoulders. You've seen it on a hundred T-shirts."),
    "front_track": ("Track-Nose Front End", 17, "7 iron, 1 leather", dict(drag=-.04), "Beaten out over a tree stump, with one round mouth and straps to hold it on."),
    "front_brass": ("Brass Radiator Front End", 26, "4 iron, 4 copper, 1 gold", dict(drag=.05, cool=.06), "A square brass radiator with its cap on top. Polish it on Sundays."),
    "front_boulevard": ("Boulevard Front End", 27, "8 iron, 3 nugget", dict(drag=.03), "Flat, wide and sharp at the corners, under one long chrome brow. Best seen going slowly."),
    "grille_deuce": ("Deuce Grille", 4, "4 bars, 2 nugget", dict(cool=.05), "Thin upright bars, leaning out to a post down the middle."),
    "grille_tube": ("Tube Grille", 5, "3 iron, 2 nugget", dict(cool=.03), "Fat chrome tubes from side to side, with a bullet in the middle."),
    "grille_tooth": ("Toothy Grille", 7, "4 iron, 2 nugget", dict(cool=.01), "A big chrome grin. Brush twice a day."),
    "lights_bullet": ("Bullet Headlights", 5, "2 iron, 1 glass, 1 glowstone", dict(), "Chrome bullets on stalks, each with an eyelid."),
    "lights_frenched": ("Frenched Headlights", 5, "2 iron, 1 glass, 1 glowstone", dict(drag=-.01), "Sunk into the metal and leaded in smooth, so there's no edge to find."),
    "lights_brass": ("Brass Lamps", 6, "4 copper, 1 glass, 1 glowstone, 1 gold", dict(), "Off a carriage, near enough, with a little chimney on each."),
    "bumper_front_nerf": ("Front Nerf Bars", 6, "4 iron", dict(armor=.04), "Two bent loops and a bar between. For nudging."),
    "bumper_front_bullet": ("Bullet Front Bumper", 19, "7 iron, 2 slime", dict(armor=.10), "A deep chrome blade with a pair of great cones on it, and a rubber tip on each, for manners."),
    "bumper_front_pan": ("Front Roll Pan", 6, "3 iron", dict(armor=.01, drag=-.01), "No bumper at all: painted metal, rolled under."),
    "bumper_rear_nerf": ("Rear Nerf Bars", 6, "4 iron", dict(armor=.03), "Two bent loops and a bar between."),
    "bumper_rear_continental": ("Continental Kit", 34, "9 iron, 1 tire", dict(armor=.07, drag=.02), "A spare wheel, stood up outside in a cover to match the paint, on a bumper long enough to have lunch on."),
    "bumper_rear_pan": ("Rear Roll Pan", 6, "3 iron", dict(armor=.01, drag=-.01), "Smooth and painted, with the plate let into it and a hole for each pipe."),
    "hood_center": ("Center-Hinged Hood", 17, "5 iron, 3 nugget", dict(cool=.02), "Two halves on one long hinge, with a pair of handles each side."),
    "hood_peaked": ("Peaked Hood", 18, "6 iron", dict(room=1.1), "Leaded smooth, but for one long ridge from end to end."),
    "fenders_skirted": ("Skirted Fenders", 26, "9 iron, 2 nugget", dict(drag=-.02), "The back wheels are behind skirts, and there's a long chrome spear down each side."),
    "fenders_bobbed": ("Bobbed Fenders", 11, "5 iron", dict(drag=.01), "Cut short, with the edges rolled. They keep off some of the rain."),
    "fenders_sides": ("Louvered Hood Sides", 12, "5 iron", dict(cool=.05), "Rows of louvers down the sides, and nothing at all over the wheels."),
    "windshield_duvall": ("Raked V Windshield", 9, "3 glass, 2 iron, 1 nugget", dict(drag=-.01), "Two leaning panes that meet in a point, framed in bright metal. Only for cars with no roof."),
    "door_shaved": ("Shaved Door", 16, "4 iron, 1 glass, 1 redstone", dict(drag=-.01), "No handle, no lock, no trim. It opens with a button, and nobody's telling where."),
    "door_cut": ("Cut-Down Door", 11, "3 iron, 2 leather", dict(), "No window: a low side with a padded roll along the top, for your elbow."),
    "roof_carson": ("Padded Top", 17, "3 iron, 4 wool, 2 leather", dict(armor=.01), "Stuffed cream canvas on a steel frame. Sits low, and looks best on something lower."),
    "rear_coupe": ("Coupe Rear", 45, "10 iron, 1 glass, 2 nugget", dict(rows=1, opens=1, drag=-.01), "A little upright window, and a round lid that rolls down to the bumper. A row of storage."),
    "rear_turtle": ("Turtle-Deck Rear", 40, "10 iron, 1 glass, 1 nugget", dict(rows=1, opens=1), "A high round deck, right behind the seats, and under a roof, an oval window. A row of storage."),
    "taillights_teardrop": ("Blue Dot Taillights", 3, "1 iron, 1 glass, 1 red, 1 redstone, 1 amethyst", dict(), "Red drops with a blue dot in each. At night they look purple, which used to be a crime."),
    "taillights_triple": ("Triple Taillights", 5, "2 iron, 2 glass, 1 red, 1 redstone", dict(), "Three round ones a side, in a chrome frame. The middle ones are for backing up."),
    "taillights_lantern": ("Lantern Taillights", 4, "2 copper, 1 glass, 1 red, 1 redstone, 1 gold", dict(), "A pair of little brass lanterns with red glass."),
    "mirror_peep": ("Peep Mirrors", 1, "1 iron, 1 glass", dict(), "Small, round and clamped to the top of the door."),
    "rim_wire_hundred": ("Knock-Off Wire Wheel", 9, "3 iron, 6 nugget", dict(), "Two cones of chrome spokes, and a two-eared nut you take off with a hammer."),
    "rim_wire_lace": ("Laced Wire Wheel", 9, "3 iron, 6 nugget, 1 white", dict(), "The same, with the spokes and the barrel in any color you dye them."),
    "rim_wire_gold": ("Gold Wire Wheel", 10, "2 iron, 3 gold, 4 nugget", dict(), "Gold spokes, gold lip, gold nut. Subtle, from space."),
    "rim_wire_thirties": ("Old Wire Wheel", 8, "3 iron, 2 nugget", dict(), "Painted, with a bright cap. Every farm had four."),
    "rim_salt": ("Moon Disc Wheel", 8, "4 iron", dict(drag=-.004), "One plain spun disc over all of it, for the salt flats."),
    "rim_artillery": ("Artillery Wheel", 13, "1 iron, 4 planks, 1 gold", dict(), "Ten turned spokes in a steel rim, as cannons had, and then cars."),
    "rim_smoothie": ("Smoothie Wheel", 9, "3 iron, 1 nugget", dict(), "Plain painted steel, a bright ring, and half a moon in the middle."),
    # Somebody's own: what they are is up to whoever drew them (see com.reiko.cars.wheels), and no bench makes them.
    "rim_handmade": ("Hand-Cast Rim", 5, "4 iron, 2 quartz", dict(), "Poured, turned and cut by somebody who wanted one like nobody else's."),
    "tire_handmade": ("Hand-Cut Tire", 8, "1 tire", dict(grip=1), "Its tread was cut a square at a time."),
    "tire_thin_white": ("Pinstripe Whitewall Tire", 8, "1 tire, 1 white", dict(grip=.99), "One thin white line, for small wheels with a lot of spokes."),
    "tire_redline": ("Redline Tire", 8, "1 tire, 1 slime, 1 red", dict(grip=1.08, snow=-.08, mud=.36, sand=.44), "A red line, for cars that go past in one."),
    "tire_cheater": ("Cheater Slick", 9, "2 tire, 1 slime", dict(grip=1.2, wet=-.24, snow=-.2, rough=-.04, mud=.24, sand=.5, patch=1.1), "Just enough tread to be allowed on the road, with a shoulder like a pie crust."),
    "tire_balloon": ("Balloon Tire", 10, "2 tire, 1 white", dict(grip=.92, wet=.02, rough=.05, mud=.52, sand=.6), "Tall, soft and nearly all white."),
    "pumps_double": ("Two-Pump Rack", 46, "8 iron, 6 copper, 1 piston, 1 battery", dict(punch=.15, thirst=1.3), "Two hydraulic pumps and two more batteries, in the trunk. Hydraulics hop higher."),
    "pumps_quad": ("Four-Pump Rack", 92, "14 iron, 12 copper, 2 piston, 2 battery, 1 gold", dict(punch=.32, thirst=1.7), "One for each corner, in chrome and gold. Hold on to your hat."),
    "pumps_show": ("Competition Pump Rack", 88, "12 iron, 14 copper, 3 piston, 2 battery, 1 gold_gear, 1 diamond_gear, 2 glowstone", dict(punch=.5, thirst=2.2), "Built to win on a hop stick, and lit so the judges can see why. Eats batteries."),
    "wheel_chain": ("Chain Steering Wheel", 4, "2 chain, 1 iron", dict(turn=-.01), "Tow chain, welded into a ring. It's cold in winter and it's cold in summer."),
    "wheel_banjo": ("Banjo Steering Wheel", 3, "2 iron, 1 bone, 2 string", dict(), "A thin cream rim on bunches of wire. Don't try to play it."),
    "dash_handmade": ("Hand-Built Dashboard", 12, "4 iron, 2 leather", dict(), "Every dial, switch and vent on it is where somebody wanted it. Laid out, cut and wired by hand at a Dashboard Bench."),
    "sub_handmade": ("Handmade Speaker Box", 20, "4 planks, 4 iron, 2 copper, 1 redstone", dict(watts=350), "Sawn, glued and screwed together by hand at a Speaker Bench, and tuned till it sounds right."),
    "wheel_handmade": ("Handmade Steering Wheel", 2, "4 planks, 2 leather, 2 iron", dict(), "Carved, wrapped and stitched by hand at a Carving Bench. The buttons on it do what somebody wanted them to."),
    "shifter_handmade": ("Handmade Shifter", 1, "2 planks, 1 leather, 1 iron", dict(), "A knob turned by hand at a Carving Bench, on a lever just as long as somebody wanted it."),
    "seat_handmade": ("Handmade Seats", 36, "4 iron, 6 leather, 2 wool", dict(turn=.008, rough=.005), "Welded, carved and covered by hand at a Seat Bench, and just the shape somebody wanted."),
    "cage_handmade": ("Handmade Roll Cage", 45, "14 bars, 2 iron", dict(armor=.26, turn=.02, paint=0xC92A2A), "Bent, notched and welded by hand at a Cage Bench, out of bars somebody drew themselves."),
    "dash_engine_turned": ("Engine-Turned Dashboard", 13, "5 iron, 2 glass, 1 redstone, 1 nugget", dict(), "Bright metal, swirled all over with a wire brush, and a dial for everything."),
    "ornament_ram": ("Ram Ornament", 1, "2 iron, 2 nugget", dict(), "Head down, horns first."),
    "ornament_lady": ("Winged Lady Ornament", 1, "2 iron, 1 feather", dict(), "Leaning into the wind. She's never once looked back."),
    "ornament_rocket": ("Rocket Ornament", 1, "2 iron, 1 red", dict(), "What everybody thought cars would be by now."),
    "ornament_swan": ("Swan Ornament", 1, "2 iron, 1 feather, 1 nugget", dict(), "Graceful. Bites."),
    "ornament_eagle": ("Gold Eagle Ornament", 1, "2 gold, 1 feather", dict(), "Wings up, about to land on something."),
    "ornament_dragon": ("Ender Dragon Ornament", 1, "2 iron, 1 pearl, 1 black", dict(), "Small, for a dragon. The eyes light up."),
    "ornament_creeper": ("Creeper Ornament", 1, "2 iron, 1 lime", dict(), "It isn't lit. Probably."),
    "ornament_skull": ("Skull Ornament", 1, "3 bone, 1 redstone", dict(), "With crossed bones behind it, and a glow in its eyes."),
    "ornament_axolotl": ("Axolotl Ornament", 1, "2 iron, 1 pink", dict(), "Smiling into the wind."),
}

# What parts come covered in, till somebody sews them something else (see tools/models/covers.py): the fabric, the pattern on what's let into
# them, and the colors of the rest, of that, and of the thread.
COVERS = {
    "seat_cloth": ("cloth", "plain", 0x464A54, 0x62687A, 0x9AA0AE), "seat_leather": ("leather", "pleats", 0x92623A, 0xA47246, 0xE0BC8A),
    "seat_race": ("cloth", "plain", 0x2A2B2F, 0xBA2224, 0xF0C41E), "seat_tuck": ("leather", "pleats", 0xB0282A, 0xE2DCCE, 0xB8B0A0),
    "seat_handmade": ("leather", "pleats", 0x2A2B2F, 0x3A3C42, 0x71777F),
    "seat_crate": ("plaid", "plain", 0x963C34, 0x566E4E, 0xE8E0C8), "seat_sport": ("suede", "diamonds", 0x2C2D32, 0x3A3C42, 0xD8322E),
    "seat_rally": ("suede", "ribs", 0x2A2B2F, 0x2F4A8C, 0xE6E8EC), "seat_lowback": ("flake", "pleats", 0x1F5FA8, 0xE8E6DE, 0xE8E6DE),
    "seat_bomber": ("leather", "plain", 0x6E4424, 0x7E4E2A, 0xD8B27C), "seat_captain": ("velvet", "buttons", 0x6A1E2E, 0x7C2438, 0xD0A54A),
    "seat_air_ride": ("leather", "pleats", 0x423A36, 0x7C5A3E, 0x96765A), "seat_bus": ("leather", "plain", 0x3E5C42, 0x486A4C, 0x9AA88E),
    "seat_coach": ("plaid", "plain", 0x2C3A78, 0xC8463C, 0xE8E0C8), "dash_rig": ("leather", "plain", 0x3E2F28, 0x3E2F28, 0xB08A5A),
    "wheel_bus": ("leather", "plain", 0x1E1F22, 0x1E1F22, 0x6A6E78), "door_rig": ("leather", "pleats", 0x5C2826, 0x74332E, 0xC0A078),
    "door_coach": ("leather", "plain", 0x464A54, 0x565B68, 0x8A8E98),
    "wheel": ("leather", "plain", 0x26272B, 0x26272B, 0x8A8E98), "wheel_sport": ("suede", "plain", 0x2A2B30, 0x2A2B30, 0xD8322E),
    "dash": ("leather", "plain", 0x2E2F34, 0x2E2F34, 0x6A6E78), "dash_wood": ("leather", "plain", 0x4C3222, 0x74492C, 0xC8A06C),
    "wheel_banjo": ("leather", "plain", 0x26272B, 0x26272B, 0x8A8E98), "dash_engine_turned": ("leather", "pleats", 0x7A1C1E, 0x7A1C1E, 0xE6E0D0),
    "door_cut": ("leather", "pleats", 0x7E4E2A, 0x7E4E2A, 0xD8B27C), "roof_carson": ("leather", "pleats", 0x8A2A26, 0x8A2A26, 0xE6E0D0),
    "dash_digital": ("leather", "plain", 0x26272C, 0x2E3036, 0x4AA0FF), "shifter": ("leather", "plain", 0x2A2B2F, 0x2A2B2F, 0x8A8E98),
    "shifter_gated": ("leather", "plain", 0x7A2A24, 0x7A2A24, 0xE8D8C0), "shifter_pistol": ("leather", "plain", 0x3A2418, 0x3A2418, 0xB08A5A),
    "shifter_short": ("suede", "plain", 0x2A2B2F, 0x2A2B2F, 0xD8322E),
    "cage_show": ("leather", "plain", 0x8E1E22, 0x8E1E22, 0xE8E6DE), "door": ("leather", "plain", 0x3A3B40, 0x46484E, 0x7A7E88),
    "roof": ("cloth", "plain", 0x969592, 0x969592, 0xB8B7B2),
    "saddle": ("leather", "plain", 0x2A2B2F, 0x34353A, 0x8A8E98), "sissy": ("leather", "plain", 0x2A2B2F, 0x2A2B2F, 0x8A8E98),
    "saddle_spring": ("leather", "plain", 0x7E4E2A, 0x7E4E2A, 0xD8B27C), "saddle_king": ("leather", "buttons", 0x5C221E, 0x5C221E, 0xD0A54A),
    "saddle_banana": ("flake", "pleats", 0xE6E2D6, 0xE6E2D6, 0xB0AA9C), "saddle_cafe": ("leather", "ribs", 0x7E4E2A, 0x7E4E2A, 0xD8B27C),
    "saddle_motocross": ("suede", "plain", 0x243C8C, 0x243C8C, 0xE6E8EC), "saddle_touring": ("leather", "biscuits", 0x2E2F34, 0x2E2F34, 0x6A6E78),
}


def cover(id):
    """What it comes covered in: its own, or what its kind of part does."""
    return COVERS.get(id) or COVERS.get("_".join(id.split("_")[:2])) or COVERS.get(id.split("_")[0]) or COVERS["seat_cloth"]


# What isn't made at the Parts Bench: there's another place for it.
ELSEWHERE = ("hood_handmade", "fenders_handmade", "door_handmade", "roof_handmade", "trunk_handmade")

KINDS = {
    # what an id starts with: (the kind's name in the game, what a page of them is called)
    "engine": ("engine", "Engines"), "block": ("engine", "Engines"), "crank": ("crankshaft", "Crankshafts"), "rods": ("rods", "Connecting Rods"),
    "pistons": ("pistons", "Pistons"), "rotors": ("pistons", "Pistons"), "oil_pan": ("oil_pan", "Oil Pans"), "gasket": ("gaskets", "Head Gaskets"),
    "seals": ("gaskets", "Head Gaskets"), "heads": ("heads", "Cylinder Heads"), "cam": ("camshaft", "Camshafts"), "ports": ("camshaft", "Camshafts"),
    "valves": ("valvetrain", "Valvetrains"), "timing": ("timing", "Timing Sets"), "flywheel": ("flywheel", "Flywheels"),
    "covers": ("covers", "Valve Covers"), "intake": ("intake", "Intakes"), "turbo": ("boost", "Turbos and Superchargers"),
    "supercharger": ("boost", "Turbos and Superchargers"), "ignition": ("ignition", "Ignitions"), "alternator": ("alternator", "Alternators"),
    "radiator": ("radiator", "Radiators"), "battery": ("battery", "Batteries"), "nitrous": ("nitrous", "Nitrous"), "tank": ("tank", "Fuel Tanks and Battery Packs"),
    "pack": ("tank", "Fuel Tanks and Battery Packs"), "pump": ("pump", "Fuel Pumps"), "transmission": ("transmission", "Transmissions"),
    "drive": ("drivetrain", "Drivetrains"), "diff": ("differential", "Differentials"), "exhaust": ("exhaust", "Exhausts"),
    "muffler": ("muffler", "Mufflers"), "speaker": ("speakers", "Speakers"), "sub": ("subwoofer", "Subwoofers"), "amp": ("amplifier", "Amplifiers"),
    "steering": ("steering", "Steering"), "suspension": ("suspension", "Suspension"), "sway_bar": ("sway_bar", "Sway Bars"),
    "brake": ("brake", "Brakes"), "rim": ("rim", "Wheels"), "tire": ("tire", "Tires"), "front": ("front", "Front Ends"), "grille": ("grille", "Grilles"),
    "lights": ("headlights", "Headlights"), "bumper_front": ("front_bumper", "Front Bumpers"), "hood": ("hood", "Hoods"),
    "fenders": ("fenders", "Fenders"), "windshield": ("windshield", "Windshields and Windows"), "door": ("door", "Doors"), "hinges": ("door_hinges", "Door Hinges"), "roof": ("roof", "Roofs"),
    "skirts": ("skirts", "Side Skirts"), "cage": ("cage", "Roll Cages"), "rear": ("rear", "Rear Bodies"), "trunk": ("trunk_lid", "Trunk Lids"), "taillights": ("taillights", "Taillights"),
    "bumper_rear": ("rear_bumper", "Rear Bumpers"), "spoiler": ("spoiler", "Spoilers"), "mirror": ("mirrors", "Mirrors"),
    "roofext": ("roof_extra", "Roof Extras"), "seat": ("seats", "Seats"), "wheel": ("steering_wheel", "Steering Wheels"), "dash": ("dashboard", "Dashboards"),
    "shifter": ("shifter", "Shifters"), "gauges": ("gauges", "Gauges"), "charm": ("charm", "Mirror Hangers"),
    "climate": ("climate", "Heaters and Air Conditioning"), "wiper": ("wipers", "Wipers"),
    "belts": ("belts", "Seat Belts"), "airbag": ("airbags", "Airbags"),
    "tips": ("exhaust_tips", "Exhaust Tips"), "underglow": ("underglow", "Underglow"),
    "coupler": ("coupler", "Couplers"), "jack": ("jack", "Jacks and Legs"), "axle": ("axle", "Axles"), "tbrake": ("trailer_brakes", "Trailer Brakes"),
    "tfender": ("trailer_fenders", "Trailer Fenders"), "deck": ("deck", "Decks"), "side": ("sides", "Sides and Bodies"), "gate": ("gate", "Gates and Ramps"),
    "top": ("trailer_top", "Trailer Tops"), "tongue": ("tongue", "Tongue Extras"), "tlight": ("trailer_lights", "Trailer Lights"),
    "winch": ("winch", "Winches"), "plow": ("plow", "Snow Plows"), "tow": ("tow_gear", "Tow Gear"), "lightbar": ("light_bar", "Working Light Bars"),
    "rollers": ("rollers", "Track Frames"), "track": ("track", "Tracks"), "hull": ("hull", "Hulls and Floats"), "waterdrive": ("water_drive", "Water Drives"),
    "jet": ("jet", "Jet Engines"),
    "fuse": ("fuse_box", "Fuse Boxes"), "switches": ("switch_panel", "Switch Panels"), "horn": ("horn", "Horns"), "smoke": ("smoke_maker", "Smoke and Bubbles"),
    "glight": ("gadget_lights", "Gadget Lights"), "opener": ("door_openers", "Door Openers"), "camera": ("backup_camera", "Backup Cameras"),
    "pumps": ("hydraulic_pumps", "Hydraulic Pumps"), "ornament": ("ornament", "Hood Ornaments"),
    "cab": ("cab_lights", "Cab Lights and Signs"), "sleeper": ("sleeper", "Sleepers and Headache Racks"), "stoparm": ("stop_arm", "Stop Arms"),
    "module": ("pack_module", "Battery Modules"), "bms": ("pack_manager", "Pack Managers"), "cooler": ("pack_cooler", "Pack Coolers"),
    "port": ("charge_port", "Charge Ports"), "assist": ("assist_motor", "Hybrid Motors"), "hybrid": ("hybrid_pack", "Hybrid Packs"),
    "generator": ("generator", "Range Extenders"), "windings": ("stator", "Motor Windings"), "rotor": ("rotor", "Motor Rotors"),
    "inverter": ("inverter", "Inverters"), "jacket": ("motor_cooling", "Motor Cooling"),
    "kitchen": ("kitchen", "Kitchens"), "bed": ("bed", "Beds"), "cupboards": ("cupboards", "Cupboards"), "nook": ("nook", "Bus Nooks"),
    "counter": ("counter", "Serving Counters"), "menu": ("menu_board", "Menu Boards"), "awning": ("awning", "Awnings"),
}


# What isn't made at the Parts Bench: at a machine of its own, to somebody's own design.
BY_HAND = ("rim_handmade", "tire_handmade", "brake_handmade", "headers_handmade", "lights_handmade", "taillights_handmade", "dash_handmade",
           "wheel_handmade", "shifter_handmade", "sub_handmade", "block_handmade", *bodykitlist.PARTS, "tank_handmade", "bars_handmade", "fairing_handmade", "tail_handmade", "saddle_handmade", *mufflerlist.PARTS, *springlist.BY_HAND, "seat_handmade", "cage_handmade", "windings_handmade", "rotor_handmade", "module_handmade")


def kind(id):
    """What kind of part `id` is, as the game names it."""
    if id.startswith("farm_"):
        return farmlist.kind(id)
    for n in (2, 1):
        k = "_".join(id.split("_")[:n])
        if k in KINDS:
            return KINDS[k][0]
    raise KeyError(id)


PARTS |= emergencylist.PARTS
KINDS |= emergencylist.KINDS
PARTS |= gearlist.PARTS
KINDS |= gearlist.KINDS
PARTS |= securitylist.PARTS
KINDS |= securitylist.KINDS
PARTS |= expeditionlist.PARTS
KINDS |= expeditionlist.KINDS
PARTS |= assistlist.PARTS
KINDS |= assistlist.KINDS
PARTS |= brakelist.PARTS
KINDS |= brakelist.KINDS
PARTS |= workshoplist.PARTS
KINDS |= workshoplist.KINDS
PARTS |= headerlist.PARTS
KINDS |= headerlist.KINDS
PARTS |= mufflerlist.PARTS
PARTS |= bodykitlist.PARTS
PARTS = setuplist.tuned(PARTS) | setuplist.PARTS | springlist.CAR
KINDS |= setuplist.KINDS
PARTS |= axlelist.PARTS
KINDS |= axlelist.KINDS
PARTS |= turbolist.PARTS
KINDS |= turbolist.KINDS
PARTS |= blowerlist.PARTS
KINDS |= blowerlist.KINDS
PARTS |= fuellist.PARTS
KINDS |= fuellist.KINDS
PARTS |= nitrouslist.PARTS
KINDS |= nitrouslist.KINDS
PARTS |= coolinglist.PARTS
KINDS |= coolinglist.KINDS

KIND_NAMES = {k: name for k, name in KINDS.values()} | {"engine_block": "Engine Blocks"} | gearlist.CASES | turbolist.CASES | blowerlist.CASES | fuellist.CASES | nitrouslist.CASES | coolinglist.CASES  # the Parts Bench lists blocks and cases on their own

BUILT = gearlist.BUILT | turbolist.BUILT | blowerlist.BUILT | fuellist.BUILT | nitrouslist.BUILT | coolinglist.BUILT  # what's in a case, once it's all there

# And motorcycles.
FRAMES |= bikeslist.FRAMES
CAR_NAMES |= bikeslist.CAR_NAMES
PARTS |= bikeslist.PARTS | springlist.BIKE
KINDS |= {k: (kind, None) for k, kind in bikeslist.KINDS.items()} | springlist.KINDS
KIND_NAMES |= {"bike_" + k: name for k, name in bikeslist.KIND_NAMES.items()} | {k: bikeslist.KIND_NAMES[k] for k in ("pegs", "kickstand")} | springlist.KIND_NAMES

# And their engines, built up by hand; and blocks people cast themselves.
import enginelist

PARTS |= enginelist.PARTS
KINDS |= enginelist.KINDS
KIND_NAMES |= {"barrels": "Cylinder Barrels"}

# And quads, karts, buggies and snowmobiles, which share some of a motorcycle's parts.
import toyslist

FRAMES |= toyslist.FRAMES
CAR_NAMES |= toyslist.CAR_NAMES
PARTS = toyslist.share(PARTS) | toyslist.PARTS
KINDS |= {k: (kind, None) for k, kind in toyslist.KINDS.items()}
KIND_NAMES |= {"toy_" + k: name for k, name in toyslist.KIND_NAMES.items()}

# And tractors, combines, and what they pull.
FRAMES |= farmlist.FRAMES
TRAILERS |= farmlist.IMPLEMENTS
CAR_NAMES |= farmlist.CAR_NAMES
PARTS |= farmlist.PARTS
KIND_NAMES |= farmlist.KIND_NAMES
COVERS |= farmlist.COVERS
