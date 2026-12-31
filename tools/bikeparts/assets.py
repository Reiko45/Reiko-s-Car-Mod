"""Everything about gas tanks, handlebars, fairings, tails and saddles of people's own that isn't code or a shape: words, the Motorcycle Bench's recipe, what it drops and its block states:
python3 tools/bikeparts/assets.py

The bench's shape is in tools/models/motorcyclebench.py and the parts in tools/custom/bikeslist.py. (Their own shapes are made by the game:
bikeparts/BikePartShapes.java, SkinShapes.java and SaddleShapes.java. Their sounds are in tools/sounds/skins.py.)
"""
import json
import os

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "../../src/main/resources")
ASSETS = os.path.join(RES, "assets/reikocars")
DATA = os.path.join(RES, "data/reikocars")


def hinted(start, words):
    """Words that come with something said about them: (key, word, hint)."""
    return [pair for key, word, hint in words for pair in ((start + key, word), (start + key + ".hint", hint))]


def called(start, words):
    return [(start + key, word) for key, word in words]


def amounts(key, words):
    """What each notch of a dial's called, from its least."""
    return [("bikeparts.reikocars.%s.%d" % (key, i), word) for i, word in enumerate(words)]


INCH = 2.46  # to one of the model's pixels


WORDS = [
    ("block.reikocars.motorcycle_bench", "Motorcycle Bench"),
    ("container.reikocars.motorcycle_bench", "Motorcycle Bench"),
    ("part_stat.reikocars.bars_size", "%s in wide, %s in high"),
    *called("part_stat.reikocars.bars_sits.", [
        ("sky", "Hands up in the sky"),
        ("ears", "Hands up by the ears"),
        ("shoulders", "Hands at shoulder height"),
        ("chest", "Sitting up straight"),
        ("forward", "Leaning forward a little"),
        ("tucked", "Tucked right down"),
    ]),
    # ---- what they're made of ----
    ("bikeparts.reikocars.tank", "%s Gas Tank"),
    ("bikeparts.reikocars.bars", "%s Handlebars"),
    *hinted("bikeparts.reikocars.cap.", [
        ("flip", "Flip-Up", "A round chrome cap that flips up."),
        ("flush", "Flush", "Level with the tank, with a ring of little bolts."),
        ("twin", "Twin", "One on each side of the middle. Only one of them's real."),
        ("monza", "Monza", "A big polished one off a race bike, that snaps open."),
    ]),
    *hinted("bikeparts.reikocars.top.", [
        ("none", "Nothing", "Just the metal."),
        ("strip", "Chrome Strip", "A chrome strip down the middle."),
        ("strap", "Leather Strap", "A leather strap with a buckle, from front to back."),
        ("console", "Console", "A chrome console with a clock in it."),
    ]),
    *hinted("bikeparts.reikocars.sides.", [
        ("plain", "Plain", "Nothing on them."),
        ("rubber", "Knee Pads", "Rubber where knees go."),
        ("chrome", "Chrome Panels", "A chrome panel on each side, further forward."),
        ("both", "Both", "Chrome in front, and rubber where knees go."),
    ]),
    *hinted("bikeparts.reikocars.metal.", [
        ("steel", "Steel", "Heavy, cheap and forgiving. The easiest to start with."),
        ("aluminum", "Aluminum", "Less than half the weight. It gives way quickly, and it melts quickly."),
        ("stainless", "Stainless", "Hard work to shape. It never rusts."),
        ("copper", "Copper", "Soft and heavy, and much too pretty to paint."),
    ]),
    *hinted("bikeparts.reikocars.finish.", [
        ("paint", "Painted", "Takes any dye or paint."),
        ("polished", "Polished", "The metal itself, shined up."),
        ("brushed", "Brushed", "The metal itself, with a satin look."),
    ]),
    *hinted("bikeparts.reikocars.brace.", [
        ("none", "None", "Open in the middle."),
        ("bar", "Crossbar", "A thin bar from one side to the other."),
        ("padded", "Padded", "A crossbar with a soft pad round it, for landing on."),
    ]),
    *hinted("bikeparts.reikocars.grips.", [
        ("rubber", "Rubber", "Ribbed black rubber."),
        ("leather", "Leather", "Leather, wound round and round."),
        ("waffle", "Waffle", "The old kind, with little squares all over."),
        ("foam", "Foam", "Fat and soft, for a long way."),
    ]),
    *hinted("bikeparts.reikocars.ends.", [
        ("plain", "Caps", "Just a cap on each."),
        ("weights", "Weights", "A metal weight on each, so they don't buzz."),
        ("streamers", "Streamers", "Bright ribbons that hang off the ends. Everyone wants them."),
    ]),
    *hinted("bikeparts.reikocars.tube.", [
        ("steel", "Steel", "Stays where it's bent. The easiest to start with."),
        ("chromoly", "Chromoly", "Stronger, so it's thinner and lighter. Springs back some."),
        ("aluminum", "Aluminum", "Half the weight. Springs back more."),
        ("titanium", "Titanium", "Light and very strong. It fights back the most."),
    ]),
    *hinted("bikeparts.reikocars.bars_finish.", [
        ("chrome", "Chrome", "Shiny all over."),
        ("black", "Black", "Black all over."),
        ("paint", "Painted", "Takes any dye or paint."),
        ("brushed", "Brushed", "The metal itself, with a satin look."),
    ]),
    *called("bikeparts.reikocars.tank_preset.", [
        ("teardrop", "Teardrop"), ("cafe", "Caf\u00e9"), ("peanut", "Peanut"), ("fat", "Fat"), ("coffin", "Coffin"), ("hump", "Superbike"), ("slim", "Slim"), ("board_track", "Board Track"),
    ]),
    *called("bikeparts.reikocars.bars_preset.", [
        ("street", "Street"), ("drag", "Drag"), ("tracker", "Tracker"), ("clubman", "Clubman"), ("ape", "Ape Hangers"), ("zed", "Z-Bars"), ("buckhorn", "Buckhorn"), ("banana", "Banana Bike"),
    ]),
    # ---- the bench's screen ----
    *called("gui.reikocars.bikeparts.", [
        ("make", "Make It"),
        ("signed", "Signed"),
        ("unsigned", "Not Signed"),
        ("sign.hint", "Whether it says who made it"),
        ("copy", "Copy"),
        ("copy.hint", "Copies this design as a code, to keep or to send to a friend"),
        ("copied", "Copied. Send it to a friend, or keep it"),
        ("paste", "Paste"),
        ("pasted", "There it is"),
        ("no_code", "What you copied isn't a code for anything that's made here"),
        ("again", "Make Another"),
        ("back", "Back to Drawing"),
        ("leave", "Leave It"),
        ("enough", "Good Enough"),
        ("enough.hint", "Leaves the rest of the leaks alone. It won't be as good a tank"),
        ("own", "Your Own"),
        ("preset.hint", "Ready-made shapes to start from"),
        ("undo", "\u21b6"),
        ("undo.hint", "Undo (Ctrl+Z)"),
        ("look", "\u25ce"),
        ("look.hint", "Look from another side. You can also drag the motorcycle to turn it, and scroll to get closer"),
        ("carried", "You have %s, it takes %s"),
        ("degrees", "%s\u00b0"),
        ("percent", "%s%%"),
        ("marks", "%s of %s"),
        ("nearby", "%s, over there"),
        ("tab.tank", "Gas Tank"),
        ("tab.bars", "Handlebars"),
        ("tab.fairing", "Fairing"),
        ("tab.tail", "Tail or Rear Fender"),
        ("tab.saddle", "Saddle"),
        ("round.0", "Square"),
        ("round.1", "Sharp"),
        ("round.2", "Soft"),
        ("round.3", "Round"),
        ("round.4", "Very Round"),
        ("dents.0", "None"),
        ("dents.1", "Slight"),
        ("dents.2", "Medium"),
        ("dents.3", "Deep"),
        ("gauge.0", "Thin"),
        ("gauge.1", "Medium"),
        ("gauge.2", "Fat"),
        ("gauge.3", "Extra Fat"),
        ("row.bike", "Bike"),
        ("row.bike.hint", "Which motorcycle to see it on. It fits every other one too"),
        ("row.bike.about", "Whatever you draw is made to fit the frame it goes on"),
        ("row.bike.near", "The one that's standing by the bench"),
        ("row.round", "Corners"),
        ("row.round.hint", "How round it is, seen from the front"),
        ("row.round.about", "How round it is, seen from the front"),
        ("row.dents", "Knees"),
        ("row.dents.hint", "How deep the dents for your knees are"),
        ("row.dents.about", "Something to hold on to with your knees helps in corners, but takes up room for gas"),
        ("row.cap", "Cap"),
        ("row.cap.hint", "What the gas goes in under"),
        ("row.top", "On Top"),
        ("row.top.hint", "What runs along the top of it"),
        ("row.sides", "Sides"),
        ("row.sides.hint", "What's on each side"),
        ("row.metal", "Metal"),
        ("row.metal.hint", "What it's made of: how much it weighs, and how hard it is to make"),
        ("row.finish", "Finish"),
        ("row.finish.hint", "What goes over the metal"),
        ("row.gauge", "Tube"),
        ("row.gauge.hint", "How thick the tube is"),
        ("row.gauge.about", "Fat tube looks tough and weighs more, but can't be bent as tight"),
        ("row.brace", "Brace"),
        ("row.brace.hint", "What goes across the middle"),
        ("row.grips", "Grips"),
        ("row.grips.hint", "What your hands hold on to"),
        ("row.ends", "Ends"),
        ("row.ends.hint", "What's on the ends"),
        ("dot.hint", "Drag it up or down. Hold Shift to move the whole line"),
        ("dot.top", "How high the top is"),
        ("dot.wide", "How wide it is"),
        ("dot.low", "How far down it hangs"),
        ("dot.lift", "How high the risers are"),
        ("dot.inner", "The first bend"),
        ("dot.outer", "The second bend"),
        ("dot.grip", "The grip"),
        ("dot.tip", "Which way the grip points"),
        ("dot.bend.hint", "Drag to move it. Scroll while dragging to move it closer or farther"),
        ("dot.tip.hint", "Drag to turn it"),
        ("size.tank", "Holds %s buckets"),
        ("size.tank_one", "Holds %s bucket"),
        ("size.bars", "%s in wide, %s in high"),
        ("sits.sky", "Hands up in the sky"),
        ("sits.ears", "Hands up by the ears"),
        ("sits.shoulders", "Hands at shoulder height"),
        ("sits.chest", "Sitting up straight"),
        ("sits.forward", "Leaning forward a bit"),
        ("sits.tucked", "Tucked right down"),
        ("rides.turn", "Corners %s"),
        ("rides.drag", "Wind %s"),
        ("rides.mass", "Weighs %s kg"),
        ("trouble.small", "Too small to hold any gas"),
        ("trouble.kink", "Bent too tight: the tube would kink"),
        ("trouble.fork", "It runs into the fork"),
        ("trouble.tank", "Your hands would hit the tank"),
        ("trouble.short", "There's no room for a grip"),
        # ---- making them ----
        ("stage.beat", "Beat it into shape"),
        ("stage.seam", "Weld the two halves"),
        ("stage.water", "Look for leaks"),
        ("stage.bend", "Bend the tube"),
        ("stage.wire", "Pull the wires through"),
        ("tight", "No leaks"),
        ("leaks", "Leaks: %s"),
        ("bend.wanted", "Bend it to"),
        ("bend.match", "Match the left"),
        ("bend.now", "Pulled to"),
        ("bend.is", "Came out at"),
        ("say.beat", "Hold to swing the mallet, and move along the sheet. Beat it down to the green line"),
        ("say.beating", "Keep going, down to the green line"),
        ("say.beat_there", "That's deep enough here. Move along"),
        ("say.beat_rest", "Nearly there. Find the places that are still too high"),
        ("say.beat_over", "Too deep! There's no beating it back up"),
        ("say.seam", "Hold to weld, and move slowly along the seam. Every place should turn green"),
        ("say.seam_more", "Stay a little longer, till it's green"),
        ("say.seam_good", "Good. Move along"),
        ("say.seam_lump", "That's a lump. Move faster"),
        ("say.seam_hole", "It burned right through! That can be fixed later"),
        ("say.seam_done", "It's all joined. Let go, and see if it's tight"),
        ("say.dunk", "Into the water with it..."),
        ("say.leaks", "Hold the torch on the bubbles till they stop"),
        ("say.tight", "Not one bubble!"),
        ("say.bend", "Hold to pull the lever, and let go just past the green line: this metal springs back %s%%"),
        ("say.bend_other", "Now the right side. Whatever the left came out as, make this one the same"),
        ("say.bending", "Keep pulling. Lower the mouse to go slower"),
        ("say.bend_past", "A little past the line, and let go"),
        ("say.bend_more", "It sprang back short. Pull it a bit further"),
        ("say.bend_good", "Right on the line"),
        ("say.bend_over", "Bent too far"),
        ("say.bend_under", "Not quite far enough"),
        ("say.wire", "Hold to push the wires in, and steer them around the bends"),
        ("say.wiring", "Stay in the middle"),
        ("say.wire_nearly", "There's the end!"),
        ("say.wire_stuck", "It's caught. Wiggle it loose"),
        ("verdict.tank.good", "Smooth as an egg, and it doesn't leak a drop."),
        ("verdict.tank.deep", "Some places were beaten too deep."),
        ("verdict.tank.holes", "The torch burned right through."),
        ("verdict.tank.lumps", "The weld is lumpy in places."),
        ("verdict.tank.leaks", "It leaked like a sieve before you fixed it."),
        ("verdict.tank.unfinished", "It was never finished."),
        ("verdict.bars.good", "Both sides the same, and not a kink in them."),
        ("verdict.bars.over", "Some bends went too far."),
        ("verdict.bars.under", "Some bends didn't go far enough."),
        ("verdict.bars.unlike", "The two sides don't match."),
        ("verdict.bars.again", "Pulling a bend over and over creased it."),
        ("verdict.bars.snags", "The wires kept catching on the bends."),
        ("verdict.bars.scrapes", "The wires got scraped on the way through."),
        ("verdict.bars.unfinished", "They were never finished."),
        ("then", "Goes on any custom motorcycle, where an ordinary one would."),
    ]),
    # ---- fairings, tails and saddles ----
    *called("bikeparts.reikocars.fairing.", [
        ("bars", "%s Handlebar Fairing"), ("half", "%s Half Fairing"), ("long", "%s Fairing"), ("full", "%s Full Fairing"),
    ]),
    ("bikeparts.reikocars.tail_cowl", "%s Tail Cowl"),
    ("bikeparts.reikocars.tail_fender", "%s Rear Fender"),
    ("bikeparts.reikocars.saddle", "%s Saddle"),
    *hinted("bikeparts.reikocars.mount.", [
        ("frame", "Frame", "Bolted to the frame: it stays put when you steer, and it can be as long as you like."),
        ("bars", "Handlebars", "Bolted to the handlebars: it turns with them, so a heavy one slows you down in corners."),
    ]),
    *hinted("bikeparts.reikocars.nose.", [
        ("plain", "Plain", "Just the headlight."),
        ("beak", "Beak", "A beak out over the front wheel. It keeps the mud off, so it's quicker on rough ground."),
        ("ducts", "Air Ducts", "A duct on each side of the headlight. They help keep the engine cool."),
    ]),
    *hinted("bikeparts.reikocars.vents.", [
        ("none", "None", "Not a hole in it. An engine behind it gets hot."),
        ("slots", "Slots", "Two long slanted slots. Air gets out, and the wind hardly notices."),
        ("gills", "Gills", "A row of narrow slits, like a shark's."),
        ("holes", "Holes", "Rows of round holes."),
        ("mesh", "Mesh", "A big opening with wire mesh in it. Cools well."),
        ("window", "Window", "One big hole, to show off the engine. Cools best, and the wind gets caught in it."),
    ]),
    *hinted("bikeparts.reikocars.screen.", [
        ("none", "None", "Nothing. Mind the bugs."),
        ("clear", "Clear", "Clear as a window."),
        ("smoke", "Smoke", "Lightly smoked."),
        ("dark", "Dark", "So dark you'd better look over it."),
        ("amber", "Amber", "Yellow, for bright days and old race bikes."),
        ("blue", "Blue", "See-through blue."),
        ("green", "Green", "See-through green, like an old bottle."),
        ("red", "Red", "See-through red."),
    ]),
    *hinted("bikeparts.reikocars.stripe.", [
        ("none", "None", "One color all over."),
        ("middle", "Middle", "One wide stripe down the middle."),
        ("pair", "Pair", "Two stripes, side by side down the middle."),
        ("flash", "Flash", "A stripe along each side that gets wider toward the back."),
        ("below", "Two-Tone", "The bottom half in another color."),
        ("nose", "Tip", "The front end in another color."),
        ("checkers", "Checkers", "A band of checkers along each side."),
    ]),
    *hinted("bikeparts.reikocars.tail.", [
        ("cowl", "Cowl", "A pointed tail behind the seat, up over the wheel. Good in the wind."),
        ("fender", "Fender", "It goes around the wheel, like on a chopper or an old racer."),
    ]),
    *hinted("bikeparts.reikocars.stays.", [
        ("hidden", "Hidden", "Held up from underneath, where nobody can see."),
        ("one", "One Pair", "A bar on each side."),
        ("two", "Two Pairs", "Two bars on each side."),
        ("hoop", "Hoop", "A chrome hoop up behind the seat, to lean against."),
    ]),
    *hinted("bikeparts.reikocars.tag.", [
        ("hung", "Hung", "On a bracket below the taillight."),
        ("tucked", "Tucked In", "Up close under the tail."),
        ("none", "None", "No license plate. Only for the track."),
    ]),
    *hinted("bikeparts.reikocars.behind.", [
        ("nothing", "Nothing", "One pad, from front to back."),
        ("step", "Step", "A pad of its own for a passenger, one step up."),
        ("hump", "Hump", "A painted hump to brace against. No room for a passenger."),
        ("backrest", "Backrest", "Something to lean on."),
    ]),
    *hinted("bikeparts.reikocars.under.", [
        ("frame", "Frame", "Sits right on the frame."),
        ("coils", "Coils", "Two fat coil springs at the back. Bouncy, and soft on bad roads."),
        ("hairpins", "Hairpins", "Two springs bent like hairpins."),
    ]),
    *hinted("bikeparts.reikocars.foam.", [
        ("firm", "Firm", "Lets you feel what the bike is doing. Hard on a long ride."),
        ("medium", "Medium", "A bit of everything."),
        ("soft", "Soft", "Comfortable. You sink into it."),
        ("gel", "Gel", "The most comfortable there is, and the heaviest."),
        ("horsehair", "Horsehair", "What they used before there was foam."),
        ("sprung", "Sprung", "Little springs with padding over them, like an old sofa."),
    ]),
    *hinted("bikeparts.reikocars.fabric.", [
        ("cloth", "Cloth", "Plain, and it grips a little."),
        ("leather", "Leather", "It's always been leather."),
        ("suede", "Suede", "Grips best, for hanging off in corners."),
        ("velvet", "Velvet", "Soft, and grips well. Keep it out of the rain."),
        ("flake", "Metal-Flake", "Sparkly vinyl. Slippery!"),
        ("plaid", "Plaid", "Two colors, checked."),
        ("fur", "Shaggy Fur", "Long, warm and ridiculous."),
        ("scales", "Scales", "From something with scales."),
    ]),
    *hinted("bikeparts.reikocars.stitch.", [
        ("plain", "Plain", "Smooth."),
        ("pleats", "Tuck and Roll", "Soft ribs from front to back."),
        ("ribs", "Ribbed", "Ribs from side to side."),
        ("diamonds", "Diamonds", "Quilted in diamonds."),
        ("buttons", "Buttons", "Deep, with a button in every dimple."),
        ("biscuits", "Biscuits", "Little square cushions."),
        ("hexes", "Honeycomb", "Quilted like a honeycomb."),
        ("stripes", "Stripes", "Two stripes in the main color."),
    ]),
    *hinted("bikeparts.reikocars.edge.", [
        ("plain", "Plain", "Just a seam."),
        ("piping", "Piping", "A cord sewn in all along the edge."),
        ("studs", "Studs", "Metal studs along the edge."),
        ("fringe", "Fringe", "Strips that hang down and blow about."),
    ]),
    *amounts("reach", ["%d in" % round((5.2 + 0.5 * n) * INCH) for n in range(9)]),
    *amounts("back", ["None"] + ["%d in" % round((5.6 + 1.1 * n) * INCH) for n in range(8)]),
    *amounts("roundness", ["Razor Sharp", "Sharp", "Crisp", "Firm", "Soft", "Softer", "Round", "Rounder", "Like an Egg"]),
    *amounts("tall", ["%d in" % round((1.4 + 1.05 * n) * INCH) for n in range(9)]),
    *amounts("lean", ["%d\u00b0" % (18 + 8 * n) for n in range(7)]),
    *amounts("long", ["Stubby", "Very Short", "Short", "Shortish", "Medium", "Longish", "Long", "Very Long", "Longest"]),
    *amounts("creep", ["Not at All", "A Little", "Some", "Most of It", "All the Way"]),
    *amounts("seat_long", ["Tiny", "Short", "Medium", "Long", "Full Length"]),
    *amounts("number", ["None"]),
    *called("bikeparts.reikocars.fairing_preset.", [
        ("half", "Half"), ("race", "Race"), ("dustbin", "Dustbin"), ("bubble", "Bubble"), ("tourer", "Tourer"), ("bikini", "Bikini"), ("batwing", "Batwing"), ("rally", "Rally"), ("stealth", "Stealth"),
    ]),
    *called("bikeparts.reikocars.tail_preset.", [
        ("sport", "Sport"), ("bee_sting", "Bee Sting"), ("wasp", "Wasp"), ("bum_stop", "Bum Stop"), ("bobbed", "Bobbed"), ("valanced", "Deep"), ("ducktail", "Ducktail"), ("skirted", "Skirted"),
    ]),
    *called("bikeparts.reikocars.saddle_preset.", [
        ("street", "Street"), ("cafe", "Caf\u00e9"), ("race", "Race"), ("enduro", "Enduro"), ("sprung", "Sprung"), ("armchair", "Armchair"), ("outlaw", "Outlaw"), ("banana", "Banana"),
    ]),
    *called("gui.reikocars.bikeparts.", [
        ("row.page", "Page"),
        ("row.page.hint", "There's more to pick than fits here. Click for the next page"),
        *called("page.", [("shape", "Shape (%s/%s)"), ("screen", "Screen (%s/%s)"), ("colors", "Colors (%s/%s)"), ("cover", "Cover (%s/%s)"), ("edge", "Edge (%s/%s)")]),
        ("row.mount", "Mount"),
        ("row.mount.hint", "What it's bolted to"),
        ("row.reach", "Nose"),
        ("row.reach.hint", "How far out in front its nose goes. A long pointed one is better in the wind"),
        ("row.back", "Lower"),
        ("row.back.hint", "How far back it goes beside the engine. That's what the wind likes best, but the engine gets hot behind it"),
        ("row.roundness", "Corners"),
        ("row.roundness.hint", "How round it is, seen from the front"),
        ("row.nose", "Front"),
        ("row.nose.hint", "What's around the headlight"),
        ("row.vents", "Vents"),
        ("row.vents.hint", "Holes in its sides, to let the heat out"),
        ("row.screen", "Screen"),
        ("row.screen.hint", "The windscreen, and what color it is"),
        ("row.tall", "Height"),
        ("row.tall.hint", "How tall the screen is. Tall ones keep the wind off you, up to a point"),
        ("row.lean", "Lean"),
        ("row.lean.hint", "How far back the screen leans"),
        ("row.stripe", "Stripes"),
        ("row.stripe.hint", "What's painted on it in the second color"),
        ("row.stripe_color", "Color"),
        ("row.stripe_color.hint", "What color the stripes are"),
        ("row.number", "Number"),
        ("row.number.hint", "A race number, on a white disc. Scroll to go faster"),
        ("row.tail", "Kind"),
        ("row.tail.hint", "A cowl behind the seat, or a fender around the wheel"),
        ("row.long", "Length"),
        ("row.long.hint", "How far back it goes, or how far around the wheel"),
        ("row.stays", "Bars"),
        ("row.stays.hint", "What holds the fender up"),
        ("row.tag", "Plate"),
        ("row.tag.hint", "Where the license plate goes"),
        ("row.behind", "Behind"),
        ("row.behind.hint", "What's behind whoever's riding"),
        ("row.creep", "On Tank"),
        ("row.creep.hint", "How far up the back of the tank it goes, for sliding forward in corners"),
        ("row.seat_long", "Length"),
        ("row.seat_long.hint", "How much of the frame it covers. There's no room for a passenger on a short one"),
        ("row.under", "Sits On"),
        ("row.under.hint", "What's under it"),
        ("row.foam", "Foam"),
        ("row.foam.hint", "What's in it"),
        ("row.fabric", "Fabric"),
        ("row.fabric.hint", "What it's covered in"),
        ("row.stitch", "Pattern"),
        ("row.stitch.hint", "How the middle of it is sewn"),
        ("row.main", "Sides"),
        ("row.main.hint", "What color its sides are"),
        ("row.insert", "Middle"),
        ("row.insert.hint", "What color the middle of it is"),
        ("row.thread", "Thread"),
        ("row.thread.hint", "What color it's sewn with"),
        ("row.edge", "Edge"),
        ("row.edge.hint", "What goes along its edge"),
        ("row.edge_color", "Color"),
        ("row.edge_color.hint", "What color that is"),
        ("line.top_edge", "How high the top is"),
        ("line.side", "How wide it is"),
        ("line.low_edge", "How far down it goes"),
        ("line.lift", "How far it kicks up"),
        ("line.skirt", "How far down its sides hang"),
        ("line.thick", "How thick it is"),
        *called("is.fairing.", [("bars", "Turns with the handlebars"), ("half", "Leaves the engine showing"), ("long", "Covers some of the engine"), ("full", "Covers the whole engine")]),
        *called("is.tail.", [("cowl", "Up behind the seat"), ("fender", "Around the wheel")]),
        *called("is.saddle.", [
            ("plank", "Like sitting on a plank"), ("firm", "Firm"), ("fine", "Comfortable enough"), ("soft", "Very comfortable"), ("armchair", "Like an armchair"),
            ("plank.solo", "Like a plank, for one"), ("firm.solo", "Firm, for one"), ("fine.solo", "Comfortable enough, for one"), ("soft.solo", "Very comfortable, for one"), ("armchair.solo", "Like an armchair, for one"),
        ]),
        ("rides.rough", "Off the road %s"),
        ("rides.cool", "Cooling %s"),
        ("size.shaped", "Corners %s   Wind %s   %s kg"),
        # ---- making them ----
        ("stage.roll", "Roll it into shape"),
        ("stage.snip", "Cut it out"),
        ("stage.heat", "Bend the screen"),
        ("stage.fasten", "Fasten it on"),
        ("stage.grind", "Grind the foam"),
        ("stage.sew", "Sew the cover"),
        ("stage.tack", "Pull it tight and tack it down"),
        ("say.roll", "Hold to close the wheels, and roll the sheet back and forth, up to the green line"),
        ("say.rolling", "Keep it moving"),
        ("say.roll_still", "Don't stop with the wheels closed! That leaves a ridge"),
        ("say.roll_rest", "Nearly there. Find the places that are still too flat"),
        ("say.roll_over", "Too round! There's no rolling it flat again"),
        ("say.roll_done", "That's the shape. Let go"),
        ("say.snip", "Click to cut. Every click is one bite, so aim along the green line first"),
        ("say.snipping", "Right on the line"),
        ("say.snip_in", "Too far in! That can't go back on"),
        ("say.snip_out", "A bit left over. That can be filed off"),
        ("say.snip_nearly", "Nearly all the way across"),
        ("say.heat", "Hold to blow hot air, and keep it moving. The whole screen has to turn green at once"),
        ("say.heat_rest", "It's getting soft. Don't let the rest cool down"),
        ("say.heat_close", "Too hot there! Move away"),
        ("say.heat_bubbles", "It's bubbling! Move away"),
        ("say.heat_drops", "There it goes, down over the mold"),
        ("say.fasten", "Hold to turn, and let go in the green, a quarter of the way around"),
        ("say.fastening", "Wait for it..."),
        ("say.fasten_now", "Now!"),
        ("say.fasten_short", "Not far enough yet. Turn it some more"),
        ("say.fasten_good", "Click. On to the next one"),
        ("say.fasten_far", "A bit too far, but it holds"),
        ("say.fasten_stripped", "That one's stripped"),
        ("say.grind", "Hold to grind, and take the foam down to the green line"),
        ("say.grinding", "Keep going, down to the green line"),
        ("say.grind_there", "That's enough here. Move along"),
        ("say.grind_rest", "Nearly there. Find the places that are still too high"),
        ("say.grind_under", "Too much! There's no putting it back"),
        ("say.grind_done", "That's the shape. Let go"),
        ("say.sew", "Hold to sew, and steer along the green line. The longer you hold, the faster it goes"),
        ("say.sewing", "Let go for a moment to slow down"),
        ("say.sew_off", "You're off the line!"),
        ("say.sew_nearly", "Nearly at the end"),
        ("say.tack", "Pull the cover tight, and click while the marker is in the green"),
        ("say.tacking", "Pull harder"),
        ("say.tack_tight", "Too tight. Ease off, or it'll tear"),
        ("say.tack_now", "Now!"),
        ("say.tack_loose", "That one's loose"),
        ("say.tack_torn", "It tore! Not so hard"),
        *[(f"verdict.{what}.{key}", text) for what, it in (("fairing", "fairing"), ("tail", "tail")) for key, text in (
            ("good", "Not a ridge in it, and every fastener is home." if it == "fairing" else "Smooth all the way to the tip."),
            ("round", "Some places were rolled too round."),
            ("ridges", "The wheels left ridges in it."),
            ("ragged", "Its edge is ragged."),
            ("bubbles", "There are bubbles in the screen."),
            ("stripped", "Some of the fasteners don't hold."),
            ("unfinished", "It was never finished."),
        )],
        ("verdict.saddle.good", "Tight as a drum, and every stitch is straight."),
        ("verdict.saddle.foam", "Too much foam came off in places."),
        ("verdict.saddle.crooked", "The seam wanders."),
        ("verdict.saddle.baggy", "The cover is baggy in places."),
        ("verdict.saddle.torn", "The cover tore while you were pulling it tight."),
        ("verdict.saddle.unfinished", "It was never finished."),
    ]),
    ("subtitles.reikocars.bikeparts.wheel", "Sheet metal rolls"),
    ("subtitles.reikocars.bikeparts.heat", "Heat gun blows"),
    ("subtitles.reikocars.bikeparts.sew", "Sewing machine rattles"),
    *called("part_stat.reikocars.", [
        ("fairing_screen", "%s screen, %s tall"), ("saddle_made_of", "%s cover, %s filling"),
        *called("saddle_sits.", [("plank", "Like sitting on a plank"), ("firm", "Firm"), ("fine", "Comfortable enough"), ("soft", "Very comfortable"), ("armchair", "Like an armchair")]),
    ]),
    # ---- the finished ones, among the planner's ideas ----
    *called("plan.reikocars.idea.", [
        ("long_goodbye", "Long Goodbye"), ("street_sweeper", "Street Sweeper"), ("board_walk", "Board Walk"), ("pocket_rocket", "Pocket Rocket"), ("fat_chance", "Fat Chance"), ("mule", "Mule"),
        ("tailwind", "Tailwind"), ("paper_cut", "Paper Cut"), ("dust_devil", "Dust Devil"), ("sitting_duck", "Sitting Duck"), ("bat_out_of_town", "Bat Out of Town"), ("easy_chair", "Easy Chair"), ("bubble_trouble", "Bubble Trouble"),
    ]),
    # ---- JEI ----
    ("jei.reikocars.about.motorcycle_bench", "Draw a gas tank, handlebars, a fairing, a tail or a saddle of your own, right on the motorcycle it's for: drag the dots to shape it, and pick what it's made of and what goes on it. Then make it by hand. A tank is beaten out, welded and checked for leaks under water. Handlebars are bent, both sides the same, and wired. Fairings and tails are rolled out of flat sheet, cut and fastened on. Saddles are carved, sewn and tacked down. How well you do that decides how good it is."),
    ("jei.reikocars.about.tank_handmade", "A gas tank of somebody's own design, from a Motorcycle Bench. It fits every custom motorcycle that takes a gas tank, and holds as much as its shape has room for."),
    ("jei.reikocars.about.bars_handmade", "Handlebars of somebody's own design, from a Motorcycle Bench. They fit every custom motorcycle. High ones catch the wind, low ones duck under it, and wide ones turn more easily."),
    ("jei.reikocars.about.fairing_handmade", "A fairing of somebody's own design, from a Motorcycle Bench. It fits every custom motorcycle. The more of you and the engine it hides, the less wind there is to push against. A closed one keeps the heat in, so give it some vents."),
    ("jei.reikocars.about.tail_handmade", "A tail cowl or a rear fender of somebody's own design, from a Motorcycle Bench. It fits every custom motorcycle, with the taillight and the license plate on it."),
    ("jei.reikocars.about.saddle_handmade", "A saddle of somebody's own design, from a Motorcycle Bench. It fits every custom motorcycle. A slim, firm one that grips helps you around corners, and a soft one is quicker over rough ground. A roll from the Sewing Machine puts another cover on it."),
]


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
        f.write(json.dumps(every, indent=2) + ("\n" if raw.endswith("\n") else ""))


TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}
RECIPES = {
    "motorcycle_bench": ({"I": {"tag": "c:ingots/iron"}, "B": {"tag": "c:storage_blocks/iron"}, "P": {"tag": "minecraft:planks"}, "S": {"tag": "minecraft:sand"}, "F": {"item": "minecraft:blast_furnace"},
                          "W": {"item": "minecraft:water_bucket"}, "C": {"item": "minecraft:crafting_table"}}, ["ISI", "FBW", "PCP"]),
}


def blocks():
    for name, (key, pattern) in RECIPES.items():
        states = {f"facing={way},lit={lit}": {"model": f"reikocars:block/{name}" + ("_lit" if lit == "true" else ""), **({"y": turn} if turn else {})}
                  for way, turn in TURNS.items() for lit in ("false", "true")}
        write(f"{ASSETS}/blockstates/{name}.json", {"variants": states})
        write(f"{ASSETS}/models/item/{name}.json", {"parent": f"reikocars:block/{name}"})
        write(f"{DATA}/loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [
            {"type": "minecraft:item", "name": f"reikocars:{name}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}], "random_sequence": f"reikocars:blocks/{name}"})
        write(f"{DATA}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern, "result": {"count": 1, "id": f"reikocars:{name}"}})
    path = os.path.join(RES, "data/minecraft/tags/block/mineable/pickaxe.json")
    with open(path, encoding="utf-8") as f:
        tag = json.load(f)
    tag["values"] += [f"reikocars:{name}" for name in RECIPES if f"reikocars:{name}" not in tag["values"]]
    write(path, tag)


if __name__ == "__main__":
    words()
    blocks()
