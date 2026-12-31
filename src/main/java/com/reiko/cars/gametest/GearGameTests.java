package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;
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
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.gears.DrivelineWear;
import com.reiko.cars.gears.GearCutting;
import com.reiko.cars.gears.GearTrain;
import com.reiko.cars.gears.Teeth;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Gearboxes, drivelines and axles built up by hand: how they go together, what cutting their gears does, and what they don't take. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class GearGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BENCH = new BlockPos(4, 1, 4);

    private GearGameTests() {
    }

    // ---------------------------------------------------------------- help

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    private static ItemStack item(String id) {
        return new ItemStack(ModItems.customPart(part(id)));
    }

    private static List<CustomPart> cases() {
        return CustomParts.ALL.stream().filter(CustomPart::isCase).toList();
    }

    private static Fitted built(String id, String... parts) {
        return Cases.with(part(id), Grade.STOCK, Arrays.stream(parts).map(GearGameTests::part).toArray(CustomPart[]::new));
    }

    private static EngineStandBlockEntity stand(GameTestHelper helper) {
        helper.setBlock(BENCH, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
        return (EngineStandBlockEntity) helper.getBlockEntity(BENCH);
    }

    private static Build midsize() {
        return Examples.of(CarType.MIDSIZE_FRAME);
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), build);
    }

    /** A Midsize with {@code box} in it. */
    private static BuildStats with(Fitted box) {
        return stats(midsize().with(PartSlot.TRANSMISSION, box));
    }

    private static CustomCar car(GameTestHelper helper, ServerPlayer player, UnaryOperator<Build> change) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        car.setBuild(change.apply(midsize()));
        car.setOwner(player);
        car.setFuel(1.0E9);
        car.setCharge(1.0F);
        car.setCondition(CarCondition.NEW);
        giveKey(player, car);
        player.startRiding(car, true);
        return car;
    }

    private static int worn(CustomCar car, PartSlot slot) {
        return car.build().get(PartSlot.TRANSMISSION).inside().get(slot).setting();
    }

    // ---------------------------------------------------------------- putting them together

    /** Every case there is, built up on a stand a part at a time in any order that works, put in a car, and taken to bits. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyGearboxBuildsByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            EngineStandBlockEntity stand = stand(helper);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            ItemStack wrench = new ItemStack(ModItems.CAR_WRENCH.get());
            check(helper, cases().size() == 46, "five gearboxes, four drivelines, three axles, three turbos, four superchargers, five carburetors, five injections, four pumps, three nitrous bottles, four stages, three radiators and three water pumps: " + cases().size());
            for (CustomPart part : cases()) {
                Fitted wanted = Engines.stock(part, Grade.STOCK);
                check(helper, stand.refusal(item(part.id())) == null, "the stand takes a " + part.id());
                stand.put(item(part.id()));
                check(helper, !Engines.isFinished(stand.engine()) && !Engines.problems(stand.engine()).isEmpty(), "a bare " + part.id());
                List<PartSlot> left = new ArrayList<>(Engines.slots(part));
                left.removeIf(NitrousSystems::isExtra); // (a bottle does without a warmer)
                while (!left.isEmpty()) {
                    int before = left.size();
                    for (PartSlot slot : List.copyOf(left)) {
                        ItemStack stack = CustomPartItem.stack(wanted.inside().get(slot));
                        String name = part.id() + ": " + slot.id();
                        if (stand.refusal(slot, CustomPartItem.fitted(stack, 0)) == null) {
                            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                            check(helper, Assembly.fit(player, stand, stack, slot), name + " goes in");
                            player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
                            for (int i = 0; i < slot.kind.bolts; i++) {
                                check(helper, Assembly.tighten(player, stand, slot), name + " takes the wrench");
                            }
                            check(helper, stand.engine().inside().get(slot).isTight(), name + " is tight");
                            left.remove(slot);
                        }
                    }
                    check(helper, left.size() < before, part.id() + ": stuck with " + left);
                }
                check(helper, Engines.isFinished(stand.engine()) && stand.engine().inside().equals(wanted.inside()), part.id() + " is what was built");
                Fitted done = stand.engine();
                ItemStack off = stand.take();
                check(helper, CustomPartItem.isBuilt(off) && CustomPartItem.fitted(off, done.bolts()).equals(done), part.id() + " comes off the stand as it was");
                PartSlot where = PartSlot.of(part.kind()).getFirst();
                Build car = where == PartSlot.BOOST ? midsize().with(PartSlot.CHARGE_PIPES, Fitted.tight(part("chargepipe_steel"))) : midsize();
                check(helper, stats(car.with(where, done)).canRun(), "a car runs with a " + part.id() + ": " + stats(car.with(where, done)).problems);
                stand.put(off);
                for (int round = 0; round < 14 && !stand.engine().inside().isEmpty(); round++) {
                    for (PartSlot slot : List.copyOf(stand.engine().inside().slots())) {
                        for (int i = 0; i < 9 && stand.engine().inside().has(slot) && stand.stuck(slot) == null; i++) {
                            Assembly.loosen(player, stand, slot);
                        }
                    }
                }
                check(helper, stand.engine().inside().isEmpty(), part.id() + " comes apart: " + stand.engine().inside());
                stand.take();
                player.getInventory().clearContent();
            }
            check(helper, earned(player, "box_of_cogs") && earned(player, "all_the_way_back"), "it's an achievement");
            check(helper, !earned(player, "block_party"), "but it's no engine");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What goes in what, and in what order. */
    @GameTest(template = EMPTY)
    public static void gearPartsKnowTheirPlace(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            EngineStandBlockEntity stand = stand(helper);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            check(helper, stand.refusal(item("transmission_manual5")) != null, "there's no getting into one that comes in one piece");
            stand.put(item("gearcase_4"));
            check(helper, !Assembly.fit(player, stand, item("gearshafts_forged"), PartSlot.GEAR_SHAFTS), "no shafts with no bearings");
            check(helper, !Assembly.fit(player, stand, item("crank_cast"), PartSlot.CRANKSHAFT), "a crank's an engine's");
            check(helper, !Assembly.fit(player, stand, item("carrier_open"), PartSlot.CARRIER), "a carrier's an axle's");
            check(helper, Assembly.fit(player, stand, item("gearbearings_ball"), PartSlot.GEAR_BEARINGS) && Assembly.fit(player, stand, item("gearshafts_forged"), PartSlot.GEAR_SHAFTS), "bearings, then shafts");
            check(helper, !Assembly.fit(player, stand, item("gear_helical"), PartSlot.GEAR_5), "there's no fifth in a four-speed");
            check(helper, Cases.slotFor(stand.engine(), part("gear_helical")) == PartSlot.GEAR_1, "first gear goes in first");
            check(helper, Assembly.fit(player, stand, item("gear_helical"), PartSlot.GEAR_1) && Cases.slotFor(stand.engine(), part("gear_helical")) == PartSlot.GEAR_2, "then second");
            check(helper, Assembly.fit(player, stand, item("gearcover_stamped"), PartSlot.GEAR_COVER), "the lid goes on without the rest");
            check(helper, !Assembly.fit(player, stand, item("gear_helical"), PartSlot.GEAR_2), "but then there's no getting in");
            check(helper, !Assembly.fit(player, stand, item("pressureplate_stock"), PartSlot.PRESSURE_PLATE) && Assembly.fit(player, stand, item("clutch_organic"), PartSlot.CLUTCH)
                    && Assembly.fit(player, stand, item("pressureplate_stock"), PartSlot.PRESSURE_PLATE), "a plate goes over its disc");
            check(helper, stand.stuck(PartSlot.CLUTCH) != null, "and holds it there");
            Fitted half = stand.engine();
            stand.take();
            stand.put(item("driveline_rear"));
            check(helper, !Assembly.fit(player, stand, item("transfer_gear"), PartSlot.TRANSFER_CASE), "two driven wheels want no transfer case");
            stand.take();
            stand.put(item("block_v8"));
            check(helper, !Assembly.fit(player, stand, item("gear_helical"), PartSlot.GEAR_1) && !Assembly.fit(player, stand, item("clutch_organic"), PartSlot.CLUTCH), "nothing of a gearbox goes in an engine");
            stand.take();

            FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
            Build open = midsize().without(PartSlot.TRANSMISSION);
            check(helper, Assembly.refusal(frame, open, PartSlot.TRANSMISSION, half) != null, "half a gearbox won't go in a car");
            check(helper, Assembly.refusal(frame, open, PartSlot.TRANSMISSION, Fitted.tight(part("clutch_organic"))) != null, "nor does a clutch by itself");
            // It does without a gear or two, but not without any, nor without anything else.
            Fitted whole = built("gearcase_5");
            Fitted gappy = whole.withInside(whole.inside().without(PartSlot.GEAR_2).without(PartSlot.GEAR_4));
            Fitted empty = gappy.withInside(gappy.inside().without(PartSlot.GEAR_1).without(PartSlot.GEAR_3).without(PartSlot.GEAR_5));
            check(helper, with(gappy).canRun(), "two gears short, it still goes");
            check(helper, !with(empty).canRun(), "with none it doesn't");
            for (PartSlot slot : Cases.slots(whole.part())) {
                check(helper, slot.kind == PartKind.GEAR_PAIR || !with(whole.withInside(whole.inside().without(slot))).canRun(), "nor without " + slot.id());
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Every part has a shape in every case it goes in, whatever its gears are cut to; and so does every case in every car's frame. */
    @GameTest(template = EMPTY)
    public static void everyGearboxPartHasAShape(GameTestHelper helper) {
        for (CustomPart block : cases()) {
            Layout layout = Layout.of(Fitted.tight(block));
            for (PartSlot slot : Cases.slots(block)) {
                for (CustomPart part : CustomParts.ALL) {
                    if (part.kind() != slot.kind) {
                        continue;
                    }
                    for (int teeth = Teeth.isGear(part) ? Teeth.fewest(part) : 0; teeth <= (Teeth.isGear(part) ? Teeth.most(part) : 0); teeth++) {
                        Fitted fitted = Fitted.tight(part).withSetting(teeth);
                        List<Layout.Piece> pieces = layout.pieces(slot, fitted);
                        check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), part.id() + " with " + teeth + " teeth has no shape as " + slot.id() + " of a " + block.id());
                    }
                }
            }
            for (CarType type : CarType.values()) {
                if (type.isCustom() && !type.isBike()) {
                    FrameKind frame = FrameKind.of(type);
                    PartSlot slot = PartSlot.of(block.kind()).getFirst();
                    if (Assembly.refusal(frame, Examples.of(type).without(slot), slot, Engines.stock(block, Grade.STOCK)) == null) {
                        check(helper, !Layout.of(frame, Examples.of(type)).pieces(slot, Engines.stock(block, Grade.STOCK)).isEmpty(), block.id() + " has no shape in a " + type.id());
                    }
                }
            }
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- what the gears do

    /** A lower gear pulls harder and a taller one goes faster, and the axle's does that to all of them. */
    @GameTest(template = EMPTY)
    public static void cutGearsChangeTheCar(GameTestHelper helper) {
        CustomPart pair = part("gear_helical");
        near(helper, Teeth.ratio(pair, 20), 2.0, "20 teeth on 40");
        near(helper, Teeth.ratio(part("ringpinion_helical"), 10), 4.1, "10 teeth on 41");
        BuildStats plain = with(Fitted.tight(part("transmission_manual5")));
        BuildStats stock = with(built("gearcase_5"));
        check(helper, Math.abs(stock.topSpeed / plain.topSpeed - 1.0) < 0.06 && Math.abs(stock.acceleration / plain.acceleration - 1.0) < 0.08,
                "one built with stock parts is much the same as the one-piece one: " + stock.topSpeed + " and " + plain.topSpeed + ", " + stock.acceleration + " and " + plain.acceleration);
        check(helper, stock.tops.length == 5 && stock.gears == 5, "it has five gears");
        for (int i = 1; i < 5; i++) {
            check(helper, stock.tops[i] > stock.tops[i - 1], "each faster than the last: " + Arrays.toString(stock.tops));
        }
        BuildStats low = with(Cases.cut(built("gearcase_5"), 12, 14, 16, 18, 20));
        BuildStats tall = with(Cases.cut(built("gearcase_5"), 18, 24, 29, 33, 37));
        check(helper, low.gearSpeed < stock.gearSpeed && tall.gearSpeed > stock.gearSpeed, "what it's geared for: " + low.gearSpeed + ", " + stock.gearSpeed + ", " + tall.gearSpeed);
        check(helper, low.topSpeed < stock.topSpeed && low.acceleration > tall.acceleration, "short gears get away, and run out: " + low.acceleration + " and " + tall.acceleration + ", " + low.topSpeed + " and " + stock.topSpeed + " of " + stock.powerSpeed);
        check(helper, tall.topSpeed <= tall.powerSpeed + 1.0E-9, "no gear makes it faster than its power does");
        check(helper, tall.fuelPerBlock < low.fuelPerBlock, "a long top gear saves fuel: " + tall.fuelPerBlock + " and " + low.fuelPerBlock);

        // The axle's gears do it to every one of them.
        Build geared = midsize().with(PartSlot.TRANSMISSION, built("gearcase_5"));
        BuildStats eight = stats(geared.with(PartSlot.DIFFERENTIAL, Cases.cut(built("axlehousing_iron"), 8)));
        BuildStats fourteen = stats(geared.with(PartSlot.DIFFERENTIAL, Cases.cut(built("axlehousing_iron"), 14)));
        for (int i = 0; i < 5; i++) {
            near(helper, fourteen.tops[i] / eight.tops[i], 14.0 / 8.0, "gear " + (i + 1) + " with fourteen teeth against eight");
        }
        check(helper, eight.acceleration > fourteen.acceleration, "and the short one pulls harder: " + eight.acceleration + " and " + fourteen.acceleration);
        BuildStats autoShort = stats(midsize().with(PartSlot.DIFFERENTIAL, Cases.cut(built("axlehousing_iron"), 8)));
        BuildStats autoTall = stats(midsize().with(PartSlot.DIFFERENTIAL, Cases.cut(built("axlehousing_iron"), 14)));
        check(helper, autoShort.gearSpeed < autoTall.gearSpeed && autoShort.acceleration > autoTall.acceleration, "behind a box in one piece too");
        helper.succeed();
    }

    /** A driver goes through the gears that are there, at the speeds they're cut for. */
    @GameTest(template = EMPTY)
    public static void theStickFindsTheGearsThereAre(GameTestHelper helper) {
        Fitted whole = Cases.cut(built("gearcase_5"), 15, 20, 25, 30, 36);
        Fitted gappy = whole.withInside(whole.inside().without(PartSlot.GEAR_2).without(PartSlot.GEAR_4));
        BuildStats stats = with(gappy);
        check(helper, stats.tops[1] == 0.0 && stats.tops[3] == 0.0 && stats.tops[0] > 0.0, "two that aren't there: " + Arrays.toString(stats.tops));
        Gearbox box = new Gearbox();
        box.fit(stats.box);
        box.use(Gearbox.Mode.STICK, 0.0, 1.0);
        check(helper, box.has(1) && !box.has(2) && box.has(3) && !box.has(4) && box.has(5), "first, third and fifth");
        List<Integer> seen = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            box.shift(true, 0.001, 1.0, 0.5);
            seen.add(box.gear());
        }
        check(helper, seen.equals(List.of(1, 3, 5, 5)), "up through them: " + seen);
        near(helper, box.speedIn(3, stats.gearSpeed), stats.tops[2], "third goes as fast as it's cut to");
        near(helper, box.speedIn(5, stats.gearSpeed), stats.tops[4], "and fifth");
        box.shift(false, stats.tops[2] * 0.9, stats.gearSpeed, 0.5);
        check(helper, box.gear() == 3, "down past fourth: " + box.gear());
        box.shift(false, stats.tops[2] * 0.9, stats.gearSpeed, 0.5);
        check(helper, box.gear() == 3, "it won't go into first at that speed: " + box.gear());

        // Dog rings go in without the clutch, on the move; synchros don't.
        for (String rings : new String[] {"synchro_dog", "synchro_brass"}) {
            Gearbox byFoot = new Gearbox();
            BuildStats fitted = with(built("gearcase_6", rings));
            byFoot.fit(fitted.box);
            byFoot.use(Gearbox.Mode.CLUTCH, fitted.tops[1] * 0.8, fitted.gearSpeed);
            int was = byFoot.gear();
            byFoot.shift(true, fitted.tops[1] * 0.8, fitted.gearSpeed, 0.5);
            check(helper, was > 0 && (byFoot.gear() == was + 1) == rings.equals("synchro_dog"), rings + " without the clutch: " + was + " to " + byFoot.gear());
        }

        // The highest gears there are get to everybody else in one piece, clutch and all.
        Gearbox many = new Gearbox();
        many.fit(13, false, 0.0);
        many.use(Gearbox.Mode.CLUTCH, 0.0, 1.0);
        Gearbox seenBy = new Gearbox();
        seenBy.fit(13, false, 0.0);
        many.use(Gearbox.Mode.STICK, 0.0, 1.0);
        for (int gear = 1; gear <= 13; gear++) {
            many.shift(true, 0.0, 1.0, 0.5);
            for (int i = 0; i < 6; i++) {
                many.drive(0.0, new Gearbox.Feet(false, false, false, false), new Gearbox.Car(0.01, 0.04, 0.9, 1.0, 1.0, 1.0, 0.12, 1.0, revs -> 1.0), true);
            }
            seenBy.unpack(many.pack());
            check(helper, many.gear() == gear && seenBy.gear() == gear && seenBy.isClutchIn() == many.isClutchIn() && seenBy.mode() == Gearbox.Mode.STICK, "gear " + gear + " is seen as " + seenBy.gear());
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- what they don't take

    /** A clutch only holds so much: the rest is slip, which wears it, and then it holds less. */
    @GameTest(template = EMPTY)
    public static void clutchesSlipAndWear(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            UnaryOperator<Build> strong = build -> build.with(PartSlot.ENGINE, Fitted.tight(part("engine_v8"))).with(PartSlot.BOOST, Fitted.tight(part("supercharger_roots")));
            BuildStats soft = stats(strong.apply(midsize()).with(PartSlot.TRANSMISSION, built("gearcase_6", "clutch_organic")));
            BuildStats hard = stats(strong.apply(midsize()).with(PartSlot.TRANSMISSION, built("gearcase_6", "clutch_twin", "pressureplate_race")));
            check(helper, soft.horsepower > soft.train.clutch && soft.limitedBy == PartSlot.CLUTCH, "too much for it: " + soft.horsepower + " through " + soft.train.clutch + ", " + soft.limitedBy);
            check(helper, soft.box.slips() > 0.0 && hard.box.slips() == 0.0 && hard.limitedBy != PartSlot.CLUTCH, "the other holds: " + hard.train.clutch);
            check(helper, hard.wheelPower > soft.wheelPower * 1.05, "and more gets to the wheels: " + hard.wheelPower + " and " + soft.wheelPower);
            check(helper, hard.box.grabs() > soft.box.grabs(), "but it grabs");
            Fitted box = built("gearcase_6", "clutch_organic");
            BuildStats worn = with(box.withInside(box.inside().with(PartSlot.CLUTCH, box.inside().get(PartSlot.CLUTCH).withSetting(100))));
            near(helper, worn.train.clutch, with(box).train.clutch * 0.5, "one that's worn right down holds half");

            CustomCar car = car(helper, player, build -> build.with(PartSlot.TRANSMISSION, built("gearcase_6")));
            DrivelineWear wear = new DrivelineWear(car);
            for (int i = 0; i < 40; i++) {
                wear.on(Gearbox.Event.SPUN);
                wear.on(Gearbox.Event.GROUND);
            }
            int clutch = worn(car, PartSlot.CLUTCH);
            int synchros = worn(car, PartSlot.SYNCHROS);
            check(helper, clutch > 20 && clutch < 80, "dropping it wears it: " + clutch);
            check(helper, synchros > 60 && car.stats().balky > 0.0, "and grinding wears the synchros, until gears don't always go in: " + synchros + ", " + car.stats().balky);
            for (int i = 0; i < 400; i++) {
                wear.on(Gearbox.Event.SPUN);
            }
            check(helper, worn(car, PartSlot.CLUTCH) == 100 && car.stats().canRun(), "worn out, it's still a clutch");
            // One in one piece never knows about any of it.
            car.setBuild(midsize());
            Build before = car.build();
            for (int i = 0; i < 50; i++) {
                wear.on(Gearbox.Event.SPUN);
                wear.on(Gearbox.Event.DROPPED);
                check(helper, !wear.strain(100.0, 100.0), "nothing to break");
            }
            check(helper, car.build().equals(before), "nothing happens to one that isn't built up");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's asked for more than it takes breaks: a gear's only one gear gone, but without a driveshaft there's no going anywhere. */
    @GameTest(template = EMPTY)
    public static void weakPartsBreak(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        boolean breaks = CarsConfig.get(CarsConfig.DRIVELINE_FAILURES);
        Runnable done = () -> {
            CarsConfig.DRIVELINE_FAILURES.set(breaks);
            leave(helper, player);
        };
        run(helper, done, () -> {
            CarsConfig.DRIVELINE_FAILURES.set(true);
            // Strong all through, but for the gears.
            Fitted box = built("gearcase_dog", "gear_helical", "synchro_dog", "gearbearings_ceramic", "gearshafts_billet", "clutch_twin", "pressureplate_race");
            Fitted line = built("driveline_rear", "propshaft_chromoly", "joints_heavy");
            CustomCar car = car(helper, player, build -> build.with(PartSlot.TRANSMISSION, box).with(PartSlot.DRIVETRAIN, line));
            GearTrain.Load worst = car.stats().train.hardest(300.0, car.stats().train.ratios()[0], 1);
            check(helper, worst != null && worst.slot() == PartSlot.GEAR_1 && worst.in() == PartSlot.TRANSMISSION, "first gear's the weak one: " + worst);
            DrivelineWear wear = new DrivelineWear(car);
            check(helper, !wear.strain(0.1, 1000.0), "taken gently, it lasts for ever");
            CarsConfig.DRIVELINE_FAILURES.set(false);
            check(helper, !wear.strain(10.0, 1000.0), "and where they're set never to break, they don't");
            CarsConfig.DRIVELINE_FAILURES.set(true);
            int gears = (int) Arrays.stream(car.stats().tops).filter(top -> top > 0.0).count();
            wear.tick(0.2, true);
            check(helper, wear.strain(10.0, 1000.0), "worked ten times too hard, something goes");
            check(helper, Arrays.stream(car.stats().tops).filter(top -> top > 0.0).count() == gears - 1 && car.stats().canRun(), "a gear, and it goes on without: " + Arrays.toString(car.stats().tops));
            check(helper, earned(player, "missing_teeth"), "it's an achievement, of a sort");
            check(helper, car.log().book().lines().stream().anyMatch(entry -> entry.kind() == Logbook.Kind.BROKE), "it's in the logbook");

            // And strong but for the shaft.
            car.setBuild(midsize().with(PartSlot.TRANSMISSION, built("gearcase_heavy", "gear_straight", "gearbearings_ceramic", "gearshafts_billet", "clutch_twin", "pressureplate_race"))
                    .with(PartSlot.DRIVETRAIN, built("driveline_rear", "propshaft_steel", "joints_heavy")));
            check(helper, wear.strain(10.0, 1000.0) && !car.build().get(PartSlot.DRIVETRAIN).inside().has(PartSlot.PROP_SHAFT), "the shaft snaps: " + car.build().get(PartSlot.DRIVETRAIN).inside());
            check(helper, !car.stats().canRun() && earned(player, "it_just_snapped"), "and that's as far as it goes");

            // A better clutch is what it takes: one that slips saves everything behind it.
            BuildStats slips = with(built("gearcase_5"));
            BuildStats holds = with(built("gearcase_5", "clutch_twin", "pressureplate_race"));
            check(helper, slips.train.hardest(2000.0, 3.0, 1).load() < holds.train.hardest(2000.0, 3.0, 1).load() * 0.5, "a slipping clutch is a kind one");
            car.discard();
        });
        done.run();
        helper.succeed();
    }

    // ---------------------------------------------------------------- the Gear Cutter

    /** An ingot a cut, one gear at a time, and only as many teeth as there's room for. */
    @GameTest(template = EMPTY)
    public static void theGearCutterCutsGears(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(BENCH, ModBlocks.GEAR_CUTTER.get().defaultBlockState());
            BlockPos at = helper.absolutePos(BENCH);
            player.moveTo(Vec3.atBottomCenterOf(at.south()));
            ItemStack gears = item("gear_helical");
            gears.setCount(2);
            player.setItemInHand(InteractionHand.MAIN_HAND, gears);
            GearCutting.cut(player, at, 20);
            check(helper, player.getMainHandItem().getCount() == 2 && GearCutting.teeth(player.getMainHandItem()) == 0, "not without iron");
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 3));
            GearCutting.cut(player, at, 11);
            GearCutting.cut(player, at, 39);
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 3, "nor to nonsense");
            GearCutting.cut(player, at, 20);
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 2 && player.getMainHandItem().getCount() == 1 && GearCutting.teeth(player.getMainHandItem()) == 0, "one of them, for one ingot");
            ItemStack cut = player.getInventory().items.stream().filter(stack -> GearCutting.teeth(stack) == 20).findFirst().orElse(ItemStack.EMPTY);
            check(helper, cut.getCount() == 1 && CustomPartItem.fitted(cut, 0).setting() == 20, "with twenty teeth");
            check(helper, earned(player, "a_cut_above") && !earned(player, "final_say"), "their own gear");
            player.setItemInHand(InteractionHand.MAIN_HAND, item("ringpinion_race"));
            GearCutting.cut(player, at, 18);
            check(helper, GearCutting.teeth(player.getMainHandItem()) == 0, "a pinion's never that big");
            GearCutting.cut(player, at, 9);
            check(helper, GearCutting.teeth(player.getMainHandItem()) == 9 && player.getInventory().countItem(Items.IRON_INGOT) == 1 && earned(player, "final_say"), "nine's all right");
            GearCutting.cut(player, at, 9);
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1, "the same again costs nothing");
            player.setItemInHand(InteractionHand.MAIN_HAND, item("clutch_organic"));
            GearCutting.cut(player, at, 20);
            check(helper, GearCutting.teeth(player.getMainHandItem()) == 0 && player.getInventory().countItem(Items.IRON_INGOT) == 1, "a clutch has no teeth");
            player.setItemInHand(InteractionHand.MAIN_HAND, item("gear_wide"));
            player.moveTo(Vec3.atBottomCenterOf(at.south(12)));
            GearCutting.cut(player, at, 20);
            check(helper, GearCutting.teeth(player.getMainHandItem()) == 0, "not from over there");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- the lot

    /** The finished cars with gearboxes of their own run, hold together, and don't knock. */
    @GameTest(template = EMPTY)
    public static void theFinishedCarsHoldTogether(GameTestHelper helper) {
        check(helper, Examples.geared().size() == 3, "three of them");
        for (Examples.Wild each : Examples.geared()) {
            BuildStats stats = new BuildStats(FrameKind.of(each.type()), each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + ": " + stats.problems);
            check(helper, stats.engine.risk() == null && stats.engine.knock < 1.0, each.id() + " is in no danger: " + stats.engine.risk() + ", " + stats.engine.knock);
            check(helper, stats.box.slips() == 0.0, each.id() + "'s clutch holds: " + stats.train.clutch + " for " + stats.horsepower);
            double[] ratios = stats.train.ratios();
            for (int gear = 1; gear <= ratios.length; gear++) {
                GearTrain.Load worst = stats.train.hardest(stats.horsepower, ratios[gear - 1], gear);
                check(helper, worst != null && worst.load() < 1.0, each.id() + " in gear " + gear + ": " + worst);
            }
            // On a blueprint, as good as new, but as it was set; and that as a code.
            Fitted box = each.build().get(PartSlot.TRANSMISSION);
            Fitted computer = each.build().get(PartSlot.ENGINE_COMPUTER);
            Build driven = each.build().with(PartSlot.TRANSMISSION, box.withInside(box.inside().with(PartSlot.CLUTCH, box.inside().get(PartSlot.CLUTCH).withSetting(60))))
                    .with(PartSlot.ENGINE_COMPUTER, computer.withTune(computer.tune().withHeard(77L)));
            Blueprint plan = new Blueprint("", "", each.type(), driven, 0xFF0000, Livery.PLAIN);
            check(helper, plan.build().get(PartSlot.TRANSMISSION).inside().equals(box.inside()) && plan.build().get(PartSlot.ENGINE_COMPUTER).tune().equals(computer.tune()), each.id() + "'s plan is of it as it was");
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 3 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s code, of " + plan.code().length() + " letters");
            // As an item, and back: every tooth, wire and degree of it.
            for (PartSlot slot : new PartSlot[] {PartSlot.TRANSMISSION, PartSlot.DRIVETRAIN, PartSlot.DIFFERENTIAL, PartSlot.ENGINE_COMPUTER}) {
                Fitted fitted = each.build().get(slot);
                check(helper, CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts()).equals(fitted), each.id() + "'s " + slot.id() + " comes off as it was");
            }
        }
        helper.succeed();
    }
}
