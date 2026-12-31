package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.guide.BuildSteps;
import com.reiko.cars.guide.FirstBuild;
import com.reiko.cars.guide.FirstBuilds;
import com.reiko.cars.guide.Starters;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.welding.Seams;
import com.reiko.cars.tuning.Livery;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Being walked through a build, and what the planner has the server do. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class FirstBuildGameTests {
    private static final String EMPTY = "empty";

    private FirstBuildGameTests() {
    }

    /** Whatever's to be built, there's a chapter for each part of it, and everything goes on when its turn comes. */
    @GameTest(template = EMPTY)
    public static void firstBuildsHaveAnOrder(GameTestHelper helper) {
        List<Blueprint> plans = new ArrayList<>();
        Starters.all().forEach(each -> plans.add(each.plan("")));
        java.util.Arrays.stream(CarType.values()).filter(CarType::isCustom).forEach(type -> plans.add(new Blueprint("", "", type, Examples.of(type), 0, Livery.PLAIN)));
        List.of(Examples.wild(), Examples.rods(), Examples.own(), Examples.drawn(), Examples.bodied(), Examples.rigs(), Examples.duty(), Examples.electric(), Examples.homes(), Examples.trips(), Examples.service(), Examples.farm(), Examples.blown(), Examples.driven(), Examples.fed(), Examples.sprayed(), Examples.cooled(), Examples.piped(), Examples.muffled(), Examples.cast(), Examples.dashed(), Examples.held(), Examples.seated(), Examples.caged(), Examples.loud(), Examples.kitted(), Examples.shaped(), Examples.axled(), Examples.sprung(), Examples.together())
                .forEach(list -> list.forEach(each -> plans.add(new Blueprint(each.id(), "", each.type(), each.build(), 0, Livery.PLAIN))));
        int most = 0;
        for (Blueprint plan : plans) {
            FrameKind frame = Planner.frame(plan.frame(), plan.build());
            Build on = Build.EMPTY.withWork(plan.build().work());
            List<BuildSteps.Part> parts = BuildSteps.parts(plan);
            for (BuildSteps.Part part : parts) {
                for (PartSlot slot : part.slots()) {
                    Component no = Assembly.refusal(frame, on, slot, plan.build().get(slot));
                    check(helper, no == null, plan.frame().id() + " " + plan.name() + ": " + slot + " in " + part.chapter() + ": " + (no == null ? "" : no.getString()));
                    on = on.with(slot, plan.build().get(slot));
                }
            }
            check(helper, on.size() == plan.build().size(), "all of it");
            most = Math.max(most, parts.size());
        }
        ReikoCars.LOGGER.info("{} builds, {} chapters at most", plans.size(), most);
        check(helper, most <= 14, "and no back and forth: " + most);
        helper.succeed();
    }

    /** The cars to begin with drive, with brakes, and take no more than somebody new has. */
    @GameTest(template = EMPTY)
    public static void startersAreModest(GameTestHelper helper) {
        for (Starters.Starter each : Starters.all()) {
            BuildStats stats = new BuildStats(FrameKind.of(each.type()), each.build());
            check(helper, stats.canRun() && each.build().has(PartSlot.BRAKES_RL) && each.build().has(PartSlot.EXHAUST) && each.build().has(PartSlot.HEADLIGHTS), each.id() + ": " + stats.problems);
            StringBuilder out = new StringBuilder();
            ShoppingList.of(each.plan(""), null, List.of()).materials(PartRecipe.sorted(helper.getLevel().getRecipeManager()))
                    .forEach(material -> out.append(material.count()).append(' ').append(material.getItems()[0].getHoverName().getString()).append(", "));
            ReikoCars.LOGGER.info("{}: {} parts, class {}, {} blocks a second; {}", each.id(), each.build().size(), stats.letter(), Math.round(stats.topSpeed * 20), out);
            check(helper, !out.toString().contains("Diamond") && !out.toString().contains("Netherite"), each.id() + " takes nothing dear: " + out);
        }
        helper.succeed();
    }

    /** Somebody who does as they're told, and nothing else, ends up with a car: every one there is to begin with. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void doingAsToldBuildsACar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        try {
            player.setGameMode(GameType.SURVIVAL);
            for (Starters.Starter each : Starters.all()) {
                build(helper, player, each.plan("First"), each.id());
            }
            check(helper, FirstBuild.of(player).built() == Starters.all().size() && !FirstBuild.of(player).isOn(), "all built: " + FirstBuild.of(player));
        } finally {
            helper.killAllEntities();
            leave(helper, player);
        }
        helper.succeed();
    }

    /** Takes {@code stack} in hand, and puts what was in it away. */
    private static void hold(ServerPlayer player, ItemStack stack) {
        ItemStack before = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        if (!before.isEmpty() && !before.is(ModItems.CAR_WRENCH.get())) {
            player.getInventory().add(before);
        }
    }

    private static CustomCar put(GameTestHelper helper, CarType type, Build build, Vec3 at) {
        CustomCar car = (CustomCar) com.reiko.cars.registry.ModEntities.car(type).create(helper.getLevel());
        Vec3 spot = helper.absoluteVec(at);
        car.moveTo(spot.x, spot.y, spot.z, 0.0F, 0.0F);
        car.setBuild(build);
        helper.getLevel().addFreshEntity(car);
        return car;
    }

    /** What {@code now} says to put on, out of what they've got on them. */
    private static ItemStack carried(ServerPlayer player, String id, BuildSteps.Now now) {
        return player.getInventory().items.stream().filter(each -> CustomPartItem.of(each) != null && now.part().part().listed().equals(CustomPartItem.of(each).listed())).findFirst()
                .orElseThrow(() -> new net.minecraft.gametest.framework.GameTestAssertException(id + " has no " + now.part().part() + " on them for " + now.slot() + ", with " + player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList()));
    }

    private static void build(GameTestHelper helper, ServerPlayer player, Blueprint plan, String id) {
        BlockPos bench = new BlockPos(1, 1, 1);
        helper.destroyBlock(bench);
        helper.killAllEntities();
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 1.0, 1.5)));
        player.getInventory().clearContent();
        FirstBuilds.start(player, plan);
        CustomCar car = null;
        boolean over = false;
        List<String> told = new ArrayList<>();
        int makes = 0;
        int owns = 0;
        for (int turns = 0; turns < 2000; turns++) {
            FirstBuild guide = FirstBuild.of(player);
            check(helper, guide.isOn(), id + " isn't over: " + told);
            car = BuildSteps.car(player, guide);
            BuildSteps.Now now = BuildSteps.now(player, guide, car);
            if (now == null) {
                FirstBuilds.look(player);
                over = !FirstBuild.of(player).isOn();
                break;
            }
            String line = now.chapter() + " " + now.task();
            if (told.isEmpty() || !told.getLast().equals(line)) {
                told.add(line);
            }
            switch (now.task()) {
                case BENCH -> helper.setBlock(bench, ModBlocks.PARTS_BENCH.get());
                case WRENCH -> player.getInventory().setItem(35, new ItemStack(ModItems.CAR_WRENCH.get()));
                case FRAME, MAKE -> {
                    makes++;
                    if (now.task() == BuildSteps.Task.FRAME && BuildSteps.madeAt(now.needs().getFirst().stack()) == ModBlocks.FRAME_TABLE.get()) { // (on a frame of somebody's own)
                        player.getInventory().add(now.needs().getFirst().stack().copy());
                        continue;
                    }
                    // what this step takes, and no more than that
                    var recipes = PartRecipe.sorted(player.level().getRecipeManager());
                    for (BuildSteps.Need need : now.needs()) {
                        int recipe = FirstBuilds.recipe(recipes, need, plan);
                        check(helper, recipe >= 0, "the bench makes " + need.stack());
                        for (int i = need.have(); i < need.needed(); i++) {
                            recipes.get(recipe).value().materials(FirstBuilds.grade(plan, need)).forEach(material -> player.getInventory().add(material.getItems()[0].copyWithCount(material.count())));
                        }
                    }
                    player.containerMenu = new PartsBenchMenu(7, player.getInventory(), ContainerLevelAccess.create(player.level(), helper.absolutePos(bench)));
                    FirstBuilds.make(player, guide);
                    player.containerMenu = player.inventoryMenu;
                    BuildSteps.Now after = BuildSteps.now(player, guide, car);
                    check(helper, after.task() != now.task(), id + ": all of it made: " + now + ", then " + after);
                }
                case MAKE_OWN -> {
                    owns++;
                    for (BuildSteps.Need need : now.needs()) {
                        CustomPart part = CustomPartItem.of(need.stack());
                        check(helper, !need.met() && BuildSteps.madeAt(need.stack()) != null && FirstBuilds.recipe(PartRecipe.sorted(player.level().getRecipeManager()), need, plan) < 0, id + " needs it, and only their own bench makes it: " + need);
                        plan.build().fitted().stream().flatMap(on -> java.util.stream.Stream.concat(java.util.stream.Stream.of(on), on.inside().fitted().stream())).filter(fitted -> fitted.part().listed().equals(part)).limit(need.needed() - need.have()).forEach(fitted -> player.getInventory().add(CustomPartItem.stack(fitted)));
                    }
                }
                case MOUNT_TIRE -> {
                    ItemStack rim = player.getInventory().items.stream().filter(stack -> CustomPartItem.of(stack) != null && CustomPartItem.of(stack).kind() == com.reiko.cars.custom.PartKind.RIM && !Mounting.isWheel(stack)).findFirst().orElseThrow();
                    ItemStack tire = player.getInventory().items.stream().filter(stack -> CustomPartItem.of(stack) != null && CustomPartItem.of(stack).kind() == com.reiko.cars.custom.PartKind.TIRE).findFirst().orElseThrow();
                    player.getInventory().add(Mounting.wheel(rim.split(1), tire.split(1), 0));
                }
                case PUT_DOWN -> {
                    ItemStack frame = player.getInventory().items.stream().filter(stack -> stack.is(ModItems.car(plan.frame()))).findFirst().orElseThrow();
                    Build bare = com.reiko.cars.custom.CustomCarItem.build(frame);
                    frame.shrink(1);
                    car = put(helper, plan.frame(), bare, new Vec3(3.5, 1.0, 3.5));
                    car.setOwner(player);
                    FirstBuilds.look(player);
                    check(helper, car.getUUID().equals(FirstBuild.of(player).car()), "it's the one they put down");
                }
                case FIT -> {
                    check(helper, now.why() == null, id + ": " + now.slot() + " " + (now.why() == null ? "" : now.why().getString()));
                    ItemStack stack = carried(player, id, now);
                    hold(player, stack.split(1));
                    Assembly.act(player, car, CustomCarActionPayload.FIT, now.slot());
                    check(helper, car.build().has(now.slot()), id + ": " + now.slot() + " went on");
                }
                case TIGHTEN -> {
                    int before = car.build().get(now.slot()).bolts();
                    hold(player, new ItemStack(ModItems.CAR_WRENCH.get()));
                    Assembly.act(player, car, CustomCarActionPayload.TIGHTEN, now.slot());
                    check(helper, car.build().get(now.slot()).bolts() > before, id + ": " + now.slot() + " turned");
                }
                case CUT_THROUGH, CUT_ROOF -> {
                    Seam seam = now.task() == BuildSteps.Task.CUT_ROOF ? Seam.ROOF : Seam.MIDDLE;
                    check(helper, now.needs().stream().anyMatch(need -> need.stack().is(ModItems.ANGLE_GRINDER.get())) && now.needs().stream().anyMatch(need -> need.stack().is(ModItems.WELDING_ROD.get()) && need.needed() > 1), id + " says what it takes: " + now.needs());
                    check(helper, !Seams.isThrough(car, seam) && car.build().size() < (seam == Seam.MIDDLE ? 1 : plan.build().size() + 1), id + " is cut first thing");
                    car.setBuild(car.build().withWork(car.build().work().with(seam, Seams.indexes(car.frame(), car.build(), seam), Metalwork.CUT)));
                }
                case LET_IN -> car.setBuild(java.util.Objects.requireNonNull(com.reiko.cars.plan.Planner.longer(car.frame(), car.build(), 1)));
                case LOWER_ROOF -> car.setBuild(car.build().withWork(car.build().work().withForm(car.build().work().form().chopped(car.build().work().form().chop() + 1))));
                case WELD -> {
                    if (car.build().work().tacked() > 0) {
                        car.setBuild(car.build().withWork(Metalwork.of(car.build().work().form().design(), true)));
                        continue;
                    }
                    Seam seam = Seams.isOpen(car.frame(), car.build(), Seam.MIDDLE) ? Seam.MIDDLE : Seam.ROOF;
                    car.setBuild(car.build().withWork(car.build().work().with(seam, Seams.indexes(car.frame(), car.build(), seam), Metalwork.GOOD)));
                }
                case STAND -> helper.setBlock(new BlockPos(1, 1, 3), ModBlocks.ENGINE_STAND.get());
                case MOUNT -> {
                    ItemStack stack = carried(player, id, now);
                    check(helper, stand(player, now).refusal(stack) == null, id + ": " + stack + " goes on the stand");
                    stand(player, now).put(stack.split(1));
                }
                case FIT_IN -> {
                    check(helper, now.why() == null, id + ": " + now.slot() + " " + (now.why() == null ? "" : now.why().getString()));
                    hold(player, carried(player, id, now).split(1));
                    Assembly.act(player, stand(player, now), CustomCarActionPayload.FIT, now.slot());
                    check(helper, stand(player, now).build().has(now.slot()), id + ": " + now.slot() + " went in");
                }
                case TIGHTEN_IN -> {
                    int before = stand(player, now).build().get(now.slot()).bolts();
                    hold(player, new ItemStack(ModItems.CAR_WRENCH.get()));
                    Assembly.act(player, stand(player, now), CustomCarActionPayload.TIGHTEN, now.slot());
                    check(helper, stand(player, now).build().get(now.slot()).bolts() > before, id + ": " + now.slot() + " turned");
                }
                case TAKE_OFF -> player.getInventory().add(stand(player, now).take());
                case KEY -> {
                    car.setLockCode(CarKeys.newCode());
                    player.getInventory().add(CarKeys.keyFor(car));
                }
                case FUEL -> car.setFuel(20.0);
                case DRIVE -> car.setOdometer(BuildSteps.DRIVE + 1.0);
                case GO_BACK, MEND -> check(helper, false, id + " needn't " + line + (now.why() == null ? "" : ": " + now.why().getString()));
            }
        }
        check(helper, over && car != null && car.stats().canRun() && car.build().size() == plan.build().size(), id + " is all there: " + told);
        ReikoCars.LOGGER.info("{}: {} trips to the bench: {}", id, makes, told);
        long built = plan.build().fitted().stream().filter(part -> !part.inside().isEmpty()).count();
        check(helper, makes <= 1 + BuildSteps.parts(plan).size() + built, id + " goes to the bench once a chapter: " + told);
        long own = plan.build().fitted().stream().flatMap(part -> java.util.stream.Stream.concat(java.util.stream.Stream.of(part), part.inside().fitted().stream())).map(part -> part.part().listed()).filter(CustomPart::isHandmade).distinct().count();
        check(helper, owns <= own + 1, id + " makes " + own + " kinds of things by hand, once each: " + owns + " times"); // (and a frame, if that's their own)
    }

    private static com.reiko.cars.custom.EngineStandBlockEntity stand(ServerPlayer player, BuildSteps.Now now) {
        return (com.reiko.cars.custom.EngineStandBlockEntity) player.level().getBlockEntity(now.stand());
    }

    /** What's planned with an engine built up by hand is shown at the stand, part by part; and the same goes for a supercharger, a turbo or a gearbox. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void doingAsToldBuildsEngines(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        try {
            player.setGameMode(GameType.SURVIVAL);
            for (Examples.Wild each : List.of(Examples.driven().getFirst(), Examples.blown().getFirst(), Examples.geared().getFirst(), Examples.fed().getFirst(), Examples.fed().get(3))) {
                // (An engine's computer wants a laptop, which it says when they get there.)
                build(helper, player, new Blueprint(each.id(), "", each.type(), each.build().without(PartSlot.ENGINE_COMPUTER), each.color(), Livery.PLAIN), each.id());
                helper.destroyBlock(new BlockPos(1, 1, 3));
            }
        } finally {
            helper.killAllEntities();
            leave(helper, player);
        }
        helper.succeed();
    }

    /** A car that's longer than its frame comes, or lower, gets cut and welded when it's told; and an axle it's made longer for finds its place. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void doingAsToldCutsAndWelds(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        try {
            player.setGameMode(GameType.SURVIVAL);
            Examples.Wild chopped = Examples.rods().stream().filter(each -> each.build().work().form().chop() > 0).findFirst().orElseThrow();
            for (Examples.Wild each : List.of(Examples.axled("six_shooter"), Examples.axled("eight_legs"), chopped)) {
                Blueprint plan = new Blueprint(each.id(), "", each.type(), each.build(), each.color(), Livery.PLAIN);
                build(helper, player, plan, each.id());
                CustomCar car = BuildSteps.car(player, new FirstBuild(plan, null, null, false, 0));
                check(helper, car != null && car.build().work().form().equals(each.build().work().form()), each.id() + " is cut to size");
                check(helper, com.reiko.cars.custom.ShoppingList.of(plan, car, List.of()).missing() == 0, each.id() + " has all that's on the list");
            }
            var list = com.reiko.cars.custom.ShoppingList.of(new Blueprint("", "", CarType.PICKUP_FRAME, Examples.axled("six_shooter").build(), 0, Livery.PLAIN), null, List.of(new ItemStack(ModItems.BODY_SECTION.get(), 3)));
            check(helper, list.lines().stream().anyMatch(line -> line.sections() && line.needed() == 4 && line.carried() == 3 && line.missing() == 1), "four sections on the list: " + list.lines().getFirst());
        } finally {
            helper.killAllEntities();
            leave(helper, player);
        }
        helper.succeed();
    }

    /** What only somebody's own hands make is theirs to make, and they're told where: headers, mufflers, a dashboard, grilles, bumpers and spoilers, or wheels, brakes and lights. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void doingAsToldSendsThemToEveryBench(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        try {
            player.setGameMode(GameType.SURVIVAL);
            for (Examples.Wild each : List.of(Examples.piped().getFirst(), Examples.muffled().getFirst(), Examples.dashed().getFirst(), Examples.kitted().getFirst(), Examples.handmade().getFirst(), Examples.sprung("shock_value"), Examples.sprung("spring_chicken"), Examples.together().getFirst(), Examples.together().get(1), Examples.together().get(2), Examples.together().get(3), Examples.wound("cordless"), Examples.together().getLast())) {
                build(helper, player, new Blueprint(each.id(), "", each.type(), each.build().without(PartSlot.ENGINE_COMPUTER), each.color(), Livery.PLAIN), each.id());
                helper.destroyBlock(new BlockPos(1, 1, 3));
            }
            for (CustomPart part : com.reiko.cars.custom.CustomParts.ALL) {
                if (part.isHandmade()) {
                    check(helper, BuildSteps.madeAt(CustomPartItem.fresh(part)) != null, part.id() + " has a bench it's made at");
                }
            }
        } finally {
            helper.killAllEntities();
            leave(helper, player);
        }
        helper.succeed();
    }

    /** It's kept, and puts itself right: when they've picked the car up, and when they've put on something else than what was planned. */
    @GameTest(template = EMPTY)
    public static void firstBuildsKeepUp(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        try {
            player.setGameMode(GameType.SURVIVAL);
            player.moveTo(helper.absoluteVec(new Vec3(1.5, 1.0, 1.5)));
            Blueprint plan = Starters.all().get(1).plan("Mine");
            FirstBuilds.start(player, plan);
            CustomCar car = put(helper, plan.frame(), plan.build().without(PartSlot.INTAKE), new Vec3(3.5, 1.0, 3.5));
            car.setOwner(player);
            FirstBuilds.look(player);
            FirstBuild guide = FirstBuild.of(player);
            Tag tag = FirstBuild.CODEC.encodeStart(NbtOps.INSTANCE, guide).getOrThrow();
            check(helper, FirstBuild.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow().equals(guide) && guide.car().equals(car.getUUID()), "it comes back the same: " + tag);
            BuildSteps.Now now = BuildSteps.now(player, guide, car);
            check(helper, now.task() == BuildSteps.Task.MAKE && now.chapter() == BuildSteps.Chapter.ENGINE && now.needs().size() == 1, "it wants its intake: " + now);
            player.getInventory().add(CustomPartItem.fresh(com.reiko.cars.custom.CustomParts.get("intake_cold_air")));
            now = BuildSteps.now(player, guide, car);
            check(helper, now.task() == BuildSteps.Task.FIT && now.slot() == PartSlot.INTAKE, "another one will do: " + now);
            car.setBuild(plan.build().with(PartSlot.INTAKE, com.reiko.cars.custom.Fitted.tight(com.reiko.cars.custom.CustomParts.get("intake_cold_air"))));
            car.setFuel(0.0);
            now = BuildSteps.now(player, guide, car);
            check(helper, now.task() == BuildSteps.Task.KEY || now.task() == BuildSteps.Task.FUEL, "and then it's done: " + now);
            car.discard();
            FirstBuilds.look(player);
            check(helper, FirstBuild.of(player).car() == null && FirstBuild.of(player).isOn(), "gone: " + FirstBuild.of(player));
            player.getInventory().add(new ItemStack(ModItems.car(plan.frame())));
            check(helper, BuildSteps.now(player, FirstBuild.of(player), null).task() == BuildSteps.Task.PUT_DOWN, "there's another frame to put down");
        } finally {
            leave(helper, player);
        }
        helper.succeed();
    }

    /** What's planned gets drawn on a blank blueprint, and takes one; or over the one in hand; and nothing's drawn on nothing. */
    @GameTest(template = EMPTY)
    public static void plansGetDrawn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        try {
            player.setGameMode(GameType.SURVIVAL);
            Blueprint plan = Starters.all().getFirst().plan("Kart");
            check(helper, !BlueprintItem.plan(player, null, plan.code()), "with no paper, there's no drawing");
            check(helper, !BlueprintItem.plan(player, null, "nonsense"), "nor is there of nonsense");
            player.getInventory().add(new ItemStack(ModItems.BLUEPRINT.get(), 2));
            check(helper, BlueprintItem.plan(player, null, plan.code()), "drawn");
            check(helper, player.getInventory().items.stream().filter(BlueprintItem::isBlank).mapToInt(ItemStack::getCount).sum() == 1, "that took one");
            ItemStack drawn = player.getInventory().items.stream().filter(stack -> BlueprintItem.of(stack) != null).findFirst().orElseThrow();
            check(helper, BlueprintItem.of(drawn).build().size() == plan.build().size() && BlueprintItem.of(drawn).name().equals("Kart"), "all of it's on there");
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, drawn);
            Blueprint other = Starters.all().get(1).plan("Runabout");
            check(helper, BlueprintItem.plan(player, InteractionHand.MAIN_HAND, other.code()) && BlueprintItem.of(player.getMainHandItem()).name().equals("Runabout"), "and drawn over");
            check(helper, !BlueprintItem.plan(player, InteractionHand.OFF_HAND, other.code()), "but not on an empty hand");
        } finally {
            leave(helper, player);
        }
        helper.succeed();
    }

    /** A car that's moved to another frame takes along what fits, and still drives. */
    @GameTest(template = EMPTY)
    public static void plansChangeFrames(GameTestHelper helper) {
        List<CarType> cars = java.util.Arrays.stream(CarType.values()).filter(type -> type.isCustom() && !FrameKind.of(type).bike && !FrameKind.of(type).farm).toList();
        for (CarType from : List.of(CarType.COMPACT_FRAME, CarType.PICKUP_FRAME, CarType.SPORT_FRAME)) {
            for (CarType to : cars) {
                Planner.Try moved = Planner.move(from, to, Examples.of(from));
                check(helper, moved.fits() && Planner.wants(FrameKind.of(to), moved.build()).isEmpty(), from.id() + " to " + to.id() + " wants " + Planner.wants(FrameKind.of(to), moved.build()));
                check(helper, moved.build().size() >= 20, from.id() + " to " + to.id() + ": " + moved.build().size());
            }
        }
        helper.succeed();
    }
}
