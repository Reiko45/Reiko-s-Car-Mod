package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.construction.Crane;
import com.reiko.cars.construction.Earthworks;
import com.reiko.cars.construction.Machine;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.trailer.Hitching;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The construction machines: the excavator digging and loading a truck, the bulldozer cutting a hill, filling a dip and
 * making a ramp, the wheel loader scooping up a pile and tipping it out, and the crane moving a chest and a car.
 */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class ConstructionGameTests {
    /** 29 wide, 20 high, 44 long. */
    private static final String SITE = "paving";
    private static final int WIDE = 29;
    private static final int LONG = 44;
    /** The middle, across. */
    private static final int CX = 14;
    /** The ground's top block, and where things stand on it. */
    private static final int TOP = 5;
    private static final int ON = TOP + 1;

    private ConstructionGameTests() {
    }

    // ---- setting up ----

    private static void ground(GameTestHelper helper, Block block) {
        fill(helper, 0, 0, 0, WIDE - 1, TOP, LONG - 1, block);
    }

    private static void fill(GameTestHelper helper, int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        for (BlockPos pos : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
            helper.setBlock(pos, block);
        }
    }

    private static CarEntity park(GameTestHelper helper, CarType type, ServerPlayer owner, double x, double z, float yaw) {
        CarEntity car = ModEntities.car(type).create(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(x, ON, z));
        car.moveTo(at.x, at.y, at.z, yaw, 0.0F);
        car.setFuel(type.tankCapacity());
        car.setOwner(owner);
        car.setOnGround(true);
        helper.getLevel().addFreshEntity(car);
        return car;
    }

    private static CarEntity drive(GameTestHelper helper, CarType type, ServerPlayer driver, double x, double z, float yaw) {
        CarEntity car = park(helper, type, driver, x, z, yaw);
        giveKey(driver, car);
        driver.startRiding(car, true);
        return car;
    }

    /** Long enough parked to put its outriggers out. */
    private static void standStill(CarEntity car) {
        for (int i = 0; i < 15; i++) {
            car.tick();
        }
    }

    /** Runs the machine for {@code ticks}, with the driver looking at {@code look} (in the test's own blocks) and holding {@code buttons}. */
    private static void work(GameTestHelper helper, CarEntity car, ServerPlayer driver, Vec3 look, int buttons, int ticks) {
        Vec3 at = helper.absoluteVec(look);
        for (int i = 0; i < ticks; i++) {
            car.positionRider(driver);
            driver.lookAt(EntityAnchorArgument.Anchor.EYES, at);
            car.machine().press(driver, buttons);
            car.machine().tick();
        }
    }

    /** Drives it on {@code blocks}, an eighth of a block a tick, waiting while there's something still to clear, up and down with the ground. */
    private static void push(CarEntity car, ServerPlayer driver, double blocks, int buttons) {
        double gone = 0.0;
        for (int i = 0; i < blocks * 8 * 12 && gone < blocks; i++) {
            if (!car.machine().blocked()) {
                Vec3 next = car.position().add(car.forward().scale(0.125));
                double ground = Earthworks.groundUnder(car.level(), next.add(0.0, 1.2, 0.0), 6);
                car.setPos(next.x, Double.isNaN(ground) ? next.y : ground, next.z);
                gone += 0.125;
            }
            car.positionRider(driver);
            car.machine().press(driver, buttons);
            car.machine().tick();
        }
    }

    private static int count(CarEntity car) {
        return Earthworks.count(car.bed());
    }

    private static boolean ground(GameTestHelper helper, int x, int y, int z) {
        BlockPos pos = helper.absolutePos(new BlockPos(x, y, z));
        return Earthworks.ground(helper.getLevel(), pos, helper.getLevel().getBlockState(pos));
    }

    // ---- the excavator ----

    @GameTest(template = SITE, timeoutTicks = 40, skyAccess = true)
    public static void excavatorDigsAndLoadsATruck(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        try {
            ground(helper, Blocks.DIRT);
            CarEntity digger = drive(helper, CarType.EXCAVATOR, driver, CX + 0.5, 12.5, 0.0F);
            check(helper, Hitching.available(digger, driver) == Hitching.Action.DIG_START, "G starts it digging");
            Vec3 spot = new Vec3(CX + 0.5, ON, 18.5);
            work(helper, digger, driver, spot, Machine.PRIMARY, 60);
            check(helper, count(digger) == 0, "it doesn't dig till it's told to start");
            digger.machine().toggle(driver);
            check(helper, digger.machine().working() && Hitching.available(digger, driver) == Hitching.Action.DIG_STOP, "digging, and G stops it");
            double fuel = digger.fuel();
            work(helper, digger, driver, spot, 0, 40);
            check(helper, count(digger) == 0, "it only digs while the button's held");
            work(helper, digger, driver, spot, Machine.PRIMARY, 70);
            int dug = count(digger);
            check(helper, dug >= 18 && digger.bed().getItem(0).is(Items.DIRT), "dirt in the bucket: " + dug);
            int missing = 0;
            for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, WIDE - 1, TOP, LONG - 1)) {
                missing += helper.getBlockState(pos).isAir() ? 1 : 0;
            }
            check(helper, helper.getBlockState(new BlockPos(CX, TOP, 18)).isAir() && missing == dug, "a hole where it dug, as big as its load: " + missing);
            check(helper, digger.fuel() < fuel, "digging takes fuel");
            check(helper, AdvancementGameTests.earned(driver, "breaking_ground"), "Breaking Ground earned");
            for (int x = -5; x <= 5; x += 2) {
                work(helper, digger, driver, spot.add(x, 0.0, -0.5), Machine.PRIMARY, 60);
            }
            check(helper, count(digger) == 64, "a full bucket is 64 blocks: " + count(digger));

            // Round to a dump truck beside it, and the lot goes in.
            CarEntity truck = park(helper, CarType.DUMP_TRUCK, driver, CX + 6.5, 12.5, 0.0F);
            Vec3 bed = new Vec3(CX + 6.5, ON + 1.8, 11.0);
            work(helper, digger, driver, bed, 0, 40);
            check(helper, Math.abs(digger.machine().cabSwing()) > 60.0F, "the cab turned to the truck: " + digger.machine().cabSwing());
            work(helper, digger, driver, bed, Machine.SECONDARY, 60);
            check(helper, count(digger) == 0 && count(truck) == 64, "tipped into the truck: " + count(digger) + " left, " + count(truck) + " in it");

            digger.machine().toggle(driver);
            check(helper, !digger.machine().working(), "G folds it away");
            work(helper, digger, driver, spot, 0, 60);
            check(helper, Math.abs(digger.machine().cabSwing()) < 1.0F, "facing the front again: " + digger.machine().cabSwing());
            helper.succeed();
        } finally {
            leave(helper, driver);
        }
    }

    @GameTest(template = SITE, timeoutTicks = 40, skyAccess = true)
    public static void excavatorLeavesChestsAndMakesHeaps(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Consumer<BlockEvent.BreakEvent> claim = event -> {
            if (event.getPlayer() == driver && helper.relativePos(event.getPos()).getZ() < 8) {
                event.setCanceled(true); // somebody's claim
            }
        };
        try {
            ground(helper, Blocks.STONE);
            BlockPos chest = new BlockPos(CX, TOP, 18);
            helper.setBlock(chest, Blocks.CHEST);
            helper.setBlock(new BlockPos(CX + 1, TOP, 18), Blocks.OBSIDIAN);
            CarEntity digger = drive(helper, CarType.EXCAVATOR, driver, CX + 0.5, 12.5, 0.0F);
            digger.machine().toggle(driver);
            work(helper, digger, driver, new Vec3(CX + 0.5, ON, 19.5), Machine.PRIMARY, 80);
            check(helper, count(digger) > 0 && digger.bed().getItem(0).is(Items.COBBLESTONE), "stone comes up as cobblestone: " + digger.bed().getItem(0));
            helper.assertBlockPresent(Blocks.CHEST, chest);
            helper.assertBlockPresent(Blocks.OBSIDIAN, new BlockPos(CX + 1, TOP, 18));

            // On the ground it's a heap, every block of it.
            int load = count(digger);
            work(helper, digger, driver, new Vec3(CX + 6.5, ON, 13.5), Machine.SECONDARY, 80);
            int heaped = 0;
            for (BlockPos pos : BlockPos.betweenClosed(0, ON, 0, WIDE - 1, ON + 6, LONG - 1)) {
                heaped += helper.getBlockState(pos).is(Blocks.COBBLESTONE) ? 1 : 0;
            }
            check(helper, count(digger) == 0 && heaped == load, "a heap of all it held: " + heaped + " of " + load);

            NeoForge.EVENT_BUS.addListener(claim);
            work(helper, digger, driver, new Vec3(CX + 0.5, ON, 6.5), Machine.PRIMARY, 80);
            check(helper, count(digger) == 0, "nothing dug where the driver may not: " + count(digger));
            helper.succeed();
        } finally {
            NeoForge.EVENT_BUS.unregister(claim);
            leave(helper, driver);
        }
    }

    // ---- the bulldozer ----

    @GameTest(template = SITE, timeoutTicks = 40, skyAccess = true)
    public static void bulldozerLevelsTheGround(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        try {
            ground(helper, Blocks.DIRT);
            // A bank three high right across, with a tree on it, then a ditch two deep.
            fill(helper, 0, ON, 14, WIDE - 1, ON + 2, 18, Blocks.DIRT);
            fill(helper, CX, ON + 3, 16, CX, ON + 7, 16, Blocks.OAK_LOG);
            fill(helper, 0, TOP - 1, 24, WIDE - 1, TOP, 26, Blocks.AIR);
            CarEntity dozer = drive(helper, CarType.BULLDOZER, driver, CX + 0.5, 6.5, 0.0F);
            check(helper, Hitching.available(dozer, driver) == Hitching.Action.BLADE_DOWN, "G lowers the blade");
            dozer.machine().toggle(driver);
            push(dozer, driver, 26.0, 0);
            Vec3 at = helper.relativeVec(dozer.position());
            check(helper, at.z > 32.0, "it got to the other side: " + at);
            for (int z = 8; z <= 34; z++) {
                for (int x = CX - 1; x <= CX + 1; x++) {
                    check(helper, ground(helper, x, TOP, z), "level ground at x " + x + " z " + z);
                    for (int y = ON; y < ON + 4; y++) {
                        check(helper, helper.getBlockState(new BlockPos(x, y, z)).isAir() || z > 32, "nothing in the way at x " + x + " y " + y + " z " + z);
                    }
                }
            }
            check(helper, helper.getBlockState(new BlockPos(CX, ON + 7, 16)).isAir(), "the tree came down with it");
            check(helper, ground(helper, 2, ON + 2, 16), "the bank left alone out to the side");
            check(helper, AdvancementGameTests.earned(driver, "breaking_ground"), "Breaking Ground earned");
            check(helper, count(dozer) > 0, "earth in front of the blade");
            dozer.machine().toggle(driver);
            work(helper, dozer, driver, new Vec3(CX + 0.5, ON, 40.0), 0, 60);
            check(helper, count(dozer) == 0, "raising the blade leaves it in a heap: " + count(dozer));
            helper.succeed();
        } finally {
            leave(helper, driver);
        }
    }

    @GameTest(template = SITE, timeoutTicks = 40, skyAccess = true)
    public static void bulldozerCutsAndBuildsRamps(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        try {
            ground(helper, Blocks.DIRT);
            CarEntity dozer = drive(helper, CarType.BULLDOZER, driver, CX + 0.5, 5.5, 0.0F);
            dozer.machine().toggle(driver);
            push(dozer, driver, 9.0, Machine.PRIMARY);
            double down = helper.relativeVec(dozer.position()).y;
            check(helper, down <= ON - 2 && down >= ON - 4, "it cut its way down: " + down);
            push(dozer, driver, 4.0, 0);
            double flat = helper.relativeVec(dozer.position()).y;
            push(dozer, driver, 9.0, Machine.SECONDARY);
            double up = helper.relativeVec(dozer.position()).y;
            check(helper, up >= flat + 2.0, "and back up: " + flat + " to " + up);
            helper.succeed();
        } finally {
            leave(helper, driver);
        }
    }

    // ---- the wheel loader ----

    @GameTest(template = SITE, timeoutTicks = 40, skyAccess = true)
    public static void wheelLoaderScoopsAndTips(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        try {
            ground(helper, Blocks.STONE);
            fill(helper, CX - 2, ON, 16, CX + 2, ON + 1, 21, Blocks.GRAVEL);
            CarEntity loader = drive(helper, CarType.WHEEL_LOADER, driver, CX + 0.5, 8.5, 0.0F);
            check(helper, Hitching.available(loader, driver) == Hitching.Action.BUCKET_DOWN, "G lowers the bucket");
            loader.machine().toggle(driver);
            push(loader, driver, 10.0, 0);
            int scooped = count(loader);
            check(helper, scooped >= 30 && loader.bed().getItem(0).is(Items.GRAVEL), "gravel in the bucket: " + scooped + " " + loader.bed().getItem(0));
            for (int x = CX - 1; x <= CX + 1; x++) {
                helper.assertBlockPresent(Blocks.STONE, new BlockPos(x, TOP, 17)); // the ground under the pile isn't its business
            }
            Vec3 ahead = new Vec3(CX + 0.5, ON + 2.0, 40.0);
            work(helper, loader, driver, ahead, Machine.SECONDARY, 1);
            work(helper, loader, driver, ahead, 0, 60);
            check(helper, loader.machine().flag(Machine.RAISED) && loader.machine().height(1.0F) > 3.0F, "the bucket's up: " + loader.machine().height(1.0F));
            check(helper, count(loader) == scooped, "with it all in");
            Vec3 at = helper.relativeVec(loader.position());
            CarEntity truck = park(helper, CarType.DUMP_TRUCK, driver, at.x, at.z + 5.0, 90.0F);
            work(helper, loader, driver, ahead, Machine.PRIMARY, 80);
            check(helper, count(loader) == 0 && count(truck) == scooped, "tipped into the truck: " + count(loader) + " left, " + count(truck) + " in it");
            work(helper, loader, driver, ahead, 0, 2);
            loader.machine().toggle(driver);
            check(helper, !loader.machine().working(), "G puts it away");
            helper.succeed();
        } finally {
            leave(helper, driver);
        }
    }

    // ---- the crane ----

    @GameTest(template = SITE, timeoutTicks = 60, skyAccess = true)
    public static void craneMovesAChestWithWhatsInIt(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        ServerPlayer other = join(helper);
        try {
            ground(helper, Blocks.STONE);
            BlockPos from = new BlockPos(CX, ON, 22);
            helper.setBlock(from, Blocks.CHEST);
            ((ChestBlockEntity) helper.getBlockEntity(from)).setItem(4, new ItemStack(Items.DIAMOND, 7));
            CarEntity crane = drive(helper, CarType.CRANE, driver, CX + 0.5, 12.5, 0.0F);
            standStill(crane);
            check(helper, Hitching.available(crane, driver) == Hitching.Action.CRANE_START, "G sets it up");
            crane.machine().toggle(driver);
            check(helper, crane.machine().working() && crane.machine().anchored(), "on its outriggers");
            Vec3 chest = new Vec3(CX + 0.5, ON + 0.8, 22.5);
            work(helper, crane, driver, chest, 0, 120);
            check(helper, !crane.machine().carrying(), "it waits to be told");
            work(helper, crane, driver, chest, Machine.PRIMARY, 60);
            check(helper, crane.machine().carrying() && ((Crane) crane.machine()).block().is(Blocks.CHEST), "the chest's on the hook");
            helper.assertBlockPresent(Blocks.AIR, from);
            check(helper, helper.getEntities(net.minecraft.world.entity.EntityType.ITEM).isEmpty(), "nothing spilled out of it");
            check(helper, AdvancementGameTests.earned(driver, "heavy_lifting"), "Heavy Lifting earned");
            crane.machine().toggle(driver);
            check(helper, crane.machine().working(), "it won't fold up with something on the hook");

            // What's on the hook is saved with the crane.
            CompoundTag saved = new CompoundTag();
            crane.machine().save(saved);
            check(helper, saved.contains("Hook") && saved.getCompound("Inside").toString().contains("diamond"), "saved, diamonds and all: " + saved);
            crane.machine().load(saved);

            Vec3 to = new Vec3(CX + 9.5, ON, 14.5);
            work(helper, crane, driver, to, 0, 120);
            work(helper, crane, driver, to, Machine.SECONDARY, 120);
            BlockPos put = new BlockPos(CX + 9, ON, 14);
            check(helper, !crane.machine().carrying(), "set down");
            helper.assertBlockPresent(Blocks.CHEST, put);
            ItemStack inside = ((ChestBlockEntity) helper.getBlockEntity(put)).getItem(4);
            check(helper, inside.is(Items.DIAMOND) && inside.getCount() == 7, "with the diamonds still in it: " + inside);
            helper.succeed();
        } finally {
            leave(helper, driver, other);
        }
    }

    @GameTest(template = SITE, timeoutTicks = 60, skyAccess = true)
    public static void craneMovesACar(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        ServerPlayer other = join(helper);
        try {
            ground(helper, Blocks.STONE);
            CarEntity crane = drive(helper, CarType.CRANE, driver, CX + 0.5, 12.5, 0.0F);
            standStill(crane);
            CarEntity car = park(helper, CarType.SEDAN, other, CX + 0.5, 24.5, 90.0F);
            car.setLocked(true);
            crane.machine().toggle(driver);
            Vec3 roof = new Vec3(CX + 0.5, ON + 1.2, 24.5);
            work(helper, crane, driver, roof, 0, 120);
            work(helper, crane, driver, roof, Machine.PRIMARY, 60);
            check(helper, !crane.machine().carrying(), "it won't take someone's locked car");
            car.setLocked(false);
            work(helper, crane, driver, roof, 0, 2);
            work(helper, crane, driver, roof, Machine.PRIMARY, 60);
            check(helper, car.getVehicle() == crane && ((Crane) crane.machine()).vehicle() == car, "the car's on the hook");
            check(helper, crane.getControllingPassenger() == driver, "and the driver still drives");
            Vec3 to = new Vec3(CX - 9.5, ON, 14.5);
            work(helper, crane, driver, to, 0, 120);
            crane.positionRider(car);
            check(helper, helper.relativeVec(car.position()).y > ON + 0.5, "swinging clear of the ground: " + helper.relativeVec(car.position()));
            work(helper, crane, driver, to, Machine.SECONDARY, 120);
            Vec3 down = helper.relativeVec(car.position());
            check(helper, !car.isPassenger() && Math.abs(down.y - ON) < 0.5 && Math.hypot(down.x - to.x, down.z - to.z) < 1.5, "set down there: " + down);
            check(helper, car.condition().get(CarCondition.Part.BODY) > 0.99F, "without a scratch");
            work(helper, crane, driver, to, 0, 2);
            crane.machine().toggle(driver);
            check(helper, !crane.machine().working(), "and it folds away");
            helper.succeed();
        } finally {
            leave(helper, driver, other);
        }
    }
}
