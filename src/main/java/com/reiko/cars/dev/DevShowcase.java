package com.reiko.cars.dev;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.RepairBenchScreen;
import com.reiko.cars.repair.RepairBenchBlock;
import com.reiko.cars.repair.RepairBenchBlockEntity;
import com.reiko.cars.repair.RepairBenchMenu;
import com.reiko.cars.car.CarType;
import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.network.PumpActionPayload;
import com.reiko.cars.trailer.TrailerEntity;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.pump.GasPumpBlock;
import com.reiko.cars.pump.GasPumpBlockEntity;
import com.reiko.cars.pump.PumpMenu;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.client.CarWorkbenchScreen;
import net.neoforged.fml.ModList;
import com.reiko.cars.workbench.CarPart;
import com.reiko.cars.workbench.CarWorkbenchBlock;
import com.reiko.cars.workbench.CarWorkbenchMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import com.reiko.economy.bank.Purse;
import com.reiko.economy.core.CardService;
import com.reiko.economy.core.EconomyService;
import com.reiko.economy.shop.Payment;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * DEV ONLY (left out of the jar by build.gradle). With {@code ./gradlew runClient -Pshowcase}, makes a flat creative
 * world, builds a gas station, buys fuel and drives a car, saving screenshots to {@code run/screenshots/} as it goes,
 * then quits. Used to check the models, paint, seats, dashboard, pump display and pump screen in the real game.
 */
@EventBusSubscriber(modid = ReikoCars.MODID, value = Dist.CLIENT)
public final class DevShowcase {
    /**
     * "true" for the cars and pumps, "workbench" for the Car Workbench, "diesel" for the diesel pump, "semi" for semis
     * and trailers, "bikes" for the motorcycles, "custombikes" for custom ones, "cars2" for the second wave of cars, "repair" for wear and the Repair
     * Bench, "false" for none.
     */
    static final String MODE = System.getProperty("reikocars.showcase", "false");
    private static final boolean ENABLED = !MODE.equals("false");
    /** For a gallery: no hand or held item in view, no advancement toasts, no chat (-Pclean). */
    private static final boolean CLEAN = Boolean.getBoolean("reikocars.clean");
    private static final BlockPos BENCH = new BlockPos(2, -60, 3);
    private static final BlockPos PUMP = new BlockPos(4, -60, 6);
    private static final BlockPos PUMP2 = new BlockPos(8, -60, 6);
    private static boolean worldRequested;
    /** Whether the player's hand's in the pictures. */
    static boolean showHand;
    private static int tick = -1;
    private static final List<Step> STEPS = new ArrayList<>();

    private record Step(int at, Consumer<Minecraft> action) {
    }

    private DevShowcase() {
    }

    static void at(int time, Consumer<Minecraft> action) {
        STEPS.add(new Step(time, action));
    }

    @SubscribeEvent
    static void onScreen(ScreenEvent.Opening event) {
        if (!ENABLED || MODE.equals("mp") || worldRequested || !(event.getNewScreen() instanceof TitleScreen)) { // mp: DevMultiplayer joins a server instead
            return;
        }
        worldRequested = true;
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            GameRules rules = new GameRules();
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            LevelSettings settings = new LevelSettings("showcase-" + System.currentTimeMillis(), GameType.CREATIVE, false,
                    Difficulty.PEACEFUL, !MODE.equals("repair") && !MODE.equals("lots") && !MODE.equals("sales") && !MODE.equals("tolls") && !MODE.equals("insurance") && !MODE.equals("work") && !MODE.equals("garages"), rules, WorldDataConfiguration.DEFAULT); // no cheats: a customer, not an admin
            minecraft.createWorldOpenFlows().createFreshLevel(settings.levelName(), settings, new WorldOptions(MODE.startsWith("junkyard:") ? Long.parseLong(MODE.substring(9)) : 1L, MODE.startsWith("junkyard") || MODE.equals("offroad:holes"), false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(MODE.startsWith("junkyard") || MODE.equals("offroad:holes") ? WorldPresets.NORMAL : WorldPresets.FLAT)
                            .value().createWorldDimensions(), new TitleScreen());
        });
        if (MODE.equals("workbench")) {
            workbenchScript();
        } else if (MODE.equals("diesel")) {
            dieselScript();
        } else if (MODE.equals("semi")) {
            semiScript();
        } else if (MODE.equals("bikes")) {
            bikeScript();
        } else if (MODE.equals("cars2")) {
            moreCarsScript();
        } else if (MODE.equals("repair")) {
            repairScript();
        } else if (MODE.equals("tow")) {
            towScript();
        } else if (MODE.equals("keys")) {
            keysScript();
        } else if (MODE.equals("fares")) {
            faresScript();
        } else if (MODE.equals("sales")) {
            salesScript();
        } else if (MODE.equals("tolls")) {
            tollsScript();
        } else if (MODE.equals("insurance")) {
            insuranceScript();
        } else if (MODE.equals("work")) {
            workScript();
        } else if (MODE.equals("signals")) {
            signalsScript();
        } else if (MODE.equals("roads")) {
            roadsScript();
        } else if (MODE.equals("radio")) {
            radioScript();
        } else if (MODE.equals("hud")) {
            hudScript();
        } else if (MODE.equals("wall")) {
            wallScript();
        } else if (MODE.equals("water")) {
            waterScript();
        } else if (MODE.equals("headlights")) {
            headlightsScript();
        } else if (MODE.equals("ev")) {
            evScript();
        } else if (MODE.equals("fire")) {
            fireScript();
        } else if (MODE.equals("lots")) {
            lotsScript();
        } else if (MODE.equals("dmv")) {
            dmvScript();
        } else if (MODE.equals("tune")) {
            tuneScript();
        } else if (MODE.equals("wash")) {
            washScript();
        } else if (MODE.equals("weather")) {
            weatherScript();
        } else if (MODE.equals("gps")) {
            gpsScript();
        } else if (MODE.equals("busstops")) {
            busScript();
        } else if (MODE.equals("campers")) {
            campScript();
        } else if (MODE.equals("guide")) {
            guideScript();
        } else if (MODE.equals("book")) {
            bookScript();
        } else if (MODE.equals("rig3p")) {
            rigCameraScript();
        } else if (MODE.equals("garages")) {
            garageScript();
        } else if (MODE.equals("damage")) {
            damageScript();
        } else if (MODE.equals("paver")) {
            paverScript();
        } else if (MODE.equals("machines")) {
            machinesScript();
        } else if (MODE.equals("advancements")) {
            advancementsScript();
        } else if (MODE.startsWith("driver")) {
            driverScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of(), MODE.startsWith("driver_rain"));
        } else if (MODE.startsWith("gallery")) {
            galleryScript(MODE.contains(":") ? MODE.substring(MODE.indexOf(':') + 1) : "");
        } else if (MODE.startsWith("blocks")) {
            blocksScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.equals("partsbench")) {
            partsBenchScript();
        } else if (MODE.equals("creative")) {
            creativeScript();
        } else if (MODE.equals("build")) {
            buildScript();
        } else if (MODE.startsWith("junkyard")) {
            junkyardScript();
        } else if (MODE.equals("wrecks")) {
            wrecksScript();
        } else if (MODE.equals("trade")) {
            tradeScript();
        } else if (MODE.startsWith("liveries")) {
            liveriesScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("custombikes")) {
            bikesScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("paint")) {
            paintScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("day", "roof", "regular"));
        } else if (MODE.startsWith("trailers")) {
            trailersScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("addons")) {
            addOnsScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("wild")) {
            wildScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("servicetruck")) {
            DevShowcaseServiceTruck.script();
        } else if (MODE.startsWith("service")) {
            ServiceShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("axles")) {
            AxleShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("springs")) {
            SpringShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("speakerbox")) {
            BoxShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("grips")) {
            GripShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("seats")) {
            SeatShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("cages")) {
            CageShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("hand:") || MODE.equals("hand")) {
            HandShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("casting")) {
            CastingShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("mufflers")) {
            MufflerShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("headers")) {
            HeaderShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("brakes")) {
            BrakeShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("setup")) {
            DevShowcaseSetup.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("care")) {
            CareShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("plating")) {
            PlatingShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("composites")) {
            CompositeShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("glass")) {
            GlassShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("wheels")) {
            WheelShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("bodyshop")) {
            BodyShopShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("welding")) {
            WeldingShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("offroad")) {
            OffRoadShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("weather")) {
            WeatherShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("styles")) {
            stylesScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.equals("engines")) {
            enginesScript();
        } else if (MODE.startsWith("workshop")) {
            workshopScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("lift", "hoist", "hoods", "restomod", "hands", "drive"));
        } else if (MODE.equals("dyno")) {
            dynoScript();
        } else if (MODE.startsWith("moving")) {
            DevShowcaseMoving.script();
        } else if (MODE.startsWith("together")) {
            DevShowcaseTogether.script();
        } else if (MODE.startsWith("plan")) {
            DevShowcasePlan.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("three")) {
            DevShowcaseThree.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("eight")) {
            DevShowcaseEight.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("byhand")) {
            DevShowcaseByHand.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("seven")) {
            DevShowcaseSeven.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("four")) {
            DevShowcaseFour.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("five")) {
            DevShowcaseFive.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("ten")) {
            DevShowcaseTen.script();
        } else if (MODE.startsWith("toys")) {
            ToysShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("crashes")) {
            CrashShowcase.script();
        } else if (MODE.startsWith("ownbikes")) {
            BikeShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("screens", "hero"));
        } else if (MODE.startsWith("skins")) {
            SkinShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("looks"));
        } else if (MODE.startsWith("owntrailers")) {
            TrailerShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("screens", "hero"));
        } else if (MODE.startsWith("ownrigs")) {
            OwnRigShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("lineup", "templates"));
        } else if (MODE.startsWith("frames")) {
            FrameShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("table", "weld", "cars"));
        } else if (MODE.startsWith("sheets")) {
            SheetShowcase.script();
        } else if (MODE.startsWith("farm")) {
            DevShowcaseFarm.script();
        } else if (MODE.startsWith("hotrods")) {
            DevShowcaseHotRods.script();
        } else if (MODE.startsWith("rigs")) {
            DevShowcaseRigs.script();
        } else if (MODE.startsWith("collection")) {
            DevShowcaseCollection.script();
        } else if (MODE.startsWith("emergency")) {
            DevShowcaseEmergency.script();
        } else if (MODE.startsWith("electric")) {
            DevShowcaseElectric.script();
        } else if (MODE.startsWith("turbo")) {
            TurboShowcase.script();
        } else if (MODE.startsWith("blower")) {
            BlowerShowcase.script();
        } else if (MODE.startsWith("fuel")) {
            FuelShowcase.script();
        } else if (MODE.startsWith("nitrous")) {
            NitrousShowcase.script();
        } else if (MODE.startsWith("cooling")) {
            CoolingShowcase.script();
        } else if (MODE.startsWith("gears")) {
            DevShowcaseGears.script();
        } else if (MODE.startsWith("campers")) {
            DevShowcaseCampers.script();
        } else if (MODE.startsWith("bodykit")) {
            KitShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("ownboard")) {
            DashboardShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("ownkeys")) {
            KeysShowcase.script(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("dash")) {
            DevShowcaseDash.script();
        } else if (MODE.startsWith("assist")) {
            DevShowcaseAssist.script();
        } else if (MODE.startsWith("expedition")) {
            DevShowcaseExpedition.script();
        } else if (MODE.startsWith("wiring")) {
            DevShowcaseWiring.script();
        } else if (MODE.startsWith("badges")) {
            DevShowcaseBadges.script();
        } else if (MODE.startsWith("wraps")) {
            DevShowcaseWraps.script();
        } else if (MODE.startsWith("interior")) {
            DevShowcaseInterior.script();
        } else if (MODE.startsWith("sound")) {
            DevShowcaseSound.script();
        } else if (MODE.startsWith("suspension")) {
            suspensionScript();
        } else if (MODE.startsWith("drift")) {
            driftScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("drive", "hold", "grass", "doughnuts", "crash"));
        } else if (MODE.startsWith("gearbox")) {
            gearboxScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of("midsize_frame", "sport_frame"));
        } else if (MODE.equals("machineshop")) {
            machineShopScript();
        } else if (MODE.startsWith("custom")) {
            customScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else if (MODE.startsWith("fleet")) {
            fleetScript(MODE.contains(":") ? List.of(MODE.substring(MODE.indexOf(':') + 1).split(",")) : List.of());
        } else {
            script();
        }
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ENABLED || minecraft.player == null || minecraft.getSingleplayerServer() == null) {
            return;
        }
        tick++;
        if (CLEAN) {
            minecraft.gameRenderer.setRenderHand(showHand);
            minecraft.getToasts().clear();
            if (tick == 1) {
                minecraft.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);
            }
        }
        if (tick == 1 && !MODE.equals("keys")) {
            // The older scripts drive their cars without cutting keys first.
            minecraft.getSingleplayerServer().execute(() -> com.reiko.cars.config.CarsConfig.REQUIRE_KEYS.set(false));
        }
        if (tick == 1 && !MODE.equals("guide") && !MODE.equals("book")) {
            // Every new player gets the Car Manual; out of the way, so it isn't in hand in every screenshot.
            server(minecraft, player -> player.getInventory().clearOrCountMatchingItems(
                    stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("patchouli"), -1, player.inventoryMenu.getCraftSlots()));
        }
        for (Step step : STEPS) {
            if (step.at == tick) {
                try {
                    step.action.accept(minecraft);
                } catch (RuntimeException e) {
                    ReikoCars.LOGGER.error("Showcase step at tick {} failed", tick, e);
                }
            }
        }
    }

    static void server(Minecraft minecraft, Consumer<ServerPlayer> action) {
        MinecraftServer server = minecraft.getSingleplayerServer();
        java.util.UUID id = minecraft.player.getUUID();
        server.execute(() -> action.accept(server.getPlayerList().getPlayer(id)));
    }

    private static void look(Minecraft minecraft, double x, double y, double z, float yaw, float pitch) {
        server(minecraft, player -> {
            player.teleportTo(player.serverLevel(), x, y, z, yaw, pitch);
            player.getAbilities().flying = true; // hold still in mid-air for the shot
            player.onUpdateAbilities();
        });
    }

    static void shot(Minecraft minecraft, String name) {
        Screenshot.grab(minecraft.gameDirectory, name + ".png", minecraft.getMainRenderTarget(),
                message -> ReikoCars.LOGGER.info("Showcase screenshot: {}", message.getString()));
    }

    private static CarEntity car(ServerLevel level, CarType type) {
        return level.getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(-40, -70, -40, 40, -40, 40),
                car -> car.carType() == type).getFirst();
    }

    /** The first {@code type} found, the one with or without a trailer. */
    private static CarEntity car(ServerLevel level, CarType type, boolean towing) {
        return level.getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(-40, -70, -40, 40, -40, 40),
                car -> car.carType() == type && (car.trailer() != null) == towing).getFirst();
    }

    private static Fluid fuel(String name) {
        return BuiltInRegistries.FLUID.get(ResourceLocation.fromNamespaceAndPath("buildcraftreborn", name));
    }

    private static void placePump(ServerLevel level, BlockPos pos, ServerPlayer owner, String fluid, int amount, long price) {
        placePump(level, ModBlocks.GAS_PUMP.get(), pos, owner, fluid, amount, price);
    }

    private static void placePump(ServerLevel level, GasPumpBlock block, BlockPos pos, ServerPlayer owner, String fluid, int amount, long price) {
        BlockState lower = block.defaultBlockState().setValue(GasPumpBlock.FACING, Direction.NORTH);
        level.setBlockAndUpdate(pos, lower);
        level.setBlockAndUpdate(pos.above(), lower.setValue(GasPumpBlock.HALF, DoubleBlockHalf.UPPER));
        GasPumpBlockEntity pump = (GasPumpBlockEntity) level.getBlockEntity(pos);
        pump.setOwner(owner);
        pump.setPrice(price);
        if (amount > 0) {
            pump.tank().fill(new FluidStack(fuel(fluid), amount), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private static void script() {
        // Build the scene.
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -45; x <= 34; x++) {
                    for (int z = -5; z <= 4; z++) {
                        BlockState road = z == 0 && x % 3 != 0 ? Blocks.YELLOW_CONCRETE.defaultBlockState() : Blocks.GRAY_CONCRETE.defaultBlockState();
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), road);
                    }
                    for (int z = 5; z <= 8; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.SMOOTH_STONE.defaultBlockState());
                    }
                }
                // A fake second player owns the pumps, so buying from them costs money.
                ServerPlayer owner = player;
                placePump(level, PUMP, owner, "fuel_light", 12_000, 375);
                placePump(level, ModBlocks.DIESEL_PUMP.get(), PUMP2, owner, "fuel_dense", 4_000, 1450);
                GasPumpBlockEntity first = (GasPumpBlockEntity) level.getBlockEntity(PUMP);
                first.setOwner(null); // nobody owns it: the player pays like a customer, money leaves the economy
                spawn(level, CarType.SEDAN, 4.5, 2.5, 90, 0.12); // facing west, down the empty road
                spawn(level, CarType.SPORTS_CAR, 13.0, 2.5, -90, 0.8);
                spawn(level, CarType.PICKUP_TRUCK, -4.0, -2.5, -90, 0.5);
                spawn(level, CarType.OFF_ROADER, 21.0, -2.5, -90, 1.0);
                EconomyService.INSTANCE.ensureAccount(player.server, player.getUUID(), player.getGameProfile().getName());
                Purse.give(player, 5_000);
                CardService.issue(player, "1234");
            });
        });
        // The line-up, from across the road.
        at(80, mc -> look(mc, 8.5, -58.0, -12.0, 0.0F, 12.0F));
        at(140, mc -> shot(mc, "01_lineup"));
        at(145, mc -> look(mc, 22.0, -57.5, 10.5, 135.0F, 25.0F));
        at(200, mc -> shot(mc, "02_rear_three_quarter"));
        at(205, mc -> look(mc, 1.0, -59.0, 9.5, 225.0F, 8.0F));
        at(260, mc -> shot(mc, "03_pump_and_sedan"));
        // Buy fuel at the pump with cash.
        at(265, mc -> look(mc, 4.5, -60.0, 9.0, 180.0F, 15.0F));
        at(290, mc -> server(mc, player -> PumpMenu.open(player, (GasPumpBlockEntity) player.level().getBlockEntity(PUMP))));
        at(320, mc -> shot(mc, "04_pump_screen"));
        at(325, mc -> {
            if (mc.player.containerMenu instanceof PumpMenu menu) {
                PacketDistributor.sendToServer(PumpActionPayload.fill(menu.containerId, 3000, menu.price(), Payment.cash()));
            }
        });
        at(350, mc -> shot(mc, "05_pump_paid"));
        at(355, mc -> mc.player.closeContainer());
        // Drive the sedan.
        at(360, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.SEDAN), true)));
        at(390, mc -> shot(mc, "06_driver_seat"));
        at(392, mc -> mc.options.keyUp.setDown(true));
        at(420, mc -> mc.options.keyLeft.setDown(true));
        at(432, mc -> mc.options.keyLeft.setDown(false));
        at(432, mc -> shot(mc, "07_driving_first_person"));
        at(442, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(470, mc -> shot(mc, "08_driving_third_person"));
        at(472, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(true); // handbrake
        });
        at(500, mc -> mc.options.keyJump.setDown(false));
        // Night, with the lights on.
        at(505, mc -> {
            server(mc, player -> player.serverLevel().setDayTime(18000));
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        });
        at(560, mc -> shot(mc, "09_night_lights"));
        at(565, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().setDayTime(6000);
            });
        });
        // A passenger in the pickup, and the off-roader from the front.
        at(570, mc -> look(mc, 21.0, -59.0, -9.0, 0.0F, 5.0F));
        at(620, mc -> shot(mc, "10_off_roader_front"));
        // The pumps' lit displays, up close.
        at(625, mc -> look(mc, 6.0, -60.0, 3.2, 0.0F, -12.0F));
        at(680, mc -> shot(mc, "11_pump_fronts"));
        at(690, mc -> mc.stop());
    }

    private static void spawn(ServerLevel level, CarType type, double x, double z, float yaw, double fuel) {
        CarEntity car = ModEntities.car(type).create(level);
        car.moveTo(x, -60.0, z, yaw, 0.0F);
        car.setFuel(type.tankCapacity() * fuel);
        level.addFreshEntity(car);
    }

    // ---- the Car Workbench: ./gradlew runClient -Pshowcase=workbench ----

    private static void clickCar(Minecraft minecraft, int index) {
        if (minecraft.player.containerMenu instanceof CarWorkbenchMenu menu) {
            menu.clickMenuButton(minecraft.player, index);
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
        }
    }

    /** Where {@code type} is in the open workbench's list. */
    private static int workbenchIndex(Minecraft minecraft, CarType type) {
        if (minecraft.player.containerMenu instanceof CarWorkbenchMenu menu) {
            for (int index = 0; index < menu.recipes().size(); index++) {
                if (menu.recipes().get(index).value().result().is(ModItems.car(type))) {
                    return index;
                }
            }
        }
        return 0;
    }

    /** Puts the mouse over a point of the open screen, in GUI coordinates, so its tooltip shows. */
    static void hover(Minecraft minecraft, double guiX, double guiY) {
        double scale = minecraft.getWindow().getGuiScale();
        try {
            for (String name : new String[] {"xpos", "ypos"}) {
                java.lang.reflect.Field field = net.minecraft.client.MouseHandler.class.getDeclaredField(name);
                field.setAccessible(true);
                field.setDouble(minecraft.mouseHandler, (name.equals("xpos") ? guiX : guiY) * scale);
            }
        } catch (ReflectiveOperationException e) {
            ReikoCars.LOGGER.warn("Showcase couldn't move the mouse", e);
        }
    }

    private static void give(ServerPlayer player, net.minecraft.world.item.Item item, int count) {
        player.getInventory().add(new ItemStack(item, count));
    }

    private static void workbenchScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -6; x <= 12; x++) {
                    for (int z = -2; z <= 10; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.SMOOTH_STONE.defaultBlockState());
                    }
                }
                level.setBlockAndUpdate(BENCH, ModBlocks.CAR_WORKBENCH.get().defaultBlockState().setValue(CarWorkbenchBlock.FACING, Direction.SOUTH));
                level.setBlockAndUpdate(BENCH.east(), ModBlocks.CAR_WORKBENCH.get().defaultBlockState().setValue(CarWorkbenchBlock.FACING, Direction.EAST));
                spawn(level, CarType.SPORTS_CAR, 7.0, 4.0, 200, 0.5);
                player.getInventory().clearContent();
                // Half a sedan: no interior, two tires short.
                give(player, ModItems.part(CarType.SEDAN, CarPart.CHASSIS), 1);
                give(player, ModItems.part(CarType.SEDAN, CarPart.BODY), 1);
                give(player, ModItems.CAR_ENGINE.get(), 1);
                give(player, ModItems.TIRE.get(), 2);
                for (CarType type : new CarType[] {CarType.PICKUP_TRUCK, CarType.OFF_ROADER}) {
                    for (CarPart part : CarPart.values()) {
                        give(player, ModItems.part(type, part), 1);
                    }
                }
            });
        });
        at(70, mc -> look(mc, 3.0, -60.0, 6.6, 165.0F, 28.0F));
        at(120, mc -> shot(mc, "12_workbench_block"));
        at(125, mc -> server(mc, player -> player.openMenu(
                player.serverLevel().getBlockState(BENCH).getMenuProvider(player.serverLevel(), BENCH))));
        at(160, mc -> shot(mc, "13_workbench_blueprint"));
        at(165, mc -> clickCar(mc, CarType.SEDAN.ordinal()));
        at(195, mc -> shot(mc, "14_workbench_half_a_sedan"));
        at(200, mc -> server(mc, player -> {
            for (CarPart part : CarPart.values()) {
                give(player, ModItems.part(CarType.SPORTS_CAR, part), 1);
            }
            give(player, ModItems.CAR_ENGINE.get(), 1);
            give(player, ModItems.TIRE.get(), 4);
        }));
        at(210, mc -> clickCar(mc, CarType.SPORTS_CAR.ordinal()));
        at(240, mc -> shot(mc, "15_workbench_sports_car_ready"));
        at(245, mc -> {
            if (mc.screen instanceof CarWorkbenchScreen screen) {
                int left = (screen.width - 236) / 2;
                int top = (screen.height - 212) / 2;
                hover(mc, left + 8 + 24 * CarType.SEDAN.ordinal() + 11, top + 17 + 11);
            }
        });
        at(270, mc -> shot(mc, "16_workbench_tooltip"));
        at(275, mc -> {
            hover(mc, 0, 0);
            if (mc.player.containerMenu instanceof CarWorkbenchMenu menu) {
                mc.gameMode.handleInventoryMouseClick(menu.containerId, CarWorkbenchMenu.RESULT, 0, ClickType.QUICK_MOVE, mc.player);
            }
        });
        at(305, mc -> shot(mc, "17_workbench_built"));
        at(310, mc -> mc.player.closeContainer());
        // JEI: the sedan's recipe, what a chassis is used for, and the "+" button's transfer.
        at(320, mc -> jeiShow(true, new ItemStack(ModItems.car(CarType.SEDAN))));
        at(350, mc -> shot(mc, "18_jei_sedan_recipe"));
        at(355, mc -> jeiShow(false, new ItemStack(ModItems.part(CarType.OFF_ROADER, CarPart.CHASSIS))));
        at(385, mc -> shot(mc, "19_jei_chassis_uses"));
        at(390, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                give(player, ModItems.CAR_ENGINE.get(), 1);
                give(player, ModItems.TIRE.get(), 4);
                player.openMenu(player.serverLevel().getBlockState(BENCH).getMenuProvider(player.serverLevel(), BENCH));
            });
        });
        at(410, mc -> jeiTransfer(mc, CarType.SEDAN));    // the sedan still has no interior: refused
        at(415, mc -> jeiTransfer(mc, CarType.PICKUP_TRUCK));
        at(440, mc -> shot(mc, "20_jei_transfer_pickup"));
        at(445, mc -> jeiShow(true, new ItemStack(ModItems.car(CarType.PICKUP_TRUCK))));
        at(475, mc -> shot(mc, "21_jei_over_workbench"));
        at(480, mc -> mc.player.closeContainer());
        at(490, mc -> mc.stop());
    }

    /** Opens JEI's recipes for {@code stack}: where it's made ({@code output}) or what it's used in. */
    private static void jeiShow(boolean output, ItemStack stack) {
        if (!ModList.get().isLoaded("jei")) {
            ReikoCars.LOGGER.warn("Showcase: JEI isn't installed");
            return;
        }
        Jei.show(output, stack);
    }

    /** Does what JEI's "+" button does on a car's recipe while the workbench is open, logging whether JEI allows it. */
    private static void jeiTransfer(Minecraft minecraft, CarType type) {
        if (!ModList.get().isLoaded("jei")) {
            ReikoCars.LOGGER.warn("Showcase: JEI isn't installed");
            return;
        }
        Jei.transfer(minecraft, type);
    }

    /** Everything that touches JEI, in a class of its own: only loaded when JEI is there to be used. */
    private static final class Jei {
        static void show(boolean output, ItemStack stack) {
            mezz.jei.api.runtime.IJeiRuntime runtime = com.reiko.cars.compat.jei.ReikoCarsJeiPlugin.runtime();
            if (runtime == null) {
                ReikoCars.LOGGER.warn("Showcase: JEI isn't running");
                return;
            }
            runtime.getRecipesGui().show(runtime.getJeiHelpers().getFocusFactory().createFocus(
                    output ? mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT : mezz.jei.api.recipe.RecipeIngredientRole.INPUT,
                    mezz.jei.api.constants.VanillaTypes.ITEM_STACK, stack));
        }

        static void transfer(Minecraft minecraft, CarType type) {
            mezz.jei.api.runtime.IJeiRuntime runtime = com.reiko.cars.compat.jei.ReikoCarsJeiPlugin.runtime();
            if (runtime == null || !(minecraft.player.containerMenu instanceof CarWorkbenchMenu menu)) {
                ReikoCars.LOGGER.warn("Showcase: no JEI or no workbench open");
                return;
            }
            var category = runtime.getRecipeManager().getRecipeCategory(com.reiko.cars.compat.jei.ReikoCarsJeiPlugin.CAR_ASSEMBLY);
            var recipe = menu.recipes().get(type.ordinal());
            var layout = runtime.getRecipeManager().createRecipeLayoutDrawable(category, recipe,
                    runtime.getJeiHelpers().getFocusFactory().createFocusGroup(List.of())).orElseThrow();
            var handler = runtime.getRecipeTransferManager().getRecipeTransferHandler(menu, category).orElseThrow();
            var check = handler.transferRecipe(menu, recipe, layout.getRecipeSlotsView(), minecraft.player, false, false);
            ReikoCars.LOGGER.info("Showcase: JEI transfer of the {}: {}", type.id(), check == null ? "allowed" : "refused (" + check.getType() + ")");
            if (check == null) {
                handler.transferRecipe(menu, recipe, layout.getRecipeSlotsView(), minecraft.player, false, true);
            }
        }
    }

    // ---- the diesel pump: ./gradlew runClient -Pshowcase=diesel ----

    /** Presses the pump screen's button that switches between filling the car and filling buckets. */
    private static void pressTargetButton(Minecraft minecraft) {
        if (minecraft.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) {
            screen.mouseClicked(screen.getGuiLeft() + 15, screen.getGuiTop() + 51, 0);
        }
    }

    private static void dieselScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -6; x <= 14; x++) {
                    for (int z = -4; z <= 10; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), z <= 3 ? Blocks.GRAY_CONCRETE.defaultBlockState()
                                : Blocks.SMOOTH_STONE.defaultBlockState());
                    }
                }
                placePump(level, PUMP, player, "fuel_light", 12_000, 375);
                placePump(level, ModBlocks.DIESEL_PUMP.get(), PUMP2, player, "fuel_dense", 9_000, 1450);
                ((GasPumpBlockEntity) level.getBlockEntity(PUMP)).setOwner(null);
                ((GasPumpBlockEntity) level.getBlockEntity(PUMP2)).setOwner(null);
                spawn(level, CarType.PICKUP_TRUCK, 8.5, 2.5, 90, 0.3);
                player.getInventory().clearContent();
                EconomyService.INSTANCE.ensureAccount(player.server, player.getUUID(), player.getGameProfile().getName());
                Purse.give(player, 8_000);
                give(player, net.minecraft.world.item.Items.BUCKET, 4);
            });
        });
        // Both pumps from the front: the signs say GAS and DIESEL.
        at(70, mc -> look(mc, 6.0, -60.0, 1.6, 0.0F, -18.0F));
        at(120, mc -> shot(mc, "22_gas_and_diesel_pumps"));
        at(125, mc -> look(mc, 3.0, -59.0, -4.0, 0.0F, 12.0F));
        at(175, mc -> shot(mc, "23_pumps_from_the_road"));
        // The diesel pump's screen: the pickup at the hose runs on gasoline, so it starts on buckets.
        at(180, mc -> look(mc, 8.5, -60.0, 9.0, 180.0F, 15.0F));
        at(200, mc -> server(mc, player -> PumpMenu.open(player, (GasPumpBlockEntity) player.level().getBlockEntity(PUMP2))));
        at(230, mc -> shot(mc, "24_diesel_pump_buckets"));
        at(235, mc -> {
            if (mc.player.containerMenu instanceof PumpMenu menu) {
                PacketDistributor.sendToServer(PumpActionPayload.fillBuckets(menu.containerId, 3, menu.price(), Payment.cash()));
            }
        });
        at(260, mc -> shot(mc, "25_diesel_pump_bought"));
        at(265, mc -> pressTargetButton(mc));
        at(290, mc -> shot(mc, "26_diesel_pump_car_wrong_fuel"));
        at(295, mc -> mc.player.closeContainer());
        // Pouring a bucket of diesel into the pickup is refused.
        at(300, mc -> server(mc, player -> {
            for (int slot = 0; slot < player.getInventory().items.size(); slot++) {
                ItemStack stack = player.getInventory().items.get(slot);
                if (net.neoforged.neoforge.fluids.FluidUtil.getFluidContained(stack).isPresent()) {
                    player.getInventory().selected = slot < 9 ? slot : player.getInventory().selected;
                    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack.copy());
                    break;
                }
            }
            CarEntity pickup = car(player.serverLevel(), CarType.PICKUP_TRUCK);
            pickup.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND);
        }));
        at(305, mc -> shot(mc, "27_diesel_refused_by_car"));
        at(320, mc -> mc.stop());
    }

    // ---- semis and trailers: ./gradlew runClient -Pshowcase=semi ----

    private static TrailerEntity trailer(ServerLevel level, TrailerType type, double x, double z, float yaw) {
        TrailerEntity trailer = ModEntities.trailer(type).create(level);
        trailer.moveTo(x, -60.0, z, yaw, 0.0F);
        level.addFreshEntity(trailer);
        return trailer;
    }

    /** A trailer standing behind {@code tractor}, its kingpin on the fifth wheel, turned {@code angle} degrees. */
    static TrailerEntity behind(ServerLevel level, TrailerType type, CarEntity tractor, float angle) {
        float yaw = tractor.getYRot() + angle;
        float radians = yaw * net.minecraft.util.Mth.DEG_TO_RAD;
        net.minecraft.world.phys.Vec3 hitch = tractor.hitchPoint();
        return trailer(level, type, hitch.x + Math.sin(radians) * type.couplerForward(), hitch.z - Math.cos(radians) * type.couplerForward(), yaw);
    }

    static CarEntity spawned(ServerLevel level, CarType type, double x, double z, float yaw, double fuel) {
        CarEntity car = ModEntities.car(type).create(level);
        car.moveTo(x, -60.0, z, yaw, 0.0F);
        car.setFuel(type.tankCapacity() * fuel);
        level.addFreshEntity(car);
        return car;
    }

    private static void semiScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -50; x <= 50; x++) {
                    for (int z = -26; z <= 26; z++) {
                        BlockState ground = Math.floorMod(z, 12) == 6 && x % 4 != 0 ? Blocks.WHITE_CONCRETE.defaultBlockState()
                                : Blocks.GRAY_CONCRETE.defaultBlockState();
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ground);
                    }
                }
                // Row 1: a semi with a box trailer lined up behind it, ready to hitch, and a diesel pump.
                CarEntity semi = spawned(level, CarType.SEMI_TRUCK, 0.5, 0.5, -90.0F, 0.7);
                behind(level, TrailerType.BOX_TRAILER, semi, 0.0F);
                placePump(level, ModBlocks.DIESEL_PUMP.get(), new BlockPos(3, -60, -3), player, "fuel_dense", 9_000, 1450);
                // Row 2: a red semi pulling a tanker of diesel, swung round as if turning.
                CarEntity red = spawned(level, CarType.SEMI_TRUCK, 4.5, 12.5, -90.0F, 1.0);
                red.setColor(0xB02E26);
                TrailerEntity tanker = behind(level, TrailerType.TANKER_TRAILER, red, 25.0F);
                tanker.tank().fill(new FluidStack(fuel("fuel_dense"), 41_500), IFluidHandler.FluidAction.EXECUTE);
                tanker.startRiding(red, true);
                // Row 3: a car hauler with a sedan and a sports car aboard, standing on its own.
                TrailerEntity hauler = trailer(level, TrailerType.CAR_HAULER, -2.0, -12.5, -90.0F);
                spawned(level, CarType.SEDAN, -20.0, -12.5, -90.0F, 0.5).startRiding(hauler, true);
                spawned(level, CarType.SPORTS_CAR, -26.0, -12.5, -90.0F, 0.5).startRiding(hauler, true);
                spawned(level, CarType.PICKUP_TRUCK, -12.5, -16.5, -90.0F, 0.5);
                player.getInventory().clearContent();
                give(player, ModItems.car(CarType.SEMI_TRUCK), 1);
                for (TrailerType type : TrailerType.PRESETS) {
                    give(player, ModItems.trailer(type), 1);
                }
                give(player, ModItems.DIESEL_ENGINE.get(), 1);
                for (CarPart part : CarPart.values()) {
                    give(player, ModItems.part(CarType.SEMI_TRUCK, part), 1);
                }
            });
        });
        // The yard, from the side.
        at(80, mc -> look(mc, 26.0, -48.0, -26.0, 49.1F, 18.9F));
        at(140, mc -> shot(mc, "30_semi_yard"));
        // The semi's cab, three-quarters front.
        at(145, mc -> look(mc, 9.5, -60.0, -6.5, 47.0F, 6.8F));
        at(200, mc -> shot(mc, "31_semi_front"));
        // The rear three-quarters: fifth wheel, twin wheels, the trailer's front and landing legs.
        at(205, mc -> look(mc, -4.5, -60.0, -5.0, -28.6F, 11.0F));
        at(260, mc -> shot(mc, "32_fifth_wheel"));
        // The red rig from above: the tanker swung round behind it.
        at(265, mc -> look(mc, -2.0, -40.0, -1.0, 0.0F, 58.0F));
        at(320, mc -> shot(mc, "33_rig_from_above"));
        // The car hauler, loaded.
        at(325, mc -> look(mc, 6.5, -59.0, -20.5, 49.9F, 9.7F));
        at(380, mc -> shot(mc, "34_car_hauler"));
        // In the cab: the dashboard says the trailer can be hitched.
        at(385, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.SEMI_TRUCK, false), true)));
        at(420, mc -> shot(mc, "35_cab_hitch_hint"));
        at(425, mc -> PacketDistributor.sendToServer(new CarActionPayload(CarActionPayload.HITCH)));
        at(430, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(445, mc -> shot(mc, "36_hitched"));
        // Pull away and turn left: the trailer follows round.
        at(450, mc -> mc.options.keyUp.setDown(true));
        at(500, mc -> mc.options.keyLeft.setDown(true));
        at(530, mc -> shot(mc, "37_turning"));
        at(545, mc -> mc.options.keyLeft.setDown(false));
        at(565, mc -> shot(mc, "38_turned"));
        at(566, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(true);
        });
        at(600, mc -> mc.options.keyJump.setDown(false));
        // Night: the trailer's lights come on with the semi's.
        at(605, mc -> {
            server(mc, player -> player.serverLevel().setDayTime(18000));
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        });
        at(650, mc -> shot(mc, "39_night"));
        at(655, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().setDayTime(6000);
            });
        });
        // The tanker's screen.
        at(665, mc -> look(mc, -6.0, -60.0, 16.0, 180.0F, 10.0F));
        at(690, mc -> mc.level.getEntitiesOfClass(TrailerEntity.class, new net.minecraft.world.phys.AABB(-40, -70, -40, 40, -40, 40),
                t -> t.trailerType() == TrailerType.TANKER_TRAILER).forEach(t -> TrailerEntity.openTankerScreen.accept(t)));
        at(720, mc -> shot(mc, "40_tanker_screen"));
        at(725, mc -> mc.setScreen(null));
        // The items.
        at(730, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(760, mc -> shot(mc, "41_items"));
        // Building a semi at the Car Workbench, and its recipe in JEI.
        at(765, mc -> {
            mc.player.closeContainer();
            server(mc, player -> {
                BlockPos bench = new BlockPos(-6, -60, 20);
                player.serverLevel().setBlockAndUpdate(bench, ModBlocks.CAR_WORKBENCH.get().defaultBlockState());
                player.getInventory().clearContent();
                for (CarPart part : CarPart.values()) {
                    give(player, ModItems.part(CarType.SEMI_TRUCK, part), 1);
                }
                give(player, ModItems.DIESEL_ENGINE.get(), 1);
                give(player, ModItems.TIRE.get(), 4);
                player.openMenu(player.serverLevel().getBlockState(bench).getMenuProvider(player.serverLevel(), bench));
            });
        });
        at(785, mc -> clickCar(mc, CarType.SEMI_TRUCK.ordinal()));
        at(810, mc -> shot(mc, "42_workbench_semi"));
        at(815, mc -> jeiShow(true, new ItemStack(ModItems.car(CarType.SEMI_TRUCK))));
        at(845, mc -> shot(mc, "43_jei_semi_recipe"));
        at(850, mc -> jeiShow(true, new ItemStack(ModItems.trailer(TrailerType.TANKER_TRAILER))));
        at(880, mc -> shot(mc, "44_jei_tanker_recipe"));
        // A car hauler at the workbench, two tires short: no engine or interior slot for a trailer.
        at(885, mc -> {
            mc.player.closeContainer(); // hands the semi's parts back, so take them away after
            server(mc, player -> {
                BlockPos bench = new BlockPos(-6, -60, 20);
                player.closeContainer();
                player.getInventory().clearContent();
                give(player, ModItems.TRAILER_CHASSIS.get(), 1);
                give(player, ModItems.trailerBody(TrailerType.CAR_HAULER), 1);
                give(player, ModItems.TIRE.get(), 2);
                for (TrailerType type : TrailerType.PRESETS) {
                    give(player, ModItems.trailerBody(type), 1);
                }
                player.openMenu(player.serverLevel().getBlockState(bench).getMenuProvider(player.serverLevel(), bench));
            });
        });
        at(905, mc -> clickCar(mc, CarType.PRESETS.length + TrailerType.CAR_HAULER.ordinal()));
        at(930, mc -> shot(mc, "45_workbench_car_hauler"));
        at(932, mc -> {
            if (mc.screen instanceof CarWorkbenchScreen screen) {
                int left = (screen.width - 236) / 2;
                int top = (screen.height - 212) / 2;
                hover(mc, left + 8 + 24 * (CarType.PRESETS.length + TrailerType.TANKER_TRAILER.ordinal()) + 11, top + 17 + 11);
            }
        });
        at(955, mc -> shot(mc, "46_workbench_trailer_tooltip"));
        at(960, mc -> mc.stop());
    }

    // ---- motorcycles: ./gradlew runClient -Pshowcase=bikes ----

    private static void bikeScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -40; x <= 40; x++) {
                    for (int z = -20; z <= 20; z++) {
                        BlockState ground = Math.floorMod(z, 12) == 6 && x % 4 != 0 ? Blocks.WHITE_CONCRETE.defaultBlockState()
                                : Blocks.GRAY_CONCRETE.defaultBlockState();
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ground);
                    }
                }
                // Parked in a row, angled like at a bike rack: over on their kickstands.
                spawned(level, CarType.SPORT_BIKE, 0.5, 0.5, -90.0F, 0.8);
                spawned(level, CarType.CRUISER, 0.5, 3.5, -90.0F, 0.8);
                spawned(level, CarType.DIRT_BIKE, 0.5, 6.5, -90.0F, 0.8);
                spawned(level, CarType.SCOOTER, 0.5, 9.5, -90.0F, 0.8);
                spawned(level, CarType.SEDAN, -9.0, 4.5, -90.0F, 0.5);
                player.getInventory().clearContent();
                for (CarType type : new CarType[] {CarType.SPORT_BIKE, CarType.CRUISER, CarType.DIRT_BIKE, CarType.SCOOTER}) {
                    give(player, ModItems.car(type), 1);
                }
                give(player, ModItems.MOTORCYCLE_ENGINE.get(), 1);
                for (CarPart part : CarPart.values()) {
                    give(player, ModItems.part(CarType.CRUISER, part), 1);
                }
            });
        });
        at(80, mc -> look(mc, 7.0, -59.0, -4.0, 40.0F, 16.0F));
        at(130, mc -> shot(mc, "50_bikes_parked"));
        at(135, mc -> look(mc, 2.5, -60.0, -3.0, 20.0F, 12.0F));
        at(185, mc -> shot(mc, "51_bikes_side"));
        at(190, mc -> look(mc, 4.0, -60.0, 13.0, 140.0F, 14.0F));
        at(240, mc -> shot(mc, "52_scooter_and_dirt_bike"));
        // Ride the sport bike, with the cruiser's rider behind.
        at(245, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.SPORT_BIKE), true)));
        at(275, mc -> shot(mc, "53_sport_bike_seat"));
        at(280, mc -> mc.options.keyUp.setDown(true));
        at(330, mc -> mc.options.keyLeft.setDown(true));
        at(342, mc -> shot(mc, "54_leaning_first_person"));
        at(343, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(352, mc -> shot(mc, "55_leaning_third_person"));
        at(353, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(362, mc -> shot(mc, "56_leaning_front"));
        at(378, mc -> {
            mc.options.keyLeft.setDown(false);
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        at(400, mc -> shot(mc, "57_upright"));
        at(402, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(true);
        });
        at(440, mc -> mc.options.keyJump.setDown(false));
        at(445, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> player.stopRiding());
        });
        // The cruiser's saddlebags.
        at(455, mc -> server(mc, player -> {
            CarEntity cruiser = car(player.serverLevel(), CarType.CRUISER);
            player.teleportTo(player.serverLevel(), cruiser.getX() + 1.5, cruiser.getY(), cruiser.getZ(), 90.0F, 30.0F);
            cruiser.bed().setItem(0, new ItemStack(net.minecraft.world.item.Items.BREAD, 12));
            cruiser.bed().setItem(4, new ItemStack(net.minecraft.world.item.Items.MAP));
            player.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, p) ->
                    new net.minecraft.world.inventory.ChestMenu(net.minecraft.world.inventory.MenuType.GENERIC_9x1, id, inventory, cruiser.bed(), 1),
                    net.minecraft.network.chat.Component.translatable(CarType.CRUISER.storageKey())));
        }));
        at(480, mc -> shot(mc, "58_saddlebags"));
        at(482, mc -> mc.player.closeContainer());
        // Building a cruiser at the workbench, and the scooter in JEI.
        at(490, mc -> server(mc, player -> {
            BlockPos bench = new BlockPos(-6, -60, -10);
            player.teleportTo(player.serverLevel(), -6.5, -60.0, -7.5, 180.0F, 30.0F);
            player.serverLevel().setBlockAndUpdate(bench, ModBlocks.CAR_WORKBENCH.get().defaultBlockState());
            give(player, ModItems.TIRE.get(), 1);
            player.openMenu(player.serverLevel().getBlockState(bench).getMenuProvider(player.serverLevel(), bench));
        }));
        at(510, mc -> clickCar(mc, CarType.CRUISER.ordinal()));
        at(535, mc -> shot(mc, "59_workbench_cruiser"));
        at(540, mc -> jeiShow(true, new ItemStack(ModItems.car(CarType.SCOOTER))));
        at(570, mc -> shot(mc, "60_jei_scooter"));
        at(575, mc -> mc.player.closeContainer());
        at(585, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(610, mc -> shot(mc, "61_items"));
        at(620, mc -> mc.stop());
    }

    // ---- the second wave of cars: ./gradlew runClient -Pshowcase=cars2 ----

    private static void moreCarsScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -40; x <= 40; x++) {
                    for (int z = -24; z <= 24; z++) {
                        BlockState ground = z > 14 ? Blocks.GRASS_BLOCK.defaultBlockState()
                                : Math.floorMod(z, 12) == 6 && x % 4 != 0 ? Blocks.WHITE_CONCRETE.defaultBlockState()
                                : Blocks.GRAY_CONCRETE.defaultBlockState();
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ground);
                    }
                }
                // Gasoline in front, diesel behind, all facing east.
                spawned(level, CarType.HATCHBACK, -12.0, 0.5, -90.0F, 0.6);
                spawned(level, CarType.MUSCLE_CAR, -6.0, 0.5, -90.0F, 0.6);
                spawned(level, CarType.CONVERTIBLE, 0.0, 0.5, -90.0F, 0.6);
                spawned(level, CarType.MINIVAN, 6.0, 0.5, -90.0F, 0.6);
                spawned(level, CarType.DELIVERY_VAN, -14.0, 7.5, -90.0F, 0.6);
                spawned(level, CarType.HEAVY_PICKUP, -8.0, 7.5, -90.0F, 0.6);
                spawned(level, CarType.FARM_TRACTOR, -2.0, 7.5, -90.0F, 0.6);
                spawned(level, CarType.CITY_BUS, 7.0, 7.5, -90.0F, 0.6);
                player.getInventory().clearContent();
                for (CarType type : new CarType[] {CarType.HATCHBACK, CarType.MUSCLE_CAR, CarType.CONVERTIBLE, CarType.MINIVAN,
                        CarType.DELIVERY_VAN, CarType.CITY_BUS, CarType.HEAVY_PICKUP, CarType.FARM_TRACTOR}) {
                    give(player, ModItems.car(type), 1);
                }
            });
        });
        at(80, mc -> look(mc, 12.0, -57.0, -8.0, 50.0F, 18.0F));
        at(130, mc -> shot(mc, "70_gas_cars_front"));
        at(135, mc -> look(mc, -20.0, -57.0, -6.0, -55.0F, 16.0F));
        at(185, mc -> shot(mc, "71_gas_cars_rear"));
        at(190, mc -> look(mc, -20.0, -56.5, 16.0, -125.0F, 16.0F));
        at(240, mc -> shot(mc, "72_diesel_rear"));
        at(245, mc -> look(mc, 18.0, -56.5, 15.0, 120.0F, 14.0F));
        at(295, mc -> shot(mc, "73_bus_front"));
        // Riding in the bus: driver's seat, then third person.
        at(300, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.CITY_BUS), true)));
        at(330, mc -> shot(mc, "74_bus_driver"));
        at(332, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(350, mc -> shot(mc, "75_bus_third_person"));
        at(352, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> player.stopRiding());
        });
        // The tractor in the field, and the van's cargo area.
        at(360, mc -> look(mc, 3.0, -58.0, 13.0, 150.0F, 18.0F));
        at(400, mc -> shot(mc, "76_tractor"));
        at(405, mc -> server(mc, player -> {
            CarEntity van = car(player.serverLevel(), CarType.DELIVERY_VAN);
            player.teleportTo(player.serverLevel(), van.getX(), van.getY(), van.getZ() - 2.5, 0.0F, 20.0F);
            van.bed().setItem(0, new ItemStack(net.minecraft.world.item.Items.CHEST, 16));
            van.bed().setItem(30, new ItemStack(net.minecraft.world.item.Items.OAK_LOG, 64));
            van.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND);
            player.setShiftKeyDown(true);
            van.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND);
            player.setShiftKeyDown(false);
        }));
        at(430, mc -> shot(mc, "77_van_cargo"));
        at(432, mc -> mc.player.closeContainer());
        at(440, mc -> jeiShow(true, new ItemStack(ModItems.car(CarType.CITY_BUS))));
        at(470, mc -> shot(mc, "78_jei_bus"));
        at(475, mc -> mc.setScreen(null));
        at(480, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(505, mc -> shot(mc, "79_items"));
        at(515, mc -> mc.stop());
    }

    // ---- what every driver sees, looking ahead and down at the dash: ./gradlew runClient -Pshowcase=driver:sedan,semi_truck ----
    // ---- or with the wipers going, from inside and out: ./gradlew runClient -Pshowcase=driver_rain:sedan ----

    private static void driverScript(List<String> only, boolean rain) {
        List<CarType> cars = new ArrayList<>();
        boolean custom = MODE.startsWith("driver_custom"); // finished custom cars, instead of the ones that come that way
        for (CarType type : CarType.values()) {
            if ((only.isEmpty() || only.contains(type.id())) && !(rain && type.isBike()) && type.isCustom() == custom) {
                cars.add(type);
            }
        }
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                if (rain) {
                    level.setWeatherParameters(0, 12000, true, false);
                }
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                player.getInventory().clearContent();
                for (int i = 0; i < 3; i++) {
                    level.setBlockAndUpdate(new BlockPos(-6 + i * 6, -60, 24), Blocks.RED_CONCRETE.defaultBlockState());
                }
            });
        });
        int t = 60;
        for (CarType type : cars) {
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                player.stopRiding();
                level.getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(-20, -70, -20, 20, -40, 20)).forEach(net.minecraft.world.entity.Entity::discard);
                CarEntity car = custom ? custom(level, type, com.reiko.cars.custom.Examples.of(type), 0.5, 0.5, 0.0F) : spawned(level, type, 0.5, 0.5, 0.0F, 0.9);
                player.startRiding(car, true);
            }));
            if (rain) {
                at(t + 4, mc -> turnHead(mc, 0.0F, 0.0F));
                at(t + 27, mc -> shot(mc, "rain_" + type.id() + "_1ahead"));
                at(t + 28, mc -> {
                    mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                    turnHead(mc, 20.0F, 10.0F);
                });
                at(t + 34, mc -> shot(mc, "rain_" + type.id() + "_2front"));
                at(t + 35, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
                t += 37;
                continue;
            }
            at(t + 5, mc -> turnHead(mc, 0.0F, 0.0F));
            at(t + 9, mc -> shot(mc, "driver_" + type.id() + "_1ahead"));
            at(t + 10, mc -> turnHead(mc, 0.0F, 35.0F));
            at(t + 13, mc -> shot(mc, "driver_" + type.id() + "_2down"));
            t += 15;
        }
        at(t + 5, mc -> mc.stop());
    }

    static void turnHead(Minecraft minecraft, float yaw, float pitch) {
        minecraft.player.setYRot(yaw);
        minecraft.player.yRotO = yaw;
        minecraft.player.setXRot(pitch);
        minecraft.player.xRotO = pitch;
    }

    // ---- every model from four sides: ./gradlew runClient -Pshowcase=gallery:sedan,box_trailer,pumps ----

    private static final int GALLERY_SPAN = 150;

    /** A camera at (dx, dy, dz) blocks from (tx, ty, tz), looking at it. */
    static void aim(Minecraft minecraft, double tx, double ty, double tz, double dx, double dy, double dz) {
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dx, -dz));
        float pitch = (float) Math.toDegrees(Math.atan2(dy, horizontal));
        look(minecraft, tx + dx, ty + dy - 1.62, tz + dz, yaw, pitch);
    }

    private static void galleryScript(String list) {
        List<String> names = new ArrayList<>();
        if (list.isEmpty()) {
            for (CarType type : CarType.PRESETS) {
                names.add(type.id());
            }
            for (TrailerType type : TrailerType.PRESETS) {
                names.add(type.id());
            }
            names.add("pumps");
        } else {
            names.addAll(List.of(list.split(",")));
        }
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -14; x <= 14; x++) {
                    for (int z = -14; z <= 14; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), (x + z & 1) == 0
                                ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
                    }
                }
                player.getInventory().clearContent();
            });
        });
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            int t = 60 + i * GALLERY_SPAN;
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(-20, -70, -20, 20, -40, 20),
                        e -> e instanceof CarEntity || e instanceof TrailerEntity).forEach(net.minecraft.world.entity.Entity::discard);
                for (int x = -3; x <= 3; x++) {
                    for (int y = -60; y <= -58; y++) {
                        level.setBlockAndUpdate(new BlockPos(x, y, 0), Blocks.AIR.defaultBlockState());
                    }
                }
                if (name.equals("pumps")) {
                    placePump(level, new BlockPos(-2, -60, 0), player, "fuel_light", 8_000, 375);
                    placePump(level, ModBlocks.DIESEL_PUMP.get(), new BlockPos(0, -60, 0), player, "fuel_dense", 4_000, 1450);
                    level.setBlockAndUpdate(new BlockPos(2, -60, 0), ModBlocks.CAR_WORKBENCH.get().defaultBlockState()
                            .setValue(CarWorkbenchBlock.FACING, Direction.NORTH));
                    return;
                }
                for (CarType type : CarType.PRESETS) {
                    if (type.id().equals(name)) {
                        spawned(level, type, 0.5, 0.5, 0.0F, 0.5);
                    }
                }
                for (TrailerType type : TrailerType.PRESETS) {
                    if (type.id().equals(name)) {
                        trailer(level, type, 0.5, 0.5, 0.0F);
                    }
                }
            }));
            // Sizes: how far back to stand, and the middle of the thing, in blocks.
            double length = 3.0;
            double height = 1.6;
            for (CarType type : CarType.PRESETS) {
                if (type.id().equals(name)) {
                    length = type.length;
                    height = type.height;
                }
            }
            for (TrailerType type : TrailerType.PRESETS) {
                if (type.id().equals(name)) {
                    length = type.length;
                    height = type.height * 0.8;
                }
            }
            double far = Math.max(3.0, length * 0.8);
            double cx = name.equals("pumps") ? 0.5 : 0.5;
            double cy = -60.0 + height * 0.45;
            double cz = name.equals("pumps") ? 0.5 : 0.5;
            // Facing south (+z): its left is east (+x).
            at(t + 10, mc -> aim(mc, cx, cy, cz, far * 0.62, far * 0.38, far * 0.78));
            at(t + 45, mc -> shot(mc, "gallery_" + name + "_1front"));
            at(t + 50, mc -> aim(mc, cx, cy, cz, -far * 0.62, far * 0.36, -far * 0.78));
            at(t + 80, mc -> shot(mc, "gallery_" + name + "_2rear"));
            at(t + 85, mc -> aim(mc, cx, cy, cz, far * 1.02, far * 0.12, 0.0));
            at(t + 110, mc -> shot(mc, "gallery_" + name + "_3side"));
            at(t + 115, mc -> aim(mc, cx, cy, cz, far * 0.18, far * 0.9, far * 0.2));
            at(t + 145, mc -> shot(mc, "gallery_" + name + "_4above"));
        }
        at(60 + names.size() * GALLERY_SPAN + 10, mc -> mc.stop());
    }

    // ---- the whole fleet with plates and livery, crashed and dirty: ./gradlew runClient -Pshowcase=fleet:sedan,taxi ----

    private static final int FLEET_SPAN = 9;

    private static void fleetScript(List<String> only) {
        List<CarType> cars = new ArrayList<>();
        for (CarType type : CarType.PRESETS) {
            if (only.isEmpty() || only.contains(type.id())) {
                cars.add(type);
            }
        }
        List<TrailerType> trailers = new ArrayList<>();
        for (TrailerType type : TrailerType.PRESETS) {
            if (only.isEmpty() || only.contains(type.id())) {
                trailers.add(type);
            }
        }
        List<CarEntity> parked = new ArrayList<>();
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 6 - 2.5) * 14.0, (i / 6 - 3) * 16.0};
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                player.getInventory().clearContent();
                for (int i = 0; i < cars.size(); i++) {
                    double[] at = place.apply(i);
                    CarEntity car = spawned(level, cars.get(i), at[0], at[1], 0.0F, 0.5);
                    car.setOwner(player);
                    car.setPlate("RKO 427");
                    parked.add(car);
                }
                for (int i = 0; i < trailers.size(); i++) {
                    double[] at = place.apply(cars.size() + i);
                    trailer(level, trailers.get(i), at[0], at[1], 0.0F);
                }
            });
        });
        com.reiko.cars.car.CarDamage crash = com.reiko.cars.car.CarDamage.NONE.withDent(com.reiko.cars.car.CarDamage.Zone.FRONT, 0.85F)
                .withDent(com.reiko.cars.car.CarDamage.Zone.LEFT, 0.5F)
                .withWindow(com.reiko.cars.car.CarDamage.WINDSHIELD, com.reiko.cars.car.CarDamage.CRACKED)
                .withWindow(com.reiko.cars.car.CarDamage.LEFT_WINDOW, com.reiko.cars.car.CarDamage.SHATTERED)
                .withLight(com.reiko.cars.car.CarDamage.FRONT_LEFT, true);
        int t = 70;
        for (String state : List.of("0plain", "1front", "2rear", "3crashed", "4dirty")) {
            if (state.equals("1front")) {
                at(t, mc -> server(mc, player -> parked.forEach(
                        car -> car.setLivery(com.reiko.cars.tuning.Livery.of(27, net.minecraft.world.item.DyeColor.MAGENTA)))));
                t += 6;
            } else if (state.equals("3crashed")) {
                at(t, mc -> server(mc, player -> parked.forEach(car -> car.setCondition(new com.reiko.cars.car.CarCondition(1.0F, 1.0F, 1.0F, 1.0F, 0.6F, crash)))));
                t += 6;
            } else if (state.equals("4dirty")) {
                at(t, mc -> server(mc, player -> parked.forEach(car -> {
                    car.setCondition(new com.reiko.cars.car.CarCondition(1.0F, 1.0F, 1.0F, 1.0F, 1.0F, com.reiko.cars.car.CarDamage.NONE));
                    car.setDirt(0.9F);
                })));
                t += 6;
            }
            for (int i = 0; i < cars.size() + (state.charAt(0) < '3' ? trailers.size() : 0); i++) {
                boolean car = i < cars.size();
                String id = car ? cars.get(i).id() : trailers.get(i - cars.size()).id();
                double far = Math.max(2.4, (car ? cars.get(i).length : trailers.get(i - cars.size()).length * 1.2) * 0.9);
                double height = car ? cars.get(i).height : trailers.get(i - cars.size()).height;
                double[] at = place.apply(i);
                double side = state.equals("2rear") ? -1.0 : 1.0;
                at(t, mc -> aim(mc, at[0], -60.0 + height * 0.45, at[1], far * 0.62, far * 0.34, side * far * 0.78));
                at(t + FLEET_SPAN - 1, mc -> shot(mc, "fleet_" + id + "_" + state));
                t += FLEET_SPAN;
            }
        }
        at(t + 5, mc -> mc.stop());
    }

    // ---- a finished custom car on every frame, and one going together: ./gradlew runClient -Pshowcase=custom:sport_frame,stages ----

    static com.reiko.cars.custom.CustomCar custom(ServerLevel level, CarType type, com.reiko.cars.custom.Build build, double x, double z, float yaw) {
        com.reiko.cars.custom.CustomCar car = (com.reiko.cars.custom.CustomCar) ModEntities.car(type).create(level);
        car.moveTo(x, -60.0, z, yaw, 0.0F);
        car.setBuild(build);
        car.setColor(com.reiko.cars.custom.Examples.color(type));
        car.setFuel(car.tankCapacity() * 0.6);
        car.setCharge(1.0F);
        car.setNitrous(1.0F);
        level.addFreshEntity(car);
        return car;
    }

    /** The first {@code groups} groups of parts of the car for {@code type}. */
    private static com.reiko.cars.custom.Build stage(CarType type, int groups) {
        com.reiko.cars.custom.Build whole = com.reiko.cars.custom.Examples.of(type);
        com.reiko.cars.custom.Build build = com.reiko.cars.custom.Build.EMPTY;
        for (com.reiko.cars.custom.PartSlot slot : whole.slots()) {
            if (switch (slot.kind.group) {
                case MECHANICAL -> groups >= (slot == com.reiko.cars.custom.PartSlot.PEGS || slot == com.reiko.cars.custom.PartSlot.KICKSTAND ? 2 : 1);
                case WHEELS, INTERIOR -> groups >= 2;
                default -> groups >= 3;
            }) {
                build = build.with(slot, whole.get(slot));
            }
        }
        return build;
    }

    // ---- selling, painting and drawing a custom car: ./gradlew runClient -Pshowcase=trade ----

    private static com.reiko.cars.custom.Blueprint cruiserPlan() {
        return new com.reiko.cars.custom.Blueprint("Sunday Cruiser", "Dee", CarType.CRUISER_FRAME, com.reiko.cars.custom.Examples.of(CarType.CRUISER_FRAME),
                com.reiko.cars.custom.Examples.color(CarType.CRUISER_FRAME), livery(CarType.CRUISER_FRAME));
    }

    private static void tradeScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                level.setBlockAndUpdate(TUNER, ModBlocks.TUNING_BENCH.get().defaultBlockState()
                        .setValue(com.reiko.cars.tuning.TuningBenchBlock.FACING, Direction.SOUTH));
                level.setBlockAndUpdate(DESK, ModBlocks.DEALERSHIP.get().defaultBlockState()
                        .setValue(com.reiko.cars.sale.DealershipBlock.FACING, Direction.NORTH));
                level.setBlockAndUpdate(BENCH, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH));
                ServerPlayer dee = extraPlayer(level.getServer(), "Dee");
                EconomyService.INSTANCE.deposit(level.getServer(), dee.getUUID(), 5_000_000, "showcase");
                desk(player).setOwner(dee);
                desk(player).setCustomPercent(85);
                var painted = custom(level, CarType.HOT_ROD_FRAME, com.reiko.cars.custom.Examples.of(CarType.HOT_ROD_FRAME), 20.0, 6.0, -90.0F);
                painted.setOwner(player);
                var worn = custom(level, CarType.PICKUP_FRAME, com.reiko.cars.custom.Examples.of(CarType.PICKUP_FRAME), 2.0, 10.0, 160.0F);
                worn.setOwner(player);
                worn.setCondition(new CarCondition(0.6F, 0.9F, 0.5F, 0.7F, 0.8F));
                worn.setDirt(0.5F);
                var started = custom(level, CarType.CRUISER_FRAME, stage(CarType.CRUISER_FRAME, 1), -8.0, 3.0, 0.0F);
                started.setOwner(player);
                player.getInventory().clearContent();
                player.setGameMode(GameType.SURVIVAL);
                give(player, net.minecraft.world.item.Items.IRON_INGOT, 100);
                give(player, net.minecraft.world.item.Items.GLASS_PANE, 24);
                give(player, ModItems.customPart(com.reiko.cars.custom.CustomParts.get("rim_wire")), 3);
                give(player, ModItems.customPart(com.reiko.cars.custom.CustomParts.get("hood_dome")), 1);
                Purse.give(player, 50_000);
            });
        });
        // Flames on the hot rod.
        at(50, mc -> server(mc, player -> {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.teleportTo(player.serverLevel(), 20.5, -60.0, 2.5, 180.0F, 30.0F);
            com.reiko.cars.tuning.TuningBenchMenu.open(player, tuner(player));
        }));
        at(65, mc -> shot(mc, "trade_01_tune_custom"));
        at(66, mc -> clickAt(mc, 74, 22));
        at(68, mc -> hoverOn(mc, 2, 2));
        at(74, mc -> shot(mc, "trade_02_livery_plain"));
        at(75, mc -> clickAt(mc, 180, 32 + 12 + 72 + 22 + 16 + 6)); // another style of flames, and some
        at(76, mc -> clickAt(mc, 30, 32 + 12 + 72 + 22 + 32 + 6)); // then the second color
        at(77, mc -> clickAt(mc, 30, 32 + 12 + 72 + 22 + 48 + 3 + 5));
        at(78, mc -> hoverOn(mc, 2, 2));
        at(90, mc -> shot(mc, "trade_03_livery_flames"));
        at(92, mc -> mc.player.closeContainer());
        // Trading in the worn pickup.
        at(94, mc -> server(mc, player -> {
            player.teleportTo(player.serverLevel(), 4.5, -60.0, 1.5, 0.0F, 30.0F);
            com.reiko.cars.sale.DealershipMenu.open(player, desk(player));
        }));
        at(104, mc -> clickAt(mc, 103, 22));
        at(118, mc -> shot(mc, "trade_04_trade_in"));
        at(120, mc -> mc.player.closeContainer());
        at(122, mc -> server(mc, player -> {
            desk(player).setOwner(player);
            com.reiko.cars.sale.DealershipMenu.open(player, desk(player));
        }));
        at(132, mc -> shot(mc, "trade_05_lot"));
        at(133, mc -> clickAt(mc, 103, 22));
        at(136, mc -> {
            clickAt(mc, 12, 37); // back from the first is the last
            hoverOn(mc, 2, 2);
        });
        at(146, mc -> shot(mc, "trade_06_custom_offer"));
        at(148, mc -> mc.player.closeContainer());
        at(150, mc -> server(mc, player -> {
            player.teleportTo(player.serverLevel(), 20.5, -60.0, 2.5, 0.0F, 30.0F);
            com.reiko.cars.sale.CarSaleMenu.open(player, car(player.serverLevel(), CarType.HOT_ROD_FRAME));
        }));
        at(165, mc -> shot(mc, "trade_07_for_sale"));
        at(167, mc -> mc.player.closeContainer());
        // Blueprints: a blank one, a friend's code, and one being built to.
        at(170, mc -> {
            server(mc, player -> player.teleportTo(player.serverLevel(), -5.0, -60.0, 0.5, 60.0F, 20.0F));
            hold(mc, new ItemStack(ModItems.BLUEPRINT.get(), 3));
        });
        at(180, mc -> com.reiko.cars.client.custom.BlueprintScreen.open(net.minecraft.world.InteractionHand.MAIN_HAND, null));
        at(190, mc -> shot(mc, "trade_08_blank"));
        at(191, mc -> {
            mc.keyboardHandler.setClipboard(cruiserPlan().code().substring(0, 200));
            pressButton(mc, "gui.reikocars.blueprint.paste");
        });
        at(194, mc -> shot(mc, "trade_08_cut_short"));
        at(195, mc -> {
            mc.keyboardHandler.setClipboard("Try this! " + cruiserPlan().code());
            pressButton(mc, "gui.reikocars.blueprint.paste");
        });
        at(205, mc -> shot(mc, "trade_09_pasted"));
        at(207, mc -> pressButton(mc, "gui.reikocars.blueprint.draw"));
        at(215, mc -> shot(mc, "trade_10_drawn"));
        at(217, mc -> hold(mc, com.reiko.cars.custom.BlueprintItem.stack(cruiserPlan())));
        at(225, mc -> com.reiko.cars.client.custom.BlueprintScreen.open(net.minecraft.world.InteractionHand.MAIN_HAND, null));
        at(227, mc -> hover(mc, 2.0, 2.0)); // so no tooltip's in the way: opening a screen puts the mouse in its middle
        at(236, mc -> shot(mc, "trade_11_parts"));
        at(238, mc -> pressButton(mc, "gui.reikocars.blueprint.copy"));
        at(242, mc -> pressButton(mc, "gui.reikocars.blueprint.materials"));
        at(255, mc -> shot(mc, "trade_12_materials"));
        at(257, mc -> mc.setScreen(null));
        // The Parts Bench's page for it.
        at(260, mc -> server(mc, player -> {
            player.teleportTo(player.serverLevel(), BENCH.getX() + 0.5, -60.0, BENCH.getZ() - 1.5, 0.0F, 30.0F);
            player.openMenu(player.serverLevel().getBlockState(BENCH).getMenuProvider(player.serverLevel(), BENCH));
        }));
        at(275, mc -> pressButton(mc, "gui.reikocars.parts_bench.blueprint"));
        at(276, mc -> hover(mc, 2.0, 2.0));
        at(290, mc -> shot(mc, "trade_13_bench"));
        at(295, mc -> mc.stop());
    }

    /** Presses the open screen's button that says {@code key}. */
    private static void pressButton(Minecraft minecraft, String key) {
        String label = net.minecraft.network.chat.Component.translatable(key).getString();
        for (var child : minecraft.screen == null ? List.<net.minecraft.client.gui.components.events.GuiEventListener>of() : List.copyOf(minecraft.screen.children())) {
            if (child instanceof net.minecraft.client.gui.components.Button button && button.visible && button.getMessage().getString().equals(label)) {
                button.onPress();
                return;
            }
        }
        ReikoCars.LOGGER.warn("Showcase: there's no {} button", label);
    }

    // ---- every way to paint a custom car: ./gradlew runClient -Pshowcase=liveries (or liveries:sport_frame,van_frame) ----

    private static com.reiko.cars.tuning.Livery livery(CarType type) {
        com.reiko.cars.tuning.Livery plain = com.reiko.cars.tuning.Livery.PLAIN;
        int fire = com.reiko.cars.tuning.Livery.FIRE;
        return switch (type) {
            case HOT_ROD_FRAME -> plain.withFlames(fire, com.reiko.cars.tuning.Livery.Flames.NOSE);
            case SPORT_FRAME -> com.reiko.cars.tuning.Livery.of(27, DyeColor.WHITE);
            case CRUISER_FRAME -> plain.withSecond(DyeColor.WHITE, com.reiko.cars.tuning.Livery.TwoTone.SWEEP);
            case COMPACT_FRAME -> com.reiko.cars.tuning.Livery.of(8, null).withStripes(DyeColor.ORANGE, com.reiko.cars.tuning.Livery.Stripes.OFFSET);
            case MIDSIZE_FRAME -> com.reiko.cars.tuning.Livery.of(12, null).withSecond(DyeColor.WHITE, com.reiko.cars.tuning.Livery.TwoTone.ROOF);
            case PICKUP_FRAME -> plain.withFlames(com.reiko.cars.tuning.Livery.color(DyeColor.WHITE), com.reiko.cars.tuning.Livery.Flames.WHEELS);
            case VAN_FRAME -> com.reiko.cars.tuning.Livery.of(5, null).withSecond(DyeColor.PURPLE, com.reiko.cars.tuning.Livery.TwoTone.SLANT);
            case BUGGY_FRAME -> com.reiko.cars.tuning.Livery.of(64, null).withStripes(DyeColor.BLACK, com.reiko.cars.tuning.Livery.Stripes.SINGLE);
            case LIMO_FRAME -> plain.withStripes(DyeColor.YELLOW, com.reiko.cars.tuning.Livery.Stripes.SIDE)
                    .withSecond(DyeColor.RED, com.reiko.cars.tuning.Livery.TwoTone.LOWER);
            case MICRO_FRAME -> com.reiko.cars.tuning.Livery.of(3, null).withFlames(com.reiko.cars.tuning.Livery.color(DyeColor.MAGENTA),
                    com.reiko.cars.tuning.Livery.Flames.NOSE);
            case OFF_ROAD_FRAME -> plain.withFlames(fire, com.reiko.cars.tuning.Livery.Flames.LONG);
            default -> plain.withFlames(com.reiko.cars.tuning.Livery.color(DyeColor.LIGHT_BLUE), com.reiko.cars.tuning.Livery.Flames.LONG)
                    .withSecond(DyeColor.WHITE, com.reiko.cars.tuning.Livery.TwoTone.ROOF);
        };
    }

    private static void liveriesScript(List<String> only) {
        List<CarType> types = java.util.Arrays.stream(CarType.values()).filter(type -> type.isCustom() && (only.isEmpty() || only.contains(type.id()))).toList();
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                for (int i = 0; i < types.size(); i++) {
                    CarType type = types.get(i);
                    custom(player.serverLevel(), type, com.reiko.cars.custom.Examples.of(type), (i % 4 - 1.5) * 16.0, (i / 4 - 1) * 18.0, 0.0F).setLivery(livery(type));
                }
            });
        });
        int t = 60;
        for (int view = 0; view < 3; view++) {
            for (int i = 0; i < types.size(); i++) {
                CarType type = types.get(i);
                double x = (i % 4 - 1.5) * 16.0;
                double z = (i / 4 - 1) * 18.0;
                double far = Math.max(2.4, type.length * 0.8);
                int angle = view;
                at(t, mc -> {
                    switch (angle) {
                        case 0 -> aim(mc, x, -60.0 + type.height * 0.45, z, far * 0.7, far * 0.4, far * 0.75);
                        case 1 -> aim(mc, x, -60.0 + type.height * 0.45, z, -far * 0.7, far * 0.4, -far * 0.75);
                        default -> aim(mc, x, -60.0 + type.height * 0.45, z, -far, 0.3, 0.0);
                    }
                });
                at(t + FLEET_SPAN - 1, mc -> shot(mc, "livery_" + type.id() + "_" + angle));
                t += FLEET_SPAN;
            }
        }
        at(t + 5, Minecraft::stop);
    }

    // ---- every finish of paint: ./gradlew runClient -Pshowcase=paint (or paint:day,roof,regular,colors) ----

    private static final int[] PAINTS = {
            com.reiko.cars.paint.Paint.of(0xB02E26, com.reiko.cars.paint.PaintFinish.STANDARD, null),
            com.reiko.cars.paint.Paint.of(0xB02E26, com.reiko.cars.paint.PaintFinish.GLOSS, null),
            com.reiko.cars.paint.Paint.of(0x3C4A3E, com.reiko.cars.paint.PaintFinish.MATTE, null),
            com.reiko.cars.paint.Paint.of(0x2F5FB4, com.reiko.cars.paint.PaintFinish.METALLIC, null),
            com.reiko.cars.paint.Paint.of(0x1E8A5A, com.reiko.cars.paint.PaintFinish.FLAKE, null),
            com.reiko.cars.paint.Paint.of(0xD0201C, com.reiko.cars.paint.PaintFinish.CANDY, null),
            com.reiko.cars.paint.Paint.of(0xE8E4EE, com.reiko.cars.paint.PaintFinish.PEARL, DyeColor.PINK),
            com.reiko.cars.paint.Paint.of(0xD8DCE0, com.reiko.cars.paint.PaintFinish.CHROME, null),
            com.reiko.cars.paint.Paint.of(0x14A08C, com.reiko.cars.paint.PaintFinish.SHIFT, DyeColor.PURPLE)};

    private static final int[] MORE_PAINTS = {
            com.reiko.cars.paint.Paint.of(0x18181C, com.reiko.cars.paint.PaintFinish.GLOSS, null),
            com.reiko.cars.paint.Paint.of(0x18181C, com.reiko.cars.paint.PaintFinish.MATTE, null),
            com.reiko.cars.paint.Paint.of(0xB4B8BE, com.reiko.cars.paint.PaintFinish.METALLIC, null),
            com.reiko.cars.paint.Paint.of(0x7A2FC0, com.reiko.cars.paint.PaintFinish.FLAKE, null),
            com.reiko.cars.paint.Paint.of(0x1C48C8, com.reiko.cars.paint.PaintFinish.CANDY, null),
            com.reiko.cars.paint.Paint.of(0x2A1C40, com.reiko.cars.paint.PaintFinish.PEARL, DyeColor.CYAN),
            com.reiko.cars.paint.Paint.of(0xE0A830, com.reiko.cars.paint.PaintFinish.CHROME, null),
            com.reiko.cars.paint.Paint.of(0xD04A9C, com.reiko.cars.paint.PaintFinish.CHROME, null),
            com.reiko.cars.paint.Paint.of(0xC8A020, com.reiko.cars.paint.PaintFinish.SHIFT, DyeColor.RED)};

    private static String paintName(int paint) {
        return com.reiko.cars.paint.Paint.finish(paint).id();
    }

    /** A booth 9 by 11 inside, open to the south, with its console in a corner; {@code floor} is where its middle is. */
    private static void booth(ServerLevel level, BlockPos floor) {
        BlockState wall = ModBlocks.BOOTH_WALL.get().defaultBlockState();
        for (int x = -4; x <= 4; x++) {
            for (int z = -6; z <= 5; z++) {
                for (int y = 0; y <= 5; y++) {
                    boolean side = Math.abs(x) == 4 || z == -6;
                    BlockPos at = floor.offset(x, y, z);
                    boolean lamp = Math.floorMod(z, 3) == 1;
                    if (y == 5) {
                        level.setBlockAndUpdate(at, lamp && Math.abs(x) == 2 ? ModBlocks.BOOTH_LIGHT.get().defaultBlockState()
                                .setValue(com.reiko.cars.paint.BoothLightBlock.FACING, Direction.DOWN) : wall);
                    } else if (side && z == -6 && Math.abs(x) < 4) {
                        level.setBlockAndUpdate(at, wall);
                    } else if (side) {
                        level.setBlockAndUpdate(at, lamp && (y == 2 || y == 3) ? ModBlocks.BOOTH_LIGHT.get().defaultBlockState()
                                .setValue(com.reiko.cars.paint.BoothLightBlock.FACING, x < 0 ? Direction.EAST : Direction.WEST) : wall);
                    } else if (y == 0) {
                        level.setBlockAndUpdate(at, ModBlocks.BOOTH_FLOOR.get().defaultBlockState());
                    }
                }
            }
        }
        BlockState console = ModBlocks.PAINT_BOOTH.get().defaultBlockState().setValue(com.reiko.cars.paint.PaintBoothBlock.FACING, Direction.WEST);
        level.setBlockAndUpdate(floor.offset(3, 0, -4), console);
        level.setBlockAndUpdate(floor.offset(3, 1, -4), console.setValue(com.reiko.cars.paint.PaintBoothBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** The booth itself: what it looks like, its screen, a car being painted in it, and painting by hand: -Pshowcase=paint:booth. */
    private static void boothScript() {
        BlockPos floor = new BlockPos(0, -60, 0);
        BlockPos console = floor.offset(3, 0, -4);
        int shift = com.reiko.cars.paint.Paint.of(0x14A08C, com.reiko.cars.paint.PaintFinish.SHIFT, DyeColor.PURPLE);
        int candy = com.reiko.cars.paint.Paint.of(0xE0701C, com.reiko.cars.paint.PaintFinish.CANDY, null);
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(3000);
                booth(level, floor);
                custom(level, CarType.SPORT_FRAME, com.reiko.cars.custom.Examples.of(CarType.SPORT_FRAME), 0.5, 0.5, 0.0F).setOwner(player);
                booth(level, floor.offset(30, 0, 0));
                CarEntity sedan = ModEntities.car(CarType.SEDAN).create(level);
                sedan.moveTo(30.5, -59.8, 0.5, 0.0F, 0.0F);
                level.addFreshEntity(sedan);
                sedan.setOwner(player);
            });
        });
        at(70, mc -> aim(mc, 0.5, -58.6, 0.0, 3.6, 1.2, 8.5));
        at(90, mc -> shot(mc, "booth_outside"));
        at(92, mc -> aim(mc, 3.4, -58.8, -3.6, -2.6, 0.5, 0.6));
        at(110, mc -> shot(mc, "booth_console"));
        java.util.function.BiConsumer<Integer, Consumer<com.reiko.cars.client.paint.PaintBoothScreen>> onScreen = (time, action) -> at(time, mc -> {
            if (mc.screen instanceof com.reiko.cars.client.paint.PaintBoothScreen screen) {
                action.accept(screen);
            }
        });
        at(112, mc -> server(mc, player -> com.reiko.cars.paint.PaintBoothMenu.open(player, (com.reiko.cars.paint.PaintBoothBlockEntity) player.serverLevel().getBlockEntity(console))));
        at(130, mc -> shot(mc, "booth_screen"));
        // Chrome, then color-shift, then only the wheels. (With the mouse off the car, which would show what it's over.)
        at(113, mc -> hover(mc, 2, 2));
        onScreen.accept(132, screen -> click(screen, 210 + 2 * 24 + 8, 28 + 23 + 8));
        at(140, mc -> shot(mc, "booth_screen_chrome"));
        onScreen.accept(141, screen -> click(screen, 210 + 3 * 24 + 8, 28 + 23 + 8));
        onScreen.accept(142, screen -> click(screen, 210 + 2 * 15 + 3, 140 + 9 + 3));
        onScreen.accept(143, screen -> click(screen, 261 + 5 * 9 + 3, 159 + 9 + 3));
        at(150, mc -> shot(mc, "booth_screen_shift"));
        onScreen.accept(152, screen -> click(screen, 210 + 3 + 3 * 15, 140 + 9 + 3));
        onScreen.accept(153, screen -> click(screen, 210 + 1 * 24 + 8, 28 + 23 + 8));
        onScreen.accept(154, screen -> click(screen, 8 + 39 * 2 + 8, 144));
        at(162, mc -> shot(mc, "booth_screen_wheels"));
        at(170, mc -> {
            mc.player.closeContainer();
            aim(mc, 0.5, -59.0, 0.3, 3.0, 1.3, 4.6);
        });
        at(175, mc -> server(mc, player -> ((com.reiko.cars.paint.PaintBoothBlockEntity) player.serverLevel().getBlockEntity(console)).start(player, shift,
                com.reiko.cars.paint.PaintScope.WHOLE)));
        at(215, mc -> shot(mc, "booth_spraying_1"));
        at(250, mc -> shot(mc, "booth_spraying_2"));
        at(330, mc -> shot(mc, "booth_done"));
        at(332, mc -> {
            server(mc, player -> {
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, com.reiko.cars.paint.SprayGunItem.filled(new ItemStack(ModItems.SPRAY_GUN.get()), candy));
            });
            mc.options.hideGui = false;
            showHand = true;
            aim(mc, 0.9, -59.6, 1.4, 1.9, 0.9, 2.2);
        });
        at(350, mc -> shot(mc, "booth_gun"));
        at(352, mc -> mc.options.keyUse.setDown(true));
        at(356, mc -> mc.options.keyUse.setDown(false));
        at(360, mc -> shot(mc, "booth_gun_spray"));
        at(362, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            aim(mc, 0.5, -58.6, 14.0, 1.0, 0.0, -6.0);
        });
        at(372, mc -> shot(mc, "booth_gun_held"));
        at(374, mc -> {
            showHand = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            aim(mc, 30.5, -59.0, 0.3, 3.0, 1.3, 4.6);
        });
        at(397, mc -> hover(mc, 2, 2));
        at(395, mc -> server(mc, player -> com.reiko.cars.paint.PaintBoothMenu.open(player,
                (com.reiko.cars.paint.PaintBoothBlockEntity) player.serverLevel().getBlockEntity(console.offset(30, 0, 0)))));
        at(410, mc -> shot(mc, "booth_screen_regular"));
        at(415, Minecraft::stop);
    }

    /** Clicks {@code screen} at (x, y) of its panel, which is 336 by 214. */
    private static void click(net.minecraft.client.gui.screens.Screen screen, int x, int y) {
        double left = (screen.width - 336) / 2.0;
        double top = (screen.height - 214) / 2.0;
        screen.mouseClicked(left + x, top + y, 0);
        screen.mouseReleased(left + x, top + y, 0);
    }

    /** A car in every finish, three rows of three, by day and at sunset. */
    private static void paintLineup() {
        CarType[] types = {CarType.SPORT_FRAME, CarType.CRUISER_FRAME, CarType.ROADSTER_FRAME};
        int[] order = {8, 7, 5, 4, 3, 6, 2, 1, 0}; // the showiest in front
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(3500);
                for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-14, -61, -24), new BlockPos(14, -61, 10))) {
                    level.setBlockAndUpdate(pos, Blocks.GRAY_CONCRETE.defaultBlockState());
                }
                for (int i = 0; i < 9; i++) {
                    CarType type = types[(i + i / 3) % 3];
                    int paint = order[i] == 0 ? com.reiko.cars.paint.Paint.of(0xF0C020, com.reiko.cars.paint.PaintFinish.STANDARD, null) : PAINTS[order[i]];
                    custom(level, type, com.reiko.cars.custom.Examples.of(type).painted(paint), (i % 3 - 1) * (3.2 + i / 3 * 0.5) + (i / 3 - 1) * 0.6, i / 3 * -4.6, -28.0F).setColor(paint);
                }
            });
        });
        at(80, mc -> aim(mc, 0.1, -60.0, -3.2, -0.4, 3.9, 8.0));
        at(100, mc -> shot(mc, "paint_lineup"));
        at(101, mc -> aim(mc, 0.0, -59.5, -0.4, -0.4, 1.3, 4.9));
        at(115, mc -> shot(mc, "paint_lineup_front"));
        at(116, mc -> server(mc, player -> player.serverLevel().setDayTime(12600)));
        at(135, mc -> shot(mc, "paint_lineup_sunset"));
        at(140, Minecraft::stop);
    }

    private static void paintScript(List<String> what) {
        if (what.contains("booth")) {
            boothScript();
            return;
        }
        if (what.contains("lineup")) {
            paintLineup();
            return;
        }
        int count = PAINTS.length;
        int[] rows = {what.contains("day") ? 0 : -1, what.contains("roof") ? 1 : -1, what.contains("colors") ? 2 : -1, what.contains("regular") ? 3 : -1};
        java.util.function.IntFunction<Vec3> place = i -> new Vec3((i % count - 4) * 8.0, -60.0, new double[] {0.0, 26.0, -22.0, -44.0}[i / count]);
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(4000);
                for (int row : rows) {
                    for (int i = 0; row >= 0 && i < count; i++) {
                        Vec3 at = place.apply(row * count + i);
                        int paint = (row == 2 ? MORE_PAINTS : PAINTS)[i];
                        if (row == 3) {
                            CarEntity car = ModEntities.car(CarType.SEDAN).create(level);
                            car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
                            car.setColor(paint);
                            level.addFreshEntity(car);
                        } else {
                            CarType type = row == 2 ? CarType.CRUISER_FRAME : CarType.SPORT_FRAME;
                            custom(level, type, com.reiko.cars.custom.Examples.of(type).painted(paint), at.x, at.z, 0.0F).setColor(paint);
                        }
                        if (row == 1) {
                            BlockPos under = BlockPos.containing(at);
                            for (BlockPos pos : BlockPos.betweenClosed(under.offset(-4, 4, -7), under.offset(4, 4, 7))) {
                                level.setBlockAndUpdate(pos, (pos.getX() - under.getX()) % 3 == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
                            }
                        }
                    }
                }
            });
        });
        int t = 80;
        for (int row : rows) {
            for (int view = 0; view < 2; view++) {
                for (int i = 0; row >= 0 && i < count; i++) {
                    Vec3 at = place.apply(row * count + i);
                    int angle = view;
                    String name = "paint_" + new String[] {"day", "roof", "colors", "regular"}[row] + "_" + i + "_" + angle;
                    at(t, mc -> aim(mc, at.x, at.y + 0.55, at.z, angle == 0 ? 2.5 : -3.0, angle == 0 ? 1.35 : 0.9, angle == 0 ? 2.9 : -1.2));
                    at(t + FLEET_SPAN - 1, mc -> shot(mc, name));
                    t += FLEET_SPAN;
                }
            }
        }
        at(t + 5, Minecraft::stop);
    }

    private static void customScript(List<String> only) {
        List<CarType> types = new ArrayList<>();
        for (CarType type : CarType.values()) {
            if (type.isCustom() && (only.isEmpty() || only.contains(type.id()))) {
                types.add(type);
            }
        }
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 16.0, (i / 4 - 1) * 18.0};
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < types.size(); i++) {
                    double[] at = place.apply(i);
                    com.reiko.cars.custom.CustomCar car = custom(level, types.get(i), com.reiko.cars.custom.Examples.of(types.get(i)), at[0], at[1], 0.0F);
                    car.setOwner(player);
                    car.setPlate("RKO 427");
                }
                if (only.isEmpty() || only.contains("stages")) {
                    for (int i = 0; i < 4; i++) {
                        custom(level, CarType.CRUISER_FRAME, stage(CarType.CRUISER_FRAME, i), -6.0 + i * 4.0, 60.0, 0.0F);
                    }
                }
                if (only.isEmpty() || only.contains("lineup")) {
                    CarType[] back = {CarType.HAULER_FRAME, CarType.VAN_FRAME, CarType.LIMO_FRAME, CarType.OFF_ROAD_FRAME, CarType.PICKUP_FRAME, CarType.CRUISER_FRAME};
                    CarType[] front = {CarType.MIDSIZE_FRAME, CarType.HOT_ROD_FRAME, CarType.SPORT_FRAME, CarType.BUGGY_FRAME, CarType.COMPACT_FRAME, CarType.MICRO_FRAME};
                    for (int i = 0; i < 6; i++) {
                        custom(level, back[i], com.reiko.cars.custom.Examples.of(back[i]), -6.5 + i * 2.6, 85.0 + back[i].length * 0.5, 180.0F);
                        custom(level, front[i], com.reiko.cars.custom.Examples.of(front[i]), -5.5 + i * 2.2, 80.0, 180.0F);
                    }
                }
            });
        });
        int t = 70;
        for (String view : List.of("1front", "2rear")) {
            for (int i = 0; i < types.size(); i++) {
                CarType type = types.get(i);
                double[] at = place.apply(i);
                double far = Math.max(2.4, type.length * 0.85);
                double side = view.equals("2rear") ? -1.0 : 1.0;
                at(t, mc -> aim(mc, at[0], -60.0 + type.height * 0.45, at[1], far * 0.66, far * 0.34, side * far * 0.78));
                at(t + FLEET_SPAN - 1, mc -> shot(mc, "custom_" + type.id() + "_" + view));
                t += FLEET_SPAN;
            }
        }
        if (only.isEmpty() || only.contains("stages")) {
            at(t, mc -> aim(mc, 0.0, -59.3, 60.0, 3.0, 4.2, 9.0));
            at(t + 10, mc -> shot(mc, "custom_stages"));
            t += 12;
            for (int i = 0; i < 4; i++) {
                int stage = i;
                at(t, mc -> aim(mc, -6.0 + stage * 4.0, -59.5, 60.0, 0.6, 2.4, 3.2));
                at(t + FLEET_SPAN - 1, mc -> shot(mc, "custom_stage_" + stage));
                t += FLEET_SPAN;
            }
        }
        if (only.isEmpty() || only.contains("lineup")) {
            at(t, mc -> aim(mc, 0.0, -59.6, 81.0, 2.6, 3.0, -7.4));
            at(t + 20, mc -> shot(mc, "custom_lineup"));
            t += 22;
        }
        at(t, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                for (int i = 0; i < types.size() && i < 27; i++) {
                    player.getInventory().setItem(9 + i, com.reiko.cars.custom.Examples.stack(types.get(i)));
                    player.getInventory().setItem(21 + i, new ItemStack(ModItems.car(types.get(i))));
                }
            });
        });
        at(t + 5, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 25, mc -> shot(mc, "custom_slots"));
        at(t + 32, mc -> mc.stop());
    }

    // ---- widebody kits, exhaust tips, roof loads and underglow, by day and by night, and flames out of the back:
    // ./gradlew runClient -Pshowcase=styles:trophy,rainbow,night,flames ----

    /** A custom car of the styles showcase: the example for {@code type} in {@code color}, with {@code parts} on it instead. */
    private record Styled(String name, CarType type, int color, String parts) {
        com.reiko.cars.custom.Build build() {
            com.reiko.cars.custom.Build build = com.reiko.cars.custom.Examples.of(type).painted(color);
            com.reiko.cars.custom.FrameKind frame = com.reiko.cars.custom.FrameKind.of(type);
            for (String word : parts.isEmpty() ? new String[0] : parts.split(" ")) {
                if (word.startsWith("-")) {
                    build = build.without(com.reiko.cars.custom.PartSlot.valueOf(word.substring(1).toUpperCase(java.util.Locale.ROOT)));
                    continue;
                }
                String[] id = word.split("#");
                com.reiko.cars.custom.CustomPart part = com.reiko.cars.custom.CustomParts.get(id[0]);
                for (com.reiko.cars.custom.PartSlot slot : com.reiko.cars.custom.PartSlot.of(part.kind())) {
                    if (frame.takes(slot, part)) {
                        build = build.with(slot, com.reiko.cars.custom.Fitted.tight(part).withColor(id.length > 1 ? Integer.parseInt(id[1], 16) : color));
                    }
                }
            }
            return build;
        }
    }

    private static final List<Styled> STYLED = List.of(
            new Styled("trike", CarType.TRIKE_FRAME, 0xD9480F, "underglow_chase#F9801D"),
            new Styled("roadster", CarType.ROADSTER_FRAME, 0x1F4D36, "tips_fishtail"),
            new Styled("riveted", CarType.COMPACT_FRAME, 0xE8E4DA, "fenders_riveted bumper_front_riveted skirts_riveted bumper_rear_riveted tips_titanium rim_deep_dish "
                    + "tire_sport spoiler_ducktail roof_hard roofext_ski underglow_neon#3AB3DA"),
            new Styled("boxed", CarType.MIDSIZE_FRAME, 0xA31D22, "fenders_boxed bumper_front_boxed skirts_boxed bumper_rear_boxed tips_twin rim_mesh rear_notchback "
                    + "door_plain roof_hard tire_sport spoiler_wing underglow_pulse#B02E26"),
            new Styled("attack", CarType.SPORT_FRAME, 0x2348C9, "fenders_attack bumper_front_attack skirts_attack bumper_rear_attack tips_cannon underglow_rev#8932B8"),
            new Styled("trophy", CarType.PICKUP_FRAME, 0xF2B21B, "fenders_trophy bumper_front_trophy skirts_trophy bumper_rear_trophy exhaust_dual tips_shotgun rim_beadlock "
                    + "suspension_lift roofext_lightbar underglow_neon#80C71F"),
            new Styled("rainbow", CarType.CRUISER_FRAME, 0x5B2A86, "fenders_riveted tips_dragon exhaust_dual underglow_rainbow"),
            new Styled("camper", CarType.OFF_ROAD_FRAME, 0x3F6B57, "roofext_tent underglow_neon#FED83D"),
            new Styled("safari", CarType.PICKUP_FRAME, 0xB99B6B, "roofext_safari skirts_trophy fenders_trophy bumper_rear_trophy"),
            new Styled("bikes", CarType.MIDSIZE_FRAME, 0x3C6E9E, "roofext_bikes"),
            new Styled("kayak", CarType.VAN_FRAME, 0xD96C3F, "roofext_kayak"),
            new Styled("tree", CarType.MICRO_FRAME, 0x9E2B25, "roof_hard roofext_tree tips_chrome"),
            new Styled("taxi", CarType.LIMO_FRAME, 0xF2B21B, "roofext_taxi roof_hard tips_square"),
            new Styled("hauler", CarType.HAULER_FRAME, 0x7A1F2B, "tips_flame fenders_boxed roofext_ladder underglow_neon#C74EBD"));

    private static void stylesScript(List<String> only) {
        List<Styled> cars = STYLED.stream().filter(car -> only.isEmpty() || only.contains(car.name) || only.contains("all")).toList();
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 16.0, (i / 4 - 1) * 18.0};
        com.reiko.cars.custom.CustomCar[] flamer = new com.reiko.cars.custom.CustomCar[1];
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < cars.size(); i++) {
                    double[] at = place.apply(i);
                    com.reiko.cars.custom.CustomCar car = custom(player.serverLevel(), cars.get(i).type, cars.get(i).build(), at[0], at[1], 0.0F);
                    car.setColor(cars.get(i).color);
                    car.setPlate("RKO 427");
                }
            });
        });
        int t = 70;
        for (String view : only.isEmpty() || only.contains("night") ? List.of("1front", "2rear", "3night", "4nightrear") : List.of("1front", "2rear")) {
            boolean night = view.contains("night");
            if (view.equals("3night")) {
                at(t, mc -> server(mc, player -> player.serverLevel().setDayTime(18000)));
                t += 20;
            }
            for (int i = 0; i < cars.size(); i++) {
                Styled car = cars.get(i);
                double[] at = place.apply(i);
                double far = Math.max(2.4, car.type.length * (night ? 0.95 : 0.85));
                double side = view.endsWith("rear") ? -1.0 : 1.0;
                at(t, mc -> aim(mc, at[0], -60.0 + car.type.height * (night ? 0.3 : 0.45), at[1], far * 0.66, far * (night ? 0.45 : 0.34), side * far * 0.78));
                at(t + FLEET_SPAN - 1, mc -> shot(mc, "styles_" + car.name + "_" + view));
                t += FLEET_SPAN;
            }
        }
        if (only.isEmpty() || only.contains("lineup")) {
            List<String> row = List.of("rainbow", "riveted", "boxed", "trophy", "trike", "camper"); // three in front, three behind
            at(t, mc -> server(mc, player -> {
                player.serverLevel().setDayTime(13100);
                for (Styled car : STYLED) {
                    int i = row.indexOf(car.name);
                    if (i >= 0) {
                        custom(player.serverLevel(), car.type, car.build(), (i % 3 - 1) * 3.6 + i / 3 * 2.4, 82.0 + i / 3 * 5.0, 158.0F).setColor(car.color);
                    }
                }
            }));
            at(t + 10, mc -> aim(mc, 0.9, -59.6, 83.2, 0.4, 3.9, -6.6));
            at(t + 40, mc -> shot(mc, "styles_lineup"));
            t += 42;
        }
        if (only.isEmpty() || only.contains("flames")) {
            // Down a long straight, flat out, then off the gas.
            at(t, mc -> server(mc, player -> {
                player.serverLevel().setDayTime(13500);
                Styled car = new Styled("flames", CarType.SPORT_FRAME, 0x24262B, "fenders_attack skirts_attack bumper_rear_attack tips_flame exhaust_dual underglow_rev#F9801D");
                flamer[0] = custom(player.serverLevel(), car.type, car.build(), 60.0, 0.0, 0.0F);
                flamer[0].setColor(car.color);
                flamer[0].setOwner(player);
                player.startRiding(flamer[0], true);
            }));
            at(t + 20, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
            at(t + 25, mc -> mc.options.keyUp.setDown(true));
            at(t + 100, mc -> shot(mc, "styles_flames_1"));
            at(t + 101, mc -> mc.options.keyUp.setDown(false));
            for (int i = 0; i < 5; i++) {
                int shot = i + 2;
                at(t + 103 + i * 3, mc -> shot(mc, "styles_flames_" + shot));
            }
            t += 130;
        }
        at(t + 5, mc -> mc.stop());
    }

    // ---- custom motorcycles: each of the examples, one going together, with other things on them, ridden, and at the Parts Bench:
    // ./gradlew runClient -Pshowcase=bikes (or bikes:chopper_frame,stages,mixes,liveries,ride,bench,lineup) ----

    private static final List<Styled> BIKE_MIXES = List.of(
            new Styled("drag", CarType.CHOPPER_FRAME, 0x24262B, "engine_inline_four intake_ram_air radiator_bike_large pump_bike gearbox_race turbo_bike nitrous_bike bars_drag "
                    + "fork_girder rim_bike_solid tail_ducktail saddle_solo -spoiler pipes_drag"),
            new Styled("electric", CarType.CAFE_FRAME, 0xE8E4DA, "engine_hub_motor gearbox_single pack_bike -intake -ignition -alternator -battery -fuel_pump -exhaust "
                    + "rim_bike_star tire_bike_sport fairing_half brakelight_led underglow_bike_neon#3AB3DA mirror_bike_sport"),
            new Styled("police", CarType.TOURER_FRAME, 0xF4F4F0, "fairing_windshield bags_leather -spoiler rim_bike_wire tail_classic tank_teardrop"),
            new Styled("flat_tracker", CarType.BOBBER_FRAME, 0xF2B21B, "fork_telescopic fairing_number -headlights bars_street engine_thumper gearbox_5 pipes_scrambler tail_loop "
                    + "saddle_cafe panel_number rim_bike_cast tire_bike_dual_sport tank_peanut"),
            new Styled("streetfighter", CarType.SUPERBIKE_FRAME, 0x5B2A86, "-front_end bars_street lamp_twin pipes_underseat rim_bike_carbon panel_mesh tail_cowl engine_triple"),
            new Styled("rat", CarType.TOURER_FRAME, 0x6E4A2E, "fairing_bikini bags_bedroll bars_mini_ape saddle_king_queen sissy_sword fork_springer pipes_shorty tire_bike_worn "
                    + "rim_bike_mag tank_coffin tail_bobbed"),
            new Styled("supermoto", CarType.MOTOCROSS_FRAME, 0x80C71F, "lamp_enduro -front_end tire_bike_slick rim_bike_race engine_thumper pipes_race mirror_bike_round"),
            new Styled("clown", CarType.MINI_BIKE_FRAME, 0xC74EBD, "bars_ape sissy_sword bags_top_box rim_bike_billet tire_bike_whitewall underglow_bike_rainbow"));

    private static com.reiko.cars.tuning.Livery bikeLivery(int i) {
        com.reiko.cars.tuning.Livery plain = com.reiko.cars.tuning.Livery.PLAIN;
        int fire = com.reiko.cars.tuning.Livery.FIRE;
        return switch (i % 8) {
            case 0 -> plain.withFlames(fire, com.reiko.cars.tuning.Livery.Flames.NOSE);
            case 1 -> plain.withStripes(DyeColor.WHITE, com.reiko.cars.tuning.Livery.Stripes.SIDE);
            case 2 -> plain.withSecond(DyeColor.WHITE, com.reiko.cars.tuning.Livery.TwoTone.SWEEP);
            case 3 -> com.reiko.cars.tuning.Livery.of(46, DyeColor.WHITE);
            case 4 -> com.reiko.cars.tuning.Livery.of(7, null).withStripes(DyeColor.WHITE, com.reiko.cars.tuning.Livery.Stripes.SINGLE);
            case 5 -> com.reiko.cars.tuning.Livery.of(21, null).withSecond(DyeColor.BLUE, com.reiko.cars.tuning.Livery.TwoTone.SLANT);
            case 6 -> plain.withSecond(DyeColor.RED, com.reiko.cars.tuning.Livery.TwoTone.LOWER);
            default -> plain.withSecond(DyeColor.WHITE, com.reiko.cars.tuning.Livery.TwoTone.ROOF).withFlames(fire, com.reiko.cars.tuning.Livery.Flames.LONG);
        };
    }

    private static void bikesScript(List<String> only) {
        List<CarType> frames = java.util.Arrays.stream(CarType.values()).filter(type -> type.isCustom() && type.isBike()).toList();
        List<Styled> bikes = new ArrayList<>();
        for (CarType type : frames) {
            if (only.isEmpty() || only.contains(type.id())) {
                bikes.add(new Styled(type.id(), type, com.reiko.cars.custom.Examples.color(type), ""));
            }
        }
        for (Styled mix : BIKE_MIXES) {
            if (only.isEmpty() || only.contains("mixes") || only.contains(mix.name)) {
                bikes.add(mix);
            }
        }
        boolean liveries = only.contains("liveries");
        if (liveries) {
            frames.forEach(type -> bikes.add(new Styled("livery_" + type.id(), type, com.reiko.cars.custom.Examples.color(type), "")));
        }
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 12.0, (i / 4 - 1) * 12.0};
        com.reiko.cars.custom.CustomCar[] ridden = new com.reiko.cars.custom.CustomCar[1];
        at(20, mc -> {
            com.reiko.cars.client.CarsClientConfig.setShifting(com.reiko.cars.custom.Gearbox.Mode.AUTOMATIC);
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < bikes.size(); i++) {
                    double[] at = place.apply(i);
                    Styled bike = bikes.get(i);
                    com.reiko.cars.custom.CustomCar car = custom(player.serverLevel(), bike.type, bike.build(), at[0], at[1], 0.0F);
                    car.setColor(bike.color);
                    car.setPlate("RKO 427");
                    if (bike.name.startsWith("livery")) {
                        car.setLivery(bikeLivery(i));
                    }
                }
            });
        });
        int t = 70;
        for (int i = 0; i < bikes.size(); i++) {
            Styled bike = bikes.get(i);
            double[] at = place.apply(i);
            double far = Math.max(1.5, bike.type.length * 0.85);
            for (int view = 0; view < 2; view++) {
                double side = view == 0 ? 1.0 : -1.0;
                String name = "bikes_" + bike.name + (view == 0 ? "_1front" : "_2rear");
                at(t, mc -> aim(mc, at[0], -59.5, at[1], side * far * 0.85, far * 0.3, side * far * 0.62));
                at(t + FLEET_SPAN - 1, mc -> shot(mc, name));
                t += FLEET_SPAN;
            }
        }
        if (only.isEmpty() || only.contains("stages")) {
            at(t, mc -> server(mc, player -> {
                for (int i = 0; i < 4; i++) {
                    custom(player.serverLevel(), CarType.CHOPPER_FRAME, stage(CarType.CHOPPER_FRAME, i), -5.1 + i * 3.4, 60.0, -60.0F);
                }
            }));
            at(t + 10, mc -> aim(mc, 0.2, -59.5, 60.0, 0.3, 1.7, 5.9));
            at(t + 30, mc -> shot(mc, "bikes_stages"));
            t += 32;
        }
        if (only.isEmpty() || only.contains("lineup")) {
            // One on every frame, and then the odd ones.
            for (boolean odd : new boolean[] {false, true}) {
                double z = odd ? 200.0 : 82.0;
                at(t, mc -> server(mc, player -> {
                    for (int i = 0; i < 8; i++) {
                        CarType type = frames.get(i);
                        Styled bike = odd ? BIKE_MIXES.get(i) : new Styled(type.id(), type, com.reiko.cars.custom.Examples.color(type), "");
                        custom(player.serverLevel(), bike.type, bike.build(), (i % 4 - 1.5) * 2.3 + (i / 4 - 0.5) * 1.1, z + i / 4 * 2.7, 128.0F).setColor(bike.color);
                    }
                }));
                at(t + 10, mc -> aim(mc, -0.8, -59.6, z + 0.9, 0.0, 2.0, -5.4));
                at(t + 35, mc -> shot(mc, odd ? "bikes_lineup_odd" : "bikes_lineup"));
                t += 37;
            }
        }
        if (only.isEmpty() || only.contains("ride")) {
            t = bikeRide(t, "chopper", CarType.CHOPPER_FRAME, 60.0, 90, ridden);
            t = bikeRide(t, "superbike", CarType.SUPERBIKE_FRAME, 90.0, 70, ridden);
            t = bikeRide(t, "motocross", CarType.MOTOCROSS_FRAME, 120.0, 80, ridden);
        }
        if (only.isEmpty() || only.contains("wrecks")) {
            at(t, mc -> server(mc, player -> {
                net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(5L);
                com.reiko.cars.custom.Wrecks.Kind[] kinds = com.reiko.cars.custom.Wrecks.Kind.values();
                for (int i = 0; i < 6; i++) {
                    com.reiko.cars.custom.CustomCar wreck = com.reiko.cars.custom.Wrecks.create(player.serverLevel(), com.reiko.cars.custom.Wrecks.of(
                            frames.get(i), kinds[i % kinds.length], random), new net.minecraft.world.phys.Vec3(i * 1.6 - 4.0, -60.0, 110.0), 215.0F);
                    player.serverLevel().addFreshEntity(wreck);
                }
            }));
            at(t + 10, mc -> aim(mc, 0.0, -59.7, 110.0, 0.0, 1.5, -4.0));
            at(t + 30, mc -> shot(mc, "bikes_wrecks"));
            t += 32;
        }
        if (only.isEmpty() || only.contains("hand")) {
            // Put together through the player's own hands: a tank held over a chopper that hasn't one, then its bolts.
            com.reiko.cars.custom.PartSlot tank = com.reiko.cars.custom.PartSlot.FUEL_TANK;
            at(t, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    player.stopRiding();
                    player.setGameMode(GameType.SURVIVAL);
                    player.getAbilities().mayfly = true;
                    player.onUpdateAbilities();
                    ridden[0] = custom(player.serverLevel(), CarType.CHOPPER_FRAME, stage(CarType.CHOPPER_FRAME, 2).without(tank), 0.0, 140.0, 0.0F);
                });
                hold(mc, part("tank_peanut"));
            });
            at(t + 12, mc -> aimAt(mc, ridden[0], tank, "tank_peanut", 1.5, 0.7, 0.9));
            at(t + 25, mc -> shot(mc, "bikes_hand_1ghost"));
            at(t + 26, mc -> press(mc, mc.options.keyUse, true));
            at(t + 28, mc -> press(mc, mc.options.keyUse, false));
            at(t + 32, mc -> hold(mc, new ItemStack(ModItems.CAR_WRENCH.get())));
            at(t + 34, mc -> aimAt(mc, ridden[0], tank, "tank_peanut", 1.5, 0.7, 0.9));
            at(t + 40, mc -> press(mc, mc.options.keyUse, true));
            at(t + 52, mc -> shot(mc, "bikes_hand_2bolts"));
            at(t + 90, mc -> press(mc, mc.options.keyUse, false));
            t += 95;
        }
        if (only.isEmpty() || only.contains("paper")) {
            CarType type = CarType.SUPERBIKE_FRAME;
            at(t, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                hold(mc, com.reiko.cars.custom.BlueprintItem.stack(new com.reiko.cars.custom.Blueprint("Track Day", "Dee", type,
                        com.reiko.cars.custom.Examples.of(type), com.reiko.cars.custom.Examples.color(type), com.reiko.cars.tuning.Livery.of(46, DyeColor.WHITE))));
            });
            at(t + 8, mc -> com.reiko.cars.client.custom.BlueprintScreen.open(net.minecraft.world.InteractionHand.MAIN_HAND, null));
            at(t + 20, mc -> shot(mc, "bikes_blueprint"));
            at(t + 21, mc -> mc.setScreen(null));
            t += 24;
        }
        if (only.isEmpty() || only.contains("bench")) {
            BlockPos bench = new BlockPos(0, -60, 40);
            at(t, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    player.stopRiding();
                    player.serverLevel().setDayTime(5000);
                    player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState());
                    player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 64));
                });
            });
            at(t + 5, mc -> aim(mc, 0.5, -59.4, 40.5, 0.0, 0.6, 2.4));
            at(t + 15, mc -> press(mc, mc.options.keyUse, true));
            at(t + 17, mc -> press(mc, mc.options.keyUse, false));
            t += 25;
            for (String id : List.of("chopper_frame", "engine_big_vtwin", "fork_springer", "swingarm_race", "mirror_bike_teardrop", "fairing_race", "brakelight_cat_eye", "bags_top_box")) {
                com.reiko.cars.custom.PartKind.Group page = id.endsWith("_frame") ? com.reiko.cars.custom.PartKind.Group.FRAMES
                        : com.reiko.cars.custom.CustomParts.get(id).group();
                at(t, mc -> {
                    hover(mc, 4.0, 4.0);
                    showPart(mc, id, page, com.reiko.cars.custom.Grade.STOCK);
                });
                at(t + 12, mc -> shot(mc, "bikes_bench_" + id));
                t += 14;
            }
            at(t, mc -> {
                mc.player.closeContainer();
                server(mc, player -> {
                    player.setGameMode(GameType.SURVIVAL);
                    player.getInventory().clearContent();
                    for (int i = 0; i < 8; i++) {
                        player.getInventory().setItem(9 + i, com.reiko.cars.custom.Examples.stack(frames.get(i)));
                        player.getInventory().setItem(18 + i, new ItemStack(ModItems.car(frames.get(i))));
                    }
                });
            });
            at(t + 5, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
            at(t + 25, mc -> shot(mc, "bikes_slots"));
            t += 27;
        }
        at(t + 5, Minecraft::stop);
    }

    private static void look(Minecraft minecraft, float yaw, float pitch) {
        minecraft.player.setYRot(yaw);
        minecraft.player.yRotO = yaw;
        minecraft.player.setXRot(pitch);
        minecraft.player.xRotO = pitch;
    }

    /** Off the line, seen from the side, then round a bend, seen from behind, from in front and from the saddle. */
    private static int bikeRide(int t, String name, CarType type, double x, int straight, com.reiko.cars.custom.CustomCar[] ridden) {
        at(t, mc -> server(mc, player -> {
            player.stopRiding();
            ridden[0] = custom(player.serverLevel(), type, com.reiko.cars.custom.Examples.of(type), x, 0.0, 0.0F);
            ridden[0].setOwner(player);
            player.startRiding(ridden[0], true);
        }));
        at(t + 15, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            look(mc, 70.0F, 8.0F);
        });
        at(t + 24, mc -> shot(mc, "bikes_ride_" + name + "_1still"));
        at(t + 25, mc -> mc.options.keyUp.setDown(true));
        for (int i = 0; i < 3; i++) {
            int shot = i;
            at(t + 31 + i * 6, mc -> shot(mc, "bikes_ride_" + name + "_2launch" + shot));
        }
        at(t + 45, mc -> look(mc, 0.0F, 8.0F));
        at(t + straight, mc -> mc.options.keyLeft.setDown(true));
        at(t + straight + 12, mc -> shot(mc, "bikes_ride_" + name + "_3lean"));
        at(t + straight + 13, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(t + straight + 18, mc -> shot(mc, "bikes_ride_" + name + "_4lean_front"));
        at(t + straight + 19, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(t + straight + 24, mc -> shot(mc, "bikes_ride_" + name + "_5saddle"));
        at(t + straight + 25, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
        });
        return t + straight + 28;
    }

    // ---- trailers built by hand: ./gradlew runClient -Pshowcase=trailers[:name,...], or :stages, :road, :loaded ----

    static com.reiko.cars.custom.CustomTrailer trailer(ServerLevel level, TrailerType type, com.reiko.cars.custom.Build build, int color, double x, double z, float yaw) {
        com.reiko.cars.custom.CustomTrailer trailer = (com.reiko.cars.custom.CustomTrailer) ModEntities.trailer(type).create(level);
        trailer.moveTo(x, -60.0, z, yaw, 0.0F);
        trailer.setBuild(build);
        trailer.setColor(color);
        level.addFreshEntity(trailer);
        return trailer;
    }

    private static com.reiko.cars.custom.CustomTrailer trailer(ServerLevel level, String example, double x, double z, float yaw) {
        com.reiko.cars.custom.ExampleTrailers.Example one = com.reiko.cars.custom.ExampleTrailers.get(example);
        return trailer(level, one.type(), one.build(), one.color(), x, z, yaw);
    }

    /** {@code truck} with the example trailer {@code example} hitched to it. */
    static com.reiko.cars.custom.CustomTrailer hitched(ServerLevel level, String example, CarEntity truck) {
        TrailerType type = com.reiko.cars.custom.ExampleTrailers.get(example).type();
        net.minecraft.world.phys.Vec3 at = truck.hitchPoint(type).subtract(truck.forward().scale(type.couplerForward()));
        com.reiko.cars.custom.CustomTrailer trailer = trailer(level, example, at.x, at.z, truck.getYRot());
        trailer.startRiding(truck, true);
        return trailer;
    }

    /** {@code type}'s example car, all in {@code color}, with {@code more} on it in place of what it has of the same sort. */
    static com.reiko.cars.custom.Build with(CarType type, String more, int color) {
        return new Styled("", type, color, more).build();
    }

    private static void trailersScript(List<String> only) {
        List<com.reiko.cars.custom.ExampleTrailers.Example> all = com.reiko.cars.custom.ExampleTrailers.ALL.stream()
                .filter(example -> only.isEmpty() || only.contains(example.id())).toList();
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 5 - 2) * 14.0, (i / 5 - 1) * 20.0};
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < all.size(); i++) {
                    trailer(player.serverLevel(), all.get(i).id(), place.apply(i)[0], place.apply(i)[1], 0.0F);
                }
            });
        });
        int t = 70;
        for (boolean rear : new boolean[] {false, true}) {
            for (int i = 0; i < all.size(); i++) {
                com.reiko.cars.custom.ExampleTrailers.Example one = all.get(i);
                double[] at = place.apply(i);
                double far = Math.max(3.4, one.type().length * 0.92);
                at(t, mc -> aim(mc, at[0], -59.0, at[1], far * 0.72, far * 0.36, (rear ? -1.0 : 1.0) * far * 0.74));
                at(t + FLEET_SPAN - 1, mc -> shot(mc, "trailer_" + one.id() + (rear ? "_2rear" : "_1front")));
                t += FLEET_SPAN;
            }
        }
        if (only.isEmpty() || only.contains("stages")) {
            // One going together: on its stands, on its wheels, with its deck, and done.
            com.reiko.cars.custom.Build whole = com.reiko.cars.custom.ExampleTrailers.get("horses").build();
            at(t, mc -> server(mc, player -> {
                com.reiko.cars.custom.Build build = com.reiko.cars.custom.Build.EMPTY;
                for (int stage = 0; stage < 4; stage++) {
                    for (com.reiko.cars.custom.PartSlot slot : whole.slots()) {
                        int from = switch (slot.kind) {
                            case AXLE, COUPLER, JACK -> 1;
                            case RIM, TIRE, DECK, TRAILER_BRAKES -> 2;
                            default -> 3;
                        };
                        if (from == stage) {
                            build = build.with(slot, whole.get(slot));
                        }
                    }
                    trailer(player.serverLevel(), TrailerType.TANDEM_TRAILER_FRAME, build, 0x8C2F39, 90.0 + stage * 3.4, 0.0, 0.0F);
                }
            }));
            at(t + 10, mc -> aim(mc, 94.0, -59.7, 0.0, -2.4, 4.6, 8.4));
            at(t + 40, mc -> shot(mc, "trailer_stages"));
            t += 42;
        }
        if (only.isEmpty() || only.contains("loaded")) {
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                var car = trailer(level, "car", 130.0, 0.0, 0.0F);
                CarEntity classic = custom(level, CarType.ROADSTER_FRAME, com.reiko.cars.custom.Examples.of(CarType.ROADSTER_FRAME), 130.0, 0.0, 0.0F);
                classic.startRiding(car, true);
                var equipment = trailer(level, "equipment", 136.0, 0.0, 0.0F);
                CarEntity digger = ModEntities.car(CarType.EXCAVATOR).create(level);
                digger.moveTo(136.0, -60.0, 0.0, 0.0F, 0.0F);
                level.addFreshEntity(digger);
                digger.startRiding(equipment, true);
                var utility = trailer(level, "utility", 142.0, 0.0, 0.0F);
                for (int i = 0; i < utility.cargoRows() * 9; i++) {
                    utility.cargo().setItem(i, new ItemStack(net.minecraft.world.item.Items.HAY_BLOCK, 64));
                }
                var logs = trailer(level, "logs", 148.0, 0.0, 0.0F);
                for (int i = 0; i < logs.cargoRows() * 9; i++) {
                    logs.cargo().setItem(i, new ItemStack(net.minecraft.world.item.Items.SPRUCE_LOG, 64));
                }
                var grain = trailer(level, "grain", 154.0, 0.0, 0.0F);
                grain.setBuild(grain.build().without(com.reiko.cars.custom.PartSlot.TRAILER_TOP));
                for (int i = 0; i < grain.cargoRows() * 9; i++) {
                    grain.cargo().setItem(i, new ItemStack(net.minecraft.world.item.Items.WHEAT_SEEDS, 64));
                }
                var horses = trailer(level, "horses", 160.0, 0.0, 0.0F);
                loadAnimals(level, horses, 160.0, 8.0, net.minecraft.world.entity.EntityType.HORSE, net.minecraft.world.entity.EntityType.HORSE,
                        net.minecraft.world.entity.EntityType.COW);
                int i = 0;
                for (String gate : List.of("utility", "car", "camp", "box", "reefer", "gooseneck", "lowboy")) {
                    trailer(level, gate, 130.0 + i++ * 6.0, 30.0, 180.0F).swingGate(true);
                }
            }));
            t += 40;
            double[][] views = {{130.0, 3.6, 2.6, -4.4}, {136.0, 5.0, 3.0, -6.0}, {142.0, 2.6, 2.4, 2.8}, {148.0, 6.0, 3.6, -6.4}, {154.0, 5.6, 5.0, -6.0}, {160.0, 4.0, 2.2, -4.0}};
            String[] names = {"car", "digger", "hay", "logs", "grain", "horses"};
            for (int i = 0; i < views.length; i++) {
                double[] view = views[i];
                String name = names[i];
                at(t, mc -> aim(mc, view[0], -58.8, 0.0, view[1], view[2], view[3]));
                at(t + 11, mc -> shot(mc, "trailer_loaded_" + name));
                t += 12;
            }
            for (int i = 0; i < 7; i++) {
                double x = 130.0 + i * 6.0;
                int n = i;
                double far = n < 3 ? 1.0 : 1.7;
                at(t, mc -> aim(mc, x, -59.4, 30.0 + 1.6 * far, 2.6 * far, 1.7 * far, 5.0 * far));
                at(t + 11, mc -> shot(mc, "trailer_gate_" + n));
                t += 12;
            }
        }
        if (only.isEmpty() || only.contains("road")) {
            CarEntity[] rigs = new CarEntity[4];
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                com.reiko.cars.custom.Build pickup = com.reiko.cars.custom.Examples.of(CarType.PICKUP_FRAME);
                rigs[0] = custom(level, CarType.PICKUP_FRAME, pickup, 200.0, 0.0, 0.0F);
                hitched(level, "horses", rigs[0]);
                rigs[1] = custom(level, CarType.PICKUP_FRAME, with(CarType.PICKUP_FRAME, "tow_fifth", 0x24262B), 208.0, 0.0, 0.0F);
                hitched(level, "gooseneck", rigs[1]);
                rigs[2] = custom(level, CarType.HAULER_FRAME, with(CarType.HAULER_FRAME, "tow_fifth", 0x24262B), 216.0, 0.0, 0.0F);
                hitched(level, "lowboy", rigs[2]);
                rigs[3] = ModEntities.car(CarType.SEMI_TRUCK).create(level);
                rigs[3].moveTo(224.0, -60.0, 0.0, 0.0F, 0.0F);
                level.addFreshEntity(rigs[3]);
                hitched(level, "reefer", rigs[3]);
                rigs[0].setOwner(player);
                rigs[0].setFuel(rigs[0].tankCapacity());
            }));
            t += 40;
            String[] names = {"horses", "gooseneck", "lowboy", "reefer"};
            double[] sizes = {8.0, 11.0, 14.0, 14.0};
            for (int i = 0; i < 4; i++) {
                double x = 200.0 + i * 8.0;
                double far = sizes[i];
                String name = names[i];
                at(t, mc -> aim(mc, x, -59.0, -far * 0.33, far * 0.75, far * 0.4, far * 0.5));
                at(t + 11, mc -> shot(mc, "trailer_road_" + name + "_1"));
                at(t + 12, mc -> aim(mc, x, -59.2, -far * 0.2, 3.4, 1.4, 0.4));
                at(t + 23, mc -> shot(mc, "trailer_road_" + name + "_2hitch"));
                t += 24;
            }
            // And off round a bend.
            at(t, mc -> server(mc, player -> player.startRiding(rigs[0], true)));
            at(t + 15, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                mc.options.keyUp.setDown(true);
            });
            at(t + 70, mc -> mc.options.keyLeft.setDown(true));
            at(t + 95, mc -> shot(mc, "trailer_road_driving"));
            at(t + 96, mc -> {
                mc.options.keyUp.setDown(false);
                mc.options.keyLeft.setDown(false);
            });
            t += 100;
        }
        at(t + 5, mc -> mc.stop());
    }

    // ---- monster trucks, tracks, hulls and jets: ./gradlew runClient -Pshowcase=wild[:looks,near,mixes,crush,tracks,swim,jet,bench] ----

    /** Parts the finished ones haven't got: frame, paint and what's added. */
    private static final List<Styled> WILDER = List.of(
            new Styled("monster_van", CarType.MONSTER_FRAME, 0xC2262D, "front_boxy rear_panel roofext_rack"),
            new Styled("pontoons", CarType.OFF_ROAD_FRAME, 0xE0B030, "hull_pontoons waterdrive_outboard tire_paddle"),
            new Styled("collar", CarType.PICKUP_FRAME, 0x3A4048, "hull_collar waterdrive_jet"),
            new Styled("prop", CarType.COMPACT_FRAME, 0x6AA84F, "hull_boat waterdrive_prop"),
            new Styled("pulse", CarType.PICKUP_FRAME, 0x8C5A2B, "jet_pulse"),
            new Styled("turbojet", CarType.CRUISER_FRAME, 0x1E1F24, "jet_turbojet"),
            new Styled("twin", CarType.HAULER_FRAME, 0xE8E6DF, "jet_twin"),
            new Styled("turbofan", CarType.VAN_FRAME, 0xD9601A, "jet_turbofan"));

    private static com.reiko.cars.custom.CustomCar wild(ServerLevel level, String id, double x, double z, float yaw) {
        com.reiko.cars.custom.Examples.Wild wild = com.reiko.cars.custom.Examples.wild(id);
        com.reiko.cars.custom.CustomCar car = custom(level, wild.type(), wild.build(), x, z, yaw);
        car.setColor(wild.color());
        return car;
    }

    private static com.reiko.cars.custom.CustomCar monster(ServerLevel level, double x, double z) {
        return custom(level, CarType.MONSTER_FRAME, com.reiko.cars.custom.Examples.of(CarType.MONSTER_FRAME), x, z, 0.0F);
    }

    /** Gets the player in {@code car}, its engine running. */
    private static void drive(ServerPlayer player, com.reiko.cars.custom.CustomCar car) {
        player.stopRiding();
        car.setOwner(player);
        car.setFuel(car.tankCapacity());
        player.startRiding(car, true);
    }

    private static void wildScript(List<String> only) {
        List<String> ids = new ArrayList<>(List.of("monster"));
        com.reiko.cars.custom.Examples.wild().forEach(each -> ids.add(each.id()));
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 14.0, (i / 4) * 16.0};
        com.reiko.cars.custom.CustomCar[] car = new com.reiko.cars.custom.CustomCar[2];
        CarEntity[] flat = new CarEntity[4];
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
            });
        });
        int t = 25;
        if (only.isEmpty() || only.contains("looks") || only.contains("near")) {
            at(t, mc -> server(mc, player -> {
                for (int i = 0; i < ids.size(); i++) {
                    double[] at = place.apply(i);
                    if (i == 0) {
                        monster(player.serverLevel(), at[0], at[1]);
                    } else {
                        wild(player.serverLevel(), ids.get(i), at[0], at[1], 0.0F);
                    }
                }
            }));
            t += 45;
            for (String view : List.of("1front", "2rear", "3near", "4under")) {
                if (!only.isEmpty() && !only.contains(view.charAt(0) < '3' ? "looks" : "near")) {
                    continue;
                }
                for (int i = 0; i < ids.size(); i++) {
                    double[] at = place.apply(i);
                    CarType type = i == 0 ? CarType.MONSTER_FRAME : com.reiko.cars.custom.Examples.wild(ids.get(i)).type();
                    double far = type.length * (i == 0 ? 1.15 : 0.95);
                    int n = i;
                    at(t, mc -> {
                        switch (view) {
                            case "1front" -> aim(mc, at[0], n == 0 ? -58.5 : -59.0, at[1] + 0.4, far * 0.6, far * 0.36, far * 0.82);
                            case "2rear" -> aim(mc, at[0], n == 0 ? -58.5 : -59.0, at[1] - 0.4, far * 0.6, far * 0.36, -far * 0.82);
                            case "3near" -> aim(mc, at[0] + 0.8, -59.5, at[1] - 0.6, far * 0.55, 0.5, -0.4);
                            default -> aim(mc, at[0], -59.3, at[1] - type.length * 0.4, far * 0.2, 0.1, -far * 0.5);
                        }
                    });
                    at(t + FLEET_SPAN + 4, mc -> shot(mc, "wild_" + ids.get(n) + "_" + view));
                    t += FLEET_SPAN + 5;
                }
            }
        }
        if (only.isEmpty() || only.contains("mixes")) {
            at(t, mc -> server(mc, player -> {
                for (int i = 0; i < WILDER.size(); i++) {
                    com.reiko.cars.custom.CustomCar mix = custom(player.serverLevel(), WILDER.get(i).type, WILDER.get(i).build(), 100.0 + place.apply(i)[0], place.apply(i)[1], 0.0F);
                    mix.setColor(WILDER.get(i).color);
                }
                player.teleportTo(player.serverLevel(), 100.0, -55.0, -10.0, 0.0F, 20.0F);
            }));
            t += 40;
            for (int side : new int[] {1, -1}) {
                for (int i = 0; i < WILDER.size(); i++) {
                    Styled mix = WILDER.get(i);
                    double[] at = place.apply(i);
                    double far = mix.type.length;
                    at(t, mc -> aim(mc, 100.0 + at[0], -58.9, at[1] + side * 0.4, far * 0.6, far * 0.36, side * far * 0.82));
                    at(t + FLEET_SPAN + 4, mc -> shot(mc, "wild_mix_" + mix.name + (side > 0 ? "_1front" : "_2rear")));
                    t += FLEET_SPAN + 5;
                }
            }
        }
        if (only.isEmpty() || only.contains("crush")) {
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                car[0] = monster(level, 200.0, 0.0);
                List<CarType> under = List.of(CarType.SEDAN, CarType.HATCHBACK, CarType.SPORTS_CAR, CarType.SEDAN);
                for (int i = 0; i < 4; i++) {
                    flat[i] = ModEntities.car(under.get(i)).create(level);
                    // (Side by side across its way, and one along it to begin with.)
                    flat[i].moveTo(200.0, -60.0, i == 0 ? 14.0 : 18.5 + i * 2.6, i == 0 ? 0.0F : 90.0F, 0.0F);
                    level.addFreshEntity(flat[i]);
                }
                drive(player, car[0]);
            }));
            at(t + 20, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                look(mc, 75.0F, 12.0F);
            });
            at(t + 30, mc -> mc.options.keyUp.setDown(true));
            // It comes up on them on its own time: a picture whenever it's got to where one's wanted.
            for (int i = 0; i < 46; i++) {
                int n = i;
                at(t + 40 + i * 2, mc -> {
                    if (mc.player.getVehicle() != null && mc.player.getVehicle().getZ() > 9.0 && mc.player.getVehicle().getZ() < 34.0) {
                        shot(mc, "wild_crush_1side" + String.format("%02d", n));
                    }
                    if (mc.player.getVehicle() != null && mc.player.getVehicle().getZ() > 30.0) {
                        mc.options.keyUp.setDown(false);
                        mc.options.keyJump.setDown(true);
                    }
                });
            }
            at(t + 140, mc -> {
                mc.options.keyUp.setDown(false);
                mc.options.keyJump.setDown(false);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, ServerPlayer::stopRiding);
            });
            at(t + 145, mc -> aim(mc, 200.0, -59.4, 14.0, 4.2, 2.2, -3.6));
            at(t + 158, mc -> shot(mc, "wild_crush_2after"));
            at(t + 159, mc -> aim(mc, 200.0, -59.4, 23.6, 5.4, 3.4, -5.4));
            at(t + 172, mc -> shot(mc, "wild_crush_3after"));
            // Down on one out of the air, and left standing on it.
            at(t + 173, mc -> server(mc, player -> {
                car[1] = monster(player.serverLevel(), 230.0, 0.6);
                flat[0] = ModEntities.car(CarType.SEDAN).create(player.serverLevel());
                flat[0].moveTo(230.0, -60.0, 0.0, 90.0F, 0.0F);
                car[1].setPos(230.0, -55.0, 0.6);
                player.serverLevel().addFreshEntity(flat[0]);
            }));
            at(t + 174, mc -> aim(mc, 230.0, -58.8, 0.0, 5.6, 1.6, 4.4));
            for (int i = 0; i < 4; i++) {
                int n = i;
                at(t + 182 + i * 4, mc -> shot(mc, "wild_crush_4land" + n));
            }
            at(t + 215, mc -> shot(mc, "wild_crush_5stands"));
            t += 218;
        }
        if (only.isEmpty() || only.contains("tracks")) {
            int i = 0;
            for (String id : List.of("tank", "half_track", "snow_cat")) {
                double x = 300.0 + 30.0 * i++;
                at(t, mc -> server(mc, player -> {
                    ServerLevel level = player.serverLevel();
                    if (id.equals("snow_cat")) {
                        for (BlockPos at : BlockPos.betweenClosed((int) x - 12, -60, -6, (int) x + 12, -60, 40)) {
                            level.setBlock(at, Blocks.SNOW.defaultBlockState().setValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS, 2), 2);
                        }
                    } else {
                        // Rough ground: a step up of one, then down again.
                        for (BlockPos at : BlockPos.betweenClosed((int) x - 4, -60, 14, (int) x + 4, -60, 17)) {
                            level.setBlock(at, Blocks.COARSE_DIRT.defaultBlockState(), 2);
                        }
                    }
                    car[0] = wild(level, id, x, 0.0, 0.0F);
                    drive(player, car[0]);
                }));
                at(t + 20, mc -> {
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    look(mc, 75.0F, 12.0F);
                    mc.options.keyUp.setDown(true);
                });
                for (int n = 0; n < 12; n++) {
                    int shot = n;
                    at(t + 34 + n * 4, mc -> shot(mc, "wild_" + id + "_5drive" + String.format("%02d", shot)));
                }
                at(t + 82, mc -> {
                    mc.options.keyUp.setDown(false);
                    mc.options.keyJump.setDown(true);
                });
                at(t + 100, mc -> {
                    mc.options.keyJump.setDown(false);
                    mc.options.keyLeft.setDown(true);
                });
                at(t + 104, mc -> shot(mc, "wild_" + id + "_6turn0"));
                at(t + 112, mc -> shot(mc, "wild_" + id + "_6turn1"));
                at(t + 113, mc -> mc.options.keyLeft.setDown(false));
                t += 116;
            }
        }
        if (only.isEmpty() || only.contains("swim")) {
            int i = 0;
            for (String id : List.of("amphibian", "paddle_wagon")) {
                double x = 420.0 + 40.0 * i++;
                at(t, mc -> server(mc, player -> {
                    ServerLevel level = player.serverLevel();
                    // A pond three deep with a slope down into it.
                    for (int z = 8; z <= 46; z++) {
                        int down = Math.min(3, (z - 6) / 2);
                        for (BlockPos at : BlockPos.betweenClosed((int) x - 12, -60 - down, z, (int) x + 12, -61, z)) {
                            level.setBlock(at, Blocks.WATER.defaultBlockState(), 2);
                        }
                    }
                    car[0] = wild(level, id, x, 0.0, 0.0F);
                    drive(player, car[0]);
                }));
                at(t + 20, mc -> {
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    look(mc, 60.0F, 14.0F);
                    mc.options.keyUp.setDown(true);
                });
                for (int n = 0; n < 9; n++) {
                    int shot = n;
                    at(t + 34 + n * 7, mc -> shot(mc, "wild_" + id + "_7swim" + shot));
                }
                at(t + 98, mc -> {
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    look(mc, 0.0F, 10.0F);
                });
                at(t + 102, mc -> shot(mc, "wild_" + id + "_8inside"));
                at(t + 103, mc -> look(mc, -60.0F, 50.0F));
                at(t + 106, mc -> shot(mc, "wild_" + id + "_8inside_down"));
                at(t + 107, mc -> {
                    mc.options.keyUp.setDown(false);
                    server(mc, player -> {
                        player.stopRiding();
                        player.teleportTo(player.serverLevel(), x + 5.0, -58.0, player.getZ() - 5.0, 0.0F, 20.0F);
                    });
                });
                at(t + 112, mc -> aim(mc, car[0].getX(), -60.4, car[0].getZ() - 0.4, 4.0, 1.8, -4.6));
                at(t + 126, mc -> shot(mc, "wild_" + id + "_9still"));
                t += 128;
            }
        }
        if (only.isEmpty() || only.contains("jet")) {
            at(t, mc -> server(mc, player -> {
                player.serverLevel().setDayTime(12800);
                car[0] = wild(player.serverLevel(), "jet_car", 540.0, 0.0, 0.0F);
                drive(player, car[0]);
            }));
            at(t + 20, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                look(mc, 40.0F, 10.0F);
                press(mc, com.reiko.cars.client.ReikoCarsClient.JET, true);
            });
            at(t + 22, mc -> press(mc, com.reiko.cars.client.ReikoCarsClient.JET, false));
            at(t + 45, mc -> shot(mc, "wild_jet_1lit"));
            at(t + 80, mc -> shot(mc, "wild_jet_2spooled"));
            at(t + 81, mc -> mc.options.keyUp.setDown(true));
            for (int n = 0; n < 4; n++) {
                int shot = n;
                at(t + 90 + n * 9, mc -> shot(mc, "wild_jet_3push" + shot));
            }
            at(t + 118, mc -> look(mc, 0.0F, 10.0F));
            at(t + 124, mc -> shot(mc, "wild_jet_4behind"));
            at(t + 125, mc -> look(mc, 150.0F, 8.0F));
            at(t + 131, mc -> shot(mc, "wild_jet_5front"));
            at(t + 132, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                look(mc, 0.0F, 5.0F);
            });
            at(t + 140, mc -> shot(mc, "wild_jet_6inside"));
            at(t + 141, mc -> {
                mc.options.keyUp.setDown(false);
                mc.options.hideGui = true;
                server(mc, player -> {
                    player.stopRiding();
                    player.serverLevel().setDayTime(14000);
                    player.teleportTo(player.serverLevel(), 700.0, -55.0, -10.0, 0.0F, 20.0F);
                    // The other kinds, side by side at night, lit.
                    int k = 0;
                    for (Styled mix : WILDER.subList(4, 8)) {
                        com.reiko.cars.custom.CustomCar other = custom(player.serverLevel(), mix.type, mix.build(), 700.0 + 12.0 * k++, 0.0, 0.0F);
                        other.setColor(mix.color);
                    }
                });
            });
            // (Nobody's in them, so it's only here that they're lit.)
            at(t + 170, mc -> mc.level.getEntitiesOfClass(com.reiko.cars.custom.CustomCar.class, mc.player.getBoundingBox().inflate(80.0)).forEach(each -> {
                each.setJet(true);
                each.pushJet(true);
            }));
            for (int k = 0; k < 4; k++) {
                int n = k;
                at(t + 200 + 14 * k, mc -> aim(mc, 700.0 + 12.0 * n, -59.0, -2.6, 4.0, 1.6, -4.0));
                at(t + 212 + 14 * k, mc -> shot(mc, "wild_jet_7" + WILDER.get(4 + n).name));
            }
            t += 260;
        }
        if (only.isEmpty() || only.contains("bench")) {
            BlockPos bench = new BlockPos(0, -60, 60);
            at(t, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, player -> {
                    player.stopRiding();
                    player.serverLevel().setDayTime(5000);
                    player.serverLevel().setBlockAndUpdate(bench, ModBlocks.PARTS_BENCH.get().defaultBlockState());
                    player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 64));
                });
            });
            at(t + 5, mc -> aim(mc, 0.5, -59.4, 60.5, 0.0, 0.6, 2.4));
            at(t + 25, mc -> press(mc, mc.options.keyUse, true));
            at(t + 27, mc -> press(mc, mc.options.keyUse, false));
            t += 35;
            for (String id : List.of("monster_frame", "suspension_monster", "tire_monster", "rollers_tank", "track_steel", "hull_boat", "waterdrive_paddle", "jet_twin")) {
                com.reiko.cars.custom.PartKind.Group page = id.endsWith("_frame") ? com.reiko.cars.custom.PartKind.Group.FRAMES
                        : com.reiko.cars.custom.CustomParts.get(id).group();
                at(t, mc -> {
                    hover(mc, 4.0, 4.0);
                    showPart(mc, id, page, com.reiko.cars.custom.Grade.STOCK);
                });
                at(t + 12, mc -> shot(mc, "wild_bench_" + id));
                t += 14;
            }
        }
        at(t + 5, Minecraft::stop);
    }

    // ---- winches, plows, tow gear and light bars: ./gradlew runClient -Pshowcase=addons[:looks,winch,plow,tow,night] ----

    /** Trucks with something of everything on them: frame, paint and what's added. */
    private static final List<Styled> EQUIPPED = List.of(new Styled("recovery", CarType.OFF_ROAD_FRAME, 0x4C5B3C, "winch_recovery lightbar_led tow_hook"),
            new Styled("plow_v", CarType.PICKUP_FRAME, 0xD9A321, "plow_v lightbar_beacon tow_ball rear_bed"),
            new Styled("wrecker", CarType.HAULER_FRAME, 0xE8E6DF, "tow_boom winch_hydraulic lightbar_beacon"),
            new Styled("crane", CarType.PICKUP_FRAME, 0x2A4F7A, "tow_crane winch_electric lightbar_round"),
            new Styled("highway", CarType.HAULER_FRAME, 0xD9601A, "plow_highway lightbar_beacon tow_fifth"),
            new Styled("box", CarType.PICKUP_FRAME, 0x9C3B2E, "plow_box lightbar_spots tow_fifth"),
            new Styled("timber", CarType.OFF_ROAD_FRAME, 0x6E4B2F, "plow_timber lightbar_lanterns winch_hand"),
            new Styled("straight", CarType.VAN_FRAME, 0x4FA39A, "plow_straight lightbar_curved winch_rope tow_hook"));

    private static void addOnsScript(List<String> only) {
        java.util.function.IntFunction<double[]> place = i -> new double[] {(i % 4 - 1.5) * 14.0, (i / 4) * 16.0};
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.serverLevel().setDayTime(5000);
                player.getInventory().clearContent();
                for (int i = 0; i < EQUIPPED.size(); i++) {
                    Styled truck = EQUIPPED.get(i);
                    com.reiko.cars.custom.CustomCar car = custom(player.serverLevel(), truck.type, truck.build(),
                            place.apply(i)[0], place.apply(i)[1], 0.0F);
                    car.setColor(truck.color);
                    if (i % 2 == 0) {
                        car.movePlow();
                    }
                }
            });
        });
        int t = 70;
        if (only.isEmpty() || only.contains("looks") || only.contains("night")) {
            for (String view : List.of("1front", "2rear", "3night")) {
                if (view.equals("3night")) {
                    at(t, mc -> server(mc, player -> {
                        player.serverLevel().setDayTime(18000);
                        for (com.reiko.cars.custom.CustomCar car : player.serverLevel().getEntitiesOfClass(com.reiko.cars.custom.CustomCar.class, player.getBoundingBox().inflate(80.0))) {
                            car.switchLightBar(player);
                        }
                    }));
                    t += 20;
                }
                if (!only.isEmpty() && !only.contains("looks") && !view.equals("3night")) {
                    continue;
                }
                for (int i = 0; i < EQUIPPED.size(); i++) {
                    Styled truck = EQUIPPED.get(i);
                    double[] at = place.apply(i);
                    double far = truck.type.length * 0.95;
                    double side = view.equals("2rear") ? -1.0 : 1.0;
                    at(t, mc -> aim(mc, at[0], -59.0, at[1] + side * 0.4, far * 0.6, far * 0.36, side * far * 0.82));
                    at(t + FLEET_SPAN + 4, mc -> shot(mc, "addon_" + truck.name + "_" + view));
                    t += FLEET_SPAN + 5;
                }
            }
        }
        if (only.isEmpty() || only.contains("winch")) {
            com.reiko.cars.custom.CustomCar[] truck = new com.reiko.cars.custom.CustomCar[1];
            CarEntity[] stuck = new CarEntity[1];
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                // A car in a ditch: two down, with straight sides.
                for (int x = 97; x <= 103; x++) {
                    for (int z = 8; z <= 16; z++) {
                        for (int y = -61; y >= -62; y--) {
                            level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                        }
                    }
                }
                truck[0] = custom(level, CarType.PICKUP_FRAME, with(CarType.PICKUP_FRAME, "winch_electric lightbar_round", 0x24262B), 100.0, 0.0, 0.0F);
                stuck[0] = ModEntities.car(CarType.SEDAN).create(level);
                stuck[0].moveTo(100.0, -62.0, 13.0, 0.0F, 0.0F);
                level.addFreshEntity(stuck[0]);
                player.teleportTo(level, 101.5, -60.0, 6.5, 120.0F, 20.0F);
                truck[0].setOwner(player);
            }));
            at(t + 20, mc -> server(mc, player -> truck[0].winch().use(player, false)));
            at(t + 25, mc -> {
                mc.options.hideGui = false;
                look(mc, 102.6, -60.0, 6.6, 40.0F, 38.0F);
            });
            at(t + 45, mc -> shot(mc, "addon_winch_1inhand"));
            at(t + 46, mc -> server(mc, player -> {
                truck[0].winch().hook(player, stuck[0], BlockPos.ZERO, stuck[0].position().add(0.0, 0.5, -1.6));
                truck[0].winch().use(player, false);
            }));
            at(t + 48, mc -> aim(mc, 100.0, -60.0, 6.5, 6.0, 3.6, -1.6));
            for (int i = 0; i < 5; i++) {
                int n = i;
                at(t + 75 + i * 28, mc -> shot(mc, "addon_winch_" + (n + 2)));
            }
            t += 200;
            at(t, mc -> mc.options.hideGui = true);
        }
        if (only.isEmpty() || only.contains("plow")) {
            com.reiko.cars.custom.CustomCar[] plow = new com.reiko.cars.custom.CustomCar[1];
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(3000);
                for (int x = 140; x <= 170; x++) {
                    for (int z = 4; z <= 60; z++) {
                        level.setBlock(new BlockPos(x, -60, z), Blocks.SNOW.defaultBlockState().setValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS, 4), 2);
                    }
                }
                plow[0] = custom(level, CarType.PICKUP_FRAME, with(CarType.PICKUP_FRAME, "plow_straight lightbar_beacon", 0xD9A321), 156.5, 0.0, 0.0F);
                plow[0].setColor(0xD9A321);
                plow[0].setOwner(player);
                plow[0].setFuel(plow[0].tankCapacity());
                plow[0].movePlow();
                plow[0].switchLightBar(player);
                player.startRiding(plow[0], true);
            }));
            at(t + 20, mc -> {
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                mc.player.setXRot(-24.0F); // from in front, that's looking down on it
                mc.options.keyUp.setDown(true);
            });
            at(t + 75, mc -> shot(mc, "addon_plow_1"));
            at(t + 76, mc -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                mc.player.setXRot(24.0F);
            });
            at(t + 95, mc -> shot(mc, "addon_plow_2"));
            at(t + 96, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.player.setXRot(14.0F);
            });
            at(t + 100, mc -> shot(mc, "addon_plow_3cab"));
            at(t + 101, mc -> {
                mc.options.keyUp.setDown(false);
                mc.options.hideGui = true;
                server(mc, ServerPlayer::stopRiding);
            });
            at(t + 110, mc -> aim(mc, plow[0].getX(), -60.0, plow[0].getZ() - 5.0, 7.0, 6.0, -8.0));
            at(t + 125, mc -> shot(mc, "addon_plow_4road"));
            t += 127;
        }
        if (only.isEmpty() || only.contains("tow")) {
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                int i = 0;
                for (String gear : List.of("tow_hook", "tow_crane", "tow_boom")) {
                    CarType type = i == 2 ? CarType.HAULER_FRAME : CarType.PICKUP_FRAME;
                    com.reiko.cars.custom.CustomCar truck = custom(level, type, with(type, gear, 0xD9A321), 200.0 + 9.0 * i, 0.0, 0.0F);
                    net.minecraft.world.phys.Vec3 at = com.reiko.cars.tow.Towing.pickupPoint(truck);
                    CarEntity towed = ModEntities.car(i == 0 ? CarType.HATCHBACK : CarType.SEDAN).create(level);
                    towed.moveTo(at.x, -60.0, at.z - towed.carType().length / 2.0 - 0.2, 0.0F, 0.0F);
                    level.addFreshEntity(towed);
                    towed.startRiding(truck, true);
                    i++;
                }
            }));
            for (int i = 0; i < 3; i++) {
                double x = 200.0 + 9.0 * i;
                int n = i;
                at(t + 30 + i * 24, mc -> aim(mc, x, -59.0, -2.6, 5.4, 2.4, 1.4));
                at(t + 41 + i * 24, mc -> shot(mc, "addon_tow_" + n + "_1"));
                at(t + 42 + i * 24, mc -> aim(mc, x, -59.4, -2.6, 2.8, 1.2, -0.3));
                at(t + 53 + i * 24, mc -> shot(mc, "addon_tow_" + n + "_2near"));
            }
            t += 104;
        }
        if (only.isEmpty() || only.contains("hands")) {
            // What it says when they're looked at: with empty hands, with a part, and with the wrench.
            com.reiko.cars.custom.CustomCar[] truck = new com.reiko.cars.custom.CustomCar[2];
            com.reiko.cars.custom.CustomTrailer[] behind = new com.reiko.cars.custom.CustomTrailer[1];
            at(t, mc -> server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                truck[0] = custom(level, CarType.PICKUP_FRAME, with(CarType.PICKUP_FRAME, "winch_electric plow_straight tow_ball lightbar_led", 0x2F6FB3), 260.0, 0.0, 0.0F);
                truck[1] = custom(level, CarType.PICKUP_FRAME, with(CarType.PICKUP_FRAME, "hood_cowl", 0xB33A2F), 270.0, 0.0, 0.0F);
                behind[0] = trailer(level, "horses", 280.0, 0.0, 0.0F);
                truck[0].setOwner(player);
                truck[1].setOwner(player);
                behind[0].setOwner(player);
            }));
            at(t + 1, mc -> {
                mc.options.hideGui = false;
                hold(mc, ItemStack.EMPTY);
            });
            record Look(String name, int on, com.reiko.cars.custom.PartSlot slot, String part, String held, double dx, double dy, double dz) {
            }
            List<Look> looks = List.of(
                    new Look("1bar", 0, com.reiko.cars.custom.PartSlot.LIGHT_BAR, "lightbar_led", "", 0.8, 0.5, 2.2),
                    new Look("2plow", 0, com.reiko.cars.custom.PartSlot.PLOW, "plow_straight", "", 0.7, 1.2, 2.0),
                    new Look("3winch", 1, com.reiko.cars.custom.PartSlot.WINCH, "winch_electric", "winch_electric", 0.9, 0.9, 1.8),
                    new Look("4ball", 1, com.reiko.cars.custom.PartSlot.TOW_GEAR, "tow_ball", "tow_ball", 0.8, 1.1, -1.8),
                    new Look("5box", 1, com.reiko.cars.custom.PartSlot.PLOW, "plow_box", "plow_box", 1.3, 1.4, 2.6),
                    new Look("6axle", 2, com.reiko.cars.custom.PartSlot.GATE, "gate_ramp", "wrench", 2.0, 0.4, 0.4));
            for (int i = 0; i < looks.size(); i++) {
                Look look = looks.get(i);
                at(t + 20 + i * 24, mc -> {
                    hold(mc, look.held.isEmpty() ? ItemStack.EMPTY : look.held.equals("wrench") ? new ItemStack(ModItems.CAR_WRENCH.get()) : part(look.held));
                    aimAt(mc, look.on < 2 ? truck[look.on] : behind[0], look.slot, look.part, look.dx, look.dy, look.dz);
                });
                at(t + 40 + i * 24, mc -> shot(mc, "addon_hands_" + look.name));
            }
            t += 44 + looks.size() * 24;
        }
        at(t + 5, mc -> mc.stop());
    }

    // ---- the junkyards, barns and lone wrecks of an ordinary world, wherever it's put them: ./gradlew runClient -Pshowcase=junkyard[:seed] ----

    private static void junkyardScript() {
        record View(String name, double x, double z, double up, double toX, double toZ, double toUp) {
        }
        java.util.Map<String, List<View>> views = new java.util.LinkedHashMap<>();
        views.put("junkyard", List.of(new View("1air", -6.0, -14.0, 17.0, 17.0, 14.0, 0.0), new View("2gate", 16.5, -8.0, 2.2, 16.5, 8.0, 2.4),
                new View("2sign", 17.0, -3.0, 5.9, 17.0, 0.0, 5.5), new View("4inside", 7.6, 4.2, 2.0, 4.0, 7.0, 0.7),
                new View("3lane", 16.5, 5.0, 2.4, 22.0, 24.0, 0.6), new View("4office", 14.0, 11.0, 2.4, 5.0, 4.0, 1.2),
                new View("5back", 16.5, 17.0, 3.2, 15.0, 30.0, 1.4), new View("6side", 40.0, 34.0, 14.0, 17.0, 14.0, 0.0)));
        views.put("old_barn", List.of(new View("1front", -4.0, -9.0, 4.5, 5.5, 5.0, 3.0), new View("2inside", 5.5, 0.5, 1.9, 5.5, 8.0, 1.6),
                new View("3loft", 2.0, 3.0, 4.2, 7.5, 12.0, 4.5), new View("4back", 16.0, 22.0, 9.0, 5.5, 7.0, 3.0)));
        views.put("roadside_wreck", List.of(new View("1", -3.5, 0.5, 2.6, 3.5, 5.5, 0.6), new View("2", 10.0, 11.0, 4.0, 3.5, 5.5, 0.5)));
        com.reiko.cars.junkyard.WreckSitePiece[] found = new com.reiko.cars.junkyard.WreckSitePiece[1];
        int t = 40;
        for (String site : views.keySet()) {
            at(t, mc -> {
                mc.options.hideGui = true;
                server(mc, player -> {
                    ServerLevel level = player.serverLevel();
                    level.setDayTime(3500);
                    var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE)
                            .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, ReikoCars.id(site)));
                    long before = System.nanoTime();
                    var at = level.getChunkSource().getGenerator().findNearestMapStructure(level, net.minecraft.core.HolderSet.direct(structure), player.blockPosition(), 60, false);
                    ReikoCars.LOGGER.info("SHOWCASE {} at {} from {} ({} ms)", site, at == null ? null : at.getFirst(), player.blockPosition(), (System.nanoTime() - before) / 1000000);
                    if (at == null) {
                        return;
                    }
                    var start = level.getChunk(at.getFirst()).getStartForStructure(structure.value());
                    found[0] = (com.reiko.cars.junkyard.WreckSitePiece) start.getPieces().getFirst();
                    var middle = found[0].getBoundingBox().getCenter();
                    player.teleportTo(level, middle.getX(), middle.getY() + 25.0, middle.getZ(), 0.0F, 80.0F);
                    player.getAbilities().flying = true;
                    player.onUpdateAbilities();
                });
            });
            t += 220;
            for (View view : views.get(site)) {
                at(t, mc -> {
                    var from = found[0].at(view.x, view.z);
                    var to = found[0].at(view.toX, view.toZ);
                    aim(mc, to.x, to.y + view.toUp, to.z, from.x - to.x, view.up - view.toUp, from.z - to.z);
                });
                at(t + 24, mc -> shot(mc, site + "_" + view.name));
                t += 26;
            }
            at(t, mc -> server(mc, player -> {
                var box = net.minecraft.world.phys.AABB.of(found[0].getBoundingBox()).inflate(2.0);
                player.serverLevel().getEntities((net.minecraft.world.entity.Entity) null, box, entity -> entity != player)
                        .forEach(entity -> ReikoCars.LOGGER.info("SHOWCASE {}: {} at {}", site, entity.getName().getString(), entity.position()));
                if (!site.equals("junkyard")) {
                    return;
                }
                // The way to the next one: what a cartographer sells.
                var villager = net.minecraft.world.entity.EntityType.VILLAGER.create(player.serverLevel());
                villager.moveTo(player.position());
                for (var trade : net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(net.minecraft.world.entity.npc.VillagerProfession.CARTOGRAPHER).get(2)) {
                    var offer = trade.getOffer(villager, player.getRandom());
                    ReikoCars.LOGGER.info("SHOWCASE a cartographer sells: {}", offer == null ? "nothing" : offer.getCostA().getHoverName().getString() + " x" + offer.getCostA().getCount()
                            + " for " + offer.getResult().getHoverName().getString());
                    if (offer != null && offer.getResult().getHoverName().getString().equals("Junkyard Map")) {
                        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, offer.getResult().copy());
                    }
                }
            }));
            t += 2;
            if (site.equals("junkyard")) {
                at(t + 10, mc -> mc.options.hideGui = false);
                at(t + 60, mc -> shot(mc, "junkyard_7map"));
                at(t + 61, mc -> mc.setScreen(new com.reiko.cars.client.GpsScreen()));
                at(t + 100, mc -> shot(mc, "junkyard_8gps"));
                at(t + 101, mc -> {
                    mc.setScreen(null);
                    mc.options.hideGui = true;
                });
                t += 102;
            }
        }
        at(t + 5, mc -> mc.stop());
    }

    // ---- wrecks of every kind, brushing one, and rusty parts in slots: ./gradlew runClient -Pshowcase=wrecks ----

    private static void wrecksScript() {
        com.reiko.cars.custom.Wrecks.Kind[] kinds = com.reiko.cars.custom.Wrecks.Kind.values();
        com.reiko.cars.custom.CustomCar[] brushed = new com.reiko.cars.custom.CustomCar[1];
        at(20, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                player.getInventory().clearContent();
                net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(11L);
                for (int row = 0; row < kinds.length; row++) {
                    for (int i = 0; i < 6; i++) {
                        level.addFreshEntity(com.reiko.cars.custom.Wrecks.create(level, com.reiko.cars.custom.Wrecks.random(kinds[row], random),
                                new net.minecraft.world.phys.Vec3(i * 4.2 - 10.5, -60.0, row * 24.0), 180.0F + (i % 3 - 1) * 8.0F));
                    }
                }
                // One car at every level of rust.
                for (int rust = 0; rust <= 3; rust++) {
                    com.reiko.cars.custom.Build build = com.reiko.cars.custom.Examples.of(CarType.CRUISER_FRAME);
                    for (com.reiko.cars.custom.PartSlot slot : build.slots()) {
                        build = build.with(slot, build.get(slot).withRust(rust));
                    }
                    com.reiko.cars.custom.CustomCar car = custom(level, CarType.CRUISER_FRAME, build, rust * 4.0 - 6.0, 80.0, 180.0F);
                    car.setFrameRust(rust);
                    if (rust == 2) {
                        car.setPast(com.reiko.cars.custom.Past.WRECK);
                        brushed[0] = car;
                    }
                }
                // Flames on what's clean; what's rusty doesn't take them.
                com.reiko.cars.custom.Build half = com.reiko.cars.custom.Examples.of(CarType.CRUISER_FRAME);
                for (com.reiko.cars.custom.PartSlot slot : List.of(com.reiko.cars.custom.PartSlot.DOOR_FL, com.reiko.cars.custom.PartSlot.HOOD)) {
                    half = half.with(slot, half.get(slot).withRust(2));
                }
                com.reiko.cars.custom.CustomCar flames = custom(level, CarType.CRUISER_FRAME, half, 12.0, 80.0, 180.0F);
                flames.setLivery(new com.reiko.cars.tuning.Livery(7, 0, com.reiko.cars.tuning.Livery.Stripes.values()[0], com.reiko.cars.tuning.Livery.FIRE,
                        com.reiko.cars.tuning.Livery.Flames.LONG, 0, com.reiko.cars.tuning.Livery.TwoTone.values()[0]));
            });
        });
        int t = 60;
        for (int row = 0; row < kinds.length; row++) {
            int z = row * 24;
            String name = kinds[row].name().toLowerCase(java.util.Locale.ROOT);
            at(t, mc -> aim(mc, 0.0, -59.6, z, 0.0, 4.2, -10.5));
            at(t + 12, mc -> shot(mc, "wrecks_" + name));
            for (int i = 0; i < 3; i++) {
                double x = i * 8.4 - 8.4;
                at(t + 13 + i * 12, mc -> aim(mc, x, -59.4, z, 1.5, 1.7, -4.8));
                at(t + 24 + i * 12, mc -> shot(mc, "wrecks_" + name + "_" + x));
            }
            t += 50;
        }
        at(t, mc -> aim(mc, 0.0, -59.6, 80.0, 3.0, 3.2, -8.0));
        at(t + 12, mc -> shot(mc, "wrecks_levels"));
        at(t + 12, mc -> aim(mc, 12.0, -59.4, 80.0, 4.4, 1.9, -4.0));
        at(t + 24, mc -> shot(mc, "wrecks_flames"));
        at(t + 24, mc -> aim(mc, 12.0, -59.4, 80.0, -4.4, 1.9, -4.0));
        at(t + 36, mc -> shot(mc, "wrecks_flames_other"));
        t += 26;
        at(t + 13, mc -> {
            mc.options.hideGui = false;
            hold(mc, new ItemStack(ModItems.WIRE_BRUSH.get()));
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
                net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(3L);
                for (int i = 9; i < 30; i++) {
                    player.getInventory().setItem(i, com.reiko.cars.custom.Wrecks.part(random));
                }
                for (int i = 0; i < 6; i++) {
                    player.getInventory().setItem(30 + i, com.reiko.cars.custom.Wrecks.stack(com.reiko.cars.custom.Wrecks.random(kinds[i % 3], random)));
                }
                player.getInventory().setItem(1, new ItemStack(ModItems.SCRAP_METAL.get(), 7));
            });
        });
        at(t + 14, mc -> aimAt(mc, brushed[0], com.reiko.cars.custom.PartSlot.DOOR_FL, "door_two_tone", 2.4, 0.9, -1.2));
        at(t + 26, mc -> shot(mc, "wrecks_brush_1"));
        at(t + 27, mc -> press(mc, mc.options.keyUse, true));
        at(t + 60, mc -> press(mc, mc.options.keyUse, false));
        at(t + 64, mc -> shot(mc, "wrecks_brush_2"));
        at(t + 65, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(t + 90, mc -> shot(mc, "wrecks_slots"));
        at(t + 92, mc -> { // coming on a junkyard, a car like none before it at a time
            net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(77L);
            StringBuilder took = new StringBuilder();
            for (int i = 0; i < 24; i++) {
                com.reiko.cars.custom.Wrecks.Wreck wreck = com.reiko.cars.custom.Wrecks.random(kinds[0], random);
                long before = System.nanoTime();
                com.reiko.cars.client.custom.CustomLook.of(wreck.type(), wreck.build(), wreck.frameRust());
                took.append(' ').append((System.nanoTime() - before) / 1000000);
            }
            ReikoCars.LOGGER.info("SHOWCASE a new wreck's look takes, in ms:{}", took);
        });
        at(t + 93, mc -> jeiShow(true, new ItemStack(ModItems.WIRE_BRUSH.get())));
        at(t + 115, mc -> shot(mc, "wrecks_jei_brush"));
        at(t + 116, mc -> jeiShow(false, new ItemStack(ModBlocks.CRUSHED_CAR.get())));
        at(t + 135, mc -> shot(mc, "wrecks_jei_crushed_car"));
        at(t + 140, mc -> mc.stop());
    }

    // ---- the mod's creative tabs, and which others share their page: ./gradlew runClient -Pshowcase=creative ----

    private static void creativeScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> player.setGameMode(GameType.CREATIVE));
        });
        at(40, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.level.enabledFeatures(), false)));
        List<java.util.function.Supplier<net.minecraft.world.item.CreativeModeTab>> tabs =
                List.of(com.reiko.cars.registry.ModCreativeTabs.CARS, com.reiko.cars.registry.ModCreativeTabs.CUSTOM);
        for (int i = 0; i < tabs.size(); i++) {
            int tab = i;
            at(60 + i * 25, mc -> {
                if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen screen) {
                    openTab(screen, tabs.get(tab).get());
                }
            });
            at(80 + i * 25, mc -> shot(mc, "creative_" + tab));
        }
        at(130, mc -> mc.stop());
    }

    /** Turns to the page {@code tab} is on and clicks it, as a player would. */
    private static void openTab(net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen screen, net.minecraft.world.item.CreativeModeTab tab) {
        List<net.minecraft.world.item.CreativeModeTab> all = net.neoforged.neoforge.common.CreativeModeTabRegistry.getSortedCreativeModeTabs();
        ReikoCars.LOGGER.info("Showcase: the creative tab {} is number {} of {}; it has {} items", tab.getDisplayName().getString(), all.indexOf(tab) + 1,
                all.size(), tab.getDisplayItems().size());
        for (int turned = 0; turned < 20 && !screen.getCurrentPage().getVisibleTabs().contains(tab); turned++) {
            for (var child : List.copyOf(screen.children())) {
                if (child instanceof net.minecraft.client.gui.components.Button button && button.getMessage().getString().equals(">")) {
                    button.onPress();
                    break;
                }
            }
        }
        var page = screen.getCurrentPage();
        double x = screen.getGuiLeft() + page.getColumn(tab) * 27 + 13;
        double y = page.isTop(tab) ? screen.getGuiTop() - 14 : screen.getGuiTop() + screen.getYSize() + 14;
        screen.mouseClicked(x, y, 0);
        screen.mouseReleased(x, y, 0);
    }

    // ---- the Parts Bench: ./gradlew runClient -Pshowcase=partsbench ----

    private static void partsBenchScript() {
        at(20, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            player.getInventory().clearContent();
            player.setGameMode(GameType.SURVIVAL);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            level.setBlockAndUpdate(BENCH, ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.NORTH));
            give(player, net.minecraft.world.item.Items.IRON_INGOT, 128);
            give(player, net.minecraft.world.item.Items.REDSTONE, 40);
            give(player, net.minecraft.world.item.Items.PISTON, 9);
            give(player, net.minecraft.world.item.Items.GLASS_PANE, 24);
            give(player, BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("buildcraftreborn", "gear_iron")), 40);
            give(player, BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("buildcraftreborn", "gear_gold")), 6);
        }));
        at(25, mc -> aim(mc, 2.5, -59.2, 3.5, 1.2, 1.0, -2.2));
        at(40, mc -> shot(mc, "bench_01_block"));
        at(41, mc -> press(mc, mc.options.keyUse, true));
        at(43, mc -> press(mc, mc.options.keyUse, false));
        at(50, mc -> hover(mc, 4.0, 4.0));
        at(60, mc -> shot(mc, "bench_02_frames"));
        at(61, mc -> showPart(mc, "engine_v8", com.reiko.cars.custom.PartKind.Group.MECHANICAL, com.reiko.cars.custom.Grade.STOCK));
        at(75, mc -> shot(mc, "bench_03_v8"));
        at(76, mc -> mc.gameMode.handleInventoryButtonClick(mc.player.containerMenu.containerId, com.reiko.cars.custom.PartsBenchMenu.button(
                partRecipe(mc, "engine_v8"), com.reiko.cars.custom.Grade.STOCK, false)));
        at(77, mc -> showPart(mc, "transmission_manual5", com.reiko.cars.custom.PartKind.Group.MECHANICAL, com.reiko.cars.custom.Grade.RACE));
        at(90, mc -> shot(mc, "bench_04_race_gearbox"));
        at(91, mc -> showPart(mc, "front_shark", com.reiko.cars.custom.PartKind.Group.EXTERIOR, com.reiko.cars.custom.Grade.STOCK));
        at(105, mc -> shot(mc, "bench_05_front"));
        at(106, mc -> showPart(mc, "tire_mud", com.reiko.cars.custom.PartKind.Group.WHEELS, com.reiko.cars.custom.Grade.STOCK));
        at(118, mc -> shot(mc, "bench_06_tire"));
        at(119, mc -> showPart(mc, "seat_race", com.reiko.cars.custom.PartKind.Group.INTERIOR, com.reiko.cars.custom.Grade.STOCK));
        at(121, mc -> hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 + 50.0, mc.getWindow().getGuiScaledHeight() / 2.0 - 40.0));
        at(135, mc -> shot(mc, "bench_07_seat"));
        at(140, mc -> jeiShow(true, part("engine_v8")));
        at(155, mc -> shot(mc, "bench_08_jei"));
        at(156, mc -> jeiShow(true, com.reiko.cars.custom.CustomPartItem.withGrade(part("engine_v8"), com.reiko.cars.custom.Grade.RACE)));
        at(168, mc -> shot(mc, "bench_09_jei_race"));
        at(170, mc -> jeiShow(true, part("underglow_rainbow")));
        at(182, mc -> shot(mc, "bench_10_jei_underglow"));
        at(183, mc -> mc.setScreen(null));
        at(186, mc -> press(mc, mc.options.keyUse, true));
        at(188, mc -> press(mc, mc.options.keyUse, false));
        List<String> styles = List.of("fenders_attack", "tips_dragon", "underglow_neon");
        for (int i = 0; i < styles.size(); i++) {
            String id = styles.get(i);
            at(194 + i * 14, mc -> showPart(mc, id, com.reiko.cars.custom.PartKind.Group.EXTERIOR, com.reiko.cars.custom.Grade.STOCK));
            at(195 + i * 14, mc -> hover(mc, 4.0, 4.0));
            at(206 + i * 14, mc -> shot(mc, "bench_11_" + id));
        }
        List<String> inside = List.of("block_v8", "heads_four_valve", "cam_race");
        for (int i = 0; i < inside.size(); i++) {
            String id = inside.get(i);
            at(238 + i * 14, mc -> showPart(mc, id, com.reiko.cars.custom.PartKind.Group.ENGINE, com.reiko.cars.custom.Grade.STOCK));
            at(250 + i * 14, mc -> shot(mc, "bench_12_" + id));
        }
        List<String> trucks = List.of("tandem_trailer_frame", "axle_air", "side_stock", "tongue_winch", "plow_v", "winch_hydraulic", "tow_boom", "lightbar_beacon");
        for (int i = 0; i < trucks.size(); i++) {
            String id = trucks.get(i);
            com.reiko.cars.custom.PartKind.Group page = i < 4 ? com.reiko.cars.custom.PartKind.Group.TRAILER : com.reiko.cars.custom.PartKind.Group.ADDONS;
            at(280 + i * 14, mc -> showPart(mc, id, page, com.reiko.cars.custom.Grade.STOCK));
            at(292 + i * 14, mc -> shot(mc, "bench_13_" + id));
        }
        at(292 + trucks.size() * 14, mc -> mc.stop());
    }

    private static int partRecipe(Minecraft minecraft, String part) {
        List<net.minecraft.world.item.crafting.RecipeHolder<com.reiko.cars.custom.PartRecipe>> all =
                com.reiko.cars.custom.PartRecipe.sorted(minecraft.level.getRecipeManager());
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id().getPath().endsWith("/" + part)) {
                return i;
            }
        }
        return -1;
    }

    static void showPart(Minecraft minecraft, String part, com.reiko.cars.custom.PartKind.Group page, com.reiko.cars.custom.Grade grade) {
        com.reiko.cars.client.custom.PartsBenchScreen.choose(ReikoCars.id("parts/" + part), page, grade);
        if (minecraft.screen != null) {
            minecraft.screen.resize(minecraft, minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
        }
    }

    // ---- building a custom car by hand, through the player's own keys: ./gradlew runClient -Pshowcase=build ----

    static void hold(Minecraft minecraft, ItemStack stack) {
        minecraft.player.getInventory().selected = 0;
        server(minecraft, player -> {
            player.getInventory().selected = 0;
            player.getInventory().setItem(0, stack);
        });
    }

    private static ItemStack part(String id) {
        return new ItemStack(ModItems.customPart(com.reiko.cars.custom.CustomParts.get(id)));
    }

    /** Looks at the middle of what's in {@code slot} of a car or an engine on its stand (or would be, with {@code part}), from (dx, dy, dz) away. */
    private static void aimAt(Minecraft minecraft, com.reiko.cars.custom.Workpiece on, com.reiko.cars.custom.PartSlot slot, String part, double dx, double dy, double dz) {
        net.minecraft.world.phys.Vec3 at = on.spot().toWorld(on.layout().middle(slot, com.reiko.cars.custom.CustomParts.get(part)));
        aim(minecraft, at.x, at.y, at.z, dx, dy, dz);
    }

    static void press(Minecraft minecraft, net.minecraft.client.KeyMapping key, boolean down) {
        if (down) {
            net.minecraft.client.KeyMapping.click(key.getKey());
        }
        key.setDown(down);
    }

    private static void buildScript() {
        com.reiko.cars.custom.CustomCar[] cars = new com.reiko.cars.custom.CustomCar[4];
        at(20, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            player.getInventory().clearContent();
            player.setGameMode(GameType.SURVIVAL);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            com.reiko.cars.custom.Build cruiser = com.reiko.cars.custom.Examples.of(CarType.CRUISER_FRAME);
            cars[0] = custom(level, CarType.CRUISER_FRAME, stage(CarType.CRUISER_FRAME, 0), 0.0, 0.0, 0.0F);
            cars[1] = custom(level, CarType.CRUISER_FRAME, cruiser.without(com.reiko.cars.custom.PartSlot.DOOR_FL)
                    .without(com.reiko.cars.custom.PartSlot.TIRE_FL).without(com.reiko.cars.custom.PartSlot.RIM_FL), 12.0, 0.0, 0.0F);
            cars[2] = custom(level, CarType.PICKUP_FRAME, com.reiko.cars.custom.Examples.of(CarType.PICKUP_FRAME), 24.0, 0.0, 0.0F);
            cars[3] = custom(level, CarType.BUGGY_FRAME, com.reiko.cars.custom.Examples.of(CarType.BUGGY_FRAME), 40.0, 0.0, 0.0F);
            cars[3].setOwner(player);
        }));
        // An engine for a bare frame.
        at(50, mc -> hold(mc, part("engine_v8")));
        at(52, mc -> aimAt(mc, cars[0], com.reiko.cars.custom.PartSlot.ENGINE, "engine_v8", 1.3, 1.7, 1.5));
        at(65, mc -> shot(mc, "build_01_engine_ghost"));
        at(66, mc -> press(mc, mc.options.keyUse, true));
        at(68, mc -> press(mc, mc.options.keyUse, false));
        at(78, mc -> hold(mc, new ItemStack(ModItems.CAR_WRENCH.get())));
        at(84, mc -> shot(mc, "build_02_engine_loose"));
        at(85, mc -> press(mc, mc.options.keyUse, true));
        at(94, mc -> shot(mc, "build_03_tightening"));
        at(125, mc -> press(mc, mc.options.keyUse, false));
        at(130, mc -> shot(mc, "build_04_engine_tight"));
        // A gearbox, before what it goes on; and a tire with no rim to go on.
        at(131, mc -> hold(mc, part("drive_rear")));
        at(140, mc -> shot(mc, "build_05_too_soon"));
        at(141, mc -> hold(mc, part("door_two_tone")));
        at(142, mc -> aimAt(mc, cars[1], com.reiko.cars.custom.PartSlot.DOOR_FL, "door_two_tone", 2.6, 0.9, 1.0));
        at(155, mc -> shot(mc, "build_06_door_ghost"));
        at(156, mc -> hold(mc, part("tire_whitewall")));
        at(157, mc -> aimAt(mc, cars[1], com.reiko.cars.custom.PartSlot.TIRE_FL, "tire_whitewall", 2.2, 0.8, 0.9));
        at(168, mc -> shot(mc, "build_07_no_rim"));
        at(169, mc -> hold(mc, part("rim_wire")));
        at(178, mc -> shot(mc, "build_08_rim_ghost"));
        // Taking things off: the hood, and what's under it.
        at(179, mc -> hold(mc, new ItemStack(ModItems.CAR_WRENCH.get())));
        at(180, mc -> aimAt(mc, cars[2], com.reiko.cars.custom.PartSlot.HOOD, "hood_cowl", 1.3, 2.4, 0.9));
        at(190, mc -> shot(mc, "build_09_hood_wrench"));
        at(191, mc -> press(mc, mc.options.keyShift, true));
        at(200, mc -> shot(mc, "build_10_hood_loosen"));
        at(201, mc -> press(mc, mc.options.keyUse, true));
        at(216, mc -> press(mc, mc.options.keyUse, false));
        at(222, mc -> shot(mc, "build_11_hood_off"));
        at(223, mc -> press(mc, mc.options.keyShift, false));
        at(224, mc -> hold(mc, new ItemStack(net.minecraft.world.item.Items.YELLOW_DYE, 8)));
        at(225, mc -> aimAt(mc, cars[2], com.reiko.cars.custom.PartSlot.DOOR_FL, "door_plain", 2.6, 0.7, 1.3));
        at(234, mc -> press(mc, mc.options.keyUse, true));
        at(236, mc -> press(mc, mc.options.keyUse, false));
        at(246, mc -> shot(mc, "build_12_painted_door"));
        // And driving, on the nitrous.
        at(247, mc -> {
            hold(mc, ItemStack.EMPTY);
            server(mc, player -> player.startRiding(cars[3], true));
        });
        at(255, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            press(mc, mc.options.keyUp, true);
        });
        at(300, mc -> shot(mc, "build_13_driving"));
        at(301, mc -> press(mc, com.reiko.cars.client.ReikoCarsClient.NITROUS, true));
        at(330, mc -> shot(mc, "build_14_nitrous"));
        at(331, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(340, mc -> shot(mc, "build_15_first_person"));
        at(345, mc -> mc.stop());
    }

    // ---- building engines on stands, through the player's own keys, and every kind of engine: ./gradlew runClient -Pshowcase=engines ----

    static com.reiko.cars.custom.EngineStandBlockEntity stand(ServerLevel level, int x, int z, com.reiko.cars.custom.Fitted engine) {
        BlockPos pos = new BlockPos(x, -60, z);
        level.setBlockAndUpdate(pos, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(com.reiko.cars.custom.EngineStandBlock.FACING, Direction.SOUTH));
        var stand = (com.reiko.cars.custom.EngineStandBlockEntity) level.getBlockEntity(pos);
        if (engine != null) {
            stand.put(com.reiko.cars.custom.CustomPartItem.stack(engine));
        }
        return stand;
    }

    /** The engine block {@code id} with its first {@code count} parts in it, as they come from the factory. */
    static com.reiko.cars.custom.Fitted engineStage(String id, int count) {
        com.reiko.cars.custom.Fitted whole = com.reiko.cars.custom.Engines.stock(com.reiko.cars.custom.CustomParts.get(id), com.reiko.cars.custom.Grade.STOCK);
        com.reiko.cars.custom.Build inside = com.reiko.cars.custom.Build.EMPTY;
        for (com.reiko.cars.custom.PartSlot slot : com.reiko.cars.custom.Engines.slots(whole.part())) {
            if (inside.size() < count) {
                inside = inside.with(slot, whole.inside().get(slot));
            }
        }
        return whole.withInside(inside);
    }

    private static void enginesScript() {
        List<String> blocks = com.reiko.cars.custom.CustomParts.ALL.stream().filter(com.reiko.cars.custom.CustomPart::isBlock).map(com.reiko.cars.custom.CustomPart::id).toList();
        com.reiko.cars.custom.EngineStandBlockEntity[] stands = new com.reiko.cars.custom.EngineStandBlockEntity[8];
        at(20, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            player.getInventory().clearContent();
            player.setGameMode(GameType.SURVIVAL);
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
            stands[0] = stand(level, 0, 0, null);
            stands[1] = stand(level, 6, 0, engineStage("block_v8", 5));
            for (int i = 0; i < 6; i++) { // one going together
                stands[2 + i] = stand(level, i * 2 - 5, 20, i == 5 ? com.reiko.cars.custom.Examples.engines().getFirst() : engineStage("block_v8", new int[] {0, 2, 4, 6, 9, 11}[i]));
            }
            for (int i = 0; i < blocks.size(); i++) { // and one of each
                stand(level, i % 6 * 3 - 8, 40 + i / 6 * 4, engineStage(blocks.get(i), 11));
            }
            stand(level, 0, 60, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("engine_i6")).withRust(com.reiko.cars.custom.Rust.ROTTEN));
        }));
        at(40, mc -> aim(mc, 0.5, -59.3, 0.5, 1.2, 0.9, 1.9));
        at(50, mc -> shot(mc, "engine_01_stand"));
        at(51, mc -> hold(mc, part("block_v8")));
        at(60, mc -> press(mc, mc.options.keyUse, true));
        at(62, mc -> press(mc, mc.options.keyUse, false));
        at(72, mc -> hold(mc, part("crank_forged")));
        at(74, mc -> aimAt(mc, stands[0], com.reiko.cars.custom.PartSlot.CRANKSHAFT, "crank_forged", 1.3, 0.6, 1.5));
        at(88, mc -> shot(mc, "engine_02_crank_ghost"));
        at(89, mc -> press(mc, mc.options.keyUse, true));
        at(91, mc -> press(mc, mc.options.keyUse, false));
        at(100, mc -> hold(mc, new ItemStack(ModItems.CAR_WRENCH.get())));
        at(110, mc -> shot(mc, "engine_03_crank_loose"));
        at(111, mc -> press(mc, mc.options.keyUse, true));
        at(150, mc -> press(mc, mc.options.keyUse, false));
        at(155, mc -> shot(mc, "engine_04_crank_tight"));
        at(156, mc -> hold(mc, part("heads_aluminum")));
        at(165, mc -> shot(mc, "engine_05_too_soon"));
        at(166, mc -> hold(mc, part("heads_ported")));
        at(167, mc -> aimAt(mc, stands[1], com.reiko.cars.custom.PartSlot.HEADS, "heads_ported", 1.1, 1.0, 1.7));
        at(182, mc -> shot(mc, "engine_06_heads_ghost"));
        at(183, mc -> hold(mc, ItemStack.EMPTY));
        at(185, mc -> aim(mc, 6.5, -59.2, 0.9, 1.4, 0.5, 1.5));
        at(190, mc -> press(mc, mc.options.keyUse, true));
        at(192, mc -> press(mc, mc.options.keyUse, false));
        at(197, mc -> shot(mc, "engine_07_turning"));
        at(210, mc -> shot(mc, "engine_08_turned"));
        at(211, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.4, 20.5, 0.0, 1.0, 4.4);
        });
        at(225, mc -> shot(mc, "engine_09_stages"));
        at(226, mc -> aim(mc, 0.5, -59.0, 42.0, 1.0, 4.0, 9.0));
        at(240, mc -> shot(mc, "engine_10_all"));
        int t = 241;
        for (int i = 0; i < blocks.size(); i++) {
            int x = i % 6 * 3 - 8;
            int z = 40 + i / 6 * 4;
            String name = blocks.get(i);
            at(t, mc -> aim(mc, x + 0.5, -59.1, z + 0.9, 1.4, 0.9, 1.5));
            at(t + 9, mc -> shot(mc, "engine_11_" + name));
            t += 10;
        }
        at(t, mc -> { // one off a wreck, to brush up
            mc.options.hideGui = false;
            hold(mc, new ItemStack(ModItems.WIRE_BRUSH.get()));
            aimAt(mc, (com.reiko.cars.custom.EngineStandBlockEntity) mc.level.getBlockEntity(new BlockPos(0, -60, 60)), com.reiko.cars.custom.PartSlot.COVERS, "covers_stamped", 1.2, 0.8, 1.5);
        });
        at(t + 9, mc -> shot(mc, "engine_12_rusty"));
        t += 10;
        at(t, mc -> mc.stop());
    }

    // ---- a car measured and tuned on the dyno: ./gradlew runClient -Pshowcase=dyno ----

    private static void dynoScript() {
        BlockPos console = new BlockPos(3, -60, 3);
        com.reiko.cars.custom.CustomCar[] cars = new com.reiko.cars.custom.CustomCar[1];
        at(20, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            player.getInventory().clearContent();
            for (int x = -2; x <= 1; x++) {
                level.setBlockAndUpdate(new BlockPos(x, -60, 0), ModBlocks.DYNO_ROLLERS.get().defaultBlockState());
            }
            BlockState state = ModBlocks.DYNO.get().defaultBlockState().setValue(com.reiko.cars.dyno.DynoBlock.FACING, Direction.SOUTH);
            level.setBlock(console, state, 3);
            ModBlocks.DYNO.get().setPlacedBy(level, console, state, player, new ItemStack(ModBlocks.DYNO.get()));
            com.reiko.cars.custom.Build build = com.reiko.cars.custom.Examples.of(CarType.CRUISER_FRAME)
                    .with(com.reiko.cars.custom.PartSlot.ENGINE, com.reiko.cars.custom.Examples.engines().getFirst())
                    .with(com.reiko.cars.custom.PartSlot.BOOST, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("turbo_single")))
                    .with(com.reiko.cars.custom.PartSlot.TRANSMISSION, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("transmission_sequential")))
                    .with(com.reiko.cars.custom.PartSlot.FUEL_PUMP, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("pump_high_flow")))
                    .with(com.reiko.cars.custom.PartSlot.FRONT_SUSPENSION, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("suspension_coilover")))
                    .with(com.reiko.cars.custom.PartSlot.REAR_SUSPENSION, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("suspension_coilover")));
            cars[0] = custom(level, CarType.CRUISER_FRAME, build, 0.2, 0.4 - CarType.CRUISER_FRAME.length * 0.3, 180.0F);
            cars[0].setOwner(player);
        }));
        at(40, mc -> aim(mc, 0.5, -59.2, 0.5, 5.0, 2.4, 5.6));
        at(55, mc -> shot(mc, "dyno_01_setup"));
        at(56, mc -> aim(mc, 3.5, -58.6, 3.8, 0.3, 0.3, 1.7));
        at(65, mc -> shot(mc, "dyno_02_console"));
        at(66, mc -> press(mc, mc.options.keyUse, true));
        at(68, mc -> press(mc, mc.options.keyUse, false));
        at(80, mc -> shot(mc, "dyno_03_screen"));
        java.util.function.BiConsumer<Integer, Integer> act = (action, value) ->
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.DynoActionPayload(action, value));
        at(81, mc -> act.accept(com.reiko.cars.network.DynoActionPayload.RUN, 0));
        at(170, mc -> shot(mc, "dyno_04_running"));
        at(290, mc -> hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 40.0, mc.getWindow().getGuiScaledHeight() / 2.0 - 30.0));
        at(300, mc -> shot(mc, "dyno_05_done"));
        at(301, mc -> {
            act.accept(com.reiko.cars.custom.Dial.BOOST.ordinal(), 3);
            act.accept(com.reiko.cars.custom.Dial.TIMING.ordinal(), 2);
            act.accept(com.reiko.cars.custom.Dial.GEARING.ordinal(), 2);
        });
        at(304, mc -> act.accept(com.reiko.cars.network.DynoActionPayload.RUN, 0));
        at(306, mc -> {
            mc.player.closeContainer();
            aim(mc, -0.8, -59.5, 0.4, -3.4, 0.7, 1.4);
        });
        at(410, mc -> shot(mc, "dyno_06_wheels"));
        at(420, mc -> aim(mc, 3.5, -58.6, 3.8, 0.3, 0.3, 1.7));
        at(440, mc -> shot(mc, "dyno_07_in_world"));
        at(520, mc -> press(mc, mc.options.keyUse, true));
        at(522, mc -> press(mc, mc.options.keyUse, false));
        at(530, mc -> hover(mc, 4.0, 4.0));
        at(540, mc -> shot(mc, "dyno_08_compare"));
        at(541, mc -> server(mc, player -> { // the same car on air, let all the way down, and pumped all the way up
            ServerLevel level = player.serverLevel();
            for (int i = -1; i <= 1; i++) {
                com.reiko.cars.custom.Build build = cars[0].build();
                for (com.reiko.cars.custom.PartSlot slot : List.of(com.reiko.cars.custom.PartSlot.FRONT_SUSPENSION, com.reiko.cars.custom.PartSlot.REAR_SUSPENSION)) {
                    build = build.with(slot, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("suspension_air")).withSetting(i * 5));
                }
                custom(level, CarType.CRUISER_FRAME, build, 0.5, 30.5 + i * 5.4, 0.0F);
            }
        }));
        at(542, mc -> {
            mc.player.closeContainer();
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.5, 30.5, 7.6, 0.6, 0.0);
        });
        at(565, mc -> shot(mc, "dyno_09_heights"));
        at(570, mc -> mc.stop());
    }

    // ---- the car lift, the engine hoist and ready-made cars with other engines in them: ./gradlew runClient -Pshowcase=workshop[:lift,hoist,...] ----

    /** A workshop's floor and back wall, its middle at (x, z). */
    private static void shop(ServerLevel level, int x, int z) {
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -5; dz <= 8; dz++) {
                level.setBlock(new BlockPos(x + dx, -61, z + dz), ((dx + dz) % 2 == 0 ? net.minecraft.world.level.block.Blocks.LIGHT_GRAY_CONCRETE : net.minecraft.world.level.block.Blocks.SMOOTH_STONE).defaultBlockState(), 2);
            }
            for (int y = 0; y < 5; y++) {
                level.setBlock(new BlockPos(x + dx, -60 + y, z - 6), (y == 1 ? net.minecraft.world.level.block.Blocks.RED_CONCRETE : net.minecraft.world.level.block.Blocks.WHITE_CONCRETE).defaultBlockState(), 2);
            }
        }
    }

    static com.reiko.cars.lift.CarLiftBlockEntity lift(ServerLevel level, int x, int z) {
        BlockPos pos = new BlockPos(x - 2, -60, z);
        ModBlocks.CAR_LIFT.get().putUp(level, pos, Direction.EAST);
        return (com.reiko.cars.lift.CarLiftBlockEntity) level.getBlockEntity(pos);
    }

    static com.reiko.cars.hoist.EngineHoist hoist(ServerLevel level, double x, double z, float yaw) {
        com.reiko.cars.hoist.EngineHoist hoist = com.reiko.cars.registry.ModEntities.ENGINE_HOIST.get().create(level);
        hoist.moveTo(x, -60.0, z, yaw, 0.0F);
        level.addFreshEntity(hoist);
        return hoist;
    }

    private static CarEntity parked(ServerLevel level, CarType type, double x, double z, float yaw) {
        CarEntity car = com.reiko.cars.registry.ModEntities.car(type).create(level);
        car.moveTo(x, -60.0, z, yaw, 0.0F);
        car.setFuel(car.tankCapacity());
        level.addFreshEntity(car);
        return car;
    }

    private static void workshopScript(List<String> only) {
        at(10, mc -> server(mc, player -> {
            player.serverLevel().setDayTime(5000);
            player.getInventory().clearContent();
        }));
        at(12, mc -> mc.options.hideGui = true);
        int time = 20;
        for (String what : only) {
            time = switch (what) {
                case "lift" -> liftScene(time);
                case "hoist" -> hoistScene(time);
                case "hoods" -> hoodsScene(time);
                case "restomod" -> restomodScene(time);
                case "hands" -> handsScene(time);
                case "drive" -> restomodDrive(time);
                default -> time;
            };
        }
        at(time + 5, mc -> mc.stop());
    }

    private static int liftScene(int t) {
        var lifts = new com.reiko.cars.lift.CarLiftBlockEntity[4];
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int i = 0; i < 4; i++) {
                shop(level, i * 40, 0);
                lifts[i] = lift(level, i * 40, 0);
            }
            parked(level, CarType.SEDAN, 0.6, 0.3, 172.0F);
            custom(level, CarType.PICKUP_FRAME, com.reiko.cars.custom.Examples.of(CarType.PICKUP_FRAME), 40.5, 0.5, 180.0F);
            parked(level, CarType.HEAVY_PICKUP, 80.5, 0.5, 180.0F);
            parked(level, CarType.SPORTS_CAR, 120.5, 0.5, 0.0F);
        }));
        at(t + 10, mc -> aim(mc, 0.5, -58.9, 0.5, 4.2, 1.6, 5.6));
        at(t + 30, mc -> shot(mc, "lift_01_down"));
        at(t + 31, mc -> server(mc, player -> {
            for (var lift : lifts) {
                lift.press(player);
            }
        }));
        at(t + 38, mc -> shot(mc, "lift_02_arms"));
        at(t + 60, mc -> shot(mc, "lift_03_going_up"));
        at(t + 130, mc -> shot(mc, "lift_04_up"));
        at(t + 131, mc -> aim(mc, 0.5, -58.0, 0.8, 1.6, -1.2, 2.6));
        at(t + 145, mc -> shot(mc, "lift_05_under"));
        at(t + 146, mc -> aim(mc, 40.5, -58.0, 0.5, 5.0, 0.6, 5.6));
        at(t + 160, mc -> shot(mc, "lift_06_pickup_frame"));
        at(t + 161, mc -> aim(mc, 40.5, -58.0, 0.5, -1.2, -1.4, 2.8));
        at(t + 175, mc -> shot(mc, "lift_07_pickup_under"));
        at(t + 176, mc -> aim(mc, 80.5, -58.0, 0.5, 4.4, 0.0, 5.0));
        at(t + 190, mc -> shot(mc, "lift_08_heavy"));
        at(t + 191, mc -> aim(mc, 120.5, -58.4, 0.5, 4.0, 0.2, 4.6));
        at(t + 205, mc -> shot(mc, "lift_09_sports"));
        return t + 206;
    }

    private static int hoistScene(int t) {
        var cars = new com.reiko.cars.custom.CustomCar[2];
        var hoists = new com.reiko.cars.hoist.EngineHoist[3];
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            shop(level, 0, 60);
            com.reiko.cars.custom.Build build = com.reiko.cars.custom.Examples.of(CarType.CRUISER_FRAME);
            for (com.reiko.cars.custom.PartSlot slot : List.of(com.reiko.cars.custom.PartSlot.HOOD, com.reiko.cars.custom.PartSlot.EXHAUST_TIPS, com.reiko.cars.custom.PartSlot.EXHAUST,
                    com.reiko.cars.custom.PartSlot.DIFFERENTIAL, com.reiko.cars.custom.PartSlot.DRIVETRAIN)) {
                build = build.without(slot);
            }
            cars[0] = custom(level, CarType.CRUISER_FRAME, build, 0.5, 59.0, 0.0F);
            hoists[0] = hoist(level, 0.5, 62.4, 180.0F);
            hoists[1] = hoist(level, 5.5, 62.0, 150.0F);
        }));
        at(t + 10, mc -> aim(mc, 0.6, -59.0, 61.4, 2.9, 1.0, 2.6));
        at(t + 25, mc -> shot(mc, "hoist_01_ready"));
        at(t + 26, mc -> server(mc, player -> hoists[0].work(player)));
        at(t + 60, mc -> shot(mc, "hoist_02_down"));
        at(t + 130, mc -> shot(mc, "hoist_03_out"));
        at(t + 131, mc -> look(mc, 0.5, -60.0, 64.0, 180.0F, 12.0F));
        at(t + 133, mc -> server(mc, player -> {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            hoists[0].hold(player);
        }));
        at(t + 150, mc -> shot(mc, "hoist_04_in_hand"));
        at(t + 151, mc -> press(mc, mc.options.keyDown, true));
        at(t + 170, mc -> press(mc, mc.options.keyDown, false));
        at(t + 171, mc -> shot(mc, "hoist_05_rolling"));
        at(t + 172, mc -> aim(mc, 5.5, -59.2, 61.8, 1.6, 0.7, 2.2));
        at(t + 185, mc -> shot(mc, "hoist_06_empty"));
        return t + 186;
    }

    private static final CarType[] READY_MADE = java.util.Arrays.stream(CarType.values()).filter(type -> com.reiko.cars.custom.FrameKind.restomod(type) != null).toArray(CarType[]::new);

    /** Every ready-made car with its hood up. */
    private static int hoodsScene(int t) {
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int i = 0; i < READY_MADE.length; i++) {
                if (i % 3 == 0) {
                    shop(level, i * 5 + 5, 120);
                }
                CarEntity car = parked(level, READY_MADE[i], i * 5 + 0.5, 120.5, 0.0F);
                car.setLivery(new com.reiko.cars.tuning.Livery(0, i % 2 == 0 ? 0 : 1 + net.minecraft.world.item.DyeColor.WHITE.getId()));
                car.restomod().setHoodUp(true);
            }
        }));
        int step = t + 5;
        for (int i = 0; i < READY_MADE.length; i += 2) {
            int from = i;
            double x = Math.min(i + 0.5, READY_MADE.length - 1) * 5 + 0.5;
            at(step, mc -> aim(mc, x, -59.3, 121.6, 0.3, 1.9, 3.3));
            at(step + 14, mc -> shot(mc, "hoods_" + String.format("%02d", from / 2 + 1)));
            step += 15;
        }
        return step;
    }

    /** {@code type}'s own parts, with others in place of some: each of {@code swaps} is a slot, a set of four wheels' ("rims", "tires"), or "springs", then what goes there. */
    private static com.reiko.cars.custom.Build swapped(CarType type, String... swaps) {
        com.reiko.cars.custom.Build build = com.reiko.cars.custom.FrameKind.restomod(type).stock;
        for (int i = 0; i < swaps.length; i += 2) {
            List<com.reiko.cars.custom.PartSlot> slots = switch (swaps[i]) {
                case "rims" -> com.reiko.cars.custom.PartSlot.RIMS;
                case "tires" -> com.reiko.cars.custom.PartSlot.TIRES;
                case "springs" -> List.of(com.reiko.cars.custom.PartSlot.FRONT_SUSPENSION, com.reiko.cars.custom.PartSlot.REAR_SUSPENSION);
                default -> List.of(com.reiko.cars.custom.PartSlot.valueOf(swaps[i].toUpperCase(java.util.Locale.ROOT)));
            };
            for (com.reiko.cars.custom.PartSlot slot : slots) {
                build = swaps[i + 1].isEmpty() ? build.without(slot) : build.with(slot, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get(swaps[i + 1])));
            }
        }
        return build;
    }

    private static CarEntity swappedCar(ServerLevel level, CarType type, double x, double z, float yaw, boolean hoodUp, String... swaps) {
        CarEntity car = parked(level, type, x, z, yaw);
        car.restomod().setBuild(swapped(type, swaps));
        car.setFuel(car.tankCapacity());
        car.restomod().setHoodUp(hoodUp);
        return car;
    }

    /** Ready-made cars with other parts in them, and one in the middle of it. */
    private static int restomodScene(int t) {
        var lifts = new com.reiko.cars.lift.CarLiftBlockEntity[1];
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            for (int i = 0; i < 3; i++) {
                shop(level, i * 15, 180);
            }
            swappedCar(level, CarType.SEDAN, -4.0, 180.5, 0.0F, true, "engine", "engine_v8", "intake", "intake_stock", "boost", "supercharger_roots", "rims", "rim_deep_dish", "tires", "tire_sport", "springs", "suspension_lowered")
                    .setLivery(new com.reiko.cars.tuning.Livery(7, 1 + net.minecraft.world.item.DyeColor.WHITE.getId()));
            swappedCar(level, CarType.MINIVAN, 0.5, 180.5, 0.0F, false, "engine", "engine_v8", "rims", "rim_beadlock", "tires", "tire_mud", "springs", "suspension_lift");
            swappedCar(level, CarType.MUSCLE_CAR, 5.0, 180.5, 0.0F, false, "engine", "engine_big_v8", "intake", "intake_stock", "boost", "supercharger_roots", "rims", "rim_mesh", "tires", "tire_slick", "front_suspension", "suspension_lowered");
            swappedCar(level, CarType.OFF_ROADER, 11.0, 180.5, 0.0F, true, "engine", "engine_electric_dual", "intake", "", "ignition", "", "alternator", "", "rims", "rim_steel", "tires", "tire_winter");
            swappedCar(level, CarType.HATCHBACK, 15.5, 180.5, 0.0F, true, "engine", "", "intake", "", "ignition", "", "alternator", "", "rims", "", "tires", "", "front_suspension", "");
            swappedCar(level, CarType.HEAVY_PICKUP, 20.0, 180.5, 0.0F, false, "rims", "rim_forged", "tires", "tire_all_terrain", "front_suspension", "suspension_stock", "rear_suspension", "suspension_stock");
            lifts[0] = lift(level, 30, 180);
            swappedCar(level, CarType.CONVERTIBLE, 30.5, 180.5, 0.0F, false, "rims", "rim_wire", "tires", "tire_whitewall", "springs", "suspension_coilover", "rim_fl", "", "tire_fl", "");
        }));
        at(t + 5, mc -> aim(mc, 0.5, -59.3, 181.5, 0.0, 1.6, 7.0));
        at(t + 25, mc -> shot(mc, "restomod_01"));
        at(t + 26, mc -> aim(mc, -4.0, -59.2, 181.6, 0.7, 1.7, 2.1));
        at(t + 40, mc -> shot(mc, "restomod_02_v8_sedan"));
        at(t + 41, mc -> aim(mc, 0.7, -59.0, 180.7, 2.3, 0.3, 3.4));
        at(t + 55, mc -> shot(mc, "restomod_03_minivan"));
        at(t + 56, mc -> aim(mc, 5.0, -59.3, 181.2, 1.7, 0.9, 2.9));
        at(t + 70, mc -> shot(mc, "restomod_04_muscle"));
        at(t + 71, mc -> aim(mc, 15.5, -59.3, 181.5, 0.0, 1.6, 7.0));
        at(t + 85, mc -> shot(mc, "restomod_05"));
        at(t + 86, mc -> aim(mc, 15.5, -59.4, 181.2, 1.9, 1.2, 2.6));
        at(t + 100, mc -> shot(mc, "restomod_06_bare"));
        at(t + 101, mc -> server(mc, player -> lifts[0].press(player)));
        at(t + 102, mc -> aim(mc, 30.8, -57.6, 180.9, 1.4, -1.4, 2.4));
        at(t + 200, mc -> shot(mc, "restomod_07_lift"));
        return t + 201;
    }

    /** A minivan on mud tires with a V8 in it, out for a drive: from behind, and from the wheel. */
    private static int restomodDrive(int start) {
        at(start, mc -> aim(mc, 0.5, -59.0, 300.5, 2.0, 1.0, 5.0));
        int t = start + 10;
        at(t, mc -> server(mc, player -> {
            CarEntity car = swappedCar(player.serverLevel(), CarType.MINIVAN, 0.5, 300.5, 0.0F, true, "engine", "engine_v8", "intake", "intake_stacks", "boost", "supercharger_roots",
                    "rims", "rim_beadlock", "tires", "tire_mud", "springs", "suspension_lift");
            car.setOwner(player);
            player.getInventory().add(com.reiko.cars.key.CarKeys.keyFor(car));
            player.startRiding(car, true);
        }));
        at(t + 10, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(t + 25, mc -> shot(mc, "drive_01_hood_up"));
        at(t + 26, mc -> press(mc, mc.options.keyUp, true));
        at(t + 60, mc -> press(mc, mc.options.keyLeft, true));
        at(t + 70, mc -> shot(mc, "drive_02_turning"));
        at(t + 71, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(t + 80, mc -> shot(mc, "drive_03_from_the_wheel"));
        at(t + 81, mc -> {
            press(mc, mc.options.keyUp, false);
            press(mc, mc.options.keyLeft, false);
            server(mc, player -> player.stopRiding());
        });
        return t + 90;
    }

    /** Working on ready-made cars by hand: what's looked at, and what the panel beside it says. */
    private static int handsScene(int start) {
        at(start, mc -> aim(mc, 0.6, -58.97, 240.9, 0.8, 0.59, 2.2)); // (there first, or what's put there is unloaded again)
        int t = start + 10;
        var lifts = new com.reiko.cars.lift.CarLiftBlockEntity[1];
        var cars = new CarEntity[4];
        var hoists = new com.reiko.cars.hoist.EngineHoist[1];
        java.util.function.BiConsumer<Minecraft, String> hold = (mc, item) -> server(mc, player -> player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                item.isEmpty() ? new ItemStack(ModItems.CAR_WRENCH.get()) : com.reiko.cars.custom.CustomPartItem.stack(com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get(item)))));
        at(t, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            shop(level, 0, 240);
            shop(level, 15, 240);
            shop(level, 30, 240);
            player.setGameMode(GameType.SURVIVAL);
            cars[0] = parked(level, CarType.PICKUP_TRUCK, 0.5, 239.5, 0.0F);
            cars[1] = swappedCar(level, CarType.PICKUP_TRUCK, 7.5, 239.5, 0.0F, true, "engine", "", "intake", "", "ignition", "", "alternator", "");
            hoists[0] = hoist(level, 7.5, 243.0, 180.0F);
            hoists[0].setLoad(com.reiko.cars.hoist.EngineSwap.of(com.reiko.cars.custom.CustomPartItem.stack(com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("engine_v8")))));
            lifts[0] = lift(level, 15, 240);
            cars[2] = swappedCar(level, CarType.SPORTS_CAR, 15.5, 240.5, 0.0F, false, "rim_fl", "rim_deep_dish", "tire_fl", "");
            cars[3] = swappedCar(level, CarType.SEDAN, 27.5, 240.5, 0.0F, false, "engine", "engine_v8", "intake", "intake_stacks", "boost", "supercharger_roots", "rims", "rim_mesh", "tires", "tire_slick");
        }));
        at(t + 2, mc -> {
            mc.options.hideGui = false;
            hold.accept(mc, "");
        });
        at(t + 4, mc -> aim(mc, 0.6, -58.97, 240.9, 0.8, 0.59, 2.2));
        at(t + 24, mc -> shot(mc, "hands_01_hood"));
        at(t + 25, mc -> server(mc, player -> {
            cars[0].restomod().setHoodUp(true);
        }));
        at(t + 45, mc -> shot(mc, "hands_02_engine"));
        at(t + 46, mc -> aim(mc, 7.6, -59.0, 241.0, 2.4, 0.62, 2.6));
        at(t + 60, mc -> shot(mc, "hands_03_hoist"));
        at(t + 61, mc -> server(mc, player -> {
            hoists[0].work(player);
        }));
        at(t + 100, mc -> shot(mc, "hands_04_hoist_down"));
        at(t + 101, mc -> server(mc, player -> lifts[0].press(player)));
        at(t + 190, mc -> {
            hold.accept(mc, "tire_slick");
            aim(mc, 16.2, -57.6, 241.4, 2.2, -0.78, 1.2);
        });
        at(t + 205, mc -> shot(mc, "hands_05_tire"));
        at(t + 206, mc -> hold.accept(mc, ""));
        at(t + 220, mc -> shot(mc, "hands_06_wheel"));
        at(t + 221, mc -> {
            mc.options.hideGui = true;
            aim(mc, 27.5, -59.3, 241.8, 1.6, 1.0, 2.6);
        });
        at(t + 235, mc -> shot(mc, "hands_07_stacks"));
        at(t + 236, mc -> server(mc, player -> player.setGameMode(GameType.CREATIVE)));
        return t + 237;
    }

    // ---- air suspension and hydraulics, from outside and at the wheel: ./gradlew runClient -Pshowcase=suspension ----

    private static com.reiko.cars.custom.Build on(CarType type, String suspension) {
        return com.reiko.cars.custom.Examples.of(type)
                .with(com.reiko.cars.custom.PartSlot.FRONT_SUSPENSION, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get(suspension)))
                .with(com.reiko.cars.custom.PartSlot.REAR_SUSPENSION, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get(suspension)));
    }

    private static void suspensionScript() {
        List<com.reiko.cars.custom.CustomCar> cars = new ArrayList<>();
        CarType[] types = {CarType.CRUISER_FRAME, CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.COMPACT_FRAME, CarType.LIMO_FRAME};
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                player.getInventory().clearContent();
                for (int x = -14; x <= 14; x++) {
                    for (int z = -6; z <= 6; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                for (int i = 0; i < types.length; i++) {
                    cars.add(custom(level, types[i], on(types[i], i == 2 ? "suspension_air" : "suspension_hydraulic"), -9.5 + i * 4.75, 0.5, 180.0F));
                }
            });
        });
        // Level, then: down on the ground, all the way up, air let out, nose up, and up on three wheels.
        at(40, mc -> aim(mc, 0.0, -59.2, 0.5, -5.0, 3.0, -11.0));
        at(60, mc -> shot(mc, "suspension_01_level"));
        at(61, mc -> server(mc, player -> {
            cars.get(0).stance().drop();
            cars.get(1).stance().raise(10.0F);
            cars.get(2).stance().drop();
            cars.get(3).stance().lean(10.0F, 0.0F);
            cars.get(4).stance().lean(10.0F, 10.0F);
            cars.forEach(car -> car.setStance(player, car.stance().pack(), 0));
        }));
        at(140, mc -> shot(mc, "suspension_02_set"));
        for (int i = 0; i < types.length; i++) {
            int n = i;
            at(141 + i * 12, mc -> aim(mc, -9.5 + n * 4.75, -59.4, 0.0, -2.1, 0.5, -4.4));
            at(152 + i * 12, mc -> shot(mc, "suspension_03_" + types[n].id()));
        }
        // Closer, at what's between the wheel and the body.
        at(202, mc -> server(mc, player -> {
            com.reiko.cars.custom.Build bare = cars.get(1).build();
            for (var slot : List.of(com.reiko.cars.custom.PartSlot.FENDERS, com.reiko.cars.custom.PartSlot.HOOD, com.reiko.cars.custom.PartSlot.FRONT_END, com.reiko.cars.custom.PartSlot.GRILLE,
                    com.reiko.cars.custom.PartSlot.HEADLIGHTS, com.reiko.cars.custom.PartSlot.FRONT_BUMPER)) {
                bare = bare.without(slot);
            }
            cars.get(1).setBuild(bare);
        }));
        at(203, mc -> aim(mc, -4.0, -59.45, -0.6, 0.15, 0.1, -1.5));
        at(222, mc -> shot(mc, "suspension_04_rams"));
        at(223, mc -> {
            if (MODE.endsWith(":rams")) {
                mc.stop();
            }
        });
        // One hop, a frame every other tick.
        at(224, mc -> {
            aim(mc, -7.6, -59.2, 0.5, -3.2, 0.7, -6.2);
            server(mc, player -> cars.forEach(car -> {
                car.stance().level();
                car.setStance(player, car.stance().pack(), 0);
            }));
        });
        at(260, mc -> server(mc, player -> {
            int[] ways = {com.reiko.cars.custom.Stance.ALL, com.reiko.cars.custom.Stance.ALL, 0, com.reiko.cars.custom.Stance.FRONT, com.reiko.cars.custom.Stance.LEFT};
            for (int i = 0; i < ways.length; i++) {
                if (ways[i] != 0) {
                    cars.get(i).setStance(player, cars.get(i).stance().pack(), ways[i] | Math.round((i == 0 ? com.reiko.cars.custom.Stance.HARDEST : com.reiko.cars.custom.Stance.HOP) * 16.0F) << 8);
                }
            }
        }));
        for (int i = 0; i < 10; i++) {
            int n = i;
            at(261 + i * 2, mc -> shot(mc, "suspension_05_hop_" + n));
        }
        // At the wheel.
        at(300, mc -> server(mc, player -> player.startRiding(cars.get(0), true)));
        at(306, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            turnHead(mc, 200.0F, 14.0F);
        });
        at(316, mc -> shot(mc, "suspension_06_hints"));
        at(317, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.SUSPENSION, true));
        at(318, mc -> press(mc, mc.options.keyLeft, true));
        at(319, mc -> press(mc, mc.options.keyDown, true));
        at(340, mc -> shot(mc, "suspension_07_switches"));
        at(341, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            turnHead(mc, 180.0F, 4.0F);
        });
        at(346, mc -> shot(mc, "suspension_08_leaning"));
        at(347, mc -> {
            press(mc, mc.options.keyLeft, false);
            press(mc, mc.options.keyDown, false);
        });
        at(349, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.BOUNCE, true));
        at(350, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.BOUNCE, false));
        at(351, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.SUSPENSION, false));
        at(375, mc -> shot(mc, "suspension_09_level_again"));
        // Bouncing, each one timed as it comes down.
        for (int tick = 376; tick < 470; tick++) {
            at(tick, mc -> {
                com.reiko.cars.custom.CustomCar car = com.reiko.cars.client.custom.DriverControls.driving(mc);
                if (car != null && car.canHop()) {
                    press(mc, com.reiko.cars.client.custom.DriverControls.BOUNCE, true);
                    com.reiko.cars.client.custom.DriverControls.BOUNCE.setDown(false);
                }
                ReikoCars.LOGGER.info("Bounce {}: up {} {} wheel {}", mc.level.getGameTime() % 1000, String.format("%.1f", car.stance().body(1.0F) == null ? 0.0 : car.stance().move(0, 0, 0, 1.0F).y),
                        car.stance().isFlying(), String.format("%.1f", car.stance().wheelUp(0, 1.0F)));
            });
        }
        // Over on three wheels, and off down the road like that.
        at(474, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            press(mc, com.reiko.cars.client.custom.DriverControls.SUSPENSION, true);
            press(mc, mc.options.keyLeft, true);
            press(mc, mc.options.keyDown, true);
        });
        at(500, mc -> {
            press(mc, com.reiko.cars.client.custom.DriverControls.SUSPENSION, false);
            press(mc, mc.options.keyLeft, false);
            press(mc, mc.options.keyDown, false);
            press(mc, mc.options.keyUp, true);
        });
        at(501, mc -> {
            turnHead(mc, 32.0F, 1.0F);
            mc.options.hideGui = true;
        });
        at(512, mc -> shot(mc, "suspension_10_three_wheels"));
        at(513, mc -> mc.stop());
    }

    // ---- drifting: ./gradlew runClient -Pshowcase=drift[:drive,hold,side,grass,doughnuts,custom,bike,types,rain,snow,seat,crash] ----

    private static CarEntity drifter;

    /** Holds down just these keys: w, s, a, d and _ for the handbrake. */
    private static void keys(Minecraft mc, String keys) {
        mc.options.keyUp.setDown(keys.contains("w"));
        mc.options.keyDown.setDown(keys.contains("s"));
        mc.options.keyLeft.setDown(keys.contains("a"));
        mc.options.keyRight.setDown(keys.contains("d"));
        mc.options.keyJump.setDown(keys.contains("_"));
    }

    /** Puts the player at the wheel of a fresh {@code type} at (x, z). */
    private static void drifter(Minecraft mc, CarType type, double x, double z, float yaw) {
        keys(mc, "");
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        server(mc, player -> {
            player.stopRiding();
            if (drifter != null) {
                drifter.discard();
            }
            if (type.isCustom()) {
                drifter = custom(player.serverLevel(), type, com.reiko.cars.custom.Examples.of(type), x, z, yaw);
            } else {
                CarEntity car = ModEntities.car(type).create(player.serverLevel());
                car.moveTo(x, -60.0, z, yaw, 0.0F);
                car.setFuel(type.tankCapacity());
                player.serverLevel().addFreshEntity(car);
                drifter = car;
            }
            player.startRiding(drifter, true);
        });
    }

    /** How it's going, in the log. */
    private static void note(Minecraft mc, String what) {
        if (mc.player.getVehicle() instanceof CarEntity car) {
            com.reiko.cars.drift.DriftScore.Shown shown = com.reiko.cars.drift.DriftScore.unpack(car.drift());
            ReikoCars.LOGGER.info("Drift {} {} at {}: {} deg at {} over the ground, {} {} x{} ({} marks, tires {})", tick, what, car.blockPosition().toShortString(), Math.round(car.slipAngle()),
                    String.format("%.2f", car.groundSpeed()), shown.state(), shown.points(), shown.multiplier(), com.reiko.cars.client.drift.SkidMarks.count(), car.tires());
        }
    }

    /** A drive: each step is the keys held and for how many ticks; {@code shots} are ticks into it to take pictures at. */
    private static int driven(int t, String name, String steps, int... shots) {
        int at = t;
        for (String step : steps.split(" ")) {
            String[] split = step.split(":");
            at(at, mc -> keys(mc, split[0]));
            at += Integer.parseInt(split[1]);
        }
        for (int i = t; i < at; i += 5) {
            at(i, mc -> note(mc, name));
        }
        for (int shot : shots) {
            at(t + shot, mc -> {
                note(mc, name + " (picture)");
                shot(mc, "drift_" + name + "_" + shot);
            });
        }
        return at;
    }

    private static void driftScript(List<String> which) {
        at(20, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(4000);
                player.getInventory().clearContent();
                // A big paved lot, with grass to the west of it.
                BlockState asphalt = ModBlocks.ASPHALT.get().defaultBlockState();
                for (int x = -45; x <= 75; x++) {
                    for (int z = -60; z <= 90; z++) {
                        level.setBlock(new BlockPos(x, -61, z), asphalt, 2);
                    }
                }
            });
        });
        int t = 90;
        if (which.contains("drive")) {
            at(t, mc -> drifter(mc, CarType.SPORTS_CAR, 0.5, -45.0, 0.0F));
            at(t + 8, mc -> turnHead(mc, 0.0F, 14.0F));
            // Up to speed, round to the left, over to the right, and straight again.
            t = driven(t + 10, "drive", "w:50 a_:8 aw:26 w:6 dw:46 w:30 :50", 57, 72, 80, 105, 125, 160, 190) + 10;
        }
        if (which.contains("hold")) {
            // Round and round, from above.
            at(t, mc -> drifter(mc, CarType.MUSCLE_CAR, 0.5, -10.0, 0.0F));
            at(t + 8, mc -> turnHead(mc, 0.0F, 42.0F));
            t = driven(t + 10, "hold", "w:42 a_:8 aw:110 a_:30 :20", 60, 100, 150, 185) + 10;
        }
        if (which.contains("side")) {
            // Held in a long one, seen from in front and from beside it.
            at(t, mc -> drifter(mc, CarType.MUSCLE_CAR, 0.5, -10.0, 0.0F));
            at(t + 8, mc -> turnHead(mc, 0.0F, 10.0F));
            at(t + 90, mc -> turnHead(mc, mc.player.getYRot() - 80.0F, 10.0F));
            at(t + 112, mc -> turnHead(mc, mc.player.getYRot() - 30.0F, 6.0F));
            at(t + 132, mc -> turnHead(mc, mc.player.getYRot() + 190.0F, 16.0F));
            t = driven(t + 10, "side", "w:42 a_:8 aw:110 :20", 95, 110, 140) + 10;
        }
        if (which.contains("grass")) {
            at(t, mc -> drifter(mc, CarType.OFF_ROADER, -95.0, -45.0, 0.0F));
            at(t + 8, mc -> turnHead(mc, 0.0F, 18.0F));
            t = driven(t + 10, "grass", "w:60 a_:8 aw:40 :10", 90) + 10;
        }
        if (which.contains("doughnuts")) {
            at(t, mc -> drifter(mc, CarType.CONVERTIBLE, 20.5, 30.0, 0.0F));
            at(t + 8, mc -> turnHead(mc, 30.0F, 24.0F));
            t = driven(t + 10, "doughnuts", "w_:40 wa_:170 :20", 35, 90, 200) + 10;
        }
        if (which.contains("custom")) {
            at(t, mc -> drifter(mc, CarType.SPORT_FRAME, 0.5, -45.0, 0.0F));
            at(t + 8, mc -> turnHead(mc, 0.0F, 14.0F));
            t = driven(t + 10, "custom", "w:50 a_:8 aw:40 dw:40 :10", 90, 120) + 10;
        }
        if (which.contains("bike")) {
            at(t, mc -> drifter(mc, CarType.SPORT_BIKE, 0.5, -45.0, 0.0F));
            at(t + 8, mc -> turnHead(mc, 0.0F, 14.0F));
            t = driven(t + 10, "bike", "w:36 a_:8 aw:40 :10", 60, 80) + 10;
        }
        if (which.contains("types")) {
            // All sorts, for the numbers in the log.
            for (CarType type : new CarType[] {CarType.SEDAN, CarType.CITY_BUS, CarType.SEMI_TRUCK, CarType.FARM_TRACTOR, CarType.DIRT_BIKE}) {
                at(t, mc -> drifter(mc, type, 0.5, -45.0, 0.0F));
                at(t + 8, mc -> turnHead(mc, 0.0F, 16.0F));
                t = driven(t + 10, type.id(), "w:60 a_:8 aw:30 :30", 85) + 10;
            }
        }
        if (which.contains("rain") || which.contains("snow")) {
            for (boolean snow : which.contains("rain") && which.contains("snow") ? new boolean[] {false, true} : new boolean[] {which.contains("snow")}) {
                at(t, mc -> {
                    drifter(mc, CarType.SPORTS_CAR, 0.5, -45.0, 0.0F);
                    server(mc, player -> {
                        player.serverLevel().setWeatherParameters(0, 12000, !snow, false);
                        for (int x = -45; snow && x <= 75; x++) {
                            for (int z = -60; z <= 90; z++) {
                                player.serverLevel().setBlock(new BlockPos(x, -60, z), Blocks.SNOW.defaultBlockState(), 2);
                            }
                        }
                    });
                });
                at(t + 8, mc -> turnHead(mc, 0.0F, 16.0F));
                t = driven(t + 10, snow ? "snow" : "rain", "w:60 a_:8 aw:40 dw:30 :40", 90, 130) + 10;
            }
        }
        if (which.contains("seat")) {
            // From the driver's seat.
            at(t, mc -> drifter(mc, CarType.MUSCLE_CAR, 0.5, -45.0, 0.0F));
            at(t + 8, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                turnHead(mc, 0.0F, 6.0F);
            });
            t = driven(t + 10, "seat", "w:44 a_:8 aw:40 dw:40 :10", 40, 80, 125) + 10;
        }
        if (which.contains("crash")) {
            at(t, mc -> {
                drifter(mc, CarType.SPORTS_CAR, 0.5, -45.0, 0.0F);
                server(mc, player -> {
                    for (int z = -25; z < 10; z++) {
                        for (int y = -60; y < -57; y++) {
                            player.serverLevel().setBlock(new BlockPos(17, y, z), Blocks.STONE_BRICKS.defaultBlockState(), 2);
                        }
                    }
                });
            });
            at(t + 8, mc -> turnHead(mc, 0.0F, 14.0F));
            t = driven(t + 10, "crash", "w:50 a_:8 aw:46 :20", 80, 84, 90) + 10;
        }
        at(t, mc -> {
            keys(mc, "");
            mc.stop();
        });
    }

    // ---- a manual gearbox, driven by somebody who knows how: ./gradlew runClient -Pshowcase=gearbox[:superbike_frame] ----

    private static int began;
    private static int clutchFor;

    /** Drives the car we're in as {@code mode} for a tick: gas down, up through the gears as the revs come up. True once it's at nine tenths of its top speed. */
    private static boolean drive(Minecraft mc, com.reiko.cars.custom.Gearbox.Mode mode) {
        com.reiko.cars.custom.CustomCar car = com.reiko.cars.client.custom.DriverControls.driving(mc);
        com.reiko.cars.custom.Gearbox box = car.gearbox();
        boolean clutch = mode == com.reiko.cars.custom.Gearbox.Mode.CLUTCH;
        press(mc, mc.options.keyUp, true);
        if (box.byHand()) {
            if (clutchFor > 0) {
                clutchFor--;
                if (clutchFor == 2) {
                    press(mc, com.reiko.cars.client.custom.DriverControls.SHIFT_UP, true);
                    com.reiko.cars.client.custom.DriverControls.SHIFT_UP.setDown(false);
                }
            } else if (box.gear() < box.gears() && box.gear() > 0 && box.isJoined() && car.displaySpeed() > 0.93 * box.speedIn(box.gear(), car.topGear()) || box.gear() == 0 && (!clutch || box.revs() > 0.6)) {
                clutchFor = clutch ? 5 : 3;
            }
            com.reiko.cars.client.custom.DriverControls.CLUTCH.setDown(clutch && (clutchFor > 0 || box.gear() == 0));
        }
        return Math.abs(car.displaySpeed()) > car.topSpeed() * 0.9;
    }

    private static void gearboxScript(List<String> frames) {
        com.reiko.cars.custom.CustomCar[] cars = new com.reiko.cars.custom.CustomCar[1];
        List<CarType> types = java.util.Arrays.stream(CarType.values()).filter(type -> frames.contains(type.id())).toList();
        at(20, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            player.getInventory().clearContent();
            for (int z = 0; z < 420; z++) {
                for (int x = -2; x <= 2; x++) {
                    level.setBlockAndUpdate(new BlockPos(x, -61, z), ModBlocks.ASPHALT.get().defaultBlockState());
                }
            }
        }));
        int t = 60;
        for (CarType type : types) {
            for (com.reiko.cars.custom.Gearbox.Mode mode : com.reiko.cars.custom.Gearbox.Mode.values()) {
                String name = type.id() + "_" + mode.name().toLowerCase(java.util.Locale.ROOT);
                at(t, mc -> {
                    com.reiko.cars.client.CarsClientConfig.setShifting(mode);
                    mc.options.hideGui = false;
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    mc.options.keyUp.setDown(false);
                    server(mc, player -> {
                        player.stopRiding();
                        if (cars[0] != null) {
                            cars[0].discard();
                        }
                        cars[0] = custom(player.serverLevel(), type, com.reiko.cars.custom.Examples.of(type), 0.5, 4.5, 0.0F);
                        player.startRiding(cars[0], true);
                    });
                });
                at(t + 8, mc -> turnHead(mc, 20.0F, 12.0F));
                at(t + 18, mc -> shot(mc, "gearbox_" + name + "_1"));
                boolean[] done = new boolean[1];
                boolean[] redline = new boolean[1];
                at(t + 20, mc -> {
                    began = tick;
                    clutchFor = 0;
                });
                for (int i = 21; i < 118; i++) {
                    int n = i;
                    at(t + i, mc -> {
                        if (!done[0] && drive(mc, mode)) {
                            done[0] = true;
                            ReikoCars.LOGGER.info("Gearbox {}: nine tenths of its top speed in {} ticks", name, tick - began);
                        }
                        com.reiko.cars.custom.CustomCar car = com.reiko.cars.client.custom.DriverControls.driving(mc);
                        if (car.gearbox().gear() == 3 && car.gearbox().revs() > 0.88 && !redline[0]) {
                            redline[0] = true;
                            shot(mc, "gearbox_" + name + "_redline");
                        }
                        if (n % 4 == 0 && !done[0]) {
                            ReikoCars.LOGGER.info("  {} gear {} revs {} speed {}", tick - began, car.gearbox().gear(), String.format("%.2f", car.gearbox().revs()),
                                    String.format("%.3f", car.displaySpeed()));
                        }
                    });
                }
                at(t + 62, mc -> shot(mc, "gearbox_" + name + "_2"));
                t += 120;
            }
        }
        // Too low a gear, at speed: and what happens when the clutch comes out with no gas.
        at(t, mc -> {
            mc.options.keyUp.setDown(false);
            com.reiko.cars.client.custom.DriverControls.CLUTCH.setDown(false);
            press(mc, com.reiko.cars.client.custom.DriverControls.SHIFT_DOWN, true);
        });
        at(t + 3, mc -> shot(mc, "gearbox_ground"));
        at(t + 5, mc -> com.reiko.cars.client.custom.DriverControls.CLUTCH.setDown(true));
        for (int i = 0; i < 4; i++) {
            at(t + 9 + i * 2, mc -> press(mc, com.reiko.cars.client.custom.DriverControls.SHIFT_DOWN, true));
        }
        at(t + 20, mc -> com.reiko.cars.client.custom.DriverControls.CLUTCH.setDown(false));
        at(t + 24, mc -> shot(mc, "gearbox_over_revved"));
        at(t + 60, mc -> mc.options.keyDown.setDown(true));
        at(t + 130, mc -> shot(mc, "gearbox_stalled"));
        at(t + 131, mc -> {
            com.reiko.cars.client.CarsClientConfig.setShifting(com.reiko.cars.custom.Gearbox.Mode.AUTOMATIC); // (it's kept)
            mc.stop();
        });
    }

    // ---- a part made by hand on the lathe and the mill, and signed: ./gradlew runClient -Pshowcase=machineshop ----

    private static final BlockPos LATHE = new BlockPos(0, -60, 0);
    private static final BlockPos MILL = new BlockPos(3, -60, 0);
    /** When the feed's to come off again, or 0; and when anything was last done at a machine. */
    private static long releaseAt;
    private static long handsOff;

    private static void machine(ServerLevel level, ServerPlayer player, com.reiko.cars.machining.MachineBlock block, BlockPos pos) {
        BlockState state = block.defaultBlockState().setValue(com.reiko.cars.machining.MachineBlock.FACING, Direction.SOUTH);
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block));
    }

    /** Works whichever machine's screen is up, near enough as a careful player would, taking a picture of each kind of step on the way. */
    private static void work(Minecraft mc, java.util.Set<String> taken) {
        if (!(mc.screen instanceof com.reiko.cars.client.machining.MachineScreen screen)
                || !(mc.level.getBlockEntity(screen.getMenu().pos()) instanceof com.reiko.cars.machining.MachineBlockEntity machine) || machine.blank() == null) {
            return;
        }
        // How the first one came out, while it says so.
        if (machine.blank().scores().size() == 1 && net.minecraft.Util.getMillis() - handsOff > 700L && taken.add("score")) {
            shot(mc, "shop_05_score");
        }
        if (machine.step() == null) {
            return;
        }
        com.reiko.cars.machining.Operation step = machine.step();
        double x = screen.getGuiLeft() + 60.0;
        double middle = screen.getGuiTop() + 102.0;
        float pace = com.reiko.cars.machining.Cutting.pace(machine.blank().grade(), screen.getMenu().rank());
        long now = net.minecraft.Util.getMillis();
        String name = "shop_" + (machine.machine() == com.reiko.cars.machining.Machine.LATHE ? "lathe_" : "mill_") + step.id();
        if (step.look().traced) {
            float[] line = com.reiko.cars.machining.Cutting.line(machine.seed(), step.look());
            boolean moving = machine.doing() != com.reiko.cars.machining.MachineBlockEntity.Doing.NOTHING;
            float along = moving ? machine.ticks(1.0F) / 20.0F / com.reiko.cars.machining.Cutting.travel(pace) : 0.0F;
            // (A hand that's a little late, and a little off.)
            float to = com.reiko.cars.machining.Cutting.at(line, along) + 0.03F * (float) Math.sin(now / 170.0);
            hover(mc, x + along * 200.0, middle - to * 45.0);
            if (!moving && now - handsOff > 3200L) {
                handsOff = now;
                screen.mouseClicked(x, middle, 0);
                screen.mouseReleased(x, middle, 0);
            } else if (along > 0.62F && taken.add(name)) {
                shot(mc, name);
            }
            return;
        }
        if (releaseAt == 0L && machine.doing() == com.reiko.cars.machining.MachineBlockEntity.Doing.NOTHING && now - handsOff > (machine.cuts() == 0 ? 3200L : 500L)) {
            float leave = machine.cuts() == 0 ? 11.0F : machine.cuts() == 1 ? 2.5F : 0.2F;
            releaseAt = now + com.reiko.cars.machining.Cutting.time(Math.max(0.2F, machine.left() - leave), pace);
            screen.mouseClicked(x, middle, 0);
        } else if (releaseAt != 0L && now >= releaseAt - 20L) {
            releaseAt = 0L;
            handsOff = now;
            screen.mouseReleased(x, middle, 0);
        } else if (releaseAt != 0L && machine.cuts() == 0 && now > releaseAt - 500L && taken.add(name)) {
            shot(mc, name);
        }
    }

    private static void machineShopScript() {
        java.util.Set<String> taken = new java.util.HashSet<>();
        com.reiko.cars.custom.CustomPart pistons = com.reiko.cars.custom.CustomParts.get("pistons_forged");
        com.reiko.cars.custom.CustomPart heads = com.reiko.cars.custom.CustomParts.get("heads_ported");
        at(20, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, level.getServer());
            player.getInventory().clearContent();
            for (int x = -4; x <= 7; x++) {
                for (int z = -1; z <= 5; z++) {
                    level.setBlockAndUpdate(new BlockPos(x, -61, z), ((x + z) % 2 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE).defaultBlockState());
                }
                for (int y = 0; y < 4; y++) {
                    level.setBlockAndUpdate(new BlockPos(x, -60 + y, -1), (y == 0 ? Blocks.STONE_BRICKS : Blocks.WHITE_CONCRETE).defaultBlockState());
                }
            }
            machine(level, player, ModBlocks.LATHE.get(), LATHE);
            machine(level, player, ModBlocks.MILLING_MACHINE.get(), MILL);
            level.setBlockAndUpdate(new BlockPos(-2, -60, 0), ModBlocks.PARTS_BENCH.get().defaultBlockState().setValue(com.reiko.cars.custom.PartsBenchBlock.FACING, Direction.SOUTH));
            level.setBlockAndUpdate(new BlockPos(5, -60, 0), ModBlocks.ENGINE_STAND.get().defaultBlockState()
                    .setValue(com.reiko.cars.custom.EngineStandBlock.FACING, Direction.SOUTH));
            if (level.getBlockEntity(new BlockPos(5, -60, 0)) instanceof com.reiko.cars.custom.EngineStandBlockEntity stand) {
                stand.put(com.reiko.cars.custom.CustomPartItem.stack(com.reiko.cars.custom.Examples.engines().getFirst()));
            }
        }));
        at(40, mc -> {
            mc.options.hideGui = true;
            aim(mc, 1.9, -59.2, 0.5, -1.3, 1.1, 3.4);
        });
        at(60, mc -> shot(mc, "shop_01_shop"));
        at(61, mc -> mc.options.hideGui = false);
        at(62, mc -> showPart(mc, "pistons_forged", com.reiko.cars.custom.PartKind.Group.ENGINE, com.reiko.cars.custom.Grade.SPORT));
        at(63, mc -> aim(mc, -1.5, -59.4, 0.8, 0.0, 0.9, 2.0));
        at(75, mc -> press(mc, mc.options.keyUse, true));
        at(77, mc -> press(mc, mc.options.keyUse, false));
        at(82, mc -> hover(mc, 4.0, 4.0));
        at(90, mc -> shot(mc, "shop_02_bench"));
        at(91, mc -> {
            mc.player.closeContainer();
            aim(mc, 1.0, -59.3, 0.6, 0.1, 0.9, 2.0);
            server(mc, player -> player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, com.reiko.cars.machining.Blank.stack(pistons, com.reiko.cars.custom.Grade.SPORT).copyWithCount(4)));
        });
        at(105, mc -> press(mc, mc.options.keyUse, true));
        at(107, mc -> press(mc, mc.options.keyUse, false));
        at(112, mc -> hover(mc, 4.0, 4.0));
        at(122, mc -> {
            shot(mc, "shop_03_lathe_ready");
            handsOff = net.minecraft.Util.getMillis() - 3000L;
        });
        for (int t = 123; t < 560; t++) {
            at(t, mc -> work(mc, taken));
        }
        at(560, mc -> {
            hover(mc, 4.0, 4.0);
            shot(mc, "shop_04_next_machine");
        });
        at(561, mc -> server(mc, player -> { // the same, on the mill, with the last step to do
            machineAt(player, MILL).put(machineAt(player, LATHE).takeAway());
        }));
        at(565, mc -> {
            mc.player.closeContainer();
            aim(mc, 3.5, -58.9, 0.6, 0.1, 0.5, 2.0);
        });
        at(580, mc -> press(mc, mc.options.keyUse, true));
        at(582, mc -> press(mc, mc.options.keyUse, false));
        at(590, mc -> handsOff = net.minecraft.Util.getMillis() - 3000L);
        for (int t = 591; t < 850; t++) {
            at(t, mc -> work(mc, taken));
        }
        at(851, mc -> {
            hover(mc, 4.0, 4.0);
            if (mc.screen instanceof com.reiko.cars.client.machining.MachineScreen screen) {
                screen.children().stream().filter(net.minecraft.client.gui.components.EditBox.class::isInstance).map(net.minecraft.client.gui.components.EditBox.class::cast)
                        .forEach(box -> box.setValue("Midnight Garage"));
            }
        });
        at(860, mc -> shot(mc, "shop_06_sign"));
        at(861, mc -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.reiko.cars.network.MachiningPayload(
                com.reiko.cars.network.MachiningPayload.SIGN, 0, new byte[0], "Midnight Garage")));
        at(870, mc -> {
            mc.player.closeContainer();
            mc.gameMode.setLocalMode(GameType.SURVIVAL);
            server(mc, player -> { // some of the best there is, to look at
                player.getInventory().setItem(1, com.reiko.cars.custom.CustomPartItem.withCraft(com.reiko.cars.custom.CustomPartItem.withGrade(
                                new ItemStack(ModItems.customPart(heads)), com.reiko.cars.custom.Grade.RACE),
                        new com.reiko.cars.custom.Craft(com.reiko.cars.custom.Workmanship.MASTERPIECE, player.getGameProfile().getName(), "Midnight Garage")));
                player.getInventory().setItem(2, com.reiko.cars.machining.Blank.stack(heads, com.reiko.cars.custom.Grade.RACE));
                player.getInventory().setItem(3, com.reiko.cars.machining.Blank.stack(pistons, com.reiko.cars.custom.Grade.STOCK));
            });
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        });
        at(880, mc -> hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 88 + 16 + 18, mc.getWindow().getGuiScaledHeight() / 2.0 + 66));
        at(890, mc -> shot(mc, "shop_07_part"));
        at(891, mc -> hover(mc, mc.getWindow().getGuiScaledWidth() / 2.0 - 88 + 16 + 36, mc.getWindow().getGuiScaledHeight() / 2.0 + 66));
        at(900, mc -> shot(mc, "shop_08_blank"));
        at(901, mc -> {
            mc.setScreen(null);
            // And both of them at work, from outside: with the screens put away, but the server none the wiser.
            server(mc, player -> {
                machineAt(player, LATHE).put(com.reiko.cars.machining.Blank.stack(com.reiko.cars.custom.CustomParts.get("crank_forged"), com.reiko.cars.custom.Grade.STOCK));
                player.containerMenu = com.reiko.cars.machining.MachineMenu.create(90, player, machineAt(player, LATHE));
                machineAt(player, LATHE).feed(player);
            });
            mc.options.hideGui = true;
            aim(mc, 1.0, -59.2, 0.5, -0.5, 0.75, 1.6);
        });
        at(925, mc -> shot(mc, "shop_09_turning"));
        at(930, mc -> server(mc, player -> {
            machineAt(player, LATHE).takeAway();
            machineAt(player, MILL).put(com.reiko.cars.machining.Blank.stack(heads, com.reiko.cars.custom.Grade.STOCK));
            player.containerMenu = com.reiko.cars.machining.MachineMenu.create(91, player, machineAt(player, MILL));
            machineAt(player, MILL).feed(player);
        }));
        at(990, mc -> server(mc, player -> {
            machineAt(player, MILL).cut(player, 2200);
            machineAt(player, MILL).done(player);
            machineAt(player, MILL).follow(player);
        }));
        at(991, mc -> aim(mc, 3.5, -58.8, 0.5, 0.55, 0.45, 1.3));
        at(1040, mc -> shot(mc, "shop_10_milling"));
        at(1041, mc -> {
            mc.options.hideGui = false;
            mc.player.closeContainer();
        });
        at(1045, mc -> jeiShow(true, com.reiko.cars.custom.CustomPartItem.withGrade(new ItemStack(ModItems.customPart(heads)), com.reiko.cars.custom.Grade.RACE)));
        at(1070, mc -> shot(mc, "shop_11_jei"));
        at(1075, mc -> mc.stop());
    }

    private static com.reiko.cars.machining.MachineBlockEntity machineAt(ServerPlayer player, BlockPos pos) {
        return (com.reiko.cars.machining.MachineBlockEntity) player.level().getBlockEntity(pos);
    }

    // ---- every block with a model, front and back, at night, and in a slot: ./gradlew runClient -Pshowcase=blocks:gas_pump,mailbox ----

    private static final int BLOCK_SPAN = 8;

    /** The blocks that take up more than their own space, by how far a camera has to stand back. */
    private static final java.util.Map<String, Double> BIG_BLOCKS = java.util.Map.of("car_wash", 8.5, "bus_shelter", 4.2, "toll_gate", 3.6,
            "garage_door", 4.4, "roller_shutter", 4.4, "traffic_light", 1.7, "street_lamp", 1.8, "stop_sign", 1.7, "speed_sign", 1.7);

    private static void blocksScript(List<String> only) {
        List<net.minecraft.world.level.block.Block> blocks = new ArrayList<>();
        for (var holder : ModBlocks.BLOCKS.getEntries()) {
            String id = holder.getId().getPath();
            if (!id.startsWith("asphalt") && !id.equals("headlight_glow") && !id.equals("fire_ladder") && (only.isEmpty() || only.contains(id))) {
                blocks.add(holder.get());
            }
        }
        java.util.function.IntFunction<BlockPos> place = i -> {
            // The garage doors stand in the row at z 0, by themselves.
            boolean garage = blocks.get(i) instanceof com.reiko.cars.garage.GarageDoorBlock;
            return new BlockPos((i % 6 - 2) * 10, -60, garage ? 0 : (i / 6 - 3) * 14 + 7);
        };
        java.util.function.Function<net.minecraft.world.level.block.Block, String> id =
                block -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                player.getInventory().clearContent();
                for (int i = 0; i < blocks.size(); i++) {
                    var block = blocks.get(i);
                    BlockPos pos = place.apply(i);
                    BlockState state = block.defaultBlockState();
                    if (state.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)) {
                        state = state.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.NORTH);
                    }
                    if (i < 36) {
                        player.getInventory().setItem(i, new ItemStack(block));
                    }
                    String name = id.apply(block);
                    if (block instanceof com.reiko.cars.garage.GarageDoorBlock door) {
                        garagePanels(level, door, player, pos.getX(), pos.getX() + 3, -58);
                        continue;
                    }
                    if (name.equals("garage_button")) {
                        level.setBlockAndUpdate(pos.south(), Blocks.BRICKS.defaultBlockState());
                    } else if (List.of("traffic_light", "street_lamp", "stop_sign", "speed_sign").contains(name)) {
                        level.setBlockAndUpdate(pos, ModBlocks.STREET_POLE.get().defaultBlockState());
                        pos = pos.above();
                    }
                    level.setBlock(pos, state, 3);
                    block.setPlacedBy(level, pos, state, player, new ItemStack(block));
                }
            });
        });
        int t = 70;
        for (String view : List.of("1front", "2rear", "3night")) {
            if (view.equals("3night")) {
                at(t, mc -> server(mc, player -> player.serverLevel().setDayTime(18000)));
                t += 25;
            }
            for (int i = 0; i < blocks.size(); i++) {
                String name = id.apply(blocks.get(i));
                BlockPos pos = place.apply(i);
                boolean garage = name.startsWith("garage_door") || name.startsWith("roller");
                double far = BIG_BLOCKS.getOrDefault(name, 2.1);
                double height = far > 4.0 ? far * 0.3 : name.equals("toll_gate") ? 0.8 : BIG_BLOCKS.containsKey(name) ? 1.5 : 0.8;
                double cx = pos.getX() + (garage ? 2.0 : name.equals("car_wash") ? -2.0 : name.equals("bus_shelter") || name.equals("toll_gate") ? -0.5 : 0.5);
                double side = view.equals("2rear") ? -1.0 : 1.0;
                at(t, mc -> aim(mc, cx, -60.0 + height, pos.getZ() + 0.5, -far * 0.6 * side, far * 0.3, -far * 0.8 * side));
                at(t + BLOCK_SPAN - 1, mc -> shot(mc, "blocks_" + name + "_" + view));
                t += BLOCK_SPAN;
            }
        }
        at(t + 5, mc -> {
            mc.options.hideGui = false;
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        });
        at(t + 15, mc -> shot(mc, "blocks_slots"));
        at(t + 22, mc -> mc.stop());
    }

    // ---- wear and tear and the Repair Bench: ./gradlew runClient -Pshowcase=repair ----

    private static final BlockPos REPAIR = new BlockPos(2, -60, 3);
    private static final CarCondition WORN = new CarCondition(0.18F, 0.22F, 0.12F, 0.3F, 0.45F);

    /** Clicks the open screen at a point in its own coordinates (from its top left corner). */
    private static void click(Minecraft minecraft, int x, int y) {
        if (minecraft.screen instanceof RepairBenchScreen screen) {
            screen.mouseClicked(screen.getGuiLeft() + x, screen.getGuiTop() + y, 0);
        }
    }

    private static void hoverAt(Minecraft minecraft, int x, int y) {
        if (minecraft.screen instanceof RepairBenchScreen screen) {
            hover(minecraft, screen.getGuiLeft() + x, screen.getGuiTop() + y);
        }
    }

    private static RepairBenchBlockEntity repairBench(ServerPlayer player) {
        return (RepairBenchBlockEntity) player.serverLevel().getBlockEntity(REPAIR);
    }

    private static void repairScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -6; x <= 14; x++) {
                    for (int z = -2; z <= 22; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.SMOOTH_STONE.defaultBlockState());
                    }
                }
                level.setBlockAndUpdate(REPAIR, ModBlocks.REPAIR_BENCH.get().defaultBlockState().setValue(RepairBenchBlock.FACING, Direction.SOUTH));
                RepairBenchBlockEntity bench = repairBench(player);
                java.util.UUID mo = java.util.UUID.nameUUIDFromBytes("mechanic".getBytes());
                EconomyService.INSTANCE.ensureAccount(level.getServer(), mo, "Mo");
                bench.setOwner(mo, "Mo");
                long[] prices = {1200, 3500, 1800, 2200, 2500};
                for (Part part : Part.values()) {
                    bench.setPrice(part, prices[part.ordinal()]);
                }
                bench.stock().insertItem(0, new ItemStack(ModItems.TIRE.get(), 12), false);
                bench.stock().insertItem(1, new ItemStack(ModItems.MOTOR_OIL.get(), 6), false);
                bench.stock().insertItem(2, new ItemStack(ModItems.ENGINE_PARTS.get(), 8), false);
                bench.stock().insertItem(3, new ItemStack(ModItems.BRAKE_PADS.get(), 5), false);
                bench.stock().insertItem(4, new ItemStack(ModItems.BODY_PANEL.get(), 9), false);
                spawn(level, CarType.SEDAN, 5.2, 3.5, 180, 0.6);
                CarEntity car = car(level, CarType.SEDAN);
                car.setOwner(player);
                car.setCondition(WORN);
                player.getInventory().clearContent();
                give(player, ModItems.ENGINE_PARTS.get(), 2);
                give(player, ModItems.MOTOR_OIL.get(), 1);
                Purse.give(player, 20_000);
            });
        });
        at(70, mc -> {
            mc.options.hideGui = true;
            look(mc, 3.9, -59.6, 5.9, 150.0F, 32.0F);
        });
        at(120, mc -> shot(mc, "40_repair_bench"));
        at(122, mc -> mc.options.hideGui = false);
        at(125, mc -> server(mc, player -> RepairBenchMenu.open(player, repairBench(player))));
        at(160, mc -> shot(mc, "41_repair_screen"));
        // Pick tires and brakes from the bench's stock, and see what the tires cost.
        at(165, mc -> click(mc, 140, 30 + 2 * 18 + 6));
        at(167, mc -> click(mc, 140, 30 + 3 * 18 + 6));
        at(170, mc -> hoverAt(mc, 150, 30 + 2 * 18 + 6));
        at(195, mc -> shot(mc, "42_repair_bill"));
        // Fit your own oil, then pay cash for the rest.
        at(200, mc -> click(mc, 106, 30 + 6));
        at(215, mc -> hoverAt(mc, 4, 4));
        at(220, mc -> click(mc, 140, 30 + 5 * 18 + 3 + 12 + 12 + 20 + 6));
        at(250, mc -> shot(mc, "43_repair_paid"));
        at(255, mc -> mc.player.closeContainer());
        // The owner's tabs.
        at(260, mc -> server(mc, player -> {
            repairBench(player).setOwner(player);
            RepairBenchMenu.open(player, repairBench(player));
        }));
        at(275, mc -> click(mc, 95, 16 + 6));
        at(300, mc -> shot(mc, "44_repair_stock"));
        at(305, mc -> click(mc, 155, 16 + 6));
        at(330, mc -> shot(mc, "45_repair_prices"));
        at(335, mc -> mc.player.closeContainer());
        // Driving a tired car: warning lights on the dashboard, smoke from under the bonnet.
        at(340, mc -> server(mc, player -> {
            CarEntity car = car(player.serverLevel(), CarType.SEDAN);
            car.setCondition(new CarCondition(0.2F, 0.15F, 0.08F, 0.6F, 0.3F));
            car.moveTo(5.5, -60.0, 6.0, 0.0F, 0.0F);
            player.startRiding(car, true);
        }));
        at(345, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(350, mc -> mc.options.keyUp.setDown(true));
        at(372, mc -> mc.options.keyUp.setDown(false));
        at(395, mc -> shot(mc, "46_worn_car_driving"));
        at(400, mc -> server(mc, player -> car(player.serverLevel(), CarType.SEDAN).setCondition(new CarCondition(0.2F, 0.0F, 0.08F, 0.6F, 0.3F))));
        at(430, mc -> shot(mc, "47_broken_down"));
        // A semi with a worn trailer beside the bench: the arrows pick the trailer, which has no oil or engine.
        at(435, mc -> server(mc, player -> {
            player.stopRiding();
            ServerLevel level = player.serverLevel();
            CarEntity sedan = car(level, CarType.SEDAN);
            sedan.setCondition(CarCondition.NEW);
            sedan.moveTo(-1.5, -60.0, 4.0, 0.0F, 0.0F);
            spawn(level, CarType.SEMI_TRUCK, 5.5, 10.5, 0.0F, 0.7);
            CarEntity semi = car(level, CarType.SEMI_TRUCK);
            semi.setOwner(player);
            net.minecraft.world.phys.Vec3 fifthWheel = semi.fifthWheel();
            TrailerEntity trailer = ModEntities.trailer(TrailerType.BOX_TRAILER).create(level);
            trailer.moveTo(fifthWheel.x, -60.0, fifthWheel.z - com.reiko.cars.trailer.TrailerType.BOX_TRAILER.couplerForward(), 0.0F, 0.0F);
            level.addFreshEntity(trailer);
            trailer.setCondition(new CarCondition(1.0F, 1.0F, 0.15F, 0.08F, 0.4F));
            trailer.startRiding(semi, true);
            look(mc, 4.5, -59.5, 0.5, 60.0F, 25.0F);
            RepairBenchMenu.open(player, repairBench(player));
        }));
        for (int t = 455; t <= 470; t += 5) {
            at(t, mc -> {
                if (mc.player.containerMenu instanceof RepairBenchMenu menu && !menu.targetName().getString().contains("Trailer")) {
                    click(mc, 180, 33);
                }
            });
        }
        at(490, mc -> shot(mc, "48_repair_trailer"));
        at(495, mc -> mc.player.closeContainer());
        at(500, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.SEMI_TRUCK), true)));
        at(505, mc -> mc.options.keyUp.setDown(true));
        at(530, mc -> mc.options.keyUp.setDown(false));
        at(560, mc -> shot(mc, "49_trailer_dashboard"));
        at(570, mc -> mc.stop());
    }

    // ---- the tow trucks, the mail van and mailboxes: ./gradlew runClient -Pshowcase=tow ----

    private static final BlockPos HOME_BOX = new BlockPos(35, -60, 3);
    private static final BlockPos REIKO_BOX = new BlockPos(35, -60, 21);
    private static final java.util.UUID REIKO = java.util.UUID.nameUUIDFromBytes("reiko".getBytes());

    private static void clickAt(Minecraft minecraft, int x, int y) {
        if (minecraft.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) {
            screen.mouseClicked(screen.getGuiLeft() + x, screen.getGuiTop() + y, 0);
        }
    }

    private static void hoverOn(Minecraft minecraft, int x, int y) {
        if (minecraft.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen) {
            hover(minecraft, screen.getGuiLeft() + x, screen.getGuiTop() + y);
        }
    }

    private static com.reiko.cars.mail.MailboxBlockEntity mailboxAt(ServerPlayer player, BlockPos pos) {
        return (com.reiko.cars.mail.MailboxBlockEntity) player.serverLevel().getBlockEntity(pos);
    }

    private static CarEntity loaded(ServerLevel level, CarType truckType, CarType carType, double x, double z) {
        spawn(level, truckType, x, z, 0.0F, 0.7);
        CarEntity truck = car(level, truckType);
        net.minecraft.world.phys.Vec3 point = com.reiko.cars.tow.Towing.pickupPoint(truck);
        spawn(level, carType, point.x, point.z - carType.length / 2.0 - 0.3, 0.0F, 0.4);
        car(level, carType).startRiding(truck, true);
        return truck;
    }

    private static void towScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -10; x <= 44; x++) {
                    for (int z = -12; z <= 40; z++) {
                        boolean road = x >= 29 && x <= 33;
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), (road ? Blocks.GRAY_CONCRETE : Blocks.SMOOTH_STONE).defaultBlockState());
                    }
                }
                CarEntity flatbed = loaded(level, CarType.FLATBED, CarType.SEDAN, 0.5, 4.0);
                flatbed.setOwner(player);
                CarEntity wrecker = loaded(level, CarType.WRECKER, CarType.HATCHBACK, 16.5, 4.0);
                wrecker.setOwner(player);
                spawn(level, CarType.MAIL_VAN, 31.5, 3.5, 180.0F, 0.8); // northbound: right-hand drive, the mailboxes on its right
                car(level, CarType.MAIL_VAN).setOwner(player);
                for (BlockPos pos : new BlockPos[] {HOME_BOX, REIKO_BOX}) {
                    level.setBlockAndUpdate(pos, ModBlocks.MAILBOX.get().defaultBlockState()
                            .setValue(com.reiko.cars.mail.MailboxBlock.FACING, Direction.WEST));
                }
                mailboxAt(player, HOME_BOX).setOwner(player);
                level.getServer().getProfileCache().add(new com.mojang.authlib.GameProfile(REIKO, "Reiko"));
                EconomyService.INSTANCE.ensureAccount(level.getServer(), REIKO, "Reiko");
                mailboxAt(player, REIKO_BOX).setOwner(REIKO, "Reiko");
                player.getInventory().clearContent();
                Purse.give(player, 5_000);
            });
        });
        // The flatbed with a sedan up on its deck, and the wrecker with a hatchback on its wheel-lift.
        at(60, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -59.0, 3.0, 8.5, 3.0, -5.5);
        });
        at(110, mc -> shot(mc, "50_flatbed_loaded"));
        at(112, mc -> aim(mc, 16.5, -59.2, 1.5, 7.5, 2.6, -7.0));
        at(160, mc -> shot(mc, "51_wrecker_towing"));
        at(162, mc -> aim(mc, 16.5, -59.6, 0.5, 9.5, 0.6, 0.0));
        at(205, mc -> shot(mc, "52_wrecker_side"));
        // Towing round a bend: the car swings out behind.
        at(210, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.WRECKER), true)));
        at(214, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        at(220, mc -> mc.options.keyUp.setDown(true));
        at(240, mc -> mc.options.keyLeft.setDown(true));
        at(262, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyLeft.setDown(false);
            mc.options.keyDown.setDown(true);
        });
        at(270, mc -> mc.options.keyDown.setDown(false));
        at(280, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> {
                CarEntity wrecker = car(player.serverLevel(), CarType.WRECKER);
                player.stopRiding();
                net.minecraft.world.phys.Vec3 at = wrecker.position();
                player.teleportTo(player.serverLevel(), at.x + 7.0, at.y + 9.0, at.z - 4.0, 60.0F, 52.0F);
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
            });
        });
        at(286, mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        at(320, mc -> shot(mc, "53_wrecker_cornering"));
        // Posting a parcel to Reiko from your own mailbox.
        at(330, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.teleportTo(player.serverLevel(), 37.5, -60.0, 3.5, 90.0F, 20.0F);
                com.reiko.cars.mail.MailboxMenu.open(player, mailboxAt(player, HOME_BOX));
            });
        });
        at(340, mc -> server(mc, player -> {
            if (player.containerMenu instanceof com.reiko.cars.mail.MailboxMenu menu) {
                menu.packing().setItem(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 3));
                menu.packing().setItem(1, new ItemStack(net.minecraft.world.item.Items.BREAD, 6));
                menu.packing().setItem(2, new ItemStack(ModItems.TIRE.get(), 2));
                menu.broadcastChanges();
            }
        }));
        at(345, mc -> clickAt(mc, 40, 35));
        at(348, mc -> {
            for (char c : "Reiko".toCharArray()) {
                mc.screen.charTyped(c, 0);
            }
        });
        at(355, mc -> hoverOn(mc, 4, 4));
        at(370, mc -> shot(mc, "54_mailbox_send"));
        at(372, mc -> clickAt(mc, 140, 30 + 70 + 10));
        at(395, mc -> shot(mc, "55_mailbox_posted"));
        at(397, mc -> mc.player.closeContainer());
        // The flag's up: the mail van stops for it, collects the parcel and takes it to Reiko's mailbox.
        at(400, mc -> {
            mc.options.hideGui = true;
            aim(mc, 33.5, -59.5, 3.5, -6.0, 2.6, 7.5);
        });
        at(445, mc -> shot(mc, "56_mail_van_mailbox"));
        at(448, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.MAIL_VAN), true)));
        at(452, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        at(480, mc -> shot(mc, "57_mail_van_hud"));
        at(482, mc -> server(mc, com.reiko.cars.trailer.Hitching::use));
        at(495, mc -> shot(mc, "58_mail_collected"));
        at(498, mc -> server(mc, player -> {
            CarEntity van = car(player.serverLevel(), CarType.MAIL_VAN);
            van.moveTo(31.5, -60.0, 21.5, 180.0F, 0.0F);
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket(van));
        }));
        at(515, mc -> server(mc, com.reiko.cars.trailer.Hitching::use));
        at(528, mc -> shot(mc, "59_mail_delivered"));
        // Mail for you, in your inbox.
        at(532, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.teleportTo(player.serverLevel(), 37.5, -60.0, 3.5, 90.0F, 20.0F);
                com.reiko.cars.mail.MailboxBlockEntity box = mailboxAt(player, HOME_BOX);
                box.deliver(com.reiko.cars.mail.ParcelItem.of(new com.reiko.cars.mail.Parcel(player.getUUID(), player.getGameProfile().getName(),
                        REIKO, "Reiko", 200, net.minecraft.world.item.component.ItemContainerContents.fromItems(
                        List.of(new ItemStack(net.minecraft.world.item.Items.EMERALD, 12), new ItemStack(ModItems.MOTOR_OIL.get(), 2))),
                        java.util.Optional.of(net.minecraft.core.GlobalPos.of(player.level().dimension(), HOME_BOX)))));
                com.reiko.cars.mail.MailboxMenu.open(player, box);
            });
        });
        at(545, mc -> clickAt(mc, 8 + 58 + 2 + 35, 16 + 6));
        at(550, mc -> hoverOn(mc, 16 + 8, 50 + 8));
        at(570, mc -> shot(mc, "60_mailbox_inbox"));
        at(575, mc -> mc.stop());
    }

    // ---- car keys: ./gradlew runClient -Pshowcase=keys ----

    private static void keysScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(12600);
                for (int x = -10; x <= 30; x++) {
                    for (int z = -10; z <= 30; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.SMOOTH_STONE.defaultBlockState());
                    }
                }
                spawn(level, CarType.SEDAN, 4.5, 6.5, 30.0F, 0.8);
                CarEntity sedan = car(level, CarType.SEDAN);
                sedan.setOwner(player);
                sedan.setColor(0xC62828);
                sedan.setLocked(true);
                player.getInventory().clearContent();
                player.getInventory().setItem(0, new ItemStack(ModItems.BLANK_KEY.get(), 3));
            });
        });
        // Even its owner can't start it without a key.
        at(50, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.SEDAN), true)));
        at(54, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(70, mc -> shot(mc, "61_no_key"));
        // Cut a key: sneak and right-click the car with a blank.
        at(75, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.teleportTo(player.serverLevel(), 7.5, -60.0, 3.0, 50.0F, 22.0F);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            });
        });
        at(90, mc -> server(mc, player -> {
            player.setShiftKeyDown(true);
            car(player.serverLevel(), CarType.SEDAN).interact(player, net.minecraft.world.InteractionHand.MAIN_HAND);
            player.setShiftKeyDown(false);
        }));
        at(100, mc -> shot(mc, "62_key_cut"));
        // The key, and what it says.
        at(102, mc -> server(mc, player -> player.setGameMode(GameType.SURVIVAL))); // the survival inventory, to see the key
        at(110, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(114, mc -> hoverOn(mc, 8 + 18 + 8, 142 + 8));
        at(125, mc -> shot(mc, "63_key_tooltip"));
        at(127, mc -> {
            mc.player.closeContainer();
            server(mc, player -> player.setGameMode(GameType.CREATIVE));
        });
        // With the key, it starts.
        at(130, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.SEDAN), true)));
        at(134, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(140, mc -> mc.options.keyUp.setDown(true));
        at(156, mc -> mc.options.keyUp.setDown(false));
        at(175, mc -> shot(mc, "64_driving_with_key"));
        // Walk away and lock it with the key: the lights flash.
        at(180, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                CarEntity sedan = car(player.serverLevel(), CarType.SEDAN);
                player.stopRiding();
                sedan.setLocked(false);
                net.minecraft.world.phys.Vec3 at = sedan.position();
                player.teleportTo(player.serverLevel(), at.x + 6.0, at.y, at.z - 7.0, 40.0F, 12.0F);
                player.getInventory().selected = 1;
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(1));
            });
        });
        at(200, mc -> server(mc, player -> com.reiko.cars.key.CarKeys.fob(player, player.getInventory().getItem(1))));
        at(203, mc -> shot(mc, "65_fob_lock_a"));
        at(205, mc -> shot(mc, "65_fob_lock_b"));
        at(212, mc -> shot(mc, "65_fob_lock_c"));
        at(220, mc -> mc.stop());
    }

    // ---- bus fares and the taxi meter: ./gradlew runClient -Pshowcase=fares ----

    /** Another player, logged in on a dummy connection, to drive (as the game tests do). */
    private static ServerPlayer extraPlayer(MinecraftServer server, String name) {
        java.util.UUID id = java.util.UUID.nameUUIDFromBytes(name.getBytes());
        com.mojang.authlib.GameProfile profile = new com.mojang.authlib.GameProfile(id, name);
        net.minecraft.server.network.CommonListenerCookie cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(server, server.overworld(), profile, cookie.clientInformation());
        net.minecraft.network.Connection connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        try {
            server.getPlayerList().placeNewPlayer(connection, player, cookie);
        } catch (RuntimeException e) {
            // a mod's login packet the dummy connection can't take: the player's in by then
        }
        EconomyService.INSTANCE.ensureAccount(server, id, name);
        return player;
    }

    private static void faresScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                for (int x = -10; x <= 30; x++) {
                    for (int z = -10; z <= 70; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                }
                spawn(level, CarType.CITY_BUS, 4.5, 8.5, 0.0F, 0.8);
                spawn(level, CarType.TAXI, 16.5, 4.5, 0.0F, 0.8);
                ServerPlayer bea = extraPlayer(level.getServer(), "Bea");
                ServerPlayer tex = extraPlayer(level.getServer(), "Tex");
                CarEntity bus = car(level, CarType.CITY_BUS);
                bus.setOwner(bea);
                bea.teleportTo(level, 4.5, -60.0, 8.5, 0.0F, 0.0F);
                bea.startRiding(bus, true);
                CarEntity taxi = car(level, CarType.TAXI);
                taxi.setOwner(tex);
                tex.teleportTo(level, 16.5, -60.0, 4.5, 0.0F, 0.0F);
                tex.startRiding(taxi, true);
                player.getInventory().clearContent();
                Purse.give(player, 5_000);
                player.setGameMode(GameType.SURVIVAL);
            });
        });
        // Getting on the bus: pay the fare, or get off.
        at(50, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.CITY_BUS), true)));
        at(80, mc -> shot(mc, "66_bus_fare"));
        at(82, mc -> clickAt(mc, 99 + 40, 78 + 10));
        at(100, mc -> shot(mc, "67_bus_paid"));
        // A taxi: the meter runs, and the fare comes out of the bank when you get out.
        at(105, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            server(mc, player -> {
                player.stopRiding();
                player.startRiding(car(player.serverLevel(), CarType.TAXI), true);
            });
        });
        at(130, mc -> shot(mc, "68_taxi_meter"));
        for (int t = 132; t < 160; t++) {
            at(t, mc -> server(mc, player -> {
                CarEntity taxi = car(player.serverLevel(), CarType.TAXI);
                taxi.setPos(taxi.getX(), taxi.getY(), taxi.getZ() + 1.0);
            }));
        }
        at(185, mc -> shot(mc, "69_taxi_meter_running"));
        at(188, mc -> server(mc, ServerPlayer::stopRiding));
        at(200, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            shot(mc, "70_taxi_paid");
        });
        // The owner's fares.
        at(205, mc -> server(mc, player -> {
            CarEntity taxi = car(player.serverLevel(), CarType.TAXI);
            taxi.setOwner(player);
            com.reiko.cars.fare.FareSettingsMenu.open(player, taxi);
        }));
        at(225, mc -> shot(mc, "71_fare_settings"));
        at(230, mc -> mc.stop());
    }

    // ---- the car dealership, buying, trading in and For Sale Signs: ./gradlew runClient -Pshowcase=sales ----

    private static final BlockPos DESK = new BlockPos(4, -60, 4);

    private static com.reiko.cars.sale.DealershipBlockEntity desk(ServerPlayer player) {
        return (com.reiko.cars.sale.DealershipBlockEntity) player.serverLevel().getBlockEntity(DESK);
    }

    private static void salesScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -10; x <= 24; x++) {
                    for (int z = -10; z <= 24; z++) {
                        boolean line = (x - 1) % 4 == 0 && z >= 8 && z <= 13;
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), (line ? Blocks.WHITE_CONCRETE : Blocks.GRAY_CONCRETE).defaultBlockState());
                    }
                }
                level.setBlockAndUpdate(DESK, ModBlocks.DEALERSHIP.get().defaultBlockState()
                        .setValue(com.reiko.cars.sale.DealershipBlock.FACING, Direction.NORTH));
                ServerPlayer dee = extraPlayer(level.getServer(), "Dee");
                EconomyService.INSTANCE.deposit(level.getServer(), dee.getUUID(), 500_000, "showcase");
                com.reiko.cars.sale.DealershipBlockEntity lot = desk(player);
                lot.setOwner(dee);
                lot.setOffer(CarType.SEDAN, 8_000);
                lot.setOffer(CarType.HATCHBACK, 6_000);
                lot.setOffer(CarType.PICKUP_TRUCK, 9_000);
                Object[][] stock = {{CarType.SEDAN, 3.0, 0xC62828, 12_000L}, {CarType.SPORTS_CAR, 7.0, 0x1E1E22, 25_000L},
                        {CarType.PICKUP_TRUCK, 11.0, 0xF4F5F7, 9_500L}};
                for (Object[] each : stock) {
                    CarType type = (CarType) each[0];
                    spawn(level, type, (Double) each[1], 11.0, 160.0F, 0.6);
                    CarEntity car = car(level, type);
                    car.setOwner(dee);
                    car.setColor((Integer) each[2]);
                    car.setSalePrice((Long) each[3]);
                    car.setLocked(true);
                }
                spawn(level, CarType.HATCHBACK, -1.0, 11.0, 160.0F, 0.3);
                CarEntity mine = car(level, CarType.HATCHBACK);
                mine.setOwner(player);
                mine.setCondition(new CarCondition(0.6F, 0.9F, 0.5F, 0.7F, 0.8F));
                player.getInventory().clearContent();
                Purse.give(player, 50_000);
                player.setGameMode(GameType.SURVIVAL);
            });
        });
        // The lot, FOR SALE signs up.
        at(60, mc -> {
            mc.options.hideGui = true;
            aim(mc, 6.0, -58.5, 10.0, -3.0, 2.5, -8.5);
        });
        at(110, mc -> shot(mc, "72_dealer_lot"));
        // A customer at the desk: browse, buy.
        at(114, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.teleportTo(player.serverLevel(), 4.5, -60.0, 1.5, 0.0F, 30.0F);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                com.reiko.cars.sale.DealershipMenu.open(player, desk(player));
            });
        });
        at(135, mc -> shot(mc, "73_dealership_buy"));
        at(137, mc -> clickAt(mc, 97, 82));
        at(155, mc -> shot(mc, "74_buy_screen"));
        at(157, mc -> clickAt(mc, 139, 100));
        at(175, mc -> shot(mc, "75_bought"));
        // Trading in the worn hatchback.
        at(180, mc -> server(mc, player -> com.reiko.cars.sale.DealershipMenu.open(player, desk(player))));
        at(190, mc -> clickAt(mc, 103, 22));
        at(196, mc -> {
            for (int i = 0; i < 3; i++) {
                if (mc.player.containerMenu instanceof com.reiko.cars.sale.DealershipMenu menu && menu.carType() != CarType.HATCHBACK) {
                    clickAt(mc, 180, 33);
                }
            }
        });
        at(215, mc -> shot(mc, "76_trade_in"));
        at(217, mc -> clickAt(mc, 97, 82));
        at(235, mc -> shot(mc, "77_traded"));
        at(237, mc -> mc.player.closeContainer());
        // The dealer's side: the lot and the trade-in offers.
        at(240, mc -> server(mc, player -> {
            desk(player).setOwner(player);
            for (CarEntity car : player.serverLevel().getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(-20, -70, -20, 40, -40, 40),
                    car -> "Dee".equals(car.ownerName()))) {
                car.setOwner(player);
            }
            com.reiko.cars.sale.DealershipMenu.open(player, desk(player));
        }));
        at(260, mc -> shot(mc, "78_dealer_lot_tab"));
        at(262, mc -> clickAt(mc, 103, 22));
        at(280, mc -> shot(mc, "79_dealer_offers"));
        at(282, mc -> mc.player.closeContainer());
        // A For Sale Sign on a car of your own, anywhere.
        at(285, mc -> server(mc, player -> com.reiko.cars.sale.CarSaleMenu.open(player, car(player.serverLevel(), CarType.SEDAN))));
        at(305, mc -> shot(mc, "80_sale_sign"));
        at(310, mc -> mc.stop());
    }

    // ---- parking meters and toll gates ----

    private static final BlockPos[] METERS = {new BlockPos(0, -60, 2), new BlockPos(0, -60, 8), new BlockPos(0, -60, 14)};
    private static final BlockPos GATE = new BlockPos(9, -60, 24);
    private static final BlockPos BOOTH = new BlockPos(10, -60, 22);

    private static com.reiko.cars.parking.ParkingMeterBlockEntity meterAt(ServerPlayer player, int i) {
        return (com.reiko.cars.parking.ParkingMeterBlockEntity) player.serverLevel().getBlockEntity(METERS[i]);
    }

    private static void tollsScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                com.reiko.cars.config.CarsConfig.PARKING_GRACE.set(1); // tickets come quickly for the camera
                for (int x = -10; x <= 24; x++) {
                    for (int z = -10; z <= 34; z++) {
                        net.minecraft.world.level.block.Block ground = x <= 0 ? Blocks.LIGHT_GRAY_CONCRETE
                                : x <= 3 && (z == 5 || z == 11 || z == 17 || z == -1) ? Blocks.WHITE_CONCRETE
                                : x == 4 && Math.floorMod(z, 3) == 0 ? Blocks.WHITE_CONCRETE
                                : x == 10 && z < 21 && Math.floorMod(z, 3) != 2 ? Blocks.YELLOW_CONCRETE
                                : Blocks.GRAY_CONCRETE;
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ground.defaultBlockState());
                    }
                }
                ServerPlayer town = extraPlayer(level.getServer(), "Town");
                ServerPlayer dee = extraPlayer(level.getServer(), "Dee");
                for (BlockPos pos : METERS) {
                    level.setBlockAndUpdate(pos, ModBlocks.PARKING_METER.get().defaultBlockState()
                            .setValue(com.reiko.cars.parking.ParkingMeterBlock.FACING, Direction.WEST)); // fed from the sidewalk
                    ((com.reiko.cars.parking.ParkingMeterBlockEntity) level.getBlockEntity(pos)).setOwner(town);
                }
                // Dee's paid up at the first meter; the player's hatchback, at the second, isn't.
                spawn(level, CarType.SEDAN, 2.4, 2.5, 0.0F, 0.5);
                CarEntity dees = car(level, CarType.SEDAN);
                dees.setOwner(dee);
                dees.setColor(0xC62828);
                com.reiko.cars.parking.MeterService.pay(town, meterAt(player, 0), 60,
                        com.reiko.cars.parking.MeterService.cost(meterAt(player, 0), 60), com.reiko.economy.shop.Payment.cash());
                spawn(level, CarType.HATCHBACK, 2.4, 8.5, 0.0F, 0.5);
                car(level, CarType.HATCHBACK).setOwner(player);
                EconomyService.INSTANCE.deposit(level.getServer(), player.getUUID(), 20_000, "showcase");
                // The toll plaza down the road: Dee's gate and booth.
                BlockState gate = ModBlocks.TOLL_GATE.get().defaultBlockState().setValue(com.reiko.cars.toll.TollGateBlock.FACING, Direction.NORTH);
                level.setBlockAndUpdate(GATE, gate);
                gate.getBlock().setPlacedBy(level, GATE, gate, dee, ItemStack.EMPTY);
                level.setBlockAndUpdate(BOOTH, ModBlocks.TOLL_BOOTH.get().defaultBlockState()
                        .setValue(com.reiko.cars.toll.TollBoothBlock.FACING, Direction.WEST));
                com.reiko.cars.toll.TollBoothBlockEntity booth = (com.reiko.cars.toll.TollBoothBlockEntity) level.getBlockEntity(BOOTH);
                booth.setOwner(dee);
                booth.setToll(250);
                spawn(level, CarType.SPORTS_CAR, 7.0, 24.0 - 0.7 - CarType.SPORTS_CAR.length / 2.0, 0.0F, 0.6);
                CarEntity mine = car(level, CarType.SPORTS_CAR);
                mine.setOwner(player);
                mine.setColor(0x1E5AA8);
                player.getInventory().clearContent();
                Purse.give(player, 5_000);
            });
        });
        // The street: one meter paid, one EXPIRED, one free.
        at(70, mc -> {
            mc.options.hideGui = true;
            aim(mc, 0.5, -58.8, 8.5, -6.5, 3.0, 0.0);
        });
        at(120, mc -> shot(mc, "81_parking_street"));
        at(122, mc -> aim(mc, 0.5, -58.8, 8.5, -2.0, 0.3, 1.1));
        at(160, mc -> shot(mc, "82_meter_expired"));
        // The ticket in chat, from the sidewalk; then the meter's screen.
        at(162, mc -> {
            mc.options.hideGui = false;
            mc.player.getInventory().selected = 8;
            server(mc, player -> player.getInventory().selected = 8);
            aim(mc, 0.5, -58.8, 8.5, -3.0, 0.8, -1.5);
        });
        at(190, mc -> shot(mc, "83_ticket"));
        at(192, mc -> server(mc, player -> com.reiko.cars.parking.ParkingMeterMenu.open(player, meterAt(player, 1))));
        at(215, mc -> shot(mc, "84_meter_pay"));
        at(217, mc -> clickAt(mc, 140, 130));
        at(240, mc -> shot(mc, "85_meter_paid"));
        at(242, mc -> mc.player.closeContainer());
        // An owner's meter: the Settings tab.
        at(245, mc -> server(mc, player -> {
            meterAt(player, 2).setOwner(player);
            com.reiko.cars.parking.ParkingMeterMenu.open(player, meterAt(player, 2));
        }));
        at(262, mc -> clickAt(mc, 100, 22));
        at(280, mc -> shot(mc, "86_meter_settings"));
        at(282, mc -> mc.player.closeContainer());
        // The toll plaza, the sports car pulled up to the closed gate.
        at(285, mc -> {
            mc.options.hideGui = true;
            aim(mc, 7.5, -59.0, 23.0, 7.0, 3.5, -5.5);
        });
        at(335, mc -> shot(mc, "87_toll_plaza"));
        at(337, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(car(player.serverLevel(), CarType.SPORTS_CAR), true);
            });
        });
        at(365, mc -> shot(mc, "88_toll_hint"));
        at(367, mc -> server(mc, player -> com.reiko.cars.toll.TollService.use(player, car(player.serverLevel(), CarType.SPORTS_CAR))));
        at(390, mc -> shot(mc, "89_toll_pay"));
        at(392, mc -> clickAt(mc, 140, 76));
        at(396, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(420, mc -> shot(mc, "90_toll_paid"));
        at(422, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            server(mc, player -> player.stopRiding());
        });
        at(426, mc -> aim(mc, 7.0, -58.5, 24.0, 8.5, 3.0, 7.0));
        at(455, mc -> shot(mc, "91_gate_up"));
        // The booth's own screen, for its owner.
        at(457, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                com.reiko.cars.toll.TollBoothBlockEntity booth = (com.reiko.cars.toll.TollBoothBlockEntity) player.serverLevel().getBlockEntity(BOOTH);
                booth.setOwner(player);
                player.teleportTo(player.serverLevel(), 12.5, -60.0, 22.5, 90.0F, 20.0F);
                com.reiko.cars.toll.TollBoothMenu.open(player, booth);
            });
        });
        at(480, mc -> shot(mc, "92_toll_booth"));
        at(482, mc -> mc.player.closeContainer());
        at(485, mc -> server(mc, player -> {
            give(player, ModItems.PARKING_METER.get(), 1);
            give(player, ModItems.TOLL_BOOTH.get(), 1);
            give(player, ModItems.TOLL_GATE.get(), 1);
        }));
        at(505, mc -> shot(mc, "93_items"));
        at(510, mc -> mc.stop());
    }

    // ---- insurance and the job board ----

    private static final BlockPos OFFICE = new BlockPos(2, -60, 6);
    private static final BlockPos CLAIM_BENCH = new BlockPos(11, -60, 7);
    private static final BlockPos JOB_BOARD = new BlockPos(-3, -60, 6);

    private static com.reiko.cars.insurance.InsuranceOfficeBlockEntity office(ServerPlayer player) {
        return (com.reiko.cars.insurance.InsuranceOfficeBlockEntity) player.serverLevel().getBlockEntity(OFFICE);
    }

    private static void insuranceScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                for (int x = -10; x <= 20; x++) {
                    for (int z = -10; z <= 20; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), (z >= 5 && x >= -6 ? Blocks.SMOOTH_STONE : Blocks.GRASS_BLOCK).defaultBlockState());
                    }
                }
                ServerPlayer ivy = extraPlayer(level.getServer(), "Ivy");
                ServerPlayer mo = extraPlayer(level.getServer(), "Mo");
                EconomyService.INSTANCE.deposit(level.getServer(), ivy.getUUID(), 100_000, "showcase");
                level.setBlockAndUpdate(OFFICE, ModBlocks.INSURANCE_OFFICE.get().defaultBlockState()
                        .setValue(com.reiko.cars.insurance.InsuranceOfficeBlock.FACING, Direction.NORTH));
                office(player).setOwner(ivy);
                level.setBlockAndUpdate(CLAIM_BENCH, ModBlocks.REPAIR_BENCH.get().defaultBlockState().setValue(RepairBenchBlock.FACING, Direction.WEST));
                com.reiko.cars.repair.RepairBenchBlockEntity bench = (com.reiko.cars.repair.RepairBenchBlockEntity) level.getBlockEntity(CLAIM_BENCH);
                bench.setOwner(mo);
                for (CarCondition.Part part : CarCondition.Part.values()) {
                    bench.setPrice(part, 2000);
                }
                bench.stock().insertItem(CarCondition.Part.BODY.ordinal(), new ItemStack(ModItems.BODY_PANEL.get(), 32), false);
                level.setBlockAndUpdate(JOB_BOARD, net.minecraft.core.registries.BuiltInRegistries.BLOCK
                        .get(ResourceLocation.fromNamespaceAndPath("reikoeconomy", "job_board")).defaultBlockState());
                spawn(level, CarType.SEDAN, 7.5, 7.5, 90.0F, 0.6);
                CarEntity mine = car(level, CarType.SEDAN);
                mine.setOwner(player);
                mine.setColor(0xC62828);
                mine.setCondition(new CarCondition(0.9F, 0.9F, 0.8F, 0.8F, 0.35F));
                player.getInventory().clearContent();
                Purse.give(player, 20_000);
                player.getInventory().selected = 8;
            });
        });
        // The office, the car out front.
        at(60, mc -> {
            mc.options.hideGui = true;
            mc.player.getInventory().selected = 8;
            aim(mc, 5.0, -59.4, 6.5, -1.5, 1.8, -4.8);
        });
        at(110, mc -> shot(mc, "94_insurance_office"));
        // Insuring the car.
        at(112, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.teleportTo(player.serverLevel(), 2.5, -60.0, 3.5, 0.0F, 30.0F);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                com.reiko.cars.insurance.InsuranceMenu.open(player, office(player));
            });
        });
        at(135, mc -> shot(mc, "95_insure_screen"));
        at(137, mc -> clickAt(mc, 140, 136));
        at(155, mc -> shot(mc, "96_insured"));
        at(157, mc -> mc.player.closeContainer());
        // The crash damage, paid for at Mo's bench and claimed back.
        at(160, mc -> server(mc, player -> com.reiko.cars.repair.RepairBenchMenu.open(player,
                (com.reiko.cars.repair.RepairBenchBlockEntity) player.serverLevel().getBlockEntity(CLAIM_BENCH))));
        at(178, mc -> clickAt(mc, 158, 110));
        at(180, mc -> hoverOn(mc, -60, 10));
        at(195, mc -> shot(mc, "97_bench_insured"));
        at(197, mc -> clickAt(mc, 140, 177));
        at(215, mc -> shot(mc, "98_claim_paid"));
        at(217, mc -> mc.player.closeContainer());
        at(222, mc -> shot(mc, "99_claim_chat"));
        // The insurer's side.
        at(225, mc -> server(mc, player -> {
            office(player).setOwner(player);
            com.reiko.cars.insurance.InsuranceMenu.open(player, office(player));
        }));
        at(245, mc -> shot(mc, "100_insurer_settings"));
        at(247, mc -> mc.player.closeContainer());
        // The job board, with the car jobs.
        at(250, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            for (String job : new String[] {"driver", "mechanic", "trucker"}) {
                com.reiko.economy.jobs.JobService.join(player, ReikoCars.id(job));
            }
            BlockState board = player.serverLevel().getBlockState(JOB_BOARD);
            board.useWithoutItem(player.serverLevel(), player, new net.minecraft.world.phys.BlockHitResult(JOB_BOARD.getCenter(), Direction.SOUTH, JOB_BOARD, false));
        }));
        at(268, mc -> {
            if (mc.screen != null) {
                for (int i = 0; i < 4; i++) {
                    mc.screen.mouseScrolled(0, 0, 0, -1);
                }
            }
        });
        at(272, mc -> hoverOn(mc, 70, 18 + 2 * 26 + 12));
        at(290, mc -> shot(mc, "101_car_jobs"));
        at(292, mc -> clickAt(mc, 120, 10));
        at(296, mc -> hoverOn(mc, 300, 300));
        at(312, mc -> shot(mc, "102_car_contracts"));
        at(314, mc -> mc.player.closeContainer());
        at(316, mc -> server(mc, player -> give(player, ModItems.INSURANCE_OFFICE.get(), 1)));
        at(335, mc -> shot(mc, "103_office_item"));
        at(340, mc -> mc.stop());
    }

    // ---- the work vehicles: ./gradlew runClient -Pshowcase=work ----

    private static void tile(ServerLevel level, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                level.setBlockAndUpdate(new BlockPos(x, -61, z), ((x + z) & 1) == 0
                        ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
    }

    private static void workScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -14, -10, 30, 26);
                spawn(level, CarType.POLICE_CAR, 0.5, 0.5, 0.0F, 0.7);
                spawn(level, CarType.AMBULANCE, 5.5, 0.5, 0.0F, 0.7);
                car(level, CarType.POLICE_CAR).setSiren(true);
                car(level, CarType.AMBULANCE).setSiren(true);
                spawn(level, CarType.DUMP_TRUCK, 16.5, 0.5, 0.0F, 0.7);
                CarEntity dump = car(level, CarType.DUMP_TRUCK);
                for (int i = 0; i < 6; i++) {
                    dump.bed().addItem(new ItemStack(i % 2 == 0 ? Blocks.DIRT : Blocks.GRAVEL, 64));
                }
                spawn(level, CarType.GARBAGE_TRUCK, 0.5, 16.5, 0.0F, 0.7);
                for (BlockPos can : new BlockPos[] {new BlockPos(2, -60, 12), new BlockPos(-2, -60, 12)}) {
                    level.setBlockAndUpdate(can, ModBlocks.TRASH_CAN.get().defaultBlockState()
                            .setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.WEST));
                    ((com.reiko.cars.garbage.TrashCanBlockEntity) level.getBlockEntity(can)).setItem(0, new ItemStack(net.minecraft.world.item.Items.ROTTEN_FLESH, 12));
                }
                ServerPlayer ivy = extraPlayer(level.getServer(), "Ivy");
                spawn(level, CarType.ICE_CREAM_TRUCK, 10.5, 16.5, 0.0F, 0.7);
                CarEntity truck = car(level, CarType.ICE_CREAM_TRUCK);
                truck.setOwner(ivy);
                truck.bed().addItem(new ItemStack(ModItems.VANILLA_ICE_CREAM.get(), 16));
                truck.bed().addItem(new ItemStack(ModItems.CHOCOLATE_ICE_CREAM.get(), 12));
                truck.bed().addItem(new ItemStack(ModItems.STRAWBERRY_ICE_CREAM.get(), 9));
                truck.shopPrices().put(ModItems.VANILLA_ICE_CREAM.get(), 200L);
                truck.shopPrices().put(ModItems.CHOCOLATE_ICE_CREAM.get(), 250L);
                truck.shopPrices().put(ModItems.STRAWBERRY_ICE_CREAM.get(), 225L);
                spawn(level, CarType.CEMENT_MIXER, 22.5, 16.5, 0.0F, 0.7);
                CarEntity mixer = car(level, CarType.CEMENT_MIXER);
                mixer.bed().addItem(new ItemStack(Blocks.LIGHT_GRAY_CONCRETE_POWDER, 24));
                mixer.bed().addItem(new ItemStack(Blocks.YELLOW_CONCRETE_POWDER, 16));
                player.getInventory().clearContent();
                Purse.give(player, 20_000);
            });
        });
        // Lights and sirens, by day and by night.
        at(60, mc -> aim(mc, 3.0, -59.2, 0.5, 3.4, 1.5, 6.0));
        at(100, mc -> shot(mc, "104_lights_a"));
        at(104, mc -> shot(mc, "105_lights_b"));
        at(106, mc -> server(mc, player -> player.serverLevel().setDayTime(18000)));
        at(130, mc -> shot(mc, "106_lights_night_a"));
        at(134, mc -> shot(mc, "107_lights_night_b"));
        at(136, mc -> server(mc, player -> player.serverLevel().setDayTime(6000)));
        // The dump truck tips its load.
        at(140, mc -> {
            aim(mc, 16.5, -58.5, 0.0, 9.5, 2.5, -3.0);
            server(mc, player -> car(player.serverLevel(), CarType.DUMP_TRUCK).setTipStart(player.serverLevel().getGameTime()));
        });
        at(140 + 30, mc -> shot(mc, "108_dump_tipping"));
        at(140 + 62, mc -> shot(mc, "109_dump_up"));
        at(140 + 64, mc -> aim(mc, 16.5, -59.0, -2.5, 4.5, 2.6, -5.5));
        at(140 + 100, mc -> shot(mc, "110_dump_load"));
        // The garbage truck at the cans.
        at(260, mc -> aim(mc, 0.5, -59.2, 12.5, -4.5, 2.6, -4.5));
        at(290, mc -> shot(mc, "111_garbage_cans"));
        at(292, mc -> server(mc, player -> {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.startRiding(car(player.serverLevel(), CarType.GARBAGE_TRUCK), true);
        }));
        at(296, mc -> mc.options.hideGui = false);
        at(320, mc -> shot(mc, "112_garbage_hud"));
        at(322, mc -> server(mc, com.reiko.cars.trailer.Hitching::use));
        at(330, mc -> shot(mc, "113_garbage_collected"));
        // The police car's siren key.
        at(335, mc -> server(mc, player -> {
            player.stopRiding();
            player.startRiding(car(player.serverLevel(), CarType.POLICE_CAR), true);
        }));
        at(360, mc -> shot(mc, "114_police_hud"));
        // The ice cream truck's shop.
        at(365, mc -> server(mc, player -> {
            player.stopRiding();
            player.teleportTo(player.serverLevel(), 13.0, -60.0, 16.5, 90.0F, 10.0F);
            com.reiko.cars.icecream.IceCreamMenu.open(player, car(player.serverLevel(), CarType.ICE_CREAM_TRUCK));
        }));
        at(385, mc -> shot(mc, "115_ice_cream_shop"));
        at(387, mc -> clickAt(mc, 180, 27));
        at(395, mc -> clickAt(mc, 180, 27));
        at(405, mc -> clickAt(mc, 140, 116));
        at(412, mc -> hoverOn(mc, 300, 300));
        at(425, mc -> shot(mc, "116_ice_cream_bought"));
        at(427, mc -> mc.player.closeContainer());
        at(430, mc -> server(mc, player -> {
            car(player.serverLevel(), CarType.ICE_CREAM_TRUCK).setOwner(player);
            com.reiko.cars.icecream.IceCreamMenu.open(player, car(player.serverLevel(), CarType.ICE_CREAM_TRUCK));
        }));
        at(450, mc -> shot(mc, "117_ice_cream_owner"));
        at(452, mc -> mc.player.closeContainer());
        at(455, mc -> {
            mc.options.hideGui = true;
            aim(mc, 10.5, -58.8, 16.5, 5.0, 1.2, 3.0);
        });
        at(480, mc -> shot(mc, "118_ice_cream_hatch"));
        // The mixer, with someone driving it: the drum turns and the powder sets; then it pours.
        at(482, mc -> server(mc, player -> {
            ServerPlayer mo = extraPlayer(player.server, "Mo");
            CarEntity mixer = car(player.serverLevel(), CarType.CEMENT_MIXER);
            mo.teleportTo(player.serverLevel(), mixer.getX(), mixer.getY(), mixer.getZ(), 0.0F, 0.0F);
            mo.startRiding(mixer, true);
        }));
        at(485, mc -> aim(mc, 22.5, -58.5, 17.5, 8.0, 2.0, 1.0));
        at(520, mc -> shot(mc, "119_mixer_turning_a"));
        at(527, mc -> shot(mc, "120_mixer_turning_b"));
        at(530, mc -> server(mc, player -> {
            CarEntity mixer = car(player.serverLevel(), CarType.CEMENT_MIXER);
            ReikoCars.LOGGER.info("Showcase mixer drum: {} light gray concrete, {} powder left", mixer.bed().countItem(Blocks.LIGHT_GRAY_CONCRETE.asItem()),
                    mixer.bed().countItem(Blocks.LIGHT_GRAY_CONCRETE_POWDER.asItem()) + mixer.bed().countItem(Blocks.YELLOW_CONCRETE_POWDER.asItem()));
            com.reiko.cars.car.WorkVehicles.pour((ServerPlayer) mixer.getControllingPassenger(), mixer);
        }));
        at(532, mc -> aim(mc, 22.5, -59.0, 12.0, 6.0, 3.0, -6.0));
        at(560, mc -> shot(mc, "121_mixer_poured"));
        // The new items.
        at(565, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.getInventory().clearContent();
                give(player, ModItems.VANILLA_ICE_CREAM.get(), 3);
                give(player, ModItems.CHOCOLATE_ICE_CREAM.get(), 3);
                give(player, ModItems.STRAWBERRY_ICE_CREAM.get(), 3);
                give(player, ModItems.TRASH_CAN.get(), 1);
                for (CarType type : new CarType[] {CarType.POLICE_CAR, CarType.AMBULANCE, CarType.GARBAGE_TRUCK, CarType.ICE_CREAM_TRUCK, CarType.DUMP_TRUCK}) {
                    give(player, ModItems.car(type), 1);
                }
            });
        });
        at(585, mc -> shot(mc, "122_items"));
        at(590, mc -> mc.stop());
    }

    // ---- turn signals, hazards and the alarm: ./gradlew runClient -Pshowcase=signals ----

    /** The back of the semi's trailer, along z. */
    private static double trailerZ(Minecraft minecraft) {
        TrailerEntity trailer = minecraft.level.getEntitiesOfClass(TrailerEntity.class, new net.minecraft.world.phys.AABB(10, -70, -30, 30, -50, 20)).getFirst();
        return trailer.getZ() - trailer.trailerType().length / 2.0;
    }

    private static void signalsScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -16, -24, 40, 34);
                // Two rows with their hazards on, facing south.
                CarType[][] rows = {{CarType.SEDAN, CarType.MUSCLE_CAR, CarType.PICKUP_TRUCK}, {CarType.DELIVERY_VAN, CarType.CRUISER, CarType.SCOOTER}};
                for (int row = 0; row < rows.length; row++) {
                    for (int i = 0; i < rows[row].length; i++) {
                        spawn(level, rows[row][i], 0.5 + i * 4.0, 0.5 + row * 12.0, 0.0F, 0.6);
                        car(level, rows[row][i]).setSignal(com.reiko.cars.car.CarSignals.HAZARDS);
                    }
                }
                // A semi and trailer signalling right, and a hatchback signalling left.
                spawn(level, CarType.SEMI_TRUCK, 20.5, 6.5, 0.0F, 0.6);
                CarEntity semi = car(level, CarType.SEMI_TRUCK);
                behind(level, TrailerType.BOX_TRAILER, semi, 0.0F).startRiding(semi, true);
                semi.setSignal(com.reiko.cars.car.CarSignals.RIGHT);
                spawn(level, CarType.HATCHBACK, 30.5, 14.5, 0.0F, 0.6);
                car(level, CarType.HATCHBACK).setSignal(com.reiko.cars.car.CarSignals.LEFT);
                // A sports car for the alarm.
                spawn(level, CarType.SPORTS_CAR, 4.5, 24.5, 0.0F, 0.6);
                player.getInventory().clearContent();
            });
        });
        at(60, mc -> aim(mc, 4.5, -59.3, 0.5, 1.0, 1.6, 6.0));
        at(100, mc -> shot(mc, "123_hazards_front_a"));
        at(108, mc -> shot(mc, "124_hazards_front_b"));
        at(110, mc -> aim(mc, 4.5, -59.3, 0.5, -1.0, 1.6, -6.0));
        at(140, mc -> shot(mc, "125_hazards_rear_a"));
        at(148, mc -> shot(mc, "126_hazards_rear_b"));
        at(150, mc -> aim(mc, 4.5, -59.4, 12.5, -0.6, 1.3, -4.8));
        at(180, mc -> shot(mc, "127_hazards_bikes_a"));
        at(188, mc -> shot(mc, "128_hazards_bikes_b"));
        at(190, mc -> aim(mc, 20.5, -59.0, trailerZ(mc), -2.5, 1.8, -5.5));
        at(220, mc -> shot(mc, "129_semi_right_a"));
        at(228, mc -> shot(mc, "130_semi_right_b"));
        at(230, mc -> aim(mc, 30.5, -59.4, 14.5, 2.5, 1.4, -4.0));
        at(260, mc -> shot(mc, "131_hatchback_left_a"));
        at(268, mc -> shot(mc, "132_hatchback_left_b"));
        at(270, mc -> server(mc, player -> player.serverLevel().setDayTime(18000)));
        at(295, mc -> shot(mc, "133_hatchback_night_a"));
        at(303, mc -> shot(mc, "134_hatchback_night_b"));
        at(305, mc -> aim(mc, 4.5, -59.3, 0.5, -1.0, 1.6, -6.0));
        at(335, mc -> shot(mc, "135_hazards_night_a"));
        at(343, mc -> shot(mc, "136_hazards_night_b"));
        at(345, mc -> server(mc, player -> player.serverLevel().setDayTime(6000)));
        // Driving with the left signal on: the dashboard arrow.
        at(350, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(car(player.serverLevel(), CarType.HATCHBACK), true);
            });
        });
        at(375, mc -> shot(mc, "137_dash_left_a"));
        at(383, mc -> shot(mc, "138_dash_left_b"));
        // The alarm: the player's locked sports car, and Mo trying its door.
        at(386, mc -> server(mc, player -> {
            player.stopRiding();
            ServerPlayer mo = extraPlayer(player.server, "Mo");
            CarEntity sports = car(player.serverLevel(), CarType.SPORTS_CAR);
            sports.setOwner(player);
            sports.setLocked(true);
            mo.teleportTo(player.serverLevel(), sports.getX() + 2.0, sports.getY(), sports.getZ(), 0.0F, 0.0F);
            sports.interact(mo, net.minecraft.world.InteractionHand.MAIN_HAND);
        }));
        at(390, mc -> aim(mc, 4.5, -59.4, 24.5, 2.5, 1.5, 3.5));
        at(415, mc -> shot(mc, "139_alarm_a"));
        at(423, mc -> shot(mc, "140_alarm_b"));
        at(425, mc -> server(mc, player -> car(player.serverLevel(), CarType.SPORTS_CAR).toggleLock(player)));
        at(440, mc -> shot(mc, "141_alarm_off"));
        at(445, mc -> mc.stop());
    }

    // ---- roads, traffic lights, signs and lamps: ./gradlew runClient -Pshowcase=roads ----

    private static void paint(ServerLevel level, int x, int z, com.reiko.cars.road.RoadMarking marking, Direction facing) {
        level.setBlockAndUpdate(new BlockPos(x, -61, z), ModBlocks.ASPHALT.get().defaultBlockState()
                .setValue(com.reiko.cars.road.Asphalt.MARKING, marking).setValue(com.reiko.cars.road.Asphalt.FACING, facing));
    }

    private static void post(ServerLevel level, int x, int z, int poles, BlockState top) {
        for (int y = 0; y < poles; y++) {
            level.setBlockAndUpdate(new BlockPos(x, -60 + y, z), ModBlocks.STREET_POLE.get().defaultBlockState());
        }
        level.setBlockAndUpdate(new BlockPos(x, -60 + poles, z), top);
    }

    /** A crossing of two five-wide roads at the origin, with lights, signs and lamps. */
    private static void crossing(ServerLevel level, ServerPlayer owner) {
        for (int x = -30; x <= 30; x++) {
            for (int z = -30; z <= 30; z++) {
                level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.GRASS_BLOCK.defaultBlockState());
                for (int y = -60; y <= -50; y++) {
                    level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
        com.reiko.cars.road.RoadMarking none = com.reiko.cars.road.RoadMarking.NONE;
        for (int d = -24; d <= 24; d++) {
            for (int w = -2; w <= 2; w++) {
                paint(level, w, d, none, Direction.NORTH);
                paint(level, d, w, none, Direction.NORTH);
            }
            if (Math.abs(d) > 4) {
                // the north-south road: double yellow down the middle, edge lines
                paint(level, 0, d, com.reiko.cars.road.RoadMarking.CENTER_SOLID, Direction.NORTH);
                paint(level, -2, d, com.reiko.cars.road.RoadMarking.EDGE, Direction.NORTH);
                paint(level, 2, d, com.reiko.cars.road.RoadMarking.EDGE, Direction.SOUTH);
                // the east-west road: a dashed center line
                paint(level, d, 0, com.reiko.cars.road.RoadMarking.CENTER_DASHED, Direction.EAST);
                paint(level, d, -2, com.reiko.cars.road.RoadMarking.EDGE, Direction.EAST);
                paint(level, d, 2, com.reiko.cars.road.RoadMarking.EDGE, Direction.WEST);
            }
        }
        for (int w = -2; w <= 2; w++) {
            // crosswalks on all four sides
            paint(level, w, 3, com.reiko.cars.road.RoadMarking.CROSSWALK, Direction.EAST);
            paint(level, w, -3, com.reiko.cars.road.RoadMarking.CROSSWALK, Direction.EAST);
            paint(level, 3, w, com.reiko.cars.road.RoadMarking.CROSSWALK, Direction.NORTH);
            paint(level, -3, w, com.reiko.cars.road.RoadMarking.CROSSWALK, Direction.NORTH);
        }
        for (int lane : new int[] {1, 2}) {
            paint(level, lane, 4, com.reiko.cars.road.RoadMarking.STOP_LINE, Direction.NORTH);
            paint(level, -lane, -4, com.reiko.cars.road.RoadMarking.STOP_LINE, Direction.SOUTH);
            paint(level, -4, lane, com.reiko.cars.road.RoadMarking.STOP_LINE, Direction.EAST);
            paint(level, 4, -lane, com.reiko.cars.road.RoadMarking.STOP_LINE, Direction.WEST);
        }
        paint(level, 1, 7, com.reiko.cars.road.RoadMarking.ARROW_LEFT, Direction.NORTH);
        paint(level, 2, 7, com.reiko.cars.road.RoadMarking.ARROW_STRAIGHT, Direction.NORTH);
        paint(level, 0, 4, com.reiko.cars.road.RoadMarking.CENTER_SOLID, Direction.NORTH);
        // lights on the near right corners, facing the traffic coming up to them
        BlockState light = ModBlocks.TRAFFIC_LIGHT.get().defaultBlockState();
        post(level, 3, 4, 2, light.setValue(com.reiko.cars.traffic.TrafficLightBlock.FACING, Direction.SOUTH));
        post(level, -3, -4, 2, light.setValue(com.reiko.cars.traffic.TrafficLightBlock.FACING, Direction.NORTH));
        post(level, -4, 3, 2, light.setValue(com.reiko.cars.traffic.TrafficLightBlock.FACING, Direction.WEST));
        post(level, 4, -3, 2, light.setValue(com.reiko.cars.traffic.TrafficLightBlock.FACING, Direction.EAST));
        for (BlockPos p : new BlockPos[] {new BlockPos(3, -58, 4), new BlockPos(-3, -58, -4), new BlockPos(-4, -58, 3), new BlockPos(4, -58, -3)}) {
            if (level.getBlockEntity(p) instanceof com.reiko.cars.traffic.TrafficLightBlockEntity be) {
                be.setOwner(owner);
            }
        }
        // street lamps down the north-south road, their arms over it
        BlockState lamp = ModBlocks.STREET_LAMP.get().defaultBlockState();
        for (int z : new int[] {-16, -8, 10, 18}) {
            post(level, 4, z, 3, lamp.setValue(com.reiko.cars.road.StreetLampBlock.FACING, Direction.WEST));
            post(level, -4, z + 4, 3, lamp.setValue(com.reiko.cars.road.StreetLampBlock.FACING, Direction.EAST));
        }
        // a speed limit sign for northbound traffic, and a stop sign on a side road
        post(level, 3, 13, 1, ModBlocks.SPEED_SIGN.get().defaultBlockState().setValue(com.reiko.cars.traffic.SpeedSignBlock.FACING, Direction.SOUTH));
        if (level.getBlockEntity(new BlockPos(3, -59, 13)) instanceof com.reiko.cars.traffic.SpeedSignBlockEntity sign) {
            sign.setOwner(owner);
            sign.setLimit(30, false);
        }
        for (int x = 2; x <= 16; x++) {
            for (int w = 9; w <= 11; w++) {
                paint(level, x, w, none, Direction.NORTH);
            }
        }
        post(level, 5, 12, 1, ModBlocks.STOP_SIGN.get().defaultBlockState().setValue(com.reiko.cars.road.StopSignBlock.FACING, Direction.EAST));
        paint(level, 5, 10, com.reiko.cars.road.RoadMarking.STOP_LINE, Direction.WEST);
        paint(level, 5, 11, com.reiko.cars.road.RoadMarking.STOP_LINE, Direction.WEST);
    }

    private static void roadsScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                crossing(level, player);
                spawn(level, CarType.SEDAN, 1.5, 7.0, 180.0F, 0.6); // northbound, waiting at the light
                spawn(level, CarType.CITY_BUS, -10.0, 1.5, -90.0F, 0.6); // eastbound
                spawn(level, CarType.TAXI, -1.5, -12.0, 0.0F, 0.6); // southbound
                player.getInventory().clearContent();
            });
        });
        at(60, mc -> look(mc, 14.0, -46.0, 20.0, 145.0F, 38.0F));
        at(100, mc -> shot(mc, "142_crossing_a"));
        // Half a cycle later the other road has the green.
        at(104, mc -> aim(mc, 3.5, -57.5, 4.5, 2.0, 0.6, 3.5));
        at(130, mc -> {
            shot(mc, "143_light_a");
            ReikoCars.LOGGER.info("Showcase light: {} at {} (clock {})", mc.level.getBlockState(new BlockPos(3, -58, 4)), mc.level.getGameTime(),
                    com.reiko.cars.traffic.TrafficLightBlock.signal(mc.level, mc.level.getBlockState(new BlockPos(3, -58, 4))));
        });
        at(130 + 300, mc -> {
            shot(mc, "144_light_b");
            ReikoCars.LOGGER.info("Showcase light: {} at {} (clock {})", mc.level.getBlockState(new BlockPos(3, -58, 4)), mc.level.getGameTime(),
                    com.reiko.cars.traffic.TrafficLightBlock.signal(mc.level, mc.level.getBlockState(new BlockPos(3, -58, 4))));
        });
        at(130 + 304, mc -> look(mc, 14.0, -46.0, 20.0, 145.0F, 38.0F));
        at(130 + 330, mc -> shot(mc, "145_crossing_b"));
        // Signs, close up.
        at(545, mc -> aim(mc, 3.5, -58.6, 13.5, 0.4, 0.3, 3.2));
        at(570, mc -> shot(mc, "146_speed_sign"));
        at(572, mc -> aim(mc, 5.5, -58.6, 12.5, 2.8, 0.3, 0.6));
        at(595, mc -> shot(mc, "147_stop_sign"));
        at(597, mc -> aim(mc, 2.0, -59.6, 7.0, 0.0, 6.0, 3.0));
        at(620, mc -> shot(mc, "148_markings"));
        // Night: the street lamps come on.
        at(622, mc -> server(mc, player -> player.serverLevel().setDayTime(18000)));
        at(624, mc -> look(mc, 8.0, -54.0, 26.0, 160.0F, 15.0F));
        at(675, mc -> shot(mc, "149_night"));
        at(677, mc -> server(mc, player -> player.serverLevel().setDayTime(6000)));
        // A red-light camera: Mo drives the player's taxi past a red light owned by Ivy.
        at(680, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                ServerPlayer ivy = extraPlayer(player.server, "Ivy");
                ServerPlayer mo = extraPlayer(player.server, "Mo");
                BlockPos lightPos = new BlockPos(-3, -58, -4);
                level.setBlockAndUpdate(lightPos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
                if (level.getBlockEntity(lightPos) instanceof com.reiko.cars.traffic.TrafficLightBlockEntity be) {
                    be.setOwner(ivy);
                }
                CarEntity taxi = car(level, CarType.TAXI);
                taxi.setOwner(player);
                mo.teleportTo(level, taxi.getX(), taxi.getY(), taxi.getZ(), 0.0F, 0.0F);
                mo.startRiding(taxi, true);
                net.minecraft.world.phys.Vec3 from = new net.minecraft.world.phys.Vec3(-1.5, -60.0, -6.0);
                net.minecraft.world.phys.Vec3 to = new net.minecraft.world.phys.Vec3(-1.5, -60.0, -3.0);
                taxi.moveTo(to.x, to.y, to.z, 0.0F, 0.0F);
                com.reiko.cars.traffic.TrafficCameras.check(taxi, from, to, 0.6);
            });
            aim(mc, -1.5, -59.0, -5.0, 3.0, 2.0, -5.0);
        });
        at(706, mc -> shot(mc, "150_red_light_ticket"));
        // The owner's screen for the speed sign.
        at(708, mc -> server(mc, player -> {
            player.teleportTo(player.serverLevel(), 3.5, -60.0, 16.0, 180.0F, 0.0F);
            if (player.serverLevel().getBlockEntity(new BlockPos(3, -59, 13)) instanceof com.reiko.cars.traffic.SpeedSignBlockEntity sign) {
                com.reiko.cars.traffic.RoadSignMenu.open(player, sign);
            }
        }));
        at(730, mc -> shot(mc, "151_speed_sign_screen"));
        at(732, mc -> mc.player.closeContainer());
        at(735, mc -> server(mc, player -> {
            player.getInventory().clearContent();
            give(player, ModItems.ASPHALT.get(), 64);
            give(player, ModItems.ASPHALT_SLAB.get(), 64);
            give(player, ModItems.ASPHALT_STAIRS.get(), 64);
            give(player, ModItems.ROAD_PAINT.get(), 1);
            give(player, ModItems.STREET_POLE.get(), 16);
            give(player, ModItems.TRAFFIC_LIGHT.get(), 4);
            give(player, ModItems.STOP_SIGN.get(), 4);
            give(player, ModItems.SPEED_SIGN.get(), 4);
            give(player, ModItems.STREET_LAMP.get(), 8);
        }));
        at(755, mc -> shot(mc, "152_items"));
        at(760, mc -> mc.stop());
    }

    // ---- the car radio: ./gradlew runClient -Pshowcase=radio ----

    private static void radioButton(Minecraft minecraft, int button) {
        if (minecraft.player.containerMenu instanceof com.reiko.cars.radio.RadioMenu menu) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
    }

    private static void radioScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -10, -10, 10, 10);
                spawn(level, CarType.CONVERTIBLE, 0.5, 0.5, 0.0F, 0.6);
                spawn(level, CarType.SEDAN, 8.5, 0.5, 0.0F, 0.6);
                player.getInventory().clearContent();
                give(player, net.minecraft.world.item.Items.MUSIC_DISC_CAT, 1);
                give(player, net.minecraft.world.item.Items.MUSIC_DISC_PIGSTEP, 1);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(car(level, CarType.CONVERTIBLE), true);
            });
        });
        at(50, mc -> server(mc, player -> com.reiko.cars.radio.RadioMenu.open(player, car(player.serverLevel(), CarType.CONVERTIBLE))));
        at(70, mc -> shot(mc, "153_radio_off"));
        at(72, mc -> {
            radioButton(mc, com.reiko.cars.radio.CarRadio.BUTTON_SOURCE);
            ReikoCars.LOGGER.info("Showcase radio tuned to Neon FM at game time {}: {}", mc.level.getGameTime(),
                    com.reiko.cars.radio.RadioStation.NEON.at(mc.level.getGameTime()));
        });
        at(76, mc -> { for (int i = 0; i < 3; i++) radioButton(mc, com.reiko.cars.radio.CarRadio.BUTTON_LOUDER); });
        at(100, mc -> shot(mc, "154_radio_neon"));
        at(500, mc -> radioButton(mc, com.reiko.cars.radio.CarRadio.BUTTON_SOURCE + 1));
        at(330, mc -> shot(mc, "155_radio_chill"));
        // a disc: shift-click Cat into the slot, then DISC
        at(332, mc -> {
            if (mc.player.containerMenu instanceof com.reiko.cars.radio.RadioMenu menu) {
                for (int i = 1; i < menu.slots.size(); i++) {
                    if (menu.getSlot(i).getItem().is(net.minecraft.world.item.Items.MUSIC_DISC_CAT)) {
                        mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, mc.player);
                    }
                }
            }
        });
        at(336, mc -> radioButton(mc, com.reiko.cars.radio.CarRadio.BUTTON_SOURCE + com.reiko.cars.radio.CarRadio.DISC));
        at(360, mc -> shot(mc, "156_radio_disc"));
        at(362, mc -> radioButton(mc, com.reiko.cars.radio.CarRadio.BUTTON_SOURCE + 2));
        at(365, mc -> mc.player.closeContainer());
        at(400, mc -> shot(mc, "157_radio_now_playing"));
        // Getting out: with nobody aboard, the radio stops.
        at(600, mc -> server(mc, ServerPlayer::stopRiding));
        at(660, mc -> mc.stop());
    }

    // ---- the dashboard at different GUI scales: ./gradlew runClient -Pshowcase=hud ----

    private static void guiScale(Minecraft minecraft, int scale) {
        minecraft.options.guiScale().set(scale);
        minecraft.resizeDisplay();
    }

    /** Riding a semi with its trailer, and a pickup with a camper, in third person: is the rig in view? */
    private static void rigCameraScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -20, -10, 80, 30);
                CarEntity semi = spawned(level, CarType.SEMI_TRUCK, 0.5, 0.5, -90.0F, 0.6);
                behind(level, TrailerType.BOX_TRAILER, semi, 0.0F).startRiding(semi, true);
                CarEntity pickup = spawned(level, CarType.PICKUP_TRUCK, 0.5, 20.5, -90.0F, 0.6);
                behind(level, TrailerType.CAMPER, pickup, 0.0F).startRiding(pickup, true);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(semi, true);
            });
        });
        at(40, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(60, mc -> shot(mc, "rig_semi_parked"));
        at(61, mc -> mc.player.setXRot(20.0F));
        at(75, mc -> shot(mc, "rig_semi_parked_pitch20"));
        at(62, mc -> mc.options.keyUp.setDown(true));
        at(110, mc -> shot(mc, "rig_semi_moving"));
        at(112, mc -> mc.options.keyUp.setDown(false));
        at(150, mc -> shot(mc, "rig_semi_stopped"));
        at(152, mc -> server(mc, player -> {
            player.stopRiding();
            player.startRiding(car(player.serverLevel(), CarType.PICKUP_TRUCK), true);
        }));
        at(180, mc -> shot(mc, "rig_pickup_parked"));
        at(181, mc -> mc.player.setXRot(20.0F));
        at(195, mc -> shot(mc, "rig_pickup_parked_pitch20"));
        at(196, mc -> mc.player.setYRot(mc.player.getYRot() + 60.0F));
        at(210, mc -> shot(mc, "rig_pickup_looking_aside"));
        at(211, mc -> mc.player.setYRot(mc.player.getYRot() - 60.0F));
        at(212, mc -> mc.options.keyUp.setDown(true));
        at(260, mc -> shot(mc, "rig_pickup_moving"));
        at(262, mc -> mc.options.keyUp.setDown(false));
        at(280, mc -> mc.stop());
    }

    private static void hudScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -12, -20, 12, 20);
                spawn(level, CarType.SEMI_TRUCK, 0.5, 0.5, 0.0F, 0.6);
                CarEntity semi = car(level, CarType.SEMI_TRUCK);
                behind(level, TrailerType.BOX_TRAILER, semi, 0.0F).startRiding(semi, true);
                player.getInventory().clearContent();
                give(player, ModItems.car(CarType.SEDAN), 1);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(semi, true);
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 6000));
            });
        });
        at(60, mc -> server(mc, player -> player.displayClientMessage(net.minecraft.network.chat.Component.literal("A long action bar message, as a car sends"), true)));
        at(80, mc -> shot(mc, "158_hud_wide"));
        // with the attack indicator beside the hotbar, there's no room: the dashboard goes to the top right
        at(82, mc -> mc.options.attackIndicator().set(net.minecraft.client.AttackIndicatorStatus.HOTBAR));
        at(84, mc -> server(mc, player -> player.displayClientMessage(net.minecraft.network.chat.Component.literal("A long action bar message, as a car sends"), true)));
        at(100, mc -> shot(mc, "159_hud_narrow"));
        at(102, mc -> mc.options.attackIndicator().set(net.minecraft.client.AttackIndicatorStatus.CROSSHAIR));
        // every vehicle's icon, in a survival inventory
        at(104, mc -> server(mc, player -> {
            player.stopRiding();
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            for (CarType type : CarType.PRESETS) {
                give(player, ModItems.car(type), 1);
            }
            for (TrailerType type : TrailerType.PRESETS) {
                give(player, ModItems.trailer(type), 1);
            }
        }));
        at(115, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(118, mc -> hoverOn(mc, 2, 2)); // the mouse out of the way, so no tooltip covers the icons
        at(125, mc -> shot(mc, "160_icons"));
        at(130, mc -> mc.stop());
    }

    /** A rig backing up towards a wall: it should stop when the trailer's back reaches it. */
    private static void wallScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -12, -24, 12, 20);
                spawn(level, CarType.SEMI_TRUCK, 0.5, 0.5, 0.0F, 0.6);
                CarEntity semi = car(level, CarType.SEMI_TRUCK);
                TrailerEntity trailer = behind(level, TrailerType.BOX_TRAILER, semi, 0.0F);
                trailer.startRiding(semi, true);
                // a wall three blocks high, two and a half blocks behind the trailer
                net.minecraft.world.phys.Vec3 wall = trailer.rear().add(trailer.forward().scale(-2.5));
                BlockPos base = BlockPos.containing(wall.x, trailer.getY(), wall.z);
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dy = 0; dy < 3; dy++) {
                        level.setBlockAndUpdate(base.offset(dx, dy, 0), net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState());
                    }
                }
                ReikoCars.LOGGER.info("Showcase wall at z {}; trailer rear at z {}", base.getZ(), trailer.rear().z);
                player.getInventory().clearContent();
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(semi, true);
            });
        });
        at(50, mc -> mc.options.keyDown.setDown(true));
        for (int t = 70; t <= 250; t += 30) {
            at(t, mc -> server(mc, player -> {
                CarEntity semi = car(player.serverLevel(), CarType.SEMI_TRUCK);
                TrailerEntity trailer = semi.trailer();
                ReikoCars.LOGGER.info("Showcase wall: semi z {}, trailer rear z {}, speed {}, trailer blocked {}", semi.getZ(),
                        trailer == null ? Double.NaN : trailer.rear().z, semi.getDeltaMovement().length(),
                        trailer != null && trailer.blockedAt(new TrailerEntity.Pose(trailer.position(), trailer.getYRot())));
            }));
        }
        at(252, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(262, mc -> shot(mc, "161_trailer_wall"));
        at(264, mc -> mc.options.keyDown.setDown(false));
        at(270, mc -> mc.stop());
    }

    /** Water seen through a car's windows: from the driver's seat, from behind, and from outside. */
    private static void waterScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -14, -16, 14, 26);
                for (int x = -9; x <= 9; x++) {
                    for (int z = 5; z <= 24; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.WATER.defaultBlockState());
                        level.setBlockAndUpdate(new BlockPos(x, -62, z), Blocks.WATER.defaultBlockState());
                    }
                }
                spawn(level, CarType.SEDAN, 0.5, 0.5, 0.0F, 0.6);
                spawn(level, CarType.CITY_BUS, -6.5, 1.5, 90.0F, 0.6);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(car(level, CarType.SEDAN), true);
            });
        });
        at(40, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(8.0F);
        });
        at(95, mc -> shot(mc, "162_water_driver"));
        at(97, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(110, mc -> shot(mc, "163_water_behind"));
        at(112, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> player.stopRiding());
        });
        // outside, looking through the bus's side windows at the pool beyond it
        at(116, mc -> look(mc, -6.0, -60.0, -5.0, 0.0F, 6.0F));
        at(135, mc -> shot(mc, "164_water_outside"));
        // rain, from the driver's seat
        at(137, mc -> server(mc, player -> {
            player.serverLevel().setWeatherParameters(0, 6000, true, false);
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.startRiding(car(player.serverLevel(), CarType.SEDAN), true);
        }));
        at(180, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(8.0F);
        });
        at(190, mc -> shot(mc, "165_rain_driver"));
        // (for Fabulous! graphics, run it with graphicsMode:2 in run/options.txt)
        at(195, mc -> ReikoCars.LOGGER.info("Showcase graphics: {}", mc.options.graphicsMode().get()));
        at(200, mc -> mc.stop());
    }

    private static long glowCount(ServerLevel level) {
        long count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(-12, -62, -14, 12, -55, 90)) {
            if (level.getBlockState(pos).getBlock() instanceof com.reiko.cars.car.HeadlightGlowBlock) {
                count++;
            }
        }
        return count;
    }

    /** A night drive down a road between walls, a police car's beacons by the roadside, then the same by day. */
    private static void headlightsScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(18000);
                tile(level, -12, -14, 12, 90);
                for (int z = 4; z <= 80; z += 5) {
                    for (int y = -60; y <= -58; y++) {
                        level.setBlockAndUpdate(new BlockPos(-6, y, z), Blocks.STONE_BRICKS.defaultBlockState());
                        level.setBlockAndUpdate(new BlockPos(6, y, z), Blocks.STONE_BRICKS.defaultBlockState());
                    }
                }
                for (int x = -5; x <= 5; x++) {
                    for (int y = -60; y <= -57; y++) {
                        level.setBlockAndUpdate(new BlockPos(x, y, 88), Blocks.BRICKS.defaultBlockState());
                    }
                }
                spawn(level, CarType.SEDAN, 0.5, 0.5, 0.0F, 0.6);
                spawn(level, CarType.POLICE_CAR, -3.5, 40.5, 0.0F, 0.6);
                car(level, CarType.POLICE_CAR).setSiren(true);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(car(level, CarType.SEDAN), true);
            });
        });
        // first with real headlights off in the settings, to compare
        at(21, mc -> com.reiko.cars.config.CarsConfig.REAL_HEADLIGHTS.set(false));
        at(40, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(10.0F);
        });
        at(60, mc -> shot(mc, "169_off_driver"));
        at(62, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(76, mc -> shot(mc, "169_off_behind"));
        at(78, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            com.reiko.cars.config.CarsConfig.REAL_HEADLIGHTS.set(true);
        });
        at(100, mc -> server(mc, player -> ReikoCars.LOGGER.info("Showcase headlights: {} lights at night", glowCount(player.serverLevel()))));
        at(102, mc -> shot(mc, "170_headlights_driver"));
        at(104, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(118, mc -> shot(mc, "171_headlights_behind"));
        at(120, mc -> mc.options.keyUp.setDown(true));
        at(170, mc -> shot(mc, "172_headlights_driving"));
        at(172, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(true);
        });
        at(210, mc -> {
            mc.options.keyJump.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        });
        at(220, mc -> shot(mc, "173_headlights_driver_later"));
        // the police car's beacons, from the roadside
        at(222, mc -> server(mc, player -> player.stopRiding()));
        at(226, mc -> look(mc, 3.5, -59.0, 33.0, 40.0F, 18.0F));
        at(245, mc -> shot(mc, "174_beacons"));
        at(247, mc -> server(mc, player -> player.serverLevel().setDayTime(6000)));
        at(275, mc -> server(mc, player -> ReikoCars.LOGGER.info("Showcase headlights: {} lights by day", glowCount(player.serverLevel()))));
        at(280, mc -> mc.stop());
    }

    private static com.reiko.cars.charge.ChargingStationBlockEntity station(ServerLevel level) {
        return (com.reiko.cars.charge.ChargingStationBlockEntity) level.getBlockEntity(new BlockPos(3, -60, 1));
    }

    /** A charging station by a city EV low on charge: the station, its screen, a paid charge, the battery on the dashboard. */
    private static void evScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                tile(level, -12, -12, 12, 20);
                BlockState lower = ModBlocks.CHARGING_STATION.get().defaultBlockState()
                        .setValue(com.reiko.cars.charge.ChargingStationBlock.FACING, Direction.WEST);
                level.setBlockAndUpdate(new BlockPos(3, -60, 1), lower);
                level.setBlockAndUpdate(new BlockPos(3, -59, 1), lower.setValue(com.reiko.cars.charge.ChargingStationBlock.HALF, DoubleBlockHalf.UPPER));
                var station = station(level);
                station.setPrice(5);
                station.addMj(350_000);
                spawn(level, CarType.CITY_EV, 0.5, 1.0, 0.0F, 0.15);
                spawn(level, CarType.ELECTRIC_SEDAN, -4.0, 1.5, 0.0F, 0.6);
                spawn(level, CarType.ELECTRIC_MOPED, 6.5, 2.5, 180.0F, 0.6);
                player.getInventory().clearContent();
                com.reiko.economy.bank.Purse.give(player, 5000);
            });
        });
        at(40, mc -> look(mc, -3.5, -59.0, -6.0, -25.0F, 15.0F));
        at(60, mc -> shot(mc, "175_charger"));
        at(62, mc -> look(mc, 0.5, -60.0, -1.2, -90.0F, 12.0F));
        at(75, mc -> shot(mc, "176_charger_display"));
        at(77, mc -> server(mc, player -> com.reiko.cars.charge.ChargerMenu.open(player, station(player.serverLevel()))));
        at(90, mc -> shot(mc, "177_charger_screen"));
        at(92, mc -> server(mc, player -> {
            var station = station(player.serverLevel());
            CarEntity ev = car(player.serverLevel(), CarType.CITY_EV);
            var result = com.reiko.cars.charge.ChargerService.charge(player, station, ev, 40_000, 5, com.reiko.economy.shop.Payment.cash());
            ReikoCars.LOGGER.info("Showcase charge: {} {}", result.success(), result.message().getString());
            com.reiko.economy.network.ShopFeedback.send(player, result);
            if (player.containerMenu instanceof com.reiko.cars.charge.ChargerMenu menu) {
                menu.refresh();
            }
        }));
        at(105, mc -> shot(mc, "178_charged"));
        at(107, mc -> {
            mc.setScreen(null);
            mc.options.hideGui = false;
            server(mc, player -> {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(car(player.serverLevel(), CarType.CITY_EV), true);
            });
        });
        at(125, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(15.0F);
        });
        at(135, mc -> shot(mc, "179_ev_dashboard"));
        at(140, mc -> mc.stop());
    }

    // ---- the fire truck: ./gradlew runClient -Pshowcase=fire ----

    private static final BlockPos FIRE_PILE = new BlockPos(9, -60, 0);
    private static final BlockPos HYDRANT = new BlockPos(-4, -60, 4);

    private static void fireScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                level.getGameRules().getRule(GameRules.RULE_DOFIRETICK).set(false, level.getServer());
                tile(level, -16, -16, 16, 22);
                // a brick building behind where the truck parks, fires on its roof
                for (int x = -4; x <= 4; x++) {
                    for (int z = 12; z <= 18; z++) {
                        for (int y = -60; y <= -52; y++) {
                            boolean wall = x == -4 || x == 4 || z == 12 || z == 18;
                            if (wall) {
                                level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.BRICKS.defaultBlockState());
                            }
                        }
                        level.setBlockAndUpdate(new BlockPos(x, -51, z), Blocks.OAK_PLANKS.defaultBlockState());
                    }
                }
                for (int y = -59; y <= -57; y += 2) {
                    for (int x = -2; x <= 2; x += 2) {
                        level.setBlockAndUpdate(new BlockPos(x, y, 12), Blocks.GLASS.defaultBlockState());
                    }
                }
                for (BlockPos fire : List.of(new BlockPos(-2, -50, 14), new BlockPos(1, -50, 15), new BlockPos(2, -50, 13), new BlockPos(-1, -50, 16))) {
                    level.setBlockAndUpdate(fire, Blocks.FIRE.defaultBlockState());
                }
                // a burning woodpile out front, for the hose
                for (int x = 0; x <= 1; x++) {
                    for (int z = 0; z <= 1; z++) {
                        level.setBlockAndUpdate(FIRE_PILE.offset(x, 0, z), Blocks.OAK_LOG.defaultBlockState());
                        level.setBlockAndUpdate(FIRE_PILE.offset(x, 1, z), Blocks.FIRE.defaultBlockState());
                    }
                }
                level.setBlockAndUpdate(HYDRANT, ModBlocks.FIRE_HYDRANT.get().defaultBlockState()
                        .setValue(com.reiko.cars.fire.FireHydrantBlock.FACING, Direction.EAST));
                CarEntity truck = spawned(level, CarType.FIRE_TRUCK, 0.5, 12.0 - 0.7 - CarType.FIRE_TRUCK.length / 2.0, 180.0F, 0.8);
                truck.setWater(com.reiko.cars.fire.FireTrucks.tankCapacity());
                truck.setSiren(true);
                player.getInventory().clearContent();
            });
        });
        at(40, mc -> look(mc, -9.0, -57.0, -3.5, -40.0F, 12.0F));
        at(55, mc -> shot(mc, "180_fire_truck"));
        at(57, mc -> shot(mc, "181_fire_truck_flash"));
        at(60, mc -> look(mc, 9.5, -57.5, -1.0, 35.0F, 10.0F));
        at(75, mc -> shot(mc, "182_fire_truck_back"));
        // the ladder: up, from the side
        at(78, mc -> {
            look(mc, -21.0, -53.0, 6.0, -90.0F, -12.0F);
            server(mc, player -> {
                CarEntity truck = car(player.serverLevel(), CarType.FIRE_TRUCK);
                BlockPos base = com.reiko.cars.fire.FireLadder.base(truck);
                int room = com.reiko.cars.fire.FireLadder.room(player.serverLevel(), base);
                ReikoCars.LOGGER.info("Showcase ladder: base {} room {}", base, room);
                com.reiko.cars.fire.FireLadder.raise(truck, base, room);
            });
        });
        at(98, mc -> shot(mc, "183_ladder_swinging"));
        at(118, mc -> shot(mc, "184_ladder_extending"));
        at(150, mc -> shot(mc, "185_ladder_up"));
        at(132, mc -> look(mc, -9.0, -57.0, 4.0, -60.0F, -30.0F));
        at(140, mc -> shot(mc, "185b_ladder_close"));
        at(152, mc -> look(mc, -14.0, -56.0, -6.0, -42.0F, -14.0F));
        at(165, mc -> shot(mc, "186_ladder_hero"));
        // climbing it: stand at its foot, facing the wall, and hold jump
        at(168, mc -> server(mc, player -> {
            CarEntity truck = car(player.serverLevel(), CarType.FIRE_TRUCK);
            BlockPos base = com.reiko.cars.fire.FireLadder.base(truck);
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.teleportTo(player.serverLevel(), base.getX() + 0.5, base.getY(), base.getZ() + 0.3, 0.0F, -10.0F);
        }));
        at(178, mc -> {
            ReikoCars.LOGGER.info("Showcase climb: start y {} climbable {}", mc.player.getY(), mc.player.onClimbable());
            mc.options.keyJump.setDown(true);
        });
        at(198, mc -> {
            ReikoCars.LOGGER.info("Showcase climb: after 1s y {}", mc.player.getY());
            mc.options.keyJump.setDown(false);
            mc.options.keyShift.setDown(true); // hold on
            mc.player.setXRot(35.0F);
        });
        at(206, mc -> shot(mc, "187_climbing"));
        at(208, mc -> {
            mc.options.keyShift.setDown(false);
            mc.options.keyJump.setDown(true);
        });
        at(272, mc -> {
            ReikoCars.LOGGER.info("Showcase climb: after 4s y {}", mc.player.getY());
            mc.options.keyJump.setDown(false);
            mc.player.setYRot(0.0F);
            mc.player.setXRot(10.0F);
            mc.options.keyUp.setDown(true); // step off onto the roof
        });
        for (int t = 274; t < 290; t += 2) {
            at(t, mc -> ReikoCars.LOGGER.info("Showcase step-off: {} up {} forward {} climbable {} hcoll {}", mc.player.position(),
                    mc.options.keyUp.isDown(), mc.player.input.forwardImpulse, mc.player.onClimbable(), mc.player.horizontalCollision));
        }
        at(282, mc -> {
            mc.options.keyUp.setDown(false);
            ReikoCars.LOGGER.info("Showcase climb: on the roof at {} on ground {}", mc.player.position(), mc.player.onGround());
            mc.player.setYRot(180.0F);
            mc.player.setXRot(40.0F);
        });
        at(290, mc -> shot(mc, "188_on_the_roof"));
        // the hose, on the woodpile
        at(293, mc -> server(mc, player -> {
            player.teleportTo(player.serverLevel(), 5.5, -60.0, -5.0, 0.0F, 0.0F);
            player.getInventory().clearContent();
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.FIRE_HOSE.get()));
            player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,
                    new net.minecraft.world.phys.Vec3(FIRE_PILE.getX() + 1.0, -58.2, FIRE_PILE.getZ() + 1.0));
        }));
        at(296, mc -> {
            mc.options.hideGui = false;
            mc.options.keyUse.setDown(true);
        });
        at(306, mc -> shot(mc, "189_hose_spray"));
        at(308, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(314, mc -> shot(mc, "190_hose_third_person"));
        at(316, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
        at(322, mc -> shot(mc, "191_hose_front"));
        at(324, mc -> {
            mc.options.keyUse.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                ReikoCars.LOGGER.info("Showcase hose: pile fires left {}, truck water {}",
                        java.util.stream.Stream.of(FIRE_PILE.above(), FIRE_PILE.offset(1, 1, 0), FIRE_PILE.offset(0, 1, 1), FIRE_PILE.offset(1, 1, 1))
                                .filter(p -> level.getBlockState(p).is(Blocks.FIRE)).count(),
                        car(level, CarType.FIRE_TRUCK).water());
            });
        });
        // the hydrant filling the truck back up
        at(326, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            CarEntity truck = car(level, CarType.FIRE_TRUCK);
            truck.setWater(2000);
            var hydrant = (com.reiko.cars.fire.FireHydrantBlockEntity) level.getBlockEntity(HYDRANT);
            hydrant.tank().fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 6000), IFluidHandler.FluidAction.EXECUTE);
            player.getInventory().clearContent();
        }));
        at(328, mc -> {
            mc.options.hideGui = true;
            look(mc, -9.5, -58.0, 1.0, -120.0F, 25.0F);
        });
        at(344, mc -> shot(mc, "192_hydrant"));
        at(360, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            var hydrant = (com.reiko.cars.fire.FireHydrantBlockEntity) level.getBlockEntity(HYDRANT);
            ReikoCars.LOGGER.info("Showcase hydrant: truck water {}, hydrant {}", car(level, CarType.FIRE_TRUCK).water(),
                    hydrant.tank().getFluidAmount());
            com.reiko.cars.fire.FireLadder.lower(car(level, CarType.FIRE_TRUCK));
        }));
        // the dashboard
        at(420, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(car(player.serverLevel(), CarType.FIRE_TRUCK), true);
            });
        });
        at(440, mc -> {
            mc.player.setYRot(180.0F);
            mc.player.setXRot(10.0F);
        });
        at(450, mc -> shot(mc, "193_fire_dashboard"));
        // the items
        at(452, mc -> server(mc, player -> {
            player.stopRiding();
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            give(player, ModItems.car(CarType.FIRE_TRUCK), 1);
            give(player, ModItems.FIRE_HOSE.get(), 1);
            give(player, ModItems.FIRE_HYDRANT.get(), 1);
            for (com.reiko.cars.workbench.CarPart part : com.reiko.cars.workbench.CarPart.values()) {
                give(player, ModItems.part(CarType.FIRE_TRUCK, part), 1);
            }
        }));
        at(462, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(465, mc -> hoverOn(mc, 2, 2));
        at(470, mc -> shot(mc, "194_fire_items"));
        at(472, mc -> hoverOn(mc, 16, 150));
        at(478, mc -> shot(mc, "195_fire_truck_tooltip"));
        at(480, mc -> hoverOn(mc, 34, 150));
        at(486, mc -> shot(mc, "196_hose_tooltip"));
        at(490, mc -> mc.stop());
    }

    // ---- car loans, rentals and the impound lot ----

    private static final BlockPos RENT_DESK = new BlockPos(-12, -60, 2);
    private static final BlockPos LOAN_DESK = new BlockPos(6, -60, 2);
    private static final BlockPos POUND = new BlockPos(22, -60, 2);

    private static com.reiko.cars.rental.RentalDeskBlockEntity rentalDesk(ServerPlayer player) {
        return (com.reiko.cars.rental.RentalDeskBlockEntity) player.serverLevel().getBlockEntity(RENT_DESK);
    }

    private static com.reiko.cars.impound.ImpoundOfficeBlockEntity pound(ServerPlayer player) {
        return (com.reiko.cars.impound.ImpoundOfficeBlockEntity) player.serverLevel().getBlockEntity(POUND);
    }

    private static List<CarEntity> carsOf(ServerLevel level, java.util.function.Predicate<CarEntity> which) {
        return level.getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(-60, -70, -60, 80, -40, 80), which);
    }

    private static void standAt(ServerPlayer player, BlockPos desk) {
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        player.teleportTo(player.serverLevel(), desk.getX() + 0.5, -60.0, desk.getZ() + 2.5, 180.0F, 30.0F);
    }

    private static void lotsScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                MinecraftServer server = level.getServer();
                level.setDayTime(6000);
                tile(level, -24, -8, 32, 28);
                // the rental agency: a desk and three cars nosed in
                level.setBlockAndUpdate(RENT_DESK, ModBlocks.RENTAL_DESK.get().defaultBlockState()
                        .setValue(com.reiko.cars.rental.RentalDeskBlock.FACING, Direction.SOUTH));
                ServerPlayer rhea = extraPlayer(server, "Rhea");
                rentalDesk(player).setOwner(rhea);
                Object[][] fleet = {{CarType.SEDAN, -16.0, 0x1565C0}, {CarType.HATCHBACK, -12.0, 0xF4F5F7}, {CarType.PICKUP_TRUCK, -7.5, 0x2E7D32}};
                for (Object[] each : fleet) {
                    CarEntity car = spawned(level, (CarType) each[0], (Double) each[1], 9.0, 0.0F, 0.8);
                    car.setOwner(rhea);
                    car.setColor((Integer) each[2]);
                    car.setLocked(true);
                }
                // the dealership, with a sports car on finance
                level.setBlockAndUpdate(LOAN_DESK, ModBlocks.DEALERSHIP.get().defaultBlockState()
                        .setValue(com.reiko.cars.sale.DealershipBlock.FACING, Direction.SOUTH));
                ServerPlayer dee = extraPlayer(server, "Dee");
                EconomyService.INSTANCE.deposit(server, dee.getUUID(), 500_000, "showcase");
                desk2(player).setOwner(dee);
                CarEntity sports = spawned(level, CarType.SPORTS_CAR, 6.0, 9.0, 180.0F, 0.7);
                sports.setOwner(dee);
                sports.setColor(0xC62828);
                sports.setSalePrice(150_000);
                sports.setLocked(true);
                // the impound lot: an office, a fence, and a pickup towed off an expired meter
                level.setBlockAndUpdate(POUND, ModBlocks.IMPOUND_OFFICE.get().defaultBlockState()
                        .setValue(com.reiko.cars.impound.ImpoundOfficeBlock.FACING, Direction.SOUTH));
                ServerPlayer city = extraPlayer(server, "City");
                pound(player).setOwner(city);
                for (int x = 15; x <= 30; x++) {
                    for (int z = 0; z <= 14; z++) {
                        boolean edge = x == 15 || x == 30 || z == 0 || z == 14;
                        boolean gate = z == 14 && x >= 20 && x <= 24;
                        if (edge && !gate) {
                            level.setBlockAndUpdate(new BlockPos(x, -60, z), Blocks.IRON_BARS.defaultBlockState());
                        }
                    }
                }
                ServerPlayer bo = extraPlayer(server, "Bo");
                CarEntity towed = spawned(level, CarType.PICKUP_TRUCK, 26.5, 8.0, 160.0F, 0.4);
                towed.setOwner(bo);
                towed.setColor(0xF9A825);
                com.reiko.cars.impound.ImpoundService.impound(towed, pound(player), com.reiko.cars.impound.Impound.PARKING, 0, null);
                player.getInventory().clearContent();
                Purse.give(player, 500_000);
                EconomyService.INSTANCE.deposit(server, player.getUUID(), 200_000, "showcase");
            });
        });
        // the three lots
        at(50, mc -> look(mc, -11.5, -53.5, 20.0, 180.0F, 24.0F));
        at(70, mc -> shot(mc, "200_rental_lot"));
        at(72, mc -> look(mc, -11.5, -58.4, 5.8, 180.0F, 16.0F));
        at(90, mc -> shot(mc, "201_rental_desk"));
        at(92, mc -> look(mc, 22.5, -52.5, 22.0, 180.0F, 26.0F));
        at(112, mc -> shot(mc, "202_impound_lot"));
        at(114, mc -> look(mc, 22.5, -58.4, 5.8, 180.0F, 16.0F));
        at(132, mc -> shot(mc, "203_impound_office"));
        // buying the sports car on finance
        at(134, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                standAt(player, LOAN_DESK.offset(0, 0, 4));
                com.reiko.cars.sale.CarSaleMenu.open(player, car(player.serverLevel(), CarType.SPORTS_CAR));
            });
        });
        at(154, mc -> shot(mc, "204_sale_finance_offer"));
        at(156, mc -> clickAt(mc, 140, 142));
        at(166, mc -> shot(mc, "205_sale_finance"));
        at(168, mc -> clickAt(mc, 142, 120));
        at(186, mc -> shot(mc, "206_financed"));
        // what's owed, at the dealership's Trade tab
        at(188, mc -> server(mc, player -> com.reiko.cars.sale.DealershipMenu.open(player, desk2(player))));
        at(200, mc -> clickAt(mc, 103, 22));
        at(206, mc -> {
            for (int i = 0; i < 3; i++) {
                if (mc.player.containerMenu instanceof com.reiko.cars.sale.DealershipMenu menu && menu.carType() != CarType.SPORTS_CAR) {
                    clickAt(mc, 180, 33);
                }
            }
        });
        at(222, mc -> shot(mc, "207_loan_owed"));
        at(224, mc -> mc.player.closeContainer());
        // three days with nothing in the bank: repossessed, to the impound lot
        at(226, mc -> server(mc, player -> {
            MinecraftServer server = player.server;
            EconomyService.INSTANCE.withdraw(server, player.getUUID(), EconomyService.INSTANCE.getBalance(server, player.getUUID()), "showcase");
            CarEntity sports = car(player.serverLevel(), CarType.SPORTS_CAR);
            java.util.UUID loan = sports.loanId();
            ReikoCars.LOGGER.info("Showcase loan: {} owed {}", loan, com.reiko.cars.finance.LoanService.owed(sports));
            for (int i = 0; i < 3 && loan != null; i++) {
                com.reiko.cars.finance.LoanService.dueNow(server, loan);
                com.reiko.cars.finance.LoanService.tick(server);
            }
        }));
        at(270, mc -> server(mc, player -> carsOf(player.serverLevel(), c -> c.carType() == CarType.SPORTS_CAR)
                .forEach(c -> ReikoCars.LOGGER.info("Showcase repossessed: at {} impounded {}", c.position(), c.isImpounded()))));
        at(272, mc -> {
            mc.options.hideGui = true;
            server(mc, player -> player.setGameMode(GameType.CREATIVE));
            look(mc, 22.5, -52.5, 22.0, 180.0F, 26.0F);
        });
        at(292, mc -> shot(mc, "208_repossessed"));
        at(294, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                standAt(player, POUND);
                com.reiko.cars.impound.ImpoundMenu.open(player, pound(player));
            });
        });
        at(314, mc -> shot(mc, "209_impound_customer"));
        at(316, mc -> mc.player.closeContainer());
        // renting a hatchback for two days
        at(318, mc -> server(mc, player -> {
            standAt(player, RENT_DESK);
            com.reiko.cars.rental.RentalMenu.open(player, rentalDesk(player));
        }));
        at(336, mc -> clickAt(mc, 87, 68));
        at(342, mc -> shot(mc, "210_rental_customer"));
        at(344, mc -> clickAt(mc, 142, 132));
        at(362, mc -> shot(mc, "211_rented"));
        at(364, mc -> server(mc, player -> {
            List<CarEntity> mine = carsOf(player.serverLevel(), c -> c.rentedBy(player));
            ReikoCars.LOGGER.info("Showcase rented: {}", mine);
            if (!mine.isEmpty()) {
                player.startRiding(mine.getFirst(), true);
            }
        }));
        at(380, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(10.0F);
        });
        at(392, mc -> shot(mc, "212_rental_hud"));
        // the owners' side
        at(394, mc -> server(mc, player -> {
            player.stopRiding();
            ServerLevel level = player.serverLevel();
            rentalDesk(player).setOwner(player);
            for (CarEntity car : carsOf(level, c -> "Rhea".equals(c.ownerName()))) {
                car.setOwner(player);
            }
            pound(player).setOwner(player);
            standAt(player, POUND);
            com.reiko.cars.impound.ImpoundMenu.open(player, pound(player));
        }));
        at(414, mc -> shot(mc, "213_impound_manager"));
        at(416, mc -> clickAt(mc, 180, 18));
        at(426, mc -> shot(mc, "214_impound_manager_next"));
        at(428, mc -> {
            mc.player.closeContainer();
            server(mc, player -> {
                standAt(player, RENT_DESK);
                com.reiko.cars.rental.RentalMenu.open(player, rentalDesk(player));
            });
        });
        at(448, mc -> shot(mc, "215_rental_manager"));
        at(450, mc -> clickAt(mc, 97, 22));
        at(460, mc -> shot(mc, "216_rental_prices"));
        at(462, mc -> mc.player.closeContainer());
        // the items
        at(464, mc -> server(mc, player -> {
            player.getInventory().clearContent();
            give(player, ModItems.RENTAL_DESK.get(), 1);
            give(player, ModItems.IMPOUND_OFFICE.get(), 1);
        }));
        at(474, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(477, mc -> hoverOn(mc, 16, 150));
        at(484, mc -> shot(mc, "217_rental_desk_item"));
        at(486, mc -> hoverOn(mc, 34, 150));
        at(492, mc -> shot(mc, "218_impound_office_item"));
        at(496, mc -> mc.stop());
    }

    private static com.reiko.cars.sale.DealershipBlockEntity desk2(ServerPlayer player) {
        return (com.reiko.cars.sale.DealershipBlockEntity) player.serverLevel().getBlockEntity(LOAN_DESK);
    }

    // ---- license plates, the DMV and driver's licenses ----

    private static final BlockPos DMV = new BlockPos(0, -60, 0);
    private static final int[] CONE_Z = {10, 22, 34, 46};

    private static com.reiko.cars.dmv.DmvOfficeBlockEntity dmv(ServerPlayer player) {
        return (com.reiko.cars.dmv.DmvOfficeBlockEntity) player.serverLevel().getBlockEntity(DMV);
    }

    private static void type(Minecraft minecraft, String text) {
        if (minecraft.screen != null) {
            for (char c : text.toCharArray()) {
                minecraft.screen.charTyped(c, 0);
            }
        }
    }

    private static void dmvScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                MinecraftServer server = level.getServer();
                level.setDayTime(6000);
                tile(level, -16, -8, 32, 56);
                level.setBlockAndUpdate(DMV, ModBlocks.DMV_OFFICE.get().defaultBlockState()
                        .setValue(com.reiko.cars.dmv.DmvOfficeBlock.FACING, Direction.SOUTH));
                ServerPlayer city = extraPlayer(server, "City");
                dmv(player).setOwner(city);
                // the test route: four cones down the road
                for (int i = 0; i < CONE_Z.length; i++) {
                    BlockPos at = new BlockPos(6, -60, CONE_Z[i]);
                    level.setBlockAndUpdate(at, ModBlocks.TRAFFIC_CONE.get().defaultBlockState());
                    var cone = (com.reiko.cars.road.TrafficConeBlockEntity) level.getBlockEntity(at);
                    cone.setOwner(city);
                    cone.setNumber(i + 1);
                }
                for (int z = 6; z <= 50; z += 4) {
                    level.setBlockAndUpdate(new BlockPos(9, -60, z), ModBlocks.TRAFFIC_CONE.get().defaultBlockState()); // the kerb
                }
                // cars to show their plates
                spawned(level, CarType.SEDAN, 20.0, 4.0, 180.0F, 0.6).setColor(0x1565C0);
                spawned(level, CarType.SPORT_BIKE, 26.0, 4.0, 180.0F, 0.6);
                spawned(level, CarType.PICKUP_TRUCK, 30.0, 4.0, 0.0F, 0.6).setColor(0xF4F5F7);
                CarEntity mine = spawned(level, CarType.HATCHBACK, 6.0, 4.0, 0.0F, 0.9);
                mine.setOwner(player);
                mine.setColor(0xC62828);
                player.getInventory().clearContent();
                Purse.give(player, 50_000);
                EconomyService.INSTANCE.deposit(server, player.getUUID(), 20_000, "showcase");
            });
        });
        // the DMV and its cones, and plates
        at(50, mc -> look(mc, -6.0, -55.5, 14.0, -140.0F, 18.0F));
        at(70, mc -> shot(mc, "230_dmv_and_route"));
        at(72, mc -> look(mc, 0.5, -58.5, 3.6, 180.0F, 15.0F));
        at(90, mc -> shot(mc, "231_dmv_office"));
        at(92, mc -> look(mc, 7.6, -59.6, 11.6, 140.0F, 25.0F));
        at(110, mc -> shot(mc, "232_numbered_cone"));
        at(112, mc -> look(mc, 20.0, -60.0, 8.4, 180.0F, 22.0F));
        at(130, mc -> shot(mc, "233_sedan_plate"));
        at(132, mc -> look(mc, 26.0, -60.0, 7.4, 180.0F, 24.0F));
        at(150, mc -> shot(mc, "234_bike_plate"));
        at(152, mc -> look(mc, 30.0, -60.0, 8.6, 180.0F, 26.0F));
        at(170, mc -> shot(mc, "235_pickup_front_plate"));
        // no license: the DMV's screen, and paying for the test
        at(172, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                standAt(player, DMV);
                com.reiko.cars.dmv.DmvMenu.open(player, dmv(player));
            });
        });
        at(192, mc -> shot(mc, "236_dmv_no_license"));
        at(194, mc -> clickAt(mc, 142, 144));
        at(210, mc -> shot(mc, "237_test_started"));
        // the test: into the hatchback, and down the road through the cones
        at(212, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.HATCHBACK), true)));
        at(222, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(12.0F);
            mc.options.keyUp.setDown(true);
        });
        at(250, mc -> shot(mc, "238_driving_test"));
        at(300, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(true);
            ReikoCars.LOGGER.info("Showcase test drive: at {}", mc.player.position());
        });
        at(330, mc -> mc.options.keyDown.setDown(false));
        at(336, mc -> shot(mc, "239_test_passed"));
        at(338, mc -> server(mc, player -> {
            ReikoCars.LOGGER.info("Showcase license: {}", com.reiko.cars.license.LicenseService.statusLine(player.server, player.getUUID()).getString());
            player.stopRiding();
            CarEntity hatch = carsOf(player.serverLevel(), c -> c.carType() == CarType.HATCHBACK).getFirst();
            hatch.teleportTo(6.0, -60.0, 4.0);
            standAt(player, DMV);
            com.reiko.cars.dmv.DmvMenu.open(player, dmv(player));
        }));
        at(358, mc -> shot(mc, "240_dmv_licensed"));
        // a custom plate for the hatchback
        at(360, mc -> clickAt(mc, 97, 22));
        at(366, mc -> clickAt(mc, 100, 70));
        at(368, mc -> type(mc, "REIKO 1"));
        at(376, mc -> shot(mc, "241_custom_plate"));
        at(378, mc -> clickAt(mc, 142, 144));
        at(392, mc -> shot(mc, "242_plate_bought"));
        at(394, mc -> {
            mc.player.closeContainer();
            mc.options.hideGui = true;
            look(mc, 6.0, -60.0, 0.6, 0.0F, 24.0F);
        });
        at(412, mc -> shot(mc, "243_custom_plate_on_car"));
        // the owner's side
        at(414, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                dmv(player).setOwner(player);
                for (int z : CONE_Z) {
                    ((com.reiko.cars.road.TrafficConeBlockEntity) player.serverLevel().getBlockEntity(new BlockPos(6, -60, z))).setOwner(player);
                }
                standAt(player, DMV);
                com.reiko.cars.dmv.DmvMenu.open(player, dmv(player));
            });
        });
        at(430, mc -> clickAt(mc, 157, 22));
        at(440, mc -> shot(mc, "244_dmv_settings"));
        // a police plate check on an unlicensed driver
        at(442, mc -> {
            mc.player.closeContainer();
            server(mc, player -> {
                ServerPlayer bo = extraPlayer(player.server, "Bo");
                EconomyService.INSTANCE.deposit(player.server, bo.getUUID(), 10_000, "showcase");
                CarEntity sedan = car(player.serverLevel(), CarType.SEDAN);
                bo.startRiding(sedan, true);
                player.getInventory().clearContent();
                give(player, ModItems.TICKET_BOOK.get(), 1);
                player.teleportTo(player.serverLevel(), 18.5, -60.0, 6.5, 160.0F, 20.0F);
                com.reiko.cars.license.TicketService.checkCar(player, sedan);
            });
        });
        at(462, mc -> shot(mc, "245_plate_check"));
        // licenses required: no license, no driving
        at(464, mc -> server(mc, player -> {
            com.reiko.cars.license.LicenseData.get(player.server).revoke(player.getUUID());
            com.reiko.cars.config.CarsConfig.LICENSE_REQUIRED.set(true);
            player.startRiding(car(player.serverLevel(), CarType.PICKUP_TRUCK), true);
        }));
        at(480, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(10.0F);
        });
        at(486, mc -> shot(mc, "246_no_license_hud"));
        at(488, mc -> server(mc, player -> {
            com.reiko.cars.config.CarsConfig.LICENSE_REQUIRED.set(false);
            player.stopRiding();
            player.getInventory().clearContent();
            give(player, ModItems.DMV_OFFICE.get(), 1);
            give(player, ModItems.TRAFFIC_CONE.get(), 4);
            give(player, ModItems.TICKET_BOOK.get(), 1);
            var license = com.reiko.cars.license.LicenseService.issue(player, "City");
            com.reiko.cars.license.LicenseService.addPoints(player.server, player.getUUID(), 3, "license.reikocars.reason.red_light");
        }));
        at(498, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(501, mc -> hoverOn(mc, 70, 150));
        at(508, mc -> shot(mc, "247_license_card"));
        at(510, mc -> hoverOn(mc, 52, 150));
        at(516, mc -> shot(mc, "248_ticket_book"));
        at(518, mc -> hoverOn(mc, 16, 150));
        at(524, mc -> shot(mc, "249_dmv_item"));
        at(530, mc -> mc.stop());
    }

    // ---- tuning and racing ----

    private static final BlockPos TUNER = new BlockPos(20, -60, 0);
    private static final BlockPos CONTROL = new BlockPos(0, -60, 0);
    private static final int[][] FLAGS = {{4, 20, 1}, {4, 36, 2}, {-10, 44, 3}, {-14, 20, 4}};

    private static com.reiko.cars.tuning.TuningBenchBlockEntity tuner(ServerPlayer player) {
        return (com.reiko.cars.tuning.TuningBenchBlockEntity) player.serverLevel().getBlockEntity(TUNER);
    }

    private static com.reiko.cars.racing.RaceControlBlockEntity control(ServerPlayer player) {
        return (com.reiko.cars.racing.RaceControlBlockEntity) player.serverLevel().getBlockEntity(CONTROL);
    }

    private static void tuneScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                MinecraftServer server = level.getServer();
                level.setDayTime(6000);
                tile(level, -24, -16, 32, 56);
                level.setBlockAndUpdate(TUNER, ModBlocks.TUNING_BENCH.get().defaultBlockState()
                        .setValue(com.reiko.cars.tuning.TuningBenchBlock.FACING, Direction.SOUTH));
                ServerPlayer mo = extraPlayer(server, "Mo");
                tuner(player).setOwner(mo);
                int slot = 0;
                for (com.reiko.cars.tuning.TuningKit kit : com.reiko.cars.tuning.TuningKit.values()) {
                    tuner(player).stock().insertItem(slot++, new ItemStack(ModItems.kit(kit), 3), false);
                }
                CarEntity sedan = spawned(level, CarType.SEDAN, 20.0, 6.0, -90.0F, 0.8);
                sedan.setOwner(player);
                sedan.setColor(0x1565C0);
                level.setBlockAndUpdate(CONTROL, ModBlocks.RACE_CONTROL.get().defaultBlockState()
                        .setValue(com.reiko.cars.racing.RaceControlBlock.FACING, Direction.SOUTH));
                control(player).setOwner(player);
                for (int[] f : FLAGS) {
                    BlockPos at = new BlockPos(f[0], -60, f[1]);
                    level.setBlockAndUpdate(at, ModBlocks.RACE_FLAG.get().defaultBlockState());
                    var flag = (com.reiko.cars.racing.RaceFlagBlockEntity) level.getBlockEntity(at);
                    flag.setOwner(player);
                    flag.setNumber(f[2]);
                }
                CarEntity racer = spawned(level, CarType.SPORTS_CAR, 3.0, -10.0, 0.0F, 0.9);
                racer.setOwner(player);
                racer.setColor(0xC62828);
                racer.setUpgrades(com.reiko.cars.tuning.Upgrades.STOCK.withEngine(3).withTurbo(true).withTires(com.reiko.cars.tuning.Upgrades.Tires.SPORT));
                racer.setLivery(com.reiko.cars.tuning.Livery.of(27, net.minecraft.world.item.DyeColor.WHITE));
                player.getInventory().clearContent();
                Purse.give(player, 50_000);
                give(player, ModItems.kit(com.reiko.cars.tuning.TuningKit.SPORT_TIRES), 1);
            });
        });
        at(50, mc -> look(mc, 25.0, -56.0, 12.0, 155.0F, 22.0F));
        at(70, mc -> shot(mc, "250_tuning_bench"));
        // the Tuning Bench's screen
        at(72, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.teleportTo(player.serverLevel(), 20.5, -60.0, 2.5, 180.0F, 30.0F);
                com.reiko.cars.tuning.TuningBenchMenu.open(player, tuner(player));
            });
        });
        at(90, mc -> clickAt(mc, 160, 44 + 1 * 15 + 7));
        at(92, mc -> clickAt(mc, 160, 44 + 8 * 15 + 7)); // the fuel tank
        at(94, mc -> hoverOn(mc, 2, 2)); // the mouse off the buttons, so no tooltip covers the rows
        at(100, mc -> shot(mc, "251_tune_tab"));
        at(102, mc -> clickAt(mc, 142, 44 + 9 * 15 + 3 + 12 + 12 + 20 + 5));
        at(104, mc -> hoverOn(mc, 2, 2));
        at(118, mc -> shot(mc, "252_tuned"));
        at(120, mc -> clickAt(mc, 74, 22));
        at(124, mc -> {
            clickAt(mc, 125, 32 + 30);
            if (mc.screen != null) {
                for (char ch : "42".toCharArray()) {
                    mc.screen.charTyped(ch, 0);
                }
            }
        });
        at(126, mc -> {
            for (int i = 0; i < 12; i++) {
                clickAt(mc, 180, 32 + 52); // through the colours to yellow
            }
        });
        at(132, mc -> shot(mc, "253_livery_tab"));
        at(134, mc -> clickAt(mc, 97, 32 + 80));
        at(146, mc -> shot(mc, "254_livery_applied"));
        at(148, mc -> {
            mc.player.closeContainer();
            mc.options.hideGui = true;
            look(mc, 20.0, -59.0, 11.5, 180.0F, 12.0F);
        });
        at(166, mc -> shot(mc, "255_race_number_side"));
        at(168, mc -> look(mc, 15.0, -52.0, 6.0, -90.0F, 55.0F));
        at(186, mc -> shot(mc, "256_stripes_top"));
        // the race track
        at(188, mc -> look(mc, -2.0, -50.0, -14.0, -10.0F, 28.0F));
        at(206, mc -> shot(mc, "257_race_track"));
        at(208, mc -> look(mc, 1.5, -58.5, 4.5, 175.0F, 18.0F));
        at(224, mc -> shot(mc, "258_race_control"));
        at(226, mc -> look(mc, 5.8, -59.4, 22.4, 150.0F, 18.0F));
        at(242, mc -> shot(mc, "259_race_flag"));
        // a time trial in the tuned sports car
        at(244, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                standAt(player, CONTROL);
                com.reiko.cars.racing.RaceControlMenu.open(player, control(player));
            });
        });
        at(262, mc -> shot(mc, "260_race_control_screen"));
        at(264, mc -> clickAt(mc, 97, 188));
        at(270, mc -> server(mc, player -> player.startRiding(car(player.serverLevel(), CarType.SPORTS_CAR), true)));
        at(280, mc -> {
            mc.player.setYRot(0.0F);
            mc.player.setXRot(12.0F);
            mc.options.keyUp.setDown(true);
        });
        at(318, mc -> shot(mc, "261_time_trial_hud"));
        at(336, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(true);
        });
        at(360, mc -> mc.options.keyDown.setDown(false));
        at(362, mc -> server(mc, player -> {
            com.reiko.cars.racing.RaceService.endTrial(player.server, player.getUUID());
            player.stopRiding();
            CarEntity racer = carsOf(player.serverLevel(), c -> c.carType() == CarType.SPORTS_CAR).getFirst();
            ReikoCars.LOGGER.info("Showcase trial: car at {}", racer.position());
            racer.teleportTo(3.0, -60.0, -2.0);
            racer.setYRot(0.0F);
            standAt(player, CONTROL);
            com.reiko.cars.racing.RaceControlMenu.open(player, control(player));
        }));
        // a race: the owner enters and starts it alone
        at(378, mc -> clickAt(mc, 142, 140));
        at(390, mc -> shot(mc, "262_race_entered"));
        at(392, mc -> {
            mc.player.closeContainer();
            server(mc, player -> player.startRiding(carsOf(player.serverLevel(), c -> c.carType() == CarType.SPORTS_CAR).getFirst(), true));
        });
        at(400, mc -> server(mc, player -> {
            mc.execute(() -> {
                mc.player.setYRot(0.0F);
                mc.player.setXRot(12.0F);
            });
            ReikoCars.LOGGER.info("Showcase race start: {}", com.reiko.cars.racing.RaceService.start(player, control(player)).message().getString());
        }));
        at(424, mc -> shot(mc, "263_race_countdown"));
        at(462, mc -> mc.options.keyUp.setDown(true));
        at(482, mc -> shot(mc, "264_racing"));
        at(484, mc -> mc.options.keyUp.setDown(false));
        // the kits
        at(486, mc -> server(mc, player -> {
            com.reiko.cars.racing.RaceService.stopAll(player.server);
            player.stopRiding();
            player.getInventory().clearContent();
            for (com.reiko.cars.tuning.TuningKit kit : com.reiko.cars.tuning.TuningKit.values()) {
                give(player, ModItems.kit(kit), 1);
            }
            give(player, ModItems.TUNING_BENCH.get(), 1);
            give(player, ModItems.RACE_CONTROL.get(), 1);
        }));
        at(496, mc -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)));
        at(499, mc -> hoverOn(mc, 16, 150));
        at(505, mc -> shot(mc, "265_engine_kit"));
        at(507, mc -> hoverOn(mc, 34, 150));
        at(513, mc -> shot(mc, "266_turbo"));
        at(515, mc -> hoverOn(mc, 124, 150));
        at(521, mc -> shot(mc, "267_lift_kit"));
        at(530, mc -> mc.stop());
    }

    // ---- dirt and the car wash: ./gradlew runClient -Pshowcase=wash ----

    private static final BlockPos WASH = new BlockPos(2, -60, -24);
    private static final BlockPos BAY = new BlockPos(12, -60, -24);

    private static com.reiko.cars.wash.CarWashBlockEntity wash(ServerPlayer player) {
        return (com.reiko.cars.wash.CarWashBlockEntity) player.serverLevel().getBlockEntity(WASH);
    }

    private static com.reiko.cars.wash.WashBayBlockEntity bay(ServerPlayer player) {
        return (com.reiko.cars.wash.WashBayBlockEntity) player.serverLevel().getBlockEntity(BAY);
    }

    private static void washScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                MinecraftServer server = level.getServer();
                level.setDayTime(6000);
                tile(level, -8, -40, 34, 14);
                float[] dirt = {0.0F, 0.2F, 0.45F, 0.75F, 1.0F};
                for (int i = 0; i < dirt.length; i++) {
                    CarEntity sedan = spawned(level, CarType.SEDAN, i * 4.0, 0.0, 0.0F, 0.8);
                    sedan.setDirt(dirt[i]);
                }
                spawned(level, CarType.OFF_ROADER, 21.0, 0.0, 0.0F, 0.8).setDirt(1.0F);
                spawned(level, CarType.CITY_EV, 25.0, 0.0, 0.0F, 0.8).setDirt(0.6F);
                CarEntity pickup = spawned(level, CarType.PICKUP_TRUCK, 29.0, 0.0, 0.0F, 0.8);
                pickup.setDirt(0.85F);
                pickup.setColor(0xEDEEF0);
                // Mo's car wash, facing south, and the player's wash bay beside it
                ServerPlayer mo = extraPlayer(server, "Mo");
                BlockState arch = ModBlocks.CAR_WASH.get().defaultBlockState().setValue(com.reiko.cars.wash.CarWashBlock.FACING, Direction.SOUTH);
                level.setBlockAndUpdate(WASH, arch);
                arch.getBlock().setPlacedBy(level, WASH, arch, mo, ItemStack.EMPTY);
                BlockState stand = ModBlocks.WASH_BAY.get().defaultBlockState().setValue(com.reiko.cars.wash.WashBayBlock.FACING, Direction.SOUTH);
                level.setBlockAndUpdate(BAY, stand);
                stand.getBlock().setPlacedBy(level, BAY, stand, player, ItemStack.EMPTY);
                CarEntity muddy = spawned(level, CarType.SEDAN, 5.0, -17.0, 180.0F, 0.8);
                muddy.setDirt(0.95F);
                muddy.setColor(0xC62828);
                muddy.setOwner(player);
                CarEntity truck = spawned(level, CarType.PICKUP_TRUCK, 15.0, -18.5, 90.0F, 0.8);
                truck.setDirt(0.9F);
                truck.setColor(0xEDEEF0);
                Purse.give(player, 50_000);
            });
        });
        at(50, mc -> look(mc, 8.0, -57.5, 9.5, 160.0F, 18.0F));
        at(70, mc -> shot(mc, "270_dirt_row"));
        at(72, mc -> look(mc, 23.0, -57.5, 8.5, 165.0F, 16.0F));
        at(90, mc -> shot(mc, "271_dirt_row_2"));
        at(92, mc -> look(mc, 19.5, -58.6, 4.0, 130.0F, 14.0F));
        at(110, mc -> shot(mc, "272_filthy_close"));
        at(112, mc -> look(mc, 12.5, -56.0, -5.5, 30.0F, 30.0F));
        at(130, mc -> shot(mc, "273_dirt_rear"));
        // the car wash
        at(132, mc -> look(mc, 12.0, -57.0, -11.0, 152.0F, 10.0F));
        at(150, mc -> shot(mc, "274_car_wash"));
        at(152, mc -> look(mc, 4.0, -58.4, -31.5, -20.0F, 6.0F));
        at(168, mc -> shot(mc, "275_car_wash_back"));
        // paying from the driver's seat
        at(170, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                CarEntity muddy = car(player.serverLevel(), CarType.SEDAN, false);
                for (CarEntity c : player.serverLevel().getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(-40, -70, -40, 40, -40, -10))) {
                    if (c.carType() == CarType.SEDAN) {
                        muddy = c;
                    }
                }
                player.startRiding(muddy, true);
                com.reiko.cars.wash.CarWashService.offer(player, muddy, wash(player));
            });
        });
        at(186, mc -> shot(mc, "276_wash_pay"));
        at(188, mc -> clickAt(mc, 99 + 40, 76 + 10)); // cash
        at(196, mc -> shot(mc, "277_wash_paid"));
        // driving through, slowly (the camera beside the arch)
        at(198, mc -> {
            mc.options.hideGui = true;
            if (mc.screen != null) {
                mc.player.closeContainer();
            }
            server(mc, player -> {
                player.stopRiding();
                player.setGameMode(GameType.CREATIVE);
            });
        });
        at(200, mc -> look(mc, 8.5, -58.0, -31.5, 28.0F, 10.0F));
        for (int t = 0; t < 70; t++) {
            int step = t;
            at(205 + t, mc -> server(mc, player -> {
                for (CarEntity c : player.serverLevel().getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(0, -70, -40, 10, -40, -10),
                        c -> c.carType() == CarType.SEDAN)) {
                    c.setPos(5.0, -60.0, -18.0 - 0.13 * step);
                }
            }));
        }
        at(232, mc -> shot(mc, "278_washing"));
        at(250, mc -> shot(mc, "279_washing_2"));
        at(276, mc -> shot(mc, "280_washed"));
        // the wash bay: its owner screen, then spraying the pickup
        at(280, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                player.teleportTo(player.serverLevel(), 12.5, -60.0, -21.0, 0.0F, 0.0F);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                com.reiko.cars.wash.WashOwnerMenu.open(player, bay(player), com.reiko.cars.wash.WashOwnerMenu.BAY);
            });
        });
        at(296, mc -> shot(mc, "281_bay_owner"));
        at(298, mc -> {
            mc.player.closeContainer();
            server(mc, player -> {
                player.getInventory().clearContent();
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.PRESSURE_WASHER.get()));
                player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, new net.minecraft.world.phys.Vec3(15.0, -59.0, -18.5));
            });
        });
        at(302, mc -> mc.options.keyUse.setDown(true));
        at(314, mc -> shot(mc, "282_bay_spraying"));
        at(316, mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        at(324, mc -> shot(mc, "283_bay_third_person"));
        at(326, mc -> {
            mc.options.keyUse.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
        });
        at(328, mc -> look(mc, 11.6, -60.0, -21.4, 200.0F, 24.0F));
        at(344, mc -> shot(mc, "284_wash_bay"));
        // the items
        at(346, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().clearContent();
            give(player, ModItems.CAR_WASH.get(), 1);
            give(player, ModItems.WASH_BAY.get(), 1);
            give(player, ModItems.PRESSURE_WASHER.get(), 1);
            CarEntity dirty = spawned(player.serverLevel(), CarType.HATCHBACK, 30.0, -30.0, 0.0F, 0.6);
            dirty.setDirt(0.8F);
            player.getInventory().add(dirty.toItem());
            dirty.discard();
        }));
        at(350, mc -> {
            mc.options.hideGui = false;
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        });
        at(353, mc -> hoverOn(mc, 2, 2));
        at(358, mc -> shot(mc, "285_wash_items"));
        at(360, mc -> hoverOn(mc, 8 + 3 * 18 + 8, 142 + 8));
        at(366, mc -> shot(mc, "286_dirty_car_tooltip"));
        at(368, mc -> hoverOn(mc, 8 + 2 * 18 + 8, 142 + 8));
        at(374, mc -> shot(mc, "287_lance_tooltip"));
        at(380, mc -> mc.stop());
    }

    // ---- weather: ./gradlew runClient -Pshowcase=weather ----

    private static CarEntity carAt(ServerLevel level, double x, double z) {
        return level.getEntitiesOfClass(CarEntity.class, new net.minecraft.world.phys.AABB(x - 1.5, -70, z - 1.5, x + 1.5, -40, z + 1.5)).getFirst();
    }

    private static void weatherScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                MinecraftServer server = level.getServer();
                level.setDayTime(5000);
                level.setWeatherParameters(0, 12000, true, false);
                tile(level, -10, -20, 44, 20);
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(4).withSuppressedOutput(),
                        "fillbiome 18 -64 -20 44 -48 20 minecraft:snowy_plains");
                for (int x = 19; x <= 44; x++) {
                    for (int z = -20; z <= 20; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -60, z), Blocks.SNOW.defaultBlockState());
                    }
                }
                CarEntity sedan = spawned(level, CarType.SEDAN, 0.5, 0.5, 0.0F, 0.9);
                sedan.setColor(0xC62828);
                CarEntity pickup = spawned(level, CarType.PICKUP_TRUCK, 6.5, 0.5, 0.0F, 0.9);
                pickup.setColor(0x1565C0);
                spawned(level, CarType.HATCHBACK, 12.5, 0.5, 0.0F, 0.9).setColor(0xF2F2EE);
                spawned(level, CarType.SEDAN, 28.5, 0.5, 0.0F, 0.9).setSnow(0.9F);
                spawned(level, CarType.CITY_BUS, 35.5, 0.5, 0.0F, 0.9).setSnow(0.6F);
                CarEntity off = spawned(level, CarType.OFF_ROADER, 23.0, -8.0, 0.0F, 0.9);
                off.setSnow(1.0F);
                ServerPlayer mo = extraPlayer(server, "Mo");
                mo.teleportTo(level, 6.5, -60.0, 0.5, 0.0F, 0.0F);
                mo.startRiding(pickup, true);
                player.setGameMode(GameType.SURVIVAL);
                player.startRiding(sedan, true);
            });
        });
        at(70, mc -> shot(mc, "290_rain_driver_view"));
        at(79, mc -> shot(mc, "291_rain_driver_view_2"));
        // from outside: the pickup's wipers going, the hatchback's screen collecting rain
        at(82, mc -> server(mc, player -> {
            player.stopRiding();
            player.setGameMode(GameType.CREATIVE);
        }));
        at(84, mc -> look(mc, 9.5, -58.3, 7.5, 165.0F, 12.0F));
        at(110, mc -> shot(mc, "292_wipers_outside"));
        at(116, mc -> shot(mc, "293_wipers_outside_2"));
        at(118, mc -> look(mc, 12.5, -59.3, 3.6, 180.0F, 14.0F));
        at(140, mc -> shot(mc, "294_drops_parked"));
        // spray off the tires, driving on in the rain
        at(142, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.startRiding(carAt(player.serverLevel(), 0.5, 0.5), true);
        }));
        at(146, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.keyUp.setDown(true);
            mc.options.hideGui = true;
            mc.player.setXRot(4.0F);
        });
        at(178, mc -> shot(mc, "295_tire_spray"));
        at(180, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.hideGui = false;
        });
        // snow
        at(184, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.setGameMode(GameType.CREATIVE);
            });
        });
        at(186, mc -> look(mc, 31.0, -57.6, 9.0, 160.0F, 16.0F));
        at(206, mc -> shot(mc, "296_snow_on_cars"));
        at(208, mc -> look(mc, 25.5, -58.6, -2.5, 210.0F, 22.0F));
        at(224, mc -> shot(mc, "297_snowed_in"));
        at(226, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.startRiding(carAt(player.serverLevel(), 28.5, 0.5), true);
        }));
        at(276, mc -> shot(mc, "298_snow_driver_view"));
        at(278, mc -> {
            mc.options.keyUp.setDown(true);
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.hideGui = true;
            mc.player.setXRot(4.0F);
        });
        at(300, mc -> shot(mc, "299_snow_spray"));
        at(302, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.hideGui = false;
        });
        // a thunderstorm, and lightning striking the hatchback
        at(306, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.setGameMode(GameType.CREATIVE);
                player.serverLevel().setWeatherParameters(0, 12000, true, true);
            });
        });
        at(308, mc -> look(mc, 12.5, -57.0, 12.0, 180.0F, 10.0F));
        at(340, mc -> server(mc, player -> com.reiko.cars.weather.CarWeather.strike(carAt(player.serverLevel(), 12.5, 0.5))));
        at(342, mc -> shot(mc, "300_lightning"));
        at(350, mc -> server(mc, player -> ReikoCars.LOGGER.info("Showcase weather: hatchback body {}",
                carAt(player.serverLevel(), 12.5, 0.5).condition().body())));
        at(360, mc -> mc.stop());
    }

    // ---- the GPS ----

    /** Places a business block at {@code pos}, owned by {@code owner}, and tells the GPS about it. */
    private static void business(ServerLevel level, BlockPos pos, net.minecraft.world.level.block.Block block, ServerPlayer owner) {
        BlockState state = block.defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level, pos, level.getBlockState(pos), owner, ItemStack.EMPTY);
        com.reiko.cars.gps.PlacesRegistry.get(level.getServer()).scan(level.getChunkAt(pos));
    }

    @org.jetbrains.annotations.Nullable
    private static com.reiko.cars.network.GpsPlacesPayload.Entry gpsPlace(com.reiko.cars.gps.PlaceKind kind, String owner) {
        return com.reiko.cars.gps.GpsInbox.places().stream().filter(place -> place.kind() == kind && place.owner().equals(owner)).findFirst()
                .orElse(null);
    }

    private static void gpsGoTo(Minecraft minecraft, com.reiko.cars.gps.PlaceKind kind, String owner) {
        com.reiko.cars.network.GpsPlacesPayload.Entry place = gpsPlace(kind, owner);
        if (place == null) {
            ReikoCars.LOGGER.error("Showcase GPS: no {} of {}'s", kind, owner);
            return;
        }
        com.reiko.cars.client.GpsClient.navigate(net.minecraft.network.chat.Component.translatable("gps.reikocars.place_owner", kind.displayName(),
                owner), minecraft.level.dimension(), place.pos().getBottomCenter(), true, null, kind.color, "GPS");
    }

    /** A click on the GPS screen's tab {@code index} of {@code count}. */
    private static void gpsTab(Minecraft minecraft, int index, int count) {
        int left = (minecraft.getWindow().getGuiScaledWidth() - 284) / 2;
        int top = (minecraft.getWindow().getGuiScaledHeight() - 226) / 2;
        int tabWidth = (284 - 20) / count;
        minecraft.screen.mouseClicked(left + 10 + tabWidth * index + tabWidth / 2.0, top + 28, 0);
    }

    private static void gpsScript() {
        boolean xaero = com.reiko.cars.client.GpsClient.XAERO;
        int tabs = xaero ? 4 : 3;
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                MinecraftServer server = level.getServer();
                level.setDayTime(5000);
                ServerPlayer mo = extraPlayer(server, "Mo");
                ServerPlayer sam = extraPlayer(server, "Sam");
                // A road north to Mo's gas station, with parking along it.
                for (int x = 0; x <= 6; x++) {
                    for (int z = -100; z <= 8; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ModBlocks.ASPHALT.get().defaultBlockState());
                    }
                }
                for (int z = -40; z >= -52; z -= 6) {
                    business(level, new BlockPos(-1, -60, z), ModBlocks.PARKING_METER.get(), player);
                }
                placePump(level, new BlockPos(10, -60, -92), mo, "fuel_light", 9_000, 249);
                placePump(level, new BlockPos(13, -60, -92), mo, "fuel_light", 9_000, 259);
                placePump(level, ModBlocks.DIESEL_PUMP.get(), new BlockPos(16, -60, -92), mo, "fuel_dense", 9_000, 289);
                com.reiko.cars.gps.PlacesRegistry.get(server).scan(level.getChunkAt(new BlockPos(10, -60, -92)));
                business(level, new BlockPos(20, -60, -92), ModBlocks.CHARGING_STATION.get(), mo);
                business(level, new BlockPos(24, -60, -70), ModBlocks.REPAIR_BENCH.get(), mo);
                business(level, new BlockPos(-30, -60, -40), ModBlocks.WASH_BAY.get(), mo);
                business(level, new BlockPos(90, -60, 60), ModBlocks.DEALERSHIP.get(), sam);
                business(level, new BlockPos(-60, -60, 140), ModBlocks.DMV_OFFICE.get(), sam);
                business(level, new BlockPos(150, -60, -20), ModBlocks.TUNING_BENCH.get(), sam);
                // Sam's cheaper station across town, out of diesel.
                placePump(level, new BlockPos(-150, -60, 60), sam, "fuel_light", 9_000, 219);
                placePump(level, ModBlocks.DIESEL_PUMP.get(), new BlockPos(-147, -60, 60), sam, "fuel_dense", 0, 279);
                com.reiko.cars.gps.PlacesRegistry.get(server).scan(level.getChunkAt(new BlockPos(-150, -60, 60)));

                // Your cars: the sedan you're in, and a pickup left on the far side of town.
                CarEntity sedan = spawned(level, CarType.SEDAN, 3.5, 0.5, 180.0F, 0.8);
                sedan.setOwner(player);
                sedan.setColor(0xC62828);
                CarEntity pickup = spawned(level, CarType.PICKUP_TRUCK, -180.5, 120.5, 90.0F, 0.6);
                pickup.setOwner(player);
                pickup.setColor(0x1565C0);
                CarEntity ev = spawned(level, CarType.CITY_EV, 30.5, 30.5, 0.0F, 0.9);
                ev.setOwner(player);
                ev.setColor(0xF2F2EE);
                com.reiko.cars.gps.CarLocator locator = com.reiko.cars.gps.CarLocator.get(server);
                locator.note(sedan);
                locator.note(pickup);
                locator.note(ev);
                player.setGameMode(GameType.SURVIVAL);
                player.startRiding(sedan, true);
            });
        });
        if (xaero) {
            at(30, mc -> GpsShowcaseXaero.addWaypoints(mc));
        }
        at(40, mc -> mc.setScreen(new com.reiko.cars.client.GpsScreen()));
        at(60, mc -> shot(mc, "310_gps_places"));
        at(62, mc -> {
            for (char c : "gas".toCharArray()) {
                mc.screen.charTyped(c, 0);
            }
        });
        at(70, mc -> shot(mc, "311_gps_search"));
        at(72, mc -> {
            for (int i = 0; i < 3; i++) {
                mc.screen.keyPressed(259, 0, 0); // backspace
            }
            gpsTab(mc, 1, tabs);
        });
        at(82, mc -> shot(mc, "312_gps_cars"));
        if (xaero) {
            at(84, mc -> gpsTab(mc, 2, tabs));
            at(94, mc -> shot(mc, "313_gps_waypoints"));
        }
        at(96, mc -> gpsTab(mc, tabs - 1, tabs));
        at(106, mc -> shot(mc, "314_gps_coordinates"));
        at(108, mc -> {
            gpsTab(mc, 0, tabs);
            mc.setScreen(null);
            gpsGoTo(mc, com.reiko.cars.gps.PlaceKind.GAS, "Mo");
        });
        at(140, mc -> shot(mc, "315_gps_driving"));
        at(142, mc -> {
            mc.options.keyUp.setDown(true);
            mc.options.keyLeft.setDown(true);
        });
        at(156, mc -> mc.options.keyLeft.setDown(false));
        at(196, mc -> shot(mc, "316_gps_driving_2"));
        at(198, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        at(226, mc -> shot(mc, "317_gps_third_person"));
        if (xaero) {
            at(228, mc -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                for (net.minecraft.client.KeyMapping key : mc.options.keyMappings) {
                    if (key.getName().equals("gui.xaero_open_map")) {
                        net.minecraft.client.KeyMapping.click(key.getKey());
                    }
                }
            });
            at(268, mc -> shot(mc, "318_gps_world_map"));
            at(270, mc -> mc.setScreen(null));
        }
        // On foot, back to the pickup.
        at(274, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> player.stopRiding());
            for (com.reiko.cars.network.GpsCarsPayload.Entry car : com.reiko.cars.gps.GpsInbox.cars()) {
                if (car.type() == CarType.PICKUP_TRUCK) {
                    com.reiko.cars.client.GpsClient.navigate(net.minecraft.network.chat.Component.translatable("entity.reikocars.pickup_truck"),
                            car.dimension(), car.pos().getBottomCenter(), true, car.id(), 0xFF000000 | car.color(), "PT");
                }
            }
        });
        at(300, mc -> shot(mc, "319_gps_on_foot"));
        // Driving into Mo's station: there.
        at(302, mc -> {
            gpsGoTo(mc, com.reiko.cars.gps.PlaceKind.GAS, "Mo");
            server(mc, player -> {
                // (a fresh car, facing north: a car someone's been driving keeps its own idea of where it's facing)
                CarEntity hatchback = spawned(player.serverLevel(), CarType.HATCHBACK, 13.5, -66.5, 180.0F, 0.8);
                hatchback.setOwner(player);
                player.teleportTo(player.serverLevel(), 13.5, -60.0, -64.0, 180.0F, 0.0F);
            });
        });
        at(308, mc -> server(mc, player -> player.startRiding(carAt(player.serverLevel(), 13.5, -66.5), true)));
        at(312, mc -> mc.options.keyUp.setDown(true));
        at(358, mc -> mc.options.keyUp.setDown(false));
        at(368, mc -> shot(mc, "320_gps_arrived"));
        at(370, mc -> ReikoCars.LOGGER.info("Showcase GPS: destination now {}", com.reiko.cars.client.GpsClient.destination()));
        at(378, mc -> mc.stop());
    }

    /** Some waypoints in Xaero's Minimap, to pick from. Only loaded when that mod is there. */
    private static final class GpsShowcaseXaero {
        static void addWaypoints(Minecraft minecraft) {
            xaero.hud.minimap.module.MinimapSession session = xaero.hud.minimap.BuiltInHudModules.MINIMAP.getCurrentSession();
            xaero.hud.minimap.world.MinimapWorld world = session == null ? null : session.getWorldManager().getCurrentWorld();
            if (world == null) {
                ReikoCars.LOGGER.error("Showcase GPS: no Xaero world yet");
                return;
            }
            xaero.hud.minimap.waypoint.set.WaypointSet set = world.getCurrentWaypointSet();
            set.add(new xaero.common.minimap.waypoints.Waypoint(-40, -60, 30, "Home", "H", xaero.hud.minimap.waypoint.WaypointColor.GREEN,
                    xaero.hud.minimap.waypoint.WaypointPurpose.NORMAL, false, true));
            set.add(new xaero.common.minimap.waypoints.Waypoint(120, -60, -150, "Iron mine", "M", xaero.hud.minimap.waypoint.WaypointColor.GRAY,
                    xaero.hud.minimap.waypoint.WaypointPurpose.NORMAL, false, true));
            set.add(new xaero.common.minimap.waypoints.Waypoint(-90, -60, -20, "Village", "V", xaero.hud.minimap.waypoint.WaypointColor.GOLD,
                    xaero.hud.minimap.waypoint.WaypointPurpose.NORMAL, false, true));
        }
    }

    // ---- bus stops ----

    private static com.reiko.cars.bus.BusStopBlockEntity stopAt(ServerLevel level, BlockPos pos) {
        return (com.reiko.cars.bus.BusStopBlockEntity) level.getBlockEntity(pos);
    }

    private static final BlockPos SIGN_STOP = new BlockPos(8, -60, -2);
    private static final BlockPos SHELTER_STOP = new BlockPos(9, -60, -52);

    private static void busScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                MinecraftServer server = level.getServer();
                level.setDayTime(5000);
                com.reiko.cars.config.CarsConfig.VILLAGER_CHANCE.set(1.0);
                for (int x = 0; x <= 6; x++) {
                    for (int z = -70; z <= 10; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ModBlocks.ASPHALT.get().defaultBlockState());
                    }
                }
                for (int x = 7; x <= 11; x++) {
                    for (int z = -70; z <= 10; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), Blocks.SMOOTH_STONE.defaultBlockState());
                    }
                }
                // Main St: a sign, facing the road; Oak Ave: a shelter, open to the road.
                BlockState sign = ModBlocks.BUS_STOP_SIGN.get().defaultBlockState().setValue(com.reiko.cars.bus.BusStopSignBlock.FACING, Direction.WEST);
                level.setBlockAndUpdate(SIGN_STOP, sign);
                sign.getBlock().setPlacedBy(level, SIGN_STOP, sign, player, ItemStack.EMPTY);
                BlockState shelter = ModBlocks.BUS_SHELTER.get().defaultBlockState().setValue(com.reiko.cars.bus.BusShelterBlock.FACING, Direction.WEST);
                level.setBlockAndUpdate(SHELTER_STOP, shelter);
                shelter.getBlock().setPlacedBy(level, SHELTER_STOP, shelter, player, ItemStack.EMPTY);
                com.reiko.cars.bus.BusStopService.configure(player, stopAt(level, SIGN_STOP), "Main St", new int[] {1, 1});
                com.reiko.cars.bus.BusStopService.configure(player, stopAt(level, SHELTER_STOP), "Oak Ave", new int[] {1, 2, 4, 3});
                // Villagers by the shelter, and Mo waiting at Main St.
                for (double z : new double[] {-48.5, -54.5}) {
                    net.minecraft.world.entity.npc.Villager villager = net.minecraft.world.entity.EntityType.VILLAGER.create(level);
                    villager.moveTo(7.5, -60.0, z, 90.0F, 0.0F);
                    villager.setNoAi(true);
                    level.addFreshEntity(villager);
                }
                ServerPlayer mo = extraPlayer(server, "Mo");
                mo.teleportTo(level, 7.5, -60.0, -0.5, 90.0F, 0.0F);
                com.reiko.cars.bus.BusService.useStop(mo, stopAt(level, SIGN_STOP), false);
                // The bus, on route 1, free rides (Mo's dummy connection can't be shown the fare screen).
                CarEntity bus = spawned(level, CarType.CITY_BUS, 4.5, 6.5, 180.0F, 0.9);
                bus.setOwner(player);
                bus.fares().setPrices(0, 0);
                bus.busLine().setRoute(1);
                player.getInventory().setItem(0, new ItemStack(ModItems.BUS_STOP_SIGN.get()));
                player.getInventory().setItem(1, new ItemStack(ModItems.BUS_SHELTER.get()));
                player.setGameMode(GameType.CREATIVE);
            });
        });
        at(22, mc -> mc.player.getInventory().selected = 8); // an empty hand
        // The sign, and the shelter, from the road
        at(30, mc -> look(mc, 5.6, -59.1, -1.5, -90.0F, 14.0F));
        at(50, mc -> shot(mc, "330_bus_stop_sign"));
        at(52, mc -> look(mc, 5.0, -59.3, -51.0, -90.0F, 12.0F));
        at(72, mc -> shot(mc, "331_bus_shelter"));
        // Someone sitting on the bench
        at(74, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            ServerPlayer sam = extraPlayer(level.getServer(), "Sam");
            sam.teleportTo(level, 8.5, -60.0, -51.5, 90.0F, 0.0F);
            BlockPos bench = SHELTER_STOP.relative(Direction.SOUTH, 1);
            com.reiko.cars.bus.BusService.sit(sam, stopAt(level, SHELTER_STOP), level.getBlockState(bench), bench);
        }));
        at(76, mc -> look(mc, 5.5, -59.4, -53.5, -60.0F, 10.0F));
        at(96, mc -> shot(mc, "332_bus_shelter_bench"));
        // The owner's screens: the stop's, and the bus's route
        at(98, mc -> server(mc, player -> com.reiko.cars.bus.BusStopMenu.open(player, stopAt(player.serverLevel(), SHELTER_STOP))));
        at(110, mc -> shot(mc, "333_bus_stop_screen"));
        at(112, mc -> {
            mc.setScreen(null);
            look(mc, 7.5, -60.0, 6.5, 90.0F, 10.0F);
        });
        at(116, mc -> server(mc, player -> com.reiko.cars.fare.FareSettingsMenu.open(player, carAt(player.serverLevel(), 4.5, 6.5))));
        at(128, mc -> shot(mc, "334_bus_route_screen"));
        // Driving, at Main St: the route on the dashboard and [G] Open doors
        at(130, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(carAt(player.serverLevel(), 4.5, 6.5), true);
            });
        });
        at(154, mc -> shot(mc, "335_bus_at_main_st"));
        at(156, mc -> server(mc, com.reiko.cars.trailer.Hitching::use)); // the doors: Mo gets on
        at(162, mc -> server(mc, player -> {
            ServerPlayer mo = player.server.getPlayerList().getPlayerByName("Mo");
            com.reiko.cars.trailer.Hitching.use(mo); // and rings for the next stop
        }));
        at(170, mc -> shot(mc, "336_bus_stop_requested"));
        // Driving on to Oak Ave, and stopping by it
        for (int t = 172; t < 360; t++) {
            at(t, mc -> {
                if (!(mc.player.getVehicle() instanceof CarEntity bus)) {
                    return;
                }
                boolean there = bus.getZ() < -40.0;
                mc.options.keyUp.setDown(!there);
                mc.options.keyDown.setDown(there && bus.displaySpeed() > 0.02);
            });
        }
        at(360, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(false);
        });
        at(376, mc -> server(mc, com.reiko.cars.trailer.Hitching::use)); // Mo gets off, the villagers get on
        at(380, mc -> shot(mc, "337_bus_at_oak_ave"));
        at(382, mc -> server(mc, player -> ReikoCars.LOGGER.info("Showcase bus: passengers {}",
                player.getVehicle() == null ? "none" : player.getVehicle().getPassengers())));
        at(384, mc -> {
            CarEntity bus = (CarEntity) mc.player.getVehicle();
            double z = bus == null ? -49.0 : bus.getZ();
            server(mc, player -> player.stopRiding());
            look(mc, -2.5, -58.6, z + 1.0, -90.0F, 6.0F);
        });
        at(404, mc -> shot(mc, "338_bus_villagers_aboard"));
        at(406, mc -> mc.setScreen(new com.reiko.cars.client.GpsScreen()));
        at(412, mc -> {
            for (char c : "bus".toCharArray()) {
                mc.screen.charTyped(c, 0);
            }
        });
        at(420, mc -> shot(mc, "339_bus_stops_gps"));
        at(422, mc -> {
            mc.screen.keyPressed(259, 0, 0);
            mc.screen.keyPressed(259, 0, 0);
            mc.screen.keyPressed(259, 0, 0);
            mc.setScreen(null);
        });
        // Sitting on the bench yourself
        at(424, mc -> server(mc, player -> {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.teleportTo(player.serverLevel(), 8.0, -60.0, -50.5, 90.0F, 0.0F);
            BlockPos bench = SHELTER_STOP.relative(Direction.SOUTH, 2);
            com.reiko.cars.bus.BusService.sit(player, stopAt(player.serverLevel(), SHELTER_STOP), player.serverLevel().getBlockState(bench), bench);
        }));
        at(428, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            mc.player.setXRot(10.0F);
        });
        at(446, mc -> shot(mc, "340_bus_shelter_sitting"));
        at(448, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().setDayTime(18000);
            });
        });
        at(452, mc -> look(mc, 7.0, -59.0, -44.0, -162.0F, 10.0F));
        at(476, mc -> shot(mc, "341_bus_shelter_night"));
        at(478, mc -> look(mc, 5.6, -59.1, -1.5, -90.0F, 14.0F));
        at(500, mc -> shot(mc, "342_bus_stop_sign_night"));
        at(508, mc -> mc.stop());
    }

    // ---- crash damage: ./gradlew runClient -Pshowcase=damage ----

    /** A {@code type} at (x, z), facing {@code yaw}, with crash damage {@code damage} and its engine at {@code engine}. */
    private static CarEntity wreck(ServerLevel level, ServerPlayer owner, CarType type, double x, double z, float yaw, float engine,
                                   com.reiko.cars.car.CarDamage damage) {
        CarEntity car = spawned(level, type, x, z, yaw, 0.8);
        car.setOwner(owner);
        float body = 1.0F - Math.min(0.95F, damage.worstDent() * 0.5F);
        car.setCondition(new com.reiko.cars.car.CarCondition(1.0F, engine, 1.0F, 1.0F, body, damage));
        return car;
    }

    private static void damageScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                for (int x = -10; x <= 40; x++) {
                    for (int z = -12; z <= 12; z++) {
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ModBlocks.ASPHALT.get().defaultBlockState());
                    }
                }
                com.reiko.cars.car.CarDamage none = com.reiko.cars.car.CarDamage.NONE;
                // A head-on crash: the front crumpled, the windshield cracked, both headlights smashed, the engine smoking.
                wreck(level, player, CarType.SEDAN, 0.5, 0.5, 0.0F, 0.12F, none.withDent(com.reiko.cars.car.CarDamage.Zone.FRONT, 0.9F)
                        .withWindow(com.reiko.cars.car.CarDamage.WINDSHIELD, com.reiko.cars.car.CarDamage.CRACKED)
                        .withLight(com.reiko.cars.car.CarDamage.FRONT_RIGHT, true));
                // A side swipe: the left side caved in, its window shattered, a taillight gone.
                wreck(level, player, CarType.SEDAN, 6.5, 0.5, 0.0F, 1.0F, none.withDent(com.reiko.cars.car.CarDamage.Zone.LEFT, 0.85F)
                        .withWindow(com.reiko.cars.car.CarDamage.LEFT_WINDOW, com.reiko.cars.car.CarDamage.SHATTERED)
                        .withLight(com.reiko.cars.car.CarDamage.REAR_LEFT, true));
                // Rear-ended: the back crumpled and its window shattered, the taillights smashed.
                wreck(level, player, CarType.PICKUP_TRUCK, 12.5, 0.5, 0.0F, 1.0F, none.withDent(com.reiko.cars.car.CarDamage.Zone.REAR, 0.8F)
                        .withWindow(com.reiko.cars.car.CarDamage.BACK_WINDOW, com.reiko.cars.car.CarDamage.SHATTERED)
                        .withLight(com.reiko.cars.car.CarDamage.REAR_LEFT, true).withLight(com.reiko.cars.car.CarDamage.REAR_RIGHT, true));
                // A fender bender: a light dent and a cracked windshield.
                wreck(level, player, CarType.SPORTS_CAR, 18.5, 0.5, 0.0F, 1.0F, none.withDent(com.reiko.cars.car.CarDamage.Zone.FRONT, 0.3F)
                        .withWindow(com.reiko.cars.car.CarDamage.WINDSHIELD, com.reiko.cars.car.CarDamage.CRACKED)
                        .withLight(com.reiko.cars.car.CarDamage.FRONT_RIGHT, true));
                // A wrecked bus front, and a bent motorcycle.
                wreck(level, player, CarType.CITY_BUS, 26.5, 0.5, 0.0F, 0.3F, none.withDent(com.reiko.cars.car.CarDamage.Zone.FRONT, 0.7F)
                        .withDent(com.reiko.cars.car.CarDamage.Zone.RIGHT, 0.5F)
                        .withWindow(com.reiko.cars.car.CarDamage.WINDSHIELD, com.reiko.cars.car.CarDamage.SHATTERED));
                wreck(level, player, CarType.SPORT_BIKE, 33.5, 0.5, 0.0F, 1.0F, none.withDent(com.reiko.cars.car.CarDamage.Zone.FRONT, 0.8F)
                        .withLight(com.reiko.cars.car.CarDamage.FRONT_LEFT, true).withLight(com.reiko.cars.car.CarDamage.FRONT_RIGHT, true));
                // And one untouched, to compare.
                spawned(level, CarType.SEDAN, -5.5, 0.5, 0.0F, 0.8).setOwner(player);
                level.setBlockAndUpdate(new BlockPos(3, -60, -4), ModBlocks.REPAIR_BENCH.get().defaultBlockState()
                        .setValue(RepairBenchBlock.FACING, Direction.SOUTH));
                EconomyService.INSTANCE.ensureAccount(player.server, player.getUUID(), player.getGameProfile().getName());
                Purse.give(player, 5_000);
                player.setGameMode(GameType.CREATIVE);
            });
        });
        // The line-up from the front, then from the back
        at(60, mc -> look(mc, 14.0, -57.6, 12.0, 180.0F, 14.0F));
        at(84, mc -> shot(mc, "370_damage_front"));
        at(86, mc -> look(mc, 14.0, -57.6, -11.5, 0.0F, 14.0F));
        at(110, mc -> shot(mc, "371_damage_back"));
        // Close up: the head-on crash, the side swipe, the rear end, the bus
        at(112, mc -> look(mc, 2.6, -58.6, 5.2, 155.0F, 16.0F));
        at(132, mc -> shot(mc, "372_damage_head_on"));
        at(134, mc -> look(mc, 10.2, -58.8, 2.4, 105.0F, 10.0F));
        at(154, mc -> shot(mc, "373_damage_side"));
        at(156, mc -> look(mc, 14.4, -58.6, -4.6, 25.0F, 18.0F));
        at(176, mc -> shot(mc, "374_damage_rear"));
        at(178, mc -> look(mc, 29.5, -57.8, 9.5, 160.0F, 12.0F));
        at(198, mc -> shot(mc, "375_damage_bus"));
        // Inside the head-on car: the cracked windshield, and smoke from the hood
        at(200, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.startRiding(carAt(player.serverLevel(), 0.5, 0.5), true);
        }));
        at(204, mc -> {
            mc.options.hideGui = false;
            mc.player.setXRot(4.0F);
        });
        at(230, mc -> shot(mc, "376_damage_windshield"));
        // At night, from in front: one car's headlights gone, the engine smoking
        at(232, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            server(mc, player -> player.serverLevel().setDayTime(18_000));
        });
        at(262, mc -> shot(mc, "377_damage_night"));
        // The repair bench: seven parts now
        at(264, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = false;
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().setDayTime(5000);
                player.teleportTo(player.serverLevel(), 2.5, -60.0, -2.5, 180.0F, 30.0F);
            });
        });
        at(270, mc -> server(mc, player -> com.reiko.cars.repair.RepairBenchMenu.open(player,
                (com.reiko.cars.repair.RepairBenchBlockEntity) player.level().getBlockEntity(new BlockPos(3, -60, -4)))));
        at(290, mc -> shot(mc, "378_damage_bench"));
        at(296, mc -> mc.stop());
    }

    // ---- the road paver: ./gradlew runClient -Pshowcase=paver ----

    /** The ground's top in the paver's scene: raised six blocks over the flat world's, so there's depth for a ravine. */
    private static final int PAVER_GROUND = -55;

    /** The mod's advancements: a toast as one's earned, then the tab, about half earned. */
    private static void advancementsScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                // A stretch of road with a dashed line, and a sedan on it.
                for (int x = -14; x <= 14; x++) {
                    for (int z = 2; z <= 6; z++) {
                        BlockState road = ModBlocks.ASPHALT.get().defaultBlockState();
                        if (z == 4 && Math.floorMod(x, 2) == 0) {
                            road = road.setValue(com.reiko.cars.road.Asphalt.MARKING, com.reiko.cars.road.RoadMarking.CENTER_DASHED)
                                    .setValue(com.reiko.cars.road.Asphalt.FACING, net.minecraft.core.Direction.EAST);
                        }
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), road);
                    }
                }
                spawned(level, CarType.SEDAN, 2.5, 5.5, 270.0F, 0.6);
                // About half the tab earned already.
                for (String event : new String[] {"drive", "fuel", "charge", "buy_car", "license", "plate", "crash", "repair", "hitch", "tune",
                        "job", "job_taxi_ride", "garage", "wash"}) {
                    com.reiko.cars.advancement.CarAdvancements.award(player, event);
                }
                com.reiko.cars.advancement.CarAdvancements.reach(player, "trip", 1200.0);
            });
            look(mc, -5.0, -58.6, 0.0, 300.0F, 14.0F);
        });
        at(50, mc -> {
            mc.getToasts().clear();
            mc.options.hideGui = false; // toasts are part of the GUI
            mc.gameRenderer.setRenderHand(false);
        });
        // A fifth car: Fleet Owner.
        at(60, mc -> server(mc, player -> com.reiko.cars.advancement.CarAdvancements.reach(player, "fleet", 5.0)));
        at(82, mc -> mc.gui.getChat().clearMessages(false));
        at(84, mc -> shot(mc, "395_advancement_toast"));
        at(90, mc -> {
            mc.getToasts().clear();
            net.minecraft.client.multiplayer.ClientAdvancements advancements = mc.player.connection.getAdvancements();
            mc.setScreen(new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(advancements));
            advancements.setSelectedTab(advancements.get(ReikoCars.id("root")), true);
        });
        at(92, mc -> {
            // The pointer off in the corner (opening the screen put it in the middle), so it isn't over an advancement
            // with its tooltip up.
            try {
                for (String name : new String[] {"xpos", "ypos"}) {
                    java.lang.reflect.Field field = net.minecraft.client.MouseHandler.class.getDeclaredField(name);
                    field.setAccessible(true);
                    field.setDouble(mc.mouseHandler, 1.0);
                }
            } catch (ReflectiveOperationException e) {
                ReikoCars.LOGGER.warn("Couldn't move the pointer", e);
            }
        });
        at(110, mc -> shot(mc, "396_advancements"));
        at(112, mc -> mc.screen.mouseScrolled(0.0, 0.0, 0.0, 10.0));
        at(122, mc -> shot(mc, "397_advancements_top"));
        at(124, mc -> mc.screen.mouseScrolled(0.0, 0.0, 0.0, -20.0));
        at(134, mc -> shot(mc, "398_advancements_bottom"));
        at(140, mc -> mc.stop());
    }

    private static void paverScript() {
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(4000);
                level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                player.setGameMode(GameType.CREATIVE);
                BlockState dirt = Blocks.DIRT.defaultBlockState();
                BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
                for (int x = -24; x <= 104; x++) {
                    for (int z = -34; z <= 34; z++) {
                        // Raised ground, a hill across the way, and a ravine with a stream in it.
                        int top = PAVER_GROUND;
                        int hill = 4 - (int) Math.round(Math.abs(x - 29) * 0.8);
                        if (hill > 0) {
                            top += hill;
                        }
                        boolean ravine = x >= 50 && x <= 57;
                        for (int y = -62; y <= top + 1; y++) {
                            BlockPos pos = new BlockPos(x, y, z);
                            BlockState state;
                            if (ravine) {
                                state = y <= -63 ? dirt : y <= -61 ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                            } else if (y > top) {
                                state = Blocks.AIR.defaultBlockState();
                            } else if (hill > 0 && y > PAVER_GROUND - 1 && y < top) {
                                state = Blocks.STONE.defaultBlockState();
                            } else {
                                state = y == top ? grass : dirt;
                            }
                            level.setBlock(pos, state, 2);
                        }
                    }
                }
                // Two trees in the way, and one beside it.
                for (int[] tree : new int[][] {{10, 3}, {16, -5}, {4, 12}}) {
                    for (int y = PAVER_GROUND + 1; y <= PAVER_GROUND + 5; y++) {
                        level.setBlock(new BlockPos(tree[0], y, tree[1]), Blocks.OAK_LOG.defaultBlockState(), 2);
                    }
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            for (int dy = 4; dy <= 6; dy++) {
                                BlockPos leaf = new BlockPos(tree[0] + dx, PAVER_GROUND + dy, tree[1] + dz);
                                if ((dx != 0 || dz != 0 || dy == 6) && Math.abs(dx) + Math.abs(dz) + (dy == 6 ? 1 : 0) <= 3) {
                                    level.setBlock(leaf, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 2);
                                }
                            }
                        }
                    }
                }
                double y = PAVER_GROUND + 1.0;
                CarEntity paver = ModEntities.car(CarType.ROAD_PAVER).create(level);
                paver.moveTo(-14.5, y, 0.5, 270.0F, 0.0F); // facing east
                paver.setFuel(CarType.ROAD_PAVER.tankCapacity());
                paver.setOwner(player);
                level.addFreshEntity(paver);
                paver.bed().setItem(0, new ItemStack(ModItems.ASPHALT.get(), 64));
                paver.bed().setItem(1, new ItemStack(ModItems.ASPHALT.get(), 64));
                paver.bed().setItem(2, new ItemStack(ModItems.ASPHALT.get(), 64));
                paver.bed().setItem(3, new ItemStack(ModItems.ROAD_PAINT.get()));
                paver.bed().setItem(4, new ItemStack(net.minecraft.world.item.Items.SMOOTH_STONE_SLAB, 64));
                paver.bed().setItem(5, new ItemStack(net.minecraft.world.item.Items.POLISHED_ANDESITE_SLAB, 64));
                paver.bed().setItem(6, new ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 64));
                paver.bed().setItem(7, new ItemStack(ModItems.STREET_POLE.get(), 32));
                paver.bed().setItem(8, new ItemStack(ModItems.STREET_LAMP.get(), 8));
                // A second paver, for a road at 45 degrees across the first, once that's done.
                CarEntity diagonal = ModEntities.car(CarType.ROAD_PAVER).create(level);
                diagonal.moveTo(60.5, y, 18.5, 135.0F, 0.0F); // facing north-west: over the ravine and across the first road
                diagonal.setFuel(CarType.ROAD_PAVER.tankCapacity());
                diagonal.setOwner(player);
                diagonal.setPaverSettings(new com.reiko.cars.road.PaverSettings(5, com.reiko.cars.road.PaverSettings.Center.DOUBLE, 1, true,
                        com.reiko.cars.road.PaverSettings.Sides.NONE, 1, 0, com.reiko.cars.road.PaverSettings.LampSides.BOTH, true, true));
                level.addFreshEntity(diagonal);
                player.teleportTo(level, -8.0, y + 1.0, -5.5, 120.0F, 18.0F);
            });
        });
        // The paver, parked, then its screen
        at(70, mc -> look(mc, -10.5, PAVER_GROUND + 2.8, -3.0, 50.0F, 16.0F));
        at(95, mc -> shot(mc, "380_paver"));
        at(97, mc -> look(mc, -19.5, PAVER_GROUND + 3.2, 4.0, 235.0F, 16.0F));
        at(120, mc -> shot(mc, "381_paver_back"));
        at(122, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> com.reiko.cars.road.PaverMenu.open(player, carAt(player.serverLevel(), -14.5, 0.5)));
        });
        at(140, mc -> shot(mc, "382_paver_screen"));
        // A stand-in driver takes it east, laying road, while the camera watches from beside it.
        at(142, mc -> {
            mc.player.closeContainer();
            mc.options.hideGui = true;
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                // Someone else at the wheel, so the player's camera is free: a stand-in player, logged in as the game tests do.
                MinecraftServer server = level.getServer();
                com.mojang.authlib.GameProfile profile = new com.mojang.authlib.GameProfile(java.util.UUID.fromString("5e1e5f2a-7a5e-4c1d-9a11-0d0d0d0d0d01"),
                        "Paver_Driver");
                net.minecraft.server.network.CommonListenerCookie cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
                ServerPlayer driver = new ServerPlayer(server, level, profile, cookie.clientInformation());
                net.minecraft.network.Connection connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
                new io.netty.channel.embedded.EmbeddedChannel(connection);
                try {
                    server.getPlayerList().placeNewPlayer(connection, driver, cookie);
                } catch (UnsupportedOperationException e) {
                    // BuildCraft's login packet: the stand-in's in by then.
                }
                driver.setGameMode(GameType.CREATIVE);
                CarEntity paver = carAt(level, -14.5, 0.5);
                PAVER[0] = paver.getId();
                PAVER[1] = 0;
                driver.moveTo(paver.getX(), paver.getY(), paver.getZ());
                driver.startRiding(paver, true);
                com.reiko.cars.road.RoadPaver.toggle(driver, paver);
            });
        });
        // East through the hill and over the ravine, then round a bend to the south (12.7 blocks out), and on south.
        for (int t = 146; t < 698; t++) {
            at(t, mc -> server(mc, player -> {
                CarEntity paver = (CarEntity) player.serverLevel().getEntity(PAVER[0]);
                boolean turning = paver.getX() > 62.0 && PAVER[1] < 100;
                if (turning) {
                    PAVER[1]++;
                }
                paverStep(paver, turning ? 0.9F : 0.0F);
            }));
        }
        at(206, mc -> look(mc, -7.0, PAVER_GROUND + 4.5, -6.5, 311.0F, 22.0F));
        at(226, mc -> shot(mc, "383_paving"));
        at(300, mc -> look(mc, 30.0, PAVER_GROUND + 6.0, -4.5, 58.0F, 26.0F));
        at(332, mc -> shot(mc, "384_paving_hill"));
        at(450, mc -> look(mc, 54.5, PAVER_GROUND - 5.0, -10.0, 15.0F, -20.0F));
        at(482, mc -> shot(mc, "385_paving_bridge"));
        at(588, mc -> look(mc, 57.0, PAVER_GROUND + 9.0, 1.0, 293.0F, 27.0F));
        at(612, mc -> shot(mc, "392_paving_bend"));
        at(700, mc -> server(mc, player -> {
            CarEntity paver = (CarEntity) player.serverLevel().getEntity(PAVER[0]);
            if (paver.getControllingPassenger() instanceof net.minecraft.server.level.ServerPlayer driver) {
                com.reiko.cars.road.RoadPaver.toggle(driver, paver);
                driver.stopRiding();
            }
        }));
        // The other paver at 45 degrees: the player drives it a little (the dashboard says what G does), then it's finished off.
        at(704, mc -> server(mc, player -> {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            CarEntity diagonal = carAt(player.serverLevel(), 60.5, 18.5);
            player.startRiding(diagonal, true);
            com.reiko.cars.road.RoadPaver.toggle(player, diagonal);
        }));
        at(710, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.player.setXRot(25.0F);
            mc.options.keyUp.setDown(true);
        });
        at(760, mc -> shot(mc, "386_paving_hud"));
        at(762, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.hideGui = true;
            server(mc, player -> {
                CarEntity diagonal = (CarEntity) player.getVehicle();
                for (int i = 0; i < 400 && diagonal.paving() && diagonal.getZ() > -14.0; i++) {
                    paverStep(diagonal, 0.0F);
                }
                com.reiko.cars.road.RoadPaver.toggle(player, diagonal);
                player.stopRiding();
            });
        });
        // Looking back: down the road, the cut through the hill, the bridge, the crossing, and at night
        at(772, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            look(mc, -6.0, PAVER_GROUND + 12.0, -9.0, 285.0F, 28.0F);
        });
        at(800, mc -> shot(mc, "387_road"));
        at(802, mc -> look(mc, 18.0, PAVER_GROUND + 9.0, -16.0, 300.0F, 22.0F));
        at(830, mc -> shot(mc, "388_road_cut"));
        at(832, mc -> look(mc, 53.5, PAVER_GROUND - 5.0, -12.5, 0.0F, -16.0F));
        at(860, mc -> shot(mc, "389_road_bridge"));
        at(862, mc -> look(mc, 49.0, PAVER_GROUND + 4.0, -14.0, 338.0F, 18.0F));
        at(890, mc -> shot(mc, "393_bridge_railings"));
        at(892, mc -> look(mc, 54.0, PAVER_GROUND + 18.0, 24.0, 158.0F, 50.0F));
        at(920, mc -> shot(mc, "390_road_diagonal"));
        at(922, mc -> look(mc, 64.0, PAVER_GROUND + 22.0, 24.0, 194.0F, 55.0F));
        at(950, mc -> shot(mc, "394_road_bend"));
        at(952, mc -> {
            look(mc, 2.0, PAVER_GROUND + 2.6, -5.0, 280.0F, 6.0F);
            server(mc, player -> player.serverLevel().setDayTime(18_000));
        });
        at(990, mc -> shot(mc, "391_road_night"));
        at(996, mc -> mc.stop());
    }

    /** The stand-in driver's paver's entity id, and how many steps of its bend it's made. */
    private static final int[] PAVER = {-1, 0};

    /**
     * Moves a paver a fifth of a block the way it faces, turning {@code turn} degrees about its drive wheels as a driven
     * one does, onto the ground there (nothing moves a car on the server but its driver's game), and paves.
     */
    private static void paverStep(CarEntity paver, float turn) {
        net.minecraft.world.phys.Vec3 before = paver.forward().scale(-paver.carType().pivotBack());
        paver.setYRot(paver.getYRot() + turn);
        net.minecraft.world.phys.Vec3 shift = before.subtract(paver.forward().scale(-paver.carType().pivotBack()));
        net.minecraft.world.phys.Vec3 at = paver.position().add(shift).add(paver.forward().scale(0.2));
        ServerLevel level = (ServerLevel) paver.level();
        double y = at.y;
        for (int by = (int) Math.floor(at.y) + 2; by >= (int) Math.floor(at.y) - 3; by--) {
            BlockPos pos = BlockPos.containing(at.x, by, at.z);
            net.minecraft.world.phys.shapes.VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (!shape.isEmpty()) {
                y = by + shape.max(Direction.Axis.Y);
                break;
            }
        }
        paver.setPos(at.x, y, at.z);
        com.reiko.cars.road.RoadPaver.tick(paver);
    }

    // ---- the construction machines at work: ./gradlew runClient -Pshowcase=machines ----

    /** The site's vehicles: the excavator and its truck, the bulldozer, the loader and its truck, the crane and what it lifts. */
    private static final CarEntity[] SITE = new CarEntity[7];
    private static final double SITE_Y = PAVER_GROUND + 1.0;
    /** Whoever's working them, so the player's camera is free. */
    private static ServerPlayer crew;

    /** A stand-in player, logged in as the game tests do it. */
    private static ServerPlayer standIn(ServerLevel level, String id, String name) {
        MinecraftServer server = level.getServer();
        com.mojang.authlib.GameProfile profile = new com.mojang.authlib.GameProfile(java.util.UUID.fromString(id), name);
        net.minecraft.server.network.CommonListenerCookie cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(server, level, profile, cookie.clientInformation());
        net.minecraft.network.Connection connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        try {
            server.getPlayerList().placeNewPlayer(connection, player, cookie);
        } catch (UnsupportedOperationException e) {
            // BuildCraft's login packet: the stand-in's in by then.
        }
        player.setGameMode(GameType.CREATIVE);
        return player;
    }

    private static CarEntity onSite(ServerLevel level, CarType type, ServerPlayer owner, double x, double z, float yaw) {
        CarEntity car = spawned(level, type, x, z, yaw, 0.9);
        car.moveTo(x, SITE_Y, z, yaw, 0.0F);
        car.setOwner(owner);
        return car;
    }

    /** The crew gets in one and starts it working. */
    private static void start(int time, int which) {
        at(time, mc -> server(mc, player -> {
            crew.stopRiding();
            crew.moveTo(SITE[which].getX(), SITE[which].getY(), SITE[which].getZ());
            crew.startRiding(SITE[which], true);
        }));
        at(time + 12, mc -> server(mc, player -> SITE[which].machine().toggle(crew)));
    }

    /** From {@code from} to {@code to}, the crew looks at a place, holding {@code buttons}, driving on if {@code ahead}. */
    private static void operate(int from, int to, int which, double x, double y, double z, int buttons, boolean ahead) {
        for (int t = from; t < to; t++) {
            at(t, mc -> server(mc, player -> {
                CarEntity car = SITE[which];
                if (ahead && !car.machine().blocked()) {
                    net.minecraft.world.phys.Vec3 next = car.position().add(car.forward().scale(0.14));
                    double ground = com.reiko.cars.construction.Earthworks.groundUnder(car.level(), next.add(0.0, 1.2, 0.0), 6);
                    car.setPos(next.x, Double.isNaN(ground) ? next.y : ground, next.z);
                }
                crew.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, new net.minecraft.world.phys.Vec3(x, y, z));
                car.machine().press(crew, buttons);
            }));
        }
    }

    private static void machinesScript() {
        final int dig = com.reiko.cars.construction.Machine.PRIMARY;
        final int tip = com.reiko.cars.construction.Machine.SECONDARY;
        at(20, mc -> {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(4000);
                level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                player.setGameMode(GameType.CREATIVE);
                for (int x = -34; x <= 62; x++) {
                    for (int z = -26; z <= 34; z++) {
                        for (int y = -62; y <= PAVER_GROUND; y++) {
                            level.setBlock(new BlockPos(x, y, z), (y == PAVER_GROUND ? Blocks.GRASS_BLOCK : y < PAVER_GROUND - 2 ? Blocks.STONE : Blocks.DIRT)
                                    .defaultBlockState(), 2);
                        }
                    }
                }
                // For the bulldozer: a bank across its way, and a ditch behind that. For the loader: a pile of gravel.
                for (int x = -26; x <= -9; x++) {
                    for (int z = -5; z <= 3; z++) {
                        int high = Math.min(3, Math.min(z + 6, 4 - z));
                        for (int y = 1; y <= high; y++) {
                            level.setBlock(new BlockPos(x, PAVER_GROUND + y, z), (y == high ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
                        }
                    }
                    for (int z = 11; z <= 13; z++) {
                        level.setBlock(new BlockPos(x, PAVER_GROUND, z), Blocks.AIR.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(x, PAVER_GROUND - 1, z), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                for (int x = 18; x <= 27; x++) {
                    for (int z = 2; z <= 10; z++) {
                        int high = (int) Math.round(3.4 - Math.hypot((x - 22) * 0.55, (z - 6) * 0.7));
                        for (int y = 1; y <= high; y++) {
                            level.setBlock(new BlockPos(x, PAVER_GROUND + y, z), Blocks.GRAVEL.defaultBlockState(), 2);
                        }
                    }
                }
                level.setBlock(new BlockPos(48, PAVER_GROUND + 1, 8), Blocks.BARREL.defaultBlockState(), 3);
                crew = standIn(level, "5e1e5f2a-7a5e-4c1d-9a11-0d0d0d0d0d02", "Site_Foreman");
                SITE[0] = onSite(level, CarType.EXCAVATOR, player, 0.5, 0.5, 0.0F);
                SITE[1] = onSite(level, CarType.DUMP_TRUCK, player, 7.5, 1.5, 0.0F);
                SITE[2] = onSite(level, CarType.BULLDOZER, player, -17.5, -14.5, 0.0F);
                SITE[3] = onSite(level, CarType.WHEEL_LOADER, player, 22.5, -6.5, 0.0F);
                SITE[4] = onSite(level, CarType.DUMP_TRUCK, player, 32.5, -6.5, 0.0F);
                SITE[5] = onSite(level, CarType.CRANE, player, 42.5, -4.5, 0.0F);
                SITE[6] = onSite(level, CarType.SEDAN, player, 42.5, 8.5, 90.0F);
                player.teleportTo(level, -8.0, SITE_Y + 4.0, 10.0, 220.0F, 20.0F);
            });
        });
        // ---- the excavator: digging, and into the truck
        at(70, mc -> aim(mc, 1.5, SITE_Y + 1.6, 3.0, -7.5, 3.0, 6.5));
        start(70, 0);
        operate(84, 100, 0, 0.5, SITE_Y, 7.0, 0, false);
        at(99, mc -> shot(mc, "400_excavator_ready"));
        operate(100, 160, 0, 0.5, SITE_Y, 7.0, dig, false);
        for (int i = 0; i < 4; i++) {
            String name = "401_excavator_bite" + i;
            at(112 + i * 5, mc -> shot(mc, name));
        }
        operate(160, 200, 0, 2.5, SITE_Y, 6.0, dig, false);
        operate(200, 240, 0, -1.5, SITE_Y, 6.0, dig, false);
        at(236, mc -> shot(mc, "402_excavator_full"));
        operate(240, 275, 0, 7.5, SITE_Y + 1.8, 0.0, 0, false);
        operate(275, 312, 0, 7.5, SITE_Y + 1.8, 0.0, tip, false);
        at(250, mc -> aim(mc, 4.0, SITE_Y + 2.0, 1.5, 3.0, 4.5, 9.5));
        at(289, mc -> shot(mc, "403_excavator_tipping"));
        at(300, mc -> aim(mc, 7.5, SITE_Y + 2.0, 0.0, 5.0, 5.5, -6.0));
        at(311, mc -> shot(mc, "404_truck_loaded"));
        // ---- the bulldozer: through a bank, and over a ditch
        at(314, mc -> aim(mc, -17.5, SITE_Y + 1.5, -5.0, -8.0, 5.0, 4.0));
        start(314, 2);
        operate(330, 640, 2, -17.5, SITE_Y, 30.0, 0, true);
        at(420, mc -> shot(mc, "405_bulldozer_bank"));
        at(424, mc -> aim(mc, -17.5, SITE_Y + 1.0, 5.0, 6.0, 5.0, 9.0));
        at(500, mc -> shot(mc, "406_bulldozer_out"));
        at(502, mc -> aim(mc, -17.5, SITE_Y + 0.5, 12.0, 9.0, 5.0, 5.0));
        at(560, mc -> shot(mc, "407_bulldozer_ditch"));
        at(562, mc -> aim(mc, -17.5, SITE_Y, 8.0, 5.0, 7.0, -21.0));
        at(638, mc -> shot(mc, "408_bulldozer_done"));
        // ---- the wheel loader: into the gravel, up, and into a truck
        at(640, mc -> aim(mc, 22.5, SITE_Y + 1.3, 0.5, -6.5, 2.6, 3.0));
        start(640, 3);
        operate(656, 730, 3, 22.5, SITE_Y, 30.0, 0, true);
        at(690, mc -> shot(mc, "409_loader_scooping"));
        at(729, mc -> shot(mc, "410_loader_full"));
        operate(730, 733, 3, 22.5, SITE_Y, 30.0, tip, false);
        operate(733, 775, 3, 22.5, SITE_Y, 30.0, 0, false);
        at(733, mc -> {
            // Back out of the pile, to where the truck's waiting.
            aim(mc, 22.0, SITE_Y + 2.4, -13.5, -4.5, 4.2, 6.0);
            server(mc, player -> {
                SITE[3].moveTo(22.5, SITE_Y, -17.5, 0.0F, 0.0F);
                SITE[4].moveTo(21.5, SITE_Y, -12.4, 270.0F, 0.0F);
            });
        });
        at(774, mc -> shot(mc, "411_loader_up"));
        operate(775, 810, 3, 22.5, SITE_Y, 30.0, dig, false);
        at(796, mc -> shot(mc, "412_loader_tipping"));
        // ---- the crane: a car, then a barrel
        at(812, mc -> aim(mc, 41.0, SITE_Y + 5.0, 1.0, -18.0, 3.0, 11.0));
        start(812, 5);
        operate(826, 910, 5, 42.5, SITE_Y + 1.3, 8.5, 0, false);
        at(850, mc -> shot(mc, "413_crane_setting_up"));
        operate(910, 960, 5, 42.5, SITE_Y + 1.3, 8.5, dig, false);
        operate(960, 1000, 5, 34.5, SITE_Y, 2.5, 0, false);
        at(975, mc -> shot(mc, "414_crane_car"));
        operate(1000, 1050, 5, 34.5, SITE_Y, 2.5, tip, false);
        at(1049, mc -> shot(mc, "415_crane_car_down"));
        operate(1050, 1100, 5, 48.5, SITE_Y + 0.9, 8.5, 0, false);
        operate(1100, 1130, 5, 48.5, SITE_Y + 0.9, 8.5, dig, false);
        operate(1130, 1160, 5, 46.5, SITE_Y, 12.5, 0, false);
        at(1130, mc -> aim(mc, 44.5, SITE_Y + 4.0, 4.0, -8.0, 2.0, 17.0));
        at(1155, mc -> shot(mc, "416_crane_barrel"));
        // ---- the player works the excavator with the mouse, from the seat and from behind
        at(1162, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> {
                crew.stopRiding();
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.startRiding(SITE[0], true);
            });
        });
        at(1180, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            turnHead(mc, -20.0F, 24.0F);
            mc.options.keyAttack.setDown(true);
        });
        at(1210, mc -> shot(mc, "417_excavator_seat"));
        at(1212, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            turnHead(mc, 40.0F, 34.0F);
        });
        at(1240, mc -> shot(mc, "418_excavator_behind"));
        at(1242, mc -> {
            mc.options.keyAttack.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.startRiding(SITE[5], true);
            });
        });
        at(1246, mc -> turnHead(mc, -70.0F, 14.0F));
        at(1290, mc -> shot(mc, "419_crane_seat"));
        // The Car Workbench's preview of each.
        at(1294, mc -> server(mc, player -> {
            player.stopRiding();
            player.teleportTo(3.0, -60.0, 6.0);
            player.serverLevel().setBlockAndUpdate(BENCH, ModBlocks.CAR_WORKBENCH.get().defaultBlockState());
        }));
        at(1310, mc -> server(mc, player -> player.openMenu(
                player.serverLevel().getBlockState(BENCH).getMenuProvider(player.serverLevel(), BENCH))));
        CarType[] machines = {CarType.EXCAVATOR, CarType.BULLDOZER, CarType.WHEEL_LOADER, CarType.CRANE};
        for (int i = 0; i < machines.length; i++) {
            CarType type = machines[i];
            int tick = 1320 + 24 * i;
            at(tick, mc -> clickCar(mc, workbenchIndex(mc, type)));
            at(tick + 20, mc -> shot(mc, "420_workbench_" + type.id()));
        }
        at(1420, mc -> mc.stop());
    }

    // ---- garages: ./gradlew runClient -Pshowcase=garages ----

    /** The house's sectional door's anchor (its bottom left from outside: facing north, that's its east end), and the warehouse's shutter's. */
    private static final BlockPos HOUSE_DOOR = new BlockPos(6, -60, 0);
    private static final BlockPos WAREHOUSE_DOOR = new BlockPos(21, -60, 0);

    /** A garage: walls and a roof from {@code (x0, z0)} to {@code (x1, z1)}, {@code wallTop} high, and a doorway in its north wall. */
    private static void garageBuilding(ServerLevel level, int x0, int z0, int x1, int z1, int wallTop, BlockState wall, BlockState roof, int doorX0,
                                       int doorX1, int doorTop) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                level.setBlockAndUpdate(new BlockPos(x, -61, z), edge ? wall : Blocks.SMOOTH_STONE.defaultBlockState());
                for (int y = -60; y <= wallTop; y++) {
                    boolean doorway = z == z0 && x >= doorX0 && x <= doorX1 && y <= doorTop;
                    level.setBlockAndUpdate(new BlockPos(x, y, z), edge && !doorway ? wall : Blocks.AIR.defaultBlockState());
                }
                boolean lamp = !edge && (x - x0) % 4 == 2 && (z - z0) % 4 == 2;
                level.setBlockAndUpdate(new BlockPos(x, wallTop + 1, z), lamp ? Blocks.SEA_LANTERN.defaultBlockState() : roof);
            }
        }
    }

    /** A door's panels, put up by {@code owner}, a block at a time. */
    private static void garagePanels(ServerLevel level, net.minecraft.world.level.block.Block block, ServerPlayer owner, int x0, int x1, int top) {
        for (int y = -60; y <= top; y++) {
            for (int x = x0; x <= x1; x++) {
                BlockPos pos = new BlockPos(x, y, 0);
                BlockState state = block.defaultBlockState().setValue(com.reiko.cars.garage.GarageDoorBlock.FACING, Direction.NORTH);
                level.setBlockAndUpdate(pos, state);
                state.getBlock().setPlacedBy(level, pos, level.getBlockState(pos), owner, ItemStack.EMPTY);
            }
        }
    }

    private static com.reiko.cars.garage.GarageDoorBlockEntity garageDoor(ServerLevel level, BlockPos anchor) {
        return com.reiko.cars.garage.GarageDoors.doorAt(level, anchor);
    }

    private static void garageScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(5000);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, level.getServer());
                for (int x = -6; x <= 32; x++) {
                    for (int z = -14; z <= -1; z++) {
                        boolean road = z <= -10;
                        boolean drive = !road && ((x >= 2 && x <= 7) || (x >= 15 && x <= 22));
                        BlockState ground = road ? ModBlocks.ASPHALT.get().defaultBlockState()
                                : drive ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState();
                        level.setBlockAndUpdate(new BlockPos(x, -61, z), ground);
                    }
                }
                // The house's garage: a sectional door 4 wide and 3 high, with room over it inside.
                garageBuilding(level, 0, 0, 9, 10, -56, Blocks.WHITE_TERRACOTTA.defaultBlockState(), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3, 6, -58);
                garagePanels(level, ModBlocks.GARAGE_DOOR.get(), player, 3, 6, -58);
                // A warehouse: a roller shutter 6 wide and 4 high, Sam's, run as a parking garage.
                garageBuilding(level, 13, 0, 26, 14, -55, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.GRAY_CONCRETE.defaultBlockState(), 16, 21,
                        -57);
                ServerPlayer sam = extraPlayer(level.getServer(), "Sam");
                sam.teleportTo(level, 30.5, -60.0, 20.5, 0.0F, 0.0F);
                garagePanels(level, ModBlocks.ROLLER_SHUTTER.get(), sam, 16, 21, -57);
                com.reiko.cars.garage.ParkingService.save(sam, garageDoor(level, WAREHOUSE_DOOR), "Harbor Parking", 1 | 2 | 8, "1.50", "12.00");
                // A car parked in the warehouse already.
                spawned(level, CarType.PICKUP_TRUCK, 23.5, 9.0, 180.0F, 0.5).setOwner(sam);
                EconomyService.INSTANCE.ensureAccount(player.server, player.getUUID(), player.getGameProfile().getName());
                Purse.give(player, 5_000);
                CardService.issue(player, "1234");
                player.setGameMode(GameType.CREATIVE);
            });
        });
        at(22, mc -> mc.player.getInventory().selected = 8); // an empty hand
        // Both, shut, from across the road (just the view: no crosshair, hotbar or chat)
        at(58, mc -> mc.options.hideGui = true);
        at(60, mc -> look(mc, 13.5, -57.0, -19.0, 0.0F, 6.0F));
        at(84, mc -> shot(mc, "350_garages_closed"));
        // The house's door going up, then up
        at(86, mc -> look(mc, 5.0, -58.4, -9.0, 0.0F, 6.0F));
        at(92, mc -> server(mc, player -> com.reiko.cars.garage.GarageDoors.open(garageDoor(player.serverLevel(), HOUSE_DOOR), false)));
        at(104, mc -> shot(mc, "351_sectional_opening"));
        at(130, mc -> shot(mc, "352_sectional_open"));
        // Inside: the door up under the ceiling, its rails and opener
        at(132, mc -> look(mc, 5.0, -59.4, 5.0, 180.0F, -38.0F));
        at(152, mc -> shot(mc, "353_sectional_inside"));
        // The warehouse's shutter coiling up
        at(154, mc -> {
            look(mc, 19.0, -58.0, -11.0, 0.0F, 4.0F);
            server(mc, player -> com.reiko.cars.garage.GarageDoors.close(garageDoor(player.serverLevel(), HOUSE_DOOR)));
        });
        at(160, mc -> server(mc, player -> com.reiko.cars.garage.GarageDoors.open(garageDoor(player.serverLevel(), WAREHOUSE_DOOR), false)));
        at(176, mc -> shot(mc, "354_shutter_opening"));
        at(206, mc -> shot(mc, "355_shutter_open"));
        at(208, mc -> look(mc, 19.0, -57.6, 9.5, 180.0F, -12.0F));
        at(228, mc -> shot(mc, "356_shutter_inside"));
        // The house's door painted blue
        at(230, mc -> {
            look(mc, 5.0, -58.4, -8.0, 0.0F, 6.0F);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                com.reiko.cars.garage.GarageDoorBlockEntity door = garageDoor(level, HOUSE_DOOR);
                int blue = net.minecraft.world.item.DyeColor.LIGHT_BLUE.getTextureDiffuseColor() & 0xFFFFFF;
                for (BlockPos cell : com.reiko.cars.garage.GarageDoors.cells(door)) {
                    if (level.getBlockEntity(cell) instanceof com.reiko.cars.garage.GarageDoorBlockEntity panel) {
                        panel.setSettings(panel.settings().withColor(blue));
                        panel.sync();
                    }
                }
                com.reiko.cars.garage.GarageDoors.close(garageDoor(level, WAREHOUSE_DOOR));
            });
        });
        at(252, mc -> shot(mc, "357_sectional_painted"));
        // Two cars to drive up in: parked a while first, so the doors don't open for them till they move.
        at(253, mc -> server(mc, player -> {
            spawned(player.serverLevel(), CarType.SEDAN, 5.0, -4.4, 0.0F, 0.8).setOwner(player);
            spawned(player.serverLevel(), CarType.HATCHBACK, 18.5, -4.4, 0.0F, 0.8).setOwner(player);
        }));
        // Driving up to it: the hitch key works the door, and it opens as the car comes
        at(266, mc -> server(mc, player -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.startRiding(carAt(player.serverLevel(), 5.0, -4.4), true);
        }));
        at(268, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.player.setXRot(12.0F);
        });
        at(282, mc -> shot(mc, "358_garage_hint"));
        at(284, mc -> mc.options.keyUp.setDown(true));
        at(290, mc -> {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(true);
            mc.options.hideGui = true;
        });
        at(310, mc -> shot(mc, "359_opens_for_the_car"));
        at(312, mc -> {
            mc.options.hideGui = false;
            mc.options.keyJump.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.teleportTo(player.serverLevel(), 5.0, -60.0, -6.0, 0.0F, 0.0F);
            });
        });
        // The owner's screen
        at(316, mc -> server(mc, player -> com.reiko.cars.garage.GarageMenu.open(player, garageDoor(player.serverLevel(), HOUSE_DOOR))));
        at(330, mc -> shot(mc, "360_garage_screen"));
        // Sam's parking garage: pull up, press G, pay
        at(332, mc -> {
            mc.setScreen(null);
            server(mc, player -> player.startRiding(carAt(player.serverLevel(), 18.5, -4.4), true));
        });
        at(338, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.player.setXRot(12.0F);
        });
        at(356, mc -> shot(mc, "361_parking_hint"));
        at(358, mc -> server(mc, com.reiko.cars.trailer.Hitching::use));
        at(372, mc -> shot(mc, "362_parking_screen"));
        at(374, mc -> {
            if (mc.player.containerMenu instanceof com.reiko.cars.garage.ParkingMenu menu) {
                PacketDistributor.sendToServer(com.reiko.cars.network.GarageActionPayload.pay(menu.containerId, 1, menu.price(1), Payment.cash()));
            }
        });
        at(390, mc -> shot(mc, "363_parking_paid"));
        // On the GPS
        at(392, mc -> mc.setScreen(new com.reiko.cars.client.GpsScreen()));
        at(398, mc -> {
            for (char c : "parking".toCharArray()) {
                mc.screen.charTyped(c, 0);
            }
        });
        at(406, mc -> shot(mc, "364_parking_gps"));
        at(408, mc -> {
            mc.setScreen(null);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> player.stopRiding());
        });
        // Evening, the lights on inside
        at(410, mc -> {
            server(mc, player -> {
                player.serverLevel().setDayTime(13_000);
                com.reiko.cars.garage.GarageDoors.open(garageDoor(player.serverLevel(), HOUSE_DOOR), false);
            });
            look(mc, 9.0, -57.5, -14.0, -20.0F, 6.0F);
            mc.options.hideGui = true;
        });
        at(450, mc -> shot(mc, "365_garage_evening"));
        // Loose panels (not a rectangle, so not a door), buttons, and the items
        at(452, mc -> server(mc, player -> {
            ServerLevel level = player.serverLevel();
            level.setDayTime(5000);
            BlockState panel = ModBlocks.GARAGE_DOOR.get().defaultBlockState().setValue(com.reiko.cars.garage.GarageDoorBlock.FACING, Direction.NORTH);
            BlockState slat = ModBlocks.ROLLER_SHUTTER.get().defaultBlockState().setValue(com.reiko.cars.garage.GarageDoorBlock.FACING, Direction.NORTH);
            for (BlockPos pos : new BlockPos[] {new BlockPos(10, -60, -3), new BlockPos(11, -60, -3), new BlockPos(10, -59, -3)}) {
                level.setBlockAndUpdate(pos, panel);
                panel.getBlock().setPlacedBy(level, pos, level.getBlockState(pos), player, ItemStack.EMPTY);
            }
            for (BlockPos pos : new BlockPos[] {new BlockPos(13, -60, -3), new BlockPos(14, -60, -3), new BlockPos(13, -59, -3)}) {
                level.setBlockAndUpdate(pos, slat);
                slat.getBlock().setPlacedBy(level, pos, level.getBlockState(pos), player, ItemStack.EMPTY);
            }
            BlockState button = ModBlocks.GARAGE_BUTTON.get().defaultBlockState().setValue(com.reiko.cars.garage.GarageButtonBlock.FACING, Direction.NORTH);
            BlockPos wall = new BlockPos(14, -59, -1);
            level.setBlockAndUpdate(wall, button);
            button.getBlock().setPlacedBy(level, wall, button, player, ItemStack.EMPTY);
            player.getInventory().setItem(3, new ItemStack(ModItems.GARAGE_DOOR.get(), 16));
            player.getInventory().setItem(4, new ItemStack(ModItems.ROLLER_SHUTTER.get(), 16));
            player.getInventory().setItem(5, new ItemStack(ModItems.GARAGE_BUTTON.get()));
            player.getInventory().setItem(6, new ItemStack(ModItems.GARAGE_REMOTE.get()));
        }));
        at(454, mc -> {
            mc.options.hideGui = false;
            mc.player.getInventory().selected = 6;
            look(mc, 12.5, -59.2, -6.5, 0.0F, 12.0F);
        });
        at(476, mc -> shot(mc, "366_loose_panels_and_items"));
        at(480, mc -> mc.stop());
    }

    // ---- campers and livestock trailers: ./gradlew runClient -Pshowcase=campers ----

    private static TrailerEntity trailerNear(ServerLevel level, TrailerType type, double x, double z) {
        return level.getEntitiesOfClass(TrailerEntity.class, new net.minecraft.world.phys.AABB(x - 6, -70, z - 6, x + 6, -40, z + 6),
                trailer -> trailer.trailerType() == type).getFirst();
    }

    private static void loadAnimals(ServerLevel level, TrailerEntity trailer, double x, double z,
            net.minecraft.world.entity.EntityType<?>... types) {
        for (net.minecraft.world.entity.EntityType<?> type : types) {
            net.minecraft.world.entity.Mob animal = (net.minecraft.world.entity.Mob) type.create(level);
            animal.moveTo(x, -60.0, z, 0.0F, 0.0F);
            level.addFreshEntity(animal);
            com.reiko.cars.trailer.Livestock.load(trailer, animal);
        }
    }

    private static void campScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                // A pickup with a camper on its ball, and one parked with its camp out
                CarEntity pickup = spawned(level, CarType.PICKUP_TRUCK, 0.5, 6.5, 180.0F, 0.9);
                behind(level, TrailerType.CAMPER, pickup, 0.0F).startRiding(pickup, true);
                TrailerEntity camp = trailer(level, TrailerType.CAMPER, 14.5, 0.5, 0.0F);
                camp.stove().items().setItem(com.reiko.cars.trailer.CamperStove.FOOD, new ItemStack(net.minecraft.world.item.Items.BEEF, 6));
                camp.stove().items().setItem(com.reiko.cars.trailer.CamperStove.FUEL, new ItemStack(net.minecraft.world.item.Items.COAL, 8));
                camp.cargo().setItem(0, new ItemStack(net.minecraft.world.item.Items.BREAD, 12));
                camp.cargo().setItem(1, new ItemStack(net.minecraft.world.item.Items.TORCH, 32));
                camp.cargo().setItem(9, new ItemStack(net.minecraft.world.item.Items.FISHING_ROD));
                camp.setOwner(player);
                // A livestock trailer, parked, with cows, a horse and sheep in it
                TrailerEntity stock = trailer(level, TrailerType.LIVESTOCK_TRAILER, -14.5, 0.5, 0.0F);
                loadAnimals(level, stock, -14.5, -4.0, net.minecraft.world.entity.EntityType.COW, net.minecraft.world.entity.EntityType.COW,
                        net.minecraft.world.entity.EntityType.HORSE, net.minecraft.world.entity.EntityType.SHEEP,
                        net.minecraft.world.entity.EntityType.SHEEP);
                for (int i = 0; i < 2; i++) {
                    net.minecraft.world.entity.animal.Pig pig = net.minecraft.world.entity.EntityType.PIG.create(level);
                    pig.moveTo(-15.5 + i * 2.0, -60.0, -6.5, 180.0F, 0.0F);
                    pig.setNoAi(true);
                    level.addFreshEntity(pig);
                }
                // The semi with a fifth-wheel camper, another parked with its camp out, and a semi livestock trailer
                CarEntity semi = spawned(level, CarType.SEMI_TRUCK, 34.5, 6.5, 180.0F, 0.9);
                behind(level, TrailerType.FIFTH_WHEEL_CAMPER, semi, 0.0F).startRiding(semi, true);
                trailer(level, TrailerType.FIFTH_WHEEL_CAMPER, 52.5, 0.5, 0.0F);
                CarEntity hauler = spawned(level, CarType.SEMI_TRUCK, -34.5, 6.5, 180.0F, 0.9);
                TrailerEntity pot = behind(level, TrailerType.SEMI_LIVESTOCK_TRAILER, hauler, 0.0F);
                pot.startRiding(hauler, true);
                loadAnimals(level, pot, -34.5, 14.0, net.minecraft.world.entity.EntityType.COW, net.minecraft.world.entity.EntityType.COW,
                        net.minecraft.world.entity.EntityType.COW, net.minecraft.world.entity.EntityType.COW,
                        net.minecraft.world.entity.EntityType.HORSE, net.minecraft.world.entity.EntityType.LLAMA,
                        net.minecraft.world.entity.EntityType.LLAMA, net.minecraft.world.entity.EntityType.GOAT,
                        net.minecraft.world.entity.EntityType.CHICKEN, net.minecraft.world.entity.EntityType.CHICKEN,
                        net.minecraft.world.entity.EntityType.CHICKEN);
                // An off-roader with a livestock trailer swung round behind it, for the hitch close up
                CarEntity offRoader = spawned(level, CarType.OFF_ROADER, 20.5, 30.5, 180.0F, 0.9);
                behind(level, TrailerType.LIVESTOCK_TRAILER, offRoader, 35.0F).startRiding(offRoader, true);
                player.getInventory().setItem(0, new ItemStack(ModItems.trailer(TrailerType.CAMPER)));
                player.getInventory().setItem(1, new ItemStack(ModItems.trailer(TrailerType.LIVESTOCK_TRAILER)));
                player.setGameMode(GameType.CREATIVE);
            });
        });
        at(22, mc -> mc.player.getInventory().selected = 8);
        at(30, mc -> look(mc, -5.0, -58.0, -2.0, -32.0F, 12.0F));
        at(54, mc -> shot(mc, "343_pickup_with_camper"));
        at(56, mc -> look(mc, 7.5, -58.4, -5.5, -48.0F, 10.0F));
        at(80, mc -> shot(mc, "344_camper_camp"));
        at(82, mc -> look(mc, -9.0, -58.6, 0.5, 90.0F, 8.0F));
        at(100, mc -> shot(mc, "345_livestock_trailer"));
        at(102, mc -> look(mc, -11.0, -57.6, -8.5, 25.0F, 18.0F));
        at(120, mc -> shot(mc, "346_livestock_ramp"));
        at(122, mc -> look(mc, 28.0, -57.0, -3.0, -32.0F, 12.0F));
        at(142, mc -> shot(mc, "347_semi_fifth_wheel_camper"));
        at(144, mc -> look(mc, 44.0, -57.0, -7.0, -38.0F, 10.0F));
        at(164, mc -> shot(mc, "348_fifth_wheel_camp"));
        at(166, mc -> look(mc, -28.0, -57.4, 14.0, 105.0F, 8.0F));
        at(186, mc -> shot(mc, "349_semi_livestock_trailer"));
        // The tow ball, close up, with the trailer swung round
        at(188, mc -> server(mc, player -> {
            CarEntity offRoader = carAt(player.serverLevel(), 20.5, 30.5);
            net.minecraft.world.phys.Vec3 hitch = offRoader.hitchPoint();
            player.teleportTo(player.serverLevel(), hitch.x, hitch.y + 1.6, hitch.z, 180.0F, 90.0F); // straight down on it
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        }));
        at(208, mc -> shot(mc, "350_tow_ball_close_up"));
        at(210, mc -> look(mc, 14.0, -55.5, 35.0, -125.0F, 28.0F));
        at(230, mc -> shot(mc, "351_offroader_turning_trailer"));
        // Inside the camper: cupboards and the stove
        at(232, mc -> look(mc, 11.0, -60.0, 0.5, -90.0F, 0.0F));
        at(236, mc -> server(mc, player -> com.reiko.cars.trailer.CamperMenu.open(player,
                trailerNear(player.serverLevel(), TrailerType.CAMPER, 14.5, 0.5))));
        at(260, mc -> shot(mc, "352_camper_screen"));
        // Sitting in a camp chair
        at(262, mc -> {
            mc.setScreen(null);
            server(mc, player -> {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                player.teleportTo(player.serverLevel(), 11.0, -60.0, 0.5, -90.0F, 0.0F);
                trailerNear(player.serverLevel(), TrailerType.CAMPER, 14.5, 0.5).sitOnChair(player, 0);
            });
        });
        at(266, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            mc.player.setXRot(18.0F);
        });
        at(286, mc -> shot(mc, "353_camp_chair"));
        // Night at camp: the lights and windows glow
        at(288, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                player.stopRiding();
                player.serverLevel().setDayTime(18000);
            });
        });
        at(292, mc -> look(mc, 7.5, -58.4, -5.5, -48.0F, 10.0F));
        at(316, mc -> shot(mc, "354_camper_camp_night"));
        // To bed
        at(318, mc -> server(mc, player -> {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.setGameMode(GameType.SURVIVAL);
            player.teleportTo(player.serverLevel(), 11.0, -60.0, 0.5, -90.0F, 0.0F);
            com.reiko.cars.trailer.CamperLife.sleep(player, trailerNear(player.serverLevel(), TrailerType.CAMPER, 14.5, 0.5));
        }));
        at(350, mc -> shot(mc, "355_camper_sleeping"));
        at(352, mc -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.player.setYRot(-150.0F);
            mc.player.setXRot(40.0F);
            for (TrailerEntity trailer : mc.level.getEntitiesOfClass(TrailerEntity.class, mc.player.getBoundingBox().inflate(8.0))) {
                trailer.setInvisible(true); // a cutaway, to see the sleeper lying on the mattress
            }
        });
        at(370, mc -> mc.level.setDayTime(6000)); // lit up, for the cutaway (the server puts night back soon)
        at(372, mc -> shot(mc, "356_camper_sleeper_cutaway"));
        at(374, mc -> {
            for (TrailerEntity trailer : mc.level.getEntitiesOfClass(TrailerEntity.class, mc.player.getBoundingBox().inflate(8.0))) {
                trailer.setInvisible(false);
            }
            ReikoCars.LOGGER.info("Showcase camper: sleeping {} at {}", mc.player.isSleeping(), mc.player.position());
        });
        at(376, mc -> server(mc, player -> player.stopSleepInBed(false, true)));
        at(382, mc -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> ReikoCars.LOGGER.info("Showcase camper: up at {}, spawn {}", player.position(), player.getRespawnPosition()));
        });
        at(386, mc -> mc.stop());
    }

    // ---- the Car Manual and the pictures in it: ./gradlew runClient -Pshowcase=guide ----

    private static final BlockPos GUIDE_BENCH = new BlockPos(52, -60, 20);
    private static final BlockPos GUIDE_PUMP = new BlockPos(80, -60, 20);

    private static void book(String entry, int page) {
        com.reiko.cars.guide.Guide.open(entry, page);
    }

    /**
     * Every spread of the Car Manual, one screenshot each (book_all_NNN_entry_page.png), from the list
     * tools/guidebook/book.py writes to run/guide-spreads.txt; and first an audit of every item and block's name and
     * model, logged as "AUDIT" lines.
     */
    private static void bookScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            server(mc, player -> player.serverLevel().setDayTime(6000));
            int items = 0;
            int problems = 0;
            net.minecraft.client.resources.model.BakedModel missing = mc.getModelManager().getMissingModel();
            for (net.minecraft.world.item.Item item : BuiltInRegistries.ITEM) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (!id.getNamespace().equals(ReikoCars.MODID)) {
                    continue;
                }
                items++;
                ItemStack stack = new ItemStack(item);
                if (!net.minecraft.client.resources.language.I18n.exists(item.getDescriptionId())) {
                    problems++;
                    ReikoCars.LOGGER.warn("AUDIT item {} has no name ({})", id, item.getDescriptionId());
                }
                if (mc.getItemRenderer().getModel(stack, mc.level, mc.player, 0) == missing) {
                    problems++;
                    ReikoCars.LOGGER.warn("AUDIT item {} has no model", id);
                }
            }
            int states = 0;
            for (net.minecraft.world.level.block.Block block : BuiltInRegistries.BLOCK) {
                ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
                if (!id.getNamespace().equals(ReikoCars.MODID)) {
                    continue;
                }
                if (!net.minecraft.client.resources.language.I18n.exists(block.getDescriptionId())) {
                    problems++;
                    ReikoCars.LOGGER.warn("AUDIT block {} has no name", id);
                }
                for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                    states++;
                    if (state.getRenderShape() == net.minecraft.world.level.block.RenderShape.MODEL
                            && mc.getBlockRenderer().getBlockModel(state) == missing) {
                        problems++;
                        ReikoCars.LOGGER.warn("AUDIT block state {} has no model", state);
                    }
                }
            }
            for (net.minecraft.world.entity.EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                if (id.getNamespace().equals(ReikoCars.MODID) && !net.minecraft.client.resources.language.I18n.exists(type.getDescriptionId())) {
                    problems++;
                    ReikoCars.LOGGER.warn("AUDIT entity {} has no name", id);
                }
            }
            ReikoCars.LOGGER.info("AUDIT done: {} items, {} block states, {} problems", items, states, problems);
        });
        List<String[]> spreads = new ArrayList<>();
        try {
            for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of("guide-spreads.txt"))) {
                if (!line.isBlank()) {
                    spreads.add(line.trim().split(" "));
                }
            }
        } catch (java.io.IOException e) {
            ReikoCars.LOGGER.error("Showcase book: no guide-spreads.txt in the run folder", e);
        }
        for (int i = 0; i < spreads.size(); i++) {
            String[] spread = spreads.get(i);
            int at = 40 + i * 14;
            String name = String.format("book_all_%03d_%s_%s", i, spread[0].replace('/', '_'), spread[1]);
            at(at, mc -> book(spread[0], Integer.parseInt(spread[1])));
            at(at + 11, mc -> shot(mc, name));
        }
        at(40 + spreads.size() * 14 + 10, mc -> mc.stop());
    }

    private static void guideScript() {
        at(20, mc -> {
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            server(mc, player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                ReikoCars.LOGGER.info("Showcase guide: holding {}", player.getInventory().items.stream().filter(stack -> !stack.isEmpty())
                        .map(stack -> stack.getHoverName().getString()).toList());
                crossing(level, player);
                spawn(level, CarType.SEDAN, 1.5, 7.0, 180.0F, 0.6);
                spawn(level, CarType.CITY_BUS, -10.0, 1.5, -90.0F, 0.6);
                spawn(level, CarType.TAXI, -1.5, -12.0, 0.0F, 0.6);
                // A line-up for the first page
                CarType[] lineUp = {CarType.SPORT_BIKE, CarType.SPORTS_CAR, CarType.SEDAN, CarType.PICKUP_TRUCK, CarType.POLICE_CAR,
                        CarType.FIRE_TRUCK, CarType.CITY_BUS};
                for (int i = 0; i < lineUp.length; i++) {
                    spawn(level, lineUp[i], 44.5 + i * 3.4, -40.0, 0.0F, 0.6);
                }
                // The workbench, a pump with a car at it, a convertible for the radio
                level.setBlockAndUpdate(GUIDE_BENCH, ModBlocks.CAR_WORKBENCH.get().defaultBlockState().setValue(CarWorkbenchBlock.FACING, Direction.SOUTH));
                placePump(level, GUIDE_PUMP, player, "fuel_light", 12_000, 375);
                ((GasPumpBlockEntity) level.getBlockEntity(GUIDE_PUMP)).setOwner(null);
                spawn(level, CarType.SEDAN, 80.5, 23.0, 90.0F, 0.3);
                spawn(level, CarType.CONVERTIBLE, 110.5, 20.5, 0.0F, 0.6);
                // A semi with its box trailer, and a pickup with a camper
                CarEntity semi = spawned(level, CarType.SEMI_TRUCK, 60.5, 62.0, 200.0F, 0.6);
                behind(level, TrailerType.BOX_TRAILER, semi, 12.0F).startRiding(semi, true);
                CarEntity pickup = spawned(level, CarType.PICKUP_TRUCK, 92.5, 62.0, 160.0F, 0.6);
                behind(level, TrailerType.CAMPER, pickup, -10.0F).startRiding(pickup, true);
                EconomyService.INSTANCE.ensureAccount(player.server, player.getUUID(), player.getGameProfile().getName());
                Purse.give(player, 8_000);
            });
        });
        at(24, mc -> mc.player.getInventory().selected = 0);
        at(40, mc -> shot(mc, "g_manual_in_hand"));
        // Scenes for the book's pictures: no hand, no hotbar
        at(41, mc -> mc.options.hideGui = true);
        at(42, mc -> look(mc, 54.7, -57.5, -31.0, 180.0F, 15.0F));
        at(80, mc -> shot(mc, "g_welcome"));
        at(82, mc -> look(mc, 14.0, -46.0, 20.0, 145.0F, 38.0F));
        at(110, mc -> shot(mc, "g_roads"));
        at(112, mc -> look(mc, 71.0, -55.5, 60.0, 64.0F, 12.0F));
        at(140, mc -> shot(mc, "g_semi"));
        at(142, mc -> look(mc, 99.0, -57.5, 60.0, 54.5F, 14.0F));
        at(170, mc -> shot(mc, "g_pickup_camper"));
        at(171, mc -> {
            mc.options.hideGui = false;
            mc.player.getInventory().selected = 8; // an empty hand from here on
        });
        // The workbench, half a sedan in it
        at(172, mc -> server(mc, player -> {
            player.teleportTo(player.serverLevel(), 52.5, -60.0, 23.0, 180.0F, 20.0F);
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            give(player, ModItems.part(CarType.SEDAN, CarPart.CHASSIS), 1);
            give(player, ModItems.part(CarType.SEDAN, CarPart.BODY), 1);
            give(player, ModItems.CAR_ENGINE.get(), 1);
            give(player, ModItems.TIRE.get(), 2);
            player.openMenu(player.serverLevel().getBlockState(GUIDE_BENCH).getMenuProvider(player.serverLevel(), GUIDE_BENCH));
        }));
        at(190, mc -> clickCar(mc, CarType.SEDAN.ordinal()));
        at(215, mc -> shot(mc, "g_workbench"));
        at(217, mc -> mc.player.closeContainer());
        // A pump, a car at its hose
        at(220, mc -> look(mc, 83.0, -60.0, 25.0, 135.0F, 10.0F));
        at(232, mc -> server(mc, player -> PumpMenu.open(player, (GasPumpBlockEntity) player.level().getBlockEntity(GUIDE_PUMP))));
        at(255, mc -> shot(mc, "g_pump"));
        at(257, mc -> mc.player.closeContainer());
        // The radio
        at(260, mc -> server(mc, player -> {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
            player.startRiding(carAt(player.serverLevel(), 110.5, 20.5), true);
        }));
        at(270, mc -> server(mc, player -> com.reiko.cars.radio.RadioMenu.open(player, carAt(player.serverLevel(), 110.5, 20.5))));
        at(280, mc -> radioButton(mc, com.reiko.cars.radio.CarRadio.BUTTON_SOURCE));
        at(300, mc -> shot(mc, "g_radio"));
        at(302, mc -> mc.player.closeContainer());
        at(310, mc -> shot(mc, "g_dashboard"));
        at(312, mc -> server(mc, player -> player.stopRiding()));
        // The book itself
        at(316, mc -> com.reiko.cars.guide.Guide.openFront());
        at(330, mc -> shot(mc, "book_landing"));
        String[][] pages = {{"getting_started/welcome", "0"}, {"getting_started/first_car", "0"}, {"getting_started/first_car", "2"},
                {"driving/controls", "2"}, {"driving/radio", "0"}, {"driving/weather", "0"}, {"care/wear", "0"}, {"trailers/tow_ball", "0"},
                {"vehicles/cars/heavy_pickup", "0"}, {"vehicles/cars/heavy_pickup", "2"}, {"vehicles/trucks/wrecker", "2"},
                {"vehicles/trailers/semi_livestock_trailer", "0"}, {"fuel/charging", "0"}, {"business/dmv", "0"}, {"roads/traffic_lights", "0"},
                {"business/jobs", "0"}, {"tuning/tuning", "4"}};
        for (int i = 0; i < pages.length; i++) {
            String[] page = pages[i];
            int at = 332 + i * 16;
            at(at, mc -> book(page[0], Integer.parseInt(page[1])));
            at(at + 12, mc -> shot(mc, "book_" + page[0].replace('/', '_') + "_" + page[1]));
        }
        at(332 + pages.length * 16 + 4, mc -> mc.stop());
    }
}
