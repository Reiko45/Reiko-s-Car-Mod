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
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.offroad.AirCompressorBlock;
import com.reiko.cars.offroad.Drivetrain;
import com.reiko.cars.offroad.Footing;
import com.reiko.cars.offroad.TirePressure;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.TuningKit;
import com.reiko.cars.tuning.Upgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Off the road: mud, and getting out of it; the air in the tires; what locks, and what climbs. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class OffRoadGameTests {
    private static final String EMPTY = "empty";
    /** (10 blocks wide and 34 long.) */
    private static final String YARD = "yard";
    private static final int LOCKED = Footing.LOCK_FRONT | Footing.LOCK_REAR;

    private OffRoadGameTests() {
    }

    /** A car that the server drives, for want of a client: what its driver holds is set with {@link CarEntity#setInput}. */
    @SuppressWarnings("unchecked")
    private static CarEntity driven(GameTestHelper helper, ServerPlayer driver, CarType type, double z) {
        CarEntity car = new CarEntity((EntityType<? extends CarEntity>) ModEntities.car(type), helper.getLevel(), type) {
            @Override
            public boolean isControlledByLocalInstance() {
                return !isPassenger();
            }
        };
        Vec3 at = helper.absoluteVec(new Vec3(5.0, 1.0, z));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        helper.getLevel().addFreshEntity(car);
        car.setFuel(car.tankCapacity());
        CarGameTests.giveKey(driver, car);
        driver.startRiding(car, true);
        return car;
    }

    /** Makes the yard's floor of {@code block} from {@code from} to {@code to}, all the way across. */
    private static void floor(GameTestHelper helper, Block block, int from, int to) {
        for (int x = 0; x < 10; x++) {
            for (int z = from; z <= to; z++) {
                helper.setBlock(new BlockPos(x, 0, z), block);
            }
        }
    }

    private static void go(CarEntity car, int way) {
        car.setInput(way > 0, way < 0, false, false, false);
    }

    /** Holds the gas down for {@code ticks}, or until it's {@code far} blocks on, and then runs {@code after}. */
    private static void drive(GameTestHelper helper, CarEntity car, int ticks, double far, java.util.function.DoubleConsumer after) {
        double from = car.getZ();
        boolean[] over = {false};
        for (int i = 1; i <= ticks; i++) {
            boolean last = i == ticks;
            helper.runAfterDelay(i, () -> {
                go(car, 1);
                if (!over[0] && (last || car.getZ() - from >= far)) {
                    over[0] = true;
                    after.accept(car.getZ() - from);
                }
            });
        }
    }

    // ---- mud ----

    /** From standing still in deep mud: a sedan digs itself in, and an off-roader does too until its differentials are locked and it's in low range. */
    @GameTest(template = YARD, timeoutTicks = 700)
    public static void deepMudBogsCarsDown(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, ModBlocks.DEEP_MUD.get(), 0, 33);
        CarEntity sedan = driven(helper, driver, CarType.SEDAN, 6.0);
        drive(helper, sedan, 100, 6.0, far -> run(helper, done, () -> {
            check(helper, far < 1.5 && sedan.sunk() > 0.2F, "the sedan got " + far + " blocks, and is " + sedan.sunk() + " down");
            check(helper, sedan.footing().isStuck() && sedan.footing().isSpinning(), "and its wheels are spinning");
            sedan.discard();
            CarEntity jeep = driven(helper, driver, CarType.OFF_ROADER, 6.0);
            drive(helper, jeep, 80, 10.0, open -> run(helper, done, () -> {
                check(helper, open < 4.5 && jeep.footing().isStuck(), "an off-roader with nothing on: " + open);
                jeep.setGearing(Footing.LOW | LOCKED);
                drive(helper, jeep, 260, 10.0, locked -> run(helper, done, () -> {
                    check(helper, locked > 9.5, "and with everything locked, in low: " + locked + ", " + jeep.footing().sunk() + " down, stuck " + jeep.footing().isStuck() + ", spinning "
                            + jeep.footing().isSpinning() + ", speed " + jeep.pace() + ", wheels " + jeep.footing().works(0) + " " + jeep.footing().works(2) + ", gearing " + jeep.gearing()
                            + ", running " + jeep.isEngineRunning() + " at " + helper.relativeVec(jeep.position()) + ", ground " + jeep.onGround() + ", collided " + jeep.horizontalCollision);
                    leave(helper, driver);
                    helper.succeed();
                }));
            }));
        }));
    }

    /** Ordinary mud: with a run at it, anything gets across. Standing in it, it has to be rocked out, or have the air let down. */
    @GameTest(template = YARD, timeoutTicks = 900)
    public static void aRunUpGetsAcrossOrdinaryMud(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, Blocks.MUD, 14, 22);
        CarEntity car = driven(helper, driver, CarType.SEDAN, 3.0);
        drive(helper, car, 200, 22.0, far -> run(helper, done, () -> {
            check(helper, far >= 22.0, "all the way over: " + far);
            // In the middle of it, with a good way to go either way.
            car.setPos(helper.absoluteVec(new Vec3(5.0, 1.0, 17.0)));
            go(car, 0);
            car.stopDead();
            drive(helper, car, 100, 10.0, stood -> run(helper, done, () -> {
                check(helper, stood < 2.0 && car.footing().isStuck(), "standing in it: " + stood + ", " + car.sunk() + " down");
                rock(helper, car, 500, 7.0, rocked -> run(helper, done, () -> {
                    check(helper, Math.abs(rocked) >= 7.0, "back and forth and out: " + rocked);
                    leave(helper, driver);
                    helper.succeed();
                }));
            }));
        }));
    }

    /** As somebody would who knows how: on until it stops, then back until it stops, and on again. */
    private static void rock(GameTestHelper helper, CarEntity car, int ticks, double far, java.util.function.DoubleConsumer after) {
        double from = car.getZ();
        int[] way = {-1, 0};
        double[] was = {car.getZ()};
        boolean[] over = {false};
        for (int i = 1; i <= ticks; i++) {
            boolean last = i == ticks;
            helper.runAfterDelay(i, () -> {
                double moved = (car.getZ() - was[0]) * way[0];
                was[0] = car.getZ();
                if (++way[1] > 7 && moved < 0.004) {
                    way[0] = -way[0];
                    way[1] = 0;
                }
                go(car, way[0]);
                if (!over[0] && (last || Math.abs(car.getZ() - from) >= far)) {
                    over[0] = true;
                    after.accept(car.getZ() - from);
                }
            });
        }
    }

    /** What a shovel, a board and a winch do for one that's stuck; and one that's parked in it settles, but only so far. */
    @GameTest(template = YARD, timeoutTicks = 900)
    public static void stuckCarsAreDugAndPulledOut(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        ServerPlayer friend = join(helper);
        Runnable done = () -> leave(helper, driver, friend);
        friend.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        floor(helper, Blocks.MUD, 0, 33);
        CarEntity car = driven(helper, driver, CarType.SEDAN, 6.0);
        drive(helper, car, 100, 6.0, far -> run(helper, done, () -> {
            check(helper, far < 2.0 && car.sunk() > 0.1F, "stuck, after " + far + " blocks, " + car.sunk() + " down");
            go(car, 0);
            float was = car.sunk();
            friend.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SHOVEL));
            car.setLocked(true);
            for (int i = 0; i < 7; i++) {
                friend.getCooldowns().removeCooldown(Items.IRON_SHOVEL);
                check(helper, car.interact(friend, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME, "it digs");
            }
            check(helper, car.dug() > 0.9F && car.sunk() < was && friend.getMainHandItem().getDamageValue() >= 3, "dug out: " + car.dug() + ", " + car.sunk() + " down");
            drive(helper, car, 160, 5.0, dug -> run(helper, done, () -> {
                check(helper, dug >= 5.0, "and off it goes: " + dug);
                check(helper, earned(driver, "stuck") && !earned(driver, "unstuck"), "it's been stuck, and isn't out of it yet");
                // Now boards.
                car.setPos(helper.absoluteVec(new Vec3(5.0, 1.0, 6.0)));
                go(car, 0);
                car.stopDead();
                car.setDug(0.0F);
                floor(helper, ModBlocks.DEEP_MUD.get(), 0, 33);
                drive(helper, car, 80, 6.0, again -> run(helper, done, () -> {
                    check(helper, again < 1.5 && car.sunk() > 0.2F, "stuck again: " + again);
                    float deep = car.sunk();
                    friend.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TRACTION_BOARD.get(), 4));
                    check(helper, car.interact(friend, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME && friend.getMainHandItem().getCount() == 2, "two boards go in: "
                            + friend.getMainHandItem().getCount());
                    double from = car.getZ();
                    drive(helper, car, 100, 1.0, out -> run(helper, done, () -> {
                        check(helper, out >= 1.0 && car.sunk() < deep, "up onto them: " + out + " from " + from + ", " + car.sunk() + " down");
                        // And a winch has it out of there whatever.
                        go(car, 0);
                        double z = car.getZ();
                        for (int i = 1; i <= 60; i++) {
                            helper.runAfterDelay(i, () -> car.tug(new Vec3(0.0, 0.0, 0.06), 0.0F));
                        }
                        helper.runAfterDelay(64, () -> run(helper, done, () -> {
                            check(helper, car.getZ() - z > 3.0, "winched: " + (car.getZ() - z));
                            done.run();
                            helper.succeed();
                        }));
                    }));
                }));
            }));
        }));
    }

    // ---- lockers, low range, and climbing ----

    @GameTest(template = EMPTY)
    public static void everyKindHasItsDrivetrain(GameTestHelper helper) {
        for (CarType type : CarType.PRESETS) {
            Drivetrain stock = Drivetrain.of(type, Upgrades.STOCK);
            check(helper, stock.front().isDriven() || stock.rear().isDriven(), type.id() + " goes");
            Upgrades fitted = TuningKit.LOCKERS.suits(type) ? TuningKit.LOCKERS.fit(Upgrades.STOCK) : null;
            check(helper, fitted == null || Drivetrain.of(type, fitted).canLock(), type.id() + " with lockers");
            check(helper, fitted == null || TuningKit.LOCKERS.fit(fitted) == null && Upgrades.unpack(fitted.pack()).equals(fitted), "not twice");
        }
        Drivetrain jeep = Drivetrain.of(CarType.OFF_ROADER, Upgrades.STOCK);
        check(helper, jeep.canLock() && jeep.hasLow() && !TuningKit.LOCKERS.suits(CarType.OFF_ROADER), "an off-roader has the lot");
        check(helper, TuningKit.LOCKERS.suits(CarType.SEDAN) && TuningKit.LOCKERS.suits(CarType.PICKUP_TRUCK) && !TuningKit.LOCKERS.suits(CarType.DIRT_BIKE)
                && !TuningKit.LOCKERS.suits(CarType.BULLDOZER), "what takes them");
        check(helper, jeep.locked(true, Footing.LOCK_REAR) == 0.0 && jeep.locked(false, Footing.LOCK_REAR) == 1.0, "one end at a time");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void theSwitchesWork(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CarEntity jeep = driven(helper, driver, CarType.OFF_ROADER, 6.0);
            Footing footing = jeep.footing();
            int[] steps = {Footing.LOCK_REAR, LOCKED, 0};
            for (int step : steps) {
                footing.lock(driver);
                check(helper, jeep.gearing() == step, "locked " + jeep.gearing());
            }
            footing.shiftRange(driver);
            check(helper, footing.isLow() && footing.pace() < 0.4 && footing.pull() > 2.5, "in low: " + footing.pace());
            footing.shiftRange(driver);
            check(helper, !footing.isLow(), "and out again");
            double free = footing.turn();
            jeep.setGearing(LOCKED);
            check(helper, footing.turn() < free, "locked, it doesn't care to turn");
            // What it keeps.
            jeep.setTirePressure(0.5F);
            jeep.setSunk(0.2F);
            CompoundTag tag = new CompoundTag();
            jeep.saveWithoutId(tag);
            CarEntity other = car(helper, CarType.OFF_ROADER);
            check(helper, other.tirePressure() == TirePressure.RIGHT, "a new one's tires are right");
            other.load(tag);
            check(helper, other.gearing() == LOCKED && other.tirePressure() == 0.5F && Math.abs(other.sunk() - 0.2F) < 0.001F, "saved and loaded");
            check(helper, jeep.toItem().getOrDefault(ModDataComponents.TIRE_PRESSURE.get(), 1.0F) == 0.5F, "and it's in the item");
            CarEntity sedan = car(helper, CarType.SEDAN);
            sedan.footing().lock(driver);
            sedan.footing().shiftRange(driver);
            check(helper, sedan.gearing() == 0, "a sedan has neither");
            sedan.discard();
            other.discard();
            jeep.discard();
        });
        leave(helper, driver);
        helper.succeed();
    }

    /** A step of a block and a half: not without lockers and low range; and with them, slowly. */
    @GameTest(template = YARD, timeoutTicks = 900)
    public static void rocksAreClimbedSlowly(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, Blocks.STONE, 0, 33);
        for (int x = 0; x < 10; x++) {
            for (int z = 14; z < 26; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE_SLAB);
            }
        }
        CarEntity jeep = driven(helper, driver, CarType.OFF_ROADER, 6.0);
        double foot = jeep.getY();
        drive(helper, jeep, 80, 12.0, plain -> run(helper, done, () -> {
            check(helper, jeep.getY() < foot + 0.1, "driving at it won't do: " + (jeep.getY() - foot));
            jeep.setPos(jeep.getX(), foot, helper.absoluteVec(new Vec3(5.0, 1.0, 8.0)).z);
            jeep.stopDead();
            jeep.setGearing(Footing.LOW);
            drive(helper, jeep, 80, 12.0, open -> run(helper, done, () -> {
                check(helper, jeep.getY() < foot + 0.1 && jeep.footing().isSpinning(), "in low, with open differentials: " + (jeep.getY() - foot) + ", reach " + jeep.footing().reach());
                jeep.setGearing(Footing.LOW | LOCKED);
                double[] fastest = {0.0, foot};
                for (int i = 1; i < 300; i++) {
                    helper.runAfterDelay(i, () -> {
                        fastest[0] = Math.max(fastest[0], jeep.getY() - fastest[1]);
                        fastest[1] = jeep.getY();
                    });
                }
                drive(helper, jeep, 300, 9.0, locked -> run(helper, done, () -> {
                    check(helper, Math.abs(jeep.getY() - foot - 1.5) < 0.05, "and locked: up " + (jeep.getY() - foot) + ", " + locked + " on, reach " + jeep.footing().reach());
                    check(helper, fastest[0] < 0.2, "a little at a time: " + fastest[0]);
                    helper.runAfterDelay(12, () -> run(helper, done, () -> {
                        go(jeep, 0);
                        check(helper, jeep.condition().body() > 0.99F, "and not a scratch: " + jeep.condition().body());
                        check(helper, earned(driver, "crawled"), "it's a rock crawler");
                        done.run();
                        helper.succeed();
                    }));
                }));
            }));
        }));
    }

    /** What's bolted to a custom car settles what it does off the road, and one put together for it gets up what a ready-made one can't. */
    @GameTest(template = YARD, timeoutTicks = 700, skyAccess = true)
    public static void partsMakeARockCrawler(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.OFF_ROAD_FRAME);
        Build crawler = Examples.wild("rock_crawler").build();
        Drivetrain both = drivetrain(frame, crawler);
        check(helper, both.front() == Drivetrain.Diff.LOCKING && both.rear() == Drivetrain.Diff.LOCKING && Math.abs(both.low() - 4.2) < 1.0E-3, "air lockers, and crawler gears: " + both);
        Drivetrain one = drivetrain(frame, with(crawler, PartSlot.DIFFERENTIAL, "diff_locking"));
        check(helper, one.front() == Drivetrain.Diff.OPEN && one.rear() == Drivetrain.Diff.LOCKING, "the ordinary locker's only at the back: " + one);
        Drivetrain front = drivetrain(frame, with(with(crawler, PartSlot.DIFFERENTIAL, "diff_locking"), PartSlot.DRIVETRAIN, "drive_front"));
        check(helper, front.front() == Drivetrain.Diff.LOCKING && front.rear() == Drivetrain.Diff.NONE && !front.hasLow(), "or at the front, if that's what's driven: " + front);
        Drivetrain mud = drivetrain(FrameKind.of(CarType.PICKUP_FRAME), Examples.wild("mud_truck").build());
        check(helper, mud.rear() == Drivetrain.Diff.WELDED && !mud.canLock() && mud.locked(false, 0) == 1.0 && mud.hasLow(), "welded's always locked: " + mud);

        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, Blocks.STONE, 0, 33);
        for (int x = 0; x < 10; x++) {
            for (int z = 16; z < 34; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
            }
        }
        CustomCar car = WildGameTests.driven(helper, driver, CarType.OFF_ROAD_FRAME, crawler, 5.0, 1.0, 7.0);
        run(helper, done, () -> {
            check(helper, car.hasAirOnBoard(), "there's a compressor with those");
            for (int i = 0; i < 60; i++) {
                car.footing().airFromWheel(driver, false);
            }
            check(helper, car.tirePressure() < 0.2F && TirePressure.isBolted(car), "let down from the wheel: " + car.tirePressure());
            check(helper, car.footing().reach() < 1.05, "not in high: " + car.footing().reach());
        });
        double foot = car.getY();
        car.setGearing(Footing.LOW | LOCKED);
        check(helper, car.footing().reach() > 2.0, "two blocks, then: " + car.footing().reach());
        drive(helper, car, 500, 12.0, far -> run(helper, done, () -> {
            check(helper, Math.abs(car.getY() - foot - 2.0) < 0.05, "up it goes: " + (car.getY() - foot) + ", " + far + " on");
            done.run();
            helper.succeed();
        }));
    }

    private static Build with(Build build, PartSlot slot, String part) {
        return build.with(slot, Fitted.tight(CustomParts.get(part)));
    }

    private static Drivetrain drivetrain(FrameKind frame, Build build) {
        return Drivetrain.of(build, new BuildStats(frame, build), false);
    }

    /** Down a ledge, and up an ordinary one, in low range and out of it, as anything does. */
    @GameTest(template = YARD, timeoutTicks = 600)
    public static void oneBlockIsForAnybody(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        floor(helper, Blocks.STONE, 0, 33);
        for (int x = 0; x < 10; x++) {
            for (int z = 12; z < 18; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        CarEntity jeep = driven(helper, driver, CarType.OFF_ROADER, 5.0);
        double foot = jeep.getY();
        jeep.setGearing(Footing.LOW);
        double[] highest = {foot};
        for (int i = 1; i < 320; i++) {
            helper.runAfterDelay(i, () -> highest[0] = Math.max(highest[0], jeep.getY()));
        }
        drive(helper, jeep, 320, 20.0, far -> run(helper, done, () -> {
            check(helper, far >= 20.0 && highest[0] > foot + 0.9 && jeep.getY() < foot + 0.1, "over it in low: " + far + ", up " + (highest[0] - foot) + ", now " + (jeep.getY() - foot));
            done.run();
            helper.succeed();
        }));
    }

    // ---- air ----

    @GameTest(template = EMPTY)
    public static void theAirInItsTires(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarEntity car = car(helper, CarType.OFF_ROADER);
            car.setOwner(player);
            check(helper, TirePressure.psi(car) == 32, "as it comes: " + TirePressure.psi(car));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TIRE_GAUGE.get()));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.tirePressure() == 1.0F, "looking at it doesn't change it");
            player.setShiftKeyDown(true);
            for (int i = 0; i < 9; i++) {
                car.interact(player, InteractionHand.MAIN_HAND);
            }
            check(helper, Math.abs(car.tirePressure() - 0.55F) < 0.01F, "let down: " + car.tirePressure());
            player.setShiftKeyDown(false);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.FOOT_PUMP.get()));
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.tirePressure() > 0.58F, "and pumped: " + car.tirePressure());
            CarEntity tank = car(helper, CarType.BULLDOZER);
            check(helper, !TirePressure.has(tank), "there's no air in a bulldozer's tracks");
            // On somebody else's, it's only for looking.
            car.setOwner(java.util.UUID.randomUUID(), "Somebody");
            car.setLocked(true);
            float was = car.tirePressure();
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, car.tirePressure() == was, "not on somebody else's");
            tank.discard();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void theCompressorPumpsThemUp(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.AIR_COMPRESSOR.get());
        CarEntity car = car(helper, CarType.PICKUP_TRUCK);
        car.setTirePressure(0.5F);
        Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        helper.useBlock(pos, player);
        helper.assertBlockProperty(pos, AirCompressorBlock.RUNNING, true);
        helper.succeedWhen(() -> {
            helper.assertTrue(car.tirePressure() == TirePressure.RIGHT, "it's at " + car.tirePressure());
            helper.assertBlockProperty(pos, AirCompressorBlock.RUNNING, false);
        });
    }
}
