"""Every part of a custom tractor, combine or farm implement: its id, what it's made for (custom.py's variants) and what makes it."""
import farm_bodies as B
import farm_cabs as C
import farm_front as F
import farm_tools as T
import farm_wheels as W

EVERY = {  # made for every tractor's frame, and the combine's
    "farm_frame": B.tractor_frame, "farm_steer_drag": lambda m, t: B.steer(m, t), "farm_steer_ram": lambda m, t: B.steer(m, t, True), "farm_drive_two": lambda m, t: B.drive(m, t), "farm_drive_four": lambda m, t: B.drive(m, t, True),
    "farm_tank_dash": B.tank_dash, "farm_tank_saddle": B.tank_saddle, "farm_tank_barrel": B.tank_barrel,
    "farm_exhaust_stack": B.exhaust_stack, "farm_exhaust_can": B.exhaust_can, "farm_exhaust_chrome": B.exhaust_chrome, "farm_exhaust_pulling": B.exhaust_pulling, "farm_exhaust_low": B.exhaust_low,
    "farm_hood_vintage": C.hood_vintage, "farm_hood_square": C.hood_square, "farm_hood_modern": C.hood_modern, "farm_hood_louvered": C.hood_louvered,
    "farm_sides_panels": C.sides_panels, "farm_sides_screen": C.sides_screen, "farm_lamps_round": C.lamps_round, "farm_lamps_grille": C.lamps_grille, "farm_lamps_led": C.lamps_led,
    "farm_roof_canopy": C.roof_canopy, "farm_roof_umbrella": C.roof_umbrella, "farm_roof_rollbar": C.roof_rollbar, "farm_roof_cab": C.roof_cab, "farm_roof_cab_round": C.roof_cab_round,
    "farm_glass_cab": C.glass_cab, "farm_glass_screen": C.glass_screen, "farm_door_glass": C.door_glass, "farm_door_half": C.door_half,
    "farm_seat_pan": C.seat_pan, "farm_seat_spring": C.seat_spring, "farm_seat_air": C.seat_air, "farm_dash_vintage": C.dash_vintage, "farm_dash_modern": C.dash_modern,
    "farm_mirrors_round": C.mirrors_round, "farm_mirrors_long": C.mirrors_long, "farm_tail_lamps": C.tail_lamps, "farm_tail_triangle": C.tail_triangle,
    "farm_beacon": C.beacon, "farm_worklights": C.worklights, "farm_guidance": C.guidance,
}
FIELD = {  # for tractors
    "farm_axle_wide": B.axle_wide, "farm_axle_drive": B.axle_drive, "farm_axle_sprung": B.axle_sprung,
    "farm_final_plain": lambda m, t: B.final_plain(m, t), "farm_final_portal": B.final_portal, "farm_final_planetary": lambda m, t: B.final_plain(m, t, 2.0, planets=1),
    "farm_nose_vintage": C.nose_vintage, "farm_nose_square": C.nose_square, "farm_nose_modern": C.nose_modern, "farm_nose_open": C.nose_open,
    "farm_fenders_shell": C.fenders_shell, "farm_fenders_flat": C.fenders_flat, "farm_fenders_full": C.fenders_full,
    "farm_weights_suitcase": C.weights_suitcase, "farm_weights_block": C.weights_block, "farm_bumper_bull": C.bumper_bull,
    "farm_hitch_drawbar": F.hitch_drawbar, "farm_hitch_three_point": F.hitch_three_point, "farm_hitch_quick": F.hitch_quick,
    "farm_blade": F.blade, "farm_blower": F.blower, "farm_loader": F.loader,
    "farm_deck_side": F.deck_side, "farm_deck_stripe": F.deck_stripe, "farm_deck_mulch": F.deck_mulch, "farm_bagger_twin": F.bagger_twin, "farm_bagger_hopper": F.bagger_hopper,
}
COMBINE = {
    "farm_axle_combine": B.axle_combine, "farm_final_combine": B.final_combine, "farm_header_grain": F.header_grain, "farm_header_corn": F.header_corn, "farm_header_vine": F.header_vine,
    "farm_thresher_drum": C.thresher_drum, "farm_thresher_rotor": C.thresher_rotor, "farm_bin_standard": C.bin_standard, "farm_bin_tall": C.bin_tall,
    "farm_auger_short": C.auger_short, "farm_auger_long": C.auger_long, "farm_straw_chute": C.straw_chute, "farm_straw_chopper": C.straw_chopper,
}
TIGHT = {"farm_axle_tight": B.axle_tight}
ONE = {
    "farm_gearbox_crash": B.gearbox_crash, "farm_gearbox_powershift": B.gearbox_powershift, "farm_gearbox_hydro": B.gearbox_hydro, "farm_diff_open": B.diff_open, "farm_diff_lock": B.diff_lock,
    "farm_brake_band": B.brake_band, "farm_brake_wet": B.brake_wet, "farm_engine_twin": W.engine_twin, "farm_engine_popper": W.engine_popper,
}
WHEELS = {
    "farm_rim_spoke": W.rim_spoke, "farm_rim_disc": W.rim_disc, "farm_rim_cast": W.rim_cast, "farm_rim_dual": W.rim_dual,
    "farm_tire_lug": W.tire_lug, "farm_tire_rib": W.tire_rib, "farm_tire_turf": W.tire_turf, "farm_tire_deep": W.tire_deep, "farm_tire_wide": W.tire_wide, "farm_tire_steel": W.tire_steel,
}
IMPLEMENT = {"farm_imp_frame": T.imp_frame, "farm_imp_lights": T.imp_lights}
CARRIED = {"farm_imp_links": T.imp_coupler_links, "farm_tool_post": T.post_driver}
ROLLING = {"farm_imp_clevis": T.imp_coupler_clevis, "farm_imp_shaft": T.imp_coupler_shaft, "farm_imp_jack": T.imp_jack, "farm_imp_axle": T.imp_axle}
DRAWN = {"farm_imp_wings": T.imp_wings}
CHASSIS = {"farm_tool_baler_square": T.baler_square, "farm_tool_baler_round": T.baler_round, "farm_tool_spreader": T.spreader, "farm_tool_sprayer": T.sprayer, "farm_tool_wagon": T.bale_wagon}
BARS = {"farm_roller_cage": T.roller_cage, "farm_roller_chain": T.roller_chain}
HOPPERS = {"farm_hopper_box": T.seed_box, "farm_hopper_tubs": T.seed_tubs}

PARTS = {}
for kind, book in (("tractor", EVERY), ("field_tractor", FIELD), ("combine", COMBINE), ("tight_tractor", TIGHT), ("one", ONE), ("farm_wheel", WHEELS), ("implement", IMPLEMENT), ("carried", CARRIED),
                   ("rolling", ROLLING), ("drawn", DRAWN), ("chassis", CHASSIS), ("bars", BARS | HOPPERS), ("tools", T.TOOLS)):
    PARTS |= {k: (kind, v) for k, v in book.items()}


def variants(kind):
    import farm_dims as D
    return {"tractor": D.TRACTORS, "field_tractor": D.FIELD, "combine": D.COMBINE, "tight_tractor": D.TIGHT, "farm_wheel": D.WHEELS, "implement": D.IMPLEMENTS,
            "carried": {k: t for k, t in D.IMPLEMENTS.items() if t.kind == "carried"}, "rolling": {k: t for k, t in D.IMPLEMENTS.items() if t.kind != "carried"}, "drawn": D.DRAWN, "chassis": D.CHASSIS,
            "bars": D.BARS, "tools": D.BARS | {"wing": T.Wing}}.get(kind)
