package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CustomCarGameTests.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.axles.Axles;
import com.reiko.cars.axles.SteerMode;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.AxleRoom;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.registry.ModItems;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Axles past the second, where there's room for them and what they're good for; and steering with all of a car's wheels. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class AxleGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    private static final CarType TRUCK = CarType.MULTI_AXLE_FRAME;
    private static final List<PartSlot> EXTRA = java.util.Arrays.stream(PartSlot.values()).filter(PartSlot::isExtra).toList();

    private AxleGameTests() {
    }

    /** {@code build} on four wheels, and nothing where more axles go. */
    private static Build plain(Build build) {
        for (PartSlot slot : EXTRA) {
            build = build.without(slot);
        }
        return build.without(PartSlot.EXTRA_AXLE_1).without(PartSlot.EXTRA_AXLE_2);
    }

    /** {@code build} with axle {@code id} on it, {@code n}th past its second, with the wheels and brakes it has at the back. */
    private static Build with(Build build, int n, String id, int setting) {
        build = build.with(PartSlot.EXTRA_AXLES.get(n), Fitted.tight(CustomParts.get(id)).withSetting(setting));
        for (int side = 0; side < 2; side++) {
            int to = 4 + 2 * n + side;
            build = build.with(PartSlot.ALL_RIMS.get(to), build.get(PartSlot.ALL_RIMS.get(2 + side))).with(PartSlot.ALL_TIRES.get(to), build.get(PartSlot.ALL_TIRES.get(2 + side)));
            Fitted brake = build.get(PartSlot.ALL_BRAKES.get(2 + side));
            build = brake == null ? build : build.with(PartSlot.ALL_BRAKES.get(to), brake);
        }
        return build;
    }

    /** Only what has to be on a frame before more axles do. */
    private static Build sprung(CarType type) {
        Build out = Build.EMPTY;
        for (PartSlot slot : PartSlot.EXTRA_AXLE_1.needs()) {
            Fitted on = Examples.of(type).get(slot);
            out = on == null ? out : out.with(slot, on);
        }
        return out;
    }

    private static Build steered(Build build, String id) {
        return build.with(PartSlot.STEERING, Fitted.tight(CustomParts.get(id)));
    }

    private static FrameKind frame(CarType type, int stretch) {
        return FrameKind.of(type).shaped(new Metalwork(Metalwork.Form.PLAIN.stretched(stretch), 0L, 0L, ""));
    }

    private static FrameKind frame(Examples.Wild each) {
        return FrameKind.of(each.type()).shaped(each.build().work());
    }

    /** Why something won't go on, by the words it's told in. */
    private static String why(Component said) {
        return said == null ? "" : said.getContents() instanceof TranslatableContents contents ? contents.getKey() : said.getString();
    }

    private static void near(GameTestHelper helper, double is, double wanted, double by, String what) {
        check(helper, Math.abs(is - wanted) <= by, what + ": " + is + ", not " + wanted);
    }

    /** The long truck takes two more axles as it comes, a few others one, and the rest once they're made longer; what has no use for them, never. */
    @GameTest(template = EMPTY)
    public static void axlesGoWhereTheresRoom(GameTestHelper helper) {
        check(helper, AxleRoom.of(FrameKind.of(TRUCK)).most == 2 && AxleRoom.of(FrameKind.of(CarType.SCHOOL_BUS_FRAME)).most == 2, "the long ones have room for two");
        check(helper, AxleRoom.of(FrameKind.of(CarType.VAN_FRAME)).most == 1 && AxleRoom.of(FrameKind.of(CarType.LONG_NOSE_FRAME)).most == 1, "a van and a rig for one");
        CustomPart drive = CustomParts.get("xaxle_drive");
        for (CarType type : CustomCarGameTests.frames()) {
            FrameKind frame = FrameKind.of(type);
            Component no = !AxleRoom.suits(frame) ? null : Assembly.refusal(frame, sprung(type), PartSlot.EXTRA_AXLE_1, drive);
            if (!AxleRoom.suits(frame)) {
                check(helper, !frame.has(PartSlot.EXTRA_AXLE_1) || Assembly.refusal(frame, plain(Examples.of(type)), PartSlot.EXTRA_AXLE_1, drive) != null, type + " never has more axles");
                continue;
            }
            for (int on = 0; on < AxleRoom.MOST; on++) {
                if (AxleRoom.of(frame).most > on || !frame.comesApart()) {
                    continue;
                }
                int more = AxleRoom.wants(frame, on);
                check(helper, more >= 0 && more <= Metalwork.LONGEST, type + " would have to be " + more + " longer for " + (on + 1));
                if (more > 0) {
                    int sections = (more + Metalwork.SECTION - 1) / Metalwork.SECTION * Metalwork.SECTION;
                    check(helper, AxleRoom.of(frame(type, sections)).most > on, type + " with " + sections + " more has room for " + (on + 1));
                    check(helper, on > 0 || AxleRoom.of(frame(type, sections - Metalwork.SECTION)).most == 0, type + " with a section less hasn't");
                }
                check(helper, on > 0 || why(no).startsWith("axles.reikocars."), type + " says so: " + why(no));
            }
            check(helper, AxleRoom.of(frame).most > 0 == (no == null), type + ": " + why(no));
        }
        helper.succeed();
    }

    /** They go where they're held, and stay clear of the wheels there are, of each other and of what's under the frame. */
    @GameTest(template = EMPTY)
    public static void axlesKeepTheirDistance(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(TRUCK);
        Build bare = plain(Examples.of(TRUCK));
        float wheel = 2.0F * frame.rearWheel;
        for (float z = frame.nose; z < frame.tail; z += 3.0F) {
            int first = AxleRoom.at(frame, bare, PartSlot.EXTRA_AXLE_1, z);
            Build one = with(bare, 0, "xaxle_tag", first);
            float at = AxleRoom.places(frame, one)[0];
            check(helper, at - frame.frontAxle > wheel && frame.rearAxle - at > wheel, "held at " + z + " it goes to " + at);
            for (float other = frame.nose; other < frame.tail; other += 5.0F) {
                Fitted axle = Fitted.tight(CustomParts.get("xaxle_tag")).withSetting(AxleRoom.at(frame, one, PartSlot.EXTRA_AXLE_2, other));
                Component no = Assembly.refusal(frame, one, PartSlot.EXTRA_AXLE_2, axle);
                float[] both = AxleRoom.places(frame, one.with(PartSlot.EXTRA_AXLE_2, axle));
                check(helper, Float.isNaN(both[1]) ? why(no).equals("axles.reikocars.between") : Math.abs(both[0] - both[1]) > wheel && (no == null || why(no).endsWith("in_the_way")), "at " + both[0] + " and " + both[1] + ": " + why(no));
            }
        }
        Build two = with(with(bare, 0, "xaxle_tag", 0), 1, "xaxle_steer", 0);
        Layout layout = Layout.of(frame, two);
        float[] places = AxleRoom.places(frame, two);
        for (int n = 0; n < 2; n++) {
            near(helper, layout.extraAxle(n), places[n], 0.01, "the layout has it there");
            near(helper, layout.hub(4 + 2 * n)[2], places[n], 0.01, "and its wheel");
        }
        // Tank tracks, and more wheels, don't go together.
        Build tracked = Examples.wild().stream().filter(each -> each.id().equals("half_track")).findFirst().orElseThrow().build();
        check(helper, Assembly.refusal(frame(CarType.PICKUP_FRAME, 16), tracked, PartSlot.EXTRA_AXLE_1, CustomParts.get("xaxle_drive")) != null, "not beside tracks");
        // And neither does one where there's a pipe down the side already.
        Build axled = sprung(TRUCK).with(PartSlot.EXTRA_AXLE_1, Fitted.tight(CustomParts.get("xaxle_tag")));
        CustomPart pipe = CustomParts.get("exhaust_stacks");
        Fitted engine = Fitted.tight(CustomParts.get("engine_diesel_i6"));
        axled = axled.with(PartSlot.ENGINE, engine);
        int refused = 0;
        for (int setting = -35; setting < -14; setting += 2) {
            Build held = sprung(TRUCK).with(PartSlot.ENGINE, engine).with(PartSlot.EXHAUST, Fitted.tight(pipe));
            Component one = Assembly.refusal(frame, held, PartSlot.EXTRA_AXLE_1, Fitted.tight(CustomParts.get("xaxle_tag")).withSetting(setting));
            Component other = Assembly.refusal(frame, axled.with(PartSlot.EXTRA_AXLE_1, axled.get(PartSlot.EXTRA_AXLE_1).withSetting(setting)), PartSlot.EXHAUST, pipe);
            check(helper, one == null == (other == null), setting + " either way round: " + why(one) + ", " + why(other));
            refused += one == null ? 0 : 1;
        }
        check(helper, refused > 0 && refused < 11, "some of that's where the pipe is: " + refused);
        helper.succeed();
    }

    /** By hand: the axle first, then its wheels and brakes, all done up; and off again the other way round. */
    @GameTest(template = EMPTY)
    public static void axlesGoOnByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable done = () -> leave(helper, player);
        run(helper, done, () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = CustomCarGameTests.car(helper, TRUCK);
            car.setBuild(plain(Examples.of(TRUCK)));
            check(helper, car.stats().canRun() && car.stats().axles.count == 0, "it goes on four wheels");
            Vec3 left = car.position().add(car.left().scale(3.0));
            player.moveTo(left.x, left.y, left.z, 0.0F, 0.0F);
            int[] at = new int[2];
            for (int i = 0; i < 2; i++) {
                Vec3 to = car.position().subtract(car.forward().scale(i == 0 ? 0.6 : 1.15)).add(car.left()).add(0.0, 0.4, 0.0);
                Component no = Assembly.refusal(car.frame(), plain(car.build()), PartSlot.EXTRA_AXLE_1, Assembly.aimed(car, PartSlot.EXTRA_AXLE_1, Fitted.tight(CustomParts.get("xaxle_drive")), player.getEyePosition(), to.subtract(player.getEyePosition()).normalize()));
                check(helper, no == null, "it goes there: " + (no == null ? "" : no.getString()));
                player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, to);
                car.setBuild(plain(car.build()));
                CustomCarGameTests.fit(helper, player, car, PartSlot.EXTRA_AXLE_1, item("xaxle_drive"));
                at[i] = car.build().get(PartSlot.EXTRA_AXLE_1).setting();
            }
            check(helper, at[0] < at[1] && at[1] < 0, "it goes where it's held: " + at[0] + ", " + at[1]);
            check(helper, car.stats().axles.count == 0 && !car.stats().problems.isEmpty(), "it's no good without wheels: " + car.stats().problems);
            check(helper, !Assembly.fit(player, car, item("tire_mud"), PartSlot.ALL_TIRES.get(4)), "no tire with no rim");
            check(helper, !Assembly.fit(player, car, item("rim_steel"), PartSlot.ALL_RIMS.get(6)), "and no rim with no axle");
            for (int wheel = 4; wheel < 6; wheel++) {
                CustomCarGameTests.fit(helper, player, car, PartSlot.ALL_BRAKES.get(wheel), item("brake_drum"));
                CustomCarGameTests.fit(helper, player, car, PartSlot.ALL_RIMS.get(wheel), item("rim_steel"));
                CustomCarGameTests.fit(helper, player, car, PartSlot.ALL_TIRES.get(wheel), item("tire_all_terrain"));
            }
            check(helper, car.stats().axles.count == 1 && car.stats().canRun() && car.stats().problems.isEmpty(), "six wheels: " + car.stats().problems);
            check(helper, AdvancementGameTests.earned(player, "more_is_more") && !AdvancementGameTests.earned(player, "eight_is_enough"), "and that counts");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
            check(helper, !Assembly.loosen(player, car, PartSlot.EXTRA_AXLE_1), "it doesn't come off with its wheels on");
            for (PartSlot slot : List.of(PartSlot.ALL_TIRES.get(4), PartSlot.ALL_RIMS.get(4), PartSlot.ALL_TIRES.get(5), PartSlot.ALL_RIMS.get(5), PartSlot.ALL_BRAKES.get(4), PartSlot.ALL_BRAKES.get(5), PartSlot.EXTRA_AXLE_1)) {
                for (int i = 0; i < 40 && car.build().has(slot); i++) {
                    check(helper, Assembly.loosen(player, car, slot), slot.id() + " comes off");
                }
                check(helper, !car.build().has(slot), slot.id() + " is off");
            }
            check(helper, player.getInventory().contains(new ItemStack(ModItems.customPart(CustomParts.get("xaxle_drive")))), "and it's in hand again");
        });
        done.run();
        helper.succeed();
    }

    /** More axles carry more, drag more, and hold the road better; those that drive climb better; and it's known by how many. */
    @GameTest(template = EMPTY)
    public static void moreWheelsDoMore(GameTestHelper helper) {
        FrameKind frame = frame(CarType.PICKUP_FRAME, 20);
        Build four = Examples.of(CarType.PICKUP_FRAME).withWork(new Metalwork(frame.form, 0L, 0L, ""));
        four = four.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_i4"))).with(PartSlot.FRONT_SUSPENSION, Fitted.tight(CustomParts.get("suspension_stock"))).with(PartSlot.REAR_SUSPENSION, Fitted.tight(CustomParts.get("suspension_stock")));
        BuildStats plain = new BuildStats(frame, four);
        check(helper, plain.carry < 0.9, "one that doesn't carry all there is already: " + plain.carry);
        for (CustomPart part : CustomParts.ALL) {
            if (part.kind() != PartKind.EXTRA_AXLE) {
                continue;
            }
            Build six = with(four, 0, part.id(), 0);
            BuildStats stats = new BuildStats(frame, six);
            BuildStats more = new BuildStats(frame, with(six, 1, part.id(), 0));
            check(helper, stats.axles.count == 1 && more.axles.count == 2 && stats.canRun() && more.problems.isEmpty(), part.id() + ": " + more.problems);
            check(helper, stats.carry > plain.carry && more.carry >= stats.carry, part.id() + " carries more: " + plain.carry + ", " + stats.carry + ", " + more.carry);
            check(helper, stats.mass > plain.mass && stats.topSpeed <= plain.topSpeed + 1.0E-9, part.id() + " is heavier, and no faster");
            boolean drives = part.stat("drives") > 0.0F;
            String says = stats.axles.wheels(frame, true, true).getString();
            check(helper, says.equals(drives ? "6x6" : "6x4"), part.id() + " makes it a " + says);
            check(helper, more.axles.wheels(frame, true, true).getString().equals(drives ? "8x8" : "8x4"), "and an 8x");
        }
        BuildStats tag = new BuildStats(frame, with(four, 0, "xaxle_tag", 0));
        Build strong = four.with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_big_v8"))).with(PartSlot.DRIVETRAIN, Fitted.tight(CustomParts.get("drive_rear")));
        double dragged = new BuildStats(frame, with(strong, 0, "xaxle_tag", 0)).spare;
        double driven = new BuildStats(frame, with(strong, 0, "xaxle_drive", 0)).spare;
        check(helper, driven > dragged, "one that drives can put more of it to the road: " + driven + " against " + dragged);
        // Short of a wheel, it's in the way and no more; and it says what's missing.
        BuildStats short1 = new BuildStats(frame, with(four, 0, "xaxle_drive", 0).without(PartSlot.ALL_TIRES.get(5)));
        check(helper, short1.axles.count == 0 && !short1.problems.isEmpty(), "short of a tire: " + short1.problems);
        // Up in the air it carries nothing.
        check(helper, new BuildStats(frame, with(four, 0, "xaxle_lift", 0)).axles.lifts() == 1 && tag.axles.lifts() == 0, "only a lift axle lifts");
        helper.succeed();
    }

    /** Which way every wheel goes: they all let the car roll round one middle. */
    @GameTest(template = EMPTY)
    public static void wheelsFollowRound(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(TRUCK);
        Build build = with(with(plain(Examples.of(TRUCK)), 0, "xaxle_portal", -35), 1, "xaxle_steer", -15);
        Axles axles = new Axles(frame, build);
        float[] places = AxleRoom.places(frame, build);
        for (float front = -0.4F; front <= 0.4F; front += 0.1F) {
            for (float back : new float[] {0.0F, -front, front}) {
                for (int n = 0; n < 2; n++) {
                    float turned = axles.follows(n, front, back);
                    float most = build.part(PartSlot.EXTRA_AXLES.get(n)).stat("steers") * Mth.DEG_TO_RAD;
                    check(helper, Math.abs(turned) <= most + 1.0E-4F, "no further than it goes");
                    if (Math.abs(turned) < most - 1.0E-3F) {
                        double share = (places[n] - frame.frontAxle) / (frame.rearAxle - frame.frontAxle);
                        near(helper, Math.tan(turned), Math.tan(front) * (1.0 - share) + Math.tan(back) * share, 1.0E-3, "axle " + n + " with " + front + " and " + back);
                    }
                }
            }
        }
        Axles fixed = new Axles(frame, with(plain(Examples.of(TRUCK)), 0, "xaxle_drive", 0));
        check(helper, fixed.follows(0, 0.4F, -0.4F) == 0.0F && fixed.drags(0) < 1.0 && fixed.drags(1) == 1.0, "one that's fixed is dragged round");
        helper.succeed();
    }

    /** What's under a car decides which ways it can be steered. */
    @GameTest(template = EMPTY)
    public static void modesMindWhatsOn(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        run(helper, done, () -> {
            Build four = plain(Examples.of(TRUCK));
            CustomCar car = WildGameTests.driven(helper, driver, TRUCK, four, 1.0, 1.0, 1.0);
            car.nextSteerMode(driver);
            check(helper, car.steerMode() == SteerMode.ROAD && !car.stats().axles.hasModes(), "ordinary steering has one way to go");
            check(helper, modes(car, driver, steered(four, "steering_crab")).equals(List.of(SteerMode.ROAD, SteerMode.CIRCLE, SteerMode.CRAB)), "crab steering three");
            check(helper, modes(car, driver, steered(four, "steering_corner")).equals(List.of(SteerMode.values())), "and corner modules all five");
            check(helper, modes(car, driver, steered(with(four, 0, "xaxle_drive", 0), "steering_corner")).equals(List.of(SteerMode.ROAD, SteerMode.CIRCLE)), "a fixed axle keeps it from walking");
            check(helper, modes(car, driver, steered(with(four, 0, "xaxle_steer", 0), "steering_corner")).equals(List.of(SteerMode.ROAD, SteerMode.CIRCLE, SteerMode.CRAB)), "one that follows doesn't go sideways");
            check(helper, modes(car, driver, steered(with(four, 0, "xaxle_portal", 0), "steering_corner")).equals(List.of(SteerMode.values())), "one that steers does it all");
            Build lifted = steered(with(four, 0, "xaxle_lift", 0), "steering_corner");
            check(helper, modes(car, driver, lifted).equals(List.of(SteerMode.ROAD, SteerMode.CIRCLE)), "a lift axle doesn't, while it's down");
            car.liftAxles(driver);
            check(helper, car.liftedAxles() == 1 && modes(car, driver, lifted).equals(List.of(SteerMode.values())), "and does once it's up");
            car.setSteerMode(SteerMode.CRAB);
            car.liftAxles(driver);
            check(helper, car.liftedAxles() == 0 && car.steerMode() == SteerMode.ROAD, "let down, it steers as usual");
            near(helper, new Axles(FrameKind.of(TRUCK), steered(with(four, 0, "xaxle_portal", 0), "steering_corner")).crabs(0), 24.0, 1.0E-3, "it walks as far as the axle that turns least");
            for (String id : List.of("pinch_me", "parking_wizard", "tuck_your_feet_up")) {
                check(helper, AdvancementGameTests.earned(driver, id), "that counts: " + id);
            }
            // It's kept: which way it steers, and what's up.
            car.setBuild(lifted);
            car.liftAxles(driver);
            CompoundTag tag = new CompoundTag();
            car.saveWithoutId(tag);
            CustomCar other = CustomCarGameTests.car(helper, TRUCK);
            other.load(tag);
            check(helper, other.liftedAxles() == car.liftedAxles() && other.liftedAxles() == 1, "it's kept: " + other.liftedAxles());
        });
        done.run();
        helper.succeed();
    }

    /** Every way {@code car} can be steered with {@code build} on it, one press of the key after another from the usual. */
    private static List<SteerMode> modes(CustomCar car, ServerPlayer driver, Build build) {
        car.setBuild(build);
        car.setSteerMode(SteerMode.ROAD);
        List<SteerMode> out = new ArrayList<>();
        do {
            out.add(car.steerMode());
            car.nextSteerMode(driver);
        } while (car.steerMode() != SteerMode.ROAD && out.size() < 9);
        return out;
    }

    /** Driven: crabbing it goes off to the side still facing ahead, sideways straight out, and turning on the spot it goes nowhere; and in a circle it comes round sooner. */
    @GameTest(template = YARD, timeoutTicks = 420)
    public static void carsWalkAndSpin(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        Build build = Examples.axled("parallel_parker").build();
        CarType type = Examples.axled("parallel_parker").type();
        SteerMode[] modes = {SteerMode.ROAD, SteerMode.CIRCLE, SteerMode.CRAB, SteerMode.SIDEWAYS, SteerMode.SPIN};
        double[] ahead = new double[5];
        double[] aside = new double[5];
        double[] round = new double[5];
        for (int i = 0; i < 5; i++) {
            int which = i;
            boolean spot = modes[i].isOnTheSpot();
            CustomCar[] car = new CustomCar[1];
            Vec3[] from = new Vec3[1];
            Vec3[] left = new Vec3[1];
            Vec3[] on = new Vec3[1];
            float[] last = new float[1];
            int start = 1 + i * 75;
            helper.runAfterDelay(start, () -> {
                // (Its left is where x gets bigger, facing the way z does.)
                car[0] = WildGameTests.driven(helper, driver, type, build, 3.0, 1.0, spot ? 12.0 : 3.0);
                car[0].setSteerMode(modes[which]);
                from[0] = car[0].position();
                left[0] = car[0].left();
                on[0] = car[0].forward();
                last[0] = car[0].getYRot();
            });
            for (int t = 1; t <= 66; t++) {
                int tick = t;
                helper.runAfterDelay(start + t, () -> {
                    round[which] -= Mth.wrapDegrees(car[0].getYRot() - last[0]);
                    last[0] = car[0].getYRot();
                    car[0].setInput(!spot && tick < 60 && car[0].pace() < 0.16, false, tick > 8 && tick < 60, false, false);
                });
            }
            helper.runAfterDelay(start + 68, () -> {
                Vec3 went = car[0].position().subtract(from[0]);
                aside[which] = went.dot(left[0]);
                ahead[which] = went.dot(on[0]);
                driver.stopRiding();
                car[0].discard();
            });
        }
        helper.runAfterDelay(395, () -> {
            run(helper, done, () -> {
                String all = "ahead " + java.util.Arrays.toString(ahead) + ", aside " + java.util.Arrays.toString(aside) + ", round " + java.util.Arrays.toString(round);
                check(helper, round[0] > 15.0 && round[1] > round[0] * 1.15, "it comes round sooner in a circle: " + all);
                check(helper, Math.abs(round[2]) < 1.0 && aside[2] > 0.6 && ahead[2] > aside[2], "crabbing it goes ahead and to its left, and doesn't turn: " + all);
                check(helper, Math.abs(round[3]) < 1.0 && aside[3] > 2.0 && Math.abs(ahead[3]) < 0.2, "sideways it goes straight to its left: " + all);
                check(helper, round[4] > 90.0 && Math.abs(aside[4]) < 0.2 && Math.abs(ahead[4]) < 0.2, "and it turns to its left where it stands: " + all);
            });
            done.run();
            helper.succeed();
        });
    }

    /** What's been let into a car to make room for an axle doesn't come out again under it, and an axle has to come off before the car's pulled in two. */
    @GameTest(template = EMPTY)
    public static void roomIsKeptForAxles(GameTestHelper helper) {
        for (Examples.Wild each : Examples.axled()) {
            FrameKind frame = frame(each);
            float[] places = AxleRoom.places(frame, each.build());
            for (int n = 0; n < 2; n++) {
                check(helper, each.build().has(PartSlot.EXTRA_AXLES.get(n)) != Float.isNaN(places[n]), each.id() + " has room for its axles");
            }
        }
        Examples.Wild pickup = Examples.axled("six_shooter");
        float[] shorter = AxleRoom.places(FrameKind.of(pickup.type()), pickup.build());
        check(helper, Float.isNaN(shorter[0]), "as short as it came, it hasn't");
        BuildStats squeezed = new BuildStats(FrameKind.of(pickup.type()), pickup.build().withWork(Metalwork.NONE));
        check(helper, squeezed.axles.count == 0 && squeezed.problems.stream().anyMatch(each -> each.reason() == BuildStats.Reason.NO_ROOM), "and it says so: " + squeezed.problems);
        helper.succeed();
    }

    /** What it says it is, of how many wheels it has and drives: "6x4"; or nothing for an ordinary one. */
    private static String wheels(BuildStats stats) {
        for (Component line : stats.lines()) {
            if (why(line).equals("custom.reikocars.wheels")) {
                return ((Component) ((TranslatableContents) line.getContents()).getArgs()[0]).getString();
            }
        }
        return "";
    }

    /** The eight finished cars are whole and run, with as many wheels as they should have, and could've been built by hand. */
    @GameTest(template = EMPTY)
    public static void theAxledCarsAreAllThere(GameTestHelper helper) {
        List<String> wheels = List.of("6x6", "8x8", "", "", "6x2", "6x4", "8x4", "6x6");
        check(helper, Examples.axled().size() == wheels.size(), "eight of them");
        for (int i = 0; i < wheels.size(); i++) {
            Examples.Wild each = Examples.axled().get(i);
            FrameKind frame = frame(each);
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            String is = wheels(stats);
            check(helper, is.equals(wheels.get(i)), each.id() + " is a " + is);
            Build put = Build.EMPTY.withWork(each.build().work());
            for (PartSlot slot : each.build().slots()) {
                if (slot.isExtra()) {
                    continue; // (they come further down)
                }
                Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + (no == null ? "" : no.getString()));
                put = put.with(slot, each.build().get(slot));
            }
            List<PartSlot> extra = new ArrayList<>(PartSlot.EXTRA_AXLES);
            extra.addAll(PartSlot.ALL_BRAKES.subList(4, 8)); // (an axle goes on first, then its brakes, and its wheels over those)
            extra.addAll(PartSlot.ALL_RIMS.subList(4, 8));
            extra.addAll(PartSlot.ALL_TIRES.subList(4, 8));
            for (PartSlot slot : extra) {
                if (each.build().has(slot)) {
                    Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                    check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + (no == null ? "" : no.getString()));
                    put = put.with(slot, each.build().get(slot));
                }
            }
            check(helper, put.equals(each.build()), each.id() + " is all there");
            check(helper, !each.stack().isEmpty(), each.id() + " can be had");
        }
        helper.succeed();
    }

    private static void words(Component said, List<String> keys) {
        if (said.getContents() instanceof TranslatableContents contents) {
            keys.add(contents.getKey());
            for (Object arg : contents.getArgs()) {
                if (arg instanceof Component inner) {
                    words(inner, keys);
                }
            }
        }
        said.getSiblings().forEach(each -> words(each, keys));
    }

    /** Everything there is to read has words, and everything there is to use can be made. */
    @GameTest(template = EMPTY)
    public static void axlesHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("key.reikocars.steer_mode", "key.reikocars.lift_axles", "hud.reikocars.steer_mode", "hud.reikocars.lift_axles", "hud.reikocars.sidle", "hud.reikocars.spin",
                "axles.reikocars.too_short", "axles.reikocars.draw_longer", "axles.reikocars.no_room", "axles.reikocars.between", "axles.reikocars.in_the_way", "axles.reikocars.cannot", "axles.reikocars.towing",
                "axles.reikocars.stops_lift", "axles.reikocars.stops", "axles.reikocars.stop_first", "axles.reikocars.skipped", "axles.reikocars.no_lift", "axles.reikocars.lifted", "axles.reikocars.lowered",
                "custom.reikocars.problem.no_room", "custom.reikocars.wheels"));
        for (SteerMode mode : SteerMode.values()) {
            words(mode.displayName(), keys);
            keys.add("axles.reikocars.mode." + mode.id() + ".on");
        }
        for (PartSlot slot : EXTRA) {
            words(slot.displayName(), keys);
        }
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("xaxle_tag", "xaxle_lift", "xaxle_steer", "xaxle_drive", "xaxle_drive_steer", "xaxle_beam", "xaxle_portal", "xaxle_sport", "steering_crab", "steering_heavy_all", "steering_corner")) {
            CustomPart part = CustomParts.get(id);
            words(part.displayName(), keys);
            PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
            ItemStack stack = item(id);
            check(helper, recipes.getRecipes().stream().anyMatch(each -> each.value().getResultItem(helper.getLevel().registryAccess()).is(stack.getItem())), "there's a recipe for " + id);
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        helper.succeed();
    }
}
