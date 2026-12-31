package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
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
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Showing;
import com.reiko.cars.machining.Operation;
import com.reiko.cars.offroad.Drivetrain;
import com.reiko.cars.registry.ModRecipes;
import com.reiko.cars.wild.Skimming;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Custom off-road toys, quads, go-karts, dune buggies and snowmobiles: which parts go on which, how they stand, what their parts make of
 * them, and what a snowmobile makes of snow, bare ground and water. (What every custom car does, they do too: see {@link CustomCarGameTests}.)
 */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class OffRoadToyGameTests {
    private static final String EMPTY = "empty";

    private OffRoadToyGameTests() {
    }

    private static List<CarType> frames() {
        return Arrays.stream(CarType.values()).filter(CarType::isToy).toList();
    }

    private static Build with(Build build, String... parts) {
        for (String part : parts) {
            CustomPart added = CustomParts.get(part);
            for (PartSlot slot : PartSlot.of(added.kind())) {
                if (added.kind() != PartKind.SUSPENSION || added.isFork() == (slot == PartSlot.FRONT_SUSPENSION)) {
                    build = build.with(slot, Fitted.tight(added));
                }
            }
        }
        return build;
    }

    private static boolean goesOn(CarType type, Build build, PartSlot slot, String part) {
        return Assembly.refusal(FrameKind.of(type), build, slot, CustomParts.get(part)) == null;
    }

    private static boolean takes(CarType type, CustomPart part) {
        return FrameKind.of(type).slots.stream().anyMatch(slot -> FrameKind.of(type).takes(slot, part));
    }

    private static BuildStats stats(CarType type, Build build) {
        return new BuildStats(FrameKind.of(type), build);
    }

    private static BuildStats stats(CarType type) {
        return stats(type, Examples.of(type));
    }

    /** Nine frames of four sorts; what's for one sort stays off the others, what's a motorcycle's goes on both or not at all, and a car's on none (but for a steering wheel of somebody's own). */
    @GameTest(template = EMPTY)
    public static void toyPartsStayOnToys(GameTestHelper helper) {
        check(helper, frames().size() == 9, "nine frames: " + frames());
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            check(helper, frame.toy != null && !frame.isMotorcycle() && !type.isBike() && type.isLittle() && type.isSled() == (frame.toy == FrameKind.Toy.SLED), type.id() + " knows what it is");
            for (CustomPart part : CustomParts.ALL) {
                boolean made = part.isToy() && (part.stat("fits") == 0.0F || ((int) part.stat("fits") & 1 << frame.toy.ordinal()) != 0);
                boolean steers = part.id().equals(com.reiko.cars.grips.GripDesign.WHEEL) && !frame.toy.isAstride(); // (a steering wheel of somebody's own)
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (!made && !steers && !slot.isInside()) {
                        Component why = Assembly.refusal(frame, Build.EMPTY, slot, part);
                        check(helper, !frame.takes(slot, part) && why != null && !why.getString().contains("reikocars"), part.id() + " stays off the " + type.id() + ": " + why);
                    }
                }
            }
            for (PartSlot slot : frame.slots) {
                check(helper, CustomParts.ALL.stream().anyMatch(part -> frame.takes(slot, part)), "something goes in the " + type.id() + "'s " + slot.id());
                String name = frame.slotName(slot).getString();
                check(helper, !name.contains("reikocars"), type.id() + "'s " + slot.id() + " has a name: " + name);
            }
        }
        check(helper, goesOn(CarType.QUAD_FRAME, Build.EMPTY, PartSlot.ENGINE, "engine_thumper") && goesOn(CarType.CAFE_FRAME, Build.EMPTY, PartSlot.ENGINE, "engine_thumper"),
                "a motorcycle's engine does for a quad");
        check(helper, !goesOn(CarType.KART_FRAME, Build.EMPTY, PartSlot.ENGINE, "engine_sand_v8") && !goesOn(CarType.KART_FRAME, Build.EMPTY, PartSlot.ENGINE, "engine_inline_four"),
                "a kart hasn't room for much of one");
        helper.succeed();
    }

    /** Every part goes on something, can be read about, shown and made, on the toys' side of the Parts Bench. */
    @GameTest(template = EMPTY)
    public static void toyPartsAreMade(GameTestHelper helper) {
        List<PartRecipe> recipes = helper.getLevel().getRecipeManager().getAllRecipesFor(ModRecipes.PART_FABRICATION.get()).stream().map(holder -> holder.value()).toList();
        for (CustomPart part : CustomParts.ALL) {
            if (!part.isToy()) {
                continue;
            }
            check(helper, frames().stream().anyMatch(type -> takes(type, part)), part.id() + " goes on something");
            String said = String.join(" ", PartText.stats(part, Grade.STOCK).stream().map(Component::getString).toList());
            check(helper, !said.replace("key.reikocars", "").contains("reikocars"), part.id() + " can be read about: " + said);
            Showing on = Showing.of(part);
            check(helper, on.layout().pieces(on.slot(), part).stream().anyMatch(piece -> piece.mesh.faces > 0), part.id() + " can be shown on something");
            List<PartRecipe> makes = recipes.stream().filter(recipe -> CustomPartItem.of(recipe.result(Grade.STOCK)) == part).toList();
            check(helper, !makes.isEmpty() && makes.stream().allMatch(recipe -> recipe.page(PartRecipe.Side.TOYS) != null), part.id() + " is on the toys' side of the bench");
            if (part.isToyOnly()) {
                check(helper, !takes(CarType.CAFE_FRAME, part) && makes.stream().allMatch(recipe -> recipe.page(PartRecipe.Side.MOTORCYCLES) == null), part.id() + " is nothing to do with motorcycles");
            }
            check(helper, !part.kind().graded || Operation.makes(part) && Operation.of(part).size() >= 2, part.id() + " can be machined");
        }
        helper.succeed();
    }

    /** Whatever wheels and arms are on it, it stands on the ground; a snowmobile, on two skis and a track. */
    @GameTest(template = EMPTY)
    public static void toysStandOnTheGround(GameTestHelper helper) {
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            Build whole = Examples.of(type);
            Layout bare = Layout.of(frame, Build.EMPTY);
            check(helper, bare.needsStand(0) && bare.needsStand(1), type.id() + " starts out on stands");
            for (int corner = 0; corner < 4; corner++) {
                check(helper, !Layout.of(frame, whole).needsStand(corner), type.id() + " doesn't need one at " + corner + " once it's done");
            }
            for (CustomPart part : CustomParts.ALL) {
                for (PartSlot slot : List.of(PartSlot.TIRE_FL, PartSlot.TIRE_RR, PartSlot.TRACK_LEFT, PartSlot.FRONT_SUSPENSION, PartSlot.REAR_SUSPENSION)) {
                    if (!frame.takes(slot, part)) {
                        continue;
                    }
                    Layout layout = Layout.of(frame, whole.with(slot, Fitted.tight(part)));
                    float[] at = new float[3];
                    for (Layout.Piece piece : layout.pieces) {
                        if (piece.slot == null || piece.slot.kind != PartKind.TIRE) {
                            continue;
                        }
                        float low = Float.MAX_VALUE;
                        for (int i = 0; i < piece.mesh.faces * 4; i++) {
                            layout.corner(piece, i / 4, i % 4, at);
                            low = Math.min(low, at[1]);
                        }
                        check(helper, Math.abs(low) < 0.7F, part.id() + " on the " + type.id() + " has its " + piece.slot.id() + " " + low + " off the ground");
                    }
                }
            }
        }
        Build sled = Examples.of(CarType.SLED_FRAME);
        check(helper, stats(CarType.SLED_FRAME).canRun() && !stats(CarType.SLED_FRAME, sled.without(PartSlot.TRACK_LEFT)).canRun(), "no track, no go");
        check(helper, !goesOn(CarType.SLED_FRAME, sled.without(PartSlot.TRACK_LEFT).without(PartSlot.ROLLERS_LEFT), PartSlot.TRACK_LEFT, "snowtrack_trail"),
                "and it has nothing to go round without a skid frame");
        helper.succeed();
    }

    /** What the parts are for shows in the numbers. */
    @GameTest(template = EMPTY)
    public static void toyPartsDoWhatTheySay(GameTestHelper helper) {
        for (CarType type : frames()) {
            BuildStats stats = stats(type);
            check(helper, stats.canRun() && stats.problems.isEmpty() && stats.mass > 60.0 && stats.mass < 900.0, type.id() + " runs: " + stats.mass + " " + stats.problems);
        }
        CarType type = CarType.QUAD_FRAME;
        Build race = Examples.of(type);
        BuildStats quad = stats(type);
        BuildStats kart = stats(CarType.KART_FRAME);
        check(helper, !quad.drives(0) && quad.drives(2) && stats(type, with(race, "final_4x4")).drives(0), "driven by all four with shafts to them");
        Drivetrain work = Drivetrain.of(Examples.of(CarType.UTILITY_QUAD_FRAME), stats(CarType.UTILITY_QUAD_FRAME), false);
        check(helper, work.front().isDriven() && work.low() > 1.0, "a farm quad has a low range: " + work);
        check(helper, quad.grip > stats(type, with(race, "tire_quad_worn")).grip, "worn tires slip");
        check(helper, kart.grip > quad.grip && kart.turnRate > stats(CarType.SANDRAIL_FRAME).turnRate, "nothing goes round a corner like a kart");
        check(helper, stats(CarType.SANDRAIL_FRAME).horsepower > 300.0 && stats(CarType.YARD_KART_FRAME).horsepower < 25.0, "from a lawnmower to a V8");
        check(helper, quad.rough > 0.5 && kart.rough < 0.3, "a quad's for dirt, and a kart isn't: " + quad.rough + " " + kart.rough);
        check(helper, stats(CarType.UTILITY_QUAD_FRAME).storageRows > 0, "racks carry things");
        // An electric one, as with a motorcycle.
        Build electric = with(race, "engine_hub_motor", "pack_quad", "gearbox_single");
        for (PartSlot slot : List.of(PartSlot.INTAKE, PartSlot.IGNITION, PartSlot.EXHAUST, PartSlot.ALTERNATOR, PartSlot.BATTERY, PartSlot.FUEL_PUMP)) {
            electric = electric.without(slot);
        }
        check(helper, stats(type, electric).canRun(), "an electric quad: " + stats(type, electric).problems);
        helper.succeed();
    }

    /** Any mix of parts that goes together is something, and can be seen. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void anyMixOfPartsIsAToy(GameTestHelper helper) {
        RandomSource random = RandomSource.create(11L);
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            for (int i = 0; i < 20; i++) {
                Build build = Build.EMPTY;
                for (PartSlot slot : frame.slots) {
                    List<CustomPart> some = CustomParts.ALL.stream().filter(part -> frame.takes(slot, part)).toList();
                    CustomPart part = some.get(random.nextInt(some.size()));
                    if (Assembly.refusal(frame, build, slot, part) == null) {
                        build = build.with(slot, Fitted.tight(part));
                    }
                }
                BuildStats stats = stats(type, build);
                check(helper, stats.mass > 40.0 && stats.mass < 1300.0 && stats.topSpeed >= 0.0 && stats.topSpeed <= BuildStats.FASTEST, type.id() + " " + build + ": " + stats.mass);
                check(helper, Layout.of(frame, build).pieces.stream().allMatch(piece -> piece.mesh.faces > 0), type.id() + " can all be seen: " + build);
            }
        }
        helper.succeed();
    }

    /** Room for as many as there are seats. */
    @GameTest(template = EMPTY)
    public static void toysCarryRiders(GameTestHelper helper) {
        for (CarType type : frames()) {
            CustomCar car = CustomCarGameTests.car(helper, type);
            car.setBuild(Examples.of(type));
            check(helper, car.hasPart(CarCondition.Part.GLASS) == car.build().has(PartSlot.WINDSHIELD) && !car.hasWipers(), type.id() + " has a screen, if anything, and nothing to wipe it");
            check(helper, car.canTow(com.reiko.cars.trailer.TrailerType.SMALL_TRAILER_FRAME) == (type == CarType.UTILITY_QUAD_FRAME), type.id() + (car.hasTowBall() ? " can tow" : " can't tow"));
            switch (type) {
                case BEACH_BUGGY_FRAME -> check(helper, car.seatCount() == 4, "four in a beach buggy: " + car.seatCount());
                case UTILITY_QUAD_FRAME -> {
                    check(helper, car.seatCount() == 2 && car.seatOffset(0).y > 0.4 && car.seatOffset(1).z < car.seatOffset(0).z, "two on a farm quad, one behind the other");
                    car.setBuild(with(car.build(), "saddle_quad_race"));
                    check(helper, car.seatCount() == 1, "one on a race seat");
                }
                case KART_FRAME -> check(helper, car.seatCount() == 1 && car.seatOffset(0).y < 0.3, "one in a kart, and low: " + car.seatOffset(0));
                default -> check(helper, car.seatCount() >= 1, type.id() + " has a seat");
            }
            car.discard();
        }
        helper.succeed();
    }

    /** Quick on snow, and slow on bare stone. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void snowmobilesWantSnow(GameTestHelper helper) {
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                helper.setBlock(new BlockPos(x, 0, z), x < 5 ? Blocks.SNOW_BLOCK : Blocks.STONE);
            }
        }
        ServerPlayer one = join(helper);
        ServerPlayer two = join(helper);
        Runnable done = () -> {
            leave(helper, one);
            leave(helper, two);
        };
        CustomCar white = WildGameTests.driven(helper, one, CarType.SLED_FRAME, Examples.of(CarType.SLED_FRAME), 2.5, 1.0, 3.0);
        CustomCar bare = WildGameTests.driven(helper, two, CarType.SLED_FRAME, Examples.of(CarType.SLED_FRAME), 7.5, 1.0, 3.0);
        double[] best = new double[2];
        double[] was = {white.getZ(), bare.getZ()};
        for (int i = 2; i < 110; i++) {
            helper.runAtTickTime(i, () -> {
                boolean room = helper.relativeVec(white.position()).z < 28.0;
                white.setInput(room, false, false, false, !room);
                bare.setInput(helper.relativeVec(bare.position()).z < 28.0, false, false, false, false);
                best[0] = Math.max(best[0], white.getZ() - was[0]);
                best[1] = Math.max(best[1], bare.getZ() - was[1]);
                was[0] = white.getZ();
                was[1] = bare.getZ();
            });
        }
        helper.runAtTickTime(110, () -> {
            run(helper, done, () -> {
                check(helper, best[0] > 0.4 && best[0] > best[1] * 1.5 && best[1] > 0.05, "on snow " + best[0] + ", on stone " + best[1]);
                check(helper, !white.canSlide(), "and it doesn't drift like a car");
            });
            done.run();
            helper.succeed();
        });
    }

    /** Fast enough, a snowmobile goes right over a pond; and nothing else does, nor one that's let off the gas. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void snowmobilesSkim(GameTestHelper helper) {
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                for (int y = 0; y <= 2; y++) {
                    helper.setBlock(new BlockPos(x, y, z), z < 16 || z > 28 || x == 0 || x == 9 ? Blocks.SNOW_BLOCK : Blocks.WATER);
                }
            }
        }
        ServerPlayer driver = join(helper);
        CustomCar sled = WildGameTests.driven(helper, driver, CarType.MOUNTAIN_SLED_FRAME, Examples.of(CarType.MOUNTAIN_SLED_FRAME), 5.0, 3.0, 2.0);
        double bank = helper.absoluteVec(new Vec3(0.0, 3.0, 0.0)).y;
        double[] seen = {bank, 0.0, 0.0};
        for (int i = 2; i < 200; i++) {
            helper.runAtTickTime(i, () -> {
                boolean there = helper.relativeVec(sled.position()).z > 30.0;
                sled.setInput(!there, false, false, false, there);
                seen[0] = Math.min(seen[0], sled.getY());
                seen[1] += sled.skimming().isSkimming() ? 1 : 0;
                seen[2] = Math.max(seen[2], sled.displaySpeed());
            });
        }
        helper.succeedWhen(() -> {
            double z = helper.relativeVec(sled.position()).z;
            helper.assertTrue(z > 29.5, "still at " + z + ", " + (sled.getY() - bank) + " down, " + seen[1] + " ticks over it, " + seen[2] + " at most, wants " + Skimming.STARTS);
            run(helper, () -> leave(helper, driver), () -> {
                check(helper, seen[0] > bank - 0.3 && seen[1] > 8.0, "over it, not through it: " + (seen[0] - bank) + " for " + seen[1]);
                sled.moveTo(sled.getX(), bank - 0.1, helper.absoluteVec(new Vec3(0.0, 0.0, 22.0)).z);
                check(helper, !Double.isNaN(sled.skimming().hold(2.0, true)) && Double.isNaN(sled.skimming().hold(2.0, false)) && Double.isNaN(sled.skimming().hold(0.1, true)), "only on the gas, and only fast");
                CustomCar quad = CustomCarGameTests.car(helper, CarType.QUAD_FRAME);
                quad.moveTo(sled.position());
                check(helper, Double.isNaN(quad.skimming().hold(2.0, true)), "and a quad never does");
                quad.discard();
            });
            leave(helper, driver);
        });
    }
}
