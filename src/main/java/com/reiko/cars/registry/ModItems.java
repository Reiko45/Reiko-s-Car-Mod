package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.key.BlankKeyItem;
import com.reiko.cars.key.CarKeyItem;
import com.reiko.cars.mail.ParcelItem;
import com.reiko.cars.sale.ForSaleSignItem;
import com.reiko.cars.trailer.TrailerItem;
import com.reiko.cars.trailer.TrailerPartItem;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.workbench.CarPart;
import com.reiko.cars.workbench.CarPartItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ReikoCars.MODID);

    private static final Map<CarType, DeferredItem<CarItem>> CARS = new EnumMap<>(CarType.class);
    private static final Map<CarType, Map<CarPart, DeferredItem<CarPartItem>>> PARTS = new EnumMap<>(CarType.class);
    private static final Map<TrailerType, DeferredItem<TrailerItem>> TRAILERS = new EnumMap<>(TrailerType.class);
    private static final Map<TrailerType, DeferredItem<TrailerPartItem>> TRAILER_BODIES = new EnumMap<>(TrailerType.class);
    private static final Map<com.reiko.cars.tuning.TuningKit, DeferredItem<com.reiko.cars.tuning.TuningKitItem>> KITS =
            new EnumMap<>(com.reiko.cars.tuning.TuningKit.class);

    static {
        for (com.reiko.cars.tuning.TuningKit kit : com.reiko.cars.tuning.TuningKit.values()) {
            KITS.put(kit, ITEMS.register(kit.id(), () -> new com.reiko.cars.tuning.TuningKitItem(kit, new Item.Properties().stacksTo(16))));
        }
    }

    /** Upholstery off a Sewing Machine, to cover the inside of a custom car in. */
    public static final DeferredItem<com.reiko.cars.interior.UpholsteryItem> UPHOLSTERY = ITEMS.register("upholstery",
            () -> new com.reiko.cars.interior.UpholsteryItem(new Item.Properties()));

    /** Every part a custom car can be built from, and the wrench that bolts them on. */
    private static final Map<com.reiko.cars.custom.CustomPart, DeferredItem<com.reiko.cars.custom.CustomPartItem>> CUSTOM_PARTS =
            new java.util.LinkedHashMap<>();
    public static final DeferredItem<com.reiko.cars.custom.WrenchItem> CAR_WRENCH = ITEMS.register("car_wrench",
            () -> new com.reiko.cars.custom.WrenchItem(new Item.Properties().stacksTo(1)));
    /** Takes the rust off what comes out of a wreck; and what's left of what's past saving. */
    public static final DeferredItem<com.reiko.cars.custom.WireBrushItem> WIRE_BRUSH = ITEMS.register("wire_brush",
            () -> new com.reiko.cars.custom.WireBrushItem(new Item.Properties().durability(384)));
    /** A part on its way to being made by hand. */
    public static final DeferredItem<com.reiko.cars.machining.BlankItem> MACHINIST_BLANK = ITEMS.register("machinist_blank",
            () -> new com.reiko.cars.machining.BlankItem(new Item.Properties().stacksTo(16)));
    /** What a Sheet Metal Bench works. */
    public static final Map<com.reiko.cars.sheet.SheetMetal, DeferredItem<Item>> SHEETS = new EnumMap<>(com.reiko.cars.sheet.SheetMetal.class);

    static {
        for (com.reiko.cars.sheet.SheetMetal metal : com.reiko.cars.sheet.SheetMetal.values()) {
            SHEETS.put(metal, ITEMS.registerSimpleItem(metal.id() + "_sheet"));
        }
    }

    /** What a Frame Table cuts frames out of. */
    public static final Map<com.reiko.cars.chassis.FrameDesign.Metal, DeferredItem<Item>> TUBES = new EnumMap<>(com.reiko.cars.chassis.FrameDesign.Metal.class);

    static {
        for (com.reiko.cars.chassis.FrameDesign.Metal metal : com.reiko.cars.chassis.FrameDesign.Metal.values()) {
            TUBES.put(metal, ITEMS.registerSimpleItem(metal.id() + "_tube"));
        }
    }

    public static final DeferredItem<Item> SCRAP_METAL = ITEMS.registerSimpleItem("scrap_metal");
    public static final DeferredItem<BlockItem> SCRAP_HEAP = ITEMS.registerSimpleBlockItem(ModBlocks.SCRAP_HEAP);
    public static final DeferredItem<BlockItem> CRUSHED_CAR = ITEMS.registerSimpleBlockItem(ModBlocks.CRUSHED_CAR);
    public static final DeferredItem<BlockItem> TIRE_STACK = ITEMS.registerSimpleBlockItem(ModBlocks.TIRE_STACK);
    public static final DeferredItem<BlockItem> CORRUGATED_FENCE = ITEMS.registerSimpleBlockItem(ModBlocks.CORRUGATED_FENCE);
    /** What comes off a field, loose or in bales. */
    public static final DeferredItem<Item> GRASS_CLIPPINGS = ITEMS.registerSimpleItem("grass_clippings");
    public static final DeferredItem<Item> LOOSE_HAY = ITEMS.registerSimpleItem("loose_hay");
    public static final DeferredItem<Item> STRAW = ITEMS.registerSimpleItem("straw");
    public static final DeferredItem<BlockItem> MEADOW_BALE = ITEMS.registerSimpleBlockItem(ModBlocks.MEADOW_BALE);
    public static final DeferredItem<BlockItem> STRAW_BALE = ITEMS.registerSimpleBlockItem(ModBlocks.STRAW_BALE);
    public static final DeferredItem<BlockItem> ROUND_HAY_BALE = ITEMS.registerSimpleBlockItem(ModBlocks.ROUND_HAY_BALE, new Item.Properties().stacksTo(16));
    public static final DeferredItem<BlockItem> ROUND_WHEAT_BALE = ITEMS.registerSimpleBlockItem(ModBlocks.ROUND_WHEAT_BALE, new Item.Properties().stacksTo(16));
    public static final DeferredItem<BlockItem> ROUND_STRAW_BALE = ITEMS.registerSimpleBlockItem(ModBlocks.ROUND_STRAW_BALE, new Item.Properties().stacksTo(16));
    public static final DeferredItem<BlockItem> MOWN_GRASS = ITEMS.registerSimpleBlockItem(ModBlocks.MOWN_GRASS);
    /** A custom car on paper, to share and to build from; or a blank one. */
    public static final DeferredItem<com.reiko.cars.custom.BlueprintItem> BLUEPRINT = ITEMS.register("blueprint",
            () -> new com.reiko.cars.custom.BlueprintItem(new Item.Properties().stacksTo(16)));
    /** A player's own badge for their cars; or a blank one, to draw it on. */
    public static final DeferredItem<com.reiko.cars.badge.BadgeItem> BADGE = ITEMS.register("badge",
            () -> new com.reiko.cars.badge.BadgeItem(new Item.Properties()));

    /** A design a player's drawn to go all over a car; or a blank one, to draw it on. */
    public static final DeferredItem<com.reiko.cars.wrap.WrapItem> CAR_WRAP = ITEMS.register("car_wrap",
            () -> new com.reiko.cars.wrap.WrapItem(new Item.Properties().stacksTo(16)));
    /** For painting fine lines on a car by hand. */
    public static final DeferredItem<com.reiko.cars.stripe.StripingBrushItem> STRIPING_BRUSH = ITEMS.register("striping_brush",
            () -> new com.reiko.cars.stripe.StripingBrushItem(new Item.Properties().durability(400)));

    static {
        for (com.reiko.cars.custom.CustomPart part : com.reiko.cars.custom.CustomParts.ALL) {
            CUSTOM_PARTS.put(part, ITEMS.register(part.id(),
                    () -> new com.reiko.cars.custom.CustomPartItem(part, new Item.Properties().stacksTo(16))));
        }
    }

    static {
        for (CarType type : CarType.values()) {
            CARS.put(type, ITEMS.register(type.id(), () -> type.isCustom() ? new com.reiko.cars.custom.CustomCarItem(type, new Item.Properties().stacksTo(1))
                    : new CarItem(type, new Item.Properties().stacksTo(1))));
        }
        for (CarType type : CarType.PRESETS) {
            Map<CarPart, DeferredItem<CarPartItem>> parts = new EnumMap<>(CarPart.class);
            for (CarPart part : CarPart.values()) {
                parts.put(part, ITEMS.register(type.id() + "_" + part.id(),
                        () -> new CarPartItem(type, part, new Item.Properties().stacksTo(16))));
            }
            PARTS.put(type, parts);
        }
        for (TrailerType type : TrailerType.values()) {
            TRAILERS.put(type, ITEMS.register(type.id(), () -> type.isCustom() ? new com.reiko.cars.custom.CustomTrailerItem(type, new Item.Properties().stacksTo(1))
                    : new TrailerItem(type, new Item.Properties().stacksTo(1))));
        }
        for (TrailerType type : TrailerType.PRESETS) {
            TRAILER_BODIES.put(type, ITEMS.register(type.id() + "_body", () -> new TrailerPartItem(type, new Item.Properties().stacksTo(16))));
        }
    }

    /** Every trailer's chassis: built into a trailer at the workbench with that trailer's body and four tires. */
    public static final DeferredItem<TrailerPartItem> TRAILER_CHASSIS = ITEMS.register("trailer_chassis",
            () -> new TrailerPartItem(null, new Item.Properties().stacksTo(16)));

    public static final DeferredItem<Item> TIRE = ITEMS.registerSimpleItem("tire");
    /** What the excavator and the bulldozer run on, in place of tires. */
    public static final DeferredItem<Item> CRAWLER_TRACK = ITEMS.registerSimpleItem("crawler_track");
    public static final DeferredItem<Item> CAR_ENGINE = ITEMS.registerSimpleItem("car_engine");
    /** The semi's engine. */
    public static final DeferredItem<Item> DIESEL_ENGINE = ITEMS.registerSimpleItem("diesel_engine");
    /** Every motorcycle's engine. */
    public static final DeferredItem<Item> MOTORCYCLE_ENGINE = ITEMS.registerSimpleItem("motorcycle_engine");
    /** Every electric vehicle's engine. */
    public static final DeferredItem<Item> ELECTRIC_MOTOR = ITEMS.registerSimpleItem("electric_motor");
    /** An electric vehicle's battery, built into its chassis; the charging station takes one too. */
    public static final DeferredItem<Item> BATTERY_PACK = ITEMS.registerSimpleItem("battery_pack");
    public static final DeferredItem<DoubleHighBlockItem> CHARGING_STATION = ITEMS.register("charging_station",
            () -> new DoubleHighBlockItem(ModBlocks.CHARGING_STATION.get(), new Item.Properties()));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> HOME_CHARGER = ITEMS.registerSimpleBlockItem(ModBlocks.HOME_CHARGER);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> FAST_CHARGER = ITEMS.registerSimpleBlockItem(ModBlocks.FAST_CHARGER);
    public static final DeferredItem<DoubleHighBlockItem> GAS_PUMP = ITEMS.register("gas_pump",
            () -> new DoubleHighBlockItem(ModBlocks.GAS_PUMP.get(), new Item.Properties()));
    public static final DeferredItem<DoubleHighBlockItem> DIESEL_PUMP = ITEMS.register("diesel_pump",
            () -> new DoubleHighBlockItem(ModBlocks.DIESEL_PUMP.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> CAR_WORKBENCH = ITEMS.registerSimpleBlockItem(ModBlocks.CAR_WORKBENCH);
    public static final DeferredItem<BlockItem> REPAIR_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.REPAIR_BENCH);

    public static final DeferredItem<BlockItem> MAILBOX = ITEMS.registerSimpleBlockItem(ModBlocks.MAILBOX);
    /** Items wrapped up for someone at a mailbox. Only made there. */
    public static final DeferredItem<ParcelItem> PARCEL = ITEMS.register("parcel", () -> new ParcelItem(new Item.Properties().stacksTo(1)));

    /** An uncut key, cut for a car or trailer by its owner. */
    public static final DeferredItem<BlankKeyItem> BLANK_KEY = ITEMS.register("blank_key", () -> new BlankKeyItem(new Item.Properties()));
    /** A key cut for one car or trailer. Only made by cutting a blank. */
    public static final DeferredItem<CarKeyItem> CAR_KEY = ITEMS.register("car_key", () -> new CarKeyItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BlockItem> DEALERSHIP = ITEMS.registerSimpleBlockItem(ModBlocks.DEALERSHIP);
    public static final DeferredItem<BlockItem> IMPOUND_OFFICE = ITEMS.registerSimpleBlockItem(ModBlocks.IMPOUND_OFFICE);
    public static final DeferredItem<BlockItem> RENTAL_DESK = ITEMS.registerSimpleBlockItem(ModBlocks.RENTAL_DESK);
    public static final DeferredItem<BlockItem> DMV_OFFICE = ITEMS.registerSimpleBlockItem(ModBlocks.DMV_OFFICE);
    public static final DeferredItem<BlockItem> PARTS_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.PARTS_BENCH);
    public static final DeferredItem<BlockItem> SEWING_MACHINE = ITEMS.registerSimpleBlockItem(ModBlocks.SEWING_MACHINE);
    public static final DeferredItem<BlockItem> BUFFING_WHEEL = ITEMS.registerSimpleBlockItem(ModBlocks.BUFFING_WHEEL);
    public static final DeferredItem<BlockItem> PLATING_TANK = ITEMS.registerSimpleBlockItem(ModBlocks.PLATING_TANK);
    public static final DeferredItem<BlockItem> ENGRAVERS_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.ENGRAVERS_BENCH);
    public static final DeferredItem<BlockItem> LAYUP_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.LAYUP_TABLE);
    public static final DeferredItem<BlockItem> AUTOCLAVE = ITEMS.registerSimpleBlockItem(ModBlocks.AUTOCLAVE);
    /** What light body parts are laid up out of, a sheet at a time; what it's soaked in; and what goes between the sheets to make one stiff. */
    public static final DeferredItem<Item> FIBERGLASS_CLOTH = ITEMS.registerSimpleItem("fiberglass_cloth");
    public static final DeferredItem<Item> CARBON_CLOTH = ITEMS.registerSimpleItem("carbon_cloth");
    public static final DeferredItem<Item> ARAMID_CLOTH = ITEMS.registerSimpleItem("aramid_cloth");
    public static final DeferredItem<Item> EPOXY_RESIN = ITEMS.registerSimpleItem("epoxy_resin");
    public static final DeferredItem<Item> HONEYCOMB_CORE = ITEMS.registerSimpleItem("honeycomb_core");
    /** A mold taken off a body part, with or without something lying in it. */
    public static final DeferredItem<com.reiko.cars.composite.MoldItem> PANEL_MOLD = ITEMS.registerItem("panel_mold", com.reiko.cars.composite.MoldItem::new, new Item.Properties().stacksTo(1));
    /** What parts are buffed with, and cars polished. */
    public static final DeferredItem<Item> POLISHING_COMPOUND = ITEMS.registerSimpleItem("polishing_compound");
    public static final DeferredItem<BlockItem> LAMP_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.LAMP_BENCH);
    public static final DeferredItem<BlockItem> GLASS_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.GLASS_BENCH);
    public static final DeferredItem<BlockItem> BRAKE_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.BRAKE_BENCH);
    public static final DeferredItem<BlockItem> DASH_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.DASH_BENCH);
    public static final DeferredItem<BlockItem> KEY_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.KEY_BENCH);
    public static final DeferredItem<BlockItem> BODY_KIT_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.BODY_KIT_BENCH);
    public static final DeferredItem<BlockItem> HEADER_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.HEADER_BENCH);
    public static final DeferredItem<BlockItem> MUFFLER_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.MUFFLER_BENCH);
    public static final DeferredItem<BlockItem> CARVING_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.CARVING_BENCH);
    public static final DeferredItem<BlockItem> SPRING_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.SPRING_BENCH);
    public static final DeferredItem<BlockItem> SEAT_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.SEAT_BENCH);
    public static final DeferredItem<BlockItem> CAGE_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.CAGE_BENCH);
    public static final DeferredItem<BlockItem> SPEAKER_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.SPEAKER_BENCH);
    public static final DeferredItem<BlockItem> ENGINE_FOUNDRY = ITEMS.registerSimpleBlockItem(ModBlocks.ENGINE_FOUNDRY);
    public static final DeferredItem<BlockItem> WINDING_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.WINDING_BENCH);
    public static final DeferredItem<BlockItem> CELL_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.CELL_BENCH);
    public static final DeferredItem<BlockItem> MOTORCYCLE_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.MOTORCYCLE_BENCH);
    public static final DeferredItem<BlockItem> WHEEL_FOUNDRY = ITEMS.registerSimpleBlockItem(ModBlocks.WHEEL_FOUNDRY);
    public static final DeferredItem<BlockItem> TIRE_PRESS = ITEMS.registerSimpleBlockItem(ModBlocks.TIRE_PRESS);
    public static final DeferredItem<BlockItem> TIRE_MACHINE = ITEMS.registerSimpleBlockItem(ModBlocks.TIRE_MACHINE);
    public static final DeferredItem<BlockItem> WHEEL_BALANCER = ITEMS.registerSimpleBlockItem(ModBlocks.WHEEL_BALANCER);
    /** Clipped on a rim at a Wheel Balancer, up to twenty grams of it at a time. */
    public static final DeferredItem<Item> WHEEL_WEIGHTS = ITEMS.registerSimpleItem("wheel_weights");
    /** A pane cut to somebody's own design at a Glass Bench, and what takes one out of a car again. */
    public static final DeferredItem<com.reiko.cars.glass.PaneItem> WINDOW_GLASS = ITEMS.register("window_glass",
            () -> new com.reiko.cars.glass.PaneItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> SUCTION_CUPS = ITEMS.registerSimpleItem("suction_cups", new Item.Properties().stacksTo(1));
    public static final DeferredItem<BlockItem> ENGINE_STAND = ITEMS.registerSimpleBlockItem(ModBlocks.ENGINE_STAND);
    public static final DeferredItem<com.reiko.cars.hoist.EngineHoistItem> ENGINE_HOIST = ITEMS.registerItem("engine_hoist", com.reiko.cars.hoist.EngineHoistItem::new,
            new Item.Properties().stacksTo(1));
    public static final DeferredItem<BlockItem> CAR_LIFT = ITEMS.registerSimpleBlockItem(ModBlocks.CAR_LIFT);
    /** For a garage with more than one car in it. */
    public static final DeferredItem<BlockItem> STORAGE_LIFT = ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_LIFT, new Item.Properties().stacksTo(16));
    public static final DeferredItem<BlockItem> KEY_RACK = ITEMS.registerSimpleBlockItem(ModBlocks.KEY_RACK);
    public static final DeferredItem<com.reiko.cars.logbook.LogbookItem> LOGBOOK = ITEMS.registerItem("logbook", com.reiko.cars.logbook.LogbookItem::new, new Item.Properties().stacksTo(1));
    /** For going off the road, and for getting back. */
    public static final DeferredItem<BlockItem> DEEP_MUD = ITEMS.registerSimpleBlockItem(ModBlocks.DEEP_MUD);
    public static final DeferredItem<BlockItem> TRACTION_BOARD = ITEMS.registerSimpleBlockItem(ModBlocks.TRACTION_BOARD, new Item.Properties().stacksTo(16));
    public static final DeferredItem<BlockItem> AIR_COMPRESSOR = ITEMS.registerSimpleBlockItem(ModBlocks.AIR_COMPRESSOR);
    public static final DeferredItem<com.reiko.cars.offroad.TireToolItem> TIRE_GAUGE = ITEMS.register("tire_gauge",
            () -> new com.reiko.cars.offroad.TireToolItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.reiko.cars.offroad.TireToolItem> FOOT_PUMP = ITEMS.register("foot_pump",
            () -> new com.reiko.cars.offroad.TireToolItem(new Item.Properties().stacksTo(1)));
    /** For the weather: chains for the tires, something to get the ice off with, and what goes in the radiator and the washers. */
    public static final DeferredItem<com.reiko.cars.climate.WeatherToolItem> TIRE_CHAINS = ITEMS.register("tire_chains",
            () -> new com.reiko.cars.climate.WeatherToolItem(new Item.Properties().durability(com.reiko.cars.climate.Chains.NEW)));
    public static final DeferredItem<com.reiko.cars.climate.WeatherToolItem> ICE_SCRAPER = ITEMS.register("ice_scraper",
            () -> new com.reiko.cars.climate.WeatherToolItem(new Item.Properties().durability(128)));
    public static final DeferredItem<com.reiko.cars.climate.WeatherToolItem> COOLANT = ITEMS.register("coolant",
            () -> new com.reiko.cars.climate.WeatherToolItem(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<com.reiko.cars.climate.WeatherToolItem> WASHER_FLUID = ITEMS.register("washer_fluid",
            () -> new com.reiko.cars.climate.WeatherToolItem(new Item.Properties().stacksTo(16)));
    /** Packs away an airbag that's gone off, ready to go again. */
    public static final DeferredItem<Item> AIRBAG_CHARGE = ITEMS.registerSimpleItem("airbag_charge", new Item.Properties().stacksTo(16));
    /** Four buckets of fuel or water for a long trip. */
    public static final DeferredItem<com.reiko.cars.expedition.JerryCanItem> JERRY_CAN = ITEMS.register("jerry_can",
            () -> new com.reiko.cars.expedition.JerryCanItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> DYNO = ITEMS.registerSimpleBlockItem(ModBlocks.DYNO);
    public static final DeferredItem<BlockItem> DYNO_ROLLERS = ITEMS.registerSimpleBlockItem(ModBlocks.DYNO_ROLLERS);
    public static final DeferredItem<BlockItem> ALIGNMENT_RACK = ITEMS.registerSimpleBlockItem(ModBlocks.ALIGNMENT_RACK);
    public static final DeferredItem<BlockItem> TURN_PLATE = ITEMS.registerSimpleBlockItem(ModBlocks.TURN_PLATE);
    /** Says how warm a tire's got, across it. */
    public static final DeferredItem<com.reiko.cars.setup.PyrometerItem> TIRE_PYROMETER = ITEMS.register("tire_pyrometer",
            () -> new com.reiko.cars.setup.PyrometerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> GEAR_CUTTER = ITEMS.registerSimpleBlockItem(ModBlocks.GEAR_CUTTER);
    public static final DeferredItem<BlockItem> TURBO_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.TURBO_BENCH);
    public static final DeferredItem<BlockItem> BLOWER_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.BLOWER_BENCH);
    public static final DeferredItem<BlockItem> NITROUS_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.NITROUS_BENCH);
    public static final DeferredItem<BlockItem> COOLING_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.COOLING_BENCH);
    public static final DeferredItem<BlockItem> FUEL_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.FUEL_BENCH);
    /** Every jet there is, for getting an engine to like its carburetors. */
    /** For clicking shocks and forks round where they are. */
    public static final DeferredItem<com.reiko.cars.springs.SpannerItem> SHOCK_SPANNER = ITEMS.register("shock_spanner", () -> new com.reiko.cars.springs.SpannerItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.reiko.cars.fuel.JetKitItem> JET_KIT = ITEMS.register("jet_kit", () -> new com.reiko.cars.fuel.JetKitItem(new Item.Properties().stacksTo(1)));
    /** What an engine computer's set from, and what saves wiring one up by hand. */
    public static final DeferredItem<com.reiko.cars.tune.LaptopItem> TUNING_LAPTOP = ITEMS.register("tuning_laptop",
            () -> new com.reiko.cars.tune.LaptopItem(false, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<com.reiko.cars.tune.LaptopItem> PLUG_IN_HARNESS = ITEMS.register("plug_in_harness",
            () -> new com.reiko.cars.tune.LaptopItem(true, new Item.Properties().stacksTo(16)));
    public static final DeferredItem<BlockItem> FRAME_TABLE = ITEMS.registerSimpleBlockItem(ModBlocks.FRAME_TABLE);
    public static final DeferredItem<BlockItem> SHEET_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.SHEET_BENCH);
    public static final DeferredItem<BlockItem> LATHE = ITEMS.registerSimpleBlockItem(ModBlocks.LATHE);
    public static final DeferredItem<BlockItem> MILLING_MACHINE = ITEMS.registerSimpleBlockItem(ModBlocks.MILLING_MACHINE);
    public static final DeferredItem<BlockItem> PAINT_BOOTH = ITEMS.registerSimpleBlockItem(ModBlocks.PAINT_BOOTH);
    public static final DeferredItem<BlockItem> BOOTH_FLOOR = ITEMS.registerSimpleBlockItem(ModBlocks.BOOTH_FLOOR);
    public static final DeferredItem<BlockItem> BOOTH_WALL = ITEMS.registerSimpleBlockItem(ModBlocks.BOOTH_WALL);
    public static final DeferredItem<BlockItem> BOOTH_LIGHT = ITEMS.registerSimpleBlockItem(ModBlocks.BOOTH_LIGHT);
    public static final DeferredItem<com.reiko.cars.paint.SprayGunItem> SPRAY_GUN = ITEMS.register("spray_gun",
            () -> new com.reiko.cars.paint.SprayGunItem(new Item.Properties().stacksTo(1)));
    /** What it takes to cut a custom car up and weld it back together, lower, longer or out of two. */
    public static final DeferredItem<com.reiko.cars.welding.GrinderItem> ANGLE_GRINDER = ITEMS.register("angle_grinder",
            () -> new com.reiko.cars.welding.GrinderItem(new Item.Properties().durability(512)));
    public static final DeferredItem<com.reiko.cars.welding.WelderItem> WELDER = ITEMS.register("welder",
            () -> new com.reiko.cars.welding.WelderItem(new Item.Properties().durability(768)));
    public static final DeferredItem<Item> WELDING_ROD = ITEMS.registerSimpleItem("welding_rod");
    public static final DeferredItem<net.minecraft.world.item.ArmorItem> WELDING_MASK = ITEMS.register("welding_mask",
            () -> new net.minecraft.world.item.ArmorItem(ModArmor.WELDING_MASK, net.minecraft.world.item.ArmorItem.Type.HELMET, new Item.Properties().durability(220)));
    public static final DeferredItem<com.reiko.cars.welding.BodySectionItem> BODY_SECTION = ITEMS.register("body_section",
            () -> new com.reiko.cars.welding.BodySectionItem(new Item.Properties().stacksTo(16)));
    /** What it takes to wire a custom car up: wire, for each thing joined, fuses, and something to strip the ends with. */
    public static final DeferredItem<Item> WIRE = ITEMS.registerSimpleItem("wire");
    public static final DeferredItem<Item> HEAVY_WIRE = ITEMS.registerSimpleItem("heavy_wire");
    public static final DeferredItem<Item> FUSE = ITEMS.registerSimpleItem("fuse");
    public static final DeferredItem<Item> WIRE_STRIPPERS = ITEMS.registerSimpleItem("wire_strippers", new Item.Properties().stacksTo(1));
    /** For getting into a car without its key. */
    public static final DeferredItem<Item> LOCK_PICKS = ITEMS.register("lock_picks", () -> new com.reiko.cars.security.LockPicksItem(new Item.Properties().durability(48)));
    /** Everything that makes a custom car a police car, a fire engine, an ambulance or a tow truck, in a case each. */
    public static final java.util.Map<com.reiko.cars.emergency.KitItem.Kit, DeferredItem<com.reiko.cars.emergency.KitItem>> DUTY_KITS = java.util.Arrays.stream(com.reiko.cars.emergency.KitItem.Kit.values())
            .collect(java.util.stream.Collectors.toMap(kit -> kit, kit -> ITEMS.register(kit.id(), () -> new com.reiko.cars.emergency.KitItem(kit, new Item.Properties().stacksTo(16))),
                    (a, b) -> a, () -> new java.util.EnumMap<>(com.reiko.cars.emergency.KitItem.Kit.class)));
    /** What it takes to get a dent out by hand: hammered, filled, sanded and painted. */
    public static final DeferredItem<com.reiko.cars.bodyshop.BodyToolItem> BODY_HAMMER = ITEMS.register("body_hammer",
            () -> new com.reiko.cars.bodyshop.BodyToolItem("body_hammer", com.reiko.cars.bodyshop.BodyShop.Does.HAMMER, new Item.Properties().durability(384)));
    public static final DeferredItem<com.reiko.cars.bodyshop.BodyToolItem> BODY_FILLER = ITEMS.register("body_filler",
            () -> new com.reiko.cars.bodyshop.BodyToolItem("body_filler", com.reiko.cars.bodyshop.BodyShop.Does.FILL, new Item.Properties().durability(128)));
    public static final DeferredItem<com.reiko.cars.bodyshop.BodyToolItem> SANDING_BLOCK = ITEMS.register("sanding_block",
            () -> new com.reiko.cars.bodyshop.BodyToolItem("sanding_block", com.reiko.cars.bodyshop.BodyShop.Does.SAND, new Item.Properties().durability(160)));
    public static final DeferredItem<com.reiko.cars.bodyshop.BodyToolItem> TOUCH_UP_PAINT = ITEMS.register("touch_up_paint",
            () -> new com.reiko.cars.bodyshop.BodyToolItem("touch_up_paint", com.reiko.cars.bodyshop.BodyShop.Does.PAINT, new Item.Properties().durability(24)));
    /** Cloth and resin for a part that's cracked, which is what one made of those does instead of denting. */
    public static final DeferredItem<com.reiko.cars.bodyshop.BodyToolItem> PATCH_KIT = ITEMS.register("patch_kit",
            () -> new com.reiko.cars.bodyshop.BodyToolItem("patch_kit", com.reiko.cars.bodyshop.BodyShop.Does.PATCH, new Item.Properties().durability(96)));
    /** What it takes to look after paint: clayed, polished, and waxed or coated, and wiped. */
    public static final DeferredItem<com.reiko.cars.care.CareToolItem> CLAY_BAR = ITEMS.register("clay_bar",
            () -> new com.reiko.cars.care.CareToolItem("clay_bar", com.reiko.cars.care.Detailing.Does.CLAY, new Item.Properties().durability(480)));
    public static final DeferredItem<com.reiko.cars.care.CareToolItem> CAR_POLISHER = ITEMS.register("car_polisher",
            () -> new com.reiko.cars.care.CareToolItem("car_polisher", com.reiko.cars.care.Detailing.Does.POLISH, new Item.Properties().durability(3200)));
    public static final DeferredItem<com.reiko.cars.care.CareToolItem> CAR_WAX = ITEMS.register("car_wax",
            () -> new com.reiko.cars.care.CareToolItem("car_wax", com.reiko.cars.care.Detailing.Does.WAX, new Item.Properties().durability(480)));
    public static final DeferredItem<com.reiko.cars.care.CareToolItem> CERAMIC_COATING = ITEMS.register("ceramic_coating",
            () -> new com.reiko.cars.care.CareToolItem("ceramic_coating", com.reiko.cars.care.Detailing.Does.COAT, new Item.Properties().durability(160)));
    public static final DeferredItem<com.reiko.cars.care.CareToolItem> MICROFIBER_CLOTH = ITEMS.register("microfiber_cloth",
            () -> new com.reiko.cars.care.CareToolItem("microfiber_cloth", com.reiko.cars.care.Detailing.Does.WIPE, new Item.Properties().durability(1600)));
    // What a custom car's serviced with by hand: see the service package.
    /** Reads what a car's computer has noticed, and tests one thing at a time. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> SCAN_TOOL = ITEMS.register("scan_tool",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.SCAN_TOOL, new Item.Properties().stacksTo(1)));
    /** Takes spark plugs out, and turns oil drain plugs. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> SOCKET_WRENCH = ITEMS.register("socket_wrench",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.SOCKET_WRENCH, new Item.Properties().durability(512)));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> SPARK_PLUG = ITEMS.register("spark_plug",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.PLUG, new Item.Properties()));
    /** Three times as long-lived. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> IRIDIUM_SPARK_PLUG = ITEMS.register("iridium_spark_plug",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.PLUG, new Item.Properties()));
    /** What a diesel has instead. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> GLOW_PLUG = ITEMS.register("glow_plug",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.GLOW_PLUG, new Item.Properties()));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> DRIVE_BELT = ITEMS.register("drive_belt",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.BELT, new Item.Properties().stacksTo(16)));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> OIL_FILTER = ITEMS.register("oil_filter",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.OIL_FILTER, new Item.Properties().stacksTo(16)));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> AIR_FILTER = ITEMS.register("air_filter",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.AIR_FILTER, new Item.Properties().stacksTo(16)));
    /** What goes round the pipe in a muffler that somebody's made, once what's in there has burnt out. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> MUFFLER_PACKING = ITEMS.register("muffler_packing",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.PACKING, new Item.Properties().stacksTo(16)));
    /** Goes under an engine to catch its old oil. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> DRAIN_PAN = ITEMS.register("drain_pan",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.PAN, new Item.Properties().stacksTo(16)));
    /** What's in one afterwards: it burns. */
    public static final DeferredItem<Item> USED_OIL = ITEMS.registerSimpleItem("used_oil");
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> IGNITION_COIL = ITEMS.register("ignition_coil",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.COIL, new Item.Properties()));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> VACUUM_HOSE = ITEMS.register("vacuum_hose",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.FAULT_PART, new Item.Properties()));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> FUEL_FILTER = ITEMS.register("fuel_filter",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.FAULT_PART, new Item.Properties()));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> OXYGEN_SENSOR = ITEMS.register("oxygen_sensor",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.FAULT_PART, new Item.Properties()));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> THERMOSTAT = ITEMS.register("thermostat",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.FAULT_PART, new Item.Properties()));
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> RELAY = ITEMS.register("relay",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.FAULT_PART, new Item.Properties()));
    public static final DeferredItem<BlockItem> TUNING_BENCH = ITEMS.registerSimpleBlockItem(ModBlocks.TUNING_BENCH);
    public static final DeferredItem<BlockItem> RACE_CONTROL = ITEMS.registerSimpleBlockItem(ModBlocks.RACE_CONTROL);
    public static final DeferredItem<BlockItem> RACE_FLAG = ITEMS.registerSimpleBlockItem(ModBlocks.RACE_FLAG);
    public static final DeferredItem<BlockItem> TRAFFIC_CONE = ITEMS.registerSimpleBlockItem(ModBlocks.TRAFFIC_CONE);
    /** A driver's license card, from passing the test at a DMV. */
    public static final DeferredItem<com.reiko.cars.license.DriversLicenseItem> DRIVERS_LICENSE = ITEMS.register("drivers_license",
            () -> new com.reiko.cars.license.DriversLicenseItem(new Item.Properties().stacksTo(1)));
    /** A police officer's Ticket Book: plate and license checks. */
    public static final DeferredItem<com.reiko.cars.license.TicketBookItem> TICKET_BOOK = ITEMS.register("ticket_book",
            () -> new com.reiko.cars.license.TicketBookItem(new Item.Properties().stacksTo(1)));
    /** Puts a car up for sale anywhere. A tool: it isn't used up. */
    public static final DeferredItem<ForSaleSignItem> FOR_SALE_SIGN = ITEMS.register("for_sale_sign",
            () -> new ForSaleSignItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<BlockItem> PARKING_METER = ITEMS.registerSimpleBlockItem(ModBlocks.PARKING_METER);
    public static final DeferredItem<BlockItem> TOLL_BOOTH = ITEMS.registerSimpleBlockItem(ModBlocks.TOLL_BOOTH);
    public static final DeferredItem<BlockItem> INSURANCE_OFFICE = ITEMS.registerSimpleBlockItem(ModBlocks.INSURANCE_OFFICE);
    public static final DeferredItem<BlockItem> TRASH_CAN = ITEMS.registerSimpleBlockItem(ModBlocks.TRASH_CAN);
    public static final DeferredItem<BlockItem> FIRE_HYDRANT = ITEMS.registerSimpleBlockItem(ModBlocks.FIRE_HYDRANT);
    public static final DeferredItem<com.reiko.cars.fire.FireHoseItem> FIRE_HOSE = ITEMS.register("fire_hose",
            () -> new com.reiko.cars.fire.FireHoseItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> TOLL_GATE = ITEMS.registerSimpleBlockItem(ModBlocks.TOLL_GATE);
    public static final DeferredItem<BlockItem> CAR_WASH = ITEMS.registerSimpleBlockItem(ModBlocks.CAR_WASH);
    public static final DeferredItem<BlockItem> WASH_BAY = ITEMS.registerSimpleBlockItem(ModBlocks.WASH_BAY);
    /** A Wash Bay's lance: the bay hands it out. */
    public static final DeferredItem<com.reiko.cars.wash.PressureWasherItem> PRESSURE_WASHER = ITEMS.register("pressure_washer",
            () -> new com.reiko.cars.wash.PressureWasherItem(new Item.Properties().stacksTo(1)));

    // Repair parts, fitted at a repair bench (see RepairJobs). Tires are the same ones cars are built with.
    /** An oil change. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> MOTOR_OIL = ITEMS.register("motor_oil",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.OIL, new Item.Properties().stacksTo(16)));
    /** A quarter of an engine rebuild. */
    public static final DeferredItem<Item> ENGINE_PARTS = ITEMS.registerSimpleItem("engine_parts");
    /** A set of brakes. */
    public static final DeferredItem<com.reiko.cars.service.ServiceItem> BRAKE_PADS = ITEMS.register("brake_pads",
            () -> new com.reiko.cars.service.ServiceItem(com.reiko.cars.service.ServiceItem.Kind.PADS, new Item.Properties().stacksTo(16)));
    /** A fifth of a body repair. */
    public static final DeferredItem<Item> BODY_PANEL = ITEMS.registerSimpleItem("body_panel");
    /** A new window for a car: the windshield, the back window or a side window, cracked or shattered. */
    public static final DeferredItem<Item> CAR_WINDOW = ITEMS.registerSimpleItem("car_window", new Item.Properties().stacksTo(16));
    /** A new lamp cluster: a headlight or a taillight, with its turn signal. */
    public static final DeferredItem<Item> CAR_LIGHT = ITEMS.registerSimpleItem("car_light", new Item.Properties().stacksTo(16));

    public static final DeferredItem<BlockItem> GARAGE_DOOR = ITEMS.registerSimpleBlockItem(ModBlocks.GARAGE_DOOR);
    public static final DeferredItem<BlockItem> ROLLER_SHUTTER = ITEMS.registerSimpleBlockItem(ModBlocks.ROLLER_SHUTTER);
    public static final DeferredItem<BlockItem> GARAGE_BUTTON = ITEMS.registerSimpleBlockItem(ModBlocks.GARAGE_BUTTON);
    /** Opens and shuts the garage doors it's linked to. */
    public static final DeferredItem<com.reiko.cars.garage.GarageRemoteItem> GARAGE_REMOTE = ITEMS.register("garage_remote",
            () -> new com.reiko.cars.garage.GarageRemoteItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BlockItem> ASPHALT = ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT);
    public static final DeferredItem<BlockItem> ASPHALT_SLAB = ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT_SLAB);
    public static final DeferredItem<BlockItem> ASPHALT_STAIRS = ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT_STAIRS);
    public static final DeferredItem<BlockItem> STREET_POLE = ITEMS.registerSimpleBlockItem(ModBlocks.STREET_POLE);
    public static final DeferredItem<BlockItem> TRAFFIC_LIGHT = ITEMS.registerSimpleBlockItem(ModBlocks.TRAFFIC_LIGHT);
    public static final DeferredItem<BlockItem> STOP_SIGN = ITEMS.registerSimpleBlockItem(ModBlocks.STOP_SIGN);
    public static final DeferredItem<BlockItem> BUS_STOP_SIGN = ITEMS.registerSimpleBlockItem(ModBlocks.BUS_STOP_SIGN);
    public static final DeferredItem<BlockItem> BUS_SHELTER = ITEMS.registerSimpleBlockItem(ModBlocks.BUS_SHELTER);
    public static final DeferredItem<BlockItem> HOP_STICK = ITEMS.register("hop_stick", () -> new BlockItem(ModBlocks.HOP_STICK.get(), new Item.Properties()) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
            tooltip.add(net.minecraft.network.chat.Component.translatable("block.reikocars.hop_stick.about").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });
    public static final DeferredItem<BlockItem> SPEED_SIGN = ITEMS.registerSimpleBlockItem(ModBlocks.SPEED_SIGN);
    public static final DeferredItem<BlockItem> STREET_LAMP = ITEMS.registerSimpleBlockItem(ModBlocks.STREET_LAMP);
    /** Paints lines, crosswalks and arrows on asphalt. */
    public static final DeferredItem<com.reiko.cars.road.RoadPaintItem> ROAD_PAINT = ITEMS.register("road_paint",
            () -> new com.reiko.cars.road.RoadPaintItem(new Item.Properties().durability(256)));

    // Ice cream, for the ice cream truck's freezer: a quick snack.
    private static final net.minecraft.world.food.FoodProperties ICE_CREAM_FOOD = new net.minecraft.world.food.FoodProperties.Builder()
            .nutrition(3).saturationModifier(0.3F).fast().alwaysEdible().build();
    public static final DeferredItem<Item> VANILLA_ICE_CREAM = ITEMS.registerSimpleItem("vanilla_ice_cream", new Item.Properties().food(ICE_CREAM_FOOD));
    public static final DeferredItem<Item> CHOCOLATE_ICE_CREAM = ITEMS.registerSimpleItem("chocolate_ice_cream", new Item.Properties().food(ICE_CREAM_FOOD));
    public static final DeferredItem<Item> STRAWBERRY_ICE_CREAM = ITEMS.registerSimpleItem("strawberry_ice_cream", new Item.Properties().food(ICE_CREAM_FOOD));
    // And what food trucks sell.
    public static final DeferredItem<Item> BURGER = food("burger", com.reiko.cars.home.Foods.BURGER);
    public static final DeferredItem<Item> HOT_DOG = food("hot_dog", com.reiko.cars.home.Foods.HOT_DOG);
    public static final DeferredItem<Item> TACO = food("taco", com.reiko.cars.home.Foods.TACO);
    public static final DeferredItem<Item> PIZZA_SLICE = food("pizza_slice", com.reiko.cars.home.Foods.PIZZA_SLICE);
    public static final DeferredItem<Item> FRIES = food("fries", com.reiko.cars.home.Foods.FRIES);
    public static final DeferredItem<Item> FISH_AND_CHIPS = food("fish_and_chips", com.reiko.cars.home.Foods.FISH_AND_CHIPS);
    public static final DeferredItem<Item> DONUT = food("donut", com.reiko.cars.home.Foods.DONUT);
    public static final DeferredItem<Item> COFFEE = ITEMS.register("coffee", () -> new Item(new Item.Properties().food(com.reiko.cars.home.Foods.COFFEE)) {
        @Override
        public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack stack) {
            return net.minecraft.world.item.UseAnim.DRINK;
        }
    });

    private static DeferredItem<Item> food(String id, net.minecraft.world.food.FoodProperties food) {
        return ITEMS.registerSimpleItem(id, new Item.Properties().food(food));
    }

    private ModItems() {
    }

    public static CarItem car(CarType type) {
        return CARS.get(type).get();
    }

    public static TrailerItem trailer(TrailerType type) {
        return TRAILERS.get(type).get();
    }

    /** {@code type}'s body: the box, the tank or the car deck, like {@code box_trailer_body}. */
    public static TrailerPartItem trailerBody(TrailerType type) {
        return TRAILER_BODIES.get(type).get();
    }

    /** {@code type}'s chassis, body or interior, like {@code sedan_chassis}. */
    public static com.reiko.cars.tuning.TuningKitItem kit(com.reiko.cars.tuning.TuningKit kit) {
        return KITS.get(kit).get();
    }

    /** A custom car's {@code part}, like {@code engine_v8}. */
    public static com.reiko.cars.custom.CustomPartItem customPart(com.reiko.cars.custom.CustomPart part) {
        return CUSTOM_PARTS.get(part.plain()).get();
    }

    public static CarPartItem part(CarType type, CarPart part) {
        return PARTS.get(type).get(part).get();
    }
}
