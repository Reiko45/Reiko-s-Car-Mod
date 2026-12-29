package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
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
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Stance;
import com.reiko.cars.hop.HopStickBlock;
import com.reiko.cars.hop.HopStickBlockEntity;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.stripe.Line;
import com.reiko.cars.stripe.Stripes;
import com.reiko.cars.stripe.StripingBrushItem;
import com.reiko.cars.stripe.StripingBrushItem.Dip;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wrap.View;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Hot rods and lowriders: their frames and parts, pumps in the trunk, and lines painted by hand. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class HotRodGameTests {
    private static final String EMPTY = "empty";
    private static final InteractionHand MAIN = InteractionHand.MAIN_HAND;

    private HotRodGameTests() {
    }

    private static Fitted part(String id) {
        return Fitted.tight(CustomParts.get(id));
    }

    /** The ready-made ones all run, with nothing the matter with them. */
    @GameTest(template = EMPTY)
    public static void hotRodExamplesRun(GameTestHelper helper) {
        List<Examples.Wild> all = new java.util.ArrayList<>(Examples.rods());
        for (CarType type : new CarType[] {CarType.HIGHBOY_FRAME, CarType.LOWRIDER_FRAME}) {
            all.add(new Examples.Wild(type.id(), type, Examples.color(type), Examples.of(type), com.reiko.cars.wiring.Wiring.NONE));
        }
        for (Examples.Wild rod : all) {
            BuildStats stats = new BuildStats(FrameKind.of(rod.type()), rod.build());
            String line = "%s: class %s, %.0f hp, %.0f kg, top %.2f".formatted(rod.id(), stats.letter(), stats.horsepower, stats.mass, stats.topSpeed);
            com.mojang.logging.LogUtils.getLogger().info(line);
            check(helper, stats.canRun() && stats.problems.isEmpty(), line + " " + stats.problems);
            FrameKind frame = FrameKind.of(rod.type()).shaped(rod.build().work());
            for (PartSlot slot : rod.build().slots()) {
                check(helper, frame.takes(slot, rod.build().part(slot)), rod.id() + " takes no " + rod.build().part(slot).id());
            }
        }
        helper.succeed();
    }

    /** More pumps throw it higher, one on the next, and higher the more there are. */
    @GameTest(template = EMPTY)
    public static void pumpsHopHigher(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.LOWRIDER_FRAME);
        Build plain = Examples.of(CarType.LOWRIDER_FRAME).without(PartSlot.PUMPS);
        float last = 0.0F;
        for (String pumps : new String[] {null, "pumps_double", "pumps_quad", "pumps_show"}) {
            BuildStats stats = new BuildStats(frame, pumps == null ? plain : plain.with(PartSlot.PUMPS, part(pumps)));
            Stance stance = new Stance();
            stance.fit(frame, stats.front, stats.back, stats.punch);
            for (int i = 0; i < 40; i++) {
                stance.tick();
            }
            float top = 0.0F;
            for (int hop = 0; hop < 8; hop++) {
                stance.hop(Stance.FRONT, stance.nextHop(hop > 0));
                int ticks = 0;
                do {
                    stance.tick();
                    top = Math.max(top, stance.wheelUp(0, 1.0F));
                } while (!stance.canHop() && ++ticks < 100);
            }
            check(helper, top > last * 1.15F && top > 8.0F && top < 48.0F, pumps + " throws its front wheels up " + top + ", after " + last);
            check(helper, pumps == null ? stats.pumpThirst == 1.0F : stats.pumpThirst > 1.2F, pumps + " drinks " + stats.pumpThirst);
            last = top;
        }
        helper.succeed();
    }

    /** What a trunk's long enough for: pumps behind a subwoofer in some, and one or the other in most. */
    @GameTest(template = EMPTY)
    public static void pumpsShareTheTrunk(GameTestHelper helper) {
        int both = 0;
        int either = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isLittle() || type.name().contains("TRAILER")) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build plain = Examples.of(type);
            for (PartSlot slot : List.of(PartSlot.PUMPS, PartSlot.SUBWOOFER)) {
                plain = plain.without(slot);
            }
            if (!frame.has(PartSlot.PUMPS)) {
                check(helper, !frame.has(PartSlot.SUBWOOFER), type.id() + " has a trunk, and should take pumps");
                continue;
            }
            Fitted pumps = part("pumps_quad");
            Fitted sub = part("sub_single");
            check(helper, !frame.places("pumps_" + plain.part(PartSlot.REAR_BODY).id()).isEmpty(), type.id() + " has nowhere for them");
            check(helper, Assembly.refusal(frame, plain, PartSlot.PUMPS, pumps) == null, type.id() + " takes pumps");
            boolean first = Assembly.refusal(frame, plain.with(PartSlot.PUMPS, pumps), PartSlot.SUBWOOFER, sub) == null;
            boolean then = Assembly.refusal(frame, plain.with(PartSlot.SUBWOOFER, sub), PartSlot.PUMPS, pumps) == null;
            check(helper, first == then, type.id() + ": whichever goes in first");
            both += first ? 1 : 0;
            either += first ? 0 : 1;
        }
        check(helper, both > 0 && either > 0, both + " take both, " + either + " one");
        helper.succeed();
    }

    /** Pumps are worth opening the trunk for, and don't play anything. */
    @GameTest(template = EMPTY)
    public static void pumpsAreShownOff(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = CustomCarGameTests.car(helper, CarType.LOWRIDER_FRAME);
        car.setBuild(Examples.of(CarType.LOWRIDER_FRAME));
        car.setCharge(1.0F);
        check(helper, car.setShowing(player, true) && car.openings().isOpen(Leaf.Opens.TRUNK), "it opens");
        check(helper, !car.playsToNobody() && !CarRadio.on(car.radioState()), "in silence");
        helper.runAfterDelay(20, () -> {
            check(helper, car.isShowing(), "and stays open");
            check(helper, car.setShowing(player, false) && !car.isShowing(), "till it's shut");
            car.discard();
            leave(helper, player);
            helper.succeed();
        });
    }

    /** An ornament goes on any nose that isn't flat, and needs one. */
    @GameTest(template = EMPTY)
    public static void ornamentsNeedANose(GameTestHelper helper) {
        List<CustomPart> all = CustomParts.of(PartKind.ORNAMENT);
        check(helper, all.size() == 9, "there are nine: " + all.size());
        for (CarType type : CarType.values()) {
            if (!type.isCustom() || type.isLittle() || type.name().contains("TRAILER")) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build plain = Examples.of(type).without(PartSlot.ORNAMENT);
            boolean flat = frame.places("ornament").isEmpty();
            check(helper, frame.has(PartSlot.ORNAMENT) != flat, type.id() + (flat ? " has nowhere for one" : " has somewhere for one"));
            if (!flat) {
                check(helper, Assembly.refusal(frame, plain, PartSlot.ORNAMENT, part("ornament_ram")) == null, type.id() + " takes one");
                check(helper, frame.needs(PartSlot.ORNAMENT).contains(PartSlot.FRONT_END), type.id() + " needs a front for it");
            }
        }
        helper.succeed();
    }

    /** A trunk with nothing but pumps in it opens from a switch, as one with a subwoofer does; and an empty one doesn't. */
    @GameTest(template = EMPTY)
    public static void pumpsGoOnASwitch(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.LOWRIDER_FRAME);
        Build plain = Examples.of(CarType.LOWRIDER_FRAME).without(PartSlot.PUMPS).without(PartSlot.SUBWOOFER);
        car.setBuild(plain);
        check(helper, !Device.TRUNK.isOn(car), "nothing to show");
        car.setBuild(plain.with(PartSlot.SUBWOOFER, part("sub_single")));
        check(helper, Device.TRUNK.isOn(car), "a subwoofer");
        car.setBuild(plain.with(PartSlot.PUMPS, part("pumps_double")));
        check(helper, Device.TRUNK.isOn(car), "or pumps");
        car.discard();
        helper.succeed();
    }

    // ---- pinstripes ----

    /** A line through places given in pixels: x, y and z of each. */
    private static Line line(View view, boolean mirrored, boolean joined, double... places) {
        return new Line(view, 0xF6B21B, Line.Sort.LEAF, 12, mirrored, joined, Arrays.stream(places).mapToInt(at -> (int) Math.round(at * Line.FINE)).toArray());
    }

    /** Sent, saved and as a code, stripes come out as they went in; and nothing anybody sends is anything else. */
    @GameTest(template = EMPTY)
    public static void stripesTravelAsCodes(GameTestHelper helper) {
        Random random = new Random(11);
        for (int i = 0; i < 12; i++) {
            List<Line> lines = new ArrayList<>();
            for (int n = 0; n < i * i * 5; n++) { // from none at all to more than there's room for
                int[] places = new int[3 * (1 + random.nextInt(14))];
                for (int k = 0; k < places.length; k++) {
                    places[k] = k < 3 ? random.nextInt(4000) - 2000 : places[k - 3] + random.nextInt(200) - 100;
                }
                boolean again = n > 0 && random.nextBoolean();
                lines.add(new Line(View.ALL[random.nextInt(View.ALL.length)], again ? lines.get(n - 1).color : random.nextInt(1 << 24), Line.Sort.ALL.get(random.nextInt(Line.Sort.ALL.size())),
                        again ? lines.get(n - 1).width : random.nextInt(60), random.nextBoolean(), n > 0 && random.nextInt(4) == 0, places));
            }
            Stripes stripes = new Stripes(lines);
            check(helper, stripes.lines.size() == Math.min(lines.size(), Stripes.MOST_LINES) && stripes.full() <= 1.0F, "as many as there's room for: " + stripes);
            String code = stripes.code();
            check(helper, code.length() <= Stripes.LONGEST_CODE, "not too long: " + code.length());
            check(helper, stripes.equals(Stripes.read("Try mine: " + code + " bye")), stripes + " in " + code.length() + " letters");
            int half = code.length() / 2;
            check(helper, stripes.equals(Stripes.read(code.substring(0, half) + "\n" + code.substring(half) + "\nthanks!")), "over two lines, with more after it");
            check(helper, Stripes.read(code.substring(0, code.length() - 3)) == null, "not without its end");
            ByteBuf out = Unpooled.buffer();
            Stripes.STREAM_CODEC.encode(out, stripes);
            check(helper, stripes.equals(Stripes.STREAM_CODEC.decode(out)) && out.readableBytes() == 0, "to other players and back");
            check(helper, stripes.equals(Stripes.CODEC.parse(NbtOps.INSTANCE, Stripes.CODEC.encodeStart(NbtOps.INSTANCE, stripes).getOrThrow()).getOrThrow()), "saved and loaded");
        }
        for (String bad : new String[] {"", "RKP1-", "RKP1-AAAA", "RKP1-!!", "RKW1-abcdef", "hello"}) {
            check(helper, Stripes.read(bad) == null, "not stripes: " + bad);
        }
        for (int i = 0; i < 200; i++) {
            byte[] junk = new byte[random.nextInt(400)];
            random.nextBytes(junk);
            if (junk.length > 0 && i % 2 == 0) {
                junk[0] = 1;
            }
            check(helper, Stripes.unpacked(junk) != null, "junk");
        }
        helper.succeed();
    }

    /** By hand: a line for whoever's car it is, one off again, and a rag that takes the middle out of one, on both sides. */
    @GameTest(template = EMPTY)
    public static void stripesArePulledByHand(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, owner, stranger), () -> {
            CustomCar car = CustomCarGameTests.car(helper, CarType.LOWRIDER_FRAME);
            car.setBuild(Examples.of(CarType.LOWRIDER_FRAME));
            car.setOwner(owner);
            for (ServerPlayer player : new ServerPlayer[] {owner, stranger}) {
                player.setGameMode(GameType.SURVIVAL);
                player.moveTo(car.position().add(2.0, 0.0, 0.0));
                player.setItemInHand(MAIN, new ItemStack(ModItems.STRIPING_BRUSH.get()));
            }
            StripingBrushItem.dip(owner, MAIN, new Dip(0x1F9E97, Line.Sort.ENAMEL, 12, true, false));
            Line side = line(View.LEFT, false, false, -14, 10, -20, -14, 10, 0, -14, 10, 20);
            Line nose = line(View.TOP, false, false, -8, 12, -20, -4, 12, -22, 0, 12, -24);
            check(helper, !StripingBrushItem.paint(stranger, car, MAIN, List.of(side)) && car.stripes().isNone(), "not on somebody else's car");
            check(helper, !StripingBrushItem.paint(owner, car, MAIN, List.of()) && !earned(owner, "pull_a_line"), "nor with nothing");
            check(helper, StripingBrushItem.paint(owner, car, MAIN, List.of(side)) && earned(owner, "pull_a_line"), "on their own");
            Line on = car.stripes().lines.getFirst();
            check(helper, on.color == 0x1F9E97 && on.sort == Line.Sort.ENAMEL && on.mirrored, "with what's on the brush, and not what they say is");
            check(helper, StripingBrushItem.paint(owner, car, MAIN, List.of(nose, side)) && car.stripes().lines.size() == 3 && car.stripes().pulls() == 2, "one pull over two sides");
            check(helper, owner.getMainHandItem().getDamageValue() == 2, "a hair a line: " + owner.getMainHandItem().getDamageValue());

            // As an item and back, and in a saved world.
            Stripes had = car.stripes();
            check(helper, had.equals(car.toItem().get(ModDataComponents.STRIPES.get())), "they stay on in the hand");
            CustomCar again = CustomCarGameTests.car(helper, CarType.LOWRIDER_FRAME);
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, had.equals(again.stripes()), "and when the world's saved");
            again.discard();

            check(helper, !StripingBrushItem.takeOff(stranger, car, MAIN, false) && car.stripes().equals(had), "a stranger can't wipe them");
            check(helper, StripingBrushItem.takeOff(owner, car, MAIN, false) && car.stripes().lines.size() == 1, "the last pull comes off whole");
            Line rag = new Line(View.LEFT, 0, Line.Sort.ENAMEL, Line.WIDEST, false, false, new int[] {-14 * Line.FINE, 10 * Line.FINE, 0});
            check(helper, StripingBrushItem.wipe(owner, car, MAIN, rag) && car.stripes().pulls() == 1, "what's left of a pull is still one: " + car.stripes());
            check(helper, car.stripes().lines.stream().noneMatch(line -> {
                for (int i = 0; i < line.count(); i++) {
                    if (Math.abs(line.at(i, 2)) < 1.0F) {
                        return true;
                    }
                }
                return false;
            }), "with a gap where the rag was");
            check(helper, StripingBrushItem.copy(owner, car, MAIN, had) && car.stripes().pulls() == 3, "somebody's design, over it");
            check(helper, StripingBrushItem.takeOff(owner, car, MAIN, true) && car.stripes().isNone() && !StripingBrushItem.takeOff(owner, car, MAIN, true), "all of it off");
            owner.moveTo(car.position().add(30.0, 0.0, 0.0));
            check(helper, !StripingBrushItem.paint(owner, car, MAIN, List.of(side)), "not from over there");
            car.discard();
        });
        leave(helper, owner, stranger);
        helper.succeed();
    }

    /** Sixty lines with one brush is a steady hand. */
    @GameTest(template = EMPTY)
    public static void sixtyLinesIsASteadyHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = CustomCarGameTests.car(helper, CarType.HIGHBOY_FRAME);
            car.setBuild(Examples.of(CarType.HIGHBOY_FRAME));
            car.setOwner(player);
            player.setGameMode(GameType.SURVIVAL);
            player.moveTo(car.position().add(2.0, 0.0, 0.0));
            player.setItemInHand(MAIN, new ItemStack(ModItems.STRIPING_BRUSH.get()));
            for (int i = 1; i <= 60; i++) {
                check(helper, !earned(player, "steady_hand") && StripingBrushItem.paint(player, car, MAIN, List.of(line(View.LEFT, true, false, -9, 10, i * 0.1, -9, 12, i * 0.1))), "line " + i);
            }
            check(helper, earned(player, "steady_hand"), "sixty");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Lines stay where they were on the metal: lower with the roof, further back in a longer car, and on one half or the other. */
    @GameTest(template = EMPTY)
    public static void stripesMoveWithTheMetal(GameTestHelper helper) {
        CarType type = CarType.LOWRIDER_FRAME;
        FrameKind plain = FrameKind.of(type);
        CustomCar car = CustomCarGameTests.car(helper, type);
        Build build = Examples.of(type).without(PartSlot.ROOF_EXTRA);
        car.setBuild(build);
        Line nose = line(View.LEFT, true, false, -14, 9, -24, -14, 9, -20);
        Line tail = line(View.LEFT, true, false, -14, 9, 30, -14, 9, 34);
        Line roof = line(View.TOP, true, false, -4, 21.5, 6, 0, 21.5, 7);
        car.setStripes(new Stripes(List.of(nose, tail, roof)));
        car.setBuild(build.withWork(new Metalwork(new Metalwork.Form(4, 4, 0, Metalwork.Half.WHOLE, null), 0L, 0L)));
        List<Line> low = car.stripes().lines;
        check(helper, low.size() == 3 && low.get(0).equals(nose) && low.get(1).equals(tail), "a chopped roof leaves the sides be: " + low);
        check(helper, low.get(2).at(0, 1) < roof.at(0, 1) - 2.0F && Math.abs(low.get(2).at(0, 0) - roof.at(0, 0)) < 1.0F, "and takes its own lines down: " + low.get(2).at(0, 1));
        car.setBuild(build);
        for (int i = 0; i < 3; i++) {
            check(helper, apart(car.stripes().lines.get(i), List.of(nose, tail, roof).get(i)) < 0.1F, "and back up: line " + i + " is " + car.stripes().lines.get(i).at(0, 1));
        }
        car.setBuild(build.withWork(new Metalwork(new Metalwork.Form(0, 0, 8, Metalwork.Half.WHOLE, null), 0L, 0L)));
        float gap = car.stripes().lines.get(1).at(0, 2) - car.stripes().lines.get(0).at(0, 2);
        float longer = car.frame().length() * 16.0F - plain.length() * 16.0F;
        check(helper, longer > 7.5F && Math.abs(gap - 54.0F - longer) < 0.2F, "two sections further apart: " + gap + ", in a car " + longer + " longer");
        car.discard();
        helper.succeed();
    }

    private static float apart(Line one, Line other) {
        float most = one.count() == other.count() ? 0.0F : 99.0F;
        for (int i = 0; i < Math.min(one.count(), other.count()); i++) {
            for (int axis = 0; axis < 3; axis++) {
                most = Math.max(most, Math.abs(one.at(i, axis) - other.at(i, axis)));
            }
        }
        return most;
    }

    /** Each ready-made one comes with its pinstripes on, and they're on it: none hang in the air beside it. */
    @GameTest(template = EMPTY)
    public static void readyMadeRodsAreStriped(GameTestHelper helper) {
        List<String> ids = new ArrayList<>(Examples.rods().stream().map(Examples.Wild::id).toList());
        check(helper, ids.size() == 5, "there are five: " + ids);
        ids.add(CarType.HIGHBOY_FRAME.id());
        ids.add(CarType.LOWRIDER_FRAME.id());
        for (String id : ids) {
            Stripes stripes = Examples.stripes(id);
            CarType type = id.equals(CarType.HIGHBOY_FRAME.id()) ? CarType.HIGHBOY_FRAME : id.equals(CarType.LOWRIDER_FRAME.id()) ? CarType.LOWRIDER_FRAME : Examples.rod(id).type();
            check(helper, stripes.pulls() >= 10 && stripes.hasRoomFor(List.of(stripes.lines.getFirst())), id + " has " + stripes);
            float wide = type.width * 8.0F + 2.0F;
            float far = type.length * 8.0F + 6.0F;
            for (Line line : stripes.lines) {
                for (int i = 0; i < line.count(); i++) {
                    check(helper, Math.abs(line.at(i, 0)) < wide && line.at(i, 1) > 1.0F && line.at(i, 1) < 32.0F && Math.abs(line.at(i, 2)) < far,
                            id + " has a line at " + line.at(i, 0) + ", " + line.at(i, 1) + ", " + line.at(i, 2));
                }
            }
        }
        check(helper, Examples.stripes("lowrider_frame").equals(Examples.stack(CarType.LOWRIDER_FRAME).get(ModDataComponents.STRIPES.get())), "and so does its item");
        helper.succeed();
    }

    // ---- the hop stick ----

    private static BlockState stick(GameTestHelper helper, BlockPos foot) {
        BlockState state = ModBlocks.HOP_STICK.get().defaultBlockState();
        helper.setBlock(foot, state);
        ModBlocks.HOP_STICK.get().setPlacedBy(helper.getLevel(), helper.absolutePos(foot), state, null, ItemStack.EMPTY);
        return state;
    }

    /** It's four blocks tall, comes down all at once wherever it's hit, and leaves one of itself. */
    @GameTest(template = EMPTY)
    public static void aHopStickIsAllOnePiece(GameTestHelper helper) {
        BlockPos foot = new BlockPos(2, 2, 2);
        for (int hit = 0; hit < HopStickBlock.TALL; hit++) {
            stick(helper, foot);
            for (int i = 0; i < HopStickBlock.TALL; i++) {
                check(helper, helper.getBlockState(foot.above(i)).getValue(HopStickBlock.PART) == i, "part " + i);
            }
            helper.getLevel().destroyBlock(helper.absolutePos(foot.above(hit)), true);
            for (int i = 0; i < HopStickBlock.TALL; i++) {
                check(helper, helper.getBlockState(foot.above(i)).isAir(), "hit at " + hit + ", part " + i + " is gone");
            }
            List<ItemEntity> left = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(foot)).inflate(4.0, 6.0, 4.0), item -> item.getItem().is(ModItems.HOP_STICK.get()));
            check(helper, left.stream().mapToInt(item -> item.getItem().getCount()).sum() == 1, "hit at " + hit + ", it leaves " + left);
            left.forEach(ItemEntity::discard);
        }
        helper.succeed();
    }

    /** Beside a car on hydraulics it says how high its wheels got, keeps who did it, and tells a comparator. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void aHopStickMeasures(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable done = () -> leave(helper, player);
        CustomCar car = CustomCarGameTests.car(helper, CarType.LOWRIDER_FRAME);
        car.setBuild(Examples.of(CarType.LOWRIDER_FRAME));
        car.setOwner(player);
        car.setCharge(1.0F);
        BlockPos foot = new BlockPos(2, 1, 1); // (the car's at 4.5, 1.5)
        stick(helper, foot);
        player.startRiding(car, true);
        HopStickBlockEntity stick = (HopStickBlockEntity) helper.getBlockEntity(foot);
        float[] top = new float[1];
        helper.onEachTick(() -> top[0] = Math.max(top[0], car.stance().wheelUp(0, 1.0F)));
        helper.runAfterDelay(20, () -> run(helper, done, () -> {
            check(helper, stick.last() == 0.0F && stick.best().isEmpty(), "nothing's hopped yet");
            car.setStance(player, car.stance().pack(), Stance.FRONT | Math.round(car.stance().hardest() * 16.0F) << 8);
        }));
        helper.runAfterDelay(100, () -> run(helper, done, () -> {
            check(helper, top[0] > 20.0F && Math.abs(stick.last() - top[0]) < 1.5F, "its wheels got to " + top[0] + ", and it says " + stick.last());
            check(helper, stick.best().size() == 1 && stick.best().getFirst().who().equals(player.getUUID()) && stick.best().getFirst().height() == stick.last(), "whose it was: " + stick.best());
            check(helper, earned(player, "this_high") && earned(player, "sky_high") == stick.last() >= HopStickBlockEntity.SKY_HIGH, "well done");
            BlockPos at = helper.absolutePos(foot);
            for (int i = 0; i < HopStickBlock.TALL; i++) {
                int signal = helper.getLevel().getBlockState(at.above(i)).getAnalogOutputSignal(helper.getLevel(), at.above(i));
                check(helper, signal == Math.min(15, Math.round(stick.last() / 3.0F)), "a signal of " + signal + " at " + i);
            }
            HopStickBlockEntity again = new HopStickBlockEntity(at, stick.getBlockState());
            again.loadWithComponents(stick.saveWithoutMetadata(helper.getLevel().registryAccess()), helper.getLevel().registryAccess());
            check(helper, again.last() == stick.last() && again.best().equals(stick.best()), "kept in a save");
            player.stopRiding();
            player.setShiftKeyDown(true);
            helper.getLevel().getBlockState(at.above(2)).useWithoutItem(helper.getLevel(), player, new BlockHitResult(at.above(2).getCenter(), Direction.NORTH, at.above(2), false));
            check(helper, stick.best().isEmpty() && stick.last() == 0.0F, "wiped clean");
            car.discard();
            leave(helper, player);
            helper.succeed();
        }));
    }
}
