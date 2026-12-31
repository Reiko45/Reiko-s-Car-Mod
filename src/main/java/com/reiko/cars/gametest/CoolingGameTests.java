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
import com.reiko.cars.cooling.CoolSizes;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.cooling.CoolingBenching;
import com.reiko.cars.cooling.CoolingCurve;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.cooling.CoolingText;
import com.reiko.cars.cooling.Soldering;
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
import com.reiko.cars.gears.Cases;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.service.Service;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Cooling that's built up by hand: how it goes together, what the size of everything does, and what happens when there's more heat than it was made for. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CoolingGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos BENCH = new BlockPos(4, 1, 4);
    private static final PartSlot[] ON_CAR = {PartSlot.RADIATOR, PartSlot.WATER_PUMP, PartSlot.COOLANT_HOSES, PartSlot.OIL_COOLER};

    private CoolingGameTests() {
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
        return Cases.with(part(body), Grade.STOCK, Arrays.stream(parts).map(CoolingGameTests::part).toArray(CustomPart[]::new));
    }

    /** A radiator with a core of that size, tight, and those things on it. */
    private static Fitted radiator(String core, double wide, double tall, int rows, String... parts) {
        return CoolingSystem.cored(built(core, parts), wide, tall, rows, 14, Solder.GOOD);
    }

    private static Fitted pump(String body, double across, String... parts) {
        return CoolingSystem.sized(built(body, parts), PartSlot.IMPELLER, across);
    }

    private static Fitted without(Fitted body, PartSlot... slots) {
        for (PartSlot slot : slots) {
            body = body.withInside(body.inside().without(slot));
        }
        return body;
    }

    private static boolean about(double is, double wants, double within) {
        return Math.abs(is - wants) <= within;
    }

    /** A midsize with that engine, and these on it. */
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

    private static CoolingCurve curve(Build build) {
        return stats(build).cooling;
    }

    private static String temperatures(CoolingCurve curve) {
        return Arrays.stream(CoolingCurve.PLACES).mapToObj(share -> Math.round(curve.degrees(share)) + "").toList().toString();
    }

    private static boolean says(BuildStats stats, String what) {
        return stats.lines().stream().anyMatch(line -> line.getContents() instanceof TranslatableContents words && words.getKey().equals("custom.reikocars.cooling." + what));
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
        Component no = Assembly.refusal(FrameKind.of(type), build, slot, fitted);
        return no == null ? "" : no.getContents() instanceof TranslatableContents words ? words.getKey() : no.getString();
    }

    /** {@code seconds} of driving at {@code share} of as fast as it goes, at {@code degrees} outside. Somebody has to be at the wheel. */
    private static void drive(CustomCar car, double share, float degrees, int seconds) {
        Vec3 way = car.forward().scale(car.topSpeed() * share);
        for (int i = 0; i < seconds * 20; i++) {
            car.climate().setAir(degrees, 40);
            car.setPos(i % 8 < 4 ? car.position().add(way) : car.position().subtract(way));
            car.setFuel(car.tankCapacity());
            car.setCharge(1.0F);
            car.tickCount++;
            car.tick();
            car.setService(Service.NEW); // (nothing goes wrong with it meanwhile, but for the heat)
        }
    }

    // ---------------------------------------------------------------- putting them together

    /** What goes on a core and in a pump, in what order, and what doesn't fit; then what a car says to it. (That each of them builds up is in GearGameTests.) */
    @GameTest(template = EMPTY)
    public static void coolingPartsKnowTheirPlace(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.CREATIVE);
            helper.setBlock(BENCH, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(BENCH);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
            check(helper, stand.refusal(item("radiator_race")) != null, "there's no getting into one that comes in one piece");
            ItemStack core = item("radcore_aluminum");
            core.set(ModDataComponents.SETTING.get(), CoolSizes.CORE.soldered(CoolSizes.CORE.near(55, 35, 2, 14), Solder.GOOD));
            stand.put(core);
            check(helper, !Assembly.fit(player, stand, item("shroud_aluminum"), PartSlot.SHROUD), "a shroud goes round a fan, and there isn't one");
            check(helper, !Assembly.fit(player, stand, item("overflow_plastic"), PartSlot.OVERFLOW), "a bottle's hose goes on the neck, under the cap");
            check(helper, !Assembly.fit(player, stand, item("impeller_cast"), PartSlot.IMPELLER), "an impeller isn't a radiator's");
            ItemStack huge = item("radfan_belt");
            huge.set(ModDataComponents.SETTING.get(), CoolSizes.FAN.near(44, 7, 27));
            check(helper, !Assembly.fit(player, stand, huge, PartSlot.FAN), "44 cm doesn't go behind 35");
            huge.set(ModDataComponents.SETTING.get(), CoolSizes.FAN.near(35, 7, 27));
            check(helper, Assembly.fit(player, stand, huge, PartSlot.FAN) && Assembly.fit(player, stand, item("shroud_aluminum"), PartSlot.SHROUD), "35 does, and a shroud after it");
            check(helper, stand.stuck(PartSlot.FAN) != null, "there's no getting at the fan after that");
            check(helper, !Engines.isFinished(stand.engine()), "with no cap on it isn't done");
            Fitted half = stand.engine();
            check(helper, Assembly.fit(player, stand, item("radcap_plain"), PartSlot.RADIATOR_CAP), "a cap");
            for (PartSlot slot : CoolingSystem.slots(part("radcore_aluminum"))) {
                for (int bolt = 0; bolt < 9 && stand.engine().inside().has(slot) && !stand.engine().inside().get(slot).isTight(); bolt++) {
                    Assembly.tighten(player, stand, slot);
                }
            }
            check(helper, Engines.isFinished(stand.engine()) && earned(player, "core_values"), "that'll do: a bottle's only nice to have");
            Fitted whole = stand.engine();
            stand.take();

            CarType mid = CarType.MIDSIZE_FRAME;
            Build open = with("engine_v8").without(PartSlot.HOOD).without(PartSlot.RADIATOR);
            check(helper, refused(mid, open, PartSlot.RADIATOR, half).equals("custom.reikocars.case_unfinished"), "not in a car till it's done: " + refused(mid, open, PartSlot.RADIATOR, half));
            check(helper, refused(mid, open, PartSlot.RADIATOR, whole).isEmpty(), "and then it goes in: " + refused(mid, open, PartSlot.RADIATOR, whole));
            check(helper, refused(mid, open, PartSlot.RADIATOR, tight("radfan_belt")).equals("custom.reikocars.goes_in_cooling.radiator"), "a fan goes on a radiator: " + refused(mid, open, PartSlot.RADIATOR, tight("radfan_belt")));
            check(helper, refused(mid, open, PartSlot.WATER_PUMP, tight("impeller_cast")).equals("custom.reikocars.goes_in_cooling.pump"), "and an impeller in a pump");
            check(helper, refused(mid, open, PartSlot.RADIATOR, radiator("radcore_brass", 55, 44, 2)).equals("custom.reikocars.radiator_too_big.1"), "a tall one sticks up through the hood");
            check(helper, refused(CarType.LONG_NOSE_FRAME, Examples.of(CarType.LONG_NOSE_FRAME).without(PartSlot.HOOD).without(PartSlot.RADIATOR), PartSlot.RADIATOR, radiator("radcore_heavy", 75, 59, 5)).isEmpty(), "a big rig's got room for a really big one");
            Build buggy = Examples.of(CarType.BUGGY_FRAME).without(PartSlot.RADIATOR);
            check(helper, refused(CarType.BUGGY_FRAME, buggy, PartSlot.WATER_PUMP, built("waterpump_cast")).equals("custom.reikocars.no_water_in_it"), "there's no water in one that's cooled by air: "
                    + refused(CarType.BUGGY_FRAME, buggy, PartSlot.WATER_PUMP, built("waterpump_cast")));
            check(helper, refused(CarType.BUGGY_FRAME, buggy, PartSlot.OIL_COOLER, tight("oilcooler_plate")).isEmpty() && !refused(CarType.BUGGY_FRAME, buggy, PartSlot.OIL_COOLER, tight("oilcooler_water")).isEmpty(), "but there's oil");
            Build behind = buggy.with(PartSlot.ENGINE, tight("engine_i4"));
            check(helper, refused(CarType.BUGGY_FRAME, behind, PartSlot.RADIATOR, radiator("radcore_brass", 45, 32, 2)).equals("custom.reikocars.fan_wants_engine"), "with the engine at the back there's nothing to turn a fan in front: "
                    + refused(CarType.BUGGY_FRAME, behind, PartSlot.RADIATOR, radiator("radcore_brass", 45, 32, 2)));
            check(helper, refused(CarType.BUGGY_FRAME, behind, PartSlot.RADIATOR, radiator("radcore_brass", 45, 32, 2, "radfan_electric")).isEmpty(), "but a motor will: "
                    + refused(CarType.BUGGY_FRAME, behind, PartSlot.RADIATOR, radiator("radcore_brass", 45, 32, 2, "radfan_electric")));
            Build electric = Examples.of(CarType.VAN_FRAME).without(PartSlot.HOOD);
            check(helper, refused(CarType.VAN_FRAME, electric, PartSlot.COOLANT_HOSES, tight("coolhose_rubber")).equals("custom.reikocars.not_electric"), "an electric one has no use for them: " + refused(CarType.VAN_FRAME, electric, PartSlot.COOLANT_HOSES, tight("coolhose_rubber")));
            for (CarType other : new CarType[] {CarType.CHOPPER_FRAME, CarType.KART_FRAME, CarType.FIELD_TRACTOR_FRAME}) {
                check(helper, !FrameKind.of(other).has(PartSlot.WATER_PUMP) && !refused(other, Examples.of(other).without(PartSlot.RADIATOR), PartSlot.RADIATOR, radiator("radcore_brass", 30, 20, 1)).isEmpty(), "not on a " + other.id());
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Each tube's held till it's just hot enough, and then left to cool: what a steady hand does. */
    private static List<Integer> steady(long seed) {
        List<Integer> holds = new ArrayList<>();
        for (int tube : new int[] {0, 2, 4, 6, 1, 3, 5, 7}) {
            int waited = holds.isEmpty() ? 0 : 400;
            for (int ticks = 1; ticks < 200; ticks++) {
                List<Integer> tried = new ArrayList<>(holds);
                tried.add(Soldering.hold(tube, waited, ticks));
                if (Soldering.after(seed, tried).heat[tube] >= Soldering.RIGHT - 4.0) {
                    holds = tried;
                    break;
                }
            }
        }
        return holds;
    }

    /** Cores, fans, impellers and hoses are cut to a size, for what they're made of; and a core has to be soldered after that. */
    @GameTest(template = EMPTY)
    public static void theCoolingBenchCutsAndSolders(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(BENCH, ModBlocks.COOLING_BENCH.get().defaultBlockState());
            BlockPos pos = helper.absolutePos(BENCH);
            player.moveTo(pos.getCenter().add(0.0, 0.0, 1.5));
            ItemStack two = item("impeller_cast");
            two.setCount(2);
            player.setItemInHand(InteractionHand.MAIN_HAND, two);
            int big = CoolSizes.IMPELLER.near(80);
            CoolingBenching.make(player, pos, big);
            check(helper, CoolingBenching.setting(player.getMainHandItem()) == 0, "not out of thin air");
            player.getInventory().add(new ItemStack(Items.IRON_INGOT, 2));
            CoolingBenching.make(player, pos, 1 << 20);
            CoolingBenching.make(player, helper.absolutePos(BENCH.above()), big);
            check(helper, CoolingBenching.setting(player.getMainHandItem()) == 0 && player.getInventory().countItem(Items.IRON_INGOT) == 2, "nor to a size there isn't, nor on a bench that isn't there");
            CoolingBenching.make(player, pos, big);
            ItemStack impeller = player.getMainHandItem();
            check(helper, impeller.getCount() == 1 && about(CoolSizes.big(CustomPartItem.fitted(impeller, 1), 0), 80.0, 0.01), "one's cut to 80 mm");
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1 && player.getInventory().countItem(impeller.getItem()) == 2, "for an ingot, and the other's put by");
            CoolingBenching.make(player, pos, big);
            check(helper, player.getInventory().countItem(Items.IRON_INGOT) == 1, "it's that size already");

            // Rubber's not made of iron, and nor is copper.
            check(helper, CoolingBenching.metal(part("coolhose_silicone")) == Items.SLIME_BALL && CoolingBenching.metal(part("radcore_brass")) == Items.COPPER_INGOT, "each is made of what it's made of");
            CustomPart brass = part("radcore_brass");
            int small = CoolSizes.CORE.near(40, 26, 1, 14);
            int huge = CoolSizes.CORE.near(85, 60.5, 4, 14);
            check(helper, CoolingBenching.costs(brass, huge) > CoolingBenching.costs(brass, small) * 4, "a big one takes a lot of copper: " + CoolingBenching.costs(brass, small) + ", " + CoolingBenching.costs(brass, huge));

            // A core that's just been cut leaks till it's soldered.
            player.getInventory().clearContent();
            player.getInventory().add(new ItemStack(Items.COPPER_INGOT, 64));
            player.setItemInHand(InteractionHand.MAIN_HAND, item("radcore_brass"));
            player.getInventory().add(new ItemStack(Items.COPPER_INGOT, 64));
            int before = player.getInventory().countItem(Items.COPPER_INGOT);
            int size = CoolSizes.CORE.near(55, 35, 3, 12);
            CoolingBenching.make(player, pos, size);
            ItemStack core = player.getMainHandItem();
            check(helper, CoolingBenching.isLoose(core) && before - player.getInventory().countItem(Items.COPPER_INGOT) == CoolingBenching.costs(brass, size), "cut for " + CoolingBenching.costs(brass, size) + ", and its tubes are only tacked in");
            long seed = CoolingBenching.seed(player, brass, size);
            List<Integer> hasty = new ArrayList<>();
            for (int tube = 0; tube < Soldering.TUBES; tube++) {
                hasty.add(Soldering.hold(tube, 5, 20));
            }
            CoolingBenching.solder(player, pos, hasty);
            check(helper, CoolingBenching.isLoose(player.getMainHandItem()) && !earned(player, "soldering_on"), "a second each isn't enough");
            CoolingBenching.solder(player, helper.absolutePos(BENCH.above()), steady(seed));
            check(helper, CoolingBenching.isLoose(player.getMainHandItem()), "nor can it be done in the air");
            CoolingBenching.solder(player, pos, steady(seed));
            Fitted done = CustomPartItem.fitted(player.getMainHandItem(), 1);
            check(helper, CoolingSystem.solder(done) == Solder.FINE && earned(player, "soldering_on"), "with a steady hand it shines: " + CoolingSystem.solder(done) + ", " + Arrays.toString(Soldering.after(seed, steady(seed)).joints));
            check(helper, about(CoolSizes.big(done, 0), 55.0, 0.01) && about(CoolSizes.big(done, 2), 3.0, 0.01), "and it's still the size it was");
            check(helper, CoolingSystem.seams(done) > part("radcore_brass").stat("bars") * 1.2, "it holds more like that");
            int again = player.getInventory().countItem(Items.COPPER_INGOT);
            CoolingBenching.make(player, pos, size);
            check(helper, player.getInventory().countItem(Items.COPPER_INGOT) == again, "there's no cutting it to the size it is");

            // With a fan on it, there's no getting at it with a saw.
            player.setItemInHand(InteractionHand.MAIN_HAND, CustomPartItem.stack(built("radcore_brass")));
            CoolingBenching.make(player, pos, size);
            check(helper, CoolingBenching.setting(player.getMainHandItem()) == 0, "not with everything still on it");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Every size there is is itself again after it's been put in a number, and a number from somewhere else isn't one. */
    @GameTest(template = EMPTY)
    public static void sizesStayWhatTheyAre(GameTestHelper helper) {
        for (CoolSizes sizes : CoolSizes.values()) {
            for (int dim = 0; dim < sizes.dims.size(); dim++) {
                for (int i = 0; i < sizes.dims.get(dim).count(); i++) {
                    int setting = sizes.with(0, dim, i);
                    check(helper, sizes.isRight(setting) && sizes.index(setting, dim) == i, sizes + "'s " + sizes.dims.get(dim).id() + " " + i);
                    for (int other = 0; other < sizes.dims.size(); other++) {
                        check(helper, other == dim || sizes.index(setting, other) == sizes.dims.get(other).factory(), "and nothing else changes");
                    }
                }
            }
            check(helper, !sizes.isRight(0) && !sizes.isRight(-1) && !sizes.isRight(sizes.most() + 1), sizes + " has no other numbers");
        }
        int cut = CoolSizes.CORE.near(55, 35, 3, 12);
        for (Solder solder : Solder.values()) {
            int setting = CoolSizes.CORE.soldered(cut, solder);
            check(helper, CoolSizes.CORE.solder(setting) == solder && CoolSizes.CORE.cut(setting) == cut && CoolSizes.CORE.isRight(setting), solder + " is kept beside the size");
        }
        for (String id : new String[] {"radcore_brass", "radfan_twin", "impeller_closed", "coolhose_copper", "oilcooler_fan"}) {
            CoolSizes sizes = CoolSizes.of(part(id));
            check(helper, part(id).stat("up") >= sizes.most(), id + " can be told all of its sizes: " + part(id).stat("up") + ", " + sizes.most());
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- how cool it keeps it

    /** What a radiator does goes by how big it is, by what blows through it, and by how fast you're going. */
    @GameTest(template = EMPTY)
    public static void airIsWhatCoolsIt(GameTestHelper helper) {
        String engine = "engine_v8";
        CoolingCurve good = curve(with(engine, radiator("radcore_aluminum", 65, 35, 2, "radfan_electric", "shroud_aluminum")));
        CoolingCurve small = curve(with(engine, radiator("radcore_aluminum", 40, 26, 1, "radfan_electric", "shroud_aluminum")));
        CoolingCurve bare = curve(with(engine, without(radiator("radcore_aluminum", 65, 35, 2, "radfan_electric"), PartSlot.FAN, PartSlot.SHROUD)));
        CoolingCurve open = curve(with(engine, without(radiator("radcore_aluminum", 65, 35, 2, "radfan_electric"), PartSlot.SHROUD)));
        CoolingCurve ducted = curve(with(engine, radiator("radcore_aluminum", 65, 35, 2, "radfan_electric", "shroud_ducted")));
        CoolingCurve plastic = curve(with(engine, radiator("radcore_aluminum", 65, 35, 2, "radfan_electric", "shroud_plastic")));
        check(helper, good.runs(1.0) < small.runs(1.0) * 0.8 && good.runs(0.0) < small.runs(0.0) * 0.8, "a big one's cooler: " + temperatures(good) + ", " + temperatures(small));
        check(helper, bare.degrees(0.0) > CustomCar.OVERHEATED + 5.0 && bare.degrees(0.7) < CustomCar.HOT, "with no fan it's only fine as long as it's moving: " + temperatures(bare));
        check(helper, about(bare.runs(1.0), good.runs(1.0), 0.08), "at speed there's no need for one");
        check(helper, open.runs(0.0) > good.runs(0.0) * 1.15 && open.runs(0.0) < bare.runs(0.0), "with no shroud it only pulls through the middle: " + temperatures(open));
        check(helper, ducted.runs(1.0) < plastic.runs(1.0) && ducted.runs(1.0) < good.runs(1.0), "ducts get more wind through, and a plain one's in its way: " + ducted.runs(1.0) + ", " + good.runs(1.0) + ", " + plastic.runs(1.0));
        check(helper, good.runs(0.0, 0.0) > good.runs(0.0) + 0.2 && good.runs(0.0, 0.0) > bare.runs(0.0) * 0.95, "one that's stopped is no better than none");

        // Fins and rows: more isn't always more, when there's not the air to go through them.
        Fitted fan = radiator("radcore_heavy", 65, 35, 2, "radfan_electric");
        Fitted[] plenty = {pump("waterpump_billet", 77, "impeller_closed"), CoolSizes.made(tight("coolhose_braided"), 52)};
        CoolingCurve thin = curve(with(engine, CoolingSystem.cored(fan, 65, 35, 2, 14, Solder.GOOD), plenty[0], plenty[1]));
        CoolingCurve thick = curve(with(engine, CoolingSystem.cored(fan, 65, 35, 6, 18, Solder.GOOD), plenty[0], plenty[1]));
        check(helper, thick.runs(1.0) < thin.runs(1.0) - 0.05, "six rows and a lot of fins, at speed: " + thick.runs(1.0) + ", " + thin.runs(1.0));
        CoolingCurve sparse = curve(with(engine, CoolingSystem.cored(fan, 65, 35, 1, 8, Solder.GOOD), plenty[0], plenty[1]));
        CoolingCurve dense = curve(with(engine, CoolingSystem.cored(fan, 65, 35, 1, 22, Solder.GOOD), plenty[0], plenty[1]));
        check(helper, dense.runs(1.0) < sparse.runs(1.0) * 0.75, "a thin one wants all the fins there's room for: " + dense.runs(1.0) + ", " + sparse.runs(1.0));
        check(helper, thick.runs(0.0) / thin.runs(0.0) > thick.runs(1.0) / thin.runs(1.0) + 0.05, "standing still they're not worth as much");
        check(helper, CoolingSystem.mass(part("radcore_heavy"), CoolSizes.CORE.near(65, 35, 6, 22)) > 2.0 * CoolingSystem.mass(part("radcore_heavy"), CoolSizes.CORE.near(65, 35, 2, 14)), "and they weigh");

        // Fans: a belt's turns when it isn't wanted, and that takes power. Too much twist only stirs.
        BuildStats belt = stats(with(engine, CoolingSystem.sized(radiator("radcore_aluminum", 65, 35, 2, "radfan_belt"), PartSlot.FAN, 35, 9, 33)));
        BuildStats clutch = stats(with(engine, CoolingSystem.sized(radiator("radcore_aluminum", 65, 35, 2, "radfan_clutch"), PartSlot.FAN, 35, 9, 33)));
        BuildStats motor = stats(with(engine, CoolingSystem.sized(radiator("radcore_aluminum", 65, 35, 2, "radfan_electric"), PartSlot.FAN, 35, 9, 33)));
        check(helper, belt.cooling.takes > clutch.cooling.takes + 1.0 && motor.cooling.takes == 0.0 && belt.wheelPower < clutch.wheelPower && clutch.wheelPower < motor.wheelPower, "what they take: " + belt.cooling.takes + ", " + clutch.cooling.takes);
        Fitted flat = CoolingSystem.sized(radiator("radcore_aluminum", 65, 35, 2, "radfan_electric"), PartSlot.FAN, 35, 7, 15);
        Fitted right = CoolingSystem.sized(flat, PartSlot.FAN, 35, 7, 27);
        Fitted steep = CoolingSystem.sized(flat, PartSlot.FAN, 35, 7, 36);
        check(helper, curve(with(engine, right)).runs(0.0) < curve(with(engine, flat)).runs(0.0) && curve(with(engine, right)).runs(0.0) < curve(with(engine, steep)).runs(0.0), "27 degrees is about right");
        Fitted wide = radiator("radcore_aluminum", 82.5, 35, 2, "radfan_twin", "shroud_plastic");
        check(helper, curve(with(engine, wide)).runs(0.0) < curve(with(engine, radiator("radcore_aluminum", 82.5, 35, 2, "radfan_electric", "shroud_plastic"))).runs(0.0), "a wide one's better off with two");
        helper.succeed();
    }

    /** The water has to get there as well: too slow, too narrow, or all froth. And what a thermostat does. */
    @GameTest(template = EMPTY)
    public static void waterHasToGetRound(GameTestHelper helper) {
        String engine = "engine_big_v8";
        Fitted radiator = radiator("radcore_aluminum", 82.5, 35, 3, "radfan_twin", "shroud_aluminum");
        Fitted hoses = CoolSizes.made(tight("coolhose_silicone"), 44);
        CoolingCurve right = curve(with(engine, radiator, pump("waterpump_billet", 74, "impeller_closed"), hoses));
        CoolingCurve little = curve(with(engine, radiator, pump("waterpump_cast", 50, "impeller_stamped"), hoses));
        CoolingCurve narrow = curve(with(engine, radiator, pump("waterpump_billet", 74, "impeller_closed"), CoolSizes.made(tight("coolhose_silicone"), 24)));
        check(helper, little.runs(0.0) > right.runs(0.0) + 0.05 && little.limit(0.0) == CoolingCurve.Limit.PUMP, "a little impeller: " + temperatures(little) + ", " + temperatures(right) + ", " + little.limit(0.0));
        check(helper, narrow.runs(1.0) > right.runs(1.0) + 0.05 && narrow.limit(1.0) == CoolingCurve.Limit.HOSES, "narrow hoses: " + temperatures(narrow) + ", " + narrow.limit(1.0));
        // Big wheels at big revs.
        Build screams = with("engine_rotary", radiator, hoses);
        CoolingCurve froth = curve(screams.with(PartSlot.WATER_PUMP, pump("waterpump_cast", 95, "impeller_stamped")));
        CoolingCurve cut = curve(screams.with(PartSlot.WATER_PUMP, pump("waterpump_cast", 59, "impeller_closed")));
        check(helper, froth.limit(1.0) == CoolingCurve.Limit.FROTH && cut.runs(1.0) < froth.runs(1.0), "it's all froth: " + temperatures(froth) + ", " + temperatures(cut) + ", " + froth.limit(1.0));
        check(helper, froth.takes > cut.takes * 3.0, "and takes a lot to stir: " + froth.takes + ", " + cut.takes);
        CoolingCurve motor = curve(with(engine, radiator, pump("waterpump_electric", 74, "impeller_closed"), hoses));
        check(helper, motor.takes < 0.01 && motor.runs(0.0) < curve(with(engine, radiator, pump("waterpump_cast", 59), hoses)).runs(0.0), "a motor pumps as much at idle");

        // Thermostats.
        BuildStats cool = stats(with(engine, radiator, pump("waterpump_billet", 74, "impeller_closed", "thermostat_cool"), hoses));
        BuildStats plain = stats(with(engine, radiator, pump("waterpump_billet", 74, "impeller_closed", "thermostat_plain"), hoses));
        BuildStats warm = stats(with(engine, radiator, pump("waterpump_billet", 74, "impeller_closed", "thermostat_warm"), hoses));
        BuildStats plate = stats(with(engine, radiator, pump("waterpump_billet", 74, "impeller_closed", "thermostat_plate"), hoses));
        check(helper, cool.cooling.degrees(0.35) < plain.cooling.degrees(0.35) && plain.cooling.degrees(0.35) < warm.cooling.degrees(0.35) && plate.cooling.degrees(0.35) < 71.0, "each keeps it at its own: " + temperatures(cool.cooling) + ", "
                + temperatures(plain.cooling) + ", " + temperatures(warm.cooling) + ", " + temperatures(plate.cooling));
        check(helper, cool.engine.knock < plain.engine.knock && plain.engine.knock < warm.engine.knock, "cool, it knocks later: " + cool.engine.knock + ", " + warm.engine.knock);
        check(helper, warm.fuelPerBlock < plain.fuelPerBlock && plain.fuelPerBlock < cool.fuelPerBlock && cool.fuelPerBlock < plate.fuelPerBlock, "and warm, it burns less: " + warm.fuelPerBlock + ", " + plate.fuelPerBlock);

        // Oil: what an engine with no water in it has.
        Build air = with("engine_flat4").without(PartSlot.RADIATOR);
        CoolingCurve oiled = curve(air.with(PartSlot.OIL_COOLER, CoolSizes.made(tight("oilcooler_plate"), 30, 24)));
        check(helper, oiled != null && oiled.runs(1.0) < stats(air).heat - 0.1, "it takes a lot of the heat away: " + oiled.runs(1.0) + ", against " + stats(air).heat);
        CoolingCurve fanned = curve(air.with(PartSlot.OIL_COOLER, CoolSizes.made(tight("oilcooler_fan"), 30, 24)));
        check(helper, fanned.runs(0.0) < oiled.runs(0.0), "with a fan, in traffic as well");
        check(helper, CoolingSystem.oilWear(air.with(PartSlot.OIL_COOLER, tight("oilcooler_tube"))) < 0.8 && CoolingSystem.oilWear(air) == 1.0, "and it lasts longer");
        helper.succeed();
    }

    /** What comes in one piece does just what it always has; and with that still on the car, a pump, hoses and an oil cooler never make it any hotter. */
    @GameTest(template = EMPTY)
    public static void boughtRadiatorsDoWhatTheyDid(GameTestHelper helper) {
        for (CustomPart part : CustomParts.ALL) {
            if (part.kind() != PartKind.RADIATOR || part.isBike() || part.isRadiatorCore()) {
                continue;
            }
            for (String engine : new String[] {"engine_i4", "engine_big_v8"}) {
                Build build = with(engine, tight(part.id()));
                BuildStats was = stats(build);
                check(helper, was.cooling == null && CoolingSystem.boilsAt(build) == CustomCar.OVERHEATED && CoolingSystem.draws(build) == 0.0 && CoolingSystem.oilWear(build) == 1.0 && CoolingText.onCar(build, was.cooling).isEmpty(),
                        part.id() + " is left alone");
                CoolingCurve more = curve(build.with(PartSlot.WATER_PUMP, built("waterpump_billet")).with(PartSlot.COOLANT_HOSES, tight("coolhose_silicone")).with(PartSlot.OIL_COOLER, tight("oilcooler_plate")));
                for (double share : CoolingCurve.PLACES) {
                    double before = 40.0 + 60.0 * was.heat * (0.25 + 0.75 * share);
                    check(helper, more.degrees(share) <= Math.max(82.0, before) + 0.01, part.id() + " with more on it: " + more.degrees(share) + ", " + before);
                }
            }
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- on the road

    /** With no fan it's cool on the highway and boils at a stop light; and one with a motor goes on after it's parked. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void noFanNoTraffic(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Fitted fanless = without(radiator("radcore_aluminum", 65, 35, 2, "radfan_electric"), PartSlot.FAN, PartSlot.SHROUD);
            CustomCar car = car(helper, player, with("engine_v8", fanless, pump("waterpump_billet", 71), tight("coolhose_silicone")));
            player.startRiding(car, true);
            car.setHeat(60.0F);
            drive(car, 0.95, 18.0F, 80);
            float going = car.heat();
            check(helper, going < CustomCar.HOT && car.coolant() == 1.0F && earned(player, "keep_your_cool"), "it's fine going fast: " + going);
            drive(car, 0.0, 18.0F, 80);
            check(helper, car.heat() > CustomCar.OVERHEATED && earned(player, "no_loitering"), "and boils standing still: " + car.heat());
            player.stopRiding();
            car.discard();

            // With one, it doesn't; and when it's parked, hot, it cools down faster than one with nothing turning.
            CustomCar fanned = car(helper, player, with("engine_v8", radiator("radcore_aluminum", 65, 35, 2, "radfan_electric", "shroud_aluminum"), pump("waterpump_billet", 71), tight("coolhose_silicone")));
            player.startRiding(fanned, true);
            fanned.setHeat(60.0F);
            drive(fanned, 0.0, 18.0F, 80);
            check(helper, fanned.heat() < CustomCar.HOT, "with a fan it can sit there all day: " + fanned.heat());
            player.stopRiding();
            CustomCar belted = car(helper, player, with("engine_v8", radiator("radcore_aluminum", 65, 35, 2, "radfan_belt", "shroud_aluminum"), pump("waterpump_billet", 71), tight("coolhose_silicone")));
            fanned.setHeat(100.0F);
            belted.setHeat(100.0F);
            drive(fanned, 0.0, 18.0F, 30);
            drive(belted, 0.0, 18.0F, 30);
            check(helper, fanned.heat() < belted.heat() - 3.0F, "it runs on after: " + fanned.heat() + ", " + belted.heat());
            fanned.discard();
            belted.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A cap that holds more boils later, as long as everything else holds it too. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void pressureFindsTheWeakestHose(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            check(helper, CoolingSystem.boilsAt(with("engine_v8", radiator("radcore_aluminum", 65, 35, 2))) == CustomCar.OVERHEATED, "an ordinary cap boils like it always did");
            Fitted race = radiator("radcore_aluminum", 65, 35, 2, "radcap_race");
            race = race.withSetting(CoolSizes.CORE.soldered(race.setting(), Solder.FINE));
            Build strong = with("engine_v8", race, tight("coolhose_braided"));
            Build weak = with("engine_v8", race, tight("coolhose_rubber"));
            check(helper, CoolingSystem.boilsAt(strong) > CustomCar.OVERHEATED + 8.0F, "two bar: " + CoolingSystem.boilsAt(strong));
            check(helper, !CoolingText.strains(strong) && says(stats(weak), "strains") && !says(stats(strong), "strains"), "rubber won't hold that, and it says so");
            check(helper, CoolingSystem.holds(part("coolhose_rubber"), 52) < CoolingSystem.holds(part("coolhose_rubber"), 28), "wide ones hold less");

            CustomCar car = car(helper, player, weak);
            player.startRiding(car, true);
            hot(car, 400);
            check(helper, car.build().get(PartSlot.COOLANT_HOSES).bolts() == 0 && car.coolant() < 0.2F && earned(player, "letting_off_steam"), "BANG: " + car.build().get(PartSlot.COOLANT_HOSES).bolts() + ", " + car.coolant() + " left");
            car.setBuild(strong);
            car.setCoolant(1.0F, 0.0F);
            hot(car, 400);
            check(helper, car.build().get(PartSlot.COOLANT_HOSES).isTight() && car.coolant() == 1.0F, "braided ones hold: " + car.coolant());
            // Not with that turned off.
            car.setBuild(weak);
            CarsConfig.COOLING_FAILURES.set(false);
            hot(car, 400);
            CarsConfig.COOLING_FAILURES.set(true);
            check(helper, car.build().get(PartSlot.COOLANT_HOSES).isTight() && car.coolant() == 1.0F, "nothing bursts with that turned off");

            // A core that was never soldered drips; and one with more in it than its seams hold splits.
            Fitted tacked = radiator("radcore_aluminum", 65, 35, 2).withSetting(CoolSizes.CORE.soldered(CoolSizes.CORE.near(65, 35, 2, 14), Solder.LEAKS));
            car.setBuild(with("engine_v8", tacked, tight("coolhose_braided")));
            car.setCoolant(1.0F, 0.0F);
            hot(car, 60);
            check(helper, car.coolant() < 0.95F && car.coolant() > 0.3F && says(car.stats(), "leaks"), "a minute of dripping: " + car.coolant());
            Fitted brass = radiator("radcore_brass", 65, 35, 2, "radcap_race");
            car.setBuild(with("engine_v8", brass, tight("coolhose_braided")));
            check(helper, says(car.stats(), "weeps"), "brass won't hold two bar");
            car.setCoolant(1.0F, 0.0F);
            hot(car, 400);
            check(helper, CoolingSystem.solder(car.build().get(PartSlot.RADIATOR)) == Solder.LEAKS && car.coolant() < 0.2F, "and a seam lets go: " + car.coolant());

            // Loose hoses run out as well, and a bottle gives back what boils over.
            car.setBuild(with("engine_v8", radiator("radcore_aluminum", 65, 35, 2), tight("coolhose_silicone").withBolts(0)));
            car.setCoolant(1.0F, 0.0F);
            hot(car, 30);
            check(helper, car.coolant() < 0.9F, "they have to be done up: " + car.coolant());
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** That many seconds as hot as it gets, of nothing but what the pressure does. */
    private static void hot(CustomCar car, int seconds) {
        car.setHeat(car.boilsAt() - 1.0F);
        for (int i = 0; i < seconds; i++) {
            car.tickCount = i * 20;
            car.circuit().tick(0.3, true);
        }
    }

    /** What boils over is lost, unless there's a bottle for it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bottlesGiveItBack(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            float[] left = new float[3];
            String[] bottles = {"", "overflow_plastic", "overflow_tank"};
            for (int i = 0; i < 3; i++) {
                Fitted radiator = i == 0 ? without(radiator("radcore_aluminum", 40, 26, 1), PartSlot.OVERFLOW) : radiator("radcore_aluminum", 40, 26, 1, bottles[i]);
                CustomCar car = car(helper, player, with("engine_v8", radiator));
                player.startRiding(car, true);
                car.setHeat(car.boilsAt() - 0.5F);
                drive(car, 1.0, 40.0F, 10);
                check(helper, car.heat() > car.boilsAt(), "it boils over: " + car.heat());
                left[i] = car.coolant();
                player.stopRiding();
                car.discard();
            }
            check(helper, left[0] < left[1] && left[1] < left[2] && left[2] > 0.99F, "what's left of it: " + Arrays.toString(left));
        });
        leave(helper, player);
        helper.succeed();
    }

    /** In the desert, and with a thousand horsepower: forty seconds flat out, and it's an achievement. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void keepingYourCool(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            for (String id : new String[] {"dry_heat", "fan_club", "hot_air"}) {
                Examples.Wild each = Examples.cooled(id);
                CustomCar car = CustomCarGameTests.car(helper, each.type());
                car.setBuild(each.build());
                car.setOwner(player);
                car.setFuel(1.0E9);
                car.setCharge(1.0F);
                car.setCondition(CarCondition.NEW);
                giveKey(player, car);
                player.startRiding(car, true);
                car.setHeat(75.0F);
                drive(car, 1.0, id.equals("dry_heat") ? 46.0F : 18.0F, 60);
                check(helper, car.heat() < car.hotAt(), id + " stays cool: " + car.heat() + " of " + car.boilsAt());
                player.stopRiding();
                car.discard();
            }
            check(helper, earned(player, "dry_heat"), "at 46 degrees");
            check(helper, earned(player, "cold_blooded"), "with a thousand horsepower");
            check(helper, earned(player, "oils_well"), "and with nothing in it but oil");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---------------------------------------------------------------- everywhere else

    /** The finished cars are all whole, run, go together piece by piece, and stay what they are wherever they go. */
    @GameTest(template = EMPTY)
    public static void coolCarsKeepCool(GameTestHelper helper) {
        check(helper, Examples.cooled().size() == 6, "six of them");
        for (Examples.Wild each : Examples.cooled()) {
            BuildStats stats = new BuildStats(FrameKind.of(each.type()), each.build());
            ReikoCars.LOGGER.info("{}: {} hp, {} kg, {}, boils at {}, takes {}, held back by {}, {}", each.id(), Math.round(stats.horsepower), Math.round(stats.mass), temperatures(stats.cooling), CoolingSystem.boilsAt(each.build()), stats.cooling.takes,
                    stats.limitedBy, CoolingText.onCar(each.build(), stats.cooling).stream().map(Component::getString).toList());
        }
        for (Examples.Wild each : Examples.cooled()) {
            Build build = each.build();
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, build);
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, stats.limitedBy == null, each.id() + " is held back by its " + stats.limitedBy);
            check(helper, stats.cooling != null && (each.id().equals("hot_air") || CoolingSystem.isAll(build)), each.id() + " is cooled by hand all the way");
            check(helper, stats.engine.risk() == null && stats.engine.knock < 1.0, each.id() + "'s engine is happy: " + stats.engine.risk() + ", " + stats.engine.knock);
            check(helper, !CoolingText.strains(build) && !CoolingSystem.weeps(build), each.id() + " holds its water");
            boolean waits = stats.cooling.degrees(0.0) < CoolingSystem.boilsAt(build) - 4.0;
            check(helper, waits != each.id().equals("no_loitering") && stats.cooling.degrees(1.0) < CoolingSystem.boilsAt(build) - 10.0 && stats.cooling.degrees(0.35) < CoolingSystem.boilsAt(build) - 10.0, each.id() + " keeps cool: " + temperatures(stats.cooling));
            Build put = Build.EMPTY;
            List<PartSlot> left = new ArrayList<>(build.slots());
            if (left.remove(PartSlot.HOOD)) {
                left.add(PartSlot.HOOD); // (that's shut last)
            }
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
            check(helper, Build.STREAM_CODEC.decode(buffer).equals(build) && buffer.readableBytes() == 0, each.id() + " gets sent whole");
            for (PartSlot slot : ON_CAR) {
                Fitted fitted = build.get(slot);
                check(helper, fitted == null || CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts()).equals(fitted), each.id() + "'s " + slot.id() + " comes off as it was");
            }
        }
        helper.succeed();
    }

    /** All of it has somewhere to be, on every frame that takes it and with every sort of engine, and has something of a shape. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void coolingShowsOnEveryFrame(GameTestHelper helper) {
        String[] cores = {"radcore_brass", "radcore_aluminum", "radcore_heavy"};
        String[] fans = {"radfan_belt", "radfan_clutch", "radfan_electric", "radfan_twin"};
        String[] shrouds = {"shroud_plastic", "shroud_aluminum", "shroud_ducted"};
        String[] pumps = {"waterpump_cast", "waterpump_billet", "waterpump_electric"};
        String[] hoses = {"coolhose_rubber", "coolhose_silicone", "coolhose_braided", "coolhose_copper"};
        String[] oils = {"oilcooler_tube", "oilcooler_plate", "oilcooler_fan", "oilcooler_water"};
        int took = 0;
        int n = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.WATER_PUMP)) {
                continue;
            }
            for (CustomPart engine : CustomParts.ALL) {
                if (engine.kind() != PartKind.ENGINE || engine.isBike() || Engines.isMotor(engine) || !frame.takes(PartSlot.ENGINE, engine) || engine.isCase()) {
                    continue;
                }
                n++;
                Build build = Examples.of(type).with(PartSlot.ENGINE, tight(engine.id())).without(PartSlot.HOOD).without(PartSlot.BOOST).without(PartSlot.INTERCOOLER).without(PartSlot.RADIATOR);
                double[] room = CoolingSystem.room(frame);
                Fitted[] all = {CoolingSystem.within(frame, CoolingSystem.cored(built(cores[n % 3], fans[n % 4], shrouds[n % 3]), room[0], room[1], 1 + n % 5, 14, Solder.GOOD)), built(pumps[n % 3]), tight(hoses[n % 4]), tight(oils[n % 4])};
                boolean dry = engine.stat("air") > 0.0F;
                for (int i = 0; i < ON_CAR.length; i++) {
                    String no = refused(type, build, ON_CAR[i], all[i]);
                    boolean wet = i < 3 || n % 4 == 3;
                    check(helper, no.isEmpty() != (dry && wet), all[i].part().id() + " on a " + type.id() + " with a " + engine.id() + ": " + no);
                    build = no.isEmpty() ? build.with(ON_CAR[i], all[i]) : build;
                }
                Layout layout = Layout.of(frame, build);
                for (PartSlot slot : ON_CAR) {
                    if (build.has(slot)) {
                        took++;
                        List<Layout.Piece> pieces = layout.pieces(slot, build.part(slot));
                        check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), build.part(slot).id() + " has no shape on a " + type.id() + " with a " + engine.id());
                    }
                }
            }
        }
        check(helper, took > 400, "that many ways: " + took);
        helper.succeed();
    }

    /** And on frames that somebody's drawn themselves. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void ownFramesKeepCool(GameTestHelper helper) {
        for (Examples.Wild own : Examples.own()) {
            FrameKind frame = FrameKind.of(own.build().work().form().design(), own.type());
            CustomPart engine = own.build().part(PartSlot.ENGINE);
            if (Engines.isMotor(engine) || !frame.has(PartSlot.WATER_PUMP)) {
                continue;
            }
            Build build = own.build().without(PartSlot.HOOD);
            double[] room = CoolingSystem.room(frame);
            Fitted[] all = {CoolingSystem.within(frame, CoolingSystem.cored(built("radcore_aluminum", "radfan_twin"), room[0], room[1], 2, 14, Solder.GOOD)), built("waterpump_billet"), tight("coolhose_silicone"), tight("oilcooler_plate")};
            for (int i = 0; i < ON_CAR.length; i++) {
                Component no = Assembly.refusal(frame, build.without(ON_CAR[i]), ON_CAR[i], all[i]);
                check(helper, no == null, own.id() + " takes a " + all[i].part().id() + ": " + (no == null ? "" : no.getString()));
                build = build.with(ON_CAR[i], all[i]);
            }
            for (PartSlot slot : ON_CAR) {
                List<Layout.Piece> pieces = Layout.of(frame, build).pieces(slot, build.part(slot));
                check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), slot.id() + " is on " + own.id());
            }
            BuildStats stats = new BuildStats(frame, build);
            check(helper, stats.canRun() && stats.cooling.degrees(1.0) < CustomCar.OVERHEATED, own.id() + " runs on it: " + stats.problems + ", " + temperatures(stats.cooling));
        }
        helper.succeed();
    }

    /** As big a radiator as there's room for, and its hoses, are under the hood that's shut on them. (It only has to be as good as made no difference.) */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void radiatorsFitUnderTheHood(GameTestHelper helper) {
        int went = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.WATER_PUMP) || !frame.has(PartSlot.HOOD) || frame.places("engine").getFirst().turned()) {
                continue;
            }
            double[] room = CoolingSystem.room(frame);
            for (String engine : new String[] {"engine_i4", "engine_v6", "engine_v8", "engine_i6", "engine_long_v8"}) {
                if (!frame.takes(PartSlot.ENGINE, part(engine))) {
                    continue;
                }
                Fitted core = CoolingSystem.within(frame, CoolingSystem.cored(built("radcore_brass", "radfan_belt"), room[0], room[1], 3, 14, Solder.GOOD));
                Build build = Examples.of(type).without(PartSlot.BOOST).with(PartSlot.ENGINE, tight(engine)).with(PartSlot.RADIATOR, core).with(PartSlot.WATER_PUMP, built("waterpump_cast")).with(PartSlot.COOLANT_HOSES, tight("coolhose_silicone"));
                Fitted hood = tight(type.isHeavyFrame() ? "hood_louvered" : "hood_flat");
                if (Assembly.refusal(frame, build.without(PartSlot.HOOD), PartSlot.HOOD, hood) != null) {
                    continue;
                }
                went++;
                build = build.with(PartSlot.HOOD, hood);
                Layout layout = Layout.of(frame, build);
                for (PartSlot slot : new PartSlot[] {PartSlot.RADIATOR, PartSlot.WATER_PUMP, PartSlot.COOLANT_HOSES}) {
                    float out = TurboGameTests.pokes(layout.pieces(PartSlot.HOOD, build.part(PartSlot.HOOD)), layout.pieces(slot, build.part(slot)));
                    check(helper, out < 0.3F, slot.id() + " with an " + engine + " in a " + type.id() + " sticks out by " + out);
                }
            }
        }
        check(helper, went > 30, "that many go under one: " + went);
        helper.succeed();
    }

    /** There's something to say for whatever's wrong. */
    @GameTest(template = EMPTY)
    public static void hotCarsSayWhy(GameTestHelper helper) {
        Language words = Language.getInstance();
        for (String when : new String[] {"always", "slow", "fast"}) {
            List<String> whys = new ArrayList<>(List.of("no_fan", "no_shroud", "plain"));
            Arrays.stream(CoolingCurve.Limit.values()).forEach(limit -> whys.add(limit.name().toLowerCase(Locale.ROOT)));
            for (String why : whys) {
                check(helper, words.has("custom.reikocars.cooling.hot." + when + "." + why), "what's " + when + " wrong with " + why);
            }
        }
        Build fanless = with("engine_big_v8", without(radiator("radcore_aluminum", 82.5, 35, 3, "radfan_twin"), PartSlot.FAN, PartSlot.SHROUD));
        check(helper, "hot.slow.no_fan".equals(CoolingText.trouble(fanless, curve(fanless))), "no fan: " + CoolingText.trouble(fanless, curve(fanless)));
        Build tiny = with("engine_big_v8", radiator("radcore_brass", 30, 20, 1));
        check(helper, CoolingText.trouble(tiny, curve(tiny)).startsWith("hot.always."), "far too small: " + CoolingText.trouble(tiny, curve(tiny)));
        Build fine = with("engine_v8", radiator("radcore_aluminum", 82.5, 35, 3, "radfan_twin", "shroud_aluminum"));
        check(helper, CoolingText.trouble(fine, curve(fine)) == null, "and nothing: " + CoolingText.trouble(fine, curve(fine)));
        helper.succeed();
    }
}
