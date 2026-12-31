package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Makes wrecks: custom cars that somebody else built, long ago, and that have been left out in the weather since. What's been taken
 * off one, how rusty the rest is and how worn it runs is all down to chance, by where it's found.
 */
public final class Wrecks {
    /** Where a wreck's found, which says how much of it's likely to be left. */
    public enum Kind implements StringRepresentable {
        /** In a junkyard: any car, with some of its best parts gone. */
        JUNKYARD(0.35F, 0.75F, 0.45F, 1.0F),
        /** At the side of a road, or where one was: picked over, and rusted through. */
        ROADSIDE(0.2F, 0.55F, 0.65F, 1.0F),
        /** Under the dust in a shut barn: something worth having, all but whole and only a bit rusty. */
        BARN(0.86F, 0.98F, 0.1F, 0.45F);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        /** How much of it's left, and how old it looks, each 0 to 1, from the least to the most. */
        final float leastLeft;
        final float mostLeft;
        final float newest;
        final float oldest;

        Kind(float leastLeft, float mostLeft, float newest, float oldest) {
            this.leastLeft = leastLeft;
            this.mostLeft = mostLeft;
            this.newest = newest;
            this.oldest = oldest;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** The one of that name, or a lone wreck if there isn't one. */
        public static Kind byName(String name) {
            for (Kind kind : values()) {
                if (kind.getSerializedName().equals(name)) {
                    return kind;
                }
            }
            return ROADSIDE;
        }
    }

    /** One wreck: everything a car needs to be put down as it. */
    public record Wreck(CarType type, Build build, int frameRust, int color, CarCondition condition, float dirt, float fuel) {
    }

    /** How often the parts that aren't as common as the rest turn up (1 for those that aren't here). Nobody leaves the good stuff behind. */
    private static final Map<String, Float> ODDS = Map.ofEntries(
            odds("engine_i4", 2.0F), odds("engine_v8", 1.5F), odds("engine_rotary", 0.4F), odds("engine_big_v8", 0.35F), odds("engine_v12", 0.08F),
            odds("intake_stock", 3.0F), odds("intake_carburetors", 2.0F), odds("intake_stacks", 0.3F),
            odds("supercharger_roots", 0.4F), odds("supercharger_centrifugal", 0.4F),
            odds("ignition_distributor", 3.0F), odds("ignition_race", 0.1F), odds("alternator_stock", 5.0F),
            odds("radiator_standard", 2.0F), odds("radiator_race", 0.1F), odds("battery_standard", 4.0F), odds("battery_lithium", 0.1F),
            odds("tank_standard", 3.0F), odds("tank_race", 0.1F), odds("pump_mechanical", 3.0F), odds("pump_high_flow", 0.1F),
            odds("transmission_auto3", 2.0F), odds("transmission_manual4", 3.0F), odds("transmission_auto8", 0.3F), odds("transmission_manual6", 0.3F),
            odds("transmission_sequential", 0.05F), odds("transmission_cvt", 0.4F), odds("drive_rear", 3.0F), odds("drive_rear_carbon", 0.05F),
            odds("drive_all", 0.5F), odds("diff_open", 5.0F), odds("diff_locking", 0.3F), odds("exhaust_stock", 4.0F), odds("exhaust_titanium", 0.05F),
            odds("exhaust_stacks", 0.4F), odds("steering_manual", 3.0F), odds("steering_quick", 0.2F), odds("suspension_leaf", 3.0F),
            odds("suspension_stock", 3.0F), odds("suspension_coilover", 0.2F), odds("suspension_air", 0.2F), odds("suspension_lift", 0.5F),
            odds("suspension_arms", 0.6F), odds("suspension_struts", 0.6F), odds("suspension_multilink", 0.15F), odds("suspension_four_link", 0.2F), odds("suspension_stance", 0.1F),
            odds("springs_touring", 4.0F), odds("springs_soft", 3.0F), odds("springs_race", 0.1F), odds("springs_progressive", 0.4F), odds("springs_long", 0.4F),
            odds("shocks_oil", 6.0F), odds("shocks_adjustable", 0.3F), odds("shocks_race", 0.05F), odds("shocks_bypass", 0.2F),
            odds("steering_ratio", 0.1F), odds("steering_angle", 0.15F), odds("steering_four_wheel", 0.1F), odds("steering_crab", 0.03F), odds("steering_heavy_all", 0.05F), odds("steering_corner", 0.01F), odds("sway_bar_blade", 0.1F),
            odds("sway_bar_steel", 8.0F), odds("brake_drum", 4.0F), odds("brake_disc", 2.0F), odds("brake_sport", 0.2F), odds("brake_ceramic", 0.04F),
            odds("rim_steel", 4.0F), odds("rim_hubcap", 4.0F), odds("rim_wire", 1.5F), odds("rim_forged", 0.05F), odds("rim_turbofan", 0.3F),
            odds("rim_deep_dish", 0.5F), odds("tire_worn", 12.0F), odds("tire_slick", 0.1F), odds("front_race", 0.1F), odds("front_wedge", 0.5F),
            odds("lights_round", 3.0F), odds("lights_square", 2.0F), odds("lights_led", 0.05F), odds("lights_slant", 0.4F),
            odds("bumper_front_chrome", 4.0F), odds("bumper_front_split", 2.0F), odds("bumper_front_plow", 0.2F), odds("bumper_front_sport", 0.3F),
            odds("hood_flat", 4.0F), odds("hood_carbon", 0.04F), odds("fenders_smooth", 3.0F), odds("fenders_pontoon", 2.0F),
            odds("windshield_clear", 5.0F), odds("windshield_race", 0.1F), odds("door_plain", 4.0F), odds("door_armored", 0.2F), odds("roof_hard", 4.0F),
            odds("roof_carbon", 0.04F), odds("roof_glass", 0.2F), odds("skirts_plain", 3.0F), odds("cage_full", 0.3F),
            odds("bumper_rear_chrome", 4.0F), odds("bumper_rear_split", 2.0F), odds("bumper_rear_sport", 0.3F), odds("spoiler_gt", 0.1F),
            odds("mirror_chrome", 3.0F), odds("mirror_camera", 0.03F), odds("roofext_rack", 2.0F), odds("roofext_horns", 0.5F),
            odds("seat_cloth", 4.0F), odds("seat_race", 0.1F), odds("wheel_standard", 4.0F), odds("wheel_yoke", 0.05F),
            odds("dash_basic", 4.0F), odds("dash_digital", 0.15F), odds("dash_race", 0.1F),
            odds("tips_chrome", 4.0F), odds("tips_slash", 2.0F), odds("tips_titanium", 0.05F), odds("tips_carbon", 0.05F), odds("tips_cannon", 0.2F),
            odds("tips_flame", 0.1F), odds("tips_dragon", 0.03F), odds("fenders_attack", 0.05F), odds("fenders_trophy", 0.15F), odds("fenders_riveted", 0.2F),
            odds("fenders_boxed", 0.3F), odds("bumper_front_attack", 0.05F), odds("bumper_front_trophy", 0.15F), odds("bumper_front_riveted", 0.2F),
            odds("bumper_front_boxed", 0.3F), odds("skirts_attack", 0.05F), odds("skirts_trophy", 0.15F), odds("skirts_riveted", 0.2F),
            odds("skirts_boxed", 0.3F), odds("bumper_rear_attack", 0.05F), odds("bumper_rear_trophy", 0.15F), odds("bumper_rear_riveted", 0.2F),
            odds("bumper_rear_boxed", 0.3F),
            odds("exhaust_x_pipe", 0.2F), odds("exhaust_zoomies", 0.05F), odds("muffler_stock", 5.0F), odds("muffler_glasspack", 2.0F), odds("muffler_chambered", 2.0F),
            odds("muffler_race", 0.2F), odds("muffler_carbon", 0.05F), odds("muffler_valved", 0.05F), odds("speaker_paper", 6.0F), odds("speaker_horn", 0.3F),
            odds("speaker_lit", 0.1F), odds("sub_crate", 4.0F), odds("sub_wall", 0.05F), odds("sub_glass", 0.1F), odds("sub_jukebox", 0.2F), odds("amp_rack", 0.05F),
            odds("amp_tube", 0.5F),
            // Out of gearboxes and axles.
            odds("gearbearings_ceramic", 0.05F), odds("gearshafts_billet", 0.05F), odds("gear_helical", 4.0F), odds("gear_straight", 0.2F), odds("synchro_brass", 4.0F),
            odds("synchro_dog", 0.1F), odds("clutch_organic", 5.0F), odds("clutch_twin", 0.05F), odds("pressureplate_stock", 4.0F), odds("pressureplate_race", 0.05F),
            odds("propshaft_steel", 5.0F), odds("propshaft_carbon", 0.05F), odds("transfer_planetary", 0.2F), odds("transfer_crawler", 0.2F), odds("carrier_open", 5.0F),
            odds("carrier_clutch", 0.4F), odds("carrier_helical", 0.2F), odds("ringpinion_helical", 4.0F), odds("ringpinion_race", 0.05F), odds("axleshafts_forged", 4.0F),
            odds("axleshafts_drilled", 0.05F),
            // Off motorcycles.
            odds("engine_parallel_twin", 3.0F), odds("engine_thumper", 2.0F), odds("engine_vtwin", 1.5F), odds("engine_big_vtwin", 0.4F),
            odds("engine_inline_four", 0.2F), odds("engine_mower", 0.4F), odds("intake_airbox", 3.0F), odds("intake_ram_air", 0.1F),
            odds("ignition_points", 4.0F), odds("ignition_mapped", 0.1F), odds("stator_stock", 5.0F), odds("battery_bike", 4.0F),
            odds("battery_bike_lithium", 0.1F), odds("pump_petcock", 4.0F), odds("gearbox_4", 3.0F), odds("gearbox_6", 0.3F), odds("gearbox_race", 0.05F),
            odds("chain_steel", 5.0F), odds("chain_gold", 0.1F), odds("belt_drive", 0.4F), odds("sprocket_standard", 4.0F), odds("pipes_stock", 4.0F),
            odds("pipes_race", 0.08F), odds("fork_telescopic", 4.0F), odds("fork_extended", 0.6F), odds("fork_upside_down", 0.2F),
            odds("swingarm_twin_shock", 4.0F), odds("swingarm_race", 0.1F), odds("clamps_steel", 4.0F), odds("clamps_billet", 0.1F),
            odds("brake_bike_drum", 3.0F), odds("brake_bike_radial", 0.05F), odds("rim_bike_wire", 4.0F), odds("rim_bike_race", 0.2F),
            odds("rim_bike_carbon", 0.04F), odds("tire_bike_worn", 12.0F), odds("tire_bike_slick", 0.1F), odds("clocks_digital", 0.1F),
            odds("clocks_race", 0.2F), odds("fairing_race", 0.2F), odds("lamp_round", 3.0F), odds("lamp_led", 0.05F), odds("brakelight_led", 0.1F),
            odds("tank_jerry", 0.3F),
            // Off quads, karts, buggies and snowmobiles.
            odds("engine_flat_four", 3.0F), odds("engine_sand_v8", 0.05F), odds("engine_kart", 0.4F), odds("engine_fan_twin", 2.0F), odds("engine_sled_twin", 0.4F),
            odds("gearbox_cvt", 2.0F), odds("gearbox_clutch", 1.5F), odds("pipes_quiet", 3.0F), odds("pipes_tuned", 0.3F), odds("pipes_zoomies", 0.1F),
            odds("arms_steel", 4.0F), odds("arms_long", 0.1F), odds("arms_beam", 3.0F), odds("arms_spindle_race", 0.1F), odds("swing_quad", 3.0F), odds("swing_quad_race", 0.1F),
            odds("swing_trailing_long", 0.1F), odds("swing_live_race", 0.1F), odds("stem_steel", 4.0F), odds("stem_billet", 0.1F), odds("brake_quad_drum", 4.0F),
            odds("brake_quad_race", 0.05F), odds("rim_quad_steel", 4.0F), odds("rim_quad_carbon", 0.05F), odds("rim_quad_turbine", 0.2F), odds("tire_quad_worn", 12.0F),
            odds("tire_quad_slick", 0.1F), odds("ski_steel", 4.0F), odds("ski_race", 0.1F), odds("runner_steel", 4.0F), odds("runner_ice", 0.1F), odds("skid_trail", 4.0F),
            odds("skid_race", 0.1F), odds("snowtrack_worn", 10.0F), odds("snowtrack_studded", 0.2F), odds("nose_sled_retro", 3.0F), odds("lamp_bar", 0.1F),
            odds("cargo_racks", 3.0F), odds("whip_led", 0.05F), odds("whip_flag", 3.0F),
            // What was inside, and what somebody left hanging from the mirror.
            odds("seat_leather", 2.0F), odds("seat_tuck", 0.8F), odds("seat_crate", 0.2F), odds("seat_sport", 0.5F), odds("seat_rally", 0.1F), odds("seat_lowback", 1.5F),
            odds("seat_bomber", 0.1F), odds("cage_rally", 0.3F), odds("cage_show", 0.1F), odds("shifter_lever", 4.0F), odds("shifter_eight", 1.0F),
            odds("shifter_pistol", 0.4F), odds("shifter_gated", 0.1F), odds("shifter_skull", 0.4F), odds("shifter_column", 3.0F), odds("shifter_short", 0.1F),
            odds("shifter_sword", 0.05F), odds("gauges_under", 3.0F), odds("gauges_led", 0.2F), odds("gauges_nixie", 0.1F), odds("gauges_brass", 0.4F),
            odds("charm_dice", 4.0F), odds("charm_spruce", 4.0F), odds("charm_disco", 0.3F), odds("charm_pearl", 0.1F), odds("charm_axolotl", 0.3F));

    /** Paint that's seen forty summers, and paint that's been indoors. */
    private static final int[] FADED = {0x7E3B2F, 0x6D8574, 0x8B9AA0, 0xC4B58E, 0x4A6580, 0x737650, 0x9C7538, 0x55565A, 0xB9B7AF, 0x3F5A4A, 0x7F5744, 0x84A29F};
    private static final int[] KEPT = {0x8E1F22, 0x1F3D5C, 0x23262A, 0x2F5D46, 0xC7B37C, 0x5B1F38, 0x9FB7BE, 0xB5562A};
    /** What nobody leaves a barn find without, or it'd be no more than a parts car. */
    private static final List<PartSlot> KEEPERS = List.of(PartSlot.ENGINE, PartSlot.TRANSMISSION, PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION,
            PartSlot.FRONT_END, PartSlot.REAR_BODY, PartSlot.WINDSHIELD);
    /** What can be missing without anything else having to be, to make sure there's always something to look for. */
    private static final List<PartSlot> LOOSE_ENDS = List.of(PartSlot.BATTERY, PartSlot.DIFFERENTIAL, PartSlot.FUEL_PUMP, PartSlot.STEERING_WHEEL,
            PartSlot.SEATS, PartSlot.IGNITION);
    /** How many of them, outside a barn, are only half a car. */
    private static final float HALVES = 0.14F;
    /** The fewest things a wreck needs before it'll drive. */
    private static final int LEAST_PROBLEMS = 3;

    private Wrecks() {
    }

    private static Map.Entry<String, Float> odds(String part, float odds) {
        return Map.entry(part, odds);
    }

    // ---- making one up ----

    /** A wreck of some car or other, as they're found in a place of {@code kind}. */
    public static Wreck random(Kind kind, RandomSource random) {
        List<CarType> frames = java.util.Arrays.stream(CarType.values()).filter(CarType::isCustom).toList();
        CarType type = pick(frames, frame -> switch (frame) {
            case SPORT_FRAME, HOT_ROD_FRAME, ROADSTER_FRAME, HIGHBOY_FRAME -> kind == Kind.BARN ? 2.5 : 0.35;
            case CRUISER_FRAME -> kind == Kind.BARN ? 2.5 : 1.0;
            case LIMO_FRAME, HAULER_FRAME, VAN_FRAME -> kind == Kind.BARN ? 0.3 : 0.6;
            case BUGGY_FRAME, TRIKE_FRAME -> 0.5;
            // (The long ones don't fit in a junkyard's bays, nor in a barn: they're left where they stopped.)
            case SCHOOL_BUS_FRAME -> kind == Kind.ROADSIDE ? 0.8 : 0.0;
            case LONG_NOSE_FRAME, COACH_FRAME, MULTI_AXLE_FRAME -> kind == Kind.ROADSIDE ? 0.3 : 0.0;
            case DAY_CAB_FRAME, CABOVER_FRAME -> kind == Kind.BARN ? 0.0 : 0.3;
            case MONSTER_FRAME -> 0.08; // somebody's old one
            // (A barn's where an old tractor ends up; and a combine's too big for anywhere but the edge of its last field.)
            case ROW_CROP_FRAME -> kind == Kind.BARN ? 2.5 : 0.7;
            case UTILITY_TRACTOR_FRAME, GARDEN_TRACTOR_FRAME -> kind == Kind.BARN ? 1.2 : 0.5;
            case FIELD_TRACTOR_FRAME, COMBINE_FRAME -> kind == Kind.ROADSIDE ? 0.35 : 0.0;
            case CHOPPER_FRAME, BOBBER_FRAME, CAFE_FRAME -> kind == Kind.BARN ? 1.0 : 0.4;
            case SUPERBIKE_FRAME -> 0.15;
            case TOURER_FRAME, MOTOCROSS_FRAME, ADVENTURE_FRAME, MINI_BIKE_FRAME -> 0.35;
            case QUAD_FRAME, UTILITY_QUAD_FRAME, YARD_KART_FRAME, SLED_FRAME -> 0.25;
            case BEACH_BUGGY_FRAME -> kind == Kind.BARN ? 1.0 : 0.25;
            case KART_FRAME, CROSSKART_FRAME, SANDRAIL_FRAME, MOUNTAIN_SLED_FRAME -> 0.12;
            default -> 1.0;
        }, random);
        Wreck wreck = of(type, kind, random);
        // Somebody's been at some with a torch: there's only half of them left.
        if (FrameKind.of(type).comesApart() && kind != Kind.BARN && random.nextFloat() < HALVES) {
            Metalwork.Half half = random.nextBoolean() ? Metalwork.Half.FRONT : Metalwork.Half.REAR;
            return new Wreck(type, com.reiko.cars.welding.Welding.half(type, wreck.build, half), wreck.frameRust, wreck.color, wreck.condition, wreck.dirt,
                    half == Metalwork.Half.FRONT ? 0.0F : wreck.fuel);
        }
        return wreck;
    }

    /** A wreck of a car on frame {@code type}. */
    public static Wreck of(CarType type, Kind kind, RandomSource random) {
        FrameKind frame = FrameKind.of(type);
        float left = Mth.lerp(random.nextFloat(), kind.leastLeft, kind.mostLeft);
        float age = Mth.lerp(random.nextFloat(), kind.newest, kind.oldest);
        int[] colors = kind == Kind.BARN ? KEPT : FADED;
        int color = colors[random.nextInt(colors.length)];
        Build build = Build.EMPTY;
        // Whoever built it put the same rims on every corner, and the same doors on both sides.
        Map<PartKind, CustomPart> usual = new java.util.EnumMap<>(PartKind.class);
        for (PartSlot slot : frame.slots) {
            if (random.nextFloat() >= chance(frame, slot, left, kind)) {
                continue;
            }
            CustomPart part = usual.get(slot.kind);
            boolean odd = part != null && kind != Kind.BARN && random.nextFloat() < 0.12F; // off some other car
            if (part == null || odd) {
                part = part(frame, build, slot, random);
            }
            if (part == null || Assembly.refusal(frame, build, slot, part) != null) {
                continue;
            }
            usual.putIfAbsent(slot.kind, part);
            build = build.with(slot, weathered(part, age, kind == Kind.BARN, random).withColor(odd ? FADED[random.nextInt(FADED.length)] : color));
        }
        // There's always something to find for it.
        List<PartSlot> ends = new ArrayList<>(LOOSE_ENDS);
        if (frame.bike) {
            ends.remove(PartSlot.STEERING_WHEEL); // (its mirrors are on that)
        }
        while (new BuildStats(frame, build).problems.size() < LEAST_PROBLEMS && !ends.isEmpty()) {
            PartSlot gone = ends.remove(random.nextInt(ends.size()));
            build = build.without(gone);
            if (gone == PartSlot.STEERING_WHEEL && build.has(PartSlot.SHIFTER) && build.part(PartSlot.SHIFTER).stat("column") > 0.0F) {
                build = build.without(PartSlot.SHIFTER); // (that was on its column)
            }
            for (PartSlot with : frame.holds(gone)) {
                build = build.without(with); // (and whatever was on it goes with it: belts, airbags, a cruise control's buttons)
            }
        }
        int rust = Math.max(Rust.SPOTTED, rust(age, 0.35F, random));
        float dirt = kind == Kind.BARN ? Mth.lerp(random.nextFloat(), 0.55F, 0.7F) : Mth.lerp(random.nextFloat(), 0.35F, 0.7F);
        return new Wreck(type, build, rust, color, condition(kind, random), dirt, random.nextFloat() * 0.12F);
    }

    /** The chance that what goes in {@code slot} is still there, on a car with {@code left} (0 to 1) of it left. */
    private static float chance(FrameKind frame, PartSlot slot, float left, Kind kind) {
        if (kind == Kind.BARN && (KEEPERS.contains(slot) && !(frame.bike && slot == PartSlot.FRONT_END) || frame.bike && (slot == PartSlot.STEERING || slot == PartSlot.FUEL_TANK))) {
            return 1.0F;
        }
        if (frame.farm) {
            switch (slot.kind) {
                case ROOF, WINDSHIELD, DOOR, GUIDANCE, ORNAMENT, FRONT_BUMPER -> {
                    return 0.12F; // most sat out in the open
                }
                case PLOW, BELLY, STRAW_GEAR -> {
                    return 0.3F;
                }
                case TOW_GEAR, THRESHER, GRAIN_TANK, AUGER -> {
                    return 0.8F;
                }
                default -> {
                }
            }
        }
        if (frame.bike) {
            switch (slot.kind) {
                // Most were never given these.
                case FRONT -> {
                    if (frame.isMotorcycle()) {
                        return 0.2F;
                    }
                }
                case CAGE, SPOILER, ROOF_EXTRA -> {
                    return 0.15F;
                }
                case ROLLERS, TRACK -> {
                    return 0.8F;
                }
                default -> {
                }
            }
        }
        float even = switch (slot.kind) {
            // What few cars have in the first place.
            case UNDERGLOW, CRANKSHAFT, RODS, PISTONS, GASKETS, HEADS, CAMSHAFT, VALVETRAIN, TIMING, COVERS, OIL_PAN, FLYWHEEL, FUEL_LINES, NITROUS_LINES, NITROUS_STAGE, NITROUS_CONTROLLER, PURGE, COOLANT_HOSES -> 0.0F;
            case BOOST, SPEAKERS -> 0.06F;
            case SUBWOOFER, AMPLIFIER -> 0.03F;
            case HYDRAULIC_PUMPS -> 0.015F;
            case SHIFTER -> 0.22F;
            case GAUGES -> 0.06F;
            case CHARM -> 0.12F;
            case CLIMATE, WIPERS -> 0.3F;
            case BELTS -> 0.3F;
            case AIRBAGS -> 0.04F;
            case MUFFLER -> 0.1F;
            case NITROUS -> 0.02F;
            case CAGE -> 0.06F;
            case SPOILER -> 0.14F;
            case ROOF_EXTRA, CAB_LIGHTS -> 0.12F;
            case ORNAMENT -> 0.2F;
            case SLEEPER -> 0.4F;
            case STOP_ARM -> 0.5F;
            case WINCH, TOW_GEAR, LIGHT_BAR -> 0.05F;
            case PLOW, DOOR_HINGES -> 0.02F;
            case JET, HULL, WATER_DRIVE -> 0.012F;
            case ROLLERS, TRACK -> 0.0F;
            case HORN, GADGET_LIGHTS, BAGGER -> 0.04F;
            case BED, KITCHEN, CUPBOARDS, NOOK, COUNTER, MENU_BOARD, AWNING -> 0.03F;
            case SNORKEL, CAN_RACK, WATER_TANK, DRAWERS -> 0.03F;
            case CRANE, PARTS_DRAWERS, WORKBENCH, SHOP_POWER, FLUIDS, WORK_LIGHT -> 0.02F;
            case FUSE_BOX, SWITCH_PANEL, SMOKE_MAKER, DOOR_OPENERS, BACKUP_CAMERA, ALARM, IMMOBILIZER, REMOTE_START, DOOR_LOCKS, DASHCAM, DASH_SCREEN,
                    CRUISE_CONTROL, LANE_CAMERA, PARK_ASSIST, SUMMON, BRAKE_BALANCE -> 0.02F;
            // What's too much trouble to take, or what nobody wants.
            case SUSPENSION, FRONT, REAR -> 0.94F;
            case STEERING, DASHBOARD, ROOF, PEGS, KICKSTAND -> 0.86F;
            case ENGINE, TANK, TRANSMISSION, DRIVETRAIN, DIFFERENTIAL, DOOR, FENDERS -> 0.78F;
            case INTAKE, IGNITION, ALTERNATOR, EXHAUST, PUMP, BRAKE, SWAY_BAR, SPRINGS, SHOCKS, RIM, HOOD, WINDSHIELD -> 0.68F;
            // What goes first.
            case BATTERY -> 0.35F;
            case SKIRTS, MIRRORS, EXHAUST_TIPS -> 0.45F;
            default -> 0.6F;
        };
        return switch (slot.kind) {
            case SHIFTER, GAUGES, CHARM, CLIMATE, WIPERS, BOOST, SPEAKERS, SUBWOOFER, AMPLIFIER, MUFFLER, NITROUS, CAGE, SPOILER, ROOF_EXTRA, WINCH, PLOW, TOW_GEAR, LIGHT_BAR, DOOR_HINGES, JET, HULL, WATER_DRIVE, ROLLERS, TRACK, CAB_LIGHTS, SLEEPER, STOP_ARM,
                    HORN, GADGET_LIGHTS, FUSE_BOX, SWITCH_PANEL, SMOKE_MAKER, DOOR_OPENERS, BACKUP_CAMERA, HYDRAULIC_PUMPS, ORNAMENT, BED, KITCHEN, CUPBOARDS, NOOK, COUNTER, MENU_BOARD, AWNING,
                    ALARM, IMMOBILIZER, REMOTE_START, DOOR_LOCKS, DASHCAM, DASH_SCREEN, BELTS, AIRBAGS, SNORKEL, CAN_RACK, WATER_TANK, DRAWERS, BAGGER,
                    CRUISE_CONTROL, LANE_CAMERA, PARK_ASSIST, SUMMON, BRAKE_BALANCE, CHARGE_PIPES, INTERCOOLER, BLOW_OFF, CRANK_PULLEY, BLOWER_PULLEY, BLOWER_BELT, FUEL_LINES, HEADERS, WATER_PUMP, COOLANT_HOSES, OIL_COOLER,
                    NITROUS_LINES, NITROUS_STAGE, NITROUS_CONTROLLER, PURGE, CRANE, PARTS_DRAWERS, WORKBENCH, SHOP_POWER, FLUIDS, WORK_LIGHT -> even;
            default -> (float) Math.pow(even, Mth.lerp(left, 2.1F, 0.12F));
        };
    }

    /** A part to go in {@code slot}, out of those that can. */
    @Nullable
    private static CustomPart part(FrameKind frame, Build build, PartSlot slot, RandomSource random) {
        List<CustomPart> fits = CustomParts.of(slot.kind).stream().filter(part -> isOld(part) && Assembly.refusal(frame, build, slot, part) == null).toList();
        return fits.isEmpty() ? null : pick(fits, part -> oddsOf(part) * onWhat(frame, part), random);
    }

    private static double oddsOf(CustomPart part) {
        return ODDS.getOrDefault(part.id(), 1.0F);
    }

    /** How much likelier {@code part} is on a semi or a bus than on a car, if it's made for them; and the other way round. */
    private static double onWhat(FrameKind frame, CustomPart part) {
        boolean heavy = part.stat("rig") > 0.0F || part.stat("bus") > 0.0F || HEAVY.contains(part.id());
        return !heavy ? 1.0 : frame.type.isHeavyFrame() ? 8.0 : 0.25;
    }

    /** What was made for semis and buses, but goes on anything. */
    private static final java.util.Set<String> HEAVY = java.util.Set.of("engine_big_six", "engine_screamer", "transmission_13_speed", "transmission_auto_bus",
            "exhaust_single_stack", "suspension_long_haul", "brake_air", "rim_ten_hole", "rim_spoke_hub", "rim_bus", "tire_highway", "tire_drive", "front_rig", "front_bus",
            "front_coach", "grille_rig", "grille_punched", "lights_pod", "bumper_front_texas", "bumper_front_bus", "hood_butterfly", "fenders_sweep", "door_rig", "door_school",
            "door_coach", "skirts_rig", "mirror_west_coast", "mirror_bus", "taillights_bus", "taillights_rig", "bumper_rear_bus");

    /** Whether it's of a sort they had back then: not electric. (Nor a panel somebody shaped by hand, nor a turbo, a fuel system or nitrous they built up: nobody throws those out.) */
    private static boolean isOld(CustomPart part) {
        return !part.isElectric() && !part.id().equals(com.reiko.cars.speaker.BoxDesign.PART) && !part.id().equals(com.reiko.cars.cage.CageDesign.PART) && com.reiko.cars.bodykit.KitDesign.What.of(part.id()) == null && !com.reiko.cars.turbo.Turbos.isPart(part) && !com.reiko.cars.blower.Blowers.isPart(part) && part.group() != PartKind.Group.FUEL && part.group() != PartKind.Group.NITROUS && part.group() != PartKind.Group.COOLING && com.reiko.cars.sheet.Panel.of(part) == null && switch (part.kind()) {
            case ENGINE -> part.id().startsWith("engine_");
            case TRANSMISSION, DRIVETRAIN, DIFFERENTIAL -> !part.isCase();
            case UNDERGLOW, ENGINE_COMPUTER -> false;
            case DOOR_HINGES -> part.is("hinges_coach");
            case SPOILER -> part.stat("active") <= 0.0F;
            default -> true;
        };
    }

    private static <T> T pick(List<T> from, ToDoubleFunction<T> odds, RandomSource random) {
        double at = random.nextDouble() * from.stream().mapToDouble(odds).sum();
        for (T one : from) {
            at -= odds.applyAsDouble(one);
            if (at < 0.0) {
                return one;
            }
        }
        return from.getLast();
    }

    /** {@code part}, still bolted down, after what's left of it to go by {@code age} (0 to 1). */
    private static Fitted weathered(CustomPart part, float age, boolean kept, RandomSource random) {
        float grade = random.nextFloat();
        Grade made = kept ? grade < 0.12F ? Grade.JUNK : grade < 0.75F ? Grade.STOCK : grade < 0.96F ? Grade.SPORT : Grade.RACE
                : grade < 0.62F ? Grade.JUNK : grade < 0.93F ? Grade.STOCK : grade < 0.99F ? Grade.SPORT : Grade.RACE;
        return new Fitted(part, made, part.kind().bolts, Fitted.PRIMER, rust(age, 0.6F, random));
    }

    private static int rust(float age, float spread, RandomSource random) {
        return Rust.clamp(Math.round(age * 2.8F + (float) random.nextGaussian() * spread));
    }

    /** Nothing left in the sump, tires gone hard, brakes stuck; and knocked about. */
    private static CarCondition condition(Kind kind, RandomSource random) {
        if (kind == Kind.BARN) {
            CarDamage damage = CarDamage.NONE.withWindow(random.nextInt(CarDamage.WINDOWS), random.nextBoolean() ? CarDamage.CRACKED : CarDamage.WHOLE);
            return new CarCondition(0.0F, between(random, 0.35F, 0.7F), between(random, 0.05F, 0.3F), between(random, 0.2F, 0.5F), between(random, 0.6F, 0.9F), damage);
        }
        float body = between(random, 0.15F, 0.6F);
        float[] dents = new float[4];
        for (int i = 0; i < dents.length; i++) {
            dents[i] = random.nextFloat() < 0.6F ? random.nextFloat() * (1.1F - body) : 0.0F;
        }
        int windows = 0;
        int lights = 0;
        for (int i = 0; i < CarDamage.WINDOWS; i++) {
            float glass = random.nextFloat();
            windows |= (glass < 0.4F ? CarDamage.WHOLE : glass < 0.7F ? CarDamage.CRACKED : CarDamage.SHATTERED) << (i * 2);
        }
        for (int i = 0; i < CarDamage.LIGHTS; i++) {
            lights |= (random.nextFloat() < 0.5F ? 1 : 0) << i;
        }
        return new CarCondition(0.0F, between(random, 0.02F, 0.45F), between(random, 0.0F, 0.25F), between(random, 0.02F, 0.45F), body,
                new CarDamage(dents[0], dents[1], dents[2], dents[3], windows, lights));
    }

    private static float between(RandomSource random, float least, float most) {
        return Mth.lerp(random.nextFloat(), least, most);
    }

    // ---- and putting it somewhere ----

    /** The car, at {@code at}, not yet in the world. It's nobody's. */
    @Nullable
    public static CustomCar create(Level level, Wreck wreck, Vec3 at, float yaw) {
        if (!(ModEntities.car(wreck.type).create(level) instanceof CustomCar car)) {
            return null;
        }
        car.moveTo(at.x, at.y, at.z, yaw, 0.0F);
        car.setBuild(wreck.build);
        car.setFrameRust(wreck.frameRust);
        car.setPast(Past.WRECK);
        car.setColor(wreck.color);
        car.setCondition(wreck.condition);
        // (Nobody's changed the oil in this one for a good while.)
        car.setService(com.reiko.cars.service.Servicing.neglected(car, Math.clamp(1.1 - wreck.condition.engine(), 0.55, 0.95), level.random).withPads(car.service().pads()));
        car.setDirt(wreck.dirt);
        car.setCharge(0.0F);
        car.setFuel(car.tankCapacity() * wreck.fuel);
        return car;
    }

    /** It as an item. */
    public static ItemStack stack(Wreck wreck) {
        ItemStack stack = CarItem.withFuel(new ItemStack(ModItems.car(wreck.type)), new BuildStats(FrameKind.of(wreck.type), wreck.build).tank * wreck.fuel);
        stack.set(ModDataComponents.BUILD.get(), wreck.build);
        stack.set(ModDataComponents.RUST.get(), wreck.frameRust);
        stack.set(ModDataComponents.PAST.get(), Past.WRECK);
        stack.set(ModDataComponents.CHARGE.get(), 0.0F);
        stack.set(ModDataComponents.RESERVE.get(), 0.0F);
        stack.set(ModDataComponents.DIRT.get(), wreck.dirt);
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(wreck.color, false));
        return CarItem.withCondition(stack, wreck.condition);
    }

    /** One part that's come off a wreck, as it might turn up in a scrap heap. */
    public static ItemStack part(RandomSource random) {
        List<CustomPart> parts = CustomParts.ALL.stream().filter(Wrecks::isOld).toList();
        // (Every kind's as likely as any other, whatever number of parts there are of it.)
        List<PartKind> kinds = parts.stream().map(CustomPart::kind).distinct().filter(kind -> kind != PartKind.NITROUS && kind != PartKind.BOOST).toList();
        PartKind kind = kinds.get(random.nextInt(kinds.size()));
        CustomPart part = pick(parts.stream().filter(one -> one.kind() == kind).toList(), Wrecks::oddsOf, random);
        return CustomPartItem.stack(weathered(part, between(random, 0.3F, 0.9F), false, random).withColor(FADED[random.nextInt(FADED.length)]));
    }
}
