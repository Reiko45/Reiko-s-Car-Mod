package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.crash.Belt;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.network.SeatMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.seats.Foam;
import com.reiko.cars.seats.Pick;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatForm;
import com.reiko.cars.seats.SeatMenu;
import com.reiko.cars.seats.SeatPreset;
import com.reiko.cars.seats.SeatShapes;
import com.reiko.cars.seats.SeatWork;
import com.reiko.cars.seats.Tube;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Seats somebody's welded, carved and covered themselves: drawing them up, making them, a roll off a Sewing Machine to cover them in, where they go, and what they do there. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SeatGameTests {
    private static final String EMPTY = "empty";
    private static final List<String> SHAPES = List.of(SeatShapes.SHOWN, SeatShapes.BARE, SeatShapes.FRAME);

    private SeatGameTests() {
    }

    private static Fitted fitted(SeatDesign design) {
        return Fitted.tight(CustomParts.get(SeatDesign.PART).with(design));
    }

    private static String said(Component no) {
        return no == null ? "" : no.getString();
    }

    private static SeatDesign any(RandomSource random) {
        SeatDesign design = SeatDesign.PLAIN;
        for (Pick pick : Pick.values()) {
            design = design.with(pick, random.nextInt(pick.most + 1));
        }
        return random.nextBoolean() ? design : design.named("No. " + random.nextInt(1000) + " é");
    }

    /** Whatever's picked, it comes back from its code, from a tag and from the network just as it was, there's a shape for it, and it weighs and costs something. */
    @GameTest(template = EMPTY)
    public static void seatsComeBackFromTheirCodes(GameTestHelper helper) {
        RandomSource random = RandomSource.create(5L);
        List<SeatDesign> all = new ArrayList<>(SeatPreset.ALL.stream().map(each -> each.design).toList());
        check(helper, all.size() == 13 && all.stream().distinct().count() == 13, "thirteen to start from, and no two the same");
        for (int i = 0; i < 80; i++) {
            all.add(any(random));
        }
        for (SeatDesign design : all) {
            String name = design.code();
            check(helper, name.length() < SeatDesign.LONGEST, "it's not too long to send: " + name.length());
            check(helper, design.equals(SeatDesign.of(design.code())) && design.equals(SeatDesign.shared(design.share())) && design.equals(SeatDesign.shared("  " + design.share() + "\n")), name + " comes back from " + design.share());
            var tag = SeatDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
            check(helper, design.equals(SeatDesign.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()), name + " is kept");
            ItemStack stack = CustomPartItem.stack(fitted(design));
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, design.equals(CustomPartItem.of(ItemStack.STREAM_CODEC.decode(buf)).design()), name + " is told as it is");
            CustomPart part = CustomPartItem.of(stack);
            check(helper, design.mass() > 5.0F && design.mass() < 120.0F && part.value(Grade.STOCK) > 0, name + " weighs something, and is worth something: " + design.mass());
            check(helper, design.hold() >= 0.0F && design.hold() <= 1.0F && design.comfort() >= 0.0F && design.comfort() <= 1.0F && design.turn() < 0.045F && design.smooths() < 0.035F, name + " isn't magic");
            for (SizedIngredient material : design.materials()) {
                check(helper, material.count() > 0 && material.getItems().length > 0 && !material.getItems()[0].is(Items.BARRIER), name + " is made of things there are");
            }
            List<String> models = new ArrayList<>(SHAPES);
            models.add(SeatShapes.model(design, 3.0F, 4.5F, false));
            models.add(SeatShapes.model(design, 6.5F, 3.0F, true));
            for (String model : models) {
                PartMesh mesh = PartMesh.of(part.shape(), model);
                check(helper, mesh.faces > 40 && mesh.faces < 6000, name + " has a shape, " + model + ": " + mesh.faces);
                for (float at : mesh.corners) {
                    check(helper, Float.isFinite(at) && Math.abs(at) < 24.0F, name + " is in one piece, " + model + ": " + at);
                }
            }
            for (Pick pick : SeatForm.HANDLES) {
                float[] dot = SeatForm.handle(design, pick);
                check(helper, dot == null ? !design.is(Pick.HEAD) && (pick == Pick.HEAD_TALL || pick == Pick.HEAD_WIDE) : near(PartMesh.of(part.shape(), SeatShapes.SHOWN), dot) < 1.6F, name + ": the dot for " + pick + " is on it");
            }
        }
        String code = all.getFirst().code();
        String share = all.getFirst().share();
        for (String nonsense : List.of("", "s", "sAAAA", "v" + code.substring(1), code + "A", "RKS1-", "RKS1-AAAAAA", "RKV1-" + share.substring(5), share + "A", "sofa", "s" + "_".repeat(60))) {
            check(helper, SeatDesign.of(nonsense) == null && SeatDesign.shared(nonsense) == null, "that's nothing: " + nonsense);
        }
        SeatDesign named = all.getFirst().named("  Reiko's §4favorite\nseats, the very best of them all ");
        check(helper, named.name.length() <= SeatDesign.LONGEST_NAME && !named.name.contains("§") && !named.name.contains("\n") && named.equals(SeatDesign.of(named.code())), "names are kept short, and plain: " + named.name);
        helper.succeed();
    }

    private static float near(PartMesh mesh, float[] at) {
        float best = Float.MAX_VALUE;
        for (int i = 0; i < mesh.corners.length; i += 3) {
            float x = mesh.corners[i] - at[0];
            float y = mesh.corners[i + 1] - at[1];
            float z = mesh.corners[i + 2] - at[2];
            best = Math.min(best, x * x + y * y + z * z);
        }
        return (float) Math.sqrt(best);
    }

    // ---- making them ----

    /** What a pair of hands does for {@code design} that's {@code off} by that much. */
    private static byte[] make(SeatDesign design, float off) {
        SeatWork work = new SeatWork(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && trace.size() < SeatWork.LONGEST * 2) {
            int[] hand = work.steady(off);
            work.step(hand[0], hand[1]);
            trace.write(hand[0]);
            trace.write(hand[1]);
        }
        return trace.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a careless one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void seatsAreAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(6L);
        List<SeatDesign> all = new ArrayList<>(SeatPreset.ALL.stream().map(each -> each.design).toList());
        for (int i = 0; i < 25; i++) {
            all.add(any(random));
        }
        for (SeatDesign design : all) {
            byte[] careful = make(design, 0.0F);
            SeatWork work = SeatWork.of(design, careful);
            // (There's no going round every corner of just anything without cutting some of them.)
            boolean drawn = SeatPreset.of(design) != null;
            check(helper, work.isOver() && work.score() >= (drawn ? SeatMenu.PERFECT : 60) && (work.verdict().equals("good") || !drawn) && careful.length < 1200 * 2, design + " with care: " + work + " in " + careful.length / 2);
            check(helper, SeatWork.of(design, careful).score() == work.score(), "the same again");
            SeatWork shaky = SeatWork.of(design, make(design, 0.1F));
            check(helper, shaky.score() < work.score() - 10 && !shaky.verdict().equals("good"), design + " with shaking hands: " + shaky);
            byte[] nonsense = new byte[SeatWork.LONGEST * 2];
            for (int at = 0; at < nonsense.length; at++) {
                nonsense[at] = (byte) random.nextInt(256);
            }
            check(helper, SeatWork.of(design, nonsense).score() < 60 && SeatWork.of(design, new byte[0]).score() <= 10, design + " made of just anything: " + SeatWork.of(design, nonsense));
            SeatWork half = SeatWork.of(design, Arrays.copyOf(careful, 120));
            check(helper, half.score() < 40 && half.isUsed() && half.verdict().equals("unfinished"), design + " left at the start: " + half);
            // Whoever's had enough of each of them right away gets something, but not much.
            byte[] hurry = new byte[80];
            for (int at = 1; at < hurry.length; at += 2) {
                hurry[at] = (byte) SeatWork.up(true, 0.5F);
            }
            check(helper, SeatWork.of(design, hurry).score() < 40, design + " in a hurry: " + SeatWork.of(design, hurry));
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, List<SizedIngredient> materials) {
        for (SizedIngredient material : materials) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    private static SeatMenu open(GameTestHelper helper, ServerPlayer player) {
        player.setGameMode(GameType.SURVIVAL);
        BlockPos at = new BlockPos(3, 2, 3);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.SEAT_BENCH.get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        SeatMenu menu = SeatMenu.create(6, player, helper.absolutePos(at));
        player.containerMenu = menu;
        return menu;
    }

    /** From a drawing to something with a name on it: paid for, given back if it's thought better of, and gone once there's a weld on it. */
    @GameTest(template = EMPTY)
    public static void makesSeats(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            SeatDesign design = SeatPreset.LAP_RECORD.design;
            SeatMenu menu = open(helper, player);
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design.materials());
            check(helper, menu.canMake(design) && !menu.hasRoll(design), "that's all it takes");
            menu.act(player, new SeatMakingPayload(SeatMakingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, new SeatMakingPayload(SeatMakingPayload.STOP, design, true, new byte[0]));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, new SeatMakingPayload(SeatMakingPayload.USED, design, true, new byte[0]));
            menu.act(player, new SeatMakingPayload(SeatMakingPayload.STOP, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been welded is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, 0.0F);
            pay(player, design.materials());
            menu.start(design, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50 && !AdvancementGameTests.earned(player, "snug_fit") && AdvancementGameTests.earned(player, "take_a_seat"), "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design.materials());
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length / 2);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one set, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= 95 && menu.times() == 2 && AdvancementGameTests.earned(player, "snug_fit") && AdvancementGameTests.earned(player, "bear_hug") && !AdvancementGameTests.earned(player, "couch_potato")
                    && !AdvancementGameTests.earned(player, "dressed_to_match"), "as good as anybody makes them: " + menu.result());
            SeatDesign soft = SeatPreset.MILLION_MILES.design;
            player.getInventory().clearContent();
            pay(player, soft.materials());
            menu.start(soft, false);
            menu.done(new byte[0]);
            check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty() && AdvancementGameTests.earned(player, "couch_potato"), "nobody has to say who made them");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A roll off a Sewing Machine does for the cover, if it's the same as what's drawn; and one that isn't is left alone. */
    @GameTest(template = EMPTY)
    public static void seatsAreCoveredInYourOwnRoll(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            SeatMenu menu = open(helper, player);
            Upholstery cover = new Upholstery(Fabric.VELVET, Stitch.DIAMONDS, 0x1F6B4A, 0x2A8A60, 0xE8C050);
            SeatDesign design = SeatPreset.CANYON.design.in(cover);
            check(helper, design.cover().equals(cover), "they're covered in just that: " + design.cover());
            pay(player, design.frameMaterials());
            check(helper, !menu.canMake(design) && menu.rolls().isEmpty(), "there's nothing to cover them in");
            ItemStack other = UpholsteryItem.roll(new Upholstery(Fabric.VELVET, Stitch.DIAMONDS, 0x1F6B4A, 0x2A8A60, 0xE8C051), 2);
            player.getInventory().add(other.copy());
            check(helper, !menu.canMake(design) && !menu.hasRoll(design) && menu.rolls().size() == 1, "that's another color");
            player.getInventory().add(UpholsteryItem.roll(cover, 2));
            check(helper, menu.canMake(design) && menu.hasRoll(design) && menu.rolls().size() == 2, "that's the one");
            menu.act(player, new SeatMakingPayload(SeatMakingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).stream().filter(stack -> stack.is(ModItems.UPHOLSTERY.get())).mapToInt(ItemStack::getCount).sum() == 3 && carried(player).size() == 2, "one goes on them: " + carried(player));
            menu.act(player, new SeatMakingPayload(SeatMakingPayload.STOP, design, true, new byte[0]));
            check(helper, menu.canMake(design), "it's all given back: " + carried(player));
            menu.start(design, true);
            menu.done(new byte[0]);
            List<ItemStack> left = carried(player);
            check(helper, left.stream().filter(stack -> UpholsteryItem.of(stack).equals(cover) && stack.is(ModItems.UPHOLSTERY.get())).mapToInt(ItemStack::getCount).sum() == 1 && AdvancementGameTests.earned(player, "dressed_to_match"), "and it's used: " + left);
            CustomPart made = left.stream().filter(stack -> stack.getItem() instanceof CustomPartItem).map(CustomPartItem::of).findFirst().orElseThrow();
            check(helper, cover.equals(made.cover()), "they've got it on");
            // And another roll goes over them, once they're in a car.
            PartMesh mesh = PartMesh.of(made.shape(), SeatShapes.SHOWN);
            check(helper, mesh.isUpholstered() && Arrays.equals(mesh.painted(), mesh.painted(cover)), "that's what they look like");
            Upholstery next = new Upholstery(Fabric.PLAID, Stitch.PLEATS, 0xB02E26, 0x232A2E, 0xF0F0E8);
            check(helper, !Arrays.equals(mesh.painted(), mesh.painted(next)) && Arrays.equals(mesh.painted(next), PartMesh.of(CustomPartItem.of(CustomPartItem.stack(fitted(design.in(next)))).shape(), SeatShapes.SHOWN).painted()), "and in another, they look like they'd come in it");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- in a car ----

    private static float top(Layout layout, PartSlot slot, CustomPart part) {
        float top = -Float.MAX_VALUE;
        for (Layout.Piece piece : layout.pieces(slot, part)) {
            float[] corners = piece.mesh.corners;
            for (int i = 0; i < corners.length; i += 3) {
                top = Math.max(top, piece.raw(corners[i], corners[i + 1], corners[i + 2])[1]);
            }
        }
        return top;
    }

    /** They go in every custom car, truck and bus, one for each of the ready-made ones and right where that was, and under the roof; and nowhere else. */
    @GameTest(template = EMPTY)
    public static void seatsGoWhereOthersDo(GameTestHelper helper) {
        int cars = 0;
        String over = "";
        SeatDesign tallest = SeatPreset.THRONE.design.with(Pick.TALL, Pick.TALL.most).with(Pick.HEAD_TALL, Pick.HEAD_TALL.most).with(Pick.RAKE, 0);
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build whole = Examples.of(type);
            for (SeatDesign design : List.of(SeatPreset.EVERYDAY.design, SeatPreset.LAP_RECORD.design, SeatPreset.BOULEVARD.design, SeatPreset.CAPTAIN.design, tallest)) {
                Fitted made = fitted(design);
                if (!frame.has(PartSlot.SEATS) || frame.toy != null || frame.bike || frame.farm) {
                    check(helper, !frame.has(PartSlot.SEATS) || !frame.takes(PartSlot.SEATS, made.part()), type.id() + " has no use for them");
                    continue;
                }
                Component no = Assembly.refusal(frame, whole.without(PartSlot.SEATS), PartSlot.SEATS, made);
                check(helper, no == null && frame.takes(PartSlot.SEATS, made.part()), type.id() + " takes " + design + ": " + said(no));
                Build build = whole.with(PartSlot.SEATS, made);
                Layout layout = Layout.of(frame, build);
                List<Layout.Piece> pieces = layout.pieces(PartSlot.SEATS, made.part());
                check(helper, pieces.size() == frame.places(PartSlot.SEATS.id()).size() && pieces.stream().allMatch(piece -> piece.mesh.faces > 60), "one for everybody in a " + type.id() + ": " + pieces.size());
                BuildStats stats = new BuildStats(frame, build);
                check(helper, stats.problems.equals(new BuildStats(frame, whole).problems), type.id() + " drives with them: " + stats.problems);
                cars++;
            }
            if (!frame.takes(PartSlot.SEATS, fitted(tallest).part())) {
                continue;
            }
            // Under every roof there is for it, if there's any of it over them.
            float top = top(Layout.of(frame, whole.with(PartSlot.SEATS, fitted(tallest))), PartSlot.SEATS, fitted(tallest).part());
            float usual = top(Layout.of(frame, whole), PartSlot.SEATS, whole.part(PartSlot.SEATS));
            for (CustomPart roof : CustomParts.ALL) {
                if (roof.kind() == PartSlot.ROOF.kind && !roof.id().equals("roof_open") && !roof.id().equals("roof_targa") && frame.takes(PartSlot.ROOF, roof)) {
                    float high = top(Layout.of(frame, whole.with(PartSlot.ROOF, Fitted.tight(roof))), PartSlot.ROOF, roof);
                    // (The lining's a good bit lower than the metal, and some of them have an antenna on top besides.)
                    if (high > usual + 1.0F && high < top + 1.8F) {
                        over += type.id() + " with " + roof.id() + ": " + top + " of " + high + "; ";
                    }
                }
            }
        }
        check(helper, over.isEmpty(), "they're all under the roof: " + over);
        check(helper, cars > 100, "they go in that many: " + cars);
        helper.succeed();
    }

    private static BuildStats with(CarType type, SeatDesign design) {
        return new BuildStats(FrameKind.of(type), Examples.of(type).with(PartSlot.SEATS, fitted(design)));
    }

    /** Deep sides turn a car quicker, soft ones take the bumps out of a road, a harness holds on in a crash, and what's light is light. */
    @GameTest(template = EMPTY)
    public static void seatsAreWorthSittingIn(GameTestHelper helper) {
        SeatDesign flat = SeatDesign.PLAIN.with(Pick.SIDE_LOW, 0).with(Pick.SIDE_MID, 0).with(Pick.SIDE_HIGH, 0).with(Pick.LAP_SIDE, 0);
        SeatDesign deep = SeatDesign.PLAIN.with(Pick.SIDE_LOW, 7).with(Pick.SIDE_MID, 7).with(Pick.SIDE_HIGH, 5).with(Pick.LAP_SIDE, 6);
        SeatDesign hard = SeatDesign.PLAIN.with(Pick.FOAM, Foam.FIRM).with(Pick.THICK, 0);
        SeatDesign soft = SeatDesign.PLAIN.with(Pick.FOAM, Foam.SOFT).with(Pick.THICK, Pick.THICK.most);
        for (CarType type : List.of(CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.SCHOOL_BUS_FRAME)) {
            check(helper, with(type, deep).turnRate > with(type, flat).turnRate, type.id() + " turns quicker with deep ones: " + with(type, deep).turnRate + ", " + with(type, flat).turnRate);
            // (Some have nothing to spare off the road, and get nothing out of this.)
            check(helper, with(type, soft).rough > with(type, hard).rough || with(type, soft).rough <= 0.0, type.id() + " is quicker off the road on soft ones: " + with(type, soft).rough + ", " + with(type, hard).rough);
            check(helper, with(type, SeatPreset.LAP_RECORD.design).mass < with(type, SeatPreset.MILLION_MILES.design).mass, type.id() + " is lighter with less to sit on");
        }
        check(helper, with(CarType.PICKUP_FRAME, soft).rough > with(CarType.PICKUP_FRAME, hard).rough, "a pickup at least");
        check(helper, deep.hold() > flat.hold() + 0.35F && soft.comfort() > hard.comfort() + 0.3F, "and it says so: " + deep.hold() + ", " + flat.hold() + "; " + soft.comfort() + ", " + hard.comfort());
        check(helper, deep.with(Pick.KIND, Pick.BENCH).hold() < deep.hold() - 0.2F, "a bench has only the one side to hold on to");
        check(helper, deep.with(Pick.FABRIC, Fabric.SUEDE).hold() > deep.with(Pick.FABRIC, Fabric.FLAKE).hold(), "suede's better to sit still on than vinyl");
        for (Tube tube : Tube.values()) {
            check(helper, tube == Tube.CARBON || SeatDesign.PLAIN.with(Pick.TUBE, tube).mass() > SeatDesign.PLAIN.with(Pick.TUBE, Tube.CARBON).mass(), "nothing's lighter than carbon: " + tube);
        }
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.SPORT_FRAME);
        car.setBuild(Examples.of(CarType.SPORT_FRAME).with(PartSlot.SEATS, fitted(SeatDesign.PLAIN)));
        Belt before = Belt.at(car, 0);
        car.setBuild(Examples.of(CarType.SPORT_FRAME).with(PartSlot.SEATS, fitted(SeatDesign.PLAIN.with(Pick.HARNESS, 1))));
        check(helper, before != Belt.HARNESS && Belt.at(car, 0) == Belt.HARNESS, "what's sewn on is what's buckled: " + before + ", then " + Belt.at(car, 0));
        car.discard();
        helper.succeed();
    }

    /** A bench goes all the way to the middle of the car, whoever's half it is, but leaves room for a shifter that comes up out of the floor. */
    @GameTest(template = EMPTY)
    public static void benchesMeetInTheMiddle(GameTestHelper helper) {
        Fitted bench = fitted(SeatPreset.MALT_SHOP.design);
        for (CarType type : List.of(CarType.CRUISER_FRAME, CarType.PICKUP_FRAME, CarType.HOT_ROD_FRAME)) {
            FrameKind frame = FrameKind.of(type);
            for (String shifter : new String[] {null, "shifter_column", "shifter_truck"}) {
                Build build = Examples.of(type).without(PartSlot.SHIFTER).with(PartSlot.SEATS, bench);
                if (shifter != null) {
                    build = build.with(PartSlot.SHIFTER, Fitted.tight(CustomParts.get(shifter)));
                }
                float left = -99.0F;
                float right = 99.0F;
                float front = frame.places(PartSlot.SEATS.id()).stream().map(FrameKind.Place::z).min(Float::compare).orElseThrow();
                for (Layout.Piece piece : Layout.of(frame, build).pieces(PartSlot.SEATS, bench.part())) {
                    float[] corners = piece.mesh.corners;
                    float least = 99.0F;
                    float most = -99.0F;
                    float ahead = 99.0F;
                    for (int i = 0; i < corners.length; i += 3) {
                        float[] at = piece.raw(corners[i], corners[i + 1], corners[i + 2]);
                        least = Math.min(least, at[0]);
                        most = Math.max(most, at[0]);
                        ahead = Math.min(ahead, at[2]);
                    }
                    if (ahead > front - 2.0F) {
                        continue; // (the ones behind)
                    }
                    left = least < 0.0F && most < 6.0F && least < -4.0F ? Math.max(left, most) : left;
                    right = most > 4.0F && least > -6.0F ? Math.min(right, least) : right;
                }
                float gap = right - left;
                check(helper, "shifter_truck".equals(shifter) ? gap > 1.0F && gap < 5.0F : Math.abs(gap) < 0.8F, type.id() + " with " + shifter + ": " + gap + " between them, from " + left + " to " + right);
            }
        }
        helper.succeed();
    }

    /** The three finished cars are whole, and sit people where their name says. */
    @GameTest(template = EMPTY)
    public static void theCarsToSitInAreAllThere(GameTestHelper helper) {
        check(helper, Examples.seated().size() == 3, "three of them");
        for (Examples.Wild each : Examples.seated()) {
            FrameKind frame = com.reiko.cars.plan.Planner.frame(each.type(), each.build());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, each.build().part(PartSlot.SEATS).design() instanceof SeatDesign, each.id() + " has seats of its own");
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 2 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has them just as they are, in " + plan.code().length() + " letters");
            PlannerGameTests.checkOrder(helper, each.type(), each.build());
        }
        helper.succeed();
    }

    private static void words(Component said, List<String> keys) {
        if (said.getContents() instanceof TranslatableContents contents) {
            keys.add(contents.getKey());
            for (Object arg : contents.getArgs()) {
                if (arg instanceof Component inner) {
                    words(inner, keys);
                }
            }
        }
        said.getSiblings().forEach(each -> words(each, keys));
    }

    /** Everything there is to read has words, and everything there is to use can be made. */
    @GameTest(template = EMPTY)
    public static void seatsHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.seat_bench", "block.reikocars.seat_bench", "jei.reikocars.about.seat_bench", "jei.reikocars.about.seat_handmade"));
        RandomSource random = RandomSource.create(7L);
        List<SeatDesign> all = new ArrayList<>(SeatPreset.ALL.stream().map(each -> each.design).toList());
        for (int i = 0; i < 60; i++) {
            all.add(any(random));
        }
        for (SeatDesign design : all) {
            CustomPart part = CustomParts.get(SeatDesign.PART).with(design);
            words(part.displayName(), keys);
            words(design.named("").displayName(), keys);
            PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
        }
        SeatPreset.ALL.forEach(each -> words(each.displayName(), keys));
        for (Pick pick : Pick.values()) {
            boolean dot = pick.key().matches("wide_\\d|side_low|side_mid|side_high|lap_wide|lap_side");
            boolean letter = pick.key().matches("letter_\\d");
            for (int i = 0; !dot && !letter && i <= Math.min(pick.most, 60); i++) {
                words(pick.says(i), keys);
            }
            if (!dot && !letter) {
                keys.add("gui.reikocars.seats.row." + pick.key());
                keys.add("gui.reikocars.seats.row." + pick.key() + ".hint");
            }
        }
        for (Pick pick : SeatForm.HANDLES) {
            keys.add("gui.reikocars.seats.dot." + (pick.key().matches("wide_\\d") ? "wide" : pick.key()));
        }
        for (Tube tube : Tube.values()) {
            words(tube.displayName(), keys);
            keys.add("seats.reikocars.tube." + tube.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (Foam foam : Foam.values()) {
            words(foam.displayName(), keys);
            keys.add("seats.reikocars.foam." + foam.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (String verdict : List.of("good", "gaps", "gaps.glued", "burnt", "burnt.glued", "spatter", "spatter.glued", "lumpy", "gouged", "loose", "tight", "crooked", "torn", "unfinished")) {
            keys.add("gui.reikocars.seats.verdict." + verdict);
        }
        for (String key : List.of("make", "again", "back", "leave", "skip", "skip.hint", "signed", "unsigned", "sign.hint", "copy", "copy.hint", "copied", "paste", "pasted", "no_code", "undo", "undo.hint", "look", "look.hint", "layer.0", "layer.1", "layer.2",
                "layers.hint", "own", "preset.hint", "name", "name.hint", "roll", "roll.hint", "rolled", "percent", "joint", "carried", "figures", "figures.car", "view.dots", "view.behind", "page.shape", "page.frame", "page.cover", "page.extras", "row.letters",
                "row.letters.hint", "stage.weld", "stage.glue", "stage.carve", "stage.cover", "then", "say.weld", "say.welding_good", "say.weld_off_more", "say.weld_slow_bad", "say.weld_gaps_more", "say.weld_let_good", "say.weld_next", "say.glue",
                "say.glueing_good", "say.glue_off_more", "say.glue_slow_bad", "say.glue_gaps_more", "say.glue_let_good", "say.glue_next", "say.carve", "say.carving", "say.carving_soft", "say.carve_deep_bad", "say.carve_last_good", "say.cover",
                "say.cover_pull_more", "say.cover_now_good", "say.cover_hard_bad", "say.cover_side_more", "say.cover_slack_more", "say.cover_over_more", "say.covering_good")) {
            keys.add("gui.reikocars.seats." + key);
        }
        for (String sound : List.of("weld", "glue", "carve", "stretch", "clip", "tear")) {
            keys.add("subtitles.reikocars.seats." + sound);
        }
        Examples.seated().forEach(each -> keys.add("plan.reikocars.idea." + each.id()));
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("seat_bench"));
        check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the bench");
        check(helper, ModBlocks.SEAT_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
