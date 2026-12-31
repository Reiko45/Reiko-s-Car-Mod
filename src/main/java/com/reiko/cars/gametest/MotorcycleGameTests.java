package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.machining.Operation;
import com.reiko.cars.registry.ModItems;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Custom motorcycles: which parts go on one, in what order; what holds it up; long forks; what its parts make of it; and who and
 * what it carries. (What every custom car does, they do too: see {@link CustomCarGameTests}, which tries all of that on their frames.)
 */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class MotorcycleGameTests {
    private static final String EMPTY = "empty";

    private MotorcycleGameTests() {
    }

    private static List<CarType> frames() {
        return Arrays.stream(CarType.values()).filter(type -> type.isCustom() && type.isBike()).toList();
    }

    private static Build with(Build build, PartSlot slot, String part) {
        return build.with(slot, Fitted.tight(CustomParts.get(part)));
    }

    private static boolean goesOn(CarType type, Build build, PartSlot slot, String part) {
        return Assembly.refusal(FrameKind.of(type), build, slot, CustomParts.get(part)) == null;
    }

    private static BuildStats stats(CarType type, Build build) {
        return new BuildStats(FrameKind.of(type), build);
    }

    /** What's for motorcycles goes on their frames and no others, and what's for cars doesn't go on them; and a hardtail has no swingarm. */
    @GameTest(template = EMPTY)
    public static void bikePartsStayOnBikes(GameTestHelper helper) {
        check(helper, frames().size() == 8, "eight frames");
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            check(helper, frame.bike == type.isLittle() && frame.isMotorcycle() == type.isBike(), type.id() + " knows what it is");
            for (CustomPart part : CustomParts.ALL) {
                // (But for a steering wheel of somebody's own, in what's steered with one.)
                boolean steers = part.id().equals(com.reiko.cars.grips.GripDesign.WHEEL) && frame.toy != null && !frame.toy.isAstride();
                check(helper, !steers || frame.takes(PartSlot.STEERING_WHEEL, part), "a " + type.id() + " takes a steering wheel of somebody's own");
                // (And for what's in a car's battery, where there's a backbone to hang it on: but not before there's a case for it. Somewhere to plug in goes straight on.)
                boolean powers = frame.isMotorcycle() && com.reiko.cars.custom.BikePack.isShared(part);
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (part.isBike() != frame.bike && !slot.isInside() && !steers) {
                        check(helper, (powers || !frame.takes(slot, part)) && (powers && slot == PartSlot.CHARGE_PORT) == (Assembly.refusal(frame, Build.EMPTY, slot, part) == null), part.id() + " stays off the " + type.id());
                    }
                }
            }
        }
        for (CarType hard : List.of(CarType.CHOPPER_FRAME, CarType.BOBBER_FRAME, CarType.MINI_BIKE_FRAME)) {
            check(helper, !FrameKind.of(hard).has(PartSlot.REAR_SUSPENSION) && !goesOn(hard, Build.EMPTY, PartSlot.REAR_SUSPENSION, "swingarm_mono"), hard.id() + " is rigid");
            check(helper, goesOn(hard, Build.EMPTY, PartSlot.RIM_RL, "rim_bike_mag"), "so its back wheel goes straight on");
        }
        Build clamped = with(Build.EMPTY, PartSlot.STEERING, "clamps_steel");
        check(helper, goesOn(CarType.CAFE_FRAME, clamped, PartSlot.FRONT_SUSPENSION, "fork_girder") && !goesOn(CarType.CAFE_FRAME, clamped, PartSlot.FRONT_SUSPENSION, "swingarm_mono")
                && !goesOn(CarType.CAFE_FRAME, clamped, PartSlot.REAR_SUSPENSION, "fork_girder"), "a fork in front, a swingarm behind");
        check(helper, !goesOn(CarType.MINI_BIKE_FRAME, Build.EMPTY, PartSlot.ENGINE, "engine_vtwin") && goesOn(CarType.MINI_BIKE_FRAME, Build.EMPTY, PartSlot.ENGINE, "engine_mower"),
                "a mini bike takes a lawnmower's engine and not much else");
        helper.succeed();
    }

    /** From the clamps down to the front wheel, from the engine back to the other one, and nothing under a full fairing comes off before that. */
    @GameTest(template = EMPTY)
    public static void bikesGoTogetherInOrder(GameTestHelper helper) {
        CarType type = CarType.SUPERBIKE_FRAME;
        Build build = Build.EMPTY;
        List<String> steps = List.of("rim_fl rim_bike_mag", "front_suspension fork_telescopic", "steering clamps_steel");
        for (int i = 0; i < steps.size() - 1; i++) {
            String[] step = steps.get(i).split(" ");
            check(helper, !goesOn(type, build, PartSlot.valueOf(step[0].toUpperCase(Locale.ROOT)), step[1]), step[1] + " has nothing to go on yet");
        }
        for (int i = steps.size() - 1; i >= 0; i--) {
            String[] step = steps.get(i).split(" ");
            PartSlot slot = PartSlot.valueOf(step[0].toUpperCase(Locale.ROOT));
            check(helper, goesOn(type, build, slot, step[1]), step[1] + " goes on now");
            build = with(build, slot, step[1]);
        }
        check(helper, Assembly.stuck(FrameKind.of(type), build, PartSlot.FRONT_SUSPENSION) != null, "the wheel comes off before the fork does");
        check(helper, !goesOn(type, build, PartSlot.DRIVETRAIN, "chain_steel") && !goesOn(type, build, PartSlot.MIRRORS, "mirror_bike_round")
                && !goesOn(type, build, PartSlot.TAILLIGHTS, "brakelight_led"), "a chain needs a gearbox, mirrors need handlebars, and a taillight a tail");
        Build whole = Examples.of(type);
        check(helper, whole.has(PartSlot.FRONT_END, "fairing_race"), "the example's in a full fairing");
        for (PartSlot slot : List.of(PartSlot.INTAKE, PartSlot.RADIATOR, PartSlot.EXHAUST, PartSlot.IGNITION)) {
            check(helper, Assembly.stuck(FrameKind.of(type), whole, slot) != null && Assembly.stuck(FrameKind.of(type), whole.without(PartSlot.FRONT_END), slot) == null,
                    slot.id() + " is behind it");
        }
        // Nothing's called what it would be on a car.
        for (PartSlot slot : FrameKind.of(type).slots) {
            String name = FrameKind.of(type).slotName(slot).getString();
            check(helper, !name.contains("reikocars") && !name.contains("Left") && !name.contains("Right"), slot.id() + " is a motorcycle's: " + name);
        }
        helper.succeed();
    }

    /** Something always holds it up: stands while it's in bits, its own once it's done, or else the ground. */
    @GameTest(template = EMPTY)
    public static void bikesStandOrFall(GameTestHelper helper) {
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            Build whole = with(Examples.of(type), PartSlot.KICKSTAND, "kickstand_side");
            Layout bare = Layout.of(frame, Build.EMPTY);
            check(helper, bare.needsStand(0) && bare.needsStand(2) && !bare.needsStand(1) && !bare.needsStand(3) && bare.leans() == 0.0F, type.id() + " starts out on two stands");
            Layout done = Layout.of(frame, whole);
            check(helper, !done.needsStand(0) && !done.needsStand(2) && done.leans() == Layout.ON_KICKSTAND, type.id() + " leans on its kickstand");
            check(helper, Layout.of(frame, with(whole, PartSlot.KICKSTAND, "kickstand_center")).leans() == 0.0F, "and stands up straight on a center stand");
            Layout without = Layout.of(frame, whole.without(PartSlot.KICKSTAND));
            check(helper, without.leans() > 40.0F && without.leans() < 80.1F, type.id() + " lies down without one: " + without.leans());
            check(helper, stats(type, whole.without(PartSlot.KICKSTAND)).canRun(), "which stops nobody");
        }
        helper.succeed();
    }

    /** Whatever fork's in it, both wheels are on the ground; a longer one puts the front one further off, and the nose up. */
    @GameTest(template = EMPTY)
    public static void forksKeepTheWheelsDown(GameTestHelper helper) {
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            Build whole = with(Examples.of(type), PartSlot.FRONT_SUSPENSION, "fork_telescopic");
            Layout usual = Layout.of(frame, whole);
            for (CustomPart part : CustomParts.ALL) {
                if (!part.isFork() || part.isToyOnly()) {
                    continue;
                }
                Layout layout = Layout.of(frame, whole.with(PartSlot.FRONT_SUSPENSION, Fitted.tight(part)));
                float low = Float.MAX_VALUE;
                for (Layout.Piece piece : layout.pieces) {
                    if (piece.slot == PartSlot.TIRE_FL) {
                        low = layout.hub(0)[1] - Math.max(piece.mesh.max[1], -piece.mesh.min[1]);
                    }
                }
                check(helper, Math.abs(low) < 0.6F, part.id() + " on the " + type.id() + " has its wheel " + low + " off the ground");
                if (part.stat("long") > 0.0F) {
                    check(helper, layout.hub(0)[2] < usual.hub(0)[2] - 1.0F && layout.rise(frame.frontAxle) > usual.rise(frame.frontAxle) + 1.0F, part.id() + " pushes it out ahead");
                    check(helper, stats(type, whole.with(PartSlot.FRONT_SUSPENSION, Fitted.tight(part))).turnRate < stats(type, whole).turnRate, "and it turns like a barge");
                }
            }
        }
        helper.succeed();
    }

    /** What the parts are for shows in the numbers. */
    @GameTest(template = EMPTY)
    public static void bikePartsDoWhatTheySay(GameTestHelper helper) {
        CarType type = CarType.CAFE_FRAME;
        Build cafe = Examples.of(type);
        BuildStats usual = stats(type, cafe);
        BuildStats quick = stats(type, with(cafe, PartSlot.DIFFERENTIAL, "sprocket_short"));
        BuildStats tall = stats(type, with(cafe, PartSlot.DIFFERENTIAL, "sprocket_tall"));
        check(helper, quick.acceleration > usual.acceleration && usual.acceleration > tall.acceleration, "a big sprocket's quicker away: " + quick.acceleration);
        check(helper, quick.gearSpeed < usual.gearSpeed && usual.gearSpeed < tall.gearSpeed, "and a small one runs on longer");
        check(helper, !usual.drives(0) && usual.drives(2) && !usual.towBall, "the back wheel does the work, and tows nothing");
        check(helper, stats(type, with(cafe, PartSlot.FRONT_END, "fairing_race")).powerSpeed > usual.powerSpeed, "a fairing slips through the air");
        Build dirt = Examples.of(CarType.MOTOCROSS_FRAME);
        check(helper, stats(CarType.MOTOCROSS_FRAME, dirt).rough >= 0.5 && usual.rough < 0.3, "a dirt bike's for dirt, and a café racer isn't: "
                + stats(CarType.MOTOCROSS_FRAME, dirt).rough + " " + usual.rough);
        // From a tired lawnmower on two wheels to the quickest thing on the road.
        BuildStats worst = stats(CarType.MINI_BIKE_FRAME, graded(Examples.of(CarType.MINI_BIKE_FRAME), Grade.JUNK));
        BuildStats best = stats(CarType.SUPERBIKE_FRAME, graded(Examples.of(CarType.SUPERBIKE_FRAME), Grade.RACE));
        check(helper, worst.letter().equals("F") && worst.canRun() && best.letter().equals("S") && best.canRun(), "worst " + worst.score + ", best " + best.score);
        check(helper, best.topSpeed <= BuildStats.FASTEST, "no faster than the fastest");
        // An electric one: a pack for a tank, a motor for an engine, and nothing that goes with gas.
        Build electric = with(with(with(cafe, PartSlot.ENGINE, "engine_hub_motor"), PartSlot.FUEL_TANK, "pack_bike"), PartSlot.TRANSMISSION, "gearbox_single");
        for (PartSlot slot : List.of(PartSlot.INTAKE, PartSlot.IGNITION, PartSlot.EXHAUST, PartSlot.ALTERNATOR, PartSlot.BATTERY, PartSlot.FUEL_PUMP)) {
            electric = electric.without(slot);
        }
        BuildStats silent = stats(type, electric);
        check(helper, silent.canRun() && silent.problems.isEmpty(), "an electric café racer: " + silent.problems);
        check(helper, !stats(type, with(electric, PartSlot.TRANSMISSION, "gearbox_5")).canRun(), "with one speed, not five");
        helper.succeed();
    }

    private static Build graded(Build build, Grade grade) {
        for (PartSlot slot : build.slots()) {
            Fitted fitted = build.get(slot);
            if (fitted.part().kind().graded) {
                build = build.with(slot, new Fitted(fitted.part(), grade, fitted.bolts(), fitted.color()));
            }
        }
        return build;
    }

    /** Room for two where there's a seat for two, and somewhere to put things where there are bags. */
    @GameTest(template = EMPTY)
    public static void bikesCarryRidersAndBags(GameTestHelper helper) {
        CustomCar bike = CustomCarGameTests.car(helper, CarType.TOURER_FRAME);
        Build whole = Examples.of(CarType.TOURER_FRAME);
        bike.setBuild(whole);
        check(helper, bike.seatCount() == 2 && bike.stats().storageRows > 0, "a tourer's for two and their luggage");
        check(helper, bike.seatOffset(1).z < bike.seatOffset(0).z && bike.seatOffset(1).y > 0.4, "one behind the other");
        bike.setBuild(with(whole, PartSlot.SEATS, "saddle_solo"));
        check(helper, bike.seatCount() == 1, "a solo saddle's for one");
        bike.setBuild(whole.without(PartSlot.SEATS));
        check(helper, bike.seatCount() == 0, "and no saddle's for nobody");
        for (String bags : List.of("bags_leather", "bags_hard", "bags_panniers", "bags_top_box", "bags_bedroll")) {
            check(helper, stats(CarType.TOURER_FRAME, with(whole, PartSlot.ROOF_EXTRA, bags)).storageRows > stats(CarType.TOURER_FRAME, whole.without(PartSlot.ROOF_EXTRA)).storageRows,
                    bags + " hold something");
        }
        bike.discard();
        helper.succeed();
    }

    /** Pointed at where it is, however far over it's leaning: what's fitted by hand goes on the side it's looked at from. */
    @GameTest(template = EMPTY)
    public static void leaningBikesAreWorkedOn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar bike = CustomCarGameTests.car(helper, CarType.CHOPPER_FRAME);
            bike.setOwner(player);
            bike.setBuild(Examples.of(CarType.CHOPPER_FRAME));
            for (PartSlot slot : List.of(PartSlot.STEERING_WHEEL, PartSlot.FUEL_TANK, PartSlot.RIM_FL)) {
                Vec3 at = PartPicker.Spot.of(bike).toWorld(bike.layout().middle(slot, bike.build().part(slot)));
                Vec3 away = at.subtract(bike.position());
                double tall = bike.layout().middle(slot, bike.build().part(slot))[1] / 16.0;
                check(helper, away.y < tall + 0.01 && away.y > tall * 0.9, slot.id() + " is a little lower than it would be upright: " + away.y + " " + tall);
            }
            Assembly.loosen(player, bike, PartSlot.MIRRORS);
            for (int i = 0; i < 4 && bike.build().has(PartSlot.MIRRORS); i++) {
                Assembly.loosen(player, bike, PartSlot.MIRRORS);
            }
            check(helper, !bike.build().has(PartSlot.MIRRORS), "its mirrors come off");
            ItemStack mirrors = new ItemStack(ModItems.customPart(CustomParts.get("mirror_bike_bar_end")));
            player.setItemInHand(InteractionHand.MAIN_HAND, mirrors);
            check(helper, Assembly.fit(player, bike, mirrors, PartSlot.MIRRORS), "and others go on");
            ItemStack door = new ItemStack(ModItems.customPart(CustomParts.get("door_plain")));
            player.setItemInHand(InteractionHand.MAIN_HAND, door);
            check(helper, !Assembly.fit(player, bike, door, PartSlot.DOOR_FL) && door.getCount() == 1, "but not a door");
            bike.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A motorcycle's gearbox can be shifted by hand like a car's, and its fork and swingarm don't go up and down on a pump. */
    @GameTest(template = EMPTY)
    public static void bikesShiftByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            for (CarType type : frames()) {
                BuildStats stats = stats(type, Examples.of(type));
                check(helper, stats.gears >= 4 && stats.gears <= 6 && stats.sequential && !stats.front.moves() && !stats.back.moves(), type.id() + " has gears to shift: " + stats.gears);
            }
            CustomCar bike = CustomCarGameTests.car(helper, CarType.SUPERBIKE_FRAME);
            Build build = Examples.of(CarType.SUPERBIKE_FRAME);
            bike.setBuild(build.with(PartSlot.TRANSMISSION, Fitted.tight(CustomParts.get("gearbox_race"))));
            bike.setOwner(player);
            bike.setFuel(1.0E9);
            bike.setCharge(1.0F);
            CarGameTests.giveKey(player, bike);
            player.startRiding(bike, true);
            check(helper, bike.stats().gears == 6 && bike.stats().sequential && !bike.shiftsByHand(), "six, one after another, shifting themselves");
            Gearbox box = new Gearbox();
            box.fit(6, true, 0.0);
            box.use(Gearbox.Mode.STICK, 0.0, bike.topGear());
            box.shift(true, 0.0, bike.topGear(), 0.5);
            bike.shifted(player, box.pack(), Gearbox.Event.SHIFTED.ordinal(), 0.0F);
            check(helper, bike.shiftsByHand() && bike.gearbox().gear() == 1, "in first: " + bike.gearbox().gear());
            bike.setBuild(build.with(PartSlot.TRANSMISSION, Fitted.tight(CustomParts.get("gearbox_single"))));
            check(helper, bike.stats().gears == 0, "an electric one has nothing to shift");
            bike.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Every frame has a shape, every graded part can be made by hand, and random mixes of parts are motorcycles too. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void anyMixOfPartsIsABike(GameTestHelper helper) {
        RandomSource random = RandomSource.create(7L);
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            check(helper, Layout.of(frame, Build.EMPTY).pieces.stream().anyMatch(piece -> piece.slot == null && piece.mesh.faces > 0), type.id() + " has a frame to see");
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
                check(helper, stats.mass > 60.0 && stats.mass < 700.0 && stats.topSpeed >= 0.0 && stats.topSpeed <= BuildStats.FASTEST, type.id() + " " + build + ": " + stats.mass);
                Layout layout = Layout.of(frame, build);
                check(helper, layout.pieces.stream().allMatch(piece -> piece.mesh.faces > 0), type.id() + " can all be seen: " + build);
            }
        }
        for (CustomPart part : CustomParts.ALL) {
            if (part.isBike() && part.kind().graded) {
                check(helper, Operation.makes(part) && Operation.of(part).size() >= 2 && Operation.of(part).stream().noneMatch(step -> step.displayName().getString().contains("reikocars")),
                        part.id() + " can be machined: " + Operation.of(part));
            }
        }
        helper.succeed();
    }
}
