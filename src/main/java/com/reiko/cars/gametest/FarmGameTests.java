package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.farm.FarmGear;
import com.reiko.cars.farm.Implement;
import com.reiko.cars.farm.MownGrassBlock;
import com.reiko.cars.farm.RoundBaleBlock;
import com.reiko.cars.farm.SwathBlock;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.trailer.TrailerType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Tractors, combines and what they pull: building them, hitching up, and what every tool does to a field. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class FarmGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    /** How far a tractor's pulled along in a tick here. */
    private static final double PACE = 0.2;

    private FarmGameTests() {
    }

    // ---- a field, and somebody to work it ----

    private static void lay(GameTestHelper helper, int x0, int x1, int z0, int z1, BlockState ground, BlockState on) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                helper.setBlock(new BlockPos(x, 0, z), ground);
                helper.setBlock(new BlockPos(x, 1, z), on);
            }
        }
    }

    private static void lay(GameTestHelper helper, int x0, int x1, int z0, int z1, Block ground, Block on) {
        lay(helper, x0, x1, z0, z1, ground.defaultBlockState(), on.defaultBlockState());
    }

    private static int count(GameTestHelper helper, int y, Predicate<BlockState> what) {
        int out = 0;
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                out += what.test(helper.getBlockState(new BlockPos(x, y, z))) ? 1 : 0;
            }
        }
        return out;
    }

    private static int count(GameTestHelper helper, int y, Block what) {
        return count(helper, y, state -> state.is(what));
    }

    private static CustomCar tractor(GameTestHelper helper, ServerPlayer driver, CarType type, Build build, double x, double z) {
        CustomCar car = (CustomCar) vehicle(helper, type, x, z);
        car.setBuild(build);
        car.setFuel(car.tankCapacity());
        car.setCharge(1.0F);
        giveKey(driver, car);
        driver.startRiding(car, true);
        return car;
    }

    private static CustomTrailer hitched(GameTestHelper helper, CustomCar tractor, ExampleTrailers.Example tool) {
        CustomTrailer trailer = (CustomTrailer) ModEntities.trailer(tool.type()).create(helper.getLevel());
        trailer.setBuild(tool.build());
        Vec3 at = tractor.hitchPoint(tool.type()).subtract(tractor.forward().scale(tool.type().couplerForward()));
        trailer.moveTo(at.x, tractor.getY(), at.z, tractor.getYRot(), 0.0F);
        helper.getLevel().addFreshEntity(trailer);
        return trailer;
    }

    /** A field tractor with {@code tool} hitched behind it and let down, its driver aboard. */
    private static CustomTrailer rig(GameTestHelper helper, ServerPlayer driver, String tool, double x, double z) {
        CustomCar tractor = tractor(helper, driver, CarType.FIELD_TRACTOR_FRAME, Examples.of(CarType.FIELD_TRACTOR_FRAME), x, z);
        CustomTrailer trailer = hitched(helper, tractor, ExampleTrailers.tool(tool));
        Hitching.use(driver);
        check(helper, tractor.trailer() == trailer, tool + " is hitched");
        return trailer;
    }

    private static CustomCar tractorOf(CustomTrailer trailer) {
        return (CustomCar) trailer.tractor();
    }

    /** What's still to be done in each test, a tick at a time. (Asking the game for more ticks from inside one can make it do that one twice.) */
    private static final Map<GameTestHelper, Deque<Runnable>> TO_DO = new WeakHashMap<>();

    private static Deque<Runnable> toDo(GameTestHelper helper) {
        return TO_DO.computeIfAbsent(helper, test -> {
            Deque<Runnable> list = new ArrayDeque<>();
            test.onEachTick(() -> {
                if (!list.isEmpty()) {
                    list.poll().run();
                }
            });
            return list;
        });
    }

    /** Does {@code then} in {@code ticks} ticks. */
    private static void later(GameTestHelper helper, ServerPlayer driver, int ticks, Runnable then) {
        Deque<Runnable> list = toDo(helper);
        for (int i = 0; i < ticks; i++) {
            list.add(() -> {
            });
        }
        list.add(() -> run(helper, () -> leave(helper, driver), then));
    }

    /** Pulls {@code car} on {@code blocks}, and then does {@code then}. */
    private static void pull(GameTestHelper helper, ServerPlayer driver, CustomCar car, double blocks, Runnable then) {
        Deque<Runnable> list = toDo(helper);
        for (int i = (int) Math.ceil(blocks / PACE - 1.0E-6); i > 0; i--) {
            list.add(() -> car.setPos(car.getX(), car.getY(), car.getZ() + PACE));
        }
        later(helper, driver, 2, then);
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    private static Build with(Build build, String... parts) {
        for (String part : parts) {
            CustomPart added = CustomParts.get(part);
            for (PartSlot slot : PartSlot.of(added.kind())) {
                build = PartSlot.of(added.kind()).size() == 1 || build.has(slot) ? build.with(slot, Fitted.tight(added)) : build;
            }
        }
        return build;
    }

    private static int holds(net.minecraft.world.Container box, Item item) {
        int out = 0;
        for (int slot = 0; slot < box.getContainerSize(); slot++) {
            out += box.getItem(slot).is(item) ? box.getItem(slot).getCount() : 0;
        }
        return out;
    }

    private static int onGround(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2.0), drop -> drop.getItem().is(item)).stream().mapToInt(drop -> drop.getItem().getCount()).sum();
    }

    private static List<TrailerType> bars() {
        return Arrays.stream(TrailerType.values()).filter(TrailerType::isImplement).toList();
    }

    // ---- building them ----

    /** Every ready-made tractor, combine and tool goes together a part at a time on the bare frame, and works. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everythingOnTheFarmBuilds(GameTestHelper helper) {
        List<Examples.Wild> all = new ArrayList<>(Examples.farm());
        for (CarType type : CarType.values()) {
            if (type.isFarmFrame()) {
                all.add(new Examples.Wild(type.id(), type, Examples.color(type), Examples.of(type), com.reiko.cars.wiring.Wiring.NONE));
            }
        }
        for (Examples.Wild each : all) {
            FrameKind frame = FrameKind.of(each.type());
            Build build = Build.EMPTY;
            List<PartSlot> left = new ArrayList<>(each.build().slots());
            while (!left.isEmpty()) {
                Build now = build;
                PartSlot next = left.stream().filter(slot -> Assembly.refusal(frame, now, slot, each.build().part(slot)) == null).findFirst().orElse(null);
                if (next == null) {
                    helper.fail(each.id() + ": " + left.getFirst().id() + " won't go on: " + Assembly.refusal(frame, build, left.getFirst(), each.build().part(left.getFirst())).getString());
                }
                build = build.with(next, each.build().get(next));
                left.remove(next);
            }
            BuildStats stats = new BuildStats(frame, build);
            String line = "%s: %.0f hp, %.0f to the ground, %.0f kg, top %.2f, %d rows".formatted(each.id(), stats.horsepower, stats.drawbar, stats.mass, stats.topSpeed, stats.storageRows);
            com.mojang.logging.LogUtils.getLogger().info(line);
            check(helper, stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, stats.drawbar > 8.0 && stats.drawbar < 700.0, line);
        }
        for (ExampleTrailers.Example tool : ExampleTrailers.TOOLS) {
            CustomTrailer trailer = (CustomTrailer) ModEntities.trailer(tool.type()).create(helper.getLevel());
            trailer.setBuild(Build.EMPTY);
            check(helper, !trailer.canBeTowed(), "a bare " + tool.type().id() + " goes nowhere");
            List<PartSlot> left = new ArrayList<>(tool.build().slots());
            while (!left.isEmpty()) {
                PartSlot next = left.stream().filter(slot -> trailer.refusal(slot, tool.build().get(slot)) == null).findFirst().orElse(null);
                if (next == null) {
                    helper.fail(tool.id() + ": " + left.getFirst().id() + " won't go on: " + trailer.refusal(left.getFirst(), tool.build().get(left.getFirst())).getString());
                }
                trailer.setBuild(trailer.build().with(next, tool.build().get(next)));
                left.remove(next);
            }
            check(helper, trailer.problems().isEmpty() && trailer.canBeTowed(), tool.id() + " works: " + trailer.problems());
            check(helper, Implement.tool(tool.build()) > 0 && Implement.draft(tool.type(), tool.build()) > 0.0, tool.id() + " does something");
            check(helper, tool.stack().is(ModItems.trailer(tool.type())), tool.id() + " is an item");
        }
        helper.succeed();
    }

    /** The frames' sizes are in two places, and every part that goes on one has a shape for it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyFieldToolHasAShape(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (TrailerType type : bars()) {
            TrailerFrame frame = TrailerFrame.of(type);
            Build whole = ExampleTrailers.TOOLS.stream().filter(example -> example.type() == type).findFirst().orElseThrow().build();
            Layout layout = Layout.of(frame, whole);
            for (CustomPart part : CustomParts.ALL) {
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (!frame.has(slot) || !frame.goesOn(part)) {
                        continue;
                    }
                    List<Layout.Piece> pieces = layout.pieces(slot, part);
                    if (pieces.isEmpty() || pieces.stream().anyMatch(piece -> piece.mesh.faces == 0)) {
                        missing.add(part.id() + " on " + type.id());
                    }
                }
            }
        }
        check(helper, missing.isEmpty(), "no shape: " + missing);
        helper.succeed();
    }

    /** What goes on what: farm parts and cars' keep apart, a combine's keep to combines, and what needs turning needs something to turn it. */
    @GameTest(template = EMPTY)
    public static void farmPartsKeepToFarmFrames(GameTestHelper helper) {
        FrameKind sedan = FrameKind.of(CarType.MIDSIZE_FRAME);
        FrameKind utility = FrameKind.of(CarType.UTILITY_TRACTOR_FRAME);
        FrameKind combine = FrameKind.of(CarType.COMBINE_FRAME);
        FrameKind garden = FrameKind.of(CarType.GARDEN_TRACTOR_FRAME);
        for (CustomPart part : CustomParts.ALL) {
            for (PartSlot slot : PartSlot.of(part.kind())) {
                check(helper, !part.isFarm() || !sedan.takes(slot, part), "no " + part.id() + " on a sedan");
                check(helper, !part.isBike() || !utility.takes(slot, part), "no " + part.id() + " on a tractor");
            }
        }
        Build bare = Build.EMPTY;
        check(helper, utility.takes(PartSlot.ENGINE, CustomParts.get("engine_v8")), "a V8 goes in a tractor");
        check(helper, !utility.takes(PartSlot.PLOW, CustomParts.get("farm_header_grain")) && combine.takes(PartSlot.PLOW, CustomParts.get("farm_header_grain")), "a header's a combine's");
        check(helper, !combine.takes(PartSlot.FRONT_SUSPENSION, CustomParts.get("farm_axle_wide")) && combine.takes(PartSlot.FRONT_SUSPENSION, CustomParts.get("farm_axle_combine")), "and so are its axles");
        check(helper, Assembly.refusal(garden, bare, PartSlot.ENGINE, CustomParts.get("engine_big_six")) != null, "nor does everything go in a garden tractor");
        check(helper, FrameKind.of(CarType.ROW_CROP_FRAME).takes(PartSlot.FRONT_SUSPENSION, CustomParts.get("farm_axle_tight")) && !utility.takes(PartSlot.FRONT_SUSPENSION, CustomParts.get("farm_axle_tight")),
                "a tricycle front goes under a row-crop tractor");
        // What stands on the roof needs one that'll hold it up, and goes along when that's a roll bar; and it has to come off first.
        CustomPart beacon = CustomParts.get("farm_beacon");
        CustomPart lights = CustomParts.get("farm_worklights");
        Build canopy = bare.with(PartSlot.ROOF, Fitted.tight(CustomParts.get("farm_roof_canopy")));
        Build rollbar = bare.with(PartSlot.ROOF, Fitted.tight(CustomParts.get("farm_roof_rollbar")));
        Build umbrella = bare.with(PartSlot.ROOF, Fitted.tight(CustomParts.get("farm_roof_umbrella")));
        check(helper, Assembly.refusal(utility, bare, PartSlot.LIGHT_BAR, beacon) != null && Assembly.refusal(utility, umbrella, PartSlot.LIGHT_BAR, beacon) != null, "a beacon doesn't hang in the air");
        check(helper, Assembly.refusal(utility, canopy, PartSlot.LIGHT_BAR, beacon) == null && Assembly.refusal(utility, rollbar, PartSlot.LIGHT_BAR, beacon) == null, "it stands on a canopy, or a roll bar");
        check(helper, Assembly.refusal(utility, canopy, PartSlot.LIGHT_BAR, lights) == null && Assembly.refusal(utility, rollbar, PartSlot.LIGHT_BAR, lights) != null, "a row of lamps takes a whole roof");
        float high = Layout.of(utility, canopy.with(PartSlot.LIGHT_BAR, Fitted.tight(beacon))).middle(PartSlot.LIGHT_BAR, beacon)[1];
        float low = Layout.of(utility, rollbar.with(PartSlot.LIGHT_BAR, Fitted.tight(beacon))).middle(PartSlot.LIGHT_BAR, beacon)[1];
        check(helper, low < high - 2.0F, "it's lower down on a roll bar: " + low + " under " + high);
        check(helper, Assembly.refusal(combine, bare, PartSlot.MIRRORS, CustomParts.get("farm_mirrors_long")) != null && Assembly.refusal(utility, bare, PartSlot.MIRRORS, CustomParts.get("farm_mirrors_long")) == null,
                "a combine's mirrors are on its cab");
        // Four wheels drive only if the front ones can.
        Build four = with(Examples.of(CarType.UTILITY_TRACTOR_FRAME), "farm_drive_four").with(PartSlot.FRONT_SUSPENSION, tight("farm_axle_wide"));
        check(helper, new BuildStats(utility, four).problems.stream().anyMatch(problem -> problem.reason() == BuildStats.Reason.NEEDS_DRIVEN_AXLE), "a driven front needs an axle to drive");
        // A baler with nothing to turn it.
        CustomTrailer baler = (CustomTrailer) ModEntities.trailer(TrailerType.FIELD_CHASSIS_FRAME).create(helper.getLevel());
        baler.setBuild(ExampleTrailers.tool("square_baler").build().with(PartSlot.COUPLER, tight("farm_imp_clevis")));
        check(helper, baler.problems().stream().anyMatch(problem -> problem.reason() == BuildStats.Reason.NEEDS_SHAFT), "a baler needs its shaft: " + baler.problems());
        helper.succeed();
    }

    // ---- hitching ----

    /** The hitch key hitches a tool, then lets it down and picks it up; held, it lets go. And three points take three points. */
    @GameTest(template = YARD, timeoutTicks = 100)
    public static void theHitchKeyWorksTheTool(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar field = tractor(helper, driver, CarType.FIELD_TRACTOR_FRAME, Examples.of(CarType.FIELD_TRACTOR_FRAME), 5.5, 8.0);
            CustomTrailer plow = hitched(helper, field, ExampleTrailers.tool("plow"));
            check(helper, Hitching.available(field, driver) == Hitching.Action.HITCH, "there's a plow to hitch: " + Hitching.available(field, driver));
            Hitching.use(driver);
            check(helper, field.trailer() == plow && !plow.implement().isDown(), "hitched, and up");
            check(helper, Hitching.available(field, driver) == Hitching.Action.TOOL_DOWN, "then the key lets it down");
            Hitching.use(driver);
            check(helper, plow.implement().isDown() && Hitching.available(field, driver) == Hitching.Action.TOOL_UP, "down");
            Hitching.use(driver);
            check(helper, !plow.implement().isDown() && field.trailer() == plow, "and up again");
            Hitching.use(driver);
            Hitching.letGo(driver);
            check(helper, field.trailer() == null && !plow.implement().isDown(), "held, it lets go of it where it stands");
            plow.discard();
            // A drawbar carries nothing.
            Build old = with(Examples.of(CarType.FIELD_TRACTOR_FRAME), "farm_hitch_drawbar");
            field.setBuild(old);
            CustomTrailer again = hitched(helper, field, ExampleTrailers.tool("plow"));
            check(helper, Hitching.available(field, driver) != Hitching.Action.HITCH, "a drawbar has no arms to lift one with");
            again.discard();
            CustomTrailer drawn = hitched(helper, field, ExampleTrailers.tool("big_plow"));
            Hitching.use(driver);
            check(helper, field.trailer() == drawn, "but it pulls one on wheels");
            drawn.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** What's more than a tractor can pull doesn't move, but for a drive that creeps; and what it can, it pulls at a walk. */
    @GameTest(template = YARD, timeoutTicks = 100)
    public static void aSmallTractorBogsDown(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar garden = tractor(helper, driver, CarType.GARDEN_TRACTOR_FRAME, with(Examples.of(CarType.GARDEN_TRACTOR_FRAME), "farm_gearbox_crash"), 5.5, 8.0);
            CustomTrailer plow = hitched(helper, garden, ExampleTrailers.tool("big_plow"));
            Hitching.use(driver);
            check(helper, garden.trailer() == plow, "hitched");
            check(helper, !CustomCar.isBogged(garden) && FarmGear.draft(garden) == 0.0, "carried, it's no trouble");
            Hitching.use(driver);
            check(helper, CustomCar.isBogged(garden), "in the ground, it's too much: " + FarmGear.draft(garden) + " of " + FarmGear.drawbar(garden));
            check(helper, FarmGear.pace(garden, garden.stats().topSpeed) < 0.05, "it hardly moves");
            garden.setBuild(with(garden.build(), "farm_gearbox_hydro"));
            check(helper, !CustomCar.isBogged(garden), "but a hydrostatic drive creeps");
            plow.discard();
            garden.discard();
            CustomCar field = tractor(helper, driver, CarType.FIELD_TRACTOR_FRAME, Examples.of(CarType.FIELD_TRACTOR_FRAME), 5.5, 8.0);
            hitched(helper, field, ExampleTrailers.tool("big_plow"));
            Hitching.use(driver);
            Hitching.use(driver);
            double strong = FarmGear.strength(field);
            check(helper, strong >= 1.0, "a field tractor pulls it: " + strong);
            double pace = FarmGear.pace(field, field.stats().topSpeed) * field.stats().topSpeed;
            check(helper, pace > 0.12 && pace < 0.3, "at " + pace + " blocks a tick");
        });
        leave(helper, driver);
        helper.succeed();
    }

    // ---- the ground ----

    /** A moldboard makes farmland of grass, plants and all, three blocks wide and no more; carried, it does nothing. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void aPlowTurnsGrassOver(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer plow = rig(helper, driver, "plow", 5.5, 7.0);
            pull(helper, driver, tractorOf(plow), 5.0, () -> {
                check(helper, count(helper, 0, Blocks.FARMLAND) == 0, "carried, it turns nothing");
                Hitching.use(driver);
                pull(helper, driver, tractorOf(plow), 12.0, () -> {
                    int turned = count(helper, 0, Blocks.FARMLAND);
                    check(helper, turned >= 33 && turned <= 42 && turned % 3 == 0, "three wide: " + turned);
                    for (int z = 0; z < 34; z++) {
                        boolean here = helper.getBlockState(new BlockPos(5, 0, z)).is(Blocks.FARMLAND);
                        check(helper, helper.getBlockState(new BlockPos(4, 0, z)).is(Blocks.FARMLAND) == here && helper.getBlockState(new BlockPos(6, 0, z)).is(Blocks.FARMLAND) == here, "straight across at " + z);
                        check(helper, !here || helper.getBlockState(new BlockPos(5, 1, z)).isAir(), "and nothing's left standing at " + z);
                    }
                    check(helper, plow.implement().done() == turned, "it counted " + plow.implement().done());
                    check(helper, AdvancementGameTests.earned(driver, "field_work"), "which is an achievement");
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    /** A disc cuts grass up the first time, and makes a seedbed of it the second. With wings it's nine wide. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void aDiscTakesTwoPasses(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.AIR);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer disc = rig(helper, driver, "disc", 5.0, 8.0);
            CustomCar tractor = tractorOf(disc);
            Hitching.use(driver);
            check(helper, disc.implement().width() == 9, "nine wide");
            pull(helper, driver, tractor, 14.0, () -> {
                int cut = count(helper, 0, Blocks.DIRT);
                check(helper, cut >= 9 * 12 && cut % 9 == 0 && count(helper, 0, Blocks.FARMLAND) == 0, "cut up: " + cut);
                check(helper, AdvancementGameTests.earned(driver, "nine_wide"), "nine at once is an achievement");
                Hitching.use(driver);
                tractor.setPos(tractor.getX(), tractor.getY(), helper.absoluteVec(new Vec3(5.0, 1.0, 8.0)).z);
                Hitching.use(driver);
                pull(helper, driver, tractor, 14.0, () -> {
                    check(helper, count(helper, 0, Blocks.FARMLAND) >= 9 * 11, "and a seedbed: " + count(helper, 0, Blocks.FARMLAND));
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    /** A tiller does it all in one go, and what's sown behind its cage roller has a start on the rest. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void rolledGroundGrowsFaster(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.AIR);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer tiller = rig(helper, driver, "tiller", 5.5, 7.0);
            CustomCar tractor = tractorOf(tiller);
            Hitching.use(driver);
            pull(helper, driver, tractor, 14.0, () -> {
                check(helper, count(helper, 0, Blocks.FARMLAND) >= 36, "tilled in one go: " + count(helper, 0, Blocks.FARMLAND));
                tiller.discard();
                tractor.discard();
                CustomTrailer planter = rig(helper, driver, "planter", 5.5, 7.0);
                for (int slot = 0; slot < 9; slot++) {
                    planter.cargo().setItem(slot, new ItemStack(Items.WHEAT_SEEDS, 64));
                }
                Hitching.use(driver);
                pull(helper, driver, tractorOf(planter), 14.0, () -> {
                    int ahead = count(helper, 1, state -> state.is(Blocks.WHEAT) && state.getValue(CropBlock.AGE) == 1);
                    check(helper, ahead >= 27, "a stage ahead: " + ahead + " of " + count(helper, 1, Blocks.WHEAT));
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    // ---- sowing ----

    /** A drill sows every block of farmland it goes over with what's first in its hopper, one seed to each. */
    @GameTest(template = YARD, timeoutTicks = 160)
    public static void aDrillSowsAField(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.FARMLAND, Blocks.AIR);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer drill = rig(helper, driver, "drill", 5.5, 8.0);
            check(helper, drill.cargoRows() == 3, "tubs hold three rows: " + drill.cargoRows());
            drill.cargo().setItem(0, new ItemStack(Items.CARROT, 40));
            drill.cargo().setItem(5, new ItemStack(Items.WHEAT_SEEDS, 64));
            Hitching.use(driver);
            pull(helper, driver, tractorOf(drill), 13.0, () -> {
                int carrots = count(helper, 1, Blocks.CARROTS);
                int wheat = count(helper, 1, Blocks.WHEAT);
                check(helper, carrots == 40 && wheat > 10 && (carrots + wheat) % 5 == 0, "carrots until they run out, and then wheat: " + carrots + " and " + wheat);
                check(helper, holds(drill.cargo(), Items.WHEAT_SEEDS) == 64 - wheat && holds(drill.cargo(), Items.CARROT) == 0, "a seed to each");
                leave(helper, driver);
                helper.succeed();
            });
        });
    }

    /** A planter has a box for each row: what's in it goes in that one, and an empty one leaves a gap. */
    @GameTest(template = YARD, timeoutTicks = 160)
    public static void aPlanterSowsRows(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.FARMLAND, Blocks.AIR);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer planter = rig(helper, driver, "planter", 5.5, 8.0);
            // (Three rows, from the first three of the nine boxes it has; the rest are spare. South is away, so east is to its left.)
            planter.cargo().setItem(0, new ItemStack(Items.PUMPKIN_SEEDS, 4));
            planter.cargo().setItem(2, new ItemStack(Items.BEETROOT_SEEDS, 64));
            planter.cargo().setItem(7, new ItemStack(Items.PUMPKIN_SEEDS, 64));
            Hitching.use(driver);
            pull(helper, driver, tractorOf(planter), 13.0, () -> {
                int pumpkins = count(helper, 1, Blocks.PUMPKIN_STEM);
                int beets = count(helper, 1, Blocks.BEETROOTS);
                check(helper, pumpkins >= 11 && beets == pumpkins, pumpkins + " stems and " + beets + " beets");
                for (int z = 0; z < 34; z++) {
                    check(helper, helper.getBlockState(new BlockPos(5, 1, z)).isAir(), "nothing between them");
                    check(helper, !helper.getBlockState(new BlockPos(4, 1, z)).is(Blocks.PUMPKIN_STEM), "the left box sows on the left");
                }
                leave(helper, driver);
                helper.succeed();
            });
        });
    }

    // ---- hay ----

    /** Mown, raked and baled: grass lies in swaths, a baler won't have it green, a rake turns it, and nine layers make a bale. */
    @GameTest(template = YARD, timeoutTicks = 500)
    public static void hayFromGrassToBale(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer mower = rig(helper, driver, "mower", 5.5, 7.0);
            Hitching.use(driver);
            pull(helper, driver, tractorOf(mower), 16.0, () -> {
                int swaths = count(helper, 1, state -> state.is(ModBlocks.SWATH.get()) && state.getValue(SwathBlock.KIND) == SwathBlock.Kind.GRASS);
                check(helper, swaths >= 42 && count(helper, 0, ModBlocks.MOWN_GRASS.get()) == swaths, swaths + " of grass on " + count(helper, 0, ModBlocks.MOWN_GRASS.get()) + " mown");
                CustomCar tractor = tractorOf(mower);
                mower.discard();
                tractor.discard();
                CustomTrailer baler = rig(helper, driver, "square_baler", 5.5, 9.0);
                Hitching.use(driver);
                pull(helper, driver, tractorOf(baler), 6.0, () -> {
                    check(helper, count(helper, 1, state -> state.is(ModBlocks.SWATH.get())) == swaths && baler.implement().fill() == 0.0F, "it's too green to bale");
                    CustomCar second = tractorOf(baler);
                    baler.discard();
                    second.discard();
                    CustomTrailer rake = rig(helper, driver, "rake", 5.5, 8.0);
                    Hitching.use(driver);
                    pull(helper, driver, tractorOf(rake), 17.0, () -> {
                        int hay = count(helper, 1, state -> state.is(ModBlocks.SWATH.get()) && state.getValue(SwathBlock.KIND) == SwathBlock.Kind.HAY);
                        int beside = count(helper, 1, state -> state.is(ModBlocks.SWATH.get())) - hay;
                        check(helper, hay >= 10 && hay <= 17 && beside <= 9, "one row of hay: " + hay + ", and " + beside + " it hadn't come to");
                        CustomCar third = tractorOf(rake);
                        rake.discard();
                        third.discard();
                        CustomTrailer again = rig(helper, driver, "square_baler", 5.5, 9.0);
                        Hitching.use(driver);
                        pull(helper, driver, tractorOf(again), 18.0, () -> {
                            int bales = count(helper, 1, ModBlocks.MEADOW_BALE.get()) + onGround(helper, ModItems.MEADOW_BALE.get());
                            check(helper, bales >= 5 && bales <= swaths * 2 / 9, bales + " bales of " + swaths + " swaths");
                            check(helper, AdvancementGameTests.earned(driver, "baled"), "which is an achievement");
                            leave(helper, driver);
                            helper.succeed();
                        });
                    });
                });
            });
        });
    }

    /** Straw rolls up into round bales, a wagon picks bales up and stacks them, and a loader does too. */
    @GameTest(template = YARD, timeoutTicks = 400)
    public static void roundBalesAndAWagon(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.AIR);
        BlockState straw = ModBlocks.SWATH.get().defaultBlockState().setValue(SwathBlock.KIND, SwathBlock.Kind.STRAW).setValue(SwathBlock.LAYERS, 8);
        lay(helper, 5, 5, 6, 26, Blocks.GRASS_BLOCK.defaultBlockState(), straw);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer baler = rig(helper, driver, "round_baler", 5.5, 9.0);
            Hitching.use(driver);
            pull(helper, driver, tractorOf(baler), 16.0, () -> {
                int rolls = count(helper, 1, ModBlocks.ROUND_STRAW_BALE.get());
                check(helper, rolls >= 2, "round bales: " + rolls + ", and " + onGround(helper, ModBlocks.ROUND_STRAW_BALE.get().asItem()) + " loose");
                check(helper, AdvancementGameTests.earned(driver, "round_bale"), "which is an achievement");
                CustomCar tractor = tractorOf(baler);
                baler.discard();
                tractor.discard();
                lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.AIR);
                // Four in a row on its left (which is east, facing south).
                for (int z = 10; z <= 16; z += 2) {
                    helper.setBlock(new BlockPos(6, 1, z), Blocks.HAY_BLOCK);
                }
                CustomTrailer wagon = rig(helper, driver, "bale_wagon", 4.0, 9.0);
                Hitching.use(driver);
                pull(helper, driver, tractorOf(wagon), 16.0, () -> {
                    check(helper, holds(wagon.cargo(), Items.HAY_BLOCK) == 4 && count(helper, 1, Blocks.HAY_BLOCK) == 0, "four aboard: " + holds(wagon.cargo(), Items.HAY_BLOCK));
                    tractorOf(wagon).gear().unload(driver);
                    check(helper, wagon.cargo().isEmpty() && count(helper, 1, Blocks.HAY_BLOCK) == 2 && count(helper, 2, Blocks.HAY_BLOCK) == 2,
                            "and stacked: " + count(helper, 1, Blocks.HAY_BLOCK) + " and " + count(helper, 2, Blocks.HAY_BLOCK));
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    /** Animals eat a round hay bale down in four, two at a time. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void cowsEatARoundBale(GameTestHelper helper) {
        lay(helper, 0, 9, 0, 11, Blocks.GRASS_BLOCK, Blocks.AIR);
        BlockPos at = new BlockPos(5, 1, 5);
        helper.setBlock(at, ModBlocks.ROUND_HAY_BALE.get());
        Cow cow = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.COW, 3, 1, 5);
        check(helper, !RoundBaleBlock.feed(helper.getLevel(), helper.absolutePos(at), helper.getBlockState(at)), "one cow by itself leaves it");
        Cow other = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.COW, 7, 1, 5);
        for (int eaten = 1; eaten <= 4; eaten++) {
            cow.resetLove();
            other.resetLove();
            check(helper, RoundBaleBlock.feed(helper.getLevel(), helper.absolutePos(at), helper.getBlockState(at)) && cow.isInLove() && other.isInLove(), "they're fed");
            BlockState left = helper.getBlockState(at);
            check(helper, eaten == 4 ? left.isAir() : left.is(ModBlocks.ROUND_HAY_BALE.get()) && left.getValue(RoundBaleBlock.EATEN) == eaten, eaten + " eaten: " + left);
        }
        helper.succeed();
    }

    // ---- looking after a field ----

    /** A spreader feeds a crop, and a sprayer waters it and puts out what's burning. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void spreadAndSpray(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.FARMLAND, Blocks.WHEAT);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer spreader = rig(helper, driver, "spreader", 5.0, 9.0);
            spreader.cargo().setItem(0, new ItemStack(Items.BONE_MEAL, 64));
            Hitching.use(driver);
            pull(helper, driver, tractorOf(spreader), 12.0, () -> {
                int grown = count(helper, 1, state -> state.is(Blocks.WHEAT) && state.getValue(CropBlock.AGE) > 1);
                int used = 64 - holds(spreader.cargo(), Items.BONE_MEAL);
                check(helper, grown >= 90 && used >= grown / 3 - 2 && used <= grown / 3 + 12, grown + " fed with " + used);
                CustomCar tractor = tractorOf(spreader);
                spreader.discard();
                tractor.discard();
                lay(helper, 0, 9, 0, 33, Blocks.FARMLAND, Blocks.AIR);
                helper.setBlock(new BlockPos(2, 0, 12), Blocks.NETHERRACK);
                helper.setBlock(new BlockPos(2, 1, 12), Blocks.FIRE);
                CustomTrailer sprayer = rig(helper, driver, "sprayer", 5.0, 9.0);
                sprayer.tank().fill(new FluidStack(Fluids.WATER, 8000), IFluidHandler.FluidAction.EXECUTE);
                Hitching.use(driver);
                pull(helper, driver, tractorOf(sprayer), 12.0, () -> {
                    int wet = count(helper, 0, state -> state.is(Blocks.FARMLAND) && state.getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE);
                    check(helper, wet >= 90 && sprayer.tank().getFluidAmount() == 8000 - 15 * (wet + 1), wet + " watered, " + sprayer.tank().getFluidAmount() + " left");
                    check(helper, helper.getBlockState(new BlockPos(2, 1, 12)).isAir(), "and the fire's out");
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    /** A box blade takes a bump off, fills a hole with it and leaves a path; a post driver leaves a fence. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void gradedAndFenced(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        driver.setGameMode(GameType.SURVIVAL);
        lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.AIR);
        lay(helper, 4, 6, 9, 9, Blocks.DIRT, Blocks.DIRT);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer box = rig(helper, driver, "box_blade", 5.5, 7.0);
            for (int x = 4; x <= 6; x++) {
                helper.setBlock(new BlockPos(x, 0, 12), Blocks.AIR);
            }
            Hitching.use(driver);
            pull(helper, driver, tractorOf(box), 14.0, () -> {
                check(helper, count(helper, 1, Blocks.DIRT) == 0, "the bump's gone");
                check(helper, count(helper, 0, Blocks.DIRT_PATH) >= 36 && count(helper, 0, Blocks.AIR) == 0, "and the hole's full: " + count(helper, 0, Blocks.DIRT_PATH));
                CustomCar tractor = tractorOf(box);
                box.discard();
                tractor.discard();
                CustomTrailer posts = rig(helper, driver, "post_driver", 5.5, 7.0);
                posts.cargo().setItem(0, new ItemStack(Items.OAK_FENCE, 8));
                driver.getInventory().add(new ItemStack(Items.SPRUCE_FENCE, 2));
                Hitching.use(driver);
                pull(helper, driver, tractorOf(posts), 14.0, () -> {
                    int oak = count(helper, 1, Blocks.OAK_FENCE);
                    int spruce = count(helper, 1, Blocks.SPRUCE_FENCE);
                    check(helper, oak == 8 && spruce == 2, oak + " out of its hopper and " + spruce + " out of a pocket");
                    int linked = count(helper, 1, state -> state.is(Blocks.OAK_FENCE) && state.getValue(net.minecraft.world.level.block.FenceBlock.NORTH) && state.getValue(net.minecraft.world.level.block.FenceBlock.SOUTH));
                    check(helper, linked >= 7, "all joined up: " + linked);
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    // ---- lawns ----

    /** A deck cuts what's grass and leaves flowers; its roller leaves stripes; and what it cuts goes in the bags. */
    @GameTest(template = YARD, timeoutTicks = 160)
    public static void aLawnInStripes(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.GRASS_BLOCK, Blocks.SHORT_GRASS);
        for (int z = 0; z < 34; z += 6) {
            helper.setBlock(new BlockPos(5, 1, z), Blocks.POPPY);
        }
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar mower = tractor(helper, driver, CarType.GARDEN_TRACTOR_FRAME, Examples.of(CarType.GARDEN_TRACTOR_FRAME), 5.5, 4.0);
            pull(helper, driver, mower, 4.0, () -> {
                check(helper, count(helper, 0, ModBlocks.MOWN_GRASS.get()) == 0, "with its deck up it cuts nothing");
                check(helper, mower.isEngineRunning(), "running: " + mower.problems() + ", " + mower.canRun() + ", fuel " + mower.hasFuel() + ", driver " + mower.getControllingPassenger());
                mower.gear().moveDeck(driver);
                check(helper, mower.gear().isDeckDown(), "down");
                pull(helper, driver, mower, 20.0, () -> {
                    int cut = count(helper, 0, state -> state.is(ModBlocks.MOWN_GRASS.get()) && state.getValue(MownGrassBlock.STRIPE) != MownGrassBlock.Stripe.NONE);
                    check(helper, cut >= 54 && cut <= 66, "striped: " + cut);
                    check(helper, count(helper, 1, Blocks.POPPY) == 6, "round the flowers");
                    int clippings = holds(mower.bed(), ModItems.GRASS_CLIPPINGS.get());
                    check(helper, clippings >= cut && onGround(helper, ModItems.GRASS_CLIPPINGS.get()) == 0 && count(helper, 1, ModBlocks.SWATH.get()) == 0, "in the bags: " + clippings);
                    check(helper, AdvancementGameTests.earned(driver, "mowed_lawn"), "which is an achievement");
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    // ---- harvest ----

    /** A combine cuts what's ripe five wide, leaves the rest, drops its straw behind it, and pours what it's got in a chest. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void aCombineBringsItIn(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.FARMLAND.defaultBlockState(), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
        lay(helper, 0, 9, 18, 18, Blocks.FARMLAND.defaultBlockState(), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 3));
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar combine = tractor(helper, driver, CarType.COMBINE_FRAME, Examples.of(CarType.COMBINE_FRAME), 5.5, 5.0);
            check(helper, combine.gear().header() == 1 && combine.gear().hasAuger(), "it's a combine");
            combine.gear().moveFront(driver);
            check(helper, combine.isPlowDown() && !CustomCar.isBogged(combine), "its header's down: takes " + FarmGear.draft(combine) + " of " + FarmGear.drawbar(combine));
            pull(helper, driver, combine, 18.0, () -> {
                int stubble = 0;
                for (int z = 10; z < 25; z++) {
                    for (int x = 3; x <= 7; x++) {
                        BlockState there = helper.getBlockState(new BlockPos(x, 1, z));
                        check(helper, there.is(Blocks.WHEAT) == (z == 18), "at " + x + ", " + z + ": " + there);
                        stubble += there.is(Blocks.WHEAT) ? 0 : 1;
                    }
                }
                check(helper, holds(combine.bed(), Items.WHEAT) >= stubble, "wheat aboard: " + holds(combine.bed(), Items.WHEAT) + " of " + stubble);
                check(helper, holds(combine.bed(), Items.WHEAT_SEEDS) > 20, "and its seed");
                check(helper, AdvancementGameTests.earned(driver, "harvested"), "which is an achievement");
                combine.gear().moveFront(driver);
                // Its spout's over a chest.
                combine.gear().unload(driver);
                check(helper, combine.gear().isAugerOut(), "the auger's out");
                Vec3 spout = combine.gear().spout();
                BlockPos chest = BlockPos.containing(spout.x, helper.absoluteVec(new Vec3(0.0, 1.0, 0.0)).y, spout.z);
                helper.getLevel().setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
                later(helper, driver, 60, () -> {
                    int out = net.minecraft.world.level.block.ChestBlock.getContainer((net.minecraft.world.level.block.ChestBlock) Blocks.CHEST, helper.getLevel().getBlockState(chest), helper.getLevel(), chest, true)
                            .countItem(Items.WHEAT);
                    check(helper, out > 20, "poured out: " + out + " with the spout at " + spout + " and the chest at " + chest);
                    check(helper, AdvancementGameTests.earned(driver, "unloaded"), "which is an achievement");
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    /** Straw falls in a row behind a combine, and one that chops it leaves none. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void strawBehindACombine(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.FARMLAND.defaultBlockState(), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar combine = tractor(helper, driver, CarType.COMBINE_FRAME, Examples.of(CarType.COMBINE_FRAME), 5.5, 5.0);
            combine.gear().moveFront(driver);
            pull(helper, driver, combine, 20.0, () -> {
                int straw = 0;
                for (int z = 0; z < 34; z++) {
                    BlockState there = helper.getBlockState(new BlockPos(5, 1, z));
                    straw += there.is(ModBlocks.SWATH.get()) && there.getValue(SwathBlock.KIND) == SwathBlock.Kind.STRAW ? there.getValue(SwathBlock.LAYERS) : 0;
                }
                check(helper, straw >= 25, "straw in a row: " + straw);
                combine.discard();
                lay(helper, 0, 9, 0, 33, Blocks.FARMLAND.defaultBlockState(), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
                CustomCar chops = tractor(helper, driver, CarType.COMBINE_FRAME, with(Examples.of(CarType.COMBINE_FRAME), "farm_straw_chopper"), 5.5, 5.0);
                chops.gear().moveFront(driver);
                pull(helper, driver, chops, 20.0, () -> {
                    check(helper, count(helper, 1, ModBlocks.SWATH.get()) == 0, "chopped up: " + count(helper, 1, ModBlocks.SWATH.get()));
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    /** A row header leaves cane to grow again, and a melon header leaves the vines. */
    @GameTest(template = YARD, timeoutTicks = 300)
    public static void tallCropsAndMelons(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        lay(helper, 0, 9, 0, 33, Blocks.DIRT, Blocks.AIR);
        for (int x = 3; x <= 7; x++) {
            for (int z = 12; z <= 20; z++) {
                helper.setBlock(new BlockPos(x, 0, z), z % 2 == 0 ? Blocks.SAND : Blocks.WATER);
                if (z % 2 == 0) {
                    for (int y = 1; y <= 3; y++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.SUGAR_CANE);
                    }
                }
            }
        }
        run(helper, () -> leave(helper, driver), () -> {
            Build corn = Examples.farm("corn_combine").build();
            CustomCar combine = tractor(helper, driver, CarType.COMBINE_FRAME, corn, 5.5, 5.0);
            combine.gear().moveFront(driver);
            pull(helper, driver, combine, 18.0, () -> {
                check(helper, count(helper, 1, Blocks.SUGAR_CANE) == 25 && count(helper, 2, Blocks.SUGAR_CANE) == 0, "every foot's left standing: " + count(helper, 1, Blocks.SUGAR_CANE));
                check(helper, holds(combine.bed(), Items.SUGAR_CANE) >= 50, "cane aboard: " + holds(combine.bed(), Items.SUGAR_CANE));
                combine.discard();
                lay(helper, 0, 9, 0, 33, Blocks.DIRT, Blocks.AIR);
                for (int z = 12; z <= 20; z++) {
                    helper.setBlock(new BlockPos(4, 0, z), Blocks.FARMLAND);
                    helper.setBlock(new BlockPos(4, 1, z), Blocks.MELON_STEM);
                    helper.setBlock(new BlockPos(5, 1, z), z % 2 == 0 ? Blocks.MELON : Blocks.AIR);
                }
                CustomCar second = tractor(helper, driver, CarType.COMBINE_FRAME, with(corn, "farm_header_vine", "farm_tire_lug"), 5.5, 5.0);
                second.gear().moveFront(driver);
                pull(helper, driver, second, 18.0, () -> {
                    check(helper, count(helper, 1, Blocks.MELON) == 0 && count(helper, 1, Blocks.MELON_STEM) == 9, "the vines are left: " + count(helper, 1, Blocks.MELON_STEM));
                    check(helper, holds(second.bed(), Items.MELON) >= 5, "melons aboard, whole: " + holds(second.bed(), Items.MELON));
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    // ---- the loader ----

    /** A loader digs a bank away, carries it, and tips it out where it's wanted. */
    @GameTest(template = YARD, timeoutTicks = 260)
    public static void aLoaderDigsAndTips(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        driver.setGameMode(GameType.SURVIVAL);
        lay(helper, 0, 9, 0, 33, Blocks.STONE, Blocks.AIR);
        lay(helper, 4, 6, 14, 16, Blocks.STONE, Blocks.DIRT);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar loader = tractor(helper, driver, CarType.UTILITY_TRACTOR_FRAME, Examples.of(CarType.UTILITY_TRACTOR_FRAME), 5.0, 6.0);
            check(helper, loader.gear().hasLoader(), "it has a loader");
            loader.gear().moveFront(driver);
            pull(helper, driver, loader, 8.0, () -> {
                int dug = 9 - count(helper, 1, Blocks.DIRT);
                check(helper, dug >= 2 && loader.machineLoad() == dug, "dug " + dug + ", and carries " + loader.machineLoad());
                check(helper, holds(loader.gear().bucket(), Items.DIRT) == dug, "dirt");
                loader.gear().tip(driver);
                check(helper, loader.machineLoad() == dug, "it won't tip on the ground");
                loader.gear().moveFront(driver);
                loader.setPos(helper.absoluteVec(new Vec3(5.0, 1.0, 22.0)));
                loader.gear().tip(driver);
                later(helper, driver, 60, () -> {
                    int out = count(helper, 1, Blocks.DIRT) + count(helper, 2, Blocks.DIRT) - (9 - dug) + onGround(helper, Items.DIRT);
                    check(helper, loader.gear().bucket().isEmpty() && loader.machineLoad() == 0 && out == dug, "tipped out: " + out + " of " + dug + ", " + holds(loader.gear().bucket(), Items.DIRT) + " left");
                    leave(helper, driver);
                    helper.succeed();
                });
            });
        });
    }

    // ---- the rest of it ----

    /** Auto-steer turns it back toward the middle of its row and the way the field runs, only with a tool down. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void autoSteerHoldsARow(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomTrailer plow = rig(helper, driver, "plow", 5.5, 9.0);
            CustomCar tractor = tractorOf(plow);
            FarmGear gear = tractor.gear();
            check(helper, gear.hasGuidance() && Float.isNaN(gear.guide(0.2)), "it's off to begin with");
            gear.guide(driver);
            check(helper, gear.isGuided() && Float.isNaN(gear.guide(0.2)), "and there's nothing to steer for with the plow up");
            Hitching.use(driver);
            // On its line, it goes straight; off it, it comes back; and it settles there from anywhere near.
            for (float yaw : new float[] {0.0F, 90.0F, 180.0F, -90.0F}) {
                for (double off : new double[] {-0.4, -0.2, 0.0, 0.3, 0.45}) {
                    for (float turned : new float[] {-12.0F, 0.0F, 9.0F}) {
                        Vec3 middle = helper.absoluteVec(new Vec3(5.5, 1.0, 15.5));
                        middle = Vec3.atBottomCenterOf(BlockPos.containing(middle));
                        boolean along = yaw % 180.0F == 0.0F;
                        double x = middle.x + (along ? off : 0.0);
                        double z = middle.z + (along ? 0.0 : off);
                        float way = yaw + turned;
                        for (int i = 0; i < 160; i++) {
                            tractor.setPos(x, tractor.getY(), z);
                            tractor.setYRot(way);
                            float turn = gear.guide(0.2);
                            check(helper, !Float.isNaN(turn), "it steers at " + off + " off, " + turned + " round from " + yaw);
                            way -= turn;
                            double sin = Math.sin(Math.toRadians(way));
                            double cos = Math.cos(Math.toRadians(way));
                            x -= sin * 0.2;
                            z += cos * 0.2;
                        }
                        double left = Math.abs((along ? x : z) - Math.floor(along ? x : z) - 0.5);
                        check(helper, left < 0.06 && Math.abs(net.minecraft.util.Mth.wrapDegrees(way - yaw)) < 1.5F, "from " + off + " off and " + turned + " round it ends " + left + " off, going " + way + " for " + yaw);
                    }
                }
            }
            tractor.setYRot(45.0F);
            check(helper, Float.isNaN(gear.guide(0.2)), "on the slant, it leaves it to whoever's driving");
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** What's in a grain tank, a bucket and a baler is still there after the world's been saved. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void farmGearIsKept(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar loader = tractor(helper, driver, CarType.UTILITY_TRACTOR_FRAME, Examples.of(CarType.UTILITY_TRACTOR_FRAME), 5.0, 8.0);
            loader.gear().bucket().setItem(0, new ItemStack(Items.GRAVEL, 7));
            loader.gear().moveFront(driver);
            CompoundTag tag = new CompoundTag();
            loader.saveWithoutId(tag);
            CustomCar again = (CustomCar) vehicle(helper, CarType.UTILITY_TRACTOR_FRAME, 5.0, 20.0);
            again.load(tag);
            check(helper, holds(again.gear().bucket(), Items.GRAVEL) == 7 && again.isPlowDown() && again.build().equals(loader.build()), "a loader with gravel in it");
            again.discard();
            driver.stopRiding();
            loader.discard();
            CustomTrailer drill = (CustomTrailer) ModEntities.trailer(TrailerType.DRAWN_BAR_FRAME).create(helper.getLevel());
            drill.setBuild(ExampleTrailers.tool("drill").build());
            drill.cargo().setItem(20, new ItemStack(Items.WHEAT_SEEDS, 33));
            CompoundTag saved = new CompoundTag();
            drill.saveWithoutId(saved);
            CustomTrailer back = (CustomTrailer) ModEntities.trailer(TrailerType.DRAWN_BAR_FRAME).create(helper.getLevel());
            back.load(saved);
            check(helper, holds(back.cargo(), Items.WHEAT_SEEDS) == 33 && back.build().equals(drill.build()), "a drill with seed in it");
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** Hay dries in the sun, and mown grass grows back. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void grassDriesAndGrowsBack(GameTestHelper helper) {
        lay(helper, 0, 9, 0, 11, ModBlocks.MOWN_GRASS.get(), Blocks.AIR);
        BlockPos at = new BlockPos(4, 1, 4);
        helper.setBlock(at, ModBlocks.SWATH.get().defaultBlockState().setValue(SwathBlock.LAYERS, 3));
        helper.getLevel().setDayTime(6000L);
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(5L);
        int ticks = 0;
        for (; ticks < 200 && helper.getBlockState(at).getValue(SwathBlock.KIND) == SwathBlock.Kind.GRASS; ticks++) {
            helper.getBlockState(at).randomTick(helper.getLevel(), helper.absolutePos(at), random);
        }
        check(helper, helper.getBlockState(at).getValue(SwathBlock.KIND) == SwathBlock.Kind.HAY && helper.getBlockState(at).getValue(SwathBlock.LAYERS) == 3, "dry in " + ticks);
        BlockPos lawn = new BlockPos(7, 0, 7);
        for (ticks = 0; ticks < 2000 && helper.getBlockState(lawn).is(ModBlocks.MOWN_GRASS.get()); ticks++) {
            helper.getBlockState(lawn).randomTick(helper.getLevel(), helper.absolutePos(lawn), random);
        }
        check(helper, helper.getBlockState(lawn).is(Blocks.GRASS_BLOCK), "grown out in " + ticks + ": " + helper.getBlockState(lawn));
        check(helper, helper.getBlockState(lawn).is(net.minecraft.tags.BlockTags.DIRT), "and it's grass");
        helper.succeed();
    }
}
