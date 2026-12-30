package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.car;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.drift.DriftScore;
import com.reiko.cars.drift.Drifting;
import com.reiko.cars.drift.Slide;
import com.reiko.cars.registry.ModStats;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Drifting: how a car slides, what breaks it loose, and what it scores. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class DriftGameTests {
    private static final String EMPTY = "empty";

    private DriftGameTests() {
    }

    // ---- sliding, by itself ----

    /** A car about as quick as the sports car, let go of the road at {@code speed} going south. */
    private static final class Sliding {
        final Slide slide = new Slide();
        final Slide.Drive drive;
        float yaw;
        double vx;
        double vz;
        double steer;
        /** The furthest round it's been either way. */
        double left;
        double right;

        Sliding(Slide.Drive drive, double speed, double way) {
            this.drive = drive;
            vz = speed;
            steer = way;
            slide.breakLoose(way * rate() * Slide.YANK * 0.8);
        }

        double pace() {
            return Math.hypot(vx, vz);
        }

        private double rate() {
            return 4.5 * Math.min(1.0, pace() / 0.15) * (1.0 - 0.35 * Math.min(1.0, pace() / 1.3));
        }

        Sliding go(int ticks, double wheel, boolean gas, boolean handbrake) {
            for (int i = 0; i < ticks && slide.isLoose(); i++) {
                steer += (wheel - steer) * 0.3;
                slide.tick(yaw, vx, vz, drive, new Slide.Forces(steer, rate(), 0.036, gas ? Slide.pull(0.02, pace() / 1.3) : 0.0, handbrake ? 0.010 : gas ? 0.0 : 0.004,
                        gas, handbrake));
                yaw = slide.yaw();
                vx = slide.vx();
                vz = slide.vz();
                left = Math.max(left, slide.angle());
                right = Math.min(right, slide.angle());
            }
            return this;
        }
    }

    @GameTest(template = EMPTY)
    public static void theHandbrakeSwingsTheBackOut(GameTestHelper helper) {
        for (Slide.Drive drive : Slide.Drive.values()) {
            Sliding car = new Sliding(drive, 0.9, 1.0).go(8, 1.0, false, true).go(40, 1.0, true, false);
            double least = drive == Slide.Drive.REAR ? 35.0 : drive == Slide.Drive.FRONT ? 10.0 : 20.0;
            double most = drive == Slide.Drive.REAR ? 65.0 : drive == Slide.Drive.FRONT ? 45.0 : 50.0;
            check(helper, car.left > least && car.left < most, drive + " slides at " + car.left + " degrees");
            check(helper, car.pace() > 0.3 && car.pace() < 1.3, drive + " keeps going: " + car.pace());
            // The other way's the same.
            Sliding other = new Sliding(drive, 0.9, -1.0).go(8, -1.0, false, true).go(40, -1.0, true, false);
            check(helper, Math.abs(other.right + car.left) < 1.0E-3 && Math.abs(other.pace() - car.pace()) < 1.0E-6, drive + " the other way: " + other.right);
            // Let go of everything and it comes back into line.
            car.go(60, 0.0, false, false);
            check(helper, !car.slide.isLoose(), drive + " straightens out, from " + car.slide.angle());
        }
        helper.succeed();
    }

    /** The back wheels hold a slide with the gas down; the front ones pull the car straight. */
    @GameTest(template = EMPTY)
    public static void slidesSwingOverAndSpinOut(GameTestHelper helper) {
        Sliding held = new Sliding(Slide.Drive.REAR, 0.8, 1.0).go(8, 1.0, false, true).go(100, 1.0, true, false);
        check(helper, held.slide.isLoose() && held.slide.angle() > 35.0, "held for as long as you like: " + held.slide.angle());
        Sliding pulled = new Sliding(Slide.Drive.FRONT, 0.8, 1.0).go(8, 1.0, false, true).go(100, 0.0, true, false);
        check(helper, !pulled.slide.isLoose(), "pulled straight by its front wheels");
        Sliding swung = new Sliding(Slide.Drive.REAR, 0.8, 1.0).go(8, 1.0, false, true).go(20, 1.0, true, false).go(40, -1.0, true, false);
        check(helper, swung.left > 30.0 && swung.right < -30.0, "from " + swung.left + " to " + swung.right + " and never took hold between");
        Sliding spun = new Sliding(Slide.Drive.REAR, 0.9, 1.0).go(60, 1.0, false, true);
        check(helper, spun.left > Slide.SPUN, "too much handbrake, and round it goes: " + spun.left);
        Sliding bike = new Sliding(Slide.Drive.BIKE, 0.9, 1.0).go(60, 1.0, false, true);
        check(helper, bike.left < 50.0, "a bike never spins: " + bike.left);
        helper.succeed();
    }

    // ---- the score ----

    /** {@code ticks} of going half a block a tick at {@code angle}, bending round by {@code bend} degrees a tick. */
    private static boolean slide(DriftScore score, int ticks, double angle, double bend) {
        boolean ended = false;
        for (int i = 0; i < ticks; i++) {
            ended |= score.tick(0.5, angle, i * bend, true);
        }
        return ended;
    }

    @GameTest(template = EMPTY)
    public static void driftsAddUp(GameTestHelper helper) {
        DriftScore score = new DriftScore();
        check(helper, !slide(score, 50, 5.0, 0.0) && !score.running() && score.pack() == 0L, "just driving is no drift");
        slide(score, 40, 30.0, 0.0);
        int once = score.total();
        check(helper, score.state() == DriftScore.State.DRIFTING && once > 50 && score.multiplier() == 1, "a drift: " + once);
        // Straight over to the other side: twice as much, all of it.
        slide(score, 40, -30.0, 0.0);
        check(helper, score.links() == 1 && score.multiplier() == 2 && score.total() > once * 3, "linked: " + score.total());
        DriftScore.Shown shown = DriftScore.unpack(score.pack());
        check(helper, shown.state() == DriftScore.State.DRIFTING && shown.multiplier() == 2 && Math.abs(shown.total() - score.total()) <= 2, "on the screen: " + shown);
        // A moment's straight running doesn't end it; more does, and it's banked.
        check(helper, !slide(score, DriftScore.MOMENT, 0.0, 0.0) && score.state() == DriftScore.State.BETWEEN, "between two of them");
        slide(score, 5, 30.0, 0.0);
        check(helper, score.links() == 2 && score.state() == DriftScore.State.DRIFTING, "and on");
        int total = score.total();
        check(helper, slide(score, DriftScore.MOMENT + 1, 0.0, 0.0) && !score.running(), "over");
        check(helper, score.last() == DriftScore.State.BANKED && score.lastTotal() == total, "banked: " + score.lastTotal() + " of " + total);
        shown = DriftScore.unpack(score.pack());
        check(helper, shown.state() == DriftScore.State.BANKED && shown.points() == total && shown.run() == 1 && !shown.best(), "and that's on the screen: " + shown);
        // The faster and the further round, the more.
        DriftScore slow = new DriftScore();
        DriftScore fast = new DriftScore();
        DriftScore far = new DriftScore();
        for (int i = 0; i < 50; i++) {
            slow.tick(0.4, 20.0, 0.0, true);
            fast.tick(0.9, 20.0, 0.0, true);
            far.tick(0.4, 45.0, 0.0, true);
        }
        check(helper, fast.total() > slow.total() * 3 && far.total() > slow.total() * 2, "slow " + slow.total() + ", fast " + fast.total() + ", far round " + far.total());
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void driftsAreLostAndRunDry(GameTestHelper helper) {
        DriftScore score = new DriftScore();
        slide(score, 60, 40.0, 0.0);
        check(helper, score.end(DriftScore.State.CRASHED) && score.last() == DriftScore.State.CRASHED && !score.running(), "hit something");
        slide(score, 60, 40.0, 0.0);
        check(helper, slide(score, 1, 130.0, 0.0) && score.last() == DriftScore.State.SPUN, "spun round");
        slide(score, 3, 20.0, 0.0);
        check(helper, !score.end(DriftScore.State.BANKED) && score.last() == DriftScore.State.SPUN, "too little to mention");
        // In the air it doesn't count, and standing still it's soon over.
        slide(score, 60, 40.0, 0.0);
        int before = score.total();
        for (int i = 0; i < 10; i++) {
            score.tick(0.8, 40.0, 0.0, false);
        }
        check(helper, score.total() == before, "nothing for flying");
        boolean ended = false;
        for (int i = 0; i < DriftScore.MOMENT + 10; i++) {
            ended |= score.tick(0.0, 0.0, 0.0, true);
        }
        check(helper, ended && score.last() == DriftScore.State.BANKED, "stopped");
        // Round and round the same way stops paying; swinging over starts it paying again.
        slide(score, 200, 40.0, 5.4);
        int round = score.total();
        slide(score, 200, 40.0, 5.4);
        check(helper, score.total() == round, "nothing more for going round in circles: " + round + ", then " + score.total());
        slide(score, 40, -40.0, -4.0);
        check(helper, score.total() > round * 1.2, "until it swings over: " + score.total());
        helper.succeed();
    }

    // ---- on a car ----

    /** {@code ticks} of {@code car} going south (half a block a tick) with its nose {@code angle} degrees to the left of that. */
    private static void drift(CarEntity car, ServerPlayer driver, int ticks, float angle) {
        for (int i = 0; i < ticks; i++) {
            car.setYRot(-angle);
            car.setOnGround(true);
            Drifting.tick(car, driver, new Vec3(0.0, 0.0, 0.5));
        }
    }

    @GameTest(template = EMPTY)
    public static void theServerKeepsScore(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CarEntity car = car(helper, CarType.SPORTS_CAR);
            drift(car, driver, 40, 0.0F);
            check(helper, car.drift() == 0L, "driving straight");
            drift(car, driver, 60, 35.0F);
            DriftScore.Shown shown = DriftScore.unpack(car.drift());
            check(helper, shown.state() == DriftScore.State.DRIFTING && shown.points() > 100, "sideways: " + shown);
            check(helper, !earned(driver, "sideways") && Drifting.best(driver) == 0, "nothing's banked yet");
            drift(car, driver, 60, -35.0F);
            drift(car, driver, DriftScore.MOMENT + 1, 0.0F);
            shown = DriftScore.unpack(car.drift());
            int best = Drifting.best(driver);
            check(helper, shown.state() == DriftScore.State.BANKED && shown.best() && best == shown.points() && best > 500, "banked, and the best yet: " + shown);
            check(helper, earned(driver, "sideways") && !earned(driver, "drift_king") && !earned(driver, "side_to_side"), "Sideways, and not the rest");
            int far = driver.getStats().getValue(Stats.CUSTOM.get(ModStats.DRIFT_DISTANCE.get()));
            check(helper, Math.abs(far - 6000) < 100, "sixty blocks of it: " + far);
            // A lesser one leaves the best as it was, and so does a crash.
            drift(car, driver, 60, 35.0F);
            drift(car, driver, DriftScore.MOMENT + 1, 0.0F);
            shown = DriftScore.unpack(car.drift());
            check(helper, shown.state() == DriftScore.State.BANKED && !shown.best() && Drifting.best(driver) == best, "a lesser one: " + shown);
            drift(car, driver, 200, 45.0F);
            drift(car, driver, 100, -45.0F);
            Drifting.crashed(car);
            shown = DriftScore.unpack(car.drift());
            check(helper, shown.state() == DriftScore.State.CRASHED && shown.points() > best && Drifting.best(driver) == best, "lost in a crash: " + shown);
            for (int i = 0; i < 6; i++) {
                drift(car, driver, 12, i % 2 == 0 ? 35.0F : -35.0F);
            }
            drift(car, driver, DriftScore.MOMENT + 1, 0.0F);
            check(helper, earned(driver, "side_to_side"), "over five times");
            Drifting.tick(car, null, Vec3.ZERO);
            check(helper, car.drift() == 0L, "nobody's driving");
            car.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** Round and round where it stands with the wheels spinning is doughnuts, and scores nothing as a drift. */
    @GameTest(template = EMPTY)
    public static void doughnutsAreTheirOwnThing(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CarEntity car = car(helper, CarType.CONVERTIBLE);
            for (int turn = 0; turn < 2; turn++) {
                boolean spinning = turn == 1;
                car.setTires(spinning ? CarEntity.TIRES_SPINNING : 0);
                for (int i = 0; i < 125; i++) {
                    car.setYRot(car.getYRot() - 9.0F);
                    car.setOnGround(true);
                    Drifting.tick(car, driver, car.left().scale(-0.2));
                    if (spinning && i == 100) {
                        check(helper, !earned(driver, "doughnuts"), "not three times round yet");
                    }
                }
                check(helper, earned(driver, "doughnuts") == spinning, spinning ? "three times round" : "its wheels aren't spinning");
            }
            check(helper, !earned(driver, "sideways"), "and that's no drift");
            // What a client says its tires are doing is only ever that.
            car.setTires(-1);
            check(helper, car.tires() == (CarEntity.TIRES_LOCKED | CarEntity.TIRES_SPINNING | CarEntity.TIRES_FRONT), "tires: " + car.tires());
            car.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    // ---- which wheels, and the clutch ----

    @GameTest(template = EMPTY)
    public static void customCarsSlideByWhatTheyDrive(GameTestHelper helper) {
        for (CarType type : CarType.values()) {
            check(helper, Drifting.driveOf(type) == Slide.Drive.BIKE == type.isBike(), type.id() + ": " + Drifting.driveOf(type));
        }
        for (CarType type : new CarType[] {CarType.SPORT_FRAME, CarType.CHOPPER_FRAME}) {
            com.reiko.cars.custom.CustomCar car = CustomCarGameTests.car(helper, type);
            car.setBuild(com.reiko.cars.custom.Examples.of(type));
            Slide.Drive drive = car.slideDrive();
            check(helper, type.isBike() ? drive == Slide.Drive.BIKE
                    : drive.front() == car.stats().drives(0) && drive.rear() == car.stats().drives(2) && drive != Slide.Drive.BIKE, type.id() + ": " + drive);
            car.discard();
        }
        helper.succeed();
    }

    /** Dropping the clutch with the revs up kicks the back wheels loose; dropping it without them, or leaving it to the car, doesn't. */
    @GameTest(template = EMPTY)
    public static void aClutchKickBreaksItLoose(GameTestHelper helper) {
        for (Gearbox.Mode mode : new Gearbox.Mode[] {Gearbox.Mode.STICK, Gearbox.Mode.CLUTCH}) {
            for (boolean revved : new boolean[] {true, false}) {
                boolean kicked = kicks(mode, revved);
                check(helper, kicked == (revved && mode == Gearbox.Mode.CLUTCH), mode + (revved ? ", revved" : ", not revved") + (kicked ? " kicks" : " doesn't"));
            }
        }
        helper.succeed();
    }

    /** In third at a middling speed: the clutch in for a moment, and out again with the gas down. */
    private static boolean kicks(Gearbox.Mode mode, boolean revved) {
        DriversSeatGameTests.Drive drive = new DriversSeatGameTests.Drive(5, false, mode);
        DriversSeatGameTests.rolling(drive, 3, 0.5);
        for (int i = 0; i < (revved ? 12 : 1); i++) {
            drive.go(new Gearbox.Feet(true, false, false, true), 1);
        }
        for (int i = 0; i < 4; i++) {
            drive.go(new Gearbox.Feet(true, false, false, false), 1);
            if (drive.box.isKicked()) {
                return true;
            }
        }
        return false;
    }
}
