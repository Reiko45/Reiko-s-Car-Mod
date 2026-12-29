package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Restomod;
import com.reiko.cars.custom.RestomodStats;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.hoist.EngineHoist;
import com.reiko.cars.lift.CarLiftBlockEntity;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.TuningKit;
import com.reiko.cars.tuning.Upgrades;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Ready-made cars with other engines, suspension and wheels in them. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class RestomodGameTests {
    private static final String EMPTY = "empty";

    private RestomodGameTests() {
    }

    private static Fitted part(String id) {
        return Fitted.tight(CustomParts.get(id));
    }

    private static Build wheels(Build build, String rim, String tire) {
        for (PartSlot slot : PartSlot.RIMS) {
            build = build.with(slot, part(rim)).with(slot.wheelmate(), part(tire));
        }
        return build;
    }

    /** Every ready-made car's own parts fit it, make it what it was, and leave room for a wheel that's as big. */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void restomodsStartAsTheyWere(GameTestHelper helper) {
        int found = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = FrameKind.restomod(type);
            if (frame == null) {
                continue;
            }
            found++;
            Build put = Build.EMPTY;
            for (PartSlot slot : frame.stock.slots()) {
                check(helper, frame.has(slot) && Assembly.refusal(frame, put, slot, frame.stock.get(slot)) == null, type + " takes its own " + slot.id());
                put = put.with(slot, frame.stock.get(slot));
            }
            RestomodStats stats = new RestomodStats(frame, frame.stock);
            check(helper, stats.canRun() && stats.problems.isEmpty(), type + " runs on its own parts: " + stats.problems);
            near(helper, stats.topSpeed, type.topSpeed, type + "'s top speed");
            near(helper, stats.acceleration, type.acceleration, type + "'s acceleration");
            near(helper, stats.turnRate, type.turnRate, type + "'s steering");
            near(helper, stats.tank, type.tankCapacity(), type + "'s tank");
            near(helper, stats.fuelPerBlock, type.fuelPerBlock, type + "'s thirst");
            near(helper, stats.mass, type.mass(), type + "'s weight");
            CarEntity car = ModEntities.car(type).create(helper.getLevel());
            check(helper, car.restomod() != null && !car.isRestomod() && !car.restomod().sticksOut() && !car.workpiece().build().slots().isEmpty(), type + " is a restomod waiting to happen");
        }
        check(helper, found == 19, "19 cars can be, not " + found);
        check(helper, FrameKind.restomod(CarType.SCOOTER) == null && FrameKind.restomod(CarType.MIDSIZE_FRAME) == null && FrameKind.restomod(CarType.CRANE) == null, "and nothing else");
        helper.succeed();
    }

    /** The hood, the hoist and the lift: what each of them's needed for, and what comes off with what. */
    @GameTest(template = EMPTY, timeoutTicks = 300, skyAccess = true)
    public static void restomodByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player, other);
        CarLiftBlockEntity lift = WorkshopGameTests.lift(helper);
        CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
        WorkshopGameTests.park(car, lift);
        Restomod mods = car.restomod();
        int up = CarLiftBlockEntity.SWING + CarLiftBlockEntity.CLIMB + 2;
        run(helper, done, () -> {
            car.setOwner(player);
            car.setUpgrades(Upgrades.STOCK.withEngine(2).withTires(Upgrades.Tires.SPORT));
            Vec3 at = lift.middle();
            player.moveTo(at.x + 1.5, at.y, at.z);
            other.moveTo(player.position());
            ItemStack wrench = new ItemStack(ModItems.CAR_WRENCH.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
            other.setItemInHand(InteractionHand.MAIN_HAND, wrench.copy());
            check(helper, !Assembly.loosen(player, mods, PartSlot.INTAKE), "nothing comes off through a hood");
            Assembly.act(other, mods, CustomCarActionPayload.HOOD, null);
            check(helper, !car.isHoodUp(), "it isn't anybody's to open");
            Assembly.act(player, mods, CustomCarActionPayload.HOOD, null);
            check(helper, car.isHoodUp(), "it's its owner's");
            for (int i = 0; i < PartSlot.ENGINE.kind.bolts; i++) {
                check(helper, Assembly.loosen(player, mods, PartSlot.ENGINE) || mods.build().has(PartSlot.INTAKE), "the engine's bolts come undone");
            }
            check(helper, mods.build().has(PartSlot.ENGINE) && !Assembly.loosen(player, mods, PartSlot.ENGINE), "but it's too heavy to lift out");
            check(helper, !Assembly.loosen(player, mods, PartSlot.RIM_FL) || mods.build().has(PartSlot.RIM_FL), "a wheel's bolts can be turned");
            for (int i = 0; i < 12; i++) {
                Assembly.loosen(player, mods, PartSlot.TIRE_FL);
                Assembly.loosen(player, mods, PartSlot.FRONT_SUSPENSION);
            }
            check(helper, mods.build().has(PartSlot.TIRE_FL) && mods.build().has(PartSlot.FRONT_SUSPENSION), "but nothing comes off with the car standing on it");
            lift.press(player);
        });
        helper.runAfterDelay(up, () -> run(helper, done, () -> {
            check(helper, car.isOnLift() && mods.turns() == 2, "up, where it's twice as quick");
            check(helper, Assembly.loosen(player, mods, PartSlot.TIRE_FL) && !mods.build().has(PartSlot.TIRE_FL) && car.isRestomod(), "a tire comes off");
            check(helper, player.getInventory().contains(stack -> CustomPartItem.of(stack) == CustomParts.get("tire_standard")), "and it's theirs");
            check(helper, player.getInventory().contains(stack -> stack.is(com.reiko.cars.tuning.TuningService.stackOf(TuningKit.SPORT_TIRES).getItem())) && car.upgrades().tires() == Upgrades.Tires.STOCK, "with the kit that was on them");
            check(helper, !mods.takes(TuningKit.SPORT_TIRES) && mods.takes(TuningKit.LOWERING), "which only goes on all four");
            check(helper, !mods.stats().canRun() && mods.stats().problems.size() == 1 + (mods.build().get(PartSlot.ENGINE).isTight() ? 0 : 1) + (mods.build().get(PartSlot.RIM_FL).isTight() ? 0 : 1) + (mods.build().get(PartSlot.FRONT_SUSPENSION).isTight() ? 0 : 1),
                    "it's not going anywhere on three: " + mods.stats().problems);
            player.setItemInHand(InteractionHand.MAIN_HAND, CustomPartItem.stack(part("tire_slick")));
            check(helper, Assembly.fit(player, mods, player.getMainHandItem(), PartSlot.TIRE_FL) && player.getMainHandItem().isEmpty(), "a slick goes on");
            check(helper, Restomod.changes(mods.frame(), mods.build()).size() == 1, "one thing's not what it was: " + Restomod.changes(mods.frame(), mods.build()));
            mods.setBuild(mods.build().with(PartSlot.TIRE_FL, part("tire_standard")));
            for (PartSlot slot : mods.build().slots()) {
                while (!mods.build().get(slot).isTight()) {
                    check(helper, Assembly.tighten(player, mods, slot), slot.id() + " does up");
                }
            }
            check(helper, !car.isRestomod() && mods.stats().canRun(), "with its own parts all back it's what it was");
            car.discard();
        }));
        helper.runAfterDelay(up + 1, () -> {
            done.run();
            helper.succeed();
        });
    }

    /** A V8 goes from a hoist into a minivan, which is then quick, and stays so. */
    @GameTest(template = EMPTY, timeoutTicks = 300, skyAccess = true)
    public static void restomodEngineSwap(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player);
        CarEntity car = CarGameTests.car(helper, CarType.MINIVAN);
        Vec3 at = helper.absoluteVec(new Vec3(4.5, 0.0, 3.5));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        car.setOwner(player);
        car.setUpgrades(Upgrades.STOCK.withTurbo(true));
        car.setFuel(car.tankCapacity());
        Restomod mods = car.restomod();
        mods.setHoodUp(true);
        Build stock = mods.build();
        double speed = mods.stats().topSpeed;
        double hurry = mods.stats().acceleration;
        float[] mount = mods.layout().engineMount();
        Vec3 engine = car.workpiece().spot().toWorld(new float[] {mount[0], 0.0F, mount[2]});
        EngineHoist hoist = WorkshopGameTests.hoist(helper, new Vec3(engine.x + 0.2, at.y, engine.z + 0.2));
        run(helper, done, () -> {
            player.moveTo(hoist.position().add(1.0, 0.0, 1.0));
            hoist.work(player);
            check(helper, !hoist.isBusy(), "not with its bolts done up");
            mods.setBuild(stock.with(PartSlot.ENGINE, stock.get(PartSlot.ENGINE).withBolts(0)));
            hoist.work(player);
            check(helper, hoist.isBusy(), "it goes down for it: " + com.reiko.cars.hoist.EngineSwap.stuck(mods, player));
        });
        helper.runAfterDelay(80, () -> run(helper, done, () -> {
            check(helper, !hoist.isBusy() && hoist.load().load().has(PartSlot.INTAKE) && !mods.build().has(PartSlot.ENGINE) && !mods.build().has(PartSlot.INTAKE), "it's out, and all that was on it");
            check(helper, !car.upgrades().turbo(), "and the turbo that was on that");
            hoist.setLoad(com.reiko.cars.hoist.EngineSwap.of(CustomPartItem.stack(part("engine_v8"))));
            hoist.work(player);
            check(helper, hoist.isBusy(), "a V8 goes in: " + hoist.load().refusal(mods, player));
        }));
        helper.runAfterDelay(170, () -> {
            run(helper, done, () -> {
                check(helper, hoist.load().isEmpty() && mods.build().has(PartSlot.ENGINE), "it's in");
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
                for (int i = 0; i < PartSlot.ENGINE.kind.bolts; i++) {
                    check(helper, Assembly.tighten(player, mods, PartSlot.ENGINE), "and does up");
                }
                check(helper, !mods.stats().canRun(), "it won't run without a spark");
                mods.setBuild(mods.build().with(PartSlot.INTAKE, part("intake_stock")).with(PartSlot.IGNITION, part("ignition_distributor")).with(PartSlot.ALTERNATOR, part("alternator_stock")));
                RestomodStats stats = mods.stats();
                check(helper, stats.canRun(), "and does with one: " + stats.problems);
                check(helper, stats.topSpeed > speed * 1.1 && stats.acceleration > hurry * 1.2 && stats.fuelPerBlock > CarType.MINIVAN.fuelPerBlock * 1.1 && stats.pitch < 1.0F,
                        "quicker and thirstier: " + stats.topSpeed / speed + " " + stats.acceleration / hurry + " " + stats.fuelPerBlock / CarType.MINIVAN.fuelPerBlock + " " + stats.pitch);
                check(helper, Worth.swapped(mods) > 0.0, "and worth more: " + Worth.swapped(mods));

                // Put away and got out again, and left and come back to.
                car.setFuel(car.tankCapacity() / 2.0);
                Build now = mods.build();
                ItemStack stack = car.toItem();
                CompoundTag tag = new CompoundTag();
                car.saveWithoutId(tag);
                CarEntity back = ModEntities.car(CarType.MINIVAN).create(helper.getLevel());
                back.load(tag);
                check(helper, back.restomod().build().equals(now) && back.isHoodUp() && Math.abs(back.fuel() - car.fuel()) < 0.01, "it's the same after a save");
                check(helper, now.equals(stack.get(com.reiko.cars.registry.ModDataComponents.BUILD.get())), "and as an item");
                List<net.minecraft.network.chat.Component> lines = stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(helper.getLevel()), player, net.minecraft.world.item.TooltipFlag.NORMAL);
                check(helper, lines.stream().anyMatch(line -> line.getString().contains(CustomPartItem.stack(part("engine_v8")).getHoverName().getString())), "which says what's in it: " + lines);

                // Electric: the gasoline's no good to it.
                mods.setBuild(stock.without(PartSlot.INTAKE).without(PartSlot.IGNITION).without(PartSlot.ALTERNATOR).with(PartSlot.ENGINE, part("engine_electric")));
                check(helper, car.fuelType() == FuelType.ELECTRIC && car.isElectric() && car.fuel() == 0.0 && mods.stats().canRun(), "with a motor in it, it plugs in: " + mods.stats().problems);
                mods.setBuild(stock);
                check(helper, !car.isRestomod() && car.fuelType() == CarType.MINIVAN.fuel(), "and back");
                hoist.discard();
                car.discard();
            });
            done.run();
            helper.succeed();
        });
    }

    /** What's pointed at: the hood with a wrench, a wheel up on a lift, and otherwise the car, as ever. */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void restomodAims(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player);
        run(helper, done, () -> {
            CarEntity car = CarGameTests.car(helper, CarType.PICKUP_TRUCK);
            Restomod mods = car.restomod();
            ItemStack wrench = new ItemStack(ModItems.CAR_WRENCH.get());
            FrameKind frame = mods.frame();
            Vec3 hood = mods.spot().toWorld(new float[] {4.0F, frame.belt, (frame.nose + frame.cowl) / 2.0F});
            Vec3 front = mods.spot().toWorld(new float[] {4.0F, frame.belt + 14.0F, frame.nose - 24.0F});
            Vec3 wheel = mods.partPosition(PartSlot.RIM_FL);
            Vec3 beside = mods.spot().toWorld(new float[] {-frame.width - 24.0F, 20.0F, (float) frame.nose + 10.0F});
            check(helper, mods.aim(player, ItemStack.EMPTY, front, hood.subtract(front), 5.0) == null, "nothing with nothing");
            Restomod.Aim at = mods.aim(player, wrench, front, hood.subtract(front), 5.0);
            check(helper, at != null && at.action() == CustomCarActionPayload.HOOD, "the hood: " + at);
            check(helper, mods.aim(player, wrench, beside, wheel.subtract(beside), 5.0) == null, "not a wheel on the ground");
            mods.setHoodUp(true);
            Vec3 engine = mods.partPosition(PartSlot.ENGINE);
            at = mods.aim(player, wrench, front, engine.subtract(front), 5.0);
            check(helper, at != null && at.action() == -1 && mods.layout().frame.has(at.hits().getFirst().slot()), "under it, the engine: " + at);
            at = mods.aim(player, CustomPartItem.stack(part("engine_v8")), front, engine.subtract(front), 5.0);
            check(helper, at != null && at.action() == CustomCarActionPayload.FIT, "an engine in hand goes in it");
            check(helper, mods.aim(player, CustomPartItem.stack(part("exhaust_stock")), front, engine.subtract(front), 5.0) == null, "an exhaust doesn't");
            mods.setBuild(wheels(mods.build(), "rim_steel", "tire_mud").with(PartSlot.TIRE_FL, part("tire_mud")).with(PartSlot.RIM_FL, part("rim_steel").withBolts(1)));
            at = mods.aim(player, wrench, beside, wheel.subtract(beside), 5.0);
            check(helper, at != null && at.hits().getFirst().slot() == PartSlot.RIM_FL, "a loose wheel can be done up where it stands: " + at);
            check(helper, car.tireKind() == Upgrades.Tires.OFF_ROAD, "on mud tires");
            car.discard();
        });
        done.run();
        helper.succeed();
    }

    /** It drives like what it is, and the hood doesn't stay up. */
    @GameTest(template = EMPTY, timeoutTicks = 120, skyAccess = true)
    public static void restomodDrives(GameTestHelper helper) {
        CarEntity car = CarGameTests.car(helper, CarType.HATCHBACK);
        Restomod mods = car.restomod();
        double grip = mods.stats().grip;
        Build slicks = wheels(mods.build(), "rim_mesh", "tire_slick");
        mods.setBuild(slicks);
        check(helper, mods.stats().grip > grip && mods.stats().braking > CarType.HATCHBACK.braking && mods.stats().wet < 0.0, "slicks hold on, till it rains");
        mods.setBuild(wheels(mods.build(), "rim_beadlock", "tire_mud").with(PartSlot.FRONT_SUSPENSION, part("suspension_lift")).with(PartSlot.REAR_SUSPENSION, part("suspension_lift")));
        check(helper, mods.stats().rough > 0.1 && mods.stats().turnRate < CarType.HATCHBACK.turnRate && mods.layout().rise(0.0F) > 1.0F, "a lift and mud tires are for off the road: " + mods.stats().rough + " " + mods.layout().rise(0.0F));
        mods.setHoodUp(true);
        car.push(0.0, 0.0, 0.0);
        mods.afterDriving(0.2);
        check(helper, !car.isHoodUp(), "the hood comes down");
        mods.setBuild(Build.EMPTY);
        check(helper, car.isRestomod() && !mods.stats().canRun(), "a car with nothing in it isn't one that's as it was");
        check(helper, Worth.swapped(mods) < 0.0, "or worth as much");
        CompoundTag tag = new CompoundTag();
        car.saveWithoutId(tag);
        CarEntity back = ModEntities.car(CarType.HATCHBACK).create(helper.getLevel());
        back.load(tag);
        check(helper, back.isRestomod() && back.restomod().build().slots().isEmpty(), "and stays that way");
        car.discard();
        helper.succeed();
    }
}
