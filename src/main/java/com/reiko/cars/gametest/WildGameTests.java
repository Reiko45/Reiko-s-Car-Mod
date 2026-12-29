package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.wild.Tracks;
import com.reiko.cars.wild.WildStats;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Monster trucks, tank tracks, cars that swim and jets. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class WildGameTests {
    private static final String EMPTY = "empty";

    private WildGameTests() {
    }

    /** A car that the server drives, for want of a client: what its driver holds is set with {@link CarEntity#setInput}. */
    @SuppressWarnings("unchecked")
    static CustomCar driven(GameTestHelper helper, ServerPlayer driver, CarType type, Build build, double x, double y, double z) {
        CustomCar car = new CustomCar((EntityType<? extends CarEntity>) ModEntities.car(type), helper.getLevel(), type) {
            @Override
            public boolean isControlledByLocalInstance() {
                return !isPassenger();
            }

            @Override
            public boolean isJetPushing() {
                return inputForward;
            }
        };
        Vec3 at = helper.absoluteVec(new Vec3(x, y, z));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        helper.getLevel().addFreshEntity(car);
        car.setBuild(build);
        car.setFuel(car.tankCapacity());
        car.setCharge(1.0F);
        driver.startRiding(car, true);
        return car;
    }

    private static Build with(Build build, String... parts) {
        for (String part : parts) {
            CustomPart added = CustomParts.get(part);
            for (PartSlot slot : PartSlot.of(added.kind())) {
                build = build.with(slot, Fitted.tight(added));
            }
        }
        return build;
    }

    // ---- monster trucks ----

    /** Over a car nobody owns, instead of into it: it climbs up, comes down the other side, and leaves it flat, with whoever was in it standing beside it. */
    @GameTest(template = YARD, timeoutTicks = 300)
    public static void monsterTrucksCrushCars(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        ServerPlayer sitter = join(helper);
        Runnable done = () -> {
            leave(helper, driver);
            leave(helper, sitter);
        };
        CustomCar truck = driven(helper, driver, CarType.MONSTER_FRAME, Examples.of(CarType.MONSTER_FRAME), 5.0, 1.0, 4.0);
        CarEntity car = vehicle(helper, CarType.SEDAN, 5.0, 16.0);
        car.setPos(car.getX(), car.getY() - 1.0, car.getZ()); // (with somebody at the wheel it wouldn't drop to the yard by itself)
        sitter.startRiding(car, true);
        float tall = car.getBbHeight();
        double foot = truck.getY() - 1.0; // (it has a block to drop to the yard)
        double[] highest = {foot};
        for (int i = 2; i < 200; i++) {
            helper.runAtTickTime(i, () -> {
                truck.setInput(truck.getZ() < car.getZ() + 6.0, false, false, false, truck.getZ() >= car.getZ() + 6.0);
                highest[0] = truck.getZ() < car.getZ() - 6.0 ? foot : Math.max(highest[0], truck.getY());
            });
        }
        helper.succeedWhen(() -> {
            helper.assertTrue(truck.getZ() > car.getZ() + 5.5 && truck.onGround(), "still at " + (truck.getZ() - car.getZ()) + ", up " + (truck.getY() - foot) + " roof "
                    + car.condition().damage().roof());
            run(helper, done, () -> {
                CarCondition wrecked = car.condition();
                check(helper, highest[0] - foot > 0.6 && highest[0] - foot < 1.6, "it went up over it: " + (highest[0] - foot));
                check(helper, Math.abs(truck.getY() - foot) < 0.05, "and down again: " + (truck.getY() - foot));
                check(helper, wrecked.damage().roof() > 0.4F, "its roof's flattened: " + wrecked.damage().roof());
                check(helper, wrecked.body() < 0.6F && wrecked.damage().damagedWindows() == CarDamage.WINDOWS, "and it's a wreck: " + wrecked);
                check(helper, car.getBbHeight() < tall * 0.85F, "it's not as tall as it was: " + car.getBbHeight() + " of " + tall);
                check(helper, sitter.getVehicle() == null && sitter.getHealth() == sitter.getMaxHealth(), "nobody's hurt");
                check(helper, car.isFlattened() && !sitter.startRiding(car), "and nobody gets back in");
                check(helper, truck.condition().damage().front() == 0.0F, "no harm done to the truck");
                check(helper, earned(driver, "flattened"), "a car crusher");
                car.setCondition(wrecked.with(CarCondition.Part.BODY, 1.0F));
                check(helper, car.condition().damage().roof() == 0.0F && Math.abs(car.getBbHeight() - tall) < 0.01F, "new body panels bring it back up");
            });
            done.run();
        });
    }

    /** Somebody else's car's as solid to it as to anyone. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void monsterTrucksLeaveOthersAlone(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        CustomCar truck = driven(helper, driver, CarType.MONSTER_FRAME, Examples.of(CarType.MONSTER_FRAME), 5.0, 1.0, 4.0);
        CarEntity car = vehicle(helper, CarType.SEDAN, 5.0, 16.0);
        car.setOwner(UUID.randomUUID(), "Somebody");
        for (int i = 2; i < 100; i++) {
            helper.runAtTickTime(i, () -> truck.setInput(true, false, false, false, false));
        }
        helper.runAtTickTime(100, () -> {
            run(helper, () -> leave(helper, driver), () -> {
                check(helper, truck.getZ() < car.getZ() - 2.0 && truck.getY() < car.getY() + 0.1, "it's stopped by it: " + truck.position().subtract(car.position()));
                check(helper, car.condition().damage().roof() == 0.0F, "which isn't flattened");
            });
            leave(helper, driver);
            helper.succeed();
        });
    }

    /** Coming down on one out of the air does more to it than rolling over it. */
    @GameTest(template = YARD, timeoutTicks = 200, skyAccess = true)
    public static void landingOnACarFlattensItMore(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        CarEntity car = vehicle(helper, CarType.SEDAN, 5.0, 10.0);
        CustomCar truck = driven(helper, driver, CarType.MONSTER_FRAME, Examples.of(CarType.MONSTER_FRAME), 5.0, 6.0, 10.0);
        helper.runAtTickTime(60, () -> {
            run(helper, () -> leave(helper, driver), () -> {
                float roof = car.condition().damage().roof();
                check(helper, roof > 0.6F, "it's flat: " + roof);
                double up = truck.getY() - car.getY();
                check(helper, up > 0.3 && up < 1.4, "and it's standing on it: " + up);
            });
            leave(helper, driver);
            helper.succeed();
        });
    }

    /** How flat it is goes along with the car: into the world's save, and over to clients. */
    @GameTest(template = EMPTY)
    public static void flatRoofsAreKept(GameTestHelper helper) {
        CarDamage flat = CarDamage.NONE.withDent(CarDamage.Zone.LEFT, 0.3F).withRoof(0.7F).withWindow(1, CarDamage.SHATTERED);
        CompoundTag tag = (CompoundTag) CarDamage.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, flat).getOrThrow();
        check(helper, CarDamage.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag).getOrThrow().equals(flat), "saved: " + tag);
        io.netty.buffer.ByteBuf buffer = io.netty.buffer.Unpooled.buffer();
        CarDamage.STREAM_CODEC.encode(buffer, flat);
        check(helper, CarDamage.STREAM_CODEC.decode(buffer).equals(flat) && !buffer.isReadable(), "sent");
        tag.remove("roof");
        check(helper, CarDamage.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag).getOrThrow().roof() == 0.0F, "one from before there was such a thing is as it was");
        helper.succeed();
    }

    // ---- tracks ----

    /** Every shape of track closes up on itself, stands on the ground and keeps clear of the body, on every frame there's room for one on. */
    @GameTest(template = EMPTY)
    public static void tracksGoRound(GameTestHelper helper) {
        int fits = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            for (Tracks.Loop loop : frame.tracks.values()) {
                fits++;
                String what = loop.kind + " on " + type.id();
                float lowest = Float.MAX_VALUE;
                Tracks.Link before = loop.at(loop.length - 0.01);
                for (int i = 0; i <= 400; i++) {
                    Tracks.Link at = loop.at(loop.length * i / 400.0);
                    lowest = Math.min(lowest, at.y());
                    double gap = Math.hypot(at.y() - before.y(), at.z() - before.z());
                    check(helper, gap <= loop.length / 400.0 + 0.05, what + " has a gap in it at " + i + ": " + gap);
                    before = at;
                }
                check(helper, Math.abs(lowest) < 0.6F, what + " stands on the ground: " + lowest);
                check(helper, loop.back > loop.front + 6.0F && loop.links > 10, what + " is long enough");
            }
        }
        check(helper, fits >= 3 * 14, "on most frames: " + fits);
        helper.succeed();
    }

    /** What goes on first, what's in the way of what, and that a half-track keeps its front wheels. */
    @GameTest(template = EMPTY)
    public static void tracksTakeTheWheelsPlace(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.PICKUP_FRAME);
        Build wheels = Examples.of(CarType.PICKUP_FRAME);
        Fitted tank = Fitted.tight(CustomParts.get("rollers_tank"));
        Fitted half = Fitted.tight(CustomParts.get("rollers_half"));
        check(helper, Assembly.refusal(frame, wheels, PartSlot.ROLLERS_LEFT, tank) != null, "not over wheels");
        Build bare = wheels;
        for (int corner = 0; corner < 4; corner++) {
            bare = bare.without(PartSlot.TIRES.get(corner)).without(PartSlot.RIMS.get(corner));
        }
        check(helper, Assembly.refusal(frame, bare, PartSlot.ROLLERS_LEFT, tank) == null, "with them off it goes on: " + Assembly.refusal(frame, bare, PartSlot.ROLLERS_LEFT, tank));
        check(helper, Assembly.refusal(frame, bare, PartSlot.TRACK_LEFT, Fitted.tight(CustomParts.get("track_steel"))) != null, "a belt needs something to go round");
        Build one = bare.with(PartSlot.ROLLERS_LEFT, tank);
        check(helper, Assembly.refusal(frame, one, PartSlot.TRACK_LEFT, Fitted.tight(CustomParts.get("track_steel"))) == null, "and then goes on");
        check(helper, Assembly.refusal(frame, one, PartSlot.ROLLERS_RIGHT, half) != null, "not one kind on one side and one on the other");
        check(helper, Assembly.refusal(frame, one, PartSlot.RIM_RL, wheels.get(PartSlot.RIM_RL)) != null, "no wheel where there's a track");
        check(helper, !new BuildStats(frame, one).canRun(), "one side won't do");
        Build tracked = with(bare, "rollers_tank", "track_steel");
        BuildStats stats = new BuildStats(frame, tracked);
        check(helper, stats.canRun() && stats.wild.tracked && stats.wild.crush > 0.5, "it goes on tracks alone: " + stats.problems);
        check(helper, stats.topSpeed < new BuildStats(frame, wheels).topSpeed * 0.75, "slower than on wheels");
        check(helper, stats.rough > 0.85, "but as fast off the road: " + stats.rough);
        Build halfTrack = Examples.wild("half_track").build();
        BuildStats both = new BuildStats(frame, halfTrack);
        check(helper, both.canRun() && !both.wild.tracked && halfTrack.has(PartSlot.TIRE_FL) && !halfTrack.has(PartSlot.TIRE_RL), "a half-track has wheels in front: " + both.problems);
        Layout layout = Layout.of(frame, tracked);
        check(helper, !layout.needsStand(0) && !layout.needsStand(3), "it stands on them");
        check(helper, Layout.of(frame, one).needsStand(1) && Layout.of(frame, one).needsStand(0), "not on one without a belt");
        helper.succeed();
    }

    /** On tracks it turns where it stands. */
    @GameTest(template = YARD, timeoutTicks = 100)
    public static void tanksTurnOnTheSpot(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Examples.Wild example = Examples.wild("tank");
        CustomCar tank = driven(helper, driver, example.type(), example.build(), 5.0, 1.0, 12.0);
        for (int i = 2; i < 40; i++) {
            helper.runAtTickTime(i, () -> tank.setInput(false, false, true, false, false));
        }
        check(helper, !tank.canSlide() && !tank.isOnTires(), "tracks don't drift");
        CustomCar half = MovingPartsGameTests.ready(CustomCarGameTests.car(helper, Examples.wild("half_track").type()), Examples.wild("half_track").build());
        CustomCar truck = MovingPartsGameTests.ready(CustomCarGameTests.car(helper, CarType.MONSTER_FRAME), Examples.of(CarType.MONSTER_FRAME));
        check(helper, !half.canSlide(), "nor does half of one");
        check(helper, truck.canSlide(), "a monster truck does");
        half.discard();
        truck.discard();
        Vec3 stood = tank.position();
        helper.runAtTickTime(40, () -> {
            run(helper, () -> leave(helper, driver), () -> {
                double turned = Math.abs(Mth.wrapDegrees(tank.getYRot()));
                check(helper, turned > 35.0, "round it goes: " + turned);
                check(helper, tank.position().subtract(stood).horizontalDistance() < 0.3, "without going anywhere: " + tank.position().subtract(stood));
            });
            leave(helper, driver);
            helper.succeed();
        });
    }

    // ---- in the water ----

    /** Fills the yard's middle with water, three deep: from {@code from} to {@code to}, with ground either end level with its top. */
    private static void pond(GameTestHelper helper, int from, int to) {
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                for (int y = 0; y <= 2; y++) {
                    boolean edge = z < from || z > to || x == 0 || x == 9;
                    helper.setBlock(new BlockPos(x, y, z), edge ? Blocks.STONE : Blocks.WATER);
                }
            }
        }
    }

    /** Off one bank, across, and up the other. */
    @GameTest(template = YARD, timeoutTicks = 400)
    public static void hullsFloat(GameTestHelper helper) {
        pond(helper, 9, 24);
        ServerPlayer driver = join(helper);
        Examples.Wild example = Examples.wild("amphibian");
        CustomCar car = driven(helper, driver, example.type(), example.build(), 5.0, 3.0, 5.0);
        check(helper, car.stats().wild.afloat && car.stats().wild.propelled, "it ought to float: " + car.stats().mass + " kg on " + car.stats().wild.floats);
        double bank = helper.absoluteVec(new Vec3(0.0, 3.0, 0.0)).y;
        double[] lowest = {bank};
        int[] swum = {0};
        for (int i = 2; i < 400; i++) {
            helper.runAtTickTime(i, () -> {
                boolean there = helper.relativeVec(car.position()).z > 28.5;
                car.setInput(!there, false, false, false, there);
                lowest[0] = Math.min(lowest[0], car.getY());
                swum[0] += car.afloat().isAfloat() ? 1 : 0;
            });
        }
        helper.succeedWhen(() -> {
            double z = helper.relativeVec(car.position()).z;
            helper.assertTrue(z > 27.0 && car.onGround(), "still at " + z + ", " + (car.getY() - bank) + " afloat " + car.afloat().isAfloat() + " for " + swum[0]);
            run(helper, () -> leave(helper, driver), () -> {
                check(helper, swum[0] > 20, "it swam: " + swum[0] + " ticks");
                check(helper, lowest[0] > bank - 1.1, "it stayed up: " + (lowest[0] - bank));
                check(helper, Math.abs(car.getY() - bank) < 0.05, "and drove out on the other side: " + (car.getY() - bank));
            });
            leave(helper, driver);
        });
    }

    /** Without a hull, or with too much on it, it goes to the bottom; on enough oil drums anything floats. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void carsSink(GameTestHelper helper) {
        pond(helper, 9, 24);
        ServerPlayer driver = join(helper);
        CustomCar car = driven(helper, driver, CarType.ROADSTER_FRAME, Examples.of(CarType.ROADSTER_FRAME), 5.0, 3.2, 16.0);
        FrameKind truck = FrameKind.of(CarType.OFF_ROAD_FRAME);
        Build heavy = Examples.wild("tank").build();
        WildStats collar = new BuildStats(truck, with(heavy, "hull_collar")).wild;
        WildStats drums = new BuildStats(truck, with(heavy, "hull_drums")).wild;
        double bank = helper.absoluteVec(new Vec3(0.0, 3.0, 0.0)).y;
        helper.runAtTickTime(80, () -> {
            run(helper, () -> leave(helper, driver), () -> {
                check(helper, car.getY() < bank - 2.5, "down it goes: " + (car.getY() - bank));
                check(helper, !collar.afloat && drums.afloat && drums.draft > 0.3, "an air collar won't hold a tank up, and drums will: " + collar.floats + " " + drums.floats);
            });
            leave(helper, driver);
            helper.succeed();
        });
    }

    // ---- jets ----

    /** Lit, it winds up and goes a good deal faster than on its wheels alone, and gets through its fuel doing it. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void jetsPush(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Examples.Wild example = Examples.wild("jet_car");
        CustomCar car = driven(helper, driver, example.type(), example.build(), 5.0, 1.0, 4.0);
        Vec3 start = car.position();
        double[] fastest = {0.0};
        double tank = car.fuel();
        run(helper, () -> leave(helper, driver), () -> {
            car.jetKey(driver);
            check(helper, car.isJetLit(), "it's lit");
        });
        for (int i = 2; i < 160; i++) {
            helper.runAtTickTime(i, () -> {
                // (On the spot until it's wound up, and then round and round the yard.)
                boolean go = car.jet().spool(1.0F) >= 1.0F;
                car.setInput(go, false, false, false, !go);
                fastest[0] = Math.max(fastest[0], car.getDeltaMovement().horizontalDistance());
                if (car.getZ() > start.z + 20.0) {
                    car.setPos(start.x, start.y, start.z);
                }
            });
        }
        helper.runAtTickTime(161, () -> {
            run(helper, () -> leave(helper, driver), () -> {
                check(helper, fastest[0] > car.stats().topSpeed * 1.15, "faster than it ought to go: " + fastest[0] + " of " + car.stats().topSpeed);
                check(helper, car.fuel() < tank * 0.98, "it's thirsty: " + (tank - car.fuel()));
                car.setFuel(0.0);
            });
        });
        helper.runAtTickTime(164, () -> {
            run(helper, () -> leave(helper, driver), () -> check(helper, !car.isJetLit(), "out of fuel, it goes out"));
            leave(helper, driver);
            helper.succeed();
        });
    }

    /** A jet burns fuel, so there has to be some; and it goes where a wing would. */
    @GameTest(template = EMPTY)
    public static void jetsNeedATank(GameTestHelper helper) {
        FrameKind van = FrameKind.of(CarType.VAN_FRAME);
        Fitted jet = Fitted.tight(CustomParts.get("jet_turbojet"));
        check(helper, Assembly.refusal(van, Examples.of(CarType.VAN_FRAME), PartSlot.JET, jet) != null, "not on an electric van");
        FrameKind sport = FrameKind.of(CarType.SPORT_FRAME);
        Build winged = Examples.of(CarType.SPORT_FRAME);
        check(helper, Assembly.refusal(sport, winged, PartSlot.JET, jet) != null, "not with a wing in the way");
        check(helper, Assembly.refusal(sport, winged.without(PartSlot.SPOILER), PartSlot.JET, jet) == null, "without it, it fits");
        helper.succeed();
    }

    /** The examples all go, and every one of them has what it's an example of. */
    @GameTest(template = EMPTY)
    public static void wildExamplesRun(GameTestHelper helper) {
        for (Examples.Wild wild : Examples.wild()) {
            BuildStats stats = new BuildStats(FrameKind.of(wild.type()), wild.build());
            String line = "%s: class %s, %.0f hp, %.0f kg, top %.2f, crush %.2f, swims %.2f, draft %.2f, jet %s".formatted(wild.id(), stats.letter(), stats.horsepower,
                    stats.mass, stats.topSpeed, stats.wild.crush, stats.wild.swims, stats.wild.draft, stats.wild.jet);
            com.mojang.logging.LogUtils.getLogger().info(line);
            check(helper, stats.canRun() && stats.problems.isEmpty(), line + " " + stats.problems);
            check(helper, wild.build().slots().stream().anyMatch(slot -> slot.kind.group == PartKind.Group.WILD) || wild.build().part(PartSlot.DIFFERENTIAL).stat("slip") >= 2.0F, line);
            check(helper, !wild.build().has(PartSlot.HULL) || stats.wild.afloat && stats.wild.propelled, line);
        }
        helper.succeed();
    }
}
