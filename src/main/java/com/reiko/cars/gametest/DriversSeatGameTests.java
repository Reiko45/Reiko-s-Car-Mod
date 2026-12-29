package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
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
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Stance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a custom car's driver does besides steer: shifting a manual gearbox, clean and otherwise; and raising, dropping, leaning and
 * bouncing a car on air suspension or hydraulics.
 */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class DriversSeatGameTests {
    private static final String EMPTY = "empty";

    private DriversSeatGameTests() {
    }

    // ---- a gearbox by itself ----

    /** An ordinary car with an ordinary engine, that makes most of its power a little under its redline and half of it in the middle. */
    private static final Gearbox.Car CAR = new Gearbox.Car(0.0126, 0.04, 0.9, 1.0, 1.3, 2.1, 0.12, 1.0, revs -> Math.min(1.0, 1.25 * revs * (1.0 - 0.6 * Math.max(0.0, revs - 0.7))));
    private static final Gearbox.Feet GAS = new Gearbox.Feet(true, false, false, false);
    private static final Gearbox.Feet COASTING = new Gearbox.Feet(false, false, false, false);
    private static final Gearbox.Feet CLUTCH = new Gearbox.Feet(false, false, false, true);
    private static final Gearbox.Feet GAS_AND_CLUTCH = new Gearbox.Feet(true, false, false, true);

    /** A gearbox and how fast its car's going. */
    static final class Drive {
        final Gearbox box = new Gearbox();
        double speed;
        int ticks;
        final List<Gearbox.Event> events = new ArrayList<>();

        Drive(int gears, boolean sequential, Gearbox.Mode mode) {
            box.fit(gears, sequential, 0.0);
            box.use(mode, 0.0, CAR.topGear());
        }

        Drive go(Gearbox.Feet feet, int times) {
            for (int i = 0; i < times; i++) {
                speed = box.drive(speed, feet, CAR, true);
                ticks++;
                for (Gearbox.Event event = box.nextEvent(); event != null; event = box.nextEvent()) {
                    events.add(event);
                }
            }
            return this;
        }

        Drive shift(boolean up) {
            box.shift(up, speed, CAR.topGear(), 0.5);
            return this;
        }

        boolean saw(Gearbox.Event event) {
            return events.contains(event);
        }

        /** Flat out from a standstill, shifting up at {@code revs}: how long it takes to get to nine tenths of its top speed. */
        int race(double revs) {
            boolean clutch = box.mode() == Gearbox.Mode.CLUTCH;
            go(CLUTCH, 3).shift(true);
            while (clutch && box.revs() < 0.6) {
                go(GAS_AND_CLUTCH, 1);
            }
            ticks = 0;
            while (speed < CAR.top() * 0.9 && ticks < 2000) {
                if (box.gear() < box.gears() && speed >= box.speedIn(box.gear(), CAR.topGear()) * revs) {
                    go(clutch && !box.isSequential() ? GAS_AND_CLUTCH : GAS, 3).shift(true).go(clutch && !box.isSequential() ? GAS_AND_CLUTCH : GAS, 1).go(GAS, 4);
                }
                go(GAS, 1);
            }
            return ticks;
        }
    }

    /** Gets {@code drive} going in {@code gear}, at {@code revs} of what the engine can do in it. */
    static void rolling(Drive drive, int gear, double revs) {
        for (int i = 0; i < 10 && drive.box.gear() < gear; i++) {
            drive.go(CLUTCH, 3).shift(true).go(CLUTCH, 1);
            drive.speed = drive.box.speedIn(drive.box.gear(), CAR.topGear()) * revs;
        }
        drive.go(CLUTCH, 1);
        drive.speed = drive.box.speedIn(gear, CAR.topGear()) * revs;
        drive.go(GAS, 5);
    }

    @GameTest(template = EMPTY)
    public static void gearsTakeTheClutch(GameTestHelper helper) {
        Drive drive = new Drive(5, false, Gearbox.Mode.CLUTCH);
        drive.shift(true).go(COASTING, 1);
        check(helper, drive.box.gear() == 0 && drive.saw(Gearbox.Event.GROUND), "no clutch, no first gear");
        drive.go(GAS, 20);
        check(helper, drive.speed == 0.0 && drive.box.revs() > 0.8, "it revs in neutral, and goes nowhere: " + drive.box.revs());
        drive.go(CLUTCH, 3).shift(true).go(GAS_AND_CLUTCH, 5);
        check(helper, drive.box.gear() == 1 && drive.speed == 0.0, "first gear, and the clutch still in");
        drive.go(GAS, 30);
        check(helper, drive.speed > 0.15, "off it goes: " + drive.speed);
        check(helper, Math.abs(drive.box.revs() - drive.speed / drive.box.speedIn(1, CAR.topGear())) < 0.05, "the engine turns with the wheels");

        // A missed shift: it's in neither gear until it's done again, properly.
        double before = drive.speed;
        drive.events.clear();
        drive.shift(true).go(GAS, 1);
        check(helper, drive.box.gear() == 0 && drive.saw(Gearbox.Event.GROUND), "a missed shift");
        drive.go(GAS, 10);
        check(helper, drive.speed < before, "nothing drives it between gears");
        drive.go(GAS_AND_CLUTCH, 3).shift(true).go(GAS, 10);
        check(helper, drive.box.gear() == 2 && drive.box.isJoined(), "second, this time: " + drive.box.gear());
        drive.go(CLUTCH, 3).shift(false).go(COASTING, 1);
        check(helper, drive.box.gear() == 1, "and down again");

        // Stopped in gear, it stalls; and starts again with the clutch in.
        drive.speed = 0.0;
        drive.events.clear();
        drive.go(COASTING, 40);
        check(helper, drive.box.isStalled() && drive.saw(Gearbox.Event.STALLED) && drive.box.revs() < 0.05, "stalled");
        drive.go(GAS, 30);
        check(helper, drive.box.isStalled(), "it won't start in gear");
        drive.go(GAS_AND_CLUTCH, 20);
        check(helper, !drive.box.isStalled() && drive.saw(Gearbox.Event.CRANKED), "the starter");

        // Reverse is below neutral, and only from a stop.
        drive.go(CLUTCH, 3).shift(false).shift(false);
        check(helper, drive.box.gear() == -1, "reverse: " + drive.box.gear());
        drive.go(GAS, 30);
        check(helper, drive.speed < -0.05, "backwards: " + drive.speed);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void tooLowAGearHurts(GameTestHelper helper) {
        Drive drive = new Drive(5, false, Gearbox.Mode.CLUTCH);
        drive.speed = 0.85;
        drive.box.fit(5, false, 0.0);
        drive.go(CLUTCH, 3);
        while (drive.box.gear() != 1) {
            drive.shift(true).go(CLUTCH, 1);
        }
        check(helper, !drive.saw(Gearbox.Event.OVER_REVVED), "nothing happens until the clutch comes out");
        drive.go(COASTING, 6);
        check(helper, drive.saw(Gearbox.Event.OVER_REVVED) && drive.box.overRev() > Gearbox.WRECKS, "a money shift: " + drive.box.overRev());

        // Without a clutch to work, the gearbox won't let you; nor does it ever stall or miss.
        Drive easy = new Drive(5, false, Gearbox.Mode.STICK);
        easy.shift(true).go(GAS, 200);
        check(helper, easy.box.gear() == 1 && easy.speed < easy.box.speedIn(1, CAR.topGear()) * 1.02, "it runs out of revs in first: " + easy.speed);
        easy.shift(true).go(GAS, 40).shift(true).go(GAS, 60);
        check(helper, easy.box.gear() == 3, "third");
        easy.shift(false).shift(false).go(COASTING, 1);
        check(helper, easy.box.gear() >= 2 && easy.saw(Gearbox.Event.REFUSED), "not into first at that speed");
        easy.go(new Gearbox.Feet(false, true, false, false), 100);
        check(helper, easy.speed == 0.0 && !easy.box.isStalled() && !easy.saw(Gearbox.Event.GROUND) && !easy.saw(Gearbox.Event.OVER_REVVED), "stopped, and still running");

        // A sequential box needs no clutch on the move.
        Drive race = new Drive(6, true, Gearbox.Mode.CLUTCH);
        race.go(CLUTCH, 3).shift(true).go(GAS, 40).shift(true).go(GAS, 10);
        check(helper, race.box.gear() == 2 && !race.saw(Gearbox.Event.GROUND), "straight up into second");
        // A worn-out box doesn't always go in.
        Drive worn = new Drive(4, false, Gearbox.Mode.CLUTCH);
        worn.box.fit(4, false, 0.1);
        worn.go(CLUTCH, 3);
        worn.box.shift(true, 0.0, CAR.topGear(), 0.05);
        worn.go(CLUTCH, 1);
        check(helper, worn.box.gear() == 0 && worn.saw(Gearbox.Event.GROUND), "balky");
        helper.succeed();
    }

    /** Shifting for yourself is worth it done well, and not done badly. */
    @GameTest(template = EMPTY)
    public static void goodDriversBeatTheAutomatic(GameTestHelper helper) {
        int automatic = 0;
        for (double speed = 0.0; speed < CAR.top() * 0.9; automatic++) {
            speed += CAR.pull() * (1.0 - 0.5 * speed / CAR.top());
        }
        int good = new Drive(5, false, Gearbox.Mode.CLUTCH).race(0.95);
        int lazy = new Drive(5, false, Gearbox.Mode.CLUTCH).race(0.55);
        int stick = new Drive(5, false, Gearbox.Mode.STICK).race(0.95);
        check(helper, good < automatic && good > automatic * 0.7, "shifting well: " + good + " ticks against " + automatic);
        check(helper, lazy > automatic * 1.1, "shifting early: " + lazy + " ticks against " + automatic);
        check(helper, stick < automatic * 1.15 && stick > automatic * 0.8, "with the clutch done for you: " + stick + " ticks against " + automatic);
        helper.succeed();
    }

    /** What the server makes of a driver's shifting: what everyone else sees, and what it does to the engine. */
    @GameTest(template = EMPTY)
    public static void shiftingReachesTheServer(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = car(helper, player, CarType.MIDSIZE_FRAME, build -> build.with(PartSlot.TRANSMISSION, Fitted.tight(CustomParts.get("transmission_manual5"))));
            check(helper, car.stats().gears == 5 && !car.stats().sequential && !car.shiftsByHand(), "five gears, shifting themselves");
            Drive drive = new Drive(5, false, Gearbox.Mode.CLUTCH);
            drive.go(CLUTCH, 3).shift(true).go(CLUTCH, 1);
            car.shifted(player, drive.box.pack(), Gearbox.Event.SHIFTED.ordinal(), 0.0F);
            check(helper, car.shiftsByHand() && car.gearbox().gear() == 1 && car.gearbox().isClutchIn() && car.gearbox().mode() == Gearbox.Mode.CLUTCH, "in first");
            // Over-revved while it's going, it wears the engine; standing still, whatever a client says, it doesn't.
            car.tick();
            car.tick();
            car.shifted(player, drive.box.pack(), Gearbox.Event.OVER_REVVED.ordinal(), 1.3F);
            check(helper, car.condition().engine() == 1.0F, "not standing still");
            car.setPos(car.position().add(car.forward().scale(0.8)));
            car.tick();
            car.shifted(player, drive.box.pack(), Gearbox.Event.OVER_REVVED.ordinal(), 1.3F);
            check(helper, car.condition().engine() < 1.0F && car.condition().engine() > 0.9F, "it feels it: " + car.condition().engine());
            // Nonsense off the network is taken for the nearest sense.
            car.shifted(player, -1, 99, Float.NaN);
            car.tick();
            check(helper, car.gearbox().gear() <= 5, "no fifteenth gear");
            car.shifted(player, 0, -1, 0.0F);
            check(helper, !car.shiftsByHand(), "back to shifting itself");
            car.shifted(player, drive.box.pack(), -1, 0.0F);
            player.stopRiding();
            car.tick();
            check(helper, !car.shiftsByHand(), "nobody's shifting it with nobody in it");
            // An automatic can't be shifted, and nor can an electric car.
            car.setBuild(car.build().with(PartSlot.TRANSMISSION, Fitted.tight(CustomParts.get("transmission_auto8"))));
            car.shifted(player, drive.box.pack(), Gearbox.Event.SHIFTED.ordinal(), 0.0F);
            check(helper, !car.shiftsByHand() && car.stats().gears == 0, "an automatic");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    private static CustomCar car(GameTestHelper helper, ServerPlayer player, CarType type, java.util.function.UnaryOperator<Build> change) {
        CustomCar car = CustomCarGameTests.car(helper, type);
        car.setBuild(change.apply(Examples.of(type)));
        car.setOwner(player);
        car.setFuel(1.0E9);
        car.setCharge(1.0F);
        car.setCondition(CarCondition.NEW);
        giveKey(player, car);
        player.startRiding(car, true);
        return car;
    }

    // ---- the suspension ----

    private static final Stance.End PUMPED = new Stance.End(7.0F, 2.5F, true);
    private static final Stance.End AIR = new Stance.End(3.0F, 2.2F, false);

    private static Stance stance(Stance.End end) {
        Stance stance = new Stance();
        stance.fit(FrameKind.of(CarType.CRUISER_FRAME), end, end);
        return stance;
    }

    private static void rest(Stance stance) {
        for (int i = 0; i < 200; i++) {
            stance.tick();
        }
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.05;
    }

    @GameTest(template = EMPTY)
    public static void carsRiseAndFallAndLean(GameTestHelper helper) {
        for (Stance.End end : List.of(PUMPED, AIR)) {
            String what = end.pumped() ? "hydraulics: " : "air: ";
            Stance stance = stance(end);
            rest(stance);
            check(helper, stance.isLevel() && stance.body(1.0F) == null && stance.footing() == 1.0F, what + "level, as any other car");
            stance.raise(100.0F);
            rest(stance);
            check(helper, near(stance.height(), end.reach()) && near(stance.move(0.0F, 0.0F, 0.0F, 1.0F).y, end.reach()), what + "as high as it goes: " + stance.height());
            stance.drop();
            rest(stance);
            check(helper, near(stance.height(), -end.drop()) && near(stance.move(0.0F, 0.0F, 0.0F, 1.0F).y, -end.drop()), what + "on the ground: " + stance.height());
            // Leaning, its corners stay within what the suspension can do.
            stance.level();
            for (int i = 0; i < 60; i++) {
                stance.lean(1.0F, -1.0F);
            }
            rest(stance);
            check(helper, stance.front() > stance.back() && stance.roll() < 0.0F && stance.nose(1.0F) != 0.0F && stance.side(1.0F) != 0.0F, what + "nose up, right side down");
            check(helper, stance.move(-10.0F, 0.0F, 0.0F, 1.0F).y > stance.move(10.0F, 0.0F, 0.0F, 1.0F).y
                    && stance.move(0.0F, 0.0F, -20.0F, 1.0F).y > stance.move(0.0F, 0.0F, 20.0F, 1.0F).y, what + "and that's how it's drawn");
            check(helper, stance.footing() == (end.pumped() ? 0.75F : 1.0F), what + "wheels on the ground: " + stance.footing());
            // One number has all of it.
            Stance other = stance(end);
            other.unpack(stance.pack());
            check(helper, other.pack() == stance.pack() && near(other.front(), stance.front()) && near(other.roll(), stance.roll()), what + "sent and received");
        }
        Stance stock = stance(Stance.End.FIXED);
        stock.raise(5.0F);
        stock.lean(3.0F, 3.0F);
        stock.unpack(0x7F7F7F);
        rest(stock);
        check(helper, !stock.moves() && stock.isLevel() && stock.body(1.0F) == null, "ordinary springs stay put");
        helper.succeed();
    }

    /** Hops go higher the better they're timed, up to a point; and only on hydraulics. */
    @GameTest(template = EMPTY)
    public static void hopsGoHigherInTime(GameTestHelper helper) {
        Stance stance = stance(PUMPED);
        rest(stance);
        double last = 0.0;
        for (int hop = 0; hop < 6; hop++) {
            stance.hop(Stance.ALL, stance.nextHop(hop > 0));
            double top = 0.0;
            int ticks = 0;
            do {
                stance.tick();
                top = Math.max(top, stance.move(0.0F, 0.0F, 0.0F, 1.0F).y);
            } while (!stance.canHop() && ++ticks < 100);
            check(helper, ticks < 100 && top > (hop < 4 ? last + 0.5 : last - 0.5), "hop " + hop + " went up " + top + ", after " + last);
            last = top;
        }
        check(helper, last > 10.0 && last < 24.0, "well off the ground: " + last);
        rest(stance);
        check(helper, stance.isLevel() && !stance.isFlying() && stance.body(1.0F) == null, "and it comes to rest");
        check(helper, stance.nextHop(true) == Stance.HOP, "too late");
        // The front by itself: the back wheels stay down.
        stance.hop(Stance.FRONT, Stance.HARDEST);
        boolean front = false;
        boolean back = false;
        for (int i = 0; i < 40; i++) {
            stance.tick();
            front |= stance.wheelUp(0, 1.0F) > 1.0F && stance.wheelUp(1, 1.0F) > 1.0F;
            back |= stance.wheelUp(2, 1.0F) > 0.0F || stance.wheelUp(3, 1.0F) > 0.0F;
        }
        check(helper, front && !back, "a wheelie of sorts");
        check(helper, !stance(AIR).hops() && !stance(AIR).canHop(), "air's too slow to hop on");
        helper.succeed();
    }

    /** On a car: it's kept with it, everyone in it goes up and down with it, and it takes a battery to work. */
    @GameTest(template = EMPTY)
    public static void hydraulicsWorkOnACar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Fitted hydraulics = Fitted.tight(CustomParts.get("suspension_hydraulic"));
            CustomCar car = car(helper, player, CarType.CRUISER_FRAME, build -> build.with(PartSlot.FRONT_SUSPENSION, hydraulics).with(PartSlot.REAR_SUSPENSION, hydraulics));
            car.tick();
            check(helper, car.canHop() || car.canMoveStance(), "it moves");
            Vec3 seat = car.seatOffset(0);
            Stance up = stance(car.stats().front);
            up.raise(6.0F);
            car.setStance(player, up.pack(), 0);
            check(helper, car.charge() < 1.0F, "that took some battery");
            for (int i = 0; i < 100; i++) {
                car.tick();
            }
            check(helper, near(car.stance().height(), 6.0) && near(car.seatOffset(0).y - seat.y, 6.0 / 16.0), "up, and its driver with it: " + car.seatOffset(0).y + " from " + seat.y);
            CompoundTag saved = new CompoundTag();
            car.saveWithoutId(saved);
            CustomCar loaded = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
            loaded.load(saved);
            loaded.tick();
            check(helper, near(loaded.stance().height(), 6.0), "kept when it's saved: " + loaded.stance().height());
            loaded.discard();
            // A hop, and not another until it's down; and nothing a client says throws it harder than it can go.
            car.setStance(player, 0, Stance.ALL | 1 << 20);
            car.tick();
            check(helper, car.stance().isFlying() && !car.canHop(), "off the ground");
            double top = 0.0;
            for (int i = 0; i < 60; i++) {
                car.tick();
                top = Math.max(top, car.stance().move(0.0F, 0.0F, 0.0F, 1.0F).y);
            }
            check(helper, top < 26.0 && car.stance().isLevel(), "not over the moon: " + top);
            car.setCharge(0.0F);
            car.setStance(player, up.pack(), 0);
            check(helper, car.stance().isLevel() && !car.canMoveStance(), "a flat battery moves nothing");
            car.setCharge(1.0F);
            car.setStance(player, up.pack(), 0);
            // Ordinary springs at one end, or a wheel off, and it doesn't.
            Fitted springs = Fitted.tight(CustomParts.get("suspension_stock"));
            car.setBuild(car.build().with(PartSlot.FRONT_SUSPENSION, springs).with(PartSlot.REAR_SUSPENSION, springs));
            car.tick();
            check(helper, !car.canMoveStance() && car.stance().isLevel(), "springs again, and level");
            car.setBuild(car.build().with(PartSlot.FRONT_SUSPENSION, hydraulics).without(PartSlot.TIRES.get(0)));
            check(helper, !car.stance().moves(), "nor on its jacks");
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Only what's in the wind presses a car onto the road: not what a dyno can turn down. */
    @GameTest(template = EMPTY)
    public static void onlyWingsPressItDown(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.COMPACT_FRAME);
        Build plain = Examples.of(CarType.COMPACT_FRAME).without(PartSlot.SPOILER);
        double before = new BuildStats(frame, plain).downforce;
        for (CustomPart part : CustomParts.ALL) {
            if (part.stat("press") == 0.0F && part.kind() != PartKind.SUSPENSION && PartSlot.of(part.kind()).stream().anyMatch(slot -> !slot.isInside() && frame.has(slot))) {
                PartSlot slot = PartSlot.of(part.kind()).getFirst();
                Build fitted = plain.with(slot, new Fitted(part, Grade.STOCK, part.kind().bolts, part.factoryColor()));
                check(helper, new BuildStats(frame, fitted).downforce <= before + 1.0E-6, part.id() + " presses it down");
            }
        }
        Build winged = plain.with(PartSlot.SPOILER, Fitted.tight(CustomParts.get("spoiler_gt")));
        check(helper, Math.abs(new BuildStats(frame, winged).downforce - before - 0.09) < 1.0E-4, "a wing does");
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                check(helper, new BuildStats(FrameKind.of(type), Examples.of(type)).downforce < 0.5, type.id() + " holds the road as well as a car can");
            }
        }
        helper.succeed();
    }
}
