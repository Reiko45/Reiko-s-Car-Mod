package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.RestomodStats;
import com.reiko.cars.network.AlignmentPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.setup.Alignment;
import com.reiko.cars.setup.AlignmentMenu;
import com.reiko.cars.setup.AlignmentRackBlock;
import com.reiko.cars.setup.Handling;
import com.reiko.cars.setup.Knob;
import com.reiko.cars.setup.Knocks;
import com.reiko.cars.setup.PyrometerItem;
import com.reiko.cars.setup.Rack;
import com.reiko.cars.setup.TireHeat;
import io.netty.buffer.Unpooled;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Suspension that's put together out of arms, springs and shocks, wheels lined up on a rack, and what it all does to the way a car goes. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SetupGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    private static final CarType TYPE = CarType.SPORT_FRAME;
    private static final double MASS = 1300.0;

    private SetupGameTests() {
    }

    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                build = build.with(slot, Fitted.tight(part));
            }
        }
        return build;
    }

    private static Build built(String springs) {
        return with(Examples.of(TYPE), "suspension_arms", springs, "shocks_gas", "sway_bar_steel");
    }

    private static Alignment wheels(int camber, int toe) {
        return new Alignment(camber, camber, toe, toe, 0, 0, 0, 0, 0);
    }

    private static Build aligned(Build build, Alignment front, Alignment back) {
        return build.with(PartSlot.FRONT_SUSPENSION, build.get(PartSlot.FRONT_SUSPENSION).withAlign(front)).with(PartSlot.REAR_SUSPENSION, build.get(PartSlot.REAR_SUSPENSION).withAlign(back));
    }

    private static Handling handling(Build build) {
        return Handling.of(FrameKind.of(TYPE), build, MASS);
    }

    /** What's in one piece drives as it always has: every example there is, but for those that are here for this. */
    @GameTest(template = EMPTY)
    public static void suspensionInOnePieceIsAsItWas(GameTestHelper helper) {
        List<Examples.Wild> others = new ArrayList<>();
        List.of(Examples.wild(), Examples.rods(), Examples.wired(), Examples.weathered(), Examples.duty(), Examples.electric(), Examples.homes(), Examples.geared(), Examples.trips(), Examples.service()).forEach(others::addAll);
        for (Examples.Wild each : others) {
            check(helper, new BuildStats(FrameKind.of(each.type()), each.build()).handling.isPlain(), each.id() + " goes round corners the way it did");
        }
        int found = 0;
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                check(helper, new BuildStats(FrameKind.of(type), Examples.of(type)).handling.isPlain(), type + " goes round corners the way it did");
                found++;
            } else if (FrameKind.restomod(type) != null) {
                FrameKind frame = FrameKind.restomod(type);
                check(helper, new RestomodStats(frame, frame.stock).handling.isPlain(), type + " goes round corners the way it did");
                found++;
            }
        }
        check(helper, found > 30, "that's all of them: " + found);
        for (CustomPart part : CustomParts.ALL) {
            if (part.kind() == PartKind.SUSPENSION && !part.isFork() && part.stat("mounts") == 0.0F && FrameKind.of(TYPE).takes(PartSlot.FRONT_SUSPENSION, part)) {
                check(helper, handling(with(Examples.of(TYPE), part.id())).isPlain(), part.id() + " is as it was, both ends");
            }
        }
        helper.succeed();
    }

    /** Arms want springs and shocks of their own, and anything that has them built in won't take any. */
    @GameTest(template = EMPTY)
    public static void armsWantSpringsAndShocks(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = CustomCarGameTests.car(helper, TYPE);
            car.setBuild(Examples.of(TYPE));
            FrameKind frame = FrameKind.of(TYPE);
            Component no = Assembly.refusal(frame, car.build(), PartSlot.FRONT_SPRINGS, Fitted.tight(CustomParts.get("springs_sport")));
            check(helper, no != null && no.getContents() instanceof TranslatableContents says && says.getKey().equals("custom.reikocars.own_springs"), "it's got its own: " + no);

            Build bare = Examples.of(TYPE).without(PartSlot.FRONT_SUSPENSION).without(PartSlot.REAR_SUSPENSION);
            check(helper, Assembly.refusal(frame, bare, PartSlot.FRONT_SPRINGS, Fitted.tight(CustomParts.get("springs_sport"))) != null, "nothing to hold them yet");
            car.setBuild(bare);
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            CustomCarGameTests.fit(helper, player, car, PartSlot.FRONT_SUSPENSION, CustomCarGameTests.item("suspension_arms"));
            CustomCarGameTests.fit(helper, player, car, PartSlot.REAR_SUSPENSION, CustomCarGameTests.item("suspension_multilink"));
            check(helper, car.stats().problems.size() == 4, "and it wants two pairs of springs and two of shocks: " + car.stats().problems);
            for (PartSlot slot : List.of(PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS)) {
                CustomCarGameTests.fit(helper, player, car, slot, CustomCarGameTests.item("springs_sport"));
            }
            for (PartSlot slot : List.of(PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS)) {
                CustomCarGameTests.fit(helper, player, car, slot, CustomCarGameTests.item("shocks_race"));
            }
            check(helper, car.stats().problems.isEmpty() && car.stats().canRun(), "now it's all there: " + car.stats().problems);
            check(helper, car.build().get(PartSlot.FRONT_SHOCKS).part().stat("up") == 8.0F && !Handling.isBuilt(Examples.of(TYPE), true) && Handling.isBuilt(car.build(), true), "and it's been put together");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Springs, shocks and sway bars each do what it says on their boxes. */
    @GameTest(template = EMPTY)
    public static void springsShocksAndBarsDoTheirWork(GameTestHelper helper) {
        Handling soft = handling(built("springs_soft"));
        Handling plain = handling(built("springs_touring"));
        Handling race = handling(built("springs_race"));
        check(helper, soft.roll > plain.roll && plain.roll > race.roll && race.roll > 0.4, "stiffer leans less: " + soft.roll + ", " + plain.roll + ", " + race.roll);
        check(helper, soft.dive > race.dive && race.response > soft.response, "and dives less, and answers sooner");
        Build ends = built("springs_touring");
        Handling tail = handling(ends.with(PartSlot.REAR_SPRINGS, Fitted.tight(CustomParts.get("springs_race"))));
        Handling nose = handling(ends.with(PartSlot.FRONT_SPRINGS, Fitted.tight(CustomParts.get("springs_race"))));
        check(helper, tail.balance > 0.1 && nose.balance < -0.1 && Math.abs(plain.balance) < 0.1, "stiff at the back and its tail comes round: " + tail.balance + ", " + nose.balance);
        check(helper, tail.turns(0.9, 1.0) > plain.turns(0.9, 1.0) && nose.turns(0.9, 1.0) < plain.turns(0.9, 1.0), "which shows in how far it turns");
        Handling barBack = handling(with(ends, "sway_bar_rear"));
        Handling barFront = handling(with(ends, "sway_bar_front"));
        check(helper, barBack.balance > barFront.balance && barBack.roll < handling(ends.without(PartSlot.SWAY_BARS)).roll, "so does a bar at only one end");
        Build blade = with(ends, "sway_bar_blade");
        check(helper, handling(Knob.SWAY_BARS.set(blade, 5)).balance > handling(Knob.SWAY_BARS.set(blade, -5)).balance, "and one that's been turned");

        Build shocks = with(built("springs_race"), "shocks_adjustable");
        double best = 0.0;
        int at = -9;
        for (int click = -5; click <= 5; click++) {
            double grip = handling(Knob.FRONT_SHOCKS.set(Knob.REAR_SHOCKS.set(shocks, click), click)).cornering;
            if (grip > best) {
                best = grip;
                at = click;
            }
        }
        check(helper, at > -5 && best > handling(Knob.FRONT_SHOCKS.set(Knob.REAR_SHOCKS.set(shocks, -5), -5)).cornering + 0.01, "there's a right number of clicks for a spring: " + at + " for " + best);
        double none = handling(ends.without(PartSlot.FRONT_SHOCKS).without(PartSlot.REAR_SHOCKS)).cornering;
        check(helper, none < best - 0.05, "and none at all is no good: " + none + " against " + best);
        helper.succeed();
    }

    /** Camber, toe and caster: some's good, and too much isn't. */
    @GameTest(template = EMPTY)
    public static void wheelsCanBeLinedUp(GameTestHelper helper) {
        Build build = built("springs_sport");
        Handling plain = handling(build);
        double best = 0.0;
        int at = 9;
        for (int camber = 10; camber >= -50; camber -= 5) {
            double grip = handling(aligned(build, wheels(camber, 0), wheels(camber, 0))).cornering;
            if (grip > best) {
                best = grip;
                at = camber;
            }
        }
        check(helper, at <= -10 && at >= -35 && best > plain.cornering + 0.02, "a couple of degrees in is best: " + at / 10.0 + " for " + best + " against " + plain.cornering);
        Handling much = handling(aligned(build, wheels(-50, 0), wheels(-50, 0)));
        Handling out = handling(aligned(build, wheels(15, 0), wheels(15, 0)));
        check(helper, much.wears > 1.2 && much.straight < 0.95 && out.cornering < plain.cornering, "too much wears its tires and doesn't stop as well, and leaning out's no good at all");

        Handling darts = handling(aligned(build, wheels(0, -8), Alignment.FACTORY));
        Handling steady = handling(aligned(build, wheels(0, 8), Alignment.FACTORY));
        check(helper, darts.response > plain.response && darts.steady < 0.0 && steady.response < plain.response && steady.steady > 0.0, "toe-out darts, toe-in's steady");
        check(helper, darts.wears > 1.2 && steady.wears > 1.2 && darts.rolls < 1.0, "and both wear");
        check(helper, handling(aligned(build, Alignment.FACTORY, wheels(0, -12))).balance > plain.balance + 0.1, "toe-out at the back wants to come round");
        double most = 0.0;
        for (int tick = 0; tick < 200; tick++) {
            most = Math.max(most, Math.abs(darts.wanders(tick, 1.1)));
            check(helper, steady.wanders(tick, 1.1) == 0.0 && darts.wanders(tick, 0.3) == 0.0, "and only one of them wanders, and only when it's going");
        }
        check(helper, most > 0.02, "it wanders by " + most);

        Handling caster = handling(aligned(build, Alignment.FACTORY.with(Alignment.What.CASTER, 8), Alignment.FACTORY));
        check(helper, caster.steady > plain.steady && caster.response < plain.response && caster.catches(30.0) < 0.0 && caster.catches(-30.0) > 0.0 && plain.catches(30.0) == 0.0, "caster steadies it, and catches slides");
        Handling pulls = handling(aligned(build, new Alignment(-30, 0, 0, 0, 0, 0, 0, 0, 0), Alignment.FACTORY));
        Handling other = handling(aligned(build, new Alignment(0, -30, 0, 0, 0, 0, 0, 0, 0), Alignment.FACTORY));
        check(helper, pulls.pull * other.pull < 0.0, "one side only, and it pulls to one side: " + pulls.pull + ", " + other.pull);
        near(helper, pulls.pull, -other.pull, "as much one way as the other");

        CustomPart axle = CustomParts.get("suspension_four_link");
        CustomPart stance = CustomParts.get("suspension_stance");
        check(helper, Alignment.least(axle, Alignment.What.CAMBER_LEFT) == -10 && Alignment.least(stance, Alignment.What.CAMBER_LEFT) == -120, "how far it goes is up to its arms");
        check(helper, Fitted.tight(axle).withAlign(wheels(-90, 90)).align().equals(wheels(-10, Alignment.most(axle, Alignment.What.TOE_LEFT))), "and no further");
        helper.succeed();
    }

    /** It's saved with the car, and sent to whoever's looking at it; and a car nobody's touched is the same size it was. */
    @GameTest(template = EMPTY)
    public static void alignmentIsKept(GameTestHelper helper) {
        Alignment set = new Alignment(-25, -120, 40, -40, 12, -3, 4, -5, 6);
        Fitted arms = Fitted.tight(CustomParts.get("suspension_stance")).withAlign(set);
        check(helper, arms.align().equals(set), "it took all of that: " + arms.align());
        var saved = Fitted.CODEC.encodeStart(NbtOps.INSTANCE, arms).getOrThrow();
        check(helper, Fitted.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(arms), "saved and read back: " + saved);
        check(helper, !Fitted.CODEC.encodeStart(NbtOps.INSTANCE, arms.withAlign(Alignment.FACTORY)).getOrThrow().toString().contains("align"), "nothing's written for one that's as it came");
        Build build = aligned(built("springs_race"), wheels(-12, 3), wheels(-7, 0));
        for (Build each : List.of(build, Examples.of(TYPE), Examples.setUp("knock_kneed").build())) {
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            Build.STREAM_CODEC.encode(buf, each);
            check(helper, Build.STREAM_CODEC.decode(buf).equals(each) && buf.readableBytes() == 0, "sent and received");
            buf.release();
            check(helper, Build.CODEC.parse(NbtOps.INSTANCE, Build.CODEC.encodeStart(NbtOps.INSTANCE, each).getOrThrow()).getOrThrow().equals(each), "saved and loaded");
        }
        ItemStack off = CustomPartItem.stack(arms);
        check(helper, CustomPartItem.fitted(off, 0).align().equals(Alignment.FACTORY), "off the car, it's just arms");
        helper.succeed();
    }

    /** A rack with a car in front of it: with both of its front wheels on plates, or not. */
    private static CustomCar park(GameTestHelper helper, ServerPlayer owner, boolean plates) {
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 14; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        CustomCar car = CustomCarGameTests.car(helper, TYPE);
        Vec3 at = helper.absoluteVec(new Vec3(5.0, 1.0, 5.0));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        car.setBuild(built("springs_sport"));
        car.setOwner(owner);
        if (plates) {
            for (int wheel = 0; wheel < 2; wheel++) {
                BlockPos foot = BlockPos.containing(com.reiko.cars.offroad.Terrain.at(car, com.reiko.cars.offroad.Terrain.foot(car, wheel)).add(0.0, 0.2, 0.0));
                helper.getLevel().setBlockAndUpdate(foot, ModBlocks.TURN_PLATE.get().defaultBlockState());
            }
        }
        BlockPos rack = helper.absolutePos(new BlockPos(1, 1, 8));
        helper.getLevel().setBlockAndUpdate(rack, ModBlocks.ALIGNMENT_RACK.get().defaultBlockState());
        helper.getLevel().setBlockAndUpdate(rack.above(), ModBlocks.ALIGNMENT_RACK.get().defaultBlockState().setValue(AlignmentRackBlock.HALF, DoubleBlockHalf.UPPER));
        owner.moveTo(helper.absoluteVec(new Vec3(2.5, 1.0, 9.5)));
        return car;
    }

    /** The rack finds a car on its plates, sets it for whoever it belongs to, and nobody else. */
    @GameTest(template = YARD)
    public static void theRackSetsACar(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer other = join(helper);
        run(helper, () -> leave(helper, owner, other), () -> {
            BlockPos rack = helper.absolutePos(new BlockPos(1, 1, 8));
            CustomCar car = park(helper, owner, false);
            check(helper, Rack.status(helper.getLevel(), rack, owner) == Rack.Status.OFF_PLATES, "it wants to be on plates: " + Rack.status(helper.getLevel(), rack, owner));
            car.discard();
            car = park(helper, owner, true);
            check(helper, Rack.car(helper.getLevel(), rack) == car && Rack.status(helper.getLevel(), rack, owner) == Rack.Status.READY, "now it's ready: " + Rack.status(helper.getLevel(), rack, owner));
            check(helper, Rack.status(helper.getLevel(), rack, other) == Rack.Status.NOT_YOURS, "but not for anybody");

            AlignmentMenu menu = new AlignmentMenu(7, owner, rack);
            check(helper, menu.carId() == car.getId() && menu.stillValid(owner), "the menu knows which car");
            menu.act(owner, Alignment.What.CAMBER_LEFT.ordinal() + AlignmentPayload.BOTH, -20);
            Alignment front = car.build().get(PartSlot.FRONT_SUSPENSION).align();
            check(helper, front.camberLeft() == -20 && front.camberRight() == -20 && car.build().get(PartSlot.REAR_SUSPENSION).align().equals(Alignment.FACTORY), "both front wheels: " + front);
            menu.act(owner, Alignment.What.TOE_RIGHT.ordinal() + AlignmentPayload.REAR, 4);
            Alignment back = car.build().get(PartSlot.REAR_SUSPENSION).align();
            check(helper, back.toeRight() == 4 && back.toeLeft() == 0, "one back wheel: " + back);
            menu.act(owner, Alignment.What.CASTER.ordinal() + AlignmentPayload.REAR, 4);
            check(helper, car.build().get(PartSlot.REAR_SUSPENSION).align().equals(back), "there's no caster at the back");
            menu.act(owner, Alignment.What.CAMBER_LEFT.ordinal(), -9999);
            check(helper, car.build().get(PartSlot.FRONT_SUSPENSION).align().camberLeft() == -50, "only as far as it goes");
            menu.act(owner, AlignmentPayload.KNOB + Knob.FRONT_HEIGHT.ordinal(), 99);
            check(helper, car.build().get(PartSlot.FRONT_SUSPENSION).setting() == 3, "nor any higher than that");
            Build before = car.build();
            for (int odd : new int[] {-1, 5, 7, 31, 45, 63, 66, 1000}) {
                menu.act(owner, odd, 3);
            }
            menu.act(other, Alignment.What.TOE_LEFT.ordinal(), 3);
            check(helper, car.build().equals(before), "nothing else does anything");
            check(helper, before.get(PartSlot.FRONT_SPRINGS).align().equals(Alignment.FACTORY), "and springs aren't lined up");
            menu.act(owner, AlignmentPayload.FACTORY, 0);
            check(helper, car.build().get(PartSlot.FRONT_SUSPENSION).align().equals(Alignment.FACTORY) && car.build().get(PartSlot.REAR_SUSPENSION).align().equals(Alignment.FACTORY), "all back as it came");
            check(helper, owner.getAdvancements().getOrStartProgress(helper.getLevel().getServer().getAdvancements().get(ReikoCars.id("lined_up"))).isDone(), "and that's an advancement");
            check(helper, Math.abs(Rack.corners(car, Rack.handling(car)) / (0.86 * car.stats().grip) - car.stats().handling.cornering) < 1.0E-6, "it says how hard it corners");

            helper.getLevel().destroyBlock(rack.above(), false);
            check(helper, helper.getLevel().getBlockState(rack).isAir(), "it comes away in one piece");
        });
        leave(helper, owner, other);
        helper.succeed();
    }

    /** A crash knocks the wheels it hit out of line; a rack puts them back. Older sorts of suspension never minded, and still don't. */
    @GameTest(template = YARD)
    public static void crashesKnockWheelsOut(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        run(helper, () -> leave(helper, owner), () -> {
            CustomCar car = park(helper, owner, true);
            car.setBuild(aligned(car.build(), wheels(-15, 0), Alignment.FACTORY));
            Knocks.landed(car, 1.0);
            check(helper, !car.build().get(PartSlot.FRONT_SUSPENSION).align().isKnocked(), "a hop's nothing");
            Knocks.landed(car, 9.0);
            Alignment out = car.build().get(PartSlot.FRONT_SUSPENSION).align();
            check(helper, out.isKnocked() && out.camber(true) < -1.5 && out.camberLeft() == -15, "nine blocks isn't: " + out);
            check(helper, car.stats().handling.wears > handling(aligned(car.build(), wheels(-15, 0), Alignment.FACTORY)).wears, "it wears its tires");
            AlignmentMenu menu = new AlignmentMenu(7, owner, helper.absolutePos(new BlockPos(1, 1, 8)));
            menu.act(owner, AlignmentPayload.STRAIGHTEN, 0);
            check(helper, car.build().get(PartSlot.FRONT_SUSPENSION).align().equals(wheels(-15, 0)), "straightened: back to where it was set");

            car.setBuild(Examples.of(TYPE));
            Knocks.landed(car, 12.0);
            check(helper, car.build().equals(Examples.of(TYPE)), "what's in one piece, and never was on a rack, stays as it was");
            check(helper, CarsConfig.get(CarsConfig.ALIGNMENT), "and it's all a setting");
        });
        leave(helper, owner);
        helper.succeed();
    }

    /** Hands off the wheel, a car that's lined up goes straight on, and one that isn't drifts away to one side. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void aCarThatsOutPullsToOneSide(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        double[] off = new double[2];
        for (int round = 0; round < 2; round++) {
            int which = round;
            CustomCar[] car = new CustomCar[1];
            helper.runAfterDelay(1 + round * 70, () -> {
                Build build = built("springs_sport");
                car[0] = WildGameTests.driven(helper, driver, TYPE, which == 0 ? build : aligned(build, new Alignment(0, 0, 20, -20, 0, 0, 0, 0, 0), Alignment.FACTORY), 5.0, 1.0, 4.0);
                driver.startRiding(car[0], true);
            });
            for (int i = 1; i <= 45; i++) {
                helper.runAfterDelay(1 + round * 70 + i, () -> car[0].setInput(car[0].getZ() < helper.absoluteVec(new Vec3(5.0, 1.0, 22.0)).z, false, false, false, false));
            }
            helper.runAfterDelay(1 + round * 70 + 46, () -> {
                off[which] = net.minecraft.util.Mth.wrapDegrees(car[0].getYRot());
                driver.stopRiding();
                car[0].discard();
            });
        }
        helper.runAfterDelay(145, () -> {
            run(helper, done, () -> check(helper, Math.abs(off[0]) < 0.01 && Math.abs(off[1]) > 0.5, "straight on, and round by itself: " + off[0] + ", " + off[1]));
            done.run();
            helper.succeed();
        });
    }

    /** What's on its tires tells whoever's got a pyrometer how it's set up. */
    @GameTest(template = EMPTY)
    public static void tiresTellHowItsSetUp(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = CustomCarGameTests.car(helper, TYPE);
            Build build = built("springs_sport");
            car.setBuild(build);
            check(helper, !car.tireHeat().read(car, 0).warm(), "cold to begin with");
            int best = (int) Math.round(car.stats().handling.front.ideal * 10.0);
            int[] wanted = {-50, best, 15};
            for (int i = 0; i < wanted.length; i++) {
                car.setBuild(aligned(build, wheels(wanted[i], 0), wheels(wanted[i], 0)));
                car.tireHeat().warm(car, 50.0);
                TireHeat.Reading reading = car.tireHeat().read(car, 1);
                check(helper, reading.warm() && reading.verdict() == i - 1, "with " + wanted[i] / 10.0 + " degrees: " + reading);
            }
            for (int tick = 0; tick < 200; tick++) {
                car.tireHeat().tick(car, 1.0);
            }
            double hot = car.tireHeat().read(car, 0).middle();
            for (int tick = 0; tick < 4000; tick++) {
                car.tireHeat().tick(car, 0.0);
            }
            check(helper, car.tireHeat().read(car, 0).middle() < hot - 15.0, "and they cool down");
            for (Component line : PyrometerItem.lines(new TireHeat.Reading(2, 80.0, 75.0, 70.0, true))) {
                check(helper, !line.getString().isBlank(), "it says so");
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TIRE_PYROMETER.get()));
            car.tireHeat().warm(car, 50.0);
            check(helper, com.reiko.cars.offroad.Recovery.useOn(car, player, InteractionHand.MAIN_HAND).consumesAction(), "and it's used on a car");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The four example cars are whole, every one's been set up, and they're as different as they look. */
    @GameTest(template = EMPTY)
    public static void theSetUpCarsAreAllThere(GameTestHelper helper) {
        check(helper, Examples.setUp().size() == 4, "four of them");
        for (Examples.Wild each : Examples.setUp()) {
            BuildStats stats = new BuildStats(FrameKind.of(each.type()), each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, stats.handling.front.built && stats.handling.back.built && !stats.handling.isPlain(), each.id() + " has been set up");
            Build put = Build.EMPTY;
            for (PartSlot slot : each.build().slots()) {
                Component no = Assembly.refusal(FrameKind.of(each.type()), put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + (no == null ? "" : no.getString()));
                put = put.with(slot, each.build().get(slot));
            }
        }
        Handling canyon = stats("canyon_carver").handling;
        Handling drift = stats("lock_to_lock").handling;
        Handling low = stats("knock_kneed").handling;
        check(helper, canyon.cornering > 1.05 && canyon.balance > -0.2 && canyon.balance < 0.3 && canyon.wears < 1.6, "one for corners: " + canyon.cornering + ", " + canyon.balance + ", " + canyon.wears);
        check(helper, drift.lock > 15.0 && drift.balance > canyon.balance && drift.returns > canyon.returns, "one for going sideways: " + drift.balance);
        check(helper, low.cornering < 0.9 && low.wears > 2.0 && low.front.camber[0] <= -10.0, "one for standing about: " + low.cornering + ", " + low.wears);
        check(helper, stats("whoop_runner").handling.roll > canyon.roll && stats("whoop_runner").rough > stats("canyon_carver").rough + 0.2, "and one for the desert");
        helper.succeed();
    }

    private static BuildStats stats(String id) {
        Examples.Wild each = Examples.setUp(id);
        return new BuildStats(FrameKind.of(each.type()), each.build());
    }

    /** Everything there is to read has words, and everything there is to use can be made. */
    @GameTest(template = EMPTY)
    public static void setupHasWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<Component> said = new ArrayList<>();
        for (Knob knob : Knob.ALL) {
            said.addAll(List.of(knob.displayName(), knob.about(), knob.needs()));
            for (Examples.Wild each : Examples.setUp()) {
                for (int at = knob.least(each.build()); at <= knob.most(each.build()); at++) {
                    said.add(knob.text(knob.set(each.build(), at)));
                }
            }
        }
        for (Rack.Status status : Rack.Status.ALL) {
            if (status != Rack.Status.READY) {
                said.add(Component.translatable("gui.reikocars.alignment.says." + status.name().toLowerCase(java.util.Locale.ROOT)));
            }
        }
        for (double[] edges : new double[][] {{90, 70}, {70, 90}, {80, 80}}) {
            for (int wheel = 0; wheel < 4; wheel++) {
                said.addAll(PyrometerItem.lines(new TireHeat.Reading(wheel, edges[0], 80.0, edges[1], true)));
                said.addAll(PyrometerItem.lines(new TireHeat.Reading(wheel, edges[0], 80.0, edges[1], false)));
            }
        }
        int parts = 0;
        for (CustomPart part : CustomParts.ALL) {
            if (part.kind() == PartKind.SPRINGS || part.kind() == PartKind.SHOCKS || part.stat("mounts") > 0.0F || part.stat("lock") > 0.0F || part.stat("rears") > 0.0F || part.stat("antiroll") > 0.0F) {
                said.addAll(PartText.stats(part, com.reiko.cars.custom.Grade.STOCK));
                said.add(part.displayName());
                parts++;
            }
        }
        check(helper, parts >= 22, "that's all the parts: " + parts);
        for (PartSlot slot : List.of(PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS, PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS)) {
            said.add(slot.displayName());
        }
        for (Component each : said) {
            if (each.getContents() instanceof TranslatableContents contents) {
                check(helper, words.has(contents.getKey()), "words for " + contents.getKey());
            }
        }
        for (String id : List.of("alignment_rack", "turn_plate", "tire_pyrometer")) {
            var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id(id));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for a " + id);
        }
        for (var block : List.of(ModBlocks.ALIGNMENT_RACK, ModBlocks.TURN_PLATE)) {
            check(helper, block.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), block.getId() + " is dug up with a pickaxe");
        }
        helper.succeed();
    }
}
