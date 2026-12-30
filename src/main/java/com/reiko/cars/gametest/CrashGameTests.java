package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.crash.Airbags;
import com.reiko.cars.crash.Belt;
import com.reiko.cars.crash.Contact;
import com.reiko.cars.crash.Crack;
import com.reiko.cars.crash.Crashes;
import com.reiko.cars.crash.Occupants;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Deeper crashes: metal folded up where it was hit, cracks that run on, both cars damaged, and what belts and airbags do for the people inside. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CrashGameTests {
    private static final String YARD = "yard";
    private static final String EMPTY = "empty";

    private CrashGameTests() {
    }

    private static float deep(CarEntity car, int spot) {
        return PanelWork.at(car.condition().damage(), spot, BodyShop.seed(car)).metal();
    }

    private static CustomCar custom(GameTestHelper helper, CarType type, Build build, double x, double z) {
        CustomCar car = (CustomCar) ModEntities.car(type).create(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(x, 1.0, z));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        car.setBuild(build);
        helper.getLevel().addFreshEntity(car);
        return car;
    }

    private static Build with(Build build, PartSlot slot, String part) {
        return build.with(slot, Fitted.tight(CustomParts.get(part)));
    }

    /** Gets {@code player} into {@code car}, in good health and able to be hurt. */
    private static void ride(ServerPlayer player, CarEntity car, boolean belt) {
        player.setGameMode(GameType.SURVIVAL);
        player.stopRiding();
        player.setHealth(20.0F);
        player.invulnerableTime = 0;
        // (Nobody can be hurt for their first three seconds in a world.)
        ObfuscationReflectionHelper.setPrivateValue(ServerPlayer.class, player, 0, "spawnInvulnerableTime");
        player.startRiding(car, true);
        if (belt) {
            Occupants.buckle(player, true);
        }
    }

    /** A post on the car's left, off the ground, marks its left; a wall marks all of it; and with nothing there, it's as it always was. */
    @GameTest(template = YARD, timeoutTicks = 40)
    public static void metalFoldsWhereItWasHit(GameTestHelper helper) {
        CarEntity post = vehicle(helper, CarType.SEDAN, 4.0, 4.0);
        // (It faces +z, so its left is +x. Its front's 1.75 blocks ahead.)
        helper.setBlock(new BlockPos(4, 1, 6), Blocks.OAK_FENCE);
        helper.setBlock(new BlockPos(4, 2, 6), Blocks.OAK_FENCE);
        Contact contact = Contact.find(post, 0.0);
        check(helper, contact != null && contact.struck() == null && contact.hit().z() == 1.0F && contact.hit().width() < 0.35F && contact.hit().x() < -0.2F,
                "it's found the post, on its left: " + contact);
        post.crash(0.7, 0.0);
        int first = PanelWork.first(Zone.FRONT);
        int columns = PanelWork.columns(Zone.FRONT);
        float left = 0.0F;
        float right = 0.0F;
        for (int i = 0; i < PanelWork.count(Zone.FRONT); i++) {
            int column = PanelWork.column(first + i);
            left += column < columns / 2 ? deep(post, first + i) : 0.0F;
            right += column >= columns / 2 ? deep(post, first + i) : 0.0F;
        }
        check(helper, Math.abs(left - right) > 0.3F * Math.max(left, right), "one side of its nose took it: " + left + " and " + right);

        CarEntity wall = vehicle(helper, CarType.SEDAN, 4.0, 14.0);
        for (int x = 1; x <= 7; x++) {
            helper.setBlock(new BlockPos(x, 1, 16), Blocks.STONE);
            helper.setBlock(new BlockPos(x, 2, 16), Blocks.STONE);
        }
        Contact flat = Contact.find(wall, 0.0);
        check(helper, flat != null && flat.hit().width() > 0.95F && Math.abs(flat.hit().x()) < 0.05F, "a wall's all of it: " + flat);
        check(helper, Contact.find(wall, Mth.PI) == null, "there's nothing behind it");
        helper.succeed();
    }

    /** Run into another car and both are bent, where they met. */
    @GameTest(template = YARD, timeoutTicks = 40)
    public static void bothCarsAreDamaged(GameTestHelper helper) {
        CarEntity by = vehicle(helper, CarType.SEDAN, 4.0, 4.0);
        CarEntity other = vehicle(helper, CarType.PICKUP_TRUCK, 4.0, 7.8);
        Contact contact = Contact.find(by, 0.0);
        check(helper, contact != null && contact.struck() == other, "it's the pickup it's hit: " + contact);
        by.crash(0.8, 0.0);
        CarDamage mine = by.condition().damage();
        CarDamage theirs = other.condition().damage();
        check(helper, mine.front() > 0.5F && mine.rear() == 0.0F, "its own front: " + mine);
        check(helper, theirs.rear() > 0.2F && theirs.rear() < mine.front() && theirs.front() < 0.01F, "and the pickup's tail, not as badly: " + theirs);
        CarEntity side = vehicle(helper, CarType.SEDAN, 4.0, 20.0);
        CarEntity across = vehicle(helper, CarType.SEDAN, 4.0, 22.9);
        across.setYRot(90.0F);
        across.setPos(across.position());
        side.crash(0.8, 0.0);
        CarDamage flank = across.condition().damage();
        check(helper, Math.max(flank.left(), flank.right()) > 0.2F && flank.front() < 0.05F && flank.rear() < 0.05F, "a car across the road's hit in the side: " + flank);
        helper.succeed();
    }

    /** A crack starts where the metal was hit, runs on as the car's driven and jolted, and goes with the window. */
    @GameTest(template = YARD, timeoutTicks = 40)
    public static void cracksRunOn(GameTestHelper helper) {
        for (int i = 0; i < 65536; i += 251) {
            Crack crack = Crack.unpack(i, 7L);
            check(helper, i == 0 || Crack.unpack(crack.pack(), 7L).equals(crack), "a crack packs into 16 bits: " + crack);
        }
        CarEntity car = vehicle(helper, CarType.SEDAN, 4.0, 4.0);
        car.setCondition(car.condition().withDamage(CarDamage.NONE.withCrack(CarDamage.WINDSHIELD, new Crack(0.3F, 0.2F, 2, false, 1))));
        long seed = BodyShop.seed(car);
        CarDamage cracked = car.condition().damage();
        check(helper, cracked.window(CarDamage.WINDSHIELD) == CarDamage.CRACKED && cracked.crack(CarDamage.WINDSHIELD, seed).grown() == 2, "a small one: " + cracked);
        // (It runs on by chance, every 1,600 blocks or so for any one window: this far, it has to have.)
        for (int i = 0; i < 40000; i++) {
            Crashes.drove(car, 1.0);
        }
        CarDamage driven = car.condition().damage();
        check(helper, driven.window(CarDamage.WINDSHIELD) == CarDamage.CRACKED && driven.crack(CarDamage.WINDSHIELD, seed).grown() > 2, "40 km on it's longer: " + driven);
        Crashes.landed(car, 0.9);
        Crashes.landed(car, 0.9);
        for (int i = 0; i < 12; i++) {
            Crashes.landed(car, 1.2);
        }
        check(helper, car.condition().damage().window(CarDamage.WINDSHIELD) == CarDamage.SHATTERED, "and a few hard landings bring it down: " + car.condition().damage());
        CarDamage mended = cracked.withWindow(CarDamage.WINDSHIELD, CarDamage.WHOLE);
        check(helper, mended.isNone() && mended.cracks() == 0L, "a new window has none: " + mended);

        // Saved and sent as it is, with its airbags.
        CarDamage all = cracked.withBags(Airbags.DRIVER | Airbags.LEFT).withDent(Zone.LEFT, 0.4F);
        ByteBuf buffer = Unpooled.buffer();
        CarDamage.STREAM_CODEC.encode(buffer, all);
        check(helper, CarDamage.STREAM_CODEC.decode(buffer).equals(all), "sent: " + all);
        check(helper, CarDamage.CODEC.encodeStart(NbtOps.INSTANCE, all).flatMap(tag -> CarDamage.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(all), "saved");
        helper.succeed();
    }

    /** The numbers: a belt matters most, then an airbag, a harness holds best, and a slow bump hurts nobody. */
    @GameTest(template = EMPTY)
    public static void beltsAndAirbagsHelp(GameTestHelper helper) {
        double loose = Occupants.hurt(1.0, 0.0, Belt.NONE, 0.0, false);
        double lap = Occupants.hurt(1.0, 0.0, Belt.LAP, 0.0, false);
        double three = Occupants.hurt(1.0, 0.0, Belt.THREE_POINT, 0.0, false);
        double tight = Occupants.hurt(1.0, 0.0, Belt.THREE_POINT, CustomParts.get("belts_tension").stat("tight"), false);
        double harness = Occupants.hurt(1.0, 0.0, Belt.HARNESS, 0.0, false);
        check(helper, loose > lap && lap > three && three > tight && three > harness, "loose " + loose + ", lap " + lap + ", three-point " + three + ", tight " + tight + ", harness " + harness);
        check(helper, loose > 12.0 && three < 5.0, "45 mph into a wall is most of your hearts without one, and a couple with");
        check(helper, Occupants.hurt(1.0, 0.0, Belt.NONE, 0.0, true) < lap + 1.0 && Occupants.hurt(1.0, 0.0, Belt.THREE_POINT, 0.0, true) < three, "an airbag helps either way");
        check(helper, Occupants.hurt(0.3, 0.0, Belt.NONE, 0.0, false) == 0.0, "a bump at 13 mph hurts nobody");
        check(helper, Occupants.hurt(1.0, Math.PI, Belt.NONE, 0.0, false) < loose, "from behind, the seat takes some of it");
        helper.succeed();
    }

    /** Belted in, in a car with airbags: they go off, once, and you're hardly hurt. With nothing on, in one without, you leave by the windshield. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void whatHappensToThePeopleInside(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer friend = join(helper);
        Runnable away = () -> leave(helper, player, friend);
        CarEntity sedan = vehicle(helper, CarType.SEDAN, 4.0, 4.0);
        CarEntity muscle = vehicle(helper, CarType.MUSCLE_CAR, 4.0, 12.0);
        CarEntity bike = vehicle(helper, CarType.SPORT_BIKE, 4.0, 20.0);
        run(helper, away, () -> {
            ride(player, sedan, true);
            check(helper, sedan.isBuckled(0) && Belt.holds(sedan, player) && earned(player, "click_it"), "the belt's on");
            check(helper, Airbags.ready(sedan) == Airbags.ALL, "four airbags");
            sedan.crash(1.0, 0.0);
            CarDamage damage = sedan.condition().damage();
            check(helper, damage.bags() == (Airbags.DRIVER | Airbags.PASSENGER), "the front two went off: " + damage);
            check(helper, player.getVehicle() == sedan && player.getHealth() > 16.0F && player.getHealth() < 20.0F, "shaken, but fine: " + player.getHealth());
            check(helper, earned(player, "face_first") && earned(player, "saved_by_the_belt") && !earned(player, "should_have_buckled_up"), "two for that");
            check(helper, Airbags.ready(sedan) == (Airbags.LEFT | Airbags.RIGHT), "those only go off once");

            ride(player, muscle, false);
            check(helper, Occupants.isLoose(muscle, player) && Airbags.fitted(muscle) == 0, "no belt on, and no airbags in one that old");
            muscle.crash(1.0, 0.0);
            check(helper, !player.isPassenger() && player.getHealth() < 9.0F && player.isAlive(), "out through the glass: " + player.getHealth());
            check(helper, player.getDeltaMovement().dot(muscle.forward()) > 0.3 && muscle.condition().damage().window(CarDamage.WINDSHIELD) == CarDamage.SHATTERED, "the way it was going");
            check(helper, earned(player, "should_have_buckled_up"), "and there's one for that");

            ride(player, muscle, true);
            check(helper, !friend.isPassenger() && friend.startRiding(muscle, true) && !muscle.isBuckled(1), "a friend beside them, who hasn't");
            player.stopRiding();
            check(helper, muscle.seatOf(friend) == 0 && !muscle.isBuckled(0), "it was the one who's got out whose belt was on");
            friend.stopRiding();

            ride(player, bike, false);
            check(helper, Belt.at(bike, 0) == Belt.NONE, "there's no belt on a motorcycle");
            bike.crash(0.6, 0.0);
            check(helper, !player.isPassenger() && player.getHealth() < 20.0F && earned(player, "over_the_handlebars"), "off over the front: " + player.getHealth());

            // An animal that's been put in is strapped in by whoever did it.
            Cow cow = EntityType.COW.create(helper.getLevel());
            cow.moveTo(sedan.position());
            helper.getLevel().addFreshEntity(cow);
            check(helper, cow.startRiding(sedan, true) && Belt.holds(sedan, cow), "the cow's held in");
            cow.discard();
        });
        away.run();
        helper.succeed();
    }

    /** A custom car has what it's built with: the belts in its seats, better ones, and airbags in the wheel, packed again with a charge each. */
    @GameTest(template = YARD, timeoutTicks = 40)
    public static void beltsAndAirbagsAreParts(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Build plain = Examples.of(CarType.MIDSIZE_FRAME).without(PartSlot.SEAT_BELTS).without(PartSlot.AIRBAGS);
            CustomCar car = custom(helper, CarType.MIDSIZE_FRAME, plain, 4.0, 4.0);
            check(helper, Belt.at(car, 0) == Belt.LAP && Airbags.fitted(car) == 0, "a lap belt, and no airbags");
            car.setBuild(with(plain, PartSlot.SEATS, "seat_race"));
            check(helper, Belt.at(car, 0) == Belt.HARNESS, "racing seats have a harness");
            Build safe = with(with(plain, PartSlot.SEAT_BELTS, "belts_tension"), PartSlot.AIRBAGS, "airbag_curtains");
            car.setBuild(safe);
            check(helper, Belt.at(car, 0) == Belt.THREE_POINT && Airbags.fitted(car) == Airbags.ALL, "better belts, and all four airbags");
            for (PartSlot slot : new PartSlot[] {PartSlot.SEAT_BELTS, PartSlot.AIRBAGS}) {
                for (CarType type : CarType.values()) {
                    if (type.isCustom() && FrameKind.of(type).takes(slot, CustomParts.get(slot == PartSlot.AIRBAGS ? "airbag_front" : "belts_three"))) {
                        check(helper, !type.isLittle(), "not on a motorcycle: " + type);
                    }
                }
            }
            check(helper, PartSlot.of(PartKind.AIRBAGS).getFirst() == PartSlot.AIRBAGS && PartSlot.of(PartKind.BELTS).getFirst() == PartSlot.SEAT_BELTS, "a place for each");

            car.crash(0.7, Mth.HALF_PI);
            check(helper, car.condition().damage().bags() == Airbags.LEFT, "hit in its left, the left one came down: " + car.condition().damage());
            car.crash(0.7, 0.0);
            check(helper, Integer.bitCount(Airbags.blown(car)) == 3, "and then the front two");
            player.setGameMode(GameType.SURVIVAL);
            player.moveTo(car.position().add(2.0, 0.0, 0.0));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.AIRBAG_CHARGE.get(), 5));
            for (int left = 2; left >= 0; left--) {
                check(helper, car.interact(player, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME && Integer.bitCount(Airbags.blown(car)) == left, left + " to go");
            }
            check(helper, player.getMainHandItem().getCount() == 2 && car.condition().damage().bags() == 0, "a charge each");
            check(helper, Airbags.useOn(car, player, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME && player.getMainHandItem().getCount() == 2, "none's wasted");

            // Saved with the car, belts and all.
            ride(player, car, true);
            CompoundTag saved = new CompoundTag();
            car.saveWithoutId(saved);
            CustomCar copy = custom(helper, CarType.MIDSIZE_FRAME, plain, 4.0, 14.0);
            copy.load(saved);
            check(helper, copy.isBuckled(0) && copy.build().has(PartSlot.AIRBAGS), "saved and loaded");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A quad's and a snowmobile's riders come off like a motorcycle's; what a kart or a buggy has to hold you goes by its seat. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void toysCrashTheirOwnWay(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            int row = 0;
            for (CarType type : new CarType[] {CarType.QUAD_FRAME, CarType.MOUNTAIN_SLED_FRAME}) {
                CustomCar toy = custom(helper, type, Examples.of(type), 4.0, 4.0 + 6.0 * row++);
                ride(player, toy, true);
                check(helper, Belt.at(toy, 0) == Belt.NONE && !toy.isBuckled(0) && Airbags.fitted(toy) == 0, "nothing to do up on " + type);
                toy.crash(0.6, 0.0);
                check(helper, !player.isPassenger() && player.isAlive() && player.getHealth() < 20.0F, "off over the front of " + type + ": " + player.getHealth());
                toy.discard();
            }
            check(helper, earned(player, "over_the_handlebars"), "as off a motorcycle");
            Object[][] seats = {{"bucket_shell", Belt.NONE}, {"bucket_plush", Belt.LAP}, {"bucket_suspension", Belt.HARNESS}};
            float left = 0.0F;
            for (Object[] seat : seats) {
                CustomCar buggy = custom(helper, CarType.SANDRAIL_FRAME, with(Examples.of(CarType.SANDRAIL_FRAME), PartSlot.SEATS, (String) seat[0]), 4.0, 18.0);
                ride(player, buggy, true);
                check(helper, Belt.at(buggy, 0) == seat[1] && Belt.holds(buggy, player) == (seat[1] != Belt.NONE), seat[0] + " has " + Belt.at(buggy, 0));
                buggy.crash(0.65, 0.0);
                check(helper, player.getVehicle() == buggy && player.getHealth() > left, "the better it holds you, the less it hurts: " + player.getHealth() + " in " + seat[0]);
                left = player.getHealth();
                player.stopRiding();
                buggy.discard();
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** All six fit every frame that takes them, and each can be put in by hand. */
    @GameTest(template = EMPTY)
    public static void theyFitEveryFrame(GameTestHelper helper) {
        int frames = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isLittle() || type.isFarmFrame()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            for (String id : new String[] {"belts_three", "belts_tension", "belts_harness", "airbag_driver", "airbag_front", "airbag_curtains"}) {
                CustomPart part = CustomParts.get(id);
                PartSlot slot = PartSlot.of(part.kind()).getFirst();
                check(helper, frame.takes(slot, part), id + " on " + type);
                Build build = with(Examples.of(type), slot, id);
                check(helper, !com.reiko.cars.custom.Layout.of(frame.shaped(build.work()), build).pieces(slot, part).isEmpty(), id + " has a shape on " + type);
            }
            frames++;
        }
        check(helper, frames >= 15, "every frame: " + frames);
        helper.succeed();
    }
}
