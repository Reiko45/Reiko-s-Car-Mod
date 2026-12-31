package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.fare.FareMenu;
import com.reiko.cars.fare.FareService;
import com.reiko.cars.fare.FareSettingsMenu;
import com.reiko.cars.mail.MailService;
import com.reiko.cars.car.CarType;
import com.reiko.cars.sale.CarSaleMenu;
import com.reiko.cars.sale.DealershipMenu;
import com.reiko.cars.sale.SaleService;
import com.reiko.cars.parking.MeterService;
import com.reiko.cars.parking.ParkingMeterMenu;
import com.reiko.cars.toll.TollBoothMenu;
import com.reiko.cars.toll.TollMenu;
import com.reiko.cars.toll.TollService;
import com.reiko.cars.mail.MailboxMenu;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.trailer.TankerService;
import com.reiko.cars.trailer.TrailerEntity;
import com.reiko.cars.pump.GasPumpBlockEntity;
import com.reiko.cars.pump.PumpMenu;
import com.reiko.cars.pump.PumpService;
import com.reiko.cars.repair.RepairBenchMenu;
import com.reiko.cars.repair.RepairService;
import com.reiko.economy.network.ShopFeedback;
import com.reiko.economy.shop.ShopActionResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers the packets and handles them on the server. Replies to the pump screen go back through the economy
 * mod's shop feedback packet, which the pump screen (a shop screen) shows on its status line.
 */
@EventBusSubscriber(modid = ReikoCars.MODID)
public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private ModNetwork() {
    }

    @SubscribeEvent
    static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(PumpActionPayload.TYPE, PumpActionPayload.STREAM_CODEC, ModNetwork::handlePump);
        registrar.playToServer(ChargerActionPayload.TYPE, ChargerActionPayload.STREAM_CODEC, ModNetwork::handleCharger);
        registrar.playToServer(CarActionPayload.TYPE, CarActionPayload.STREAM_CODEC, ModNetwork::handleCar);
        registrar.playToServer(WaterGunPayload.TYPE, WaterGunPayload.STREAM_CODEC, ModNetwork::handleWaterGun);
        registrar.playToServer(OffRoadPayload.TYPE, OffRoadPayload.STREAM_CODEC, ModNetwork::handleOffRoad);
        registrar.playToServer(ClimatePayload.TYPE, ClimatePayload.STREAM_CODEC, ModNetwork::handleClimate);
        registrar.playToServer(GearboxPayload.TYPE, GearboxPayload.STREAM_CODEC, ModNetwork::handleGearbox);
        registrar.playToServer(AssistPayload.TYPE, AssistPayload.STREAM_CODEC, ModNetwork::handleAssist);
        registrar.playToServer(BrakeHeatPayload.TYPE, BrakeHeatPayload.STREAM_CODEC, ModNetwork::handleBrakeHeat);
        registrar.playToServer(BrakeMakingPayload.TYPE, BrakeMakingPayload.STREAM_CODEC, ModNetwork::handleBrakeMaking);
        registrar.playToServer(MufflerMakingPayload.TYPE, MufflerMakingPayload.STREAM_CODEC, ModNetwork::handleMufflerMaking);
        registrar.playToServer(HeaderMakingPayload.TYPE, HeaderMakingPayload.STREAM_CODEC, ModNetwork::handleHeaderMaking);
        registrar.playToServer(GripMakingPayload.TYPE, GripMakingPayload.STREAM_CODEC, ModNetwork::handleGripMaking);
        registrar.playToServer(SpringMakingPayload.TYPE, SpringMakingPayload.STREAM_CODEC, ModNetwork::handleSpringMaking);
        registrar.playToServer(ClicksPayload.TYPE, ClicksPayload.STREAM_CODEC, ModNetwork::handleClicks);
        registrar.playToServer(CastingPayload.TYPE, CastingPayload.STREAM_CODEC, ModNetwork::handleCasting);
        registrar.playToServer(BikePartMakingPayload.TYPE, BikePartMakingPayload.STREAM_CODEC, ModNetwork::handleBikePartMaking);
        registrar.playToServer(StancePayload.TYPE, StancePayload.STREAM_CODEC, ModNetwork::handleStance);
        registrar.playToServer(BodyHammerPayload.TYPE, BodyHammerPayload.STREAM_CODEC, ModNetwork::handleBodyHammer);
        registrar.playToServer(ServicePayload.TYPE, ServicePayload.STREAM_CODEC, ModNetwork::handleService);
        registrar.playToServer(CustomCarActionPayload.TYPE, CustomCarActionPayload.STREAM_CODEC, ModNetwork::handleCustomCar);
        registrar.playToServer(WiringPayload.TYPE, WiringPayload.STREAM_CODEC, ModNetwork::handleWiring);
        registrar.playToServer(DashMakingPayload.TYPE, DashMakingPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.dashboard.DashMenu menu) {
                menu.act(player, payload);
            }
        });
        registrar.playToServer(KeyMakingPayload.TYPE, KeyMakingPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.key.KeyMenu menu) {
                menu.act(player, payload);
            }
        });
        registrar.playToServer(ValetPayload.TYPE, ValetPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
                com.reiko.cars.key.ValetDesk.receive(player, payload);
            }
        });
        registrar.playToServer(KitMakingPayload.TYPE, KitMakingPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.bodykit.KitMenu menu) {
                menu.act(player, payload);
            }
        });
        registrar.playToServer(DashTouchPayload.TYPE, DashTouchPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car) {
                car.ownDash().touch(player, payload.index());
            }
        });
        registrar.playToServer(DashPayload.TYPE, DashPayload.STREAM_CODEC, ModNetwork::handleDash);
        registrar.playToServer(SecurityPayload.TYPE, SecurityPayload.STREAM_CODEC, ModNetwork::handleSecurity);
        registrar.playToServer(WinchHookPayload.TYPE, WinchHookPayload.STREAM_CODEC, ModNetwork::handleWinchHook);
        registrar.playToServer(CraneHookPayload.TYPE, CraneHookPayload.STREAM_CODEC, ModNetwork::handleCraneHook);
        registrar.playToServer(CollectionActionPayload.TYPE, CollectionActionPayload.STREAM_CODEC, ModNetwork::handleCollectionAction);
        registrar.playToServer(FirstBuildPayload.TYPE, FirstBuildPayload.STREAM_CODEC, ModNetwork::handleFirstBuild);
        registrar.playToServer(PlanPayload.TYPE, PlanPayload.STREAM_CODEC, ModNetwork::handlePlan);
        registrar.playToServer(BlueprintPayload.TYPE, BlueprintPayload.STREAM_CODEC, ModNetwork::handleBlueprint);
        registrar.playToServer(BadgeDesignPayload.TYPE, BadgeDesignPayload.STREAM_CODEC, ModNetwork::handleBadgeDesign);
        registrar.playToServer(BadgePlacePayload.TYPE, BadgePlacePayload.STREAM_CODEC, ModNetwork::handleBadgePlace);
        registrar.playToServer(WrapDesignPayload.TYPE, WrapDesignPayload.STREAM_CODEC, ModNetwork::handleWrapDesign);
        registrar.playToServer(WrapPlacePayload.TYPE, WrapPlacePayload.STREAM_CODEC, ModNetwork::handleWrapPlace);
        registrar.playToServer(StripePayload.TYPE, StripePayload.STREAM_CODEC, ModNetwork::handleStripe);
        registrar.playToServer(GlazePayload.TYPE, GlazePayload.STREAM_CODEC, ModNetwork::handleGlaze);
        registrar.playToServer(StripeDipPayload.TYPE, StripeDipPayload.STREAM_CODEC, ModNetwork::handleStripeDip);
        registrar.playToServer(EngineStandActionPayload.TYPE, EngineStandActionPayload.STREAM_CODEC, ModNetwork::handleEngineStand);
        registrar.playToServer(DynoActionPayload.TYPE, DynoActionPayload.STREAM_CODEC, ModNetwork::handleDyno);
        registrar.playToServer(AlignmentPayload.TYPE, AlignmentPayload.STREAM_CODEC, ModNetwork::handleAlignment);
        registrar.playToServer(GearCutPayload.TYPE, GearCutPayload.STREAM_CODEC, ModNetwork::handleGearCut);
        registrar.playToServer(TurboBenchPayload.TYPE, TurboBenchPayload.STREAM_CODEC, ModNetwork::handleTurboBench);
        registrar.playToServer(BlowerBenchPayload.TYPE, BlowerBenchPayload.STREAM_CODEC, ModNetwork::handleBlowerBench);
        registrar.playToServer(CoolingBenchPayload.TYPE, CoolingBenchPayload.STREAM_CODEC, ModNetwork::handleCoolingBench);
        registrar.playToServer(FuelBenchPayload.TYPE, FuelBenchPayload.STREAM_CODEC, ModNetwork::handleFuelBench);
        registrar.playToServer(NitrousBenchPayload.TYPE, NitrousBenchPayload.STREAM_CODEC, ModNetwork::handleNitrousBench);
        registrar.playToServer(NitrousKitPayload.TYPE, NitrousKitPayload.STREAM_CODEC, ModNetwork::handleNitrousKit);
        registrar.playToServer(JetKitPayload.TYPE, JetKitPayload.STREAM_CODEC, ModNetwork::handleJetKit);
        registrar.playToServer(TunePayload.TYPE, TunePayload.STREAM_CODEC, ModNetwork::handleTune);
        registrar.playToServer(MachiningPayload.TYPE, MachiningPayload.STREAM_CODEC, ModNetwork::handleMachining);
        registrar.playToServer(SheetWorkPayload.TYPE, SheetWorkPayload.STREAM_CODEC, ModNetwork::handleSheetWork);
        registrar.playToServer(FrameWorkPayload.TYPE, FrameWorkPayload.STREAM_CODEC, ModNetwork::handleFrameWork);
        registrar.playToServer(PlatingPayload.TYPE, PlatingPayload.STREAM_CODEC, ModNetwork::handlePlating);
        registrar.playToServer(CompositePayload.TYPE, CompositePayload.STREAM_CODEC, ModNetwork::handleComposite);
        registrar.playToServer(GlassMakingPayload.TYPE, GlassMakingPayload.STREAM_CODEC, ModNetwork::handleGlassMaking);
        registrar.playToServer(WheelMakingPayload.TYPE, WheelMakingPayload.STREAM_CODEC, ModNetwork::handleWheelMaking);
        registrar.playToServer(SewPayload.TYPE, SewPayload.STREAM_CODEC, ModNetwork::handleSewing);
        registrar.playToServer(PaintBoothPayload.TYPE, PaintBoothPayload.STREAM_CODEC, ModNetwork::handlePaintBooth);
        registrar.playToServer(MachineInputPayload.TYPE, MachineInputPayload.STREAM_CODEC, ModNetwork::handleMachine);
        registrar.playToServer(TrailerActionPayload.TYPE, TrailerActionPayload.STREAM_CODEC, ModNetwork::handleTrailer);
        registrar.playToServer(CarWearPayload.TYPE, CarWearPayload.STREAM_CODEC, ModNetwork::handleWear);
        registrar.playToServer(BeltPayload.TYPE, BeltPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                com.reiko.cars.crash.Occupants.buckle(player, payload.on());
            }
        });
        registrar.playToServer(TiresPayload.TYPE, TiresPayload.STREAM_CODEC, ModNetwork::handleTires);
        registrar.playToServer(RepairActionPayload.TYPE, RepairActionPayload.STREAM_CODEC, ModNetwork::handleRepair);
        registrar.playToServer(MailActionPayload.TYPE, MailActionPayload.STREAM_CODEC, ModNetwork::handleMail);
        registrar.playToServer(FareActionPayload.TYPE, FareActionPayload.STREAM_CODEC, ModNetwork::handleFare);
        registrar.playToServer(SaleActionPayload.TYPE, SaleActionPayload.STREAM_CODEC, ModNetwork::handleSale);
        registrar.playToServer(LotActionPayload.TYPE, LotActionPayload.STREAM_CODEC, ModNetwork::handleLot);
        registrar.playToServer(TuningActionPayload.TYPE, TuningActionPayload.STREAM_CODEC, ModNetwork::handleTuning);
        registrar.playToServer(MeterActionPayload.TYPE, MeterActionPayload.STREAM_CODEC, ModNetwork::handleMeter);
        registrar.playToServer(TollActionPayload.TYPE, TollActionPayload.STREAM_CODEC, ModNetwork::handleToll);
        registrar.playToServer(WashActionPayload.TYPE, WashActionPayload.STREAM_CODEC, ModNetwork::handleWash);
        registrar.playToServer(InsuranceActionPayload.TYPE, InsuranceActionPayload.STREAM_CODEC, ModNetwork::handleInsurance);
        registrar.playToServer(IceCreamActionPayload.TYPE, IceCreamActionPayload.STREAM_CODEC, ModNetwork::handleIceCream);
        registrar.playToServer(FoodTruckActionPayload.TYPE, FoodTruckActionPayload.STREAM_CODEC, ModNetwork::handleFoodTruck);
        registrar.playToServer(RoadSignActionPayload.TYPE, RoadSignActionPayload.STREAM_CODEC, ModNetwork::handleRoadSign);
        registrar.playToServer(GpsRequestPayload.TYPE, GpsRequestPayload.STREAM_CODEC, ModNetwork::handleGps);
        registrar.playToServer(BusStopActionPayload.TYPE, BusStopActionPayload.STREAM_CODEC, ModNetwork::handleBusStop);
        registrar.playToServer(GarageActionPayload.TYPE, GarageActionPayload.STREAM_CODEC, ModNetwork::handleGarage);
        // (Back to the client: kept in the GPS's inbox, for its screen and the minimap.)
        registrar.playToClient(GpsPlacesPayload.TYPE, GpsPlacesPayload.STREAM_CODEC,
                (payload, context) -> com.reiko.cars.gps.GpsInbox.receive(payload));
        registrar.playToClient(LogbookPayload.TYPE, LogbookPayload.STREAM_CODEC,
                (payload, context) -> com.reiko.cars.logbook.LogbookItem.openBook.accept(payload));
        registrar.playToClient(CollectionPayload.TYPE, CollectionPayload.STREAM_CODEC,
                (payload, context) -> com.reiko.cars.logbook.LogbookItem.openList.accept(payload));
        registrar.playToClient(CrashPayload.TYPE, CrashPayload.STREAM_CODEC, (payload, context) -> CrashPayload.felt.accept(payload));
        registrar.playToClient(RadarPayload.TYPE, RadarPayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.emergency.Radar.receive(payload));
        registrar.playToClient(PhonePayload.TYPE, PhonePayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.dash.DashInbox.phone.accept(payload));
        registrar.playToClient(PhoneTextPayload.TYPE, PhoneTextPayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.dash.DashInbox.text.accept(payload));
        registrar.playToClient(ContactsPayload.TYPE, ContactsPayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.dash.DashInbox.contacts.accept(payload));
        registrar.playToClient(PlacePayload.TYPE, PlacePayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.dash.DashInbox.place.accept(payload));
        registrar.playToClient(KeyCarsPayload.TYPE, KeyCarsPayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.key.KeyBenchNews.cars.accept(payload));
        registrar.playToClient(ValetsPayload.TYPE, ValetsPayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.key.KeyBenchNews.valets.accept(payload));
        registrar.playToClient(FobPayload.TYPE, FobPayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.security.SecurityInbox.fob.accept(payload));
        registrar.playToClient(LockPickPayload.TYPE, LockPickPayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.security.SecurityInbox.lock.accept(payload));
        registrar.playToClient(HotwirePayload.TYPE, HotwirePayload.STREAM_CODEC, (payload, context) -> com.reiko.cars.security.SecurityInbox.wires.accept(payload));
        registrar.playToClient(GpsCarsPayload.TYPE, GpsCarsPayload.STREAM_CODEC,
                (payload, context) -> com.reiko.cars.gps.GpsInbox.receive(payload));
        registrar.playToServer(SeatMakingPayload.TYPE, SeatMakingPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.seats.SeatMenu menu) {
                menu.act(player, payload);
            }
        });
        registrar.playToServer(CageMakingPayload.TYPE, CageMakingPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.cage.CageMenu menu) {
                menu.act(player, payload);
            }
        });
        registrar.playToServer(BoxMakingPayload.TYPE, BoxMakingPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.speaker.BoxMenu menu) {
                menu.act(player, payload);
            }
        });
        registrar.playToServer(HandBenchPayload.TYPE, HandBenchPayload.STREAM_CODEC, ModNetwork::handleHandBench);
    }

    private static void handleBusStop(BusStopActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof com.reiko.cars.bus.BusStopMenu menu)
                || menu.containerId != payload.containerId() || !menu.stillValid(player) || menu.stop() == null) {
            return;
        }
        int[] numbers = payload.numbers().stream().mapToInt(Integer::intValue).toArray();
        ShopActionResult result = com.reiko.cars.bus.BusStopService.configure(player, menu.stop(), payload.name(), numbers);
        if (result.success()) {
            com.reiko.cars.bus.BusStopMenu.open(player, menu.stop()); // reopen with the new settings
        }
        ShopFeedback.send(player, result);
    }

    private static void handleGarage(GarageActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.containerMenu.containerId != payload.containerId()
                || !player.containerMenu.stillValid(player)) {
            return;
        }
        if (payload.action() == GarageActionPayload.PAY && player.containerMenu instanceof com.reiko.cars.garage.ParkingMenu menu) {
            int option = menu.leaving() ? com.reiko.cars.garage.ParkingService.LEAVE : payload.option();
            ShopActionResult result = com.reiko.cars.garage.ParkingService.pay(player, menu.anchor(), option, payload.expected(), payload.payment());
            if (result.success()) {
                player.closeContainer();
                player.displayClientMessage(result.message(), true);
            } else {
                ShopFeedback.send(player, result);
            }
        } else if (player.containerMenu instanceof com.reiko.cars.garage.GarageMenu menu) {
            com.reiko.cars.garage.GarageDoorBlockEntity door = menu.door(player);
            if (door == null) {
                player.closeContainer();
                return;
            }
            ShopActionResult result;
            if (payload.action() == GarageActionPayload.SAVE) {
                result = com.reiko.cars.garage.ParkingService.save(player, door, payload.name(), payload.flags(), payload.hour(), payload.day());
            } else if (payload.action() == GarageActionPayload.RESET) {
                result = com.reiko.cars.garage.ParkingService.resetRemotes(player, door);
            } else {
                return;
            }
            if (result.success()) {
                com.reiko.cars.garage.GarageMenu.open(player, door); // reopen with the new settings
            }
            ShopFeedback.send(player, result);
        }
    }

    private static void handleGps(GpsRequestPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            com.reiko.cars.gps.GpsService.handle(player, payload);
        }
    }

    private static void handleWear(CarWearPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.getVehicle() instanceof CarEntity car)
                || !Float.isFinite(payload.braked()) || !Float.isFinite(payload.skidded()) || !Float.isFinite(payload.impact())
                || !Float.isFinite(payload.angle()) || !Float.isFinite(payload.coasted())) {
            return;
        }
        car.applyWearReport(player, Math.max(0.0F, payload.braked()), Math.max(0.0F, payload.skidded()), Math.max(0.0F, payload.impact()),
                payload.angle());
        car.applyCoasting(player, payload.coasted());
    }

    private static void handleTires(TiresPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == player) {
            car.setTires(payload.tires());
        }
    }

    private static void handleMeter(MeterActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof ParkingMeterMenu menu)
                || menu.containerId != payload.containerId() || !menu.stillValid(player) || menu.meter() == null) {
            return;
        }
        ShopActionResult result;
        if (payload.action() == MeterActionPayload.PAY) {
            result = MeterService.pay(player, menu.meter(), payload.minutes(), payload.expected(), payload.payment());
        } else {
            result = MeterService.setPrices(player, menu.meter(), payload.rate(), payload.fine());
            if (result.success()) {
                ParkingMeterMenu.open(player, menu.meter()); // reopen to show the new prices
            }
        }
        menu.refresh();
        ShopFeedback.send(player, result);
    }

    private static void handleToll(TollActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.containerMenu.containerId != payload.containerId()
                || !player.containerMenu.stillValid(player)) {
            return;
        }
        if (payload.action() == TollActionPayload.PAY && player.containerMenu instanceof TollMenu menu) {
            ShopActionResult result = TollService.pay(player, menu.pole(), menu.booth(), payload.expected(), payload.payment());
            if (result.success()) {
                player.closeContainer();
                player.displayClientMessage(result.message(), true);
            } else {
                ShopFeedback.send(player, result);
            }
        } else if (payload.action() == TollActionPayload.SET && player.containerMenu instanceof TollBoothMenu menu && menu.booth() != null) {
            ShopActionResult result = TollService.setToll(player, menu.booth(), payload.text());
            if (result.success()) {
                TollBoothMenu.open(player, menu.booth());
            }
            ShopFeedback.send(player, result);
        }
    }

    private static void handleWash(WashActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.containerMenu.containerId != payload.containerId()
                || !player.containerMenu.stillValid(player)) {
            return;
        }
        if (payload.action() == WashActionPayload.PAY && player.containerMenu instanceof com.reiko.cars.wash.WashPayMenu menu) {
            ShopActionResult result = menu.kind() == com.reiko.cars.wash.WashOwnerMenu.BAY
                    ? com.reiko.cars.wash.WashBayService.pay(player, menu.pos(), payload.expected(), payload.payment())
                    : com.reiko.cars.wash.CarWashService.pay(player, menu.pos(), payload.expected(), payload.payment());
            if (result.success()) {
                player.closeContainer();
                player.displayClientMessage(result.message(), true);
            } else {
                ShopFeedback.send(player, result);
            }
        } else if (payload.action() == WashActionPayload.SET && player.containerMenu instanceof com.reiko.cars.wash.WashOwnerMenu menu && menu.wash() != null) {
            ShopActionResult result = com.reiko.cars.wash.CarWashService.setPrice(player, menu.wash(), payload.text());
            if (result.success()) {
                com.reiko.cars.wash.WashOwnerMenu.open(player, menu.wash(), menu.kind());
            }
            ShopFeedback.send(player, result);
        }
    }

    private static void handleInsurance(InsuranceActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof com.reiko.cars.insurance.InsuranceMenu menu)
                || menu.containerId != payload.containerId() || !menu.stillValid(player) || menu.office() == null) {
            return;
        }
        ShopActionResult result;
        if (payload.action() == InsuranceActionPayload.BUY) {
            result = com.reiko.cars.insurance.InsuranceService.buy(player, menu.office(), menu.selected(), payload.expected(), payload.payment());
        } else {
            result = com.reiko.cars.insurance.InsuranceService.setTerms(player, menu.office(), payload.premium(), payload.deductible(), payload.limit());
            if (result.success()) {
                com.reiko.cars.insurance.InsuranceMenu.open(player, menu.office()); // reopen to show the new terms
            }
        }
        menu.refresh();
        ShopFeedback.send(player, result);
    }

    private static void handleRoadSign(RoadSignActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof com.reiko.cars.traffic.RoadSignMenu menu)
                || menu.containerId != payload.containerId() || !menu.stillValid(player) || menu.sign() == null) {
            return;
        }
        ShopActionResult result = com.reiko.cars.traffic.RoadSignService.set(player, menu.sign(), payload.fine(), payload.limit(), payload.kmh());
        if (result.success()) {
            com.reiko.cars.traffic.RoadSignMenu.open(player, menu.sign()); // reopen with the new settings
        }
        ShopFeedback.send(player, result);
    }

    private static void handleIceCream(IceCreamActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof com.reiko.cars.icecream.IceCreamMenu menu)
                || menu.containerId != payload.containerId() || !menu.stillValid(player) || menu.truck() == null || menu.selected() == null) {
            return;
        }
        ShopActionResult result = payload.action() == IceCreamActionPayload.BUY
                ? com.reiko.cars.icecream.IceCreamService.buy(player, menu.truck(), menu.selected(), payload.expected(), payload.payment())
                : com.reiko.cars.icecream.IceCreamService.setPrice(player, menu.truck(), menu.selected(), payload.text());
        menu.refresh();
        ShopFeedback.send(player, result);
    }

    private static void handleFoodTruck(FoodTruckActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof com.reiko.cars.home.CounterMenu menu)
                || menu.containerId != payload.containerId() || !menu.stillValid(player) || menu.car() == null) {
            return;
        }
        ShopFeedback.send(player, payload.index() == FoodTruckActionPayload.PRICE
                ? com.reiko.cars.home.FoodTruckService.price(player, menu.car(), payload.item(), payload.text())
                : com.reiko.cars.home.FoodTruckService.buy(player, menu.car(), payload.index(), payload.item(), payload.expected(), payload.payment()));
    }

    private static void handleTuning(TuningActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof com.reiko.cars.tuning.TuningBenchMenu menu)
                || menu.containerId != payload.containerId() || !menu.stillValid(player) || menu.bench() == null) {
            return;
        }
        com.reiko.cars.tuning.TuningKit[] kits = com.reiko.cars.tuning.TuningKit.values();
        ShopActionResult result = switch (payload.action()) {
            case TuningActionPayload.FIT -> payload.value() < 0 || payload.value() >= kits.length ? null
                    : com.reiko.cars.tuning.TuningService.fitOwn(player, menu.bench(), menu.target(), kits[payload.value()]);
            case TuningActionPayload.BUY -> com.reiko.cars.tuning.TuningService.buy(player, menu.bench(), menu.target(), payload.value(),
                    payload.expected(), payload.payment());
            case TuningActionPayload.SET_PRICE -> {
                if (payload.value() < 0 || payload.value() >= kits.length) {
                    yield null;
                }
                ShopActionResult set = com.reiko.cars.tuning.TuningService.setPrice(player, menu.bench(), kits[payload.value()], payload.text());
                if (set.success()) {
                    com.reiko.cars.tuning.TuningBenchMenu.open(player, menu.bench()); // reopen to show the new price
                }
                yield set;
            }
            case TuningActionPayload.LIVERY -> {
                yield com.reiko.cars.tuning.TuningService.setLivery(player, menu.bench(), menu.target(),
                        com.reiko.cars.tuning.Livery.unpack(payload.value()));
            }
            default -> null;
        };
        if (result != null) {
            if (player.containerMenu instanceof com.reiko.cars.tuning.TuningBenchMenu open) {
                open.refresh();
            }
            ShopFeedback.send(player, result);
        }
    }

    private static void handleLot(LotActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.containerMenu.containerId != payload.containerId()
                || !player.containerMenu.stillValid(player)) {
            return;
        }
        Component nothing = Component.translatable("sale.reikocars.nothing_picked");
        if (player.containerMenu instanceof com.reiko.cars.impound.ImpoundMenu menu && menu.office() != null) {
            CarEntity car = menu.selected();
            ShopActionResult result = switch (payload.action()) {
                case LotActionPayload.RELEASE -> car == null ? ShopActionResult.fail(nothing)
                        : com.reiko.cars.impound.ImpoundService.release(player, menu.office(), car, payload.expected(), payload.payment());
                case LotActionPayload.RELEASE_FREE -> car == null ? ShopActionResult.fail(nothing)
                        : com.reiko.cars.impound.ImpoundService.releaseFree(player, menu.office(), car);
                case LotActionPayload.SET_FEE -> {
                    ShopActionResult set = com.reiko.cars.impound.ImpoundService.setFee(player, menu.office(), payload.text());
                    if (set.success()) {
                        com.reiko.cars.impound.ImpoundMenu.open(player, menu.office()); // reopen to show the new fee
                    }
                    yield set;
                }
                default -> null;
            };
            if (result != null) {
                if (player.containerMenu instanceof com.reiko.cars.impound.ImpoundMenu open) {
                    open.refresh();
                }
                ShopFeedback.send(player, result);
            }
            return;
        }
        if (player.containerMenu instanceof com.reiko.cars.racing.RaceControlMenu menu && menu.control() != null) {
            com.reiko.cars.racing.RaceControlBlockEntity control = menu.control();
            ShopActionResult result = switch (payload.action()) {
                case LotActionPayload.RACE_ENTER -> com.reiko.cars.racing.RaceService.enter(player, control, payload.expected(), payload.payment());
                case LotActionPayload.RACE_LEAVE -> com.reiko.cars.racing.RaceService.leave(player, control);
                case LotActionPayload.RACE_START -> com.reiko.cars.racing.RaceService.start(player, control);
                case LotActionPayload.RACE_CANCEL -> com.reiko.cars.racing.RaceService.cancel(player, control);
                case LotActionPayload.RACE_TRIAL -> {
                    ShopActionResult started = com.reiko.cars.racing.RaceService.trial(player, control);
                    if (started.success()) {
                        player.closeContainer();
                        player.sendSystemMessage(started.message());
                        yield null;
                    }
                    yield started;
                }
                case LotActionPayload.RACE_END_TRIAL -> {
                    com.reiko.cars.racing.RaceService.endTrial(player.server, player.getUUID());
                    yield ShopActionResult.ok(net.minecraft.network.chat.Component.translatable("race.reikocars.trial_ended"));
                }
                case LotActionPayload.RACE_SET_LAPS -> com.reiko.cars.racing.RaceService.setLaps(player, control, payload.text());
                case LotActionPayload.RACE_SET_FEE -> com.reiko.cars.racing.RaceService.setFee(player, control, payload.text());
                case LotActionPayload.RACE_SET_CUT -> com.reiko.cars.racing.RaceService.setCut(player, control, payload.text());
                default -> null;
            };
            if (result != null) {
                if (result.success() && payload.action() != LotActionPayload.RACE_START) {
                    com.reiko.cars.racing.RaceControlMenu.open(player, control); // reopen to show who's in, or the new settings
                }
                if (player.containerMenu instanceof com.reiko.cars.racing.RaceControlMenu open) {
                    open.refresh();
                }
                ShopFeedback.send(player, result);
            }
            return;
        }
        if (player.containerMenu instanceof com.reiko.cars.dmv.DmvMenu menu && menu.dmv() != null) {
            com.reiko.cars.dmv.DmvOfficeBlockEntity dmv = menu.dmv();
            ShopActionResult result = switch (payload.action()) {
                case LotActionPayload.TAKE_TEST -> {
                    ShopActionResult started = com.reiko.cars.dmv.DmvService.takeTest(player, dmv, payload.expected(), payload.payment());
                    if (started.success()) {
                        player.closeContainer();
                        player.sendSystemMessage(started.message());
                        yield null;
                    }
                    yield started;
                }
                case LotActionPayload.REPLACE_LICENSE -> com.reiko.cars.dmv.DmvService.replace(player, dmv, payload.expected(), payload.payment());
                case LotActionPayload.BUY_PLATE -> com.reiko.cars.dmv.DmvService.buyPlate(player, dmv, menu.selected(), payload.text(),
                        payload.expected(), payload.payment());
                case LotActionPayload.SET_DMV_FEE -> {
                    ShopActionResult set = com.reiko.cars.dmv.DmvService.setFee(player, dmv, payload.value(), payload.text());
                    if (set.success()) {
                        com.reiko.cars.dmv.DmvMenu.open(player, dmv); // reopen to show the new fee
                    }
                    yield set;
                }
                default -> null;
            };
            if (result != null) {
                if (player.containerMenu instanceof com.reiko.cars.dmv.DmvMenu open) {
                    open.refresh();
                }
                ShopFeedback.send(player, result);
            }
            return;
        }
        if (player.containerMenu instanceof com.reiko.cars.rental.RentalMenu menu && menu.desk() != null) {
            CarEntity car = menu.selected();
            ShopActionResult result = switch (payload.action()) {
                case LotActionPayload.RENT -> car == null ? ShopActionResult.fail(nothing)
                        : com.reiko.cars.rental.RentalService.rent(player, menu.desk(), car, payload.value(), payload.expected(), payload.payment());
                case LotActionPayload.SET_RENT -> {
                    if (payload.value() < 0 || payload.value() >= CarType.PRESETS.length) {
                        yield ShopActionResult.fail(Component.literal("?"));
                    }
                    ShopActionResult set = com.reiko.cars.rental.RentalService.setPrice(player, menu.desk(), CarType.PRESETS[payload.value()],
                            payload.text());
                    if (set.success()) {
                        com.reiko.cars.rental.RentalMenu.open(player, menu.desk()); // reopen so the screen shows the new prices
                    }
                    yield set;
                }
                default -> null;
            };
            if (result != null) {
                if (result.success() && payload.action() == LotActionPayload.RENT) {
                    player.closeContainer();
                    player.sendSystemMessage(result.message());
                    return;
                }
                if (player.containerMenu instanceof com.reiko.cars.rental.RentalMenu open) {
                    open.refresh();
                }
                ShopFeedback.send(player, result);
            }
        }
    }

    private static void handleSale(SaleActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.containerMenu.containerId != payload.containerId()
                || !player.containerMenu.stillValid(player)) {
            return;
        }
        if (player.containerMenu instanceof CarSaleMenu menu && menu.car() != null) {
            CarEntity car = menu.car();
            switch (payload.action()) {
                case SaleActionPayload.BUY, SaleActionPayload.FINANCE -> {
                    ShopActionResult result = SaleService.buy(player, car, payload.expected(), payload.payment(),
                            payload.action() == SaleActionPayload.FINANCE);
                    if (result.success()) {
                        player.closeContainer();
                        player.sendSystemMessage(result.message());
                    } else {
                        ShopFeedback.send(player, result);
                    }
                }
                case SaleActionPayload.SET_PRICE, SaleActionPayload.OFF_SALE -> {
                    ShopActionResult result = payload.action() == SaleActionPayload.SET_PRICE
                            ? SaleService.setPrice(player, car, payload.text()) : SaleService.takeOffSale(player, car);
                    if (result.success()) {
                        CarSaleMenu.open(player, car); // reopen to show it
                    }
                    ShopFeedback.send(player, result);
                }
                default -> {
                }
            }
            return;
        }
        if (!(player.containerMenu instanceof DealershipMenu menu) || menu.lot() == null) {
            return;
        }
        CarEntity car = menu.selected();
        ShopActionResult result = switch (payload.action()) {
            case SaleActionPayload.OPEN_BUY -> {
                if (car != null && car.isForSale()) {
                    CarSaleMenu.open(player, car);
                    yield null;
                }
                yield ShopActionResult.fail(Component.translatable("sale.reikocars.nothing_picked"));
            }
            case SaleActionPayload.TRADE_IN -> car == null ? ShopActionResult.fail(Component.translatable("sale.reikocars.nothing_picked"))
                    : SaleService.tradeIn(player, menu.lot(), car, payload.expected());
            case SaleActionPayload.PAY_OFF -> car == null ? ShopActionResult.fail(Component.translatable("sale.reikocars.nothing_picked"))
                    : com.reiko.cars.finance.LoanService.payOff(player, car);
            case SaleActionPayload.SET_PRICE -> car == null ? ShopActionResult.fail(Component.translatable("sale.reikocars.nothing_picked"))
                    : SaleService.setPrice(player, car, payload.text());
            case SaleActionPayload.OFF_SALE -> car == null ? ShopActionResult.fail(Component.translatable("sale.reikocars.nothing_picked"))
                    : SaleService.takeOffSale(player, car);
            case SaleActionPayload.SET_OFFER -> {
                if (payload.carType() < 0 || payload.carType() >= CarType.PRESETS.length) {
                    yield ShopActionResult.fail(Component.literal("?"));
                }
                ShopActionResult set = SaleService.setOffer(player, menu.lot(), CarType.PRESETS[payload.carType()], payload.text());
                if (set.success()) {
                    DealershipMenu.open(player, menu.lot()); // reopen so the screen shows the new offers
                }
                yield set;
            }
            case SaleActionPayload.SET_CUSTOM_OFFER -> {
                ShopActionResult set = SaleService.setCustomPercent(player, menu.lot(), payload.text());
                if (set.success()) {
                    DealershipMenu.open(player, menu.lot());
                }
                yield set;
            }
            default -> ShopActionResult.fail(Component.literal("?"));
        };
        menu.refresh();
        if (result != null) {
            ShopFeedback.send(player, result);
        }
    }

    private static void handleFare(FareActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.containerMenu.containerId != payload.containerId()
                || !player.containerMenu.stillValid(player)) {
            return;
        }
        if (payload.action() == FareActionPayload.PAY && player.containerMenu instanceof FareMenu menu && menu.bus() != null) {
            ShopActionResult result = FareService.payBusFare(player, menu.bus(), payload.expected(), payload.payment());
            if (result.success()) {
                player.closeContainer();
                player.displayClientMessage(result.message(), true);
            } else {
                ShopFeedback.send(player, result);
            }
        } else if (payload.action() == FareActionPayload.SET && player.containerMenu instanceof FareSettingsMenu menu && menu.car() != null) {
            ShopFeedback.send(player, FareService.setFares(player, menu.car(), payload.start(), payload.per100()));
        }
    }

    private static void handleMail(MailActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || !(player.containerMenu instanceof MailboxMenu menu)
                || menu.containerId != payload.containerId()
                || !menu.stillValid(player)) {
            return;
        }
        ShopFeedback.send(player, MailService.send(player, menu, payload.recipient(), payload.expectedPostage(), payload.payment()));
    }

    private static void handleRepair(RepairActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || !(player.containerMenu instanceof RepairBenchMenu menu)
                || menu.containerId != payload.containerId()
                || !menu.stillValid(player)) {
            return;
        }
        com.reiko.cars.repair.RepairShop bench = menu.bench();
        if (bench == null) {
            return;
        }
        ShopActionResult result = switch (payload.action()) {
            case RepairActionPayload.FIT -> RepairService.fitOwn(player, bench, menu.target(), payload.parts());
            case RepairActionPayload.BUY -> RepairService.buy(player, bench, menu.target(), payload.parts(), payload.expectedTotal(), payload.payment());
            case RepairActionPayload.SET_PRICE -> {
                ShopActionResult set = RepairService.setPrice(player, bench, payload.parts(), payload.priceText());
                if (set.success()) {
                    RepairBenchMenu.open(player, bench); // reopen so the screen shows the new price
                }
                yield set;
            }
            default -> ShopActionResult.fail(Component.literal("?"));
        };
        menu.refresh();
        ShopFeedback.send(player, result);
    }

    private static void handlePump(PumpActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || !(player.containerMenu instanceof PumpMenu menu)
                || menu.containerId != payload.containerId()
                || !menu.stillValid(player)) {
            return;
        }
        GasPumpBlockEntity pump = menu.pump();
        if (pump == null) {
            return;
        }
        ShopActionResult result = switch (payload.action()) {
            case PumpActionPayload.FILL -> PumpService.fill(player, pump, menu.car(), payload.millibuckets(),
                    payload.expectedPrice(), payload.payment());
            case PumpActionPayload.FILL_BUCKETS -> PumpService.fillBuckets(player, pump, payload.millibuckets(), payload.expectedPrice(),
                    payload.payment());
            case PumpActionPayload.SET_PRICE -> {
                ShopActionResult set = PumpService.setPrice(player, pump, payload.priceText());
                if (set.success()) {
                    PumpMenu.open(player, pump); // reopen so the screen shows the new price
                }
                yield set;
            }
            default -> ShopActionResult.fail(Component.literal("?"));
        };
        ShopFeedback.send(player, result);
    }

    private static void handleCharger(ChargerActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || !(player.containerMenu instanceof com.reiko.cars.charge.ChargerMenu menu)
                || menu.containerId != payload.containerId()
                || !menu.stillValid(player)
                || menu.station() == null) {
            return;
        }
        com.reiko.cars.charge.ChargingStationBlockEntity station = menu.station();
        ShopActionResult result = switch (payload.action()) {
            case ChargerActionPayload.CHARGE -> com.reiko.cars.charge.ChargerService.charge(player, station, menu.car(),
                    Math.max(0, payload.mj()), payload.expectedPrice(), payload.payment());
            case ChargerActionPayload.SET_PRICE -> {
                ShopActionResult set = com.reiko.cars.charge.ChargerService.setPrice(player, station, payload.priceText());
                if (set.success()) {
                    com.reiko.cars.charge.ChargerMenu.open(player, station); // reopen so the screen shows the new price
                }
                yield set;
            }
            default -> ShopActionResult.fail(Component.literal("?"));
        };
        menu.refresh();
        ShopFeedback.send(player, result);
    }

    private static void handleWinchHook(WinchHookPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.level().getEntity(payload.truckId()) instanceof com.reiko.cars.custom.CustomCar truck) {
            net.minecraft.world.entity.Entity vehicle = payload.onBlock() ? null : player.level().getEntity(payload.vehicleId());
            if (payload.onBlock() || vehicle != null) {
                truck.winch().hook(player, vehicle, payload.block(), payload.at());
            }
        }
    }

    private static void handleCraneHook(CraneHookPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.level().getEntity(payload.truckId()) instanceof com.reiko.cars.custom.CustomCar truck) {
            net.minecraft.world.entity.Entity vehicle = payload.onBlock() ? null : player.level().getEntity(payload.vehicleId());
            if (payload.onBlock() || vehicle != null) {
                truck.workshop().crane.hook(player, vehicle, payload.block(), payload.whole());
            }
        }
    }

    private static void handleCar(CarActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !(player.getVehicle() instanceof CarEntity car)) {
            return;
        }
        switch (payload.action()) {
            case CarActionPayload.HORN -> {
                if (car.getControllingPassenger() == player && !(car instanceof com.reiko.cars.custom.CustomCar custom && custom.duty().changeTune(player))) {
                    car.honk();
                }
            }
            case CarActionPayload.TOGGLE_LOCK -> {
                if (!car.toggleLock(player)) {
                    player.displayClientMessage(Component.translatable("car.reikocars.not_yours", car.ownerName()), true);
                }
            }
            case CarActionPayload.HITCH -> Hitching.use(player);
            case CarActionPayload.LET_GO -> Hitching.letGo(player);
            case CarActionPayload.STEER_MODE, CarActionPayload.LIFT_AXLES -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    if (payload.action() == CarActionPayload.STEER_MODE) {
                        custom.nextSteerMode(player);
                    } else {
                        custom.liftAxles(player);
                    }
                }
            }
            case CarActionPayload.FRONT_TOOL, CarActionPayload.TIP_OUT, CarActionPayload.DECK, CarActionPayload.UNLOAD, CarActionPayload.GUIDE -> {
                if (car instanceof com.reiko.cars.custom.CustomCar tractor && tractor.gear().isFarm() && car.getControllingPassenger() == player) {
                    com.reiko.cars.farm.FarmGear gear = tractor.gear();
                    switch (payload.action()) {
                        case CarActionPayload.FRONT_TOOL -> gear.moveFront(player);
                        case CarActionPayload.TIP_OUT -> gear.tip(player);
                        case CarActionPayload.DECK -> gear.moveDeck(player);
                        case CarActionPayload.UNLOAD -> gear.unload(player);
                        default -> gear.guide(player);
                    }
                } else if (payload.action() == CarActionPayload.UNLOAD && car.getControllingPassenger() == player
                        && car.trailer() instanceof com.reiko.cars.custom.CustomTrailer wagon && wagon.trailerType().isImplement()) {
                    wagon.implement().unload(player);
                }
            }
            case CarActionPayload.SIREN -> com.reiko.cars.car.WorkVehicles.toggleSiren(player, car);
            case CarActionPayload.SIGNAL_LEFT -> com.reiko.cars.car.CarSignals.toggle(player, car, com.reiko.cars.car.CarSignals.LEFT);
            case CarActionPayload.SIGNAL_RIGHT -> com.reiko.cars.car.CarSignals.toggle(player, car, com.reiko.cars.car.CarSignals.RIGHT);
            case CarActionPayload.HAZARDS -> com.reiko.cars.car.CarSignals.toggle(player, car, com.reiko.cars.car.CarSignals.HAZARDS);
            case CarActionPayload.RADIO -> com.reiko.cars.radio.RadioMenu.open(player, car);
            case CarActionPayload.NITROUS_ON, CarActionPayload.NITROUS_OFF, CarActionPayload.NITROUS_PURGE -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    if (payload.action() == CarActionPayload.NITROUS_PURGE) {
                        custom.purgeNitrous();
                    } else {
                        custom.holdNitrous(payload.action() == CarActionPayload.NITROUS_ON);
                    }
                }
            }
            case CarActionPayload.WINCH -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    custom.winch().key(player);
                }
            }
            case CarActionPayload.JET, CarActionPayload.JET_OPEN, CarActionPayload.JET_SHUT -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    if (payload.action() == CarActionPayload.JET) {
                        custom.jetKey(player);
                    } else {
                        custom.pushJet(payload.action() == CarActionPayload.JET_OPEN);
                    }
                }
            }
            case CarActionPayload.REV_ON, CarActionPayload.REV_OFF -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    custom.setRevving(player, payload.action() == CarActionPayload.REV_ON);
                }
            }
            case CarActionPayload.GAS_ON, CarActionPayload.GAS_OFF, CarActionPayload.DRIVE_MODE, CarActionPayload.REGEN_MORE, CarActionPayload.REGEN_LESS -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    com.reiko.cars.electric.ElectricDrive drive = custom.electricDrive();
                    switch (payload.action()) {
                        case CarActionPayload.GAS_ON, CarActionPayload.GAS_OFF -> drive.setPedal(payload.action() == CarActionPayload.GAS_ON);
                        case CarActionPayload.DRIVE_MODE -> drive.nextMode(player);
                        default -> drive.changeBraking(player, payload.action() == CarActionPayload.REGEN_MORE ? 1 : -1);
                    }
                }
            }
            case CarActionPayload.VALVE -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    custom.turnValve(player);
                }
            }
            case CarActionPayload.DOOR, CarActionPayload.TOP, CarActionPayload.LIGHTS, CarActionPayload.WINK, CarActionPayload.WING,
                    CarActionPayload.FLAP_UP, CarActionPayload.FLAP_DOWN -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom) {
                    com.reiko.cars.custom.OpenState open = custom.openings();
                    switch (payload.action()) {
                        case CarActionPayload.DOOR -> open.door(player);
                        case CarActionPayload.TOP -> open.key(player, com.reiko.cars.custom.Leaf.Opens.TOP);
                        case CarActionPayload.WING -> open.key(player, com.reiko.cars.custom.Leaf.Opens.WING);
                        case CarActionPayload.WINK -> open.wink(player);
                        case CarActionPayload.FLAP_UP, CarActionPayload.FLAP_DOWN -> open.flap(player, payload.action() == CarActionPayload.FLAP_UP);
                        default -> open.key(player, com.reiko.cars.custom.Leaf.Opens.LIGHT_L);
                    }
                }
            }
            case CarActionPayload.SIREN_HOLD, CarActionPayload.SIREN_LET_GO -> {
                if (car instanceof com.reiko.cars.custom.CustomCar custom && car.getControllingPassenger() == player) {
                    if (payload.action() == CarActionPayload.SIREN_HOLD) {
                        custom.duty().hold(player);
                    } else {
                        custom.duty().letGo();
                    }
                }
            }
            case CarActionPayload.WHEELIE -> {
                if (car instanceof com.reiko.cars.custom.CustomCar && car.carType().isBike() && car.isEngineRunning()
                        && car.getControllingPassenger() == player) {
                    com.reiko.cars.advancement.CarAdvancements.award(player, "wheelie");
                }
            }
            default -> {
            }
        }
    }

    private static void handleWaterGun(WaterGunPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car) {
            car.duty().gun.press(player, payload.down());
        }
    }

    private static void handleOffRoad(OffRoadPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == player) {
            com.reiko.cars.offroad.Footing footing = car.footing();
            switch (payload.action()) {
                case OffRoadPayload.STATE -> footing.told(Float.isFinite(payload.sunk()) ? payload.sunk() : 0.0F, payload.stuck(), payload.climbing());
                case OffRoadPayload.LOW_RANGE -> footing.shiftRange(player);
                case OffRoadPayload.LOCK -> footing.lock(player);
                case OffRoadPayload.AIR_OUT, OffRoadPayload.AIR_IN -> footing.airFromWheel(player, payload.action() == OffRoadPayload.AIR_IN);
                default -> {
                }
            }
        }
    }

    private static void handleClimate(ClimatePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof CarEntity car && car.getControllingPassenger() == player) {
            switch (payload.action()) {
                case ClimatePayload.WIPERS -> car.climate().turnWipers(player);
                case ClimatePayload.SQUIRT -> car.climate().squirt(player);
                case ClimatePayload.CLIMATE -> car.climate().turnClimate(player);
                default -> {
                }
            }
        }
    }

    private static void handleGearbox(GearboxPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car
                && car.getControllingPassenger() == player) {
            car.shifted(player, payload.state(), payload.event(), payload.amount());
        }
    }

    private static void handleAssist(AssistPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car
                && car.getControllingPassenger() == player) {
            car.assists().heard(player, payload);
        }
    }

    private static void handleBrakeHeat(BrakeHeatPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car
                && car.getControllingPassenger() == player) {
            if (payload.sets()) {
                car.brakes().set(player, payload.value());
            } else {
                car.brakes().heard(payload.value());
            }
        }
    }

    private static void handleBrakeMaking(BrakeMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.brakes.BrakeMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleCasting(CastingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.casting.CastingMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleHandBench(HandBenchPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.electric.hand.HandBenchMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleBikePartMaking(BikePartMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.bikeparts.BikeBenchMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleMufflerMaking(MufflerMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.mufflers.MufflerMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleHeaderMaking(HeaderMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.headers.HeaderMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleGripMaking(GripMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.grips.GripMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleSpringMaking(SpringMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.springs.SpringMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleClicks(ClicksPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof com.reiko.cars.custom.CustomCar car) {
            com.reiko.cars.springs.Spannering.turn(player, car, payload.front(), payload.knob(), payload.to());
        }
    }

    private static void handleStance(StancePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof com.reiko.cars.custom.CustomCar car
                && car.getControllingPassenger() == player) {
            car.setStance(player, payload.stance(), payload.hop());
        }
    }

    private static void handleBodyHammer(BodyHammerPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.level().getEntity(payload.car()) instanceof CarEntity car) {
            com.reiko.cars.bodyshop.HandWork.strike(player, car, payload.spot(), payload.power());
        }
    }

    private static void handleService(ServicePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.level().getEntity(payload.car()) instanceof CarEntity car) {
            com.reiko.cars.service.ServiceWork.act(player, car, payload.action());
        }
    }

    private static void handleCustomCar(CustomCarActionPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && !player.isPassenger()) {
            net.minecraft.world.entity.Entity on = player.level().getEntity(payload.carId());
            com.reiko.cars.custom.Workpiece car = on instanceof CarEntity made ? made.workpiece() : on instanceof com.reiko.cars.custom.Workpiece piece ? piece : null;
            if (car != null) {
                if (on instanceof CarEntity made) {
                    made.log().hands(player);
                }
                com.reiko.cars.custom.Assembly.act(player, car, payload.action(), payload.partSlot());
            }
        }
    }

    private static void handleWiring(WiringPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.carId()) instanceof com.reiko.cars.custom.CustomCar car) {
            com.reiko.cars.wiring.WiringWork.act(player, car, payload);
        }
    }

    private static void handleDash(DashPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            com.reiko.cars.dash.DashWork.act(player, payload);
        }
    }

    private static void handleSecurity(SecurityPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()) {
            return;
        }
        switch (payload.action()) {
            case SecurityPayload.PUSH -> com.reiko.cars.security.LockPicking.push(player, payload.index(), payload.value());
            case SecurityPayload.LEAVE_LOCK -> com.reiko.cars.security.LockPicking.leave(player);
            case SecurityPayload.COVER_OFF -> com.reiko.cars.security.Hotwiring.begin(player);
            case SecurityPayload.TOUCH -> com.reiko.cars.security.Hotwiring.touch(player, payload.index(), Math.round(payload.value()));
            case SecurityPayload.SEARCH -> com.reiko.cars.security.Hotwiring.search(player, payload.index());
            case SecurityPayload.AGAIN -> com.reiko.cars.security.Hotwiring.again(player);
            case SecurityPayload.TIDY -> com.reiko.cars.security.Hotwiring.tidy(player);
            case SecurityPayload.LEAVE_WIRES -> com.reiko.cars.security.Hotwiring.leave(player);
            default -> com.reiko.cars.security.Fob.press(player, payload);
        }
    }

    private static void handleCollectionAction(CollectionActionPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            com.reiko.cars.keyrack.KeyRackBlockEntity.act(player, payload);
        }
    }

    private static void handleFirstBuild(FirstBuildPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            com.reiko.cars.guide.FirstBuilds.handle(player, payload);
        }
    }

    private static void handlePlan(PlanPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            com.reiko.cars.custom.BlueprintItem.plan(player, payload.action() == PlanPayload.DRAW ? null
                    : payload.action() == PlanPayload.MAIN_HAND ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND, payload.code());
        }
    }

    private static void handleBlueprint(BlueprintPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            if (payload.draw()) {
                com.reiko.cars.custom.BlueprintItem.draw(player, payload.hand(), payload.text());
            } else {
                com.reiko.cars.custom.BlueprintItem.rename(player, payload.hand(), payload.text());
            }
        }
    }

    private static void handleBadgeDesign(BadgeDesignPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            com.reiko.cars.badge.BadgeItem.design(player, payload.hand(), payload.badge());
        }
    }

    private static void handleBadgePlace(BadgePlacePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof CarEntity car) {
            com.reiko.cars.badge.BadgeItem.use(player, car, payload.at(), payload.off(), payload.hand());
        }
    }

    private static void handleWrapDesign(WrapDesignPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            com.reiko.cars.wrap.WrapItem.design(player, payload.hand(), payload.wrap());
        }
    }

    private static void handleWrapPlace(WrapPlacePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof CarEntity car) {
            com.reiko.cars.wrap.WrapItem.use(player, car, payload.off(), payload.hand());
        }
    }

    private static void handleGlaze(GlazePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof com.reiko.cars.custom.CustomCar car) {
            com.reiko.cars.glass.Glazier.work(player, car, payload);
        }
    }

    private static void handleStripe(StripePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof CarEntity car) {
            switch (payload.does()) {
                case StripePayload.PAINT -> com.reiko.cars.stripe.StripingBrushItem.paint(player, car, payload.hand(), payload.lines().lines);
                case StripePayload.WIPE -> payload.lines().lines.forEach(rag -> com.reiko.cars.stripe.StripingBrushItem.wipe(player, car, payload.hand(), rag));
                case StripePayload.UNDO -> com.reiko.cars.stripe.StripingBrushItem.takeOff(player, car, payload.hand(), false);
                case StripePayload.CLEAR -> com.reiko.cars.stripe.StripingBrushItem.takeOff(player, car, payload.hand(), true);
                case StripePayload.COPY -> com.reiko.cars.stripe.StripingBrushItem.copy(player, car, payload.hand(), payload.lines());
                default -> {
                }
            }
        }
    }

    private static void handleStripeDip(StripeDipPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator()) {
            com.reiko.cars.stripe.StripingBrushItem.dip(player, payload.hand(), payload.dip());
        }
    }

    private static void handleEngineStand(EngineStandActionPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && !player.isPassenger() && player.level().isLoaded(payload.pos())
                && player.level().getBlockEntity(payload.pos()) instanceof com.reiko.cars.custom.EngineStandBlockEntity stand) {
            com.reiko.cars.custom.Assembly.act(player, stand, payload.action(), payload.partSlot());
        }
    }

    private static void handleDyno(DynoActionPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.dyno.DynoMenu menu) {
            menu.act(player, payload.action(), payload.value());
        }
    }

    private static void handleAlignment(AlignmentPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.setup.AlignmentMenu menu) {
            menu.act(player, payload.action(), payload.value());
        }
    }

    private static void handleGearCut(GearCutPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.mayBuild()) {
            com.reiko.cars.gears.GearCutting.cut(player, payload.pos(), payload.teeth());
        }
    }

    private static void handleCoolingBench(CoolingBenchPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.mayBuild()) {
            if (payload.setting() > 0) {
                com.reiko.cars.cooling.CoolingBenching.make(player, payload.pos(), payload.setting());
            } else {
                com.reiko.cars.cooling.CoolingBenching.solder(player, payload.pos(), payload.holds());
            }
        }
    }

    private static void handleFuelBench(FuelBenchPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.mayBuild()) {
            if (payload.setting() > 0) {
                com.reiko.cars.fuel.FuelBenching.make(player, payload.pos(), payload.setting());
            } else if (com.reiko.cars.custom.CustomPartItem.of(player.getMainHandItem()) instanceof com.reiko.cars.custom.CustomPart part && part.isOwnTank()) {
                com.reiko.cars.fuel.FuelBenching.weld(player, payload.pos(), payload.goes());
            } else {
                com.reiko.cars.fuel.FuelBenching.match(player, payload.pos(), payload.goes());
            }
        }
    }

    private static void handleNitrousBench(NitrousBenchPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.mayBuild()) {
            if (payload.setting() > 0) {
                com.reiko.cars.nitrous.NitrousBenching.make(player, payload.pos(), payload.setting());
            } else {
                com.reiko.cars.nitrous.NitrousBenching.test(player, payload.pos(), payload.goes());
            }
        }
    }

    private static void handleNitrousKit(NitrousKitPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof com.reiko.cars.custom.CustomCar car) {
            com.reiko.cars.nitrous.NitrousKit.fit(player, car, payload.numbers());
        }
    }

    private static void handleJetKit(JetKitPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof com.reiko.cars.custom.CustomCar car) {
            com.reiko.cars.fuel.Jetting.fit(player, car, payload.jets());
        }
    }

    private static void handleTurboBench(TurboBenchPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.mayBuild()) {
            if (payload.step() > 0) {
                com.reiko.cars.turbo.TurboBenching.make(player, payload.pos(), payload.step());
            } else {
                com.reiko.cars.turbo.TurboBenching.balance(player, payload.pos(), payload.goes());
            }
        }
    }

    private static void handleBlowerBench(BlowerBenchPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.mayBuild()) {
            if (payload.setting() > 0) {
                com.reiko.cars.blower.BlowerBenching.make(player, payload.pos(), payload.setting());
            } else {
                com.reiko.cars.blower.BlowerBenching.fit(player, payload.pos(), payload.goes());
            }
        }
    }

    private static void handleTune(TunePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && !player.isSpectator() && player.level().getEntity(payload.car()) instanceof com.reiko.cars.custom.CustomCar car) {
            com.reiko.cars.tune.Tuning.act(player, car, payload);
        }
    }

    private static void handleMachining(MachiningPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.machining.MachineMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleSheetWork(SheetWorkPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.sheet.SheetBenchMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleFrameWork(FrameWorkPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.chassis.FrameTableMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handlePlating(PlatingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.plating.PlatingMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleComposite(CompositePayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.composite.CompositeMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleGlassMaking(GlassMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.glass.GlassMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleWheelMaking(WheelMakingPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.wheels.WheelMenu menu) {
            menu.act(player, payload);
        }
    }

    private static void handleSewing(SewPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.interior.SewingMenu menu) {
            menu.sew(payload.cover(), payload.rolls());
        }
    }

    private static void handlePaintBooth(PaintBoothPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.containerMenu instanceof com.reiko.cars.paint.PaintBoothMenu menu) {
            menu.act(player, payload.action(), payload.paint(), new com.reiko.cars.paint.PaintScope(payload.scope()));
        }
    }

    private static void handleMachine(MachineInputPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof CarEntity car && car.machine() != null) {
            car.machine().press(player, payload.buttons());
        }
    }

    private static void handleTrailer(TrailerActionPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)
                || !(player.level().getEntity(payload.entityId()) instanceof TrailerEntity tanker)
                || tanker.tankBuckets() <= 0
                || player.distanceToSqr(tanker) > 12.0 * 12.0
                || !tanker.canBeUsedBy(player)) {
            return;
        }
        switch (payload.action()) {
            case TrailerActionPayload.LOAD -> TankerService.load(player, tanker);
            case TrailerActionPayload.UNLOAD -> TankerService.unload(player, tanker);
            default -> {
            }
        }
    }
}
