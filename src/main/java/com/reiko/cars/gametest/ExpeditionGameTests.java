package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CustomCarGameTests.car;
import static com.reiko.cars.gametest.MovingPartsGameTests.ready;
import static com.reiko.cars.gametest.RigGameTests.box;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Tents;
import com.reiko.cars.expedition.Expedition;
import com.reiko.cars.expedition.JerryCanItem;
import com.reiko.cars.expedition.JerryCanItem.Load;
import com.reiko.cars.home.HomeMenu;
import com.reiko.cars.home.Kitchen;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** What's for a long way off the road: tents on the roof, deep rivers, Jerry Cans, water, and kitchens that slide out over the tailgate. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class ExpeditionGameTests {
    private static final String EMPTY = "empty";
    private static final PartSlot[] SLOTS = {PartSlot.ROOF_EXTRA, PartSlot.SNORKEL, PartSlot.CAN_RACK, PartSlot.WATER_TANK, PartSlot.DRAWERS};

    private ExpeditionGameTests() {
    }

    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            build = build.with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part));
        }
        return build;
    }

    private static Build without(Build build, PartSlot... slots) {
        for (PartSlot slot : slots) {
            build = build.without(slot);
        }
        return build;
    }

    private static boolean goes(CarType type, Build build, String id) {
        CustomPart part = CustomParts.get(id);
        PartSlot slot = PartSlot.of(part.kind()).getFirst();
        return FrameKind.of(type).takes(slot, part) && Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part) == null;
    }

    private static List<CustomPart> parts() {
        return CustomParts.ALL.stream().filter(part -> part.stat("trip") > 0.0F).toList();
    }

    /** {@code type}'s example with nothing on it, or behind it, that would be in the way. */
    private static Build bare(CarType type) {
        return clear(Examples.of(type));
    }

    private static Build clear(Build build) {
        return without(build, PartSlot.SNORKEL, PartSlot.CAN_RACK, PartSlot.WATER_TANK, PartSlot.DRAWERS, PartSlot.WINCH, PartSlot.ROOF_EXTRA, PartSlot.SUBWOOFER, PartSlot.AMPLIFIER, PartSlot.TOW_GEAR, PartSlot.SLEEPER, PartSlot.LIGHT_BAR, PartSlot.SPOILER);
    }

    private static CustomCar trip(GameTestHelper helper, String id) {
        Examples.Wild trip = Examples.trip(id);
        return ready(car(helper, trip.type()), trip.build());
    }

    private static void use(ServerPlayer player, CustomCar car, PartSlot slot, boolean other) {
        Assembly.act(player, car, other ? CustomCarActionPayload.USE_OTHER : CustomCarActionPayload.USE, slot);
    }

    private static ItemStack can(Fluid fluid, int buckets) {
        ItemStack can = new ItemStack(ModItems.JERRY_CAN.get());
        JerryCanItem.handler(can).fill(new FluidStack(fluid, buckets * 1000), FluidAction.EXECUTE);
        return can;
    }

    @GameTest(template = EMPTY)
    public static void tripPartsGoWhereTheresRoom(GameTestHelper helper) {
        check(helper, parts().size() == 23, "parts: " + parts().size());
        // Something for nearly everything, though not everything for something.
        CarType van = CarType.VAN_FRAME;
        CarType pickup = CarType.PICKUP_FRAME;
        CarType midsize = CarType.MIDSIZE_FRAME;
        Build panel = clear(Examples.trip("adventure_van").build());
        Build bed = clear(Examples.trip("desert_rig").build());
        Build sedan = with(clear(Examples.trip("dirtbag_wagon").build()), "rear_notchback");
        for (CustomPart part : parts()) {
            check(helper, goes(van, panel, part.id()), part.id() + " on a van");
            check(helper, goes(pickup, bed, part.id()), part.id() + " on a pickup");
        }
        List<String> trunk = parts().stream().map(CustomPart::id).filter(id -> !goes(midsize, sedan, id)).toList();
        check(helper, trunk.equals(List.of("water_tank_under", "water_tank_bladder", "water_tank_steel", "drawers_chuck", "drawers_slide", "drawers_chef", "drawers_fridge", "drawers_tools")), "not on a sedan: " + trunk);
        check(helper, goes(midsize, with(sedan, "rear_wagon"), "roofext_hardshell") && goes(midsize, with(sedan, "rear_wagon"), "drawers_chuck"), "a wagon's good for all of it");
        check(helper, !goes(van, panel.without(PartSlot.ROOF), "roofext_tent"), "a tent wants a roof under it");
        check(helper, !goes(midsize, with(sedan, "roof_folding"), "roofext_tent"), "one that stays up");
        check(helper, !goes(van, with(panel, "bed_platform"), "drawers_slide") && !goes(van, with(panel, "drawers_slide"), "bed_platform"), "a bed or a drawer");
        // What it stands on stays put.
        FrameKind frame = FrameKind.of(van);
        check(helper, Assembly.stuck(frame, with(panel, "roofext_wedge"), PartSlot.ROOF) != null && Assembly.stuck(frame, without(with(panel, "drawers_slide"), PartSlot.TAILLIGHTS), PartSlot.REAR_BODY) != null,
                "the roof stays on under a tent, and the back round a drawer");
        // The finished ones are finished, and can be put together from nothing.
        for (Examples.Wild trip : Examples.trips()) {
            BuildStats stats = new BuildStats(FrameKind.of(trip.type()), trip.build());
            check(helper, stats.problems.isEmpty() && stats.canRun(), trip.id() + " runs: " + stats.problems);
            for (PartSlot slot : SLOTS) {
                check(helper, trip.build().has(slot) || slot == PartSlot.CAN_RACK, trip.id() + " has something in " + slot);
            }
            Build build = Build.EMPTY;
            List<PartSlot> left = new ArrayList<>(trip.build().slots());
            for (boolean fits = true; fits; ) {
                fits = false;
                for (PartSlot slot : List.copyOf(left)) {
                    if (Assembly.refusal(FrameKind.of(trip.type()), build, slot, trip.build().part(slot)) == null) {
                        build = build.with(slot, trip.build().get(slot));
                        fits |= left.remove(slot);
                    }
                }
            }
            check(helper, left.isEmpty(), trip.id() + " can't be built: " + left);
        }
        helper.succeed();
    }

    /** On every frame that takes one: packed it's flat on the roof, pitched it stands over whoever's in it, and its ladder reaches the ground. */
    @GameTest(template = EMPTY)
    public static void tentsFoldOut(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        int pitched = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isBike()) {
                continue;
            }
            for (String rear : new String[] {"", "rear_wagon", "rear_panel", "rear_bed"}) {
                Build shell = with(bare(type), "roof_hard");
                if (!rear.isEmpty()) {
                    if (!goes(type, shell, rear)) {
                        continue;
                    }
                    shell = with(shell, rear);
                }
                for (CustomPart tent : parts()) {
                    if (!Tents.isTent(tent) || !goes(type, shell, tent.id())) {
                        continue;
                    }
                    pitched++;
                    Layout layout = Layout.of(FrameKind.of(type), with(shell, tent.id()));
                    String name = type.id() + " " + rear + " " + tent.id();
                    float roof = layout.frame.roof + layout.rise(layout.frame.cowl);
                    float[][] shut = box(layout, PartSlot.ROOF_EXTRA, Leaf.Openings.SHUT, piece -> true);
                    float[][] open = box(layout, PartSlot.ROOF_EXTRA, what -> 1.0F, piece -> true);
                    if (shut[1][1] > roof + 12.0F || shut[1][0] - shut[0][0] > 2.0F * layout.frame.width + 9.0F) {
                        wrong.add(name + " packed is " + (shut[1][1] - roof) + " high and " + (shut[1][0] - shut[0][0]) + " wide");
                    }
                    if (open[1][1] < shut[1][1] + 4.0F || Math.abs(open[0][1]) > 1.2F) {
                        wrong.add(name + " pitched is up to " + open[1][1] + ", from " + shut[1][1] + ", and down to " + open[0][1]);
                    }
                    List<float[]> beds = Tents.beds(layout);
                    if (beds.size() != (int) tent.stat("tent")) {
                        wrong.add(name + " sleeps " + beds.size());
                    }
                    for (float[] at : beds) {
                        if (at[5] < 0.6F) { // (three abreast on the smallest car are a squeeze, but not dolls)
                            wrong.add(name + ": they're only " + at[5] + " of their size");
                        }
                        boolean out = at[1] < roof || at[1] > open[1][1] - 6.0F;
                        for (int axis = 0; axis < 3; axis += 2) {
                            float way = at[3 + axis / 2];
                            float head = at[axis] - Tents.HEAD * way * at[5];
                            float feet = at[axis] + Tents.FEET * way * at[5];
                            out |= Math.min(head, feet) < open[0][axis] || Math.max(head, feet) > open[1][axis];
                        }
                        if (out) {
                            wrong.add(name + ": somebody's sticking out, at " + java.util.Arrays.toString(at) + " in " + java.util.Arrays.deepToString(open));
                        }
                    }
                    float[] foot = Tents.foot(layout);
                    if (foot[0] < layout.frame.width + 5.0F || foot[1] != 0.0F) {
                        wrong.add(name + " lets them down at " + java.util.Arrays.toString(foot));
                    }
                }
            }
        }
        check(helper, wrong.isEmpty(), wrong.size() + " out of place: " + wrong.subList(0, Math.min(8, wrong.size())));
        check(helper, pitched > 60, "tents tried: " + pitched);
        helper.succeed();
    }

    @GameTest(template = YARD, timeoutTicks = 80, batch = "tent_night")
    public static void nightsOnTheRoof(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        ServerPlayer one = join(helper);
        ServerPlayer two = join(helper);
        ServerPlayer three = join(helper);
        CustomCar van = trip(helper, "adventure_van");
        for (ServerPlayer player : new ServerPlayer[] {one, two, three}) {
            player.setGameMode(GameType.CREATIVE); // (no monsters to worry about)
            player.moveTo(van.position().add(2.5, 0.0, 0.0));
        }
        Runnable done = () -> {
            level.setDayTime(time);
            leave(helper, one, two, three);
        };
        level.setDayTime(18000);
        helper.runAtTickTime(16, () -> run(helper, done, () -> {
            check(helper, van.beds() == 0 && !van.trip().isPitched(), "nowhere to sleep yet");
            Vec3 over = PartPicker.toWorld(van, Tents.reaches(van.layout()).get(1));
            level.setBlockAndUpdate(BlockPos.containing(over), Blocks.STONE.defaultBlockState());
            use(one, van, PartSlot.ROOF_EXTRA, false);
            check(helper, !van.trip().isPitched(), "no room for it under a rock");
            level.removeBlock(BlockPos.containing(over), false);
            use(one, van, PartSlot.ROOF_EXTRA, false);
            check(helper, van.trip().isPitched() && !one.isSleeping() && van.beds() == 2 && van.insideBeds() == 0, "up it goes, for two");
            for (ServerPlayer player : new ServerPlayer[] {one, two, three}) {
                use(player, van, PartSlot.ROOF_EXTRA, false);
            }
            check(helper, one.isSleeping() && two.isSleeping() && !three.isSleeping(), "two sleep, and there's no room for another");
            Vec3 door = van.bedDoor(0);
            check(helper, BlockPos.containing(door.x, van.getY() + 0.1, door.z).equals(one.getRespawnPosition()), "it sets their spawn, by the ladder");
            check(helper, earned(one, "room_with_a_view"), "and it's an advancement");
        }));
        helper.runAtTickTime(20, () -> run(helper, done, () -> {
            check(helper, one.isSleeping() && two.isSleeping(), "still asleep");
            check(helper, one.position().distanceTo(van.bedSpot(0)) < 0.01 && two.position().distanceTo(van.bedSpot(1)) < 0.01, "in their own beds");
            check(helper, one.getY() > van.getY() + van.frame().roof / 16.0, "over the roof");
            CompoundTag saved = van.saveWithoutId(new CompoundTag());
            CustomCar again = car(helper, van.carType());
            again.load(saved);
            check(helper, again.trip().isPitched() && again.beds() == 2, "it stays up through a reload");
            again.discard();
            use(three, van, PartSlot.ROOF_EXTRA, true);
            check(helper, !van.trip().isPitched() && van.beds() == 0, "packed");
        }));
        helper.runAtTickTime(23, () -> run(helper, done, () -> {
            check(helper, !one.isSleeping() && !two.isSleeping(), "up they get");
            check(helper, Math.abs(one.getY() - van.getY()) < 0.1 && one.position().distanceTo(van.bedDoor(0)) < 1.0, "at the foot of the ladder: " + one.position().subtract(van.position()));
            use(three, van, PartSlot.ROOF_EXTRA, false);
            van.trip().tick(0.2);
            check(helper, !van.trip().isPitched(), "it packs itself when it's driven off");
            van.setBuild(van.build().without(PartSlot.ROOF_EXTRA));
            done.run();
            van.discard();
            helper.succeed();
        }));
    }

    // ---- rivers ----

    /** A river two deep across the yard, with steps down into it and up out of it. */
    private static void river(GameTestHelper helper) {
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                int ground = z < 7 || z > 26 ? 1 : z < 10 || z > 23 ? 0 : -1;
                boolean edge = x == 0 || x == 9;
                for (int y = 0; y <= 1; y++) { // (and what's under the yard's the bottom)
                    helper.setBlock(new BlockPos(x, y, z), edge || y <= ground ? Blocks.STONE : Blocks.WATER);
                }
            }
        }
    }

    private static CustomCar launched(GameTestHelper helper, ServerPlayer driver, Build build) {
        CustomCar car = WildGameTests.driven(helper, driver, CarType.OFF_ROAD_FRAME, build, 5.0, 2.0, 4.0);
        car.setCharge(1.0F);
        return car;
    }

    /** With a snorkel on it goes in one side and out the other. */
    @GameTest(template = YARD, timeoutTicks = 500)
    public static void snorkelsGetAcross(GameTestHelper helper) {
        river(helper);
        ServerPlayer driver = join(helper);
        driver.setGameMode(GameType.SURVIVAL);
        CustomCar car = launched(helper, driver, Examples.trip("overlander").build());
        float[] deepest = {0.0F};
        for (int i = 2; i < 500; i++) {
            helper.runAtTickTime(i, () -> {
                car.setInput(helper.relativeVec(car.position()).z < 30.0, false, false, false, false);
                deepest[0] = Math.max(deepest[0], car.trip().depth());
            });
        }
        helper.succeedWhen(() -> {
            double z = helper.relativeVec(car.position()).z;
            helper.assertTrue(z > 28.5, "still at " + z + ", " + car.trip().depth() + " deep, " + (car.trip().isFlooded() ? "flooded" : "running"));
            run(helper, () -> leave(helper, driver), () -> {
                check(helper, deepest[0] > 1.8F && deepest[0] < 2.0F, "it was two deep: " + deepest[0]);
                check(helper, car.trip().breathesAt(false) < 1.6F && car.trip().breathesAt() > 1.9F, "it breathes from " + car.trip().breathesAt() + ", not " + car.trip().breathesAt(false));
                check(helper, !car.trip().isFlooded() && earned(driver, "deep_breath") && !earned(driver, "hydrolocked"), "dry as a bone, and an advancement");
                check(helper, driver.getHealth() >= driver.getMaxHealth(), "nobody drowned");
            });
            leave(helper, driver);
            car.discard();
        });
    }

    /** Without one the engine drowns, and it has to creep out on its starter and dry off. */
    @GameTest(template = YARD, timeoutTicks = 900)
    public static void enginesDrown(GameTestHelper helper) {
        river(helper);
        ServerPlayer driver = join(helper);
        CustomCar car = launched(helper, driver, Examples.trip("overlander").build().without(PartSlot.SNORKEL));
        float engine = car.condition().engine();
        double[] flooded = {0.0};
        for (int i = 2; i < 900; i++) {
            helper.runAtTickTime(i, () -> {
                car.setInput(helper.relativeVec(car.position()).z < 29.0, false, false, false, false);
                if (car.trip().isFlooded() && flooded[0] == 0.0) {
                    flooded[0] = helper.relativeVec(car.position()).z;
                    check(helper, !car.canRun() && !car.isEngineRunning() && car.trip().creeps() > 0.0, "it won't run, but its starter turns");
                    check(helper, earned(driver, "hydrolocked"), "that's an advancement");
                    car.setCharge(1.0F);
                    car.setYRot(0.0F);
                }
            });
        }
        helper.succeedWhen(() -> {
            double z = helper.relativeVec(car.position()).z;
            helper.assertTrue(flooded[0] > 0.0 && !car.trip().isFlooded(), "at " + z + ", " + car.trip().depth() + " deep, " + (car.trip().isFlooded() ? "flooded at " + flooded[0] : "running"));
            run(helper, () -> leave(helper, driver), () -> {
                check(helper, flooded[0] > 7.0 && flooded[0] < 22.0, "it drowned in the river: " + flooded[0]);
                check(helper, z > flooded[0] + 1.0 && car.charge() < 1.0F, "and crept on, on its battery: " + z + ", " + car.charge());
                check(helper, car.canRun() && car.condition().engine() < engine, "it runs again, the worse for it");
            });
            leave(helper, driver);
            car.discard();
        });
    }

    /** What doesn't mind: electric cars, hulls, and anything with the setting off. */
    @GameTest(template = EMPTY)
    public static void whoMindsWater(GameTestHelper helper) {
        CustomCar car = ready(car(helper, CarType.OFF_ROAD_FRAME), Examples.of(CarType.OFF_ROAD_FRAME));
        check(helper, car.trip().mindsWater(), "a diesel does");
        car.setBuild(Examples.electric("long_way_round").build());
        check(helper, !car.trip().mindsWater(), "an electric one doesn't");
        car.discard();
        CustomCar boat = ready(car(helper, Examples.wild("amphibian").type()), Examples.wild("amphibian").build());
        check(helper, !boat.trip().mindsWater(), "nor one with a hull");
        boat.discard();
        CustomCar truck = ready(car(helper, CarType.MIDSIZE_FRAME), Examples.of(CarType.MIDSIZE_FRAME));
        check(helper, truck.trip().breathesAt() >= 1.0F, "a block of water's nothing to anybody: " + truck.trip().breathesAt());
        float[] heights = new float[5];
        int i = 0;
        for (String id : new String[] {"snorkel_drainpipe", "snorkel_ram", "snorkel_cyclone", "snorkel_stainless", "snorkel_tall"}) {
            truck.setBuild(with(truck.build(), id));
            heights[i++] = truck.trip().breathesAt();
        }
        check(helper, heights[0] < heights[1] && heights[1] == heights[2] && heights[2] < heights[3] && heights[4] > heights[3] + 0.7F, "each as high as it looks: " + java.util.Arrays.toString(heights));
        truck.discard();
        helper.succeed();
    }

    // ---- drawers, water and cans ----

    @GameTest(template = YARD, timeoutTicks = 400)
    public static void cookingOffTheTailgate(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        owner.setGameMode(GameType.SURVIVAL);
        CustomCar van = trip(helper, "adventure_van");
        van.setOwner(owner);
        owner.moveTo(van.position().add(van.forward().scale(-4.0)));
        Kitchen kitchen = van.home().kitchen();
        helper.runAtTickTime(16, () -> run(helper, () -> leave(helper, owner), () -> {
            check(helper, kitchen.burners() == 3 && !kitchen.isOut(), "three rings, put away");
            use(owner, van, PartSlot.DRAWERS, false);
            check(helper, van.trip().isDrawn() && kitchen.isOut(), "out it comes");
            check(helper, HomeMenu.create(5, owner.getInventory(), van).stillValid(owner), "and there's the stove");
            kitchen.items().setItem(0, new ItemStack(Items.BEEF));
            kitchen.items().setItem(Kitchen.FUEL, new ItemStack(Items.COAL));
        }));
        helper.runAtTickTime(110, () -> run(helper, () -> leave(helper, owner), () -> {
            check(helper, kitchen.items().getItem(Kitchen.COOKED).is(Items.COOKED_BEEF), "it's done, and quicker than on most: " + kitchen.progress(0));
            check(helper, earned(owner, "tailgate_party"), "and it's an advancement");
            kitchen.items().setItem(1, new ItemStack(Items.POTATO));
            use(owner, van, PartSlot.DRAWERS, true);
            check(helper, !van.trip().isDrawn(), "in it goes");
        }));
        helper.runAtTickTime(125, () -> run(helper, () -> leave(helper, owner), () -> {
            check(helper, !van.home().isCooking() && kitchen.progress(1) == 0, "nothing cooks in a shut drawer");
            van.setBuild(with(van.build(), "drawers_tools"));
            check(helper, helper.getLevel().getEntitiesOfClass(ItemEntity.class, van.getBoundingBox().inflate(4.0)).stream().anyMatch(item -> item.getItem().is(Items.POTATO)), "what was on the stove isn't lost with it");
            use(owner, van, PartSlot.DRAWERS, false);
            use(owner, van, PartSlot.DRAWERS, false);
            check(helper, owner.containerMenu instanceof CraftingMenu, "tool drawers have a bench in them");
            owner.closeContainer();
            leave(helper, owner);
            van.discard();
            helper.succeed();
        }));
    }

    @GameTest(template = YARD, timeoutTicks = 200)
    public static void waterOnBoard(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        owner.setGameMode(GameType.SURVIVAL);
        CustomCar rig = trip(helper, "overlander"); // six buckets, along the roof
        rig.setOwner(owner);
        owner.moveTo(rig.trip().showerAt().subtract(0.0, 2.0, 0.0));
        Mob[] bather = {null};
        helper.runAtTickTime(12, () -> run(helper, () -> leave(helper, owner), () -> {
            check(helper, rig.waterCapacity() == 6000 && rig.water() == 0, "room for six buckets");
            owner.setItemInHand(InteractionHand.MAIN_HAND, can(Fluids.WATER, 4));
            rig.interact(owner, InteractionHand.MAIN_HAND);
            check(helper, rig.water() == 4000 && JerryCanItem.load(owner.getMainHandItem()) == Load.EMPTY, "a can goes in: " + rig.water());
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            use(owner, rig, PartSlot.WATER_TANK, false);
            check(helper, rig.water() == 3000 && owner.getMainHandItem().is(Items.WATER_BUCKET), "a bucket comes out");
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
            use(owner, rig, PartSlot.WATER_TANK, false);
            check(helper, rig.water() == 2750 && owner.getMainHandItem().is(Items.POTION), "and a bottle");
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.JERRY_CAN.get()));
            use(owner, rig, PartSlot.WATER_TANK, false);
            check(helper, rig.water() == 0 && JerryCanItem.fluid(owner.getMainHandItem()).getAmount() == 2750, "and what's left, in a can");
            owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            use(owner, rig, PartSlot.WATER_TANK, true);
            check(helper, !rig.trip().isShowering(), "no water, no shower");
            rig.setWater(2000);
            Vec3 under = rig.trip().showerAt();
            bather[0] = EntityType.COW.create(helper.getLevel()); // (test players aren't all the way in the world, so it never finds one)
            bather[0].moveTo(under.x, rig.getY(), under.z);
            bather[0].setNoAi(true);
            helper.getLevel().addFreshEntity(bather[0]);
            for (LivingEntity one : new LivingEntity[] {owner, bather[0]}) {
                one.addEffect(new MobEffectInstance(MobEffects.POISON, 2000));
                one.igniteForSeconds(20.0F);
            }
            use(owner, rig, PartSlot.WATER_TANK, true);
            check(helper, rig.trip().isShowering() && rig.water() == 1000, "on it goes");
        }));
        helper.runAtTickTime(40, () -> run(helper, () -> leave(helper, owner), () -> {
            Expedition.wash(owner);
            for (LivingEntity one : new LivingEntity[] {owner, bather[0]}) {
                check(helper, !one.hasEffect(MobEffects.POISON) && !one.isOnFire() && one.hasEffect(MobEffects.REGENERATION), "clean, and put out: " + one);
            }
            bather[0].discard();
            check(helper, earned(owner, "fresh_as_a_daisy"), "and it's an advancement");
        }));
        helper.runAtTickTime(110, () -> run(helper, () -> leave(helper, owner), () -> {
            check(helper, !rig.trip().isShowering(), "it turns itself off");
            // A steel tank keeps the radiator topped up.
            rig.setBuild(with(without(rig.build(), PartSlot.DRAWERS), "water_tank_steel"));
            check(helper, rig.waterCapacity() == 24000 && rig.water() == 1000, "a bigger tank: " + rig.water());
            rig.setCoolant(0.5F, 0.5F);
        }));
        helper.runAtTickTime(160, () -> run(helper, () -> leave(helper, owner), () -> {
            check(helper, rig.coolant() > 0.55F && rig.water() < 1000 && rig.antifreeze() < 0.5F, "the radiator's fuller: " + rig.coolant() + ", with " + rig.water() + " left");
            rig.setBuild(rig.build().without(PartSlot.WATER_TANK));
            check(helper, rig.waterCapacity() == 0 && rig.water() == 0, "no tank, no water");
            leave(helper, owner);
            rig.discard();
            helper.succeed();
        }));
    }

    @GameTest(template = YARD, timeoutTicks = 60)
    public static void cansOnTheBack(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        owner.setGameMode(GameType.SURVIVAL);
        CustomCar rig = trip(helper, "desert_rig");
        rig.setOwner(owner);
        owner.moveTo(rig.position().add(rig.forward().scale(-4.0)));
        Fluid gasoline = CarGameTests.bc("fuel_light");
        Fluid diesel = CarGameTests.bc("fuel_dense");
        run(helper, () -> leave(helper, owner), () -> {
            Expedition trip = rig.trip();
            check(helper, trip.canRoom() == 4 && rig.layout().canSpots().size() == 4, "room for four");
            check(helper, FuelType.of(new FluidStack(gasoline, 1)) == FuelType.GASOLINE && FuelType.of(new FluidStack(diesel, 1)) == FuelType.DIESEL, "what's what");
            check(helper, JerryCanItem.handler(new ItemStack(ModItems.JERRY_CAN.get())).fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.SIMULATE) == 0, "no lava");
            for (ItemStack can : List.of(can(gasoline, 4), can(diesel, 2), can(Fluids.WATER, 4), new ItemStack(ModItems.JERRY_CAN.get()))) {
                owner.setItemInHand(InteractionHand.MAIN_HAND, can);
                use(owner, rig, PartSlot.CAN_RACK, false);
                check(helper, owner.getMainHandItem().isEmpty(), "up it goes");
            }
            check(helper, trip.can(0) == Load.GASOLINE && trip.can(1) == Load.DIESEL && trip.can(2) == Load.WATER && trip.can(3) == Load.EMPTY, "everybody can see what's in them");
            owner.setItemInHand(InteractionHand.MAIN_HAND, can(gasoline, 1));
            use(owner, rig, PartSlot.CAN_RACK, false);
            check(helper, !owner.getMainHandItem().isEmpty(), "there's no room for a fifth");
            owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            // Out of fuel, a long way from anywhere.
            rig.setFuel(0.0);
            use(owner, rig, PartSlot.CAN_RACK, true);
            check(helper, rig.hasFuel() && trip.can(0) != Load.GASOLINE || JerryCanItem.fluid(trip.cans().getItem(0)).getAmount() < 4000, "the gasoline goes in");
            check(helper, trip.can(1) == Load.DIESEL && trip.can(2) == Load.WATER, "and nothing else does");
            check(helper, earned(owner, "the_last_can"), "and it's an advancement");
            use(owner, rig, PartSlot.CAN_RACK, false);
            check(helper, JerryCanItem.load(owner.getMainHandItem()) == Load.EMPTY && trip.can(3) == Load.NONE, "the last one on's the first one off");
            // Kept, and not lost.
            CompoundTag saved = rig.saveWithoutId(new CompoundTag());
            CustomCar again = car(helper, rig.carType());
            again.load(saved);
            check(helper, again.trip().can(1) == Load.DIESEL && JerryCanItem.fluid(again.trip().cans().getItem(1)).getAmount() == 2000 && again.trip().can(3) == Load.NONE, "saved and loaded");
            again.setBuild(with(again.build(), "cans_crate"));
            check(helper, again.trip().can(1) == Load.NONE && again.trip().can(2) == Load.NONE, "a smaller rack holds fewer");
            check(helper, helper.getLevel().getEntitiesOfClass(ItemEntity.class, again.getBoundingBox().inflate(4.0)).stream().filter(item -> JerryCanItem.isCan(item.getItem())).count() == 2, "and drops the rest");
            again.discard();
            check(helper, helper.getLevel().getEntitiesOfClass(ItemEntity.class, rig.getBoundingBox().inflate(4.0)).stream().filter(item -> JerryCanItem.isCan(item.getItem())).count() == 3, "and that one, when the car goes");
            leave(helper, owner);
            rig.discard();
        });
        helper.succeed();
    }

    /** At a pond, and at somebody else's pump. */
    @GameTest(template = EMPTY)
    public static void fillingCans(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos pond = helper.absolutePos(new BlockPos(1, 1, 1));
            helper.getLevel().setBlockAndUpdate(pond, Blocks.WATER.defaultBlockState());
            player.moveTo(pond.getX() + 0.5, pond.getY() + 1.0, pond.getZ() + 0.5, 0.0F, 90.0F);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.JERRY_CAN.get()));
            player.setItemInHand(InteractionHand.MAIN_HAND, player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getObject());
            check(helper, JerryCanItem.fluid(player.getMainHandItem()).getAmount() == 1000 && JerryCanItem.load(player.getMainHandItem()) == Load.WATER, "a bucket out of a pond");
            check(helper, JerryCanItem.bucketsThatFit(player.getMainHandItem(), new FluidStack(Fluids.WATER, 1000)) == 3, "and room for three more");
            check(helper, JerryCanItem.bucketsThatFit(player.getMainHandItem(), new FluidStack(CarGameTests.bc("fuel_light"), 1000)) == 0, "but not of gasoline");
            player.setShiftKeyDown(true);
            player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            check(helper, JerryCanItem.load(player.getMainHandItem()) == Load.EMPTY || helper.getLevel().getFluidState(pond).isEmpty(), "sneaking pours it out");
            check(helper, com.reiko.cars.pump.PumpService.emptyBuckets(player, new FluidStack(CarGameTests.bc("fuel_light"), 1000)) >= 3, "a pump sees room in it");
        });
        leave(helper, player);
        helper.succeed();
    }
}
