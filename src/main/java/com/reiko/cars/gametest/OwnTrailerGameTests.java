package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.flatDistance;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;
import static com.reiko.cars.gametest.CustomCarGameTests.item;
import static com.reiko.cars.gametest.CustomTrailerGameTests.bringUp;
import static com.reiko.cars.gametest.CustomTrailerGameTests.builds;
import static com.reiko.cars.gametest.CustomTrailerGameTests.example;
import static com.reiko.cars.gametest.CustomTrailerGameTests.trailer;
import static com.reiko.cars.gametest.CustomTrailerGameTests.truck;
import static com.reiko.cars.gametest.WeldingGameTests.job;
import static com.reiko.cars.gametest.WeldingGameTests.weld;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.TrailerDesign;
import com.reiko.cars.chassis.TrailerDesign.Dot;
import com.reiko.cars.chassis.TrailerDesign.Hitch;
import com.reiko.cars.chassis.TrailerDesign.Line;
import com.reiko.cars.chassis.TrailerTemplate;
import com.reiko.cars.chassis.TrailerTest;
import com.reiko.cars.chassis.TrailerTest.Fault;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.BlueprintItem;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomCarItem;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.CustomTrailerItem;
import com.reiko.cars.custom.ExampleTrailers;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.ShoppingList;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.custom.TrailerStats;
import com.reiko.cars.network.FrameWorkPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.trailer.Hitching;
import com.reiko.cars.trailer.TrailerType;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.welding.Seams;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Trailers of somebody's own: drawing one, whether it'd hold and follow, cutting, welding, building, loading and towing it, and trailers on blueprints. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class OwnTrailerGameTests {
    private static final String EMPTY = "empty";
    private static final TrailerDesign STEEL = TrailerTemplate.fresh();

    private OwnTrailerGameTests() {
    }

    private static TrailerDesign any(RandomSource random) {
        return TrailerTemplate.surprise(STEEL.of(Metal.values()[random.nextInt(Metal.values().length)]).finished(random.nextInt(FrameDesign.COLORS)), random);
    }

    // ---- what's drawn ----

    /** Any trailer comes back the same from what it's saved, sent and shared as, and no code can make one that isn't a trailer. */
    @GameTest(template = EMPTY)
    public static void drawnTrailersSaveAndShare(GameTestHelper helper) {
        RandomSource random = RandomSource.create(21);
        for (int i = 0; i < 150; i++) {
            TrailerDesign design = any(random).named(i % 3 == 0 ? "" : "Number " + i);
            String share = design.share();
            check(helper, design.equals(TrailerDesign.of(design.code())) && design.equals(TrailerDesign.shared(" " + share + "\n")), "comes back the same: " + design + " as " + share);
            check(helper, share.length() < 260, "a code of " + share.length() + " letters");
            int at = share.indexOf('-') + 1 + random.nextInt(share.length() - share.indexOf('-') - 1);
            String wrong = share.substring(0, at) + (share.charAt(at) == 'A' ? 'B' : 'A') + share.substring(at + 1);
            check(helper, share.charAt(at) == '-' || TrailerDesign.shared(wrong) == null, "a letter of " + share + " wrong isn't one: " + wrong);
            check(helper, FrameDesign.shared(share) == null, "nor is it a car's");
            Build build = Build.EMPTY.withWork(Metalwork.of(design, false).with(Seam.JOINTS, 1, Metalwork.GOOD));
            check(helper, Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(build), "saved on a trailer: " + design);
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            FrameWorkPayload.STREAM_CODEC.encode(buffer, new FrameWorkPayload(design, i % 2 == 0));
            FrameWorkPayload sent = FrameWorkPayload.STREAM_CODEC.decode(buffer);
            check(helper, design.equals(sent.trailer()) && sent.design() == null && sent.cut() == (i % 2 == 0) && buffer.readableBytes() == 0, "sent: " + design);
        }
        // Whatever's in a code, what comes out of it can be looked at and tested, or nothing does.
        int read = 0;
        for (int i = 0; i < 1500; i++) {
            byte[] bytes = java.util.Base64.getUrlDecoder().decode(any(random).code());
            for (int j = random.nextInt(6) + 1; j > 0; j--) {
                bytes[random.nextInt(bytes.length)] = (byte) random.nextInt(256);
            }
            TrailerDesign design = TrailerDesign.of(java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(random.nextInt(4) == 0 ? Arrays.copyOf(bytes, random.nextInt(bytes.length)) : bytes));
            if (design != null) {
                read++;
                TrailerTest test = TrailerTest.of(design);
                check(helper, test.mass > 0.0 && test.tubing > 0 && Double.isFinite(test.bears) && Float.isFinite(test.balance), "it can be tested: " + design);
                check(helper, design.length >= design.hitch.shortest && design.length <= design.hitch.longest && design.axleCount() >= 1 && design.axleCount() <= TrailerDesign.AXLES, "it's a trailer: " + design);
                for (float z : design.cuts()) {
                    float wide = design.widthAt(z) * 2.0F;
                    check(helper, wide >= 1.0F && wide <= 40.0F && design.floorAt(z) > 3.0F && design.tallAt(z) >= TrailerDesign.LEAST_TALL - 0.1F, "of a size: " + wide + " at " + z);
                }
                check(helper, design.equals(TrailerDesign.of(design.code())), "and it stays what it is");
            }
        }
        check(helper, read > 300, "some of them are: " + read);
        for (String bad : List.of("", "RCT1-", "RCT1-AAAA-0000", "hello", STEEL.share().substring(0, 20))) {
            check(helper, TrailerDesign.shared(bad) == null, "not " + bad);
        }
        helper.succeed();
    }

    /** Every way to start could be built, and what's changed about one does what it ought to. */
    @GameTest(template = EMPTY)
    public static void everyTrailerTemplateHoldsUp(GameTestHelper helper) {
        for (TrailerTemplate template : TrailerTemplate.values()) {
            for (Metal metal : Metal.values()) {
                TrailerDesign design = template.of("", metal, 0);
                TrailerTest test = TrailerTest.of(design);
                check(helper, test.faults.isEmpty(), template + " of " + metal + ": " + test.faults);
                check(helper, TrailerTemplate.in(design) == template, template + " is known");
                check(helper, test.bears > 700.0 && test.carries() == 1.0 && test.sways() == 0.0, template + " bears " + test.bears + ", carries " + test.carries() + ", sways " + test.sways() + " at " + test.balance);
                check(helper, test.balance > test.rightly()[0] && test.balance < test.rightly()[1], template + " is balanced: " + test.balance);
                check(helper, test.welds.size() >= 5 && test.welds.size() <= Seam.MOST, template + " has " + test.welds.size() + " joints");
                check(helper, Metalwork.of(design, false).tacked() == test.welds.size() && Metalwork.of(design, true).tacked() == 0, "all to do, or none");
            }
        }
        TrailerDesign flat = TrailerTemplate.DECK_OVER.of("", Metal.STEEL, 0);
        TrailerTest test = TrailerTest.of(flat);
        check(helper, TrailerTest.of(flat.of(Gauge.BOX)).bears > test.bears && TrailerTest.of(flat.of(Gauge.BOX)).mass > test.mass, "heavier tubes bear more, and weigh more");
        check(helper, TrailerTest.of(flat.of(Metal.CHROMOLY)).bears > test.bears && TrailerTest.of(flat.of(Metal.ALLOY)).mass < test.mass, "good steel's stronger, and aluminum lighter");
        check(helper, TrailerTest.of(flat.longer(flat.length + 24)).bears < test.bears, "a longer one bends sooner");
        check(helper, test.bears(1.0) > test.bears(0.5) && test.bears(0.5) > test.bears(0.0), "and so does one that's badly welded");

        // Its axles too far forward or back.
        int[] at = flat.axlesAt();
        TrailerTest front = TrailerTest.of(flat.axles(Arrays.stream(at).map(axle -> axle - 32).toArray()));
        TrailerTest back = TrailerTest.of(flat.axles(Arrays.stream(at).map(axle -> axle + 48).toArray()));
        check(helper, front.balance < test.balance && back.balance > test.balance, front.balance + ", " + test.balance + ", " + back.balance);
        check(helper, front.has(Fault.What.SWAYS) || front.has(Fault.What.TIPS), "with its axles forward it's tail-heavy: " + front.faults);
        check(helper, front.sways() > 0.0 && back.has(Fault.What.HEAVY) && back.carries() < 1.0, "far back, it all hangs on the hitch: " + back.faults);
        TrailerTest balanced = TrailerTest.of(TrailerTest.balanced(front.design));
        check(helper, balanced.faults.isEmpty(), "which one press puts right: " + balanced.faults);
        check(helper, TrailerTest.of(flat.with(Line.PLAN, List.of(new Dot(0, 44, false), new Dot(flat.length * 2, 44, false)))).has(Fault.What.WIDE)
                || flat.with(Line.PLAN, List.of(new Dot(0, 44, false), new Dot(flat.length * 2, 44, false))).width() < 22.0F, "too wide for the road is too wide");
        check(helper, TrailerTest.of(TrailerTemplate.STEP_DECK.on(STEEL).with(Line.FLOOR, List.of(new Dot(0, 28, false), new Dot(296, 28, false)))).has(Fault.What.LOW_PIN), "a truck's fifth wheel has to go under it");

        // Drawing on it.
        TrailerDesign bent = STEEL.add(Line.PLAN, 40, 20, true);
        check(helper, bent.dots(Line.PLAN).size() == STEEL.dots(Line.PLAN).size() + 1 && bent.widthAt(bent.front() + 20.0F) < STEEL.widthAt(STEEL.front() + 20.0F), "a dot pulls the line in");
        check(helper, bent.bend(Line.PLAN, 1).dots(Line.PLAN).get(1).smooth() != bent.dots(Line.PLAN).get(1).smooth() && bent.remove(Line.PLAN, 1).equals(STEEL), "bent or sharp, and gone again");
        check(helper, STEEL.remove(Line.PLAN, 0).equals(STEEL), "there's always an end to it");
        TrailerDesign many = STEEL;
        for (int z = 2; z < STEEL.length * 2; z += 2) {
            many = many.add(Line.ROOF, z, 60, false);
        }
        check(helper, many.dots(Line.ROOF).size() == TrailerDesign.DOTS, "so many and no more: " + many.dots(Line.ROOF).size());

        RandomSource random = RandomSource.create(4);
        for (int i = 0; i < 400; i++) { // (wherever they're dragged to, they're under it and apart)
            TrailerDesign design = any(random);
            int[] axles = java.util.stream.IntStream.generate(() -> random.nextInt(750) - 50).limit(1 + random.nextInt(6)).toArray();
            TrailerDesign moved = design.axles(axles).longer(random.nextInt(255)).wheels(4 + random.nextInt(6), random.nextBoolean(), random.nextBoolean());
            int[] now = moved.axlesAt();
            for (int j = 0; j < now.length; j++) {
                check(helper, now[j] >= moved.wheel * 2 && now[j] <= moved.length * 2 - moved.wheel * 2 && (j == 0 || now[j] >= now[j - 1] + TrailerDesign.apart(moved.wheel)), Arrays.toString(axles) + " became " + Arrays.toString(now) + " on " + moved);
            }
        }
        for (int i = 0; i < 80; i++) {
            TrailerDesign design = any(random);
            check(helper, TrailerTest.of(design).isSound(), "a surprise can be built: " + design.share() + " " + TrailerTest.of(design).faults);
        }
        helper.succeed();
    }

    /** Everything that goes on a trailer has a shape on any that's drawn, and stays where the trailer is. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyPartFitsTrailersOfYourOwn(GameTestHelper helper) {
        List<TrailerDesign> designs = new ArrayList<>(Arrays.stream(TrailerTemplate.values()).map(template -> template.on(STEEL)).toList());
        ExampleTrailers.OWN.forEach(example -> designs.add(example.build().work().form().trailer()));
        RandomSource random = RandomSource.create(8);
        for (int i = 0; i < 6; i++) {
            designs.add(any(random));
        }
        List<String> wrong = new ArrayList<>();
        for (TrailerDesign design : designs) {
            TrailerFrame frame = TrailerFrame.of(design);
            check(helper, frame.type == design.type() && frame.ball == (design.hitch == Hitch.BALL), "it counts as what it's like");
            Build whole = ExampleTrailers.over(design, 0x808080, "side_box gate_doors");
            Layout layout = Layout.of(frame, whole);
            check(helper, Seams.of(layout, Seam.JOINTS).size() == TrailerTest.of(design).welds.size(), "every joint can be got at on " + design);
            for (CustomPart part : CustomParts.ALL) {
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    if (!frame.has(slot) || !frame.goesOn(part)) {
                        continue;
                    }
                    List<Layout.Piece> pieces = layout.pieces(slot, part);
                    if (pieces.isEmpty() || pieces.stream().anyMatch(piece -> piece.mesh.faces == 0)) {
                        wrong.add("no " + part.id() + " on " + design);
                    }
                    for (Layout.Piece piece : pieces) {
                        for (float corner : piece.mesh.corners) {
                            if (!Float.isFinite(corner) || Math.abs(corner) > 260.0F) {
                                wrong.add(part.id() + " goes off to " + corner + " on " + design);
                                break;
                            }
                        }
                    }
                }
            }
            check(helper, wrong.size() < 8, "wrong: " + wrong);
        }
        check(helper, wrong.isEmpty(), "wrong: " + wrong);
        helper.succeed();
    }

    // ---- making one ----

    /** The Frame Table does trailers: tubes go in and a frame comes out, tacked; and a frame or a blueprint can be put back on it. */
    @GameTest(template = YARD)
    public static void trailersAreCutAtTheTable(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos at = new BlockPos(3, 1, 3);
            helper.setBlock(at, ModBlocks.FRAME_TABLE.get());
            FrameTableBlockEntity table = (FrameTableBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
            player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(at)).add(1.2, 0.0, 0.0));
            FrameTableMenu menu = FrameTableMenu.create(1, player, table);
            player.containerMenu = menu;
            check(helper, table.trailer() == null, "a new one has a car on it");

            TrailerDesign design = TrailerTemplate.V_NOSE.of("Goose", Metal.CHROMOLY, 3);
            int needed = TrailerTest.of(design).tubing;
            menu.act(player, new FrameWorkPayload(design, true));
            check(helper, design.equals(table.trailer()) && player.getInventory().isEmpty(), "drawn, but there's nothing to cut");
            player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(Metal.CHROMOLY), 64));
            player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(Metal.CHROMOLY), 64));
            menu.act(player, new FrameWorkPayload(design.axles(8), true));
            check(helper, menu.carried(Metal.CHROMOLY) == 128 && !earned(player, "bring_it_along"), "one that'd fall on its tail isn't cut");
            menu.act(player, new FrameWorkPayload(design, true));
            check(helper, menu.carried(Metal.CHROMOLY) == 128 - needed && earned(player, "bring_it_along"), "it took " + (128 - menu.carried(Metal.CHROMOLY)) + " of " + needed);
            ItemStack frame = player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof CustomTrailerItem).findFirst().orElse(ItemStack.EMPTY);
            Metalwork work = CustomCarItem.build(frame).work();
            check(helper, design.equals(work.form().trailer()) && work.tacked() == TrailerTest.of(design).welds.size(), "a frame, only tacked: " + frame);
            check(helper, frame.getHoverName().getString().contains("Goose"), "called what they called it: " + frame.getHoverName().getString());

            // It's kept with the table, and one kind of thing's on it at a time.
            CompoundTag saved = table.saveWithoutMetadata(helper.getLevel().registryAccess());
            menu.act(player, new FrameWorkPayload(FrameTableBlockEntity.fresh(), false));
            check(helper, table.trailer() == null && table.design().equals(FrameTableBlockEntity.fresh()), "a car again");
            table.loadWithComponents(saved, helper.getLevel().registryAccess());
            check(helper, design.equals(table.trailer()), "and the trailer, as it was saved");
            menu.act(player, new FrameWorkPayload(FrameTableBlockEntity.fresh(), false));

            // Back on the table: as good as new tubes. Welded, some of it's lost.
            player.getInventory().selected = 8;
            player.setItemInHand(InteractionHand.MAIN_HAND, frame.copy());
            int before = menu.carried(Metal.CHROMOLY);
            check(helper, design.equals(FrameTableBlockEntity.trailer(frame)) && FrameTableBlockEntity.of(frame) == null, "it's a trailer's frame, and no car's");
            table.takeUp(player, player.getMainHandItem(), FrameTableBlockEntity.trailer(player.getMainHandItem()));
            check(helper, player.getMainHandItem().isEmpty() && design.equals(table.trailer()) && menu.carried(Metal.CHROMOLY) == before + needed, "it comes apart again: " + (menu.carried(Metal.CHROMOLY) - before) + " of " + needed);
            player.setItemInHand(InteractionHand.MAIN_HAND, FrameTableBlockEntity.frame(design, true));
            before = menu.carried(Metal.CHROMOLY);
            table.takeUp(player, player.getMainHandItem(), design);
            check(helper, menu.carried(Metal.CHROMOLY) == before + needed * 3 / 4, "not all of a welded one does");
            check(helper, FrameTableBlockEntity.trailer(new ItemStack(ModItems.trailer(TrailerType.LONG_TRAILER_FRAME))) == null, "ordinary ones aren't of tubes");
            check(helper, FrameTableBlockEntity.trailer(ExampleTrailers.get("arrowhead").stack()) == null, "nor is one with things on it taken apart");
            Blueprint blueprint = Blueprint.read(paper(ExampleTrailers.get("arrowhead")).code()).blueprint();
            check(helper, ExampleTrailers.get("arrowhead").build().work().form().trailer().equals(FrameTableBlockEntity.trailer(BlueprintItem.stack(blueprint))), "but one can be had off a blueprint");
            leave(helper, player);
            helper.succeed();
        });
    }

    /** Joint by joint with the Welder; nothing goes on it before that's done, and then a deck does. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void trailersAreWeldedJointByJoint(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (TrailerTemplate template : List.of(TrailerTemplate.UTILITY, TrailerTemplate.DECK_OVER, TrailerTemplate.DROP_CENTER)) {
                TrailerDesign design = template.on(STEEL);
                CustomTrailer trailer = trailer(helper, design.type(), Build.EMPTY.withWork(Metalwork.of(design, false)), 4.5, 12.0);
                trailer.setOwner(player);
                PartSlot deck = PartSlot.DECK;
                check(helper, trailer.refusal(deck, Fitted.tight(CustomParts.get("deck_planks"))) != null, "no deck on a frame that's only tacked");
                ItemStack welder = ModItems.WELDER.get().getDefaultInstance();
                player.getInventory().clearContent();
                player.setItemInHand(InteractionHand.MAIN_HAND, welder);
                player.getInventory().add(new ItemStack(ModItems.WELDING_ROD.get(), 64));
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()));
                List<Integer> joints = Seams.of(trailer.layout(), Seam.JOINTS).stream().map(Seams.Cell::index).toList();
                check(helper, joints.size() == TrailerTest.of(design).welds.size(), "every joint's there to weld: " + joints);
                for (int joint : joints) {
                    FrameDesignGameTests.look(player, trailer, joint);
                    check(helper, weld(player, welder, () -> trailer.build().work().cell(Seam.JOINTS, joint) >= Metalwork.POOR), "welded " + joint + " of " + template + ": " + trailer.build().work() + job(player));
                }
                int used = 64 - player.getInventory().countItem(ModItems.WELDING_ROD.get());
                check(helper, trailer.build().work().tacked() == 0 && used >= joints.size() / 2 && used < joints.size() * 2, "all of them, with " + used + " rods for " + joints.size());
                check(helper, earned(player, "it_holds"), "that counts");
                check(helper, trailer.refusal(deck, Fitted.tight(CustomParts.get("deck_planks"))) == null, "and a deck goes on");
                Metalwork poor = trailer.build().work();
                for (int joint : joints) {
                    poor = poor.with(Seam.JOINTS, joint, Metalwork.POOR);
                }
                check(helper, poor.tacked() == 0 && TrailerTest.of(design).bears(poor.strength(Seam.JOINTS)) < TrailerTest.of(design).bears(Metalwork.of(design, true).strength(Seam.JOINTS)), "it'd bear less, done badly");
                trailer.discard();
            }
            leave(helper, player);
            helper.succeed();
        });
    }

    /** The finished ones, built from their bare frames a part at a time and taken apart again. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void ownTrailersBuildByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            for (ExampleTrailers.Example example : ExampleTrailers.OWN) {
                builds(helper, player, example);
            }
            leave(helper, player);
            helper.succeed();
        });
    }

    // ---- using one ----

    /** Its lines are what it is: how much goes in it, how hard it pulls, and what it's called. */
    @GameTest(template = EMPTY)
    public static void linesMakeTheTrailer(GameTestHelper helper) {
        TrailerDesign box = TrailerTemplate.V_NOSE.on(STEEL);
        String parts = "side_box gate_doors";
        TrailerStats is = new TrailerStats(TrailerFrame.of(box), ExampleTrailers.over(box, 0, parts));
        TrailerDesign low = box.with(Line.ROOF, List.of(new Dot(0, 44, false), new Dot(box.length * 2, 44, false)));
        TrailerStats lower = new TrailerStats(TrailerFrame.of(low), ExampleTrailers.over(low, 0, parts));
        check(helper, lower.rows < is.rows && lower.height < is.height - 0.5F, "a low roof's room for less: " + lower.rows + " of " + is.rows);
        TrailerDesign small = TrailerTest.balanced(box.longer(56).axles(68));
        check(helper, new TrailerStats(TrailerFrame.of(small), ExampleTrailers.over(small, 0, parts)).rows < is.rows, "and so is a short one");
        TrailerDesign blunt = box.with(Line.PLAN, List.of(new Dot(0, 27, false), new Dot(box.length * 2, 27, false)));
        check(helper, TrailerFrame.of(box).sleek() > TrailerFrame.of(blunt).sleek() + 0.1, "a point in front parts the wind");
        TrailerStats swaying = new TrailerStats(TrailerFrame.of(box.axles(64, 88)), ExampleTrailers.over(box.axles(64, 88), 0, parts));
        check(helper, swaying.steady < is.steady - 0.1, "badly balanced, it sways: " + swaying.steady + ", not " + is.steady);

        CustomTrailer mine = example(helper, "raindrop", 4.5, 4.5);
        check(helper, mine.getName().getString().contains("Raindrop"), "it goes by its own name: " + mine.getName().getString());
        CustomTrailer read = trailer(helper, mine.trailerType(), Build.EMPTY, 4.5, 4.5);
        read.load(mine.saveWithoutId(new CompoundTag()));
        check(helper, read.build().equals(mine.build()) && read.frame().design != null && read.behind() == mine.behind(), "saved with the world");
        ItemStack picked = mine.toItem();
        read.setBuild(Build.EMPTY);
        read.setUpFrom(picked, null);
        check(helper, read.build().equals(mine.build()), "and picked up and set down");
        check(helper, Math.abs(mine.getBoundingBox().getYsize() - mine.getBbHeight()) < 1.0E-4 && mine.getBbHeight() > 2.0F && mine.getBbHeight() < 3.6F, "it's as high as it's drawn: " + mine.getBbHeight());
        helper.succeed();
    }

    /** Its coupler stays on the ball, a car stands on its deck however that slopes, and a good load and a bad one both count for something. */
    @GameTest(template = YARD, timeoutTicks = 160)
    public static void ownTrailersAreTowed(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        CustomCar hauler = truck(helper, CarType.HAULER_FRAME, 5.0, 26.0, "tow_fifth");
        CustomTrailer trailer = example(helper, "big_ask", 5.0, 12.0);
        TrailerDesign plain = trailer.frame().design;
        CarEntity bus = vehicle(helper, CarType.CITY_BUS, 1.5, 34.0);
        bringUp(trailer, hauler);
        driver.startRiding(hauler, true);
        run(helper, done, () -> {
            Hitching.use(driver);
            check(helper, hauler.trailer() == trailer, "hitched");
            check(helper, trailer.takes(bus), "it's strong enough for a bus: " + trailer.stats().payload);
        });
        Vec3 start = hauler.position();
        for (int tick = 1; tick <= 120; tick++) {
            int now = tick;
            helper.runAtTickTime(tick, () -> run(helper, done, () -> {
                if (now > 1 && now < 100) {
                    double gap = flatDistance(trailer.coupler(), hauler.hitchPoint(trailer.trailerType()));
                    check(helper, gap < 0.01, "coupler " + gap + " blocks off the ball after tick " + (now - 1));
                }
                // To and fro, so it doesn't leave the yard.
                hauler.setPos(start.x, start.y, start.z + (now / 8 % 2 == 0 ? now % 8 : 8 - now % 8) * 0.25);
                if (now == 40) {
                    check(helper, !earned(driver, "beast_of_burden") && !earned(driver, "tail_wags_the_dog"), "nothing special yet");
                    trailer.cargo().setItem(0, new ItemStack(Items.IRON_BLOCK, 64));
                    bus.startRiding(trailer, true);
                }
                if (now == 78) {
                    check(helper, trailer.load() >= 5000 && !trailer.isOverloaded(), "a lot, and it bears it: " + trailer.load() + " of " + trailer.stats().payload);
                    check(helper, earned(driver, "beast_of_burden"), "which is an achievement");
                    TrailerDesign wagging = plain;
                    for (int i = 0; i < 100 && !TrailerTest.of(wagging).has(Fault.What.SWAYS); i++) {
                        wagging = wagging.axles(Arrays.stream(wagging.axlesAt()).map(axle -> axle - 2).toArray());
                    }
                    check(helper, TrailerTest.of(wagging).isSound() && TrailerTest.of(wagging).has(Fault.What.SWAYS), "this one sways: " + TrailerTest.of(wagging).faults + " " + TrailerTest.of(wagging).balance);
                    bus.discard();
                    trailer.setBuild(trailer.build().withWork(Metalwork.of(wagging, true)));
                }
                if (now == 120) {
                    check(helper, earned(driver, "tail_wags_the_dog"), "and so is that, of a sort");
                    Hitching.use(driver);
                    leave(helper, driver);
                    helper.succeed();
                }
            }));
        }
    }

    /** A deck that slopes, or has a hollow in it: what stands on it stands on it. */
    @GameTest(template = YARD, timeoutTicks = 60)
    public static void decksCarryHoweverTheySlope(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        CustomTrailer slope = example(helper, "downhill", 5.0, 22.0);
        CarEntity car = vehicle(helper, CarType.SEDAN, 5.0, 6.0);
        run(helper, done, () -> {
            check(helper, slope.takes(car), "there's room for a car");
            car.moveTo(slope.rear().x, slope.getY(), slope.rear().z - CarType.SEDAN.length / 2.0 - 0.5, 0.0F, 0.0F);
            driver.startRiding(car, true);
            Hitching.use(driver);
            check(helper, car.getVehicle() == slope, "aboard");
            slope.positionRider(car);
            TrailerFrame frame = slope.frame();
            float z = (float) -car.position().subtract(slope.position()).dot(slope.forward()) * 16.0F;
            double deck = frame.floorAt(z) / 16.0;
            check(helper, Math.abs(car.getY() - slope.getY() - deck) < 0.2, "on the deck, at " + (car.getY() - slope.getY()) + " where that's at " + deck);
            check(helper, z > frame.nose && z < frame.tail, "within its length: " + z);
            CustomTrailer hollow = example(helper, "low_tide", 1.5, 34.0);
            check(helper, hollow.frame().floorAt(0.0F) < hollow.frame().floorAt(hollow.frame().front + 4.0F) - 6.0F, "low in the middle");
            check(helper, hollow.takes(vehicle(helper, CarType.SEDAN, 8.0, 4.0)), "and that takes one too");
            hollow.discard();
        });
        helper.runAtTickTime(15, () -> run(helper, done, () -> {
            check(helper, Math.abs(slope.load() - car.mass()) < 2.0, "it weighs what the car does: " + slope.load());
            Hitching.use(driver);
            check(helper, !car.isPassenger() && Math.abs(car.getY() - slope.getY()) < 0.01, "and off again, onto the road");
            leave(helper, driver);
            helper.succeed();
        }));
    }

    // ---- on paper ----

    private static Blueprint paper(ExampleTrailers.Example example) {
        return new Blueprint(example.id(), "Somebody", null, example.build(), example.color(), Livery.PLAIN, example.type());
    }

    /** Every finished trailer and field tool goes on a blueprint, and comes off its code the same. */
    @GameTest(template = EMPTY)
    public static void trailersGoOnBlueprints(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, player, stranger), () -> {
            for (ExampleTrailers.Example example : Stream.of(ExampleTrailers.ALL, ExampleTrailers.OWN, ExampleTrailers.TOOLS).flatMap(List::stream).toList()) {
                Blueprint blueprint = paper(example);
                String code = blueprint.code();
                Blueprint read = Blueprint.read("Try this: " + code + " it's good").blueprint();
                check(helper, read != null && read.isTrailer() && read.trailer() == example.type() && read.frame() == null && read.color() == example.color(), example.id() + " comes back: " + read);
                check(helper, read.build().size() == example.build().size() && code.length() < Blueprint.LONGEST_CODE / 4, example.id() + "'s code has " + code.length() + " letters");
                TrailerDesign drawn = example.build().work().form().trailer();
                check(helper, java.util.Objects.equals(drawn, read.build().work().form().trailer()), example.id() + "'s frame is on it");
                check(helper, read.equals(Blueprint.read(read.code()).blueprint()), "and again");
                check(helper, !read.lines().isEmpty() && !read.frameName().getString().isEmpty() && !read.title().getString().isEmpty(), "there's something to say about it");
                Blueprint saved = Blueprint.CODEC.encodeStart(NbtOps.INSTANCE, read).flatMap(tag -> Blueprint.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
                check(helper, saved.equals(read), example.id() + " is saved");
                FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
                Blueprint.STREAM_CODEC.encode(buffer, read);
                check(helper, Blueprint.STREAM_CODEC.decode(buffer).equals(read) && buffer.readableBytes() == 0, example.id() + " is sent");
            }

            // Drawn from one that's stood there.
            player.setGameMode(GameType.SURVIVAL);
            CustomTrailer trailer = example(helper, "arrowhead", 4.5, 4.5);
            trailer.setOwner(player);
            player.moveTo(trailer.position().add(2.5, 0.0, 0.0));
            stranger.moveTo(trailer.position().add(2.5, 0.0, 0.0));
            stranger.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLUEPRINT.get()));
            trailer.interact(stranger, InteractionHand.MAIN_HAND);
            check(helper, BlueprintItem.carriedBy(stranger) == null, "nobody draws someone else's");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLUEPRINT.get()));
            trailer.interact(player, InteractionHand.MAIN_HAND);
            Blueprint drawn = BlueprintItem.carriedBy(player);
            check(helper, drawn != null && drawn.isTrailer() && drawn.build().slots().equals(trailer.build().slots()) && drawn.color() == trailer.color(), "drawn: " + drawn);
            check(helper, earned(player, "paper_trail"), "that's an achievement");
            check(helper, ShoppingList.workFor(drawn, player) == trailer && ShoppingList.workFor(drawn, stranger) == null, "it's the one they're building");

            // What there's still to get.
            ShoppingList done = ShoppingList.of(drawn, trailer, List.of());
            check(helper, done.missing() == 0 && done.fitted() == done.needed(), "it's all on it: " + done.fitted() + " of " + done.needed());
            CustomTrailer started = trailer(helper, trailer.trailerType(), Build.EMPTY.withWork(trailer.build().work()), 4.5, 4.5);
            check(helper, ShoppingList.isFor(drawn, started) && ShoppingList.of(drawn, started, List.of()).fitted() == 1, "its bare frame's a start");
            CustomTrailer other = trailer(helper, trailer.trailerType(), Build.EMPTY, 4.5, 4.5);
            check(helper, !ShoppingList.isFor(drawn, other), "one that's not cut the same isn't");
            CustomCar car = (CustomCar) vehicle(helper, CarType.PICKUP_FRAME, 4.5, 4.5);
            check(helper, !ShoppingList.isFor(drawn, car), "nor's a car");
            Blueprint cars = new Blueprint("", "", CarType.PICKUP_FRAME, Examples.of(CarType.PICKUP_FRAME), 0, Livery.PLAIN);
            check(helper, !cars.isTrailer() && !ShoppingList.isFor(cars, trailer) && ShoppingList.isFor(cars, car), "or the other way round");
            TrailerDesign design = trailer.frame().design;
            int tubing = TrailerTest.of(design).tubing;
            check(helper, ShoppingList.of(drawn, null, List.of()).materials(List.of()).stream().anyMatch(each -> each.test(new ItemStack(FrameTableBlockEntity.tube(design.metal), 64)) && each.count() == tubing), "tubes for the frame");
            check(helper, ShoppingList.of(drawn, null, List.of(FrameTableBlockEntity.frame(design.named("Else"), true), item("coupler_cast"))).lines().stream().filter(line -> line.carried() == 1).count() == 2, "carrying a frame like it, and a coupler");
            Stream.of(trailer, started, other, car).forEach(net.minecraft.world.entity.Entity::discard);
            leave(helper, player, stranger);
            helper.succeed();
        });
    }
}
