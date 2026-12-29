package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarTank;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.electric.ElectricDrive;
import com.reiko.cars.electric.ElectricDrive.Braking;
import com.reiko.cars.electric.ElectricDrive.Mode;
import com.reiko.cars.electric.HomeChargerBlock;
import com.reiko.cars.electric.HomeChargerBlockEntity;
import com.reiko.cars.electric.HybridStats;
import com.reiko.cars.electric.PowerPack;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.economy.api.EconomyApi;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Battery packs built up out of modules, electric motors built by hand, hybrids, range extenders, braking that charges, and chargers for a garage wall. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class ElectricGameTests {
    private static final String EMPTY = "empty";
    private static final FrameKind MIDSIZE = FrameKind.of(CarType.MIDSIZE_FRAME);

    private ElectricGameTests() {
    }

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    /** {@code build} with {@code parts} in place of whatever's where they go; only as many modules as there's room for. */
    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = part(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (part.kind() != PartKind.PACK_MODULE || PartSlot.MODULES.indexOf(slot) < build.part(PartSlot.FUEL_TANK).stat("modules")) {
                    build = build.with(slot, Fitted.tight(part));
                }
            }
        }
        return build;
    }

    private static Build without(Build build, PartSlot... slots) {
        for (PartSlot slot : slots) {
            build = build.without(slot);
        }
        return build;
    }

    /** An ordinary car with an electric motor in it, and an empty battery case. */
    private static Build electric(String motor, String pack) {
        return with(without(Examples.of(CarType.MIDSIZE_FRAME), PartSlot.INTAKE, PartSlot.IGNITION, PartSlot.ALTERNATOR, PartSlot.BATTERY, PartSlot.FUEL_PUMP, PartSlot.EXHAUST),
                motor, "transmission_single", pack);
    }

    /** The same with an engine, and an electric motor to help it. */
    private static Build hybrid(String motor, String pack) {
        return with(Examples.of(CarType.MIDSIZE_FRAME), "drive_front", motor, pack);
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(MIDSIZE, build);
    }

    private static boolean has(BuildStats stats, BuildStats.Reason reason) {
        return stats.problems.stream().anyMatch(problem -> problem.reason() == reason);
    }

    private static CustomCar parked(GameTestHelper helper, Build build) {
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        car.setBuild(build);
        return car;
    }

    // ---- battery packs ----

    /** What's in a case adds up, held back by the worst of it unless something looks after each; and a motor gets no more than it gives. */
    @GameTest(template = EMPTY)
    public static void packsAddUp(GameTestHelper helper) {
        Build bare = electric("engine_electric_dual", "pack_skateboard");
        check(helper, has(stats(bare), BuildStats.Reason.EMPTY_PACK) && !stats(bare).canRun(), "an empty case runs nothing: " + stats(bare).problems);
        Build unmanaged = with(bare, "module_lithium");
        check(helper, has(stats(unmanaged), BuildStats.Reason.NO_MANAGER), "nor does one that nothing looks after");
        BuildStats full = stats(with(unmanaged, "bms_basic"));
        check(helper, full.canRun() && full.pack.modules == 8 && full.pack.room == 8, "eight modules, and away: " + full.problems);
        check(helper, Math.abs(full.tank - 160_000.0) < 1.0 && Math.abs(full.pack.push - 1360.0) < 0.1 && full.limitedBy == null, "eight times as much: " + full.tank + " " + full.pack.push);
        // One old one in with them.
        Build mixed = with(unmanaged, "bms_basic").with(PartSlot.MODULE_3, Fitted.tight(part("module_lead")));
        BuildStats held = stats(mixed);
        BuildStats free = stats(with(mixed, "bms_smart"));
        check(helper, Math.abs(held.tank - 64_000.0) < 1.0 && held.pack.worst == PartSlot.MODULE_3, "the worst sets the pace: " + held.tank + ", " + held.pack.worst);
        check(helper, Math.abs(free.tank - 148_000.0) < 1.0 && free.pack.worst == null, "a smart manager lets the rest be: " + free.tank);
        check(helper, held.horsepower == free.horsepower && held.limitedBy == PartSlot.FUEL_TANK && held.topSpeed < free.topSpeed && free.limitedBy == null,
                "and a pack that can't push holds the motor back: " + held.limitedBy + " " + held.topSpeed);
        BuildStats race = stats(with(bare, "module_race", "bms_race", "cooler_chiller"));
        BuildStats warm = stats(with(bare, "module_race", "bms_race"));
        check(helper, race.pack.push > full.pack.push * 2.0 && race.tank < full.tank && race.pack.fill > warm.pack.fill * 2.0, "power, not distance; and a chiller fills it faster");
        BuildStats solid = stats(with(bare, "module_solid", "bms_smart"));
        check(helper, solid.tank > full.tank && solid.mass < full.mass, "more in less");
        // The sealed ones are as they were.
        BuildStats sealed = stats(electric("engine_electric_dual", "pack_large"));
        check(helper, sealed.canRun() && sealed.tank == 140_000.0 && sealed.limitedBy == null && !sealed.pack.isBuilt(), "a sealed pack never minds");
        helper.succeed();
    }

    /** What goes in a battery case, in what order, and what doesn't; and each module keeps its share of the charge when it's taken out. */
    @GameTest(template = EMPTY)
    public static void modulesGoInByHand(GameTestHelper helper) {
        Build tray = electric("engine_electric", "pack_tray");
        check(helper, Assembly.refusal(MIDSIZE, tray, PartSlot.MODULE_1, part("module_iron")) == null, "a module goes in a case");
        check(helper, Assembly.refusal(MIDSIZE, tray, PartSlot.MODULE_5, part("module_iron")) != null, "four in one for four");
        check(helper, Assembly.refusal(MIDSIZE, electric("engine_electric", "pack_small"), PartSlot.MODULE_1, part("module_iron")) != null, "none in a sealed one");
        check(helper, Assembly.refusal(MIDSIZE, Examples.of(CarType.MIDSIZE_FRAME), PartSlot.PACK_MANAGER, part("bms_basic")) != null, "and none in a fuel tank");

        ServerPlayer builder = join(helper);
        run(helper, () -> leave(helper, builder), () -> {
            builder.setGameMode(GameType.SURVIVAL);
            CustomCar car = parked(helper, with(tray, "bms_smart"));
            builder.moveTo(car.position().add(1.5, 0.0, 0.0));
            for (int i = 0; i < 3; i++) {
                ItemStack module = CustomPartItem.stack(Fitted.tight(part(i == 0 ? "module_lead" : "module_lithium")));
                module.set(com.reiko.cars.registry.ModDataComponents.FUEL.get(), i == 0 ? 8_000.0 : 5_000.0);
                Fitted fitted = CustomPartItem.fitted(module, 0);
                car.setBuild(car.build().with(PartSlot.MODULES.get(i), fitted.withBolts(2)));
                car.settle(PartSlot.MODULES.get(i), module);
            }
            check(helper, Math.abs(car.fuel() - 18_000.0) < 1.0, "what was in each is in the pack: " + car.fuel());
            check(helper, Math.abs(car.tankCapacity() - 48_000.0) < 1.0, "of all they hold: " + car.tankCapacity());
            List<ItemStack> off = car.takeOff(PartSlot.MODULE_1);
            double took = off.getFirst().getOrDefault(com.reiko.cars.registry.ModDataComponents.FUEL.get(), 0.0);
            check(helper, Math.abs(took - 3_000.0) < 1.0 && Math.abs(car.fuel() - 15_000.0) < 1.0, "it takes its share with it: " + took + ", leaving " + car.fuel());
            car.discard();
        });
        leave(helper, builder);
        helper.succeed();
    }

    // ---- electric motors built by hand ----

    /** Built from stock parts it's the one that comes in one piece; better ones make more; and too much current burns out the weakest. */
    @GameTest(template = EMPTY)
    public static void motorsAreBuiltByHand(GameTestHelper helper) {
        for (String size : new String[] {"", "_dual", "_rig"}) {
            Fitted built = Engines.stock(part("block_electric" + size), Grade.STOCK);
            EnginePower one = new EnginePower(Fitted.tight(part("engine_electric" + size)), Build.EMPTY);
            EnginePower other = new EnginePower(built, Build.EMPTY);
            check(helper, Engines.isFinished(built) && built.inside().size() == 4, "four parts in it");
            check(helper, Math.abs(one.horsepower - other.horsepower) < 0.5 && Math.abs(one.redline - other.redline) < 1.0 && !other.isOverstrained(),
                    size + " makes what a sealed one does: " + one.horsepower + " " + other.horsepower);
        }
        Fitted stock = Engines.stock(part("block_electric"), Grade.STOCK);
        check(helper, Engines.refusal(stock.withInside(Build.EMPTY), PartSlot.PISTONS, part("pistons_cast")) != null, "no pistons in a motor");
        check(helper, Engines.refusal(Engines.stock(part("block_v8"), Grade.STOCK).withInside(Build.EMPTY), PartSlot.ROTOR, part("rotor_magnet")) != null, "no rotor in a V8");
        check(helper, Engines.refusal(stock.withInside(Build.EMPTY), PartSlot.ROTOR, part("rotor_magnet")) != null
                && Engines.refusal(stock.withInside(Build.EMPTY), PartSlot.STATOR, part("windings_hairpin")) == null, "the windings go in first");
        EnginePower plain = new EnginePower(stock, Build.EMPTY);
        EnginePower hairpin = new EnginePower(swapped(stock, "windings_hairpin"), Build.EMPTY);
        EnginePower carbon = new EnginePower(swapped(stock, "rotor_carbon"), Build.EMPTY);
        EnginePower carbide = new EnginePower(swapped(stock, "inverter_carbide"), Build.EMPTY);
        EnginePower axial = new EnginePower(swapped(stock, "windings_axial"), Build.EMPTY);
        check(helper, hairpin.horsepower > plain.horsepower * 1.1 && carbon.redline > plain.redline * 1.3, "more copper, more power; a sleeve, more revs");
        check(helper, carbide.regen > plain.regen && carbide.burn < plain.burn, "a better inverter wastes less, both ways");
        check(helper, axial.torque(1000.0) > plain.torque(1000.0) && axial.redline < plain.redline, "a pancake pulls");
        check(helper, plain.torque(500.0) > plain.torque(plain.redline * 0.9) * 1.5, "all its torque's at the bottom");

        // Turned up on a dyno.
        Build build = with(electric("engine_electric", "pack_tray"), "module_race", "bms_smart").with(PartSlot.ENGINE, stock);
        check(helper, Dial.CURRENT.isOn(build) && !Dial.CURRENT.isOn(electric("engine_electric", "pack_small")) && !Dial.CURRENT.isOn(Examples.of(CarType.MIDSIZE_FRAME)),
                "it's only one that's been built that turns up");
        Build up = Dial.CURRENT.set(build, 99);
        check(helper, stats(up).horsepower > stats(build).horsepower * 1.15 && stats(up).engine.strain > stats(build).engine.strain && stats(up).heat > stats(build).heat, "more current, more of everything");
        Build cooked = Dial.CURRENT.set(build.with(PartSlot.ENGINE, swapped(swapped(stock, "windings_hairpin"), "jacket_fins")), 99);
        CustomCar car = parked(helper, cooked);
        check(helper, car.stats().engine.isOverstrained() && car.stats().engine.weakest == PartSlot.MOTOR_COOLING, "too much for a few fins: " + car.stats().engine.weakest);
        check(helper, car.strainEngine(1000.0) && !car.build().get(PartSlot.ENGINE).inside().has(PartSlot.MOTOR_COOLING) && !car.canRun(), "and they're what goes");
        car.discard();
        helper.succeed();
    }

    private static Fitted swapped(Fitted engine, String id) {
        CustomPart part = part(id);
        return engine.withInside(engine.inside().with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part)));
    }

    // ---- hybrids ----

    /** What each sort of hybrid does for the same car, and what goes with what. */
    @GameTest(template = EMPTY)
    public static void hybridsHelp(GameTestHelper helper) {
        BuildStats plain = stats(with(Examples.of(CarType.MIDSIZE_FRAME), "drive_front"));
        BuildStats mild = stats(with(Examples.of(CarType.MIDSIZE_FRAME), "drive_front", "alternator_hybrid", "hybrid_nickel"));
        BuildStats full = stats(hybrid("assist_flywheel", "hybrid_lithium"));
        BuildStats axle = stats(hybrid("assist_axle", "hybrid_plugin"));
        check(helper, plain.hybrid == null && mild.hybrid.isHybrid() && !mild.hybrid.goesAlone(), "one on the belt helps, and no more than that");
        check(helper, mild.acceleration > plain.acceleration && full.acceleration > mild.acceleration, "each pulls harder than the last: " + plain.acceleration + " " + mild.acceleration + " " + full.acceleration);
        check(helper, full.hybrid.goesAlone() && full.hybrid.motors.speed() > 0.3 && full.hybrid.motors.speed() < 1.0 && full.hybrid.engine.speed() <= 1.0,
                "it goes on electricity, not as fast: " + full.hybrid.motors + " " + full.hybrid.engine);
        check(helper, full.drives(0) && !full.drives(2) && axle.drives(0) && axle.drives(2) && axle.hybrid.blocksAlone() > full.hybrid.blocksAlone() * 2.0,
                "an electric axle turns the other wheels, and a plug-in goes further: " + axle.hybrid.blocksAlone() + " " + full.hybrid.blocksAlone());
        BuildStats weak = stats(hybrid("assist_axle", "hybrid_nickel"));
        check(helper, weak.hybrid.assist < axle.hybrid.assist, "a pack that can't push holds that back too");
        check(helper, stats(with(Examples.of(CarType.MIDSIZE_FRAME), "drive_front", "assist_axle")).hybrid == null, "with no pack it does nothing");

        Build front = with(Examples.of(CarType.MIDSIZE_FRAME), "drive_front");
        check(helper, Assembly.refusal(MIDSIZE, front, PartSlot.ASSIST_MOTOR, part("assist_hubs")) == null, "hub motors go on the wheels the engine doesn't turn");
        check(helper, Assembly.refusal(MIDSIZE, with(front, "drive_all"), PartSlot.ASSIST_MOTOR, part("assist_hubs")) != null, "with none of those there's nowhere for them");
        check(helper, Assembly.refusal(MIDSIZE, with(front, "drive_all"), PartSlot.ASSIST_MOTOR, part("assist_flywheel")) == null, "one behind the engine doesn't care");
        Build ev = electric("engine_electric", "pack_small");
        check(helper, Assembly.refusal(MIDSIZE, ev, PartSlot.HYBRID_PACK, part("hybrid_lithium")) != null && Assembly.refusal(MIDSIZE, ev, PartSlot.GENERATOR, part("generator_twin")) == null
                && Assembly.refusal(MIDSIZE, front, PartSlot.GENERATOR, part("generator_twin")) != null, "an electric car takes an engine to charge it, and only one of those does");
        helper.succeed();
    }

    /** Left to itself it moves off on its motors, without a drop of gas; told to be a sports car, it doesn't. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void hybridsMoveOffOnElectricity(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        CustomCar car = WildGameTests.driven(helper, driver, CarType.MIDSIZE_FRAME, hybrid("assist_axle", "hybrid_plugin"), 5.0, 1.0, 4.0);
        ElectricDrive drive = car.electricDrive();
        drive.setReserve(drive.capacity());
        double[] was = new double[3];
        helper.runAtTickTime(5, () -> {
            car.setInput(true, false, false, false, false);
            was[0] = car.fuel();
            was[1] = drive.reserve();
            was[2] = car.getZ();
        });
        helper.runAtTickTime(40, () -> run(helper, () -> leave(helper, driver), () -> {
            check(helper, car.getZ() - was[2] > 1.0 && car.isEngineRunning(), "it's off: " + (car.getZ() - was[2]));
            check(helper, drive.isSilent() && drive.isOnMotors() && car.fuel() == was[0], "with its engine stopped: " + (was[0] - car.fuel()));
            double far = car.getZ() - was[2];
            double each = (was[1] - drive.reserve()) / far;
            check(helper, each > 20.0 && each < 60.0, "on what's in its pack: " + each + " MJ a block");
            drive.setMode(Mode.SPORT);
        }));
        helper.runAtTickTime(50, () -> run(helper, () -> leave(helper, driver), () -> {
            check(helper, !drive.isSilent() && drive.isHelping() && car.fuel() < was[0], "and now with both");
            was[0] = car.fuel();
            drive.setMode(Mode.CHARGE);
            drive.setReserve(drive.capacity() * 0.5);
            was[1] = drive.reserve();
            car.setInput(false, false, false, false, true);
        }));
        helper.runAtTickTime(110, () -> run(helper, () -> leave(helper, driver), () -> {
            check(helper, drive.isFilling() && drive.reserve() > was[1] + 100.0 && car.fuel() < was[0] - 300.0, "standing there with its engine running, it fills: " + (drive.reserve() - was[1]));
            // Out of gas, and with a flat battery, there's still the pack.
            car.setFuel(0.0);
            car.setCharge(0.0F);
            drive.setMode(Mode.AUTO);
            car.setInput(true, false, false, false, false);
            was[2] = car.getZ();
        }));
        helper.runAtTickTime(140, () -> run(helper, () -> leave(helper, driver), () -> {
            check(helper, car.hasFuel() && car.canRun() && car.getZ() - was[2] > 0.5, "it gets home on what's left: " + (car.getZ() - was[2]));
            drive.setReserve(0.0);
            check(helper, !car.hasFuel() && !car.isEngineRunning(), "until that's gone too");
            leave(helper, driver);
            car.discard();
            helper.succeed();
        }));
    }

    /** Going along steadily, the engine does the work and has some over for the pack; and there's gas saved doing it both ways. */
    @GameTest(template = EMPTY)
    public static void hybridsShareTheWork(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = parked(helper, hybrid("assist_axle", "hybrid_lithium"));
            car.setFuel(car.tankCapacity());
            car.setCharge(1.0F);
            driver.startRiding(car, true);
            ElectricDrive drive = car.electricDrive();
            double cruise = car.stats().topSpeed * car.stats().hybrid.engine.speed() * 0.92 * CarsConfig.get(CarsConfig.SPEED);
            drive.setPedal(true);
            drive.setReserve(drive.capacity() * 0.4);
            double before = drive.reserve();
            for (int i = 0; i < 100; i++) {
                drive.tick(cruise, true);
            }
            check(helper, drive.isFilling() && !drive.isSilent() && drive.reserve() > before && drive.thirst() > 1.0, "it's filling on the way: " + (drive.reserve() - before));
            // Slower than that it's gaining speed: both of them.
            drive.setReserve(drive.capacity() * 0.9);
            drive.tick(cruise * 0.7, true);
            check(helper, drive.isHelping() && drive.thirst() < 1.0 && drive.pace() == 1.0, "flat out, they both push");
            drive.setPedal(false);
            drive.tick(cruise * 0.7, true);
            check(helper, drive.isSilent() && !drive.isOnMotors() && drive.thirst() == 0.0, "and with a foot off the gas, nothing burns");
            // One that can't move it by itself stops at the lights, and starts again to go.
            car.setBuild(with(Examples.of(CarType.MIDSIZE_FRAME), "drive_front", "alternator_hybrid", "hybrid_nickel"));
            drive.setReserve(drive.capacity() * 0.9);
            drive.tick(0.0, true);
            check(helper, drive.isSilent(), "it stops at the lights");
            drive.setPedal(true);
            drive.tick(0.0, true);
            check(helper, !drive.isSilent() && drive.isHelping() && !drive.modes().contains(Mode.ELECTRIC), "and it takes the engine to go");
            car.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** An engine that never turns a wheel: on when the pack's low, off when it isn't, and enough to limp home on with that empty. */
    @GameTest(template = EMPTY)
    public static void rangeExtendersFillThePack(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = parked(helper, with(electric("engine_electric", "pack_small"), "generator_twin"));
            car.setFuel(car.tankCapacity() * 0.5);
            driver.startRiding(car, true);
            ElectricDrive drive = car.electricDrive();
            HybridStats hybrid = drive.stats();
            check(helper, hybrid.isExtended() && drive.capacity() == FuelType.GASOLINE.bucketEnergy && car.canRun(), "a bucket of gasoline of its own: " + car.stats().problems);
            drive.setReserve(drive.capacity());
            drive.tick(0.3, true);
            check(helper, !drive.isExtending(), "half full, it's not wanted");
            car.setFuel(car.tankCapacity() * 0.2);
            double before = car.fuel();
            for (int i = 0; i < 100; i++) {
                drive.tick(0.3, true);
            }
            double made = car.fuel() - before;
            double burned = drive.capacity() - drive.reserve();
            check(helper, drive.isExtending() && Math.abs(made - 1600.0) < 1.0 && Math.abs(made / burned - HybridStats.EXTENDS) < 0.01, "it makes " + made + " MJ of " + burned);
            car.setFuel(0.0);
            check(helper, car.hasFuel() && drive.pace() < 0.95 && drive.pace() > 0.2, "with nothing in the pack it limps: " + drive.pace());
            drive.setMode(Mode.ELECTRIC);
            drive.tick(0.3, true);
            check(helper, !drive.isExtending() && !car.hasFuel(), "unless it's told not to");
            // It takes both kinds.
            drive.setReserve(0.0);
            check(helper, car.takesFuel(FuelType.GASOLINE) && car.takesFuel(FuelType.ELECTRIC) && !car.takesFuel(FuelType.DIESEL), "gas in one hole, electricity in the other");
            int poured = new CarTank(car).fill(new net.neoforged.neoforge.fluids.FluidStack(CarGameTests.bc("fuel_light"), 1000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
            check(helper, poured == 1000 && drive.reserveFraction() == 1.0F && car.fuel() == 0.0, "a bucket goes in its own tank: " + poured + " " + drive.reserveFraction());
            car.addFuel(FuelType.ELECTRIC, 5_000.0);
            check(helper, car.fuel() == 5_000.0, "and a charge in the pack");
            car.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    // ---- braking that charges ----

    /** Lifting off slows it, as much as its driver's asked for, and puts some of that back; with one pedal it comes to a stop. */
    @GameTest(template = YARD, timeoutTicks = 220)
    public static void liftingOffChargesIt(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Build build = with(electric("engine_electric_dual", "pack_skateboard"), "module_lithium", "bms_smart");
        CustomCar car = WildGameTests.driven(helper, driver, CarType.MIDSIZE_FRAME, build, 5.0, 1.0, 3.0);
        car.setFuel(car.tankCapacity() * 0.5);
        ElectricDrive drive = car.electricDrive();
        check(helper, drive.braking() == Braking.LIGHT, "a little, to begin with");
        double light = drive.coasts();
        drive.setBraking(Braking.ONE_PEDAL);
        check(helper, drive.coasts() > light * 3.0 && drive.spares() == 0.5, "a lot, for one pedal");
        double[] was = new double[2];
        for (int i = 5; i < 200; i++) {
            helper.runAtTickTime(i, () -> car.setInput(car.getZ() < helper.absoluteVec(new Vec3(0.0, 0.0, 12.0)).z && was[1] == 0.0, false, false, false, false));
        }
        helper.runAtTickTime(6, () -> was[0] = car.getZ());
        helper.succeedWhen(() -> {
            if (car.getZ() >= helper.absoluteVec(new Vec3(0.0, 0.0, 12.0)).z) {
                was[1] = 1.0;
            }
            helper.assertTrue(was[1] > 0.0 && Math.abs(car.pace()) < 0.001, "still going at " + car.pace());
            leave(helper, driver);
            car.discard();
        });
    }

    /** What it gets back is what any electric car does, as fast as its pack takes it and as good as its motor is at it. */
    @GameTest(template = EMPTY)
    public static void brakingFillsThePack(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = parked(helper, with(electric("engine_electric", "pack_skateboard"), "module_lithium", "bms_smart"));
            driver.startRiding(car, true);
            ElectricDrive drive = car.electricDrive();
            car.setFuel(20_000.0);
            drive.recover(0.5);
            double got = car.fuel() - 20_000.0;
            check(helper, got > 80.0 && got < 400.0, "half a block a tick of speed is worth " + got);
            car.setFuel(car.tankCapacity());
            drive.recover(0.5);
            check(helper, car.fuel() == car.tankCapacity(), "a full one takes no more");
            car.setBuild(with(electric("engine_electric", "pack_tray"), "module_lead", "bms_basic"));
            car.setFuel(1_000.0);
            drive.recover(5.0);
            check(helper, car.fuel() - 1_000.0 <= car.stats().pack.fill * 30.0 + 0.1, "and lead only so fast: " + (car.fuel() - 1_000.0));
            car.setBuild(hybrid("assist_axle", "hybrid_lithium"));
            car.setFuel(50_000.0);
            drive.setReserve(1_000.0);
            drive.recover(0.5);
            check(helper, drive.reserve() > 1_050.0 && car.fuel() == 50_000.0, "a hybrid's goes in its pack: " + drive.reserve());
            // The advancement's for a good deal of it.
            for (int i = 0; i < 80; i++) {
                drive.setReserve(1_000.0);
                drive.recover(0.5);
            }
            check(helper, earned(driver, "something_for_nothing"), "something for nothing");
            car.setBuild(Examples.of(CarType.MIDSIZE_FRAME));
            check(helper, drive.coasts() == 0.0 && drive.spares() == 0.0 && drive.stats() == null && drive.modes().isEmpty(), "a car with neither does none of it");
            car.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** How it's set and what's in its other pack go with it: in the world's save, and picked up. */
    @GameTest(template = EMPTY)
    public static void drivesAreKept(GameTestHelper helper) {
        CustomCar car = parked(helper, hybrid("assist_axle", "hybrid_lithium"));
        ElectricDrive drive = car.electricDrive();
        drive.setMode(Mode.CHARGE);
        drive.setBraking(Braking.STRONG);
        drive.setReserve(drive.capacity() * 0.75);
        CompoundTag tag = car.saveWithoutId(new CompoundTag());
        CustomCar again = parked(helper, Build.EMPTY);
        again.load(tag);
        check(helper, again.electricDrive().mode() == Mode.CHARGE && again.electricDrive().braking() == Braking.STRONG && Math.abs(again.electricDrive().reserveFraction() - 0.75F) < 0.01F,
                "the next day: " + again.electricDrive().mode() + " " + again.electricDrive().reserveFraction());
        CustomCar put = parked(helper, Build.EMPTY);
        put.setUpFrom(car.toItem());
        check(helper, put.electricDrive().mode() == Mode.CHARGE && put.electricDrive().braking() == Braking.STRONG && Math.abs(put.electricDrive().reserveFraction() - 0.75F) < 0.01F,
                "put down again: " + put.electricDrive().reserveFraction());
        put.setBuild(put.build().without(PartSlot.HYBRID_PACK));
        check(helper, put.electricDrive().reserve() == 0.0 && put.electricDrive().stats() == null, "with the pack out there's nothing left in it");
        // And one that was there before any of this.
        tag.remove("Drive");
        tag.remove("Reserve");
        again.load(tag);
        check(helper, again.electricDrive().mode() == Mode.AUTO && again.electricDrive().braking() == Braking.LIGHT, "an old one starts out as it comes");
        for (CustomCar each : List.of(car, again, put)) {
            each.discard();
        }
        helper.succeed();
    }

    /** The ones that come finished go, with nothing missing. */
    @GameTest(template = EMPTY)
    public static void electricExamplesRun(GameTestHelper helper) {
        for (Examples.Wild example : Examples.electric()) {
            BuildStats stats = new BuildStats(FrameKind.of(example.type()), example.build());
            check(helper, stats.canRun(), example.id() + ": " + stats.problems);
            for (PartSlot slot : example.build().slots()) {
                check(helper, Assembly.refusal(FrameKind.of(example.type()), example.build().without(slot), slot, example.build().get(slot)) == null
                        || !FrameKind.of(example.type()).takes(slot, example.build().part(slot)) == false, example.id() + " takes its " + slot.id());
            }
        }
        BuildStats fast = new BuildStats(FrameKind.of(CarType.SPORT_FRAME), Examples.electric("silent_runner").build());
        check(helper, fast.horsepower > 600.0 && fast.limitedBy != PartSlot.FUEL_TANK && fast.pack.modules == 8, "the quick one: " + fast.horsepower + " " + fast.limitedBy);
        check(helper, new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), Examples.electric("plug_in_wagon").build()).hybrid.plugs, "the one that plugs in");
        check(helper, new BuildStats(FrameKind.of(CarType.OFF_ROAD_FRAME), Examples.electric("long_way_round").build()).hybrid.isExtended(), "the one with an engine to charge it");
        helper.succeed();
    }

    // ---- home chargers ----

    /** A charger on a wall of its own, {@code owner}'s, beside where the car goes. */
    private static HomeChargerBlockEntity charger(GameTestHelper helper, ServerPlayer owner, boolean fast, BlockPos at) {
        helper.setBlock(at.north(), Blocks.STONE);
        helper.setBlock(at, (fast ? ModBlocks.FAST_CHARGER : ModBlocks.HOME_CHARGER).get().defaultBlockState().setValue(HomeChargerBlock.FACING, Direction.SOUTH));
        HomeChargerBlockEntity charger = (HomeChargerBlockEntity) helper.getBlockEntity(at);
        charger.setOwner(owner);
        return charger;
    }

    private static void click(GameTestHelper helper, ServerPlayer player, BlockPos at) {
        BlockPos pos = helper.absolutePos(at);
        helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, new BlockHitResult(pos.getCenter(), Direction.SOUTH, pos, false));
    }

    /** Its plug, from the wall to the car: it charges by itself, off its own power first and then its owner's bill, and holds the car where it is. */
    @GameTest(template = YARD, timeoutTicks = 200, batch = "home_charger")
    public static void homeChargersCharge(GameTestHelper helper) {
        net.minecraft.server.level.ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        level.setDayTime(6000);
        EconomyApi eco = EconomyApi.get();
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        Runnable done = () -> {
            leave(helper, owner, stranger);
            level.setDayTime(time);
        };
        eco.deposit(level.getServer(), owner.getUUID(), 100_000, "test");
        BlockPos at = new BlockPos(3, 2, 5);
        HomeChargerBlockEntity charger = charger(helper, owner, true, at);
        CustomCar car = parked(helper, with(electric("engine_electric", "pack_small"), "port_fast"));
        car.setPos(helper.absoluteVec(new Vec3(5.0, 1.0, 9.0)));
        car.setOwner(owner);
        car.setFuel(6_000.0);
        long[] bank = new long[1];
        run(helper, done, () -> {
            owner.moveTo(helper.absoluteVec(new Vec3(4.0, 1.0, 7.0)));
            stranger.moveTo(helper.absoluteVec(new Vec3(4.0, 1.0, 7.0)));
            click(helper, stranger, at);
            check(helper, charger.carrier() == null, "it's not everybody's");
            click(helper, owner, at);
            check(helper, owner.getUUID().equals(charger.carrier()) && helper.getBlockState(at).getValue(HomeChargerBlock.OUT), "its plug's in their hand");
            click(helper, owner, at);
            check(helper, charger.carrier() == null && !helper.getBlockState(at).getValue(HomeChargerBlock.OUT), "and back on its hook");
            click(helper, owner, at);
            car.interact(owner, InteractionHand.MAIN_HAND);
            check(helper, helper.absolutePos(at).equals(car.pluggedIn()) && charger.isPluggedInTo(car) && owner.getVehicle() == null, "and in the car: " + car.pluggedIn());
            check(helper, earned(owner, "full_by_morning"), "charged at home");
            charger.addMj(1_000);
            bank[0] = eco.getBalance(level.getServer(), owner.getUUID());
        });
        helper.runAtTickTime(21, () -> run(helper, done, () -> {
            // (Some twenty ticks, at 48 a tick: that's all a sealed pack that size takes at once with nothing to cool it.)
            double in = car.fuel() - 6_000.0;
            check(helper, in > 800.0 && in <= 1_260.0, "it's charging: " + in);
            check(helper, charger.status() == HomeChargerBlockEntity.Status.CHARGING && charger.percent() > 10, "and says so: " + charger.status() + " " + charger.percent());
            owner.startRiding(car, true);
            car.setInput(true, false, false, false, false);
        }));
        helper.runAtTickTime(60, () -> run(helper, done, () -> {
            check(helper, charger.storedMj() == 0 && car.fuel() > 7_500.0, "its own power's gone, and it goes on: " + car.fuel());
            Vec3 moved = car.position().subtract(helper.absoluteVec(new Vec3(5.0, 1.0, 9.0)));
            check(helper, moved.horizontalDistance() < 0.6, "and it's not to be driven off with: " + moved);
            car.setInput(false, false, false, false, false);
            owner.stopRiding();
            charger.set(50, false, true, false);
            car.setFuel(car.tankCapacity() * 0.4998);
        }));
        helper.runAtTickTime(66, () -> run(helper, done, () -> {
            check(helper, charger.status() == HomeChargerBlockEntity.Status.DONE && car.fuelFraction() < 0.502F, "it stops where it's told: " + charger.status() + " " + car.fuelFraction());
            charger.set(100, true, true, false);
        }));
        helper.runAtTickTime(70, () -> run(helper, done, () -> {
            check(helper, charger.status() == HomeChargerBlockEntity.Status.WAITING, "it waits for the night: " + charger.status());
            double day = charger.price();
            level.setDayTime(18000);
            level.updateSkyBrightness();
            check(helper, charger.price() < day * 0.6, "which is cheaper: " + charger.price() + " of " + day);
        }));
        helper.runAtTickTime(76, () -> run(helper, done, () -> {
            check(helper, charger.status() == HomeChargerBlockEntity.Status.CHARGING, "and here it is");
            charger.set(100, false, false, false);
        }));
        helper.runAtTickTime(80, () -> run(helper, done, () -> {
            check(helper, charger.status() == HomeChargerBlockEntity.Status.NO_POWER, "with nothing but its own there's none: " + charger.status());
            CompoundTag tag = charger.saveWithoutMetadata(level.registryAccess());
            check(helper, !tag.getBoolean("Grid") && tag.getInt("Limit") == 100 && tag.hasUUID("Car"), "it keeps all that");
            helper.setBlock(at, Blocks.AIR);
        }));
        helper.runAtTickTime(84, () -> run(helper, done, () -> {
            check(helper, helper.getBlockState(at).isAir() && car.pluggedIn() == null, "taken down, it's gone, and the car's free: " + helper.getBlockState(at) + " " + car.pluggedIn());
            check(helper, eco.getBalance(level.getServer(), owner.getUUID()) < bank[0], "and there's been a bill: " + (bank[0] - eco.getBalance(level.getServer(), owner.getUUID())));
            done.run();
            car.discard();
            helper.succeed();
        }));
    }

    /** What can be plugged in, and how fast it takes it. */
    @GameTest(template = EMPTY)
    public static void portsAndPacksSetTheRate(GameTestHelper helper) {
        CustomCar car = parked(helper, electric("engine_electric", "pack_large"));
        double lead = car.chargesAt();
        car.setBuild(with(car.build(), "port_home"));
        double home = car.chargesAt();
        car.setBuild(with(car.build(), "port_fast"));
        double fast = car.chargesAt();
        check(helper, lead < home && home < fast && home == 30.0, "through nothing, a socket and a fast one: " + lead + " " + home + " " + fast);
        car.setFuel(car.tankCapacity() * 0.95);
        check(helper, car.chargesAt() < fast * 0.6, "and slower once it's nearly full: " + car.chargesAt());
        car.setBuild(hybrid("assist_axle", "hybrid_plugin"));
        check(helper, !car.takesFuel(FuelType.ELECTRIC) && car.chargesAt() == 0.0, "a plug-in's no use with no port");
        car.setBuild(with(car.build(), "port_home"));
        check(helper, car.takesFuel(FuelType.ELECTRIC) && car.takesFuel(FuelType.GASOLINE) && car.chargesAt() > 0.0, "and takes both with one");
        double before = car.fuel();
        car.addFuel(FuelType.ELECTRIC, 10_000.0);
        check(helper, car.fuel() == before && car.electricDrive().reserve() == 10_000.0, "each in its own");
        car.setBuild(with(hybrid("assist_axle", "hybrid_lithium"), "port_home"));
        check(helper, !car.takesFuel(FuelType.ELECTRIC), "one that doesn't plug in, doesn't");
        CarEntity ev = CarGameTests.car(helper, CarType.ELECTRIC_SEDAN);
        check(helper, ev.takesFuel(FuelType.ELECTRIC) && ev.chargesAt() >= 20.0, "the ready-made ones do too");
        check(helper, PowerPack.of(electric("engine_electric", "pack_large")).fill > 0.0, "sealed packs as well");
        ev.discard();
        car.discard();
        helper.succeed();
    }

    /** The roof makes a little by day, out under the sky. */
    @GameTest(template = EMPTY, batch = "solar", skyAccess = true)
    public static void solarRoofsChargeByDay(GameTestHelper helper) {
        net.minecraft.server.level.ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        level.setDayTime(6000);
        level.updateSkyBrightness();
        CustomCar car = parked(helper, with(electric("engine_electric", "pack_small"), "roofext_solar"));
        try {
            car.setFuel(1_000.0);
            car.tickCount = 20;
            car.electricDrive().tick(0.0, false);
            check(helper, car.fuel() > 1_010.0 && car.fuel() < 1_100.0, "a second of sun: " + (car.fuel() - 1_000.0));
            level.setDayTime(18000);
            level.updateSkyBrightness();
            double before = car.fuel();
            car.electricDrive().tick(0.0, false);
            check(helper, car.fuel() == before, "and none of the moon");
        } finally {
            level.setDayTime(time);
            level.updateSkyBrightness();
            car.discard();
        }
        helper.succeed();
    }
}
