package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.mail.MailboxBlock;
import com.reiko.cars.pump.GasPumpBlock;
import com.reiko.cars.repair.RepairBenchBlock;
import com.reiko.cars.sale.DealershipBlock;
import com.reiko.cars.parking.ParkingMeterBlock;
import com.reiko.cars.toll.TollBoothBlock;
import com.reiko.cars.toll.TollGateBlock;
import com.reiko.cars.workbench.CarWorkbenchBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ReikoCars.MODID);

    /** Two blocks tall. Blast-proof like the economy mod's shops, so nobody can blow up someone else's fuel. */
    public static final DeferredBlock<GasPumpBlock> GAS_PUMP = BLOCKS.register("gas_pump",
            () -> new GasPumpBlock(FuelType.GASOLINE, pump(MapColor.COLOR_RED)));
    /** The same pump, selling diesel. */
    public static final DeferredBlock<GasPumpBlock> DIESEL_PUMP = BLOCKS.register("diesel_pump",
            () -> new GasPumpBlock(FuelType.DIESEL, pump(MapColor.COLOR_GREEN)));

    /** Sells electric cars their charge: power from BuildCraft engines and pipes, sold like fuel. Two blocks tall. */
    public static final DeferredBlock<com.reiko.cars.charge.ChargingStationBlock> CHARGING_STATION = BLOCKS.register("charging_station",
            () -> new com.reiko.cars.charge.ChargingStationBlock(pump(MapColor.COLOR_LIGHT_BLUE)));

    /** The one for a garage wall, which charges a car slowly for as long as it's plugged in; and a big one that's four times as quick. */
    public static final DeferredBlock<com.reiko.cars.electric.HomeChargerBlock> HOME_CHARGER = BLOCKS.register("home_charger",
            () -> new com.reiko.cars.electric.HomeChargerBlock(false, onWall(MapColor.SNOW)));
    public static final DeferredBlock<com.reiko.cars.electric.HomeChargerBlock> FAST_CHARGER = BLOCKS.register("fast_charger",
            () -> new com.reiko.cars.electric.HomeChargerBlock(true, onWall(MapColor.COLOR_BLACK)));

    private static BlockBehaviour.Properties onWall(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(2.5F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion()
                .pushReaction(PushReaction.DESTROY)
                .lightLevel(state -> 4);
    }

    private static BlockBehaviour.Properties pump(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(3.5F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK)
                .lightLevel(state -> 5);
    }

    /** Where cars are put together from their parts. */
    public static final DeferredBlock<CarWorkbenchBlock> CAR_WORKBENCH = BLOCKS.register("car_workbench", () -> new CarWorkbenchBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion())); // a bench on legs, open underneath: don't hide the faces behind it
    /** Where the parts of a custom car are made. */
    public static final DeferredBlock<com.reiko.cars.custom.PartsBenchBlock> PARTS_BENCH = BLOCKS.register("parts_bench",
            () -> new com.reiko.cars.custom.PartsBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** Where upholstery's sewn for a custom car. */
    public static final DeferredBlock<com.reiko.cars.interior.SewingMachineBlock> SEWING_MACHINE = BLOCKS.register("sewing_machine",
            () -> new com.reiko.cars.interior.SewingMachineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 4.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    /** Where sheet metal's worked into panels for a custom car. */
    public static final DeferredBlock<com.reiko.cars.sheet.SheetBenchBlock> SHEET_BENCH = BLOCKS.register("sheet_metal_bench",
            () -> new com.reiko.cars.sheet.SheetBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** Where frames of somebody's own are drawn up, and their tubes cut. */
    public static final DeferredBlock<com.reiko.cars.chassis.FrameTableBlock> FRAME_TABLE = BLOCKS.register("frame_table",
            () -> new com.reiko.cars.chassis.FrameTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** Where parts are buffed, plated and engraved. */
    public static final DeferredBlock<com.reiko.cars.plating.PlatingShopBlock> BUFFING_WHEEL = plating("buffing_wheel", com.reiko.cars.plating.PlatingShop.WHEEL, MapColor.METAL);
    public static final DeferredBlock<com.reiko.cars.plating.PlatingShopBlock> PLATING_TANK = plating("plating_tank", com.reiko.cars.plating.PlatingShop.TANK, MapColor.COLOR_CYAN);
    public static final DeferredBlock<com.reiko.cars.plating.PlatingShopBlock> ENGRAVERS_BENCH = plating("engravers_bench", com.reiko.cars.plating.PlatingShop.BENCH, MapColor.WOOD);

    private static DeferredBlock<com.reiko.cars.plating.PlatingShopBlock> plating(String id, com.reiko.cars.plating.PlatingShop shop, MapColor color) {
        return BLOCKS.register(id, () -> new com.reiko.cars.plating.PlatingShopBlock(shop, wheelTool(color)));
    }

    /** Where molds are taken off body parts and cloth and resin laid up in them, and where that's baked. */
    public static final DeferredBlock<com.reiko.cars.composite.CompositeShopBlock> LAYUP_TABLE = BLOCKS.register("layup_table",
            () -> new com.reiko.cars.composite.CompositeShopBlock(com.reiko.cars.composite.CompositeShop.TABLE, wheelTool(MapColor.WOOD)));
    public static final DeferredBlock<com.reiko.cars.composite.CompositeShopBlock> AUTOCLAVE = BLOCKS.register("autoclave",
            () -> new com.reiko.cars.composite.CompositeShopBlock(com.reiko.cars.composite.CompositeShop.AUTOCLAVE, wheelTool(MapColor.METAL)
                    .lightLevel(state -> state.getValue(com.reiko.cars.composite.CompositeShopBlock.LIT) ? 9 : 0)));

    /** Where lights are drawn up and sealed, and where glass is cut for windows. */
    public static final DeferredBlock<com.reiko.cars.glass.GlassShopBlock> LAMP_BENCH = BLOCKS.register("lamp_bench",
            () -> new com.reiko.cars.glass.GlassShopBlock(com.reiko.cars.glass.GlassShop.LAMPS, wheelTool(MapColor.COLOR_GRAY)
                    .lightLevel(state -> state.getValue(com.reiko.cars.glass.GlassShopBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<com.reiko.cars.glass.GlassShopBlock> GLASS_BENCH = BLOCKS.register("glass_bench",
            () -> new com.reiko.cars.glass.GlassShopBlock(com.reiko.cars.glass.GlassShop.GLASS, wheelTool(MapColor.COLOR_LIGHT_BLUE)));

    /** Where brakes are drawn up, turned, drilled and bored. */
    public static final DeferredBlock<com.reiko.cars.brakes.BrakeBenchBlock> BRAKE_BENCH = BLOCKS.register("brake_bench",
            () -> new com.reiko.cars.brakes.BrakeBenchBlock(wheelTool(MapColor.COLOR_RED).lightLevel(state -> state.getValue(com.reiko.cars.brakes.BrakeBenchBlock.LIT) ? 11 : 0)));

    /** Where keys are cut, and their fobs drawn up. */
    public static final DeferredBlock<com.reiko.cars.key.KeyBenchBlock> KEY_BENCH = BLOCKS.register("key_bench",
            () -> new com.reiko.cars.key.KeyBenchBlock(wheelTool(MapColor.COLOR_CYAN).lightLevel(state -> state.getValue(com.reiko.cars.key.KeyBenchBlock.LIT) ? 9 : 0)));

    /** Where dashboards are drawn up, cut out and wired. */
    public static final DeferredBlock<com.reiko.cars.dashboard.DashBenchBlock> DASH_BENCH = BLOCKS.register("dash_bench",
            () -> new com.reiko.cars.dashboard.DashBenchBlock(wheelTool(MapColor.COLOR_BROWN).lightLevel(state -> state.getValue(com.reiko.cars.dashboard.DashBenchBlock.LIT) ? 10 : 0)));

    /** Where grilles, bumpers and spoilers are drawn up, cut out and riveted. */
    public static final DeferredBlock<com.reiko.cars.bodykit.KitBenchBlock> BODY_KIT_BENCH = BLOCKS.register("body_kit_bench",
            () -> new com.reiko.cars.bodykit.KitBenchBlock(wheelTool(MapColor.COLOR_ORANGE).lightLevel(state -> state.getValue(com.reiko.cars.bodykit.KitBenchBlock.LIT) ? 11 : 0)));

    /** Where exhaust headers are drawn up, bent and welded. */
    public static final DeferredBlock<com.reiko.cars.headers.HeaderBenchBlock> HEADER_BENCH = BLOCKS.register("header_bench",
            () -> new com.reiko.cars.headers.HeaderBenchBlock(wheelTool(MapColor.COLOR_CYAN).lightLevel(state -> state.getValue(com.reiko.cars.headers.HeaderBenchBlock.LIT) ? 12 : 0)));
    /** Where mufflers are drawn up, punched, packed and rolled shut. */
    public static final DeferredBlock<com.reiko.cars.mufflers.MufflerBenchBlock> MUFFLER_BENCH = BLOCKS.register("muffler_bench",
            () -> new com.reiko.cars.mufflers.MufflerBenchBlock(wheelTool(MapColor.COLOR_RED).lightLevel(state -> state.getValue(com.reiko.cars.mufflers.MufflerBenchBlock.LIT) ? 12 : 0)));
    /** Where gas tanks and handlebars for motorcycles are drawn up and made. */
    public static final DeferredBlock<com.reiko.cars.bikeparts.BikeBenchBlock> MOTORCYCLE_BENCH = BLOCKS.register("motorcycle_bench",
            () -> new com.reiko.cars.bikeparts.BikeBenchBlock(wheelTool(MapColor.COLOR_ORANGE).lightLevel(state -> state.getValue(com.reiko.cars.bikeparts.BikeBenchBlock.LIT) ? 12 : 0)));

    /** Where steering wheels and shift knobs are drawn up, carved, wrapped and stitched. */
    public static final DeferredBlock<com.reiko.cars.grips.CarvingBenchBlock> CARVING_BENCH = BLOCKS.register("carving_bench",
            () -> new com.reiko.cars.grips.CarvingBenchBlock(wheelTool(MapColor.COLOR_ORANGE).lightLevel(state -> state.getValue(com.reiko.cars.grips.CarvingBenchBlock.LIT) ? 9 : 0)));

    /** Where springs are drawn up, wound and hardened, and shocks and forks filled and bled. */
    public static final DeferredBlock<com.reiko.cars.springs.SpringBenchBlock> SPRING_BENCH = BLOCKS.register("spring_bench",
            () -> new com.reiko.cars.springs.SpringBenchBlock(wheelTool(MapColor.COLOR_RED).lightLevel(state -> state.getValue(com.reiko.cars.springs.SpringBenchBlock.LIT) ? 11 : 0)));

    /** Where seats are drawn up, welded, carved and covered. */
    public static final DeferredBlock<com.reiko.cars.seats.SeatBenchBlock> SEAT_BENCH = BLOCKS.register("seat_bench",
            () -> new com.reiko.cars.seats.SeatBenchBlock(wheelTool(MapColor.COLOR_BROWN).lightLevel(state -> state.getValue(com.reiko.cars.seats.SeatBenchBlock.LIT) ? 11 : 0)));

    /** Where roll cages are drawn up, bent, notched and welded. */
    public static final DeferredBlock<com.reiko.cars.cage.CageBenchBlock> CAGE_BENCH = BLOCKS.register("cage_bench",
            () -> new com.reiko.cars.cage.CageBenchBlock(wheelTool(MapColor.COLOR_ORANGE).lightLevel(state -> state.getValue(com.reiko.cars.cage.CageBenchBlock.LIT) ? 11 : 0)));

    /** Where speaker boxes are drawn up, sawn out, glued, screwed and tuned. */
    public static final DeferredBlock<com.reiko.cars.speaker.SpeakerBenchBlock> SPEAKER_BENCH = BLOCKS.register("speaker_bench",
            () -> new com.reiko.cars.speaker.SpeakerBenchBlock(wheelTool(MapColor.COLOR_BLACK).lightLevel(state -> state.getValue(com.reiko.cars.speaker.SpeakerBenchBlock.LIT) ? 9 : 0)));

    /** Where engine blocks are drawn up, poured and bored. */
    public static final DeferredBlock<com.reiko.cars.casting.EngineFoundryBlock> ENGINE_FOUNDRY = BLOCKS.register("engine_foundry",
            () -> new com.reiko.cars.casting.EngineFoundryBlock(wheelTool(MapColor.COLOR_ORANGE).lightLevel(state -> state.getValue(com.reiko.cars.casting.EngineFoundryBlock.LIT) ? 14 : 0)));

    /** Where an electric motor's coils are wound and its magnets set; and where battery cells are made. */
    public static final DeferredBlock<com.reiko.cars.electric.hand.HandBenchBlock> WINDING_BENCH = handBench(com.reiko.cars.electric.hand.HandBench.WINDING, MapColor.COLOR_ORANGE);
    public static final DeferredBlock<com.reiko.cars.electric.hand.HandBenchBlock> CELL_BENCH = handBench(com.reiko.cars.electric.hand.HandBench.CELL, MapColor.COLOR_CYAN);

    private static DeferredBlock<com.reiko.cars.electric.hand.HandBenchBlock> handBench(com.reiko.cars.electric.hand.HandBench bench, MapColor color) {
        return BLOCKS.register(bench.id, () -> new com.reiko.cars.electric.hand.HandBenchBlock(bench, wheelTool(color).lightLevel(state -> state.getValue(com.reiko.cars.electric.hand.HandBenchBlock.LIT) ? 11 : 0)));
    }

    /** Where rims of somebody's own are cast, and tires pressed; where the two are put together; and where that's balanced. */
    public static final DeferredBlock<com.reiko.cars.wheels.WheelShopBlock> WHEEL_FOUNDRY = BLOCKS.register("wheel_foundry",
            () -> new com.reiko.cars.wheels.WheelShopBlock(com.reiko.cars.wheels.WheelShop.FOUNDRY, wheelTool(MapColor.COLOR_ORANGE)
                    .lightLevel(state -> state.getValue(com.reiko.cars.wheels.WheelShopBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<com.reiko.cars.wheels.WheelShopBlock> TIRE_PRESS = BLOCKS.register("tire_press",
            () -> new com.reiko.cars.wheels.WheelShopBlock(com.reiko.cars.wheels.WheelShop.PRESS, wheelTool(MapColor.COLOR_BLUE)));
    public static final DeferredBlock<com.reiko.cars.wheels.WheelStandBlock> TIRE_MACHINE = BLOCKS.register("tire_machine",
            () -> new com.reiko.cars.wheels.WheelStandBlock(false, wheelTool(MapColor.COLOR_RED)));
    public static final DeferredBlock<com.reiko.cars.wheels.WheelStandBlock> WHEEL_BALANCER = BLOCKS.register("wheel_balancer",
            () -> new com.reiko.cars.wheels.WheelStandBlock(true, wheelTool(MapColor.COLOR_LIGHT_GRAY)));

    private static BlockBehaviour.Properties wheelTool(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(3.0F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK);
    }

    /** Holds an engine to build it, or take it apart. */
    public static final DeferredBlock<com.reiko.cars.custom.EngineStandBlock> ENGINE_STAND = BLOCKS.register("engine_stand",
            () -> new com.reiko.cars.custom.EngineStandBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** Two posts that raise a car between them, to work underneath it. */
    public static final DeferredBlock<com.reiko.cars.lift.CarLiftBlock> CAR_LIFT = BLOCKS.register("car_lift",
            () -> new com.reiko.cars.lift.CarLiftBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** Four posts with decks between them, for parking cars one over the other. */
    public static final DeferredBlock<com.reiko.cars.lift.StorageLiftBlock> STORAGE_LIFT = BLOCKS.register("storage_lift",
            () -> new com.reiko.cars.lift.StorageLiftBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** Hooks for a garage's keys. */
    public static final DeferredBlock<com.reiko.cars.keyrack.KeyRackBlock> KEY_RACK = BLOCKS.register("key_rack",
            () -> new com.reiko.cars.keyrack.KeyRackBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 1200.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** Off the road: mud a car goes down into, a board for getting it out again, and what pumps its tires back up afterwards. */
    public static final DeferredBlock<com.reiko.cars.offroad.DeepMudBlock> DEEP_MUD = BLOCKS.register("deep_mud",
            () -> new com.reiko.cars.offroad.DeepMudBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_BROWN)
                    .strength(0.6F)
                    .sound(SoundType.MUD)
                    .isValidSpawn((state, level, pos, type) -> true)
                    .isRedstoneConductor((state, level, pos) -> true)
                    .isViewBlocking((state, level, pos) -> true)
                    .isSuffocating((state, level, pos) -> true)));
    public static final DeferredBlock<com.reiko.cars.offroad.TractionBoardBlock> TRACTION_BOARD = BLOCKS.register("traction_board",
            () -> new com.reiko.cars.offroad.TractionBoardBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(0.3F)
                    .noCollission()
                    .noOcclusion()
                    .sound(SoundType.SCAFFOLDING)
                    .pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<com.reiko.cars.offroad.AirCompressorBlock> AIR_COMPRESSOR = BLOCKS.register("air_compressor",
            () -> new com.reiko.cars.offroad.AirCompressorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** A dyno's console, two blocks tall, and the rollers a car's driven wheels stand on. */
    public static final DeferredBlock<com.reiko.cars.dyno.DynoBlock> DYNO = BLOCKS.register("dyno",
            () -> new com.reiko.cars.dyno.DynoBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> 4)));
    public static final DeferredBlock<com.reiko.cars.dyno.DynoRollersBlock> DYNO_ROLLERS = BLOCKS.register("dyno_rollers",
            () -> new com.reiko.cars.dyno.DynoRollersBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** Where a car's wheels are lined up: a console two blocks tall, and a plate that turns for each front wheel to stand on. See the setup package. */
    public static final DeferredBlock<com.reiko.cars.setup.AlignmentRackBlock> ALIGNMENT_RACK = BLOCKS.register("alignment_rack",
            () -> new com.reiko.cars.setup.AlignmentRackBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> 4)));
    public static final DeferredBlock<com.reiko.cars.setup.TurnPlateBlock> TURN_PLATE = BLOCKS.register("turn_plate",
            () -> new com.reiko.cars.setup.TurnPlateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** Cuts a pair of gears, or a ring and pinion, to as many teeth as somebody wants. */
    public static final DeferredBlock<com.reiko.cars.gears.GearCutterBlock> GEAR_CUTTER = BLOCKS.register("gear_cutter",
            () -> new com.reiko.cars.gears.GearCutterBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** Rolls bottles for nitrous and pumps them up to see if they hold; and makes jets and lines for it. */
    public static final DeferredBlock<com.reiko.cars.nitrous.NitrousBenchBlock> NITROUS_BENCH = BLOCKS.register("nitrous_bench",
            () -> new com.reiko.cars.nitrous.NitrousBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** Makes what goes in a fuel system to the size somebody wants, matches injectors, and dunks tanks to see if they leak. */
    public static final DeferredBlock<com.reiko.cars.fuel.FuelBenchBlock> FUEL_BENCH = BLOCKS.register("fuel_bench",
            () -> new com.reiko.cars.fuel.FuelBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** Makes radiators, fans, hoses and oil coolers to the size somebody wants; and what a radiator's soldered up on. */
    public static final DeferredBlock<com.reiko.cars.cooling.CoolingBenchBlock> COOLING_BENCH = BLOCKS.register("cooling_bench",
            () -> new com.reiko.cars.cooling.CoolingBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** Makes a turbo's wheels, the pipes from it and what cools the air on the way to the size somebody wants. */
    public static final DeferredBlock<com.reiko.cars.turbo.TurboBenchBlock> TURBO_BENCH = BLOCKS.register("turbo_bench",
            () -> new com.reiko.cars.turbo.TurboBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** Cuts a supercharger's rotors, and fits them to each other; and turns its pulleys to the size somebody wants. */
    public static final DeferredBlock<com.reiko.cars.blower.BlowerBenchBlock> BLOWER_BENCH = BLOCKS.register("blower_bench",
            () -> new com.reiko.cars.blower.BlowerBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    /** A machine shop's two machines, for making parts by hand: one two blocks wide, the other two tall. */
    public static final DeferredBlock<com.reiko.cars.machining.MachineBlock> LATHE = BLOCKS.register("lathe",
            () -> machine(com.reiko.cars.machining.Machine.LATHE));
    public static final DeferredBlock<com.reiko.cars.machining.MachineBlock> MILLING_MACHINE = BLOCKS.register("milling_machine",
            () -> machine(com.reiko.cars.machining.Machine.MILL));

    /** A Paint Booth's console, two blocks tall, and what the booth round it is built from: only the floor's a must. */
    public static final DeferredBlock<com.reiko.cars.paint.PaintBoothBlock> PAINT_BOOTH = BLOCKS.register("paint_booth",
            () -> new com.reiko.cars.paint.PaintBoothBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> 4)));
    public static final DeferredBlock<com.reiko.cars.paint.BoothFloorBlock> BOOTH_FLOOR = BLOCKS.register("booth_floor",
            () -> new com.reiko.cars.paint.BoothFloorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    public static final DeferredBlock<Block> BOOTH_WALL = BLOCKS.registerSimpleBlock("booth_wall", BlockBehaviour.Properties.of()
            .mapColor(MapColor.SNOW)
            .strength(2.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL));
    public static final DeferredBlock<com.reiko.cars.paint.BoothLightBlock> BOOTH_LIGHT = BLOCKS.register("booth_light",
            () -> new com.reiko.cars.paint.BoothLightBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 15)));

    /** Where cars are serviced and repaired: by their drivers with their own parts, or by the bench's owner for money. */
    public static final DeferredBlock<RepairBenchBlock> REPAIR_BENCH = BLOCKS.register("repair_bench", () -> new RepairBenchBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    /** Where mail is sent from and comes to. Blast-proof, so nobody can blow up someone else's mail. */
    public static final DeferredBlock<MailboxBlock> MAILBOX = BLOCKS.register("mailbox", () -> new MailboxBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));

    /** A car dealership's sales desk. Blast-proof, like the shops. */
    public static final DeferredBlock<com.reiko.cars.impound.ImpoundOfficeBlock> IMPOUND_OFFICE = BLOCKS.register("impound_office",
            () -> new com.reiko.cars.impound.ImpoundOfficeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** A tuning shop's bench. Blast-proof, like the Repair Bench. */
    public static final DeferredBlock<com.reiko.cars.tuning.TuningBenchBlock> TUNING_BENCH = BLOCKS.register("tuning_bench",
            () -> new com.reiko.cars.tuning.TuningBenchBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** A race track's Race Control. Blast-proof, like the shops. */
    public static final DeferredBlock<com.reiko.cars.racing.RaceControlBlock> RACE_CONTROL = BLOCKS.register("race_control",
            () -> new com.reiko.cars.racing.RaceControlBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** A race flag, which cars go through; numbered, a mark on a race track. */
    public static final DeferredBlock<com.reiko.cars.racing.RaceFlagBlock> RACE_FLAG = BLOCKS.register("race_flag",
            () -> new com.reiko.cars.racing.RaceFlagBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.5F, 6.0F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    /** A DMV's counter: driving tests, license cards and custom plates. Blast-proof, like the shops. */
    public static final DeferredBlock<com.reiko.cars.dmv.DmvOfficeBlock> DMV_OFFICE = BLOCKS.register("dmv_office",
            () -> new com.reiko.cars.dmv.DmvOfficeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** A traffic cone, which cars go through; numbered, a mark on a DMV's test route. */
    public static final DeferredBlock<com.reiko.cars.road.TrafficConeBlock> TRAFFIC_CONE = BLOCKS.register("traffic_cone",
            () -> new com.reiko.cars.road.TrafficConeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(0.5F, 6.0F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<com.reiko.cars.rental.RentalDeskBlock> RENTAL_DESK = BLOCKS.register("rental_desk",
            () -> new com.reiko.cars.rental.RentalDeskBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<DealershipBlock> DEALERSHIP = BLOCKS.register("dealership", () -> new DealershipBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));

    /** A parking meter on a post. Blast-proof, like the shops. */
    public static final DeferredBlock<ParkingMeterBlock> PARKING_METER = BLOCKS.register("parking_meter", () -> new ParkingMeterBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.5F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));

    /** A toll booth: the toll for its owner's gates nearby. */
    public static final DeferredBlock<com.reiko.cars.insurance.InsuranceOfficeBlock> INSURANCE_OFFICE = BLOCKS.register("insurance_office",
            () -> new com.reiko.cars.insurance.InsuranceOfficeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<com.reiko.cars.garbage.TrashCanBlock> TRASH_CAN = BLOCKS.register("trash_can",
            () -> new com.reiko.cars.garbage.TrashCanBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));
    public static final DeferredBlock<TollBoothBlock> TOLL_BOOTH = BLOCKS.register("toll_booth", () -> new TollBoothBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));

    /** A toll gate: a post and a barrier arm across three blocks of road. */
    public static final DeferredBlock<TollGateBlock> TOLL_GATE = BLOCKS.register("toll_gate", () -> new TollGateBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.5F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .dynamicShape()
                    .pushReaction(PushReaction.BLOCK)));

    /** The drive-through Car Wash: an arch of posts and a beam over four blocks of road. */
    public static final DeferredBlock<com.reiko.cars.wash.CarWashBlock> CAR_WASH = BLOCKS.register("car_wash", () -> new com.reiko.cars.wash.CarWashBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));
    /** A self-service Wash Bay: a coin-op pressure washer. */
    public static final DeferredBlock<com.reiko.cars.wash.WashBayBlock> WASH_BAY = BLOCKS.register("wash_bay", () -> new com.reiko.cars.wash.WashBayBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));

    // ---- roads ----

    private static BlockBehaviour.Properties asphalt() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F)
                .sound(SoundType.STONE);
    }

    public static final DeferredBlock<com.reiko.cars.road.AsphaltBlock> ASPHALT = BLOCKS.register("asphalt",
            () -> new com.reiko.cars.road.AsphaltBlock(asphalt()));
    public static final DeferredBlock<com.reiko.cars.road.AsphaltSlabBlock> ASPHALT_SLAB = BLOCKS.register("asphalt_slab",
            () -> new com.reiko.cars.road.AsphaltSlabBlock(asphalt()));
    public static final DeferredBlock<net.minecraft.world.level.block.StairBlock> ASPHALT_STAIRS = BLOCKS.register("asphalt_stairs",
            () -> new net.minecraft.world.level.block.StairBlock(ASPHALT.get().defaultBlockState(), asphalt()));

    private static BlockBehaviour.Properties streetMetal() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0F, 6.0F)
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    public static final DeferredBlock<com.reiko.cars.road.StreetPoleBlock> STREET_POLE = BLOCKS.register("street_pole",
            () -> new com.reiko.cars.road.StreetPoleBlock(streetMetal()));
    public static final DeferredBlock<com.reiko.cars.road.StopSignBlock> STOP_SIGN = BLOCKS.register("stop_sign",
            () -> new com.reiko.cars.road.StopSignBlock(streetMetal()));
    /** A BUS STOP sign on a pole. */
    public static final DeferredBlock<com.reiko.cars.bus.BusStopSignBlock> BUS_STOP_SIGN = BLOCKS.register("bus_stop_sign",
            () -> new com.reiko.cars.bus.BusStopSignBlock(streetMetal().pushReaction(PushReaction.BLOCK)));
    /** A bus shelter: glass, a roof and a bench, three blocks wide and two high. */
    public static final DeferredBlock<com.reiko.cars.bus.BusShelterBlock> BUS_SHELTER = BLOCKS.register("bus_shelter",
            () -> new com.reiko.cars.bus.BusShelterBlock(streetMetal().strength(2.5F, 1200.0F).pushReaction(PushReaction.BLOCK)));
    /** The light a car's headlights cast in the dark: invisible, moved along by the car, gone when it goes. */
    public static final DeferredBlock<com.reiko.cars.car.HeadlightGlowBlock> HEADLIGHT_GLOW = BLOCKS.register("headlight_glow",
            () -> new com.reiko.cars.car.HeadlightGlowBlock(BlockBehaviour.Properties.of()
                    .replaceable()
                    .strength(-1.0F, 3600000.8F)
                    .noLootTable()
                    .noOcclusion()
                    .noCollission()
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(com.reiko.cars.car.HeadlightGlowBlock.LEVEL))));

    /** Where a fire truck's raised ladder stands: invisible and climbable, put there and taken away by the truck. */
    public static final DeferredBlock<com.reiko.cars.fire.FireLadderBlock> FIRE_LADDER = BLOCKS.register("fire_ladder",
            () -> new com.reiko.cars.fire.FireLadderBlock(BlockBehaviour.Properties.of()
                    .replaceable()
                    .strength(-1.0F, 3600000.8F)
                    .noLootTable()
                    .noOcclusion()
                    .noCollission()
                    .pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<com.reiko.cars.fire.FireHydrantBlock> FIRE_HYDRANT = BLOCKS.register("fire_hydrant",
            () -> new com.reiko.cars.fire.FireHydrantBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    public static final DeferredBlock<com.reiko.cars.road.StreetLampBlock> STREET_LAMP = BLOCKS.register("street_lamp",
            () -> new com.reiko.cars.road.StreetLampBlock(streetMetal()
                    .lightLevel(state -> state.getValue(com.reiko.cars.road.StreetLampBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<com.reiko.cars.traffic.TrafficLightBlock> TRAFFIC_LIGHT = BLOCKS.register("traffic_light",
            () -> new com.reiko.cars.traffic.TrafficLightBlock(streetMetal().strength(2.5F, 1200.0F).lightLevel(state -> 6)
                    .pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<com.reiko.cars.traffic.SpeedSignBlock> SPEED_SIGN = BLOCKS.register("speed_sign",
            () -> new com.reiko.cars.traffic.SpeedSignBlock(streetMetal().strength(2.5F, 1200.0F).pushReaction(PushReaction.BLOCK)));
    /** Stood beside a car on hydraulics to see how high it hops. */
    public static final DeferredBlock<com.reiko.cars.hop.HopStickBlock> HOP_STICK = BLOCKS.register("hop_stick",
            () -> new com.reiko.cars.hop.HopStickBlock(streetMetal().pushReaction(PushReaction.BLOCK)));

    // ---- garages ----

    private static BlockBehaviour.Properties garageDoor(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(3.0F, 6.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .dynamicShape()
                .isViewBlocking((state, level, pos) -> false)
                .pushReaction(PushReaction.BLOCK);
    }

    /** A house's sectional garage door panel: touching panels join into one door, which rolls up into the ceiling. */
    public static final DeferredBlock<com.reiko.cars.garage.GarageDoorBlock> GARAGE_DOOR = BLOCKS.register("garage_door",
            () -> new com.reiko.cars.garage.GarageDoorBlock(com.reiko.cars.garage.GarageDoorBlock.Style.SECTIONAL, garageDoor(MapColor.SNOW)));
    /** A metal roller shutter panel: touching panels join into one shutter, which coils up at the top. */
    public static final DeferredBlock<com.reiko.cars.garage.GarageDoorBlock> ROLLER_SHUTTER = BLOCKS.register("roller_shutter",
            () -> new com.reiko.cars.garage.GarageDoorBlock(com.reiko.cars.garage.GarageDoorBlock.Style.SHUTTER, garageDoor(MapColor.METAL)));
    /** A wall button for the garage door nearby. */
    public static final DeferredBlock<com.reiko.cars.garage.GarageButtonBlock> GARAGE_BUTTON = BLOCKS.register("garage_button",
            () -> new com.reiko.cars.garage.GarageButtonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.0F, 6.0F)
                    .sound(SoundType.STONE)
                    .noCollission()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));

    // ---- junkyards ----

    private static BlockBehaviour.Properties junk(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(1.5F, 6.0F)
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    /** Breaks up into scrap metal, and now and then a part that's still good for something. */
    public static final DeferredBlock<com.reiko.cars.junkyard.JunkBlock> SCRAP_HEAP = BLOCKS.register("scrap_heap",
            () -> new com.reiko.cars.junkyard.JunkBlock(com.reiko.cars.junkyard.JunkBlock.HEAP, junk(MapColor.TERRACOTTA_ORANGE).sound(SoundType.CHAIN)));
    public static final DeferredBlock<com.reiko.cars.junkyard.JunkBlock> TIRE_STACK = BLOCKS.register("tire_stack",
            () -> new com.reiko.cars.junkyard.JunkBlock(com.reiko.cars.junkyard.JunkBlock.TIRES, junk(MapColor.COLOR_BLACK).strength(0.8F).sound(SoundType.WOOL)));
    public static final DeferredBlock<com.reiko.cars.junkyard.CrushedCarBlock> CRUSHED_CAR = BLOCKS.register("crushed_car",
            () -> new com.reiko.cars.junkyard.CrushedCarBlock(junk(MapColor.TERRACOTTA_RED).strength(2.5F, 6.0F)));
    /** Sheets of corrugated iron, rusting, on wooden rails: it joins up as glass panes do. */
    public static final DeferredBlock<net.minecraft.world.level.block.IronBarsBlock> CORRUGATED_FENCE = BLOCKS.register("corrugated_fence",
            () -> new net.minecraft.world.level.block.IronBarsBlock(junk(MapColor.METAL)));

    // ---- farming ----

    /** What a mower, and a combine, leaves lying: grass, hay, straw or wheat, for a baler. */
    public static final DeferredBlock<com.reiko.cars.farm.SwathBlock> SWATH = BLOCKS.register("swath",
            () -> new com.reiko.cars.farm.SwathBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.1F)
                    .randomTicks()
                    .noCollission()
                    .noOcclusion()
                    .ignitedByLava()
                    .sound(SoundType.GRASS)
                    .pushReaction(PushReaction.DESTROY)));
    /** Grass that's been mown: short, and in stripes if it was mown with a roller. */
    public static final DeferredBlock<com.reiko.cars.farm.MownGrassBlock> MOWN_GRASS = BLOCKS.register("mown_grass",
            () -> new com.reiko.cars.farm.MownGrassBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)));
    public static final DeferredBlock<net.minecraft.world.level.block.HayBlock> STRAW_BALE = BLOCKS.register("straw_bale",
            () -> new net.minecraft.world.level.block.HayBlock(bale(MapColor.SAND)));
    public static final DeferredBlock<net.minecraft.world.level.block.HayBlock> MEADOW_BALE = BLOCKS.register("meadow_bale",
            () -> new net.minecraft.world.level.block.HayBlock(bale(MapColor.TERRACOTTA_LIGHT_GREEN)));
    /** Rolled up by a round baler: four square ones' worth. Animals eat what isn't straw. */
    public static final DeferredBlock<com.reiko.cars.farm.RoundBaleBlock> ROUND_HAY_BALE = roundBale("round_hay_bale", MapColor.TERRACOTTA_LIGHT_GREEN, true);
    public static final DeferredBlock<com.reiko.cars.farm.RoundBaleBlock> ROUND_WHEAT_BALE = roundBale("round_wheat_bale", MapColor.COLOR_YELLOW, true);
    public static final DeferredBlock<com.reiko.cars.farm.RoundBaleBlock> ROUND_STRAW_BALE = roundBale("round_straw_bale", MapColor.SAND, false);

    private static BlockBehaviour.Properties bale(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.5F).ignitedByLava().sound(SoundType.GRASS);
    }

    private static DeferredBlock<com.reiko.cars.farm.RoundBaleBlock> roundBale(String name, MapColor color, boolean food) {
        return BLOCKS.register(name, () -> new com.reiko.cars.farm.RoundBaleBlock(bale(color).noOcclusion().randomTicks(), food));
    }

    private static com.reiko.cars.machining.MachineBlock machine(com.reiko.cars.machining.Machine machine) {
        return new com.reiko.cars.machining.MachineBlock(machine, BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GREEN)
                .strength(4.0F, 6.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .noOcclusion()
                .pushReaction(PushReaction.BLOCK));
    }

    private ModBlocks() {
    }
}
