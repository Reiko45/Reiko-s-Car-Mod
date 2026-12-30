package com.reiko.cars.registry;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.mail.MailboxBlockEntity;
import com.reiko.cars.pump.GasPumpBlockEntity;
import com.reiko.cars.repair.RepairBenchBlockEntity;
import com.reiko.cars.sale.DealershipBlockEntity;
import com.reiko.cars.parking.ParkingMeterBlockEntity;
import com.reiko.cars.toll.TollBoothBlockEntity;
import com.reiko.cars.toll.TollGateBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ReikoCars.MODID);

    /** Gas and diesel pumps share it. Only the bottom half of a pump has one. */
    public static final Supplier<BlockEntityType<com.reiko.cars.charge.ChargingStationBlockEntity>> CHARGING_STATION =
            BLOCK_ENTITIES.register("charging_station", () -> BlockEntityType.Builder.of(com.reiko.cars.charge.ChargingStationBlockEntity::new,
                    ModBlocks.CHARGING_STATION.get()).build(null));
    /** The plain home charger and the fast one. */
    public static final Supplier<BlockEntityType<com.reiko.cars.electric.HomeChargerBlockEntity>> HOME_CHARGER =
            BLOCK_ENTITIES.register("home_charger", () -> BlockEntityType.Builder.of(com.reiko.cars.electric.HomeChargerBlockEntity::new,
                    ModBlocks.HOME_CHARGER.get(), ModBlocks.FAST_CHARGER.get()).build(null));
    public static final Supplier<BlockEntityType<GasPumpBlockEntity>> GAS_PUMP = BLOCK_ENTITIES.register("gas_pump",
            () -> BlockEntityType.Builder.of(GasPumpBlockEntity::new, ModBlocks.GAS_PUMP.get(), ModBlocks.DIESEL_PUMP.get()).build(null));

    public static final Supplier<BlockEntityType<RepairBenchBlockEntity>> REPAIR_BENCH = BLOCK_ENTITIES.register("repair_bench",
            () -> BlockEntityType.Builder.of(RepairBenchBlockEntity::new, ModBlocks.REPAIR_BENCH.get()).build(null));

    public static final Supplier<BlockEntityType<MailboxBlockEntity>> MAILBOX = BLOCK_ENTITIES.register("mailbox",
            () -> BlockEntityType.Builder.of(MailboxBlockEntity::new, ModBlocks.MAILBOX.get()).build(null));

    public static final Supplier<BlockEntityType<com.reiko.cars.impound.ImpoundOfficeBlockEntity>> IMPOUND_OFFICE = BLOCK_ENTITIES.register(
            "impound_office", () -> BlockEntityType.Builder.of(com.reiko.cars.impound.ImpoundOfficeBlockEntity::new, ModBlocks.IMPOUND_OFFICE.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.tuning.TuningBenchBlockEntity>> TUNING_BENCH = BLOCK_ENTITIES.register(
            "tuning_bench", () -> BlockEntityType.Builder.of(com.reiko.cars.tuning.TuningBenchBlockEntity::new, ModBlocks.TUNING_BENCH.get()).build(null));
    /** An engine being built. */
    public static final Supplier<BlockEntityType<com.reiko.cars.custom.EngineStandBlockEntity>> ENGINE_STAND = BLOCK_ENTITIES.register(
            "engine_stand", () -> BlockEntityType.Builder.of(com.reiko.cars.custom.EngineStandBlockEntity::new, ModBlocks.ENGINE_STAND.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.wheels.TireMachineBlockEntity>> TIRE_MACHINE = BLOCK_ENTITIES.register(
            "tire_machine", () -> BlockEntityType.Builder.of(com.reiko.cars.wheels.TireMachineBlockEntity::new, ModBlocks.TIRE_MACHINE.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.wheels.BalancerBlockEntity>> WHEEL_BALANCER = BLOCK_ENTITIES.register(
            "wheel_balancer", () -> BlockEntityType.Builder.of(com.reiko.cars.wheels.BalancerBlockEntity::new, ModBlocks.WHEEL_BALANCER.get()).build(null));
    /** A car lift: the foot of its main post has it. */
    public static final Supplier<BlockEntityType<com.reiko.cars.lift.CarLiftBlockEntity>> CAR_LIFT = BLOCK_ENTITIES.register(
            "car_lift", () -> BlockEntityType.Builder.of(com.reiko.cars.lift.CarLiftBlockEntity::new, ModBlocks.CAR_LIFT.get()).build(null));
    /** A storage lift: the foot of its main post has it. */
    public static final Supplier<BlockEntityType<com.reiko.cars.lift.StorageLiftBlockEntity>> STORAGE_LIFT = BLOCK_ENTITIES.register(
            "storage_lift", () -> BlockEntityType.Builder.of(com.reiko.cars.lift.StorageLiftBlockEntity::new, ModBlocks.STORAGE_LIFT.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.keyrack.KeyRackBlockEntity>> KEY_RACK = BLOCK_ENTITIES.register(
            "key_rack", () -> BlockEntityType.Builder.of(com.reiko.cars.keyrack.KeyRackBlockEntity::new, ModBlocks.KEY_RACK.get()).build(null));
    /** A Paint Booth's console: its bottom half has it. */
    public static final Supplier<BlockEntityType<com.reiko.cars.paint.PaintBoothBlockEntity>> PAINT_BOOTH = BLOCK_ENTITIES.register(
            "paint_booth", () -> BlockEntityType.Builder.of(com.reiko.cars.paint.PaintBoothBlockEntity::new, ModBlocks.PAINT_BOOTH.get()).build(null));
    /** A dyno's console: its bottom half has it. */
    public static final Supplier<BlockEntityType<com.reiko.cars.dyno.DynoBlockEntity>> DYNO = BLOCK_ENTITIES.register(
            "dyno", () -> BlockEntityType.Builder.of(com.reiko.cars.dyno.DynoBlockEntity::new, ModBlocks.DYNO.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.chassis.FrameTableBlockEntity>> FRAME_TABLE = BLOCK_ENTITIES.register(
            "frame_table", () -> BlockEntityType.Builder.of(com.reiko.cars.chassis.FrameTableBlockEntity::new, ModBlocks.FRAME_TABLE.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.composite.LayupTableBlockEntity>> LAYUP_TABLE = BLOCK_ENTITIES.register(
            "layup_table", () -> BlockEntityType.Builder.of(com.reiko.cars.composite.LayupTableBlockEntity::new, ModBlocks.LAYUP_TABLE.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.sheet.SheetBenchBlockEntity>> SHEET_BENCH = BLOCK_ENTITIES.register(
            "sheet_metal_bench", () -> BlockEntityType.Builder.of(com.reiko.cars.sheet.SheetBenchBlockEntity::new, ModBlocks.SHEET_BENCH.get()).build(null));
    /** A lathe or a milling machine: its main block has it. */
    public static final Supplier<BlockEntityType<com.reiko.cars.machining.MachineBlockEntity>> MACHINE = BLOCK_ENTITIES.register(
            "machine", () -> BlockEntityType.Builder.of(com.reiko.cars.machining.MachineBlockEntity::new, ModBlocks.LATHE.get(), ModBlocks.MILLING_MACHINE.get())
                    .build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.racing.RaceControlBlockEntity>> RACE_CONTROL = BLOCK_ENTITIES.register(
            "race_control", () -> BlockEntityType.Builder.of(com.reiko.cars.racing.RaceControlBlockEntity::new, ModBlocks.RACE_CONTROL.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.racing.RaceFlagBlockEntity>> RACE_FLAG = BLOCK_ENTITIES.register(
            "race_flag", () -> BlockEntityType.Builder.of(com.reiko.cars.racing.RaceFlagBlockEntity::new, ModBlocks.RACE_FLAG.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.dmv.DmvOfficeBlockEntity>> DMV_OFFICE = BLOCK_ENTITIES.register(
            "dmv_office", () -> BlockEntityType.Builder.of(com.reiko.cars.dmv.DmvOfficeBlockEntity::new, ModBlocks.DMV_OFFICE.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.road.TrafficConeBlockEntity>> TRAFFIC_CONE = BLOCK_ENTITIES.register(
            "traffic_cone", () -> BlockEntityType.Builder.of(com.reiko.cars.road.TrafficConeBlockEntity::new, ModBlocks.TRAFFIC_CONE.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.rental.RentalDeskBlockEntity>> RENTAL_DESK = BLOCK_ENTITIES.register(
            "rental_desk", () -> BlockEntityType.Builder.of(com.reiko.cars.rental.RentalDeskBlockEntity::new, ModBlocks.RENTAL_DESK.get()).build(null));
    public static final Supplier<BlockEntityType<DealershipBlockEntity>> DEALERSHIP = BLOCK_ENTITIES.register("dealership",
            () -> BlockEntityType.Builder.of(DealershipBlockEntity::new, ModBlocks.DEALERSHIP.get()).build(null));

    public static final Supplier<BlockEntityType<ParkingMeterBlockEntity>> PARKING_METER = BLOCK_ENTITIES.register("parking_meter",
            () -> BlockEntityType.Builder.of(ParkingMeterBlockEntity::new, ModBlocks.PARKING_METER.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.insurance.InsuranceOfficeBlockEntity>> INSURANCE_OFFICE = BLOCK_ENTITIES.register(
            "insurance_office", () -> BlockEntityType.Builder.of(com.reiko.cars.insurance.InsuranceOfficeBlockEntity::new,
                    ModBlocks.INSURANCE_OFFICE.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.garbage.TrashCanBlockEntity>> TRASH_CAN = BLOCK_ENTITIES.register(
            "trash_can", () -> BlockEntityType.Builder.of(com.reiko.cars.garbage.TrashCanBlockEntity::new, ModBlocks.TRASH_CAN.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.wash.CarWashBlockEntity>> CAR_WASH = BLOCK_ENTITIES.register(
            "car_wash", () -> BlockEntityType.Builder.of(com.reiko.cars.wash.CarWashBlockEntity::new, ModBlocks.CAR_WASH.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.wash.WashBayBlockEntity>> WASH_BAY = BLOCK_ENTITIES.register(
            "wash_bay", () -> BlockEntityType.Builder.of(com.reiko.cars.wash.WashBayBlockEntity::new, ModBlocks.WASH_BAY.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.fire.FireHydrantBlockEntity>> FIRE_HYDRANT = BLOCK_ENTITIES.register(
            "fire_hydrant", () -> BlockEntityType.Builder.of(com.reiko.cars.fire.FireHydrantBlockEntity::new, ModBlocks.FIRE_HYDRANT.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.traffic.TrafficLightBlockEntity>> TRAFFIC_LIGHT = BLOCK_ENTITIES.register("traffic_light",
            () -> BlockEntityType.Builder.of(com.reiko.cars.traffic.TrafficLightBlockEntity::new, ModBlocks.TRAFFIC_LIGHT.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.traffic.SpeedSignBlockEntity>> SPEED_SIGN = BLOCK_ENTITIES.register("speed_sign",
            () -> BlockEntityType.Builder.of(com.reiko.cars.traffic.SpeedSignBlockEntity::new, ModBlocks.SPEED_SIGN.get()).build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.hop.HopStickBlockEntity>> HOP_STICK = BLOCK_ENTITIES.register("hop_stick",
            () -> BlockEntityType.Builder.of(com.reiko.cars.hop.HopStickBlockEntity::new, ModBlocks.HOP_STICK.get()).build(null));
    public static final Supplier<BlockEntityType<TollBoothBlockEntity>> TOLL_BOOTH = BLOCK_ENTITIES.register("toll_booth",
            () -> BlockEntityType.Builder.of(TollBoothBlockEntity::new, ModBlocks.TOLL_BOOTH.get()).build(null));
    public static final Supplier<BlockEntityType<TollGateBlockEntity>> TOLL_GATE = BLOCK_ENTITIES.register("toll_gate",
            () -> BlockEntityType.Builder.of(TollGateBlockEntity::new, ModBlocks.TOLL_GATE.get()).build(null));

    /** A bus stop: a sign, or a shelter's first block. */
    public static final Supplier<BlockEntityType<com.reiko.cars.bus.BusStopBlockEntity>> BUS_STOP = BLOCK_ENTITIES.register("bus_stop",
            () -> BlockEntityType.Builder.of(com.reiko.cars.bus.BusStopBlockEntity::new, ModBlocks.BUS_STOP_SIGN.get(), ModBlocks.BUS_SHELTER.get())
                    .build(null));

    /** A garage door panel (a door's first panel keeps the door). */
    public static final Supplier<BlockEntityType<com.reiko.cars.garage.GarageDoorBlockEntity>> GARAGE_DOOR = BLOCK_ENTITIES.register("garage_door",
            () -> BlockEntityType.Builder.of(com.reiko.cars.garage.GarageDoorBlockEntity::new, ModBlocks.GARAGE_DOOR.get(), ModBlocks.ROLLER_SHUTTER.get())
                    .build(null));
    public static final Supplier<BlockEntityType<com.reiko.cars.garage.GarageButtonBlockEntity>> GARAGE_BUTTON = BLOCK_ENTITIES.register(
            "garage_button", () -> BlockEntityType.Builder.of(com.reiko.cars.garage.GarageButtonBlockEntity::new, ModBlocks.GARAGE_BUTTON.get()).build(null));

    private ModBlockEntities() {
    }
}
