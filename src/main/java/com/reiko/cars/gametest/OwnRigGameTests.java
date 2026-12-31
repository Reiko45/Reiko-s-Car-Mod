package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;
import static com.reiko.cars.gametest.CustomTrailerGameTests.bringUp;
import static com.reiko.cars.gametest.WeldingGameTests.car;
import static com.reiko.cars.gametest.WeldingGameTests.job;
import static com.reiko.cars.gametest.WeldingGameTests.weld;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CagePreset;
import com.reiko.cars.cage.CageRoom;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.Drafting;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Line;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameDesign.Size;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.chassis.FrameTest;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomCarItem;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.network.FrameWorkPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.welding.Seams;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Big rigs and buses of somebody's own: drawing one, bending its body, making it, and what it does on the road. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class OwnRigGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    private static final List<FrameTemplate> LAID = List.of(FrameTemplate.LADDER, FrameTemplate.PERIMETER, FrameTemplate.BACKBONE, FrameTemplate.SPACE, FrameTemplate.CAGED);

    private OwnRigGameTests() {
    }

    private static FrameDesign plain(CarType nose, CarType cabin, CarType tail) {
        return FrameDesign.of("", Metal.STEEL, FrameDesign.BARE, nose, cabin, tail, false, new int[0], List.of(), List.of());
    }

    private static FrameDesign plain(CarType type) {
        return plain(type, type, type);
    }

    private static <T> T any(RandomSource random, List<T> values) {
        return values.get(random.nextInt(values.size()));
    }

    /** A body nobody's drawn any tubes for, made out of any three, and with its sizes and lines any way they can be. */
    private static FrameDesign shape(RandomSource random) {
        FrameDesign out = plain(any(random, FrameDesign.HEAVY_NOSES), any(random, FrameDesign.HEAVY_CABINS), any(random, FrameDesign.HEAVY_TAILS)).of(any(random, List.of(Metal.values())));
        for (FrameDesign.Measure measure : out.measures()) {
            int[] range = out.range(measure);
            if (random.nextInt(3) > 0) {
                out = out.with(measure, range[0] + random.nextInt(range[1] - range[0] + 1));
            }
        }
        return out;
    }

    private static FrameTest test(FrameDesign design) {
        return FrameKind.of(design).test();
    }

    private static FrameDesign design(Examples.Wild of) {
        return of.build().work().form().design();
    }

    private static Build welded(FrameDesign design) {
        return Build.EMPTY.withWork(Metalwork.of(design, true));
    }

    // ---- what's drawn ----

    /** Any big rig or bus comes back the same from what it's saved, sent and shared as; and no code can make one that isn't one. */
    @GameTest(template = EMPTY)
    public static void drawnRigsSaveAndShare(GameTestHelper helper) {
        RandomSource random = RandomSource.create(37);
        for (int i = 0; i < 40; i++) {
            FrameDesign design = any(random, LAID).on(shape(random)).named(i % 3 == 0 ? "" : "Number " + i);
            String share = design.share();
            check(helper, design.isHeavy() && design.equals(FrameDesign.of(design.code())) && design.equals(FrameDesign.shared(" " + share + "\n")), "comes back the same: " + design + " as " + share);
            check(helper, share.length() < 900, "a code of " + share.length() + " letters");
            int at = share.indexOf('-') + 1 + random.nextInt(share.length() - share.indexOf('-') - 1);
            String wrong = share.substring(0, at) + (share.charAt(at) == 'A' ? 'B' : 'A') + share.substring(at + 1);
            check(helper, share.charAt(at) == '-' || FrameDesign.shared(wrong) == null, "a letter of " + share + " wrong isn't one: " + wrong);
            Build build = Build.EMPTY.withWork(Metalwork.of(design, false).with(Seam.JOINTS, random.nextInt(design.joints.size()), Metalwork.GOOD));
            check(helper, Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(build), "saved on one: " + design);
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            FrameWorkPayload.STREAM_CODEC.encode(buffer, new FrameWorkPayload(design, true));
            check(helper, FrameWorkPayload.STREAM_CODEC.decode(buffer).design().equals(design) && buffer.readableBytes() == 0, "sent: " + design);
        }
        // A rig's nose doesn't go on a car, nor the other way about: what comes out is one thing or the other.
        for (CarType nose : List.of(CarType.PICKUP_FRAME, CarType.COACH_FRAME, CarType.CAFE_FRAME)) {
            for (CarType cabin : List.of(CarType.MIDSIZE_FRAME, CarType.DAY_CAB_FRAME, CarType.SCHOOL_BUS_FRAME)) {
                FrameDesign mixed = plain(nose, cabin, CarType.VAN_FRAME);
                check(helper, mixed.noses().contains(mixed.nose) && mixed.cabins().contains(mixed.cabin) && mixed.tails().contains(mixed.tail), nose + " and " + cabin + " come out as " + mixed);
            }
        }
        helper.succeed();
    }

    /** Whatever body it's for, any way to lay out the tubes makes a frame that can be cut and driven; on an ordinary one the best of them are strong. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyWayToStartARigHoldsUp(GameTestHelper helper) {
        RandomSource random = RandomSource.create(23);
        List<FrameDesign> shapes = new ArrayList<>(FrameDesign.HEAVY_CABINS.stream().map(OwnRigGameTests::plain).toList());
        int ordinary = shapes.size();
        for (int i = 0; i < 24; i++) {
            shapes.add(shape(random));
        }
        for (int i = 0; i < shapes.size(); i++) {
            for (FrameTemplate template : LAID) {
                FrameDesign design = template.on(shapes.get(i));
                FrameTest test = test(design);
                check(helper, test.isSound() && test.tubing > 8 && test.tubing < 160, template + " on " + design + " takes " + test.tubing + ": " + test.faults.stream().map(fault -> fault.what() + " " + fault.where()).toList());
                check(helper, Drafting.template(design) == template || Drafting.template(design).on(shapes.get(i)).equals(design), template + " knows itself: " + Drafting.template(design));
                check(helper, template.on(shapes.get(i)).equals(design), "the same every time");
                if (i < ordinary) {
                    check(helper, CustomParts.of(PartKind.ENGINE).stream().noneMatch(engine -> test.kind.takes(PartSlot.ENGINE, engine) && test.blocks(FrameKind.engine(engine))), "every engine goes in " + template + " on an ordinary " + design.cabin.id());
                }
                if (i < ordinary && template != FrameTemplate.BACKBONE) {
                    check(helper, test.faults.isEmpty(), template + " on an ordinary " + design.cabin.id() + ": strong " + test.strength + ", stiff " + test.stiffness);
                }
            }
        }
        helper.succeed();
    }

    /** Dots bend the lines of a body: what's on it goes along, it stays in one piece, and how the wind gets round it changes. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void dotsBendTheBody(GameTestHelper helper) {
        for (CarType type : FrameDesign.HEAVY_CABINS) {
            FrameDesign plain = plain(type);
            FrameKind was = FrameKind.of(plain);
            for (Line line : Line.values()) {
                int[] range = plain.range(line);
                for (int end : range) {
                    FrameDesign bent = plain.with(line, end);
                    FrameKind now = FrameKind.of(bent);
                    check(helper, bent.size(line) == end, line.id() + " of " + type + " goes to " + end);
                    if (end == 0 || line == Line.SHARP || !now.shell.lines.bends(line)) {
                        continue;
                    }
                    check(helper, moved(was, now), line.id() + " at " + end + " does nothing to " + type);
                    check(helper, now.shell.across() > 1.5F && now.shell.tall() < 5.0F, type + " with " + line.id() + " at " + end + " is " + now.shell.across() + " by " + now.shell.tall());
                }
            }
        }
        FrameDesign coach = plain(CarType.COACH_FRAME);
        FrameDesign brick = coach.with(Line.SIDE_TIP, 40).with(Line.LEAN_FRONT, -40);
        FrameDesign drop = coach.with(Line.SIDE_TIP, -40).with(Line.LEAN_FRONT, 40).with(Line.ROOF_TAIL, -40).with(Line.SIDE_TAIL, -40);
        check(helper, slips(drop) > 0.6 && slips(brick) < 0.0 && Math.abs(slips(coach)) < 0.05, "the wind slips round " + slips(drop) + ", " + slips(coach) + " and " + slips(brick));
        BuildStats fast = new BuildStats(FrameKind.of(FrameTemplate.CAGED.on(drop)), Examples.over(FrameTemplate.CAGED.on(drop), 0, ""));
        BuildStats slow = new BuildStats(FrameKind.of(FrameTemplate.CAGED.on(brick)), Examples.over(FrameTemplate.CAGED.on(brick), 0, ""));
        check(helper, fast.powerSpeed > slow.powerSpeed, "and it's faster for it: " + fast.powerSpeed + " and " + slow.powerSpeed);
        // A roof that climbs to the trailer's is worth something on a rig that has a sleeper to climb over.
        FrameDesign night = design(Examples.rig("night_owl"));
        check(helper, slips(night) > slips(night.with(Line.ROOF_CABIN, 0).with(Line.ROOF_BEHIND, 0).with(Line.ROOF_TAIL, 0)), "a roof that climbs helps");
        helper.succeed();
    }

    private static double slips(FrameDesign design) {
        return FrameKind.of(design).shell.lines.slips();
    }

    private static boolean moved(FrameKind was, FrameKind now) {
        for (PartKind kind : List.of(PartKind.HOOD, PartKind.FRONT, PartKind.ROOF, PartKind.DOOR, PartKind.WINDSHIELD, PartKind.REAR, PartKind.FENDERS, PartKind.SLEEPER)) {
            for (CustomPart part : CustomParts.of(kind)) {
                for (PartSlot slot : PartSlot.of(kind)) {
                    if (!was.takes(slot, part) || !now.takes(slot, part)) {
                        continue;
                    }
                    List<Layout.Piece> before = Layout.of(was, welded(was.form.design())).pieces(slot, part);
                    List<Layout.Piece> after = Layout.of(now, welded(now.form.design())).pieces(slot, part);
                    if (before.size() != after.size()) {
                        return true;
                    }
                    for (int i = 0; i < before.size(); i++) {
                        if (!java.util.Arrays.equals(before.get(i).mesh.corners, after.get(i).mesh.corners)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /** A bus has as many rows of seats as it's drawn with, each with room for two and a window beside it. */
    @GameTest(template = EMPTY)
    public static void rowsMakeABusLonger(GameTestHelper helper) {
        for (CarType type : List.of(CarType.SCHOOL_BUS_FRAME, CarType.COACH_FRAME)) {
            FrameDesign plain = plain(type);
            int[] range = plain.range(Size.CABIN);
            check(helper, range[0] <= -3 && range[1] >= 2, "rows to take out and to put in: " + range[0] + " to " + range[1]);
            FrameKind was = FrameKind.of(plain);
            for (int rows = range[0]; rows <= range[1]; rows++) {
                FrameKind now = FrameKind.of(plain.with(Size.CABIN, rows));
                check(helper, now.seats.size() == was.seats.size() + rows * 2, type + " with " + rows + " more rows seats " + now.seats.size() + ", not " + was.seats.size());
                check(helper, rows == 0 || rows > 0 == now.length() > was.length(), "and it's as long as that takes: " + now.length());
                check(helper, now.posts().length == was.posts().length + rows, "with a window for each: " + now.posts().length);
                double last = -99.0;
                for (int seat = 0; seat < now.seats.size(); seat += 2) {
                    double back = now.seats.get(seat)[2];
                    check(helper, back > last, "one behind the other");
                    last = back;
                }
            }
        }
        helper.succeed();
    }

    /** However it's drawn, what's on a nose or a tail ends by the cabin, as it does on the one it's from, with no gap there. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void rigsHaveNoGapsInThem(GameTestHelper helper) {
        List<String> gaps = new ArrayList<>();
        for (boolean ahead : new boolean[] {true, false}) {
            for (CarType type : ahead ? FrameDesign.HEAVY_NOSES : FrameDesign.HEAVY_TAILS) {
                FrameKind was = FrameKind.of(type);
                FrameDesign plain = ahead ? plain(type, type, type) : plain(type);
                for (int size : new int[] {-60, 0, 60}) {
                    FrameDesign design = plain.with(ahead ? Size.DASH : Size.BACK, size).with(ahead ? Size.OVERHANG : Size.TAIL, size).with(ahead ? Line.HOOD_TIP : Line.ROOF_TAIL, size / 4).with(Line.SIDE_TIP, -size / 6);
                    FrameKind now = FrameKind.of(design);
                    for (PartKind kind : ahead ? List.of(PartKind.HOOD, PartKind.FRONT) : List.of(PartKind.REAR)) {
                        for (CustomPart part : CustomParts.of(kind)) {
                            for (PartSlot slot : PartSlot.of(kind)) {
                                if (!was.takes(slot, part) || !now.takes(slot, part)) {
                                    continue;
                                }
                                float[] before = ends(was, Build.EMPTY, slot, part);
                                float[] after = ends(now, welded(design), slot, part);
                                float to = ahead ? was.cowl - before[1] : before[0] - was.bulkhead;
                                float is = ahead ? now.cowl - after[1] : after[0] - now.bulkhead;
                                if (Math.abs(to) < 2.0F && Math.abs(is - to) > 0.8F) {
                                    gaps.add(part.id() + " on " + type + " at " + size + " ends " + is + " from the cabin and not " + to);
                                }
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

    /** Everything that fits a big rig or a bus has a shape on any of somebody's own, and it runs. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyPartFitsRigsOfYourOwn(GameTestHelper helper) {
        RandomSource random = RandomSource.create(41);
        List<Build> builds = new ArrayList<>(Examples.rigs().stream().map(Examples.Wild::build).toList());
        for (int i = 0; i < 6; i++) {
            builds.add(Examples.over(any(random, LAID).on(shape(random)), 0x808080, ""));
        }
        List<String> wrong = new ArrayList<>();
        for (Build build : builds) {
            FrameDesign design = build.work().form().design();
            FrameKind frame = FrameKind.of(design);
            Layout layout = Layout.of(frame, build);
            int fits = 0;
            for (CustomPart part : CustomParts.ALL) {
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (slot.isInside() || !frame.takes(slot, part) || Assembly.refusal(frame, Build.EMPTY.withWork(build.work()), slot, part) != null) {
                        continue;
                    }
                    fits++;
                    if (layout.pieces(slot, part).isEmpty()) {
                        wrong.add(design + " " + slot.id() + " " + part.id());
                    }
                }
            }
            check(helper, fits > 150, "most things fit " + design + ": " + fits);
            BuildStats stats = new BuildStats(frame, build);
            check(helper, Double.isFinite(stats.score) && stats.canRun(), design + " runs: " + stats.problems);
            check(helper, frame.seats.size() >= 2 && frame.shell.across() > 1.5F && frame.shell.across() < 4.2F && frame.shell.tall() > 1.5F && frame.shell.tall() < 5.5F, design + " is " + frame.shell.across() + " by " + frame.shell.tall());
        }
        check(helper, wrong.isEmpty(), wrong.size() + " without a shape: " + wrong.subList(0, Math.min(8, wrong.size())));
        helper.succeed();
    }

    /** A roll cage somebody's made goes in any cab there is to draw, and bends along with its roof and its sides: never through them, nor short of them. */
    @GameTest(template = EMPTY)
    public static void cagesFollowTheRoof(GameTestHelper helper) {
        RandomSource random = RandomSource.create(77);
        List<Build> builds = new ArrayList<>(Examples.rigs().stream().map(Examples.Wild::build).toList());
        for (int i = 0; i < 12; i++) {
            builds.add(Examples.over(any(random, LAID).on(shape(random)), 0x808080, ""));
        }
        for (Build with : builds) {
            Build build = with.without(PartSlot.ROLL_CAGE);
            FrameDesign design = build.work().form().design();
            FrameKind frame = FrameKind.of(design);
            for (CagePreset preset : List.of(CagePreset.FULL, CagePreset.RALLY)) {
                Fitted cage = Fitted.tight(CustomParts.get(CageDesign.PART).with(preset.design(CageRoom.of(frame))));
                check(helper, Assembly.refusal(frame, build, PartSlot.ROLL_CAGE, cage) == null, preset + " goes in " + design);
                BuildStats stats = new BuildStats(frame, build.with(PartSlot.ROLL_CAGE, cage));
                check(helper, stats.cage != null && stats.cage.measured() && stats.crashShare <= new BuildStats(frame, build).crashShare, preset + " was made for " + design);
                float over = -99.0F;
                float out = -99.0F;
                for (Layout.Piece piece : Layout.of(frame, build.with(PartSlot.ROLL_CAGE, cage)).pieces(PartSlot.ROLL_CAGE, cage.part())) {
                    for (int c = 0; c < piece.mesh.corners.length; c += 3) {
                        float[] at = piece.raw(piece.mesh.corners[c], piece.mesh.corners[c + 1], piece.mesh.corners[c + 2]);
                        over = Math.max(over, at[1] - frame.roofAt(at[2]));
                        out = Math.max(out, Math.abs(at[0]) - frame.widthAt(at[2]));
                    }
                }
                check(helper, over < -0.5F && over > -4.0F && out < -0.5F, preset + " in " + design + ": " + over + " over its roof, " + out + " out of its sides");
            }
        }
        helper.succeed();
    }

    // ---- making one ----

    /** From the Frame Table to the road: cut, welded joint by joint, built up by hand's rules; and a blueprint knows what it takes. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void rigsAreCutAndWelded(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos at = new BlockPos(3, 1, 3);
            helper.setBlock(at, ModBlocks.FRAME_TABLE.get());
            FrameTableBlockEntity table = (FrameTableBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
            player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(at)).add(1.2, 0.0, 0.0));
            FrameTableMenu menu = FrameTableMenu.create(1, player, table);
            player.containerMenu = menu;
            FrameDesign design = FrameTemplate.LADDER.on(plain(CarType.LONG_NOSE_FRAME, CarType.DAY_CAB_FRAME, CarType.DAY_CAB_FRAME).with(Size.DASH, 12).with(Line.HOOD_TIP, -5)).named("Goose");
            int needed = test(design).tubing;
            for (int left = needed + 10; left > 0; left -= 64) {
                player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(Metal.STEEL), Math.min(64, left)));
            }
            menu.act(player, new FrameWorkPayload(design, true));
            check(helper, menu.carried(Metal.STEEL) == 10 && needed > test(FrameTemplate.LADDER.on(FrameDesign.blank(CarType.PICKUP_FRAME))).tubing, "it took " + needed + ", more than a pickup");
            ItemStack frame = player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof CustomCarItem).findFirst().orElse(ItemStack.EMPTY);
            check(helper, !frame.isEmpty() && design.equals(CustomCarItem.build(frame).work().form().design()) && earned(player, "back_of_a_napkin") && earned(player, "thinking_big"), "a frame, only tacked: " + frame);
            check(helper, Worth.frameValue(design, design.type()) > Worth.frameValue(FrameTemplate.LADDER.on(FrameDesign.blank(CarType.PICKUP_FRAME)), CarType.PICKUP_FRAME), "worth what's in it");

            CustomCar rig = car(helper, design.type(), CustomCarItem.build(frame), 4.5, 16.0);
            rig.setOwner(player);
            check(helper, Assembly.refusal(rig.frame(), rig.build(), PartSlot.FRONT_END, CustomParts.get("front_rig")) != null, "nothing goes on it yet");
            ItemStack welder = ModItems.WELDER.get().getDefaultInstance();
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, welder);
            player.getInventory().add(new ItemStack(ModItems.WELDING_ROD.get(), 64));
            player.getInventory().add(new ItemStack(ModItems.WELDING_ROD.get(), 64));
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()));
            List<Integer> joints = Seams.indexes(rig.frame(), rig.build(), Seam.JOINTS);
            check(helper, joints.size() == design.joints.size(), "every joint's there to weld: " + joints);
            for (int joint : joints) {
                FrameDesignGameTests.look(player, rig, joint);
                check(helper, weld(player, welder, () -> rig.build().work().cell(Seam.JOINTS, joint) >= Metalwork.POOR), "welded " + joint + ": " + rig.build().work() + job(player));
            }
            check(helper, rig.build().work().tacked() == 0 && earned(player, "good_bones") && earned(player, "bigger_bones"), "all of them");
            Build whole = Examples.over(design, 0x7A1230, "").withWork(rig.build().work());
            rig.setBuild(whole);
            check(helper, rig.stats().canRun(), "and it runs: " + rig.stats().problems);

            Blueprint blueprint = new Blueprint("Goose", "", design.type(), whole, 0x7A1230, Livery.PLAIN);
            Blueprint read = Blueprint.read(blueprint.code()).blueprint();
            check(helper, read != null && design.equals(read.build().work().form().design()), "a blueprint's code has the frame in it");
            check(helper, ShoppingList.of(read, null, List.of()).materials(List.of()).stream().anyMatch(each -> each.test(new ItemStack(FrameTableBlockEntity.tube(Metal.STEEL), 64)) && each.count() == needed), "and says what tubes it takes");
            rig.discard();
            leave(helper, player);
            helper.succeed();
        });
    }

    /** The finished ones are sound, run, and no two are alike. */
    @GameTest(template = EMPTY)
    public static void theOwnRigsAreSound(GameTestHelper helper) {
        List<Examples.Wild> rigs = Examples.rigs();
        check(helper, rigs.size() == 6 && rigs.stream().map(OwnRigGameTests::design).distinct().count() == 6, "six of them");
        for (Examples.Wild each : rigs) {
            FrameDesign design = design(each);
            FrameTest test = test(design);
            check(helper, design.isHeavy() && test.faults.isEmpty(), each.id() + ": " + test.faults.stream().map(fault -> fault.what()).toList() + " strong " + test.strength + " stiff " + test.stiffness);
            BuildStats stats = new BuildStats(FrameKind.of(design), each.build());
            check(helper, stats.canRun() && stats.score > 0.0, each.id() + " runs: " + stats.problems);
            check(helper, !test.blocks(FrameKind.engine(each.build().part(PartSlot.ENGINE))), each.id() + "'s engine goes in");
        }
        helper.succeed();
    }

    /** A drawn one can be chopped, stretched, halved and joined to half of another, and what's on it still goes together. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void drawnRigsCanBeCutUp(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        FrameDesign other = design(Examples.rig("night_owl"));
        for (Examples.Wild each : Examples.rigs()) {
            FrameDesign design = design(each);
            int low = FrameKind.of(design).mostChop();
            check(helper, low >= 2 && low <= 8, each.id() + "'s roof comes down " + low);
            Metalwork.Form form = each.build().work().form();
            for (Metalwork.Form cut : List.of(form.chopped(low), form.stretched(Metalwork.LONGEST), new Metalwork.Form(0, 0, 0, Metalwork.Half.WHOLE, CarType.PICKUP_FRAME, design, null),
                    new Metalwork.Form(2, 2, 6, Metalwork.Half.WHOLE, other.type(), design, other))) {
                Metalwork work = each.build().work().withForm(cut);
                FrameKind frame = FrameKind.of(design).shaped(work);
                Layout layout = Layout.of(frame, each.build().withWork(work));
                for (PartSlot slot : each.build().slots()) {
                    CustomPart part = each.build().part(slot);
                    if (!slot.isInside() && frame.takes(slot, part) && layout.pieces(slot, part).isEmpty()) {
                        wrong.add(each.id() + " " + cut + " " + slot.id() + " " + part.id());
                    }
                }
                BuildStats stats = new BuildStats(frame, each.build().withWork(work));
                check(helper, Double.isFinite(stats.score) && Double.isFinite(stats.topSpeed) && frame.length() > 2.0F, each.id() + " " + cut + " is " + frame.length() + " long");
            }
        }
        check(helper, wrong.isEmpty(), wrong.size() + " without a shape: " + wrong.subList(0, Math.min(8, wrong.size())));
        helper.succeed();
    }

    /** Cut in half with the grinder, each half is still of the same drawing; and welded up, it's what it was. */
    @GameTest(template = YARD)
    public static void drawnRigsComeApart(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (String id : List.of("mile_eater", "recess", "moving_day")) {
                Examples.Wild each = Examples.rig(id);
                FrameDesign design = design(each);
                FrameKind frame = FrameKind.of(design);
                Build build = each.build().withWork(each.build().work().with(Seam.MIDDLE, Seams.indexes(frame, each.build(), Seam.MIDDLE), Metalwork.CUT));
                CustomCar rig = car(helper, each.type(), build, 4.5, 14.0);
                rig.setOwner(player);
                WeldingGameTests.aim(player, rig, Seam.MIDDLE, 0, 2.4);
                check(helper, WeldingGameTests.use(player, ModItems.ANGLE_GRINDER.get().getDefaultInstance()), id + " comes apart: " + job(player));
                CustomCar rear = com.reiko.cars.welding.Welding.otherHalf(rig);
                check(helper, rear != null && rig.frame().form.half() == Metalwork.Half.FRONT && design.equals(rear.frame().form.design()) && design.equals(rig.frame().form.design()), "both halves of " + id + " are of it");
                check(helper, rig.frame().length() < frame.length() && rear.frame().length() < frame.length() && Double.isFinite(rear.stats().score), rig.frame().length() + " and " + rear.frame().length() + " of " + frame.length());
                player.getInventory().clearContent();
                Vec3 at = rig.position().add(0.0, 0.7, 0.0).add(rig.forward().scale(-frame.cut() / 16.0 + 0.3));
                WeldingGameTests.stand(player, at.add(3.0, 0.4, 0.0), at);
                check(helper, WeldingGameTests.use(player, ModItems.WELDER.get().getDefaultInstance()), id + " goes together: " + job(player));
                check(helper, rear.isRemoved() && rig.build().equals(build), id + " is what it was: " + rig.build().work());
                rig.discard();
            }
            leave(helper, player);
            helper.succeed();
        });
    }

    // ---- on the road ----

    /** Semi-trailers hitch to a drawn rig, whoever's cab it has, and follow its fifth wheel; one with a bus's cabin is no bus. */
    @GameTest(template = YARD, timeoutTicks = 100)
    public static void drawnRigsPullTrailers(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        Examples.Wild crew = Examples.rig("moving_day");
        CustomCar rig = car(helper, crew.type(), crew.build(), 5.0, 25.0);
        rig.setOwner(driver);
        rig.setFuel(rig.tankCapacity());
        rig.setCharge(1.0F);
        CustomTrailer trailer = CustomTrailerGameTests.trailer(helper, TrailerType.SEMI_TRAILER_FRAME, com.reiko.cars.custom.ExampleTrailers.get("reefer").build(), 5.0, 12.0);
        bringUp(trailer, rig);
        driver.startRiding(rig, true);
        run(helper, done, () -> {
            check(helper, rig.isTractor() && !rig.runsRoutes() && !rig.takesFares() && rig.seatCount() >= 4, "a crew's cab, and no bus: " + rig.seatCount());
            check(helper, !com.reiko.cars.trailer.TrailerEntity.collidesWith(rig, trailer), "it backs in under its front");
            Hitching.use(driver);
            check(helper, rig.trailer() == trailer, "hitched");
            check(helper, earned(driver, "eighteen_wheels") && earned(driver, "pulling_its_weight"), "which is an achievement");
        });
        Vec3 start = rig.position();
        for (int tick = 1; tick <= 40; tick++) {
            int now = tick;
            helper.runAtTickTime(tick, () -> run(helper, done, () -> {
                if (now > 1) {
                    double gap = trailer.coupler().subtract(rig.hitchPoint(trailer.trailerType())).horizontalDistance();
                    check(helper, gap < 0.01, "coupler " + gap + " blocks off the fifth wheel after tick " + (now - 1));
                }
                rig.setPos(start.x, start.y, start.z + (now / 8 % 2 == 0 ? now % 8 : 8 - now % 8) * 0.25);
                if (now == 40) {
                    leave(helper, driver);
                    helper.succeed();
                }
            }));
        }
    }

    /** A drawn bus stops at bus stops, and one with more rows than it came with is an achievement. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void drawnBusesRunRoutes(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        run(helper, done, () -> {
            BlockPos at = new BlockPos(0, 1, 16);
            helper.setBlock(at, ModBlocks.BUS_STOP_SIGN.get().defaultBlockState());
            BlockPos there = helper.absolutePos(at);
            ModBlocks.BUS_STOP_SIGN.get().setPlacedBy(helper.getLevel(), there, helper.getLevel().getBlockState(there), driver, ItemStack.EMPTY);
        });
        FrameDesign shorter = plain(CarType.SCHOOL_BUS_FRAME).with(Size.CABIN, -2);
        for (int rows : new int[] {-2, 1}) {
            FrameDesign design = FrameTemplate.CAGED.on(shorter.with(Size.CABIN, rows));
            CustomCar[] bus = new CustomCar[1];
            helper.runAtTickTime(rows < 0 ? 1 : 21, () -> run(helper, done, () -> {
                bus[0] = car(helper, design.type(), Examples.over(design, 0xE8B32C, ""), 4.0, 16.0);
                bus[0].setOwner(driver);
                bus[0].setFuel(bus[0].tankCapacity());
                bus[0].setCharge(1.0F);
                driver.startRiding(bus[0], true);
                check(helper, bus[0].runsRoutes() && bus[0].takesFares() && !bus[0].isTractor(), "it's a bus");
            }));
            helper.runAtTickTime(rows < 0 ? 15 : 35, () -> run(helper, done, () -> {
                Hitching.use(driver);
                check(helper, bus[0].openings().isOpen(com.reiko.cars.custom.Leaf.Opens.DOOR_FR), "it opens its doors at the stop: " + com.reiko.cars.bus.BusService.stopNear(bus[0]) + " " + bus[0].standingStill());
                check(helper, earned(driver, "all_aboard") && earned(driver, "room_for_two_more") == rows > 0, "with " + rows + " more rows");
                driver.stopRiding();
                bus[0].discard();
                if (rows > 0) {
                    done.run();
                    helper.succeed();
                }
            }));
        }
    }

    /** A sleeper goes on a drawn rig with room for one, under whatever roof it's drawn with, and its bunks are inside it. */
    @GameTest(template = YARD)
    public static void drawnRigsHaveBeds(GameTestHelper helper) {
        Examples.Wild night = Examples.rig("mile_eater");
        CustomCar rig = car(helper, night.type(), night.build(), 4.5, 16.0);
        check(helper, rig.beds() > 0 && rig.build().part(PartSlot.SLEEPER) != null, "it has beds: " + rig.beds());
        for (int bed = 0; bed < rig.beds(); bed++) {
            Vec3 spot = com.reiko.cars.custom.PartPicker.toModel(rig, rig.bedSpot(bed));
            check(helper, spot.z > rig.frame().bulkhead && spot.z < rig.frame().bulkhead + rig.frame().sleeper && spot.y < rig.frame().roofAt((float) spot.z) - 4.0F, "inside: " + spot + " under " + rig.frame().roofAt((float) spot.z));
        }
        // With its back wheels right behind the cab, there's no room for one.
        FrameDesign tight = design(night).with(Size.BACK, -60).with(Size.CABIN, 60);
        FrameKind now = FrameKind.of(tight);
        check(helper, now.sleeper == 0.0F && !now.takes(PartSlot.SLEEPER, CustomParts.get("sleeper_flat")) && Assembly.refusal(now, welded(tight), PartSlot.SLEEPER, CustomParts.get("sleeper_flat")) != null, "no room: " + now.sleeper);
        rig.discard();
        helper.succeed();
    }
}
