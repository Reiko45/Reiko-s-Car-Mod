package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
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
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dyno.DynoRun;
import com.reiko.cars.network.TunePayload;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.tune.Harness;
import com.reiko.cars.tune.LaptopItem;
import com.reiko.cars.tune.Lead;
import com.reiko.cars.tune.Managed;
import com.reiko.cars.tune.Table;
import com.reiko.cars.tune.TuneFile;
import com.reiko.cars.tune.Tuning;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Engine computers: wiring one up, what its maps do for an engine and what they do to it, and the laptop it's all done from. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class TuneGameTests {
    private static final String EMPTY = "empty";

    private TuneGameTests() {
    }

    // ---------------------------------------------------------------- help

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    private static List<CustomPart> computers() {
        return CustomParts.ALL.stream().filter(part -> part.kind() == PartKind.ENGINE_COMPUTER).toList();
    }

    /** A Compact with a strong turbo four, {@code computer} in it wired up, and the factory's maps. */
    private static Build turbo(String computer) {
        Build build = Examples.of(CarType.COMPACT_FRAME).with(PartSlot.ENGINE, Engines.stock(part("block_i4"), Grade.SPORT)).with(PartSlot.BOOST, Fitted.tight(part("turbo_single")));
        return build.with(PartSlot.ENGINE_COMPUTER, wired(part(computer), part("block_i4")));
    }

    /** {@code computer} set up for {@code engine}, every wire where it goes. */
    private static Fitted wired(CustomPart computer, CustomPart engine) {
        return Fitted.tight(computer).withTune(EngineTune.base(EngineTune.NEW, engine).withWires(Harness.diagram(computer, engine)));
    }

    private static Build tuned(Build build, UnaryOperator<EngineTune> change) {
        Fitted computer = build.get(PartSlot.ENGINE_COMPUTER);
        return build.with(PartSlot.ENGINE_COMPUTER, computer.withTune(change.apply(computer.tune())));
    }

    private static Table all(int value) {
        Table table = Table.FACTORY;
        for (int row = 0; row < Table.ROWS; row++) {
            for (int column = 0; column < Table.COLUMNS; column++) {
                table = table.with(column, row, value);
            }
        }
        return table;
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(FrameKind.of(CarType.COMPACT_FRAME), build);
    }

    private static EnginePower engine(Build build) {
        return stats(build).engine;
    }

    private static CustomCar car(GameTestHelper helper, ServerPlayer player, Build build) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.COMPACT_FRAME);
        car.setBuild(build);
        car.setOwner(player);
        car.setFuel(1.0E9);
        car.setCharge(1.0F);
        car.setCondition(CarCondition.NEW);
        giveKey(player, car);
        player.startRiding(car, true);
        return car;
    }

    private static EngineTune tune(CustomCar car) {
        return car.build().get(PartSlot.ENGINE_COMPUTER).tune();
    }

    private static void act(ServerPlayer player, CustomCar car, int action, int index, int value, String name, EngineTune tune) {
        TunePayload payload = new TunePayload(car.getId(), action, index, value, name, tune);
        // (By way of the network, as it'd come.)
        ByteBuf buffer = Unpooled.buffer();
        TunePayload.STREAM_CODEC.encode(buffer, payload);
        Tuning.act(player, car, TunePayload.STREAM_CODEC.decode(buffer));
        buffer.release();
    }

    private static void wire(ServerPlayer player, CustomCar car, Lead lead, int pin) {
        act(player, car, TunePayload.WIRE, lead.ordinal(), pin, "", EngineTune.NEW);
    }

    private static ItemStack laptop() {
        return new ItemStack(ModItems.TUNING_LAPTOP.get());
    }

    // ---------------------------------------------------------------- wiring

    /** Every engine has a diagram of its own for every computer: each lead on one pin, and no two on the same. */
    @GameTest(template = EMPTY)
    public static void everyEngineHasItsDiagram(GameTestHelper helper) {
        int engines = 0;
        HashSet<List<Integer>> all = new HashSet<>();
        for (CustomPart engine : CustomParts.ALL) {
            if (engine.kind() != PartKind.ENGINE || engine.isBike() || Engines.isMotor(engine)) {
                continue;
            }
            engines++;
            for (CustomPart computer : computers()) {
                List<Integer> diagram = Harness.diagram(computer, engine);
                check(helper, new HashSet<>(diagram).size() == Harness.PINS && diagram.stream().allMatch(pin -> pin >= 0 && pin < Harness.PINS), computer.id() + " and " + engine.id() + ": " + diagram);
                check(helper, new HashSet<>(Harness.colors(engine)).size() == Harness.PINS, "ten colors in " + engine.id());
                EngineTune right = EngineTune.base(EngineTune.NEW, engine).withWires(diagram);
                check(helper, Harness.missing(right, computer, engine).isEmpty() && Harness.right(right, computer, engine) == Harness.PINS, engine.id() + " by the diagram");
                check(helper, Harness.missing(EngineTune.NEW, computer, engine).isEmpty() == computer.stat("plugs") > 0.0F, "only one that plugs in goes without");
                all.add(diagram);
            }
            CustomPart block = CustomParts.byId(engine.id().replace("engine_", "block_"));
            check(helper, block == null || Harness.diagram(part("ecu_race"), engine).equals(Harness.diagram(part("ecu_race"), block)), engine.id() + " is wired like its block");
        }
        check(helper, engines > 10 && all.size() > engines, "no two alike, or hardly: " + all.size() + " for " + engines);
        helper.succeed();
    }

    /** Wires go on the pins by hand, one to a pin. Without some of them the engine doesn't run; without the rest it does, but not well. */
    @GameTest(template = EMPTY)
    public static void wiresGoOnTheirPins(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        Runnable done = () -> {
            leave(helper, player);
            leave(helper, other);
        };
        run(helper, done, () -> {
            CustomPart computer = part("ecu_standalone");
            CustomPart block = part("block_i4");
            CustomCar car = car(helper, player, turbo("ecu_standalone").with(PartSlot.ENGINE_COMPUTER, Fitted.tight(computer)));
            check(helper, !car.stats().canRun() && car.stats().problems.stream().anyMatch(problem -> problem.reason() == BuildStats.Reason.NOT_WIRED), "it won't start with nothing wired: " + car.stats().problems);
            List<Integer> diagram = Harness.diagram(computer, block);
            wire(player, car, Lead.POWER, diagram.get(0));
            check(helper, tune(car).wires().get(0) == Harness.LOOSE, "not without a laptop");
            player.setItemInHand(InteractionHand.MAIN_HAND, laptop());
            other.setItemInHand(InteractionHand.MAIN_HAND, laptop());
            other.moveTo(car.position().add(1.5, 0.0, 0.0));
            wire(other, car, Lead.POWER, diagram.get(0));
            check(helper, tune(car).wires().get(0) == Harness.LOOSE, "nor by somebody else");
            wire(player, car, Lead.POWER, diagram.get(0));
            check(helper, tune(car).wires().get(0).equals(diagram.get(0)), "on its pin");
            wire(player, car, Lead.GROUND, diagram.get(0));
            check(helper, tune(car).wires().get(0) == Harness.LOOSE && tune(car).wires().get(1).equals(diagram.get(0)), "another on it puts it off");
            wire(player, car, Lead.GROUND, 77);
            check(helper, tune(car).wires().get(1).equals(diagram.get(0)), "there's no pin 77");
            for (Lead lead : Lead.ALL) {
                check(helper, !car.stats().canRun() || !lead.needed, "it can't run without its " + lead.id());
                check(helper, !earned(player, "which_wire"), "not yet");
                wire(player, car, lead, diagram.get(lead.ordinal()));
            }
            act(player, car, TunePayload.WRITE, 0, 0, "", EngineTune.base(EngineTune.NEW, block));
            check(helper, tune(car).wires().equals(diagram) && car.stats().canRun() && earned(player, "which_wire") && earned(player, "hello_engine"), "all ten, and it runs: " + car.stats().problems);

            // What each of the rest is for.
            Build whole = car.build();
            EnginePower was = engine(whole);
            for (Lead lead : Lead.ALL) {
                Build without = tuned(whole, tune -> tune.withWire(lead, Harness.LOOSE));
                BuildStats stats = stats(without);
                check(helper, stats.canRun() == !lead.needed, lead.id() + " off: " + stats.problems);
                boolean worse = switch (lead) {
                    case CAM -> stats.horsepower < was.horsepower * 0.9;
                    case AIR -> stats.engine.knock > was.knock + 0.1;
                    case OXYGEN, COOLANT -> stats.fuelPerBlock > stats(whole).fuelPerBlock * 1.05;
                    case THROTTLE -> stats.acceleration < stats(whole).acceleration * 0.95;
                    default -> true;
                };
                check(helper, worse, "it's no better off without its " + lead.id());
            }
            car.discard();
        });
        done.run();
        helper.succeed();
    }

    /** A harness made for it does the lot at once, and a different engine wants all of it doing again. */
    @GameTest(template = EMPTY)
    public static void harnessesAndOtherEngines(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomPart computer = part("ecu_race");
            CustomCar car = car(helper, player, turbo("ecu_race").with(PartSlot.ENGINE_COMPUTER, Fitted.tight(computer)));
            ItemStack harness = new ItemStack(ModItems.PLUG_IN_HARNESS.get(), 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, harness);
            harness.use(player.level(), player, InteractionHand.MAIN_HAND);
            check(helper, harness.getCount() == 1 && tune(car).wires().equals(Harness.diagram(computer, part("block_i4"))) && car.stats().canRun(), "plugged in: " + tune(car).wires());
            harness.use(player.level(), player, InteractionHand.MAIN_HAND);
            check(helper, harness.getCount() == 1, "once is enough");
            check(helper, !earned(player, "which_wire"), "that's not wiring it yourself");
            check(helper, !engine(car.build()).managed.knowsEngine, "it's still never heard of this engine");
            double lost = car.stats().horsepower;
            player.setItemInHand(InteractionHand.MAIN_HAND, laptop());
            act(player, car, TunePayload.WRITE, 0, 0, "", EngineTune.base(tune(car), part("block_i4")));
            check(helper, engine(car.build()).managed.knowsEngine && car.stats().horsepower > lost * 1.3, "with a base map it has: " + lost + " to " + car.stats().horsepower);
            // The same sort of engine plugs straight in. Another doesn't, and its maps are no good for it.
            check(helper, stats(car.build().with(PartSlot.ENGINE, Fitted.tight(part("engine_i4")))).canRun(), "another four");
            check(helper, !stats(car.build().with(PartSlot.ENGINE, Fitted.tight(part("engine_v6")))).canRun(), "but not a V6");
            Build swapped = tuned(car.build().with(PartSlot.ENGINE, Fitted.tight(part("engine_v6"))), tune -> tune.withWires(Harness.diagram(computer, part("engine_v6"))));
            check(helper, stats(swapped).canRun() && !engine(swapped).managed.knowsEngine, "wired up, it runs on the wrong maps");
            Build based = tuned(swapped, tune -> EngineTune.base(tune, part("engine_v6")));
            check(helper, engine(based).horsepower > engine(swapped).horsepower * 1.3, "and better on its own");
            // And none for an electric motor.
            check(helper, Assembly.refusal(car.frame(), car.build().without(PartSlot.ENGINE_COMPUTER).with(PartSlot.ENGINE, Fitted.tight(part("engine_electric"))), PartSlot.ENGINE_COMPUTER, computer) != null,
                    "a motor has no use for one");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- the maps

    /** On the factory's maps an engine's as it was; there's power to be found from there, and trouble a bit further on. */
    @GameTest(template = EMPTY)
    public static void mapsFindPower(GameTestHelper helper) {
        for (CustomPart block : CustomParts.ALL) {
            if (!block.isBlock() || Engines.isMotor(block)) {
                continue;
            }
            Build bare = Examples.of(CarType.PICKUP_FRAME).with(PartSlot.ENGINE, Engines.stock(block, Grade.STOCK)).without(PartSlot.ENGINE_COMPUTER);
            Build factory = bare.with(PartSlot.ENGINE_COMPUTER, wired(part("ecu_standalone"), block));
            double was = engine(bare).horsepower;
            check(helper, Math.abs(engine(factory).horsepower / was - 1.0) < 0.02, block.id() + " on the factory's maps: " + engine(factory).horsepower + ", not " + was);
            check(helper, engine(factory).risk() == null, block.id() + " is safe on them: " + engine(factory).risk());
            Build good = bare.with(PartSlot.ENGINE_COMPUTER, Fitted.tight(part("ecu_standalone")).withTune(Managed.dialedIn(part("ecu_standalone"), block, 0, 0, 0, 0)));
            check(helper, engine(good).horsepower > was * 1.05 && engine(good).horsepower < was * 1.15, block.id() + " set up well: " + engine(good).horsepower + " from " + was);
            check(helper, engine(good).risk() == null && engine(good).knock < 1.0, block.id() + " is still safe: " + engine(good).knock);
            Build early = tuned(factory, tune -> tune.withSpark(all(12)));
            check(helper, engine(early).horsepower < engine(good).horsepower, block.id() + " with its spark too early: " + engine(early).horsepower);
            Build rich = tuned(factory, tune -> tune.withFuel(all(10)));
            check(helper, engine(rich).horsepower < was * 0.85 && engine(rich).burn > engine(factory).burn * 1.15, block.id() + " drowned: " + engine(rich).horsepower);
            Build lean = tuned(factory, tune -> {
                Table table = tune.fuel();
                for (int column = 0; column < Table.COLUMNS; column++) {
                    table = table.with(column, Table.CRUISE, -4);
                }
                return tune.withFuel(table);
            });
            check(helper, engine(lean).burn < engine(factory).burn * 0.95 && Math.abs(engine(lean).horsepower - engine(factory).horsepower) < 1.0E-6, block.id() + " lean, rolling along: " + engine(lean).burn);
        }
        helper.succeed();
    }

    /** What each way of overdoing it does: too early, too lean, too much boost, too many revs. */
    @GameTest(template = EMPTY)
    public static void badMapsBreakEngines(GameTestHelper helper) {
        Build factory = turbo("ecu_race");
        check(helper, engine(factory).risk() == null && engine(factory).knock < 1.0 && engine(factory.with(PartSlot.BOOST, Fitted.tight(part("turbo_twin")))).risk() == null, "it's all right as it is: " + engine(factory).knock);
        for (UnaryOperator<EngineTune> each : List.<UnaryOperator<EngineTune>>of(tune -> tune.withSpark(all(20)).withLimits(60, 0, 0), tune -> tune.withFuel(all(-12)), tune -> tune.withLimits(120, 0, 0), tune -> tune.withLimits(0, 20, 0))) {
            Build plain = tuned(turbo("ecu_race").with(PartSlot.ENGINE, Engines.stock(part("block_i4"), Grade.STOCK)).with(PartSlot.BOOST, Fitted.tight(part("turbo_twin"))), each);
            EnginePower.Risk risk = engine(plain).risk();
            check(helper, risk != null && risk.over() > 0.0 && risk.part() != null, "that ought to break it: " + engine(plain).knock + " knocking, " + engine(plain).strain + " strained");
        }
        // Without a sensor to save it, it knocks. With one, the spark's taken back; but only so far.
        Build pushed = tuned(turbo("ecu_standalone"), tune -> tune.withSpark(all(12)));
        Build saved = tuned(turbo("ecu_race"), tune -> tune.withSpark(all(12)));
        check(helper, engine(pushed).knock > 1.0 && engine(saved).knock < engine(pushed).knock, "knocking: " + engine(pushed).knock + ", and saved from it: " + engine(saved).knock);
        check(helper, engine(tuned(turbo("ecu_race"), tune -> tune.withSpark(all(20)))).knock > 1.0, "it can't save everything");
        check(helper, engine(pushed).wear > engine(turbo("ecu_standalone")).wear, "and it wears for it");
        check(helper, engine(tuned(factory, tune -> tune.withLimits(0, 20, 0))).risk().cause() == EnginePower.Cause.REVS, "a fifth past its redline");
        check(helper, engine(tuned(factory, tune -> tune.withFuel(all(-12)))).risk().cause() == EnginePower.Cause.LEAN, "far too lean");
        // Rods and valves for it, and it takes the revs.
        Fitted strong = Engines.with(part("block_i4"), Grade.RACE, part("rods_titanium"), part("valves_titanium"), part("crank_forged"), part("pistons_forged"), part("timing_gears"));
        EnginePower stock = engine(factory);
        EnginePower built = engine(factory.with(PartSlot.ENGINE, strong));
        check(helper, built.safeRevs > stock.safeRevs * 1.1, "better rods and valves turn faster: " + built.safeRevs + " and " + stock.safeRevs);
        // A diesel doesn't knock, however early.
        CustomPart diesel = part("block_diesel_i6");
        Build hauler = Examples.of(CarType.PICKUP_FRAME).with(PartSlot.ENGINE, Engines.stock(diesel, Grade.STOCK)).with(PartSlot.ENGINE_COMPUTER, wired(part("ecu_standalone"), diesel));
        check(helper, engine(tuned(hauler, tune -> tune.withSpark(all(12)))).knock == 0.0, "diesels don't");
        helper.succeed();
    }

    /** An engine tuned past what it takes goes, and its computer has it written down. */
    @GameTest(template = EMPTY)
    public static void computersRememberWhatHappened(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        boolean breaks = CarsConfig.get(CarsConfig.ENGINE_FAILURES);
        Runnable done = () -> {
            CarsConfig.ENGINE_FAILURES.set(breaks);
            leave(helper, player);
        };
        run(helper, done, () -> {
            CarsConfig.ENGINE_FAILURES.set(true);
            CustomCar car = car(helper, player, turbo("ecu_race"));
            check(helper, !car.strainEngine(1.0E6), "it takes the factory's maps for ever");
            car.setBuild(tuned(car.build(), tune -> tune.withSpark(all(20))));
            CarsConfig.ENGINE_FAILURES.set(false);
            check(helper, !car.strainEngine(1.0E6), "where engines never break, they don't");
            CarsConfig.ENGINE_FAILURES.set(true);
            int parts = car.build().get(PartSlot.ENGINE).inside().size();
            check(helper, car.strainEngine(1.0E6), "far too early, and it goes");
            check(helper, car.build().get(PartSlot.ENGINE).inside().size() == parts - 1 && !car.stats().canRun(), "with a part gone: " + car.stats().problems);
            List<EngineTune.Failure> seen = tune(car).failures();
            check(helper, seen.size() == 1 && seen.getFirst().cause().equals("knock") && seen.getFirst().rpm() > 500 && seen.getFirst().knock() > 1.0F && !seen.getFirst().part().isEmpty(), "written down: " + seen);
            check(helper, seen.getFirst().mixture() > 5.0F && seen.getFirst().mixture() < 20.0F && seen.getFirst().degrees() > 0 && seen.getFirst().psi() >= 0.0F, "with what it saw: " + seen);
            // It stays, whatever's written after, and in a computer that's taken out.
            EngineTune kept = CustomPartItem.fitted(CustomPartItem.stack(car.build().get(PartSlot.ENGINE_COMPUTER)), 0).tune();
            check(helper, kept.equals(tune(car)), "it's still in there in your hand");
            player.setItemInHand(InteractionHand.MAIN_HAND, laptop());
            act(player, car, TunePayload.WRITE, 0, 0, "", EngineTune.base(EngineTune.NEW, part("block_i4")));
            check(helper, tune(car).failures().equals(seen) && tune(car).spark().equals(Table.FACTORY), "and after a new map");
            EngineTune many = tune(car);
            for (int i = 0; i < 9; i++) {
                many = many.withFailure(new EngineTune.Failure("revs", "", 8000 + i, 0.0F, 12.0F, 20, 0.5F));
            }
            check(helper, many.failures().size() == 4 && many.failures().getFirst().rpm() == 8008, "the last four: " + many.failures().size());
            // An engine that's over-revved goes too, and that's no fault of the maps.
            car.setBuild(turbo("ecu_race"));
            car.blowEngine();
            check(helper, tune(car).failures().getFirst().cause().equals("revs"), "a missed shift: " + tune(car).failures());
            car.discard();
        });
        done.run();
        helper.succeed();
    }

    /** A computer that listens marks where it knocked, until there's a new map in it. */
    @GameTest(template = EMPTY)
    public static void computersHearKnock(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, laptop());
            CustomCar car = car(helper, player, turbo("ecu_standalone"));
            for (int i = 1; i <= 20; i++) {
                car.hearEngine(i / 20.0);
            }
            check(helper, tune(car).heard() == 0L && !earned(player, "marbles_in_a_can"), "nothing to hear");
            car.setBuild(tuned(car.build(), tune -> tune.withSpark(all(12))));
            for (int i = 1; i <= 20; i++) {
                car.hearEngine(i / 20.0);
            }
            EnginePower engine = car.stats().engine;
            int marked = Long.bitCount(tune(car).heard());
            check(helper, marked > 0 && marked < 10 && earned(player, "marbles_in_a_can"), "some of the cells: " + marked);
            for (int i = 1; i <= 20; i++) {
                double rpm = engine.redline * i / 20.0;
                check(helper, engine.knockAt(rpm) <= 1.0 || i < 2 || tune(car).heardAt(Table.nearest(engine.mapAt(rpm), engine.loadAt(rpm))), "it knocks at " + rpm + ", and that's not marked");
            }
            act(player, car, TunePayload.WRITE, 0, 0, "", tune(car).withSpark(Table.FACTORY));
            check(helper, tune(car).heard() == 0L && !car.stats().engine.managed.tune.heardAt(0), "a new map's a clean one");
            // The cheap one hasn't an ear for it.
            car.setBuild(tuned(turbo("ecu_piggyback"), tune -> tune.withSpark(all(5)).withFuel(all(-5))));
            for (int i = 1; i <= 20; i++) {
                car.hearEngine(i / 20.0);
            }
            check(helper, car.stats().engine.knock > 1.0 && tune(car).heard() == 0L, "it knocks, and its computer never says: " + car.stats().engine.knock);
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- the laptop

    /** What's written is what the computer can do, whatever's asked of it; and the dials on the blower and the dyno are its business now. */
    @GameTest(template = EMPTY)
    public static void computersHaveTheirLimits(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, laptop());
            EngineTune asked = EngineTune.base(EngineTune.NEW, part("block_i4")).withFuel(all(40)).withSpark(all(-40)).withLimits(200, 40, 60);
            for (CustomPart computer : computers()) {
                CustomCar car = car(helper, player, turbo(computer.id()));
                act(player, car, TunePayload.WRITE, 0, 0, "", asked);
                EngineTune got = tune(car);
                int trims = (int) computer.stat("trims");
                check(helper, got.fuel().equals(all(trims)) && got.spark().equals(all(-trims)), computer.id() + " goes " + trims + " steps: " + got.fuel());
                check(helper, got.boost() == (int) computer.stat("boosts") && got.limit() == (int) computer.stat("overs") && got.launch() == (computer.stat("launches") > 0.0F ? 60 : 0),
                        computer.id() + ": boost " + got.boost() + ", limit " + got.limit() + ", launch " + got.launch());
                check(helper, got.wires().equals(turbo(computer.id()).get(PartSlot.ENGINE_COMPUTER).tune().wires()), "its wires stay put");
                car.discard();
            }
            // The boost dial does nothing to one that sets its own, and the timing and mixture ones nothing to any.
            Build build = turbo("ecu_race");
            check(helper, engine(Dial.BOOST.set(build, 3)).horsepower == engine(build).horsepower && engine(tuned(build, tune -> tune.withLimits(30, 0, 0))).horsepower > engine(build).horsepower * 1.05, "its boost");
            check(helper, engine(Dial.BOOST.set(turbo("ecu_piggyback"), 2)).horsepower > engine(turbo("ecu_piggyback")).horsepower, "the cheap one leaves that to the dial");
            check(helper, engine(Dial.TIMING.set(build, 2)).horsepower == engine(build).horsepower, "its spark");
            // A lower limit's a slower car, and a safe one.
            check(helper, engine(tuned(build, tune -> tune.withLimits(0, -30, 0))).redline < engine(build).redline * 0.75, "its revs");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Tunes keep on the laptop, by name, and go in any computer. */
    @GameTest(template = EMPTY)
    public static void laptopsKeepTunes(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, laptop());
            CustomCar car = car(helper, player, turbo("ecu_race"));
            EngineTune good = Managed.dialedIn(part("ecu_race"), part("block_i4"), 20, 5, 50, 1).withHeard(5L).withFailure(new EngineTune.Failure("lean", "", 5000, 9.0F, 14.0F, 20, 0.9F));
            act(player, car, TunePayload.SAVE, 0, 0, " street ", good);
            act(player, car, TunePayload.SAVE, 0, 0, "   ", good);
            List<TuneFile> files = LaptopItem.files(player);
            check(helper, files.size() == 1 && files.getFirst().name().equals("street"), "one, by its name: " + files);
            EngineTune file = files.getFirst().tune();
            check(helper, file.fuel().equals(good.fuel()) && file.spark().equals(good.spark()) && file.boost() == 20 && file.limit() == 5 && file.launch() == 50, "all that was set");
            check(helper, file.heard() == 0L && file.failures().isEmpty() && file.wires().equals(Harness.UNWIRED), "and nothing that wasn't");
            act(player, car, TunePayload.SAVE, 0, 0, "street", EngineTune.NEW);
            check(helper, LaptopItem.files(player).size() == 1 && LaptopItem.files(player).getFirst().tune().equals(EngineTune.NEW), "saved over");
            for (int i = 0; i < 12; i++) {
                act(player, car, TunePayload.SAVE, 0, 0, "tune " + i + " with a name that goes on and on and on", good.withLimits(i, 0, 0));
            }
            files = LaptopItem.files(player);
            check(helper, files.size() == TuneFile.MOST && files.stream().allMatch(each -> each.name().length() <= TuneFile.NAME_LENGTH) && files.getFirst().tune().boost() == 11, "eight, the last one first: " + files.size());
            act(player, car, TunePayload.DELETE, 0, 0, "", EngineTune.NEW);
            act(player, car, TunePayload.DELETE, 50, 0, "", EngineTune.NEW);
            check(helper, LaptopItem.files(player).size() == TuneFile.MOST - 1 && LaptopItem.files(player).getFirst().tune().boost() == 10, "the first one gone");
            // It's all on the laptop, wherever that goes.
            ItemStack kept = ItemStack.parseOptional(player.registryAccess(), (CompoundTag) player.getMainHandItem().save(player.registryAccess()));
            check(helper, ItemStack.isSameItemSameComponents(kept, player.getMainHandItem()), "saved and loaded");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- on the dyno, and at the lights

    /** The dyno shows where it knocks, and what a good map has gained. */
    @GameTest(template = EMPTY)
    public static void theDynoShowsKnock(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, player, turbo("ecu_standalone"));
            DynoRun clean = DynoRun.of(car);
            check(helper, !clean.knocked() && Managed.gained(car) == 0.0, "none, and nothing gained: " + Managed.gained(car));
            car.setBuild(tuned(car.build(), tune -> Managed.dialedIn(part("ecu_standalone"), part("block_i4"), 10, 0, 0, 2)));
            check(helper, Managed.gained(car) > 0.05 && !DynoRun.of(car).knocked(), "gained: " + Managed.gained(car));
            car.setBuild(tuned(turbo("ecu_standalone"), tune -> tune.withSpark(all(12))));
            DynoRun loud = DynoRun.of(car);
            check(helper, loud.knocked(), "it knocks");
            check(helper, DynoRun.load(loud.save()).knocked(), "and it's kept with the run");
            CompoundTag old = loud.save();
            old.remove("Knock");
            check(helper, !DynoRun.load(old).knocked() && DynoRun.load(old).power().length == loud.power().length, "a run from before there was any of this still loads");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Launch control holds the revs with both pedals down, and lets go with the brake. */
    @GameTest(template = EMPTY)
    public static void launchControlHoldsTheRevs(GameTestHelper helper) {
        BuildStats stats = stats(tuned(turbo("ecu_race"), tune -> tune.withLimits(0, 0, 60)).with(PartSlot.TRANSMISSION, Fitted.tight(part("transmission_manual5"))));
        check(helper, stats.box.launch() == 0.6 && stats.gears == 5, "set to 60: " + stats.box.launch());
        Gearbox.Car road = new Gearbox.Car(0.0126, 0.04, 0.9, 1.0, 1.3, 2.1, 0.12, 1.0, revs -> Math.min(1.0, 1.25 * revs));
        Gearbox box = new Gearbox();
        box.fit(stats.box);
        box.use(Gearbox.Mode.STICK, 0.0, 1.3);
        box.shift(true, 0.0, 1.3, 0.5);
        double speed = 0.0;
        double most = 0.0;
        for (int i = 0; i < 80; i++) {
            speed = box.drive(speed, new Gearbox.Feet(true, true, false, false), road, true);
            most = i > 40 ? Math.max(most, box.revs()) : 0.0;
        }
        check(helper, speed < 0.01 && most > 0.5 && most <= 0.66 && !box.isStalled(), "held there: " + most + ", going " + speed);
        for (int i = 0; i < 20; i++) {
            speed = box.drive(speed, new Gearbox.Feet(true, false, false, false), road, true);
        }
        check(helper, speed > 0.05, "and off: " + speed);
        helper.succeed();
    }

    /** A car without a computer's exactly what it was, and has nothing written down. */
    @GameTest(template = EMPTY)
    public static void carsWithoutOneAreAsTheyWere(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                BuildStats stats = new BuildStats(FrameKind.of(type), Examples.of(type));
                check(helper, stats.engine.managed == null && stats.engine.safeRevs == stats.engine.redline && !stats.train.isBuilt() && stats.box.launch() == 0.0 && stats.box.slips() == 0.0, type.id() + " has something new in it");
            }
        }
        helper.succeed();
    }
}
