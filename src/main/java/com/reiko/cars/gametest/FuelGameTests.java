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
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dyno.DynoRun;
import com.reiko.cars.fuel.FuelBenching;
import com.reiko.cars.fuel.FuelCurve;
import com.reiko.cars.fuel.FuelSizes;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.fuel.FuelText;
import com.reiko.cars.fuel.Jets;
import com.reiko.cars.fuel.Jetting;
import com.reiko.cars.fuel.Matcher;
import com.reiko.cars.fuel.Plug;
import com.reiko.cars.fuel.Supply;
import com.reiko.cars.fuel.TankShape;
import com.reiko.cars.fuel.Welder;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.Turbos;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Fuel systems built up by hand: how they go together, what the size of everything does, and what happens when an engine gets too little to drink, or too much. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class FuelGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BENCH = new BlockPos(4, 1, 4);

    private FuelGameTests() {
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

    private static Fitted built(String body, String... parts) {
        return Cases.with(part(body), Grade.STOCK, Arrays.stream(parts).map(FuelGameTests::part).toArray(CustomPart[]::new));
    }

    private static boolean about(double is, double wants, double within) {
        return Math.abs(is - wants) <= within;
    }

    /** A midsize with that engine, a good pump, and these on it. */
    private static Build with(String engine, Fitted... more) {
        Build build = Examples.of(CarType.MIDSIZE_FRAME).with(PartSlot.ENGINE, tight(engine)).with(PartSlot.FUEL_PUMP, tight("pump_high_flow"));
        for (Fitted each : more) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        return build;
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), build);
    }

    /** Whether what a car says about itself has that in it. */
    private static boolean says(BuildStats stats, String what) {
        return stats.lines().stream().anyMatch(line -> line.getContents() instanceof TranslatableContents words && words.getKey().equals("custom.reikocars.fuel." + what));
    }

    private static FuelCurve curve(Build build) {
        return stats(build).engine.fuel;
    }

    /** A carburetor with throats that wide, jetted for {@code engine}. */
    private static Fitted jetted(String body, double bore, String engine, String... parts) {
        return FuelSystems.jetted(built(body, parts), bore, part(engine), 0.0);
    }

    private static Fitted injecting(String body, double cc, String... parts) {
        return FuelSystems.sized(built(body, parts), PartSlot.INJECTORS, cc);
    }

    private static Fitted lines(String id, double inches) {
        return FuelSizes.sized(tight(id), inches);
    }

    private static CustomCar car(GameTestHelper helper, ServerPlayer player, Build build) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        car.setBuild(build);
        car.setOwner(player);
        car.setFuel(1.0E9);
        car.setCharge(1.0F);
        car.setCondition(CarCondition.NEW);
        giveKey(player, car);
        return car;
    }

    private static String refused(CarType type, Build build, PartSlot slot, Fitted fitted) {
        var no = Assembly.refusal(FrameKind.of(type), build, slot, fitted);
        return no == null ? "" : no.getContents() instanceof TranslatableContents words ? words.getKey() : no.getString();
    }

    // ---------------------------------------------------------------- putting them together

    /** What goes in a body, in what order, and what doesn't fit; then what a car says to it. (That each of them builds up and runs is in GearGameTests.) */
    @GameTest(template = EMPTY)
    public static void fuelPartsKnowTheirPlace(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            helper.setBlock(BENCH, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(BENCH);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            check(helper, stand.refusal(item("intake_carburetors")) != null, "there's no getting into one that comes in one piece");
            stand.put(item("carb_double"));
            check(helper, !Assembly.fit(player, stand, item("jets_brass"), PartSlot.JETS), "no jets with no throats to put them in");
            check(helper, !Assembly.fit(player, stand, item("injector_disc"), PartSlot.INJECTORS), "injectors aren't a carburetor's");
            ItemStack huge = item("throats_cast");
            huge.set(ModDataComponents.SETTING.get(), FuelSizes.BORE.nearest(54.0));
            check(helper, !Assembly.fit(player, stand, huge, PartSlot.THROATS), "54 mm doesn't go in a two-barrel");
            huge.set(ModDataComponents.SETTING.get(), FuelSizes.BORE.nearest(38.0));
            check(helper, Assembly.fit(player, stand, huge, PartSlot.THROATS) && about(FuelSystems.bore(stand.engine()), 38.0, 0.01), "38 does, and it's still 38");
            check(helper, Assembly.fit(player, stand, item("jets_brass"), PartSlot.JETS) && Assembly.fit(player, stand, item("floatbowl_brass"), PartSlot.FLOAT_BOWL), "then what feeds them");
            Fitted half = stand.engine();
            check(helper, Assembly.fit(player, stand, item("squirter_diaphragm"), PartSlot.SQUIRTER) && Assembly.fit(player, stand, item("airhorn_short"), PartSlot.AIR_HORNS), "and the rest");
            check(helper, stand.stuck(PartSlot.THROATS) != null, "there's no getting at the throats after that");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
            for (PartSlot slot : FuelSystems.slots(part("carb_double"))) {
                for (int bolt = 0; bolt < 9 && !stand.engine().inside().get(slot).isTight(); bolt++) {
                    Assembly.tighten(player, stand, slot);
                }
            }
            check(helper, FuelSystems.isWhole(stand.engine()) && earned(player, "mixing_drinks"), "and there it is");
            stand.take();

            stand.put(item("injection_direct"));
            check(helper, Assembly.fit(player, stand, item("throttle_cable"), PartSlot.THROTTLE), "a throttle");
            check(helper, !Assembly.fit(player, stand, item("injector_disc"), PartSlot.INJECTORS) && Assembly.fit(player, stand, item("injector_pressure"), PartSlot.INJECTORS), "that sort only takes high-pressure ones");
            stand.take();
            stand.put(item("pumpbody_mechanical"));
            check(helper, !Assembly.fit(player, stand, item("pumpmotor_brushed"), PartSlot.PUMP_MOTOR) && Assembly.fit(player, stand, item("pumpmotor_lever"), PartSlot.PUMP_MOTOR), "a camshaft works that one, not a motor");
            stand.take();

            CarType mid = CarType.MIDSIZE_FRAME;
            Build open = with("engine_i4").without(PartSlot.HOOD).without(PartSlot.INTAKE);
            check(helper, refused(mid, open, PartSlot.INTAKE, half).equals("custom.reikocars.case_unfinished"), "not in a car till it's done: " + refused(mid, open, PartSlot.INTAKE, half));
            check(helper, refused(mid, open, PartSlot.INTAKE, tight("throats_cast")).equals("custom.reikocars.goes_in_fuel.carburetor"), "throats go in a carburetor: " + refused(mid, open, PartSlot.INTAKE, tight("throats_cast")));
            check(helper, refused(mid, open, PartSlot.FUEL_PUMP, tight("pumprotor_vane")).equals("custom.reikocars.goes_in_fuel.pump"), "and a rotor in a pump");
            check(helper, refused(mid, open, PartSlot.INTAKE, built("carb_four")).isEmpty(), "a whole one goes on: " + refused(mid, open, PartSlot.INTAKE, built("carb_four")));
            check(helper, refused(mid, open, PartSlot.INTAKE, built("injection_diesel")).equals("custom.reikocars.diesels_only"), "a common rail's for diesels");
            Build diesel = open.with(PartSlot.ENGINE, tight("engine_diesel_i4"));
            check(helper, refused(mid, diesel, PartSlot.INTAKE, built("carb_four")).equals("custom.reikocars.not_on_diesels") && refused(mid, diesel, PartSlot.INTAKE, built("injection_diesel")).isEmpty(), "and carburetors aren't");
            for (CarType other : new CarType[] {CarType.CHOPPER_FRAME, CarType.KART_FRAME}) {
                check(helper, !refused(other, Examples.of(other).without(PartSlot.INTAKE), PartSlot.INTAKE, built("carb_single")).isEmpty() && !FrameKind.of(other).has(PartSlot.FUEL_LINES), "not on a " + other.id());
            }
            // Tall ones want a hood with room for them.
            Build shut = with("engine_v8", tight("hood_flat")).without(PartSlot.INTAKE);
            check(helper, !refused(mid, shut, PartSlot.INTAKE, built("carb_four", "airhorn_scoop")).isEmpty(), "a shotgun scoop under a flat hood");
            check(helper, refused(mid, shut.with(PartSlot.HOOD, tight("hood_cutout")), PartSlot.INTAKE, built("carb_four", "airhorn_scoop")).isEmpty(), "but through a hole in it, it's fine");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Throats are bored for an ingot; injectors are cut and then matched, and tanks are cut and then welded up. */
    @GameTest(template = EMPTY)
    public static void theFuelBenchMakesThingsToASize(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(BENCH, ModBlocks.FUEL_BENCH.get().defaultBlockState());
            BlockPos pos = helper.absolutePos(BENCH);
            player.moveTo(pos.getCenter().add(0.0, 0.0, 1.5));
            ItemStack two = item("throats_knife");
            two.setCount(2);
            player.setItemInHand(InteractionHand.MAIN_HAND, two);
            int big = FuelSizes.BORE.nearest(44.0);
            FuelBenching.make(player, pos, big);
            check(helper, FuelBenching.setting(player.getMainHandItem()) == 0, "not out of thin air");
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 2));
            FuelBenching.make(player, pos, 999);
            FuelBenching.make(player, helper.absolutePos(BENCH.above()), big);
            check(helper, FuelBenching.setting(player.getMainHandItem()) == 0 && player.getInventory().countItem(Items.IRON_INGOT) == 2, "nor to a size there isn't, nor on a bench that isn't there");
            FuelBenching.make(player, pos, big);
            ItemStack throats = player.getMainHandItem();
            check(helper, throats.getCount() == 1 && about(FuelSizes.big(null, CustomPartItem.fitted(throats, 1)), 44.0, 0.01), "one's bored to 44");
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1 && player.getInventory().countItem(throats.getItem()) == 2 && earned(player, "made_to_measure"), "for an ingot, and the other's put by");
            FuelBenching.make(player, pos, big);
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1, "it's that size already");

            // A regulator's only a screw to turn.
            player.setItemInHand(InteractionHand.MAIN_HAND, item("regulator_adjustable"));
            FuelBenching.make(player, pos, FuelSizes.PRESSURE.nearest(4.5));
            check(helper, about(FuelSizes.big(null, CustomPartItem.fitted(player.getMainHandItem(), 1)), 4.5, 0.01) && player.getInventory().countItem(Items.IRON_INGOT) == 1, "four and a half bar, for nothing");

            // Injectors, as somebody would who turns the one that's furthest out and runs them again.
            player.setItemInHand(InteractionHand.MAIN_HAND, item("injector_multihole"));
            player.getInventory().add(new ItemStack(Items.COPPER_INGOT));
            int cc = FuelSizes.INJECTOR.nearest(550.0);
            FuelBenching.make(player, pos, cc);
            check(helper, FuelSizes.matched(CustomPartItem.fitted(player.getMainHandItem(), 1)) == FuelSizes.Matched.ROUGH && player.getInventory().countItem(Items.COPPER_INGOT) == 0, "they're all over the place");
            long seed = FuelBenching.seed(player, part("injector_multihole"), cc);
            List<Integer> turns = new ArrayList<>();
            FuelBenching.match(player, pos, List.of(Matcher.turn(0, true)));
            check(helper, FuelSizes.matched(CustomPartItem.fitted(player.getMainHandItem(), 1)) == FuelSizes.Matched.ROUGH, "a turn on one is no use");
            for (double[] tubes = Matcher.after(seed, turns); Matcher.apart(tubes) > Matcher.DEAD && turns.size() < Matcher.MOST; tubes = Matcher.after(seed, turns)) {
                int out = 0;
                for (int i = 1; i < tubes.length; i++) {
                    out = Math.abs(tubes[i] - 100.0) > Math.abs(tubes[out] - 100.0) ? i : out;
                }
                turns.add(Matcher.turn(out, tubes[out] < 100.0));
            }
            FuelBenching.match(player, pos, turns);
            check(helper, FuelSizes.matched(CustomPartItem.fitted(player.getMainHandItem(), 1)) == FuelSizes.Matched.DEAD && earned(player, "fair_shares"), "they're dead even after " + turns.size() + " turns");
            check(helper, about(FuelSizes.big(null, CustomPartItem.fitted(player.getMainHandItem(), 1)), 550.0, 0.01), "and still 550s");
            FuelBenching.match(player, pos, List.of(Matcher.turn(0, true)));
            check(helper, FuelSizes.matched(CustomPartItem.fitted(player.getMainHandItem(), 1)) == FuelSizes.Matched.DEAD, "and stay that way");

            // A tank, with a hole missed; then all of them.
            CustomPart tank = part("fueltank_steel");
            TankShape shape = new TankShape(9, 4, 5, 2, TankShape.Weld.FACTORY);
            player.setItemInHand(InteractionHand.MAIN_HAND, item("fueltank_steel"));
            int sheets = FuelBenching.costs(tank, shape.setting());
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, sheets - 2));
            FuelBenching.make(player, pos, shape.setting());
            check(helper, FuelBenching.setting(player.getMainHandItem()) == 0, "it's one short of " + sheets);
            player.getInventory().add(new ItemStack(Items.IRON_INGOT));
            FuelBenching.make(player, pos, shape.setting());
            int cut = FuelBenching.setting(player.getMainHandItem());
            check(helper, TankShape.of(tank, cut).equals(shape.welded(TankShape.Weld.LEAKS)) && player.getInventory().countItem(Items.IRON_INGOT) == 0, "it's cut, and it leaks: " + TankShape.of(tank, cut));
            List<Welder.Hole> holes = FuelBenching.holes(player, tank, cut);
            check(helper, holes.size() >= 3 && holes.equals(FuelBenching.holes(player, tank, shape.setting())), "in " + holes.size() + " places, and always the same");
            List<Integer> dabs = new ArrayList<>(holes.stream().skip(1).map(hole -> Welder.dab(hole.across(), hole.down())).toList());
            FuelBenching.weld(player, pos, dabs);
            check(helper, TankShape.of(tank, FuelBenching.setting(player.getMainHandItem())).welded() == TankShape.Weld.LEAKS && !earned(player, "not_a_drop"), "there's one still bubbling");
            dabs.add(Welder.dab(holes.getFirst().across(), holes.getFirst().down()));
            FuelBenching.weld(player, pos, dabs);
            check(helper, TankShape.of(tank, FuelBenching.setting(player.getMainHandItem())).equals(shape.welded(TankShape.Weld.FINE)) && earned(player, "not_a_drop"), "and now there isn't");
            ItemStack kept = player.getMainHandItem();
            check(helper, CustomPartItem.fitted(CustomPartItem.stack(CustomPartItem.fitted(kept, 4)), 4).equals(CustomPartItem.fitted(kept, 4)), "it stays like that, on a car and off");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- what the sizes do

    /** Little throats are for low down and run out of breath; big ones the other way about. Horns help at one end or the other. */
    @GameTest(template = EMPTY)
    public static void biggerThroatsBreatheHigher(GameTestHelper helper) {
        String engine = "engine_v8";
        BuildStats little = stats(with(engine, jetted("carb_four", 30, engine)));
        BuildStats middling = stats(with(engine, jetted("carb_four", 42, engine)));
        BuildStats big = stats(with(engine, jetted("carb_four", 50, engine)));
        check(helper, little.canRun() && little.problems.isEmpty(), "it runs: " + little.problems);
        check(helper, middling.horsepower > little.horsepower * 1.15 && little.engine.fuel.chokesFrom > 0.0, "a little one chokes: " + little.horsepower + ", " + middling.horsepower + ", from " + little.engine.fuel.chokesFrom);
        double low = middling.engine.redline * 0.25;
        check(helper, little.engine.torque(low) > big.engine.torque(low) * 1.03, "but it's better low down: " + little.engine.torque(low) + ", " + big.engine.torque(low));
        check(helper, little.engine.fuel.air < middling.engine.fuel.air && big.engine.fuel.lazyBelow > middling.engine.fuel.lazyBelow, "a big one's lazy to " + big.engine.fuel.lazyBelow);
        check(helper, big.engine.fuel.stumbles > little.engine.fuel.stumbles, "and stumbles: " + big.engine.fuel.stumbles);
        BuildStats squirted = stats(with(engine, jetted("carb_four", 50, engine, "squirter_double")));
        check(helper, squirted.engine.fuel.stumbles < big.engine.fuel.stumbles * 0.5, "unless there's a double squirter: " + squirted.engine.fuel.stumbles);

        BuildStats shortHorns = stats(with(engine, jetted("carb_four", 42, engine, "airhorn_short")));
        BuildStats longHorns = stats(with(engine, jetted("carb_four", 42, engine, "airhorn_long")));
        check(helper, shortHorns.horsepower > longHorns.horsepower && shortHorns.engine.torque(low) < longHorns.engine.torque(low), "short horns for the top, long ones for the bottom");
        check(helper, FuelSystems.height(built("carb_four", "airhorn_long")) > FuelSystems.height(built("carb_four", "airhorn_short")), "and long ones are long");

        // Against what comes in a box: a good one's worth the bother.
        BuildStats plain = stats(with(engine, tight("intake_carburetors")));
        BuildStats each = stats(with(engine, jetted("carb_each", 48, engine, "airhorn_short", "throats_knife", "floatbowl_race")));
        check(helper, plain.engine.fuel == null && each.horsepower > plain.horsepower * 1.05, "one for every cylinder: " + plain.horsepower + ", " + each.horsepower);
        check(helper, !Dial.MIXTURE.isManaged(with(engine, built("carb_each"), tight("ecu_race"))) && Dial.MIXTURE.isManaged(with(engine, built("injection_port"), tight("ecu_race"))), "and no computer has any say in what they mix");
        helper.succeed();
    }

    /** Jets that are too small run it lean, and hot; ones that are too big, black and thirsty. There's a set that's right, and a kit to find it with. */
    @GameTest(template = EMPTY)
    public static void jetsMakeItLeanOrRich(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            String engine = "engine_v8";
            Build right = with(engine, jetted("carb_four", 42, engine));
            Jets best = Jetting.in(right);
            Build lean = Jetting.with(right, best.turned(1, -5));
            Build rich = Jetting.with(right, best.turned(1, 6));
            for (Plug plug : Jetting.plugs(stats(right).engine)) {
                check(helper, plug == Plug.TAN, "the best there are make them tan: " + Arrays.toString(Jetting.plugs(stats(right).engine)));
            }
            check(helper, Jetting.plugs(stats(lean).engine)[1].ordinal() < Plug.TAN.ordinal() && Jetting.plugs(stats(rich).engine)[1].ordinal() > Plug.TAN.ordinal(), "white, then black: " + Arrays.toString(Jetting.plugs(stats(lean).engine))
                    + ", " + Arrays.toString(Jetting.plugs(stats(rich).engine)));
            check(helper, stats(lean).engine.knock > stats(right).engine.knock + 0.1 && stats(lean).engine.heat > stats(right).engine.heat, "lean knocks, and runs hot: " + stats(lean).engine.knock + ", " + stats(right).engine.knock);
            check(helper, stats(rich).engine.burn > stats(right).engine.burn * 1.04, "rich drinks: " + stats(rich).engine.burn + ", " + stats(right).engine.burn);
            check(helper, stats(rich).horsepower < stats(right).horsepower && stats(lean).horsepower < stats(right).horsepower, "and neither's as strong");
            boolean same = true;
            for (String other : new String[] {"engine_i4", "engine_v6", "engine_big_v8", "engine_flat4"}) {
                same &= Jets.best(part(other), 42.0, 0.0).equals(best);
            }
            check(helper, !same, "every engine wants something else");
            check(helper, Jets.best(part(engine), 42.0, 0.8).main() > best.main(), "and more with boost");
            for (Jets jets : new Jets[] {best, best.turned(0, 99), best.turned(1, 99), best.turned(2, 99), best.turned(0, -99), best.turned(1, -99), best.turned(2, -99)}) {
                check(helper, Jets.of(jets.setting(), 42.0).equals(jets), jets.text() + " stays that");
            }

            // With the kit, on a car: not till the hood's up.
            CustomCar car = car(helper, player, lean);
            player.moveTo(car.position().add(0.0, 0.0, -2.6));
            check(helper, Jetting.mayNot(player, car) != null && Jetting.isUnderHood(car), "not through the hood");
            car.openings().hood(true);
            check(helper, Jetting.mayNot(player, car) == null, "with it up, there they are");
            Jetting.fit(player, car, best.setting());
            check(helper, Jetting.in(car.build()).equals(best.turned(1, -5)), "but not with bare hands");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.JET_KIT.get()));
            Jetting.fit(player, car, best.turned(1, 6).setting());
            check(helper, Jetting.in(car.build()).equals(best.turned(1, 6)) && !earned(player, "just_right"), "too far the other way");
            Jetting.fit(player, car, best.setting());
            check(helper, Jetting.in(car.build()).equals(best) && earned(player, "just_right"), "three tan plugs");
            car.setBuild(with(engine, built("injection_port")));
            check(helper, Jetting.mayNot(player, car) != null, "there are none in an injection");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Whatever runs out first says so: injectors, a rail, a pump, a line, or the pressure there is. */
    @GameTest(template = EMPTY)
    public static void whatRunsOutSaysSo(GameTestHelper helper) {
        String engine = "engine_big_v8";
        Fitted pump = FuelSystems.sized(built("pumpbody_twin", "pumprotor_gerotor", "pumpmotor_brushless"), PartSlot.PUMP_ROTOR, 40.0);
        Fitted wide = lines("fuelline_steel", 0.75);
        FuelCurve enough = curve(with(engine, injecting("injection_port", 550, "fuelrail_billet"), pump, wide));
        check(helper, enough.limit == null && !enough.isStarved() && enough.enough == 1.0, "that's plenty: " + enough.limit + ", " + enough.enough);
        FuelCurve small = curve(with(engine, injecting("injection_port", 190, "fuelrail_billet"), pump, wide));
        check(helper, small.limit == FuelCurve.Limit.INJECTORS && small.enough < 0.9 && small.shortFrom > 0.0, "little injectors: " + small.limit + ", " + small.enough + " from " + small.shortFrom);
        BuildStats dry = stats(with(engine, injecting("injection_port", 190, "fuelrail_billet"), pump, wide));
        BuildStats fed = stats(with(engine, injecting("injection_port", 550, "fuelrail_billet"), pump, wide));
        check(helper, dry.engine.knock > fed.engine.knock && dry.horsepower < fed.horsepower && says(dry, "short.injectors") && !says(fed, "short.injectors"), "so it runs lean up there, and says so: " + dry.horsepower + ", " + fed.horsepower + ", " + dry.engine.knock + ", " + fed.engine.knock);
        check(helper, curve(with(engine, injecting("injection_port", 550, "fuelrail_billet"), FuelSystems.sized(built("pumpbody_inline"), PartSlot.PUMP_ROTOR, 20.0), wide)).limit == FuelCurve.Limit.PUMP, "a little pump");
        check(helper, curve(with(engine, injecting("injection_port", 550, "fuelrail_billet"), pump, lines("fuelline_steel", 0.25))).limit == FuelCurve.Limit.LINES, "a thin line");
        check(helper, curve(with(engine, injecting("injection_port", 550, "fuelrail_billet"), FuelSystems.sized(built("pumpbody_mechanical", "pumprotor_turbine"), PartSlot.PUMP_ROTOR, 40.0), wide)).limit == FuelCurve.Limit.PRESSURE, "a pump that hasn't the push");
        check(helper, FuelSystems.pumps(with(engine, pump), 3.0) > FuelSystems.pumps(with(engine, pump), 7.0), "and any pump moves less against more pressure");

        // Too big is no good either, at the bottom.
        FuelCurve huge = curve(with(engine, injecting("injection_port", 2000, "fuelrail_billet"), pump, wide));
        FuelCurve hugeFog = curve(with(engine, injecting("injection_port", 2000, "fuelrail_billet", "injector_multihole"), pump, wide));
        check(helper, huge.lope > enough.lope + 0.05 && huge.burns > enough.burns && hugeFog.lope < huge.lope, "huge ones can't idle, though some can better than others: " + enough.lope + ", " + huge.lope + ", " + hugeFog.lope);
        Fitted dead = FuelSystems.matched(injecting("injection_port", 550, "fuelrail_billet"), FuelSizes.Matched.DEAD);
        Fitted rough = FuelSystems.matched(injecting("injection_port", 550, "fuelrail_billet"), FuelSizes.Matched.ROUGH);
        check(helper, stats(with(engine, dead, pump, wide)).horsepower > fed.horsepower && stats(with(engine, rough, pump, wide)).horsepower < fed.horsepower, "and it's worth matching them");

        // Pushed against by a turbo, injectors get less out, unless there's a regulator that follows it. Straight into the cylinder, it's all the same.
        Fitted turbo = Turbos.sized(built("turbocore_single", "wastegate_race"), 60, 66, Sizes.Balanced.GOOD, 14);
        Build blown = with(engine, pump, wide, turbo, tight("chargepipe_steel"), tight("intercooler_front")).without(PartSlot.HOOD);
        FuelCurve fixed = curve(blown.with(PartSlot.INTAKE, injecting("injection_port", 440, "fuelrail_billet")));
        FuelCurve follows = curve(blown.with(PartSlot.INTAKE, injecting("injection_port", 440, "fuelrail_billet", "regulator_boost")));
        check(helper, follows.enough > fixed.enough + 0.03 && follows.bar > fixed.bar + 0.5, "a regulator that follows boost: " + fixed.enough + ", " + follows.enough);
        BuildStats port = stats(blown.with(PartSlot.INTAKE, injecting("injection_port", 1000, "fuelrail_billet", "regulator_boost")));
        BuildStats direct = stats(blown.with(PartSlot.INTAKE, injecting("injection_direct", 1000, "fuelrail_billet")));
        check(helper, direct.engine.knock < port.engine.knock && direct.engine.fuel.burns < port.engine.fuel.burns, "direct injection knocks less, and drinks less: " + port.engine.knock + ", " + direct.engine.knock);

        // Hose doesn't hold what a rail wants.
        Build hose = blown.with(PartSlot.INTAKE, injecting("injection_port", 1000, "fuelrail_billet", "regulator_boost")).with(PartSlot.FUEL_LINES, lines("fuelline_rubber", 0.5));
        check(helper, stats(hose).engine.fuel.bar > part("fuelline_rubber").stat("bars") == FuelText.weeps(hose, stats(hose).engine) && !FuelText.weeps(blown.with(PartSlot.INTAKE, built("carb_four")), stats(blown).engine), "rubber weeps when there's too much in it");
        helper.succeed();
    }

    /** With nothing else built by hand, a pump, lines or a tank of somebody's own go with whatever intake there is, and only ever stop at what they let by. */
    @GameTest(template = EMPTY)
    public static void ownPumpsFeedAnything(GameTestHelper helper) {
        Build plain = with("engine_v8");
        BuildStats was = stats(plain);
        BuildStats pumped = stats(plain.with(PartSlot.FUEL_PUMP, built("pumpbody_inline")).with(PartSlot.FUEL_LINES, lines("fuelline_steel", 0.5)));
        check(helper, about(pumped.horsepower, was.horsepower, 0.01) && pumped.problems.isEmpty(), "it's as strong: " + was.horsepower + ", " + pumped.horsepower + ", " + pumped.problems);
        BuildStats thin = stats(plain.with(PartSlot.FUEL_LINES, lines("fuelline_steel", 0.25)));
        check(helper, about(thin.passes, FuelSystems.carries(0.25), 0.01) && thin.acceleration < was.acceleration, "a thin line stops it at " + thin.passes);
        check(helper, thin.limitedBy == PartSlot.FUEL_LINES, "and that's what's to blame: " + thin.limitedBy);
        Build electric = Examples.of(CarType.VAN_FRAME);
        check(helper, refused(CarType.VAN_FRAME, electric, PartSlot.FUEL_LINES, tight("fuelline_steel")).equals("custom.reikocars.not_electric"), "an electric one has no use for them: "
                + refused(CarType.VAN_FRAME, electric, PartSlot.FUEL_LINES, tight("fuelline_steel")));
        helper.succeed();
    }

    /** A tank holds what it's got room for, goes where there's room for it, and leaks if somebody's left it to. */
    @GameTest(template = EMPTY)
    public static void tanksHoldWhatTheyveRoomFor(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomPart steel = part("fueltank_steel");
            TankShape small = new TankShape(2, 0, 2, 0, TankShape.Weld.GOOD);
            TankShape large = new TankShape(12, 6, 7, 0, TankShape.Weld.GOOD);
            check(helper, large.buckets(steel) > small.buckets(steel) * 4.0 && large.mass(steel) > small.mass(steel), small.buckets(steel) + " buckets, then " + large.buckets(steel));
            check(helper, large.buckets(part("fueltank_cell")) < large.buckets(steel) && large.mass(part("fueltank_aluminum")) < large.mass(steel) * 0.6, "foam takes up room, and aluminum's light");
            check(helper, large.with(3, 3).sloshes(steel) < large.sloshes(steel) * 0.2 && large.sloshes(part("fueltank_cell")) < 0.2, "baffles keep it still, and so does foam");
            check(helper, about(TankShape.factory(steel).buckets(steel), part("tank_standard").stat("tank"), 1.0), "one off the bench is about an ordinary one: " + TankShape.factory(steel).buckets(steel));
            BuildStats with = stats(with("engine_v8", tight("fueltank_steel").withSetting(large.setting())));
            BuildStats less = stats(with("engine_v8", tight("fueltank_steel").withSetting(small.setting())));
            check(helper, about(with.tank / less.tank, large.buckets(steel) / small.buckets(steel), 0.001) && with.mass > less.mass, "and that's what the car goes on");
            Fitted most = tight("fueltank_steel").withSetting(new TankShape(15, 15, 15, 0, TankShape.Weld.GOOD).setting());
            for (CarType type : CarType.values()) {
                FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
                if (frame == null || !frame.has(PartSlot.FUEL_LINES) || frame.places("tank").isEmpty()) {
                    continue;
                }
                check(helper, TankShape.refusal(frame, tight("fueltank_steel")) == null, "every car takes an ordinary one, and so does a " + type.id());
                double[] room = TankShape.room(frame, steel);
                TankShape fills = new TankShape(TankShape.within(steel, 0, room[0]), TankShape.within(steel, 1, room[1]), TankShape.within(steel, 2, room[2]), 1, TankShape.Weld.GOOD);
                check(helper, TankShape.refusal(frame, tight("fueltank_steel").withSetting(fills.setting())) == null && TankShape.refusal(frame, most) != null, "there's so much room and no more on a " + type.id() + ": " + fills);
            }

            // Holes in it: it runs out on the road, down to the lowest of them.
            CustomCar car = car(helper, player, with("engine_v8", tight("fueltank_steel").withSetting(large.welded(TankShape.Weld.LEAKS).setting())));
            CustomCar sound = car(helper, player, with("engine_v8", tight("fueltank_steel").withSetting(large.setting())));
            car.setFuel(car.tankCapacity() * 0.5);
            sound.setFuel(sound.tankCapacity() * 0.5);
            CarsConfig.FUEL_LEAKS.set(false);
            drive(car, 200);
            check(helper, about(car.fuelFraction(), 0.5, 1.0E-6), "nothing leaks with that turned off");
            CarsConfig.FUEL_LEAKS.set(true);
            drive(car, 2000);
            drive(sound, 2000);
            check(helper, car.fuelFraction() < 0.45 && about(sound.fuelFraction(), 0.5, 1.0E-6), "it runs out of the holes: " + car.fuelFraction() + ", and not out of a good one: " + sound.fuelFraction());
            car.setFuel(car.tankCapacity() * 0.09);
            drive(car, 400);
            check(helper, about(car.fuelFraction(), 0.09, 1.0E-4), "but not all of it: " + car.fuelFraction());
            car.discard();
            sound.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** That many ticks of what its fuel does on the road. */
    private static void drive(CustomCar car, int ticks) {
        int was = car.tickCount;
        for (int i = 0; i < ticks; i++) {
            car.tickCount = i;
            car.supply().tick(0.3, true);
        }
        car.tickCount = was;
    }

    /** Thrown round a long corner, a cheap float bowl runs dry and a good one doesn't; and so does a tank that's nearly empty, unless there's something in it to stop that. */
    @GameTest(template = EMPTY)
    public static void hardCornersEmptyBowls(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        double[] gives = new double[3];
        String[] bowls = {"floatbowl_brass", "floatbowl_center", "floatbowl_race"};
        for (int i = 0; i < bowls.length; i++) {
            Supply supply = new Supply(car);
            for (int tick = 0; tick < 40; tick++) {
                supply.slosh(1.6, part(bowls[i]).stat("spills"), 0.0);
            }
            gives[i] = supply.gives();
        }
        check(helper, gives[0] < 0.7 && gives[1] > gives[0] + 0.1 && gives[2] == 1.0, "two seconds of it: " + Arrays.toString(gives));
        Supply supply = new Supply(car);
        for (int tick = 0; tick < 200; tick++) {
            supply.slosh(0.6, 1.0, 1.0);
        }
        check(helper, supply.gives() == 1.0, "nobody notices who drives like anybody else");
        for (int tick = 0; tick < 60; tick++) {
            supply.slosh(1.8, 0.0, 1.5);
        }
        double starved = supply.gives();
        for (int tick = 0; tick < 40; tick++) {
            supply.slosh(0.0, 0.0, 1.5);
        }
        check(helper, starved < 0.4 && supply.gives() == 1.0, "a pump that's sucked air coughs, and gets over it: " + starved + ", " + supply.gives());
        car.discard();
        helper.succeed();
    }

    // ---------------------------------------------------------------- everywhere else

    /** A dyno shows what the plugs would, all the way up, and it's kept with the run. */
    @GameTest(template = EMPTY)
    public static void theDynoShowsTheMixture(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        Build right = with("engine_v8", jetted("carb_four", 42, "engine_v8"));
        car.setBuild(Jetting.with(right, Jetting.in(right).turned(1, 8)));
        DynoRun run = DynoRun.of(car);
        float middle = run.redline() * 0.5F;
        check(helper, run.plug(middle) == Jetting.plugs(car.stats().engine)[1] && run.plug(middle).ordinal() > Plug.TAN.ordinal(), "dark in the middle: " + run.plug(middle));
        check(helper, DynoRun.load(run.save()).plug(middle) == run.plug(middle), "and it's still there after");
        car.setBuild(with("engine_v8"));
        check(helper, DynoRun.of(car).plug(middle) == null && DynoRun.load(DynoRun.of(car).save()).plug(middle) == null, "an intake from a box says nothing");
        car.discard();
        helper.succeed();
    }

    /** All of it has somewhere to be, on every frame that takes it and every sort of engine: carburetors, lines from the tank to them, a pump and a tank. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void fuelShowsOnEveryFrame(GameTestHelper helper) {
        String[] intakes = {"carb_single", "carb_double", "carb_four", "carb_sixpack", "carb_each", "injection_throttle_body", "injection_port", "injection_throttles", "injection_direct", "injection_diesel"};
        String[] pumps = {"pumpbody_mechanical", "pumpbody_inline", "pumpbody_twin", "pumpbody_heavy"};
        String[] lines = {"fuelline_rubber", "fuelline_steel", "fuelline_nylon", "fuelline_braided"};
        String[] tanks = {"fueltank_steel", "fueltank_cell", "fueltank_saddle"};
        int took = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.FUEL_LINES)) {
                continue;
            }
            int n = 0;
            for (CustomPart engine : CustomParts.ALL) {
                if (engine.kind() != PartKind.ENGINE || engine.isBike() || com.reiko.cars.custom.Engines.isMotor(engine) || !frame.takes(PartSlot.ENGINE, engine) || engine.isCase()) {
                    continue;
                }
                Build build = Examples.of(type).with(PartSlot.ENGINE, tight(engine.id())).without(PartSlot.HOOD).without(PartSlot.BOOST).with(PartSlot.FUEL_TANK, tight("tank_standard"));
                for (String intake : intakes) {
                    Fitted fitted = built(intake);
                    if (Assembly.refusal(frame, build.without(PartSlot.INTAKE), PartSlot.INTAKE, fitted) != null) {
                        continue;
                    }
                    Build whole = build.with(PartSlot.INTAKE, fitted).with(PartSlot.FUEL_PUMP, built(pumps[n % 4])).with(PartSlot.FUEL_LINES, tight(lines[n % 4]));
                    Fitted tank = tight(tanks[n++ % 3]);
                    whole = Assembly.refusal(frame, whole.without(PartSlot.FUEL_TANK), PartSlot.FUEL_TANK, tank) == null ? whole.with(PartSlot.FUEL_TANK, tank) : whole;
                    Layout layout = Layout.of(frame, whole);
                    took++;
                    for (PartSlot slot : new PartSlot[] {PartSlot.INTAKE, PartSlot.FUEL_PUMP, PartSlot.FUEL_LINES, PartSlot.FUEL_TANK}) {
                        List<Layout.Piece> pieces = layout.pieces(slot, whole.part(slot));
                        check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), whole.part(slot).id() + " has no shape on a " + type.id() + " with a " + engine.id());
                    }
                }
            }
        }
        check(helper, took > 400, "that many ways: " + took);
        helper.succeed();
    }

    /** And on frames that somebody's drawn themselves. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void ownFramesGetFuel(GameTestHelper helper) {
        for (Examples.Wild own : Examples.own()) {
            FrameKind frame = FrameKind.of(own.build().work().form().design(), own.type());
            CustomPart engine = own.build().part(PartSlot.ENGINE);
            if (com.reiko.cars.custom.Engines.isMotor(engine) || !frame.has(PartSlot.FUEL_LINES)) {
                continue;
            }
            boolean diesel = com.reiko.cars.custom.Engines.isDiesel(engine);
            Build build = own.build().without(PartSlot.HOOD).with(PartSlot.INTAKE, built(diesel ? "injection_diesel" : "carb_each")).with(PartSlot.FUEL_PUMP, built(diesel ? "pumpbody_heavy" : "pumpbody_twin"))
                    .with(PartSlot.FUEL_LINES, tight("fuelline_braided"));
            for (PartSlot slot : new PartSlot[] {PartSlot.INTAKE, PartSlot.FUEL_PUMP, PartSlot.FUEL_LINES}) {
                var no = Assembly.refusal(frame, build.without(slot).without(PartSlot.FUEL_LINES), slot, build.get(slot));
                check(helper, no == null, own.id() + " takes a " + build.part(slot).id() + ": " + (no == null ? "" : no.getString()));
                List<Layout.Piece> pieces = Layout.of(frame, build).pieces(slot, build.part(slot));
                check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), slot.id() + " is on " + own.id());
            }
            Fitted tank = tight("fueltank_aluminum");
            check(helper, Assembly.refusal(frame, build.without(PartSlot.FUEL_TANK), PartSlot.FUEL_TANK, tank) == null, own.id() + " has room for a tank");
            check(helper, new BuildStats(frame, build.with(PartSlot.FUEL_TANK, tank)).canRun(), own.id() + " runs on it: " + new BuildStats(frame, build.with(PartSlot.FUEL_TANK, tank)).problems);
        }
        helper.succeed();
    }

    /** The finished cars are all whole, run, want for nothing, go together piece by piece, and stay what they are wherever they go. */
    @GameTest(template = EMPTY)
    public static void fedCarsRunWell(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            check(helper, Examples.fed().size() == 5, "five of them");
            for (Examples.Wild each : Examples.fed()) {
                Build build = each.build();
                BuildStats stats = new BuildStats(FrameKind.of(each.type()), build);
                ReikoCars.LOGGER.info("{}: {} hp, {} kg, limit {}, {} buckets, stumbles {}, plugs {}, {}", each.id(), Math.round(stats.horsepower), Math.round(stats.mass), stats.engine.fuel == null ? "?" : stats.engine.fuel.limit,
                        FuelSystems.holds(build.get(PartSlot.FUEL_TANK)), stats.engine.fuel == null ? 0 : stats.engine.fuel.stumbles, Arrays.toString(Jetting.plugs(stats.engine)), FuelText.onCar(build, stats.engine).stream().map(line -> line.getString()).toList());
            }
            for (Examples.Wild each : Examples.fed()) {
                Build build = each.build();
                FrameKind frame = FrameKind.of(each.type());
                BuildStats stats = new BuildStats(frame, build);
                check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
                check(helper, stats.limitedBy == null, each.id() + " is held back by its " + stats.limitedBy);
                check(helper, stats.engine.fuel != null && Supply.isOwn(build), each.id() + " is fed by hand all the way");
                check(helper, !says(stats, "chokes") && !says(stats, "chokes_widest") && !says(stats, "lazy") && !says(stats, "chokes_throttle") && !says(stats, "chokes_throttle_widest") && !says(stats, "lazy_throttle") && !says(stats, "too_big") && !says(stats, "stumbles"), each.id() + " has nothing to complain of: "
                        + FuelText.onCar(build, stats.engine).stream().map(line -> line.getString()).toList());
                check(helper, stats.engine.fuel.limit == null && stats.engine.risk() == null && stats.engine.knock < 1.0, each.id() + " wants for nothing: " + stats.engine.fuel.limit + ", " + stats.engine.risk() + ", " + stats.engine.knock);
                check(helper, Arrays.stream(Jetting.plugs(stats.engine)).allMatch(plug -> plug == Plug.TAN) && !FuelText.weeps(build, stats.engine), each.id() + "'s plugs are tan: " + Arrays.toString(Jetting.plugs(stats.engine)));
                check(helper, stats.engine.turbo == null || stats.engine.turbo.spin < 1.0 && stats.engine.turbo.most < stats.engine.plumbing.bursts(), each.id() + " holds together");
                Build put = Build.EMPTY;
                List<PartSlot> left = new ArrayList<>(build.slots());
                left.remove(PartSlot.HOOD);
                left.add(PartSlot.HOOD); // (that's shut last)
                for (boolean more = true; more && !left.isEmpty(); ) {
                    more = false;
                    for (PartSlot slot : List.copyOf(left)) {
                        if (Assembly.refusal(frame, put, slot, build.get(slot)) == null) {
                            put = put.with(slot, build.get(slot));
                            left.remove(slot);
                            more = true;
                        }
                    }
                }
                Build had = put;
                check(helper, left.isEmpty(), each.id() + " takes all of it but " + left.stream().map(slot -> slot + ": " + Assembly.refusal(frame, had, slot, build.get(slot)).getString()).toList());
                Blueprint plan = new Blueprint("", "", each.type(), build, 0xFF0000, Livery.PLAIN);
                check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 3 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s code, of " + plan.code().length() + " letters");
                ByteBuf buffer = Unpooled.buffer();
                Build.STREAM_CODEC.encode(buffer, build);
                check(helper, Build.STREAM_CODEC.decode(buffer).equals(build) && buffer.readableBytes() == 0, each.id() + " gets sent whole, tank and jets and all");
                for (PartSlot slot : new PartSlot[] {PartSlot.INTAKE, PartSlot.FUEL_PUMP, PartSlot.FUEL_LINES, PartSlot.FUEL_TANK}) {
                    Fitted fitted = build.get(slot);
                    check(helper, CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts()).equals(fitted), each.id() + "'s " + slot.id() + " comes off as it was");
                }
                CustomCar car = CustomCarGameTests.car(helper, each.type());
                car.setBuild(build);
                car.setOwner(player);
                car.setFuel(1.0E9);
                car.setCharge(1.0F);
                player.startRiding(car, true);
                car.tickCount = 0;
                car.supply().tick(0.3, true);
                player.stopRiding();
                car.discard();
            }
            check(helper, earned(player, "well_to_wheel"), "and it's an achievement to drive one");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Built carburetors fit under the hood they're said to. (It only has to be as good as made no difference: a tenth of a pixel or two.) */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void carburetorsFitUnderTheHood(GameTestHelper helper) {
        int went = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || type.isHeavyFrame() || !frame.has(PartSlot.FUEL_LINES) || !frame.has(PartSlot.HOOD) || frame.places("engine").getFirst().turned()) {
                continue;
            }
            for (String engine : new String[] {"engine_i4", "engine_v6", "engine_v8", "engine_flat4", "engine_i6"}) {
                for (String intake : new String[] {"carb_double airhorn_cleaner", "carb_four airhorn_short", "carb_sixpack airhorn_short", "carb_each airhorn_long", "injection_port", "injection_throttles airhorn_short", "injection_direct"}) {
                    String[] words = intake.split(" ");
                    Build build = Examples.of(type).without(PartSlot.BOOST).with(PartSlot.ENGINE, tight(engine)).with(PartSlot.INTAKE, words.length > 1 ? built(words[0], words[1]) : built(words[0])).with(PartSlot.FUEL_LINES, tight("fuelline_braided"));
                    Fitted hood = tight("hood_flat");
                    if (Assembly.refusal(frame, build.without(PartSlot.HOOD), PartSlot.HOOD, hood) != null) {
                        continue;
                    }
                    went++;
                    build = build.with(PartSlot.HOOD, hood);
                    Layout layout = Layout.of(frame, build);
                    for (PartSlot slot : List.of(PartSlot.INTAKE, PartSlot.FUEL_LINES)) {
                        float out = TurboGameTests.pokes(layout.pieces(PartSlot.HOOD, build.part(PartSlot.HOOD)), layout.pieces(slot, build.part(slot)));
                        check(helper, out < 0.3F, intake + "'s " + slot.id() + " on an " + engine + " in a " + type.id() + " sticks out by " + out);
                    }
                }
            }
        }
        check(helper, went > 40, "that many go under one: " + went);
        helper.succeed();
    }
}
