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
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dyno.DynoRun;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tune.Managed;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.turbo.Balancer;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.Spool;
import com.reiko.cars.turbo.TurboBenching;
import com.reiko.cars.turbo.Turbos;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Turbos built up by hand: how they go together, what the size of everything does, and what happens to whoever asks for too much. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class TurboGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BENCH = new BlockPos(4, 1, 4);

    private TurboGameTests() {
    }

    // ---------------------------------------------------------------- help

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    private static ItemStack item(String id) {
        return new ItemStack(ModItems.customPart(part(id)));
    }

    private static Fitted tight(String id) {
        return Fitted.tight(part(id));
    }

    private static Fitted turbo(String core, String... parts) {
        return Cases.with(part(core), Grade.STOCK, Arrays.stream(parts).map(TurboGameTests::part).toArray(CustomPart[]::new));
    }

    /** One with wheels that size, balanced well, and its wastegate wound up that much. */
    private static Fitted turbo(double exhaust, double intake, int more, String... parts) {
        return Turbos.sized(turbo("turbocore_single", parts), exhaust, intake, Sizes.Balanced.GOOD, more);
    }

    private static boolean about(double is, double wants, double within) {
        return Math.abs(is - wants) <= within;
    }

    private static Build midsize() {
        return Examples.of(CarType.MIDSIZE_FRAME);
    }

    private static Build with(Fitted turbo, String... more) {
        Build build = midsize().with(PartSlot.BOOST, turbo);
        for (String id : more) {
            build = build.with(PartSlot.of(part(id).kind()).getFirst(), tight(id));
        }
        return build;
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), build);
    }

    private static CustomCar car(GameTestHelper helper, ServerPlayer player, Build build) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        car.setBuild(build);
        car.setOwner(player);
        car.setFuel(1.0E9);
        car.setCharge(1.0F);
        car.setCondition(CarCondition.NEW);
        giveKey(player, car);
        player.startRiding(car, true);
        return car;
    }

    private static String refused(FrameKind frame, Build build, PartSlot slot, Fitted fitted) {
        var no = Assembly.refusal(frame, build, slot, fitted);
        return no == null ? "" : no.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents words ? words.getKey() : no.getString();
    }

    // ---------------------------------------------------------------- putting one together

    /** What goes in a core, in what order, and what doesn't fit; then what the car says to it. (That each core builds up and runs is in GearGameTests.) */
    @GameTest(template = EMPTY)
    public static void turboPartsKnowTheirPlace(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            helper.setBlock(BENCH, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(BENCH);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            check(helper, stand.refusal(item("turbo_single")) != null, "there's no getting into one that comes in one piece");
            stand.put(item("turbocore_single"));
            check(helper, !Assembly.fit(player, stand, item("turbinewheel_nickel"), PartSlot.TURBINE_WHEEL), "no wheels with nothing to turn on");
            check(helper, !Assembly.fit(player, stand, item("crank_cast"), PartSlot.CRANKSHAFT), "a crank's an engine's");
            check(helper, Assembly.fit(player, stand, item("turbobearings_ball"), PartSlot.TURBO_BEARINGS), "bearings go in first");
            check(helper, !Assembly.fit(player, stand, item("turbinehousing_tight"), PartSlot.TURBINE_HOUSING), "a housing goes over its wheel");
            ItemStack huge = item("turbinewheel_nickel");
            huge.set(ModDataComponents.SETTING.get(), Sizes.setting(Sizes.WHEEL.nearest(105.0), Sizes.Balanced.GOOD));
            check(helper, !Assembly.fit(player, stand, huge, PartSlot.TURBINE_WHEEL), "105 mm doesn't go in a little core");
            huge.set(ModDataComponents.SETTING.get(), Sizes.setting(Sizes.WHEEL.nearest(60.0), Sizes.Balanced.GOOD));
            check(helper, Assembly.fit(player, stand, huge, PartSlot.TURBINE_WHEEL), "60 does");
            check(helper, about(Sizes.wheel(part("turbocore_single"), stand.engine().inside().get(PartSlot.TURBINE_WHEEL)), 60.0, 0.01), "and it's still 60");
            check(helper, Assembly.fit(player, stand, item("turbinehousing_tight"), PartSlot.TURBINE_HOUSING) && Assembly.fit(player, stand, item("wastegate_race"), PartSlot.WASTEGATE), "then what's round it");
            check(helper, stand.stuck(PartSlot.TURBINE_WHEEL) != null, "and that keeps it there");
            Fitted half = stand.engine();
            stand.take();

            FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
            Build open = midsize().without(PartSlot.HOOD);
            check(helper, refused(frame, open, PartSlot.BOOST, half).equals("custom.reikocars.case_unfinished"), "not in a car till it's done: " + refused(frame, open, PartSlot.BOOST, half));
            check(helper, refused(frame, open, PartSlot.BOOST, tight("turbobearings_ball")).equals("custom.reikocars.goes_in_turbo"), "bearings go in a turbo");
            check(helper, refused(frame, open, PartSlot.CHARGE_PIPES, tight("chargepipe_steel")) .length() > 0, "no pipes with nothing to blow down them");
            check(helper, refused(frame, with(tight("supercharger_roots")).without(PartSlot.HOOD), PartSlot.CHARGE_PIPES, tight("chargepipe_steel")).equals("custom.reikocars.no_pipes"), "nor from one that sits right on the engine");
            check(helper, refused(frame, with(tight("turbo_single")).without(PartSlot.HOOD), PartSlot.CHARGE_PIPES, tight("chargepipe_steel")).isEmpty(), "one in one piece takes them");
            check(helper, refused(frame, with(tight("turbo_single")).without(PartSlot.HOOD), PartSlot.INTERCOOLER, tight("intercooler_front")).length() > 0, "an intercooler wants pipes");
            check(helper, refused(FrameKind.of(CarType.CHOPPER_FRAME), Examples.of(CarType.CHOPPER_FRAME), PartSlot.BOOST, turbo("turbocore_single")).length() > 0, "not on a motorcycle");
            check(helper, refused(FrameKind.of(CarType.KART_FRAME), Examples.of(CarType.KART_FRAME), PartSlot.BOOST, turbo("turbocore_single")).length() > 0, "nor a go-kart");

            // With no pipes it runs, but doesn't blow; with them done up, it does.
            BuildStats bare = stats(with(turbo("turbocore_single")));
            BuildStats piped = stats(with(turbo("turbocore_single"), "chargepipe_steel"));
            check(helper, bare.canRun() && bare.engine.turbo == null && bare.engine.mostPsi() == 0.0, "no pipes, no boost");
            check(helper, piped.canRun() && piped.problems.isEmpty() && piped.engine.turbo != null && piped.engine.mostPsi() > 5.0, "pipes, and there is: " + piped.engine.mostPsi() + ", " + piped.problems);
            check(helper, piped.horsepower > bare.horsepower * 1.15, "it's worth having: " + bare.horsepower + ", then " + piped.horsepower);
            BuildStats loose = stats(with(turbo("turbocore_single")).with(PartSlot.CHARGE_PIPES, tight("chargepipe_steel").withBolts(1)));
            check(helper, loose.engine.mostPsi() == 0.0, "loose hoses hold nothing");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A wheel's cut to a size, for an ingot, and then balanced; pipes and intercoolers are only cut. */
    @GameTest(template = EMPTY)
    public static void theTurboBenchMakesThingsToASize(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(BENCH, ModBlocks.TURBO_BENCH.get().defaultBlockState());
            BlockPos pos = helper.absolutePos(BENCH);
            player.moveTo(pos.getCenter().add(0.0, 0.0, 1.5));
            ItemStack two = item("compwheel_billet");
            two.setCount(2);
            player.setItemInHand(InteractionHand.MAIN_HAND, two);
            int big = Sizes.WHEEL.nearest(60.0);
            TurboBenching.make(player, pos, big);
            check(helper, TurboBenching.setting(player.getMainHandItem()) == 0, "not out of thin air");
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 2));
            TurboBenching.make(player, pos, 99);
            TurboBenching.make(player, helper.absolutePos(BENCH.above()), big);
            check(helper, TurboBenching.setting(player.getMainHandItem()) == 0 && player.getInventory().countItem(Items.IRON_INGOT) == 2, "nor to a size there isn't, nor on a bench that isn't there");
            TurboBenching.make(player, pos, big);
            ItemStack wheel = player.getMainHandItem();
            check(helper, wheel.getCount() == 1 && Sizes.step(TurboBenching.setting(wheel)) == big && Sizes.balanced(TurboBenching.setting(wheel)) == Sizes.Balanced.ROUGH, "one's cut, and wobbles");
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1 && player.getInventory().countItem(wheel.getItem()) == 2, "for an ingot, and the other's put by");
            check(helper, earned(player, "cut_to_fit") && !earned(player, "not_a_wobble"), "it's an achievement");
            TurboBenching.make(player, pos, big);
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1, "it's that size already");

            // Balanced badly, it's no better; then as somebody would who looks where the heavy side is.
            TurboBenching.balance(player, pos, List.of(0));
            long seed = TurboBenching.seed(player, part("compwheel_billet"), big);
            List<Integer> goes = new ArrayList<>();
            for (double[] left = Balancer.start(seed); Balancer.out(left) > Balancer.DEAD && goes.size() < Balancer.MOST; left = Balancer.after(seed, goes)) {
                int angle = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(left[1], left[0]))), 360);
                goes.add(Balancer.out(left) > 0.2 ? angle : angle + Balancer.LIGHT);
                if (goes.size() == 3) {
                    TurboBenching.balance(player, pos, goes);
                    check(helper, Sizes.balanced(TurboBenching.setting(player.getMainHandItem())) == Sizes.Balanced.ROUGH, "half a job's no job");
                }
            }
            TurboBenching.balance(player, pos, goes);
            check(helper, Sizes.balanced(TurboBenching.setting(player.getMainHandItem())) == Sizes.Balanced.DEAD && earned(player, "not_a_wobble"), "it's dead true after " + goes.size() + " goes");
            TurboBenching.balance(player, pos, List.of(0));
            check(helper, Sizes.balanced(TurboBenching.setting(player.getMainHandItem())) == Sizes.Balanced.DEAD, "and stays that way");
            check(helper, Turbos.holds(CustomPartItem.fitted(player.getMainHandItem(), 1)) > Turbos.holds(tight("compwheel_billet")) * 1.1, "so it can turn faster than one out of a box");

            player.setItemInHand(InteractionHand.MAIN_HAND, item("intercooler_front"));
            TurboBenching.make(player, pos, Sizes.CORE.nearest(5.0));
            check(helper, TurboBenching.setting(player.getMainHandItem()) == 0, "an intercooler's copper");
            player.getInventory().add(new ItemStack(Items.COPPER_INGOT));
            TurboBenching.make(player, pos, Sizes.CORE.nearest(5.0));
            check(helper, about(Sizes.core(CustomPartItem.fitted(player.getMainHandItem(), 4)), 5.0, 0.01), "five inches of it");
            player.setItemInHand(InteractionHand.MAIN_HAND, item("chargepipe_steel"));
            TurboBenching.make(player, pos, Sizes.PIPE.nearest(3.0));
            check(helper, about(Sizes.pipe(CustomPartItem.fitted(player.getMainHandItem(), 4)), 3.0, 0.01) && player.getInventory().countItem(Items.IRON_INGOT) == 0, "three-inch pipes");
            ItemStack kept = player.getMainHandItem();
            check(helper, CustomPartItem.fitted(CustomPartItem.stack(CustomPartItem.fitted(kept, 4)), 4).equals(CustomPartItem.fitted(kept, 4)), "they stay that wide, on a car and off");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- what the sizes do

    /** Little wheels are quick and run out of breath; big ones make you wait. Pipes and intercoolers want to be the right size. */
    @GameTest(template = EMPTY)
    public static void biggerWheelsWakeLater(GameTestHelper helper) {
        String[] round = {"chargepipe_steel", "intercooler_front", "blowoff_recirculating"};
        String gate = "wastegate_external";
        BuildStats little = stats(with(turbo(36, 39, 6, gate), round));
        BuildStats middling = stats(with(turbo(51, 57, 6, gate), round));
        BuildStats big = stats(with(turbo(72, 78, 6, gate), round));
        check(helper, little.engine.turbo.lag < middling.engine.turbo.lag * 0.7 && middling.engine.turbo.lag < big.engine.turbo.lag * 0.7,
                "how long they take: " + little.engine.turbo.lag + ", " + middling.engine.turbo.lag + ", " + big.engine.turbo.lag);
        check(helper, little.engine.turbo.from < middling.engine.turbo.from, "when they wake: " + little.engine.turbo.from + ", " + middling.engine.turbo.from);
        double low = little.engine.redline * 0.35;
        check(helper, little.engine.power(low) > middling.engine.power(low), "low down, the little one's ahead: " + little.engine.power(low) + ", " + middling.engine.power(low));
        check(helper, middling.horsepower > little.horsepower, "and at the top, the middling one is: " + middling.horsepower + ", " + little.horsepower);

        BuildStats light = stats(with(turbo(51, 57, 6, gate, "turbobearings_ceramic", "turbinewheel_aluminide"), round));
        check(helper, light.engine.turbo.lag < middling.engine.turbo.lag * 0.75, "light wheels on good bearings are quicker: " + light.engine.turbo.lag);
        BuildStats tight = stats(with(turbo(51, 57, 6, gate, "turbinehousing_tight"), round));
        BuildStats open = stats(with(turbo(51, 57, 6, gate, "turbinehousing_huge"), round));
        check(helper, tight.engine.turbo.from < open.engine.turbo.from && tight.engine.turbo.chokes > open.engine.turbo.chokes, "a tight housing's early, and in the way");

        BuildStats hot = stats(with(turbo(51, 57, 6, gate), "chargepipe_steel"));
        check(helper, middling.horsepower > hot.horsepower * 1.02 && middling.engine.turbo.warm < hot.engine.turbo.warm, "cold air's worth having: " + middling.horsepower + ", " + hot.horsepower);
        Build narrow = with(turbo(51, 57, 6, gate), round).with(PartSlot.CHARGE_PIPES, Turbos.sized(tight("chargepipe_steel"), 1.75));
        Build wide = with(turbo(51, 57, 6, gate), round).with(PartSlot.CHARGE_PIPES, Turbos.sized(tight("chargepipe_steel"), 4.0));
        check(helper, stats(narrow).engine.turbo.most < middling.engine.turbo.most && stats(wide).engine.turbo.lag > middling.engine.turbo.lag, "narrow pipes lose some, and wide ones take filling");
        Build thick = with(turbo(51, 57, 6, gate), round).with(PartSlot.INTERCOOLER, Turbos.sized(tight("intercooler_front"), 5.5));
        check(helper, stats(thick).engine.turbo.warm < middling.engine.turbo.warm && stats(thick).engine.turbo.lag > middling.engine.turbo.lag, "a thick intercooler's colder, and slower to fill");

        // The dial goes up from the wastegate's spring, a psi at a time; a computer goes as far.
        Build dialed = with(turbo(51, 57, 0, gate), round);
        check(helper, Dial.BOOST.isOn(dialed) && Dial.BOOST.least(dialed) == 0 && Dial.BOOST.most(dialed) == 16, "it goes up by 16: " + Dial.BOOST.least(dialed) + " to " + Dial.BOOST.most(dialed));
        check(helper, about(Turbos.asks(Dial.BOOST.set(dialed, 5).get(PartSlot.BOOST), null), 15.0, 0.01), "ten, and five more");
        check(helper, stats(Dial.BOOST.set(dialed, 5)).engine.turbo.most > stats(dialed).engine.turbo.most + 3.0, "and it blows that much harder");
        Fitted computer = tight("ecu_race").withTune(Managed.dialedIn(part("ecu_race"), dialed.part(PartSlot.ENGINE), 20, 0, 0, 2));
        BuildStats managed = stats(dialed.with(PartSlot.ENGINE_COMPUTER, computer));
        check(helper, managed.engine.turbo != null && managed.engine.turbo.turbo.asks() >= 10.0 && !Dial.BOOST.isOn(dialed.with(PartSlot.ENGINE_COMPUTER, computer)), "a computer has the boost to see to");

        // One that comes in one piece is what it always was, till it's given an intercooler.
        BuildStats plain = stats(with(tight("turbo_single")));
        BuildStats piped = stats(with(tight("turbo_single"), "chargepipe_steel"));
        BuildStats cooled = stats(with(tight("turbo_single"), "chargepipe_steel", "intercooler_front"));
        check(helper, plain.engine.turbo == null && about(plain.horsepower, piped.horsepower, 0.01) && cooled.horsepower > plain.horsepower * 1.01, "one in one piece: " + plain.horsepower + ", " + piped.horsepower + ", "
                + cooled.horsepower);
        check(helper, cooled.engine.knock < plain.engine.knock, "and knocks less with cold air");
        Build off = with(tight("turbo_single")).with(PartSlot.CHARGE_PIPES, tight("chargepipe_steel").withBolts(0));
        check(helper, stats(off).engine.mostPsi() == 0.0 && stats(off).horsepower < plain.horsepower * 0.95, "with its hoses off it's only in the way");
        helper.succeed();
    }

    /** It takes a while to come up, and when the driver lets go it depends what valve there is. */
    @GameTest(template = EMPTY)
    public static void boostComesUpAndGoesDown(GameTestHelper helper) {
        double[] kept = new double[4];
        for (String valve : new String[] {"", "blowoff_recirculating", "blowoff_vented", "blowoff_antilag"}) {
            Build build = with(turbo(57, 63, 8, "wastegate_external"), "chargepipe_steel", "intercooler_front");
            build = valve.isEmpty() ? build : build.with(PartSlot.BLOW_OFF, tight(valve));
            var curve = stats(build).engine.turbo;
            double rpm = stats(build).engine.redline * 0.8;
            Spool spool = new Spool();
            int ticks = 0;
            for (; spool.psi() < curve.psiAt(rpm) * 0.9 && ticks < 400; ticks++) {
                spool.tick(curve, rpm, 1.0, true);
            }
            check(helper, ticks > 5 && ticks < 80, "it takes " + ticks + " ticks to come up");
            check(helper, spool.share(curve, rpm, 0.0) > 0.9 && new Spool().share(curve, rpm, 0.0) < 0.85, "and till then there's less to drive with");
            spool.tick(curve, rpm, 0.0, true);
            Spool.Sound heard = switch (valve) {
                case "" -> Spool.Sound.FLUTTERS;
                case "blowoff_recirculating" -> Spool.Sound.RECIRCULATES;
                case "blowoff_vented" -> Spool.Sound.VENTS;
                default -> Spool.Sound.BANGS;
            };
            check(helper, spool.sound() == heard && spool.let() > 5.0, "letting go of the pedal with " + (valve.isEmpty() ? "no valve" : valve) + " " + spool.sound());
            for (int i = 0; i < 12; i++) {
                spool.tick(curve, rpm, 0.0, true);
            }
            check(helper, spool.psi() < 0.5, "the boost's gone: " + spool.psi());
            kept[curve.plumbing.valve().ordinal()] = spool.wheel();
        }
        check(helper, kept[3] > kept[1] && kept[1] > kept[2] && kept[2] > kept[0], "but the wheels are still going: " + Arrays.toString(kept));
        helper.succeed();
    }

    // ---------------------------------------------------------------- too much of it

    /** Hoses come off that are asked to hold too much, and are done up again; unless somebody's turned that off. */
    @GameTest(template = EMPTY, batch = "turbo_failures")
    public static void hosesPopOff(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarsConfig.TURBO_FAILURES.set(true);
            player.setGameMode(GameType.CREATIVE);
            Build hard = with(turbo(51, 57, 16, "wastegate_external", "compwheel_billet"), "chargepipe_rubber", "intercooler_front");
            CustomCar car = car(helper, player, hard);
            check(helper, car.stats().engine.mostPsi() > part("chargepipe_rubber").stat("bursts") * 1.1, "more than rubber holds: " + car.stats().engine.mostPsi());
            CarsConfig.TURBO_FAILURES.set(false);
            check(helper, !car.turbo().strain(1000.0), "nothing goes with that turned off");
            CarsConfig.TURBO_FAILURES.set(true);
            check(helper, !car.turbo().strain(0.0) && car.turbo().strain(1000.0), "a hose comes off");
            check(helper, car.build().get(PartSlot.CHARGE_PIPES).bolts() == 0 && car.stats().engine.mostPsi() == 0.0 && car.stats().canRun(), "there's no boost, but it goes");
            check(helper, earned(player, "popped_off"), "it's an achievement, of a sort");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
            check(helper, Assembly.tighten(player, car, PartSlot.CHARGE_PIPES) && car.build().get(PartSlot.CHARGE_PIPES).isTight(), "and it's done up again");
            check(helper, car.stats().engine.mostPsi() > 15.0 && !car.stats().engine.turbo.isSurging(1.0), "and blows");
            car.setBuild(car.build().with(PartSlot.CHARGE_PIPES, tight("chargepipe_titanium")));
            check(helper, car.stats().engine.turbo.spin < 1.0 && !car.turbo().strain(1000.0), "better pipes hold it: " + car.stats().engine.turbo.spin);
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A little wheel that's spun far too fast comes apart, and goes through the engine if there's nothing in the way. */
    @GameTest(template = EMPTY, batch = "turbo_failures")
    public static void littleWheelsBurst(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarsConfig.TURBO_FAILURES.set(true);
            for (boolean cooled : new boolean[] {true, false}) {
                Build hard = with(Turbos.sized(turbo("turbocore_single", "wastegate_race"), 36, 39, Sizes.Balanced.ROUGH, 25), "chargepipe_titanium");
                CustomCar car = car(helper, player, cooled ? hard.with(PartSlot.INTERCOOLER, tight("intercooler_race")) : hard);
                check(helper, car.stats().engine.turbo.spin > 1.0, "too fast for it: " + car.stats().engine.turbo.spin);
                check(helper, Turbos.gives(car.build().get(PartSlot.BOOST)) == PartSlot.COMPRESSOR_WHEEL, "the little one goes");
                check(helper, car.turbo().strain(1000.0), "and there it goes");
                Fitted turbo = car.build().get(PartSlot.BOOST);
                check(helper, !turbo.inside().has(PartSlot.COMPRESSOR_WHEEL) && turbo.inside().has(PartSlot.TURBINE_WHEEL), "it's gone, and the rest isn't");
                check(helper, car.stats().engine.mostPsi() == 0.0 && car.stats().canRun(), "it still runs, with no boost: " + car.stats().problems);
                check(helper, about(car.condition().engine(), cooled ? 1.0 : 0.7, 0.001), "the engine's at " + car.condition().engine() + (cooled ? " with" : " without") + " an intercooler");
                check(helper, !car.turbo().strain(1000.0), "there's nothing left to go");
                car.discard();
            }
            check(helper, earned(player, "shrapnel"), "it's an achievement, of a sort");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- everywhere else

    /** A dyno draws the boost along with the power, and it's kept with the run. */
    @GameTest(template = EMPTY)
    public static void theDynoShowsTheBoost(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        car.setBuild(with(turbo(51, 57, 6, "wastegate_external"), "chargepipe_steel", "intercooler_front"));
        DynoRun run = DynoRun.of(car);
        check(helper, about(run.mostBoost(), car.stats().engine.turbo.most, 0.4), "the most of it: " + run.mostBoost() + ", " + car.stats().engine.turbo.most);
        check(helper, about(DynoRun.load(run.save()).mostBoost(), run.mostBoost(), 0.06), "and it's still there after");
        car.setBuild(midsize());
        check(helper, DynoRun.of(car).mostBoost() == 0.0F, "an engine that breathes for itself has none");
        helper.succeed();
    }

    /** Everything about a turbo has somewhere to be, on every frame that takes one: whatever size its wheels, its pipes and its intercooler are. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void turbosShowOnEveryFrame(GameTestHelper helper) {
        int took = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.CHARGE_PIPES)) {
                continue;
            }
            for (String core : new String[] {"turbocore_single", "turbocore_twin", "turbocore_heavy"}) {
                Build build = Examples.of(type);
                if (Assembly.refusal(frame, build.without(PartSlot.BOOST).without(PartSlot.HOOD), PartSlot.BOOST, turbo(core)) != null) {
                    continue;
                }
                took++;
                CustomPart holds = part(core);
                build = build.with(PartSlot.BOOST, Turbos.sized(turbo(core), holds.stat("large"), holds.stat("small"), Sizes.Balanced.GOOD, 0)).with(PartSlot.CHARGE_PIPES, Turbos.sized(tight("chargepipe_steel"), 4.0))
                        .with(PartSlot.INTERCOOLER, Turbos.sized(tight("intercooler_water"), 5.5)).with(PartSlot.BLOW_OFF, tight("blowoff_vented"));
                Layout layout = Layout.of(frame, build);
                for (PartSlot slot : List.of(PartSlot.BOOST, PartSlot.CHARGE_PIPES, PartSlot.INTERCOOLER, PartSlot.BLOW_OFF)) {
                    List<Layout.Piece> pieces = layout.pieces(slot, build.part(slot));
                    check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), core + "'s " + slot.id() + " on " + type.id());
                }
                BuildStats stats = new BuildStats(frame, build);
                check(helper, stats.canRun(), type.id() + " runs with a " + core + ": " + stats.problems);
            }
        }
        ReikoCars.LOGGER.info("Turbo cores go on frames in {} ways", took);
        check(helper, took >= 40, "that many: " + took);
        helper.succeed();
    }

    /** The finished ones run, hold together, and stay what they are on a blueprint and as items. */
    @GameTest(template = EMPTY)
    public static void theFinishedTurboCarsHoldTogether(GameTestHelper helper) {
        check(helper, Examples.blown().size() == 4, "four of them");
        for (Examples.Wild each : Examples.blown()) {
            BuildStats stats = new BuildStats(FrameKind.of(each.type()), each.build());
            var turbo = stats.engine.turbo;
            check(helper, stats.canRun() && stats.problems.isEmpty() && turbo != null, each.id() + ": " + stats.problems);
            ReikoCars.LOGGER.info("{}: {} hp of {} without, {} psi from {} rpm of {}, {} s, spin {}, surge {} to {}, used {}, chokes {}, knock {}", each.id(), Math.round(stats.horsepower),
                    Math.round(new BuildStats(FrameKind.of(each.type()), each.build().without(PartSlot.CHARGE_PIPES)).horsepower), turbo.most, turbo.from, stats.engine.redline, turbo.lag, turbo.spin, turbo.surgesFrom,
                    turbo.surgesTo, turbo.used, turbo.chokes, stats.engine.knock);
            check(helper, stats.engine.risk() == null && stats.engine.knock < 1.0, each.id() + " is in no danger: " + stats.engine.risk() + ", " + stats.engine.knock);
            check(helper, turbo.spin < 1.0 && turbo.most < stats.engine.plumbing.bursts(), each.id() + " holds together: " + turbo.spin + ", " + turbo.most);
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 3 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s code, of " + plan.code().length() + " letters");
            check(helper, plan.build().get(PartSlot.BOOST).inside().equals(each.build().get(PartSlot.BOOST).inside()), each.id() + "'s plan has its wheels as they are");
            for (PartSlot slot : new PartSlot[] {PartSlot.BOOST, PartSlot.CHARGE_PIPES, PartSlot.INTERCOOLER}) {
                Fitted fitted = each.build().get(slot);
                check(helper, CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts()).equals(fitted), each.id() + "'s " + slot.id() + " comes off as it was");
            }
        }
        double quick = new BuildStats(FrameKind.of(CarType.COMPACT_FRAME), Examples.blown("early_bird").build()).engine.turbo.lag;
        double slow = new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), Examples.blown("good_things_come").build()).engine.turbo.lag;
        check(helper, quick < 0.6 && slow > 2.0 * quick, "one's early, and one's worth the wait: " + quick + ", " + slow);
        helper.succeed();
    }

    /** Big or small, a turbo and its pipes fit under a flat hood. (It only has to be as good as made no difference: a tenth of a pixel or two.) */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void pipesFitUnderTheHood(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || type.isHeavyFrame() || !frame.has(PartSlot.CHARGE_PIPES) || !frame.has(PartSlot.HOOD) || !frame.takes(PartSlot.BOOST, part("turbocore_single")) || frame.places("engine").getFirst().turned()) {
                continue;
            }
            for (String engine : new String[] {"engine_i4", "engine_v8"}) {
                for (String core : new String[] {"turbocore_twin", "turbocore_single", "turbocore_heavy"}) {
                    boolean heavy = core.equals("turbocore_heavy");
                    double wheels = heavy ? 90 : core.equals("turbocore_twin") ? 48 : 60;
                    Build build = Examples.of(type).with(PartSlot.ENGINE, tight(engine)).with(PartSlot.HOOD, tight("hood_flat")).with(PartSlot.BOOST, Turbos.sized(turbo(core), wheels - 6, wheels, Sizes.Balanced.GOOD, 0))
                            .with(PartSlot.CHARGE_PIPES, Turbos.sized(tight("chargepipe_steel"), heavy ? 3.5 : 2.5)).with(PartSlot.INTERCOOLER, tight("intercooler_front")).with(PartSlot.BLOW_OFF, tight("blowoff_vented"));
                    Layout layout = Layout.of(frame, build);
                    for (PartSlot slot : List.of(PartSlot.BOOST, PartSlot.CHARGE_PIPES, PartSlot.BLOW_OFF)) {
                        float out = pokes(layout.pieces(PartSlot.HOOD, build.part(PartSlot.HOOD)), layout.pieces(slot, build.part(slot)));
                        check(helper, out < 0.25F, core + "'s " + slot.id() + " on an " + engine + " in a " + type.id() + " sticks out by " + out);
                    }
                }
            }
        }
        helper.succeed();
    }

    /** How far {@code pieces} stick up through the {@code hood} at the worst, in pixels. */
    private static float pokes(List<Layout.Piece> hood, List<Layout.Piece> pieces) {
        float most = -1.0F;
        for (Layout.Piece lid : hood) {
            float[][] panel = corners(lid);
            for (Layout.Piece piece : pieces) {
                for (float[] at : corners(piece)) {
                    float top = Float.NEGATIVE_INFINITY;
                    for (int i = 0; i < panel.length; i += 4) {
                        top = Math.max(top, Math.max(over(at, panel[i], panel[i + 1], panel[i + 2]), over(at, panel[i], panel[i + 2], panel[i + 3])));
                    }
                    most = top == Float.NEGATIVE_INFINITY ? most : Math.max(most, at[1] - top);
                }
            }
        }
        return most;
    }

    private static float[][] corners(Layout.Piece piece) {
        float[][] out = new float[piece.mesh.faces * 4][];
        for (int i = 0; i < out.length; i++) {
            out[i] = piece.raw(piece.mesh.corners[i * 3], piece.mesh.corners[i * 3 + 1], piece.mesh.corners[i * 3 + 2]);
        }
        return out;
    }

    /** How high the triangle {@code a}, {@code b}, {@code c} is right over or under {@code at}; minus infinity if it isn't. */
    private static float over(float[] at, float[] a, float[] b, float[] c) {
        float size = (b[2] - c[2]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[2] - c[2]);
        float u = ((b[2] - c[2]) * (at[0] - c[0]) + (c[0] - b[0]) * (at[2] - c[2])) / size;
        float v = ((c[2] - a[2]) * (at[0] - c[0]) + (a[0] - c[0]) * (at[2] - c[2])) / size;
        return Math.abs(size) > 1.0E-4F && u >= 0.0F && v >= 0.0F && u + v <= 1.0F ? u * a[1] + v * b[1] + (1.0F - u - v) * c[1] : Float.NEGATIVE_INFINITY;
    }
}
