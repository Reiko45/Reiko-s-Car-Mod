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
import com.reiko.cars.nitrous.BottleShape;
import com.reiko.cars.nitrous.LineSize;
import com.reiko.cars.nitrous.NitrousBenching;
import com.reiko.cars.nitrous.NitrousKit;
import com.reiko.cars.nitrous.NitrousSpec;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.nitrous.NitrousText;
import com.reiko.cars.nitrous.ProofTest;
import com.reiko.cars.nitrous.ShotPlan;
import com.reiko.cars.nitrous.Spraying;
import com.reiko.cars.nitrous.StageJets;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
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

/** Nitrous built up by hand: how it goes together, what the size of everything does, what it does to a car, and what it does to an engine that wasn't ready for it. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class NitrousGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BENCH = new BlockPos(4, 1, 4);
    private static final CarType MID = CarType.MIDSIZE_FRAME;

    private NitrousGameTests() {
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
        return Cases.with(part(body), Grade.STOCK, Arrays.stream(parts).map(NitrousGameTests::part).toArray(CustomPart[]::new));
    }

    private static boolean about(double is, double wants, double within) {
        return Math.abs(is - wants) <= within;
    }

    /** A midsize with a strong V8 in it that somebody's built, and nitrous to match: bottles, lines, a controller, and a stage that sprays that much. */
    private static Build sprayed(double horsepower, Fitted... more) {
        Fitted engine = Engines.with(part("block_v8"), Grade.RACE, part("crank_forged"), part("rods_forged"), part("pistons_forged"), part("gasket_copper"));
        Build build = Examples.of(MID).without(PartSlot.HOOD).with(PartSlot.ENGINE, engine).with(PartSlot.INTAKE, tight("intake_cold_air")).with(PartSlot.FUEL_PUMP, tight("pump_high_flow"))
                .with(PartSlot.TRANSMISSION, tight("transmission_heavy")).with(PartSlot.NITROUS, built("nosbottle_steel", "bottlevalve_highflow"))
                .with(PartSlot.NITROUS_LINES, tight("nosline_braided").withSetting(LineSize.forPower(400))).with(PartSlot.NITROUS_CONTROLLER, tight("noscontrol_button"));
        build = build.with(PartSlot.NITROUS_STAGE_1, NitrousSystems.jetted(built("nosstage_plate", "nossolenoid_race", "gassolenoid_race"), build, horsepower));
        for (Fitted each : more) {
            build = build.with(PartSlot.of(each.part().kind()).getFirst(), each);
        }
        return build;
    }

    private static BuildStats stats(Build build) {
        return new BuildStats(FrameKind.of(MID), build);
    }

    private static boolean says(BuildStats stats, String what) {
        return stats.lines().stream().anyMatch(line -> line.getContents() instanceof TranslatableContents words && words.getKey().equals("custom.reikocars.nitrous." + what));
    }

    private static CustomCar car(GameTestHelper helper, ServerPlayer player, Build build) {
        CustomCar car = CustomCarGameTests.car(helper, MID);
        car.setBuild(build);
        car.setOwner(player);
        car.setFuel(1.0E9);
        car.setCharge(1.0F);
        car.setNitrous(1.0F);
        car.setCondition(CarCondition.NEW);
        car.spraying().setDegrees(NitrousSpec.RIGHT);
        giveKey(player, car);
        return car;
    }

    private static String refused(CarType type, Build build, PartSlot slot, Fitted fitted) {
        var no = Assembly.refusal(FrameKind.of(type), build, slot, fitted);
        return no == null ? "" : no.getContents() instanceof TranslatableContents words ? words.getKey() : no.getString();
    }

    /** That many ticks of what its nitrous does on the road, going {@code speed}. */
    private static void drive(CustomCar car, int ticks, double speed) {
        int was = car.tickCount;
        for (int i = 0; i < ticks; i++) {
            car.tickCount = i;
            car.spraying().tick(speed, true);
        }
        car.tickCount = was;
    }

    /** Whether {@code setting} on {@code config} makes a difference to what {@code work} does. */
    private static void without(Runnable work) {
        boolean was = CarsConfig.NITROUS_FAILURES.get();
        CarsConfig.NITROUS_FAILURES.set(false);
        try {
            work.run();
        } finally {
            CarsConfig.NITROUS_FAILURES.set(was);
        }
    }

    // ---------------------------------------------------------------- putting it together

    /** What goes in a bottle and in a stage, and in what order; and then what a car says to it. */
    @GameTest(template = EMPTY)
    public static void nitrousGoesTogetherOnAStand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            helper.setBlock(BENCH, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(BENCH);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            check(helper, stand.refusal(item("nitrous_single")) != null, "there's no getting into a kit");
            stand.put(item("nosbottle_aluminum"));
            Fitted loose = stand.engine();
            check(helper, !Assembly.fit(player, stand, item("bottlevalve_brass"), PartSlot.BOTTLE_VALVE), "no valve with nothing hanging from it");
            check(helper, !Assembly.fit(player, stand, item("nossolenoid_big"), PartSlot.NITROUS_SOLENOID), "a solenoid isn't a bottle's");
            check(helper, Assembly.fit(player, stand, item("siphon_bent"), PartSlot.SIPHON) && Assembly.fit(player, stand, item("bottlevalve_highflow"), PartSlot.BOTTLE_VALVE), "a siphon, and a valve on it");
            check(helper, stand.stuck(PartSlot.SIPHON) != null, "and there's no getting the siphon out after that");
            wrench(player, stand);
            check(helper, NitrousSystems.isWhole(stand.engine()) && earned(player, "all_bottled_up"), "that's a bottle, even with nothing round it");
            check(helper, Assembly.fit(player, stand, item("bottlewarmer_blanket"), PartSlot.BOTTLE_WARMER), "and a blanket for the cold");
            stand.take();

            stand.put(item("nosstage_fogger"));
            check(helper, !Assembly.fit(player, stand, item("nosjets_brass"), PartSlot.STAGE_JETS), "jets go in last");
            check(helper, Assembly.fit(player, stand, item("nossolenoid_small"), PartSlot.NITROUS_SOLENOID) && Assembly.fit(player, stand, item("gassolenoid_brass"), PartSlot.STAGE_FUEL_SOLENOID)
                    && Assembly.fit(player, stand, item("nosjets_brass"), PartSlot.STAGE_JETS), "a blue one, a red one, and jets");
            wrench(player, stand);
            check(helper, NitrousSystems.isWhole(stand.engine()) && earned(player, "stage_presence"), "that's a stage");
            stand.take();
            stand.put(item("nosstage_dry"));
            check(helper, !Assembly.fit(player, stand, item("gassolenoid_brass"), PartSlot.STAGE_FUEL_SOLENOID), "a dry one has no fuel to turn on");
            stand.take();

            Build bare = sprayed(100).without(PartSlot.NITROUS).without(PartSlot.NITROUS_LINES).without(PartSlot.NITROUS_CONTROLLER).without(PartSlot.NITROUS_STAGE_1);
            check(helper, refused(MID, bare, PartSlot.NITROUS, loose).equals("custom.reikocars.case_unfinished"), "not in a car with nothing in it: " + refused(MID, bare, PartSlot.NITROUS, loose));
            check(helper, refused(MID, bare, PartSlot.NITROUS, tight("siphon_bent")).equals("custom.reikocars.goes_in_nitrous.bottle") && refused(MID, bare, PartSlot.NITROUS_STAGE_1, tight("nosjets_brass")).equals("custom.reikocars.goes_in_nitrous.stage"),
                    "those go in them: " + refused(MID, bare, PartSlot.NITROUS, tight("siphon_bent")));
            check(helper, refused(MID, bare, PartSlot.NITROUS, built("nosbottle_steel")).isEmpty() && refused(MID, bare, PartSlot.NITROUS, tight("nitrous_twin")).isEmpty(), "a whole one goes in, and so does a kit");
            check(helper, refused(MID, bare.with(PartSlot.NITROUS_LINES, tight("nosline_nylon")), PartSlot.NITROUS, tight("nitrous_twin")).equals("custom.reikocars.kit_has_its_own"), "but not a kit with lines of your own");
            check(helper, refused(MID, bare.with(PartSlot.NITROUS, tight("nitrous_single")), PartSlot.NITROUS_STAGE_1, built("nosstage_plate")).equals("custom.reikocars.not_on_a_kit"), "nor the other way round");

            // Diesels want it dry, carburetors want it wet, and a motor doesn't want any.
            Build diesel = bare.with(PartSlot.ENGINE, tight("engine_diesel_i4"));
            check(helper, refused(MID, diesel, PartSlot.NITROUS_STAGE_1, built("nosstage_fogger")).equals("custom.reikocars.diesels_go_dry") && refused(MID, diesel, PartSlot.NITROUS_STAGE_1, built("nosstage_dry")).isEmpty(), "a diesel");
            Build carbs = bare.with(PartSlot.INTAKE, tight("intake_carburetors"));
            check(helper, refused(MID, carbs, PartSlot.NITROUS_STAGE_1, built("nosstage_dry")).equals("custom.reikocars.dry_wants_injection") && refused(MID, carbs, PartSlot.NITROUS_STAGE_1, built("nosstage_plate")).isEmpty(), "carburetors");
            Build electric = Examples.electric("silent_runner").build();
            check(helper, refused(CarType.SPORT_FRAME, electric, PartSlot.NITROUS_STAGE_1, built("nosstage_dry")).equals("custom.reikocars.nothing_to_burn"), "a motor: " + refused(CarType.SPORT_FRAME, electric, PartSlot.NITROUS_STAGE_1, built("nosstage_dry")));
            for (CarType other : new CarType[] {CarType.CHOPPER_FRAME, CarType.KART_FRAME, CarType.ROW_CROP_FRAME}) {
                check(helper, !FrameKind.of(other).has(PartSlot.NITROUS_LINES) && !FrameKind.of(other).has(PartSlot.PURGE), "not on a " + other.id());
            }

            // Bottles as big as there's room for.
            FrameKind frame = FrameKind.of(MID);
            Fitted four = NitrousSystems.rolled(built("nosbottle_steel"), 4, 25, 88);
            Fitted long1 = NitrousSystems.rolled(built("nosbottle_steel"), 1, 10, 88);
            String wide = refused(MID, bare, PartSlot.NITROUS, four);
            check(helper, wide.equals("custom.reikocars.bottles_too_wide") || wide.equals("custom.reikocars.bottles_too_long"), "four of the biggest don't: " + wide);
            check(helper, BottleShape.of(long1).deep() <= BottleShape.room(frame)[1] == refused(MID, bare, PartSlot.NITROUS, long1).isEmpty(), "a long one if there's room for it: " + Arrays.toString(BottleShape.room(frame)));
        });
        leave(helper, player);
        helper.succeed();
    }

    private static void wrench(ServerPlayer player, EngineStandBlockEntity stand) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
        for (PartSlot slot : stand.engine().inside().slots()) {
            for (int bolt = 0; bolt < 9 && !stand.engine().inside().get(slot).isTight(); bolt++) {
                Assembly.tighten(player, stand, slot);
            }
        }
    }

    // ---------------------------------------------------------------- what the sizes do

    /** Bigger bottles hold more, bigger jets spray more, and everything on the way has to let it by. */
    @GameTest(template = EMPTY)
    public static void nitrousSizesMatter(GameTestHelper helper) {
        CustomPart steel = part("nosbottle_steel");
        BottleShape ordinary = BottleShape.of(0);
        BottleShape big = new BottleShape(2, BottleShape.widest(20), BottleShape.longest(60), BottleShape.Tested.GOOD);
        check(helper, about(ordinary.pounds(), 10.0, 1.0) && big.pounds() > ordinary.pounds() * 2.5 && big.mass(steel) > ordinary.mass(steel) * 2.0, "ten pounds, and " + big.pounds());
        check(helper, big.mass(part("nosbottle_carbon")) < big.mass(part("nosbottle_aluminum")) && big.mass(part("nosbottle_aluminum")) < big.mass(steel), "carbon's the lightest");
        check(helper, BottleShape.of(big.setting()).equals(big), "it stays that size: " + BottleShape.of(big.setting()));
        for (int horsepower : new int[] {50, 100, 200, 300}) {
            BuildStats stats = stats(sprayed(horsepower));
            NitrousSpec.Shot shot = stats.spray.all(StageJets.PSI);
            check(helper, about(shot.horsepower(), horsepower, horsepower * 0.12) && Math.abs(shot.rich()) < 2.6 && shot.limit() == null, "jets for " + horsepower + " hp spray " + shot);
        }
        NitrousSpec spec = stats(sprayed(200)).spray;
        check(helper, about(NitrousSpec.psi(NitrousSpec.RIGHT), StageJets.PSI, 20.0) && about(NitrousSpec.degrees(NitrousSpec.psi(41.0)), 41.0, 0.01), "at 32 degrees it's " + NitrousSpec.psi(NitrousSpec.RIGHT));
        NitrousSpec.Shot cold = spec.all(NitrousSpec.psi(8.0));
        NitrousSpec.Shot right = spec.all(StageJets.PSI);
        NitrousSpec.Shot hot = spec.all(NitrousSpec.psi(50.0));
        check(helper, cold.horsepower() < right.horsepower() * 0.85 && cold.rich() > right.rich() + 2.0 && hot.rich() < right.rich() - 2.0, "cold is weak and rich, and hot is lean: " + cold + ", " + right + ", " + hot);
        check(helper, about(spec.lasts(right), spec.pounds * NitrousSpec.LASTS / right.uses(), 0.01) && spec.lasts(right) > 5.0 && spec.lasts(right) < 12.0, "ten pounds of 200 hp are gone in " + spec.lasts(right));

        // Whatever's too small says so.
        check(helper, says(stats(sprayed(200, tight("nosline_braided").withSetting(1))), "limit.lines") , "a thin line: " + stats(sprayed(200, tight("nosline_braided").withSetting(1))).spray.all(StageJets.PSI));
        check(helper, says(stats(sprayed(300, built("nosbottle_steel"))), "adds") && stats(sprayed(370, built("nosbottle_steel"))).spray.all(StageJets.PSI).limit() == NitrousSpec.Limit.VALVE, "a brass valve lets by 300");
        Build plate = sprayed(300);
        Fitted stage = plate.get(PartSlot.NITROUS_STAGE_1);
        Build small = plate.with(PartSlot.NITROUS_STAGE_1, stage.withInside(stage.inside().with(PartSlot.NITROUS_SOLENOID, tight("nossolenoid_small"))));
        check(helper, stats(small).spray.all(StageJets.PSI).limit() == NitrousSpec.Limit.SOLENOID && stats(small).spray.all(StageJets.PSI).horsepower() < 200.0 && says(stats(small), "limit.solenoid"), "a small solenoid: " + stats(small).spray.all(StageJets.PSI));
        StageJets jets = StageJets.of(stage.inside().get(PartSlot.STAGE_JETS).setting());
        Build lean = plate.with(PartSlot.NITROUS_STAGE_1, stage.withInside(stage.inside().with(PartSlot.STAGE_JETS, tight("nosjets_brass").withSetting(new StageJets(jets.nitrous(), jets.fuel() * 2 / 3).setting()))));
        check(helper, stats(lean).spray.all(StageJets.PSI).rich() < -5.0 && says(stats(lean), "lean") && says(stats(lean), "melts"), "half the fuel: " + stats(lean).spray.all(StageJets.PSI));
        Build short1 = plate.with(PartSlot.FUEL_PUMP, tight("pump_mechanical"));
        check(helper, stats(short1).spray.all(StageJets.PSI).limit() == NitrousSpec.Limit.PUMP && says(stats(short1), "limit.pump"), "a pump that's only just enough for the engine: " + stats(short1).spray.all(StageJets.PSI));
        // One nozzle to a cylinder: jets that small add up.
        Build each = sprayed(100).with(PartSlot.NITROUS_STAGE_1, built("nosstage_direct", "nossolenoid_race", "gassolenoid_race"));
        each = each.with(PartSlot.NITROUS_STAGE_1, NitrousSystems.jetted(each.get(PartSlot.NITROUS_STAGE_1), each, 300));
        check(helper, stats(each).spray.stages.getFirst().nozzles() == 8 && about(stats(each).spray.all(StageJets.PSI).horsepower(), 300, 60), "eight of them: " + stats(each).spray.all(StageJets.PSI));

        // What's begun and not finished, or loose, does nothing but say so.
        for (PartSlot slot : new PartSlot[] {PartSlot.NITROUS, PartSlot.NITROUS_LINES, PartSlot.NITROUS_STAGE_1, PartSlot.NITROUS_CONTROLLER}) {
            BuildStats some = stats(plate.without(slot));
            check(helper, some.spray == null && some.nitrous == 0 && says(some, "wants"), "nothing without a " + slot.id());
            BuildStats loose = stats(plate.with(slot, plate.get(slot).withBolts(0)));
            check(helper, loose.spray == null && !says(loose, "wants"), "nor with a loose one");
        }
        helper.succeed();
    }

    /** Kits that come in one piece do what they always have. */
    @GameTest(template = EMPTY)
    public static void nitrousKitsAreAsTheyWere(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            int[] ticks = {160, 340};
            String[] kits = {"nitrous_single", "nitrous_twin"};
            for (int i = 0; i < kits.length; i++) {
                Build build = Examples.of(MID).with(PartSlot.NITROUS, tight(kits[i]));
                check(helper, stats(build).spray == null && stats(build).nitrous == ticks[i] && NitrousText.onCar(build, stats(build)).isEmpty(), kits[i] + " lasts " + stats(build).nitrous);
                CustomCar car = car(helper, player, build);
                double top = car.topSpeed();
                double pulls = car.acceleration();
                player.startRiding(car, true);
                car.holdNitrous(true);
                car.setNitrous(1.0F);
                for (int tick = 0; tick < 12; tick++) {
                    car.setPos(car.getX() + 0.05, car.getY(), car.getZ());
                    car.tick();
                }
                check(helper, !car.spraying().isOwn() && car.spray() == 0, "it's left alone");
                if (car.isBoosting()) {
                    check(helper, about(car.topSpeed() / top, 1.15, 0.03) && about(car.acceleration() / pulls, 1.5, 0.05), "15% faster and half as strong again: " + car.topSpeed() / top + ", " + car.acceleration() / pulls);
                }
                check(helper, car.isBoosting() && car.nitrous() < 1.0F, "it sprays: " + car.isBoosting() + ", " + car.nitrous());
                player.stopRiding();
                car.discard();
            }
            CustomCar car = car(helper, player, Examples.of(MID).with(PartSlot.NITROUS, tight("nitrous_single")));
            car.setNitrous(0.0F);
            player.moveTo(car.position().add(1.5, 0.0, 0.0));
            player.setGameMode(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BLAZE_POWDER, 4));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.nitrous() == 0.25F && player.getMainHandItem().getCount() == 3, "one blaze powder is a quarter of it: " + car.nitrous());
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- on the road

    /** With a foot on the gas it sprays, once the lines are full; the bottle gets emptier and colder; and a small bit of blaze powder doesn't fill a big bottle. */
    @GameTest(template = EMPTY)
    public static void ownNitrousPullsHarder(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, player, sprayed(150));
            check(helper, car.stats().problems.isEmpty() && car.stats().spray != null, "it's all there: " + car.stats().problems + ", " + car.stats().lines().stream().map(line -> line.getString()).toList());
            player.startRiding(car, true);
            car.spraying().hold(true, true);
            double[] first = new double[1];
            without(() -> {
                drive(car, 3, 0.5);
                first[0] = car.spraying().horsepower();
                drive(car, 60, 0.5);
            });
            Spraying spraying = car.spraying();
            check(helper, first[0] < 40.0 && spraying.prime() > 0.98 && about(spraying.horsepower(), 150.0, 25.0), "nothing much till the lines are full, and then " + spraying.horsepower() + " hp, from " + first[0]);
            check(helper, spraying.gives() > 1.3 && spraying.faster() > 1.04 && spraying.harder() > 0.9, "it pulls: " + spraying.gives() + ", " + spraying.faster() + ", " + spraying.harder());
            check(helper, earned(player, "homebrew") && !earned(player, "three_course_meal"), "that's an achievement");
            float left = car.nitrous();
            double psi = spraying.psi();
            check(helper, left < 0.8F && left > 0.5F && psi < NitrousSpec.psi(NitrousSpec.RIGHT) - 20.0, "three seconds of it: " + left + " left, at " + psi + " psi");
            // From a standstill that's mostly smoke. Once it's going, its tires hold all of it.
            double standing = spraying.harder();
            var place = car.position();
            for (int i = 0; i < 14; i++) {
                car.setPos(car.getX() + 0.6, car.getY(), car.getZ());
                car.tick();
            }
            car.spraying().hold(true, true);
            car.spraying().setPrime(1.0);
            check(helper, spraying.gives() > 1.2 && spraying.harder() > 1.15 && spraying.harder() > standing, "it pulls once it's moving: " + standing + ", and then " + spraying.harder() + " at " + car.pace());
            car.setPos(place);
            without(() -> drive(car, 400, 0.5));
            check(helper, car.nitrous() == 0.0F && !car.spraying().isFiring(), "and then it's gone");
            car.spraying().hold(false, true);
            double chilled = -25.0; // (colder than any weather there might be, whatever mods there are)
            spraying.setDegrees(chilled);
            drive(car, 3000, 0.5);
            check(helper, spraying.degrees() > chilled + 3.0, "it warms up again by itself: " + chilled + ", " + spraying.degrees());
            player.stopRiding();

            // A powder's two and a half pounds.
            player.moveTo(car.position().add(1.5, 0.0, 0.0));
            player.setGameMode(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BLAZE_POWDER, 6));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, about(car.nitrous() * car.stats().spray.pounds, Spraying.POWDER, 0.2) && player.getMainHandItem().getCount() == 5, "one's " + car.nitrous() * car.stats().spray.pounds + " lb");
            for (int i = 0; i < 6; i++) {
                car.interact(player, InteractionHand.MAIN_HAND);
            }
            check(helper, car.nitrous() == 1.0F && player.getMainHandItem().getCount() == 6 - (int) Math.ceil(car.stats().spray.pounds / Spraying.POWDER), "and it takes no more than it wants: " + player.getMainHandItem().getCount() + " left");

            // One that you've rolled yourself is empty to begin with; and what comes off a car has in it what it had.
            check(helper, CustomPartItem.nitrousIn(CustomPartItem.stack(built("nosbottle_steel"))) == 0.0F && CustomPartItem.nitrousIn(item("nitrous_single")) == 1.0F, "yours comes empty, a kit doesn't");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A purge fills the lines before you go; and by the time they've stood a while they're empty again. */
    @GameTest(template = EMPTY)
    public static void purgingFillsTheLines(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, player, sprayed(150));
            player.startRiding(car, true);
            car.purgeNitrous();
            drive(car, 30, 0.0);
            check(helper, car.spraying().prime() == 0.0 && !car.spraying().isPurging() && car.nitrous() == 1.0F, "with nothing to purge with, nothing happens");
            car.setBuild(car.build().with(PartSlot.PURGE, tight("purge_tower")));
            drive(car, 40, 0.0);
            check(helper, car.spraying().isPurging() && car.spraying().prime() == 1.0 && earned(player, "clearing_your_throat"), "a big white cloud, and they're full");
            check(helper, car.nitrous() < 1.0F && car.nitrous() > 0.9F && !car.spraying().isFiring(), "it doesn't take much: " + car.nitrous());
            car.holdNitrous(true);
            without(() -> drive(car, 2, 0.5));
            check(helper, car.spraying().horsepower() > 110.0, "so it's there right away: " + car.spraying().horsepower());
            car.holdNitrous(false);
            drive(car, 1200, 0.0);
            check(helper, car.spraying().prime() == 0.0, "a minute later they're empty again");
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A controller waits till the engine's turning fast enough, brings the stages in one after another, and opens them gently if it can. */
    @GameTest(template = EMPTY)
    public static void stagesComeInOneByOne(GameTestHelper helper) {
        ShotPlan plan = new ShotPlan(10, ShotPlan.REDLINE, 4, 8, 0, 7);
        check(helper, ShotPlan.of(part("noscontrol_stages"), plan.setting()).equals(plan) && !plan.allows(0.4) && plan.allows(0.6) && ShotPlan.BUTTON.allows(0.1), "from half way up");
        check(helper, plan.opens(0, 0) == 1.0 && plan.opens(1, 19) == 0.0 && plan.opens(1, 20) == 1.0 && plan.opens(2, 39) == 0.0 && plan.opens(2, 40) == 1.0, "one, two, three");
        ShotPlan gently = new ShotPlan(10, ShotPlan.REDLINE, 0, 0, 4, 2);
        check(helper, ShotPlan.of(part("noscontrol_progressive"), gently.setting()).equals(gently) && gently.opens(0, 0) < 0.35 && about(gently.opens(0, 20), 0.65, 0.08) && gently.opens(0, 40) == 1.0, "or bit by bit: " + gently.opens(0, 20));
        check(helper, ShotPlan.of(part("noscontrol_stages"), gently.setting()).opens(0, 0) == 1.0 && ShotPlan.of(part("noscontrol_button"), plan.setting()).equals(ShotPlan.BUTTON), "if it's one that can");

        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Build build = Examples.sprayed("last_laugh").build();
            CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
            car.setBuild(build);
            car.setOwner(player);
            car.setFuel(1.0E9);
            car.setCharge(1.0F);
            car.setNitrous(1.0F);
            car.spraying().setDegrees(NitrousSpec.RIGHT);
            car.spraying().setPrime(1.0);
            giveKey(player, car);
            player.startRiding(car, true);
            car.holdNitrous(true);
            without(() -> {
                drive(car, 1, 0.03);
                check(helper, car.spraying().isWaiting() && !car.spraying().isFiring() && car.nitrous() == 1.0F, "it waits, hardly moving");
                int[] seen = new int[80];
                for (int i = 0; i < seen.length; i++) {
                    car.spraying().setPrime(1.0);
                    drive(car, 1, 0.9);
                    seen[i] = car.spraying().stages();
                }
                check(helper, Arrays.stream(seen).anyMatch(stages -> stages == 1) && Arrays.stream(seen).anyMatch(stages -> stages == 3) && seen[79] == 7, "one, then two, then all three: " + Arrays.toString(seen));
                check(helper, car.spraying().horsepower() > 440.0 && earned(player, "three_course_meal"), "that's " + car.spraying().horsepower() + " hp more");
            });
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- what goes wrong

    /** Too hot, and a bottle's disc goes, or a cheap line does; and a valve that shuts itself saves what's in it. */
    @GameTest(template = EMPTY)
    public static void hotBottlesLetGo(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            NitrousSpec tested = stats(sprayed(100, NitrousSystems.rolled(built("nosbottle_steel"), 1, 18, 50))).spray;
            Fitted never = built("nosbottle_steel").withSetting(BottleShape.of(tested.bottles).tested(BottleShape.Tested.NEVER).setting());
            NitrousSpec untested = stats(sprayed(100, never)).spray;
            check(helper, untested.bursts < tested.bursts * 0.9 && says(stats(sprayed(100, never)), "never_tested") && !says(stats(sprayed(100)), "never_tested"), "one nobody's tested goes sooner: " + untested.bursts + ", " + tested.bursts);
            check(helper, NitrousSpec.degrees(untested.bursts) > 30.0 && NitrousSpec.degrees(tested.bursts) > 42.0, "but not on an ordinary day: " + NitrousSpec.degrees(untested.bursts) + ", " + NitrousSpec.degrees(tested.bursts));

            CustomCar car = car(helper, player, sprayed(100));
            player.startRiding(car, true);
            without(() -> {
                hot(car, 70.0, 60);
                check(helper, car.nitrous() == 1.0F, "nothing goes with that turned off");
            });
            hot(car, 70.0, 60);
            check(helper, car.nitrous() == 0.0F && car.build().has(PartSlot.NITROUS) && earned(player, "let_off_steam"), "the disc goes, and the bottle's still there");

            // The carbon one holds more than a nylon line does.
            car.setBuild(sprayed(100, built("nosbottle_carbon"), tight("nosline_nylon")));
            car.setNitrous(1.0F);
            check(helper, car.stats().spray.holds < car.stats().spray.bursts, "the line's the weaker");
            hot(car, NitrousSpec.degrees(car.stats().spray.bursts) - 0.5, 200);
            check(helper, car.nitrous() == 0.0F && !car.build().has(PartSlot.NITROUS_LINES), "it bursts, and it's all gone: " + car.nitrous());
            car.setBuild(sprayed(100, built("nosbottle_carbon", "bottlevalve_remote"), tight("nosline_nylon")));
            car.setNitrous(1.0F);
            hot(car, NitrousSpec.degrees(car.stats().spray.bursts) - 0.5, 200);
            check(helper, car.nitrous() == 1.0F && !car.build().has(PartSlot.NITROUS_LINES), "unless the valve's quicker: " + car.nitrous());
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** So many seconds with the bottle that hot. */
    private static void hot(CustomCar car, double degrees, int seconds) {
        int was = car.tickCount;
        for (int i = 0; i < seconds; i++) {
            car.spraying().setDegrees(degrees);
            car.tickCount = i * 20;
            car.spraying().tick(0.0, true);
        }
        car.tickCount = was;
    }

    /** A big shot at low revs lies about in the intake till it goes off; and one that's lean, or just too much, melts something. */
    @GameTest(template = EMPTY)
    public static void tooMuchNitrousBreaksThings(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, player, sprayed(300));
            var engine = car.stats().engine;
            NitrousSpec.Shot shot = car.stats().spray.all(StageJets.PSI);
            player.startRiding(car, true);
            check(helper, !car.spraying().strain(engine, new NitrousSpec.Shot(40.0, 0.0, 40.0, null), engine.peakRpm, 1.0E9), "a little where it's strong is nothing");
            float worn = car.condition().engine();
            check(helper, car.spraying().strain(engine, shot, engine.redline * 0.12, 1.0E9) && earned(player, "gesundheit") && car.condition().engine() < worn, "a lot, hardly turning, goes bang");
            without(() -> check(helper, !car.spraying().strain(engine, shot, engine.redline * 0.12, 1.0E9), "but not with that turned off"));

            double takes = NitrousSpec.takes(engine, engine.peakRpm);
            double stock = NitrousSpec.takes(stats(Examples.of(MID).with(PartSlot.ENGINE, tight("engine_v8"))).engine, 5000.0);
            check(helper, takes > 150.0 && takes > stock * 1.3, "built to take it, it takes " + takes + ", and an ordinary one " + stock);
            double slow = NitrousSpec.takes(engine, engine.redline * 0.3);
            check(helper, slow < takes * 0.8 && NitrousSpec.safeFrom(engine, new NitrousSpec.Shot(takes * 0.9, 0.0, takes, null)) > 0.3, "and less when it's turning slowly: " + slow);
            NitrousSpec.Shot lean = new NitrousSpec.Shot(150.0, -9.0, 150.0, null);
            check(helper, NitrousSpec.risk(engine, lean, engine.peakRpm) != null && NitrousSpec.risk(engine, lean, engine.peakRpm).cause() == com.reiko.cars.custom.EnginePower.Cause.LEAN, "lean melts it: " + NitrousSpec.risk(engine, lean, engine.peakRpm));
            Fitted was = car.build().get(PartSlot.ENGINE);
            check(helper, car.spraying().strain(engine, lean, engine.peakRpm, 1.0E9) && !was.equals(car.build().get(PartSlot.ENGINE)) && earned(player, "meltdown"), "and there goes a piston");
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- at the bench, and with a kit

    /** Bottles are rolled for metal, and pumped up to see if they hold; jets are drilled, lines made, and a controller's only buttons. */
    @GameTest(template = EMPTY)
    public static void theNitrousBenchMakesThingsToASize(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(BENCH, ModBlocks.NITROUS_BENCH.get().defaultBlockState());
            BlockPos pos = helper.absolutePos(BENCH);
            player.moveTo(pos.getCenter().add(0.0, 0.0, 1.5));
            CustomPart bottle = part("nosbottle_steel");
            BottleShape shape = new BottleShape(2, BottleShape.widest(16), BottleShape.longest(44), BottleShape.Tested.FACTORY);
            player.setItemInHand(InteractionHand.MAIN_HAND, item("nosbottle_steel"));
            int cost = NitrousBenching.costs(bottle, shape.setting());
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, cost - 1));
            NitrousBenching.make(player, pos, shape.setting());
            check(helper, NitrousBenching.setting(player.getMainHandItem()) == 0, "it's one short of " + cost);
            player.getInventory().add(new ItemStack(Items.IRON_INGOT));
            NitrousBenching.make(player, helper.absolutePos(BENCH.above()), shape.setting());
            NitrousBenching.make(player, pos, 999);
            check(helper, NitrousBenching.setting(player.getMainHandItem()) == 0, "nor on a bench that isn't there, nor to a size there isn't");
            NitrousBenching.make(player, pos, shape.setting());
            int rolled = NitrousBenching.setting(player.getMainHandItem());
            check(helper, BottleShape.of(rolled).equals(shape.tested(BottleShape.Tested.NEVER)) && player.getInventory().countItem(Items.IRON_INGOT) == 0, "rolled, and never tested: " + BottleShape.of(rolled));
            NitrousBenching.make(player, pos, shape.setting());
            check(helper, NitrousBenching.setting(player.getMainHandItem()) == rolled, "it's that size already");

            // The pump: too little says nothing, too much pops the disc, and there's a way to hit it on the head.
            long seed = NitrousBenching.seed(player, bottle, rolled);
            NitrousBenching.test(player, pos, List.of(5));
            NitrousBenching.test(player, pos, List.of(ProofTest.LONGEST));
            NitrousBenching.test(player, pos, List.of(5, 5, 5, 5, 5, 5, 5));
            check(helper, NitrousBenching.setting(player.getMainHandItem()) == rolled && !earned(player, "proof_in_the_pumping"), "neither tells you anything");
            List<Integer> goes = fine(seed, shape.pounds());
            check(helper, goes != null, "somebody could do it");
            NitrousBenching.test(player, pos, goes);
            check(helper, BottleShape.of(NitrousBenching.setting(player.getMainHandItem())).equals(shape.tested(BottleShape.Tested.FINE)) && earned(player, "proof_in_the_pumping"), "to the mark, in " + goes);
            NitrousBenching.test(player, pos, List.of(5));
            check(helper, BottleShape.of(NitrousBenching.setting(player.getMainHandItem())).tested() == BottleShape.Tested.FINE, "and it stays tested");
            check(helper, shape.tested(BottleShape.Tested.FINE).bursts(bottle) > shape.tested(BottleShape.Tested.GOOD).bursts(bottle), "it's worth something");

            // Jets, one of a pair at a time.
            ItemStack two = item("nosjets_brass");
            two.setCount(2);
            player.setItemInHand(InteractionHand.MAIN_HAND, two);
            player.getInventory().add(new ItemStack(Items.COPPER_INGOT));
            StageJets jets = new StageJets(62, 48);
            NitrousBenching.make(player, pos, jets.setting());
            check(helper, StageJets.of(NitrousBenching.setting(player.getMainHandItem())).equals(jets) && player.getMainHandItem().getCount() == 1 && player.getInventory().countItem(Items.COPPER_INGOT) == 0, "a 62 and a 48, for a copper ingot");
            check(helper, player.getInventory().countItem(player.getMainHandItem().getItem()) == 2, "and the other pair's put by");
            player.setItemInHand(InteractionHand.MAIN_HAND, item("nosline_nylon"));
            player.getInventory().add(new ItemStack(Items.SLIME_BALL));
            NitrousBenching.make(player, pos, LineSize.count());
            check(helper, NitrousBenching.setting(player.getMainHandItem()) == LineSize.count() && player.getInventory().countItem(Items.SLIME_BALL) == 0, "a fat line");
            player.setItemInHand(InteractionHand.MAIN_HAND, item("noscontrol_stages"));
            ShotPlan plan = new ShotPlan(12, 18, 6, 10, 0, 7);
            NitrousBenching.make(player, pos, plan.setting());
            check(helper, ShotPlan.of(CustomPartItem.fitted(player.getMainHandItem(), 1)).equals(plan), "a controller, for nothing");
            check(helper, !NitrousBenching.takes(part("noscontrol_button")) && !NitrousBenching.takes(part("nitrous_single")) && !NitrousBenching.takes(null), "there's nothing to set on a button");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Goes on the pump that get a bottle to the mark, as somebody would who stops short and then comes up to it. */
    private static List<Integer> fine(long seed, double pounds) {
        for (int first = 1; first < ProofTest.LONGEST; first++) {
            for (int second = 0; second < 40; second++) {
                List<Integer> goes = second == 0 ? List.of(first) : List.of(first, second);
                if (ProofTest.judge(ProofTest.after(seed, pounds, goes)) == BottleShape.Tested.FINE) {
                    return goes;
                }
            }
        }
        return null;
    }

    /** With the hood up and a Jet Kit in hand, there are other jets for every stage, and other numbers for the controller. */
    @GameTest(template = EMPTY)
    public static void jetKitsDoNitrousToo(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            CustomCar car = car(helper, player, sprayed(100, tight("noscontrol_stages"), tight("hood_flat")));
            player.moveTo(car.position().add(0.0, 0.0, -2.6));
            List<Integer> now = NitrousKit.now(car.build());
            check(helper, now.size() == NitrousKit.NUMBERS && now.get(0) > 0 && now.get(1) == -1 && now.get(3) == 0, "one stage, and a controller as it came: " + now);
            StageJets jets = new StageJets(70, 60);
            ShotPlan plan = new ShotPlan(12, ShotPlan.REDLINE, 2, 2, 0, 7);
            List<Integer> wants = List.of(jets.setting(), jets.setting(), -1, plan.setting());
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.JET_KIT.get()));
            check(helper, NitrousKit.mayNot(player, car) != null && NitrousKit.isUnderHood(car), "not through the hood");
            NitrousKit.fit(player, car, wants);
            check(helper, NitrousKit.now(car.build()).equals(now), "nothing's changed");
            car.openings().hood(true);
            check(helper, NitrousKit.mayNot(player, car) == null, "with it up, there they are: " + (NitrousKit.mayNot(player, car) == null ? "" : NitrousKit.mayNot(player, car).getString()));
            NitrousKit.fit(player, car, wants);
            check(helper, NitrousKit.now(car.build()).equals(List.of(jets.setting(), -1, -1, plan.setting())), "other jets, and it waits: " + NitrousKit.now(car.build()));
            check(helper, car.stats().spray.plan.equals(plan) && about(car.stats().spray.stages.getFirst().nitrous(), 70.0, 0.1), "and that's what it sprays by");
            NitrousKit.fit(player, car, List.of(-5, -1, -1, 77));
            check(helper, NitrousKit.now(car.build()).equals(List.of(jets.setting(), -1, -1, plan.setting())), "nonsense does nothing");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            NitrousKit.fit(player, car, now);
            check(helper, NitrousKit.now(car.build()).get(0) == jets.setting(), "nor do bare hands");
            car.setBuild(Examples.of(MID).with(PartSlot.NITROUS, tight("nitrous_single")));
            check(helper, !NitrousKit.isAny(car) && NitrousKit.mayNot(player, car) != null, "there's nothing to change in a kit");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- everywhere else

    /** A dyno draws what there'd be with it on, and it's kept with the run. */
    @GameTest(template = EMPTY)
    public static void theDynoShowsNitrous(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, player, sprayed(150, tight("noscontrol_stages").withSetting(new ShotPlan(10, 18, 0, 0, 0, 7).setting())));
            DynoRun run = DynoRun.of(car);
            int low = (int) (DynoRun.POINTS * 0.3);
            int middle = (int) (DynoRun.POINTS * 0.7);
            check(helper, run.sprayed().length == DynoRun.POINTS && about(run.sprayed()[low], run.power()[low], 0.5), "nothing below half way: " + run.sprayed()[low] + ", " + run.power()[low]);
            check(helper, run.sprayed()[middle] > run.power()[middle] + 80.0F && about(run.sprayed()[DynoRun.POINTS - 1], run.power()[DynoRun.POINTS - 1], 0.5), "then a lot, and nothing at the very top: " + run.sprayed()[middle] + ", " + run.power()[middle]);
            DynoRun kept = DynoRun.load(run.save());
            check(helper, about(kept.mostSprayed(), run.mostSprayed(), 0.1) && about(kept.highest(), run.highest(), 0.1), "and it's still there after");
            car.setNitrous(0.0F);
            check(helper, DynoRun.of(car).mostSprayed() == 0.0F, "not with an empty bottle");
            car.setBuild(Examples.of(MID).with(PartSlot.NITROUS, tight("nitrous_single")));
            car.setNitrous(1.0F);
            check(helper, DynoRun.of(car).sprayed().length == 0 && DynoRun.load(DynoRun.of(car).save()).mostSprayed() == 0.0F, "and a kit says nothing");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** All of it has somewhere to be, on every frame that takes it and with every sort of engine and intake. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void nitrousShowsOnEveryFrame(GameTestHelper helper) {
        String[] stages = {"nosstage_plate", "nosstage_fogger", "nosstage_direct"};
        String[] lines = {"nosline_nylon", "nosline_braided", "nosline_hard"};
        String[] controls = {"noscontrol_button", "noscontrol_stages", "noscontrol_progressive"};
        String[] purges = {"purge_cowl", "purge_fender", "purge_tower", "purge_lit"};
        PartSlot[] slots = {PartSlot.NITROUS, PartSlot.NITROUS_LINES, PartSlot.NITROUS_STAGE_1, PartSlot.NITROUS_STAGE_2, PartSlot.NITROUS_STAGE_3, PartSlot.NITROUS_CONTROLLER, PartSlot.PURGE};
        int took = 0;
        List<String> none = new ArrayList<>();
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.NITROUS_LINES)) {
                continue;
            }
            int n = 0;
            for (CustomPart engine : CustomParts.ALL) {
                if (engine.kind() != PartKind.ENGINE || engine.isBike() || Engines.isMotor(engine) || !frame.takes(PartSlot.ENGINE, engine) || engine.isCase()) {
                    continue;
                }
                boolean diesel = Engines.isDiesel(engine);
                for (String intake : new String[] {"intake_cold_air", "intake_stock"}) {
                    Build build = Examples.of(type).with(PartSlot.ENGINE, tight(engine.id())).without(PartSlot.HOOD).without(PartSlot.BOOST).without(PartSlot.NITROUS).with(PartSlot.INTAKE, tight(intake));
                    int i = n++;
                    Fitted[] parts = {built("nosbottle_steel"), tight(lines[i % 3]), built(diesel ? "nosstage_dry" : stages[i % 3]), built(diesel ? "nosstage_dry" : stages[(i + 1) % 3]), built(diesel ? "nosstage_dry" : stages[(i + 2) % 3]),
                            tight(controls[i % 3]), tight(purges[i % 4])};
                    for (int k = 0; k < slots.length; k++) {
                        if (!frame.has(slots[k])) {
                            none.add(type.id() + " " + slots[k].id());
                            continue;
                        }
                        var no = Assembly.refusal(frame, build, slots[k], parts[k]);
                        check(helper, no == null, type.id() + " with a " + engine.id() + " takes a " + parts[k].part().id() + ": " + (no == null ? "" : no.getString()));
                        build = build.with(slots[k], parts[k]);
                    }
                    check(helper, !new BuildStats(frame, build).canRun() || new BuildStats(frame, build).spray != null, "and it all works on a " + type.id());
                    Layout layout = Layout.of(frame, build);
                    took++;
                    for (PartSlot slot : slots) {
                        if (!build.has(slot)) {
                            continue;
                        }
                        List<Layout.Piece> pieces = layout.pieces(slot, build.part(slot));
                        check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), build.part(slot).id() + " has no shape on a " + type.id() + " with a " + engine.id());
                    }
                }
            }
        }
        ReikoCars.LOGGER.info("nitrous on {} cars; no place for: {}", took, none.stream().distinct().toList());
        check(helper, took > 200, "that many ways: " + took);
        helper.succeed();
    }

    /** The finished cars are all whole, want for nothing, go together piece by piece, don't break anything, and stay what they are wherever they go. */
    @GameTest(template = EMPTY)
    public static void sprayedCarsRunWell(GameTestHelper helper) {
        check(helper, Examples.sprayed().size() == 4, "four of them");
        for (Examples.Wild each : Examples.sprayed()) {
            BuildStats stats = new BuildStats(FrameKind.of(each.type()), each.build());
            NitrousSpec spec = stats.spray;
            ReikoCars.LOGGER.info("{}: {} hp, passes {}, carries {}, {} kg, limited by {}, {}", each.id(), Math.round(stats.horsepower), Math.round(stats.passes), Math.round(stats.carries), Math.round(stats.mass), stats.limitedBy,
                    NitrousText.onCar(each.build(), stats).stream().map(line -> line.getString()).toList());
            if (spec != null) {
                ReikoCars.LOGGER.info("   {} takes {} at its peak, safe from {}, risk {}, knock {}", spec.all(StageJets.PSI), Math.round(NitrousSpec.takes(stats.engine, stats.engine.peakRpm)), NitrousSpec.safeFrom(stats.engine, spec.all(StageJets.PSI)),
                        stats.engine.risk(), stats.engine.knock);
            }
        }
        for (Examples.Wild each : Examples.sprayed()) {
            Build build = each.build();
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, build);
            check(helper, stats.canRun() && stats.problems.isEmpty() && stats.spray != null, each.id() + " runs: " + stats.problems);
            check(helper, stats.limitedBy == null && stats.engine.risk() == null, each.id() + " is held back by its " + stats.limitedBy + ", " + stats.engine.risk());
            for (String wrong : new String[] {"rich", "lean", "lean_pump", "melts", "too_much", "too_much_below", "too_much_below_button", "slips", "never_tested", "wants", "loose"}) {
                check(helper, !says(stats, wrong), each.id() + " has something wrong with it: " + wrong);
            }
            check(helper, stats.spray.all(StageJets.PSI).limit() == null, each.id() + " wants for nothing: " + stats.spray.all(StageJets.PSI));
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
            check(helper, Build.STREAM_CODEC.decode(buffer).equals(build) && buffer.readableBytes() == 0, each.id() + " gets sent whole, jets and all");
            for (PartSlot slot : build.slots()) {
                if (build.part(slot).group() == PartKind.Group.NITROUS) {
                    Fitted fitted = build.get(slot);
                    check(helper, CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts()).equals(fitted), each.id() + "'s " + slot.id() + " comes off as it was");
                }
            }
        }
        helper.succeed();
    }

    /** In the planner, a bottle brings along what it takes to be any use; and a kit takes the place of all of it. */
    @GameTest(template = EMPTY)
    public static void plansBringNitrousAlong(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(MID);
        Build plain = Examples.of(MID).without(PartSlot.NITROUS);
        for (String first : new String[] {"nosbottle_steel", "nosline_braided", "nosstage_fogger", "noscontrol_stages", "purge_tower"}) {
            Planner.Try tried = Planner.fit(frame, plain, List.of(PartSlot.of(part(first).kind()).getFirst()), part(first), Grade.STOCK, 0xFFFFFF);
            check(helper, tried.clean() && new BuildStats(frame, tried.build()).spray != null, "from a " + first + " on: " + tried.added().stream().map(each -> each.part().id()).toList() + (tried.no() == null ? "" : tried.no().getString()));
        }
        Build own = Planner.fit(frame, plain, List.of(PartSlot.NITROUS), part("nosbottle_steel"), Grade.STOCK, 0xFFFFFF).build();
        Planner.Try kit = Planner.fit(frame, own, List.of(PartSlot.NITROUS), part("nitrous_twin"), Grade.STOCK, 0xFFFFFF);
        check(helper, kit.fits() && kit.build().part(PartSlot.NITROUS).is("nitrous_twin") && !NitrousSystems.isAny(kit.build()) && kit.dropped().size() >= 3, "a kit instead: " + kit.dropped().stream().map(each -> each.part().id()).toList());
        Planner.Try back = Planner.fit(frame, kit.build(), List.of(PartSlot.NITROUS_STAGE_1), part("nosstage_plate"), Grade.STOCK, 0xFFFFFF);
        check(helper, back.fits() && NitrousSystems.hasOwn(back.build()) && new BuildStats(frame, back.build()).spray != null, "and back again: " + back.added().stream().map(each -> each.part().id()).toList() + ", " + back.dropped().stream().map(each -> each.part().id()).toList());
        Build electric = Examples.electric("silent_runner").build();
        Planner.Try no = Planner.fit(FrameKind.of(CarType.SPORT_FRAME), electric, List.of(PartSlot.NITROUS_LINES), part("nosline_hard"), Grade.STOCK, 0xFFFFFF);
        check(helper, NitrousSystems.stages(no.build()).isEmpty(), "nothing to spray it into in an electric car");
        helper.succeed();
    }
}
