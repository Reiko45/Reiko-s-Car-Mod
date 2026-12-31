package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.close;
import static com.reiko.cars.gametest.CarGameTests.facing;
import static com.reiko.cars.gametest.CarGameTests.flatDistance;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;
import static com.reiko.cars.gametest.CustomCarGameTests.fit;
import static com.reiko.cars.gametest.CustomCarGameTests.item;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.custom.TrailerStats;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.trailer.Livestock;
import com.reiko.cars.trailer.TrailerType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Trailers built by hand: building every sort bolt by bolt, what they take, what pulls them, and how they carry it. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CustomTrailerGameTests {
    private static final String EMPTY = "empty";

    private CustomTrailerGameTests() {
    }

    private static List<TrailerType> frames() {
        return Arrays.stream(TrailerType.values()).filter(type -> type.isCustom() && !type.isImplement()).toList();
    }

    /** A trailer on {@code type}'s frame in the yard, its middle at ({@code x}, {@code z}), facing south as {@link CarGameTests#vehicle} does. */
    static CustomTrailer trailer(GameTestHelper helper, TrailerType type, Build build, double x, double z) {
        CustomTrailer trailer = (CustomTrailer) ModEntities.trailer(type).create(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(x, 1.0, z));
        trailer.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        trailer.setBuild(build);
        helper.getLevel().addFreshEntity(trailer);
        return trailer;
    }

    static CustomTrailer example(GameTestHelper helper, String id, double x, double z) {
        ExampleTrailers.Example example = ExampleTrailers.get(id);
        return trailer(helper, example.type(), example.build(), x, z);
    }

    /** {@code trailer}, stood behind {@code tractor} with its coupler where it's hitched. */
    static void bringUp(CustomTrailer trailer, CarEntity tractor) {
        TrailerType type = trailer.trailerType();
        Vec3 at = tractor.hitchPoint(type).subtract(tractor.forward().scale(trailer.couplerForward()));
        trailer.moveTo(at.x, tractor.getY(), at.z, tractor.getYRot(), 0.0F);
    }

    static CustomCar truck(GameTestHelper helper, CarType frame, double x, double z, String... more) {
        CustomCar truck = (CustomCar) vehicle(helper, frame, x, z);
        Build build = Examples.of(frame);
        for (String part : more) {
            CustomPart added = CustomParts.get(part);
            build = build.with(PartSlot.of(added.kind()).getFirst(), Fitted.tight(added));
        }
        truck.setBuild(build);
        truck.setFuel(truck.tankCapacity());
        truck.setCharge(1.0F);
        return truck;
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    private static int onGround(GameTestHelper helper, net.minecraft.world.item.Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2.0), drop -> drop.getItem().is(item)).stream()
                .mapToInt(drop -> drop.getItem().getCount()).sum();
    }

    // ---- building one ----

    /** Every example, built from the bare frame a part at a time in any order that works, and taken apart to nothing again. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void everyTrailerBuildsByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            for (ExampleTrailers.Example example : ExampleTrailers.ALL) {
                builds(helper, player, example);
            }
        });
        check(helper, AdvancementGameTests.earned(player, "hitch_it_yourself"), "which is an achievement");
        leave(helper, player);
        helper.succeed();
    }

    /** Has {@code player} put {@code example} together on its frame, part by part, and take it apart again. */
    static void builds(GameTestHelper helper, ServerPlayer player, ExampleTrailers.Example example) {
        Build wanted = example.build();
        CustomTrailer trailer = trailer(helper, example.type(), Build.EMPTY.withWork(wanted.work()), 4.5, 4.5);
        trailer.setOwner(player);
        check(helper, !trailer.canBeTowed() && trailer.cargoRows() == 0, "a bare frame goes nowhere, and holds nothing");
        List<PartSlot> left = new ArrayList<>(wanted.slots());
        while (!left.isEmpty()) {
            int before = left.size();
            for (PartSlot slot : List.copyOf(left)) {
                if (trailer.refusal(slot, wanted.get(slot)) == null) {
                    fit(helper, player, trailer, slot, CustomPartItem.stack(wanted.get(slot)));
                    left.remove(slot);
                }
            }
            if (left.size() == before) {
                PartSlot stuck = left.getFirst();
                helper.fail(example.id() + ": " + stuck.id() + " won't go on: " + trailer.refusal(stuck, wanted.get(stuck)).getString());
            }
        }
        check(helper, trailer.problems().isEmpty() && trailer.canBeTowed(), example.id() + " rolls: " + trailer.problems());
        TrailerStats stats = trailer.stats();
        check(helper, stats.payload > 300.0, example.id() + " bears something: " + stats.payload);
        check(helper, stats.rows > 0 || stats.buckets > 0 || stats.pens > 0 || stats.deck > 0.0F, example.id() + " is of use");
        for (int round = 0; round < 12 && !trailer.build().isEmpty(); round++) {
            for (PartSlot slot : List.copyOf(trailer.build().slots())) {
                for (int i = 0; i < 8 && trailer.build().has(slot) && trailer.stuck(slot) == null; i++) {
                    Assembly.loosen(player, trailer, slot);
                }
            }
        }
        check(helper, trailer.build().isEmpty(), example.id() + " comes apart: " + trailer.build());
        trailer.discard();
        player.getInventory().clearContent();
    }

    /** The frames' sizes are in two places, and every part that goes on one has a shape for it. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void trailerFramesAreWhole(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (TrailerType type : frames()) {
            TrailerFrame frame = TrailerFrame.of(type);
            close(helper, type.length, (frame.tail - frame.nose) / 16.0, type.id() + " is as long as its model");
            close(helper, type.width, frame.width / 8.0, type.id() + " is as wide as its model");
            close(helper, type.height, Math.max(frame.floor, frame.sill) / 16.0, type.id() + " is as high as its model");
            check(helper, frame.ball == !type.isSemiTrailer(), type.id() + " goes on the right hitch");
            Build whole = ExampleTrailers.ALL.stream().filter(example -> example.type() == type).findFirst().orElseThrow().build();
            Layout layout = Layout.of(frame, whole);
            for (CustomPart part : CustomParts.ALL) {
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (!frame.has(slot) || !frame.goesOn(part)) {
                        continue;
                    }
                    List<Layout.Piece> pieces = layout.pieces(slot, part);
                    if (pieces.isEmpty() || pieces.stream().anyMatch(piece -> piece.mesh.faces == 0)) {
                        missing.add(part.id() + " on " + type.id());
                    }
                }
            }
        }
        check(helper, missing.isEmpty(), "no shape: " + missing);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void trailerPartsGoOnInOrder(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            CustomTrailer small = trailer(helper, TrailerType.SMALL_TRAILER_FRAME, Build.EMPTY, 4.5, 4.5);
            small.setOwner(player);
            check(helper, !Assembly.fit(player, small, item("engine_i4"), PartSlot.ENGINE), "an engine's no use on a trailer");
            check(helper, !Assembly.fit(player, small, item("side_box"), PartSlot.SIDES), "no sides without a deck");
            check(helper, !Assembly.fit(player, small, item("rim_steel"), PartSlot.RIM_FL), "nor wheels without an axle");
            check(helper, !Assembly.fit(player, small, item("axle_leaf"), PartSlot.AXLE_2), "and a small one has only the one");
            check(helper, !Assembly.fit(player, small, item("coupler_kingpin"), PartSlot.COUPLER), "a kingpin goes on no tow ball");
            fit(helper, player, small, PartSlot.DECK, item("deck_planks"));
            fit(helper, player, small, PartSlot.SIDES, item("side_box"));
            check(helper, !Assembly.fit(player, small, item("gate_ramp"), PartSlot.GATE), "a box has doors, not a tailgate");
            check(helper, !Assembly.fit(player, small, item("top_canvas"), PartSlot.TRAILER_TOP), "and a roof already");
            fit(helper, player, small, PartSlot.GATE, item("gate_doors"));
            fit(helper, player, small, PartSlot.AXLE_1, item("axle_leaf"));
            check(helper, !Assembly.fit(player, small, item("rim_bike_wire"), PartSlot.RIM_FL), "a motorcycle's wheels are no use on it");
            check(helper, small.stuck(PartSlot.DECK) != null, "the deck holds it all up");
            check(helper, small.stuck(PartSlot.SIDES) != null, "and the body its doors");
            small.discard();

            CustomTrailer semi = trailer(helper, TrailerType.SEMI_TRAILER_FRAME, Build.EMPTY, 4.5, 4.5);
            semi.setOwner(player);
            check(helper, !Assembly.fit(player, semi, item("coupler_latch"), PartSlot.COUPLER), "a ball coupler's no use on a semi trailer");
            fit(helper, player, semi, PartSlot.DECK, item("deck_steel"));
            fit(helper, player, semi, PartSlot.SIDES, item("side_tank"));
            check(helper, !Assembly.fit(player, semi, item("gate_doors"), PartSlot.GATE), "there's no gate to a tank");
            semi.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's on it says what it holds, and what it holds stays in it when it's picked up. */
    @GameTest(template = EMPTY)
    public static void trailersKeepWhatsInThem(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomTrailer box = example(helper, "box", 4.5, 4.5);
            int paint = Paint.of(0x336699, PaintFinish.METALLIC, null);
            box.setColor(paint);
            int slots = box.cargoRows() * 9;
            check(helper, box.cargoRows() >= 4 && box.tankBuckets() == 0, "a long box holds a lot, and no water: " + box.cargoRows());
            box.cargo().setItem(slots - 1, new ItemStack(Items.DIAMOND, 3));
            ItemStack picked = box.toItem();
            check(helper, box.build().equals(picked.get(ModDataComponents.BUILD.get())), "picked up, it's still built");
            helper.assertValueEqual(Paint.on(picked, 0), paint, "and painted, in the same finish");
            CustomTrailer again = trailer(helper, TrailerType.LONG_TRAILER_FRAME, Build.EMPTY, 4.5, 4.5);
            again.setUpFrom(picked, player);
            check(helper, again.build().equals(box.build()) && again.color() == paint, "set down, it's the same one");
            CustomTrailer read = trailer(helper, TrailerType.LONG_TRAILER_FRAME, Build.EMPTY, 4.5, 4.5);
            read.load(box.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
            check(helper, read.build().equals(box.build()) && read.color() == paint && read.cargo().countItem(Items.DIAMOND) == 3, "and it's saved with the world");
            read.discard();
            again.discard();
            box.setBuild(box.build().without(PartSlot.GATE).without(PartSlot.SIDES));
            check(helper, box.cargoRows() * 9 < slots && onGround(helper, Items.DIAMOND) >= 3, "with no body on it, what doesn't fit any more falls out");
            box.discard();

            CustomTrailer tank = example(helper, "tank", 4.5, 4.5);
            int buckets = tank.tankBuckets();
            check(helper, buckets >= 32 && tank.cargoRows() == 0, "a tank: " + buckets);
            int empty = (int) tank.mass();
            helper.assertValueEqual(tank.tank().fill(new FluidStack(Fluids.WATER, 1_000_000), IFluidHandler.FluidAction.EXECUTE), buckets * 1000, "full to the top");
            CustomTrailer full = trailer(helper, TrailerType.SEMI_TRAILER_FRAME, Build.EMPTY, 4.5, 4.5);
            full.setUpFrom(tank.toItem(), player);
            helper.assertValueEqual(full.tank().getFluidAmount(), buckets * 1000, "and full it stays");
            helper.runAfterDelay(12, () -> run(helper, () -> leave(helper, player), () -> {
                check(helper, full.mass() > empty + 1000 && full.load() == Math.round(buckets * TrailerStats.BUCKET_WEIGHT), "it's heavy, full: " + full.load());
                check(helper, full.stuck(PartSlot.SIDES) != null, "and nobody takes a full tank off");
                tank.discard();
                full.discard();
                leave(helper, player);
                helper.succeed();
            }));
        });
    }

    // ---- pulling one ----

    @GameTest(template = YARD, timeoutTicks = 100)
    public static void trailersFollowWhatPullsThem(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        CustomCar pickup = truck(helper, CarType.PICKUP_FRAME, 5.0, 20.0);
        ExampleTrailers.Example example = ExampleTrailers.get("car");
        CustomTrailer trailer = trailer(helper, example.type(), example.build().without(PartSlot.TIRE_FL), 5.0, 10.0);
        bringUp(trailer, pickup);
        driver.startRiding(pickup, true);
        run(helper, done, () -> {
            check(helper, CarType.PICKUP_TRUCK.canTow(TrailerType.TANDEM_TRAILER_FRAME) && CarType.SEMI_TRUCK.canTow(TrailerType.LOWBOY_TRAILER_FRAME)
                    && !CarType.SEMI_TRUCK.canTow(TrailerType.SMALL_TRAILER_FRAME), "factory trucks pull them too, each its own sort");
            check(helper, !pickup.canTow(TrailerType.GOOSENECK_TRAILER_FRAME), "a gooseneck wants a fifth wheel");
            pickup.setBuild(pickup.build().with(PartSlot.TOW_GEAR, tight("tow_fifth")));
            check(helper, pickup.canTow(TrailerType.GOOSENECK_TRAILER_FRAME) && !pickup.canTow(TrailerType.SEMI_TRAILER_FRAME), "in the bed, for that and no more");
            check(helper, truck(helper, CarType.HAULER_FRAME, 1.5, 30.0, "tow_fifth").canTow(TrailerType.LOWBOY_TRAILER_FRAME), "a heavy hauler takes the lot");

            Hitching.use(driver);
            check(helper, pickup.trailer() == null, "with a wheel missing it's going nowhere");
            trailer.setBuild(example.build());
            check(helper, Hitching.available(pickup, driver) == Hitching.Action.HITCH, "with four it is");
            Hitching.use(driver);
            check(helper, pickup.trailer() == trailer, "hitched");
        });
        Vec3 start = pickup.position();
        for (int tick = 1; tick <= 17; tick++) {
            int now = tick;
            helper.runAtTickTime(tick, () -> run(helper, done, () -> {
                if (now > 1) {
                    double gap = flatDistance(trailer.coupler(), pickup.hitchPoint(trailer.trailerType()));
                    helper.assertTrue(gap < 0.01, "coupler " + gap + " blocks off the ball after tick " + (now - 1));
                }
                if (now <= 16) {
                    float yaw = now <= 8 ? 0.0F : (now - 8) * 5.0F;
                    Vec3 at = start.add(0.0, 0.0, Math.min(now, 8) * 0.6).add(facing(yaw).scale(Math.max(0, now - 8) * 0.4));
                    pickup.setYRot(yaw);
                    pickup.setPos(at.x, at.y, at.z);
                    return;
                }
                helper.assertTrue(trailer.getYRot() > 3.0F && trailer.getYRot() < 40.0F, "it follows round the bend: " + trailer.getYRot());
                // What it carries is what it's like to pull.
                double empty = trailer.pull();
                for (int slot = 0; slot < trailer.cargoRows() * 9; slot++) {
                    trailer.cargo().setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
                }
                CarEntity sedan = vehicle(helper, CarType.SEDAN, 2.0, 30.0);
                sedan.startRiding(trailer, true);
                helper.runAfterDelay(11, () -> run(helper, done, () -> {
                    check(helper, trailer.pull() > empty * 1.5, "loaded, it's harder to pull: " + empty + " and now " + trailer.pull());
                    check(helper, trailer.braking() < 1.0 && trailer.braking() > 0.8, "with brakes of its own, not much harder to stop: " + trailer.braking());
                    double with = trailer.braking();
                    trailer.setBuild(trailer.build().without(PartSlot.TRAILER_BRAKES));
                    check(helper, trailer.braking() < with, "without them, harder");
                    Hitching.use(driver);
                    check(helper, pickup.trailer() == null && !trailer.isPassenger(), "unhitched");
                    leave(helper, driver);
                    helper.succeed();
                }));
            }));
        }
    }

    /** Up the ramp: whatever's narrow enough, not too heavy, and has room left. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void trailersTakeCars(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        CustomTrailer trailer = example(helper, "car", 5.0, 22.0);
        run(helper, done, () -> {
            CarEntity bus = vehicle(helper, CarType.CITY_BUS, 5.0, 6.0);
            check(helper, !trailer.takes(bus), "not a bus");
            bus.discard();
            CustomTrailer utility = example(helper, "utility", 1.5, 30.0);
            CarEntity car = vehicle(helper, CarType.SEDAN, 5.0, 8.0);
            check(helper, !utility.takes(car), "a sedan's too long for the little one");
            check(helper, trailer.takes(car), "but not for the car trailer");
            utility.discard();

            Vec3 rear = trailer.rear();
            car.moveTo(rear.x, trailer.getY(), rear.z - CarType.SEDAN.length / 2.0 - 0.5, 0.0F, 0.0F);
            driver.startRiding(car, true);
            check(helper, Hitching.available(car, driver) == Hitching.Action.LOAD, "up against the ramp, the key drives it on");
            Hitching.use(driver);
            check(helper, car.getVehicle() == trailer, "aboard");
            trailer.positionRider(car);
            close(helper, car.getY(), trailer.getY() + trailer.frame().floor / 16.0, "standing on the deck");
            check(helper, Math.abs(car.position().subtract(trailer.position()).dot(trailer.forward())) < trailer.frame().tail / 16.0, "within its length");
            check(helper, trailer.stuck(PartSlot.DECK) != null, "the deck's not coming off from under it");
            CarEntity second = vehicle(helper, CarType.SEDAN, 5.0, 3.0);
            check(helper, !trailer.takes(second), "there's no room for another");
            second.discard();
        });
        helper.runAtTickTime(15, () -> run(helper, done, () -> {
            CarEntity car = trailer.cars().getFirst();
            check(helper, Math.abs(trailer.load() - car.mass()) < 2.0, "it weighs what the car does: " + trailer.load());
            check(helper, Hitching.available(car, driver) == Hitching.Action.UNLOAD, "and the key again backs it off");
            Hitching.use(driver);
            check(helper, !car.isPassenger() && flatDistance(car.position(), trailer.position()) > trailer.frame().tail / 16.0, "behind it");
            close(helper, car.getY(), trailer.getY(), "on the ground");
            leave(helper, driver);
            helper.succeed();
        }));
    }

    /** Stock sides and a gate make pens of it. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void trailersTakeAnimals(GameTestHelper helper) {
        ServerPlayer farmer = join(helper);
        farmer.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, farmer);
        CustomTrailer trailer = example(helper, "horses", 5.0, 20.0);
        farmer.moveTo(helper.absoluteVec(new Vec3(5.0, 1.0, 14.0)));
        List<Mob> herd = new ArrayList<>();
        for (EntityType<? extends Mob> type : List.of(EntityType.HORSE, EntityType.HORSE, EntityType.SHEEP)) {
            Mob animal = type.create(helper.getLevel());
            Vec3 at = helper.absoluteVec(new Vec3(3.0 + 2 * herd.size(), 1.0, 12.0));
            animal.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            helper.getLevel().addFreshEntity(animal);
            animal.setLeashedTo(farmer, true);
            herd.add(animal);
        }
        helper.runAtTickTime(2, () -> run(helper, done, () -> {
            check(helper, trailer.carriesLivestock(), "stock sides and a gate make it a stock trailer");
            Livestock.interact(farmer, InteractionHand.MAIN_HAND, trailer);
            helper.assertValueEqual(trailer.animals().size(), 3, "two horses and a sheep go in");
        }));
        helper.runAtTickTime(14, () -> run(helper, done, () -> {
            double floor = trailer.getY() + trailer.frame().floor / 16.0;
            for (Mob animal : herd) {
                close(helper, animal.getY(), floor, "standing on the floor");
                Vec3 offset = animal.position().subtract(trailer.position());
                check(helper, Math.abs(offset.dot(trailer.forward())) < trailer.frame().tail / 16.0 && Math.abs(offset.dot(trailer.right())) < trailer.frame().width / 16.0,
                        "between its sides: " + offset);
            }
            check(helper, trailer.load() > 500, "they weigh something: " + trailer.load());
            check(helper, trailer.stuck(PartSlot.SIDES) != null, "their pens stay up");
            leave(helper, farmer);
            helper.succeed();
        }));
    }

    /** Things that go wrong, and what saves you from them. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void trailersWearAndTear(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        CarEntity pickup = vehicle(helper, CarType.PICKUP_TRUCK, 5.0, 24.0);
        pickup.setFuel(pickup.tankCapacity());
        CustomTrailer utility = example(helper, "utility", 5.0, 14.0);
        utility.setCondition(CarCondition.NEW.with(CarCondition.Part.TIRES, 0.03F));
        bringUp(utility, pickup);
        driver.startRiding(pickup, true);
        run(helper, done, () -> {
            check(helper, utility.build().has(PartSlot.TONGUE, "tongue_spare"), "it has a spare");
            check(helper, utility.hasPart(CarCondition.Part.TIRES) && !utility.hasPart(CarCondition.Part.BRAKES) && utility.wheelCount() == 2, "two tires, no brakes");
            Hitching.use(driver);
            check(helper, pickup.trailer() == utility, "hitched up");
            double most = utility.stats().payload;
            check(helper, most < 27 * TrailerStats.SLOT_WEIGHT * 3, "it's not made for tons: " + most);
            Build strong = utility.build().with(PartSlot.AXLE_1, tight("axle_heavy"));
            check(helper, new TrailerStats(utility.frame(), strong).payload > most || utility.stats().weakest != PartSlot.AXLE_1, "a heavier axle bears more, if that's what's weakest");
        });
        Vec3 start = pickup.position();
        for (int tick = 1; tick <= 12; tick++) {
            int now = tick;
            helper.runAtTickTime(tick, () -> run(helper, done, () -> {
                pickup.setPos(start.x, start.y, start.z + now * 0.4);
                if (now == 12) {
                    check(helper, !utility.build().has(PartSlot.TONGUE) && utility.condition().tires() > 0.8F, "a worn out tire's swapped for the spare on the road: "
                            + utility.condition().tires());
                    leave(helper, driver);
                    helper.succeed();
                }
            }));
        }
    }

    /** The creative tab's trailers are items of what they say. */
    @GameTest(template = EMPTY)
    public static void exampleTrailersAreItems(GameTestHelper helper) {
        List<ItemStack> all = ExampleTrailers.all();
        check(helper, all.size() == ExampleTrailers.ALL.size() + ExampleTrailers.OWN.size() && frames().stream().allMatch(type -> all.stream().anyMatch(stack -> stack.is(ModItems.trailer(type)))),
                "one at least of every frame");
        helper.succeed();
    }
}
