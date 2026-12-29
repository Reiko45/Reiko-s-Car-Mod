package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.keyrack.KeyRackBlock;
import com.reiko.cars.keyrack.KeyRackBlockEntity;
import com.reiko.cars.lift.StorageDeckEntity;
import com.reiko.cars.lift.StorageLiftBlock;
import com.reiko.cars.lift.StorageLiftBlockEntity;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.CarRegister;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.logbook.Logbook.How;
import com.reiko.cars.logbook.Logbook.Kind;
import com.reiko.cars.logbook.LogbookItem;
import com.reiko.cars.network.CollectionActionPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** A garage with more than one car in it: the Storage Lift, the Key Rack and the Logbook. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CollectionGameTests {
    private static final String EMPTY = "empty";
    /** The first post: the others are to the east and the north. */
    private static final BlockPos POST = new BlockPos(2, 0, 9);
    /** How long a deck takes to go up one storey, and to go up two. */
    private static final int ONE = (int) Math.ceil((StorageLiftBlockEntity.STOREY - StorageLiftBlockEntity.THICK) / StorageLiftBlockEntity.PACE) + 3;
    private static final int TWO = ONE * 2;

    private CollectionGameTests() {
    }

    private static <T extends Entity> List<T> near(GameTestHelper helper, Class<T> type) {
        return helper.getLevel().getEntitiesOfClass(type, new AABB(helper.absolutePos(POST)).inflate(8.0, 12.0, 8.0));
    }

    private static StorageLiftBlockEntity lift(GameTestHelper helper, int decks) {
        ModBlocks.STORAGE_LIFT.get().putUp(helper.getLevel(), helper.absolutePos(POST), Direction.NORTH);
        StorageLiftBlockEntity lift = (StorageLiftBlockEntity) helper.getBlockEntity(POST);
        for (int i = 1; i < decks; i++) {
            lift.extend();
        }
        return lift;
    }

    /** Parks {@code car} on the top one of the lift's decks that are down: {@code aside} blocks to the right of the middle, and {@code ahead} of it. */
    private static void park(CarEntity car, StorageLiftBlockEntity lift, double aside, double ahead) {
        int deck = 0;
        while (deck + 1 < lift.decks() && lift.isDown(deck + 1)) {
            deck++;
        }
        Vec3 middle = lift.middle();
        car.moveTo(middle.x + aside, middle.y + (lift.isDown(0) ? lift.top(deck) : 0.0), middle.z - ahead, 180.0F, 0.0F);
    }

    private static CarEntity car(GameTestHelper helper, CarType type, ServerPlayer owner) {
        CarEntity car = CarGameTests.car(helper, type);
        car.setOwner(owner);
        return car;
    }

    // ---- the storage lift ----

    /** All four posts go up, and higher with every deck; and when any of them goes, they all do, and as many lifts come out as went in. */
    @GameTest(template = EMPTY, timeoutTicks = 60, skyAccess = true)
    public static void storageLiftGoesUpWhole(GameTestHelper helper) {
        StorageLiftBlockEntity lift = lift(helper, 2);
        for (int corner = 0; corner < 4; corner++) {
            BlockPos foot = StorageLiftBlock.corner(helper.absolutePos(POST), Direction.NORTH, corner);
            for (int tier = 0; tier < 6; tier++) {
                BlockState state = helper.getLevel().getBlockState(foot.above(tier));
                check(helper, state.is(ModBlocks.STORAGE_LIFT.get()) && state.getValue(StorageLiftBlock.CORNER) == corner, "a post at corner " + corner + ", " + tier + " up");
                check(helper, StorageLiftBlock.lift(helper.getLevel(), state, foot.above(tier)) == lift, "that knows which lift it's part of");
            }
        }
        BlockPos far = StorageLiftBlock.corner(helper.absolutePos(POST), Direction.NORTH, 3);
        helper.runAfterDelay(25, () -> {
            check(helper, near(helper, StorageDeckEntity.class).size() == 4, "two decks to stand on, in halves: " + near(helper, StorageDeckEntity.class).size());
            helper.getLevel().destroyBlock(far.above(4), true);
        });
        helper.runAfterDelay(29, () -> {
            for (int corner = 0; corner < 4; corner++) {
                for (int tier = 0; tier < 6; tier++) {
                    check(helper, helper.getLevel().getBlockState(StorageLiftBlock.corner(helper.absolutePos(POST), Direction.NORTH, corner).above(tier)).isAir(), "it's all gone");
                }
            }
            int dropped = near(helper, ItemEntity.class).stream().map(ItemEntity::getItem).filter(stack -> stack.is(ModItems.STORAGE_LIFT.get())).mapToInt(ItemStack::getCount).sum();
            check(helper, dropped == 2, "two lifts drop, not " + dropped);
            check(helper, near(helper, StorageDeckEntity.class).isEmpty(), "and there's nothing left to stand on");
            helper.succeed();
        });
    }

    /** Up with a car, that nobody gets into there; something to stand on; not down on what's underneath; and down again. */
    @GameTest(template = EMPTY, timeoutTicks = 400, skyAccess = true)
    public static void storageLiftParksACar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player, other);
        StorageLiftBlockEntity lift = lift(helper, 1);
        CarEntity car = car(helper, CarType.SEDAN, player);
        CarEntity under = car(helper, CarType.SPORTS_CAR, player);
        under.moveTo(helper.absoluteVec(new Vec3(9.5, 0.0, 2.0)));
        Pig[] pig = new Pig[1];
        run(helper, done, () -> {
            player.moveTo(helper.absoluteVec(new Vec3(0.5, 0.0, 11.0)));
            other.moveTo(player.position());
            park(car, lift, 1.4, 0.0);
            lift.press(player);
            check(helper, !lift.isMoving() && !car.isStored(), "not with a car hanging over the edge");
            park(car, lift, 0.1, 0.2);
            car.setLocked(true);
            lift.press(other);
            check(helper, !lift.isMoving() && !car.isStored(), "and not with somebody else's");
            CarEntity crane = CarGameTests.car(helper, CarType.CRANE);
            check(helper, lift.refusal(crane, player) != null && lift.refusal(car, player) == null, "nor with a crane");
            crane.discard();
            lift.press(player);
            check(helper, lift.isMoving() && car.isStored() && lift.deckOf(car) == 0, "but its owner can");
        });
        helper.runAfterDelay(ONE, () -> run(helper, done, () -> {
            Vec3 middle = lift.middle();
            check(helper, lift.isUp(0) && !lift.isMoving() && Math.abs(car.getY() - middle.y - StorageLiftBlockEntity.STOREY) < 0.001, "it's right up: " + (car.getY() - middle.y));
            check(helper, Math.abs(car.getX() - middle.x - 0.1) < 0.001 && Math.abs(car.getZ() - middle.z + 0.2) < 0.001, "just where it was parked");
            check(helper, !car.isOnLift(), "but it's not up on a car lift, to be worked on");
            car.setLocked(false);
            car.interact(player, InteractionHand.MAIN_HAND);
            check(helper, !player.isPassenger(), "nobody gets in it up there");
            check(helper, CarRegister.Entry.of(car).place() == CarRegister.Place.LIFT && CarRegister.Entry.of(car).deck() == 1, "and it's down as being up there");
            pig[0] = EntityType.PIG.create(helper.getLevel());
            pig[0].moveTo(middle.x + 1.2, middle.y + 3.4, middle.z - 2.4);
            pig[0].setNoAi(false);
            helper.getLevel().addFreshEntity(pig[0]);
            under.moveTo(middle.x, middle.y, middle.z, 180.0F, 0.0F);
        }));
        helper.runAfterDelay(ONE + 20, () -> run(helper, done, () -> {
            check(helper, pig[0].getY() > lift.middle().y + 2.5, "its deck's something to stand on: " + (pig[0].getY() - lift.middle().y));
            pig[0].discard();
            check(helper, under.getY() < lift.middle().y + 0.1, "there's room for another car under it");
            lift.press(player);
            check(helper, !lift.isMoving(), "it doesn't come down on that");
            under.discard();
            Pig someone = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(4, 0, 6)); // (a player who isn't really there isn't found)
            someone.setPos(lift.middle());
            lift.press(player);
            check(helper, !lift.isMoving(), "or on anybody's head");
            someone.discard();
            lift.press(player);
            check(helper, lift.isMoving(), "otherwise it does");
        }));
        helper.runAfterDelay(ONE * 2 + 21, () -> {
            run(helper, done, () -> {
                check(helper, lift.isDown(0) && !car.isStored(), "it's down, and let go of");
                car.interact(player, InteractionHand.MAIN_HAND);
                check(helper, player.getVehicle() == car, "and it can be got into");
            });
            done.run();
            helper.succeed();
        });
    }

    /** The top deck goes up first, over the next; one that's over a car waits for it; and a lift that's saved comes back as it was. */
    @GameTest(template = EMPTY, timeoutTicks = 700, skyAccess = true)
    public static void storageLiftStacksCars(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable done = () -> leave(helper, player);
        StorageLiftBlockEntity lift = lift(helper, 2);
        CarEntity high = car(helper, CarType.SEDAN, player);
        CarEntity low = car(helper, CarType.HATCHBACK, player);
        low.moveTo(helper.absoluteVec(new Vec3(9.5, 0.0, 2.0)));
        run(helper, done, () -> {
            player.moveTo(helper.absoluteVec(new Vec3(0.5, 0.0, 11.0)));
            park(high, lift, 0.0, 0.0);
            check(helper, !lift.extend(player), "there's no putting another deck on over a car");
            lift.press(player);
            check(helper, lift.deckOf(high) == 1, "the first car's on the top deck");
        });
        helper.runAfterDelay(TWO, () -> run(helper, done, () -> {
            check(helper, lift.isUp(1) && lift.isDown(0) && Math.abs(high.getY() - lift.middle().y - 6.0) < 0.001, "six blocks up: " + (high.getY() - lift.middle().y));
            park(low, lift, 0.0, 0.0);
            check(helper, lift.bring(high.getUUID(), player) != null, "it can't come down onto the next one");
            lift.press(player);
            check(helper, lift.deckOf(low) == 0 && lift.isMoving(), "which goes up under it");
        }));
        helper.runAfterDelay(TWO + ONE, () -> run(helper, done, () -> {
            check(helper, lift.isUp(0) && lift.isUp(1), "they're both up");
            CompoundTag saved = lift.saveWithoutMetadata(helper.getLevel().registryAccess());
            StorageLiftBlockEntity again = new StorageLiftBlockEntity(lift.getBlockPos(), lift.getBlockState());
            again.loadWithComponents(saved, helper.getLevel().registryAccess());
            check(helper, again.decks() == 2 && again.isUp(0) && again.isUp(1) && again.deckOf(high) == 1 && again.deckOf(low) == 0, "and are when it's loaded again");
            check(helper, lift.bring(high.getUUID(), player) != null && !lift.isMoving(), "the high one waits for the low one");
            check(helper, lift.bring(low.getUUID(), player) == null && lift.isMoving(), "which comes when it's asked for");
        }));
        helper.runAfterDelay(TWO + ONE * 2 + 1, () -> run(helper, done, () -> {
            check(helper, lift.isDown(0) && !low.isStored() && high.isStored(), "down");
            low.discard();
            lift.press(player); // (nothing on it, so the next one comes down on it)
            check(helper, lift.isMoving() && !lift.isDown(1), "with nothing on that, the high one's next");
        }));
        helper.runAfterDelay(TWO * 2 + ONE * 2 + 2, () -> {
            run(helper, done, () -> check(helper, lift.isDown(0) && lift.isDown(1) && !high.isStored(), "and they're all down"));
            done.run();
            helper.succeed();
        });
    }

    /** A signal sends it up, and down when it goes off; a comparator says how far it's got; and it stops for a ceiling. */
    @GameTest(template = EMPTY, timeoutTicks = 300, skyAccess = true)
    public static void storageLiftTakesASignal(GameTestHelper helper) {
        StorageLiftBlockEntity lift = lift(helper, 1);
        BlockPos lever = POST.west();
        check(helper, helper.getBlockState(POST).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POST)) == 0, "it's down");
        helper.setBlock(lever, Blocks.REDSTONE_BLOCK);
        check(helper, lift.isMoving(), "a signal sets it off");
        helper.runAfterDelay(ONE, () -> {
            check(helper, lift.isUp(0), "and up it goes");
            check(helper, helper.getBlockState(POST).getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(POST)) == 15, "as a comparator can tell");
            helper.setBlock(lever, Blocks.AIR);
            check(helper, lift.isMoving(), "without one it comes down");
        });
        helper.runAfterDelay(ONE * 2, () -> {
            check(helper, lift.isDown(0), "all the way");
            helper.setBlock(new BlockPos(4, 2, 6), Blocks.STONE);
            lift.press(null);
        });
        helper.runAfterDelay(ONE * 3, () -> {
            check(helper, !lift.isMoving() && !lift.isUp(0) && lift.top(0) > 1.9 && lift.top(0) <= 2.0, "it stops under a ceiling: " + lift.top(0));
            helper.succeed();
        });
    }

    // ---- the key rack ----

    /** Keys go on the hook that's pointed at, and it's written down who takes them; and only its owner can use it, till they say otherwise. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void keyRackKeepsKeys(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        BlockPos at = new BlockPos(4, 1, 5);
        helper.setBlock(at.south(), Blocks.STONE);
        BlockState state = ModBlocks.KEY_RACK.get().defaultBlockState().setValue(KeyRackBlock.FACING, Direction.NORTH);
        helper.setBlock(at, state);
        CarEntity car = car(helper, CarType.SEDAN, player);
        CarEntity trouble = car(helper, CarType.PICKUP_TRUCK, player);
        trouble.moveTo(helper.absoluteVec(new Vec3(8.0, 0.0, 9.0)));
        run(helper, () -> leave(helper, player, other), () -> {
            KeyRackBlockEntity rack = (KeyRackBlockEntity) helper.getBlockEntity(at);
            rack.setOwner(player);
            BlockPos pos = helper.absolutePos(at);
            // Facing it, from the north, left's to the east.
            Vec3 corner = Vec3.atLowerCornerOf(pos);
            check(helper, KeyRackBlock.hook(state, pos, corner.add(1.0 - 3.2 / 16.0, 1.0 - 4.5 / 16.0, 0.9)) == 0, "the first hook's top left");
            check(helper, KeyRackBlock.hook(state, pos, corner.add(1.0 - 12.8 / 16.0, 1.0 - 13.0 / 16.0, 0.9)) == 11, "and the last's bottom right");
            check(helper, KeyRackBlock.hook(state, pos, corner.add(0.99, 0.5, 0.9)) == -1, "with none on its frame");
            CarGameTests.giveKey(player, car);
            ItemStack key = player.getInventory().items.stream().filter(stack -> stack.is(ModItems.CAR_KEY.get())).findFirst().orElseThrow();
            check(helper, rack.allows(player, false) && !rack.allows(other, false), "it's its owner's");
            check(helper, rack.hang(player, key, 5) && key.isEmpty() && rack.count() == 1 && CarKeys.fits(rack.keys().get(5), car.lockCode()), "the key's on its hook");
            check(helper, helper.getBlockState(at).getAnalogOutputSignal(helper.getLevel(), pos) == 1, "a comparator counts it");
            check(helper, rack.getUpdateTag(helper.getLevel().registryAccess()).toString().contains("car_key") && !rack.getUpdateTag(helper.getLevel().registryAccess()).toString().contains("" + car.lockCode()),
                    "clients see it, but not what'd let them make another");
            other.moveTo(Vec3.atCenterOf(pos));
            KeyRackBlockEntity.act(other, new CollectionActionPayload(CollectionActionPayload.Action.TAKE, Optional.of(pos), 5, car.getUUID(), ""));
            check(helper, rack.count() == 1, "nobody else can take it");
            rack.setShared(true);
            check(helper, rack.allows(other, false) && rack.take(other, 5), "it's anybody's when it's shared");
            check(helper, rack.count() == 0 && CarKeys.holds(other, car.lockCode()), "and they have it");
            CompoundTag saved = rack.saveWithoutMetadata(helper.getLevel().registryAccess());
            check(helper, saved.toString().contains(CarLog.name(other)), "and it's written down that they have");
            // Back it goes, anywhere on the board: to the hook it came off.
            ItemStack back = other.getMainHandItem();
            check(helper, rack.hang(other, back, -1) && !rack.keys().get(5).isEmpty(), "it goes back where it came from");
            for (int i = 1; i < KeyRackBlockEntity.HOOKS; i++) {
                check(helper, rack.hang(player, CarKeys.keyFor(trouble), 5), "and there's room for more");
            }
            check(helper, !rack.hang(player, CarKeys.keyFor(trouble), 5) && rack.count() == KeyRackBlockEntity.HOOKS, "till there's not");
            helper.getLevel().destroyBlock(pos, true);
            int keys = near(helper, ItemEntity.class).stream().map(ItemEntity::getItem).filter(stack -> stack.is(ModItems.CAR_KEY.get())).mapToInt(ItemStack::getCount).sum();
            check(helper, keys == KeyRackBlockEntity.HOOKS, "they all fall out of it: " + keys);
        });
        leave(helper, player, other);
        helper.succeed();
    }

    // ---- the logbook ----

    /** How far, who drove, whose it's been, what's been done to it: in the book, and still in it when the car's been picked up and put down. */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void logbookKeepsTrack(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        CarEntity car = car(helper, CarType.SEDAN, player);
        run(helper, () -> leave(helper, player, other), () -> {
            CarLog log = car.log();
            log.look();
            check(helper, log.owners().size() == 1 && log.owners().getFirst().how() == How.NEW && log.book().lines().getFirst().kind() == Kind.NEW, "it starts with its first owner");
            check(helper, log.book().isBlank(), "which isn't worth keeping by itself");
            for (int i = 0; i < 100; i++) {
                log.drove(player, 0.5);
            }
            log.drove(other, 30.0);
            check(helper, Math.abs(log.blocks() - 80.0) < 1.0E-6 && log.book().drivers().size() == 2 && log.lastDriver().equals(CarLog.name(other)), "80 blocks, by two drivers");
            check(helper, log.book().totals().topSpeed() > 0.49F && Math.abs(log.book().totals().longestTrip() - 50.0) < 1.0E-6, "the longest trip was 50 of them");
            log.drove(player, CarLog.MILE * 10.0);
            check(helper, log.book().lines().getLast().kind() == Kind.MILES, "ten miles is worth a line");
            // Paint, by whoever's hands were on it.
            log.look();
            log.hands(other);
            car.setColor(0x123456);
            log.look();
            Logbook.Line paint = log.book().lines().getLast();
            check(helper, paint.kind() == Kind.PAINT && paint.who().equals(CarLog.name(other)), "and so's a respray, and whose it was");
            car.setStripes(com.reiko.cars.custom.Examples.stripes("deuce_coupe"));
            log.look();
            check(helper, log.book().lines().getLast().what().getString().contains("" + car.stripes().pulls()), "and its pinstripes: " + log.book().lines().getLast().what().getString());
            log.crashed(0.6, 0.1);
            log.crashed(0.9, 0.1);
            check(helper, log.book().totals().crashes() == 1 && log.book().lines().getLast().kind() == Kind.CRASH && log.book().lines().getLast().number() == 0.9, "two bumps at once are one crash, the worst of them");
            CarLog.serviced(car, player, Component.literal("Oil change"));
            check(helper, log.book().lines().getLast().kind() == Kind.SERVICE, "a service");
            check(helper, log.note(player, "  Pulls to the left.  ") && !log.note(player, "   "), "a note, if it says something");
            log.changingHands(How.BOUGHT, 125_000L);
            car.setOwner(other);
            log.look();
            check(helper, log.owners().size() == 2 && log.owners().getLast().price() == 125_000L && log.book().lines().getLast().kind() == Kind.BOUGHT, "sold, and for how much");
            car.setOwner(player);
            log.look();
            check(helper, log.owners().getLast().how() == How.GIVEN, "and given back");
            // Picked up, and put down again.
            Logbook book = log.book();
            ItemStack item = car.toItem();
            check(helper, book.equals(item.get(ModDataComponents.LOGBOOK.get())), "it's on the item");
            CompoundTag tag = new CompoundTag();
            car.saveWithoutId(tag);
            CarEntity again = ModEntities.car(CarType.SEDAN).create(helper.getLevel());
            again.load(tag);
            check(helper, again.log().book().equals(book) && Math.abs(again.odometer() - book.blocks()) < 1.0, "and it's saved with the car");
            again.discard();
            tag.remove("Log");
            CarEntity before = ModEntities.car(CarType.SEDAN).create(helper.getLevel());
            before.load(tag);
            before.log().look();
            check(helper, before.log().owners().getFirst().how() == How.ALREADY, "a car from before there were logbooks starts one");
            before.discard();
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            Logbook.STREAM_CODEC.encode(buf, book);
            check(helper, Logbook.STREAM_CODEC.decode(buf).equals(book), "it reads the same to a client");
            check(helper, LogbookItem.canRead(car, player), "its owner can read it");
            car.setLocked(true);
            check(helper, !LogbookItem.canRead(car, other), "nobody else can, when it's locked");
            car.setSalePrice(100L);
            check(helper, LogbookItem.canRead(car, other), "unless it's for sale");
        });
        leave(helper, player, other);
        helper.succeed();
    }

    /** However much happens to a car, the book's never more than full, and its first line's never torn out. */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void logbookFillsUp(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CarEntity car = car(helper, CarType.SEDAN, player);
        run(helper, () -> leave(helper, player), () -> {
            car.log().look();
            CarLog.serviced(car, player, Component.literal("The one that matters"));
            for (int i = 0; i < 400; i++) {
                car.log().write(i % 3 == 0 ? Kind.NOTE : Kind.PAINT, Component.literal("" + i), "", -1.0);
            }
            List<Logbook.Line> lines = car.log().book().lines();
            check(helper, lines.size() == Logbook.MOST_LINES && lines.getFirst().kind() == Kind.NEW, "it's full: " + lines.size());
            check(helper, lines.getLast().what().getString().equals("399"), "with the latest at the end");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's done to a custom car's parts is written down once it's been finished, but not every part that went into it. */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void logbookOfABuild(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = (CustomCar) car(helper, CarType.MIDSIZE_FRAME, player);
        run(helper, () -> leave(helper, player), () -> {
            CarLog log = car.log();
            log.look();
            check(helper, log.owners().getFirst().how() == How.BUILT, "it starts as a frame");
            int before = log.book().lines().size();
            car.setBuild(Examples.of(CarType.MIDSIZE_FRAME).without(PartSlot.HOOD));
            log.look();
            check(helper, log.book().lines().size() == before, "all that goes into it isn't written down");
            log.built(player);
            log.look();
            check(helper, log.book().lines().getLast().kind() == Kind.BUILT, "that it's finished is");
            log.built(player);
            car.setBuild(Examples.of(CarType.MIDSIZE_FRAME));
            log.look();
            Logbook.Line hood = log.book().lines().getLast();
            check(helper, hood.kind() == Kind.PARTS && hood.number() == 1.0, "and what's fitted after that");
            car.setBuild(car.build().without(PartSlot.ENGINE).without(PartSlot.HOOD));
            log.look();
            check(helper, log.book().lines().getLast().kind() == Kind.STRIPPED && log.book().lines().getLast().number() == 2.0, "or taken off");
            check(helper, log.book().lines().stream().filter(line -> line.kind() == Kind.BUILT).count() == 1, "it's only built once");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Everybody's cars are in the register while they're out in the world, for the Logbook's list and the Key Rack's. */
    @GameTest(template = EMPTY, timeoutTicks = 40)
    public static void registerKnowsWhereCarsAre(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CarEntity car = car(helper, CarType.CONVERTIBLE, player);
        run(helper, () -> leave(helper, player), () -> {
            CarRegister register = CarRegister.get(helper.getLevel().getServer());
            CarGameTests.giveKey(player, car);
            CarRegister.note(car);
            CarRegister.Entry entry = register.find(car.getUUID());
            check(helper, entry != null && register.fits(car.lockCode()) == entry && register.collection(player).equals(List.of(entry)), "it's its owner's, and its key finds it");
            CompoundTag saved = register.save(new CompoundTag(), helper.getLevel().registryAccess());
            check(helper, saved.toString().contains(entry.ownerName()), "it's saved");
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            CarRegister.Entry.STREAM_CODEC.encode(buf, entry);
            check(helper, CarRegister.Entry.STREAM_CODEC.decode(buf).lock() == 0L, "a client isn't told its lock");
            car.discard();
            check(helper, register.find(car.getUUID()) == null, "and once it's picked up it's off the list");
        });
        leave(helper, player);
        helper.succeed();
    }
}
