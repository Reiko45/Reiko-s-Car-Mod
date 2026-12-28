package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.behind;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.close;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;
import static com.reiko.cars.gametest.CustomCarGameTests.fit;
import static com.reiko.cars.gametest.CustomCarGameTests.item;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.addon.Winch;
import com.reiko.cars.addon.WinchHook;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.WorkVehicles;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tow.Towing;
import com.reiko.cars.trailer.Hitching;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** What's bolted on to a truck to work with: its winch, its snow plow, what it tows with and its light bar. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class AddOnGameTests {
    private static final String EMPTY = "empty";

    private AddOnGameTests() {
    }

    /** The example pickup at ({@code x}, {@code z}) in the yard facing south (+z), with {@code more} on it, a full tank and a charged battery. */
    private static CustomCar pickup(GameTestHelper helper, double x, double z, String... more) {
        CustomCar truck = (CustomCar) vehicle(helper, CarType.PICKUP_FRAME, x, z);
        Build build = Examples.of(CarType.PICKUP_FRAME);
        for (String part : more) {
            CustomPart added = CustomParts.get(part);
            build = build.with(PartSlot.of(added.kind()).getFirst(), Fitted.tight(added));
        }
        truck.setBuild(build);
        truck.setFuel(truck.tankCapacity());
        truck.setCharge(1.0F);
        return truck;
    }

    /** Takes {@code truck}'s hook, and puts it on {@code vehicle}'s near end. */
    private static void hook(GameTestHelper helper, ServerPlayer player, CustomCar truck, CarEntity vehicle) {
        player.moveTo(vehicle.position().add(truck.position().subtract(vehicle.position()).normalize().scale(vehicle.carType().length / 2.0 + 1.0)));
        truck.winch().use(player, false);
        check(helper, truck.winchHook().target() == player.getId() && !truck.winch().isHooked(), "the hook's in their hand");
        Vec3 near = vehicle.position().add(truck.position().subtract(vehicle.position()).normalize().scale(vehicle.carType().length / 2.0)).add(0.0, 0.5, 0.0);
        truck.winch().hook(player, vehicle, BlockPos.ZERO, near);
    }

    // ---- the winch ----

    /** A broken down car, a good way off: hooked up, and wound in. */
    @GameTest(template = YARD, timeoutTicks = 400)
    public static void winchPullsACarIn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable done = () -> leave(helper, player);
        CustomCar truck = pickup(helper, 5.0, 4.0, "winch_electric");
        CarEntity car = vehicle(helper, CarType.SEDAN, 5.0, 24.0);
        Vec3 start = car.position();
        Vec3 stood = truck.position();
        float charge = truck.charge();
        run(helper, done, () -> {
            helper.getLevel().addNewPlayer(player); // (joining the way tests do stops short of that)
            hook(helper, player, truck, car);
            check(helper, truck.winch().isHooked() && truck.winch().target() == car, "it's on the car");
            check(helper, truck.winchHook().at().z > 0.0 == (car.getYRot() == 0.0F && truck.getZ() < car.getZ()), "by the near end");
            truck.winch().use(player, false);
            check(helper, truck.isReeling(), "and winds in");
        });
        helper.runAtTickTime(60, () -> run(helper, done, () -> {
            check(helper, car.getZ() < start.z - 1.5, "it's coming: " + (start.z - car.getZ()));
            check(helper, truck.position().subtract(stood).horizontalDistance() < 0.1, "the truck stays put: " + truck.position().subtract(stood));
            check(helper, truck.charge() < charge, "it takes current");
        }));
        helper.succeedWhen(() -> {
            helper.assertTrue(!truck.isReeling(), "still winding: " + car.position().subtract(start) + " battery " + truck.charge() + " gap " + truck.winch().mouth().distanceTo(truck.winch().hookPoint(1.0F)));
            run(helper, done, () -> {
                double gap = truck.winch().mouth().distanceTo(truck.winch().hookPoint(1.0F));
                check(helper, gap < 1.6, "right up to it: " + gap);
                check(helper, car.getZ() < start.z - 8.0 && earned(player, "reeled_in"), "a rescue: " + (start.z - car.getZ()));
                truck.winch().use(player, true);
                check(helper, truck.winchHook().isStowed(), "and the hook goes back");
            });
            leave(helper, player);
        });
    }

    /** The other way about: hooked to a block, it's the truck that comes, up a step in its way too. */
    @GameTest(template = YARD, timeoutTicks = 300)
    public static void winchPullsItself(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable done = () -> leave(helper, player);
        CustomCar truck = pickup(helper, 5.0, 4.0, "winch_recovery");
        for (int x = 2; x <= 8; x++) {
            for (int z = 11; z <= 20; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE); // (the yard's ground is at 0)
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        BlockPos post = new BlockPos(5, 3, 19);
        for (int y = 2; y <= 3; y++) {
            helper.setBlock(new BlockPos(5, y, 19), Blocks.OAK_LOG);
        }
        helper.setBlock(new BlockPos(5, 4, 19), Blocks.OAK_LEAVES);
        Vec3 stood = truck.position();
        run(helper, done, () -> {
            player.moveTo(helper.absoluteVec(new Vec3(5.5, 2.0, 17.0)));
            truck.winch().use(player, false);
            truck.winch().hook(player, null, helper.absolutePos(post.above()), helper.absoluteVec(new Vec3(5.5, 4.5, 19.0)));
            check(helper, !truck.winch().isHooked(), "leaves won't hold it");
            truck.winch().hook(player, null, helper.absolutePos(post), helper.absoluteVec(new Vec3(5.5, 3.5, 19.0)));
            check(helper, truck.winch().isHooked() && truck.winchHook().isOnBlock(), "a log will");
            truck.winch().use(player, false);
            check(helper, truck.isReeling(), "winding");
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(truck.getY() > stood.y + 0.9 && truck.getZ() > stood.z + 7.0, "up over the ledge: " + truck.position().subtract(stood) + (truck.isReeling() ? " winding" : " stopped") + ", battery " + truck.charge());
            helper.setBlock(post, Blocks.AIR);
            leave(helper, player);
        });
        helper.runAtTickTime(290, () -> {
            if (player.server.getPlayerList().getPlayer(player.getUUID()) == player) {
                leave(helper, player);
            }
        });
    }

    /** What it won't do, and who with. */
    @GameTest(template = YARD, timeoutTicks = 100)
    public static void winchHasItsLimits(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer stranger = join(helper);
        Runnable done = () -> leave(helper, player, stranger);
        CustomCar truck = pickup(helper, 5.0, 4.0, "winch_hand");
        truck.setCharge(0.0F);
        CarEntity heavy = vehicle(helper, CarType.TAXI, 5.0, 16.0);
        CarEntity light = vehicle(helper, CarType.HATCHBACK, 1.6, 12.0);
        run(helper, done, () -> {
            Winch winch = truck.winch();
            check(helper, winch.isHandCranked(), "wound by hand");
            truck.setOwner(player);
            light.setOwner(stranger);
            light.setLocked(true);
            check(helper, winch.refusal(player, light) != null, "not somebody else's locked car");
            light.setLocked(false);
            light.setOwner(player);
            check(helper, winch.refusal(player, truck) != null && winch.refusal(player, light) == null, "nor itself");
            hook(helper, player, truck, heavy);
            check(helper, winch.isHooked(), "hooked to a taxi");
            winch.use(player, false);
            check(helper, truck.isReeling(), "flat battery or not");
        });
        Vec3 stood = truck.position();
        Vec3 parked = heavy.position();
        helper.runAtTickTime(6, () -> run(helper, done, () -> {
            check(helper, heavy.position().subtract(parked).horizontalDistance() < 0.05, "the taxi doesn't budge: " + heavy.position().subtract(parked));
            check(helper, truck.position().subtract(stood).horizontalDistance() < 0.05, "nor the truck: " + truck.position().subtract(stood));
            truck.winch().stow();
            truck.setBuild(truck.build().with(PartSlot.WINCH, Fitted.tight(CustomParts.get("winch_hydraulic"))));
            hook(helper, player, truck, heavy);
            truck.winch().use(player, false);
            check(helper, !truck.isReeling(), "hydraulics want the engine running");
            truck.setBuild(truck.build().with(PartSlot.WINCH, Fitted.tight(CustomParts.get("winch_electric"))));
            truck.winch().use(player, false);
            check(helper, !truck.isReeling(), "and an electric one a battery that isn't flat");
            truck.setBuild(truck.build().without(PartSlot.WINCH));
            check(helper, truck.winchHook().isStowed(), "off comes the winch, and the hook with it");
            truck.setBuild(truck.build().with(PartSlot.WINCH, Fitted.tight(CustomParts.get("winch_hand"))));
            hook(helper, player, truck, light);
            check(helper, truck.winch().isHooked(), "on the hatchback");
            truck.winch().use(player, false);
        }));
        Vec3 from = light.position();
        helper.runAtTickTime(40, () -> run(helper, done, () -> {
            double came = light.position().subtract(from).horizontalDistance();
            check(helper, came > 0.15 && came < 0.6 && !truck.isReeling(), "one turn of the handle brings it on a bit: " + came);
            check(helper, truck.position().subtract(stood).horizontalDistance() < 0.05, "the truck stands still: " + truck.position().subtract(stood));
            Vec3 away = helper.absoluteVec(new Vec3(5.0, 1.0, 33.0));
            light.moveTo(away.x, away.y, away.z, 0.0F, 0.0F);
        }));
        helper.runAtTickTime(43, () -> run(helper, done, () -> {
            check(helper, truck.winchHook().isStowed(), "out of rope, it lets go");
            leave(helper, player, stranger);
            helper.succeed();
        }));
    }

    // ---- the plow ----

    /** Lays {@code layers} of snow over the yard, from the row ahead of the truck on. */
    private static void snow(GameTestHelper helper, int layers, int from, int to) {
        for (int x = 0; x < 10; x++) {
            for (int z = from; z <= to; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.SMOOTH_STONE);
                BlockState snow = layers < 8 ? Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers) : Blocks.SNOW_BLOCK.defaultBlockState();
                helper.getLevel().setBlock(helper.absolutePos(new BlockPos(x, 1, z)), snow, Block.UPDATE_CLIENTS);
            }
        }
    }

    /** How many layers there are in column ({@code x}, {@code z}). */
    private static int depth(GameTestHelper helper, int x, int z) {
        int layers = 0;
        for (int y = 1; y <= 4; y++) {
            BlockState state = helper.getBlockState(new BlockPos(x, y, z));
            layers += state.is(Blocks.SNOW) ? state.getValue(SnowLayerBlock.LAYERS) : state.is(Blocks.SNOW_BLOCK) ? 8 : 0;
        }
        return layers;
    }

    private static int depth(GameTestHelper helper, int x) {
        int layers = 0;
        for (int z = 12; z <= 20; z++) {
            layers += depth(helper, x, z);
        }
        return layers;
    }

    /** Drives {@code truck} south at {@code pace} blocks a tick for {@code ticks}, then does {@code then}. */
    private static void plowOn(GameTestHelper helper, ServerPlayer driver, CustomCar truck, int from, int ticks, double pace, Runnable then) {
        Vec3 start = truck.position();
        for (int i = 1; i <= ticks; i++) {
            int now = i;
            helper.runAtTickTime(from + i, () -> truck.setPos(start.x, start.y, start.z + now * pace));
        }
        helper.runAtTickTime(from + ticks + 2, () -> run(helper, () -> leave(helper, driver), then));
    }

    @GameTest(template = YARD, timeoutTicks = 100)
    public static void plowClearsARoad(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        CustomCar truck = pickup(helper, 6.5, 4.0, "plow_straight");
        snow(helper, 4, 8, 32);
        driver.startRiding(truck, true);
        run(helper, () -> leave(helper, driver), () -> {
            check(helper, Hitching.available(truck, driver) == Hitching.Action.BLADE_DOWN, "the key lets it down");
            Hitching.use(driver);
            check(helper, truck.isPlowDown() && Hitching.available(truck, driver) == Hitching.Action.BLADE_UP, "it's down");
        });
        plowOn(helper, driver, truck, 1, 40, 0.45, () -> {
            for (int z = 9; z <= 22; z++) {
                check(helper, depth(helper, 5, z) == 0 && depth(helper, 6, z) == 0 && depth(helper, 7, z) == 0, "three blocks wide, right down to the road, at " + z);
            }
            int side = depth(helper, 2) + depth(helper, 3) + depth(helper, 4);
            check(helper, side > 3 * 9 * 4 + 20, "thrown to its right, where it piles up: " + side);
            helper.assertValueEqual(depth(helper, 8), 9 * 4, "and none to its left");
            leave(helper, driver);
            helper.succeed();
        });
    }

    @GameTest(template = YARD, timeoutTicks = 100)
    public static void plowUpClearsNothing(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        CustomCar truck = pickup(helper, 5.5, 4.0, "plow_timber");
        snow(helper, 6, 8, 14);
        snow(helper, 2, 15, 32);
        driver.startRiding(truck, true);
        plowOn(helper, driver, truck, 1, 12, 0.45, () -> {
            helper.assertValueEqual(depth(helper, 5, 9), 6, "lifted, it touches nothing");
            truck.movePlow();
        });
        plowOn(helper, driver, truck, 20, 30, 0.45, () -> {
            helper.assertValueEqual(depth(helper, 5, 10), 6, "that's too deep for planks");
            helper.assertValueEqual(depth(helper, 5, 18), 0, "that isn't");
            CompoundTag saved = truck.saveWithoutId(new CompoundTag());
            CustomCar again = pickup(helper, 5.5, 4.0);
            again.load(saved);
            check(helper, again.isPlowDown(), "and down it stays, saved");
            again.discard();
            truck.setBuild(truck.build().without(PartSlot.PLOW));
            check(helper, !truck.isPlowDown(), "till it's taken off");
            leave(helper, driver);
            helper.succeed();
        });
    }

    /** The box keeps it for you. */
    @GameTest(template = YARD, timeoutTicks = 100)
    public static void boxPlowKeepsTheSnow(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        CustomCar truck = pickup(helper, 5.5, 4.0, "plow_box");
        snow(helper, 5, 8, 32);
        driver.startRiding(truck, true);
        truck.movePlow();
        plowOn(helper, driver, truck, 1, 30, 0.45, () -> {
            int cleared = 0;
            for (int z = 8; z <= 32; z++) {
                for (int x = 0; x < 10; x++) {
                    cleared += 5 - depth(helper, x, z);
                }
            }
            check(helper, cleared > 150, "a good many: " + cleared);
            helper.assertValueEqual(truck.bed().countItem(Items.SNOWBALL), cleared, "every layer's a snowball in the bed");
            leave(helper, driver);
            helper.succeed();
        });
    }

    // ---- towing cars ----

    @GameTest(template = YARD)
    public static void towHooksTakeCarsAlong(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        run(helper, () -> leave(helper, driver), () -> {
            CustomCar truck = pickup(helper, 5.0, 24.0);
            driver.startRiding(truck, true);
            check(helper, truck.towRig() == null && Towing.towable(truck, driver) == null, "with nothing to tow with");
            truck.setBuild(truck.build().with(PartSlot.TOW_GEAR, Fitted.tight(CustomParts.get("tow_hook"))));
            CarEntity bus = behind(helper, truck, CarType.CITY_BUS, 0.3);
            check(helper, Towing.towable(truck, driver) == null, "a bus is too much");
            bus.discard();
            CarEntity car = behind(helper, truck, CarType.SEDAN, 0.3);
            check(helper, Hitching.available(truck, driver) == Hitching.Action.TOW, "on a strap");
            Hitching.use(driver);
            check(helper, car.getVehicle() == truck, "it's on");
            truck.positionRider(car);
            close(helper, car.getY(), truck.getY(), "all four wheels on the road");
            check(helper, car.towPitch(1.0F) == 0.0F, "not lifted");
            check(helper, truck.getZ() - car.getZ() > (CarType.SEDAN.length + CarType.PICKUP_FRAME.length) / 2.0F + 0.5F, "a strap's length behind: " + (truck.getZ() - car.getZ()));
            Hitching.use(driver);
            check(helper, !car.isPassenger(), "let go");
            car.discard();

            truck.setBuild(truck.build().with(PartSlot.TOW_GEAR, Fitted.tight(CustomParts.get("tow_crane"))));
            CarEntity lifted = behind(helper, truck, CarType.SEDAN, 0.3);
            Hitching.use(driver);
            check(helper, lifted.getVehicle() == truck, "on the crane");
            truck.positionRider(lifted);
            check(helper, lifted.towPitch(1.0F) != 0.0F && lifted.getY() > truck.getY(), "its front's off the road");
            truck.setBuild(truck.build().without(PartSlot.TOW_GEAR));
            check(helper, !lifted.isPassenger(), "no crane, no car");
        });
        leave(helper, driver);
        helper.succeed();
    }

    // ---- the light bar, and where they all go ----

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void lightBarsLight(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        CustomCar truck = pickup(helper, 4.5, 3.0, "lightbar_led");
        driver.startRiding(truck, true);
        run(helper, done, () -> {
            check(helper, !truck.isBarLit(), "off to start with");
            WorkVehicles.toggleSiren(driver, truck);
            check(helper, truck.isBarLit(), "K lights it");
            truck.setCharge(0.16F);
        });
        helper.runAtTickTime(60, () -> run(helper, done, () -> {
            check(helper, truck.charge() < 0.16F, "it runs off the battery: " + truck.charge());
            truck.setCharge(0.01F);
            check(helper, !truck.isBarLit(), "and goes out with it");
            WorkVehicles.toggleSiren(driver, truck);
            check(helper, !truck.isBarLit(), "and can't be lit");
            truck.setBuild(truck.build().with(PartSlot.LIGHT_BAR, Fitted.tight(CustomParts.get("lightbar_lanterns"))));
        }));
        helper.runAtTickTime(64, () -> run(helper, done, () -> {
            WorkVehicles.toggleSiren(driver, truck);
            check(helper, truck.isBarLit(), "lanterns want no battery");
            truck.setBuild(truck.build().without(PartSlot.LIGHT_BAR));
            check(helper, !truck.isBarLit(), "gone, gone out");
            leave(helper, driver);
            helper.succeed();
        }));
    }

    @GameTest(template = EMPTY)
    public static void addOnsGoWhereTheresRoom(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar truck = pickup(helper, 4.5, 4.5);
            truck.setOwner(player);
            for (String part : new String[] {"winch_rope", "plow_v", "tow_boom", "lightbar_round"}) {
                fit(helper, player, truck, PartSlot.of(CustomParts.get(part).kind()).getFirst(), item(part));
            }
            check(helper, truck.stats().problems.isEmpty() && truck.canRun(), "with the lot on, it still goes");
            truck.discard();

            FrameKind frame = FrameKind.of(CarType.VAN_FRAME);
            Build van = Examples.of(CarType.VAN_FRAME);
            check(helper, Assembly.refusal(frame, van, PartSlot.TOW_GEAR, CustomParts.get("tow_crane")) != null, "a crane wants a bed to stand in");
            check(helper, Assembly.refusal(frame, van, PartSlot.TOW_GEAR, CustomParts.get("tow_hook")) == null, "a hook goes on any truck");
            check(helper, Assembly.refusal(frame, van, PartSlot.LIGHT_BAR, CustomParts.get("lightbar_led")) == null, "and so does a light bar");
            Build low = van.with(PartSlot.WINDSHIELD, Fitted.tight(CustomParts.get("windshield_low")));
            check(helper, Assembly.refusal(frame, low, PartSlot.LIGHT_BAR, CustomParts.get("lightbar_led")) != null, "but not over a low windshield");
            check(helper, !FrameKind.of(CarType.SPORT_FRAME).has(PartSlot.PLOW), "and a sports car's no snow plow");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What it's doing travels to whoever's looking, whole. */
    @GameTest(template = EMPTY)
    public static void hooksTravel(GameTestHelper helper) {
        for (WinchHook hook : new WinchHook[] {WinchHook.STOWED, WinchHook.on(new BlockPos(3, -60, 9), new Vec3(3.5, -59.0, 9.25)), new WinchHook(17, BlockPos.ZERO, new Vec3(0, 8, -40))}) {
            io.netty.buffer.ByteBuf buffer = io.netty.buffer.Unpooled.buffer();
            WinchHook.STREAM_CODEC.encode(buffer, hook);
            helper.assertValueEqual(WinchHook.STREAM_CODEC.decode(buffer), hook, "the hook");
        }
        helper.succeed();
    }
}
