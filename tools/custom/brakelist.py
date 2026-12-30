"""What shares a custom car's braking out between its front wheels and its back ones, and the one brake that's a player's own; in the same form
as partslist.py's (which takes these in with its own). The shapes are in tools/models/custom_brakes.py, under the same ids, but for the
handmade brake's: the game makes that itself (com.reiko.cars.brakes.BrakeShapes).

These stats mean something only here (com.reiko.cars.brakes.Stopping):

  down, up  how many steps it can be set to the back, and to the front; a step's a hundredth of all the stopping
  knob      1 if it can be set from the driver's seat, on the move
  antilock  1 if it lets go of a wheel before it locks
"""

PARTS = {
    "brake_handmade": ("Handmade Brake", 9, "4 iron, 1 leather", dict(brake=1), "Drawn up, turned, drilled and bored by hand at a Brake Bench."),
    "bias_valve": ("Proportioning Valve", 1, "1 iron, 2 copper", dict(down=6, up=6), "A brass screw in the line to the back brakes. Set it standing still, with your head under the dash."),
    "bias_knob": ("Brake Balance Knob", 2, "2 iron, 2 copper, 1 red", dict(down=10, up=10, knob=1), "A red knob on the dash and a cable to the pedal. More to the front, more to the back, as you drive."),
    "bias_pedals": ("Twin-Cylinder Pedal Box", 7, "5 iron, 3 copper, 1 slime", dict(down=18, up=18, knob=1), "One cylinder for the front, one for the back, and a bar between them. Sets further than any valve, from the driver's seat."),
    "bias_antilock": ("Anti-Lock Brakes", 6, "4 iron, 4 copper, 5 redstone, 1 quartz", dict(down=4, up=4, antilock=1), "Lets go of a wheel just before it locks, fifteen times a second. You can steer with your foot all the way down."),
}

KINDS = {"bias": ("brake_balance", "Brake Balance")}
