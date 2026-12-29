package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CustomCarGameTests.car;
import static com.reiko.cars.gametest.MovingPartsGameTests.ready;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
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
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.network.FobPayload;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.security.CarSecurity;
import com.reiko.cars.security.Fob;
import com.reiko.cars.security.Hotwiring;
import com.reiko.cars.security.Incident;
import com.reiko.cars.security.LockPicking;
import com.reiko.cars.security.Theft;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Alarms, immobilizers and remote starters, and what it takes to get round them: picking locks and hotwiring, and who's allowed to. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SecurityGameTests {
    private static final String EMPTY = "empty";
    /** (These change the server's settings while they run, so they're run on their own.) */
    private static final String ALONE = "security";

    private SecurityGameTests() {
    }

    static CustomCar with(GameTestHelper helper, CarType type, String... parts) {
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
        CustomCar car = ready(car(helper, type), build);
        car.setCharge(1.0F);
        car.setFuel(1.0E9);
        return car;
    }

    /** {@code owner}'s, locked, with its key in their hand. */
    static ItemStack owned(CustomCar car, ServerPlayer owner) {
        car.setOwner(owner);
        car.setLockCode(CarKeys.newCode());
        car.setLocked(true);
        ItemStack key = CarKeys.keyFor(car);
        owner.setItemInHand(InteractionHand.MAIN_HAND, key);
        return key;
    }

    private static void beside(CarEntity car, ServerPlayer... players) {
        for (ServerPlayer player : players) {
            player.setGameMode(GameType.SURVIVAL);
            player.moveTo(car.position().add(1.8, 0.0, 0.0));
        }
    }

    private static void tick(CustomCar car, int ticks) {
        for (int i = 0; i < ticks; i++) {
            car.tickCount++;
            car.security().tick();
        }
    }

    /** Pushes every pin just as far as it wants, one after another. */
    private static void pick(ServerPlayer player, LockPicking.Attempt attempt) {
        for (int i = attempt.set(); i < attempt.pins(); i++) {
            attempt.push(attempt.stiff(), attempt.height(attempt.stiff()));
        }
    }

    @GameTest(template = EMPTY, batch = ALONE)
    public static void locksArePicked(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer thief = join(helper);
        Theft.Rule before = CarsConfig.theft();
        run(helper, () -> leave(helper, owner, thief), () -> {
            try {
                CustomCar car = with(helper, CarType.MIDSIZE_FRAME, "dashcam_dual");
                owned(car, owner);
                beside(car, owner, thief);
                thief.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.LOCK_PICKS.get()));
                CarsConfig.CAR_THEFT.set(Theft.Rule.NOBODY);
                car.interact(thief, InteractionHand.MAIN_HAND);
                check(helper, LockPicking.attempt(thief) == null && Theft.refusal(thief, car) != null, "not on this server");
                CarsConfig.CAR_THEFT.set(Theft.Rule.OWNER_ONLINE);
                check(helper, Theft.refusal(thief, car) == null, "its owner's on");
                car.interact(thief, InteractionHand.MAIN_HAND);
                LockPicking.Attempt attempt = LockPicking.attempt(thief);
                check(helper, attempt != null && attempt.pins() == LockPicking.PINS, "an ordinary lock has five pins");
                int stiff = attempt.stiff();
                int other = (stiff + 1) % attempt.pins();
                check(helper, attempt.push(other, attempt.height(other)) == LockPicking.NOTHING && attempt.push(stiff, attempt.height(stiff) - 0.2F) == LockPicking.NOTHING, "the wrong one, and not far enough");
                check(helper, attempt.push(stiff, attempt.height(stiff)) == LockPicking.SET && attempt.set() == 1, "one's set");
                check(helper, attempt.push(attempt.stiff(), attempt.height(attempt.stiff()) + 0.1F) == LockPicking.SLIPPED && attempt.set() == 0, "too far, and the last one drops");
                for (int i = 0; i < 4; i++) {
                    attempt.push(attempt.stiff(), attempt.height(attempt.stiff()));
                }
                check(helper, car.isLocked(), "four of five");
                LockPicking.push(thief, attempt.stiff(), attempt.height(attempt.stiff()));
                check(helper, !car.isLocked() && LockPicking.attempt(thief) == null && earned(thief, "one_is_binding"), "it's open");
                Incident last = car.security().incidents().getLast();
                check(helper, last.kind() == Incident.Kind.PICKED && last.who().equals(thief.getGameProfile().getName()) && earned(owner, "smile"), "and the dashcam saw who did it");
                car.discard();

                CustomCar better = with(helper, CarType.MIDSIZE_FRAME, "locks_deadbolt", "alarm_siren");
                owned(better, owner);
                beside(better, owner, thief);
                LockPicking.Attempt harder = LockPicking.begin(thief, better);
                check(helper, harder.pins() == 7, "seven, in a better one");
                for (int i = 0; i < 6; i++) {
                    harder.push(harder.stiff(), harder.height(harder.stiff()));
                }
                LockPicking.push(thief, harder.stiff(), harder.height(harder.stiff()));
                check(helper, !better.isLocked() && better.alarmOn(), "its alarm knows that wasn't the key");
                better.toggleLock(owner);
                check(helper, !better.alarmOn(), "its owner stops that");
                better.discard();
            } finally {
                CarsConfig.CAR_THEFT.set(before);
            }
        });
        leave(helper, owner, thief);
        helper.succeed();
    }

    private static int wire(CarEntity car, Hotwiring.Wire wire) {
        return Hotwiring.wires(car).indexOf(wire);
    }

    /** Under the dash, two wires touched together; what comes of that is in the car. */
    private static void touch(ServerPlayer player, CarEntity car, Hotwiring.Wire a, Hotwiring.Wire b) {
        Hotwiring.touch(player, wire(car, a), wire(car, b));
        rest(player);
    }

    /** (Nobody can do two things in the same tick; a test does everything in one.) */
    private static void rest(ServerPlayer player) {
        Hotwiring.Attempt attempt = Hotwiring.attempt(player);
        if (attempt != null) {
            attempt.rest();
        }
    }

    @GameTest(template = EMPTY, batch = ALONE)
    public static void carsAreHotwired(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer thief = join(helper);
        Theft.Rule before = CarsConfig.theft();
        run(helper, () -> leave(helper, owner, thief), () -> {
            try {
                CarsConfig.CAR_THEFT.set(Theft.Rule.ANYBODY);
                CustomCar car = with(helper, CarType.MIDSIZE_FRAME);
                ItemStack key = owned(car, owner);
                beside(car, owner, thief);
                car.setLocked(false);
                thief.startRiding(car, true);
                check(helper, !car.keyedIn() && !car.isEngineRunning(), "it wants its key");
                Hotwiring.begin(thief);
                check(helper, Hotwiring.attempt(thief) == null, "with bare hands?");
                thief.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WIRE_STRIPPERS.get()));
                Hotwiring.begin(thief);
                check(helper, Hotwiring.attempt(thief) != null && Hotwiring.attempt(thief).wires().size() == 6 && Hotwiring.wires(car).equals(Hotwiring.wires(car)), "six wires, always the same ones");
                touch(thief, car, Hotwiring.Wire.IGNITION, Hotwiring.Wire.STARTER);
                check(helper, !car.isEngineRunning(), "nothing in those");
                touch(thief, car, Hotwiring.Wire.BATTERY, Hotwiring.Wire.STARTER);
                check(helper, !car.isEngineRunning(), "it turns over");
                touch(thief, car, Hotwiring.Wire.BATTERY, Hotwiring.Wire.GROUND);
                check(helper, !car.isEngineRunning(), "ow"); // (somebody who's only just joined can't be hurt)
                touch(thief, car, Hotwiring.Wire.BATTERY, Hotwiring.Wire.IGNITION);
                check(helper, Hotwiring.attempt(thief).isLive() && !car.isEngineRunning(), "the dash lights up");
                touch(thief, car, Hotwiring.Wire.BATTERY, Hotwiring.Wire.STARTER);
                check(helper, car.isEngineRunning() && car.isHotwired() && car.isStolen() && earned(thief, "just_like_the_movies"), "it runs");
                car.checkKey();
                check(helper, car.isEngineRunning(), "and goes on running");
                thief.stopRiding();
                check(helper, !car.isHotwired() && car.hasWiresOut() && !car.isEngineRunning(), "till they get out");
                thief.startRiding(car, true);
                check(helper, !car.isEngineRunning(), "it's off again");
                Hotwiring.again(thief);
                check(helper, car.isEngineRunning(), "but it's not long till it isn't");
                thief.stopRiding();
                owner.startRiding(car, true);
                check(helper, car.isEngineRunning() && !car.isStolen(), "its owner has the key");
                Hotwiring.tidy(owner);
                check(helper, !car.hasWiresOut(), "and puts it right");
                owner.stopRiding();
                check(helper, CarKeys.fits(key, car.lockCode()), "it's still their key");
                car.discard();

                // A sedan off the lot goes just the same.
                CarEntity sedan = CarGameTests.car(helper, CarType.SEDAN);
                sedan.setOwner(owner);
                sedan.setFuel(100.0);
                thief.startRiding(sedan, true);
                Hotwiring.begin(thief);
                touch(thief, sedan, Hotwiring.Wire.BATTERY, Hotwiring.Wire.IGNITION);
                touch(thief, sedan, Hotwiring.Wire.IGNITION, Hotwiring.Wire.STARTER);
                check(helper, sedan.isEngineRunning(), "a sedan does too");
                thief.stopRiding();
                CarsConfig.CAR_THEFT.set(Theft.Rule.NOBODY);
                thief.startRiding(sedan, true);
                Hotwiring.begin(thief);
                check(helper, Hotwiring.attempt(thief) == null, "where that's allowed");
                sedan.discard();
            } finally {
                CarsConfig.CAR_THEFT.set(before);
            }
        });
        leave(helper, owner, thief);
        helper.succeed();
    }

    @GameTest(template = EMPTY, batch = ALONE)
    public static void immobilizersHelp(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer thief = join(helper);
        Theft.Rule before = CarsConfig.theft();
        boolean keys = CarsConfig.get(CarsConfig.REQUIRE_KEYS);
        run(helper, () -> leave(helper, owner, thief), () -> {
            try {
                CarsConfig.CAR_THEFT.set(Theft.Rule.ANYBODY);
                CarsConfig.REQUIRE_KEYS.set(false);
                thief.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WIRE_STRIPPERS.get()));

                CustomCar plain = with(helper, CarType.MIDSIZE_FRAME);
                owned(plain, owner);
                plain.setLocked(false);
                beside(plain, owner, thief);
                thief.startRiding(plain, true);
                check(helper, plain.isEngineRunning(), "nothing wants keys here");
                plain.discard();

                CustomCar chip = with(helper, CarType.MIDSIZE_FRAME, "immobilizer_chip");
                ItemStack key = owned(chip, owner);
                chip.setLocked(false);
                beside(chip, owner, thief);
                thief.startRiding(chip, true);
                check(helper, !chip.isEngineRunning(), "but this does");
                Hotwiring.begin(thief);
                check(helper, Hotwiring.attempt(thief).wires().size() == 8, "with two more wires");
                touch(thief, chip, Hotwiring.Wire.BATTERY, Hotwiring.Wire.IGNITION);
                touch(thief, chip, Hotwiring.Wire.BATTERY, Hotwiring.Wire.STARTER);
                check(helper, !chip.isEngineRunning(), "it dies");
                touch(thief, chip, Hotwiring.Wire.BATTERY, Hotwiring.Wire.CHIP_IN);
                check(helper, chip.alarmOn(), "that sets it off");
                touch(thief, chip, Hotwiring.Wire.CHIP_OUT, Hotwiring.Wire.CHIP_IN);
                touch(thief, chip, Hotwiring.Wire.BATTERY, Hotwiring.Wire.STARTER);
                check(helper, chip.isEngineRunning(), "till it's got round");
                thief.stopRiding();
                owner.startRiding(chip, true);
                check(helper, chip.isEngineRunning(), "its own key does it");
                owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                chip.checkKey();
                check(helper, !chip.isEngineRunning(), "and even its owner needs that");
                owner.stopRiding();
                chip.discard();

                CustomCar killed = with(helper, CarType.MIDSIZE_FRAME, "immobilizer_switch");
                owned(killed, owner);
                killed.setLocked(false);
                beside(killed, owner, thief);
                killed.security().hide(4);
                owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                owner.startRiding(killed, true);
                check(helper, killed.isEngineRunning(), "its owner knows where the switch is");
                owner.stopRiding();
                thief.startRiding(killed, true);
                Hotwiring.begin(thief);
                touch(thief, killed, Hotwiring.Wire.BATTERY, Hotwiring.Wire.IGNITION);
                touch(thief, killed, Hotwiring.Wire.BATTERY, Hotwiring.Wire.STARTER);
                check(helper, !killed.isEngineRunning(), "no spark");
                Hotwiring.search(thief, 1);
                rest(thief);
                check(helper, !Hotwiring.attempt(thief).isFound(), "not there");
                Hotwiring.search(thief, 4);
                rest(thief);
                touch(thief, killed, Hotwiring.Wire.BATTERY, Hotwiring.Wire.STARTER);
                check(helper, killed.isEngineRunning(), "there");
                killed.discard();

                CustomCar tracked = with(helper, CarType.MIDSIZE_FRAME, "immobilizer_tracker");
                key = owned(tracked, owner);
                tracked.setLocked(false);
                CarsConfig.REQUIRE_KEYS.set(true);
                beside(tracked, thief);
                owner.moveTo(tracked.position().add(0.0, 200.0, 0.0));
                thief.startRiding(tracked, true);
                Hotwiring.begin(thief);
                touch(thief, tracked, Hotwiring.Wire.BATTERY, Hotwiring.Wire.IGNITION);
                touch(thief, tracked, Hotwiring.Wire.BATTERY, Hotwiring.Wire.STARTER);
                check(helper, tracked.isEngineRunning(), "off they go");
                FobPayload fob = Fob.state(owner, InteractionHand.MAIN_HAND, key, tracked, true);
                check(helper, fob.is(FobPayload.FOUND) && fob.is(FobPayload.TRACKER) && fob.is(FobPayload.STOLEN) && !fob.is(FobPayload.IN_REACH), "its owner can see that from anywhere");
                Fob.act(owner, tracked, SecurityPayload.CUT, 1);
                check(helper, !tracked.isEngineRunning() && tracked.security().isCut() && earned(owner, "not_so_fast"), "and stop it");
                CompoundTag saved = new CompoundTag();
                tracked.saveWithoutId(saved);
                Fob.act(owner, tracked, SecurityPayload.CUT, 0);
                check(helper, tracked.isEngineRunning(), "and let it go again");
                thief.stopRiding();
                tracked.load(saved);
                check(helper, tracked.security().isCut() && tracked.hasWiresOut() && tracked.isStolen(), "it's all kept");
                tracked.discard();
            } finally {
                CarsConfig.CAR_THEFT.set(before);
                CarsConfig.REQUIRE_KEYS.set(keys);
            }
        });
        leave(helper, owner, thief);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void startsFromItsKey(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, owner, stranger), () -> {
            CustomCar car = with(helper, CarType.MIDSIZE_FRAME, "remote_start");
            owned(car, owner);
            beside(car, owner, stranger);
            owner.moveTo(car.position().add(0.0, 60.0, 0.0));
            check(helper, Fob.act(owner, car, SecurityPayload.START, 0) != null && !car.isEngineRunning(), "too far off");
            owner.moveTo(car.position().add(0.0, 40.0, 0.0));
            check(helper, Fob.act(owner, car, SecurityPayload.START, 0) == null && car.isEngineRunning() && car.isRunningAlone() && earned(owner, "warming_up"), "nearer, it starts");
            double fuel = car.fuel();
            tick(car, 200);
            check(helper, car.isEngineRunning() && (car.isElectric() || car.fuel() < fuel || CarsConfig.get(CarsConfig.IDLE_FUEL_USE) == 0.0), "ticking over");
            tick(car, 4 * 1200);
            check(helper, !car.isEngineRunning(), "for four minutes");
            Fob.act(owner, car, SecurityPayload.START, 0);
            car.setLocked(false);
            stranger.startRiding(car, true);
            tick(car, 1);
            check(helper, !car.isEngineRunning(), "it's no good to somebody with no key");
            stranger.stopRiding();
            Fob.act(owner, car, SecurityPayload.START, 0);
            owner.startRiding(car, true);
            tick(car, 1);
            check(helper, car.isEngineRunning() && !car.isRunningAlone(), "and whoever has it takes over");
            owner.stopRiding();
            Fob.act(owner, car, SecurityPayload.START, 0);
            Fob.act(owner, car, SecurityPayload.START, 0);
            check(helper, !car.isEngineRunning(), "again stops it");
            car.discard();

            CustomCar without = with(helper, CarType.MIDSIZE_FRAME);
            owned(without, owner);
            beside(without, owner);
            check(helper, Fob.act(owner, without, SecurityPayload.START, 0) != null, "it takes a remote starter");
            check(helper, Fob.act(owner, without, SecurityPayload.LOCK, 0) == null && !without.isLocked(), "any key locks and unlocks");
            Fob.act(owner, without, SecurityPayload.PANIC, 0);
            check(helper, without.alarmOn(), "and sets its alarm off");
            com.reiko.cars.car.CarSignals.serverTick(without);
            check(helper, without.alarmOn(), "though it isn't locked");
            Fob.act(owner, without, SecurityPayload.PANIC, 0);
            check(helper, !without.alarmOn(), "and stops it");
            without.discard();
        });
        leave(helper, owner, stranger);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void alarmsNotice(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        helper.getLevel().players().add(stranger); // (one who's joined a test isn't in its world's list of who's there)
        Runnable gone = () -> {
            helper.getLevel().players().remove(stranger);
            leave(helper, owner, stranger);
        };
        run(helper, gone, () -> {
            CustomCar car = with(helper, CarType.MIDSIZE_FRAME, "alarm_talking", "dashcam_front");
            ItemStack key = owned(car, owner);
            beside(car, stranger);
            owner.moveTo(car.position().add(0.0, 80.0, 0.0));
            CarKeys.fob(owner, key);
            check(helper, !car.isLocked(), "a two-way alarm's key works from farther off");
            CarKeys.fob(owner, key);
            check(helper, car.isLocked() && !car.alarmOn(), "and back");
            tick(car, 70);
            check(helper, !car.alarmOn() && car.security().incidents().size() == 1 && car.security().incidents().getFirst().kind() == Incident.Kind.LINGERED, "it only says something, at first");
            tick(car, 120);
            check(helper, car.alarmOn(), "then it's had enough");
            com.reiko.cars.car.CarSignals.silenceAlarm(car);
            car.security().forget();
            // In front of it, its dashcam knows who it was; behind it, only that there was somebody.
            stranger.moveTo(car.position().subtract(car.forward().scale(3.0)));
            car.hurt(car.damageSources().playerAttack(stranger), 1.0F);
            stranger.moveTo(car.position().add(car.forward().scale(3.0)));
            car.interact(stranger, InteractionHand.MAIN_HAND);
            List<Incident> seen = car.security().incidents();
            check(helper, seen.size() == 2 && seen.get(0).kind() == Incident.Kind.HIT && seen.get(0).who().isEmpty(), "hit from behind: " + seen);
            check(helper, seen.get(1).kind() == Incident.Kind.TRIED && seen.get(1).who().equals(stranger.getGameProfile().getName()), "tried from in front: " + seen);
            car.discard();

            CustomCar ordinary = with(helper, CarType.MIDSIZE_FRAME);
            key = owned(ordinary, owner);
            owner.moveTo(ordinary.position().add(0.0, 80.0, 0.0));
            CarKeys.fob(owner, key);
            check(helper, ordinary.isLocked(), "other keys don't");
            beside(ordinary, stranger);
            tick(ordinary, 400);
            check(helper, !ordinary.alarmOn() && ordinary.security().incidents().isEmpty(), "and others don't mind who stands there");
            ordinary.discard();
        });
        gone.run();
        helper.succeed();
    }
}
