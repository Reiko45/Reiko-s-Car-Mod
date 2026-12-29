package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;
import static com.reiko.cars.gametest.CustomCarGameTests.car;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.Headlights;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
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
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** What opens and moves on custom cars: doors on all kinds of hinges, tops, headlights that hide and a wing that comes up by itself. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class MovingPartsGameTests {
    private static final String EMPTY = "empty";

    private MovingPartsGameTests() {
    }

    /** {@code build} with {@code parts} on it, each in the first slot for its kind. */
    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            build = build.with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part));
        }
        return build;
    }

    /** Ready for the road. */
    static CustomCar ready(CustomCar car, Build build) {
        car.setBuild(build);
        car.setFuel(car.tankCapacity());
        car.setCharge(1.0F);
        return car;
    }

    private static void hand(ServerPlayer player, CustomCar car, PartSlot slot) {
        Assembly.act(player, car, CustomCarActionPayload.OPEN, slot);
    }

    /** {@code ticks} of going {@code blocks} each, there and back. */
    private static void drive(CustomCar car, double blocks, int ticks) {
        Vec3 way = car.forward().scale(blocks);
        for (int i = 0; i < ticks; i++) {
            car.setPos(i % 2 == 0 ? car.position().add(way) : car.position().subtract(way));
            car.tick();
        }
    }

    @GameTest(template = EMPTY)
    public static void doorsOpenByHand(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, owner, stranger), () -> {
            CustomCar car = ready(car(helper, CarType.SPORT_FRAME), Examples.of(CarType.SPORT_FRAME).without(PartSlot.DOOR_HINGES));
            car.setOwner(owner);
            for (ServerPlayer player : new ServerPlayer[] {owner, stranger}) {
                player.setGameMode(GameType.SURVIVAL);
                player.moveTo(car.position().add(1.5, 0.0, 0.0));
            }
            OpenState open = car.openings();
            check(helper, open.has(Opens.DOOR_FL) && !open.isOpen(Opens.DOOR_FL), "it starts out shut");
            hand(owner, car, PartSlot.DOOR_FL);
            check(helper, open.isOpen(Opens.DOOR_FL) && !open.isOpen(Opens.DOOR_FR), "one door, and only that one");
            check(helper, !earned(owner, "doors_up"), "it's an ordinary one");
            hand(owner, car, PartSlot.DOOR_FL);
            check(helper, !open.isOpen(Opens.DOOR_FL), "and shut again");
            car.setBuild(with(car.build(), "hinges_scissor"));
            hand(owner, car, PartSlot.DOOR_FR);
            check(helper, open.isOpen(Opens.DOOR_FR) && earned(owner, "doors_up"), "one that goes up");

            // It's kept when the world's saved, and forgotten when the door comes off.
            CompoundTag tag = car.saveWithoutId(new CompoundTag());
            CustomCar again = car(helper, CarType.SPORT_FRAME);
            again.load(tag);
            check(helper, again.openings().isOpen(Opens.DOOR_FR) && !again.openings().isOpen(Opens.DOOR_FL), "still open the next day");
            again.discard();
            car.setBuild(car.build().without(PartSlot.DOOR_FR));
            check(helper, !open.isOpen(Opens.DOOR_FR), "no door, nothing open");
            car.setBuild(Examples.of(CarType.SPORT_FRAME));
            check(helper, !open.isOpen(Opens.DOOR_FR), "a new door goes on shut");

            // Locked, only its owner gets in; and nobody opens a door on the move.
            giveKey(owner, car);
            car.setLocked(true);
            hand(stranger, car, PartSlot.DOOR_FL);
            check(helper, !open.isOpen(Opens.DOOR_FL), "it's locked");
            car.setLocked(false);
            hand(stranger, car, PartSlot.DOOR_FL);
            check(helper, open.isOpen(Opens.DOOR_FL), "and now it isn't");
            owner.startRiding(car, true);
            drive(car, 0.5, 3);
            check(helper, !open.isOpen(Opens.DOOR_FL), "the wind shuts it");
            open.door(owner);
            check(helper, !open.isOpen(Opens.DOOR_FL), "and keeps it shut");
            drive(car, 0.0, 2);
            open.door(owner);
            check(helper, open.isOpen(Opens.DOOR_FL), "standing still, the driver opens their own");
            car.discard();
        });
        leave(helper, owner, stranger);
        helper.succeed();
    }

    /** What goes with what: gullwing doors hang from a roof, and a top that flips needs a deck to go under. */
    @GameTest(template = EMPTY)
    public static void hingesAndTopsNeedRoom(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isLittle() || type.isFarmFrame()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build build = Examples.of(type).without(PartSlot.DOOR_HINGES).without(PartSlot.CAB_LIGHTS).without(PartSlot.SLEEPER);
            if (!build.has(PartSlot.DOOR_FL) || !build.has(PartSlot.ROOF) || !build.has(PartSlot.WINDSHIELD)) {
                continue;
            }
            for (CustomPart hinges : CustomParts.of(PartKind.DOOR_HINGES)) {
                if (!hinges.isBike()) {
                    boolean gullwing = hinges.id().equals("hinges_gullwing");
                    Build closed = with(build, "roof_hard");
                    check(helper, Assembly.refusal(frame, closed, PartSlot.DOOR_HINGES, hinges) == null, hinges.id() + " on " + type.id());
                    Build open = with(build, "roof_open");
                    check(helper, Assembly.refusal(frame, open, PartSlot.DOOR_HINGES, hinges) == null == !gullwing, hinges.id() + " on an open " + type.id());
                    check(helper, Assembly.stuck(frame, with(closed, hinges.id()).without(PartSlot.ROOF_EXTRA), PartSlot.ROOF) == null == !gullwing,
                            "the roof of a " + type.id() + " with " + hinges.id());
                }
            }
            check(helper, Assembly.refusal(frame, build.without(PartSlot.ROOF), PartSlot.ROOF, CustomParts.get("roof_folding")) == null
                    || build.part(PartSlot.WINDSHIELD).isLowWindshield(), "a folding top on " + type.id());
        }
        FrameKind van = FrameKind.of(CarType.VAN_FRAME);
        check(helper, Assembly.refusal(van, Examples.of(CarType.VAN_FRAME).without(PartSlot.ROOF), PartSlot.ROOF, CustomParts.get("roof_flip")) != null, "a van has nowhere to put it");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void aTopComesDownWithTheCarStandingStill(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            for (String top : new String[] {"roof_folding", "roof_flip", "roof_sunroof"}) {
                CustomCar car = ready(car(helper, CarType.ROADSTER_FRAME), with(Examples.of(CarType.ROADSTER_FRAME).without(PartSlot.DOOR_HINGES), "windshield_tinted", top));
                car.setOwner(driver);
                giveKey(driver, car);
                driver.startRiding(car, true);
                OpenState open = car.openings();
                boolean whole = !top.equals("roof_sunroof");
                check(helper, open.has(Opens.TOP) && !car.openTop(), top + " starts up");
                car.tick();
                drive(car, 0.5, 2);
                open.key(driver, Opens.TOP);
                check(helper, open.isOpen(Opens.TOP) == !whole, top + " on the move");
                drive(car, 0.0, 2);
                if (whole) {
                    float before = car.charge();
                    open.key(driver, Opens.TOP);
                    check(helper, car.charge() < before, top + " runs on the battery");
                }
                check(helper, open.isOpen(Opens.TOP) && car.openTop() == whole, top + " is down, and there's sky over the seats if it's a whole one");
                car.setCharge(0.0F);
                open.key(driver, Opens.TOP);
                check(helper, open.isOpen(Opens.TOP), "with a flat battery it stays where it is");
                car.setCharge(1.0F);
                open.key(driver, Opens.TOP);
                check(helper, !open.isOpen(Opens.TOP) && !car.openTop(), "and back up it goes");
                driver.stopRiding();
                car.discard();
            }
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** On its way down, no window or top goes out through the bottom of the car, whatever door or top it is. */
    @GameTest(template = EMPTY)
    public static void windowsAndTopsStayInTheCar(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() && !type.isLittle() && !type.isFarmFrame() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.ROOF) || !frame.has(PartSlot.DOOR_FL)) {
                continue;
            }
            for (String top : new String[] {"roof_folding", "roof_flip"}) {
                if (top.equals("roof_flip") && Assembly.refusal(frame, with(Examples.of(type).without(PartSlot.ROOF), "windshield_clear"), PartSlot.ROOF, CustomParts.get(top)) != null) {
                    continue;
                }
                for (CustomPart door : CustomParts.of(PartKind.DOOR)) {
                    if (door.isBike() || door.isFarm()) {
                        continue;
                    }
                    Build build = with(Examples.of(type).without(PartSlot.DOOR_HINGES), "windshield_clear", top);
                    for (PartSlot slot : PartSlot.DOORS) {
                        build = frame.has(slot) ? build.with(slot, Fitted.tight(door)) : build;
                    }
                    staysIn(helper, frame, build, door.id() + " and " + top + " on " + type.id());
                }
            }
        }
        helper.succeed();
    }

    /** Whether {@code build}'s windows and top stay inside the car as its top comes down. */
    static void staysIn(GameTestHelper helper, FrameKind frame, Build build, String name) {
        Layout layout = Layout.of(frame, build);
        float[] at = new float[3];
        float[] now = {0.0F};
        // How low, and how far out, the doors are themselves.
        float bottom = Float.MAX_VALUE;
        float out = 0.0F;
        float dip = layout.rise(0.0F); // (between two halves of different heights, a door's top edge goes from one to the other)
        for (Layout.Piece piece : layout.pieces) {
            for (int corner = 0; piece.slot != null && piece.slot.kind == PartKind.DOOR && corner < piece.mesh.faces * 4; corner++) {
                layout.corner(piece, corner / 4, corner % 4, at);
                bottom = Math.min(bottom, at[1]);
                out = Math.max(out, Math.abs(at[0]));
                dip = layout.frame == frame ? dip : Math.min(dip, layout.rise(at[2]));
            }
        }
        for (int step = 0; step <= 40; step++) {
            now[0] = step / 40.0F;
            Leaf.Openings openings = what -> what == Opens.TOP ? now[0] : 0.0F;
            for (Layout.Piece piece : layout.pieces) {
                for (int face = 0; face < piece.mesh.faces; face++) {
                    Leaf leaf = layout.leaf(piece, face);
                    if (leaf == null || leaf.what != Opens.TOP) {
                        continue;
                    }
                    Matrix4f pose = leaf.pose(openings);
                    for (int i = 0; pose != null && i < 4; i++) {
                        layout.corner(piece, face, i, at);
                        Vector3f is = pose.transformPosition(new Vector3f(at));
                        String what = name + ", " + now[0] + " of the way: " + piece.fitted.part().id() + " at " + is;
                        check(helper, is.y > bottom + 1.0F, "out of the bottom: " + what + " with the door down to " + bottom);
                        if (piece.slot.kind == PartKind.DOOR) {
                            float edge = layout.frame.belt + Math.min(layout.rise(at[2]), dip) - 1.5F; // the door's top edge
                            check(helper, is.y > Math.min(at[1], edge) - 0.05F && Math.abs(is.x) < out + 0.05F, "out of its door: " + what);
                        }
                    }
                }
            }
        }
    }

    @GameTest(template = YARD, timeoutTicks = 100)
    public static void headlightsComeUpInTheDark(GameTestHelper helper) {
        for (int x = 0; x <= 9; x++) {
            for (int z = 0; z <= 18; z++) {
                helper.setBlock(x, 3, z, Blocks.STONE);
                for (int y = 0; y <= 2 && (x == 0 || x == 9 || z == 0 || z == 18); y++) {
                    helper.setBlock(x, y, z, Blocks.STONE);
                }
            }
        }
        ServerPlayer driver = join(helper);
        CustomCar car = ready((CustomCar) vehicle(helper, CarType.SPORT_FRAME, 5.0, 8.5), with(Examples.of(CarType.SPORT_FRAME), "lights_popup"));
        car.setOwner(driver);
        giveKey(driver, car);
        OpenState open = car.openings();
        Runnable done = () -> leave(helper, driver);
        helper.runAtTickTime(20, () -> run(helper, done, () -> {
            check(helper, Headlights.isDark(helper.getLevel(), car.blockPosition(), false), "it's dark in here");
            check(helper, !open.isOpen(Opens.LIGHT_L), "nobody's in it: they're down");
            driver.startRiding(car, true);
        }));
        helper.runAtTickTime(32, () -> run(helper, done, () -> {
            check(helper, car.isEngineRunning() && open.isOpen(Opens.LIGHT_L) && open.isOpen(Opens.LIGHT_R), "up they come");
            open.key(driver, Opens.LIGHT_L);
            check(helper, !open.isOpen(Opens.LIGHT_L), "down, if the driver says so");
        }));
        helper.runAtTickTime(44, () -> run(helper, done, () -> {
            check(helper, !open.isOpen(Opens.LIGHT_L) && !open.isOpen(Opens.LIGHT_R), "and they stay down");
            check(helper, !earned(driver, "wink"), "no winking yet");
            open.wink(driver);
            check(helper, earned(driver, "wink") && !open.isOpen(Opens.LIGHT_L), "a wink's soon over");
            driver.stopRiding();
        }));
        helper.runAtTickTime(56, () -> run(helper, done, () -> {
            check(helper, !open.isOpen(Opens.LIGHT_L), "engine off, lights down");
            driver.startRiding(car, true);
        }));
        helper.runAtTickTime(68, () -> run(helper, done, () -> {
            check(helper, open.isOpen(Opens.LIGHT_L), "the next time, by themselves again");
            leave(helper, driver);
            helper.succeed();
        }));
    }

    @GameTest(template = EMPTY)
    public static void aWingComesUpWithSpeed(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = ready(car(helper, CarType.SPORT_FRAME), with(Examples.of(CarType.SPORT_FRAME), "spoiler_active"));
            car.setOwner(driver);
            giveKey(driver, car);
            driver.startRiding(car, true);
            car.tick();
            OpenState open = car.openings();
            check(helper, open.has(Opens.WING) && !open.isOpen(Opens.WING), "down, standing still");
            drive(car, 0.5, 6);
            check(helper, !open.isOpen(Opens.WING), "and in town");
            for (int i = 0; i < 4; i++) { // (two ticks' worth at once, as happens over a network)
                drive(car, 0.0, 1);
                drive(car, 1.0, 1);
            }
            check(helper, !open.isOpen(Opens.WING), "however unevenly it's heard from");
            drive(car, 0.95, 6);
            check(helper, open.isOpen(Opens.WING) && !open.isOpen(Opens.FLAP), "up at speed");
            open.flap(driver, true);
            drive(car, 0.9, 2);
            check(helper, open.isOpen(Opens.FLAP), "on end, while the driver brakes");
            open.flap(driver, false);
            check(helper, !open.isOpen(Opens.FLAP), "and down again");
            drive(car, 0.6, 40);
            check(helper, open.isOpen(Opens.WING), "not down the moment it slows a little");
            drive(car, 0.1, 40);
            check(helper, !open.isOpen(Opens.WING), "down in town again");
            open.flap(driver, true);
            check(helper, !open.isOpen(Opens.FLAP), "it can't stand on end while it's down");
            open.key(driver, Opens.WING);
            check(helper, open.isWingHeld() && open.isOpen(Opens.WING), "up for good, if the driver likes");
            drive(car, 0.0, 40);
            check(helper, open.isOpen(Opens.WING), "and there it stays");
            open.key(driver, Opens.WING);
            check(helper, !open.isWingHeld() && !open.isOpen(Opens.WING), "till they've had enough of it");
            open.key(driver, Opens.WING);
            car.setBuild(car.build().without(PartSlot.SPOILER));
            check(helper, !open.isWingHeld() && !open.isOpen(Opens.WING), "off comes the wing");
            car.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }
}
