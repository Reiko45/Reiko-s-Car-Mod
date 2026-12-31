package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.cars.custom.Workpiece;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Custom cars: building one by hand, bolt by bolt, on every frame; what has to go on before what; what the parts make of the
 * car; heat, batteries and nitrous; loose parts falling off; and keeping it all when it's picked up.
 */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CustomCarGameTests {
    private static final String EMPTY = "empty";

    private CustomCarGameTests() {
    }

    static CustomCar car(GameTestHelper helper, CarType type) {
        return (CustomCar) CarGameTests.car(helper, type);
    }

    static ItemStack item(String id) {
        return new ItemStack(ModItems.customPart(CustomParts.get(id)));
    }

    static List<CarType> frames() {
        return java.util.Arrays.stream(CarType.values()).filter(CarType::isCustom).toList();
    }

    /** Puts {@code part} on by hand and does its bolts up. */
    static void fit(GameTestHelper helper, ServerPlayer player, Workpiece car, PartSlot slot, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        String name = CustomPartItem.of(stack).id() + " in " + slot.id();
        check(helper, Assembly.fit(player, car, stack, slot), name + " goes on the " + car.workName().getString());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
        int bolts = car.build().get(slot).part().kind().bolts;
        for (int i = 0; i < bolts; i++) {
            check(helper, Assembly.tighten(player, car, slot), "a turn of the wrench on " + name);
        }
        check(helper, car.build().get(slot).isTight() && !Assembly.tighten(player, car, slot), name + " is tight after " + bolts);
    }

    /** Every example, built from the bare frame a part at a time in any order that works, taken apart to nothing again. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyFrameBuildsByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            for (CarType type : frames()) {
                Build wanted = Examples.of(type);
                CustomCar car = car(helper, type);
                car.setOwner(player);
                check(helper, !car.canRun() && car.seatCount() == 0, "a bare frame doesn't go");
                List<PartSlot> left = new ArrayList<>(wanted.slots());
                while (!left.isEmpty()) {
                    int before = left.size();
                    for (PartSlot slot : List.copyOf(left)) {
                        if (Assembly.refusal(car.frame(), car.build(), slot, wanted.part(slot)) == null) {
                            fit(helper, player, car, slot, CustomPartItem.stack(wanted.get(slot)));
                            left.remove(slot);
                        }
                    }
                    if (left.size() == before) {
                        PartSlot stuck = left.getFirst();
                        helper.fail(type.id() + ": " + stuck.id() + " won't go on: "
                                + Assembly.refusal(car.frame(), car.build(), stuck, wanted.part(stuck)).getString());
                    }
                }
                Build asItems = wanted; // (what's not painted has no color of its own once it's an item)
                for (PartSlot slot : wanted.slots()) {
                    ItemStack stack = CustomPartItem.stack(wanted.get(slot));
                    asItems = asItems.with(slot, CustomPartItem.fitted(stack, wanted.get(slot).bolts()));
                    check(helper, CustomPartItem.color(stack) == wanted.get(slot).color() || !Assembly.takesPaint(car.layout(), slot),
                            stack.getHoverName().getString() + " keeps its paint off the car");
                }
                check(helper, car.build().equals(asItems), type.id() + " is what was built");
                check(helper, car.stats().problems.isEmpty() && car.canRun(), type.id() + " runs: " + car.stats().problems);
                check(helper, car.seatCount() >= (type.isLittle() || type.isFarmFrame() ? 1 : 2), type.id() + " has seats");
                // And off again, down to the frame.
                for (int round = 0; round < 12 && !car.build().isEmpty(); round++) {
                    for (PartSlot slot : List.copyOf(car.build().slots())) {
                        for (int i = 0; i < 8 && car.build().has(slot) && Assembly.stuck(car.frame(), car.build(), slot) == null; i++) {
                            Assembly.loosen(player, car, slot);
                        }
                    }
                }
                check(helper, car.build().isEmpty(), type.id() + " comes apart: " + car.build());
                car.discard();
                player.getInventory().clearContent();
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void partsGoOnInOrder(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, CarType.MIDSIZE_FRAME);
            car.setOwner(player);
            check(helper, !Assembly.fit(player, car, item("intake_stock"), PartSlot.INTAKE), "no intake before the engine");
            check(helper, !Assembly.fit(player, car, item("tire_standard"), PartSlot.TIRE_FL), "no tire without a rim");
            check(helper, !Assembly.fit(player, car, item("engine_big_v8"), PartSlot.ENGINE), "a big-block's too big for a midsize");
            ItemStack engines = item("engine_v8");
            engines.setCount(2);
            check(helper, Assembly.fit(player, car, engines, PartSlot.ENGINE), "a V8 fits");
            helper.assertValueEqual(engines.getCount(), 1, "using one up");
            check(helper, !Assembly.fit(player, car, engines, PartSlot.ENGINE), "but not two");
            helper.assertValueEqual(car.build().get(PartSlot.ENGINE).bolts(), 0, "finger-tight");
            Assembly.fit(player, car, item("front_boxy"), PartSlot.FRONT_END);
            Assembly.fit(player, car, item("supercharger_roots"), PartSlot.BOOST);
            Assembly.fit(player, car, item("intake_stacks"), PartSlot.INTAKE);
            check(helper, !Assembly.fit(player, car, item("hood_flat"), PartSlot.HOOD), "the hood won't shut on a blower with stacks on it");
            check(helper, Assembly.fit(player, car, item("hood_cutout"), PartSlot.HOOD), "unless there's a hole in it");
            Assembly.loosen(player, car, PartSlot.INTAKE);
            check(helper, !car.build().has(PartSlot.INTAKE), "which is also the way in");
            Assembly.loosen(player, car, PartSlot.BOOST);
            Assembly.loosen(player, car, PartSlot.HOOD);
            check(helper, Assembly.fit(player, car, item("hood_flat"), PartSlot.HOOD), "a flat hood goes on without them");
            check(helper, !Assembly.fit(player, car, item("intake_stock"), PartSlot.INTAKE), "and then it's in the way");
            check(helper, !Assembly.loosen(player, car, PartSlot.FRONT_END) && car.build().has(PartSlot.FRONT_END), "the front end holds the hood up");
            helper.assertValueEqual(player.getInventory().countItem(ModItems.customPart(CustomParts.get("intake_stacks"))), 1, "the stacks came back");

            // A stranger can't touch it.
            ServerPlayer other = join(helper);
            run(helper, () -> leave(helper, other), () -> check(helper, !Assembly.loosen(other, car, PartSlot.HOOD), "someone else's car"));
            leave(helper, other);

            // Colors: one part, then the lot.
            ItemStack red = new ItemStack(Items.RED_DYE, 4);
            check(helper, Assembly.paint(player, car, red, PartSlot.HOOD, false), "red paint on the hood");
            int painted = car.build().get(PartSlot.HOOD).color();
            check(helper, painted != Fitted.PRIMER && car.build().get(PartSlot.FRONT_END).color() == Fitted.PRIMER, "only on the hood");
            check(helper, Assembly.paint(player, car, red, null, true) && car.color() == painted
                    && car.build().get(PartSlot.FRONT_END).color() == painted, "then all over");
            check(helper, !Assembly.paint(player, car, red, null, true) && red.getCount() == 2, "and no more dye once it is");
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void partsMakeTheCar(GameTestHelper helper) {
        for (CarType type : frames()) {
            BuildStats stats = new BuildStats(FrameKind.of(type), Examples.of(type));
            String line = "%s: class %s %d, %.0f hp (%.0f), %.0f kg, top %.2f, accel %.4f, brakes %.3f, turn %.1f, grip %.2f, heat %.2f, tank %.0f, %.0f/block, rows %d, carry %.2f, tow %s"
                    .formatted(type.id(), stats.letter(), stats.score, stats.horsepower, stats.wheelPower, stats.mass, stats.topSpeed, stats.acceleration,
                            stats.braking, stats.turnRate, stats.grip, stats.heat, stats.tank, stats.fuelPerBlock, stats.storageRows, stats.carry, stats.towBall);
            com.mojang.logging.LogUtils.getLogger().info(line);
            check(helper, stats.topSpeed > (type.isFarmFrame() ? 0.3 : 0.5) && stats.acceleration > (type.isFarmFrame() ? 0.0015 : 0.004) && stats.topSpeed <= BuildStats.FASTEST && stats.braking > 0.015
                    && stats.turnRate > 1.5 && stats.heat < 1.15 && stats.tank / stats.fuelPerBlock > 1000.0, line);
        }
        Build sedan = Examples.of(CarType.MIDSIZE_FRAME);
        FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
        BuildStats stock = new BuildStats(frame, sedan);
        BuildStats v8 = new BuildStats(frame, sedan.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_v8"))));
        check(helper, v8.topSpeed > stock.topSpeed && v8.heat > stock.heat && v8.fuelPerBlock > stock.fuelPerBlock, "a V8's faster, hotter and thirstier");
        check(helper, v8.limitedBy == PartSlot.TRANSMISSION || v8.limitedBy == null, "limited by nothing but the gearbox");
        Build junk = Build.of(sedan.slots().stream().collect(java.util.stream.Collectors.toMap(slot -> slot, slot -> {
            Fitted fitted = sedan.get(slot);
            return new Fitted(fitted.part(), Grade.JUNK, fitted.bolts(), fitted.color());
        })));
        BuildStats bad = new BuildStats(frame, junk);
        check(helper, bad.score < stock.score && bad.canRun(), "junk parts make a worse car, but a car: " + bad.score + " " + stock.score);
        BuildStats loose = new BuildStats(frame, sedan.with(PartSlot.ENGINE, sedan.get(PartSlot.ENGINE).withBolts(2)));
        check(helper, !loose.canRun(), "a loose engine won't do");
        BuildStats electric = new BuildStats(frame, sedan.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_electric"))));
        check(helper, electric.fuel == FuelType.ELECTRIC && electric.tank == 0.0 && !electric.canRun(), "a motor needs a battery pack");
        helper.succeed();
    }

    /** From a rust bucket to the best there is: the lowest and the highest class are both there to be built. */
    @GameTest(template = EMPTY)
    public static void classesRunFromWorstToBest(GameTestHelper helper) {
        CarType micro = CarType.MICRO_FRAME;
        BuildStats worst = new BuildStats(FrameKind.of(micro), graded(Examples.of(micro).with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_i3"))),
                Grade.JUNK));
        check(helper, worst.canRun() && worst.letter().equals("F"), "junk on a micro car: " + worst.letter() + " " + worst.score);
        CarType sport = CarType.SPORT_FRAME;
        BuildStats best = new BuildStats(FrameKind.of(sport), graded(Examples.of(sport), Grade.RACE));
        check(helper, best.canRun() && best.letter().equals("S"), "race parts on a sport car: " + best.letter() + " " + best.score);
        helper.succeed();
    }

    /** {@code build} with everything that comes in grades made to {@code grade}. */
    private static Build graded(Build build, Grade grade) {
        return Build.of(build.slots().stream().collect(java.util.stream.Collectors.toMap(slot -> slot, slot -> {
            Fitted fitted = build.get(slot);
            return fitted.part().kind().graded ? new Fitted(fitted.part(), grade, fitted.bolts(), fitted.color()) : fitted;
        })));
    }

    /** Makes parts at the Parts Bench out of what's in the player's pockets. */
    @GameTest(template = EMPTY)
    public static void partsBenchMakesParts(GameTestHelper helper) {
        var recipes = PartRecipe.sorted(helper.getLevel().getRecipeManager());
        for (CarType type : frames()) {
            check(helper, recipes.stream().anyMatch(holder -> holder.value().result(Grade.STOCK).is(ModItems.car(type))), "the bench makes a " + type.id());
        }
        for (CustomPart part : CustomParts.ALL) {
            // (A panel that's shaped by hand is made at the Sheet Metal Bench instead, and a rim or a tire of your own at its own machines.)
            boolean elsewhere = part.isHandmade() || com.reiko.cars.sheet.Panel.of(part) != null;
            check(helper, elsewhere != recipes.stream().anyMatch(holder -> CustomPartItem.of(holder.value().result(Grade.STOCK)) == part), "the bench makes a " + part.id());
        }
        for (var holder : recipes) {
            for (Grade grade : Grade.values()) {
                for (var material : holder.value().materials(grade)) {
                    check(helper, material.getItems().length > 0 && !material.getItems()[0].is(net.minecraft.world.item.Items.BARRIER),
                            holder.id() + " takes something there is: " + java.util.Arrays.toString(material.getItems()));
                }
            }
        }
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (String id : List.of("engine_v8", "tire_standard")) {
                int index = 0;
                while (CustomPartItem.of(recipes.get(index).value().result(Grade.STOCK)) != CustomParts.get(id)) {
                    index++;
                }
                PartRecipe recipe = recipes.get(index).value();
                for (Grade grade : recipe.isGraded() ? List.of(Grade.values()) : List.of(Grade.STOCK)) {
                    for (int times : new int[] {1, PartsBenchMenu.SET}) {
                        makeParts(helper, player, index, recipe, grade, times);
                    }
                }
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Gives {@code player} exactly what {@code times} of a part take, and has the bench make them. */
    private static void makeParts(GameTestHelper helper, ServerPlayer player, int index, PartRecipe recipe, Grade grade, int times) {
        player.getInventory().clearContent();
        PartsBenchMenu menu = new PartsBenchMenu(1, player.getInventory());
        for (var material : recipe.materials(grade)) {
            for (int left = material.count() * times; left > 0; left -= 64) {
                player.getInventory().add(material.getItems()[0].copyWithCount(Math.min(left, 64)));
            }
        }
        CustomPart part = CustomPartItem.of(recipe.result(grade));
        String what = times + " " + grade + " " + part.id();
        int button = PartsBenchMenu.button(index, grade, times > 1);
        check(helper, menu.clickMenuButton(player, button), "enough for " + what);
        int made = player.getInventory().items.stream().filter(stack -> CustomPartItem.of(stack) == part && CustomPartItem.fitted(stack, 0).grade() == grade)
                .mapToInt(ItemStack::getCount).sum();
        int all = player.getInventory().items.stream().mapToInt(ItemStack::getCount).sum();
        check(helper, made == times && all == times, "made " + made + " of " + what + ", with nothing left over: " + all);
        check(helper, !menu.clickMenuButton(player, button), "nothing to make more with: " + what);
    }

    /** Points at parts from outside the car, as a player would. */
    @GameTest(template = EMPTY)
    public static void lookingFindsParts(GameTestHelper helper) {
        CustomCar car = car(helper, CarType.PICKUP_FRAME);
        car.setBuild(Examples.of(CarType.PICKUP_FRAME));
        car.setYRot(37.0F);
        Layout layout = car.layout();
        for (PartSlot slot : List.of(PartSlot.DOOR_FL, PartSlot.DOOR_FR, PartSlot.HOOD, PartSlot.TIRE_RL, PartSlot.REAR_BODY, PartSlot.ROOF)) {
            float[] middle = layout.middle(slot, car.build().part(slot));
            Vec3 at = PartPicker.toWorld(car, middle);
            // From outside, level with it (over it, for the hood and the roof).
            Vec3 out = slot == PartSlot.HOOD || slot == PartSlot.ROOF ? new Vec3(0.0, 3.0, 0.0)
                    : slot == PartSlot.REAR_BODY ? car.left().scale(3.0)
                    : car.left().scale(middle[0] < 0.0F ? 3.0 : -3.0);
            List<PartPicker.Hit> hits = PartPicker.along(car, layout, at.add(out), out.scale(-1.0), 5.0);
            check(helper, hits.stream().anyMatch(hit -> hit.slot() == slot), slot.id() + " is there to be seen: "
                    + hits.stream().map(hit -> hit.slot() + "").toList());
        }
        // A tire in hand goes to the corner that's pointed at.
        CustomPart tire = CustomParts.get("tire_mud");
        car.setBuild(car.build().without(PartSlot.TIRE_FL).without(PartSlot.TIRE_RR));
        for (PartSlot at : List.of(PartSlot.TIRE_RR, PartSlot.TIRE_RL)) {
            // From two blocks out to the side of it, looking straight at it.
            float[] middle = car.layout().middle(at, tire);
            double side = Math.signum(middle[0]);
            check(helper, Assembly.slotFor(car.layout(), tire, new Vec3(middle[0] + side * 32.0, middle[1], middle[2]), new Vec3(-side, 0.0, 0.0))
                    == PartSlot.TIRE_RR, "a tire goes on the wheel it's held to, or the nearest one that needs it");
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void customCarKeepsItsParts(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, CarType.CRUISER_FRAME);
            car.setBuild(Examples.of(CarType.CRUISER_FRAME).without(PartSlot.SPOILER));
            car.setFuel(100_000);
            car.setCharge(0.4F);
            car.setColor(0x123456);
            check(helper, car.storageRows() == 2, "two rows in the trunk: " + car.storageRows());
            car.bed().setItem(12, new ItemStack(Items.DIAMOND));
            CompoundTag saved = new CompoundTag();
            car.saveWithoutId(saved);
            CustomCar loaded = car(helper, CarType.CRUISER_FRAME);
            loaded.load(saved);
            check(helper, loaded.build().equals(car.build()) && Math.abs(loaded.fuel() - 100_000) < 1.0 && loaded.charge() == 0.4F, "saved and loaded");
            helper.assertValueEqual(loaded.bed().countItem(Items.DIAMOND), 1, "with what's in the trunk");
            ItemStack stack = car.toItem();
            check(helper, stack.get(ModDataComponents.BUILD.get()).equals(car.build()), "picked up with its parts on");
            CustomCar again = car(helper, CarType.CRUISER_FRAME);
            again.setUpFrom(stack);
            check(helper, again.build().equals(car.build()) && again.charge() == 0.4F, "and put down with them");
            // Taking the trunk off spills it.
            car.setBuild(car.build().without(PartSlot.REAR_BODY));
            check(helper, car.bed().isEmpty() && car.storageRows() == 0, "no trunk, no diamond in it");
            check(helper, !helper.getLevel().getEntitiesOfClass(ItemEntity.class, car.getBoundingBox().inflate(3.0),
                    dropped -> dropped.getItem().is(Items.DIAMOND)).isEmpty(), "it's on the ground");
            List.of(car, loaded, again).forEach(net.minecraft.world.entity.Entity::discard);
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Down the road with a small radiator, no alternator, and loose bolts. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void drivingItShowsHowItWasBuilt(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, CarType.COMPACT_FRAME);
            Build good = Examples.of(CarType.COMPACT_FRAME);
            Build bad = good.with(PartSlot.RADIATOR, new Fitted(CustomParts.get("radiator_small"), Grade.JUNK, 2, 0)).without(PartSlot.ALTERNATOR)
                    .with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_rotary")))
                    .with(PartSlot.FRONT_BUMPER, good.get(PartSlot.FRONT_BUMPER).withBolts(0)).with(PartSlot.DOOR_FL, good.get(PartSlot.DOOR_FL).withBolts(0));
            car.setBuild(bad);
            car.setOwner(player);
            car.setFuel(1.0E9);
            car.setCharge(1.0F);
            giveKey(player, car);
            player.startRiding(car, true);
            car.tick();
            check(helper, car.isEngineRunning(), "it runs all the same");
            Vec3 start = car.position();
            double top = car.topSpeed();
            Vec3 way = car.forward().scale(top);
            for (int i = 0; i < 1400; i++) {
                car.setPos(i % 8 < 4 ? car.position().add(way) : car.position().subtract(way));
                car.setFuel(1.0E9);
                car.tick();
            }
            check(helper, car.heat() > CustomCar.OVERHEATED, "it cooks itself: " + car.heat() + " with " + car.stats().heat);
            check(helper, car.topSpeed() < top, "and slows down for it");
            check(helper, car.condition().engine() < 0.99F, "which does the engine no good: " + car.condition().engine());
            check(helper, car.charge() < 0.9F, "nothing charges its battery: " + car.charge());
            check(helper, !car.build().has(PartSlot.FRONT_BUMPER) || !car.build().has(PartSlot.DOOR_FL), "and it's shed something");
            car.setCharge(0.0F);
            check(helper, !car.isEngineRunning(), "a flat battery stops it");
            player.stopRiding();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.REDSTONE, 2));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.charge() == 0.25F && car.canRun(), "till it's topped up");

            // A good one stays cool and in one piece, and nitrous is a shove in the back while it lasts.
            car.setPos(start);
            car.setBuild(good.with(PartSlot.NITROUS, Fitted.tight(CustomParts.get("nitrous_single"))));
            car.setCondition(CarCondition.NEW);
            car.setHeat(CustomCar.COLD);
            car.setNitrous(1.0F);
            car.setCharge(0.5F);
            car.setFuel(1.0E9);
            giveKey(player, car); // (the redstone took its place in hand)
            player.startRiding(car, true);
            way = car.forward().scale(car.topSpeed());
            double cruising = car.topSpeed();
            car.holdNitrous(true);
            for (int i = 0; i < 1200; i++) {
                car.setPos(i % 8 < 4 ? car.position().add(way) : car.position().subtract(way));
                car.setFuel(1.0E9);
                car.setService(com.reiko.cars.service.Service.NEW); // (or now and then its regulator goes, and it doesn't charge: that's for ServiceGameTests)
                car.tick();
                if (i == 20) {
                    check(helper, car.isBoosting() && car.topSpeed() > cruising * 1.1, "nitrous");
                }
            }
            check(helper, !car.isBoosting() && car.nitrous() == 0.0F, "all gone");
            check(helper, car.heat() < CustomCar.HOT && car.build().size() == good.size() + 1, "cool: " + car.heat() + ", and nothing fell off");
            check(helper, car.charge() > 0.5F, "charging as it goes");
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void crashesKnockPartsLoose(GameTestHelper helper) {
        CustomCar car = car(helper, CarType.MICRO_FRAME);
        Build whole = Examples.of(CarType.MICRO_FRAME);
        car.setBuild(whole);
        for (int i = 0; i < 6; i++) {
            car.crash(1.2);
        }
        Fitted bumper = car.build().get(PartSlot.FRONT_BUMPER);
        check(helper, bumper == null || !bumper.isTight(), "six hard knocks on the nose: the front bumper's loose, or gone");
        check(helper, car.build().get(PartSlot.REAR_BUMPER).isTight(), "the back one never felt it");
        car.discard();
        helper.succeed();
    }

    /** Every part can be picked on the Parts Bench and looked up in JEI, with something there to see. (An engine's insides crashed the game once.) */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyPartCanBeShownByItself(GameTestHelper helper) {
        for (CustomPart part : CustomParts.ALL) {
            com.reiko.cars.custom.Showing on = com.reiko.cars.custom.Showing.of(part);
            List<Layout.Piece> pieces = on.layout().pieces(on.slot(), part);
            check(helper, pieces.stream().anyMatch(piece -> piece.mesh.faces > 0), part.id() + " shows by itself in " + on.slot().id());
        }
        helper.succeed();
    }

    /** Every part there is has a shape for every frame it goes on, so nothing's ever fitted and not there to be seen. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyPartHasAShapeOnEveryFrame(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            Build whole = Examples.of(type).with(PartSlot.ENGINE, Fitted.tight(CustomParts.get(frame.bike ? "engine_vtwin" : "engine_i4")))
                    .with(PartSlot.EXHAUST, Fitted.tight(CustomParts.get(frame.bike ? "pipes_stock" : "exhaust_stock")));
            Layout gasoline = Layout.of(frame, whole);
            Layout electric = Layout.of(frame, whole.with(PartSlot.FUEL_TANK, Fitted.tight(CustomParts.get("pack_floor"))));
            Layout blown = Layout.of(frame, whole.with(PartSlot.BOOST, Fitted.tight(CustomParts.get("turbo_single"))).with(PartSlot.CHARGE_PIPES, Fitted.tight(CustomParts.get("chargepipe_rubber"))));
            Layout belted = Layout.of(frame, whole.with(PartSlot.BOOST, com.reiko.cars.gears.Cases.with(CustomParts.get("blowercase_compact"), Grade.STOCK)).with(PartSlot.CRANK_PULLEY, Fitted.tight(CustomParts.get("crankpulley_steel")))
                    .with(PartSlot.BLOWER_PULLEY, Fitted.tight(CustomParts.get("blowerpulley_steel"))));
            for (CustomPart part : CustomParts.ALL) {
                // (What goes in a battery case wants one there to go in.)
                Layout layout = part.kind() == PartKind.PACK_MODULE || part.kind() == PartKind.PACK_MANAGER || part.kind() == PartKind.PACK_COOLER ? electric
                        : part.kind().group == PartKind.Group.TURBO ? blown // (and pipes go from a turbo)
                        : part.kind() == PartKind.BLOWER_BELT ? belted : gasoline; // (and a belt goes round two pulleys)
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (slot.isInside()) {
                        continue; // (that's in an engine: see EngineGameTests)
                    }
                    if (!frame.takes(slot, part)) {
                        check(helper, layout.pieces(slot, part).isEmpty(), type.id() + " has no " + slot.id() + " for a " + part.id());
                        continue;
                    }
                    if (part.kind() == PartKind.TRACK) {
                        // (It takes the shape of whatever it goes round.)
                        for (String under : type.isSled() ? List.of("skid_trail", "skid_race", "skid_long") : List.of("rollers_tank", "rollers_sport", "rollers_half")) {
                            PartSlot rollers = com.reiko.cars.wild.Tracks.rollers(com.reiko.cars.wild.Tracks.side(slot));
                            List<Layout.Piece> links = Layout.of(frame, whole.with(rollers, Fitted.tight(CustomParts.get(under)))).pieces(slot, part);
                            if (links.size() < 10 || links.stream().anyMatch(piece -> piece.mesh.faces == 0)) {
                                missing.add(part.id() + " round " + under + " on " + type.id());
                            }
                        }
                        continue;
                    }
                    if (part.stat("trip") > 0.0F && slot != PartSlot.SNORKEL) {
                        // (What it looks like, and if it goes on at all, is up to what sort of back there is.)
                        for (String rear : List.of("", "rear_wagon", "rear_panel", "rear_bed", "rear_flatbed")) {
                            Build back = rear.isEmpty() ? whole : whole.with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get(rear)));
                            if (!rear.isEmpty() && !frame.takes(PartSlot.REAR_BODY, CustomParts.get(rear)) || Assembly.refusal(frame, back.without(slot), slot, part) != null) {
                                continue;
                            }
                            List<Layout.Piece> pieces = Layout.of(frame, back.with(slot, Fitted.tight(part))).pieces(slot, part);
                            if (pieces.isEmpty() || pieces.stream().anyMatch(piece -> piece.mesh.faces == 0)) {
                                missing.add(part.id() + " on " + type.id() + " with " + rear);
                            }
                        }
                        continue;
                    }
                    if (slot == PartSlot.TRUNK_LID) {
                        // (It goes where there was one, and most of these have a back without.)
                        for (String rear : List.of("rear_notchback", "rear_coupe", "rear_turtle")) {
                            List<Layout.Piece> pieces = Layout.of(frame, whole.with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get(rear))).with(slot, Fitted.tight(part))).pieces(slot, part);
                            if (frame.takes(PartSlot.REAR_BODY, CustomParts.get(rear)) && (pieces.isEmpty() || pieces.stream().anyMatch(piece -> piece.mesh.faces == 0))) {
                                missing.add(part.id() + " on " + type.id() + " with " + rear);
                            }
                        }
                        continue;
                    }
                    // (What makes a home of it goes in the back: a box, on what isn't a bus.)
                    if (part.kind().group == PartKind.Group.WORKSHOP) {
                        // (And what makes a workshop of it goes on a service body, on the few that take one.)
                        CustomPart body = CustomParts.get("rear_service");
                        if (frame.takes(PartSlot.REAR_BODY, body) && Layout.of(frame, whole.with(PartSlot.REAR_BODY, Fitted.tight(body)).with(slot, Fitted.tight(part))).pieces(slot, part).stream()
                                .noneMatch(piece -> piece.mesh.faces > 0)) {
                            missing.add(part.id() + " on " + type.id());
                        }
                        continue;
                    }
                    List<Layout.Piece> pieces = slot.isHome() && !type.isBusFrame() ? Layout.of(frame, whole.with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get("rear_camper")))).pieces(slot, part)
                            : slot.isExtra() && slot.kind != PartKind.EXTRA_AXLE ? Layout.of(frame, whole.with(PartSlot.EXTRA_AXLE_1, Fitted.tight(CustomParts.get("xaxle_tag"))).with(slot.extraAxle(), Fitted.tight(CustomParts.get("xaxle_drive")))).pieces(slot, part)
                            : layout.pieces(slot, part);
                    if (part.stat("fifth") > 0.0F && Assembly.refusal(frame, Build.EMPTY, slot, part) != null) {
                        check(helper, pieces.isEmpty(), "no fifth wheel on " + type.id());
                        continue; // (there's no bed to stand it in)
                    }
                    if (pieces.isEmpty() || pieces.stream().anyMatch(piece -> piece.mesh.faces == 0)) {
                        missing.add(part.id() + " on " + type.id());
                    }
                    if (slot == PartSlot.EXHAUST) {
                        check(helper, !Layout.of(frame, whole.with(slot, Fitted.tight(part))).pipes().isEmpty(), part.id() + " on " + type.id() + " ends somewhere");
                    }
                }
            }
        }
        check(helper, missing.isEmpty(), "no shape: " + missing);
        helper.succeed();
    }

    /** A three-wheeler has one of everything at the back: it's built, stood up and driven on three wheels. */
    @GameTest(template = EMPTY)
    public static void threeWheelersHaveThree(GameTestHelper helper) {
        CustomCar car = car(helper, CarType.TRIKE_FRAME);
        car.setBuild(Examples.of(CarType.TRIKE_FRAME));
        FrameKind frame = car.frame();
        check(helper, frame.single && frame.has(PartSlot.RIM_RL) && !frame.has(PartSlot.RIM_RR) && !frame.has(PartSlot.TIRE_RR) && !frame.has(PartSlot.BRAKES_RR),
                "one wheel at the back");
        check(helper, car.stats().canRun() && car.stats().problems.isEmpty(), "it runs without a fourth: " + car.stats().problems);
        check(helper, car.layout().hub(2)[0] == 0.0F && car.layout().hub(0)[0] < 0.0F, "in the middle");
        car.setBuild(car.build().without(PartSlot.TIRE_RL));
        check(helper, car.layout().needsStand(2) && !car.layout().needsStand(3), "one stand holds the back up");
        check(helper, car.stats().problems.size() == 1 && !car.stats().canRun(), "and it wants its tire: " + car.stats().problems);
        check(helper, Assembly.refusal(frame, car.build(), PartSlot.TIRE_RR, CustomParts.get("tire_standard")) != null
                && Assembly.refusal(frame, car.build(), PartSlot.TIRE_RL, CustomParts.get("tire_standard")) == null, "just the one");
        check(helper, !frame.slotName(PartSlot.TIRE_RL).equals(PartSlot.TIRE_RL.displayName())
                && FrameKind.of(CarType.SPORT_FRAME).slotName(PartSlot.TIRE_RL).equals(PartSlot.TIRE_RL.displayName()), "which isn't on the left");
        car.discard();
        helper.succeed();
    }

    /** Widebody kits, exhaust tips, underglow and aero screens do what they say. */
    @GameTest(template = EMPTY)
    public static void stylesDoWhatTheySay(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.COMPACT_FRAME);
        Build plain = Examples.of(CarType.COMPACT_FRAME).without(PartSlot.FENDERS);
        for (String kit : List.of("riveted", "boxed", "attack", "trophy")) {
            CustomPart fenders = CustomParts.get("fenders_" + kit);
            Build wide = plain.with(PartSlot.FENDERS, Fitted.tight(fenders));
            for (int wheel = 0; wheel < 4; wheel++) {
                float was = Layout.of(frame, plain).hub(wheel)[0];
                float now = Layout.of(frame, wide).hub(wheel)[0];
                check(helper, Math.abs(Math.abs(now) - Math.abs(was) - fenders.stat("wide")) < 1.0E-4 && Math.signum(now) == Math.signum(was), kit + " wheels stand out");
            }
        }
        // Tips go on an exhaust, and come off before it does.
        CustomPart tips = CustomParts.get("tips_megaphone");
        check(helper, Assembly.refusal(frame, plain.without(PartSlot.EXHAUST), PartSlot.EXHAUST_TIPS, tips) != null, "nothing to put tips on");
        check(helper, Assembly.refusal(frame, plain, PartSlot.EXHAUST_TIPS, tips) == null, "tips go on an exhaust");
        Build tipped = plain.with(PartSlot.EXHAUST_TIPS, Fitted.tight(tips));
        check(helper, Assembly.stuck(frame, tipped, PartSlot.EXHAUST) != null, "and come off first");
        BuildStats quiet = new BuildStats(frame, plain);
        BuildStats loud = new BuildStats(frame, tipped);
        check(helper, loud.loudness > quiet.loudness && loud.horsepower >= quiet.horsepower, "a megaphone's louder: " + quiet.loudness + " " + loud.loudness);
        // Aero screens are no good under a roof.
        Build open = plain.without(PartSlot.ROOF_EXTRA).without(PartSlot.ROOF).with(PartSlot.WINDSHIELD, Fitted.tight(CustomParts.get("windshield_aero")));
        check(helper, Assembly.refusal(frame, open, PartSlot.ROOF, CustomParts.get("roof_hard")) != null
                && Assembly.refusal(frame, open, PartSlot.ROOF, CustomParts.get("roof_open")) == null, "aero screens hold no roof up");
        // Painting the car leaves its light alone, and the light's as bright as its color goes.
        Build lit = plain.with(PartSlot.UNDERGLOW, Fitted.tight(CustomParts.get("underglow_neon")).withColor(0x3AB3DA));
        check(helper, lit.painted(0x111111).get(PartSlot.UNDERGLOW).color() == 0x3AB3DA && lit.painted(0x111111).get(PartSlot.HOOD).color() == 0x111111,
                "underglow keeps its color");
        check(helper, Fitted.glow(Fitted.PRIMER) == 0xFFFFFF && (Fitted.glow(0xB02E26) >> 16 & 255) == 255, "as bright as it goes");
        check(helper, Assembly.takesPaint(Layout.of(frame, lit), PartSlot.UNDERGLOW)
                && !Assembly.takesPaint(Layout.of(frame, plain.with(PartSlot.UNDERGLOW, Fitted.tight(CustomParts.get("underglow_rainbow")))), PartSlot.UNDERGLOW),
                "you can't dye a rainbow");
        CustomCar car = car(helper, CarType.COMPACT_FRAME);
        car.setBuild(lit);
        car.setCharge(0.0F);
        check(helper, !car.isGlowing(), "a flat battery lights nothing");
        car.discard();
        helper.succeed();
    }
}
