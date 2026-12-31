package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.ServicePayload;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.service.CarServicedEvent;
import com.reiko.cars.service.Code;
import com.reiko.cars.service.EngineSpots;
import com.reiko.cars.service.Fault;
import com.reiko.cars.service.Places;
import com.reiko.cars.service.Places.Place;
import com.reiko.cars.service.Places.What;
import com.reiko.cars.service.Plug;
import com.reiko.cars.service.PlugLook;
import com.reiko.cars.service.Reading;
import com.reiko.cars.service.Service;
import com.reiko.cars.service.ServiceItem;
import com.reiko.cars.service.ServiceWork;
import com.reiko.cars.service.ServiceWork.Job;
import com.reiko.cars.service.Servicing;
import com.reiko.cars.service.Symptoms;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Servicing custom cars: what wears out and what goes wrong, what that's like to drive and what a scan tool makes of it, and putting it right by hand. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class ServiceGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";

    private ServiceGameTests() {
    }

    // ---------------------------------------------------------------- help

    private static CustomCar car(GameTestHelper helper, CarType type) {
        CustomCar car = (CustomCar) vehicle(helper, type, 4.5, 12.0);
        car.setBuild(Examples.of(type));
        car.setFuel(car.tankCapacity());
        car.setCharge(1.0F);
        return car;
    }

    /** A pickup with everything that can go wrong on it. */
    private static CustomCar pickup(GameTestHelper helper, String engine) {
        CustomCar car = car(helper, CarType.PICKUP_FRAME);
        car.setBuild(car.build().with(PartSlot.ENGINE, Fitted.tight(CustomParts.get(engine))));
        car.setHeat(85.0F);
        return car;
    }

    private static Place place(CustomCar car, What what, int index) {
        return Places.of(car).stream().filter(at -> at.is(what, index)).findFirst().orElseThrow(() -> new IllegalStateException("no " + what + " " + index));
    }

    private static Place place(CustomCar car, Fault fault) {
        return place(car, What.FAULT, fault.ordinal());
    }

    private static Vec3 inWorld(CustomCar car, Place place, double out) {
        Vec3 at = place.at().add(place.out().normalize().scale(out * 16.0));
        PartPicker.Spot spot = place.what() == What.PADS ? car.spot().wheels() : car.spot();
        return spot.toWorld(new float[] {(float) at.x, (float) at.y, (float) at.z});
    }

    /** Stands {@code player} where someone would to get at {@code place}, looking at it. */
    private static void aim(ServerPlayer player, CustomCar car, Place place) {
        boolean under = place.what() == What.DRAIN || place.what() == What.OIL_FILTER;
        Vec3 at = inWorld(car, place, 0.0);
        double side = car.getBbWidth() / 2.0 + 0.4;
        Vec3 eye = place.what() == What.PADS ? inWorld(car, place, 1.5).add(0.0, 0.6, 0.0) : at.add(under ? side : 0.25, under ? 0.7 : car.carType() == CarType.COMBINE_FRAME ? 0.4 : 1.5, 0.0); // (a combine's engine is up under the test's ceiling)
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, at);
    }

    /** Holds the use key on {@code place} until {@code done}, or for {@code ticks}. */
    private static boolean hold(ServerPlayer player, CustomCar car, Place place, ItemStack held, int ticks, BooleanSupplier done) {
        aim(player, car, place);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        held.use(player.level(), player, InteractionHand.MAIN_HAND);
        for (int i = 0; player.isUsingItem() && i < ticks && !done.getAsBoolean(); i++) {
            held.getItem().onUseTick(player.level(), player, held, 72000 - i);
        }
        player.stopUsingItem();
        return done.getAsBoolean();
    }

    private static String says(ServerPlayer player) {
        Job job = ServiceWork.job(player, player.getMainHandItem());
        return job == null ? " (nothing to do)" : " (" + (job.place() == null ? "nowhere" : job.place().what() + " " + job.place().index()) + " " + job.does() + ", " + (job.no() == null ? "fine" : job.no().getString()) + ")";
    }

    /** One wheel off, tire and all. */
    private static void wheelOff(CustomCar car, int wheel) {
        car.setBuild(car.build().without(PartSlot.TIRES.get(wheel)).without(PartSlot.RIMS.get(wheel)));
    }

    private static ItemStack forPlace(CustomCar car, Place place) {
        return new ItemStack(switch (place.what()) {
            case PLUG -> ModItems.SOCKET_WRENCH.get();
            case COIL -> ModItems.IGNITION_COIL.get();
            case BELT -> ModItems.DRIVE_BELT.get();
            case OIL_FILTER -> ModItems.OIL_FILTER.get();
            case AIR_FILTER -> ModItems.AIR_FILTER.get();
            case FILLER -> ModItems.MOTOR_OIL.get();
            case DIPSTICK -> ModItems.SCAN_TOOL.get();
            case DRAIN -> ModItems.DRAIN_PAN.get();
            case PADS -> ModItems.BRAKE_PADS.get();
            case MUFFLER -> ModItems.MUFFLER_PACKING.get();
            case FAULT -> place.fault().item() == null ? ModItems.SCAN_TOOL.get() : place.fault().item();
        }, 4);
    }

    /** Lets its engine run for {@code looks} of its computer's looks, going nowhere. */
    private static void idle(CustomCar car, int looks) {
        for (int i = 0; i < looks * 20; i++) {
            car.tickCount++;
            car.servicing().tick(0.0, true, false);
        }
    }

    // ---------------------------------------------------------------- the tests

    /** Every engine there is has its plugs, filters and the rest where they can be pointed at, on every frame it goes in as it comes. */
    @GameTest(template = YARD, timeoutTicks = 400)
    public static void everythingCanBeGotAt(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            List<String> wrong = new ArrayList<>();
            List<CustomCar> cars = new ArrayList<>();
            for (CarType type : CarType.values()) {
                if (type.isCustom()) {
                    cars.add(car(helper, type));
                }
            }
            for (CustomPart part : CustomParts.ALL) {
                if (part.kind() == PartKind.ENGINE && !part.isBike() && EngineSpots.of(part) != null && !part.id().startsWith("block_")) {
                    cars.add(pickup(helper, part.id()));
                }
            }
            cars.forEach(car -> car.setPos(car.getX() + 40.0, car.getY(), car.getZ()));
            for (CustomCar car : cars) {
                car.setPos(car.getX() - 40.0, car.getY(), car.getZ());
                String name = car.carType().id() + " with " + (car.build().has(PartSlot.ENGINE) ? car.build().part(PartSlot.ENGINE).id() : "no engine");
                car.openings().hood(true);
                EngineSpots spots = EngineSpots.of(car.build().part(PartSlot.ENGINE));
                List<Place> places = Places.of(car);
                if (!car.isElectric() && spots == null) {
                    wrong.add(name + " has no places");
                }
                for (Place place : places) {
                    if (place.what() == What.FAULT && place.fault() == Fault.TERMINALS || place.what() == What.DIPSTICK) {
                        continue;
                    }
                    if (Math.abs(place.at().x) > 26.0 || place.at().y < -1.0 || place.at().y > 70.0 || Math.abs(place.at().z) > car.length() * 8.0 + 8.0) {
                        wrong.add(name + ": " + place.what() + " " + place.index() + " is at " + place.at());
                    }
                    boolean pads = place.what() == What.PADS;
                    PartSlot fairing = car.carType().isBike() ? Places.covers(car, place) : null;
                    if (fairing != null) { // (a sport bike's has to come off for any of it)
                        car.setBuild(car.build().without(fairing));
                    }
                    if (pads) {
                        wheelOff(car, place.index());
                    }
                    aim(player, car, place);
                    player.setItemInHand(InteractionHand.MAIN_HAND, forPlace(car, place));
                    if (car.symptoms().cylinders > 0 || pads) {
                        car.setService(Service.NEW.withBelt(0.1F).withOilFilter(0.1F).withAirFilter(0.1F).withPad(0, 0.1F).withPad(1, 0.1F).withPad(2, 0.1F).withPad(3, 0.1F));
                        car.setCondition(car.condition().with(Part.OIL, 0.3F));
                    }
                    Job job = ServiceWork.job(player, player.getMainHandItem());
                    if (job == null || job.place() == null || job.car() != car || !job.place().is(place.what(), place.index()) || !job.can()) {
                        wrong.add(name + ": " + place.what() + " " + place.index() + says(player));
                    }
                }
                car.discard();
            }
            check(helper, wrong.isEmpty(), wrong.size() + " wrong: " + wrong.subList(0, Math.min(10, wrong.size())));
        });
        leave(helper, player);
        helper.succeed();
    }

    /** It wears as it's driven, sooner off the road and on boost, and what's worn right out does what it should. */
    @GameTest(template = EMPTY)
    public static void drivingWearsItOut(GameTestHelper helper) {
        CustomCar car = pickup(helper, "engine_v8");
        double faults = CarsConfig.get(CarsConfig.FAULTS);
        CarsConfig.FAULTS.set(0.0);
        try {
            for (int i = 0; i < 1000; i++) {
                car.servicing().tick(20.0, true, false);
            }
            Service is = car.service();
            check(helper, is.plug(0).life() > 0.35F && is.plug(0).life() < 0.65F, "plugs are half worn after 20,000 blocks: " + is.plug(0).life());
            check(helper, is.belt() > 0.55F && is.belt() < 0.8F && is.oilFilter() > 0.6F && is.oilFilter() < 0.7F && is.airFilter() < is.oilFilter(), "and the rest a third: " + is);
            check(helper, car.symptoms().isWell(), "nobody'd notice yet");
            CustomCar parked = pickup(helper, "engine_v8");
            parked.servicing().tick(20_000.0, false, false);
            check(helper, parked.service().isNew(), "pushed along with its engine off, nothing wears");
            CustomCar boosted = pickup(helper, "engine_v8");
            for (int i = 0; i < 1000; i++) {
                boosted.servicing().tick(20.0, true, true);
            }
            check(helper, boosted.service().plug(0).life() < 0.1F, "hard on its plugs: " + boosted.service().plug(0));
            for (int i = 0; i < 3000; i++) { // (the best belt there is lasts 75,000)
                car.servicing().tick(20.0, true, false);
            }
            is = car.service();
            check(helper, is.belt() == 0.0F && car.symptoms().beltGone && car.symptoms().charging == 0.0 && car.symptoms().heat > 1.4, "after 80,000 the belt's gone: no charge, and hot");
            check(helper, is.plug(3).isDead() && !car.canRun(), "and the plugs are burned out, so it won't run: " + is);
            car.setService(is.withPlug(0, Plug.NEW).withPlug(1, Plug.NEW).withPlug(2, Plug.NEW).withPlug(5, Plug.NEW));
            check(helper, car.canRun() && car.symptoms().power < 0.6 && car.topSpeed() < 0.9 * car.stats().topSpeed, "it does on four of eight, just: " + car.symptoms().power);
            check(helper, car.voice() != null && car.voice() != car.note().voice, "and sounds it");
            CarsConfig.FAULTS.set(1.0);
            CustomCar unlucky = pickup(helper, "engine_v8");
            unlucky.setService(Service.NEW);
            for (int i = 0; i < 25_000 && unlucky.service().faults() == 0 && unlucky.service().coils() == 0; i++) {
                unlucky.servicing().tick(50.0, true, false);
            }
            check(helper, unlucky.service().faults() != 0 || unlucky.service().coils() != 0, "sooner or later, something goes wrong");
        } finally {
            CarsConfig.FAULTS.set(faults);
        }
        helper.succeed();
    }

    /** Each thing that can go wrong puts the light on with a code that fits, shows in the live data, and is gone again once it's put right. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyFaultCanBeFound(GameTestHelper helper) {
        for (Fault fault : Fault.ALL) {
            CustomCar car = pickup(helper, "engine_v6");
            check(helper, fault.canBe(car), fault + " can go wrong");
            car.setHeat(fault == Fault.THERMOSTAT || fault == Fault.FAN_RELAY ? 109.0F : 85.0F);
            Symptoms well = car.symptoms();
            check(helper, well.isWell(), "it's well");
            double healthy = Reading.of(car, 900.0, 0.0, 0.0, false).stream().filter(reading -> reading.off() == 2).count();
            car.setService(Service.NEW.withFault(fault, true));
            check(helper, !car.symptoms().isWell(), fault + " is felt");
            check(helper, Reading.of(car, 900.0, 0.0, 0.0, false).stream().filter(reading -> reading.off() == 2).count() > healthy
                    || fault == Fault.TERMINALS && Reading.of(car, 900.0, 0.0, 0.0, false).stream().anyMatch(reading -> reading.id().equals("battery") && reading.off() > 0), fault + " shows in the live data");
            idle(car, 5);
            Code code = switch (fault) {
                case HOSE, FUEL_FILTER -> Code.LEAN;
                case SENSOR -> Code.RICH;
                case THERMOSTAT, FAN_RELAY -> Code.HOT;
                case REGULATOR, TERMINALS -> Code.CHARGING;
            };
            check(helper, (car.service().codes() & code.bit()) != 0, fault + " stores " + code + ": " + car.service().codes());
            car.setHeat(85.0F);
            car.setService(car.service().withFault(fault, false));
            check(helper, car.service().isLit(), "the code stays when it's fixed");
            car.servicing().clear();
            idle(car, 5);
            check(helper, !car.service().isLit(), "until it's cleared, and then it doesn't come back");
            car.discard();
        }
        CustomCar car = pickup(helper, "engine_v6");
        car.setService(Service.NEW.withCoil(2, true).withPlug(4, new Plug(Plug.Kind.STOCK, 0.0F)));
        idle(car, 5);
        check(helper, car.service().misfires() == (1 << 2 | 1 << 4), "a dead coil and a dead plug misfire alike: " + Integer.toBinaryString(car.service().misfires()));
        check(helper, Code.misfire(2).equals("P0303") && Reading.cylinders(car)[2] == 0.0F && Reading.cylinders(car)[3] == 1.0F, "each cylinder by itself");
        car.setService(car.service().withCoil(2, false).withPlug(4, Plug.NEW));
        idle(car, 125);
        check(helper, !car.service().isLit(), "after a good while it forgets by itself");
        helper.succeed();
    }

    /** Which plug's dead and which coil: a pulled plug's look tells, and so does swapping them round. */
    @GameTest(template = YARD)
    public static void plugsTellTales(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = pickup(helper, "engine_i4");
            car.setOwner(player);
            car.setService(Service.NEW.withCoil(1, true).withPlug(2, new Plug(Plug.Kind.STOCK, 0.0F)));
            ItemStack wrench = ModItems.SOCKET_WRENCH.get().getDefaultInstance();
            aim(player, car, place(car, What.PLUG, 1));
            player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
            check(helper, ServiceWork.job(player, wrench).lifts(), "the hood's in the way" + says(player));
            wrench.use(player.level(), player, InteractionHand.MAIN_HAND);
            check(helper, car.openings().isOpen(Opens.HOOD) && !player.isUsingItem(), "so that goes up first");
            for (int cylinder : new int[] {0, 1, 2}) {
                check(helper, hold(player, car, place(car, What.PLUG, cylinder), wrench, 60, () -> !car.service().plug(cylinder).isIn()), "plug " + cylinder + " comes out" + says(player));
            }
            List<ItemStack> plugs = player.getInventory().items.stream().filter(stack -> stack.is(ModItems.SPARK_PLUG.get())).toList();
            check(helper, plugs.size() == 3, "three in hand: " + plugs);
            check(helper, plugs.get(0).get(ModDataComponents.PLUG_LOOK.get()) == null, "a good one looks new");
            check(helper, plugs.get(1).get(ModDataComponents.PLUG_LOOK.get()) == PlugLook.WET, "nothing wrong with the second but its coil");
            check(helper, plugs.get(2).get(ModDataComponents.PLUG_LOOK.get()) == PlugLook.WORN, "the third's burned out");
            check(helper, wrench.getDamageValue() == 3, "the wrench wears");
            // The dead one goes in the first hole, the wet one in the third.
            check(helper, hold(player, car, place(car, What.PLUG, 0), plugs.get(2).copy(), 60, () -> car.service().plug(0).isIn()), "in the first" + says(player));
            check(helper, hold(player, car, place(car, What.PLUG, 2), plugs.get(1).copy(), 60, () -> car.service().plug(2).isIn()), "in the third" + says(player));
            check(helper, car.symptoms().dead == 0b011, "the fault went with the plug, and the coil's stayed where it was: " + Integer.toBinaryString(car.symptoms().dead));
            ItemStack iridium = new ItemStack(ModItems.IRIDIUM_SPARK_PLUG.get(), 4);
            check(helper, hold(player, car, place(car, What.PLUG, 1), iridium, 60, () -> car.service().plug(1).kind() == Plug.Kind.IRIDIUM) && iridium.getCount() == 3, "an iridium one fits too");
            ItemStack glow = new ItemStack(ModItems.GLOW_PLUG.get());
            aim(player, car, place(car, What.PLUG, 1));
            check(helper, !ServiceWork.job(player, glow).can(), "a glow plug doesn't");
            ItemStack coil = new ItemStack(ModItems.IGNITION_COIL.get(), 2);
            check(helper, hold(player, car, place(car, What.COIL, 1), coil, 60, () -> car.service().coils() == 0) && coil.getCount() == 1, "a new coil" + says(player));
            check(helper, earned(player, "under_the_hood"), "that's a job done");
            hold(player, car, place(car, What.COIL, 3), coil, 60, () -> false);
            check(helper, coil.getCount() == 1, "swapping one that was fine costs nothing");
            // And testing with the scan tool, down to the light going out.
            idle(car, 5);
            ItemStack scanner = ModItems.SCAN_TOOL.get().getDefaultInstance();
            hold(player, car, place(car, What.PLUG, 1), scanner, 40, () -> false);
            check(helper, !earned(player, "diagnosis"), "that one's good");
            hold(player, car, place(car, What.PLUG, 0), scanner, 40, () -> false);
            check(helper, earned(player, "diagnosis"), "that one isn't" + says(player));
            ServiceWork.act(player, car, ServicePayload.CLEAR);
            check(helper, !car.service().isLit() && !earned(player, "light_goes_out"), "clearing it isn't fixing it");
            idle(car, 5);
            check(helper, car.service().isLit(), "it's back");
            car.setService(car.service().withPlug(0, Plug.NEW));
            ServiceWork.act(player, car, ServicePayload.CLEAR);
            check(helper, !car.service().isLit() && earned(player, "light_goes_out"), "now it's fixed");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** An oil change, all of it: pan, plug, wait, filter, plug, oil, and the pan out again. And what happens without the pan. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void anOilChange(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        List<String> done = new ArrayList<>();
        Consumer<CarServicedEvent> listener = event -> {
            if (event.player() == player) {
                done.add(((net.minecraft.network.chat.contents.TranslatableContents) event.job().getContents()).getKey().replace("service.reikocars.job.", ""));
            }
        };
        NeoForge.EVENT_BUS.addListener(CarServicedEvent.class, listener);
        Runnable after = () -> {
            NeoForge.EVENT_BUS.unregister(listener);
            leave(helper, player);
        };
        run(helper, after, () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = pickup(helper, "engine_v8");
            car.setOwner(player);
            car.setCondition(CarCondition.NEW.with(Part.OIL, 0.4F));
            car.setService(Service.NEW.withOilFilter(0.05F));
            Place drain = place(car, What.DRAIN, 0);
            Place filler = place(car, What.FILLER, 0);
            ItemStack wrench = ModItems.SOCKET_WRENCH.get().getDefaultInstance();
            ItemStack oil = new ItemStack(ModItems.MOTOR_OIL.get(), 3);
            check(helper, hold(player, car, drain, new ItemStack(ModItems.DRAIN_PAN.get()), 40, () -> car.service().hasPan()) && player.getMainHandItem().isEmpty(), "the pan goes under" + says(player));
            check(helper, hold(player, car, drain, wrench, 80, () -> car.service().drain() == 0), "three turns and it's out" + says(player));
            for (int i = 0; i < 60; i++) {
                car.tickCount++;
                car.servicing().tick(0.0, false, false);
            }
            check(helper, car.condition().oil() <= 0.0F && car.service().pan() > 0.3F, "it runs out into the pan: " + car.condition().oil() + ", " + car.service().pan());
            car.openings().hood(true);
            aim(player, car, filler);
            check(helper, !ServiceWork.job(player, oil).can(), "nobody pours oil in with the plug out" + says(player));
            check(helper, hold(player, car, place(car, What.OIL_FILTER, 0), new ItemStack(ModItems.OIL_FILTER.get()), 60, () -> car.service().oilFilter() == 1.0F), "a new filter" + says(player));
            hold(player, car, drain, wrench, 80, () -> car.service().drain() == Service.TIGHT);
            check(helper, car.service().drain() == Service.TIGHT, "the plug's done up: " + car.service().drain());
            check(helper, hold(player, car, filler, oil, 80, () -> car.condition().oil() == 1.0F) && oil.getCount() == 2, "and new oil" + says(player));
            ServiceWork.act(player, car, ServicePayload.TAKE_PAN);
            check(helper, !car.service().hasPan() && player.getInventory().countItem(ModItems.USED_OIL.get()) == 1 && player.getInventory().countItem(ModItems.DRAIN_PAN.get()) == 1, "the pan comes out with the old");
            check(helper, done.equals(List.of("oil_filter", "oil_and_filter")), "it's all in the book: " + done);
            check(helper, earned(player, "oil_change") && !earned(player, "you_forgot_the_pan"), "a proper job");
            // Topping up doesn't make old oil new.
            car.setCondition(car.condition().with(Part.OIL, 0.3F));
            check(helper, hold(player, car, filler, oil, 80, () -> car.condition().oil() > 0.3F) && car.condition().oil() == 0.6F, "topped up, no more: " + car.condition().oil());
            check(helper, car.service().oilFilter() == 1.0F && done.size() == 2, "that isn't a service");
            // And without the pan.
            hold(player, car, drain, wrench, 80, () -> car.service().drain() == 0);
            for (int i = 0; i < 90; i++) {
                car.tickCount++;
                car.servicing().tick(0.0, false, false);
            }
            check(helper, car.condition().oil() == 0.0F && !car.service().hasPan() && car.service().drain() == 0, "all over the floor: " + car.condition().oil() + ", " + car.service().drain());
            check(helper, earned(player, "you_forgot_the_pan"), "and they hear about it, " + player.distanceTo(car) + " away");
        });
        after.run();
        helper.succeed();
    }

    /** Its brakes are as good as its pads: they wear wheel by wheel, and new ones at one end bring back only that end. */
    @GameTest(template = YARD)
    public static void padsAreItsBrakes(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = car(helper, CarType.CRUISER_FRAME);
            car.setOwner(player);
            for (int i = 0; i < 100; i++) {
                car.setCondition(car.condition().with(Part.BRAKES, car.condition().brakes() - 0.006F));
            }
            Service is = car.service();
            float sum = is.pad(0) + is.pad(1) + is.pad(2) + is.pad(3);
            check(helper, Math.abs(sum / 4.0F - car.condition().brakes()) < 0.002F && Math.abs(car.condition().brakes() - 0.4F) < 0.01F, "on average: " + is.pads() + " for " + car.condition().brakes());
            check(helper, is.pad(0) < is.pad(2) && is.pad(1) < is.pad(3) && is.pad(0) != is.pad(1), "the front ones do the most of it: " + is.pads());
            car.setCondition(car.condition().with(Part.BRAKES, 0.02F));
            check(helper, car.service().pad(0) == 0.0F && Math.abs((car.service().pad(2) + car.service().pad(3)) / 4.0F - 0.02F) < 0.002F, "right through at the front: " + car.service().pads());
            idle(car, 5);
            check(helper, (car.service().codes() & Code.BRAKES.bit()) != 0, "its computer knows");
            ItemStack pads = new ItemStack(ModItems.BRAKE_PADS.get(), 2);
            aim(player, car, place(car, What.PADS, 0));
            check(helper, !ServiceWork.job(player, pads).can(), "the wheel's in the way" + says(player));
            wheelOff(car, 0);
            check(helper, hold(player, car, place(car, What.PADS, 0), pads, 120, () -> car.service().pad(0) == 1.0F) && pads.getCount() == 1, "new front pads" + says(player));
            check(helper, car.service().pad(1) == 1.0F && car.service().pad(3) < 0.1F && Math.abs(car.condition().brakes() - 0.52F) < 0.02F, "both sides, and half its brakes are back: " + car.condition().brakes());
            // The Repair Bench still does it all.
            car.setCondition(car.condition().with(Part.BRAKES, 1.0F));
            check(helper, car.service().pad(2) > 0.999F && car.service().pad(3) > 0.999F, "and a Repair Bench does the lot: " + car.service().pads());
        });
        leave(helper, player);
        helper.succeed();
    }

    /** It's all kept: in a save, sent to players, in the car's item, and with a part that comes off. */
    @GameTest(template = YARD)
    public static void serviceIsKept(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = pickup(helper, "engine_v8");
            car.setOwner(player);
            Service is = Service.NEW.withPlug(3, new Plug(Plug.Kind.IRIDIUM, 0.4F)).withPlug(5, Plug.NONE).withCoil(1, true).withBelt(0.3F).withOilFilter(0.2F).withAirFilter(0.6F)
                    .withPads(List.of(0.5F, 0.5F, 0.9F, 0.5F)).withFault(Fault.HOSE, true).withFault(Fault.TERMINALS, true).withFault(Fault.FAN_RELAY, true).withCodes(Code.LEAN.bit(), 2).withDrain(2);
            car.setCondition(CarCondition.NEW.with(Part.BRAKES, 0.6F));
            car.setService(is);
            var saved = Service.CODEC.encodeStart(NbtOps.INSTANCE, is).getOrThrow();
            check(helper, Service.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(is), "saved: " + saved);
            ByteBuf buffer = Unpooled.buffer();
            Service.STREAM_CODEC.encode(buffer, is);
            check(helper, Service.STREAM_CODEC.decode(buffer).equals(is) && !buffer.isReadable(), "sent");
            CustomCar again = pickup(helper, "engine_v8");
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, again.service().equals(is), "loaded: " + again.service());
            CompoundTag old = car.saveWithoutId(new CompoundTag());
            old.remove("Service");
            again.discard();
            again = pickup(helper, "engine_v8");
            again.load(old);
            check(helper, Math.abs(again.service().pad(0) - 0.6F) < 1.0E-4F && again.service().belt() == 1.0F, "one from before there was any of this has the brakes it had: " + again.service());
            again.discard();
            // What's wrong with a part goes with it.
            check(helper, !is.without(PartSlot.BATTERY).has(Fault.TERMINALS) && is.without(PartSlot.BATTERY).has(Fault.HOSE), "a battery's terminals get a wipe when it's undone");
            check(helper, is.without(PartSlot.ENGINE).plug(3).equals(Plug.NEW) && is.share(PartSlot.ENGINE).plug(3).equals(is.plug(3)) && is.without(PartSlot.ENGINE).has(Fault.FAN_RELAY), "an engine takes its plugs");
            ItemStack radiator = Assembly.asItem(car, PartSlot.RADIATOR);
            check(helper, radiator.getOrDefault(ModDataComponents.SERVICE.get(), Service.NEW).has(Fault.FAN_RELAY), "and a radiator its dead relay: " + radiator.getComponents());
            car.servicing().taken(PartSlot.RADIATOR);
            check(helper, !car.service().has(Fault.FAN_RELAY), "it's off the car");
            car.servicing().fitted(PartSlot.RADIATOR, radiator.get(ModDataComponents.SERVICE.get()), 1.0F);
            check(helper, car.service().equals(is), "and on again: " + car.service());
        });
        leave(helper, player);
        helper.succeed();
    }

    /** With its glow plugs burned out a diesel won't start from cold; warm, it does. */
    @GameTest(template = EMPTY)
    public static void coldDieselsNeedTheirGlowPlugs(GameTestHelper helper) {
        CustomCar car = pickup(helper, "engine_diesel_i4");
        Service is = Service.NEW;
        for (int i = 0; i < 4; i++) {
            is = is.withPlug(i, new Plug(Plug.Kind.STOCK, 0.0F));
        }
        car.setHeat(CustomCar.COLD);
        check(helper, Symptoms.isDiesel(car) && car.canRun(), "it starts");
        car.setService(is);
        check(helper, !car.canRun() && car.symptoms().dead == 0, "not without them");
        car.setHeat(80.0F);
        check(helper, car.canRun() && car.symptoms().power(80.0F) == 1.0, "warm, it doesn't need them");
        idle(car, 5);
        check(helper, car.service().codes() == Code.GLOW_PLUGS.bit() && car.service().misfires() == 0, "its computer does notice");
        car.setHeat(CustomCar.COLD);
        car.setService(is.withPlug(0, Plug.NEW).withPlug(2, Plug.NEW));
        check(helper, car.canRun() && car.symptoms().power(CustomCar.COLD) < 0.9, "half of them'll do, badly");
        helper.succeed();
    }

    /** A hood opens for whoever works under it, everything beneath can be got at then, and nobody drives off with it up. */
    @GameTest(template = YARD)
    public static void hoodsOpen(GameTestHelper helper) {
        CustomCar car = car(helper, CarType.MIDSIZE_FRAME);
        Place belt = place(car, What.BELT, 0);
        check(helper, car.openings().has(Opens.HOOD) && Places.covers(car, belt) == PartSlot.HOOD, "it's shut");
        car.openings().hood(true);
        check(helper, car.openings().isOpen(Opens.HOOD) && Places.covers(car, belt) == null, "and open");
        CompoundTag tag = car.saveWithoutId(new CompoundTag());
        CustomCar again = car(helper, CarType.MIDSIZE_FRAME);
        again.load(tag);
        check(helper, again.openings().isOpen(Opens.HOOD), "it's still up tomorrow");
        car.openings().hood(false);
        check(helper, Places.covers(car, belt) == PartSlot.HOOD, "shut again");
        helper.succeed();
    }

    /** Everything it takes can be made and has a name, and says what it's for. */
    @GameTest(template = EMPTY)
    public static void itCanAllBeMade(GameTestHelper helper) {
        JsonObject lang = JsonParser.parseReader(new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        List<String> wrong = new ArrayList<>();
        List<Item> made = helper.getLevel().getRecipeManager().getRecipes().stream().map(recipe -> recipe.value().getResultItem(helper.getLevel().registryAccess()).getItem()).toList();
        int count = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof ServiceItem service) {
                count++;
                String id = item.getDescriptionId();
                boolean two = service.kind.isTool() || service.kind == ServiceItem.Kind.OIL || service.kind == ServiceItem.Kind.PADS || service.kind == ServiceItem.Kind.PAN;
                if (!lang.has(id) || !lang.has(id + ".use1") || two && !lang.has(id + ".use2")) {
                    wrong.add(id + " has no words");
                }
                if (!made.contains(item)) {
                    wrong.add(id + " can't be made");
                }
                if (ReikoCars.class.getResource("/assets/reikocars/textures/item/" + BuiltInRegistries.ITEM.getKey(item).getPath() + ".png") == null) {
                    wrong.add(id + " has no picture");
                }
            }
        }
        for (Code code : Code.ALL) {
            for (var text : List.of(code.says(1), code.couldBe())) {
                String key = ((net.minecraft.network.chat.contents.TranslatableContents) text.getContents()).getKey();
                if (!lang.has(key)) {
                    wrong.add(key);
                }
            }
        }
        for (Fault fault : Fault.ALL) {
            for (String key : List.of("service.reikocars.part." + fault.id(), fault.item() == null ? "service.reikocars.part.terminals" : "service.reikocars.job." + fault.id())) {
                if (!lang.has(key)) {
                    wrong.add(key);
                }
            }
        }
        for (ServiceWork.Does does : ServiceWork.Does.values()) {
            if (!lang.has("service.reikocars.hud.does." + does.id())) {
                wrong.add("hud.does." + does.id());
            }
        }
        for (Reading reading : Reading.of(pickup(helper, "engine_v8"), 900.0, 0.0, 0.0, false)) {
            if (!lang.has("service.reikocars.live." + reading.id())) {
                wrong.add("live." + reading.id());
            }
        }
        check(helper, wrong.isEmpty() && count == 18, count + " things, and wrong: " + wrong);
        check(helper, new ItemStack(ModItems.USED_OIL.get()).getBurnTime(null) == 800, "used oil burns");
        helper.succeed();
    }
}
