package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.workbench.CarPart;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ReikoCars.MODID);

    public static final Supplier<CreativeModeTab> CARS = TABS.register("cars", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.reikocars"))
            .icon(() -> new ItemStack(ModItems.car(CarType.SEDAN)))
            .displayItems((parameters, output) -> {
                for (CarType type : CarType.PRESETS) {
                    output.accept(ModItems.car(type));
                }
                // Full-tank cars, handy for testing in creative (the fire truck with a full water tank too).
                for (CarType type : CarType.PRESETS) {
                    ItemStack full = CarItem.withFuel(new ItemStack(ModItems.car(type)), type.tankCapacity());
                    if (type.isFireTruck()) {
                        CarItem.withWater(full, com.reiko.cars.fire.FireTrucks.tankCapacity());
                    }
                    output.accept(full);
                }
                output.accept(ModItems.CAR_WORKBENCH.get());
                output.accept(ModItems.GAS_PUMP.get());
                output.accept(ModItems.DIESEL_PUMP.get());
                output.accept(ModItems.CHARGING_STATION.get());
                output.accept(ModItems.HOME_CHARGER.get());
                output.accept(ModItems.FAST_CHARGER.get());
                output.accept(ModItems.REPAIR_BENCH.get());
                output.accept(ModItems.TUNING_BENCH.get());
                for (com.reiko.cars.tuning.TuningKit kit : com.reiko.cars.tuning.TuningKit.ORDER) {
                    output.accept(ModItems.kit(kit));
                }
                output.accept(ModItems.TIRE_GAUGE.get());
                output.accept(ModItems.FOOT_PUMP.get());
                output.accept(ModItems.TIRE_CHAINS.get());
                output.accept(ModItems.ICE_SCRAPER.get());
                output.accept(ModItems.AIRBAG_CHARGE.get());
                output.accept(ModItems.COOLANT.get());
                output.accept(ModItems.WASHER_FLUID.get());
                output.accept(ModItems.JERRY_CAN.get());
                output.accept(ModItems.AIR_COMPRESSOR.get());
                output.accept(ModItems.TRACTION_BOARD.get());
                output.accept(ModItems.DEEP_MUD.get());
                output.accept(ModItems.MAILBOX.get());
                output.accept(ModItems.BLANK_KEY.get());
                output.accept(ModItems.KEY_BENCH.get());
                output.accept(ModItems.DEALERSHIP.get());
                output.accept(ModItems.RENTAL_DESK.get());
                output.accept(ModItems.IMPOUND_OFFICE.get());
                output.accept(ModItems.DMV_OFFICE.get());
                output.accept(ModItems.TRAFFIC_CONE.get());
                output.accept(ModItems.TICKET_BOOK.get());
                output.accept(ModItems.RACE_CONTROL.get());
                output.accept(ModItems.RACE_FLAG.get());
                output.accept(ModItems.FOR_SALE_SIGN.get());
                output.accept(ModItems.PARKING_METER.get());
                output.accept(ModItems.TOLL_BOOTH.get());
                output.accept(ModItems.TOLL_GATE.get());
                output.accept(ModItems.INSURANCE_OFFICE.get());
                output.accept(ModItems.TRASH_CAN.get());
                output.accept(ModItems.FIRE_HYDRANT.get());
                output.accept(ModItems.FIRE_HOSE.get());
                output.accept(ModItems.CAR_WASH.get());
                output.accept(ModItems.WASH_BAY.get());
                output.accept(ModItems.GARAGE_DOOR.get());
                output.accept(ModItems.ROLLER_SHUTTER.get());
                output.accept(ModItems.GARAGE_BUTTON.get());
                output.accept(ModItems.GARAGE_REMOTE.get());
                output.accept(ModItems.STORAGE_LIFT.get());
                output.accept(ModItems.KEY_RACK.get());
                output.accept(ModItems.LOGBOOK.get());
                output.accept(ModItems.ASPHALT.get());
                output.accept(ModItems.ASPHALT_SLAB.get());
                output.accept(ModItems.ASPHALT_STAIRS.get());
                output.accept(ModItems.ROAD_PAINT.get());
                output.accept(ModItems.STREET_POLE.get());
                output.accept(ModItems.TRAFFIC_LIGHT.get());
                output.accept(ModItems.STOP_SIGN.get());
                output.accept(ModItems.SPEED_SIGN.get());
                output.accept(ModItems.STREET_LAMP.get());
                output.accept(ModItems.BUS_STOP_SIGN.get());
                output.accept(ModItems.BUS_SHELTER.get());
                output.accept(ModItems.VANILLA_ICE_CREAM.get());
                output.accept(ModItems.CHOCOLATE_ICE_CREAM.get());
                output.accept(ModItems.STRAWBERRY_ICE_CREAM.get());
                for (var food : java.util.List.of(ModItems.BURGER, ModItems.HOT_DOG, ModItems.TACO, ModItems.PIZZA_SLICE, ModItems.FRIES, ModItems.FISH_AND_CHIPS, ModItems.DONUT, ModItems.COFFEE)) {
                    output.accept(food.get());
                }
                for (TrailerType type : TrailerType.PRESETS) {
                    output.accept(ModItems.trailer(type));
                }
                output.accept(ModItems.CAR_ENGINE.get());
                output.accept(ModItems.DIESEL_ENGINE.get());
                output.accept(ModItems.MOTORCYCLE_ENGINE.get());
                output.accept(ModItems.ELECTRIC_MOTOR.get());
                output.accept(ModItems.BATTERY_PACK.get());
                output.accept(ModItems.TIRE.get());
                output.accept(ModItems.CRAWLER_TRACK.get());
                output.accept(ModItems.MOTOR_OIL.get());
                output.accept(ModItems.ENGINE_PARTS.get());
                output.accept(ModItems.BRAKE_PADS.get());
                output.accept(ModItems.BODY_PANEL.get());
                output.accept(ModItems.CAR_WINDOW.get());
                output.accept(ModItems.CAR_LIGHT.get());
                output.accept(ModItems.SCAN_TOOL.get());
                output.accept(ModItems.SOCKET_WRENCH.get());
                output.accept(ModItems.SPARK_PLUG.get());
                output.accept(ModItems.IRIDIUM_SPARK_PLUG.get());
                output.accept(ModItems.GLOW_PLUG.get());
                output.accept(ModItems.IGNITION_COIL.get());
                output.accept(ModItems.DRIVE_BELT.get());
                output.accept(ModItems.OIL_FILTER.get());
                output.accept(ModItems.AIR_FILTER.get());
                output.accept(ModItems.FUEL_FILTER.get());
                output.accept(ModItems.VACUUM_HOSE.get());
                output.accept(ModItems.OXYGEN_SENSOR.get());
                output.accept(ModItems.THERMOSTAT.get());
                output.accept(ModItems.RELAY.get());
                output.accept(ModItems.MUFFLER_PACKING.get());
                output.accept(ModItems.DRAIN_PAN.get());
                output.accept(ModItems.USED_OIL.get());
                output.accept(ModItems.BODY_HAMMER.get());
                output.accept(ModItems.BODY_FILLER.get());
                output.accept(ModItems.SANDING_BLOCK.get());
                output.accept(ModItems.TOUCH_UP_PAINT.get());
                output.accept(ModItems.PATCH_KIT.get());
                output.accept(ModItems.CLAY_BAR.get());
                output.accept(ModItems.CAR_POLISHER.get());
                output.accept(ModItems.CAR_WAX.get());
                output.accept(ModItems.CERAMIC_COATING.get());
                output.accept(ModItems.MICROFIBER_CLOTH.get());
                for (CarType type : CarType.PRESETS) {
                    for (CarPart part : CarPart.values()) {
                        output.accept(ModItems.part(type, part));
                    }
                }
                output.accept(ModItems.TRAILER_CHASSIS.get());
                for (TrailerType type : TrailerType.PRESETS) {
                    output.accept(ModItems.trailerBody(type));
                }
            })
            .build());

    /** Everything a custom car's built from: the frames and the wrench, then the parts, sort by sort. */
    public static final Supplier<CreativeModeTab> CUSTOM = TABS.register("custom", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.reikocars.custom"))
            .withTabsBefore(ReikoCars.id("cars"))
            .icon(() -> new ItemStack(ModItems.customPart(CustomParts.get("engine_v8"))))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.PARTS_BENCH.get());
                output.accept(ModItems.ENGINE_STAND.get());
                output.accept(ModItems.CAR_LIFT.get());
                output.accept(ModItems.STORAGE_LIFT.get());
                output.accept(ModItems.ENGINE_HOIST.get());
                output.accept(ModItems.DYNO.get());
                output.accept(ModItems.DYNO_ROLLERS.get());
                output.accept(ModItems.ALIGNMENT_RACK.get());
                output.accept(ModItems.TURN_PLATE.get());
                output.accept(ModItems.TIRE_PYROMETER.get());
                output.accept(ModItems.HOP_STICK.get());
                output.accept(ModItems.LATHE.get());
                output.accept(ModItems.MILLING_MACHINE.get());
                output.accept(ModItems.GEAR_CUTTER.get());
                output.accept(ModItems.TURBO_BENCH.get());
                output.accept(ModItems.BLOWER_BENCH.get());
                output.accept(ModItems.FUEL_BENCH.get());
                output.accept(ModItems.NITROUS_BENCH.get());
                output.accept(ModItems.COOLING_BENCH.get());
                output.accept(ModItems.JET_KIT.get());
                output.accept(ModItems.TUNING_LAPTOP.get());
                output.accept(ModItems.PLUG_IN_HARNESS.get());
                output.accept(ModItems.FRAME_TABLE.get());
                ModItems.TUBES.values().forEach(tube -> output.accept(tube.get()));
                output.accept(ModItems.SHEET_BENCH.get());
                ModItems.SHEETS.values().forEach(sheet -> output.accept(sheet.get()));
                output.accept(ModItems.LAYUP_TABLE.get());
                output.accept(ModItems.AUTOCLAVE.get());
                output.accept(ModItems.FIBERGLASS_CLOTH.get());
                output.accept(ModItems.CARBON_CLOTH.get());
                output.accept(ModItems.ARAMID_CLOTH.get());
                output.accept(ModItems.EPOXY_RESIN.get());
                output.accept(ModItems.HONEYCOMB_CORE.get());
                com.reiko.cars.composite.Samples.all().forEach(output::accept);
                output.accept(ModItems.BUFFING_WHEEL.get());
                output.accept(ModItems.PLATING_TANK.get());
                output.accept(ModItems.ENGRAVERS_BENCH.get());
                output.accept(ModItems.POLISHING_COMPOUND.get());
                output.accept(ModItems.WHEEL_FOUNDRY.get());
                output.accept(ModItems.TIRE_PRESS.get());
                output.accept(ModItems.TIRE_MACHINE.get());
                output.accept(ModItems.WHEEL_BALANCER.get());
                output.accept(ModItems.WHEEL_WEIGHTS.get());
                output.accept(ModItems.BRAKE_BENCH.get());
                for (com.reiko.cars.brakes.BrakeDesign.Preset preset : com.reiko.cars.brakes.BrakeDesign.Preset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.brakes.BrakeDesign.PART).with(preset.design)));
                }
                output.accept(ModItems.DASH_BENCH.get());
                for (com.reiko.cars.dashboard.DashPreset preset : com.reiko.cars.dashboard.DashPreset.values()) {
                    if (preset != com.reiko.cars.dashboard.DashPreset.BLANK) {
                        output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.dashboard.DashDesign.PART).with(preset.design)));
                    }
                }
                output.accept(ModItems.BODY_KIT_BENCH.get());
                for (com.reiko.cars.bodykit.KitPreset preset : com.reiko.cars.bodykit.KitPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(preset.what.part).with(preset.design)));
                }
                output.accept(ModItems.MOTORCYCLE_BENCH.get());
                com.reiko.cars.bikeparts.TankDesign.samples().forEach(design -> output.accept(
                        com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.bikeparts.TankDesign.PART).with(design))));
                com.reiko.cars.bikeparts.BarsDesign.samples().forEach(design -> output.accept(
                        com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.bikeparts.BarsDesign.PART).with(design))));
                java.util.stream.Stream.of(com.reiko.cars.bikeparts.FairingDesign.samples(), com.reiko.cars.bikeparts.TailDesign.samples(), com.reiko.cars.bikeparts.SaddleDesign.samples())
                        .flatMap(java.util.List::stream).forEach(design -> output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(design.part()).with(design))));
                output.accept(ModItems.HEADER_BENCH.get());
                com.reiko.cars.headers.HeaderDesign.samples().forEach(design -> output.accept(
                        com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.headers.HeaderDesign.PART).with(design))));
                output.accept(ModItems.MUFFLER_BENCH.get());
                for (com.reiko.cars.mufflers.MufflerPreset preset : com.reiko.cars.mufflers.MufflerPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.mufflers.MufflerDesign.PART).with(preset.design)));
                }
                output.accept(ModItems.CARVING_BENCH.get());
                for (com.reiko.cars.grips.GripPreset preset : com.reiko.cars.grips.GripPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(preset.design.part()).with(preset.design)));
                }
                output.accept(ModItems.SPRING_BENCH.get());
                for (com.reiko.cars.springs.SpringPreset preset : com.reiko.cars.springs.SpringPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(preset.design.part()).with(preset.design)));
                }
                output.accept(ModItems.SHOCK_SPANNER.get());
                output.accept(ModItems.SEAT_BENCH.get());
                for (com.reiko.cars.seats.SeatPreset preset : com.reiko.cars.seats.SeatPreset.ALL) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.seats.SeatDesign.PART).with(preset.design)));
                }
                output.accept(ModItems.CAGE_BENCH.get());
                for (com.reiko.cars.cage.CagePreset preset : com.reiko.cars.cage.CagePreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.cage.CageDesign.PART).with(preset.design())));
                }
                output.accept(ModItems.SPEAKER_BENCH.get());
                for (com.reiko.cars.speaker.BoxPreset preset : com.reiko.cars.speaker.BoxPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.speaker.BoxDesign.PART).with(preset.design)));
                }
                output.accept(ModItems.ENGINE_FOUNDRY.get());
                for (com.reiko.cars.casting.BlockPreset preset : com.reiko.cars.casting.BlockPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get(com.reiko.cars.casting.BlockDesign.PART).with(preset.design)));
                }
                output.accept(ModItems.WINDING_BENCH.get());
                for (com.reiko.cars.electric.hand.CoilPreset preset : com.reiko.cars.electric.hand.CoilPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(preset.design.made()));
                }
                output.accept(ModItems.CELL_BENCH.get());
                for (com.reiko.cars.electric.hand.CellPreset preset : com.reiko.cars.electric.hand.CellPreset.values()) {
                    output.accept(com.reiko.cars.custom.CustomPartItem.fresh(preset.design.made()));
                }
                output.accept(ModItems.LAMP_BENCH.get());
                output.accept(ModItems.GLASS_BENCH.get());
                output.accept(ModItems.SUCTION_CUPS.get());
                for (com.reiko.cars.glass.PanePreset pane : com.reiko.cars.glass.PanePreset.values()) {
                    output.accept(com.reiko.cars.glass.PaneItem.stack(pane.design, com.reiko.cars.custom.Craft.NONE));
                }
                output.accept(ModItems.SEWING_MACHINE.get());
                for (com.reiko.cars.interior.Upholstery cover : com.reiko.cars.interior.Upholstery.SAMPLES) {
                    output.accept(com.reiko.cars.interior.UpholsteryItem.roll(cover, 1));
                }
                output.accept(ModItems.PAINT_BOOTH.get());
                output.accept(ModItems.BOOTH_FLOOR.get());
                output.accept(ModItems.BOOTH_WALL.get());
                output.accept(ModItems.BOOTH_LIGHT.get());
                output.accept(ModItems.SPRAY_GUN.get());
                output.accept(ModItems.ANGLE_GRINDER.get());
                output.accept(ModItems.WELDER.get());
                output.accept(ModItems.WELDING_ROD.get());
                output.accept(ModItems.WELDING_MASK.get());
                output.accept(ModItems.BODY_SECTION.get());
                output.accept(ModItems.WIRE_STRIPPERS.get());
                output.accept(ModItems.WIRE.get());
                output.accept(ModItems.HEAVY_WIRE.get());
                output.accept(ModItems.FUSE.get());
                output.accept(ModItems.LOCK_PICKS.get());
                output.accept(ModItems.CAR_WRENCH.get());
                output.accept(ModItems.BLUEPRINT.get());
                output.accept(ModItems.BADGE.get());
                output.accept(ModItems.CAR_WRAP.get());
                output.accept(ModItems.STRIPING_BRUSH.get());
                output.accept(ModItems.WIRE_BRUSH.get());
                output.accept(ModItems.SCRAP_METAL.get());
                output.accept(ModItems.SCRAP_HEAP.get());
                output.accept(ModItems.CRUSHED_CAR.get());
                output.accept(ModItems.TIRE_STACK.get());
                output.accept(ModItems.CORRUGATED_FENCE.get());
                output.accept(ModItems.GRASS_CLIPPINGS.get());
                output.accept(ModItems.LOOSE_HAY.get());
                output.accept(ModItems.STRAW.get());
                output.accept(ModItems.MEADOW_BALE.get());
                output.accept(ModItems.STRAW_BALE.get());
                output.accept(ModItems.ROUND_HAY_BALE.get());
                output.accept(ModItems.ROUND_WHEAT_BALE.get());
                output.accept(ModItems.ROUND_STRAW_BALE.get());
                output.accept(ModItems.MOWN_GRASS.get());
                for (CarType type : CarType.values()) {
                    if (type.isCustom()) {
                        output.accept(ModItems.car(type));
                    }
                }
                for (TrailerType type : TrailerType.values()) {
                    if (type.isCustom()) {
                        output.accept(ModItems.trailer(type));
                    }
                }
                ModItems.DUTY_KITS.values().forEach(kit -> output.accept(kit.get()));
                CustomParts.ALL.forEach(part -> output.accept(ModItems.customPart(part)));
                // Some engines built up by hand, and a finished car on each frame, to drive or to take apart.
                Examples.engines().forEach(engine -> output.accept(CustomPartItem.stack(engine)));
                for (CarType type : CarType.values()) {
                    if (type.isCustom()) {
                        output.accept(Examples.stack(type));
                    }
                }
                Examples.rods().forEach(each -> output.accept(each.stack()));
                Examples.wild().forEach(each -> output.accept(each.stack()));
                Examples.own().forEach(each -> output.accept(each.stack()));
                Examples.drawn().forEach(each -> output.accept(each.stack()));
                Examples.rigs().forEach(each -> output.accept(each.stack()));
                Examples.bodied().forEach(each -> output.accept(each.stack()));
                Examples.weathered().forEach(each -> output.accept(each.stack()));
                Examples.wired().forEach(each -> output.accept(each.stack()));
                Examples.assisted().forEach(each -> output.accept(each.stack()));
                Examples.duty().forEach(each -> output.accept(each.stack()));
                Examples.electric().forEach(each -> output.accept(each.stack()));
                Examples.homes().forEach(each -> output.accept(each.stack()));
                Examples.geared().forEach(each -> output.accept(each.stack()));
                Examples.blown().forEach(each -> output.accept(each.stack()));
                Examples.driven().forEach(each -> output.accept(each.stack()));
                Examples.fed().forEach(each -> output.accept(each.stack()));
                Examples.sprayed().forEach(each -> output.accept(each.stack()));
                Examples.cooled().forEach(each -> output.accept(each.stack()));
                Examples.piped().forEach(each -> output.accept(each.stack()));
                Examples.muffled().forEach(each -> output.accept(each.stack()));
                Examples.cast().forEach(each -> output.accept(each.stack()));
                Examples.wound().forEach(each -> output.accept(each.stack()));
                Examples.trips().forEach(each -> output.accept(each.stack()));
                Examples.service().forEach(each -> output.accept(each.stack()));
                Examples.setUp().forEach(each -> output.accept(each.stack()));
                Examples.light().forEach(each -> output.accept(each.stack()));
                Examples.braked().forEach(each -> output.accept(each.stack()));
                Examples.dashed().forEach(each -> output.accept(each.stack()));
                Examples.held().forEach(each -> output.accept(each.stack()));
                Examples.sprung().forEach(each -> output.accept(each.stack()));
                Examples.seated().forEach(each -> output.accept(each.stack()));
                Examples.caged().forEach(each -> output.accept(each.stack()));
                Examples.loud().forEach(each -> output.accept(each.stack()));
                Examples.kitted().forEach(each -> output.accept(each.stack()));
                Examples.shaped().forEach(each -> output.accept(each.stack()));
                Examples.axled().forEach(each -> output.accept(each.stack()));
                Examples.together().forEach(each -> output.accept(each.stack()));
                Examples.handmade().forEach(each -> output.accept(each.stack()));
                Examples.farm().forEach(each -> output.accept(each.stack()));
                ExampleTrailers.all().forEach(output::accept);
                ExampleTrailers.TOOLS.forEach(tool -> output.accept(tool.stack()));
                // And some wrecks to bring back.
                net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(1957L);
                for (com.reiko.cars.custom.Wrecks.Kind kind : com.reiko.cars.custom.Wrecks.Kind.values()) {
                    for (int i = 0; i < 3; i++) {
                        output.accept(com.reiko.cars.custom.Wrecks.stack(com.reiko.cars.custom.Wrecks.random(kind, random)));
                    }
                }
            })
            .build());

    private ModCreativeTabs() {
    }
}
