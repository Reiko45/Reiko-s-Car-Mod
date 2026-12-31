package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.fare.FareMenu;
import com.reiko.cars.fare.FareSettingsMenu;
import com.reiko.cars.mail.MailboxMenu;
import com.reiko.cars.pump.PumpMenu;
import com.reiko.cars.repair.RepairBenchMenu;
import com.reiko.cars.sale.CarSaleMenu;
import com.reiko.cars.parking.ParkingMeterMenu;
import com.reiko.cars.toll.TollBoothMenu;
import com.reiko.cars.toll.TollMenu;
import com.reiko.cars.sale.DealershipMenu;
import com.reiko.cars.workbench.CarWorkbenchMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ReikoCars.MODID);

    public static final Supplier<MenuType<PumpMenu>> PUMP = MENUS.register("gas_pump", () -> IMenuTypeExtension.create(PumpMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.charge.ChargerMenu>> CHARGER = MENUS.register("charging_station",
            () -> IMenuTypeExtension.create(com.reiko.cars.charge.ChargerMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.electric.HomeChargerMenu>> HOME_CHARGER = MENUS.register("home_charger",
            () -> IMenuTypeExtension.create(com.reiko.cars.electric.HomeChargerMenu::new));
    public static final Supplier<MenuType<CarWorkbenchMenu>> CAR_WORKBENCH = MENUS.register("car_workbench",
            () -> new MenuType<>(CarWorkbenchMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final Supplier<MenuType<com.reiko.cars.custom.PartsBenchMenu>> PARTS_BENCH = MENUS.register("parts_bench",
            () -> new MenuType<>(com.reiko.cars.custom.PartsBenchMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<com.reiko.cars.interior.SewingMenu>> SEWING_MACHINE = MENUS.register("sewing_machine",
            () -> new MenuType<>(com.reiko.cars.interior.SewingMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final Supplier<MenuType<com.reiko.cars.dyno.DynoMenu>> DYNO = MENUS.register("dyno",
            () -> IMenuTypeExtension.create(com.reiko.cars.dyno.DynoMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.setup.AlignmentMenu>> ALIGNMENT_RACK = MENUS.register("alignment_rack",
            () -> IMenuTypeExtension.create(com.reiko.cars.setup.AlignmentMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.machining.MachineMenu>> MACHINE = MENUS.register("machine",
            () -> IMenuTypeExtension.create(com.reiko.cars.machining.MachineMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.sheet.SheetBenchMenu>> SHEET_BENCH = MENUS.register("sheet_metal_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.sheet.SheetBenchMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.chassis.FrameTableMenu>> FRAME_TABLE = MENUS.register("frame_table",
            () -> IMenuTypeExtension.create(com.reiko.cars.chassis.FrameTableMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.glass.GlassMenu>> GLASS_SHOP = MENUS.register("glass_shop",
            () -> IMenuTypeExtension.create(com.reiko.cars.glass.GlassMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.brakes.BrakeMenu>> BRAKE_BENCH = MENUS.register("brake_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.brakes.BrakeMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.dashboard.DashMenu>> DASH_BENCH = MENUS.register("dash_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.dashboard.DashMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.key.KeyMenu>> KEY_BENCH = MENUS.register("key_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.key.KeyMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.bodykit.KitMenu>> BODY_KIT_BENCH = MENUS.register("body_kit_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.bodykit.KitMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.mufflers.MufflerMenu>> MUFFLER_BENCH = MENUS.register("muffler_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.mufflers.MufflerMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.headers.HeaderMenu>> HEADER_BENCH = MENUS.register("header_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.headers.HeaderMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.grips.GripMenu>> CARVING_BENCH = MENUS.register("carving_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.grips.GripMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.springs.SpringMenu>> SPRING_BENCH = MENUS.register("spring_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.springs.SpringMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.seats.SeatMenu>> SEAT_BENCH = MENUS.register("seat_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.seats.SeatMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.cage.CageMenu>> CAGE_BENCH = MENUS.register("cage_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.cage.CageMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.speaker.BoxMenu>> SPEAKER_BENCH = MENUS.register("speaker_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.speaker.BoxMenu::new));

    public static final Supplier<MenuType<com.reiko.cars.casting.CastingMenu>> ENGINE_FOUNDRY = MENUS.register("engine_foundry",
            () -> IMenuTypeExtension.create(com.reiko.cars.casting.CastingMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.electric.hand.HandBenchMenu>> HAND_BENCH = MENUS.register("hand_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.electric.hand.HandBenchMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.bikeparts.BikeBenchMenu>> MOTORCYCLE_BENCH = MENUS.register("motorcycle_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.bikeparts.BikeBenchMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.wheels.WheelMenu>> WHEEL_SHOP = MENUS.register("wheel_shop",
            () -> IMenuTypeExtension.create(com.reiko.cars.wheels.WheelMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.plating.PlatingMenu>> PLATING = MENUS.register("plating",
            () -> IMenuTypeExtension.create(com.reiko.cars.plating.PlatingMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.composite.CompositeMenu>> COMPOSITES = MENUS.register("composites",
            () -> IMenuTypeExtension.create(com.reiko.cars.composite.CompositeMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.paint.PaintBoothMenu>> PAINT_BOOTH = MENUS.register("paint_booth",
            () -> IMenuTypeExtension.create(com.reiko.cars.paint.PaintBoothMenu::new));
    public static final Supplier<MenuType<RepairBenchMenu>> REPAIR_BENCH = MENUS.register("repair_bench",
            () -> IMenuTypeExtension.create(RepairBenchMenu::new));

    public static final Supplier<MenuType<MailboxMenu>> MAILBOX = MENUS.register("mailbox",
            () -> IMenuTypeExtension.create(MailboxMenu::new));

    public static final Supplier<MenuType<FareMenu>> FARE = MENUS.register("fare", () -> IMenuTypeExtension.create(FareMenu::new));
    public static final Supplier<MenuType<FareSettingsMenu>> FARE_SETTINGS = MENUS.register("fare_settings",
            () -> IMenuTypeExtension.create(FareSettingsMenu::new));

    public static final Supplier<MenuType<CarSaleMenu>> CAR_SALE = MENUS.register("car_sale", () -> IMenuTypeExtension.create(CarSaleMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.impound.ImpoundMenu>> IMPOUND = MENUS.register("impound",
            () -> IMenuTypeExtension.create(com.reiko.cars.impound.ImpoundMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.tuning.TuningBenchMenu>> TUNING_BENCH = MENUS.register("tuning_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.tuning.TuningBenchMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.racing.RaceControlMenu>> RACE_CONTROL = MENUS.register("race_control",
            () -> IMenuTypeExtension.create(com.reiko.cars.racing.RaceControlMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.dmv.DmvMenu>> DMV = MENUS.register("dmv",
            () -> IMenuTypeExtension.create(com.reiko.cars.dmv.DmvMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.rental.RentalMenu>> RENTAL = MENUS.register("rental",
            () -> IMenuTypeExtension.create(com.reiko.cars.rental.RentalMenu::new));
    public static final Supplier<MenuType<DealershipMenu>> DEALERSHIP = MENUS.register("dealership",
            () -> IMenuTypeExtension.create(DealershipMenu::new));

    public static final Supplier<MenuType<ParkingMeterMenu>> PARKING_METER = MENUS.register("parking_meter",
            () -> IMenuTypeExtension.create(ParkingMeterMenu::new));
    public static final Supplier<MenuType<TollMenu>> TOLL = MENUS.register("toll", () -> IMenuTypeExtension.create(TollMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.radio.RadioMenu>> RADIO = MENUS.register("radio",
            () -> IMenuTypeExtension.create(com.reiko.cars.radio.RadioMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.bus.BusStopMenu>> BUS_STOP = MENUS.register("bus_stop",
            () -> IMenuTypeExtension.create(com.reiko.cars.bus.BusStopMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.trailer.CamperMenu>> CAMPER = MENUS.register("camper",
            () -> IMenuTypeExtension.create(com.reiko.cars.trailer.CamperMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.road.PaverMenu>> PAVER = MENUS.register("road_paver",
            () -> IMenuTypeExtension.create(com.reiko.cars.road.PaverMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.traffic.RoadSignMenu>> ROAD_SIGN = MENUS.register("road_sign",
            () -> IMenuTypeExtension.create(com.reiko.cars.traffic.RoadSignMenu::new));
    public static final Supplier<MenuType<TollBoothMenu>> TOLL_BOOTH = MENUS.register("toll_booth", () -> IMenuTypeExtension.create(TollBoothMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.wash.WashPayMenu>> WASH_PAY = MENUS.register("wash_pay",
            () -> IMenuTypeExtension.create(com.reiko.cars.wash.WashPayMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.wash.WashOwnerMenu>> WASH_OWNER = MENUS.register("wash_owner",
            () -> IMenuTypeExtension.create(com.reiko.cars.wash.WashOwnerMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.home.HomeMenu>> HOME = MENUS.register("home",
            () -> IMenuTypeExtension.create(com.reiko.cars.home.HomeMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.custom.PartsBenchMenu>> TRUCK_BENCH = MENUS.register("truck_bench",
            () -> IMenuTypeExtension.create(com.reiko.cars.custom.PartsBenchMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.workshop.DrawersMenu>> PARTS_DRAWERS = MENUS.register("parts_drawers",
            () -> IMenuTypeExtension.create(com.reiko.cars.workshop.DrawersMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.home.CounterMenu>> FOOD_TRUCK = MENUS.register("food_truck",
            () -> IMenuTypeExtension.create(com.reiko.cars.home.CounterMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.icecream.IceCreamMenu>> ICE_CREAM = MENUS.register("ice_cream",
            () -> IMenuTypeExtension.create(com.reiko.cars.icecream.IceCreamMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.insurance.InsuranceMenu>> INSURANCE = MENUS.register("insurance",
            () -> IMenuTypeExtension.create(com.reiko.cars.insurance.InsuranceMenu::new));

    public static final Supplier<MenuType<com.reiko.cars.garage.GarageMenu>> GARAGE = MENUS.register("garage",
            () -> IMenuTypeExtension.create(com.reiko.cars.garage.GarageMenu::new));
    public static final Supplier<MenuType<com.reiko.cars.garage.ParkingMenu>> PARKING = MENUS.register("parking",
            () -> IMenuTypeExtension.create(com.reiko.cars.garage.ParkingMenu::new));

    private ModMenus() {
    }
}
