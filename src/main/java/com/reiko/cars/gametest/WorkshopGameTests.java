package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.hoist.EngineHoist;
import com.reiko.cars.lift.CarLiftBlock;
import com.reiko.cars.lift.CarLiftBlockEntity;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The big things in a workshop: the Car Lift, the Engine Hoist, and what they're for. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class WorkshopGameTests {
    private static final String EMPTY = "empty";
    private static final BlockPos POST = new BlockPos(2, 0, 6);
    private static final int UP = CarLiftBlockEntity.SWING + CarLiftBlockEntity.CLIMB + 2;

    private WorkshopGameTests() {
    }

    /** Every one of a kind that's about, on the ground too (which is just under what the test ground says are its bounds). */
    private static <T extends net.minecraft.world.entity.Entity> java.util.List<T> near(GameTestHelper helper, Class<T> type) {
        return helper.getLevel().getEntitiesOfClass(type, new net.minecraft.world.phys.AABB(helper.absolutePos(POST)).inflate(7.0, 3.0, 7.0));
    }

    /** A lift with its main post at {@link #POST}, and the other to the east. */
    static CarLiftBlockEntity lift(GameTestHelper helper) {
        ModBlocks.CAR_LIFT.get().putUp(helper.getLevel(), helper.absolutePos(POST), Direction.EAST);
        return (CarLiftBlockEntity) helper.getBlockEntity(POST);
    }

    /** Parks {@code car} between a lift's posts, near enough. */
    static void park(CarEntity car, CarLiftBlockEntity lift) {
        Vec3 middle = lift.middle();
        car.moveTo(middle.x + 0.3, middle.y, middle.z - 0.4, 9.0F, 0.0F);
    }

    /** It goes up in one piece and comes down in one piece, and one lift comes out of it. */
    @GameTest(template = EMPTY, timeoutTicks = 40, skyAccess = true)
    public static void liftGoesUpWhole(GameTestHelper helper) {
        lift(helper);
        BlockPos far = POST.east(CarLiftBlock.SPAN);
        for (int tier = 0; tier <= 2; tier++) {
            helper.assertBlockPresent(ModBlocks.CAR_LIFT.get(), POST.above(tier));
            helper.assertBlockPresent(ModBlocks.CAR_LIFT.get(), far.above(tier));
        }
        helper.getLevel().destroyBlock(helper.absolutePos(far.above(1)), true);
        helper.runAfterDelay(3, () -> {
            for (int tier = 0; tier <= 2; tier++) {
                helper.assertBlockPresent(Blocks.AIR, POST.above(tier));
                helper.assertBlockPresent(Blocks.AIR, far.above(tier));
            }
            int dropped = near(helper, ItemEntity.class).stream().map(ItemEntity::getItem).filter(stack -> stack.is(ModItems.CAR_LIFT.get())).mapToInt(stack -> stack.getCount()).sum();
            check(helper, dropped == 1, "one lift drops, not " + dropped);
            helper.succeed();
        });
    }

    /** Up with a car, which can't be got into there; not down on somebody's head; and down again. */
    @GameTest(template = EMPTY, timeoutTicks = 400, skyAccess = true)
    public static void liftRaisesACar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player, other);
        CarLiftBlockEntity lift = lift(helper);
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        run(helper, done, () -> {
            player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(POST.north(2))));
            other.moveTo(player.position());
            Vec3 middle = lift.middle();
            car.moveTo(middle.x, middle.y, middle.z, 90.0F, 0.0F);
            check(helper, lift.parked() == null, "a car across it isn't parked on it");
            park(car, lift);
            check(helper, lift.parked() == car, "one that's near enough straight is");
            car.setOwner(player);
            car.setLocked(true);
            lift.press(other);
            check(helper, !lift.isMoving() && !car.isOnLift(), "it isn't anybody's to lift");
            CarEntity bike = CarGameTests.car(helper, CarType.SCOOTER);
            CarEntity crane = CarGameTests.car(helper, CarType.CRANE);
            check(helper, lift.refusal(bike, player) != null && lift.refusal(crane, player) != null && lift.refusal(car, player) == null, "no bikes, no cranes");
            bike.discard();
            crane.discard();
            lift.press(player);
            check(helper, lift.isMoving() && car.isOnLift(), "but it's its owner's");
        });
        helper.runAfterDelay(UP, () -> run(helper, done, () -> {
            Vec3 middle = lift.middle();
            check(helper, !lift.isMoving() && Math.abs(car.getY() - middle.y - CarLiftBlockEntity.RISE) < 0.01, "it's right up: " + (car.getY() - middle.y));
            check(helper, Math.abs(car.getX() - middle.x) < 0.01 && Math.abs(car.getZ() - middle.z) < 0.01 && Math.abs(car.getYRot() % 180.0F) < 0.5F, "in the middle and straight: " + car.getYRot());
            check(helper, !player.startRiding(car), "nobody gets in");
            check(helper, helper.getBlockState(POST).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POST)) == 15, "a comparator can tell");
            CompoundTag tag = new CompoundTag();
            car.saveWithoutId(tag);
            CompoundTag of = lift.saveWithoutMetadata(helper.getLevel().registryAccess());
            check(helper, tag.contains("Lift") && of.contains("Car"), "both of them remember");
            net.minecraft.world.entity.Mob pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(4, 0, 6));
            pig.setPos(middle);
            lift.press(player);
        }));
        helper.runAfterDelay(UP + 10, () -> run(helper, done, () -> {
            check(helper, !lift.isMoving() && car.getY() - lift.middle().y > 1.9, "it doesn't come down on anybody: " + (car.getY() - lift.middle().y));
            near(helper, net.minecraft.world.entity.animal.Pig.class).forEach(net.minecraft.world.entity.Entity::discard);
            lift.press(player);
        }));
        helper.runAfterDelay(UP * 2 + 14, () -> {
            run(helper, done, () -> {
                check(helper, !lift.isMoving() && !car.isOnLift() && Math.abs(car.getY() - lift.middle().y) < 0.05, "down, and let go of: " + (car.getY() - lift.middle().y));
                check(helper, player.startRiding(car), "to be driven off");
                car.discard();
            });
            done.run();
            helper.succeed();
        });
    }

    /** A lever works it, it stops under a ceiling, and a car's let go when the lift's broken. */
    @GameTest(template = EMPTY, timeoutTicks = 200, skyAccess = true)
    public static void liftTakesASignal(GameTestHelper helper) {
        CarLiftBlockEntity lift = lift(helper);
        CarEntity car = CarGameTests.car(helper, CarType.PICKUP_FRAME);
        park(car, lift);
        // A ceiling, with room under it for about half a block.
        helper.setBlock(new BlockPos(4, 3, 6), Blocks.STONE);
        helper.setBlock(POST.west(), Blocks.REDSTONE_BLOCK);
        check(helper, lift.isMoving() && car.isOnLift(), "it goes up by itself");
        helper.runAfterDelay(UP, () -> {
            double up = car.getY() - lift.middle().y;
            check(helper, !lift.isMoving() && up > 0.3 && up < 1.2, "as far as it can: " + up);
            check(helper, car.isOnLift(), "and holds it there");
            helper.setBlock(POST.west(), Blocks.AIR);
            check(helper, lift.isMoving(), "and comes down when the signal's gone");
            helper.getLevel().destroyBlock(helper.absolutePos(POST), false);
            check(helper, !car.isOnLift(), "it's let go of when there's no lift");
        });
        helper.runAfterDelay(UP + 30, () -> {
            check(helper, Math.abs(car.getY() - helper.absolutePos(POST).getY()) < 0.05, "and falls");
            car.discard();
            helper.succeed();
        });
    }

    /** A hoist, its hook over {@code at} and its handle to the south. */
    static EngineHoist hoist(GameTestHelper helper, Vec3 at) {
        EngineHoist hoist = ModEntities.ENGINE_HOIST.get().create(helper.getLevel());
        hoist.moveTo(at.x, at.y, at.z, 180.0F, 0.0F);
        Vec3 off = hoist.hook().subtract(hoist.position());
        hoist.moveTo(at.x - off.x, at.y, at.z - off.z, 180.0F, 0.0F);
        helper.getLevel().addFreshEntity(hoist);
        return hoist;
    }

    /** An engine comes out of one car with everything on it, goes on a stand without, and into another. */
    @GameTest(template = EMPTY, timeoutTicks = 500, skyAccess = true)
    public static void hoistSwapsAnEngine(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player);
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        Vec3 at = helper.absoluteVec(new Vec3(4.5, 0.0, 3.5));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        Build whole = Examples.of(CarType.MIDSIZE_FRAME).with(PartSlot.INTAKE, Fitted.tight(CustomParts.get("intake_cold_air")));
        car.setBuild(whole);
        car.setOwner(player);
        float[] mount = car.layout().engineMount();
        Vec3 engine = car.spot().toWorld(new float[] {mount[0], 0.0F, mount[2]});
        EngineHoist hoist = hoist(helper, new Vec3(engine.x + 0.3, at.y, engine.z + 0.2));
        Build bare = whole.without(PartSlot.HOOD).without(PartSlot.EXHAUST_TIPS).without(PartSlot.EXHAUST).without(PartSlot.DIFFERENTIAL).without(PartSlot.DRIVETRAIN);
        run(helper, done, () -> {
            player.moveTo(hoist.position().add(1.0, 0.0, 1.0));
            hoist.work(player);
            check(helper, !hoist.isBusy(), "not with the hood on");
            car.setBuild(bare);
            hoist.work(player);
            check(helper, !hoist.isBusy(), "nor with its bolts done up");
            car.setBuild(bare.with(PartSlot.ENGINE, bare.get(PartSlot.ENGINE).withBolts(0)));
            hoist.work(player);
            check(helper, hoist.isBusy(), "then it goes down for it: " + com.reiko.cars.hoist.EngineSwap.stuck(car, player) + " " + hoist.hook().subtract(engine) + " " + mount[1]);
        });
        helper.runAfterDelay(80, () -> run(helper, done, () -> {
            check(helper, !hoist.isBusy() && !hoist.load().isEmpty() && !car.build().has(PartSlot.ENGINE), "it's got it");
            check(helper, hoist.load().load().has(PartSlot.INTAKE) && hoist.load().load().has(PartSlot.TRANSMISSION) && !car.build().has(PartSlot.TRANSMISSION), "with all that's on it");
            check(helper, hoist.boom(1.0F) > 20.0F, "up in the air: " + hoist.boom(1.0F));
            hoist.hold(player);
            check(helper, hoist.holder() == player && player.getSpeed() < 0.09F, "it's heavy: " + player.getSpeed());
            hoist.hold(null);
            hoist.work(player);
            check(helper, hoist.isBusy(), "and back again");
        }));
        helper.runAfterDelay(170, () -> run(helper, done, () -> {
            check(helper, !hoist.isBusy() && hoist.load().isEmpty(), "it's let go of it");
            check(helper, car.build().equals(bare.with(PartSlot.ENGINE, bare.get(PartSlot.ENGINE).withBolts(0))), "it's all as it was, but for the bolts: " + car.build().get(PartSlot.ENGINE) + " and not " + bare.get(PartSlot.ENGINE));
            // By itself, onto a stand.
            helper.setBlock(new BlockPos(1, 0, 8), ModBlocks.ENGINE_STAND.get().defaultBlockState());
            car.discard();
            hoist.setLoad(com.reiko.cars.hoist.EngineSwap.of(CustomPartItem.stack(Fitted.tight(CustomParts.get("engine_v8")))));
            Vec3 stand = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 0, 8)));
            hoist.moveTo(stand.x, at.y, stand.z + 1.1, 180.0F, 0.0F);
            hoist.work(player);
            check(helper, hoist.isBusy(), "a stand will do");
        }));
        helper.runAfterDelay(260, () -> {
            run(helper, done, () -> {
                EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(new BlockPos(1, 0, 8));
                check(helper, hoist.load().isEmpty() && stand.engine() != null && stand.engine().part().id().equals("block_v8"), "it's on the stand");
                hoist.discard();
            });
            done.run();
            helper.succeed();
        });
    }

    /** It rolls along in front of whoever's got its handle, and is let go of when they're gone. */
    @GameTest(template = EMPTY, timeoutTicks = 100, skyAccess = true)
    public static void hoistRolls(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable done = () -> leave(helper, player);
        EngineHoist hoist = hoist(helper, helper.absoluteVec(new Vec3(4.5, 0.0, 5.0)));
        Vec3 to = helper.absoluteVec(new Vec3(4.5, 0.0, 4.0));
        run(helper, done, () -> {
            player.moveTo(to.x, to.y, to.z, 0.0F, 0.0F);
            hoist.hold(player);
        });
        helper.runAfterDelay(30, () -> run(helper, done, () -> {
            check(helper, hoist.holder() == player && Math.abs(hoist.getX() - to.x) < 0.2 && Math.abs(hoist.getZ() - to.z - 1.2) < 0.2 && Math.abs(hoist.getYRot() % 360.0F) < 1.0F,
                    "round in front of them: " + hoist.position().subtract(to) + " " + hoist.getYRot());
            player.moveTo(to.x, to.y + 20.0, to.z);
        }));
        helper.runAfterDelay(35, () -> {
            run(helper, done, () -> check(helper, hoist.holder() == null, "nobody's got it"));
            hoist.discard();
            done.run();
            helper.succeed();
        });
    }
}
