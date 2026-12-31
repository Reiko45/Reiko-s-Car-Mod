"""Grilles, bumpers and spoilers of a player's own; in the same form as partslist.py's (which takes these in with its own). Their shapes are made by the game itself
(com.reiko.cars.bodykit.KitShapes), and so is all that they weigh and do (KitSums).
"""

PARTS = {
    "grille_handmade": ("Handmade Grille", 3, "3 iron", dict(cool=.03), "Drawn up, cut and riveted by hand at a Body Kit Bench. It's the first thing anybody sees."),
    "bumper_front_handmade": ("Handmade Front Bumper", 9, "4 iron", dict(armor=.05), "Drawn up, cut and riveted by hand at a Body Kit Bench. Somebody decided on every hole in it."),
    "bumper_rear_handmade": ("Handmade Rear Bumper", 9, "4 iron", dict(armor=.04), "Drawn up, cut and riveted by hand at a Body Kit Bench. It's what everybody else gets to look at."),
    "spoiler_handmade": ("Handmade Spoiler", 5, "2 iron", dict(press=.035), "Drawn up, cut and riveted by hand at a Body Kit Bench. How much good it does is up to whoever drew it."),
}
