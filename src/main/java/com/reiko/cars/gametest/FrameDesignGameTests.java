package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.WeldingGameTests.aim;
import static com.reiko.cars.gametest.WeldingGameTests.all;
import static com.reiko.cars.gametest.WeldingGameTests.car;
import static com.reiko.cars.gametest.WeldingGameTests.job;
import static com.reiko.cars.gametest.WeldingGameTests.stand;
import static com.reiko.cars.gametest.WeldingGameTests.use;
import static com.reiko.cars.gametest.WeldingGameTests.weld;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.Drafting;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameDesign.Size;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.chassis.FrameTest;
import com.reiko.cars.chassis.FrameTest.Fault;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomCarItem;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.network.FrameWorkPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.welding.Seams;
import com.reiko.cars.welding.Welding;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Frames of somebody's own: drawing one, how strong it comes out, cutting and welding it, and cars built on it. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class FrameDesignGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    private static final List<FrameTemplate> LAID = Arrays.stream(FrameTemplate.values()).filter(each -> each != FrameTemplate.BLANK).toList();

    private FrameDesignGameTests() {
    }

    private static <T> T any(RandomSource random, List<T> values) {
        return values.get(random.nextInt(values.size()));
    }

    /** A body nobody's drawn any tubes for, made out of any three, and {@code sized} any way it can be or not at all. */
    private static FrameDesign shape(RandomSource random, boolean sized) {
        int[] sizes = new int[Size.values().length];
        for (int i = 0; sized && i < sizes.length; i++) {
            sizes[i] = random.nextInt(60) - 25;
        }
        return FrameDesign.of("", any(random, List.of(Metal.values())), random.nextInt(FrameDesign.COLORS), any(random, FrameDesign.NOSES), any(random, FrameDesign.CABINS),
                any(random, FrameDesign.TAILS), random.nextInt(5) == 0, sizes, List.of(), List.of());
    }

    private static FrameDesign plain(CarType type, FrameTemplate template) {
        return template.on(FrameDesign.of("", Metal.STEEL, FrameDesign.BARE, type, type, type, false, new int[Size.values().length], List.of(), List.of()));
    }

    private static FrameTest test(FrameDesign design) {
        return FrameKind.of(design).test();
    }

    private static Build welded(FrameDesign design) {
        return Build.EMPTY.withWork(Metalwork.of(design, true));
    }

    // ---- what's drawn ----

    /** Any frame comes back the same from what it's saved, sent and shared as, and no code can make one that isn't a frame. */
    @GameTest(template = EMPTY)
    public static void drawnFramesSaveAndShare(GameTestHelper helper) {
        RandomSource random = RandomSource.create(17);
        for (int i = 0; i < 120; i++) {
            FrameDesign design = any(random, LAID).on(shape(random, i % 2 == 0)).named(i % 3 == 0 ? "" : "Number " + i);
            String share = design.share();
            check(helper, design.equals(FrameDesign.of(design.code())) && design.equals(FrameDesign.shared("  " + share + "\n")), "comes back the same: " + design + " as " + share);
            check(helper, share.length() < 700, "a code of " + share.length() + " letters");
            int at = share.indexOf('-') + 1 + random.nextInt(share.length() - share.indexOf('-') - 1);
            String wrong = share.substring(0, at) + (share.charAt(at) == 'A' ? 'B' : 'A') + share.substring(at + 1);
            check(helper, share.charAt(at) == '-' || FrameDesign.shared(wrong) == null, "a letter of " + share + " wrong isn't one: " + wrong);
            Build build = Build.EMPTY.withWork(Metalwork.of(design, false).with(Seam.JOINTS, random.nextInt(design.joints.size()), Metalwork.GOOD));
            check(helper, Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(build), "saved on a car: " + design);
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            FrameWorkPayload.STREAM_CODEC.encode(buffer, new FrameWorkPayload(design, true));
            check(helper, FrameWorkPayload.STREAM_CODEC.decode(buffer).design().equals(design) && buffer.readableBytes() == 0, "sent: " + design);
        }
        // Whatever's in a code, what comes out of it can be looked at and tested, or nothing does.
        for (int i = 0; i < 400; i++) {
            byte[] junk = new byte[random.nextInt(80)];
            for (int j = 0; j < junk.length; j++) {
                junk[j] = (byte) (j < 2 && i % 2 == 0 ? j == 0 ? 1 : 0 : random.nextInt(256));
            }
            FrameDesign design = FrameDesign.read(junk);
            check(helper, design == null || Double.isFinite(test(design).mass) && design.joints.size() <= FrameDesign.JOINTS && design.tubes.size() <= FrameDesign.TUBES
                    && design.equals(FrameDesign.of(design.code())), "junk makes a frame that's a frame");
        }
        helper.succeed();
    }

    /** Whatever body it's for, any of the ways to start is a frame that can be cut and driven; and on an ordinary body it's strong enough. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyWayToStartHoldsUp(GameTestHelper helper) {
        RandomSource random = RandomSource.create(23);
        List<FrameDesign> shapes = new ArrayList<>();
        Stream.of(FrameDesign.NOSES, FrameDesign.CABINS, FrameDesign.TAILS).flatMap(List::stream).distinct().forEach(type -> shapes.add(plain(type, FrameTemplate.BLANK)));
        int ordinary = shapes.size();
        for (int i = 0; i < 60; i++) {
            shapes.add(shape(random, i % 2 == 0));
        }
        for (int i = 0; i < shapes.size(); i++) {
            for (FrameTemplate template : LAID) {
                FrameDesign design = template.on(shapes.get(i));
                FrameTest test = test(design);
                check(helper, test.isSound() && test.tubing > 4 && test.tubing < 100, template + " on " + design + ": " + test.faults.stream().map(fault -> fault.what() + " " + fault.where()).toList());
                check(helper, Drafting.template(design) == template, template + " knows itself: " + Drafting.template(design));
                if (i < ordinary && (template == FrameTemplate.SPACE || template == FrameTemplate.CAGED)) {
                    check(helper, test.faults.isEmpty(), template + " on an ordinary " + design.cabin.id() + ": strong " + test.strength + ", stiff " + test.stiffness);
                    check(helper, template != FrameTemplate.CAGED || test.guard > 0.6, "a cage is one: " + test.guard);
                }
            }
        }
        helper.succeed();
    }

    /** More tube and thicker's stiffer and heavier, chromoly's stronger and alloy's lighter; and what's wrong with one is found. */
    @GameTest(template = EMPTY)
    public static void strengthComesFromTheTubes(GameTestHelper helper) {
        FrameDesign ladder = plain(CarType.MIDSIZE_FRAME, FrameTemplate.LADDER);
        FrameDesign space = plain(CarType.MIDSIZE_FRAME, FrameTemplate.SPACE);
        FrameTest first = test(space);
        FrameTest thicker = test(space.with(space.joints, space.tubes.stream().map(tube -> new Tube(tube.a(), tube.b(), tube.across(), Gauge.HEAVY)).toList()));
        check(helper, thicker.stiffness > first.stiffness && thicker.strength > first.strength && thicker.mass > first.mass && thicker.tubing > first.tubing, "thicker's more of everything");
        FrameTest loose = test(space.with(space.joints, space.tubes.stream().filter(tube -> !tube.across() || tube.a() == tube.b()).toList()));
        check(helper, loose.stiffness < first.stiffness && loose.mass < first.mass, "crosses stiffen it: " + loose.stiffness + " to " + first.stiffness);
        FrameTest strong = test(space.of(Metal.CHROMOLY));
        FrameTest light = test(space.of(Metal.ALLOY));
        check(helper, strong.strength > first.strength * 1.3 && Math.abs(strong.stiffness / first.stiffness - 1.0) < 0.1, "chromoly bends as far and comes back: " + strong.strength);
        check(helper, light.mass < first.mass * 0.8 && light.stiffness < first.stiffness, "alloy's light: " + light.mass);
        check(helper, strong.value() > first.value() && test(ladder).guard < first.guard, "it's worth more, and a ladder keeps nothing off anybody");

        check(helper, faults(plain(CarType.MIDSIZE_FRAME, FrameTemplate.BLANK)).equals(List.of(Fault.What.EMPTY)), "there's nothing of it");
        // Two halves with nothing between them.
        FrameDesign halves = space.with(space.joints, space.tubes.stream().filter(tube -> !tube.across()).toList());
        check(helper, faults(halves).contains(Fault.What.LOOSE), "two halves: " + faults(halves));
        FrameDesign tail = ladder.with(ladder.joints, ladder.tubes.subList(0, 1));
        check(helper, faults(tail).contains(Fault.What.MOUNT), "nothing to bolt the axles to: " + faults(tail));
        // Through the driver, the engine and a wheel.
        FrameKind kind = FrameKind.of(space);
        float[] hips = kind.seats.getFirst();
        check(helper, faults(with(space, 0.0F, hips[1] + 8.0F, hips[2], Math.abs(hips[0]) + 5.0F, hips[1] + 8.0F, hips[2])).contains(Fault.What.SOMEBODY), "through somebody");
        FrameKind.Place engine = kind.places("engine").getFirst();
        check(helper, faults(with(space, 0.0F, engine.y() + 3.0F, engine.z() - 6.0F, 0.0F, engine.y() + 3.0F, engine.z() + 6.0F)).contains(Fault.What.ENGINE), "through the engine");
        check(helper, faults(with(space, kind.track, kind.radius, kind.frontAxle - 6.0F, kind.track, kind.radius, kind.frontAxle + 6.0F)).contains(Fault.What.WHEEL), "through a wheel");
        helper.succeed();
    }

    private static List<Fault.What> faults(FrameDesign design) {
        return test(design).faults.stream().map(Fault::what).distinct().toList();
    }

    /** {@code design} with one more tube, from here to there on the car. */
    private static FrameDesign with(FrameDesign design, float x, float y, float z, float x2, float y2, float z2) {
        float cowl = FrameKind.of(design).cowl;
        Drafting.Placed a = Drafting.place(design, new Joint(Math.round(Math.max(0.0F, x) * 2.0F), Math.round(y * 2.0F), Math.round((z - cowl) * 2.0F)));
        Drafting.Placed b = Drafting.place(a.design(), new Joint(Math.round(Math.max(0.0F, x2) * 2.0F), Math.round(y2 * 2.0F), Math.round((z2 - cowl) * 2.0F)));
        return Drafting.join(b.design(), a.joint(), b.joint(), false, Gauge.STANDARD);
    }

    /** Joints and tubes are put in, moved, joined up and rubbed out without ever leaving one that goes nowhere. */
    @GameTest(template = EMPTY)
    public static void drawingKeepsItTidy(GameTestHelper helper) {
        FrameDesign design = plain(CarType.PICKUP_FRAME, FrameTemplate.BLANK);
        Drafting.Placed a = Drafting.place(design, new Joint(10, 8, -20));
        Drafting.Placed b = Drafting.place(a.design(), new Joint(10, 8, 40));
        Drafting.Placed again = Drafting.place(b.design(), new Joint(10, 8, -20));
        check(helper, again.joint() == a.joint() && again.design().joints.size() == 2, "there's one there already");
        design = Drafting.join(b.design(), a.joint(), b.joint(), false, Gauge.BOX);
        check(helper, design.tubes.size() == 1 && Drafting.join(design, b.joint(), a.joint(), false, Gauge.BOX).tubes.size() == 1, "only ever one tube between two joints");
        Drafting.Placed middle = Drafting.split(design, 0, new Joint(10, 8, 10), false);
        design = middle.design();
        check(helper, design.tubes.size() == 2 && design.joints.size() == 3 && design.ends(middle.joint()) == 2, "in two: " + design);
        design = Drafting.join(design, middle.joint(), middle.joint(), true, Gauge.HEAVY);
        check(helper, design.tubes.size() == 3, "straight across from there");
        Drafting.Placed up = Drafting.move(design, middle.joint(), new Joint(12, 14, 10));
        check(helper, up.design().joints.contains(new Joint(12, 14, 10)) && up.design().tubes.size() == 3, "moved: " + up.design());
        // Onto the end of its own tube: that one's gone, and the rest go to there.
        Drafting.Placed onto = Drafting.move(up.design(), up.joint(), new Joint(10, 8, 40));
        check(helper, onto.design().joints.size() == 2 && onto.design().tubes.size() == 2, "put on top of another: " + onto.design());
        FrameDesign less = Drafting.rubOut(up.design(), up.joint());
        check(helper, less.tubes.isEmpty() && less.joints.isEmpty(), "nothing's left with nothing to hold it: " + less);

        // Only so many of each.
        FrameDesign full = plain(CarType.PICKUP_FRAME, FrameTemplate.BLANK);
        for (int i = 0; i < 90; i++) {
            full = Drafting.place(full, new Joint(4, 4 + i, i)).design();
        }
        check(helper, full.joints.size() == FrameDesign.JOINTS && Drafting.place(full, new Joint(9, 9, 200)).joint() < 0, "that's all there's room for");

        // Another body: its tubes come along, and still hold what they held.
        FrameDesign mine = Drafting.thicken(plain(CarType.MIDSIZE_FRAME, FrameTemplate.SPACE), 0, Gauge.BOX);
        check(helper, Drafting.template(mine) == null, "it's nobody else's now");
        for (CarType to : List.of(CarType.PICKUP_FRAME, CarType.SPORT_FRAME, CarType.COMPACT_FRAME)) {
            FrameDesign carried = Drafting.carry(mine, mine.lines(mine.nose, to, mine.tail));
            check(helper, carried.tubes.size() == mine.tubes.size() && test(carried).faults.stream().noneMatch(fault -> fault.what() == Fault.What.LOOSE || fault.what() == Fault.What.MOUNT),
                    "carried to a " + to.id() + ": " + faults(carried));
        }
        FrameDesign laid = plain(CarType.MIDSIZE_FRAME, FrameTemplate.CAGED);
        check(helper, Drafting.template(Drafting.carry(laid, laid.with(Size.CABIN, 12))) == FrameTemplate.CAGED, "one nobody's touched is laid out again to suit");
        helper.succeed();
    }

    // ---- the bodies on them ----

    /** Everything that fits an ordinary car has a shape on any car on a frame of somebody's own, and it runs. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyPartFitsFramesOfYourOwn(GameTestHelper helper) {
        RandomSource random = RandomSource.create(31);
        List<Build> builds = new ArrayList<>(Examples.own().stream().map(Examples.Wild::build).toList());
        for (int i = 0; i < 8; i++) {
            builds.add(Examples.over(any(random, LAID).on(shape(random, true)), 0x808080, "engine_i4 exhaust_stock"));
        }
        List<String> wrong = new ArrayList<>();
        for (Build build : builds) {
            FrameDesign design = build.work().form().design();
            FrameKind frame = FrameKind.of(design);
            Layout layout = Layout.of(frame, build);
            int fits = 0;
            for (CustomPart part : CustomParts.ALL) {
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (slot.isInside() || !frame.takes(slot, part) || part.stat("fifth") > 0.0F || Assembly.refusal(frame, Build.EMPTY.withWork(build.work()), slot, part) != null) {
                        continue;
                    }
                    fits++;
                    List<Layout.Piece> pieces = layout.pieces(slot, part);
                    if (pieces.isEmpty()) {
                        wrong.add(design + " " + slot.id() + " " + part.id());
                    }
                }
            }
            check(helper, fits > 200, "most things fit " + design + ": " + fits);
            BuildStats stats = new BuildStats(frame, build);
            check(helper, Double.isFinite(stats.score) && stats.canRun(), design + " runs: " + stats.problems);
            check(helper, frame.seats.size() >= 1 && frame.shell.across() > 1.0F && frame.shell.across() < 4.2F && frame.shell.tall() > 0.7F && frame.shell.tall() < 4.0F, design + " is " + frame.shell.across() + " by " + frame.shell.tall());
        }
        check(helper, wrong.isEmpty(), wrong.size() + " without a shape: " + wrong.subList(0, Math.min(8, wrong.size())));
        helper.succeed();
    }

    /** However long or short a nose or a tail is drawn, what's on it still ends as near the cabin, and the end of the car, as it does on the car it's from. */
    @GameTest(template = EMPTY)
    public static void bodiesHaveNoGapsInThem(GameTestHelper helper) {
        List<String> gaps = new ArrayList<>();
        for (boolean ahead : new boolean[] {true, false}) {
            for (CarType type : ahead ? FrameDesign.NOSES : FrameDesign.TAILS) {
                FrameKind was = FrameKind.of(type);
                for (int size : new int[] {-60, 0, 60}) {
                    CarType cabin = CarType.MIDSIZE_FRAME;
                    FrameDesign design = FrameDesign.of("", Metal.STEEL, FrameDesign.BARE, ahead ? type : cabin, cabin, ahead ? cabin : type, false, new int[Size.values().length], List.of(), List.of())
                            .with(ahead ? Size.DASH : Size.BACK, size).with(ahead ? Size.OVERHANG : Size.TAIL, size);
                    FrameKind now = FrameKind.of(design);
                    for (CustomPart part : CustomParts.ALL) {
                        if (part.kind() != (ahead ? PartKind.HOOD : PartKind.REAR) && (!ahead || part.kind() != PartKind.FRONT)) {
                            continue;
                        }
                        for (PartSlot slot : PartSlot.of(part.kind())) {
                            if (!was.takes(slot, part) || !now.takes(slot, part)) {
                                continue;
                            }
                            float[] before = ends(was, Build.EMPTY, slot, part);
                            float[] after = ends(now, welded(design), slot, part);
                            float to = ahead ? was.cowl - before[1] : before[0] - was.bulkhead;
                            float is = ahead ? now.cowl - after[1] : after[0] - now.bulkhead;
                            if (Math.abs(to) < 2.0F && Math.abs(is - to) > 0.7F) {
                                gaps.add(part.id() + " on " + type + " at " + size + " ends " + is + " from the cabin and not " + to);
                            }
                        }
                    }
                }
            }
        }
        check(helper, gaps.isEmpty(), gaps.size() + " gaps: " + gaps.subList(0, Math.min(8, gaps.size())));
        helper.succeed();
    }

    private static float[] ends(FrameKind frame, Build build, PartSlot slot, CustomPart part) {
        float[] out = {Float.MAX_VALUE, -Float.MAX_VALUE};
        for (Layout.Piece piece : Layout.of(frame, build).pieces(slot, part)) {
            for (int side = 0; side < 2; side++) {
                float z = piece.raw(0.0F, 0.0F, side == 0 ? piece.mesh.min[2] : piece.mesh.max[2])[2];
                out[0] = Math.min(out[0], z);
                out[1] = Math.max(out[1], z);
            }
        }
        return out;
    }

    /** A stiff frame corners better than a floppy one, bad welds spoil it, a cage keeps a crash off, and a wider one's wider in the world. */
    @GameTest(template = YARD)
    public static void ownFramesDriveTheirOwnWay(GameTestHelper helper) {
        FrameDesign caged = plain(CarType.MIDSIZE_FRAME, FrameTemplate.CAGED).of(Metal.CHROMOLY);
        FrameDesign ladder = plain(CarType.MIDSIZE_FRAME, FrameTemplate.LADDER);
        FrameDesign space = plain(CarType.MIDSIZE_FRAME, FrameTemplate.SPACE);
        BuildStats stiff = new BuildStats(FrameKind.of(caged), Examples.over(caged, 0, ""));
        BuildStats soft = new BuildStats(FrameKind.of(ladder), Examples.over(ladder, 0, ""));
        check(helper, stiff.stiffness > soft.stiffness, "stiff " + stiff.stiffness + ", soft " + soft.stiffness);
        FrameTest cage = test(caged);
        check(helper, cage.saves(1.0) > 0.15 && cage.saves(1.0) > test(ladder).saves(1.0), "the cage saves " + cage.saves(1.0));
        Build poor = Build.EMPTY.withWork(Metalwork.of(space, false));
        for (int i = 0; i < space.joints.size(); i++) {
            poor = poor.withWork(poor.work().with(Seam.JOINTS, i, Metalwork.POOR));
        }
        check(helper, new BuildStats(FrameKind.of(space), poor).stiffness < new BuildStats(FrameKind.of(space), welded(space)).stiffness, "bad welds let it bend");

        CustomCar narrow = car(helper, ladder.type(), welded(ladder), 4.5, 6.0);
        FrameDesign broad = Drafting.carry(ladder, ladder.with(Size.WIDTH, 8).with(Size.RIDE, 10));
        CustomCar wide = car(helper, broad.type(), welded(broad), 4.5, 14.0);
        check(helper, wide.across() > narrow.across() + 0.3F && wide.getBbHeight() > narrow.getBbHeight() + 0.2F, wide.across() + " by " + wide.getBbHeight() + ", not " + narrow.across() + " by " + narrow.getBbHeight());
        check(helper, wide.getBoundingBox().getYsize() == wide.getBbHeight() && wide.kindName().getString().length() > 0, "it knows its size");
        check(helper, Worth.frameValue(caged, caged.type()) > Worth.frameValue(ladder, ladder.type()), "and it's worth what's in it");
        helper.succeed();
    }

    // ---- making one ----

    /** The Frame Table: tubes go in and a frame comes out, tacked; and a frame or a blueprint can be put back on it. */
    @GameTest(template = YARD)
    public static void framesAreCutAtTheTable(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        run(helper, () -> leave(helper, player, other), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos at = new BlockPos(3, 1, 3);
            helper.setBlock(at, ModBlocks.FRAME_TABLE.get());
            FrameTableBlockEntity table = (FrameTableBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
            Vec3 by = Vec3.atBottomCenterOf(helper.absolutePos(at)).add(1.2, 0.0, 0.0);
            player.moveTo(by);
            other.moveTo(by);
            check(helper, test(table.design()).isSound(), "there's something on a new one");
            FrameTableMenu menu = FrameTableMenu.create(1, player, table);
            player.containerMenu = menu;
            check(helper, table.busy(other) != null && table.busy(player) == null, "one at a time");

            FrameDesign design = plain(CarType.SPORT_FRAME, FrameTemplate.SPACE).of(Metal.CHROMOLY).named("Whippet");
            int needed = test(design).tubing;
            menu.act(player, new FrameWorkPayload(design, true));
            check(helper, table.design().equals(design) && player.getInventory().isEmpty(), "drawn, but there's nothing to cut");
            player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(Metal.STEEL), 64));
            player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(Metal.CHROMOLY), 64));
            player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(Metal.CHROMOLY), 64));
            check(helper, menu.carried(Metal.CHROMOLY) == 128, "what they've brought");
            FrameDesign broken = design.with(design.joints, design.tubes.subList(0, 3));
            menu.act(player, new FrameWorkPayload(broken, true));
            check(helper, menu.carried(Metal.CHROMOLY) == 128 && !earned(player, "back_of_a_napkin"), "one that wouldn't hold isn't cut");
            menu.act(player, new FrameWorkPayload(design, true));
            check(helper, menu.carried(Metal.CHROMOLY) == 128 - needed && menu.carried(Metal.STEEL) == 64, "it took " + (128 - menu.carried(Metal.CHROMOLY)) + " of " + needed);
            ItemStack frame = player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof CustomCarItem).findFirst().orElse(ItemStack.EMPTY);
            check(helper, !frame.isEmpty() && design.equals(CustomCarItem.build(frame).work().form().design()) && CustomCarItem.build(frame).work().tacked() == design.joints.size()
                    && earned(player, "back_of_a_napkin"), "a frame, only tacked: " + frame);
            check(helper, frame.getHoverName().getString().contains("Whippet"), "called what they called it: " + frame.getHoverName().getString());

            // Back on the table: as good as new tubes. Welded, some of it's lost.
            menu.act(player, new FrameWorkPayload(FrameTableBlockEntity.fresh(), false));
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, frame.copy());
            int before = menu.carried(Metal.CHROMOLY);
            table.takeUp(player, player.getMainHandItem(), FrameTableBlockEntity.of(player.getMainHandItem()));
            check(helper, player.getMainHandItem().isEmpty() && table.design().equals(design) && menu.carried(Metal.CHROMOLY) == before + needed, "it comes apart again: " + (menu.carried(Metal.CHROMOLY) - before) + " of " + needed);
            check(helper, FrameTableBlockEntity.of(FrameTableBlockEntity.frame(design, true)).equals(design) && FrameTableBlockEntity.of(new ItemStack(ModItems.WELDER.get())) == null, "only frames");
            Build finished = Examples.over(design, 0x336699, "");
            Blueprint blueprint = new Blueprint("Whippet", "", design.type(), finished, 0x336699, Livery.PLAIN);
            Blueprint read = Blueprint.read(blueprint.code()).blueprint();
            check(helper, read != null && design.equals(read.build().work().form().design()), "a blueprint's code has the frame in it");

            // What a blueprint of it takes: the frame itself, or tubes for one, and no other.
            Build stock = Build.EMPTY;
            CustomCar wrong = car(helper, design.type(), stock, 4.5, 14.0);
            wrong.setOwner(player);
            check(helper, !ShoppingList.isFor(read, wrong) && ShoppingList.of(read, wrong, List.of()).fitted() == 0, "an ordinary frame won't do");
            ShoppingList list = ShoppingList.of(read, null, List.of());
            check(helper, list.materials(List.of()).stream().anyMatch(each -> each.test(new ItemStack(FrameTableBlockEntity.tube(Metal.CHROMOLY), 64)) && each.count() == needed), "tubes for the frame");
            check(helper, ShoppingList.of(read, null, List.of(FrameTableBlockEntity.frame(design.named("Else"), true))).lines().stream().anyMatch(line -> line.part() == null && line.carried() == 1), "carrying one like it");
            leave(helper, player, other);
            helper.succeed();
        });
    }

    /** Joint by joint with the Welder; nothing goes on it before that's done, and then a car does. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void framesAreWeldedJointByJoint(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (FrameTemplate template : List.of(FrameTemplate.LADDER, FrameTemplate.CAGED)) {
                FrameDesign design = plain(CarType.PICKUP_FRAME, template);
                CustomCar car = car(helper, design.type(), Build.EMPTY.withWork(Metalwork.of(design, false)), 4.5, 12.0);
                car.setOwner(player);
                check(helper, Assembly.refusal(car.frame(), car.build(), PartSlot.FRONT_END, CustomParts.get("front_round")) != null, "no nose on a frame that's only tacked");
                check(helper, car.stats().problems.stream().anyMatch(problem -> problem.reason() == BuildStats.Reason.JOINTS_TACKED), "it says so");
                ItemStack welder = ModItems.WELDER.get().getDefaultInstance();
                player.getInventory().clearContent();
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, welder);
                player.getInventory().add(new ItemStack(ModItems.WELDING_ROD.get(), 64));
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()));
                List<Integer> joints = Seams.indexes(car.frame(), car.build(), Seam.JOINTS);
                check(helper, joints.size() == design.joints.size(), "every joint's there to weld: " + joints);
                for (int joint : joints) {
                    look(player, car, joint);
                    check(helper, weld(player, welder, () -> car.build().work().cell(Seam.JOINTS, joint) >= Metalwork.POOR), "welded " + joint + " of " + template + ": " + car.build().work() + job(player));
                }
                int used = 64 - player.getInventory().countItem(ModItems.WELDING_ROD.get());
                check(helper, car.build().work().tacked() == 0 && used >= joints.size() / 2 && used < joints.size() * 2, "all of them, with " + used + " rods for " + joints.size());
                check(helper, earned(player, "good_bones"), "that counts");
                check(helper, Assembly.refusal(car.frame(), car.build(), PartSlot.FRONT_END, CustomParts.get("front_round")) == null, "and a nose goes on");
                car.setBuild(Examples.over(design, 0, "").withWork(car.build().work()));
                check(helper, car.stats().canRun(), "and it runs: " + car.stats().problems);
                car.discard();
            }
            leave(helper, player);
            helper.succeed();
        });
    }

    /** Has {@code player} look at a joint from wherever they can see it, going round the car. */
    private static void look(ServerPlayer player, CustomCar car, int joint) {
        for (Seams.Cell cell : Seams.of(car.layout(), Seam.JOINTS)) {
            if (cell.index() != joint) {
                continue;
            }
            for (Seams.Bit bit : cell.bits()) {
                Vec3 at = com.reiko.cars.custom.PartPicker.Spot.of(car).toWorld(bit.at(0.5F));
                for (int turn = 0; turn < 16; turn++) {
                    for (double up : new double[] {0.5, 1.4, -0.2}) {
                        stand(player, at.add(Math.cos(turn * Math.PI / 8.0) * 1.3, up, Math.sin(turn * Math.PI / 8.0) * 1.3), at);
                        com.reiko.cars.welding.Torch.Job job = com.reiko.cars.welding.Torch.job(player, ModItems.WELDER.get().getDefaultInstance());
                        if (job != null && job.aim() != null && job.aim().cell().seam() == Seam.JOINTS && job.aim().cell().index() == joint) {
                            return;
                        }
                    }
                }
            }
        }
        throw new IllegalStateException("joint " + joint + " can't be seen from anywhere");
    }

    /** A car on a frame of somebody's own is cut in half, put back, and given another's back half, like any other. */
    @GameTest(template = YARD)
    public static void ownFramesComeApartToo(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (FrameTemplate template : LAID) {
                FrameDesign design = plain(CarType.MIDSIZE_FRAME, template).with(Size.CABIN, 6).named("Mine");
                design = template.on(design);
                Build build = all(design.type(), Examples.over(design, 0, ""), Seam.MIDDLE, Metalwork.CUT);
                CustomCar car = car(helper, design.type(), build, 4.5, 12.0);
                car.setOwner(player);
                aim(player, car, Seam.MIDDLE, 0, 2.4);
                check(helper, use(player, ModItems.ANGLE_GRINDER.get().getDefaultInstance()), template + " comes apart: " + job(player));
                CustomCar rear = Welding.otherHalf(car);
                check(helper, rear != null && car.frame().form.half() == Half.FRONT && design.equals(rear.frame().form.design()) && design.equals(car.frame().form.design()), "both halves are of it");
                player.getInventory().clearContent();
                Vec3 at = car.position().add(0.0, 0.5, 0.0).add(car.forward().scale(-0.4));
                stand(player, at.add(3.0, 0.4, 0.0), at);
                check(helper, use(player, ModItems.WELDER.get().getDefaultInstance()), template + " goes together: " + job(player));
                check(helper, rear.isRemoved() && car.build().equals(build), template + " is what it was: " + car.build().work());
                car.discard();
            }
            // Half of theirs, and half of an ordinary pickup.
            FrameDesign mine = plain(CarType.MIDSIZE_FRAME, FrameTemplate.SPACE).named("Mine");
            Build whole = Examples.over(mine, 0, "");
            CustomCar front = car(helper, mine.type(), all(mine.type(), whole, Seam.MIDDLE, Metalwork.CUT), 4.5, 14.0);
            aim(player, front, Seam.MIDDLE, 0, 2.4);
            check(helper, use(player, ModItems.ANGLE_GRINDER.get().getDefaultInstance()), "apart: " + job(player));
            Welding.otherHalf(front).discard();
            CustomCar back = car(helper, CarType.PICKUP_FRAME, Welding.half(CarType.PICKUP_FRAME, Examples.of(CarType.PICKUP_FRAME), Half.REAR), 4.5, 11.0);
            Vec3 at = front.position().add(0.0, 0.5, 0.0);
            stand(player, at.add(2.6, 0.4, 0.0), at);
            check(helper, use(player, ModItems.WELDER.get().getDefaultInstance()) && back.isRemoved(), "joined: " + job(player));
            check(helper, front.frame().rearType == CarType.PICKUP_FRAME && mine.equals(front.frame().form.design()) && front.frame().form.rearDesign() == null, "their front, a pickup's back: " + front.frame().form);
            check(helper, front.getDisplayName().getString().contains("Mine") && Double.isFinite(front.stats().score), "it says whose: " + front.getDisplayName().getString());
            leave(helper, player);
            helper.succeed();
        });
    }

    /** The finished ones are sound, run, and no two are alike. */
    @GameTest(template = EMPTY)
    public static void theOwnExamplesAreSound(GameTestHelper helper) {
        List<Examples.Wild> own = Examples.own();
        check(helper, own.size() == 6 && own.stream().map(each -> each.build().work().form().design()).distinct().count() == 6, "six of them");
        for (Examples.Wild each : own) {
            FrameDesign design = each.build().work().form().design();
            FrameTest test = test(design);
            check(helper, test.faults.isEmpty(), each.id() + ": " + faults(design) + " strong " + test.strength + " stiff " + test.stiffness);
            BuildStats stats = new BuildStats(FrameKind.of(design), each.build());
            check(helper, stats.canRun() && stats.score > 0.0, each.id() + " runs: " + stats.problems);
            Fitted engine = each.build().get(PartSlot.ENGINE);
            check(helper, engine != null && !test.blocks(FrameKind.engine(engine.part())), each.id() + "'s engine goes in");
        }
        helper.succeed();
    }
}
