package com.reiko.cars.client;

import com.reiko.cars.custom.BlueprintItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import net.minecraft.world.entity.Entity;
import com.reiko.cars.car.CarItem;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.custom.HandTools;
import com.reiko.cars.client.model.BoxTrailerModel;
import com.reiko.cars.client.model.CarHaulerModel;
import com.reiko.cars.client.model.OffRoaderModel;
import com.reiko.cars.client.model.PickupTruckModel;
import com.reiko.cars.client.model.SedanModel;
import com.reiko.cars.client.model.TaxiModel;
import com.reiko.cars.client.model.CityBusModel;
import com.reiko.cars.client.model.ConvertibleModel;
import com.reiko.cars.client.model.CruiserModel;
import com.reiko.cars.client.model.DeliveryVanModel;
import com.reiko.cars.client.model.FarmTractorModel;
import com.reiko.cars.client.model.FlatbedModel;
import com.reiko.cars.client.model.MailVanModel;
import com.reiko.cars.client.model.WreckerModel;
import com.reiko.cars.client.model.HatchbackModel;
import com.reiko.cars.client.model.HeavyPickupModel;
import com.reiko.cars.client.model.MinivanModel;
import com.reiko.cars.client.model.MuscleCarModel;
import com.reiko.cars.client.model.DirtBikeModel;
import com.reiko.cars.client.model.ScooterModel;
import com.reiko.cars.client.model.SemiTruckModel;
import com.reiko.cars.client.model.SportBikeModel;
import com.reiko.cars.client.model.SportsCarModel;
import com.reiko.cars.client.model.TankerTrailerModel;
import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.network.CarWearPayload;
import com.reiko.cars.registry.ModBlockEntities;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModMenus;
import com.reiko.cars.trailer.TrailerEntity;
import com.reiko.cars.trailer.TrailerItem;
import com.reiko.cars.trailer.TrailerType;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Client setup: car and pump renderers, the pump screen, the dashboard, the horn and lock keys, and steering.
 * Driving uses the normal movement keys (forward, back, left, right), jump for the handbrake and sneak to get out.
 */
@Mod(value = ReikoCars.MODID, dist = Dist.CLIENT)
public final class ReikoCarsClient {
    public static final KeyMapping HORN = new KeyMapping("key.reikocars.horn", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_H, "key.categories.reikocars");
    public static final KeyMapping LOCK = new KeyMapping("key.reikocars.lock", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_L, "key.categories.reikocars");
    public static final KeyMapping HITCH = new KeyMapping("key.reikocars.hitch", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_G, "key.categories.reikocars");
    public static final KeyMapping SIREN = new KeyMapping("key.reikocars.siren", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_K, "key.categories.reikocars");
    public static final KeyMapping SIGNAL_LEFT = new KeyMapping("key.reikocars.signal_left", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_LEFT, "key.categories.reikocars");
    public static final KeyMapping SIGNAL_RIGHT = new KeyMapping("key.reikocars.signal_right", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_RIGHT, "key.categories.reikocars");
    public static final KeyMapping HAZARDS = new KeyMapping("key.reikocars.hazards", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_DOWN, "key.categories.reikocars");
    public static final KeyMapping RADIO = new KeyMapping("key.reikocars.radio", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_R, "key.categories.reikocars");
    public static final KeyMapping NITROUS = new KeyMapping("key.reikocars.nitrous", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_LALT, "key.categories.reikocars");
    public static final KeyMapping WINCH = new KeyMapping("key.reikocars.winch", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_I, "key.categories.reikocars");
    public static final KeyMapping JET = new KeyMapping("key.reikocars.jet", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_APOSTROPHE, "key.categories.reikocars");

    public ReikoCarsClient(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, CarsClientConfig.SPEC);
        modBus.addListener(ReikoCarsClient::registerLayers);
        com.reiko.cars.client.dash.DashClient.listen();
        com.reiko.cars.security.SecurityInbox.fob = com.reiko.cars.client.security.FobScreen::receive;
        com.reiko.cars.key.KeyBenchNews.cars = com.reiko.cars.client.key.KeyScreen::receive;
        com.reiko.cars.key.KeyBenchNews.valets = com.reiko.cars.client.key.ValetScreen::receive;
        com.reiko.cars.security.SecurityInbox.lock = com.reiko.cars.client.security.LockPickScreen::receive;
        com.reiko.cars.security.SecurityInbox.wires = com.reiko.cars.client.security.HotwireScreen::receive;
        modBus.addListener(ReikoCarsClient::registerRenderers);
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> com.reiko.cars.client.crash.BeltLayer.addTo(event));
        modBus.addListener(ReikoCarsClient::registerScreens);
        modBus.addListener(ReikoCarsClient::registerKeys);
        modBus.addListener(ReikoCarsClient::registerHud);
        modBus.addListener(ReikoCarsClient::registerParticles);
        modBus.addListener(ReikoCarsClient::registerItemColors);
        modBus.addListener(ReikoCarsClient::registerBlockColors);
        modBus.addListener(ReikoCarsClient::registerItemRenderers);
        modBus.addListener(ReikoCarsClient::registerItemProperties);
        modBus.addListener(com.reiko.cars.client.machining.MachineRenderer::registerModels);
        modBus.addListener(com.reiko.cars.client.wheels.WheelStandRenderer::registerModels);
        modBus.addListener(com.reiko.cars.client.lift.CarLiftRenderer::registerModels);
        modBus.addListener(com.reiko.cars.client.lift.StorageLiftRenderer::registerModels);
        modBus.addListener(com.reiko.cars.client.hoist.EngineHoistRenderer::registerModels);
        modBus.addListener(ReikoCarsClient::registerItemDecorations);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.custom.CustomCarIcons::beforeFrame);
        modBus.addListener(com.reiko.cars.client.wiring.CameraView::registerShaders);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.wiring.CameraView::beforeFrame);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.dash.DashClient::beforeFrame); // (after the backup camera, whose picture may go on it)
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.wiring.WiringClient::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.dashboard.DashHands::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.grips.GripHands::onUse);
        com.reiko.cars.client.grips.GripLook.setup();
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.dash.DashClient::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.dash.DashClient::onScroll);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.dash.DashClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.security.SecurityClient::onUse);
        NeoForge.EVENT_BUS.addListener(HandTools::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.service.ServiceClient::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.badge.BadgeHands::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.wrap.WrapHands::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.glass.GlazierHands::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.glass.GlazierHands::onScroll);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.glass.GlazierHands::onRenderStage);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.stripe.StripeHands::onUse);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.stripe.StripeHands::onScroll);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.stripe.StripeHands::onTurn);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.stripe.StripeHands::onFov);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.stripe.StripeHands::onRenderStage);
        NeoForge.EVENT_BUS.addListener(HandTools::onScroll);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.assist.AssistKeys::onScroll);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.assist.AssistMarks::onRenderStage);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.brakes.BrakeClient::onScroll);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.custom.DriverControls::onScroll);
        NeoForge.EVENT_BUS.addListener(HandTools::draw);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.guide.FirstBuildHud::drawMarks);
        NeoForge.EVENT_BUS.addListener(ReikoCarsClient::registerCommands);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.custom.SeamLines::drawArcs);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.bodyshop.SpotMarks::draw);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.care.CareMarks::draw);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.service.ServiceMarks::draw);
        NeoForge.EVENT_BUS.addListener(ReikoCarsClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(MachineControls::keepHands);
        NeoForge.EVENT_BUS.addListener(MachineControls::outline);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.emergency.DutyKeys::keepHands);
        NeoForge.EVENT_BUS.addListener(ReikoCarsClient::keepEnginesRunning);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.drift.DriftClient::onTick);
        NeoForge.EVENT_BUS.addListener(com.reiko.cars.client.drift.SkidMarks::onRenderStage);
        NeoForge.EVENT_BUS.addListener(EngineVoices::onPlay);
        modBus.addListener(EngineVoices::onLoad);
        NeoForge.EVENT_BUS.addListener(ReikoCarsClient::pullCameraBack);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ReikoCarsClient::leanRider);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ReikoCarsClient::unleanRider);
        NeoForge.EVENT_BUS.addListener(ReikoCarsClient::rollCamera);
        NeoForge.EVENT_BUS.addListener(ReikoCarsClient::raiseActionBar);
        NeoForge.EVENT_BUS.addListener(CarGlass::onRenderStage);
        NeoForge.EVENT_BUS.addListener(ReikoCarsClient::lowerActionBar);
        NeoForge.EVENT_BUS.addListener(GpsClient::onClientTick);
        CamperClient.register();
        NeoForge.EVENT_BUS.addListener(GpsClient::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(GpsHud::onFrame);
        NeoForge.EVENT_BUS.addListener(GpsHud::onBossBar);
        com.reiko.cars.badge.BadgeItem.hands = new com.reiko.cars.client.badge.BadgeHands();
        com.reiko.cars.wrap.WrapItem.hands = new com.reiko.cars.client.wrap.WrapHands();
        com.reiko.cars.stripe.StripingBrushItem.hands = new com.reiko.cars.client.stripe.StripeHands();
        com.reiko.cars.logbook.LogbookItem.openBook = com.reiko.cars.client.logbook.LogbookScreen::open;
        com.reiko.cars.logbook.LogbookItem.openList = com.reiko.cars.client.logbook.CollectionScreen::open;
        BlueprintItem.openScreen = com.reiko.cars.client.custom.BlueprintScreen::open;
        com.reiko.cars.client.service.ServiceClient.register();
        com.reiko.cars.tune.LaptopItem.openScreen = com.reiko.cars.client.tune.TuningScreen::open;
        com.reiko.cars.gears.GearCutterBlock.openScreen = com.reiko.cars.client.gears.GearCutterScreen::open;
        com.reiko.cars.turbo.TurboBenchBlock.openScreen = com.reiko.cars.client.turbo.TurboBenchScreen::open;
        com.reiko.cars.blower.BlowerBenchBlock.openScreen = com.reiko.cars.client.blower.BlowerBenchScreen::open;
        com.reiko.cars.cooling.CoolingBenchBlock.openScreen = com.reiko.cars.client.cooling.CoolingBenchScreen::open;
        com.reiko.cars.fuel.FuelBenchBlock.openScreen = com.reiko.cars.client.fuel.FuelBenchScreen::open;
        com.reiko.cars.springs.SpannerItem.openScreen = com.reiko.cars.client.springs.ClicksScreen::open;
        com.reiko.cars.fuel.JetKitItem.openScreen = com.reiko.cars.client.nitrous.NitrousKitScreen::openKit;
        com.reiko.cars.nitrous.NitrousBenchBlock.openScreen = com.reiko.cars.client.nitrous.NitrousBenchScreen::open;
        com.reiko.cars.network.CrashPayload.felt = com.reiko.cars.client.crash.Jolt::felt;
        TrailerEntity.openTankerScreen = tanker -> Minecraft.getInstance().setScreen(new TankerScreen(tanker));
    }

    public static ModelLayerLocation layer(CarType type) {
        return new ModelLayerLocation(ReikoCars.id(type.id()), "main");
    }

    public static ModelLayerLocation layer(TrailerType type) {
        return new ModelLayerLocation(ReikoCars.id(type.id()), "main");
    }

    private static Supplier<LayerDefinition> definition(TrailerType type) {
        return switch (type) {
            case BOX_TRAILER -> BoxTrailerModel::createBodyLayer;
            case TANKER_TRAILER -> TankerTrailerModel::createBodyLayer;
            case CAR_HAULER -> CarHaulerModel::createBodyLayer;
            case CAMPER -> com.reiko.cars.client.model.CamperModel::createBodyLayer;
            case LIVESTOCK_TRAILER -> com.reiko.cars.client.model.LivestockTrailerModel::createBodyLayer;
            case FIFTH_WHEEL_CAMPER -> com.reiko.cars.client.model.FifthWheelCamperModel::createBodyLayer;
            case SEMI_LIVESTOCK_TRAILER -> com.reiko.cars.client.model.SemiLivestockTrailerModel::createBodyLayer;
            default -> throw new IllegalArgumentException(type + " is put together from its parts: see client.custom");
        };
    }

    private static Supplier<LayerDefinition> definition(CarType type) {
        return switch (type) {
            case SEDAN -> SedanModel::createBodyLayer;
            case TAXI -> TaxiModel::createBodyLayer;
            case SPORTS_CAR -> SportsCarModel::createBodyLayer;
            case PICKUP_TRUCK -> PickupTruckModel::createBodyLayer;
            case OFF_ROADER -> OffRoaderModel::createBodyLayer;
            case SEMI_TRUCK -> SemiTruckModel::createBodyLayer;
            case HATCHBACK -> HatchbackModel::createBodyLayer;
            case MUSCLE_CAR -> MuscleCarModel::createBodyLayer;
            case CONVERTIBLE -> ConvertibleModel::createBodyLayer;
            case MINIVAN -> MinivanModel::createBodyLayer;
            case DELIVERY_VAN -> DeliveryVanModel::createBodyLayer;
            case CITY_BUS -> CityBusModel::createBodyLayer;
            case HEAVY_PICKUP -> HeavyPickupModel::createBodyLayer;
            case FARM_TRACTOR -> FarmTractorModel::createBodyLayer;
            case FLATBED -> FlatbedModel::createBodyLayer;
            case WRECKER -> WreckerModel::createBodyLayer;
            case MAIL_VAN -> MailVanModel::createBodyLayer;
            case POLICE_CAR -> com.reiko.cars.client.model.PoliceCarModel::createBodyLayer;
            case AMBULANCE -> com.reiko.cars.client.model.AmbulanceModel::createBodyLayer;
            case GARBAGE_TRUCK -> com.reiko.cars.client.model.GarbageTruckModel::createBodyLayer;
            case ICE_CREAM_TRUCK -> com.reiko.cars.client.model.IceCreamTruckModel::createBodyLayer;
            case DUMP_TRUCK -> com.reiko.cars.client.model.DumpTruckModel::createBodyLayer;
            case CEMENT_MIXER -> com.reiko.cars.client.model.CementMixerModel::createBodyLayer;
            case FIRE_TRUCK -> com.reiko.cars.client.model.FireTruckModel::createBodyLayer;
            case ROAD_PAVER -> com.reiko.cars.client.model.RoadPaverModel::createBodyLayer;
            case EXCAVATOR -> com.reiko.cars.client.model.ExcavatorModel::createBodyLayer;
            case BULLDOZER -> com.reiko.cars.client.model.BulldozerModel::createBodyLayer;
            case WHEEL_LOADER -> com.reiko.cars.client.model.WheelLoaderModel::createBodyLayer;
            case CRANE -> com.reiko.cars.client.model.CraneModel::createBodyLayer;
            case SPORT_BIKE -> SportBikeModel::createBodyLayer;
            case CRUISER -> CruiserModel::createBodyLayer;
            case DIRT_BIKE -> DirtBikeModel::createBodyLayer;
            case SCOOTER -> ScooterModel::createBodyLayer;
            case CITY_EV -> com.reiko.cars.client.model.CityEvModel::createBodyLayer;
            case ELECTRIC_SEDAN -> com.reiko.cars.client.model.ElectricSedanModel::createBodyLayer;
            case ELECTRIC_PICKUP -> com.reiko.cars.client.model.ElectricPickupModel::createBodyLayer;
            case ELECTRIC_VAN -> com.reiko.cars.client.model.ElectricVanModel::createBodyLayer;
            case ELECTRIC_MOPED -> com.reiko.cars.client.model.ElectricMopedModel::createBodyLayer;
            default -> throw new IllegalArgumentException(type + " is put together from its parts: see client.custom");
        };
    }

    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (CarType type : CarType.PRESETS) {
            event.registerLayerDefinition(layer(type), definition(type));
        }
        for (TrailerType type : TrailerType.PRESETS) {
            event.registerLayerDefinition(layer(type), definition(type));
        }
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (CarType type : CarType.PRESETS) {
            event.registerEntityRenderer(ModEntities.car(type), context -> new CarRenderer(context, type, layer(type)));
        }
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                event.registerEntityRenderer(ModEntities.car(type), context -> new com.reiko.cars.client.custom.CustomCarRenderer(context, type));
            }
        }
        for (TrailerType type : TrailerType.values()) {
            event.registerEntityRenderer(ModEntities.trailer(type), context -> type.isCustom() ? new com.reiko.cars.client.custom.CustomTrailerRenderer(context)
                    : new TrailerRenderer(context, type, layer(type)));
        }
        BlockEntityRenderers.register(ModBlockEntities.GAS_PUMP.get(), GasPumpRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CHARGING_STATION.get(), ChargingStationRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.HOME_CHARGER.get(), com.reiko.cars.client.electric.HomeChargerRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.ENGINE_STAND.get(), com.reiko.cars.client.custom.EngineStandRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.DYNO.get(), com.reiko.cars.client.dyno.DynoRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.FRAME_TABLE.get(), com.reiko.cars.client.chassis.FrameTableRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.LAYUP_TABLE.get(), com.reiko.cars.client.composite.LayupTableRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SHEET_BENCH.get(), com.reiko.cars.client.sheet.SheetBenchRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.MACHINE.get(), com.reiko.cars.client.machining.MachineRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.TIRE_MACHINE.get(), com.reiko.cars.client.wheels.WheelStandRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.WHEEL_BALANCER.get(), com.reiko.cars.client.wheels.WheelStandRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CAR_LIFT.get(), com.reiko.cars.client.lift.CarLiftRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.STORAGE_LIFT.get(), com.reiko.cars.client.lift.StorageLiftRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.KEY_RACK.get(), com.reiko.cars.client.keyrack.KeyRackRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.TOLL_GATE.get(), TollGateRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.SPEED_SIGN.get(), SpeedSignRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.HOP_STICK.get(), HopStickRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.TRAFFIC_CONE.get(), TrafficConeRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.RACE_FLAG.get(), RaceFlagRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.CAR_WASH.get(), CarWashRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.WASH_BAY.get(), WashBayRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.BUS_STOP.get(), BusStopRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GARAGE_DOOR.get(), GarageDoorRenderer::new);
        event.registerEntityRenderer(ModEntities.BENCH_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.STORAGE_DECK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.ENGINE_HOIST.get(), com.reiko.cars.client.hoist.EngineHoistRenderer::new);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.PUMP.get(), PumpScreen::new);
        event.register(ModMenus.CHARGER.get(), ChargerScreen::new);
        event.register(ModMenus.HOME_CHARGER.get(), com.reiko.cars.client.electric.HomeChargerScreen::new);
        event.register(ModMenus.CAR_WORKBENCH.get(), CarWorkbenchScreen::new);
        event.register(ModMenus.PARTS_BENCH.get(), com.reiko.cars.client.custom.PartsBenchScreen::new);
        event.register(ModMenus.DYNO.get(), com.reiko.cars.client.dyno.DynoScreen::new);
        event.register(ModMenus.ALIGNMENT_RACK.get(), com.reiko.cars.client.setup.AlignmentScreen::new);
        event.register(ModMenus.MACHINE.get(), com.reiko.cars.client.machining.MachineScreen::new);
        event.register(ModMenus.FRAME_TABLE.get(), com.reiko.cars.client.chassis.TrailerTableScreen::of);
        event.register(ModMenus.SHEET_BENCH.get(), com.reiko.cars.client.sheet.SheetBenchScreen::new);
        event.register(ModMenus.SEWING_MACHINE.get(), com.reiko.cars.client.interior.SewingScreen::new);
        event.<com.reiko.cars.plating.PlatingMenu, com.reiko.cars.client.plating.PlatingScreen>register(ModMenus.PLATING.get(), com.reiko.cars.client.plating.PlatingScreen::of);
        event.<com.reiko.cars.wheels.WheelMenu, com.reiko.cars.client.wheels.WheelScreen<?>>register(ModMenus.WHEEL_SHOP.get(), com.reiko.cars.client.wheels.WheelScreen::of);
        event.register(ModMenus.BRAKE_BENCH.get(), com.reiko.cars.client.brakes.BrakeScreen::new);
        event.register(ModMenus.DASH_BENCH.get(), com.reiko.cars.client.dashboard.DashScreen::new);
        event.register(ModMenus.KEY_BENCH.get(), com.reiko.cars.client.key.KeyScreen::new);
        event.register(ModMenus.BODY_KIT_BENCH.get(), com.reiko.cars.client.bodykit.KitScreen::new);
        event.register(ModMenus.MUFFLER_BENCH.get(), com.reiko.cars.client.mufflers.MufflerScreen::new);
        event.register(ModMenus.HEADER_BENCH.get(), com.reiko.cars.client.headers.HeaderScreen::new);
        event.register(ModMenus.CARVING_BENCH.get(), com.reiko.cars.client.grips.GripScreen::new);
        event.register(ModMenus.SPRING_BENCH.get(), com.reiko.cars.client.springs.SpringScreen::new);
        event.register(ModMenus.SEAT_BENCH.get(), com.reiko.cars.client.seats.SeatScreen::new);
        event.register(ModMenus.CAGE_BENCH.get(), com.reiko.cars.client.cage.CageScreen::new);
        event.register(ModMenus.SPEAKER_BENCH.get(), com.reiko.cars.client.speaker.BoxScreen::new);
        event.register(ModMenus.ENGINE_FOUNDRY.get(), com.reiko.cars.client.casting.CastingScreen::new);
        event.register(ModMenus.HAND_BENCH.get(), com.reiko.cars.client.electric.hand.HandBenchScreen::new);
        event.register(ModMenus.MOTORCYCLE_BENCH.get(), com.reiko.cars.client.bikeparts.BikeBenchScreen::new);
        event.<com.reiko.cars.glass.GlassMenu, com.reiko.cars.client.glass.GlassScreen<?>>register(ModMenus.GLASS_SHOP.get(), com.reiko.cars.client.glass.GlassScreen::of);
        event.<com.reiko.cars.composite.CompositeMenu, com.reiko.cars.client.composite.CompositeScreen>register(ModMenus.COMPOSITES.get(), com.reiko.cars.client.composite.CompositeScreen::of);
        event.register(ModMenus.PAINT_BOOTH.get(), com.reiko.cars.client.paint.PaintBoothScreen::new);
        event.register(ModMenus.REPAIR_BENCH.get(), RepairBenchScreen::new);
        event.register(ModMenus.MAILBOX.get(), MailboxScreen::new);
        event.register(ModMenus.FARE.get(), FareScreen::new);
        event.register(ModMenus.FARE_SETTINGS.get(), FareSettingsScreen::new);
        event.register(ModMenus.CAR_SALE.get(), CarSaleScreen::new);
        event.register(ModMenus.DEALERSHIP.get(), DealershipScreen::new);
        event.register(ModMenus.IMPOUND.get(), ImpoundScreen::new);
        event.register(ModMenus.DMV.get(), DmvScreen::new);
        event.register(ModMenus.TUNING_BENCH.get(), TuningBenchScreen::new);
        event.register(ModMenus.RACE_CONTROL.get(), RaceControlScreen::new);
        event.register(ModMenus.RENTAL.get(), RentalScreen::new);
        event.register(ModMenus.PARKING_METER.get(), ParkingMeterScreen::new);
        event.register(ModMenus.TOLL.get(), TollScreen::new);
        event.register(ModMenus.TOLL_BOOTH.get(), TollBoothScreen::new);
        event.register(ModMenus.WASH_PAY.get(), WashPayScreen::new);
        event.register(ModMenus.WASH_OWNER.get(), WashOwnerScreen::new);
        event.register(ModMenus.ROAD_SIGN.get(), RoadSignScreen::new);
        event.register(ModMenus.BUS_STOP.get(), BusStopScreen::new);
        event.register(ModMenus.CAMPER.get(), CamperScreen::new);
        event.register(ModMenus.RADIO.get(), RadioScreen::new);
        event.register(ModMenus.INSURANCE.get(), InsuranceScreen::new);
        event.register(ModMenus.ICE_CREAM.get(), IceCreamScreen::new);
        event.register(ModMenus.TRUCK_BENCH.get(), com.reiko.cars.client.custom.PartsBenchScreen::new);
        event.register(ModMenus.PARTS_DRAWERS.get(), com.reiko.cars.client.workshop.DrawersScreen::new);
        event.register(ModMenus.HOME.get(), com.reiko.cars.client.home.HomeScreen::new);
        event.register(ModMenus.FOOD_TRUCK.get(), com.reiko.cars.client.home.CounterScreen::new);
        event.register(ModMenus.GARAGE.get(), GarageScreen::new);
        event.register(ModMenus.PAVER.get(), PaverScreen::new);
        event.register(ModMenus.PARKING.get(), ParkingScreen::new);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(HORN);
        event.register(LOCK);
        event.register(HITCH);
        event.register(SIREN);
        event.register(SIGNAL_LEFT);
        event.register(SIGNAL_RIGHT);
        event.register(HAZARDS);
        event.register(RADIO);
        event.register(GpsClient.KEY);
        event.register(NITROUS);
        event.register(WINCH);
        event.register(JET);
        com.reiko.cars.client.custom.DriverControls.KEYS.forEach(event::register);
        event.register(com.reiko.cars.client.wiring.WiringClient.SWITCHES);
        event.register(com.reiko.cars.client.dash.DashClient.KEY);
        com.reiko.cars.client.offroad.OffRoadKeys.KEYS.forEach(event::register);
        com.reiko.cars.client.farm.FarmKeys.KEYS.forEach(event::register);
        com.reiko.cars.client.climate.ClimateKeys.KEYS.forEach(event::register);
        event.register(com.reiko.cars.client.crash.SeatBelts.KEY);
        com.reiko.cars.client.assist.AssistKeys.KEYS.forEach(event::register);
        event.register(com.reiko.cars.client.brakes.BrakeClient.KEY);
        event.register(com.reiko.cars.client.plan.PlannerScreen.KEY);
        com.reiko.cars.client.axles.AxleKeys.KEYS.forEach(event::register);
    }

    private static void registerParticles(net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(com.reiko.cars.registry.ModParticles.METAL_SPARK.get(), SparkParticle.Provider::new);
        event.registerSpriteSet(com.reiko.cars.registry.ModParticles.TIRE_SMOKE.get(), com.reiko.cars.client.drift.TireSmokeParticle.Provider::new);
        event.registerSpriteSet(com.reiko.cars.registry.ModParticles.SOAP_BUBBLE.get(), com.reiko.cars.client.wiring.BubbleParticle.Provider::new);
    }

    /** /firstbuild and /planner: the player's own, so that a line in the chat or in the manual can open them. */
    private static void registerCommands(net.neoforged.neoforge.client.event.RegisterClientCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("firstbuild").executes(context -> later(() -> com.reiko.cars.client.guide.FirstBuildScreen.open(null))));
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("planner").executes(context -> later(() -> com.reiko.cars.client.plan.PlannerScreen.open(null))));
    }

    /** Once the chat's shut: it closes whatever's open after a command. */
    private static int later(Runnable open) {
        Minecraft.getInstance().tell(() -> Minecraft.getInstance().tell(open));
        return 1;
    }

    private static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, ReikoCars.id("car_dashboard"), new CarHud());
        event.registerAbove(VanillaGuiLayers.HOTBAR, ReikoCars.id("off_road_panel"), new com.reiko.cars.client.offroad.OffRoadHud());
        event.registerAbove(VanillaGuiLayers.HOTBAR, ReikoCars.id("axle_panel"), new com.reiko.cars.client.axles.AxleHud());
        event.registerAbove(VanillaGuiLayers.BOSS_OVERLAY, ReikoCars.id("gps"), new GpsHud());
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("drift_score"), new com.reiko.cars.client.drift.DriftHud());
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("first_build"), com.reiko.cars.client.guide.FirstBuildHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("custom_car_panel"), HandTools::drawPanel);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("badge_hint"), com.reiko.cars.client.badge.BadgeHands::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("switches"), com.reiko.cars.client.wiring.SwitchHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("own_dashboard"), com.reiko.cars.client.dashboard.DashHands::drawHud);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("own_wheel"), com.reiko.cars.client.grips.GripHands::drawHud);
        event.registerBelow(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("backup_camera"), com.reiko.cars.client.wiring.CameraView::drawHud);
        event.registerBelow(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("dash_screen"), com.reiko.cars.client.dash.DashHud::draw);
        event.registerBelow(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("police_radar"), com.reiko.cars.client.emergency.RadarHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("wrap_hint"), com.reiko.cars.client.wrap.WrapHands::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("stripe_hint"), com.reiko.cars.client.stripe.StripeHands::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("welding"), com.reiko.cars.client.custom.WeldingHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("glazing"), com.reiko.cars.client.glass.GlazierHands::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("body_shop"), com.reiko.cars.client.bodyshop.BodyHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("detailing"), com.reiko.cars.client.care.CareHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("servicing"), com.reiko.cars.client.service.ServiceHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("wheel_shop"), com.reiko.cars.client.wheels.WheelHud::draw);
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ReikoCars.id("brakes"), com.reiko.cars.client.brakes.BrakeGauges::panel);
        event.registerBelow(VanillaGuiLayers.CAMERA_OVERLAYS, ReikoCars.id("welding_glare"), com.reiko.cars.client.custom.WeldingHud::drawGlare);
    }

    private static void registerItemRenderers(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(com.reiko.cars.client.badge.BadgeItemRenderer.EXTENSIONS, ModItems.BADGE.get());
        event.registerItem(com.reiko.cars.client.key.KeyItemRenderer.EXTENSIONS, ModItems.CAR_KEY.get());
        event.registerItem(com.reiko.cars.client.wrap.WrapItemRenderer.EXTENSIONS, ModItems.CAR_WRAP.get());
        event.registerItem(com.reiko.cars.client.glass.GlassItemRenderer.EXTENSIONS, ModItems.WINDOW_GLASS.get());
        event.registerItem(com.reiko.cars.client.custom.WeldingHud.POSE, ModItems.ANGLE_GRINDER.get(), ModItems.WELDER.get());
        event.registerItem(com.reiko.cars.client.bodyshop.BodyHud.POSE, ModItems.BODY_HAMMER.get(), ModItems.BODY_FILLER.get(), ModItems.SANDING_BLOCK.get(), ModItems.TOUCH_UP_PAINT.get(), ModItems.PATCH_KIT.get());
        event.registerItem(com.reiko.cars.client.care.CareHud.POSE, ModItems.CLAY_BAR.get(), ModItems.CAR_POLISHER.get(), ModItems.CAR_WAX.get(), ModItems.CERAMIC_COATING.get(), ModItems.MICROFIBER_CLOTH.get());
        for (net.minecraft.world.item.Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
            if (item instanceof com.reiko.cars.service.ServiceItem) {
                event.registerItem(com.reiko.cars.client.service.ServiceHud.POSE, item);
            }
        }
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                event.registerItem(com.reiko.cars.client.custom.CustomCarItemRenderer.EXTENSIONS, ModItems.car(type));
            }
        }
        for (com.reiko.cars.custom.CustomPart part : com.reiko.cars.custom.CustomParts.ALL) {
            if (part.design() instanceof com.reiko.cars.glass.LampDesign) {
                event.registerItem(com.reiko.cars.client.glass.GlassItemRenderer.EXTENSIONS, ModItems.customPart(part));
            } else if (part.design() instanceof com.reiko.cars.dashboard.DashDesign) {
                event.registerItem(com.reiko.cars.client.dashboard.DashItemRenderer.EXTENSIONS, ModItems.customPart(part));
            } else if (part.design() instanceof com.reiko.cars.grips.GripDesign) {
                event.registerItem(com.reiko.cars.client.grips.GripItemRenderer.EXTENSIONS, ModItems.customPart(part));
            } else if (part.design() instanceof com.reiko.cars.seats.SeatDesign) {
                event.registerItem(com.reiko.cars.client.seats.SeatItemRenderer.EXTENSIONS, ModItems.customPart(part));
            } else if (part.design() instanceof com.reiko.cars.cage.CageDesign) {
                event.registerItem(com.reiko.cars.client.cage.CageItemRenderer.EXTENSIONS, ModItems.customPart(part));
            } else if (part.design() instanceof com.reiko.cars.speaker.BoxDesign) {
                event.registerItem(com.reiko.cars.client.speaker.BoxItemRenderer.EXTENSIONS, ModItems.customPart(part));
            } else if (part.design() instanceof com.reiko.cars.bodykit.KitDesign) {
                event.registerItem(com.reiko.cars.client.bodykit.KitItemRenderer.EXTENSIONS, ModItems.customPart(part));
            } else if (part.isHandmade() || part.kind() == com.reiko.cars.custom.PartKind.RIM) {
                event.registerItem(com.reiko.cars.client.wheels.WheelItemRenderer.EXTENSIONS, ModItems.customPart(part));
            }
        }
        for (TrailerType type : TrailerType.values()) {
            if (type.isCustom()) {
                event.registerItem(com.reiko.cars.client.custom.CustomCarItemRenderer.EXTENSIONS, ModItems.trailer(type));
            }
        }
    }

    /** A blank has the part it's going to be on it, small, in the corner. */
    private static void registerItemDecorations(net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent event) {
        com.reiko.cars.client.composite.CompositeIcons.register(event);
        event.register(ModItems.MACHINIST_BLANK.get(), (graphics, font, stack, x, y) -> {
            com.reiko.cars.machining.Blank blank = com.reiko.cars.machining.Blank.of(stack);
            if (blank == null) {
                return false;
            }
            graphics.pose().pushPose();
            graphics.pose().translate(x - 1.0F, y - 1.0F, 100.0F);
            graphics.pose().scale(0.6F, 0.6F, 1.0F);
            graphics.renderItem(blank.finished(), 0, 0);
            graphics.pose().popPose();
            return true;
        });
    }

    /** A blueprint with a car on it looks different from a blank one, and an engine block (or a gearbox's case) that's been built up like what it makes. */
    private static void registerItemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModItems.BLUEPRINT.get(), ReikoCars.id("drawn"), (stack, level, entity, seed) -> BlueprintItem.of(stack) == null ? 0.0F : 1.0F);
            ItemProperties.register(ModItems.JERRY_CAN.get(), ReikoCars.id("load"), com.reiko.cars.client.expedition.CansView::look);
            ItemProperties.register(ModItems.CAR_KEY.get(), ReikoCars.id("handmade"),
                    (stack, level, entity, seed) -> com.reiko.cars.key.KeyWork.of(stack) == null ? 0.0F : 1.0F);
            ItemProperties.register(ModItems.BADGE.get(), ReikoCars.id("drawn"),
                    (stack, level, entity, seed) -> com.reiko.cars.badge.BadgeItem.of(stack) == null ? 0.0F : 1.0F);
            ItemProperties.register(ModItems.UPHOLSTERY.get(), ReikoCars.id("stitch"),
                    (stack, level, entity, seed) -> com.reiko.cars.interior.UpholsteryItem.of(stack).stitch().ordinal() / 8.0F);
            ItemProperties.register(ModItems.MACHINIST_BLANK.get(), ReikoCars.id("cut"),
                    (stack, level, entity, seed) -> com.reiko.cars.machining.BlankItem.progress(stack));
            for (net.minecraft.world.item.Item tool : java.util.List.of(ModItems.ANGLE_GRINDER.get(), ModItems.WELDER.get())) {
                ItemProperties.register(tool, ReikoCars.id("working"), (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            }
            for (com.reiko.cars.custom.CustomPart part : com.reiko.cars.custom.CustomParts.ALL) {
                if (part.takesParts()) {
                    ItemProperties.register(ModItems.customPart(part), ReikoCars.id("built"),
                            (stack, level, entity, seed) -> com.reiko.cars.custom.CustomPartItem.isBuilt(stack) ? 1.0F : 0.0F);
                }
                if (part.kind() == com.reiko.cars.custom.PartKind.RIM) {
                    ItemProperties.register(ModItems.customPart(part), ReikoCars.id("mounted"),
                            (stack, level, entity, seed) -> com.reiko.cars.wheels.Mounting.isWheel(stack) ? 1.0F : 0.0F);
                }
            }
        });
    }

    /** Layer 0 of a car item's icon is its paintwork, tinted the car's colour. */
    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        for (CarType type : CarType.PRESETS) {
            event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(CarItem.colorOf(stack, type)) : -1,
                    ModItems.car(type));
        }
        for (TrailerType type : TrailerType.PRESETS) {
            event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(TrailerItem.colorOf(stack, type)) : -1,
                    ModItems.trailer(type));
        }
        event.register((stack, tintIndex) -> tintIndex != 1 ? -1 : com.reiko.cars.stripe.StripingBrushItem.dip(stack).rag() ? 0xFFE8E0D0
                : FastColor.ARGB32.opaque(com.reiko.cars.stripe.StripingBrushItem.dip(stack).color()), ModItems.STRIPING_BRUSH.get());
        // A custom car's parts in their own paint (or light).
        for (com.reiko.cars.custom.CustomPart part : com.reiko.cars.custom.CustomParts.ALL) {
            boolean glows = part.isLight();
            event.register((stack, tintIndex) -> {
                int rust = 0xFF000000 | com.reiko.cars.custom.Rust.tint(com.reiko.cars.custom.CustomPartItem.rust(stack));
                com.reiko.cars.plating.Plating plating = tintIndex == 0 ? stack.get(com.reiko.cars.registry.ModDataComponents.PLATING.get()) : null;
                if (plating != null) {
                    return FastColor.ARGB32.opaque(plating.metal().rgb);
                }
                if (tintIndex != 0 || !stack.is(net.minecraft.tags.ItemTags.DYEABLE)) {
                    return rust;
                }
                com.reiko.cars.composite.Composite composite = stack.get(com.reiko.cars.registry.ModDataComponents.COMPOSITE.get());
                if (composite != null && !stack.has(net.minecraft.core.component.DataComponents.DYED_COLOR)) {
                    return FastColor.ARGB32.opaque(composite.tint());
                }
                int color = com.reiko.cars.custom.CustomPartItem.color(stack);
                return FastColor.ARGB32.multiply(FastColor.ARGB32.opaque(glows ? com.reiko.cars.custom.Fitted.glow(color) : color), rust);
            }, ModItems.customPart(part));
        }
        // What's in a spray gun's cup.
        event.register((stack, tintIndex) -> {
            com.reiko.cars.paint.SprayGunItem.Load load = com.reiko.cars.paint.SprayGunItem.load(stack);
            return tintIndex == 1 ? load == null ? 0xFF3A3E44 : FastColor.ARGB32.opaque(com.reiko.cars.paint.Paint.rgb(load.paint())) : -1;
        }, ModItems.SPRAY_GUN.get());
        // Mown grass is as green as grass is in the hand.
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(net.minecraft.world.level.GrassColor.getDefaultColor()) : -1, ModItems.MOWN_GRASS.get());
        // A roll of upholstery: its core, and then its three colors.
        event.register((stack, tintIndex) -> {
            com.reiko.cars.interior.Upholstery cover = com.reiko.cars.interior.UpholsteryItem.of(stack);
            return tintIndex == 0 ? -1 : FastColor.ARGB32.opaque(tintIndex == 1 ? cover.main() : tintIndex == 2 ? cover.insert() : cover.thread());
        }, ModItems.UPHOLSTERY.get());
        // A key's fob in its car's paint.
        event.register((stack, tintIndex) -> {
            com.reiko.cars.key.CarKey key = stack.get(com.reiko.cars.registry.ModDataComponents.CAR_KEY.get());
            return tintIndex == 0 ? FastColor.ARGB32.opaque(key == null ? 0x808080 : key.color()) : -1;
        }, ModItems.CAR_KEY.get());
        // A garage door panel's item in its default paint.
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(com.reiko.cars.garage.GarageDoorBlock.Style.SECTIONAL.defaultColor) : -1,
                ModItems.GARAGE_DOOR.get());
        event.register((stack, tintIndex) -> tintIndex == 0 ? FastColor.ARGB32.opaque(com.reiko.cars.garage.GarageDoorBlock.Style.SHUTTER.defaultColor) : -1,
                ModItems.ROLLER_SHUTTER.get());
    }

    /** A loose garage door panel takes its paint (its block entity's), as its block model's tint; and mown grass is as green as what grows round it. */
    private static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> level == null || pos == null ? net.minecraft.world.level.GrassColor.getDefaultColor()
                : net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(level, pos), com.reiko.cars.registry.ModBlocks.MOWN_GRASS.get());
        event.register((state, level, pos, tintIndex) -> {
            if (tintIndex != 0 || level == null || pos == null) {
                return -1;
            }
            return level.getBlockEntity(pos) instanceof com.reiko.cars.garage.GarageDoorBlockEntity panel ? FastColor.ARGB32.opaque(panel.color())
                    : state.getBlock() instanceof com.reiko.cars.garage.GarageDoorBlock door ? FastColor.ARGB32.opaque(door.style().defaultColor) : -1;
        }, com.reiko.cars.registry.ModBlocks.GARAGE_DOOR.get(), com.reiko.cars.registry.ModBlocks.ROLLER_SHUTTER.get());
    }

    /** Hands the driver's keys to their car before it ticks, and sends the horn and lock keys. */
    private static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        MachineControls.tick(minecraft);
        HandTools.tick(minecraft);
        com.reiko.cars.client.guide.FirstBuildHud.tick(minecraft);
        com.reiko.cars.client.badge.BadgeHands.tick(minecraft);
        com.reiko.cars.client.wrap.WrapHands.tick(minecraft);
        com.reiko.cars.client.stripe.StripeHands.tick(minecraft);
        com.reiko.cars.client.glass.GlazierHands.tick(minecraft);
        com.reiko.cars.client.custom.WeldingHud.tick(minecraft);
        com.reiko.cars.client.bodyshop.BodyHud.tick(minecraft);
        com.reiko.cars.client.care.CareHud.tick(minecraft);
        com.reiko.cars.client.service.ServiceHud.tick(minecraft);
        com.reiko.cars.client.custom.DriverControls.tick(minecraft);
        com.reiko.cars.client.assist.AssistKeys.tick(minecraft);
        com.reiko.cars.client.brakes.BrakeClient.tick(minecraft);
        while (com.reiko.cars.client.plan.PlannerScreen.KEY.consumeClick()) {
            if (player != null && minecraft.screen == null) {
                com.reiko.cars.client.plan.PlannerScreen.open(null);
            }
        }
        com.reiko.cars.client.wiring.WiringClient.tick(minecraft);
        com.reiko.cars.client.nitrous.NitrousClient.tick(minecraft);
        com.reiko.cars.client.dashboard.DashHands.tick(minecraft);
        com.reiko.cars.client.grips.GripHands.tick(minecraft);
        com.reiko.cars.client.dash.DashClient.tick(minecraft);
        com.reiko.cars.client.offroad.OffRoadKeys.tick(minecraft);
        com.reiko.cars.client.axles.AxleKeys.tick(minecraft);
        com.reiko.cars.client.climate.ClimateKeys.tick(minecraft);
        com.reiko.cars.client.crash.SeatBelts.tick(minecraft);
        com.reiko.cars.client.crash.Jolt.tick();
        com.reiko.cars.client.emergency.DutyKeys.tick(minecraft, SIREN);
        com.reiko.cars.client.farm.FarmKeys.tick(minecraft, HITCH);
        holdNitrous(minecraft);
        openJet(minecraft);
        if (minecraft.player != null && minecraft.player.tickCount % 4 == 0) {
            com.reiko.cars.client.custom.WildSound.start(minecraft);
        }
        if (player == null || !(player.getVehicle() instanceof CarEntity car)) {
            HORN.consumeClick();
            LOCK.consumeClick();
            HITCH.consumeClick();
            SIREN.consumeClick();
            SIGNAL_LEFT.consumeClick();
            SIGNAL_RIGHT.consumeClick();
            HAZARDS.consumeClick();
            RADIO.consumeClick();
            WINCH.consumeClick();
            JET.consumeClick();
            return;
        }
        if (car.getControllingPassenger() == player) {
            Input input = player.input;
            boolean typing = minecraft.screen != null;
            if (!com.reiko.cars.client.custom.DriverControls.steers(car, input, typing)) {
                car.setInput(!typing && input.up, !typing && input.down, !typing && input.left, !typing && input.right,
                        !typing && input.jumping);
            }
            float[] wear = car.takeWearReport();
            if (wear != null) {
                PacketDistributor.sendToServer(new CarWearPayload(wear[0], wear[1], wear[2], wear[3], wear[4]));
            }
        }
        while (HORN.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.HORN));
        }
        while (LOCK.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.TOGGLE_LOCK));
        }
        while (HITCH.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.HITCH));
        }
        while (SIREN.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.SIREN));
        }
        while (SIGNAL_LEFT.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.SIGNAL_LEFT));
        }
        while (SIGNAL_RIGHT.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.SIGNAL_RIGHT));
        }
        while (HAZARDS.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.HAZARDS));
        }
        while (RADIO.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.RADIO));
        }
        while (WINCH.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.WINCH));
        }
        while (JET.consumeClick()) {
            PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.JET));
        }
        tickTock(minecraft, car);
    }

    /** What the car we're driving was last told of the nitrous key: that it's up, or down, or down with no foot on the gas. */
    private static int nitrousHeld = CarActionPayload.NITROUS_OFF;

    /** Tells the server as the nitrous key goes down and comes up, at the wheel of a custom car with a bottle in it. */
    private static void holdNitrous(Minecraft minecraft) {
        boolean held = minecraft.player != null && minecraft.screen == null && NITROUS.isDown()
                && minecraft.player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car && car.getControllingPassenger() == minecraft.player
                && car.stats().nitrous > 0;
        int now = !held ? CarActionPayload.NITROUS_OFF : ((com.reiko.cars.custom.CustomCar) minecraft.player.getVehicle()).isOnThrottle() ? CarActionPayload.NITROUS_ON : CarActionPayload.NITROUS_PURGE;
        if (now != nitrousHeld) {
            nitrousHeld = now;
            if (minecraft.getConnection() != null) {
                PacketDistributor.sendToServer(new CarActionPayload(now));
            }
        }
    }

    /** Whether the car we're driving was last told its jet's throttle is open. */
    private static boolean jetOpen;

    /** Tells the server as its driver opens a lit jet's throttle, by holding forward, and lets it shut, for everyone else to see. */
    private static void openJet(Minecraft minecraft) {
        boolean open = minecraft.player != null && minecraft.player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car
                && car.getControllingPassenger() == minecraft.player && car.isJetLit() && car.isJetPushing();
        if (open != jetOpen) {
            jetOpen = open;
            if (minecraft.getConnection() != null) {
                PacketDistributor.sendToServer(new CarActionPayload(open ? CarActionPayload.JET_OPEN : CarActionPayload.JET_SHUT));
            }
        }
    }

    /** Whether the signal lamps of the car we're in were lit last tick, for the relay's tick and tock. */
    private static boolean wasLit;

    /** The signal relay clicking, heard inside the car: a tick as the lamps light, a tock as they go out. */
    private static void tickTock(Minecraft minecraft, CarEntity car) {
        boolean blinking = com.reiko.cars.car.CarSignals.blinking(car, true) || com.reiko.cars.car.CarSignals.blinking(car, false);
        boolean lit = blinking && com.reiko.cars.car.CarSignals.blinkOn(car);
        if (blinking && lit != wasLit && !car.alarmOn()) {
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                    (lit ? com.reiko.cars.registry.ModSounds.SIGNAL_TICK : com.reiko.cars.registry.ModSounds.SIGNAL_TOCK).get(), 1.0F, 0.35F));
        }
        wasLit = lit;
    }

    /** The engine sound playing for each nearby car. Weak keys, so cars that unload are forgotten. */
    private static final Map<CarEntity, EngineSound> ENGINES = new WeakHashMap<>();
    private static final Map<CarEntity, SirenSound> SIRENS = new WeakHashMap<>();
    private static final Map<net.minecraft.world.entity.player.Player, HoseSound> HOSES = new WeakHashMap<>();

    /** Starts the rush of water for everyone nearby spraying a fire hose. */
    private static void keepHosesGoing(Minecraft minecraft) {
        SoundManager sounds = minecraft.getSoundManager();
        HOSES.values().removeIf(sound -> sound.isStopped());
        for (net.minecraft.world.entity.player.Player player : minecraft.level.players()) {
            if (HoseSound.spraying(player) && player.distanceToSqr(minecraft.player) < 48.0 * 48.0) {
                HoseSound sound = HOSES.get(player);
                if (sound == null || !sounds.isActive(sound)) {
                    if (sound != null) {
                        sounds.stop(sound);
                    }
                    HoseSound fresh = new HoseSound(player);
                    HOSES.put(player, fresh);
                    sounds.play(fresh);
                }
            }
        }
    }

    /**
     * Once a second, gives every nearby car with its engine running an engine sound, and restarts any that the
     * sound engine dropped (it can, when too many sounds play at once).
     */
    /**
     * In third person, stands the camera far enough back to see the whole vehicle: a semi and its trailer are 15
     * blocks long, and the usual 4 blocks would put the camera inside the trailer. With a trailer, the camera goes back
     * past the trailer's back end, measured from where the trailer really is: a camper's tongue puts it well behind its
     * pickup.
     */
    private static void pullCameraBack(CalculateDetachedCameraDistanceEvent event) {
        Entity viewer = event.getCamera().getEntity();
        if (viewer.getRootVehicle() instanceof CarEntity car && car != viewer) {
            double reach = car.length() * 0.75 + 1.0;
            if (car.machine() != null) {
                // Far enough to see its arm too: an excavator's reaches eight blocks, a crane's boom twenty.
                reach = Math.max(reach, car.carType().isCrane() ? (car.machine().working() ? 16.0 : 8.0) : 8.0);
            }
            com.reiko.cars.trailer.TrailerEntity trailer = car.trailer();
            if (trailer != null) {
                double toMiddle = Math.hypot(trailer.getX() - viewer.getX(), trailer.getZ() - viewer.getZ());
                reach = Math.max(reach, toMiddle + trailer.trailerType().length / 2.0 + 2.0);
            }
            event.setDistance(Math.max(event.getDistance(), (float) reach));
        }
    }

    /** Riders drawn leaning with their motorcycle; their ids, so the pose is put back after. */
    private static final java.util.Set<Integer> LEANING = new java.util.HashSet<>();

    /** Tips a motorcycle's riders over with it, about the line where its wheels touch the ground. */
    private static void leanRider(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity rider = event.getEntity();
        if (rider.getVehicle() instanceof com.reiko.cars.custom.CustomCar car && !car.carType().isBike()) {
            if (car.duty().patients.is(rider)) {
                com.reiko.cars.client.emergency.PatientPose.lay(event, rider, car, LEANING);
            } else {
                com.reiko.cars.client.custom.DriverControls.tipRider(event, rider, car, LEANING);
            }
            return;
        }
        if (!(rider.getVehicle() instanceof CarEntity bike) || !bike.carType().isBike()) {
            com.reiko.cars.client.offroad.OffRoadView.tipRider(event, rider, LEANING);
            return;
        }
        float partialTick = event.getPartialTick();
        float lean = bike.lean(partialTick);
        if (lean == 0.0F && bike.wheelie(partialTick) == 0.0F) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        CarRenderer.leanWith(pose, bike, rider, partialTick);
        LEANING.add(rider.getId());
    }

    private static void unleanRider(RenderLivingEvent.Post<?, ?> event) {
        com.reiko.cars.client.custom.DriverControls.untip(event, event.getEntity());
        com.reiko.cars.client.emergency.PatientPose.done(event.getEntity());
        if (LEANING.remove(event.getEntity().getId())) {
            event.getPoseStack().popPose();
        }
    }

    /** In first person on a motorcycle, the view tilts a little as the bike leans. */
    private static void rollCamera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.getCameraType().isFirstPerson() && minecraft.player != null
                && minecraft.player.getVehicle() instanceof CarEntity bike && bike.carType().isBike()) {
            event.setRoll(event.getRoll() + bike.lean((float) event.getPartialTick()) * 0.6F);
        }
        com.reiko.cars.client.custom.DriverControls.tipCamera(minecraft, event);
        Boom.shakeCamera(minecraft, event);
        com.reiko.cars.client.service.ServiceClient.shakeCamera(minecraft, event);
        com.reiko.cars.client.crash.Jolt.shakeCamera(minecraft, event);
        com.reiko.cars.client.wheels.Shudder.shakeCamera(minecraft, event);
        com.reiko.cars.client.brakes.BrakeClient.shakeCamera(minecraft, event);
    }

    private static void keepEnginesRunning(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        if (minecraft.level.getGameTime() % 5 == 0) {
            keepSirensGoing(minecraft);
            RadioPlayer.tick(minecraft);
        }
        keepHosesGoing(minecraft);
        com.reiko.cars.client.emergency.SirenVoice.tick(minecraft);
        com.reiko.cars.client.emergency.GunJet.hear(minecraft);
        ToolSound.tick(minecraft);
        com.reiko.cars.client.workshop.ShopSound.tick(minecraft);
        com.reiko.cars.client.custom.SeamLines.tick(minecraft);
        com.reiko.cars.client.bodyshop.SpotMarks.tick(minecraft);
        com.reiko.cars.client.care.CareMarks.tick(minecraft);
        com.reiko.cars.client.service.ServiceClient.tick(minecraft);
        EngineSounds.tick(minecraft);
        com.reiko.cars.client.turbo.TurboWhine.tick(minecraft);
        com.reiko.cars.client.fuel.PumpHum.tick(minecraft);
        com.reiko.cars.client.cooling.FanHum.tick(minecraft);
        com.reiko.cars.client.electric.ElectricSounds.tick(minecraft);
        Boom.tick(minecraft);
        com.reiko.cars.client.interior.Cabin.tick(minecraft);
        if (minecraft.level.getGameTime() % 20 != 0) {
            return;
        }
        SoundManager sounds = minecraft.getSoundManager();
        ENGINES.values().removeIf(sound -> sound.isStopped());
        for (CarEntity car : minecraft.level.getEntitiesOfClass(CarEntity.class, minecraft.player.getBoundingBox().inflate(48.0))) {
            EngineSound sound = ENGINES.get(car);
            if (car instanceof com.reiko.cars.custom.CustomCar custom && EngineSounds.plays(custom)) { // it has a voice of its own
                if (sound != null) {
                    sounds.stop(sound);
                    ENGINES.remove(car);
                }
                continue;
            }
            if (car.isEngineRunning() && (sound == null || !sounds.isActive(sound))) {
                if (sound != null) {
                    sounds.stop(sound);
                }
                EngineSound fresh = new EngineSound(car);
                ENGINES.put(car, fresh);
                sounds.play(fresh);
            }
        }
    }

    private static final Map<CarEntity, AlarmSound> ALARMS = new WeakHashMap<>();

    /** Starts the siren of every police car and ambulance nearby that has its lights and siren on, and any alarm going off. */
    private static void keepSirensGoing(Minecraft minecraft) {
        SoundManager manager = minecraft.getSoundManager();
        ALARMS.values().removeIf(sound -> sound.isStopped());
        for (CarEntity car : minecraft.level.getEntitiesOfClass(CarEntity.class, minecraft.player.getBoundingBox().inflate(64.0), CarEntity::alarmOn)) {
            AlarmSound sound = ALARMS.get(car);
            if (sound == null || !manager.isActive(sound)) {
                if (sound != null) {
                    manager.stop(sound);
                }
                AlarmSound fresh = new AlarmSound(car);
                ALARMS.put(car, fresh);
                manager.play(fresh);
            }
        }
        SoundManager sounds = minecraft.getSoundManager();
        SIRENS.values().removeIf(sound -> sound.isStopped());
        for (CarEntity car : minecraft.level.getEntitiesOfClass(CarEntity.class, minecraft.player.getBoundingBox().inflate(64.0),
                car -> car.sirenOn() && !(car instanceof com.reiko.cars.custom.CustomCar))) { // (those have voices of their own)
            SirenSound sound = SIRENS.get(car);
            if (sound == null || !sounds.isActive(sound)) {
                if (sound != null) {
                    sounds.stop(sound);
                }
                SirenSound fresh = new SirenSound(car);
                SIRENS.put(car, fresh);
                sounds.play(fresh);
            }
        }
    }

    /** Whether the action bar message is drawn raised this frame. */
    private static boolean actionBarRaised;

    /**
     * While the dashboard's up, the action bar message (the ones cars send, and "Press Shift to Dismount") is drawn
     * a little higher, clear of the key hints over the dashboard.
     */
    private static void raiseActionBar(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getName().equals(VanillaGuiLayers.OVERLAY_MESSAGE) && minecraft.player != null
                && minecraft.player.getVehicle() instanceof CarEntity car && CarsClientConfig.showHud()
                && CarHud.fitsBesideHotbar(minecraft, event.getGuiGraphics().guiWidth())) {
            event.getGuiGraphics().pose().pushPose();
            event.getGuiGraphics().pose().translate(0.0F, -CarHud.actionBarRaise(minecraft, car), 0.0F);
            actionBarRaised = true;
        }
    }

    private static void lowerActionBar(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post event) {
        if (actionBarRaised && event.getName().equals(VanillaGuiLayers.OVERLAY_MESSAGE)) {
            event.getGuiGraphics().pose().popPose();
            actionBarRaised = false;
        }
    }
}
