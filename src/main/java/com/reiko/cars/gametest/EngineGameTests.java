package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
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
import com.reiko.cars.custom.EnginePower;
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
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.dyno.DynoBlockEntity;
import com.reiko.cars.dyno.DynoMenu;
import com.reiko.cars.network.DynoActionPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Engines built by hand on an Engine Stand, what they make and what they take; and the Dyno, which measures a custom car and
 * sets its gearing, boost, timing, mixture and ride height.
 */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class EngineGameTests {
    private static final String EMPTY = "empty";

    private EngineGameTests() {
    }

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    private static ItemStack item(String id) {
        return new ItemStack(ModItems.customPart(part(id)));
    }

    private static List<CustomPart> blocks() {
        return CustomParts.ALL.stream().filter(CustomPart::isBlock).filter(part -> !part.isHandmade()).toList();
    }

    private static CustomPart whole(CustomPart block) {
        return part(block.id().replace("block_", "engine_"));
    }

    private static EnginePower power(Fitted engine, Build bolted) {
        return new EnginePower(engine, bolted);
    }

    /** {@code engine} with {@code id} in it in place of what's there. */
    private static Fitted swapped(Fitted engine, String id) {
        CustomPart part = part(id);
        return engine.withInside(engine.inside().with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part)));
    }

    private static EngineStandBlockEntity stand(GameTestHelper helper, BlockPos at) {
        helper.setBlock(at, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
        return (EngineStandBlockEntity) helper.getBlockEntity(at);
    }

    private static void near(GameTestHelper helper, double actual, double expected, String what) {
        check(helper, Math.abs(actual - expected) < 1.0E-4 * Math.max(1.0, Math.abs(expected)), what + ": " + actual + ", not " + expected);
    }

    /** Builds {@code block} up on {@code stand} with stock parts, one at a time, takes it off and puts it back, and takes it all to bits. */
    static void buildUp(GameTestHelper helper, ServerPlayer player, EngineStandBlockEntity stand, CustomPart block) {
        ItemStack wrench = new ItemStack(ModItems.CAR_WRENCH.get());
        Fitted wanted = Engines.stock(block, Grade.STOCK);
        stand.put(CustomPartItem.fresh(block));
        check(helper, stand.engine().inside().isEmpty() && !Engines.isFinished(stand.engine()), "a bare " + block.id());
        List<PartSlot> left = new ArrayList<>(Engines.slots(block));
        while (!left.isEmpty()) {
            int before = left.size();
            for (PartSlot slot : List.copyOf(left)) {
                ItemStack stack = CustomPartItem.stack(wanted.inside().get(slot));
                String name = block.id() + ": " + slot.id();
                if (stand.refusal(slot, CustomPartItem.fitted(stack, 0)) == null) {
                    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                    check(helper, Assembly.fit(player, stand, stack, slot), name + " goes in");
                    player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
                    for (int i = 0; i < slot.kind.bolts; i++) {
                        check(helper, !stand.engine().inside().get(slot).isTight() && Assembly.tighten(player, stand, slot), name + " takes the wrench");
                    }
                    check(helper, stand.engine().inside().get(slot).isTight() && !Assembly.tighten(player, stand, slot), name + " is tight");
                    left.remove(slot);
                }
            }
            check(helper, left.size() < before, block.id() + ": stuck with " + left);
        }
        check(helper, stand.engine().inside().equals(wanted.inside()) && Engines.isFinished(stand.engine()), block.id() + " is what was built");
        Fitted built = stand.engine();
        // On and off the stand as an item, and it's the same engine.
        ItemStack engine = stand.take();
        check(helper, stand.engine() == null && CustomPartItem.isBuilt(engine) && CustomPartItem.fitted(engine, built.bolts()).equals(built),
                block.id() + " comes off the stand as it was");
        stand.put(engine);
        for (int round = 0; round < 12 && !stand.engine().inside().isEmpty(); round++) {
            for (PartSlot slot : List.copyOf(stand.engine().inside().slots())) {
                for (int i = 0; i < 9 && stand.engine().inside().has(slot) && stand.stuck(slot) == null; i++) {
                    Assembly.loosen(player, stand, slot);
                }
            }
        }
        check(helper, stand.engine().inside().isEmpty(), block.id() + " comes apart: " + stand.engine().inside());
        stand.take();
        player.getInventory().clearContent();
    }

    /** Every block there is, built up on a stand a part at a time in any order that works, taken to bits, and built up again for a car. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyEngineBuildsByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            EngineStandBlockEntity stand = stand(helper, new BlockPos(4, 1, 4));
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            check(helper, blocks().size() == 27, "a block for every engine, and a housing for every motor");
            blocks().forEach(block -> buildUp(helper, player, stand, block));
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Has a look at everything that goes in {@code block}. */
    static void shapes(GameTestHelper helper, CustomPart block) {
        Fitted bare = Fitted.tight(block);
        Layout layout = Layout.of(bare);
        int fits = 0;
        for (CustomPart part : CustomParts.ALL) {
            PartSlot slot = PartSlot.of(part.kind()).getFirst();
            if (!slot.isInside() || !Engines.slots(block).contains(slot)) {
                continue;
            }
            Fitted whole = Engines.stock(block, Grade.STOCK);
            boolean goes = Engines.refusal(whole.withInside(before(block, whole.inside(), slot)), slot, part) == null;
            List<Layout.Piece> pieces = goes ? layout.pieces(slot, part) : List.of();
            check(helper, !goes || !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), part.id() + " has no shape in a " + block.id());
            fits += goes ? 1 : 0;
        }
        check(helper, fits >= (Engines.isMotor(block) ? 13 : Engines.isRotary(block) ? 14 : Engines.isTwoStroke(block) ? 20 : 33), "there's a choice for a " + block.id() + ": " + fits);
    }

    /** Every part has a shape in every engine it goes in, and by itself. */
    @GameTest(template = EMPTY)
    public static void everyEnginePartHasAShape(GameTestHelper helper) {
        for (CustomPart block : blocks()) {
            shapes(helper, block);
        }
        helper.succeed();
    }

    /** {@code inside} with nothing in it that goes in after {@code slot}'s part does. */
    private static Build before(CustomPart block, Build inside, PartSlot slot) {
        for (PartSlot other : List.copyOf(inside.slots())) {
            if (Engines.slots(block).indexOf(other) >= Engines.slots(block).indexOf(slot)) {
                inside = inside.without(other);
            }
        }
        return inside;
    }

    /** What goes in what, and in what order. */
    @GameTest(template = EMPTY)
    public static void enginePartsKnowTheirPlace(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            EngineStandBlockEntity stand = stand(helper, new BlockPos(4, 1, 4));
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            check(helper, stand.refusal(item("crank_cast")) != null, "a stand wants a block first");
            check(helper, stand.refusal(item("engine_electric")) == null, "a motor comes apart like any other");
            stand.put(item("block_v8"));
            check(helper, stand.refusal(item("block_v8")) != null, "one at a time");
            check(helper, !Assembly.fit(player, stand, item("rods_stock"), PartSlot.RODS), "no rods with no crank");
            check(helper, !Assembly.fit(player, stand, item("crank_eccentric"), PartSlot.CRANKSHAFT), "a rotary's shaft is no crank");
            check(helper, !Assembly.fit(player, stand, item("intake_stock"), PartSlot.INTAKE), "an intake goes on in the car");
            ItemStack cranks = item("crank_forged");
            cranks.setCount(2);
            check(helper, Assembly.fit(player, stand, cranks, PartSlot.CRANKSHAFT) && cranks.getCount() == 1, "one crank");
            check(helper, !Assembly.fit(player, stand, cranks, PartSlot.CRANKSHAFT), "and not two");
            Assembly.fit(player, stand, item("oil_pan_stock"), PartSlot.OIL_PAN);
            check(helper, !Assembly.fit(player, stand, item("rods_stock"), PartSlot.RODS), "the pan's over the rods");
            Assembly.loosen(player, stand, PartSlot.OIL_PAN);
            check(helper, Assembly.fit(player, stand, item("rods_stock"), PartSlot.RODS), "and with it off they go in");
            check(helper, !Assembly.fit(player, stand, item("pistons_diesel"), PartSlot.PISTONS), "diesel pistons are for diesels");
            check(helper, !Assembly.loosen(player, stand, PartSlot.CRANKSHAFT) && stand.build().has(PartSlot.CRANKSHAFT), "the rods hold the crank in");
            stand.take();
            stand.put(item("block_rotary"));
            check(helper, !Assembly.fit(player, stand, item("crank_cast"), PartSlot.CRANKSHAFT), "nor is a crank a rotary's shaft");
            check(helper, !Assembly.fit(player, stand, item("heads_iron"), PartSlot.HEADS), "it has no heads");
            stand.take();
            // One in one piece comes apart.
            ItemStack old = CustomPartItem.withGrade(item("engine_i6"), Grade.SPORT);
            stand.put(old);
            check(helper, stand.engine().part() == part("block_i6") && Engines.isFinished(stand.engine())
                    && stand.engine().inside().fitted().stream().allMatch(in -> !in.part().kind().graded || in.grade() == Grade.SPORT), "a factory engine opens up");
            // Its paint, and its covers'.
            ItemStack red = new ItemStack(Items.RED_DYE, 4);
            check(helper, Assembly.paint(player, stand, red, null, false) || Assembly.paint(player, stand, red, null, true), "the block takes paint");
            int turned = stand.engine().color();
            check(helper, turned != part("block_i6").factoryColor(), "and is red");
            // Its parts don't go straight in a car, and nor does half an engine.
            CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.SPORT_FRAME);
            car.setOwner(player);
            check(helper, Assembly.refusal(car.frame(), car.build(), PartSlot.ENGINE, CustomPartItem.fitted(item("block_i6"), 0)) != null, "a bare block won't do for a car");
            check(helper, !Assembly.fit(player, car, item("crank_cast"), PartSlot.CRANKSHAFT) && car.build().isEmpty(), "nor a crank");
            ItemStack engine = stand.take();
            check(helper, Assembly.fit(player, car, engine, PartSlot.ENGINE) && car.build().get(PartSlot.ENGINE).inside().size() == 11
                    && car.build().get(PartSlot.ENGINE).color() == turned, "a finished one goes in, with everything in it");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** An engine from before they came apart is just what it was; and its block with stock parts is the same engine. */
    @GameTest(template = EMPTY)
    public static void onePieceEnginesStayAsTheyWere(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            Build build = Examples.of(type);
            Fitted engine = build.get(PartSlot.ENGINE);
            boolean electric = engine.part().stat("fuel") == 2.0F;
            double adds = 0.0;
            for (PartSlot slot : electric ? List.<PartSlot>of() : List.of(PartSlot.BOOST, PartSlot.INTAKE, PartSlot.IGNITION, PartSlot.EXHAUST, PartSlot.EXHAUST_TIPS)) {
                Fitted on = build.get(slot);
                adds += on == null ? slot == PartSlot.EXHAUST ? 0.02 : 0.0 : on.part().stat("power") * on.grade().quality;
            }
            BuildStats stats = new BuildStats(FrameKind.of(type), build);
            near(helper, stats.horsepower, engine.part().stat("hp") * engine.grade().quality * (1.0 + adds), type.id() + " makes what it did");
            near(helper, stats.engine.burn, 1.0, type.id() + " burns what it did");
            near(helper, stats.engine.heat, 1.0, type.id() + " runs as hot as it did");
        }
        List<String> blowers = List.of("turbo_single", "turbo_twin", "supercharger_roots", "supercharger_centrifugal");
        FrameKind frame = FrameKind.of(CarType.HAULER_FRAME);
        for (CustomPart block : blocks()) {
            for (Grade grade : Grade.values()) {
                Fitted one = new Fitted(whole(block), grade, PartKind.ENGINE.bolts, Fitted.PRIMER);
                Fitted many = Engines.stock(block, grade);
                near(helper, power(many, Build.EMPTY).horsepower, power(one, Build.EMPTY).horsepower, block.id() + " " + grade + " makes the same");
                near(helper, power(many, Build.EMPTY).peakRpm, power(one, Build.EMPTY).peakRpm, block.id() + " at the same revs");
                double mass = new BuildStats(frame, Build.EMPTY.with(PartSlot.ENGINE, one)).mass;
                check(helper, Math.abs(new BuildStats(frame, Build.EMPTY.with(PartSlot.ENGINE, many)).mass - mass) < 6.0, block.id() + " weighs about the same");
            }
            for (String blower : blowers) {
                Build on = Build.EMPTY.with(PartSlot.BOOST, Fitted.tight(part(blower)));
                check(helper, !power(Fitted.tight(whole(block)), on).isOverstrained() && !power(Engines.stock(block, Grade.STOCK), on).isOverstrained(),
                        block.id() + " takes a " + blower + " as it comes");
            }
        }
        // A car saved before there was anything inside an engine reads as it did, and one now is written the same way.
        Fitted v8 = Fitted.tight(part("engine_v8"));
        Build old = Build.EMPTY.with(PartSlot.ENGINE, v8);
        Tag saved = Build.CODEC.encodeStart(NbtOps.INSTANCE, old).getOrThrow();
        check(helper, !saved.toString().contains("inside") && !saved.toString().contains("setting"), "nothing new is written for it: " + saved);
        check(helper, Build.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(old), "and it reads back");
        helper.succeed();
    }

    /** A rusty engine off a wreck opens up into rusty parts, and a wire brush cleans them one by one, or all at once on the car. */
    @GameTest(template = EMPTY)
    public static void rustyEnginesBrushUp(GameTestHelper helper) {
        for (int rust = Rust.CLEAN; rust <= Rust.ROTTEN; rust++) {
            Fitted one = Fitted.tight(part("engine_v8")).withRust(rust);
            Fitted many = Engines.opened(one);
            check(helper, many.rust() == rust && many.worstRust() == rust && many.inside().rusty() == (rust == Rust.CLEAN ? 0 : many.inside().size()),
                    "what's in it is as rusty as it was, at " + rust);
            near(helper, power(many, Build.EMPTY).horsepower, power(one, Build.EMPTY).horsepower, "and it makes the same at " + rust);
        }
        Fitted rusty = Engines.opened(Fitted.tight(part("engine_v8")).withRust(Rust.RUSTY));
        Build on = Build.EMPTY.with(PartSlot.ENGINE, rusty);
        Tag saved = Build.CODEC.encodeStart(NbtOps.INSTANCE, on).getOrThrow();
        check(helper, Build.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(on), "it's saved, rust and all");

        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            EngineStandBlockEntity stand = stand(helper, new BlockPos(4, 1, 4));
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            stand.put(CustomPartItem.stack(Fitted.tight(part("engine_v8")).withRust(Rust.RUSTY)));
            int all = stand.rustLeft();
            check(helper, all == Engines.slots(part("block_v8")).size() + 1, "all of it is rusty: " + all);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WIRE_BRUSH.get()));
            check(helper, !Assembly.brush(player, stand, player.getMainHandItem(), PartSlot.CRANKSHAFT), "the crank can't be got at");
            for (PartSlot slot : new PartSlot[] {PartSlot.COVERS, null}) {
                for (int i = 0; i < 2 * Rust.STROKES; i++) {
                    check(helper, Assembly.brush(player, stand, player.getMainHandItem(), slot), "a stroke at " + slot);
                }
                check(helper, stand.rust(slot) == Rust.CLEAN && --all == stand.rustLeft(), slot + " is clean, and nothing else: " + stand.rustLeft());
            }

            CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.MIDSIZE_FRAME);
            car.setBuild(Examples.of(CarType.MIDSIZE_FRAME).with(PartSlot.ENGINE, stand.engine()).without(PartSlot.HOOD));
            check(helper, car.rust(PartSlot.ENGINE) == Rust.RUSTY && car.rustLeft() == 1, "a clean block with rust in it still needs brushing");
            while (car.rust(PartSlot.ENGINE) > Rust.CLEAN && !player.getMainHandItem().isEmpty()) {
                check(helper, Assembly.brush(player, car, player.getMainHandItem(), PartSlot.ENGINE), "a stroke at the engine");
            }
            check(helper, car.rustLeft() == 0 && car.build().get(PartSlot.ENGINE).inside().size() == rusty.inside().size(), "and then it's clean all through");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Different parts, different engines: every one of them does something, and there's a price for most of it. */
    @GameTest(template = EMPTY)
    public static void everyPartMakesItsOwnEngine(GameTestHelper helper) {
        Fitted v8 = Engines.stock(part("block_v8"), Grade.STOCK);
        EnginePower stock = power(v8, Build.EMPTY);
        EnginePower race = power(swapped(v8, "cam_race"), Build.EMPTY);
        check(helper, race.torque(2500.0) < stock.torque(2500.0) && race.lope > stock.lope && race.burn > stock.burn, "a race cam has nothing down low");
        Fitted fast = swapped(swapped(swapped(swapped(v8, "cam_race"), "valves_titanium"), "rods_titanium"), "crank_light");
        check(helper, power(fast, Build.EMPTY).redline > stock.redline * 1.05 && power(fast, Build.EMPTY).horsepower > race.horsepower, "and wants revs");
        EnginePower towing = power(swapped(v8, "cam_torque"), Build.EMPTY);
        check(helper, towing.torque(2000.0) > stock.torque(2000.0) && towing.peakRpm < stock.peakRpm, "a towing cam has it all down there");
        check(helper, power(swapped(v8, "crank_stroker"), Build.EMPTY).mostTorque()[0] > stock.mostTorque()[0] * 1.05, "a stroker's a bigger engine");
        check(helper, power(swapped(v8, "heads_ported"), Build.EMPTY).horsepower > stock.horsepower * 1.05, "ported heads breathe");
        EnginePower squeezed = power(swapped(v8, "pistons_race"), Build.EMPTY);
        check(helper, squeezed.horsepower > stock.horsepower && squeezed.compression > stock.compression && squeezed.knock > stock.knock, "squeeze makes power, and knock");
        // Boost: as strong as its weakest part.
        Fitted strong = swapped(swapped(swapped(swapped(v8, "crank_forged"), "rods_forged"), "pistons_forged"), "gasket_copper");
        check(helper, power(strong, Build.EMPTY).goodFor > stock.goodFor * 1.5, "forged parts hold more boost: " + power(strong, Build.EMPTY).goodFor);
        check(helper, power(swapped(strong, "gasket_composite"), Build.EMPTY).weakest == PartSlot.GASKETS, "but not with paper gaskets");
        // Whatever's in it, it's worth more than its block; and no two parts of a kind are the same.
        List<CustomPart> inner = CustomParts.ALL.stream().filter(part -> part.group() == PartKind.Group.ENGINE && !part.isBlock()).toList();
        check(helper, inner.size() == 72, "seventy-two parts to choose from: " + inner.size());
        for (CustomPart one : inner) {
            for (CustomPart other : inner) {
                check(helper, one == other || one.kind() != other.kind() || one.kind() == PartKind.COVERS || !one.stats().equals(other.stats()) || one.mass() != other.mass(),
                        one.id() + " is as good as " + other.id());
            }
        }
        for (Fitted engine : Examples.engines()) {
            EnginePower power = power(engine, Build.EMPTY);
            check(helper, Engines.isFinished(engine) && power.horsepower > power(Engines.stock(engine.part(), Grade.STOCK), Build.EMPTY).horsepower * 0.8,
                    "an example: " + engine.part().id());
        }
        helper.succeed();
    }

    /** Too much boost for what's in it, and the weakest part's gone, unless the server says not. */
    @GameTest(template = EMPTY)
    public static void enginesBlow(GameTestHelper helper) {
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.CRUISER_FRAME);
        Build build = Examples.of(CarType.CRUISER_FRAME).with(PartSlot.ENGINE, Engines.stock(part("block_v8"), Grade.STOCK));
        car.setBuild(build);
        car.setCondition(CarCondition.NEW);
        for (int i = 0; i < 200; i++) {
            check(helper, !car.strainEngine(1000.0), "a stock one's fine");
        }
        Build boosted = build.with(PartSlot.BOOST, Fitted.tight(part("turbo_twin")).withSetting(6));
        car.setBuild(boosted);
        PartSlot weakest = car.stats().engine.weakest;
        check(helper, car.stats().engine.isOverstrained() && weakest != null && car.stats().engine.wear > 3.0, "twin turbos turned right up are too much for it");
        CarsConfig.ENGINE_FAILURES.set(false);
        try {
            check(helper, !car.strainEngine(1000.0), "unless nothing's to break");
        } finally {
            CarsConfig.ENGINE_FAILURES.set(true);
        }
        check(helper, car.strainEngine(1000.0) && !car.build().get(PartSlot.ENGINE).inside().has(weakest) && !car.canRun(), "it blows, and the weakest part's gone");
        check(helper, car.condition().engine() < 0.7F && car.stats().problems.stream().anyMatch(problem -> problem.slot() == weakest), "and it says which");
        // One in one piece is worn out.
        car.setCondition(CarCondition.NEW);
        car.setBuild(boosted.with(PartSlot.ENGINE, Fitted.tight(part("engine_v8"))));
        check(helper, car.strainEngine(1000.0) && car.condition().engine() == 0.0F && car.build().has(PartSlot.ENGINE), "a factory one's scrap");
        // With its covers off, it leaks.
        check(helper, new BuildStats(car.frame(), build.with(PartSlot.ENGINE, Engines.stock(part("block_v8"), Grade.STOCK).withInside(
                build.get(PartSlot.ENGINE).inside().without(PartSlot.COVERS)))).canRun(), "it runs with no valve covers");
        car.discard();
        helper.succeed();
    }

    /** What the dyno sets: what each does, and that it stays set. */
    @GameTest(template = EMPTY)
    public static void dialsSetTheCar(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.CRUISER_FRAME);
        Build build = Examples.of(CarType.CRUISER_FRAME).with(PartSlot.BOOST, Fitted.tight(part("turbo_single")))
                .with(PartSlot.TRANSMISSION, Fitted.tight(part("transmission_sequential"))).with(PartSlot.MUFFLER, Fitted.tight(part("muffler_race")))
                .with(PartSlot.FRONT_SUSPENSION, Fitted.tight(part("suspension_coilover"))).with(PartSlot.REAR_SUSPENSION, Fitted.tight(part("suspension_coilover")));
        BuildStats stock = new BuildStats(frame, build);
        for (Dial dial : Dial.ALL) {
            if (dial == Dial.CURRENT) {
                check(helper, !dial.isOn(build), "a V8 has no current to turn up");
                continue; // (see ElectricGameTests)
            }
            check(helper, dial.isOn(build) && dial.get(build) == 0 && dial.least(build) < 0 && dial.most(build) > 0, dial.id() + " can be set");
            check(helper, dial.get(dial.set(build, 99)) == dial.most(build) && dial.get(dial.set(build, -99)) == dial.least(build), dial.id() + " only goes so far");
        }
        Build mild = Examples.of(CarType.CRUISER_FRAME); // (the other one only spins its tires)
        BuildStats tall = new BuildStats(frame, Dial.GEARING.set(mild, 4));
        BuildStats shorter = new BuildStats(frame, Dial.GEARING.set(mild, -4));
        check(helper, tall.gearSpeed > shorter.gearSpeed && tall.acceleration < shorter.acceleration, "long gears go faster, and pull less: " + tall.gearSpeed + " "
                + shorter.gearSpeed + ", " + tall.acceleration + " " + shorter.acceleration);
        BuildStats blown = new BuildStats(frame, Dial.BOOST.set(build, 4));
        check(helper, blown.horsepower > stock.horsepower && blown.engine.strain > stock.engine.strain && blown.engine.knock > stock.engine.knock, "boost makes power, and strain");
        BuildStats early = new BuildStats(frame, Dial.TIMING.set(build, 3));
        check(helper, early.horsepower > stock.horsepower && early.engine.knock > stock.engine.knock, "timing too");
        BuildStats rich = new BuildStats(frame, Dial.MIXTURE.set(build, 2));
        BuildStats lean = new BuildStats(frame, Dial.MIXTURE.set(build, -2));
        check(helper, rich.engine.knock < stock.engine.knock && rich.fuelPerBlock > stock.fuelPerBlock && rich.heat < stock.heat, "rich is safe, and thirsty");
        check(helper, lean.fuelPerBlock < stock.fuelPerBlock && lean.heat > stock.heat, "lean's the other way");
        BuildStats low = new BuildStats(frame, Dial.REAR_HEIGHT.set(Dial.FRONT_HEIGHT.set(build, -3), -3));
        check(helper, low.grip >= stock.grip && low.turnRate >= stock.turnRate, "low corners better");

        // Off the car, on another, in a save and in a blueprint's code: it's still set.
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.CRUISER_FRAME);
        Build set = Dial.BOOST.set(Dial.GEARING.set(build, 3), 2).with(PartSlot.ENGINE, Examples.engines().getFirst());
        car.setBuild(set);
        CompoundTag tag = new CompoundTag();
        car.saveWithoutId(tag);
        car.setBuild(Build.EMPTY);
        car.load(tag);
        check(helper, car.build().equals(set), "saved and loaded: " + car.build());
        ItemStack turbo = CustomPartItem.stack(set.get(PartSlot.BOOST));
        check(helper, CustomPartItem.fitted(turbo, 0).setting() == 2, "the turbo keeps its boost off the car");
        Blueprint plan = new Blueprint("Tuned", "someone", CarType.CRUISER_FRAME, set, 0x335577, Livery.PLAIN);
        String code = plan.code();
        check(helper, code.length() < Blueprint.LONGEST_CODE / 4, "its code's not too long to paste: " + code.length());
        Blueprint read = Blueprint.read(code).blueprint();
        check(helper, read != null && read.build().get(PartSlot.ENGINE).inside().size() == 11 && Dial.BOOST.get(read.build()) == 2 && read.stats().canRun(),
                "a blueprint has the engine and the tune in it");
        ShoppingList list = ShoppingList.of(plan, null, List.of());
        ShoppingList some = ShoppingList.of(plan, null, List.of(CustomPartItem.stack(set.get(PartSlot.ENGINE))));
        check(helper, list.missing() == set.size() + 11 + 1 && some.missing() == list.missing() - 12, "and all of its parts on the list: " + list.missing() + " " + some.missing());
        car.setBuild(set);
        check(helper, ShoppingList.of(plan, car, List.of()).missing() == 0, "with none to get for the car itself");
        check(helper, Worth.of(car).parts().getOrDefault(PartKind.Group.ENGINE, 0L) > Math.round(100 * Worth.part(new Fitted(part("block_v8"), Grade.STOCK, 0, 0))),
                "what's in it is worth something");
        car.discard();
        helper.succeed();
    }

    /** A car on the rollers: how things stand, a run, what it comes to, and who may touch it. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void dynoMeasuresACar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        Runnable done = () -> {
            leave(helper, player);
            leave(helper, other);
        };
        run(helper, done, () -> {
            BlockPos at = new BlockPos(1, 1, 4);
            helper.setBlock(at, ModBlocks.DYNO.get().defaultBlockState());
            DynoBlockEntity dyno = (DynoBlockEntity) helper.getBlockEntity(at);
            player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(at.north())));
            other.moveTo(player.position());
            check(helper, dyno.status(player) == DynoBlockEntity.Status.NO_ROLLERS, "a dyno needs rollers: " + dyno.status(player));
            for (int x = 3; x <= 5; x++) {
                helper.setBlock(new BlockPos(x, 1, 4), ModBlocks.DYNO_ROLLERS.get().defaultBlockState());
            }
            for (int i = 0; i < 12; i++) {
                helper.getLevel().setBlockAndUpdate(helper.absolutePos(new BlockPos(3, 1, 4)), ModBlocks.DYNO_ROLLERS.get().defaultBlockState());
            }
        });
        helper.runAfterDelay(12, () -> run(helper, done, () -> {
            DynoBlockEntity dyno = (DynoBlockEntity) helper.getBlockEntity(new BlockPos(1, 1, 4));
            check(helper, dyno.status(player) == DynoBlockEntity.Status.NO_CAR, "and a car: " + dyno.status(player));
            CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.CRUISER_FRAME);
            // Its back wheels on the rollers, near enough.
            Vec3 middle = helper.absoluteVec(new Vec3(4.5, 1.2, 4.5));
            car.moveTo(middle.x + 0.3, middle.y, middle.z + car.frame().rearAxle / 16.0 + 0.2, 0.0F, 0.0F);
            Build build = Examples.of(CarType.CRUISER_FRAME).with(PartSlot.ENGINE, Examples.engines().getFirst())
                    .with(PartSlot.BOOST, Fitted.tight(part("supercharger_centrifugal")));
            car.setBuild(build.without(PartSlot.BATTERY));
            car.setOwner(player);
            check(helper, dyno.car() == car, "there's a car on it");
            check(helper, dyno.status(player) == DynoBlockEntity.Status.UNFINISHED && !dyno.start(player), "that isn't finished: " + dyno.status(player));
            car.setBuild(build);
            car.setCharge(1.0F);
            check(helper, dyno.status(player) == DynoBlockEntity.Status.NO_FUEL, "or has no fuel in it: " + dyno.status(player));
            car.setFuel(car.tankCapacity());
            check(helper, dyno.status(other) == DynoBlockEntity.Status.NOT_YOURS && !dyno.start(other), "someone else's car: " + dyno.status(other));
            check(helper, dyno.status(player) == DynoBlockEntity.Status.READY, "ready: " + dyno.status(player));
            DynoMenu strangers = DynoMenu.create(1, other, dyno);
            strangers.act(other, Dial.BOOST.ordinal(), 2);
            check(helper, Dial.BOOST.get(car.build()) == 0, "nor can they set it");
            DynoMenu menu = DynoMenu.create(1, player, dyno);
            menu.act(player, Dial.BOOST.ordinal(), 1);
            check(helper, Dial.BOOST.get(car.build()) == 1 && menu.carId() == car.getId(), "its owner can");
            menu.act(player, DynoActionPayload.RUN, 0);
            check(helper, dyno.isRunning() && car.isOnDyno() && Math.abs(car.getX() - middle.x) < 0.01, "off it goes, square on the rollers: " + (car.getX() - middle.x));
            menu.act(player, Dial.BOOST.ordinal(), 3);
            check(helper, Dial.BOOST.get(car.build()) == 1, "with no fiddling in the middle of it");
        }));
        helper.runAfterDelay(12 + DynoBlockEntity.WARM + 60, () -> run(helper, done, () -> {
            DynoBlockEntity dyno = (DynoBlockEntity) helper.getBlockEntity(new BlockPos(1, 1, 4));
            CustomCar car = dyno.car();
            check(helper, car != null && dyno.isRunning() && car.isEngineRunning() && car.enginePace() > 0.3 && !car.isMoving(), "it runs, standing still");
            check(helper, car.turns(2) && !car.turns(0), "with only the wheels it drives turning");
        }));
        helper.runAfterDelay(12 + DynoBlockEntity.WARM + DynoBlockEntity.SWEEP + DynoBlockEntity.COAST + 8, () -> {
            run(helper, done, () -> {
                DynoBlockEntity dyno = (DynoBlockEntity) helper.getBlockEntity(new BlockPos(1, 1, 4));
                CustomCar car = dyno.car();
                check(helper, car != null && !dyno.isRunning() && dyno.run() != null && !dyno.run().blew(), "and stops by itself");
                float most = dyno.run().power()[dyno.run().peakPower()];
                double wheels = car.stats().wheelPower;
                check(helper, Math.abs(most - wheels) < wheels * 0.03, "it made " + most + " of the " + wheels + " hp it drives with");
                check(helper, car.fuel() < car.tankCapacity() && !car.isOnDyno(), "on its own fuel: " + car.fuel() + " of " + car.tankCapacity()
                        + (car.isOnDyno() ? ", still on it" : ""));
                CompoundTag tag = dyno.saveWithoutMetadata(helper.getLevel().registryAccess());
                check(helper, tag.contains("Run"), "the run's kept");
                car.discard();
            });
            done.run();
            helper.succeed();
        });
    }
}
