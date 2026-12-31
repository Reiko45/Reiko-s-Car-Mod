package com.reiko.cars.custom;

import static com.reiko.cars.chassis.FrameDesign.Metal.ALLOY;
import static com.reiko.cars.chassis.FrameDesign.Metal.CHROMOLY;
import static com.reiko.cars.chassis.FrameDesign.Metal.STEEL;
import static com.reiko.cars.chassis.FrameTemplate.CAGED;
import static com.reiko.cars.chassis.FrameTemplate.DOUBLE;
import static com.reiko.cars.chassis.FrameTemplate.LADDER;
import static com.reiko.cars.chassis.FrameTemplate.PERIMETER;
import static com.reiko.cars.chassis.FrameTemplate.SINGLE;
import static com.reiko.cars.chassis.FrameTemplate.SPACE;
import static com.reiko.cars.chassis.FrameTemplate.SPARS;
import static com.reiko.cars.chassis.FrameTemplate.SPINE;
import static com.reiko.cars.chassis.FrameTemplate.TRELLIS;

import com.reiko.cars.bodykit.Dial;
import com.reiko.cars.bodykit.KitDesign;
import com.reiko.cars.bodykit.KitPreset;
import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.bikeparts.Said;
import com.reiko.cars.bikeparts.ShapedDesign;
import com.reiko.cars.bikeparts.TailDesign;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.blower.Blowers;
import com.reiko.cars.blower.RotorCut;
import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.grips.Choice;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripPreset;
import com.reiko.cars.grips.Stuff;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockLayout;
import com.reiko.cars.casting.BlockPreset;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.headers.HeaderLayout;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.electric.hand.CellPreset;
import com.reiko.cars.electric.hand.CoilPreset;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.seats.Pick;
import com.reiko.cars.cage.CagePreset;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatPreset;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.Samples;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.springs.Clicks;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringPreset;
import com.reiko.cars.springs.What;
import com.reiko.cars.speaker.BoxChoice;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxPreset;
import com.reiko.cars.speaker.BoxWood;
import com.reiko.cars.stripe.Stripes;
import com.reiko.cars.cooling.CoolSizes;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.fuel.FuelSizes;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.fuel.TankShape;
import com.reiko.cars.nitrous.LineSize;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.nitrous.ShotPlan;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.Turbos;
import com.reiko.cars.wild.Tracks;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/** One finished car for each frame, for the creative tab, the tests and the manual's pictures: ideas of what can be made. */
public final class Examples {
    /** The parts most of them have in common; what a car names of the same sort goes on instead. */
    private static final String ORDINARY = "engine_i4 intake_stock ignition_coils alternator_stock transmission_manual5 radiator_standard battery_standard "
            + "exhaust_stock drive_rear diff_open tank_standard pump_electric steering_power suspension_stock sway_bar_steel brake_disc rim_five_spoke "
            + "tire_standard seat_cloth wheel_standard dash_basic";
    /** And what moves something the size of a truck. */
    private static final String HEAVY = "radiator_large pump_mechanical suspension_long_haul brake_air tire_highway ";
    private static final String RIG = HEAVY + "transmission_13_speed tow_fifth ";
    private static final String BUS = HEAVY + "transmission_auto_bus tank_long_range ";
    private static final String ORDINARY_BIKE = "fork_telescopic clamps_steel swingarm_twin_shock engine_parallel_twin gearbox_5 intake_airbox ignition_cdi stator_stock pipes_stock "
            + "chain_steel sprocket_standard rim_bike_wire tire_bike_street brake_bike_disc pegs_mid kickstand_side battery_bike pump_petcock";

    /** And an off-road toy. (What there's no place for on it, a kart's front brakes or a snowmobile's sprocket, is left out.) */
    private static final String ORDINARY_TOY = "arms_steel stem_steel gearbox_5 intake_airbox ignition_cdi stator_stock pipes_quiet final_chain sprocket_standard tank_plastic battery_bike "
            + "pump_petcock brake_quad_disc ";

    /** What tractors have in common: it's the frame that says how much of it there is. */
    private static final String ORDINARY_TRACTOR = "farm_axle_wide farm_final_plain farm_steer_drag farm_brake_band farm_drive_two farm_gearbox_crash farm_diff_open farm_tank_dash "
            + "engine_diesel_i4 intake_stock alternator_stock radiator_standard battery_standard pump_mechanical farm_exhaust_stack farm_rim_disc farm_tire_lug farm_seat_spring farm_dash_vintage "
            + "wheel_standard farm_tail_lamps";

    private static final Map<CarType, Build> BUILDS = new EnumMap<>(CarType.class);
    private static final Map<CarType, Integer> COLORS = new EnumMap<>(CarType.class);
    private static final List<Wild> WILD = new ArrayList<>();
    private static final List<Wild> WIRED = new ArrayList<>();
    private static final List<Wild> RODS = new ArrayList<>();
    private static final Map<String, Stripes> STRIPES = readStripes();
    private static final List<Wild> WEATHERED = new ArrayList<>();
    private static final List<Wild> DUTY = new ArrayList<>();
    private static final List<Wild> ELECTRIC = new ArrayList<>();
    private static final List<Wild> HOMES = new ArrayList<>();
    private static final List<Wild> GEARED = new ArrayList<>();
    private static final List<Wild> BLOWN = new ArrayList<>();
    private static final List<Wild> DRIVEN = new ArrayList<>();
    private static final List<Wild> FED = new ArrayList<>();
    private static final List<Wild> SPRAYED = new ArrayList<>();
    private static final List<Wild> COOLED = new ArrayList<>();
    private static final List<Wild> TRIPS = new ArrayList<>();
    private static final List<Wild> SERVICE = new ArrayList<>();
    private static final List<Wild> SET_UP = new ArrayList<>();
    private static final List<Wild> BRAKED = new ArrayList<>();
    private static final List<Wild> DASHED = new ArrayList<>();
    private static final List<Wild> HELD = new ArrayList<>();
    private static final List<Wild> SPRUNG = new ArrayList<>();
    private static final List<Wild> SEATED = new ArrayList<>();
    private static final List<Wild> BARRED = new ArrayList<>();
    private static final List<Wild> LOUD = new ArrayList<>();
    private static final List<Wild> KITTED = new ArrayList<>();
    private static final List<Wild> SHAPED = new ArrayList<>();
    private static final List<Wild> AXLED = new ArrayList<>();
    private static final List<Wild> TOGETHER = new ArrayList<>();
    private static final List<Wild> PIPED = new ArrayList<>();
    private static final List<Wild> MUFFLED = new ArrayList<>();
    private static final List<Wild> CAST = new ArrayList<>();
    private static final List<Wild> WOUND = new ArrayList<>();
    private static final List<Wild> FARM = new ArrayList<>();
    private static final List<Wild> ASSISTED = new ArrayList<>();
    private static final List<Wild> OWN = new ArrayList<>();
    private static final List<Wild> DRAWN = new ArrayList<>();
    private static final List<Wild> LONG = new ArrayList<>();
    private static final List<Wild> BODIED = new ArrayList<>();
    private static final List<Wild> LIGHT = new ArrayList<>();
    private static final List<Wild> BY_HAND = new ArrayList<>();

    private static final java.util.Set<PartSlot> NOSE = java.util.EnumSet.of(PartSlot.FRONT_END, PartSlot.GRILLE, PartSlot.HEADLIGHTS, PartSlot.HOOD, PartSlot.FRONT_BUMPER);
    private static final java.util.Set<PartSlot> CABIN = java.util.EnumSet.of(PartSlot.WINDSHIELD, PartSlot.ROOF, PartSlot.DOOR_FL, PartSlot.DOOR_RL, PartSlot.SEATS, PartSlot.DASHBOARD, PartSlot.STEERING_WHEEL, PartSlot.MIRRORS, PartSlot.FENDERS);
    private static final java.util.Set<PartSlot> TAIL = java.util.EnumSet.of(PartSlot.REAR_BODY, PartSlot.TAILLIGHTS, PartSlot.REAR_BUMPER, PartSlot.SLEEPER);

    static {
        add(CarType.MICRO_FRAME, 0xE3B23C, "engine_i3 exhaust_stock front_bug grille_closed lights_round bumper_front_chrome hood_flat fenders_pontoon door_retro "
                + "windshield_clear roof_soft rear_round taillights_round bumper_rear_chrome skirts_boards mirror_chrome shifter_lever charm_spruce");
        add(CarType.COMPACT_FRAME, 0x2E6FB0, "turbo_single radiator_large front_round grille_mesh lights_square bumper_front_smooth hood_scoop fenders_flared "
                + "door_sculpted windshield_tinted roof_scoop rear_fastback taillights_smoked bumper_rear_sport skirts_sport spoiler_whale mirror_door "
                + "roofext_lightbar rim_turbofan drive_front seat_rally shifter_short gauges_triple charm_disco trim=suede/ribs/24262B/2E6FB0/DDE6F0");
        add(CarType.MIDSIZE_FRAME, 0x2E8F50, "front_boxy grille_bars lights_quad bumper_front_chrome hood_flat fenders_smooth door_wood windshield_clear roof_ribbed "
                + "rear_wagon taillights_tall bumper_rear_chrome skirts_plain mirror_chrome roofext_surf rim_hubcap tire_whitewall seat_lowback shifter_column "
                + "charm_catcher trim=cloth/pleats/5A4632/B08A58/EADCC0");
        add(CarType.CRUISER_FRAME, 0x7FB7C9, "engine_v8 radiator_large front_shark grille_waterfall lights_quad bumper_front_chrome hood_dome fenders_smooth "
                + "door_two_tone windshield_split roof_open rear_notchback taillights_fin bumper_rear_chrome skirts_plain mirror_chrome rim_wire tire_whitewall "
                + "seat_tuck transmission_auto3 shifter_column gauges_brass charm_dice trim=flake/pleats/7FB7C9/F2F0E6/FFFFFF");
        add(CarType.SPORT_FRAME, 0xD8202E, "engine_v12 intake_stock transmission_sequential pump_high_flow radiator_race exhaust_titanium diff_locking brake_ceramic "
                + "front_wedge grille_closed lights_popup bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_glass rear_fastback "
                + "taillights_bar bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_forged tire_slick seat_sport wheel_sport dash_race shifter_gated "
                + "trim=leather/diamonds/1E1F23/1E1F23/D8202E");
        add(CarType.HOT_ROD_FRAME, 0x24262B, "engine_big_v8 supercharger_roots intake_stacks transmission_sequential pump_high_flow radiator_race exhaust_side front_retro "
                + "grille_waterfall lights_round bumper_front_tube hood_cutout fenders_cycle door_plain windshield_split roof_hard rear_tube taillights_trailer "
                + "bumper_rear_tube skirts_plain mirror_chrome roofext_steer rim_muscle tire_slick seat_tuck wheel_wood dash_wood shifter_skull "
                + "gauges_tach charm_skull trim=leather/pleats/8E1F22/8E1F22/F0D8B0");
        add(CarType.BUGGY_FRAME, 0xF08A24, "engine_flat4 front_bug grille_closed lights_rally bumper_front_tube fenders_cycle door_tube windshield_low roof_open "
                + "rear_tube taillights_smoked bumper_rear_tube skirts_rock cage_rally#F08A24 rim_beadlock tire_all_terrain seat_crate nitrous_single "
                + "shifter_sword gauges_led");
        add(CarType.LIMO_FRAME, 0x16181C, "engine_v8 radiator_large transmission_auto8 front_boxy grille_waterfall lights_led bumper_front_smooth hood_flat "
                + "fenders_smooth door_plain windshield_tinted roof_vinyl rear_notchback taillights_block bumper_rear_smooth skirts_plain mirror_door rim_mesh "
                + "seat_captain wheel_wood dash_digital tank_long_range shifter_column charm_pearl trim=velvet/buttons/5E1026/5E1026/D8AE4E");
        add(CarType.PICKUP_FRAME, 0x9C3B2E, "engine_v8 radiator_large transmission_auto3 front_boxy grille_egg_crate lights_square bumper_front_steel hood_cowl "
                + "fenders_clad door_plain windshield_visor roof_hard rear_bed taillights_block bumper_rear_steel skirts_steps mirror_truck roofext_lightbar "
                + "tire_all_terrain drive_four suspension_leaf seat_lowback shifter_truck charm_horseshoe trim=plaid/plain/9C3B2E/24302A/F0E2B0");
        add(CarType.OFF_ROAD_FRAME, 0x6E7B4F, "engine_diesel_i4 transmission_heavy drive_four diff_locking suspension_lift front_boxy grille_mesh lights_rally "
                + "bumper_front_steel hood_flat fenders_wide door_armored windshield_clear roof_high rear_wagon taillights_trailer bumper_rear_steel skirts_rock "
                + "mirror_truck roofext_rack rim_steel tire_mud cage_half shifter_truck gauges_under charm_creeper seat_bomber");
        add(CarType.HAULER_FRAME, 0x2A4F7A, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical drive_four exhaust_stacks suspension_heavy "
                + "front_boxy grille_billet lights_quad bumper_front_plow hood_louvered fenders_flared door_two_tone windshield_visor roof_hard rear_flatbed "
                + "taillights_trailer bumper_rear_steel skirts_steps mirror_truck roofext_horns rim_steel tire_all_terrain tank_long_range seat_captain "
                + "shifter_eight charm_beads trim=leather/biscuits/2A4F7A/C9CED6/F2F4F8");
        add(CarType.MULTI_AXLE_FRAME, 0xC9572B, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical drive_four exhaust_stacks suspension_heavy "
                + "front_boxy grille_bars lights_quad bumper_front_steel hood_louvered fenders_flared door_plain windshield_visor roof_hard cab_markers rear_flatbed "
                + "taillights_trailer bumper_rear_steel skirts_steps mirror_truck roofext_horns rim_steel tire_all_terrain tank_long_range seat_captain shifter_truck xaxle_drive");
        add(CarType.TRIKE_FRAME, 0xD9480F, "engine_flat4 front_oval grille_closed lights_led bumper_front_sport hood_louvered fenders_cycle door_tube "
                + "windshield_aero roof_open cage_bar rear_boat taillights_round bumper_rear_tube mirror_race exhaust_straight tips_megaphone rim_ten_spoke "
                + "tire_sport seat_race wheel_sport drive_rear_carbon suspension_coilover underglow_chase#FF8A1E shifter_short gauges_tach");
        add(CarType.ROADSTER_FRAME, 0x1F4D36, "engine_i6 front_oval grille_waterfall lights_round bumper_front_chrome hood_louvered fenders_pontoon door_retro "
                + "windshield_split roof_open rear_boat taillights_round bumper_rear_chrome skirts_boards mirror_chrome exhaust_dual tips_fishtail rim_wire "
                + "tire_whitewall seat_leather wheel_wood dash_wood shifter_lever gauges_nixie trim=leather/biscuits/8A4E26/A8683A/F2E2BE");
        add(CarType.VAN_FRAME, 0x4FA39A, "engine_electric transmission_single pack_large front_round grille_split lights_round bumper_front_split hood_flat "
                + "fenders_smooth door_two_tone windshield_clear roof_sunroof rear_panel taillights_round bumper_rear_chrome skirts_boards mirror_door roofext_surf "
                + "rim_hubcap seat_captain shifter_column charm_axolotl trim=fur/plain/F2EDE2/D8E8E4/4FA39A");
        add(CarType.MONSTER_FRAME, 0x4FA61E, "engine_big_v8 supercharger_roots intake_stacks transmission_heavy pump_high_flow radiator_race exhaust_straight tips_megaphone "
                + "drive_four diff_locking tank_long_range suspension_monster brake_sport steering_quick front_boxy grille_billet lights_quad bumper_front_tube hood_cutout fenders_wide "
                + "door_two_tone windshield_visor roof_hard rear_bed taillights_block bumper_rear_tube skirts_rock mirror_truck cage_show roofext_lightbar rim_monster "
                + "tire_monster seat_race wheel_sport dash_race shifter_pistol gauges_tach charm_beads trim=scales/hexes/1E3A1A/6CBF2E/C8F080");
        add(CarType.DAY_CAB_FRAME, 0xB3261E, RIG + "engine_big_six exhaust_turnout_stacks front_rig grille_rig lights_stacked bumper_front_steel hood_butterfly fenders_sweep door_rig "
                + "windshield_visor roof_hard cab_markers roofext_horns rear_deck sleeper_rack taillights_rig bumper_rear_steel skirts_rig mirror_west_coast rim_spoke_hub "
                + "tank_saddle_square seat_air_ride wheel_rig dash_rig shifter_truck charm_dice trim=cloth/pleats/3A3F48/B3261E/F0E2D0");
        add(CarType.LONG_NOSE_FRAME, 0x24408E, RIG + "engine_long_v8 exhaust_mitre_stacks front_rig grille_rig lights_pod bumper_front_texas hood_cleaners fenders_sweep door_rig "
                + "windshield_bowtie roof_hard cab_markers roofext_trumpets rear_deck sleeper_show taillights_rig bumper_rear_chrome skirts_rig mirror_west_coast rim_ten_hole#D4D8DE "
                + "tank_saddle seat_air_ride wheel_rig dash_rig shifter_eight gauges_triple charm_skull trim=leather/buttons/24408E/24408E/D8DCE4");
        add(CarType.CABOVER_FRAME, 0xD98A1F, RIG + "engine_screamer exhaust_single_stack front_boxy grille_punched lights_square bumper_front_moose door_rig windshield_split roof_hard "
                + "cab_strip roofext_deflector rear_deck sleeper_flat taillights_rig bumper_rear_steel skirts_rig mirror_west_coast rim_ten_hole#D4D8DE tank_saddle_square "
                + "seat_air_ride wheel_rig dash_rig shifter_truck charm_spruce trim=plaid/plain/D98A1F/3A2A1A/F0E2B0");
        add(CarType.SCHOOL_BUS_FRAME, 0xF2A900, BUS + "engine_diesel_i6 front_bus grille_bars lights_round bumper_front_bus hood_flat fenders_smooth door_school windshield_split "
                + "roof_ribbed cab_warning stoparm_lit rear_school taillights_bus bumper_rear_bus skirts_plain mirror_bus rim_bus seat_bus wheel_bus dash_bus shifter_column");
        add(CarType.COACH_FRAME, 0x2C7A7B, BUS + "engine_big_six front_coach grille_shutter lights_swept bumper_front_smooth door_coach windshield_panorama roof_hard cab_sign "
                + "roofext_ac rear_coach taillights_bus bumper_rear_smooth skirts_plain mirror_bus rim_ten_hole#D4D8DE seat_coach wheel_bus dash_bus "
                + "shifter_column charm_pearl");
        add(CarType.QUAD_FRAME, 0xF2C318, "engine_thumper swing_quad rim_quad_cast#24272C tire_quad_race bars_motocross pegs_nerf pipes_slip_on saddle_quad_race nose_quad_sport "
                + "mudguard_quad_sport panel_quad_shrouds tail_quad_sport lamp_toy_slit brakelight_led whip_flag clocks_digital");
        add(CarType.UTILITY_QUAD_FRAME, 0x5E6B3C, "arms_guarded stem_power swing_independent engine_vtwin gearbox_cvt final_4x4 rim_quad_steel#3A3E45 tire_quad_mud bars_street "
                + "pegs_boards saddle_quad_touring nose_quad_utility mudguard_quad_wide tail_quad_utility lamp_toy_round brakelight_twin cargo_racks flyscreen_wrap guard_brush "
                + "mirror_bike_round clocks_single");
        add(CarType.KART_FRAME, 0xD8202E, "arms_spindle_race stem_billet swing_live_race engine_kart gearbox_clutch final_chain_race intake_trumpets rim_quad_cast#C9CED6 tire_quad_slick "
                + "brake_quad_race pegs_race_pedals pipes_tuned bucket_shell wheel_kart nose_kart_race panel_kart_pods tail_kart_race radiator_bike");
        add(CarType.YARD_KART_FRAME, 0x2E8F50, "arms_spindle swing_live engine_mower gearbox_clutch rim_quad_steel#F0EDE2 tire_quad_turf brake_quad_drum tank_spun#C9CED6 pegs_pedals "
                + "bucket_plush wheel_buggy nose_kart_classic panel_kart_bars tail_kart_bar lamp_toy_round brakelight_round whip_flag");
        add(CarType.CROSSKART_FRAME, 0x2A6FD0, "arms_tube swing_independent engine_inline_four pump_bike gearbox_6 tank_spun#C9CED6 pegs_race_pedals pipes_twin guard_tube rim_quad_beadlock#24272C "
                + "tire_quad_trail bucket_suspension wheel_buggy nose_buggy_sheet panel_buggy_sheet mudguard_buggy_cycle tail_buggy_cage canopy_sheet lamp_bar brakelight_led "
                + "radiator_bike_large whip_led");
        add(CarType.SANDRAIL_FRAME, 0xF07A1E, "arms_beam swing_trailing_long engine_sand_v8 pump_buggy battery_bike_lithium gearbox_transaxle final_shaft tank_spun#C9CED6 pegs_race_pedals pipes_zoomies "
                + "rim_quad_beadlock#C9CED6 tire_quad_sand brake_quad_race bucket_suspension wheel_kart nose_buggy_beach panel_buggy_tub tail_buggy_cage lamp_toy_slit brakelight_led "
                + "wing_buggy radiator_buggy whip_flag");
        add(CarType.BEACH_BUGGY_FRAME, Paint.of(0x14A19A, PaintFinish.METALLIC, null), "arms_beam swing_trailing engine_flat_four gearbox_transaxle final_shaft pegs_pedals pipes_stinger rim_quad_dish#D9DDE4 "
                + "tire_quad_trail brake_quad_drum bucket_plush wheel_dish nose_buggy_beach panel_buggy_tub mudguard_beach tail_buggy_beach canopy_surrey flyscreen_tall lamp_toy_bug "
                + "brakelight_round clocks_twin");
        add(CarType.SLED_FRAME, 0x1F4FA0, "engine_fan_twin gearbox_cvt final_chaincase ski_trail runner_carbide pegs_boards bars_street skid_trail snowtrack_trail "
                + "saddle_quad_touring nose_sled_trail panel_sled_retro tail_sled_flap flyscreen_tall lamp_toy_round brakelight_round clocks_twin");
        add(CarType.MOUNTAIN_SLED_FRAME, 0x8CD62A, "arms_long engine_sled_twin pump_bike radiator_bike_large gearbox_cvt final_belt ski_powder runner_steel brake_quad_race pegs_grip pipes_tuned "
                + "bars_motocross skid_long snowtrack_powder saddle_quad_race nose_sled_race panel_sled_sport tail_sled_short flyscreen_low lamp_toy_slit brakelight_led cargo_cans "
                + "clocks_digital");
        add(CarType.HIGHBOY_FRAME, 0x2F6E8C, "engine_v8 intake_triple radiator_large transmission_auto3 exhaust_headers diff_quick_change suspension_dropped front_deuce "
                + "grille_deuce lights_round bumper_front_nerf hood_center fenders_cycle door_plain windshield_clear roof_hard rear_coupe taillights_round bumper_rear_nerf "
                + "mirror_peep rim_salt tire_redline seat_tuck wheel_banjo dash_engine_turned shifter_lever gauges_triple charm_horseshoe ornament_ram "
                + "trim=leather/pleats/E6DCC4/E6DCC4/2F6E8C");
        add(CarType.LOWRIDER_FRAME, Paint.of(0xA3123A, PaintFinish.CANDY, null), "engine_v8 radiator_large transmission_auto3 exhaust_dual battery_heavy alternator_high "
                + "suspension_hydraulic pumps_show front_boulevard grille_tooth lights_quad bumper_front_bullet hood_peaked fenders_skirted door_two_tone windshield_clear roof_vinyl "
                + "rear_notchback taillights_triple bumper_rear_continental mirror_chrome rim_wire_gold tire_thin_white seat_tuck wheel_chain dash_wood shifter_column "
                + "charm_beads ornament_lady trim=velvet/buttons/7A1230/7A1230/E0B050");
        add(CarType.GARDEN_TRACTOR_FRAME, 0xD9A21B, "farm_engine_twin ignition_coils farm_gearbox_hydro farm_nose_square farm_hood_square farm_lamps_grille farm_exhaust_low farm_fenders_flat "
                + "farm_tire_turf farm_deck_stripe farm_bagger_twin wheel_sport farm_hitch_drawbar farm_rim_disc#F2F0E6");
        add(CarType.ROW_CROP_FRAME, 0xB03A2E, "farm_engine_popper ignition_coils farm_axle_tight farm_nose_vintage farm_hood_vintage farm_lamps_round farm_fenders_shell farm_seat_pan farm_rim_spoke#E3B23C "
                + "front:farm_tire_rib farm_hitch_drawbar wheel_wood");
        add(CarType.UTILITY_TRACTOR_FRAME, 0x2F6FB0, "farm_axle_drive farm_drive_four farm_brake_wet farm_nose_square farm_hood_square farm_lamps_grille farm_exhaust_can farm_fenders_flat farm_roof_canopy "
                + "farm_hitch_three_point farm_loader farm_mirrors_round farm_tail_triangle farm_rim_disc#F2F0E6 radiator_large farm_steer_ram");
        add(CarType.FIELD_TRACTOR_FRAME, 0x3E8E41, "engine_diesel_i6 farm_axle_sprung farm_final_planetary farm_steer_ram farm_brake_wet farm_drive_four farm_gearbox_powershift farm_diff_lock farm_tank_saddle "
                + "radiator_large turbo_single farm_nose_modern farm_hood_modern farm_sides_panels farm_lamps_led farm_exhaust_chrome farm_fenders_full farm_roof_cab_round farm_glass_cab farm_door_glass "
                + "farm_seat_air farm_dash_modern farm_mirrors_long farm_weights_suitcase farm_worklights farm_guidance farm_hitch_quick farm_rim_dual#E3B23C front:farm_rim_cast farm_tire_deep");
        add(CarType.COMBINE_FRAME, 0xC0392B, "engine_big_six farm_axle_combine farm_final_combine farm_steer_ram farm_brake_wet farm_gearbox_hydro farm_tank_saddle radiator_large farm_hood_square "
                + "farm_exhaust_can farm_sides_panels farm_lamps_led farm_roof_cab_round farm_glass_cab farm_door_glass farm_seat_air farm_dash_modern farm_mirrors_long farm_beacon "
                + "farm_header_grain farm_thresher_drum farm_bin_tall farm_auger_long farm_straw_chute farm_rim_disc#E3B23C farm_guidance");
        farm("hay_tractor", CarType.UTILITY_TRACTOR_FRAME, 0xD9682B, "farm_nose_vintage farm_hood_louvered farm_lamps_round farm_exhaust_stack farm_fenders_shell farm_roof_umbrella#F2E2BE farm_seat_pan "
                + "farm_hitch_three_point farm_rim_spoke#F2E2BE front:farm_tire_rib farm_drive_two wheel_wood farm_mirrors_round farm_weights_block");
        farm("puller", CarType.FIELD_TRACTOR_FRAME, Paint.of(0x5A1FA0, PaintFinish.CANDY, null), "engine_big_six turbo_twin farm_final_planetary farm_brake_wet farm_steer_ram farm_gearbox_powershift "
                + "farm_diff_lock radiator_race farm_nose_open farm_hood_louvered farm_sides_screen farm_lamps_led farm_exhaust_pulling farm_fenders_shell farm_roof_rollbar farm_seat_air "
                + "farm_weights_suitcase farm_hitch_drawbar farm_rim_cast#D4D8DE farm_tire_wide front:farm_tire_rib wheel_sport ornament_ram");
        farm("snow_tractor", CarType.GARDEN_TRACTOR_FRAME, 0xC23B22, "farm_engine_twin ignition_coils farm_gearbox_hydro farm_nose_open farm_hood_louvered farm_lamps_led farm_exhaust_low farm_fenders_flat "
                + "farm_roof_cab farm_glass_cab farm_door_glass farm_blower farm_beacon farm_tire_lug");
        farm("yard_tractor", CarType.GARDEN_TRACTOR_FRAME, 0x3A7D34, "farm_engine_twin ignition_coils farm_gearbox_hydro farm_nose_modern farm_hood_modern farm_lamps_led farm_exhaust_low farm_fenders_shell "
                + "farm_roof_canopy farm_deck_mulch farm_loader farm_tire_turf farm_seat_spring farm_hitch_three_point farm_rim_disc#F2C230");
        farm("corn_combine", CarType.COMBINE_FRAME, 0xE0B020, "engine_big_six farm_axle_combine farm_final_combine farm_steer_ram farm_brake_wet farm_gearbox_hydro farm_tank_saddle radiator_large "
                + "farm_hood_louvered farm_exhaust_stack farm_sides_screen farm_lamps_grille farm_roof_cab farm_glass_cab farm_door_half farm_mirrors_round farm_worklights "
                + "farm_header_corn farm_thresher_rotor farm_bin_standard farm_auger_short farm_straw_chopper farm_rim_cast#24262B farm_tire_wide front:farm_tire_deep");
        rod("deuce_coupe", CarType.HIGHBOY_FRAME, 0xF2B51D, "engine_flathead intake_triple radiator_large transmission_auto3 exhaust_lakes diff_quick_change suspension_dropped front_deuce "
                + "grille_deuce lights_bullet bumper_front_nerf hood_center fenders_sides door_plain windshield_clear roof_hard rear_coupe taillights_teardrop bumper_rear_nerf "
                + "mirror_peep rim_wire_thirties#B3261E tire_thin_white seat_tuck wheel_banjo dash_engine_turned shifter_eight gauges_brass charm_dice ornament_rocket "
                + "trim=leather/pleats/B3261E/B3261E/F2E6C8 chop=4");
        rod("t_bucket", CarType.HIGHBOY_FRAME, Paint.of(0x6A1FB0, PaintFinish.CANDY, null), "engine_big_v8 supercharger_roots intake_scoop transmission_auto3 pump_high_flow radiator_race "
                + "exhaust_headers suspension_dropped front_brass grille_waterfall lights_brass bumper_front_nerf door_cut windshield_low roof_open rear_bed "
                + "taillights_lantern bumper_rear_nerf rim_artillery tire_cheater seat_tuck wheel_banjo dash_wood shifter_lever gauges_brass ornament_eagle "
                + "trim=leather/buttons/F0E8D8/F0E8D8/6A1FB0");
        rod("rat_rod", CarType.HIGHBOY_FRAME, Paint.of(0x4A4E45, PaintFinish.MATTE, null), "engine_diesel_i6 transmission_heavy radiator_large exhaust_stacks suspension_dropped front_deuce "
                + "grille_egg_crate lights_round bumper_front_tube door_plain windshield_split roof_hard rear_turtle taillights_trailer bumper_rear_tube rim_steel#8E2A1E "
                + "tire_balloon seat_bomber wheel_chain dash_basic shifter_sword gauges_under charm_skull ornament_skull chop=5");
        rod("lakes_roadster", CarType.HIGHBOY_FRAME, 0xEFE7D2, "engine_flathead intake_stacks transmission_sequential radiator_race exhaust_lakes diff_quick_change suspension_dropped front_track "
                + "grille_mesh lights_frenched bumper_front_pan hood_louvered fenders_bobbed door_cut windshield_duvall roof_open rear_boat taillights_round bumper_rear_pan "
                + "rim_salt tire_redline seat_bomber wheel_wood dash_engine_turned shifter_lever gauges_tach trim=leather/ribs/8A4E26/8A4E26/EFE7D2");
        rod("lead_sled", CarType.LOWRIDER_FRAME, Paint.of(0x14304F, PaintFinish.FLAKE, null), "engine_v8 intake_triple radiator_large transmission_auto3 exhaust_dual tips_fishtail "
                + "suspension_air front_round grille_tube lights_frenched bumper_front_pan hood_peaked fenders_skirted door_shaved windshield_split roof_carson rear_coupe "
                + "taillights_teardrop bumper_rear_pan skirts_plain rim_smoothie tire_whitewall seat_tuck wheel_wood dash_engine_turned shifter_column gauges_nixie charm_dice "
                + "ornament_swan trim=leather/pleats/EADCC0/EADCC0/14304F chop=4");
        wild("tank", CarType.OFF_ROAD_FRAME, 0x5B6340, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical exhaust_stacks drive_four diff_locking "
                + "suspension_heavy front_boxy grille_bars lights_rally bumper_front_steel hood_louvered fenders_riveted door_armored windshield_split roof_high "
                + "rear_panel taillights_trailer bumper_rear_steel skirts_riveted mirror_truck roofext_rack rollers_tank track_steel");
        wild("half_track", CarType.PICKUP_FRAME, 0x8A7B52, "engine_v8 radiator_large transmission_heavy drive_four suspension_heavy front_retro grille_egg_crate "
                + "lights_round bumper_front_steel hood_flat fenders_pontoon door_plain windshield_split roof_soft rear_flatbed taillights_trailer "
                + "bumper_rear_steel skirts_boards mirror_truck rim_steel tire_all_terrain rollers_half track_rubber");
        wild("snow_cat", CarType.COMPACT_FRAME, 0xD9541E, "engine_v6 radiator_large drive_all front_round grille_mesh lights_rally bumper_front_tube hood_scoop "
                + "fenders_flared door_two_tone windshield_clear roof_ribbed rear_wagon taillights_tall bumper_rear_tube skirts_rock mirror_door roofext_ski "
                + "rollers_sport track_snow");
        wild("amphibian", CarType.ROADSTER_FRAME, 0x2F9FA8, "engine_i6 front_oval grille_closed lights_round bumper_front_chrome hood_flat fenders_pontoon door_retro "
                + "windshield_low roof_open rear_boat taillights_fin bumper_rear_chrome skirts_boards mirror_chrome rim_hubcap tire_whitewall seat_tuck wheel_wood "
                + "dash_wood hull_boat waterdrive_twin");
        wild("paddle_wagon", CarType.VAN_FRAME, 0xC23B4B, "engine_i4 front_round grille_split lights_round bumper_front_split hood_flat fenders_smooth door_two_tone "
                + "windshield_split roof_sunroof rear_wagon taillights_round bumper_rear_chrome mirror_door roofext_kayak rim_steel tire_paddle hull_drums "
                + "waterdrive_paddle");
        wild("jet_car", CarType.SPORT_FRAME, 0x2A3FBF, "engine_v12 transmission_sequential pump_high_flow radiator_race exhaust_titanium diff_locking brake_ceramic "
                + "tank_race front_wedge grille_closed lights_slant bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_carbon "
                + "rear_fastback taillights_bar bumper_rear_sport skirts_sport mirror_race rim_forged tire_slick seat_race wheel_yoke dash_race jet_fighter");
        wired("spy_car", CarType.SPORT_FRAME, 0x2B3138, "engine_v12 transmission_sequential pump_high_flow radiator_race exhaust_dual diff_locking brake_ceramic "
                        + "alternator_high battery_heavy front_wedge grille_closed lights_shutter bumper_front_smooth hood_vented fenders_wide door_sculpted "
                        + "windshield_tinted roof_hard rear_notchback taillights_bar bumper_rear_sport skirts_sport spoiler_active mirror_camera rim_mesh tire_sport "
                        + "seat_leather wheel_sport dash_digital hinges_scissor muffler_valved underglow_neon#2A6BFF opener_motors fuse_relay switches_cockpit horn_twin "
                        + "smoke_screen glight_strobe camera_night",
                List.of(circuit(Source.REVERSE, 14, Device.CAMERA), circuit(Source.HORN_BUTTON, 11, Device.HORN), circuit(Source.SWITCH_1, 7, Device.SMOKE),
                        circuit(Source.SWITCH_2, 3, Device.LIGHTS), circuit(Source.SWITCH_3, 13, Device.DOORS_LEFT), circuit(Source.SWITCH_4, 10, Device.DOORS_RIGHT),
                        circuit(Source.SWITCH_5, 1, Device.POP_UPS), circuit(Source.SWITCH_6, 4, Device.WING), circuit(Source.SWITCH_7, 9, Device.UNDERGLOW),
                        circuit(Source.SWITCH_8, 5, Device.VALVE), circuit(Source.KEY_FOB, 0, Device.HAZARDS).withFlash(true)),
                "Lose Them");
        wired("party_van", CarType.VAN_FRAME, 0xE05A9C, "engine_v6 alternator_high battery_heavy radiator_large front_round grille_split lights_round bumper_front_chrome "
                        + "hood_flat fenders_smooth door_two_tone windshield_split roof_sunroof rear_panel taillights_round bumper_rear_chrome skirts_boards "
                        + "mirror_chrome rim_deep_dish tire_whitewall seat_tuck wheel_wood dash_wood underglow_rainbow speaker_lit#FFD54F sub_jukebox amp_tube "
                        + "opener_motors fuse_relay switches_touch horn_musical smoke_bubbles glight_beacon camera_color",
                List.of(circuit(Source.REVERSE, 14, Device.CAMERA), circuit(Source.HORN_BUTTON, 4, Device.HORN), circuit(Source.SWITCH_1, 3, Device.SMOKE),
                        circuit(Source.SWITCH_2, 1, Device.LIGHTS), circuit(Source.SWITCH_3, 13, Device.DOORS_LEFT, Device.DOORS_RIGHT), circuit(Source.SWITCH_4, 10, Device.TRUNK),
                        circuit(Source.SWITCH_5, 9, Device.TOP), circuit(Source.SWITCH_6, 6, Device.UNDERGLOW), circuit(Source.SWITCH_7, 4, Device.HAZARDS).withFlash(true)),
                "Bubbles", "Beacon", "Doors", "Boom");
        wired("trail_rig", CarType.HAULER_FRAME, 0x4F6B3A, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical drive_four diff_locking exhaust_stacks "
                        + "suspension_lift battery_heavy alternator_high front_boxy grille_billet lights_rally bumper_front_plow hood_louvered fenders_clad door_armored "
                        + "windshield_visor roof_hard rear_bed taillights_trailer bumper_rear_steel skirts_rock mirror_truck cage_bar rim_beadlock tire_mud "
                        + "seat_cloth lightbar_led winch_electric fuse_blade switches_rocker horn_train smoke_fog glight_rock#FF8A1E camera_color",
                List.of(circuit(Source.REVERSE, 14, Device.CAMERA), circuit(Source.HORN_BUTTON, 11, Device.HORN), circuit(Source.SWITCH_1, 1, Device.LIGHTS),
                        circuit(Source.SWITCH_2, 4, Device.LIGHT_BAR), circuit(Source.SWITCH_3, 0, Device.SMOKE)),
                "Rocks", "Roof", "Fog");
        // And three that nobody's likely to drive off in, with a screen each: one with everything, one for long trips, and somebody's first car.
        wired("night_coupe", CarType.SPORT_FRAME, 0x3B2A66, "engine_v8 transmission_auto8 radiator_large pump_high_flow exhaust_dual diff_locking brake_sport "
                        + "alternator_high battery_heavy front_shark grille_mesh lights_led bumper_front_smooth hood_vented fenders_smooth door_sculpted "
                        + "windshield_tinted roof_hard rear_fastback taillights_bar bumper_rear_smooth skirts_sport spoiler_lip mirror_race rim_mesh#C9A24B "
                        + "tire_sport seat_sport wheel_sport dash_digital shifter_short speaker_component underglow_neon#8A4DFF fuse_relay switches_rocker "
                        + "glight_strobe horn_twin camera_night screen_touch dashcam_dual alarm_talking immobilizer_tracker remote_start_long locks_deadbolt "
                        + "trim=suede/diamonds/17131F/5B3FA0/C9A24B",
                List.of(circuit(Source.IGNITION, 11, Device.SCREEN, Device.DASHCAM), circuit(Source.REVERSE, 14, Device.CAMERA), circuit(Source.HORN_BUTTON, 1, Device.HORN),
                        circuit(Source.SWITCH_1, 10, Device.UNDERGLOW), circuit(Source.ALARM, 0, Device.LIGHTS, Device.UNDERGLOW)),
                "Glow");
        wired("road_tripper", CarType.MIDSIZE_FRAME, 0xC4632B, "engine_i6 transmission_auto8 radiator_large battery_heavy alternator_high front_boxy grille_billet lights_quad "
                        + "bumper_front_chrome hood_flat fenders_smooth door_wood windshield_clear roof_ribbed rear_wagon taillights_tall bumper_rear_chrome "
                        + "skirts_plain mirror_chrome roofext_luggage rim_muscle tire_whitewall seat_captain dash_wood shifter_column speaker_coaxial fuse_blade "
                        + "camera_color screen_tower dashcam_dual alarm_pager immobilizer_chip remote_start charm_pearl trim=leather/pleats/6B3E22/A8703C/F0DEB8",
                List.of(circuit(Source.IGNITION, 11, Device.SCREEN, Device.DASHCAM), circuit(Source.REVERSE, 14, Device.CAMERA)));
        wired("first_car", CarType.COMPACT_FRAME, 0x7FA88C, "engine_i4 front_round grille_bars lights_round bumper_front_chrome hood_flat fenders_smooth#A7442F door_plain "
                        + "windshield_clear roof_hard rear_fastback taillights_round bumper_rear_chrome skirts_plain mirror_door rim_steel roofext_bikes seat_cloth "
                        + "speaker_paper charm_dice screen_clip dashcam_front alarm_siren immobilizer_switch",
                List.of());
        // Three that do some of the driving: one that does all of it, one for getting to work and back, and one for a very long night.
        assisted("robo_shuttle", CarType.VAN_FRAME, 0xF1F3EF, "engine_electric transmission_single pack_large front_round grille_closed lights_led bumper_front_smooth hood_flat "
                        + "fenders_smooth door_sculpted windshield_clear roof_hard rear_panel taillights_bar bumper_rear_smooth skirts_plain mirror_camera rim_turbofan#1F6F78 "
                        + "tire_highway seat_captain wheel_yoke dash_digital fuse_blade underglow_neon#3AF0D0 camera_color screen_tower dashcam_dual cruise_radar_long lane_keeping "
                        + "park_valet summon_smart trim=leather/plain/E8ECEE/1B1E22/3AF0D0",
                List.of(circuit(Source.IGNITION, 11, Device.SCREEN, Device.DASHCAM), circuit(Source.REVERSE, 14, Device.CAMERA)));
        assisted("commuter", CarType.COMPACT_FRAME, 0x4C7FB8, "engine_i4 radiator_large front_oval grille_mesh lights_swept bumper_front_smooth hood_flat fenders_smooth door_sculpted "
                        + "windshield_clear roof_hard rear_fastback taillights_bar bumper_rear_smooth skirts_plain mirror_door rim_five_spoke tire_highway seat_cloth dash_digital "
                        + "screen_clip speaker_paper charm_spruce cruise_radar lane_warning park_assist summon_basic",
                List.of());
        assisted("night_freight", CarType.LONG_NOSE_FRAME, 0x22314A, RIG + "engine_long_v8 exhaust_turnout_stacks front_rig grille_rig lights_stacked bumper_front_steel hood_butterfly "
                        + "fenders_sweep door_rig windshield_split roof_hard cab_markers rear_deck sleeper_rack taillights_rig bumper_rear_steel skirts_rig mirror_west_coast "
                        + "rim_spoke_hub tank_saddle_square seat_air_ride wheel_rig dash_rig shifter_truck charm_pearl cruise_radar_long lane_keeping park_assist "
                        + "trim=plaid/plain/22314A/C9A24B/E9DDC4",
                List.of());
        duty("patrol_car", CarType.MIDSIZE_FRAME, 0x17191D, "engine_v8 transmission_auto8 radiator_large pump_high_flow exhaust_dual suspension_lowered brake_sport battery_heavy "
                + "alternator_high front_boxy grille_bars lights_led bumper_front_push hood_flat fenders_smooth door_plain windshield_clear roof_hard rear_notchback "
                + "taillights_block bumper_rear_smooth skirts_plain mirror_door rim_steel#2A2C30 tire_sport dash_digital shifter_column cage_half lightbar_patrol "
                + "siren_rumbler radar_plates graphics_police");
        duty("county_cruiser", CarType.CRUISER_FRAME, 0x2F5D8C, "engine_v8 radiator_large front_shark grille_egg_crate lights_quad bumper_front_chrome hood_dome fenders_smooth "
                + "door_plain windshield_clear roof_hard rear_notchback taillights_round bumper_rear_chrome skirts_plain mirror_chrome rim_hubcap tire_whitewall "
                + "seat_lowback transmission_auto3 shifter_column lightbar_gumball siren_growler radar_gun graphics_police");
        duty("prison_van", CarType.VAN_FRAME, 0x34404F, "engine_diesel_i4 radiator_large front_boxy grille_bars lights_square bumper_front_push hood_flat fenders_clad door_armored "
                + "windshield_tinted roof_hard rear_panel taillights_block bumper_rear_steel skirts_plain mirror_truck rim_steel lightbar_visor siren_electronic "
                + "rescue_cell graphics_police");
        duty("fire_engine", CarType.HAULER_FRAME, 0xC2181C, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical exhaust_dual suspension_heavy brake_air front_boxy "
                + "grille_billet lights_quad bumper_front_fire hood_louvered fenders_flared door_plain windshield_visor roof_hard rear_pumper taillights_bus skirts_steps "
                + "mirror_truck rim_ten_hole#D4D8DE tire_highway tank_long_range seat_captain lightbar_rotators siren_growler pumper_midship gun_deck graphics_fire");
        duty("brush_truck", CarType.PICKUP_FRAME, 0xD2D61F, "engine_v8 radiator_large transmission_heavy drive_four suspension_lift front_boxy grille_mesh lights_square bumper_front_steel "
                + "hood_cowl fenders_clad door_plain windshield_clear roof_hard rear_bed taillights_block bumper_rear_chevron skirts_rock mirror_truck rim_beadlock "
                + "tire_all_terrain seat_lowback lightbar_vee#F22FFF siren_electronic pumper_skid gun_bumper graphics_fire");
        duty("ambulance", CarType.HAULER_FRAME, 0xF1F2EE, "engine_diesel_i6 transmission_auto8 radiator_large pump_mechanical suspension_air brake_air front_boxy grille_split lights_led "
                + "bumper_front_steel hood_flat fenders_smooth door_plain windshield_clear roof_hard rear_ambulance taillights_block bumper_rear_chevron skirts_steps "
                + "mirror_truck rim_ten_hole#D4D8DE tire_highway tank_long_range seat_captain lightbar_patrol#F22FFF siren_two_tone rescue_life_support graphics_rescue");
        duty("wrecker", CarType.HAULER_FRAME, 0xF0A81C, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical exhaust_stacks suspension_heavy front_boxy grille_punched lights_quad "
                + "bumper_front_push hood_louvered fenders_flared door_two_tone windshield_visor roof_hard rear_wrecker taillights_trailer bumper_rear_chevron skirts_steps "
                + "mirror_truck rim_steel tire_highway tank_long_range seat_captain lightbar_tow tow_wheel_lift graphics_tow");
        duty("rotator", CarType.LONG_NOSE_FRAME, 0x1F3F8C, RIG.replace("tow_fifth", "tow_rotator") + "engine_long_v8 exhaust_mitre_stacks front_rig grille_rig lights_pod bumper_front_texas "
                + "hood_cleaners fenders_sweep door_rig windshield_visor roof_hard rear_wrecker taillights_rig bumper_rear_chevron skirts_rig "
                + "mirror_west_coast rim_ten_hole#D4D8DE tank_saddle seat_air_ride wheel_rig dash_rig shifter_eight lightbar_tow graphics_tow");
        duty("rollback", CarType.CABOVER_FRAME, 0xD8481C, RIG.replace("tow_fifth", "tow_wheel_lift") + "engine_big_six exhaust_single_stack front_boxy grille_punched lights_square "
                + "bumper_front_moose door_rig windshield_split roof_hard rear_rollback taillights_rig bumper_rear_chevron skirts_rig mirror_west_coast "
                + "rim_ten_hole#D4D8DE tank_saddle_square seat_air_ride wheel_rig dash_rig shifter_truck lightbar_tow graphics_tow");
        home("camper_van", CarType.VAN_FRAME, 0x5F8F7B, "engine_i4 radiator_large front_round grille_split lights_round bumper_front_split hood_flat fenders_smooth "
                + "door_two_tone windshield_split roof_ribbed rear_panel taillights_round bumper_rear_chrome skirts_boards mirror_chrome roofext_surf rim_hubcap tire_whitewall "
                + "seat_captain wheel_wood dash_wood shifter_lever charm_catcher kitchen_galley bed_platform cupboards_wood awning_canvas#C8553D");
        home("coffee_van", CarType.VAN_FRAME, 0xE9DFC9, "engine_i4 radiator_large front_round grille_waterfall lights_round bumper_front_chrome hood_flat fenders_pontoon "
                + "door_retro windshield_split roof_hard rear_panel taillights_round bumper_rear_chrome skirts_boards mirror_chrome roofext_coffee rim_wire tire_whitewall "
                + "seat_tuck wheel_wood dash_wood shifter_column kitchen_coffee cupboards_fridge#9FC7B4 counter_wood menu_chalk");
        home("taco_truck", CarType.HAULER_FRAME, 0x2A9D8F, HEAVY + "engine_diesel_i6 transmission_heavy exhaust_dual suspension_heavy tire_all_terrain front_boxy grille_bars "
                + "lights_square bumper_front_steel hood_flat fenders_smooth door_plain windshield_visor roof_hard rear_foodbox taillights_trailer bumper_rear_steel skirts_steps "
                + "mirror_truck roofext_taco rim_steel seat_lowback shifter_truck charm_dice kitchen_griddle cupboards_steel counter_awning#E76F51 menu_lit");
        home("truck_camper", CarType.PICKUP_FRAME, 0x9A5B32, "engine_v8 radiator_large transmission_heavy drive_four suspension_leaf front_retro grille_egg_crate lights_round "
                + "bumper_front_steel hood_scoop fenders_pontoon door_wood windshield_visor roof_hard rear_camper taillights_trailer bumper_rear_steel skirts_boards mirror_truck "
                + "rim_steel tire_all_terrain seat_lowback shifter_truck charm_horseshoe kitchen_stove bed_canopy awning_tiki");
        home("skoolie", CarType.SCHOOL_BUS_FRAME, 0x3E7CB1, BUS + "engine_diesel_i6 front_bus grille_bars lights_round bumper_front_bus hood_flat fenders_smooth door_school "
                + "windshield_split roof_ribbed roofext_kayak rear_school taillights_bus bumper_rear_bus skirts_plain mirror_bus rim_bus seat_bus wheel_bus dash_bus shifter_column "
                + "charm_catcher kitchen_full bed_captain cupboards_wood nook_woodstove awning_lights#F2B134");
        home("burger_bus", CarType.COACH_FRAME, 0xC8102E, BUS + "engine_big_six front_coach grille_shutter lights_swept bumper_front_smooth door_coach windshield_panorama roof_hard "
                + "roofext_burger rear_coach taillights_bus bumper_rear_smooth skirts_plain mirror_bus rim_ten_hole#D4D8DE seat_coach wheel_bus dash_bus shifter_column charm_dice "
                + "kitchen_fryer cupboards_fridge#F4F1E6 nook_dinette counter_glass menu_neon");
        trip("overlander", CarType.OFF_ROAD_FRAME, 0xC9B48A, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical drive_four diff_locking suspension_lift front_boxy grille_bars "
                + "lights_rally bumper_front_steel hood_flat fenders_clad door_plain windshield_split roof_hard rear_wagon taillights_trailer bumper_rear_steel skirts_rock mirror_truck "
                + "rim_steel tire_all_terrain seat_cloth dash_basic shifter_truck winch_electric roofext_tent#8A7B52 snorkel_ram cans_spare water_tank_shower drawers_slide");
        trip("desert_rig", CarType.PICKUP_FRAME, 0xB9774A, "engine_v8 radiator_desert transmission_heavy drive_four suspension_lift front_boxy grille_egg_crate lights_square bumper_front_steel "
                + "hood_louvered fenders_flared door_two_tone windshield_visor roof_hard rear_bed taillights_block bumper_rear_steel skirts_rock mirror_truck rim_beadlock tire_all_terrain "
                + "seat_lowback shifter_truck charm_creeper roofext_family#D9C08A snorkel_cyclone cans_four water_tank_bladder drawers_tools");
        trip("adventure_van", CarType.VAN_FRAME, 0x35566B, "engine_diesel_i4 pump_mechanical transmission_auto8 radiator_large drive_four suspension_lift front_boxy grille_mesh lights_led "
                + "bumper_front_steel hood_flat fenders_clad door_plain windshield_tinted roof_hard rear_panel taillights_tall bumper_rear_steel skirts_steps mirror_truck rim_beadlock "
                + "tire_all_terrain seat_captain dash_digital shifter_lever roofext_hardshell snorkel_stainless cans_rear water_tank_steel drawers_chef");
        trip("river_runner", CarType.OFF_ROAD_FRAME, 0x4C6B4A, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical exhaust_stacks drive_four diff_locking suspension_lift "
                + "front_retro grille_billet lights_round bumper_front_steel hood_flat fenders_wide door_armored windshield_clear roof_hard rear_panel taillights_round bumper_rear_steel "
                + "skirts_rock mirror_truck rim_steel tire_mud seat_bomber shifter_truck charm_axolotl winch_rope roofext_wedge snorkel_tall water_tank_under drawers_fridge");
        trip("dirtbag_wagon", CarType.MIDSIZE_FRAME, 0x8C9A5B, "engine_i4 front_boxy grille_bars lights_quad bumper_front_chrome hood_flat fenders_smooth door_wood windshield_clear roof_ribbed "
                + "rear_wagon taillights_tall bumper_rear_chrome skirts_plain mirror_chrome rim_hubcap seat_lowback shifter_column charm_catcher roofext_tarp snorkel_drainpipe cans_crate "
                + "water_tank_shower drawers_chuck");
        service("service_truck", CarType.PICKUP_FRAME, 0xF1F2EE, "engine_v8 radiator_large battery_heavy alternator_high transmission_heavy drive_four suspension_leaf front_boxy grille_bars lights_square "
                + "bumper_front_push hood_flat fenders_smooth door_plain windshield_clear roof_hard rear_service taillights_block bumper_rear_steel skirts_boards mirror_truck rim_steel "
                + "tire_all_terrain seat_lowback shifter_column lightbar_visor crane_electric partsdrawer_cabinet workbench_fold shoppower_compressor fluids_both worklight_scene graphics_mechanic");
        service("shade_tree", CarType.PICKUP_FRAME, 0x4F8A7C, "engine_i6 radiator_large transmission_manual4 suspension_leaf front_retro grille_egg_crate lights_round bumper_front_chrome hood_scoop "
                + "fenders_pontoon door_two_tone windshield_split roof_hard rear_service taillights_round bumper_rear_chrome skirts_boards mirror_chrome rim_hubcap tire_whitewall "
                + "seat_lowback wheel_wood dash_wood shifter_truck charm_horseshoe crane_davit partsdrawer_chest workbench_fold shoppower_welder fluids_lube worklight_balloon");
        service("field_mechanic", CarType.HAULER_FRAME, 0xE8701A, HEAVY + "engine_diesel_i6 transmission_heavy alternator_high battery_heavy exhaust_stacks suspension_heavy front_boxy grille_punched "
                + "lights_quad bumper_front_push hood_louvered fenders_flared door_plain windshield_visor roof_hard rear_rollup taillights_trailer bumper_rear_chevron skirts_steps mirror_truck "
                + "rim_ten_hole#D4D8DE tank_long_range seat_captain shifter_truck lightbar_tow crane_knuckle partsdrawer_wall workbench_machinist shoppower_combo fluids_fuel worklight_mast "
                + "graphics_mechanic");
        service("night_shift", CarType.CABOVER_FRAME, 0x24364F, HEAVY + "transmission_13_speed engine_big_six alternator_high battery_heavy exhaust_single_stack front_boxy grille_punched lights_square "
                + "bumper_front_moose door_rig windshield_split roof_hard rear_rollup taillights_rig bumper_rear_chevron skirts_rig mirror_west_coast rim_ten_hole#D4D8DE tank_saddle_square "
                + "seat_air_ride wheel_rig dash_rig shifter_truck crane_telescopic partsdrawer_bins workbench_machinist shoppower_rotary fluids_both worklight_balloon graphics_mechanic");
        wild("rock_crawler", CarType.OFF_ROAD_FRAME, 0xE8A21C, "engine_v6 transmission_heavy radiator_large drive_crawler diff_air suspension_crawler steering_quick brake_sport "
                + "front_boxy grille_bars lights_round bumper_front_tube hood_cutout fenders_flared door_tube windshield_race roof_open cage_full rear_tube taillights_round "
                + "bumper_rear_tube skirts_rock mirror_race rim_beadlock tire_crawler seat_race wheel_sport dash_digital winch_rope lightbar_led");
        wild("mud_truck", CarType.PICKUP_FRAME, 0x2C5E8F, "engine_big_v8 transmission_heavy radiator_large intake_cold_air exhaust_stacks drive_four diff_welded suspension_lift "
                + "front_retro grille_billet lights_quad bumper_front_steel hood_scoop fenders_flared door_two_tone windshield_visor roof_hard cage_bar rear_bed "
                + "taillights_block bumper_rear_steel skirts_rock mirror_truck roofext_lightbar rim_beadlock tire_mud winch_electric");
        weathered("snow_wagon", CarType.MIDSIZE_FRAME, 0x2F6DA8, "engine_i6 radiator_large battery_heavy drive_all front_boxy grille_bars lights_quad bumper_front_steel hood_flat "
                + "fenders_clad door_wood windshield_clear roof_ribbed rear_wagon taillights_tall bumper_rear_steel skirts_plain mirror_door roofext_ski rim_steel tire_snow "
                + "seat_lowback climate_heater wiper_winter trim=plaid/plain/8C2F2A/2C3440/E8DEC8");
        weathered("desert_cruiser", CarType.CRUISER_FRAME, 0xD9B27C, "engine_v8 radiator_desert front_shark grille_waterfall lights_quad bumper_front_chrome hood_louvered "
                + "fenders_smooth door_two_tone windshield_visor roof_hard rear_notchback taillights_fin bumper_rear_chrome skirts_plain mirror_chrome rim_hubcap "
                + "tire_all_terrain seat_tuck transmission_auto3 shifter_column climate_swamp wiper_chrome trim=cloth/pleats/B8703A/E9D7B0/F6ECD2");
        weathered("ice_road_truck", CarType.LONG_NOSE_FRAME, 0x7D8A96, RIG + "engine_long_v8 drive_four exhaust_turnout_stacks front_rig grille_rig lights_stacked bumper_front_moose "
                + "hood_butterfly fenders_sweep door_rig windshield_split roof_hard cab_markers rear_deck sleeper_rack taillights_rig bumper_rear_steel skirts_rig "
                + "mirror_west_coast rim_spoke_hub tank_saddle_square seat_air_ride wheel_rig dash_rig shifter_truck climate_auto wiper_heavy tire_snow");
        electric("silent_runner", CarType.SPORT_FRAME, 0x1F6F78, "engine_electric_dual transmission_single drive_all diff_limited suspension_coilover brake_ceramic radiator_large "
                + "pack_skateboard module_race bms_race cooler_chiller port_ring front_wedge grille_closed lights_slant bumper_front_smooth hood_vented fenders_wide "
                + "door_sculpted windshield_tinted roof_glass rear_fastback taillights_bar bumper_rear_smooth skirts_sport spoiler_active mirror_camera rim_turbofan "
                + "tire_sport seat_sport wheel_yoke dash_digital underglow_neon#3AF0D0 trim=leather/plain/E8ECEE/1B1E22/3AF0D0",
                engine("block_electric_dual", Grade.RACE, 0x1F6F78, "windings_hairpin rotor_carbon inverter_carbide jacket_oil"));
        electric("plug_in_wagon", CarType.MIDSIZE_FRAME, 0x7C9A5E, "engine_i4 alternator_hybrid assist_axle hybrid_plugin port_home drive_front front_oval grille_shutter lights_swept "
                + "bumper_front_smooth hood_flat fenders_smooth door_sculpted windshield_clear roof_hard rear_wagon taillights_bar bumper_rear_smooth skirts_plain mirror_door "
                + "roofext_solar rim_five_spoke seat_cloth dash_digital charm_spruce", null);
        electric("long_way_round", CarType.OFF_ROAD_FRAME, 0xD8C49A, "engine_electric_dual transmission_single drive_four diff_locking suspension_lift radiator_large pack_floor "
                + "module_iron bms_smart cooler_plate port_fast generator_twin front_boxy grille_punched lights_rally bumper_front_steel hood_louvered fenders_clad door_plain "
                + "windshield_split roof_high rear_panel taillights_tall bumper_rear_steel skirts_rock mirror_truck roofext_solar rim_beadlock tire_all_terrain seat_cloth "
                + "dash_basic winch_electric", null);
        geared("quick_shift", CarType.COMPACT_FRAME, 0xF2701D, "turbo_twin intake_cold_air pump_high_flow ignition_race radiator_race battery_heavy exhaust_titanium tips_titanium suspension_coilover "
                        + "steering_quick brake_ceramic front_round grille_mesh lights_swept bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_carbon "
                        + "rear_fastback taillights_round bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_forged#2A2C31 tire_slick seat_race cage_bar wheel_sport dash_race "
                        + "shifter_short gauges_pillar trim=suede/plain/1D1F24/1D1F24/F2701D",
                "ecu_race", 50, 2, 60, 2,
                engine("block_i4", Grade.RACE, 0x2A2C31, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve cam_sport valves_titanium timing_gears oil_pan_deep "
                        + "covers_finned flywheel_light"),
                Cases.cut(geared("gearcase_dog", Grade.RACE, "gear_straight synchro_dog gearbearings_ceramic gearshafts_billet gearcover_finned clutch_twin pressureplate_race"), 18, 23, 27, 30, 33, 35),
                geared("driveline_all", Grade.RACE, "propshaft_carbon joints_cv transfer_planetary"),
                Cases.cut(geared("axlehousing_aluminum", Grade.RACE, "carrier_clutch ringpinion_race axleshafts_drilled diffcover_girdle"), 10));
        geared("long_legs", CarType.CRUISER_FRAME, 0x1D2F4F, "intake_cold_air pump_high_flow radiator_large exhaust_dual suspension_lowered brake_sport front_shark grille_waterfall lights_quad "
                        + "bumper_front_chrome hood_cowl fenders_smooth door_two_tone windshield_clear roof_hard rear_fastback taillights_fin bumper_rear_chrome skirts_plain mirror_chrome "
                        + "rim_smoothie tire_highway seat_leather wheel_wood dash_wood shifter_gated gauges_triple trim=leather/ribs/6E4A2C/6E4A2C/E9DDC4",
                "ecu_standalone", 0, 0, 0, 0,
                engine("block_v8", Grade.SPORT, 0x2A5096, "crank_forged rods_forged pistons_high gasket_steel heads_aluminum cam_torque covers_finned"),
                Cases.cut(geared("gearcase_6", Grade.SPORT, "gear_wide synchro_carbon gearbearings_roller gearshafts_alloy gearcover_finned clutch_kevlar pressureplate_heavy"), 16, 21, 26, 31, 35, 38),
                geared("driveline_rear", Grade.SPORT, "propshaft_chromoly joints_cv"),
                Cases.cut(geared("axlehousing_iron", Grade.SPORT, "carrier_helical ringpinion_wide axleshafts_chromoly diffcover_girdle"), 13));
        geared("stump_puller", CarType.PICKUP_FRAME, 0x3C5A3A, "turbo_single pump_high_flow radiator_large battery_heavy exhaust_stacks suspension_lift front_boxy grille_punched lights_quad "
                        + "bumper_front_steel hood_dome fenders_clad door_plain windshield_visor roof_high rear_bed taillights_block bumper_rear_steel skirts_rock mirror_truck rim_beadlock "
                        + "tire_mud seat_cloth wheel_chain dash_basic shifter_truck gauges_under winch_electric",
                "ecu_standalone", 20, 0, 0, 2,
                engine("block_diesel_i6", Grade.SPORT, 0xB29848, "crank_forged rods_forged pistons_diesel_forged gasket_copper cam_torque timing_gears oil_pan_deep"),
                Cases.cut(geared("gearcase_heavy", Grade.SPORT, "gear_wide synchro_brass gearbearings_roller gearshafts_billet gearcover_stamped clutch_ceramic pressureplate_race"), 12, 15, 18, 21, 25, 29, 33, 36),
                geared("driveline_four", Grade.SPORT, "propshaft_chromoly joints_heavy transfer_crawler"),
                Cases.cut(geared("axlehousing_heavy", Grade.SPORT, "carrier_locker ringpinion_wide axleshafts_chromoly diffcover_girdle"), 8));
        setUp("canyon_carver", CarType.SPORT_FRAME, 0x1F7A4D, "engine_v6 intake_cold_air pump_high_flow radiator_race exhaust_titanium transmission_sequential diff_limited "
                        + "suspension_multilink springs_sport shocks_race sway_bar_blade steering_ratio brake_ceramic front_shark grille_mesh lights_swept bumper_front_sport hood_vented "
                        + "fenders_wide door_sculpted windshield_tinted roof_carbon rear_fastback taillights_round bumper_rear_sport skirts_sport spoiler_lip mirror_race rim_forged#C9A24B "
                        + "tire_sport seat_race wheel_sport dash_race shifter_gated trim=suede/plain/1D1F24/1D1F24/C9A24B",
                "", wheels(-17, -1, 5), wheels(-14, 2, 0), -1, -1, -3, -3, 1, 2);
        setUp("lock_to_lock", CarType.COMPACT_FRAME, 0x7B3FA0, "engine_rotary turbo_single intake_cold_air pump_high_flow radiator_race exhaust_straight transmission_manual6 diff_welded drive_rear "
                        + "suspension_arms springs_sport shocks_adjustable sway_bar_rear steering_angle brake_sport front_round grille_mesh lights_square bumper_front_sport hood_vented "
                        + "fenders_flared door_sculpted windshield_race roof_hard rear_fastback taillights_smoked bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_turbofan#F2F0E6 "
                        + "tire_sport seat_race cage_full wheel_sport dash_race shifter_short",
                "springs_race", wheels(-35, -2, 8), wheels(-5, 2, 0), -2, -1, -1, 1, 0, 0);
        setUp("knock_kneed", CarType.MIDSIZE_FRAME, 0xE7B7C8, "engine_i4 exhaust_dual suspension_stance springs_race shocks_adjustable sway_bar_steel front_wedge grille_closed lights_slant "
                        + "bumper_front_smooth hood_flat fenders_wide door_sculpted windshield_tinted roof_glass rear_notchback taillights_bar bumper_rear_smooth skirts_sport spoiler_lip "
                        + "mirror_door rim_forged#D8DCE2 tire_highway seat_sport wheel_sport dash_digital underglow_neon#FF7FB2 trim=leather/diamonds/F4EEF0/F4EEF0/E7B7C8",
                "", wheels(-110, 0, 0), wheels(-120, 0, 0), -3, -3, 3, 3, 0, 0);
        setUp("whoop_runner", CarType.PICKUP_FRAME, 0xE4572E, "engine_big_v8 intake_cold_air pump_high_flow transmission_heavy radiator_large exhaust_dual drive_rear diff_locking "
                        + "suspension_arms springs_long shocks_bypass sway_bar_steel steering_quick brake_sport front_boxy grille_punched lights_rally bumper_front_tube hood_scoop fenders_flared "
                        + "door_plain windshield_visor roof_hard cage_bar rear_bed taillights_block bumper_rear_tube skirts_rock mirror_race rim_beadlock tire_all_terrain seat_rally "
                        + "wheel_sport dash_digital roofext_lightbar",
                "suspension_four_link", wheels(-5, 2, 4), wheels(0, 0, 0), 3, 4, 1, 1, 0, 0);
        light("carbon_copy", CarType.SPORT_FRAME, 0xECE8DC, "engine_v8 intake_cold_air pump_high_flow radiator_race exhaust_titanium transmission_sequential diff_limited suspension_coilover "
                        + "brake_ceramic front_shark grille_closed lights_slant bumper_front_split hood_scoop fenders_wide door_sculpted windshield_tinted roof_hard rear_fastback "
                        + "taillights_smoked bumper_rear_split skirts_sport spoiler_whale mirror_race rim_mesh#1B1C1F tire_sport seat_race wheel_sport dash_race shifter_gated "
                        + "trim=suede/plain/1D1F24/1D1F24/ECE8DC",
                Composite.CARBON, PartKind.FRONT, PartKind.FENDERS, PartKind.REAR);
        light("gold_standard", CarType.PICKUP_FRAME, 0x23262B, "engine_big_v8 intake_cold_air pump_high_flow radiator_large exhaust_dual transmission_heavy drive_four suspension_heavy "
                        + "brake_sport front_boxy grille_punched lights_rally bumper_front_tube hood_louvered fenders_flared door_plain windshield_visor roof_hard cage_bar rear_bed "
                        + "taillights_block bumper_rear_tube skirts_boards mirror_door rim_beadlock#C9A24B tire_all_terrain seat_rally wheel_sport dash_digital",
                Samples.ARAMID, PartKind.FRONT, PartKind.REAR, PartKind.DOOR);
        light("featherweight_racer", CarType.SUPERBIKE_FRAME, 0x1D2B5E, "fork_upside_down clamps_billet swingarm_race bars_clip_on clocks_digital lamp_led mudguard_sport tank_sport saddle_sport "
                        + "tail_cowl brakelight_led engine_inline_four gearbox_race intake_ram_air ignition_mapped pipes_race chain_gold sprocket_short rim_bike_race tire_bike_sport "
                        + "brake_bike_radial pegs_rearset battery_bike_lithium pump_bike fairing_race radiator_bike_large mirror_bike_sport",
                Samples.HYBRID.withCoat(net.minecraft.world.item.DyeColor.BLUE, false));
        braked("late_braker", CarType.SPORT_FRAME, 0xD9DCE0, "engine_v8 intake_cold_air pump_high_flow radiator_race exhaust_titanium transmission_sequential diff_limited suspension_coilover "
                        + "front_shark grille_mesh lights_swept bumper_front_attack hood_vented fenders_wide door_sculpted windshield_tinted roof_carbon rear_fastback taillights_bar bumper_rear_attack "
                        + "skirts_sport spoiler_gt mirror_race rim_forged#2A2C31 tire_slick seat_race cage_full wheel_sport dash_race shifter_gated bias_pedals",
                BrakeDesign.Preset.TRACK_DAY.design.withName("LATE").withHat(DyeColor.BLACK), 0xE8C02A, BrakeDesign.Preset.TRACK_DAY.design.withName("LATE").withHat(DyeColor.BLACK).withSize(2).withCaliper(BrakeDesign.Caliper.FOUR), 0xE8C02A);
        braked("downhill_run", CarType.COMPACT_FRAME, 0x2F6FB0, "engine_i4 turbo_single intake_cold_air radiator_large exhaust_dual transmission_manual6 suspension_multilink springs_sport shocks_gas drive_front front_wedge grille_mesh lights_slant "
                        + "bumper_front_sport hood_scoop fenders_flared door_sculpted windshield_visor roof_hard rear_wagon taillights_smoked bumper_rear_sport skirts_sport spoiler_lip mirror_door "
                        + "rim_five_spoke#E9E4D4 tire_sport seat_sport wheel_sport dash_digital bias_knob",
                BrakeDesign.Preset.MOUNTAIN.design.withFace(BrakeDesign.Face.BOTH).withVents(BrakeDesign.Vents.CURVED).withName("DOWNHILL").withLetters(DyeColor.WHITE), 0xF07A1E,
                BrakeDesign.Preset.MOUNTAIN.design.withSize(1), 0xF07A1E);
        braked("show_stopper", CarType.CRUISER_FRAME, 0x3A1048, "engine_big_v8 intake_carburetors pump_high_flow radiator_large exhaust_dual transmission_manual5 suspension_lowered front_retro grille_bars lights_quad "
                        + "bumper_front_chrome hood_scoop fenders_wide door_plain windshield_tinted roof_hard rear_fastback taillights_tall bumper_rear_chrome skirts_plain mirror_chrome "
                        + "rim_five_spoke#D7B25A tire_sport seat_leather wheel_wood dash_wood bias_antilock",
                BrakeDesign.Preset.CERAMICS.design.withName("SHOWTIME").withLetters(DyeColor.YELLOW).withHat(DyeColor.PURPLE), 0x8E4FD0, BrakeDesign.Preset.CERAMICS.design.withSize(2).withCaliper(BrakeDesign.Caliper.FOUR).withName("SHOWTIME").withLetters(DyeColor.YELLOW).withHat(DyeColor.PURPLE), 0x8E4FD0);
        dashed("grand_occasion", CarType.CRUISER_FRAME, 0x5A1620, "engine_v12 intake_cold_air pump_high_flow radiator_large battery_heavy exhaust_dual tips_chrome transmission_auto8 suspension_coilover brake_sport "
                        + "front_retro grille_bars lights_quad bumper_front_chrome hood_louvered fenders_smooth door_plain windshield_clear roof_hard rear_notchback taillights_round bumper_rear_chrome "
                        + "skirts_plain mirror_chrome rim_wire tire_whitewall seat_leather wheel_banjo climate_auto trim=leather/pleats/641A20/641A20/EDE2C6",
                com.reiko.cars.dashboard.DashPreset.GRAND_TOURER.design.draft().named("Grand Occasion").done(), List.of());
        dashed("after_dark", CarType.SPORT_FRAME, 0x17181C, "engine_i6 turbo_twin intake_cold_air pump_high_flow radiator_race battery_heavy alternator_high exhaust_titanium transmission_sequential diff_limited "
                        + "suspension_coilover brake_ceramic front_shark grille_closed lights_slant bumper_front_split hood_vented fenders_wide door_sculpted windshield_tinted roof_hard rear_fastback "
                        + "taillights_bar bumper_rear_split skirts_sport spoiler_lip mirror_race rim_mesh#D63CBE tire_sport seat_sport wheel_yoke shifter_short speaker_component climate_ac fuse_relay "
                        + "underglow_neon#D63CBE glight_strobe horn_twin camera_night trim=suede/diamonds/17131F/2A1030/D63CBE",
                com.reiko.cars.dashboard.DashPreset.NEON.design.draft().named("After Dark").done(),
                List.of(circuit(Source.REVERSE, 14, Device.CAMERA), circuit(Source.HORN_BUTTON, 1, Device.HORN), circuit(Source.SWITCH_1, 2, Device.UNDERGLOW), circuit(Source.SWITCH_2, 3, Device.LIGHTS),
                        circuit(Source.SWITCH_3, 4, Device.HAZARDS).withFlash(true)),
                "Glow", "Strobe", "Party");
        dashed("long_way_home", CarType.HAULER_FRAME, 0x6C6C34, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical drive_four diff_locking exhaust_stacks suspension_lift battery_heavy "
                        + "alternator_high front_boxy grille_billet lights_rally bumper_front_tube hood_louvered fenders_clad door_armored windshield_visor roof_hard rear_bed taillights_block "
                        + "bumper_rear_tube skirts_rock mirror_truck rim_beadlock tire_mud seat_cloth wheel_rig climate_heater lightbar_led winch_electric fuse_blade horn_air smoke_fog glight_rock#FF8A1E "
                        + "trim=cloth/plain/6C6C34/35383E/C79A62",
                com.reiko.cars.dashboard.DashPreset.TRAIL_BOSS.design.draft().named("Long Way Home").done(),
                List.of(circuit(Source.HORN_BUTTON, 11, Device.HORN), circuit(Source.SWITCH_1, 1, Device.LIGHTS), circuit(Source.SWITCH_2, 4, Device.LIGHT_BAR), circuit(Source.SWITCH_3, 0, Device.SMOKE)),
                "Rocks", "Roof", "Fog");
        sprung("spring_break", CarType.ROADSTER_FRAME, 0x2FB7A8, "engine_flat4 intake_cold_air pump_high_flow exhaust_dual transmission_manual5 diff_limited suspension_arms sway_bar_steel brake_sport front_bug "
                        + "lights_round bumper_front_chrome hood_flat fenders_pontoon door_retro windshield_low roof_open rear_fastback taillights_round bumper_rear_chrome mirror_chrome rim_wire#F2F0E6 "
                        + "tire_whitewall seat_leather wheel_wood dash_wood shifter_short trim=leather/plain/F4EBD6/F4EBD6/2FB7A8",
                Clicks.NONE, Clicks.NONE, SpringPreset.MAGIC_CARPET.design, SpringPreset.SUNDAY_BEST.design);
        sprung("shock_value", CarType.SPORT_FRAME, 0x2456C8, "engine_v8 intake_cold_air pump_high_flow radiator_race exhaust_titanium transmission_sequential diff_limited suspension_multilink sway_bar_blade "
                        + "steering_quick brake_ceramic front_shark grille_mesh lights_swept bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_hard rear_fastback taillights_round "
                        + "bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_forged#F2F0E6 tire_sport seat_race wheel_sport dash_race shifter_gated",
                Clicks.NONE, Clicks.NONE, SpringPreset.CORNER_CARVER.design, SpringPreset.HOT_LAP.design);
        sprung("bounce_house", CarType.PICKUP_FRAME, 0xF2A21B, "engine_v8 intake_cold_air pump_high_flow transmission_heavy radiator_large exhaust_dual drive_four diff_locking suspension_arms sway_bar_steel "
                        + "steering_quick brake_sport front_boxy grille_punched lights_rally bumper_front_tube hood_scoop fenders_flared door_plain windshield_visor roof_hard rear_bed taillights_block "
                        + "bumper_rear_tube skirts_rock mirror_race rim_beadlock#24272C tire_all_terrain seat_rally wheel_sport dash_digital",
                Clicks.NONE, Clicks.NONE, SpringPreset.TIPTOE.design.with(com.reiko.cars.springs.Pick.WIRE, 11).with(com.reiko.cars.springs.Pick.COLOR, com.reiko.cars.dashboard.DashColor.ORANGE), SpringPreset.DUNE_TUNE.design);
        sprung("fork_lift", CarType.ADVENTURE_FRAME, 0x2F6FB0, "swingarm_linkage bars_motocross clocks_digital lamp_twin mudguard_motocross tank_sport saddle_touring tail_loop brakelight_led engine_parallel_twin "
                        + "gearbox_6 ignition_mapped pipes_scrambler chain_gold rim_bike_fat_spoke tire_bike_dual_sport brake_bike_twin pegs_serrated pump_bike fairing_beak radiator_bike_large guard_skid_plate "
                        + "panel_mesh mirror_bike_round",
                Clicks.NONE, Clicks.NONE, SpringPreset.HANG_TIME.design, SpringPreset.BIG_AIR.design);
        sprung("fork_in_the_road", CarType.CHOPPER_FRAME, 0x5A1E7A, "clamps_chrome bars_ape clocks_single lamp_bates mudguard_blade tank_teardrop saddle_king_queen tail_bobbed brakelight_tombstone engine_big_vtwin "
                        + "intake_teardrop ignition_points pipes_drag pump_bike rim_bike_wire tire_bike_whitewall pegs_forward sissy_tall mirror_bike_teardrop panel_oil_tank",
                Clicks.NONE, Clicks.NONE, SpringPreset.LONG_SHOT.design);
        sprung("spring_chicken", CarType.CAFE_FRAME, 0xF3C53C, "clamps_billet swingarm_dual bars_clubman clocks_twin lamp_round mudguard_blade tank_cafe saddle_cafe tail_cowl brakelight_round intake_trumpets "
                        + "pipes_fishtail pegs_rearset panel_number mirror_bike_bar_end rim_bike_wire#C9A24B tire_bike_sport",
                Clicks.NONE, Clicks.NONE, SpringPreset.GOLD_RUSH.design, SpringPreset.BANANA.design);
        held("old_flame", CarType.ROADSTER_FRAME, 0x8E1F2B, "engine_i6 transmission_manual4 radiator_large front_oval grille_waterfall lights_round bumper_front_chrome hood_louvered fenders_pontoon door_retro "
                        + "windshield_split roof_open rear_boat taillights_round bumper_rear_chrome skirts_boards mirror_chrome exhaust_dual tips_fishtail rim_wire tire_whitewall seat_leather dash_wood gauges_nixie "
                        + "trim=leather/pleats/7A4A2A/7A4A2A/F0E2C2",
                GripPreset.GENTLEMAN.design.with(Choice.STUFF, Stuff.MAHOGANY).with(Choice.SPOKES_STUFF, Stuff.BRASS).with(Choice.EMBLEM, 1).named("Old Flame"),
                GripPreset.OLD_TIMER.design.with(Choice.KNOB_STUFF, Stuff.MAHOGANY).with(Choice.LEVER, 4).named("Old Flame"));
        held("white_knuckles", CarType.COMPACT_FRAME, 0xF2F3EE, "engine_i4 turbo_single intake_cold_air radiator_race pump_high_flow transmission_manual6 diff_limited suspension_coilover brake_sport "
                        + "exhaust_titanium front_round grille_mesh lights_square bumper_front_split hood_scoop fenders_flared door_sculpted windshield_clear roof_hard rear_fastback taillights_round bumper_rear_sport "
                        + "skirts_sport spoiler_lip mirror_race rim_mesh#E8B21C tire_sport drive_front seat_race cage_half trim=suede/ribs/1C1D21/1C1D21/E8B21C",
                GripPreset.TRACK_DAY.design.with(Choice.COLOR_B, com.reiko.cars.dashboard.DashColor.YELLOW).with(Choice.THREAD, com.reiko.cars.dashboard.DashColor.YELLOW).with(Choice.HUB_COLOR, com.reiko.cars.dashboard.DashColor.BLACK)
                        .with(Choice.JOB_1, com.reiko.cars.dashboard.Job.HAZARDS).named("White Knuckles"),
                GripPreset.SHORT_THROW.design.with(Choice.KNOB_INK, com.reiko.cars.dashboard.DashColor.YELLOW).named("White Knuckles"));
        held("hands_full", CarType.LONG_NOSE_FRAME, 0x2C5E4A, RIG + "engine_long_v8 exhaust_mitre_stacks front_rig grille_rig lights_pod bumper_front_texas hood_cleaners fenders_sweep door_rig windshield_visor roof_hard "
                        + "cab_markers rear_deck sleeper_show taillights_rig bumper_rear_chrome skirts_rig mirror_west_coast rim_ten_hole#D4D8DE tank_saddle seat_air_ride dash_rig trim=leather/buttons/2C5E4A/2C5E4A/E3C98A",
                GripPreset.LONG_HAUL.design.with(Choice.STUFF, Stuff.CHERRY).with(Choice.BUTTONS, 2).with(Choice.JOB_0, com.reiko.cars.dashboard.Job.HORN).with(Choice.JOB_1, com.reiko.cars.dashboard.Job.HAZARDS)
                        .with(Choice.JOB_2, com.reiko.cars.dashboard.Job.CRUISE).with(Choice.JOB_3, com.reiko.cars.dashboard.Job.WIPERS).named("Hands Full"),
                GripPreset.HEAVYWEIGHT.design.with(Choice.LEVER, 7).with(Choice.LEAN, 2).with(Choice.BOOT, Choice.BELLOWS).with(Choice.BASE, Choice.PLATE).named("Hands Full"));
        // Three with seats of their own: one to be strapped into, one to share, and one for whoever's in charge.
        seated("hot_seat", CarType.HOT_ROD_FRAME, 0xE2571E, "engine_big_v8 supercharger_roots intake_stacks pump_high_flow radiator_race ignition_race battery_heavy exhaust_zoomies transmission_sequential diff_limited "
                        + "suspension_coilover brake_sport front_retro grille_mesh lights_round bumper_front_tube hood_cutout fenders_cycle door_tube windshield_low roof_open rear_tube taillights_round bumper_rear_tube "
                        + "skirts_plain mirror_race rim_mesh#2A2C31 tire_slick cage_half#2A2C31 wheel_sport dash_race shifter_gated",
                SeatPreset.LAP_RECORD.design.with(Pick.INSERT, 0xE2571E).with(Pick.THREAD, 0xE2571E));
        seated("love_seat", CarType.CRUISER_FRAME, 0xF3EDE4, "engine_v8 pump_high_flow radiator_large battery_heavy exhaust_dual tips_chrome transmission_auto3 suspension_lowered front_retro grille_waterfall lights_quad "
                        + "bumper_front_chrome hood_flat fenders_smooth door_two_tone windshield_clear roof_open rear_notchback taillights_fin bumper_rear_chrome skirts_plain mirror_chrome rim_wire tire_whitewall "
                        + "wheel_banjo dash_wood shifter_column charm_dice trim=leather/pleats/C2274A/C2274A/F6D9D0",
                SeatPreset.BOULEVARD.design.with(Pick.MAIN, 0xC2274A).with(Pick.INSERT, 0xD43A5C).with(Pick.THREAD, 0xF6D9D0).with(Pick.PIPING_COLOR, 0xF6D9D0).stamped("heart", Pick.BEHIND, 0xF6D9D0));
        seated("seat_of_power", CarType.LIMO_FRAME, 0x2B1140, "stretch=24 engine_v8 intake_carburetors pump_high_flow radiator_large battery_heavy transmission_auto8 suspension_air front_boxy grille_waterfall lights_quad bumper_front_chrome "
                        + "hood_flat fenders_smooth door_plain windshield_tinted roof_hard rear_notchback taillights_fin bumper_rear_chrome skirts_boards mirror_chrome rim_forged#D2A548 tire_sport wheel_wood dash_wood "
                        + "shifter_column charm_disco underglow_neon#8A3FD0 tank_long_range trim=velvet/buttons/4A1A6E/5E2688/E8C050", SeatPreset.THRONE.design);
        // Three with bars somebody bent: one for something that sings, one for swinging from, and one that's all bones.
        caged("gilded_cage", CarType.CRUISER_FRAME, 0x7A1430, "engine_v8 pump_high_flow radiator_large battery_heavy exhaust_dual tips_chrome transmission_auto3 suspension_lowered front_retro grille_waterfall lights_quad "
                        + "bumper_front_chrome hood_flat fenders_smooth door_plain windshield_clear roof_open rear_notchback taillights_fin bumper_rear_chrome skirts_plain mirror_chrome rim_wire tire_thin_white "
                        + "seat_tuck wheel_banjo dash_wood shifter_column charm_beads trim=velvet/buttons/7A1430/7A1430/E8C050",
                CagePreset.BIRDCAGE, design -> design.painted(0xD9A92E).named("Gilded"), com.reiko.cars.plating.Plating.POLISHED.withMetal(com.reiko.cars.plating.Plating.Metal.GOLD, com.reiko.cars.plating.Plating.Sheen.MIRROR, 100));
        caged("monkey_bars", CarType.OFF_ROAD_FRAME, 0x2C6FD6, "engine_v6 transmission_heavy radiator_large drive_four diff_locking suspension_lift front_round grille_split lights_round bumper_front_tube hood_flat "
                        + "fenders_wide door_tube windshield_low roof_open rear_bed taillights_round bumper_rear_tube skirts_rock mirror_race rim_beadlock#F2C21C tire_mud seat_bomber wheel_sport shifter_truck gauges_under winch_rope",
                CagePreset.MONKEY_BARS, design -> design, null);
        caged("rib_cage", CarType.HOT_ROD_FRAME, 0x17181B, "engine_big_v8 supercharger_roots intake_stacks pump_high_flow radiator_race ignition_race battery_heavy exhaust_zoomies transmission_sequential diff_limited "
                        + "front_retro grille_bars lights_round bumper_front_tube hood_cutout fenders_cycle door_tube windshield_low roof_open rear_tube taillights_round bumper_rear_tube skirts_plain mirror_race "
                        + "rim_muscle#F1EADB tire_slick seat_lowback wheel_chain dash_race shifter_skull trim=leather/pleats/1D1E22/1D1E22/F1EADB",
                CagePreset.RIBS, design -> design.with(com.reiko.cars.cage.Pick.SIZE, 3), null);
        // Four to be heard coming: one to look into, one that's a room full of speakers, one for slow songs, and one that's mostly a box with a truck under it.
        loud("trunk_show", CarType.LOWRIDER_FRAME, Paint.of(0x5B1E8C, PaintFinish.CANDY, null), "engine_v8 radiator_large transmission_auto3 exhaust_dual battery_heavy alternator_high suspension_lowered front_boulevard "
                        + "grille_tooth lights_quad bumper_front_bullet hood_peaked fenders_skirted door_two_tone windshield_clear roof_hard rear_notchback taillights_triple bumper_rear_chrome mirror_chrome "
                        + "rim_wire tire_thin_white seat_tuck wheel_chain dash_wood shifter_column charm_dice speaker_lit#22D3EE amp_mono trim=velvet/buttons/3A1466/3A1466/B9C6D6",
                BoxPreset.GLASS_HOUSE.design.sized(33, 7, 27).tuned(48.0F).with(BoxChoice.CONE_COLOR, com.reiko.cars.dashboard.DashColor.PURPLE).named("Trunk Show"));
        loud("sub_urban", CarType.VAN_FRAME, 0x2B2D33, "engine_v8 battery_heavy alternator_high radiator_large transmission_auto8 suspension_heavy front_boxy grille_billet lights_square bumper_front_chrome hood_flat "
                        + "fenders_smooth door_plain windshield_tinted roof_hard rear_panel taillights_tall bumper_rear_chrome skirts_boards mirror_truck rim_deep_dish tire_sport seat_captain dash_digital speaker_horn amp_rack",
                BoxPreset.WALL_OF_TENS.design.sized(48, 42, 14).lettered("SUB").with(BoxChoice.INK, com.reiko.cars.dashboard.DashColor.SILVER).named("Sub Urban"));
        loud("parlor_music", CarType.CRUISER_FRAME, 0x5E3A24, "engine_v8 radiator_large battery_heavy transmission_auto3 front_shark grille_waterfall lights_quad bumper_front_chrome hood_dome fenders_smooth door_wood "
                        + "windshield_clear roof_hard rear_wagon taillights_fin bumper_rear_chrome skirts_plain mirror_chrome rim_hubcap tire_whitewall seat_tuck wheel_wood dash_wood shifter_column speaker_component amp_tube "
                        + "trim=leather/buttons/7A4A2A/7A4A2A/E9DDC4",
                BoxPreset.OLD_OAK.design.with(BoxChoice.WOOD, BoxWood.WALNUT).named("Parlor Music"));
        loud("mind_the_windows", CarType.PICKUP_FRAME, 0xE8B21C, "engine_big_v8 radiator_large battery_heavy alternator_high transmission_heavy drive_four suspension_heavy front_boxy grille_billet lights_led bumper_front_steel "
                        + "hood_scoop fenders_flared door_plain windshield_tinted roof_hard rear_flatbed taillights_block bumper_rear_steel skirts_steps mirror_truck rim_beadlock tire_all_terrain seat_race speaker_horn amp_rack",
                BoxPreset.ONE_LOUD_THING.design.named("Mind the Windows"));
        // Three with faces of their own: one that grins, one that's stuck to the road, and one that's been in a few fights.
        kitted("all_smiles", CarType.CRUISER_FRAME, 0xE58FA6, "engine_big_v8 intake_carburetors pump_high_flow radiator_large battery_heavy exhaust_dual tips_chrome transmission_auto3 suspension_lowered brake_sport front_retro "
                        + "lights_quad hood_scoop fenders_smooth door_two_tone windshield_clear roof_hard rear_notchback taillights_fin skirts_plain mirror_chrome rim_muscle#E9E4D4 tire_whitewall seat_tuck "
                        + "wheel_banjo dash_wood shifter_column charm_dice trim=leather/pleats/F2E6E0/F2E6E0/E58FA6",
                KitPreset.SHARK_BITE.design, KitPreset.BIG_CHROME.design, KitPreset.BRIGHT_TAIL.design, KitPreset.ROCKET.design.draft().set(Dial.ACCENT, com.reiko.cars.dashboard.DashColor.RED).done());
        kitted("stuck_to_it", CarType.SPORT_FRAME, 0x1E5AA8, "engine_v8 intake_cold_air pump_high_flow radiator_race battery_heavy exhaust_titanium transmission_sequential diff_limited suspension_coilover brake_ceramic "
                        + "front_shark lights_swept hood_vented fenders_wide door_sculpted windshield_tinted roof_hard rear_fastback taillights_bar skirts_sport mirror_race rim_forged#2A2C31 tire_slick "
                        + "seat_race cage_full wheel_sport dash_race shifter_gated",
                KitPreset.WIDE_MOUTH.design, KitPreset.TRACK_NOSE.design, KitPreset.DIFFUSER.design, KitPreset.TIME_ATTACK.design);
        kitted("rough_customer", CarType.PICKUP_FRAME, 0x5E6B52, "engine_diesel_i6 turbo_single transmission_heavy radiator_large pump_mechanical battery_heavy drive_four diff_locking exhaust_stacks suspension_lift front_boxy "
                        + "lights_round hood_louvered fenders_flared door_armored windshield_visor roof_hard rear_bed taillights_block skirts_rock mirror_truck roofext_lightbar rim_beadlock tire_mud seat_bomber "
                        + "wheel_rig shifter_truck charm_horseshoe",
                KitPreset.SCRAPYARD.design, KitPreset.TRAIL_BOSS.design, KitPreset.WORK_STEP.design);
        // Three whose every panel's been shaped by hand: one that fits like a glove, one nobody's going to paint, and somebody's first go at it.
        SheetMetal steel = SheetMetal.STEEL;
        SheetMetal copper = SheetMetal.COPPER;
        shaped("second_skin", CarType.CRUISER_FRAME, 0x7C1430, false, "engine_big_v8 intake_triple transmission_manual6 radiator_large pump_high_flow battery_heavy exhaust_dual tips_chrome diff_limited suspension_lowered "
                        + "brake_sport front_shark grille_mesh lights_round bumper_front_smooth windshield_tinted rear_notchback taillights_round bumper_rear_smooth skirts_sport mirror_race "
                        + "rim_mesh#C9A24B tire_sport seat_leather wheel_wood dash_wood shifter_gated trim=leather/diamonds/E6DCC4/E6DCC4/7C1430",
                com.reiko.cars.sheet.Samples.spear(steel), com.reiko.cars.sheet.Samples.hips(steel), com.reiko.cars.sheet.Samples.breather(steel), com.reiko.cars.sheet.Samples.bubbles(steel), com.reiko.cars.sheet.Samples.ducktail(steel));
        shaped("pretty_penny", CarType.LOWRIDER_FRAME, copper.bare, true, "engine_v8 intake_carburetors transmission_auto3 radiator_large exhaust_dual tips_chrome suspension_air front_round grille_tube lights_frenched "
                        + "bumper_front_pan windshield_split rear_turtle taillights_teardrop bumper_rear_pan mirror_peep rim_wire#C9A24B tire_thin_white seat_tuck wheel_banjo dash_wood shifter_column "
                        + "charm_dice trim=leather/pleats/5A2A1C/5A2A1C/E9B98A",
                com.reiko.cars.sheet.Samples.bulge(copper), com.reiko.cars.sheet.Samples.flares(copper), com.reiko.cars.sheet.Samples.creased(copper), com.reiko.cars.sheet.Samples.bubbles(copper), com.reiko.cars.sheet.Samples.slots(copper));
        shaped("rough_draft", CarType.COMPACT_FRAME, 0x6F8F9C, true, "engine_i4 transmission_manual4 exhaust_stock front_boxy grille_bars lights_square bumper_front_tube windshield_clear rear_notchback taillights_block "
                        + "bumper_rear_tube mirror_door rim_steel tire_mud seat_cloth charm_dice",
                com.reiko.cars.sheet.Samples.shaky(com.reiko.cars.sheet.Samples.shaker(steel)), com.reiko.cars.sheet.Samples.shaky(com.reiko.cars.sheet.Samples.boxes(steel)), com.reiko.cars.sheet.Samples.shaky(com.reiko.cars.sheet.Samples.riveted(steel)), com.reiko.cars.sheet.Samples.shaky(com.reiko.cars.sheet.Samples.ribs(steel)), com.reiko.cars.sheet.Samples.shaky(com.reiko.cars.sheet.Samples.fins(steel)));
        axled("six_shooter", CarType.PICKUP_FRAME, 0x8C3A1F, "stretch=16 xaxle_drive engine_big_v8 intake_cold_air pump_high_flow radiator_large battery_heavy exhaust_dual tips_chrome transmission_heavy drive_four diff_locking "
                + "suspension_heavy brake_sport front_boxy grille_punched lights_quad bumper_front_steel hood_louvered fenders_flared door_two_tone windshield_visor roof_hard rear_bed taillights_block "
                + "bumper_rear_steel skirts_steps mirror_truck roofext_lightbar rim_beadlock#C9CED6 tire_all_terrain seat_lowback shifter_truck charm_horseshoe tank_long_range trim=leather/pleats/3A2418/8C3A1F/E9D9B8");
        axled("eight_legs", CarType.MULTI_AXLE_FRAME, 0x5B6B4C, "xaxle_portal xaxle_portal steering_heavy_all engine_diesel_i6 turbo_twin transmission_heavy radiator_large pump_mechanical battery_heavy drive_four "
                + "diff_locking suspension_lift front_boxy grille_bars lights_rally bumper_front_steel hood_louvered fenders_flared door_armored windshield_split roof_hard cab_markers rear_camper "
                + "taillights_trailer bumper_rear_steel skirts_steps mirror_truck roofext_rack rim_steel tire_mud tank_long_range seat_bomber shifter_truck charm_creeper snorkel_ram winch_electric");
        axled("hermit_crab", CarType.OFF_ROAD_FRAME, 0xD8572A, "steering_crab engine_diesel_i4 turbo_single transmission_heavy radiator_large pump_mechanical drive_four diff_locking suspension_lift front_round grille_split lights_round "
                + "bumper_front_tube hood_flat fenders_wide door_tube windshield_low roof_open cage_rally#2A2C31 rear_bed taillights_round bumper_rear_tube skirts_rock mirror_truck rim_beadlock#F0E6D2 "
                + "tire_mud seat_crate shifter_truck gauges_under winch_rope");
        axled("parallel_parker", CarType.MICRO_FRAME, 0x35A7C4, "steering_corner engine_electric transmission_single pack_small front_bug grille_closed lights_round bumper_front_smooth hood_flat fenders_smooth door_two_tone "
                + "windshield_clear roof_glass rear_round taillights_round bumper_rear_smooth skirts_plain mirror_door rim_turbofan#F2F2EE seat_cloth dash_digital charm_spruce trim=cloth/ribs/E8EEF0/35A7C4/2A3A44");
        axled("grand_entrance", CarType.LIMO_FRAME, 0xF1EFE8, "stretch=36 xaxle_tag engine_v8 radiator_large transmission_auto8 suspension_air front_boxy grille_waterfall lights_quad bumper_front_chrome hood_flat "
                + "fenders_smooth door_plain windshield_tinted roof_vinyl rear_notchback taillights_fin bumper_rear_chrome skirts_boards mirror_chrome rim_wire tire_whitewall seat_tuck wheel_wood "
                + "dash_wood tank_long_range shifter_column charm_disco underglow_chase#C9A24B trim=velvet/buttons/6A1030/6A1030/E6C770");
        axled("half_dozen", CarType.SPORT_FRAME, 0x2B3A8F, "stretch=12 xaxle_sport@-22 steering_quick engine_v12 intake_stock pump_high_flow radiator_race exhaust_titanium transmission_sequential diff_limited suspension_coilover "
                + "brake_ceramic front_wedge grille_closed lights_popup bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_glass rear_fastback taillights_bar bumper_rear_sport "
                + "skirts_sport spoiler_gt mirror_race rim_forged#D9B45A tire_slick seat_sport wheel_sport dash_race shifter_gated trim=leather/diamonds/E9E4D4/E9E4D4/2B3A8F");
        axled("empty_run_home", CarType.LONG_NOSE_FRAME, 0x5C1F2B, RIG + "xaxle_lift engine_long_v8 exhaust_mitre_stacks front_rig grille_rig lights_stacked bumper_front_texas hood_butterfly fenders_sweep door_rig "
                + "windshield_visor roof_hard cab_markers roofext_horns rear_deck sleeper_rack taillights_rig bumper_rear_chrome skirts_rig mirror_west_coast rim_ten_hole#D4D8DE "
                + "tank_saddle seat_air_ride wheel_rig dash_rig shifter_truck charm_dice trim=leather/biscuits/5C1F2B/D8C9A0/D8C9A0");
        axled("one_more_time", CarType.MONSTER_FRAME, 0x7A2FBF, "stretch=36 xaxle_beam steering_heavy_all engine_big_v8 supercharger_roots intake_stacks transmission_heavy pump_high_flow radiator_race exhaust_straight tips_megaphone "
                + "drive_four diff_locking tank_long_range suspension_monster brake_sport front_retro grille_egg_crate lights_quad bumper_front_tube hood_cutout fenders_wide door_two_tone windshield_visor "
                + "roof_hard rear_bed taillights_block bumper_rear_tube skirts_rock mirror_truck cage_show roofext_lightbar rim_monster#F2C318 tire_monster seat_race wheel_sport dash_race shifter_pistol "
                + "gauges_tach charm_beads trim=scales/hexes/2A1040/7A2FBF/F2C318");
        // Three on headers somebody bent: a V8 with a nest of snakes on each side, a V12 with twelve pipes all of a length, and a flat four with two long ones and two short.
        piped("snake_charmer", CarType.HOT_ROD_FRAME, 0x1C1E22, "engine_big_v8 intake_triple transmission_sequential pump_high_flow radiator_race battery_heavy exhaust_side suspension_coilover brake_sport front_retro "
                        + "grille_waterfall lights_round bumper_front_tube hood_cutout fenders_cycle door_plain windshield_split roof_hard rear_tube taillights_trailer bumper_rear_tube skirts_plain "
                        + "mirror_chrome rim_muscle tire_slick seat_tuck wheel_wood dash_wood shifter_skull gauges_tach trim=leather/pleats/2F8F4E/2F8F4E/E9F2DC",
                HeaderDesign.Preset.SNAKES, 0x3FBF5A);
        piped("high_note", CarType.SPORT_FRAME, 0xE8E4DA, "engine_v12 intake_stacks transmission_sequential pump_high_flow radiator_race battery_heavy exhaust_titanium tips_titanium suspension_coilover "
                        + "steering_quick brake_ceramic front_shark grille_mesh lights_round bumper_front_sport hood_vented fenders_smooth door_sculpted windshield_clear roof_glass rear_fastback "
                        + "taillights_round bumper_rear_sport skirts_plain mirror_race rim_wire#C9A24B tire_sport seat_leather wheel_wood dash_engine_turned shifter_gated gauges_triple "
                        + "trim=leather/pleats/7A3B1E/7A3B1E/E8E4DA",
                HeaderDesign.Preset.RACE, 0);
        piped("potato_potato", CarType.COMPACT_FRAME, 0x1F4FA8, "engine_flat4 intake_cold_air pump_high_flow radiator_large exhaust_straight tips_cannon transmission_manual6 drive_all diff_limited "
                        + "suspension_coilover steering_quick brake_sport front_round grille_mesh lights_rally bumper_front_sport hood_scoop fenders_flared door_plain windshield_tinted roof_scoop rear_notchback "
                        + "taillights_smoked bumper_rear_sport skirts_sport spoiler_gt mirror_door rim_ten_spoke#C9A24B tire_all_terrain seat_rally wheel_sport dash_digital shifter_short gauges_pillar "
                        + "trim=suede/plain/1D1F24/1F4FA8/C9A24B",
                HeaderDesign.Preset.RUMBLER, 0);
        // Four on mufflers somebody's made: one you can't hear, one that only looks mean, one that sings while it climbs, and one with two voices.
        muffled("quiet_please", CarType.CRUISER_FRAME, 0x2F4A3C, "engine_v8 intake_stock transmission_auto8 radiator_large pump_high_flow exhaust_stock tips_chrome suspension_air brake_disc front_retro "
                        + "grille_waterfall lights_quad bumper_front_chrome hood_flat fenders_smooth door_two_tone windshield_tinted roof_vinyl rear_notchback taillights_tall bumper_rear_chrome skirts_plain "
                        + "mirror_chrome rim_wire tire_whitewall seat_leather wheel_wood dash_wood shifter_column gauges_triple trim=leather/buttons/7A4A2A/7A4A2A/E9DCC3",
                com.reiko.cars.mufflers.MufflerPreset.LIBRARY, 0);
        muffled("sheep_in_wolfs_clothing", CarType.SPORT_FRAME, 0x24262B, "engine_v12 intake_stacks transmission_sequential radiator_race pump_high_flow battery_heavy exhaust_titanium tips_titanium "
                        + "diff_locking suspension_coilover brake_ceramic front_shark grille_mesh lights_slant bumper_front_split hood_vented fenders_flared door_sculpted windshield_tinted roof_hard "
                        + "rear_fastback taillights_bar bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_forged tire_slick seat_race wheel_sport dash_digital shifter_short gauges_pillar "
                        + "trim=cloth/plain/F0EBDD/F0EBDD/24262B",
                com.reiko.cars.mufflers.MufflerPreset.SHEEPISH, 0xF0EBDD);
        muffled("kettles_on", CarType.HAULER_FRAME, 0x3C7FB8, "engine_diesel_i6 transmission_heavy radiator_large pump_mechanical drive_four exhaust_stacks suspension_heavy front_boxy grille_billet "
                        + "lights_quad bumper_front_steel hood_louvered fenders_flared door_two_tone windshield_visor roof_hard rear_flatbed taillights_trailer bumper_rear_steel skirts_steps mirror_truck "
                        + "roofext_horns rim_steel tire_all_terrain tank_long_range seat_captain shifter_truck trim=plaid/plain/3C7FB8/E8E4DA/E8E4DA",
                com.reiko.cars.mufflers.MufflerPreset.TEAKETTLE, 0);
        muffled("dawn_and_midnight", CarType.ROADSTER_FRAME, 0x2A2C5A, "engine_v8 intake_triple transmission_manual6 radiator_race pump_high_flow exhaust_x_pipe tips_cannon diff_limited suspension_coilover "
                        + "steering_quick brake_sport front_shark grille_bars lights_round bumper_front_sport hood_scoop fenders_smooth door_sculpted windshield_clear roof_open rear_fastback "
                        + "taillights_round bumper_rear_sport skirts_plain mirror_chrome rim_muscle tire_sport seat_leather wheel_wood dash_wood shifter_pistol gauges_triple "
                        + "trim=leather/pleats/E07A3A/E07A3A/2A2C5A",
                com.reiko.cars.mufflers.MufflerPreset.TWO_FACED, 0xE07A3A);
        // Engines somebody's poured themselves, in four cars and two motorcycles; and two motorcycles more, with a bought block and everything else picked by hand.
        cast("sweet_sixteen", CarType.CRUISER_FRAME, 0x5B1A2E, "intake_triple radiator_race pump_high_flow battery_heavy transmission_auto8 exhaust_dual tips_fishtail suspension_air brake_ceramic front_retro "
                        + "grille_waterfall lights_quad bumper_front_chrome hood_louvered fenders_pontoon door_two_tone windshield_split roof_vinyl rear_notchback taillights_fin bumper_rear_chrome skirts_boards "
                        + "mirror_chrome rim_wire#C9A24B tire_whitewall seat_leather wheel_wood dash_engine_turned shifter_column gauges_brass charm_pearl trim=leather/buttons/5B1A2E/8A4E26/C9A24B",
                poured(BlockPreset.SIXTEEN.design, Grade.SPORT, 0xB08347, "crank_forged heads_aluminum cam_torque covers_finned oil_pan_deep timing_gears"));
        cast("long_story", CarType.ROADSTER_FRAME, 0x23303F, "intake_stock radiator_large pump_high_flow transmission_manual6 exhaust_side tips_fishtail suspension_coilover front_oval grille_waterfall lights_round "
                        + "bumper_front_chrome hood_louvered fenders_sweep door_retro windshield_split roof_open rear_boat taillights_round bumper_rear_chrome skirts_boards mirror_chrome rim_wire tire_whitewall "
                        + "seat_leather wheel_wood dash_wood shifter_lever gauges_nixie trim=leather/pleats/7A2E1E/7A2E1E/E8D8B8",
                poured(new BlockDesign(BlockLayout.I8, false, 84, 96, BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.ORDINARY), Grade.SPORT, 0xB4B9C1, "crank_forged heads_aluminum cam_torque covers_finned"));
        cast("shoebox", CarType.MICRO_FRAME, 0xF2C9B0, "exhaust_stock front_bug grille_closed lights_round bumper_front_chrome hood_flat fenders_pontoon door_two_tone windshield_clear roof_soft rear_round taillights_round "
                        + "bumper_rear_chrome skirts_boards mirror_chrome rim_hubcap tire_whitewall shifter_lever charm_beads trim=plaid/plain/B0563A/F2C9B0/FFF6E8",
                poured(BlockPreset.SHOEBOX.design, Grade.STOCK, 0xB4B9C1, "crank_light heads_aluminum"));
        cast("high_five", CarType.MIDSIZE_FRAME, 0xE6E8EA, "turbo_single intake_cold_air pump_high_flow radiator_race battery_heavy exhaust_straight tips_cannon transmission_manual6 drive_all diff_limited suspension_coilover "
                        + "steering_quick brake_sport front_boxy grille_mesh lights_rally bumper_front_sport hood_vented fenders_flared door_plain windshield_tinted roof_scoop rear_wagon taillights_block bumper_rear_sport "
                        + "skirts_sport spoiler_lip mirror_door rim_ten_spoke#F0F0EA tire_all_terrain seat_rally wheel_sport dash_digital shifter_short gauges_pillar trim=suede/plain/2A2C31/E6E8EA/C8202E",
                poured(new BlockDesign(BlockLayout.I5, false, 90, 86, BlockDesign.Metal.TOUGH_IRON, BlockDesign.Walls.THICK), Grade.SPORT, 0xC8202E,
                        "crank_forged rods_forged pistons_forged gasket_copper heads_four_valve cam_sport valves_dual timing_chain covers_tall oil_pan_deep"));
        cast("earthshaker", CarType.CHOPPER_FRAME, 0x1C2A24, "fork_springer clamps_chrome bars_ape clocks_single lamp_bates mudguard_bobbed tank_teardrop saddle_spring tail_bobbed brakelight_tombstone intake_teardrop "
                        + "ignition_points pipes_drag pump_bike rim_bike_wire tire_bike_whitewall pegs_forward mirror_bike_round panel_oil_tank",
                poured(BlockPreset.HEARTBEAT.design, Grade.SPORT, 0x555A61, "crank_forged rods_forged heads_iron cam_torque covers_chrome flywheel_heavy"));
        cast("hornets_nest", CarType.SUPERBIKE_FRAME, 0xF2B21B, "fork_upside_down clamps_billet swingarm_race bars_clip_on clocks_digital lamp_led mudguard_sport tank_sport saddle_sport tail_cowl brakelight_led gearbox_race "
                        + "intake_ram_air ignition_mapped pipes_race chain_gold sprocket_short rim_bike_race#24272C tire_bike_sport brake_bike_radial pegs_rearset battery_bike_lithium pump_bike fairing_race "
                        + "radiator_bike_large mirror_bike_sport",
                poured(BlockPreset.HORNET.design, Grade.SPORT, 0x9C9380, "crank_light rods_titanium pistons_high gasket_steel heads_four_valve cam_sport valves_titanium timing_gears covers_coil flywheel_light"));
        cast("ton_up", CarType.CAFE_FRAME, 0x3A3F47, "clamps_billet bars_clubman clocks_twin lamp_round mudguard_blade tank_cafe saddle_cafe tail_loop brakelight_round intake_trumpets pipes_fishtail pegs_rearset panel_number "
                        + "mirror_bike_bar_end rim_bike_wire",
                engine("block_parallel_twin", Grade.SPORT, 0x9FA4AB, "barrels_big crank_light rods_forged pistons_high heads_four_valve cam_sport valves_dual covers_finned flywheel_light"));
        cast("ring_ding", CarType.MOTOCROSS_FRAME, 0x2FA84F, "fork_long_travel clamps_billet swingarm_long_travel bars_motocross clocks_digital fairing_number mudguard_motocross tank_motocross saddle_motocross tail_motocross "
                        + "brakelight_led intake_pods pipes_chamber chain_gold sprocket_short tire_bike_knobby pegs_serrated battery_bike_lithium radiator_bike guard_skid_plate panel_shrouds",
                engine("block_two_stroke", Grade.RACE, 0x24272C, "barrels_plated reeds_carbon crank_light pistons_race heads_aluminum"));
        // Electric motorcycles with a battery somebody's put together, and two cars; their coils, their rotors and their cells are all made by hand.
        wound("no_smoking", CarType.SUPERBIKE_FRAME, 0xE9EDF0, "fork_upside_down clamps_billet swingarm_race bars_clip_on clocks_digital lamp_led mudguard_sport gearbox_single pack_bike_six bms_race cooler_plate port_ring saddle_sport "
                        + "tail_cowl brakelight_led chain_gold sprocket_tall rim_bike_race#1E2126 tire_bike_sport brake_bike_radial pegs_rearset fairing_race mirror_bike_sport underglow_bike_neon#3AF0D0",
                "block_hub_dual", Grade.RACE, 0x1E2126, "inverter_carbide jacket_oil", CoilPreset.SQUARE_DEAL, CoilPreset.HOLD_TIGHT, CellPreset.SHORT_FUSE);
        wound("current_affair", CarType.CAFE_FRAME, 0x8C2F39, "clamps_billet bars_clubman clocks_twin lamp_round mudguard_blade gearbox_single pack_bike_four bms_smart cooler_fan port_home saddle_cafe tail_loop brakelight_round pegs_rearset "
                        + "panel_number mirror_bike_bar_end rim_bike_wire tire_bike_sport",
                "block_hub_motor", Grade.SPORT, 0xC9A24B, "inverter_silicon jacket_fins", CoilPreset.GILDED, CoilPreset.EVERY_OTHER, CellPreset.EVERYDAY);
        wound("loose_wire", CarType.MOTOCROSS_FRAME, 0xF26B1D, "fork_long_travel clamps_billet swingarm_long_travel bars_motocross clocks_digital fairing_number mudguard_motocross gearbox_single pack_bike_two bms_basic cooler_fan port_home "
                        + "saddle_motocross tail_motocross brakelight_led chain_gold sprocket_short tire_bike_knobby pegs_serrated guard_skid_plate panel_shrouds",
                "block_hub_motor", Grade.SPORT, 0x24272C, "inverter_silicon jacket_fins", CoilPreset.STUMP_PULLER, CoilPreset.BEAR_HUG, CellPreset.COFFEE_BREAK);
        wound("no_hurry", CarType.TOURER_FRAME, 0x2E5E6B, "clamps_chrome bars_pullback clocks_twin lamp_round mudguard_classic gearbox_single pack_bike_six bms_smart cooler_plate port_fast saddle_touring tail_stretched brakelight_cat_eye "
                        + "belt_drive rim_bike_mag tire_bike_whitewall brake_bike_twin pegs_floorboards fairing_batwing bags_hard bags_top_box guard_highway panel_oval mirror_bike_teardrop",
                "block_hub_dual", Grade.STOCK, 0xD8DCE0, "inverter_silicon jacket_water", CoilPreset.STREET, CoilPreset.EVERY_OTHER, CellPreset.LONG_WAY_ROUND);
        wound("charge_account", CarType.COMPACT_FRAME, 0x9BC4B2, "transmission_single pack_tray bms_smart cooler_fan port_home front_bug grille_closed lights_round bumper_front_chrome hood_flat fenders_pontoon door_two_tone "
                        + "windshield_clear roof_soft rear_round taillights_round bumper_rear_chrome skirts_plain mirror_chrome rim_hubcap tire_whitewall seat_cloth wheel_wood dash_basic trim=plaid/plain/B0563A/9BC4B2/FFF6E8",
                "block_electric", Grade.STOCK, 0xD9B45A, "inverter_silicon jacket_water", CoilPreset.STREET, CoilPreset.FRIDGE_DOOR, CellPreset.OLD_FAITHFUL);
        wound("cordless", CarType.ROADSTER_FRAME, 0x2B4C9B, "transmission_single diff_limited suspension_coilover brake_ceramic radiator_large pack_floor bms_race cooler_chiller port_fast front_oval grille_closed lights_round "
                        + "bumper_front_chrome hood_louvered fenders_sweep door_retro windshield_split roof_open rear_boat taillights_round bumper_rear_chrome skirts_boards mirror_chrome rim_wire tire_sport "
                        + "seat_leather wheel_wood dash_engine_turned gauges_brass trim=leather/pleats/7A2E1E/7A2E1E/E8D8B8",
                "block_electric_dual", Grade.SPORT, 0xC9A24B, "inverter_carbide jacket_oil", CoilPreset.SCREAMER, CoilPreset.WHIRLWIND, CellPreset.EVERYDAY);
        blown("early_bird", CarType.COMPACT_FRAME, 0xF3C53C, "intake_cold_air pump_high_flow radiator_large exhaust_dual tips_chrome transmission_manual6 suspension_coilover steering_quick brake_sport "
                        + "front_round grille_mesh lights_round bumper_front_sport hood_vented fenders_flared door_plain windshield_tinted roof_hard rear_notchback taillights_round bumper_rear_sport "
                        + "skirts_sport spoiler_lip mirror_door rim_mesh#2A2C31 tire_sport seat_sport wheel_sport dash_digital shifter_short gauges_pillar trim=plaid/plain/2A2C31/F3C53C/F0F0EA",
                engine("block_i4", Grade.SPORT, 0x2A2C31, "crank_forged rods_forged pistons_forged gasket_copper heads_four_valve cam_sport"),
                Turbos.sized(geared("turbocore_single", Grade.SPORT, "turbobearings_ball turbinewheel_aluminide compwheel_billet turbinehousing_twin_scroll compcover_ported wastegate_internal"), 45, 45,
                        Sizes.Balanced.GOOD, 7), "chargepipe_aluminum", 2.0, "intercooler_side", 3.0, "blowoff_recirculating");
        blown("good_things_come", CarType.MIDSIZE_FRAME, 0x5A2D82, "intake_cold_air pump_high_flow radiator_race battery_heavy exhaust_titanium tips_cannon transmission_sequential diff_limited "
                        + "suspension_coilover steering_quick brake_ceramic front_wedge grille_mesh lights_slant bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted "
                        + "roof_carbon rear_fastback taillights_bar bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_forged#D8DCE2 tire_slick seat_race cage_bar wheel_sport dash_race "
                        + "shifter_short gauges_pillar trim=suede/plain/1D1F24/1D1F24/8E5BC0",
                engine("block_i6", Grade.RACE, 0x5A2D82, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve cam_race valves_titanium timing_gears oil_pan_deep covers_finned "
                        + "flywheel_light"),
                Turbos.sized(geared("turbocore_heavy", Grade.RACE, "turbobearings_ceramic turbinewheel_highflow compwheel_titanium turbinehousing_open compcover_ported wastegate_race"), 75, 84,
                        Sizes.Balanced.DEAD, 13), "chargepipe_titanium", 3.5, "intercooler_race", 4.5, "blowoff_vented");
        blown("both_barrels", CarType.CRUISER_FRAME, 0xB3201F, "intake_cold_air pump_high_flow radiator_race battery_heavy exhaust_side transmission_heavy diff_locking suspension_coilover "
                        + "brake_ceramic front_shark grille_mesh lights_quad bumper_front_sport hood_dome fenders_flared door_two_tone windshield_tinted roof_hard rear_fastback taillights_fin "
                        + "bumper_rear_sport skirts_sport spoiler_lip mirror_chrome rim_muscle tire_slick seat_race cage_bar wheel_sport dash_race shifter_pistol gauges_triple "
                        + "trim=leather/ribs/1D1F24/1D1F24/B3201F",
                engine("block_v8", Grade.RACE, 0x2C2D31, "crank_forged rods_forged pistons_forged gasket_copper heads_aluminum cam_sport covers_finned oil_pan_deep"),
                Turbos.sized(geared("turbocore_twin", Grade.RACE, "turbobearings_ball turbinewheel_nickel compwheel_billet turbinehousing_middling compcover_ported wastegate_external"), 54, 57,
                        Sizes.Balanced.GOOD, 8), "chargepipe_aluminum", 3.0, "intercooler_front", 4.0, "blowoff_antilag");
        blown("hill_flattener", CarType.LONG_NOSE_FRAME, 0x2F5D46, RIG + "exhaust_turnout_stacks front_rig grille_punched lights_stacked bumper_front_texas hood_louvered fenders_sweep door_rig "
                        + "windshield_split roof_hard cab_markers roofext_horns rear_deck sleeper_rack taillights_rig bumper_rear_steel skirts_rig mirror_west_coast rim_ten_hole#D4D8DE "
                        + "tank_saddle seat_air_ride wheel_rig dash_rig shifter_truck gauges_triple trim=leather/buttons/3A2A1A/3A2A1A/D8C9A0",
                engine("block_long_v8", Grade.SPORT, 0xB29848, "crank_forged rods_forged pistons_diesel_forged gasket_copper"),
                Turbos.sized(geared("turbocore_heavy", Grade.SPORT, "turbobearings_journal turbinewheel_nickel compwheel_billet turbinehousing_open compcover_plain wastegate_external"), 96, 99,
                        Sizes.Balanced.GOOD, 16), "chargepipe_steel", 4.0, "intercooler_truck", 3.0, "");
        driven("right_now", CarType.PICKUP_FRAME, 0x2F8F83, "intake_cold_air pump_high_flow radiator_large exhaust_dual tips_chrome transmission_manual5 suspension_lowered steering_quick brake_sport "
                        + "front_retro grille_bars lights_round bumper_front_chrome hood_scoop fenders_pontoon door_two_tone windshield_visor roof_hard rear_bed taillights_round bumper_rear_chrome "
                        + "skirts_boards mirror_chrome rim_five_spoke#E9E4D4 tire_highway seat_lowback wheel_sport dash_wood shifter_short gauges_pillar trim=plaid/plain/2A2C31/2F8F83/E9E4D4",
                engine("block_i4", Grade.SPORT, 0x2F8F83, "crank_forged rods_forged pistons_forged gasket_copper heads_four_valve"),
                Blowers.cut(geared("blowercase_compact", Grade.SPORT, "blowerbearings_angular blowerrotors_coated blowergears_helical blowernose_clutch blowerbase_cooled blowerbypass_vacuum"),
                        new RotorCut(6.0, RotorCut.Lobes.FOUR, 160, 5, RotorCut.Even.DEAD)), "crankpulley_steel", 6.0, "blowerpulley_steel", 4.6, "blowerbelt_wide");
        driven("blowhard", CarType.CRUISER_FRAME, 0x5A0F1C, "intake_scoop pump_high_flow radiator_race ignition_race exhaust_side transmission_heavy diff_locking suspension_coilover "
                        + "brake_ceramic front_retro grille_bars lights_quad bumper_front_chrome hood_cutout fenders_flared door_two_tone windshield_tinted roof_hard rear_fastback taillights_tall "
                        + "bumper_rear_chrome skirts_sport spoiler_lip mirror_chrome rim_muscle tire_slick seat_leather cage_bar wheel_wood dash_wood shifter_pistol gauges_triple "
                        + "trim=leather/ribs/1D1F24/1D1F24/5A0F1C",
                engine("block_big_v8", Grade.RACE, 0x2C2D31, "crank_forged rods_forged pistons_forged gasket_copper heads_aluminum cam_sport covers_chrome oil_pan_deep"),
                Blowers.cut(geared("blowercase_big", Grade.RACE, "blowerbearings_angular blowerrotors_billet blowergears_straight blowernose_heavy blowerbase_plain blowerbypass_panel"),
                        new RotorCut(14.0, RotorCut.Lobes.THREE, 80, 9, RotorCut.Even.DEAD)), "crankpulley_billet", 7.0, "blowerpulley_billet", 5.0, "blowerbelt_race");
        driven("cold_snap", CarType.SPORT_FRAME, 0x9FC9E8, "intake_cold_air pump_high_flow radiator_race exhaust_titanium tips_titanium transmission_sequential diff_limited suspension_coilover "
                        + "steering_quick brake_ceramic front_shark grille_mesh lights_swept bumper_front_sport hood_cutout fenders_wide door_sculpted windshield_tinted roof_carbon rear_fastback "
                        + "taillights_bar bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_forged#2A2C31 tire_sport seat_race wheel_sport dash_race shifter_gated gauges_pillar "
                        + "trim=suede/diamonds/1D1F24/1D1F24/9FC9E8",
                engine("block_v8", Grade.RACE, 0x3A6EA5, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve valves_titanium covers_finned oil_pan_deep"),
                Blowers.cut(geared("blowercase_screw", Grade.RACE, "blowerbearings_ceramic blowerrotors_billet blowergears_hardened blowernose_heavy blowerbase_race blowerbypass_race"),
                        new RotorCut(10.0, RotorCut.Lobes.FOUR_SIX, 200, 7, RotorCut.Even.DEAD)), "crankpulley_gritted", 6.5, "blowerpulley_gritted", 4.0, "blowerbelt_toothed");
        driven("whistle_stop", CarType.MIDSIZE_FRAME, 0xE8E2D0, "intake_cold_air pump_high_flow radiator_large exhaust_dual tips_cannon transmission_manual6 diff_limited suspension_coilover "
                        + "steering_quick brake_sport front_wedge grille_mesh lights_slant bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_hard rear_notchback "
                        + "taillights_smoked bumper_rear_sport skirts_sport spoiler_lip mirror_race rim_mesh#C9A24B tire_sport seat_sport wheel_sport dash_digital shifter_short gauges_pillar "
                        + "trim=leather/ribs/6E4A2C/6E4A2C/E8E2D0",
                engine("block_i6", Grade.SPORT, 0x2A2C31, "crank_forged rods_forged pistons_forged gasket_copper heads_four_valve cam_sport"),
                Blowers.sized(geared("blowercase_head", Grade.SPORT, "blowerbearings_angular blowergears_hardened compwheel_billet compcover_ported blowernose_heavy"), 72, Sizes.Balanced.DEAD),
                "crankpulley_billet", 6.5, "blowerpulley_gritted", 4.0, "blowerbelt_wide", Turbos.sized(Fitted.tight(CustomParts.get("chargepipe_aluminum")), 2.75),
                Turbos.sized(Fitted.tight(CustomParts.get("intercooler_front")), 3.5), Fitted.tight(CustomParts.get("blowoff_vented")));
        fed("six_appeal", CarType.CRUISER_FRAME, 0x5B2A86, "radiator_large ignition_race exhaust_x_pipe tips_chrome transmission_heavy diff_limited suspension_lowered brake_sport front_shark grille_bars "
                        + "lights_quad bumper_front_chrome hood_cutout fenders_flared door_plain windshield_tinted roof_hard rear_fastback taillights_bar bumper_rear_chrome skirts_plain spoiler_lip mirror_chrome "
                        + "rim_muscle tire_sport seat_leather wheel_wood dash_wood shifter_pistol gauges_triple trim=leather/ribs/1D1F24/1D1F24/E8E2D2",
                engine("block_v8", Grade.SPORT, 0xE0641C, "crank_forged rods_forged pistons_forged gasket_copper heads_ported cam_sport covers_finned"),
                FuelSystems.jetted(geared("carb_sixpack", Grade.SPORT, "throats_knife floatbowl_center jets_emulsion squirter_piston airhorn_cleaner"), 41.0, CustomParts.get("block_v8"), 0.0),
                FuelSystems.sized(geared("pumpbody_mechanical", Grade.SPORT, "pumpmotor_lever pumprotor_turbine strainer_sock"), PartSlot.PUMP_ROTOR, 38.0),
                FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_steel")), 0.5),
                Fitted.tight(CustomParts.get("fueltank_steel")).withSetting(new TankShape(11, 4, 7, 2, TankShape.Weld.GOOD).setting()));
        fed("choir_practice", CarType.HIGHBOY_FRAME, 0xD9D2BE, "radiator_large ignition_race transmission_manual6 exhaust_headers diff_quick_change suspension_dropped brake_sport front_track grille_mesh lights_bullet "
                        + "bumper_front_nerf hood_center fenders_bobbed door_cut windshield_low roof_open rear_boat taillights_round bumper_rear_nerf rim_salt#B3261E tire_cheater seat_bomber wheel_banjo "
                        + "dash_engine_turned shifter_lever gauges_tach trim=leather/ribs/7A1420/7A1420/D9D2BE",
                engine("block_i6", Grade.RACE, 0xB3261E, "crank_forged rods_forged pistons_forged gasket_copper heads_ported cam_race covers_finned"),
                FuelSystems.jetted(geared("carb_each", Grade.RACE, "throats_annular floatbowl_race jets_emulsion squirter_piston airhorn_long"), 58.0, CustomParts.get("block_i6"), 0.0),
                FuelSystems.sized(geared("pumpbody_inline", Grade.SPORT, "pumpmotor_brushed pumprotor_vane strainer_fine"), PartSlot.PUMP_ROTOR, 32.0),
                FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_braided")), 0.5),
                Fitted.tight(CustomParts.get("fueltank_aluminum")).withSetting(new TankShape(6, 1, 5, 1, TankShape.Weld.FINE).setting()));
        fed("deep_breath", CarType.ROADSTER_FRAME, 0x1E6E8C, "radiator_race ignition_race exhaust_titanium tips_titanium transmission_manual6 diff_limited suspension_coilover steering_quick brake_ceramic front_oval "
                        + "grille_mesh lights_led bumper_front_sport hood_cutout fenders_flared door_sculpted windshield_aero roof_open cage_bar rear_boat taillights_round bumper_rear_sport skirts_sport "
                        + "mirror_race rim_forged#C9A24B tire_slick seat_race wheel_sport dash_race shifter_short gauges_tach trim=suede/plain/1D1F24/1D1F24/1E6E8C",
                engine("block_i4", Grade.RACE, 0x2A2C31, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve cam_race valves_titanium timing_gears flywheel_light"),
                FuelSystems.matched(FuelSystems.sized(FuelSystems.sized(geared("injection_throttles", Grade.RACE, "throttle_slide injector_multihole fuelrail_billet regulator_adjustable airhorn_short"),
                        PartSlot.THROTTLE, 54.0), PartSlot.INJECTORS, 550.0), FuelSizes.Matched.DEAD),
                FuelSystems.sized(geared("pumpbody_inline", Grade.RACE, "pumpmotor_brushless pumprotor_gerotor strainer_fine"), PartSlot.PUMP_ROTOR, 30.0),
                FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_braided")), 0.375),
                Fitted.tight(CustomParts.get("fueltank_cell")).withSetting(new TankShape(8, 1, 5, 2, TankShape.Weld.FINE).setting()));
        fed("thirsty_work", CarType.MIDSIZE_FRAME, 0xF07A1E, "radiator_race battery_heavy ignition_race exhaust_titanium tips_cannon transmission_sequential diff_locking drive_all suspension_coilover steering_quick "
                        + "brake_ceramic front_wedge grille_mesh lights_slant bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_carbon rear_fastback taillights_bar "
                        + "bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_mesh#2A2C31 tire_slick seat_race cage_bar wheel_sport dash_race shifter_short gauges_pillar "
                        + "trim=suede/plain/1D1F24/1D1F24/F07A1E",
                engine("block_i6", Grade.RACE, 0x2A2C31, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve cam_race valves_titanium timing_gears oil_pan_deep covers_finned "
                        + "flywheel_light"),
                Turbos.sized(geared("turbocore_single", Grade.RACE, "turbobearings_ball turbinewheel_aluminide compwheel_billet turbinehousing_twin_scroll compcover_ported wastegate_external"), 66, 72,
                        Sizes.Balanced.DEAD, 10), Turbos.sized(Fitted.tight(CustomParts.get("chargepipe_aluminum")), 3.0), Turbos.sized(Fitted.tight(CustomParts.get("intercooler_front")), 4.0),
                Fitted.tight(CustomParts.get("blowoff_vented")),
                FuelSystems.matched(FuelSystems.sized(FuelSystems.sized(geared("injection_port", Grade.RACE, "throttle_electronic injector_multihole fuelrail_billet regulator_boost"),
                        PartSlot.THROTTLE, 92.0), PartSlot.INJECTORS, 1000.0), FuelSizes.Matched.DEAD),
                FuelSystems.sized(geared("pumpbody_twin", Grade.RACE, "pumpmotor_brushless pumprotor_turbine strainer_fine"), PartSlot.PUMP_ROTOR, 36.0),
                FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_braided")), 0.625),
                Fitted.tight(CustomParts.get("fueltank_cell")).withSetting(new TankShape(10, 3, 6, 3, TankShape.Weld.FINE).setting()));
        fed("no_stops", CarType.LONG_NOSE_FRAME, 0x7A1420, RIG + "exhaust_mitre_stacks front_rig grille_rig lights_stacked bumper_front_texas hood_louvered fenders_sweep door_rig windshield_split roof_hard cab_markers "
                        + "roofext_horns rear_deck sleeper_rack taillights_rig bumper_rear_steel skirts_rig mirror_west_coast rim_ten_hole#D4D8DE seat_air_ride wheel_rig dash_rig shifter_truck gauges_triple "
                        + "trim=leather/buttons/3A2A1A/3A2A1A/D8C9A0",
                engine("block_long_v8", Grade.SPORT, 0xB29848, "crank_forged rods_forged pistons_diesel_forged gasket_copper"),
                FuelSystems.matched(FuelSystems.sized(FuelSystems.sized(geared("injection_diesel", Grade.SPORT, "throttle_electronic injector_piezo fuelrail_billet regulator_adjustable"),
                        PartSlot.THROTTLE, 110.0), PartSlot.INJECTORS, 750.0), FuelSizes.Matched.GOOD),
                FuelSystems.sized(geared("pumpbody_heavy", Grade.SPORT, "pumpmotor_brushed pumprotor_gerotor strainer_fine"), PartSlot.PUMP_ROTOR, 44.0),
                FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_steel")), 0.625),
                Fitted.tight(CustomParts.get("fueltank_saddle")).withSetting(new TankShape(11, 13, 11, 3, TankShape.Weld.GOOD).setting()));
        sprayed("laughing_stock", CarType.MIDSIZE_FRAME, 0xA9A48F, "intake_cold_air pump_high_flow radiator_large ignition_race exhaust_dual transmission_auto8 suspension_stock brake_sport front_boxy grille_bars lights_square "
                        + "bumper_front_steel hood_flat fenders_smooth door_plain windshield_clear roof_hard rear_notchback taillights_block bumper_rear_steel mirror_door rim_steel tire_highway "
                        + "seat_cloth wheel_standard dash_basic trim=cloth/plain/6B6250/6B6250/8A8270",
                engine("block_v8", Grade.SPORT, 0x4E5257, "crank_forged rods_forged pistons_forged gasket_copper"),
                NitrousSystems.rolled(geared("nosbottle_steel", Grade.STOCK, "siphon_bent bottlevalve_brass bottlewarmer_blanket"), 1, 18, 50), "nosline_braided", "noscontrol_button", null, "", 0, null,
                shot(geared("nosstage_plate", Grade.STOCK, "nossolenoid_small gassolenoid_brass nosjets_brass"), 125.0));
        sprayed("brain_freeze", CarType.COMPACT_FRAME, 0xF2F5F7, "intake_cold_air turbo_single pump_high_flow radiator_race ignition_race exhaust_titanium tips_titanium transmission_manual6 diff_limited suspension_coilover "
                        + "steering_quick brake_sport front_wedge grille_mesh lights_slant bumper_front_sport hood_vented fenders_flared door_sculpted windshield_tinted roof_hard rear_round taillights_smoked "
                        + "bumper_rear_sport skirts_sport spoiler_lip mirror_race rim_mesh#3A8DDE tire_sport seat_sport wheel_sport dash_digital shifter_short gauges_pillar trim=suede/plain/1D1F24/1D1F24/3A8DDE",
                engine("block_i4", Grade.SPORT, 0x3A8DDE, "crank_forged rods_forged pistons_forged gasket_copper heads_four_valve"),
                NitrousSystems.rolled(geared("nosbottle_aluminum", Grade.SPORT, "siphon_bent bottlevalve_highflow bottlewarmer_heater"), 1, 16, 44), "nosline_braided", "noscontrol_progressive",
                new ShotPlan(9, ShotPlan.REDLINE, 0, 0, 2, 2), "purge_lit", 0x46A0FF, null,
                shot(geared("nosstage_fogger", Grade.SPORT, "nossolenoid_small gassolenoid_brass nosjets_flared"), 75.0));
        sprayed("last_laugh", CarType.CRUISER_FRAME, 0x2A1B3D, "intake_scoop radiator_race battery_heavy ignition_race exhaust_side transmission_sequential diff_locking suspension_coilover "
                        + "brake_ceramic front_retro grille_bars lights_quad bumper_front_chrome hood_cutout fenders_flared door_two_tone windshield_tinted roof_hard rear_fastback taillights_tall "
                        + "bumper_rear_chrome skirts_sport spoiler_lip mirror_chrome rim_muscle tire_slick seat_leather cage_bar wheel_wood dash_race shifter_pistol gauges_triple "
                        + "trim=leather/ribs/1D1F24/1D1F24/8E5BD0",
                engine("block_v8", Grade.SPORT, 0x8E5BD0, "crank_forged rods_forged pistons_forged gasket_copper heads_aluminum cam_sport covers_chrome oil_pan_deep"),
                NitrousSystems.rolled(geared("nosbottle_carbon", Grade.RACE, "siphon_swinging bottlevalve_highflow bottlewarmer_heater"), 2, 20, 56), "nosline_hard", "noscontrol_stages",
                new ShotPlan(11, ShotPlan.REDLINE, 4, 8, 0, 7), "purge_tower", 0, FuelSystems.sized(geared("pumpbody_twin", Grade.RACE, "pumpmotor_brushless pumprotor_turbine strainer_fine"), PartSlot.PUMP_ROTOR, 40.0),
                shot(geared("nosstage_plate", Grade.RACE, "nossolenoid_big gassolenoid_race nosjets_flared"), 175.0),
                shot(geared("nosstage_fogger", Grade.RACE, "nossolenoid_big gassolenoid_race nosjets_flared"), 100.0),
                shot(geared("nosstage_direct", Grade.RACE, "nossolenoid_race gassolenoid_race nosjets_flared"), 175.0));
        sprayed("cold_front", CarType.HAULER_FRAME, 0xD8E3EA, "intake_cold_air turbo_single pump_high_flow radiator_large battery_heavy exhaust_dual transmission_heavy drive_all diff_locking suspension_heavy "
                        + "brake_sport front_boxy grille_bars lights_square bumper_front_chrome hood_flat fenders_flared door_plain windshield_visor roof_hard rear_bed taillights_block bumper_rear_chrome "
                        + "skirts_boards mirror_chrome rim_steel tire_all_terrain seat_cloth wheel_standard dash_basic trim=cloth/plain/4A5560/4A5560/D8E3EA",
                engine("block_diesel_i6", Grade.SPORT, 0x3E5C76, "crank_forged rods_forged pistons_diesel_forged gasket_copper"),
                NitrousSystems.rolled(geared("nosbottle_steel", Grade.STOCK, "siphon_bent bottlevalve_remote bottlewarmer_blanket"), 2, 18, 50), "nosline_braided", "noscontrol_stages",
                new ShotPlan(8, ShotPlan.REDLINE, 0, 0, 0, 7), "purge_fender", 0, null,
                shot(geared("nosstage_dry", Grade.SPORT, "nossolenoid_small nosjets_brass"), 100.0));
        cooled("fan_club", CarType.CRUISER_FRAME, 0x2F8F6B, "pump_high_flow battery_heavy alternator_high ignition_race exhaust_titanium tips_cannon transmission_sequential drive_all diff_locking suspension_coilover "
                        + "steering_quick brake_ceramic front_wedge grille_mesh lights_slant bumper_front_sport hood_vented fenders_wide door_sculpted windshield_tinted roof_carbon rear_fastback taillights_bar "
                        + "bumper_rear_sport skirts_sport spoiler_gt mirror_race rim_mesh#E8E4DA tire_slick seat_race cage_bar wheel_sport dash_race shifter_short gauges_pillar trim=suede/plain/1D1F24/1D1F24/2F8F6B",
                engine("block_big_v8", Grade.RACE, 0x2F8F6B, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve cam_race valves_titanium timing_gears oil_pan_deep covers_finned flywheel_light"),
                Turbos.sized(geared("turbocore_single", Grade.RACE, "turbobearings_ball turbinewheel_aluminide compwheel_billet turbinehousing_twin_scroll compcover_ported wastegate_external"), 72, 78,
                        Sizes.Balanced.DEAD, 14), Turbos.sized(Fitted.tight(CustomParts.get("chargepipe_aluminum")), 3.5), Turbos.sized(Fitted.tight(CustomParts.get("intercooler_front")), 4.0),
                Fitted.tight(CustomParts.get("blowoff_vented")),
                CoolingSystem.sized(CoolingSystem.cored(geared("radcore_aluminum", Grade.RACE, "radfan_twin shroud_ducted radcap_high overflow_tank"), 82.5, 35.0, 3, 18, Solder.FINE), PartSlot.FAN, 35.0, 9, 30),
                CoolingSystem.sized(geared("waterpump_electric", Grade.RACE, "impeller_closed thermostat_cool"), PartSlot.IMPELLER, 86.0),
                CoolSizes.made(Fitted.tight(CustomParts.get("coolhose_silicone")).withColor(0x2F8F6B), 48.0), CoolSizes.made(Fitted.tight(CustomParts.get("oilcooler_plate")), 30, 30));
        cooled("no_loitering", CarType.ROADSTER_FRAME, 0xF2C230, "intake_cold_air pump_high_flow ignition_race exhaust_titanium tips_titanium transmission_sequential diff_limited suspension_coilover steering_quick brake_ceramic front_oval "
                        + "grille_mesh lights_led bumper_front_sport hood_vented fenders_flared door_sculpted windshield_aero roof_open cage_bar rear_boat taillights_round bumper_rear_sport skirts_sport "
                        + "mirror_race rim_forged#2A2C31 tire_slick seat_race wheel_sport dash_race shifter_short gauges_tach trim=suede/plain/1D1F24/1D1F24/F2C230",
                engine("block_i4", Grade.RACE, 0x2A2C31, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve cam_race valves_titanium timing_gears flywheel_light"),
                without(CoolingSystem.cored(geared("radcore_aluminum", Grade.RACE, "shroud_plastic radcap_race overflow_plastic"), 42.5, 26.0, 1, 14, Solder.FINE), PartSlot.FAN, PartSlot.SHROUD),
                CoolingSystem.sized(geared("waterpump_billet", Grade.RACE, "impeller_closed thermostat_plate"), PartSlot.IMPELLER, 56.0),
                CoolSizes.made(Fitted.tight(CustomParts.get("coolhose_braided")), 32.0));
        cooled("dry_heat", CarType.OFF_ROAD_FRAME, 0xC98A4B, "intake_cold_air pump_high_flow battery_heavy exhaust_dual transmission_heavy drive_four diff_locking suspension_lift front_boxy grille_punched lights_rally "
                        + "bumper_front_tube hood_louvered fenders_wide door_tube windshield_clear roof_ribbed rear_wagon taillights_block bumper_rear_tube skirts_rock mirror_truck roofext_rack rim_beadlock tire_all_terrain "
                        + "seat_bomber cage_half wheel_sport dash_race shifter_truck gauges_triple tank_long_range trim=leather/plain/6E5A3C/6E5A3C/E8D8B0",
                engine("block_v8", Grade.SPORT, 0xC98A4B, "crank_forged rods_forged pistons_forged gasket_copper heads_ported cam_sport covers_finned"),
                CoolingSystem.sized(CoolingSystem.cored(geared("radcore_heavy", Grade.SPORT, "radfan_clutch shroud_aluminum radcap_high overflow_tank"), 75.0, 44.0, 4, 14, Solder.FINE), PartSlot.FAN, 44.0, 9, 30),
                CoolingSystem.sized(geared("waterpump_billet", Grade.SPORT, "impeller_cast thermostat_cool"), PartSlot.IMPELLER, 77.0),
                CoolSizes.made(Fitted.tight(CustomParts.get("coolhose_copper")), 40.0), CoolSizes.made(Fitted.tight(CustomParts.get("oilcooler_fan")), 20, 24));
        cooled("copper_top", CarType.HIGHBOY_FRAME, 0x7A2A1C, "intake_carburetors pump_high_flow transmission_heavy exhaust_headers tips_chrome diff_quick_change suspension_dropped front_track grille_waterfall lights_bullet "
                        + "bumper_front_nerf hood_center fenders_bobbed door_cut windshield_low roof_open rear_boat taillights_round bumper_rear_nerf rim_wire#C98A4B tire_whitewall seat_bomber wheel_banjo "
                        + "dash_engine_turned shifter_lever gauges_tach trim=leather/ribs/8A4E26/8A4E26/E8D8B0",
                engine("block_i6", Grade.SPORT, 0x7A2A1C, "crank_forged rods_forged gasket_copper heads_ported cam_sport covers_finned"),
                without(CoolingSystem.sized(CoolingSystem.cored(geared("radcore_brass", Grade.SPORT, "radfan_belt radcap_plain"), 65.0, 35.0, 4, 12, Solder.FINE), PartSlot.FAN, 35.0, 8, 30), PartSlot.SHROUD, PartSlot.OVERFLOW),
                CoolingSystem.sized(geared("waterpump_cast", Grade.SPORT, "impeller_cast thermostat_plain"), PartSlot.IMPELLER, 71.0),
                CoolSizes.made(Fitted.tight(CustomParts.get("coolhose_copper")), 36.0));
        cooled("big_chill", CarType.LONG_NOSE_FRAME, 0x4C8FC4, HEAVY.replace("radiator_large pump_mechanical ", "pump_high_flow ") + "transmission_13_speed tow_fifth exhaust_mitre_stacks front_rig grille_rig lights_stacked bumper_front_texas hood_louvered fenders_sweep door_rig "
                        + "windshield_split roof_hard cab_markers roofext_horns rear_deck sleeper_rack taillights_rig bumper_rear_steel skirts_rig mirror_west_coast rim_ten_hole#D4D8DE seat_air_ride wheel_rig dash_rig "
                        + "shifter_truck gauges_triple trim=leather/buttons/22384C/22384C/D4D8DE",
                engine("block_long_v8", Grade.SPORT, 0x4C8FC4, "crank_forged rods_forged pistons_diesel_forged gasket_copper"),
                CoolingSystem.sized(CoolingSystem.cored(geared("radcore_heavy", Grade.SPORT, "radfan_clutch shroud_aluminum radcap_plain overflow_tank"), 85.0, 60.5, 5, 14, Solder.GOOD), PartSlot.FAN, 59.0, 9, 30),
                CoolingSystem.sized(geared("waterpump_cast", Grade.SPORT, "impeller_cast thermostat_warm"), PartSlot.IMPELLER, 95.0),
                CoolSizes.made(Fitted.tight(CustomParts.get("coolhose_silicone")).withColor(0x2456B8), 52.0), Fitted.tight(CustomParts.get("oilcooler_water")));
        cooled("hot_air", CarType.BUGGY_FRAME, 0x46B0A8, "intake_cold_air pump_high_flow transmission_manual6 front_bug grille_closed lights_rally bumper_front_tube fenders_cycle door_tube windshield_low roof_open rear_tube taillights_smoked bumper_rear_tube "
                        + "skirts_rock cage_rally#46B0A8 rim_beadlock tire_all_terrain seat_crate shifter_sword gauges_led",
                engine("block_flat4", Grade.RACE, 0xD8DDE3, "crank_forged rods_forged pistons_forged gasket_copper heads_four_valve cam_race covers_finned"),
                Turbos.sized(geared("turbocore_single", Grade.SPORT, "turbobearings_ball compwheel_billet wastegate_external"), 52, 56, Sizes.Balanced.DEAD, 12),
                Turbos.sized(Fitted.tight(CustomParts.get("chargepipe_aluminum")), 2.5), Turbos.sized(Fitted.tight(CustomParts.get("intercooler_front")), 3.0),
                CoolSizes.made(Fitted.tight(CustomParts.get("oilcooler_plate")), 30, 24));
        add(CarType.CHOPPER_FRAME, 0x7A1420, "fork_extended clamps_chrome bars_ape clocks_single lamp_bates mudguard_blade tank_teardrop "
                + "saddle_king_queen tail_bobbed brakelight_tombstone engine_big_vtwin intake_teardrop ignition_points pipes_drag pump_bike "
                + "tire_bike_vintage pegs_forward sissy_tall mirror_bike_round panel_oil_tank");
        add(CarType.BOBBER_FRAME, 0x2B2C30, "fork_springer bars_drag clocks_single lamp_round mudguard_bobbed tank_peanut saddle_spring "
                + "tail_bobbed brakelight_round engine_vtwin gearbox_4 intake_teardrop ignition_points pipes_shorty rim_bike_colored "
                + "tire_bike_vintage brake_bike_drum panel_leather mirror_bike_bar_end");
        add(CarType.TOURER_FRAME, 0x1C3A6E, "clamps_chrome bars_pullback clocks_twin lamp_round mudguard_classic tank_fat saddle_touring "
                + "tail_stretched brakelight_cat_eye engine_big_vtwin gearbox_6 stator_high pipes_dual belt_drive sprocket_tall rim_bike_mag "
                + "tire_bike_whitewall brake_bike_twin pegs_floorboards pump_bike fairing_batwing bags_hard bags_top_box guard_highway panel_oval "
                + "mirror_bike_teardrop");
        add(CarType.SUPERBIKE_FRAME, 0xC81E1E, "fork_upside_down clamps_billet swingarm_race bars_clip_on clocks_digital lamp_led mudguard_sport "
                + "tank_sport saddle_sport tail_cowl brakelight_led engine_inline_four gearbox_race intake_ram_air ignition_mapped pipes_race "
                + "chain_gold sprocket_short rim_bike_race tire_bike_sport brake_bike_radial pegs_rearset battery_bike_lithium pump_bike "
                + "fairing_race radiator_bike_large mirror_bike_sport underglow_bike_neon");
        add(CarType.CAFE_FRAME, 0x1F4D36, "clamps_billet bars_clubman clocks_twin lamp_round mudguard_blade tank_cafe saddle_cafe tail_loop "
                + "brakelight_round intake_trumpets pipes_fishtail pegs_rearset panel_number mirror_bike_bar_end");
        add(CarType.MOTOCROSS_FRAME, 0xE0641C, "fork_long_travel clamps_billet swingarm_long_travel bars_motocross clocks_digital fairing_number "
                + "mudguard_motocross tank_motocross saddle_motocross tail_motocross brakelight_led engine_two_stroke intake_pods pipes_chamber "
                + "chain_gold sprocket_short tire_bike_knobby pegs_serrated battery_bike_lithium radiator_bike guard_skid_plate panel_shrouds");
        add(CarType.ADVENTURE_FRAME, 0xD9D2BE, "fork_upside_down swingarm_long_travel bars_motocross clocks_digital lamp_twin mudguard_motocross "
                + "tank_sport saddle_touring tail_loop brakelight_led engine_triple gearbox_6 ignition_mapped stator_high pipes_scrambler "
                + "chain_gold rim_bike_fat_spoke tire_bike_dual_sport brake_bike_twin pegs_serrated kickstand_center pump_bike fairing_beak "
                + "radiator_bike_large guard_skid_plate bags_panniers panel_mesh mirror_bike_round");
        add(CarType.MINI_BIKE_FRAME, 0x2F6FB0, "bars_mini_ape lamp_bates mudguard_bobbed tank_jerry saddle_banana tail_loop brakelight_round "
                + "engine_mower gearbox_4 intake_pods ignition_points pipes_shorty rim_bike_split tire_bike_dual_sport brake_bike_drum sissy_tall "
                + "mirror_bike_round");

        // On frames of their own.
        own("stub", "Stub", "compact micro pickup", "cabin=4 tail=-10 front_wheel=7 rear_wheel=7 width=6 ride=4", SPACE, STEEL, 1, 0xF2B21B, "engine_i4 bumper_front_tube lights_round hood_scoop rim_steel tire_all_terrain");
        own("long_night", "Long Night", "sport lowrider cruiser", "dash=26 belt=2 glass=-7 back=8 tail=12 rear_wheel=7 width=6", PERIMETER, STEEL, 0, 0x16181D, "engine_v12 rim_wire tire_whitewall exhaust_titanium");
        own("backdraft", "Backdraft", "roadster sport hot_rod rear", "dash=6 overhang=-4 width=10 glass=-4 rear_wheel=8 rear_track=6 ride=-1", CAGED, CHROMOLY, 16, 0xC22A22, "engine_v8 spoiler_gt rim_mesh tire_slick seat_race");
        own("tall_order", "Tall Order", "highboy off_road off_road", "front_wheel=8 rear_wheel=8 ride=12 width=8 glass=5 front_track=6 rear_track=6", CAGED, CHROMOLY, 2, 0x3F7D4E, "engine_diesel_i6 suspension_lift bumper_front_tube drive_four tire_mud");
        own("workhorse", "Workhorse", "van pickup hauler", "cabin=14 back=10 tail=16 belt=4 front_wheel=7 rear_wheel=8 width=8", LADDER, STEEL, 0, 0x2F63A6, "engine_diesel_i4 transmission_heavy drive_four suspension_heavy");
        own("featherweight", "Featherweight", "hot_rod roadster sport", "dash=10 cabin=-3 tail=-8 front_track=4 rear_wheel=7 belt=-1", SPACE, ALLOY, 0, 0xD8DDE3, "engine_i4 rim_wire seat_race");
        longHaul("mile_eater", "Mile Eater", "long_nose day_cab long_nose", "dash=16 back=44 width=2 hood_tip=-7 hood_middle=3 roof_front=-6 roof_middle=-3 roof_cabin=6 roof_behind=12 roof_tail=5 side_tip=-5", LADDER, CHROMOLY, 0,
                Paint.of(0x7A1230, PaintFinish.CANDY, null), "engine_long_v8 exhaust_mitre_stacks grille_rig bumper_front_texas hood_cleaners fenders_sweep windshield_bowtie cab_markers sleeper_show tank_saddle rim_ten_hole#D4D8DE "
                        + "trim=leather/buttons/7A1230/2A0A14/E8D0A0");
        longHaul("streamliner", "Streamliner", "coach coach coach", "cabin=1 lean_front=9 roof_front=-9 roof_middle=5 roof_cabin=3 roof_tail=-14 side_tip=-7 side_front=0 side_middle=3 side_cabin=1 side_tail=-9 lean_back=8 belt=2 glass=-3", CAGED, ALLOY, 1,
                Paint.of(0xC9CED6, PaintFinish.METALLIC, null), "engine_big_six trim=leather/pleats/8A4E26/8A4E26/F2E2BE");
        longHaul("recess", "Recess", "school_bus school_bus school_bus", "cabin=-3 front_wheel=8 rear_wheel=8 ride=8 tail=-6 roof_middle=4 hood_tip=3", PERIMETER, STEEL, 16,
                0xE8632A, "engine_v8 exhaust_stock");
        longHaul("night_owl", "Night Owl", "cabover cabover cabover", "back=26 glass=6 roof_front=-4 roof_middle=8 roof_cabin=18 roof_behind=22 roof_tail=14 lean_front=6 side_tip=-4", LADDER, STEEL, 2,
                0x27506B, "engine_screamer exhaust_single_stack sleeper_flat tank_saddle_square rim_ten_hole#D4D8DE");
        longHaul("moving_day", "Moving Day", "long_nose school_bus day_cab", "cabin=-3 back=10 hood_tip=-4 roof_front=-4 roof_middle=0 roof_tail=-5 width=2", CAGED, CHROMOLY, 0,
                0x3B5B3A, "engine_big_six exhaust_turnout_stacks door_school");
        longHaul("low_profile", "Low Profile", "day_cab day_cab day_cab", "dash=10 ride=-2 glass=-8 belt=-4 hood_tip=-8 roof_front=-4 roof_cabin=-6 side_tip=-7 sharp=1", CAGED, CHROMOLY, 16,
                Paint.of(0x24262B, PaintFinish.MATTE, null), "engine_long_v8 exhaust_quad_stacks tank_saddle_square");

        drawn("long_goodbye", "Long Goodbye", CarType.CHOPPER_FRAME, "rake=13 reach=8 head=3 swing=3 perch=1", SINGLE, STEEL, 1, 0x4B1E6E, TankDesign.Preset.COFFIN.design.withCap(TankDesign.Cap.MONZA), 0,
                BarsDesign.Preset.ZED.design.withFinish(BarsDesign.Finish.CHROME), 0, "fork_girder rim_bike_wire tail_ducktail");
        drawn("street_sweeper", "Street Sweeper", CarType.CAFE_FRAME, "rake=-3 head=2 seat=1 swing=4 room=1", TRELLIS, CHROMOLY, 16, 0x24272C, TankDesign.Preset.HUMP.design, 0, BarsDesign.Preset.TRACKER.design, 0xC22A22,
                "fork_upside_down swingarm_mono engine_triple gearbox_6 pipes_underseat brake_bike_radial rim_bike_cast#C22A22 tire_bike_sport saddle_sport tail_cowl lamp_twin brakelight_led clocks_digital panel_mesh "
                        + "mudguard_sport radiator_bike_large mirror_bike_bar_end");
        drawn("board_walk", "Board Walk", CarType.BOBBER_FRAME, "rake=-6 seat=3 reach=2 front_wheel=1 swing=4", SINGLE, STEEL, 1, 0x2F4A35, TankDesign.Preset.BOARD_TRACK.design, 0,
                BarsDesign.Preset.CLUBMAN.design.withMetal(BarsDesign.Metal.STEEL).withFinish(BarsDesign.Finish.BLACK), 0, "fork_girder rim_bike_wire saddle_spring mudguard_blade pipes_fishtail panel_leather lamp_bates");
        drawn("pocket_rocket", "Pocket Rocket", CarType.MINI_BIKE_FRAME, "head=5 reach=5 swing=7 room=1 engine=1 perch=2", SPARS, ALLOY, 0, 0xF2C318, TankDesign.Preset.CAFE.design.withFinish(TankDesign.Finish.PAINT), 0,
                BarsDesign.Preset.CLUBMAN.design.withFinish(BarsDesign.Finish.PAINT), 0x24272C, "fork_upside_down engine_two_stroke pipes_chamber saddle_sport tail_cowl brakelight_led clocks_digital lamp_led brake_bike_disc "
                        + "tire_bike_slick mudguard_sport sissy_grab_rail mirror_bike_bar_end");
        drawn("fat_chance", "Fat Chance", CarType.BOBBER_FRAME, "rake=8 reach=6 swing=8 bench=2 room=1 rear_wheel=1", SPINE, STEEL, 17, 0x1F7A78, TankDesign.Preset.FAT.design, 0,
                BarsDesign.Preset.DRAG.design.withGauge(3).withGrips(BarsDesign.Grips.FOAM), 0, "fork_telescopic engine_big_vtwin tail_ducktail saddle_solo rim_bike_solid tire_bike_whitewall pipes_drag belt_drive pegs_forward clamps_chrome");
        drawn("mule", "Mule", CarType.ADVENTURE_FRAME, "rake=3 head=4 seat=2 bench=4 swing=5", DOUBLE, CHROMOLY, 15, 0xB9915A, TankDesign.Preset.FAT.design.withSides(TankDesign.Sides.RUBBER).withTop(TankDesign.Top.STRAP).withCap(TankDesign.Cap.FLUSH), 0,
                BarsDesign.Preset.TRACKER.design.withFinish(BarsDesign.Finish.BLACK).withEnds(BarsDesign.Ends.WEIGHTS), 0, "bags_leather fairing_windshield lamp_round clocks_twin");
        bodies();
        byHand();
        allHands();
        sumOfItsParts();
        ownTwoHands();
        nothingStoreBought();
        quietHands();
        wholeNineYards();
        noseToTail();
    }

    private Examples() {
    }

    /** One more, for what a frame can be made into. */
    public record Wild(String id, CarType type, int color, Build build, Wiring wiring) {
        public ItemStack stack() {
            ItemStack stack = Examples.stack(type, build, color);
            Stripes stripes = stripes(id);
            if (!stripes.isNone()) {
                stack.set(ModDataComponents.STRIPES.get(), stripes);
            }
            if (!wiring.isNone()) {
                stack.set(ModDataComponents.WIRING.get(), wiring);
            }
            return stack;
        }
    }

    private static void wild(String id, CarType type, int color, String parts) {
        WILD.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    private static void rod(String id, CarType type, int color, String parts) {
        RODS.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    private static void weathered(String id, CarType type, int color, String parts) {
        WEATHERED.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    private static void duty(String id, CarType type, int color, String parts) {
        DUTY.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    private static void home(String id, CarType type, int color, String parts) {
        HOMES.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    private static void trip(String id, CarType type, int color, String parts) {
        TRIPS.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    /** What to go a long way in, with nobody at the other end. */
    public static List<Wild> trips() {
        return List.copyOf(TRIPS);
    }

    public static Wild trip(String id) {
        return TRIPS.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    private static void service(String id, CarType type, int color, String parts) {
        SERVICE.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    /** Trucks that bring the workshop along. */
    public static List<Wild> service() {
        return List.copyOf(SERVICE);
    }

    public static Wild service(String id) {
        return SERVICE.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** On a frame of its own, {@code template}'s sort, for a body with those three's {@code lines} (then "rear" if its engine's behind) and with {@code sizes}, in half pixels. */
    private static void own(String id, String name, String lines, String sizes, com.reiko.cars.chassis.FrameTemplate template, com.reiko.cars.chassis.FrameDesign.Metal metal, int finish, int color, String parts) {
        String[] whose = lines.split(" ");
        CarType[] types = new CarType[3];
        for (int i = 0; i < 3; i++) {
            types[i] = CarType.valueOf(whose[i].toUpperCase(java.util.Locale.ROOT) + "_FRAME");
        }
        int[] all = new int[com.reiko.cars.chassis.FrameDesign.Size.values().length];
        for (String size : sizes.isEmpty() ? new String[0] : sizes.split(" ")) {
            all[com.reiko.cars.chassis.FrameDesign.Size.valueOf(size.split("=")[0].toUpperCase(java.util.Locale.ROOT)).ordinal()] = Integer.parseInt(size.split("=")[1]);
        }
        com.reiko.cars.chassis.FrameDesign design = template.on(com.reiko.cars.chassis.FrameDesign.of(name, metal, finish, types[0], types[1], types[2], whose.length > 3, all, List.of(), List.of()));
        OWN.add(new Wild(id, design.type(), color, over(design, color, parts), Wiring.NONE));
    }

    /**
     * A motorcycle that's all somebody's own idea: its frame is {@code template}'s sort, started from {@code type} and pulled about as {@code stance} says, in half pixels, and it has that tank and those
     * handlebars, in those colors if they aren't 0.
     */
    private static Build motorcycle(String name, CarType type, String stance, com.reiko.cars.chassis.FrameTemplate template, com.reiko.cars.chassis.FrameDesign.Metal metal, int finish, int color, TankDesign tank,
            int coat, BarsDesign bars, int trim, String parts) {
        int[] all = new int[com.reiko.cars.chassis.FrameDesign.Stance.values().length];
        for (String each : stance.split(" ")) {
            all[com.reiko.cars.chassis.FrameDesign.Stance.valueOf(each.split("=")[0].toUpperCase(java.util.Locale.ROOT)).ordinal()] = Integer.parseInt(each.split("=")[1]);
        }
        com.reiko.cars.chassis.FrameDesign design = template.on(com.reiko.cars.chassis.FrameDesign.of(name, metal, finish, type, type, type, false, all, List.of(), List.of()));
        return over(design, color, parts).with(PartSlot.FUEL_TANK, Fitted.tight(CustomParts.get(TankDesign.PART).with(tank)).withColor(coat == 0 ? color : coat))
                .with(PartSlot.STEERING_WHEEL, Fitted.tight(CustomParts.get(BarsDesign.PART).with(bars)).withColor(trim == 0 ? color : trim));
    }

    private static void drawn(String id, String name, CarType type, String stance, com.reiko.cars.chassis.FrameTemplate template, com.reiko.cars.chassis.FrameDesign.Metal metal, int finish, int color, TankDesign tank,
            int coat, BarsDesign bars, int trim, String parts) {
        DRAWN.add(new Wild(id, type, color, motorcycle(name, type, stance, template, metal, finish, color, tank, coat, bars, trim, parts), Wiring.NONE));
    }

    /** Motorcycles somebody's drawn from the ground up: a very long one, one for town, one from a hundred years ago, a very small one, a wide one, and one that carries things. */
    public static List<Wild> drawn() {
        return List.copyOf(DRAWN);
    }

    public static Wild drawn(String id) {
        return DRAWN.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** A big rig or a bus somebody might have drawn: {@code sizes} may have lines among them. */
    private static void longHaul(String id, String name, String lines, String sizes, com.reiko.cars.chassis.FrameTemplate template, com.reiko.cars.chassis.FrameDesign.Metal metal, int finish, int color, String parts) {
        com.reiko.cars.chassis.FrameDesign design = lined(name, lines, sizes, template, metal, finish);
        LONG.add(new Wild(id, design.type(), color, over(design, color, parts), Wiring.NONE));
    }

    /** A big rig's or a bus's frame off three of them, with its sizes and its lines as {@code sizes} says. */
    private static com.reiko.cars.chassis.FrameDesign lined(String name, String lines, String sizes, com.reiko.cars.chassis.FrameTemplate template, com.reiko.cars.chassis.FrameDesign.Metal metal, int finish) {
        CarType[] types = java.util.Arrays.stream(lines.split(" ")).map(each -> CarType.valueOf(each.toUpperCase(java.util.Locale.ROOT) + "_FRAME")).toArray(CarType[]::new);
        com.reiko.cars.chassis.FrameDesign design = com.reiko.cars.chassis.FrameDesign.of(name, metal, finish, types[0], types[1], types[2], false, new int[0], List.of(), List.of());
        Map<String, Integer> all = new java.util.HashMap<>();
        for (String size : sizes.split(" ")) {
            all.put(size.split("=")[0], Integer.parseInt(size.split("=")[1]));
        }
        for (com.reiko.cars.chassis.FrameDesign.Measure measure : design.measures()) {
            Integer size = all.remove(measure.id());
            design = size == null ? design : design.with(measure, size);
        }
        if (!all.isEmpty()) {
            throw new IllegalArgumentException(name + " has no " + all.keySet());
        }
        return template.on(design);
    }

    /** Big rigs and buses on frames of their own. */
    public static List<Wild> rigs() {
        return List.copyOf(LONG);
    }

    public static Wild rig(String id) {
        return LONG.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Motorcycles in bodywork that somebody's made for them: each has a fairing, a tail and a saddle that aren't like anybody else's. */
    private static void bodies() {
        // One to go fast on, with nothing on it that came out of a box but what makes it go.
        bodied("tailwind", CarType.CAFE_FRAME, motorcycle("Tailwind", CarType.CAFE_FRAME, "rake=-2 reach=1 head=1 swing=3 room=1", DOUBLE, CHROMOLY, 16, 0x1C4FA0, TankDesign.Preset.CAFE.design.withFinish(TankDesign.Finish.PAINT), 0,
                        BarsDesign.Preset.CLUBMAN.design.withFinish(BarsDesign.Finish.BLACK), 0, "fork_upside_down clamps_billet clocks_twin lamp_led mudguard_sport brakelight_led engine_inline_four gearbox_6 intake_trumpets "
                                + "pipes_race rim_bike_wire tire_bike_sport brake_bike_radial pegs_rearset chain_gold pump_bike radiator_bike"), 0x1C4FA0,
                Said.with(FairingDesign.Preset.RACE.design, "stripe=BELOW stripe_color=WHITE number=28"), Said.with(TailDesign.Preset.BEE_STING.design, "stripe=BELOW stripe_color=WHITE number=28"), SaddleDesign.Preset.CAFE.design);
        bodied("paper_cut", CarType.SUPERBIKE_FRAME, build(CarType.SUPERBIKE_FRAME, 0x2A2D34, "fork_upside_down clamps_billet swingarm_race bars_clip_on clocks_digital lamp_led mudguard_sport tank_sport brakelight_led engine_inline_four "
                        + "gearbox_race intake_ram_air ignition_mapped pipes_underseat chain_gold sprocket_short rim_bike_race#DC2C26 tire_bike_slick brake_bike_radial pegs_rearset battery_bike_lithium pump_bike radiator_bike_large mirror_bike_bar_end"), 0x2A2D34,
                FairingDesign.Preset.STEALTH.design, TailDesign.Preset.WASP.design, SaddleDesign.Preset.RACE.design);
        bodied("dust_devil", CarType.ADVENTURE_FRAME, build(CarType.ADVENTURE_FRAME, 0xDCCBA4, "fork_long_travel swingarm_long_travel bars_motocross clocks_digital lamp_twin mudguard_motocross tank_sport brakelight_led engine_triple gearbox_6 "
                        + "ignition_mapped stator_high pipes_scrambler chain_gold rim_bike_fat_spoke tire_bike_knobby brake_bike_twin pegs_serrated kickstand_center pump_bike radiator_bike_large guard_skid_plate panel_mesh mirror_bike_round"), 0xDCCBA4,
                FairingDesign.Preset.RALLY.design, TailDesign.Preset.SPORT.design, SaddleDesign.Preset.ENDURO.design);
        // (It's a duck.)
        bodied("sitting_duck", CarType.BOBBER_FRAME, build(CarType.BOBBER_FRAME, 0xF4C61E, "fork_springer bars_pullback clocks_single lamp_bates mudguard_bobbed tank_peanut brakelight_round engine_vtwin gearbox_4 intake_teardrop ignition_points "
                        + "pipes_shorty rim_bike_solid#F07C1E tire_bike_whitewall brake_bike_drum mirror_bike_round"), 0xF4C61E,
                Said.with(FairingDesign.Preset.BIKINI.design, "nose=BEAK screen=AMBER stripe=NOSE stripe_color=ORANGE"),
                TailDesign.Preset.DUCKTAIL.design, SaddleDesign.Preset.SPRUNG.design);
        bodied("bat_out_of_town", CarType.CHOPPER_FRAME, build(CarType.CHOPPER_FRAME, 0x32174A, "fork_telescopic clamps_chrome bars_mini_ape clocks_single lamp_round mudguard_classic tank_teardrop brakelight_cat_eye engine_big_vtwin "
                        + "intake_teardrop pipes_fishtail pump_bike rim_bike_mag tire_bike_vintage pegs_forward mirror_bike_teardrop panel_oval"), 0x32174A,
                FairingDesign.Preset.BATWING.design, Said.with(TailDesign.Preset.SKIRTED.design, "stripe=NONE"), SaddleDesign.Preset.OUTLAW.design);
        bodied("easy_chair", CarType.TOURER_FRAME, build(CarType.TOURER_FRAME, 0x5C1A1B, "clamps_chrome bars_pullback clocks_twin lamp_round mudguard_classic tank_fat brakelight_cat_eye engine_big_vtwin gearbox_6 stator_high pipes_dual "
                        + "belt_drive sprocket_tall rim_bike_mag tire_bike_whitewall brake_bike_twin pegs_floorboards pump_bike guard_highway panel_oval mirror_bike_teardrop"), 0x5C1A1B,
                Said.with(FairingDesign.Preset.TOURER.design, "stripe=FLASH stripe_color=CREAM"),
                Said.with(TailDesign.Preset.VALANCED.design, "stripe=FLASH stripe_color=CREAM"), SaddleDesign.Preset.ARMCHAIR.design);
        bodied("bubble_trouble", CarType.MINI_BIKE_FRAME, build(CarType.MINI_BIKE_FRAME, 0x27A7A0, "bars_clubman lamp_bates mudguard_bobbed tank_cafe brakelight_round engine_two_stroke intake_pods pipes_chamber rim_bike_split tire_bike_slick "
                        + "brake_bike_disc mirror_bike_bar_end"), 0x27A7A0,
                FairingDesign.Preset.BUBBLE.design, TailDesign.Preset.BUM_STOP.design, SaddleDesign.Preset.BANANA.design);
    }

    private static void bodied(String id, CarType type, Build build, int color, ShapedDesign... designs) {
        BODIED.add(new Wild(id, type, color, dressed(build, color, designs), Wiring.NONE));
    }

    /** {@code build} in that fairing, tail and saddle. */
    private static Build dressed(Build build, int color, ShapedDesign... designs) {
        for (ShapedDesign design : designs) {
            PartSlot slot = design instanceof FairingDesign ? PartSlot.FRONT_END : design instanceof TailDesign ? PartSlot.REAR_BODY : PartSlot.SEATS;
            build = build.with(slot, Fitted.tight(CustomParts.get(design.part()).with(design)).withColor(color));
        }
        return build;
    }

    public static List<Wild> bodied() {
        return List.copyOf(BODIED);
    }

    public static Wild bodied(String id) {
        return BODIED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Cars on frames of their own, no two of them the same shape. */
    public static List<Wild> own() {
        return List.copyOf(OWN);
    }

    public static Wild own(String id) {
        return OWN.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /**
     * One with hardly a thing on it that came out of a box: its frame's been drawn, its body laid up in carbon fiber, and its engine, headers, turbo,
     * gears, brakes, wheels, tires and lights are all made for it.
     */
    private static void byHand() {
        int[] sizes = new int[com.reiko.cars.chassis.FrameDesign.Size.values().length];
        sizes[com.reiko.cars.chassis.FrameDesign.Size.DASH.ordinal()] = 10;
        sizes[com.reiko.cars.chassis.FrameDesign.Size.WIDTH.ordinal()] = 8;
        sizes[com.reiko.cars.chassis.FrameDesign.Size.FRONT_WHEEL.ordinal()] = 6;
        sizes[com.reiko.cars.chassis.FrameDesign.Size.REAR_WHEEL.ordinal()] = 8;
        sizes[com.reiko.cars.chassis.FrameDesign.Size.REAR_TRACK.ordinal()] = 5;
        sizes[com.reiko.cars.chassis.FrameDesign.Size.RIDE.ordinal()] = -1;
        com.reiko.cars.chassis.FrameDesign design = CAGED.on(com.reiko.cars.chassis.FrameDesign.of("No Half Measures", CHROMOLY, 6, CarType.SPORT_FRAME, CarType.ROADSTER_FRAME, CarType.SPORT_FRAME, false,
                sizes, List.of(), List.of()));
        FrameKind frame = FrameKind.of(design);
        int color = 0x12805C;
        Build build = over(design, color, "intake_cold_air pump_high_flow radiator_race battery_heavy ignition_race exhaust_titanium tips_titanium suspension_arms springs_race shocks_race sway_bar_blade steering_ratio "
                + "seat_race wheel_sport dash_race shifter_short gauges_pillar bias_pedals mirror_race spoiler_gt hood_vented fenders_wide trim=suede/plain/1D1F24/1D1F24/12805C");
        BrakeDesign ahead = BrakeDesign.Preset.CERAMICS.design.withName("NO HALF").withHat(DyeColor.GREEN);
        Fitted[] made = {
                engine("block_i6", Grade.RACE, 0x12805C, "crank_forged rods_titanium pistons_forged gasket_copper heads_four_valve cam_race valves_titanium timing_gears oil_pan_deep covers_finned flywheel_light"),
                Turbos.sized(geared("turbocore_single", Grade.RACE, "turbobearings_ceramic turbinewheel_aluminide compwheel_billet turbinehousing_twin_scroll compcover_ported wastegate_external"), 60, 66,
                        Sizes.Balanced.DEAD, 8),
                Fitted.tight(CustomParts.get(HeaderDesign.PART).with(HeaderDesign.Preset.TURBO.of(HeaderLayout.I6).withMetal(HeaderDesign.Metal.INCONEL))),
                Turbos.sized(Fitted.tight(CustomParts.get("chargepipe_titanium")), 3.0), Turbos.sized(Fitted.tight(CustomParts.get("intercooler_front")), 4.0), Fitted.tight(CustomParts.get("blowoff_vented")),
                Cases.cut(geared("gearcase_dog", Grade.RACE, "gear_straight synchro_dog gearbearings_ceramic gearshafts_billet gearcover_finned clutch_twin pressureplate_race"), 18, 23, 27, 30, 33, 35),
                geared("driveline_rear", Grade.RACE, "propshaft_carbon joints_cv"),
                Cases.cut(geared("axlehousing_aluminum", Grade.RACE, "carrier_clutch ringpinion_race axleshafts_drilled diffcover_girdle"), 10),
                Fitted.tight(CustomParts.get("lights_handmade").with(com.reiko.cars.glass.LampPreset.EVIL_EYES.design)),
                Fitted.tight(CustomParts.get("taillights_handmade").with(com.reiko.cars.glass.LampPreset.SCANNER.design)),
        };
        for (Fitted each : made) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        com.reiko.cars.wheels.RimDesign rim = com.reiko.cars.wheels.RimDesign.PLAIN.withSpokes(com.reiko.cars.wheels.RimDesign.Spokes.SPLIT).withCount(6).withWidth(1).withDepth(2)
                .withSize(com.reiko.cars.wheels.Size.BIG).withLip(com.reiko.cars.wheels.RimDesign.Lip.POLISHED).withCap(com.reiko.cars.wheels.RimDesign.Cap.CENTER_LOCK).withMetal(com.reiko.cars.wheels.RimDesign.Metal.MAGNESIUM);
        com.reiko.cars.wheels.TireDesign tire = com.reiko.cars.wheels.TireDesign.PLAIN.withTread(com.reiko.cars.wheels.TreadPattern.Preset.SPORT.pattern).withRubber(com.reiko.cars.wheels.TireDesign.Rubber.SOFT)
                .withWidth(2).withSize(com.reiko.cars.wheels.Size.BIG).withWall(com.reiko.cars.wheels.TireDesign.Wall.GOLD).withName("BY HAND");
        for (int i = 0; i < 4; i++) {
            PartSlot at = PartSlot.RIMS.get(i);
            build = build.with(PartSlot.BRAKES.get(i), Fitted.tight(CustomParts.get("brake_handmade").with(i < 2 ? ahead : ahead.withSize(2).withCaliper(BrakeDesign.Caliper.FOUR))).withColor(0xE8C02A))
                    .with(at, Fitted.tight(CustomParts.get(rim.part()).with(rim)).withColor(0xC9A24B)).with(at.wheelmate(), Fitted.tight(CustomParts.get(tire.part()).with(tire)));
        }
        for (PartSlot slot : build.slots()) {
            Fitted light = build.get(slot).withComposite(slot.kind == PartKind.HOOD || slot.kind == PartKind.SPOILER ? Samples.FORGED : Composite.CARBON);
            if (light.composite() != null) {
                build = build.with(slot, slot.kind == PartKind.FRONT || slot.kind == PartKind.FENDERS || slot.kind == PartKind.REAR || slot.kind == PartKind.DOOR ? light.withColor(color) : light);
            }
        }
        Fitted control = build.get(PartSlot.BRAKE_BALANCE);
        BY_HAND.add(new Wild("no_half_measures", design.type(), color, build.with(PartSlot.BRAKE_BALANCE,
                control.withSetting(control.setting() + new com.reiko.cars.brakes.Stopping(frame, build).stepsOff(1.0))), Wiring.NONE));
    }

    /** Six wheels, and everything that makes it go (or tells how fast) by hand: the engine, a supercharger with carburetors on top of it, headers, and the dashboard. */
    private static void allHands() {
        int color = 0x0F5C63;
        CustomPart block = CustomParts.get("block_big_v8");
        Build build = build(CarType.CRUISER_FRAME, color, "stretch=12 xaxle_drive steering_crab radiator_race battery_heavy ignition_race alternator_high exhaust_x_pipe tips_chrome transmission_heavy diff_locking "
                + "suspension_coilover brake_ceramic front_shark grille_bars lights_quad bumper_front_chrome hood_cutout fenders_flared door_two_tone windshield_tinted roof_hard rear_fastback taillights_tall "
                + "bumper_rear_chrome skirts_sport spoiler_lip mirror_chrome rim_muscle#D8DCE2 tire_slick seat_leather wheel_wood shifter_pistol trim=leather/diamonds/B8642A/B8642A/F2E6C8")
                .with(PartSlot.ENGINE, engine("block_big_v8", Grade.RACE, 0xB8642A, "crank_forged rods_forged pistons_forged gasket_copper heads_aluminum cam_sport covers_finned oil_pan_deep"));
        build = Blowers.driven(build.with(PartSlot.BOOST, Blowers.cut(geared("blowercase_big", Grade.RACE, "blowerbearings_angular blowerrotors_billet blowergears_straight blowernose_heavy blowerbase_plain blowerbypass_panel"),
                new RotorCut(14.0, RotorCut.Lobes.THREE, 80, 9, RotorCut.Even.DEAD))), "crankpulley_billet", 7.0, "blowerpulley_billet", 5.0, "blowerbelt_race");
        for (Fitted each : List.of(
                FuelSystems.jetted(geared("carb_four", Grade.RACE, "throats_annular floatbowl_race jets_emulsion squirter_piston airhorn_cleaner"), 50.0, block, new EnginePower(build.get(PartSlot.ENGINE), build).boost),
                FuelSystems.sized(geared("pumpbody_twin", Grade.RACE, "pumpmotor_brushless pumprotor_gerotor strainer_fine"), PartSlot.PUMP_ROTOR, 40.0),
                FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_braided")), 0.625),
                Fitted.tight(CustomParts.get("fueltank_cell")).withSetting(new TankShape(11, 3, 7, 3, TankShape.Weld.FINE).setting()),
                Fitted.tight(CustomParts.get(HeaderDesign.PART).with(HeaderPipes.ready(HeaderDesign.Preset.LONG_TUBE, block))),
                Fitted.tight(CustomParts.get(com.reiko.cars.dashboard.DashDesign.PART).with(com.reiko.cars.dashboard.DashPreset.HOT_ROD.design.draft().named("All Hands").done())).withColor(color))) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        TOGETHER.add(new Wild("all_hands", CarType.CRUISER_FRAME, color, build, Wiring.NONE));
    }

    /** One you couldn't buy a thing for: an engine cast from scratch, with nitrous on it and a radiator soldered up to go with that, a face of its own, and what's held on to while it goes. */
    private static void sumOfItsParts() {
        int color = 0x6E1B3C;
        Fitted engine = poured(new BlockDesign(BlockLayout.V12, false, 84, 76, BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.THICK), Grade.SPORT, 0xC9A24B,
                "crank_forged rods_forged pistons_forged gasket_copper heads_aluminum cam_sport timing_gears covers_finned oil_pan_deep flywheel_light");
        Build build = build(CarType.ROADSTER_FRAME, color, "intake_triple pump_high_flow battery_heavy alternator_high ignition_race exhaust_x_pipe tips_titanium transmission_sequential diff_locking suspension_coilover "
                + "brake_ceramic front_shark lights_swept hood_vented fenders_wide door_sculpted windshield_tinted roof_open rear_fastback taillights_bar skirts_sport mirror_race rim_forged#C9A24B tire_slick "
                + "seat_leather trim=leather/diamonds/E9DCC3/6E1B3C/C9A24B").with(PartSlot.ENGINE, engine);
        build = build.with(PartSlot.FUEL_PUMP, FuelSystems.sized(geared("pumpbody_twin", Grade.RACE, "pumpmotor_brushless pumprotor_turbine strainer_fine"), PartSlot.PUMP_ROTOR, 40.0))
                .with(PartSlot.FUEL_LINES, FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_braided")), 0.75))
                .with(PartSlot.HEADERS, Fitted.tight(CustomParts.get(HeaderDesign.PART).with(HeaderPipes.ready(HeaderDesign.Preset.RACE, engine.part()))))
                .with(PartSlot.DASHBOARD, Fitted.tight(CustomParts.get(com.reiko.cars.dashboard.DashDesign.PART).with(com.reiko.cars.dashboard.DashPreset.HOT_ROD.design)).withColor(color))
                .with(PartSlot.STEERING_WHEEL, Fitted.tight(CustomParts.get(GripDesign.WHEEL).with(GripPreset.TRACK_DAY.design.with(Choice.THREAD, com.reiko.cars.dashboard.DashColor.GOLD).named("Sum of Its Parts"))))
                .with(PartSlot.SHIFTER, Fitted.tight(CustomParts.get(GripDesign.KNOB).with(GripPreset.SHORT_THROW.design.named("Sum of Its Parts"))));
        for (KitDesign each : List.of(KitPreset.SHARK_BITE.design, KitPreset.TRACK_NOSE.design, KitPreset.DIFFUSER.design, KitPreset.DUCKTAIL.design)) {
            build = build.with(each.what.slot, Fitted.tight(CustomParts.get(each.part()).with(each)).withColor(color));
        }
        build = build.with(PartSlot.NITROUS, NitrousSystems.rolled(geared("nosbottle_aluminum", Grade.RACE, "siphon_swinging bottlevalve_highflow bottlewarmer_heater"), 1, 18, 50));
        double[] shots = {100.0, 100.0};
        String[] stages = {"nosstage_plate", "nosstage_fogger"};
        for (int i = 0; i < shots.length; i++) {
            build = build.with(PartSlot.STAGES.get(i), NitrousSystems.jetted(geared(stages[i], Grade.RACE, "nossolenoid_big gassolenoid_race nosjets_flared"), build, shots[i]));
        }
        build = build.with(PartSlot.NITROUS_LINES, Fitted.tight(CustomParts.get("nosline_hard")).withSetting(LineSize.forPower(220.0)))
                .with(PartSlot.NITROUS_CONTROLLER, Fitted.tight(CustomParts.get("noscontrol_stages")).withSetting(new ShotPlan(10, ShotPlan.REDLINE, 3, 6, 0, 7).setting()))
                .with(PartSlot.PURGE, Fitted.tight(CustomParts.get("purge_lit")).withColor(0xFFB040));
        build = build.with(PartSlot.RADIATOR, CoolingSystem.within(FrameKind.of(CarType.ROADSTER_FRAME), CoolingSystem.sized(
                        CoolingSystem.cored(geared("radcore_aluminum", Grade.RACE, "radfan_twin shroud_ducted radcap_high overflow_tank"), 82.5, 35.0, 2, 16, Solder.FINE), PartSlot.FAN, 35.0, 9, 30)))
                .with(PartSlot.WATER_PUMP, CoolingSystem.sized(geared("waterpump_billet", Grade.RACE, "impeller_closed thermostat_cool"), PartSlot.IMPELLER, 68.0))
                .with(PartSlot.COOLANT_HOSES, CoolSizes.made(Fitted.tight(CustomParts.get("coolhose_silicone")).withColor(0xC9A24B), 48.0))
                .with(PartSlot.OIL_COOLER, CoolSizes.made(Fitted.tight(CustomParts.get("oilcooler_plate")), 30, 30));
        TOGETHER.add(new Wild("sum_of_its_parts", CarType.ROADSTER_FRAME, color, build, Wiring.NONE));
    }

    /** And one that never sees a gas station: a frame somebody drew, a motor they wound, cells they rolled, and a fork and shocks they filled to carry all that. */
    private static void quietHands() {
        int color = 0x1F5A42;
        CarType type = CarType.CAFE_FRAME;
        int[] stance = new int[com.reiko.cars.chassis.FrameDesign.Stance.values().length];
        com.reiko.cars.chassis.FrameDesign design = TRELLIS.on(com.reiko.cars.chassis.FrameDesign.of("Quiet Hands", CHROMOLY, 0, type, type, type, false, stance, List.of(), List.of()));
        Build build = over(design, color, "engine_hub_motor clamps_billet swingarm_dual clocks_digital lamp_round mudguard_blade gearbox_single pack_bike_four bms_smart cooler_plate port_ring saddle_cafe tail_cowl brakelight_led "
                + "pegs_rearset chain_gold rim_bike_wire#C9A24B tire_bike_sport brake_bike_radial mirror_bike_bar_end")
                .with(PartSlot.STEERING_WHEEL, Fitted.tight(CustomParts.get(BarsDesign.PART).with(BarsDesign.Preset.CLUBMAN.design.withFinish(BarsDesign.Finish.BLACK))).withColor(color));
        build = charged(build, "block_hub_motor", Grade.RACE, 0xC9A24B, "inverter_carbide jacket_oil", CoilPreset.GILDED, CoilPreset.EVERY_OTHER, CellPreset.EVERYDAY);
        // (It's a good deal heavier than one that burns gas.)
        SpringDesign fork = SpringPreset.GOLD_RUSH.design.with(com.reiko.cars.springs.Pick.RATE, 17).with(com.reiko.cars.springs.Pick.SQUASH, 9).with(com.reiko.cars.springs.Pick.REBOUND, 9);
        SpringDesign shocks = SpringPreset.BANANA.design.with(com.reiko.cars.springs.Pick.RATE, 13).with(com.reiko.cars.springs.Pick.SQUASH, 7).with(com.reiko.cars.springs.Pick.REBOUND, 7).with(com.reiko.cars.springs.Pick.COLOR, com.reiko.cars.dashboard.DashColor.GOLD);
        build = build.with(PartSlot.FRONT_SUSPENSION, Fitted.tight(CustomParts.get(fork.part()).with(fork))).with(PartSlot.REAR_SHOCKS, Fitted.tight(CustomParts.get(shocks.part()).with(shocks)));
        TOGETHER.add(new Wild("quiet_hands", type, color, build, Wiring.NONE));
    }

    /** One that's had a bench to itself for every last thing on it: all its metal's been beaten, its seats sewn, its springs wound, its muffler packed, and there's a box in the trunk that only fits this one. It has a tow ball, too. */
    private static void nothingStoreBought() {
        CarType type = CarType.CRUISER_FRAME;
        int color = 0x1F5A42;
        int gold = 0xC9A24B;
        Fitted engine = poured(new BlockDesign(BlockLayout.V8, false, 96, 86, BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.THICK), Grade.SPORT, 0xB4683C,
                "crank_forged rods_forged pistons_forged gasket_copper heads_aluminum cam_sport covers_finned oil_pan_deep flywheel_light");
        Build build = build(type, color, "intake_triple radiator_race pump_high_flow battery_heavy alternator_high ignition_race exhaust_dual tips_chrome transmission_manual6 diff_limited suspension_arms sway_bar_blade "
                + "steering_quick front_retro windshield_tinted rear_notchback skirts_boards mirror_chrome speaker_component amp_tube trim=leather/diamonds/7A3B1E/8C4A28/F0D9B0").with(PartSlot.ENGINE, engine);
        SheetMetal steel = SheetMetal.STEEL;
        build = skinned(build, type, color, com.reiko.cars.sheet.Samples.bulge(steel), com.reiko.cars.sheet.Samples.hips(steel), com.reiko.cars.sheet.Samples.creased(steel), com.reiko.cars.sheet.Samples.bubbles(steel),
                com.reiko.cars.sheet.Samples.ducktail(steel));
        for (KitDesign each : List.of(KitPreset.BRIGHTWORK.design, KitPreset.BIG_CHROME.design, KitPreset.BRIGHT_TAIL.design.draft().put(com.reiko.cars.bodykit.KitThing.of(com.reiko.cars.bodykit.KitThing.Kind.BALL, 0, 18)).done())) {
            build = build.with(each.what.slot, Fitted.tight(CustomParts.get(each.part()).with(each)).withColor(color));
        }
        build = build.with(PartSlot.HEADERS, Fitted.tight(CustomParts.get(HeaderDesign.PART).with(HeaderPipes.ready(HeaderDesign.Preset.LONG_TUBE, engine.part()))));
        com.reiko.cars.wheels.RimDesign rim = com.reiko.cars.wheels.RimDesign.PLAIN.withSpokes(com.reiko.cars.wheels.RimDesign.Spokes.SPLIT).withCount(5).withWidth(1).withDepth(1).withLip(com.reiko.cars.wheels.RimDesign.Lip.POLISHED);
        com.reiko.cars.wheels.TireDesign tire = com.reiko.cars.wheels.TireDesign.PLAIN.withTread(com.reiko.cars.wheels.TreadPattern.Preset.SPORT.pattern).withWidth(1).withWall(com.reiko.cars.wheels.TireDesign.Wall.GOLD).withName("BY HAND");
        for (int i = 0; i < 4; i++) {
            PartSlot at = PartSlot.RIMS.get(i);
            build = build.with(PartSlot.BRAKES.get(i), Fitted.tight(CustomParts.get("brake_handmade").with(BrakeDesign.Preset.CERAMICS.design.withHat(DyeColor.YELLOW))).withColor(gold))
                    .with(at, Fitted.tight(CustomParts.get(rim.part()).with(rim)).withColor(gold)).with(at.wheelmate(), Fitted.tight(CustomParts.get(tire.part()).with(tire)));
        }
        SpringDesign springs = SpringPreset.CORNER_CARVER.design.with(com.reiko.cars.springs.Pick.COLOR, com.reiko.cars.dashboard.DashColor.GOLD);
        for (Fitted each : List.of(
                Fitted.tight(CustomParts.get("lights_handmade").with(com.reiko.cars.glass.LampPreset.HALOS.design)),
                Fitted.tight(CustomParts.get("taillights_handmade").with(com.reiko.cars.glass.LampPreset.AFTERBURNERS.design)),
                Fitted.tight(CustomParts.get(com.reiko.cars.dashboard.DashDesign.PART).with(com.reiko.cars.dashboard.DashPreset.GRAND_TOURER.design)).withColor(color),
                Fitted.tight(CustomParts.get(GripDesign.WHEEL).with(GripPreset.GENTLEMAN.design)), Fitted.tight(CustomParts.get(GripDesign.KNOB).with(GripPreset.OLD_TIMER.design)),
                Fitted.tight(CustomParts.get(SeatDesign.PART).with(SeatPreset.GRAND_TOURER.design)))) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        // (92 x 38 x 74 cm: a hair more, and it won't go in.)
        BoxDesign box = BoxPreset.OLD_OAK.design.sized(34, 9, 29).with(BoxChoice.SIZE, 2).with(BoxChoice.WOOD, BoxWood.WALNUT).arranged().named("Nothing Store-Bought");
        build = build.with(PartSlot.SUBWOOFER, Fitted.tight(CustomParts.get(BoxDesign.PART).with(box)));
        for (PartSlot slot : List.of(PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS, PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS)) {
            SpringDesign design = slot == PartSlot.FRONT_SPRINGS || slot == PartSlot.REAR_SPRINGS ? springs : SpringPreset.SUNDAY_BEST.design;
            build = build.with(slot, Fitted.tight(CustomParts.get(design.part()).with(design)));
        }
        build = build.with(PartSlot.MUFFLER, Fitted.tight(CustomParts.get(com.reiko.cars.mufflers.MufflerDesign.PART).with(MufflerPipes.ready(com.reiko.cars.mufflers.MufflerPreset.TWO_FACED, build))));
        TOGETHER.add(new Wild("nothing_store_bought", type, color, build, Wiring.NONE));
    }

    /** The biggest thing there is to make by hand: a rig that's drawn from its bumper to its fifth wheel, with twelve cylinders of diesel somebody cast, and bars round whoever drives it that follow its roof. */
    private static void wholeNineYards() {
        int color = 0x1B4F72;
        int gold = 0xC9A24B;
        Fitted engine = poured(new BlockDesign(BlockLayout.V12, true, 100, 100, BlockDesign.Metal.IRON, BlockDesign.Walls.THICK), Grade.SPORT, gold,
                "crank_forged rods_forged pistons_forged gasket_copper heads_aluminum cam_sport timing_gears covers_finned oil_pan_deep flywheel_heavy");
        com.reiko.cars.chassis.FrameDesign design = lined("Whole Nine Yards", "long_nose day_cab long_nose", "dash=14 back=40 width=2 hood_tip=-5 hood_middle=2 roof_front=-5 roof_middle=2 roof_cabin=9 roof_behind=11 roof_tail=2 side_tip=-5 side_front=-1 "
                + "lean_front=3", LADDER, CHROMOLY, 0);
        Build build = over(design, color, "intake_triple radiator_race pump_high_flow battery_heavy alternator_high exhaust_mitre_stacks transmission_13_speed diff_locking hood_cleaners fenders_sweep windshield_bowtie cab_markers sleeper_show tank_saddle "
                + "trim=leather/buttons/1B4F72/12202E/E8D0A0").with(PartSlot.ENGINE, engine);
        for (KitDesign each : List.of(KitPreset.EGG_CRATE.design, KitPreset.BIG_CHROME.design, KitPreset.WORK_STEP.design)) {
            build = build.with(each.what.slot, Fitted.tight(CustomParts.get(each.part()).with(each)).withColor(color));
        }
        com.reiko.cars.cage.CageDesign cage = CagePreset.SHOW.design(com.reiko.cars.cage.CageRoom.of(FrameKind.of(design))).with(com.reiko.cars.cage.Pick.PAD_COLOR, 0x1B4F72).with(com.reiko.cars.cage.Pick.THREAD, 0xE8D0A0);
        for (Fitted each : List.of(
                Fitted.tight(CustomParts.get("lights_handmade").with(com.reiko.cars.glass.LampPreset.HALOS.design)),
                Fitted.tight(CustomParts.get("taillights_handmade").with(com.reiko.cars.glass.LampPreset.THREE_BARS.design)),
                Fitted.tight(CustomParts.get(com.reiko.cars.dashboard.DashDesign.PART).with(com.reiko.cars.dashboard.DashPreset.COMMAND.design)).withColor(color),
                Fitted.tight(CustomParts.get(GripDesign.WHEEL).with(GripPreset.LONG_HAUL.design)), Fitted.tight(CustomParts.get(GripDesign.KNOB).with(GripPreset.HEAVYWEIGHT.design)),
                Fitted.tight(CustomParts.get(SeatDesign.PART).with(SeatPreset.MILLION_MILES.design)), Fitted.tight(CustomParts.get(com.reiko.cars.cage.CageDesign.PART).with(cage)))) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        com.reiko.cars.wheels.RimDesign rim = com.reiko.cars.wheels.RimDesign.PLAIN.withSpokes(com.reiko.cars.wheels.RimDesign.Spokes.SPLIT).withCount(8).withSize(com.reiko.cars.wheels.Size.BIG).withLip(com.reiko.cars.wheels.RimDesign.Lip.POLISHED);
        com.reiko.cars.wheels.TireDesign tire = com.reiko.cars.wheels.TireDesign.PLAIN.withSize(com.reiko.cars.wheels.Size.BIG).withWidth(2).withWall(com.reiko.cars.wheels.TireDesign.Wall.LETTERS).withName("NINE YARDS");
        for (int i = 0; i < 4; i++) {
            PartSlot at = PartSlot.RIMS.get(i);
            build = build.with(PartSlot.BRAKES.get(i), Fitted.tight(CustomParts.get("brake_handmade").with(BrakeDesign.Preset.CERAMICS.design.withHat(DyeColor.YELLOW))).withColor(gold))
                    .with(at, Fitted.tight(CustomParts.get(rim.part()).with(rim)).withColor(gold)).with(at.wheelmate(), Fitted.tight(CustomParts.get(tire.part()).with(tire)));
        }
        TOGETHER.add(new Wild("whole_nine_yards", design.type(), color, build, Wiring.NONE));
    }

    /** And the most of a motorcycle anybody's made: frame, engine, fork, shocks, tank and bars, and all it wears from its windscreen to its license plate. */
    private static void noseToTail() {
        int color = 0x1B4F72;
        CarType type = CarType.CAFE_FRAME;
        Fitted engine = poured(new BlockDesign(BlockLayout.TRIPLE, false, 80, 60, BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.THICK), Grade.SPORT, 0xC9A24B,
                "crank_forged rods_forged pistons_forged heads_aluminum cam_sport covers_finned flywheel_light");
        Build build = motorcycle("Nose to Tail", type, "rake=-1 reach=1 head=1 swing=3 room=1 seat=1", TRELLIS, CHROMOLY, 0, color, TankDesign.Preset.CAFE.design.withFinish(TankDesign.Finish.PAINT), 0,
                BarsDesign.Preset.CLUBMAN.design.withFinish(BarsDesign.Finish.BLACK), 0, "clamps_billet swingarm_dual clocks_digital lamp_led mudguard_sport brakelight_led gearbox_race intake_ram_air ignition_mapped pipes_underseat rim_bike_race#C9A24B "
                        + "tire_bike_sport brake_bike_radial pegs_rearset chain_gold pump_bike radiator_bike_large mirror_bike_bar_end").with(PartSlot.ENGINE, engine);
        SpringDesign fork = SpringPreset.GOLD_RUSH.design;
        SpringDesign shocks = SpringPreset.BANANA.design.with(com.reiko.cars.springs.Pick.COLOR, com.reiko.cars.dashboard.DashColor.GOLD);
        build = build.with(PartSlot.FRONT_SUSPENSION, Fitted.tight(CustomParts.get(fork.part()).with(fork))).with(PartSlot.REAR_SHOCKS, Fitted.tight(CustomParts.get(shocks.part()).with(shocks)));
        TOGETHER.add(new Wild("nose_to_tail", type, color, dressed(build, color, Said.with(FairingDesign.Preset.HALF.design, "stripe=BELOW stripe_color=GOLD number=8"),
                Said.with(TailDesign.Preset.SPORT.design, "stripe=BELOW stripe_color=GOLD number=8"), SaddleDesign.Preset.STREET.design), Wiring.NONE));
    }

    /** The same on two wheels: its frame, its gas tank and its handlebars are drawn, and its engine's cast. */
    private static void ownTwoHands() {
        int color = 0x6E1B3C;
        Build build = motorcycle("Own Two Hands", CarType.CAFE_FRAME, "rake=2 reach=2 head=1 swing=3 room=1", DOUBLE, CHROMOLY, 0, color, TankDesign.Preset.CAFE.design.withFinish(TankDesign.Finish.PAINT), 0,
                BarsDesign.Preset.CLUBMAN.design.withFinish(BarsDesign.Finish.BLACK), 0, "fork_upside_down clamps_billet clocks_twin lamp_round mudguard_blade saddle_cafe tail_cowl brakelight_round gearbox_6 intake_trumpets "
                        + "pipes_dual rim_bike_wire#C9A24B tire_bike_sport brake_bike_radial pegs_rearset chain_gold pump_bike mirror_bike_bar_end")
                .with(PartSlot.ENGINE, poured(new BlockDesign(BlockLayout.VTWIN, false, 98, 92, BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.THICK), Grade.SPORT, 0xC9A24B,
                        "crank_forged rods_forged pistons_forged heads_aluminum cam_sport covers_finned flywheel_light"));
        TOGETHER.add(new Wild("own_two_hands", CarType.CAFE_FRAME, color, build, Wiring.NONE));
    }

    /** One with every one of {@code panels} on it, wherever they go; {@code bare}, if they're to be left in their metal. */
    private static void shaped(String id, CarType type, int color, boolean bare, String parts, PanelShape... panels) {
        SHAPED.add(new Wild(id, type, color, skinned(build(type, color, parts), type, bare ? null : color, panels), Wiring.NONE));
    }

    /** {@code build} with {@code panels} on it, wherever they go: painted {@code color}, or bare metal if that's null. */
    private static Build skinned(Build build, CarType type, @org.jetbrains.annotations.Nullable Integer color, PanelShape... panels) {
        FrameKind frame = FrameKind.of(type).shaped(build.work());
        for (PanelShape shape : panels) {
            Fitted panel = Fitted.tight(CustomParts.get(shape.panel.part)).withShape(shape).withColor(color == null ? shape.metal.bare : color);
            for (PartSlot slot : shape.panel.slots()) {
                build = frame.takes(slot, panel.part()) ? build.with(slot, panel) : build;
            }
        }
        return build;
    }

    /** What's come off a Sheet Metal Bench, from one end to the other. */
    public static List<Wild> shaped() {
        return List.copyOf(SHAPED);
    }

    public static Wild shaped(String id) {
        return SHAPED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** What people build by hand, all on one car, round after round; and on one motorcycle. */
    public static List<Wild> together() {
        return List.copyOf(TOGETHER);
    }

    /** Where it all comes together. */
    public static List<Wild> handmade() {
        return List.copyOf(BY_HAND);
    }

    private static void farm(String id, CarType type, int color, String parts) {
        FARM.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    /** More tractors and combines: for hay, for snow, for show and for corn. */
    public static List<Wild> farm() {
        return List.copyOf(FARM);
    }

    public static Wild farm(String id) {
        return FARM.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Vans, trucks and buses to live in, or to sell lunch out of. */
    public static List<Wild> homes() {
        return List.copyOf(HOMES);
    }

    public static Wild home(String id) {
        return HOMES.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    private static void wired(String id, CarType type, int color, String parts, List<Circuit> circuits, String... names) {
        WIRED.add(new Wild(id, type, color, build(type, color, parts), new Wiring(circuits, 0, List.of(names))));
    }

    private static void assisted(String id, CarType type, int color, String parts, List<Circuit> circuits) {
        ASSISTED.add(new Wild(id, type, color, build(type, color, parts), circuits.isEmpty() ? Wiring.NONE : new Wiring(circuits, 0, List.of())));
    }

    /** One whose panels are all made of {@code composite}: with the weave showing, but for those that are {@code painted}. */
    private static void light(String id, CarType type, int color, String parts, Composite composite, PartKind... painted) {
        Build build = build(type, color, parts);
        for (PartSlot slot : build.slots()) {
            Fitted steel = build.get(slot);
            Fitted made = steel.withComposite(composite);
            build = made.composite() == null ? build : build.with(slot, List.of(painted).contains(steel.part().kind()) ? made.withColor(steel.color()) : made);
        }
        LIGHT.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** With bodies of carbon fiber and the like: a sports car, a pickup and a motorcycle. */
    public static List<Wild> light() {
        return List.copyOf(LIGHT);
    }

    public static Wild light(String id) {
        return LIGHT.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Cars that do some of the driving themselves. */
    public static List<Wild> assisted() {
        return List.copyOf(ASSISTED);
    }

    public static Wild assisted(String id) {
        return ASSISTED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    private static void electric(String id, CarType type, int color, String parts, @org.jetbrains.annotations.Nullable Fitted motor) {
        Build build = build(type, color, parts);
        ELECTRIC.add(new Wild(id, type, color, motor == null ? build : build.with(PartSlot.ENGINE, motor), Wiring.NONE));
    }

    /** One whose engine, gearbox, driveline and axle are all {@code built} by hand, with a computer that's been set up for it: so much boost and revs, a launch, and how careful with its spark. */
    private static void geared(String id, CarType type, int color, String parts, String computer, int boost, int limit, int launch, int careful, Fitted... built) {
        Build build = build(type, color, parts);
        for (Fitted each : built) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        CustomPart part = CustomParts.get(computer);
        com.reiko.cars.tune.EngineTune tune = com.reiko.cars.tune.Managed.dialedIn(part, build.part(PartSlot.ENGINE), boost, limit, launch, careful);
        GEARED.add(new Wild(id, type, color, build.with(PartSlot.ENGINE_COMPUTER, Fitted.tight(part).withTune(tune)), Wiring.NONE));
    }

    /** Cars with a gearbox, a driveline and an axle built up by hand, their gears cut for one thing each: getting to the next corner, going far, and pulling. */
    public static List<Wild> geared() {
        return List.copyOf(GEARED);
    }

    public static Wild geared(String id) {
        return GEARED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with an {@code engine} and a {@code turbo} built up by hand, and {@code pipes} and a {@code cooler} made to a size, in inches, and a valve on those if it has one. */
    private static void blown(String id, CarType type, int color, String parts, Fitted engine, Fitted turbo, String pipes, double wide, String cooler, double thick, String valve) {
        Build build = build(type, color, parts).with(PartSlot.ENGINE, engine).with(PartSlot.BOOST, turbo)
                .with(PartSlot.CHARGE_PIPES, Turbos.sized(Fitted.tight(CustomParts.get(pipes)), wide)).with(PartSlot.INTERCOOLER, Turbos.sized(Fitted.tight(CustomParts.get(cooler)), thick));
        BLOWN.add(new Wild(id, type, color, valve.isEmpty() ? build : build.with(PartSlot.BLOW_OFF, Fitted.tight(CustomParts.get(valve))), Wiring.NONE));
    }

    /** Turbos built up by hand, for one thing each: being there already, being worth the wait, never letting up, and hills. */
    public static List<Wild> blown() {
        return List.copyOf(BLOWN);
    }

    public static Wild blown(String id) {
        return BLOWN.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with an {@code engine} and a {@code blower} built up by hand, {@code belt} round two pulleys turned to a size, in inches, and what {@code more} there is on it. */
    private static void driven(String id, CarType type, int color, String parts, Fitted engine, Fitted blower, String crank, double crankInches, String pulley, double inches, String belt, Fitted... more) {
        Build build = Blowers.driven(build(type, color, parts).with(PartSlot.ENGINE, engine).with(PartSlot.BOOST, blower), crank, crankInches, pulley, inches, belt);
        for (Fitted each : more) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        DRIVEN.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** Superchargers built up by hand, one of each sort: to go to work with, to make the neighbors move, to run cold, and to pull harder the faster it goes. */
    public static List<Wild> driven() {
        return List.copyOf(DRIVEN);
    }

    public static Wild driven(String id) {
        return DRIVEN.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One whose engine, and all that feeds it, is {@code made} by hand: its carburetors or its injection, its pump, its lines and its tank. */
    private static void fed(String id, CarType type, int color, String parts, Fitted... made) {
        Build build = build(type, color, parts);
        for (Fitted each : made) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        FED.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** What feeds them built up by hand, five ways: three carburetors in a row, one for every cylinder, a throttle for every cylinder, enough for a turbo, and enough not to stop. */
    public static List<Wild> fed() {
        return List.copyOf(FED);
    }

    public static Wild fed(String id) {
        return FED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** A stage of nitrous, and how many horsepower it's to spray: which jets that takes depends on what car it's on. */
    private record Shot(Fitted stage, double horsepower) {
    }

    private static Shot shot(Fitted stage, double horsepower) {
        return new Shot(stage, horsepower);
    }

    /** One whose {@code engine} gets nitrous that's built by hand: {@code bottles}, {@code lines} as thick as that takes, a {@code controller} that does what's planned, a {@code purge} if there is one, a fuel {@code pump} built by hand if an ordinary one won't do, and up to three shots. */
    private static void sprayed(String id, CarType type, int color, String parts, Fitted engine, Fitted bottles, String lines, String controller, @org.jetbrains.annotations.Nullable ShotPlan plan, String purge,
            int light, @org.jetbrains.annotations.Nullable Fitted pump, Shot... shots) {
        Build build = build(type, color, parts).with(PartSlot.ENGINE, engine).with(PartSlot.NITROUS, bottles);
        build = pump == null ? build : build.with(PartSlot.FUEL_PUMP, pump).with(PartSlot.FUEL_LINES, FuelSizes.sized(Fitted.tight(CustomParts.get("fuelline_braided")), 0.75)); // (what's sprayed wants its fuel from somewhere)
        double all = 0.0;
        for (int i = 0; i < shots.length; i++) {
            build = build.with(PartSlot.STAGES.get(i), NitrousSystems.jetted(shots[i].stage, build, shots[i].horsepower));
            all += shots[i].horsepower;
        }
        build = build.with(PartSlot.NITROUS_LINES, Fitted.tight(CustomParts.get(lines)).withSetting(LineSize.forPower(all * 1.1)));
        Fitted control = Fitted.tight(CustomParts.get(controller));
        build = build.with(PartSlot.NITROUS_CONTROLLER, plan == null ? control : control.withSetting(plan.setting()));
        if (!purge.isEmpty()) {
            Fitted pipes = Fitted.tight(CustomParts.get(purge));
            build = build.with(PartSlot.PURGE, light == 0 ? pipes : pipes.withColor(light));
        }
        SPRAYED.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** Nitrous built up by hand, four ways: under a hood nobody'd look twice at, a cold one with a light in it, three shots in a row, and one for a diesel. */
    public static List<Wild> sprayed() {
        return List.copyOf(SPRAYED);
    }

    public static Wild sprayed(String id) {
        return SPRAYED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One that's kept cool, or not, by what somebody's {@code made} for it: its radiator, its water pump, its hoses, and what cools its oil. */
    private static void cooled(String id, CarType type, int color, String parts, Fitted... made) {
        Build build = build(type, color, parts).without(PartSlot.RADIATOR); // (one that the wind cools has none)
        for (Fitted each : made) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        COOLED.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** {@code body} with nothing in those places. */
    private static Fitted without(Fitted body, PartSlot... slots) {
        Build inside = body.inside();
        for (PartSlot slot : slots) {
            inside = inside.without(slot);
        }
        return body.withInside(inside);
    }

    /** What keeps them cool built up by hand, six ways: two fans and a thousand horsepower, no fan at all, for the desert, all copper, for eighty tons, and with no water in it. */
    public static List<Wild> cooled() {
        return List.copyOf(COOLED);
    }

    public static Wild cooled(String id) {
        return COOLED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with headers made by hand from {@code bends} for whichever engine it has, and painted {@code coat} if that isn't 0. */
    private static void piped(String id, CarType type, int color, String parts, HeaderDesign.Preset bends, int coat) {
        Build build = build(type, color, parts);
        Fitted headers = Fitted.tight(CustomParts.get(HeaderDesign.PART).with(HeaderPipes.ready(bends, build.part(PartSlot.ENGINE))));
        PIPED.add(new Wild(id, type, color, build.with(PartSlot.HEADERS, coat == 0 ? headers : headers.withColor(coat)), Wiring.NONE));
    }

    /** One with a muffler (or two) made by hand from {@code start} for whichever engine it has, and painted {@code coat} if that isn't 0. */
    private static void muffled(String id, CarType type, int color, String parts, com.reiko.cars.mufflers.MufflerPreset start, int coat) {
        Build build = build(type, color, parts);
        com.reiko.cars.mufflers.MufflerDesign design = MufflerPipes.ready(start, build);
        Fitted muffler = Fitted.tight(CustomParts.get(com.reiko.cars.mufflers.MufflerDesign.PART).with(coat == 0 ? design : design.withFinish(com.reiko.cars.mufflers.MufflerDesign.Finish.PAINTED)));
        MUFFLED.add(new Wild(id, type, color, build.with(PartSlot.MUFFLER, coat == 0 ? muffler : muffler.withColor(coat)), Wiring.NONE));
    }

    /** On mufflers made by hand, four ways: one you can't hear, one that only looks mean, one that whistles, and one with a valve in. */
    public static List<Wild> muffled() {
        return List.copyOf(MUFFLED);
    }

    /** One with an engine of {@code design}, which somebody's cast. */
    private static Fitted poured(BlockDesign design, Grade grade, int color, String parts) {
        return Engines.with(CustomParts.get(BlockDesign.PART).with(design), grade, parts(parts).toArray(CustomPart[]::new)).withColor(color);
    }

    private static void cast(String id, CarType type, int color, String parts, Fitted engine) {
        CAST.add(new Wild(id, type, color, build(type, color, parts).with(PartSlot.ENGINE, engine), Wiring.NONE));
    }

    /** With engines that were cast by hand, or are a motorcycle's and were built by hand: sixteen cylinders, eight in a row, two in a shoebox, five and a turbo, and four on two wheels. */
    public static List<Wild> cast() {
        return List.copyOf(CAST);
    }

    public static Wild cast(String id) {
        return CAST.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with a motor and a battery made by hand: {@code coils} and {@code rotor} in {@code housing}, and as many modules of {@code cells} as its case has room for. */
    private static void wound(String id, CarType type, int color, String parts, String housing, Grade grade, int metal, String inside, CoilPreset coils, CoilPreset rotor, CellPreset cells) {
        CustomPart whole = CustomParts.get(housing.replace("block_", "engine_"));
        WOUND.add(new Wild(id, type, color, charged(build(type, color, whole.id() + " " + parts), housing, grade, metal, inside, coils, rotor, cells), Wiring.NONE));
    }

    /** {@code build} with such a motor in it, and its battery full of such modules. */
    private static Build charged(Build build, String housing, Grade grade, int metal, String inside, CoilPreset coils, CoilPreset rotor, CellPreset cells) {
        Fitted motor = engine(housing, grade, metal, inside);
        build = build.with(PartSlot.ENGINE, motor.withInside(motor.inside().with(PartSlot.STATOR, Fitted.tight(coils.design.made())).with(PartSlot.ROTOR, Fitted.tight(rotor.design.made()))));
        int room = build.slots().stream().map(build::part).filter(java.util.Objects::nonNull).mapToInt(part -> (int) part.stat("modules")).max().orElse(0);
        for (PartSlot slot : PartSlot.MODULES.subList(0, room)) {
            build = build.with(slot, Fitted.tight(cells.design.made()));
        }
        return build;
    }

    /** With motors wound and batteries made by hand: four motorcycles that plug in, and two cars. */
    public static List<Wild> wound() {
        return List.copyOf(WOUND);
    }

    public static Wild wound(String id) {
        return WOUND.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Three with exhaust headers somebody bent and welded: tangled, howling, and lopsided on purpose. */
    public static List<Wild> piped() {
        return List.copyOf(PIPED);
    }

    public static Wild piped(String id) {
        return PIPED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** An axle's wheels, both sides alike: camber in tenths of a degree, toe in twentieths, and caster in halves over the usual. */
    private static com.reiko.cars.setup.Alignment wheels(int camber, int toe, int caster) {
        return new com.reiko.cars.setup.Alignment(camber, camber, toe, toe, caster, 0, 0, 0, 0);
    }

    /** One with its suspension picked piece by piece ({@code rear} for what's only at the back), its wheels lined up, and its knobs turned: see {@code Knob}. */
    private static void setUp(String id, CarType type, int color, String parts, String rear, com.reiko.cars.setup.Alignment front, com.reiko.cars.setup.Alignment back, int... knobs) {
        Build build = build(type, color, parts);
        for (CustomPart part : rear.isEmpty() ? List.<CustomPart>of() : parts(rear)) {
            build = build.with(PartSlot.of(part.kind()).getLast(), Fitted.tight(part).withColor(part.factoryColor()));
        }
        build = build.with(PartSlot.FRONT_SUSPENSION, build.get(PartSlot.FRONT_SUSPENSION).withAlign(front)).with(PartSlot.REAR_SUSPENSION, build.get(PartSlot.REAR_SUSPENSION).withAlign(back));
        for (int i = 0; i < knobs.length; i++) {
            build = com.reiko.cars.setup.Knob.ALL.get(i).set(build, knobs[i]);
        }
        SET_UP.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** Four that have been on an alignment rack: for a mountain road, for going round it sideways, for standing about, and for where there isn't one. */
    public static List<Wild> setUp() {
        return List.copyOf(SET_UP);
    }

    public static Wild setUp(String id) {
        return SET_UP.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with brakes made by hand, those at the front to {@code front} and in that color, and the balance set right for a dry road. */
    private static void braked(String id, CarType type, int color, String parts, BrakeDesign front, int ahead, BrakeDesign rear, int behind) {
        Build build = build(type, color, parts);
        CustomPart plain = CustomParts.get("brake_handmade");
        for (int i = 0; i < 4; i++) {
            build = build.with(PartSlot.BRAKES.get(i), Fitted.tight(plain.with(i < 2 ? front : rear)).withColor(i < 2 ? ahead : behind));
        }
        Fitted control = build.get(PartSlot.BRAKE_BALANCE);
        int off = new com.reiko.cars.brakes.Stopping(FrameKind.of(type), build).stepsOff(1.0);
        BRAKED.add(new Wild(id, type, color, build.with(PartSlot.BRAKE_BALANCE, control.withSetting(control.setting() + off)), Wiring.NONE));
    }

    private static void axled(String id, CarType type, int color, String parts) {
        AXLED.add(new Wild(id, type, color, build(type, color, parts), Wiring.NONE));
    }

    /** Eight with more wheels than anybody needs, or that turn more of them: six that push, eight that walk sideways, and one that parks where nothing else will. */
    public static List<Wild> axled() {
        return List.copyOf(AXLED);
    }

    public static Wild axled(String id) {
        return AXLED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Three that stop on discs somebody turned: on a track, down a mountain, and outside a theater. */
    public static List<Wild> braked() {
        return List.copyOf(BRAKED);
    }

    public static Wild braked(String id) {
        return BRAKED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with a grille, bumpers and a spoiler somebody drew: those of them in {@code kit}. */
    private static void kitted(String id, CarType type, int color, String parts, KitDesign... kit) {
        Build build = build(type, color, parts);
        for (KitDesign each : kit) {
            build = build.with(each.what.slot, Fitted.tight(CustomParts.get(each.part()).with(each)).withColor(color));
        }
        KITTED.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** Three whose grilles, bumpers and spoilers somebody drew. */
    public static List<Wild> kitted() {
        return List.copyOf(KITTED);
    }

    public static Wild kitted(String id) {
        return KITTED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with a dashboard somebody drew, and what its switches work. */
    private static void dashed(String id, CarType type, int color, String parts, com.reiko.cars.dashboard.DashDesign dash, List<Circuit> circuits, String... names) {
        Build build = build(type, color, parts).with(PartSlot.DASHBOARD, Fitted.tight(CustomParts.get(com.reiko.cars.dashboard.DashDesign.PART).with(dash)).withColor(color));
        DASHED.add(new Wild(id, type, color, build, circuits.isEmpty() ? Wiring.NONE : new Wiring(circuits, 0, List.of(names))));
    }

    /** One with a steering wheel and a gear lever somebody carved. */
    private static void held(String id, CarType type, int color, String parts, GripDesign wheel, GripDesign knob) {
        Build build = build(type, color, parts).with(PartSlot.STEERING_WHEEL, Fitted.tight(CustomParts.get(GripDesign.WHEEL).with(wheel))).with(PartSlot.SHIFTER, Fitted.tight(CustomParts.get(GripDesign.KNOB).with(knob)));
        HELD.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** One that sits on what somebody's wound and filled: springs, then shocks (or a fork, then what's behind), each for both ends or for front and back; and clicked round, front and back. */
    private static void sprung(String id, CarType type, int color, String parts, Clicks front, Clicks back, SpringDesign... own) {
        Build build = build(type, color, parts);
        java.util.Set<What> had = java.util.EnumSet.noneOf(What.class);
        for (SpringDesign each : own) {
            List<PartSlot> slots = each.what == What.FORK ? List.of(PartSlot.FRONT_SUSPENSION) : each.what == What.COILOVER ? List.of(PartSlot.REAR_SHOCKS)
                    : each.what == What.SHOCKS ? List.of(PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS) : List.of(PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS);
            for (PartSlot slot : had.add(each.what) ? slots : slots.subList(1, 2)) { // (a second one of the same is for the back)
                build = build.with(slot, Fitted.tight(CustomParts.get(each.part()).with(each)));
            }
        }
        for (PartSlot slot : List.of(PartSlot.FRONT_SUSPENSION, PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS)) {
            Fitted fitted = build.get(slot);
            if (fitted != null && Clicks.takes(fitted.part())) {
                Clicks clicks = slot == PartSlot.REAR_SHOCKS ? back : front;
                for (Clicks.Which which : Clicks.Which.values()) {
                    fitted = Clicks.turned(fitted, which, clicks.get(which));
                }
                build = build.with(slot, fitted);
            }
        }
        SPRUNG.add(new Wild(id, type, color, build, Wiring.NONE));
    }

    /** On springs, shocks and forks of somebody's own: three cars, and three motorcycles. */
    public static List<Wild> sprung() {
        return List.copyOf(SPRUNG);
    }

    public static Wild sprung(String id) {
        return SPRUNG.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with a speaker box somebody built. */
    private static void loud(String id, CarType type, int color, String parts, BoxDesign box) {
        LOUD.add(new Wild(id, type, color, build(type, color, parts).with(PartSlot.SUBWOOFER, Fitted.tight(CustomParts.get(BoxDesign.PART).with(box))), Wiring.NONE));
    }

    /** Four to be heard coming, with speaker boxes made to fit them. */
    public static List<Wild> loud() {
        return List.copyOf(LOUD);
    }

    public static Wild loud(String id) {
        return LOUD.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Three to hold on to: one for a Sunday, one for a track, and one that takes both arms. */
    public static List<Wild> held() {
        return List.copyOf(HELD);
    }

    public static Wild held(String id) {
        return HELD.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with seats somebody made. */
    private static void seated(String id, CarType type, int color, String parts, SeatDesign seats) {
        SEATED.add(new Wild(id, type, color, build(type, color, parts).with(PartSlot.SEATS, Fitted.tight(CustomParts.get(SeatDesign.PART).with(seats))), Wiring.NONE));
    }

    /** Three with seats somebody made: one that holds on to whoever's in it, one for two, and one for a king. */
    public static List<Wild> seated() {
        return List.copyOf(SEATED);
    }

    public static Wild seated(String id) {
        return SEATED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One with a roll cage somebody bent, for its cabin; plated, if there's a {@code plating}. */
    private static void caged(String id, CarType type, int color, String parts, CagePreset preset, java.util.function.UnaryOperator<com.reiko.cars.cage.CageDesign> own, @org.jetbrains.annotations.Nullable com.reiko.cars.plating.Plating plating) {
        CustomPart cage = CustomParts.get(com.reiko.cars.cage.CageDesign.PART).with(own.apply(preset.design(com.reiko.cars.cage.CageRoom.of(FrameKind.of(type)))));
        Fitted fitted = Fitted.tight(cage);
        BARRED.add(new Wild(id, type, color, build(type, color, parts).with(PartSlot.ROLL_CAGE, plating == null ? fitted : fitted.withPlating(plating)), Wiring.NONE));
    }

    /** Three with cages somebody bent and welded: a gold one for a songbird, one with rungs, and one that's all ribs. */
    public static List<Wild> caged() {
        return List.copyOf(BARRED);
    }

    public static Wild caged(String id) {
        return BARRED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Three to sit in: one for going to dinner in, one for after that, and one for getting home the other way. */
    public static List<Wild> dashed() {
        return List.copyOf(DASHED);
    }

    public static Wild dashed(String id) {
        return DASHED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One that's all electric, with everything in it built up by hand; one that's half; and one with an engine that only charges it. */
    public static List<Wild> electric() {
        return List.copyOf(ELECTRIC);
    }

    public static Wild electric(String id) {
        return ELECTRIC.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** A circuit with the wire and the fuse it needs: nothing here draws more than a train horn. */
    private static Circuit circuit(Source source, int color, Device... devices) {
        int bits = 0;
        for (Device device : devices) {
            bits |= device.bit();
        }
        boolean heavy = java.util.Arrays.stream(devices).anyMatch(device -> device == Device.HORN || device == Device.SMOKE || device == Device.TOP || device.slot == PartSlot.DOOR_OPENERS);
        return new Circuit(source, bits, color, heavy, heavy ? 30 : 10, Circuit.State.OK, false);
    }

    /** Hot rods, and one that's been in the body shop for a year. */
    public static List<Wild> rods() {
        return List.copyOf(RODS);
    }

    public static Wild rod(String id) {
        return RODS.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Cars with a switch for everything, and cars with a screen and an alarm, all wired up. */
    public static List<Wild> wired() {
        return List.copyOf(WIRED);
    }

    public static Wild wired(String id) {
        return WIRED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** One for the snow, one for the desert, and one for whatever it's doing out there. */
    public static List<Wild> weathered() {
        return List.copyOf(WEATHERED);
    }

    public static Wild weathered(String id) {
        return WEATHERED.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Police cars, fire engines, an ambulance and tow trucks. */
    public static List<Wild> duty() {
        return List.copyOf(DUTY);
    }

    public static Wild duty(String id) {
        return DUTY.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    /** Cars on tracks, cars that swim, one with a jet on its back, and two that would sooner not have a road. */
    public static List<Wild> wild() {
        return List.copyOf(WILD);
    }

    public static Wild wild(String id) {
        return WILD.stream().filter(each -> each.id.equals(id)).findFirst().orElseThrow();
    }

    private static void add(CarType type, int color, String parts) {
        BUILDS.put(type, build(type, color, parts));
        COLORS.put(type, color);
    }

    private static Build build(CarType type, int color, String parts) {
        return build(FrameKind.of(type), color, parts);
    }

    private static Build build(FrameKind frame, int color, String parts) {
        // (One with a color of its own has it after a #; and an axle past the second how far it is behind the back one, after an @.)
        EnumMap<PartKind, Integer> colors = new EnumMap<>(PartKind.class);
        List<CustomPart> own = new ArrayList<>();
        List<CustomPart> front = new ArrayList<>(); // (what only the front wheels have, after a "front:")
        Upholstery cover = null;
        List<Fitted> axles = new ArrayList<>();
        int chop = 0;
        int stretch = 0;
        for (String name : parts.split(" ")) {
            if (name.startsWith("trim=")) { // everything inside it, covered: fabric, pattern, and its three colors
                String[] trim = name.substring(5).split("/");
                cover = new Upholstery(Fabric.byId(trim[0]), Stitch.byId(trim[1]), Integer.parseInt(trim[2], 16), Integer.parseInt(trim[3], 16), Integer.parseInt(trim[4], 16));
                continue;
            }
            if (name.startsWith("chop=")) { // this much out of its roof, front and back
                chop = Integer.parseInt(name.substring(5));
                continue;
            }
            if (name.startsWith("stretch=")) { // this much let into its middle
                stretch = Integer.parseInt(name.substring(8));
                frame = frame.shaped(new Metalwork(Metalwork.Form.PLAIN.stretched(stretch), 0L, 0L));
                continue;
            }
            if (name.startsWith("xaxle_")) {
                String[] at = name.split("@");
                CustomPart axle = CustomParts.get(at[0]);
                axles.add(Fitted.tight(axle).withColor(axle.factoryColor()).withSetting(at.length > 1 ? Integer.parseInt(at[1]) : 0));
                continue;
            }
            if (name.startsWith("front:")) {
                front.add(CustomParts.get(name.substring(6)));
                continue;
            }
            String[] id = name.split("#");
            own.add(CustomParts.get(id[0]));
            if (id.length > 1) {
                colors.put(own.getLast().kind(), Integer.parseInt(id[1], 16));
            }
        }
        List<CustomPart> all = new ArrayList<>();
        FrameKind on = frame;
        for (CustomPart part : ordinary(frame)) {
            if (own.stream().noneMatch(other -> other.kind() == part.kind() && other.isFork() == part.isFork() && isFrontAxle(other) == isFrontAxle(part))) {
                all.add(part);
            }
        }
        all.addAll(own);
        if (own.stream().anyMatch(part -> part.stat("fuel") == 2.0F)) {
            // An electric car has no use for these.
            all.removeIf(part -> switch (part.kind()) {
                case INTAKE, IGNITION, ALTERNATOR, BATTERY, PUMP, EXHAUST -> true;
                default -> false;
            });
        } else if (own.stream().anyMatch(part -> part.stat("fuel") == 1.0F)) {
            all.removeIf(part -> part.kind() == PartKind.IGNITION);
        }
        EnumMap<PartSlot, Fitted> build = new EnumMap<>(PartSlot.class);
        int room = all.stream().mapToInt(part -> (int) part.stat("modules")).max().orElse(0);
        for (int i = 0; i < axles.size(); i++) {
            build.put(PartSlot.EXTRA_AXLES.get(i), axles.get(i));
        }
        for (CustomPart part : all) {
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (on.takes(slot, part) && !(slot.isExtra() && !build.containsKey(slot.extraAxle())) && !(PartSlot.MODULES.contains(slot) && PartSlot.MODULES.indexOf(slot) >= room)) {
                    build.put(slot, Fitted.tight(part).withColor(colors.getOrDefault(part.kind(), Build.isOwnColor(slot, frame.bike) || CustomPartItem.isTwoColored(part) ? part.factoryColor() : color)).withCover(cover));
                }
            }
        }
        for (CustomPart part : front) {
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (slot.corner() < 2 && on.takes(slot, part)) {
                    build.put(slot, Fitted.tight(part).withColor(colors.getOrDefault(part.kind(), CustomPartItem.isTwoColored(part) ? part.factoryColor() : color)));
                }
            }
        }
        // Tracks go where the wheels would.
        Build wheels = Build.of(build);
        for (int corner = 0; corner < 4; corner++) {
            if (Tracks.covers(wheels, corner)) {
                build.remove(PartSlot.RIMS.get(corner));
                build.remove(PartSlot.TIRES.get(corner));
            }
        }
        Build made = Build.of(build);
        return chop == 0 && stretch == 0 ? made : made.withWork(new Metalwork(Metalwork.Form.PLAIN.chopped(chop).stretched(stretch), 0L, 0L));
    }

    private static boolean isFrontAxle(CustomPart part) {
        return part.id().startsWith("farm_axle_");
    }

    /** The everyday parts for something on {@code frame}, whether or not there's a place on it for each: nothing in there's dear, and it all goes together. */
    public static List<CustomPart> ordinary(FrameKind frame) {
        return parts(frame.toy != null ? ORDINARY_TOY : frame.bike ? ORDINARY_BIKE : frame.farm ? ORDINARY_TRACTOR : ORDINARY);
    }

    private static List<CustomPart> parts(String ids) {
        return java.util.Arrays.stream(ids.split(" ")).map(CustomParts::get).toList();
    }

    /** Engines built by hand to go with them: one for low down, two for high up, one for boost, one that'll never let you down, and one for forty tons. */
    public static List<Fitted> engines() {
        return List.of(
                engine("block_v8", Grade.STOCK, 0x2A5096, "cam_torque heads_aluminum crank_stroker pistons_high covers_finned flywheel_heavy"),
                engine("block_i4", Grade.SPORT, 0xB03A2E, "crank_light rods_titanium pistons_race gasket_steel heads_four_valve cam_race valves_titanium "
                        + "timing_gears oil_pan_dry flywheel_light covers_coil"),
                engine("block_i6", Grade.SPORT, 0x505A5F, "crank_forged rods_forged pistons_forged gasket_copper heads_four_valve cam_sport valves_dual "
                        + "timing_chain oil_pan_deep covers_tall"),
                engine("block_rotary", Grade.SPORT, 0xB4B8BE, "rotors_light seals_ceramic ports_bridge oil_pan_deep flywheel_light"),
                engine("block_diesel_i6", Grade.STOCK, 0xB29848, "crank_forged rods_forged pistons_diesel_forged gasket_copper cam_economy timing_gears "
                        + "oil_pan_deep flywheel_heavy"),
                engine("block_long_v8", Grade.SPORT, 0xB02622, "crank_stroker rods_forged pistons_diesel_forged gasket_copper cam_torque timing_gears oil_pan_deep "
                        + "covers_finned flywheel_heavy"));
    }

    private static Fitted engine(String block, Grade grade, int color, String parts) {
        return Engines.with(CustomParts.get(block), grade, parts(parts).toArray(CustomPart[]::new)).withColor(color);
    }

    /** A gearbox, a driveline or an axle built up with those: bare metal, all of it. */
    private static Fitted geared(String gearcase, Grade grade, String parts) {
        return Engines.with(CustomParts.get(gearcase), grade, parts(parts).toArray(CustomPart[]::new));
    }

    /** The finished car on frame {@code type}. */
    public static Build of(CarType type) {
        return BUILDS.get(type);
    }

    public static int color(CarType type) {
        return COLORS.get(type);
    }

    /** A finished car on a frame of somebody's own, painted {@code color}: its nose, its cabin and its tail are as they are on the examples of those, with everyday parts for the rest and {@code parts} besides. */
    public static Build over(com.reiko.cars.chassis.FrameDesign design, int color, String parts) {
        FrameKind frame = FrameKind.of(design);
        List<String> own = new ArrayList<>(parts.isEmpty() ? List.of() : List.of(parts.split(" ")));
        if (design.isBike()) {
            // A motorcycle of that sort's, all of it, with another engine if there's no room for that one.
            Build like = of(design.type());
            for (PartSlot slot : like.slots()) {
                CustomPart part = like.part(slot);
                if (part != null && slot == PartSlot.ENGINE) {
                    part = java.util.stream.Stream.of(part.id(), "engine_vtwin", "engine_parallel_twin", "engine_thumper", "engine_two_stroke", "engine_mower").map(CustomParts::get)
                            .filter(engine -> engine.stat("size") <= frame.bay && !frame.test().blocks(FrameKind.engine(engine))).findFirst().orElse(CustomParts.get("engine_mower"));
                }
                CustomPart is = part;
                if (is != null && !is.isHandmade() && frame.takes(slot, is) && own.stream().map(name -> CustomParts.get(name.replaceAll("^front:|#.*", ""))).noneMatch(other -> other.kind() == is.kind() && other.isFork() == is.isFork())) {
                    own.add(is.id());
                }
            }
            return build(frame, color, String.join(" ", own)).withWork(Metalwork.of(design, true));
        }
        if (design.isHeavy()) { // (what moves something that size, and holds onto a trailer)
            for (String usual : (design.tail.isRigFrame() ? RIG : design.isBus() ? BUS : HEAVY).split(" ")) {
                CustomPart part = CustomParts.get(usual);
                if (own.stream().noneMatch(name -> !name.contains("=") && CustomParts.get(name.replaceAll("^front:|#.*", "")).kind() == part.kind())) {
                    own.add(usual);
                }
            }
        }
        for (int third = 0; third < 3; third++) {
            Build like = of(third == 0 ? design.nose : third == 1 ? design.cabin : design.tail);
            for (PartSlot slot : third == 0 ? NOSE : third == 1 ? CABIN : TAIL) {
                CustomPart part = like.part(slot);
                if (part != null && !part.isHandmade() && frame.takes(slot, part) && own.stream().noneMatch(name -> !name.contains("=") && CustomParts.get(name.replaceAll("^front:|#.*", "")).kind() == part.kind())) {
                    own.add(part.id());
                }
            }
        }
        return build(frame, color, String.join(" ", own)).withWork(Metalwork.of(design, true));
    }

    /** It as an item, with a full tank. */
    public static ItemStack stack(CarType type) {
        ItemStack stack = stack(type, of(type), color(type));
        Stripes stripes = stripes(type.id());
        if (!stripes.isNone()) {
            stack.set(ModDataComponents.STRIPES.get(), stripes);
        }
        return stack;
    }

    /** The lines painted on the one called {@code id}: tools/rods/stripes.py draws them. */
    public static Stripes stripes(String id) {
        return STRIPES.getOrDefault(id, Stripes.NONE);
    }

    private static Map<String, Stripes> readStripes() {
        Map<String, Stripes> out = new java.util.HashMap<>();
        try (java.io.InputStream in = Examples.class.getResourceAsStream("/data/reikocars/custom/stripes.json")) {
            com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(java.util.Objects.requireNonNull(in), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().entrySet()
                    .forEach(each -> out.put(each.getKey(), java.util.Objects.requireNonNull(Stripes.read(each.getValue().getAsString()), each.getKey())));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        return Map.copyOf(out);
    }

    private static ItemStack stack(CarType type, Build build, int color) {
        ItemStack stack = CarItem.withFuel(new ItemStack(ModItems.car(type)), new BuildStats(FrameKind.of(type), build).tank);
        stack.set(ModDataComponents.BUILD.get(), build);
        Paint.put(stack, color);
        return stack;
    }
}
