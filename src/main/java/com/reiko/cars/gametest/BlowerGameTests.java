package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.blower.BlowerBenching;
import com.reiko.cars.blower.BlowerCurve;
import com.reiko.cars.blower.BlowerText;
import com.reiko.cars.blower.Blowers;
import com.reiko.cars.blower.Pulleys;
import com.reiko.cars.blower.RotorCut;
import com.reiko.cars.blower.RotorFit;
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
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dyno.DynoRun;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.hoist.EngineSwap;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.Turbos;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/** Superchargers built up by hand: how they go together, what rotors and pulleys do, and what happens to whoever asks for too much. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class BlowerGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BENCH = new BlockPos(4, 1, 4);
    private static final List<String> CASES = List.of("blowercase_compact", "blowercase_big", "blowercase_screw", "blowercase_head");

    private BlowerGameTests() {
    }

    // ---------------------------------------------------------------- help

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    private static ItemStack item(String id) {
        return new ItemStack(ModItems.customPart(part(id)));
    }

    private static ItemStack item(String id, int setting) {
        ItemStack stack = item(id);
        stack.set(ModDataComponents.SETTING.get(), setting);
        return stack;
    }

    private static Fitted tight(String id) {
        return Fitted.tight(part(id));
    }

    private static Fitted blower(String blower, String... parts) {
        return Cases.with(part(blower), Grade.STOCK, Arrays.stream(parts).map(BlowerGameTests::part).toArray(CustomPart[]::new));
    }

    private static RotorCut cut(double inches, RotorCut.Lobes lobes, int twist, int gap) {
        return new RotorCut(inches, lobes, twist, gap, RotorCut.Even.DEAD);
    }

    /** A big one on a V8, with everything about it as good as it needs to be. */
    private static Fitted big(double inches, int gap) {
        return Blowers.cut(blower("blowercase_big", "blowernose_heavy"), cut(inches, RotorCut.Lobes.THREE, 80, gap));
    }

    private static Build midsize() {
        return Examples.of(CarType.MIDSIZE_FRAME).with(PartSlot.HOOD, tight("hood_cutout"));
    }

    private static Build with(String engine, Fitted blower, double crank, double pulley, String belt, String... more) {
        Build build = Blowers.driven(midsize().with(PartSlot.ENGINE, tight(engine)).with(PartSlot.BOOST, blower), "crankpulley_steel", crank, "blowerpulley_steel", pulley, belt);
        for (String id : more) {
            build = build.with(PartSlot.of(part(id).kind()).getFirst(), tight(id));
        }
        return build;
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), build);
    }

    private static BlowerCurve curve(Build build) {
        return stats(build).engine.supercharger;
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

    private static String key(@Nullable Component no) {
        return no == null ? "" : no.getContents() instanceof TranslatableContents words ? words.getKey() : no.getString();
    }

    private static String refused(FrameKind frame, Build build, PartSlot slot, Fitted fitted) {
        return key(Assembly.refusal(frame, build, slot, fitted));
    }

    private static boolean about(double is, double wants, double within) {
        return Math.abs(is - wants) <= within;
    }

    // ---------------------------------------------------------------- putting one together

    /** What goes in a case, in what order, and what doesn't fit; then what the car says to it. (That each builds up and runs is in GearGameTests.) */
    @GameTest(template = EMPTY)
    public static void blowerPartsKnowTheirPlace(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            helper.setBlock(BENCH, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(BENCH);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            check(helper, stand.refusal(item("supercharger_roots")) != null, "there's no getting into one that comes in one piece");
            stand.put(item("blowercase_big"));
            check(helper, !Assembly.fit(player, stand, item("blowerrotors_cast"), PartSlot.BLOWER_ROTORS), "no rotors with nothing to turn in");
            check(helper, Assembly.fit(player, stand, item("blowerbearings_ball"), PartSlot.BLOWER_BEARINGS), "bearings go in first");
            check(helper, !Assembly.fit(player, stand, item("blowergears_helical"), PartSlot.BLOWER_GEARS), "gears go on the rotors' ends");
            ItemStack rotors = item("blowerrotors_cast", cut(6.0, RotorCut.Lobes.THREE, 60, 8).setting());
            check(helper, key(stand.refusal(PartSlot.BLOWER_ROTORS, CustomPartItem.fitted(rotors, 0))).equals("custom.reikocars.rotors_length"), "six inches is too short for a big case");
            rotors.set(ModDataComponents.SETTING.get(), cut(12.0, RotorCut.Lobes.FOUR_SIX, 200, 8).setting());
            check(helper, key(stand.refusal(PartSlot.BLOWER_ROTORS, CustomPartItem.fitted(rotors, 0))).equals("custom.reikocars.rotors_screw"), "and it doesn't take screws");
            RotorCut twelve = cut(12.0, RotorCut.Lobes.FOUR, 160, 6);
            rotors.set(ModDataComponents.SETTING.get(), twelve.setting());
            check(helper, Assembly.fit(player, stand, rotors, PartSlot.BLOWER_ROTORS), "twelve with four lobes goes in");
            check(helper, RotorCut.of(part("blowercase_big"), stand.engine().inside().get(PartSlot.BLOWER_ROTORS)).equals(twelve), "and it's still what it was cut to");
            check(helper, Assembly.fit(player, stand, item("blowergears_helical"), PartSlot.BLOWER_GEARS) && Assembly.fit(player, stand, item("blowernose_heavy"), PartSlot.BLOWER_NOSE), "then gears, and a snout over those");
            check(helper, stand.stuck(PartSlot.BLOWER_ROTORS) != null, "which keep the rotors where they are");
            check(helper, !Assembly.fit(player, stand, item("compwheel_billet"), PartSlot.COMPRESSOR_WHEEL), "a wheel's for the other sort");
            Fitted half = stand.engine();
            stand.take();
            stand.put(item("blowercase_head"));
            check(helper, Assembly.fit(player, stand, item("blowerbearings_ball"), PartSlot.BLOWER_BEARINGS) && Assembly.fit(player, stand, item("blowergears_helical"), PartSlot.BLOWER_GEARS)
                    && Assembly.fit(player, stand, item("compwheel_cast"), PartSlot.COMPRESSOR_WHEEL) && Assembly.fit(player, stand, item("compcover_plain"), PartSlot.COMPRESSOR_COVER), "a head takes a turbo's wheel and its cover");
            check(helper, !Assembly.fit(player, stand, item("blowerrotors_cast"), PartSlot.BLOWER_ROTORS), "and no rotors");
            stand.take();

            FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
            Build open = midsize().without(PartSlot.HOOD);
            check(helper, refused(frame, open, PartSlot.BOOST, half).equals("custom.reikocars.case_unfinished"), "not in a car till it's done: " + refused(frame, open, PartSlot.BOOST, half));
            check(helper, refused(frame, open, PartSlot.BOOST, tight("blowerbearings_ball")).equals("custom.reikocars.goes_in_blower"), "bearings go in a case");
            check(helper, refused(frame, open.with(PartSlot.BOOST, blower("blowercase_big")), PartSlot.CHARGE_PIPES, tight("chargepipe_steel")).equals("custom.reikocars.no_pipes"), "nothing to put pipes on");
            check(helper, refused(frame, open.with(PartSlot.BOOST, blower("blowercase_head")), PartSlot.CHARGE_PIPES, tight("chargepipe_steel")).isEmpty(), "but there is on a head");
            check(helper, refused(frame, open.with(PartSlot.BOOST, tight("supercharger_roots")), PartSlot.CRANK_PULLEY, tight("crankpulley_steel")).equals("custom.reikocars.only_hand_built"), "one in one piece has its own belt");
            check(helper, refused(frame, open.with(PartSlot.ENGINE, tight("engine_electric")), PartSlot.CRANK_PULLEY, tight("crankpulley_steel")).equals("custom.reikocars.no_belt_on_motors"), "a motor has none");
            check(helper, !refused(FrameKind.of(CarType.CHOPPER_FRAME), Examples.of(CarType.CHOPPER_FRAME), PartSlot.BOOST, blower("blowercase_compact")).isEmpty(), "not on a motorcycle");
            check(helper, !refused(FrameKind.of(CarType.KART_FRAME), Examples.of(CarType.KART_FRAME), PartSlot.BOOST, blower("blowercase_compact")).isEmpty(), "nor a go-kart");
            check(helper, !refused(frame, open.with(PartSlot.ENGINE, tight("engine_v8")).with(PartSlot.BOOST, blower("blowercase_big")), PartSlot.HOOD, tight("hood_flat")).isEmpty(), "a flat hood won't shut over a big one");
            check(helper, refused(frame, open.with(PartSlot.ENGINE, tight("engine_v8")).with(PartSlot.BOOST, blower("blowercase_big")), PartSlot.HOOD, tight("hood_cutout")).isEmpty(), "one with a hole in it does");

            // It blows with a belt round two pulleys, all done up; and till then it says what it wants.
            Build bare = midsize().with(PartSlot.ENGINE, tight("engine_v8")).with(PartSlot.BOOST, big(10.0, 8));
            check(helper, stats(bare).canRun() && curve(bare) == null && key(BlowerText.trouble(bare)).endsWith("no_pulleys"), "no pulleys, no boost: " + stats(bare).problems);
            Build whole = with("engine_v8", big(10.0, 8), 6.0, 5.0, "blowerbelt_wide");
            check(helper, stats(whole).canRun() && stats(whole).problems.isEmpty() && curve(whole) != null && curve(whole).most > 4.0 && BlowerText.trouble(whole) == null, "a belt, and there is: " + stats(whole).problems);
            check(helper, stats(whole).horsepower > stats(bare).horsepower * 1.15, "it's worth having: " + stats(bare).horsepower + ", then " + stats(whole).horsepower);
            check(helper, stats(bare).horsepower < stats(midsize().with(PartSlot.ENGINE, tight("engine_v8"))).horsepower, "one that stands still is only in the way");
            check(helper, key(BlowerText.trouble(whole.without(PartSlot.BLOWER_BELT))).endsWith("no_belt"), "it wants a belt");
            check(helper, key(BlowerText.trouble(whole.with(PartSlot.BLOWER_BELT, tight("blowerbelt_wide").withBolts(0)))).endsWith("loose_belt"), "and that tight");
            Build head = with("engine_i6", blower("blowercase_head"), 6.0, 4.0, "blowerbelt_wide");
            check(helper, key(BlowerText.trouble(head)).endsWith("no_pipes") && BlowerText.trouble(head.with(PartSlot.CHARGE_PIPES, tight("chargepipe_steel"))) == null, "a head wants pipes");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Rotors are cut to a length and a twist, for an ingot, and then ground to fit each other; a pulley's only turned. */
    @GameTest(template = EMPTY)
    public static void theBlowerBenchCutsAndFits(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(BENCH, ModBlocks.BLOWER_BENCH.get().defaultBlockState());
            BlockPos pos = helper.absolutePos(BENCH);
            player.moveTo(pos.getCenter().add(0.0, 0.0, 1.5));
            ItemStack two = item("blowerrotors_billet");
            two.setCount(2);
            player.setItemInHand(InteractionHand.MAIN_HAND, two);
            RotorCut wants = cut(9.0, RotorCut.Lobes.THREE, 80, 8);
            BlowerBenching.make(player, pos, wants.setting());
            check(helper, BlowerBenching.setting(player.getMainHandItem()) == 0, "not out of thin air");
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 3));
            BlowerBenching.make(player, pos, 3);
            BlowerBenching.make(player, helper.absolutePos(BENCH.above()), wants.setting());
            check(helper, BlowerBenching.setting(player.getMainHandItem()) == 0 && player.getInventory().countItem(Items.IRON_INGOT) == 3, "nor to nothing in particular, nor on a bench that isn't there");
            BlowerBenching.make(player, pos, wants.setting());
            ItemStack pair = player.getMainHandItem();
            RotorCut is = RotorCut.read(BlowerBenching.setting(pair));
            check(helper, pair.getCount() == 1 && is != null && is.isLike(wants) && is.even() == RotorCut.Even.ROUGH, "one pair's cut, with high spots: " + is);
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 2 && player.getInventory().countItem(pair.getItem()) == 2, "for an ingot, and the other's put by");
            check(helper, earned(player, "plot_twist") && !earned(player, "hairs_breadth"), "it's an achievement");
            BlowerBenching.make(player, pos, wants.setting());
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 2, "they're cut like that already");

            // Fitted as somebody would who goes by the gauge: wherever it's tightest, till there's the same room all round.
            BlowerBenching.fit(player, pos, List.of());
            check(helper, RotorCut.read(BlowerBenching.setting(player.getMainHandItem())).equals(is), "nothing's done with nothing");
            long seed = BlowerBenching.seed(player, part("blowerrotors_billet"), is);
            List<Integer> goes = new ArrayList<>();
            for (double[] room = RotorFit.room(seed, is); RotorFit.off(room) > RotorFit.DEAD && goes.size() < RotorFit.MOST; room = RotorFit.after(seed, is, goes)) {
                int tightest = 0;
                for (int i = 1; i < room.length; i++) {
                    tightest = room[i] < room[tightest] ? i : tightest;
                }
                goes.add(RotorFit.off(room) > 0.8 ? tightest : tightest + RotorFit.LIGHT);
            }
            BlowerBenching.fit(player, pos, goes);
            RotorCut snug = RotorCut.read(BlowerBenching.setting(player.getMainHandItem()));
            check(helper, snug.even() == RotorCut.Even.DEAD && snug.isLike(wants) && snug.gap() <= 6, "dead even after " + goes.size() + " goes: " + snug);
            check(helper, earned(player, "hairs_breadth"), "it's an achievement, at " + snug.gap());
            BlowerBenching.fit(player, pos, List.of(RotorFit.ROUND, RotorFit.ROUND, RotorFit.ROUND, RotorFit.ROUND));
            RotorCut looser = RotorCut.read(BlowerBenching.setting(player.getMainHandItem()));
            check(helper, looser.gap() > snug.gap() && looser.even() == RotorCut.Even.DEAD, "all round, it's looser and as even: " + looser);
            ItemStack kept = player.getMainHandItem();
            check(helper, CustomPartItem.fitted(CustomPartItem.stack(CustomPartItem.fitted(kept, 2)), 2).equals(CustomPartItem.fitted(kept, 2)), "they stay as they are, in a case and out");

            player.setItemInHand(InteractionHand.MAIN_HAND, item("blowerpulley_billet"));
            BlowerBenching.make(player, pos, 99);
            check(helper, BlowerBenching.setting(player.getMainHandItem()) == 0, "there's no pulley like that");
            BlowerBenching.make(player, pos, Pulleys.BLOWER.nearest(3.4));
            check(helper, about(Pulleys.across(CustomPartItem.fitted(player.getMainHandItem(), 1)), 3.4, 0.001) && earned(player, "pulley_together"), "3.4 inches across");
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1, "for another ingot");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- what it all does

    /** There's boost from the bottom of the revs up; pulleys and rotors say how much, and how they're cut and fitted, how well. */
    @GameTest(template = EMPTY)
    public static void pulleysSetTheBoost(GameTestHelper helper) {
        BlowerCurve slow = curve(with("engine_v8", big(10.0, 8), 6.0, 6.0, "blowerbelt_race"));
        BlowerCurve middling = curve(with("engine_v8", big(10.0, 8), 6.0, 5.0, "blowerbelt_race"));
        BlowerCurve fast = curve(with("engine_v8", big(10.0, 8), 7.0, 4.6, "blowerbelt_race"));
        check(helper, slow.most + 1.5 < middling.most && middling.most + 2.0 < fast.most, "smaller pulleys blow harder: " + slow.most + ", " + middling.most + ", " + fast.most);
        check(helper, slow.takes < middling.takes && middling.takes < fast.takes, "and are harder to turn: " + slow.takes + ", " + fast.takes);
        double redline = stats(with("engine_v8", big(10.0, 8), 6.0, 5.0, "blowerbelt_race")).engine.redline;
        check(helper, middling.psiAt(redline * 0.3) > middling.most * 0.5, "most of it's there at a third of the revs: " + middling.psiAt(redline * 0.3) + " of " + middling.most);
        check(helper, curve(with("engine_v8", big(14.0, 8), 6.0, 5.0, "blowerbelt_race")).most > middling.most + 4.0, "longer rotors do the same");
        check(helper, curve(with("engine_v8", big(10.0, 14), 6.0, 5.0, "blowerbelt_race")).psiAt(redline * 0.2) < middling.psiAt(redline * 0.2) - 0.5, "loose ones leak low down");

        // Against a turbo, there's nothing to wait for, but it takes something to turn.
        BuildStats blown = stats(with("engine_v8", big(10.0, 8), 6.0, 5.0, "blowerbelt_race"));
        Build plain = midsize().with(PartSlot.ENGINE, tight("engine_v8"));
        double low = redline * 0.3;
        check(helper, blown.engine.power(low) > stats(plain).engine.power(low) * 1.15, "low down it's worth a lot: " + blown.engine.power(low) + ", " + stats(plain).engine.power(low));
        check(helper, blown.engine.turbo == null && blown.engine.mostPsi() == middling.most, "it's the one that counts");

        // Screws run cooler than rotors, and cold water cools either.
        BlowerCurve screw = curve(with("engine_v8", Blowers.cut(blower("blowercase_screw", "blowernose_heavy"), cut(11.0, RotorCut.Lobes.FOUR_SIX, 200, 8)), 6.0, 4.6, "blowerbelt_race"));
        check(helper, screw.most > 7.0 && screw.well > fast.well + 0.06, "screws do it better: " + screw.well + " at " + screw.most + ", " + fast.well + " at " + fast.most);
        Fitted cooled = Blowers.cut(blower("blowercase_big", "blowernose_heavy", "blowerbase_cooled"), cut(10.0, RotorCut.Lobes.THREE, 80, 8));
        BuildStats cold = stats(with("engine_v8", cooled, 6.0, 5.0, "blowerbelt_race"));
        check(helper, cold.engine.supercharger.warm < middling.warm * 0.75 && cold.horsepower > blown.horsepower * 1.01 && cold.engine.knock < blown.engine.knock, "cold air's worth having: " + blown.horsepower + ", " + cold.horsepower);

        // One with a wheel makes next to nothing low down, and four times as much at twice the revs.
        Build head = with("engine_i6", Blowers.sized(blower("blowercase_head", "blowernose_heavy"), 72.0, Sizes.Balanced.GOOD), 6.0, 3.6, "blowerbelt_race", "chargepipe_steel");
        BlowerCurve wheel = curve(head);
        double top = stats(head).engine.redline * 0.9;
        check(helper, wheel.most > 5.0 && wheel.psiAt(top / 2.0) < wheel.psiAt(top) * 0.35, "the faster, the more: " + wheel.psiAt(top / 2.0) + ", " + wheel.psiAt(top));
        BuildStats chilled = stats(head.with(PartSlot.INTERCOOLER, tight("intercooler_front")));
        check(helper, chilled.engine.supercharger.warm < wheel.warm, "and it takes an intercooler");

        // A narrow belt slips when it's asked for a lot, and that's boost gone; one with teeth doesn't.
        BlowerCurve narrow = curve(with("engine_big_v8", big(14.0, 8), 7.0, 4.6, "blowerbelt_ribbed"));
        BlowerCurve wide = curve(with("engine_big_v8", big(14.0, 8), 7.0, 4.6, "blowerbelt_race"));
        check(helper, narrow.isSlipping() && !wide.isSlipping() && narrow.most < wide.most - 3.0, "a narrow belt slips: " + narrow.most + ", " + wide.most);
        BlowerCurve teeth = curve(with("engine_big_v8", big(14.0, 8), 7.0, 4.6, "blowerbelt_toothed"));
        check(helper, !teeth.isSlipping() && teeth.pulls > 0.6, "teeth hold, or go: " + teeth.pulls);

        // Rotors with no room between them touch when they're hot, unless they've bearings, or a skin, to help it.
        BlowerCurve close = curve(with("engine_big_v8", big(14.0, 2), 7.0, 4.6, "blowerbelt_race"));
        check(helper, close.touches > 1.0 && wide.touches < 1.0, "two thousandths is too close: " + close.touches + ", " + wide.touches);
        check(helper, curve(with("engine_v8", big(10.0, 8), 7.5, 2.4, "blowerbelt_race")).spin > 1.0 && middling.spin < 1.0, "and there's a limit to how fast it goes");
        helper.succeed();
    }

    /** A pulley's worth what it says to anybody who asks; the dyno draws the boost, and it's still there after. */
    @GameTest(template = EMPTY)
    public static void theDynoShowsTheBlower(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        car.setBuild(with("engine_v8", big(10.0, 8), 6.0, 5.0, "blowerbelt_wide"));
        DynoRun run = DynoRun.of(car);
        check(helper, about(run.mostBoost(), car.stats().engine.supercharger.most, 0.4), "the most of it: " + run.mostBoost() + ", " + car.stats().engine.supercharger.most);
        check(helper, about(DynoRun.load(run.save()).mostBoost(), run.mostBoost(), 0.06), "and it's still there after");
        check(helper, BlowerText.onCar(car.build(), car.stats().engine).size() == 1 && BlowerText.built(car.build().get(PartSlot.BOOST)).size() >= 6, "there's something to say about it");
        for (CustomPart part : CustomParts.ALL) {
            if (part.group() == PartKind.Group.BLOWER) {
                List<Component> says = new ArrayList<>();
                BlowerText.stats(says, part, 1.0F);
                boolean quiet = part.is("blowerbase_plain") || Blowers.isPulley(part);
                check(helper, quiet || !says.isEmpty(), part.id() + " says what it does");
            }
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- too much of it

    /** Belts snap, and shafts shear: unless somebody's turned that off. */
    @GameTest(template = EMPTY, batch = "blower_failures")
    public static void beltsSnapAndShaftsShear(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarsConfig.SUPERCHARGER_FAILURES.set(true);
            player.setGameMode(GameType.CREATIVE);
            Fitted strong = Blowers.cut(blower("blowercase_big", "blowernose_heavy", "blowerbearings_ceramic", "blowergears_hardened", "blowerbase_race", "blowerrotors_billet"), cut(16.0, RotorCut.Lobes.THREE, 80, 12));
            CustomCar car = car(helper, player, with("engine_big_v8", strong, 6.0, 3.7, "blowerbelt_toothed"));
            BlowerCurve curve = car.stats().engine.supercharger;
            check(helper, curve.pulls > 1.0 && curve.spin < 1.0 && curve.touches < 1.0 && curve.twists < 1.0, "only the belt's asked for too much: " + curve.pulls + ", " + curve.spin + ", " + curve.touches + ", " + curve.twists);
            CarsConfig.SUPERCHARGER_FAILURES.set(false);
            check(helper, !car.blower().strain(1000.0) && car.build().has(PartSlot.BLOWER_BELT), "nothing goes with that turned off");
            CarsConfig.SUPERCHARGER_FAILURES.set(true);
            check(helper, !car.blower().strain(0.0), "nor if it isn't working");
            car.setBuild(car.build().with(PartSlot.ENGINE_COMPUTER, tight("ecu_race").withTune(com.reiko.cars.tune.Managed.dialedIn(part("ecu_race"), part("engine_big_v8"), 0, 0, 0, 12))));
            check(helper, car.stats().engine.knock <= 1.1, "it doesn't knock: " + car.stats().engine.knock);
            check(helper, car.blower().strain(1000.0) && !car.build().has(PartSlot.BLOWER_BELT), "the belt snaps");
            check(helper, car.stats().engine.mostPsi() == 0.0 && car.stats().canRun() && earned(player, "just_a_belt"), "there's no boost, but it goes");
            car.discard();

            Fitted weak = Blowers.cut(blower("blowercase_big", "blowernose_plain", "blowerbase_race"), cut(12.0, RotorCut.Lobes.THREE, 80, 12));
            car = car(helper, player, with("engine_v8", weak, 6.0, 5.0, "blowerbelt_race"));
            check(helper, car.stats().engine.supercharger.twists > 1.0 && car.stats().engine.supercharger.pulls < 1.0, "a plain snout's not up to it: " + car.stats().engine.supercharger.twists);
            check(helper, car.stats().engine.knock <= 1.1, "nor does that knock: " + car.stats().engine.knock);
            check(helper, car.blower().strain(1000.0), "so it shears");
            check(helper, !car.build().get(PartSlot.BOOST).inside().has(PartSlot.BLOWER_NOSE) && car.build().get(PartSlot.BLOWER_BELT).bolts() == 0, "and throws the belt");
            check(helper, car.stats().engine.mostPsi() == 0.0 && car.stats().canRun() && !car.blower().strain(1000.0), "it still runs, with nothing left to go: " + car.stats().problems);
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Rotors that are fitted too close rub themselves some room, or seize; and a coated pair doesn't mind. */
    @GameTest(template = EMPTY, batch = "blower_failures")
    public static void closeRotorsRubOrSeize(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarsConfig.SUPERCHARGER_FAILURES.set(true);
            CustomCar car = car(helper, player, with("engine_v8", big(10.0, 4), 6.0, 5.0, "blowerbelt_race"));
            double before = car.stats().engine.supercharger.touches;
            check(helper, !car.blower().touch(1.2) && RotorCut.of(part("blowercase_big"), car.build().get(PartSlot.BOOST).inside().get(PartSlot.BLOWER_ROTORS)).gap() == 5, "they rub, and there's a thousandth more");
            check(helper, car.stats().engine.supercharger.touches < before, "so it's less likely again: " + before + ", " + car.stats().engine.supercharger.touches);
            boolean seized = false;
            for (int i = 0; i < 60 && !seized; i++) {
                car.setBuild(with("engine_v8", big(10.0, 1), 6.0, 5.0, "blowerbelt_race"));
                seized = car.blower().touch(3.0);
            }
            check(helper, seized && earned(player, "metal_on_metal"), "with none at all, they seize");
            check(helper, !car.build().has(PartSlot.BLOWER_BELT) && !car.build().get(PartSlot.BOOST).inside().has(PartSlot.BLOWER_ROTORS) && car.condition().engine() < 0.9F, "and take the belt with them, and some of the engine");
            Fitted coated = Blowers.cut(blower("blowercase_big", "blowernose_heavy", "blowerrotors_coated"), new RotorCut(10.0, RotorCut.Lobes.THREE, 80, 2, RotorCut.Even.ROUGH));
            car.setBuild(with("engine_v8", coated, 6.0, 5.0, "blowerbelt_race"));
            for (int i = 0; i < 30; i++) {
                check(helper, !car.blower().touch(3.0), "coated ones never do");
            }
            check(helper, RotorCut.of(part("blowercase_big"), car.build().get(PartSlot.BOOST).inside().get(PartSlot.BLOWER_ROTORS)).even() == RotorCut.Even.DEAD, "they wear themselves to fit");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** An engine that knocks coughs back up through its blower: a panel that's meant to go does, and without one, it's the rotors. */
    @GameTest(template = EMPTY, batch = "blower_failures")
    public static void backfiresFindAWayOut(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarsConfig.SUPERCHARGER_FAILURES.set(true);
            for (boolean panel : new boolean[] {true, false}) {
                Fitted blower = Blowers.cut(panel ? blower("blowercase_big", "blowernose_heavy", "blowerbypass_panel") : blower("blowercase_big", "blowernose_heavy"), cut(16.0, RotorCut.Lobes.THREE, 80, 12));
                CustomCar car = car(helper, player, with("engine_v8", blower, 7.0, 4.6, "blowerbelt_race"));
                check(helper, car.stats().engine.knock > 1.1, "that much, that hot, and it knocks: " + car.stats().engine.knock);
                check(helper, car.blower().strain(1000.0), "so it goes off early");
                Build inside = car.build().get(PartSlot.BOOST).inside();
                check(helper, inside.has(PartSlot.BLOWER_BYPASS) != panel && inside.has(PartSlot.BLOWER_ROTORS) == panel, panel ? "the panel goes, and that's all" : "the rotors are gone");
                check(helper, car.condition().engine() == (panel ? 1.0F : 0.8F), "the engine's at " + car.condition().engine());
                check(helper, car.stats().canRun(), "it still runs: " + car.stats().problems);
                car.discard();
            }
            check(helper, earned(player, "cheap_insurance"), "a panel's an achievement");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Turned far too fast, its bearings go; and a wheel that's too big for the speed goes before they do. */
    @GameTest(template = EMPTY, batch = "blower_failures")
    public static void tooFastIsTooFast(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarsConfig.SUPERCHARGER_FAILURES.set(true);
            Fitted little = Blowers.cut(blower("blowercase_compact", "blowernose_heavy", "blowerbase_race"), cut(4.0, RotorCut.Lobes.THREE, 80, 15));
            CustomCar car = car(helper, player, with("engine_v8", little, 9.0, 2.4, "blowerbelt_race"));
            check(helper, car.stats().engine.supercharger.spin > 1.0, "too fast for it: " + car.stats().engine.supercharger.spin);
            car.blower().flyApart(car.stats().engine.supercharger);
            check(helper, !car.build().get(PartSlot.BOOST).inside().has(PartSlot.BLOWER_BEARINGS) && car.stats().engine.mostPsi() == 0.0 && car.stats().canRun(), "its bearings are gone");
            car.setBuild(with("engine_i6", Blowers.sized(blower("blowercase_head", "blowernose_heavy", "blowerbearings_ceramic", "blowergears_hardened"), 96.0, Sizes.Balanced.ROUGH), 8.0, 3.2, "blowerbelt_race", "chargepipe_steel"));
            check(helper, car.stats().engine.supercharger.spin > 1.0, "so's that: " + car.stats().engine.supercharger.spin);
            car.blower().flyApart(car.stats().engine.supercharger);
            check(helper, !car.build().get(PartSlot.BOOST).inside().has(PartSlot.COMPRESSOR_WHEEL) && car.stats().canRun(), "that one's wheel is gone");
            check(helper, earned(player, "shrapnel"), "it's an achievement, of a sort");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- everywhere else

    /** The belt and the pulleys are off before the engine's hoisted out, and the supercharger comes out on it. */
    @GameTest(template = EMPTY)
    public static void theBeltComesOffBeforeTheEngine(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
            car.setOwner(player);
            car.setBuild(with("engine_v8", big(10.0, 8), 6.0, 5.0, "blowerbelt_wide").without(PartSlot.HOOD));
            check(helper, Assembly.stuck(car.layout().frame, car.build(), PartSlot.CRANK_PULLEY) != null, "a pulley's stuck behind its belt");
            check(helper, key(EngineSwap.stuck(car, player)).equals("custom.reikocars.take_off_first"), "and an engine behind both");
            car.setBuild(car.build().without(PartSlot.BLOWER_BELT));
            check(helper, Assembly.stuck(car.layout().frame, car.build(), PartSlot.CRANK_PULLEY) == null, "without it, it comes off");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A supercharger and what turns it has a shape on every frame that takes one, whatever its rotors and pulleys are cut to; and it runs. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void blowersShowOnEveryFrame(GameTestHelper helper) {
        int took = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.BLOWER_BELT)) {
                continue;
            }
            for (String id : CASES) {
                Build build = Examples.of(type).without(PartSlot.HOOD);
                Fitted blower = blower(id, "blowerbypass_race");
                blower = id.endsWith("head") ? blower(id) : blower;
                if (Assembly.refusal(frame, build.without(PartSlot.BOOST), PartSlot.BOOST, blower) != null) {
                    continue;
                }
                took++;
                for (boolean large : new boolean[] {false, true}) {
                    Fitted made = id.endsWith("head") ? Blowers.sized(blower, large ? 96 : 45, Sizes.Balanced.GOOD)
                            : Blowers.cut(blower, cut(part(id).stat(large ? "large" : "small"), id.endsWith("screw") ? RotorCut.Lobes.FIVE_SEVEN : large ? RotorCut.Lobes.TWO : RotorCut.Lobes.FOUR, large ? 180 : 120, 8));
                    Build whole = Blowers.driven(build.with(PartSlot.BOOST, made), "crankpulley_billet", large ? 9.0 : 5.0, "blowerpulley_gritted", large ? 8.0 : 2.0, large ? "blowerbelt_race" : "blowerbelt_ribbed");
                    whole = id.endsWith("head") ? whole.with(PartSlot.CHARGE_PIPES, Turbos.sized(tight("chargepipe_steel"), 3.0)).with(PartSlot.INTERCOOLER, tight("intercooler_water")) : whole.without(PartSlot.CHARGE_PIPES).without(PartSlot.INTERCOOLER).without(PartSlot.BLOW_OFF);
                    Layout layout = Layout.of(frame, whole);
                    for (PartSlot slot : List.of(PartSlot.BOOST, PartSlot.CRANK_PULLEY, PartSlot.BLOWER_PULLEY, PartSlot.BLOWER_BELT)) {
                        List<Layout.Piece> pieces = layout.pieces(slot, whole.part(slot));
                        check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), id + "'s " + slot.id() + " on " + type.id());
                    }
                    BuildStats stats = new BuildStats(frame, whole);
                    check(helper, stats.canRun() && stats.engine.supercharger != null, type.id() + " runs with a " + id + ": " + stats.problems);
                }
            }
        }
        ReikoCars.LOGGER.info("Superchargers go on frames in {} ways", took);
        check(helper, took >= 40, "that many: " + took);
        helper.succeed();
    }

    /** The finished ones run, hold together, and stay what they are on a blueprint and as items. */
    @GameTest(template = EMPTY)
    public static void theFinishedBlownCarsHoldTogether(GameTestHelper helper) {
        check(helper, Examples.driven().size() == 4, "four of them");
        for (Examples.Wild each : Examples.driven()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            BlowerCurve curve = stats.engine.supercharger;
            check(helper, stats.canRun() && stats.problems.isEmpty() && curve != null, each.id() + ": " + stats.problems + ", " + key(BlowerText.trouble(each.build())));
            ReikoCars.LOGGER.info("{}: {} hp of {} without, {} psi ({} at a third of {}), takes {}, warm {}, well {}, belt {}, snout {}, spin {}, touches {}, knock {}", each.id(), Math.round(stats.horsepower),
                    Math.round(new BuildStats(frame, each.build().without(PartSlot.BLOWER_BELT)).horsepower), curve.most, curve.psiAt(stats.engine.redline / 3.0), stats.engine.redline, curve.takes, curve.warm, curve.well,
                    curve.pulls, curve.twists, curve.spin, curve.touches, stats.engine.knock);
            check(helper, stats.engine.risk() == null && stats.engine.knock < 1.0, each.id() + " is in no danger: " + stats.engine.risk() + ", " + stats.engine.knock);
            check(helper, curve.spin < 1.0 && curve.pulls < 1.0 && curve.twists < 1.0 && curve.touches < 1.0, each.id() + " holds together");
            check(helper, !each.build().has(PartSlot.HOOD) || Assembly.tooTall(frame, each.build(), each.build().part(PartSlot.HOOD)) <= 0.0F, each.id() + "'s hood shuts");
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 3 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s code, of " + plan.code().length() + " letters");
            check(helper, plan.build().get(PartSlot.BOOST).inside().equals(each.build().get(PartSlot.BOOST).inside()), each.id() + "'s plan has its rotors as they are");
            for (PartSlot slot : new PartSlot[] {PartSlot.BOOST, PartSlot.CRANK_PULLEY, PartSlot.BLOWER_PULLEY, PartSlot.BLOWER_BELT}) {
                Fitted fitted = each.build().get(slot);
                check(helper, CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts()).equals(fitted), each.id() + "'s " + slot.id() + " comes off as it was");
            }
        }
        check(helper, Engines.slots(part("blowercase_big")).size() == 6, "six places in a big one");
        helper.succeed();
    }
}
