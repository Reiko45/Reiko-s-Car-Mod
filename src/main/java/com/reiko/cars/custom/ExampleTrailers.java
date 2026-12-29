package com.reiko.cars.custom;

import com.reiko.cars.paint.Paint;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.TrailerType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

/** Some finished trailers, for the creative tab, the tests and the manual's pictures: what the {@link Examples} are to cars. */
public final class ExampleTrailers {
    /** What a trailer on a ball and one on a fifth wheel have in common; what one names of the same sort goes on instead. */
    private static final String ON_BALL = "coupler_latch jack_crank axle_leaf rim_steel tire_standard deck_planks tlight_square";
    private static final String ON_FIFTH = "coupler_kingpin jack_legs axle_heavy rim_steel tire_standard deck_dark tlight_truck tbrake_air tfender_flaps";

    /** What goes with a tractor: what's carried on three points, what's pulled by its bar, and what's pulled by its bar and turned by its shaft. */
    private static final String CARRIED = "farm_imp_links";
    private static final String PULLED = "farm_imp_clevis farm_imp_jack farm_imp_axle farm_rim_disc farm_tire_rib farm_imp_lights";

    /** One of them: what it's for, the frame it's on, its paint and its parts. */
    public record Example(String id, TrailerType type, int color, Build build) {
        public ItemStack stack() {
            ItemStack stack = new ItemStack(ModItems.trailer(type));
            stack.set(ModDataComponents.BUILD.get(), build);
            Paint.put(stack, color);
            return stack;
        }
    }

    public static final List<Example> ALL = List.of(
            example("utility", TrailerType.SMALL_TRAILER_FRAME, 0x2F6B45, 1, "jack_wheel deck_planks side_mesh gate_ramp tfender_round tongue_spare"),
            example("camp", TrailerType.SMALL_TRAILER_FRAME, 0xC9772E, 1, "coupler_latch axle_torsion tire_all_terrain side_steel gate_drop top_rack tfender_square "
                    + "tongue_propane tlight_round"),
            example("horses", TrailerType.TANDEM_TRAILER_FRAME, 0x8C2F39, 2, "coupler_cast axle_torsion deck_rubber side_stock gate_ramp tfender_teardrop "
                    + "tbrake_drum tlight_led"),
            example("car", TrailerType.TANDEM_TRAILER_FRAME, 0x24262B, 2, "coupler_spread jack_electric axle_torsion rim_ten_spoke deck_runways side_rail gate_ramps "
                    + "tfender_teardrop tbrake_disc tongue_winch tlight_led"),
            example("covered", TrailerType.TANDEM_TRAILER_FRAME, 0x5E7E9B, 1, "deck_planks side_stake gate_bar top_canvas tfender_square tongue_toolbox tlight_beehive"),
            example("equipment", TrailerType.LONG_TRAILER_FRAME, 0xD9A321, 3, "coupler_pintle axle_heavy tire_all_terrain deck_tread side_rail gate_ramps tbrake_disc "
                    + "tfender_flaps tongue_toolbox"),
            example("box", TrailerType.LONG_TRAILER_FRAME, 0xE8E6DF, 2, "coupler_cast deck_planks side_box gate_doors tbrake_drum tfender_flaps tongue_generator"),
            example("gooseneck", TrailerType.GOOSENECK_TRAILER_FRAME, 0x34526B, 2, "deck_dark side_rail gate_ramps tongue_winch"),
            example("grain", TrailerType.SEMI_TRAILER_FRAME, 0xB03A2E, 2, "deck_steel side_grain gate_drop top_tarp"),
            example("reefer", TrailerType.SEMI_TRAILER_FRAME, 0xDDE3E8, 2, "coupler_cushion axle_air rim_deep_dish deck_aluminum side_reefer gate_roller tongue_generator"),
            example("tank", TrailerType.SEMI_TRAILER_FRAME, 0xC8CDD2, 3, "axle_air side_tank"),
            example("logs", TrailerType.SEMI_TRAILER_FRAME, 0x3C4A3E, 3, "side_logs tongue_headboard tlight_beehive"),
            example("lowboy", TrailerType.LOWBOY_TRAILER_FRAME, 0xC23B22, 3, "deck_dark gate_ramps tongue_winch jack_hydraulic"));

    /** What to work a field with, in the order it's needed. */
    public static final List<Example> TOOLS = List.of(
            tool("plow", TrailerType.THREE_POINT_BAR_FRAME, 0x2F6FB0, "farm_tool_moldboard farm_imp_lights"),
            tool("big_plow", TrailerType.DRAWN_BAR_FRAME, 0xB03A2E, "farm_tool_moldboard"),
            tool("disc", TrailerType.DRAWN_BAR_FRAME, 0x3E8E41, "farm_tool_disc farm_imp_wings farm_roller_cage"),
            tool("tiller", TrailerType.THREE_POINT_BAR_FRAME, 0xD9682B, "farm_tool_tiller farm_roller_cage"),
            tool("drill", TrailerType.DRAWN_BAR_FRAME, 0x2E8F50, "farm_tool_drill farm_hopper_tubs farm_roller_chain"),
            tool("planter", TrailerType.THREE_POINT_BAR_FRAME, 0xE3B23C, "farm_tool_planter farm_hopper_box"),
            tool("mower", TrailerType.THREE_POINT_BAR_FRAME, 0xC0392B, "farm_tool_mower"),
            tool("rake", TrailerType.DRAWN_BAR_FRAME, 0xE3B23C, "farm_tool_rake"),
            tool("box_blade", TrailerType.THREE_POINT_BAR_FRAME, 0x505A5F, "farm_tool_box"),
            tool("post_driver", TrailerType.THREE_POINT_BAR_FRAME, 0xD9A321, "farm_tool_post"),
            tool("square_baler", TrailerType.FIELD_CHASSIS_FRAME, 0xB03A2E, "farm_imp_shaft farm_tool_baler_square"),
            tool("round_baler", TrailerType.FIELD_CHASSIS_FRAME, 0x3E8E41, "farm_imp_shaft farm_tool_baler_round farm_tire_lug"),
            tool("spreader", TrailerType.FIELD_CHASSIS_FRAME, 0xD9682B, "farm_imp_shaft farm_tool_spreader"),
            tool("sprayer", TrailerType.FIELD_CHASSIS_FRAME, 0x2F6FB0, "farm_imp_shaft farm_tool_sprayer farm_rim_spoke"),
            tool("bale_wagon", TrailerType.FIELD_CHASSIS_FRAME, 0x6E4A2A, "farm_tool_wagon farm_tire_wide"));

    private static Example tool(String id, TrailerType type, int color, String parts) {
        return example(id, type, color, 1, (type.isCarried() ? CARRIED : PULLED) + " " + parts);
    }

    /** The one called {@code id} of what a tractor pulls. */
    public static Example tool(String id) {
        return TOOLS.stream().filter(example -> example.id.equals(id)).findFirst().orElseThrow();
    }

    private ExampleTrailers() {
    }

    private static Example example(String id, TrailerType type, int color, int axles, String parts) {
        TrailerFrame frame = TrailerFrame.of(type);
        Map<PartKind, CustomPart> on = new EnumMap<>(PartKind.class);
        for (String part : (type.isImplement() ? parts : (frame.ball ? ON_BALL : ON_FIFTH) + " " + parts).split(" ")) {
            on.put(CustomParts.get(part).kind(), CustomParts.get(part));
        }
        Map<PartSlot, Fitted> build = new EnumMap<>(PartSlot.class);
        on.forEach((kind, part) -> {
            for (PartSlot slot : PartSlot.of(kind)) {
                int axle = slot.kind == PartKind.AXLE ? slot.ordinal() - PartSlot.AXLE_1.ordinal() : slot.corner() / 2;
                if (frame.has(slot) && axle < axles) {
                    build.put(slot, Fitted.tight(part).withColor(color));
                }
            }
        });
        return new Example(id, type, color, Build.of(build));
    }

    public static Example get(String id) {
        return ALL.stream().filter(example -> example.id.equals(id)).findFirst().orElseThrow();
    }

    /** All of them, as items. */
    public static List<ItemStack> all() {
        return ALL.stream().map(Example::stack).toList();
    }
}
