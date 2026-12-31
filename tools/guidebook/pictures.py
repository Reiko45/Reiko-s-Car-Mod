"""Crops the showcase screenshots into the Car Manual's pictures: python3 tools/guidebook/pictures.py

The screenshots come from the showcases (./gradlew runClient -Pshowcase=guide, and the others) in run/screenshots/.

Each picture is a 256x256 texture with the picture in its top-left 200x200, as Patchouli's image pages draw it.
"""
from PIL import Image, ImageStat
import os, sys

REPO = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SHOTS = f'{REPO}/run/screenshots'
OUT = f'{REPO}/src/main/resources/assets/reikocars/textures/gui/guide'

# picture: (screenshot, crop box x0, y0, x1, y1) on the 854x480 screenshot; or several boxes of a size, to go one above another
CROPS = {
    'bus_route': ('338_bus_villagers_aboard', 188, 20, 568, 400),
    'bus_shelter': ('331_bus_shelter', 200, 40, 600, 440),
    'camp': ('344_camper_camp', 232, 50, 592, 410),
    'camp_night': ('354_camper_camp_night', 268, 30, 568, 330),
    'camper_screen': ('352_camper_screen', 254, 30, 600, 376),
    'car_wash': ('279_washing_2', 100, 20, 540, 460),
    'dashboard': ('rig_semi_moving', 640, 270, 854, 480),  # -Pshowcase=rig3p
    'dmv': ('230_dmv_and_route', 260, 80, 620, 440),
    'finance': ('205_sale_finance', 236, 40, 616, 420),
    'gps_driving': ('315_gps_driving', 230, 0, 650, 420),
    'gps_places': ('310_gps_places', 140, 0, 706, 480),
    'hose': ('189_hose_spray', 180, 40, 600, 460),
    'impound': ('202_impound_lot', 206, 40, 646, 480),
    'ladder': ('186_ladder_hero', 180, 20, 620, 460),
    'livery': ('255_race_number_side', 278, 75, 578, 375),
    'livestock': ('345_livestock_trailer', 230, 10, 650, 430),
    'livestock_ramp': ('346_livestock_ramp', 260, 20, 660, 420),
    'racing': ('264_racing', 200, 0, 590, 390),
    'rain': ('295_tire_spray', 295, 100, 655, 460),
    'rentals': ('200_rental_lot', 330, 0, 810, 480),
    'snow_on_cars': ('296_snow_on_cars', 80, 15, 430, 365),
    'tune_tab': ('251_tune_tab', 238, 0, 612, 374),
    'wash_bay': ('282_bay_spraying', 240, 40, 620, 420),
    'welcome': ('g_welcome', 200, 100, 560, 460),
    'workbench': ('g_workbench', 185, 0, 665, 480),
    'pump': ('g_pump', 136, 0, 616, 480),
    'radio': ('g_radio', 130, 0, 610, 480),
    'roads': ('g_roads', 266, 65, 566, 365),
    'semi': ('g_semi', 310, 130, 630, 450),
    'pickup_camper': ('g_pickup_camper', 176, 60, 596, 480),
    'garage_opening': ('351_sectional_opening', 237, 30, 617, 410),
    'garage_inside': ('353_sectional_inside', 217, 20, 637, 440),
    'shutter': ('354_shutter_opening', 212, 20, 612, 420),
    'opens_for_car': ('359_opens_for_the_car', 207, 0, 647, 440),
    'parking_screen': ('362_parking_screen', 204, 66, 648, 412),
    'garage_evening': ('365_garage_evening', 230, 40, 830, 440),
    'garage_shut': ('357_sectional_painted', 227, 15, 627, 415),
    'crash_head_on': ('372_damage_head_on', 295, 165, 555, 425),
    'crash_side': ('373_damage_side', 335, 170, 625, 460),
    'crash_night': ('377_damage_night', 245, 95, 525, 375),
    'paving': ('383_paving', 120, 60, 560, 480),
    'paver_screen': ('382_paver_screen', 440, 70, 762, 410),
    'paver_bridge': ('393_bridge_railings', 150, 0, 630, 480),
    'paver_crossing': ('390_road_diagonal', 140, 0, 760, 480),
    'paver_bend': ('394_road_bend', 230, 50, 640, 460),
    'excavator': ('403_excavator_tipping', 270, 80, 600, 410),  # -Pshowcase=machines
    'excavator_seat': ('417_excavator_seat', 440, 66, 854, 480),
    'bulldozer': ('406_bulldozer_out', 190, 110, 510, 430),
    'bulldozer_ditch': ('407_bulldozer_ditch', 60, 90, 440, 470),
    'loader_scooping': ('409_loader_scooping', 210, 90, 600, 480),
    'wheel_loader': ('412_loader_tipping', 250, 130, 560, 440),
    'crane': ('414_crane_car', 290, 40, 620, 370),
    'crane_seat': ('419_crane_seat', 250, 20, 610, 380),
    'custom_stages': ('custom_stage_2', 210, 100, 590, 480),  # -Pshowcase=custom, and build and partsbench, all with -Pclean
    'custom_lineup': ('custom_lineup', 60, 110, 710, 370),
    'custom_styles': ('styles_lineup', 225, 60, 795, 440),  # -Pshowcase=styles:lineup,flames
    'custom_flames': ('styles_flames_3', 326, 190, 616, 480),
    'custom_ghost': ('build_01_engine_ghost', 310, 70, 770, 330),
    'custom_bolts': ('build_03_tightening', 310, 70, 770, 330),
    'custom_paint': ('build_12_painted_door', 190, 60, 745, 395),
    'bike_stages': ('bikes_stages', 148, 145, 400, 290, 602, 143, 854, 288),  # -Pshowcase=custombikes, and custombikes:liveries, with -Pclean
    'bike_ghost': ('bikes_hand_1ghost', 250, 105, 750, 425),
    'bike_wheelie': ('bikes_ride_superbike_2launch2', 300, 180, 560, 410),
    'bike_mixes': ('bikes_clown_1front', 240, 0, 700, 380),
    'bike_livery': ('bikes_livery_chopper_frame_1front', 140, 0, 560, 380),
    'bike_wrecks': ('bikes_wrecks', 33, 100, 423, 310, 423, 100, 813, 310),
    'toys_sand': ('toys_hero_4dune_5', 170, 0, 530, 300),  # -Pshowcase=toys:hero
    'toys_quads': ('toys_hero_1sand', 165, 90, 785, 340),
    'toys_karts': ('toys_hero_2karts', 150, 65, 650, 360),
    'toys_snow': ('toys_hero_5snow_4', 200, 80, 660, 360),
    'toys_lake': ('toys_hero_6lake_3', 290, 110, 710, 370),
    'trailer_stages': ('trailer_stages', 180, 130, 720, 400),  # -Pshowcase=trailers:horses,stages,loaded, and addons, with -Pclean
    'trailer_load': ('trailer_loaded_car', 250, 110, 650, 414),
    'trailer_animals': ('trailer_loaded_horses', 280, 110, 620, 370),
    'addon_winch': ('addon_winch_5', 180, 60, 854, 420),
    'addon_plow': ('addon_plow_1', 0, 30, 640, 460),
    'addon_v_plow': ('addon_plow_v_1front', 160, 80, 700, 460),
    'addon_wrecker': ('addon_tow_2_1', 60, 100, 620, 440),
    'addon_lights': ('addon_crane_3night', 200, 60, 640, 440),
    'wild_crush': ('wild_crush_1side17', 30, 140, 700, 480),  # -Pshowcase=wild, with -Pclean
    'wild_flat': ('wild_crush_3after', 290, 150, 590, 350),
    'wild_tank': ('wild_tank_1front', 250, 40, 560, 360),
    'wild_snow_cat': ('wild_snow_cat_5drive05', 270, 130, 650, 400),
    'wild_swim': ('wild_amphibian_7swim6', 280, 150, 700, 390),
    'wild_paddle': ('wild_paddle_wagon_9still', 270, 80, 580, 290),
    'wild_jet': ('wild_jet_4behind', 365, 172, 600, 407),
    'wild_jets': ('wild_jet_7turbofan', 270, 130, 560, 330),
    'rigs_three': ('rigs_10_rigs', 190, 60, 750, 360),  # -Pshowcase=rigs:hero,bunks with -Pclean
    'rigs_buses': ('rigs_11_buses', 110, 60, 690, 370),
    'rigs_bunk': ('rigs_12_sleeper_flat_cab', 60, 30, 800, 455),
    'campers_camp': ('campers_12_camp', 45, 90, 475, 330, 424, 150, 854, 390),  # -Pshowcase=campers:hero,screens,looks
    'campers_inside': ('campers_13_inside', 160, 0, 760, 480),
    'campers_screen': ('campers_04_home', 118, 14, 736, 466),
    'food_truck': ('campers_11_taco_truck', 130, 30, 600, 440),
    'food_truck_coffee': ('campers_02_coffee_van_near', 180, 0, 800, 480),
    'food_truck_prices': ('campers_04_prices', 184, 14, 668, 466),
    'trip_camp': ('expedition_09_camp', 0, 120, 440, 340, 414, 120, 854, 340),  # -Pshowcase=expedition:near,banks,hero, with -Pclean
    'trip_tent': ('expedition_09_desert_rig', 250, 60, 660, 440),
    'trip_drawer': ('expedition_04_drawers_chef', 60, 30, 700, 450),
    'trip_river': ('expedition_06_deep', 250, 110, 650, 480),
    'trip_cans': ('expedition_04_cans_four_desert_rig', 50, 80, 440, 440),
    'weld_grinder': ('weld_work_angle_grinder_3right', 250, 40, 800, 420),  # -Pshowcase=welding:work,shapes,lineup, one at a time
    'weld_heat': ('weld_work_welder_5own', 200, 150, 675, 335),
    'weld_chopped': ('weld_chop_rod_1front', 195, 110, 605, 420),
    'weld_long': ('weld_long_micro_1front', 205, 150, 575, 380),
    'weld_mixed': ('weld_lineup_3mix', 280, 95, 670, 355),
    'crash_cracks': ('crash_09_cracks', 247, 60, 607, 420),  # -Pshowcase=crashes:guide
    'crash_belts': ('crash_09_belts_three', 120, 0, 600, 480),
    'crash_airbag': ('crash_09_airbag', 60, 0, 540, 480),
    'sheet_bench': ('sheets_05_hood', 14, 8, 838, 472),  # -Pshowcase=sheets:bench
    'sheet_cars': ('sheets_02_front_3', 150, 40, 570, 460),  # -Pshowcase=sheets:shapes
    'sheet_doors': ('sheets_09_second_skin_back', 285, 105, 665, 445),  # -Pshowcase=sheets:hero
    'body_dents': ('body_crashed_side', 120, 40, 640, 410),  # -Pshowcase=bodyshop:stages, tools and outside, one at a time
    'body_gauge': ('body_tool_2swing', 192, 150, 460, 350),
    'body_filler': ('body_at_work_side', 80, 40, 640, 420),
    'body_bad': ('body_badly_done_front', 300, 210, 540, 360),
    'service_hood': ('service_work_03_plug', 230, 0, 660, 430),  # -Pshowcase=service:work, scan and drive, one at a time
    'service_probe': ('service_work_08_bad', 260, 20, 770, 420),
    'service_oil': ('service_work_12_draining', 290, 130, 550, 390),
    'service_codes': ('service_scan_codes', 140, 30, 714, 454),
    'service_light': ('service_drive_1seat_blink', 634, 260, 854, 480),
    'junkyard': ('junkyard_6side', 270, 70, 640, 400),  # -Pshowcase=junkyard, and wrecks
    'junkyard_barn': ('old_barn_2inside', 235, 20, 635, 400),
    'junkyard_brush': ('wrecks_brush_1', 230, 70, 740, 420),
    'custom_nitrous': ('build_14_nitrous', 370, 130, 854, 480),
    'custom_livery': ('trade_03_livery_flames', 238, 0, 612, 374),  # -Pshowcase=trade
    'first_build': ('plan_step_fit', 0, 0, 550, 290),  # -Pshowcase=plan:steps
    'planner': ('plan_hero_boost', 256, 52, 834, 318),  # -Pshowcase=plan:hero
    'blueprint': ('trade_11_parts', 122, 32, 730, 448),
    'paint_booth': ('booth_spraying_1', 235, 95, 645, 395),  # -Pshowcase=paint:booth, and paint:lineup
    'paint_screen': ('booth_screen_shift', 90, 26, 764, 454),
    'paint_finishes': ('paint_lineup', 130, 130, 700, 420),
    'custom_worth': ('trade_04_trade_in', 430, 28, 854, 450),
    'parts_bench': ('bench_02_frames', 106, 8, 748, 472),
    'shifting': ('gearbox_midsize_frame_clutch_redline', 554, 200, 854, 480),  # -Pshowcase=gearbox, and suspension
    'drift': ('drift_drive_160', 242, 82, 594, 434),  # -Pshowcase=drift
    'doughnuts': ('drift_doughnuts_90', 140, 100, 640, 434),
    'mud_stuck': ('offroad_stuck_69', 215, 94, 635, 434),  # -Pshowcase=offroad
    'mud_out': ('offroad_mud_160', 255, 104, 625, 434),
    'rocks': ('offroad_rocks_110', 262, 104, 632, 434),
    'crawler': ('offroad_climb_125', 215, 120, 585, 434),
    'winter_drive': ('weather_winter_drive', 270, 100, 640, 432),  # -Pshowcase=weather, with -Pclean
    'chains': ('weather_chains_pickup_frame', 290, 60, 620, 330),
    'window_fog': ('weather_fog_heater', 200, 10, 660, 470),
    'window_frost': ('weather_frost_near', 250, 110, 620, 470),
    'window_mud': ('weather_mud_washed', 200, 10, 660, 470),
    'desert_boiling': ('weather_desert_boiling', 215, 125, 595, 420),
    'climate_parts': ('weather_unit_cruiser_frame_climate_auto', 340, 160, 660, 480),
    'hydraulics_lean': ('suspension_03_limo_frame', 270, 95, 540, 365),
    'rods_bucket': ('close_t_bucket_1side', 290, 90, 800, 470),  # -Pshowcase=hotrods
    'rods_low': ('rods_02_front_6', 215, 130, 560, 400),
    'stripe_pull': ('stripes_02_pulling', 0, 60, 540, 460),
    'stripe_box': ('stripes_04_box', 185, 46, 670, 432),
    'hop_stick': ('hop_01_3', 240, 0, 600, 360),
    'hydraulics_hop': ('suspension_05_hop_3', 385, 110, 605, 330),
    'sound_glass': ('sound_13_glass', 210, 0, 610, 400),  # -Pshowcase=sound:close,screens
    'sound_wall': ('sound_12_wall', 265, 90, 615, 440),
    'sound_radio': ('sound_09_radio', 250, 10, 602, 362),
    'exhaust_side_pipes': ('sound_18_side_pipes', 130, 80, 530, 480),
    'exhaust_zoomies': ('sound_16_zoomies', 340, 60, 660, 380),
    'engine_build': ('engine_03_crank_loose', 340, 100, 780, 338),  # -Pshowcase=engines, and dyno
    'gearbox_stages': ('gears_06_stages', 215, 165, 495, 305, 520, 210, 800, 350),  # -Pshowcase=gears:stands,cutter,laptop
    'axle_build': ('gears_06_stand_2', 310, 160, 550, 400),
    'gear_cutting': ('gears_02_pair', 177, 40, 677, 440),
    'turbo_stages': ('turbo_01_stages', 105, 165, 475, 350, 484, 185, 854, 370),  # -Pshowcase=turbo:stands,bench,cars,dyno
    'turbo_cutting': ('turbo_04_cut', 148, 30, 704, 450),
    'turbo_balance': ('turbo_04_balance', 148, 30, 704, 450),
    'turbo_hood': ('turbo_05_car_1_hood', 315, 80, 575, 340),
    'turbo_dyno': ('turbo_08_dyno', 98, 0, 518, 420),
    'blower_stages': ('blower_01_stages', 50, 165, 450, 315, 452, 185, 852, 335),
    'blower_fit': ('blower_05_even', 128, 14, 724, 466),  # -Pshowcase=blower:stands,bench,cars,dyno
    'blower_pulley': ('blower_04_crankpulley_steel', 128, 14, 724, 466),
    'blower_front': ('blower_06_car_1_front', 320, 20, 700, 340),
    'blower_dyno': ('blower_09_dyno', 90, 0, 510, 420),
    'cooling_stages': ('cool_01_stages', 100, 150, 480, 340, 470, 170, 850, 360),  # -Pshowcase=cooling:stands,bench,cars,drive
    'cooling_hood': ('cool_07_3_left', 340, 0, 820, 480),
    'cooling_core': ('cool_04_core', 121, 0, 731, 480),
    'cooling_solder': ('cool_04_solder', 121, 0, 731, 480),
    'cooling_panel': ('cool_10_panel_hot', 320, 5, 790, 475),
    'cooling_steam': ('cool_11_steam', 134, 0, 614, 480),
    'fuel_stages': ('fuel_01_stages', 92, 155, 462, 340, 484, 170, 854, 355),  # -Pshowcase=fuel:stands,bench,jets,cars,dyno
    'fuel_hood': ('fuel_06_car_1_hood', 350, 50, 610, 310),
    'fuel_boring': ('fuel_04_throats', 121, 20, 731, 460),
    'fuel_matching': ('fuel_04_injectors_2', 121, 20, 731, 460),
    'fuel_welding': ('fuel_04_welding', 121, 0, 731, 480),
    'fuel_jets': ('fuel_05_jets', 125, 20, 727, 458),
    'fuel_dyno': ('fuel_10_dyno_before', 91, 0, 511, 420),
    'nitrous_bottles': ('nitrous_02_bottles', 130, 190, 450, 350, 458, 205, 778, 365),  # -Pshowcase=nitrous:stands,bench,kit,purge,dyno
    'nitrous_stages': ('nitrous_02_stages', 46, 180, 406, 360, 446, 180, 806, 360),
    'nitrous_roll': ('nitrous_04_roll', 121, 0, 731, 480),
    'nitrous_pump': ('nitrous_04_pumping', 121, 0, 731, 480),
    'nitrous_purge': ('nitrous_08_purge_lit', 230, 0, 590, 360),
    'nitrous_kit': ('nitrous_05_kit', 100, 22, 752, 458),
    'nitrous_dyno': ('nitrous_11_dyno_clear', 91, 0, 511, 420),
    'tuning_wires': ('gears_03_wires', 85, 18, 769, 460),
    'tuning_spark': ('gears_04_spark', 85, 18, 769, 460),
    'engine_stages': ('engine_09_stages', 8, 190, 282, 300, 293, 190, 567, 300, 580, 190, 854, 300),
    'moving_doors': ('moving_12_three', 100, 170, 480, 370, 474, 170, 854, 370),  # -Pshowcase=moving:poses,keys, and badges:screen,hero
    'moving_top': ('moving_13_top_13', 285, 120, 665, 470),
    'moving_wink': ('moving_19_wink_3', 300, 170, 600, 410),
    'wiring_screen': ('wiring_30_screen', 315, 5, 840, 345),  # -Pshowcase=wiring:guide,camera
    'wiring_panel': ('wiring_31_panel', 390, 150, 720, 480),
    'wiring_smoke': ('wiring_32_smoke', 210, 120, 850, 420),
    'wiring_lights': ('wiring_33_lights', 60, 120, 660, 390),
    'wiring_camera': ('wiring_06_camera_1_c', 12, 53, 324, 237),
    'security_fob': ('security_01_fob', 160, 30, 694, 440),  # -Pshowcase=dash:guide,big
    'security_lock': ('security_02_lock', 192, 76, 660, 420),
    'security_wires': ('security_03_wires', 92, 50, 472, 430),
    'dash_cabin': ('dash_20_cabin', 150, 90, 700, 480),
    'dash_map': ('dash_20_map', 82, 14, 772, 434),
    'dash_phone': ('dash_02_big_talk', 82, 14, 772, 434),
    'dash_cam': ('dash_05_cam_playing', 82, 14, 772, 434),
    'assist_cruise': ('assist_01_set', 300, 0, 854, 480),  # -Pshowcase=assist:road,lot,summon -PwindowSize=854x480
    'assist_page': ('assist_01_page', 82, 14, 772, 434),
    'assist_space': ('assist_02_looking', 270, 60, 650, 440),
    'assist_fob': ('assist_04_key_sent', 160, 30, 694, 440),
    'assist_summon': ('assist_04_there', 200, 40, 660, 440),
    'electric_pack': ('electric_02_pack_1', 195, 90, 575, 470),  # -Pshowcase=electric:packs,motors,screen and electric:charger,gauges
    'electric_motor': ('electric_04_motor_1', 150, 130, 530, 400),
    'electric_charger': ('electric_05_cable_home', 185, 55, 725, 405),
    'electric_screen': ('electric_06_screen', 222, 68, 626, 408),
    'electric_gauges': ('electric_07_plug_in_wagon_go', 634, 312, 854, 478),
    'interior_covers': ('interior_pose_2_front_0', 142, 20, 602, 480),  # -Pshowcase=interior:poses,machine,gauges
    'interior_sewing': ('interior_machine_3_changed', 91, 0, 763, 480),
    'interior_gauges': ('interior_gauges_b', 330, 180, 680, 480),
    'badge_screen': ('badges_04_viper', 90, 0, 766, 480),
    'badge_car': ('badges_12_hero_1', 240, 10, 640, 290),
    'wrap_screen': ('wraps_61_designer', 82, 0, 854, 480),  # -Pshowcase=wraps:hero
    'wrap_cars': ('wraps_60_hero', 498, 150, 788, 315, 252, 130, 542, 295),
    'duty_lights': ('duty_10_nine_night_1', 70, 125, 500, 415),  # -Pshowcase=emergency
    'duty_radar': ('duty_08_radar_3', 0, 125, 615, 385),
    'duty_gun': ('duty_10_fire_1', 90, 60, 790, 430),
    'duty_stretcher': ('duty_05_patient_1_side', 290, 90, 690, 430),
    'duty_cell': ('duty_05_patient_3_side', 290, 90, 690, 430),
    'duty_wheel_lift': ('duty_07_wrecker_0', 155, 110, 655, 410),
    'duty_rollback': ('duty_07_rollback_1', 170, 60, 700, 390),
    'car_lift': ('lift_05_under', 250, 10, 760, 480),  # -Pshowcase=workshop
    'storage_lift': ('lift_08_stack', 187, 0, 667, 480),  # -Pshowcase=collection:lift,rack,book,list,hero
    'storage_controls': ('lift_04_controls', 270, 130, 620, 480),
    'logbook': ('book_01_history', 108, 20, 746, 460),
    'collection': ('list_01_all', 108, 20, 746, 460),
    'key_rack': ('rack_01_keys', 300, 105, 570, 375),
    'engine_hoist': ('hoist_03_out', 340, 115, 620, 335),
    'restomod_mixes': ('hands_07_stacks', 310, 90, 610, 340),
    'restomod_hood': ('hands_01_hood', 255, 95, 660, 350),
    'restomod_engine': ('restomod_02_v8_sedan', 300, 80, 560, 380),
    'restomod_wheel': ('hands_05_tire', 230, 90, 750, 350),
    'machine_shop': ('shop_09_turning', 225, 115, 605, 415),  # -Pshowcase=machineshop
    'machine_size': ('shop_lathe_skirts', 300, 118, 740, 345),
    'machine_line': ('shop_mill_reliefs', 120, 122, 500, 342),
    'machine_signed': ('shop_07_part', 330, 243, 812, 480),
    'own_frame_draw': ('frames_03_tubes_3d', 70, 72, 570, 388),  # -Pshowcase=frames:screens,weld,hero -PwindowSize=854x480
    'own_frame_test': ('frames_03_twist', 70, 72, 570, 388),
    'own_frame_weld': ('frames_08_welded', 200, 110, 640, 370),
    'own_rig_draw': ('ownrigs_3_lines_side', 70, 45, 520, 388),  # -Pshowcase=ownrigs:screens,hero -PwindowSize=854x480
    'own_rig_lines': ('ownrigs_3_lines_top', 70, 45, 520, 388),
    'own_rig_test': ('ownrigs_3_twist', 70, 45, 520, 388),
    'own_rigs': ('ownrigs_4_hero', 100, 60, 754, 440),
    'own_trailer_draw': ('owntrailers_01_screen', 70, 48, 570, 348),  # -Pshowcase=owntrailers:hero,weld,screens -PwindowSize=854x480
    'own_trailer_top': ('owntrailers_04_screen', 70, 48, 570, 348),
    'own_trailer_test': ('owntrailers_05_screen', 70, 48, 570, 348),
    'own_trailer_weld': ('owntrailers_22_aimed', 180, 20, 560, 320),
    'own_trailers': ('owntrailers_40_hero', 100, 30, 754, 460),
    'own_frame_cars': ('frames_12_tall_order', 180, 92, 690, 402),
    'own_rim': ('wheels_foundry_3mesh', 95, 48, 375, 292),  # -Pshowcase=wheels:foundry,press,mount,balance,cars -PwindowSize=854x480
    'pour_rim': ('wheels_foundry_5pouring', 115, 52, 450, 352),
    'own_tire': ('wheels_press_3paws', 98, 50, 492, 345),
    'cure_tire': ('wheels_press_4curing', 115, 60, 460, 350),
    'tire_machine': ('wheels_mount_7air_good', 186, 25, 566, 405),
    'wheel_balancer': ('wheels_balance_5top', 262, 125, 562, 425),
    'own_wheels': ('wheels_car_sport_frame_close', 190, 10, 620, 360),
    'setup_springs': ('setup_close_suspension_arms', 230, 120, 510, 400),  # -Pshowcase=setup and setup:signs -PwindowSize=854x480
    'setup_lean': ('setup_lean_springs_soft', 270, 60, 590, 380),
    'alignment_rack': ('setup_rack', 280, 60, 854, 480),
    'alignment_screen': ('setup_screen_canyon', 90, 0, 764, 480),
    'camber': ('setup_signs_front', 257, 110, 597, 440),
    'tire_pyrometer': ('setup_pyrometer', 374, 0, 854, 388),
    'buffing': ('buff_fine', 160, 53, 694, 397),  # -Pshowcase=plating:cars,buff,tank,engrave -PwindowSize=854x480
    'plating_bath': ('tank_copper', 101, 53, 752, 397),
    'engraving': ('engrave_cut', 101, 62, 540, 370),
    'plated_car': ('plated_cruiser_frame_close', 228, 80, 684, 430),
    'polishing': ('care_hands_polish', 210, 40, 700, 345),  # -Pshowcase=care:film,beads,hands -PwindowSize=854x480
    'wax_haze': ('care_film_1', 230, 100, 560, 390),
    'water_beads': ('care_beads_close', 250, 80, 600, 430),
    'own_lights': ('glass_hero_burners', 262, 75, 562, 375),  # -Pshowcase=glass:hero,lampbench,glassbench,hands
    'lamp_bench': ('glass_lampbench_2lamps', 64, 48, 436, 302),
    'foundry_screen': ('casting_screen_1', 48, 20, 804, 460),  # -Pshowcase=casting:screens,make,stands,cars -PwindowSize=854x480
    'foundry_pour': ('casting_make_3', 60, 52, 792, 400),
    'foundry_bore': ('casting_make_5', 60, 52, 792, 400),
    'cast_v16': ('casting_engine_sweet_sixteen', 190, 90, 640, 400),
    'bike_engine_stand': ('casting_stand_4', 250, 40, 620, 410),
    'winding_screen': ('hand_screen_winding_bench_2', 48, 20, 804, 460),  # -Pshowcase=hand:screens,wind,cells,stands,bikes -PwindowSize=854x480
    'winding_wind': ('hand_wind_2', 60, 52, 792, 400),
    'winding_motor': ('hand_stand_2', 180, 110, 550, 480),
    'cell_screen': ('hand_screen_cell_bench_1', 48, 20, 804, 460),
    'cell_roll': ('hand_cells_1', 60, 52, 792, 400),
    'cell_weld': ('hand_cells_3', 60, 52, 792, 400),
    'bike_battery': ('hand_near_current_affair', 300, 0, 780, 480),
    'bike_volts': ('hand_car_no_smoking', 250, 20, 680, 400),
    'own_headers': ('headers_screen_2', 60, 52, 452, 294),  # -Pshowcase=headers:screens,make,wall,cars -PwindowSize=854x480
    'header_bench': ('headers_make_3', 60, 52, 792, 400),
    'header_shapes': ('headers_six', 144, 70, 710, 410),
    'headers_on': ('headers_bare_snake_charmer_2', 200, 120, 620, 430),
    'own_muffler': ('mufflers_inside_drone_killer', 60, 52, 452, 294),  # -Pshowcase=mufflers:screens,make,wall -PwindowSize=854x480
    'muffler_making': ('mufflers_make_2', 60, 52, 792, 400),
    'muffler_shapes': ('mufflers_nine', 160, 70, 700, 430),
    'muffler_curve': ('mufflers_curve', 460, 297, 792, 371),
    'own_brakes': ('brakes_wall', 205, 68, 660, 270),  # -Pshowcase=brakes:wall,make,glow,drive -PwindowSize=854x480
    'brake_bench': ('brakes_make_1', 64, 48, 436, 302),
    'dash_bench': ('ownboard_screen_5try', 40, 0, 440, 400),  # -Pshowcase=ownboard:screen,make,seats -PwindowSize=854x480
    'own_key_fob': ('ownkeys_screen_1fob', 30, 6, 480, 436),  # -Pshowcase=ownkeys:screen,make,valet,ignition -PwindowSize=854x480
    'own_key_cut': ('ownkeys_make_1cutting', 100, 34, 560, 422),
    'own_key_ignition': ('ownkeys_ignition_sweetheart', 95, 5, 565, 445),
    'valet_limits': ('ownkeys_screen_3limits', 300, 0, 830, 480),
    'valet_list': ('ownkeys_valet_list', 90, 54, 764, 426),
    'dash_wires': ('ownboard_make_2wire', 300, 20, 700, 420),
    'dash_seat': ('ownboard_seat_after_dark', 310, 70, 720, 480),
    'own_grips': ('grips_screen_wheel_shape', 40, 38, 440, 322),  # -Pshowcase=grips:screens,make,seats -PwindowSize=854x480
    'grip_wrap': ('grips_make_wheel_3wrap', 290, 60, 806, 424),
    'grip_seat': ('grips_seat_white_knuckles', 200, 60, 760, 480),
    'own_seats': ('seats_screen_shape', 40, 38, 440, 322),  # -Pshowcase=seats:screens,make,cars -PwindowSize=854x480
    'seat_weld': ('seats_make_welded_1weld', 60, 68, 660, 350),
    'seat_cover': ('seats_make_welded_5cover', 270, 84, 806, 346),
    'seat_love': ('seats_in_love_seat', 90, 0, 730, 480),
    'own_cages': ('cages_screen_near', 40, 38, 440, 322),  # -Pshowcase=cages:screens,make,cars -PwindowSize=854x480
    'cage_rally': ('cages_screen_side', 40, 38, 440, 322),
    'cage_bend': ('cages_make_2pump', 100, 90, 480, 410),
    'cage_weld': ('cages_make_5weld', 180, 70, 610, 390),
    'cage_gilded': ('cages_in_gilded_cage', 190, 100, 790, 480),
    'own_box': ('box_screen_box', 40, 38, 444, 324),  # -Pshowcase=speakerbox:screens,make,cars -PwindowSize=854x480
    'own_box_trunk': ('box_screen_trunk', 40, 38, 444, 324),
    'own_box_curve': ('box_screen_hear', 40, 38, 444, 324),
    'own_box_tune': ('box_make_ported_4tune', 60, 60, 600, 424),
    'own_box_show': ('box_car_parlor_music_close', 180, 0, 660, 480),
    'kit_draw': ('bodykit_screen_2front_shape', 14, 36, 434, 396),  # -Pshowcase=bodykit:screen,make,hero -PwindowSize=854x480
    'kit_rivet': ('bodykit_make_2rivet', 170, 60, 690, 420),
    'kit_smile': ('bodykit_hero_all_smiles_1front', 248, 125, 568, 405),
    'kit_ball': ('bodykit_hero_rough_customer_2rear', 190, 120, 450, 360),
    'hot_brakes': ('brakes_glow_bare_780', 310, 100, 540, 330),
    'brake_panel': ('brakes_drive_smoke', 4, 90, 304, 350),
    'axle_fit': ('axles_under_drive_steer_portal', 260, 90, 640, 330),  # -Pshowcase=axles:frames,cars,crab,park -PwindowSize=854x480
    'axle_eight': ('axles_car_eight_legs', 180, 60, 640, 400),
    'axle_six': ('axles_car_six_shooter', 150, 90, 640, 420),
    'crab_walk': ('axles_crab_front_eight_legs', 260, 90, 640, 400),
    'park_sideways': ('axles_park_out', 80, 130, 650, 390),
    'own_glass': ('glass_hero_wagon', 285, 70, 685, 450),
    'glass_bench': ('glass_glassbench_3etching', 64, 48, 436, 302),
    'cut_window': ('glass_hands_2cutting', 130, 20, 465, 355),
    'layup_pick': ('composite_layup_pick', 88, 20, 764, 460),  # -Pshowcase=composites:layup,bake,cracks,hero -PwindowSize=854x480
    'layup_rolling': ('composite_layup_rolling', 100, 52, 752, 400),
    'autoclave': ('composite_bake_pressure', 100, 52, 752, 400),
    'carbon_car': ('composite_hero_carbon_copy_side', 120, 100, 700, 420),
    'cracked_panel': ('composite_crash_1', 290, 85, 630, 375),
    'dyno_car': ('dyno_06_wheels', 250, 110, 690, 350),
    'dyno_graph': ('dyno_08_compare', 96, 30, 505, 425),
    'dyno_heights': ('dyno_09_heights', 88, 176, 316, 274, 313, 176, 541, 274, 540, 176, 768, 274),
    'farm_all': ('farm_hero_all', 60, 100, 720, 440),  # -Pshowcase=farm:hero,grain,loader,eyes -PwindowSize=854x480
    'farm_seat': ('farm_eyes_field_tractor_frame_1', 150, 40, 854, 480),
    'farm_tools': ('farm_hero_tools', 80, 80, 760, 400),
    'farm_plow': ('farm_work_hero_plow_2', 160, 90, 700, 440),
    'farm_plant': ('farm_work_hero_plant_2', 110, 90, 690, 470),
    'farm_hay': ('farm_work_hero_hay_1', 200, 20, 620, 440),
    'farm_combine': ('farm_work_hero_combine_2', 210, 70, 690, 470),
    'farm_unload': ('farm_unload_2', 205, 140, 625, 470),
    'farm_lawn': ('farm_work_hero_lawn_1', 180, 60, 700, 440),
    'farm_loader': ('farm_loader_load', 260, 130, 640, 330),
    'shop_breakdown': ('servicetruck_08_breakdown', 200, 80, 640, 400),  # -Pshowcase=servicetruck:hero,hook,screens,night -PwindowSize=854x480
    'shop_crane': ('servicetruck_08_on_the_hook', 230, 90, 600, 420),
    'shop_drawers': ('servicetruck_06_drawers', 205, 20, 610, 470),
    'shop_night': ('servicetruck_07_field_mechanic', 180, 90, 660, 480),
    'shop_engine': ('servicetruck_05_h_out', 220, 0, 700, 400),
    'own_bike_draw': ('ownbikes_00_1', 70, 45, 570, 386),  # -Pshowcase=ownbikes:screens,weld,parts,make,hero -PwindowSize=854x480
    'own_bike_weld': ('ownbikes_31_welding', 170, 90, 700, 420),
    'own_tank': ('ownbikes_11_02', 45, 20, 480, 345),
    'own_tank_making': ('ownbikes_13_tank_2seam', 45, 20, 600, 400),
    'own_bikes': ('ownbikes_41_all', 5, 90, 425, 350, 425, 90, 845, 350),
    'own_fairing': ('skins_10_00', 45, 20, 480, 345),  # -Pshowcase=skins:bench,make -PwindowSize=854x480, and then skins:bikes
    'own_fairing_making': ('skins_12_0_1roll', 45, 20, 600, 400),
    'own_saddle_making': ('skins_12_1_2sew', 45, 20, 600, 400),
    'own_bodywork_bikes': ('skins_20_sitting_duck_a', 255, 0, 715, 430),
    'own_springs': ('springs_screen_springs', 28, 58, 458, 388),  # -Pshowcase=springs -PwindowSize=854x480
    'own_springs_winding': ('springs_make_springs_1wind', 40, 36, 520, 426),
    'own_springs_cars': ('springs_under_bounce_house', 190, 60, 610, 420),
    'bike_shocks': ('springs_back_spring_chicken', 330, 110, 700, 480),
    'bike_clicks': ('springs_clicks_spring_chicken_0', 428, 70, 748, 400),
    'bike_forks': ('springs_bike_fork_lift', 190, 10, 620, 390),
    'advancement_toast': ('395_advancement_toast', 374, 0, 854, 400),
    'advancements': ('396_advancements', 180, 100, 520, 370),
}


def picture(shot, box):
    whole = Image.open(f'{SHOTS}/{shot}.png').convert('RGB')
    parts = [whole.crop(box[i:i + 4]) for i in range(0, len(box), 4)]
    w, h = parts[0].width, sum(part.height for part in parts)
    crop = Image.new('RGB', (w, h))
    for i, part in enumerate(parts):
        crop.paste(part, (0, i * part.height))
    scale = 200.0 / max(w, h)
    small = crop.resize((max(1, round(w * scale)), max(1, round(h * scale))), Image.LANCZOS)
    frame = Image.new('RGB', (200, 200), tuple(int(c) for c in ImageStat.Stat(crop).mean))
    frame.paste(small, ((200 - small.width) // 2, (200 - small.height) // 2))
    texture = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    texture.paste(frame, (0, 0))
    return texture


def main(wanted):
    os.makedirs(OUT, exist_ok=True)
    for name, (shot, *box) in CROPS.items():
        if not os.path.exists(f'{SHOTS}/{shot}.png') and os.path.exists(f'{OUT}/{name}.png'):
            continue  # its showcase hasn't been run here: keep the picture there is
        # 256 colors is plenty for a picture this size, and a sixth of the file
        picture(shot, tuple(box)).quantize(256, method=Image.Quantize.FASTOCTREE).save(f'{OUT}/{name}.png', optimize=True)
    names = sorted(CROPS)
    sheet = Image.new('RGB', (6 * 204, ((len(names) + 5) // 6) * 204), (40, 40, 40))
    for i, name in enumerate(names):
        sheet.paste(Image.open(f'{OUT}/{name}.png').convert('RGB').crop((0, 0, 200, 200)), ((i % 6) * 204 + 2, (i // 6) * 204 + 2))
    os.makedirs(f'{REPO}/build', exist_ok=True)
    sheet.save(f'{REPO}/build/guide-pictures.png')  # all of them at a glance
    missing = set(wanted) - set(CROPS)
    if missing:
        raise SystemExit('no picture for ' + ' '.join(sorted(missing)))
    print(len(CROPS), 'pictures')


main(sys.argv[1:])
