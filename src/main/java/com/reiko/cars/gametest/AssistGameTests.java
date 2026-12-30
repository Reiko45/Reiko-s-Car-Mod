package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.assist.Chauffeur;
import com.reiko.cars.assist.Cruise;
import com.reiko.cars.assist.Errand;
import com.reiko.cars.assist.Lane;
import com.reiko.cars.assist.LaneKeeper;
import com.reiko.cars.assist.Note;
import com.reiko.cars.assist.ParkAssist;
import com.reiko.cars.assist.Space;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.AssistPayload;
import com.reiko.cars.network.FobPayload;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.road.Asphalt;
import com.reiko.cars.road.PaverSettings;
import com.reiko.cars.road.RoadMarking;
import com.reiko.cars.road.RoadPaver;
import com.reiko.cars.security.Fob;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** What helps with the driving: cruise control, lane keeping, parking by itself, and coming when it's called. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class AssistGameTests {
    /** A long, narrow one, and a big square one. */
    private static final String MILE = "mile";
    private static final int MILE_LONG = 150;
    private static final String LOT = "lot";
    private static final int LOT_WIDE = 48;

    private AssistGameTests() {
    }

    // ---- setting up ----

    /** What {@code type}'s finished car's made of, with {@code parts} on it too. */
    private static Build with(GameTestHelper helper, CarType type, String... parts) {
        Build build = Examples.of(type);
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            check(helper, part != null, "there's a part called " + id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (FrameKind.of(type).has(slot)) {
                    build = build.with(slot, Fitted.tight(part));
                }
            }
        }
        return build;
    }

    /** One the server drives, for want of a client, with {@code driver} at the wheel, headed {@code yaw}. */
    private static CustomCar driven(GameTestHelper helper, ServerPlayer driver, CarType type, double x, double z, float yaw, String... parts) {
        CustomCar car = WildGameTests.driven(helper, driver, type, with(helper, type, parts), x, 1.0, z);
        turned(car, yaw);
        return car;
    }

    /** One with nobody in it. */
    private static CustomCar parked(GameTestHelper helper, CarType type, double x, double z, float yaw, String... parts) {
        CustomCar car = CustomCarGameTests.car(helper, type);
        Vec3 at = helper.absoluteVec(new Vec3(x, 1.0, z));
        car.moveTo(at.x, at.y, at.z, yaw, 0.0F);
        car.setBuild(with(helper, type, parts));
        car.setFuel(car.tankCapacity());
        car.setCharge(1.0F);
        turned(car, yaw);
        return car;
    }

    private static void turned(CustomCar car, float yaw) {
        car.setYRot(yaw);
        car.yRotO = yaw;
    }

    private static void floor(GameTestHelper helper, int wide, int deep, java.util.function.BiFunction<Integer, Integer, BlockState> what) {
        for (int x = 0; x < wide; x++) {
            for (int z = 0; z < deep; z++) {
                BlockState state = what.apply(x, z);
                if (state != null) {
                    helper.setBlock(new BlockPos(x, 0, z), state);
                }
            }
        }
    }

    private static BlockState asphalt() {
        return ModBlocks.ASPHALT.get().defaultBlockState();
    }

    private static BlockState painted(RoadMarking marking, Direction facing) {
        return asphalt().setValue(Asphalt.MARKING, marking).setValue(Asphalt.FACING, facing);
    }

    /** Runs {@code step} every tick, given how many it's been, until it says it's over or {@code most} have gone by, which is a failure. */
    private static void every(GameTestHelper helper, Runnable done, int most, String what, IntPredicate step) {
        boolean[] over = {false};
        for (int i = 1; i <= most; i++) {
            int tick = i;
            helper.runAfterDelay(i, () -> {
                if (!over[0]) {
                    run(helper, done, () -> {
                        over[0] = step.test(tick);
                        check(helper, over[0] || tick < most, what);
                    });
                    if (over[0]) {
                        done.run();
                        helper.succeed();
                    }
                }
            });
        }
    }

    private static void pedals(CustomCar car, boolean gas, boolean back) {
        car.setInput(gas, back, false, false, false);
    }

    private static List<Note> notes(CustomCar car) {
        List<Note> notes = new ArrayList<>();
        for (Note note = car.assists().nextNote(); note != null; note = car.assists().nextNote()) {
            notes.add(note);
        }
        return notes;
    }

    private static String at(GameTestHelper helper, Entity entity) {
        Vec3 at = helper.relativeVec(entity.position());
        return String.format(java.util.Locale.ROOT, "(%.2f, %.2f, %.2f) headed %.1f", at.x, at.y, at.z, entity.getYRot());
    }

    private static void trace(String what, Object... with) {
        ReikoCars.LOGGER.info("[assist] " + String.format(java.util.Locale.ROOT, what, with));
    }

    // ---- cruise control ----

    /** It holds what it's set to with nobody's foot on anything, and lets go when somebody brakes; and comes back to that when it's asked. */
    @GameTest(template = MILE, timeoutTicks = 420)
    public static void cruiseHoldsASpeed(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, 16, MILE_LONG, (x, z) -> asphalt());
        CustomCar car = driven(helper, driver, CarType.MIDSIZE_FRAME, 8.0, 5.0, 0.0F, "cruise_stalk");
        Cruise cruise = car.assists().cruise();
        double[] set = new double[2];
        int[] stage = {0, 0};
        every(helper, done, 400, "it got through all of it", tick -> {
            pedals(car, stage[0] == 0, stage[0] == 2);
            if (tick % 10 == 0) {
                trace("cruise %d stage %d speed %.3f set %.3f %s", tick, stage[0], car.speedNow(), cruise.setTo(), at(helper, car));
            }
            stage[1]++;
            if (stage[0] == 0 && car.speedNow() > 0.42) {
                cruise.tap();
                check(helper, cruise.isHolding() && notes(car).contains(Note.CRUISE_SET), "it's set");
                set[0] = cruise.setTo();
                stage[0] = 1;
                stage[1] = 0;
            } else if (stage[0] == 1) {
                check(helper, cruise.isHolding(), "it's still holding");
                if (stage[1] > 10) {
                    check(helper, Math.abs(car.speedNow() - set[0]) < 0.012, "holding " + set[0] + " it goes " + car.speedNow());
                }
                if (stage[1] == 70) {
                    stage[0] = 2;
                    stage[1] = 0;
                }
            } else if (stage[0] == 2 && stage[1] == 5) {
                check(helper, !cruise.isHolding() && notes(car).contains(Note.CRUISE_OFF), "braking lets go of it");
                check(helper, car.speedNow() < set[0] - 0.1, "and slows it down: " + car.speedNow());
                pedals(car, false, false);
                cruise.tap();
                check(helper, cruise.isHolding() && Math.abs(cruise.setTo() - set[0]) < 1.0E-6 && notes(car).contains(Note.CRUISE_RESUMED), "and then it's back on at the same");
                stage[0] = 3;
                stage[1] = 0;
            } else if (stage[0] == 3 && Math.abs(car.speedNow() - set[0]) < 0.012) {
                cruise.turn(-5.0 / 44.7387);
                check(helper, cruise.setTo() < set[0] && set[0] - cruise.setTo() < 5.1 / 44.7387, "a notch down: " + cruise.setTo());
                set[0] = cruise.setTo();
                stage[0] = 4;
                stage[1] = 0;
            } else if (stage[0] == 4 && stage[1] == 40) {
                check(helper, Math.abs(car.speedNow() - set[0]) < 0.012, "and it goes that: " + car.speedNow());
                return true;
            }
            return false;
        });
    }

    /** With the best radar it stops behind a car that's standing there, and goes on again once that's gone; and with the plainer one it says so and lets go. */
    @GameTest(template = MILE, timeoutTicks = 620)
    public static void cruiseStopsAndGoes(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, 16, MILE_LONG, (x, z) -> asphalt());
        CustomCar ahead = parked(helper, CarType.VAN_FRAME, 8.4, 92.0, 0.0F);
        CustomCar car = driven(helper, driver, CarType.MIDSIZE_FRAME, 8.0, 5.0, 0.0F, "cruise_radar_long");
        Cruise cruise = car.assists().cruise();
        int[] stage = {0, 0};
        every(helper, done, 600, "it got through all of it", tick -> {
            pedals(car, stage[0] == 0, false);
            double gap = ahead.getZ() - ahead.length() / 2.0 - car.getZ() - car.length() / 2.0;
            if (tick % 10 == 0) {
                trace("stop %d stage %d speed %.3f gap %.2f lead %.1f %s", tick, stage[0], car.speedNow(), gap, cruise.lead() == null ? -1.0 : cruise.lead().gap(), at(helper, car));
            }
            stage[1]++;
            check(helper, !ahead.isRemoved() && gap < 1.0 == false || ahead.isRemoved(), "it never gets closer than a block: " + gap);
            if (stage[0] == 0 && car.speedNow() > 0.6) {
                cruise.tap();
                stage[0] = 1;
            } else if (stage[0] == 1 && car.speedNow() < 0.002) {
                check(helper, cruise.isHolding(), "it's still on");
                check(helper, gap > 1.4 && gap < 4.5, "it stopped behind it: " + gap);
                stage[0] = 2;
                stage[1] = 0;
            } else if (stage[0] == 2 && stage[1] == 30) {
                check(helper, car.speedNow() < 0.002, "and it stays there: " + car.speedNow());
                ahead.discard();
                stage[0] = 3;
                stage[1] = 0;
            } else if (stage[0] == 3 && car.speedNow() > 0.3) {
                return true;
            }
            return false;
        });
    }

    // ---- lane keeping ----

    /** Down a road as the paver lays it, round a bend and out the other end, with nobody's hands on the wheel: in the middle of its own lane all the way. */
    @GameTest(template = LOT, timeoutTicks = 420)
    public static void laneKeepingTakesTheBend(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        bend(helper, driver, 9, 12.0, 17.8);
        CustomCar car = driven(helper, driver, CarType.SPORT_FRAME, 8.9, 3.0, 4.0F, "lane_keeping", "cruise_stalk");
        double[] worst = {0.0};
        every(helper, done, 400, "it got to the end", tick -> {
            pedals(car, car.speedNow() < 0.45 && !car.assists().cruise().isHolding(), false);
            if (car.speedNow() >= 0.42 && !car.assists().cruise().isHolding()) {
                car.assists().cruise().tap();
            }
            Lane lane = car.assists().lanes().lane();
            Vec3 at = helper.relativeVec(car.position());
            if (tick % 10 == 0) {
                trace("bend %d speed %.3f %s %s left %.2f right %.2f aim %s", tick, car.speedNow(), at(helper, car), car.assists().lanes().doing(), lane == null ? -1.0 : lane.toLeft, lane == null ? -1.0 : lane.toRight,
                        lane == null ? "-" : helper.relativeVec(lane.ahead(5.0)));
            }
            if (tick > 40) {
                worst[0] = Math.max(worst[0], astray(at, 17.8, 30.5, 2.0));
            }
            if (at.x > 36.0) {
                check(helper, Math.abs(net.minecraft.util.Mth.wrapDegrees(car.getYRot() + 90.0F)) < 6.0F, "it came out straight: " + car.getYRot());
                check(helper, worst[0] < 0.4, "it stayed in the middle of its lane: " + worst[0]);
                check(helper, !notes(car).contains(Note.LANE_LOST), "it never lost it");
                return true;
            }
            check(helper, at.x > 2.0 && at.z < 46.0, "it's still on the road: " + at(helper, car));
            return false;
        });
    }

    /** A road as the paver lays it: {@code wide} across, {@code on} blocks south, round to the east with a radius of {@code round}, and on to the edge. */
    private static void bend(GameTestHelper helper, ServerPlayer driver, int wide, double on, double round) {
        driver.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> Blocks.STONE.defaultBlockState());
        CarEntity paver = RoadPaverGameTests.paver(helper, driver, 10.5, 1.0, 1.5, 0.0F,
                new PaverSettings(wide, PaverSettings.Center.DASHED, 1, true, PaverSettings.Sides.NONE, 1, 0, PaverSettings.LampSides.BOTH, false, false));
        RoadPaver.toggle(driver, paver);
        RoadPaverGameTests.drive(paver, on, 0.0F);
        int steps = (int) Math.round(round * Math.PI / 2.0 / 0.2);
        RoadPaverGameTests.drive(paver, steps * 0.2, -90.0F / steps);
        RoadPaverGameTests.drive(paver, 33.0 - round, 0.0F);
        paver.discard();
    }

    /** How far {@code at} is from the middle of the right lane of what {@link #bend} makes: that ends up running east along {@code z}, and its lane's {@code over} from the middle. */
    private static double astray(Vec3 at, double round, double z, double over) {
        double x = 10.5 + round;
        double from = z - round;
        return Math.abs(at.z < from ? 10.5 - over - at.x : at.x > x ? z + over - at.z : Math.hypot(at.x - x, at.z - from) - round - over);
    }

    /** Round a tight one on a narrow road, set to go too fast for it: it slows down first, and speeds up again after. */
    @GameTest(template = LOT, timeoutTicks = 420)
    public static void cruiseSlowsForBends(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        bend(helper, driver, 7, 20.0, 9.0);
        CustomCar car = driven(helper, driver, CarType.VAN_FRAME, 9.0, 3.0, 0.0F, "lane_keeping", "cruise_radar_long");
        double[] seen = {0.0, 9.0, 0.0};
        every(helper, done, 400, "it got to the end", tick -> {
            pedals(car, tick < 8, false);
            if (tick == 8) {
                car.assists().cruise().tap();
                for (int i = 0; i < 6; i++) {
                    car.assists().cruise().turn(5.0 / 44.7387);
                }
            }
            Lane lane = car.assists().lanes().lane();
            Vec3 at = helper.relativeVec(car.position());
            if (tick % 10 == 0) {
                trace("tight %d speed %.3f of %.3f %s %s left %.2f right %.2f", tick, car.speedNow(), car.assists().cruise().setTo(), at(helper, car), car.assists().lanes().doing(),
                        lane == null ? -1.0 : lane.toLeft, lane == null ? -1.0 : lane.toRight);
            }
            boolean round = at.z > 21.0 && at.x < 16.0;
            if (tick > 30 && !round && at.x < 12.0) {
                seen[0] = Math.max(seen[0], car.speedNow());
            } else if (round) {
                seen[1] = Math.min(seen[1], car.speedNow());
            }
            if (tick > 30) {
                seen[2] = Math.max(seen[2], astray(at, 9.0, 29.5, 1.5));
            }
            if (at.x > 36.0) {
                check(helper, seen[1] < seen[0] - 0.06, "slower round it (" + seen[1] + ") than up to it (" + seen[0] + ")");
                check(helper, car.speedNow() > seen[1] + 0.05, "and faster again after: " + car.speedNow());
                check(helper, seen[2] < 0.5, "in its own lane: " + seen[2]);
                return true;
            }
            check(helper, at.x > 2.0 && at.z < 46.0, "it's still on the road: " + at(helper, car));
            return false;
        });
    }

    private static void picture(GameTestHelper helper, int y) {
        for (int z = 0; z < LOT_WIDE; z++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < LOT_WIDE; x++) {
                BlockState state = helper.getBlockState(new BlockPos(x, y, z));
                RoadMarking marking = state.hasProperty(Asphalt.MARKING) ? state.getValue(Asphalt.MARKING) : null;
                row.append(marking == null ? state.isAir() ? '.' : '#' : marking == RoadMarking.NONE ? ' ' : marking.name().startsWith("EDGE") ? 'E' : marking.name().startsWith("LANE") ? 'L' : marking == RoadMarking.PARKING ? 'P' : 'C');
            }
            trace("%s", row);
        }
    }

    /** Over a dashed line with the turn signal on: into the next lane, if there's nobody in it. */
    @GameTest(template = MILE, timeoutTicks = 420)
    public static void laneChangesOnTheSignal(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        // Two lanes the same way: an edge line, dashes and an edge line, four apart.
        floor(helper, 16, MILE_LONG, (x, z) -> x < 3 || x > 13 ? Blocks.GRASS_BLOCK.defaultBlockState() : x == 4 || x == 12 ? painted(RoadMarking.EDGE_LINE, Direction.SOUTH)
                : x == 8 ? painted(RoadMarking.LANE_DASHED, Direction.SOUTH) : asphalt());
        CustomCar car = driven(helper, driver, CarType.MIDSIZE_FRAME, 6.9, 5.0, 0.0F, "lane_keeping", "cruise_stalk");
        CustomCar beside = parked(helper, CarType.COMPACT_FRAME, 10.5, 60.0, 0.0F);
        int[] stage = {0, 0};
        every(helper, done, 400, "it got through all of it", tick -> {
            pedals(car, car.speedNow() < 0.45 && !car.assists().cruise().isHolding(), false);
            if (car.speedNow() >= 0.42 && !car.assists().cruise().isHolding()) {
                car.assists().cruise().tap();
            }
            Vec3 at = helper.relativeVec(car.position());
            Lane lane = car.assists().lanes().lane();
            if (tick % 10 == 0) {
                trace("change %d stage %d speed %.3f %s %s left %.2f %s right %.2f %s", tick, stage[0], car.speedNow(), at(helper, car), car.assists().lanes().doing(), lane == null ? -1.0 : lane.toLeft,
                        lane == null ? null : lane.left, lane == null ? -1.0 : lane.toRight, lane == null ? null : lane.right);
            }
            stage[1]++;
            if (stage[0] == 0 && at.z > 40.0) {
                check(helper, Math.abs(at.x - 6.5) < 0.35, "in the middle of the right lane: " + at.x);
                car.setSignal(CarSignals.LEFT);
                stage[0] = 1;
                stage[1] = 0;
            } else if (stage[0] == 1 && at.z > 64.0) {
                check(helper, Math.abs(at.x - 6.5) < 0.35 && notes(car).contains(Note.CANT_CHANGE), "it didn't go over into a parked car: " + at.x);
                stage[0] = 2;
                stage[1] = 0;
            } else if (stage[0] == 2 && notes(car).contains(Note.CHANGED_LANES)) {
                car.setSignal(CarSignals.OFF);
                stage[0] = 3;
                stage[1] = 0;
            } else if (stage[0] == 3 && stage[1] == 40) {
                check(helper, Math.abs(at.x - 10.5) < 0.35, "in the middle of the left one: " + at.x);
                check(helper, Math.abs(car.getYRot()) < 1.5F, "and straight: " + car.getYRot());
                return true;
            }
            return false;
        });
    }

    /** The plain camera leaves the wheel alone, and says so when a side goes over a line without a signal; with one it says nothing. */
    @GameTest(template = MILE, timeoutTicks = 320)
    public static void laneCameraWarns(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, 16, MILE_LONG, (x, z) -> x < 3 || x > 13 ? Blocks.GRASS_BLOCK.defaultBlockState() : x == 4 || x == 12 ? painted(RoadMarking.EDGE_LINE, Direction.SOUTH)
                : x == 8 ? painted(RoadMarking.CENTER_SOLID, Direction.SOUTH) : asphalt());
        CustomCar car = driven(helper, driver, CarType.MIDSIZE_FRAME, 6.5, 5.0, 0.0F, "lane_warning");
        boolean[] told = {false};
        every(helper, done, 300, "it said so", tick -> {
            pedals(car, car.speedNow() < 0.5, false);
            Vec3 at = helper.relativeVec(car.position());
            if (tick == 60) {
                turned(car, -3.0F); // wandering off to the left
            }
            List<Note> notes = notes(car);
            check(helper, tick > 60 || notes.isEmpty(), "it's quiet in its lane: " + notes);
            if (!notes.isEmpty()) {
                check(helper, notes.equals(List.of(Note.CROSSED_LEFT)), "which side: " + notes);
                check(helper, at.x > 7.0 && at.x < 8.2, "as its wheels got there: " + at.x);
                check(helper, Math.abs(car.getYRot() + 3.0F) < 0.01F, "and it didn't steer: " + car.getYRot());
                return true;
            }
            return false;
        });
    }

    // ---- parking ----

    /** Presses its key, has it take the space nearest {@code look}, and waits till it's in it: then {@code there}. */
    private static void park(GameTestHelper helper, Runnable done, CustomCar car, Vec3 look, int most, java.util.function.Consumer<Space> there) {
        ParkAssist park = car.assists().park();
        Vec3 point = helper.absoluteVec(look);
        Space[] into = {null};
        every(helper, done, most, "it got parked", tick -> {
            pedals(car, false, false);
            if (tick == 5) {
                park.lookAt(point);
                park.press();
                check(helper, park.doing() == ParkAssist.Doing.LOOKING, "it's looking: " + notes(car));
            } else if (tick == 8) {
                for (Space space : park.spaces()) {
                    trace("space %s %s yaw %.0f %.1f x %.1f", space.kind(), helper.relativeVec(space.at()), space.yaw(), space.length(), space.width());
                }
                check(helper, park.chosen() != null && park.chosen().at().distanceTo(point) < 2.5, "it's found the one looked at: " + (park.chosen() == null ? null : helper.relativeVec(park.chosen().at())));
                into[0] = park.chosen();
                notes(car);
                park.press();
            } else if (tick > 8) {
                List<Note> notes = notes(car);
                if (tick % 20 == 0) {
                    trace("park %d %s %s speed %.3f left %.1f %s", tick, park.doing(), at(helper, car), car.speedNow(), park.left(), notes);
                }
                if (park.route() != null && tick < 40 && park.doing() == ParkAssist.Doing.PARKING && into[0] != null && !told.contains(car.getId())) {
                    told.add(car.getId());
                    trace("route %.1f blocks, %d changes, at tick %d", park.route().length(), park.route().changes(), tick);
                }
                if (notes.contains(Note.PARKED)) {
                    trace("parked at tick %d: %s", tick, at(helper, car));
                    check(helper, car.speedNow() == 0.0 || Math.abs(car.speedNow()) < 0.02, "it's stopped: " + car.speedNow());
                    there.accept(into[0]);
                    return true;
                }
                check(helper, notes.stream().allMatch(note -> note == Note.PARK_STARTED), "it carried on: " + notes);
            }
            return false;
        });
    }

    private static final java.util.Set<Integer> told = new java.util.HashSet<>();

    /** How far {@code car} is from square with {@code yaw}, either way about, in degrees. */
    private static double askew(CustomCar car, float yaw) {
        double off = Math.abs(net.minecraft.util.Mth.wrapDegrees(car.getYRot() - yaw));
        return Math.min(off, 180.0 - off);
    }

    /** A row of spaces with lines between them, with a car in every other one: into the one that's looked at, square and in the middle. */
    @GameTest(template = LOT, timeoutTicks = 900)
    public static void parksBetweenLines(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> z >= 28 && z < 33 && x >= 10 && x <= 30 && (x - 10) % 4 == 0 ? painted(RoadMarking.EDGE_LINE, Direction.SOUTH) : asphalt());
        parked(helper, CarType.PICKUP_FRAME, 12.5, 30.5, 0.0F);
        parked(helper, CarType.MIDSIZE_FRAME, 20.5, 30.5, 180.0F);
        CustomCar car = driven(helper, driver, CarType.MIDSIZE_FRAME, 10.0, 22.0, -90.0F, "park_assist");
        park(helper, done, car, new Vec3(16.5, 1.0, 30.5), 880, space -> {
            Vec3 at = helper.relativeVec(car.position());
            check(helper, space.kind() == Space.Kind.LINES && Math.abs(at.x - 16.5) < 0.35 && Math.abs(at.z - 30.5) < 0.9, "it's in it: " + at);
            check(helper, askew(car, 0.0F) < 4.0, "square: " + car.getYRot());
        });
    }

    /** Where there's a gap, with no lines and no curb to go by: where others stand in line or in a row, but not next to one that's just been left somewhere, nor on the line between two spaces. */
    @GameTest(template = LOT, timeoutTicks = 60)
    public static void findsGapsBetweenCars(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> z >= 34 && z < 39 && x >= 10 && x <= 30 && (x - 10) % 4 == 0 ? painted(RoadMarking.EDGE_LINE, Direction.SOUTH) : asphalt());
        CustomCar car = driven(helper, driver, CarType.COMPACT_FRAME, 20.0, 22.0, -90.0F, "park_assist");
        CustomCar first = parked(helper, CarType.MIDSIZE_FRAME, 14.0, 18.0, 90.0F);
        CustomCar[] second = {null};
        ParkAssist park = car.assists().park();
        every(helper, done, 50, "it looked", tick -> {
            pedals(car, false, false);
            if (tick == 5) {
                park.press();
                check(helper, park.spaces().stream().noneMatch(space -> space.kind() == Space.Kind.GAP), "nobody's told it that's a place to park: " + park.spaces());
                second[0] = parked(helper, CarType.SPORT_FRAME, 14.0 + first.length() + car.length() + 2.6, 18.0, -90.0F);
            } else if (tick == 20) {
                List<Vec3> gaps = park.spaces().stream().filter(space -> space.kind() == Space.Kind.GAP).map(space -> helper.relativeVec(space.at())).toList();
                double middle = (helper.relativeVec(first.position()).x + helper.relativeVec(second[0].position()).x) / 2.0;
                check(helper, gaps.stream().anyMatch(at -> Math.abs(at.x - middle) < 0.8 && Math.abs(at.z - 18.0) < 0.1), "between the two of them: " + gaps);
                check(helper, gaps.stream().allMatch(at -> Math.abs(at.z - 18.0) < 0.1), "and only in line with them: " + gaps);
                first.setPos(helper.absoluteVec(new Vec3(16.5, 1.0, 36.5)));
                turned(first, 0.0F);
                second[0].setPos(helper.absoluteVec(new Vec3(24.5, 1.0, 36.5)));
                turned(second[0], 180.0F);
                car.setPos(helper.absoluteVec(new Vec3(20.0, 1.0, 30.0)));
            } else if (tick == 40) {
                List<Vec3> spaces = park.spaces().stream().map(space -> helper.relativeVec(space.at())).toList();
                check(helper, spaces.stream().anyMatch(at -> Math.abs(at.x - 20.5) < 0.1), "the one between the lines: " + spaces);
                check(helper, spaces.stream().allMatch(at -> Math.abs((at.x - 12.5) / 4.0 - Math.round((at.x - 12.5) / 4.0)) < 0.13), "and none of them on a line: " + spaces);
                return true;
            }
            return false;
        });
    }

    /** Along a curb, into the gap between two cars: without touching either. */
    @GameTest(template = LOT, timeoutTicks = 900)
    public static void parallelParks(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> asphalt());
        for (int x = 0; x < LOT_WIDE; x++) {
            helper.setBlock(new BlockPos(x, 1, 30), Blocks.SMOOTH_STONE);
        }
        CustomCar car = driven(helper, driver, CarType.MIDSIZE_FRAME, 22.0, 24.5, -90.0F, "park_assist");
        double gap = car.length() + 2.6;
        CustomCar front = parked(helper, CarType.COMPACT_FRAME, 0.0, 28.6, -90.0F);
        CustomCar back = parked(helper, CarType.MIDSIZE_FRAME, 0.0, 28.6, -90.0F);
        double middle = 22.0;
        front.setPos(helper.absoluteVec(new Vec3(middle + gap / 2.0 + front.length() / 2.0, 1.0, 28.6)));
        back.setPos(helper.absoluteVec(new Vec3(middle - gap / 2.0 - back.length() / 2.0, 1.0, 28.6)));
        Vec3 frontAt = front.position();
        Vec3 backAt = back.position();
        trace("gap %.2f for %.2f, between %s and %s", gap, car.length(), at(helper, back), at(helper, front));
        park(helper, done, car, new Vec3(middle, 1.0, 28.6), 880, space -> {
            Vec3 at = helper.relativeVec(car.position());
            check(helper, space.kind() == Space.Kind.GAP && Math.abs(at.x - middle) < 0.9 && Math.abs(at.z - 28.6) < 0.4, "it's in it: " + at);
            check(helper, askew(car, 90.0F) < 4.0, "square: " + car.getYRot());
            check(helper, front.position().distanceTo(frontAt) < 0.01 && back.position().distanceTo(backAt) < 0.01, "and it hasn't moved either of them");
        });
    }

    /** A big van into a space with a P, along the road. And touching anything on the way gives its driver the wheel back. */
    @GameTest(template = LOT, timeoutTicks = 900)
    public static void parksAtTheSign(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> x == 30 && z == 20 ? painted(RoadMarking.PARKING, Direction.EAST) : asphalt());
        CustomCar car = driven(helper, driver, CarType.VAN_FRAME, 18.0, 27.0, 0.0F, "park_valet");
        park(helper, done, car, new Vec3(30.5, 1.0, 20.5), 880, space -> {
            Vec3 at = helper.relativeVec(car.position());
            check(helper, space.kind() == Space.Kind.SIGN && Math.abs(at.x - 30.5) < 0.6 && Math.abs(at.z - 20.5) < 0.35, "it's in it: " + at);
            check(helper, askew(car, 90.0F) < 4.0, "square: " + car.getYRot());
        });
    }

    // ---- coming when it's called ----

    /** Out of a garage, round a wall and across the grass to whoever has its key: and it stops short of them, and turns itself off. */
    @GameTest(template = LOT, timeoutTicks = 900)
    public static void comesWhenItsCalled(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        Runnable done = () -> leave(helper, owner);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> Blocks.GRASS_BLOCK.defaultBlockState());
        for (int y = 1; y <= 3; y++) {
            for (int i = 0; i <= 9; i++) {
                helper.setBlock(new BlockPos(3, y, 3 + i), Blocks.STONE_BRICKS); // three sides of a garage
                helper.setBlock(new BlockPos(9, y, 3 + i), Blocks.STONE_BRICKS);
                if (i < 6) {
                    helper.setBlock(new BlockPos(3 + i, y, 3), Blocks.STONE_BRICKS);
                }
            }
            for (int x = 0; x < 30; x++) { // and a wall across the way
                helper.setBlock(new BlockPos(x, y, 24), Blocks.STONE_BRICKS);
            }
        }
        // Nose in: it has to back out of there.
        CustomCar car = parked(helper, CarType.MIDSIZE_FRAME, 6.5, 6.6, 180.0F, "summon_smart");
        Vec3 stands = helper.absoluteVec(new Vec3(8.5, 1.0, 40.5));
        owner.moveTo(stands);
        check(helper, car.assists().errand().send(owner, Errand.Kind.AHEAD) != null && !car.assists().errand().isOn(), "there's a wall right in front of it");
        String[] said = {null};
        every(helper, done, 880, "it came", tick -> {
            if (tick == 5) {
                said[0] = String.valueOf(car.assists().errand().send(owner, Errand.Kind.COME));
                check(helper, car.assists().errand().isOn() && car.drivesItself() && said[0].contains("come"), "it's on its way: " + said[0]);
            }
            if (tick % 20 == 0) {
                trace("come %d %s speed %.3f flags %d wall %b", tick, at(helper, car), car.speedNow(), car.assistFlags(), car.horizontalCollision);
            }
            if (car.assists().errand().route() != null && !told.contains(car.getId())) {
                told.add(car.getId());
                trace("came by %.1f blocks, %d changes, at tick %d", car.assists().errand().route().length(), car.assists().errand().route().changes(), tick);
            }
            check(helper, tick < 5 || !car.horizontalCollision, "it doesn't hit anything: " + at(helper, car));
            if (tick > 5 && !car.assists().errand().isOn()) {
                double away = car.position().distanceTo(owner.position());
                trace("came in %d ticks, %.2f away", tick, away);
                check(helper, away > 2.0 && away < 6.5, "it stopped by them: " + away);
                check(helper, !car.drivesItself() && Math.abs(car.speedNow()) < 0.02, "and it's off");
                return true;
            }
            return false;
        });
    }

    /** The plain one goes straight on and straight back, waits for whoever's in its way, and doesn't go round corners for anybody. */
    @GameTest(template = LOT, timeoutTicks = 700)
    public static void rollsOutStraight(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        Runnable done = () -> leave(helper, owner);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> asphalt());
        CustomCar car = parked(helper, CarType.COMPACT_FRAME, 20.5, 20.5, 0.0F, "summon_basic");
        Vec3 stands = helper.absoluteVec(new Vec3(26.5, 1.0, 20.5));
        owner.moveTo(stands);
        Vec3 inWay = helper.absoluteVec(new Vec3(20.5, 1.0, 27.0));
        Villager other = EntityType.VILLAGER.create(helper.getLevel()); // (players that aren't really there aren't seen, either)
        other.setNoAi(true);
        other.moveTo(inWay);
        helper.getLevel().addFreshEntity(other);
        int[] stage = {0, 0};
        every(helper, done, 680, "it got through all of it", tick -> {
            Vec3 at = helper.relativeVec(car.position());
            Errand errand = car.assists().errand();
            if (tick % 20 == 0) {
                trace("roll %d stage %d %s speed %.3f flags %d", tick, stage[0], at(helper, car), car.speedNow(), car.assistFlags());
            }
            stage[1]++;
            if (tick == 5) {
                errand.send(owner, Errand.Kind.COME);
                check(helper, !errand.isOn(), "it can't come by itself");
                errand.send(owner, Errand.Kind.AHEAD);
                check(helper, errand.isOn(), "but it can go straight on");
                stage[0] = 1;
                stage[1] = 0;
            } else if (stage[0] == 1 && stage[1] == 150) {
                check(helper, at.z > 21.5 && at.z < 25.5 && errand.isOn() && (car.assistFlags() & 2) != 0, "it's waiting for whoever's there: " + at);
                other.moveTo(inWay.add(8.0, 0.0, 0.0));
                stage[0] = 2;
                stage[1] = 0;
            } else if (stage[0] == 2 && !errand.isOn()) {
                check(helper, Math.abs(at.z - 30.5) < 0.6 && Math.abs(at.x - 20.5) < 0.1, "ten blocks on: " + at);
                errand.send(owner, Errand.Kind.BACK);
                check(helper, errand.isOn(), "and back");
                stage[0] = 3;
                stage[1] = 0;
            } else if (stage[0] == 3 && stage[1] == 30) {
                errand.send(owner, Errand.Kind.BACK);
                check(helper, !errand.isOn(), "the same again stops it");
                check(helper, at.z < 30.0, "it was on its way: " + at);
                return true;
            }
            return false;
        });
    }

    /** Dropped off at the door, it goes and finds itself a space. */
    @GameTest(template = LOT, timeoutTicks = 900)
    public static void valetParks(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        Runnable done = () -> leave(helper, owner);
        floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> z >= 38 && z < 43 && x >= 26 && x <= 42 && (x - 26) % 4 == 0 ? painted(RoadMarking.EDGE_LINE, Direction.SOUTH) : asphalt());
        parked(helper, CarType.PICKUP_FRAME, 28.5, 40.5, 0.0F);
        parked(helper, CarType.MIDSIZE_FRAME, 32.5, 40.5, 180.0F);
        CustomCar car = parked(helper, CarType.SPORT_FRAME, 8.0, 8.0, 90.0F, "park_valet");
        Vec3 stands = helper.absoluteVec(new Vec3(8.0, 1.0, 5.0));
        owner.moveTo(stands);
        every(helper, done, 880, "it parked", tick -> {
            if (tick == 5) {
                car.assists().errand().send(owner, Errand.Kind.PARK);
                check(helper, car.assists().errand().isOn(), "it's off to find one");
            }
            if (tick % 20 == 0) {
                trace("valet %d %s speed %.3f flags %d", tick, at(helper, car), car.speedNow(), car.assistFlags());
            }
            if (tick > 5 && !car.assists().errand().isOn()) {
                Vec3 at = helper.relativeVec(car.position());
                check(helper, Math.abs(at.x - 36.5) < 0.4 && Math.abs(at.z - 40.5) < 0.9, "it's in the nearest free one: " + at);
                check(helper, askew(car, 0.0F) < 4.0, "square: " + car.getYRot());
                return true;
            }
            return false;
        });
    }

    // ---- from its key, on its own finished cars, and what's thought of it ----

    /** The key's screen has buttons for what the car can do and no more, they work from as far off as the part does, and the server can say no. */
    @GameTest(template = LOT, timeoutTicks = 60)
    public static void keySendsCars(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        boolean allowed = CarsConfig.get(CarsConfig.SELF_DRIVING);
        run(helper, () -> {
            CarsConfig.SELF_DRIVING.set(allowed);
            leave(helper, owner);
        }, () -> {
            floor(helper, LOT_WIDE, LOT_WIDE, (x, z) -> asphalt());
            CustomCar smart = parked(helper, CarType.VAN_FRAME, 12.5, 20.5, 0.0F, "summon_smart");
            CustomCar plain = parked(helper, CarType.COMPACT_FRAME, 30.5, 20.5, 0.0F, "summon_basic");
            CustomCar none = parked(helper, CarType.COMPACT_FRAME, 40.5, 20.5, 0.0F);
            smart.setOwner(owner);
            plain.setOwner(owner);
            none.setOwner(owner);
            owner.moveTo(helper.absoluteVec(new Vec3(20.5, 1.0, 20.5)));
            ItemStack key = SecurityGameTests.owned(smart, owner);
            FobPayload state = Fob.state(owner, InteractionHand.MAIN_HAND, key, smart, false);
            check(helper, state.is(FobPayload.COMES) && state.is(FobPayload.ROLLS) && state.is(FobPayload.CAN_SEND) && !state.is(FobPayload.PARKS) && !state.is(FobPayload.SENT), "it can be called over: " + state.flags());
            state = Fob.state(owner, InteractionHand.MAIN_HAND, key, plain, false);
            check(helper, !state.is(FobPayload.COMES) && state.is(FobPayload.ROLLS), "it only rolls: " + state.flags());
            state = Fob.state(owner, InteractionHand.MAIN_HAND, key, none, false);
            check(helper, !state.is(FobPayload.COMES) && !state.is(FobPayload.ROLLS) && !state.is(FobPayload.CAN_SEND), "it does neither: " + state.flags());
            check(helper, Fob.act(owner, none, SecurityPayload.COME, 0) != null && !none.drivesItself(), "and it stays where it is");
            check(helper, Fob.act(owner, plain, SecurityPayload.COME, 0) != null && !plain.drivesItself(), "rolling isn't coming");
            Fob.act(owner, plain, SecurityPayload.AHEAD, 0);
            Fob.act(owner, smart, SecurityPayload.COME, 0);
            check(helper, plain.drivesItself() && plain.isEngineRunning() && smart.drivesItself(), "off they go");
            state = Fob.state(owner, InteractionHand.MAIN_HAND, key, smart, false);
            check(helper, state.is(FobPayload.SENT) && !state.is(FobPayload.WAITS), "its key says so: " + state.flags());
            Fob.act(owner, plain, SecurityPayload.AHEAD, 0);
            Fob.act(owner, smart, SecurityPayload.COME, 0);
            check(helper, !plain.drivesItself() && !smart.drivesItself(), "and stop again");
            owner.moveTo(helper.absoluteVec(new Vec3(30.5, 1.0, 20.5 + 40.0)));
            Fob.act(owner, plain, SecurityPayload.AHEAD, 0);
            check(helper, !plain.drivesItself(), "40 blocks is too far for that one");
            Fob.act(owner, smart, SecurityPayload.COME, 0);
            check(helper, smart.drivesItself(), "and not for this one");
            Fob.act(owner, smart, SecurityPayload.COME, 0);
            CarsConfig.SELF_DRIVING.set(false);
            Fob.act(owner, smart, SecurityPayload.COME, 0);
            check(helper, !smart.drivesItself() && !Fob.state(owner, InteractionHand.MAIN_HAND, key, smart, false).is(FobPayload.COMES), "not on a server that won't have it");
        });
        CarsConfig.SELF_DRIVING.set(allowed);
        leave(helper, owner);
        helper.succeed();
    }

    /** The finished ones run, and have what they're there to show. */
    @GameTest(template = LOT)
    public static void assistedExamplesWork(GameTestHelper helper) {
        check(helper, Examples.assisted().size() == 3, "three of them");
        for (Examples.Wild example : Examples.assisted()) {
            com.reiko.cars.custom.BuildStats stats = new com.reiko.cars.custom.BuildStats(FrameKind.of(example.type()), example.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), example.id() + " " + stats.problems);
            CustomCar car = CustomCarGameTests.car(helper, example.type());
            car.setBuild(example.build());
            car.setWiring(example.wiring());
            check(helper, car.assists().cruise().kind() >= Cruise.RADAR && car.assists().lanes().kind() > 0 && car.assists().park().kind() > 0, example.id() + " helps");
            car.discard();
        }
        helper.succeed();
    }

    /** What a car's done by itself is heard of, if it has the part that does it. */
    @GameTest(template = LOT)
    public static void assistsAreHeardOf(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar car = parked(helper, CarType.MIDSIZE_FRAME, 20.5, 20.5, 0.0F, "cruise_stalk", "lane_warning", "park_assist");
            car.assists().heard(driver, new AssistPayload(AssistPayload.CRUISED, 900.0F));
            check(helper, !AdvancementGameTests.earned(driver, "set_it_and_forget_it"), "not far enough");
            car.assists().heard(driver, new AssistPayload(AssistPayload.CRUISED, 1000.0F));
            car.assists().heard(driver, new AssistPayload(AssistPayload.FOLLOWED, 1000.0F));
            car.assists().heard(driver, new AssistPayload(AssistPayload.KEPT_LANE, 1000.0F));
            car.assists().heard(driver, new AssistPayload(AssistPayload.PARKED, 1.0F));
            check(helper, AdvancementGameTests.earned(driver, "set_it_and_forget_it") && AdvancementGameTests.earned(driver, "nailed_it"), "it's heard");
            check(helper, !AdvancementGameTests.earned(driver, "after_you") && !AdvancementGameTests.earned(driver, "look_no_hands") && !AdvancementGameTests.earned(driver, "like_a_glove"), "it has no radar, doesn't steer, and had lines");
        });
        leave(helper, driver);
        helper.succeed();
    }
}
