package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CustomCarGameTests.car;
import static com.reiko.cars.gametest.MovingPartsGameTests.ready;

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
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.OpenState;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.CustomCarActionPayload;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Custom semis and buses: what only goes on them, doors that fold, stop arms, and a bed behind the cab. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class RigGameTests {
    private static final String EMPTY = "empty";

    private RigGameTests() {
    }

    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            build = build.with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part));
        }
        return build;
    }

    /** Whether {@code id} would go on {@code build}, less whatever's in its place. */
    private static boolean goes(CarType type, Build build, String id) {
        CustomPart part = CustomParts.get(id);
        PartSlot slot = PartSlot.of(part.kind()).getFirst();
        return FrameKind.of(type).has(slot) && Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part) == null;
    }

    /** The smallest and largest x, y and z of whatever of {@code slot} is {@code wanted}, with everything {@code open} says open. */
    static float[][] box(Layout layout, PartSlot slot, Leaf.Openings open, Predicate<Layout.Piece> wanted) {
        float[][] box = {{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE}};
        float[] at = new float[3];
        for (Layout.Piece piece : layout.pieces) {
            for (int face = 0; piece.slot == slot && wanted.test(piece) && face < piece.mesh.faces; face++) {
                Leaf leaf = layout.leaf(piece, face);
                Matrix4f pose = leaf == null ? new Matrix4f() : leaf.pose(open);
                for (int i = 0; pose != null && i < 4; i++) {
                    layout.corner(piece, face, i, at);
                    Vector3f is = pose.transformPosition(new Vector3f(at));
                    for (int axis = 0; axis < 3; axis++) {
                        box[0][axis] = Math.min(box[0][axis], is.get(axis));
                        box[1][axis] = Math.max(box[1][axis], is.get(axis));
                    }
                }
            }
        }
        return box;
    }

    @GameTest(template = EMPTY)
    public static void whatOnlyGoesOnABigRigOrABus(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isLittle() || type.isFarmFrame()) {
                continue;
            }
            Build build = Examples.of(type).without(PartSlot.TOW_GEAR).without(PartSlot.SLEEPER).without(PartSlot.LIGHT_BAR).without(PartSlot.CAB_LIGHTS);
            check(helper, goes(type, build, "rear_deck") == type.isRigFrame() && goes(type, build, "tank_saddle") == type.isRigFrame(), "a rig's own parts on " + type.id());
            check(helper, goes(type, build, "rear_school") == type.isBusFrame() && goes(type, build, "stoparm_lit") == type.isBusFrame(), "a bus's own on " + type.id());
            check(helper, goes(type, with(build, "roof_hard", "windshield_clear"), "cab_sign"), "a sign on " + type.id());
            check(helper, !goes(type, build.without(PartSlot.ROOF), "cab_sign"), "but not on thin air, on " + type.id());
            check(helper, goes(type, build.without(PartSlot.ENGINE).without(PartSlot.HOOD), "engine_big_six") == type.isHeavyFrame(), "an engine that size in " + type.id());
        }
        Build rig = Examples.of(CarType.LONG_NOSE_FRAME);
        FrameKind day = FrameKind.of(CarType.DAY_CAB_FRAME);
        for (CustomPart part : CustomParts.of(PartKind.SLEEPER)) {
            boolean bunk = part.stat("bunk") > 0.0F;
            check(helper, goes(CarType.LONG_NOSE_FRAME, rig, part.id()) && goes(CarType.CABOVER_FRAME, Examples.of(CarType.CABOVER_FRAME), part.id()), part.id());
            check(helper, (Assembly.refusal(day, Examples.of(CarType.DAY_CAB_FRAME).without(PartSlot.SLEEPER), PartSlot.SLEEPER, part) == null) == !bunk, part.id() + " behind a day cab");
            Build flat = with(rig.without(PartSlot.TOW_GEAR), "rear_flatbed");
            check(helper, goes(CarType.LONG_NOSE_FRAME, flat, part.id()) == !bunk && !goes(CarType.LONG_NOSE_FRAME, with(flat, "rear_wagon"), part.id()), part.id() + " with something in the way");
            check(helper, goes(CarType.LONG_NOSE_FRAME, with(rig.without(PartSlot.TOW_GEAR), part.id()), "rear_flatbed") == !bunk, "and the other way round, " + part.id());
        }
        check(helper, goes(CarType.LONG_NOSE_FRAME, rig, "tow_fifth"), "a fifth wheel on a bare deck");
        check(helper, !goes(CarType.LONG_NOSE_FRAME, rig, "roof_folding"), "a top with a sleeper behind it has nowhere to go");
        // It hangs its lamps and its tanks where there's something to hang them on.
        FrameKind frame = FrameKind.of(CarType.LONG_NOSE_FRAME);
        Leaf.Openings shut = Leaf.Openings.SHUT;
        float[][] lamps = box(Layout.of(frame, rig), PartSlot.TAILLIGHTS, shut, piece -> true);
        float[][] higher = box(Layout.of(frame, with(rig.without(PartSlot.TOW_GEAR).without(PartSlot.SLEEPER), "rear_flatbed")), PartSlot.TAILLIGHTS, shut, piece -> true);
        check(helper, lamps[1][1] < higher[1][1] - 8.0F && lamps[0][1] > 2.0F, "taillights on the ends of the frame: " + lamps[0][1] + " to " + lamps[1][1] + ", not " + higher[1][1]);
        float[][] tanks = box(Layout.of(frame, rig), PartSlot.FUEL_TANK, shut, piece -> true);
        check(helper, tanks[0][0] < -12.0F && tanks[1][0] > 12.0F, "a tank on each side");
        BuildStats stats = new BuildStats(frame, rig);
        check(helper, stats.problems.isEmpty() && stats.carry > 0.95 && stats.gears == 13 && stats.towBall, "it pulls: " + stats.carry + " " + stats.problems);
        helper.succeed();
    }

    /** A bus's door folds up out of the way, and its stop arm comes out to the side, on whatever's been made of one. */
    @GameTest(template = EMPTY)
    public static void foldingDoorsAndStopArms(GameTestHelper helper) {
        for (CarType type : new CarType[] {CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME, CarType.DAY_CAB_FRAME, CarType.LONG_NOSE_FRAME, CarType.CABOVER_FRAME}) {
            FrameKind frame = FrameKind.of(type);
            Build build = with(Examples.of(type), "door_school").with(PartSlot.DOOR_FR, Fitted.tight(CustomParts.get("door_school")));
            Layout layout = Layout.of(frame, build);
            for (PartSlot slot : new PartSlot[] {PartSlot.DOOR_FL, PartSlot.DOOR_FR}) {
                float[][] shut = box(layout, slot, Leaf.Openings.SHUT, piece -> true);
                float[][] open = box(layout, slot, what -> 1.0F, piece -> true);
                float wide = shut[1][2] - shut[0][2];
                check(helper, open[1][2] - open[0][2] < wide * 0.45F && open[1][2] < shut[0][2] + wide * 0.45F, type.id() + "'s " + slot.id() + " folds out of the way: "
                        + shut[0][2] + " to " + shut[1][2] + " becomes " + open[0][2] + " to " + open[1][2]);
                float out = slot == PartSlot.DOOR_FL ? shut[0][0] - open[0][0] : open[1][0] - shut[1][0];
                check(helper, out > wide * 0.3F && out < wide * 0.75F, "outward, and only half as far as it's wide: " + out + " of " + wide);
            }
        }
        for (CarType type : new CarType[] {CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME}) {
            Layout layout = Layout.of(FrameKind.of(type), with(Examples.of(type), "stoparm_lit"));
            float[][] shut = box(layout, PartSlot.STOP_ARM, Leaf.Openings.SHUT, piece -> true);
            float[][] open = box(layout, PartSlot.STOP_ARM, what -> 1.0F, piece -> true);
            check(helper, shut[0][0] > -layout.frame.width - 1.8F && open[0][0] < shut[0][0] - 8.0F && open[1][2] < shut[0][2] + 4.0F,
                    type.id() + "'s stop arm: " + shut[0][0] + " out to " + open[0][0]);
        }
        helper.succeed();
    }

    /** The driver opens the door everyone gets on by; the arm and the lamps go with it; and at a stop, it shuts by itself. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void busDoorsAreForPassengers(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar bus = ready(car(helper, CarType.SCHOOL_BUS_FRAME), Examples.of(CarType.SCHOOL_BUS_FRAME));
            bus.setOwner(driver);
            check(helper, bus.carType().runsRoutes() && bus.seatCount() >= 6, "it runs routes, with seats for them: " + bus.seatCount());
            driver.startRiding(bus, true);
            OpenState open = bus.openings();
            check(helper, open.has(Opens.STOP_ARM) && !open.isOpen(Opens.STOP_ARM) && !bus.warnsNow(), "all shut to begin with");
            open.door(driver);
            check(helper, open.isOpen(Opens.DOOR_FR) && !open.isOpen(Opens.DOOR_FL), "the driver's key opens the passengers' door");
            check(helper, open.isOpen(Opens.STOP_ARM) && bus.warnsNow(), "the arm's out, and the lamps flash");
            Assembly.act(driver, bus, CustomCarActionPayload.OPEN, PartSlot.DOOR_RL);
            check(helper, !open.has(Opens.DOOR_RL) && !open.isOpen(Opens.DOOR_RL), "its side isn't a door");
            open.door(driver);
            check(helper, !open.isOpen(Opens.STOP_ARM) && !bus.warnsNow(), "and all shut again");
            bus.openForRiders();
            check(helper, open.isOpen(Opens.DOOR_FR), "open at a stop");
            for (int tick = 0; tick < 90; tick++) {
                bus.tick();
            }
            check(helper, !open.isOpen(Opens.DOOR_FR), "and shut once they're on");
            open.door(driver);
            Vec3 way = bus.forward().scale(0.5);
            for (int tick = 0; tick < 4; tick++) {
                bus.setPos(bus.position().add(tick % 2 == 0 ? way : way.scale(-1.0)));
                bus.tick();
            }
            check(helper, !open.isOpen(Opens.DOOR_FR), "it doesn't drive off with it open");
            // What the sign says.
            check(helper, bus.signText() == null, "nothing of its own to say");
            bus.setCustomName(net.minecraft.network.chat.Component.literal("Night Owl"));
            check(helper, "Night Owl".equals(bus.signText()), "its name");
            bus.setBusDisplay(12, false, "Harbor");
            check(helper, "12 Harbor".equals(bus.signText()), "or its next stop: " + bus.signText());
            bus.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** Trumpets on the roof are lower than a car's horn, and a train's are lower still. */
    @GameTest(template = YARD)
    public static void hornsOnTheRoof(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar rig = ready(car(helper, CarType.LONG_NOSE_FRAME), Examples.of(CarType.LONG_NOSE_FRAME));
            float pitch = rig.hornPitch();
            driver.startRiding(rig, true);
            rig.honk();
            check(helper, !earned(driver, "next_town_over"), "trumpets aren't a train");
            CustomCar train = ready(car(helper, CarType.CABOVER_FRAME), with(Examples.of(CarType.CABOVER_FRAME), "roofext_train_horns"));
            driver.stopRiding();
            driver.startRiding(train, true);
            train.honk();
            check(helper, train.hornPitch() < pitch && earned(driver, "next_town_over"), "lower than " + pitch);
            rig.discard();
            train.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    @GameTest(template = YARD, timeoutTicks = 60, batch = "sleeper_night")
    public static void sleepersAreForSleepingIn(GameTestHelper helper) {
        net.minecraft.server.level.ServerLevel level = helper.getLevel();
        long time = level.getDayTime();
        ServerPlayer sleeper = join(helper);
        ServerPlayer partner = join(helper);
        ServerPlayer third = join(helper);
        CustomCar rig = ready(car(helper, CarType.LONG_NOSE_FRAME), with(Examples.of(CarType.LONG_NOSE_FRAME), "sleeper_high"));
        for (ServerPlayer player : new ServerPlayer[] {sleeper, partner, third}) {
            player.setGameMode(GameType.CREATIVE); // (no monsters to worry about)
            player.moveTo(rig.bedDoor());
        }
        Runnable done = () -> {
            level.setDayTime(time);
            leave(helper, sleeper, partner, third);
        };
        level.setDayTime(18000);
        helper.runAtTickTime(2, () -> run(helper, done, () -> {
            check(helper, rig.beds() == 2, "two bunks");
            use(sleeper, rig);
            check(helper, !sleeper.isSleeping(), "not till it's been still for a moment");
        }));
        helper.runAtTickTime(16, () -> run(helper, done, () -> {
            use(sleeper, rig);
            use(partner, rig);
            use(third, rig);
            check(helper, sleeper.isSleeping() && partner.isSleeping() && !third.isSleeping(), "two go to bed, and there's no room for a third");
            Vec3 door = rig.bedDoor();
            check(helper, BlockPos.containing(door.x, rig.getY() + 0.1, door.z).equals(sleeper.getRespawnPosition()), "it sets their spawn, by the door");
            check(helper, earned(sleeper, "home_is_the_road"), "and it's an advancement");
        }));
        helper.runAtTickTime(20, () -> run(helper, done, () -> {
            check(helper, sleeper.position().distanceTo(rig.bedSpot(0)) < 0.01 && partner.position().distanceTo(rig.bedSpot(1)) < 0.01, "each on a mattress: " + sleeper.position()
                    + " and " + partner.position());
            FrameKind frame = rig.frame();
            Vec3 low = com.reiko.cars.custom.PartPicker.toModel(rig, rig.bedSpot(0));
            Vec3 high = com.reiko.cars.custom.PartPicker.toModel(rig, rig.bedSpot(1));
            float[][] inside = box(rig.layout(), PartSlot.SLEEPER, Leaf.Openings.SHUT, piece -> true);
            check(helper, low.z > frame.bulkhead && low.z < frame.bulkhead + frame.sleeper && low.y > inside[0][1] && high.y > low.y + 12.0 && high.y < inside[1][1] - 4.0,
                    "inside it, one over the other: " + low + " and " + high);
            rig.setBuild(with(rig.build(), "sleeper_flat")); // there's only the one bunk in that
        }));
        helper.runAtTickTime(23, () -> run(helper, done, () -> {
            check(helper, sleeper.isSleeping() && !partner.isSleeping(), "no bed, no sleep");
            rig.setPos(rig.position().add(rig.forward().scale(0.4)));
        }));
        helper.runAtTickTime(26, () -> run(helper, done, () -> {
            check(helper, !sleeper.isSleeping(), "it's off: everybody up");
            check(helper, !rig.getBoundingBox().intersects(sleeper.getBoundingBox()) || sleeper.getY() < rig.getY() + 0.5, "out on the ground: " + sleeper.position());
            done.run();
            rig.discard();
            helper.succeed();
        }));
    }

    private static void use(ServerPlayer player, CustomCar rig) {
        Assembly.act(player, rig, CustomCarActionPayload.USE, PartSlot.SLEEPER);
    }
}
